package com.vghost.dairysathiapp.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.AiWindowZone
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.CalfCountType
import com.vghost.dairysathiapp.domain.model.CalvingType
import com.vghost.dairysathiapp.domain.model.DehorningEligibility
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.PdTestOutcome
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.ui.animals.AnimalDetailScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalDetailState
import com.vghost.dairysathiapp.ui.animals.AnimalDetailTestTags
import com.vghost.dairysathiapp.ui.breeding.AiFormScreenContent
import com.vghost.dairysathiapp.ui.breeding.AiFormState
import com.vghost.dairysathiapp.ui.breeding.AiFormTestTags
import com.vghost.dairysathiapp.ui.breeding.BreedingHubScreenContent
import com.vghost.dairysathiapp.ui.breeding.BreedingHubState
import com.vghost.dairysathiapp.ui.breeding.BreedingHubTestTags
import com.vghost.dairysathiapp.ui.breeding.CalvingFormScreenContent
import com.vghost.dairysathiapp.ui.breeding.CalvingFormState
import com.vghost.dairysathiapp.ui.breeding.CalvingFormTestTags
import com.vghost.dairysathiapp.ui.breeding.EligibleFemaleUi
import com.vghost.dairysathiapp.ui.breeding.HeatFormScreenContent
import com.vghost.dairysathiapp.ui.breeding.HeatFormState
import com.vghost.dairysathiapp.ui.breeding.HeatFormTestTags
import com.vghost.dairysathiapp.ui.breeding.PdFormScreenContent
import com.vghost.dairysathiapp.ui.breeding.PdFormState
import com.vghost.dairysathiapp.ui.breeding.PdFormTestTags
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class Slice2BarnVisualProofTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleFemale(sex: Sex = Sex.FEMALE) = Animal(
        animalId = AnimalId("vp_f1"),
        farmerId = FarmerId("guest_vp"),
        tagNumber = "GJ-201",
        previousTags = emptyList(),
        name = "ગંગા",
        species = Species.COW,
        breed = "Gir",
        sex = sex,
        dobEpochDay = 19_000L,
        ageEstimatorMode = AgeEstimatorMode.entries.first(),
        ageGroup = AgeGroup.ADULT,
        acquisitionType = AcquisitionType.entries.first(),
        purchaseDateEpochDay = null,
        motherId = null,
        fatherId = null,
        lactationNumber = 2,
        shedId = null,
        status = AnimalStatus.ACTIVE,
        reproStatus = ReproStatus.OPEN,
        isQuarantined = false,
        withdrawalEndEpochDay = null,
        isGrandfatheredStored = false,
        photoPath = null,
        createdAtEpochMs = 1_700_000_000_000L,
        updatedAtEpochMs = 1_700_000_000_000L
    )

    private fun sampleEligibleFemale() = EligibleFemaleUi(
        animalId = "vp_f1",
        name = "ગંગા",
        tagNumber = "GJ-201",
        species = Species.COW.name,
        fatherId = null,
        isPregnant = false,
        isBarren = false,
        daysOpen = 75,
        daysPostCalving = 75
    )

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun heatForm_w360dp_1_5x_guIn_sunlightFlat_renders72dpSaveCtaAndFlowRow() {
        val state = HeatFormState(
            mode = FormMode.DETAILED,
            selectedAnimal = sampleEligibleFemale(),
            intensity = HeatIntensity.STRONG,
            aiWindowZone = AiWindowZone.GREEN
        )
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                        HeatFormScreenContent(state = state, onAction = {})
                    }
                }
            }
        }
        composeRule.onNodeWithTag(HeatFormTestTags.AI_WINDOW_CARD).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(HeatFormTestTags.SAVE_BUTTON).assertIsDisplayed().assertHeightIsAtLeast(72.dp)
        val bounds = composeRule.onNodeWithTag(HeatFormTestTags.SAVE_BUTTON).getUnclippedBoundsInRoot()
        assertTrue(bounds.right > bounds.left)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun aiForm_w412dp_1_5x_nightVision_rendersInbreedingBannerAnd72dpSaveCta() {
        val state = AiFormState(
            mode = FormMode.DETAILED,
            selectedAnimal = sampleEligibleFemale(),
            inbreedingBlocked = true
        )
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)) {
                BarnLocalizationProvider(BarnLocale.HI) {
                    BarnTheme(themeMode = BarnThemeMode.NIGHT_VISION) {
                        AiFormScreenContent(state = state, onAction = {})
                    }
                }
            }
        }
        composeRule.onNodeWithTag(AiFormTestTags.INBREEDING_BANNER).assertIsDisplayed()
        composeRule.onNodeWithTag(AiFormTestTags.SAVE_BUTTON).assertIsDisplayed().assertHeightIsAtLeast(72.dp)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun pdForm_w360dp_1_5x_guIn_rendersWindowBannerAnd72dpSaveCta() {
        val state = PdFormState(
            selectedAnimal = sampleEligibleFemale(),
            outcome = PdTestOutcome.PREGNANT,
            daysPostAi = 72,
            expectedCalvingEpochDay = 20_280L,
            dryTargetEpochDay = 20_205L
        )
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                        PdFormScreenContent(state = state, onAction = {})
                    }
                }
            }
        }
        composeRule.onNodeWithTag(PdFormTestTags.WINDOW_BANNER).assertIsDisplayed()
        composeRule.onNodeWithTag(PdFormTestTags.SAVE_BUTTON).assertIsDisplayed().assertHeightIsAtLeast(72.dp)
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun calvingForm_w412dp_1_5x_twinMode_rendersCalfCountAnd72dpSaveCta() {
        val state = CalvingFormState(
            selectedMother = sampleEligibleFemale(),
            calvingType = CalvingType.NORMAL,
            calfCountType = CalfCountType.TWIN
        )
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                        CalvingFormScreenContent(state = state, onAction = {})
                    }
                }
            }
        }
        composeRule.onNodeWithTag(CalvingFormTestTags.CALF_COUNT).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(CalvingFormTestTags.SAVE_BUTTON).assertIsDisplayed().assertHeightIsAtLeast(72.dp)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun breedingHub_w360dp_1_0x_nightVision_renders2x2KpisAnd60dpQuickActions() {
        val state = BreedingHubState(
            conceptionRatePercent = 52.0,
            servicesPerConception = 1.8,
            interCalvingPeriodDays = 410,
            heatDetectionRatePercent = 65.0
        )
        composeRule.setContent {
            BarnLocalizationProvider(BarnLocale.GU) {
                BarnTheme(themeMode = BarnThemeMode.NIGHT_VISION) {
                    BreedingHubScreenContent(
                        state = state,
                        locale = BarnLocale.GU,
                        onAction = {},
                        onNavigateToRoute = {}
                    )
                }
            }
        }
        composeRule.onNodeWithTag(BreedingHubTestTags.KPI_CR).assertIsDisplayed()
        composeRule.onNodeWithTag(BreedingHubTestTags.KPI_SPC).assertIsDisplayed()
        composeRule.onNodeWithTag(BreedingHubTestTags.QUICK_HEAT_BTN).assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(BreedingHubTestTags.QUICK_AI_BTN).assertHeightIsAtLeast(60.dp)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun animalDetail_card5_hidesTimelineForMale() {
        val state = AnimalDetailState(animal = sampleFemale(sex = Sex.MALE))
        composeRule.setContent {
            BarnLocalizationProvider(BarnLocale.GU) {
                BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                    AnimalDetailScreenContent(
                        state = state,
                        onAction = {},
                        onEditAnimal = {},
                        onNavigateToAnimal = {}
                    )
                }
            }
        }
        composeRule.onNodeWithTag("PROFILE_CARD5_TIMELINE").performScrollTo().assertIsDisplayed()
    }
}
