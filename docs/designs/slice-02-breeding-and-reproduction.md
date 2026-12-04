# Slice 2 Design Spec: Daily Life Clock, Breeding, Pregnancy Diagnosis & Calving

**Package:** `com.vghost.dairysathiapp`  
**Baseline Commit:** `master` (`f1db604`)  
**Target Runtime:** Native Android Application — Kotlin + Jetpack Compose + Material 3 + Room SQLite (WAL mode, `schema_v3.2.0` → `v4` migration) + WorkManager; `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`; ₹0 offline-first budget (strictly not a PWA).

---

## Section 1: Scope, Architecture Boundaries & Room v4 Schema Contracts

### 1.1 Slice 2 Scope & Integration with Slice 1 (`f1db604`)
Slice 2 implements the deterministic herd lifecycle clock, multi-stage adult female reproductive engine, estrus/AI/PD/calving workflows, Categories A–F biological validation, retroactive edit cascades, breeding alerts, and `02:00 AM` nightly lifecycle/integrity audits on top of the Slice 1 (`v3`) foundation:

- **In Scope (Slice 2):**
  1. **Room SQLite `v3` → `v4` Migration:** Additive migration with a mandatory pre-open WAL-checkpointed `PRE_ACTION` file copy of `dairy_sathi.db` to `Documents/DairySathi/Backups/pre_migration_v3_v4_<timestamp>.db` with SHA-256 verification before `Room.databaseBuilder` executes `MIGRATION_3_4` (`7d` retention + automatic rollback on failure). Adds `production_status`, `heat_records`, `ai_records`, `pregnancy_tests`, `calving_records`, `calf_details`, `data_integrity_log`, `dismissed_alerts_archive`, `financial_transactions`, and `edit_history`, plus v3.4.0 lifecycle/loss tracking columns on `animals`.
  2. **Daily Life Clock & Multi-Stage State Machine (Section 2):** Dynamic read-time evaluation via `EffectiveUtcClock` + `02:00 AM` `WorkManager` persistence (`Calf` `0–209d` / `0–6m` → `Weaner` `210–394d` / `7–12m` → `Heifer` `395+d` / `13+m` female / `Young Bull` `395–729d` / `13–24m` male → `Bull` `730+d` / `25+m` male); `Heifer → Adult` transition strictly on `CalvingRecord` save (`>=250d` Cow / `>=270d` Buffalo without `skip_lactation_increment`); multi-stage `production_status` (`Milking`, `Dry`, `Pregnant`, `Open`, `Barren`, `Recently Calved` 7-day timer) with SQLite-enforced `dimension` mutual exclusions and `milking_override` (`Auto` | `Yes` | `No`); Barren watchlist alerts (`365d` no AI, `730d` no pregnancy, `3+` failed AIs) + `[Mark as Barren]` modal; and Exit (`Sold`, `Deceased`, `Transferred`) + Restore-to-Active reconciliation.
  3. **Estrus/Heat, AI, 48h Proxy Heat, 36h Split-Service & PD Engine (Section 3):** Quick (3-field) vs. Detailed Heat entry (`>=450d` / `15m` breeding floor); symptom checklist with `Standing Heat + Mucus` → `Strong` auto-escalation and `Silent` override; WMA cycle predictor across last `3–5` intervals (`Strong = 1.5x`, `Moderate/Proxy = 1.0x`, `Weak = 0.7x`, `Silent = 0.5x`; `<10d` & `>45d` outlier exclusion; `21d` Cow / `22d` Buffalo cold-start); night-aware optimal AI window (`12–18h` / `6–18h` Green, `0–12h`/`18–24h` Yellow, `>24h` Red, shifting `19:00–06:00` starts to `06:00–07:00 AM` next morning); `Bull_ID == Animal.Sire_ID` inbreeding hard block; `48h` backward proxy heat modal (`AI_Timestamp - 12h` clamped backward to `19:00` on `D-1` if outside `07:00–19:00`, `is_auto_generated = true`); `<36h` split-service merge vs. `>=36h` (`18+d` Cow / `20+d` Buffalo) universal auto-fail cascade; Repeat Breeder alert (`>=3` consecutive failed AIs); PD temporal validation (`<21d` hard block, `21–59d` early warning, `60–90d` optimal green, `75d` due alert, `>100–120d` late warning); and Positive/Negative/Inconclusive handlers.
  4. **Calving, Twins, Stillbirth/Abortion & Atomic Newborn Creation (Section 4):** Cow (`280d` standard, `260–300d` strict calving window, `250–320d` allowed linked-AI calving range with Category B confirmation outside `260–300d`, `<250d` routed to Abortion/Pregnancy Loss) vs. Buffalo (`310d` standard, `290–330d` strict calving window, `270–350d` allowed linked-AI calving range with Category B confirmation outside `290–330d`, `<270d` routed to Abortion/Pregnancy Loss); `>=240d` inter-calving interval guard; Category D missing-prerequisite backfill (`Calving_Date - 280d/310d`); `1–5` delivery ease scale; Retained Placenta (`12h` check & `18h` non-dismissible Red Alert 17) & Uterine Prolapse escalation; Twin birth workflow (`calf_details` + two `animals` rows with `Calf1.Tag != Calf2.Tag`); Stillbirth / Stillbirth+Prolapse (`skip_lactation_increment = true`) / Early Abortion (`<250d` Cow / `<270d` Buffalo) outcome matrix; atomic newborn calf creation (`[MotherName]-C[Lactation#]`) inheriting `species`, `breed`, `mother_id`, and `father_id`; orphan deletion/PD locks across `calf_details`; and neonatal care alert chain (`<2h`/`<6h` colostrum, `T+1d` navel, 7-dose calf deworming Days `15..180`, Day `14–29` Cattle-only Cow-calf dehorning hard-expiring at `Day 30` with `UNKNOWN_REQUIRES_DOB` when `dob_epoch_day == null`, Day `21–30` uterine audit).
  5. **Categories A–F Validation, Retroactive Cascades & `02:00 AM` Audit (Section 5):** 4-layer UTC (`server_normalized_at`) validation pipeline, `<=200`-char `override_reason` on Category B, Two-Step Auto-Correct on Category C, 7-day purchased grace period vs. Day-8 `is_grandfathered = true` ratchet on Category D, exact vs. fuzzy duplicate guards on Category E, Category F locks + Safe/Unsafe cascades + `24h` undo + `is_auto_generated` financial cascade locks, and `02:00 AM` `WorkManager` 8-category integrity scan.
  6. **Slice 2 Barn UI, Breeding Alerts & `gu-IN`/`hi-IN`/`en-IN` Strings (Section 6):** Heat, AI, PD, and Calving forms; Tab 3 Breeding & Health Hub (KPI cards + `[Mark as Barren]`); Animal Profile Card 5 Reproductive & Breeding Timeline; Breeding Alerts (`1, 2, 3, 4, 5/11, 8/9/10`) + Dry-Off target scheduling (`ECD - 75d` Cow / `-90d` Buffalo); and Gujarati/Hindi/English barn terms.

- **Out of Scope (Deferred to Slices 3–6):**
  - Full vaccination, deworming, dehorning, clinical treatment, quarantine, withdrawal, and EVP herbal screens (Slice 3; Slice 2 wires calving-spawned neonatal alerts and respects `is_quarantined` / `withdrawal_end_epoch_day` read locks).
  - Milk production recording, Sold-First allocation, Fat/SNF pricing, OCR, and SMS parsing (Slice 4).
  - Full 3-tier financial ledger UI, P&L, CPL, feed efficiency, and ROI analytics (Slice 5; Slice 2 atomically inserts/updates/deletes linked `is_auto_generated` expense entries in `financial_transactions` when `cost > 0`).
  - Full 14-alert engine/3-phase dry-off step-down automation beyond initial `ECD - 75d/90d` target scheduling & core breeding alerts, SHA-256 audit log viewer, PDF/XLSX/QR exports, and Gemini/Voice/Vision RAG (Slice 6).

### 1.2 Layer & Barn UI Guardrails
- **`domain/` (Pure Kotlin — Zero Android, Room, or Compose Imports):** Houses all biological state machines, WMA cycle math, night-aware AI timing, 48h proxy heat & 36h split-service/auto-fail logic, PD windows, calving/twin/stillbirth/abortion rules, Categories A–F validators, and Category F cascade planners. 100% deterministic Kotlin math—never LLM inference.
- **`data/` (Room SQLite `v4` WAL + Atomic `@Transaction` Repositories):** Enforces `JournalMode.WRITE_AHEAD_LOGGING`, `setForeignKeyConstraintsEnabled(true)`, `PRAGMA foreign_keys = ON`, `farmer_id` isolation on every query, compound indexes, partial unique indexes, atomic multi-table mutations, and `data_integrity_log` writes.
- **`services/` (`WorkManager` Workers):** Runs `02:00 AM` (and stale-launch) lifecycle clock promotions, Day-8 `Recently Calved` / `is_grandfathered` checks, Day-60 VWP / Day-90 breeding alerts, Barren watchlist scans, 24-month (`730d`) cold archive migration, 30-day Trash purge, and 8-category integrity scans.
- **`ui/` (Jetpack Compose + Material 3 — Barn Ergonomics):** Stateless `ScreenContent` + MVI `ViewModel` (`StateFlow` + `Channel`), `>=60.dp` touch targets (`72.dp` primary Save CTAs, `16.dp` FAB clearance above `navigationBarsPadding()`), `7:1` Sunlight Flat (`#FFFFFF`/`#F8FAFC`/`#111827`/`#374151`, `2.dp` borders, `0.dp` shadow) & `4:00 AM` Night Vision (`#000000`/`#1A0505`/`#FCA5A5`/`#F59E0B`), wrapping `FlowRow` chips (`1.45–1.6x` line-height, `+30%` horizontal buffer), and `<100ms` `gu-IN` → `hi-IN` → `en-IN` hot-swapping wired into Tab 3 (`સંવર્ધન/આરોગ્ય`) and `ContextAwareFab`.

### 1.3 Room SQLite Schema `v3` → `v4` Contracts
Every operational table uses `snake_case` naming, partitions rows by `farmer_id` (`TEXT NOT NULL REFERENCES farmers(farmer_id)`), and carries the standard audit/sync columns (`created_at`, `updated_at`, `user_recorded_at`, `server_normalized_at`, `firebase_synced`, `device_last_modified`, `is_deleted`) plus UTC epoch-day / minute-of-day fields.

| Table / Extension | Columns, Types & Defaults | Constraints, Uniqueness & Compound Indexes |
|---|---|---|
| **`animals` (`v4` additive columns)** | Retains all `v3` columns (reusing `lactation_number` `INT DEFAULT 0` — no duplicate `current_lactation_number`) + `date_of_entry_epoch_day` (`LONG`, backfilled in `Migration(3, 4)` via `COALESCE(purchase_date_epoch_day, created_at / 86400000)`), `total_calvings` (`INT DEFAULT 0`), `days_in_milk` (`INT`), `last_breeding_date_epoch_day` (`LONG`), `last_heat_date_epoch_day` (`LONG`), `last_calving_date_epoch_day` (`LONG`), `expected_calving_date_epoch_day` (`LONG`), `conception_date_epoch_day` (`LONG`), `dry_date_epoch_day` (`LONG`), `breeding_attempts` (`INT DEFAULT 0`), `consecutive_ai_failures` (`INT DEFAULT 0`), `repeat_breeder_flag` (`INT DEFAULT 0`), `lifetime_pregnancy_loss_count` (`INT DEFAULT 0`), `last_pregnancy_loss_date_epoch_day` (`LONG`), `last_pregnancy_loss_phase` (`TEXT`), `earliest_rebreed_date_epoch_day` (`LONG`), `economic_flag` (`TEXT`), `lactation_type` (`TEXT`), `dry_ended_early` (`INT DEFAULT 0`), `dry_ended_early_reason` (`TEXT`), `exit_reason` (`TEXT`), `exit_date_epoch_day` (`LONG`), `barren_reason` (`TEXT`), `barren_marked_epoch_day` (`LONG`). | Preserves `v3` partial unique indexes `idx_animals_tag_unique` (`(farmer_id, tag_number) WHERE tag_number IS NOT NULL` across all statuses) and `idx_animals_active_name_unique` (`(farmer_id, name) WHERE status = 'ACTIVE'`); adds compound indexes on `(farmer_id, status, sex, age_group)` and `(farmer_id, species, breed, status)`. |
| **`production_status`** | `status_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `animal_id` (`TEXT` FK → `animals`), `dimension` (`TEXT NOT NULL`: `'LACTATION'`, `'REPRODUCTION'`, `'POST_PARTUM'`), `production_stage` (`TEXT NOT NULL`: `'MILKING'`, `'DRY'`, `'PREGNANT'`, `'OPEN'`, `'BARREN'`, `'RECENTLY_CALVED'`, `'NA'`), `stage_start_epoch_day` (`LONG` NOT NULL), `stage_end_epoch_day` (`LONG`), `is_active` (`INT NOT NULL DEFAULT 1`), `milking_override` (`TEXT NOT NULL DEFAULT 'AUTO'`: `'AUTO'`, `'YES'`, `'NO'`), plus audit/sync columns. | Partial unique index `UNIQUE(animal_id, dimension) WHERE is_active = 1 AND is_deleted = 0` (enforcing `MILKING ⊕ DRY` and `PREGNANT ⊕ OPEN ⊕ BARREN` at the SQLite layer); index on `(farmer_id, animal_id, is_active)`. |
| **`heat_records`** | `heat_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `animal_id` (`TEXT` FK → `animals`), `heat_date_epoch_day` (`LONG` NOT NULL), `heat_time_minutes` (`INT`), `heat_time_period` (`TEXT`: `'MORNING'`, `'AFTERNOON'`, `'EVENING'`, `'NIGHT'`), `intensity` (`TEXT NOT NULL DEFAULT 'NOT_SPECIFIED'`: `'NOT_SPECIFIED'`, `'STRONG'`, `'VERY_STRONG'`, `'MODERATE'`, `'WEAK'`, `'SILENT'`), `symptoms_json` (`TEXT NOT NULL DEFAULT '[]'`), `cycle_length_days` (`INT`), `linked_ai_id` (`TEXT`), `entry_method` (`TEXT NOT NULL DEFAULT 'MANUAL'`: `'MANUAL'`, `'VOICE'`, `'AUTO_FROM_AI'`), `is_auto_generated` (`INT NOT NULL DEFAULT 0`), `user_confirmed` (`INT NOT NULL DEFAULT 0`), `generated_from_ai_id` (`TEXT`), `notes` (`TEXT`), plus audit/sync columns. | Hard duplicate block `UNIQUE(farmer_id, animal_id, heat_date_epoch_day) WHERE is_deleted = 0`; compound indexes on `(heat_date_epoch_day, animal_id)` and `(farmer_id, animal_id, heat_date_epoch_day DESC)`. |
| **`ai_records`** | `ai_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `animal_id` (`TEXT` FK → `animals`), `ai_date_epoch_day` (`LONG` NOT NULL), `ai_time_minutes` (`INT`), `linked_heat_id` (`TEXT`), `heat_date_epoch_day` (`LONG`), `ai_attempt_number` (`INT NOT NULL DEFAULT 1`), `lactation_number` (`INT NOT NULL DEFAULT 0`), `bull_type` (`TEXT`), `semen_company` (`TEXT`), `bull_name` (`TEXT`), `bull_tag_number` (`TEXT`), `bull_breed` (`TEXT`), `semen_type` (`TEXT`), `semen_quality` (`TEXT`), `ai_technician` (`TEXT`), `cost_paise` (`LONG NOT NULL DEFAULT 0`), `linked_transaction_id` (`TEXT`), `pd_test_scheduled_epoch_day` (`LONG`), `pd_test_date_epoch_day` (`LONG`), `pd_test_result` (`TEXT NOT NULL DEFAULT 'PENDING'`: `'PENDING'`, `'POSITIVE'`, `'NEGATIVE'`, `'INCONCLUSIVE'`), `pd_test_method` (`TEXT`), `pd_tested_by` (`TEXT`), `pd_result_method` (`TEXT NOT NULL DEFAULT 'MANUAL_ENTRY'`), `expected_calving_date_epoch_day` (`LONG`), `is_successful` (`INT NOT NULL DEFAULT 0`), `heat_record_missing` (`INT NOT NULL DEFAULT 0`), `auto_generated_heat_id` (`TEXT`), `is_placeholder` (`INT NOT NULL DEFAULT 0`), `is_grandfathered` (`INT NOT NULL DEFAULT 0`), `notes` (`TEXT`), plus audit/sync columns. | Hard duplicate block `UNIQUE(farmer_id, animal_id, ai_date_epoch_day) WHERE is_deleted = 0`; compound indexes on `(ai_date_epoch_day, pd_test_result)` and `(farmer_id, animal_id, ai_date_epoch_day DESC)`. |
| **`pregnancy_tests`** | `pd_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `animal_id` (`TEXT` FK → `animals`), `ai_id` (`TEXT` NOT NULL), `test_date_epoch_day` (`LONG` NOT NULL), `days_post_ai` (`INT` NOT NULL), `result` (`TEXT` NOT NULL: `'PREGNANT'`, `'NOT_PREGNANT'`, `'INCONCLUSIVE'`), `method` (`TEXT`), `veterinarian` (`TEXT`), `cost_paise` (`LONG NOT NULL DEFAULT 0`), `linked_transaction_id` (`TEXT`), `expected_calving_date_epoch_day` (`LONG`), `is_placeholder` (`INT NOT NULL DEFAULT 0`), `is_grandfathered` (`INT NOT NULL DEFAULT 0`), `notes` (`TEXT`), plus audit/sync columns. | Compound indexes on `(farmer_id, animal_id, test_date_epoch_day DESC)` and `(ai_id)`. |
| **`calving_records`** | `calving_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `mother_id` (`TEXT` FK → `animals`), `ai_id` (`TEXT`), `pd_test_id` (`TEXT`), `calf_animal_id` (`TEXT`), `calving_date_epoch_day` (`LONG` NOT NULL), `calving_time_minutes` (`INT`), `calving_type` (`TEXT NOT NULL DEFAULT 'NORMAL'`: `'NORMAL'`, `'ASSISTED'`, `'C_SECTION'`), `calving_ease_level` (`INT` NOT NULL), `number_of_calves` (`TEXT NOT NULL DEFAULT 'SINGLE'`: `'SINGLE'`, `'TWIN'`), `lactation_number` (`INT` NOT NULL), `skip_lactation_increment` (`INT NOT NULL DEFAULT 0`), `calf_gender` (`TEXT`), `calf_name` (`TEXT`), `calf_tag_number` (`TEXT`), `calf_weight_grams` (`LONG`), `calf_health` (`TEXT`), `complications_json` (`TEXT NOT NULL DEFAULT '[]'`), `colostrum_fed` (`INT NOT NULL DEFAULT 0`), `colostrum_time_minutes` (`INT`), `colostrum_amount_ml` (`INT`), `colostrum_method` (`TEXT`), `placenta_expelled` (`INT NOT NULL DEFAULT 1`), `placenta_retained` (`INT NOT NULL DEFAULT 0`), `placenta_resolved_epoch_day` (`LONG`), `mother_health_post_calving` (`TEXT NOT NULL DEFAULT 'EXCELLENT'`), `veterinarian_involved` (`INT NOT NULL DEFAULT 0`), `cost_paise` (`LONG NOT NULL DEFAULT 0`), `linked_transaction_id` (`TEXT`), `orphaned` (`INT NOT NULL DEFAULT 0`), `is_grandfathered` (`INT NOT NULL DEFAULT 0`), `notes` (`TEXT`), plus audit/sync columns. | Compound indexes on `(farmer_id, mother_id, calving_date_epoch_day DESC)`, `(calf_animal_id)`, and `(ai_id)`. |
| **`calf_details`** | `calf_detail_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `calving_id` (`TEXT` FK → `calving_records`), `calf_animal_id` (`TEXT`), `calf_number` (`INT` NOT NULL), `gender` (`TEXT` NOT NULL: `'MALE'`, `'FEMALE'`), `status_at_birth` (`TEXT` NOT NULL: `'ALIVE_HEALTHY'`, `'ALIVE_WITH_ISSUES'`, `'STILLBORN'`, `'DIED_SHORTLY_AFTER'`), `birth_weight_grams` (`LONG`), plus audit/sync columns. | Unique index on `(calving_id, calf_number)`; index on `(farmer_id, calving_id)`. |
| **`data_integrity_log`** | `issue_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `scan_category` (`INT` NOT NULL `1..8`), `severity` (`TEXT` NOT NULL: `'LOW'`, `'MEDIUM'`, `'HIGH'`), `entity_type` (`TEXT` NOT NULL), `entity_id` (`TEXT` NOT NULL), `message_key` (`TEXT` NOT NULL), `detected_at` (`LONG` NOT NULL), `resolved_at` (`LONG`), `resolution_reason` (`TEXT`). | Indexes on `(farmer_id, resolved_at, severity)` and `(farmer_id, entity_id)`. |
| **`dismissed_alerts_archive`** | `archive_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `alert_key` (`TEXT` NOT NULL), `alert_type` (`TEXT` NOT NULL), `animal_id` (`TEXT`), `original_due_epoch_day` (`LONG`), `dismissal_reason` (`TEXT` NOT NULL), `dismissed_at` (`LONG` NOT NULL), `expires_at` (`LONG` NOT NULL, `+365d`). | Indexes on `(farmer_id, alert_key)` and `(expires_at)`. |
| **`financial_transactions`** | `transaction_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `animal_id` (`TEXT`), `type` (`TEXT NOT NULL`: `'EXPENSE'`, `'INCOME'`), `category` (`TEXT NOT NULL`), `sub_category` (`TEXT`), `amount_paise` (`LONG` NOT NULL), `transaction_date_epoch_day` (`LONG` NOT NULL), `linked_record_type` (`TEXT`), `linked_record_id` (`TEXT`), `is_auto_generated` (`INT NOT NULL DEFAULT 0`), `notes` (`TEXT`), plus audit/sync columns. | Indexes on `(farmer_id, transaction_date_epoch_day DESC)` and `(linked_record_type, linked_record_id)`. |
| **`edit_history`** | `history_id` (`TEXT` PK), `farmer_id` (`TEXT` FK), `entity_type` (`TEXT` NOT NULL), `entity_id` (`TEXT` NOT NULL), `before_json` (`TEXT` NOT NULL), `after_json` (`TEXT` NOT NULL), `edited_at` (`LONG` NOT NULL), `expires_at` (`LONG` NOT NULL, `edited_at + 24h`), `is_undone` (`INT NOT NULL DEFAULT 0`). | Indexes on `(farmer_id, entity_type, entity_id, edited_at DESC)` and `(expires_at)`. |

- **Referential Integrity & Deletion Locks:** No destructive SQL `ON DELETE CASCADE` on operational records. Deleting a `calving_records` row is hard-blocked while **any** linked `calf_animal_id` (across `calving_records.calf_animal_id` and **all** `calf_details.calf_animal_id` rows for twins) exists in `animals`; once a `calving_records` row links to a pregnancy, the associated `ai_records` and `pregnancy_tests` rows are permanently locked to `POSITIVE`; soft-delete/restore cascades recursively through `deletion_metadata` (`+30d` purge). Pre-migration `PRE_ACTION` backup copies `dairy_sathi.db` (WAL-checkpointed) to `Documents/DairySathi/Backups/pre_migration_v3_v4_<timestamp>.db` with SHA-256 verification before `Room.databaseBuilder` executes `MIGRATION_3_4` + `IntegrityCallback` partial unique index creation.

---

## Section 2: Daily Life Clock State Machine, Adult Female Stage Transitions & Exit/Barren Rules

### 2.1 Daily Life Clock (`AgeCategory` Evaluator & `WorkManager` Schedule)
All age-category and time-dependent evaluations live in pure Kotlin inside `domain/` and use `EffectiveUtcClock` (`max(lastKnownServerNormalizedAt, anchorUtcMs + elapsedRealtimeDelta)`) so offline backward device-clock tampering cannot bypass future-date, age, or withdrawal locks.

1. **Dual Execution Model (Read-Time Parity + Nightly Persist):**
   - **Dynamic Read Evaluation:** Every animal card, list row, alert badge, and eligibility validator computes live `ageDays = todayEpochDay - dobEpochDay` (`ageMonths = ageDays / 30.4`), `RECENTLY_CALVED` (`todayEpochDay - last_calving_date_epoch_day <= 7`), Day-60 VWP `OPEN` eligibility, `is_grandfathered` (`todayEpochDay - date_of_entry_epoch_day >= 8` for `PURCHASED`), and all Breeding Alert triggers/severities (`Alerts 1, 2, 3, 4, 5/11, 8/9/10`) in pure `domain/` on read.
   - **`02:00 AM` `WorkManager` Persistence:** A `PeriodicWorkRequest` (`24h` interval, scheduled for `02:00 AM` local time) persists promoted `age_group` values to Room `animals`, expires `RECENTLY_CALVED` after Day 7, flips `is_grandfathered = true` on Day 8 post-purchase, fires OS notifications, and runs `730d` archival + 8-category integrity scans.
   - **Stale-Launch Catch-Up:** On app foreground launch, if `nowUtcMs - lastDailyClockRunUtcMs > 24h`, the worker executes immediately on a background dispatcher.

2. **Sex-Branched Age Progression (Exact Integer `ageDays` Thresholds):**
   | Age Window (`ageDays` / `ageMonths`) | Female (`Sex.FEMALE`) | Male (`Sex.MALE`) | Notes & Locks |
   |---|---|---|---|
   | `0–209d` (`0–6m`) | `CALF` | `CALF` | Cattle `<30d` eligible for dehorning (`UNKNOWN_REQUIRES_DOB` if `dob_epoch_day == null`); all males permanently blocked from breeding/milking. |
   | `210–394d` (`7–12m`) | `WEANER` | `WEANER` | Transitioned from `CALF`; female hard-blocked from Heat/AI/Calving (`< 450d`). |
   | `395–729d` (`13–24m`) | `HEIFER` (if `lactation_number == 0`) | `YOUNG_BULL` | `HEIFER` starts at `395d`; Heat/AI/Calving eligible at `>= 450d` (`15m`); **cannot** become `ADULT` by age alone. |
   | `>= 730d` (`25+m`) | `HEIFER` (if `lactation_number == 0`) | `BULL` | `BULL` eligible as `father_id` / natural-service sire (subject to `Bull_ID != Animal.Sire_ID`); Milk production floor `>= 730d` (`24m`). |
   | Any age `>= 450d` post-qualifying calving | `ADULT` | N/A | **Strict Heifer-to-Adult Gate** (below). |

3. **Strict Heifer-to-Adult Gate:**
   - A `HEIFER` upgrades to `ADULT` (`Cow` or `Buffalo`, `age_group = ADULT`) **exclusively** inside the atomic `CalvingRecord` save transaction when:
     - Live birth (full-term or premature `>=250d` Cow / `>=270d` Buffalo), **OR**
     - Full-term stillbirth (`>=260d` Cow / `>=290d` Buffalo) **without** `skip_lactation_increment = true`.
   - **Never triggered by:** chronological age (`>=25m`, `>=36m`, etc.), Positive PD alone, Abortion / Pregnancy Loss (`<250d` Cow / `<270d` Buffalo), or `Stillbirth + Prolapse` (`skip_lactation_increment = true`).
   - When `age_estimator_mode == AGE_GROUP` or `LACTATION`, `DailyLifeClock` respects the farmer-selected initial category until `dob_epoch_day` is supplied or a qualifying `CalvingRecord` promotes `HEIFER → ADULT`.

### 2.2 Adult Female Multi-Stage State Machine (`production_status`)
Adult females (`Sex.FEMALE` with `age_group == ADULT`) hold one or more concurrent active rows in `production_status` (`is_active = 1, is_deleted = 0`). Non-adult females and all males hold a single `NA` stage (or none).

1. **Allowed Active Stages & Hard Mutual Exclusions:**
   - **Stage Dimensions:**
     - *Lactation dimension:* `MILKING` ⊕ `DRY`
     - *Reproduction dimension:* `PREGNANT` ⊕ `OPEN` ⊕ `BARREN`
     - *Post-partum overlay:* `RECENTLY_CALVED` (active Days `0..7` post-calving; auto-deactivated on Day `8`)
   - **Hard Mutual Exclusions (Enforced in `domain/` + Room partial unique index):**
     - `MILKING` + `DRY` → **FORBIDDEN**
     - `PREGNANT` + `OPEN` → **FORBIDDEN**
     - `PREGNANT` + `BARREN` → **FORBIDDEN**
     - `OPEN` + `BARREN` → **FORBIDDEN**
   - **Valid Concurrent Combinations:** `MILKING + OPEN`, `MILKING + PREGNANT`, `MILKING + BARREN`, `MILKING + RECENTLY_CALVED + OPEN`, `DRY + PREGNANT`, `DRY + OPEN`, `DRY + BARREN`.

2. **`milking_override` (`AUTO` | `YES` | `NO`):**
   - `AUTO` (default): Qualifying calving activates `MILKING`; Dry-Off (`dry_date_epoch_day <= today`) activates `DRY`.
   - `YES`: Forces `MILKING` active (and `DRY` inactive) regardless of calving/dry-off state (e.g., induced lactation or extended milking).
   - `NO`: Forces `DRY` active (and `MILKING` inactive), e.g., when a freshly calved cow has zero milkable yield or calf-suckle-only management.
   - Changing `milking_override` mutates only the Lactation dimension (`MILKING` ⊕ `DRY`) and never alters `PREGNANT` / `OPEN` / `BARREN`.

3. **Deterministic State Transition Table:**
   | Trigger Event | Lactation Dimension | Reproduction Dimension | Overlay & `animals` Denormalized Fields |
   |---|---|---|---|
   | **Qualifying Calving** (`skip_lactation_increment = false`) | `DRY` → off; `MILKING` → on (unless `milking_override == NO`) | `PREGNANT` / `BARREN` → off; `OPEN` → on | `RECENTLY_CALVED` → on (expires Day 8); `lactation_number += 1`, `total_calvings += 1`, `days_in_milk = 0`, `last_calving_date_epoch_day = calvingDate`, `conception_date_epoch_day = null`, `expected_calving_date_epoch_day = null`, `dry_date_epoch_day = null`, `consecutive_ai_failures = 0`, `repeat_breeder_flag = 0`. |
   | **Positive PD** (`result = PREGNANT`) | Unchanged | `OPEN` / `BARREN` → off; `PREGNANT` → on | `conception_date_epoch_day = aiDate`, `expected_calving_date_epoch_day = aiDate + (280 or 310)`, `dry_date_epoch_day = ECD - (75 or 90)`, `consecutive_ai_failures = 0`, `repeat_breeder_flag = 0`. |
   | **Negative PD / Auto-Fail (`>=36h` Heat or AI)** | Unchanged | If `PREGNANT` → off; `OPEN` → on | `conception_date_epoch_day = null`, `expected_calving_date_epoch_day = null`, `consecutive_ai_failures += 1`, `repeat_breeder_flag = (failures >= 3)`. |
   | **Pregnancy Loss / Early Abortion (`<200d`)** | Unchanged (`DRY` remains `DRY` unless `milking_override = YES`) | `PREGNANT` → off; `OPEN` → on | `lifetime_pregnancy_loss_count += 1`, `last_pregnancy_loss_date_epoch_day = eventDate`, `last_pregnancy_loss_phase = phase`, `earliest_rebreed_date_epoch_day = eventDate + recoveryDays`, clears `conception_date` / `expected_calving_date`. |
   | **Dry-Off Event** | `MILKING` → off; `DRY` → on (unless `milking_override == YES`) | Unchanged | Sets `dry_date_epoch_day = dryDate`; if aborted early, sets `dry_ended_early = 1` + mandatory `dry_ended_early_reason`. |

### 2.3 Barren Watchlist, `[Mark as Barren]` & Reversal Rules
- **No Silent Auto-Barren:** The system never silently marks an animal `BARREN`. Instead, `02:00 AM` `WorkManager` / read-time alert evaluation surfaces watchlist alerts:
  - **Alert 8 (Orange):** `>= 365d` post-calving (or post-heifer-breeding-age baseline) with no Heat or AI recorded.
  - **Alert 9 (Red):** `>= 730d` post-calving with no confirmed pregnancy.
  - **Alert 10 (Repeat Breeder):** `consecutive_ai_failures >= 3` (`repeat_breeder_flag = 1`).
- **Formal `BARREN` Action (`[Mark as Barren]`):**
  - Available on Tab 3 Breeding Hub and Animal Profile Card 5 for non-pregnant adult females.
  - Requires mandatory `barren_reason` (`AGE`, `REPEAT_BREEDER`, `VET_DIAGNOSIS`, `UNKNOWN`).
  - Atomically deactivates `OPEN`, activates `BARREN`, writes `barren_reason` + `barren_marked_epoch_day` on `animals`, and suppresses future Heat Expected and Breeding Pending alerts.
- **Barren Reversal:**
  - **Manual Reversal / Category C:** Logging a new Heat or AI for a `BARREN` animal triggers a Category C Two-Step Auto-Correct confirmation modal (`[Clear Barren & Mark Open]`) before saving.
  - **Automatic Reversal:** Saving a Positive PD or Qualifying `CalvingRecord` automatically deactivates `BARREN` and clears `barren_reason` / `barren_marked_epoch_day`.

### 2.4 Exit (`Sold`, `Deceased`, `Transferred`) & Restore-to-Active Reconciliation
1. **Exit Workflow (`ACTIVE` → `ARCHIVED`):**
   - **Hard Quarantine Lock:** If `animals.is_quarantined == true`, `SOLD` and `TRANSFERRED` exits are **hard-blocked** (Category A) until quarantine is cleared (`DECEASED` remains allowed).
   - **Atomic Exit Mutations:** Sets `animals.status = 'ARCHIVED'`, `exit_reason` (`SOLD` | `DECEASED` | `TRANSFERRED`), and `exit_date_epoch_day`; closes all active `production_status` rows (`is_active = 0`, `stage_end_epoch_day = exit_date_epoch_day`); and archives/cancels pending breeding, PD, calving, and dry-off alerts.
   - Archived animals are strictly read-only for new Heat/AI/PD/Calving entries.

2. **Restore-to-Active Reconciliation (`ARCHIVED` → `ACTIVE`):**
   - Restoring an exited animal clears `exit_reason` and `exit_date_epoch_day`, sets `status = 'ACTIVE'`, and executes a deterministic reconciliation pass in `domain/`:
     1. Re-evaluates `age_group` from `dob_epoch_day` via `DailyLifeClock`.
     2. Rebuilds `production_status` strictly from the latest non-deleted `calving_records`, `pregnancy_tests`, and `ai_records` (e.g., if an active `PREGNANT` PD predates exit and `todayEpochDay <= expected_calving_date + 30d`, restores `PREGNANT`; if past due or no open pregnancy, sets `OPEN` and logs a `MEDIUM` `data_integrity_log` entry so the farmer verifies whether a calving or pregnancy loss occurred while archived—never fabricating records).

---

---

## Section 3: Estrus/Heat, WMA Cycle Predictor, Night-Aware AI Window, 48h Proxy Heat, 36h Split-Service/Auto-Fail & Pregnancy Diagnosis Engine

### 3.1 Estrus / Heat Observation & Cycle Prediction Engine
All estrus calculations, cycle classification, WMA prediction, and night-aware AI timing execute deterministically in pure Kotlin inside `domain/` (`java.time` / integer epoch-days and minute-of-day offsets).

1. **Quick Mode vs. Detailed Mode (`heat_records`):**
   - **Quick Mode (3 fields):**
     1. **Animal Picker:** Active `Sex.FEMALE` (`>= 450d` / `15m` non-pregnant), sorted descending by `Days Open` with a **Red badge** at `121+d` Open. Males (`Sex.MALE`) and `< 450d` females are hard-blocked (Category A); already `PREGNANT` animals trigger Category C/B guard.
     2. **`heat_date_epoch_day`:** Defaults to Today with quick-tap chips `[Today]`, `[Yesterday]`, `[2 Days Ago]` (future dates hard-blocked).
     3. **`intensity` (optional):** Defaults to `NOT_SPECIFIED`; selectable via wrapping `FlowRow` chips (`STRONG`, `VERY_STRONG`, `MODERATE`, `WEAK`, `SILENT`).
   - **Detailed Mode:** Adds `heat_time_minutes` + period selector (`MORNING`, `AFTERNOON`, `EVENING`, `NIGHT`), multi-select symptom checklist (`Standing Heat`, `Mucus Discharge`, `Swollen Vulva`, `Bellowing / Restlessness`, `Mounting Others`, `Reduced Milk`, `Slight Restlessness`), and `notes` (max `500` chars).

2. **Symptom Auto-Escalation & Silent Heat Mapping:**
   - If `Standing Heat` **and** `Mucus Discharge` are both selected while `intensity == WEAK` (or `NOT_SPECIFIED`), `domain/` auto-upgrades `intensity` to `STRONG`.
   - Selecting `SILENT` auto-populates `symptoms_json = ["Reduced milk", "Slight restlessness"]` and widens next-heat prediction confidence to `±4d`.

3. **Cycle Interval & Regularity Classifier:**
   - Interval `Δd = currentHeatEpochDay - previousHeatEpochDay` (non-deleted `heat_records` for `animal_id`).
   - | Interval / Variance | Classification | Alert / WMA Behavior |
     |---|---|---|
     | `< 10d` | **Split-Heat Outlier** | Excluded from WMA calculation; frequency cap prevents duplicate cycle distortion. |
     | `< 15d` (`10–14d`) | **Cystic Tendency / Short Cycle** | `<14d`/`<18d` Yellow short-cycle warning; `<15d` Red Cystic Tendency alert + vet check advisory; excluded from WMA. |
     | `18–24d` (`19–23d`), variance `<= 2–3d` | **Regular** (Green) | Included in WMA predictor. |
     | Variance `3–5d` | **Slightly Irregular** (Yellow) | Included in WMA predictor (within `10–45d` bounds). |
     | Variance `> 5d` across `3+` heats | **Irregular** (Red) | Red vet-consult advisory surfaced on Profile Card 5 & Tab 3. |
     | `25–45d` (`>24d` / `>35d`) | **Long Cycle** (Orange) | Orange warning; if `~42d` (`38–45d`), flags potential missed mid-cycle (`21d × 2`) and splits into two `21d` intervals for WMA if confirmed or flags outlier. |
     | `> 45d` | **Missed-Cycle Outlier** | Excluded from WMA calculation. |

4. **Weighted Moving Average (WMA) Next Heat Predictor:**
   - Evaluates the last `3–5` valid intervals (`10d <= Δd <= 45d`):
     $$\text{PredictedCycleDays} = \text{round}\left(\frac{\sum_{i=1}^{n} (\Delta d_i \times w_i)}{\sum_{i=1}^{n} w_i}\right)$$
     with weights `w_i`: `STRONG` / `VERY_STRONG` = `1.5`, `MODERATE` / `NOT_SPECIFIED` / `AUTO_FROM_AI` = `1.0`, `WEAK` = `0.7`, `SILENT` = `0.5`.
   - **Cold-Start Fallback:** When `< 2` valid intervals exist, defaults to `21d` (`Species.CATTLE`) or `22d` (`Species.BUFFALO`).
   - **Confidence Window & Alert 1 Progression:** `±2–3d` around `predictedDate = lastHeatDate + PredictedCycleDays` (`±4d` when `lastHeat.intensity == SILENT`). **Alert 1 (Heat Expected)** fires at `predictedDate - 2d` (`YELLOW`) → `predictedDate` (`ORANGE`), auto-clears upon saving a new Heat, AI, or Positive PD (or at `+3d` past due if logged elsewhere), and auto-shifts `+21d` (`+22d` Buffalo) at `T+5d` if missed.

5. **Night-Aware Optimal AI Window ("AM-PM" Rule):**
   - Base service window is `12–18h` post-heat onset (`heatTimestampUtcMs`):
     - **Green (`#22C55E`):** `12–18h` (`6–18h` broad optimal UI indicator).
     - **Yellow (`#CA8A04`):** `0–12h` (too early) or `18–24h` (late).
     - **Red (`#DC2626`):** `> 24h` (window likely missed).
   - **Night Shift Adjustment:** Using configurable `ai_service_start_hour = 7` (`07:00`) and `ai_service_end_hour = 19` (`19:00`), any calculated `Window_Start` falling between `19:00` and `06:00` (or `< 07:00`) automatically shifts forward to `06:00–07:00 AM` the next morning so technicians are never dispatched overnight.
   - Logging an AI timestamp between `19:00` and `07:00` triggers a soft Category B night-time warning (`override_reason` optional/recorded).

### 3.2 Artificial Insemination (AI) Service & 36h Split-Service / Auto-Fail Engine
1. **Quick Mode vs. Detailed Mode (`ai_records`):**
   - **Quick Mode (3 fields):**
     1. **Female Picker:** Active `Sex.FEMALE` (`>= 15m` non-pregnant); triggers Category B soft warning if `< 45d` Voluntary Waiting Period (VWP) post-calving.
     2. **`linked_heat_id` / `heat_date` reference:** Pre-selects open heat within `48h` (or triggers §3.3 48h Backward Proxy Heat modal on save).
     3. **`ai_date_epoch_day`:** Defaults to Today; triggers soft warning if `> 48h` after referenced heat.
   - **Detailed Mode:** Adds `ai_time_minutes`, Sire source (`Registered Semen` catalog vs. `Local Bull`), `semen_company`, `bull_name`, `bull_tag_number` (straw batch), `bull_breed`, `semen_type` (`CONVENTIONAL` | `SEX_SORTED`), `semen_quality`, `ai_technician`, `cost_paise` (`Long`), and `notes`.

2. **Inbreeding Hard Block & Auto-Ledger Link:**
   - **Inbreeding Guard (Category A):** If `selectedBullId != null && selectedBullId == animal.fatherId`, saving is **hard-blocked** with zero override.
   - **Atomic Financial Expense Link:** When `cost_paise > 0`, the `@Transaction` save atomically inserts a linked `is_auto_generated = true` Expense row in `financial_transactions` (`category = 'Breeding & Reproduction'`, `subcategory = 'AI Service'`, `amount_paise = cost_paise`) and stores `linked_transaction_id` on `ai_records`.

3. **36-Hour Split-Service Merge vs. Universal Auto-Fail Cascade:**
   When a `PENDING` AI (`ai_prev`) exists for `animal_id` at `ΔT = newEventTimestamp - ai_prev.timestamp`:
   - **`ΔT < 36h` (New AI only):** Treated as a **Split / Double Insemination** in the same breeding cycle. Links to the same `linked_heat_id`, updates latest service metadata without incrementing `consecutive_ai_failures`, and keeps `pd_test_result = 'PENDING'`.
   - **`ΔT >= 36h` (New AI or New Heat; or Heat return `>= 18d` Cow / `>= 20d` Buffalo):**
     - If `36h <= ΔT <= 17d`, surfaces a soft confirmation prompt (`"Previous AI was <18 days ago — mark previous AI failed and start new cycle?"`).
     - Upon confirmation (or automatically at `>= 18d` Cow / `>= 20d` Buffalo), executes an atomic `@Transaction`:
       1. Sets `ai_prev.pd_test_result = 'NEGATIVE'`, `ai_prev.is_successful = 0`, `ai_prev.pd_result_method = 'AUTO_FAILED_BY_RETURN'`.
       2. Increments `animals.consecutive_ai_failures += 1` and sets `repeat_breeder_flag = (consecutive_ai_failures >= 3 ? 1 : 0)`.
       3. Keeps `production_status` as `OPEN`.
       4. Clears `PD_TEST_DUE` alerts tied to `ai_prev`.
     - **Alert 10 (Repeat Breeder):** Triggered whenever `consecutive_ai_failures >= 3`.

### 3.3 48-Hour Backward Proxy Heat Linking
On AI save, before committing `ai_records`, `domain/` checks `heat_records` for `animal_id` within `[aiTimestamp - 48h, aiTimestamp]`:
- If a heat exists, links `ai_records.linked_heat_id` and `heat_records.linked_ai_id` automatically.
- If **no** heat exists within `48h`, presents a 3-choice modal:
  1. **`[Auto-Create Proxy Heat]` (Recommended):** Atomically computes `proxyTimestamp = AI_Timestamp - 12h`, clamping backward to `19:00` on `D-1` if outside `07:00–19:00` (never forward past `AI_Timestamp`). If a non-deleted `heat_records` row already exists on that `heat_date_epoch_day`, links to it instead of inserting a duplicate; otherwise inserts `heat_records` with `is_auto_generated = 1`, `entry_method = 'AUTO_FROM_AI'`, `intensity = 'MODERATE'`, `generated_from_ai_id = ai_id`, `user_confirmed = 0`. Displays a blue `🤖 Auto` badge on Timeline/Lists (farmer can tap `[Verify]` to set `user_confirmed = 1` → `✓ Verified`). Included in **WMA Cycle Predictor** (`weight = 1.0`), **excluded** from **Heat Detection Rate % KPI**.
  2. **`[Skip / Save AI Only]`:** Saves `ai_records` with `heat_record_missing = 1` and renders `⚠️ No heat record` badge.
  3. **`[Manual Heat Entry]`:** Opens Heat form pre-filled with `animal_id` and `AI_Date - 1d` before returning to commit AI.

### 3.4 Pregnancy Diagnosis (PD) Ledger, High-Risk Monitoring & Breeding KPIs
1. **Temporal Validation Windows (Post-AI `daysPostAi = testDate - aiDate`):**
   - `< 21d`: **Category A Hard Block** (biologically unreliable; zero override).
   - `21–59d`: **Category B Yellow Early Warning** (requires mandatory `<= 200`-char `override_reason` + checkbox, `has_date_override = true`).
   - `60–90d`: **Optimal Green Window**. **Alert 2 (PD Test Due)** fires at `75d` (`YELLOW` `75–79d` → `ORANGE` `80–84d` → `RED` `85+d`).
   - `> 100–120d`: **Orange Late Warning** (still permitted; prompts verification of missed calving/loss).

2. **PD Outcome Handlers (`pregnancy_tests` + `ai_records` + `production_status`):**
   | Outcome | Atomic State Mutations & Scheduling |
   |---|---|
   | **`PREGNANT`** | Sets `ai_records.pd_test_result = 'POSITIVE'`, `is_successful = 1`; `animals.conception_date_epoch_day = ai_date_epoch_day`, `expected_calving_date_epoch_day = ai_date + 280d` (Cow) / `+310d` (Buffalo, editable by vet), `consecutive_ai_failures = 0`, `repeat_breeder_flag = 0`. Deactivates `OPEN` (and `BARREN` if set), activates `PREGNANT`. Schedules **Alert 3 (Calving Expected)** at `ECD - 5..7d` and **3-Phase Dry-Off** target (`dry_date_epoch_day = ECD - 75d` Cow / `-90d` Buffalo). Creates Expense row if `cost_paise > 0`. |
   | **`NOT_PREGNANT`** | Sets `ai_records.pd_test_result = 'NEGATIVE'`, `is_successful = 0`; increments `animals.consecutive_ai_failures += 1`, updates `repeat_breeder_flag`; ensures `OPEN` is active (`PREGNANT` off); clears `conception_date` / `expected_calving_date`; reactivates Heat Expected alert. |
   | **`INCONCLUSIVE`** | Keeps `ai_records.pd_test_result = 'PENDING'`; snoozes Alert 2 for `7–15d` (`pd_test_scheduled_epoch_day = testDate + snoozeDays`) with retest reminder. |

3. **High-Risk Pregnancy Monitoring & Breeding KPI Formulas:**
   - **High-Risk Watchlist (`Close-Up Maternity`):** Surfaces pregnant animals at `ECD - 21d`, animals with `lifetime_pregnancy_loss_count >= 1`, or `prolapse_type` history (`PRE_PARTUM` / `POST_PARTUM` / `RECURRENT` metadata).
   - **Deterministic Breeding KPIs (Tab 3 Hub, computed in `domain/`):**
     - **Conception Rate (%):** $\frac{\text{Positive PDs}}{\text{Total Confirmed PDs (Positive + Negative)}} \times 100$ (excludes `PENDING` / `INCONCLUSIVE`).
     - **Services Per Conception (SPC):** $\frac{\text{Total Non-Split AI Cycles Leading to Pregnancy}}{\text{Confirmed Conceptions}}$ (split AIs `<36h` count as `1` service).
     - **Inter-Calving Period (ICP):** Mean `(calving_date[n] - calving_date[n-1])` in days across animals with `>= 2` calvings.
     - **Heat Detection Rate (%):** $\frac{\text{Manual / Confirmed Heats (`is_auto_generated == 0`)}}{\text{Expected Heat Cycles in Period}} \times 100$ (auto-proxy heats excluded).

---

## Section 4: Calving, Gestation Bounds, Twins, Stillbirth/Abortion Matrix, Atomic Newborn Calf Creation & Neonatal Care Alert Chain

### 4.1 Calving Event Recording & Gestation Validation
All calving validations, gestation bounds, inter-calving checks, and outcome state transitions execute deterministically in pure Kotlin inside `domain/` against UTC `server_normalized_at` (`todayEpochDay`).

1. **Species Gestation Constants & Temporal Guards:**
   - | Species | Standard Gestation | Strict Calving Window | Allowed Linked-AI Calving Range | Abortion / Pregnancy Loss |
     |---|---|---|---|---|
     | **Cow (`Species.CATTLE`)** | `280d` | `260–300d` | `250–320d` (Category B confirmation outside `260–300d`) | `< 250d` (zero `CalvingRecord`) |
     | **Buffalo (`Species.BUFFALO`)** | `310d` | `290–330d` | `270–350d` (Category B confirmation outside `290–330d`) | `< 270d` (zero `CalvingRecord`) |
   - **Future Date Block (Category A):** `calving_date_epoch_day > todayEpochDay` is hard-blocked.
   - **Inter-Calving Interval Guard:** `calving_date - mother.last_calving_date < 240d` is blocked/flagged as biologically invalid.
   - **Abortion / Premature Confirmation:** Any event `< 260d` (`Cow`) or `< 290d` (`Buffalo`) triggers confirmation: `250–259d` Cow / `270–289d` Buffalo routes to premature live birth or stillbirth; `< 250d` Cow / `< 270d` Buffalo routes strictly to Abortion / Pregnancy Loss (zero `CalvingRecord`, zero lactation increment).

2. **Category D Missing-Prerequisite Backfill:**
   - If the mother has no linked `PREGNANT` PD or prior AI within the valid window:
     - **`[Create Pregnancy Record]` (Placeholder Backfill):** Atomically inserts a placeholder `ai_records` row (`ai_date = calving_date - 280d` Cow / `- 310d` Buffalo, `is_placeholder = 1`) and a Positive `pregnancy_tests` row flagged `"Implicit Pregnancy via Calving"`, then links them to `calving_records`.
     - **`[Continue Without Link]`:** Saves `calving_records` with `orphaned = 1`.
     - **`[Cancel]`:** Aborts save.
   - During the `7-day` Purchased Grace Period (`acquisition_type == 'PURCHASED'` and `!is_grandfathered`), prerequisite prompts are relaxed without blocking.

3. **Clinical Delivery Ease, Calving Type & Obstetric Complications:**
   - **`calving_ease_level` (`1–5`):** `1` Very Easy, `2` Easy, `3` Moderate, `4` Difficult, `5` Very Difficult.
   - **`calving_type`:**
     - `NORMAL`
     - `ASSISTED` → reveals assistance type & performer fields.
     - `C_SECTION` → reveals required reason, surgery date/time, vet name, vet cost, and recovery status.
   - **Complications Checklist (`complications_json`):** `None`, `Prolonged labor (>12h)`, `Breech presentation`, `Dead calf`, `Retained placenta`, `Uterine tear`, `Hemorrhage`, `Uterine prolapse`, `Milk fever`, `Other` (plus `<=300`-char description):
     - **Retained Placenta (`placenta_expelled = 0` / `placenta_retained = 1`):** Schedules a `12-hour` `"Check Placenta"` alert, flags `>12h` retention as Delayed requiring treatment, and schedules a non-dismissible Red **Alert 17** at `18 hours` post-event for stillbirths/losses `>=90d` gestation (auto-cleared only when `placenta_resolved_epoch_day` is populated).
     - **Uterine Prolapse:** Forces `veterinarian_involved = 1`, sets `mother_health_post_calving` (`POOR` or `CRITICAL`), triggers a full-screen Red veterinary emergency warning if pre-calving/loss, and escalates un-updated `POOR`/`CRITICAL` records after `24h` to a non-dismissible Red alert repeating every `12h`.

4. **Auto-Ledger Link:**
   - If `cost_paise > 0`, the `@Transaction` save atomically inserts an `is_auto_generated = 1` Expense row in `financial_transactions` (`Breeding & Reproduction > Calving`) linked to `calving_id` and `mother_id`, storing `linked_transaction_id` on `calving_records`.

### 4.2 Twin Births & Gestational Outcome Matrix
1. **Twin Birth Workflow (`number_of_calves = 'TWIN'`):**
   - UI duplicates the Calf section for **Calf 1** and **Calf 2** (independent `gender`, `status_at_birth`, `birth_weight_grams`, `calf_name`, and optional `calf_tag_number`).
   - Enforces `Calf1.Tag != Calf2.Tag` whenever both tags are provided (Category A).
   - Atomically writes two `calf_details` rows (`calf_number = 1, 2`) and two `animals` records. Any twin with `status_at_birth IN ['STILLBORN', 'DIED_SHORTLY_AFTER']` is immediately set to `status = 'ARCHIVED'` (`exit_reason = 'DECEASED'`) with zero neonatal alerts.
   - Increments mother's `lactation_number` and `total_calvings` by `1` (offspring count increases by `+2`).

2. **Gestational Outcome Matrix:**
   | Outcome | Gestation Bounds | `calving_records` & Calf Row | `Heifer -> Adult` & `lactation_number` | Maternal Stage & Special Actions |
   |---|---|---|---|---|
   | **Premature Live Birth** | Cow `250–259d` / Buffalo `270–289d` | Creates `calving_records` + active `CALF` `animals` row(s) | Upgrades `Heifer -> Adult`; `lactation_number += 1`, `total_calvings += 1` | Activates `RECENTLY_CALVED` (`7d`) + `MILKING`; triggers `72h` metabolic watch + neonatal ICU/colostrum alerts. |
   | **Full-Term Stillbirth (No Prolapse)** | Cow `>=260d` / Buffalo `>=290d` | Creates `calving_records`; skips active calf (or marks calf `DECEASED`) | Upgrades `Heifer -> Adult`; `lactation_number += 1`, `total_calvings += 1` | Prompts `"Is [Animal] producing milk despite the loss?"`: `Yes` → `MILKING` (`lactation_type = 'POST_LOSS'`), `No` → `OPEN`; prompts logging Days 1–4 colostrum as `waste_reason = 'colostrum_no_calf'`. |
   | **Stillbirth + Prolapse** | `STILLBORN`/`DIED_SHORTLY_AFTER` + `Uterine prolapse` | Creates `calving_records` with `skip_lactation_increment = 1` | **Hard-blocks** `lactation_number` increment & `Heifer -> Adult` upgrade if nulliparous | Prompts post-loss milking / colostrum waste; triggers Red uterine prolapse emergency check. |
   | **Early / Mid / Late Abortion** | `< 250d` Cow / `< 270d` Buffalo (`EED 1–45d`, `Early 46–90d`, `Mid 91–180d`, `Late 181–249d`/`269d`) | **No** `calving_records` or calf row | **Blocks** `Heifer -> Adult` and `lactation_number` increment | `PREGNANT -> OPEN`; if `DRY`, sets `Dry_And_Open` with `dry_ended_early = 1`, `dry_ended_early_reason = 'PREGNANCY_LOSS'`, cancels Phase 1–3 Dry & Calving alerts, sets `earliest_rebreed_date = loss_date + 45d` (Cow) / `+60d` (Buffalo). |

### 4.3 Atomic Newborn Calf Creation & Orphan/Lineage Protection
1. **Atomic Newborn Creation (`@Transaction`):**
   - When `"Add calf to herd"` is enabled (default checked) for live births, the same Room `@Transaction` inserts into `animals`:
     - `animal_id`: 20-char base62 UUID; `farmer_id` inherited from mother.
     - `status = 'ACTIVE'`, `age_group = 'CALF'`, `dob_epoch_day = calving_date_epoch_day`, `age_estimator_mode = 'ACTUAL'` (`dob_source = 'ACTUAL'`), `acquisition_type = 'BORN'`, `purchase_date_epoch_day = null`.
     - `species = mother.species`, `breed = mother.breed` (or `'Crossbreed'` if sire breed differs), `mother_id = mother.animal_id`, `father_id` resolved from linked Positive `ai_records` (external sire name/straw batch stored in `notes`).
     - `name`: user-entered or auto-generated `"[MotherName]-C[Lactation#]"`.
     - `tag_number`: optional (`NULL` if omitted; validated globally unique if entered).
     - `shed_id` / group assignment (`'Calf Group'`), `birth_weight_grams` stored on `calf_details`.
2. **Orphan & Immutability Locks (Category F):**
   - Deleting a `calving_records` row is **hard-blocked** while **any** linked `calf_animal_id` (across `calving_records.calf_animal_id` and all `calf_details.calf_animal_id` rows for twins) exists in `animals`.
   - Once a `calving_records` row links to a pregnancy, the associated `ai_records` and `pregnancy_tests` rows are **permanently locked to `POSITIVE`** (only `notes` edits permitted).

### 4.4 Post-Partum Maternal Reset & Neonatal Care Alert Chain
1. **Maternal Resets (on Qualifying Calving):**
   - Updates `lactation_number += 1` (unless `skip_lactation_increment == 1`), `total_calvings += 1`, `days_in_milk = 0`, `last_calving_date_epoch_day = calving_date`, `conception_date_epoch_day = null`, `expected_calving_date_epoch_day = null`, `dry_date_epoch_day = null`, `consecutive_ai_failures = 0`, `repeat_breeder_flag = 0`.
   - Clears `Calving Expected`, `Calving Overdue`, and Phase 1–3 Dry-Off alerts.
   - Activates `RECENTLY_CALVED` (auto-removed on Day 8 by `02:00 AM` `WorkManager`) + `MILKING` (unless `milking_override == 'NO'`), starts the `45–60d` VWP countdown (`OPEN` confirmed/active by Day 60), schedules Day `60` anestrus advisory and Day `90` **Post-Calving Breeding Pending** (Alert 5/11/13: `YELLOW` `90–180d` → `ORANGE` `181–365d` → `RED` `365+d`, non-dismissible, repeats every `30d`).

2. **Neonatal & Maternal Care Alerts:**
   - **Calf Colostrum Verification:** `<2h` optimal, `<6h` acceptable, `>6h` delayed; `colostrum_fed = 0` triggers immediate Red survival alert (escalates to Orange `12–24h` post-calving if unconfirmed).
   - **Calf Umbilical / Navel Check:** Fires at `T + 1 day` (`24h` post-birth).
   - **Calf 7-Dose Intensive Deworming:** Fixed schedule at Days `15, 30, 60, 90, 120, 150, 180` (`30d` non-dismissible schedule before transitioning to `90d` adult deworming at 6 months).
   - **Cow-Calf-Only Dehorning (`CONSTRAINTS.md` §4.2 Hard Cap Reconciliation):**
     - Per `CONSTRAINTS.md` §4.2 and `GLOSSARY.md` §2.2, dehorning execution in `domain/` and UI is **strictly Cattle-only and strictly `< 30` days (`ageDays < 30`)** — Buffalo calves and any calf `>= 30d` are hard-blocked (`DehorningEligibility.UNKNOWN_REQUIRES_DOB` when `dob_epoch_day == null`).
     - Accordingly, the Cow-calf dehorning alert fires at **Day `14`** (`YELLOW` `14–20d` → `ORANGE` `21–27d` → `RED` `28–29d`, non-dismissible for female cow calves) and **hard-expires/blocks at Day `30`** (superseding the broader `28–150d` discovery window unless `CONSTRAINTS.md` §4.2 is explicitly amended).
   - **Dam Fresh-Cow & Uterine Audits:** Milk Fever / Fresh Cow Watch (`T + 3d`, Days `0–21`) and Post-Partum Uterine Health Audit (Days `21–30`).

---

## Section 5: Biological Validation Matrix Categories A–F, Retroactive Edit Cascades, Financial Auto-Ledger Links & `02:00 AM` Nightly WorkManager Audit

### 5.1 Four-Layer Validation Architecture & Categories A–F
1. **Four-Layer Validation Pipeline:**
   - **Layer 1 (Jetpack Compose Immediate UI Validation):** Field-level `ON_BLUR` and `ON_SUBMIT` checks (required fields, character caps, numeric bounds, species/sex picker filtering).
   - **Layer 2 (Pre-Save Cross-Record Domain Validation):** Pure Kotlin `domain/` validators querying Room SQLite via repository read snapshots against `EffectiveUtcClock` (`max(lastKnownServerNormalizedAt, anchorUtcMs + elapsedRealtimeDelta)`) to prevent offline backward device-clock tampering.
   - **Layer 3 (Post-Save Atomic Room `@Transaction`):** Commits primary record + `animals` denormalized counters + `production_status` transitions + linked `financial_transactions` + alert queue updates atomically.
   - **Layer 4 (`02:00 AM` Nightly `WorkManager` Audit):** Runs lifecycle promotions, ratchet flags, 8-category integrity scans, and 24-month cold archival.

2. **Category A — Biological Impossibilities (Hard Block, Zero Override):**
   1. **Gender Restrictions:** `Sex.MALE` (`Bull`, `Young Bull`, male `Calf`) hard-blocked from `heat_records`, `ai_records`, `pregnancy_tests`, `calving_records`, and `production_records`; only `Sex.MALE` animals selectable as Sires.
   2. **Species & Breed Lock:** Selected breed must match `animals.species`; gestation (`280d` Cow vs. `310d` Buffalo) and dry-off targets (`75d` Cow vs. `90d` Buffalo) are strictly species-bound.
   3. **Minimum Age Guards (`EffectiveUtcClock` integer `ageDays`):** Breeding (`Heat`/`AI`) hard-blocked `< 450d` (`15m`); Calving hard-blocked `< 450d` (`15m`); Milk production logging hard-blocked `< 730d` (`24m`).
   4. **Gestation & Loss Chronology Bounds:** Linked-AI `CalvingRecord` allowed within `250–320d` Cow / `270–350d` Buffalo (requiring Category B confirmation outside `260–300d` Cow / `290–330d` Buffalo); `< 250d` Cow / `< 270d` Buffalo routed strictly to Abortion / Pregnancy Loss (zero `CalvingRecord`, zero lactation increment); Pregnancy Loss hard-blocked if `(loss_date_utc - ai_date_utc) < 0`; PD hard-blocked `< 21 days` post-AI.
   5. **Production Stage Mutual Exclusivity:** Blocks concurrent active `MILKING + DRY`, `PREGNANT + OPEN`, `PREGNANT + BARREN`, and `OPEN + BARREN`.
   6. **Inbreeding Guard:** Hard-blocked if `Selected_Sire_ID == Animal.Sire_ID` (`"Inbreeding Risk: You cannot breed a daughter to her own father"`).
   7. **Post-Death / Exit Lockout:** `DECEASED` or `SOLD` (`status = 'ARCHIVED'`) animals hard-blocked from new Heat, AI, PD, Calving, Health, or Milk entries dated after `exit_date_epoch_day`.
   8. **Future Historical Event Dates:** `heat_date`, `ai_date`, `test_date`, `calving_date`, and completed `financial_transactions` hard-blocked if `> Today` (`server_normalized_at` UTC); calculated future target dates (`expected_calving_date`, `pd_test_scheduled`, `next_due_date`) are allowed.
   9. **Exact Duplicates:** Enforced per Category E.

3. **Category B — Date Logic Errors (Soft Warning + Mandatory `override_reason` `<= 200` chars + Confirmation Checkbox, saved with `has_date_override = true`):**
   - Event date (`heat_date`, `ai_date`, `vaccination_date`) earlier than `animals.date_of_entry_epoch_day` or `dob_epoch_day` (for backfill/purchased animals).
   - Heat logged `> 7 days` in the past, short cycle `< 14d`/`< 18d`, or long interval `> 35d`.
   - AI logged `< 6h` or `> 24–48h` post-heat, referencing heat `> 7 days` old, logged `< 45 days` post-calving VWP, or logged during night hours (`19:00–07:00`).
   - PD logged `< 45–60 days` post-AI (early false-negative risk) or `> 100–120 days` post-AI (significantly overdue).
   - Calving outside `±15 days` of `expected_calving_date` (or `< 250d` Cow / `< 280d` Buffalo without abortion/premature confirmation).
   - Re-breeding (`Heat`/`AI`) before `animals.earliest_rebreed_date_epoch_day` (`loss_date + 45d` Cow / `+ 60d` Buffalo) after mid/late-term pregnancy loss.

4. **Category C — Status Conflicts (Two-Step Auto-Correct Prompt):**
   - **Step 1 Dialog:** `[Cancel]`, `[Yes, Update Status]`, `[No, Keep Current Status]`.
   - **Step 2 (if keeping current status):** Requires mandatory `<= 200`-char explanation; sets `status_override = true` and logs an entry to `data_integrity_log`.
   - **Covered Conflicts:** Heat/AI on `PREGNANT` (offers switch to `OPEN` or flags suspected abortion if a Positive PD exists), Heat/AI on `BARREN` (offers switch to `OPEN`), and `36h` split-service merge (`< 36h`) vs. `>= 36h` (`18+d` Cow / `20+d` Buffalo) universal auto-fail cascade of prior Pending AI (`36h–17d` prompts confirmation before cascading).

5. **Category D — Missing Prerequisites & 7-Day Purchased Grace Period:**
   - **Missing Prerequisites:**
     - AI without prior `48h` Heat → `[Auto-Create Proxy Heat]` (`AI_Date - 12h`), `[Skip / Save AI Only]` (`heat_record_missing = 1`), `[Manual Heat Entry]`.
     - PD without Pending AI → `[Create Placeholder AI]` or `[Save as Orphaned]`.
     - Calving without Positive PD/AI → `[Create Placeholder AI Now]` (`calving_date - 280d/310d`) or `[Skip & Continue]` (`orphaned = 1`).
   - **7-Day Purchased Grace Period (`Days 0–7`, `<= 168h` from `date_of_entry` for `acquisition_type = 'PURCHASED'`):**
     - Relaxes Category B (date sequence) and Category D (prerequisites) during Days `0–7`.
     - **Day 5:** Fires reminder notification to complete baseline history.
     - **Day 8 (`02:00 AM` `WorkManager`):** Expires grace period and ratchets incomplete/placeholder records to `is_grandfathered = 1` (non-blocking for new daily events, excluded from nightly Missing Prerequisite flags & Breeding Efficiency KPIs, but revokes leniency if the grandfathered record is later opened for edit).

6. **Category E — Duplicate Prevention:**
   - **Exact Hard Blocks (SQLite Partial Unique Indexes + `domain/`):** `(farmer_id, animal_id, heat_date_epoch_day)`, `(farmer_id, animal_id, ai_date_epoch_day)`, and duplicate `dehorning_records` per `animal_id` (Slice 3 forward-hook).
   - **Fuzzy Soft Warnings (`[Cancel]` / `[Yes, Add New Record]`):** Same `animal_id + record_type` within `24–48h` (including `< 36h` double-AI confirmation), duplicate `pregnancy_tests` for the same `ai_id` (`[View Previous Test]`, `[Edit Previous Test]`, `[Add New Test Anyway]`), and duplicate `calving_records` for the same `mother_id` within `6 months` (`180d`).

### 5.2 Category F: Retroactive Edit Cascades, Locks, Financial Links & 24-Hour Undo
1. **Immutable & Locked Fields:**
   - `animal_id` and `species`: permanently immutable.
   - `sex` (`gender`) and `dob_epoch_day`: locked once breeding, milking, or calving records exist.
   - `tag_number`: semi-locked post-creation (changes require **Replace Tag** workflow moving old tag to `previous_tags_json`).
   - `ai_records` and `pregnancy_tests` linked to a `calving_records` row: permanently locked to `POSITIVE` (only `notes` edits permitted; deletion hard-blocked).

2. **Pre-Edit Cascade Impact Dialog & Cascade Planners:**
   - Editing a date or outcome with downstream dependents presents `"Edit Will Affect X Dependent Records"` with `[Cancel Edit]`, `[Update & Flag Conflicts]` (Yellow), and `[Update & Auto-Fix]` (Green):
     - **Safe Cascades:** Editing `calving_date` shifts linked calf `dob_epoch_day`, `mother.last_calving_date_epoch_day`, `days_in_milk`, and neonatal/post-partum alerts; editing `ai_date` shifts `pd_test_scheduled_epoch_day` (`+75d`) and `expected_calving_date_epoch_day` (`+280d`/`+310d`).
     - **Unsafe Cascades:** Date shifts invalidating downstream constraints (e.g., shifting calf `dob_epoch_day` so an existing Slice 3 `dehorning_records` forward-hook falls outside `0–29d` per `CONSTRAINTS.md` §4.2, or `calving_date < ai_date`) flag affected child records in `data_integrity_log` (`Settings > Data Health > Flagged Records`).
     - **PD `POSITIVE → NEGATIVE` Flip:** Explicit confirmation dialog reverting `PREGNANT → OPEN`, setting `ai_records.is_successful = 0`, incrementing `consecutive_ai_failures`, and cancelling queued Calving Expected & Phase 1–3 Dry-Off alerts.

3. **24-Hour Edit Undo & Financial Auto-Ledger Locks:**
   - **24-Hour Edit Undo:** Stores prior field snapshot in `edit_history` metadata for `24h` post-edit for one-tap rollback (distinct from `8–10s` Snackbar Undo + `30d` soft-delete trash).
   - **Financial Auto-Ledger Locks (`is_auto_generated = 1`):** `amount_paise`, `transaction_date`, and `category` are read-only inside the Finance module and direct deletion in Finance is hard-blocked. Editing `cost_paise` or event date on AI/PD/Calving atomically updates the linked `financial_transactions` row; deleting AI/PD/Calving prompts confirmation and atomically soft-deletes the linked expense.

### 5.3 `02:00 AM` Nightly WorkManager Lifecycle & 8-Category Integrity Audit
Runs daily at `02:00 AM` local time (and on app launch if `> 24h` since last run), chunking catch-up persistence into `50`-row transactions with `yield()` between chunks to protect `< 10ms` foreground barn writes:
1. **Daily Life Clock Promotions:** Updates persisted `animals.age_group` (`CALF → WEANER → HEIFER / YOUNG_BULL → BULL`), fires `48m` nulliparous Heifer `"Low Fertility"` advisory, and logs transitions to `farm_activities`.
2. **Scheduled Lifecycle & Watchlist Transitions:** Expires `RECENTLY_CALVED` on Day 8; promotes Day-60 VWP females to `OPEN` and queues Day-90 Breeding Pending alerts; ratchets Day-8 purchased animals to `is_grandfathered = 1`; and runs `365d` / `730d` Barren watchlist scans.
3. **8-Category `data_integrity_log` Scan:**
   1. Orphaned records (excluding `is_grandfathered = 1` from missing-prerequisite flags).
   2. UTC (`server_normalized_at`) date conflicts.
   3. Status inconsistencies (e.g., mutual-exclusion violations or stale `PREGNANT` states).
   4. Missing expected records (`AI > 85d` without PD; `PREGNANT > 320d` Cow / `> 350d` Buffalo without calving).
   5. Broken Dam/Sire links & sync duplicates.
   6. Incomplete Quick-Entry stats (without mutating `updated_at`).
   7. `deletion_metadata` soft-delete tree consistency check & `> 30d` hard purge.
   8. Self-healing recalculation of stale denormalized summary counters on `animals`.
4. **24-Month (`730d`) Cold Archive Migration:** Moves operational breeding records older than `730d` to cold archive storage while **exempting** `animals` master rows, referenced Dams/Sires, and `financial_transactions`.

---

## Section 6: Barn UI/UX Contracts, Breeding Forms, Tab 3 Hub, Animal Profile Card 5, Breeding Alerts & `gu-IN`/`hi-IN`/`en-IN` Localization

### 6.1 Barn Ergonomics, Edge-to-Edge & Theme Contracts (`targetSdk = 36`)
All Slice 2 screens follow the 4-step **Mandatory UI/UX Skill Execution Protocol** (`CONSTRAINTS.md` §6, `.interface-design/system.md` §4):
- **Touch Targets & Thumb Reach:** `60.dp` minimum interactive height/width on all buttons, selectors, and chips; `72.dp` height on primary Save/Confirm CTAs placed in the bottom-40% dominant thumb reach zone; `64.dp` large FAB with `>= 16.dp` clearance above `BarnBottomNavBar` (`navigationBarsPadding()`).
- **Edge-to-Edge & Insets (`targetSdk = 36`):** `enableEdgeToEdge()` synced to active theme; solid `#FFFFFF` / `#000000` bar surfaces extended behind system bars with `statusBarsPadding()`, `navigationBarsPadding()`, and `imePadding()` on forms.
- **Themes (`0.dp` Elevation / Zero Drop Shadows):**
  - **7:1 Sunlight Flat:** `#FFFFFF` canvas, `#F8FAFC` / `#F9FAFB` card fills, `#111827` / `#374151` text, `2.dp` solid structural borders, `#111827` primary `72.dp` Save/Confirm CTA (`contentColor = #FFFFFF` bold + `✓` icon, `>= 17:1` contrast; `#2563EB` reserved strictly for borders, focus rings, or non-text accent bars), and solid inverted selected chips (`#111827` fill + `#FFFFFF` bold text + `✓` icon).
  - **4:00 AM Night Vision Dark:** `#000000` OLED black canvas, `#1A0505` cards, `#FCA5A5` red text, `#F59E0B` amber primary CTA (`contentColor = #000000` bold), `2.dp` `#7F1D1D` borders, and `#1A0505` / `#7F1D1D` / `#F59E0B` / `#FCA5A5` status accents for Optimal AI Window banners, PD window banners, and alert cards (zero `#E3F2FD` blue or `#22C55E` green light).
- **Indic Typography & Wrapping:** `1.45–1.6x` (`1.5x`) line-height, `+30%` horizontal label buffer, zero `...` truncation on animal names/tags, and wrapping `FlowRow` (`8.dp` spacing, `minHeight = 60.dp`) for all multi-option chip groups.
- **Draft Auto-Save (`form_drafts`):** `30s` periodic / `1,000ms` debounce auto-save + `withContext(NonCancellable)` flush on `ON_STOP` / `onCleared()` (`7d` TTL) for Heat, AI, PD, and Calving forms.

### 6.2 Slice 2 Screen & Form Contracts (with Stable Compose Test Tags)
1. **Heat Observation Form (`HeatFormScreen` — `HEAT_FORM_*`):**
   - **Quick Mode (3 fields):**
     1. Searchable Active Female bottom sheet (`HEAT_FORM_ANIMAL_PICKER`, `>= 450d` / `15m` non-pregnant, sorted descending by `Days Open` with a Red `#DC2626` badge at `121+d`).
     2. `heat_date` (`HEAT_FORM_DATE_FIELD`) defaulting to Today with `FlowRow` chips `[Today]`, `[Yesterday]`, `[2 Days Ago]` (`HEAT_FORM_DATE_CHIPS`).
     3. Optional `intensity` `FlowRow` (`HEAT_FORM_INTENSITY_CHIPS`, default `NOT_SPECIFIED`: `STRONG`, `VERY_STRONG`, `MODERATE`, `WEAK`, `SILENT`).
   - **Detailed Mode (`HEAT_FORM_MODE_TOGGLE`):** Adds `heat_time` / period presets (`MORNING`, `AFTERNOON`, `EVENING`, `NIGHT`), multi-select symptom checklist (`HEAT_FORM_SYMPTOMS` with `Standing Heat + Mucus` → `STRONG` auto-escalation), and `notes` (`HEAT_FORM_NOTES`, max `500` chars).
   - **Live Prediction & Optimal AI Window Cards:** Cycle Regularity badge (`Regular` Green / `Slightly Irregular` Yellow / `Irregular` Red), WMA Next Heat forecast (`±2–3d`, `±4d` Silent), and Traffic-Light Optimal AI Window card (`#E3F2FD` tint in Sunlight Flat vs. `#1A0505` + `#7F1D1D` border in Night Vision; Green `12–18h`/`6–18h`, Yellow `0–12h`/`18–24h`, Red `>24h` in Sunlight Flat vs. `#F59E0B`/`#FCA5A5` in Night Vision; night-aware `19:00–06:00` → `06:00–07:00 AM` shift).
   - **Primary CTA:** `72.dp` Save button (`HEAT_FORM_SAVE_BUTTON`).

2. **Artificial Insemination Form (`AiFormScreen` — `AI_FORM_*`):**
   - **Quick Mode (3 fields):** Female picker (`AI_FORM_ANIMAL_PICKER`, `>= 450d` / `15m` non-pregnant, `<45d` VWP warning banner), `heat_date` reference (`AI_FORM_HEAT_REF`), `ai_date` (`AI_FORM_DATE_FIELD`, `>48h` warning).
   - **Detailed Mode (`AI_FORM_MODE_TOGGLE`):** Adds `ai_time` (`19:00–07:00` night soft warning), Registered Semen catalog vs. Local Bull radio toggle (`AI_FORM_SIRE_TYPE`), `semen_company`, `bull_name`, `bull_tag_number` / straw batch, `bull_breed`, `semen_type` (`CONVENTIONAL` vs. `SEX_SORTED`), `ai_technician`, and `cost_paise` (`AI_FORM_COST_FIELD`).
   - **Safety Banners & Modals:** Red Inbreeding Alert Banner (`AI_FORM_INBREEDING_BANNER` when `Selected_Sire_ID == Animal.Sire_ID`, disabling Save), 3-action `48h` Backward Proxy Heat modal (`AI_FORM_PROXY_HEAT_MODAL`: `[Auto-Create Proxy Heat]`, `[Skip / Save AI Only]`, `[Manual Heat Entry]`), and `<36h` split-service merge vs. `>=36h` (`36h–17d` soft confirm / `18+d` Cow / `20+d` Buffalo) auto-fail confirmation dialog (`AI_FORM_AUTO_FAIL_DIALOG`).
   - **Primary CTA:** `72.dp` Save button (`AI_FORM_SAVE_BUTTON`).

3. **Pregnancy Diagnosis Form (`PdFormScreen` — `PD_FORM_*`):**
   - Searchable Female dropdown (`PD_FORM_ANIMAL_PICKER`, prioritizing `60–100d` post-AI), Linked AI dropdown (`PD_FORM_LINKED_AI`: `"AI on [Date] - Bull: [Name] - [X] days ago"` or placeholder option), `test_date` (`PD_FORM_DATE_FIELD`), read-only `days_post_ai` chip (`PD_FORM_DAYS_POST_AI`).
   - **Temporal Window Banner (`PD_FORM_WINDOW_BANNER`):** `<21d` Red hard block, `21–44d` / `<60d` Yellow early warning, `60–90d` Green optimal, `>100–120d` Orange late warning.
   - **Outcome Radio Cards (`PD_FORM_RESULT_CHIPS`):** `PREGNANT` (reveals vet-editable `expected_calving_date` `+280d`/`+310d` + read-only `dry_date` `ECD - 75d`/`- 90d`), `NOT_PREGNANT`, `INCONCLUSIVE` (`7–15d` snooze).
   - `veterinarian`, `cost_paise`, `notes`, and `72.dp` Save CTA (`PD_FORM_SAVE_BUTTON`).

4. **Calving Delivery Form (`CalvingFormScreen` — `CALVING_FORM_*`):**
   - Mother selector (`CALVING_FORM_MOTHER_PICKER`, Pregnant females sorted by due/overdue), `calving_date` & `calving_time`, `calving_type` (`CALVING_FORM_TYPE_CHIPS`: `NORMAL` / `ASSISTED` / `C_SECTION` conditional fields), `1–5` Delivery Ease selector (`CALVING_FORM_EASE_CHIPS`), Obstetric Complications multi-select (`CALVING_FORM_COMPLICATIONS`).
   - `SINGLE` vs. `TWIN` toggle (`CALVING_FORM_CALF_COUNT`: duplicates Calf 1 & Calf 2 sections with `Calf1.Tag != Calf2.Tag`), `colostrum_fed` (`<2h` / `<6h` / `>6h` / `No`), `placenta_expelled` (`Yes` / `No` / `Partial`), `mother_health_post_calving`, `veterinarian_involved`, `cost_paise`, `photos` (max 5), `notes`, and `72.dp` Save CTA (`CALVING_FORM_SAVE_BUTTON`).

5. **Tab 3 Breeding & Health Hub (`સંવર્ધન/આરોગ્ય` — `BREEDING_HUB_*`) & Animal Profile Card 5:**
   - **KPI Metric Grid (`ui-ux-pro-max`):** `2×2` tiles (`28.sp–32.sp` bold `Roboto Mono` `tabular-nums` + `13.sp–14.sp` bold labels + `4.dp` semantic accent bars): `Conception Rate %` (`BREEDING_HUB_KPI_CR`), `Services Per Conception` (`BREEDING_HUB_KPI_SPC`), `Inter-Calving Period` (`BREEDING_HUB_KPI_ICP`), and `Heat Detection Rate %` (`BREEDING_HUB_KPI_HDR`).
   - **Barren & Problem Animals Watchlist (`BREEDING_HUB_WATCHLIST`):** Lists `365d` no-AI, `730d` no-pregnancy, and `3+` failed-AI females with `[Mark as Barren]` modal (`BREEDING_HUB_MARK_BARREN_BUTTON`, mandatory `barren_reason`).
   - **Animal Profile Card 5 (`Reproductive & Breeding Timeline`):** Lactation-grouped vertical timeline (`🔥 Heat → 💉 AI → 🔬 PD → 🐄 Calving`) with Green/Red connectors, `🤖 Auto` / `✓ Verified` / `⚠️ No heat recorded` badges, and strict `Sex.MALE` exclusion banner.

### 6.3 Breeding Alerts (`1, 2, 3, 4, 5/11, 8/9/10`), Dry-Off Target & Localization (`gu-IN` / `hi-IN` / `en-IN`)
1. **Alert Progression & Auto-Clear Rules (Sorted by `AlertPrioritySorter`: `Red=0, Orange=1, Yellow=2`):**
   | Alert ID & Name | Trigger & Color Escalation | Repeat / Snooze / Dismiss | Auto-Clear Condition |
   |---|---|---|---|
   | **Alert 1: Heat Expected** | `predictedHeatDate - 2d` (`YELLOW` `#CA8A04`) → `Day 0` (`ORANGE` `#EA580C`) | Auto-shifts `+21d` (`+22d` Buffalo) at `T+5d` if missed | New Heat, AI, Positive PD, or `+3d` past due |
   | **Alert 2: PD Test Due** | `75d` post-AI (`YELLOW` `75–79d` → `ORANGE` `80–84d` → `RED` `85+d` pulsing dot) | Snoozable `7–15d` on `INCONCLUSIVE` PD | Saved `PREGNANT`/`NOT_PREGNANT` PD or `>=36h` auto-fail |
   | **Alert 3: Calving Expected** | `ECD - 5..7d` (`YELLOW`/`ORANGE` → `RED` if `> ECD`) | High-Risk Close-Up watchlist at `ECD - 21d` | Saved `CalvingRecord` or Pregnancy Loss |
   | **Alert 4: Dry-Off Due** | `Dry_Target_Date = ECD - 75d` (Cow) / `- 90d` (Buffalo) | Step-down advisory leading to `Dry_Target_Date` | Dry-Off recorded (`DRY` active) or Pregnancy Loss |
   | **Alert 5/11: Breeding Pending** | `Day 90` post-calving (`YELLOW` `90–180d` → `ORANGE` `181–365d` → `RED` `365+d`) | **Non-dismissible**; repeats every `30d` | Heat/AI logged or marked `BARREN` |
   | **Alert 8/9/10: Barren / Repeat Breeder** | Alert 8 `365d` no Heat/AI (`ORANGE`); Alert 9 `730d` no pregnancy (`RED`); Alert 10 `>=3` failed AIs (`RED`) | Persistent watchlist until resolved | Positive PD, Calving, or `[Mark as Barren]` |

2. **Canonical `BarnStrings` Keys (`gu-IN` / `hi-IN` / `en-IN`):**
   - Lifecycle & Stages: `STAGE_IN_HEAT` (`વેતરમાં` / `गर्मी में` / `In Heat`), `ACTION_AI` (`બીજદાન` / `कृत्रिम गर्भाधान` / `AI Service`), `ACTION_PD` (`ચેકઅપ` / `गर्भ जांच` / `Pregnancy Check`), `STAGE_PREGNANT` (`ગાભણ` / `गाभिन` / `Pregnant`), `STAGE_DRY` (`વસૂકી` / `सूखी` / `Dry`), `STAGE_OPEN` (`ખાલી` / `खुली` / `Open`), `STAGE_BARREN` (`બાંઝ` / `बांझ` / `Barren`), `STAGE_RECENTLY_CALVED` (`તાજેતરમાં વિયાયેલ` / `हाल ही में ब्याई` / `Recently Calved`).
   - Calving & Neonatal: `EVENT_CALVING` (`વિયાણ` / `ब्यांत` / `Calving`), `TERM_COLOSTRUM` (`ખીર` / `खीस` / `Colostrum`), `COMPLICATION_RETAINED_PLACENTA` (`જેર અટકવી` / `जेर रुकना` / `Retained Placenta`), `COMPLICATION_PROLAPSE` (`ગર્ભાશય બહાર આવવું` / `प्रोलेप्स` / `Uterine Prolapse`), `OUTCOME_STILLBIRTH` (`મરેલું બચ્ચું જન્મવું` / `मृत बच्चा जन्म` / `Stillbirth`), `OUTCOME_ABORTION` (`ગર્ભપાત` / `गर्भपात` / `Abortion`).
   - Age Groups: `AGE_CALF` (`વાછરડું` / `बछड़ा` / `Calf`), `AGE_WEANER` (`ઉછરતું` / `विनर` / `Weaner`), `AGE_HEIFER` (`વાછરડી` / `बछिया` / `Heifer`), `AGE_BULL` (`આખલો/બળદ` / `साँड़` / `Bull`).
   - KPI Titles, Dialogs & Category A–F Errors (all registered in `BarnStringKeys` for `gu-IN` / `hi-IN` / `en-IN` with zero raw enum keys): `KPI_CONCEPTION_RATE` (`ગર્ભધારણ દર %` / `गर्भधारण दर %` / `Conception Rate %`), `KPI_SPC` (`ગર્ભ દીઠ બીજદાન` / `प्रति गर्भ एआई` / `Services / Conception`), `KPI_ICP` (`બે વિયાણ વચ્ચેનો ગાળો` / `दो ब्यांत के बीच दिन` / `Inter-Calving Period`), `KPI_HDR` (`વેતર ઓળખ દર %` / `गर्मी पहचान दर %` / `Heat Detection %`), `BTN_MARK_BARREN` (`બાંઝ તરીકે નોંધો` / `बांझ चिह्नित करें` / `Mark as Barren`), `MODAL_PROXY_HEAT_TITLE` (`૪૮ કલાકમાં વેતર નોંધાયેલ નથી` / `48 घंटे में गर्मी दर्ज नहीं` / `No Heat Within 48h`), `MODAL_AUTO_FAIL_TITLE` (`અગાઉનું બીજદાન નિષ્ફળ ગણવું?` / `पिछला एआई असफल मानें?` / `Mark Previous AI Failed?`), `ERR_CAT_A_MALE_BLOCK` (`નર પશુ માટે આ ક્રિયા બંધ છે` / `नर पशु के लिए यह क्रिया बंद है` / `Blocked for Male animals`), `ERR_CAT_A_INBREEDING` (`સગા બાપ સાથે બીજદાન પ્રતિબંધિત છે` / `सगे पिता से गर्भाधान प्रतिबंधित है` / `Inbreeding blocked: Sire matches father`), `ERR_CAT_A_UNDERAGE_BREEDING` (`૧૫ મહિનાથી નાની ઉંમરે બીજદાન બંધ છે` / `15 माह से कम उम्र में गर्भाधान बंद है` / `Breeding blocked under 15 months (450d)`), `ERR_CAT_B_OVERRIDE_HINT` (`કારણ લખો (મહત્તમ ૨૦૦ અક્ષર)` / `कारण लिखें (अधिकतम 200 अक्षर)` / `Override reason (max 200 chars)`).

---

**Please approve Section 6** to conclude **Phase 1 (Slice 2 Design Spec)** and authorize **Phase 2 (Architecture & Plan)** (`superpowers:writing-plans` / `CONSTRAINTS.md` / `domain/` + Room `v4` implementation plan). Still zero code changes.




