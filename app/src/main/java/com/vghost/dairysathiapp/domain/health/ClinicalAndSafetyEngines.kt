package com.vghost.dairysathiapp.domain.health

import kotlin.math.roundToInt

enum class IssueType { ILLNESS_DISEASE, INJURY, ROUTINE_CHECK }
enum class ClinicalSeverity { MILD, MODERATE, SEVERE, CRITICAL }
enum class TreatmentType { EVP, VETERINARY, COMBINED, MONITORING_ONLY }
enum class MedicationRoute { ORAL, IM, IV, SC, TOPICAL, INTRAMAMMARY, OTHER }
enum class VetContactType { PHONE, FARM_VISIT, CLINIC }
enum class TreatmentOutcome { UNDER_TREATMENT, RECOVERING, RESOLVED, CHRONIC, DIED, EUTHANIZED }

data class HealthScoreInput(
    val totalDueVaccinations: Int,
    val onTimeVaccinationsWithin7Days: Int,
    val totalDueDewormings: Int,
    val onTimeDewormingsWithin7Days: Int,
    val diseaseEpisodesLast12Months: Int,
    val completedCases: Int,
    val recoveredCases: Int,
    val fastRecoveredUnder3Days: Int,
    val chronicOrDiedCases: Int,
    val hasActiveTreatmentOrSevereIssue: Boolean,
    val activeIllnessCount: Int,
    val chronicConditionCount: Int,
    val overdueMandatoryVaccineCount: Int,
    val overdueDewormingCount: Int
)

object HealthScoreCalculator {
    fun compute(input: HealthScoreInput): Int {
        val vacScore = if (input.totalDueVaccinations == 0) 100.0
        else (input.onTimeVaccinationsWithin7Days.toDouble() / input.totalDueVaccinations) * 100.0

        val dewormScore = if (input.totalDueDewormings == 0) 100.0
        else (input.onTimeDewormingsWithin7Days.toDouble() / input.totalDueDewormings) * 100.0

        val diseaseBaseline = (100.0 - input.diseaseEpisodesLast12Months * 20.0).coerceIn(0.0, 100.0)

        val recoveryRate = if (input.completedCases == 0) 100.0
        else (input.recoveredCases.toDouble() / input.completedCases) * 100.0

        val speedScore = if (input.completedCases == 0) 100.0
        else ((input.fastRecoveredUnder3Days.toDouble() / input.completedCases) * 100.0 -
            (input.chronicOrDiedCases.toDouble() / input.completedCases) * 50.0).coerceIn(0.0, 100.0)

        val activeScore = if (input.hasActiveTreatmentOrSevereIssue) 0.0 else 100.0

        val weighted = vacScore * 0.30 +
            dewormScore * 0.15 +
            diseaseBaseline * 0.10 +
            recoveryRate * 0.20 +
            speedScore * 0.15 +
            activeScore * 0.10

        var score = weighted.roundToInt()
        score -= input.activeIllnessCount * 20
        score -= input.chronicConditionCount * 15
        score -= input.overdueMandatoryVaccineCount * 10
        score -= input.overdueDewormingCount * 5
        if (input.diseaseEpisodesLast12Months > 3) score -= 5
        return score.coerceIn(0, 100)
    }
}

object WithdrawalCalculator {
    fun computeMonotonicEndEpochDay(
        existingEndEpochDay: Long?,
        treatmentEpochDay: Long,
        withdrawalDays: Int
    ): Long? = if (withdrawalDays <= 0) existingEndEpochDay
    else maxOf(existingEndEpochDay ?: 0L, treatmentEpochDay + withdrawalDays)

    fun isWithdrawalActive(withdrawalEndEpochDay: Long?, todayEpochDay: Long): Boolean =
        withdrawalEndEpochDay != null && todayEpochDay <= withdrawalEndEpochDay
}

object QuarantineGuard {
    fun canExitHerd(isQuarantined: Boolean, exitReason: String): Boolean =
        !(isQuarantined && (exitReason == "SOLD" || exitReason == "TRANSFERRED"))
}
