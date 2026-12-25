package com.example.absence

import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.absence.AbsenceRecordEntity
import com.example.data.local.entity.absence.AbsenceStatus
import com.example.data.local.entity.absence.AttendanceCallEntity
import com.example.data.local.entity.absence.CallState
import com.example.data.local.entity.absence.LateRecordEntity
import com.example.data.local.entity.absence.LevelEntity
import com.example.data.local.entity.absence.SessionEntity
import com.example.data.local.entity.absence.SmsEventType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class AbsenceDashboardKpis(
    val totalStudents: Int,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
    val justifiedCount: Int,
    val unspecifiedCount: Int,
    val completedCallsCount: Int,
    val pendingCallsCount: Int,
    val attendanceRatePercent: Int,
    val uncalledStudentsCount: Int = 0
)

data class TrendDayPoint(
    val dateKey: String,
    val shortLabel: String,
    val absentCount: Int,
    val lateCount: Int,
    val presentCount: Int,
    val justifiedCount: Int
)

data class LevelSummaryStats(
    val levelCode: String,
    val levelLabel: String,
    val totalClasses: Int,
    val completedClasses: Int,
    val inProgressClasses: Int,
    val overdueClasses: Int,
    val notStartedClasses: Int,
    val totalStudents: Int,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
    val justifiedCount: Int,
    val attendanceRatePercent: Int
) {
    val visualState: String
        get() = when {
            totalClasses == 0 -> CallState.NOT_STARTED
            completedClasses == totalClasses -> CallState.COMPLETED
            overdueClasses > 0 -> CallState.OVERDUE
            inProgressClasses > 0 -> CallState.IN_PROGRESS
            else -> CallState.NOT_STARTED
        }
}

data class ClassCallCardUi(
    val schoolClass: SchoolClassEntity,
    val levelCode: String,
    val studentCount: Int,
    val callState: String,
    val call: AttendanceCallEntity?,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
    val justifiedCount: Int,
    val unspecifiedCount: Int,
    val attendanceRatePercent: Int
)

data class StudentAttendanceSummary(
    val student: StudentEntity,
    val totalRecordedSessions: Int,
    val presentCount: Int,
    val absentCount: Int,
    val justifiedCount: Int,
    val lateCount: Int,
    val unspecifiedCount: Int,
    val attendanceRatePercent: Int,
    val lastAbsenceDate: String?,
    val lastLateDate: String?,
    val totalLateMinutes: Int
)

data class AtRiskStudentItem(
    val student: StudentEntity,
    val absenceCount: Int,
    val lateCount: Int,
    val attendanceRatePercent: Int,
    val reason: String
)

object AbsenceAnalytics {

    fun currentDateKey(calendar: Calendar = Calendar.getInstance()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)

    fun formatDateFrench(dateKey: String): String = formatDate(dateKey, Locale.FRANCE)

    fun formatDate(dateKey: String, locale: Locale = Locale.FRANCE): String {
        return runCatching {
            val sdfIn = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val sdfOut = SimpleDateFormat("dd/MM/yyyy", locale)
            val date = sdfIn.parse(dateKey) ?: return dateKey
            sdfOut.format(date)
        }.getOrDefault(dateKey)
    }

    fun shortDayLabel(dateKey: String, locale: Locale = Locale.FRANCE): String {
        return runCatching {
            val sdfIn = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val sdfOut = SimpleDateFormat("EE dd", locale)
            val date = sdfIn.parse(dateKey) ?: return dateKey.takeLast(5)
            sdfOut.format(date).replace(".", "")
        }.getOrDefault(dateKey.takeLast(5))
    }

    fun minutesFromMidnight(calendar: Calendar = Calendar.getInstance()): Int =
        calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)

    fun dateKeyOffsetDays(baseDateKey: String, offsetDays: Int): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        runCatching { cal.time = sdf.parse(baseDateKey)!! }
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return sdf.format(cal.time)
    }

    fun computeLastNDaysKeys(endDateKey: String, days: Int = 7): List<String> =
        (days - 1 downTo 0).map { offset -> dateKeyOffsetDays(endDateKey, -offset) }

    fun calendarDayOfWeek(dateKey: String): Int {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        runCatching { cal.time = sdf.parse(dateKey)!! }
        return cal.get(Calendar.DAY_OF_WEEK)
    }

    /**
     * Mandatory call color-coding rule:
     * - GREEN (COMPLETED): call is validated.
     * - ORANGE (IN_PROGRESS): call started/saved but not validated.
     * - RED (OVERDUE): no call yet, and date is in the past OR today while session started/ended.
     * - GRAY (NOT_STARTED): session has not started yet (future date or today before session start).
     */
    fun resolveCallVisualState(
        existingCall: AttendanceCallEntity?,
        session: SessionEntity?,
        selectedDateKey: String,
        todayDateKey: String,
        nowMinutesFromMidnight: Int
    ): String {
        if (existingCall != null) {
            return if (existingCall.status == CallState.COMPLETED) {
                CallState.COMPLETED
            } else {
                CallState.IN_PROGRESS
            }
        }
        if (session == null) return CallState.NOT_STARTED
        return when {
            selectedDateKey < todayDateKey -> CallState.OVERDUE
            selectedDateKey > todayDateKey -> CallState.NOT_STARTED
            nowMinutesFromMidnight >= session.startMinutes -> CallState.OVERDUE
            else -> CallState.NOT_STARTED
        }
    }

    /**
     * Filters records to those belonging to validated (COMPLETED) calls only.
     * Draft / in-progress calls must never inflate present counts or overview stats.
     */
    fun filterRecordsToCompletedCalls(
        records: List<AbsenceRecordEntity>,
        calls: List<AttendanceCallEntity>
    ): List<AbsenceRecordEntity> {
        val completedCalls = calls.filter { it.status == CallState.COMPLETED }
        if (completedCalls.isEmpty()) return emptyList()
        val completedCallKeys = completedCalls
            .map { "${it.className}|${it.dateKey}|${it.sessionId}" }
            .toSet()
        val completedCallIds = completedCalls
            .filter { it.id > 0 }
            .map { it.id }
            .toSet()
        return records.filter { rec ->
            (rec.callId > 0 && rec.callId in completedCallIds) ||
                "${rec.className}|${rec.dateKey}|${rec.sessionId}" in completedCallKeys
        }
    }

    /**
     * Computes KPI stats strictly from validated (COMPLETED) calls.
     * - NEVER counts draft/in-progress or uncalled classes as present!
     * - NEVER counts UNSPECIFIED or uncalled students as absent!
     * - When classes are still pending, tracks uncalledStudentsCount and includes them in the
     *   overview attendanceRatePercent denominator so 1 called class never displays as 100% overall.
     */
    fun computeDashboardKpis(
        totalStudentsInScope: Int,
        totalClassesInScope: Int,
        recordsInRange: List<AbsenceRecordEntity>,
        callsInRange: List<AttendanceCallEntity>,
        lateRecordsInRange: List<LateRecordEntity>
    ): AbsenceDashboardKpis {
        val validatedRecords = filterRecordsToCompletedCalls(recordsInRange, callsInRange)

        var present = 0
        var absent = 0
        var late = 0
        var justified = 0
        var unspecified = 0

        for (rec in validatedRecords) {
            when (rec.status) {
                AbsenceStatus.PRESENT -> present++
                AbsenceStatus.ABSENT -> absent++
                AbsenceStatus.LATE -> late++
                AbsenceStatus.JUSTIFIED -> justified++
                else -> unspecified++
            }
        }

        // Also include standalone late records if not already marked LATE in validated records
        val recordLateKeys = validatedRecords
            .filter { it.status == AbsenceStatus.LATE }
            .map { "${it.studentId}|${it.dateKey}|${it.sessionId}" }
            .toSet()
        val extraLate = lateRecordsInRange.count {
            "${it.studentId}|${it.dateKey}|${it.sessionId}" !in recordLateKeys
        }
        val totalLate = late + extraLate

        val completedCalls = callsInRange.count { it.status == CallState.COMPLETED }
        val completedClassesDistinct = callsInRange
            .filter { it.status == CallState.COMPLETED }
            .map { "${it.className}|${it.dateKey}|${it.sessionId}" }
            .toSet()
            .size
        val pendingCalls = (totalClassesInScope - completedClassesDistinct).coerceAtLeast(0)

        // Track students belonging to classes that have not yet completed roll call
        val coveredStudentIds = validatedRecords
            .filter { it.status != AbsenceStatus.UNSPECIFIED }
            .map { it.studentId }
            .toSet()
        val uncalledStudents = if (pendingCalls > 0 && totalStudentsInScope > 0) {
            (totalStudentsInScope - coveredStudentIds.size).coerceAtLeast(0)
        } else {
            0
        }

        // Recorded statuses exclude explicit UNSPECIFIED; pending/uncalled classes are included
        // in the denominator so partial roll calls never show a misleading 100% school-wide rate.
        val recordedTotal = present + absent + late + justified
        val rateDenominator = recordedTotal + uncalledStudents
        val attendanceRate = if (recordedTotal > 0 && rateDenominator > 0) {
            (((present + late) * 100f) / rateDenominator).toInt().coerceIn(0, 100)
        } else {
            0
        }

        return AbsenceDashboardKpis(
            totalStudents = totalStudentsInScope,
            presentCount = present,
            absentCount = absent,
            lateCount = totalLate,
            justifiedCount = justified,
            unspecifiedCount = unspecified,
            completedCallsCount = completedCalls,
            pendingCallsCount = pendingCalls,
            attendanceRatePercent = attendanceRate,
            uncalledStudentsCount = uncalledStudents
        )
    }

    fun computeTrend(
        dateKeys: List<String>,
        records: List<AbsenceRecordEntity>,
        lateRecords: List<LateRecordEntity>,
        locale: Locale = Locale.FRANCE,
        calls: List<AttendanceCallEntity>? = null
    ): List<TrendDayPoint> {
        val effectiveRecords = if (calls != null) {
            filterRecordsToCompletedCalls(records, calls)
        } else {
            records
        }
        val byDate = effectiveRecords.groupBy { it.dateKey }
        val lateByDate = lateRecords.groupBy { it.dateKey }
        return dateKeys.map { dk ->
            val recs = byDate[dk].orEmpty()
            val present = recs.count { it.status == AbsenceStatus.PRESENT }
            val absent = recs.count { it.status == AbsenceStatus.ABSENT }
            val justified = recs.count { it.status == AbsenceStatus.JUSTIFIED }
            val recordLateKeys = recs
                .filter { it.status == AbsenceStatus.LATE }
                .map { "${it.studentId}|${it.sessionId}" }
                .toSet()
            val extraLate = lateByDate[dk].orEmpty().count { "${it.studentId}|${it.sessionId}" !in recordLateKeys }
            TrendDayPoint(
                dateKey = dk,
                shortLabel = shortDayLabel(dk, locale),
                absentCount = absent,
                lateCount = recs.count { it.status == AbsenceStatus.LATE } + extraLate,
                presentCount = present,
                justifiedCount = justified
            )
        }
    }

    fun resolveLevelCode(
        schoolClass: SchoolClassEntity,
        fallbackCycle: SchoolCycle = SchoolCycle.CEM
    ): String = SchoolCycleConfig.resolveLevelCode(
        rawLevel = schoolClass.level,
        className = schoolClass.name,
        fallbackCycle = fallbackCycle
    )

    fun resolveLevelCodeFromName(
        className: String,
        fallbackCycle: SchoolCycle = SchoolCycle.CEM
    ): String = SchoolCycleConfig.extractLevelCode(className, fallbackCycle)

    fun buildClassCallCards(
        classes: List<SchoolClassEntity>,
        students: List<StudentEntity>,
        callsForDateSession: List<AttendanceCallEntity>,
        recordsForDateSession: List<AbsenceRecordEntity>,
        session: SessionEntity?,
        selectedDateKey: String,
        todayDateKey: String,
        nowMinutesFromMidnight: Int
    ): List<ClassCallCardUi> {
        val stuCountByClass = students.groupingBy { it.className }.eachCount()
        val callByClass = callsForDateSession.associateBy { it.className }
        val recsByClass = recordsForDateSession.groupBy { it.className }

        return classes.sortedWith(
            compareBy(
                { SchoolCycleConfig.levelSortOrder(resolveLevelCode(it)) },
                { resolveLevelCode(it) },
                { com.example.data.local.PdfRosterParser.naturalClassOrderKey(it.name) }
            )
        ).map { cls ->
            val call = callByClass[cls.name]
            val isCompleted = call?.status == CallState.COMPLETED
            val rawRecs = recsByClass[cls.name].orEmpty()
            val recs = if (isCompleted) rawRecs else emptyList()
            val stuCount = stuCountByClass[cls.name] ?: 0
            val present = recs.count { it.status == AbsenceStatus.PRESENT }
            val absent = recs.count { it.status == AbsenceStatus.ABSENT }
            val late = recs.count { it.status == AbsenceStatus.LATE }
            val justified = recs.count { it.status == AbsenceStatus.JUSTIFIED }
            val unspecified = if (isCompleted && rawRecs.isNotEmpty()) {
                rawRecs.count { it.status == AbsenceStatus.UNSPECIFIED }
            } else {
                stuCount
            }
            val recorded = present + absent + late + justified
            val rate = if (isCompleted && recorded > 0) (((present + late) * 100f) / recorded).toInt() else 0

            ClassCallCardUi(
                schoolClass = cls,
                levelCode = SchoolCycleConfig.extractLevelCode(resolveLevelCode(cls)),
                studentCount = stuCount,
                callState = resolveCallVisualState(
                    existingCall = call,
                    session = session,
                    selectedDateKey = selectedDateKey,
                    todayDateKey = todayDateKey,
                    nowMinutesFromMidnight = nowMinutesFromMidnight
                ),
                call = call,
                presentCount = present,
                absentCount = absent,
                lateCount = late,
                justifiedCount = justified,
                unspecifiedCount = unspecified,
                attendanceRatePercent = rate
            )
        }
    }

    fun buildLevelSummaries(
        levels: List<LevelEntity>,
        classCards: List<ClassCallCardUi>,
        language: String = "FR"
    ): List<LevelSummaryStats> {
        val grouped = classCards.groupBy { SchoolCycleConfig.extractLevelCode(it.levelCode) }
        val orderedCodes = LinkedHashSet<String>()
        if (grouped.isNotEmpty()) {
            // Only show levels that actually have imported classes so stale cycle rows
            // (e.g. PS + 5AP alongside a 4-level CEM) never create bogus extra cards.
            grouped.keys.sortedWith(compareBy({ SchoolCycleConfig.levelSortOrder(it) }, { it }))
                .forEach { orderedCodes.add(it) }
        } else {
            levels.sortedWith(compareBy({ it.displayOrder }, { SchoolCycleConfig.levelSortOrder(it.code) }, { it.code }))
                .forEach { orderedCodes.add(SchoolCycleConfig.extractLevelCode(it.code)) }
        }

        val labelByCode = levels.associate { SchoolCycleConfig.extractLevelCode(it.code) to it.label }

        return orderedCodes.map { code ->
            val items = grouped[code].orEmpty()
            val completedItems = items.filter { it.callState == CallState.COMPLETED }
            val present = completedItems.sumOf { it.presentCount }
            val absent = completedItems.sumOf { it.absentCount }
            val late = completedItems.sumOf { it.lateCount }
            val justified = completedItems.sumOf { it.justifiedCount }
            val totalStudentsInLevel = items.sumOf { it.studentCount }
            val recorded = present + absent + late + justified
            val uncalledStudentsInLevel = if (completedItems.size < items.size) {
                (totalStudentsInLevel - recorded).coerceAtLeast(0)
            } else {
                0
            }
            val rateDenominator = recorded + uncalledStudentsInLevel
            val rate = if (completedItems.isNotEmpty() && recorded > 0 && rateDenominator > 0) {
                (((present + late) * 100f) / rateDenominator).toInt().coerceIn(0, 100)
            } else {
                0
            }
            val localizedLabel = SchoolCycleConfig.specForCode(code)?.label(language)
                ?: labelByCode[code]
                ?: code

            LevelSummaryStats(
                levelCode = code,
                levelLabel = localizedLabel,
                totalClasses = items.size,
                completedClasses = completedItems.size,
                inProgressClasses = items.count { it.callState == CallState.IN_PROGRESS },
                overdueClasses = items.count { it.callState == CallState.OVERDUE },
                notStartedClasses = items.count { it.callState == CallState.NOT_STARTED },
                totalStudents = totalStudentsInLevel,
                presentCount = present,
                absentCount = absent,
                lateCount = late,
                justifiedCount = justified,
                attendanceRatePercent = rate
            )
        }
    }

    fun computeStudentSummary(
        student: StudentEntity,
        records: List<AbsenceRecordEntity>,
        lateRecords: List<LateRecordEntity>
    ): StudentAttendanceSummary {
        val stuRecords = records.filter { it.studentId == student.id }
        val stuLates = lateRecords.filter { it.studentId == student.id }
        val present = stuRecords.count { it.status == AbsenceStatus.PRESENT }
        val absent = stuRecords.count { it.status == AbsenceStatus.ABSENT }
        val justified = stuRecords.count { it.status == AbsenceStatus.JUSTIFIED }
        val late = stuRecords.count { it.status == AbsenceStatus.LATE }
        val unspecified = stuRecords.count { it.status == AbsenceStatus.UNSPECIFIED }
        val totalRecorded = present + absent + justified + late
        val rate = if (totalRecorded > 0) {
            (((present + late) * 100f) / totalRecorded).toInt().coerceIn(0, 100)
        } else {
            0
        }
        val lastAbsence = stuRecords
            .filter { it.status == AbsenceStatus.ABSENT || it.status == AbsenceStatus.JUSTIFIED }
            .maxByOrNull { it.dateKey }?.dateKey
        val lastLate = stuLates.maxByOrNull { it.dateKey }?.dateKey
            ?: stuRecords.filter { it.status == AbsenceStatus.LATE }.maxByOrNull { it.dateKey }?.dateKey

        return StudentAttendanceSummary(
            student = student,
            totalRecordedSessions = totalRecorded,
            presentCount = present,
            absentCount = absent,
            justifiedCount = justified,
            lateCount = late,
            unspecifiedCount = unspecified,
            attendanceRatePercent = rate,
            lastAbsenceDate = lastAbsence,
            lastLateDate = lastLate,
            totalLateMinutes = stuLates.sumOf { it.minutesLate }
        )
    }

    fun findAtRiskStudents(
        students: List<StudentEntity>,
        records: List<AbsenceRecordEntity>,
        lateRecords: List<LateRecordEntity>,
        minAbsences: Int = 3,
        minLates: Int = 3,
        isArabic: Boolean = false,
        languageCode: String = if (isArabic) "AR" else "FR"
    ): List<AtRiskStudentItem> {
        val lang = languageCode.uppercase()
        val recsByStudent = records.groupBy { it.studentId }
        val latesByStudent = lateRecords.groupBy { it.studentId }
        val flagged = mutableListOf<AtRiskStudentItem>()
        for (stu in students) {
            val summary = computeStudentSummary(
                student = stu,
                records = recsByStudent[stu.id].orEmpty(),
                lateRecords = latesByStudent[stu.id].orEmpty()
            )
            val reasons = mutableListOf<String>()
            if (summary.absentCount >= minAbsences) {
                reasons.add(
                    when (lang) {
                        "AR" -> "${summary.absentCount} غيابات غير مبررة"
                        "EN" -> "${summary.absentCount} unexcused absences"
                        else -> "${summary.absentCount} absences non justifiées"
                    }
                )
            }
            val lateTotal = maxOf(summary.lateCount, latesByStudent[stu.id].orEmpty().size)
            if (lateTotal >= minLates) {
                reasons.add(
                    when (lang) {
                        "AR" -> "$lateTotal تأخرات"
                        "EN" -> "$lateTotal late arrivals"
                        else -> "$lateTotal retards"
                    }
                )
            }
            if (summary.totalRecordedSessions >= 4 && summary.attendanceRatePercent < 80) {
                reasons.add(
                    when (lang) {
                        "AR" -> "النسبة ${summary.attendanceRatePercent}%"
                        "EN" -> "Rate ${summary.attendanceRatePercent}%"
                        else -> "Taux ${summary.attendanceRatePercent}%"
                    }
                )
            }
            if (reasons.isNotEmpty()) {
                flagged.add(
                    AtRiskStudentItem(
                        student = stu,
                        absenceCount = summary.absentCount,
                        lateCount = lateTotal,
                        attendanceRatePercent = summary.attendanceRatePercent,
                        reason = reasons.joinToString(" • ")
                    )
                )
            }
        }
        return flagged.sortedWith(
            compareByDescending<AtRiskStudentItem> { it.absenceCount }
                .thenByDescending { it.lateCount }
                .thenBy { it.attendanceRatePercent }
        )
    }

    fun calculateMinutesLate(sessionStartMinutes: Int, arrivalMinutes: Int, toleranceMinutes: Int = 0): Int {
        val raw = arrivalMinutes - sessionStartMinutes
        return if (raw <= toleranceMinutes) 0 else raw
    }

    fun renderSmsTemplate(
        templateBody: String,
        studentName: String,
        className: String,
        dateKey: String,
        sessionLabel: String,
        eventType: String,
        isArabic: Boolean = false,
        languageCode: String = if (isArabic) "AR" else "FR"
    ): String {
        val lang = languageCode.uppercase()
        val readableType = when (lang) {
            "AR" -> when (eventType) {
                SmsEventType.SINGLE_SESSION -> "غياب (حصة واحدة)"
                SmsEventType.MULTI_SESSION -> "غياب (عدة حصص)"
                SmsEventType.FULL_DAY -> "غياب (يوم كامل)"
                SmsEventType.LATE -> "تأخر"
                else -> eventType
            }
            "EN" -> when (eventType) {
                SmsEventType.SINGLE_SESSION -> "Absence (1 slot)"
                SmsEventType.MULTI_SESSION -> "Absence (multiple slots)"
                SmsEventType.FULL_DAY -> "Absence (full day)"
                SmsEventType.LATE -> "Late arrival"
                else -> eventType
            }
            else -> when (eventType) {
                SmsEventType.SINGLE_SESSION -> "Absence (1 séance)"
                SmsEventType.MULTI_SESSION -> "Absence (plusieurs séances)"
                SmsEventType.FULL_DAY -> "Absence (journée complète)"
                SmsEventType.LATE -> "Retard"
                else -> eventType
            }
        }
        val locale = when (lang) {
            "AR" -> Locale("ar", "DZ")
            "EN" -> Locale.ENGLISH
            else -> Locale.FRANCE
        }
        return templateBody
            .replace("{NOM_ELEVE}", studentName)
            .replace("{CLASSE}", className)
            .replace("{DATE}", formatDate(dateKey, locale))
            .replace("{SEANCE}", sessionLabel)
            .replace("{TYPE_ABSENCE}", readableType)
    }

    fun buildSmsDedupKey(
        studentId: Int,
        dateKey: String,
        sessionScope: String,
        eventType: String
    ): String = "$studentId|$dateKey|$sessionScope|$eventType"
}
