package com.vghost.dairysathiapp.domain.health

import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BulkAndAlertGuardsTest {

    @Test
    fun bulkVaccination_blocksArchivedTrashedPprAndPriorBrucellosis() {
        val archived = BulkPreFlightGate.evaluateVaccination(
            status = AnimalStatus.ARCHIVED,
            species = Species.COW,
            sex = Sex.FEMALE,
            ageDays = 365,
            reproStatus = ReproStatus.OPEN,
            diseaseTarget = DiseaseTarget.FMD,
            administeredEpochDay = 20_000L,
            expiryEpochDay = 20_100L,
            daysSinceLastSameTarget = null,
            hasPriorBrucellosis = false
        )
        assertTrue(archived is BulkActionEligibility.Blocked)

        val trashed = BulkPreFlightGate.evaluateVaccination(
            status = AnimalStatus.TRASHED,
            species = Species.COW,
            sex = Sex.FEMALE,
            ageDays = 365,
            reproStatus = ReproStatus.OPEN,
            diseaseTarget = DiseaseTarget.FMD,
            administeredEpochDay = 20_000L,
            expiryEpochDay = 20_100L,
            daysSinceLastSameTarget = null,
            hasPriorBrucellosis = false
        )
        assertTrue(trashed is BulkActionEligibility.Blocked)

        val pprCow = BulkPreFlightGate.evaluateVaccination(
            status = AnimalStatus.ACTIVE,
            species = Species.COW,
            sex = Sex.FEMALE,
            ageDays = 365,
            reproStatus = ReproStatus.OPEN,
            diseaseTarget = DiseaseTarget.PPR,
            administeredEpochDay = 20_000L,
            expiryEpochDay = 20_100L,
            daysSinceLastSameTarget = null,
            hasPriorBrucellosis = false
        )
        assertEquals("PPR_BUFFALO_ONLY", (pprCow as BulkActionEligibility.Blocked).code)

        val repeatBrucellosis = BulkPreFlightGate.evaluateVaccination(
            status = AnimalStatus.ACTIVE,
            species = Species.COW,
            sex = Sex.FEMALE,
            ageDays = 180,
            reproStatus = ReproStatus.OPEN,
            diseaseTarget = DiseaseTarget.BRUCELLOSIS,
            administeredEpochDay = 20_000L,
            expiryEpochDay = 20_100L,
            daysSinceLastSameTarget = null,
            hasPriorBrucellosis = true
        )
        assertEquals("BRUCELLOSIS_ONCE_LIFETIME", (repeatBrucellosis as BulkActionEligibility.Blocked).code)
    }

    @Test
    fun bulkDeworming_blocksAlbendazoleEarlyPregnancyAndWarnsQuarantine() {
        val earlyPreg = BulkPreFlightGate.evaluateDeworming(
            status = AnimalStatus.ACTIVE,
            anthelminticName = "Albendazole 10%",
            chemicalClass = ChemicalClass.BENZIMIDAZOLES,
            previousChemicalClass = null,
            reproStatus = ReproStatus.PREGNANT,
            daysPostAi = 30,
            administeredEpochDay = 20_000L,
            expiryEpochDay = 20_100L
        )
        assertEquals("ALBENDAZOLE_EARLY_PREGNANCY", (earlyPreg as BulkActionEligibility.Blocked).code)

        val quarantined = BulkPreFlightGate.evaluateDeworming(
            status = AnimalStatus.ACTIVE,
            anthelminticName = "Ivermectin",
            chemicalClass = ChemicalClass.MACROCYCLIC_LACTONES,
            previousChemicalClass = null,
            reproStatus = ReproStatus.OPEN,
            daysPostAi = null,
            administeredEpochDay = 20_000L,
            expiryEpochDay = 20_100L,
            isQuarantined = true
        )
        assertTrue(quarantined is BulkActionEligibility.Warning)
    }

    @Test
    fun splitCostPaise_conservesTotalAcrossRandomInputs() {
        val rng = Random(42)
        repeat(200) {
            val total = rng.nextLong(0L, 10_000_000L)
            val count = rng.nextInt(1, 50)
            val parts = BulkPreFlightGate.splitCostPaise(total, count)
            assertEquals(count, parts.size)
            assertEquals(total, parts.sum())
            val maxPart = parts.max()
            val minPart = parts.min()
            assertTrue(maxPart - minPart <= 1L)
        }
        assertEquals(listOf(34L, 33L, 33L), BulkPreFlightGate.splitCostPaise(100L, 3))
    }

    @Test
    fun alert19EpidemicEvaluator_triggersAtThreeLossesWithin30DaysExcludingDeletedAndOld() {
        val today = 20_000L
        val inactive = listOf(
            Alert19EpidemicEvaluator.PregnancyLossSample(today - 5L),
            Alert19EpidemicEvaluator.PregnancyLossSample(today - 10L),
            Alert19EpidemicEvaluator.PregnancyLossSample(today - 15L, isDeleted = true),
            Alert19EpidemicEvaluator.PregnancyLossSample(today - 31L)
        )
        assertFalse(Alert19EpidemicEvaluator.isEpidemicAlertActive(inactive, today))

        val active = inactive + Alert19EpidemicEvaluator.PregnancyLossSample(today - 30L)
        assertTrue(Alert19EpidemicEvaluator.isEpidemicAlertActive(active, today))
    }

    @Test
    fun alertDismissalGuard_enforcesNonDismissibleLocks() {
        assertFalse(AlertDismissalGuard.canDismissPermanently("RETAINED_PLACENTA_18H"))
        assertFalse(AlertDismissalGuard.canDismissPermanently("ALERT_14"))
        assertFalse(AlertDismissalGuard.canDismissPermanently("ACTIVE_MILK_WITHDRAWAL"))
        assertFalse(AlertDismissalGuard.canDismissPermanently("ALERT_7", Sex.FEMALE))
        assertTrue(AlertDismissalGuard.canDismissPermanently("ALERT_7", Sex.MALE))
        assertTrue(AlertDismissalGuard.canDismissPermanently("ALERT_6"))
        assertEquals(
            AlertDismissalGuard.AlertDismissalPolicy.SNOOZE_ONLY,
            AlertDismissalGuard.policyForHealthAlert(HealthAlertType.DEWORMING_DUE, Sex.FEMALE)
        )
        assertEquals(
            AlertDismissalGuard.AlertDismissalPolicy.DISMISSIBLE,
            AlertDismissalGuard.policyForHealthAlert(HealthAlertType.DEWORMING_DUE, Sex.MALE)
        )
    }

    @Test
    fun lineageLoopGuard_popsOnCycleAndCapsAtFiveHops() {
        val cycle = LineageLoopGuard.resolve(listOf("A", "B"), "A")
        assertEquals(LineageLoopGuard.LineageNavigationAction.PopToExisting("A"), cycle)

        val withinCap = LineageLoopGuard.resolve(listOf("A", "B", "C", "D", "E"), "F")
        assertEquals(LineageLoopGuard.LineageNavigationAction.Push("F", 5), withinCap)

        val overCap = LineageLoopGuard.resolve(listOf("A", "B", "C", "D", "E", "F"), "G")
        assertEquals(LineageLoopGuard.LineageNavigationAction.HopLimitReached, overCap)
    }
}
