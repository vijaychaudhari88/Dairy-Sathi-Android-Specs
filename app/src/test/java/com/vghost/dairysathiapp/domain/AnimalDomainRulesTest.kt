package com.vghost.dairysathiapp.domain

import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.BarnAlert
import com.vghost.dairysathiapp.domain.model.DehorningEligibility
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.AlertPrioritySorter
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AnimalDomainRulesTest {

    @Test
    fun tagValidationAndNormalizationEnforceRegexAndMax20() {
        assertTrue(AnimalDomainRules.validateTagFormat(null))
        assertTrue(AnimalDomainRules.validateTagFormat("GJ-01-A9"))
        assertTrue(AnimalDomainRules.validateTagFormat("A".repeat(20)))
        assertFalse(AnimalDomainRules.validateTagFormat("A".repeat(21)))
        assertFalse(AnimalDomainRules.validateTagFormat("gj_01"))
        assertFalse(AnimalDomainRules.validateTagFormat("GJ 01"))
        assertEquals("GJ-01-A9", AnimalDomainRules.normalizeTag("  gj-01-a9  "))
        assertNull(AnimalDomainRules.normalizeTag("   "))
    }

    @Test
    fun ownerAndAnimalNameValidationAndCanonicalLabel() {
        assertFalse(AnimalDomainRules.validateOwnerName(" A "))
        assertTrue(AnimalDomainRules.validateOwnerName("રામ"))
        assertFalse(AnimalDomainRules.validateAnimalName(" ગ "))
        assertTrue(AnimalDomainRules.validateAnimalName("ગંગા"))
        assertFalse(AnimalDomainRules.validateAnimalName("X".repeat(51)))
        assertEquals("ગંગા (GJ-01)", AnimalDomainRules.formatDisplayLabel("ગંગા", "GJ-01"))
        assertEquals("ગંગા", AnimalDomainRules.formatDisplayLabel("ગંગા", null))
    }

    @Test
    fun speciesGestationBreedFilterAndAgeEstimators() {
        assertEquals(280, Species.COW.standardGestationDays)
        assertEquals(250, Species.COW.minViableGestationDays)
        assertEquals(310, Species.BUFFALO.standardGestationDays)
        assertEquals(270, Species.BUFFALO.minViableGestationDays)

        val breedingDay = 20_000L
        assertEquals(20_280L, AnimalDomainRules.expectedCalvingEpochDay(Species.COW, breedingDay))
        assertEquals(20_310L, AnimalDomainRules.expectedCalvingEpochDay(Species.BUFFALO, breedingDay))
        assertFalse(AnimalDomainRules.isViableGestation(Species.COW, breedingDay, breedingDay + 249))
        assertTrue(AnimalDomainRules.isViableGestation(Species.COW, breedingDay, breedingDay + 250))
        assertFalse(AnimalDomainRules.isViableGestation(Species.BUFFALO, breedingDay, breedingDay + 269))
        assertTrue(AnimalDomainRules.isViableGestation(Species.BUFFALO, breedingDay, breedingDay + 270))

        val cowBreeds = AnimalDomainRules.breedsFor(Species.COW)
        val buffaloBreeds = AnimalDomainRules.breedsFor(Species.BUFFALO)
        assertTrue(cowBreeds.contains("Gir"))
        assertFalse(cowBreeds.contains("Murrah"))
        assertTrue(buffaloBreeds.contains("Jaffarabadi"))
        assertFalse(buffaloBreeds.contains("Gir"))

        assertEquals(3, AgeEstimatorMode.entries.size)
    }

    @Test
    fun dehorningEligibilityEnforcesCattleUnder30DaysAndDobGuard() {
        val today = 20_100L
        assertEquals(
            DehorningEligibility.UNKNOWN_REQUIRES_DOB,
            AnimalDomainRules.evaluateDehorningEligibility(Species.COW, null, today)
        )
        assertEquals(
            DehorningEligibility.BLOCKED_BUFFALO,
            AnimalDomainRules.evaluateDehorningEligibility(Species.BUFFALO, today - 5, today)
        )
        assertEquals(
            DehorningEligibility.ELIGIBLE,
            AnimalDomainRules.evaluateDehorningEligibility(Species.COW, today - 29, today)
        )
        assertEquals(
            DehorningEligibility.BLOCKED_AGE_OVER_30D,
            AnimalDomainRules.evaluateDehorningEligibility(Species.COW, today - 30, today)
        )
    }

    @Test
    fun grandfatheredReadTimeSevenDayRatchet() {
        val purchaseDay = 20_000L
        assertFalse(AnimalDomainRules.isGrandfathered(AcquisitionType.PURCHASED, purchaseDay, false, purchaseDay + 6))
        assertTrue(AnimalDomainRules.isGrandfathered(AcquisitionType.PURCHASED, purchaseDay, false, purchaseDay + 7))
        assertTrue(AnimalDomainRules.isGrandfathered(AcquisitionType.PURCHASED, purchaseDay, true, purchaseDay))
        assertTrue(AnimalDomainRules.isGrandfathered(AcquisitionType.BORN, null, false, purchaseDay))
    }

    @Test
    fun hardBiologicalAndSafetyLocks() {
        assertNull(AnimalDomainRules.normalizeReproStatus(Sex.MALE, ReproStatus.MILKING))
        assertEquals(ReproStatus.PREGNANT, AnimalDomainRules.normalizeReproStatus(Sex.FEMALE, ReproStatus.PREGNANT))
        assertFalse(AnimalDomainRules.isFemaleWorkflowAllowed(Sex.MALE))
        assertTrue(AnimalDomainRules.isFemaleWorkflowAllowed(Sex.FEMALE))

        assertTrue(AnimalDomainRules.isUnderActiveWithdrawal(20_100L, 20_100L))
        assertFalse(AnimalDomainRules.isUnderActiveWithdrawal(20_100L, 20_101L))
        assertFalse(AnimalDomainRules.isMilkSaleAllowed(Sex.FEMALE, 20_100L, 20_100L))
        assertFalse(AnimalDomainRules.isMilkSaleAllowed(Sex.MALE, null, 20_100L))
        assertTrue(AnimalDomainRules.isMilkSaleAllowed(Sex.FEMALE, 20_099L, 20_100L))

        assertFalse(AnimalDomainRules.isSaleOrTransferAllowed(isQuarantined = true))
        assertTrue(AnimalDomainRules.isSaleOrTransferAllowed(isQuarantined = false))
    }

    @Test
    fun alertPrioritySorterOrdersRedOrangeYellowWithDeterministicTieBreakers() {
        val alerts = listOf(
            BarnAlert("a3", AnimalId("id-3"), "Zebra", AlertSeverity.YELLOW, 20_005L, "msg"),
            BarnAlert("a2", AnimalId("id-2"), "Bela", AlertSeverity.ORANGE, 20_010L, "msg"),
            BarnAlert("a1", AnimalId("id-1"), "Ganga", AlertSeverity.RED, 20_020L, "msg"),
            BarnAlert("a4", AnimalId("id-0"), "Amba", AlertSeverity.RED, 20_010L, "msg"),
            BarnAlert("a5", AnimalId("id-4"), "Amba", AlertSeverity.RED, 20_010L, "msg")
        )
        val sorted = alerts.sortedWith(AlertPrioritySorter)
        assertEquals(listOf("id-0", "id-4", "id-1", "id-2", "id-3"), sorted.map { it.animalId.value })
    }

    @Test
    fun formalPropertyInvariantsAcrossRandomizedInputs() {
        val rng = Random(42)
        repeat(250) {
            val species = if (rng.nextBoolean()) Species.COW else Species.BUFFALO
            val breedDay = rng.nextLong(15_000L, 25_000L)
            val expected = AnimalDomainRules.expectedCalvingEpochDay(species, breedDay)
            assertEquals(breedDay + species.standardGestationDays, expected)

            val ageDays = rng.nextLong(0L, 120L)
            val dob = breedDay - ageDays
            val elig = AnimalDomainRules.evaluateDehorningEligibility(species, dob, breedDay)
            if (species == Species.BUFFALO) {
                assertEquals(DehorningEligibility.BLOCKED_BUFFALO, elig)
            } else if (ageDays < 30L) {
                assertEquals(DehorningEligibility.ELIGIBLE, elig)
            } else {
                assertEquals(DehorningEligibility.BLOCKED_AGE_OVER_30D, elig)
            }
        }
    }
}
