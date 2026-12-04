# Slice 2 Kotlin & Room Contracts (`com.vghost.dairysathiapp`)

Compile-ready interface, model, Room `@Entity`/`@Dao`/`Migration(3, 4)`, `WorkManager`, and Compose MVI contracts for Slice 2 (`schema_v4`). All `domain/` types have **zero** Android/Room imports.

---

## 1. `domain/` Contracts (`com.vghost.dairysathiapp.domain`)

### 1.1 Value Classes & Slice 2 Enums (`domain/model/BreedingModels.kt`)
```kotlin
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
```

### 1.2 Monotonic Clock, Life Clock & Multi-Stage Rules (`domain/rules/`)
```kotlin
package com.vghost.dairysathiapp.domain.rules

interface EffectiveUtcClock {
    fun nowUtcMs(lastKnownServerNormalizedAtMs: Long?): Long
    fun todayEpochDay(lastKnownServerNormalizedAtMs: Long?): Long
    // effectiveMs = max(lastKnownServerNormalizedAtMs ?: 0L, anchorUtcMs + elapsedRealtimeDeltaMs)
}

object DailyLifeClock {
    const val WEANER_MIN_DAYS = 210
    const val HEIFER_OR_YOUNG_BULL_MIN_DAYS = 395
    const val BREEDING_MIN_DAYS = 450      // 15 months (Heat, AI, Calving floor)
    const val BULL_OR_MILK_MIN_DAYS = 730  // 24-25 months (Bull & Milk floor)
    const val LOW_FERTILITY_HEIFER_DAYS = 1460 // 48 months advisory

    fun evaluateAgeGroup(
        sex: Sex,
        dobEpochDay: Long?,
        lactationNumber: Int,
        todayEpochDay: Long,
        fallbackGroup: Slice2AgeGroup?
    ): Slice2AgeGroup

    fun isRecentlyCalved(lastCalvingEpochDay: Long?, todayEpochDay: Long): Boolean // 0..7d
    fun isGrandfatheredReadTime(
        acquisitionType: AcquisitionType,
        dateOfEntryEpochDay: Long?,
        storedFlag: Boolean,
        todayEpochDay: Long
    ): Boolean // storedFlag || (PURCHASED && todayEpochDay >= entry + 8)
}

object ProductionStageMachine {
    fun validateActiveStages(stages: Map<ProductionDimension, ProductionStage>): Boolean
    fun applyQualifyingCalving(
        currentStages: Map<ProductionDimension, ProductionStage>,
        milkingOverride: MilkingOverride
    ): Map<ProductionDimension, ProductionStage>
    fun applyPositivePd(currentStages: Map<ProductionDimension, ProductionStage>): Map<ProductionDimension, ProductionStage>
    fun applyNegativePdOrAutoFail(currentStages: Map<ProductionDimension, ProductionStage>): Map<ProductionDimension, ProductionStage>
    fun applyPregnancyLoss(currentStages: Map<ProductionDimension, ProductionStage>): Map<ProductionDimension, ProductionStage>
    fun applyDryOff(
        currentStages: Map<ProductionDimension, ProductionStage>,
        milkingOverride: MilkingOverride
    ): Map<ProductionDimension, ProductionStage>
}
```

### 1.3 Breeding, AI, PD, Calving & Validation Contracts (`domain/rules/`)
```kotlin
package com.vghost.dairysathiapp.domain.rules

object EstrusAndAiCalculator {
    fun normalizeSymptomsAndIntensity(symptoms: Set<String>, requested: HeatIntensity): Pair<Set<String>, HeatIntensity>
    fun classifyCycleInterval(deltaDays: Int): CycleRegularity
    fun predictNextHeatEpochDay(species: Species, heatsDesc: List<HeatSnapshot>): HeatPrediction
    fun evaluateNightAwareAiWindow(heatUtcMs: Long, serviceStartHour: Int = 7, serviceEndHour: Int = 19): AiWindowResult
    fun computeBackwardProxyHeat(aiUtcMs: Long): ProxyHeatTarget // AI - 12h, clamped backward to 19:00 on D-1 if outside 07:00..19:00
    fun evaluatePendingAiConflict(species: Species, pendingAiUtcMs: Long, newEventUtcMs: Long, isNewHeat: Boolean): PendingAiResolution
    // <36h AI -> SPLIT_SERVICE_MERGE; 36h..17d -> PROMPT_AUTO_FAIL; >=18d Cow / >=20d Buffalo -> AUTO_FAIL_CASCADE
}

object PdAndBreedingKpiCalculator {
    fun evaluatePdWindow(daysPostAi: Int): PdWindowValidation // <21d HARD_BLOCK, 21..59d CATEGORY_B, 60..90d OPTIMAL, >100d LATE_WARN
    fun computeExpectedCalvingEpochDay(species: Species, aiEpochDay: Long): Long // +280d / +310d
    fun computeDryTargetEpochDay(species: Species, ecdEpochDay: Long): Long // ECD - 75d / -90d
    fun computeBreedingKpis(ais: List<AiSnapshot>, pds: List<PdSnapshot>, calvings: List<CalvingSnapshot>, heats: List<HeatSnapshot>): BreedingKpis
}

object CalvingDomainValidator {
    fun validateCalvingDates(species: Species, calvingEpochDay: Long, aiEpochDay: Long?, lastCalvingEpochDay: Long?, todayEpochDay: Long): CalvingDateDecision
    // Allowed linked-AI: 250..320d Cow / 270..350d Buffalo; <250d / <270d -> ABORTION_ONLY
    fun evaluateOutcome(species: Species, gestationDays: Int?, calfStatuses: List<CalfBirthStatus>, hasUterineProlapse: Boolean): CalvingOutcomeDecision
    fun buildNewbornCalfName(motherName: String, nextLactationNumber: Int): String // "[MotherName]-C[Lactation#]"
}

object BreedingAlertEvaluator {
    fun evaluateAnimalAlerts(animal: AnimalBreedingSnapshot, todayEpochDay: Long): List<BarnAlert>
    // Evaluates Alerts 1, 2, 3, 4, 5/11, 8, 9, 10, 17 (Retained Placenta 18h), Neonatal & Cow-Calf Dehorning (Day 14..29, hard-expires Day 30)
}
```

### 1.4 Repository Interfaces (`domain/repository/BreedingRepository.kt`)
```kotlin
package com.vghost.dairysathiapp.domain.repository

interface BreedingRepository {
    fun observeTab3Hub(farmerId: FarmerId, todayEpochDay: Long): kotlinx.coroutines.flow.Flow<BreedingHubSummary>
    fun observeAnimalTimeline(animalId: AnimalId): kotlinx.coroutines.flow.Flow<List<BreedingTimelineEvent>>
    suspend fun recordHeat(request: RecordHeatRequest): Result<HeatId>
    suspend fun recordAi(request: RecordAiRequest): Result<AiId>
    suspend fun verifyProxyHeat(heatId: HeatId, farmerId: FarmerId): Result<Unit>
    suspend fun recordPd(request: RecordPdRequest): Result<PdId>
    suspend fun recordCalving(request: RecordCalvingRequest): Result<CalvingId>
    suspend fun markAsBarren(animalId: AnimalId, reason: BarrenReason, todayEpochDay: Long): Result<Unit>
    suspend fun exitAnimal(animalId: AnimalId, reason: ExitReason, exitEpochDay: Long): Result<Unit>
    suspend fun restoreExitedAnimal(animalId: AnimalId, todayEpochDay: Long): Result<Unit>
    suspend fun undoRecentEdit(historyId: HistoryId): Result<Unit> // <= 24h
    suspend fun deleteCalvingRecord(calvingId: CalvingId): Result<Unit> // Hard-blocked if any calf_animal_id exists in animals
}
```

---

## 2. `data/` Contracts (`com.vghost.dairysathiapp.data.local`)

### 2.1 Room `@Entity` Additions (`version = 4`, `schema_v4`)
All new operational entities include `farmer_id` (`TEXT NOT NULL REFERENCES farmers(farmer_id)`), `created_at`, `updated_at`, `user_recorded_at`, `server_normalized_at`, `firebase_synced`, `device_last_modified`, and `is_deleted` (`INT NOT NULL DEFAULT 0`).

- **`AnimalEntity` (`animals` additive columns in `v4`):** Reuses `lactation_number` (`INT DEFAULT 0`); adds `date_of_entry_epoch_day`, `total_calvings`, `days_in_milk`, `last_breeding_date_epoch_day`, `last_heat_date_epoch_day`, `last_calving_date_epoch_day`, `expected_calving_date_epoch_day`, `conception_date_epoch_day`, `dry_date_epoch_day`, `breeding_attempts`, `consecutive_ai_failures`, `repeat_breeder_flag`, `lifetime_pregnancy_loss_count`, `last_pregnancy_loss_date_epoch_day`, `last_pregnancy_loss_phase`, `earliest_rebreed_date_epoch_day`, `economic_flag`, `lactation_type`, `dry_ended_early`, `dry_ended_early_reason`, `exit_reason`, `exit_date_epoch_day`, `barren_reason`, `barren_marked_epoch_day`.
- **New Entities:** `ProductionStatusEntity` (`production_status` with `dimension`), `HeatRecordEntity` (`heat_records`), `AiRecordEntity` (`ai_records`), `PregnancyTestEntity` (`pregnancy_tests`), `CalvingRecordEntity` (`calving_records` with `ai_id`), `CalfDetailEntity` (`calf_details`), `DataIntegrityLogEntity` (`data_integrity_log`), `DismissedAlertArchiveEntity` (`dismissed_alerts_archive`), `FinancialTransactionEntity` (`financial_transactions`), and `EditHistoryEntity` (`edit_history`).

### 2.2 `MIGRATION_3_4` & Pre-Open `PRE_ACTION` Backup Guard
1. **Pre-Open Backup:** Before `Room.databaseBuilder(...).addMigrations(MIGRATION_3_4)` opens `dairy_sathi.db`, `DatabaseMigrationGuard` copies `dairy_sathi.db` (+ checkpointed WAL) to `Documents/DairySathi/Backups/pre_migration_v3_v4_<timestamp>.db` and verifies `checksum_sha256`.
2. **`MIGRATION_3_4` DDL Sequence:**
   - `ALTER TABLE animals ADD COLUMN ...` for all 24 additive `v4` columns (`lactation_number` reused; `UPDATE animals SET lactation_number = COALESCE(lactation_number, 0)` and `UPDATE animals SET date_of_entry_epoch_day = COALESCE(purchase_date_epoch_day, created_at / 86400000)`).
   - `CREATE INDEX IF NOT EXISTS idx_animals_farmer_status_sex_age ON animals(farmer_id, status, sex, age_group)` and `idx_animals_farmer_species_breed_status ON animals(farmer_id, species, breed, status)`.
   - `CREATE TABLE IF NOT EXISTS` for `production_status`, `heat_records`, `ai_records`, `pregnancy_tests`, `calving_records`, `calf_details`, `data_integrity_log`, `dismissed_alerts_archive`, `financial_transactions`, and `edit_history`.
   - `IntegrityCallback.ensurePartialUniqueIndexes(db)` creates:
     - `idx_production_status_active_dim ON production_status(animal_id, dimension) WHERE is_active = 1 AND is_deleted = 0`
     - `idx_heat_records_unique_day ON heat_records(farmer_id, animal_id, heat_date_epoch_day) WHERE is_deleted = 0`
     - `idx_ai_records_unique_day ON ai_records(farmer_id, animal_id, ai_date_epoch_day) WHERE is_deleted = 0`
     - Preserves `idx_animals_tag_unique` (`WHERE tag_number IS NOT NULL`) and `idx_animals_active_name_unique` (`WHERE status = 'ACTIVE'`).

---

## 3. `services/` (`WorkManager` Workers)
- `DailyLifeClockAndIntegrityWorker(context, params)` — `PeriodicWorkRequest` (`24h`, `02:00 AM` local flex, plus foreground launch catch-up if `> 24h` stale). Processes persistence in `50`-row `db.withTransaction` chunks with `yield()` between chunks:
  1. Persists promoted `animals.age_group` and `48m` nulliparous Heifer advisories (`farm_activities`).
  2. Expires `RECENTLY_CALVED` on Day 8, ratchets Day-8 `PURCHASED` animals to `is_grandfathered = 1`, activates Day-60 `OPEN`, and runs Barren watchlist scans.
  3. Runs 8-category `data_integrity_log` scan + `>30d` Trash purge + `730d` cold archive migration (exempting `animals`, Dams/Sires, and `financial_transactions`).

---

## 4. `ui/` MVI & Compose Test-Tag Contracts (`com.vghost.dairysathiapp.ui`)

### 4.1 Barn Ergonomics & Theme Enforcement
- `72.dp` primary Save/Confirm CTAs use `#111827` fill + `#FFFFFF` `contentColor` (`>= 17:1` contrast) in `SUNLIGHT_FLAT` and `#F59E0B` fill + `#000000` `contentColor` in `NIGHT_VISION`.
- `NIGHT_VISION` uses `#1A0505` surface, `#7F1D1D` border, and `#F59E0B`/`#FCA5A5` status accents across Optimal AI Window, PD Window, and Alert cards (zero `#E3F2FD` blue or `#22C55E` green).
- All forms wrap multi-option Indic chips in `FlowRow` (`>= 60.dp`, `1.5x` line-height, `+30%` buffer) and flush `form_drafts` via `withContext(NonCancellable)` on `ON_STOP` / `onCleared()`.

### 4.2 ViewModels & Stable Test Tags
- `HeatFormViewModel` (`HeatFormState`, `HeatFormAction`): `HEAT_FORM_ANIMAL_PICKER`, `HEAT_FORM_DATE_FIELD`, `HEAT_FORM_DATE_CHIPS`, `HEAT_FORM_INTENSITY_CHIPS`, `HEAT_FORM_MODE_TOGGLE`, `HEAT_FORM_SYMPTOMS`, `HEAT_FORM_NOTES`, `HEAT_FORM_SAVE_BUTTON`.
- `AiFormViewModel` (`AiFormState`, `AiFormAction`): `AI_FORM_ANIMAL_PICKER`, `AI_FORM_HEAT_REF`, `AI_FORM_DATE_FIELD`, `AI_FORM_MODE_TOGGLE`, `AI_FORM_SIRE_TYPE`, `AI_FORM_COST_FIELD`, `AI_FORM_INBREEDING_BANNER`, `AI_FORM_PROXY_HEAT_MODAL`, `AI_FORM_AUTO_FAIL_DIALOG`, `AI_FORM_SAVE_BUTTON`.
- `PdFormViewModel` (`PdFormState`, `PdFormAction`): `PD_FORM_ANIMAL_PICKER`, `PD_FORM_LINKED_AI`, `PD_FORM_DATE_FIELD`, `PD_FORM_DAYS_POST_AI`, `PD_FORM_WINDOW_BANNER`, `PD_FORM_RESULT_CHIPS`, `PD_FORM_SAVE_BUTTON`.
- `CalvingFormViewModel` (`CalvingFormState`, `CalvingFormAction`): `CALVING_FORM_MOTHER_PICKER`, `CALVING_FORM_TYPE_CHIPS`, `CALVING_FORM_EASE_CHIPS`, `CALVING_FORM_COMPLICATIONS`, `CALVING_FORM_CALF_COUNT`, `CALVING_FORM_SAVE_BUTTON`.
- `BreedingHubViewModel` (`BreedingHubState`, `BreedingHubAction`): `BREEDING_HUB_KPI_CR`, `BREEDING_HUB_KPI_SPC`, `BREEDING_HUB_KPI_ICP`, `BREEDING_HUB_KPI_HDR`, `BREEDING_HUB_WATCHLIST`, `BREEDING_HUB_MARK_BARREN_BUTTON`.
