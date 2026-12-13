package com.vghost.dairysathiapp.domain.health

enum class QuarterCode { LF, RF, LH, RH }
enum class CMTScore { NEGATIVE, TRACE, PLUS_1, PLUS_2, PLUS_3 }
enum class QuarterClinicalState { NORMAL, SUBCLINICAL_CMT, SWOLLEN_HOT, CLOTS_FLAKES, WATERY_BLOODY, FIBROSIS_DRY_QUARTER }
enum class MastitisSeverity { SUBCLINICAL, CLINICAL_MILD, CLINICAL_MODERATE, CLINICAL_SEVERE_GANGRENOUS }

data class EvpRedFlagInput(
    val bodyTemperatureF: Float?,
    val isDownerCow: Boolean,
    val severeBleeding: Boolean,
    val collapseOrConvulsions: Boolean,
    val respiratoryDistress: Boolean,
    val acuteBloat: Boolean,
    val prolapse: Boolean,
    val swellingWorseningOver48h: Boolean,
    val milkDropOver50Percent: Boolean,
    val anorexiaOver24h: Boolean
)

object EvpSafetyGate {
    val EXCLUDED_CONDITIONS: Set<String> = setOf(
        "FMD", "ANTHRAX", "BRUCELLOSIS", "LSD", "RABIES", "TB",
        "FRACTURE", "PROLAPSE", "SNAKE_BITE", "MILK_FEVER", "ACUTE_BLOAT"
    )

    fun isEvpAllowed(
        conditionKey: String,
        severity: ClinicalSeverity,
        disclaimerAcknowledged: Boolean
    ): ValidationResult {
        if (!disclaimerAcknowledged) {
            return ValidationResult.HardBlocked("EVP_DISCLAIMER_REQUIRED", "evp_err_disclaimer_required")
        }
        if (conditionKey.uppercase() in EXCLUDED_CONDITIONS) {
            return ValidationResult.HardBlocked("EVP_EXCLUDED_CONDITION", "evp_err_excluded_condition")
        }
        if (severity == ClinicalSeverity.SEVERE || severity == ClinicalSeverity.CRITICAL) {
            return ValidationResult.HardBlocked("EVP_SEVERITY_TOO_HIGH", "evp_err_severity_too_high")
        }
        return ValidationResult.Allowed
    }

    fun hasRedFlag(input: EvpRedFlagInput): Boolean =
        (input.bodyTemperatureF != null && input.bodyTemperatureF > 103.0f) ||
            input.isDownerCow ||
            input.severeBleeding ||
            input.collapseOrConvulsions ||
            input.respiratoryDistress ||
            input.acuteBloat ||
            input.prolapse ||
            input.swellingWorseningOver48h ||
            input.milkDropOver50Percent ||
            input.anorexiaOver24h
}
