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
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.HeatRecordEntity
import com.vghost.dairysathiapp.data.local.entity.ProductionStatusEntity
import com.vghost.dairysathiapp.data.repository.BreedingRepositoryImpl
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.HeatTimePeriod
import com.vghost.dairysathiapp.domain.model.SemenType
import com.vghost.dairysathiapp.domain.rules.DefaultEffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.EffectiveUtcClock
import com.vghost.dairysathiapp.ui.breeding.AiFormAction
import com.vghost.dairysathiapp.ui.breeding.AiFormScreen
import com.vghost.dairysathiapp.ui.breeding.AiFormTestTags
import com.vghost.dairysathiapp.ui.breeding.AiFormViewModel
import com.vghost.dairysathiapp.ui.breeding.HeatFormAction
import com.vghost.dairysathiapp.ui.breeding.HeatFormScreen
import com.vghost.dairysathiapp.ui.breeding.HeatFormTestTags
import com.vghost.dairysathiapp.ui.breeding.HeatFormViewModel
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
class HeatAndAiFormsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: DairySathiDatabase
    private lateinit var repo: BreedingRepositoryImpl
    private val farmerId = FarmerId("farmer_t05")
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
            // Male bull (excluded from Heat/AI female pickers, usable as Sire; inserted before daughters)
            db.animalDao().insert(
                sampleAnimal(
                    id = "sire_1",
                    name = "Nandi",
                    tag = "BULL-01",
                    sex = "MALE",
                    dobEpochDay = todayEpochDay - 1000L,
                    ageGroup = "BULL"
                )
            )
            // Eligible cow with 130 days open (Red 121+d badge)
            db.animalDao().insert(
                sampleAnimal(
                    id = "cow_open_130",
                    name = "Gauri",
                    tag = "GJ-01",
                    sex = "FEMALE",
                    dobEpochDay = todayEpochDay - 1500L,
                    ageGroup = "ADULT",
                    lactationNumber = 2,
                    fatherId = "sire_1",
                    lastCalvingDateEpochDay = todayEpochDay - 130L
                )
            )
            // Eligible cow with <45d VWP
            db.animalDao().insert(
                sampleAnimal(
                    id = "cow_vwp_20",
                    name = "Kaveri",
                    tag = "GJ-02",
                    sex = "FEMALE",
                    dobEpochDay = todayEpochDay - 1400L,
                    ageGroup = "ADULT",
                    lactationNumber = 1,
                    lastCalvingDateEpochDay = todayEpochDay - 20L
                )
            )
            // Pregnant cow (for Category C prompt)
            db.animalDao().insert(
                sampleAnimal(
                    id = "cow_pregnant",
                    name = "Laxmi",
                    tag = "GJ-03",
                    sex = "FEMALE",
                    dobEpochDay = todayEpochDay - 1600L,
                    ageGroup = "ADULT",
                    lactationNumber = 2,
                    conceptionDateEpochDay = todayEpochDay - 90L
                )
            )
            db.productionStatusDao().insert(
                ProductionStatusEntity(
                    productionId = "ps_preg",
                    farmerId = farmerId.value,
                    animalId = "cow_pregnant",
                    dimension = "REPRODUCTION",
                    stage = "PREGNANT",
                    isActive = true,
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
    fun heat_form_quick_and_detailed_modes_symptom_escalation_and_draft_flush() {
        val vm = HeatFormViewModel(
            farmerId = farmerId,
            db = db,
            breedingRepository = repo,
            initialAnimalId = AnimalId("cow_open_130"),
            clock = fixedClock
        )

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    HeatFormScreen(
                        viewModel = vm,
                        onBack = {},
                        onSaved = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        // Quick mode visible controls
        composeRule.onNodeWithTag(HeatFormTestTags.ANIMAL_PICKER).assertIsDisplayed()
        composeRule.onNodeWithTag(HeatFormTestTags.DATE_CHIPS).assertIsDisplayed()
        composeRule.onNodeWithTag(HeatFormTestTags.INTENSITY_CHIPS).assertIsDisplayed()
        composeRule.onNodeWithTag(HeatFormTestTags.AI_WINDOW_CARD).assertIsDisplayed()
        composeRule.onNodeWithTag(HeatFormTestTags.SAVE_BUTTON).assertIsDisplayed()

        // Switch to Detailed Mode & test Standing Heat + Mucus Discharge auto-escalation
        composeRule.onNodeWithTag(HeatFormTestTags.MODE_TOGGLE).performClick()
        composeRule.onNodeWithTag(HeatFormTestTags.SYMPTOMS).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(HeatFormTestTags.NOTES).performScrollTo().assertIsDisplayed()

        vm.onAction(HeatFormAction.SetIntensity(HeatIntensity.WEAK))
        vm.onAction(HeatFormAction.ToggleSymptom("Standing Heat"))
        vm.onAction(HeatFormAction.ToggleSymptom("Mucus Discharge"))
        assertEquals(HeatIntensity.STRONG, vm.state.value.intensity)

        // Flush draft & verify persistence in form_drafts
        vm.onAction(HeatFormAction.SetTimePeriod(HeatTimePeriod.NIGHT))
        vm.onAction(HeatFormAction.FlushDraftNow)
        val draft = runBlocking { db.formDraftDao().getDraft(farmerId.value, "HEAT", "cow_open_130") }
        assertNotNull(draft)

        // Future date hard block
        vm.onAction(HeatFormAction.SetHeatDate(todayEpochDay + 1L))
        assertNotNull(vm.state.value.dateErrorKey)

        // Valid date saves heat record
        vm.onAction(HeatFormAction.SetHeatDate(todayEpochDay))
        vm.onAction(HeatFormAction.Submit)
        composeRule.waitForIdle()

        val savedHeats = runBlocking { db.heatRecordDao().getForAnimal("cow_open_130") }
        assertEquals(1, savedHeats.size)
        assertEquals(HeatIntensity.STRONG.name, savedHeats.first().intensity)

        vm.close()
    }

    @Test
    fun heat_form_category_c_prompt_on_pregnant_animal_and_male_excluded() {
        val vm = HeatFormViewModel(
            farmerId = farmerId,
            db = db,
            breedingRepository = repo,
            initialAnimalId = AnimalId("cow_pregnant"),
            clock = fixedClock
        )
        composeRule.waitForIdle()

        // Male bull must never appear in eligible females list
        assertFalse(vm.state.value.eligibleFemales.any { it.animalId == "sire_1" })

        vm.onAction(HeatFormAction.Submit)
        assertTrue(vm.state.value.showCategoryCPrompt)
        vm.close()
    }

    @Test
    fun ai_form_inbreeding_block_proxy_heat_modal_36h_autofail_and_expense() {
        val vm = AiFormViewModel(
            farmerId = farmerId,
            db = db,
            breedingRepository = repo,
            initialAnimalId = AnimalId("cow_open_130"),
            clock = fixedClock
        )

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.NIGHT_VISION) {
                BarnLocalizationProvider(BarnLocale.HI) {
                    AiFormScreen(
                        viewModel = vm,
                        onBack = {},
                        onSaved = {},
                        onOpenManualHeat = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        // 1. Inbreeding hard block when Selected_Sire_ID == Animal.Sire_ID
        vm.onAction(AiFormAction.SetMode(FormMode.DETAILED))
        composeRule.waitForIdle()
        vm.onAction(AiFormAction.SelectSire("sire_1"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(AiFormTestTags.INBREEDING_BANNER).assertIsDisplayed()
        composeRule.onNodeWithTag(AiFormTestTags.SAVE_BUTTON).assertIsNotEnabled()

        // Clear inbreeding sire
        vm.onAction(AiFormAction.SelectSire("other_sire"))
        vm.onAction(AiFormAction.SetSemenType(SemenType.SEX_SORTED))
        vm.onAction(AiFormAction.SetCostRupees("450"))
        composeRule.waitForIdle()

        // 2. Submitting without heat in preceding 48h triggers 48h Backward Proxy Heat modal
        composeRule.onNodeWithTag(AiFormTestTags.SAVE_BUTTON).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(AiFormTestTags.PROXY_HEAT_MODAL).assertIsDisplayed()

        // Choose [Auto-Create Proxy Heat]
        composeRule.onNodeWithTag(AiFormTestTags.PROXY_AUTO_BTN).performClick()
        composeRule.waitForIdle()

        val ais = runBlocking { db.aiRecordDao().getForAnimal("cow_open_130") }
        assertEquals(1, ais.size)
        val heats = runBlocking { db.heatRecordDao().getForAnimal("cow_open_130") }
        assertEquals(1, heats.size)
        assertEquals("AUTO_FROM_AI", heats.first().entryMethod)

        val txs = runBlocking { db.financialTransactionDao().getAutoGeneratedForAnimal("cow_open_130") }
        assertEquals(1, txs.size)
        assertEquals(45_000L, txs.first().amountPaise)

        // 3. Subsequent AI at >= 36h triggers Auto-Fail confirmation dialog
        val vm2 = AiFormViewModel(
            farmerId = farmerId,
            db = db,
            breedingRepository = repo,
            initialAnimalId = AnimalId("cow_open_130"),
            clock = DefaultEffectiveUtcClock(nowMs + 5L * 86_400_000L, 0L)
        )
        runBlocking {
            db.heatRecordDao().insert(
                HeatRecordEntity(
                    heatId = "heat_day5",
                    farmerId = farmerId.value,
                    animalId = "cow_open_130",
                    heatDateEpochDay = todayEpochDay + 5L,
                    intensity = "STRONG",
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )
        }
        vm2.onAction(AiFormAction.SelectAnimal(AnimalId("cow_open_130")))
        vm2.onAction(AiFormAction.Submit)
        assertTrue(vm2.state.value.showAutoFailDialog)

        vm.close()
        vm2.close()
    }

    @Test
    fun routes_and_localization_gu_hi_en_verified() {
        assertTrue(BarnRoutes.HEAT_FORM in FormOrSettingsRoutes)
        assertTrue(BarnRoutes.AI_FORM in FormOrSettingsRoutes)

        assertEquals("વેતરમાં", BarnStrings.resolve(BarnStringKeys.REPRO_STATUS_IN_HEAT, BarnLocale.GU).text)
        assertEquals("બીજદાન", BarnStrings.resolve(BarnStringKeys.HEAT_AI_BRED_LABEL, BarnLocale.GU).text)
        assertFalse(BarnStrings.resolve(BarnStringKeys.HEAT_FORM_TITLE, BarnLocale.GU).isEnglishFallback)
        assertFalse(BarnStrings.resolve(BarnStringKeys.AI_FORM_TITLE, BarnLocale.HI).isEnglishFallback)
    }

    private fun sampleAnimal(
        id: String,
        name: String,
        tag: String? = null,
        sex: String = "FEMALE",
        dobEpochDay: Long? = todayEpochDay - 1500L,
        ageGroup: String = "ADULT",
        lactationNumber: Int = 0,
        fatherId: String? = null,
        lastCalvingDateEpochDay: Long? = null,
        conceptionDateEpochDay: Long? = null
    ) = AnimalEntity(
        animalId = id,
        farmerId = farmerId.value,
        tagNumber = tag,
        previousTagsJson = "[]",
        previousTagsSearch = "",
        phoneticTokens = name.lowercase(),
        name = name,
        species = "COW",
        breed = "Gir",
        sex = sex,
        ageEstimatorMode = "ACTUAL",
        dobEpochDay = dobEpochDay,
        ageGroup = ageGroup,
        lactationNumber = lactationNumber,
        motherId = null,
        fatherId = fatherId,
        shedId = null,
        reproStatus = "OPEN",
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
        lastCalvingDateEpochDay = lastCalvingDateEpochDay,
        conceptionDateEpochDay = conceptionDateEpochDay
    )
}
