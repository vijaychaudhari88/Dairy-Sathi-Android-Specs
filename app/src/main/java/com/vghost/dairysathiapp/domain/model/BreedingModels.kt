package com.vghost.dairysathiapp.domain.model

@JvmInline value class HeatId(val value: String)
@JvmInline value class AiId(val value: String)
@JvmInline value class PdId(val value: String)
@JvmInline value class CalvingId(val value: String)
@JvmInline value class TransactionId(val value: String)
@JvmInline value class HistoryId(val value: String)

enum class Slice2AgeGroup { CALF, WEANER, HEIFER, YOUNG_BULL, BULL, ADULT }

enum class ProductionDimension { LACTATION, REPRODUCTION, POST_PARTUM }

enum class ProductionStage { MILKING, DRY, PREGNANT, OPEN, BARREN, RECENTLY_CALVED, NA }

enum class MilkingOverride { AUTO, YES, NO }

enum class HeatIntensity(val wmaWeight: Double) {
    VERY_STRONG(1.5), STRONG(1.5), MODERATE(1.0), NOT_SPECIFIED(1.0), WEAK(0.7), SILENT(0.5)
}

enum class HeatTimePeriod { MORNING, AFTERNOON, EVENING, NIGHT }

enum class HeatEntryMethod { MANUAL, VOICE, AUTO_FROM_AI }

enum class CycleRegularity { REGULAR, SLIGHTLY_IRREGULAR, IRREGULAR, SHORT_CYCLE, LONG_CYCLE }

enum class AiWindowZone { GREEN, YELLOW, RED }

enum class PendingAiAction { SPLIT_SERVICE_MERGE, PROMPT_AUTO_FAIL, AUTO_FAIL_CASCADE, NO_CONFLICT }

enum class SemenType { CONVENTIONAL, SEX_SORTED }

enum class BullType { REGISTERED_SEMEN, LOCAL_BULL }

enum class PdResult { PENDING, POSITIVE, NEGATIVE, INCONCLUSIVE }

enum class PdTestOutcome { PREGNANT, NOT_PREGNANT, INCONCLUSIVE }

enum class CalvingType { NORMAL, ASSISTED, C_SECTION }

enum class CalfCountType { SINGLE, TWIN }

enum class CalfBirthStatus { ALIVE_HEALTHY, ALIVE_WITH_ISSUES, STILLBORN, DIED_SHORTLY_AFTER }

enum class PostCalvingHealth { EXCELLENT, GOOD, FAIR, POOR, CRITICAL }

enum class ExitReason { SOLD, DECEASED, TRANSFERRED }

enum class BarrenReason { AGE, REPEAT_BREEDER, VET_DIAGNOSIS, UNKNOWN }

enum class ValidationCategory { A_HARD_BLOCK, B_DATE_OVERRIDE, C_STATUS_CONFLICT, D_MISSING_PREREQ, E_DUPLICATE, F_RETROACTIVE_CASCADE }

enum class IntegritySeverity { LOW, MEDIUM, HIGH }

// ---------- Slice 2 breeding repository DTOs (pure Kotlin, zero Android imports) ----------

data class BreedingHubSummary(
    val farmerId: FarmerId,
    val todayEpochDay: Long,
    val inHeatCount: Int = 0,
    val bredAiCount: Int = 0,
    val pregnantCount: Int = 0,
    val dryCount: Int = 0,
    val overdueBreedCount: Int = 0,
    val repeatBreederCount: Int = 0,
    val watchlistAnimalIds: List<AnimalId> = emptyList()
)

data class BreedingTimelineEvent(
    val eventId: String,
    val animalId: AnimalId,
    val eventType: String,
    val recordedAtEpochDay: Long,
    val payloadJson: String = "{}"
)

data class RecordHeatRequest(
    val animalId: AnimalId,
    val heatDateEpochDay: Long,
    val intensity: HeatIntensity,
    val symptoms: Set<String> = emptySet(),
    val entryMethod: HeatEntryMethod = HeatEntryMethod.MANUAL,
    val notes: String? = null,
    val heatTimestampMs: Long? = null,
    val categoryCConfirmed: Boolean = false,
    val farmerId: FarmerId
)

data class RecordAiRequest(
    val animalId: AnimalId,
    val heatId: HeatId?,
    val aiDateEpochDay: Long,
    val semenType: SemenType,
    val bullType: BullType? = null,
    val sireId: String? = null,
    val costPaise: Paise? = null,
    val notes: String? = null,
    val aiTimestampMs: Long? = null,
    val autoFailConfirmed: Boolean = false,
    val skipProxyHeat: Boolean = false,
    val farmerId: FarmerId
)

data class RecordPdRequest(
    val animalId: AnimalId,
    val linkedAiId: AiId?,
    val pdDateEpochDay: Long,
    val daysPostAi: Int,
    val outcome: PdTestOutcome,
    val result: PdResult,
    val costPaise: Paise? = null,
    val notes: String? = null,
    val farmerId: FarmerId
)

data class RecordCalvingRequest(
    val animalId: AnimalId,
    val linkedAiId: AiId?,
    val calvingDateEpochDay: Long,
    val calvingType: CalvingType,
    val calfCountType: CalfCountType,
    val calfBirthStatus: CalfBirthStatus,
    val postCalvingHealth: PostCalvingHealth,
    val calf1Name: String? = null,
    val calf2Name: String? = null,
    val calf1Sex: Sex = Sex.FEMALE,
    val calf1Tag: String? = null,
    val calf1BirthStatus: CalfBirthStatus = calfBirthStatus,
    val calf2Sex: Sex? = null,
    val calf2Tag: String? = null,
    val calf2BirthStatus: CalfBirthStatus? = null,
    val hasUterineProlapse: Boolean = false,
    val costPaise: Paise? = null,
    val placeholderBackfillIfMissingAi: Boolean = false,
    val todayEpochDay: Long = calvingDateEpochDay,
    val notes: String? = null,
    val farmerId: FarmerId
)
