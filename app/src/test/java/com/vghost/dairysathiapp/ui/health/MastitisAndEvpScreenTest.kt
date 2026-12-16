package com.vghost.dairysathiapp.ui.health

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.health.CMTScore
import com.vghost.dairysathiapp.domain.health.ClinicalSeverity
import com.vghost.dairysathiapp.domain.health.MastitisSeverity
import com.vghost.dairysathiapp.domain.health.QuarterClinicalState
import com.vghost.dairysathiapp.domain.health.QuarterCode
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.repository.BatchDewormingItem
import com.vghost.dairysathiapp.domain.repository.BatchVaccinationItem
import com.vghost.dairysathiapp.domain.repository.DehorningRequest
import com.vghost.dairysathiapp.domain.repository.EvpLogRequest
import com.vghost.dairysathiapp.domain.repository.HealthRepository
import com.vghost.dairysathiapp.domain.repository.MastitisRequest
import com.vghost.dairysathiapp.domain.repository.TreatmentRequest
import com.vghost.dairysathiapp.services.EvpFormularyLoader
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class MastitisAndEvpScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeMastitisEvpRepository : HealthRepository {
        val mastitisSaved = mutableListOf<MastitisRequest>()
        val evpSaved = mutableListOf<EvpLogRequest>()

        override suspend fun logVaccinationBatch(farmerId: String, batchId: String, items: List<BatchVaccinationItem>, totalCostPaise: Long, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun logDewormingBatch(farmerId: String, batchId: String, items: List<BatchDewormingItem>, totalCostPaise: Long, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun logDehorning(farmerId: String, request: DehorningRequest, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun deleteDehorning(farmerId: String, id: String, todayEpochDay: Long, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun saveTreatment(farmerId: String, request: TreatmentRequest, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun deleteTreatment(farmerId: String, id: String, todayEpochDay: Long, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun setQuarantine(farmerId: String, animalId: String, reason: String, todayEpochDay: Long, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun clearQuarantine(farmerId: String, animalId: String, todayEpochDay: Long, clearanceNote: String, nowEpochMs: Long): Result<Unit> = Result.success(Unit)

        override suspend fun saveMastitisEpisode(farmerId: String, request: MastitisRequest, nowEpochMs: Long): Result<Unit> {
            mastitisSaved += request
            return Result.success(Unit)
        }

        override suspend fun saveEvpLog(farmerId: String, request: EvpLogRequest, nowEpochMs: Long): Result<Unit> {
            evpSaved += request
            return Result.success(Unit)
        }
    }

    @Test
    fun mastitisMatrix_updatesQuarterCmtAndSavesEpisode_andFlagsChronicOn3rdEpisode() {
        runBlocking {
            val repo = FakeMastitisEvpRepository()
            val vm = MastitisAndEvpViewModel(repo, farmerId = "f1", protocols = EvpFormularyLoader.defaultProtocols())

            vm.onAction(MastitisEvpAction.SelectAnimal("a1", "Gauri", todayEpochDay = 20000L, priorMastitisEpisodes = 2))
            vm.onAction(MastitisEvpAction.SelectQuarter(QuarterCode.LF))
            vm.onAction(MastitisEvpAction.SetQuarterCmt(QuarterCode.LF, CMTScore.PLUS_2))
            vm.onAction(MastitisEvpAction.SetQuarterState(QuarterCode.LF, QuarterClinicalState.CLOTS_FLAKES))
            vm.onAction(MastitisEvpAction.SetMastitisSeverity(MastitisSeverity.CLINICAL_MODERATE))

            assertTrue(vm.state.value.isChronicMastitisRisk)

            vm.onAction(MastitisEvpAction.SaveMastitis(nowEpochMs = 1000L))
            assertEquals(1, repo.mastitisSaved.size)
            assertEquals(CMTScore.PLUS_2, repo.mastitisSaved.first().quarterLf)
            assertEquals(QuarterClinicalState.CLOTS_FLAKES, repo.mastitisSaved.first().quarterLfState)
        }
    }

    @Test
    fun evpFormulary_requiresExplicitAcknowledgment_andShowsPersistentAmberDisclaimer() {
        val repo = FakeMastitisEvpRepository()
        val vm = MastitisAndEvpViewModel(repo, farmerId = "f1", protocols = EvpFormularyLoader.defaultProtocols())

        composeRule.setContent {
            val uiState by vm.state.collectAsState()
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                EvpFormularyScreen(
                    state = uiState,
                    locale = BarnLocale.GU,
                    vetPhone = "9876543210",
                    onAction = vm::onAction,
                    onBack = {},
                    onDialVet = {}
                )
            }
        }

        composeRule.onNodeWithTag(MastitisEvpTestTags.EVP_DISCLAIMER_BANNER).assertIsDisplayed()
        composeRule.onNodeWithTag(MastitisEvpTestTags.EVP_ACK_MODAL).assertIsDisplayed()
        composeRule.onNodeWithTag(MastitisEvpTestTags.EVP_ACK_CONFIRM_BTN).performClick()
        assertTrue(vm.state.value.disclaimerAcknowledged)
        composeRule.onNodeWithText("કુંવારપાઠું", substring = true).assertIsDisplayed()
    }

    @Test
    fun evpSafetyGate_blocksCategoryA_andRedFlagTriggersEmergencyBannerWithVetDial() {
        val repo = FakeMastitisEvpRepository()
        val vm = MastitisAndEvpViewModel(repo, farmerId = "f1", protocols = EvpFormularyLoader.defaultProtocols())
        vm.onAction(MastitisEvpAction.AcknowledgeDisclaimer)
        vm.onAction(MastitisEvpAction.SetConditionKey("FMD", ClinicalSeverity.MODERATE))
        assertTrue(vm.state.value.isEvpBlocked)

        vm.onAction(MastitisEvpAction.SetConditionKey("MASTITIS", ClinicalSeverity.MILD))
        vm.onAction(MastitisEvpAction.ToggleRedFlagDownerCow(true))
        assertTrue(vm.state.value.hasRedFlag)

        var dialed = false
        composeRule.setContent {
            BarnTheme(BarnThemeMode.NIGHT_VISION) {
                EvpFormularyScreen(
                    state = vm.state.value,
                    locale = BarnLocale.EN,
                    vetPhone = "9876543210",
                    onAction = vm::onAction,
                    onBack = {},
                    onDialVet = { dialed = true }
                )
            }
        }

        composeRule.onNodeWithTag(MastitisEvpTestTags.EVP_RED_FLAG_BANNER).assertIsDisplayed()
        composeRule.onNodeWithTag(MastitisEvpTestTags.EVP_VET_DIAL_BTN).performClick()
        assertTrue(dialed)
    }

    @Test
    fun mastitisMatrixScreen_meetsBarnTouchTargets() {
        val repo = FakeMastitisEvpRepository()
        val vm = MastitisAndEvpViewModel(repo, farmerId = "f1", protocols = EvpFormularyLoader.defaultProtocols())

        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                MastitisMatrixScreen(
                    state = vm.state.value,
                    locale = BarnLocale.GU,
                    onAction = vm::onAction,
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag(MastitisEvpTestTags.QUARTER_LF_BTN).assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(MastitisEvpTestTags.MASTITIS_SAVE_CTA).assertHeightIsAtLeast(72.dp)
    }
}
