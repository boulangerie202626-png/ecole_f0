package com.example.ui.screens.absence

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.ui.components.bidiInputTextStyle
import com.example.ui.components.ltrInputTextStyle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.absence.SchoolCycle
import com.example.absence.SchoolCycleConfig
import com.example.data.local.AppSettings
import com.example.data.local.entity.SchoolClassEntity
import com.example.data.local.entity.absence.AppUserEntity
import com.example.data.local.entity.absence.AuditLogEntity
import com.example.data.local.entity.absence.LevelEntity
import com.example.data.local.entity.absence.SchoolYearEntity
import com.example.data.local.entity.absence.SessionEntity
import com.example.data.local.entity.absence.UserRole
import com.example.ui.components.DirectorAvatar
import com.example.ui.components.NewSchoolYearAuthDialog
import com.example.ui.components.directorPhotoCopyForLanguage

@Composable
fun AbsenceSettingsScreen(
    settings: AppSettings,
    schoolYears: List<SchoolYearEntity>,
    levels: List<LevelEntity>,
    classes: List<SchoolClassEntity>,
    sessions: List<SessionEntity>,
    users: List<AppUserEntity>,
    currentUser: AppUserEntity,
    auditLogs: List<AuditLogEntity>,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onSaveSchoolYear: (SchoolYearEntity) -> Unit,
    onSaveLevel: (LevelEntity) -> Unit,
    onDeleteLevel: (LevelEntity) -> Unit,
    onSaveSession: (SessionEntity) -> Unit,
    onDeleteSession: (SessionEntity) -> Unit,
    onSaveUser: (AppUserEntity) -> Unit,
    onDeleteUser: (AppUserEntity) -> Unit,
    onSwitchUser: (AppUserEntity) -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onEditDirectorPhoto: (() -> Unit)? = null,
    onCreateNewSchoolYear: ((String) -> Unit)? = null,
    onApplySchoolCycle: ((SchoolCycle, Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalAbsenceStrings.current
    val x = LocalAbsenceExtraStrings.current
    val c = LocalAbsColors.current
    val isAr = s.isArabic
    var expandedKey by remember { mutableStateOf<String?>(null) }
    var showAddLevel by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<SessionEntity?>(null) }
    var showAddUser by remember { mutableStateOf(false) }
    var showNewSchoolYearDialog by remember { mutableStateOf(false) }
    val activeSchoolYear = remember(schoolYears, settings.schoolYearLabel) {
        schoolYears.firstOrNull { it.isActive }?.label
            ?: settings.schoolYearLabel.ifBlank { "2026-2027" }
    }

    Column(modifier = modifier.fillMaxSize().background(c.bg)) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 0. Langue / اللغة (FR LTR / AR RTL)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = c.card,
                    border = BorderStroke(1.dp, c.border),
                    shadowElevation = if (c.isDark) 0.dp else 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(c.purpleTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = x.settingsLangTitle,
                                tint = c.purpleText,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = x.settingsLangTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = c.textPrimary
                            )
                            Text(
                                text = x.settingsLangSubtitle,
                                fontSize = 11.sp,
                                color = c.textSecondary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("FR" to "FR", "EN" to "EN", "AR" to "عربي").forEach { (code, label) ->
                                val selected = settings.language.equals(code, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) AbsColors.PurplePrimary else c.purpleTint,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .testTag("settings_lang_toggle_$code")
                                        .clickable { onUpdateSettings { it.copy(language = code) } }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) Color.White else c.purpleText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 0a. Thème / المظهر / Theme (Clair / Sombre)
            item {
                val isEn = settings.language.equals("EN", ignoreCase = true)
                val themeTitle = when {
                    isAr -> "المظهر"
                    isEn -> "Appearance"
                    else -> "Thème"
                }
                val themeSubtitle = when {
                    isAr -> if (c.isDark) "الوضع الداكن مفعّل" else "الوضع الفاتح مفعّل"
                    isEn -> if (c.isDark) "Dark mode active" else "Light mode active"
                    else -> if (c.isDark) "Mode sombre activé" else "Mode clair activé"
                }
                val lightLabel = when {
                    isAr -> "فاتح"
                    isEn -> "Light"
                    else -> "Clair"
                }
                val darkLabel = when {
                    isAr -> "داكن"
                    isEn -> "Dark"
                    else -> "Sombre"
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = c.card,
                    border = BorderStroke(1.dp, c.border),
                    shadowElevation = if (c.isDark) 0.dp else 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(c.purpleTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (c.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = themeTitle,
                                tint = c.purpleText,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = themeTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = c.textPrimary
                            )
                            Text(
                                text = themeSubtitle,
                                fontSize = 11.sp,
                                color = c.textSecondary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                false to (Icons.Rounded.LightMode to lightLabel),
                                true to (Icons.Rounded.DarkMode to darkLabel)
                            ).forEach { (optionDark, iconAndLabel) ->
                                val selected = c.isDark == optionDark
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) AbsColors.PurplePrimary else c.purpleTint,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .testTag(if (optionDark) "abs_settings_theme_dark" else "abs_settings_theme_light")
                                        .clickable {
                                            onUpdateSettings {
                                                it.copy(themeMode = if (optionDark) "SOMBRE" else "CLAIR")
                                            }
                                        }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = iconAndLabel.first,
                                            contentDescription = null,
                                            tint = if (selected) Color.White else c.purpleText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = iconAndLabel.second,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) Color.White else c.purpleText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 0b. Année scolaire & Historique (création protégée par code développeur)
            item {
                val isEn = settings.language.equals("EN", ignoreCase = true)
                SettingsRowCard(
                    title = when {
                        isAr -> "السنة الدراسية"
                        isEn -> "School year"
                        else -> "Année scolaire"
                    },
                    subtitle = when {
                        isAr -> "النشطة: $activeSchoolYear • ${schoolYears.size} مسجّلة"
                        isEn -> "Active: $activeSchoolYear • ${schoolYears.size} recorded"
                        else -> "Active : $activeSchoolYear • ${schoolYears.size} enregistrée(s)"
                    },
                    icon = Icons.Rounded.CalendarMonth,
                    circleBg = c.purpleTint,
                    iconTint = c.purpleText,
                    expanded = expandedKey == "school_year",
                    onToggle = { expandedKey = if (expandedKey == "school_year") null else "school_year" }
                ) {
                    schoolYears.forEach { yr ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (yr.isActive) c.greenSoft else c.graySoft,
                            border = BorderStroke(
                                1.dp,
                                if (yr.isActive) AbsColors.GreenSolid.copy(alpha = 0.4f) else c.border
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = yr.label,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        color = c.textPrimary
                                    )
                                    Text(
                                        text = "${yr.startDateKey} → ${yr.endDateKey}",
                                        fontSize = 11.sp,
                                        color = c.textSecondary
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (yr.isActive) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = c.greenText,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = if (yr.isActive) {
                                            when {
                                                isAr -> "نشطة"
                                                isEn -> "Active"
                                                else -> "Active"
                                            }
                                        } else {
                                            when {
                                                isAr -> "مؤرشفة"
                                                isEn -> "Archived"
                                                else -> "Archivée"
                                            }
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (yr.isActive) c.greenText else c.grayText
                                    )
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { showNewSchoolYearDialog = true },
                        border = BorderStroke(1.dp, c.purpleText),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("abs_settings_new_school_year_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = c.purpleText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                isAr -> "إنشاء سنة دراسية جديدة"
                                isEn -> "New school year"
                                else -> "Nouvelle année scolaire"
                            },
                            color = c.purpleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 1. Séances & Horaires
            item {
                SettingsRowCard(
                    title = x.settingsSessionsTitle,
                    subtitle = String.format(s.locale, x.settingsSessionsSubtitleFmt, sessions.count { it.isEnabled }),
                    icon = Icons.Outlined.Schedule,
                    circleBg = c.blueSoft,
                    iconTint = c.blueText,
                    expanded = expandedKey == "sessions",
                    onToggle = { expandedKey = if (expandedKey == "sessions") null else "sessions" }
                ) {
                    sessions.sortedBy { it.displayOrder }.forEach { ses ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { editingSession = ses }.padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ses.code} — ${ses.label}", fontWeight = FontWeight.Bold, color = c.textPrimary, fontSize = 13.sp)
                                Text(ses.timeRangeFormatted, fontSize = 11.sp, color = c.textSecondary)
                            }
                            Switch(
                                checked = ses.isEnabled,
                                onCheckedChange = { onSaveSession(ses.copy(isEnabled = it)) },
                                colors = SwitchDefaults.colors(checkedTrackColor = AbsColors.PurplePrimary)
                            )
                        }
                    }
                    OutlinedButton(onClick = {
                        editingSession = SessionEntity(code = "S${sessions.size + 1}", label = x.settingsNewSessionLabel, period = "MATIN", startMinutes = 11 * 60, endMinutes = 12 * 60, displayOrder = sessions.size + 1)
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(x.settingsAddSessionBtn)
                    }
                }
            }

            // 2. Notifications SMS
            item {
                SettingsRowCard(
                    title = x.settingsSmsTitle,
                    subtitle = x.settingsSmsSubtitle,
                    icon = Icons.Rounded.NotificationsActive,
                    circleBg = c.purpleTint,
                    iconTint = c.purpleText,
                    expanded = expandedKey == "sms",
                    onToggle = { expandedKey = if (expandedKey == "sms") null else "sms" }
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(x.settingsSmsDelayLabel, fontSize = 13.sp, color = c.textPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { onUpdateSettings { it.copy(smsAutoDelayMinutes = (it.smsAutoDelayMinutes - 5).coerceAtLeast(5)) } }) { Text("−", color = c.purpleText) }
                            Text(String.format(s.locale, x.settingsMinutesFmt, settings.smsAutoDelayMinutes), fontWeight = FontWeight.Bold, color = c.purpleText)
                            TextButton(onClick = { onUpdateSettings { it.copy(smsAutoDelayMinutes = (it.smsAutoDelayMinutes + 5).coerceAtMost(120)) } }) { Text("+", color = c.purpleText) }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(x.settingsSmsIncludeLate, fontSize = 13.sp, color = c.textPrimary)
                        Switch(checked = settings.smsIncludeLateNotifications, onCheckedChange = { v -> onUpdateSettings { it.copy(smsIncludeLateNotifications = v) } })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(x.settingsSmsConfirmBefore, fontSize = 13.sp, color = c.textPrimary)
                        Switch(checked = settings.smsConfirmBeforeSend, onCheckedChange = { v -> onUpdateSettings { it.copy(smsConfirmBeforeSend = v) } })
                    }
                }
            }

            // 3. Gestion des Classes
            item {
                SettingsRowCard(
                    title = x.settingsClassesTitle,
                    subtitle = String.format(s.locale, x.settingsClassesSubtitleFmt, classes.size),
                    icon = Icons.Rounded.School,
                    circleBg = c.purpleTint,
                    iconTint = c.purpleText,
                    expanded = expandedKey == "classes",
                    onToggle = { expandedKey = if (expandedKey == "classes") null else "classes" }
                ) {
                    val activeCycle = remember(settings.schoolCycle) { SchoolCycle.fromCode(settings.schoolCycle) }
                    val isEn = settings.language.equals("EN", ignoreCase = true)
                    if (onApplySchoolCycle != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.surfaceSubtle)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when {
                                    isAr -> "الطور التعليمي (مستويات ثابتة)"
                                    isEn -> "School cycle (fixed levels)"
                                    else -> "Cycle scolaire (niveaux fixes)"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.textPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SchoolCycle.entries.forEach { cycle ->
                                    val isSelected = activeCycle == cycle
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) AbsColors.PurplePrimary else c.card,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) AbsColors.PurplePrimary else c.border
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .testTag("abs_settings_cycle_${cycle.code.lowercase()}")
                                            .clickable {
                                                onApplySchoolCycle(
                                                    cycle,
                                                    cycle == SchoolCycle.PRIMAIRE && settings.includePreschool
                                                )
                                            }
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                            Text(
                                                text = cycle.shortLabel(settings.language),
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else c.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                            if (activeCycle == SchoolCycle.PRIMAIRE) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when {
                                            isAr -> "إدراج التحضيري (6 مستويات)"
                                            isEn -> "Include preschool (6 levels)"
                                            else -> "Inclure le préscolaire (6 niv.)"
                                        },
                                        fontSize = 12.sp,
                                        color = c.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = settings.includePreschool,
                                        onCheckedChange = { onApplySchoolCycle(SchoolCycle.PRIMAIRE, it) },
                                        colors = SwitchDefaults.colors(checkedTrackColor = AbsColors.PurplePrimary),
                                        modifier = Modifier.testTag("abs_settings_preschool_switch")
                                    )
                                }
                            }
                        }
                    }

                    val classCountsByLevel = remember(classes, activeCycle) {
                        classes.groupingBy {
                            SchoolCycleConfig.resolveLevelCode(it.level, it.name, activeCycle)
                        }.eachCount()
                    }
                    levels.sortedWith(
                        compareBy({ it.displayOrder }, { SchoolCycleConfig.levelSortOrder(it.code) }, { it.code })
                    ).forEach { lvl ->
                        val clsCount = classCountsByLevel[lvl.code] ?: 0
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lvl.code, fontWeight = FontWeight.Bold, color = c.textPrimary)
                                Text(
                                    text = "${lvl.label} • $clsCount ${if (isAr) "قسم" else if (isEn) "class(es)" else "classe(s)"}",
                                    fontSize = 11.sp,
                                    color = c.textSecondary
                                )
                            }
                            IconButton(onClick = { onDeleteLevel(lvl) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = x.deleteDesc, tint = c.redText)
                            }
                        }
                    }
                    OutlinedButton(onClick = { showAddLevel = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(x.settingsAddLevelBtn)
                    }
                }
            }

            // 4. Règles de Retard
            item {
                SettingsRowCard(
                    title = x.settingsLateTitle,
                    subtitle = String.format(s.locale, x.settingsLateSubtitleFmt, settings.lateToleranceMinutes),
                    icon = Icons.Rounded.Star,
                    circleBg = c.tealSoft,
                    iconTint = c.tealText,
                    expanded = expandedKey == "late",
                    onToggle = { expandedKey = if (expandedKey == "late") null else "late" }
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(x.settingsLateToleranceLabel, fontSize = 13.sp, color = c.textPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { onUpdateSettings { it.copy(lateToleranceMinutes = (it.lateToleranceMinutes - 1).coerceAtLeast(0)) } }) { Text("−", color = c.tealText) }
                            Text(String.format(s.locale, x.settingsMinutesFmt, settings.lateToleranceMinutes), fontWeight = FontWeight.Bold, color = c.tealText)
                            TextButton(onClick = { onUpdateSettings { it.copy(lateToleranceMinutes = (it.lateToleranceMinutes + 1).coerceAtMost(30)) } }) { Text("+", color = c.tealText) }
                        }
                    }
                }
            }

            // 5. Utilisateurs
            item {
                SettingsRowCard(
                    title = x.settingsUsersTitle,
                    subtitle = String.format(s.locale, x.settingsUsersSubtitleFmt, currentUser.displayName),
                    icon = Icons.Rounded.Groups,
                    circleBg = c.purpleTint,
                    iconTint = c.purpleText,
                    expanded = expandedKey == "users",
                    onToggle = { expandedKey = if (expandedKey == "users") null else "users" }
                ) {
                    users.forEach { user ->
                        val active = user.id == currentUser.id
                        val isDirector = user.role == UserRole.DIRECTEUR || user.id == 1
                        val photoCopy = directorPhotoCopyForLanguage(settings.language)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isDirector) {
                                DirectorAvatar(
                                    photoUri = settings.directorPhotoUri,
                                    contentDescription = user.displayName,
                                    size = 38.dp,
                                    borderColor = AbsColors.PurplePrimary,
                                    borderWidth = 1.5.dp,
                                    modifier = Modifier.then(
                                        if (onEditDirectorPhoto != null) {
                                            Modifier.clickable { onEditDirectorPhoto() }
                                        } else Modifier
                                    )
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(user.displayName, fontWeight = FontWeight.Bold, color = c.textPrimary, fontSize = 13.sp)
                                Text(
                                    text = String.format(s.locale, x.settingsUserMetaFmt, x.localizedRole(user.role), if (user.canViewDirectorStats) x.yesLabel else x.noLabel),
                                    fontSize = 11.sp,
                                    color = c.textSecondary
                                )
                            }
                            if (isDirector && onEditDirectorPhoto != null) {
                                IconButton(
                                    onClick = onEditDirectorPhoto,
                                    modifier = Modifier.testTag("abs_settings_edit_director_photo_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = photoCopy.editContentDescription,
                                        tint = c.purpleText
                                    )
                                }
                            }
                            if (!active) TextButton(onClick = { onSwitchUser(user) }) { Text(x.settingsActivateBtn, color = c.purpleText) }
                            if (user.id != 1) {
                                IconButton(onClick = { onDeleteUser(user) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = x.deleteDesc, tint = c.redText)
                                }
                            }
                        }
                    }
                    OutlinedButton(onClick = { showAddUser = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(x.settingsAddUserBtn)
                    }
                }
            }

            // 6. Sauvegarde & Export
            item {
                SettingsRowCard(
                    title = x.settingsExportTitle,
                    subtitle = x.settingsExportSubtitle,
                    icon = Icons.Outlined.FileDownload,
                    circleBg = c.blueSoft,
                    iconTint = c.purpleText,
                    expanded = expandedKey == "export",
                    onToggle = { expandedKey = if (expandedKey == "export") null else "export" }
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onExportPdf,
                            colors = ButtonDefaults.buttonColors(containerColor = AbsColors.PurplePrimary),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(x.statsExportPdfBtn) }
                        OutlinedButton(onClick = onExportCsv, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text(x.statsExportCsvBtn)
                        }
                    }
                }
            }
        }

        // Signature Royal Purple Curved Wave Footer matching screenshot #8
        AbsBottomWaveFooter(schoolName = settings.schoolName)
    }

    val dialogFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AbsColors.PurplePrimary,
        unfocusedBorderColor = c.border,
        focusedTextColor = c.textPrimary,
        unfocusedTextColor = c.textPrimary,
        focusedLabelColor = c.purpleText,
        unfocusedLabelColor = c.textSecondary,
        focusedContainerColor = c.cardElevated,
        unfocusedContainerColor = c.cardElevated,
        cursorColor = AbsColors.PurplePrimary
    )

    if (showAddLevel) {
        var code by remember { mutableStateOf("") }
        var label by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddLevel = false },
            containerColor = c.card,
            title = { Text(x.settingsAddLevelTitle, color = c.textPrimary, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text(x.settingsCodeHint) }, textStyle = ltrInputTextStyle(), colors = dialogFieldColors)
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text(x.settingsLabelField) }, textStyle = bidiInputTextStyle(label), colors = dialogFieldColors)
                }
            },
            confirmButton = {
                Button(onClick = { onSaveLevel(LevelEntity(code = code.trim().uppercase(), label = label.trim().ifBlank { code.trim() }, displayOrder = levels.size + 1)); showAddLevel = false }, enabled = code.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = AbsColors.PurplePrimary)) { Text(x.settingsAddBtn) }
            },
            dismissButton = { TextButton(onClick = { showAddLevel = false }) { Text(s.cancel, color = c.textSecondary) } }
        )
    }

    editingSession?.let { ses ->
        SessionEditorDialog(
            session = ses,
            onDismiss = { editingSession = null },
            onSave = { updated ->
                onSaveSession(updated)
                editingSession = null
            },
            onDelete = if (ses.id != 0) {
                {
                    onDeleteSession(ses)
                    editingSession = null
                }
            } else null
        )
    }

    if (showAddUser) {
        var displayName by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(UserRole.SURVEILLANT) }
        var canStats by remember { mutableStateOf(false) }
        val chipColors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AbsColors.PurplePrimary,
            selectedLabelColor = Color.White,
            containerColor = c.surfaceSubtle,
            labelColor = c.textPrimary
        )
        AlertDialog(
            onDismissRequest = { showAddUser = false },
            containerColor = c.card,
            title = { Text(x.settingsNewUserTitle, color = c.textPrimary, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = displayName, onValueChange = { displayName = it }, label = { Text(x.settingsDisplayNameField) }, textStyle = bidiInputTextStyle(displayName), singleLine = true, colors = dialogFieldColors)
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text(x.settingsUsernameField) }, textStyle = ltrInputTextStyle(), singleLine = true, colors = dialogFieldColors)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = role == UserRole.SURVEILLANT, onClick = { role = UserRole.SURVEILLANT }, label = { Text(x.roleSupervisor) }, colors = chipColors)
                        FilterChip(selected = role == UserRole.DIRECTEUR, onClick = { role = UserRole.DIRECTEUR; canStats = true }, label = { Text(x.roleDirector) }, colors = chipColors)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveUser(AppUserEntity(displayName = displayName.trim(), username = username.trim().lowercase().ifBlank { displayName.trim().lowercase().replace(" ", "_") }, role = role, canViewDirectorStats = canStats || role == UserRole.DIRECTEUR, canSendSms = true))
                        showAddUser = false
                    },
                    enabled = displayName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AbsColors.PurplePrimary)
                ) { Text(x.settingsCreateBtn) }
            },
            dismissButton = { TextButton(onClick = { showAddUser = false }) { Text(s.cancel, color = c.textSecondary) } }
        )
    }

    if (showNewSchoolYearDialog) {
        NewSchoolYearAuthDialog(
            currentActiveYear = activeSchoolYear,
            existingYears = schoolYears,
            languageCode = settings.language,
            accentColor = AbsColors.PurplePrimary,
            onAuthorizedCreate = { newLabel ->
                showNewSchoolYearDialog = false
                if (onCreateNewSchoolYear != null) {
                    onCreateNewSchoolYear(newLabel)
                } else {
                    onSaveSchoolYear(
                        SchoolYearEntity(
                            label = newLabel,
                            startDateKey = com.example.absence.SchoolYearManager.computeStartDateKey(newLabel),
                            endDateKey = com.example.absence.SchoolYearManager.computeEndDateKey(newLabel),
                            isActive = true
                        )
                    )
                }
            },
            onDismiss = { showNewSchoolYearDialog = false }
        )
    }
}

@Composable
private fun SettingsRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    circleBg: Color,
    iconTint: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val c = LocalAbsColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = c.card,
        border = BorderStroke(1.dp, c.border),
        shadowElevation = if (c.isDark) 0.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(circleBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = c.textPrimary)
                    Text(subtitle, fontSize = 12.sp, color = c.textSecondary)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = c.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    content()
                }
            }
        }
    }
}
