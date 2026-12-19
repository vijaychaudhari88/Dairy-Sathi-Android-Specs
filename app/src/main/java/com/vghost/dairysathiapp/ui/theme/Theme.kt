package com.vghost.dairysathiapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale

@Composable
fun DairySathiTheme(
    themeMode: BarnThemeMode = BarnThemeMode.SUNLIGHT_FLAT,
    locale: BarnLocale = LocalBarnLocale.current,
    useBundledFonts: Boolean = true,
    content: @Composable () -> Unit
) {
    val barnColors = when (themeMode) {
        BarnThemeMode.SUNLIGHT_FLAT -> SunlightFlatColors
        BarnThemeMode.STANDARD -> StandardColors
        BarnThemeMode.NIGHT_VISION -> NightVisionColors
    }
    val context = LocalContext.current
    val typographyTokens = remember(context, locale, useBundledFonts) {
        barnTypographyTokens(
            sansFamily = BarnFontResolver.buildIndicSans(context, locale, useBundledFonts),
            monoFamily = BarnFontResolver.buildRobotoMono(context, useBundledFonts)
        )
    }

    CompositionLocalProvider(
        LocalBarnColors provides barnColors,
        LocalBarnTypography provides typographyTokens,
        LocalBarnDimens provides BarnDimens,
        LocalLayoutDirection provides LayoutDirection.Ltr
    ) {
        MaterialTheme(
            colorScheme = toMaterialColorScheme(barnColors, themeMode),
            typography = toMaterialTypography(typographyTokens),
            content = content
        )
    }
}
