package com.example.ui.motion

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Lightweight Motion Design System for École Horizon.
 *
 * Tuned for consistently fast, zero-jank rendering on every Android device
 * (including entry-level phones): avoids permanent GPU graphicsLayer allocations,
 * per-card stagger delays, composed modifiers, and infinite ambient animations.
 */
object HorizonMotion {
    const val MICRO_MS = 90
    const val MICRO_FAST_MS = 80
    const val CARD_MS = 140
    const val PANEL_MS = 180
    const val COUNTER_MS = 180
    const val CHART_MS = 220
    const val STAGGER_STEP_MS = 0
    const val STAGGER_MAX_DELAY_MS = 0

    val StandardEasing = CubicBezierEasing(0.20f, 0.0f, 0.0f, 1.0f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.70f, 0.10f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.30f, 0.0f, 0.80f, 0.15f)

    fun <T> subtleSpring(stiffness: Float = Spring.StiffnessMedium) = spring<T>(
        dampingRatio = 0.90f,
        stiffness = stiffness
    )

    fun <T> quickSpring() = spring<T>(
        dampingRatio = 0.92f,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> indicatorSpring() = spring<T>(
        dampingRatio = 0.90f,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> microTween() = tween<T>(
        durationMillis = MICRO_MS,
        easing = StandardEasing
    )

    fun <T> cardTween(delayMillis: Int = 0) = tween<T>(
        durationMillis = CARD_MS,
        delayMillis = 0,
        easing = EmphasizedDecelerate
    )

    fun <T> panelTween() = tween<T>(
        durationMillis = PANEL_MS,
        easing = EmphasizedDecelerate
    )

    fun <T> panelExitTween() = tween<T>(
        durationMillis = 120,
        easing = EmphasizedAccelerate
    )

    fun staggerDelay(index: Int): Int = 0
}

val LocalReducedMotion = compositionLocalOf { false }

/**
 * Reads Android's global animator duration scale so accessibility reduced-motion
 * preferences are automatically respected across the app.
 */
fun isSystemReducedMotion(context: Context): Boolean = runCatching {
    val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1.0f
    )
    scale <= 0.01f
}.getOrDefault(false)

@Composable
fun ProvideHorizonMotion(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val reduced = remember(context) { isSystemReducedMotion(context) }
    CompositionLocalProvider(LocalReducedMotion provides reduced, content = content)
}

/**
 * Zero-overhead press modifier preserving API compatibility.
 * Native Material ripple provides crisp, lag-free touch feedback without
 * allocating a permanent graphicsLayer on every button and card.
 */
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f,
    enabled: Boolean = true
): Modifier = this

/**
 * Lightweight Material-ripple clickable modifier without heavy `composed {}`
 * or per-item `animateFloatAsState` / GPU layer overhead.
 */
fun Modifier.pressBounceClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
    boundedRipple: Boolean = true,
    onClick: () -> Unit
): Modifier = this.clickable(
    enabled = enabled,
    onClick = onClick
)

/**
 * Immediate container renderer: avoids delayed alpha=0 entrance queues and
 * extra graphicsLayer allocations so cards are readable and responsive instantly.
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    key: Any? = Unit,
    offsetYDp: Float = 14f,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        content()
    }
}

/**
 * Instant, crisp integer KPI text with zero frame-by-frame recomposition churn.
 */
@Composable
fun AnimatedCounterText(
    targetValue: Int,
    suffix: String = "",
    prefix: String = "",
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    maxLines: Int = 1,
    modifier: Modifier = Modifier
) {
    Text(
        text = "$prefix$targetValue$suffix",
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = maxLines,
        modifier = modifier
    )
}

/**
 * Notification bell that performs a quick one-shot swing only when the badge
 * count increases, with a lightweight badge visibility transition.
 */
@Composable
fun AnimatedNotificationBellIcon(
    badgeCount: Int,
    iconTint: Color,
    contentDescription: String,
    badgeColor: Color = Color(0xFFEF4444),
    badgeTextColor: Color = Color.White,
    iconSize: Dp = 21.dp,
    showNumericBadge: Boolean = true,
    badgeDotColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    val rotation = remember { Animatable(0f) }
    var previousCount by remember { mutableIntStateOf(badgeCount) }

    LaunchedEffect(badgeCount) {
        if (!reduced && badgeCount > previousCount) {
            rotation.animateTo(12f, tween(65, easing = FastOutSlowInEasing))
            rotation.animateTo(-9f, tween(70, easing = FastOutSlowInEasing))
            rotation.animateTo(0f, tween(65, easing = FastOutSlowInEasing))
        }
        previousCount = badgeCount
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Icon(
            imageVector = Icons.Rounded.Notifications,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    rotationZ = rotation.value
                    transformOrigin = TransformOrigin(0.5f, 0.14f)
                }
        )

        if (badgeCount > 0) {
            if (showNumericBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else "$badgeCount",
                        color = badgeTextColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 1.dp, end = 1.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(badgeDotColor)
                )
            }
        }
    }
}

/**
 * Lightweight top-of-screen notification banner using a single AnimatedVisibility.
 */
@Composable
fun FloatingNotificationToast(
    visible: Boolean,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    cardColor: Color,
    borderColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    onTap: () -> Unit,
    onDismissFinished: () -> Unit,
    isRtl: Boolean = false,
    autoHideMillis: Long = 3200L,
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current

    LaunchedEffect(visible, title) {
        if (visible) {
            delay(autoHideMillis)
            onDismissFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = if (reduced) fadeIn(tween(0)) else fadeIn(tween(140)) + slideInVertically(tween(160)) { -it / 2 },
        exit = if (reduced) fadeOut(tween(0)) else fadeOut(tween(120)) + slideOutVertically(tween(130)) { -it / 2 },
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = cardColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onTap)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        color = textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        color = textSecondary,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Crisp one-shot confirmation check mark for quick actions.
 */
@Composable
fun AnimatedSuccessPulse(
    visible: Boolean,
    tint: Color = Color(0xFF16A34A),
    size: Dp = 24.dp,
    contentDescription: String = "Success",
    modifier: Modifier = Modifier
) {
    val reduced = LocalReducedMotion.current
    AnimatedVisibility(
        visible = visible,
        enter = if (reduced) fadeIn(tween(0)) else fadeIn(tween(120)) + scaleIn(initialScale = 0.7f, animationSpec = tween(140)),
        exit = if (reduced) fadeOut(tween(0)) else fadeOut(tween(120)) + scaleOut(targetScale = 0.85f, animationSpec = tween(120)),
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size)
        )
    }
}

/**
 * Static crisp empty-state icon (removed continuous infinite animation to keep
 * idle CPU/GPU usage near zero).
 */
@Composable
fun BreathingEmptyStateIcon(
    icon: ImageVector,
    tint: Color,
    containerColor: Color,
    containerSize: Dp = 64.dp,
    iconSize: Dp = 32.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(containerSize)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Static lightweight loading placeholder (removed infinite shimmer animation).
 */
@Composable
fun ShimmerSkeletonCard(
    height: Dp = 68.dp,
    cornerRadius: Dp = 18.dp,
    baseColor: Color,
    highlightColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(baseColor)
    )
}
