package com.example.data.local

import com.example.absence.SchoolCycleConfig
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import java.io.ByteArrayOutputStream
import java.util.zip.Inflater

/**
 * Pure-Kotlin lightweight extractor for school student rosters in PDF (FlateDecode + ToUnicode CMap)
 * and delimited CSV/TSV text files.
 *
 * Uses official student IDs (e.g. 16-digit `رقم التعريف` / `reference_id` / `matricule`) as
 * canonical `studentUid` so vectors can always be stored, loaded, and attributed by Reference ID.
 */
object PdfRosterParser {

    private val REF_ID_REGEX = Regex("^\\d{8,20}$")
    private val DATE_REGEX = Regex("\\d{2,4}[-/]\\d{2}[-/]\\d{2,4}")
    private val ARABIC_CHAR_REGEX = Regex("[\\u0600-\\u06FF\\u0750-\\u077F\\uFB50-\\uFDFF\\uFE70-\\uFEFF]")
    private val YEAR_KEYWORDS = listOf(
        "أول", "اول", "ثان", "ثالث", "رابع", "خامس", "تحضير", "تمهيد",
        "متوسط", "ابتدائ", "ثانو",
        "1AP", "2AP", "3AP", "4AP", "5AP",
        "1AM", "2AM", "3AM", "4AM",
        "1AS", "2AS", "3AS",
        "1م", "2م", "3م", "4م",
        "1ب", "2ب", "3ب", "4ب", "5ب",
        "1ث", "2ث", "3ث",
        "PS", "CP", "CE1", "CE2", "CM1", "CM2"
    )

    private val CLASS_PALETTE = longArrayOf(
        0xFF3B82F6L,
        0xFF22C55EL,
        0xFF06B6D4L,
        0xFFF59E0BL,
        0xFF8B5CF6L,
        0xFFEC4899L,
        0xFF14B8A6L
    )

    private data class PdfTextItem(
        val x: Float,
        val y: Float,
        val text: String
    )

    fun parsePdfBytes(pdfBytes: ByteArray): ParsedSchoolDb? {
        if (pdfBytes.size < 16) return null
        val header = String(pdfBytes, 0, minOf(16, pdfBytes.size), Charsets.ISO_8859_1)
        if (!header.startsWith("%PDF-")) return null

        val rawText = String(pdfBytes, Charsets.ISO_8859_1)
        val streams = extractStreams(rawText)
        if (streams.isEmpty()) return null

        val decompressedStreams = streams.mapNotNull { chunk ->
            decompressStreamOrRaw(chunk)
        }
        if (decompressedStreams.isEmpty()) return null

        val cmap = HashMap<Int, String>(256)
        val contentStreams = ArrayList<String>()

        for (dec in decompressedStreams) {
            if (dec.contains("beginbfchar") || dec.contains("beginbfrange")) {
                parseToUnicodeCMap(dec, cmap)
            } else if (dec.contains("BT") && dec.contains("ET")) {
                contentStreams.add(dec)
            }
        }
        if (contentStreams.isEmpty()) return null

        val leftRows = ArrayList<List<String>>()
        val rightRows = ArrayList<List<String>>()

        for (content in contentStreams) {
            val items = parseBtTextItems(content, cmap)
            if (items.isEmpty()) continue

            // Cluster by baseline Y coordinate (within 6.5 pt tolerance)
            val rows = ArrayList<Pair<Float, MutableList<PdfTextItem>>>()
            for (item in items) {
                val match = rows.firstOrNull { kotlin.math.abs(it.first - item.y) <= 6.5f }
                if (match != null) {
                    match.second.add(item)
                } else {
                    rows.add(item.y to mutableListOf(item))
                }
            }

            rows.sortByDescending { it.first }
            for ((_, cols) in rows) {
                cols.sortByDescending { it.x } // RTL visual column order (reference ID is rightmost)
                val texts = cols.map { it.text.trim() }.filter { it.isNotEmpty() }
                if (texts.isEmpty()) continue

                val hasRefId = texts.any { REF_ID_REGEX.matches(it) }
                if (hasRefId) {
                    leftRows.add(texts)
                } else {
                    val isHeader = texts.any {
                        it.contains("السنة") || it.contains("السنه") || it.contains("المستوى") ||
                            it.contains("المستوي") || it.contains("القسم") || it.contains("الفوج") ||
                            it.contains("رقم التعريف")
                    }
                    val hasYear = texts.any { cell ->
                        val normCell = SchoolCycleConfig.normalizeDigits(cell)
                        YEAR_KEYWORDS.any { kw -> normCell.contains(kw, ignoreCase = true) }
                    }
                    if (!isHeader && hasYear) {
                        rightRows.add(texts)
                    }
                }
            }
        }

        if (leftRows.isEmpty()) return null

        val students = ArrayList<StudentEntity>(leftRows.size)
        val studentsByRef = HashMap<String, Int>()
        val classesMap = LinkedHashMap<String, SchoolClassEntity>()
        val alignRight = rightRows.isNotEmpty()
        var excludedNonHalfBoard = 0
        val avatarPalette = longArrayOf(0xFF5E4CE6L, 0xFF3B82F6L, 0xFF10B981L, 0xFFF59E0BL, 0xFFEC4899L)

        leftRows.forEachIndexed { idx, rowCols ->
            val refId = rowCols.firstOrNull { REF_ID_REGEX.matches(it) } ?: return@forEachIndexed
            if (refId in studentsByRef) return@forEachIndexed
            val cleanCols = rowCols.filter { it != refId && !DATE_REGEX.matches(it) }
            val rightCols = if (alignRight && idx < rightRows.size) rightRows[idx] else emptyList()

            if ((cleanCols + rightCols).any { isExcludedNonHalfBoardRegime(it) }) {
                excludedNonHalfBoard++
                return@forEachIndexed
            }

            val genderCell = cleanCols.firstOrNull {
                it.contains("ذكر") || it.contains("أنثى") ||
                    it.equals("M", ignoreCase = true) || it.equals("F", ignoreCase = true)
            }
            val gender = if (genderCell != null && (genderCell.contains("أنثى") || genderCell.equals("F", ignoreCase = true))) {
                "F"
            } else {
                "M"
            }

            val nameCandidates = cleanCols.filter { it != genderCell && !isHalfBoardRegime(it) }
            val lastName = nameCandidates.getOrNull(0).orEmpty().trim()
            val firstName = nameCandidates.getOrNull(1).orEmpty().trim()
            val fullName = StudentEntity.composeFullName(firstName, lastName, refId)

            val (level, className) = resolveClassFromColumns(rightCols.ifEmpty { cleanCols })

            if (className !in classesMap) {
                classesMap[className] = SchoolClassEntity(
                    id = classesMap.size + 1,
                    name = className,
                    level = level,
                    teacherName = "",
                    colorHex = CLASS_PALETTE[classesMap.size % CLASS_PALETTE.size]
                )
            }

            studentsByRef[refId] = students.size
            students.add(
                StudentEntity(
                    id = students.size + 1,
                    studentUid = refId,
                    firstName = firstName,
                    lastName = lastName,
                    fullName = fullName,
                    className = className,
                    gender = gender,
                    isActive = true,
                    avatarColorHex = avatarPalette[students.size % avatarPalette.size],
                    badgeCode = refId,
                    biometricConsent = true
                )
            )
        }

        if (students.isEmpty()) return null
        return ParsedSchoolDb(
            classes = classesMap.values.toList(),
            students = students,
            attendance = emptyList(),
            excludedNonHalfBoardCount = excludedNonHalfBoard
        )
    }

    fun parseCsvRoster(
        rawText: String,
        fallbackCycle: com.example.absence.SchoolCycle = com.example.absence.SchoolCycle.CEM
    ): ParsedSchoolDb? {
        val cleaned = rawText.removePrefix("\uFEFF")
        var lines = cleaned.lineSequence()
            .map { it.trim().removePrefix("\uFEFF") }
            .filter { it.isNotEmpty() }
            .toList()
        if (lines.firstOrNull()?.startsWith("sep=", ignoreCase = true) == true) {
            lines = lines.drop(1)
        }
        if (lines.size < 2) return null

        // Scan the first few non-empty lines to support exports that prepend a title banner above the table header
        val maxScan = minOf(10, lines.size)
        var bestHeaderRow = 0
        var bestDelimiter = ','
        var bestHeaders: List<String> = emptyList()
        var bestScore = -1
        for (rowIdx in 0 until maxScan) {
            val candidateLine = lines[rowIdx]
            val delim = detectCsvDelimiter(candidateLine)
            val cols = splitCsvLine(candidateLine, delim).map { normalizeHeader(it) }
            val score = scoreHeaderRow(cols)
            if (score > bestScore) {
                bestScore = score
                bestHeaderRow = rowIdx
                bestDelimiter = delim
                bestHeaders = cols
            }
        }
        if (bestScore < 1) return null

        val delimiter = bestDelimiter
        val headers = bestHeaders
        val dataStartIdx = bestHeaderRow + 1
        if (dataStartIdx >= lines.size) return null

        val refIdx = findHeaderIndex(headers, listOf("referenceid", "studentuid", "ideleve", "matricule", "uid", "ref", "رقمالتعريف", "تعريف"))
        val firstIdx = findHeaderIndex(headers, listOf("firstname", "prenom", "الاسم"))
        val lastIdx = findHeaderIndex(headers, listOf("lastname", "nom", "اللقب"))
        val fullIdx = findHeaderIndex(headers, listOf("fullname", "nomcomplet", "eleve", "studentname", "name"))
        // Note: normalizeHeader maps ة->ه, أ/إ/آ->ا, ى->ي, so Arabic candidates must be pre-normalized
        val yearIdx = findHeaderIndex(
            headers,
            listOf(
                "السنهالدراسيه", "السنه", "سنه", "المستويالدراسي", "المستوي", "مستوي",
                "niveau", "level", "year", "annee", "anneescolaire", "grade"
            )
        )
        val classIdx = findHeaderIndex(
            headers,
            listOf(
                "classname", "classgroup", "classe", "class", "groupe", "group",
                "section", "division", "الفوجالتربوي", "الفوج", "فوجتربوي", "فوج",
                "القسمالتربوي", "القسم", "قسم", "gr"
            )
        )
        val genderIdx = findHeaderIndex(headers, listOf("gender", "sexe", "genre", "الجنس"))
        val badgeIdx = findHeaderIndex(headers, listOf("badgecode", "badge", "qrcode", "code"))
        val regimeIdx = findHeaderIndex(
            headers,
            listOf("نظامالتمدرس", "نظامتمدرس", "التمدرس", "regimescolaire", "regime", "pension")
        )
        val parentPhoneIdx = findHeaderIndex(
            headers,
            listOf(
                "telephoneparent", "telparent", "parentphone", "numeroparent", "numparent",
                "telephonetuteur", "teltuteur", "numtuteur", "contactparent", "parenttel",
                "phonenumber", "numtel", "ntel", "telephone", "phone", "tel", "mobile",
                "gsm", "portable", "whatsapp", "contact",
                "رقمهاتفالولي", "هاتفالولي", "رقمالولي", "هاتفالاب", "هاتفالام",
                "رقمالهاتف", "هاتف", "جوالالولي", "جوال", "وليالامر"
            )
        )
        val parentNameIdx = findHeaderIndex(
            headers,
            listOf("nomparent", "parentname", "tuteur", "guardian", "اسمالولي", "الولي")
        )

        if (refIdx < 0 && fullIdx < 0 && firstIdx < 0 && lastIdx < 0) return null

        // Pre-parse rows once so we can infer the real school cycle when year cells are plain ordinals (e.g. "أولى".."رابعة")
        val parsedRows = ArrayList<List<String>>(lines.size - dataStartIdx)
        for (i in dataStartIdx until lines.size) {
            val cols = splitCsvLine(lines[i], delimiter)
            if (cols.isEmpty() || cols.all { it.isBlank() }) continue
            parsedRows.add(cols)
        }
        if (parsedRows.isEmpty()) return null

        val effectiveCycle = inferCycleForCsvRows(
            rows = parsedRows,
            yearIdx = yearIdx,
            classIdx = classIdx,
            fallbackCycle = fallbackCycle
        )

        val students = ArrayList<StudentEntity>(parsedRows.size)
        val classesMap = LinkedHashMap<String, SchoolClassEntity>()
        val usedRefs = HashSet<String>()
        val indexByRef = HashMap<String, Int>()
        val indexByNameClass = HashMap<String, Int>()
        var excludedNonHalfBoard = 0
        val avatarPalette = longArrayOf(0xFF5E4CE6L, 0xFF3B82F6L, 0xFF10B981L, 0xFFF59E0BL, 0xFFEC4899L)

        for (cols in parsedRows) {
            val rawRefCell = if (refIdx >= 0) cols.getOrNull(refIdx)?.trim().orEmpty() else ""
            val refId = unwrapCsvTextFormula(rawRefCell)
            val first = if (firstIdx >= 0) cols.getOrNull(firstIdx)?.trim().orEmpty() else ""
            val last = if (lastIdx >= 0) cols.getOrNull(lastIdx)?.trim().orEmpty() else ""
            val rawFull = if (fullIdx >= 0) cols.getOrNull(fullIdx)?.trim().orEmpty() else ""
            val split = StudentEntity.splitFullName(rawFull)
            val resolvedFirst = first.ifEmpty { split.first }
            val resolvedLast = last.ifEmpty { split.second }
            val composed = StudentEntity.composeFullName(resolvedFirst, resolvedLast, rawFull)
            if (composed.isBlank() && refId.isBlank()) continue

            if (regimeIdx >= 0) {
                val regimeRaw = cols.getOrNull(regimeIdx)?.trim().orEmpty()
                if (regimeRaw.isNotBlank() && !isHalfBoardRegime(regimeRaw)) {
                    excludedNonHalfBoard++
                    continue
                }
            }

            val yearRaw = if (yearIdx >= 0) cols.getOrNull(yearIdx)?.trim().orEmpty() else ""
            val sectionRaw = if (classIdx >= 0 && classIdx != yearIdx) cols.getOrNull(classIdx)?.trim().orEmpty() else ""
            val resolvedLevel = resolveLevelFromYear(yearRaw, effectiveCycle)
            val clsName = resolveCombinedClassName(resolvedLevel, sectionRaw, effectiveCycle)

            val rawGender = if (genderIdx >= 0) cols.getOrNull(genderIdx)?.trim().orEmpty() else ""
            val gender = if (rawGender.equals("F", true) || rawGender.contains("fill", true) || rawGender.contains("أنثى") || rawGender.contains("انثى")) {
                "F"
            } else if (rawGender.equals("M", true) || rawGender.contains("gar", true) || rawGender.contains("ذكر")) {
                "M"
            } else {
                "F"
            }
            val normalizedRef = StudentEntity.normalizeReferenceId(refId)
            val rawBadge = unwrapCsvTextFormula(
                if (badgeIdx >= 0) cols.getOrNull(badgeIdx)?.trim().orEmpty() else ""
            )
            val finalRef = normalizedRef.ifBlank {
                rawBadge.ifBlank {
                    StudentEntity.generateNumericReferenceId(
                        gender = gender,
                        existingIds = usedRefs,
                        seedIndex = students.size + 1
                    )
                }
            }
            usedRefs.add(finalRef)
            val badge = rawBadge.ifBlank { finalRef }

            if (clsName !in classesMap) {
                val lvl = SchoolCycleConfig.resolveLevelCode(resolvedLevel, clsName, effectiveCycle)
                classesMap[clsName] = SchoolClassEntity(
                    id = classesMap.size + 1,
                    name = clsName,
                    level = lvl,
                    teacherName = "",
                    colorHex = SchoolCycleConfig.specForCode(lvl)?.colorHex
                        ?: CLASS_PALETTE[classesMap.size % CLASS_PALETTE.size]
                )
            }

            val rawParentPhone = unwrapCsvTextFormula(
                if (parentPhoneIdx >= 0) cols.getOrNull(parentPhoneIdx)?.trim().orEmpty() else ""
            )
            val normalizedParentPhone = if (rawParentPhone.isNotBlank()) {
                StudentEntity.normalizePhoneNumber(rawParentPhone)
            } else {
                ""
            }
            val rawParentName = if (parentNameIdx >= 0) cols.getOrNull(parentNameIdx)?.trim().orEmpty() else ""

            val nameClassKey = "${VectorBundleStorage.sortedTokenMatchKey(composed.ifBlank { finalRef })}|${VectorBundleStorage.normalizeMatchKey(clsName)}"
            val existingIdx = (if (normalizedRef.isNotBlank()) indexByRef[normalizedRef] else null)
                ?: indexByNameClass[nameClassKey]

            if (existingIdx != null) {
                val prev = students[existingIdx]
                students[existingIdx] = prev.copy(
                    studentUid = prev.studentUid.ifBlank { finalRef },
                    badgeCode = prev.badgeCode.ifBlank { badge },
                    parentPhone = normalizedParentPhone.ifBlank { prev.parentPhone },
                    parentName = rawParentName.ifBlank { prev.parentName }
                )
            } else {
                val newIdx = students.size
                if (normalizedRef.isNotBlank()) indexByRef[normalizedRef] = newIdx
                indexByRef[finalRef] = newIdx
                indexByNameClass[nameClassKey] = newIdx
                students.add(
                    StudentEntity(
                        id = newIdx + 1,
                        studentUid = finalRef,
                        firstName = resolvedFirst,
                        lastName = resolvedLast,
                        fullName = composed.ifBlank { finalRef },
                        className = clsName,
                        gender = gender,
                        isActive = true,
                        avatarColorHex = avatarPalette[newIdx % avatarPalette.size],
                        badgeCode = badge,
                        biometricConsent = true,
                        parentPhone = normalizedParentPhone,
                        parentName = rawParentName
                    )
                )
            }
        }

        if (students.isEmpty()) return null
        val sortedClasses = classesMap.values.sortedWith(
            compareBy(
                { SchoolCycleConfig.levelSortOrder(it.level) },
                { it.level },
                { naturalClassOrderKey(it.name) }
            )
        )
        return ParsedSchoolDb(
            classes = sortedClasses,
            students = students,
            attendance = emptyList(),
            excludedNonHalfBoardCount = excludedNonHalfBoard
        )
    }

    private fun detectCsvDelimiter(line: String): Char {
        var inQuotes = false
        var commas = 0
        var semis = 0
        var tabs = 0
        for (c in line) {
            if (c == '"') {
                inQuotes = !inQuotes
            } else if (!inQuotes) {
                when (c) {
                    ',' -> commas++
                    ';' -> semis++
                    '\t' -> tabs++
                }
            }
        }
        return when {
            semis >= commas && semis >= tabs && semis > 0 -> ';'
            tabs > commas && tabs > semis -> '\t'
            else -> ','
        }
    }

    private fun scoreHeaderRow(headers: List<String>): Int {
        var score = 0
        if (findHeaderIndex(headers, listOf("referenceid", "studentuid", "ideleve", "matricule", "uid", "ref", "رقمالتعريف", "تعريف")) >= 0) score += 2
        if (findHeaderIndex(headers, listOf("firstname", "prenom", "الاسم")) >= 0) score += 2
        if (findHeaderIndex(headers, listOf("lastname", "nom", "اللقب")) >= 0) score += 2
        if (findHeaderIndex(headers, listOf("fullname", "nomcomplet", "eleve", "studentname", "name")) >= 0) score += 2
        if (findHeaderIndex(headers, listOf("السنهالدراسيه", "السنه", "سنه", "المستويالدراسي", "المستوي", "مستوي", "niveau", "level", "year", "annee", "anneescolaire", "grade")) >= 0) score += 1
        if (findHeaderIndex(headers, listOf("classname", "classgroup", "classe", "class", "groupe", "group", "section", "division", "الفوجالتربوي", "الفوج", "فوجتربوي", "فوج", "القسمالتربوي", "القسم", "قسم", "gr")) >= 0) score += 1
        return score
    }

    private fun inferCycleForCsvRows(
        rows: List<List<String>>,
        yearIdx: Int,
        classIdx: Int,
        fallbackCycle: com.example.absence.SchoolCycle
    ): com.example.absence.SchoolCycle {
        var explicitAp = 0
        var explicitAm = 0
        var explicitAs = 0
        var hasFifth = false
        var hasFourth = false
        var hasPreschool = false

        for (cols in rows) {
            val y = if (yearIdx >= 0) SchoolCycleConfig.normalizeDigits(cols.getOrNull(yearIdx)?.trim().orEmpty()) else ""
            val s = if (classIdx >= 0 && classIdx != yearIdx) SchoolCycleConfig.normalizeDigits(cols.getOrNull(classIdx)?.trim().orEmpty()) else ""
            val combined = "$y $s"
            when {
                combined.contains("ابتدائ") || combined.contains("AP", ignoreCase = true) || Regex("""[1-5]\s*ب""").containsMatchIn(combined) -> explicitAp++
                combined.contains("متوسط") || combined.contains("AM", ignoreCase = true) || Regex("""[1-4]\s*م""").containsMatchIn(combined) -> explicitAm++
                combined.contains("ثانو") || combined.contains("AS", ignoreCase = true) || Regex("""[1-3]\s*ث""").containsMatchIn(combined) -> explicitAs++
            }
            if (y.contains("تحضير") || y.contains("تمهيد") || y.equals("PS", ignoreCase = true)) hasPreschool = true
            if (y.contains("خامس") || y == "5") hasFifth = true
            if (y.contains("رابع") || y == "4") hasFourth = true
        }

        return when {
            explicitAp > 0 && explicitAp >= explicitAm && explicitAp >= explicitAs -> com.example.absence.SchoolCycle.PRIMAIRE
            explicitAs > explicitAm && explicitAs > explicitAp -> com.example.absence.SchoolCycle.LYCEE
            explicitAm > 0 -> com.example.absence.SchoolCycle.CEM
            hasPreschool || hasFifth -> com.example.absence.SchoolCycle.PRIMAIRE
            hasFourth && fallbackCycle == com.example.absence.SchoolCycle.LYCEE -> com.example.absence.SchoolCycle.CEM
            else -> fallbackCycle
        }
    }

    internal fun naturalClassOrderKey(name: String): String {
        val norm = SchoolCycleConfig.normalizeDigits(name.trim())
        val trailing = Regex("""(\d+)\s*$""").find(norm)
        return if (trailing != null) {
            val prefix = norm.substring(0, trailing.range.first).trim()
            val num = trailing.groupValues[1].padStart(4, '0')
            "$prefix|$num"
        } else {
            "$norm|0000"
        }
    }

    private fun isHalfBoardRegime(rawRegime: String): Boolean {
        val norm = rawRegime.trim().lowercase().replace(Regex("\\s+"), " ")
        if (norm.isEmpty()) return false
        return norm.contains("نصف داخل") ||
            norm.contains("demi") ||
            norm.contains("half-board") ||
            norm.contains("half board") ||
            norm == "dp" ||
            norm == "d.p"
    }

    private fun isExcludedNonHalfBoardRegime(rawCell: String): Boolean {
        val norm = rawCell.trim().lowercase().replace(Regex("\\s+"), " ")
        if (norm.isEmpty()) return false
        if (isHalfBoardRegime(norm)) return false
        return norm.contains("خارجي") ||
            norm.contains("externe") ||
            norm.contains("extérieur") ||
            norm.contains("exterieur") ||
            (norm.contains("داخلي") && !norm.contains("نصف"))
    }

    private fun resolveLevelFromYear(
        yearRaw: String,
        fallbackCycle: com.example.absence.SchoolCycle = com.example.absence.SchoolCycle.CEM
    ): String {
        val clean = yearRaw.trim()
        if (clean.isEmpty()) return ""
        return SchoolCycleConfig.extractLevelCode(clean, fallbackCycle)
    }

    internal fun resolveCombinedClassName(
        resolvedLevel: String,
        sectionRaw: String,
        fallbackCycle: com.example.absence.SchoolCycle = com.example.absence.SchoolCycle.CEM
    ): String {
        val sec = SchoolCycleConfig.normalizeDigits(sectionRaw.trim()).replace(Regex("\\s+"), " ")
        if (sec.isEmpty()) return resolvedLevel.ifBlank { SchoolCycleConfig.defaultLevelCode(fallbackCycle) + " 1" }
        val cleanLevel = resolvedLevel.trim()

        // If section is a compact or Arabic shorthand code containing a level + group number (e.g. "1م2", "2AM 3", "4AM1")
        val shorthandMatch = Regex("""^([1-5])\s*([بمث])\s*[-_/]?\s*(\d{1,2}|[A-Za-z])$""").matchEntire(sec)
        if (shorthandMatch != null) {
            val digit = shorthandMatch.groupValues[1]
            val suffix = when (shorthandMatch.groupValues[2]) {
                "ب" -> "AP"
                "ث" -> "AS"
                else -> "AM"
            }
            val grp = shorthandMatch.groupValues[3].trimStart('0').ifEmpty { shorthandMatch.groupValues[3] }
            return "$digit$suffix $grp"
        }

        val algerianGroupMatch = Regex("""^([1-5])\s*(AP|AM|AS)\s*[-_/]?\s*(?:[A-Za-z]*\s*)?(\d{1,2})$""", RegexOption.IGNORE_CASE)
            .matchEntire(sec)
        if (algerianGroupMatch != null) {
            val digit = algerianGroupMatch.groupValues[1]
            val suffix = algerianGroupMatch.groupValues[2].uppercase()
            val grp = algerianGroupMatch.groupValues[3].trimStart('0').ifEmpty { algerianGroupMatch.groupValues[3] }
            return "$digit$suffix $grp"
        }

        if (cleanLevel.isEmpty()) {
            val detected = SchoolCycleConfig.extractLevelCode(sec, fallbackCycle)
            val trailingNum = Regex("""(\d{1,2})\s*$""").find(sec)?.groupValues?.get(1)
            return if (SchoolCycleConfig.specForCode(detected) != null && trailingNum != null && !sec.equals(detected, ignoreCase = true) && !sec.matches(Regex("^\\d{1,2}$"))) {
                val grp = trailingNum.trimStart('0').ifEmpty { trailingNum }
                "$detected $grp"
            } else {
                sec
            }
        }

        // Pure numeric section ("1", "02", "3", "6")
        if (sec.matches(Regex("^\\d{1,2}$"))) {
            val grp = sec.trimStart('0').ifEmpty { sec }
            return "$cleanLevel $grp"
        }

        // Labeled group ("فوج 2", "القسم 3", "Groupe 1", "G2", "Section 4")
        val labeledGroup = Regex("""^(?:فوج|الفوج|قسم|القسم|مجموعه|مجموعة|groupe|group|section|gr|g|cl|classe)\s*[-_:/]?\s*(\d{1,2}|[A-Za-z])$""", RegexOption.IGNORE_CASE)
            .matchEntire(sec)
        if (labeledGroup != null) {
            val grpRaw = labeledGroup.groupValues[1]
            val grp = if (grpRaw.all { it.isDigit() }) grpRaw.trimStart('0').ifEmpty { grpRaw } else grpRaw.uppercase()
            return "$cleanLevel $grp"
        }

        // Already contains the level code
        val alreadyHasLevel = sec.startsWith(cleanLevel, ignoreCase = true) ||
            YEAR_KEYWORDS.any { sec.contains(it, ignoreCase = true) }
        if (alreadyHasLevel) {
            // If it's a long Arabic label with a trailing group number (e.g. "أولى متوسط 2"), keep it clean as "1AM 2"
            val trailingNum = Regex("""(?:\s|[-_/]|فوج|قسم|م)(\d{1,2})\s*$""").find(sec)?.groupValues?.get(1)
            if (trailingNum != null && SchoolCycleConfig.specForCode(cleanLevel) != null) {
                val grp = trailingNum.trimStart('0').ifEmpty { trailingNum }
                return "$cleanLevel $grp"
            }
            return sec
        }

        return "$cleanLevel $sec"
    }

    private fun resolveClassFromColumns(cols: List<String>): Pair<String, String> {
        val normalizedCols = cols.map { SchoolCycleConfig.normalizeDigits(it.trim()) }
        val levelCell = normalizedCols.firstOrNull { cell ->
            YEAR_KEYWORDS.any { cell.contains(it, ignoreCase = true) }
        }.orEmpty()
        val level = SchoolCycleConfig.extractLevelCode(levelCell)

        // Try direct section token ("1", "02", "فوج 3", "قسم 2", "G1") or embedded group after level ("1م2", "2AM 3")
        val directSection = normalizedCols.firstOrNull { cell ->
            cell != levelCell && cell.matches(Regex("^\\d{1,2}$"))
        }?.trimStart('0')?.ifEmpty { "0" }
            ?: normalizedCols.firstNotNullOfOrNull { cell ->
                Regex("""^(?:فوج|الفوج|قسم|القسم|groupe|group|section|gr|g)\s*[-_:/]?\s*(\d{1,2})$""", RegexOption.IGNORE_CASE)
                    .matchEntire(cell)?.groupValues?.get(1)?.trimStart('0')?.ifEmpty { "0" }
            }
            ?: normalizedCols.firstNotNullOfOrNull { cell ->
                Regex("""^[1-5]\s*(?:AP|AM|AS|ب|م|ث)\s*[-_/]?\s*(\d{1,2})$""", RegexOption.IGNORE_CASE)
                    .matchEntire(cell)?.groupValues?.get(1)?.trimStart('0')?.ifEmpty { "0" }
            }
            ?: if (levelCell.isNotBlank()) {
                Regex("""(?:\s|[-_/])(\d{1,2})\s*$""").find(levelCell)?.groupValues?.get(1)?.trimStart('0')?.ifEmpty { "0" }
            } else {
                null
            }

        val className = if (!directSection.isNullOrBlank()) "$level $directSection" else level
        return level to className
    }

    private fun extractStreams(rawPdf: String): List<ByteArray> {
        val result = ArrayList<ByteArray>()
        var idx = 0
        while (idx < rawPdf.length) {
            val sStart = rawPdf.indexOf("stream", idx)
            if (sStart < 0) break
            var dataStart = sStart + 6
            if (dataStart < rawPdf.length && rawPdf[dataStart] == '\r') dataStart++
            if (dataStart < rawPdf.length && rawPdf[dataStart] == '\n') {
                dataStart++
            } else {
                idx = sStart + 6
                continue
            }
            val sEnd = rawPdf.indexOf("endstream", dataStart)
            if (sEnd < 0) break
            var trimmedEnd = sEnd
            if (trimmedEnd > dataStart && rawPdf[trimmedEnd - 1] == '\n') trimmedEnd--
            if (trimmedEnd > dataStart && rawPdf[trimmedEnd - 1] == '\r') trimmedEnd--
            if (trimmedEnd > dataStart) {
                result.add(rawPdf.substring(dataStart, trimmedEnd).toByteArray(Charsets.ISO_8859_1))
            }
            idx = sEnd + 9
        }
        return result
    }

    private fun decompressStreamOrRaw(chunk: ByteArray): String? {
        val inflater = Inflater()
        val decompressed = runCatching {
            inflater.setInput(chunk)
            val out = ByteArrayOutputStream(chunk.size * 2)
            val buf = ByteArray(8192)
            while (!inflater.finished()) {
                val count = inflater.inflate(buf)
                if (count == 0) {
                    if (inflater.needsInput() || inflater.needsDictionary()) break
                } else {
                    out.write(buf, 0, count)
                }
            }
            out.toByteArray().takeIf { it.isNotEmpty() }?.toString(Charsets.ISO_8859_1)
        }.getOrNull()
        inflater.end()
        if (decompressed != null) return decompressed

        val asText = chunk.toString(Charsets.ISO_8859_1)
        return if (asText.contains("beginbfchar") || asText.contains("BT")) asText else null
    }

    private fun parseToUnicodeCMap(dec: String, outMap: MutableMap<Int, String>) {
        val bfCharRegex = Regex("beginbfchar\\s*(.*?)\\s*endbfchar", RegexOption.DOT_MATCHES_ALL)
        val pairRegex = Regex("<([0-9A-Fa-f]+)>\\s*<([0-9A-Fa-f]+)>")
        bfCharRegex.findAll(dec).forEach { blk ->
            pairRegex.findAll(blk.groupValues[1]).forEach { m ->
                val src = m.groupValues[1].toIntOrNull(16) ?: return@forEach
                outMap[src] = decodeUtf16Hex(m.groupValues[2])
            }
        }

        val bfRangeRegex = Regex("beginbfrange\\s*(.*?)\\s*endbfrange", RegexOption.DOT_MATCHES_ALL)
        val rangeSingleRegex = Regex("^\\s*<([0-9A-Fa-f]+)>\\s*<([0-9A-Fa-f]+)>\\s*<([0-9A-Fa-f]+)>")
        val rangeArrayRegex = Regex("^\\s*<([0-9A-Fa-f]+)>\\s*<([0-9A-Fa-f]+)>\\s*\\[(.*?)]")
        val hexTokenRegex = Regex("<([0-9A-Fa-f]+)>")

        bfRangeRegex.findAll(dec).forEach { blk ->
            blk.groupValues[1].lineSequence().forEach { line ->
                val m1 = rangeSingleRegex.find(line)
                if (m1 != null) {
                    val s0 = m1.groupValues[1].toIntOrNull(16) ?: return@forEach
                    val s1 = m1.groupValues[2].toIntOrNull(16) ?: return@forEach
                    val dstHex = m1.groupValues[3]
                    if (dstHex.length >= 4) {
                        val prefix = if (dstHex.length > 4) decodeUtf16Hex(dstHex.dropLast(4)) else ""
                        val d0 = dstHex.takeLast(4).toIntOrNull(16) ?: 0
                        for (k in s0..s1) {
                            outMap[k] = prefix + Char(d0 + (k - s0))
                        }
                    }
                } else {
                    val m2 = rangeArrayRegex.find(line)
                    if (m2 != null) {
                        val s0 = m2.groupValues[1].toIntOrNull(16) ?: return@forEach
                        val s1 = m2.groupValues[2].toIntOrNull(16) ?: return@forEach
                        val vals = hexTokenRegex.findAll(m2.groupValues[3]).map { it.groupValues[1] }.toList()
                        for ((idx, k) in (s0..s1).withIndex()) {
                            if (idx < vals.size) {
                                outMap[k] = decodeUtf16Hex(vals[idx])
                            }
                        }
                    }
                }
            }
        }
    }

    private fun decodeUtf16Hex(hex: String): String {
        val sb = StringBuilder(hex.length / 4)
        var i = 0
        while (i + 4 <= hex.length) {
            val code = hex.substring(i, i + 4).toIntOrNull(16) ?: 0x20
            sb.append(Char(code))
            i += 4
        }
        return sb.toString()
    }

    private fun parseBtTextItems(dec: String, cmap: Map<Int, String>): List<PdfTextItem> {
        val items = ArrayList<PdfTextItem>()
        val btRegex = Regex("BT(.*?)ET", RegexOption.DOT_MATCHES_ALL)
        val tmRegex = Regex("[\\d.-]+\\s+[\\d.-]+\\s+[\\d.-]+\\s+[\\d.-]+\\s+([\\d.-]+)\\s+([\\d.-]+)\\s+Tm")
        val opRegex = Regex("<([0-9A-Fa-f]+)>\\s*Tj|\\(([^)]*)\\)\\s*Tj|\\[(.*?)]\\s*TJ", RegexOption.DOT_MATCHES_ALL)
        val subRegex = Regex("<([0-9A-Fa-f]+)>|\\(([^)]*)\\)")

        btRegex.findAll(dec).forEach { btMatch ->
            val bt = btMatch.groupValues[1]
            val tm = tmRegex.find(bt) ?: return@forEach
            val x = tm.groupValues[1].toFloatOrNull() ?: return@forEach
            val y = tm.groupValues[2].toFloatOrNull() ?: return@forEach
            val sb = StringBuilder()

            opRegex.findAll(bt).forEach { op ->
                val hexTj = op.groupValues[1]
                val litTj = op.groupValues[2]
                val arrTj = op.groupValues[3]
                when {
                    hexTj.isNotEmpty() -> appendMappedHex(hexTj, cmap, sb)
                    litTj.isNotEmpty() -> sb.append(litTj)
                    arrTj.isNotEmpty() -> {
                        subRegex.findAll(arrTj).forEach { sub ->
                            val subHex = sub.groupValues[1]
                            val subLit = sub.groupValues[2]
                            if (subHex.isNotEmpty()) appendMappedHex(subHex, cmap, sb)
                            else if (subLit.isNotEmpty()) sb.append(subLit)
                        }
                    }
                }
            }

            var txt = sb.toString().trim()
            if (txt.isNotEmpty()) {
                if (ARABIC_CHAR_REGEX.containsMatchIn(txt)) {
                    txt = txt.reversed().replace(Regex("\\s+"), " ").trim()
                }
                items.add(PdfTextItem(x = x, y = y, text = txt))
            }
        }
        return items
    }

    private fun appendMappedHex(hex: String, cmap: Map<Int, String>, sb: StringBuilder) {
        var i = 0
        while (i + 4 <= hex.length) {
            val gid = hex.substring(i, i + 4).toIntOrNull(16)
            if (gid != null) {
                sb.append(cmap[gid] ?: "")
            }
            i += 4
        }
    }

    private fun splitCsvLine(line: String, delimiter: Char): List<String> {
        val out = ArrayList<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                    cur.append('"')
                    i += 2
                    continue
                }
                inQuotes = !inQuotes
            } else if (c == delimiter && !inQuotes) {
                out.add(cur.toString().trim())
                cur.setLength(0)
            } else {
                cur.append(c)
            }
            i++
        }
        out.add(cur.toString().trim())
        return out
    }

    private fun unwrapCsvTextFormula(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.startsWith("=\"") && trimmed.endsWith("\"") && trimmed.length >= 3) {
            trimmed.substring(2, trimmed.length - 1).trim()
        } else {
            trimmed
        }
    }

    private fun normalizeHeader(raw: String): String =
        raw.removePrefix("\uFEFF")
            .replace(Regex("[\\u200B-\\u200F\\u202A-\\u202E\\u2066-\\u2069\\u00A0\\u064B-\\u065F\\u0670\\u0640]"), "")
            .trim()
            .lowercase()
            .replace(Regex("[_\\-\\s.'’°:/]"), "")
            .replace("é", "e")
            .replace("è", "e")
            .replace("ê", "e")
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("ة", "ه")
            .replace("ى", "ي")

    private fun findHeaderIndex(headers: List<String>, candidates: List<String>): Int {
        for (c in candidates) {
            val exact = headers.indexOfFirst { it == c }
            if (exact >= 0) return exact
        }
        for (c in candidates) {
            val partial = headers.indexOfFirst { it.contains(c) }
            if (partial >= 0) return partial
        }
        return -1
    }
}
