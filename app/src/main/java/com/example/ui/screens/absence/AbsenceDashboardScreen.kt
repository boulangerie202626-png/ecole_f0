package com.example.ui.screens.absence

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.motion.AnimatedCounterText
import com.example.ui.motion.HorizonMotion
import com.example.ui.motion.LocalReducedMotion
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.pressBounceClickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.absence.AbsenceAnalytics
import com.example.absence.AbsenceDashboardKpis
import com.example.absence.AtRiskStudentItem
import com.example.absence.ClassCallCardUi
import com.example.absence.LevelSummaryStats
import com.example.absence.TrendDayPoint
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.absence.LevelEntity
import com.example.ui.viewmodel.AbsencePeriodFilter

@Composable
fun AbsenceDashboardScreen(
    selectedDateKey: String,
    periodFilter: AbsencePeriodFilter,
    dateRange: Pair<String, String>,
    levels: List<LevelEntity>,
    classes: List<SchoolClassEntity>,
    levelFilter: String?,
    classFilter: String?,
    kpis: AbsenceDashboardKpis,
    trendPoints: List<TrendDayPoint>,
    levelSummaries: List<LevelSummaryStats>,
    classCards: List<ClassCallCardUi>,
    atRiskStudents: List<AtRiskStudentItem> = emptyList(),
    onChangePeriod: (AbsencePeriodFilter) -> Unit,
    onChangeLevelFilter: (String?) -> Unit,
    onChangeClassFilter: (String?) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
    onQuickOpenRollCall: () -> Unit,
    onQuickOpenLate: () -> Unit,
    onQuickOpenSms: () -> Unit,
    onQuickOpenStats: () -> Unit = onQuickOpenLate,
    onQuickOpenSettings: () -> Unit = onQuickOpenSms,
    onQuickOpenStudents: () -> Unit = {},
    onOpenStudent: (Int) -> Unit = {}
) {
    val s = LocalAbsenceStrings.current
    val c = LocalAbsColors.current
    var showFilters by remember { mutableStateOf(false) }
    var showCharts by remember { mutableStateOf(false) }

    val totalClasses = (kpis.completedCallsCount + kpis.pendingCallsCount).coerceAtLeast(classes.size)
    val completedCalls = kpis.completedCallsCount.coerceAtMost(totalClasses)
    val pendingCalls = kpis.pendingCallsCount.coerceAtLeast(0)
    val callProgress = if (totalClasses > 0) completedCalls.toFloat() / totalClasses.toFloat() else 0f

    val pendingTitleText = when {
        pendingCalls <= 0 -> when (s.languageCode.uppercase()) {
            "AR" -> "جميع الأقسام مكتملة"
            "EN" -> "All classes completed"
            else -> "Toutes les classes sont à jour"
        }
        s.languageCode.uppercase() == "AR" -> "$pendingCalls قسم في الانتظار"
        s.languageCode.uppercase() == "EN" -> "$pendingCalls classes pending"
        pendingCalls == 1 -> "1 classe en attente"
        else -> "$pendingCalls classes en attente"
    }
    val pendingSubtitleText = when {
        pendingCalls <= 0 -> when (s.languageCode.uppercase()) {
            "AR" -> "تم تسجيل الحضور لجميع الأقسام اليوم."
            "EN" -> "Roll call has been completed for today."
            else -> "L'appel du jour est terminé."
        }
        s.languageCode.uppercase() == "AR" -> "لم يتم تسجيل الحضور بعد."
        s.languageCode.uppercase() == "EN" -> "Roll call has not been taken yet."
        else -> "L'appel n'a pas encore été effectué."
    }
    val rollCallCtaLabel = when (s.languageCode.uppercase()) {
        "AR" -> "تسجيل الحضور"
        "EN" -> "Take roll call"
        else -> "Faire l'appel"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AbsPurpleWaveBackdrop(modifier = Modifier.fillMaxSize())

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 720.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (isWide) 24.dp else 14.dp,
                    vertical = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Sleek white pill date selector with crisp < / > chevrons
                item {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = c.card,
                        border = BorderStroke(1.dp, c.border),
                        shadowElevation = if (c.isDark) 0.dp else 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .clickable { showFilters = !showFilters }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = onPreviousDay,
                                modifier = Modifier.testTag("abs_dash_prev_day")
                            ) {
                                AbsChevronMark(
                                    pointLeft = true,
                                    color = c.purpleText,
                                    size = 16.dp,
                                    strokeWidth = 2.8.dp
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(c.purpleSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = c.purpleText,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Text(
                                    text = s.formatDateKey(selectedDateKey),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = c.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = onNextDay,
                                modifier = Modifier.testTag("abs_dash_next_day")
                            ) {
                                AbsChevronMark(
                                    pointLeft = false,
                                    color = c.purpleText,
                                    size = 16.dp,
                                    strokeWidth = 2.8.dp
                                )
                            }
                        }
                    }
                }

                // Expandable period / level / class filters
                item {
                    AnimatedVisibility(
                        visible = showFilters,
                        enter = fadeIn(tween(180)) + expandVertically(tween(240, easing = HorizonMotion.EmphasizedDecelerate)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(200, easing = HorizonMotion.EmphasizedAccelerate))
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AbsencePeriodFilter.entries.forEach { pf ->
                                    FilterChip(
                                        selected = periodFilter == pf,
                                        onClick = { onChangePeriod(pf) },
                                        label = { Text(pf.localizedLabel(s.languageCode)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AbsColors.PurplePrimary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = levelFilter == null,
                                    onClick = { onChangeLevelFilter(null) },
                                    label = { Text(s.allLevels) }
                                )
                                levels.forEach { lvl ->
                                    FilterChip(
                                        selected = levelFilter == lvl.code,
                                        onClick = { onChangeLevelFilter(if (levelFilter == lvl.code) null else lvl.code) },
                                        label = { Text(lvl.code) }
                                    )
                                }
                            }
                            val filteredClasses = if (levelFilter == null) classes else classes.filter {
                                AbsenceAnalytics.resolveLevelCode(it) == levelFilter
                            }
                            if (filteredClasses.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = classFilter == null,
                                        onClick = { onChangeClassFilter(null) },
                                        label = { Text(s.allClasses) }
                                    )
                                    filteredClasses.forEach { cls ->
                                        FilterChip(
                                            selected = classFilter == cls.name,
                                            onClick = { onChangeClassFilter(if (classFilter == cls.name) null else cls.name) },
                                            label = { Text(cls.name) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Exact 3x2 Vibrant KPI Gradient Grid matching mockup
                item {
                    StaggeredEntrance(index = 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MockupKpiTile(
                                value = "${kpis.totalStudents}",
                                label = s.kpiStudents,
                                icon = Icons.Rounded.Groups,
                                gradient = Brush.verticalGradient(listOf(Color(0xFFFFC12A), Color(0xFFFF7A00))),
                                shadowColor = Color(0xFFFF8A00),
                                useWhiteCircleBadge = false,
                                iconTint = Color.White,
                                onClick = onQuickOpenStudents,
                                testTag = "abs_kpi_students",
                                modifier = Modifier.weight(1f)
                            )
                            MockupKpiTile(
                                value = "${kpis.presentCount}",
                                label = s.kpiPresent,
                                icon = Icons.Rounded.Check,
                                gradient = Brush.verticalGradient(listOf(Color(0xFF42E264), Color(0xFF12AE3F))),
                                shadowColor = Color(0xFF15B443),
                                useWhiteCircleBadge = true,
                                iconTint = Color(0xFF15A940),
                                onClick = onQuickOpenRollCall,
                                testTag = "abs_kpi_present",
                                modifier = Modifier.weight(1f)
                            )
                            MockupKpiTile(
                                value = "${kpis.absentCount}",
                                label = s.kpiAbsent,
                                icon = Icons.Rounded.Close,
                                gradient = Brush.verticalGradient(listOf(Color(0xFFFF6E6E), Color(0xFFEA2838))),
                                shadowColor = Color(0xFFEB2C3B),
                                useWhiteCircleBadge = true,
                                iconTint = Color(0xFFEA2838),
                                onClick = onQuickOpenRollCall,
                                testTag = "abs_kpi_absent",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MockupKpiTile(
                                value = "${kpis.justifiedCount}",
                                label = s.kpiJustified,
                                icon = Icons.Outlined.Schedule,
                                gradient = Brush.verticalGradient(listOf(Color(0xFF28D2E2), Color(0xFF0499B6))),
                                shadowColor = Color(0xFF059BB8),
                                useWhiteCircleBadge = false,
                                iconTint = Color.White,
                                onClick = onQuickOpenRollCall,
                                testTag = "abs_kpi_justified",
                                modifier = Modifier.weight(1f)
                            )
                            MockupKpiTile(
                                value = "${kpis.lateCount}",
                                label = s.kpiLate,
                                icon = Icons.Rounded.Groups,
                                gradient = Brush.verticalGradient(listOf(Color(0xFF29DAED), Color(0xFF009ED8))),
                                shadowColor = Color(0xFF00A2DC),
                                useWhiteCircleBadge = false,
                                iconTint = Color.White,
                                onClick = onQuickOpenLate,
                                testTag = "abs_kpi_late",
                                modifier = Modifier.weight(1f)
                            )
                            MockupKpiTile(
                                value = "$completedCalls/$totalClasses",
                                label = s.kpiClassesOk,
                                icon = Icons.Rounded.School,
                                gradient = Brush.verticalGradient(listOf(Color(0xFF935AFF), Color(0xFF5923DB))),
                                shadowColor = Color(0xFF5F28E0),
                                useWhiteCircleBadge = false,
                                iconTint = Color.White,
                                onClick = onQuickOpenRollCall,
                                testTag = "abs_kpi_classes",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    }
                }

                // 3. Pending Classes Cream/Peach Progress Banner matching mockup
                item {
                    StaggeredEntrance(index = 1) {
                    val isComplete = pendingCalls <= 0
                    val bannerBg = if (c.isDark) {
                        if (isComplete) {
                            Brush.horizontalGradient(listOf(Color(0xFF102E21), Color(0xFF0E261C)))
                        } else {
                            Brush.horizontalGradient(listOf(Color(0xFF2D2212), Color(0xFF261C0E)))
                        }
                    } else {
                        if (isComplete) {
                            Brush.horizontalGradient(listOf(Color(0xFFEDFCF2), Color(0xFFE3F9EC)))
                        } else {
                            Brush.horizontalGradient(listOf(Color(0xFFFFF4E3), Color(0xFFFFEDCF)))
                        }
                    }
                    val bannerBorder = if (c.isDark) {
                        if (isComplete) Color(0xFF1E6E47) else Color(0xFF6B4C1A)
                    } else {
                        if (isComplete) Color(0xFF86EFAC) else Color(0xFFFCD28A)
                    }
                    val accentColor = if (isComplete) {
                        if (c.isDark) Color(0xFF4ADE80) else Color(0xFF16A34A)
                    } else {
                        if (c.isDark) Color(0xFFFBBF24) else Color(0xFFFF8F00)
                    }
                    val dividerTint = if (c.isDark) {
                        if (isComplete) Color(0xFF1B573A) else Color(0xFF5A4016)
                    } else {
                        if (isComplete) Color(0xFFBBF7D0) else Color(0xFFF6D49B)
                    }
                    val trackColor = if (c.isDark) {
                        Color.White.copy(alpha = 0.14f)
                    } else {
                        if (isComplete) Color(0xFFD1FAE5) else Color(0xFFE2DDD4)
                    }
                    val badgeBgColor = if (c.isDark) {
                        if (isComplete) Color(0xFF102E21) else Color(0xFF2D2212)
                    } else {
                        if (isComplete) Color(0xFFEDFCF2) else Color(0xFFFFF4E3)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (c.isDark) 0.dp else 4.dp,
                                shape = RoundedCornerShape(22.dp),
                                ambientColor = accentColor.copy(alpha = 0.22f),
                                spotColor = accentColor.copy(alpha = 0.22f)
                            )
                            .clip(RoundedCornerShape(22.dp))
                            .background(bannerBg)
                            .pressBounceClickable(pressedScale = 0.975f, onClick = onQuickOpenRollCall)
                            .testTag("dash_pending_classes_banner")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, bannerBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Large outlined Calendar + Clock icon
                                CalendarClockOutlineIcon(
                                    tint = accentColor,
                                    badgeBg = badgeBgColor,
                                    modifier = Modifier.size(60.dp)
                                )

                                // Thin vertical divider
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(56.dp)
                                        .background(dividerTint)
                                )

                                // Title, Subtitle, Progress Bar, and Right Controls
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pendingTitleText,
                                                fontSize = 15.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = c.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = pendingSubtitleText,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = c.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(if (c.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.85f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AbsChevronMark(
                                                pointLeft = false,
                                                color = c.textPrimary,
                                                size = 11.dp,
                                                strokeWidth = 2.2.dp
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Sleek rounded progress bar
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(trackColor)
                                        ) {
                                            val targetFillFraction = when {
                                                totalClasses <= 0 -> 0f
                                                callProgress <= 0f -> 0.08f
                                                else -> callProgress.coerceIn(0.08f, 1f)
                                            }
                                            val reducedMotion = LocalReducedMotion.current
                                            val fillFraction by animateFloatAsState(
                                                targetValue = targetFillFraction,
                                                animationSpec = if (reducedMotion) tween(0) else HorizonMotion.subtleSpring(),
                                                label = "dash_call_progress_fill"
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(fillFraction)
                                                    .height(10.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(accentColor)
                                            )
                                        }
                                        Text(
                                            text = "$completedCalls / $totalClasses",
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = c.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                // 4. Primary Purple Pill CTA "Faire l'appel" with 3 left action rays & megaphone icon
                item {
                    StaggeredEntrance(index = 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 3 diagonal purple rays pointing outward on the start side (mirrored in RTL)
                        val ctaIsRtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
                            androidx.compose.ui.unit.LayoutDirection.Rtl
                        Canvas(
                            modifier = Modifier
                                .width(26.dp)
                                .height(46.dp)
                        ) {
                            val strokeW = 3.2.dp.toPx()
                            fun mx(fraction: Float): Float =
                                size.width * if (ctaIsRtl) (1f - fraction) else fraction
                            drawLine(
                                color = Color(0xFF7B3EFF),
                                start = Offset(mx(0.28f), size.height * 0.14f),
                                end = Offset(mx(0.88f), size.height * 0.36f),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFF6B2CF0),
                                start = Offset(mx(0.08f), size.height * 0.56f),
                                end = Offset(mx(0.72f), size.height * 0.52f),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFF5D21DE),
                                start = Offset(mx(0.44f), size.height * 0.88f),
                                end = Offset(mx(0.86f), size.height * 0.68f),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                        }

                        val ctaGradientColors = if (ctaIsRtl) {
                            listOf(Color(0xFF4C1DCA), Color(0xFF6428E6), Color(0xFF9C5CFF))
                        } else {
                            listOf(Color(0xFF9C5CFF), Color(0xFF6428E6), Color(0xFF4C1DCA))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(50),
                                    ambientColor = AbsColors.PurplePrimary.copy(alpha = 0.45f),
                                    spotColor = AbsColors.PurplePrimary.copy(alpha = 0.45f)
                                )
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(colors = ctaGradientColors)
                                )
                                .pressBounceClickable(pressedScale = 0.965f, onClick = onQuickOpenRollCall)
                                .testTag("abs_cta_rollcall")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Spacer(modifier = Modifier.width(14.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    WhiteMegaphoneIcon(modifier = Modifier.size(30.dp))
                                    Text(
                                        text = rollCallCtaLabel,
                                        color = Color.White,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.20f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AbsChevronMark(
                                        pointLeft = false,
                                        color = Color.White,
                                        size = 13.dp,
                                        strokeWidth = 2.4.dp
                                    )
                                }
                            }
                        }
                    }
                    }
                }

                // 5. "Vue d'ensemble" Donut Card (Donut LEFT, Legend RIGHT matching mockup)
                item {
                    StaggeredEntrance(index = 3) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = c.card,
                        border = BorderStroke(1.dp, c.border),
                        shadowElevation = if (c.isDark) 0.dp else 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BarChart,
                                        contentDescription = null,
                                        tint = c.purpleText,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = s.overviewTitle,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = c.textPrimary
                                        )
                                        if (pendingCalls > 0) {
                                            val callsMeta = when (s.languageCode.uppercase()) {
                                                "AR" -> "$completedCalls/$totalClasses أقسام تم تسجيلها"
                                                "EN" -> "$completedCalls/$totalClasses classes called"
                                                else -> "$completedCalls/$totalClasses classes appelées"
                                            }
                                            Text(
                                                text = callsMeta,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = c.textSecondary
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { showCharts = !showCharts },
                                    modifier = Modifier.testTag("abs_overview_expand_btn")
                                ) {
                                    val reducedMotion = LocalReducedMotion.current
                                    val chevronRotation by animateFloatAsState(
                                        targetValue = if (showCharts) 180f else 0f,
                                        animationSpec = if (reducedMotion) tween(0) else HorizonMotion.subtleSpring(),
                                        label = "overview_chevron_rot"
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ExpandMore,
                                        contentDescription = s.chartDetailsDesc,
                                        tint = c.purpleText,
                                        modifier = Modifier.graphicsLayer { rotationZ = chevronRotation }
                                    )
                                }
                            }

                            val uncalledLabel = when (s.languageCode.uppercase()) {
                                "AR" -> "غير مسجل"
                                "EN" -> "Not called"
                                else -> "Non appelés"
                            }
                            val overviewSlices = buildList {
                                add(Triple(s.kpiPresent, kpis.presentCount, AbsColors.GreenSolid))
                                add(Triple(s.kpiAbsent, kpis.absentCount, AbsColors.RedSolid))
                                add(Triple(s.kpiLate, kpis.lateCount, AbsColors.OrangeSolid))
                                if (kpis.uncalledStudentsCount > 0) {
                                    add(Triple(uncalledLabel, kpis.uncalledStudentsCount, if (c.isDark) Color(0xFF475569) else Color(0xFFCBD5E1)))
                                }
                            }
                            DonutBreakdownChart(
                                slices = overviewSlices,
                                centerLabel = s.attendanceCenterLabel,
                                centerValue = "${kpis.attendanceRatePercent}%"
                            )

                            AnimatedVisibility(
                                visible = showCharts,
                                enter = fadeIn(tween(190)) + expandVertically(tween(260, easing = HorizonMotion.EmphasizedDecelerate)),
                                exit = fadeOut(tween(140)) + shrinkVertically(tween(200, easing = HorizonMotion.EmphasizedAccelerate))
                            ) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = s.absencesTrend7Days,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = c.textPrimary
                                    )
                                    SimpleBarTrendChart(
                                        labels = trendPoints.map { it.shortLabel },
                                        values = trendPoints.map { it.absentCount },
                                        barColor = AbsColors.RedSolid
                                    )
                                    Text(
                                        text = s.lateTrendTitle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = c.textPrimary
                                    )
                                    SimpleLineChart(
                                        labels = trendPoints.map { it.shortLabel },
                                        values = trendPoints.map { it.lateCount },
                                        lineColor = AbsColors.OrangeSolid
                                    )
                                }
                            }
                        }
                    }
                    }
                }

                // Automatic repeated-absence alerts card (only shown when alerts exist)
                if (atRiskStudents.isNotEmpty()) {
                    item {
                        StaggeredEntrance(index = 4) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = c.orangeSoft,
                            border = BorderStroke(1.dp, AbsColors.OrangeSolid.copy(alpha = 0.38f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_repeat_alerts_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(AbsColors.OrangeSolid),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Warning,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = s.repeatAlertsTitle,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = c.textPrimary
                                        )
                                        Text(
                                            text = String.format(s.locale, s.repeatAlertsSubtitle, atRiskStudents.size),
                                            fontSize = 11.sp,
                                            color = c.orangeText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                atRiskStudents.take(4).forEach { alert ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = c.card,
                                        border = BorderStroke(1.dp, AbsColors.OrangeSolid.copy(alpha = 0.28f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onOpenStudent(alert.student.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${alert.student.displayFullName} (${alert.student.className})",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = c.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = alert.reason,
                                                    fontSize = 11.sp,
                                                    color = c.redText,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            Text(
                                                text = s.repeatAlertViewStudent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = c.purpleText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }
                }

                item {
                    if (dateRange.first != dateRange.second) {
                        Text(
                            text = String.format(
                                s.locale,
                                s.periodExcludedNote,
                                s.formatDateKey(dateRange.first),
                                s.formatDateKey(dateRange.second)
                            ),
                            fontSize = 11.sp,
                            color = c.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun MockupKpiTile(
    value: String,
    label: String,
    icon: ImageVector,
    gradient: Brush,
    shadowColor: Color,
    useWhiteCircleBadge: Boolean = false,
    iconTint: Color = Color.White,
    onClick: (() -> Unit)? = null,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = 7.dp,
                shape = shape,
                ambientColor = shadowColor.copy(alpha = 0.35f),
                spotColor = shadowColor.copy(alpha = 0.38f)
            )
            .clip(shape)
            .background(gradient)
            .let { if (onClick != null) it.pressBounceClickable(pressedScale = 0.945f, onClick = onClick) else it }
            .testTag(testTag)
            .heightIn(min = 104.dp)
            .padding(horizontal = 8.dp, vertical = 12.dp)
    ) {
        // Subtle top-right translucent chevron circle matching mockup
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(21.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            AbsChevronMark(
                pointLeft = false,
                color = Color.White,
                size = 8.5.dp,
                strokeWidth = 1.9.dp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(top = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (useWhiteCircleBadge) {
                Box(
                    modifier = Modifier
                        .size(31.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(30.dp)
                )
            }
            val numericValue = value.toIntOrNull()
            if (numericValue != null) {
                AnimatedCounterText(
                    targetValue = numericValue,
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            } else {
                Text(
                    text = value,
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.96f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AbsChevronMark(
    pointLeft: Boolean,
    color: Color,
    size: Dp,
    strokeWidth: Dp,
    modifier: Modifier = Modifier
) {
    val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
        androidx.compose.ui.unit.LayoutDirection.Rtl
    val drawLeft = if (isRtl) !pointLeft else pointLeft
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            if (drawLeft) {
                moveTo(w * 0.68f, h * 0.14f)
                lineTo(w * 0.28f, h * 0.50f)
                lineTo(w * 0.68f, h * 0.86f)
            } else {
                moveTo(w * 0.32f, h * 0.14f)
                lineTo(w * 0.72f, h * 0.50f)
                lineTo(w * 0.32f, h * 0.86f)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = strokeWidth.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun CalendarClockOutlineIcon(
    tint: Color,
    badgeBg: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Calendar body
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.08f, h * 0.18f),
            size = Size(w * 0.68f, h * 0.66f),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            style = stroke
        )
        // Top hanger rings
        drawLine(
            color = tint,
            start = Offset(w * 0.26f, h * 0.08f),
            end = Offset(w * 0.26f, h * 0.26f),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.58f, h * 0.08f),
            end = Offset(w * 0.58f, h * 0.26f),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Subtle calendar horizontal line mark
        drawLine(
            color = tint,
            start = Offset(w * 0.22f, h * 0.44f),
            end = Offset(w * 0.48f, h * 0.44f),
            strokeWidth = 2.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.22f, h * 0.62f),
            end = Offset(w * 0.36f, h * 0.62f),
            strokeWidth = 2.8.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Overlapping clock circle at bottom-right
        val clockCenter = Offset(w * 0.72f, h * 0.70f)
        val clockRadius = w * 0.22f
        drawCircle(color = badgeBg, radius = clockRadius + 2.dp.toPx(), center = clockCenter)
        drawCircle(color = tint, radius = clockRadius, center = clockCenter, style = stroke)
        // Clock hands
        drawLine(
            color = tint,
            start = clockCenter,
            end = Offset(clockCenter.x, clockCenter.y - clockRadius * 0.52f),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = clockCenter,
            end = Offset(clockCenter.x + clockRadius * 0.42f, clockCenter.y + clockRadius * 0.14f),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun WhiteMegaphoneIcon(modifier: Modifier = Modifier) {
    val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
        androidx.compose.ui.unit.LayoutDirection.Rtl
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        fun mx(fraction: Float): Float = w * if (isRtl) (1f - fraction) else fraction

        // Cone body angled gently upward (mirrored toward text direction in RTL)
        val cone = Path().apply {
            moveTo(mx(0.16f), h * 0.44f)
            lineTo(mx(0.76f), h * 0.14f)
            lineTo(mx(0.88f), h * 0.72f)
            lineTo(mx(0.20f), h * 0.62f)
            close()
        }
        drawPath(path = cone, color = Color.White)

        // Rounded mouthpiece on start side
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(if (isRtl) w * 0.78f else w * 0.08f, h * 0.42f),
            size = Size(w * 0.14f, h * 0.22f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )

        // Handle angled downward
        val handle = Path().apply {
            moveTo(mx(0.28f), h * 0.60f)
            lineTo(mx(0.42f), h * 0.60f)
            lineTo(mx(0.50f), h * 0.90f)
            lineTo(mx(0.36f), h * 0.90f)
            close()
        }
        drawPath(path = handle, color = Color.White)
    }
}
