package com.vghost.dairysathiapp.domain.health

import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species

enum class DiseaseTarget { FMD, HS, BQ, BRUCELLOSIS, PPR, LSD, RABIES }
enum class ChemicalClass { BENZIMIDAZOLES, MACROCYCLIC_LACTONES, IMIDAZOTHIAZOLES, PRAZIQUANTEL }
enum class DehorningMethod { HOT_IRON, CAUSTIC_PASTE, SURGICAL }
enum class DehorningEligibility {
    ELIGIBLE,
    BLOCKED_BUFFALO,
    BLOCKED_AGE_OVER_30D,
    UNKNOWN_REQUIRES_DOB,
    ALREADY_DEHORNED
}
enum class DismissalType { MEDICAL, FINANCIAL }

sealed interface ValidationResult {
    data object Allowed : ValidationResult
    data class SoftWarning(val code: String, val requiresOverrideReason: Boolean = true) : ValidationResult
    data class HardBlocked(val code: String, val messageKey: String) : ValidationResult
}

object VaccinationValidator {
    fun validate(
        species: Species,
        sex: Sex,
        ageDays: Int?,
        reproStatus: ReproStatus?,
        diseaseTarget: DiseaseTarget,
        administeredEpochDay: Long,
        expiryEpochDay: Long?,
        daysSinceLastSameTarget: Int?,
        hasPriorBrucellosis: Boolean,
        overrideReason: String?
    ): ValidationResult {
        if (expiryEpochDay != null && expiryEpochDay < administeredEpochDay) {
            return ValidationResult.HardBlocked("EXPIRED_VACCINE", "health_vac_err_expired")
        }
        if (daysSinceLastSameTarget != null && daysSinceLastSameTarget in 0..6) {
            return ValidationResult.HardBlocked("REPEAT_UNDER_7D", "health_vac_err_repeat_7d")
        }
        if (diseaseTarget == DiseaseTarget.PPR && species != Species.BUFFALO) {
            return ValidationResult.HardBlocked("PPR_BUFFALO_ONLY", "health_vac_err_ppr_buffalo_only")
        }
        if (diseaseTarget == DiseaseTarget.BRUCELLOSIS) {
            if (sex != Sex.FEMALE) {
                return ValidationResult.HardBlocked("BRUCELLOSIS_FEMALE_ONLY", "health_vac_err_brucellosis_female_only")
            }
            if (ageDays == null || ageDays !in 120..240) {
                return ValidationResult.HardBlocked("BRUCELLOSIS_AGE_WINDOW", "health_vac_err_brucellosis_age")
            }
            if (reproStatus == ReproStatus.PREGNANT) {
                return ValidationResult.HardBlocked("BRUCELLOSIS_PREGNANT", "health_vac_err_brucellosis_pregnant")
            }
            if (hasPriorBrucellosis) {
                return ValidationResult.HardBlocked("BRUCELLOSIS_ONCE_LIFETIME", "health_vac_err_brucellosis_once")
            }
        }
        if (reproStatus == ReproStatus.PREGNANT && overrideReason.isNullOrBlank()) {
            return ValidationResult.SoftWarning("PREGNANCY_CONTRAINDICATION", requiresOverrideReason = true)
        }
        return ValidationResult.Allowed
    }

    fun nextDueEpochDay(
        diseaseTarget: DiseaseTarget,
        administeredEpochDay: Long,
        doseNumber: Int = 1,
        ageDays: Int? = null
    ): Long? = when (diseaseTarget) {
        DiseaseTarget.FMD -> {
            if (doseNumber == 1 && ageDays != null && ageDays < 365) administeredEpochDay + 21L
            else administeredEpochDay + 180L
        }
        DiseaseTarget.HS, DiseaseTarget.BQ, DiseaseTarget.PPR, DiseaseTarget.LSD, DiseaseTarget.RABIES ->
            administeredEpochDay + 365L
        DiseaseTarget.BRUCELLOSIS -> null
    }
}

object DewormingValidator {
    fun validate(
        anthelminticName: String,
        chemicalClass: ChemicalClass,
        previousChemicalClass: ChemicalClass?,
        reproStatus: ReproStatus?,
        daysPostAi: Int?,
        administeredEpochDay: Long,
        expiryEpochDay: Long?,
        overrideReason: String?
    ): ValidationResult {
        if (expiryEpochDay != null && expiryEpochDay < administeredEpochDay) {
            return ValidationResult.HardBlocked("EXPIRED_DEWORMER", "health_deworm_err_expired")
        }
        val isAlbendazole = anthelminticName.contains("albendazole", ignoreCase = true)
        if (isAlbendazole && reproStatus == ReproStatus.PREGNANT) {
            if (daysPostAi == null || daysPostAi < 45) {
                return ValidationResult.HardBlocked("ALBENDAZOLE_EARLY_PREGNANCY", "health_deworm_err_albendazole_preg")
            }
            if (overrideReason.isNullOrBlank()) {
                return ValidationResult.SoftWarning("ALBENDAZOLE_PREGNANCY_CAUTION", requiresOverrideReason = true)
            }
        }
        if (previousChemicalClass != null && previousChemicalClass == chemicalClass && overrideReason.isNullOrBlank()) {
            return ValidationResult.SoftWarning("SAME_CHEMICAL_CLASS_ROTATION", requiresOverrideReason = false)
        }
        return ValidationResult.Allowed
    }

    fun nextDueEpochDay(ageDays: Int, administeredEpochDay: Long): Long =
        administeredEpochDay + if (ageDays <= 180) 30L else 90L
}

object DehorningValidator {
    fun checkEligibility(
        species: Species,
        dobEpochDay: Long?,
        referenceEpochDay: Long,
        alreadyDehorned: Boolean
    ): DehorningEligibility {
        if (alreadyDehorned) return DehorningEligibility.ALREADY_DEHORNED
        if (species != Species.COW) return DehorningEligibility.BLOCKED_BUFFALO
        if (dobEpochDay == null) return DehorningEligibility.UNKNOWN_REQUIRES_DOB
        val ageDays = (referenceEpochDay - dobEpochDay).toInt()
        return if (ageDays >= 30) DehorningEligibility.BLOCKED_AGE_OVER_30D
        else DehorningEligibility.ELIGIBLE
    }
}
