package com.example.attendance

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class CanteenReportType {
    DAILY,
    MONTHLY
}

data class CanteenPdfExportRequest(
    val type: CanteenReportType,
    /** For DAILY: `yyyy-MM-dd`. */
    val dateKey: String,
    /** For MONTHLY: 4-digit year (e.g. 2026). */
    val year: Int,
    /** For MONTHLY: 1-based month (1..12). */
    val month: Int,
    val includeStudentDetails: Boolean = true
) {
    fun monthPrefix(): String = String.format(Locale.US, "%04d-%02d", year, month)
}

data class CanteenPdfLabels(
    val isRtl: Boolean,
    val reportHeaderSubtitle: String,
    val dailyReportTitle: String,
    val monthlyReportTitle: String,
    val schoolYearLabel: String,
    val directorLabel: String,
    val generatedOnLabel: String,
    val sectionKpis: String,
    val sectionMethods: String,
    val sectionClasses: String,
    val sectionDailyBreakdown: String,
    val sectionStudentDetails: String,
    val kpiEnrolled: String,
    val kpiPresent: String,
    val kpiAbsent: String,
    val kpiRate: String,
    val kpiActiveDays: String,
    val kpiTotalMeals: String,
    val kpiAvgPerDay: String,
    val methodFacial: String,
    val methodQr: String,
    val methodManual: String,
    val colIndex: String,
    val colTime: String,
    val colStudent: String,
    val colClass: String,
    val colTeacher: String,
    val colEnrolled: String,
    val colPresent: String,
    val colMeals: String,
    val colAbsent: String,
    val colRate: String,
    val colStatus: String,
    val colMethod: String,
    val colDate: String,
    val colDaysPresent: String,
    val colDaysAbsent: String,
    val statusPresent: String,
    val statusAbsent: String,
    val emptyPeriod: String,
    val emptyClasses: String,
    val emptyStudents: String,
    val signatureAdminTitle: String,
    val signatureCanteenTitle: String,
    val signatureDateStamp: String,
    val footerBrand: String,
    val pageFmt: String
)

data class CanteenClassReportRow(
    val className: String,
    val teacherName: String,
    val enrolledCount: Int,
    /** Present count for DAILY, total meals served for MONTHLY. */
    val primaryCount: Int,
    /** Absent count for DAILY, average daily absent estimate for MONTHLY. */
    val absentCount: Int,
    val ratePercent: Int
)

data class CanteenDailyBreakdownRow(
    val dateKey: String,
    val presentCount: Int,
    val absentCount: Int,
    val ratePercent: Int,
    val facialCount: Int,
    val qrCount: Int,
    val manualCount: Int
)

data class CanteenDailyStudentRow(
    val studentId: Int,
    val studentName: String,
    val className: String,
    val isPresent: Boolean,
    val timeFormatted: String?,
    val method: String?
)

data class CanteenMonthlyStudentRow(
    val studentId: Int,
    val studentName: String,
    val className: String,
    val presentDays: Int,
    val absentDays: Int,
    val ratePercent: Int
)

data class CanteenReportData(
    val type: CanteenReportType,
    val periodKey: String,
    val periodDisplayLabel: String,
    val schoolName: String,
    val schoolYearLabel: String,
    val directorName: String,
    val enrolledStudentsCount: Int,
    val totalCheckIns: Int,
    val activeDaysCount: Int,
    val averagePerDay: Int,
    val absentCount: Int,
    val attendanceRatePercent: Int,
    val facialCount: Int,
    val qrCount: Int,
    val manualCount: Int,
    val classRows: List<CanteenClassReportRow>,
    val dailyBreakdown: List<CanteenDailyBreakdownRow>,
    val dailyStudents: List<CanteenDailyStudentRow>,
    val monthlyStudents: List<CanteenMonthlyStudentRow>
)

object CanteenPdfReportHelper {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 32f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2f)
    private const val TOP_START_Y = 38f
    private const val FOOTER_RESERVED_Y = 804f

    fun suggestedFileName(request: CanteenPdfExportRequest): String = when (request.type) {
        CanteenReportType.DAILY -> "rapport_cantine_jour_${request.dateKey}.pdf"
        CanteenReportType.MONTHLY -> "rapport_cantine_mois_${request.monthPrefix()}.pdf"
    }

    fun formatDateKeyNow(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun shiftMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance(Locale.US).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    fun shiftDateKey(dateKey: String, deltaDays: Int): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance(Locale.US).apply {
            time = runCatching { fmt.parse(dateKey) }.getOrNull() ?: Date()
            add(Calendar.DAY_OF_YEAR, deltaDays)
        }
        return fmt.format(cal.time)
    }

    fun parseYearMonthFromDateKey(dateKey: String): Pair<Int, Int> {
        val parts = dateKey.split("-")
        val now = Calendar.getInstance(Locale.US)
        val year = parts.getOrNull(0)?.toIntOrNull() ?: now.get(Calendar.YEAR)
        val month = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: (now.get(Calendar.MONTH) + 1)
        return year to month
    }

    fun formatDisplayDate(dateKey: String, locale: Locale): String = runCatching {
        val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outFmt = SimpleDateFormat("dd/MM/yyyy", locale)
        outFmt.format(inFmt.parse(dateKey)!!)
    }.getOrDefault(dateKey)

    fun formatDisplayMonth(year: Int, month: Int, locale: Locale): String = runCatching {
        val cal = Calendar.getInstance(locale).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        SimpleDateFormat("MMMM yyyy", locale).format(cal.time)
            .replaceFirstChar { it.uppercase(locale) }
    }.getOrDefault(String.format(Locale.US, "%02d/%04d", month, year))

    fun buildReportData(
        request: CanteenPdfExportRequest,
        schoolName: String,
        schoolYearLabel: String,
        directorName: String,
        classes: List<SchoolClassEntity>,
        students: List<StudentEntity>,
        allAttendance: List<AttendanceEntity>,
        locale: Locale = Locale.FRANCE
    ): CanteenReportData {
        return when (request.type) {
            CanteenReportType.DAILY -> buildDailyReportData(
                dateKey = request.dateKey,
                schoolName = schoolName,
                schoolYearLabel = schoolYearLabel,
                directorName = directorName,
                classes = classes,
                students = students,
                allAttendance = allAttendance,
                locale = locale
            )
            CanteenReportType.MONTHLY -> buildMonthlyReportData(
                year = request.year,
                month = request.month,
                schoolName = schoolName,
                schoolYearLabel = schoolYearLabel,
                directorName = directorName,
                classes = classes,
                students = students,
                allAttendance = allAttendance,
                locale = locale
            )
        }
    }

    fun buildDailyReportData(
        dateKey: String,
        schoolName: String,
        schoolYearLabel: String,
        directorName: String,
        classes: List<SchoolClassEntity>,
        students: List<StudentEntity>,
        allAttendance: List<AttendanceEntity>,
        locale: Locale = Locale.FRANCE
    ): CanteenReportData {
        val activeStudents = students.filter { it.isActive }
            .sortedWith(compareBy<StudentEntity>({ it.className }, { it.displayFullName.lowercase(locale) }))
        val dayRecords = allAttendance.filter { it.dateKey == dateKey }
        val recordByStudentId = HashMap<Int, AttendanceEntity>(dayRecords.size)
        for (rec in dayRecords) {
            val prev = recordByStudentId[rec.studentId]
            if (prev == null || rec.timestampMillis < prev.timestampMillis) {
                recordByStudentId[rec.studentId] = rec
            }
        }

        val effectiveRecords = recordByStudentId.values.toList()
        var facialCount = 0
        var qrCount = 0
        var manualCount = 0
        for (rec in effectiveRecords) {
            when (rec.method) {
                "QR_BADGE" -> qrCount++
                "MANUEL" -> manualCount++
                else -> facialCount++
            }
        }

        val activeStudentIds = activeStudents.map { it.id }.toSet()
        val presentActiveCount = activeStudents.count { it.id in recordByStudentId }
        val extraHistoricPresent = effectiveRecords.count { it.studentId !in activeStudentIds }
        val totalPresent = presentActiveCount + extraHistoricPresent
        val enrolledCount = activeStudents.size
        val absentCount = (enrolledCount - presentActiveCount).coerceAtLeast(0)
        val ratePercent = if (enrolledCount > 0) ((presentActiveCount * 100f) / enrolledCount).toInt().coerceIn(0, 100) else 0

        val teacherByClass = classes.associate { it.name to it.teacherName }
        val classNames = (classes.map { it.name } + activeStudents.map { it.className } + effectiveRecords.map { it.className })
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

        val classRows = classNames.map { cls ->
            val clsStudents = activeStudents.filter { it.className == cls }
            val clsEnrolled = clsStudents.size
            val clsPresentActive = clsStudents.count { it.id in recordByStudentId }
            val clsExtraPresent = effectiveRecords.count { it.className == cls && it.studentId !in activeStudentIds }
            val clsPresent = clsPresentActive + clsExtraPresent
            val clsAbsent = (clsEnrolled - clsPresentActive).coerceAtLeast(0)
            val clsRate = if (clsEnrolled > 0) ((clsPresentActive * 100f) / clsEnrolled).toInt().coerceIn(0, 100) else 0
            CanteenClassReportRow(
                className = cls,
                teacherName = teacherByClass[cls].orEmpty(),
                enrolledCount = clsEnrolled,
                primaryCount = clsPresent,
                absentCount = clsAbsent,
                ratePercent = clsRate
            )
        }

        val dailyStudents = buildList {
            for (student in activeStudents) {
                val rec = recordByStudentId[student.id]
                add(
                    CanteenDailyStudentRow(
                        studentId = student.id,
                        studentName = student.displayFullName,
                        className = student.className,
                        isPresent = rec != null,
                        timeFormatted = rec?.timeFormatted,
                        method = rec?.method
                    )
                )
            }
            for (rec in effectiveRecords.filter { it.studentId !in activeStudentIds }.sortedBy { it.timeFormatted }) {
                add(
                    CanteenDailyStudentRow(
                        studentId = rec.studentId,
                        studentName = rec.studentName,
                        className = rec.className,
                        isPresent = true,
                        timeFormatted = rec.timeFormatted,
                        method = rec.method
                    )
                )
            }
        }

        return CanteenReportData(
            type = CanteenReportType.DAILY,
            periodKey = dateKey,
            periodDisplayLabel = formatDisplayDate(dateKey, locale),
            schoolName = schoolName,
            schoolYearLabel = schoolYearLabel,
            directorName = directorName,
            enrolledStudentsCount = enrolledCount,
            totalCheckIns = totalPresent,
            activeDaysCount = if (totalPresent > 0) 1 else 0,
            averagePerDay = totalPresent,
            absentCount = absentCount,
            attendanceRatePercent = ratePercent,
            facialCount = facialCount,
            qrCount = qrCount,
            manualCount = manualCount,
            classRows = classRows,
            dailyBreakdown = emptyList(),
            dailyStudents = dailyStudents,
            monthlyStudents = emptyList()
        )
    }

    fun buildMonthlyReportData(
        year: Int,
        month: Int,
        schoolName: String,
        schoolYearLabel: String,
        directorName: String,
        classes: List<SchoolClassEntity>,
        students: List<StudentEntity>,
        allAttendance: List<AttendanceEntity>,
        locale: Locale = Locale.FRANCE
    ): CanteenReportData {
        val prefix = String.format(Locale.US, "%04d-%02d-", year, month.coerceIn(1, 12))
        val activeStudents = students.filter { it.isActive }
            .sortedWith(compareBy<StudentEntity>({ it.className }, { it.displayFullName.lowercase(locale) }))
        val activeStudentIds = activeStudents.map { it.id }.toSet()

        // Deduplicate per studentId + dateKey within the month
        val monthDedup = LinkedHashMap<String, AttendanceEntity>()
        for (rec in allAttendance) {
            if (!rec.dateKey.startsWith(prefix)) continue
            val key = "${rec.studentId}|${rec.dateKey}"
            val prev = monthDedup[key]
            if (prev == null || rec.timestampMillis < prev.timestampMillis) {
                monthDedup[key] = rec
            }
        }

        val effectiveRecords = monthDedup.values.toList()
        val byDate = effectiveRecords.groupBy { it.dateKey }
        val sortedDates = byDate.keys.sorted()
        val activeDaysCount = sortedDates.size
        val enrolledCount = activeStudents.size

        var facialCount = 0
        var qrCount = 0
        var manualCount = 0
        for (rec in effectiveRecords) {
            when (rec.method) {
                "QR_BADGE" -> qrCount++
                "MANUEL" -> manualCount++
                else -> facialCount++
            }
        }

        val dailyBreakdown = sortedDates.map { dateKey ->
            val recs = byDate[dateKey].orEmpty()
            val presentActive = recs.count { it.studentId in activeStudentIds }
            val presentTotal = recs.size
            val absent = (enrolledCount - presentActive).coerceAtLeast(0)
            val rate = if (enrolledCount > 0) ((presentActive * 100f) / enrolledCount).toInt().coerceIn(0, 100) else 0
            var dFace = 0
            var dQr = 0
            var dManual = 0
            for (r in recs) {
                when (r.method) {
                    "QR_BADGE" -> dQr++
                    "MANUEL" -> dManual++
                    else -> dFace++
                }
            }
            CanteenDailyBreakdownRow(
                dateKey = dateKey,
                presentCount = presentTotal,
                absentCount = absent,
                ratePercent = rate,
                facialCount = dFace,
                qrCount = dQr,
                manualCount = dManual
            )
        }

        val totalCheckIns = effectiveRecords.size
        val averagePerDay = if (activeDaysCount > 0) {
            Math.round(totalCheckIns.toFloat() / activeDaysCount).coerceAtLeast(0)
        } else 0
        val avgRatePercent = if (activeDaysCount > 0 && enrolledCount > 0) {
            val totalPossible = enrolledCount * activeDaysCount
            val totalActivePresent = effectiveRecords.count { it.studentId in activeStudentIds }
            ((totalActivePresent * 100f) / totalPossible).toInt().coerceIn(0, 100)
        } else 0
        val totalAbsentStudentDays = if (activeDaysCount > 0 && enrolledCount > 0) {
            ((enrolledCount * activeDaysCount) - effectiveRecords.count { it.studentId in activeStudentIds }).coerceAtLeast(0)
        } else 0

        val teacherByClass = classes.associate { it.name to it.teacherName }
        val classNames = (classes.map { it.name } + activeStudents.map { it.className } + effectiveRecords.map { it.className })
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

        val classRows = classNames.map { cls ->
            val clsStudents = activeStudents.filter { it.className == cls }
            val clsStudentIds = clsStudents.map { it.id }.toSet()
            val clsEnrolled = clsStudents.size
            val clsMealsTotal = effectiveRecords.count { it.className == cls || it.studentId in clsStudentIds }
            val clsActiveMeals = effectiveRecords.count { it.studentId in clsStudentIds }
            val clsPossible = clsEnrolled * activeDaysCount
            val clsAbsentDays = (clsPossible - clsActiveMeals).coerceAtLeast(0)
            val clsRate = if (clsPossible > 0) ((clsActiveMeals * 100f) / clsPossible).toInt().coerceIn(0, 100) else 0
            CanteenClassReportRow(
                className = cls,
                teacherName = teacherByClass[cls].orEmpty(),
                enrolledCount = clsEnrolled,
                primaryCount = clsMealsTotal,
                absentCount = clsAbsentDays,
                ratePercent = clsRate
            )
        }

        val presentDaysByStudent = effectiveRecords.groupingBy { it.studentId }.eachCount()
        val monthlyStudents = activeStudents.map { student ->
            val pDays = presentDaysByStudent[student.id] ?: 0
            val aDays = (activeDaysCount - pDays).coerceAtLeast(0)
            val sRate = if (activeDaysCount > 0) ((pDays * 100f) / activeDaysCount).toInt().coerceIn(0, 100) else 0
            CanteenMonthlyStudentRow(
                studentId = student.id,
                studentName = student.displayFullName,
                className = student.className,
                presentDays = pDays,
                absentDays = aDays,
                ratePercent = sRate
            )
        }

        return CanteenReportData(
            type = CanteenReportType.MONTHLY,
            periodKey = String.format(Locale.US, "%04d-%02d", year, month.coerceIn(1, 12)),
            periodDisplayLabel = formatDisplayMonth(year, month, locale),
            schoolName = schoolName,
            schoolYearLabel = schoolYearLabel,
            directorName = directorName,
            enrolledStudentsCount = enrolledCount,
            totalCheckIns = totalCheckIns,
            activeDaysCount = activeDaysCount,
            averagePerDay = averagePerDay,
            absentCount = totalAbsentStudentDays,
            attendanceRatePercent = avgRatePercent,
            facialCount = facialCount,
            qrCount = qrCount,
            manualCount = manualCount,
            classRows = classRows,
            dailyBreakdown = dailyBreakdown,
            dailyStudents = emptyList(),
            monthlyStudents = monthlyStudents
        )
    }

    fun writeReportPdfToUri(
        context: Context,
        uri: Uri,
        data: CanteenReportData,
        labels: CanteenPdfLabels,
        includeStudentDetails: Boolean = true,
        locale: Locale = Locale.FRANCE
    ): Boolean = runCatching {
        val doc = PdfDocument()
        val renderer = PdfPageRenderer(doc, data, labels, locale)
        renderer.render(includeStudentDetails = includeStudentDetails)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            doc.writeTo(out)
        } ?: run {
            doc.close()
            return@runCatching false
        }
        doc.close()
        true
    }.getOrDefault(false)

    private class PdfPageRenderer(
        private val doc: PdfDocument,
        private val data: CanteenReportData,
        private val labels: CanteenPdfLabels,
        private val locale: Locale
    ) {
        // Palette matching the app's warm canteen aesthetic (kept inside renderer so outer helpers stay pure Kotlin)
        private val ORANGE_PRIMARY = Color.rgb(184, 59, 10)
        private val ORANGE_ACCENT = Color.rgb(234, 88, 12)
        private val PEACH_BG = Color.rgb(255, 247, 237)
        private val PEACH_BORDER = Color.rgb(254, 215, 170)
        private val TEXT_DARK = Color.rgb(28, 25, 23)
        private val TEXT_MUTED = Color.rgb(87, 83, 78)
        private val ROW_ALT = Color.rgb(250, 250, 249)
        private val GRID_LINE = Color.rgb(231, 229, 228)
        private val GREEN_DARK = Color.rgb(21, 128, 61)
        private val GREEN_BG = Color.rgb(220, 252, 231)
        private val RED_DARK = Color.rgb(185, 28, 28)
        private val RED_BG = Color.rgb(254, 226, 226)
        private val PURPLE_DARK = Color.rgb(109, 40, 217)
        private val PURPLE_BG = Color.rgb(237, 233, 254)

        private val pages = mutableListOf<PdfDocument.Page>()
        private var currentPage: PdfDocument.Page? = null
        private var canvas: Canvas = Canvas()
        private var y = TOP_START_Y

        private val nowStr = SimpleDateFormat("dd/MM/yyyy HH:mm", locale).format(Date())

        private val paintTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ORANGE_PRIMARY
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val paintSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 9.5f
        }
        private val paintSection = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val paintHeaderCell = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ORANGE_PRIMARY
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val paintCell = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 8.5f
        }
        private val paintCellBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val paintCellMuted = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 8.2f
        }
        private val paintKpiValue = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_DARK
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val paintKpiLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 8.0f
        }
        private val paintFooter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEXT_MUTED
            textSize = 7.8f
        }
        private val paintFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val paintStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }

        private fun startNewPage(isFirstPage: Boolean = false) {
            currentPage?.let { doc.finishPage(it) }
            val pageNumber = pages.size + 1
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = doc.startPage(info)
            pages.add(page)
            currentPage = page
            canvas = page.canvas
            y = TOP_START_Y
            if (!isFirstPage) {
                drawContinuationHeader()
            }
        }

        private var cachedTotalPages: Int = 1

        private fun drawContinuationHeader() {
            val reportTitle = if (data.type == CanteenReportType.DAILY) {
                labels.dailyReportTitle
            } else {
                labels.monthlyReportTitle
            }
            paintFill.color = PEACH_BG
            canvas.drawRoundRect(RectF(MARGIN_X, y - 10f, PAGE_WIDTH - MARGIN_X, y + 14f), 6f, 6f, paintFill)
            paintStroke.color = PEACH_BORDER
            canvas.drawRoundRect(RectF(MARGIN_X, y - 10f, PAGE_WIDTH - MARGIN_X, y + 14f), 6f, 6f, paintStroke)
            val text = "${data.schoolName.ifBlank { labels.footerBrand }} — $reportTitle (${data.periodDisplayLabel})"
            drawSingleLine(text, MARGIN_X + 10f, y + 5f, CONTENT_WIDTH - 20f, paintHeaderCell, rightAlign = labels.isRtl)
            y += 28f
        }

        private fun drawFooter(pageIndex: Int, totalPages: Int) {
            paintStroke.color = GRID_LINE
            canvas.drawLine(MARGIN_X, FOOTER_RESERVED_Y + 6f, PAGE_WIDTH - MARGIN_X, FOOTER_RESERVED_Y + 6f, paintStroke)
            paintFooter.textAlign = Paint.Align.LEFT
            canvas.drawText(
                "${labels.footerBrand} • $nowStr",
                MARGIN_X,
                FOOTER_RESERVED_Y + 20f,
                paintFooter
            )
            paintFooter.textAlign = Paint.Align.RIGHT
            val pageText = String.format(locale, labels.pageFmt, pageIndex, totalPages)
            canvas.drawText(pageText, PAGE_WIDTH - MARGIN_X, FOOTER_RESERVED_Y + 20f, paintFooter)
            paintFooter.textAlign = Paint.Align.LEFT
        }

        fun render(includeStudentDetails: Boolean) {
            val totalPages = estimateTotalPages(includeStudentDetails)

            startNewPage(isFirstPage = true)
            drawMainHeader()
            drawKpiCards()
            drawMethodsStrip()
            drawClassesTable()
            if (data.type == CanteenReportType.MONTHLY) {
                drawDailyBreakdownTable()
            }
            if (includeStudentDetails) {
                if (data.type == CanteenReportType.DAILY) {
                    drawDailyStudentsTable()
                } else {
                    drawMonthlyStudentsTable()
                }
            }
            drawSignatureBlock()

            drawFooter(pages.size, maxOf(totalPages, pages.size))
            currentPage?.let { doc.finishPage(it) }
            currentPage = null
        }

        private fun safeEnsureSpace(neededHeight: Float, onNewPage: (() -> Unit)? = null) {
            if (y + neededHeight > FOOTER_RESERVED_Y) {
                drawFooter(pages.size, maxOf(cachedTotalPages, pages.size + 1))
                startNewPage(isFirstPage = false)
                onNewPage?.invoke()
            }
        }

        private fun estimateTotalPages(includeStudentDetails: Boolean): Int {
            // Simple height simulation mirroring draw methods so Page X / Y is exact.
            var simPages = 1
            var simY = TOP_START_Y
            fun simEnsure(h: Float, headerH: Float = 0f) {
                if (simY + h > FOOTER_RESERVED_Y) {
                    simPages++
                    simY = TOP_START_Y + 28f + headerH
                }
            }
            simY += 108f // main header
            simY += 86f  // KPI cards
            simY += 56f  // methods strip
            // classes table
            simEnsure(52f)
            simY += 40f
            if (data.classRows.isEmpty()) {
                simY += 22f
            } else {
                for (ignored in data.classRows) {
                    simEnsure(18f, headerH = 20f)
                    simY += 18f
                }
            }
            simY += 16f
            // monthly daily breakdown
            if (data.type == CanteenReportType.MONTHLY) {
                simEnsure(52f)
                simY += 40f
                if (data.dailyBreakdown.isEmpty()) {
                    simY += 22f
                } else {
                    for (ignored in data.dailyBreakdown) {
                        simEnsure(17f, headerH = 20f)
                        simY += 17f
                    }
                }
                simY += 16f
            }
            // student roster
            if (includeStudentDetails) {
                val count = if (data.type == CanteenReportType.DAILY) data.dailyStudents.size else data.monthlyStudents.size
                simEnsure(52f)
                simY += 40f
                if (count == 0) {
                    simY += 22f
                } else {
                    repeat(count) {
                        simEnsure(17f, headerH = 20f)
                        simY += 17f
                    }
                }
                simY += 16f
            }
            // signature block
            simEnsure(86f)
            cachedTotalPages = simPages
            return simPages
        }

        private fun drawMainHeader() {
            // Top branded banner
            val bannerTop = y - 12f
            val bannerBottom = bannerTop + 88f
            val bannerRect = RectF(MARGIN_X, bannerTop, PAGE_WIDTH - MARGIN_X, bannerBottom)
            paintFill.color = PEACH_BG
            canvas.drawRoundRect(bannerRect, 12f, 12f, paintFill)
            paintStroke.color = PEACH_BORDER
            paintStroke.strokeWidth = 1.2f
            canvas.drawRoundRect(bannerRect, 12f, 12f, paintStroke)

            // Orange accent bar on leading edge
            paintFill.color = ORANGE_ACCENT
            val barRect = if (labels.isRtl) {
                RectF(PAGE_WIDTH - MARGIN_X - 7f, bannerTop, PAGE_WIDTH - MARGIN_X, bannerBottom)
            } else {
                RectF(MARGIN_X, bannerTop, MARGIN_X + 7f, bannerBottom)
            }
            canvas.drawRoundRect(barRect, 6f, 6f, paintFill)

            val innerLeft = if (labels.isRtl) MARGIN_X + 14f else MARGIN_X + 18f
            val innerWidth = CONTENT_WIDTH - 32f

            val reportTitle = if (data.type == CanteenReportType.DAILY) {
                labels.dailyReportTitle
            } else {
                labels.monthlyReportTitle
            }

            // Subtitle eyebrow
            drawSingleLine(labels.reportHeaderSubtitle.uppercase(locale), innerLeft, bannerTop + 18f, innerWidth, paintHeaderCell, rightAlign = labels.isRtl)
            // School name
            drawSingleLine(data.schoolName.ifBlank { labels.footerBrand }, innerLeft, bannerTop + 39f, innerWidth, paintTitle, rightAlign = labels.isRtl)
            // Report title + period badge
            drawSingleLine("$reportTitle — ${data.periodDisplayLabel}", innerLeft, bannerTop + 58f, innerWidth, paintSection, rightAlign = labels.isRtl)

            val metaParts = buildList {
                if (data.schoolYearLabel.isNotBlank()) add("${labels.schoolYearLabel} : ${data.schoolYearLabel}")
                if (data.directorName.isNotBlank()) add("${labels.directorLabel} : ${data.directorName}")
                add("${labels.generatedOnLabel} : $nowStr")
            }.joinToString("  •  ")
            drawSingleLine(metaParts, innerLeft, bannerTop + 76f, innerWidth, paintSub, rightAlign = labels.isRtl)

            y = bannerBottom + 20f
        }

        private fun drawKpiCards() {
            drawSectionTitle(labels.sectionKpis)
            val gap = 8f
            val cardW = (CONTENT_WIDTH - gap * 3f) / 4f
            val cardH = 54f

            val cards = if (data.type == CanteenReportType.DAILY) {
                listOf(
                    Triple(data.enrolledStudentsCount.toString(), labels.kpiEnrolled, PEACH_BG to ORANGE_PRIMARY),
                    Triple(data.totalCheckIns.toString(), labels.kpiPresent, GREEN_BG to GREEN_DARK),
                    Triple(data.absentCount.toString(), labels.kpiAbsent, RED_BG to RED_DARK),
                    Triple("${data.attendanceRatePercent}%", labels.kpiRate, PURPLE_BG to PURPLE_DARK)
                )
            } else {
                listOf(
                    Triple(data.totalCheckIns.toString(), labels.kpiTotalMeals, PEACH_BG to ORANGE_PRIMARY),
                    Triple("${data.attendanceRatePercent}%", labels.kpiRate, GREEN_BG to GREEN_DARK),
                    Triple(data.activeDaysCount.toString(), labels.kpiActiveDays, PURPLE_BG to PURPLE_DARK),
                    Triple(data.averagePerDay.toString(), labels.kpiAvgPerDay, PEACH_BG to ORANGE_ACCENT)
                )
            }

            cards.forEachIndexed { idx, (value, label, colors) ->
                val left = MARGIN_X + idx * (cardW + gap)
                val rect = RectF(left, y, left + cardW, y + cardH)
                paintFill.color = colors.first
                canvas.drawRoundRect(rect, 9f, 9f, paintFill)
                paintStroke.color = colors.second
                paintStroke.strokeWidth = 0.7f
                paintStroke.alpha = 80
                canvas.drawRoundRect(rect, 9f, 9f, paintStroke)
                paintStroke.alpha = 255

                paintKpiValue.color = colors.second
                paintKpiValue.textAlign = Paint.Align.CENTER
                canvas.drawText(value, left + cardW / 2f, y + 27f, paintKpiValue)

                paintKpiLabel.textAlign = Paint.Align.CENTER
                val clipped = truncateText(label, cardW - 10f, paintKpiLabel)
                canvas.drawText(clipped, left + cardW / 2f, y + 43f, paintKpiLabel)
            }
            paintKpiValue.textAlign = Paint.Align.LEFT
            paintKpiLabel.textAlign = Paint.Align.LEFT
            y += cardH + 18f
        }

        private fun drawMethodsStrip() {
            drawSectionTitle(labels.sectionMethods)
            val total = data.totalCheckIns.coerceAtLeast(1)
            val facePct = if (data.totalCheckIns == 0) 0 else (data.facialCount * 100) / total
            val qrPct = if (data.totalCheckIns == 0) 0 else (data.qrCount * 100) / total
            val manPct = if (data.totalCheckIns == 0) 0 else (data.manualCount * 100) / total

            val rect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 30f)
            paintFill.color = ROW_ALT
            canvas.drawRoundRect(rect, 8f, 8f, paintFill)
            paintStroke.color = GRID_LINE
            paintStroke.strokeWidth = 0.8f
            canvas.drawRoundRect(rect, 8f, 8f, paintStroke)

            val summaryLine = "${labels.methodFacial} : ${data.facialCount} ($facePct%)     |     " +
                "${labels.methodQr} : ${data.qrCount} ($qrPct%)     |     " +
                "${labels.methodManual} : ${data.manualCount} ($manPct%)"
            paintCellBold.textAlign = Paint.Align.CENTER
            canvas.drawText(
                truncateText(summaryLine, CONTENT_WIDTH - 20f, paintCellBold),
                MARGIN_X + CONTENT_WIDTH / 2f,
                y + 19f,
                paintCellBold
            )
            paintCellBold.textAlign = Paint.Align.LEFT
            y += 46f
        }

        private fun drawClassesTable() {
            safeEnsureSpace(56f)
            drawSectionTitle(labels.sectionClasses)
            val cols = floatArrayOf(115f, 136f, 68f, 76f, 76f, 60f) // sum = 531
            val headers = if (data.type == CanteenReportType.DAILY) {
                listOf(labels.colClass, labels.colTeacher, labels.colEnrolled, labels.colPresent, labels.colAbsent, labels.colRate)
            } else {
                listOf(labels.colClass, labels.colTeacher, labels.colEnrolled, labels.colMeals, labels.colAbsent, labels.colRate)
            }
            val aligns = listOf(Paint.Align.LEFT, Paint.Align.LEFT, Paint.Align.CENTER, Paint.Align.CENTER, Paint.Align.CENTER, Paint.Align.CENTER)

            drawTableHeader(cols, headers, aligns)
            if (data.classRows.isEmpty()) {
                drawEmptyRow(labels.emptyClasses)
            } else {
                data.classRows.forEachIndexed { idx, row ->
                    safeEnsureSpace(18f) { drawTableHeader(cols, headers, aligns) }
                    val cells = listOf(
                        row.className,
                        row.teacherName.ifBlank { "—" },
                        row.enrolledCount.toString(),
                        row.primaryCount.toString(),
                        row.absentCount.toString(),
                        "${row.ratePercent}%"
                    )
                    drawTableRow(cols, cells, aligns, striped = idx % 2 == 1, rowHeight = 18f)
                }
            }
            y += 16f
        }

        private fun drawDailyBreakdownTable() {
            safeEnsureSpace(56f)
            drawSectionTitle(labels.sectionDailyBreakdown)
            val cols = floatArrayOf(105f, 71f, 71f, 71f, 71f, 71f, 71f) // sum = 531
            val headers = listOf(
                labels.colDate,
                labels.colPresent,
                labels.colAbsent,
                labels.colRate,
                labels.methodFacial,
                labels.methodQr,
                labels.methodManual
            )
            val aligns = listOf(
                Paint.Align.LEFT, Paint.Align.CENTER, Paint.Align.CENTER,
                Paint.Align.CENTER, Paint.Align.CENTER, Paint.Align.CENTER, Paint.Align.CENTER
            )
            drawTableHeader(cols, headers, aligns)
            if (data.dailyBreakdown.isEmpty()) {
                drawEmptyRow(labels.emptyPeriod)
            } else {
                data.dailyBreakdown.forEachIndexed { idx, row ->
                    safeEnsureSpace(17f) { drawTableHeader(cols, headers, aligns) }
                    val cells = listOf(
                        formatDisplayDate(row.dateKey, locale),
                        row.presentCount.toString(),
                        row.absentCount.toString(),
                        "${row.ratePercent}%",
                        row.facialCount.toString(),
                        row.qrCount.toString(),
                        row.manualCount.toString()
                    )
                    drawTableRow(cols, cells, aligns, striped = idx % 2 == 1, rowHeight = 17f)
                }
            }
            y += 16f
        }

        private fun drawDailyStudentsTable() {
            safeEnsureSpace(56f)
            drawSectionTitle(labels.sectionStudentDetails)
            val cols = floatArrayOf(32f, 52f, 207f, 80f, 80f, 80f) // sum = 531
            val headers = listOf(
                labels.colIndex,
                labels.colTime,
                labels.colStudent,
                labels.colClass,
                labels.colStatus,
                labels.colMethod
            )
            val aligns = listOf(
                Paint.Align.CENTER, Paint.Align.CENTER, Paint.Align.LEFT,
                Paint.Align.CENTER, Paint.Align.CENTER, Paint.Align.CENTER
            )
            drawTableHeader(cols, headers, aligns)
            if (data.dailyStudents.isEmpty()) {
                drawEmptyRow(labels.emptyStudents)
            } else {
                data.dailyStudents.forEachIndexed { idx, row ->
                    safeEnsureSpace(17f) { drawTableHeader(cols, headers, aligns) }
                    val methodLabel = when (row.method) {
                        "QR_BADGE" -> labels.methodQr
                        "MANUEL" -> labels.methodManual
                        "FACIAL" -> labels.methodFacial
                        null -> "—"
                        else -> row.method
                    }
                    val statusColor = if (row.isPresent) GREEN_DARK else RED_DARK
                    val cells = listOf(
                        (idx + 1).toString(),
                        row.timeFormatted ?: "—",
                        row.studentName,
                        row.className,
                        if (row.isPresent) labels.statusPresent else labels.statusAbsent,
                        methodLabel
                    )
                    drawTableRow(
                        cols = cols,
                        cells = cells,
                        aligns = aligns,
                        striped = idx % 2 == 1,
                        rowHeight = 17f,
                        highlightColumn = 4,
                        highlightColor = statusColor
                    )
                }
            }
            y += 16f
        }

        private fun drawMonthlyStudentsTable() {
            safeEnsureSpace(56f)
            drawSectionTitle(labels.sectionStudentDetails)
            val cols = floatArrayOf(34f, 217f, 90f, 65f, 65f, 60f) // sum = 531
            val headers = listOf(
                labels.colIndex,
                labels.colStudent,
                labels.colClass,
                labels.colDaysPresent,
                labels.colDaysAbsent,
                labels.colRate
            )
            val aligns = listOf(
                Paint.Align.CENTER, Paint.Align.LEFT, Paint.Align.CENTER,
                Paint.Align.CENTER, Paint.Align.CENTER, Paint.Align.CENTER
            )
            drawTableHeader(cols, headers, aligns)
            if (data.monthlyStudents.isEmpty()) {
                drawEmptyRow(labels.emptyStudents)
            } else {
                data.monthlyStudents.forEachIndexed { idx, row ->
                    safeEnsureSpace(17f) { drawTableHeader(cols, headers, aligns) }
                    val rateColor = when {
                        row.ratePercent >= 80 -> GREEN_DARK
                        row.ratePercent >= 50 -> ORANGE_PRIMARY
                        else -> RED_DARK
                    }
                    val cells = listOf(
                        (idx + 1).toString(),
                        row.studentName,
                        row.className,
                        row.presentDays.toString(),
                        row.absentDays.toString(),
                        "${row.ratePercent}%"
                    )
                    drawTableRow(
                        cols = cols,
                        cells = cells,
                        aligns = aligns,
                        striped = idx % 2 == 1,
                        rowHeight = 17f,
                        highlightColumn = 5,
                        highlightColor = rateColor
                    )
                }
            }
            y += 16f
        }

        private fun drawSignatureBlock() {
            safeEnsureSpace(86f)
            y += 10f
            val boxW = (CONTENT_WIDTH - 24f) / 2f
            val boxH = 66f
            val titles = listOf(labels.signatureCanteenTitle, labels.signatureAdminTitle)

            titles.forEachIndexed { idx, title ->
                val left = MARGIN_X + idx * (boxW + 24f)
                val rect = RectF(left, y, left + boxW, y + boxH)
                paintFill.color = ROW_ALT
                canvas.drawRoundRect(rect, 8f, 8f, paintFill)
                paintStroke.color = GRID_LINE
                paintStroke.strokeWidth = 0.8f
                canvas.drawRoundRect(rect, 8f, 8f, paintStroke)

                paintCellBold.textAlign = Paint.Align.CENTER
                canvas.drawText(truncateText(title, boxW - 16f, paintCellBold), left + boxW / 2f, y + 18f, paintCellBold)
                paintCellMuted.textAlign = Paint.Align.CENTER
                canvas.drawText(labels.signatureDateStamp, left + boxW / 2f, y + boxH - 12f, paintCellMuted)
            }
            paintCellBold.textAlign = Paint.Align.LEFT
            paintCellMuted.textAlign = Paint.Align.LEFT
            y += boxH + 10f
        }

        private fun drawSectionTitle(title: String) {
            paintSection.color = TEXT_DARK
            drawSingleLine(title, MARGIN_X, y, CONTENT_WIDTH, paintSection, rightAlign = labels.isRtl)
            paintStroke.color = PEACH_BORDER
            paintStroke.strokeWidth = 1.0f
            canvas.drawLine(MARGIN_X, y + 4f, PAGE_WIDTH - MARGIN_X, y + 4f, paintStroke)
            y += 14f
        }

        private fun drawTableHeader(cols: FloatArray, headers: List<String>, aligns: List<Paint.Align>) {
            val h = 20f
            paintFill.color = PEACH_BG
            canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + h, paintFill)
            paintStroke.color = PEACH_BORDER
            paintStroke.strokeWidth = 0.8f
            canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + h, paintStroke)

            var x = MARGIN_X
            headers.forEachIndexed { idx, text ->
                val w = cols[idx]
                drawCellText(text, x, y + 13.5f, w, aligns[idx], paintHeaderCell)
                x += w
            }
            y += h
        }

        private fun drawTableRow(
            cols: FloatArray,
            cells: List<String>,
            aligns: List<Paint.Align>,
            striped: Boolean,
            rowHeight: Float,
            highlightColumn: Int = -1,
            highlightColor: Int = TEXT_DARK
        ) {
            if (striped) {
                paintFill.color = ROW_ALT
                canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + rowHeight, paintFill)
            }
            paintStroke.color = GRID_LINE
            paintStroke.strokeWidth = 0.5f
            canvas.drawLine(MARGIN_X, y + rowHeight, PAGE_WIDTH - MARGIN_X, y + rowHeight, paintStroke)

            var x = MARGIN_X
            cells.forEachIndexed { idx, text ->
                val w = cols[idx]
                val p = if (idx == highlightColumn) {
                    paintCellBold.apply { color = highlightColor }
                } else {
                    paintCell.apply { color = TEXT_DARK }
                }
                drawCellText(text, x, y + rowHeight - 5f, w, aligns[idx], p)
                x += w
            }
            paintCellBold.color = TEXT_DARK
            y += rowHeight
        }

        private fun drawEmptyRow(message: String) {
            paintFill.color = ROW_ALT
            canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 22f, paintFill)
            paintCellMuted.textAlign = Paint.Align.CENTER
            canvas.drawText(message, MARGIN_X + CONTENT_WIDTH / 2f, y + 14.5f, paintCellMuted)
            paintCellMuted.textAlign = Paint.Align.LEFT
            y += 22f
        }

        private fun drawCellText(text: String, colLeft: Float, baselineY: Float, colWidth: Float, align: Paint.Align, paint: Paint) {
            val pad = 6f
            val maxW = (colWidth - pad * 2f).coerceAtLeast(10f)
            val display = truncateText(text, maxW, paint)
            val prevAlign = paint.textAlign
            paint.textAlign = align
            val x = when (align) {
                Paint.Align.LEFT -> colLeft + pad
                Paint.Align.CENTER -> colLeft + colWidth / 2f
                Paint.Align.RIGHT -> colLeft + colWidth - pad
            }
            canvas.drawText(display, x, baselineY, paint)
            paint.textAlign = prevAlign
        }

        private fun drawSingleLine(text: String, left: Float, baselineY: Float, maxWidth: Float, paint: Paint, rightAlign: Boolean) {
            val display = truncateText(text, maxWidth, paint)
            val prevAlign = paint.textAlign
            if (rightAlign) {
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(display, left + maxWidth, baselineY, paint)
            } else {
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(display, left, baselineY, paint)
            }
            paint.textAlign = prevAlign
        }

        private fun truncateText(text: String, maxWidth: Float, paint: Paint): String {
            if (paint.measureText(text) <= maxWidth) return text
            val ellipsis = "…"
            val target = maxWidth - paint.measureText(ellipsis)
            if (target <= 0f) return ellipsis
            var end = text.length
            while (end > 0 && paint.measureText(text, 0, end) > target) {
                end--
            }
            return if (end <= 0) ellipsis else text.substring(0, end).trimEnd() + ellipsis
        }
    }
}
