package com.example.ui.screens

import android.net.Uri
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import com.example.ui.motion.AnimatedNotificationBellIcon
import com.example.ui.motion.BreathingEmptyStateIcon
import com.example.ui.motion.HorizonMotion
import com.example.ui.motion.LocalReducedMotion
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.pressBounceClickable
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.licensing.ActivationOutcome
import com.example.licensing.LicenseTier
import com.example.ui.components.DirectorAvatar
import com.example.data.local.entity.absence.SchoolYearEntity
import com.example.ui.components.DirectorPhotoEditDialog
import com.example.ui.components.HorizonBluePalette
import com.example.ui.components.HubDeveloperNewsTicker
import com.example.ui.components.LockedSpaceContactDialog
import com.example.ui.components.LockedSpaceKind
import com.example.ui.components.SchoolBannerImage
import com.example.ui.components.SchoolPhotoEditDialog
import com.example.ui.components.rememberSafeImagePicker
import com.example.ui.components.schoolPhotoCopyForLanguage
import com.example.ui.screens.absence.AbsColors
import com.example.ui.screens.absence.LocalAbsenceStrings
import com.example.ui.screens.absence.absenceStringsForLanguage
import com.example.ui.theme.LocalIsAppDarkTheme

data class HubPendingTask(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val targetSpace: LockedSpaceKind? = null,
    val onClick: () -> Unit
)

private val HubOrangeStart = Color(0xFFFFE234)
private val HubOrangeMid = Color(0xFFFFA500)
private val HubOrangeEnd = Color(0xFFFF7600)

private val HubBlueStart = Color(0xFF66C9FF)
private val HubBlueMid = Color(0xFF288EFF)
private val HubBlueEnd = Color(0xFF1064FF)

private val HubSkyLight = Color(0xFF7FD0FF)
private val HubSkyMid = Color(0xFF47B3FF)
private val HubRoyalMid = Color(0xFF1275FF)
private val HubRoyalDeep = Color(0xFF0A60F6)
private val HubCanvasBg = Color(0xFFF6F8FC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceHubScreen(
    schoolName: String,
    studentCount: Int,
    classCount: Int,
    todayCanteenPresent: Int,
    todayAbsencesCount: Int,
    pendingCallsCount: Int = 0,
    atRiskCount: Int = 0,
    languageCode: String = "FR",
    onToggleLanguage: ((String) -> Unit)? = null,
    onToggleTheme: ((useDark: Boolean) -> Unit)? = null,
    onOpenCanteenSpace: () -> Unit,
    onOpenAbsencesSpace: () -> Unit,
    pendingTasks: List<HubPendingTask> = emptyList(),
    directorName: String = "",
    directorPhotoUri: String = "",
    schoolPhotoUri: String = "",
    schoolYearLabel: String = "2026-2027",
    onUpdateDirectorPhoto: ((Uri) -> Unit)? = null,
    onResetDirectorPhoto: (() -> Unit)? = null,
    onUpdateSchoolPhoto: ((Uri) -> Unit)? = null,
    onResetSchoolPhoto: (() -> Unit)? = null,
    onSaveSchoolProfile: ((schoolName: String, directorName: String, schoolYear: String) -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    existingSchoolYears: List<SchoolYearEntity> = emptyList(),
    onCreateNewSchoolYear: ((newYearLabel: String) -> Unit)? = null,
    canteenUnlocked: Boolean = true,
    absencesUnlocked: Boolean = true,
    activeLicenseTier: LicenseTier = LicenseTier.FULL,
    onActivateUpgradeCode: ((String) -> ActivationOutcome)? = null,
    onImportDatabase: (() -> Unit)? = null
) {
    val absStrings = absenceStringsForLanguage(languageCode)
    val schoolPhotoCopy = remember(languageCode) { schoolPhotoCopyForLanguage(languageCode) }
    val displaySchool = schoolName.ifBlank { absStrings.appTitle }
    val isArabic = absStrings.isArabic
    var showTasksSheet by rememberSaveable { mutableStateOf(false) }
    var showDirectorSheet by rememberSaveable { mutableStateOf(false) }
    var showDirectorPhotoDialog by rememberSaveable { mutableStateOf(false) }
    var showSchoolPhotoDialog by rememberSaveable { mutableStateOf(false) }
    var lockedSpaceDialogKind by remember { mutableStateOf<LockedSpaceKind?>(null) }
    val lockedBadgeLabel = remember(languageCode) {
        when (languageCode.uppercase()) {
            "AR" -> "مقفول"
            "EN" -> "Locked"
            else -> "Verrouillé"
        }
    }
    val openCanteenAction: () -> Unit = {
        if (canteenUnlocked) onOpenCanteenSpace() else lockedSpaceDialogKind = LockedSpaceKind.CANTEEN
    }
    val openAbsencesAction: () -> Unit = {
        if (absencesUnlocked) onOpenAbsencesSpace() else lockedSpaceDialogKind = LockedSpaceKind.ABSENCES
    }
    val directorImagePicker = rememberSafeImagePicker(
        onImagePicked = { uri -> onUpdateDirectorPhoto?.invoke(uri) }
    )
    val schoolImagePicker = rememberSafeImagePicker(
        onImagePicked = { uri -> onUpdateSchoolPhoto?.invoke(uri) }
    )

    val dashboardPillLabel = remember(languageCode) {
        when (languageCode.uppercase()) {
            "AR" -> "لوحة التحكم • المؤسسة"
            "EN" -> "Dashboard • School"
            else -> "Tableau de bord • École"
        }
    }

    val isDark = LocalIsAppDarkTheme.current
    val hubCanvasColor = if (isDark) Color(0xFF0B1120) else HubCanvasBg
    val hubPillBg = if (isDark) Color(0xFF162033) else Color(0xFFF0F2F5)
    val hubPillBorder = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White
    val hubPillText = if (isDark) Color(0xFFF1F5F9) else Color(0xFF1E293B)

    CompositionLocalProvider(
        LocalAbsenceStrings provides absStrings,
        LocalLayoutDirection provides absStrings.layoutDirection
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(hubCanvasColor)
        ) {
            val isWide = maxWidth >= 720.dp
            val screenHeight = maxHeight
            val heroHeight = if (isWide) {
                (screenHeight * 0.41f).coerceIn(300.dp, 430.dp)
            } else {
                (screenHeight * 0.36f).coerceIn(246.dp, 368.dp)
            }
            val greetingBarHeight = if (isWide) 80.dp else 66.dp
            val pillOverlap = 16.dp
            val spaceCardMinHeight = when {
                isWide -> 228.dp
                screenHeight >= 890.dp -> 216.dp
                screenHeight >= 790.dp -> 196.dp
                else -> 178.dp
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // Scrollable main content strictly ABOVE the wave + developer ticker footer
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Full-bleed Hero Photo + Floating Frosted Top Header + Rounded-Top Frosted Greeting Band + Centered Overlapping Dashboard Pill
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(heroHeight + pillOverlap)
                            ) {
                                // School building photo bleeding cleanly behind status bar down to greeting band bottom
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(heroHeight)
                                        .align(Alignment.TopCenter)
                                ) {
                                    SchoolBannerImage(
                                        photoUri = schoolPhotoUri,
                                        contentDescription = displaySchool,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    // Very gentle top sky scrim so status bar icons & white header text always read cleanly
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                            .align(Alignment.TopCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color(0xFF285580).copy(alpha = 0.24f),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                    )

                                    // Top Floating Frosted-Glass Header Pill
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .statusBarsPadding()
                                                .padding(
                                                    start = if (isWide) 28.dp else 12.dp,
                                                    end = if (isWide) 28.dp else 12.dp,
                                                    top = 8.dp
                                                ),
                                            contentAlignment = Alignment.TopCenter
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .widthIn(max = if (isWide) 840.dp else 540.dp)
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(26.dp))
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            colors = listOf(
                                                                Color(0xFF5D92C4).copy(alpha = 0.44f),
                                                                Color(0xFF5288BE).copy(alpha = 0.36f),
                                                                Color(0xFF4780B8).copy(alpha = 0.42f)
                                                            )
                                                        )
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        color = Color.White.copy(alpha = 0.58f),
                                                        shape = RoundedCornerShape(26.dp)
                                                    )
                                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    // Circular Director avatar on LEFT (clean photo only, no camera badge)
                                                    Box(
                                                        modifier = Modifier
                                                            .size(52.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.White)
                                                            .clickable { showDirectorSheet = true }
                                                            .padding(2.dp)
                                                            .testTag("hub_director_profile_btn"),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        DirectorAvatar(
                                                            photoUri = directorPhotoUri,
                                                            contentDescription = directorName.ifBlank {
                                                                if (isArabic) "ملف المدير" else "Profil du directeur"
                                                            },
                                                            size = 48.dp,
                                                            borderColor = Color.White,
                                                            borderWidth = 0.dp
                                                        )
                                                    }

                                                    // School Name & Tagline in crisp white
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        horizontalAlignment = Alignment.Start,
                                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                                    ) {
                                                        Text(
                                                            text = displaySchool,
                                                            fontSize = 23.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color.White,
                                                            style = TextStyle(
                                                                shadow = Shadow(
                                                                    color = Color.Black.copy(alpha = 0.16f),
                                                                    offset = Offset(0f, 1f),
                                                                    blurRadius = 3f
                                                                )
                                                            ),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = absStrings.hubTagline,
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = Color.White.copy(alpha = 0.94f),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }

                                                    // Translucent frosted circular Notification Bell on RIGHT
                                                    Box(
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.White.copy(alpha = 0.22f))
                                                            .border(1.dp, Color.White.copy(alpha = 0.56f), CircleShape)
                                                            .pressBounceClickable(pressedScale = 0.92f) { showTasksSheet = true }
                                                            .testTag("hub_notifications_btn"),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        AnimatedNotificationBellIcon(
                                                            badgeCount = pendingTasks.size,
                                                            iconTint = Color.White,
                                                            contentDescription = absStrings.hubNotificationsDesc,
                                                            iconSize = 22.dp,
                                                            showNumericBadge = false,
                                                            badgeDotColor = Color.White,
                                                            modifier = Modifier.size(30.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Edge-to-edge Rounded-Top Frosted Greeting Band flush with bottom of photo
                                    val greetingShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(greetingBarHeight)
                                            .align(Alignment.BottomCenter)
                                            .clip(greetingShape)
                                    ) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .requiredHeight(heroHeight)
                                                    .align(Alignment.BottomCenter)
                                                    .blur(
                                                        radius = 24.dp,
                                                        edgeTreatment = BlurredEdgeTreatment.Rectangle
                                                    )
                                            ) {
                                                SchoolBannerImage(
                                                    photoUri = schoolPhotoUri,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                            listOf(
                                                                Color(0xFF6B625B).copy(alpha = 0.34f),
                                                                Color(0xFF5D544D).copy(alpha = 0.44f)
                                                            )
                                                        } else {
                                                            listOf(
                                                                Color(0xFF6E655E).copy(alpha = 0.68f),
                                                                Color(0xFF5C534C).copy(alpha = 0.74f)
                                                            )
                                                        }
                                                    )
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    brush = Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color.White.copy(alpha = 0.48f),
                                                            Color.Transparent
                                                        )
                                                    ),
                                                    shape = greetingShape
                                                )
                                        )

                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .padding(bottom = 12.dp, start = 20.dp, end = 20.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                CompositionLocalProvider(
                                                    LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
                                                ) {
                                                    Text(
                                                        text = absStrings.hubGreeting,
                                                        fontSize = if (isWide) 28.sp else 24.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color.White,
                                                        style = TextStyle(
                                                            shadow = Shadow(
                                                                color = Color.Black.copy(alpha = 0.22f),
                                                                offset = Offset(0f, 1f),
                                                                blurRadius = 4f
                                                            )
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = "👋",
                                                    fontSize = if (isWide) 26.sp else 22.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                // Centered pill straddling the exact seam between hero photo & body canvas
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = hubPillBg,
                                    shadowElevation = if (isDark) 6.dp else 3.dp,
                                    border = BorderStroke(1.dp, hubPillBorder),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .testTag("hub_dashboard_pill")
                                ) {
                                    Text(
                                        text = dashboardPillLabel,
                                        color = hubPillText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(if (isWide) 20.dp else 14.dp))

                            // Main Content Area — locked to visual LTR order so Orange Canteen is ALWAYS LEFT & Blue Absences is ALWAYS RIGHT
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = if (isWide) 840.dp else 540.dp)
                                        .fillMaxWidth()
                                        .padding(horizontal = if (isWide) 28.dp else 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(if (isWide) 22.dp else 14.dp)
                                ) {
                                    // Two bold vibrant side-by-side gradient cards: LEFT = ORANGE (Canteen), RIGHT = BLUE (Absences)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Max),
                                        horizontalArrangement = Arrangement.spacedBy(if (isWide) 20.dp else 12.dp)
                                    ) {
                                        HubVibrantSpaceCard(
                                            title = absStrings.hubCanteenTitle,
                                            isArabic = isArabic,
                                            gradient = Brush.linearGradient(
                                                colors = listOf(HubOrangeStart, HubOrangeMid, HubOrangeEnd),
                                                start = Offset(0f, 0f),
                                                end = Offset(420f, 680f)
                                            ),
                                            baseColor = HubOrangeMid,
                                            accentColor = HubOrangeEnd,
                                            isCanteen = true,
                                            isLocked = !canteenUnlocked,
                                            lockedLabel = lockedBadgeLabel,
                                            lockBadgeTestTag = "hub_canteen_lock_badge",
                                            testTag = "hub_space_canteen_card",
                                            onClick = openCanteenAction,
                                            minHeight = spaceCardMinHeight,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        )
                                        HubVibrantSpaceCard(
                                            title = absStrings.hubAbsencesTitle,
                                            isArabic = isArabic,
                                            gradient = Brush.linearGradient(
                                                colors = listOf(HubBlueStart, HubBlueMid, HubBlueEnd),
                                                start = Offset(0f, 0f),
                                                end = Offset(420f, 680f)
                                            ),
                                            baseColor = HubBlueMid,
                                            accentColor = HubBlueEnd,
                                            isCanteen = false,
                                            isLocked = !absencesUnlocked,
                                            lockedLabel = lockedBadgeLabel,
                                            lockBadgeTestTag = "hub_absences_lock_badge",
                                            testTag = "hub_space_absences_card",
                                            onClick = openAbsencesAction,
                                            minHeight = spaceCardMinHeight,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        )
                                    }

                                    // Clean open 2x2 KPI grid sitting directly on the off-white canvas matching mockup
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 10.dp),
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            // Top-Left: Absents auj. + soft pink X circle
                                            HubKpiCleanItem(
                                                value = "$todayAbsencesCount",
                                                label = absStrings.hubCrossIndicatorAbsences,
                                                badgeStyle = HubKpiBadgeStyle.RedClose,
                                                isArabic = isArabic,
                                                isLocked = !absencesUnlocked,
                                                onClick = openAbsencesAction,
                                                modifier = Modifier.weight(1f)
                                            )
                                            // Top-Right: Cantine auj. + soft ice-blue Groups circle
                                            HubKpiCleanItem(
                                                value = "$todayCanteenPresent",
                                                label = absStrings.hubCrossIndicatorCanteen,
                                                badgeStyle = HubKpiBadgeStyle.BlueGroups,
                                                isArabic = isArabic,
                                                isLocked = !canteenUnlocked,
                                                onClick = openCanteenAction,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            // Bottom-Left: Alertes élèves + violet Warning triangle
                                            HubKpiCleanItem(
                                                value = "$atRiskCount",
                                                label = absStrings.hubCrossIndicatorAlerts,
                                                badgeStyle = HubKpiBadgeStyle.PurpleAlert,
                                                isArabic = isArabic,
                                                isLocked = !absencesUnlocked,
                                                onClick = openAbsencesAction,
                                                modifier = Modifier.weight(1f)
                                            )
                                            // Bottom-Right: Appels restants + golden Clock ring
                                            HubKpiCleanItem(
                                                value = "$pendingCallsCount",
                                                label = absStrings.hubCrossIndicatorPendingCalls,
                                                badgeStyle = HubKpiBadgeStyle.AmberClock,
                                                isArabic = isArabic,
                                                isLocked = !absencesUnlocked,
                                                onClick = openAbsencesAction,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Clean breathing room above the docked bottom wave
                        Spacer(modifier = Modifier.height(if (isWide) 18.dp else 12.dp))
                    }
                }

                // Docked bottom footer: blue flowing wave kissing the TV-news-style developer ticker bar
                Box(modifier = Modifier.fillMaxWidth()) {
                    HubBottomFlowWaves(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = 32.dp)
                            .navigationBarsPadding()
                            .height(if (isWide) 56.dp else 40.dp)
                    )
                    HubDeveloperNewsTicker(
                        languageCode = languageCode,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        if (showTasksSheet) {
            HubPendingTasksSheet(
                pendingTasks = pendingTasks,
                languageCode = languageCode,
                canteenUnlocked = canteenUnlocked,
                absencesUnlocked = absencesUnlocked,
                onLockedSpaceClick = { lockedSpaceDialogKind = it },
                onDismiss = { showTasksSheet = false }
            )
        }

        if (showDirectorSheet) {
            HubDirectorProfileSheet(
                schoolName = schoolName,
                directorName = directorName,
                directorPhotoUri = directorPhotoUri,
                schoolPhotoUri = schoolPhotoUri,
                schoolYearLabel = schoolYearLabel,
                studentCount = studentCount,
                classCount = classCount,
                languageCode = languageCode,
                onEditPhoto = { showDirectorPhotoDialog = true },
                onEditSchoolPhoto = if (onUpdateSchoolPhoto != null) {
                    { showSchoolPhotoDialog = true }
                } else null,
                onSaveInfo = { nextSchool, nextDirector, nextYear ->
                    onSaveSchoolProfile?.invoke(nextSchool, nextDirector, nextYear)
                },
                onToggleTheme = onToggleTheme,
                onToggleLanguage = onToggleLanguage,
                activeLicenseTier = activeLicenseTier,
                onDismiss = { showDirectorSheet = false },
                existingSchoolYears = existingSchoolYears,
                onCreateNewSchoolYear = onCreateNewSchoolYear,
                onImportDatabase = onImportDatabase
            )
        }

        if (showDirectorPhotoDialog) {
            DirectorPhotoEditDialog(
                currentPhotoUri = directorPhotoUri,
                directorName = directorName,
                languageCode = languageCode,
                onPickPhotoUri = { uri ->
                    onUpdateDirectorPhoto?.invoke(uri)
                },
                onResetToDefault = {
                    onResetDirectorPhoto?.invoke()
                },
                onDismiss = { showDirectorPhotoDialog = false },
                onLaunchPicker = directorImagePicker::launch
            )
        }

        if (showSchoolPhotoDialog) {
            SchoolPhotoEditDialog(
                currentPhotoUri = schoolPhotoUri,
                schoolName = displaySchool,
                languageCode = languageCode,
                onPickPhotoUri = { uri ->
                    onUpdateSchoolPhoto?.invoke(uri)
                },
                onResetToDefault = {
                    onResetSchoolPhoto?.invoke()
                },
                onDismiss = { showSchoolPhotoDialog = false },
                onLaunchPicker = schoolImagePicker::launch
            )
        }

        lockedSpaceDialogKind?.let { kind ->
            LockedSpaceContactDialog(
                spaceKind = kind,
                activeTier = activeLicenseTier,
                languageCode = languageCode,
                onActivateUpgradeCode = onActivateUpgradeCode,
                onDismiss = { lockedSpaceDialogKind = null }
            )
        }
    }
}

@Composable
private fun HubBottomFlowWaves(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Upper soft sky-blue ribbon gently curving upward toward the right edge
        val backWave = Path().apply {
            moveTo(0f, h * 0.24f)
            cubicTo(w * 0.28f, h * 0.14f, w * 0.62f, h * 0.34f, w, h * 0.06f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = backWave,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF7FD2FF), HubSkyLight, Color(0xFF56BBFF))
            )
        )

        // Foreground rich royal-blue wave band
        val frontWave = Path().apply {
            moveTo(0f, h * 0.44f)
            cubicTo(w * 0.32f, h * 0.36f, w * 0.68f, h * 0.62f, w, h * 0.36f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = frontWave,
            brush = Brush.horizontalGradient(
                colors = listOf(HubRoyalMid, HubRoyalDeep, Color(0xFF1F87FF))
            )
        )
    }
}

@Composable
private fun HubVibrantSpaceCard(
    title: String,
    isArabic: Boolean,
    gradient: Brush,
    baseColor: Color,
    accentColor: Color,
    isCanteen: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 228.dp,
    isLocked: Boolean = false,
    lockedLabel: String = "Verrouillé",
    lockBadgeTestTag: String? = null
) {
    val cardShape = RoundedCornerShape(26.dp)
    val effectiveGradient = if (isLocked) {
        Brush.linearGradient(
            colors = listOf(Color(0xFF9CA3AF), Color(0xFF6B7280), Color(0xFF4B5563)),
            start = Offset(0f, 0f),
            end = Offset(420f, 680f)
        )
    } else {
        gradient
    }
    val effectiveBaseColor = if (isLocked) Color(0xFF6B7280) else baseColor
    val effectiveAccentColor = if (isLocked) Color(0xFF475569) else accentColor

    Surface(
        shape = cardShape,
        color = effectiveBaseColor,
        shadowElevation = if (isLocked) 2.dp else 8.dp,
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(cardShape)
            .testTag(testTag)
            .pressBounceClickable(pressedScale = 0.96f, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(effectiveGradient)
        ) {
            // Glossy top-left sheen & gentle bottom-corner graphic overlay matching mockup
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isLocked) 0.14f else 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.20f, h * 0.10f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.20f, h * 0.10f)
                )

                val softCurve = Path().apply {
                    moveTo(0f, h * 0.72f)
                    cubicTo(w * 0.28f, h * 0.54f, w * 0.65f, h * 0.88f, w, h * 0.64f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = softCurve, color = Color.White.copy(alpha = if (isLocked) 0.06f else 0.10f))

                val rightFacet = Path().apply {
                    moveTo(w * 0.46f, h)
                    lineTo(w, h * 0.34f)
                    lineTo(w, h)
                    close()
                }
                drawPath(path = rightFacet, color = Color.Black.copy(alpha = if (isLocked) 0.10f else 0.06f))
            }

            // Bottom-right watermark silhouette (fork & spoon for canteen, groups for absences)
            if (isCanteen) {
                HubCutleryWatermark(
                    modifier = Modifier
                        .size(76.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 6.dp, y = 10.dp)
                        .rotate(-16f)
                        .alpha(if (isLocked) 0.45f else 1f)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = if (isLocked) 0.10f else 0.18f),
                    modifier = Modifier
                        .size(86.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 12.dp, y = 14.dp)
                )
            }

            if (isLocked) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF1F2937).copy(alpha = 0.56f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 10.dp)
                        .let { mod ->
                            if (lockBadgeTestTag != null) mod.testTag(lockBadgeTestTag) else mod
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = lockedLabel,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = lockedLabel,
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val contentAlpha = if (isLocked) 0.72f else 1f
                if (isCanteen) {
                    HubClocheIcon(
                        color = Color.White.copy(alpha = contentAlpha),
                        innerCutoutColor = effectiveBaseColor,
                        modifier = Modifier.size(70.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = title,
                        tint = Color.White.copy(alpha = contentAlpha),
                        modifier = Modifier.size(68.dp)
                    )
                }

                CompositionLocalProvider(
                    LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    Text(
                        text = title,
                        color = Color.White.copy(alpha = if (isLocked) 0.88f else 1f),
                        fontSize = 23.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                // Crisp solid white circular button: arrow when unlocked, padlock when locked
                Surface(
                    shape = CircleShape,
                    color = if (isLocked) Color(0xFFF1F5F9) else Color.White,
                    shadowElevation = if (isLocked) 2.dp else 4.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isLocked) Icons.Rounded.Lock else Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isLocked) "$title - $lockedLabel" else title,
                            tint = effectiveAccentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HubClocheIcon(
    color: Color,
    innerCutoutColor: Color = HubOrangeMid,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Top handle knob
        drawCircle(
            color = color,
            radius = w * 0.068f,
            center = Offset(cx, h * 0.23f)
        )
        drawRect(
            color = color,
            topLeft = Offset(cx - w * 0.095f, h * 0.26f),
            size = Size(w * 0.19f, h * 0.055f)
        )

        // Serving dome
        val dome = Path().apply {
            moveTo(w * 0.10f, h * 0.67f)
            cubicTo(w * 0.10f, h * 0.25f, w * 0.90f, h * 0.25f, w * 0.90f, h * 0.67f)
            close()
        }
        drawPath(path = dome, color = color)

        // Inner crescent highlight cutout matching serving cloche icon
        val shine = Path().apply {
            moveTo(w * 0.24f, h * 0.59f)
            cubicTo(w * 0.25f, h * 0.44f, w * 0.34f, h * 0.39f, w * 0.42f, h * 0.38f)
        }
        drawPath(
            path = shine,
            color = innerCutoutColor.copy(alpha = 0.70f),
            style = Stroke(width = w * 0.044f, cap = StrokeCap.Round)
        )

        // Serving tray base rim
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.04f, h * 0.72f),
            size = Size(w * 0.92f, h * 0.11f),
            cornerRadius = CornerRadius(h * 0.055f, h * 0.055f)
        )
    }
}

@Composable
private fun HubCutleryWatermark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tint = Color.White.copy(alpha = 0.22f)

        rotate(degrees = 4f, pivot = Offset(w * 0.3f, h * 0.5f)) {
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.27f, h * 0.36f),
                size = Size(w * 0.08f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.18f, h * 0.26f),
                size = Size(w * 0.26f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            for (i in 0..2) {
                val px = w * (0.19f + i * 0.095f)
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(px, h * 0.05f),
                    size = Size(w * 0.055f, h * 0.26f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
            }
        }

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.66f, h * 0.34f),
            size = Size(w * 0.085f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawOval(
            color = tint,
            topLeft = Offset(w * 0.56f, h * 0.04f),
            size = Size(w * 0.29f, h * 0.38f)
        )
    }
}

private enum class HubKpiBadgeStyle {
    BlueGroups,
    RedClose,
    AmberClock,
    PurpleAlert
}

@Composable
private fun HubKpiCleanItem(
    value: String,
    label: String,
    badgeStyle: HubKpiBadgeStyle,
    isArabic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLocked: Boolean = false
) {
    val isDark = LocalIsAppDarkTheme.current
    val valueColor = when {
        isLocked && isDark -> Color(0xFF94A3B8)
        isLocked -> Color(0xFF64748B)
        isDark -> Color(0xFFF8FAFC)
        else -> Color(0xFF0F172A)
    }
    val labelColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    // Open flat KPI row directly on the canvas matching the reference mockup
    Row(
        modifier = modifier
            .heightIn(min = 66.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .alpha(if (isLocked) 0.58f else 1f)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = labelColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = value,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = valueColor,
                    maxLines = 1
                )
            }
            CompositionLocalProvider(
                LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        when (badgeStyle) {
            HubKpiBadgeStyle.BlueGroups -> {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF172C4B) else Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = label,
                        tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            HubKpiBadgeStyle.RedClose -> {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF3E1C24) else Color(0xFFFFE4E6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = label,
                        tint = if (isDark) Color(0xFFFB7185) else Color(0xFFE14D56),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            HubKpiBadgeStyle.AmberClock -> {
                Surface(
                    shape = CircleShape,
                    color = if (isDark) Color(0xFF3A2D10) else Color(0xFFFFE66D),
                    border = BorderStroke(3.dp, if (isDark) Color(0xFFFBBF24) else Color(0xFFF5B727)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = label,
                            tint = if (isDark) Color(0xFFFCD34D) else Color(0xFFD99A18),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
            HubKpiBadgeStyle.PurpleAlert -> {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = label,
                        tint = if (isDark) Color(0xFFA78BFA) else Color(0xFF5E3BEE),
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubPendingTasksSheet(
    pendingTasks: List<HubPendingTask>,
    languageCode: String,
    onDismiss: () -> Unit,
    canteenUnlocked: Boolean = true,
    absencesUnlocked: Boolean = true,
    onLockedSpaceClick: ((LockedSpaceKind) -> Unit)? = null
) {
    val absStrings = absenceStringsForLanguage(languageCode)
    val isArabic = absStrings.isArabic
    val isDark = LocalIsAppDarkTheme.current
    val sheetBg = if (isDark) Color(0xFF111827) else Color(0xFFF6F8FD)
    val cardBg = if (isDark) Color(0xFF1B2436) else Color.White
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.09f) else HorizonBluePalette.DividerLight
    val titleColor = if (isDark) Color(0xFFF1F5F9) else HorizonBluePalette.DeepNavy
    val subtitleColor = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.SlateSubtitle
    val iconHeaderBg = if (isDark) Color(0xFF1E3A5F) else HorizonBluePalette.SkyMist
    val iconHeaderTint = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueDeep
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val reducedMotion = LocalReducedMotion.current
    val dismissedIds = remember { mutableStateListOf<String>() }
    var lastDismissedTask by remember { mutableStateOf<HubPendingTask?>(null) }

    LaunchedEffect(lastDismissedTask) {
        if (lastDismissedTask != null) {
            delay(4000L)
            lastDismissedTask = null
        }
    }

    val visibleTasks = remember(pendingTasks, dismissedIds.toList()) {
        pendingTasks.filter { it.id !in dismissedIds }
    }

    CompositionLocalProvider(
        LocalAbsenceStrings provides absStrings,
        LocalLayoutDirection provides absStrings.layoutDirection
    ) {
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
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(iconHeaderBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = iconHeaderTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = when (languageCode.uppercase()) {
                                    "AR" -> "المهام المعلقة"
                                    "EN" -> "Pending tasks"
                                    else -> "Tâches manquantes"
                                },
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = titleColor
                            )
                            Text(
                                text = if (visibleTasks.isEmpty()) {
                                    when (languageCode.uppercase()) {
                                        "AR" -> "كل شيء محدّث"
                                        "EN" -> "No urgent actions"
                                        else -> "Aucune action urgente"
                                    }
                                } else {
                                    when (languageCode.uppercase()) {
                                        "AR" -> "${visibleTasks.size} نقطة للمراجعة"
                                        "EN" -> "${visibleTasks.size} item(s) to review"
                                        else -> "${visibleTasks.size} point(s) à vérifier"
                                    }
                                },
                                fontSize = 12.sp,
                                color = subtitleColor
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = absStrings.close,
                            tint = subtitleColor
                        )
                    }
                }

                // Undo strip shown smoothly after dismissing a notification
                AnimatedVisibility(
                    visible = lastDismissedTask != null,
                    enter = if (reducedMotion) fadeIn(tween(0)) else fadeIn(tween(180)) + expandVertically(HorizonMotion.subtleSpring()),
                    exit = if (reducedMotion) fadeOut(tween(0)) else fadeOut(tween(160)) + shrinkVertically()
                ) {
                    val undone = lastDismissedTask
                    if (undone != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) Color(0xFF28204A) else Color(0xFFEDE9FE),
                            border = BorderStroke(1.dp, if (isDark) Color(0xFF7C3AED).copy(alpha = 0.45f) else Color(0xFFC4B5FD)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = when (languageCode.uppercase()) {
                                        "AR" -> "تم إخفاء التنبيه"
                                        "EN" -> "Notification dismissed"
                                        else -> "Notification masquée"
                                    },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) Color(0xFFE9E2FF) else Color(0xFF4C1D95),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                TextButton(
                                    onClick = {
                                        dismissedIds.remove(undone.id)
                                        lastDismissedTask = null
                                    },
                                    modifier = Modifier.testTag("hub_task_undo_btn")
                                ) {
                                    Text(
                                        text = when (languageCode.uppercase()) {
                                            "AR" -> "تراجع"
                                            "EN" -> "Undo"
                                            else -> "Annuler"
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDark) Color(0xFFC4B5FD) else Color(0xFF6D28D9)
                                    )
                                }
                            }
                        }
                    }
                }

                if (visibleTasks.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = cardBg,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BreathingEmptyStateIcon(
                                icon = Icons.Rounded.CheckCircle,
                                tint = if (isDark) Color(0xFF4ADE80) else AbsColors.GreenSolid,
                                containerColor = if (isDark) Color(0xFF103223) else AbsColors.GreenSoft,
                                containerSize = 58.dp,
                                iconSize = 30.dp
                            )
                            Text(
                                text = when (languageCode.uppercase()) {
                                    "AR" -> "كل شيء جاهز!"
                                    "EN" -> "All caught up!"
                                    else -> "Tout est à jour !"
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = titleColor
                            )
                            Text(
                                text = when (languageCode.uppercase()) {
                                    "AR" -> "تم إنجاز جميع المناداة ولا توجد نواقص حالياً."
                                    "EN" -> "All daily roll calls are done with no urgent tasks pending."
                                    else -> "Tous les appels du jour sont faits et aucune tâche urgente n'est en attente."
                                },
                                fontSize = 12.sp,
                                color = subtitleColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    pendingTasks.forEachIndexed { idx, task ->
                        val isDismissed = task.id in dismissedIds
                        val isTaskLocked = when (task.targetSpace) {
                            LockedSpaceKind.CANTEEN -> !canteenUnlocked
                            LockedSpaceKind.ABSENCES -> !absencesUnlocked
                            null -> false
                        }
                        AnimatedVisibility(
                            visible = !isDismissed,
                            enter = if (reducedMotion) fadeIn(tween(0)) else fadeIn(tween(220)) + expandVertically(HorizonMotion.subtleSpring()),
                            exit = if (reducedMotion) fadeOut(tween(0)) else fadeOut(tween(180)) + shrinkVertically(tween(220))
                        ) {
                            var dragOffsetX by remember(task.id) { mutableFloatStateOf(0f) }
                            val animatedOffsetX by animateFloatAsState(
                                targetValue = dragOffsetX,
                                animationSpec = if (reducedMotion) tween(0) else HorizonMotion.quickSpring(),
                                label = "task_swipe_${task.id}"
                            )
                            val dismissThreshold = 220f

                            StaggeredEntrance(
                                index = idx,
                                key = task.id
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            translationX = animatedOffsetX
                                            alpha = (if (isTaskLocked) 0.65f else 1f) *
                                                (1f - (kotlin.math.abs(animatedOffsetX) / (dismissThreshold * 2.2f)).coerceIn(0f, 0.55f))
                                        }
                                        .pointerInput(task.id) {
                                            detectHorizontalDragGestures(
                                                onDragEnd = {
                                                    if (kotlin.math.abs(dragOffsetX) > dismissThreshold) {
                                                        dismissedIds.add(task.id)
                                                        lastDismissedTask = task
                                                    }
                                                    dragOffsetX = 0f
                                                },
                                                onDragCancel = { dragOffsetX = 0f },
                                                onHorizontalDrag = { _, dragAmount ->
                                                    dragOffsetX += dragAmount
                                                }
                                            )
                                        }
                                        .clip(RoundedCornerShape(18.dp))
                                        .pressBounceClickable {
                                            onDismiss()
                                            if (isTaskLocked && task.targetSpace != null && onLockedSpaceClick != null) {
                                                onLockedSpaceClick(task.targetSpace)
                                            } else {
                                                task.onClick()
                                            }
                                        }
                                        .testTag("hub_task_${task.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (isDark) task.iconTint.copy(alpha = 0.20f) else task.iconBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = task.icon,
                                                contentDescription = task.title,
                                                tint = if (isDark) task.iconTint.copy(alpha = 0.95f) else task.iconTint,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = task.title,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = titleColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = task.subtitle,
                                                fontSize = 12.sp,
                                                color = subtitleColor,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isDark) task.iconTint.copy(alpha = 0.20f) else task.iconBg
                                        ) {
                                            Text(
                                                text = task.badgeText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isDark) Color(0xFFF1F5F9) else task.iconTint,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueMid,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

