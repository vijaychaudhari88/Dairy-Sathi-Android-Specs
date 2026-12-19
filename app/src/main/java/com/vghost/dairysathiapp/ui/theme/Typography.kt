package com.vghost.dairysathiapp.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.graphics.fonts.Font
import android.graphics.fonts.FontFamily as PlatformFontFamily
import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.R
import com.vghost.dairysathiapp.domain.model.BarnLocale

object BarnFontResolver {
    fun buildIndicSans(
        context: Context?,
        locale: BarnLocale,
        useBundledFonts: Boolean = true
    ): FontFamily {
        if (!useBundledFonts || context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return FontFamily.SansSerif
        }
        return runCatching {
            val res = context.resources
            val interFamily = PlatformFontFamily.Builder(Font.Builder(res, R.font.inter_regular).build())
                .addFont(Font.Builder(res, R.font.inter_medium).build())
                .addFont(Font.Builder(res, R.font.inter_semibold).build())
                .addFont(Font.Builder(res, R.font.inter_bold).build())
                .build()

            val gujaratiFamily = PlatformFontFamily.Builder(
                Font.Builder(res, R.font.noto_sans_gujarati_regular).build()
            )
                .addFont(Font.Builder(res, R.font.noto_sans_gujarati_bold).build())
                .build()

            val devanagariFamily = PlatformFontFamily.Builder(
                Font.Builder(res, R.font.noto_sans_devanagari_regular).build()
            )
                .addFont(Font.Builder(res, R.font.noto_sans_devanagari_bold).build())
                .build()

            val builder = Typeface.CustomFallbackBuilder(interFamily)
            when (locale) {
                BarnLocale.HI -> builder
                    .addCustomFallback(devanagariFamily)
                    .addCustomFallback(gujaratiFamily)

                BarnLocale.GU, BarnLocale.EN -> builder
                    .addCustomFallback(gujaratiFamily)
                    .addCustomFallback(devanagariFamily)
            }
            val typeface = builder.setSystemFallback("sans-serif").build()
            FontFamily(typeface)
        }.getOrDefault(FontFamily.SansSerif)
    }

    fun buildRobotoMono(
        context: Context?,
        useBundledFonts: Boolean = true
    ): FontFamily {
        if (!useBundledFonts || context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return FontFamily.Monospace
        }
        return runCatching {
            val res = context.resources
            val monoFamily = PlatformFontFamily.Builder(Font.Builder(res, R.font.roboto_mono_medium).build())
                .addFont(Font.Builder(res, R.font.roboto_mono_bold).build())
                .build()
            // Chain Inter so ₹ (U+20B9) renders deterministically alongside Roboto Mono numerals.
            val interFallback = PlatformFontFamily.Builder(Font.Builder(res, R.font.inter_medium).build())
                .addFont(Font.Builder(res, R.font.inter_bold).build())
                .build()
            val typeface = Typeface.CustomFallbackBuilder(monoFamily)
                .addCustomFallback(interFallback)
                .setSystemFallback("monospace")
                .build()
            FontFamily(typeface)
        }.getOrDefault(FontFamily.Monospace)
    }
}

@Immutable
data class BarnTypographyTokens(
    val heroKpi: TextStyle,
    val kpiTileDigit: TextStyle,
    val pageTitle: TextStyle,
    val headline: TextStyle,
    val sectionHeader: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val buttonLabel: TextStyle,
    val label: TextStyle,
    val chipLabel: TextStyle,
    val badgeLabel: TextStyle,
    val mono: TextStyle,
    val tagMono: TextStyle,
    val currencyMono: TextStyle
)

fun barnTypographyTokens(
    sansFamily: FontFamily = FontFamily.SansSerif,
    monoFamily: FontFamily = FontFamily.Monospace
): BarnTypographyTokens {
    val bodyLargeStyle = TextStyle(
        fontFamily = sansFamily,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    )
    val labelStyle = TextStyle(
        fontFamily = sansFamily,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Medium
    )
    val monoStyle = TextStyle(
        fontFamily = monoFamily,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    )
    return BarnTypographyTokens(
        // Strict ASCII digits/symbols only (1.25x tight vertical rhythm)
        heroKpi = TextStyle(
            fontFamily = monoFamily,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum"
        ),
        // Strict ASCII digits/symbols only (1.25x tight vertical rhythm)
        kpiTileDigit = TextStyle(
            fontFamily = monoFamily,
            fontSize = 28.sp,
            lineHeight = 35.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum"
        ),
        pageTitle = TextStyle(
            fontFamily = sansFamily,
            fontSize = 24.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold
        ),
        headline = TextStyle(
            fontFamily = sansFamily,
            fontSize = 22.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.Bold
        ),
        sectionHeader = TextStyle(
            fontFamily = sansFamily,
            fontSize = 20.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.SemiBold
        ),
        title = TextStyle(
            fontFamily = sansFamily,
            fontSize = 18.sp,
            lineHeight = 27.sp,
            fontWeight = FontWeight.SemiBold
        ),
        body = bodyLargeStyle,
        bodyLarge = bodyLargeStyle,
        bodyMedium = TextStyle(
            fontFamily = sansFamily,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Normal
        ),
        buttonLabel = TextStyle(
            fontFamily = sansFamily,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold
        ),
        label = labelStyle,
        chipLabel = labelStyle,
        badgeLabel = TextStyle(
            fontFamily = sansFamily,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold
        ),
        mono = monoStyle,
        tagMono = monoStyle,
        // Strict ASCII currency/metric totals only (1.40x)
        currencyMono = TextStyle(
            fontFamily = monoFamily,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum"
        )
    )
}

fun toMaterialTypography(tokens: BarnTypographyTokens): Typography = Typography(
    displayLarge = tokens.heroKpi,
    displayMedium = tokens.kpiTileDigit,
    headlineLarge = tokens.pageTitle,
    headlineMedium = tokens.headline,
    titleLarge = tokens.sectionHeader,
    titleMedium = tokens.title,
    bodyLarge = tokens.bodyLarge,
    bodyMedium = tokens.bodyMedium,
    labelLarge = tokens.buttonLabel,
    labelMedium = tokens.label,
    labelSmall = tokens.badgeLabel
)

object BarnTypography {
    val defaultTokens: BarnTypographyTokens = barnTypographyTokens()

    val heroKpi: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.heroKpi
    val kpiTileDigit: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.kpiTileDigit
    val pageTitle: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.pageTitle
    val headline: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.headline
    val sectionHeader: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.sectionHeader
    val title: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.title
    val body: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.body
    val bodyLarge: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.bodyLarge
    val bodyMedium: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.bodyMedium
    val buttonLabel: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.buttonLabel
    val label: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.label
    val chipLabel: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.chipLabel
    val badgeLabel: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.badgeLabel
    val mono: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.mono
    val tagMono: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.tagMono
    val currencyMono: TextStyle
        @Composable @ReadOnlyComposable get() = LocalBarnTypography.current.currencyMono
}

val LocalBarnTypography = staticCompositionLocalOf { BarnTypography.defaultTokens }
