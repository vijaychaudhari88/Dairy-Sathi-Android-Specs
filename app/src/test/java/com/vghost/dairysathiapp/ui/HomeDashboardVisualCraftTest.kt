package com.vghost.dairysathiapp.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.ui.home.HerdCensusSummary
import com.vghost.dairysathiapp.ui.home.HomeScreenContent
import com.vghost.dairysathiapp.ui.home.HomeState
import com.vghost.dairysathiapp.ui.home.HomeTestTags
import com.vghost.dairysathiapp.ui.home.ReproMatrixSummary
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class HomeDashboardVisualCraftTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sunlightFlat_gujarati_w360dp_quickActionsAndEmptyCta_meet60dp() {
        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                CompositionLocalProvider(LocalBarnLocale provides BarnLocale.GU) {
                    HomeScreenContent(
                        state = HomeState(
                            census = HerdCensusSummary(totalActive = 1, cows = 1, females = 1),
                            reproMatrix = ReproMatrixSummary()
                        ),
                        onOpenAnimals = {},
                        onOpenAnimalDetail = {},
                        onAddAnimal = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag(HomeTestTags.QUICK_ACTIONS_STRIP).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.QUICK_ACTION_ADD_ANIMAL)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(HomeTestTags.QUICK_ACTION_HEAT)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(HomeTestTags.QUICK_ACTION_HEALTH)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(HomeTestTags.ACTIVITIES_EMPTY_CTA)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun nightVision_hindi_w412dp_1_5xScale_rendersWithoutClipping() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = 1.5f),
                LocalBarnLocale provides BarnLocale.HI
            ) {
                BarnTheme(themeMode = BarnThemeMode.NIGHT_VISION) {
                    HomeScreenContent(
                        state = HomeState(
                            census = HerdCensusSummary(totalActive = 2, cows = 1, buffaloes = 1, females = 2),
                            reproMatrix = ReproMatrixSummary(milking = 1, pregnant = 1)
                        ),
                        onOpenAnimals = {},
                        onOpenAnimalDetail = {},
                        onAddAnimal = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag(HomeTestTags.QUICK_ACTIONS_STRIP).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_CENSUS).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_REPRO_MATRIX).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_ALERTS).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_ACTIVITIES).assertIsDisplayed()
    }
}
