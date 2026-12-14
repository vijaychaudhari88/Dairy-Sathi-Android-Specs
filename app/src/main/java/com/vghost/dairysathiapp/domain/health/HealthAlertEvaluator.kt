package com.vghost.dairysathiapp.domain.health

import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species

enum class AlertSeverity(val rank: Int) {
    RED(0),
    ORANGE(1),
    YELLOW(2)
}

enum class HealthAlertType {
    VACCINATION_DUE,
    DEWORMING_DUE,
    HEALTH_FOLLOW_UP,
    DEHORNING_DUE,
    LONG_TERM_TREATMENT_REVIEW,
    SEVERE_UNTREATED_URGENT,
    ACTIVE_MILK_WITHDRAWAL,
    WITHDRAWAL_RELEASED,
    QUARANTINE_ACTIVE
}

data class HealthAlert(
    val id: String,
    val type: HealthAlertType,
    val severity: AlertSeverity,
    val dueOrExpiryEpochDay: Long,
    val animalName: String,
    val animalId: String,
    val isDismissible: Boolean
)

object HealthAlertEvaluator {

    fun evaluateVaccinationAlert(
        animalId: String,
        animalName: String,
        nextDueEpochDay: Long,
        todayEpochDay: Long,
        isDismissed: Boolean
    ): HealthAlert? {
        if (isDismissed) return null
        val daysUntil = nextDueEpochDay - todayEpochDay
        val severity = when {
            daysUntil < 0 -> AlertSeverity.RED
            daysUntil == 0L -> AlertSeverity.ORANGE
            daysUntil <= 7L -> AlertSeverity.YELLOW
            else -> return null
        }
        return HealthAlert(
            id = "vac:$animalId:$nextDueEpochDay",
            type = HealthAlertType.VACCINATION_DUE,
            severity = severity,
            dueOrExpiryEpochDay = nextDueEpochDay,
            animalName = animalName,
            animalId = animalId,
            isDismissible = true
        )
    }

    fun evaluateDewormingAlert(
        animalId: String,
        animalName: String,
        sex: Sex,
        nextDueEpochDay: Long,
        todayEpochDay: Long
    ): HealthAlert? {
        val daysUntil = nextDueEpochDay - todayEpochDay
        val severity = when {
            daysUntil < 0 -> AlertSeverity.RED
            daysUntil == 0L -> AlertSeverity.ORANGE
            daysUntil <= 5L -> AlertSeverity.YELLOW
            else -> return null
        }
        return HealthAlert(
            id = "dew:$animalId:$nextDueEpochDay",
            type = HealthAlertType.DEWORMING_DUE,
            severity = severity,
            dueOrExpiryEpochDay = nextDueEpochDay,
            animalName = animalName,
            animalId = animalId,
            isDismissible = sex == Sex.MALE
        )
    }

    fun evaluateFollowUpAlert(
        animalId: String,
        animalName: String,
        followUpEpochDay: Long,
        todayEpochDay: Long,
        outcome: TreatmentOutcome
    ): HealthAlert? {
        if (outcome == TreatmentOutcome.RESOLVED || outcome == TreatmentOutcome.RECOVERING) return null
        val daysUntil = followUpEpochDay - todayEpochDay
        val severity = when {
            daysUntil <= 0L -> AlertSeverity.ORANGE
            daysUntil == 1L -> AlertSeverity.YELLOW
            else -> return null
        }
        return HealthAlert(
            id = "fu:$animalId:$followUpEpochDay",
            type = HealthAlertType.HEALTH_FOLLOW_UP,
            severity = severity,
            dueOrExpiryEpochDay = followUpEpochDay,
            animalName = animalName,
            animalId = animalId,
            isDismissible = false
        )
    }

    fun evaluateDehorningAlert(
        animalId: String,
        animalName: String,
        species: Species,
        dobEpochDay: Long?,
        alreadyDehorned: Boolean,
        todayEpochDay: Long
    ): HealthAlert? {
        if (alreadyDehorned || species != Species.COW || dobEpochDay == null) return null
        val ageDays = (todayEpochDay - dobEpochDay).toInt()
        if (ageDays !in 14..29) return null
        return HealthAlert(
            id = "dehorn:$animalId",
            type = HealthAlertType.DEHORNING_DUE,
            severity = AlertSeverity.ORANGE,
            dueOrExpiryEpochDay = dobEpochDay + 29L,
            animalName = animalName,
            animalId = animalId,
            isDismissible = false
        )
    }

    fun evaluateLongTermTreatmentAlert(
        animalId: String,
        animalName: String,
        treatmentEpochDay: Long,
        todayEpochDay: Long,
        outcome: TreatmentOutcome
    ): HealthAlert? {
        if (outcome != TreatmentOutcome.UNDER_TREATMENT) return null
        if (todayEpochDay - treatmentEpochDay <= 14L) return null
        return HealthAlert(
            id = "lt:$animalId:$treatmentEpochDay",
            type = HealthAlertType.LONG_TERM_TREATMENT_REVIEW,
            severity = AlertSeverity.ORANGE,
            dueOrExpiryEpochDay = treatmentEpochDay + 14L,
            animalName = animalName,
            animalId = animalId,
            isDismissible = false
        )
    }

    fun evaluateSevereUntreatedAlert(
        animalId: String,
        animalName: String,
        severity: ClinicalSeverity,
        lastUpdatedMs: Long,
        nowMs: Long,
        outcome: TreatmentOutcome
    ): HealthAlert? {
        if (outcome != TreatmentOutcome.UNDER_TREATMENT) return null
        if (severity != ClinicalSeverity.SEVERE && severity != ClinicalSeverity.CRITICAL) return null
        if (nowMs - lastUpdatedMs < 24L * 3_600_000L) return null
        return HealthAlert(
            id = "sev:$animalId",
            type = HealthAlertType.SEVERE_UNTREATED_URGENT,
            severity = AlertSeverity.RED,
            dueOrExpiryEpochDay = 0L,
            animalName = animalName,
            animalId = animalId,
            isDismissible = false
        )
    }

    fun evaluateWithdrawalAlert(
        animalId: String,
        animalName: String,
        withdrawalEndEpochDay: Long?,
        todayEpochDay: Long
    ): HealthAlert? {
        if (withdrawalEndEpochDay == null) return null
        return if (todayEpochDay <= withdrawalEndEpochDay) {
            HealthAlert(
                id = "wd:$animalId:$withdrawalEndEpochDay",
                type = HealthAlertType.ACTIVE_MILK_WITHDRAWAL,
                severity = AlertSeverity.RED,
                dueOrExpiryEpochDay = withdrawalEndEpochDay,
                animalName = animalName,
                animalId = animalId,
                isDismissible = false
            )
        } else {
            HealthAlert(
                id = "wdrel:$animalId:$withdrawalEndEpochDay",
                type = HealthAlertType.WITHDRAWAL_RELEASED,
                severity = AlertSeverity.YELLOW,
                dueOrExpiryEpochDay = withdrawalEndEpochDay,
                animalName = animalName,
                animalId = animalId,
                isDismissible = true
            )
        }
    }

    fun sortAlerts(alerts: List<HealthAlert>): List<HealthAlert> =
        alerts.sortedWith(
            compareBy<HealthAlert>(
                { it.severity.rank },
                { it.dueOrExpiryEpochDay },
                { it.animalName },
                { it.animalId }
            )
        )
}
