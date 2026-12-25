package com.example.absence

import com.example.data.local.PdfRosterParser
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.absence.LevelEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CemLevelsAndRosterTest {

    @Test
    fun extractLevelCode_supportsArabicShorthandAndArabicDigits() {
        assertEquals("1AM", SchoolCycleConfig.extractLevelCode("1م1"))
        assertEquals("2AM", SchoolCycleConfig.extractLevelCode("2م 3"))
        assertEquals("3AM", SchoolCycleConfig.extractLevelCode("٣م٢"))
        assertEquals("4AM", SchoolCycleConfig.extractLevelCode("4م1"))
        assertEquals("3AP", SchoolCycleConfig.extractLevelCode("3ب2"))
        assertEquals("1AS", SchoolCycleConfig.extractLevelCode("1ث4"))
        assertEquals("2AM", SchoolCycleConfig.extractLevelCode("قسم 2م1"))
        assertEquals("1AM", SchoolCycleConfig.extractLevelCode("السنة الأولى متوسط"))
        assertEquals("4AM", SchoolCycleConfig.extractLevelCode("السنة الرابعة متوسط"))

        val detected = SchoolCycleConfig.detectCycleFromNames(listOf("1م1", "2م 3", "3AM 2", "4AM1"))
        assertEquals(SchoolCycle.CEM to false, detected)
    }

    @Test
    fun parseCsvRoster_arabicHeadersProduceFourCemLevelsAndMultipleClassesPerLevel() {
        val csv = buildString {
            appendLine("رقم التعريف;اللقب;الاسم;الجنس;السنة;الفوج")
            appendLine("100000000001;بن علي;أمين;ذكر;السنة الأولى متوسط;1")
            appendLine("100000000002;بوزيد;سارة;أنثى;السنة الأولى متوسط;2")
            appendLine("100000000003;قاسمي;ياسين;ذكر;السنة الثانية متوسط;فوج 1")
            appendLine("100000000004;مرابط;ليلى;أنثى;السنة الثانية متوسط;فوج 2")
            appendLine("100000000005;حداد;كريم;ذكر;السنة الثالثة متوسط;3م1")
            appendLine("100000000006;بلقاسم;مريم;أنثى;السنة الثالثة متوسط;3م2")
            appendLine("100000000007;سعدي;عمر;ذكر;السنة الرابعة متوسط;01")
            appendLine("100000000008;شريف;نور;أنثى;السنة الرابعة متوسط;02")
        }

        val parsed = PdfRosterParser.parseCsvRoster(csv)
        assertNotNull(parsed)
        val result = parsed!!

        assertEquals(8, result.students.size)
        val levels = result.classes.map { it.level }.distinct().sorted()
        assertEquals(listOf("1AM", "2AM", "3AM", "4AM"), levels)
        assertEquals(8, result.classes.size)
        assertTrue(result.classes.count { it.level == "1AM" } == 2)
        assertTrue(result.classes.count { it.level == "2AM" } == 2)
        assertTrue(result.classes.count { it.level == "3AM" } == 2)
        assertTrue(result.classes.count { it.level == "4AM" } == 2)
        assertEquals(
            setOf("1AM 1", "1AM 2", "2AM 1", "2AM 2", "3AM 1", "3AM 2", "4AM 1", "4AM 2"),
            result.classes.map { it.name }.toSet()
        )
    }

    @Test
    fun buildLevelSummaries_ignoresStaleSixPrimaryLevelsWhenClassesAreFourLevelCem() {
        val staleSixLevels = listOf(
            LevelEntity(code = "PS", label = "Préscolaire", displayOrder = 0, colorHex = 0xFFEC4899L),
            LevelEntity(code = "1AP", label = "1ère Année Primaire", displayOrder = 1, colorHex = 0xFFEA580CL),
            LevelEntity(code = "2AP", label = "2ème Année Primaire", displayOrder = 2, colorHex = 0xFF3B82F6L),
            LevelEntity(code = "3AP", label = "3ème Année Primaire", displayOrder = 3, colorHex = 0xFF22C55EL),
            LevelEntity(code = "4AP", label = "4ème Année Primaire", displayOrder = 4, colorHex = 0xFFF59E0BL),
            LevelEntity(code = "5AP", label = "5ème Année Primaire", displayOrder = 5, colorHex = 0xFF9333EAL)
        )

        val cemClasses = listOf(
            SchoolClassEntity(1, "1AM 1", "1AM", "", 0xFF3B82F6L),
            SchoolClassEntity(2, "1AM 2", "1AM", "", 0xFF3B82F6L),
            SchoolClassEntity(3, "2AM 1", "2AM", "", 0xFF22C55EL),
            SchoolClassEntity(4, "2AM 2", "2AM", "", 0xFF22C55EL),
            SchoolClassEntity(5, "3AM 1", "3AM", "", 0xFFF59E0BL),
            SchoolClassEntity(6, "4AM 1", "4AM", "", 0xFF9333EAL)
        )
        val students = cemClasses.mapIndexed { idx, cls ->
            StudentEntity(
                id = idx + 1,
                studentUid = "S${idx + 1}",
                firstName = "E${idx + 1}",
                lastName = "T${idx + 1}",
                fullName = "E${idx + 1} T${idx + 1}",
                className = cls.name,
                gender = "M",
                badgeCode = "S${idx + 1}"
            )
        }

        val cards = AbsenceAnalytics.buildClassCallCards(
            classes = cemClasses,
            students = students,
            callsForDateSession = emptyList(),
            recordsForDateSession = emptyList(),
            session = null,
            selectedDateKey = "2026-12-24",
            todayDateKey = "2026-12-24",
            nowMinutesFromMidnight = 600
        )

        val summaries = AbsenceAnalytics.buildLevelSummaries(staleSixLevels, cards)
        assertEquals(listOf("1AM", "2AM", "3AM", "4AM"), summaries.map { it.levelCode })
        assertEquals(2, summaries.first { it.levelCode == "1AM" }.totalClasses)
        assertEquals(2, summaries.first { it.levelCode == "2AM" }.totalClasses)
        assertEquals(1, summaries.first { it.levelCode == "3AM" }.totalClasses)
        assertEquals(1, summaries.first { it.levelCode == "4AM" }.totalClasses)
    }

    @Test
    fun parseCsvRoster_realAttachedCsvProducesFourLevelsTwentyFourClassesAnd641Students() {
        val candidates = listOf(
            java.io.File("../public/assets/aistudio/liste-demi-p2026_3c3b89bd.csv"),
            java.io.File("public/assets/aistudio/liste-demi-p2026_3c3b89bd.csv"),
            java.io.File("/app/applet/public/assets/aistudio/liste-demi-p2026_3c3b89bd.csv")
        )
        val csvFile = candidates.firstOrNull { it.exists() }
        assertNotNull("Real attached CSV file must exist for verification", csvFile)
        val rawText = csvFile!!.readText(Charsets.UTF_8)

        val parsed = PdfRosterParser.parseCsvRoster(rawText)
        assertNotNull(parsed)
        val result = parsed!!

        assertEquals(641, result.students.size)
        assertEquals(0, result.excludedNonHalfBoardCount)
        assertEquals(24, result.classes.size)
        assertEquals(listOf("1AM", "2AM", "3AM", "4AM"), result.classes.map { it.level }.distinct())
        assertEquals(6, result.classes.count { it.level == "1AM" })
        assertEquals(6, result.classes.count { it.level == "2AM" })
        assertEquals(6, result.classes.count { it.level == "3AM" })
        assertEquals(6, result.classes.count { it.level == "4AM" })

        val expectedClasses = listOf("1AM", "2AM", "3AM", "4AM").flatMap { lvl ->
            (1..6).map { sec -> "$lvl $sec" }
        }
        assertEquals(expectedClasses, result.classes.map { it.name })

        // Missing parent phone column must stay cleanly empty without breaking import
        assertTrue(result.students.all { it.parentPhone.isEmpty() })
        assertTrue(result.students.all { it.className in expectedClasses })
        assertTrue(result.students.all { it.studentUid.length == 16 })

        // Exact roll-call summary cards: 4 levels x 6 classes = 641 students
        val cards = AbsenceAnalytics.buildClassCallCards(
            classes = result.classes,
            students = result.students,
            callsForDateSession = emptyList(),
            recordsForDateSession = emptyList(),
            session = null,
            selectedDateKey = "2026-12-25",
            todayDateKey = "2026-12-25",
            nowMinutesFromMidnight = 600
        )
        assertEquals(24, cards.size)
        val summaries = AbsenceAnalytics.buildLevelSummaries(emptyList(), cards)
        assertEquals(listOf("1AM", "2AM", "3AM", "4AM"), summaries.map { it.levelCode })
        assertTrue(summaries.all { it.totalClasses == 6 })
        assertEquals(641, summaries.sumOf { it.totalStudents })

        // Even if app fallbackCycle was misconfigured as LYCEE (3 levels), "رابعة" triggers CEM inference
        val parsedWithLyceeFallback = PdfRosterParser.parseCsvRoster(rawText, SchoolCycle.LYCEE)
        assertNotNull(parsedWithLyceeFallback)
        assertEquals(listOf("1AM", "2AM", "3AM", "4AM"), parsedWithLyceeFallback!!.classes.map { it.level }.distinct())
        assertEquals(24, parsedWithLyceeFallback.classes.size)
        assertEquals(641, parsedWithLyceeFallback.students.size)
    }

    @Test
    fun parseCsvRoster_handlesTitleRowAboveHeaderAndResolveDbClassNameCombinesArabicYearWithSection() {
        val csvWithBanner = buildString {
            appendLine("\"قائمة التلاميذ نصف الداخليين 2026\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"")
            appendLine("\"رقم التعريف\",\"اللقب\",\"الاسم\",\"الجنس\",\"تاريخ الازدياد\",\"السنة\",\"القسم\",\"نظام التمدرس\"")
            appendLine("\"1001506390000300\",\"سمعون\",\"كمال\",\"ذكر\",\"1/1/2015\",\"أولى\",\"1\",\"نصف داخلي\"")
            appendLine("\"\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"")
            appendLine("\"1001506390000301\",\"بوزيد\",\"سارة\",\"أنثى\",\"2/2/2012\",\"رابعة\",\"6\",\"نصف داخلي\"")
        }
        val parsed = PdfRosterParser.parseCsvRoster(csvWithBanner)
        assertNotNull(parsed)
        assertEquals(2, parsed!!.students.size)
        assertEquals(listOf("1AM 1", "4AM 6"), parsed.classes.map { it.name })

        assertEquals("1AM 1", com.example.data.local.DualDatabaseStorage.resolveDbClassName("أولى", "1", ""))
        assertEquals("4AM 6", com.example.data.local.DualDatabaseStorage.resolveDbClassName("رابعة", "6", ""))
        assertEquals("2AM 3", com.example.data.local.DualDatabaseStorage.resolveDbClassName("ثانية", "فوج 3", ""))
        assertEquals("3AM 5", com.example.data.local.DualDatabaseStorage.resolveDbClassName("3AM", "", "5"))
        assertEquals("2AM 4", com.example.data.local.DualDatabaseStorage.resolveDbClassName("", "2AM", "4"))
    }

    @Test
    fun buildLevelSummaries_localizesLabelsForActiveLanguageOverStaleFrenchDbLabels() {
        val staleFrenchLevels = listOf(
            LevelEntity(code = "1AM", label = "1ère Année Moyenne", displayOrder = 1, colorHex = 0xFF3B82F6L),
            LevelEntity(code = "2AM", label = "2ème Année Moyenne", displayOrder = 2, colorHex = 0xFF22C55EL),
            LevelEntity(code = "3AM", label = "3ème Année Moyenne", displayOrder = 3, colorHex = 0xFFF59E0BL),
            LevelEntity(code = "4AM", label = "4ème Année Moyenne", displayOrder = 4, colorHex = 0xFF9333EAL)
        )
        val classes = listOf(
            SchoolClassEntity(1, "1AM 1", "1AM", "", 0xFF3B82F6L),
            SchoolClassEntity(2, "2AM 1", "2AM", "", 0xFF22C55EL),
            SchoolClassEntity(3, "3AM 1", "3AM", "", 0xFFF59E0BL),
            SchoolClassEntity(4, "4AM 1", "4AM", "", 0xFF9333EAL)
        )
        val cards = AbsenceAnalytics.buildClassCallCards(
            classes = classes,
            students = emptyList(),
            callsForDateSession = emptyList(),
            recordsForDateSession = emptyList(),
            session = null,
            selectedDateKey = "2026-12-25",
            todayDateKey = "2026-12-25",
            nowMinutesFromMidnight = 600
        )

        val arSummaries = AbsenceAnalytics.buildLevelSummaries(staleFrenchLevels, cards, language = "AR")
        assertEquals(
            listOf("السنة الأولى متوسط", "السنة الثانية متوسط", "السنة الثالثة متوسط", "السنة الرابعة متوسط"),
            arSummaries.map { it.levelLabel }
        )

        val frSummaries = AbsenceAnalytics.buildLevelSummaries(staleFrenchLevels, cards, language = "FR")
        assertEquals(
            listOf("1ère Année Moyenne", "2ème Année Moyenne", "3ème Année Moyenne", "4ème Année Moyenne"),
            frSummaries.map { it.levelLabel }
        )
    }
}
