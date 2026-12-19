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

---

## Slice 3 Retrospective: Veterinary Health, Preventive Care, Mastitis Matrix, Milk Withdrawal Locks & EVP First-Aid Safety (`2026-12-16`, `master` @ `82bd535`)

### What Went Well
- **Strict TDD (`T01`–`T08`) + Phase 4/5/6 Gates:** Achieved `184` passing tests across `30` suites (`0` failed, `0` errors, `0` skipped), `app-debug.apk` (`14.5M`), `ZERO_ANDROID_IMPORTS` (`domain/`), and `UI_FLAT_OK` (`ui/`).
- **Room `v4 -> v5` Migration & Tenant Isolation:** `Migration4To5` + `DatabaseMigrationGuard` WAL-checkpointed `PRE_ACTION` backup + SHA-256 verification upgraded `DairySathiDatabase` with `5.json` schema parity and `farmer_id`-scoped `getById` & list queries across all 6 new `v5` tables.
- **Safety & Accounting Parity:** Enforced `<30d` cattle-only dehorning, `120–240d` female-only Brucellosis, Buffalo-only PPR, monotonic `withdrawal_end_epoch_day`, `Sold = 0` commercial milk block, `is_quarantined` exit-status locks, NDDB EVP acknowledgment + Red-Flag escalation, and remainder-safe `BatchPaiseAllocator` `EXPENSE` ledger writes.

### Key Engineering Lessons & Ratcheted Rules
1. **Shared `ALL_MIGRATIONS` Constant:** `BreedingDatabaseAndRepositoryTest.kt` opened a `v3` database with only `MIGRATION_3_4` and broke when `DairySathiDatabase` bumped to `version = 5` until `MIGRATION_4_5` was added. Centralize `ALL_MIGRATIONS` and reuse it in `DairySathiDatabase` and every Room migration test.
2. **Existing Column / Table Checks Before `ALTER TABLE`:** Always inspect `PRAGMA table_info(...)` and existing `v3`/`v4` tables (`withdrawal_end_epoch_day`, `economic_flag`, `data_integrity_log`) before writing migration DDL to avoid duplicate columns or conflicting tables.
3. **Compose Reactive Test State & Robolectric Conventions:** Observe `vm.state.collectAsState()` instead of static snapshots in UI tests, avoid `@Config(fontScale = ...)` (use `LocalDensity` / `Configuration`), and use block bodies `{ runTest { ... } }` rather than expression bodies `= runTest { ... }` to avoid `InvalidTestClassError`.
4. **End-to-End Route & Live-Data Wiring Gate:** Phase 3 UI tickets must wire real `NavHost`/`MainActivity` destinations and live `Entity` fields (`AnimalEntity.healthScore`, timeline `Flow`) rather than leaving standalone composables or default placeholders (`healthScore = 100`) for Phase 5.
5. **`Result<T>` Repository Handling & FK Fixture Ordering:** Unwrap `Result<Unit>` with `.getOrThrow()` inside ViewModel `runCatching` blocks and seed `FarmerEntity` before inserting child health rows in Room tests.

---

## Field-First Design System v2 & Home Layered Flat Design Retrospective (`2026-12-20`, `master` @ `aefa5dd`)

### What Went Well
- **Stateless Goldfish Review Caught `4` Blockers Pre-Code:** Phase 2A flagged non-existent `updated_at` SQL, competing full-row `UserPreferencesDao` `REPLACE` writes, `buildConfig = true` assumption, and double-stacked bottom padding before a single `.kt` line was written.
- **Phase 4 Audit Caught Real Silent Regressions:** Five-lens review surfaced the 21-file static `BarnTypography.*` bypass (falling back to OEM fonts instead of `2.24 MB` bundled `.ttf` assets) and `MainActivity`'s unguarded `prefs?.` reads bypassing `DisplayPreferenceStore`'s `writeMutex` + `mutationVersion` guard, fixed cleanly in `63770c6`.
- **Clean Atomic Commits & Uncached Phase 6 Gate:** `10` scoped commits (`c814ed8`, `c0c6fec..63770c6`) merged via `--no-ff` (`aefa5dd`, `git diff 63770c6 aefa5dd` empty). Uncached `testDebugUnitTest --rerun-tasks --no-daemon` passed (`38` suites, `230` tests, `0` skipped/failed/errors, `min=4.884ms median=8.632ms max=22.915ms`), `app-debug.apk` `17,614,022` bytes.

### Friction & Root Causes
1. **Assumed Column Names in Spec SQL:** Drafting `updated_at = :now` before checking `UserPreferencesEntity` caused Phase 2A `[BLOCKER] #1`.
2. **Static `object BarnTypography` Bypassed `CompositionLocal`:** Assigning `defaultTokens.<slot>` as eager `val` fields silently dropped bundled `Inter` / `Noto` / `Roboto Mono` font families across ~21 screens until converted to `@Composable @ReadOnlyComposable` getters.
3. **Termux ARM64 Robolectric Wall-Clock Jitter:** Single-shot `< 10.0ms` local-write check swung `7.992–10.738ms` under ARM64 worker load, resolved via warmed `n=11, warmup=3` (`min < 10.0ms`, `median < 20.0ms`, `max < 250.0ms`) while keeping quiet CI / device `androidTest` median `< 10.0ms` certification.
4. **`Roboto Mono v3.001` Glyph & License Drift:** Upstream v3+ relicensed from `Apache-2.0` to `SIL OFL 1.1` and omitted `₹` (`U+20B9`), requiring `Inter` `500/700` chaining in `BarnFontResolver.buildRobotoMono` and Phase 7 doc sync.
5. **Base Branch Divergence (`c814ed8`):** `feat/design-system-field-first-v2` branched off unmerged `feat/home-dashboard-visual-polish` (`c814ed8`), caught by Phase 6 `git merge-base master c814ed8` before merging to `master`.

### Waived Post-Merge `PENDING_DEVICE` Handset Checks (`6` Items)
1. Real `Inter` / `Noto Sans Gujarati` / `Noto Sans Devanagari` / `Roboto Mono` + `₹` shaping & Indic matra clearance across `1.0x`, `1.5x`, `1.8x`, `2.0x`.
2. `AlertDialog` `containerColor` visual rendering (`#FFFFFF` / `#1A0505`, zero M3 gray/white leak) in `SUNLIGHT_FLAT` and `NIGHT_VISION`.
3. `NIGHT_VISION` photo red-tint matrix (`G=0, B=0`) & OLED glare check.
4. Cold-start `am start -W` `TotalTime` / `WaitTime` vs. `150L` ms DataStore read cap on low-RAM storage.
5. Runtime `adb logcat -d *:E` (`datastore-preferences:1.3.0`, `CustomFallbackBuilder`, `Vibrator`, `BroadcastReceiver`, `WindowInsets`, `AndroidRuntime`).
6. Live soft-keyboard (`IME`) dismissal & `BarnBottomNavBar` hide animation.

### Deferred Technical Debt Backlog (Slice 4 / Cleanup PRs)
- `HomeScreen.kt:104`: stale `compact 2.0x displays` comment (threshold lowered to `1.8f` in `63770c6`).
- `4` deprecated `UserPreferencesDao.upsert` test callers (`ProfileHomeAndSettingsTest.kt:116`, `BackupAndWorkManagerTest.kt:82,329`, `DailyLifecycleAndIntegrityWorkerTest.kt:85`).
- Pre-existing Slice 1/2 `Daos.kt` & `BreedingDaos.kt` single-row `getById` `farmer_id` scoping and `OnConflictStrategy.REPLACE` cleanup.
- Quiet-CI / on-device `androidTest` `< 10.0ms` median draft-write certification (`11aba5e`).
- `QuarantineAndWithdrawalComponents.kt:227` raw `"WITHDRAWAL_CALF_FEED_OVERRIDE"` title, `BreedingHubScreen.kt:238` explicit `titleContentColor`/`textContentColor`, unused `DisplayCacheSynchronizer` wrapper (`DisplayPreferenceStore.kt:186-192`), and `Phase4FixTest.kt` asserting `5/16` `BarnTypography` getters.
- `3` minor breeding compile warnings surfaced by `--rerun-tasks`: `PdAndBreedingKpiCalculator.kt:58`, `BreedingHubViewModel.kt:107`, `BreedingCalculatorsAndValidatorsTest.kt:417`.
- Suggested `GLOSSARY.md` additions (deferred because file holds dirty Slice 3 §8 edits): `BarnThemePreference` (`AUTO_SCHEDULE`), `BarnDisplayCache`, `UI_FLAT_OK` (`#F1F5F9` / `#1E40AF` Cobalt / `#FCA5A5` Night Vision), and ASCII `0–9` numeral rule.
