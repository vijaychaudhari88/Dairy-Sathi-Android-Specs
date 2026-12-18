package com.vghost.dairysathiapp.domain.model

@JvmInline value class FarmerId(val value: String)
@JvmInline value class AnimalId(val value: String)
@JvmInline value class ShedId(val value: String)
@JvmInline value class Paise(val value: Long)

enum class Species(val standardGestationDays: Int, val minViableGestationDays: Int) {
    COW(standardGestationDays = 280, minViableGestationDays = 250),
    BUFFALO(standardGestationDays = 310, minViableGestationDays = 270)
}

enum class Sex { FEMALE, MALE }
enum class AgeEstimatorMode { ACTUAL, AGE_GROUP, LACTATION }
enum class AgeGroup { CALF, HEIFER, ADULT, SENIOR }
enum class AcquisitionType { BORN, PURCHASED }
enum class AnimalStatus { ACTIVE, ARCHIVED, TRASHED }
enum class ReproStatus { IN_HEAT, BRED_AI, PREGNANT, DRY, MILKING, BARREN, OPEN }

enum class BarnLocale(val tag: String) { GU("gu-IN"), HI("hi-IN"), EN("en-IN") }
enum class BarnThemePreference {
    AUTO_SCHEDULE,
    SUNLIGHT_FLAT,
    NIGHT_VISION,
    STANDARD;

    companion object {
        fun fromPersisted(raw: String?): BarnThemePreference = when (raw?.trim()?.uppercase()) {
            "AUTO_SCHEDULE", "AUTO" -> AUTO_SCHEDULE
            "SUNLIGHT_FLAT" -> SUNLIGHT_FLAT
            "NIGHT_VISION" -> NIGHT_VISION
            "STANDARD" -> STANDARD
            else -> SUNLIGHT_FLAT
        }
    }
}

enum class BarnThemeMode {
    SUNLIGHT_FLAT,
    NIGHT_VISION,
    STANDARD;

    companion object {
        fun fromPersisted(raw: String?): BarnThemeMode = when (raw?.trim()?.uppercase()) {
            "NIGHT_VISION" -> NIGHT_VISION
            "STANDARD" -> STANDARD
            else -> SUNLIGHT_FLAT
        }
    }
}
enum class FormMode { QUICK, DETAILED }
enum class FabSize { NORMAL, LARGE }

enum class DehorningEligibility {
    ELIGIBLE,
    BLOCKED_BUFFALO,
    BLOCKED_AGE_OVER_30D,
    UNKNOWN_REQUIRES_DOB
}

enum class AlertSeverity(val rank: Int) { RED(0), ORANGE(1), YELLOW(2) }

data class FarmerProfile(
    val farmerId: FarmerId,
    val ownerName: String,
    val farmName: String? = null,
    val village: String? = null,
    val coopName: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

data class Animal(
    val animalId: AnimalId,
    val farmerId: FarmerId,
    val tagNumber: String?,
    val previousTags: List<String>,
    val name: String,
    val species: Species,
    val breed: String,
    val sex: Sex,
    val ageEstimatorMode: AgeEstimatorMode,
    val dobEpochDay: Long?,
    val ageGroup: AgeGroup?,
    val lactationNumber: Int?,
    val motherId: AnimalId?,
    val fatherId: AnimalId?,
    val shedId: ShedId?,
    val reproStatus: ReproStatus?,
    val isQuarantined: Boolean,
    val withdrawalEndEpochDay: Long?,
    val acquisitionType: AcquisitionType,
    val purchaseDateEpochDay: Long?,
    val isGrandfatheredStored: Boolean,
    val photoPath: String?,
    val status: AnimalStatus,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

data class BarnAlert(
    val alertId: String,
    val animalId: AnimalId,
    val animalName: String,
    val severity: AlertSeverity,
    val dueOrExpiryEpochDay: Long,
    val messageKey: String
)

sealed interface TagConflict {
    data object None : TagConflict
    data class ExistsInActive(val existingAnimalId: AnimalId, val displayLabel: String) : TagConflict
    data class ExistsInArchived(val existingAnimalId: AnimalId, val displayLabel: String) : TagConflict
    data class ExistsInTrash(val existingAnimalId: AnimalId, val displayLabel: String) : TagConflict
}

sealed interface RestoreResult {
    data object Restored : RestoreResult
    data class NameCollision(val conflictingName: String, val suggestedName: String) : RestoreResult
}
