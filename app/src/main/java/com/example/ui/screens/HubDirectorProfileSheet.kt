package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.example.ui.components.bidiInputTextStyle
import com.example.ui.components.ltrInputTextStyle
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.absence.SchoolYearEntity
import com.example.licensing.LicenseTier
import com.example.ui.components.DirectorAvatar
import com.example.ui.components.HorizonBluePalette
import com.example.ui.components.NewSchoolYearAuthDialog
import com.example.ui.components.SchoolBannerImage
import com.example.ui.components.schoolPhotoCopyForLanguage
import com.example.ui.theme.LocalIsAppDarkTheme

private data class HubProfileSheetCopy(
    val title: String,
    val subtitle: String,
    val defaultDirectorRole: String,
    val editPhotoDesc: String,
    val infoSectionTitle: String,
    val schoolNameLabel: String,
    val directorNameLabel: String,
    val schoolYearLabel: String,
    val schoolYearHistoryTitle: String,
    val activeBadge: String,
    val archivedBadge: String,
    val newSchoolYearBtn: String,
    val statsSummary: String,
    val saveBtn: String,
    val savedBadge: String,
    val closeDesc: String,
    val importDbCardTitle: String,
    val importDbCardEmptySubtitle: String,
    val importDbLoadBtn: String,
    val importDbUpdateBtn: String,
    val themeTitle: String,
    val themeLight: String,
    val themeDark: String,
    val languageTitle: String,
    val activePlanBadge: String,
    val planFullTitle: String,
    val planFullSubtitle: String,
    val planAbsencesTitle: String,
    val planAbsencesSubtitle: String,
    val planCanteenTitle: String,
    val planCanteenSubtitle: String
)

private fun hubProfileSheetCopyFor(
    languageCode: String,
    studentCount: Int,
    classCount: Int
): HubProfileSheetCopy = when (languageCode.uppercase()) {
    "AR" -> HubProfileSheetCopy(
        title = "الملف والمؤسسة",
        subtitle = "الصور والمعلومات الأساسية",
        defaultDirectorRole = "المدير",
        editPhotoDesc = "تعديل الصورة",
        infoSectionTitle = "معلومات المؤسسة والمدير",
        schoolNameLabel = "اسم المؤسسة",
        directorNameLabel = "اسم المدير",
        schoolYearLabel = "السنة الدراسية",
        schoolYearHistoryTitle = "سجل السنوات الدراسية المحفوظ",
        activeBadge = "نشطة",
        archivedBadge = "مؤرشفة",
        newSchoolYearBtn = "سنة دراسية جديدة (ترخيص المطور)",
        statsSummary = "$studentCount تلميذ • $classCount قسم",
        saveBtn = "حفظ التغييرات",
        savedBadge = "تم الحفظ",
        closeDesc = "إغلاق",
        importDbCardTitle = "قاعدة بيانات التلاميذ",
        importDbCardEmptySubtitle = "لا توجد بيانات محملة حاليا",
        importDbLoadBtn = "تحميل",
        importDbUpdateBtn = "تحديث",
        themeTitle = "المظهر",
        themeLight = "فاتح",
        themeDark = "داكن",
        languageTitle = "اللغة",
        activePlanBadge = "الباقة النشطة",
        planFullTitle = "النسخة الكاملة",
        planFullSubtitle = "فضاءا الغيابات والمطعم متاحان",
        planAbsencesTitle = "فضاء الغيابات فقط",
        planAbsencesSubtitle = "فضاء المطعم غير متضمن",
        planCanteenTitle = "فضاء المطعم فقط",
        planCanteenSubtitle = "فضاء الغيابات غير متضمن"
    )
    "EN" -> HubProfileSheetCopy(
        title = "Profile & School",
        subtitle = "Photos & school details",
        defaultDirectorRole = "Principal",
        editPhotoDesc = "Edit photo",
        infoSectionTitle = "School & Director Details",
        schoolNameLabel = "School name",
        directorNameLabel = "Director name",
        schoolYearLabel = "School year",
        schoolYearHistoryTitle = "Preserved school year history",
        activeBadge = "Active",
        archivedBadge = "Archived",
        newSchoolYearBtn = "New school year (developer code)",
        statsSummary = "$studentCount students • $classCount classes",
        saveBtn = "Save changes",
        savedBadge = "Saved",
        closeDesc = "Close",
        importDbCardTitle = "Student database",
        importDbCardEmptySubtitle = "No dataset imported yet",
        importDbLoadBtn = "Upload",
        importDbUpdateBtn = "Update",
        themeTitle = "Theme",
        themeLight = "Light",
        themeDark = "Dark",
        languageTitle = "Language",
        activePlanBadge = "Active plan",
        planFullTitle = "Full app",
        planFullSubtitle = "Absences & Canteen spaces unlocked",
        planAbsencesTitle = "Absences space only",
        planAbsencesSubtitle = "Canteen space not included",
        planCanteenTitle = "Canteen space only",
        planCanteenSubtitle = "Absences space not included"
    )
    else -> HubProfileSheetCopy(
        title = "Profil & Établissement",
        subtitle = "Photos et informations",
        defaultDirectorRole = "Directeur",
        editPhotoDesc = "Modifier la photo",
        infoSectionTitle = "Informations établissement & directeur",
        schoolNameLabel = "Nom de l'établissement",
        directorNameLabel = "Nom du directeur",
        schoolYearLabel = "Année scolaire",
        schoolYearHistoryTitle = "Historique des années conservé",
        activeBadge = "Active",
        archivedBadge = "Archivée",
        newSchoolYearBtn = "Nouvelle année scolaire (code dev)",
        statsSummary = "$studentCount élèves • $classCount classes",
        saveBtn = "Enregistrer",
        savedBadge = "Enregistré",
        closeDesc = "Fermer",
        importDbCardTitle = "Base de données élèves",
        importDbCardEmptySubtitle = "Aucune donnée importée",
        importDbLoadBtn = "Charger",
        importDbUpdateBtn = "Mettre à jour",
        themeTitle = "Thème",
        themeLight = "Clair",
        themeDark = "Sombre",
        languageTitle = "Langue",
        activePlanBadge = "Tarif actif",
        planFullTitle = "Application complète",
        planFullSubtitle = "Espaces Absences & Cantine accessibles",
        planAbsencesTitle = "Espace Absences uniquement",
        planAbsencesSubtitle = "Espace Cantine non inclus",
        planCanteenTitle = "Espace Cantine uniquement",
        planCanteenSubtitle = "Espace Absences non inclus"
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HubDirectorProfileSheet(
    schoolName: String,
    directorName: String,
    directorPhotoUri: String,
    schoolYearLabel: String,
    studentCount: Int,
    classCount: Int,
    languageCode: String,
    onEditPhoto: () -> Unit,
    onSaveInfo: (schoolName: String, directorName: String, schoolYear: String) -> Unit,
    onDismiss: () -> Unit,
    onToggleTheme: ((useDark: Boolean) -> Unit)? = null,
    onToggleLanguage: ((String) -> Unit)? = null,
    activeLicenseTier: LicenseTier = LicenseTier.FULL,
    existingSchoolYears: List<SchoolYearEntity> = emptyList(),
    onCreateNewSchoolYear: ((newYearLabel: String) -> Unit)? = null,
    schoolPhotoUri: String = "",
    onEditSchoolPhoto: (() -> Unit)? = null,
    onImportDatabase: (() -> Unit)? = null
) {
    val isDark = LocalIsAppDarkTheme.current
    val copy = hubProfileSheetCopyFor(languageCode, studentCount, classCount)
    val schoolPhotoCopy = remember(languageCode) { schoolPhotoCopyForLanguage(languageCode) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var schoolDraft by remember(schoolName) { mutableStateOf(schoolName) }
    var directorDraft by remember(directorName) { mutableStateOf(directorName) }
    var justSaved by remember { mutableStateOf(false) }
    var showNewYearDialog by remember { mutableStateOf(false) }

    val hasChanges = schoolDraft.trim() != schoolName.trim() ||
        directorDraft.trim() != directorName.trim()

    val sheetBg = if (isDark) Color(0xFF111827) else Color(0xFFF6F8FD)
    val cardBg = if (isDark) Color(0xFF1B2436) else Color.White
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.09f) else Color(0xFFE3ECFA)
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFEEF3FB)
    val textPrimary = if (isDark) Color(0xFFF1F5F9) else HorizonBluePalette.DeepNavy
    val textSecondary = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.SlateSubtitle
    val accentBlue = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueDeep
    val accentBtn = if (isDark) Color(0xFF2563EB) else HorizonBluePalette.RoyalBlueMid
    val iconBadgeBg = if (isDark) Color(0xFF1E3A5F) else HorizonBluePalette.SkyMist
    val pillBg = if (isDark) Color(0xFF243044) else Color(0xFFF1F5FB)
    val fieldBg = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FBFF)
    val fieldBorder = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFD6E2F5)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accentBlue,
        unfocusedBorderColor = fieldBorder,
        focusedLabelColor = accentBlue,
        unfocusedLabelColor = textSecondary,
        focusedTextColor = textPrimary,
        unfocusedTextColor = textPrimary,
        cursorColor = accentBlue,
        focusedContainerColor = fieldBg,
        unfocusedContainerColor = fieldBg
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 4.dp)
                .verticalScroll(rememberScrollState())
                .testTag("hub_director_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact Sheet Header with Settings icon button on top right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(iconBadgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = accentBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = copy.title,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = copy.subtitle,
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("hub_director_sheet_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = copy.closeDesc,
                        tint = textSecondary
                    )
                }
            }

            // Theme (Light/Dark) & Language controls (replacing Settings button)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                shadowElevation = if (isDark) 0.dp else 2.dp,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hub_sheet_preferences_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Theme row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(iconBadgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = copy.themeTitle,
                                    tint = accentBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = copy.themeTitle,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = pillBg,
                            border = BorderStroke(1.dp, cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                val themeOptions = listOf(
                                    false to (Icons.Rounded.LightMode to copy.themeLight),
                                    true to (Icons.Rounded.DarkMode to copy.themeDark)
                                )
                                themeOptions.forEach { (optionDark, iconAndLabel) ->
                                    val selected = isDark == optionDark
                                    Surface(
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (selected) accentBtn else Color.Transparent,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .clickable { onToggleTheme?.invoke(optionDark) }
                                            .testTag(if (optionDark) "hub_sheet_theme_dark" else "hub_sheet_theme_light")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = iconAndLabel.first,
                                                contentDescription = null,
                                                tint = if (selected) Color.White else textSecondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = iconAndLabel.second,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else textSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = dividerColor, thickness = 1.dp)

                    // Language row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(iconBadgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = copy.languageTitle,
                                    tint = accentBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = copy.languageTitle,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = pillBg,
                            border = BorderStroke(1.dp, cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                listOf("FR" to "FR", "EN" to "EN", "AR" to "عربي").forEach { (code, lbl) ->
                                    val selected = languageCode.equals(code, ignoreCase = true)
                                    Surface(
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (selected) accentBtn else Color.Transparent,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .clickable { onToggleLanguage?.invoke(code) }
                                            .testTag("hub_sheet_lang_${code.lowercase()}")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = lbl,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) Color.White else textSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Always-accessible Database upload / update card
            if (onImportDatabase != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cardBg,
                    shadowElevation = if (isDark) 0.dp else 2.dp,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hub_sheet_db_upload_card")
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(iconBadgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = copy.importDbCardTitle,
                                tint = accentBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = copy.importDbCardTitle,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (studentCount > 0) copy.statsSummary else copy.importDbCardEmptySubtitle,
                                fontSize = 11.5.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = {
                                onDismiss()
                                onImportDatabase()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentBtn,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hub_sheet_import_db_btn")
                        ) {
                            Icon(
                                imageVector = if (studentCount > 0) Icons.Rounded.Refresh else Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (studentCount > 0) copy.importDbUpdateBtn else copy.importDbLoadBtn,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Unified compact Profile & School Photo card (camera badge only, no long edit buttons)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cardBg,
                shadowElevation = if (isDark) 0.dp else 2.dp,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Director Avatar Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onEditPhoto)
                                .testTag("hub_sheet_avatar_tap"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .shadow(
                                        if (isDark) 0.dp else 4.dp,
                                        CircleShape,
                                        ambientColor = HorizonBluePalette.RoyalBlueDeep.copy(alpha = 0.22f)
                                    )
                                    .clip(CircleShape)
                                    .background(if (isDark) Color(0xFF0F172A) else Color.White)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                DirectorAvatar(
                                    photoUri = directorPhotoUri,
                                    contentDescription = directorName.ifBlank { copy.defaultDirectorRole },
                                    size = 66.dp,
                                    borderColor = accentBlue.copy(alpha = 0.45f),
                                    borderWidth = 1.5.dp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = (-1).dp, y = (-1).dp)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(accentBtn)
                                    .border(2.dp, cardBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = copy.editPhotoDesc,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = directorName.ifBlank { copy.defaultDirectorRole },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = schoolName,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accentBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = pillBg
                            ) {
                                Text(
                                    text = copy.statsSummary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    if (onEditSchoolPhoto != null) {
                        HorizontalDivider(color = dividerColor, thickness = 1.dp)

                        // Compact School Photo Row (thumbnail with small camera badge)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onEditSchoolPhoto)
                                .testTag("hub_sheet_school_photo_card"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(116.dp)
                                    .aspectRatio(16f / 9f)
                                    .testTag("hub_sheet_school_photo_tap")
                            ) {
                                SchoolBannerImage(
                                    photoUri = schoolPhotoUri,
                                    contentDescription = schoolName.ifBlank { schoolPhotoCopy.cardTitle },
                                    contentScale = ContentScale.Crop,
                                    maxDimensionPx = 640,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, cardBorder, RoundedCornerShape(12.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(accentBtn)
                                        .border(2.dp, cardBg, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = schoolPhotoCopy.editContentDescription,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = schoolPhotoCopy.cardTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = schoolPhotoCopy.cardSubtitle,
                                    fontSize = 11.5.sp,
                                    color = textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val isCustomSchoolPhoto = schoolPhotoUri.isNotBlank()
                                val badgeBg = when {
                                    isCustomSchoolPhoto && isDark -> Color(0xFF173654)
                                    isCustomSchoolPhoto -> Color(0xFFE0F2FE)
                                    isDark -> Color(0xFF243044)
                                    else -> Color(0xFFF1F5F9)
                                }
                                val badgeFg = when {
                                    isCustomSchoolPhoto && isDark -> Color(0xFF7DD3FC)
                                    isCustomSchoolPhoto -> HorizonBluePalette.RoyalBlueDeep
                                    isDark -> Color(0xFFCBD5E1)
                                    else -> Color(0xFF475569)
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = badgeBg
                                ) {
                                    Text(
                                        text = if (isCustomSchoolPhoto) schoolPhotoCopy.customBadge else schoolPhotoCopy.defaultBadge,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // School & Director Info Card (editable inline)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cardBg,
                shadowElevation = if (isDark) 0.dp else 2.dp,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = accentBlue,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = copy.infoSectionTitle,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (justSaved && !hasChanges) {
                            val savedBg = if (isDark) Color(0xFF103223) else Color(0xFFDCFCE7)
                            val savedFg = if (isDark) Color(0xFF6EE7B7) else HorizonBluePalette.GreenCheck
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = savedBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = savedFg,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = copy.savedBadge,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = savedFg
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = schoolDraft,
                        onValueChange = {
                            schoolDraft = it
                            if (justSaved) justSaved = false
                        },
                        label = { Text(copy.schoolNameLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = accentBlue
                            )
                        },
                        singleLine = true,
                        textStyle = bidiInputTextStyle(schoolDraft),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_sheet_school_name_input")
                    )

                    OutlinedTextField(
                        value = directorDraft,
                        onValueChange = {
                            directorDraft = it
                            if (justSaved) justSaved = false
                        },
                        label = { Text(copy.directorNameLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = accentBlue
                            )
                        },
                        singleLine = true,
                        textStyle = bidiInputTextStyle(directorDraft),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_sheet_director_name_input")
                    )

                    OutlinedTextField(
                        value = schoolYearLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(copy.schoolYearLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = accentBlue
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = copy.newSchoolYearBtn,
                                tint = textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        textStyle = ltrInputTextStyle(),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hub_sheet_school_year_input")
                    )

                    if (existingSchoolYears.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = copy.schoolYearHistoryTitle,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textSecondary
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                existingSchoolYears.forEach { yr ->
                                    val badgeBg = when {
                                        yr.isActive && isDark -> Color(0xFF103223)
                                        yr.isActive -> Color(0xFFDCFCE7)
                                        isDark -> Color(0xFF243044)
                                        else -> Color(0xFFF1F5F9)
                                    }
                                    val badgeFg = when {
                                        yr.isActive && isDark -> Color(0xFF6EE7B7)
                                        yr.isActive -> Color(0xFF15803D)
                                        isDark -> Color(0xFFCBD5E1)
                                        else -> Color(0xFF475569)
                                    }
                                    val badgeBorder = when {
                                        yr.isActive && isDark -> Color(0xFF34D399).copy(alpha = 0.45f)
                                        yr.isActive -> Color(0xFF86EFAC)
                                        isDark -> Color.White.copy(alpha = 0.12f)
                                        else -> Color(0xFFE2E8F0)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = badgeBg,
                                        border = BorderStroke(1.dp, badgeBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (yr.isActive) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = badgeFg,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                            Text(
                                                text = "${yr.label} • ${if (yr.isActive) copy.activeBadge else copy.archivedBadge}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = badgeFg
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (onCreateNewSchoolYear != null) {
                        OutlinedButton(
                            onClick = { showNewYearDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accentBlue.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("hub_sheet_new_school_year_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = accentBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = copy.newSchoolYearBtn,
                                color = accentBlue,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSaveInfo(
                                schoolDraft.trim().ifBlank { schoolName },
                                directorDraft.trim(),
                                schoolYearLabel
                            )
                            justSaved = true
                        },
                        enabled = hasChanges,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentBtn,
                            contentColor = Color.White,
                            disabledContainerColor = if (isDark) Color(0xFF243044) else Color(0xFFE2E8F0),
                            disabledContentColor = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("hub_sheet_save_info_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = copy.saveBtn,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Active tariff / license plan indicator at the very bottom
            val planVisual = when (activeLicenseTier) {
                LicenseTier.FULL -> ActivePlanVisual(
                    title = copy.planFullTitle,
                    subtitle = copy.planFullSubtitle,
                    icon = Icons.Rounded.CheckCircle,
                    accent = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
                    bg = if (isDark) Color(0xFF0D2B22) else Color(0xFFECFDF5)
                )
                LicenseTier.ABSENCES_ONLY -> ActivePlanVisual(
                    title = copy.planAbsencesTitle,
                    subtitle = copy.planAbsencesSubtitle,
                    icon = Icons.Rounded.EventAvailable,
                    accent = if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED),
                    bg = if (isDark) Color(0xFF231A3C) else Color(0xFFF5F3FF)
                )
                LicenseTier.CANTEEN_ONLY -> ActivePlanVisual(
                    title = copy.planCanteenTitle,
                    subtitle = copy.planCanteenSubtitle,
                    icon = Icons.Rounded.Restaurant,
                    accent = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
                    bg = if (isDark) Color(0xFF132642) else Color(0xFFEFF6FF)
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = planVisual.bg,
                border = BorderStroke(1.dp, planVisual.accent.copy(alpha = if (isDark) 0.35f else 0.28f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hub_sheet_active_plan_card")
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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(planVisual.accent.copy(alpha = if (isDark) 0.20f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = planVisual.icon,
                            contentDescription = planVisual.title,
                            tint = planVisual.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = copy.activePlanBadge,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = planVisual.accent
                        )
                        Text(
                            text = planVisual.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = planVisual.subtitle,
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showNewYearDialog && onCreateNewSchoolYear != null) {
        NewSchoolYearAuthDialog(
            currentActiveYear = schoolYearLabel,
            existingYears = existingSchoolYears,
            languageCode = languageCode,
            accentColor = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueMid,
            onAuthorizedCreate = { newLabel ->
                showNewYearDialog = false
                onCreateNewSchoolYear(newLabel)
            },
            onDismiss = { showNewYearDialog = false }
        )
    }
}

private data class ActivePlanVisual(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accent: Color,
    val bg: Color
)
