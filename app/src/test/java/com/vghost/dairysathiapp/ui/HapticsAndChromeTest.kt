package com.vghost.dairysathiapp.ui

import android.content.Context
import android.os.Build
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.ui.chrome.BarnBottomNavBar
import com.vghost.dairysathiapp.ui.chrome.BarnHapticPattern
import com.vghost.dairysathiapp.ui.chrome.BarnHaptics
import com.vghost.dairysathiapp.ui.chrome.BarnNavigationDrawerContent
import com.vghost.dairysathiapp.ui.chrome.BarnSnackbarHost
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.chrome.QuickActionsSheet
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.navigation.FullScreenFormRoutes
import com.vghost.dairysathiapp.ui.navigation.MvpBottomNavDestinations
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.DairySathiTheme
import com.vghost.dairysathiapp.ui.theme.NightVisionColors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class HapticsAndChromeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun barnHapticsPatternsSafeNoOpFallbackAndReduceMotionFlag() {
        val context: Context = ApplicationProvider.getApplicationContext()

        assertEquals(10L, BarnHapticPattern.TAP.durationMs)
        assertEquals(30L, BarnHapticPattern.SAVE_CONFIRM.durationMs)
        assertEquals(50L, BarnHapticPattern.FAB_LONG_PRESS.durationMs)
        assertArrayEquals(longArrayOf(0L, 20L, 40L, 20L), BarnHapticPattern.ERROR_LOCK.timings)

        val fallbackEvents = mutableListOf<HapticFeedbackType>()
        val recorder = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                fallbackEvents.add(hapticFeedbackType)
            }
        }

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        val shadowVibrator = Shadows.shadowOf(vibrator)

        // Path 1: No physical vibrator (tablet/fallback) -> invokes HapticFeedback fallback 4 times
        shadowVibrator.setHasVibrator(false)
        BarnHapticPattern.entries.forEach { pattern ->
            BarnHaptics.perform(context = context, fallback = recorder, pattern = pattern)
        }
        assertEquals(4, fallbackEvents.size)

        // Path 2: Physical vibrator present -> plays VibrationEffect without calling fallback
        shadowVibrator.setHasVibrator(true)
        BarnHapticPattern.entries.forEach { pattern ->
            BarnHaptics.perform(context = context, fallback = recorder, pattern = pattern)
        }
        assertEquals(4, fallbackEvents.size)

        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        assertTrue(BarnHaptics.isReduceMotionEnabled(context))

        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        assertFalse(BarnHaptics.isReduceMotionEnabled(context))
    }

    @Test
    fun bottomNavDestinationsUseDistinctFilledAndOutlinedIconsAndFormRoutesSplitCorrectly() {
        assertEquals(4, MvpBottomNavDestinations.size)
        MvpBottomNavDestinations.forEach { dest ->
            assertNotEquals(
                "Expected distinct filled vs outlined icon for ${dest.route}",
                dest.selectedIcon,
                dest.unselectedIcon
            )
        }
        assertTrue(BarnRoutes.ANIMAL_FORM in FullScreenFormRoutes)
        assertTrue(BarnRoutes.HEAT_FORM in FullScreenFormRoutes)
        assertTrue(BarnRoutes.AI_FORM in FullScreenFormRoutes)
        assertTrue(BarnRoutes.PD_FORM in FullScreenFormRoutes)
        assertTrue(BarnRoutes.CALVING_FORM in FullScreenFormRoutes)
        assertFalse(BarnRoutes.SETTINGS in FullScreenFormRoutes)
        assertFalse(BarnRoutes.HOME in FullScreenFormRoutes)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun bottomNavBarAutoHidesOnFullScreenFormsAndMediaViewerAndHandles2xFontScale() {
        var currentRoute by mutableStateOf(BarnRoutes.HOME)
        var isMediaViewerOpen by mutableStateOf(false)

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 2.0f)) {
                DairySathiTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT, locale = BarnLocale.GU) {
                    BarnBottomNavBar(
                        destinations = MvpBottomNavDestinations,
                        currentRoute = currentRoute,
                        onNavigate = {},
                        isMediaViewerOpen = isMediaViewerOpen
                    )
                }
            }
        }
        composeRule.onNodeWithTag(BarnTestTags.BOTTOM_NAV).assertIsDisplayed()
        composeRule.onNodeWithTag(BarnTestTags.bottomTab(BarnRoutes.HOME))
            .assertHeightIsAtLeast(BarnDimens.BottomNavHeight)

        composeRule.runOnUiThread { currentRoute = BarnRoutes.ANIMAL_FORM }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag(BarnTestTags.BOTTOM_NAV).assertCountEquals(0)

        composeRule.runOnUiThread {
            currentRoute = BarnRoutes.HOME
            isMediaViewerOpen = true
        }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag(BarnTestTags.BOTTOM_NAV).assertCountEquals(0)
    }

    @Test
    @Config(qualifiers = "w640dp-h960dp-xhdpi")
    fun drawerUsesDynamicSchemaFooterAndTabletWidthHook() {
        composeRule.setContent {
            DairySathiTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT, locale = BarnLocale.EN) {
                BarnNavigationDrawerContent(
                    farmerId = "guest_999",
                    ownerName = "Rameshbhai",
                    farmSubtitle = "Gir Dairy",
                    isOffline = true,
                    currentRoute = BarnRoutes.HOME,
                    onNavigate = {},
                    onClose = {}
                )
            }
        }

        composeRule.onNodeWithTag(BarnTestTags.DRAWER_SHEET).assertWidthIsAtLeast(BarnDimens.DrawerTabletWidth)
        composeRule.onNodeWithTag(BarnTestTags.DRAWER_FOOTER).assertIsDisplayed()
        composeRule.onNodeWithText("Room v${DairySathiDatabase.SCHEMA_VERSION}", substring = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("schema_v3.2.0", substring = true).assertDoesNotExist()
    }

    @Test
    fun nightVisionSnackbarHostAndQuickActionsSheetEnforceScrimAndMinCardHeight() {
        var showSheet by mutableStateOf(false)
        lateinit var hostState: SnackbarHostState
        composeRule.setContent {
            DairySathiTheme(themeMode = BarnThemeMode.NIGHT_VISION, locale = BarnLocale.EN) {
                hostState = remember { SnackbarHostState() }
                BarnSnackbarHost(hostState = hostState)
                if (showSheet) {
                    QuickActionsSheet(
                        actions = DefaultQuickActions,
                        onActionClick = {},
                        onDismiss = { showSheet = false }
                    )
                }
            }
        }
        composeRule.onNodeWithTag(BarnTestTags.SNACKBAR_HOST).assertExists()
        assertEquals(0.80f, NightVisionColors.modalScrim.alpha, 0.001f)

        composeRule.runOnUiThread { showSheet = true }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(BarnTestTags.QUICK_ACTIONS_SHEET).assertIsDisplayed()
        composeRule.onNodeWithTag(BarnTestTags.quickActionCard(DefaultQuickActions.first().id))
            .assertHeightIsAtLeast(BarnDimens.QuickActionCardMinHeight)
    }
}
