# MVP Slice 3: Veterinary Health, Preventive Care, Mastitis Matrix, Milk Withdrawal Locks & EVP First-Aid Safety

> **Status:** Phase 1 — Section 1 Draft (Awaiting explicit approval before Section 2)  
> **Target:** `com.vghost.dairysathiapp` (`Room v4 -> v5`, Spec Sections 10 & 11)

---

## 1. Scope, Layer Boundaries, Ratcheted Guardrails & Room `v4 -> v5` Schema Contracts

### 1.1 Scope
Slice 3 covers offline-first veterinary health, preventive care, quarter-level mastitis tracking, hard drug milk withdrawal locks, quarantine enforcement, and NDDB Ethno-Veterinary Practice (EVP) first-aid protocols:
- **Preventive Care**: Vaccination (`રસીકરણ`) and Deworming (`કૃમિનાશક`) schedules, due/overdue alerts, and batch/herd logging.
- **Calf Dehorning (`શિંગડા કાપવા / દામ`)**: Cattle-only, strictly `< 30` days (`ageDays < 30`) hard biological lock.
- **Clinical Treatment (`સારવાર`) & Milk Withdrawal (`દૂધ બંધ સમય`)**: Allopathic vs. EVP treatment logging, deterministic `withdrawalEndEpochDay = treatmentEpochDay + withdrawalDays`, and hard `Sold = 0` / `Waste` routing while active.
- **Mastitis Matrix (`ગળાનો સોજો / થનેલા`)**: Quarter-level (`LF`, `RF`, `LH`, `RH`) clinical/CMT tracking linked to treatment & withdrawal.
- **NDDB EVP First-Aid (`આયુર્વેદિક / EVP`)**: Zero-cost/low-residue ethno-veterinary protocol logs (`evp_protocol_logs`) with explicit safety disclaimers and escalation triggers.

### 1.2 Layer Boundaries & Ratcheted Guardrails (`CONSTRAINTS.md` §7)
- **`domain/` (`ZERO_ANDROID_IMPORTS`)**: Pure deterministic Kotlin for withdrawal end-date math, dehorning `<30d` cattle-only validation, quarantine/sale locks, and integer `Long` paise treatment cost/ledger math.
- **`data/local/` (`Room v4 -> v5`)**:
  - **Tenant-Scoped Single-Row & List DAOs**: Every DAO query (both list queries and single-row `getById` lookups) MUST include `AND farmer_id = :farmerId`.
  - **No `INSERT OR REPLACE` on FK-Parent Tables**: Never use `OnConflictStrategy.REPLACE` on `animals` or parent health entities with `ForeignKey` children; use `OnConflictStrategy.ABORT` + `@Update` or `@Upsert`.
  - **KSP Retention**: Keep `ksp(libs.androidx.room.compiler)` active in `app/build.gradle.kts` and export `app/schemas/.../5.json`.
- **`ui/` (`UI_FLAT_OK`)**: `0` `.px(` or `.shadow(` calls, `>= 60.dp` touch targets, `7:1` `#111827`/`#FFFFFF` Sunlight primary CTA, `4:00 AM` zero-blue/green Night Vision theme, `100%` `BarnStrings` routing (`gu-IN` / `hi-IN` / `en-IN`).

### 1.3 Pre-Open WAL-Checkpointed `PRE_ACTION` `v4 -> v5` Backup Guard
Following `Migration3To4` and `DatabaseMigrationGuard`:
1. Before `DairySathiDatabase` opens `v4 -> v5`, run `PRAGMA wal_checkpoint(FULL)` on the `v4` database.
2. Create a `PRE_ACTION` snapshot in `Documents/DairySathi/Backups/` with SHA-256 checksum verification before executing `Migration4To5`.
3. `Migration4To5` executes inside a single SQLite transaction with `PRAGMA foreign_keys = ON`.

### 1.4 Additive `animals` Health, Withdrawal & Quarantine Columns (`v5`)
`Migration4To5` MUST inspect `PRAGMA table_info(animals)` before running idempotent `ALTER TABLE animals ADD COLUMN ...` statements:
- Retain existing `withdrawal_end_epoch_day` from `v3/v4` (do **not** create a duplicate milk withdrawal column).
- `meat_withdrawal_until_epoch_day INTEGER` (nullable; `NULL` when clear)
- `is_quarantined INTEGER NOT NULL DEFAULT 0`
- `quarantine_reason TEXT`
- `quarantine_start_epoch_day INTEGER`
- `health_score INTEGER NOT NULL DEFAULT 100`
- `economic_flag INTEGER NOT NULL DEFAULT 0`
- `quarantine_cleared_epoch_day INTEGER` (nullable; set on explicit veterinary clearance)
- `quarantine_clearance_note TEXT`
- `last_health_check_epoch_day INTEGER`

### 1.5 New `v5` Tables & `farmer_id`-Partitioned Indexes
All 6 new tables include `id TEXT PRIMARY KEY NOT NULL`, `farmer_id TEXT NOT NULL`, `animal_id TEXT NOT NULL` (FK → `animals(animal_id)` `ON DELETE RESTRICT`), and the `v4` audit/sync mixin (`created_at`, `updated_at`, `user_recorded_at`, `server_normalized_at`, `firebase_synced`, `device_last_modified`, `is_deleted`), plus:

| Table | Key Domain Columns | `farmer_id`-Partitioned Indexes |
| :--- | :--- | :--- |
| `vaccination_records` | `vaccine_name`, `disease_target`, `dose_number`, `administered_epoch_day`, `next_due_epoch_day`, `batch_number`, `batch_id TEXT`, `expiry_epoch_day INTEGER`, `override_reason TEXT`, `is_dismissed INTEGER NOT NULL DEFAULT 0`, `dismissal_type TEXT` (`'MEDICAL'` \| `'FINANCIAL'` \| `NULL`), `cost_paise`, `is_auto_generated`, `linked_transaction_id` | `(farmer_id, id)`, `(farmer_id, animal_id, administered_epoch_day)`, `(farmer_id, next_due_epoch_day)` |
| `deworming_records` | `anthelmintic_name`, `chemical_class`, `dose_ml`, `administered_epoch_day`, `next_due_epoch_day`, `batch_id TEXT`, `expiry_epoch_day INTEGER`, `override_reason TEXT`, `withdrawal_days`, `withdrawal_end_epoch_day`, `meat_withdrawal_until_epoch_day`, `cost_paise`, `is_auto_generated`, `linked_transaction_id` | `(farmer_id, id)`, `(farmer_id, animal_id, administered_epoch_day)`, `(farmer_id, next_due_epoch_day)` |
| `dehorning_records` | `method` (`HOT_IRON`, `CAUSTIC_PASTE`, `SURGICAL`), `performed_epoch_day`, `animal_age_days_at_event` (`< 30` Cattle-only), `anesthesia_used`, `cost_paise`, `is_auto_generated`, `linked_transaction_id` | `(farmer_id, id)`, `(farmer_id, animal_id)` |
| `treatment_records` | `issue_type TEXT NOT NULL`, `onset_epoch_day INTEGER NOT NULL`, `severity TEXT NOT NULL`, `symptoms_json TEXT NOT NULL DEFAULT '[]'`, `body_temperature_f REAL`, `diagnosis`, `treatment_type TEXT NOT NULL`, `drug_name`, `dosage TEXT`, `route TEXT`, `is_evp`, `treatment_epoch_day`, `treatment_end_epoch_day INTEGER`, `withdrawal_days`, `withdrawal_end_epoch_day`, `meat_withdrawal_until_epoch_day`, `vet_name`, `vet_contact_type TEXT`, `vet_phone TEXT`, `outcome TEXT NOT NULL DEFAULT 'UNDER_TREATMENT'`, `follow_up_required INTEGER NOT NULL DEFAULT 0`, `follow_up_epoch_day INTEGER`, `photos_json TEXT NOT NULL DEFAULT '[]'`, `economic_flag INTEGER NOT NULL DEFAULT 0`, `government_reporting_done INTEGER NOT NULL DEFAULT 0`, `cost_paise`, `is_auto_generated`, `linked_transaction_id` | `(farmer_id, id)`, `(farmer_id, animal_id, treatment_epoch_day)`, `(farmer_id, withdrawal_end_epoch_day)` |
| `mastitis_records` | `detected_epoch_day`, `mastitis_severity TEXT NOT NULL`, `quarter_lf_grade`, `quarter_rf_grade`, `quarter_lh_grade`, `quarter_rh_grade`, `cmt_score`, `linked_treatment_id` (FK → `treatment_records(id)` `ON DELETE SET NULL`), `linked_evp_log_id TEXT` (FK → `evp_protocol_logs(id)` `ON DELETE SET NULL`), `trigger_milk_drop_id TEXT`, `resolved_epoch_day` | `(farmer_id, id)`, `(farmer_id, animal_id, detected_epoch_day)` |
| `evp_protocol_logs` | `protocol_code` (NDDB EVP), `condition_key`, `ingredients_summary`, `applied_epoch_day`, `outcome_status`, `escalated_to_vet`, `vet_escalation_due_epoch_ms INTEGER NOT NULL`, `red_flag_triggered INTEGER NOT NULL DEFAULT 0` | `(farmer_id, id)`, `(farmer_id, animal_id, applied_epoch_day)` |

### 1.6 Financial Ledger Links (`is_auto_generated`)
- Any single-animal `vaccination_records`, `deworming_records`, `dehorning_records`, or `treatment_records` row with `cost_paise > 0` atomically inserts a linked `EXPENSE` row in `financial_transactions` (`is_auto_generated = 1`, `linked_transaction_id`, `linked_record_id`, `linked_record_type`) using integer `Long` paise.
- **Batch Cohort Ledger Atomicity:** Batch vaccination/deworming events of `N` animals with `totalCostPaise > 0` insert **1** consolidated `EXPENSE` row in `financial_transactions` (`linked_record_type = "BATCH_VACCINATION"` / `"BATCH_DEWORMING"`, `linked_record_id = batchId`) and allocate `cost_paise` across the `N` rows via `base = totalCostPaise / N` plus `+1` paise to the first `(totalCostPaise % N)` rows.
- Retroactive edits or soft-deletes on health records cascade safely to the linked `is_auto_generated` ledger entry.

---

## 2. Preventive Care Engine — Endemic Vaccinations, Deworming Chemical Rotation & Cattle-Only `<30d` Calf Dehorning

### 2.1 Endemic Vaccination Schedules & Guards (`vaccination_records`)
- **Supported Endemic Protocols**:
  - **FMD (Foot-and-Mouth Disease)**: 6-monthly (`180d`) booster cycle; primary calf dose at `120d` (`4m`) followed by a mandatory **`21-day` primary calf booster**.
  - **HS (Hemorrhagic Septicemia)**: Annual (`365d`) pre-monsoon schedule.
  - **BQ (Black Quarter)**: Annual (`365d`) pre-monsoon schedule.
  - **Brucellosis**: **Once-in-lifetime** for **female calves `120–240d` (`4–8m`) only**. Hard-blocked for `Sex.MALE`, `ageDays < 120`, `ageDays > 240`, or any animal with a prior non-deleted Brucellosis record.
  - **PPR (Peste des Petits Ruminants)**: **Buffalo-only** (`Species.BUFFALO`); hard-blocked for `Species.COW` / `Species.CATTLE`.
  - **LSD (Lumpy Skin Disease)** & **Rabies** (post-bite / PEP series).
- **Cold-Chain, Batch & Pregnancy Guards**:
  - Validate `batch_number` (non-blank when entered) and `expiry_epoch_day >= administered_epoch_day` (hard block on expired vaccine).
  - `PREGNANT` contraindication warnings/blocks (e.g., live-attenuated / Brucellosis hard-blocked in `PREGNANT` females; stress-sensitive vaccines surface `Category B` soft warning with `<=200`-char `override_reason`).
- **Ledger & Alerting**:
  - `cost_paise > 0` atomically writes an `EXPENSE` row (`Health & Veterinary > Vaccination`) with `is_auto_generated = 1`, `linked_transaction_id`, `linked_record_id`, `linked_record_type`.
  - **`Alert 6` (Vaccination Due/Overdue)**: Deterministic priority sort (`Yellow` within `7d` of `next_due_epoch_day`, `Orange` `1–14d` overdue, `Red` `>14d` overdue).

### 2.2 Deworming & Chemical Class Rotation (`deworming_records`)
- **Seamless Calf-to-Adult Handoff**:
  - Continues Slice 2's 7-dose calf schedule (`Days 15, 30, 60, 90, 120, 150, 180` — `30d` non-dismissible cycle).
  - At `ageDays > 180` (`6m+`), transitions automatically to the **`90-day` adult rotational cycle**.
- **Chemical Class Rotation & Resistance Guard**:
  - Classes: `BENZIMIDAZOLES` (`Albendazole`, `Fenbendazole`), `MACROCYCLIC_LACTONES` (`Ivermectin`), `IMIDAZOTHIAZOLES` (`Oxyclozanide + Levamisole`).
  - Logging the same `chemical_class` consecutively triggers a **resistance warning** recommending rotation to an alternate class.
- **Pregnancy & Withdrawal Safety**:
  - **Albendazole Teratogenic Guard**: Hard-blocked in early pregnancy (`<45d` post-AI / `PREGNANT` first trimester) and soft-warned in later `PREGNANT` stages; `Fenbendazole` / `Ivermectin` permitted per label.
  - Propagates `withdrawal_end_epoch_day` (milk) and `meat_withdrawal_until_epoch_day` onto `animals` when `withdrawal_days > 0`.
  - **`Alert 7` (Deworming Due/Overdue)**: Tracks `next_due_epoch_day` across both `30d` calf and `90d` adult schedules.

### 2.3 Cattle-Only `<30d` Calf Dehorning / Disbudding (`dehorning_records`)
- **Hard Biological Locks**:
  - Strictly `Species.COW` / `Species.CATTLE` (`Species.BUFFALO` permanently hard-blocked).
  - Exact integer `ageDays = performed_epoch_day - dob_epoch_day`: optimal window **`14–29` days**; **hard-blocked at `ageDays >= 30`** with `"Surgical Vet Procedure Required"` advisory.
  - If `dob_epoch_day == null`, returns `DehorningEligibility.UNKNOWN_REQUIRES_DOB` (blocks logging until DOB is recorded).
- **Welfare, Ledger & Alerting**:
  - `method`: `HOT_IRON`, `CAUSTIC_PASTE`, or `SURGICAL`; tracks `anesthesia_used` (`Boolean`) for welfare audit.
  - `cost_paise > 0` atomically links `EXPENSE` (`Health & Veterinary > Dehorning`) via `is_auto_generated = 1`.
  - **`Alert 12` (Cow-Calf Dehorning Due)**: Active for Cattle calves `14–29d` without a `dehorning_records` row; hard-expires on Day `30`.

---

## 3. Clinical Treatments, `0–100` Animal Health Score, Biosecurity Quarantine & Pharmaceutical Milk/Meat Withdrawal Locks (Spec §§10.4–10.6)

### 3.1 Clinical Treatment & Illness Register (`treatment_records`, Spec §10.4)
- **Quick Entry Mode (3–4 fields)**:
  - `animal_id`, `issue_detected_epoch_day` (defaults to Today), `issue_type` (`ILLNESS_DISEASE`, `INJURY`, `ROUTINE_CHECK`), `condition_name`, and `severity`.
- **Detailed Entry Mode**:
  - `onset_epoch_day`, `severity` (`MILD` Yellow, `MODERATE` Orange, `SEVERE` Red, `CRITICAL` Dark Red), multi-select `symptoms` checklist, `body_temperature_f` (normal `101.0–103.0°F`; `> 103.0°F` auto-escalates severity to `MODERATE+`).
  - `treatment_type` (`EVP`, `VETERINARY`, `COMBINED`, `MONITORING_ONLY`), `medication_given`, `dosage`, `route` (`ORAL`, `IM`, `IV`, `SC`, `TOPICAL`, `INTRAMAMMARY`, `OTHER`).
  - Attending veterinarian contact details (`PHONE`, `FARM_VISIT`, `CLINIC`), duration (`treatment_end_epoch_day >= treatment_start_epoch_day`).
  - `outcome` (`UNDER_TREATMENT`, `RECOVERING`, `RESOLVED`, `CHRONIC`, `DIED`, `EUTHANIZED` — required on completion), `follow_up_required` + `follow_up_epoch_day`.
  - Up to `5` compressed photos (`<= 200 KB` target, `500 KB` hard cap, EXIF-stripped local files).
  - `cost_paise > 0` atomically inserts `EXPENSE` (`Health & Veterinary > Treatment`) in `financial_transactions` (`is_auto_generated = 1`, `linked_transaction_id`, `linked_record_id`, `linked_record_type`).
- **Escalation & Outcome Cascades**:
  - **`Alert 14` (Severe Untreated)**: If `severity` is `SEVERE` or `CRITICAL` and no treatment/update is logged within `24 hours`, fire a non-dismissible **Red** urgent alert repeating every `12 hours` until updated.
  - **`Alert 13` (Long-Term Treatment)**: Fire an **Orange** weekly alert if `UNDER_TREATMENT` persists `> 14 days` without update.
  - **`Alert 9` (Health Issue Follow-Up)**: Fire `1 day` before `follow_up_epoch_day` (`Yellow` `-1d` → `Orange` `Day 0`), auto-clearing when a follow-up is logged or `outcome` becomes `RESOLVED`/`RECOVERING`.
  - **Chronic Flagging**: Episode active `> 30 days` or `> 3` episodes of the same condition in `1` lactation / `6 months` prompts `CHRONIC` status and flags `economic_flag` advisory.
  - **Mortality Cascade**: Saving `outcome = DIED` or `EUTHANIZED` immediately transitions `animals.status` to `DECEASED` and cancels active alerts; reversing back to `RECOVERING`/`RESOLVED` cascades to restore `ACTIVE` status.

### 3.2 Algorithm-Driven `0–100` Animal Health Score (`animals.health_score`, Spec §10.5.1)
Pure Kotlin deterministic calculation in `domain/`, recomputed on health record mutations:
- **Vaccination Compliance (`30%` weight)**: `if (totalDueVaccinations == 0) 100.0 else (onTimeVaccinationsWithin7Days.toDouble() / totalDueVaccinations) * 100.0` × `0.30` (valid medical dismissals such as `PREGNANT` do not penalize; financial dismissals do).
- **Deworming Compliance (`15%` weight) & 12-Month Disease Incidence Baseline (`10%` weight)**: `if (totalDueDewormings == 0) 100.0 else (onTimeDewormingsWithin7Days.toDouble() / totalDueDewormings) * 100.0` × `0.15`, plus `10%` 12-month disease incidence baseline (`100.0` for `0` episodes, scaled down by episode count).
- **Treatment Effectiveness & Recovery Speed (`35%` weight)**: `20%` recovered/completed cases (`if (completedCases == 0) 100.0` fallback) + `15%` recovery speed (rewarding `< 3 day` resolution, penalizing `CHRONIC` / `DIED`).
- **Current Active Issues (`10%` weight)**: `100.0` if no active issues; `0.0` if `UNDER_TREATMENT` or `SEVERE`/`CRITICAL`.
- **Rounding & Point Deductions**: Round the weighted sum via `roundToInt()` before subtracting point deductions (`-20` per active illness, `-15` chronic condition, `-10` overdue mandatory vaccine, `-5` overdue deworming, `-5` high disease frequency `>3` in `12m`), then `.coerceIn(0, 100)`; `health_score < 50` triggers a **Culling / Vet Review** advisory.

### 3.3 Biosecurity Quarantine Engine & Movement Locks (Spec §§10.5.2–10.5.3)
- Setting `animals.is_quarantined = true` (manual toggle or infectious diagnosis such as FMD, LSD, Brucellosis, Anthrax) displays a prominent red `☣️ QUARANTINE` badge and enforces a **Category A Hard Block** preventing `animals.status` changes to `SOLD` or `TRANSFERRED` until explicit veterinary clearance (`is_quarantined = false`).
- Confirmed Brucellosis blocks alert dismissal until statutory government reporting (`government_reporting_done = true`) is confirmed.

### 3.4 Pharmaceutical Milk & Meat Withdrawal Timers & Commercial Sale Locks (Spec §10.6)
- **Monotonic Calculation**:
  - `animals.withdrawal_end_epoch_day = max(existingWithdrawalEndEpochDay ?: 0L, treatmentEpochDay + milkWithdrawalDays)` (active through `23:59:59` on `withdrawal_end_epoch_day`, ensuring a shorter follow-up treatment cannot prematurely shorten an active longer withdrawal).
  - `animals.meat_withdrawal_until_epoch_day = max(existingMeatWithdrawalEndEpochDay ?: 0L, treatmentEpochDay + meatWithdrawalDays)`.
- **Commercial Milk Sale Hard Lock (`Sold = 0` enforced)**:
  - While `todayEpochDay <= animals.withdrawal_end_epoch_day`, commercial milk sales for that animal are hard-blocked (`Sold = 0`), `Waste` (`waste_reason = "WITHDRAWAL"`) is the default auto-route, and `Calf` allocation requires explicit warning confirmation + `"WITHDRAWAL_CALF_FEED_OVERRIDE"` audit event.
  - Deletion of active withdrawal `treatment_records` or `deworming_records` is hard-blocked while `todayEpochDay <= withdrawal_end_epoch_day`.
  - The **Active Milk Withdrawal Safety Alert** stays pinned as a non-dismissible Red banner; expiry emits an automatic withdrawal-clearance alert.

---

## 4. 4-Quarter Mastitis Matrix & NDDB Ethno-Veterinary Practices (EVP) Herbal First-Aid Safety (Spec §11)

### 4.1 4-Quarter Mastitis Matrix (`mastitis_records`)
- **Quarter-Level Tracking (`LF`, `RF`, `LH`, `RH`)**:
  - `CMTScore`: `NEGATIVE`, `TRACE`, `PLUS_1`, `PLUS_2`, `PLUS_3`.
  - Quarter clinical presentation: `NORMAL`, `SUBCLINICAL_CMT`, `SWOLLEN_HOT`, `CLOTS_FLAKES`, `WATERY_BLOODY`, `FIBROSIS_DRY_QUARTER`.
  - Mastitis severity tier: `SUBCLINICAL`, `CLINICAL_MILD`, `CLINICAL_MODERATE`, `CLINICAL_SEVERE_GANGRENOUS`.
  - Optional trigger link from an acute `> 20%` daily milk drop alert.
- **Milk Routing & Withdrawal Linkage**:
  - Milk from affected quarters is blocked from commercial `Sold` and routed to `Waste (mastitis/withdrawal)`.
  - Links to `treatment_records` (`linked_treatment_id`) or `evp_protocol_logs` (`linked_evp_log_id`), propagating any antibiotic milk withdrawal lock onto `animals.withdrawal_end_epoch_day`.
- **Chronic Mastitis Detection**:
  - `>= 3` mastitis episodes in the same lactation (or recurrent same-quarter flare-ups) flags `animals.economic_flag = true` and surfaces a dry-cow therapy / culling advisory.

### 4.2 NDDB / ICAR Ethno-Veterinary Practices (EVP) Herbal First-Aid Protocols (`evp_protocol_logs`, Spec §11.1)
- **Offline Bundled Formulary**: `nddb-evp-formulary.json` / `evp_protocols_master` (`30-day` cache TTL) with localized `gu-IN` / `hi-IN` / `en-IN` botanical ingredient glossary (`Aloe Vera → કુંવારપાઠું / Kunwarpatha`, `Turmeric → હળદર / Haldi`, `Lime / Calcium hydroxide → ચૂનો / Chuna`, `Mustard Oil → સરસવનું તેલ / Sarson ka tel`, `Cumin → જીરું / Jeera`, `Fenugreek → મેથી / Methi`, `Neem → લીમડો / Neem`, `Camphor → કપૂર / Kapur`, `Garlic → લસણ / Lahsun`, `Ginger → આદુ / Adrak`, `Black Pepper → કાળા મરી / Kali Mirch`, `Asafoetida → હિંગ / Hing`).
- **ICAR/NDDB First-Line Protocols (`MILD` and `MODERATE` cases only)**:
  - **Mastitis (`92.09%` ICAR benchmark)**: Fresh Aloe Vera gel (`100–250g`), Turmeric powder (`50g`), Lime / Calcium hydroxide (`15g` or `2 tbsp` lime juice), Mustard oil (`50ml` topical paste); milk out affected quarter, apply externally `2–10x` daily for `3–7 days`, wash with lukewarm water after `30 min`.
  - **Ruminant Digestive Bloat / Tympany**: Betel leaves, Ginger, Black pepper, Asafoetida (mild/early indigestion only; acute bloat triggers immediate Red-Flag vet emergency).
  - **Bovine Diarrhea (`97.41%` ICAR benchmark)**: Fenugreek + Poppy seeds / roasted Cumin (`Jeera`) with Jaggery + oral rehydration.
  - **Topical Wound & Maggot Care Dressing**: Neem oil, Turmeric, Camphor, Garlic antiseptic dressing.
  - **External Parasite Control**: Custard apple seed extract + Neem leaf botanical rinse.
  - **Pyrexia / Mild Fever (`97.79%` ICAR benchmark)**: Herbal antipyretic preparation (strictly `<= 103.0°F`; `> 103.0°F` escalates to veterinary care).
- **Zero-Residue Indicator**: `withdrawalDays = 0` for approved EVP protocols unless combined with allopathic drugs; zero/low-cost ledger logging.

### 4.3 Clinical Safety Gates, Disclaimers & Red-Flag Emergency Escalation (Spec §11.2)
- **Explicit User Acknowledgment Gate (`evp_disclaimer_acknowledged` in `user_preferences`)**: First access to EVP protocols requires checking an explicit acknowledgment modal confirming educational limits before protocol preparation steps unlock.
- **Persistent Educational Disclaimer Banner**: Every EVP card/screen prepends the non-dismissible amber warning banner (`"Educational Information Only. This is NOT medical advice. Always consult a qualified veterinarian for diagnosis and treatment. Consult a vet if condition worsens or doesn't improve in 24–48 hours."`).
- **Category A Hard-Block EVP Exclusions**: EVP protocols are strictly blocked/hidden for notifiable/contagious diseases (`FMD`, `Anthrax`, `Brucellosis`, `LSD`, `Rabies`, `TB`), surgical conditions (fractures, foreign bodies, uterine/vaginal prolapse), critical emergencies (acute bloat, snake bite, hypocalcemia/milk fever), and any record rated `SEVERE` or `CRITICAL`.
- **24–48 Hour Vet Escalation Timer & Red-Flag Vital Signs Override**: Saving an `evp_protocol_logs` entry schedules a `24–48h` outcome/vet-escalation check; detecting any red-flag vital sign (`body_temperature_f > 103.0°F / 104.0°F`, downer cow / inability to stand, severe bleeding, collapse/convulsions, respiratory distress, acute bloat, prolapse, swelling worsening `> 48h`, milk drop `> 50%`, or anorexia `> 24h`) immediately aborts EVP guidance and displays a full-width Red Emergency Banner (`"URGENT: Contact veterinarian immediately. These symptoms require professional care."`) with a one-tap quick-dial button for the farm's saved veterinarian.

---

## 5. Barn UI Screens, Health Alerts `6, 7, 9, 12, 13, 14`, `02:00 AM` Health/Withdrawal Audit & `gu-IN`/`hi-IN`/`en-IN` Strings (Spec §§10, 11, 16, 21)

### 5.1 Tab 3 Breeding & Health Hub (`સંવર્ધન/આરોગ્ય`), Registers & Animal Profile Cards 1 & 5 (Spec §§10.1.6, 10.2.5, 10.3.4, 10.4.6)
- **Health Hub Section**:
  - `2×2` / `3×2` KPI tiles (`28.sp–32.sp` bold `Roboto Mono` `tabular-nums`, `#F8FAFC` / `#F9FAFB` card fills, semantic accents): **Average Health Score**, **Active Withdrawal Count**, **Quarantined Count**, and **Due/Overdue Preventive Care**.
  - Quick-entry actions in the bottom-40% dominant thumb zone: `Single/Batch Vaccination`, `Single/Batch Deworming`, `Cow-Calf Dehorning <30d`, `Clinical Treatment`, `4-Quarter Mastitis Matrix`, `NDDB EVP First-Aid`.
- **Dedicated Registers**:
  - **Vaccination History Register**: Overdue animals sorted to top with red badges; batch/cold-chain traceability.
  - **Deworming History Register**: Dual timelines:
    - *Retrospective (Days Since Treatment)*: `0–50d` Green → `51–70d` Yellow → `71–90d` Orange → `91+d` Red.
    - *Prospective (Days Until Next Due)*: `15+d` Green → `5–14d` Yellow → `1–4d` Orange → `<=0d` Red.
  - **Cow-Calf Dehorning Audit Register**: `14–29d` active window vs. `>=30d` surgical advisory.
- **Animal Profile Integration**:
  - **Card 1 Header Badges & Banners**: `0–100` Health Score pill (`90–100` Green, `75–89` Yellow, `<75` Red, `<50` Culling/Vet Review flag), red `☣️ QUARANTINE` badge when `is_quarantined = true`, and pinned non-dismissible Red **Active Milk Withdrawal Safety Banner** (`"MILK WITHDRAWAL ACTIVE - Safe after: [DD/MM/YYYY] ([X] days remaining)"`) when `todayEpochDay <= withdrawal_end_epoch_day`.
  - **Card 5 Unified Health History Timeline**: Chronological feed merging vaccinations, dewormings, dehornings, treatments, 4-quarter mastitis episodes, and EVP logs with `is_auto_generated` ledger links.

### 5.2 Health & Biosecurity Alerts Engine (`Alerts 6, 7, 9, 12, 13, 14` + Withdrawal Release, Spec §16.2)
Deterministic priority sort `(severityRank ASC [Red=0, Orange=1, Yellow=2], dueOrExpiryEpochDay ASC, animalName ASC, animalId ASC)`:
- **`Alert 6` (Vaccination Due / Overdue)**: `-7d` before `next_due_epoch_day` (`Yellow` `-7d` → `Orange` `Day 0` → `Red` `+1d`); **ONLY** health alert permitting permanent cycle dismissal (logged to `dismissed_alerts_archive` for `365d`).
- **`Alert 7` (Deworming Due / Overdue)**: `-5d` before `next_due_epoch_day` (`30d` calf / `90d` adult; `Yellow` `-5d` → `Orange` `Day 0` → `Red` `+1d`); **non-dismissible for Females** (snooze-only `1/3/7d`), dismissible for Males.
- **`Alert 9` (Health Issue Follow-Up)**: `-1d` before `follow_up_epoch_day` (`Yellow` `-1d` → `Orange` `Day 0`); auto-clears on follow-up or `RESOLVED`/`RECOVERING`.
- **`Alert 12` (Cow-Calf Dehorning Due)**: Cattle calves only (`14–29d` active window, hard-expires at `>=30d`; suppressed when `dob_epoch_day == null` while `DehorningForm` blocks with `DehorningEligibility.UNKNOWN_REQUIRES_DOB`).
- **`Alert 13` (Long-Term Treatment Review)**: `UNDER_TREATMENT > 14d` without update (`Orange`, repeats weekly).
- **`Alert 14` (Severe Health — No Treatment)**: `SEVERE`/`CRITICAL` with no treatment update in `24h` (`Red` urgent, repeats every `12h`, non-dismissible).
- **Withdrawal Expiry Release Alert**: Emitted automatically once `todayEpochDay > withdrawal_end_epoch_day`, clearing the commercial milk sale lock.

### 5.3 `02:00 AM` Nightly WorkManager Health, Withdrawal & Integrity Extension
- Chunked (`50`-row batches) nightly scan (plus `>24h` stale-launch catch-up) that emits withdrawal-clearance notifications, escalates `24h` untreated severe cases and `24–48h` overdue EVP logs, refreshes stale `health_score` values, and logs broken health/ledger invariants to the existing `Room v4` `data_integrity_log` table (`issue_id, farmer_id, scan_category, severity, entity_type, entity_id, message_key, detected_at, resolved_at, resolution_reason` — reused without recreation).

### 5.4 Barn Ergonomics (`UI_FLAT_OK`) & `gu-IN` / `hi-IN` / `en-IN` Localization (`BarnStrings`, Spec §§4, 5, 21)
- `>= 60.dp` touch targets (`>= 72.dp` primary Save CTAs, `>= 16.dp` FAB clearance above `navigationBarsPadding()`), bottom-40% dominant thumb zone.
- **7:1 Sunlight Flat Theme**: `#111827` primary CTA fill + `#FFFFFF` `contentColor`, `2.dp` solid borders, `0.dp` shadow, `0` `.px(` or `.shadow(` calls.
- **4:00 AM Night Vision Dark Theme**: `#000000` canvas, `#1A0505` cards, `#7F1D1D` borders, `#FCA5A5` text, `#F59E0B` amber CTA + `#000000` text, zero blue/green surfaces.
- **Localization**: `100%` `BarnStrings` routing (`gu-IN` default → `hi-IN` → `en-IN` with inline `"EN"` badge) with `1.45–1.6x` Indic line-height, `+30%` horizontal width buffers, wrapping `FlowRow` chips, and `Long` paise / `DD/MM/YYYY` formatting.
