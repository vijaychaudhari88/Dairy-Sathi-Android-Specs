# `domain/`

Pure Kotlin domain layer (zero Android framework imports). Any edit under `domain/health/`, `domain/finance/`, or `domain/rules/` triggers the **High-Assurance Track** and `formal-dairy-sathi` verification (see [CONSTRAINTS.md](../../../../../../../../CONSTRAINTS.md)).

## Packages

### `finance/`
- **Interface:** `[BatchPaiseAllocator.kt:BatchPaiseAllocator.split]`
- **Invariants:** `totalCostPaise >= 0L`, `count > 0`, exact integer conservation (`sum(result) == totalCostPaise`, `+1` paise remainder to leading items).
- **Side Effects:** None.

### `health/`
- **Interface:** `BulkPreFlightGate`, `Alert19EpidemicEvaluator`, `AlertDismissalGuard`, `LineageLoopGuard` (`BulkAndAlertGuards.kt`); `HealthScoreCalculator`, `WithdrawalCalculator`, `QuarantineGuard` (`ClinicalAndSafetyEngines.kt`); `HealthAlertEvaluator` (`HealthAlertEvaluator.kt`); `EvpSafetyGate` (`MastitisAndEvpEngines.kt`); `VaccinationValidator`, `DewormingValidator`, `DehorningValidator` (`PreventiveCareValidators.kt`).
- **Invariants:**
  - `WithdrawalCalculator`: monotonic `max(existing, treatment + days)`.
  - `QuarantineGuard`: blocks `SOLD`/`TRANSFERRED` while quarantined.
  - `DehorningValidator`: cow-only, DOB required, `< 30d`, not already dehorned.
  - `VaccinationValidator`: blocks expired vaccines, `< 7d` repeat, PPR non-buffalo, Brucellosis outside `120..240d`/male/pregnant/repeat.
  - `DewormingValidator`: blocks expired dewormer and Albendazole in `< 45d`/unknown pregnancy.
  - `EvpSafetyGate`: requires disclaimer, blocks 11 `EXCLUDED_CONDITIONS` and `SEVERE`/`CRITICAL`; flags red-flag vitals (`> 103.0°F`, downer, bloat, prolapse).
  - `AlertDismissalGuard`: locks withdrawal/quarantine/urgent/follow-up/dehorning alerts from permanent dismissal.
  - `Alert19EpidemicEvaluator`: `>= 3` pregnancy losses in 30 days.
  - `LineageLoopGuard`: cycle break + hard cap of `5` hops.
- **Side Effects:** None.

### `model/`
- **Interface:** `DomainModels.kt` (value classes, `Species` [COW `280d/250d`, BUFFALO `310d/270d`], enums, `Animal`, `BarnAlert`), `BreedingModels.kt` (breeding DTOs/enums), `DashboardPreferencesModels.kt` (`DashboardLayoutCodec`).
- **Invariants:** `DashboardLayoutCodec` enforces `MIN_VISIBLE_SECTIONS = 2`.
- **Side Effects:** None.

### `repository/`
- **Interface:** `[BreedingRepository.kt:BreedingRepository]`, `[HealthRepository.kt:HealthRepository]` and request DTOs.
- **Invariants / Side Effects:** Interface contracts only (`None`).

### `rules/`
- **Interface:** `AlertPrioritySorter`, `AnimalDomainRules`, `BreedingAlertEvaluator`, `BreedingValidationEngine`, `CalvingDomainValidator`, `DailyLifeClock`, `EffectiveUtcClock`, `EstrusAndAiCalculator`, `IndianLocaleFormatter`, `PdAndBreedingKpiCalculator`, `PhoneticSearchMatcher`, `PinSecurityPolicy`, `ProductionStageMachine`.
- **Invariants:**
  - `AnimalDomainRules`: tag `^[A-Z0-9-]{1,20}$`, owner `>= 2` chars, name `2..50` chars, dehorning cow-only `< 30d`, `MALE` has `null` `reproStatus` and milk sale blocked.
  - `BreedingValidationEngine`: blocks male breeding, age `< 450d`, inbreeding (`fatherId == sire.animalId`); Category B override `1..200` chars; purchased grace `0..7d`.
  - `CalvingDomainValidator`: blocks future calving and inter-calving `< 240d`; Cow viable `250..320d`, Buffalo `270..350d`; distinct non-blank twin tags.
  - `DailyLifeClock`: `ADULT` requires `ageDays >= 450 && lactationNumber > 0`.
  - `EffectiveUtcClock`: monotonic floor preventing backward clock tampering.
  - `PdAndBreedingKpiCalculator`: PD `< 21d` hard-blocked; `21..59d` Category B early warning; dry target `ECD - 75d` (Cow) / `ECD - 90d` (Buffalo).
  - `ProductionStageMachine`: `MILKING` xor `DRY`, `PREGNANT` xor `OPEN` xor `BARREN`.
  - `DefaultPinSecurityPolicy`: 4-digit PIN, PBKDF2-HMAC-SHA256 (`10,000` iter), constant-time compare, 5-attempt / `30s` lockout.
- **Side Effects:** None.

### `theme/`
- **Interface:** `[ThemeScheduleResolver.kt:ThemeScheduleResolver]` (`resolve`, `resolveForLocalHour`, `nextBoundaryMillis`).
- **Invariants:** `AUTO_SCHEDULE` maps `04:00..05:59` → `NIGHT_VISION`, `06:00..19:59` → `SUNLIGHT_FLAT`, `20:00..03:59` → `STANDARD`; `nextBoundaryMillis >= 1000ms`.
- **Side Effects:** None.
