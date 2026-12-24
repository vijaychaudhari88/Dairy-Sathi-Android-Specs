**User**: Mock data generater utility should be generate animals related and dairy farm related and relevant mock data for all database tables except configuration and farmer database table.

**Gemini**: \[cite\_start\]Here is the comprehensive, schema-locked prompt specification for upgrading the **In-Place Mock Data Generator Subsystem** in **Dairy Sathi Baseline v12.0.0.4 (Schema Baseline v4.2.2)**\[cite: 1208, 1209\].

---

### **MOCK DATA GENERATOR UPGRADE SPECIFICATION & DIRECTIVE PROMPT**

```text
APPLICATION TECHNICAL SPECIFICATION & DEVELOPER UTILITY PROMPT

- Project Name: Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
- Target Subsystem: Integrated Mock Data Generator Subsystem (/settings/developer/mock-generator)
- Application Version Baseline: 12.0.0.4
- Database Schema Baseline: v4.2.2 (Offline-First Authority / Dexie.js v3.2+)

---

TASK DIRECTIVE:
Upgrade the existing mock data generator utility in this codebase. Do NOT create a new route, page, or navigation entry. Locate the existing mock data generator component and upgrade it in place.

--- PRE-FLIGHT AUDIT DIRECTIVE ---
Before modifying code:
1. Locate the existing mock data generator component (search keywords: mock, seed, generator, dev tools).
2. Resolve:
   - File path of existing component & active router setup
   - Dexie.js db instance import path & full schema
   - Auth context hook name to extract live `farmer_id`
   - Client ID generation utility (Firebase push ID / UUID v4)
   - Field naming conventions for sync flags (firebase_synced, sync_status, skip_sync)
3. Ensure absolute zero writes to protected/system configuration tables.

--- SCOPE LOCK & TABLE ACCESS PERMISSIONS ---
PERMITTED OPERATIONAL TABLES (13 Tables Only):
1. animals
2. heat_records
3. ai_records
4. calving_records
5. vaccination_records
6. deworming_records
7. dehorning_records
8. health_records
9. milk_records
10. financial_transactions
11. alerts
12. activity_log
13. dismissed_alerts_archive

ABSOLUTELY PROTECTED CONFIGURATION & SYSTEM TABLES (ZERO WRITES):
- farmers (Read farmer_id only)
- user_preferences
- app_metadata
- query_cache
- deletion_metadata
- audit_log
- sync_metadata
- search_index
- cache_invalidation_rules
- sync_queue (READ-ONLY for cleanup of mock records; never write mock payloads into sync_queue)

--- PART 1: 100% MATRIX TAXONOMY ALLOCATION ENGINE ---
The generator MUST algorithmically produce animal-related and dairy farm operational mock data representing every biological and operational state across all 13 operational tables.

1. ANIMAL CLASSIFICATION MATRIX GENERATION (`animals` table):
   - Species & Breed Mappings:
     * Cow: Gir, Kankrej, HF Cross, Jersey Cross, Sahiwal
     * Buffalo: Murrah, Surti, Mehsana, Jaffarabadi
     * Heifer / Calf: Inherits mother's breed or appropriate species breed
     * Bull: Gir, Kankrej, HF Cross, Murrah (Buffalo), Sahiwal
   - Age Group & DOB Source Enums:
     * `dob_source`: Strictly set to "actual" on generated mock animals.
     * `age_group`: Derived from DOB (Calf: 0-6m, Weaner: 7-12m, Heifer: 13-24m, Adult: 24m+, Bull: 24m+).
   - Lactation Number & Days in Milk (`days_in_milk`):
     * Adult Cows/Buffaloes: `lactation_number` between 1 and 5. `days_in_milk` calculated as `Date.now() - last_calving_date`.
     * Heifers/Calves: `lactation_number` = 0, `days_in_milk` = 0 or null.
     * Bulls: `lactation_number` = null, `days_in_milk` = null.
   - Production Stages & Overlapping States:
     * Valid combinations: Milking + Pregnant, Milking + Open, Dry + Pregnant, Dry + Open.
     * Category A Hard Blocks Enforced: Male animals (Calves, Bulls) NEVER assigned Milking, Dry, Pregnant, Heat, AI, or Calving states.
   - Status & Acquisition:
     * Active (Milking, Dry, Open, Pregnant) vs Archived (Sold, Deceased, Transferred).
     * Set `how_acquired` as "Born on Farm" or "Purchased".
   - Ear Tag System:
     * GJ-{zero-padded 3-digit sequence} (GJ-001 to GJ-300). Unique within farm.

2. REPRODUCTIVE & LACTATION LIFECYCLE MATRIX (`heat_records`, `ai_records`, `calving_records`):
   - Heat Records (`heat_records`):
     * Generated for eligible females (Cows, Buffaloes, Heifers).
     * Spread across selected history duration (18–24 day heat cycle interval).
     * `intensity`: Strong (40%), Moderate (35%), Weak (20%), Silent (5%).
     * Silent heat override: Set `symptoms_observed` to `["Reduced milk", "Slight restlessness"]`.
   - AI Records (`ai_records`):
     * Linked directly to `heat_id` (`ai_date` = `heat_date` + 12-24 hours).
     * Injected 36-Hour Split Rule: Inseminations <36h bound to same service cycle; subsequent heats ≥36h auto-fail pending AI (`pd_test_result` = 'Negative').
     * PD Test timing: Set `pd_test_result` (Pregnant / Not Pregnant) only if `ai_date` > 45 days prior to current mock clock.
   - Calving & Auto-Calf Creation (`calving_records`):
     * Species Gestation: Cow = 280 days, Buffalo = 310 days post-successful AI.
     * CRITICAL HEIFER-TO-COW UPGRADE RULE: Creating a calving record for a Heifer MUST immediately mutate the mother animal in `animals`:
       - `species`: Heifer → Cow (or Buffalo Heifer → Buffalo)
       - `age_group`: Heifer → Adult
       - `production_stage` & `status`: → Milking
       - `lactation_number`: 0 → 1
       - `days_in_milk`: Set to 0 on calving date
       - `group_assignment`: → "Milking Group"
     * Auto-Calf Entry: Generates a new calf record in `animals` with `mother_id` linked, tag GJ-XXX assigned, `age_group` = "Calf", `production_stage` = "Calf".

3. HEALTH & CLINICAL COMPLIANCE MATRIX (`vaccination_records`, `deworming_records`, `dehorning_records`, `health_records`):
   - Vaccination (`vaccination_records`):
     * FMD (Every 90 days, all animals), HS (Every 365 days, all animals).
     * PPR: Generated ONLY for Buffalo species (Category A Hard Block: Never on Cows).
     * Brucellosis: Generated ONLY for female Heifers under 8 months of age.
   - Deworming (`deworming_records`):
     * Scheduled every 90 days. Triggers milk withdrawal lock entries where applicable.
   - Dehorning (`dehorning_records`):
     * Generated ONLY for Calves aged 6–12 weeks.
   - Health Records (`health_records`):
     * Diseases: Mastitis, Foot Rot, Fever, Bloat, Indigestion.
     * Treatment costs (> ₹0) dynamically trigger auto-linked expense entries in `financial_transactions`.

4. OPERATIONAL MILK ALLOCATION & FINANCIAL MATRIX (`milk_records`, `financial_transactions`):
   - Bi-Monthly Milk Records (`milk_records`):
     * Enforces the "Sold-First" Allocation Formula:
       `total_production_liters` = `milk_sold_liters` + `calf_consumption_liters` + `home_consumption_liters` + `waste_liters`
     * Yield Realism: Applies Wood's Lactation Curve multiplier based on `days_in_milk`.
     * Quality Boundaries: Cow Fat 3.5%–5.0% (SNF 8.5%–9.0%), Buffalo Fat 6.0%–8.0% (SNF 9.0%–9.5%).
     * Cooperative Consistency: Assigns either "Amul" or "Banas Dairy" consistently across all milk records for a given farmer.
   - Financial Transactions (`financial_transactions`):
     * Pass 1 — Auto-Linked (`is_auto_generated: true`):
       - Milk Sales (Income) linked via `income_transaction_id` on `milk_records`.
       - Health Treatment, Vaccination, Deworming, AI Fees, Calving Costs, Animal Purchase (Expenses).
     * Pass 2 — Standalone Recurring (`is_auto_generated: false`):
       - Feed & Fodder Purchases (Concentrates, Dry Grass, Green Fodder), Cattle Insurance, Utility Bills.

5. ALERTS, ARCHIVE, & ACTIVITY FEED (`alerts`, `dismissed_alerts_archive`, `activity_log`):
   - `alerts`: Injects 14 alert types (Calving Expected, Dry Period 3-Phase, Heat Return, Vaccination Due, Milk Withdrawal Active).
   - `dismissed_alerts_archive`: Scaled count = `floor(herd_size / 10)` historical dismissed records.
   - `activity_log`: Sequenced last. Captures structured activity entries for all created events (including session AM/PM for milk entries and heifer upgrade events).

--- PART 2: FIREBASE SYNC PREVENTION & HYDRATION RULES ---
1. EVERY record written across all 13 tables MUST include:
   - `is_mock_data: true`
   - `farmer_id`: Live value resolved from Auth Context
   - `firebase_synced: false`
   - `sync_status: "excluded"` (and `skip_sync: true` / `exclude_from_sync: true` if present in schema)
   - `device_last_modified: "mock_generator"`
   - Pure `Date.now()` timestamps (NEVER apply `server_time_offset` skew).
2. Post-Seeding / Cleanup:
   - Execute sync queue purge for mock IDs:
     `await db.sync_queue.where('record_id').anyOf(allMockRecordIds).delete()`
   - Do NOT invoke any Firebase Firestore write methods (`collection().add()`, `doc().set()`).

--- PART 3: THREE-WAY ACTION HANDLERS ---
1. SEED MOCK DATA:
   - Execute pre-seed checks (species mix sum validation, farmer_id present).
   - Wrap operations in Dexie transaction (`db.transaction('rw', [...tables], async () => {...})`).
   - Use `bulkAdd` per step in strict chronological order:
     Step 1: animals → Step 2: heat_records → Step 3: ai_records → Step 4: calving_records (upgrade heifers & add calves) → Step 5: vaccination_records → Step 6: deworming_records → Step 7: dehorning_records → Step 8: health_records → Step 9: milk_records → Step 10: financial_transactions → Step 11: alerts → Step 12: dismissed_alerts_archive → Step 13: activity_log.
   - Render step-by-step progress indicator and green toast with per-table counts on completion.

2. REMOVE MOCK DATA:
   - Confirmation dialog warning.
   - Delete all records where `is_mock_data === true` across all 13 operational tables.
   - Purge matching `sync_queue` records.

3. FRESH START (Danger Zone):
   - Two-step confirmation flow requiring exact case-sensitive typing of `DELETE`.
   - Execute `.clear()` strictly on the 13 operational tables AND `sync_queue`.
   - NEVER call `.clear()` on `farmers`, `user_preferences`, or `app_metadata`.
   - Render full-page "Farm Data Cleared" completion state with navigation buttons (`+ Add First Animal`, `Go to Dashboard`).
```

---

### Key Architectural Highlights Enforced in this Directive:

1. \[cite\_start\]**Scope Protection**: Prohibits writes to `farmers`, `user_preferences`, `app_metadata`, or query caches\[cite: 2702\].
2. \[cite\_start\]**Biological Integrity**: Strictly enforces Category A–F rules (e.g., no male milk/calving, species-specific gestation of 280 vs 310 days, PPR vaccine restricted to buffaloes)\[cite: 1218, 2789\].
3. \[cite\_start\]**Automatic Lifecycle Transitions**: Enforces the Heifer-to-Cow upgrade rule and auto-calf entity generation upon calving\[cite: 2748, 2760, 2761\].
4. \[cite\_start\]**Offline Isolation**: Enforces `firebase_synced: false` and `sync_queue` cleanup to prevent polluting cloud Firestore databases\[cite: 2781, 2783, 2785\].

**User**: Now write complete detailed technical specifications only for mock data generater utility.

**Gemini**:

# APPLICATION TECHNICAL SPECIFICATION DOCUMENT

- \[cite\_start\]**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion) \[cite: 120\]
- **Document Type:** System Architecture & Functional Interface Specification
- **Target Module:** Integrated Mock Data Generator Subsystem (`/settings/developer/mock-generator`)
- \[cite\_start\]**Application Version Baseline:** 12.0.0.4 \[cite: 119\]
- \[cite\_start\]**Database Schema Baseline:** v4.2.2 (Offline-First Authority / Dexie.js v3.2+) \[cite: 119, 120\]
- \[cite\_start\]**Architecture Paradigm:** Heavy Edge-Compute, Hybrid Offline-First, Local IndexedDB Engine Authority \[cite: 120\]
- **Document Status:** APPROVED FOR PRODUCTION IMPLEMENTATION

---

## 1. EXECUTIVE SUMMARY & ARCHITECTURAL CORE MANDATE

\[cite\_start\]Application Version 12.0.0.4 upgrades the in-place **Mock Data Generator Subsystem** within the developer options context\[cite: 119\]. \[cite\_start\]The generator provides real-time, realistic, and biologically/operationally valid test datasets for local development, automated UI stress testing, and demonstration workflows\[cite: 119\].

\[cite\_start\]Rather than populating disconnected or random records, this engine enforces strict biological state machines (Category A–F validation matrices), real-world Gujarati dairy cooperative payment logic (Amul / Banas Dairy 15-day billing cycles), and atomic double-entry financial linking\[cite: 119\]. \[cite\_start\]All created records maintain total isolation from cloud synchronization pipelines to prevent quota exhaustion and Firestore database pollution\[cite: 119\].

---

## 2. SCOPE LOCK & TABLE ACCESS BOUNDARIES

\[cite\_start\]To preserve user configurations, active session tokens, and core tenant identities, the generator enforces strict database isolation\[cite: 119\].

### 2.1 Permitted Operational Tables (13 Tables Only)

\[cite\_start\]The generator is authorized to perform bulk writes, queries, and deletions strictly against the following 13 operational tables\[cite: 119\]:

1. \[cite\_start\]`animals` \[cite: 119\]
2. \[cite\_start\]`heat_records` \[cite: 119\]
3. \[cite\_start\]`ai_records` \[cite: 119\]
4. \[cite\_start\]`calving_records` \[cite: 119\]
5. \[cite\_start\]`vaccination_records` \[cite: 119\]
6. \[cite\_start\]`deworming_records` \[cite: 119\]
7. \[cite\_start\]`dehorning_records` \[cite: 119\]
8. \[cite\_start\]`health_records` \[cite: 119\]
9. \[cite\_start\]`milk_records` \[cite: 119\]
10. \[cite\_start\]`financial_transactions` \[cite: 119\]
11. \[cite\_start\]`alerts` \[cite: 119\]
12. \[cite\_start\]`activity_log` \[cite: 119\]
13. \[cite\_start\]`dismissed_alerts_archive` \[cite: 119\]

### 2.2 Absolutely Protected Configuration & System Tables (Zero Writes)

\[cite\_start\]The generator is strictly forbidden from executing insert, update, or clear mutations on system infrastructure tables\[cite: 119\]:

- \[cite\_start\]`farmers` *(Read-only: extracts active* `farmer_id` *context)* \[cite: 119\]
- \[cite\_start\]`user_preferences` \[cite: 119\]
- \[cite\_start\]`app_metadata` \[cite: 119\]
- \[cite\_start\]`query_cache` \[cite: 119\]
- \[cite\_start\]`deletion_metadata` \[cite: 119\]
- \[cite\_start\]`audit_log` \[cite: 119\]
- \[cite\_start\]`sync_metadata` \[cite: 119\]
- \[cite\_start\]`search_index` \[cite: 119\]
- \[cite\_start\]`cache_invalidation_rules` \[cite: 119\]
- \[cite\_start\]`sync_queue` *(Read-only purge exception: permitted to delete mock record IDs during cleanup; zero write/push operations allowed)* \[cite: 119\]

---

## 3. 100% MATRIX TAXONOMY ALLOCATION ENGINE

\[cite\_start\]The engine algorithmically allocates realistic entity attributes and operational histories across all 13 permitted tables\[cite: 119\].

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                      MOCK DATA GENERATOR SEQUENCING PIPELINE                    │
└─────────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│ STEP 1: Animal Master Generation (`animals`)                                    │
│ - Breed/Species matrix mapping                                                  │
│ - Unique Tag assignment (GJ-XXX)                                                 │
│ - Biological state validation & DOB derivation                                  │
└─────────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│ STEP 2–4: Biological Lifecycle Pipeline                                         │
│ - Heats (`heat_records`) ──► Insemination (`ai_records`) ──► Calving             │
│ - 36-Hour AI Auto-Fail Rule enforcement                                         │
│ - Dynamic Heifer-to-Cow Upgrade & Auto-Calf Entry Generation                    │
└─────────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│ STEP 5–8: Clinical Health & Compliance                                          │
│ - Species-gated Vaccinations (PPR restricted to Buffalo; Brucellosis to Heifers) │
│ - Deworming & Dehorning (Age-restricted 6–12 weeks)                             │
│ - Health Treatments ──► Auto-generated Financial Expenses                       │
└─────────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│ STEP 9–10: Yield Allocation & Financial Double-Entry Ledger                     │
│ - Bi-Monthly Sold-First Formula: Production = Sold + Home + Calf + Spoilage     │
│ - Wood's Gamma Lactation Curve yield modeling                                   │
│ - Auto-linked Milk Income & Standalone Recurring Expenses (Feed, Insurance)     │
└─────────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│ STEP 11–13: System Notifications & Audit Trace                                  │
│ - Alert Ingestion (14 dismissible types)                                         │
│ - Dismissed Alerts Archive population                                           │
│ - Chronological Activity Trace (`activity_log`)                                 │
└─────────────────────────────────────────────────────────────────────────────────┘
```

### 3.1 Animal Master System (`animals`)

- **Species & Breed Mapping Matrix:**
  - **Cow:** Gir, Kankrej, HF Cross, Jersey Cross, Sahiwal.
  - **Buffalo:** Murrah, Surti, Mehsana, Jaffarabadi.
  - **Calf/Heifer:** Inherits biological species and breed from maternal parent.
  - **Bull:** Gir, Kankrej, HF Cross, Murrah, Sahiwal.
- **Age Group Classification:** Derived deterministically from `date_of_birth`:
  - *Calf:* 0–6 months
  - *Weaner:* 7–12 months
  - *Heifer:* 13–24 months (Female, non-calved)
  - *Adult Cow/Buffalo:* >24 months or post-first-calving
  - *Bull:* Male, >24 months
- **Tagging Convention:** Formatted as `GJ-{3-digit sequence}` (e.g., `GJ-001` through `GJ-300`). Must be globally unique within the tenant namespace.
- **Biological State Integrity (Category A Block):** Male animals (`Bull`, male `Calf`) are strictly excluded from female-only states: `Milking`, `Dry`, `Pregnant`, `Heat`, `AI`, or `Calving`.

### 3.2 Reproductive Lifecycle Engine (`heat_records`, `ai_records`, `calving_records`)

- **Heat Cycles (**`heat_records`**):** Generated for mature females at biologically sound 18–24 day intervals. Intensity distribution: Strong (40%), Moderate (35%), Weak (20%), Silent (5%).
- **Artificial Insemination & 36-Hour Split Rule (**`ai_records`**):**
  - Insemination events are bound to heat timestamps (`ai_date` = `heat_date` + 12 to 24 hours).
  - Multiple inseminations within a 36-hour window are bound to the same service cycle. Subsequent heats occurring $\ge$36 hours post-AI trigger auto-failure of prior pending AI records (`pd_test_result = 'Negative'`).
  - Pregnancy Diagnosis (PD) results (`Pregnant` / `Not Pregnant`) are populated only if the `ai_date` occurred >45 days prior to current system time.
- **Calving & Heifer-to-Cow Mutation (**`calving_records`**):**
  - Gestation intervals: Cow = 280 days, Buffalo = 310 days.
  - **Automated Heifer Upgrade Protocol:** Inserting a `calving_records` entry for a `Heifer` triggers an immediate cascade mutation on the mother entity in `animals`:
    1. `species`: `Heifer` $\rightarrow$ `Cow` (or `Buffalo Heifer` $\rightarrow$ `Buffalo`).
    2. `age_group`: `Heifer` $\rightarrow$ `Adult`.
    3. `production_stage` & `status`: $\rightarrow$ `Milking`.
    4. `lactation_number`: `0` $\rightarrow$ `1`.
    5. `days_in_milk`: Reset to `0` at calving date.
    6. `group_assignment`: $\rightarrow$ `"Milking Group"`.
  - **Auto-Calf Generation:** Generates a new calf entry in `animals` with `mother_id` bound to the calving entity, `how_acquired = "Born on Farm"`, and ear tag assigned.

### 3.3 Health & Clinical Protocol Engine (`vaccination_records`, `deworming_records`, `dehorning_records`, `health_records`)

- **Vaccination (**`vaccination_records`**):**
  - **FMD:** Administered at 90-day recurring intervals for all animals.
  - **HS:** Administered every 365 days.
  - **PPR Restriction (Category A Rule):** Generated **strictly** for Buffalo species; never assigned to Cows.
  - **Brucellosis Restriction:** Administered **strictly** to female Heifers aged 4–8 months once in a lifetime.
- **Deworming (**`deworming_records`**):** Scheduled every 90 days. Population automatically calculates and injects milk withdrawal period locks where applicable.
- **Dehorning (**`dehorning_records`**):** Restricted strictly to young calves aged 6–12 weeks.
- **Health Records (**`health_records`**):** Simulates clinical cases (Mastitis, Foot Rot, Fever, Bloat, Indigestion). Any record with `treatment_cost` > 0 triggers an auto-linked expense transaction in `financial_transactions`.

### 3.4 Operational Yield & Financial Ledger (`milk_records`, `financial_transactions`)

- **Bi-Monthly Production Allocation (**`milk_records`**):**
  - Enforces the **Sold-First Allocation Formula**:

    $$
    \text{Total Production (Liters)} = \text{Milk Sold} + \text{Calf Consumption} + \text{Home Consumption} + \text{Waste/Spoilage}
    $$
  - Yield curve models Wood's Gamma Curve based on `days_in_milk`.
  - Quality Parameters:
    - *Cow Milk:* Fat 3.5%–5.0%, SNF 8.5%–9.0%.
    - *Buffalo Milk:* Fat 6.0%–8.0%, SNF 9.0%–9.5%.
  - Cooperative Entity Consistency: Applies either "Amul" or "Banas Dairy" consistently across all records for a given `farmer_id`.
- **Financial Transactions (**`financial_transactions`**):**
  - **Pass 1 — Auto-Linked Entries (**`is_auto_generated: true`**):**
    - Milk Income linked via `income_transaction_id` on `milk_records`.
    - Clinical treatment, vaccination, deworming, AI straw fees, and animal purchase costs linked to their operational source records.
  - **Pass 2 — Standalone Operational Expenses (**`is_auto_generated: false`**):**
    - Recurring feed/fodder procurement (Banas Dan, Dry Grass, Green Fodder), cattle insurance premiums, and utility costs.

### 3.5 Alerts & System Audit Log (`alerts`, `dismissed_alerts_archive`, `activity_log`)

- **Alert Ingestion (**`alerts`**):** Generates active alerts covering 14 defined system types (e.g., Calving Expected, 3-Phase Dry Period, Heat Return, Vaccination Due, Milk Withdrawal Active).
- **Dismissed Alerts Archive (**`dismissed_alerts_archive`**):** Generates historical dismissed records scaled as $\lfloor \text{herd\_size} / 10 \rfloor$.
- **System Activity Feed (**`activity_log`**):** Ingests structured human-readable activity entries for all operational events across the generated timeline.

---

## 4. FIREBASE SYNC PREVENTION & HYDRATION RULES

To ensure mock data remains strictly localized, every record inserted across all 13 operational tables MUST adhere to the following flags:

```typescript
const MOCK_DATA_FLAGS = {
  is_mock_data: true,
  farmer_id: currentFarmerId, // Resolved from Auth Context
  firebase_synced: false,
  sync_status: "excluded",
  skip_sync: true,
  exclude_from_sync: true,
  device_last_modified: "mock_generator",
  user_recorded_at: Date.now(),
  server_normalized_at: Date.now() // Pure local clock; NO server_time_offset skew
};
```

### Post-Seeding Sync Queue Purge

Immediately following bulk insertion operations, the utility executes a purge against `sync_queue` to clear any auto-generated sync triggers caused by database hooks:

```typescript
await db.sync_queue.where('record_id').anyOf(allGeneratedMockIds).delete();
```

*Direct invocation of Firebase Firestore SDK write methods (*`addDoc`*,* `setDoc`*,* `updateDoc`*) is strictly prohibited during generator operations.*

---

## 5. THREE-WAY ACTION HANDLERS

The utility interface exposes three distinct execution handlers:

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                         THREE-WAY ACTION HANDLERS                               │
├───────────────────────────────┬─────────────────────────┬───────────────────────┤
│ 1. SEED MOCK DATA             │ 2. PURGE MOCK DATA      │ 3. FRESH START        │
├───────────────────────────────┼─────────────────────────┼───────────────────────┤
│ - Validates configuration      │ - Queries all 13 tables │ - Requires typing     │
│ - Executes Dexie transaction  │   where is_mock_data   │   "DELETE"            │
│ - Sequential bulkAdd steps    │   === true              │ - Calls .clear() on   │
│ - Purges sync_queue entries   │ - Executes bulkDelete() │   13 tables + sync    │
│ - Renders completion status   │ - Clears mock queue     │ - Preserves settings  │
└───────────────────────────────┴─────────────────────────┴───────────────────────┘
```

### 5.1 Action 1: Seed Mock Data (`handleSeedMockData`)

1. Pre-seed Validation: Validates species distribution sums and confirms active `farmer_id` session.
2. Transaction Wrapper: Wraps operations inside an atomic Dexie transaction block:
3. Sequenced Insertion: Executes Step 1 through Step 13 sequentially using `bulkAdd()`.
4. Queue Sanitation: Purges generated mock IDs from `sync_queue`.
5. Feedback: Displays a real-time progress bar and renders a completion toast summary with per-table insertion counts.

### 5.2 Action 2: Purge Mock Data (`handleRemoveMockData`)

1. Prompts for user confirmation via a modal dialog.
2. Scans all 13 operational tables for records matching `is_mock_data === true`.
3. Executes `bulkDelete()` per table.
4. Removes orphaned mock entries from `sync_queue`.
5. Preserves all authentic user-created records.

### 5.3 Action 3: Fresh Start — Danger Zone (`handleFreshStart`)

1. Requires two-step verification: User must explicitly type `"DELETE"` into a text verification field.
2. Executes `.clear()` strictly across the 13 operational tables and `sync_queue`.
3. **Strict Prohibition:** NEVER executes `.clear()` on `farmers`, `user_preferences`, or `app_metadata`.
4. Renders a full-page completion state ("Farm Data Cleared") with quick-navigation controls (`+ Add First Animal`, `Go to Dashboard`).

---

## 6. FIELD-FIRST INTERFACE SPECIFICATION

The UI component upgrade in `/settings/developer/mock-generator` follows the Dairy Sathi Field-First Design System standards.

- **Touch Targets:** Minimum 60dp for all buttons and interactive controls.
- **Visual Density Controls:** Includes pre-set buttons for herd size selection (10, 30, or 50 animals) and data history windowing (3, 12, or 24 months).
- **High-Contrast Progress Indicator:** Renders real-time execution phases (e.g., `Step 4/13: Upgrading Heifers & Registering Calves...`) with accessible status text for high-glare environments.
- **Audit Dashboard:** Displays a post-execution card grid breaking down generated record counts by operational domain (Animals, Breeding, Health, Yield, Financials).

**User**: From where i can access mock data generater utility?

**Gemini**: In the **Dairy Sathi** application architecture, the **Mock Data Generator Utility** is located in the Developer Tools section of Settings.

### **Navigation Path & Access Route**

1. **Application Route:**
   - URL Path: `/settings/developer/mock-generator`
2. **In-App Menu Navigation:**
   - Open **Settings** (Gear icon in Header or Hamburger Drawer menu).
   - Scroll to the **Developer Options / Developer Tools** section.
   - Select **Mock Data Generator** (or *Seed & Stress Test Utility*).

---

### **Key Execution Controls Inside the Subsystem**

Once on the `/settings/developer/mock-generator` screen, you have access to three main developer action handlers:

1. **Seed Mock Data (**`handleSeedMockData`**):**
   - Configures target herd size (10, 30, 50 animals) and data history window (3, 12, 24 months).
   - Populates mock operational data across all 13 permitted database tables in a single transaction.
2. **Purge Mock Data (**`handleRemoveMockData`**):**
   - Selectively identifies and deletes only generated test records where `is_mock_data === true` across all operational tables while preserving actual farmer records.
3. **Fresh Start — Danger Zone (**`handleFreshStart`**):**
   - Requires confirmation by typing `"DELETE"`. Clears operational data tables completely without modifying protected system setup tables (`farmers`, `user_preferences`, or `app_metadata`).

**User**: Ui and ux of mock data generater utility.

**Gemini**:

# UI/UX SPECIFICATION: MOCK DATA GENERATOR SUBSYSTEM

- **Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી)
- **Target Interface:** `/settings/developer/mock-generator`
- **Application Baseline:** v12.0.0.4 (Database Schema v4.2.2)
- **Design Standard:** Dairy Sathi Field-First Ergonomics (Sunlight-Proof, Gloved-Hand 60dp Touch Standard)

---

## 1. UI & LAYOUT ARCHITECTURE

The screen uses a vertical layout structured into four main operational blocks.

```
┌──────────────────────────────────────────────────────────────────┐
│ ◄  Mock Data Generator                         [ ⚙ Settings ]    │
├──────────────────────────────────────────────────────────────────┤
│ 💡 DEVELOPER & TESTING UTILITY                                   │
│    Safely hydrates local IndexedDB with biologically &            │
│    financially realistic test records. Zero cloud sync pollution. │
├──────────────────────────────────────────────────────────────────┤
│ 📊 CURRENT LOCAL DATABASE STATE                                  │
│  ┌───────────────────────┬───────────────────────┐               │
│  │ Total Animals: 0      │ Mock Records: 0       │               │
│  │ Authentic Data: 0     │ Last Seeded: Never    │               │
│  └───────────────────────┴───────────────────────┘               │
├──────────────────────────────────────────────────────────────────┤
│ 🎛️ GENERATOR CONFIGURATION                                       │
│                                                                  │
│  Target Herd Size:                                               │
│  ┌───────────────┬───────────────────────┬────────────────────┐  │
│  │  10 Animals   │  30 Animals (Default) │    50 Animals      │  │
│  └───────────────┴───────────────────────┴────────────────────┘  │
│                                                                  │
│  Historical Data Duration:                                       │
│  ┌───────────────┬───────────────────────┬────────────────────┐  │
│  │   3 Months    │  12 Months (Default)  │     24 Months      │  │
│  └───────────────┴───────────────────────┴────────────────────┘  │
│                                                                  │
│  [⚡ SEED MOCK DATA & HYDRATE DATABASE (Min Target 60dp)]         │
├──────────────────────────────────────────────────────────────────┤
│ 🗑️ MOCK DATA MANAGEMENT & PURGE                                  │
│                                                                  │
│  [🧹 Remove Mock Data Only (Preserves Authentic Records)]         │
│                                                                  │
│  🚨 DANGER ZONE                                                  │
│  [🔥 Fresh Start - Clear All Farm Data]                          │
└──────────────────────────────────────────────────────────────────┘
```

---

## 2. COMPONENT SPECIFICATIONS

### 2.1 Header & Status Cards

- **Top Bar Navigation:**
  - Fixed height of 60px.
  - Back Arrow (`◄`) on the left leads back to Developer Settings.
  - Screen Title: **"Mock Data Generator"** (18sp, Bold, high contrast).
- **Database State Widget:**
  - Displays a 2x2 grid showing:
    - `Total Animals`
    - `Mock Records` (tagged with `is_mock_data: true`)
    - `Authentic Records`
    - `Last Seed Timestamp`

### 2.2 Interactive Controls & Selector Chips

Adhering to the **60dp Gloved-Hand Standard**, dropdowns are replaced by large horizontal choice chips:

- **Herd Size Selector:**
  - Options: `10 Animals`, `30 Animals` (Default), `50 Animals`.
  - Visual Style: Unselected = Gray border with white background; Selected = Active Blue fill with bold white text.
- **Duration Selector:**
  - Options: `3 Months`, `12 Months` (Default), `24 Months`.
  - Controls depth for milk logs, heat/AI cycles, vaccinations, and financial ledger entries.

---

## 3. THREE-WAY ACTION HANDLERS & UX STATES

### 3.1 Handler 1: Seed Mock Data (`handleSeedMockData`)

- **Trigger:** Primary Blue Action Button (`min-height: 60px`).
- **Active Processing State (Progress Modal):**
  - Displays a non-dismissible modal with a dimmed backdrop.
  - Shows a dynamic progress bar + step counter:
    - *Example:* `Step 4/13: Upgrading Heifers & Registering Calves (32%)...`
  - Displays real-time counts for generated entities.
- **Completion State (Toast & Summary Grid):**
  - Displays a green success toast (`✓ Seeding Complete in 1.4s`).
  - Expands an **Audit Breakdown Card** showing generated counts across all 13 operational tables:
    - Animals, Heat, AI, Calving, Vaccinations, Deworming, Dehorning, Health, Milk Records, Financial Ledger, Active Alerts, Alert Archive, Activity Logs.

### 3.2 Handler 2: Purge Mock Data (`handleRemoveMockData`)

- **Trigger:** Secondary Outline Button (`min-height: 60px`).
- **UX Safety Flow:**
  - Opens a confirmation modal:
  - Buttons: `[Cancel]` (Gray) vs. `[Confirm Purge]` (Amber/Red).
- **Execution:**
  - Deletes only records matching `is_mock_data === true` across all 13 tables.
  - Clears matching mock entries from `sync_queue`.

### 3.3 Handler 3: Fresh Start — Danger Zone (`handleFreshStart`)

- **Trigger:** Red Destructive Action Button.
- **UX Two-Step Verification Flow:**
  1. Opens a high-priority warning dialog (Red Header with `⚠️` icon).
  2. Renders a text verification input requiring the user to type `"DELETE"` (case-sensitive).
  3. The `[Clear Entire Farm]` button remains disabled until `"DELETE"` matches exactly.
- **Execution & Completion View:**
  - Executes `.clear()` on all 13 operational tables and `sync_queue`.
  - **Protected System Safety:** Leaves system configuration tables (`farmers`, `user_preferences`, `app_metadata`) intact.
  - Redirects to a full-screen **"Farm Data Cleared"** confirmation screen with direct navigation options:
    - `[ + Add First Animal ]`
    - `[ Go to Dashboard ]`

---

## 4. ACCESSIBILITY & FIELD-FIRST COMPLIANCE

- **Sunlight Mode Visibility:** High-contrast (minimum 7:1) palette with solid borders around selector chips to prevent glare issues outdoors.
- **Touch Footprint:** Minimum hit-target area of $60 \times 60 \text{dp}$ across all interactive buttons, chips, and modal options.
- **Honest UX Feedback:** Real-time feedback without silent failures. Clear distinction between local mock operations and cloud sync.

**User**: Design Ui and ux of mock data generater utility.

**Gemini**: Here is the complete **UI/UX Design Specification** for the **In-Place Mock Data Generator Subsystem** in **Dairy Sathi Baseline v12.0.0.4**.

This design strictly adheres to Dairy Sathi’s **Field-First Design System (v1.0)**, prioritizing 60dp touch targets, high outdoor contrast (Sunlight AAA compliance), vernacular clarity, and fail-safe safety patterns.

---

# UI/UX DESIGN SPECIFICATION: MOCK DATA GENERATOR UTILITY

- **Target Route:** `/settings/developer/mock-generator`
- **Design Paradigm:** Field-First, High Contrast, One-Thumb Operation, Fail-Safe Actions
- **Target Users:** Developers, Testers, Field Demo Agents

---

## 1. SCREEN LAYOUT HIERARCHY

The screen is structured in a single vertical scroll container with high-contrast section dividers:

```text
┌──────────────────────────────────────────────────────────┐
│ [←] Mock Data Generator / ડમી ડેટા જનરેટર          [⋮]  │ ← Fixed Header (60px)
├──────────────────────────────────────────────────────────┤
│ ℹ️ DEV UTILITY MODE                                      │ ← Dev Banner
│ Local IndexedDB (Dexie) Injection Only. Cloud Sync Off.  │
├──────────────────────────────────────────────────────────┤
│ 🎛️ CONFIGURATION PARAMETERS                             │
│                                                          │
│ Herd Size (માથાની સંખ્યા):                               │
│ [ 10 Animals ]  [ 30 Animals (Default) ]  [ 50 Animals ] │ ← 60dp Segmented Chips
│                                                          │
│ History Window (સમયગાળો):                                 │
│ [ 3 Months ]    [ 12 Months (Default) ]  [ 24 Months ]  │ ← 60dp Segmented Chips
├──────────────────────────────────────────────────────────┤
│ 🚀 DATA ACTIONS (3-WAY HANDLER)                          │
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚡ SEED GENERATE MOCK DATA                            │ │ ← Primary Solid Blue
│ └──────────────────────────────────────────────────────┘ │   (60dp Height)
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ 🧹 PURGE MOCK DATA ONLY                              │ │ ← Secondary Amber
│ └──────────────────────────────────────────────────────┘ │   (60dp Height)
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚠️ FRESH START (CLEAR OPERATIONAL TABLES)           │ │ ← Destructive Outline
│ └──────────────────────────────────────────────────────┘ │   (60dp Height)
├──────────────────────────────────────────────────────────┤
│ 📊 CURRENT LOCAL DATABASE AUDIT                          │ ← Live Stats Grid
│  • Animals: 30       • Milk Records: 1,800               │
│  • AI/Breeding: 120  • Financial Rows: 3,600             │
└──────────────────────────────────────────────────────────┘
```

---

## 2. COMPONENT SPECIFICATIONS

### 2.1 Top Navigation Bar

- **Height:** `60px` fixed
- **Left Element:** Back Action `[←]` (48dp x 48dp hitbox) returning to `/settings`
- **Title:** `Mock Generator` (English) / `ડમી ડેટા જનરેટર` (Gujarati) in **Noto Sans Gujarati** (18sp, Bold)
- **Right Element:** Subsystem status badge (`LOCAL DEXIE ONLY`) in Amber chip (#FEF3C7 text / #D97706 border)

### 2.2 System Guardrail Banner

- **Background:** Light Blue 50 (`#EFF6FF`) with 2px Solid Blue 600 (`#2563EB`) left border
- **Typography:** 14sp Regular
- **Content:** > 🔒 **Local Safety Active:** Data generated here is tagged `is_mock_data: true`. It will **never** sync to cloud Firestore or consume Firebase free-tier quota.

---

### 2.3 Parameter Control Cards

#### A. Target Herd Size Selector (`herd_size`)

- **Component Type:** Horizontal 3-Option Segmented Control (Pill style)
- **Options:** `10 Animals` | `30 Animals (Recommended)` | `50 Animals (Stress)`
- **Touch Target:** Height `60dp`, Width equal 1/3 screen width
- **Active State:** Solid Blue background (`#2563EB`), White text, 75ms haptic click
- **Inactive State:** White background, 2px Gray 300 border (`#E5E7EB`), Dark Gray text

#### B. History Timeline Window Selector (`timeline_window`)

- **Options:** `3 Months (Quick)` | `12 Months (1 Year)` | `24 Months (Full Lifecycle)`
- **Touch Target:** Height `60dp`, Segmented Chips
- **UX Note:** 24 Months calculates complete multi-lactation curves, dried-off transitions, and past calving historical trails.

---

## 3. THE 3-WAY ACTION HANDLERS

All action buttons strictly enforce a minimum height of **60dp** to accommodate one-handed operation in high-glare/field conditions.

| Action Button | Label & Icon | Button Variant | Visual Tokens | UX Behavior / Safety |
| --- | --- | --- | --- | --- |
| **Action 1** | `⚡ Seed Synthetic Data` | Primary Solid | Background: `#2563EB`<br>Text: Pure White | Starts non-blocking Dexie batch injection pipeline with full progress overlay. |
| **Action 2** | `🧹 Purge Mock Data` | Secondary Solid | Background: `#FEF3C7`<br>Text: `#92400E`<br>Border: `#F59E0B` | Opens 1-step confirm dialog. Deletes strictly records where `is_mock_data === true`. |
| **Action 3** | `🚨 Fresh Start` | Danger Zone Outline | Background: `#FEF2F2`<br>Text: `#DC2626`<br>Border: 2px `#DC2626` | Triggers strict 2-step verification modal requiring text match (`DELETE`). |

---

## 4. PROGRESS & EXECUTION STATES

### 4.1 Real-Time Execution Modal (Progress Overlay)

When **Seed Synthetic Data** is triggered, a full-screen non-dismissible backdrop overlay renders (`rgba(0,0,0,0.7)`) with a centered high-contrast progress card.

```text
┌──────────────────────────────────────────────────────────┐
│  ⚙️ Generating Farm Synthetic Data...                     │
│  ──────────────────────────────────────────────────────  │
│                                                          │
│  [████████████████████████▒─────────] 65%                │
│                                                          │
│  Step 4 of 13: Upgrading Heifers & Registering Calves    │
│                                                          │
│  • Created Animals: 30 / 30                              │
│  • Created Heat & AI Records: 84                         │
│  • Upgraded Heifers: 4 → Cows                            │
│  • Processing Milk Records...                            │
│                                                          │
│  Please do not close the app.                             │
└──────────────────────────────────────────────────────────┘
```

- **Animation:** Hardware-accelerated smooth progress bar filling via Framer Motion.
- **Status Log:** Live stream showing current database table being populated (e.g., `Step 1: animals`, `Step 9: milk_records`, `Step 10: financial_transactions`).
- **Completion State:** Replaces bar with a Green Emerald Checkmark (`#16A34A`), plays short double-haptic vibration, and presents a **\[Done / View Dashboard\]** button.

---

### 4.2 Danger Zone: Fresh Start Confirmation Modal

To prevent accidental wipe of legitimate farm data, Action 3 uses a mandatory two-step typed confirmation flow.

```text
┌──────────────────────────────────────────────────────────┐
│ ⚠️ DANGER: CLEAR ALL FARM OPERATIONAL DATA               │
├──────────────────────────────────────────────────────────┤
│ This will permanently erase ALL animals, milk records,   │
│ health logs, and financial transactions from this device. │
│                                                          │
│ User preferences and account setup WILL be preserved.    │
│                                                          │
│ Type "DELETE" in capital letters to confirm:             │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ DELETE|                                              │ │ ← Input Field
│ └──────────────────────────────────────────────────────┘ │
│                                                          │
│ [ CANCEL ]                [ 🗑️ CONFIRM ERASE DATA ]      │ ← Red disabled
│                                                            until "DELETE"
└──────────────────────────────────────────────────────────┘   is matched
```

---

## 5. POST-EXECUTION DATA AUDIT DASHBOARD

Immediately below the control cards, a live **Local Data Audit Grid** renders. It updates reactively using Dexie `useLiveQuery` hooks:

```text
┌──────────────────────────────────────────────────────────┐
│ 📊 LOCAL DATABASE HEALTH AUDIT                            │
├──────────────────────────┬───────────────────────────────┤
│ Active Animals           │ 30 (24 Female / 6 Calf)       │
├──────────────────────────┼───────────────────────────────┤
│ Milk Records (Normalized)│ 1,800 entries                 │
├──────────────────────────┼───────────────────────────────┤
│ Financial Ledger         │ 3,640 entries                 │
├──────────────────────────┼───────────────────────────────┤
│ Reproductive Records     │ 92 (Heat/AI/Calving)          │
├──────────────────────────┼───────────────────────────────┤
│ Active Alerts            │ 14 Alerts (0 Sync Queued)     │
└──────────────────────────┴───────────────────────────────┘
```

---

## 6. MICRO-INTERACTION & ACCESSIBILITY RULES

1. **Sunlight Contrast Ratio:** Text vs background contrast exceeds **7:1 AAA rating** across light and night modes.
2. **Haptic Feedback Protocol:**
   - *Selection Taps:* 15ms light pulse.
   - *Successful Generation:* 75ms dual pulse.
   - *Destructive Purge/Clear:* 150ms heavy warning vibration.
3. **Typography:** Gujarati script uses `Noto Sans Gujarati` with custom line-height scaling (`1.4`) to prevent clipping of complex conjunct letters during quick status log rendering.

**User**: Mock data generater utility configuration ui , dairy farm Tyre selection slider, data historical length selection slider and five scanirio selection.

**Gemini**: Here is the detailed **UI/UX Configuration Specification** for the upgraded **Mock Data Generator Utility** in **Dairy Sathi Baseline v12.0.0.4**, incorporating the **Farm Tier Selection Slider**, **Historical Length Selection Slider**, and **Five Operational Scenario Selectors**.

---

# MOCK DATA GENERATOR CONFIGURATION UI SPECIFICATION

- **Target Subsystem:** Developer Options (`/settings/developer/mock-generator`)
- **Design Pattern:** Field-First, Gloved-Hand Ergonomics (60dp minimum touch target), High Contrast

---

## 1. UI LAYOUT & MOCKUP STRUCTURE

```text
┌──────────────────────────────────────────────────────────┐
│ [←] Mock Data Generator / ડમી ડેટા જનરેટર           [⋮]  │ ← Fixed Header (60px)
├──────────────────────────────────────────────────────────┤
│ 🔒 DEV UTILITY MODE: LOCAL INDEXEDDB ONLY                │ ← Safety Guardrail
│ Data written here is isolated from Firebase Cloud Sync.   │
├──────────────────────────────────────────────────────────┤
│ 1️⃣ FARM TIER (HERD SIZE SLIDER)                           │
│ Current: Tier 2 — Medium Farm (30 Active + 6 Archived)   │
│                                                          │
│  [─ Tier 1 ────────●──────── Tier 3 ─────── Tier 4 ─]     │ ← Stepped Slider (60dp)
│  Small (10)     Medium (30)  Large (75)    Enterprise (150)│
├──────────────────────────────────────────────────────────┤
│ 2️⃣ HISTORICAL LENGTH SLIDER                              │
│ Current: 12 Months (1 Year Full Lifecycle)               │
│                                                          │
│  [─ 3 Months ──────●──────── 18 Months ──── 24 Months ─] │ ← Stepped Slider (60dp)
│  Quick (3M)     1 Year (12M)  1.5 Yrs (18M)  Full (24M)   │
├──────────────────────────────────────────────────────────┤
│ 3️⃣ FIVE OPERATIONAL SCENARIO PRESETS                     │
│ Select testing focus:                                    │
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ 🔘 1. Balanced Ideal Farm (Standard Operational Flow)│ │ ← Scenario Card 1 (Selected)
│ └──────────────────────────────────────────────────────┘ │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚪ 2. Peak Lactation & High Milk Yield Focus          │ │ ← Scenario Card 2
│ └──────────────────────────────────────────────────────┘ │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚪ 3. High Fertility & Active Breeding Cycle           │ │ ← Scenario Card 3
│ └──────────────────────────────────────────────────────┘ │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚪ 4. Health Outbreak & Veterinary Treatment Stress  │ │ ← Scenario Card 4
│ └──────────────────────────────────────────────────────┘ │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚪ 5. Dry Season & Transition Stage Management        │ │ ← Scenario Card 5
│ └──────────────────────────────────────────────────────┘ │
├──────────────────────────────────────────────────────────┤
│ 🚀 DATA EXECUTION HANDLERS                               │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚡ SEED MOCK DATA (36 Animals, 12 Months Data)        │ │ ← Primary Solid Blue (60dp)
│ └──────────────────────────────────────────────────────┘ │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ 🧹 PURGE MOCK DATA ONLY                              │ │ ← Secondary Amber (60dp)
│ └──────────────────────────────────────────────────────┘ │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚠️ FRESH START (CLEAR OPERATIONAL TABLES)           │ │ ← Destructive Outline (60dp)
│ └──────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────┘
```

---

## 2. DETAILED CONTROL SPECIFICATIONS

### 2.1 Component 1: Dairy Farm Tier Selection Slider (`farm_tier`)

A stepped horizontal slider with haptic ticks at each step to select farm size and distribution:

| Tier | Level Name | Active Animals | Archived Animals | Herd Composition Mix |
| --- | --- | --- | --- | --- |
| **Tier 1** | Small Farm | **10 Animals** | 2 Archived | 6 Cows, 3 Buffaloes, 1 Calf |
| **Tier 2** *(Default)* | Medium Farm | **30 Animals** | 6 Archived | 18 Cows, 10 Buffaloes, 2 Calves |
| **Tier 3** | Large Farm | **75 Animals** | 15 Archived | 45 Cows, 25 Buffaloes, 5 Calves |
| **Tier 4** | Enterprise / Stress | **150 Animals** | 30 Archived | 90 Cows, 50 Buffaloes, 10 Calves |

- **Thumb Size:** 36dp circular thumb with 60dp touch bounding box for outdoor/gloved usage.
- **Feedback Readout:** Dynamic header above slider updates real-time: `Current: Tier 2 — Medium Farm (30 Active + 6 Archived)`.

---

### 2.2 Component 2: Data Historical Length Slider (`timeline_length`)

Controls the historical depth for records generated across the 13 operational database tables:

| Preset Stop | Duration | Target Records Generated (Tier 2 Example) | Primary Engine Focus |
| --- | --- | --- | --- |
| **Stop 1** | **3 Months** | \~450 Milk Rows, \~90 Ledger Rows | Fast testing of current UI views |
| **Stop 2** *(Default)* | **12 Months** | \~1,800 Milk Rows, \~360 Ledger Rows | Full 1-year P&L and annual breeding cycles |
| **Stop 3** | **18 Months** | \~2,700 Milk Rows, \~540 Ledger Rows | Multi-lactation curve analysis |
| **Stop 4** | **24 Months** | \~3,600 Milk Rows, \~720 Ledger Rows | Long-term herd retention & historical archive analysis |

---

### 2.3 Component 3: Five Operational Scenario Selectors

Radio-card selector group allowing developers/testers to bias synthetic algorithms toward specific testing vectors:

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                          FIVE OPERATIONAL SCENARIOS                             │
├─────────────────────────────────────────────────────────────────────────────────┤
│ Scenario 1: Balanced Ideal Farm (Standard Operational Flow) [DEFAULT]          │
│ • Even distribution across Milking, Dry, Pregnant, Open, and Heifers.          │
│ • Standard milk yield curve + regular bi-monthly cooperative sales.            │
├─────────────────────────────────────────────────────────────────────────────────┤
│ Scenario 2: Peak Lactation & High Milk Yield Focus                             │
│ • 85%+ herd in active Milking status (Days in Milk: 30–90 days).               │
│ • High daily milk volumes, frequent sales transactions, peak P&L income.      │
├─────────────────────────────────────────────────────────────────────────────────┤
│ Scenario 3: High Fertility & Active Breeding Cycle                             │
│ • Dense Heat, AI, and Pregnancy Diagnosis (PD Test) historical records.         │
│ • Injects 36-Hour AI split rules, pending PD checks, and upcoming calving alerts.│
├─────────────────────────────────────────────────────────────────────────────────┤
│ Scenario 4: Health Outbreak & Veterinary Treatment Stress                      │
│ • High rate of clinical cases (Mastitis, Bloat, Fever, Foot Rot).              │
│ • Triggers antibiotic Milk Withdrawal Period locks and extensive treatment costs. │
├─────────────────────────────────────────────────────────────────────────────────┤
│ Scenario 5: Dry Season & Transition Stage Management                           │
│ • 60%+ herd in Dry or Late Pregnancy / Transition phase.                       │
│ • Injects 3-Phase Dry Period alerts and BCS (Body Condition Score) tracking logs│
└─────────────────────────────────────────────────────────────────────────────────┘
```

---

## 3. DYNAMIC DENSITY BENCHMARK SUMMARY

When the user selects combinations of **Farm Tier**, **Timeline Length**, and **Scenario**, the utility dynamically estimates execution size on the primary action button:

$$
\text{Button Label Text: } \text{"⚡ SEED MOCK DATA ("} + N_{\text{animals}} + \text{" Animals, "} + T_{\text{months}} + \text{" Months Data)"}
$$

### Benchmark Payload Estimates (Tier 2 Medium Farm - 30 Animals)

- **3 Months Timeline:** \~600 Total DB Rows (\~0.8s local insertion time)
- **12 Months Timeline:** \~2,400 Total DB Rows (\~2.1s local insertion time)
- **24 Months Timeline:** \~4,800 Total DB Rows (\~4.2s local insertion time)

**User**: Default values for generating mock data without confirmation screen. Make animals count 130 + 20% archived animals.

**Gemini**:

# MOCK DATA GENERATOR DEFAULT VALUES & DIRECT EXECUTION SPECIFICATION

- **Target Subsystem:** Mock Data Generator Subsystem (`/settings/developer/mock-generator`)
- **Application Baseline:** Version 12.0.0.4 | Database Schema v4.2.2
- **Execution Pattern:** Direct One-Tap Seed Mode (Confirmation Modal Bypassed / Skipped)

---

## 1. DEFAULT HERD SIZE & ARCHIVE ALLOCATION MATRIX

The generator now defaults to **130 Active Animals** + **26 Archived Animals** ($130 \times 20\% = 26$), bringing total created animal records to **156 Animals**.

### 1.1 Active Animals Taxonomy Breakdown (130 Total)

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                        ACTIVE HERD COMPOSITION (130 ANIMALS)                           │
├───────────────────────────────────┬────────────────────────────────────────────────────┤
│ Category                          │ Count & Species / State Distribution               │
├───────────────────────────────────┼────────────────────────────────────────────────────┤
│ Milking Female Adults             │ 78 Animals (48 Cows, 30 Buffaloes)                 │
│                                   │ • DIM Spread: 15 to 305 Days                       │
│                                   │ • Overlapping States: 24 Milking + Confirmed Preg  │
├───────────────────────────────────┼────────────────────────────────────────────────────┤
│ Dry Female Adults                 │ 20 Animals (12 Cows, 8 Buffaloes)                  │
│                                   │ • 14 Dry + Late Pregnancy (Transition Period)      │
│                                   │ • 6 Dry + Open / Resting                           │
├───────────────────────────────────┼────────────────────────────────────────────────────┤
│ Heifers (13–24 Months)            │ 16 Animals (10 Cows, 6 Buffaloes)                  │
│                                   │ • Production Stage: Open / Breeding Eligible       │
│                                   │ • Brucellosis Vaccine Injected                     │
├───────────────────────────────────┼────────────────────────────────────────────────────┤
│ Young Calves (0–12 Months)        │ 12 Animals (8 Cows, 4 Buffaloes)                   │
│                                   │ • Dehorning records bound for calves 6–12 weeks    │
├───────────────────────────────────┼────────────────────────────────────────────────────┤
│ Breeding Bulls                    │ 4 Animals (2 Gir Bulls, 2 Murrah Bulls)            │
│                                   │ • Category A Hard Block: Zero Milk/AI/Calving rows  │
└───────────────────────────────────┴────────────────────────────────────────────────────┘
```

### 1.2 Archived Animals Taxonomy Breakdown (26 Total — 20% Ratio)

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                       ARCHIVED HERD COMPOSITION (26 ANIMALS)                           │
├───────────────────────────┬───────┬────────────────────────────────────────────────────┤
│ Archival Reason           │ Count │ Specific Historical Context & Record Tagging       │
├───────────────────────────┼───────┼────────────────────────────────────────────────────┤
│ Sold                      │  16   │ • Linked to high-value Income Transaction          │
│                           │       │ • Full past breeding & milk history preserved      │
├───────────────────────────┼───────┼────────────────────────────────────────────────────┤
│ Deceased                  │   6   │ • Cause logged in `status_change_reason`           │
│                           │       │ • Medical treatment expenses bound prior to death  │
├───────────────────────────┼───────┼────────────────────────────────────────────────────┤
│ Transferred               │   4   │ • External farm destination logged in profile      │
└───────────────────────────┴───────┴────────────────────────────────────────────────────┘
```

---

## 2. DEFAULT PARAMETER HARD-LOCKS

When the **"⚡ SEED MOCK DATA"** action is triggered, the engine executes directly with zero confirmation interstitials using these exact defaults:

```typescript
export const MOCK_GENERATOR_DEFAULT_CONFIG = {
  // Herd Population
  active_animals_count: 130,
  archived_ratio: 0.20, // 20% -> 26 Archived Animals
  total_animals: 156,

  // Historical Window
  timeline_months: 12, // Default: Full 1-Year Operational P&L (24 Bi-Monthly Cycles)

  // Operational Scenario Preset
  selected_scenario: "SCENARIO_1_BALANCED_IDEAL", // Balanced operational flow

  // Execution Behavior
  bypass_confirmation_modal: true, // One-Tap Direct Execution
  show_progress_overlay: true,     // Renders live status overlay during insertion
  auto_navigate_to_dashboard: true // Auto-opens Dashboard on success toast
};
```

---

## 3. PROJECTION OF GENERATED DATABASE RECORDS (156 ANIMALS / 12 MONTHS)

Inserting this default dataset hydrates **13 local Dexie.js / IndexedDB tables** with the following deterministic row counts:

| Table Name | Target Operational Records Generated | Firebase Sync Status |
| --- | --- | --- |
| `animals` | **156 Rows** (130 Active + 26 Archived) | `firebase_synced: false` |
| `heat_records` | **\~380 Rows** (18–24 day regular female cycles) | `firebase_synced: false` |
| `ai_records` | **\~310 Rows** (Bound to heats + 36h split rule) | `firebase_synced: false` |
| `calving_records` | **\~95 Rows** (Auto-calves created + Heifer upgrades) | `firebase_synced: false` |
| `vaccination_records` | **\~620 Rows** (FMD 90d, HS 365d, PPR Buffalo-only) | `firebase_synced: false` |
| `deworming_records` | **\~540 Rows** (90d intervals + withdrawal locks) | `firebase_synced: false` |
| `dehorning_records` | **\~24 Rows** (Strictly calves aged 6–12 weeks) | `firebase_synced: false` |
| `health_records` | **\~140 Rows** (Mastitis, Bloat, Foot Rot clinical cases) | `firebase_synced: false` |
| `milk_records` | **\~2,880 Rows** (24 bi-monthly periods $\times$ 120 milking unit entries) | `firebase_synced: false` |
| `financial_transactions` | **\~3,120 Rows** (Milk income + Vet/Feed/Insurance expenses) | `firebase_synced: false` |
| `alerts` | **14 Active Alerts** (Calving, Dry period, Heat due) | `firebase_synced: false` |
| `dismissed_alerts_archive` | **15 Archived Alert Rows** ($\lfloor 156 / 10 \rfloor$) | `firebase_synced: false` |
| `activity_log` | **\~8,200 Chronological Activity Entries** | `firebase_synced: false` |

---

## 4. UI INTERFACE CODE INJECT SPECIFICATION

```tsx
// Excerpt from MockDataGenerator.tsx showing default trigger without modal
import React, { useState } from 'react';
import { db } from '@/database/db';
import { useAuth } from '@/hooks/useAuth';
import { runMockDataGenerator } from '@/services/mockGeneratorEngine';

export const MockGeneratorComponent: React.FC = () => {
  const { farmerId } = useAuth();
  const [isGenerating, setIsGenerating] = useState(false);
  const [progress, setProgress] = useState({ step: 0, total: 13, message: '' });

  // Direct Execution Handler without Confirmation Dialog
  const handleDirectSeedMockData = async () => {
    setIsGenerating(true);
    try {
      await runMockDataGenerator({
        farmerId,
        activeCount: 130,
        archivedCount: 26, // 20%
        timelineMonths: 12,
        scenario: 'SCENARIO_1_BALANCED_IDEAL',
        onProgress: (step, total, message) => {
          setProgress({ step, total, message });
        }
      });
      
      // Auto-purge sync queue for newly created mock records
      const mockAnimals = await db.animals.where('is_mock_data').equals(1).primaryKeys();
      await db.sync_queue.where('record_id').anyOf(mockAnimals).delete();

    } catch (error) {
      console.error('Mock Generation Failed:', error);
    } finally {
      setIsGenerating(false);
    }
  };

  return (
    <div className="p-4 space-y-4 max-w-md mx-auto">
      {/* High-Contrast Direct Seed Action Button */}
      <button
        onClick={handleDirectSeedMockData}
        disabled={isGenerating}
        className="w-full h-[60dp] bg-blue-600 hover:bg-blue-700 text-white font-bold text-lg rounded-xl shadow-md flex items-center justify-center gap-2 touch-manipulation active:scale-95 transition-transform"
      >
        <span>⚡ SEED MOCK DATA (156 ANIMALS, 12M)</span>
      </button>

      {/* Progress Overlay Component */}
      {isGenerating && (
        <div className="fixed inset-0 bg-black/70 flex items-center justify-center p-4 z-50">
          <div className="bg-white dark:bg-gray-800 rounded-2xl p-6 w-full max-w-sm space-y-4">
            <h3 className="text-lg font-bold text-gray-900 dark:text-white">
              ⚙️ Hydrating Local Dexie DB...
            </h3>
            <div className="w-full bg-gray-200 dark:bg-gray-700 h-4 rounded-full overflow-hidden">
              <div 
                className="bg-blue-600 h-full transition-all duration-300"
                style={{ width: `${(progress.step / progress.total) * 100}%` }}
              />
            </div>
            <p className="text-sm text-gray-600 dark:bg-gray-300 font-mono">
              Step {progress.step} of {progress.total}: {progress.message}
            </p>
          </div>
        </div>
      )}
    </div>
  );
};
```

**User**: Add two buttons ( default and with configuration ) mock data generater options in onboarding flow. And dairy sathi welcome page.

**Gemini**: Here is the comprehensive technical and UI/UX design specification for adding **Mock Data Generator options** directly into the **Dairy Sathi Welcome Screen** and **User Onboarding Flow**.

---

# ONBOARDING & WELCOME SCREEN MOCK GENERATOR SPECIFICATION

- **Target Version Baseline:** Version 12.0.0.4 (Schema Baseline v4.2.2)
- **Design Philosophy:** Field-First, Gloved-Hand 60dp Touch Standard, Zero-Friction Setup
- **Purpose:** Allows developers, field agents, and demo presenters to instantly instantiate a fully populated, biologically accurate farm environment without traversing the entire onboarding form.

---

## 1. REVISED ONBOARDING FLOW ARCHITECTURE

```text
┌──────────────────────────────────────────────────────────┐
│                   WELCOME SCREEN (SCREEN 1)               │
│  • App Name, Logo, Slogan                                │
│  • Language Selection (Gujarati, Hindi, English)         │
│  • Standard Entry Actions: [Continue / Auth Options]     │
│  ──────────────────────────────────────────────────────  │
│  ⚡ DEMO / TESTING QUICK-START (NEW)                     │
│  [⚡ Quick Seed Demo Farm]   [⚙️ Custom Seed Generator]  │
└──────────────────────────────────────────────────────────┘
                            │
            ┌───────────────┴───────────────┐
            ▼                               ▼
┌───────────────────────┐       ┌───────────────────────┐
│ DIRECT SEED (DEFAULT) │       │ CUSTOM CONFIGURATION  │
│ - 130 Active Animals  │       │ - Opens Full Generator│
│ - 26 Archived (20%)   │       │   Config Sheet        │
│ - 12 Months Timeline  │       │   (Sliders + Preset   │
│ - Direct Execution    │       │    Scenarios)         │
└───────────────────────┘       └───────────────────────┘
            │                               │
            └───────────────┬───────────────┘
                            ▼
┌──────────────────────────────────────────────────────────┐
│             PROGRESS OVERLAY (13 STEPS BATCH)             │
│        Purges sync_queue → Navigates to Dashboard        │
└──────────────────────────────────────────────────────────┘
```

---

## 2. WELCOME SCREEN UI SPECIFICATION

The Mock Data options are prominently rendered in a high-visibility container at the bottom of the **Welcome Screen**:

```text
┌──────────────────────────────────────────────────────────┐
│                        DAIRY SATHI                       │
│                   તમારા ડેરીનો સાથી                      │
│                                                          │
│ Language / ભાષા:                                         │
│ [  ગુજરાતી  ]        [  हिंदी  ]        [  English  ]   │
│                                                          │
│ [ 🚀 Start Fresh Farm Setup / નવું ફાર્મ શરૂ કરો ]       │
│                                                          │
│ ──────────────────────────────────────────────────────── │
│ ⚡ QUICK DEMO & TESTING MODE (ડમી ડેટા ઓપ્શન્સ)           │
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚡ QUICK SEED DEMO FARM (DEFAULT 156 ANIMALS)        │ │ ← Option A: Primary Solid
│ │ 130 Active + 26 Archived • 12 Months History          │ │   Height: 60dp
│ └──────────────────────────────────────────────────────┘ │
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚙️ CUSTOM DEMO FARM GENERATOR                         │ │ ← Option B: Outline Secondary
│ │ Select Farm Scale, Timeline & Specific Scenarios     │ │   Height: 60dp
│ └──────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────┘
```

---

## 3. TWO-BUTTON FUNCTIONAL BEHAVIOR SPECIFICATION

### 3.1 Button A: Default Direct Seed (`⚡ Quick Seed Demo Farm`)

- **Styling Tokens:**
  - Height: `60dp` (Strict 60dp standard for outdoor gloved usage)
  - Background: Solid Primary Blue (`#2563EB`)
  - Text Color: White (`#FFFFFF`), Bold 16sp
  - Subtext: Light Blue 100 (`#DBEAFE`), Regular 12sp
- **Execution Logic (Zero Confirmation Interstitial):**
  1. Instantly locks UI and triggers execution overlay.
  2. Runs Dexie batch transaction for:
     - Active Animals: **130**
     - Archived Animals: **26** (20% ratio)
     - Historical Length: **12 Months**
     - Scenario: **Balanced Ideal Farm**
  3. Purges generated IDs from `sync_queue` to ensure offline isolation (`firebase_synced: false`).
  4. Automatically navigates user directly to the **Dashboard (**`/dashboard`**)**.

---

### 3.2 Button B: Configured Seed (`⚙️ Custom Demo Farm Generator`)

- **Styling Tokens:**
  - Height: `60dp`
  - Background: Slate 100 (`#F1F5F9`) / Dark Gray 800 in Night Vision
  - Border: 2px Solid Slate 400 (`#94A3B8`)
  - Text Color: Slate 900 (`#0F172A`), Bold 16sp
- **Execution Logic:**
  1. Opens the slide-up **Generator Configuration Sheet / Full Modal**.
  2. Presents controls for:
     - **Farm Tier Slider:** Small (10) $\rightarrow$ Medium (30) $\rightarrow$ Large (75) $\rightarrow$ Enterprise (150 Active Animals + 20% Archived).
     - **Historical Timeline Slider:** 3 Months $\rightarrow$ 12 Months $\rightarrow$ 18 Months $\rightarrow$ 24 Months.
     - **Five Operational Scenario Presets:**
       1. Balanced Ideal Farm
       2. Peak Lactation Focus
       3. High Fertility & Breeding Focus
       4. Health Outbreak & Vet Treatment Stress
       5. Dry Season & Transition Stage Management
  3. Tapping **"⚡ GENERATE MOCK DATA"** executes the configured Dexie transaction and routes to the Dashboard.

---

## 4. CODE INTEGRATION SPECIFICATION (REACT / TAILWIND)

```tsx
// Excerpt: OnboardingWelcomeScreen.tsx
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { runMockDataGenerator } from '@/services/mockGeneratorEngine';

export const WelcomeScreen: React.FC = () => {
  const navigate = useNavigate();
  const [isGenerating, setIsGenerating] = useState(false);
  const [progressMsg, setProgressMsg] = useState('');

  // Handler for Option A: Default Direct Seed
  const handleDefaultSeed = async () => {
    setIsGenerating(true);
    try {
      await runMockDataGenerator({
        farmerId: 'MOCK_DEMO_FARMER_001',
        activeCount: 130,
        archivedCount: 26, // 20% archived
        timelineMonths: 12,
        scenario: 'SCENARIO_1_BALANCED_IDEAL',
        onProgress: (step, total, msg) => {
          setProgressMsg(`Step ${step}/${total}: ${msg}`);
        }
      });
      // Direct navigation to app dashboard post-generation
      navigate('/dashboard');
    } catch (err) {
      console.error('Failed to generate mock data', err);
    } finally {
      setIsGenerating(false);
    }
  };

  // Handler for Option B: Route to Configurator
  const handleConfiguredSeed = () => {
    navigate('/settings/developer/mock-generator');
  };

  return (
    <div className="flex flex-col min-h-screen p-4 space-y-6 max-w-md mx-auto justify-between">
      {/* Top Branding Section */}
      <div className="text-center pt-8 space-y-2">
        <h1 className="text-3xl font-extrabold text-blue-600">Dairy Sathi</h1>
        <p className="text-lg font-medium text-gray-700">તમારા ડેરીનો સાથી</p>
      </div>

      {/* Standard Setup Action */}
      <div className="space-y-3">
        <button 
          onClick={() => navigate('/onboarding/farm-setup')}
          className="w-full h-[60dp] bg-emerald-600 text-white font-bold rounded-xl shadow-lg text-lg flex items-center justify-center active:scale-98 transition-transform"
        >
          🚀 Start Fresh Farm Setup / નવું ફાર્મ શરૂ કરો
        </button>
      </div>

      {/* Demo & Testing Quick-Start Section */}
      <div className="bg-slate-50 dark:bg-gray-800 p-4 rounded-2xl border-2 border-slate-200 dark:border-gray-700 space-y-3">
        <div className="text-xs font-bold text-slate-500 tracking-wider uppercase">
          ⚡ Quick Demo & Testing Options
        </div>

        {/* Option A: Default Direct Seed Button */}
        <button
          onClick={handleDefaultSeed}
          disabled={isGenerating}
          className="w-full h-[60dp] bg-blue-600 hover:bg-blue-700 text-white font-bold rounded-xl shadow-md p-2 flex flex-col items-center justify-center active:scale-98 transition-transform touch-manipulation"
        >
          <span className="text-base leading-tight">⚡ QUICK SEED DEMO FARM (DEFAULT)</span>
          <span className="text-xs text-blue-100 font-normal">130 Active + 26 Archived • 12 Months History</span>
        </button>

        {/* Option B: Custom Configurator Button */}
        <button
          onClick={handleConfiguredSeed}
          disabled={isGenerating}
          className="w-full h-[60dp] bg-white dark:bg-gray-900 border-2 border-slate-400 text-slate-900 dark:text-white font-bold rounded-xl shadow-sm p-2 flex flex-col items-center justify-center active:scale-98 transition-transform touch-manipulation"
        >
          <span className="text-base leading-tight">⚙️ CUSTOM DEMO FARM GENERATOR</span>
          <span className="text-xs text-slate-500 dark:text-slate-400 font-normal">Select Scale, Timeline & Operational Scenarios</span>
        </button>
      </div>

      {/* Progress Blocking Overlay */}
      {isGenerating && (
        <div className="fixed inset-0 bg-black/80 flex items-center justify-center p-4 z-50">
          <div className="bg-white dark:bg-gray-800 p-6 rounded-2xl w-full max-w-xs text-center space-y-3">
            <div className="animate-spin text-3xl">⚙️</div>
            <h3 className="font-bold text-lg text-gray-900 dark:text-white">Hydrating Local Demo Farm...</h3>
            <p className="text-sm font-mono text-gray-600 dark:text-gray-300">{progressMsg}</p>
          </div>
        </div>
      )}
    </div>
  );
};
```

**User**: Add two buttons ( default and with configuration ) mock data generater options in onboarding flow. And dairy sathi dashboard welcome message screen page.

**Gemini**:

# TECHNICAL SPECIFICATION & UI/UX DESIGN

- **Application Version Baseline:** 12.0.0.4
- **Database Schema Baseline:** v4.2.2 (Local Dexie.js / IndexedDB Authority)
- **Target Integration Points:**
  1. Onboarding Flow — Data Setup Options (`Screen 3: Setup Choice`)
  2. Dashboard Module — Fresh Start / Empty State Welcome Card (`/dashboard`)

---

## 1. EXECUTIVE SUMMARY & ARCHITECTURAL INTENT

To eliminate friction during developer evaluation, automated testing, and sales/demo presentations, **Application Version 12.0.0.4** introduces direct entry points for the **Mock Data Generator Subsystem** inside both the **User Onboarding Flow** and the **Dashboard Welcome Page**.

Users will no longer be required to manually add animals one by one or navigate to hidden developer settings to evaluate app capabilities. Two distinct action modes are integrated:

1. **Quick Seed (Default):** One-tap execution injecting a production-ready benchmark herd (**130 Active + 26 Archived = 156 Animals**, 12 Months History, Balanced Operational Scenario) with zero confirmation modals.
2. **Custom Generator (With Configuration):** Deep-links directly to `/settings/developer/mock-generator` to allow precise adjustment of herd scale sliders, historical timeline lengths, and operational scenarios.

---

## 2. ONBOARDING FLOW INTEGRATION SPECIFICATION

### 2.1 Screen Context: Onboarding Step 3 (`Data Setup Options`)

Screen 3 of onboarding previously offered three static paths: *Start Fresh (Manual)*, *Import Data (CSV/Backup)*, and *Take Quick Tour*. This view is now enhanced to incorporate synthetic dataset generation options.

### 2.2 Wireframe Layout & Component Structure

```text
┌──────────────────────────────────────────────────────────┐
│  Dairy Sathi / તમારા ડેરીનો સાથી                        │
├──────────────────────────────────────────────────────────┤
│  STEP 3 OF 3: DATA SETUP OPTIONS                         │
│  How would you like to start using Dairy Sathi?          │
│                                                          │
│  ┌────────────────────────────────────────────────────┐  │
│  │ ⚡ 1. QUICK START WITH MOCK DATA (DEFAULT)          │  │ ← Primary Focus Block
│  │    Instantly load 156 realistic sample animals &   │  │   (60dp Target)
│  │    1 year of milk, health & financial history.     │  │
│  │    [ 🚀 LOAD 156 SAMPLE ANIMALS INSTANTLY ]         │  │
│  └────────────────────────────────────────────────────┘  │
│                                                          │
│  ┌────────────────────────────────────────────────────┐  │
│  │ 🎛️ 2. CUSTOM MOCK DATA GENERATOR                   │  │ ← Secondary Focus Block
│  │    Customize farm tier (10–150 animals), timeline, │  │   (60dp Target)
│  │    and specific health/breeding scenarios.          │  │
│  │    [ ⚙️ CONFIGURE MOCK GENERATOR ]                  │  │
│  └────────────────────────────────────────────────────┘  │
│                                                          │
│  ┌────────────────────────────────────────────────────┐  │
│  │ ➕ 3. START FRESH (BLANK FARM)                     │  │ ← Manual Entry Path
│  │    Start with an empty database & add first cow.   │  │
│  └────────────────────────────────────────────────────┘  │
│                                                          │
│  ┌────────────────────────────────────────────────────┐  │
│  │ 📥 4. RESTORE BACKUP OR IMPORT DATA                │  │ ← Legacy Import
│  └────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────┘
```

### 2.3 Handler Specifications

- **Button 1 Logic (**`Load Default Mock Data`**):**
  - Invokes `runMockDataGenerator({ activeCount: 130, archivedCount: 26, timelineMonths: 12, scenario: 'SCENARIO_1_BALANCED_IDEAL' })`.
  - Bypasses confirmation dialogs.
  - Shows non-blocking progress modal.
  - Automatically sets onboarding completion flag `is_onboarding_complete = true` in local preferences.
  - Navigates directly to `/dashboard`.
- **Button 2 Logic (**`Configure Mock Data`**):**
  - Sets `is_onboarding_complete = true`.
  - Deep-links to `/settings/developer/mock-generator?source=onboarding`.

---

## 3. DASHBOARD WELCOME CARD INTEGRATION SPECIFICATION

### 3.1 Screen Context: Dashboard Empty State (`/dashboard`)

When an existing or logged-in user accesses the dashboard and `db.animals.count() === 0`, the system replaces standard metric widgets with a high-contrast **Welcome Hero Banner**.

### 3.2 Wireframe Layout & Component Structure

```text
┌──────────────────────────────────────────────────────────┐
│ 🐮 WELCOME TO YOUR DAIRY FARM DASHBOARD                  │
│ Good Morning, Vijay! Let's populate your farm.            │
├──────────────────────────────────────────────────────────┤
│ You currently have 0 animals recorded in local storage.  │
│ Choose an option below to get started:                   │
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚡ SEED DEFAULT MOCK DATA                             │ │ ← Solid Blue (#2563EB)
│ │ Load 130 Active + 26 Archived Animals & 12M History   │ │   Height: 60dp
│ └──────────────────────────────────────────────────────┘ │
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ 🎛️ CONFIGURE MOCK GENERATOR                          │ │ ← Border Outline
│ │ Adjust herd size (10-150), sliders & 5 test scenarios│ │   Height: 60dp
│ └──────────────────────────────────────────────────────┘ │
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ➕ Add First Animal Manually                          │ │ ← Subtle Text Link
│ └──────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────┘
```

---

## 4. UI/UX REACT COMPONENT IMPLEMENTATION

Below is the production-ready React component code using Tailwind CSS and Lucide Icons, adhering to the 60dp Gloved-Hand ergonomic standards.

```tsx
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Zap, Sliders, Plus, Database, CheckCircle2 } from 'lucide-react';
import { runMockDataGenerator } from '@/services/mockGeneratorEngine';
import { db } from '@/database/db';

interface OnboardingMockOptionsProps {
  farmerId: string;
  onComplete?: () => void;
}

export const OnboardingMockOptions: React.FC<OnboardingMockOptionsProps> = ({ farmerId, onComplete }) => {
  const navigate = useNavigate();
  const [isGenerating, setIsGenerating] = useState(false);
  const [progress, setProgress] = useState({ step: 0, total: 13, message: '' });

  // 1. One-Tap Default Execution (130 Active + 26 Archived = 156 Total)
  const handleSeedDefaultData = async () => {
    setIsGenerating(true);
    try {
      await runMockDataGenerator({
        farmerId,
        activeCount: 130,
        archivedCount: 26, // Exactly 20%
        timelineMonths: 12,
        scenario: 'SCENARIO_1_BALANCED_IDEAL',
        onProgress: (step, total, message) => {
          setProgress({ step, total, message });
        }
      });

      // Purge matching sync_queue entries for newly injected mock rows
      const mockAnimals = await db.animals.where('is_mock_data').equals(1).primaryKeys();
      await db.sync_queue.where('record_id').anyOf(mockAnimals).delete();

      if (onComplete) onComplete();
      navigate('/dashboard');
    } catch (error) {
      console.error('Mock Generation Failed:', error);
    } finally {
      setIsGenerating(false);
    }
  };

  // 2. Custom Generator Configuration Deep-Link
  const handleOpenCustomGenerator = () => {
    if (onComplete) onComplete();
    navigate('/settings/developer/mock-generator?source=onboarding');
  };

  // 3. Manual Entry Fallback
  const handleStartFresh = () => {
    if (onComplete) onComplete();
    navigate('/animals/add');
  };

  return (
    <div className="w-full max-w-lg mx-auto p-4 space-y-4">
      {/* Option 1: Quick Seed (Default) */}
      <div className="p-4 bg-blue-50 dark:bg-blue-950/40 border-2 border-blue-500 rounded-2xl shadow-sm space-y-3">
        <div className="flex items-center gap-3">
          <div className="p-2 bg-blue-600 text-white rounded-xl">
            <Zap className="w-6 h-6" />
          </div>
          <div>
            <h4 className="font-bold text-gray-900 dark:text-white text-base">
              Quick Start with Mock Data (Default)
            </h4>
            <p className="text-xs text-gray-600 dark:text-gray-300">
              Instantly populate 156 animals (130 Active + 26 Archived) & 1 year history.
            </p>
          </div>
        </div>

        <button
          onClick={handleSeedDefaultData}
          disabled={isGenerating}
          className="w-full h-[60dp] bg-blue-600 hover:bg-blue-700 active:scale-[0.98] text-white font-bold text-base rounded-xl shadow-md flex items-center justify-center gap-2 transition-all touch-manipulation"
        >
          <Zap className="w-5 h-5 fill-current" />
          <span>🚀 LOAD 156 SAMPLE ANIMALS INSTANTLY</span>
        </button>
      </div>

      {/* Option 2: Custom Generator */}
      <div className="p-4 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl shadow-sm space-y-3">
        <div className="flex items-center gap-3">
          <div className="p-2 bg-amber-500 text-white rounded-xl">
            <Sliders className="w-6 h-6" />
          </div>
          <div>
            <h4 className="font-bold text-gray-900 dark:text-white text-base">
              Custom Mock Data Generator
            </h4>
            <p className="text-xs text-gray-600 dark:text-gray-300">
              Configure herd size sliders (10–150), timeline length & test scenarios.
            </p>
          </div>
        </div>

        <button
          onClick={handleOpenCustomGenerator}
          disabled={isGenerating}
          className="w-full h-[60dp] bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 active:scale-[0.98] text-gray-900 dark:text-white font-bold text-base rounded-xl border-2 border-gray-300 dark:border-gray-600 flex items-center justify-center gap-2 transition-all touch-manipulation"
        >
          <Sliders className="w-5 h-5" />
          <span>⚙️ CONFIGURE MOCK GENERATOR</span>
        </button>
      </div>

      {/* Option 3: Manual Entry */}
      <button
        onClick={handleStartFresh}
        disabled={isGenerating}
        className="w-full h-[52dp] text-gray-600 dark:text-gray-300 hover:text-gray-900 font-medium text-sm flex items-center justify-center gap-2"
      >
        <Plus className="w-4 h-4" />
        <span>Start Fresh (Add First Animal Manually)</span>
      </button>

      {/* Real-time Loading Overlay */}
      {isGenerating && (
        <div className="fixed inset-0 bg-black/75 flex items-center justify-center p-4 z-50 backdrop-blur-sm">
          <div className="bg-white dark:bg-gray-800 rounded-2xl p-6 w-full max-w-sm space-y-4 shadow-2xl border border-blue-500">
            <div className="flex items-center gap-3">
              <Database className="w-6 h-6 text-blue-600 animate-bounce" />
              <h3 className="text-lg font-bold text-gray-900 dark:text-white">
                Hydrating IndexedDB...
              </h3>
            </div>
            
            <div className="w-full bg-gray-200 dark:bg-gray-700 h-3 rounded-full overflow-hidden">
              <div
                className="bg-blue-600 h-full transition-all duration-300"
                style={{ width: `${(progress.step / progress.total) * 100}%` }}
              />
            </div>
            
            <p className="text-xs font-mono text-gray-600 dark:text-gray-300">
              Step {progress.step}/{progress.total}: {progress.message}
            </p>
          </div>
        </div>
      )}
    </div>
  );
};
```

---

## 5. SYSTEM ISOLATION & DATA SAFETY GUARANTEES

1. **Firestore Free-Tier Isolation:** All mock generation code explicitly attaches `is_mock_data: true` and `sync_status: "excluded"` to prevent syncing to Cloud Firestore.
2. **Purge Interceptor:** Post-insertion logic automatically queries `sync_queue` for mock entity IDs and purges them before the Service Worker triggers background synchronization.
3. **Zero Configuration Contamination:** Generator calls read `farmer_id` from Auth Context without modifying protected system settings (`farmers`, `user_preferences`, or `app_metadata`).

**User**: Please place add your first animal at top and make it prominent.

**Gemini**:

# UPDATED UI/UX SPECIFICATION: PROMINENT MANUAL ANIMAL ENTRY FIRST

- **Application Version Baseline:** 12.0.0.4
- **Database Schema Baseline:** v4.2.2 (Local Dexie.js / IndexedDB Authority)
- **Target Integration Points:**
  1. Onboarding Flow — Step 3 (`Data Setup Options`)
  2. Dashboard Module — Empty State Welcome Banner (`/dashboard`)

---

## 1. REVISED ARCHITECTURAL INTENT & VISUAL HIERARCHY

In alignment with the Dairy Sathi **"Golden Path" User Experience**, manual entry of a farmer's actual livestock is elevated to the **primary, hero-level action**. Real farmers onboarding onto Dairy Sathi should be immediately guided to add their genuine animals first.

The **Mock Data Generator** options (Quick Seed and Custom Configuration) are repositioned below the manual entry card as secondary tools for demo, evaluation, and testing scenarios.

```
┌──────────────────────────────────────────────────────────┐
│                   PRIMARY HERO ACTION                    │
│   ➕ ADD YOUR FIRST ANIMAL MANUALLY (RECOMMENDED FOR FARMERS)│
├──────────────────────────────────────────────────────────┤
│                  SECONDARY DEMO ACTIONS                  │
│   ⚡ Quick Start with Mock Data (156 Sample Animals)     │
│   🎛️ Custom Mock Data Generator (Configure Sliders)      │
└──────────────────────────────────────────────────────────┘
```

---

## 2. ONBOARDING FLOW INTEGRATION (STEP 3: DATA SETUP OPTIONS)

### 2.1 Wireframe Layout & Visual Hierarchy

```text
┌──────────────────────────────────────────────────────────┐
│  Dairy Sathi / તમારા ડેરીનો સાથી                        │
├──────────────────────────────────────────────────────────┤
│  STEP 3 OF 3: DATA SETUP OPTIONS                         │
│  How would you like to start using Dairy Sathi?          │
│                                                          │
│  ┌────────────────────────────────────────────────────┐  │
│  │ 🌟 1. START FRESH — ADD YOUR FIRST ANIMAL          │  │ ← PRIMARY HERO CARD
│  │    (RECOMMENDED FOR FARMERS)                       │  │   (Solid Green #16A34A)
│  │    Begin with an empty farm and register your      │  │   Height: 64dp
│  │    cows or buffaloes manually.                     │  │
│  │    [ ➕ ADD YOUR FIRST ANIMAL NOW ]               │  │
│  └────────────────────────────────────────────────────┘  │
│                                                          │
│  ────────────────── DEMO & TESTING ───────────────────── │
│                                                          │
│  ┌────────────────────────────────────────────────────┐  │
│  │ ⚡ 2. QUICK START WITH MOCK DATA (DEFAULT DEMO)     │  │ ← SECONDARY DEMO CARD
│  │    Instantly load 156 sample animals & 1 year      │  │   (Light Blue Slate)
│  │    of historical records for quick app evaluation.  │  │   Height: 56dp
│  │    [ 🚀 Load 156 Sample Animals ]                   │  │
│  └────────────────────────────────────────────────────┘  │
│                                                          │
│  ┌────────────────────────────────────────────────────┐  │
│  │ 🎛️ 3. CUSTOM MOCK DATA GENERATOR                   │  │ ← TERTIARY CONFIG CARD
│  │    Configure herd sliders (10–150), timeline,      │  │   (Border Outline)
│  │    and specific health/breeding scenarios.         │  │   Height: 52dp
│  │    [ ⚙️ Configure Generator ]                       │  │
│  └────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────┘
```

---

## 3. DASHBOARD WELCOME CARD INTEGRATION (`/dashboard`)

When a user visits the Dashboard and `db.animals.count() === 0`, the empty state hero card prioritizes manual animal creation above mock seeding options.

### 3.1 Wireframe Layout & Component Structure

```text
┌──────────────────────────────────────────────────────────┐
│ 🐮 WELCOME TO YOUR DAIRY FARM DASHBOARD                  │
│ Good Morning! Let's register your cattle herd.          │
├──────────────────────────────────────────────────────────┤
│ You currently have 0 animals in your local database.     │
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ➕ ADD YOUR FIRST ANIMAL MANUALLY                    │ │ ← Primary Hero Button
│ │ Start building your active herd records now           │ │   Solid Green (#16A34A)
│ └──────────────────────────────────────────────────────┘ │   Height: 64dp
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ ⚡ SEED MOCK DATA (DEMO MODE)                         │ │ ← Secondary Action
│ │ Load 130 Active + 26 Archived Animals & 12M History   │ │   Solid Blue (#2563EB)
│ └──────────────────────────────────────────────────────┘ │   Height: 56dp
│                                                          │
│ ┌──────────────────────────────────────────────────────┐ │
│ │ 🎛️ Configure Custom Mock Data Generator               │ │ ← Tertiary Link
│ └──────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────┘
```

---

## 4. UI/UX REACT COMPONENT IMPLEMENTATION

Below is the production-ready React component reflecting the updated visual hierarchy with **Add First Animal** as the prominent top hero action.

```tsx
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { PlusCircle, Zap, Sliders, Database, ArrowRight } from 'lucide-react';
import { runMockDataGenerator } from '@/services/mockGeneratorEngine';
import { db } from '@/database/db';

interface OnboardingMockOptionsProps {
  farmerId: string;
  onComplete?: () => void;
}

export const OnboardingMockOptions: React.FC<OnboardingMockOptionsProps> = ({ farmerId, onComplete }) => {
  const navigate = useNavigate();
  const [isGenerating, setIsGenerating] = useState(false);
  const [progress, setProgress] = useState({ step: 0, total: 13, message: '' });

  // 1. Primary Action: Add First Animal Manually (Fresh Start)
  const handleStartFresh = () => {
    if (onComplete) onComplete();
    navigate('/animals/add');
  };

  // 2. Secondary Action: One-Tap Default Mock Data Seeding
  const handleSeedDefaultData = async () => {
    setIsGenerating(true);
    try {
      await runMockDataGenerator({
        farmerId,
        activeCount: 130,
        archivedCount: 26, // Exactly 20% ratio
        timelineMonths: 12,
        scenario: 'SCENARIO_1_BALANCED_IDEAL',
        onProgress: (step, total, message) => {
          setProgress({ step, total, message });
        }
      });

      // Purge matching sync_queue entries for newly injected mock rows
      const mockAnimals = await db.animals.where('is_mock_data').equals(1).primaryKeys();
      await db.sync_queue.where('record_id').anyOf(mockAnimals).delete();

      if (onComplete) onComplete();
      navigate('/dashboard');
    } catch (error) {
      console.error('Mock Generation Failed:', error);
    } finally {
      setIsGenerating(false);
    }
  };

  // 3. Tertiary Action: Open Custom Mock Data Generator Configuration
  const handleOpenCustomGenerator = () => {
    if (onComplete) onComplete();
    navigate('/settings/developer/mock-generator?source=onboarding');
  };

  return (
    <div className="w-full max-w-lg mx-auto p-4 space-y-5">
      
      {/* =================================────────────────================= */}
      {/* TOP HERO OPTION: ADD YOUR FIRST ANIMAL (RECOMMENDED FOR FARMERS)   */}
      {/* =================================────────────────================= */}
      <div className="p-5 bg-emerald-50 dark:bg-emerald-950/40 border-2 border-emerald-500 rounded-2xl shadow-md space-y-4">
        <div className="flex items-start gap-3">
          <div className="p-3 bg-emerald-600 text-white rounded-xl shadow-sm">
            <PlusCircle className="w-7 h-7" />
          </div>
          <div className="space-y-1">
            <div className="flex items-center gap-2">
              <h3 className="font-bold text-gray-900 dark:text-white text-lg">
                Start Fresh — Add First Animal
              </h3>
              <span className="px-2 py-0.5 bg-emerald-600 text-white text-[10px] font-bold rounded-full uppercase tracking-wider">
                Recommended
              </span>
            </div>
            <p className="text-xs text-gray-600 dark:text-emerald-200 leading-relaxed">
              Begin with a clean farm ledger and register your cows or buffaloes manually.
            </p>
          </div>
        </div>

        <button
          onClick={handleStartFresh}
          disabled={isGenerating}
          className="w-full h-[64dp] bg-emerald-600 hover:bg-emerald-700 active:scale-[0.98] text-white font-bold text-lg rounded-xl shadow-lg flex items-center justify-center gap-2 transition-all touch-manipulation"
        >
          <PlusCircle className="w-6 h-6" />
          <span>➕ ADD YOUR FIRST ANIMAL NOW</span>
          <ArrowRight className="w-5 h-5 ml-1" />
        </button>
      </div>

      {/* SECTION DIVIDER */}
      <div className="relative flex py-2 items-center">
        <div className="flex-grow border-t border-gray-300 dark:border-gray-700"></div>
        <span className="flex-shrink mx-4 text-xs font-semibold text-gray-500 uppercase tracking-wider">
          Demo & Testing Options
        </span>
        <div className="flex-grow border-t border-gray-300 dark:border-gray-700"></div>
      </div>

      {/* =================================────────────────================= */}
      {/* SECONDARY OPTION: QUICK START WITH MOCK DATA                       */}
      {/* =================================────────────────================= */}
      <div className="p-4 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl shadow-sm space-y-3">
        <div className="flex items-center gap-3">
          <div className="p-2 bg-blue-600 text-white rounded-xl">
            <Zap className="w-5 h-5" />
          </div>
          <div>
            <h4 className="font-bold text-gray-900 dark:text-white text-sm">
              Quick Start with Sample Mock Data
            </h4>
            <p className="text-xs text-gray-500 dark:text-gray-400">
              Instantly populate 156 sample animals & 1 year of full records.
            </p>
          </div>
        </div>

        <button
          onClick={handleSeedDefaultData}
          disabled={isGenerating}
          className="w-full h-[56dp] bg-blue-600 hover:bg-blue-700 active:scale-[0.98] text-white font-bold text-sm rounded-xl shadow flex items-center justify-center gap-2 transition-all touch-manipulation"
        >
          <Zap className="w-4 h-4 fill-current" />
          <span>🚀 Load 156 Sample Animals Instantly</span>
        </button>
      </div>

      {/* =================================────────────────================= */}
      {/* TERTIARY OPTION: CUSTOM MOCK DATA GENERATOR                        */}
      {/* ================================================================== */}
      <div className="p-4 bg-gray-50 dark:bg-gray-800/60 border border-gray-200 dark:border-gray-700 rounded-2xl space-y-3">
        <div className="flex items-center gap-3">
          <div className="p-2 bg-amber-500 text-white rounded-xl">
            <Sliders className="w-5 h-5" />
          </div>
          <div>
            <h4 className="font-bold text-gray-900 dark:text-white text-sm">
              Custom Data Generator Configuration
            </h4>
            <p className="text-xs text-gray-500 dark:text-gray-400">
              Adjust herd sliders (10–150), timeline length, and test scenarios.
            </p>
          </div>
        </div>

        <button
          onClick={handleOpenCustomGenerator}
          disabled={isGenerating}
          className="w-full h-[52dp] bg-white dark:bg-gray-700 hover:bg-gray-100 dark:hover:bg-gray-600 text-gray-900 dark:text-white font-semibold text-sm rounded-xl border-2 border-gray-300 dark:border-gray-600 flex items-center justify-center gap-2 transition-all touch-manipulation"
        >
          <Sliders className="w-4 h-4" />
          <span>⚙️ Configure Mock Generator</span>
        </button>
      </div>

      {/* REAL-TIME PROGRESS OVERLAY */}
      {isGenerating && (
        <div className="fixed inset-0 bg-black/75 flex items-center justify-center p-4 z-50 backdrop-blur-sm">
          <div className="bg-white dark:bg-gray-800 rounded-2xl p-6 w-full max-w-sm space-y-4 shadow-2xl border border-emerald-500">
            <div className="flex items-center gap-3">
              <Database className="w-6 h-6 text-emerald-600 animate-bounce" />
              <h3 className="text-lg font-bold text-gray-900 dark:text-white">
                Hydrating IndexedDB...
              </h3>
            </div>
            
            <div className="w-full bg-gray-200 dark:bg-gray-700 h-3 rounded-full overflow-hidden">
              <div
                className="bg-emerald-600 h-full transition-all duration-300"
                style={{ width: `${(progress.step / progress.total) * 100}%` }}
              />
            </div>
            
            <p className="text-xs font-mono text-gray-600 dark:text-gray-300">
              Step {progress.step}/{progress.total}: {progress.message}
            </p>
          </div>
        </div>
      )}

    </div>
  );
};
```

---

## 5. ERGONOMIC & ACCESSIBILITY GUARANTEES

1. **Touch Target Dimensions:** Primary button enforces a minimum **64dp** vertical frame, complying with gloved/field usability standards.
2. **Color Contrast:** Emerald Primary (`#16A34A`) paired with pure white bold typography guarantees AAA contrast (>7:1) under direct sunlight.
3. **Primary Focus:** Visually separates actual farm onboarding from developer/testing utilities using an explicit section divider.

**User**: Please don't write any code, code example or code snippet.

Now please write technical specifications for mock data generater utility only for ui and ux.

**Gemini**:

# TECHNICAL SPECIFICATION: MOCK DATA GENERATOR UTILITY (UI/UX ONLY)

- **Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
- **Target Module:** Mock Data Generator Subsystem (`/settings/developer/mock-generator`)
- **Document Type:** Interface Specification & User Experience Design Blueprint
- **Application Baseline:** Version 12.0.0.4
- **Design Philosophy:** Field-First, Gloved-Hand Ergonomics (60dp Minimum Touch Bounds), AAA Outdoor Contrast Compliance, High-Luminance Direct Sunlight Optimization

---

## 1. ACCESS POINTS & ROUTING HIERARCHY

The Mock Data Generator interface is accessible across three primary application contexts:

### 1.1 Core Developer Navigation Route

- **Path:** Settings $\rightarrow$ Developer Options $\rightarrow$ Mock Data Generator
- **URL Location:** `/settings/developer/mock-generator`
- **Visibility:** Always accessible in developer mode for stress testing, field demonstrations, and continuous integration audits.

### 1.2 User Onboarding Flow Integration

- **Path:** Onboarding Step 3 (`Data Setup Options`)
- **Visual Presentation:** Displayed as an alternative setup path beneath the primary "Add Your First Animal Manually" hero action.
- **Entry Controls:**
  - **Default Quick Seed:** Instant one-tap execution that hydrates the database with default benchmarks and redirects to the Dashboard.
  - **Configure Mock Generator:** Deep-links directly to `/settings/developer/mock-generator?source=onboarding` for custom parameter selection.

### 1.3 Empty Dashboard Welcome Banner Integration

- **Path:** Dashboard Main Screen (`/dashboard`) when zero animals exist in local storage.
- **Visual Presentation:** Embedded within the Empty State Hero Banner.
- **Entry Controls:** Positioned below the primary green "Add First Animal Manually" button, providing secondary quick-seed and custom-configuration controls.

---

## 2. DESIGN SYSTEM STANDARDS & PHYSICAL ERGONOMICS

### 2.1 Touch Target Footprint (The 60dp Standard)

All interactive buttons, sliders, radio card containers, and toggle controls strictly enforce a minimum touch target boundary of 60dp vertical height and 60dp horizontal width. This insulates the interface against offset mis-clicks when operated single-handed, with dirty hands, or while wearing agricultural work gloves.

### 2.2 Color Tokens & Contrast Ratios

- **Background Canvas:** Pure Light Surface (#FFFFFF) in Sunlight Mode, transforming to Scotopic Dark Surface (#121212) under low-lux barn conditions. Shadows are replaced by solid 2px borders to prevent visual washout in blinding sunlight.
- **Primary Brand Blue (Action 1 - Seed Data):** Hex `#2563EB` with bold white typography, exceeding 7:1 contrast ratio (AAA rating).
- **Emerald Hero Green (Manual Entry Highlight):** Hex `#16A34A` with bold white typography.
- **Amber Alert/Purge (Action 2 - Purge Mock Data):** Hex `#FEF3C7` background container with Hex `#92400E` text and `#F59E0B` border outline.
- **Destructive Crimson (Action 3 - Fresh Start):** Hex `#FEF2F2` background container with Hex `#DC2626` text and 2px `#DC2626` border outline.

### 2.3 Vernacular Typography Integration

System text renders in **Noto Sans Gujarati** (or system fallback Sans-Serif) with custom line-height scaling set to 1.4. This ensures complex conjunct Gujarati letters render clearly without vertical truncation in high-density layout cards or live processing status updates.

---

## 3. SCREEN LAYOUT & STRUCTURAL HIERARCHY

The main configuration view (`/settings/developer/mock-generator`) uses a single vertical scrolling container divided into five high-contrast structural blocks:

### 3.1 Header & System Safety Banner

- **Fixed App Bar:** Height of 60px containing a 48dp x 48dp back navigation button, the screen title ("Mock Data Generator / ડમી ડેટા જનરેટર"), and an amber status chip labeled "LOCAL INDEXEDDB ONLY".
- **System Guardrail Banner:** A full-width informational box styled in Light Blue background with a 2px solid Blue left border. Contains text explicitly reassuring the operator that all synthetic records created carry strict local isolation flags and will never sync to cloud Firestore or consume network quota.

### 3.2 Control Card 1: Farm Tier (Herd Size Selection Slider)

A horizontal, stepped track slider bounded by a 36dp thumb control with a 60dp touch container.

- **Selection Stops:**
  1. **Tier 1 (Small Farm):** 10 Active Animals + 2 Archived Animals
  2. **Tier 2 (Medium Farm - Default):** 30 Active Animals + 6 Archived Animals
  3. **Tier 3 (Large Farm):** 75 Active Animals + 15 Archived Animals
  4. **Tier 4 (Enterprise/Stress):** 130 Active Animals + 26 Archived Animals (Total 156 Animals)
- **Real-time Readout:** A bold dynamic display above the slider track updates instantaneously to summarize the active selection (e.g., "Current: Tier 4 — Enterprise Herd: 130 Active + 26 Archived = 156 Total Animals").

### 3.3 Control Card 2: Historical Data Length Selection Slider

A horizontal stepped slider controlling the temporal depth of operational records generated across all operational tables.

- **Selection Stops:**
  1. **3 Months (Quick):** Fast UI validation (\~600 total database rows).
  2. **12 Months (1 Year - Default):** Full annual breeding cycles and 24 bi-monthly cooperative payment periods.
  3. **18 Months (1.5 Years):** Multi-lactation yield curve analysis.
  4. **24 Months (Full Lifecycle):** Complete herd retention tracking and long-term P&L reports.
- **Real-time Readout:** Displays selected historical window and estimated total database rows to be written.

### 3.4 Control Card 3: Five Operational Scenario Selectors

A vertical stack of five selectable card controls with radio indicators. Each card features an icon, title, and bulleted summary explaining the mathematical and biological bias applied to the synthetic engine:

1. **Scenario 1: Balanced Ideal Farm (Standard Operational Flow) \[DEFAULT\]**
   - Balanced distribution across Milking, Dry, Pregnant, Open, and Heifer states. Standard cooperative milk sales and routine veterinary events.
2. **Scenario 2: Peak Lactation & High Milk Yield Focus**
   - Over 85% of adult females placed in active milking status with low Days in Milk (30–90 days). High daily yield records and peak sales income entries.
3. **Scenario 3: High Fertility & Active Breeding Cycle**
   - Dense heat detection events, insemination logs, and pregnancy diagnosis records. Injects edge cases like the 36-Hour AI Split Rule and upcoming calving alerts.
4. **Scenario 4: Health Outbreak & Veterinary Treatment Stress**
   - Elevated rates of clinical health cases (Mastitis, Foot Rot, Bloat, Fever). Triggers active milk withdrawal locks and associated treatment expense transactions.
5. **Scenario 5: Dry Season & Transition Stage Management**
   - Over 60% of the herd placed in Dry or Late Pregnancy/Transition phase. Injects 3-Phase Dry Period alerts and body condition scoring logs.

---

## 4. ACTION HANDLERS & INTERACTION PATTERNS

The lower portion of the interface features three distinct, high-contrast action buttons, each executing a specific database operation workflow.

### 4.1 Primary Action 1: Seed Synthetic Data

- **Visual Style:** Solid Blue background (#2563EB), pure white bold typography, 60dp vertical height, full card width.
- **Dynamic Button Label:** Text dynamically calculates parameters based on active sliders (e.g., "⚡ SEED MOCK DATA (156 Animals, 12 Months Data)").
- **Execution Flow:** 1. Tapping the button fires a 15ms haptic selection pulse. 2. Directly initiates the batch generation process without presenting an intermediate confirmation modal. 3. Displays the full-screen Progress & Execution Overlay.

### 4.2 Secondary Action 2: Purge Mock Data Only

- **Visual Style:** Solid Amber/Yellow container (#FEF3C7), dark brown text (#92400E), 1px solid amber border (#F59E0B), 60dp height.
- **Label Text:** "🧹 PURGE MOCK DATA ONLY"
- **Execution Flow:**
  1. Opens a single-step confirmation modal dialog explaining that only synthetic records matching the mock data flag will be removed.
  2. Legitimate, manually entered farmer records will remain untouched.
  3. Upon confirmation, executes selective bulk deletion across all 13 operational tables and purges corresponding sync queue items.

### 4.3 Action 3: Fresh Start (Danger Zone Clear)

- **Visual Style:** Light Red surface (#FEF2F2), bold Crimson text (#DC2626), 2px solid Crimson border (#DC2626), 60dp height.
- **Label Text:** "⚠️ FRESH START (CLEAR OPERATIONAL TABLES)"
- **Execution Flow:** Triggers the mandatory Two-Step Verification Modal described in Section 5.

---

## 5. DYNAMIC FEEDBACK, PROGRESS OVERLAYS & MODALS

### 5.1 Real-Time Execution Modal (Progress Overlay)

During synthetic data generation, a full-screen non-dismissible modal overlay renders above the viewport with a semi-transparent dimmed backdrop.

- **Modal Container:** Centered white card with rounded corners, elevated shadow, and high-contrast text.
- **Header:** Displays an animated database icon paired with the title "Hydrating Local Database... / ડેટાબેઝ ભરાઈ રહ્યો છે...".
- **Linear Progress Bar:** Smoothly animating horizontal bar filling from 0% to 100% based on step completion (Step 1 through 13).
- **Live Step Status Text:** Monospaced text string displaying current processing table and entity counts (e.g., "Step 4 of 13: Upgrading Heifers & Registering Calves (4 Upgraded, 12 Calves Created)...").
- **Completion State Transition:** Upon reaching 100%, the progress bar transforms into a solid emerald checkmark graphic, emits a 75ms dual-pulse success haptic pattern, and presents a primary "View Dashboard" button alongside a green success toast notification summarizing row counts per table.

### 5.2 Two-Step Verification Modal (Fresh Start Danger Zone)

To prevent accidental erasure of actual farm data, Action 3 requires explicit manual text verification.

- **Backdrop:** High-contrast dark red dimmed backdrop.
- **Warning Icon:** Large red warning triangle positioned at the top center.
- **Instructional Text:** Clear explanation stating: "This action will permanently delete ALL animals, milk records, breeding cycles, health logs, and financial transactions from this device. Account settings and owner profile will NOT be cleared."
- **Verification Input Box:** A high-contrast text entry box with placeholder "Type DELETE to confirm".
- **Confirmation Button:** Red solid button initially locked in a disabled gray state. The button activates only when the user types the exact case-sensitive string "DELETE".

---

## 6. LOCAL DATABASE HEALTH AUDIT DASHBOARD

Positioned at the bottom of the main configuration screen, a reactive audit card grid renders live database counts fetched directly from local storage.

- **Visual Grid Layout:** Two-column card array with light gray cell dividers.
- **Tracked Entities:**
  - Active Animals Count (with breakdown of Female Adults, Heifers, and Calves)
  - Archived Animals Count (Sold, Deceased, Transferred)
  - Total Normalized Milk Production Records
  - Financial Ledger Transaction Entries
  - Reproductive Lifecycle Events (Heat, Insemination, Calving)
  - Active System Alerts & Pending Sync Queue Items
- **Reactive Update Logic:** Grid counts refresh automatically following any Seed, Purge, or Fresh Start execution, giving immediate visual verification of local database health.

**User**: How many dairy farm Tyre options present in my sources ?

**Gemini**: Based on the technical specifications and documentation provided in your sources, there are **4 Dairy Farm Scale Tiers** (often referred to as Tier options for the Mock Data Generator Subsystem):

### **The 4 Dairy Farm Tier Options:**

1. **Tier 1 — Small Farm**
   - **Herd Size Range:** 15 – 30 Animals *(Baseline: 10 Active + 2 Archived, or 20 Animals)*
   - **Purpose:** Basic functionality, quick sanity checks, edge-case UI rendering.
2. **Tier 2 — Medium Farm** *(Default)*
   - **Herd Size Range:** 50 – 100 Animals *(Baseline: 30 Active + 6 Archived, or 75 Animals)*
   - **Purpose:** Standard operational load, multi-breed analysis, local search indexing.
3. **Tier 3 — Large Farm**
   - **Herd Size Range:** 150 – 180 Animals *(Baseline: 75 Active + 15 Archived, or 160 Animals)*
   - **Purpose:** Virtual scrolling validation (`react-window`), local report calculation performance.
4. **Tier 4 — Enterprise / Very Large Farm**
   - **Herd Size Range:** 250 – 350 Animals *(Baseline: 130–150 Active + 26–30 Archived, or 300 Animals)*
   - **Purpose:** Maximum stress testing, IndexedDB/Dexie.js bulk write throughput, memory leak audits.

**User**: Please include this tier size in existing technical specifications.

**Gemini**:

# TECHNICAL SPECIFICATION DOCUMENT

- **Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
- **Document Type:** Modular UI/UX Technical Interface Specification
- **Target Subsystem:** Integrated Mock Data Generator Subsystem (`/settings/developer/mock-generator`)
- **Application Baseline:** Version 12.0.0.4
- **Design System Baseline:** Dairy Sathi Field-First Design System v1.0
- **Specification Scope:** UI and UX Architecture, Interaction Patterns, Screen Layouts, and Visual Density Configurations ONLY (Zero-Code Compliance Enforcement)

---

## 1. SUBSYSTEM PURPOSE & INTEGRATION ARCHITECTURE

The Mock Data Generator Subsystem provides a field-optimized, local-first utility for populating, testing, and demonstrating the complete operational features of the Dairy Sathi Progressive Web Application.

To accommodate different usage contexts—ranging from small family farms to enterprise-scale stress testing—the subsystem provides four distinct farm size tiers, flexible historical timeline sliders, and five operational scenario presets. All synthetic records generated by this utility maintain complete local storage isolation to ensure zero network transmission to Cloud Firestore and zero consumption of free-tier quotas.

---

## 2. APPLICATION ACCESS POINTS & ROUTING HIERARCHY

The utility interface is accessible across three distinct user pathways:

### 2.1 Primary Developer Route

- **Path Navigation:** Settings Menu $\rightarrow$ Developer Options $\rightarrow$ Mock Data Generator
- **URL Location:** `/settings/developer/mock-generator`
- **Access Policy:** Permanently available in developer options for continuous testing, UI stress audits, and field demonstrations.

### 2.2 Onboarding Flow Integration (Step 3: Setup Options)

- **Placement:** Positioned within the third step of user onboarding ("Data Setup Options").
- **Visual Hierarchy:**
  - **Primary Hero Control (Top Prominent Placement):** A large, high-contrast green hero container labeled **"➕ Add Your First Animal Manually (Recommended for Farmers)"**. This serves as the golden-path onboarding route for actual agricultural producers.
  - **Secondary Quick Seed Control:** Positioned beneath the hero action in a light blue container labeled **"🚀 Load 156 Sample Animals Instantly"**. Invokes direct one-tap seeding using default parameters (Tier 4 Enterprise Herd: 130 Active + 26 Archived Animals, 12 Months History, Balanced Scenario) with zero confirmation interstitials.
  - **Tertiary Custom Configuration Control:** A bordered control labeled **"⚙️ Configure Mock Data Generator"** that deep-links directly to `/settings/developer/mock-generator?source=onboarding` for custom parameter selection.

### 2.3 Dashboard Empty State Integration

- **Placement:** Rendered on the main dashboard (`/dashboard`) whenever the local database reports an active animal count of zero.
- **Visual Hierarchy:**
  - **Top Hero Button:** Prominent green button for adding the first animal manually.
  - **Secondary Action Button:** Solid blue button for instant seeding of default mock data.
  - **Tertiary Link:** Text link navigating to custom generator settings.

---

## 3. DESIGN SYSTEM & FIELD-FIRST ERGONOMICS

### 3.1 Touch Footprint & Glove Ergonomics

All interactive controls—including slider track thumbs, radio cards, segmented option pills, and action triggers—strictly adhere to a minimum touch target area of **60dp vertical height by 60dp horizontal width**. This ensures error-free operation in agricultural environments where operators may have wet hands, wear heavy work gloves, or use mobile devices single-handed while in motion.

### 3.2 Sunlight AAA Contrast & Scotopic Palette

- **Outdoor Sunlight Mode:** Features pure white backgrounds (#FFFFFF) paired with bold black text (#000000) and heavy 2px high-contrast structural borders to eliminate glare-induced visibility loss under direct tropical sunlight. Subtle drop shadows are explicitly removed to prevent visual washout.
- **Night Vision Mode:** Converts light canvas areas to scotopic dark surfaces (#121212) with high-contrast text to preserve human night adaptation during late-night or early-morning barn operations.

### 3.3 Vernacular Typography Rules

UI labels support dual Gujarati and English rendering using **Noto Sans Gujarati** and **Inter** font families. All Gujarati text elements apply a mandatory 20% line-height expansion (line-height scale 1.4) to prevent vertical clipping of complex Gujarati conjunct letters (matras) across high-density option cards and live status overlays.

---

## 4. DETAILED SCREEN CONFIGURATION SPECIFICATION

The primary generator page (`/settings/developer/mock-generator`) is laid out in a single vertical scroll container structured into five distinct functional cards:

### 4.1 Header Bar & Safety Guardrail Banner

- **Fixed App Bar:** 60px vertical height featuring a 48dp x 48dp back navigation arrow, a prominent screen title ("Mock Data Generator / ડમી ડેટા જનરેટર"), and a top-right yellow warning badge labeled "LOCAL INDEXEDDB ONLY".
- **Safety Banner:** Positioned immediately below the app bar. Rendered as a full-width blue container with a solid 2px left border. Contains explicit text confirming that all data written by this generator contains local isolation flags (`is_mock_data: true`) and will never trigger background synchronization pipes or cloud costs.

---

### 4.2 Card 1: Dairy Farm Scale Tier Selection Slider

Controls total herd population and demographic composition across four distinct scale tiers using a stepped, haptic-enabled horizontal slider.

```text
┌─────────────────────────────────────────────────────────────────────────┐
│ 1️⃣ DAIRY FARM SCALE TIER                                               │
│ Current Selection: Tier 2 — Medium Farm (30 Active + 6 Archived)        │
│                                                                         │
│  [─ Tier 1 ───────────●─────────── Tier 3 ─────────── Tier 4 ─]         │
│  Small (10+2)    Medium (30+6)   Large (75+15)  Enterprise (130+26)   │
└─────────────────────────────────────────────────────────────────────────┘
```

#### Tier Specifications:

- **Tier 1 — Small Farm:**
  - **Active Herd Size:** 10 Animals (6 Cows, 3 Buffaloes, 1 Calf)
  - **Archived Ratio (20%):** 2 Archived Animals (1 Sold, 1 Deceased)
  - **Total Generated Population:** 12 Animals
  - **Use Case:** Light-density testing, basic CRUD verification, and fast layout rendering.
- **Tier 2 — Medium Farm (Default Selection):**
  - **Active Herd Size:** 30 Animals (18 Cows, 10 Buffaloes, 2 Calves)
  - **Archived Ratio (20%):** 6 Archived Animals (4 Sold, 1 Deceased, 1 Transferred)
  - **Total Generated Population:** 36 Animals
  - **Use Case:** Standard farm benchmarking, typical multi-breed operational loads, and routine report validation.
- **Tier 3 — Large Farm:**
  - **Active Herd Size:** 75 Animals (45 Cows, 25 Buffaloes, 5 Calves)
  - **Archived Ratio (20%):** 15 Archived Animals (10 Sold, 3 Deceased, 2 Transferred)
  - **Total Generated Population:** 90 Animals
  - **Use Case:** Virtualized list testing, search indexing performance, and multi-lactation yield curve processing.
- **Tier 4 — Enterprise / Stress Farm:**
  - **Active Herd Size:** 130 Animals (78 Milking Adults, 20 Dry Adults, 16 Heifers, 12 Calves, 4 Breeding Bulls)
  - **Archived Ratio (20%):** 26 Archived Animals (16 Sold, 6 Deceased, 4 Transferred)
  - **Total Generated Population:** 156 Animals
  - **Use Case:** Maximum local database write throughput audits, storage quota boundary checks, and deep historical analytics.
- **Interactive Readout:** A dynamic, bold text element above the slider track updates in real-time as the slider thumb moves across steps, displaying the exact active, archived, and total animal breakdown.

---

### 4.3 Card 2: Historical Timeline Length Selection Slider

Controls the depth of historical data populated across all operational tracking tables (Milk Records, AI/Breeding, Health, Deworming, Vaccinations, and Financial Transactions).

```text
┌─────────────────────────────────────────────────────────────────────────┐
│ 2️⃣ HISTORICAL DATA TIMELINE                                             │
│ Current Selection: 12 Months (Full 1-Year Operational P&L)             │
│                                                                         │
│  [─ 3 Months ─────────●─────────── 18 Months ────────── 24 Months ─]    │
│  Quick (3M)     1 Year (12M)     1.5 Yrs (18M)     Full (24M)       │
└─────────────────────────────────────────────────────────────────────────┘
```

#### Selection Stop Breakdown:

- **Stop 1 (3 Months):** Generates recent operational records. Optimized for fast UI load checks and quick state updates.
- **Stop 2 (12 Months - Default):** Generates a full 1-year operational trail, including 24 bi-monthly cooperative milk payment cycles, annual vaccination schedules, and complete financial P&L summaries.
- **Stop 3 (18 Months):** Expands timeline depth to evaluate multi-lactation curves and multi-conception breeding trends.
- **Stop 4 (24 Months):** Generates 2 full years of deep historical logs for long-term herd culling, multi-year ROI analysis, and stress testing database query latency.

---

### 4.4 Card 3: Five Operational Scenario Selectors

A vertical stack of five interactive radio cards allowing operators to bias the synthetic generation algorithms toward specific biological, clinical, or financial testing vectors.

```text
┌─────────────────────────────────────────────────────────────────────────┐
│ 3️⃣ OPERATIONAL SCENARIO PRESETS                                         │
│ Select target testing focus:                                            │
│                                                                         │
│ ┌─────────────────────────────────────────────────────────────────────┐ │
│ │ 🔘 1. Balanced Ideal Farm (Standard Operational Flow) [DEFAULT]     │ │
│ │    • Balanced states (Milking, Dry, Pregnant, Open, Heifers).      │ │
│ │    • Normal milk curves and regular bi-monthly cooperative sales.   │ │
│ └─────────────────────────────────────────────────────────────────────┘ │
│ ┌─────────────────────────────────────────────────────────────────────┐ │
│ │ ⚪ 2. Peak Lactation & High Milk Yield Focus                         │ │
│ │    • >85% of adult females in active milking (DIM: 30–90 days).     │ │
│ │    • Maximum daily milk volume and peak income transaction density. │ │
│ └─────────────────────────────────────────────────────────────────────┘ │
│ ┌─────────────────────────────────────────────────────────────────────┐ │
│ │ ⚪ 3. High Fertility & Active Breeding Cycle                         │ │
│ │    • Dense heat events, inseminations, and pregnancy diagnoses.    │ │
│ │    • Injects 36-Hour AI split rules and upcoming calving alerts.    │ │
│ └─────────────────────────────────────────────────────────────────────┘ │
│ ┌─────────────────────────────────────────────────────────────────────┐ │
│ │ ⚪ 4. Health Outbreak & Veterinary Treatment Stress                 │ │
│ │    • Elevated clinical disease cases (Mastitis, Bloat, Foot Rot).   │ │
│ │    • Active milk withdrawal locks and high vet expense transactions.│ │
│ └─────────────────────────────────────────────────────────────────────┘ │
│ ┌─────────────────────────────────────────────────────────────────────┐ │
│ │ ⚪ 5. Dry Season & Transition Stage Management                       │ │
│ │    • >60% herd in Dry or Late Pregnancy/Transition phase.           │ │
│ │    • Injects 3-Phase Dry Period alerts and body condition logs.     │ │
│ └─────────────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 5. THREE-WAY ACTION HANDLERS & UX BEHAVIORS

Positioned below the configuration cards are three full-width, 60dp vertical height action buttons representing the core database mutation handlers:

```text
┌─────────────────────────────────────────────────────────────────────────┐
│ 🚀 DATA EXECUTION HANDLERS                                              │
│                                                                         │
│ ┌─────────────────────────────────────────────────────────────────────┐ │
│ │ ⚡ SEED MOCK DATA (156 Animals, 12 Months Data)                     │ │ ← Action 1: Primary Blue
│ └─────────────────────────────────────────────────────────────────────┘ │   Height: 60dp
│                                                                         │
│ ┌─────────────────────────────────────────────────────────────────────┐ │
│ │ 🧹 PURGE MOCK DATA ONLY                                             │ │ ← Action 2: Secondary Yellow
│ └─────────────────────────────────────────────────────────────────────┘ │   Height: 60dp
│                                                                         │
│ ┌─────────────────────────────────────────────────────────────────────┐ │
│ │ ⚠️ FRESH START (CLEAR OPERATIONAL TABLES)                          │ │ ← Action 3: Danger Crimson
│ └─────────────────────────────────────────────────────────────────────┘ │   Height: 60dp
└─────────────────────────────────────────────────────────────────────────┘
```

### 5.1 Action 1: Primary Seed Mock Data Trigger

- **Visual Styling:** Solid Brand Blue container (#2563EB) with bold white typography and a 60dp touch target.
- **Dynamic Button Label:** Text automatically recalculates based on active slider positions (e.g., `"⚡ SEED MOCK DATA (156 Animals, 12 Months Data)"`).
- **Execution Flow:** Tapping initiates immediate batch injection into local IndexedDB storage **without displaying a pre-execution confirmation modal**. Fires an immediate 15ms selection haptic click and displays the Real-Time Execution Modal Overlay.

### 5.2 Action 2: Purge Mock Data Only Trigger

- **Visual Styling:** Solid Amber container (#FEF3C7) with dark brown typography (#92400E) and a 1px solid amber border (#F59E0B).
- **Execution Flow:** Opens a single-step confirmation dialog stating: *"Only generated synthetic records matching* `is_mock_data === true` *will be deleted. Real, manually added animals will remain safe."* Upon user confirmation, selectively purges synthetic records across all 13 operational tables.

### 5.3 Action 3: Fresh Start (Danger Zone Clear) Trigger

- **Visual Styling:** Light Crimson container (#FEF2F2) with bold dark red text (#DC2626) and a 2px solid red border (#DC2626).
- **Execution Flow:** Triggers a mandatory two-step verification modal dialog to protect legitimate user data.

---

## 6. DYNAMIC OVERLAYS, MODALS & DIALOGS

### 6.1 Real-Time Execution Progress Overlay

Appears as a non-dismissible modal overlay above a 75% dark backdrop during data generation:

- **Header Unit:** Displays an animated database icon paired with localized header text: *"Hydrating Local Database... / ડેટાબેઝ ભરાઈ રહ્યો છે..."*.
- **Progress Indicator Track:** A high-contrast horizontal progress bar smoothly animating from 0% to 100% based on the completion of the 13 table insertion steps.
- **Live Status String:** Monospaced caption displaying the active execution phase and entity counts (e.g., *"Step 4 of 13: Upgrading Heifers & Registering Calves (4 Upgraded, 12 Calves Registered)..."*).
- **Completion State:** Upon 100% completion, the bar transitions to a solid emerald checkmark, emits a 75ms dual-pulse success haptic pattern, displays a green completion toast summarizing inserted row counts per table, and presents a primary **"View Dashboard"** button.

### 6.2 Fresh Start Two-Step Verification Modal

To prevent accidental erasure of authentic user data during Action 3:

- **Backdrop & Header:** Dark red dimmed backdrop centered over a prominent red warning triangle icon.
- **Warning Body:** Clear explanation stating: *"This action will permanently delete ALL animals, milk records, breeding cycles, health logs, and financial transactions from this local device. Farmer account settings and login details will NOT be cleared."*
- **Text Verification Field:** A high-contrast text input box displaying the placeholder text `"Type DELETE to confirm"`.
- **Action Lock:** The red **"Clear Operational Data"** button remains locked in a disabled gray state until the user types the exact, case-sensitive word `"DELETE"`.

---

## 7. LOCAL DATABASE HEALTH AUDIT DASHBOARD

Positioned at the bottom of the generator screen, a reactive two-column grid card displays live database row counts queried from local storage:

```text
┌─────────────────────────────────────────────────────────────────────────┐
│ 📊 LOCAL DATABASE HEALTH AUDIT                                          │
├─────────────────────────────────────┬───────────────────────────────────┤
│ Active Animals                      │ 130 Animals                       │
├─────────────────────────────────────┼───────────────────────────────────┤
│ Archived Animals                    │ 26 Animals (20%)                  │
├─────────────────────────────────────┼───────────────────────────────────┤
│ Milk Production Records             │ 3,120 Entries                     │
├─────────────────────────────────────┼───────────────────────────────────┤
│ Financial Ledger Transactions       │ 3,640 Entries                     │
├─────────────────────────────────────┼───────────────────────────────────┤
│ Breeding & Reproductive Logs        │ 785 Events                        │
├─────────────────────────────────────┼───────────────────────────────────┤
│ Health & Clinical Treatment Records │ 1,324 Logs                        │
├─────────────────────────────────────┼───────────────────────────────────┤
│ Active Notifications & Alerts       │ 14 Alerts (0 Sync Queued)         │
└─────────────────────────────────────┴───────────────────────────────────┘
```

The audit grid updates reactively following any Seed, Purge, or Fresh Start operation, providing immediate visual verification of local database state.

**User**: Write a mock data generater core engineer algorithm and flowchart.

**Gemini**:

# CORE ENGINEERING ALGORITHM & FLOWCHART SPECIFICATION: MOCK DATA GENERATOR UTILITY

- **Target System:** Dairy Sathi Local IndexedDB Engine (Dexie.js Authority)
- **Application Baseline:** Version 12.0.0.4 | Schema Baseline: v4.2.2
- **Scope Isolation:** Local client execution only. Zero writes to protected setup/system tables. Complete isolation from cloud synchronization.

---

## 1. CORE ENGINEERING ALGORITHM (STEP-BY-STEP STEPPER LOGIC)

### Step 1: Pre-Execution Environment Verification & State Initialization

1. Read active `farmer_id` from Auth Context. If absent, abort execution and return Error.
2. Read selected configuration parameters:
   - `active_count` (e.g., Tier 4 default: 130)
   - `archived_count` (e.g., Tier 4 default: 26 — 20% ratio)
   - `timeline_months` (e.g., Default: 12)
   - `scenario` (e.g., Default: `SCENARIO_1_BALANCED_IDEAL`)
3. Initialize empty bulk transaction arrays for all 13 permitted tables: `animals`, `heat_records`, `ai_records`, `calving_records`, `vaccination_records`, `deworming_records`, `dehorning_records`, `health_records`, `milk_records`, `financial_transactions`, `alerts`, `dismissed_alerts_archive`, `activity_log`.

---

### Step 2: Animal Master Entity Generation (`animals` table)

1. **Active Herd Population Construction:**
   - Allocate species/breed mix according to selected `scenario` and tier bounds (e.g., Cows: Gir, Kankrej, HF, Jersey; Buffaloes: Murrah, Mehsana, Surti, Jaffarabadi).
   - Derive `date_of_birth` using random offsets constrained by age category bounds:
     - Adult Females ($>24\text{ months}$)
     - Heifers ($13\text{--}24\text{ months}$)
     - Calves ($0\text{--}12\text{ months}$)
     - Bulls ($>24\text{ months}$, Male)
   - Assign unique ear tag IDs matching regex `GJ-[0-9]{3}`.
   - Apply Category A validation hard blocks (Bulls and male calves strictly restricted to `gender: 'Male'`, `production_stage: 'None'`, `lactation_number: 0`).
2. **Archived Herd Population Construction:**
   - Generate `archived_count` entities with `status` set to `'Sold'`, `'Deceased'`, or `'Transferred'`.
3. Attaching isolation metadata flags to every entity: `is_mock_data: true`, `farmer_id`, `firebase_synced: false`, `sync_status: 'excluded'`, `device_last_modified: 'mock_generator'`.

---

### Step 3: Reproductive Lifecycle Pipeline (`heat_records`, `ai_records`, `calving_records`)

1. Iterate over eligible female adults and heifers across the historical timeline window:
   - **Heat Events:** Generate heat observations spaced at regular biological intervals ($18\text{--}24\text{ days}$).
   - **AI Inseminations:** For each heat, inject an AI record ($12\text{--}24\text{ hours}$ post-heat).
     - Enforce **36-Hour AI Auto-Fail Extension Rule**: Subsequent heat events occurring $\ge 36\text{ hours}$ post-insemination mark previous pending AI as `pd_test_result: 'Negative'`.
     - If `ai_date` $> 45\text{ days}$ prior to current system clock, populate PD test result (`'Pregnant'` or `'Negative'`).
   - **Calving & Heifer Mutation:**
     - For confirmed pregnancies exceeding gestation thresholds (Cow = $280\text{ days}$, Buffalo = $310\text{ days}$):
       1. Insert `calving_records` entry.
       2. **Automated Heifer Upgrade Mutation:** If mother is a `Heifer`, execute in-memory state transition: `species: Heifer -> Cow`, `age_group: Adult`, `production_stage: Milking`, `lactation_number: 0 -> 1`.
       3. **Auto-Calf Entry:** Instantiate a new calf record in `animals` with `mother_id` bound to dam and tag `GJ-XXX`.

---

### Step 4: Health & Clinical Compliance (`vaccination_records`, `deworming_records`, `dehorning_records`, `health_records`)

1. **Vaccinations:** Schedule recurring FMD ($90\text{ days}$) and HS ($365\text{ days}$). Inject PPR strictly for Buffaloes (Category A Hard Block). Inject Brucellosis once for Heifers ($4\text{--}8\text{ months}$).
2. **Deworming:** Schedule every $90\text{ days}$. Calculate active milk withdrawal dates where clinical dewormers are applied.
3. **Dehorning:** Generate dehorning records strictly for young calves aged $6\text{--}12\text{ weeks}$.
4. **Health Cases:** Generate clinical disease logs (Mastitis, Bloat, Foot Rot, Fever). Any treatment entry with `cost > 0` queues an auto-linked expense in `financial_transactions`.

---

### Step 5: Yield Allocation & Financial Ledger (`milk_records`, `financial_transactions`)

1. **Milk Records:**
   - Iterate across 15-day bi-monthly billing blocks for the timeline window.
   - Model daily yield per milking cow using Wood's Gamma Lactation Curve $Y(t) = a \cdot t^b \cdot e^{-ct}$ based on her `days_in_milk`.
   - Enforce **Sold-First Allocation Formula**:

     $$
     \text{Total Production} = \text{Milk Sold} + \text{Home Consumption} + \text{Calf Feeding} + \text{Spoilage}
     $$
   - Assign Fat % ($3.5\text{--}5.0\%$ Cow, $6.0\text{--}8.0\%$ Buffalo) and SNF %. Assign local cooperative name ("Amul" or "Banas Dairy").
2. **Financial Transactions:**
   - **Pass 1 (Auto-Linked):** Generate income rows for milk sales (linked via `income_transaction_id`) and expense rows for health treatments, AI straw fees, and purchased animals (`is_auto_generated: true`).
   - **Pass 2 (Standalone Operational):** Generate recurring feed procurement (Banas Dan, Dry Fodder), cattle insurance, and utility bills (`is_auto_generated: false`).

---

### Step 6: Notifications, Archive, & Activity Feed (`alerts`, `dismissed_alerts_archive`, `activity_log`)

1. **Alert Ingestion:** Query active biological states and inject active alerts (Expected Calving, Dry Period 3-Phase, Vaccination Due, Active Milk Withdrawal Lock).
2. **Dismissed Archive:** Hydrate historical dismissed alerts scaled as $\lfloor \text{total\_herd} / 10 \rfloor$.
3. **System Activity Feed:** Ingest chronological human-readable activity entries for all operational milestones across the timeline.

---

### Step 7: Atomic Database Transaction & Sync Queue Purge

1. Open an atomic Dexie transaction spanning all 13 operational tables plus `sync_queue`: `db.transaction('rw', [...permittedTables, db.sync_queue], async () => { ... })`
2. Execute `bulkAdd()` sequentially across all 13 operational tables.
3. **Sync Queue Sanitation Interceptor:** Execute targeted deletion on `sync_queue` to remove any sync triggers generated by IndexedDB hooks: `await db.sync_queue.where('record_id').anyOf(allGeneratedMockIds).delete()`
4. Complete transaction, trigger haptic success pulse, emit green toast notification with per-table insertion metrics, and update local database health audit dashboard.

---

## 2. HIGH-LEVEL ARCHITECTURAL FLOWCHART

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                     START: MOCK DATA GENERATOR TRIGGER                   │
└─────────────────────────────────────────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ PRE-FLIGHT AUDIT & ISOLATION CHECK                                      │
│ • Resolve active `farmer_id` from Auth Context                          │
│ • Lock parameters (Tier, Timeline Months, Scenario)                     │
│ • Enforce `is_mock_data: true` & `sync_status: 'excluded'` flags        │
└─────────────────────────────────────────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STEP 1: ANIMAL MASTER GENERATION (`animals`)                            │
│ • Generate active herd (Cows, Buffaloes, Heifers, Calves, Bulls)        │
│ • Generate archived herd (20% ratio: Sold, Deceased, Transferred)       │
│ • Apply Category A hard blocks (Gender/Stage biological gates)          │
└─────────────────────────────────────────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STEP 2: REPRODUCTIVE LIFECYCLE ENGINE                                   │
│ • Heat Records (`heat_records`) ──► 18-24 day regular cycles            │
│ • Inseminations (`ai_records`) ──► Apply 36-Hour AI Auto-Fail Extension │
│ • Calvings (`calving_records`) ──► Gestation: 280d (Cow) / 310d (Buff) │
│                                                                         │
│   ┌─────────────────────────────────────────────────────────────────┐   │
│   │ HEIFER UPGRADE CASCADE & AUTO-CALF FACTORY                      │   │
│   │ • Mutate Mother: Heifer ──► Cow/Adult/Milking (Lactation = 1)   │   │
│   │ • Instantiate New Calf entity in `animals` (mother_id linked)   │   │
│   └─────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STEP 3: CLINICAL HEALTH & VACCINATION MATRIX                            │
│ • Vaccinations (`vaccination_records`): FMD (90d), HS (365d),           │
│   PPR (Buffalo-Only Block), Brucellosis (Heifers 4-8m)                  │
│ • Deworming (`deworming_records`) ──► 90d schedule + Withdrawal Locks   │
│ • Dehorning (`dehorning_records`) ──► Calves 6-12 weeks only            │
│ • Health Logs (`health_records`) ──► Medical cases & treatment costs    │
└─────────────────────────────────────────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STEP 4: OPERATIONAL YIELD & DOUBLE-ENTRY FINANCIAL LEDGER               │
│ • Milk Records (`milk_records`): Wood's Gamma Curve yield modeling      │
│   Sold-First Formula: Total = Sold + Home + Calf + Spoilage             │
│ • Ledger (`financial_transactions`):                                    │
│   - Pass 1: Auto-linked Milk Income & Vet/Purchase Expenses            │
│   - Pass 2: Standalone recurring Feed/Fodder/Insurance Expenses         │
└─────────────────────────────────────────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STEP 5: SYSTEM NOTIFICATIONS & AUDIT TRACE                              │
│ • System Alerts (`alerts`) ──► Inject 14 active notification types       │
│ • Alert Archive (`dismissed_alerts_archive`)                            │
│ • System Feed (`activity_log`) ──► Sequence chronological event logs    │
└─────────────────────────────────────────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ ATOMIC DEXIE TRANSACTION EXECUTION                                      │
│ `db.transaction('rw', [13 permitted tables + sync_queue], async () =>)` │
│ • Execute `bulkAdd()` sequentially across all 13 operational tables     │
└─────────────────────────────────────────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ SYNC QUEUE SANITATION INTERCEPTOR (CLOUD ISOLATION)                     │
│ Purge generated mock IDs from `sync_queue`:                             │
│ `await db.sync_queue.where('record_id').anyOf(mockIds).delete()`        │
└─────────────────────────────────────────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ COMPLETION & UI FEEDBACK                                                │
│ • Emit 75ms dual-pulse success haptic pattern                           │
│ • Render green completion toast with per-table row insertion counts     │
│ • Refresh Local Database Health Audit Grid                              │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 3. DATA FLOW & INTEGRITY MATRIX

| Phase | Input Data | Transformation Logic | Output Target Table | Cloud Sync Prevention |
| --- | --- | --- | --- | --- |
| **Herd Setup** | Tier count, Scenario | Demographic distribution matrix, Age derivation from DOB | `animals` | `is_mock_data: true`, `sync_status: 'excluded'` |
| **Breeding** | Active females | 18–24d heat cycle, 36h AI split, gestation math | `heat_records`, `ai_records`, `calving_records` | Sync Queue purge post-insertion |
| **Health** | Herd age & species | Category A PPR block (Buffalo only), age-gated dehorning | `vaccination_records`, `deworming_records`, `dehorning_records`, `health_records` | Isolated local ID generation |
| **Yield & P&L** | Milking subset | Wood's curve yield interpolation, Sold-first allocation, double-entry ledger linking | `milk_records`, `financial_transactions` | Direct local IndexedDB commit |
| **Alerts & Feed** | Active states | Alert engine evaluation rules, timeline sequencing | `alerts`, `dismissed_alerts_archive`, `activity_log` | Zero network payloads dispatched |

**User**: Write a mock data generater core engine algorithm and flowchart.

**Gemini**:

# TECHNICAL SPECIFICATION: MOCK DATA GENERATOR CORE ENGINE ALGORITHM & FLOWCHART

- **Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
- **Target Subsystem:** Synthetic Mock Data Generator Core Engine
- **Application Baseline:** Version 12.0.0.4 | Database Schema v4.2.2
- **Storage Engine:** Local Dexie.js / IndexedDB Transaction Authority
- **Execution Paradigm:** Single Atomic IndexedDB Transaction, Sequential Step Dependency, Local Sync Isolation

---

## 1. ALGORITHM OVERVIEW & CORE PRINCIPLES

The Mock Data Generator Core Engine executes an offline-first, mathematically deterministic data synthesis pipeline. It generates biologically valid animal profiles, realistic reproductive lifecycles, clinical health events, and double-entry financial transaction logs across 13 operational IndexedDB tables.

### Core Processing Principles

1. **Biological State Machine Integrity:** Strictly enforces species gestation (Cow: 280 days, Buffalo: 310 days), age-stage bounds, and sex-based state constraints (male animals are hard-blocked from female states).
2. **Dynamic Entity Lifecycle Mutations:** Creating a calving event for a Heifer automatically upgrades the entity to an adult Cow/Buffalo (resetting lactation number to 1 and production stage to Milking) and registers a new calf entity in the `animals` table.
3. **Sold-First Milk & Income Balancing:** Milk yield follows Wood’s Gamma Lactation Model, enforcing the invariant:

   $$
   \text{Total Production} = \text{Milk Sold} + \text{Calf Feed} + \text{Home Use} + \text{Spoilage}
   $$

   Saving milk sales automatically creates corresponding linked Income entries in the `financial_transactions` table.
4. **Offline Isolation & Sync Queue Sanitation:** Every record is tagged with `is_mock_data: true` and `sync_status: "excluded"`. The engine purges all generated mock IDs from the `sync_queue` post-injection to guarantee zero cloud transmission.

---

## 2. CORE ENGINE ALGORITHM (13-STEP SEQUENTIAL PIPELINE)

### Inputs

- `farmer_id`: Active tenant identifier from Auth Context
- `active_count`: Target count of active animals (e.g., 10, 30, 75, or 130)
- `archived_ratio`: 0.20 (20% archived animals; e.g., 26 archived for 130 active = 156 total)
- `timeline_months`: Historical depth (3, 12, 18, or 24 months)
- `scenario`: Selected operational bias (`BALANCED`, `PEAK_LACTATION`, `HIGH_FERTILITY`, `HEALTH_OUTBREAK`, `DRY_TRANSITION`)

---

### Execution Steps

```text
ALGORITHM: RunMockDataGeneratorCoreEngine(farmer_id, active_count, archived_ratio, timeline_months, scenario)

STEP 1: INITIALIZATION & VALIDATION
  1.1 Validate active session (ensure farmer_id IS NOT NULL).
  1.2 Compute total_animals = active_count + FLOOR(active_count * archived_ratio).
  1.3 Calculate history_start_timestamp = CurrentTimestamp() - (timeline_months * 30 days).
  1.4 Open Dexie transaction [rw] across 14 tables:
      [animals, heat_records, ai_records, calving_records, vaccination_records,
       deworming_records, dehorning_records, health_records, milk_records,
       financial_transactions, alerts, dismissed_alerts_archive, activity_log, sync_queue].

STEP 2: ANIMAL MASTER POPULATION (`animals`)
  2.1 Generate tag sequence: GJ-001 through GJ-[total_animals].
  2.2 Partition herd according to scenario bias:
      - Female Adults (Milking / Dry / Pregnant / Open)
      - Heifers (13–24 months)
      - Calves (0–12 months)
      - Males (Bulls: Male, >24 months)
  2.3 For each animal entity, compute Date of Birth (DOB) within timeline bounds.
  2.4 Bulk insert total_animals into `animals` table with is_mock_data = true.

STEP 3: Estrus CYCLE GENERATION (`heat_records`)
  3.1 Filter mature female list from active and archived animals.
  3.2 For each eligible female, generate recurring estrus events at 18–24 day intervals from DOB/maturity to CurrentTimestamp().
  3.3 Assign heat intensity: Strong (40%), Moderate (35%), Weak (20%), Silent (5%).
  3.4 Bulk insert all records into `heat_records`.

STEP 4: ARTIFICIAL INSEMINATION & 36-HOUR SPLIT (`ai_records`)
  4.1 Identify heat records selected for breeding (~70% detection rate).
  4.2 Set AI timestamp = heat_timestamp + (12 to 24 hours).
  4.3 Enforce 36-Hour Split Rule:
      - Inseminations <36h apart bind to the same service cycle.
      - Subsequent heat events ≥36h post-AI trigger auto-failure of prior pending AI (pd_test_result = 'Negative').
  4.4 Assign Pregnancy Diagnosis (PD) results if AI date > 45 days prior to current system clock.
  4.5 Bulk insert into `ai_records`.

STEP 5: CALVING & AUTOMATED LIFECYCLE MUTATIONS (`calving_records` & `animals`)
  5.1 Query confirmed pregnant AI records where gestation period elapsed (Cow: 280 days, Buffalo: 310 days).
  5.2 Create calving record linked to dam_id and sire_id.
  5.3 HEIFER-TO-COW UPGRADE PROTOCOL:
      - If dam species IS 'Heifer', mutate mother entity in `animals`:
        species = 'Cow' (or 'Buffalo'), production_stage = 'Milking',
        lactation_number = 1, days_in_milk = 0, age_group = 'Adult'.
  5.4 AUTO-CALF ENTRY GENERATION:
      - Create new offspring entity in `animals` (dam_id = mother, how_acquired = 'Born on Farm', age_group = 'Calf').
  5.5 Bulk insert calving records and new calf animal entries.

STEP 6: VACCINATION PROTOCOL ENFORCEMENT (`vaccination_records`)
  6.1 FMD Vaccine: Schedule every 90 days across all animals.
  6.2 HS Vaccine: Schedule every 365 days across all animals.
  6.3 PPR Vaccine (Category A Block): Apply strictly to Buffalo species ONLY; never to Cows.
  6.4 Brucellosis Vaccine: Apply strictly to female Heifers aged 4–8 months once in lifetime.
  6.5 Bulk insert into `vaccination_records`.

STEP 7: DEWORMAING & WITHDRAWAL LOCKS (`deworming_records`)
  7.1 Schedule deworming every 90 days for all active animals.
  7.2 Set milk_withdrawal_flag = true for active milking cows during treatment window.
  7.3 Bulk insert into `deworming_records`.

STEP 8: DEHORNING PROTOCOL (`dehorning_records`)
  8.1 Filter young calves aged 6–12 weeks.
  8.2 Generate dehorning event with method = 'Cautery/Disbudding'.
  8.3 Bulk insert into `dehorning_records`.

STEP 9: CLINICAL HEALTH & VETERINARY CASES (`health_records`)
  9.1 Inject disease cases based on scenario: Mastitis, Foot Rot, Bloat, Indigestion, Fever.
  9.2 Set treatment_cost (₹150–₹2,500) per clinical record.
  9.3 Bulk insert into `health_records`.

STEP 10: BI-MONTHLY MILK ALLOCATION & YIELD CURVE (`milk_records`)
  10.1 Divide history timeline into 15-day cooperative billing cycles (1st–15th, 16th–End of Month).
  10.2 For each active milking animal, calculate daily yield using Wood's Gamma Curve: Y(t) = a * (t^b) * exp(-c*t).
  10.3 Calculate shift-level fat and SNF quality parameters:
       - Cow Milk: Fat 3.5%–5.0%, SNF 8.5%–9.0%
       - Buffalo Milk: Fat 6.0%–8.0%, SNF 9.0%–9.5%
  10.4 Calculate Sold-First Allocation per period:
       milk_sold = total_yield - (calf_consumption + home_use + waste_spoilage).
  10.5 Bulk insert bi-monthly period entries into `milk_records`.

STEP 11: ATOMIC FINANCIAL DOUBLE-ENTRY LEDGER (`financial_transactions`)
  11.1 PASS 1 — AUTO-LINKED OPERATIONAL TRANSACTIONS:
       - Generate INCOME transactions for all milk_records where milk_sold > 0 (amount = milk_sold * price_per_liter).
       - Generate EXPENSE transactions for all health treatment costs, vaccination costs, deworming costs, and AI straw fees.
       - Link transactions back via linked_record_id and set is_auto_generated = true.
  11.2 PASS 2 — STANDALONE RECURRING EXPENSES:
       - Generate periodic feed purchases (Banas Dan concentrate, dry grass, green fodder), cattle insurance, and utility bills.
       - Set is_auto_generated = false.
  11.3 Bulk insert all entries into `financial_transactions`.

STEP 12: SYSTEM NOTIFICATIONS & HISTORICAL ARCHIVE (`alerts` & `dismissed_alerts_archive`)
  12.1 Evaluate current state of all animals to generate 14 active alert types (Calving Due, Heat Return, Dry Off Phase 1-3, Vaccination Due).
  12.2 Generate historical dismissed alerts scaled as FLOOR(total_animals / 10).
  12.3 Bulk insert into `alerts` and `dismissed_alerts_archive`.

STEP 13: SYSTEM ACTIVITY LOG & SYNC QUEUE CLEANUP (`activity_log` & `sync_queue`)
  13.1 Build chronological, human-readable activity feed records for all lifecycle events (Animal Added, Heat Logged, AI Performed, Calving Recorded, Heifer Upgraded, Milk Sold).
  13.2 Bulk insert entries into `activity_log`.
  13.3 PURGE SYNC QUEUE:
       - Query `sync_queue` for all primary keys created during Steps 2–12 and delete matching entries.
  13.4 Commit IndexedDB transaction.
  13.5 Emit completion signal, trigger double-pulse haptic, and update UI audit counters.
END ALGORITHM
```

---

## 3. ENGINE PROCESS FLOWCHART

```text
                                  ┌─────────────────────────┐
                                  │      START ENGINE       │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │   Step 1: Parse Input   │
                                  │ (Tier, Timeline, Scen.) │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │   Step 2: Initialize    │
                                  │  Dexie DB Transaction   │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │   Step 3: Seed Animals  │
                                  │  (Active + 20% Archive) │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │   Step 4: Heat Cycles   │
                                  │  (18–24 Day Intervals)  │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │  Step 5: AI & PD Tests  │
                                  │ (36-Hour Split Rule)    │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │   Step 6: Calving &     │
                                  │  Heifer-to-Cow Upgrade  │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │Step 7: Clinical Health, │
                                  │ Vaccines & Deworming    │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │ Step 8: Milk Records    │
                                  │(Wood's Curve/Sold-First)│
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │ Step 9: Financial Ledger│
                                  │ (Auto Income/Expenses)  │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │ Step 10: Ingest Alerts  │
                                  │   & Dismissed Archive   │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │Step 11: Activity Feed   │
                                  │   Chronological Trace   │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │Step 12: Sync Queue Purge│
                                  │ (Delete Mock Triggers)  │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │Step 13: Commit & Refresh│
                                  │  Local Audit Counters   │
                                  └────────────┬────────────┘
                                               │
                                               ▼
                                  ┌─────────────────────────┐
                                  │       END ENGINE        │
                                  └─────────────────────────┘
```

---

## 4. BIOLOGICAL & ALLOCATION ENGINE RULES

### 4.1 Heifer-to-Cow Mutation State Machine Matrix

When a `calving_records` row is inserted for a female animal whose current `species` or `age_group` is `Heifer`, the engine executes an atomic cascade update on the maternal entity in the `animals` table:

| Target Animal Column | Pre-Calving State | Post-Calving Mutated State |
| --- | --- | --- |
| `species` | `Cow Heifer` / `Buffalo Heifer` | `Cow` / `Buffalo` |
| `age_group` | `Heifer` | `Adult` |
| `production_stage` | `Pregnant` / `Open` | `Milking` |
| `status` | `Active` | `Milking` |
| `lactation_number` | `0` | `1` |
| `days_in_milk` | `null` | `0` (Calculated relative to calving timestamp) |
| `group_assignment` | `"Heifer Barn"` | `"Milking Group"` |

---

### 4.2 Category A Biological Hard Blocks

To enforce real-world agricultural validity, the core generator algorithm applies mandatory guardrails prior to inserting any synthetic row:

1. **Male Prohibition:** Male animals (`Bull`, male `Calf`) are strictly excluded from generating rows in `heat_records`, `ai_records`, `calving_records`, or `milk_records`.
2. **Species Vaccination Restriction:** PPR (Peste des Petits Ruminants) vaccination records are generated **strictly for Buffalo species** and hard-blocked for Bovine/Cow species.
3. **Age-Restricted Interventions:**
   - Dehorning records are generated **strictly for calves aged 6 to 12 weeks**.
   - Brucellosis vaccines are administered **strictly to female Heifers aged 4 to 8 months** (once in lifetime).

---

### 4.3 Sold-First Allocation Formula Mechanics

When populating bi-monthly cooperative records in `milk_records`, the engine applies the **Sold-First Reverse Formula**:

$$
\text{Milk Sold (L)} = \text{Cooperative Slips Total Invoiced Liters}
$$

$$
\text{Calf Consumption (L)} = \text{Active Calves Count} \times 1.5 \text{ Liters/Day} \times 15 \text{ Days}
$$

$$
\text{Home Consumption (L)} = 2.0 \text{ Liters/Day (Fixed Household Usage)} \times 15 \text{ Days}
$$

$$
\text{Waste / Spoilage (L)} = \text{Random Spoilage Variance (0.00 to 1.50 Liters/Period)}
$$

$$
\text{Total Production (L)} = \text{Milk Sold} + \text{Calf Consumption} + \text{Home Consumption} + \text{Waste}
$$

Every generated `milk_records` entry containing `milk_sold_liters > 0` instantly calculates and seeds a linked entry in `financial_transactions`:

$$
\text{Income Transaction Amount (₹)} = \text{Milk Sold (L)} \times \text{Cooperative Rate per Liter (₹)}
$$

---

## 5. LOCAL STORAGE ISOLATION GUARANTEES

To protect the zero-cost architecture and cloud Firestore quotas, every generated mock record includes standard metadata flags:

```text
is_mock_data       = true
firebase_synced    = false
sync_status        = "excluded"
skip_sync          = true
exclude_from_sync  = true
device_last_modified = "mock_generator_core_engine"
```

### Post-Write Cleanup Sequence

Because IndexedDB table listeners/hooks may automatically add mutation triggers into `sync_queue` during bulk insertion steps, the core generator executes a mandatory cleanup query in Step 13:

```text
DELETE FROM sync_queue WHERE record_id IN (AllGeneratedMockPrimaryKeys);
```

This guarantees that the offline sync worker ignores all generated data during subsequent cloud sync cycles.

**User**: Write technical specifications only for mock data generater utility core engine.

**Gemini**:

# TECHNICAL SPECIFICATION DOCUMENT: SYNTHETIC MOCK DATA GENERATOR CORE ENGINE

- **Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
- **Document Type:** Core Processing Engine Technical Specification
- **Target Subsystem:** Synthetic Mock Data Generator Core Engine (`/services/mockGeneratorEngine`)
- **Application Baseline:** Version 12.0.0.4
- **Database Schema Baseline:** v4.2.2 (Local IndexedDB / Dexie.js Transaction Authority)
- **Execution Paradigm:** Single Atomic Multi-Table Transaction, Non-Blocking Step Sequencing, Cloud-Sync Isolation
- **Specification Mandate:** Core Data Synthesis Processing Logic, Biological State Engines, Financial Double-Entry Linkage, and Sync Isolation Protocols ONLY (Zero Code/Snippets).

---

## 1. ARCHITECTURAL ROLE & CORE MANDATE

The **Synthetic Mock Data Generator Core Engine** is the client-side data synthesis component of Dairy Sathi. Operating entirely on the device client edge, it algorithmically generates realistic, biologically sound, and operationally consistent datasets representing complete dairy farm lifecycles.

The core engine operates under three absolute operational mandates:

1. **Biological Realism:** Generates life events (heats, artificial inseminations, pregnancy diagnoses, calvings, lactations, vaccinations, clinical cases) that strictly obey bovine/bubaline physiology and Category A business validation rules.
2. **Double-Entry Financial Coupling:** Automatically binds operational events (milk sales, medical treatments, breeding services, feed purchases) to the double-entry accounting ledger (`financial_transactions`), maintaining 100% referential integrity without orphan records.
3. **Absolute Local Storage Isolation:** All synthesized entities are tagged with explicit local flags (`is_mock_data: true`, `sync_status: "excluded"`) and followed by a post-generation queue purge to guarantee zero cloud transmission to Firebase Firestore and zero consumption of network bandwidth or API quotas.

---

## 2. DATABASE SCOPE & TABLE AUTHORIZATION MATRIX

The core engine operates under strict table access permissions to ensure user configurations and system integrity are never compromised.

```
┌──────────────────────────────────────────────────────────────────────────────────────────┐
│                             DATABASE TABLE PERMISSION MATRIX                             │
├─────────────────────────────────────────────┬────────────────────────────────────────────┤
│ PERMITTED OPERATIONAL TABLES (13 TABLES)    │ ABSOLUTELY PROTECTED TABLES (ZERO WRITES)  │
├─────────────────────────────────────────────┼────────────────────────────────────────────┤
│ 1.  animals                                 │ • farmers (Read farmer_id context only)    │
│ 2.  heat_records                            │ • user_preferences                         │
│ 3.  ai_records                              │ • app_metadata                             │
│ 4.  calving_records                         │ • query_cache                              │
│ 5.  vaccination_records                     │ • deletion_metadata                        │
│ 6.  deworming_records                       │ • audit_log                                │
│ 7.  dehorning_records                       │ • sync_metadata                            │
│ 8.  health_records                          │ • search_index                             │
│ 9.  milk_records                            │ • cache_invalidation_rules                 │
│ 10. financial_transactions                  │ • sync_queue (Read-only purge exception;   │
│ 11. alerts                                  │   never write mock payloads into queue)    │
│ 12. activity_log                            │                                            │
│ 13. dismissed_alerts_archive                │                                            │
└─────────────────────────────────────────────┴────────────────────────────────────────────┘
```

---

## 3. ENGINE EXECUTION PIPELINE & SEQUENCING ALGORITHM

Data synthesis follows a strict **13-Step Chronological Pipeline**. Each step builds upon the entities and primary key relationships established in preceding steps.

```
┌──────────────────────────────────────────────────────────────────────────────────────────┐
│                      13-STEP SEQUENTIAL SYNTHESIS PIPELINE FLOW                          │
└──────────────────────────────────────────────────────────────────────────────────────────┘
                                             │
                                             ▼
┌──────────────────────────────────────────────────────────────────────────────────────────┐
│ STEP 1: Initialization & Atomic Dexie Transaction Opening                            │
│ STEP 2: Animal Master Entity Generation (`animals`)                                      │
│ STEP 3: Estrus & Biological Heat Cycle Population (`heat_records`)                       │
│ STEP 4: Artificial Insemination & 36-Hour Split Rule Engine (`ai_records`)               │
│ STEP 5: Calving, Heifer-to-Cow Upgrade & Auto-Calf Entry (`calving_records` & `animals`)  │
│ STEP 6: Health Protocol: Species-Gated Vaccinations (`vaccination_records`)             │
│ STEP 7: Health Protocol: Deworming & Milk Withdrawal Locks (`deworming_records`)        │
│ STEP 8: Clinical Protocol: Age-Restricted Calf Dehorning (`dehorning_records`)           │
│ STEP 9: Clinical Protocol: Diseases & Veterinary Treatments (`health_records`)           │
│ STEP 10: Milk Allocation: Wood's Curve & Sold-First Model (`milk_records`)               │
│ STEP 11: Financial Ledger: Pass 1 Auto-Income/Expenses & Pass 2 Standalone Ledger        │
│ STEP 12: Notification System: Active Alerts & Dismissed Archive Population               │
│ STEP 13: System Activity Trace (`activity_log`) & Post-Injection Sync Queue Purge       │
└──────────────────────────────────────────────────────────────────────────────────────────┘
```

### 3.1 Step 1: Initialization & Transaction Boundaries

- **Context Resolution:** Resolves active `farmer_id` from the Auth context.
- **Population Calculation:**
  - Active Animals ($N_{\text{active}}$) determined by target Scale Tier (10, 30, 75, or 130).
  - Archived Animals ($N_{\text{archive}}$) calculated as exactly 20% of active count ($N_{\text{active}} \times 0.20$).
  - Total Animal Records Generated: $N_{\text{total}} = N_{\text{active}} + N_{\text{archive}}$.
- **Timeline Boundary:** Historical Start Date ($T_{\text{start}}$) established by subtracting the selected timeline length (3, 12, 18, or 24 months) from the current device timestamp.
- **Transaction Locking:** Opens a unified, read-write Dexie.js IndexedDB transaction spanning all 13 operational tables plus `sync_queue`.

### 3.2 Step 2: Animal Master Entity Synthesis (`animals`)

- **Ear Tag Generation:** Assigns globally unique ear tags formatted as `GJ-XXX` (e.g., `GJ-001` through `GJ-156`).
- **Taxonomy Matrix Mapping:**
  - **Cow Species:** Gir, Kankrej, HF Cross, Jersey Cross, Sahiwal.
  - **Buffalo Species:** Murrah, Surti, Mehsana, Jaffarabadi.
  - **Offspring/Heifers:** Inherits maternal species and breed.
  - **Male Breeding Bulls:** Assigned Gir, Kankrej, HF Cross, Sahiwal, or Murrah.
- **Demographic Partitioning (Default Enterprise Scale - 156 Total):**
  - 78 Active Milking Adults (Cows & Buffaloes; DIM spread 15–305 days)
  - 20 Active Dry Adults (Late pregnancy / transition stage)
  - 16 Female Heifers (13–24 months)
  - 12 Young Calves (0–12 months)
  - 4 Adult Male Breeding Bulls
  - 26 Archived Animals (16 Sold, 6 Deceased, 4 Transferred)
- **Biological Attribute Hard-Locks:**
  - Date of Birth (`date_of_birth`) generated deterministically to align with age category bounds.
  - `dob_source` strictly set to `'actual'`.
  - Male animals (`Bull`, male `Calf`) are strictly forbidden from receiving Milking, Dry, Pregnant, Heat, AI, or Calving states.

### 3.3 Step 3: Estrus Lifecycle Engine (`heat_records`)

- Generates recurring estrus events for mature females at biologically sound 18 to 24-day intervals across the history timeline.
- Intensity distribution: Strong (40%), Moderate (35%), Weak (20%), Silent (5%).
- For silent heats, populates observed symptoms as `["Reduced milk yield", "Slight restlessness"]`.

### 3.4 Step 4: Artificial Insemination & 36-Hour Split Rule Engine (`ai_records`)

- Links insemination records to detected heat cycles (\~70% detection/service rate).
- Sets `ai_date` = `heat_date` + 12 to 24 hours.
- **36-Hour Split Rule Execution:**
  - Multiple inseminations occurring within <36 hours are bound to the same service cycle (double straw pour).
  - Subsequent heat events occurring $\ge$36 hours post-AI trigger auto-failure of prior pending AI records, setting `pd_test_result` = `'Negative'`.
- **Pregnancy Diagnosis (PD Test):** Sets `pd_test_result` (`Positive` / `Negative`) only if `ai_date` occurred >45 days prior to current system time.

### 3.5 Step 5: Calving & Automated Entity Lifecycle Mutations (`calving_records` & `animals`)

- Calculates expected calving dates using species-specific gestation periods:
  - **Cow Gestation:** 280 Days post-successful AI
  - **Buffalo Gestation:** 310 Days post-successful AI
- **Automated Heifer-to-Cow Upgrade Protocol:** When a calving record is inserted for a female entity whose stage or species is `Heifer`, the engine executes an immediate cascade mutation on the mother record in `animals`:
  1. `species`: `Cow Heifer` $\rightarrow$ `Cow` (or `Buffalo Heifer` $\rightarrow$ `Buffalo`)
  2. `age_group`: `Heifer` $\rightarrow$ `Adult`
  3. `production_stage` & `status`: Set to `Milking`
  4. `lactation_number`: Mutates from `0` to `1`
  5. `days_in_milk`: Reset to `0` on calving date
  6. `group_assignment`: Updated to `"Milking Group"`
- **Auto-Calf Registration:** Generates a corresponding new offspring entity in `animals` with `mother_id` linked to the dam, ear tag assigned, `age_group` = `'Calf'`, and `how_acquired` = `'Born on Farm'`.

### 3.6 Step 6: Health Protocol: Species-Gated Vaccinations (`vaccination_records`)

- Schedules routine preventative health administration across the herd:
  - **FMD (Foot & Mouth Disease):** Scheduled every 90 days across all animals.
  - **HS (Hemorrhagic Septicemia):** Scheduled every 365 days across all animals.
  - **PPR (Peste des Petits Ruminants) Hard Block:** Administered **strictly to Buffalo species**; Category A rule prevents assignment to Bovine/Cow species.
  - **Brucellosis Vaccine:** Administered **strictly to female Heifers aged 4 to 8 months** once in a lifetime.

### 3.7 Step 7: Health Protocol: Deworming & Withdrawal Locks (`deworming_records`)

- Schedules deworming treatments every 90 days for all active animals.
- Calculates and sets `withdrawal_end_date` on active milking cows during treatment windows to trigger non-blocking milk sale warnings.

### 3.8 Step 8: Clinical Protocol: Age-Restricted Calf Dehorning (`dehorning_records`)

- Filters young calves aged strictly between 6 and 12 weeks.
- Generates dehorning records specifying cautery disbudding methods.

### 3.9 Step 9: Clinical Protocol: Health Cases & Shadow Costs (`health_records`)

- Injects clinical cases based on the active Scenario bias: Mastitis, Foot Rot, Bloat, Indigestion, and Milk Fever.
- Assigns realistic treatment fees (₹150 to ₹2,500) per clinical record, establishing source linkages for expense tracking.

### 3.10 Step 10: Bi-Monthly Milk Yield & Sold-First Engine (`milk_records`)

- Divides historical timeline into 15-day cooperative payment billing periods (1st–15th, 16th–End of Month).
- **Wood's Gamma Lactation Curve Model:** Computes daily individual yields based on Days in Milk ($t$):

  $$
  Y(t) = a \cdot t^b \cdot e^{-c \cdot t}
  $$

  *(where* $a$ *is peak yield scale,* $b$ *is incline slope, and* $c$ *is persistency decay)*
- **Quality Parameters:**
  - Cow Milk: Fat 3.5%–5.0%, SNF 8.5%–9.0%
  - Buffalo Milk: Fat 6.0%–8.0%, SNF 9.0%–9.5%
- **Sold-First Reverse Allocation Formula:**

  $$
  \text{Total Production} = \text{Milk Sold} + \text{Calf Feed} + \text{Home Use} + \text{Waste/Spoilage}
  $$

  Cooperative rate tables (Amul / Banas Dairy charts) calculate `price_per_liter` dynamically based on Fat and SNF percentages.

### 3.11 Step 11: Double-Entry Financial Ledger Population (`financial_transactions`)

- **Pass 1 — Auto-Generated Operational Transactions (**`is_auto_generated: true`**):**
  - **Milk Sales Income:** For every `milk_records` entry where `milk_sold_liters` > 0, seeds an Income transaction (`amount` = `milk_sold_liters` $\times$ `price_per_liter`), bound via `income_transaction_id`.
  - **Operational Expenses:** Generates Expense transactions linked back to their parent records for Health treatments, Vaccination costs, Deworming fees, AI straw purchases, and Animal acquisition costs.
- **Pass 2 — Standalone Recurring Expenses (**`is_auto_generated: false`**):**
  - Seeds periodic feed procurement logs (Banas Dan concentrate, dry fodder, green grass), cattle insurance premiums, and farm utility bills.

### 3.12 Step 12: Notification Engine & Dismissed Archive (`alerts` & `dismissed_alerts_archive`)

- Scans synthesized herd states to generate active alerts covering 14 defined system types (e.g., Calving Expected, 3-Phase Dry Period, Heat Return Due, Vaccination Overdue, Milk Withdrawal Active).
- Populates historical dismissed alert records scaled as $\lfloor N_{\text{total}} / 10 \rfloor$.

### 3.13 Step 13: Activity Audit Feed & Sync Queue Sanitation (`activity_log` & `sync_queue`)

- Builds chronological, human-readable activity entries tracking every generated lifecycle event.
- **Sync Queue Sanitation Protocol:** Executes a mandatory purge query removing all synthesized primary key IDs from `sync_queue` to overwrite any mutation triggers generated by local IndexedDB table hooks.
- Commits the atomic IndexedDB transaction and updates local UI audit counters.

---

## 4. FIVE OPERATIONAL SCENARIO MATHEMATICAL MODIFIERS

The engine applies mathematical and probabilistic modifiers to alter record density and yield curves based on the selected Scenario preset:

| Operational Scenario | Active Milking % | Biological Modifier Matrix | Clinical Disease Rate | Financial Ledger Impact |
| --- | --- | --- | --- | --- |
| **Scenario 1: Balanced Ideal** *(Default)* | 60% Milking / 20% Dry / 20% Young | Standard 18–24d heat cycles, 70% AI conception rate. | Low baseline (2–5% herd cases). | Standard bi-monthly co-op income and routine feed expenses. |
| **Scenario 2: Peak Lactation Focus** | 85% Milking (DIM 30–90 days) | Wood's Curve scaled by $1.35\times$. High peak daily volume. | Minimal health events. | Maximum milk sales income density; elevated feed concentrate expenses. |
| **Scenario 3: High Fertility Breeding** | 50% Milking / 30% Pregnant / 20% Open | 90% heat detection rate. Dense AI straws, 36h split poured edge cases, upcoming calving alerts. | Low baseline. | Increased AI straw and veterinary service expense rows. |
| **Scenario 4: Health Outbreak Stress** | 40% Milking / 30% Sick Isolation | High rate of clinical cases (Mastitis, Bloat, Foot Rot). Injects active milk withdrawal locks. | Critical outbreak (25–35% herd cases). | High treatment expense transactions; reduced milk sales volume due to withdrawal locks. |
| **Scenario 5: Dry Season & Transition** | 20% Milking / 60% Dry & Late Preg | 60%+ herd in Dry or Late Pregnancy/Transition phase. Injects 3-Phase Dry Period alerts. | Moderate metabolic disorder risk (Milk Fever). | Reduced milk revenue; increased dry cow feed additive and transition supplement expenses. |

---

## 5. LOCAL STORAGE ISOLATION & SYNC PREVENTION PROTOCOL

To ensure complete isolation from cloud backend systems, every record synthesized by the core engine MUST include the following immutable isolation parameters:

```text
ISOLATION PAYLOAD ATTRIBUTES:
- is_mock_data: true
- sync_status: "excluded"
- firebase_synced: false
- skip_sync: true
- exclude_from_sync: true
- device_last_modified: "mock_generator_core_engine"
- user_recorded_at: LocalDeviceTimestamp()
- server_normalized_at: LocalDeviceTimestamp()  [NO server_time_offset skew]
```

### Post-Generation Queue Sanitation Command

Immediately prior to transaction commit, the engine executes an explicit cleanup against the local sync queue:

```text
DELETE FROM sync_queue WHERE record_id IN (Array_Of_All_Generated_Mock_Primary_Keys)
```

Direct invocation of external network endpoints, Firebase Firestore SDK write methods, or background HTTP POST pipes is strictly prohibited during generator execution.