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
