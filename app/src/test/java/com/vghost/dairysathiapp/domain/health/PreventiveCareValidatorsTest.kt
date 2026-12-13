package com.vghost.dairysathiapp.domain.health

import com.vghost.dairysathiapp.domain.finance.BatchPaiseAllocator
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreventiveCareValidatorsTest {

    @Test
    fun `vaccination FMD primary calf booster is 21 days when dose 1 and under 365 days`() {
        val nextDue = VaccinationValidator.nextDueEpochDay(
            diseaseTarget = DiseaseTarget.FMD,
            administeredEpochDay = 1000L,
            doseNumber = 1,
            ageDays = 150
        )
        assertEquals(1021L, nextDue)
    }

    @Test
    fun `vaccination FMD adult or booster is 180 days`() {
        val nextDue = VaccinationValidator.nextDueEpochDay(
            diseaseTarget = DiseaseTarget.FMD,
            administeredEpochDay = 1000L,
            doseNumber = 2,
            ageDays = 171
        )
        assertEquals(1180L, nextDue)
    }

    @Test
    fun `vaccination Brucellosis allowed only for 120-240d female calves once in lifetime`() {
        assertEquals(
            ValidationResult.Allowed,
            VaccinationValidator.validate(
                species = Species.COW,
                sex = Sex.FEMALE,
                ageDays = 180,
                reproStatus = ReproStatus.OPEN,
                diseaseTarget = DiseaseTarget.BRUCELLOSIS,
                administeredEpochDay = 1000L,
                expiryEpochDay = 1200L,
                daysSinceLastSameTarget = null,
                hasPriorBrucellosis = false,
                overrideReason = null
            )
        )
        assertTrue(
            VaccinationValidator.validate(
                species = Species.COW,
                sex = Sex.MALE,
                ageDays = 180,
                reproStatus = null,
                diseaseTarget = DiseaseTarget.BRUCELLOSIS,
                administeredEpochDay = 1000L,
                expiryEpochDay = 1200L,
                daysSinceLastSameTarget = null,
                hasPriorBrucellosis = false,
                overrideReason = null
            ) is ValidationResult.HardBlocked
        )
        assertTrue(
            VaccinationValidator.validate(
                species = Species.COW,
                sex = Sex.FEMALE,
                ageDays = 241,
                reproStatus = ReproStatus.OPEN,
                diseaseTarget = DiseaseTarget.BRUCELLOSIS,
                administeredEpochDay = 1000L,
                expiryEpochDay = 1200L,
                daysSinceLastSameTarget = null,
                hasPriorBrucellosis = false,
                overrideReason = null
            ) is ValidationResult.HardBlocked
        )
        assertTrue(
            VaccinationValidator.validate(
                species = Species.COW,
                sex = Sex.FEMALE,
                ageDays = 180,
                reproStatus = ReproStatus.OPEN,
                diseaseTarget = DiseaseTarget.BRUCELLOSIS,
                administeredEpochDay = 1000L,
                expiryEpochDay = 1200L,
                daysSinceLastSameTarget = null,
                hasPriorBrucellosis = true,
                overrideReason = null
            ) is ValidationResult.HardBlocked
        )
    }

    @Test
    fun `vaccination PPR is Buffalo-only and hard-blocked for Cow`() {
        assertTrue(
            VaccinationValidator.validate(
                species = Species.COW,
                sex = Sex.FEMALE,
                ageDays = 300,
                reproStatus = ReproStatus.OPEN,
                diseaseTarget = DiseaseTarget.PPR,
                administeredEpochDay = 1000L,
                expiryEpochDay = 1200L,
                daysSinceLastSameTarget = null,
                hasPriorBrucellosis = false,
                overrideReason = null
            ) is ValidationResult.HardBlocked
        )
        assertEquals(
            ValidationResult.Allowed,
            VaccinationValidator.validate(
                species = Species.BUFFALO,
                sex = Sex.FEMALE,
                ageDays = 300,
                reproStatus = ReproStatus.OPEN,
                diseaseTarget = DiseaseTarget.PPR,
                administeredEpochDay = 1000L,
                expiryEpochDay = 1200L,
                daysSinceLastSameTarget = null,
                hasPriorBrucellosis = false,
                overrideReason = null
            )
        )
    }

    @Test
    fun `vaccination blocks expired batch and less-than-7d repeat`() {
        assertTrue(
            VaccinationValidator.validate(
                species = Species.COW,
                sex = Sex.FEMALE,
                ageDays = 300,
                reproStatus = ReproStatus.OPEN,
                diseaseTarget = DiseaseTarget.FMD,
                administeredEpochDay = 1000L,
                expiryEpochDay = 999L,
                daysSinceLastSameTarget = null,
                hasPriorBrucellosis = false,
                overrideReason = null
            ) is ValidationResult.HardBlocked
        )
        assertTrue(
            VaccinationValidator.validate(
                species = Species.COW,
                sex = Sex.FEMALE,
                ageDays = 300,
                reproStatus = ReproStatus.OPEN,
                diseaseTarget = DiseaseTarget.FMD,
                administeredEpochDay = 1000L,
                expiryEpochDay = 1200L,
                daysSinceLastSameTarget = 5,
                hasPriorBrucellosis = false,
                overrideReason = null
            ) is ValidationResult.HardBlocked
        )
    }

    @Test
    fun `deworming calf 30d vs adult 90d handoff and Albendazole early-pregnancy guard`() {
        assertEquals(1030L, DewormingValidator.nextDueEpochDay(ageDays = 180, administeredEpochDay = 1000L))
        assertEquals(1090L, DewormingValidator.nextDueEpochDay(ageDays = 181, administeredEpochDay = 1000L))

        assertTrue(
            DewormingValidator.validate(
                anthelminticName = "Albendazole",
                chemicalClass = ChemicalClass.BENZIMIDAZOLES,
                previousChemicalClass = ChemicalClass.MACROCYCLIC_LACTONES,
                reproStatus = ReproStatus.PREGNANT,
                daysPostAi = 30,
                administeredEpochDay = 1000L,
                expiryEpochDay = 1200L,
                overrideReason = null
            ) is ValidationResult.HardBlocked
        )

        assertTrue(
            DewormingValidator.validate(
                anthelminticName = "Fenbendazole",
                chemicalClass = ChemicalClass.BENZIMIDAZOLES,
                previousChemicalClass = ChemicalClass.BENZIMIDAZOLES,
                reproStatus = ReproStatus.OPEN,
                daysPostAi = null,
                administeredEpochDay = 1000L,
                expiryEpochDay = 1200L,
                overrideReason = null
            ) is ValidationResult.SoftWarning
        )
    }

    @Test
    fun `dehorning is strictly Cattle-only under 30 days and requires DOB`() {
        assertEquals(
            DehorningEligibility.BLOCKED_BUFFALO,
            DehorningValidator.checkEligibility(Species.BUFFALO, dobEpochDay = 980L, referenceEpochDay = 1000L, alreadyDehorned = false)
        )
        assertEquals(
            DehorningEligibility.UNKNOWN_REQUIRES_DOB,
            DehorningValidator.checkEligibility(Species.COW, dobEpochDay = null, referenceEpochDay = 1000L, alreadyDehorned = false)
        )
        assertEquals(
            DehorningEligibility.ELIGIBLE,
            DehorningValidator.checkEligibility(Species.COW, dobEpochDay = 971L, referenceEpochDay = 1000L, alreadyDehorned = false)
        )
        assertEquals(
            DehorningEligibility.BLOCKED_AGE_OVER_30D,
            DehorningValidator.checkEligibility(Species.COW, dobEpochDay = 970L, referenceEpochDay = 1000L, alreadyDehorned = false)
        )
    }

    @Test
    fun `batch paise allocator splits remainder deterministically`() {
        assertEquals(listOf(34L, 33L, 33L), BatchPaiseAllocator.split(100L, 3))
        assertEquals(listOf(0L, 0L), BatchPaiseAllocator.split(0L, 2))
    }
}
