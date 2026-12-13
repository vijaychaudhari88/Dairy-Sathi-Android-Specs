package com.vghost.dairysathiapp.ui

import android.content.Context
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.HeatRecordEntity
import com.vghost.dairysathiapp.data.local.entity.ProductionStatusEntity
import com.vghost.dairysathiapp.data.repository.BreedingRepositoryImpl
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarrenReason
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.ProductionDimension
import com.vghost.dairysathiapp.domain.model.ProductionStage
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.PhoneticSearchMatcher
import com.vghost.dairysathiapp.ui.animals.AnimalDetailScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalDetailViewModel
import com.vghost.dairysathiapp.ui.breeding.BreedingHubScreenContent
import com.vghost.dairysathiapp.ui.breeding.BreedingHubTestTags
import com.vghost.dairysathiapp.ui.breeding.BreedingHubViewModel
import com.vghost.dairysathiapp.ui.home.HomeViewModel
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp")
class BreedingHubProfileAndAlertsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: DairySathiDatabase
    private lateinit var breedingRepo: BreedingRepositoryImpl
    private lateinit var animalRepo: RoomAnimalRepository
    private lateinit var shedRepo: RoomShedRepository

    private val farmerId = FarmerId("farmer-t07")
    private val todayEpochDay = 20_500L
    private val nowUtcMs = todayEpochDay * 86_400_000L + 36_000_000L

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()
        breedingRepo = BreedingRepositoryImpl(db)
        animalRepo = RoomAnimalRepository(
            db,
            object : PhoneticSearchMatcher {
                override fun buildPhoneticTokens(name: String, tagNumber: String?, previousTags: List<String>, breed: String) = ""
                override fun transliterateLatinToIndicKeys(latinQuery: String) = emptyList<String>()
                override fun boundedLevenshteinDistance(a: String, b: String, maxDistance: Int): Int? = null
            }
        )
        shedRepo = RoomShedRepository(db)

        runBlocking {
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerId.value,
                    ownerName = "Ramesh Patel",
                    farmName = "Anand Farm",
                    village = "Anand",
                    coopName = "Amul",
                    createdAt = nowUtcMs,
                    updatedAt = nowUtcMs
                )
            )
            db.animalDao().insert(
                AnimalEntity(
                    animalId = "cow-1",
                    farmerId = farmerId.value,
                    tagNumber = "GJ-101",
                    name = "Ganga",
                    species = Species.COW.name,
                    breed = "Gir",
                    sex = Sex.FEMALE.name,
                    dobEpochDay = todayEpochDay - 1_500L,
                    ageEstimatorMode = AgeEstimatorMode.entries.first().name,
                    ageGroup = AgeGroup.ADULT.name,
                    lactationNumber = 2,
                    shedId = null,
                    reproStatus = ReproStatus.OPEN.name,
                    withdrawalEndEpochDay = null,
                    acquisitionType = "BORN_ON_FARM",
                    purchaseDateEpochDay = null,
                    motherId = null,
                    fatherId = null,
                    photoPath = null,
                    status = AnimalStatus.ACTIVE.name,
                    consecutiveAiFailures = 3,
                    lastCalvingDateEpochDay = todayEpochDay - 400L,
                    dateOfEntryEpochDay = todayEpochDay - 1_500L,
                    createdAt = nowUtcMs,
                    updatedAt = nowUtcMs
                )
            )
            db.animalDao().insert(
                AnimalEntity(
                    animalId = "bull-1",
                    farmerId = farmerId.value,
                    tagNumber = "GJ-999",
                    name = "Raja",
                    species = Species.COW.name,
                    breed = "Gir",
                    sex = Sex.MALE.name,
                    dobEpochDay = todayEpochDay - 1_200L,
                    ageEstimatorMode = AgeEstimatorMode.entries.first().name,
                    ageGroup = AgeGroup.ADULT.name,
                    lactationNumber = 0,
                    shedId = null,
                    reproStatus = null,
                    withdrawalEndEpochDay = null,
                    acquisitionType = "BORN_ON_FARM",
                    purchaseDateEpochDay = null,
                    motherId = null,
                    fatherId = null,
                    photoPath = null,
                    status = AnimalStatus.ACTIVE.name,
                    dateOfEntryEpochDay = todayEpochDay - 1_200L,
                    createdAt = nowUtcMs,
                    updatedAt = nowUtcMs
                )
            )
            db.productionStatusDao().insert(
                ProductionStatusEntity(
                    productionId = "ps-cow1-open",
                    animalId = "cow-1",
                    farmerId = farmerId.value,
                    dimension = ProductionDimension.REPRODUCTION.name,
                    stage = ProductionStage.OPEN.name,
                    isActive = true,
                    createdAt = nowUtcMs,
                    updatedAt = nowUtcMs,
                    userRecordedAt = nowUtcMs,
                    deviceLastModified = nowUtcMs
                )
            )
            db.heatRecordDao().insert(
                HeatRecordEntity(
                    heatId = "heat-auto-1",
                    animalId = "cow-1",
                    farmerId = farmerId.value,
                    heatDateEpochDay = todayEpochDay - 95L,
                    intensity = HeatIntensity.STRONG.name,
                    entryMethod = "AUTO_FROM_AI",
                    serverNormalizedAt = nowUtcMs,
                    createdAt = nowUtcMs,
                    updatedAt = nowUtcMs,
                    userRecordedAt = nowUtcMs,
                    deviceLastModified = nowUtcMs
                )
            )
            db.aiRecordDao().insert(
                AiRecordEntity(
                    aiId = "ai-1",
                    animalId = "cow-1",
                    farmerId = farmerId.value,
                    heatId = "heat-auto-1",
                    aiDateEpochDay = todayEpochDay - 94L,
                    semenType = "CONVENTIONAL",
                    bullType = "LOCAL_BULL",
                    sireId = null,
                    serverNormalizedAt = nowUtcMs,
                    createdAt = nowUtcMs,
                    updatedAt = nowUtcMs,
                    userRecordedAt = nowUtcMs,
                    deviceLastModified = nowUtcMs
                )
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun breedingHub_displaysKpiTiles_barrenWatchlist_andMarkAsBarrenModal() {
        val vm = BreedingHubViewModel(
            farmerId = farmerId,
            breedingRepository = breedingRepo,
            db = db,
            todayEpochDay = { todayEpochDay }
        )
        var navigatedRoute: String? = null
        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                BreedingHubScreenContent(
                    state = vm.state.value,
                    locale = BarnLocale.GU,
                    onAction = vm::onAction,
                    onNavigateToRoute = { navigatedRoute = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(BreedingHubTestTags.KPI_CR).assertIsDisplayed()
        composeRule.onNodeWithTag(BreedingHubTestTags.KPI_SPC).assertIsDisplayed()
        composeRule.onNodeWithTag(BreedingHubTestTags.KPI_ICP).assertIsDisplayed()
        composeRule.onNodeWithTag(BreedingHubTestTags.KPI_HDR).assertIsDisplayed()

        composeRule.onNodeWithTag(BreedingHubTestTags.QUICK_HEAT_BTN).assertHeightIsAtLeast(60.dp).performClick()
        assertEquals(BarnRoutes.HEAT_FORM, navigatedRoute)

        composeRule.waitUntil(3_000L) { vm.state.value.watchlist.isNotEmpty() }
        composeRule.onNodeWithTag(BreedingHubTestTags.WATCHLIST).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(BreedingHubTestTags.MARK_BARREN_BTN).performScrollTo().performClick()
        composeRule.onNodeWithTag(BreedingHubTestTags.BARREN_CONFIRM_BTN).assertIsNotEnabled()
        composeRule.onNodeWithTag("${BreedingHubTestTags.BARREN_REASON_PREFIX}${BarrenReason.REPEAT_BREEDER.name}").performClick()
        composeRule.onNodeWithTag(BreedingHubTestTags.BARREN_CONFIRM_BTN).assertIsEnabled().assertHeightIsAtLeast(72.dp).performClick()
        composeRule.waitForIdle()

        runBlocking {
            val stages = db.productionStatusDao().getAllForAnimal("cow-1")
            assertTrue(stages.any { it.stage == ProductionStage.BARREN.name && it.isActive })
        }
        vm.close()
    }

    @Test
    fun animalDetail_card5_rendersTimeline_andHidesForMale() {
        val cow = com.vghost.dairysathiapp.domain.model.Animal(
            animalId = AnimalId("cow-1"),
            farmerId = farmerId,
            tagNumber = "GJ-101",
            previousTags = emptyList(),
            name = "Ganga",
            species = Species.COW,
            breed = "Gir",
            sex = Sex.FEMALE,
            dobEpochDay = todayEpochDay - 1_500L,
            ageEstimatorMode = AgeEstimatorMode.entries.first(),
            ageGroup = AgeGroup.ADULT,
            lactationNumber = 2,
            shedId = null,
            reproStatus = ReproStatus.OPEN,
            withdrawalEndEpochDay = null,
            isQuarantined = false,
            isGrandfatheredStored = false,
            acquisitionType = com.vghost.dairysathiapp.domain.model.AcquisitionType.entries.first(),
            purchaseDateEpochDay = null,
            motherId = null,
            fatherId = null,
            photoPath = null,
            status = AnimalStatus.ACTIVE,
            createdAtEpochMs = nowUtcMs,
            updatedAtEpochMs = nowUtcMs
        )
        val timeline = listOf(
            com.vghost.dairysathiapp.domain.model.BreedingTimelineEvent(
                eventId = "heat-auto-1",
                animalId = AnimalId("cow-1"),
                eventType = "HEAT",
                recordedAtEpochDay = todayEpochDay - 95L,
                payloadJson = "{\"isAutoGenerated\":true,\"userConfirmed\":false}"
            ),
            com.vghost.dairysathiapp.domain.model.BreedingTimelineEvent(
                eventId = "ai-1",
                animalId = AnimalId("cow-1"),
                eventType = "AI",
                recordedAtEpochDay = todayEpochDay - 94L,
                payloadJson = "{\"heatRecordMissing\":true}"
            )
        )
        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    AnimalDetailScreenContent(
                        state = com.vghost.dairysathiapp.ui.animals.AnimalDetailState(
                            animal = cow,
                            breedingTimeline = timeline,
                            isMaleExcluded = false
                        ),
                        onAction = {},
                        onNavigateToAnimal = {},
                        onEditAnimal = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("PROFILE_CARD5_TIMELINE").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("TIMELINE_VERIFY_HEAT_heat-auto-1").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun animalDetail_card5_hidesForMale() {

        val bull = com.vghost.dairysathiapp.domain.model.Animal(
            animalId = AnimalId("bull-1"),
            farmerId = farmerId,
            tagNumber = "GJ-999",
            previousTags = emptyList(),
            name = "Raja",
            species = Species.COW,
            breed = "Gir",
            sex = Sex.MALE,
            dobEpochDay = todayEpochDay - 1_200L,
            ageEstimatorMode = AgeEstimatorMode.entries.first(),
            ageGroup = AgeGroup.ADULT,
            lactationNumber = 0,
            shedId = null,
            reproStatus = null,
            withdrawalEndEpochDay = null,
            isQuarantined = false,
            isGrandfatheredStored = false,
            acquisitionType = com.vghost.dairysathiapp.domain.model.AcquisitionType.entries.first(),
            purchaseDateEpochDay = null,
            motherId = null,
            fatherId = null,
            photoPath = null,
            status = AnimalStatus.ACTIVE,
            createdAtEpochMs = nowUtcMs,
            updatedAtEpochMs = nowUtcMs
        )
        composeRule.setContent {
            BarnTheme(BarnThemeMode.NIGHT_VISION) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    AnimalDetailScreenContent(
                        state = com.vghost.dairysathiapp.ui.animals.AnimalDetailState(
                            animal = bull,
                            breedingTimeline = emptyList(),
                            isMaleExcluded = true
                        ),
                        onAction = {},
                        onNavigateToAnimal = {},
                        onEditAnimal = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("PROFILE_CARD5_TIMELINE").fetchSemanticsNodes().size)
    }

    @Test
    fun homeViewModel_evaluatesLiveBreedingAlerts() {
        val snapshot = com.vghost.dairysathiapp.domain.rules.AnimalBreedingSnapshot(
            animalId = AnimalId("cow-1"),
            animalName = "Ganga",
            species = Species.COW,
            sex = Sex.FEMALE,
            lastCalvingEpochDay = todayEpochDay - 400L,
            lastHeatEpochDay = todayEpochDay - 95L,
            lastAiEpochDay = todayEpochDay - 94L,
            consecutiveAiFailures = 3,
            lactationNumber = 2,
            status = AnimalStatus.ACTIVE,
            expectedCalvingEpochDay = null,
            dryTargetEpochDay = null
        )
        val alerts = com.vghost.dairysathiapp.domain.rules.BreedingAlertEvaluator.evaluateAnimalAlerts(snapshot, todayEpochDay)
        assertTrue(alerts.isNotEmpty())
    }
}
