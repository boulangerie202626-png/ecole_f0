package com.example.absence

import java.util.Calendar
import java.util.Locale

/**
 * Canonical helper for school year lifecycle and developer-authorized renewal codes.
 *
 * Developer reactivation code rule:
 *   "aimed" + currentYear (YYYY) + currentMinute (mm, zero-padded 2 digits)
 * concatenated without '+' — e.g. year 2026, minute 55 -> "aimed202655".
 */
object SchoolYearManager {

    private val LABEL_REGEX = Regex("""^(\d{4})-(\d{4})$""")

    fun defaultSchoolYearLabel(calendar: Calendar = Calendar.getInstance()): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        return if (month >= Calendar.SEPTEMBER) {
            "$year-${year + 1}"
        } else {
            "${year - 1}-$year"
        }
    }

    fun normalizeLabel(raw: String): String {
        val cleaned = raw.trim()
            .replace('/', '-')
            .replace('–', '-')
            .replace('—', '-')
            .replace(Regex("""\s*-\s*"""), "-")
            .replace(Regex("""\s+"""), "")
        return cleaned
    }

    fun isValidLabel(raw: String): Boolean {
        val normalized = normalizeLabel(raw)
        val match = LABEL_REGEX.matchEntire(normalized) ?: return false
        val start = match.groupValues[1].toIntOrNull() ?: return false
        val end = match.groupValues[2].toIntOrNull() ?: return false
        return end == start + 1 && start in 2000..2100
    }

    fun computeStartDateKey(rawLabel: String): String {
        val normalized = normalizeLabel(rawLabel)
        val startYear = LABEL_REGEX.matchEntire(normalized)?.groupValues?.get(1)?.toIntOrNull()
            ?: Calendar.getInstance().get(Calendar.YEAR)
        return String.format(Locale.US, "%04d-09-01", startYear)
    }

    fun computeEndDateKey(rawLabel: String): String {
        val normalized = normalizeLabel(rawLabel)
        val endYear = LABEL_REGEX.matchEntire(normalized)?.groupValues?.get(2)?.toIntOrNull()
            ?: (Calendar.getInstance().get(Calendar.YEAR) + 1)
        return String.format(Locale.US, "%04d-07-05", endYear)
    }

    fun nextSchoolYearLabel(currentLabel: String, calendar: Calendar = Calendar.getInstance()): String {
        val normalized = normalizeLabel(currentLabel)
        val match = LABEL_REGEX.matchEntire(normalized)
        if (match != null) {
            val start = match.groupValues[1].toIntOrNull()
            val end = match.groupValues[2].toIntOrNull()
            if (start != null && end != null && end == start + 1) {
                return "$end-${end + 1}"
            }
        }
        val def = defaultSchoolYearLabel(calendar)
        val defStart = def.substringBefore('-').toIntOrNull() ?: calendar.get(Calendar.YEAR)
        return "${defStart + 1}-${defStart + 2}"
    }

    /**
     * Generates the expected secret developer reactivation code for the given instant:
     * "aimed" + currentYear + zero-padded 2-digit current minute.
     * Example: year=2026, minute=55 -> "aimed202655".
     */
    fun expectedDeveloperReactivationCode(calendar: Calendar = Calendar.getInstance()): String {
        val year = calendar.get(Calendar.YEAR)
        val minute = calendar.get(Calendar.MINUTE)
        return String.format(Locale.US, "aimed%04d%02d", year, minute)
    }

    /**
     * Verifies the developer reactivation code against the current year and minute.
     */
    fun verifyDeveloperReactivationCode(
        input: String,
        calendar: Calendar = Calendar.getInstance()
    ): Boolean {
        val clean = input.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty()) return false
        val expected = expectedDeveloperReactivationCode(calendar).lowercase(Locale.ROOT)
        return clean == expected
    }
}
