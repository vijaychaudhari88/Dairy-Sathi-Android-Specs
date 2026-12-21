package com.vghost.dairysathiapp.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.backup.LocalBackupManager
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomAppLockRepository
import com.vghost.dairysathiapp.data.repository.RoomOnboardingRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.DehorningEligibility
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.DefaultPhoneticSearchMatcher
import com.vghost.dairysathiapp.ui.animals.AnimalDetailAction
import com.vghost.dairysathiapp.ui.animals.AnimalDetailScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalDetailTestTags
import com.vghost.dairysathiapp.ui.animals.AnimalDetailViewModel
import com.vghost.dairysathiapp.ui.home.HomeScreenContent
import com.vghost.dairysathiapp.ui.home.HomeTestTags
import com.vghost.dairysathiapp.ui.home.HomeViewModel
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.settings.SettingsAction
import com.vghost.dairysathiapp.ui.settings.SettingsScreenContent
import com.vghost.dairysathiapp.ui.settings.SettingsTestTags
import com.vghost.dairysathiapp.ui.settings.SettingsViewModel
import com.vghost.dairysathiapp.ui.stubs.BreedingHealthStubScreen
import com.vghost.dairysathiapp.ui.stubs.EvpGuideStubScreen
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class ProfileHomeAndSettingsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private lateinit var animalRepo: RoomAnimalRepository
    private lateinit var shedRepo: RoomShedRepository
    private lateinit var onboardingRepo: RoomOnboardingRepository
    private lateinit var appLockRepo: RoomAppLockRepository
    private lateinit var backupManager: LocalBackupManager
    private val farmerId = FarmerId("guest_t08_farmer")
    private val todayEpochDay = LocalDate.now().toEpochDay()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        animalRepo = RoomAnimalRepository(db, DefaultPhoneticSearchMatcher())
        shedRepo = RoomShedRepository(db)
        onboardingRepo = RoomOnboardingRepository(db)
        appLockRepo = RoomAppLockRepository(db)
        backupManager = LocalBackupManager(
            db = db,
            backupsRootDir = File(context.cacheDir, "t08_backups_${System.nanoTime()}"),
            photosRootDir = File(context.cacheDir, "t08_photos_${System.nanoTime()}")
        )

        runBlocking {
            val now = System.currentTimeMillis()
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerId.value,
                    ownerName = "Rameshbhai",
                    farmName = "Patel Dairy",
                    village = "Anand",
                    coopName = "Amul",
                    createdAt = now,
                    updatedAt = now
                )
            )
            db.preferencesDao().upsert(
                UserPreferencesEntity(
                    prefId = 1,
                    activeFarmerId = farmerId.value,
                    localeCode = "en-IN",
                    themeMode = "SUNLIGHT_FLAT",
                    onboardingCompleted = true
                )
            )
            db.shedDao().upsert(
                ShedEntity(
                    shedId = "shed_north",
                    farmerId = farmerId.value,
                    name = "North Shed",
                    description = "Milking cows",
                    sortOrder = 0
                )
            )
            db.shedDao().upsert(
                ShedEntity(
                    shedId = "shed_empty",
                    farmerId = farmerId.value,
                    name = "Empty Shed",
                    description = null,
                    sortOrder = 1
                )
            )
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun sampleAnimal(
        id: String,
        name: String,
        tag: String?,
        species: Species = Species.COW,
        sex: Sex = Sex.FEMALE,
        repro: ReproStatus? = ReproStatus.MILKING,
        dobEpochDay: Long? = todayEpochDay - 500L,
        status: AnimalStatus = AnimalStatus.ACTIVE,
        isQuarantined: Boolean = false,
        withdrawalEndEpochDay: Long? = null,
        shedId: ShedId? = ShedId("shed_north"),
        motherId: AnimalId? = null,
        fatherId: AnimalId? = null,
        acquisitionType: AcquisitionType = AcquisitionType.BORN,
        purchaseDateEpochDay: Long? = null
    ) = Animal(
        animalId = AnimalId(id),
        farmerId = farmerId,
        tagNumber = tag,
        previousTags = emptyList(),
        name = name,
        species = species,
        breed = if (species == Species.COW) "Gir" else "Murrah",
        sex = sex,
        ageEstimatorMode = if (dobEpochDay != null) AgeEstimatorMode.ACTUAL else AgeEstimatorMode.AGE_GROUP,
        dobEpochDay = dobEpochDay,
        ageGroup = if (dobEpochDay == null) AgeGroup.ADULT else null,
        lactationNumber = null,
        motherId = motherId,
        fatherId = fatherId,
        shedId = shedId,
        reproStatus = if (sex == Sex.MALE) null else repro,
        isQuarantined = isQuarantined,
        withdrawalEndEpochDay = withdrawalEndEpochDay,
        acquisitionType = acquisitionType,
        purchaseDateEpochDay = purchaseDateEpochDay,
        isGrandfatheredStored = false,
        photoPath = null,
        status = status,
        createdAtEpochMs = 1_000L,
        updatedAtEpochMs = 2_000L
    )

    @Test
    fun sevenCardProfile_rendersActiveFemale_enforcesMaleAndArchivedLocks_andSoftDeletes() {
        val mother = sampleAnimal("a_mom", "Laxmi", "GJ01")
        val cow = sampleAnimal(
            id = "a_ganga",
            name = "Ganga",
            tag = "GJ02",
            species = Species.COW,
            sex = Sex.FEMALE,
            repro = ReproStatus.PREGNANT,
            dobEpochDay = null, // triggers UNKNOWN_REQUIRES_DOB
            isQuarantined = true,
            withdrawalEndEpochDay = todayEpochDay + 3L,
            motherId = mother.animalId,
            acquisitionType = AcquisitionType.PURCHASED,
            purchaseDateEpochDay = todayEpochDay - 10L // grandfathered >7d
        )
        val bull = sampleAnimal(
            id = "a_bull",
            name = "Raja",
            tag = "GJ03",
            sex = Sex.MALE,
            repro = null
        )
        val archived = sampleAnimal(
            id = "a_arch",
            name = "Shanti",
            tag = "GJ04",
            status = AnimalStatus.ARCHIVED
        )

        runBlocking {
            animalRepo.upsertAnimal(mother)
            animalRepo.upsertAnimal(cow)
            animalRepo.upsertAnimal(bull)
            animalRepo.upsertAnimal(archived)
        }

        val vm = AnimalDetailViewModel(
            farmerId = farmerId,
            animalId = cow.animalId,
            animalRepository = animalRepo,
            shedRepository = shedRepo,
            db = db,
            todayEpochDay = { todayEpochDay }
        )

        composeRule.setContent {
            BarnTheme(BarnThemeMode.NIGHT_VISION) {
                BarnLocalizationProvider(BarnLocale.EN) {
                    AnimalDetailScreenContent(
                        state = vm.state.value,
                        onAction = vm::onAction,
                        onNavigateToAnimal = {},
                        onEditAnimal = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        assertEquals(DehorningEligibility.UNKNOWN_REQUIRES_DOB, vm.state.value.dehorningEligibility)
        assertTrue(vm.state.value.isGrandfathered)
        assertTrue(vm.state.value.isUnderWithdrawal)
        composeRule.onNodeWithTag(AnimalDetailTestTags.CARD_IDENTITY).assertIsDisplayed()
        composeRule.onNodeWithTag(AnimalDetailTestTags.CARD_REPRO).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(AnimalDetailTestTags.DEHORNING_BADGE).performScrollTo().assertIsDisplayed()

        // Male exclusion: Card 5 hidden & repro mutation blocked
        val bullVm = AnimalDetailViewModel(farmerId, bull.animalId, animalRepo, shedRepo, db) { todayEpochDay }
        assertTrue(bullVm.state.value.isMaleExcluded)
        bullVm.onAction(AnimalDetailAction.UpdateReproStatus(ReproStatus.IN_HEAT))
        runBlocking {
            assertEquals(null, db.animalDao().getById(farmerId.value, bull.animalId.value)?.reproStatus)
        }

        // Archived read-only lock: mutations blocked
        val archVm = AnimalDetailViewModel(farmerId, archived.animalId, animalRepo, shedRepo, db) { todayEpochDay }
        assertTrue(archVm.state.value.isReadOnlyArchived)
        archVm.onAction(AnimalDetailAction.ToggleQuarantine)
        runBlocking {
            assertFalse(db.animalDao().getById(farmerId.value, archived.animalId.value)!!.isQuarantined)
        }

        // Soft delete moves to TRASHED
        vm.onAction(AnimalDetailAction.ConfirmSoftDelete)
        runBlocking {
            assertEquals(AnimalStatus.TRASHED.name, db.animalDao().getById(farmerId.value, cow.animalId.value)?.status)
        }
    }

    @Test
    fun homeDashboard_computesCensusReproMatrixSortedAlertsAndRecentActivities() {
        val calf = sampleAnimal("h_calf", "Munni", "C01", Species.COW, Sex.FEMALE, ReproStatus.DRY, dobEpochDay = todayEpochDay - 10L)
        val cowHeat = sampleAnimal("h_heat", "Bholi", "C02", Species.COW, Sex.FEMALE, ReproStatus.IN_HEAT)
        val buffQuar = sampleAnimal("h_quar", "Kali", "B01", Species.BUFFALO, Sex.FEMALE, ReproStatus.MILKING, isQuarantined = true)
        val bull = sampleAnimal("h_bull", "Sheru", "M01", Species.COW, Sex.MALE, repro = null)

        runBlocking {
            animalRepo.upsertAnimal(calf)
            animalRepo.upsertAnimal(cowHeat)
            animalRepo.upsertAnimal(buffQuar)
            animalRepo.upsertAnimal(bull)
            db.farmActivityDao().insert(
                FarmActivityEntity(
                    activityId = "act_1",
                    farmerId = farmerId.value,
                    animalId = cowHeat.animalId.value,
                    activityType = "ANIMAL_ADDED",
                    summaryKey = "Bholi (C02) added",
                    summaryArgsJson = null,
                    occurredAt = System.currentTimeMillis()
                )
            )
        }

        val homeVm = HomeViewModel(farmerId, animalRepo, db) { todayEpochDay }
        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.EN) {
                    HomeScreenContent(
                        state = homeVm.state.value,
                        onOpenAnimals = {},
                        onOpenAnimalDetail = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val state = homeVm.state.value
        assertEquals(4, state.census.totalActive)
        assertEquals(3, state.census.cows)
        assertEquals(1, state.census.buffaloes)
        assertEquals(3, state.census.females)
        assertEquals(1, state.census.males)
        assertEquals(1, state.census.dehorningEligibleCalves)

        // Female-only repro counts
        assertEquals(1, state.reproMatrix.inHeat)
        assertEquals(1, state.reproMatrix.milking)
        assertEquals(1, state.reproMatrix.dry)

        // Red (Kali quarantine) -> Orange (Munni <30d calf) -> Yellow (Bholi heat)
        assertEquals(listOf("h_quar", "h_calf", "h_heat"), state.alerts.map { it.animalId.value })

        composeRule.onNodeWithTag(HomeTestTags.WIDGET_CENSUS).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_REPRO_MATRIX).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_ALERTS).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_ACTIVITIES).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun settings_crudShedsThemeLocaleQuickActionMinThreeAndStubsWork() {
        val activeAnimal = sampleAnimal("s_1", "Gauri", "S01", shedId = ShedId("shed_north"))
        runBlocking { animalRepo.upsertAnimal(activeAnimal) }

        val settingsVm = SettingsViewModel(
            farmerId = farmerId,
            onboardingRepo = onboardingRepo,
            shedRepo = shedRepo,
            appLockRepo = appLockRepo,
            backupManager = backupManager,
            db = db
        )

        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.EN) {
                    SettingsScreenContent(
                        state = settingsVm.state.value,
                        onAction = settingsVm::onAction
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Block deleting shed with active animals
        settingsVm.onAction(SettingsAction.DeleteShed(ShedId("shed_north")))
        assertTrue(settingsVm.state.value.shedError != null)

        // Allow deleting empty shed
        settingsVm.onAction(SettingsAction.DeleteShed(ShedId("shed_empty")))
        runBlocking {
            assertTrue(db.shedDao().getById("shed_empty")!!.isDeleted)
        }

        // Theme & Locale hot-swap (including AUTO_SCHEDULE & STANDARD persistence)
        settingsVm.onAction(SettingsAction.SetTheme(BarnThemePreference.AUTO_SCHEDULE))
        runBlocking {
            assertEquals("AUTO_SCHEDULE", db.preferencesDao().get()!!.themeMode)
        }
        settingsVm.onAction(SettingsAction.SetTheme(BarnThemePreference.STANDARD))
        runBlocking {
            assertEquals("STANDARD", db.preferencesDao().get()!!.themeMode)
        }
        settingsVm.onAction(SettingsAction.SetTheme(BarnThemePreference.NIGHT_VISION))
        settingsVm.onAction(SettingsAction.SetLocale(BarnLocale.GU))
        settingsVm.onAction(SettingsAction.SetFabSize(FabSize.LARGE))
        runBlocking {
            val prefs = db.preferencesDao().get()!!
            assertEquals("NIGHT_VISION", prefs.themeMode)
            assertEquals("gu-IN", prefs.localeCode)
            assertEquals("LARGE", prefs.fabSize)
        }
        composeRule.onNodeWithTag(SettingsTestTags.PREVIEW_CARD).performScrollTo().assertIsDisplayed()

        // Enforce >= 3 pinned quick actions
        val initialPinned = settingsVm.state.value.pinnedQuickActions
        assertTrue(initialPinned.size >= 3)
        // Unpin down to 3, then attempting to unpin a 3rd must stay at 3
        settingsVm.onAction(SettingsAction.TogglePinnedQuickAction(initialPinned.last()))
        settingsVm.onAction(SettingsAction.TogglePinnedQuickAction(settingsVm.state.value.pinnedQuickActions.first()))
        assertTrue(settingsVm.state.value.pinnedQuickActions.size >= 3)
    }

    @Test
    fun readOnlyStubs_renderCleanlyWithoutSlice2WriteForms() {
        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.EN) {
                    BreedingHealthStubScreen()
                    EvpGuideStubScreen()
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Breeding & Health (Slice 1 Read-Only)").assertIsDisplayed()
        composeRule.onNodeWithText("NDDB Ethno-Veterinary Practice (EVP) Guide").assertIsDisplayed()
    }
}
