# Track 03 — DataStore, Domain Rules, Deterministic Math, FSMs & Repositories (Phases 11–15 · Steps 061–090)

> **Master Plan:** [Implementation Plan Index](README.md) · **Previous:** [← Track 02](track-02-phases-06-10-database-and-search.md) · **Next:** [Track 04: Device Services, Auth, Cloud Sync, BYOS & Backup →](track-04-phases-16-20-services-auth-sync-backup.md)  
> **Architecture Layers (`2.4`):** Layer 4 (Data/Prefs side) + Pure Domain Core · **Specs Covered:** `4.1`–`4.6`, `5.2`–`5.7` (formulas/FSMs), `6.3`, `7.1`–`7.5`, `9.5`, `10.1`, `10.3`  
> **Exit Milestone:** Pure Kotlin, zero-Android-UI domain engine covering every biological constant, 4-layer Cat A–F validation firewall, deterministic math formula (Sold-First, Wood's, Schaeffer's, Health Score, Open Days, DOB estimation), 6 sealed-class state machines, DataStore prefs, and offline-first SSOT repositories.

---

## Phase 11 — `UserPreferencesStore` (DataStore), `LocaleManager` & `AuditLogger`

- **Track:** 03 · **Layer:** Layer 4 (Data) · **Depends On:** Phase 02, Phase 03, Phase 10 · **Unlocks:** Phases 15, 17, 22, 24, 36, 43  
- **Parallelizable With:** Phase 12, Phase 13, Phase 14 · **Effort Band:** 1.0 dev day  
- **PRD Specs:** [`3.3` §16](../../prd/03-database-schema/3.3-core-entity-tables-21-baseline-tables.md), [`9.5`](../../prd/09-design-system-ux-i18n/9.5-internationalization-i18n-architecture.md), [`10.1`](../../prd/10-security-sync-and-backup/10.1-access-model-sessions-critical-action-protection.md), [`12.5`](../../prd/12-android-nfrs-qa-and-release/12.5-18-universal-settings-categories.md)  
- **Primary Packages:** `data/local/datastore/`, `core/i18n/`, `data/repository/AuditLogger.kt`

**Objective:** Implement reactive Jetpack DataStore preferences mirroring all 26 `user_preferences` fields, Layer-2 locale persistence with `AppCompatDelegate.setApplicationLocales`, dashboard customization prefs, and the immutable JSON-diff `AuditLogger` retaining the last `1,000` local events.

### Steps 061–066

- **Step 061 — Implement `UserPreferencesStore.kt` (Jetpack DataStore)**
  - **Action:** Define typed `Preferences.Key` entries and immutable `UserPrefs` data class covering `3.3` §16 + `9.3`: `language` (`gu` default/`hi`/`en`), `theme_mode` (`sunlight`/`night`/`auto`), `timezone` (`Asia/Kolkata`), `notifications_enabled`, `default_home_consumption_per_shift = 1.0`, `default_milk_price`, `milk_entry_default_method`, `individual_milk_tracking_enabled = false`, `fab_size` (`Normal`/`Large`), `fab_position` (`Right`/`Left`), `fab_context_awareness = true`, `health_alert_warning_days = 7`, `breeding_alert_warning_days = 5`, `insurance_premium_lead_days = 45`, `insurance_expiry_lead_days = 45`, `claim_followup_days = 3`, `form_entry_mode` (`quick`/`detailed`), `dry_period_alert_mode` (`smart`/`always_active`/`passive_only`), `sync_frequency` (`Aggressive`/`Balanced`/`Conservative`/`Manual`), `ai_service_start_hour = 7`, `ai_service_end_hour = 19`, `archive_notifications_enabled = true`, `pull_to_refresh_enabled = true`, `reduced_motion = false`, `byok_enabled = false`, `analytics_opt_out = false`, `backup_wifi_only = true`, `backup_frequency_days = 1`, `local_backup_retention = 10`, `drive_backup_retention = 10`, `dashboard_compact_mode = false`, `dashboard_alert_preview_count = 6` (`3..10`), `daily_feed_cost_default = 150.0`, `quick_actions_order_json`, `onboarding_completed = false`, `dev_options_unlocked = false`.
  - **Target Path(s):** `data/local/datastore/UserPreferencesStore.kt`, `domain/model/UserPrefs.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** DataStore round-trip unit test verifies all defaults match `3.3` §16 and `9.3`; `dashboard_alert_preview_count` clamps to `3..10`.

- **Step 062 — Sync DataStore prefs ↔ Room `user_preferences` table**
  - **Action:** Build `PreferencesSyncCoordinator` mirroring Layer-2 local DataStore changes into `user_preferences` Room row (queued for Firestore sync when signed in, excluding device-only toggles like `dev_options_unlocked` and `analytics_opt_out` until consent). Resolve conflict preferring newer `server_normalized_at`.
  - **Target Path(s):** `data/repository/PreferencesSyncCoordinator.kt`
  - **Depends On:** Step 058, Step 061
  - **Acceptance Check:** Changing `language` updates both DataStore Flow and Room `user_preferences` atomically.

- **Step 063 — Implement `LocaleManager.kt` (`gu`/`hi`/`en` + 3-level fallback)**
  - **Action:** Implement runtime locale switching via `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang.tag))`. Build `resolveStringWithFallback(resId, key, activeLocale)` returning `(text, isFallbackEn, isMissingKey)` per `9.5` 3-level fallback (Active → `en` w/ subtle `EN` badge flag → raw key w/ warning flag). Validate Gujarati script tag `"gu-IN"` and Devanagari `"hi-IN"`.
  - **Target Path(s):** `core/i18n/LocaleManager.kt`
  - **Depends On:** Step 018, Step 061
  - **Acceptance Check:** Switching `en → gu → hi` updates `AppCompatDelegate` locale list and `IndianCurrencyFormatter` defaults accurately.

- **Step 064 — Implement `AuditLogger.kt` (16 action enums + JSON `snapshot_before`/`snapshot_after` diffs)**
  - **Action:** Define exact 16 `AuditActionType` enums covering record create/update/soft-delete/restore, override, retagging, status change, deceased, transfer, backup/restore, PIN/auth change, BYOK enable/disable, conflict resolve, export, mock seed/purge, and support access (`3.4`, `10.1`). Compute redacted JSON diffs (never log passwords, PINs, API keys, bank account full digits, or raw SMS), persist into `audit_log`, and trim local rows above `1,000` (oldest synced rows first).
  - **Target Path(s):** `data/repository/AuditLogger.kt`, `domain/model/AuditActionType.kt`
  - **Depends On:** Step 024, Step 058
  - **Acceptance Check:** Inserting 1,050 audit entries leaves local table capped at `1,000` and confirms sensitive keys (`pin`, `api_key`, `bank_account_number`) are masked.

- **Step 065 — Implement `ActivityWriter.kt` (`activity_type 1..16`, `auto_generated` lock)**
  - **Action:** Build centralized helper emitting `activities` timeline entries (including Insurance types `14–16`), stamping `source_type` (`Manual|Voice|AI|Auto-Generated`), `is_auto_generated`, `linked_transaction_id`, `device_id`. Enforce read-only lock helper: single-delete on `is_auto_generated = true` returns redirect pointer to parent record unless orphaned (`10.1`).
  - **Target Path(s):** `data/repository/ActivityWriter.kt`
  - **Depends On:** Step 058, Step 024
  - **Acceptance Check:** Unit test confirms `is_auto_generated` activity rejects direct delete when parent exists and unlocks delete when parent is missing.

- **Step 066 — Author `UserPreferencesStore` & `AuditLogger` Unit Tests**
  - **Action:** Test preference clamping (`3..10` alert preview, `>=3` quick-action tiles), locale fallback resolution, diff redaction, and 1,000-entry ring cap using temporary DataStore + in-memory Room DB.
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/data/PreferencesAndAuditTest.kt`
  - **Depends On:** Step 062, Step 063, Step 064, Step 065
  - **Acceptance Check:** All tests pass deterministically with zero flakiness.

**Phase 11 Exit Gate:** DataStore, Locale switching, `AuditLogger`, and `ActivityWriter` fully operational and unit-tested.  
**Key Guardrails:** Never log secrets/PINs/full bank account numbers in `audit_log`; keep default language `gu` (Gujarati script).

---

## Phase 12 — Canonical Species Constants, 4-Layer Validation Firewall & Retention Rules

- **Track:** 03 · **Layer:** Pure Domain · **Depends On:** Phase 03 · **Unlocks:** Phases 13–15, 25–26, 30  
- **Parallelizable With:** Phase 11, Phase 13, Phase 14 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`1.5` (ADR-08)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`4.1`](../../prd/04-business-rules-and-validation/4.1-4-layer-validation-architecture.md), [`4.2`](../../prd/04-business-rules-and-validation/4.2-severity-matrix-categories-a-f.md), [`4.3`](../../prd/04-business-rules-and-validation/4.3-immutable-locked-fields.md), [`4.4`](../../prd/04-business-rules-and-validation/4.4-canonical-species-biological-constants.md), [`4.5`](../../prd/04-business-rules-and-validation/4.5-purchased-animal-grace-period-grandfathered-records.md), [`4.6`](../../prd/04-business-rules-and-validation/4.6-lifecycle-retention-soft-delete-archiving.md)  
- **Primary Packages:** `domain/model/`, `domain/rules/`

**Objective:** Encode every authoritative Cow & Buffalo biological constant, complete breed catalog (`5.1`), immutable-field locks, purchased-animal 7-day grace & grandfathered analytics rules, pure-Kotlin Layer-1 field validators (replacing any web Zod/RHF note in `4.1`), and Layer-2 Categories A–F cross-record firewall returning structured severity outcomes.

### Steps 067–072

- **Step 067 — Author `SpeciesConstants.kt` & Complete Breed Catalog**
  - **Action:** Encode exact `4.4` table: Cow (`gestation=280`, `calvingWindow=250..320`, `dryPeriod=60..75` auto `ECD-75`, `heatCycle=18..24` avg 21, `heatReturnFail>=18`, `pdOptimal=60..100` alert `75`, `calfWeight=20..45`, `dehorning=42..84d` opt / `85..112d` warn / `>150d` overdue, `pprEligible=false`, `plmPhases=0..90 / 91..200 / 201..260 / 261+`, `postLossRebreed=45`, `anestrus=45..90`, `fatBounds=3.0..5.5`, `snfBounds=8.0..9.5`, `tempF=101.0..103.0`); Buffalo (`gestation=310`, `calvingWindow=280..350`, `dryPeriod=75..90` auto `ECD-90`, `heatCycle=20..24`, `heatReturnFail>=20`, `calfWeight=30..50`, `dehorningExcluded=true`, `pprEligible=true`, `plmPhases=0..100 / 101..220 / 221..280 / 281+`, `postLossRebreed=60`, `anestrus=60..120`, `fatBounds=5.5..12.0`, `snfBounds=8.5..11.0`, `tempF=100.0..102.5`). Add `Brucellosis` (`heifer < 8 mo once`), `minHeatAgeMonths=13`, `minAiAgeMonths=15`, `minMilkAgeMonths=24`, and full breed enums from `5.1` (Cows: Gir, Sahiwal, Red Sindhi, Tharparkar, Kankrej, HF [Holstein Friesian], Jersey, Crossbreeds, Custom; Buffaloes: Murrah, Surti, Mehsana, Jaffarabadi, Banni, Nili-Ravi, Custom).
  - **Target Path(s):** `domain/rules/SpeciesConstants.kt`, `domain/model/Breeds.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Zero magic biological numbers anywhere else in codebase; unit tests assert breed-to-species locking rejects `"Gir"` on `Buffalo`.

- **Step 068 — Implement Layer-1 Pure-Kotlin Field Validators (`FieldValidators.kt`)**
  - **Action:** Replace web-era validation notes with zero-dependency pure-Kotlin validators returning localized error key + arg pairs: `name` (`2..50` chars), `tag_number` (NDDB 12-digit / alphanumeric+hyphen), `short_code` (`1..3` digits), `dob` (`<= server_normalized_at`, max `25 yrs` past, XOR `age_group`), `notes` (`<= 200`/`300`/`500` per entity), `amount` (`>0`, `<= 10_00_000`, 2 decimals), `sum_insured` (`>0`, `<= 99_99_999`, warn `<5_000`), `bank_ifsc` (`^[A-Z]{4}0[A-Z0-9]{6}$`), `incident_description` (`20..1000`), `milk_session` (`>0, <=150.00`), `individual_milk` (`>=0, <=60.0`), `bcs` (`1.0..5.0` step `0.25`).
  - **Target Path(s):** `domain/rules/FieldValidators.kt`
  - **Depends On:** Step 067
  - **Acceptance Check:** Exhaustive boundary tests cover min-1, min, max, max+1, decimal precision, and IFSC regex (`SBIN0001234` pass vs `SBIN1001234` fail).

- **Step 069 — Implement Layer-2 Categories A–F Validation Firewall (`ValidationFirewall.kt`)**
  - **Action:** Return typed `ValidationVerdict` (`Allowed`, `HardBlockCatA`, `WarningOverrideCatB`, `StatusAutoCorrectCatC`, `MissingPrereqCatD`, `DuplicateCatE`, `RetroactiveImpactCatF`). Encode every rule from `4.2`:
    - **Cat A (Hard Block):** Male → Heat/AI/PD/Calving/Milk; `<13 mo` → Heat/AI; `<24 mo` → Milk; `Deceased`/`Sold` → new ops; `Buffalo` → Dehorning; breed/species mismatch; `lactation_number > 0` if `<24 mo` or Born initial; mutually exclusive stage violation (`Milking + Dry`, `Pregnant + Open`, Heifer `Milking/Dry`).
    - **Cat B (Warn + mandatory reason <=200 chars):** event `< DOB`, calving `< AI`, event `< entry_date`, treatment `end < start`, future date `> server_normalized_at`, milk waste `>10%`, active milk withdrawal override (`ADR-08`).
    - **Cat C (2-Step Auto-Correct + override <=200 chars):** Milk on `Dry` → prompt `Milking`; Heat/AI on `Pregnant` → prompt `Open` (or PLM suspected abortion modal if PD `Positive`!); Heat on `Barren` → prompt `Open`; activity on `Transferred` → prompt `Active`; AI at `13–14 mo`.
    - **Cat D (Smart Prompt, `orphaned=true` if skipped):** Calving w/o AI/PD; PD w/o AI (`60–100d` warn outside window); Purchased already pregnant/calved fast-track.
    - **Cat E (Hard Block exact / Soft Warn near):** exact `(animal_id, record_type, date, primary_id)` block; near window (`24–48h`, vacc `<7d` hard block / `<14d` warn, deworm `3d`, dehorning dup block).
    - **Cat F (Impact Dialog: Cancel / Update & Flag / Update & Auto-Fix):** retroactive edit planner + 24-hour undo token via `edit_history`.
  - **Target Path(s):** `domain/rules/ValidationFirewall.kt`, `domain/model/ValidationVerdict.kt`
  - **Depends On:** Step 067, Step 068, Step 014
  - **Acceptance Check:** Matrix unit test executes every single Cat A–F example from `4.2` asserting exact verdict category and overrideability.

- **Step 070 — Implement `ImmutableFieldGuard.kt` & `PurchasedGraceRules.kt`**
  - **Action:** Lock `animal_id` forever, `tag_number` post-create (allow only via `RetagAction` appending old tag to `previous_tags`), `species` forever, `gender` once dependent repro/milk records exist, `insurance_policies.ear_tag_number` immutable snapshot, and auto-generated `financial_transactions` amount/date (`4.3`). Implement 7-day `grace_period_ends_at = date_of_entry + 7d` evaluator (`isInGracePeriod`, post-grace `is_grandfathered = true` non-blocking flag), and analytics inclusion matrix (`4.5`: include in P&L/Health, **exclude** from Conception Rate, render missing cost as `"Not recorded"` never `₹0`).
  - **Target Path(s):** `domain/rules/ImmutableFieldGuard.kt`, `domain/rules/PurchasedGraceRules.kt`
  - **Depends On:** Step 067, Step 014
  - **Acceptance Check:** Unit tests verify day-6 grace allows missing DOB, day-8 marks `is_grandfathered = true` non-blocking, and analytics filter drops incomplete animal from Conception Rate denominator.

- **Step 071 — Implement `RetentionAndArchiveRules.kt` (`4.6` Soft-Delete & Orphan Prevention)**
  - **Action:** Encode `30-day` soft-delete purge schedule (`deletion_metadata`), orphan-prevention check (`canPurgeAnimal(activeChildCount == 0)`), `1-year` dismissed-alert archive TTL, and `>2-year` cold-archive eligibility selector capped to Firestore-safe batches of `500` records.
  - **Target Path(s):** `domain/rules/RetentionAndArchiveRules.kt`
  - **Depends On:** Step 067, Step 014
  - **Acceptance Check:** Unit tests reject purging parent animal when 1 active child record exists and confirm batch chunking caps at `500`.

- **Step 072 — Build Layer-3 Post-Save Integrity & Cascade Contract (`PostSaveCascadePlanner.kt`)**
  - **Action:** Pure Kotlin planner taking a mutated entity + current state and returning deterministic list of Layer-3 actions (`UpdateAnimalSummary`, `InvalidateCacheTables`, `SpawnAlerts`, `PurgeAlerts`, `WriteActivity`, `EnqueueSync`, `LinkAutoFinanceTx`, `FlagIncompleteQueue`). Enforces `skip_sync = true` short-circuit for Mock rows (`5.8`).
  - **Target Path(s):** `domain/rules/PostSaveCascadePlanner.kt`
  - **Depends On:** Step 069, Step 070, Step 071
  - **Acceptance Check:** Unit tests confirm mock record emits **zero** `EnqueueSync` actions and milk save emits `InvalidateCacheTables(["production_records", "financial_transactions"])`.

**Phase 12 Exit Gate:** Full unit test suite covering Cat A–F, immutability, species constants, grace period, and Layer-3 planner passes 100%.  
**Key Guardrails:** Never allow override of Cat A hard blocks; never silently coerce missing cost to `₹0` (use `"Not recorded"`).

---

## Phase 13 — Deterministic Domain Math Engines (Zero LLM Arithmetic)

- **Track:** 03 · **Layer:** Pure Domain · **Depends On:** Phase 03, Phase 12 · **Unlocks:** Phases 14, 25–26, 30–31, 33, 35, 42  
- **Parallelizable With:** Phase 11, Phase 14 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`1.2`](../../prd/01-product-and-adrs/1.2-core-value-propositions.md), [`4.5`](../../prd/04-business-rules-and-validation/4.5-purchased-animal-grace-period-grandfathered-records.md), [`5.2`](../../prd/05-operational-modules/5.2-breeding-reproduction-engine.md), [`5.5`](../../prd/05-operational-modules/5.5-health-vaccination-deworming-dehorning-evp.md), [`5.7`](../../prd/05-operational-modules/5.7-extended-farm-modules-master-prd-2-v3-5-0.md), [`7.1`](../../prd/07-finance-milk-and-pdf/7.1-normalized-milk-production-sold-first-allocation.md), [`7.2`](../../prd/07-finance-milk-and-pdf/7.2-three-milk-entry-channels-cooperative-pdf-audit-milk.md), [`11.1`](../../prd/11-reports-and-exports/11.1-reports-catalog-20-reports-formulas-exports.md)  
- **Primary Packages:** `domain/rules/math/`

**Objective:** Implement **100% of Dairy Sathi's math deterministically in pure Kotlin** (zero network, zero LLM math!) so Reports `1–20`, Lactation Curves, Sold-First allocation, Breeding WMA, Health Score, Culling Drain, Age Estimation, and Schaeffer's Weight share one audited single source of truth.

### Steps 073–078

- **Step 073 — Implement `AgeEstimationEngine.kt` (Biological Clock + 4-Level Midpoint Waterfall + Self-Healing)**
  - **Action:** Per `4.5`: `estimatedAgeMonths = 24 + ((lactationNumber - 1) * 12)` when lactation known (`>0`); fallback 4-level midpoint waterfall when unknown (`Calf=3`, `Weaner=9`, `Heifer=18`, `Adult=36` mo). Implement `refineDobOnFirstCalving()` transitioning `dob_source`: `age_group_estimate`/`lactation_estimate` → `refined` (`ESTIMATED → REFINED`) while preserving `actual` untouched.
  - **Target Path(s):** `domain/rules/math/AgeEstimationEngine.kt`
  - **Depends On:** Step 067
  - **Acceptance Check:** Unit tests verify Lact 1 → 24 mo, Lact 3 → 48 mo, unknown Calf → 3 mo, and actual DOB never overwritten by refinement.

- **Step 074 — Implement `SoldFirstMilkMath.kt` & `CalfConsumptionCalculator.kt`**
  - **Action:** Per `7.1`: `totalProduced = milkSold + calf + home + waste`, `availableForSale = totalProduced - calf - home - waste`, `revenue = milkSold * pricePerLiter`. Per-active-calf daily consumption: `0–15d = 4.5 L/d`, `16–30d = 4.5 L/d`, `31–60d = 3.5 L/d`, `61–90d = 2.5 L/d`, `91+d = 0 L/d`. Sanity checks: `sold > 2000L` (15d), `<50L` w/ `5+` milking, `sold == 0` w/ consumption `>0`, `price < 20` or `> 60`, hard block `sold > 0 && price <= 0`, waste `>10%` Lost Revenue KPI. Strict PDF tolerance `|liters * rate - amount| <= 0.05` (`7.2`, BigDecimal HALF_UP!) vs `1%` tolerance for manual/OCR/SMS.
  - **Target Path(s):** `domain/rules/math/SoldFirstMilkMath.kt`, `domain/rules/math/CalfConsumptionCalculator.kt`
  - **Depends On:** Step 015
  - **Acceptance Check:** BigDecimal test verifies `10.35 * 48.20 = 498.87` passes `₹0.05` check and `₹0.06` discrepancy flags `Variance_Alert`.

- **Step 075 — Implement `LactationCurveAndAnomalyMath.kt` (Wood's Gamma, Persistency, 4-Scenario Fit)**
  - **Action:** Implement Wood's Gamma curve $Y(t) = a \cdot t^b \cdot e^{-c \cdot t}$, Persistency `(DIM_240 / DIM_60) * 100` (`>75%` Excellent, `<50%` Poor; warn `12%` MoM decline vs `7%` standard), **4-Scenario Density Fit** (`>60%` linear, `30–60%` spline + `−2.5%/wk` decay, `<30%` breed-curve fit, Tier-1-only synthetic peak `Calving + 45d` = `(total / milking) * 1.2`), reconciliation bands (`±5%` Green, `10%` Yellow, `>15%` Orange), 24h drop `>20%` anomaly, 3-day Hidden Loss detector, and bottom-10% AUC culling flag.
  - **Target Path(s):** `domain/rules/math/LactationCurveAndAnomalyMath.kt`
  - **Depends On:** Step 074
  - **Acceptance Check:** Unit tests validate Wood's peak accuracy, persistency edge case (`DIM_60 == 0` → safe `null`), and exact 4-scenario branching thresholds.

- **Step 076 — Implement `BreedingCycleMath.kt` (WMA, 12–18h Window, 36h Split / Auto-Fail)**
  - **Action:** Implement **Weighted Moving Average (WMA)** heat cycle estimator (triggers at `3+` heats in current lactation; **excludes `<10d` / `>45d` outliers**, soft warns `<14d` / `>35d`; classifies `±2–3d` Regular, `±3–5d` Slightly Irregular, `>5d` Irregular). Implement `optimalAiWindow(heatTime)` returning `12–18h` masked into `07:00–19:00` rural service hours. Implement **`deltaHours >= 36.0`** Universal AI Auto-Fail classifier (`short 36h–17d`, `normal 18–24d`, `delayed 25–40d`, `overdue 41+d`) vs `<36h` same-cycle double-straw grouping (`5.2`).
  - **Target Path(s):** `domain/rules/math/BreedingCycleMath.kt`
  - **Depends On:** Step 067, Step 014
  - **Acceptance Check:** Unit test verifies `35.9h` stays same cycle (does NOT auto-fail), `36.0h` auto-fails prior pending AI, and `9d`/`50d` heats are excluded from WMA.

- **Step 077 — Implement `HealthScoreAndCullingMath.kt` + `RationAndWeightMath.kt`**
  - **Action:** Implement canonical **4-part Health Score (`0–100`)** per `5.5`: Vaccination Compliance `30%` (vet-exempt dismissal reasons excluded from penalty; `Too Expensive` penalized!) + Deworming Compliance `25%` + Disease Incidence Rate `25%` + Treatment Response Rate `20%`. Implement Culling **"Three Strikes"** flag (`>=3` failed AIs, `>150d` Cow / `>180d` Buf open, Heifer `>3 yr`), **Cost of Open Days** `(daysOpen - 60) * dailyFeedCost` (default `₹150/day`), **Schaeffer's Weight** `((girthIn * girthIn * lengthIn) / 300.0) / 2.2046`, **400 g/L Concentrate Thumb Rule**, Shed overcrowding (`>110%`, `<40 sq.ft/adult`), and Concentrate Protein Density weighted average (`5.7`).
  - **Target Path(s):** `domain/rules/math/HealthScoreAndCullingMath.kt`, `domain/rules/math/RationAndWeightMath.kt`
  - **Depends On:** Step 067
  - **Acceptance Check:** Unit tests verify `Girth=70, Length=60` → `444.5 kg` (tolerance `±0.2 kg`), Health Score sums to exact `100.0` ceiling, and vet-exempt dismissal preserves full 30% Vacc score.

- **Step 078 — Implement `FinancialReportMath.kt` (KPIs, Aging, FY P&L, Replacement Rate)**
  - **Action:** Implement pure Kotlin aggregators backing Reports `1–20` (`11.1`): Net Profit, Category delta %, Per-Animal Net & Margin %, Cash Flow aging buckets (`0–7d`, `8–30d`, `30+d`) + `Projected = Balance + PendingIn - PendingOut` (`Pending` excluded from realized totals per `7.3`!), Cost/L, Rev/L, break-even, ROI %, Services/Conception, Conception Rate (excluding `is_grandfathered` missing-history & unverified auto-generated proxy heats per `4.5` & `5.2`!), Herd Replacement Rate (`20–25%` target, `>30%` warn), and Transition Cost Center corridor (`−21d..+21d` around calving).
  - **Target Path(s):** `domain/rules/math/FinancialReportMath.kt`
  - **Depends On:** Step 070, Step 074
  - **Acceptance Check:** Unit tests confirm `Pending` expenses never depress realized Cash Flow, auto-generated proxy heats are excluded from Conception Rate, and `0`-denominator metrics return `null` (`"--"`).

**Phase 13 Exit Gate:** 100% deterministic math package unit-tested with BigDecimal precision and zero Android dependencies.  
**Key Guardrails:** Never coerce missing values to `0` silently; never let Gemini compute sums/rates/dates; always exclude unverified auto-heats from conception analytics.

---

## Phase 14 — Kotlin Sealed-Class State Machines (6 Canonical FSMs)

- **Track:** 03 · **Layer:** Pure Domain · **Depends On:** Phase 12, Phase 13 · **Unlocks:** Phases 15, 19, 28–29, 33–34, 37  
- **Parallelizable With:** Phase 11 · **Effort Band:** 1.0 dev day  
- **PRD Specs:** [`5.2`](../../prd/05-operational-modules/5.2-breeding-reproduction-engine.md), [`5.3`](../../prd/05-operational-modules/5.3-pregnancy-loss-prolapse-management-plm.md), [`5.4`](../../prd/05-operational-modules/5.4-close-up-transition-period-tracker-module-105-105-3.md), [`5.6`](../../prd/05-operational-modules/5.6-animal-insurance-module-ins.md), [`6.3`](../../prd/06-alerts-and-automation/6.3-3-phase-dry-period-alert-state-machine-alert-12.md), [`7.3`](../../prd/07-finance-milk-and-pdf/7.3-no-wallet-financial-core-dynamic-categories-v12-0-fi.md), [`10.3`](../../prd/10-security-sync-and-backup/10.3-adaptive-multi-device-sync-engine.md)  
- **Primary Packages:** `domain/statemachine/`

**Objective:** Model every lifecycle transition in Dairy Sathi as exhaustive, pure-Kotlin sealed-class state machines with invalid-transition rejection, deterministic side-effect lists, and 100% branch test coverage.

### Steps 079–084

- **Step 079 — Implement `DryPeriodStateMachine.kt` (Alert 12 — 3-Phase Dismissal-Aware)**
  - **Action:** Model `6.3`: `Idle` → `Phase1Prep (Day −17..−16, Yellow)` → `Phase2Reminder (Day −15..−1)` honoring 3 modes (`Smart`: if `phase_1_dismissed`, passive profile dot only; else active Orange Days `15–11` daily, `10–6` alt-day, `5–1` stopped; `AlwaysActive`; `PassiveOnly`) → `Phase3DryOff (Day 0, auto Milking→Dry, is_milking=false, 5s green toast, auto-dismiss Day +1 midnight)`. Include early-drying (`>100d` pre-calving red welfare warning), extended milking (`+7/+14/+21d`, flag `>30d`), and instant cancellation on PLM loss / PD Negative.
  - **Target Path(s):** `domain/statemachine/DryPeriodStateMachine.kt`
  - **Depends On:** Step 067
  - **Acceptance Check:** Exhaustive test matrix checks all 3 modes × dismissed/undismissed × Day `−17..+1` plus Day `−110` early-dry edge case.

- **Step 080 — Implement `CloseUpStateMachine.kt` (V11.10 Module `105` / `105.3`)**
  - **Action:** Model `5.4`: `NotDue` → `ProcurementWindow (Day −26..−22, Alert 22 Yellow)` → `RationSwitchGate (Day −21, Alert 23 Mandatory, 80dp slide >= 85% unlocks)` → `PassiveWatchlist (Day −20..0, Blue safe / Orange Day −5..−1 / Red critical, 4 rapid anomaly tags + Day −1 Empty Trough trap)` → `Exited (Calving or PLM ONLY — manual pause strictly blocked)`.
  - **Target Path(s):** `domain/statemachine/CloseUpStateMachine.kt`
  - **Depends On:** Step 067
  - **Acceptance Check:** Unit test asserts `PauseRequested` is rejected, slide at `84%` stays in `RationSwitchGate`, slide at `85%` writes `transition_diet_started_at`, and `LossRecorded` exits cleanly.

- **Step 081 — Implement `InsuranceClaimFsm.kt` (`INS` Forward-Only + Locked Fields)**
  - **Action:** Model `5.6`: `Draft → Filed → Under_Review → Approved | Partially_Approved | Rejected` and `Approved | Partially_Approved → Paid`. Only permitted backward transition: **`Filed → Draft`**. Terminal states: `Paid` (read-only) and `Rejected` (requires `rejection_reason`; resubmit creates new linked claim). Enforce `lockedFields` once state `>= Filed` (`incident_date`, `claim_type`, `claim_amount_requested`). Emit `AutoPostIncomeSettlement` effect on transition to `Paid` using **`claim_amount_received`** (fallback `claim_amount_approved`), guarded idempotently by `linked_transaction_id`.
  - **Target Path(s):** `domain/statemachine/InsuranceClaimFsm.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Unit test walks every illegal backward edge (e.g., `Paid → Approved`, `Under_Review → Draft`, `Rejected → Filed`) and asserts rejection.

- **Step 082 — Implement `FinanceTransactionFsm.kt` (7-State w/ Duplicate Guard)**
  - **Action:** Model `7.3`: `Idle` → `Editing` → `Validating` → `DuplicateCheck` (`[category_id + amount + transaction_date]` 24h) → `DuplicateAlert` (blocks write, haptic `[100,50,100]ms`) | `Saving` (haptic `30ms`) → `Saved` | `Error`. Supports Pending ↔ Completed transition guard (cannot attach Cash/UPI while `Pending`).
  - **Target Path(s):** `domain/statemachine/FinanceTransactionFsm.kt`
  - **Depends On:** Step 068
  - **Acceptance Check:** Test confirms `Pending + Cash` rejected and duplicate hit routes strictly through `DuplicateAlert` with override requiring explicit user action.

- **Step 083 — Implement `ReproductiveStageMachine.kt` & `ConflictCourtroomMachine.kt`**
  - **Action:** Encode breeding Mermaid FSM from `5.2` (`Heifer → Open → InHeat → Bred → Pregnant → Dry → RecentlyCalved (7d) → Milking → Open`, plus `Dry → DryAndOpen` late-term PLM trap and `Open → Barren`). Encode Sync Conflict lifecycle from `10.3` (`Detected → UnderReview (Day 0..6) → FrozenRecord (Day 7+) → AutoResolvedAbandoned (Day 30+ fallback latest user_recorded_at)`).
  - **Target Path(s):** `domain/statemachine/ReproductiveStageMachine.kt`, `domain/statemachine/ConflictCourtroomMachine.kt`
  - **Depends On:** Step 067, Step 014
  - **Acceptance Check:** Tests verify `Dry` + late-term loss enters `DryAndOpen` (blocks return to `Milking`); Day 6 unfrozen vs Day 7 frozen vs Day 30 `auto_resolved_abandoned = true`.

- **Step 084 — Author Exhaustive FSM Property & Edge-Case Tests**
  - **Action:** Build table-driven JUnit suite verifying zero unhandled sealed branches and asserting deterministic side-effect lists for all 6 FSMs.
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/domain/statemachine/AllStateMachinesTest.kt`
  - **Depends On:** Step 079, Step 080, Step 081, Step 082, Step 083
  - **Acceptance Check:** 100% branch coverage on `domain/statemachine/`.

**Phase 14 Exit Gate:** All 6 sealed-class FSMs compiled and verified with exhaustive transition tests.  
**Key Guardrails:** Zero mutable UI-side state flags duplicating FSM transitions; Close-Up cannot be paused; `Paid` claims are permanently read-only.

---

## Phase 15 — Offline-First Repository Layer (`Room` SSOT) & `form_drafts`

- **Track:** 03 · **Layer:** Layer 4 / Data Bridge · **Depends On:** Phase 10, Phase 11, Phase 12, Phase 14 · **Unlocks:** Phases 17–19, 23, 25–26, 28, 30–31, 33–36, 39  
- **Parallelizable With:** Phase 16 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`2.1`](../../prd/02-architecture-and-stack/2.1-high-level-offline-first-native-android-architecture.md), [`3.4`](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md), [`4.1`](../../prd/04-business-rules-and-validation/4.1-4-layer-validation-architecture.md), [`5.8`](../../prd/05-operational-modules/5.8-in-place-mock-data-generator-utility.md), [`7.4`](../../prd/07-finance-milk-and-pdf/7.4-complete-financial-category-taxonomy-12-expense-7-in.md), [`7.5`](../../prd/07-finance-milk-and-pdf/7.5-canonical-9-auto-creation-financial-triggers.md)  
- **Primary Packages:** `domain/repository/`, `data/repository/`, `core/di/RepositoryModule.kt`

**Objective:** Implement repository interfaces (domain) and Room-SSOT implementations (data) for every module so every write atomically commits entity + `sync_queue` (unless `is_mock_data`/`skip_sync`) + `activities` + `audit_log` + `query_cache` invalidation inside a single Room `withTransaction { ... }` block.

### Steps 085–090

- **Step 085 — Implement `SyncEnqueueHelper.kt` & `BaseOfflineWriter.kt`**
  - **Action:** Single transactional write gateway: checks `isMockData || skipSync` (if true, forces `sync_status = "excluded"` and **skips** `sync_queue` insert completely per `5.8`!), assigns `DualTimestamp`, `pushId`/`uuidV7`, `device_id`, persists entity, appends priority-tiered `SyncQueueEntity` (`T1` status/finance, `T2` health/breeding, `T3` milk/photos, `T4` notes/prefs), invalidates `QueryCacheManager`, and logs `audit_log` diff.
  - **Target Path(s):** `data/repository/BaseOfflineWriter.kt`, `data/repository/SyncEnqueueHelper.kt`
  - **Depends On:** Step 058, Step 059, Step 064, Step 072
  - **Acceptance Check:** Transaction test proves a simulated mock write produces `0` `sync_queue` rows, while a real finance write produces a `T1` `sync_queue` row atomically.

- **Step 086 — Implement `AnimalRepository` & `FormDraftRepository`**
  - **Action:** Expose paged flows, FTS5 search bridge, create/edit/retag/soft-delete/restore (writing `deletion_metadata`), deceased cascade hook, and `FormDraftRepository` keyed by `${form_preset}:${animal_id}` with 7-day expiry (`30s` UI autosave debounce target).
  - **Target Path(s):** `domain/repository/AnimalRepository.kt`, `data/repository/AnimalRepositoryImpl.kt`, `data/repository/FormDraftRepositoryImpl.kt`
  - **Depends On:** Step 055, Step 052, Step 085
  - **Acceptance Check:** Repository test validates soft-delete writes `deletion_metadata` (`+30d`), restore reverses recursively, and expired `form_drafts` (`>7d`) auto-filter out.

- **Step 087 — Implement `BreedingRepository`, `PlmRepository` & `HealthRepository`**
  - **Action:** Wrap Heat/AI/PD/Calving (including **4-write `@Transaction` calving skeleton** consuming `PostSaveCascadePlanner`), PLM (`cascade_id` atomic tx), Vaccination (500-row batch tx), Deworming (withdrawal calc), Dehorning, Health Episodes, `medicine_withdrawal_rules` seed loader, and Culling snapshot reader/writer.
  - **Target Path(s):** `data/repository/BreedingRepositoryImpl.kt`, `data/repository/PlmRepositoryImpl.kt`, `data/repository/HealthRepositoryImpl.kt`
  - **Depends On:** Step 056, Step 085
  - **Acceptance Check:** Throwing mid-transaction during calving rolls back calf creation AND mother lactation increment (`0` partial state).

- **Step 088 — Implement `MilkRepository`, `FinanceRepository` & `AutoFinanceTriggerBridge`**
  - **Action:** Implement `production_records`, `milk_coop_ledger`, `milk_import_batches`, `individual_milk_logs`, `financial_transactions`, and `financial_categories` (incl. `General` virtual-leaf auto-mapping for v12.0 Quick Save). Implement **`AutoFinanceTriggerBridge`** encoding all **9 canonical auto-creation paths** from `7.5` (`Milk Sales > Dairy Cooperative Sale`, `Animal Sales > [Species] Sale`, `Animal Acquisition > Animal Purchase`, `Veterinary & Health > {Vaccination, Deworming, Health Treatment, Artificial Insemination, Calving Assistance, Dehorning}`) stamping `is_auto_generated = true`, `source_type = "auto_generated"`.
  - **Target Path(s):** `data/repository/MilkRepositoryImpl.kt`, `data/repository/FinanceRepositoryImpl.kt`, `data/repository/AutoFinanceTriggerBridge.kt`
  - **Depends On:** Step 057, Step 085
  - **Acceptance Check:** Unit test asserts all 9 triggers create exact canonical category paths and update linked transaction amount on source edit (never duplicating).

- **Step 089 — Implement `InsuranceRepository`, `ExtendedFarmRepository` & `AlertRepository`**
  - **Action:** Wrap `insurance_policies`/`insurance_claims` (auto-expense premium & auto-income claim settlement hooks), `inventory_items`/`_transactions` (open vial fractional decrement & zero-stock semen check), `sheds`/`water_troughs`, `ration_profiles`, `weight_logs`/`bcs_logs`, and `alerts`/`dismissed_alerts_archive` (including `incomplete_records_queue` and `help_content_cache` accessors).
  - **Target Path(s):** `data/repository/InsuranceRepositoryImpl.kt`, `data/repository/ExtendedFarmRepositoryImpl.kt`, `data/repository/AlertRepositoryImpl.kt`
  - **Depends On:** Step 057, Step 058, Step 085
  - **Acceptance Check:** Premium payment advances `next_premium_due_date` and auto-creates Expense `Insurance Premium` in one Room transaction.

- **Step 090 — Seed System Taxonomy Defaults & Bind `RepositoryModule.kt`**
  - **Action:** Ship deterministic seed JSON (`res/raw/seed_financial_categories.json` — all **12 Expense** [*Animal Acquisition, Feed & Fodder, Veterinary & Health, Labor & Wages, Utilities, Equipment & Machinery, Infrastructure & Shed, Hygiene & Sanitation, Milk Production & Handling, Breeding & Reproduction, Insurance & Registration, Admin & Misc*] / **7 Income** [*Milk Sales, Animal Sales, Manure & By-products, Fodder Sales, Subsidies & Schemes, Competitions & Prizes, Other Income*] / **5 Debt-Loan** [*Loan Taken, Loan Repayment, Money Lent, Money Received Back, Outstanding Receivables*] groups & `100+` trilingual leaves from `7.4` with `is_system_default = true`, plus `res/raw/seed_withdrawal_rules.json`), load idempotently on first DB open, and bind all repository interfaces via Hilt `@Binds` in `RepositoryModule`.
  - **Target Path(s):** `app/src/main/res/raw/seed_financial_categories.json`, `app/src/main/res/raw/seed_withdrawal_rules.json`, `data/local/seed/DatabaseSeeder.kt`, `core/di/RepositoryModule.kt`
  - **Depends On:** Step 086, Step 087, Step 088, Step 089
  - **Acceptance Check:** Fresh DB boot seeds exact 12/7/5 taxonomy (`is_system_default = true`, Gujarati + Hindi + English names) idempotently (re-running creates 0 duplicates).

**Phase 15 Exit Gate:** All repositories Hilt-bound, atomic transactions tested, 12/7/5 taxonomy seeded, Mock isolation verified in `SyncEnqueueHelper`.  
**Key Guardrails:** Zero UI layer direct DAO access (must route through Repositories/UseCases); all auto-finance triggers use canonical `Veterinary & Health` paths (`7.5`, NOT legacy `Livestock Care`).
