package com.example.ui.screens.absence

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.motion.HorizonMotion
import com.example.ui.motion.LocalReducedMotion
import com.example.absence.AbsenceAnalytics
import com.example.data.local.entity.absence.AbsenceStatus
import com.example.data.local.entity.absence.CallState
import com.example.data.local.entity.absence.SmsStatus
import com.example.ui.theme.AcceptedGreenBgSoft
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.ErrorRedBgSoft
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.InfoBlueBgSoft
import com.example.ui.theme.InfoBlueDark
import com.example.ui.theme.InfoBlueMid
import com.example.ui.theme.NeutralGrayBgSoft
import com.example.ui.theme.NeutralGrayDark
import com.example.ui.theme.NeutralGrayMid
import com.example.ui.theme.WarningOrangeBgSoft
import com.example.ui.theme.WarningOrangeDark
import com.example.ui.theme.WarningOrangeMid

data class StatusColors(
    val fg: Color,
    val bg: Color,
    val dot: Color,
    val label: String
)

@Composable
fun callStateColors(
    state: String,
    s: AbsenceStrings = FrenchAbsenceStrings,
    c: AbsDynamicColors = LocalAbsColors.current
): StatusColors = when (state) {
    CallState.COMPLETED -> StatusColors(c.greenText, c.greenSoft, AbsColors.GreenSolid, s.statusCallCompleted)
    CallState.IN_PROGRESS -> StatusColors(c.orangeText, c.orangeSoft, AbsColors.OrangeSolid, s.statusCallInProgress)
    CallState.OVERDUE -> StatusColors(c.redText, c.redSoft, AbsColors.RedSolid, s.statusCallOverdue)
    else -> StatusColors(c.grayText, c.graySoft, AbsColors.GraySolid, s.statusCallNotStarted)
}

@Composable
fun absenceStatusColors(
    status: String,
    s: AbsenceStrings = FrenchAbsenceStrings,
    c: AbsDynamicColors = LocalAbsColors.current
): StatusColors = when (status) {
    AbsenceStatus.PRESENT -> StatusColors(c.greenText, c.greenSoft, AbsColors.GreenSolid, s.statusPresent)
    AbsenceStatus.ABSENT -> StatusColors(c.redText, c.redSoft, AbsColors.RedSolid, s.statusAbsent)
    AbsenceStatus.LATE -> StatusColors(c.orangeText, c.orangeSoft, AbsColors.OrangeSolid, s.statusLate)
    AbsenceStatus.JUSTIFIED -> StatusColors(c.blueText, c.blueSoft, AbsColors.BluePrimary, s.statusJustified)
    else -> StatusColors(c.grayText, c.graySoft, AbsColors.GraySolid, s.statusUnspecified)
}

@Composable
fun smsStatusColors(
    status: String,
    s: AbsenceStrings = FrenchAbsenceStrings,
    c: AbsDynamicColors = LocalAbsColors.current
): StatusColors = when (status) {
    SmsStatus.SENT -> StatusColors(c.greenText, c.greenSoft, AbsColors.GreenSolid, s.smsStatusSent)
    SmsStatus.SCHEDULED -> StatusColors(c.blueText, c.blueSoft, AbsColors.BluePrimary, s.smsStatusScheduled)
    SmsStatus.PENDING -> StatusColors(c.purpleText, c.purpleSoft, AbsColors.PurplePrimary, s.smsStatusPending)
    SmsStatus.FAILED -> StatusColors(c.redText, c.redSoft, AbsColors.RedSolid, s.smsStatusFailed)
    else -> StatusColors(c.grayText, c.graySoft, AbsColors.GraySolid, s.smsStatusCancelled)
}

@Composable
fun StatusPillBadge(
    colors: StatusColors,
    label: String = colors.label,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = colors.bg,
        border = BorderStroke(1.dp, colors.dot.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.dot)
            )
            Text(
                text = label,
                color = colors.fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CallStateLegendBar(modifier: Modifier = Modifier) {
    val s = LocalAbsenceStrings.current
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        StatusPillBadge(callStateColors(CallState.COMPLETED, s))
        StatusPillBadge(callStateColors(CallState.IN_PROGRESS, s))
        StatusPillBadge(callStateColors(CallState.OVERDUE, s))
        StatusPillBadge(callStateColors(CallState.NOT_STARTED, s))
    }
}

@Composable
fun DateStepperCard(
    dateKey: String,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAbsenceStrings.current
    val x = LocalAbsenceExtraStrings.current
    val c = LocalAbsColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = c.card,
        border = BorderStroke(1.dp, c.border),
        shadowElevation = if (c.isDark) 0.dp else 3.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousDay) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.prevDay, tint = c.purpleText)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.purpleSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = c.purpleText,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = s.formatDateKey(dateKey),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = c.textPrimary
                )
                if (dateKey != AbsenceAnalytics.currentDateKey()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = c.purpleSoft,
                        onClick = onToday
                    ) {
                        Text(
                            text = x.todayShort,
                            color = c.purpleText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            IconButton(onClick = onNextDay) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = s.nextDay, tint = c.purpleText)
            }
        }
    }
}

@Composable
fun SimpleBarTrendChart(
    labels: List<String>,
    values: List<Int>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    val reduced = LocalReducedMotion.current
    val growProgress = remember(values) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(values, reduced) {
        if (reduced) {
            growProgress.snapTo(1f)
        } else {
            growProgress.snapTo(0f)
            growProgress.animateTo(
                1f,
                tween(HorizonMotion.CHART_MS, easing = HorizonMotion.EmphasizedDecelerate)
            )
        }
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            if (values.isEmpty()) return@Canvas
            val p = growProgress.value
            val slotW = size.width / values.size
            val barW = (slotW * 0.56f).coerceAtMost(36.dp.toPx())
            values.forEachIndexed { i, v ->
                val frac = (v.toFloat() / maxVal.toFloat()) * p
                val barH = (size.height - 6.dp.toPx()) * frac
                val x = i * slotW + (slotW - barW) / 2f
                val y = size.height - barH
                drawRoundRect(
                    color = barColor.copy(alpha = 0.13f),
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                if (v > 0 && p > 0.01f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barW, barH.coerceAtLeast(4.dp.toPx())),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            labels.forEachIndexed { idx, lbl ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = values.getOrElse(idx) { 0 }.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (values.getOrElse(idx) { 0 } > 0) barColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = lbl,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SimpleLineChart(
    labels: List<String>,
    values: List<Int>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val c = LocalAbsColors.current
    val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    val reduced = LocalReducedMotion.current
    val drawProgress = remember(values) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(values, reduced) {
        if (reduced) {
            drawProgress.snapTo(1f)
        } else {
            drawProgress.snapTo(0f)
            drawProgress.animateTo(
                1f,
                tween(HorizonMotion.CHART_MS, easing = HorizonMotion.EmphasizedDecelerate)
            )
        }
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            if (values.size < 2) return@Canvas
            val p = drawProgress.value
            val stepX = size.width / (values.size - 1)
            val path = Path()
            values.forEachIndexed { i, v ->
                val x = i * stepX
                val y = size.height - (v.toFloat() / maxVal.toFloat()) * (size.height - 6.dp.toPx())
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            clipRect(right = size.width * p) {
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            values.forEachIndexed { i, v ->
                val x = i * stepX
                if (x <= size.width * p + 2f) {
                    val y = size.height - (v.toFloat() / maxVal.toFloat()) * (size.height - 6.dp.toPx())
                    drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = Offset(x, y))
                    drawCircle(color = c.card, radius = 2.dp.toPx(), center = Offset(x, y))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { idx, lbl ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = values.getOrElse(idx) { 0 }.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = lineColor
                    )
                    Text(
                        text = lbl,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun DonutBreakdownChart(
    slices: List<Triple<String, Int, Color>>,
    centerLabel: String,
    centerValue: String,
    modifier: Modifier = Modifier
) {
    val c = LocalAbsColors.current
    val total = slices.sumOf { it.second }.coerceAtLeast(1)
    val trackColor = if (c.isDark) Color(0xFF2D294A) else Color(0xFFEAE6F7)
    val reduced = LocalReducedMotion.current
    val sweepProgress = remember(slices) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(slices, reduced) {
        if (reduced) {
            sweepProgress.snapTo(1f)
        } else {
            sweepProgress.snapTo(0f)
            sweepProgress.animateTo(
                1f,
                tween(HorizonMotion.CHART_MS, easing = HorizonMotion.EmphasizedDecelerate)
            )
        }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left: Crisp thick donut ring chart matching mockup
        Box(
            modifier = Modifier.size(118.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(118.dp)) {
                val strokeWidth = 15.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(strokeWidth)
                )
                val p = sweepProgress.value
                if (!slices.all { it.second == 0 } && p > 0.01f) {
                    var start = -90f
                    slices.forEach { (_, value, color) ->
                        if (value > 0) {
                            val sweep = (value.toFloat() / total.toFloat()) * 360f * p
                            drawArc(
                                color = color,
                                startAngle = start,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(strokeWidth, cap = StrokeCap.Round)
                            )
                            start += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerValue,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 23.sp,
                    color = c.textPrimary
                )
                Text(
                    text = centerLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Right: Soft bordered legend card
        val isCompactLegend = slices.size > 3
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = c.cardElevated,
            border = BorderStroke(1.dp, c.border),
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = if (isCompactLegend) 11.dp else 14.dp
                ),
                verticalArrangement = Arrangement.spacedBy(if (isCompactLegend) 8.dp else 12.dp)
            ) {
                slices.forEach { (label, value, color) ->
                    val animVal = value
                    val valueTextColor = when {
                        value <= 0 -> c.textPrimary
                        color == Color(0xFFCBD5E1) || color == Color(0xFF475569) -> c.textSecondary
                        else -> color
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Text(
                                text = label,
                                fontSize = if (isCompactLegend) 12.5.sp else 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = c.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "$animVal",
                            fontSize = if (isCompactLegend) 15.sp else 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = valueTextColor
                        )
                    }
                }
            }
        }
    }
}
