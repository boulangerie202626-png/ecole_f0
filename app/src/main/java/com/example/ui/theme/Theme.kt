package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalIsAppDarkTheme = staticCompositionLocalOf { false }

private val HorizonLightColorScheme = lightColorScheme(
    primary = PrimaryViolet,
    onPrimary = Color.White,
    primaryContainer = SoftLavender,
    onPrimaryContainer = TextPrimaryNavy,
    secondary = PrimaryBlue,
    onSecondary = Color.White,
    secondaryContainer = KpiBlueBg,
    onSecondaryContainer = TextPrimaryNavy,
    tertiary = AcceptedGreenMid,
    onTertiary = Color.White,
    background = AppBackgroundLight,
    onBackground = TextPrimaryNavy,
    surface = CardWhite,
    onSurface = TextPrimaryNavy,
    surfaceVariant = SoftLavender,
    onSurfaceVariant = TextSecondarySlate,
    surfaceTint = PrimaryViolet,
    outline = InputOutlineLight,
    outlineVariant = SubtleBorder,
    error = ErrorRedMid,
    onError = Color.White
)

private val HorizonDarkColorScheme = darkColorScheme(
    primary = SidebarActiveStart,
    onPrimary = Color.White,
    primaryContainer = SurfaceVariantDark,
    onPrimaryContainer = TextPrimaryDark,
    secondary = CyanGlow,
    onSecondary = Color(0xFF1A1008),
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = AcceptedGreenMid,
    onTertiary = Color.White,
    background = AppBackgroundDark,
    onBackground = TextPrimaryDark,
    surface = CardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceTint = SidebarActiveStart,
    outline = InputOutlineDark,
    outlineVariant = Color(0xFF3E3028),
    error = Color(0xFFFF6B6B),
    onError = Color.White,
    errorContainer = Color(0xFF3B1A1E),
    onErrorContainer = Color(0xFFFFD0D4)
)

val HorizonShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun EcoleHorizonTheme(
    themeMode: String = "CLAIR",
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        "SOMBRE" -> true
        "SYSTEME" -> isSystemInDarkTheme()
        else -> false
    }

    CompositionLocalProvider(LocalIsAppDarkTheme provides useDark) {
        MaterialTheme(
            colorScheme = if (useDark) HorizonDarkColorScheme else HorizonLightColorScheme,
            typography = HorizonTypography,
            shapes = HorizonShapes,
            content = content
        )
    }
}

@Composable
fun adaptiveGreenBg(): Color = if (LocalIsAppDarkTheme.current) Color(0xFF143120) else AcceptedGreenBgSoft

@Composable
fun adaptiveGreenFg(): Color = if (LocalIsAppDarkTheme.current) Color(0xFF6EE7A0) else AcceptedGreenDark

@Composable
fun adaptiveOrangeBg(): Color = if (LocalIsAppDarkTheme.current) Color(0xFF3A2412) else WarningOrangeBgSoft

@Composable
fun adaptiveOrangeFg(): Color = if (LocalIsAppDarkTheme.current) Color(0xFFFFC178) else WarningOrangeDark

@Composable
fun adaptiveRedBg(): Color = if (LocalIsAppDarkTheme.current) Color(0xFF3E1C1E) else ErrorRedBgSoft

@Composable
fun adaptiveRedFg(): Color = if (LocalIsAppDarkTheme.current) Color(0xFFFF9B9B) else ErrorRedDark

@Composable
fun adaptiveLavenderBg(): Color = if (LocalIsAppDarkTheme.current) Color(0xFF281F44) else SoftLavender

@Composable
fun adaptiveVioletFg(): Color = if (LocalIsAppDarkTheme.current) Color(0xFFC4B5FD) else PrimaryViolet

@Composable
fun adaptivePrimaryText(): Color = if (LocalIsAppDarkTheme.current) TextPrimaryDark else TextPrimaryNavy

@Composable
fun adaptiveSecondaryText(): Color = if (LocalIsAppDarkTheme.current) TextSecondaryDark else TextSecondarySlate

@Composable
fun adaptiveBorder(): Color = if (LocalIsAppDarkTheme.current) Color(0xFF3E3028) else SubtleBorder

@Composable
fun adaptivePeachSoft(): Color = if (LocalIsAppDarkTheme.current) Color(0xFF3A2417) else Color(0xFFFFE7D6)

@Composable
fun adaptiveOrangeText(): Color = if (LocalIsAppDarkTheme.current) Color(0xFFFFA863) else Color(0xFFEC7A23)

