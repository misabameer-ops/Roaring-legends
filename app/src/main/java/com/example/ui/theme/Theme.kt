package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class WorldPulseColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val cardBorder: Color,
    val cardBorderSubtle: Color,
    val isDark: Boolean,
)

private val DarkWorldColors = WorldPulseColors(
    success = ResolutionTealBright,
    successContainer = ResolutionTealSoft,
    warning = SignalAmberBright,
    warningContainer = SignalAmberSoft,
    danger = CrisisCoralBright,
    dangerContainer = CrisisCoralSoft,
    info = BriefingSky,
    infoContainer = BriefingSkySoft,
    cardBorder = SlateBorder,
    cardBorderSubtle = SlateBorderSubtle,
    isDark = true,
)

private val LightWorldColors = WorldPulseColors(
    success = ResolutionTealDark,
    successContainer = Color(0xFFCCFBF1),
    warning = SignalAmberDark,
    warningContainer = Color(0xFFFEF3C7),
    danger = CrisisCoralDark,
    dangerContainer = Color(0xFFFEE2E2),
    info = BriefingSkyDark,
    infoContainer = Color(0xFFE0F2FE),
    cardBorder = NewsprintBorder,
    cardBorderSubtle = Color(0xFFE5E0D5),
    isDark = false,
)

val LocalWorldPulseColors = staticCompositionLocalOf { DarkWorldColors }

private val DarkColorScheme = darkColorScheme(
    primary = SignalAmber,
    onPrimary = Color(0xFF1A1200),
    primaryContainer = SignalAmberSoft,
    onPrimaryContainer = SignalAmberBright,
    secondary = ResolutionTeal,
    onSecondary = Color(0xFF02201E),
    secondaryContainer = ResolutionTealSoft,
    onSecondaryContainer = ResolutionTealBright,
    tertiary = BriefingSky,
    onTertiary = Color(0xFF031926),
    tertiaryContainer = BriefingSkySoft,
    onTertiaryContainer = Color(0xFF7DD3FC),
    background = ObsidianBg,
    onBackground = ParchmentWhite,
    surface = SlateSurface,
    onSurface = ParchmentWhite,
    surfaceVariant = SlateSurfaceHigh,
    onSurfaceVariant = SteelMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceHigh,
    surfaceContainerHigh = SlateSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2B3C54),
    outline = SlateBorder,
    outlineVariant = SlateBorderSubtle,
    error = CrisisCoral,
    onError = Color(0xFFFFFFFF),
    errorContainer = CrisisCoralSoft,
    onErrorContainer = CrisisCoralBright,
)

private val LightColorScheme = lightColorScheme(
    primary = SignalAmberDark,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF451A03),
    secondary = ResolutionTealDark,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = BriefingSkyDark,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0C4A6E),
    background = NewsprintBg,
    onBackground = InkPrimary,
    surface = NewsprintSurface,
    onSurface = InkPrimary,
    surfaceVariant = NewsprintSurfaceHigh,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF9F5),
    surfaceContainer = NewsprintSurfaceHigh,
    surfaceContainerHigh = Color(0xFFE4E0D6),
    surfaceContainerHighest = Color(0xFFDAD5C9),
    outline = NewsprintBorder,
    outlineVariant = Color(0xFFE5E0D5),
    error = CrisisCoralDark,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val worldColors = if (darkTheme) DarkWorldColors else LightWorldColors

    CompositionLocalProvider(LocalWorldPulseColors provides worldColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
