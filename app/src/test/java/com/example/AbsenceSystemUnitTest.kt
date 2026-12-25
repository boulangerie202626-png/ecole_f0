package com.example

import com.example.absence.AbsenceAnalytics
import com.example.data.local.PdfRosterParser
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.absence.AbsenceRecordEntity
import com.example.data.local.entity.absence.AbsenceStatus
import com.example.data.local.entity.absence.AttendanceCallEntity
import com.example.data.local.entity.absence.CallState
import com.example.data.local.entity.absence.LateRecordEntity
import com.example.data.local.entity.absence.SessionEntity
import com.example.data.local.entity.absence.SmsEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AbsenceSystemUnitTest {

    @Test
    fun resolveCallVisualState_followsMandatoryColorRules() {
        val session = SessionEntity(
            id = 1,
            code = "M1",
            label = "Matin 08h-09h",
            startMinutes = 8 * 60,
            endMinutes = 9 * 60
        )
        val completedCall = AttendanceCallEntity(
            className = "1AM1",
            levelCode = "1AM",
            dateKey = "2026-12-19",
            sessionId = 1,
            status = CallState.COMPLETED
        )
        val draftCall = completedCall.copy(status = CallState.IN_PROGRESS)

        // Validated -> GREEN
        assertEquals(
            CallState.COMPLETED,
            AbsenceAnalytics.resolveCallVisualState(completedCall, session, "2026-12-19", "2026-12-19", 10 * 60)
        )
        // Draft -> ORANGE
        assertEquals(
            CallState.IN_PROGRESS,
            AbsenceAnalytics.resolveCallVisualState(draftCall, session, "2026-12-19", "2026-12-19", 10 * 60)
        )
        // No call, past date -> RED
        assertEquals(
            CallState.OVERDUE,
            AbsenceAnalytics.resolveCallVisualState(null, session, "2026-12-18", "2026-12-19", 7 * 60)
        )
        // No call, today after session start -> RED
        assertEquals(
            CallState.OVERDUE,
            AbsenceAnalytics.resolveCallVisualState(null, session, "2026-12-19", "2026-12-19", 8 * 60)
        )
        // No call, today before session start -> GRAY
        assertEquals(
            CallState.NOT_STARTED,
            AbsenceAnalytics.resolveCallVisualState(null, session, "2026-12-19", "2026-12-19", 7 * 60 + 30)
        )
        // No call, future date -> GRAY
        assertEquals(
            CallState.NOT_STARTED,
            AbsenceAnalytics.resolveCallVisualState(null, session, "2026-12-20", "2026-12-19", 10 * 60)
        )
    }

    @Test
    fun computeDashboardKpis_neverCountsUnspecifiedAsAbsent() {
        val records = listOf(
            rec(1, AbsenceStatus.PRESENT),
            rec(2, AbsenceStatus.PRESENT),
            rec(3, AbsenceStatus.LATE),
            rec(4, AbsenceStatus.ABSENT),
            rec(5, AbsenceStatus.UNSPECIFIED),
            rec(6, AbsenceStatus.UNSPECIFIED)
        )
        val kpis = AbsenceAnalytics.computeDashboardKpis(
            totalStudentsInScope = 6,
            totalClassesInScope = 1,
            recordsInRange = records,
            callsInRange = listOf(
                AttendanceCallEntity(className = "1AM1", levelCode = "1AM", dateKey = "2026-12-19", sessionId = 1, status = CallState.COMPLETED)
            ),
            lateRecordsInRange = emptyList()
        )

        assertEquals(6, kpis.totalStudents)
        assertEquals(2, kpis.presentCount)
        assertEquals(1, kpis.absentCount)
        assertEquals(1, kpis.lateCount)
        assertEquals(2, kpis.unspecifiedCount)
        assertEquals(0, kpis.uncalledStudentsCount)
        assertEquals(1, kpis.completedCallsCount)
        assertEquals(0, kpis.pendingCallsCount)
        // Attendance rate denominator = 2 present + 1 late + 1 absent = 4 (UNSPECIFIED excluded!)
        assertEquals(75, kpis.attendanceRatePercent)
    }

    @Test
    fun computeDashboardKpis_excludesDraftCallsAndCountsUncalledInDenominator() {
        val completedRecs = listOf(
            rec(1, AbsenceStatus.PRESENT, className = "1AM1", callId = 1),
            rec(2, AbsenceStatus.PRESENT, className = "1AM1", callId = 1)
        )
        val draftRecs = listOf(
            rec(3, AbsenceStatus.PRESENT, className = "1AM2", callId = 2),
            rec(4, AbsenceStatus.PRESENT, className = "1AM2", callId = 2)
        )
        val calls = listOf(
            AttendanceCallEntity(id = 1, className = "1AM1", levelCode = "1AM", dateKey = "2026-12-19", sessionId = 1, status = CallState.COMPLETED),
            AttendanceCallEntity(id = 2, className = "1AM2", levelCode = "1AM", dateKey = "2026-12-19", sessionId = 1, status = CallState.IN_PROGRESS)
        )
        val kpis = AbsenceAnalytics.computeDashboardKpis(
            totalStudentsInScope = 6, // 2 in 1AM1 (done) + 2 in 1AM2 (draft) + 2 in 1AM3 (not started)
            totalClassesInScope = 3,
            recordsInRange = completedRecs + draftRecs,
            callsInRange = calls,
            lateRecordsInRange = emptyList()
        )

        assertEquals(2, kpis.presentCount)
        assertEquals(4, kpis.uncalledStudentsCount)
        assertEquals(1, kpis.completedCallsCount)
        assertEquals(2, kpis.pendingCallsCount)
        // 2 present / (2 recorded + 4 uncalled) = 33%, never 100%!
        assertEquals(33, kpis.attendanceRatePercent)
    }

    @Test
    fun buildLevelSummaries_neverCountsUncalledOrDraftClassesAsPresent() {
        val classes = listOf(
            com.example.data.local.entity.SchoolClassEntity(name = "1AM1", level = "1AM", teacherName = "", colorHex = 0xFF6D28D9L),
            com.example.data.local.entity.SchoolClassEntity(name = "1AM2", level = "1AM", teacherName = "", colorHex = 0xFF6D28D9L)
        )
        val students = listOf(
            StudentEntity(id = 1, fullName = "A", className = "1AM1", badgeCode = "1"),
            StudentEntity(id = 2, fullName = "B", className = "1AM1", badgeCode = "2"),
            StudentEntity(id = 3, fullName = "C", className = "1AM2", badgeCode = "3"),
            StudentEntity(id = 4, fullName = "D", className = "1AM2", badgeCode = "4")
        )
        val calls = listOf(
            AttendanceCallEntity(id = 1, className = "1AM1", levelCode = "1AM", dateKey = "2026-12-19", sessionId = 1, status = CallState.COMPLETED),
            AttendanceCallEntity(id = 2, className = "1AM2", levelCode = "1AM", dateKey = "2026-12-19", sessionId = 1, status = CallState.IN_PROGRESS)
        )
        val records = listOf(
            rec(1, AbsenceStatus.PRESENT, className = "1AM1", callId = 1),
            rec(2, AbsenceStatus.PRESENT, className = "1AM1", callId = 1),
            rec(3, AbsenceStatus.PRESENT, className = "1AM2", callId = 2),
            rec(4, AbsenceStatus.PRESENT, className = "1AM2", callId = 2)
        )
        val cards = AbsenceAnalytics.buildClassCallCards(
            classes = classes,
            students = students,
            callsForDateSession = calls,
            recordsForDateSession = records,
            session = null,
            selectedDateKey = "2026-12-19",
            todayDateKey = "2026-12-19",
            nowMinutesFromMidnight = 600
        )
        val draftCard = cards.first { it.schoolClass.name == "1AM2" }
        assertEquals(0, draftCard.presentCount)
        assertEquals(2, draftCard.unspecifiedCount)
        assertEquals(0, draftCard.attendanceRatePercent)

        val summaries = AbsenceAnalytics.buildLevelSummaries(emptyList(), cards)
        assertEquals(1, summaries.size)
        assertEquals(2, summaries[0].presentCount)
        assertEquals(50, summaries[0].attendanceRatePercent)
    }

    @Test
    fun computeStudentSummary_excludesUnspecifiedFromDenominator() {
        val student = StudentEntity(id = 42, fullName = "Yacine Test", className = "2AM1", badgeCode = "B42")
        val records = listOf(
            rec(42, AbsenceStatus.PRESENT),
            rec(42, AbsenceStatus.JUSTIFIED),
            rec(42, AbsenceStatus.UNSPECIFIED),
            rec(42, AbsenceStatus.UNSPECIFIED)
        )
        val summary = AbsenceAnalytics.computeStudentSummary(student, records, emptyList())
        assertEquals(2, summary.totalRecordedSessions)
        assertEquals(2, summary.unspecifiedCount)
        assertEquals(50, summary.attendanceRatePercent)
    }

    @Test
    fun calculateMinutesLate_respectsTolerance() {
        assertEquals(0, AbsenceAnalytics.calculateMinutesLate(8 * 60, 8 * 60 + 5, toleranceMinutes = 5))
        assertEquals(0, AbsenceAnalytics.calculateMinutesLate(8 * 60, 7 * 60 + 58, toleranceMinutes = 5))
        assertEquals(12, AbsenceAnalytics.calculateMinutesLate(8 * 60, 8 * 60 + 12, toleranceMinutes = 5))
    }

    @Test
    fun parentPhoneValidation_supportsAlgerianAndArabicDigits() {
        assertEquals("0550123456", StudentEntity.normalizePhoneNumber("٠٥٥٠ ١٢ ٣٤ ٥٦"))
        assertEquals("0550123456", StudentEntity.normalizePhoneNumber("550123456"))
        assertEquals("0550123456", StudentEntity.normalizePhoneNumber("550123456.0"))
        assertEquals("0661234567", StudentEntity.normalizePhoneNumber("\u200E0661 23 45 67\u200F"))
        assertEquals("+213661234567", StudentEntity.normalizePhoneNumber("00213 661-234-567"))
        assertEquals("+213770112233", StudentEntity.normalizePhoneNumber("213770112233"))
        assertEquals("+213550123456", StudentEntity.normalizePhoneNumber("+213 0550 12 34 56"))
        assertTrue(StudentEntity.isValidParentPhone("0550123456"))
        assertTrue(StudentEntity.isValidParentPhone("550123456"))
        assertTrue(StudentEntity.isValidParentPhone("213770112233"))
        assertTrue(StudentEntity.isValidParentPhone("+213770112233"))
        assertTrue(StudentEntity.isValidParentPhone("\u200E0661234567\u200F"))
        assertTrue(StudentEntity.isValidParentPhone("٠٦٦١٢٣٤٥٦٧"))
        assertFalse(StudentEntity.isValidParentPhone(""))
        assertFalse(StudentEntity.isValidParentPhone("12345"))
        assertFalse(StudentEntity.isValidParentPhone("abc"))
    }

    @Test
    fun csvRosterParser_recognizesTelephoneParentAndToleratesMissingColumn() {
        val csvWithPhone = """
            nom;prenom;classe;telephone_parent;nom_parent
            Benali;Amine;1AM1;0550 12 34 56;Karim Benali
            Saidi;Lina;1AM2;+213661001122;Nadia Saidi
        """.trimIndent()
        val parsed = PdfRosterParser.parseCsvRoster(csvWithPhone)!!.students
        assertEquals(2, parsed.size)
        assertEquals("0550123456", parsed[0].parentPhone)
        assertEquals("Karim Benali", parsed[0].parentName)
        assertEquals("+213661001122", parsed[1].parentPhone)

        // Duplicate row (with swapped name & Excel-stripped leading 0 phone) should merge, not duplicate
        val csvWithDupes = """
            nom;prenom;classe;Tél. parent
            Benali;Amine;1AM1;
            Amine;Benali;1AM1;550998877.0
        """.trimIndent()
        val parsedDupes = PdfRosterParser.parseCsvRoster(csvWithDupes)!!.students
        assertEquals(1, parsedDupes.size)
        assertEquals("0550998877", parsedDupes[0].parentPhone)

        // Arabic variants & swapped token order match identically
        assertEquals(
            com.example.data.local.VectorBundleStorage.sortedTokenMatchKey("أحمد بن علي"),
            com.example.data.local.VectorBundleStorage.sortedTokenMatchKey("بن علي احمد")
        )

        val csvWithoutPhone = """
            nom;prenom;classe
            Kaci;Rami;3AM1
        """.trimIndent()
        val parsedNoPhone = PdfRosterParser.parseCsvRoster(csvWithoutPhone)!!.students
        assertEquals(1, parsedNoPhone.size)
        assertEquals("", parsedNoPhone[0].parentPhone)
    }

    @Test
    fun renderSmsTemplate_andDedupKey() {
        val body = "Élève {NOM_ELEVE} ({CLASSE}) le {DATE}, séance {SEANCE} : {TYPE_ABSENCE}."
        val rendered = AbsenceAnalytics.renderSmsTemplate(
            templateBody = body,
            studentName = "Amine Benali",
            className = "1AM1",
            dateKey = "2026-12-19",
            sessionLabel = "M1",
            eventType = SmsEventType.SINGLE_SESSION
        )
        assertTrue(rendered.contains("Amine Benali"))
        assertTrue(rendered.contains("1AM1"))
        assertTrue(rendered.contains("19/12/2026"))
        assertTrue(rendered.contains("M1"))
        assertEquals(
            "7|2026-12-19|M1|SINGLE_SESSION",
            AbsenceAnalytics.buildSmsDedupKey(7, "2026-12-19", "M1", SmsEventType.SINGLE_SESSION)
        )
    }

    @Test
    fun findAtRiskStudents_flagsFrequentAbsencesOrLates() {
        val s1 = StudentEntity(id = 1, fullName = "Assidu", className = "1AM1", badgeCode = "1")
        val s2 = StudentEntity(id = 2, fullName = "Risque", className = "1AM1", badgeCode = "2")
        val records = listOf(
            rec(1, AbsenceStatus.PRESENT),
            rec(1, AbsenceStatus.PRESENT),
            rec(2, AbsenceStatus.ABSENT),
            rec(2, AbsenceStatus.ABSENT),
            rec(2, AbsenceStatus.ABSENT)
        )
        val lates = listOf(
            LateRecordEntity(studentId = 2, studentName = "Risque", className = "1AM1", levelCode = "1AM", dateKey = "2026-12-19", sessionId = 1, sessionStartMinutes = 480, arrivalMinutes = 495, minutesLate = 15)
        )
        val flagged = AbsenceAnalytics.findAtRiskStudents(listOf(s1, s2), records, lates)
        assertEquals(1, flagged.size)
        assertEquals(2, flagged[0].student.id)
    }

    private fun rec(
        studentId: Int,
        status: String,
        className: String = "1AM1",
        callId: Int = 1
    ) = AbsenceRecordEntity(
        callId = callId,
        studentId = studentId,
        studentName = "Élève $studentId",
        className = className,
        levelCode = "1AM",
        dateKey = "2026-12-19",
        sessionId = 1,
        status = status
    )
}
