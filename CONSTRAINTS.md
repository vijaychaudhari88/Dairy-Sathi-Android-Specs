# Dairy Sathi — Project Quality Contract (`CONSTRAINTS.md`)

> Written under `constraint-driven-development`. Agents MUST NOT weaken, silence, bypass, or delete these constraints to pass a check.

---

## 1. Stack & Platform Lock (Anti-Drift)
- **Target Platform**: Personal, offline-first **native Android application**.
- **Allowed Stack**:
  - Kotlin + Jetpack Compose + Material 3
  - Room SQLite (local persistence)
  - Android SDK: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`
  - On-device build/test runner: `adev ./gradlew testDebugUnitTest` and `adev ./gradlew assembleDebug`
- **Explicitly Banned**:
  - React, Vite, Next.js, Expo, React Native, Dexie, IndexedDB, Workbox, Capacitor, Cordova, or any PWA/WebView wrapper.
  - Cloud-required runtime dependencies (app must remain 100% functional offline in the barn).
  - Coding-time skills, MCP servers, or agent prompts MUST NOT be bundled into shipped runtime app code.

---

## 2. Cost & Deterministic Computation Cap
- **Runtime Cost Cap**: **₹0** (no paid APIs, no cloud LLM calls in runtime app flows).
- **Deterministic Math Only**: All herd reproduction dates, milk yield reverse allocation (`Home = Total - Sold - Calf - Waste`), ration, cooperative fat/SNF payouts, veterinary withdrawal end dates, and Indian farm accounting MUST be pure deterministic Kotlin in `domain/` using integer paise/mL where precision matters. Never delegate arithmetic to an LLM.

---

## 3. Barn Ergonomics, Themes & Indian Locale
- **Touch Targets**: `>= 60dp` minimum interactive target size for gloved/wet hands.
- **Thumb Reach**: Primary milking/logging actions placed in the **bottom-40%** dominant thumb reach zone.
- **Themes**:
  - **Sunlight Flat Theme**: `>= 7:1` WCAG AAA contrast, solid `2px` (`2.dp`) borders, `0.dp` shadow/elevation.
  - **4:00 AM Night Vision Dark Theme**: Low-glare dark palette for pre-dawn milking.
- **Languages & Typography**:
  - Primary: Gujarati (`gu-IN`), Secondary: Hindi (`hi-IN`), English (`en-IN`).
  - Line-height: `1.45x – 1.6x` for Indic script ascenders/descenders.
  - Horizontal buffer: `+30%` label width allowance for Indic string expansion.
- **Formatting**:
  - Currency: Indian `₹` lakhs/crores grouping (e.g., `₹1,50,000`).
  - Dates: `DD/MM/YYYY`.
  - Units: Metric (`L`, `kg`).

---

## 4. Hard Biological & Safety Locks
Enforced at both `domain/` validation and UI layers:
1. **Cattle vs. Buffalo Gestation**: Cattle `280d` (min `250d`); Buffalo `310d` (min `270d`).
2. **Calf Dehorning Cap**: Cattle-only, strictly `< 30` days (`ageDays < 30`). Never buffalo.
3. **Male Animal Exclusion**: `Sex.MALE` blocked from Heat (`વેતર`), AI/Breeding, Pregnancy, Calving (`વિયાણ`), Dry-off, and Milking.
4. **Active Drug Withdrawal Lock**: `currentDate <= withdrawalEndDate` forces `Sold = 0` and routes milk to `Waste`.
5. **Quarantine Lock**: Quarantined animals blocked from sales, dispatches, and herd transfers.

---

## 5. Performance, Diff Sizing & Governance
- **Latency Budgets** (on-device ARM64 target):
  - Local Room write: `< 10ms`
  - Phonetic / fuzzy animal search (1,000+ animals): `< 50ms`
  - Screen transition: `< 100ms`
- **Change Sizing**: Target `~100` lines per commit/slice where practical; frame deliverables into stacked PRs separating reversible two-way doors from explicitly flagged one-way doors (Room schema migrations, security rules).
- **16 KB Page-Size Alignment**: Release APKs and AABs MUST pass `zipalign -v -c -P 16 4` (`0x4000` ELF page-size alignment) in CI before distribution.
- **No Autonomous Merge**: `autopilot-full` and autonomous merging are **disabled**. Room schema migrations and branch merges require explicit human approval.
- **Verification Gate (Non-Negotiable `verification-before-completion` Constraint)**: Completion language (`"Done"`, `"Fixed"`, `"Should pass now"`, `"Tests pass"`) is **strictly prohibited** without current-turn CLI command output and exit code `0` (`adev ./gradlew testDebugUnitTest --no-daemon` and `adev ./gradlew assembleDebug --no-daemon`, or `--rerun-tasks` for Phase 6 merges). Preserve the single-process Gradle rule: run **only one** `adev ./gradlew ... --no-daemon` command at a time (never in parallel).

---

## 6. Slice 1 Ratcheted Guardrails (Inherited by Slice 2+)
- **Chrome Touch Target Floor**: `BarnDimens.BottomNavHeight` and all interactive header/nav/action controls MUST remain `>= 60.dp` (verified by `BarnVisualProofTest`).
- **Room Integrity & Test Executors**: Production `DairySathiDatabase` MUST enforce `JournalMode.WRITE_AHEAD_LOGGING` and `PRAGMA foreign_keys = ON`; Robolectric `inMemoryDatabaseBuilder` tests with ViewModel coroutines MUST wire `.setQueryExecutor(Runnable::run)` and `.setTransactionExecutor(Runnable::run)`.
- **Non-Cancellable Draft Flush**: Form draft persistence (`form_drafts`) on `ON_STOP` / `onCleared()` MUST run inside `withContext(NonCancellable)`.
- **Route Scope Disposal**: Non-`AndroidViewModel` route state holders instantiated via `remember` MUST expose `close()` and cancel their `SupervisorJob` inside `DisposableEffect(vm) { onDispose { vm.close() } }`.
- **Edge-to-Edge & System Insets (`targetSdk = 36`)**: `MainActivity` MUST invoke `enableEdgeToEdge()` matching `SUNLIGHT_FLAT` / `NIGHT_VISION`; `BarnTopHeader` MUST apply `statusBarsPadding()` and `BarnBottomNavBar` MUST apply `navigationBarsPadding()` while extending solid `#FFFFFF` / `#000000` surfaces behind system bars (`>= 16.dp` FAB clearance).
- **High-Contrast CTAs, Tabs & Indic `FlowRow`**: Primary `72.dp` CTAs MUST set explicit `contentColor = #FFFFFF` on `#111827` (`#000000` on `#F59E0B` in `NIGHT_VISION`); bottom tabs MUST use `#111827`/`#374151` (`#F59E0B`/`#FCA5A5` in `NIGHT_VISION`, never faint gray) with zero horizontal slide animation. Multi-option Indic chips MUST use wrapping `FlowRow` (`>= 60.dp`, solid inverted active chips with `✓`) and zero `...` truncation on animal names/tags.
- **Zero Wireframe Tolerance & Post-UI Audit Gate**: Dashboards/KPIs MUST use `28.sp–32.sp` bold `Roboto Mono` (`tabular-nums`) figures in `2×2`/`3×2` metric tiles with `#F8FAFC`/`#F9FAFB` card fills and semantic accents (`#1E40AF`/`#16A34A`/`#CA8A04`/`#DC2626`), `64.dp` large FAB, `16.dp` buffers between adjacent interactive icons, and `100%` `BarnStrings` routing (with inline `"EN"` fallback badge). Phase 5 `BarnVisualProofTest` + `impeccable` audit MUST verify CTA text bounds, `FlowRow` containment on `w360dp-h800dp-xhdpi` and `w412dp-h915dp-xxhdpi` (`1.0x` and `1.5x` font scaling), and zero raw English enum keys under `gu-IN`/`hi-IN`.

---

## 7. Slice 2 Ratcheted Guardrails (Inherited by Slice 3+)
- **Tenant-Scoped Single-Row DAO Lookups**: Every single-ID `getById(...)` DAO query in `BreedingDaos.kt` and Slice 3+ DAOs MUST include `AND farmer_id = :farmerId` alongside list queries for strict multi-tenant isolation.
- **No `INSERT OR REPLACE` on FK-Parent Tables**: Never use `OnConflictStrategy.REPLACE` on `animals` or parent breeding/health entities with `ForeignKey` children; use explicit `UPDATE` or `@Upsert`.
- **KSP Processor Retention**: Keep `ksp(libs.androidx.room.compiler)` active in `app/build.gradle.kts` across all edits and verify `app/schemas/.../<version>.json` export parity on every schema bump.
- **Slice 3 `v4 -> v5` Migration Readiness**: New Slice 3 tables (`dehorning_records`, `vaccination_records`, `treatment_records`) MUST follow `Migration3To4` + `DatabaseMigrationGuard` pre-open WAL-checkpointed `PRE_ACTION` backup + SHA-256 verification and `farmer_id` FK partitioning.
- **Dynamic UI Typography Getters (`LocalBarnTypography`)**: UI typography objects (`BarnTypography`) MUST expose `@Composable @ReadOnlyComposable` getters reading `LocalBarnTypography.current.<slot>` (keeping `defaultTokens` only for non-composable callers/tests) so bundled offline fonts apply across every screen.
- **Column-Scoped Single-Row Config Writes & Guarded Reads**: Shared single-row config tables (`user_preferences`) MUST use column-scoped `@Query UPDATE` + `INSERT OR IGNORE` row bootstrap — not full-row `REPLACE` upserts — and Activities MUST read mutable display prefs from the `writeMutex`/`mutationVersion`-guarded `snapshotFlow`.
- **Static `ui/` Color-Drift Gate**: Verify `rg -n "Color\(0x|Color\.White|Color\.Black" app/src/main/java/com/vghost/dairysathiapp/ui/ --glob '!**/theme/Color.kt'` returns `0` hits across Phase 4/6 checks.
- **Bundled `res/font/` Pre-Flight Gate**: Static offline `.ttf` additions MUST verify magic bytes, critical glyph coverage (including `₹` `U+20B9`, chaining fallback where absent), exact APK byte delta, and current upstream license text.
- **Draft-Write SLA Probe Split**: Wall-clock `< 10.0ms` median SLA certification runs on quiet CI or on-device `androidTest`; Termux ARM64 Robolectric enforces warmed `n=11, warmup=3` bounds (`min < 10.0ms`, `median < 20.0ms`, `max < 250.0ms`) against real on-disk SQLite.
- **Phase 6 Merge-Base Check**: Before merging a feature branch into `master`, run `git merge-base master <base>` so extra unmerged base-branch commits are surfaced explicitly for human approval.

---

## 8. Ratcheted Slice 4+ Guardrails
- **Central `ALL_MIGRATIONS` Constant**: `DairySathiDatabase` and every Room migration test MUST reuse a shared `ALL_MIGRATIONS` list for `v5 -> v6` (`production_records`, OCR/SMS tables) and all subsequent migrations.
- **Additive `PRAGMA table_info(...)` & Schema Parity**: Every additive `ALTER TABLE` migration MUST inspect `PRAGMA table_info(...)` idempotently and be verified against `5.json` (and `6.json`) before Phase 2B lock.
- **End-to-End Route & Live `StateFlow` Wiring Gate**: Phase 4 audits MUST flag `[MAJOR]` if any new screen is standalone (unwired in `MainActivity.kt` / `NavHost`) or bound to a hardcoded fallback value instead of live `Entity` / `StateFlow` data.
- **Strict `Result<T>` & Test Fixture Hygiene**: ViewModel `runCatching` blocks MUST unwrap `Result<T>` with `.getOrThrow()`; Compose tests MUST observe `collectAsState()` and use block bodies `{ runTest { ... } }`; Room tests MUST seed `FarmerEntity` before child FK rows.
