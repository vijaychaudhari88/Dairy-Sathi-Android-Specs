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

## Home Layered Flat Design & Field-First Design System v2 (`master` @ `aefa5dd`)
- **Date:** 2026-12-20
- **Status:** DONE — Verified & Merged (`feat/design-system-field-first-v2` + `feat/home-dashboard-visual-polish` -> `master` via `--no-ff` merge `aefa5dd`; both local branches deleted with `-d`; `git diff 63770c6 HEAD` empty)
- **Commit Chain (`10` commits above `643b7ad`):**
  - `c814ed8`: Home dashboard layered barn flat design (`#F1F5F9` canvas, `#FFFFFF` cards, semantic KPI tiles, `HomeDashboardVisualCraftTest`).
  - `c0c6fec`: `T01` — `BarnThemePreference`, `BarnThemeMode.STANDARD`, clock-injectable `ThemeScheduleResolver`.
  - `1c0e82c`: `T02` — `datastore-preferences:1.3.0` launch cache (`BarnDisplayCache`), column-scoped `UserPreferencesDao` updates + `insertIfAbsent`, `DisplayPreferenceStore` (`writeMutex` + `mutationVersion`), `ThemeClockLifecycleObserver`, zero-flicker `MainActivity` boot, `DairySathiDatabase.SCHEMA_VERSION = 5` (no schema bump).
  - `21416e1`: `T03` — Gate 5 `#1E40AF` Cobalt (`CONSTRAINTS.md:73`, `.interface-design/system.md:14`), Gate 3 `10` bundled static `.ttf` fonts + `SIL OFL 1.1` licenses, modular `ui/theme/{Color,Typography,Dimens,Theme}.kt`, `TypographyAndTintTest`.
  - `d219ffa`: Warmed `n=11, warmup=3` median latency probe in `DairySathiDatabaseContractTest`.
  - `cd72766`: `T04` — Gate 4 `VIBRATE`, `BarnHaptics`, `BarnSnackbarHost`, `BarnBottomNavBar` icon pairs + IME/route/media hide + `<= 1.5x` label clamp, dynamic `Room v5` footer, `0.80f` `modalScrim`, zero inline color literals outside `Color.kt`, `HapticsAndChromeTest`.
  - `7e4f58b`: `T05` — Localized `Settings > Language & Display`, live preview card, quick theme toggle in Drawer & `QuickActionsSheet`, ASCII `0–9` digits in `BarnStrings`, `SettingsDisplayAndDigitsTest`.
  - `11aba5e`: Robolectric draft-write probe bounds (`min<10ms`, `median<20ms`, `max<250ms`; quiet-CI / device `androidTest` enforces median `< 10.0ms`).
  - `34b99ed`: `T06` — Visual proof matrix (`FieldFirstV2MatrixTest`) & `HomeScreen` compact single-column reflow.
  - `63770c6`: Phase 4 fixes — `@Composable @ReadOnlyComposable` `BarnTypography` getters, `MainActivity` `snapshotFlow` reads (`resolveEffectiveLocale`), `1.8f` `HomeScreen` reflow threshold, `7` `AlertDialog` `containerColor`/`contentColor` tokens, `SettingsViewModel` store/injected `Clock`, removed unused `FabBottomClearance`, `Phase4FixTest`.
- **Verification Gate (Uncached Phase 6):**
  - `adev ./gradlew testDebugUnitTest --rerun-tasks --no-daemon`: `exit 0`, `32/32` executed, `BUILD SUCCESSFUL in 5m 28s` (`suites=38 tests=230 skipped=0 failures=0 errors=0`).
  - `DairySathiDatabaseContractTest` draft write latency (`n=11, warmup=3`): `min=4.884ms median=8.632ms max=22.915ms`.
  - `adev ./gradlew assembleDebug --no-daemon`: `exit 0`, `BUILD SUCCESSFUL in 1m 18s` (`app/build/outputs/apk/debug/app-debug.apk`, `17,614,022` bytes).
  - Static gates (`c814ed8..HEAD`): `ZERO_ANDROID_IMPORTS` (`0` hits), `UI_FLAT_OK` (`0` hits), `COLOR_DRIFT` (`0` hits), `ASCII_DIGITS` (`0` hits), `FabBottomClearance` (`0` hits), `app/schemas/` diff empty (`5.json` unchanged), `0` new `OnConflictStrategy.REPLACE` or missing `farmer_id` queries, `#1E40AF` Cobalt confirmed in `CONSTRAINTS.md:73` and `.interface-design/system.md:14`.
- **Waived Post-Merge `PENDING_DEVICE` Checks (`6` items, handset smoke pass):**
  1. Real `Inter` / `Noto Sans Gujarati` / `Noto Sans Devanagari` / `Roboto Mono` + `₹` shaping & Indic matra clearance across `1.0x–2.0x`.
  2. `AlertDialog` `containerColor` rendering (`#FFFFFF` / `#1A0505`, zero M3 gray/white leak) in `SUNLIGHT_FLAT` and `NIGHT_VISION`.
  3. `NIGHT_VISION` photo red-tint matrix (`G=0, B=0`) & OLED glare check.
  4. Cold-start `am start -W` `TotalTime`/`WaitTime` vs. `150L` ms DataStore read cap on low-RAM storage.
  5. Runtime `adb logcat -d *:E` (`datastore-preferences:1.3.0`, `CustomFallbackBuilder`, `Vibrator`, `BroadcastReceiver`, `WindowInsets`, `AndroidRuntime`).
  6. Live soft-keyboard (`IME`) dismissal & `BarnBottomNavBar` hide animation.
- **Phase 7 Backlog:**
  - Sync `Roboto Mono v3.001` license (`SIL OFL 1.1` in `docs/licenses/FONTS_ATTRIBUTION.md:8` vs. `Apache-2.0` in `docs/designs/design-system-field-first-v2.md:57,387,391,541`).
  - Update stale `compact 2.0x displays` comment at `HomeScreen.kt:104` to `1.8x`.
  - Migrate `4` deprecated `UserPreferencesDao.upsert` test callers (`ProfileHomeAndSettingsTest.kt:116`, `BackupAndWorkManagerTest.kt:82,329`, `DailyLifecycleAndIntegrityWorkerTest.kt:85`).
  - Slice 1/2 `getById` `farmer_id` scoping (`Daos.kt`, `BreedingDaos.kt`) and pre-existing `OnConflictStrategy.REPLACE` cleanup.
  - Quiet-CI / on-device `androidTest` `< 10.0ms` median draft-write certification (`11aba5e`).
  - Minor breeding compile warnings surfaced by `--rerun-tasks`: `PdAndBreedingKpiCalculator.kt:58`, `BreedingHubViewModel.kt:107`, `BreedingCalculatorsAndValidatorsTest.kt:417`.
- **Next Target:** **Phase 7 — Archive & Ratchet (`/egm:egm-drift-report`, `/openspec-archive-change`, `/retro`)**
