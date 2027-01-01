# Track 07 — Milk Accounting, PDF Audit, Finance Core, Insurance, Extended V12 & Mock Gen (Phases 31–35 · Steps 181–210)

> **Master Plan:** [Implementation Plan Index](README.md) · **Previous:** [← Track 06](track-06-phases-26-30-breeding-plm-closeup-health.md) · **Next:** [Track 08: 23 Alerts, WorkManager & Zero-Cost AI/RAG/BYOK →](track-08-phases-36-40-alerts-workers-ai-byok.md)  
> **Architecture Layers (`2.4`):** Layers 10–12 + Mock Utility · **Specs Covered:** `5.6`, `5.7`, `5.8`, `7.1`–`7.5`  
> **Exit Milestone:** Sold-First Milk + optional Individual Milk + SMS/OCR/`pdfbox-android` Amul PDF Audit (`±₹0.05`), "No-Wallet" v12.0 Quick Save Finance + Dynamic Categories + 12/7/5 Taxonomy + 9 Auto-Triggers, Animal Insurance (`INS`) 5 screens, Master PRD 2 Extended Modules (Inventory A–D, Sheds, TMR, Weight/BCS), and strictly isolated Mock Data Generator (`seed=12004`, `sync_status='excluded'`).

---

## Phase 31 — Normalized Milk Production ("Sold-First") & Individual Milk Tracking

- **Track:** 07 · **Layer:** Layer 10 · **Depends On:** Phase 13, Phase 15, Phase 25, Phase 27, Phase 30 · **Unlocks:** Phases 32, 41–42  
- **Parallelizable With:** Phase 33, Phase 34 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`4.2`](../../prd/04-business-rules-and-validation/4.2-severity-matrix-categories-a-f.md), [`7.1`](../../prd/07-finance-milk-and-pdf/7.1-normalized-milk-production-sold-first-allocation.md), [`7.2`](../../prd/07-finance-milk-and-pdf/7.2-three-milk-entry-channels-cooperative-pdf-audit-milk.md), [`7.5`](../../prd/07-finance-milk-and-pdf/7.5-canonical-9-auto-creation-financial-triggers.md)  
- **Primary Packages:** `domain/usecase/milk/`, `presentation/features/milk/`

**Objective:** Implement the normalized **"Sold-First"** milk accounting workflow (`production_records` decoupled from `financial_transactions` via `linked_production_id`), auto calf-milk consumption formula, waste/spoilage tracking (`>10%` warning + Lost Revenue KPI), active withdrawal override (`ADR-08`), optional **Individual Animal Milk Tracking** (3-tier entry), yield anomalies, and lactation curve overlays.

### Steps 181–186

- **Step 181 — Implement `RecordMilkProductionUseCase.kt` (Sold-First + Auto-Revenue + Withdrawal Override)**
  - **Action:** Default bi-monthly window (`1st–15th` or `16th–last day`; warn if `≠15d` or `>90d` old). Compute via `SoldFirstMilkMath`: auto-fill `calf_consumption_liters` from active calves (`0–30d: 4.5 L/d`, `31–60d: 3.5 L/d`, `61–90d: 2.5 L/d`, `91+: 0 L/d`), `home_consumption_liters` from `default_home_consumption_per_shift`. Enforce sanity checks (`>2000L` 15d, `<50L` w/ `5+` milking, `sold==0` w/ consumption `>0`, `price <₹20` or `>₹60`, hard block `sold > 0 && price <= 0`). Flag `waste > 10%` (Cat B warning + Lost Revenue KPI; if `mastitis`/`withdrawal` waste has no recent health record, emit prompt to log health check!). Check `ActiveWithdrawalChecker` (Phase 30): active withdrawal displays **Warning + mandatory Override checkbox & reason** (audit-logged per `ADR-08`!). Auto-create Income `Milk Sales > Dairy Cooperative Sale` dated `period_end`.
  - **Target Path(s):** `domain/usecase/milk/RecordMilkProductionUseCase.kt`
  - **Depends On:** Step 074, Step 088, Step 176
  - **Acceptance Check:** Tests verify `Sold=100, Calf=10, Home=2, Waste=15` → `Total=127`, `Waste=11.8%` triggers Cat B warning, and active Ivermectin blocks silent save until override checked + reason entered.

- **Step 182 — Build `MilkRecordScreen.kt` (Manual Sold-First Form + Waste Reasons + Summary Toast)**
  - **Action:** Render Sold-First calculator form using `CalculatorKeypad` (`Roboto Mono` live equation preview `Total = Sold + Calf + Home + Waste`). Waste reason selector (`spill`, `mastitis`, `quality`, `storage`, `withdrawal`, `colostrum_no_calf`, `other`). If `0` active calves, display Empty State #10 (`Enter Manually` / `Add Calves`). Save displays **`4 s` milk summary toast** (*"Period · Total · Revenue"* per `9.4`). Include `FormDraftAutosaveEffect` (`30s`).
  - **Target Path(s):** `presentation/features/milk/MilkRecordScreen.kt`, `presentation/features/milk/MilkRecordViewModel.kt`
  - **Depends On:** Step 122, Step 123, Step 124, Step 181
  - **Acceptance Check:** Missing numeric input shows `"0"`/`"--"` (never `NaN`); save triggers `4000ms` summary toast and updates `financial_transactions`.

- **Step 183 — Implement Optional Individual Animal Milk Tracking (3-Tier Entry)**
  - **Action:** Gated by `user_preferences.individual_milk_tracking_enabled` (default `false`; MVP toggle in Settings). When ON, unlock `individual_milk_logs` (`UUIDv7`, Morning/Evening shift, `>=0..<=60 L`) with **3 entry tiers (`7.1`)**: **(1) Voice-First** (parses `"Ganga 8.5"` via online `VoiceRecognitionService`, honest lock offline), **(2) Individual Form** (`<AnimalSelectSheet MILK_RECORDING>`), **(3) Pre-filled Batch Grid** (all active milking animals sorted by tag, `Roboto Mono` inputs). Tier 2 sums auto-populate Tier 1 farm total and invalidate cached lactation curve!
  - **Target Path(s):** `domain/usecase/milk/RecordIndividualMilkUseCase.kt`, `presentation/features/milk/IndividualMilkScreen.kt`
  - **Depends On:** Step 088, Step 095, Step 134
  - **Acceptance Check:** Batch grid entry for 20 milking cows writes 20 `UUIDv7` rows atomically and sums accurately into `MilkRecordScreen`.

- **Step 184 — Implement Yield Anomaly & 3-Day Hidden-Loss Detector**
  - **Action:** Scan `individual_milk_logs` for **`>20%` drop in 24h** (`is_abnormal` flag) and scan `production_records` for **3-day Hidden Loss** (`waste_spoilage_liters > 0` across 3 consecutive entries) plus **persistency warning** (`12%` MoM decline vs `7%` standard, `(DIM 240 / DIM 60) × 100`).
  - **Target Path(s):** `domain/usecase/milk/MilkAnomalyDetector.kt`
  - **Depends On:** Step 075, Step 088
  - **Acceptance Check:** Unit test triggers `is_abnormal` at `-21%` 24h drop, skips `-19%`, and fires Hidden Loss on 3 consecutive non-zero waste days.

- **Step 185 — Build Lactation Curve Data Engine (4-Scenario Fit + 3 Toggleable Overlays)**
  - **Action:** Feed `LactationCurveAndAnomalyMath` with animal logs (filtering `lactation_type == 'Post_Loss'` out of herd baseline per `5.3`!). Expose 3 toggleable overlay datasets (`Previous Lactation`, `Breed Standard`, `Health Markers`), reconciliation bands (`±5%` Green / `10%` Yellow / `>15%` Orange), and bottom-10% AUC culling review flag (`7.1`). Render cleanly via Vico chart card (shared with Phase 41).
  - **Target Path(s):** `domain/usecase/milk/LactationCurveDataUseCase.kt`, `presentation/features/milk/LactationCurveCard.kt`
  - **Depends On:** Step 075, Step 167, Step 183
  - **Acceptance Check:** Curves switch cleanly across all 4 density scenarios (`>60%`, `30–60%`, `<30%`, Tier-1 synthetic peak) with toggleable overlays.

- **Step 186 — Write Sold-First & Individual Milk Unit/UI Tests**
  - **Action:** Test zero double-accounting (`production_records` ↔ `financial_transactions` 1:1 link), calf consumption tier cutoffs (`d30`, `d31`, `d60`, `d90`, `d91`), withdrawal override logging, and `waste > 10%` KPI math.
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/domain/MilkAccountingTest.kt`
  - **Depends On:** Step 181, Step 183, Step 184, Step 185
  - **Acceptance Check:** All assertions pass with `BigDecimal` zero-drift precision.

**Phase 31 Exit Gate:** Sold-First + Individual 3-tier + anomaly detector + lactation curve overlays green.  
**Key Guardrails:** Never conflate milk liters with cash totals; always warn + audit-log withdrawal overrides (`ADR-08`); exclude `Post_Loss` curves from herd averages.

---

## Phase 32 — Multi-Channel Milk Ingestion: SMS Regex, Camera OCR & Amul PDF Audit

- **Track:** 07 · **Layer:** Layer 10 · **Depends On:** Phase 16, Phase 31 · **Unlocks:** Phases 39, 42  
- **Parallelizable With:** Phase 33, Phase 34 · **Effort Band:** 2.0 dev days  
- **PRD Specs:** [`7.2`](../../prd/07-finance-milk-and-pdf/7.2-three-milk-entry-channels-cooperative-pdf-audit-milk.md), [`3.4`](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md), [`4.4`](../../prd/04-business-rules-and-validation/4.4-canonical-species-biological-constants.md)  
- **Primary Packages:** `domain/usecase/milk/ingest/`, `presentation/features/milk/import/`

**Objective:** Deliver the 3 automated milk-entry channels from `7.2`: **(1) In-memory-only Offline SMS Regex Parser** (Amul, Banas `CSft-30` off-by-one + Jan prior-year `15-12`, Generic amount), **(2) CameraX OCR Slip Capture** (`1024px` JPEG `80–150 KB`, confidence badges, network timeouts, clean Gemini Vision contract bound in Phase 39), and **(3) 100% Offline Coordinate-Based `pdfbox-android` Amul PDF Import (`MILK-PDF-IMP`)** with **`milk_coop_ledger`**, **`milk_import_batches`**, and **`±₹0.05` hard math gate**.

### Steps 187–192

- **Step 187 — Implement `CoopSmsRegexParser.kt` (In-Memory Only — Raw SMS Never Persisted)**
  - **Action:** Parse pasted/shared cooperative SMS text strictly in RAM (`7.2` privacy rule: never store raw SMS body!):
    - **Amul Pattern:** `Regex("(?:Fat|F)[:\\s-]*(\\d+\\.\\d+).*?(?:Ltr|L)[:\\s-]*(\\d+\\.\\d+)", IGNORE_CASE)`
    - **Banas Dairy Summary-First (`CSft-30` off-by-one rule):** accepts `Nov 30 − Nov 16 = 14d` span as valid **30-shift** cycle; infers **prior year** on **`15-12`** messages received in **January** (`15-12` in Jan 2026 → `2025-12-15`).
    - **Generic Amount Pattern:** `Regex("(?:Rs|INR)\\.?\\s*(\\d+(?:\\.\\d{1,2})?)", IGNORE_CASE)`
    Return structured parsed preview requiring user confirm before calling `RecordMilkProductionUseCase(entry_method = "sms_import")`. Zero `READ_SMS` dangerous permission needed (paste / Share sheet intent!).
  - **Target Path(s):** `domain/usecase/milk/ingest/CoopSmsRegexParser.kt`
  - **Depends On:** Step 074
  - **Acceptance Check:** Unit tests verify Amul, Banas `Nov 16–Nov 30` (`30 shifts`), Jan `15-12` → prior year `2025`, and confirm zero raw SMS string fields exist in output entity.

- **Step 188 — Build `MilkOcrProcessor.kt` (`1024px` JPEG `80–150KB`, Timeouts & Confidence Badges)**
  - **Action:** Define `SlipOcrProvider` interface (implemented by Gemini Vision in Phase 39, with manual-queue offline fallback right away!). Use `OcrImagePrep` (`1024px` grayscale JPEG q=70, `80–150 KB`). Apply adaptive network policy (`7.2`): Wi-Fi/4G **`30 s`** timeout, 3G warning **`15–30 s`**, 2G auto-queue offline. Render field confidence chips: **High (`>=95%`)** green auto-fill, **Medium (`80–95%`)** yellow highlight, **Low (`<80%`)** red mandatory manual confirm. Note pricing policy: Fat/SNF rates are **co-op-calculated inputs** (no linear Two-Axis Fat/SNF calculator in v1).
  - **Target Path(s):** `domain/usecase/milk/ingest/MilkOcrProcessor.kt`, `domain/usecase/milk/ingest/SlipOcrProvider.kt`
  - **Depends On:** Step 091, Step 106
  - **Acceptance Check:** Test confirms `2G` queues request locally without spinning `30s` and `confidence = 0.78` forces red manual confirm.

- **Step 189 — Implement `AmulPdfCoordinateParser.kt` (`pdfbox-android` 100% Offline)**
  - **Action:** Initialize `PDFBoxResourceLoader.init(context)` lazily on `Dispatchers.IO`. Extract positioned glyph boxes (`PDFTextStripper` subclass reading `(x, y)` coordinates) grouping rows by Y-baseline tolerance and parsing **7 expected columns** (`DD-MM-YYYY`, shift `M|E`, species `C|B`, `liters`, `fat`, `snf`, `rate`, `amount`) plus grouping split pours visually. Validate species Fat/SNF bounds from `4.4` (Cow Fat `3.0–5.5%`/SNF `8.0–9.5%`; Buf Fat `5.5–12.0%`/SNF `8.5–11.0%`) and max session weight **`150.00 L`**. Compute SHA-256 `file_fingerprint` to block duplicate batch re-imports.
  - **Target Path(s):** `domain/usecase/milk/ingest/AmulPdfCoordinateParser.kt`
  - **Depends On:** Step 002, Step 067, Step 074
  - **Acceptance Check:** Golden-fixture test parses realistic synthetic Amul co-op PDF offline (zero network), detects split Morning pours, and flags `155.00 L` error row.

- **Step 190 — Implement `MilkCoopReconciler.kt` (`±₹0.05` Gate & Reverse-Allocation)**
  - **Action:** Validate **every** parsed PDF row against strict **`|liters × rate − amount| <= ₹0.05`** (5-paise hard limit — `Variance_Alert` above `₹0.05`!). Persist raw rows to **`milk_coop_ledger`** + batch metadata to **`milk_import_batches`** (prevents double accounting & bypasses current-`Dry`-status blocks on historical rows!). Reverse-allocate into `production_records` (`entry_method = "pdf_bulk_import"`, `linked_import_batch_id`), preserving existing manual `calf`/`home`/`waste`; when absent, delegate to canonical **`CalfConsumptionCalculator`** (`7.1`: `4.5 / 3.5 / 2.5 L/d` split across M/E shifts), configurable `UserPrefs.default_home_consumption_per_shift` (default `1.0 L/shift`), `waste = 0`, tagged `is_estimated = true`.
  - **Target Path(s):** `domain/usecase/milk/ingest/MilkCoopReconciler.kt`
  - **Depends On:** Step 088, Step 189
  - **Acceptance Check:** Row with `₹0.05` diff marks `Audited_Match`; row with `₹0.06` diff routes to `Action Required` (`Variance_Alert`); duplicate `file_fingerprint` blocks re-import.

- **Step 191 — Build `MilkPdfImportReviewScreen.kt` (`/records/milk` Import Flow)**
  - **Action:** Implement full PDF import review UX (`7.2`): SAF PDF file picker, reconciliation summary card (`rows`, `total L`, `gross ₹`, `variances`), segmented tabs **`Action Required`** vs **`Ready to Save`**, split-pour accordion cards, inline row edit for flagged rows, and sticky `60.dp` Save bar committing valid batch atomically.
  - **Target Path(s):** `presentation/features/milk/import/MilkPdfImportReviewScreen.kt`, `presentation/features/milk/import/MilkImportViewModel.kt`
  - **Depends On:** Step 121, Step 187, Step 188, Step 190
  - **Acceptance Check:** Compose test confirms variance rows land exclusively under `Action Required` and sticky save commits `milk_coop_ledger` + `production_records` together.

- **Step 192 — Write Multi-Channel Ingestion Integration Tests**
  - **Action:** Test SMS + OCR mock + golden PDF import end-to-end verifying single `financial_transactions` Income posting per period (zero double accounting).
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/domain/MilkIngestionTest.kt`
  - **Depends On:** Step 191
  - **Acceptance Check:** All 3 channels produce exact reconciled totals matching `₹0.05` tolerance.

**Phase 32 Exit Gate:** SMS Regex, OCR pipeline (`80–150KB`), and offline `pdfbox-android` Amul PDF Audit (`±₹0.05`) verified.  
**Key Guardrails:** Never request invasive `READ_SMS` permission; never persist raw SMS text; never use linear Fat/SNF formula (rates are co-op inputs).

---

## Phase 33 — "No-Wallet" Financial Core, v12.0 Quick Save & Dynamic Categories

- **Track:** 07 · **Layer:** Layer 11 · **Depends On:** Phase 09, Phase 13, Phase 14, Phase 15, Phase 21, Phase 23 · **Unlocks:** Phases 34–35, 41–42  
- **Parallelizable With:** Phase 31, Phase 32 · **Effort Band:** 2.0 dev days  
- **PRD Specs:** [`1.5` (ADR-07)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`7.3`](../../prd/07-finance-milk-and-pdf/7.3-no-wallet-financial-core-dynamic-categories-v12-0-fi.md), [`7.4`](../../prd/07-finance-milk-and-pdf/7.4-complete-financial-category-taxonomy-12-expense-7-in.md), [`7.5`](../../prd/07-finance-milk-and-pdf/7.5-canonical-9-auto-creation-financial-triggers.md)  
- **Primary Packages:** `domain/usecase/finance/`, `presentation/features/finance/`

**Objective:** Deliver the complete `"No-Wallet"` ledger (`EXPENSE`, `INCOME`, `DEBT_LOAN`, `₹10L` cap), **v12.0 Quick Save Rule** (parent → virtual leaf `General`), **Top-4 Smart Threshold**, **`MOD-FIN-CAT-SELECT-032` Sort Bottom Sheet**, dynamic custom categories w/ **FTS5/Levenshtein `>=0.82` dedup**, local **`>10×` / bimonthly `>5`** & District **10-User Rule** hooks, `#hashtag` **Regex Note Split Engine**, **Gujarati Voice STT Cleanup**, **Transition Cost Center (`−21d..+21d`)**, and **7-State Dup Guard**.

### Steps 193–198

- **Step 193 — Implement `RecordTransactionUseCase.kt` (7-State FSM, Dup Guard, Transition Corridor)**
  - **Action:** Drive `FinanceTransactionFsm` (Phase 14): enforce `>0` / `<=₹10,00,000` (`10 Lakhs`), `Pending` vs `Completed` payment-method guard, **24h Duplicate Guard** on `[category_id, amount, transaction_date]` triggering **`[100, 50, 100] ms` haptic** on collision vs **`30 ms` haptic** on save, **v12.0 Quick Save** mapping parent-folder selection to hidden virtual leaf `General` (`ADR-07`), and **Transition Cost Center (`v4.2.0`)** auto-setting `is_transition_cost = true` if dated within linked animal's **`−21d..+21d` calving corridor**!
  - **Target Path(s):** `domain/usecase/finance/RecordTransactionUseCase.kt`
  - **Depends On:** Step 082, Step 088, Step 029
  - **Acceptance Check:** Unit test asserts parent save maps to `General` leaf, duplicate within 24h pauses w/ dup verdict, and transaction at `ECD − 10d` flags `is_transition_cost = true`.

- **Step 194 — Implement `DynamicCategoryUseCase.kt`, Fuzzy Dedup & Local/District Promotion Rules**
  - **Action:** Support inline section hook (`Add Custom [Section] Subcategory...`) and global bottom hook (`CREATE ENTIRE NEW MAIN CATEGORY`). Before save, run NFC normalize → collapse → `LevenshteinDedup` (**`>=0.82` in `<=15ms`**): pause and present `[Use Existing]` vs `[Save New Custom Anyway]`. Support local promotion flagging (bimonthly `>5` / lifetime `>10×` per `7.3`, preserving `\u0A80-\u0AFF` & `\u0900-\u097F`), District **"10-User Rule"** remote adoption counter metadata, and offline conflict merge rule (identical twins reparent FKs; deleted custom categories w/ linked txns hide instead of hard-drop).
  - **Target Path(s):** `domain/usecase/finance/DynamicCategoryUseCase.kt`
  - **Depends On:** Step 050, Step 088
  - **Acceptance Check:** Creating `"Kapasiya khol"` when `"Kapasya khol"` exists pauses with dedup match `>=0.82`; deleting category with 1 linked tx sets `is_active = false` (preserves tx FK).

- **Step 195 — Implement `NoteSplitRegexEngine.kt` & `GujaratiVoiceCleanup.kt` (`<=50ms`)**
  - **Action:** Implement **Regex Note Split Engine** `Regex("([A-Za-z\\u0A80-\\u0AFF\\u0900-\\u097F\\s]+)\\s+(\\d+)")` splitting multi-item notes (e.g., `"Khol 1200 Chara 800"`) into confirmation sub-cards (`is_split = true`, `items_json`). Implement **`GujaratiVoiceCleanup`** (`<=50ms`) stripping exact 10 debris tokens from `7.3`: `"એલા લખો"`, `"નવું બનાવો"`, `"નોંધ કરો"`, `"ભાઈ"`, `"આપણે"`, `"એમાં"`, `"રૂપિયા"`, `"લાવ્યા"`, `"નવો"`, `"નવી"`.
  - **Target Path(s):** `domain/usecase/finance/NoteSplitRegexEngine.kt`, `domain/usecase/finance/GujaratiVoiceCleanup.kt`
  - **Depends On:** Step 017
  - **Acceptance Check:** Unit test parses `"ખોળ 1200 ઘાસ 800"` into 2 split items; voice cleanup removes debris tokens in `<5ms`.

- **Step 196 — Build `CategorySortBottomSheet.kt` (`MOD-FIN-CAT-SELECT-032`) & Quick Save Picker**
  - **Action:** Build exact sheet spec from `7.3`: **60% backdrop shroud**, **`16.dp`** rounded top corners, **`56.dp`** rows, **`24.dp`** custom radio dots, **`150 ms`** instant dismiss. 3 Sort Modes: **`SORT_ALPHABETICAL`** (`Gujarati → Devanagari → Latin`), **`SORT_FREQUENCY`** (90d usage), **`SORT_RECENCY`** (top 5 unique leaves). Render **Top-4 Smart Threshold** per folder + full-width **`60.dp` `+ Show More / વધુ જુઓ`** inline expander + search flattening all levels + 1-tap Quick Save button on parent folders (`ADR-07`).
  - **Target Path(s):** `presentation/features/finance/CategoryPickerSheet.kt`, `presentation/features/finance/CategorySortBottomSheet.kt`
  - **Depends On:** Step 017, Step 121, Step 194
  - **Acceptance Check:** Compose test confirms Top-4 cap + `+ Show More` expansion, `56.dp` sort rows, `150ms` dismiss, and exact GU→DEV→LAT order.

- **Step 197 — Build `AddTransactionScreen.kt` (Keypad + Full-Screen `#hashtag` Note Editor)**
  - **Action:** Auto-focus Amount launching `CalculatorKeypad` (native keyboard suppressed). Optional `<AnimalSelectSheet(EXPENSE_LEDGER)>`, receipt photo (`ByosMediaVault`), payment method/status (`Cash|Bank Transfer|Cheque|Digital Payment|Credit|Other`), voice-entry mic (`GujaratiVoiceCleanup`), and full-screen **Note Editor** with `#hashtag` parsing + **`12h`-cached autocomplete** + live Note Split confirmation cards.
  - **Target Path(s):** `presentation/features/finance/AddTransactionScreen.kt`, `presentation/features/finance/NoteEditorDialog.kt`, `presentation/features/finance/FinanceAddViewModel.kt`
  - **Depends On:** Step 122, Step 125, Step 134, Step 193, Step 195, Step 196
  - **Acceptance Check:** Save fires `30ms` haptic on success, `[100,50,100]ms` on duplicate; `#monsoon #feed` extracts 2 searchable hashtags.

- **Step 198 — Build Finance Ledger Screens (`All`, `Income`, `Expenses`, `AUTO-GENERATED` Badges)**
  - **Action:** Implement `/finance/all-transactions`, `/finance/income`, `/finance/expenses`, plus `Debt_Loan` filter tab (`12/7/5` taxonomy summary headers). Auto-generated transactions (`7.5` all 9 triggers) render green **`AUTO-GENERATED`** badge with locked Amount/Date and deep-link Edit button routing directly to the source record (`4.3`).
  - **Target Path(s):** `presentation/features/finance/FinanceLedgerScreens.kt`, `presentation/features/finance/FinanceListViewModel.kt`
  - **Depends On:** Step 088, Step 197
  - **Acceptance Check:** Tapping edit on an auto-generated Vaccination expense navigates directly to that Vaccination record (never edits amount locally).

**Phase 33 Exit Gate:** Full `"No-Wallet"` ledger, Quick Save, `MOD-FIN-CAT-SELECT-032`, fuzzy dedup, split regex, Gujarati STT cleanup, and 9 auto-trigger badges green.  
**Key Guardrails:** Zero consumer bank/wallet balance tracking; hard cap `₹10,00,000`/tx; preserve custom categories with linked txns via `is_active = false`.

---

## Phase 34 — Animal Insurance Module (`INS` — 5 Screens & Claim FSM)

- **Track:** 07 · **Layer:** Layer 12 · **Depends On:** Phase 14, Phase 15, Phase 16, Phase 20, Phase 25, Phase 33 · **Unlocks:** Phases 37, 42  
- **Parallelizable With:** Phase 35 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`3.4`](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md), [`4.3`](../../prd/04-business-rules-and-validation/4.3-immutable-locked-fields.md), [`5.6`](../../prd/05-operational-modules/5.6-animal-insurance-module-ins.md), [`6.2` (Alerts 15–16)](../../prd/06-alerts-and-automation/6.2-canonical-23-alert-taxonomy-zero-id-collisions.md)  
- **Primary Packages:** `domain/usecase/insurance/`, `presentation/features/insurance/`

**Objective:** Deliver all **5 `INS` screens**, 8 Gujarat insurance schemes, immutable `ear_tag_number` snapshot, sum-insured spelled in words, **Claim FSM** (`Filed → Draft` only backward edge, locked fields at `Filed+`), `IFSC` regex validation, auto-finance links (`Insurance Premium` Expense & `Insurance Claim Settlement` Income), and soft archival warning.

### Steps 199–204

- **Step 199 — Seed 8 Gujarat Schemes & Implement `InsuranceUseCases.kt`**
  - **Action:** Seed scheme presets (`5.6`): *Rashtriya Pashudhan Bima Yojana, Gujarat Pashudhan Bima Yojana, National Insurance, New India Assurance, Oriental, United India, IFFCO-Tokio, Bajaj Allianz*. Implement `CreatePolicyUseCase` (snapshots **`ear_tag_number` permanently**, warns `<₹5,000`, caps `₹99,99,999`, posts Expense `Insurance Premium` if paid & advances `next_premium_due_date` for `Annual|Semi_Annual|Quarterly`), and `TransitionClaimUseCase` (enforces `InsuranceClaimFsm`, locks `incident_date`/`claim_type`/`claim_amount_requested` at `Filed+`, posts Income `Insurance Claim Settlement` on `Paid` using **`claim_amount_received`** (fallback `claim_amount_approved`), guarded idempotently by `linked_transaction_id`).
  - **Target Path(s):** `domain/usecase/insurance/InsuranceUseCases.kt`, `domain/model/GujaratInsuranceSchemes.kt`
  - **Depends On:** Step 081, Step 089, Step 068
  - **Acceptance Check:** Unit test asserts policy `ear_tag_number` snapshot stays unchanged after animal retag, and `Paid` claim auto-creates Income transaction once.

- **Step 200 — Screen 1: `InsuranceListScreen.kt` (`/insurance`)**
  - **Action:** 4-column summary stats card (Active, Sum Insured, Expiring Soon, Claims Open) + filter tabs **`All | Active | Expiring Soon | Claims Active`**, FTS5 search over `insurer_name`/`scheme_name`/`policy_number`, and archival warning chip (`"Animal archived — review policy"` per `5.6`).
  - **Target Path(s):** `presentation/features/insurance/InsuranceListScreen.kt`, `presentation/features/insurance/InsuranceViewModel.kt`
  - **Depends On:** Step 052, Step 199
  - **Acceptance Check:** Archived animal's policy remains visible with soft warning badge (never silently hidden or cancelled).

- **Step 201 — Screen 2: `AddEditPolicyScreen.kt` (Quick/Detailed + Sum in Words)**
  - **Action:** Quick/Detailed toggle, `<AnimalSelectSheet>`, scheme dropdown (`Government|Private`), coverage multi-select (`Death|Accident|Disease|Theft`), **`sum_insured_amount`** displaying live **`IndianCurrencyFormatter.amountInWords()`** beneath field (`5.6`), `1–5 yr` term, `One_Time|Recurring` premium fields, agent contact, and policy document photo (`ByosMediaVault`).
  - **Target Path(s):** `presentation/features/insurance/AddEditPolicyScreen.kt`
  - **Depends On:** Step 016, Step 115, Step 134, Step 199
  - **Acceptance Check:** Entering `50000` displays spelled words in active language (`gu`/`hi`/`en`); `4000` shows soft warning `<₹5,000`.

- **Step 202 — Screen 3: `PolicyDetailScreen.kt` (`/insurance/:policy_id`, 5 Collapsible Cards)**
  - **Action:** 5 collapsible cards: (1) Coverage & Policy Terms (immutable tag snapshot badge), (2) Insured Animal Snapshot, (3) Premium Schedule & Pay Action, (4) Policy Documents (`ByosPhotoThumb`), (5) Linked Claims List + `[File Claim]` CTA.
  - **Target Path(s):** `presentation/features/insurance/PolicyDetailScreen.kt`
  - **Depends On:** Step 126, Step 199
  - **Acceptance Check:** All 5 cards collapse/expand cleanly; paying recurring premium advances `next_premium_due_date` and logs Expense.

- **Step 203 — Screen 4: `AddClaimScreen.kt` (`/insurance/:policy_id/claim/add`)**
  - **Action:** Validate `incident_date` within policy term & non-future, `incident_description` (`20–1000` chars), `claim_amount_requested <= sum_insured`, cert photos (`vet cert`, `death cert`, `post-mortem`, `incident` max 5 via BYOS), `bank_account_number` (`<=20`, masked on display), and strict **`bank_ifsc`** regex **`^[A-Z]{4}0[A-Z0-9]{6}$`**.
  - **Target Path(s):** `presentation/features/insurance/AddClaimScreen.kt`
  - **Depends On:** Step 068, Step 115, Step 199
  - **Acceptance Check:** Invalid IFSC blocks submit inline; claim requested `> sum_insured` rejected immediately.

- **Step 204 — Screen 5: `ClaimDetailScreen.kt` (Vertical Timeline Tracker + Status Sheet)**
  - **Action:** Vertical status timeline reading append-only `status_history_json`, bottom sheet presenting ONLY valid forward transitions (plus `Filed → Draft`), mandatory `rejection_reason` field on `Rejected`, locked read-only fields badge for `Filed+` and full lock on `Paid` (`5.6`).
  - **Target Path(s):** `presentation/features/insurance/ClaimDetailScreen.kt`, `app/src/test/java/com/dairysathi/app/domain/InsuranceFlowTest.kt`
  - **Depends On:** Step 081, Step 199
  - **Acceptance Check:** `Paid` claim hides edit controls permanently; `Filed → Draft` works while `Under_Review → Draft` option does not appear.

**Phase 34 Exit Gate:** All 5 `INS` screens, 8 Gujarat schemes, Claim FSM, IFSC regex, and auto-finance links green.  
**Key Guardrails:** `ear_tag_number` snapshot is immutable forever; never auto-cancel active policy on animal sale/death.

---

## Phase 35 — Extended Farm Modules (Master PRD 2) & In-Place Mock Data Generator

- **Track:** 07 · **Layer:** Layer 12 + Dev Utility · **Depends On:** Phase 13, Phase 15, Phase 25, Phase 30, Phase 33 · **Unlocks:** Phases 38, 43, 45  
- **Parallelizable With:** Phase 34 · **Effort Band:** 2.0 dev days  
- **PRD Specs:** [`5.7`](../../prd/05-operational-modules/5.7-extended-farm-modules-master-prd-2-v3-5-0.md), [`5.8`](../../prd/05-operational-modules/5.8-in-place-mock-data-generator-utility.md), [`2.5`](../../prd/02-architecture-and-stack/2.5-dual-timestamp-clock-drift-architecture.md)  
- **Primary Packages:** `presentation/features/{inventory,sheds,rations,weight}/`, `presentation/features/mockgen/`, `domain/usecase/mockgen/`

**Objective:** Deliver the 4 Extended `v3.5.0` farm modules (**Inventory A–D**, **Shed Digital Twin & Water Troughs**, **TMR Ration Profiles**, **Weight Schaeffer's & BCS `1.0–5.0`**) and the strictly Firebase-isolated **In-Place Mock Data Generator** (`13` tables ONLY, `sync_status = 'excluded'`, `seed = 12004`, 8 scenarios, `<2s` Purge & Hydrate, `"DELETE"` Fresh Start).

### Steps 205–210

- **Step 205 — Build Inventory Engine UI & Use Cases (Categories A–D)**
  - **Action:** Per `5.7`: (A) **Semen Straws** (Bull ID, Sire Potential, Sexed flag `10×` cost, batch traceability, auto-decrement wired with AI Phase 26, zero-stock hard-disable); (B) **Medicine & Supplements** (generic salt, unit, default withdrawal days → auto Safe Milk Date, **Open Vial fractional usage**, `<20%` low-stock badge); (C) **Feed & Fodder** (weighted-avg cost valuation, nightly "Daily Burn" helper called in Phase 38, monthly physical audit reconciliation); (D) **Machinery & Assets** (service logs + annual depreciation → P&L summary).
  - **Target Path(s):** `presentation/features/inventory/InventoryScreen.kt`, `domain/usecase/extended/InventoryUseCases.kt`
  - **Depends On:** Step 089, Step 121
  - **Acceptance Check:** Open-vial usage deducts `0.25` bottle cleanly; `<20%` remaining triggers low-stock warning; machinery depreciation calculates straight-line annual cost.

- **Step 206 — Build Shed Digital Twin & Water Troughs Screen**
  - **Action:** Shed CRUD (`dimensions`, `area_sqft`, `max_capacity`, cooling, floor type w/ lameness risk indicator, hygiene score `1–5` w/ mastitis risk note). Compute live **`>110%` overcrowding alert** and **`<40 sq.ft/adult` welfare alert**. Water Trough list with **7-day scrubbing alert** & 1-tap `"Mark Scrubbed Today"`.
  - **Target Path(s):** `presentation/features/sheds/ShedsScreen.kt`, `domain/usecase/extended/ShedEvaluationUseCase.kt`
  - **Depends On:** Step 077, Step 089
  - **Acceptance Check:** Shed with `12` cows in `10`-cap shed shows `120%` overcrowding alert; `350 sq.ft` / `10` adults (`35 sq.ft`) shows welfare alert; trough scrubbed `8d` ago alerts red.

- **Step 207 — Build TMR Ration Profiles Screen (Feed Taxonomy, 400g/L Rule & Seasonal Prompts)**
  - **Action:** Seed feed catalog covering exact `5.7` taxonomy (**Green Fodder:** Maize, Sorghum/Jowar, Berseem/Lucerne, Napier Grass · **Dry Fodder:** Wheat Straw, Rice Straw, Groundnut Hay, Sorghum Stalks · **Concentrate:** Cattle Feed Pellets, Cotton Seed Cake, Groundnut Cake, Soybean Meal, Maize Grain, Wheat/Rice Bran, Mineral Mixture · **Supplements:** Calcium, Vitamins, Growth Promoters). Compute DM%, concentrate protein density, daily feed cost → auto-ledger button, daily feed usage balance sheet, **`400 g/L` concentrate thumb-rule underfeeding warning**, and seasonal banners (**March = Summer**, **July = Monsoon**).
  - **Target Path(s):** `presentation/features/rations/RationsScreen.kt`, `app/src/main/res/raw/seed_feed_taxonomy.json`
  - **Depends On:** Step 077, Step 089
  - **Acceptance Check:** Ration with `3 kg` concentrate for `15 L/d` cow triggers underfeeding warning (needs `6 kg` at `400 g/L`); March date surfaces Summer banner.

- **Step 208 — Build Weight Tracking (Schaeffer's Formula) & BCS (`1.0–5.0`) Screen**
  - **Action:** Girth/Length inches keypad computing **`Weight_kg = ((Girth² × Length) / 300) / 2.2046`**, breed-specific heifer growth curve (`0–24 mo`, Vico chart), and visual **BCS `1.0–5.0` (`0.25` step)** picker triggered at `Dry_Off`, `Calving` (target `3.5`), and `Routine`.
  - **Target Path(s):** `presentation/features/weight/WeightBcsScreen.kt`, `domain/usecase/extended/WeightBcsUseCase.kt`
  - **Depends On:** Step 077, Step 089
  - **Acceptance Check:** Girth/length inputs auto-update `animals.current_weight_kg` & `latest_bcs` and warn if calving BCS `<2.75` or `>4.25`.

- **Step 209 — Implement `MockDataGeneratorEngine.kt` (`seed = 12004`, 13-Table Lock & `excluded` Barrier)**
  - **Action:** Deterministic `kotlin.random.Random(seed = 12004)` seeding **strictly the 13 allowed tables ONLY** (`animals`, `heat_records`, `ai_records`, `calving_records`, `vaccination_records`, `deworming_records`, `dehorning_records`, `health_records`, `production_records`, `financial_transactions`, `alerts`, `activities`, `dismissed_alerts_archive`). **ZERO writes** to protected tables (`farmers`, `user_preferences`, `app_metadata`, `query_cache`, `deletion_metadata`, `audit_log`, `search_index`, `cache_invalidation_rules`). Every row sets **`sync_status = 'excluded'`** *(canonical mock-isolation barrier; `device_last_modified = 'mock_generator'`, **raw `System.currentTimeMillis()`** — no `server_time_offset`!)*. Biological fidelity (`5.8`): tags `GJ-001`..`GJ-300`, single co-op (`Amul` or `Banas Dairy`), Wood's curve milk, Monsoon `₹43–46/L` / other `₹47–55/L`, Cow Fat `3.5–5.0%` / Buf `6.0–8.0%`, 36h AI split, PPR Buf-only, Brucellosis `<8 mo`, Cow-only dehorning `6–12 wk`. Implement **`<2s` Purge & Hydrate reset** + post-seed/remove `SyncQueueDao.deleteMockRows()`.
  - **Target Path(s):** `domain/usecase/mockgen/MockDataGeneratorEngine.kt`
  - **Depends On:** Step 014, Step 058, Step 075, Step 085
  - **Acceptance Check:** Seeding 40 animals across 6 mo completes `<2s`, deterministic across runs with `seed=12004`, **`0` rows in `sync_queue`**, and **`0` Firestore calls**!

- **Step 210 — Build `MockDataGeneratorScreen.kt` (5 Sections + 8 Scenarios + `"DELETE"` Fresh Start)**
  - **Action:** Render exact 5 sections from `5.8`: (1) Herd Config slider (`25–300`, default `40`, 5 species steppers summing to slider, `1/3/6*/9/12 mo` history), (2) **8 Scenario Cards** (*Healthy, Struggling, Monsoon Peak, New Farm, High Performance, Drought, Disease Outbreak, Post-Calving Flush*), (3) **10 Module Toggles** (`Animals` locked ON), (4) Computed **Preview Panel** (`0` DB writes!), (5) **3-Way Actions**: **Seed Mock Data** (Orange), **Remove Mock Data** (Grey, deletes only `sync_status = 'excluded'`), **Fresh Start** (Red 2-step `CriticalConfirmDialog` requiring exact **`"DELETE"`** + mandatory `Auto_` safety backup!).
  - **Target Path(s):** `presentation/features/mockgen/MockDataGeneratorScreen.kt`, `presentation/features/mockgen/MockDataViewModel.kt`, `app/src/test/java/com/dairysathi/app/domain/MockIsolationTest.kt`
  - **Depends On:** Step 117, Step 126, Step 209
  - **Acceptance Check:** Automated test runs all 8 scenarios, asserts `sync_queue` has `0` mock rows, and confirms Remove leaves real farmer rows intact.

**Phase 35 Exit Gate:** Extended V12 modules (A–D, Sheds, TMR, Weight/BCS) + isolated Mock Data Generator (`seed=12004`, `sync_status='excluded'`) verified.  
**Key Guardrails:** Never allow Mock Gen to write protected tables or touch `FirebaseFirestore`; keep Fresh Start gated by exact `"DELETE"` + `Auto_` snapshot.
