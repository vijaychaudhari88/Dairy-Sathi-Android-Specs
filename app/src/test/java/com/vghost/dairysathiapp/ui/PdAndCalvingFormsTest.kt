package com.vghost.dairysathiapp.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.ProductionStatusEntity
import com.vghost.dairysathiapp.data.repository.BreedingRepositoryImpl
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.CalfBirthStatus
import com.vghost.dairysathiapp.domain.model.CalfCountType
import com.vghost.dairysathiapp.domain.model.CalvingType
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.PdTestOutcome
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.rules.DefaultEffectiveUtcClock
import com.vghost.dairysathiapp.ui.breeding.CalvingFormAction
import com.vghost.dairysathiapp.ui.breeding.CalvingFormScreen
import com.vghost.dairysathiapp.ui.breeding.CalvingFormTestTags
import com.vghost.dairysathiapp.ui.breeding.CalvingFormViewModel
import com.vghost.dairysathiapp.ui.breeding.PdFormAction
import com.vghost.dairysathiapp.ui.breeding.PdFormScreen
import com.vghost.dairysathiapp.ui.breeding.PdFormTestTags
import com.vghost.dairysathiapp.ui.breeding.PdFormViewModel
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.FormOrSettingsRoutes
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class PdAndCalvingFormsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: DairySathiDatabase
    private lateinit var repo: BreedingRepositoryImpl
    private val farmerId = FarmerId("farmer_t06")
    private val todayEpochDay = 20_500L
    private val nowMs = todayEpochDay * 86_400_000L
    private val fixedClock = DefaultEffectiveUtcClock(nowMs, 0L)

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        repo = BreedingRepositoryImpl(db)

        runBlocking {
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerId.value,
                    ownerName = "Ramesh Patel",
                    farmName = "Anand Farm",
                    village = "Anand",
                    coopName = "Amul",
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            )
            // Cow with pending AI at 75d post-AI (optimal PD window)
            db.animalDao().insert(
                sampleAnimal(
                    id = "cow_pd_75",
                    name = "Gauri",
                    tag = "GJ-10",
                    species = "COW",
                    lactationNumber = 2
                )
            )
            db.aiRecordDao().insert(
                AiRecordEntity(
                    aiId = "ai_75",
                    farmerId = farmerId.value,
                    animalId = "cow_pd_75",
                    heatId = null,
                    aiDateEpochDay = todayEpochDay - 75L,
                    semenType = "CONVENTIONAL",
                    bullType = "REGISTERED_SEMEN",
                    sireId = "BULL-99",
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )
            // Cow with recent AI at 15d post-AI (<21d hard block)
            db.animalDao().insert(
                sampleAnimal(
                    id = "cow_pd_15",
                    name = "Kaveri",
                    tag = "GJ-11",
                    species = "COW",
                    lactationNumber = 1
                )
            )
            db.aiRecordDao().insert(
                AiRecordEntity(
                    aiId = "ai_15",
                    farmerId = farmerId.value,
                    animalId = "cow_pd_15",
                    heatId = null,
                    aiDateEpochDay = todayEpochDay - 15L,
                    semenType = "CONVENTIONAL",
                    bullType = "LOCAL_BULL",
                    sireId = null,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )
            // Pregnant cow due for calving (AI 280d ago)
            db.animalDao().insert(
                sampleAnimal(
                    id = "cow_due",
                    name = "Laxmi",
                    tag = "GJ-12",
                    species = "COW",
                    lactationNumber = 1,
                    conceptionDateEpochDay = todayEpochDay - 280L,
                    expectedCalvingDateEpochDay = todayEpochDay
                )
            )
            db.productionStatusDao().insert(
                ProductionStatusEntity(
                    productionId = "ps_due",
                    farmerId = farmerId.value,
                    animalId = "cow_due",
                    dimension = "REPRODUCTION",
                    stage = "PREGNANT",
                    isActive = true,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )
            db.aiRecordDao().insert(
                AiRecordEntity(
                    aiId = "ai_due",
                    farmerId = farmerId.value,
                    animalId = "cow_due",
                    heatId = null,
                    aiDateEpochDay = todayEpochDay - 280L,
                    semenType = "CONVENTIONAL",
                    bullType = "REGISTERED_SEMEN",
                    sireId = null,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )
        }
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun pd_form_enforces_21d_hard_block_computes_ecd_dry_date_and_saves_expense() {
        val vm = PdFormViewModel(
            farmerId = farmerId,
            db = db,
            breedingRepository = repo,
            initialAnimalId = AnimalId("cow_pd_15"),
            clock = fixedClock
        )

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    PdFormScreen(
                        viewModel = vm,
                        onBack = {},
                        onSaved = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        // <21d hard block disables Save
        composeRule.onNodeWithTag(PdFormTestTags.WINDOW_BANNER).assertIsDisplayed()
        composeRule.onNodeWithTag(PdFormTestTags.SAVE_BUTTON).assertIsNotEnabled()

        // Switch to 75d post-AI cow -> optimal window, ECD +280d, Dry -75d
        vm.onAction(PdFormAction.SelectAnimal(AnimalId("cow_pd_75")))
        vm.onAction(PdFormAction.SetOutcome(PdTestOutcome.PREGNANT))
        vm.onAction(PdFormAction.SetCostRupees("300"))
        composeRule.waitForIdle()

        val aiEpoch = todayEpochDay - 75L
        assertEquals(aiEpoch + 280L, vm.state.value.expectedCalvingEpochDay)
        assertEquals(aiEpoch + 280L - 75L, vm.state.value.dryTargetEpochDay)

        // Draft flush
        vm.onAction(PdFormAction.FlushDraftNow)
        assertNotNull(runBlocking { db.formDraftDao().getDraft(farmerId.value, "PD", "cow_pd_15") })

        composeRule.onNodeWithTag(PdFormTestTags.SAVE_BUTTON).performClick()
        composeRule.waitForIdle()

        val pds = runBlocking { db.pregnancyTestDao().getForAnimal("cow_pd_75") }
        assertEquals(1, pds.size)
        assertEquals("PREGNANT", pds.first().outcome)

        val txs = runBlocking { db.financialTransactionDao().getAutoGeneratedForAnimal("cow_pd_75") }
        assertEquals(1, txs.size)
        assertEquals(30_000L, txs.first().amountPaise)

        vm.close()
    }

    @Test
    fun calving_form_twin_workflow_creates_two_calves_and_enforces_distinct_tags() {
        val vm = CalvingFormViewModel(
            farmerId = farmerId,
            db = db,
            breedingRepository = repo,
            initialAnimalId = AnimalId("cow_due"),
            clock = fixedClock
        )

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.NIGHT_VISION) {
                BarnLocalizationProvider(BarnLocale.HI) {
                    CalvingFormScreen(
                        viewModel = vm,
                        onBack = {},
                        onSaved = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag(CalvingFormTestTags.MOTHER_PICKER).assertIsDisplayed()
        composeRule.onNodeWithTag(CalvingFormTestTags.TYPE_CHIPS).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(CalvingFormTestTags.EASE_CHIPS).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(CalvingFormTestTags.CALF_COUNT).performScrollTo().assertIsDisplayed()

        vm.onAction(CalvingFormAction.SetCalvingType(CalvingType.ASSISTED))
        vm.onAction(CalvingFormAction.SetDeliveryEase(3))
        vm.onAction(CalvingFormAction.SetCalfCountType(CalfCountType.TWIN))
        vm.onAction(CalvingFormAction.SetCalf1Sex(Sex.FEMALE))
        vm.onAction(CalvingFormAction.SetCalf1Tag("TW-01"))
        vm.onAction(CalvingFormAction.SetCalf2Sex(Sex.MALE))
        vm.onAction(CalvingFormAction.SetCalf2Tag("TW-01")) // duplicate tag -> blocked
        composeRule.waitForIdle()

        assertTrue(vm.state.value.twinTagErrorKey != null)
        composeRule.onNodeWithTag(CalvingFormTestTags.SAVE_BUTTON).assertIsNotEnabled()

        vm.onAction(CalvingFormAction.SetCalf2Tag("TW-02"))
        vm.onAction(CalvingFormAction.SetCalf1BirthStatus(CalfBirthStatus.ALIVE_HEALTHY))
        vm.onAction(CalvingFormAction.SetCalf2BirthStatus(CalfBirthStatus.ALIVE_HEALTHY))
        vm.onAction(CalvingFormAction.SetCostRupees("1500"))
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(CalvingFormTestTags.SAVE_BUTTON).performClick()
        composeRule.waitForIdle()
        assertEquals(null, vm.state.value.lastError)

        val calvings = runBlocking { db.calvingRecordDao().getForAnimal("cow_due") }
        assertEquals(1, calvings.size)
        val calves = runBlocking { db.calfDetailDao().getByCalving(calvings.first().calvingId) }
        assertEquals(2, calves.size)

        vm.close()
    }

    @Test
    fun routes_and_localization_gu_hi_en_verified() {
        assertTrue(BarnRoutes.PD_FORM in FormOrSettingsRoutes)
        assertTrue(BarnRoutes.CALVING_FORM in FormOrSettingsRoutes)

        assertEquals("ચેકઅપ", BarnStrings.resolve(BarnStringKeys.PD_CHECKUP_BADGE, BarnLocale.GU).text)
        assertEquals("ગાભણ", BarnStrings.resolve(BarnStringKeys.REPRO_PREGNANT, BarnLocale.GU).text)
        assertEquals("વિયાણ", BarnStrings.resolve(BarnStringKeys.REPRO_CALVING, BarnLocale.GU).text)
        assertEquals("ખીર", BarnStrings.resolve(BarnStringKeys.CALVING_COLOSTRUM_LABEL, BarnLocale.GU).text)
        assertFalse(BarnStrings.resolve(BarnStringKeys.PD_FORM_TITLE, BarnLocale.GU).isEnglishFallback)
        assertFalse(BarnStrings.resolve(BarnStringKeys.CALVING_FORM_TITLE, BarnLocale.HI).isEnglishFallback)
    }

    private fun sampleAnimal(
        id: String,
        name: String,
        tag: String?,
        species: String = "COW",
        lactationNumber: Int = 1,
        conceptionDateEpochDay: Long? = null,
        expectedCalvingDateEpochDay: Long? = null
    ) = AnimalEntity(
        animalId = id,
        farmerId = farmerId.value,
        tagNumber = tag,
        previousTagsJson = "[]",
        previousTagsSearch = "",
        phoneticTokens = name.lowercase(),
        name = name,
        species = species,
        breed = "Gir",
        sex = "FEMALE",
        ageEstimatorMode = "ACTUAL",
        dobEpochDay = todayEpochDay - 1500L,
        ageGroup = "ADULT",
        lactationNumber = lactationNumber,
        motherId = null,
        fatherId = null,
        shedId = null,
        reproStatus = if (conceptionDateEpochDay != null) "PREGNANT" else "OPEN",
        isQuarantined = false,
        withdrawalEndEpochDay = null,
        acquisitionType = "BORN",
        purchaseDateEpochDay = null,
        isGrandfathered = true,
        photoPath = null,
        status = "ACTIVE",
        createdAt = nowMs,
        updatedAt = nowMs,
        dateOfEntryEpochDay = todayEpochDay - 1000L,
        conceptionDateEpochDay = conceptionDateEpochDay,
        expectedCalvingDateEpochDay = expectedCalvingDateEpochDay
    )
}
