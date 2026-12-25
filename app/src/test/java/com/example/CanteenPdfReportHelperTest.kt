package com.example

import com.example.attendance.CanteenPdfExportRequest
import com.example.attendance.CanteenPdfReportHelper
import com.example.attendance.CanteenReportType
import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CanteenPdfReportHelperTest {

    private val classes = listOf(
        SchoolClassEntity(id = 1, name = "1AM1", level = "1AM", teacherName = "Mme Benali", colorHex = 0xFFEA580C),
        SchoolClassEntity(id = 2, name = "2AM1", level = "2AM", teacherName = "M. Karim", colorHex = 0xFF5E4CE6)
    )

    private val students = listOf(
        StudentEntity(id = 1, firstName = "Amine", lastName = "Haddad", fullName = "Amine Haddad", className = "1AM1", badgeCode = "B1"),
        StudentEntity(id = 2, firstName = "Lina", lastName = "Mansouri", fullName = "Lina Mansouri", className = "1AM1", badgeCode = "B2"),
        StudentEntity(id = 3, firstName = "Yacine", lastName = "Kaci", fullName = "Yacine Kaci", className = "2AM1", badgeCode = "B3"),
        StudentEntity(id = 4, firstName = "Old", lastName = "Student", fullName = "Old Student", className = "2AM1", badgeCode = "B4", isActive = false)
    )

    private val attendance = listOf(
        AttendanceEntity(id = 1, studentId = 1, studentName = "Amine Haddad", className = "1AM1", dateKey = "2026-12-10", timestampMillis = 1000L, timeFormatted = "12:05", method = "FACIAL"),
        // Duplicate on same day — should be deduplicated
        AttendanceEntity(id = 2, studentId = 1, studentName = "Amine Haddad", className = "1AM1", dateKey = "2026-12-10", timestampMillis = 2000L, timeFormatted = "12:15", method = "QR_BADGE"),
        AttendanceEntity(id = 3, studentId = 3, studentName = "Yacine Kaci", className = "2AM1", dateKey = "2026-12-10", timestampMillis = 1500L, timeFormatted = "12:10", method = "QR_BADGE"),
        AttendanceEntity(id = 4, studentId = 1, studentName = "Amine Haddad", className = "1AM1", dateKey = "2026-12-11", timestampMillis = 3000L, timeFormatted = "12:03", method = "MANUEL"),
        AttendanceEntity(id = 5, studentId = 2, studentName = "Lina Mansouri", className = "1AM1", dateKey = "2026-12-11", timestampMillis = 3100L, timeFormatted = "12:04", method = "FACIAL"),
        // Outside December 2026 — must be excluded from monthly report
        AttendanceEntity(id = 6, studentId = 1, studentName = "Amine Haddad", className = "1AM1", dateKey = "2026-11-30", timestampMillis = 500L, timeFormatted = "12:00", method = "FACIAL")
    )

    @Test
    fun dailyReport_computesKpisMethodsClassesAndStudentsAccurately() {
        val report = CanteenPdfReportHelper.buildDailyReportData(
            dateKey = "2026-12-10",
            schoolName = "CEM Test",
            schoolYearLabel = "2026-2027",
            directorName = "M. Directeur",
            classes = classes,
            students = students,
            allAttendance = attendance,
            locale = Locale.FRANCE
        )

        assertEquals(CanteenReportType.DAILY, report.type)
        assertEquals(3, report.enrolledStudentsCount)
        assertEquals(2, report.totalCheckIns)
        assertEquals(1, report.absentCount)
        assertEquals(66, report.attendanceRatePercent)
        assertEquals(1, report.facialCount)
        assertEquals(1, report.qrCount)
        assertEquals(0, report.manualCount)

        val cls1 = report.classRows.first { it.className == "1AM1" }
        assertEquals(2, cls1.enrolledCount)
        assertEquals(1, cls1.primaryCount)
        assertEquals(1, cls1.absentCount)
        assertEquals(50, cls1.ratePercent)

        val linaRow = report.dailyStudents.first { it.studentId == 2 }
        assertFalse(linaRow.isPresent)
        assertEquals(null, linaRow.timeFormatted)

        val amineRow = report.dailyStudents.first { it.studentId == 1 }
        assertTrue(amineRow.isPresent)
        assertEquals("12:05", amineRow.timeFormatted)
        assertEquals("FACIAL", amineRow.method)
    }

    @Test
    fun monthlyReport_computesActiveDaysDeduplicationAndStudentTotals() {
        val report = CanteenPdfReportHelper.buildMonthlyReportData(
            year = 2026,
            month = 12,
            schoolName = "CEM Test",
            schoolYearLabel = "2026-2027",
            directorName = "",
            classes = classes,
            students = students,
            allAttendance = attendance,
            locale = Locale.FRANCE
        )

        assertEquals(CanteenReportType.MONTHLY, report.type)
        assertEquals("2026-12", report.periodKey)
        assertEquals(2, report.activeDaysCount)
        assertEquals(4, report.totalCheckIns)
        assertEquals(2, report.averagePerDay)
        // 3 active students * 2 active days = 6 possible, 4 present => 66%
        assertEquals(66, report.attendanceRatePercent)
        assertEquals(2, report.absentCount)
        assertEquals(2, report.facialCount)
        assertEquals(1, report.qrCount)
        assertEquals(1, report.manualCount)

        assertEquals(2, report.dailyBreakdown.size)
        assertEquals("2026-12-10", report.dailyBreakdown[0].dateKey)
        assertEquals("2026-12-11", report.dailyBreakdown[1].dateKey)

        val amine = report.monthlyStudents.first { it.studentId == 1 }
        assertEquals(2, amine.presentDays)
        assertEquals(0, amine.absentDays)
        assertEquals(100, amine.ratePercent)

        val yacine = report.monthlyStudents.first { it.studentId == 3 }
        assertEquals(1, yacine.presentDays)
        assertEquals(1, yacine.absentDays)
        assertEquals(50, yacine.ratePercent)
    }

    @Test
    fun fileNamesAndPeriodShift_workAsExpected() {
        val dailyReq = CanteenPdfExportRequest(CanteenReportType.DAILY, "2026-12-23", 2026, 12)
        val monthlyReq = CanteenPdfExportRequest(CanteenReportType.MONTHLY, "2026-12-23", 2026, 12)
        assertEquals("rapport_cantine_jour_2026-12-23.pdf", CanteenPdfReportHelper.suggestedFileName(dailyReq))
        assertEquals("rapport_cantine_mois_2026-12.pdf", CanteenPdfReportHelper.suggestedFileName(monthlyReq))
        assertEquals(2027 to 1, CanteenPdfReportHelper.shiftMonth(2026, 12, +1))
        assertEquals(2025 to 12, CanteenPdfReportHelper.shiftMonth(2026, 1, -1))
        assertEquals("2026-12-24", CanteenPdfReportHelper.shiftDateKey("2026-12-23", +1))
    }
}
