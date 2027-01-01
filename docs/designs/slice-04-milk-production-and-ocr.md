# Dairy Sathi — MVP Slice 4 Spec: Milk Production, Sold-First Reverse Allocation, Cooperative Fat/SNF/CLR Payouts, Wood's Gamma Curves & Slip OCR/SMS Parsing

> **Status:** Phase 1 Discovery & Spec Drafting — **Section 1 Only** (Strict NO CODE)  
> **Baseline:** `master` @ `643b7ad` | **Room Schema:** `v5 -> v6` (`5.json` baseline)  
> **Package:** `com.vghost.dairysathiapp` | **Runtime:** Native Android (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, Kotlin + Jetpack Compose + Material 3 + Room WAL + WorkManager)

---

## Section 1: Scope, Layer Boundaries, Slice 3 Follow-Up Entry Items, Ratcheted Guardrails & Room `v5 -> v6` Schema Contracts

### 1.1 Scope & Out-of-Scope Boundaries
- **In Scope (Spec Sections 12 & 13):**
  - **Milk Production & Sold-First Reverse Allocation:** Individual/herd AM, Midday, and PM milking sessions (`total_ml`, `sold_ml`, `calf_ml`, `waste_ml`, derived `home_ml = total_ml - sold_ml - calf_ml - waste_ml`) in pure integer `Long` mL.
  - **Cooperative Fat/SNF/CLR & 15-Day Billing:** Cooperative rate cards (`coop_rate_cards`), Fat/SNF/CLR payout math in `Long` paise, and 15-day billing cycles (`coop_billing_cycles`) that atomically write `is_auto_generated = 1` `INCOME` ledger rows upon finalization.
  - **Wood's Gamma Lactation Curves & `>20%` Acute Milk Drop Alerts:** Pure Kotlin lactation curve modeling, 7-day rolling baseline comparison, and `milk_drop_alerts` linking directly into Slice 3's `mastitis_records.trigger_milk_drop_id`.
  - **Slip OCR & Zero-Permission Clipboard SMS Parsing:** CameraX + on-device ML Kit text recognition (`milk_ocr_imports`) and zero-permission clipboard SMS regex parsing (`sms_milk_imports`) with user-confirmed import into `production_records`.
  - **Slice 3 Phase 7 Entry Follow-Ups:** Folded into Slice 4 integration (`T08`):
    1. Replace `healthScore = 100` placeholder in `AnimalDetailScreen.kt` with live `AnimalEntity.healthScore` and `HealthRepository` timeline `Flow` bindings.
    2. Wire dedicated full-screen `NavHost` routes in `MainActivity.kt` for all 6 Tab 3 Health Hub quick-entry destinations (`Vaccination`, `Deworming`, `Dehorning`, `Clinical Treatment`, `4-Quarter Mastitis Matrix`, `NDDB EVP Guide`).
- **Out of Scope (Deferred to Slice 5+):**
  - Full 3-tier P&L, Cost-Per-Liter (CPL), and animal ROI financial ledger UI (Slice 4 only emits atomic `is_auto_generated` income rows when a `coop_billing_cycles` period is finalized).
  - Cloud sync transport (sync metadata columns are inherited for future-proofing only).

### 1.2 Layer Boundaries & Dimensional Discipline
- **`domain/` (`ZERO_ANDROID_IMPORTS`):** Pure Kotlin only. All milk allocation, Fat/SNF/CLR rate lookup, 15-day billing totals, Wood's Gamma curve math, acute drop detection, and SMS/OCR text regex parsing live here.
- **Dimensional Separation (`@dimensional-analysis`):**
  - Milk volumes: `Long` mL (`1 L = 1,000 mL`). Never mix `mL` and `L` in domain math.
  - Money: `Long` paise (`₹1 = 100 paise`). Never use `Double`/`Float` for currency.
  - Dates vs. Timestamps: `epochDay: Long` for session/billing dates; epoch-ms `Long` for `created_at` / `updated_at`.
- **`ui/` (`UI_FLAT_OK`):** Zero `.px(` or `.shadow(` calls; `>=60.dp` touch targets; `100%` `BarnStrings` routing (`gu-IN` / `hi-IN` / `en-IN`); `60dp`/`72dp` CTAs; `Sunlight Flat` (`7:1` contrast) and `4:00 AM Night Vision` dark theme.

### 1.3 Ratcheted Slice 4+ Guardrails (`CONSTRAINTS.md` §§7–8)
1. **Centralized `ALL_MIGRATIONS` Registry:** Define a single shared `ALL_MIGRATIONS` array/list reused by both `DairySathiDatabase` and every Room migration test (`v5 -> v6`).
2. **Pre-Open WAL & SHA-256 `PRE_ACTION` Guard:** Before opening/migrating `v5 -> v6`, execute `PRAGMA wal_checkpoint(FULL)` and create a SHA-256 verified `PRE_ACTION` backup with rollback on migration failure.
3. **`PRAGMA table_info(...)` Idempotency Checks:** Verify against `5.json` before any additive `ALTER TABLE` statements.
4. **`farmer_id` Partitioning on Every DAO Query:** Every list query and every single-row `getById(farmerId, id)` lookup MUST filter by `farmer_id`.
5. **No `INSERT OR REPLACE` on FK Parents:** Use `OnConflictStrategy.ABORT` + `@Update` on parent rows referenced by `ForeignKey` children.
6. **KSP Retention:** Retain `ksp(...)` Room processor configuration in `app/build.gradle.kts` during `v5 -> v6` work.

### 1.4 Cross-Slice Safety Locks
- **Milking Eligibility Lock:** `Sex.MALE` animals and calves `<730d` (`ageDays < 730`) are hard-blocked from milking sessions.
- **Active Withdrawal Lock (Slice 3 Integration):** While `todayEpochDay <= animal.withdrawalEndEpochDay`, `sold_ml` is hard-locked to `0L` and milk defaults to `waste_ml` unless explicitly overridden with `"WITHDRAWAL_CALF_FEED_OVERRIDE"` (logged for audit).
- **Acute Milk Drop -> Mastitis Link:** When a `>20%` drop is detected, `milk_drop_alerts` records the event and exposes its `id` for direct linkage to Slice 3's `mastitis_records.trigger_milk_drop_id`.

### 1.5 Room `v5 -> v6` Schema Contracts
All new `v6` tables inherit the `v4`/`v5` audit/sync mixin (`created_at`, `updated_at`, `is_deleted`, `deleted_at`, `sync_status`) and carry `(farmer_id, id)` + `(farmer_id, ...)` date/animal indexes:
- **`production_records`**: `id`, `farmer_id`, `animal_id` (nullable for herd-bulk), `session_epoch_day`, `session_slot` (`AM` | `MIDDAY` | `PM`), `total_ml`, `sold_ml`, `calf_ml`, `waste_ml`, `home_ml`, `fat_tenths` (e.g., `45` = `4.5%`), `snf_tenths`, `clr_tenths`, `withdrawal_override_flag` (`"WITHDRAWAL_CALF_FEED_OVERRIDE"` or `null`), `source_type` (`MANUAL` | `OCR` | `SMS`), `source_import_id`.
- **`coop_rate_cards`**: `id`, `farmer_id`, `coop_name`, `species` (`CATTLE` | `BUFFALO`), `effective_from_epoch_day`, `base_rate_paise_per_liter`, `fat_rate_paise_per_tenth`, `snf_rate_paise_per_tenth`, `is_active`.
- **`coop_billing_cycles`**: `id`, `farmer_id`, `coop_name`, `start_epoch_day`, `end_epoch_day`, `total_sold_ml`, `gross_payout_paise`, `deductions_paise`, `net_payout_paise`, `status` (`OPEN` | `FINALIZED`), `ledger_entry_id` (nullable FK/ref to `is_auto_generated = 1` `INCOME` row).
- **`milk_ocr_imports`**: `id`, `farmer_id`, `captured_epoch_ms`, `raw_text`, `parsed_ml`, `parsed_fat_tenths`, `parsed_snf_tenths`, `parsed_amount_paise`, `confidence_score`, `status` (`PENDING` | `CONFIRMED` | `DISCARDED`).
- **`sms_milk_imports`**: `id`, `farmer_id`, `imported_epoch_ms`, `raw_sms_text`, `sender_tag`, `parsed_ml`, `parsed_fat_tenths`, `parsed_amount_paise`, `status` (`PENDING` | `CONFIRMED` | `DISCARDED`).
- **`milk_drop_alerts`**: `id`, `farmer_id`, `animal_id`, `detected_epoch_day`, `baseline_ml`, `actual_ml`, `drop_percent_tenths`, `linked_mastitis_id` (nullable), `status` (`OPEN` | `ACKNOWLEDGED` | `LINKED_MASTITIS`).
