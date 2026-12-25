package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.ui.components.bidiInputTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.History
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.example.R
import com.example.ui.components.CanteenHeaderActionButton
import com.example.ui.components.CanteenSoftColors
import com.example.ui.components.CanteenWaveHeader
import com.example.ui.components.LightScreenBackdrop
import com.example.ui.components.StudentAvatar
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.AcceptedGreenBgSoft
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.ErrorRedBgSoft
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.HorizonBreakpoints
import com.example.ui.theme.KpiPurpleBg
import com.example.ui.theme.LocalIsAppDarkTheme
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.WarningOrangeBgSoft
import com.example.ui.theme.WarningOrangeMid
import com.example.ui.viewmodel.HistoryRow
import com.example.ui.viewmodel.HistorySummary
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    summary: HistorySummary,
    onDateChanged: (String) -> Unit,
    onExportCsv: (String) -> Unit,
    onOpenPdfExport: (String) -> Unit = {},
    onToggleAttendance: (HistoryRow, Boolean) -> Unit,
    onOpenMenu: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val isDark = LocalIsAppDarkTheme.current
    val locale = remember(strings.languageCode) { MainViewModel.localeForLanguage(strings.languageCode) }

    val cardBg = if (isDark) CanteenSoftColors.DarkCard else CanteenSoftColors.CardWhite
    val borderCol = if (isDark) CanteenSoftColors.DarkBorder else CanteenSoftColors.PeachSoft
    val softAccentBg = if (isDark) Color(0xFF3A2417) else CanteenSoftColors.PeachSoft
    val tableHeaderBg = if (isDark) CanteenSoftColors.DarkCardElevated else CanteenSoftColors.PeachSoft.copy(alpha = 0.55f)
    val accentText = if (isDark) Color(0xFFFFA863) else CanteenSoftColors.OrangePrimary
    val textPrimary = if (isDark) CanteenSoftColors.DarkTextPrimary else CanteenSoftColors.TextPrimary
    val textSecondary = if (isDark) CanteenSoftColors.DarkTextSecondary else CanteenSoftColors.TextSecondary
    val dividerCol = if (isDark) CanteenSoftColors.DarkChartGrid else CanteenSoftColors.ChartGrid
    val fieldBg = if (isDark) CanteenSoftColors.DarkCardElevated else CanteenSoftColors.BackgroundCream
    val greenCardBg = if (isDark) Color(0xFF143120) else AcceptedGreenBgSoft
    val orangeCardBg = if (isDark) Color(0xFF3A2412) else WarningOrangeBgSoft
    val purpleCardBg = if (isDark) Color(0xFF281F44) else KpiPurpleBg

    var statusFilter by remember { mutableStateOf("TOUS") } // TOUS, PRESENTS, ABSENTS
    var searchQuery by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val displayDate = remember(summary.dateKey, locale) {
        runCatching {
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outFmt = SimpleDateFormat("dd/MM/yyyy", locale)
            outFmt.format(inFmt.parse(summary.dateKey)!!)
        }.getOrDefault(summary.dateKey)
    }

    val filteredRows = remember(summary.rows, statusFilter, searchQuery) {
        summary.rows.filter { row ->
            val matchesStatus = when (statusFilter) {
                "PRESENTS" -> row.isPresent
                "ABSENTS" -> !row.isPresent
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() ||
                row.student.firstName.contains(searchQuery, ignoreCase = true) ||
                row.student.lastName.contains(searchQuery, ignoreCase = true) ||
                row.student.fullName.contains(searchQuery, ignoreCase = true) ||
                row.student.className.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isPhone = HorizonBreakpoints.isPhoneWidth(maxWidth)
        val hPad = if (isPhone) 14.dp else 22.dp
        val vPad = if (isPhone) 12.dp else 16.dp

        LightScreenBackdrop()

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            CanteenWaveHeader(
                title = strings.historyTitle,
                subtitle = displayDate,
                icon = Icons.Rounded.History,
                applyStatusBarPadding = true,
                onIconClick = if (isPhone) onOpenMenu else null,
                iconContentDescription = if (isPhone && onOpenMenu != null) strings.mainMenuDesc else strings.historyTitle,
                trailingActions = {
                    CanteenHeaderActionButton(
                        icon = ImageVector.vectorResource(R.drawable.ic_pdf_report),
                        contentDescription = strings.pdfExportButtonDesc,
                        onClick = { onOpenPdfExport(summary.dateKey) },
                        testTag = "history_export_pdf_button"
                    )
                    CanteenHeaderActionButton(
                        icon = Icons.Outlined.FileDownload,
                        contentDescription = strings.csvButton,
                        onClick = { onExportCsv(summary.dateKey) }
                    )
                    CanteenHeaderActionButton(
                        icon = Icons.Rounded.CalendarMonth,
                        contentDescription = strings.pickDateDesc,
                        onClick = { showDatePicker = true },
                        testTag = "history_date_picker_button"
                    )
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = hPad)
                    .padding(top = if (isPhone) 4.dp else 8.dp, bottom = if (isPhone) 0.dp else vPad),
                verticalArrangement = Arrangement.spacedBy(if (isPhone) 12.dp else 14.dp)
            ) {
            if (isPhone) {
                // Compact pill date quick-selector bar matching Soft UI style
                Surface(
                    shape = RoundedCornerShape(50),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderCol),
                    shadowElevation = if (isDark) 0.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .clickable { showDatePicker = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = strings.pickDateDesc,
                                tint = accentText,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = displayDate,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(softAccentBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = strings.pickDateDesc,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentText
                            )
                        }
                    }
                }
            }

            val isWideTablet = this@BoxWithConstraints.maxWidth >= 840.dp
            val tableContent: @Composable (Modifier) -> Unit = { tableModifier ->
                Surface(
                    modifier = tableModifier,
                    shape = RoundedCornerShape(24.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, borderCol),
                    shadowElevation = if (isDark) 0.dp else 1.dp
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(tableHeaderBg)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                strings.tableHeaderTime,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = textSecondary,
                                modifier = Modifier.width(74.dp)
                            )
                            Text(
                                strings.tableHeaderStudent,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = textSecondary,
                                modifier = Modifier.weight(1.7f)
                            )
                            Text(
                                strings.tableHeaderClass,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = textSecondary,
                                modifier = Modifier.weight(0.75f)
                            )
                            Text(
                                strings.tableHeaderStatus,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = textSecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = borderCol)

                        if (filteredRows.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.noMatchingAttendance,
                                    color = textSecondary
                                )
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(filteredRows, key = { it.student.id }) { row ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = row.timeFormatted ?: "—",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textPrimary,
                                            modifier = Modifier.width(74.dp)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .weight(1.7f)
                                                .padding(end = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StudentAvatar(
                                                student = row.student,
                                                size = 40.dp,
                                                modifier = Modifier.testTag("history_student_avatar_${row.student.id}")
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = row.student.fullName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (row.method != null) {
                                                    Text(
                                                        text = when (row.method) {
                                                            "QR_BADGE" -> strings.methodQrBadge
                                                            "MANUEL" -> strings.methodManual
                                                            else -> strings.methodFacial
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = textSecondary
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = row.student.className,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = textPrimary,
                                            modifier = Modifier.weight(0.75f)
                                        )
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            HistoryStatusTogglePill(
                                                isPresent = row.isPresent,
                                                testTag = "history_toggle_status_${row.student.id}",
                                                onClick = { onToggleAttendance(row, !row.isPresent) }
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = dividerCol)
                                }
                            }
                        }
                    }
                }
            }

            if (isWideTablet) {
                // WIDE TABLET: Two-column Soft UI panel (summary & filters | attendance table)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.34f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HistorySummaryCard(
                            value = "${summary.presentCount}",
                            label = strings.presentPlural,
                            bgColor = greenCardBg,
                            accentColor = AcceptedGreenMid,
                            isPersonIcon = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HistorySummaryCard(
                            value = "${summary.absentCount}",
                            label = strings.absentPlural,
                            bgColor = orangeCardBg,
                            accentColor = WarningOrangeMid,
                            isPersonIcon = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HistorySummaryCard(
                            value = "${summary.attendanceRatePercent}%",
                            label = strings.attendanceRateLabel,
                            bgColor = purpleCardBg,
                            accentColor = PrimaryViolet,
                            isPersonIcon = false,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderCol),
                            shadowElevation = if (isDark) 0.dp else 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text(strings.searchShortPlaceholder, color = textSecondary) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Outlined.Search,
                                            contentDescription = null,
                                            tint = accentText
                                        )
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc, tint = textPrimary)
                                            }
                                        }
                                    },
                                    textStyle = bidiInputTextStyle(searchQuery),
                                    singleLine = true,
                                    shape = RoundedCornerShape(50),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = accentText.copy(alpha = 0.7f),
                                        unfocusedBorderColor = borderCol,
                                        focusedContainerColor = fieldBg,
                                        unfocusedContainerColor = fieldBg,
                                        focusedTextColor = textPrimary,
                                        unfocusedTextColor = textPrimary,
                                        cursorColor = accentText
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val wideFilters = listOf(
                                        "TOUS" to "${strings.filterAll} (${summary.rows.size})",
                                        "PRESENTS" to "${strings.presentPlural} (${summary.presentCount})",
                                        "ABSENTS" to "${strings.absentPlural} (${summary.absentCount})"
                                    )
                                    wideFilters.forEach { (key, label) ->
                                        val isSelected = statusFilter == key
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { statusFilter = key },
                                            shape = RoundedCornerShape(50),
                                            leadingIcon = if (isSelected) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            } else null,
                                            label = {
                                                Text(
                                                    text = label,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = CanteenSoftColors.OrangePrimary,
                                                selectedLabelColor = Color.White,
                                                selectedLeadingIconColor = Color.White,
                                                containerColor = cardBg,
                                                labelColor = textPrimary
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = isSelected,
                                                borderColor = borderCol,
                                                selectedBorderColor = CanteenSoftColors.OrangePrimary,
                                                borderWidth = 1.dp,
                                                selectedBorderWidth = 1.dp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    tableContent(
                        Modifier
                            .weight(0.66f)
                            .fillMaxSize()
                    )
                }
            } else {
                // 3 Summary Cards
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 480.dp
                    val isVeryNarrow = maxWidth < 320.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            HistorySummaryCard(
                                value = "${summary.presentCount}",
                                label = strings.presentPlural,
                                bgColor = greenCardBg,
                                accentColor = AcceptedGreenMid,
                                isPersonIcon = false,
                                modifier = Modifier.weight(1f)
                            )
                            HistorySummaryCard(
                                value = "${summary.absentCount}",
                                label = strings.absentPlural,
                                bgColor = orangeCardBg,
                                accentColor = WarningOrangeMid,
                                isPersonIcon = true,
                                modifier = Modifier.weight(1f)
                            )
                            HistorySummaryCard(
                                value = "${summary.attendanceRatePercent}%",
                                label = strings.attendanceRateLabel,
                                bgColor = purpleCardBg,
                                accentColor = PrimaryViolet,
                                isPersonIcon = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else if (isVeryNarrow) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HistorySummaryCard(
                                value = "${summary.presentCount}",
                                label = strings.presentPlural,
                                bgColor = greenCardBg,
                                accentColor = AcceptedGreenMid,
                                isPersonIcon = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HistorySummaryCard(
                                value = "${summary.absentCount}",
                                label = strings.absentPlural,
                                bgColor = orangeCardBg,
                                accentColor = WarningOrangeMid,
                                isPersonIcon = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HistorySummaryCard(
                                value = "${summary.attendanceRatePercent}%",
                                label = strings.attendanceRateLabel,
                                bgColor = purpleCardBg,
                                accentColor = PrimaryViolet,
                                isPersonIcon = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HistorySummaryCard(
                                    value = "${summary.presentCount}",
                                    label = strings.presentPlural,
                                    bgColor = greenCardBg,
                                    accentColor = AcceptedGreenMid,
                                    isPersonIcon = false,
                                    modifier = Modifier.weight(1f)
                                )
                                HistorySummaryCard(
                                    value = "${summary.absentCount}",
                                    label = strings.absentPlural,
                                    bgColor = orangeCardBg,
                                    accentColor = WarningOrangeMid,
                                    isPersonIcon = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            HistorySummaryCard(
                                value = "${summary.attendanceRatePercent}%",
                                label = strings.attendanceRateLabel,
                                bgColor = purpleCardBg,
                                accentColor = PrimaryViolet,
                                isPersonIcon = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Filters + Search
                if (isPhone) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = cardBg,
                            shadowElevation = if (isDark) 0.dp else 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text(strings.searchHistoryPlaceholder, color = textSecondary) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = accentText
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc, tint = textPrimary)
                                        }
                                    }
                                },
                                textStyle = bidiInputTextStyle(searchQuery),
                                singleLine = true,
                                shape = RoundedCornerShape(50),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accentText.copy(alpha = 0.7f),
                                    unfocusedBorderColor = borderCol,
                                    focusedContainerColor = cardBg,
                                    unfocusedContainerColor = cardBg,
                                    focusedTextColor = textPrimary,
                                    unfocusedTextColor = textPrimary,
                                    cursorColor = accentText
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val phoneFilters = listOf(
                                "TOUS" to "${strings.filterAll} (${summary.rows.size})",
                                "PRESENTS" to "${strings.presentPlural} (${summary.presentCount})",
                                "ABSENTS" to "${strings.absentPlural} (${summary.absentCount})"
                            )
                            phoneFilters.forEach { (key, label) ->
                                val isSelected = statusFilter == key
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { statusFilter = key },
                                    shape = RoundedCornerShape(50),
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    label = {
                                        Text(
                                            text = label,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CanteenSoftColors.OrangePrimary,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White,
                                        containerColor = cardBg,
                                        labelColor = textPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = borderCol,
                                        selectedBorderColor = CanteenSoftColors.OrangePrimary,
                                        borderWidth = 1.dp,
                                        selectedBorderWidth = 1.dp
                                    )
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tabletFilters = listOf(
                            "TOUS" to strings.filterAll,
                            "PRESENTS" to strings.presentPlural,
                            "ABSENTS" to strings.absentPlural
                        )
                        tabletFilters.forEach { (key, label) ->
                            val isSelected = statusFilter == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { statusFilter = key },
                                shape = RoundedCornerShape(50),
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CanteenSoftColors.OrangePrimary,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White,
                                    containerColor = cardBg,
                                    labelColor = textPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = borderCol,
                                    selectedBorderColor = CanteenSoftColors.OrangePrimary,
                                    borderWidth = 1.dp,
                                    selectedBorderWidth = 1.dp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(strings.searchShortPlaceholder, color = textSecondary) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = accentText
                                )
                            },
                            textStyle = bidiInputTextStyle(searchQuery),
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentText.copy(alpha = 0.7f),
                                unfocusedBorderColor = borderCol,
                                focusedContainerColor = cardBg,
                                unfocusedContainerColor = cardBg,
                                focusedTextColor = textPrimary,
                                unfocusedTextColor = textPrimary,
                                cursorColor = accentText
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (isPhone) {
                    // MOBILE CARDS LIST
                    if (filteredRows.isEmpty()) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderCol),
                            shadowElevation = if (isDark) 0.dp else 4.dp
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.noMatchingAttendance,
                                    color = textSecondary
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 104.dp)
                        ) {
                            items(filteredRows, key = { it.student.id }) { row ->
                                MobileHistoryCard(
                                    row = row,
                                    onToggleStatus = { onToggleAttendance(row, !row.isPresent) }
                                )
                            }
                        }
                    }
                } else {
                    tableContent(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onDateChanged(fmt.format(Date(selectedMillis)))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(strings.validateButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancelButton)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun HistoryStatusTogglePill(
    isPresent: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val isDark = LocalIsAppDarkTheme.current
    val actionDesc = if (isPresent) strings.markAbsentActionDesc else strings.markPresentActionDesc
    val bgColor = if (isPresent) {
        if (isDark) Color(0xFF143120) else AcceptedGreenBgSoft
    } else {
        if (isDark) Color(0xFF3E1C1E) else ErrorRedBgSoft
    }
    val fgColor = if (isPresent) {
        if (isDark) Color(0xFF6EE7A0) else AcceptedGreenDark
    } else {
        if (isDark) Color(0xFFFF8F8F) else ErrorRedMid
    }
    val dotColor = if (isPresent) {
        if (isDark) Color(0xFF4ADE80) else AcceptedGreenMid
    } else {
        if (isDark) Color(0xFFF87171) else ErrorRedMid
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(
            width = 1.dp,
            color = dotColor.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClickLabel = actionDesc, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isPresent) strings.statusPresent else strings.statusAbsent,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = fgColor,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = actionDesc,
                tint = fgColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun MobileHistoryCard(
    row: HistoryRow,
    onToggleStatus: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val isDark = LocalIsAppDarkTheme.current
    val cardBg = if (isDark) CanteenSoftColors.DarkCard else MaterialTheme.colorScheme.surface
    val badgeBg = if (isDark) Color(0xFF281F44) else SoftLavender
    val violetFg = if (isDark) Color(0xFFC4B5FD) else PrimaryViolet
    val textPrimary = if (isDark) CanteenSoftColors.DarkTextPrimary else MaterialTheme.colorScheme.onSurface
    val textSecondary = if (isDark) CanteenSoftColors.DarkTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = if (isDark) BorderStroke(1.dp, CanteenSoftColors.DarkBorder) else null,
        shadowElevation = if (isDark) 0.dp else 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StudentAvatar(
                student = row.student,
                size = 44.dp,
                modifier = Modifier.testTag("history_student_avatar_${row.student.id}")
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = row.student.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                        Text(
                            text = row.student.className,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = violetFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (row.method != null) {
                        Text(
                            text = when (row.method) {
                                "QR_BADGE" -> strings.methodQrBadge
                                "MANUEL" -> strings.methodManualShort
                                else -> strings.methodFacialShort
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HistoryStatusTogglePill(
                    isPresent = row.isPresent,
                    testTag = "history_toggle_status_${row.student.id}",
                    onClick = onToggleStatus
                )

                Text(
                    text = row.timeFormatted ?: "—",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = violetFg
                )
            }
        }
    }
}

@Composable
private fun HistorySummaryCard(
    value: String,
    label: String,
    bgColor: Color,
    accentColor: Color,
    isPersonIcon: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsAppDarkTheme.current
    val textPrimary = if (isDark) CanteenSoftColors.DarkTextPrimary else com.example.ui.theme.TextPrimaryNavy
    val textSecondary = if (isDark) CanteenSoftColors.DarkTextSecondary else com.example.ui.theme.TextSecondarySlate
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = if (isDark) BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)) else null,
        shadowElevation = if (isDark) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPersonIcon) Icons.Rounded.Person else Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
