package com.vghost.dairysathiapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.vghost.dairysathiapp.domain.health.Alert19EpidemicEvaluator
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.DashboardLayoutCodec
import com.vghost.dairysathiapp.domain.model.DashboardSectionId
import com.vghost.dairysathiapp.domain.model.DashboardViewMode
import com.vghost.dairysathiapp.domain.model.FabPosition
import com.vghost.dairysathiapp.ui.home.HerdCensusSummary
import com.vghost.dairysathiapp.ui.home.HomeScreenContent
import com.vghost.dairysathiapp.ui.home.HomeState
import com.vghost.dairysathiapp.ui.home.HomeTestTags
import com.vghost.dairysathiapp.ui.home.ReproMatrixSummary
import com.vghost.dairysathiapp.ui.settings.SettingsScreenContent
import com.vghost.dairysathiapp.ui.settings.SettingsState
import com.vghost.dairysathiapp.ui.settings.SettingsTestTags
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class T04DashboardAndPrefsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun alert19EpidemicBanner_activeAt3Losses_hiddenAt2OrDeleted() {
        val today = 20_000L
        assertFalse(
            Alert19EpidemicEvaluator.isEpidemicAlertActive(
                losses = listOf(
                    Alert19EpidemicEvaluator.PregnancyLossSample(today - 5L),
                    Alert19EpidemicEvaluator.PregnancyLossSample(today - 10L)
                ),
                todayEpochDay = today
            )
        )
        assertFalse(
            Alert19EpidemicEvaluator.isEpidemicAlertActive(
                losses = listOf(
                    Alert19EpidemicEvaluator.PregnancyLossSample(today - 5L),
                    Alert19EpidemicEvaluator.PregnancyLossSample(today - 10L),
                    Alert19EpidemicEvaluator.PregnancyLossSample(today - 15L, isDeleted = true)
                ),
                todayEpochDay = today
            )
        )
        assertTrue(
            Alert19EpidemicEvaluator.isEpidemicAlertActive(
                losses = listOf(
                    Alert19EpidemicEvaluator.PregnancyLossSample(today - 5L),
                    Alert19EpidemicEvaluator.PregnancyLossSample(today - 10L),
                    Alert19EpidemicEvaluator.PregnancyLossSample(today - 29L)
                ),
                todayEpochDay = today
            )
        )
    }

    @Test
    fun dashboardLayoutCodec_enforcesMin2VisibleSections_andReordersDeterministically() {
        val defaults = DashboardLayoutCodec.defaultLayout()
        assertEquals(8, defaults.size)
        assertTrue(defaults.all { it.visible })

        val movedUp = DashboardLayoutCodec.moveUp(defaults, DashboardSectionId.FERTILITY_SUMMARY)
        assertEquals(DashboardSectionId.FERTILITY_SUMMARY, movedUp[0].id)
        assertEquals(DashboardSectionId.HERD_SUMMARY, movedUp[1].id)

        val movedDown = DashboardLayoutCodec.moveDown(movedUp, DashboardSectionId.FERTILITY_SUMMARY)
        assertEquals(DashboardSectionId.HERD_SUMMARY, movedDown[0].id)

        var reduced = defaults
        for (i in 0 until 6) {
            val next = DashboardLayoutCodec.toggleVisibility(reduced, defaults[i].id)
            assertNotNull(next)
            reduced = next!!
        }
        assertEquals(2, reduced.count { it.visible })
        // Trying to hide a 7th section must be rejected cleanly
        val rejected = DashboardLayoutCodec.toggleVisibility(reduced, defaults[6].id)
        assertNull(rejected)

        val encoded = DashboardLayoutCodec.encode(movedUp)
        val decoded = DashboardLayoutCodec.decode(encoded)
        assertEquals(movedUp, decoded)
    }

    @Test
    fun homeScreen_rendersAlert19Banner_andGatedSlice456Sections() {
        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.NIGHT_VISION) {
                HomeScreenContent(
                    state = HomeState(
                        census = HerdCensusSummary(totalActive = 1, cows = 1, females = 1),
                        reproMatrix = ReproMatrixSummary(pregnant = 1, milking = 1),
                        alert19Active = true,
                        dashboardViewMode = DashboardViewMode.STANDARD,
                        dashboardLayout = DashboardLayoutCodec.defaultLayout(),
                        isLoading = false
                    ),
                    onOpenAnimals = {},
                    onOpenAnimalDetail = {}
                )
            }
        }

        composeRule.onNodeWithTag(HomeTestTags.ALERT_19_BANNER).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.sectionTag(DashboardSectionId.HERD_SUMMARY)).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.sectionTag(DashboardSectionId.QUICK_INSIGHTS)).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.sectionTag(DashboardSectionId.QUICK_STATS)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settingsScreen_rendersDistinctDashboardPreferences_andResetButton() {
        var resetClicked = false
        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                SettingsScreenContent(
                    state = SettingsState(
                        dashboardViewMode = DashboardViewMode.STANDARD,
                        dashboardLayout = DashboardLayoutCodec.defaultLayout(),
                        fabPosition = FabPosition.RIGHT,
                        fabContextAwareness = true
                    ),
                    onAction = { action ->
                        if (action == com.vghost.dairysathiapp.ui.settings.SettingsAction.ResetDashboardLayout) {
                            resetClicked = true
                        }
                    }
                )
            }
        }

        composeRule.onNodeWithTag(SettingsTestTags.SECTION_DASHBOARD_PREFS).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(SettingsTestTags.DASHBOARD_RESET_DEFAULT).performScrollTo().performClick()
        assertTrue(resetClicked)
    }
}
