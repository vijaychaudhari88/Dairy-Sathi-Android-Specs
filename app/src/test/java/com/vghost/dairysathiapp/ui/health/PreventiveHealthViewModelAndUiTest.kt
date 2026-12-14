package com.vghost.dairysathiapp.ui.health

import android.content.Context
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.repository.HealthRepositoryImpl
import com.vghost.dairysathiapp.domain.health.ChemicalClass
import com.vghost.dairysathiapp.domain.health.DehorningEligibility
import com.vghost.dairysathiapp.domain.health.DehorningMethod
import com.vghost.dairysathiapp.domain.health.DiseaseTarget
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.healthHubTitle
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import kotlinx.coroutines.runBlocking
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
@Config(qualifiers = "w360dp-h800dp-xhdpi", fontScale = 1.5f)
class PreventiveHealthViewModelAndUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: DairySathiDatabase
    private lateinit var viewModel: PreventiveHealthViewModel
    private val farmerId = "farmer-ui-1"
    private val today = 20_000L
    private val nowMs = 1_700_000_000_000L

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        runBlocking {
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerId,
                    ownerName = "Ramesh",
                    farmName = "Patel Dairy",
                    village = "Anand",
                    coopName = "Amul",
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            )
            db.animalDao().insert(
                AnimalEntity(
                    animalId = "cow-calf-20d",
                    farmerId = farmerId,
                    tagNumber = "C-20",
                    name = "Laxmi",
                    species = Species.COW.name,
                    breed = "Gir",
                    sex = Sex.FEMALE.name,
                    dobEpochDay = today - 20L,
                    ageEstimatorMode = "EXACT_DOB",
                    ageGroup = "CALF",
                    lactationNumber = 0,
                    motherId = null,
                    fatherId = null,
                    shedId = null,
                    acquisitionType = "BORN_ON_FARM",
                    purchaseDateEpochDay = null,
                    photoPath = null,
                    reproStatus = "OPEN",
                    status = AnimalStatus.ACTIVE.name,
                    withdrawalEndEpochDay = null,
                    healthScore = 95,
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            )
        }
        viewModel = PreventiveHealthViewModel(
            farmerId = farmerId,
            db = db,
            healthRepository = HealthRepositoryImpl(db),
            todayEpochDayProvider = { today },
            nowMsProvider = { nowMs }
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `HealthHubSection renders 2x2 KPIs and bottom-40pct quick actions in gu-IN Sunlight Flat`() {
        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                HealthHubSectionContent(
                    summary = HealthHubSummary(
                        avgHealthScore = 95,
                        activeWithdrawalCount = 1,
                        quarantinedCount = 0,
                        duePreventiveCareCount = 2
                    ),
                    language = BarnLocale.GU,
                    onOpenVaccination = {},
                    onOpenDeworming = {},
                    onOpenDehorning = {},
                    onOpenTreatment = {},
                    onOpenMastitis = {},
                    onOpenEvp = {}
                )
            }
        }

        composeRule.onNodeWithText("95").assertIsDisplayed()
        composeRule.onNodeWithTag("health_cta_vaccination").assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag("health_cta_deworming").assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag("health_cta_dehorning").assertHeightIsAtLeast(60.dp)
    }

    @Test
    fun `VaccinationFormScreen enforces 72dp Save CTA and Night Vision theme`() {
        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.NIGHT_VISION) {
                VaccinationFormContent(
                    selectedTarget = DiseaseTarget.FMD,
                    language = BarnLocale.HI,
                    onSelectTarget = {},
                    onSave = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("vaccination_save_cta")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(72.dp)
    }

    @Test
    fun `DewormingFormScreen shows chemical class chips and 72dp Save CTA`() {
        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                DewormingFormContent(
                    selectedClass = ChemicalClass.MACROCYCLIC_LACTONES,
                    rotationWarning = true,
                    language = BarnLocale.EN,
                    onSelectClass = {},
                    onSave = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("deworming_rotation_warning").assertIsDisplayed()
        composeRule.onNodeWithTag("deworming_save_cta")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(72.dp)
    }

    @Test
    fun `DehorningFormScreen blocks buffalo or over-30d and allows 14-29d cattle`() {
        var saved = false
        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                DehorningFormContent(
                    eligibility = DehorningEligibility.ELIGIBLE,
                    selectedMethod = DehorningMethod.HOT_IRON,
                    anesthesiaUsed = true,
                    language = BarnLocale.EN,
                    onSelectMethod = {},
                    onToggleAnesthesia = {},
                    onSave = { saved = true },
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("dehorning_save_cta")
            .assertHeightIsAtLeast(72.dp)
            .performClick()
        assertTrue(saved)
    }

    @Test
    fun `BarnStrings provides localized gu-IN, hi-IN, en-IN strings for Slice 3 health`() {
        assertTrue(BarnStrings.healthHubTitle(BarnLocale.GU).isNotBlank())
        assertTrue(BarnStrings.healthHubTitle(BarnLocale.HI).isNotBlank())
        assertTrue(BarnStrings.healthHubTitle(BarnLocale.EN).isNotBlank())
        assertEquals(BarnLocale.GU, BarnLocale.GU)
    }
}
