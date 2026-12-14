package com.vghost.dairysathiapp.domain.health

import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthAlertEvaluatorTest {

    private val today = 20_000L
    private val nowMs = 1_700_000_000_000L

    @Test
    fun `Alert 6 vaccination triggers -7d, escalates Yellow to Orange to Red, and is dismissible 365d`() {
        val yellow = HealthAlertEvaluator.evaluateVaccinationAlert(
            animalId = "a1", animalName = "Gauri", nextDueEpochDay = today + 5, todayEpochDay = today, isDismissed = false
        )
        assertEquals(AlertSeverity.YELLOW, yellow?.severity)
        assertTrue(yellow?.isDismissible == true)

        val orange = HealthAlertEvaluator.evaluateVaccinationAlert(
            animalId = "a1", animalName = "Gauri", nextDueEpochDay = today, todayEpochDay = today, isDismissed = false
        )
        assertEquals(AlertSeverity.ORANGE, orange?.severity)

        val red = HealthAlertEvaluator.evaluateVaccinationAlert(
            animalId = "a1", animalName = "Gauri", nextDueEpochDay = today - 2, todayEpochDay = today, isDismissed = false
        )
        assertEquals(AlertSeverity.RED, red?.severity)

        val dismissed = HealthAlertEvaluator.evaluateVaccinationAlert(
            animalId = "a1", animalName = "Gauri", nextDueEpochDay = today - 2, todayEpochDay = today, isDismissed = true
        )
        assertEquals(null, dismissed)
    }

    @Test
    fun `Alert 7 deworming triggers -5d and is non-dismissible for females`() {
        val femaleAlert = HealthAlertEvaluator.evaluateDewormingAlert(
            animalId = "a1", animalName = "Gauri", sex = Sex.FEMALE, nextDueEpochDay = today + 4, todayEpochDay = today
        )
        assertEquals(AlertSeverity.YELLOW, femaleAlert?.severity)
        assertFalse(femaleAlert?.isDismissible ?: true)

        val maleAlert = HealthAlertEvaluator.evaluateDewormingAlert(
            animalId = "a2", animalName = "Nandi", sex = Sex.MALE, nextDueEpochDay = today - 1, todayEpochDay = today
        )
        assertEquals(AlertSeverity.RED, maleAlert?.severity)
        assertTrue(maleAlert?.isDismissible == true)
    }

    @Test
    fun `Alert 12 cow-calf dehorning is 14-29d cattle only and suppressed when dob is null`() {
        assertEquals(
            null,
            HealthAlertEvaluator.evaluateDehorningAlert("a1", "Calf", Species.COW, null, false, today)
        )
        assertEquals(
            null,
            HealthAlertEvaluator.evaluateDehorningAlert("a2", "BufCalf", Species.BUFFALO, today - 20, false, today)
        )
        assertEquals(
            null,
            HealthAlertEvaluator.evaluateDehorningAlert("a3", "OldCalf", Species.COW, today - 30, false, today)
        )
        val eligible = HealthAlertEvaluator.evaluateDehorningAlert("a4", "YoungCalf", Species.COW, today - 20, false, today)
        assertEquals(HealthAlertType.DEHORNING_DUE, eligible?.type)
        assertEquals(AlertSeverity.ORANGE, eligible?.severity)
    }

    @Test
    fun `Alert 13, Alert 14, and Withdrawal active vs release alerts evaluate deterministically`() {
        val alert13 = HealthAlertEvaluator.evaluateLongTermTreatmentAlert(
            animalId = "a1", animalName = "Gauri", treatmentEpochDay = today - 15, todayEpochDay = today, outcome = TreatmentOutcome.UNDER_TREATMENT
        )
        assertEquals(HealthAlertType.LONG_TERM_TREATMENT_REVIEW, alert13?.type)
        assertEquals(AlertSeverity.ORANGE, alert13?.severity)

        val alert14 = HealthAlertEvaluator.evaluateSevereUntreatedAlert(
            animalId = "a1", animalName = "Gauri", severity = ClinicalSeverity.SEVERE, lastUpdatedMs = nowMs - 25L * 3_600_000L, nowMs = nowMs, outcome = TreatmentOutcome.UNDER_TREATMENT
        )
        assertEquals(HealthAlertType.SEVERE_UNTREATED_URGENT, alert14?.type)
        assertEquals(AlertSeverity.RED, alert14?.severity)
        assertFalse(alert14?.isDismissible ?: true)

        val activeWithdrawal = HealthAlertEvaluator.evaluateWithdrawalAlert(
            animalId = "a1", animalName = "Gauri", withdrawalEndEpochDay = today + 3, todayEpochDay = today
        )
        assertEquals(HealthAlertType.ACTIVE_MILK_WITHDRAWAL, activeWithdrawal?.type)
        assertEquals(AlertSeverity.RED, activeWithdrawal?.severity)
        assertFalse(activeWithdrawal?.isDismissible ?: true)

        val releaseWithdrawal = HealthAlertEvaluator.evaluateWithdrawalAlert(
            animalId = "a1", animalName = "Gauri", withdrawalEndEpochDay = today - 1, todayEpochDay = today
        )
        assertEquals(HealthAlertType.WITHDRAWAL_RELEASED, releaseWithdrawal?.type)
        assertEquals(AlertSeverity.YELLOW, releaseWithdrawal?.severity)
    }

    @Test
    fun `priority sort orders by severityRank ASC, dueEpochDay ASC, animalName ASC, animalId ASC`() {
        val a1 = HealthAlert("1", HealthAlertType.VACCINATION_DUE, AlertSeverity.YELLOW, today + 2, "B", "a2", true)
        val a2 = HealthAlert("2", HealthAlertType.ACTIVE_MILK_WITHDRAWAL, AlertSeverity.RED, today + 5, "Z", "a1", false)
        val a3 = HealthAlert("3", HealthAlertType.DEWORMING_DUE, AlertSeverity.RED, today + 1, "A", "a3", false)
        val sorted = HealthAlertEvaluator.sortAlerts(listOf(a1, a2, a3))
        assertEquals(listOf("3", "2", "1"), sorted.map { it.id })
    }
}
