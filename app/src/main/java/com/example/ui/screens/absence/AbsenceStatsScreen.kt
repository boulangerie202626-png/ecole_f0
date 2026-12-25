package com.example.ui.screens.absence

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.absence.AbsenceAnalytics
import com.example.absence.AtRiskStudentItem
import com.example.absence.ClassCallCardUi
import com.example.absence.LevelSummaryStats
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.StudentEntity
import com.example.data.local.entity.absence.AbsenceRecordEntity
import com.example.data.local.entity.absence.AbsenceStatus
import com.example.data.local.entity.absence.AppUserEntity
import com.example.data.local.entity.absence.AttendanceCallEntity
import com.example.data.local.entity.absence.LateRecordEntity

private data class ClassRankingRow(
    val className: String,
    val hasValidatedCall: Boolean,
    val ratePercent: Int,
    val absentCount: Int,
    val justifiedCount: Int,
    val lateCount: Int
)

@Composable
fun AbsenceStatsScreen(
    currentUser: AppUserEntity,
    classes: List<SchoolClassEntity>,
    students: List<StudentEntity>,
    allRecords: List<AbsenceRecordEntity>,
    allLateRecords: List<LateRecordEntity>,
    allCalls: List<AttendanceCallEntity> = emptyList(),
    levelSummaries: List<LevelSummaryStats>,
    classCards: List<ClassCallCardUi>,
    atRiskStudents: List<AtRiskStudentItem>,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenStudent: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAbsenceStrings.current
    val x = LocalAbsenceExtraStrings.current
    val c = LocalAbsColors.current
    if (!currentUser.canViewDirectorStats) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(c.bg)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = c.card,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = c.purpleText,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = x.statsAccessDeniedTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = c.textPrimary
                    )
                    Text(
                        text = String.format(s.locale, x.statsAccessDeniedBodyFmt, currentUser.displayName),
                        fontSize = 12.sp,
                        color = c.textSecondary
                    )
                }
            }
        }
        return
    }

    val validatedRecords = remember(allRecords, allCalls) {
        AbsenceAnalytics.filterRecordsToCompletedCalls(allRecords, allCalls)
    }

    val classRankings = remember(classes, validatedRecords) {
        classes.map { cls ->
            val recs = validatedRecords.filter { it.className == cls.name }
            val present = recs.count { it.status == AbsenceStatus.PRESENT }
            val absent = recs.count { it.status == AbsenceStatus.ABSENT }
            val late = recs.count { it.status == AbsenceStatus.LATE }
            val justified = recs.count { it.status == AbsenceStatus.JUSTIFIED }
            val recorded = present + absent + late + justified
            val rate = if (recorded > 0) (((present + late) * 100f) / recorded).toInt() else 0
            ClassRankingRow(
                className = cls.name,
                hasValidatedCall = recorded > 0,
                ratePercent = rate,
                absentCount = absent,
                justifiedCount = justified,
                lateCount = late
            )
        }.sortedWith(
            compareByDescending<ClassRankingRow> { it.hasValidatedCall }
                .thenByDescending { it.ratePercent }
                .thenBy { it.className }
        )
    }

    val last7Keys = remember { AbsenceAnalytics.computeLastNDaysKeys(AbsenceAnalytics.currentDateKey(), 7) }
    val trend7 = remember(last7Keys, validatedRecords, allLateRecords, s.locale) {
        AbsenceAnalytics.computeTrend(last7Keys, validatedRecords, allLateRecords, s.locale)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(c.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Export actions
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = c.card,
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = x.statsExportsTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = c.textPrimary
                    )
                    Text(
                        text = x.statsExportsSubtitle,
                        fontSize = 12.sp,
                        color = c.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onExportPdf,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AbsColors.PurplePrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_pdf_button")
                        ) {
                            Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(x.statsExportPdfBtn, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onExportCsv,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, c.purpleText.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.purpleText),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_csv_button")
                        ) {
                            Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(x.statsExportCsvBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 7-day trend
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = c.card,
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = c.purpleText)
                        Text(
                            x.statsTrendTitle,
                            fontWeight = FontWeight.ExtraBold,
                            color = c.textPrimary,
                            fontSize = 14.sp
                        )
                    }
                    SimpleBarTrendChart(
                        labels = trend7.map { it.shortLabel },
                        values = trend7.map { it.absentCount },
                        barColor = if (c.isDark) Color(0xFF9E84FF) else AbsColors.PurplePrimary
                    )
                }
            }
        }

        // Level comparison
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = c.card,
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        x.statsLevelCompareTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = c.textPrimary
                    )
                    levelSummaries.forEach { lvl ->
                        val hasCalls = lvl.completedClasses > 0
                        val barColor = when {
                            !hasCalls -> AbsColors.GraySolid
                            lvl.attendanceRatePercent >= 85 -> AbsColors.GreenSolid
                            lvl.attendanceRatePercent >= 70 -> if (c.isDark) Color(0xFF9E84FF) else AbsColors.PurplePrimary
                            else -> AbsColors.RedSolid
                        }
                        val pendingCallLabel = when (s.languageCode.uppercase()) {
                            "AR" -> "لم يتم تسجيل المناداة بعد"
                            "EN" -> "Roll call not completed yet"
                            else -> "Appel non effectué"
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${lvl.levelCode} — ${lvl.levelLabel}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = c.textPrimary
                                )
                                Text(
                                    if (hasCalls) "${lvl.attendanceRatePercent}%" else "—",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (hasCalls) barColor else c.grayText
                                )
                            }
                            LinearProgressIndicator(
                                progress = { if (hasCalls) lvl.attendanceRatePercent / 100f else 0f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = barColor,
                                trackColor = c.purpleSoft
                            )
                            val levelMeta = if (!hasCalls) {
                                "${lvl.totalClasses} • $pendingCallLabel"
                            } else {
                                val base = String.format(s.locale, x.statsLevelMetaFmt, lvl.totalClasses, lvl.absentCount, lvl.lateCount)
                                if (lvl.completedClasses < lvl.totalClasses) "$base (${lvl.completedClasses}/${lvl.totalClasses})" else base
                            }
                            Text(
                                text = levelMeta,
                                fontSize = 11.sp,
                                color = c.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Class ranking
        item {
            Text(
                text = x.statsClassRankingTitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = c.textPrimary
            )
        }
        items(classRankings, key = { it.className }) { row ->
            val (badgeBg, badgeFg) = when {
                !row.hasValidatedCall -> c.graySoft to c.grayText
                row.ratePercent >= 85 -> c.greenSoft to c.greenText
                row.ratePercent >= 70 -> c.purpleSoft to c.purpleText
                else -> c.redSoft to c.redText
            }
            val metaText = if (!row.hasValidatedCall) {
                when (s.languageCode.uppercase()) {
                    "AR" -> "لم يتم تسجيل المناداة بعد"
                    "EN" -> "Roll call pending"
                    else -> "Appel non effectué"
                }
            } else {
                String.format(s.locale, x.statsClassMetaFmt, row.absentCount, row.justifiedCount, row.lateCount)
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = c.card,
                border = BorderStroke(1.dp, c.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(row.className, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.textPrimary)
                        Text(
                            text = metaText,
                            fontSize = 12.sp,
                            color = c.textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (row.hasValidatedCall) "${row.ratePercent}%" else "—",
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeFg
                        )
                    }
                }
            }
        }

        // At-risk students
        item {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = c.redText)
                Text(
                    text = String.format(s.locale, x.statsAtRiskTitleFmt, atRiskStudents.size),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = c.textPrimary
                )
            }
        }
        if (atRiskStudents.isEmpty()) {
            item {
                Text(
                    text = x.statsAtRiskEmpty,
                    fontSize = 12.sp,
                    color = c.textSecondary
                )
            }
        } else {
            items(atRiskStudents, key = { it.student.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = c.redSoft.copy(alpha = if (c.isDark) 0.78f else 0.6f),
                    border = BorderStroke(1.dp, AbsColors.RedSolid.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenStudent(item.student.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.student.displayFullName,
                                fontWeight = FontWeight.Bold,
                                color = c.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.student.className} • ${item.reason}",
                                fontSize = 12.sp,
                                color = c.redText
                            )
                        }
                        Text(
                            text = "${item.attendanceRatePercent}%",
                            fontWeight = FontWeight.ExtraBold,
                            color = c.redText
                        )
                    }
                }
            }
        }
    }
}
