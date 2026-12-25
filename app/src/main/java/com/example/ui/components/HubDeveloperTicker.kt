package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.licensing.AimedCodeConstants
import kotlin.math.ceil
import kotlin.math.roundToInt

private val TickerBgStart = Color(0xFF062A70)
private val TickerBgMid = Color(0xFF0A49B8)
private val TickerBgEnd = Color(0xFF062A70)
private val TickerBadgeStart = Color(0xFFFFC226)
private val TickerBadgeEnd = Color(0xFFFF7600)
private val TickerAccentGold = Color(0xFFFFE234)

/**
 * TV news-channel style continuous right-to-left scrolling marquee bar
 * displaying the developer name and phone contact along the bottom of SpaceHubScreen.
 */
@Composable
fun HubDeveloperNewsTicker(
    languageCode: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val lang = languageCode.uppercase()
    val isArabic = lang == "AR"

    val badgeLabel = when (lang) {
        "AR" -> "مطور"
        else -> "DEV"
    }
    val devPrefix = when (lang) {
        "AR" -> "تطوير:"
        "EN" -> "Developed by:"
        else -> "Développé par :"
    }
    val contactPrefix = when (lang) {
        "AR" -> "للتواصل:"
        "EN" -> "Contact:"
        else -> "Contact :"
    }
    val accessibilityLabel = "$devPrefix ${AimedCodeConstants.DEVELOPER_NAME}, $contactPrefix ${AimedCodeConstants.DEVELOPER_PHONE}"

    var segmentWidthPx by remember { mutableIntStateOf(0) }
    var viewportWidthPx by remember { mutableIntStateOf(0) }

    // Constant calm news-broadcast velocity (~46 dp/s) regardless of screen density or string length
    val speedPxPerSecond = with(density) { 46.dp.toPx() }.coerceAtLeast(60f)
    val durationMs = remember(segmentWidthPx, speedPxPerSecond) {
        if (segmentWidthPx > 0) {
            ((segmentWidthPx / speedPxPerSecond) * 1000f).roundToInt().coerceAtLeast(4500)
        } else {
            9000
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "hub_dev_ticker_transition")
    val scrollProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hub_dev_ticker_progress"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hub_dev_ticker_pulse"
    )

    val repeatCount = remember(segmentWidthPx, viewportWidthPx) {
        if (segmentWidthPx <= 0 || viewportWidthPx <= 0) 2
        else (ceil(viewportWidthPx.toFloat() / segmentWidthPx.toFloat()).toInt() + 2).coerceIn(2, 6)
    }

    // Lock bar layout to LTR so motion is strictly right-to-left in all languages (FR / EN / AR)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { contentDescription = accessibilityLabel }
                .clickable(
                    role = Role.Button,
                    onClickLabel = contactPrefix
                ) {
                    runCatching {
                        val dialIntent = Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse("tel:${AimedCodeConstants.DEVELOPER_PHONE}")
                        )
                        context.startActivity(dialIntent)
                    }
                }
                .testTag("hub_developer_ticker"),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Visible sleek news-ticker ribbon extending flush through the bottom navigation inset
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                TickerBgStart.copy(alpha = 0.90f),
                                TickerBgMid.copy(alpha = 0.86f),
                                TickerBgEnd.copy(alpha = 0.90f)
                            )
                        )
                    )
                    .navigationBarsPadding()
            ) {
                // Crisp luminous hairline top border
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.14f),
                                    Color.White.copy(alpha = 0.48f),
                                    Color.White.copy(alpha = 0.14f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Fixed broadcast anchor pill on the left edge
                    Box(
                        modifier = Modifier
                            .padding(start = 10.dp, end = 6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(TickerBadgeStart, TickerBadgeEnd)
                                )
                            )
                            .border(
                                width = 0.75.dp,
                                color = Color.White.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .alpha(pulseAlpha)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Text(
                                text = badgeLabel,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = if (isArabic) 0.sp else 0.7.sp,
                                maxLines = 1
                            )
                        }
                    }

                    // Clipped scrolling marquee lane with soft side fades
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clipToBounds()
                            .onSizeChanged { viewportWidthPx = it.width },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier
                                .wrapContentWidth(unbounded = true, align = Alignment.Start)
                                .graphicsLayer {
                                    if (segmentWidthPx > 0) {
                                        translationX = -scrollProgress * segmentWidthPx
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(repeatCount) { index ->
                                TickerSegment(
                                    devPrefix = devPrefix,
                                    contactPrefix = contactPrefix,
                                    isArabic = isArabic,
                                    modifier = if (index == 0) {
                                        Modifier.onSizeChanged { size ->
                                            if (size.width > 0 && size.width != segmentWidthPx) {
                                                segmentWidthPx = size.width
                                            }
                                        }
                                    } else {
                                        Modifier
                                    }
                                )
                            }
                        }

                        // Soft left & right edge fade masks for a polished broadcast glide
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .width(14.dp)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            TickerBgStart.copy(alpha = 0.90f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .width(20.dp)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            TickerBgEnd.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TickerSegment(
    devPrefix: String,
    contactPrefix: String,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(end = 28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Golden news separator dot
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(TickerAccentGold)
        )

        // Developer credit
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = devPrefix,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = AimedCodeConstants.DEVELOPER_NAME,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Subtle separator bar
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(12.dp)
                .background(Color.White.copy(alpha = 0.35f))
        )

        // Contact phone number (kept LTR so digits always render properly in Arabic too)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Phone,
                contentDescription = null,
                tint = TickerAccentGold,
                modifier = Modifier.size(13.dp)
            )
            CompositionLocalProvider(
                LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                Text(
                    text = contactPrefix,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 1,
                    softWrap = false
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = AimedCodeConstants.DEVELOPER_PHONE,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TickerAccentGold,
                    letterSpacing = 0.4.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Subtle separator dot + brand mark
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.45f))
        )
        Text(
            text = "AIMED CODE",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.72f),
            letterSpacing = 0.9.sp,
            maxLines = 1,
            softWrap = false
        )

        Spacer(modifier = Modifier.width(4.dp))
    }
}
