package com.vghost.dairysathiapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.ui.chrome.BarnScaffold
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.navigation.MvpBottomNavDestinations
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.system.measureTimeMillis

@RunWith(RobolectricTestRunner::class)
class BarnLocaleAndThemeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun sunlightAndNightVisionTokensMatchSpecAndLtrIsLocked() {
        var mode by mutableStateOf(BarnThemeMode.SUNLIGHT_FLAT)
        var capturedCanvas: Color? = null
        var capturedSurface: Color? = null
        var capturedPrimaryText: Color? = null
        var capturedSecondaryText: Color? = null
        var capturedStructuralBorder: Color? = null
        var capturedDividerBorder: Color? = null
        var capturedFabContainer: Color? = null
        var capturedPrimaryCta: Color? = null
        var capturedIsNight: Boolean? = null
        var capturedHasMediaFilter: Boolean? = null
        var capturedLayoutDir: LayoutDirection? = null

        composeTestRule.setContent {
            BarnTheme(themeMode = mode) {
                val colors = LocalBarnColors.current
                capturedCanvas = colors.canvas
                capturedSurface = colors.cardSurface
                capturedPrimaryText = colors.primaryText
                capturedSecondaryText = colors.secondaryText
                capturedStructuralBorder = colors.structuralBorder
                capturedDividerBorder = colors.dividerBorder
                capturedFabContainer = colors.fabContainer
                capturedPrimaryCta = colors.primaryCtaContainer
                capturedIsNight = colors.isNightVision
                capturedHasMediaFilter = colors.mediaColorFilter != null
                capturedLayoutDir = LocalLayoutDirection.current
                Text("Theme Probe")
            }
        }

        assertEquals(Color(0xFFF1F5F9), capturedCanvas)
        assertEquals(Color(0xFFFFFFFF), capturedSurface)
        assertEquals(Color(0xFF111827), capturedPrimaryText)
        assertEquals(Color(0xFF374151), capturedSecondaryText)
        assertEquals(Color(0xFF111827), capturedStructuralBorder)
        assertEquals(Color(0xFFCBD5E1), capturedDividerBorder)
        assertEquals(Color(0xFF1E40AF), capturedFabContainer)
        assertEquals(Color(0xFF111827), capturedPrimaryCta)
        assertEquals(false, capturedIsNight)
        assertEquals(false, capturedHasMediaFilter)
        assertEquals(LayoutDirection.Ltr, capturedLayoutDir)
        assertEquals(0.dp, BarnDimens.ZeroElevation)

        val swapToStdMs = measureTimeMillis {
            composeTestRule.runOnUiThread {
                mode = BarnThemeMode.STANDARD
            }
            composeTestRule.waitForIdle()
        }
        assertTrue("Theme hot-swap to STANDARD took ${swapToStdMs}ms (>= 100ms)", swapToStdMs < 100L)
        assertEquals(Color(0xFFF9FAFB), capturedCanvas)
        assertEquals(Color(0xFFFFFFFF), capturedSurface)
        assertEquals(Color(0xFF111827), capturedPrimaryText)
        assertEquals(Color(0xFF6B7280), capturedSecondaryText)
        assertEquals(Color(0xFF1E40AF), capturedFabContainer)
        assertEquals(Color(0xFF1E40AF), capturedPrimaryCta)
        assertEquals(false, capturedIsNight)
        assertEquals(false, capturedHasMediaFilter)
        assertEquals(LayoutDirection.Ltr, capturedLayoutDir)

        val swapMs = measureTimeMillis {
            composeTestRule.runOnUiThread {
                mode = BarnThemeMode.NIGHT_VISION
            }
            composeTestRule.waitForIdle()
        }

        assertTrue("Theme hot-swap took ${swapMs}ms (>= 100ms)", swapMs < 100L)
        assertEquals(Color(0xFF000000), capturedCanvas)
        assertEquals(Color(0xFF1A0505), capturedSurface)
        assertEquals(Color(0xFFFCA5A5), capturedPrimaryText)
        assertEquals(Color(0xFFFCA5A5), capturedSecondaryText)
        assertEquals(Color(0xFF7F1D1D), capturedStructuralBorder)
        assertEquals(Color(0xFF7F1D1D), capturedDividerBorder)
        assertEquals(Color(0xFFF59E0B), capturedFabContainer)
        assertEquals(true, capturedIsNight)
        assertEquals(true, capturedHasMediaFilter)
        assertEquals(LayoutDirection.Ltr, capturedLayoutDir)
    }

    @Test
    fun indicTypographyUses145To160LineHeight() {
        val defaults = BarnTypography.defaultTokens
        val styles = listOf(
            defaults.headline,
            defaults.title,
            defaults.body,
            defaults.label
        )
        styles.forEach { style ->
            val ratio = style.lineHeight.value / style.fontSize.value
            assertTrue("Line height ratio $ratio out of [1.45, 1.60]", ratio in 1.45f..1.60f)
        }
    }

    @Test
    fun localizationCascadeHotSwapsUnder100msAndShowsEnBadgeOnFallback() {
        assertEquals("વેતર", BarnStrings.resolve(BarnStringKeys.REPRO_IN_HEAT, BarnLocale.GU).text)
        assertEquals("વિયાણ", BarnStrings.resolve(BarnStringKeys.REPRO_CALVING, BarnLocale.GU).text)
        assertEquals("ગાભણ", BarnStrings.resolve(BarnStringKeys.REPRO_PREGNANT, BarnLocale.GU).text)
        assertEquals("વસૂકેલ", BarnStrings.resolve(BarnStringKeys.REPRO_DRY, BarnLocale.GU).text)
        assertEquals("બીજદાન", BarnStrings.resolve(BarnStringKeys.REPRO_BRED_AI, BarnLocale.GU).text)

        var locale by mutableStateOf(BarnLocale.GU)
        composeTestRule.setContent {
            BarnTheme {
                BarnLocalizationProvider(locale = locale) {
                    BarnText(textKey = BarnStringKeys.NAV_HOME)
                    BarnText(textKey = BarnStringKeys.EN_FALLBACK_PROBE)
                }
            }
        }

        composeTestRule.onNodeWithText("હોમ").assertIsDisplayed()
        composeTestRule.onNodeWithTag(BarnTestTags.EN_BADGE).assertIsDisplayed()

        val swapToHiMs = measureTimeMillis {
            composeTestRule.runOnUiThread { locale = BarnLocale.HI }
            composeTestRule.waitForIdle()
        }
        assertTrue("Locale swap to hi-IN took ${swapToHiMs}ms (>= 100ms)", swapToHiMs < 100L)
        composeTestRule.onNodeWithText("होम").assertIsDisplayed()
        composeTestRule.onNodeWithTag(BarnTestTags.EN_BADGE).assertIsDisplayed()

        val swapToEnMs = measureTimeMillis {
            composeTestRule.runOnUiThread { locale = BarnLocale.EN }
            composeTestRule.waitForIdle()
        }
        assertTrue("Locale swap to en-IN took ${swapToEnMs}ms (>= 100ms)", swapToEnMs < 100L)
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
        composeTestRule.onAllNodesWithTag(BarnTestTags.EN_BADGE).assertCountEquals(0)
    }

    @Test
    fun barnChromeEnforcesTouchTargetsHeaderSlots4TabsDrawerAndFabVisibility() {
        assertEquals(4, MvpBottomNavDestinations.size)
        assertTrue(DefaultQuickActions.size >= 3)

        var currentRoute by mutableStateOf(BarnRoutes.HOME)
        composeTestRule.setContent {
            BarnTheme {
                BarnLocalizationProvider(locale = BarnLocale.GU) {
                    BarnScaffold(
                        currentRoute = currentRoute,
                        titleKey = BarnStringKeys.NAV_HOME,
                        isTopLevel = true,
                        farmerId = "guest_12345678",
                        ownerName = "Ramesh Patel",
                        farmSubtitle = "Anand Dairy",
                        isOffline = true,
                        fabSize = FabSize.NORMAL,
                        pinnedQuickActionIds = DefaultQuickActions.map { it.id },
                        onNavigate = { currentRoute = it },
                        onBack = {},
                        onSearchClick = {},
                        onNotificationsClick = {},
                        onFabPrimaryClick = {},
                        onQuickActionClick = {}
                    ) {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }

        // Top Header: >= 60.dp hit boxes, max 2 right slots, zero language toggle
        composeTestRule.onNodeWithTag(BarnTestTags.TOP_HEADER)
            .assertHeightIsAtLeast(60.dp)
        composeTestRule.onNodeWithTag(BarnTestTags.HEADER_LEFT_BUTTON)
            .assertWidthIsAtLeast(60.dp)
            .assertHeightIsAtLeast(60.dp)
        composeTestRule.onNodeWithTag(BarnTestTags.HEADER_SEARCH_BUTTON)
            .assertWidthIsAtLeast(60.dp)
            .assertHeightIsAtLeast(60.dp)
        composeTestRule.onNodeWithTag(BarnTestTags.HEADER_NOTIFICATIONS_BUTTON)
            .assertWidthIsAtLeast(60.dp)
            .assertHeightIsAtLeast(60.dp)
        composeTestRule.onAllNodesWithTag(BarnTestTags.HEADER_LANG_TOGGLE).assertCountEquals(0)

        // Bottom Nav: 4 tabs
        composeTestRule.onNodeWithTag(BarnTestTags.BOTTOM_NAV).assertIsDisplayed()
        MvpBottomNavDestinations.forEach { dest ->
            composeTestRule.onNodeWithTag(BarnTestTags.bottomTab(dest.route)).assertIsDisplayed()
        }

        // FAB visible on Home, hidden on Settings & Form
        composeTestRule.onNodeWithTag(BarnTestTags.FAB)
            .assertIsDisplayed()
            .assertWidthIsAtLeast(56.dp)
            .assertHeightIsAtLeast(56.dp)

        // Open Drawer & verify guest_<UUID> badge, Trash, EVP Guide, and schema_v3.2.0 footer
        composeTestRule.onNodeWithTag(BarnTestTags.HEADER_LEFT_BUTTON).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(BarnTestTags.DRAWER_SHEET).assertIsDisplayed()
        composeTestRule.onNodeWithText("guest_12345678").assertIsDisplayed()
        composeTestRule.onNodeWithTag(BarnTestTags.DRAWER_FOOTER).assertIsDisplayed()
        composeTestRule.onNodeWithText("Room v${com.vghost.dairysathiapp.data.local.DairySathiDatabase.SCHEMA_VERSION}", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("schema_v3.2.0", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithTag(BarnTestTags.drawerItem(BarnRoutes.TRASH))
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(BarnTestTags.drawerItem(BarnRoutes.EVP_GUIDE))
            .performScrollTo()
            .assertIsDisplayed()

        // Close drawer via selecting Home, then long-press FAB to open Quick Actions grid (>= 3 pinned)
        composeTestRule.onNodeWithTag(BarnTestTags.drawerItem(BarnRoutes.HOME))
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(BarnTestTags.FAB).performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(BarnTestTags.QUICK_ACTIONS_SHEET).assertIsDisplayed()

        // Navigate to Settings -> FAB must be strictly hidden
        composeTestRule.runOnUiThread { currentRoute = BarnRoutes.SETTINGS }
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithTag(BarnTestTags.FAB).assertCountEquals(0)

        // Navigate to Form -> FAB must be strictly hidden
        composeTestRule.runOnUiThread { currentRoute = BarnRoutes.ANIMAL_FORM }
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithTag(BarnTestTags.FAB).assertCountEquals(0)
    }
}
