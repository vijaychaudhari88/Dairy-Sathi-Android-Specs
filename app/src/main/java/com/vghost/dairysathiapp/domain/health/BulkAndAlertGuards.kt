package com.vghost.dairysathiapp.domain.health

import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species

sealed interface BulkActionEligibility {
    data object Eligible : BulkActionEligibility
    data class Warning(val code: String, val messageKey: String) : BulkActionEligibility
    data class Blocked(val code: String, val messageKey: String) : BulkActionEligibility
}

object BulkPreFlightGate {

    private fun checkStatusEligibility(status: AnimalStatus): BulkActionEligibility.Blocked? =
        when (status) {
            AnimalStatus.TRASHED ->
                BulkActionEligibility.Blocked("ANIMAL_TRASHED", "bulk_err_animal_trashed")
            AnimalStatus.ARCHIVED ->
                BulkActionEligibility.Blocked("ANIMAL_ARCHIVED", "bulk_err_animal_archived")
            AnimalStatus.ACTIVE -> null
        }

    fun evaluateVaccination(
        status: AnimalStatus,
        species: Species,
        sex: Sex,
        ageDays: Int?,
        reproStatus: ReproStatus?,
        diseaseTarget: DiseaseTarget,
        administeredEpochDay: Long,
        expiryEpochDay: Long?,
        daysSinceLastSameTarget: Int?,
        hasPriorBrucellosis: Boolean,
        isQuarantined: Boolean = false,
        isUnderWithdrawal: Boolean = false,
        overrideReason: String? = null
    ): BulkActionEligibility {
        checkStatusEligibility(status)?.let { return it }
        val validation = VaccinationValidator.validate(
            species = species,
            sex = sex,
            ageDays = ageDays,
            reproStatus = reproStatus,
            diseaseTarget = diseaseTarget,
            administeredEpochDay = administeredEpochDay,
            expiryEpochDay = expiryEpochDay,
            daysSinceLastSameTarget = daysSinceLastSameTarget,
            hasPriorBrucellosis = hasPriorBrucellosis,
            overrideReason = overrideReason
        )
        return when (validation) {
            is ValidationResult.HardBlocked -> BulkActionEligibility.Blocked(validation.code, validation.messageKey)
            is ValidationResult.SoftWarning -> BulkActionEligibility.Warning(validation.code, "bulk_warn_${validation.code.lowercase()}")
            ValidationResult.Allowed -> when {
                isQuarantined -> BulkActionEligibility.Warning("QUARANTINED_ANIMAL", "bulk_warn_quarantined")
                isUnderWithdrawal -> BulkActionEligibility.Warning("ACTIVE_WITHDRAWAL", "bulk_warn_withdrawal")
                else -> BulkActionEligibility.Eligible
            }
        }
    }

    fun evaluateDeworming(
        status: AnimalStatus,
        anthelminticName: String,
        chemicalClass: ChemicalClass,
        previousChemicalClass: ChemicalClass?,
        reproStatus: ReproStatus?,
        daysPostAi: Int?,
        administeredEpochDay: Long,
        expiryEpochDay: Long?,
        isQuarantined: Boolean = false,
        isUnderWithdrawal: Boolean = false,
        overrideReason: String? = null
    ): BulkActionEligibility {
        checkStatusEligibility(status)?.let { return it }
        val validation = DewormingValidator.validate(
            anthelminticName = anthelminticName,
            chemicalClass = chemicalClass,
            previousChemicalClass = previousChemicalClass,
            reproStatus = reproStatus,
            daysPostAi = daysPostAi,
            administeredEpochDay = administeredEpochDay,
            expiryEpochDay = expiryEpochDay,
            overrideReason = overrideReason
        )
        return when (validation) {
            is ValidationResult.HardBlocked -> BulkActionEligibility.Blocked(validation.code, validation.messageKey)
            is ValidationResult.SoftWarning -> BulkActionEligibility.Warning(validation.code, "bulk_warn_${validation.code.lowercase()}")
            ValidationResult.Allowed -> when {
                isQuarantined -> BulkActionEligibility.Warning("QUARANTINED_ANIMAL", "bulk_warn_quarantined")
                isUnderWithdrawal -> BulkActionEligibility.Warning("ACTIVE_WITHDRAWAL", "bulk_warn_withdrawal")
                else -> BulkActionEligibility.Eligible
            }
        }
    }

    /**
     * Remainder-safe integer paise splitter: sum(result) == totalCostPaise.
     * First (totalCostPaise % count) entries receive base + 1 paise.
     */
    fun splitCostPaise(totalCostPaise: Long, count: Int): List<Long> {
        require(totalCostPaise >= 0L) { "totalCostPaise must be >= 0" }
        require(count > 0) { "count must be > 0" }
        val base = totalCostPaise / count
        val remainder = (totalCostPaise % count).toInt()
        return List(count) { index -> if (index < remainder) base + 1L else base }
    }
}

object Alert19EpidemicEvaluator {
    const val WINDOW_DAYS = 30L
    const val MIN_LOSS_THRESHOLD = 3

    data class PregnancyLossSample(
        val epochDay: Long,
        val isDeleted: Boolean = false
    )

    fun isEpidemicAlertActive(
        losses: List<PregnancyLossSample>,
        todayEpochDay: Long
    ): Boolean {
        val windowStart = todayEpochDay - WINDOW_DAYS
        val recentCount = losses.count { !it.isDeleted && it.epochDay in windowStart..todayEpochDay }
        return recentCount >= MIN_LOSS_THRESHOLD
    }
}

object AlertDismissalGuard {
    enum class AlertDismissalPolicy {
        DISMISSIBLE,
        SNOOZE_ONLY,
        HARD_LOCKED
    }

    fun policyForHealthAlert(alertType: HealthAlertType, sex: Sex): AlertDismissalPolicy =
        when (alertType) {
            HealthAlertType.ACTIVE_MILK_WITHDRAWAL,
            HealthAlertType.SEVERE_UNTREATED_URGENT,
            HealthAlertType.HEALTH_FOLLOW_UP,
            HealthAlertType.LONG_TERM_TREATMENT_REVIEW,
            HealthAlertType.DEHORNING_DUE,
            HealthAlertType.QUARANTINE_ACTIVE -> AlertDismissalPolicy.HARD_LOCKED
            HealthAlertType.DEWORMING_DUE ->
                if (sex == Sex.MALE) AlertDismissalPolicy.DISMISSIBLE else AlertDismissalPolicy.SNOOZE_ONLY
            HealthAlertType.VACCINATION_DUE,
            HealthAlertType.WITHDRAWAL_RELEASED -> AlertDismissalPolicy.DISMISSIBLE
        }

    fun policyForAlertKey(alertKey: String, sex: Sex = Sex.FEMALE): AlertDismissalPolicy =
        when (alertKey.trim().uppercase()) {
            "RETAINED_PLACENTA_18H",
            "ALERT_14",
            "SEVERE_UNTREATED_URGENT",
            "ACTIVE_MILK_WITHDRAWAL",
            "ALERT_19",
            "QUARANTINE_ACTIVE" -> AlertDismissalPolicy.HARD_LOCKED
            "ALERT_7",
            "DEWORMING_DUE" ->
                if (sex == Sex.MALE) AlertDismissalPolicy.DISMISSIBLE else AlertDismissalPolicy.SNOOZE_ONLY
            "ALERT_6",
            "VACCINATION_DUE",
            "MALE_DEHORNING" -> AlertDismissalPolicy.DISMISSIBLE
            else -> AlertDismissalPolicy.DISMISSIBLE
        }

    fun canDismissPermanently(alertKey: String, sex: Sex = Sex.FEMALE): Boolean =
        policyForAlertKey(alertKey, sex) == AlertDismissalPolicy.DISMISSIBLE
}

object LineageLoopGuard {
    const val MAX_LINEAGE_HOPS = 5

    sealed interface LineageNavigationAction {
        data class PopToExisting(val targetAnimalId: String) : LineageNavigationAction
        data class Push(val targetAnimalId: String, val nextHopCount: Int) : LineageNavigationAction
        data object HopLimitReached : LineageNavigationAction
    }

    fun resolve(
        backStackAnimalIds: List<String>,
        targetAnimalId: String,
        consecutiveLineageHops: Int = (backStackAnimalIds.size - 1).coerceAtLeast(0)
    ): LineageNavigationAction {
        if (targetAnimalId in backStackAnimalIds) {
            return LineageNavigationAction.PopToExisting(targetAnimalId)
        }
        if (consecutiveLineageHops >= MAX_LINEAGE_HOPS) {
            return LineageNavigationAction.HopLimitReached
        }
        return LineageNavigationAction.Push(targetAnimalId, consecutiveLineageHops + 1)
    }
}
