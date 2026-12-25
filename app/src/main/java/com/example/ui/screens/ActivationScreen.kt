package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.components.ltrInputTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import com.example.licensing.ActivationOutcome
import com.example.licensing.AimedCodeConstants
import com.example.licensing.LicenseFailureReason
import com.example.licensing.LicenseStatus
import com.example.ui.components.HorizonBluePalette
import com.example.ui.components.HorizonBoltIcon
import com.example.ui.components.HorizonBottomCornerWaves
import com.example.ui.components.HorizonGraduationSquircleIcon
import com.example.ui.components.HorizonPrimaryBluePillButton
import com.example.ui.i18n.HorizonStrings
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.theme.ErrorRedBgSoft
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.ResponsiveModalDialog
import com.example.ui.theme.adaptiveRedBg
import com.example.ui.theme.adaptiveRedFg

@Composable
fun ActivationScreen(
    licenseStatus: LicenseStatus,
    currentLanguage: String,
    onSelectLanguage: (String) -> Unit,
    onSubmitActivationCode: (String) -> ActivationOutcome,
    onQuickAccess: () -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val context = LocalContext.current
    val isDarkTheme = MaterialTheme.colorScheme.background.red < 0.2f
    val lang = currentLanguage.uppercase()

    var activationErrorMessage by remember { mutableStateOf<String?>(null) }
    var activationCodeInput by remember { mutableStateOf("") }
    var errorShakeTrigger by remember { mutableStateOf(0) }

    // Staggered entrance animations for the authentication screen
    val headerProgress = remember { Animatable(0f) }
    val titleProgress = remember { Animatable(0f) }
    val devCardProgress = remember { Animatable(0f) }
    val formProgress = remember { Animatable(0f) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            headerProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(100)
            titleProgress.animateTo(1f, tween(460, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            devCardProgress.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            delay(280)
            formProgress.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(errorShakeTrigger) {
        if (errorShakeTrigger > 0) {
            listOf(-11f, 11f, -8f, 8f, -4f, 4f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(45, easing = LinearEasing))
            }
        }
    }

    val ambientTransition = rememberInfiniteTransition(label = "activationAmbient")
    val ambientDrift by ambientTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgCircleDrift"
    )
    val badgePulse by ambientTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lockBadgePulse"
    )
    val nameShimmer by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "developerNameShimmer"
    )

    LaunchedEffect(licenseStatus) {
        val unlicensed = licenseStatus as? LicenseStatus.Unlicensed
        if (unlicensed != null &&
            unlicensed.reason != LicenseFailureReason.MISSING_LICENSE &&
            activationErrorMessage == null
        ) {
            activationErrorMessage = mapFailureReasonToMessage(unlicensed.reason, strings)
        }
    }

    val secureAccessSubtitle = when (lang) {
        "AR" -> "وصول آمن"
        "EN" -> "Secure Access"
        else -> "Accès sécurisé"
    }
    val verifyButtonText = when (lang) {
        "AR" -> "تحقق"
        "EN" -> "Verify"
        else -> "Vérifier"
    }
    val quickAccessLabel = when (lang) {
        "AR" -> "دخول سريع"
        "EN" -> "Quick Access"
        else -> "Accès rapide"
    }
    val orLabel = when (lang) {
        "AR" -> "أو"
        "EN" -> "or"
        else -> "ou"
    }
    val codePlaceholder = when (lang) {
        "AR" -> "أدخل الرمز..."
        "EN" -> "Enter code..."
        else -> "Saisir le code..."
    }

    val bgTop = if (isDarkTheme) Color(0xFF0A1224) else HorizonBluePalette.IceBgTop
    val bgBottom = if (isDarkTheme) Color(0xFF0F1A33) else Color.White
    val titleColor = if (isDarkTheme) Color.White else HorizonBluePalette.DeepNavy
    val mutedColor = if (isDarkTheme) Color(0xFFCBD5E1) else HorizonBluePalette.SlateSubtitle
    val cardBg = if (isDarkTheme) Color(0xFF15223E) else Color.White
    val dividerColor = if (isDarkTheme) Color.White.copy(alpha = 0.12f) else HorizonBluePalette.DividerLight

    val emptyCodeMessage = when (lang) {
        "AR" -> "يرجى إدخال رمز التفعيل"
        "EN" -> "Please enter an activation code"
        else -> "Veuillez saisir un code d'activation"
    }

    val submitCode: () -> Unit = {
        val trimmed = activationCodeInput.trim()
        if (trimmed.isEmpty()) {
            activationErrorMessage = emptyCodeMessage
            errorShakeTrigger++
        } else {
            when (val outcome = onSubmitActivationCode(trimmed)) {
                is ActivationOutcome.Success -> activationErrorMessage = null
                is ActivationOutcome.Failure -> {
                    activationErrorMessage = mapFailureReasonToMessage(outcome.reason, strings)
                    errorShakeTrigger++
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .testTag("activation_screen")
    ) {
        // Subtle soft curved background shapes matching Screen 2
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = HorizonBluePalette.SkyMist.copy(alpha = if (isDarkTheme) 0.08f else 0.72f),
                radius = w * 0.42f,
                center = Offset(w * 0.12f, h * 0.04f + ambientDrift * 1.4f)
            )
            drawCircle(
                color = HorizonBluePalette.SkyMist.copy(alpha = if (isDarkTheme) 0.06f else 0.55f),
                radius = w * 0.30f,
                center = Offset(w * 0.94f, h * 0.24f - ambientDrift * 1.8f)
            )
            val subtleWave = Path().apply {
                moveTo(0f, h * 0.16f)
                cubicTo(w * 0.28f, h * 0.22f, w * 0.65f, h * 0.10f, w, h * 0.19f)
                lineTo(w, 0f)
                lineTo(0f, 0f)
                close()
            }
            drawPath(
                path = subtleWave,
                color = HorizonBluePalette.SkySoft.copy(alpha = if (isDarkTheme) 0.05f else 0.14f)
            )
        }

        // Bottom layered blue corner waves
        HorizonBottomCornerWaves(
            height = 78.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val isCompact = maxWidth < 560.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isCompact) 20.dp else 32.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Row: Circular Back button (left) + Lock Aimed Code (right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .graphicsLayer {
                            alpha = headerProgress.value
                            translationY = (1f - headerProgress.value) * -14.dp.toPx()
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = cardBg,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, dividerColor),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("activation_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.licenseBackToOptionsButton,
                                tint = HorizonBluePalette.RoyalBlueMid,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = HorizonBluePalette.RoyalBlueMid,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer {
                                    scaleX = badgePulse
                                    scaleY = badgePulse
                                }
                        )
                        Text(
                            text = "Aimed Code",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = titleColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Centered Squircle Icon inside Concentric Rings + Title + Subtitle
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizonGraduationSquircleIcon(
                        iconSize = if (isCompact) 96.dp else 108.dp,
                        showConcentricRings = true,
                        animateHero = true
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.graphicsLayer {
                            alpha = titleProgress.value
                            translationY = (1f - titleProgress.value) * 16.dp.toPx()
                        }
                    ) {
                        Text(
                            text = strings.appName,
                            fontSize = if (isCompact) 36.sp else 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            letterSpacing = (-0.6).sp
                        )
                        Text(
                            text = secureAccessSubtitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = mutedColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Main Activation Form Container (Developer Card + Field + Verify + ou + Quick Access)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Developer Info Card with dynamic rotating luminous border
                    AnimatedGlowingDeveloperCard(
                        cardBg = cardBg,
                        dividerColor = dividerColor,
                        isDarkTheme = isDarkTheme,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = devCardProgress.value
                                val s = 0.94f + 0.06f * devCardProgress.value
                                scaleX = s
                                scaleY = s
                                translationY = (1f - devCardProgress.value) * 22.dp.toPx()
                            }
                    ) {
                        val (devLabelRaw, devNameRaw) = splitLabelValuePair(strings.licenseDeveloperLabel)
                        val (phoneLabelRaw, phoneValueRaw) = splitLabelValuePair(strings.licenseDeveloperPhoneLabel)
                        val isArabicLang = lang == "AR"
                        val devMicroLabel = if (isArabicLang) devLabelRaw else devLabelRaw.uppercase()
                        val phoneMicroLabel = if (isArabicLang) phoneLabelRaw else phoneLabelRaw.uppercase()
                        val displayPhone = remember(phoneValueRaw) { formatPhoneForDisplay(phoneValueRaw) }
                        val callChipText = when (lang) {
                            "AR" -> "اتصال"
                            "EN" -> "Call"
                            else -> "Appeler"
                        }
                        val shimmerStart = nameShimmer * 220f
                        val nameBrush = if (isDarkTheme) {
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White,
                                    HorizonBluePalette.SkySoft,
                                    HorizonBluePalette.GoldStart,
                                    Color.White
                                ),
                                start = Offset(shimmerStart - 120f, 0f),
                                end = Offset(shimmerStart + 360f, 40f)
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    HorizonBluePalette.DeepNavy,
                                    HorizonBluePalette.RoyalBlueMid,
                                    HorizonBluePalette.RoyalBlueBright,
                                    HorizonBluePalette.DeepNavy
                                ),
                                start = Offset(shimmerStart - 120f, 0f),
                                end = Offset(shimmerStart + 360f, 40f)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            // Row 1: Editorial Developer Signature (Playfair Display + Shimmer Gradient)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = if (isDarkTheme) {
                                                    listOf(
                                                        HorizonBluePalette.RoyalBlueMid.copy(alpha = 0.35f),
                                                        HorizonBluePalette.RoyalBlueBright.copy(alpha = 0.18f)
                                                    )
                                                } else {
                                                    listOf(
                                                        HorizonBluePalette.SkyMist,
                                                        HorizonBluePalette.RoyalBlueBright.copy(alpha = 0.16f)
                                                    )
                                                }
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = if (isDarkTheme) HorizonBluePalette.SkySoft else HorizonBluePalette.RoyalBlueMid,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    if (devMicroLabel.isNotEmpty()) {
                                        Text(
                                            text = devMicroLabel,
                                            fontFamily = PlusJakartaSansFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = if (isArabicLang) 0.sp else 1.8.sp,
                                            color = if (isDarkTheme) HorizonBluePalette.SkySoft.copy(alpha = 0.85f)
                                            else HorizonBluePalette.RoyalBlueMid.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = devNameRaw,
                                        style = TextStyle(
                                            fontFamily = PlayfairDisplayFamily,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.3.sp,
                                            brush = nameBrush
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = dividerColor.copy(alpha = 0.75f),
                                modifier = Modifier.padding(start = 52.dp, top = 6.dp, bottom = 4.dp)
                            )

                            // Row 2: Crisp Tabular Monospace Phone Contact (JetBrains Mono) + Call Pill
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("call_developer_button")
                                    .clickable {
                                        val dialIntent = Intent(
                                            Intent.ACTION_DIAL,
                                            Uri.parse("tel:${AimedCodeConstants.DEVELOPER_PHONE}")
                                        )
                                        runCatching { context.startActivity(dialIntent) }
                                    }
                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = if (isDarkTheme) {
                                                    listOf(
                                                        HorizonBluePalette.GoldStart.copy(alpha = 0.28f),
                                                        HorizonBluePalette.GoldEnd.copy(alpha = 0.16f)
                                                    )
                                                } else {
                                                    listOf(
                                                        HorizonBluePalette.GoldStart.copy(alpha = 0.32f),
                                                        HorizonBluePalette.GoldEnd.copy(alpha = 0.18f)
                                                    )
                                                }
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = strings.licenseCallDeveloperButton,
                                        tint = if (isDarkTheme) HorizonBluePalette.GoldStart else HorizonBluePalette.AmberBolt,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    if (phoneMicroLabel.isNotEmpty()) {
                                        Text(
                                            text = phoneMicroLabel,
                                            fontFamily = PlusJakartaSansFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = if (isArabicLang) 0.sp else 1.8.sp,
                                            color = if (isDarkTheme) HorizonBluePalette.GoldStart.copy(alpha = 0.9f)
                                            else HorizonBluePalette.AmberBolt,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = displayPhone,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.1.sp,
                                            color = titleColor,
                                            style = TextStyle(
                                                textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Left
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isDarkTheme) {
                                        HorizonBluePalette.GoldStart.copy(alpha = 0.16f)
                                    } else {
                                        HorizonBluePalette.GoldStart.copy(alpha = 0.22f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (isDarkTheme) HorizonBluePalette.GoldStart.copy(alpha = 0.45f)
                                        else HorizonBluePalette.GoldEnd.copy(alpha = 0.45f)
                                    )
                                ) {
                                    Text(
                                        text = callChipText,
                                        fontFamily = PlusJakartaSansFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkTheme) HorizonBluePalette.GoldStart else Color(0xFFB45309),
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Activation Code Section (label + soft pill input + verify pill)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.graphicsLayer {
                            alpha = formProgress.value
                            translationY = (1f - formProgress.value) * 20.dp.toPx()
                            translationX = shakeOffset.value.dp.toPx()
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = HorizonBluePalette.RoyalBlueMid,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = strings.licenseCodeInputLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = mutedColor
                            )
                        }

                        ActivationCodePillField(
                            value = activationCodeInput,
                            placeholder = codePlaceholder,
                            errorMessage = activationErrorMessage,
                            isDarkTheme = isDarkTheme,
                            onValueChange = {
                                activationCodeInput = it
                                if (activationErrorMessage != null) activationErrorMessage = null
                            },
                            onSubmit = submitCode
                        )
                    }

                    // Verify button (always vibrant royal-blue gradient matching mockup)
                    HorizonPrimaryBluePillButton(
                        text = verifyButtonText,
                        onClick = submitCode,
                        enabled = true,
                        solidArrowCircle = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = formProgress.value
                                translationY = (1f - formProgress.value) * 24.dp.toPx()
                            }
                            .testTag("submit_activation_code_button")
                    )

                    // Minimal "ou" divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = dividerColor)
                        Text(
                            text = orLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = HorizonBluePalette.MutedLabel
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = dividerColor)
                    }

                    // Outlined Quick Access Pill Button (white fill matching mockup)
                    OutlinedButton(
                        onClick = onQuickAccess,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isDarkTheme) cardBg else Color.White
                        ),
                        border = BorderStroke(1.6.dp, HorizonBluePalette.RoyalBlueMid),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .graphicsLayer {
                                alpha = formProgress.value
                                translationY = (1f - formProgress.value) * 28.dp.toPx()
                            }
                            .testTag("quick_access_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                HorizonBoltIcon(
                                    tint = HorizonBluePalette.RoyalBlueMid,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = quickAccessLabel,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HorizonBluePalette.RoyalBlueMid
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = HorizonBluePalette.RoyalBlueMid,
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.CenterEnd)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(78.dp))
            }
        }
    }
}

@Composable
private fun AnimatedGlowingDeveloperCard(
    cardBg: Color,
    dividerColor: Color,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "devCardLuminousBorder")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "borderBeamAngle"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "borderGlowPulse"
    )

    val outerShape = RoundedCornerShape(22.dp)
    val innerShape = RoundedCornerShape(19.5.dp)

    val baseStroke = if (isDarkTheme) Color.White.copy(alpha = 0.14f) else dividerColor.copy(alpha = 0.7f)
    val beamColors = remember(baseStroke, isDarkTheme) {
        listOf(
            baseStroke,
            HorizonBluePalette.RoyalBlueMid.copy(alpha = 0.45f),
            HorizonBluePalette.RoyalBlueBright,
            HorizonBluePalette.SkySoft,
            Color.White,
            HorizonBluePalette.GoldStart,
            HorizonBluePalette.GoldEnd.copy(alpha = 0.85f),
            baseStroke,
            HorizonBluePalette.PurpleAccent.copy(alpha = 0.35f),
            HorizonBluePalette.RoyalBlueBright.copy(alpha = 0.90f),
            if (isDarkTheme) Color(0xFFE0F2FE) else Color.White,
            HorizonBluePalette.SkySoft.copy(alpha = 0.95f),
            HorizonBluePalette.RoyalBlueMid.copy(alpha = 0.50f),
            baseStroke
        )
    }

    // Soft outer ambient halo + crisp rotating dual-comet luminous border
    Box(
        modifier = modifier
            .shadow(
                elevation = if (isDarkTheme) 14.dp else 10.dp,
                shape = outerShape,
                ambientColor = HorizonBluePalette.RoyalBlueBright.copy(alpha = 0.45f * glowPulse),
                spotColor = HorizonBluePalette.RoyalBlueBright.copy(alpha = 0.55f * glowPulse)
            )
            .clip(outerShape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = hypot(size.width, size.height)
            // Subtle breathing soft base wash underneath the sweeping beam
            drawRect(
                color = HorizonBluePalette.RoyalBlueBright.copy(
                    alpha = (if (isDarkTheme) 0.18f else 0.12f) * glowPulse
                )
            )
            rotate(degrees = angle, pivot = center) {
                drawCircle(
                    brush = Brush.sweepGradient(colors = beamColors, center = center),
                    radius = radius,
                    center = center
                )
            }
        }
        Surface(
            shape = innerShape,
            color = cardBg,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.6.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun ActivationCodePillField(
    value: String,
    placeholder: String,
    errorMessage: String?,
    isDarkTheme: Boolean,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val pillBg = if (isDarkTheme) Color(0xFF1B2B4B) else HorizonBluePalette.InputPillBg
    val textColor = if (isDarkTheme) Color.White else HorizonBluePalette.DeepNavy
    val hintColor = if (isDarkTheme) Color(0xFF94A3B8) else HorizonBluePalette.MutedLabel
    val borderStroke = when {
        errorMessage != null -> BorderStroke(1.2.dp, ErrorRedMid)
        else -> BorderStroke(1.dp, Color.Transparent)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(50),
            color = pillBg,
            border = borderStroke,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (errorMessage != null) ErrorRedDark else HorizonBluePalette.RoyalBlueMid,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 15.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = hintColor,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            singleLine = true,
                            textStyle = ltrInputTextStyle(
                                TextStyle(
                                    color = textColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            ),
                            cursorBrush = SolidColor(HorizonBluePalette.RoyalBlueMid),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("activation_code_input")
                        )
                    }
                }
                if (value.isNotEmpty()) {
                    IconButton(
                        onClick = { onValueChange("") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeDesc,
                            tint = hintColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(12.dp))
                }
            }
        }

        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            errorMessage?.let { errMsg ->
                val errBg = adaptiveRedBg()
                val errFg = adaptiveRedFg()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = errBg,
                    border = BorderStroke(1.dp, errFg.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("activation_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = errFg,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = errMsg,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = errFg,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AimedCodeLicenseRenewDialog(
    onSubmitActivationCode: (String) -> ActivationOutcome,
    onDismiss: () -> Unit
) {
    val strings = LocalHorizonStrings.current
    val isDarkTheme = MaterialTheme.colorScheme.background.red < 0.2f
    var codeInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val submit: () -> Unit = {
        val trimmed = codeInput.trim()
        if (trimmed.isNotEmpty()) {
            when (val outcome = onSubmitActivationCode(trimmed)) {
                is ActivationOutcome.Success -> {
                    errorMessage = null
                    onDismiss()
                }
                is ActivationOutcome.Failure -> {
                    errorMessage = mapFailureReasonToMessage(outcome.reason, strings)
                }
            }
        }
    }

    ResponsiveModalDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(HorizonBluePalette.RoyalBlueMid.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = HorizonBluePalette.RoyalBlueMid,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = strings.licenseCodeSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                }
            }

            ActivationCodePillField(
                value = codeInput,
                placeholder = strings.licenseCodeInputPlaceholder,
                errorMessage = errorMessage,
                isDarkTheme = isDarkTheme,
                onValueChange = {
                    codeInput = it
                    if (errorMessage != null) errorMessage = null
                },
                onSubmit = submit
            )

            HorizonPrimaryBluePillButton(
                text = strings.validateButton,
                onClick = submit,
                enabled = codeInput.isNotBlank()
            )
        }
    }
}

fun mapFailureReasonToMessage(reason: LicenseFailureReason, strings: HorizonStrings): String =
    when (reason) {
        LicenseFailureReason.MISSING_LICENSE -> strings.licenseNotActivatedBody
        LicenseFailureReason.INVALID_FORMAT -> strings.licenseErrorInvalidFormat
        LicenseFailureReason.UNSUPPORTED_PROTOCOL -> strings.licenseErrorUnsupportedProtocol
        LicenseFailureReason.INVALID_SIGNATURE -> strings.licenseErrorInvalidSignature
        LicenseFailureReason.PACKAGE_MISMATCH -> strings.licenseErrorPackageMismatch
        LicenseFailureReason.DEVICE_MISMATCH -> strings.licenseErrorDeviceMismatch
        LicenseFailureReason.KEYSTORE_POSSESSION_FAILED -> strings.licenseErrorKeystoreFailed
        LicenseFailureReason.EXPIRED -> strings.licenseErrorExpired
        LicenseFailureReason.CLOCK_TAMPERED -> strings.licenseErrorClockTampered
        LicenseFailureReason.INVALID_ACTIVATION_CODE -> strings.licenseErrorInvalidCode
    }

private fun splitLabelValuePair(raw: String): Pair<String, String> {
    val idx = raw.indexOf(':')
    return if (idx in 1 until raw.lastIndex) {
        raw.substring(0, idx).trim() to raw.substring(idx + 1).trim()
    } else {
        "" to raw.trim()
    }
}

private fun formatPhoneForDisplay(raw: String): String {
    val clean = raw.replace("\u2066", "").replace("\u2069", "").trim()
    val digits = clean.filter { it.isDigit() }
    val formatted = if (digits.length == 10 && digits.length == clean.replace(" ", "").length) {
        digits.chunked(2).joinToString(" ")
    } else {
        clean
    }
    return "\u2066$formatted\u2069"
}
