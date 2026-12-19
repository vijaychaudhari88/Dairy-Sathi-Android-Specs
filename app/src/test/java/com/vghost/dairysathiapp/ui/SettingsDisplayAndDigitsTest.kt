package com.vghost.dairysathiapp.ui

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import com.vghost.dairysathiapp.data.preferences.BarnDisplayCache
import com.vghost.dairysathiapp.data.preferences.BarnDisplaySnapshot
import com.vghost.dairysathiapp.data.preferences.DisplayPreferenceStore
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.theme.ThemeScheduleResolver
import com.vghost.dairysathiapp.ui.chrome.BarnNavigationDrawerContent
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.chrome.QuickActionsSheet
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.settings.SettingsAction
import com.vghost.dairysathiapp.ui.settings.SettingsScreenContent
import com.vghost.dairysathiapp.ui.settings.SettingsState
import com.vghost.dairysathiapp.ui.settings.SettingsTestTags
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import com.vghost.dairysathiapp.ui.theme.NightVisionColors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

private class InMemoryDisplayCache(
    initial: BarnDisplaySnapshot = BarnDisplaySnapshot()
) : BarnDisplayCache {
    @Volatile
    private var snapshot: BarnDisplaySnapshot = initial

    override suspend fun readSnapshot(): BarnDisplaySnapshot = snapshot

    override suspend fun writeSnapshot(snapshot: BarnDisplaySnapshot) {
        this.snapshot = snapshot
    }

    override suspend fun writeTheme(preference: BarnThemePreference) {
        snapshot = snapshot.copy(themePreference = preference, isCacheHydrated = true)
    }

    override suspend fun writeLocale(locale: BarnLocale) {
        snapshot = snapshot.copy(locale = locale, isCacheHydrated = true)
    }

    override suspend fun writeFabSize(fabSize: FabSize) {
        snapshot = snapshot.copy(fabSize = fabSize, isCacheHydrated = true)
    }

    override suspend fun writeFormMode(formMode: FormMode) {
        snapshot = snapshot.copy(formMode = formMode, isCacheHydrated = true)
    }

    override suspend fun writeOnboardingCompleted(completed: Boolean) {
        snapshot = snapshot.copy(onboardingCompleted = completed, isCacheHydrated = true)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class SettingsDisplayAndDigitsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val indicDigitRegex = Regex("[૦-૯०-९]")

    private fun allBarnStringKeys(): List<String> =
        BarnStringKeys::class.java.declaredFields
            .filter { it.type == String::class.java && java.lang.reflect.Modifier.isStatic(it.modifiers) }
            .map { it.get(null) as String }

    private fun relativeLuminance(color: androidx.compose.ui.graphics.Color): Double {
        fun channel(v: Float): Double =
            if (v <= 0.03928f) v / 12.92 else Math.pow(((v + 0.055) / 1.055), 2.4)
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }

    private fun contrastRatio(
        fg: androidx.compose.ui.graphics.Color,
        bg: androidx.compose.ui.graphics.Color
    ): Double {
        val l1 = maxOf(relativeLuminance(fg), relativeLuminance(bg))
        val l2 = minOf(relativeLuminance(fg), relativeLuminance(bg))
        return (l1 + 0.05) / (l2 + 0.05)
    }

    @Test
    fun barnStrings_emitsZeroIndicDigitsAcrossAllLocales() {
        val keys = allBarnStringKeys()
        assertTrue(keys.isNotEmpty())
        val offenders = mutableListOf<String>()
        for (locale in BarnLocale.entries) {
            for (key in keys) {
                val text = BarnStrings.resolve(key, locale).text
                if (indicDigitRegex.containsMatchIn(text)) {
                    offenders.add("${locale.tag}:$key=$text")
                }
            }
        }
        assertTrue("Expected zero Indic digits in BarnStrings, found: $offenders", offenders.isEmpty())
        assertEquals("<30દિ શિંગડા", BarnStrings.resolve(BarnStringKeys.HOME_KPI_DEHORNING, BarnLocale.GU).text)
        assertTrue(BarnStrings.resolve(BarnStringKeys.NAV_TRASH, BarnLocale.GU).text.contains("30-"))
        assertTrue(
            BarnStrings.resolve(BarnStringKeys.HEAT_AI_WINDOW_NIGHT_SHIFT, BarnLocale.GU).text.contains("06:00–07:00")
        )
    }

    @Test
    fun settingsAppearance_guAndHiContainZeroRawEnglishEnumKeysAndRenderLocalizedPreviewAt150Percent() {
        val forbidden = listOf(
            "Theme, Language & Controls",
            "AUTO_SCHEDULE",
            "SUNLIGHT_FLAT",
            "NIGHT_VISION",
            "STANDARD",
            "gu-IN",
            "hi-IN",
            "en-IN",
            "FAB:",
            "Form:"
        )
        var currentLocale by mutableStateOf(BarnLocale.GU)
        var currentTheme by mutableStateOf(BarnThemePreference.AUTO_SCHEDULE)

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)) {
                BarnTheme(ThemeScheduleResolver.resolve(currentTheme)) {
                    BarnLocalizationProvider(currentLocale) {
                        SettingsScreenContent(
                            state = SettingsState(
                                activeThemePreference = currentTheme,
                                activeResolvedTheme = ThemeScheduleResolver.resolve(currentTheme)
                            ),
                            onAction = { action ->
                                if (action is SettingsAction.SetTheme) currentTheme = action.preference
                                if (action is SettingsAction.SetLocale) currentLocale = action.locale
                            }
                        )
                    }
                }
            }
        }

        for (locale in listOf(BarnLocale.GU, BarnLocale.HI)) {
            composeRule.runOnIdle { currentLocale = locale }
            composeRule.waitForIdle()

            for (raw in forbidden) {
                val matches = composeRule.onAllNodesWithText(raw, substring = true).fetchSemanticsNodes()
                assertTrue("Found raw English text '$raw' under ${locale.tag}", matches.isEmpty())
            }

            composeRule.onNodeWithTag(SettingsTestTags.PREVIEW_CARD).performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag(SettingsTestTags.PREVIEW_TAG).assertIsDisplayed()
            composeRule.onNodeWithText("GJ-18-042", substring = true).assertIsDisplayed()
            composeRule.onNodeWithTag(SettingsTestTags.PREVIEW_CURRENCY).assertIsDisplayed()
            composeRule.onNodeWithText("₹1,50,000", substring = true).assertIsDisplayed()
            composeRule.onNodeWithTag(SettingsTestTags.PREVIEW_KPI).assertIsDisplayed()
            composeRule.onNodeWithText("12", substring = true).assertIsDisplayed()
            composeRule.onNodeWithTag(SettingsTestTags.PREVIEW_BADGE).assertIsDisplayed()
            val expectedBadge = BarnStrings.resolve(BarnStringKeys.SETTINGS_PREVIEW_BADGE_ACTIVE, locale).text
            composeRule.onNodeWithText(expectedBadge, substring = true).assertIsDisplayed()

            BarnThemePreference.entries.forEach { pref ->
                val bounds = composeRule.onNodeWithTag(SettingsTestTags.themeChip(pref))
                    .performScrollTo()
                    .getUnclippedBoundsInRoot()
                assertTrue("Theme chip $pref height < 60.dp: ${bounds.height}", bounds.height >= 60.dp)
            }
            BarnLocale.entries.forEach { loc ->
                val bounds = composeRule.onNodeWithTag(SettingsTestTags.localeChip(loc))
                    .performScrollTo()
                    .getUnclippedBoundsInRoot()
                assertTrue("Locale chip $loc height < 60.dp: ${bounds.height}", bounds.height >= 60.dp)
            }
            FabSize.entries.forEach { sz ->
                val bounds = composeRule.onNodeWithTag(SettingsTestTags.fabSizeChip(sz))
                    .performScrollTo()
                    .getUnclippedBoundsInRoot()
                assertTrue("FAB chip $sz height < 60.dp: ${bounds.height}", bounds.height >= 60.dp)
            }
            FormMode.entries.forEach { fm ->
                val bounds = composeRule.onNodeWithTag(SettingsTestTags.formModeChip(fm))
                    .performScrollTo()
                    .getUnclippedBoundsInRoot()
                assertTrue("Form chip $fm height < 60.dp: ${bounds.height}", bounds.height >= 60.dp)
            }
        }
    }

    @Test
    fun settingsAppearance_livePreviewHotSwapsInPlaceAndNightVisionClearsAaa() {
        var hostTokenRef: Any? = null
        var activePref by mutableStateOf(BarnThemePreference.SUNLIGHT_FLAT)
        var activeLocale by mutableStateOf(BarnLocale.GU)
        var activeResolved by mutableStateOf(BarnThemeMode.SUNLIGHT_FLAT)

        composeRule.setContent {
            val token = remember { Any() }
            hostTokenRef = token
            BarnTheme(activeResolved, activeLocale) {
                BarnLocalizationProvider(activeLocale) {
                    SettingsScreenContent(
                        state = SettingsState(
                            activeThemePreference = activePref,
                            activeResolvedTheme = activeResolved
                        ),
                        onAction = { action ->
                            when (action) {
                                is SettingsAction.SetTheme -> {
                                    activePref = action.preference
                                    activeResolved = ThemeScheduleResolver.resolve(action.preference)
                                }
                                is SettingsAction.SetLocale -> activeLocale = action.locale
                                else -> Unit
                            }
                        }
                    )
                }
            }
        }
        composeRule.waitForIdle()
        val beforeToken = hostTokenRef

        val startNs = System.nanoTime()
        composeRule.onNodeWithTag(SettingsTestTags.themeChip(BarnThemePreference.NIGHT_VISION))
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        val switchMs = (System.nanoTime() - startNs) / 1_000_000.0
        println("SettingsDisplayAndDigitsTest hot-swap recomposition: ${switchMs}ms")

        assertSame("Expected in-place hot-swap without recreating host", beforeToken, hostTokenRef)
        assertEquals(BarnThemePreference.NIGHT_VISION, activePref)
        assertEquals(BarnThemeMode.NIGHT_VISION, activeResolved)

        composeRule.onNodeWithTag(SettingsTestTags.localeChip(BarnLocale.HI))
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        assertEquals(BarnLocale.HI, activeLocale)
        composeRule.onNodeWithTag(SettingsTestTags.PREVIEW_BADGE).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(
            BarnStrings.resolve(BarnStringKeys.SETTINGS_PREVIEW_BADGE_ACTIVE, BarnLocale.HI).text,
            substring = true
        ).assertIsDisplayed()

        // Verify Night Vision palette tokens clear WCAG 2.1 AAA (>= 7:1)
        assertTrue(contrastRatio(NightVisionColors.primaryText, NightVisionColors.tileSurface) >= 7.0)
        assertTrue(contrastRatio(NightVisionColors.primaryCtaContent, NightVisionColors.primaryCtaContainer) >= 7.0)
    }

    @Test
    fun drawerAndQuickActionsSheet_quickThemeSwitchPersistsToRoomAndCache() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = File(context.cacheDir, "t05_quick_switch_${UUID.randomUUID()}.db")
        val db = DairySathiDatabase.buildForTest(context, dbFile)
        val cache = InMemoryDisplayCache(
            BarnDisplaySnapshot(
                themePreference = BarnThemePreference.AUTO_SCHEDULE,
                onboardingCompleted = true,
                isCacheHydrated = true
            )
        )
        val fixedClock = Clock.fixed(Instant.parse("2026-12-19T06:00:00Z"), ZoneOffset.UTC)
        val store = DisplayPreferenceStore(
            db = db,
            displayCache = cache,
            initialSnapshot = BarnDisplaySnapshot(
                themePreference = BarnThemePreference.AUTO_SCHEDULE,
                onboardingCompleted = true,
                isCacheHydrated = true
            ),
            clock = fixedClock
        )
        runBlocking {
            db.farmerDao().upsert(FarmerEntity("f1", "Rameshbhai", null, null, null, 1L, 1L))
            db.preferencesDao().insertIfAbsent(
                UserPreferencesEntity(
                    activeFarmerId = "f1",
                    themeMode = "AUTO_SCHEDULE",
                    onboardingCompleted = true
                )
            )
        }

        var selectedPref by mutableStateOf(BarnThemePreference.AUTO_SCHEDULE)
        var showSheet by mutableStateOf(false)

        composeRule.setContent {
            BarnTheme(ThemeScheduleResolver.resolve(selectedPref, fixedClock)) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    if (!showSheet) {
                        BarnNavigationDrawerContent(
                            farmerId = "f1",
                            ownerName = "રમેશભાઈ",
                            farmSubtitle = "આણંદ",
                            isOffline = true,
                            currentRoute = BarnRoutes.HOME,
                            onNavigate = {},
                            onClose = {},
                            activeThemePreference = selectedPref,
                            onThemePreferenceSelect = { pref ->
                                selectedPref = pref
                                runBlocking { store.updateThemePreference(pref) }
                            }
                        )
                    } else {
                        QuickActionsSheet(
                            actions = DefaultQuickActions,
                            onActionClick = {},
                            onDismiss = { showSheet = false },
                            activeThemePreference = selectedPref,
                            onThemePreferenceSelect = { pref ->
                                selectedPref = pref
                                runBlocking { store.updateThemePreference(pref) }
                            }
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(BarnTestTags.DRAWER_THEME_TOGGLE_ROW).assertIsDisplayed()
        composeRule.onNodeWithTag(BarnTestTags.drawerThemeChip(BarnThemePreference.NIGHT_VISION))
            .performClick()
        composeRule.waitForIdle()

        runBlocking {
            assertEquals("NIGHT_VISION", db.preferencesDao().get()!!.themeMode)
            assertEquals(BarnThemePreference.NIGHT_VISION, cache.readSnapshot().themePreference)
        }

        composeRule.runOnIdle { showSheet = true }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(BarnTestTags.QUICK_ACTIONS_THEME_TOGGLE_ROW).assertIsDisplayed()
        composeRule.onNodeWithTag(BarnTestTags.sheetThemeChip(BarnThemePreference.STANDARD))
            .performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { showSheet = false }
        composeRule.waitForIdle()

        runBlocking {
            assertEquals("STANDARD", db.preferencesDao().get()!!.themeMode)
            assertEquals(BarnThemePreference.STANDARD, cache.readSnapshot().themePreference)
        }

        db.close()
        dbFile.delete()
    }

    @Test
    fun barnText_enFallbackChipWrapsCleanlyAtHighFontScales() {
        var fontScale by mutableStateOf(1.5f)
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = fontScale)) {
                BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                    BarnLocalizationProvider(BarnLocale.GU) {
                        Box(modifier = Modifier.width(180.dp)) {
                            BarnText(textKey = BarnStringKeys.EN_FALLBACK_PROBE)
                        }
                    }
                }
            }
        }
        for (scale in listOf(1.5f, 2.0f)) {
            composeRule.runOnIdle { fontScale = scale }
            composeRule.waitForIdle()
            val badgeBounds = composeRule.onNodeWithTag(BarnTestTags.EN_BADGE)
                .assertIsDisplayed()
                .getUnclippedBoundsInRoot()
            assertTrue("EN badge width <= 0 at scale $scale", badgeBounds.width > 0.dp)
            assertTrue("EN badge clipped past 360.dp at scale $scale: ${badgeBounds.right}", badgeBounds.right <= 360.dp)
            assertFalse(
                "EN badge should not overlap empty bounds",
                badgeBounds.height <= 0.dp
            )
        }
    }
}
