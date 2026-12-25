package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HorizonBluePalette
import com.example.ui.components.HorizonGoldenSwoosh
import com.example.ui.components.HorizonGraduationSquircleIcon
import com.example.ui.i18n.LocalHorizonStrings
import kotlinx.coroutines.launch

/**
 * Animated splash / welcome screen shown directly on subsequent launches once
 * the user has already activated and configured the app. Automatically gives
 * way to SpaceHubScreen once loading completes.
 */
@Composable
fun AppLaunchSplashScreen(
    schoolName: String,
    currentLanguage: String,
    modifier: Modifier = Modifier
) {
    val strings = LocalHorizonStrings.current
    val isDarkTheme = MaterialTheme.colorScheme.background.red < 0.2f
    val normalizedLang = currentLanguage.uppercase()

    val loadingLabel = when (normalizedLang) {
        "AR" -> "جاري تحميل المؤسسة..."
        "EN" -> "Loading your school..."
        else -> "Chargement en cours..."
    }

    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(18f) }

    LaunchedEffect(Unit) {
        launch {
            titleAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, delayMillis = 160, easing = FastOutSlowInEasing)
            )
        }
        launch {
            titleOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 620, delayMillis = 160, easing = FastOutSlowInEasing)
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "splashLoader")
    val shimmerOffset by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = EaseInOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "splashShimmer"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splashGlow"
    )

    val bgColor = if (isDarkTheme) Color(0xFF0A1224) else Color.White
    val titleColor = if (isDarkTheme) Color.White else HorizonBluePalette.DeepNavy
    val subtitleColor = if (isDarkTheme) Color(0xFFCBD5E1) else HorizonBluePalette.SlateSubtitle

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .testTag("app_launch_splash_screen")
    ) {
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
                    .background(Color(0xFF0A1224).copy(alpha = 0.85f))
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val isWide = maxWidth >= 600.dp
            val iconSize = if (isWide) 168.dp else 144.dp

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Spacer(modifier = Modifier.weight(1.1f))

                // Soft glowing halo behind the animated app icon
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(iconSize + 92.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        HorizonBluePalette.RoyalBlueBright.copy(alpha = glowPulse),
                                        HorizonBluePalette.SkySoft.copy(alpha = glowPulse * 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    HorizonGraduationSquircleIcon(
                        iconSize = iconSize,
                        showGoldenOrbit = true,
                        showConcentricRings = true,
                        animateHero = true,
                        modifier = Modifier.testTag("splash_app_icon")
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = titleAlpha.value
                        translationY = titleOffsetY.value.dp.toPx()
                    }
                ) {
                    val displaySchoolName = schoolName.ifBlank { strings.appName }
                    val splashTitleFontSize = when {
                        displaySchoolName.length > 42 -> if (isWide) 24.sp else 21.sp
                        displaySchoolName.length > 28 -> if (isWide) 28.sp else 24.sp
                        displaySchoolName.length > 16 -> if (isWide) 34.sp else 28.sp
                        else -> if (isWide) 42.sp else 36.sp
                    }
                    val splashTitleLineHeight = when {
                        displaySchoolName.length > 42 -> if (isWide) 31.sp else 27.sp
                        displaySchoolName.length > 28 -> if (isWide) 35.sp else 31.sp
                        displaySchoolName.length > 16 -> if (isWide) 41.sp else 35.sp
                        else -> if (isWide) 48.sp else 42.sp
                    }
                    Text(
                        text = displaySchoolName,
                        fontSize = splashTitleFontSize,
                        lineHeight = splashTitleLineHeight,
                        fontWeight = FontWeight.ExtraBold,
                        color = titleColor,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        maxLines = 4,
                        letterSpacing = if (displaySchoolName.length > 20) (-0.3).sp else (-0.6).sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizonGoldenSwoosh(
                        modifier = Modifier
                            .width(136.dp)
                            .height(8.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Sleek animated progress bar + subtle localized loading caption
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .padding(bottom = 22.dp)
                        .graphicsLayer { alpha = titleAlpha.value }
                ) {
                    val trackBg = if (isDarkTheme) {
                        Color.White.copy(alpha = 0.14f)
                    } else {
                        HorizonBluePalette.RoyalBlueMid.copy(alpha = 0.12f)
                    }
                    Box(
                        modifier = Modifier
                            .width(164.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(trackBg)
                    ) {
                        val indicatorWidth = 0.38f
                        val barStartDp = 164.dp * shimmerOffset
                        Box(
                            modifier = Modifier
                                .padding(start = barStartDp.coerceIn(0.dp, 164.dp * (1f - indicatorWidth)))
                                .width(164.dp * indicatorWidth)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            HorizonBluePalette.RoyalBlueBright,
                                            HorizonBluePalette.RoyalBlueMid,
                                            HorizonBluePalette.GoldStart
                                        )
                                    )
                                )
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SplashAnimatedDot(delayMs = 0, color = HorizonBluePalette.RoyalBlueMid)
                        SplashAnimatedDot(delayMs = 180, color = HorizonBluePalette.RoyalBlueBright)
                        SplashAnimatedDot(delayMs = 360, color = HorizonBluePalette.GoldEnd)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = loadingLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = subtitleColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SplashAnimatedDot(
    delayMs: Int,
    color: Color
) {
    val infinite = rememberInfiniteTransition(label = "splashDot_$delayMs")
    val alpha by infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, delayMillis = delayMs, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha_$delayMs"
    )
    Box(
        modifier = Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}
