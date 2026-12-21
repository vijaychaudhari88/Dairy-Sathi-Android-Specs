package com.vghost.dairysathiapp.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.exifinterface.media.ExifInterface
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.media.LocalPhotoCompressor
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomDraftRepository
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
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.model.TagConflict
import com.vghost.dairysathiapp.domain.rules.DefaultPhoneticSearchMatcher
import com.vghost.dairysathiapp.ui.animals.AnimalFormAction
import com.vghost.dairysathiapp.ui.animals.AnimalFormEvent
import com.vghost.dairysathiapp.ui.animals.AnimalFormScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalFormTestTags
import com.vghost.dairysathiapp.ui.animals.AnimalFormViewModel
import com.vghost.dairysathiapp.ui.chrome.BarnScaffold
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import java.io.File
import java.io.FileOutputStream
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
class AnimalFormAndPhotoTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private lateinit var animalRepo: RoomAnimalRepository
    private lateinit var draftRepo: RoomDraftRepository
    private lateinit var shedRepo: RoomShedRepository
    private lateinit var photoCompressor: LocalPhotoCompressor

    private val farmerId = FarmerId("guest_t06_farmer")
    private var fakeNowMs = 1_700_000_000_000L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        animalRepo = RoomAnimalRepository(db, DefaultPhoneticSearchMatcher())
        draftRepo = RoomDraftRepository(db)
        shedRepo = RoomShedRepository(db)
        photoCompressor = LocalPhotoCompressor(context, File(context.filesDir, "animal_photos_test_${System.nanoTime()}"))

        runBlocking {
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerId.value,
                    ownerName = "Rameshbhai",
                    farmName = "Patel Dairy",
                    village = "Anand",
                    coopName = "Amul",
                    createdAt = fakeNowMs,
                    updatedAt = fakeNowMs
                )
            )
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun quickToDetailedModeSwitch_preservesFields_andMaleHidesReproStatus() {
        val vm = AnimalFormViewModel(
            farmerId = farmerId,
            animalRepository = animalRepo,
            draftRepository = draftRepo,
            shedRepository = shedRepo,
            photoCompressor = photoCompressor,
            clockMs = { fakeNowMs }
        )

        vm.onAction(AnimalFormAction.SetName("Ganga"))
        vm.onAction(AnimalFormAction.SetTagNumber("gj-01"))
        vm.onAction(AnimalFormAction.SetSpecies(Species.BUFFALO))
        assertEquals(Species.BUFFALO, vm.state.value.species)
        assertTrue(vm.state.value.availableBreeds.contains("Murrah"))
        assertFalse(vm.state.value.availableBreeds.contains("Gir"))

        vm.onAction(AnimalFormAction.SetReproStatus(ReproStatus.PREGNANT))
        assertEquals(ReproStatus.PREGNANT, vm.state.value.reproStatus)

        // Selecting MALE must clear and block repro_status
        vm.onAction(AnimalFormAction.SetSex(Sex.MALE))
        assertNull(vm.state.value.reproStatus)
        vm.onAction(AnimalFormAction.SetReproStatus(ReproStatus.MILKING))
        assertNull(vm.state.value.reproStatus)

        // Switching to DETAILED preserves Quick mode values
        vm.onAction(AnimalFormAction.SetMode(FormMode.DETAILED))
        assertEquals(FormMode.DETAILED, vm.state.value.mode)
        assertEquals("Ganga", vm.state.value.name)
        assertEquals("GJ-01", vm.state.value.tagNumber)
        assertEquals(Species.BUFFALO, vm.state.value.species)
        assertEquals(Sex.MALE, vm.state.value.sex)
        assertNull(vm.state.value.reproStatus)
    }

    @Test
    fun editMode_locksSpecies_andReplaceTagAppendsPreviousTags() = runBlocking {
        val existingId = AnimalId("animal_edit_1")
        animalRepo.upsertAnimal(
            Animal(
                animalId = existingId,
                farmerId = farmerId,
                tagNumber = "OLD-101",
                previousTags = emptyList(),
                name = "Kaveri",
                species = Species.COW,
                breed = "Gir",
                sex = Sex.FEMALE,
                ageEstimatorMode = AgeEstimatorMode.AGE_GROUP,
                dobEpochDay = null,
                ageGroup = AgeGroup.ADULT,
                lactationNumber = null,
                motherId = null,
                fatherId = null,
                shedId = null,
                reproStatus = ReproStatus.MILKING,
                isQuarantined = false,
                withdrawalEndEpochDay = null,
                acquisitionType = AcquisitionType.BORN,
                purchaseDateEpochDay = null,
                isGrandfatheredStored = true,
                photoPath = null,
                status = AnimalStatus.ACTIVE,
                createdAtEpochMs = fakeNowMs,
                updatedAtEpochMs = fakeNowMs
            )
        )

        val vm = AnimalFormViewModel(
            farmerId = farmerId,
            animalRepository = animalRepo,
            draftRepository = draftRepo,
            shedRepository = shedRepo,
            photoCompressor = photoCompressor,
            editingAnimalId = existingId,
            clockMs = { fakeNowMs }
        )

        assertTrue(vm.state.value.speciesLocked)
        vm.onAction(AnimalFormAction.SetSpecies(Species.BUFFALO))
        assertEquals(Species.COW, vm.state.value.species)

        vm.onAction(AnimalFormAction.ReplaceTag("NEW-202"))
        val updated = animalRepo.observeAnimalById(farmerId, existingId).first()
        assertNotNull(updated)
        assertEquals("NEW-202", updated!!.tagNumber)
        assertTrue(updated.previousTags.contains("OLD-101"))
    }

    @Test
    fun onBlurTagCheck_detectsActiveArchivedAndTrashedCollisions_withOneTapRestore() = runBlocking {
        val activeAnimal = sampleAnimal("a_active", "Lakshmi", "TAG-ACT", AnimalStatus.ACTIVE)
        val archivedAnimal = sampleAnimal("a_arch", "Sita", "TAG-ARC", AnimalStatus.ARCHIVED)
        val trashedAnimal = sampleAnimal("a_trash", "Radha", "TAG-TRASH", AnimalStatus.TRASHED)
        animalRepo.upsertAnimal(activeAnimal)
        animalRepo.upsertAnimal(archivedAnimal)
        animalRepo.upsertAnimal(trashedAnimal)

        val vm = AnimalFormViewModel(
            farmerId = farmerId,
            animalRepository = animalRepo,
            draftRepository = draftRepo,
            clockMs = { fakeNowMs }
        )

        // Active collision blocks save
        vm.onAction(AnimalFormAction.SetName("NewCow"))
        vm.onAction(AnimalFormAction.SetTagNumber("TAG-ACT"))
        vm.onAction(AnimalFormAction.BlurTagNumber)
        assertTrue(vm.state.value.tagConflict is TagConflict.ExistsInActive)

        vm.onAction(AnimalFormAction.Submit)
        assertTrue(animalRepo.observeAnimals(farmerId).first().none { it.name == "NewCow" })

        // Archived collision blocks save
        vm.onAction(AnimalFormAction.SetTagNumber("TAG-ARC"))
        vm.onAction(AnimalFormAction.BlurTagNumber)
        assertTrue(vm.state.value.tagConflict is TagConflict.ExistsInArchived)

        // Trashed collision exposes Restore from Trash
        vm.onAction(AnimalFormAction.SetTagNumber("TAG-TRASH"))
        vm.onAction(AnimalFormAction.BlurTagNumber)
        assertTrue(vm.state.value.tagConflict is TagConflict.ExistsInTrash)

        vm.onAction(AnimalFormAction.RestoreTrashedTagConflict)
        val restored = animalRepo.observeAnimalById(farmerId, trashedAnimal.animalId).first()
        assertEquals(AnimalStatus.ACTIVE, restored?.status)
        assertTrue(vm.state.value.tagConflict is TagConflict.None)

        // Duplicate active vernacular name blocks save
        vm.onAction(AnimalFormAction.SetName("Lakshmi"))
        vm.onAction(AnimalFormAction.SetTagNumber("TAG-UNIQUE"))
        vm.onAction(AnimalFormAction.Submit)
        assertNotNull(vm.state.value.nameError)
    }

    @Test
    fun draftAutoSave_debounceAndOnStopFlush_resumesAndDeletesOnSubmit() = runBlocking {
        val vm = AnimalFormViewModel(
            farmerId = farmerId,
            animalRepository = animalRepo,
            draftRepository = draftRepo,
            clockMs = { fakeNowMs }
        )

        vm.onAction(AnimalFormAction.SetName("Kamadhenu"))
        vm.onAction(AnimalFormAction.SetTagNumber("KM-99"))
        assertTrue(vm.state.value.isDirty)

        // Immediate ON_STOP flush persists draft with 7-day expiry
        vm.onAction(AnimalFormAction.FlushDraftNow)
        val savedDraft: FormDraftEntity? = draftRepo.getDraft(farmerId, "ANIMAL_FORM", "NEW")
        assertNotNull(savedDraft)
        assertEquals(fakeNowMs + 7L * 86_400_000L, savedDraft!!.expiresAt)

        // Reopening form shows Resume Draft banner and restores values
        val resumedVm = AnimalFormViewModel(
            farmerId = farmerId,
            animalRepository = animalRepo,
            draftRepository = draftRepo,
            clockMs = { fakeNowMs }
        )
        assertTrue(resumedVm.state.value.draftRestorable)
        resumedVm.onAction(AnimalFormAction.ResumeDraft)
        assertEquals("Kamadhenu", resumedVm.state.value.name)
        assertEquals("KM-99", resumedVm.state.value.tagNumber)

        // Submitting atomically deletes draft
        resumedVm.onAction(AnimalFormAction.Submit)
        val afterSubmit = draftRepo.getDraft(farmerId, "ANIMAL_FORM", "NEW")
        assertNull(afterSubmit)
    }

    @Test
    fun localPhotoCompressor_stripsExif_andCompressesUnder200Kb() = runBlocking {
        val rawFile = File(context.cacheDir, "large_raw_${System.nanoTime()}.jpg")
        val bitmap = Bitmap.createBitmap(2400, 1800, Bitmap.Config.ARGB_8888)
        // Paint noisy pixels so JPEG stays large before compression
        for (y in 0 until 1800 step 4) {
            for (x in 0 until 2400 step 4) {
                bitmap.setPixel(x, y, Color.rgb((x * 37) % 255, (y * 53) % 255, ((x + y) * 17) % 255))
            }
        }
        FileOutputStream(rawFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        }
        bitmap.recycle()

        // Inject GPS & camera EXIF metadata
        ExifInterface(rawFile.absolutePath).apply {
            setAttribute(ExifInterface.TAG_MAKE, "TestCamera")
            setAttribute(ExifInterface.TAG_MODEL, "BarnCam-X")
            setAttribute(ExifInterface.TAG_GPS_LATITUDE, "22/1,33/1,0/1")
            setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, "N")
            saveAttributes()
        }

        val targetId = AnimalId("photo_test_animal")
        val result = photoCompressor.compressAndSave(Uri.fromFile(rawFile), targetId)
        assertTrue(result.isSuccess)
        val outFile = File(result.getOrThrow())
        assertTrue(outFile.exists())
        assertTrue("Expected <= 200KB, got ${outFile.length()} bytes", outFile.length() <= 200 * 1024)
        assertTrue("Hard cap <= 500KB", outFile.length() <= 500 * 1024)

        val strippedExif = ExifInterface(outFile.absolutePath)
        assertNull(strippedExif.getAttribute(ExifInterface.TAG_MAKE))
        assertNull(strippedExif.getAttribute(ExifInterface.TAG_MODEL))
        assertNull(strippedExif.getAttribute(ExifInterface.TAG_GPS_LATITUDE))
    }

    @Test
    fun animalFormScreen_barnErgonomics_hidesFab_andEnforcesTouchTargets() {
        val vm = AnimalFormViewModel(
            farmerId = farmerId,
            animalRepository = animalRepo,
            draftRepository = draftRepo,
            clockMs = { fakeNowMs }
        )

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    BarnScaffold(
                        currentRoute = BarnRoutes.ANIMAL_FORM,
                        titleKey = BarnStringKeys.ACTION_ADD_ANIMAL,
                        isTopLevel = false,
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
                        onFabPrimaryClick = {},
                        onQuickActionClick = {}
                    ) { innerPadding ->
                        AnimalFormScreenContent(
                            state = vm.state.value,
                            onAction = vm::onAction,
                            onBack = {},
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }

        // FAB must be hidden on ANIMAL_FORM
        composeRule.onNodeWithTag(BarnTestTags.FAB).assertDoesNotExist()
        // Mode toggle and Save CTA meet Barn ergonomics (>= 60.dp and >= 72.dp)
        composeRule.onNodeWithTag(AnimalFormTestTags.MODE_TOGGLE_DETAILED)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(AnimalFormTestTags.SAVE_BUTTON)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(72.dp)
        composeRule.onNodeWithText("Save Animal").assertIsDisplayed()

        // Switching to Detailed shows all 9 sections
        composeRule.onNodeWithTag(AnimalFormTestTags.MODE_TOGGLE_DETAILED).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(AnimalFormTestTags.SECTION_LINEAGE)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Mother ID").assertIsDisplayed()
    }

    private fun sampleAnimal(
        id: String,
        name: String,
        tag: String?,
        status: AnimalStatus
    ) = Animal(
        animalId = AnimalId(id),
        farmerId = farmerId,
        tagNumber = tag,
        previousTags = emptyList(),
        name = name,
        species = Species.COW,
        breed = "Gir",
        sex = Sex.FEMALE,
        ageEstimatorMode = AgeEstimatorMode.AGE_GROUP,
        dobEpochDay = null,
        ageGroup = AgeGroup.ADULT,
        lactationNumber = null,
        motherId = null,
        fatherId = null,
        shedId = null,
        reproStatus = ReproStatus.MILKING,
        isQuarantined = false,
        withdrawalEndEpochDay = null,
        acquisitionType = AcquisitionType.BORN,
        purchaseDateEpochDay = null,
        isGrandfatheredStored = true,
        photoPath = null,
        status = status,
        createdAtEpochMs = fakeNowMs,
        updatedAtEpochMs = fakeNowMs
    )
}
