# Dairy Sathi — Progress Log

## Slice 1: MVP Foundation & Animal Master (`master` @ `f372f66`)
- **Date:** 2026-12-04
- **Status:** Verified & Merged (`feat/slice-01-mvp-foundation` -> `master`)
- **Deliverables (`T01`–`T08`):**
  - `T01`: Pure Kotlin `domain/` layer (`AnimalDomainRules`, `AlertPrioritySorter`, `PhoneticSearchMatcher`, `IndianLocaleFormatter`, `PinSecurityPolicy`).
  - `T02`: Room SQLite `v3.2.0` WAL database (`DairySathiDatabase`), `@Fts4` (`animals_fts`), partial unique indexes, `ForeignKey.SET_NULL` lineage safety, atomic repositories.
  - `T03`: Barn Themes (`SUNLIGHT_FLAT` `7:1` & `NIGHT_VISION`), `<100ms` Indic localization (`gu-IN` / `hi-IN` / `en-IN` + `"EN"` fallback badge), `BarnScaffold` (`60.dp` targets, `2.dp` borders, `0.dp` shadow).
  - `T04`: 3-step Onboarding (`guest_<UUID>`), salted PBKDF2 4-digit PIN + Biometric App Lock, `15m` background auto-lock, 5-attempt `30s` lockout, `FLAG_SECURE`.
  - `T05`: WAL-checkpointed `JSON`/`CSV`/`ZIP` local backup & restore with `PRE_ACTION` rollback, `WorkManager` `02:00 AM` backup & trash purge workers, `drive.file` upload worker.
  - `T06`: Quick/Detailed Animal Form, `ON_BLUR` tag collision + Trash restore, `NonCancellable` `form_drafts` auto-save, EXIF-stripped `<= 200 KB` (`500 KB` cap) `LocalPhotoCompressor`.
  - `T07`: `<50ms` offline `@Fts4` + abugida phonetic/Levenshtein search, 5-tab priority-sorted Animal Master List, 30-day Trash with `NameCollision` rename & `DELETE` guard.
  - `T08`: 7-Card Animal Profile, 4 MVP Home Dashboard Widgets, Core MVP Settings, and read-only Slice 1 stubs (`BreedingHealthStubScreen`, `EvpGuideStubScreen`, `HelpAboutStubScreen`).
- **Verification Gate:**
  - `adev ./gradlew testDebugUnitTest --rerun-tasks --no-daemon`: `57` tests across `11` suites (`0` skipped, `0` failures, `0` errors).
  - `adev ./gradlew assembleDebug --no-daemon`: `BUILD SUCCESSFUL` (`app/build/outputs/apk/debug/app-debug.apk`, `13.7M`).

## Slice 2: Daily Life Clock, Breeding, Pregnancy Diagnosis & Calving (`master` @ `02d125b`)
- **Date:** 2026-12-13
- **Status:** DONE — Verified & Merged (`feat/slice-02-breeding-and-reproduction` -> `master`)
- **Deliverables (`T01`–`T08`):**
  - `T01`: Pure Kotlin `domain/` Daily Life Clock, `ProductionStageMachine`, `EffectiveUtcClock` monotonic anti-tampering, `BreedingAlertEvaluator`.
  - `T02`: Pure Kotlin `EstrusAndAiCalculator`, `PdAndBreedingKpiCalculator`, `CalvingDomainValidator`, `BreedingValidationEngine` (Categories A–F).
  - `T03`: Room `v4` (`DairySathiDatabase`), `MIGRATION_3_4` + pre-open WAL-checkpointed `PRE_ACTION` backup guard, 10 `v4` entities & DAOs, atomic `@Transaction` `BreedingRepositoryImpl`.
  - `T04`: `DailyLifecycleAndIntegrityWorker` (`02:00 AM` `WorkManager` + `>24h` catch-up, 8-category `data_integrity_log` scan & self-healing, `730d` cold archive, `50`-row chunked transactions).
  - `T05`: `HeatFormScreen` & `AiFormScreen` (Quick/Detailed modes, Night-Aware AI Window, Inbreeding hard block, `48h` proxy heat modal, `36h` split-service/auto-fail, `72.dp` CTAs, `FlowRow` Indic chips).
  - `T06`: `PdFormScreen` & `CalvingFormScreen` (`<21d` PD hard block, ECD/Dry-Off dates, `TWIN` workflow, Stillbirth/Prolapse & Abortion handling, `gu-IN`/`hi-IN`/`en-IN`).
  - `T07`: Tab 3 `BreedingHubScreen` (2×2 `Roboto Mono` KPIs, Barren watchlist & `[Mark as Barren]` modal), Animal Profile Card 5 Reproductive Timeline, live Breeding Alerts in `HomeViewModel`.
  - `T08`: Multi-viewport `Slice2BarnVisualProofTest` (`w360dp`/`w412dp`, `1.0x`/`1.5x` font scales, `SUNLIGHT_FLAT`/`NIGHT_VISION`, `gu-IN`/`hi-IN`) & `Slice2EndToEndBreedingLifecycleTest`.
- **Verification Gate:**
  - `adev ./gradlew testDebugUnitTest --rerun-tasks --no-daemon`: `139` tests across `20` suites (`0` failed, `0` errors, `0` skipped).
  - `adev ./gradlew assembleDebug --no-daemon`: `BUILD SUCCESSFUL` (`app/build/outputs/apk/debug/app-debug.apk`, `14.3M`).
  - `ZERO_ANDROID_IMPORTS` (`domain/`) & `UI_FLAT_OK` (`ui/`).
- **Next Target:** **MVP Slice 3: Veterinary Health & EVP Safety**

## Slice 3: Veterinary Health, Preventive Care, Mastitis Matrix, Milk Withdrawal Locks & EVP First-Aid Safety (`master`)
- **Date:** 2026-12-16
- **Status:** DONE — Verified & Merged (`feat/slice-03-veterinary-health-and-evp` -> `master`)
- **Deliverables (`T01`–`T08`):**
  - `T01`: Pure Kotlin `domain/` (`PreventiveCareValidators`, `ClinicalAndSafetyEngines`, `MastitisAndEvpEngines`, `BatchPaiseAllocator`, `HealthRepository`).
  - `T02`: Room `v5` (`DairySathiDatabase`), `MIGRATION_4_5` + pre-open WAL-checkpointed `PRE_ACTION` backup/rollback guard, `5.json` schema export, 6 `v5` tables & `farmer_id`-scoped `HealthDaos`.
  - `T03`: Atomic `@Transaction` `HealthRepositoryImpl` (single & cohort batch paise ledger writes, monotonic milk/meat withdrawal & quarantine propagation, `0–100` `health_score`, 4-quarter mastitis, NDDB EVP logging, Category F soft-delete/edit cascades).
  - `T04`: Pure Kotlin `HealthAlertEvaluator` (`Alerts 6, 7, 9, 12, 13, 14` + Active Milk Withdrawal & Expiry Release) and `50`-row chunked `02:00 AM` `HealthAndWithdrawalAuditWorker`.
  - `T05`: Tab 3 `HealthHubSection` (`સંવર્ધન/આરોગ્ય`), Single & Cohort Batch Vaccination/Deworming Forms + History Registers, Cattle-Only `<30d` Calf Dehorning Form + Audit Register.
  - `T06`: Clinical Treatment Quick/Detailed Form & Register, Biosecurity Quarantine Controls & `SOLD`/`TRANSFERRED` Movement Lock, Pinned Active Milk Withdrawal Safety Banner + Commercial Milk Sale (`Sold = 0`) Lock.
  - `T07`: 4-Quarter Mastitis Matrix (`LF, RF, LH, RH`), Offline NDDB/ICAR EVP Herbal First-Aid Formulary (`nddb-evp-formulary.json`), Explicit Acknowledgment Modal, Persistent Disclaimer & Red-Flag Emergency Escalation.
  - `T08`: Animal Profile Card 1 Health Score Pill, `QUARANTINE` Badge & Pinned Withdrawal Banner; Card 5 Unified Health History Timeline; `Slice3HealthStrings` (`gu-IN`/`hi-IN`/`en-IN`); `Slice3BarnVisualProofTest` (`w360dp`/`w412dp`).
- **Verification Gate:**
  - `adev ./gradlew testDebugUnitTest --rerun-tasks --no-daemon`: `184` tests across `30` suites (`0` failed, `0` errors, `0` skipped).
  - `adev ./gradlew assembleDebug --no-daemon`: `BUILD SUCCESSFUL` (`app/build/outputs/apk/debug/app-debug.apk`, `14.5M`).
  - `ZERO_ANDROID_IMPORTS` (`domain/`) & `UI_FLAT_OK` (`ui/`).
- **Next Target:** **Phase 7 — Archive & Ratchet (`/egm:egm-drift-report` + `/retro`)**
