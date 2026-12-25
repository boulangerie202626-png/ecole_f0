package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import com.example.ui.components.bidiInputTextStyle
import com.example.ui.components.ltrInputTextStyle
import com.example.ui.components.resolveInputLayoutDirection
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import com.example.absence.FixedLevelSpec
import com.example.absence.SchoolCycle
import com.example.absence.SchoolYearManager
import com.example.data.local.DualDbUploadInspection
import com.example.ui.components.HorizonBluePalette
import com.example.ui.components.SchoolBannerImage
import com.example.ui.components.schoolPhotoCopyForLanguage
import com.example.ui.theme.LocalIsAppDarkTheme

@Composable
internal fun SetupStepIndicator(
    currentStep: Int,
    labels: List<String>,
    onSelectStep: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsAppDarkTheme.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.Center
    ) {
        labels.forEachIndexed { index, label ->
            val isCompleted = index < currentStep
            val isActive = index == currentStep
            val circleBg by animateColorAsState(
                targetValue = when {
                    isCompleted -> HorizonBluePalette.GreenCheck
                    isActive -> if (isDark) Color(0xFF2563EB) else HorizonBluePalette.RoyalBlueMid
                    isDark -> Color(0xFF1E293B)
                    else -> Color(0xFFE9EFFA)
                },
                label = "step_bg_$index"
            )
            val labelColor by animateColorAsState(
                targetValue = when {
                    isActive -> if (isDark) Color(0xFFF8FAFC) else HorizonBluePalette.DeepNavy
                    isCompleted -> if (isDark) Color(0xFF34D399) else HorizonBluePalette.GreenCheck
                    isDark -> Color(0xFF94A3B8)
                    else -> HorizonBluePalette.MutedLabel
                },
                label = "step_label_$index"
            )
            val inactiveLine = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFE2EAF6)
            val activeRing = if (isDark) Color(0xFF60A5FA).copy(alpha = 0.45f) else HorizonBluePalette.SkyMist

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = isCompleted) { onSelectStep(index) }
                    .padding(vertical = 4.dp)
                    .testTag("setup_step_indicator_${index + 1}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    // Left connector line
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxWidth(0.5f)
                                .height(3.dp)
                                .background(
                                    if (index <= currentStep) HorizonBluePalette.RoyalBlueMid
                                    else inactiveLine
                                )
                        )
                    }
                    // Right connector line
                    if (index < labels.lastIndex) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxWidth(0.5f)
                                .height(3.dp)
                                .background(
                                    if (index < currentStep) HorizonBluePalette.GreenCheck
                                    else inactiveLine
                                )
                        )
                    }

                    // Step badge circle
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(circleBg)
                            .then(
                                if (isActive) {
                                    Modifier.border(
                                        width = 2.5.dp,
                                        color = activeRing,
                                        shape = CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "${index + 1}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    isActive -> Color.White
                                    isDark -> Color(0xFF94A3B8)
                                    else -> HorizonBluePalette.MutedLabel
                                }
                            )
                        }
                    }
                }

                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (isActive || isCompleted) FontWeight.Bold else FontWeight.Medium,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun SetupStepOneIdentity(
    setupLang: String,
    onLanguageChange: (String) -> Unit,
    schoolName: String,
    onSchoolNameChange: (String) -> Unit,
    directorName: String,
    onDirectorNameChange: (String) -> Unit,
    adminPin: String,
    onAdminPinChange: (String) -> Unit,
    showPin: Boolean,
    onToggleShowPin: () -> Unit,
    copy: SetupScreenCopy
) {
    val isDark = LocalIsAppDarkTheme.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Compact language selector pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("FR" to "FR", "EN" to "EN", "AR" to "العربية").forEach { (code, label) ->
                val selected = setupLang == code
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        selected && isDark -> Color(0xFF2563EB)
                        selected -> HorizonBluePalette.RoyalBlueMid
                        isDark -> Color(0xFF1E293B)
                        else -> HorizonBluePalette.InputPillBg
                    },
                    border = if (!selected && isDark) BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)) else null,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .testTag("setup_lang_${code.lowercase()}_button")
                        .clickable { onLanguageChange(code) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = when {
                                selected -> Color.White
                                isDark -> Color(0xFFE2E8F0)
                                else -> HorizonBluePalette.DeepNavy
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        SetupPillTextField(
            value = schoolName,
            onValueChange = onSchoolNameChange,
            placeholder = copy.schoolPlaceholder,
            leadingIcon = Icons.Rounded.School,
            testTag = "setup_school_name_input"
        )

        SetupPillTextField(
            value = directorName,
            onValueChange = onDirectorNameChange,
            placeholder = copy.directorPlaceholder,
            leadingIcon = Icons.Rounded.Person,
            testTag = "setup_director_name_input"
        )

        SetupPillTextField(
            value = adminPin,
            onValueChange = onAdminPinChange,
            placeholder = copy.pinPlaceholder,
            leadingIcon = Icons.Rounded.Lock,
            isPassword = true,
            showPassword = showPin,
            onTogglePassword = onToggleShowPin,
            keyboardType = KeyboardType.NumberPassword,
            testTag = "setup_admin_pin_input"
        )

        Text(
            text = copy.step1PhotoHint,
            fontSize = 11.sp,
            color = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.SlateSubtitle,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SetupStepTwoSchoolDetails(
    setupLang: String,
    schoolYear: String,
    onSchoolYearChange: (String) -> Unit,
    selectedCycle: SchoolCycle,
    onSelectCycle: (SchoolCycle) -> Unit,
    includePreschool: Boolean,
    onIncludePreschoolChange: (Boolean) -> Unit,
    fixedLevelsPreview: List<FixedLevelSpec>,
    schoolPhotoUri: String,
    onEditSchoolPhoto: (() -> Unit)?,
    copy: SetupScreenCopy
) {
    val isDark = LocalIsAppDarkTheme.current
    val sectionBg = if (isDark) Color(0xFF1A253B) else Color(0xFFF3F7FF)
    val sectionBorder = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFD6E5FD)
    val chipIdleBg = if (isDark) Color(0xFF0F172A) else Color.White
    val chipIdleBorder = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFCBDCF9)
    val titleColor = if (isDark) Color(0xFFF1F5F9) else HorizonBluePalette.DeepNavy
    val mutedColor = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.SlateSubtitle
    val accentBlue = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueDeep
    val accentBtn = if (isDark) Color(0xFF2563EB) else HorizonBluePalette.RoyalBlueMid
    val pillBadgeBg = if (isDark) Color(0xFF1E3A5F) else HorizonBluePalette.SkyMist

    val defaultSuggestedYear = remember { SchoolYearManager.defaultSchoolYearLabel() }
    val suggestedYears = remember(defaultSuggestedYear) {
        val start = defaultSuggestedYear.substringBefore('-').toIntOrNull() ?: 2026
        listOf(
            "${start - 1}-$start",
            "$start-${start + 1}",
            "${start + 1}-${start + 2}"
        )
    }
    val schoolPhotoCopy = remember(setupLang) { schoolPhotoCopyForLanguage(setupLang) }
    val hasCustomSchoolPhoto = schoolPhotoUri.isNotBlank()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // School Year Setup Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(sectionBg)
                .border(1.dp, sectionBorder, RoundedCornerShape(18.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = copy.schoolYearSectionLabel,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor
                )
                Text(
                    text = copy.schoolYearRequiredBadge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(pillBadgeBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            SetupPillTextField(
                value = schoolYear,
                onValueChange = onSchoolYearChange,
                placeholder = copy.schoolYearPlaceholder,
                leadingIcon = Icons.Rounded.CalendarMonth,
                forceLtr = true,
                testTag = "setup_school_year_input"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val normalizedCurrent = SchoolYearManager.normalizeLabel(schoolYear)
                suggestedYears.forEach { suggestion ->
                    val isSelected = normalizedCurrent == suggestion
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) accentBtn else chipIdleBg,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) accentBtn else chipIdleBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .testTag("setup_school_year_chip_${suggestion.replace("-", "_")}")
                            .clickable { onSchoolYearChange(suggestion) }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = suggestion,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = accentBlue,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(13.dp)
                )
                Text(
                    text = copy.schoolYearRenewalNote,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    color = mutedColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Cycle & Fixed Levels Setup Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(sectionBg)
                .border(1.dp, sectionBorder, RoundedCornerShape(18.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = copy.cycleSectionLabel,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = String.format(copy.cycleLevelsCountFmt, fixedLevelsPreview.size),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(pillBadgeBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SchoolCycle.entries.forEach { cycle ->
                    val isSelected = selectedCycle == cycle
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) accentBtn else chipIdleBg,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) accentBtn else chipIdleBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("setup_cycle_${cycle.code.lowercase()}")
                            .clickable { onSelectCycle(cycle) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cycle.shortLabel(setupLang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) Color.White else titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (cycle) {
                                    SchoolCycle.PRIMAIRE -> if (includePreschool && isSelected) "6 niv." else "5–6 niv."
                                    SchoolCycle.CEM -> "4 niv."
                                    SchoolCycle.LYCEE -> "3 niv."
                                },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White.copy(alpha = 0.9f) else mutedColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = selectedCycle == SchoolCycle.PRIMAIRE,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = chipIdleBg,
                    border = BorderStroke(1.dp, sectionBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = copy.includePreschoolLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = titleColor
                            )
                            Text(
                                text = copy.includePreschoolHint,
                                fontSize = 10.sp,
                                color = mutedColor
                            )
                        }
                        Switch(
                            checked = includePreschool,
                            onCheckedChange = onIncludePreschoolChange,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = accentBtn
                            ),
                            modifier = Modifier.testTag("setup_include_preschool_switch")
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                fixedLevelsPreview.forEach { spec ->
                    val rawColor = Color(spec.colorHex)
                    val levelTint = if (isDark) {
                        Color(
                            red = (rawColor.red * 0.55f + 0.45f).coerceIn(0f, 1f),
                            green = (rawColor.green * 0.55f + 0.45f).coerceIn(0f, 1f),
                            blue = (rawColor.blue * 0.55f + 0.45f).coerceIn(0f, 1f),
                            alpha = 1f
                        )
                    } else rawColor
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isDark) rawColor.copy(alpha = 0.22f) else Color.White,
                        border = BorderStroke(1.dp, levelTint.copy(alpha = 0.48f))
                    ) {
                        Text(
                            text = spec.code,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = levelTint,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = copy.cycleClassExampleNote,
                fontSize = 10.sp,
                lineHeight = 13.5.sp,
                color = mutedColor,
                fontWeight = FontWeight.Medium
            )
        }

        // Optional School Photo Card
        if (onEditSchoolPhoto != null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = sectionBg,
                border = BorderStroke(1.dp, sectionBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onEditSchoolPhoto() }
                    .testTag("setup_school_photo_button")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = copy.schoolPhotoSectionLabel,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = copy.optionalBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(chipIdleBg)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        SchoolBannerImage(
                            photoUri = schoolPhotoUri,
                            contentDescription = copy.schoolPhotoSectionLabel,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color(0xFF0A2458).copy(alpha = 0.62f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (hasCustomSchoolPhoto) schoolPhotoCopy.customBadge else schoolPhotoCopy.defaultBadge,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.Black.copy(alpha = 0.34f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isDark) Color(0xFF141D2F) else Color.White
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = null,
                                        tint = accentBlue,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = schoolPhotoCopy.editPhotoButton,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accentBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SetupStepThreeImportAndSummary(
    setupLang: String,
    schoolName: String,
    directorName: String,
    schoolYear: String,
    selectedCycle: SchoolCycle,
    levelsCount: Int,
    uploadInspection: DualDbUploadInspection,
    onPickFiles: () -> Unit,
    onClearUploadedFiles: () -> Unit,
    onOpenCsvGuide: () -> Unit,
    copy: SetupScreenCopy
) {
    val isDark = LocalIsAppDarkTheme.current
    val hasValidFile = uploadInspection.hasAnyValidDb
    val hasFileError = !hasValidFile &&
        uploadInspection.unrecognizedFilesCount > 0 &&
        uploadInspection.diagnostics.isNotEmpty()
    val importBgColor = when {
        hasValidFile && isDark -> Color(0xFF103223)
        hasValidFile -> Color(0xFFECFDF5)
        hasFileError && isDark -> Color(0xFF3B1A1E)
        hasFileError -> Color(0xFFFEF2F2)
        isDark -> Color(0xFF1A253B)
        else -> HorizonBluePalette.InputPillBg
    }
    val importBorderColor = when {
        hasValidFile && isDark -> Color(0xFF34D399).copy(alpha = 0.45f)
        hasValidFile -> Color(0xFFA7F3D0)
        hasFileError && isDark -> Color(0xFFF87171).copy(alpha = 0.45f)
        hasFileError -> Color(0xFFFECACA)
        isDark -> Color.White.copy(alpha = 0.12f)
        else -> Color(0xFFD6E5FD)
    }
    val importAccentColor = when {
        hasValidFile -> if (isDark) Color(0xFF6EE7B7) else HorizonBluePalette.GreenCheck
        hasFileError -> if (isDark) Color(0xFFFCA5A5) else HorizonBluePalette.RedBadge
        else -> if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueMid
    }
    val titleColor = if (isDark) Color(0xFFF1F5F9) else HorizonBluePalette.DeepNavy
    val mutedColor = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.SlateSubtitle
    val iconCircleBg = if (isDark) Color(0xFF0F172A) else Color.White
    val accentBlue = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueDeep

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dedicated compact student file import bar
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = importBgColor,
            border = BorderStroke(1.dp, importBorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 66.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 66.dp)
                        .clickable { onPickFiles() }
                        .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
                        .testTag("setup_pick_file_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(iconCircleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                hasValidFile -> Icons.Rounded.CheckCircle
                                hasFileError -> Icons.Rounded.Warning
                                else -> Icons.Outlined.FileUpload
                            },
                            contentDescription = null,
                            tint = importAccentColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (hasValidFile) {
                            Text(
                                text = uploadInspection.schoolFileName
                                    ?: uploadInspection.facesFileName
                                    ?: copy.fileReadyLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val statsLine = buildString {
                                if (uploadInspection.hasSchoolDb) {
                                    append("${uploadInspection.studentsCount} ${copy.studentsWord} • ${uploadInspection.classesCount} ${copy.classesWord}")
                                }
                                if (uploadInspection.hasFacesDb) {
                                    if (isNotEmpty()) append(" • ")
                                    append("${uploadInspection.parsedFaces?.vectors?.size ?: 0} ${copy.facesWord}")
                                }
                            }
                            Text(
                                text = statsLine,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = importAccentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = copy.uploadTitle,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = titleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Text(
                                    text = copy.optionalBadge,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentBlue,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(iconCircleBg)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                text = if (hasFileError) {
                                    uploadInspection.diagnostics.first()
                                } else {
                                    copy.pickFileButton
                                },
                                fontSize = 11.5.sp,
                                fontWeight = if (hasFileError) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (hasFileError) importAccentColor else mutedColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (hasValidFile) {
                    IconButton(onClick = onClearUploadedFiles) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = copy.removeFileDesc,
                            tint = mutedColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenCsvGuide,
                    modifier = Modifier
                        .testTag("setup_csv_guide_toggle")
                        .semantics { contentDescription = copy.csvGuideToggle }
                ) {
                    Surface(
                        shape = CircleShape,
                        color = iconCircleBg,
                        border = BorderStroke(
                            width = 1.4.dp,
                            color = accentBlue.copy(alpha = 0.85f)
                        ),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "?",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentBlue
                            )
                        }
                    }
                }
            }
        }

        // Concise helper note reminding import can also be done later
        Text(
            text = copy.step3SkipHint,
            fontSize = 11.5.sp,
            color = mutedColor,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
        )

        // Clean compact summary card before finalizing setup
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isDark) Color(0xFF1A253B) else Color(0xFFF6F9FF),
            border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFDCE7F9)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = copy.summaryTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentBlue
                )
                SetupSummaryRow(
                    icon = Icons.Rounded.School,
                    label = schoolName.trim().ifBlank { copy.defaultSchoolTitle }
                )
                SetupSummaryRow(
                    icon = Icons.Rounded.Person,
                    label = directorName.trim().ifBlank { "—" }
                )
                SetupSummaryRow(
                    icon = Icons.Rounded.CalendarMonth,
                    label = "${SchoolYearManager.normalizeLabel(schoolYear)} • ${selectedCycle.shortLabel(setupLang)} (${String.format(copy.cycleLevelsCountFmt, levelsCount)})"
                )
            }
        }
    }
}

@Composable
private fun SetupSummaryRow(
    icon: ImageVector,
    label: String
) {
    val isDark = LocalIsAppDarkTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isDark) Color(0xFF0F172A) else Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueMid,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) Color(0xFFF1F5F9) else HorizonBluePalette.DeepNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun SetupCsvGuideBottomSheet(
    setupLang: String,
    layoutDir: LayoutDirection,
    copy: SetupScreenCopy,
    onDownloadTemplate: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsAppDarkTheme.current
    val sheetBg = if (isDark) Color(0xFF141D2F) else Color.White
    val titleColor = if (isDark) Color(0xFFF8FAFC) else HorizonBluePalette.DeepNavy
    val mutedColor = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.SlateSubtitle
    val accentBlue = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueDeep
    val chipBg = if (isDark) Color(0xFF1E293B) else HorizonBluePalette.InputPillBg
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = copy.csvGuideToggle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = titleColor,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = when (setupLang) {
                                "AR" -> "إغلاق"
                                "EN" -> "Close"
                                else -> "Fermer"
                            },
                            tint = mutedColor
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(".CSV", ".PDF", ".DB", ".JSON", ".EHBACKUP").forEach { fmt ->
                        Text(
                            text = fmt,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(chipBg)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0xFF1A253B) else Color(0xFFF6F9FF),
                    border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFDCE7F9)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CsvGroupRow(
                            title = copy.csvRequiredTitle,
                            badgeColor = if (isDark) Color(0xFFF87171) else HorizonBluePalette.RedBadge,
                            columns = listOf("nom", "prenom", "nom_complet", "reference_id", "اللقب", "الاسم")
                        )
                        CsvGroupRow(
                            title = copy.csvRecommendedTitle,
                            badgeColor = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueMid,
                            columns = listOf("classe", "niveau", "matricule", "القسم", "السنة", "رقم التعريف")
                        )
                        CsvGroupRow(
                            title = copy.csvOptionalTitle,
                            badgeColor = if (isDark) Color(0xFF34D399) else HorizonBluePalette.GreenCheck,
                            columns = listOf("sexe", "badge_code", "regime", "telephone_parent", "nom_parent", "نظام التمدرس", "هاتف الولي")
                        )
                    }
                }

                Text(
                    text = copy.csvDelimiterNote,
                    fontSize = 11.5.sp,
                    color = mutedColor,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(chipBg)
                        .testTag("setup_download_csv_template_button")
                        .clickable { onDownloadTemplate() }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FileDownload,
                        contentDescription = null,
                        tint = accentBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.downloadTemplateButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentBlue
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
internal fun SetupPillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    testTag: String,
    isPassword: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    forceLtr: Boolean = false
) {
    val isDark = LocalIsAppDarkTheme.current
    val pillBg = if (isDark) Color(0xFF0F172A) else HorizonBluePalette.InputPillBg
    val pillBorder = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFDCE7F9)
    val iconColor = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueDeep
    val textColor = if (isDark) Color(0xFFF8FAFC) else HorizonBluePalette.DeepNavy
    val placeholderColor = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.MutedLabel
    Surface(
        shape = RoundedCornerShape(50),
        color = pillBg,
        border = BorderStroke(1.dp, pillBorder),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = if (isPassword) 4.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            val isLtrOnly = forceLtr ||
                isPassword ||
                keyboardType == KeyboardType.Number ||
                keyboardType == KeyboardType.NumberPassword ||
                keyboardType == KeyboardType.Phone ||
                keyboardType == KeyboardType.Ascii ||
                keyboardType == KeyboardType.Email ||
                keyboardType == KeyboardType.Uri ||
                keyboardType == KeyboardType.Password ||
                keyboardType == KeyboardType.Decimal
            val appIsArabic = LocalLayoutDirection.current == LayoutDirection.Rtl
            val inputLayoutDir = if (isLtrOnly) {
                LayoutDirection.Ltr
            } else {
                resolveInputLayoutDirection(value, appIsArabic)
            }
            val baseInputStyle = TextStyle(
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            val resolvedInputStyle = if (isLtrOnly) {
                ltrInputTextStyle(baseInputStyle)
            } else {
                bidiInputTextStyle(value, baseInputStyle)
            }
            CompositionLocalProvider(LocalLayoutDirection provides inputLayoutDir) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = placeholderColor,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = resolvedInputStyle,
                        visualTransformation = if (isPassword && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
                        cursorBrush = SolidColor(iconColor),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = keyboardType,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(testTag)
                    )
                }
            }
            if (isPassword && onTogglePassword != null) {
                IconButton(
                    onClick = onTogglePassword,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (showPassword) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        tint = placeholderColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CsvGroupRow(
    title: String,
    badgeColor: Color,
    columns: List<String>
) {
    val isDark = LocalIsAppDarkTheme.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color(0xFFF1F5F9) else HorizonBluePalette.DeepNavy
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            columns.forEach { col ->
                Text(
                    text = col,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFF93C5FD) else HorizonBluePalette.RoyalBlueDeep,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isDark) Color(0xFF0F172A) else HorizonBluePalette.InputPillBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

internal data class SetupScreenCopy(
    val defaultSchoolTitle: String,
    val badgeTitle: String,
    val heroTagline: String,
    val step1Label: String,
    val step2Label: String,
    val step3Label: String,
    val step1TitleStart: String,
    val step1TitleAccent: String,
    val step1Subtitle: String,
    val step1PhotoHint: String,
    val step2TitleStart: String,
    val step2TitleAccent: String,
    val step2Subtitle: String,
    val step3TitleStart: String,
    val step3TitleAccent: String,
    val step3Subtitle: String,
    val step3SkipHint: String,
    val summaryTitle: String,
    val schoolPlaceholder: String,
    val directorPlaceholder: String,
    val schoolYearSectionLabel: String,
    val schoolYearRequiredBadge: String,
    val schoolYearPlaceholder: String,
    val schoolYearRenewalNote: String,
    val cycleSectionLabel: String,
    val cycleLevelsCountFmt: String,
    val includePreschoolLabel: String,
    val includePreschoolHint: String,
    val cycleClassExampleNote: String,
    val schoolPhotoSectionLabel: String,
    val pinPlaceholder: String,
    val uploadTitle: String,
    val optionalBadge: String,
    val pickFileButton: String,
    val fileReadyLabel: String,
    val studentsWord: String,
    val classesWord: String,
    val facesWord: String,
    val removeFileDesc: String,
    val csvGuideToggle: String,
    val csvRequiredTitle: String,
    val csvRecommendedTitle: String,
    val csvOptionalTitle: String,
    val csvDelimiterNote: String,
    val downloadTemplateButton: String,
    val nextButton: String,
    val backButton: String,
    val continueButton: String,
    val secureFooter: String,
    val bottomQuote: String,
    val errSchoolRequired: String,
    val errDirectorRequired: String,
    val errSchoolYearInvalid: String,
    val errPinTooShort: String
)

internal fun setupCopyFor(lang: String): SetupScreenCopy = when (lang) {
    "AR" -> SetupScreenCopy(
        defaultSchoolTitle = "المدرسة",
        badgeTitle = "التهيئة الأولى",
        heroTagline = "تنظيم ذكي لبداية موفقة",
        step1Label = "الهوية",
        step2Label = "الدراسة",
        step3Label = "التلاميذ",
        step1TitleStart = "فضاء ",
        step1TitleAccent = "المدير",
        step1Subtitle = "أدخل معلومات المؤسسة والمدير وصورة الملف الشخصي",
        step1PhotoHint = "اضغط على الصورة أعلاه لتخصيص صورة المدير (اختياري)",
        step2TitleStart = "السنة ",
        step2TitleAccent = "والمؤسسة",
        step2Subtitle = "حدد السنة الدراسية والطور وصورة المؤسسة (اختياري)",
        step3TitleStart = "قائمة ",
        step3TitleAccent = "التلاميذ",
        step3Subtitle = "استورد ملف التلاميذ الآن أو أضفهم لاحقاً",
        step3SkipHint = "هذه الخطوة اختيارية: يمكنك البدء مباشرة واستيراد التلاميذ لاحقاً من الإعدادات.",
        summaryTitle = "ملخص الإعدادات",
        schoolPlaceholder = "اسم المؤسسة التعليمية",
        directorPlaceholder = "اسم المدير الكامل",
        schoolYearSectionLabel = "السنة الدراسية الحالية",
        schoolYearRequiredBadge = "مطلوب",
        schoolYearPlaceholder = "السنة الدراسية (مثال: 2026-2027)",
        schoolYearRenewalNote = "يتم حفظ سجل السنوات السابقة. لإنشاء سنة دراسية جديدة لاحقاً، يجب التواصل مع المطور لإعادة تفعيل الاشتراك.",
        cycleSectionLabel = "الطور التعليمي والمستويات الثابتة",
        cycleLevelsCountFmt = "%d مستويات",
        includePreschoolLabel = "إدراج القسم التحضيري (PS)",
        includePreschoolHint = "6 مستويات بدلاً من 5 في الطور الابتدائي",
        cycleClassExampleNote = "مثال: القسم 2AM4 ينتمي إلى المستوى 2AM (السنة 2 متوسط، الفوج 4).",
        schoolPhotoSectionLabel = "صورة المؤسسة",
        pinPlaceholder = "رمز الدخول الإداري (اختياري، 4+ أرقام)",
        uploadTitle = "استيراد التلاميذ",
        optionalBadge = "اختياري",
        pickFileButton = "CSV, PDF, DB, JSON...",
        fileReadyLabel = "الملف جاهز للاستيراد",
        studentsWord = "تلميذ",
        classesWord = "قسم",
        facesWord = "وجه",
        removeFileDesc = "حذف الملف",
        csvGuideToggle = "الأعمدة المدعومة في ملف CSV",
        csvRequiredTitle = "إجبارية (عمود واحد على الأقل)",
        csvRecommendedTitle = "موصى بها",
        csvOptionalTitle = "اختيارية",
        csvDelimiterNote = "الفواصل المدعومة: (;) أو (,) أو Tab • ترميز UTF-8",
        downloadTemplateButton = "تحميل نموذج CSV فارغ",
        nextButton = "التالي",
        backButton = "السابق",
        continueButton = "حفظ وبدء الاستخدام",
        secureFooter = "إعداد محلي وآمن",
        bottomQuote = "مؤسسة منظمة نحو نجاح التلاميذ",
        errSchoolRequired = "يرجى إدخال اسم المؤسسة",
        errDirectorRequired = "يرجى إدخال اسم المدير",
        errSchoolYearInvalid = "صيغة السنة الدراسية غير صحيحة (مثال: 2026-2027)",
        errPinTooShort = "يجب أن يتكون الرمز من 4 أحرف/أرقام على الأقل"
    )
    "EN" -> SetupScreenCopy(
        defaultSchoolTitle = "School",
        badgeTitle = "First-Time Setup",
        heroTagline = "Smart setup for a great start",
        step1Label = "Identity",
        step2Label = "School",
        step3Label = "Students",
        step1TitleStart = "Director ",
        step1TitleAccent = "Profile",
        step1Subtitle = "Enter your school name, director info, and profile photo",
        step1PhotoHint = "Tap the avatar above to customize the director photo (optional)",
        step2TitleStart = "Year & ",
        step2TitleAccent = "Cycle",
        step2Subtitle = "Choose the school year, cycle, and optional school photo",
        step3TitleStart = "Student ",
        step3TitleAccent = "Import",
        step3Subtitle = "Import your student list now or skip for later",
        step3SkipHint = "This step is optional: you can start right away and import students later from Settings.",
        summaryTitle = "Setup summary",
        schoolPlaceholder = "School name",
        directorPlaceholder = "Director full name",
        schoolYearSectionLabel = "Current school year",
        schoolYearRequiredBadge = "Required",
        schoolYearPlaceholder = "School year (e.g. 2026-2027)",
        schoolYearRenewalNote = "Previous school year records are preserved. Creating a new year later requires contacting the developer to reactivate your plan.",
        cycleSectionLabel = "School cycle & fixed levels",
        cycleLevelsCountFmt = "%d levels",
        includePreschoolLabel = "Include Preschool (PS)",
        includePreschoolHint = "6 levels instead of 5 for Primary",
        cycleClassExampleNote = "Example: class 2AM4 belongs to level 2AM (2nd middle year, group 4).",
        schoolPhotoSectionLabel = "School photo",
        pinPlaceholder = "Admin PIN (optional, 4+ chars)",
        uploadTitle = "Import students",
        optionalBadge = "Optional",
        pickFileButton = "CSV, PDF, DB, JSON...",
        fileReadyLabel = "File ready to import",
        studentsWord = "students",
        classesWord = "classes",
        facesWord = "faces",
        removeFileDesc = "Remove file",
        csvGuideToggle = "Supported CSV column names",
        csvRequiredTitle = "Required (at least one)",
        csvRecommendedTitle = "Recommended",
        csvOptionalTitle = "Optional",
        csvDelimiterNote = "Delimiters: ; (Excel) , or Tab • UTF-8 encoding",
        downloadTemplateButton = "Download blank CSV template",
        nextButton = "Next",
        backButton = "Back",
        continueButton = "Save & Get Started",
        secureFooter = "Local & secure setup",
        bottomQuote = "A well-managed school for thriving students",
        errSchoolRequired = "Please enter the school name",
        errDirectorRequired = "Please enter the director name",
        errSchoolYearInvalid = "Invalid school year format (e.g. 2026-2027)",
        errPinTooShort = "Admin PIN must be at least 4 characters"
    )
    else -> SetupScreenCopy(
        defaultSchoolTitle = "École Horizon",
        badgeTitle = "Configuration initiale",
        heroTagline = "Bien organiser pour mieux réussir !",
        step1Label = "Identité",
        step2Label = "Scolarité",
        step3Label = "Élèves",
        step1TitleStart = "Espace ",
        step1TitleAccent = "Directeur",
        step1Subtitle = "Renseignez l'établissement, le directeur et sa photo",
        step1PhotoHint = "Appuyez sur la photo ci-dessus pour personnaliser l'avatar (optionnel)",
        step2TitleStart = "Année & ",
        step2TitleAccent = "Cycle",
        step2Subtitle = "Définissez l'année, le cycle et la photo de l'école",
        step3TitleStart = "Liste des ",
        step3TitleAccent = "élèves",
        step3Subtitle = "Importez vos élèves maintenant ou plus tard",
        step3SkipHint = "Cette étape est optionnelle : vous pouvez commencer dès maintenant et importer vos élèves plus tard depuis les paramètres.",
        summaryTitle = "Récapitulatif",
        schoolPlaceholder = "Nom de l'établissement",
        directorPlaceholder = "Nom du directeur",
        schoolYearSectionLabel = "Année scolaire actuelle",
        schoolYearRequiredBadge = "Requis",
        schoolYearPlaceholder = "Année scolaire (ex. 2026-2027)",
        schoolYearRenewalNote = "La trace des années précédentes est conservée. Créer une nouvelle année nécessitera l'autorisation du développeur (réactivation du tarif).",
        cycleSectionLabel = "Cycle & niveaux de l'établissement",
        cycleLevelsCountFmt = "%d niveaux",
        includePreschoolLabel = "Inclure le préscolaire (PS)",
        includePreschoolHint = "6 niveaux au lieu de 5 pour le primaire",
        cycleClassExampleNote = "Exemple : la classe 2AM4 appartient au niveau 2AM (2e année moyenne, groupe 4).",
        schoolPhotoSectionLabel = "Photo de l'établissement",
        pinPlaceholder = "Code d'accès admin (optionnel, 4+ car.)",
        uploadTitle = "Importer des élèves",
        optionalBadge = "Optionnel",
        pickFileButton = "CSV, PDF, DB, JSON...",
        fileReadyLabel = "Fichier prêt à importer",
        studentsWord = "élèves",
        classesWord = "classes",
        facesWord = "visages",
        removeFileDesc = "Retirer le fichier",
        csvGuideToggle = "Colonnes CSV prises en charge",
        csvRequiredTitle = "Obligatoire (au moins une)",
        csvRecommendedTitle = "Recommandées",
        csvOptionalTitle = "Optionnelles",
        csvDelimiterNote = "Séparateurs : ; (Excel FR), , ou Tab • encodage UTF-8",
        downloadTemplateButton = "Télécharger le modèle CSV",
        nextButton = "Suivant",
        backButton = "Précédent",
        continueButton = "Enregistrer et commencer",
        secureFooter = "Configuration locale & sécurisée",
        bottomQuote = "Une gestion fluide pour une école épanouie",
        errSchoolRequired = "Veuillez saisir le nom de l'établissement",
        errDirectorRequired = "Veuillez saisir le nom du directeur",
        errSchoolYearInvalid = "Format d'année scolaire invalide (ex. 2026-2027)",
        errPinTooShort = "Le code d'accès doit contenir au moins 4 caractères"
    )
}
