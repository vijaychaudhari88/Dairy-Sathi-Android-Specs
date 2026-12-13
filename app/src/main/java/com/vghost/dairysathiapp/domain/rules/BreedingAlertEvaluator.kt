package com.vghost.dairysathiapp.domain.rules

import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnAlert
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species

/** Snapshot of an animal's breeding state, used by the alert evaluator. */
data class AnimalBreedingSnapshot(
    val animalId: AnimalId,
    val animalName: String,
    val species: Species,
    val sex: Sex,
    val lastCalvingEpochDay: Long?,
    val lastHeatEpochDay: Long?,
    val lastAiEpochDay: Long?,
    val consecutiveAiFailures: Int,
    val lactationNumber: Int,
    val status: AnimalStatus,
    val expectedCalvingEpochDay: Long?,
    val dryTargetEpochDay: Long?
)

/** Pure-Kotlin breeding alert evaluator. Zero Android imports. */
object BreedingAlertEvaluator {

    private const val RECENTLY_CALVED_DAYS = 7
    private const val OVERDUE_HEAT_DAYS = 90   // no heat within 90d of calving -> advisory
    private const val OVERDUE_BREED_DAYS = 120 // no AI within 120d -> yellow/orange

    fun evaluateAnimalAlerts(animal: AnimalBreedingSnapshot, todayEpochDay: Long): List<BarnAlert> {
        val alerts = mutableListOf<BarnAlert>()

        // Alert 17 (retained placenta / neonatal): recently calved & no recorded calving follow-up -> yellow
        animal.lastCalvingEpochDay?.let { lastCalving ->
            val daysSinceCalving = todayEpochDay - lastCalving
            if (daysSinceCalving in 0L..RECENTLY_CALVED_DAYS) {
                alerts += BarnAlert(
                    alertId = "ALERT_RECENTLY_CALVED_${animal.animalId.value}",
                    animalId = animal.animalId,
                    animalName = animal.animalName,
                    severity = AlertSeverity.YELLOW,
                    dueOrExpiryEpochDay = lastCalving + RECENTLY_CALVED_DAYS,
                    messageKey = "breeding.alert.recently_calved"
                )
            }
        }

        // Alert 5/11 (overdue breeding): no heat within OVERDUE_HEAT_DAYS post-calving -> orange
        animal.lastCalvingEpochDay?.let { lastCalving ->
            val daysSinceCalving = todayEpochDay - lastCalving
            if (daysSinceCalving > OVERDUE_HEAT_DAYS && animal.lastHeatEpochDay == null) {
                alerts += BarnAlert(
                    alertId = "ALERT_OVERDUE_HEAT_${animal.animalId.value}",
                    animalId = animal.animalId,
                    animalName = animal.animalName,
                    severity = AlertSeverity.ORANGE,
                    dueOrExpiryEpochDay = lastCalving + OVERDUE_HEAT_DAYS,
                    messageKey = "breeding.alert.overdue_heat"
                )
            }
        }

        // Alert 9 (overdue AI / open cow): no AI within OVERDUE_BREED_DAYS -> yellow
        if (animal.lastAiEpochDay == null) {
            val lastEvent = animal.lastHeatEpochDay ?: animal.lastCalvingEpochDay ?: todayEpochDay
            if (todayEpochDay - lastEvent > OVERDUE_BREED_DAYS) {
                alerts += BarnAlert(
                    alertId = "ALERT_OVERDUE_BREED_${animal.animalId.value}",
                    animalId = animal.animalId,
                    animalName = animal.animalName,
                    severity = AlertSeverity.YELLOW,
                    dueOrExpiryEpochDay = lastEvent + OVERDUE_BREED_DAYS,
                    messageKey = "breeding.alert.overdue_breed"
                )
            }
        }

        // Alert 10 (repeat breeder): consecutive failures >= 3 -> orange
        if (animal.consecutiveAiFailures >= 3) {
            alerts += BarnAlert(
                alertId = "ALERT_REPEAT_BREEDER_${animal.animalId.value}",
                animalId = animal.animalId,
                animalName = animal.animalName,
                severity = AlertSeverity.ORANGE,
                dueOrExpiryEpochDay = todayEpochDay,
                messageKey = "breeding.alert.repeat_breeder"
            )
        }

        return alerts
    }
}
