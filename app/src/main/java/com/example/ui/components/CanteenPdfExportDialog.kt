package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.attendance.CanteenPdfExportRequest
import com.example.attendance.CanteenPdfReportHelper
import com.example.attendance.CanteenReportType
import com.example.data.local.entity.AttendanceEntity
import com.example.data.local.entity.StudentEntity
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.LocalIsAppDarkTheme
import com.example.ui.theme.ResponsiveModalDialog
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanteenPdfExportDialog(
    initialRequest: CanteenPdfExportRequest,
    students: List<StudentEntity>,
    allAttendance: List<AttendanceEntity>,
    onConfirmExport: (CanteenPdfExportRequest) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val isDark = LocalIsAppDarkTheme.current
    val locale = remember(strings.languageCode) { MainViewModel.localeForLanguage(strings.languageCode) }

    val cardBg = if (isDark) CanteenSoftColors.DarkCard else CanteenSoftColors.CardWhite
    val borderCol = if (isDark) CanteenSoftColors.DarkBorder else CanteenSoftColors.PeachSoft
    val softAccentBg = if (isDark) Color(0xFF3A2417) else CanteenSoftColors.PeachSoft
    val previewBg = if (isDark) Color(0xFF2E1E14) else CanteenSoftColors.PeachLight
    val accentText = if (isDark) Color(0xFFFFA863) else CanteenSoftColors.OrangePrimary
    val textPrimary = if (isDark) CanteenSoftColors.DarkTextPrimary else CanteenSoftColors.TextPrimary
    val textSecondary = if (isDark) CanteenSoftColors.DarkTextSecondary else CanteenSoftColors.TextSecondary

    var reportType by remember(initialRequest) { mutableStateOf(initialRequest.type) }
    var dateKey by remember(initialRequest) { mutableStateOf(initialRequest.dateKey) }
    var year by remember(initialRequest) { mutableIntStateOf(initialRequest.year) }
    var month by remember(initialRequest) { mutableIntStateOf(initialRequest.month) }
    var includeDetails by remember(initialRequest) { mutableStateOf(initialRequest.includeStudentDetails) }
    var showDayPicker by remember { mutableStateOf(false) }

    val activeStudentsCount = remember(students) { students.count { it.isActive } }
    val activeStudentIds = remember(students) { students.filter { it.isActive }.map { it.id }.toSet() }

    val previewText = remember(reportType, dateKey, year, month, allAttendance, activeStudentsCount, activeStudentIds, strings) {
        when (reportType) {
            CanteenReportType.DAILY -> {
                val presentIds = allAttendance
                    .asSequence()
                    .filter { it.dateKey == dateKey }
                    .map { it.studentId }
                    .toSet()
                val presentActive = presentIds.count { it in activeStudentIds }
                val absent = (activeStudentsCount - presentActive).coerceAtLeast(0)
                String.format(locale, strings.pdfExportPreviewDayFmt, presentIds.size, absent, activeStudentsCount)
            }
            CanteenReportType.MONTHLY -> {
                val prefix = String.format(Locale.US, "%04d-%02d-", year, month)
                val monthKeys = HashSet<String>()
                val activeDates = HashSet<String>()
                for (rec in allAttendance) {
                    if (rec.dateKey.startsWith(prefix)) {
                        monthKeys.add("${rec.studentId}|${rec.dateKey}")
                        activeDates.add(rec.dateKey)
                    }
                }
                String.format(locale, strings.pdfExportPreviewMonthFmt, monthKeys.size, activeDates.size, activeStudentsCount)
            }
        }
    }

    val periodDisplayLabel = remember(reportType, dateKey, year, month, locale) {
        when (reportType) {
            CanteenReportType.DAILY -> CanteenPdfReportHelper.formatDisplayDate(dateKey, locale)
            CanteenReportType.MONTHLY -> CanteenPdfReportHelper.formatDisplayMonth(year, month, locale)
        }
    }

    ResponsiveModalDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) CanteenSoftColors.DarkBg else CanteenSoftColors.BackgroundCream)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(softAccentBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_pdf_report),
                            contentDescription = null,
                            tint = accentText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = strings.pdfExportDialogTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary
                        )
                        Text(
                            text = strings.pdfExportDialogSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("pdf_export_close_button")
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = strings.closeDesc,
                        tint = textPrimary
                    )
                }
            }

            // Segmented Report Type Selector (Journalier / Mensuel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) CanteenSoftColors.DarkCardElevated else CanteenSoftColors.PeachSoft)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val options = listOf(
                    Triple(CanteenReportType.DAILY, strings.pdfExportTypeDaily, Icons.Rounded.CalendarToday),
                    Triple(CanteenReportType.MONTHLY, strings.pdfExportTypeMonthly, Icons.Rounded.CalendarMonth)
                )
                options.forEach { (type, label, icon) ->
                    val selected = reportType == type
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) CanteenSoftColors.OrangePrimary else Color.Transparent,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("pdf_export_type_${type.name.lowercase(Locale.US)}")
                            .clickable { reportType = type }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Period Selector Card
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (reportType == CanteenReportType.DAILY) {
                        strings.pdfExportPeriodDayLabel
                    } else {
                        strings.pdfExportPeriodMonthLabel
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = textSecondary
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderCol),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                if (reportType == CanteenReportType.DAILY) {
                                    dateKey = CanteenPdfReportHelper.shiftDateKey(dateKey, -1)
                                } else {
                                    val (ny, nm) = CanteenPdfReportHelper.shiftMonth(year, month, -1)
                                    year = ny
                                    month = nm
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("pdf_export_prev_period")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = strings.statsPrevPeriodDesc,
                                tint = textPrimary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = reportType == CanteenReportType.DAILY) {
                                    showDayPicker = true
                                }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (reportType == CanteenReportType.DAILY) {
                                    Icons.Rounded.DateRange
                                } else {
                                    Icons.Rounded.CalendarMonth
                                },
                                contentDescription = null,
                                tint = accentText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = periodDisplayLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                if (reportType == CanteenReportType.DAILY) {
                                    dateKey = CanteenPdfReportHelper.shiftDateKey(dateKey, +1)
                                } else {
                                    val (ny, nm) = CanteenPdfReportHelper.shiftMonth(year, month, +1)
                                    year = ny
                                    month = nm
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("pdf_export_next_period")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = strings.statsNextPeriodDesc,
                                tint = textPrimary
                            )
                        }
                    }
                }
            }

            // Live Preview Strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = previewBg,
                border = BorderStroke(1.dp, borderCol),
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = previewText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = accentText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            // Include Student Details Toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = cardBg,
                border = BorderStroke(1.dp, borderCol),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { includeDetails = !includeDetails }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.pdfExportIncludeDetailsLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = strings.pdfExportIncludeDetailsSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary
                        )
                    }
                    Switch(
                        checked = includeDetails,
                        onCheckedChange = { includeDetails = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CanteenSoftColors.OrangePrimary,
                            uncheckedThumbColor = if (isDark) CanteenSoftColors.DarkTextSecondary else Color.White,
                            uncheckedTrackColor = if (isDark) CanteenSoftColors.DarkBorder else CanteenSoftColors.PeachSoft,
                            uncheckedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag("pdf_export_include_details_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, borderCol),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = textPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pdf_export_cancel_button")
                ) {
                    Text(strings.cancelButton, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        onConfirmExport(
                            CanteenPdfExportRequest(
                                type = reportType,
                                dateKey = dateKey,
                                year = year,
                                month = month,
                                includeStudentDetails = includeDetails
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CanteenSoftColors.OrangePrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("pdf_export_confirm_button")
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_pdf_report),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.pdfExportConfirmButton, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDayPicker) {
        val initialMillis = remember(dateKey) {
            runCatching {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(dateKey)?.time
            }.getOrNull()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDayPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            dateKey = fmt.format(Date(selectedMillis))
                        }
                        showDayPicker = false
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(strings.validateButton, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDayPicker = false }) {
                    Text(strings.cancelButton)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
