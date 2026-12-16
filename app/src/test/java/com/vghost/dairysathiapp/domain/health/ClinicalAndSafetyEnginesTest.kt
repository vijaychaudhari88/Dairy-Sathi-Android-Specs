package com.vghost.dairysathiapp.domain.health

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalAndSafetyEnginesTest {

    @Test
    fun `health score handles cold-start zero denominators and deductions with clamping`() {
        val coldStart = HealthScoreCalculator.compute(
            HealthScoreInput(
                totalDueVaccinations = 0,
                onTimeVaccinationsWithin7Days = 0,
                totalDueDewormings = 0,
                onTimeDewormingsWithin7Days = 0,
                diseaseEpisodesLast12Months = 0,
                completedCases = 0,
                recoveredCases = 0,
                fastRecoveredUnder3Days = 0,
                chronicOrDiedCases = 0,
                hasActiveTreatmentOrSevereIssue = false,
                activeIllnessCount = 0,
                chronicConditionCount = 0,
                overdueMandatoryVaccineCount = 0,
                overdueDewormingCount = 0
            )
        )
        assertEquals(100, coldStart)

        val penalized = HealthScoreCalculator.compute(
            HealthScoreInput(
                totalDueVaccinations = 2,
                onTimeVaccinationsWithin7Days = 1,
                totalDueDewormings = 2,
                onTimeDewormingsWithin7Days = 0,
                diseaseEpisodesLast12Months = 4,
                completedCases = 2,
                recoveredCases = 1,
                fastRecoveredUnder3Days = 0,
                chronicOrDiedCases = 1,
                hasActiveTreatmentOrSevereIssue = true,
                activeIllnessCount = 2,
                chronicConditionCount = 1,
                overdueMandatoryVaccineCount = 1,
                overdueDewormingCount = 1
            )
        )
        assertTrue(penalized in 0..49)
    }

    @Test
    fun `withdrawal calculator is monotonic and enforces commercial milk sale lock`() {
        val first = WithdrawalCalculator.computeMonotonicEndEpochDay(null, 1000L, 7)
        assertEquals(1007L, first)
        val shorterFollowUp = WithdrawalCalculator.computeMonotonicEndEpochDay(first, 1002L, 2)
        assertEquals(1007L, shorterFollowUp)

        assertTrue(WithdrawalCalculator.isWithdrawalActive(1007L, 1007L))
        assertFalse(WithdrawalCalculator.isWithdrawalActive(1007L, 1008L))
    }

    @Test
    fun `quarantine blocks SOLD and TRANSFERRED`() {
        assertFalse(QuarantineGuard.canExitHerd(isQuarantined = true, exitReason = "SOLD"))
        assertFalse(QuarantineGuard.canExitHerd(isQuarantined = true, exitReason = "TRANSFERRED"))
        assertTrue(QuarantineGuard.canExitHerd(isQuarantined = false, exitReason = "SOLD"))
    }

    @Test
    fun `EVP safety gate blocks Category A conditions and detects red flags`() {
        assertTrue(
            EvpSafetyGate.isEvpAllowed("FMD", ClinicalSeverity.MILD, disclaimerAcknowledged = true)
                is ValidationResult.HardBlocked
        )
        assertTrue(
            EvpSafetyGate.isEvpAllowed("MASTITIS", ClinicalSeverity.SEVERE, disclaimerAcknowledged = true)
                is ValidationResult.HardBlocked
        )
        assertEquals(
            ValidationResult.Allowed,
            EvpSafetyGate.isEvpAllowed("MASTITIS", ClinicalSeverity.MILD, disclaimerAcknowledged = true)
        )
        assertTrue(
            EvpSafetyGate.hasRedFlag(
                EvpRedFlagInput(
                    bodyTemperatureF = 104.2f,
                    isDownerCow = false,
                    severeBleeding = false,
                    collapseOrConvulsions = false,
                    respiratoryDistress = false,
                    acuteBloat = false,
                    prolapse = false,
                    swellingWorseningOver48h = false,
                    milkDropOver50Percent = false,
                    anorexiaOver24h = false
                )
            )
        )
    }
}
