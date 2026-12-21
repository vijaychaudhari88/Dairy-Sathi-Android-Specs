package com.vghost.dairysathiapp.ui

import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.backup.LocalBackupManager
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.DefaultPhoneticSearchMatcher
import com.vghost.dairysathiapp.ui.animals.AnimalListAction
import com.vghost.dairysathiapp.ui.animals.AnimalListScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalListTestTags
import com.vghost.dairysathiapp.ui.animals.AnimalListViewModel
import com.vghost.dairysathiapp.ui.animals.AnimalTab
import com.vghost.dairysathiapp.ui.chrome.BarnScaffold
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.search.OfflineSearchAction
import com.vghost.dairysathiapp.ui.search.OfflineSearchOverlay
import com.vghost.dairysathiapp.ui.search.OfflineSearchTestTags
import com.vghost.dairysathiapp.ui.search.OfflineSearchViewModel
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import com.vghost.dairysathiapp.ui.trash.TrashAction
import com.vghost.dairysathiapp.ui.trash.TrashScreenContent
import com.vghost.dairysathiapp.ui.trash.TrashTestTags
import com.vghost.dairysathiapp.ui.trash.TrashViewModel
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SearchListAndTrashTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private lateinit var animalRepo: RoomAnimalRepository
    private lateinit var shedRepo: RoomShedRepository
    private lateinit var backupManager: LocalBackupManager

    private val farmerId = FarmerId("guest_t07_farmer")
    private val matcher = DefaultPhoneticSearchMatcher()
    private val nowMs = 1_700_000_000_000L
    private val todayEpochDay = 19_675L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        animalRepo = RoomAnimalRepository(db, matcher)
        shedRepo = RoomShedRepository(db)
        backupManager = LocalBackupManager(
            db = db,
            backupsRootDir = File(context.filesDir, "t07_backups_${System.nanoTime()}"),
            photosRootDir = File(context.filesDir, "t07_photos_${System.nanoTime()}"),
            clockMs = { nowMs }
        )

        runBlocking {
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerId.value,
                    ownerName = "Rameshbhai",
                    farmName = "Patel Dairy",
                    village = "Anand",
                    coopName = "Amul",
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            )
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun offlineSearch_1500Animals_phoneticAndFuzzyUnder50ms_excludesTrashed() = runBlocking {
        val bulk = (1..1497).map { idx ->
            val name = "Cow$idx"
            val tag = "C-$idx"
            AnimalEntity(
                animalId = "bulk_$idx",
                farmerId = farmerId.value,
                tagNumber = tag,
                previousTagsJson = "[]",
                previousTagsSearch = "",
                phoneticTokens = matcher.buildPhoneticTokens(name, tag, emptyList(), "Gir"),
                name = name,
                species = Species.COW.name,
                breed = "Gir",
                sex = Sex.FEMALE.name,
                ageEstimatorMode = AgeEstimatorMode.AGE_GROUP.name,
                dobEpochDay = null,
                ageGroup = AgeGroup.ADULT.name,
                lactationNumber = null,
                motherId = null,
                fatherId = null,
                shedId = null,
                reproStatus = ReproStatus.MILKING.name,
                isQuarantined = false,
                withdrawalEndEpochDay = null,
                acquisitionType = AcquisitionType.BORN.name,
                purchaseDateEpochDay = null,
                isGrandfathered = true,
                photoPath = null,
                status = AnimalStatus.ACTIVE.name,
                createdAt = nowMs,
                updatedAt = nowMs
            )
        }
        db.animalDao().insertAll(bulk)

        animalRepo.upsertAnimal(
            sampleAnimal("ganga_gu", "ગંગા", "GJ-101", AnimalStatus.ACTIVE, previousTags = listOf("OLD-77"))
        )
        animalRepo.upsertAnimal(
            sampleAnimal("buffalo_1", "Meena", "BF-202", AnimalStatus.ACTIVE, species = Species.BUFFALO, breed = "Buffalo")
        )
        animalRepo.upsertAnimal(
            sampleAnimal("trashed_1", "GangaTrashed", "GJ-999", AnimalStatus.TRASHED)
        )

        // Latin "ganga" matches Gujarati "ગંગા" in <50ms
        val t0 = System.nanoTime()
        val gangaHits = animalRepo.searchOffline(farmerId, "ganga")
        val elapsedGangaMs = (System.nanoTime() - t0) / 1_000_000L
        assertTrue("Expected ગંગા in hits: $gangaHits", gangaHits.any { it.animalId.value == "ganga_gu" })
        assertFalse(gangaHits.any { it.status == AnimalStatus.TRASHED })
        assertTrue("Expected <50ms, got ${elapsedGangaMs}ms", elapsedGangaMs < 50L)

        // Partial digits "101" match "GJ-101" and "OLD-77" matches previous_tags
        val tagHits = animalRepo.searchOffline(farmerId, "101")
        assertTrue(tagHits.any { it.animalId.value == "ganga_gu" })
        val prevTagHits = animalRepo.searchOffline(farmerId, "OLD-77")
        assertTrue(prevTagHits.any { it.animalId.value == "ganga_gu" })

        // Typo "Buffelo" matches "Buffalo" in <50ms
        val t1 = System.nanoTime()
        val fuzzyHits = animalRepo.searchOffline(farmerId, "Buffelo")
        val elapsedFuzzyMs = (System.nanoTime() - t1) / 1_000_000L
        assertTrue("Expected Meena (Buffalo) in fuzzy hits", fuzzyHits.any { it.animalId.value == "buffalo_1" })
        assertTrue("Expected <50ms, got ${elapsedFuzzyMs}ms", elapsedFuzzyMs < 50L)
    }

    @Test
    fun searchOverlay_headerTrigger_debouncesAndNavigatesToProfile() {
        runBlocking {
            animalRepo.upsertAnimal(sampleAnimal("a1", "Kaveri", "GJ-101", AnimalStatus.ACTIVE))
        }
        val searchVm = OfflineSearchViewModel(farmerId, animalRepo, debounceMs = 0L)
        var navigatedProfileId: String? = null

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    BarnScaffold(
                        currentRoute = BarnRoutes.HOME,
                        titleKey = BarnStringKeys.NAV_HOME,
                        isTopLevel = true,
                        farmerId = farmerId.value,
                        ownerName = "Rameshbhai",
                        farmSubtitle = null,
                        isOffline = true,
                        fabSize = FabSize.NORMAL,
                        pinnedQuickActionIds = emptyList(),
                        onNavigate = {},
                        onBack = {},
                        onSearchClick = { searchVm.onAction(OfflineSearchAction.Open) },
                        onNotificationsClick = {},
                        onFabPrimaryClick = {},
                        onQuickActionClick = {}
                    ) { innerPadding ->
                        OfflineSearchOverlay(
                            state = searchVm.state.value,
                            onAction = searchVm::onAction,
                            onSelectAnimal = { navigatedProfileId = it.value },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag(BarnTestTags.HEADER_SEARCH_BUTTON).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(OfflineSearchTestTags.SEARCH_INPUT).performTextInput("Kaveri")
        composeRule.waitUntil(timeoutMillis = 3_000) {
            searchVm.state.value.results.isNotEmpty()
        }
        composeRule.onNodeWithText("Kaveri (GJ-101)").performClick()
        assertEquals("a1", navigatedProfileId)
    }

    @Test
    fun animalListScreen_tabsPrioritySortAndNightVisionRowHeight() {
        runBlocking {
            animalRepo.upsertAnimal(
                sampleAnimal("a_normal", "Asha", "GJ-01", AnimalStatus.ACTIVE, reproStatus = ReproStatus.MILKING)
            )
            animalRepo.upsertAnimal(
                sampleAnimal("a_red", "Zara", "GJ-02", AnimalStatus.ACTIVE, isQuarantined = true, reproStatus = ReproStatus.DRY)
            )
            animalRepo.upsertAnimal(
                sampleAnimal("a_orange", "Bina", "GJ-03", AnimalStatus.ACTIVE, reproStatus = ReproStatus.IN_HEAT)
            )
            animalRepo.upsertAnimal(
                sampleAnimal("a_arch", "OldCow", "GJ-04", AnimalStatus.ARCHIVED)
            )
        }

        val vm = AnimalListViewModel(
            farmerId = farmerId,
            animalRepository = animalRepo,
            shedRepository = shedRepo,
            currentEpochDay = { todayEpochDay }
        )

        composeRule.waitUntil(timeoutMillis = 3_000) { vm.state.value.items.size == 3 }
        // Priority sort: Red (Zara) -> Orange (Bina) -> Normal (Asha)
        assertEquals(listOf("Zara", "Bina", "Asha"), vm.state.value.items.map { it.animal.name })

        var fabNavigated = false
        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.NIGHT_VISION) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    BarnScaffold(
                        currentRoute = BarnRoutes.ANIMALS,
                        titleKey = BarnStringKeys.NAV_ANIMALS,
                        isTopLevel = true,
                        farmerId = farmerId.value,
                        ownerName = "Rameshbhai",
                        farmSubtitle = null,
                        isOffline = true,
                        fabSize = FabSize.NORMAL,
                        pinnedQuickActionIds = emptyList(),
                        onNavigate = {},
                        onBack = {},
                        onSearchClick = {},
                        onNotificationsClick = {},
                        onFabPrimaryClick = { fabNavigated = true },
                        onQuickActionClick = {}
                    ) { innerPadding ->
                        AnimalListScreenContent(
                            state = vm.state.value,
                            onAction = vm::onAction,
                            onAnimalClick = {},
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag(AnimalListTestTags.row("a_red"))
            .assertIsDisplayed()
            .assertHeightIsAtLeast(72.dp)
        composeRule.onNodeWithText("Zara (GJ-02)").assertIsDisplayed()

        composeRule.onNodeWithTag(BarnTestTags.FAB).performClick()
        assertTrue(fabNavigated)

        vm.onAction(AnimalListAction.SelectTab(AnimalTab.ARCHIVED))
        composeRule.waitForIdle()
        assertEquals(listOf("OldCow"), vm.state.value.items.map { it.animal.name })
    }

    @Test
    fun trashScreen_restoreCollisionAndPermanentDeleteWithPreActionBackup() = runBlocking {
        // Active animal with same name "Gauri" to trigger NameCollision on restore
        animalRepo.upsertAnimal(sampleAnimal("active_gauri", "Gauri", "GJ-500", AnimalStatus.ACTIVE))
        val trashedTarget = sampleAnimal("trash_gauri", "Gauri", "GJ-501", AnimalStatus.ACTIVE)
        animalRepo.upsertAnimal(trashedTarget)
        animalRepo.softDeleteAnimal(farmerId, trashedTarget.animalId, nowMs)

        // Dependent activity to verify ForeignKey.SET_NULL preserves history on permanent purge
        db.farmActivityDao().insert(
            FarmActivityEntity(
                activityId = "act_1",
                farmerId = farmerId.value,
                animalId = trashedTarget.animalId.value,
                activityType = "NOTE",
                summaryKey = "note_checkup",
                summaryArgsJson = "{}",
                occurredAt = nowMs
            )
        )

        val trashVm = TrashViewModel(
            farmerId = farmerId,
            db = db,
            animalRepository = animalRepo,
            backupManager = backupManager,
            clockMs = { nowMs }
        )

        composeRule.waitUntil(timeoutMillis = 3_000) { trashVm.state.value.items.size == 1 }
        assertEquals(30, trashVm.state.value.items.first().remainingDays)

        // Restore triggers NameCollision prompt
        trashVm.onAction(TrashAction.RequestRestore(trashedTarget.animalId))
        composeRule.waitUntil(timeoutMillis = 3_000) {
            trashVm.state.value.pendingRestoreCollision != null
        }

        // Confirm rename restores to ACTIVE
        trashVm.onAction(TrashAction.ConfirmRestoreWithName(trashedTarget.animalId, "Gauri-GJ-501"))
        composeRule.waitUntil(timeoutMillis = 3_000) { trashVm.state.value.items.isEmpty() }

        // Soft delete again and test permanent purge with DELETE / tag confirmation
        animalRepo.softDeleteAnimal(farmerId, trashedTarget.animalId, nowMs)
        trashVm.onAction(TrashAction.Refresh)
        composeRule.waitUntil(timeoutMillis = 3_000) { trashVm.state.value.items.size == 1 }

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    TrashScreenContent(
                        state = trashVm.state.value,
                        onAction = trashVm::onAction
                    )
                }
            }
        }

        composeRule.onNodeWithTag(TrashTestTags.deleteForeverButton(trashedTarget.animalId.value)).performClick()
        composeRule.onNodeWithTag(TrashTestTags.CONFIRM_PURGE_BUTTON).assertIsNotEnabled()
        composeRule.onNodeWithTag(TrashTestTags.DELETE_CONFIRM_INPUT).performTextInput("DELETE")
        composeRule.onNodeWithTag(TrashTestTags.CONFIRM_PURGE_BUTTON).assertIsEnabled().performClick()

        composeRule.waitUntil(timeoutMillis = 3_000) { trashVm.state.value.items.isEmpty() }
        assertNull(db.animalDao().getById(farmerId.value, trashedTarget.animalId.value))
        val backups = db.backupRecordDao().getByTypeForFarmer(farmerId.value, LocalBackupManager.TYPE_PRE_ACTION)
        assertTrue("Expected mandatory PreAction backup", backups.isNotEmpty())
        // Dependent activity preserved with animalId = null via ForeignKey.SET_NULL
        val activities = db.farmActivityDao().observeRecent(farmerId.value).first()
        assertTrue(activities.any { it.activityId == "act_1" && it.animalId == null })
    }

    private fun sampleAnimal(
        id: String,
        name: String,
        tag: String?,
        status: AnimalStatus,
        species: Species = Species.COW,
        breed: String = "Gir",
        reproStatus: ReproStatus? = ReproStatus.MILKING,
        isQuarantined: Boolean = false,
        previousTags: List<String> = emptyList()
    ) = Animal(
        animalId = AnimalId(id),
        farmerId = farmerId,
        tagNumber = tag,
        previousTags = previousTags,
        name = name,
        species = species,
        breed = breed,
        sex = Sex.FEMALE,
        ageEstimatorMode = AgeEstimatorMode.AGE_GROUP,
        dobEpochDay = null,
        ageGroup = AgeGroup.ADULT,
        lactationNumber = null,
        motherId = null,
        fatherId = null,
        shedId = null,
        reproStatus = reproStatus,
        isQuarantined = isQuarantined,
        withdrawalEndEpochDay = null,
        acquisitionType = AcquisitionType.BORN,
        purchaseDateEpochDay = null,
        isGrandfatheredStored = true,
        photoPath = null,
        status = status,
        createdAtEpochMs = nowMs,
        updatedAtEpochMs = nowMs
    )
}
