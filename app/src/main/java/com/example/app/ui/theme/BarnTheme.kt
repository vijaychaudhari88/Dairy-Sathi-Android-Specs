package com.example.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Barn lighting modes designed for outdoor glare and pre-dawn milking.
 */
enum class BarnThemeMode {
    SUNLIGHT_FLAT,
    NIGHT_VISION_4AM,
}

@Immutable
data class BarnTokens(
    val borderColor: Color,
    val borderWidth: Dp = 2.dp,
    val minTouchTarget: Dp = 60.dp,
    val zeroElevation: Dp = 0.dp,
)

val LocalBarnTokens = staticCompositionLocalOf {
    BarnTokens(borderColor = Color.Black)
}

/**
 * High-contrast (>= 7:1) Sunlight Flat palette with zero shadows and solid borders.
 */
private val SunlightFlatColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF0B4F24),        // Deep barn green on white (> 9.5:1)
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3F2E8),
    onPrimaryContainer = Color(0xFF00210B),
    secondary = Color(0xFF143642),      // Deep slate blue on white (> 12:1)
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE1EDF2),
    onSecondaryContainer = Color(0xFF061B23),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),   // 21:1 contrast
    surface = Color(0xFFF6F8F6),
    onSurface = Color(0xFF000000),      // > 19:1 contrast
    surfaceVariant = Color(0xFFEAEFEA),
    onSurfaceVariant = Color(0xFF1A1F1B),
    outline = Color(0xFF000000),
    error = Color(0xFF8C0000),
    onError = Color(0xFFFFFFFF),
)

/**
 * Low-glare 4:00 AM Night Vision dark palette for pre-dawn milking.
 */
private val NightVision4AmColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFD99B26),        // Warm low-glare amber
    onPrimary = Color(0xFF120D02),
    primaryContainer = Color(0xFF2B210B),
    onPrimaryContainer = Color(0xFFF2D699),
    secondary = Color(0xFF79A889),      // Muted barn sage
    onSecondary = Color(0xFF09170E),
    secondaryContainer = Color(0xFF1A2920),
    onSecondaryContainer = Color(0xFFCDE3D4),
    background = Color(0xFF0B0E0C),
    onBackground = Color(0xFFE2DFD5),   // Soft warm off-white, avoids 4 AM glare
    surface = Color(0xFF141A16),
    onSurface = Color(0xFFE2DFD5),
    surfaceVariant = Color(0xFF1E2621),
    onSurfaceVariant = Color(0xFFC4C2B8),
    outline = Color(0xFF4F5E54),
    error = Color(0xFFE57373),
    onError = Color(0xFF1F0606),
)

/**
 * Typography enforcing 1.5x line-height across all styles for Gujarati & Hindi matras.
 */
private val BarnTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 42.sp,
        fontWeight = FontWeight.Bold,
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        lineHeight = 33.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
    ),
)

private val BarnShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
)

@Composable
fun DairySathiTheme(
    mode: BarnThemeMode = BarnThemeMode.SUNLIGHT_FLAT,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (mode) {
        BarnThemeMode.SUNLIGHT_FLAT -> SunlightFlatColorScheme
        BarnThemeMode.NIGHT_VISION_4AM -> NightVision4AmColorScheme
    }
    val barnTokens = BarnTokens(
        borderColor = colorScheme.outline,
    )

    CompositionLocalProvider(LocalBarnTokens provides barnTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BarnTypography,
            shapes = BarnShapes,
            content = content,
        )
    }
}
