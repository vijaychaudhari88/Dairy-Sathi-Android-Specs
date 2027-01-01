# MVP Slice 3 Contracts: Veterinary Health, Mastitis, Withdrawal Locks & EVP Safety

> **Status:** Phase 2B — Locked Contracts (`Room v4 -> v5`)  
> **Parent Spec:** [slice-03-veterinary-health-and-evp.md](slice-03-veterinary-health-and-evp.md)  
> **Package Root:** `com.vghost.dairysathiapp`

---

## 1. Pure Kotlin Domain (`domain/` — `ZERO_ANDROID_IMPORTS`)

### 1.1 Preventive Care & Biological Locks (`domain/health/PreventiveCareValidators.kt`)
```kotlin
enum class DiseaseTarget { FMD, HS, BQ, BRUCELLOSIS, PPR, LSD, RABIES }
enum class ChemicalClass { BENZIMIDAZOLES, MACROCYCLIC_LACTONES, IMIDAZOTHIAZOLES }
enum class DehorningMethod { HOT_IRON, CAUSTIC_PASTE, SURGICAL }
enum class DehorningEligibility { ELIGIBLE, BLOCKED_BUFFALO, BLOCKED_AGE_OVER_30D, UNKNOWN_REQUIRES_DOB, ALREADY_DEHORNED }
enum class DismissalType { MEDICAL, FINANCIAL }

sealed interface ValidationResult {
    data object Allowed : ValidationResult
    data class SoftWarning(val code: String, val requiresOverrideReason: Boolean) : ValidationResult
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
        hasPriorBrucellosis: Boolean,
        overrideReason: String?
    ): ValidationResult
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
    ): ValidationResult

    fun nextDueEpochDay(ageDays: Int, administeredEpochDay: Long): Long
    // ageDays <= 180 -> +30L; ageDays > 180 -> +90L
}

object DehorningValidator {
    fun checkEligibility(
        species: Species,
        dobEpochDay: Long?,
        referenceEpochDay: Long,
        alreadyDehorned: Boolean
    ): DehorningEligibility
}
```

### 1.2 Clinical Treatment, Health Score, Quarantine & Withdrawal (`domain/health/ClinicalAndSafetyEngines.kt`)
```kotlin
enum class IssueType { ILLNESS_DISEASE, INJURY, ROUTINE_CHECK }
enum class ClinicalSeverity { MILD, MODERATE, SEVERE, CRITICAL }
enum class TreatmentType { EVP, VETERINARY, COMBINED, MONITORING_ONLY }
enum class MedicationRoute { ORAL, IM, IV, SC, TOPICAL, INTRAMAMMARY, OTHER }
enum class VetContactType { PHONE, FARM_VISIT, CLINIC }
enum class TreatmentOutcome { UNDER_TREATMENT, RECOVERING, RESOLVED, CHRONIC, DIED, EUTHANIZED }

data class HealthScoreInput(
    val totalDueVaccinations: Int,
    val onTimeVaccinationsWithin7Days: Int,
    val totalDueDewormings: Int,
    val onTimeDewormingsWithin7Days: Int,
    val diseaseEpisodesLast12Months: Int,
    val completedCases: Int,
    val recoveredCases: Int,
    val fastRecoveredUnder3Days: Int,
    val chronicOrDiedCases: Int,
    val hasActiveTreatmentOrSevereIssue: Boolean,
    val activeIllnessCount: Int,
    val chronicConditionCount: Int,
    val overdueMandatoryVaccineCount: Int,
    val overdueDewormingCount: Int
)

object HealthScoreCalculator {
    fun compute(input: HealthScoreInput): Int
    // Cold-start: totalDueVaccinations==0 -> 100.0; totalDueDewormings==0 -> 100.0; completedCases==0 -> 100.0
    // Weights: 30% Vac + 15% Deworm + 10% DiseaseBaseline + 20% RecoveryRate + 15% RecoverySpeed + 10% ActiveClear
    // roundToInt() before deductions (-20 active, -15 chronic, -10 vac, -5 deworm, -5 if >3 episodes/12m), .coerceIn(0, 100)
}

object WithdrawalCalculator {
    fun computeMonotonicEndEpochDay(
        existingEndEpochDay: Long?,
        treatmentEpochDay: Long,
        withdrawalDays: Int
    ): Long? = if (withdrawalDays <= 0) existingEndEpochDay
               else maxOf(existingEndEpochDay ?: 0L, treatmentEpochDay + withdrawalDays)

    fun isWithdrawalActive(withdrawalEndEpochDay: Long?, todayEpochDay: Long): Boolean =
        withdrawalEndEpochDay != null && todayEpochDay <= withdrawalEndEpochDay
}

object QuarantineGuard {
    fun canChangeAnimalStatus(isQuarantined: Boolean, targetStatus: AnimalStatus): Boolean =
        !(isQuarantined && (targetStatus == AnimalStatus.SOLD || targetStatus == AnimalStatus.TRANSFERRED))
}
```

### 1.3 Mastitis Matrix & NDDB EVP Safety (`domain/health/MastitisAndEvpEngines.kt`)
```kotlin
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
    val EXCLUDED_CONDITIONS: Set<String> // FMD, ANTHRAX, BRUCELLOSIS, LSD, RABIES, TB, FRACTURE, PROLAPSE, SNAKE_BITE, MILK_FEVER, ACUTE_BLOAT
    fun isEvpAllowed(conditionKey: String, severity: ClinicalSeverity, disclaimerAcknowledged: Boolean): ValidationResult
    fun hasRedFlag(input: EvpRedFlagInput): Boolean
}
```

### 1.4 Remainder-Safe Batch Paise Allocator (`domain/finance/BatchPaiseAllocator.kt`)
```kotlin
object BatchPaiseAllocator {
    fun split(totalCostPaise: Long, count: Int): List<Long>
    // require(totalCostPaise >= 0L && count > 0)
    // base = totalCostPaise / count; rem = (totalCostPaise % count).toInt()
    // First `rem` items receive `base + 1L`, remaining receive `base`
}
```

---

## 2. Room `v4 -> v5` Schema & DAOs (`data/local/`)

### 2.1 `AnimalEntity` Additive `v5` Columns
- `meat_withdrawal_until_epoch_day: Long?`
- `is_quarantined: Boolean = false`
- `quarantine_reason: String?`
- `quarantine_start_epoch_day: Long?`
- `quarantine_cleared_epoch_day: Long?`
- `quarantine_clearance_note: String?`
- `health_score: Int = 100`
- `economic_flag: Boolean = false`
- `last_health_check_epoch_day: Long?`
*(Retain existing `withdrawal_end_epoch_day` from `v3/v4`.)*

### 2.2 New `v5` Entities (`data/local/entity/`)
- `VaccinationRecordEntity` (`vaccination_records`)
- `DewormingRecordEntity` (`deworming_records`)
- `DehorningRecordEntity` (`dehorning_records`)
- `TreatmentRecordEntity` (`treatment_records`)
- `MastitisRecordEntity` (`mastitis_records`)
- `EvpProtocolLogEntity` (`evp_protocol_logs`)

All 6 entities use `OnConflictStrategy.ABORT` + `@Update` (never `REPLACE` on FK-parent tables), include `farmer_id`, `animal_id`, `is_deleted`, and the `v4` audit/sync mixin.

### 2.3 `farmer_id`-Scoped DAOs (`data/local/dao/`)
Every DAO (`VaccinationDao`, `DewormingDao`, `DehorningDao`, `TreatmentDao`, `MastitisDao`, `EvpProtocolLogDao`) MUST enforce `WHERE farmer_id = :farmerId AND is_deleted = 0` on both list queries and single-row `getById(farmerId: String, id: String)` lookups.

### 2.4 `Migration4To5` & `DatabaseMigrationGuard`
- Pre-open `PRAGMA wal_checkpoint(FULL)` + SHA-256 `PRE_ACTION` backup in `Documents/DairySathi/Backups/`.
- Inspect `PRAGMA table_info(animals)` before idempotent `ALTER TABLE animals ADD COLUMN ...`.
- Create the 6 `v5` tables and `farmer_id`-partitioned indexes inside a single transaction with `PRAGMA foreign_keys = ON`.
- Reuse existing `v4` `data_integrity_log` table without recreation.

---

## 3. Atomic `@Transaction` Repositories (`data/repository/`)
- `PreventiveCareRepository`:
  - `logVaccinationBatch(farmerId, batchId, items, totalCostPaise, nowEpochMs)`: inserts `N` `VaccinationRecordEntity` rows with `BatchPaiseAllocator.split(totalCostPaise, N)` and **1** consolidated `FinancialTransactionEntity` (`linked_record_type = "BATCH_VACCINATION"`, `linked_record_id = batchId`, `is_auto_generated = true`).
  - `logDewormingBatch(...)`: same atomic pattern + monotonic `withdrawal_end_epoch_day` / `meat_withdrawal_until_epoch_day` update on `animals`.
  - `logDehorning(...)`: Cattle-only `<30d` guard + atomic `EXPENSE` link.
- `TreatmentAndWithdrawalRepository`:
  - `saveTreatment(...)`: monotonic `withdrawal_end_epoch_day` & `meat_withdrawal_until_epoch_day` update, `DIED`/`EUTHANIZED` -> `AnimalStatus.DECEASED` cascade, `health_score` recompute, `is_auto_generated` `EXPENSE` link.
  - `deleteTreatment(...)`: hard-blocked if `todayEpochDay <= withdrawal_end_epoch_day`; otherwise soft-deletes and cascades to `financial_transactions`.
  - `setQuarantine(...)` / `clearQuarantine(...)`: updates `animals.is_quarantined` and clearance audit fields.
- `MastitisAndEvpRepository`:
  - `saveMastitisEpisode(...)`: quarter matrix + `>=3` lactation chronic `economic_flag` + withdrawal propagation.
  - `saveEvpLog(...)`: sets `vet_escalation_due_epoch_ms = nowMs + 24..48h` + `red_flag_triggered`.

---

## 4. Background Services (`services/`)
- `NightlyHealthAuditWorker` (`02:00 AM` + `>24h` stale-launch catch-up): `50`-row chunked transactions + `yield()`, emits withdrawal-clearance notifications, escalates `24h` untreated `SEVERE`/`CRITICAL` cases (`Alert 14`) and `24–48h` overdue EVP logs, refreshes stale `health_score` values, and logs broken invariants to `data_integrity_log`.
- `EvpFormularyLoader`: loads bundled `assets/nddb-evp-formulary.json` (`gu-IN`/`hi-IN`/`en-IN` botanical glossary).

---

## 5. Barn UI & `BarnStrings` (`ui/`)
- `HealthHubUiState` / `HealthHubViewModel`: `2×2` / `3×2` KPI tiles (`28.sp–32.sp` `Roboto Mono` `tabular-nums`), bottom-40% quick-entry actions, `>=60.dp` touch targets, `>=72.dp` Save CTAs.
- `Alerts`: `Alert 6` (Vac, `-7d`, dismissible `365d`), `Alert 7` (Deworm, `-5d`, non-dismissible for Females), `Alert 9` (Follow-up, `-1d`), `Alert 12` (Cow-Calf Dehorning `14–29d`, suppressed if `dob_epoch_day == null`), `Alert 13` (`UNDER_TREATMENT >14d`), `Alert 14` (`SEVERE`/`CRITICAL` `24h` untreated, `12h` repeat), Withdrawal Release Alert.
- `BarnStrings`: `100%` localized keys for `gu-IN`, `hi-IN`, `en-IN` with `0` raw English enum keys.
