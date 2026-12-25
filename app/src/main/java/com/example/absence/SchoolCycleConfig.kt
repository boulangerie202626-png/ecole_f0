package com.example.absence

import java.util.Locale

/**
 * Official Algerian school cycles and their canonical study levels.
 *
 * Strictly separates a **Niveau** (year of study, e.g. `2AM`, `5AP`, `1AS`, `PS`)
 * from a **Classe** (student group/section, e.g. `2AM4`, `3AM1`, `4AM2`, `2AM 4`).
 */
enum class SchoolCycle(val code: String) {
    PRIMAIRE("PRIMAIRE"),
    CEM("CEM"),
    LYCEE("LYCEE");

    fun label(language: String): String = when (language.uppercase(Locale.ROOT)) {
        "AR" -> when (this) {
            PRIMAIRE -> "الابتدائي"
            CEM -> "المتوسط"
            LYCEE -> "الثانوي"
        }
        "EN" -> when (this) {
            PRIMAIRE -> "Primary"
            CEM -> "Middle (CEM)"
            LYCEE -> "High School"
        }
        else -> when (this) {
            PRIMAIRE -> "Primaire"
            CEM -> "CEM (Moyen)"
            LYCEE -> "Lycée"
        }
    }

    fun shortLabel(language: String): String = when (language.uppercase(Locale.ROOT)) {
        "AR" -> when (this) {
            PRIMAIRE -> "ابتدائي"
            CEM -> "متوسط"
            LYCEE -> "ثانوي"
        }
        "EN" -> when (this) {
            PRIMAIRE -> "Primary"
            CEM -> "CEM"
            LYCEE -> "High"
        }
        else -> when (this) {
            PRIMAIRE -> "Primaire"
            CEM -> "CEM"
            LYCEE -> "Lycée"
        }
    }

    fun levelCount(includePreschool: Boolean): Int = when (this) {
        PRIMAIRE -> if (includePreschool) 6 else 5
        CEM -> 4
        LYCEE -> 3
    }

    companion object {
        fun fromCode(raw: String?): SchoolCycle {
            val norm = raw?.trim()?.uppercase(Locale.ROOT).orEmpty()
            return when {
                norm.contains("PRIM") || norm == "AP" -> PRIMAIRE
                norm.contains("LYC") || norm.contains("SEC") || norm == "AS" -> LYCEE
                else -> CEM
            }
        }
    }
}

data class FixedLevelSpec(
    val code: String,
    val labelFr: String,
    val labelAr: String,
    val labelEn: String,
    val displayOrder: Int,
    val colorHex: Long
) {
    fun label(language: String): String = when (language.uppercase(Locale.ROOT)) {
        "AR" -> labelAr
        "EN" -> labelEn
        else -> labelFr
    }
}

object SchoolCycleConfig {

    const val PRESCHOOL_CODE = "PS"

    private val PRESCHOOL_SPEC = FixedLevelSpec(
        code = PRESCHOOL_CODE,
        labelFr = "Préscolaire",
        labelAr = "القسم التحضيري",
        labelEn = "Preschool",
        displayOrder = 0,
        colorHex = 0xFFEC4899L
    )

    private val PRIMAIRE_SPECS = listOf(
        FixedLevelSpec("1AP", "1ère Année Primaire", "السنة الأولى ابتدائي", "1st Primary Year", 1, 0xFFEA580CL),
        FixedLevelSpec("2AP", "2ème Année Primaire", "السنة الثانية ابتدائي", "2nd Primary Year", 2, 0xFF3B82F6L),
        FixedLevelSpec("3AP", "3ème Année Primaire", "السنة الثالثة ابتدائي", "3rd Primary Year", 3, 0xFF22C55EL),
        FixedLevelSpec("4AP", "4ème Année Primaire", "السنة الرابعة ابتدائي", "4th Primary Year", 4, 0xFFF59E0BL),
        FixedLevelSpec("5AP", "5ème Année Primaire", "السنة الخامسة ابتدائي", "5th Primary Year", 5, 0xFF9333EAL)
    )

    private val CEM_SPECS = listOf(
        FixedLevelSpec("1AM", "1ère Année Moyenne", "السنة الأولى متوسط", "1st Middle Year", 1, 0xFFEA580CL),
        FixedLevelSpec("2AM", "2ème Année Moyenne", "السنة الثانية متوسط", "2nd Middle Year", 2, 0xFF3B82F6L),
        FixedLevelSpec("3AM", "3ème Année Moyenne", "السنة الثالثة متوسط", "3rd Middle Year", 3, 0xFF22C55EL),
        FixedLevelSpec("4AM", "4ème Année Moyenne", "السنة الرابعة متوسط", "4th Middle Year", 4, 0xFF9333EAL)
    )

    private val LYCEE_SPECS = listOf(
        FixedLevelSpec("1AS", "1ère Année Secondaire", "السنة الأولى ثانوي", "1st High Year", 1, 0xFFEA580CL),
        FixedLevelSpec("2AS", "2ème Année Secondaire", "السنة الثانية ثانوي", "2nd High Year", 2, 0xFF3B82F6L),
        FixedLevelSpec("3AS", "3ème Année Secondaire", "السنة الثالثة ثانوي", "3rd High Year", 3, 0xFF9333EAL)
    )

    private val ALL_SPECS_BY_CODE: Map<String, FixedLevelSpec> =
        (listOf(PRESCHOOL_SPEC) + PRIMAIRE_SPECS + CEM_SPECS + LYCEE_SPECS).associateBy { it.code }

    // Matches compact or separated Algerian codes: "2AM4", "3AM 1", "4AM-2", "5AP3", "1AS2", "2AM G4"
    private val ALGERIAN_LEVEL_REGEX = Regex("""^([1-5])\s*(AP|AM|AS)(?:\s*[-_/]?\s*(?:[A-Z]*\d*.*))?$""", RegexOption.IGNORE_CASE)
    private val EMBEDDED_ALGERIAN_LEVEL_REGEX = Regex("""([1-5])\s*(AP|AM|AS)""", RegexOption.IGNORE_CASE)

    // Matches Arabic shorthand Algerian codes: "1م1", "2م 3", "3ب2", "1ث4" (ب=AP, م=AM, ث=AS)
    private val ARABIC_SHORTHAND_REGEX = Regex("""^([1-5])\s*([بمث])(?:\s*[-_/]?\s*(.*))?$""")
    private val EMBEDDED_ARABIC_SHORTHAND_REGEX = Regex("""(?<!\d)([1-5])\s*([بمث])(?=\s*[-_/]?\s*\d|\s|$)""")

    // Matches French primary codes: CP, CE1, CE2, CM1, CM2 (with optional group suffix like "CP1", "CE2 A")
    private val FRENCH_LEVEL_REGEX = Regex("""^(CP|CE1|CE2|CM1|CM2)(?:\s*[-_/]?\s*(.*))?$""", RegexOption.IGNORE_CASE)

    // Matches Preschool codes: PS, PS1, PRE, PRE1, PRESCO, Préscolaire, تحضيري, تمهيدي
    private val PRESCHOOL_REGEX = Regex(
        """^(PS|PRE|PRÉ|PRESCO|PRESCOLAIRE|PRÉSCOLAIRE|GS|MS)(?:\s*[-_/]?\s*\d.*)?$""",
        RegexOption.IGNORE_CASE
    )

    // Matches shorthand French year labels: "1ère AM 4", "2eme AP 1", "3e AS 2", "1ERE MOYENNE 3"
    private val FRENCH_ORDINAL_REGEX = Regex(
        """^([1-5])\s*(?:ère|ere|ème|eme|e|er)?\s*(?:ann[eé]e\s*)?(prim(?:aire)?|moy(?:en(?:ne)?)?|sec(?:ondaire)?|ap|am|as)""",
        RegexOption.IGNORE_CASE
    )

    /**
     * Converts Arabic-Indic (`٠`..`٩`) and Extended Arabic-Indic (`۰`..`۹`) digits to ASCII `0`..`9`.
     */
    fun normalizeDigits(raw: String): String {
        if (raw.isEmpty()) return raw
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
                in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun levelsForCycle(cycle: SchoolCycle, includePreschool: Boolean = false): List<FixedLevelSpec> {
        return when (cycle) {
            SchoolCycle.PRIMAIRE -> if (includePreschool) {
                listOf(PRESCHOOL_SPEC) + PRIMAIRE_SPECS
            } else {
                PRIMAIRE_SPECS
            }
            SchoolCycle.CEM -> CEM_SPECS
            SchoolCycle.LYCEE -> LYCEE_SPECS
        }
    }

    fun validLevelCodesForCycle(cycle: SchoolCycle, includePreschool: Boolean = false): Set<String> =
        levelsForCycle(cycle, includePreschool).map { it.code }.toSet()

    fun defaultLevelCode(cycle: SchoolCycle): String = when (cycle) {
        SchoolCycle.PRIMAIRE -> "1AP"
        SchoolCycle.CEM -> "1AM"
        SchoolCycle.LYCEE -> "1AS"
    }

    fun specForCode(code: String): FixedLevelSpec? =
        ALL_SPECS_BY_CODE[code.trim().uppercase(Locale.ROOT)]

    fun displayLevelLabel(code: String, language: String = "FR"): String {
        val normalized = extractLevelCode(code)
        val spec = ALL_SPECS_BY_CODE[normalized]
        return spec?.label(language) ?: normalized.ifBlank { code.trim() }
    }

    fun levelSortOrder(code: String): Int {
        val normalized = extractLevelCode(code)
        return ALL_SPECS_BY_CODE[normalized]?.displayOrder ?: 99
    }

    fun colorHexForLevel(code: String): Long {
        val normalized = extractLevelCode(code)
        return ALL_SPECS_BY_CODE[normalized]?.colorHex ?: 0xFF8B5CF6L
    }

    /**
     * Extracts the canonical level code from a class name or raw level value.
     *
     * Examples:
     * - `"2AM4"` -> `"2AM"`
     * - `"3AM1"` -> `"3AM"`
     * - `"4AM2"` -> `"4AM"`
     * - `"2AM 4"` -> `"2AM"`
     * - `"5AP3"` -> `"5AP"`
     * - `"1AS2"` -> `"1AS"`
     * - `"PS1"` / `"تحضيري"` -> `"PS"`
     * - `"السنة الثانية متوسط"` -> `"2AM"`
     * - `"السنة الرابعة ابتدائي"` -> `"4AP"`
     */
    fun extractLevelCode(
        rawValue: String?,
        fallbackCycle: SchoolCycle = SchoolCycle.CEM
    ): String {
        val clean = normalizeDigits(rawValue?.trim()?.replace(Regex("\\s+"), " ").orEmpty())
        if (clean.isEmpty()) return defaultLevelCode(fallbackCycle)

        // Normalize leading Arabic / superscript digits or separators
        val upper = clean.uppercase(Locale.ROOT)

        // 1. Preschool markers (FR / EN / AR)
        if (PRESCHOOL_REGEX.matches(upper) ||
            clean.contains("تحضير") ||
            clean.contains("تمهيد") ||
            clean.contains("préscol", ignoreCase = true) ||
            clean.contains("prescol", ignoreCase = true) ||
            clean.contains("preschool", ignoreCase = true)
        ) {
            return PRESCHOOL_CODE
        }

        // 2. Direct Algerian compact/spaced code at start: "2AM4", "3AM 1", "4AM-2", "5AP2", "1AS1"
        ALGERIAN_LEVEL_REGEX.matchEntire(upper)?.let { match ->
            val digit = match.groupValues[1].toIntOrNull() ?: 1
            val suffix = match.groupValues[2].uppercase(Locale.ROOT)
            if (isValidDigitForSuffix(digit, suffix)) {
                return "$digit$suffix"
            }
        }

        // 2b. Arabic shorthand codes: "1م1", "2م 3", "3ب2", "1ث4" (ب=AP, م=AM, ث=AS)
        ARABIC_SHORTHAND_REGEX.matchEntire(clean)?.let { match ->
            val digit = match.groupValues[1].toIntOrNull() ?: 1
            val suffix = when (match.groupValues[2]) {
                "ب" -> "AP"
                "ث" -> "AS"
                else -> "AM"
            }
            if (isValidDigitForSuffix(digit, suffix)) {
                return "$digit$suffix"
            }
        }

        // 3. French ordinal forms: "2ème Année Moyenne", "3e AM 1", "1ère primaire"
        FRENCH_ORDINAL_REGEX.find(clean)?.let { match ->
            val digit = match.groupValues[1].toIntOrNull() ?: 1
            val kind = match.groupValues[2].lowercase(Locale.ROOT)
            val suffix = when {
                kind.startsWith("prim") || kind == "ap" -> "AP"
                kind.startsWith("sec") || kind == "as" -> "AS"
                else -> "AM"
            }
            if (isValidDigitForSuffix(digit, suffix)) {
                return "$digit$suffix"
            }
        }

        // 4. Embedded Algerian code anywhere in string: e.g. "Groupe 2AM4", "Classe 3AM1"
        EMBEDDED_ALGERIAN_LEVEL_REGEX.find(upper)?.let { match ->
            val digit = match.groupValues[1].toIntOrNull() ?: 1
            val suffix = match.groupValues[2].uppercase(Locale.ROOT)
            if (isValidDigitForSuffix(digit, suffix)) {
                return "$digit$suffix"
            }
        }

        // 4b. Embedded Arabic shorthand code: e.g. "قسم 2م1", "فوج 3ب2"
        EMBEDDED_ARABIC_SHORTHAND_REGEX.find(clean)?.let { match ->
            val digit = match.groupValues[1].toIntOrNull() ?: 1
            val suffix = when (match.groupValues[2]) {
                "ب" -> "AP"
                "ث" -> "AS"
                else -> "AM"
            }
            if (isValidDigitForSuffix(digit, suffix)) {
                return "$digit$suffix"
            }
        }

        // 5. Arabic year expressions (e.g. "السنة الثانية متوسط", "الرابعة ابتدائي", "ثالثة ثانوي")
        val arabicDigit = when {
            clean.contains("خامس") -> 5
            clean.contains("رابع") -> 4
            clean.contains("ثالث") -> 3
            clean.contains("ثان") -> 2
            clean.contains("أول") || clean.contains("اول") -> 1
            else -> null
        }
        if (arabicDigit != null) {
            val suffix = when {
                clean.contains("ابتدائ") -> "AP"
                clean.contains("ثانو") -> "AS"
                clean.contains("متوسط") -> "AM"
                else -> when (fallbackCycle) {
                    SchoolCycle.PRIMAIRE -> "AP"
                    SchoolCycle.LYCEE -> "AS"
                    SchoolCycle.CEM -> "AM"
                }
            }
            if (isValidDigitForSuffix(arabicDigit, suffix)) {
                return "$arabicDigit$suffix"
            }
        }

        // 6. French primary level codes: CP, CE1, CE2, CM1, CM2
        FRENCH_LEVEL_REGEX.matchEntire(upper)?.let { match ->
            return when (match.groupValues[1].uppercase(Locale.ROOT)) {
                "CP" -> if (fallbackCycle == SchoolCycle.PRIMAIRE) "1AP" else "CP"
                "CE1" -> if (fallbackCycle == SchoolCycle.PRIMAIRE) "2AP" else "CE1"
                "CE2" -> if (fallbackCycle == SchoolCycle.PRIMAIRE) "3AP" else "CE2"
                "CM1" -> if (fallbackCycle == SchoolCycle.PRIMAIRE) "4AP" else "CM1"
                "CM2" -> if (fallbackCycle == SchoolCycle.PRIMAIRE) "5AP" else "CM2"
                else -> match.groupValues[1].uppercase(Locale.ROOT)
            }
        }

        // 7. Pure single year digit ("1".."5")
        if (clean.matches(Regex("^[1-5]$"))) {
            val digit = clean.toInt()
            val suffix = when (fallbackCycle) {
                SchoolCycle.PRIMAIRE -> "AP"
                SchoolCycle.LYCEE -> "AS"
                SchoolCycle.CEM -> "AM"
            }
            if (isValidDigitForSuffix(digit, suffix)) {
                return "$digit$suffix"
            }
        }

        // 8. Generic fallback: strip trailing group digits after a space or dash
        val token = clean.substringBefore(" ").substringBefore("-").trim().uppercase(Locale.ROOT)
        return token.ifBlank { defaultLevelCode(fallbackCycle) }
    }

    /**
     * Resolves a canonical level code prioritizing [rawLevel] when it looks valid,
     * and normalizing compact forms like `"3AM1"` -> `"3AM"`.
     */
    fun resolveLevelCode(
        rawLevel: String?,
        className: String?,
        fallbackCycle: SchoolCycle = SchoolCycle.CEM
    ): String {
        val cleanLevel = rawLevel?.trim().orEmpty()
        if (cleanLevel.isNotEmpty()) {
            val fromLevel = extractLevelCode(cleanLevel, fallbackCycle)
            if (fromLevel in ALL_SPECS_BY_CODE) return fromLevel
            // If rawLevel itself was something non-standard like "1" or blankish, prefer className if more specific
            val cleanClass = className?.trim().orEmpty()
            if (cleanClass.isNotEmpty()) {
                val fromClass = extractLevelCode(cleanClass, fallbackCycle)
                if (fromClass in ALL_SPECS_BY_CODE) return fromClass
            }
            return fromLevel
        }
        return extractLevelCode(className, fallbackCycle)
    }

    /**
     * Attempts to detect the school cycle from imported class/level names.
     */
    fun detectCycleFromNames(names: Iterable<String>): Pair<SchoolCycle, Boolean>? {
        var countAp = 0
        var countAm = 0
        var countAs = 0
        var hasPreschool = false

        names.forEach { raw ->
            val code = extractLevelCode(raw)
            when {
                code == PRESCHOOL_CODE -> hasPreschool = true
                code.endsWith("AP") -> countAp++
                code.endsWith("AM") -> countAm++
                code.endsWith("AS") -> countAs++
            }
        }

        return when {
            countAp == 0 && countAm == 0 && countAs == 0 && !hasPreschool -> null
            countAp >= countAm && countAp >= countAs && (countAp > 0 || hasPreschool) ->
                SchoolCycle.PRIMAIRE to hasPreschool
            countAs > countAm -> SchoolCycle.LYCEE to false
            else -> SchoolCycle.CEM to false
        }
    }

    private fun isValidDigitForSuffix(digit: Int, suffix: String): Boolean = when (suffix) {
        "AP" -> digit in 1..5
        "AM" -> digit in 1..4
        "AS" -> digit in 1..3
        else -> false
    }
}
