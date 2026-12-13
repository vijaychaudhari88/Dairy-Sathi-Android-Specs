# Dairy Sathi — Engineering Retrospective (`retro.md`)

## Slice 1 Retrospective: MVP Foundation & Animal Master (`2026-12-04`, `master` @ `f372f66`)

### What Went Well
- **Strict TDD (`T01`–`T08`) + Phase 4/5/6 Gates:** Writing failing Robolectric + Compose + Room tests before implementation caught real integration issues early (e.g., `BottomNavHeight` `56.dp` vs `60.dp`, `Scaffold` top padding overlap, `OnboardingScreen` step indexing).
- **Pure `domain/` Boundary:** Keeping `domain/` free of `android.*`/`androidx.*`/Room/Compose imports allowed deterministic testing of biological rules (`280d`/`310d`, `<30d` cattle dehorning, `Sex.MALE` exclusion, `AlertPrioritySorter`, `Long` paise).
- **Atomic Backup & WAL Hygiene:** `PRAGMA wal_checkpoint(TRUNCATE)` before export, `PRE_ACTION` rollback snapshots, and `db.withTransaction` prevented partial restore corruption.

### Key Engineering Lessons & Ratcheted Rules
1. **Bottom Navigation Touch Target (`60.dp`):** `BarnDimens.BottomNavHeight` was originally `56.dp` in design tokens, which failed the `>= 60.dp` Barn minimum touch target proof in `BarnVisualProofTest`. Raised to `60.dp` and reconciled in `GLOSSARY.md`.
2. **Room WAL + Robolectric Coroutine Tests:** In-memory Room tests driven by ViewModel coroutines require `.allowMainThreadQueries()`, `.setQueryExecutor(Runnable::run)`, and `.setTransactionExecutor(Runnable::run)` to avoid hangs or race conditions, while production builds keep `PRAGMA foreign_keys = ON` + `JournalMode.WRITE_AHEAD_LOGGING`.
3. **Indic Abugida `@Fts4` Search:** Gujarati/Devanagari Latin transliterations omit inherent `a` schwas (`gauri` vs `gori`, `kankrej` vs `knkrj`). Expanding query terms with consonant skeletons + bounded prefix Levenshtein (`<= 200` candidates) keeps offline search `< 50ms` across `1,500+` rows.
4. **Crash-Safe `ON_STOP` Draft Flushing:** `AnimalFormViewModel` flushes `form_drafts` inside `withContext(NonCancellable)` on `ON_STOP` / `onCleared()` so backgrounding or process death never drops unsaved barn entries.
5. **Screen `CoroutineScope` Disposal:** Route-scoped ViewModels (`HomeViewModel`, `AnimalDetailViewModel`, `SettingsViewModel`) must expose `close()` and cancel their `SupervisorJob` via `DisposableEffect` in `MainActivity.kt` when leaving a route.

---

## Slice 2 Retrospective: Daily Life Clock, Breeding, Pregnancy Diagnosis & Calving (`2026-12-13`, `master` @ `02d125b`)

### What Went Well
- **Strict TDD (`T01`–`T08`) + Phase 4/5/6 Gates:** Pure `domain/` rules (`EffectiveUtcClock`, `DailyLifeClock`, `ProductionStageMachine`, `EstrusAndAiCalculator`, `PdAndBreedingKpiCalculator`, `CalvingDomainValidator`, `BreedingValidationEngine`, `BreedingAlertEvaluator`) achieved `139` passing tests across `20` suites (`0` failed, `0` skipped) with `ZERO_ANDROID_IMPORTS` and `UI_FLAT_OK`.
- **Atomic `v3 -> v4` Migration & Pre-Open WAL Backup:** `Migration3To4` + `DatabaseMigrationGuard` WAL-checkpointed `PRE_ACTION` backup + SHA-256 verification upgraded `DairySathiDatabase` cleanly with `4.json` schema parity.
- **Multi-Viewport Barn Visual Proof:** `Slice2BarnVisualProofTest` verified `HeatFormScreen`, `AiFormScreen`, `PdFormScreen`, `CalvingFormScreen`, `BreedingHubScreen`, and `AnimalDetailScreen` Card 5 across `w360dp`/`w412dp`, `1.0x`/`1.5x` font scales, `SUNLIGHT_FLAT` (`7:1`), `NIGHT_VISION` (`4:00 AM` zero-blue/green), and `gu-IN`/`hi-IN`.

### Key Engineering Lessons & Ratcheted Rules
1. **Never `INSERT OR REPLACE` on Parent Rows with `ForeignKey` Children:** `OnConflictStrategy.REPLACE` in Room executes `DELETE + INSERT`, triggering `CASCADE`/`RESTRICT` FK failures on child rows (`production_status`, `heat_records`, `ai_records`). Use explicit `UPDATE` or `@Upsert` when updating `animals` or `production_status`.
2. **Preserve KSP Room Processor Wiring on Gradle Edits:** Never leave `ksp(libs.androidx.room.compiler)` disabled in `app/build.gradle.kts`; KSP `MissingType` errors mask underlying Kotlin compilation errors and must be diagnosed without stripping Room codegen.
3. **Robolectric Reactive `Flow` Executor Alignment:** Room `Flow` UI tests under Robolectric require `.allowMainThreadQueries()`, `.setQueryExecutor(Runnable::run)`, and `.setTransactionExecutor(Runnable::run)` so `ViewModel` collectors receive emissions deterministically.
4. **Integer `ageDays` & Biological Gates:** Standardized `210d` Weaner, `395d` Heifer/Young Bull, `450d` breeding, `730d` Bull/milking, strict `Heifer -> Adult` `CalvingRecord` gate, `19:00` `D-1` backward proxy heat clamping, and `7:1` `#111827`/`#FFFFFF` + `4:00 AM` zero-blue/green Night Vision tokens.
