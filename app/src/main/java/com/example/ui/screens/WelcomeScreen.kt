package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HorizonBluePalette
import com.example.ui.components.HorizonBoltIcon
import com.example.ui.components.HorizonGoldenSwoosh
import com.example.ui.components.HorizonGraduationSquircleIcon
import com.example.ui.components.HorizonPrimaryBluePillButton
import com.example.ui.i18n.LocalHorizonStrings

@Composable
fun WelcomeScreen(
    schoolName: String,
    currentLanguage: String,
    onSelectLanguage: (String) -> Unit,
    onToggleTheme: (isCurrentlyDark: Boolean) -> Unit = {},
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val isDarkTheme = MaterialTheme.colorScheme.background.red < 0.2f
    val normalizedLang = currentLanguage.uppercase()
    val nextLanguage = when (normalizedLang) {
        "FR" -> "AR"
        "AR" -> "EN"
        else -> "FR"
    }
    val displayedLangLabel = when (normalizedLang) {
        "AR" -> "AR"
        "EN" -> "EN"
        else -> "FR"
    }
    val enterLabel = when (normalizedLang) {
        "AR" -> "دخول"
        "EN" -> "Enter"
        else -> "Entrer"
    }
    val taglineLabel = when (normalizedLang) {
        "AR" -> "تعلّم • انمُ • انجح"
        "EN" -> "Learn • Grow • Succeed"
        else -> "Apprendre • Grandir • Réussir"
    }
    val absencesFeatureLabel = when (normalizedLang) {
        "AR" -> "المناداة والغيابات"
        "EN" -> "Roll call & absences"
        else -> "Appel & absences"
    }
    val smsFeatureLabel = when (normalizedLang) {
        "AR" -> "تنبيهات SMS للأولياء"
        "EN" -> "Parent SMS alerts"
        else -> "Alertes SMS parents"
    }

    val bgColor = if (isDarkTheme) Color(0xFF0A1224) else Color.White
    val titleColor = if (isDarkTheme) Color.White else HorizonBluePalette.DeepNavy
    val subtitleColor = if (isDarkTheme) Color(0xFFCBD5E1) else HorizonBluePalette.SlateSubtitle
    val pillBg = if (isDarkTheme) Color(0xFF15223E) else Color.White.copy(alpha = 0.96f)
    val pillBorder = if (isDarkTheme) Color.White.copy(alpha = 0.10f) else Color(0xFFE6EDF8)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .testTag("welcome_screen")
    ) {
        // Full-bleed user-provided wave background (cropped cleanly without mockup borders)
        Image(
            painter = painterResource(id = R.drawable.bg_welcome_wave),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (isDarkTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A1224).copy(alpha = 0.84f))
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isCompact = maxWidth < 560.dp
            val screenHeight = maxHeight

            // Foreground Content: guarantees pills & CTA anchor at bottom on all screen heights
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = screenHeight)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = if (isCompact) 20.dp else 32.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                // Upper group anchored cleanly at top (controls + logo + title + tagline)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                // Top-right minimalist language & theme controls
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .testTag("welcome_lang_cycle_button")
                                .clickable { onSelectLanguage(nextLanguage) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = strings.languageLabel,
                                tint = if (isDarkTheme) HorizonBluePalette.SkySoft else HorizonBluePalette.DeepNavy,
                                modifier = Modifier.size(24.dp)
                            )
                            AnimatedContent(
                                targetState = displayedLangLabel,
                                transitionSpec = {
                                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.88f)) togetherWith
                                        (fadeOut(tween(100)) + scaleOut(targetScale = 0.88f))
                                },
                                label = "welcomeLangLabel"
                            ) { label ->
                                Text(
                                    text = label,
                                    color = titleColor,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleTheme(isDarkTheme) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("welcome_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDarkTheme) strings.themeLight else strings.themeDark,
                                tint = if (isDarkTheme) HorizonBluePalette.GoldStart else HorizonBluePalette.DeepNavy,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                // Hero Brand Mark + Title + Golden Swoosh Tagline
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizonGraduationSquircleIcon(
                        iconSize = if (isCompact) 136.dp else 154.dp,
                        showGoldenOrbit = true,
                        animateHero = true,
                        modifier = Modifier.testTag("welcome_app_icon")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val displaySchoolName = schoolName.ifBlank { strings.appName }
                    val schoolTitleFontSize = when {
                        displaySchoolName.length > 42 -> if (isCompact) 21.sp else 24.sp
                        displaySchoolName.length > 28 -> if (isCompact) 25.sp else 29.sp
                        displaySchoolName.length > 16 -> if (isCompact) 31.sp else 36.sp
                        else -> if (isCompact) 44.sp else 52.sp
                    }
                    val schoolTitleLineHeight = when {
                        displaySchoolName.length > 42 -> if (isCompact) 27.sp else 31.sp
                        displaySchoolName.length > 28 -> if (isCompact) 32.sp else 36.sp
                        displaySchoolName.length > 16 -> if (isCompact) 38.sp else 44.sp
                        else -> if (isCompact) 50.sp else 58.sp
                    }
                    Text(
                        text = displaySchoolName,
                        fontSize = schoolTitleFontSize,
                        lineHeight = schoolTitleLineHeight,
                        fontWeight = FontWeight.ExtraBold,
                        color = titleColor,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        maxLines = 4,
                        letterSpacing = if (displaySchoolName.length > 20) (-0.4).sp else (-1.0).sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = taglineLabel,
                        fontSize = if (isCompact) 18.sp else 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = subtitleColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizonGoldenSwoosh(
                        modifier = Modifier
                            .width(164.dp)
                            .height(9.dp)
                    )
                }
                }

                // Center Illustration: Open book + graduation cap with golden tassel & sparkle over the aqua wave
                val centerMotion = rememberInfiniteTransition(label = "welcomeCenterMotion")
                val bookFloatY by centerMotion.animateFloat(
                    initialValue = 3.5f,
                    targetValue = -3.5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 3000, easing = EaseInOutSine),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "bookFloatY"
                )
                val sparkleAlpha by centerMotion.animateFloat(
                    initialValue = 0.65f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1500, easing = EaseInOutSine),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "sparkleAlpha"
                )
                WelcomeBookCapIllustration(
                    isDarkTheme = isDarkTheme,
                    sparkleAlpha = sparkleAlpha,
                    modifier = Modifier
                        .size(if (isCompact) 166.dp else 190.dp)
                        .graphicsLayer { translationY = bookFloatY.dp.toPx() }
                        .padding(vertical = 2.dp)
                )

                // Lower Section: 2x2 + 1 centered floating white feature pills + vibrant blue CTA button
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        WelcomeCompactPill(
                            label = strings.welcomeFeatureFace,
                            bgColor = pillBg,
                            borderColor = pillBorder,
                            textColor = titleColor,
                            leadingIcon = {
                                HorizonBoltIcon(
                                    tint = HorizonBluePalette.AmberBolt,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("welcome_feature_face_card")
                        )
                        WelcomeCompactPill(
                            icon = Icons.Outlined.QrCodeScanner,
                            label = strings.welcomeFeatureQr,
                            accent = HorizonBluePalette.RoyalBlueMid,
                            bgColor = pillBg,
                            borderColor = pillBorder,
                            textColor = titleColor,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("welcome_feature_qr_card")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        WelcomeCompactPill(
                            icon = Icons.Rounded.EventAvailable,
                            label = absencesFeatureLabel,
                            accent = HorizonBluePalette.PurpleAccent,
                            bgColor = pillBg,
                            borderColor = pillBorder,
                            textColor = titleColor,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("welcome_feature_absences_card")
                        )
                        WelcomeCompactPill(
                            icon = Icons.Rounded.NotificationsActive,
                            label = smsFeatureLabel,
                            accent = HorizonBluePalette.RedBadge,
                            bgColor = pillBg,
                            borderColor = pillBorder,
                            textColor = titleColor,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("welcome_feature_sms_card")
                        )
                    }

                    WelcomeCompactPill(
                        icon = Icons.Rounded.VerifiedUser,
                        label = strings.welcomeFeatureLocal,
                        accent = HorizonBluePalette.GreenCheck,
                        bgColor = pillBg,
                        borderColor = pillBorder,
                        textColor = titleColor,
                        modifier = Modifier.testTag("welcome_feature_local_card")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizonPrimaryBluePillButton(
                        text = enterLabel,
                        onClick = onContinue,
                        solidArrowCircle = true,
                        buttonHeight = 64.dp,
                        labelFontSize = 21.sp,
                        arrowBadgeSize = 34.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("welcome_continue_button")
                    )
                }
                }
            }
        }
    }
}

@Composable
private fun WelcomeCompactPill(
    label: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accent: Color = Color.Unspecified,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WelcomeBookCapIllustration(
    isDarkTheme: Boolean,
    sparkleAlpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.50f

        val outlineColor = if (isDarkTheme) Color(0xFF93C5FD) else Color(0xFF3B7CE6)
        val fillSoft = if (isDarkTheme) Color(0xFF1E3A8A).copy(alpha = 0.55f) else Color(0xFFD5E9FF)
        val pageFill = if (isDarkTheme) Color(0xFF0F234A) else Color(0xFFF3F9FF)
        val capFill = if (isDarkTheme) Color(0xFF60A5FA) else Color(0xFF4D8DF0)
        val capDark = if (isDarkTheme) Color(0xFF3B82F6) else Color(0xFF3574DC)
        val goldColor = Color(0xFFF9B233)
        val orbitColor = if (isDarkTheme) Color(0xFF93C5FD).copy(alpha = 0.42f) else Color(0xFF7BB4EE).copy(alpha = 0.52f)
        val dotBlue = if (isDarkTheme) Color(0xFF60A5FA).copy(alpha = 0.6f) else Color(0xFF90C2F7).copy(alpha = 0.72f)
        val strokeW = w * 0.030f

        // Delicate tilted elliptical orbit arc behind the book
        rotate(degrees = -14f, pivot = Offset(cx, h * 0.60f)) {
            drawArc(
                color = orbitColor,
                startAngle = 12f,
                sweepAngle = 195f,
                useCenter = false,
                topLeft = Offset(w * 0.04f, h * 0.44f),
                size = androidx.compose.ui.geometry.Size(w * 0.92f, h * 0.34f),
                style = Stroke(width = w * 0.015f, cap = StrokeCap.Round)
            )
            drawArc(
                color = orbitColor.copy(alpha = orbitColor.alpha * 0.55f),
                startAngle = 225f,
                sweepAngle = 115f,
                useCenter = false,
                topLeft = Offset(w * 0.04f, h * 0.44f),
                size = androidx.compose.ui.geometry.Size(w * 0.92f, h * 0.34f),
                style = Stroke(width = w * 0.014f, cap = StrokeCap.Round)
            )
        }

        // Small decorative dots + twinkling golden 4-point sparkle
        drawCircle(color = dotBlue, radius = w * 0.024f, center = Offset(w * 0.14f, h * 0.46f))
        drawCircle(color = dotBlue.copy(alpha = 0.8f), radius = w * 0.022f, center = Offset(w * 0.89f, h * 0.63f))

        val sx = w * 0.81f
        val sy = h * 0.21f
        val sr = w * 0.068f
        val sparkle = Path().apply {
            moveTo(sx, sy - sr)
            quadraticTo(sx, sy, sx + sr * 0.85f, sy)
            quadraticTo(sx, sy, sx, sy + sr)
            quadraticTo(sx, sy, sx - sr * 0.85f, sy)
            quadraticTo(sx, sy, sx, sy - sr)
            close()
        }
        drawPath(sparkle, color = goldColor.copy(alpha = sparkleAlpha))

        // Open book outer cover
        val coverPath = Path().apply {
            moveTo(cx, h * 0.52f)
            quadraticTo(w * 0.34f, h * 0.44f, w * 0.18f, h * 0.48f)
            lineTo(w * 0.18f, h * 0.77f)
            quadraticTo(w * 0.34f, h * 0.73f, cx, h * 0.82f)
            quadraticTo(w * 0.66f, h * 0.73f, w * 0.82f, h * 0.77f)
            lineTo(w * 0.82f, h * 0.48f)
            quadraticTo(w * 0.66f, h * 0.44f, cx, h * 0.52f)
            close()
        }
        drawPath(coverPath, color = fillSoft)
        drawPath(
            coverPath,
            color = outlineColor,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Inner crisp open pages
        val leftPage = Path().apply {
            moveTo(cx, h * 0.52f)
            quadraticTo(w * 0.36f, h * 0.43f, w * 0.24f, h * 0.46f)
            lineTo(w * 0.24f, h * 0.72f)
            quadraticTo(w * 0.36f, h * 0.69f, cx, h * 0.78f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(cx, h * 0.52f)
            quadraticTo(w * 0.64f, h * 0.43f, w * 0.76f, h * 0.46f)
            lineTo(w * 0.76f, h * 0.72f)
            quadraticTo(w * 0.64f, h * 0.69f, cx, h * 0.78f)
            close()
        }
        drawPath(leftPage, color = pageFill)
        drawPath(rightPage, color = pageFill)
        drawPath(leftPage, color = outlineColor, style = Stroke(width = strokeW * 0.85f, join = StrokeJoin.Round))
        drawPath(rightPage, color = outlineColor, style = Stroke(width = strokeW * 0.85f, join = StrokeJoin.Round))

        // Center spine line
        drawLine(
            color = outlineColor,
            start = Offset(cx, h * 0.52f),
            end = Offset(cx, h * 0.79f),
            strokeWidth = strokeW * 0.8f,
            cap = StrokeCap.Round
        )

        // Graduation cap floating neatly above the open book
        val capBase = Path().apply {
            moveTo(w * 0.35f, h * 0.36f)
            lineTo(w * 0.35f, h * 0.46f)
            quadraticTo(cx, h * 0.52f, w * 0.65f, h * 0.46f)
            lineTo(w * 0.65f, h * 0.36f)
            close()
        }
        drawPath(capBase, color = capDark)
        drawPath(capBase, color = outlineColor, style = Stroke(width = strokeW * 0.7f, join = StrokeJoin.Round))

        val capDiamond = Path().apply {
            moveTo(cx, h * 0.22f)
            lineTo(w * 0.76f, h * 0.32f)
            lineTo(cx, h * 0.42f)
            lineTo(w * 0.24f, h * 0.32f)
            close()
        }
        drawPath(capDiamond, color = capFill)
        drawPath(capDiamond, color = outlineColor, style = Stroke(width = strokeW * 0.7f, join = StrokeJoin.Round))

        // Golden tassel draping cleanly down the right side
        drawLine(
            color = goldColor,
            start = Offset(cx, h * 0.32f),
            end = Offset(w * 0.69f, h * 0.35f),
            strokeWidth = w * 0.018f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = goldColor,
            start = Offset(w * 0.69f, h * 0.35f),
            end = Offset(w * 0.69f, h * 0.47f),
            strokeWidth = w * 0.022f,
            cap = StrokeCap.Round
        )
        drawCircle(color = goldColor, radius = w * 0.025f, center = Offset(w * 0.69f, h * 0.485f))
    }
}
