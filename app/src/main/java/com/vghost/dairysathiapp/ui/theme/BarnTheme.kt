package com.vghost.dairysathiapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.model.BarnThemeMode

@Immutable
data class BarnColors(
    val canvas: Color,
    val cardSurface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val structuralBorder: Color,
    val dividerBorder: Color,
    val fabContainer: Color,
    val fabContent: Color,
    val isNightVision: Boolean,
    val mediaColorFilter: ColorFilter?
)

val SunlightFlatColors = BarnColors(
    canvas = Color(0xFFFFFFFF),
    cardSurface = Color(0xFFF8FAFC),
    primaryText = Color(0xFF111827),
    secondaryText = Color(0xFF374151),
    structuralBorder = Color(0xFF111827),
    dividerBorder = Color(0xFFCBD5E1),
    fabContainer = Color(0xFF111827),
    fabContent = Color(0xFFFFFFFF),
    isNightVision = false,
    mediaColorFilter = null
)

private val NightVisionRedTintFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.85f, 0f, 0f, 0f, 0f,
            0f, 0.10f, 0f, 0f, 0f,
            0f, 0f, 0.05f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

val NightVisionColors = BarnColors(
    canvas = Color(0xFF000000),
    cardSurface = Color(0xFF1A0505),
    primaryText = Color(0xFFFCA5A5),
    secondaryText = Color(0xFFFCA5A5),
    structuralBorder = Color(0xFF7F1D1D),
    dividerBorder = Color(0xFF7F1D1D),
    fabContainer = Color(0xFFF59E0B),
    fabContent = Color(0xFF000000),
    isNightVision = true,
    mediaColorFilter = NightVisionRedTintFilter
)

object BarnDimens {
    val MinTouchTarget = 60.dp
    val HeaderHeight = 60.dp
    val HeaderHorizontalBuffer = 16.dp
    val BottomNavHeight = 60.dp
    val DrawerWidth = 280.dp
    val FabNormal = 56.dp
    val FabLarge = 64.dp
    val FabBottomClearance = 16.dp
    val StructuralBorder = 2.dp
    val DividerBorder = 1.dp
    val ZeroElevation = 0.dp
}

object BarnTypography {
    val headline = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 22.sp,
        lineHeight = 33.sp,
        fontWeight = FontWeight.Bold
    )
    val title = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 18.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.SemiBold
    )
    val body = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    )
    val label = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Medium
    )
    val mono = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    )
}

val LocalBarnColors = staticCompositionLocalOf { SunlightFlatColors }

@Composable
fun BarnTheme(
    themeMode: BarnThemeMode = BarnThemeMode.SUNLIGHT_FLAT,
    content: @Composable () -> Unit
) {
    val barnColors = when (themeMode) {
        BarnThemeMode.SUNLIGHT_FLAT, BarnThemeMode.STANDARD -> SunlightFlatColors
        BarnThemeMode.NIGHT_VISION -> NightVisionColors
    }

    val colorScheme = if (barnColors.isNightVision) {
        darkColorScheme(
            primary = barnColors.fabContainer,
            onPrimary = barnColors.fabContent,
            background = barnColors.canvas,
            onBackground = barnColors.primaryText,
            surface = barnColors.cardSurface,
            onSurface = barnColors.primaryText,
            onSurfaceVariant = barnColors.secondaryText,
            outline = barnColors.structuralBorder
        )
    } else {
        lightColorScheme(
            primary = barnColors.fabContainer,
            onPrimary = barnColors.fabContent,
            background = barnColors.canvas,
            onBackground = barnColors.primaryText,
            surface = barnColors.cardSurface,
            onSurface = barnColors.primaryText,
            onSurfaceVariant = barnColors.secondaryText,
            outline = barnColors.structuralBorder
        )
    }

    CompositionLocalProvider(
        LocalBarnColors provides barnColors,
        LocalLayoutDirection provides LayoutDirection.Ltr
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
