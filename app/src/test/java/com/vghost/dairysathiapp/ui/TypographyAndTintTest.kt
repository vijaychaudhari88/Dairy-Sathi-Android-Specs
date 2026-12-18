package com.vghost.dairysathiapp.ui

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnFontResolver
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.DairySathiTheme
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import com.vghost.dairysathiapp.ui.theme.LocalBarnDimens
import com.vghost.dairysathiapp.ui.theme.LocalBarnTypography
import com.vghost.dairysathiapp.ui.theme.NightVisionColors
import com.vghost.dairysathiapp.ui.theme.NightVisionRedTintMatrix
import com.vghost.dairysathiapp.ui.theme.StandardColors
import com.vghost.dairysathiapp.ui.theme.SunlightFlatColors
import com.vghost.dairysathiapp.ui.theme.toMaterialColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@RunWith(RobolectricTestRunner::class)
class TypographyAndTintTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bundledStaticFontAssetsAndLicensesExistWithValidTrueTypeMagicBytes() {
        val projectRoot = resolveProjectRoot()
        val fontDir = File(projectRoot, "app/src/main/res/font")
        val licenseDir = File(projectRoot, "docs/licenses")

        val expectedFonts = listOf(
            "inter_regular.ttf",
            "inter_medium.ttf",
            "inter_semibold.ttf",
            "inter_bold.ttf",
            "roboto_mono_medium.ttf",
            "roboto_mono_bold.ttf",
            "noto_sans_gujarati_regular.ttf",
            "noto_sans_gujarati_bold.ttf",
            "noto_sans_devanagari_regular.ttf",
            "noto_sans_devanagari_bold.ttf"
        )

        expectedFonts.forEach { fileName ->
            val file = File(fontDir, fileName)
            assertTrue("Missing bundled font: ${file.absolutePath}", file.isFile)
            assertTrue("Bundled font too small/empty: $fileName (${file.length()} bytes)", file.length() > 50_000L)
            val header = file.inputStream().use { stream ->
                ByteArray(4).also { bytes -> stream.read(bytes) }
            }
            val isTrueType = header[0] == 0x00.toByte() &&
                header[1] == 0x01.toByte() &&
                header[2] == 0x00.toByte() &&
                header[3] == 0x00.toByte()
            assertTrue("Invalid SFNT TrueType header in $fileName", isTrueType)
        }

        val attributionDoc = File(licenseDir, "FONTS_ATTRIBUTION.md")
        assertTrue("Missing license attribution doc: ${attributionDoc.absolutePath}", attributionDoc.isFile)
    }

    @Test
    fun threeModePalettesAndWcgAaaContrastTokensMatchDesignSystemV2() {
        assertEquals(Color(0xFFF1F5F9), SunlightFlatColors.canvas)
        assertEquals(Color(0xFFFFFFFF), SunlightFlatColors.cardSurface)
        assertEquals(Color(0xFFF8FAFC), SunlightFlatColors.tileSurface)
        assertEquals(Color(0xFF111827), SunlightFlatColors.primaryCtaContainer)
        assertEquals(Color(0xFF1E40AF), SunlightFlatColors.fabContainer)
        assertEquals(Color(0xFFF97316), SunlightFlatColors.urgencyContainer)
        assertEquals(Color.Black.copy(alpha = 0.80f), SunlightFlatColors.modalScrim)

        assertEquals(Color(0xFFF9FAFB), StandardColors.canvas)
        assertEquals(Color(0xFFFFFFFF), StandardColors.cardSurface)
        assertEquals(Color(0xFFF3F4F6), StandardColors.tileSurface)
        assertEquals(Color(0xFF6B7280), StandardColors.secondaryText)
        assertEquals(Color(0xFF1E40AF), StandardColors.primaryCtaContainer)
        assertEquals(Color(0xFF1E40AF), StandardColors.fabContainer)
        assertEquals(Color(0xFFF97316), StandardColors.urgencyContainer)
        assertEquals(Color.Black.copy(alpha = 0.80f), StandardColors.modalScrim)

        assertEquals(Color(0xFF000000), NightVisionColors.canvas)
        assertEquals(Color(0xFF1A0505), NightVisionColors.cardSurface)
        assertEquals(Color(0xFF260909), NightVisionColors.tileSurface)
        assertEquals(Color(0xFFFCA5A5), NightVisionColors.primaryText)
        assertEquals(Color(0xFFFCA5A5), NightVisionColors.secondaryText)
        assertEquals(Color(0xFFF59E0B), NightVisionColors.primaryCtaContainer)
        assertEquals(Color(0xFFF59E0B), NightVisionColors.fabContainer)
        assertEquals(Color(0xFFF59E0B), NightVisionColors.urgencyContainer)
        assertEquals(Color.Black.copy(alpha = 0.80f), NightVisionColors.modalScrim)

        val criticalAaaPairs = listOf(
            SunlightFlatColors.primaryText to SunlightFlatColors.canvas,
            SunlightFlatColors.primaryText to SunlightFlatColors.cardSurface,
            SunlightFlatColors.primaryText to SunlightFlatColors.tileSurface,
            SunlightFlatColors.secondaryText to SunlightFlatColors.canvas,
            SunlightFlatColors.secondaryText to SunlightFlatColors.cardSurface,
            SunlightFlatColors.primaryCtaContent to SunlightFlatColors.primaryCtaContainer,
            SunlightFlatColors.fabContent to SunlightFlatColors.fabContainer,
            SunlightFlatColors.urgencyContent to SunlightFlatColors.urgencyContainer,
            SunlightFlatColors.selectedPillContent to SunlightFlatColors.selectedPillContainer,
            SunlightFlatColors.dangerText to SunlightFlatColors.dangerContainer,
            SunlightFlatColors.warningText to SunlightFlatColors.warningContainer,
            SunlightFlatColors.cautionText to SunlightFlatColors.cautionContainer,
            SunlightFlatColors.healthyText to SunlightFlatColors.healthyContainer,
            SunlightFlatColors.infoText to SunlightFlatColors.infoContainer,
            NightVisionColors.primaryText to NightVisionColors.canvas,
            NightVisionColors.primaryText to NightVisionColors.cardSurface,
            NightVisionColors.primaryText to NightVisionColors.tileSurface,
            NightVisionColors.dangerText to NightVisionColors.dangerContainer,
            NightVisionColors.cautionText to NightVisionColors.cautionContainer,
            NightVisionColors.fabContent to NightVisionColors.fabContainer
        )

        criticalAaaPairs.forEach { (fg, bg) ->
            val ratio = wcagContrastRatio(fg, bg)
            assertTrue("Expected WCAG AAA >= 7.0:1 for $fg on $bg but was $ratio", ratio >= 7.0f)
        }
    }

    @Test
    fun material3ColorSchemeMapsAllSlotsWithZeroDefaultLeakInNightVision() {
        val scheme = toMaterialColorScheme(NightVisionColors, BarnThemeMode.NIGHT_VISION)

        assertEquals(Color(0xFFF59E0B), scheme.primary)
        assertEquals(Color(0xFF000000), scheme.onPrimary)
        assertEquals(Color(0xFFF59E0B), scheme.tertiary)
        assertEquals(Color(0xFF000000), scheme.onTertiary)
        assertEquals(Color(0xFF2D0A0A), scheme.tertiaryContainer)
        assertEquals(Color(0xFFFCA5A5), scheme.onTertiaryContainer)
        assertEquals(Color(0xFF260909), scheme.inverseSurface)
        assertEquals(Color(0xFFFCA5A5), scheme.inverseOnSurface)
        assertEquals(Color(0xFFF59E0B), scheme.inversePrimary)
        assertEquals(Color(0xFF000000), scheme.surfaceDim)
        assertEquals(Color(0xFF260909), scheme.surfaceBright)
        assertEquals(Color(0xFF1A0505), scheme.surfaceTint)
        assertEquals(Color.Black.copy(alpha = 0.80f), scheme.scrim)
        assertEquals(Color(0xFF000000), scheme.surfaceContainerLowest)
        assertEquals(Color(0xFF120303), scheme.surfaceContainerLow)
        assertEquals(Color(0xFF1A0505), scheme.surfaceContainer)
        assertEquals(Color(0xFF260909), scheme.surfaceContainerHigh)
        assertEquals(Color(0xFF450A0A), scheme.surfaceContainerHighest)
    }

    @Test
    fun nightVisionRedTintMatrixEnforcesStrictZeroGreenAndBlueEmission() {
        val matrix = NightVisionRedTintMatrix.values
        assertEquals(20, matrix.size)

        // Red luminance channel sums to ~0.85f per ITU-R BT.709
        assertEquals(0.1807f, matrix[0], 0.0001f)
        assertEquals(0.6079f, matrix[1], 0.0001f)
        assertEquals(0.0614f, matrix[2], 0.0001f)
        assertEquals(0.85f, matrix[0] + matrix[1] + matrix[2], 0.001f)

        // Green row [5..9] and Blue row [10..14] must be strictly 0f
        for (idx in 5..14) {
            assertEquals("Channel index $idx must be 0f to prevent green/blue leakage", 0f, matrix[idx], 0f)
        }
        assertEquals(1f, matrix[18], 0f)
        assertNull(SunlightFlatColors.mediaColorFilter)
        assertNull(StandardColors.mediaColorFilter)
        assertNotNull(NightVisionColors.mediaColorFilter)
    }

    @Test
    fun typographyRatiosDimensAndFontResolverHonorIndicAndNumericContracts() {
        val indicSlots = listOf(
            BarnTypography.headline,
            BarnTypography.title,
            BarnTypography.body,
            BarnTypography.label,
            BarnTypography.mono,
            BarnTypography.pageTitle,
            BarnTypography.sectionHeader,
            BarnTypography.bodyMedium,
            BarnTypography.buttonLabel,
            BarnTypography.badgeLabel
        )
        indicSlots.forEach { style ->
            val ratio = style.lineHeight.value / style.fontSize.value
            assertEquals("Indic slot ratio must be 1.50x", 1.50f, ratio, 0.001f)
        }

        assertEquals(1.25f, BarnTypography.heroKpi.lineHeight.value / BarnTypography.heroKpi.fontSize.value, 0.001f)
        assertEquals(1.25f, BarnTypography.kpiTileDigit.lineHeight.value / BarnTypography.kpiTileDigit.fontSize.value, 0.001f)
        assertEquals(1.40f, BarnTypography.currencyMono.lineHeight.value / BarnTypography.currencyMono.fontSize.value, 0.001f)
        assertEquals("tnum", BarnTypography.mono.fontFeatureSettings)
        assertEquals("tnum", BarnTypography.heroKpi.fontFeatureSettings)
        assertEquals("tnum", BarnTypography.kpiTileDigit.fontFeatureSettings)
        assertEquals("tnum", BarnTypography.currencyMono.fontFeatureSettings)

        val context: Context = ApplicationProvider.getApplicationContext()
        BarnLocale.entries.forEach { locale ->
            assertNotNull(BarnFontResolver.buildIndicSans(context, locale, useBundledFonts = true))
            assertNotNull(BarnFontResolver.buildIndicSans(context, locale, useBundledFonts = false))
            assertNotNull(BarnFontResolver.buildIndicSans(null, locale, useBundledFonts = true))
        }
        assertNotNull(BarnFontResolver.buildRobotoMono(context, useBundledFonts = true))
        assertNotNull(BarnFontResolver.buildRobotoMono(context, useBundledFonts = false))
        assertNotNull(BarnFontResolver.buildRobotoMono(null, useBundledFonts = true))

        assertEquals(4.dp, BarnDimens.Space4)
        assertEquals(8.dp, BarnDimens.Space8)
        assertEquals(12.dp, BarnDimens.Space12)
        assertEquals(16.dp, BarnDimens.Space16)
        assertEquals(20.dp, BarnDimens.Space20)
        assertEquals(24.dp, BarnDimens.Space24)
        assertEquals(32.dp, BarnDimens.Space32)
        assertEquals(48.dp, BarnDimens.Space48)
        assertEquals(64.dp, BarnDimens.Space64)
        assertEquals(60.dp, BarnDimens.MinTouchTarget)
        assertEquals(72.dp, BarnDimens.PrimaryCtaHeight)
        assertEquals(72.dp, BarnDimens.ListRowMinHeight)
        assertEquals(80.dp, BarnDimens.QuickActionCardMinHeight)
        assertEquals(16.dp, BarnDimens.InteractiveGap)
        assertEquals(16.dp, BarnDimens.FabBarClearance)
        assertEquals(320.dp, BarnDimens.DrawerTabletWidth)
        assertEquals(0.dp, BarnDimens.ZeroElevation)
    }

    @Test
    fun dairySathiThemeBindsStandardColorsMaterialThemeAndLtr() {
        var observedCanvas: Color? = null
        var observedMaterialBg: Color? = null
        var observedMinTouch: androidx.compose.ui.unit.Dp? = null
        var observedDirection: LayoutDirection? = null
        var hasTypography = false

        composeRule.setContent {
            DairySathiTheme(themeMode = BarnThemeMode.STANDARD, locale = BarnLocale.GU) {
                observedCanvas = LocalBarnColors.current.canvas
                observedMaterialBg = MaterialTheme.colorScheme.background
                observedMinTouch = LocalBarnDimens.current.MinTouchTarget
                observedDirection = LocalLayoutDirection.current
                hasTypography = LocalBarnTypography.current.headline.fontSize.value == 22f
            }
        }

        assertEquals(Color(0xFFF9FAFB), observedCanvas)
        assertEquals(Color(0xFFF9FAFB), observedMaterialBg)
        assertEquals(60.dp, observedMinTouch)
        assertEquals(LayoutDirection.Ltr, observedDirection)
        assertTrue(hasTypography)
    }

    private fun resolveProjectRoot(): File {
        val cwd = File(".").canonicalFile
        return if (File(cwd, "app/src/main/AndroidManifest.xml").isFile) {
            cwd
        } else if (File(cwd.parentFile, "app/src/main/AndroidManifest.xml").isFile) {
            cwd.parentFile!!
        } else {
            cwd
        }
    }

    private fun wcagContrastRatio(fg: Color, bg: Color): Float {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val bright = max(l1, l2)
        val dark = min(l1, l2)
        return (bright + 0.05f) / (dark + 0.05f)
    }

    private fun relativeLuminance(color: Color): Float {
        val r = linearize(color.red)
        val g = linearize(color.green)
        val b = linearize(color.blue)
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }

    private fun linearize(channel: Float): Float {
        return if (channel <= 0.04045f) channel / 12.92f else ((channel + 0.055f) / 1.055f).pow(2.4f)
    }
}
