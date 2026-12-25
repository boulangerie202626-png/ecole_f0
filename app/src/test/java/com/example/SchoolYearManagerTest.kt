package com.example

import com.example.absence.SchoolYearManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class SchoolYearManagerTest {

    private fun calendarAt(year: Int, monthZeroBased: Int, day: Int, hour: Int, minute: Int): Calendar {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    @Test
    fun expectedDeveloperReactivationCode_matchesAimedYearMinuteFormat() {
        val cal55 = calendarAt(year = 2026, monthZeroBased = Calendar.DECEMBER, day = 23, hour = 14, minute = 55)
        assertEquals("aimed202655", SchoolYearManager.expectedDeveloperReactivationCode(cal55))

        val cal05 = calendarAt(year = 2026, monthZeroBased = Calendar.JANUARY, day = 1, hour = 8, minute = 5)
        assertEquals("aimed202605", SchoolYearManager.expectedDeveloperReactivationCode(cal05))

        val cal00 = calendarAt(year = 2027, monthZeroBased = Calendar.SEPTEMBER, day = 1, hour = 0, minute = 0)
        assertEquals("aimed202700", SchoolYearManager.expectedDeveloperReactivationCode(cal00))
    }

    @Test
    fun verifyDeveloperReactivationCode_validatesStrictlyWithoutPlus() {
        val cal = calendarAt(year = 2026, monthZeroBased = Calendar.DECEMBER, day = 23, hour = 14, minute = 55)

        assertTrue(SchoolYearManager.verifyDeveloperReactivationCode("aimed202655", cal))
        assertTrue(SchoolYearManager.verifyDeveloperReactivationCode("  AIMED202655  ", cal))
        assertTrue(SchoolYearManager.verifyDeveloperReactivationCode("Aimed202655", cal))

        assertFalse(SchoolYearManager.verifyDeveloperReactivationCode("aimed+2026+55", cal))
        assertFalse(SchoolYearManager.verifyDeveloperReactivationCode("aimed202654", cal))
        assertFalse(SchoolYearManager.verifyDeveloperReactivationCode("aimed202555", cal))
        assertFalse(SchoolYearManager.verifyDeveloperReactivationCode("aimed20265", cal))
        assertFalse(SchoolYearManager.verifyDeveloperReactivationCode("", cal))
        assertFalse(SchoolYearManager.verifyDeveloperReactivationCode("   ", cal))
    }

    @Test
    fun schoolYearLabelHelpers_normalizeValidateAndAdvance() {
        assertEquals("2026-2027", SchoolYearManager.normalizeLabel(" 2026 / 2027 "))
        assertEquals("2026-2027", SchoolYearManager.normalizeLabel("2026 – 2027"))

        assertTrue(SchoolYearManager.isValidLabel("2026-2027"))
        assertTrue(SchoolYearManager.isValidLabel("2026 / 2027"))
        assertFalse(SchoolYearManager.isValidLabel("2026-2028"))
        assertFalse(SchoolYearManager.isValidLabel("2026-2026"))
        assertFalse(SchoolYearManager.isValidLabel("invalid"))

        assertEquals("2027-2028", SchoolYearManager.nextSchoolYearLabel("2026-2027"))
        assertEquals("2026-09-01", SchoolYearManager.computeStartDateKey("2026-2027"))
        assertEquals("2027-07-05", SchoolYearManager.computeEndDateKey("2026-2027"))

        assertEquals(
            "2026-2027",
            SchoolYearManager.defaultSchoolYearLabel(calendarAt(2026, Calendar.SEPTEMBER, 1, 8, 0))
        )
        assertEquals(
            "2025-2026",
            SchoolYearManager.defaultSchoolYearLabel(calendarAt(2026, Calendar.AUGUST, 31, 23, 59))
        )
    }
}
