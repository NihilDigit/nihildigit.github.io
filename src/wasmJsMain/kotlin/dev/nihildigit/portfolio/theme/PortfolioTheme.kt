package dev.nihildigit.portfolio.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Material 3 Expressive palette:
// Crisp N98 cool-neutral surface / N6 dark surface so screenshots never tint,
// paired with vibrant cerulean primary and restrained sage tertiary roles.
internal val PortfolioLightColors = lightColorScheme(
    primary = Color(0xFF005F87),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCBE6FF),
    onPrimaryContainer = Color(0xFF001E30),
    inversePrimary = Color(0xFF8ECDFF),
    secondary = Color(0xFF4B6070),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCFE5F7),
    onSecondaryContainer = Color(0xFF081E2B),
    tertiary = Color(0xFF3E6652),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC1ECD3),
    onTertiaryContainer = Color(0xFF002114),
    background = Color(0xFFEAEEF4),
    onBackground = Color(0xFF16191D),
    surface = Color(0xFFEAEEF4),
    onSurface = Color(0xFF16191D),
    surfaceVariant = Color(0xFFDAE1EA),
    onSurfaceVariant = Color(0xFF47505A),
    surfaceTint = Color(0xFF005F87),
    inverseSurface = Color(0xFF2B3036),
    inverseOnSurface = Color(0xFFF0F3F7),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    outline = Color(0xFF727B85),
    outlineVariant = Color(0xFFCBD3DE),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF7F9FC),
    surfaceDim = Color(0xFFD5DDE7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F6FA),
    surfaceContainer = Color(0xFFEAEEF4),
    surfaceContainerHigh = Color(0xFFE0E6EE),
    surfaceContainerHighest = Color(0xFFD5DEE8),
)

internal val PortfolioDarkColors = darkColorScheme(
    primary = Color(0xFF8ECDFF),
    onPrimary = Color(0xFF00344E),
    primaryContainer = Color(0xFF004B6F),
    onPrimaryContainer = Color(0xFFCBE6FF),
    inversePrimary = Color(0xFF005F87),
    secondary = Color(0xFFB3C9DB),
    onSecondary = Color(0xFF1E3240),
    secondaryContainer = Color(0xFF344958),
    onSecondaryContainer = Color(0xFFCFE5F7),
    tertiary = Color(0xFFA5D0B8),
    onTertiary = Color(0xFF0E3726),
    tertiaryContainer = Color(0xFF264E3B),
    onTertiaryContainer = Color(0xFFC1ECD3),
    background = Color(0xFF0E1115),
    onBackground = Color(0xFFE6EAF0),
    surface = Color(0xFF0E1115),
    onSurface = Color(0xFFE6EAF0),
    surfaceVariant = Color(0xFF2B313A),
    onSurfaceVariant = Color(0xFF9CA5B1),
    surfaceTint = Color(0xFF8ECDFF),
    inverseSurface = Color(0xFFE6EAF0),
    inverseOnSurface = Color(0xFF1D2025),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF707985),
    outlineVariant = Color(0xFF2A3038),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF353B43),
    surfaceDim = Color(0xFF111316),
    surfaceContainerLowest = Color(0xFF0B0D10),
    surfaceContainerLow = Color(0xFF1A1F26),
    surfaceContainer = Color(0xFF20262E),
    surfaceContainerHigh = Color(0xFF282F38),
    surfaceContainerHighest = Color(0xFF323A45),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val PortfolioShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

val LocalLatinFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.SansSerif }
val LocalCjkFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.SansSerif }
val LocalMonoFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Monospace }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val CenteredLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

val TextStyle.tabular: TextStyle
    get() = copy(fontFeatureSettings = "tnum")

// Official Material 3 Expressive 30-step type scale:
// preserves canonical M3 font sizes, zeroes prose/heading tracking for CJK clarity,
// applies CJK line-height compensation, and uses SemiBold/Medium on *Emphasized.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun buildPortfolioTypography(baseFamily: FontFamily): Typography {
    fun style(
        size: Int,
        lineHeight: Int,
        weight: FontWeight = FontWeight.Normal,
        letterSpacing: Double = 0.0,
    ) = TextStyle(
        fontFamily = baseFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
        lineHeightStyle = CenteredLineHeight,
    )

    return Typography(
        displayLarge = style(57, 64),
        displayMedium = style(45, 52),
        displaySmall = style(36, 44),
        headlineLarge = style(32, 40),
        headlineMedium = style(28, 36),
        headlineSmall = style(24, 32),
        titleLarge = style(22, 28),
        titleMedium = style(16, 24, FontWeight.Medium),
        titleSmall = style(14, 22, FontWeight.Medium),
        bodyLarge = style(16, 27),
        bodyMedium = style(14, 23),
        bodySmall = style(12, 18),
        labelLarge = style(14, 20, FontWeight.Medium),
        labelMedium = style(12, 16, FontWeight.Medium, letterSpacing = 0.1),
        labelSmall = style(11, 16, FontWeight.Medium, letterSpacing = 0.1),

        displayLargeEmphasized = style(57, 64, FontWeight.SemiBold),
        displayMediumEmphasized = style(45, 52, FontWeight.SemiBold),
        displaySmallEmphasized = style(36, 44, FontWeight.SemiBold),
        headlineLargeEmphasized = style(32, 40, FontWeight.SemiBold),
        headlineMediumEmphasized = style(28, 36, FontWeight.SemiBold),
        headlineSmallEmphasized = style(24, 32, FontWeight.SemiBold),
        titleLargeEmphasized = style(22, 28, FontWeight.SemiBold),
        titleMediumEmphasized = style(16, 24, FontWeight.SemiBold),
        titleSmallEmphasized = style(14, 22, FontWeight.SemiBold),
        bodyLargeEmphasized = style(16, 27, FontWeight.Medium),
        bodyMediumEmphasized = style(14, 23, FontWeight.Medium),
        bodySmallEmphasized = style(12, 18, FontWeight.Medium),
        labelLargeEmphasized = style(14, 20, FontWeight.SemiBold),
        labelMediumEmphasized = style(12, 16, FontWeight.SemiBold, letterSpacing = 0.1),
        labelSmallEmphasized = style(11, 16, FontWeight.SemiBold, letterSpacing = 0.1),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PortfolioTheme(
    darkTheme: Boolean,
    reducedMotion: Boolean,
    latinFamily: FontFamily,
    cjkFamily: FontFamily,
    monoFamily: FontFamily,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PortfolioDarkColors else PortfolioLightColors
    val motionScheme = if (reducedMotion) MotionScheme.standard() else MotionScheme.expressive()
    val typography = remember(cjkFamily) { buildPortfolioTypography(cjkFamily) }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = motionScheme,
        shapes = PortfolioShapes,
        typography = typography,
    ) {
        CompositionLocalProvider(
            LocalLatinFontFamily provides latinFamily,
            LocalCjkFontFamily provides cjkFamily,
            LocalMonoFontFamily provides monoFamily,
            LocalIsDarkTheme provides darkTheme,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                content = content,
            )
        }
    }
}
