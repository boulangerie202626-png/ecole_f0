package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.absence.SchoolCycle
import com.example.absence.SchoolCycleConfig
import com.example.absence.SchoolYearManager
import com.example.data.local.DualDbUploadInspection
import com.example.security.AdminPinHasher
import com.example.ui.components.DirectorAvatar
import com.example.ui.components.DirectorPhotoEditDialog
import com.example.ui.components.HorizonBluePalette
import com.example.ui.components.HorizonBottomCornerWaves
import com.example.ui.components.HorizonGoldenSwoosh
import com.example.ui.components.HorizonPrimaryBluePillButton
import com.example.ui.components.SchoolPhotoEditDialog
import com.example.ui.components.directorPhotoCopyForLanguage
import com.example.ui.theme.LocalIsAppDarkTheme

@Composable
fun FirstTimeSetupScreen(
    initialSchoolName: String,
    initialDirectorName: String,
    initialLanguage: String,
    initialSchoolYear: String = SchoolYearManager.defaultSchoolYearLabel(),
    initialSchoolCycle: String = SchoolCycle.CEM.code,
    initialIncludePreschool: Boolean = false,
    initialDirectorPhotoUri: String = "",
    initialSchoolPhotoUri: String = "",
    onUpdateDirectorPhoto: ((Uri) -> Unit)? = null,
    onResetDirectorPhoto: (() -> Unit)? = null,
    onUpdateSchoolPhoto: ((Uri) -> Unit)? = null,
    onResetSchoolPhoto: (() -> Unit)? = null,
    uploadInspection: DualDbUploadInspection,
    onInspectPickedFiles: (List<Uri>) -> Unit,
    onClearUploadedFiles: () -> Unit,
    onCompleteSetup: (
        schoolName: String,
        directorName: String,
        schoolYearLabel: String,
        schoolCycle: String,
        includePreschool: Boolean,
        adminPin: String,
        language: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = LocalIsAppDarkTheme.current
    val scrollState = rememberScrollState()

    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    var schoolName by rememberSaveable { mutableStateOf(initialSchoolName) }
    var directorName by rememberSaveable { mutableStateOf(initialDirectorName) }
    var schoolYear by rememberSaveable {
        mutableStateOf(
            SchoolYearManager.normalizeLabel(initialSchoolYear)
                .ifBlank { SchoolYearManager.defaultSchoolYearLabel() }
        )
    }
    var schoolCycleCode by rememberSaveable {
        mutableStateOf(SchoolCycle.fromCode(initialSchoolCycle).code)
    }
    var includePreschool by rememberSaveable { mutableStateOf(initialIncludePreschool) }
    val selectedCycle = remember(schoolCycleCode) { SchoolCycle.fromCode(schoolCycleCode) }
    val fixedLevelsPreview = remember(selectedCycle, includePreschool) {
        SchoolCycleConfig.levelsForCycle(
            cycle = selectedCycle,
            includePreschool = includePreschool && selectedCycle == SchoolCycle.PRIMAIRE
        )
    }
    var adminPin by rememberSaveable { mutableStateOf("") }
    var showPin by rememberSaveable { mutableStateOf(false) }
    var setupLang by rememberSaveable {
        mutableStateOf(
            when (initialLanguage.uppercase()) {
                "AR" -> "AR"
                "EN" -> "EN"
                else -> "FR"
            }
        )
    }
    var showCsvGuide by rememberSaveable { mutableStateOf(false) }
    var showDirectorPhotoDialog by rememberSaveable { mutableStateOf(false) }
    var showSchoolPhotoDialog by rememberSaveable { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val copy = remember(setupLang) { setupCopyFor(setupLang) }
    val layoutDir = if (setupLang == "AR") LayoutDirection.Rtl else LayoutDirection.Ltr
    val isRtl = layoutDir == LayoutDirection.Rtl

    // Smoothly scroll back to top when switching between steps
    LaunchedEffect(currentStep) {
        scrollState.animateScrollTo(0)
    }

    // Intercept system back button to return to previous setup step
    BackHandler(enabled = currentStep > 0) {
        formError = null
        currentStep = (currentStep - 1).coerceAtLeast(0)
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onInspectPickedFiles(uris)
        }
    }

    val csvTemplateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    val content = if (setupLang == "AR") {
                        "\uFEFFرقم التعريف;اللقب;الاسم;السنة;القسم;الجنس;نظام التمدرس;هاتف الولي;اسم الولي\n"
                    } else {
                        "\uFEFFreference_id;nom;prenom;niveau;classe;sexe;regime;telephone_parent;nom_parent\n"
                    }
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val validateStepOne: () -> Boolean = {
        val cleanSchool = schoolName.trim()
        val cleanDirector = directorName.trim()
        val cleanPin = AdminPinHasher.normalizePin(adminPin)
        when {
            cleanSchool.isEmpty() -> {
                formError = copy.errSchoolRequired
                false
            }
            cleanDirector.isEmpty() -> {
                formError = copy.errDirectorRequired
                false
            }
            cleanPin.isNotEmpty() && !AdminPinHasher.isValidNewPin(cleanPin) -> {
                formError = copy.errPinTooShort
                false
            }
            else -> {
                formError = null
                true
            }
        }
    }

    val validateStepTwo: () -> Boolean = {
        val cleanYear = SchoolYearManager.normalizeLabel(schoolYear)
        if (!SchoolYearManager.isValidLabel(cleanYear)) {
            formError = copy.errSchoolYearInvalid
            false
        } else {
            formError = null
            true
        }
    }

    val goNext: () -> Unit = {
        when (currentStep) {
            0 -> if (validateStepOne()) currentStep = 1
            1 -> if (validateStepTwo()) currentStep = 2
        }
    }

    val goBack: () -> Unit = {
        if (currentStep > 0) {
            formError = null
            currentStep -= 1
        }
    }

    val submitSetup: () -> Unit = {
        when {
            !validateStepOne() -> currentStep = 0
            !validateStepTwo() -> currentStep = 1
            else -> {
                isSaving = true
                onCompleteSetup(
                    schoolName.trim(),
                    directorName.trim(),
                    SchoolYearManager.normalizeLabel(schoolYear),
                    selectedCycle.code,
                    includePreschool && selectedCycle == SchoolCycle.PRIMAIRE,
                    AdminPinHasher.normalizePin(adminPin),
                    setupLang
                )
            }
        }
    }

    val stepTitleStart = when (currentStep) {
        0 -> copy.step1TitleStart
        1 -> copy.step2TitleStart
        else -> copy.step3TitleStart
    }
    val stepTitleAccent = when (currentStep) {
        0 -> copy.step1TitleAccent
        1 -> copy.step2TitleAccent
        else -> copy.step3TitleAccent
    }
    val stepSubtitle = when (currentStep) {
        0 -> copy.step1Subtitle
        1 -> copy.step2Subtitle
        else -> copy.step3Subtitle
    }

    val pageBgGradient = if (isDark) {
        listOf(Color(0xFF0A1224), Color(0xFF0E172B), Color(0xFF0B1120))
    } else {
        listOf(Color(0xFFEEF4FF), Color(0xFFF8FAFF), Color.White)
    }
    val topOverlayGradient = if (isDark) {
        arrayOf(
            0f to Color(0xFF0A1224).copy(alpha = 0.65f),
            0.65f to Color(0xFF0E172B).copy(alpha = 0.90f),
            1f to Color(0xFF0E172B)
        )
    } else {
        arrayOf(
            0f to Color.White.copy(alpha = 0.25f),
            0.65f to Color(0xFFF4F8FF).copy(alpha = 0.85f),
            1f to Color(0xFFF8FAFF)
        )
    }
    val headingColor = if (isDark) Color(0xFFF8FAFC) else HorizonBluePalette.DeepNavy
    val accentBlue = if (isDark) Color(0xFF60A5FA) else HorizonBluePalette.RoyalBlueMid
    val subtitleColor = if (isDark) Color(0xFF94A3B8) else HorizonBluePalette.SlateSubtitle
    val cardBg = if (isDark) Color(0xFF141D31) else Color.White
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE3ECFA)
    val dividerColor = if (isDark) Color.White.copy(alpha = 0.10f) else HorizonBluePalette.DividerLight

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(pageBgGradient))
                .testTag("first_time_setup_screen")
        ) {
            // Very soft faded school backdrop across top area
            Image(
                painter = painterResource(id = R.drawable.img_ecole_accueil_1796324527153),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .align(Alignment.TopCenter)
                    .alpha(if (isDark) 0.16f else 0.18f)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(*topOverlayGradient))
            )

            // Top-left sweeping sky-blue ribbons
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .align(Alignment.TopCenter)
            ) {
                val w = size.width
                val h = size.height
                val outer = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.62f, 0f)
                    cubicTo(w * 0.42f, h * 0.34f, w * 0.16f, h * 0.42f, 0f, h * 0.82f)
                    close()
                }
                drawPath(
                    path = outer,
                    brush = Brush.verticalGradient(
                        listOf(
                            HorizonBluePalette.SkySoft.copy(alpha = if (isDark) 0.24f else 0.68f),
                            HorizonBluePalette.RoyalBlueBright.copy(alpha = if (isDark) 0.16f else 0.42f)
                        )
                    )
                )
                val inner = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.38f, 0f)
                    cubicTo(w * 0.22f, h * 0.28f, w * 0.08f, h * 0.38f, 0f, h * 0.62f)
                    close()
                }
                drawPath(
                    path = inner,
                    color = HorizonBluePalette.RoyalBlueBright.copy(alpha = if (isDark) 0.28f else 0.72f)
                )
            }

            // Bottom royal-blue waves framing tagline
            HorizonBottomCornerWaves(
                height = 72.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SetupCircularBrandEmblem()

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = schoolName.ifBlank { copy.defaultSchoolTitle },
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = headingColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Vibrant Blue Pill Badge ("Configuration initiale")
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(HorizonBluePalette.RoyalBlueBright, HorizonBluePalette.RoyalBlueMid)
                                ),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 15.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = copy.badgeTitle,
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sleek 3-Step Progress Stepper
                SetupStepIndicator(
                    currentStep = currentStep,
                    labels = listOf(copy.step1Label, copy.step2Label, copy.step3Label),
                    onSelectStep = { targetStep ->
                        if (targetStep < currentStep) {
                            formError = null
                            currentStep = targetStep
                        }
                    },
                    modifier = Modifier.widthIn(max = 380.dp)
                )

                Spacer(modifier = Modifier.height(if (currentStep == 0) 10.dp else 14.dp))

                // Main Elevated Wizard Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val showDirectorCrown = currentStep == 0
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = cardBg,
                        shadowElevation = if (isDark) 0.dp else 10.dp,
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = if (showDirectorCrown) 46.dp else 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 18.dp,
                                    end = 18.dp,
                                    top = if (showDirectorCrown) 56.dp else 22.dp,
                                    bottom = 20.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Two-tone step title & subtitle
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = headingColor,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        ) {
                                            append(stepTitleStart)
                                        }
                                        withStyle(
                                            SpanStyle(
                                                color = accentBlue,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        ) {
                                            append(stepTitleAccent)
                                        }
                                    },
                                    fontSize = 23.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = stepSubtitle,
                                    color = subtitleColor,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Animated step content (3 crisp, focused windows)
                            AnimatedContent(
                                targetState = currentStep,
                                transitionSpec = {
                                    val movingForward = targetState > initialState
                                    val dirMultiplier = if (isRtl) -1 else 1
                                    val slideIn = if (movingForward) {
                                        slideInHorizontally { width -> (width / 3) * dirMultiplier }
                                    } else {
                                        slideInHorizontally { width -> -(width / 3) * dirMultiplier }
                                    }
                                    val slideOut = if (movingForward) {
                                        slideOutHorizontally { width -> -(width / 3) * dirMultiplier }
                                    } else {
                                        slideOutHorizontally { width -> (width / 3) * dirMultiplier }
                                    }
                                    (slideIn + fadeIn()).togetherWith(slideOut + fadeOut())
                                },
                                label = "setup_step_content"
                            ) { step ->
                                when (step) {
                                    0 -> SetupStepOneIdentity(
                                        setupLang = setupLang,
                                        onLanguageChange = { setupLang = it },
                                        schoolName = schoolName,
                                        onSchoolNameChange = {
                                            schoolName = it
                                            if (formError != null) formError = null
                                        },
                                        directorName = directorName,
                                        onDirectorNameChange = {
                                            directorName = it
                                            if (formError != null) formError = null
                                        },
                                        adminPin = adminPin,
                                        onAdminPinChange = {
                                            adminPin = it
                                            if (formError != null) formError = null
                                        },
                                        showPin = showPin,
                                        onToggleShowPin = { showPin = !showPin },
                                        copy = copy
                                    )

                                    1 -> SetupStepTwoSchoolDetails(
                                        setupLang = setupLang,
                                        schoolYear = schoolYear,
                                        onSchoolYearChange = {
                                            schoolYear = it
                                            if (formError != null) formError = null
                                        },
                                        selectedCycle = selectedCycle,
                                        onSelectCycle = { cycle ->
                                            schoolCycleCode = cycle.code
                                            if (cycle != SchoolCycle.PRIMAIRE) {
                                                includePreschool = false
                                            }
                                        },
                                        includePreschool = includePreschool,
                                        onIncludePreschoolChange = { includePreschool = it },
                                        fixedLevelsPreview = fixedLevelsPreview,
                                        schoolPhotoUri = initialSchoolPhotoUri,
                                        onEditSchoolPhoto = if (onUpdateSchoolPhoto != null) {
                                            { showSchoolPhotoDialog = true }
                                        } else {
                                            null
                                        },
                                        copy = copy
                                    )

                                    else -> SetupStepThreeImportAndSummary(
                                        setupLang = setupLang,
                                        schoolName = schoolName,
                                        directorName = directorName,
                                        schoolYear = schoolYear,
                                        selectedCycle = selectedCycle,
                                        levelsCount = fixedLevelsPreview.size,
                                        uploadInspection = uploadInspection,
                                        onPickFiles = { filePickerLauncher.launch(arrayOf("*/*")) },
                                        onClearUploadedFiles = onClearUploadedFiles,
                                        onOpenCsvGuide = { showCsvGuide = true },
                                        copy = copy
                                    )
                                }
                            }

                            // Form Validation Error Banner
                            AnimatedVisibility(visible = formError != null) {
                                formError?.let { err ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isDark) Color(0xFF3B1A1E) else Color(0xFFFEF2F2),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDark) Color(0xFFF87171).copy(alpha = 0.5f) else Color(0xFFFECACA)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Warning,
                                                contentDescription = null,
                                                tint = if (isDark) Color(0xFFF87171) else HorizonBluePalette.RedBadge,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = err,
                                                color = if (isDark) Color(0xFFFCA5A5) else HorizonBluePalette.RedBadge,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            // Wizard Navigation Buttons
                            Spacer(modifier = Modifier.height(2.dp))
                            if (currentStep == 0) {
                                HorizonPrimaryBluePillButton(
                                    text = copy.nextButton,
                                    onClick = goNext,
                                    enabled = !isSaving,
                                    solidArrowCircle = false,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("setup_next_button")
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isDark) Color(0xFF1E293B) else HorizonBluePalette.InputPillBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFD6E5FD)
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 52.dp)
                                            .clip(RoundedCornerShape(50))
                                            .clickable(enabled = !isSaving, onClick = goBack)
                                            .testTag("setup_back_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = copy.backButton,
                                                tint = headingColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = copy.backButton,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = headingColor,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    HorizonPrimaryBluePillButton(
                                        text = if (currentStep == 1) copy.nextButton else copy.continueButton,
                                        onClick = if (currentStep == 1) goNext else submitSetup,
                                        enabled = !isSaving,
                                        solidArrowCircle = false,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag(if (currentStep == 1) "setup_next_button" else "setup_complete_button")
                                    )
                                }
                            }

                            // Bottom hairline "Configuration locale & sécurisée" badge
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = dividerColor)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = accentBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = copy.secureFooter,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = subtitleColor
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.weight(1f), color = dividerColor)
                            }
                        }
                    }

                    // Overlapping circular Director avatar on Step 1
                    if (showDirectorCrown) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 24.dp, end = 12.dp, top = 46.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, HorizonBluePalette.RoyalBlueBright)
                                        )
                                    )
                            )
                            SetupDirectorCrownAvatar(
                                photoUri = initialDirectorPhotoUri,
                                contentDescription = directorName.ifBlank { copy.directorPlaceholder },
                                editContentDescription = directorPhotoCopyForLanguage(setupLang).editContentDescription,
                                onEditClick = if (onUpdateDirectorPhoto != null) {
                                    { showDirectorPhotoDialog = true }
                                } else null
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp, end = 24.dp, top = 46.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(HorizonBluePalette.RoyalBlueBright, Color.Transparent)
                                        )
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = copy.bottomQuote,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    color = headingColor,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(5.dp))
                HorizonGoldenSwoosh(
                    modifier = Modifier
                        .width(108.dp)
                        .height(5.dp)
                )

                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }

    if (showCsvGuide) {
        SetupCsvGuideBottomSheet(
            setupLang = setupLang,
            layoutDir = layoutDir,
            copy = copy,
            onDownloadTemplate = {
                val fileName = if (setupLang == "AR") "modele_eleves_ar.csv" else "modele_eleves.csv"
                csvTemplateLauncher.launch(fileName)
            },
            onDismiss = { showCsvGuide = false }
        )
    }

    if (showDirectorPhotoDialog && onUpdateDirectorPhoto != null && onResetDirectorPhoto != null) {
        DirectorPhotoEditDialog(
            currentPhotoUri = initialDirectorPhotoUri,
            directorName = directorName,
            languageCode = setupLang,
            onPickPhotoUri = onUpdateDirectorPhoto,
            onResetToDefault = onResetDirectorPhoto,
            onDismiss = { showDirectorPhotoDialog = false }
        )
    }

    if (showSchoolPhotoDialog && onUpdateSchoolPhoto != null && onResetSchoolPhoto != null) {
        SchoolPhotoEditDialog(
            currentPhotoUri = initialSchoolPhotoUri,
            schoolName = schoolName.ifBlank { copy.defaultSchoolTitle },
            languageCode = setupLang,
            onPickPhotoUri = { uri ->
                onUpdateSchoolPhoto(uri)
                showSchoolPhotoDialog = false
            },
            onResetToDefault = {
                onResetSchoolPhoto()
                showSchoolPhotoDialog = false
            },
            onDismiss = { showSchoolPhotoDialog = false }
        )
    }
}

@Composable
private fun SetupCircularBrandEmblem() {
    val isDark = LocalIsAppDarkTheme.current
    Box(
        modifier = Modifier.size(86.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            drawCircle(
                color = HorizonBluePalette.RoyalBlueBright.copy(alpha = if (isDark) 0.22f else 0.14f),
                radius = size.minDimension * 0.49f,
                center = c
            )
            drawCircle(
                color = if (isDark) Color(0xFF141D31) else Color.White,
                radius = size.minDimension * 0.44f,
                center = c
            )
            drawCircle(
                color = HorizonBluePalette.RoyalBlueBright.copy(alpha = if (isDark) 0.42f else 0.25f),
                radius = size.minDimension * 0.44f,
                center = c,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
        Box(
            modifier = Modifier
                .size(62.dp)
                .shadow(10.dp, CircleShape, ambientColor = HorizonBluePalette.RoyalBlueDeep.copy(alpha = 0.45f))
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF008CFF), Color(0xFF003299))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize(0.68f)) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val diamond = Path().apply {
                    moveTo(cx, h * 0.20f)
                    lineTo(w * 0.92f, h * 0.40f)
                    lineTo(cx, h * 0.60f)
                    lineTo(w * 0.08f, h * 0.40f)
                    close()
                }
                drawPath(diamond, color = Color.White)
                val base = Path().apply {
                    moveTo(w * 0.26f, h * 0.52f)
                    lineTo(w * 0.26f, h * 0.69f)
                    cubicTo(w * 0.34f, h * 0.80f, w * 0.66f, h * 0.80f, w * 0.74f, h * 0.69f)
                    lineTo(w * 0.74f, h * 0.52f)
                    lineTo(cx, h * 0.63f)
                    close()
                }
                drawPath(base, color = Color(0xFFE6EEFF))
                drawLine(
                    color = HorizonBluePalette.GoldStart,
                    start = Offset(w * 0.85f, h * 0.43f),
                    end = Offset(w * 0.85f, h * 0.68f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = HorizonBluePalette.GoldEnd,
                    radius = w * 0.065f,
                    center = Offset(w * 0.85f, h * 0.71f)
                )
            }
        }
    }
}

@Composable
private fun SetupDirectorCrownAvatar(
    photoUri: String = "",
    contentDescription: String = "",
    editContentDescription: String = "",
    onEditClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsAppDarkTheme.current
    val ringBg = if (isDark) Color(0xFF141D31) else Color.White
    Box(
        modifier = modifier.size(96.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .shadow(
                    if (isDark) 0.dp else 10.dp,
                    CircleShape,
                    ambientColor = HorizonBluePalette.RoyalBlueMid.copy(alpha = 0.28f)
                )
                .clip(CircleShape)
                .background(ringBg)
                .padding(4.dp)
                .then(
                    if (onEditClick != null) {
                        Modifier
                            .testTag("setup_director_avatar_button")
                            .clickable { onEditClick() }
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            DirectorAvatar(
                photoUri = photoUri,
                contentDescription = contentDescription,
                size = 84.dp,
                borderColor = if (isDark) Color(0xFF60A5FA).copy(alpha = 0.45f) else HorizonBluePalette.RoyalBlueMid.copy(alpha = 0.25f),
                borderWidth = 1.5.dp
            )
        }
        if (onEditClick != null) {
            Surface(
                shape = CircleShape,
                color = if (isDark) Color(0xFF2563EB) else HorizonBluePalette.RoyalBlueMid,
                border = BorderStroke(2.dp, ringBg),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .minimumInteractiveComponentSize()
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable { onEditClick() }
                    .testTag("setup_director_photo_edit_badge")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = editContentDescription,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
