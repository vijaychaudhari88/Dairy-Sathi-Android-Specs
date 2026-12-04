package com.vghost.dairysathiapp.domain.rules

import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.DehorningEligibility
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species

object AnimalDomainRules {
    val TAG_REGEX = Regex("^[A-Z0-9-]{1,20}$")

    private val cowBreeds = listOf("Gir", "Kankrej", "Sahiwal", "Red Sindhi", "Crossbred HF", "Crossbred Jersey", "Non-Descript")
    private val buffaloBreeds = listOf("Murrah", "Mehsana", "Jaffarabadi", "Surti", "Banni", "Non-Descript")

    fun normalizeTag(raw: String?): String? =
        raw?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }

    fun validateTagFormat(tag: String?): Boolean =
        tag == null || TAG_REGEX.matches(tag)

    fun validateOwnerName(raw: String): Boolean =
        raw.trim().length >= 2

    fun validateAnimalName(raw: String): Boolean =
        raw.trim().length in 2..50

    fun formatDisplayLabel(name: String, tagNumber: String?): String {
        val cleanName = name.trim()
        val cleanTag = normalizeTag(tagNumber)
        return if (cleanTag != null) "$cleanName ($cleanTag)" else cleanName
    }

    fun breedsFor(species: Species): List<String> = when (species) {
        Species.COW -> cowBreeds
        Species.BUFFALO -> buffaloBreeds
    }

    fun expectedCalvingEpochDay(species: Species, breedingEpochDay: Long): Long =
        breedingEpochDay + species.standardGestationDays

    fun isViableGestation(species: Species, breedingEpochDay: Long, calvingEpochDay: Long): Boolean =
        (calvingEpochDay - breedingEpochDay) >= species.minViableGestationDays

    fun normalizeReproStatus(sex: Sex, requested: ReproStatus?): ReproStatus? =
        if (sex == Sex.MALE) null else requested

    fun isFemaleWorkflowAllowed(sex: Sex): Boolean =
        sex == Sex.FEMALE

    fun isUnderActiveWithdrawal(withdrawalEndEpochDay: Long?, currentEpochDay: Long): Boolean =
        withdrawalEndEpochDay != null && currentEpochDay <= withdrawalEndEpochDay

    fun isMilkSaleAllowed(sex: Sex, withdrawalEndEpochDay: Long?, currentEpochDay: Long): Boolean =
        sex == Sex.FEMALE && !isUnderActiveWithdrawal(withdrawalEndEpochDay, currentEpochDay)

    fun isSaleOrTransferAllowed(isQuarantined: Boolean): Boolean =
        !isQuarantined

    fun evaluateDehorningEligibility(
        species: Species,
        dobEpochDay: Long?,
        currentEpochDay: Long
    ): DehorningEligibility = when {
        species == Species.BUFFALO -> DehorningEligibility.BLOCKED_BUFFALO
        dobEpochDay == null -> DehorningEligibility.UNKNOWN_REQUIRES_DOB
        (currentEpochDay - dobEpochDay) in 0L until 30L -> DehorningEligibility.ELIGIBLE
        else -> DehorningEligibility.BLOCKED_AGE_OVER_30D
    }

    fun isGrandfathered(
        acquisitionType: AcquisitionType,
        purchaseDateEpochDay: Long?,
        storedFlag: Boolean,
        currentEpochDay: Long
    ): Boolean {
        if (storedFlag || acquisitionType == AcquisitionType.BORN) return true
        return purchaseDateEpochDay != null && currentEpochDay >= purchaseDateEpochDay + 7L
    }
}
