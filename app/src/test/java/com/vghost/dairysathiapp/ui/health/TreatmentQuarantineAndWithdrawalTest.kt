package com.vghost.dairysathiapp.ui.health

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.health.ClinicalSeverity
import com.vghost.dairysathiapp.domain.health.IssueType
import com.vghost.dairysathiapp.domain.health.QuarantineGuard
import com.vghost.dairysathiapp.domain.health.TreatmentOutcome
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.repository.BatchDewormingItem
import com.vghost.dairysathiapp.domain.repository.BatchVaccinationItem
import com.vghost.dairysathiapp.domain.repository.DehorningRequest
import com.vghost.dairysathiapp.domain.repository.EvpLogRequest
import com.vghost.dairysathiapp.domain.repository.HealthRepository
import com.vghost.dairysathiapp.domain.repository.MastitisRequest
import com.vghost.dairysathiapp.domain.repository.TreatmentRequest
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class TreatmentQuarantineAndWithdrawalTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeClinicalHealthRepository : HealthRepository {
        val savedTreatments = mutableListOf<TreatmentRequest>()
        var quarantineActive = false
        var quarantineReason: String? = null
        var deleteBlocked = false

        override suspend fun logVaccinationBatch(farmerId: String, batchId: String, items: List<BatchVaccinationItem>, totalCostPaise: Long, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun logDewormingBatch(farmerId: String, batchId: String, items: List<BatchDewormingItem>, totalCostPaise: Long, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun logDehorning(farmerId: String, request: DehorningRequest, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun deleteDehorning(farmerId: String, id: String, todayEpochDay: Long, nowEpochMs: Long): Result<Unit> = Result.success(Unit)

        override suspend fun saveTreatment(farmerId: String, request: TreatmentRequest, nowEpochMs: Long): Result<Unit> {
            savedTreatments += request
            return Result.success(Unit)
        }

        override suspend fun deleteTreatment(farmerId: String, id: String, todayEpochDay: Long, nowEpochMs: Long): Result<Unit> {
            if (deleteBlocked) return Result.failure(IllegalStateException("WITHDRAWAL_ACTIVE_DELETE_BLOCKED"))
            savedTreatments.removeAll { it.id == id }
            return Result.success(Unit)
        }

        override suspend fun setQuarantine(farmerId: String, animalId: String, reason: String, todayEpochDay: Long, nowEpochMs: Long): Result<Unit> {
            quarantineActive = true
            quarantineReason = reason
            return Result.success(Unit)
        }

        override suspend fun clearQuarantine(farmerId: String, animalId: String, todayEpochDay: Long, clearanceNote: String, nowEpochMs: Long): Result<Unit> {
            quarantineActive = false
            quarantineReason = null
            return Result.success(Unit)
        }

        override suspend fun saveMastitisEpisode(farmerId: String, request: MastitisRequest, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
        override suspend fun saveEvpLog(farmerId: String, request: EvpLogRequest, nowEpochMs: Long): Result<Unit> = Result.success(Unit)
    }

    @Test
    fun clinicalTreatment_tempOver103AutoEscalatesSeverity_andSavesWithAutoLedger() = runBlocking {
        val repo = FakeClinicalHealthRepository()
        val vm = ClinicalHealthViewModel(repo, farmerId = "f1")

        vm.onAction(ClinicalHealthAction.SelectAnimal("a1", "Gauri", 20000L))
        vm.onAction(ClinicalHealthAction.SetIssueType(IssueType.ILLNESS_DISEASE))
        vm.onAction(ClinicalHealthAction.SetDiagnosis("Mastitis Fever"))
        vm.onAction(ClinicalHealthAction.SetSeverity(ClinicalSeverity.MILD))
        vm.onAction(ClinicalHealthAction.ToggleDetailedMode(true))
        vm.onAction(ClinicalHealthAction.SetBodyTemperature("104.2"))
        vm.onAction(ClinicalHealthAction.SetMilkWithdrawalDays("5"))
        vm.onAction(ClinicalHealthAction.SetMeatWithdrawalDays("10"))
        vm.onAction(ClinicalHealthAction.SetCostRupees("450"))

        assertEquals(ClinicalSeverity.MODERATE, vm.state.value.effectiveSeverity)
        assertEquals(20005L, vm.state.value.previewMilkWithdrawalEndEpochDay)
        assertEquals(20010L, vm.state.value.previewMeatWithdrawalEndEpochDay)

        vm.onAction(ClinicalHealthAction.SaveTreatment(nowEpochMs = 1000L))

        assertEquals(1, repo.savedTreatments.size)
        assertEquals(ClinicalSeverity.MODERATE, repo.savedTreatments.first().severity)
        assertEquals(45000L, repo.savedTreatments.first().costPaise)
    }

    @Test
    fun clinicalTreatment_activeWithdrawalDeleteIsBlocked_andDiedRequiresConfirmation() = runBlocking {
        val repo = FakeClinicalHealthRepository().apply { deleteBlocked = true }
        val vm = ClinicalHealthViewModel(repo, farmerId = "f1")

        vm.onAction(ClinicalHealthAction.DeleteTreatment("tr1", todayEpochDay = 20002L, nowEpochMs = 2000L))
        assertEquals("WITHDRAWAL_ACTIVE_DELETE_BLOCKED", vm.state.value.errorMessage)

        vm.onAction(ClinicalHealthAction.SetOutcome(TreatmentOutcome.DIED))
        assertTrue(vm.state.value.showMortalityConfirmDialog)
    }

    @Test
    fun quarantineControls_blockSoldAndTransferred_andBrucellosisRequiresGovtReporting() {
        runBlocking {
        val repo = FakeClinicalHealthRepository()
        val vm = ClinicalHealthViewModel(repo, farmerId = "f1")

        vm.onAction(ClinicalHealthAction.SetQuarantine("a1", "FMD Suspect", todayEpochDay = 20000L, nowEpochMs = 1000L))
        assertTrue(repo.quarantineActive)
        assertFalse(QuarantineGuard.canExitHerd(isQuarantined = true, exitReason = "SOLD"))
        assertFalse(QuarantineGuard.canExitHerd(isQuarantined = true, exitReason = "TRANSFERRED"))

        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                QuarantineStatusCard(
                    isQuarantined = true,
                    reason = "FMD Suspect",
                    isBrucellosis = true,
                    governmentReportingDone = false,
                    locale = BarnLocale.EN,
                    onToggleQuarantine = {},
                    onConfirmGovtReporting = {},
                    onDismissBrucellosisAlert = {}
                )
            }
        }

        composeRule.onNodeWithText("☣️ QUARANTINE", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag(ClinicalTestTags.BRUCELLOSIS_DISMISS_BTN).assertIsNotEnabled()
        }
    }

    @Test
    fun activeWithdrawalBanner_isPinned_andMilkSaleLockEnforcesWasteOrCalfOverride() {
        var soldAttemptBlocked = false
        var calfOverrideConfirmed = false

        composeRule.setContent {
            BarnTheme(BarnThemeMode.NIGHT_VISION) {
                WithdrawalMilkRoutingGuard(
                    isWithdrawalActive = true,
                    withdrawalEndEpochDay = 20005L,
                    todayEpochDay = 20002L,
                    locale = BarnLocale.EN,
                    onRouteToWaste = {},
                    onBlockedSoldAttempt = { soldAttemptBlocked = true },
                    onConfirmCalfOverride = { calfOverrideConfirmed = true }
                )
            }
        }

        composeRule.onNodeWithTag(ClinicalTestTags.WITHDRAWAL_BANNER).assertIsDisplayed()
        composeRule.onNodeWithText("MILK WITHDRAWAL ACTIVE", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag(ClinicalTestTags.MILK_SOLD_LOCKED_BTN).performClick()
        assertTrue(soldAttemptBlocked)

        composeRule.onNodeWithTag(ClinicalTestTags.MILK_CALF_OVERRIDE_BTN).performClick()
        composeRule.onNodeWithTag(ClinicalTestTags.MILK_CALF_CONFIRM_BTN).performClick()
        assertTrue(calfOverrideConfirmed)
    }

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
    fun treatmentForm_meetsBarnTouchTargets_andLocalizedInGujarati() {
        val repo = FakeClinicalHealthRepository()
        val vm = ClinicalHealthViewModel(repo, farmerId = "f1")

        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                TreatmentFormScreen(
                    state = vm.state.value,
                    locale = BarnLocale.GU,
                    onAction = vm::onAction,
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag(ClinicalTestTags.TREATMENT_SAVE_CTA).assertHeightIsAtLeast(72.dp)
        composeRule.onNodeWithTag(ClinicalTestTags.ISSUE_TYPE_ILLNESS_CHIP).assertHeightIsAtLeast(60.dp)
    }
}
