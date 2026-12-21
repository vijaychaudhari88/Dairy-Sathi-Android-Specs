package com.vghost.dairysathiapp.ui

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.health.BulkActionEligibility
import com.vghost.dairysathiapp.domain.health.BulkPreFlightGate
import com.vghost.dairysathiapp.domain.health.ChemicalClass
import com.vghost.dairysathiapp.domain.health.DiseaseTarget
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.ui.animals.AnimalListAction
import com.vghost.dairysathiapp.ui.animals.AnimalListItem
import com.vghost.dairysathiapp.ui.animals.AnimalListScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalListState
import com.vghost.dairysathiapp.ui.animals.AnimalListTestTags
import com.vghost.dairysathiapp.ui.animals.AnimalTab
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.search.OfflineSearchOverlay
import com.vghost.dairysathiapp.ui.search.OfflineSearchState
import com.vghost.dairysathiapp.ui.search.OfflineSearchTestTags
import com.vghost.dairysathiapp.ui.theme.DairySathiTheme
import com.vghost.dairysathiapp.ui.theme.NightVisionColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class T05AnimalListBulkShimmerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val farmerId = FarmerId("farmer_t05")
    private val todayEpochDay = 20_000L

    private fun sampleAnimal(
        id: String,
        name: String,
        species: Species = Species.COW,
        status: AnimalStatus = AnimalStatus.ACTIVE,
        reproStatus: ReproStatus = ReproStatus.MILKING,
        isQuarantined: Boolean = false,
        withdrawalEnd: Long? = null
    ) = Animal(
        animalId = AnimalId(id),
        farmerId = farmerId,
        tagNumber = "TAG-$id",
        previousTags = emptyList(),
        name = name,
        species = species,
        breed = if (species == Species.COW) "Gir" else "Murrah",
        sex = Sex.FEMALE,
        ageEstimatorMode = AgeEstimatorMode.AGE_GROUP,
        dobEpochDay = null,
        ageGroup = AgeGroup.ADULT,
        lactationNumber = 2,
        motherId = null,
        fatherId = null,
        shedId = null,
        reproStatus = reproStatus,
        isQuarantined = isQuarantined,
        withdrawalEndEpochDay = withdrawalEnd,
        acquisitionType = AcquisitionType.BORN,
        purchaseDateEpochDay = null,
        isGrandfatheredStored = true,
        photoPath = null,
        status = status,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L
    )

    @Test
    fun quickStatsBar_rendersCountsAndTapTriggersTab() {
        var lastAction: AnimalListAction? = null
        val state = AnimalListState(
            selectedTab = AnimalTab.ALL_ACTIVE,
            totalCount = 5,
            activeCount = 3,
            alertAnimalCount = 1,
            items = listOf(
                AnimalListItem(sampleAnimal("1", "Ganga", isQuarantined = true), AlertSeverity.RED, false)
            )
        )

        composeRule.setContent {
            DairySathiTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT, locale = BarnLocale.EN, useBundledFonts = false) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    AnimalListScreenContent(
                        state = state,
                        onAction = { lastAction = it },
                        onAnimalClick = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag(AnimalListTestTags.QUICK_STAT_TOTAL).assertIsDisplayed().performClick()
        assertEquals(AnimalListAction.SelectTab(AnimalTab.ALL_ACTIVE), lastAction)

        composeRule.onNodeWithTag(AnimalListTestTags.QUICK_STAT_ACTIVE).assertIsDisplayed().performClick()
        assertEquals(AnimalListAction.SelectTab(AnimalTab.ALL_ACTIVE), lastAction)

        composeRule.onNodeWithTag(AnimalListTestTags.QUICK_STAT_ALERTS).assertIsDisplayed().performClick()
        assertEquals(AnimalListAction.ToggleAlertsOnly, lastAction)
    }

    @Test
    fun shimmerSkeletons_renderWhileInitialLoading() {
        val state = AnimalListState(isInitialLoading = true)

        composeRule.setContent {
            DairySathiTheme(themeMode = BarnThemeMode.NIGHT_VISION, locale = BarnLocale.EN, useBundledFonts = false) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    AnimalListScreenContent(
                        state = state,
                        onAction = {},
                        onAnimalClick = {}
                    )
                }
            }
        }

        val skeletons = composeRule.onAllNodesWithTag(AnimalListTestTags.SHIMMER_SKELETON).fetchSemanticsNodes()
        assertTrue("Expected shimmer skeletons to render, got ${skeletons.size}", skeletons.size in 3..8)
        assertEquals(0xFF1A0505.toInt(), NightVisionColors.shimmerBase.toArgbCompat())
        assertEquals(0xFF3B0A0A.toInt(), NightVisionColors.shimmerHighlight.toArgbCompat())
    }

    @Test
    fun bulkSelectionBar_rendersAndShowsVaccinateDewormOnly() {
        val state = AnimalListState(
            isSelectionMode = true,
            selectedIds = setOf(AnimalId("1")),
            items = listOf(
                AnimalListItem(sampleAnimal("1", "Ganga"), null, false)
            )
        )

        composeRule.setContent {
            DairySathiTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT, locale = BarnLocale.EN, useBundledFonts = false) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    AnimalListScreenContent(
                        state = state,
                        onAction = {},
                        onAnimalClick = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag(AnimalListTestTags.BULK_BAR).assertIsDisplayed()
        composeRule.onNodeWithTag(AnimalListTestTags.BULK_VACCINATE).assertIsDisplayed().assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(AnimalListTestTags.BULK_DEWORM).assertIsDisplayed().assertHeightIsAtLeast(60.dp)
    }

    @Test
    fun bulkPreFlightGate_blocksPprForCowAndAlbendazoleForEarlyPregnantAndArchived() {
        val pprCow = BulkPreFlightGate.evaluateVaccination(
            status = AnimalStatus.ACTIVE,
            species = Species.COW,
            sex = Sex.FEMALE,
            ageDays = 400,
            reproStatus = ReproStatus.MILKING,
            diseaseTarget = DiseaseTarget.PPR,
            administeredEpochDay = todayEpochDay,
            expiryEpochDay = todayEpochDay + 100,
            daysSinceLastSameTarget = null,
            hasPriorBrucellosis = false
        )
        assertTrue(pprCow is BulkActionEligibility.Blocked && pprCow.code == "PPR_BUFFALO_ONLY")

        val archived = BulkPreFlightGate.evaluateVaccination(
            status = AnimalStatus.ARCHIVED,
            species = Species.BUFFALO,
            sex = Sex.FEMALE,
            ageDays = 400,
            reproStatus = ReproStatus.OPEN,
            diseaseTarget = DiseaseTarget.PPR,
            administeredEpochDay = todayEpochDay,
            expiryEpochDay = todayEpochDay + 100,
            daysSinceLastSameTarget = null,
            hasPriorBrucellosis = false
        )
        assertTrue(archived is BulkActionEligibility.Blocked && archived.code == "ANIMAL_ARCHIVED")

        val albendazoleEarly = BulkPreFlightGate.evaluateDeworming(
            status = AnimalStatus.ACTIVE,
            anthelminticName = "Albendazole 2.5%",
            chemicalClass = ChemicalClass.BENZIMIDAZOLES,
            previousChemicalClass = null,
            reproStatus = ReproStatus.PREGNANT,
            daysPostAi = 30,
            administeredEpochDay = todayEpochDay,
            expiryEpochDay = todayEpochDay + 100
        )
        assertTrue(albendazoleEarly is BulkActionEligibility.Blocked && albendazoleEarly.code == "ALBENDAZOLE_EARLY_PREGNANCY")

        val shares = BulkPreFlightGate.splitCostPaise(1000L, 3)
        assertEquals(listOf(334L, 333L, 333L), shares)
        assertEquals(1000L, shares.sum())
    }

    @Test
    fun offlineSearchOverlay_rendersVoiceAndQrSlice6Stubs() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            DairySathiTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT, locale = BarnLocale.EN, useBundledFonts = false) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    OfflineSearchOverlay(
                        state = OfflineSearchState(isOpen = true),
                        onAction = {},
                        onSelectAnimal = {}
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(100)

        composeRule.onNodeWithTag(OfflineSearchTestTags.VOICE_STUB).assertIsDisplayed().assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(OfflineSearchTestTags.QR_STUB).assertIsDisplayed().assertHeightIsAtLeast(60.dp)
    }

    @Test
    fun barnStrings_hasT05KeysAcrossAllThreeLocales() {
        val keys = listOf(
            BarnStringKeys.LIST_STAT_TOTAL,
            BarnStringKeys.LIST_STAT_ACTIVE,
            BarnStringKeys.LIST_STAT_ALERTS,
            BarnStringKeys.LIST_BULK_SELECT,
            BarnStringKeys.LIST_BULK_VACCINATE,
            BarnStringKeys.LIST_BULK_DEWORM,
            BarnStringKeys.LIST_EMPTY_ADD_FIRST,
            BarnStringKeys.SEARCH_VOICE_SLICE6_STUB,
            BarnStringKeys.SEARCH_QR_SLICE6_STUB
        )
        BarnLocale.values().forEach { locale ->
            keys.forEach { key ->
                val resolved = BarnStrings.resolve(key, locale)
                assertFalse("Missing translation for $key in $locale", resolved.text.isBlank())
            }
        }
    }

    private fun androidx.compose.ui.graphics.Color.toArgbCompat(): Int {
        val a = (alpha * 255f + 0.5f).toInt()
        val r = (red * 255f + 0.5f).toInt()
        val g = (green * 255f + 0.5f).toInt()
        val b = (blue * 255f + 0.5f).toInt()
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
}
