# Track 06 — Breeding, PLM, Close-Up Transition & Health / EVP (Phases 26–30 · Steps 151–180)

> **Master Plan:** [Implementation Plan Index](README.md) · **Previous:** [← Track 05](track-05-phases-21-25-shell-ui-onboarding-animals.md) · **Next:** [Track 07: Milk & PDF Audit, Finance, Insurance, Extended V12 & Mock Gen →](track-07-phases-31-35-milk-finance-ins-extended.md)  
> **Architecture Layers (`2.4`):** Layers 8–9 · **Specs Covered:** `4.2`, `4.4`, `5.2`–`5.5`, `7.5` (auto-finance hooks)  
> **Exit Milestone:** End-to-end biological lifecycle implemented — Heat/AI (36h Split & Universal Auto-Fail `v4.2.2`), PD & 4-write Atomic Calving, PLM (8 loss types + Uterine Prolapse red gate), V11.10 Close-Up 80dp slide gate, Health (13 vaccines, deworming withdrawal override, cow-only dehorning, 18 conditions, `1962` helpline, 4-part Health Score, Culling/"Three Strikes") & bundled offline EVP database.

---

## Phase 26 — Heat/Estrus & Artificial Insemination (AI) Module

- **Track:** 06 · **Layer:** Layer 8 · **Depends On:** Phase 12, Phase 13, Phase 15, Phase 23, Phase 25 · **Unlocks:** Phases 27, 37, 41–42  
- **Parallelizable With:** None (drives PD/Calving/PLM) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`4.2`](../../prd/04-business-rules-and-validation/4.2-severity-matrix-categories-a-f.md), [`4.4`](../../prd/04-business-rules-and-validation/4.4-canonical-species-biological-constants.md), [`5.2`](../../prd/05-operational-modules/5.2-breeding-reproduction-engine.md), [`7.5`](../../prd/07-finance-milk-and-pdf/7.5-canonical-9-auto-creation-financial-triggers.md)  
- **Primary Packages:** `domain/usecase/breeding/`, `presentation/features/breeding/`

**Objective:** Implement Heat/Estrus tracking (8 symptom checkboxes, WMA outlier filtering, 12–18h optimal AI window) and AI entry (3-choice Heat backward link, **36-Hour Split Rule**, **Universal AI Auto-Fail `ΔT >= 36h` + `migration_v4.2.2` backfill**, 7 AM–7 PM service-hour warning, semen stock hard-disable hook, auto PD `+75d`, ECD `+280/310d`, auto Expense).

### Steps 151–156

- **Step 151 — Implement `RecordHeatUseCase.kt` (WMA, Alert 1 Clear & Heat-Return Auto-Fail)**
  - **Action:** Validate Cat A (`>=13 mo`, female, active) & Cat C (`Pregnant` → prompt `Open` OR trigger **PLM suspected abortion modal** if PD was `Positive` per `5.3`; `Barren` → prompt `Open`). On save: clear Alert 1 (`Heat Expected`), recompute WMA cycle classification (`3+` heats, exclude `<10d`/`>45d`, warn `<14d`/`>35d`), run **Universal AI Auto-Fail** if pending AI has `ΔT >= 36h` (`pd_result_method = "Auto-Failed by Subsequent Event"`, `outcome = "Failed_Heat_Return"`, increment `consecutive_ai_failures`, clear PD alerts, stage → `Open`), and compute `12–18h` optimal AI window masked to `07:00–19:00`.
  - **Target Path(s):** `domain/usecase/breeding/RecordHeatUseCase.kt`
  - **Depends On:** Step 069, Step 076, Step 087
  - **Acceptance Check:** Tests confirm `ΔT = 36h` on pending AI flips `Failed_Heat_Return` and increments failures; `ΔT = 20d` Cow on `PD Positive` launches suspected-abortion decision instead of silent auto-fail!

- **Step 152 — Build `HeatRecordScreen.kt` (Quick/Detailed + 8 Symptom Checkboxes)**
  - **Action:** Use `<AnimalSelectSheet(HEAT_REGISTER)>`, `FormDraftAutosaveEffect` (`30s`). *Quick:* Animal, Date, Intensity (`Strong 1.5×`, `Moderate 1.0×`, `Weak 0.7×`, `Silent 0.5×`). *Detailed:* Time (renders calculated `12–18h` AI window chip), **all 8 Symptom Checkboxes** (*Standing heat, Restlessness, Mucus discharge, Swollen vulva, Mounting other animals, Decreased milk production, Sniffing/following, Other [free text]*), Notes (`<=200`). Include Heat history list + WMA badge (`Regular / Slightly Irregular / Irregular`).
  - **Target Path(s):** `presentation/features/breeding/HeatRecordScreen.kt`, `presentation/features/breeding/HeatViewModel.kt`
  - **Depends On:** Step 134, Step 137, Step 151
  - **Acceptance Check:** Compose test checks all 8 checkboxes render cleanly in Gujarati/Hindi/English with `60.dp` touch rows.

- **Step 153 — Implement `RecordAiUseCase.kt` (36h Split, Auto-Fail, Semen Stock & Auto-Expense)**
  - **Action:** Validate female `>=15 mo` (`13–14 mo` Cat C warning, `<13 mo` Cat A hard block). Warn outside rural service hours (`07:00–19:00`). Check `<36h` prior pending AI (**36-Hour Split Rule**: AM-PM-AM double straw stays same cycle!). For **ANY** subsequent AI with **`ΔT >= 36h`** (`short 36h–17d` soft warn + auto-fail; `normal 18–24d`; `delayed 25–40d`; `overdue 41+d`), auto-fail prior pending AI identically to Step 151. Read linked `semen_item_id` via `InventoryDao` (**hard-disable zero-stock straws**, atomically decrement stock `-1` if selected). Auto-schedule `pd_test_scheduled = ai_date + 75d`, `expected_calving_date = ai_date + 280d (Cow) / 310d (Buf)`, and call `AutoFinanceTriggerBridge` (`Veterinary & Health > Artificial Insemination` if `cost > 0`). Trigger Cat C prompt if animal is `Barren` (`5.5`).
  - **Target Path(s):** `domain/usecase/breeding/RecordAiUseCase.kt`
  - **Depends On:** Step 057, Step 076, Step 087, Step 088
  - **Acceptance Check:** Unit tests verify `18h` gap groups into same cycle, `36h` gap auto-fails prior AI, `0`-stock straw is blocked, and `cost = 350` auto-posts Expense.

- **Step 154 — Implement `AiToHeatBackwardLinkDialog.kt` (3-Choice Dialog)**
  - **Action:** When recording AI with no heat within prior `48h`, present mandatory 3-choice dialog (`5.2`): **(a) Auto-Generate Heat** (`is_auto_generated = true`, `generated_from_ai_id`, excluded from conception-rate proxy analytics!), **(b) AI-Only Flag** (`heat_record_missing = true`), **(c) Manual Guided Entry**. Render distinct **`Auto`** vs **`Verified`** badges in breeding timelines.
  - **Target Path(s):** `presentation/features/breeding/AiToHeatBackwardLinkDialog.kt`
  - **Depends On:** Step 153
  - **Acceptance Check:** Option (a) creates linked `heat_records` row with `is_auto_generated = true` and `Auto` badge; conception math excludes it.

- **Step 155 — Build `AiRecordScreen.kt` & Breeding Timeline View**
  - **Action:** `<AnimalSelectSheet(ARTIFICIAL_INSEMINATION)>`, bull type (`Registered Semen|Local Bull|Natural_Service`), semen dropdown wired to `InventoryDao` (showing batch, sexed flag, **disabled when qty == 0**), technician (`<=50`), cost (`CalculatorKeypad`), auto-generated locked-toggle checkbox (`7.5`), notes (`<=200`), plus chronological Heat/AI/PD/Calving timeline screen.
  - **Target Path(s):** `presentation/features/breeding/AiRecordScreen.kt`, `presentation/features/breeding/BreedingRecordsListScreen.kt`, `presentation/features/breeding/AiViewModel.kt`
  - **Depends On:** Step 122, Step 134, Step 153, Step 154
  - **Acceptance Check:** Out-of-hours AI (`21:00`) displays non-blocking rural hours warning; `cost` shows checked/locked auto-expense indicator.

- **Step 156 — Implement `UniversalAiAutoFailMigrationV422.kt` (Backfill Historical False Fails)**
  - **Action:** Implement idempotent data-repair job (`5.2`: migration `v4.2.2`) scanning existing `ai_records` where `outcome = 'Failed_Heat_Return'` joined against `heat_records`/`ai_records` where `ΔT` between subsequent event and prior AI was **`24–35.9h`**, reverting `pd_result_method = null`, `outcome = 'Pending'`, and decrementing `consecutive_ai_failures` safely in **`<100 ms`** inside one transaction + logging to `migration_log`.
  - **Target Path(s):** `data/local/migrations/UniversalAiAutoFailMigrationV422.kt`
  - **Depends On:** Step 046, Step 153
  - **Acceptance Check:** Test seeds 100 synthetic AIs (`28h` false fail + `36h` true fail): asserts `28h` rows revert cleanly in `<100ms`, `36h` rows stay failed, re-run is a no-op.

**Phase 26 Exit Gate:** Heat + AI + 3-choice backward link + 36h Split/Auto-Fail + `v4.2.2` backfill verified.  
**Key Guardrails:** Universal Auto-Fail cutoff is **`36h`** (NOT `24h`); proxy auto-heats excluded from fertility analytics.

---

## Phase 27 — Pregnancy Diagnosis (PD) & 4-Write Atomic Calving Transaction

- **Track:** 06 · **Layer:** Layer 8 · **Depends On:** Phase 26, Phase 20 · **Unlocks:** Phases 28–29, 31, 37, 41–42  
- **Parallelizable With:** None (atomic calving anchors lactation/calf!) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`4.2`](../../prd/04-business-rules-and-validation/4.2-severity-matrix-categories-a-f.md), [`4.4`](../../prd/04-business-rules-and-validation/4.4-canonical-species-biological-constants.md), [`4.5`](../../prd/04-business-rules-and-validation/4.5-purchased-animal-grace-period-grandfathered-records.md), [`5.2`](../../prd/05-operational-modules/5.2-breeding-reproduction-engine.md), [`7.5`](../../prd/07-finance-milk-and-pdf/7.5-canonical-9-auto-creation-financial-triggers.md)  
- **Primary Packages:** `domain/usecase/breeding/`, `presentation/features/breeding/`

**Objective:** Implement PD testing (`60–100d` optimal, `Inconclusive` snooze, negative cancels dry alerts, `Pregnant → Not Pregnant` override routes to PLM!) and the mission-critical **4-Write Atomic Calving `@Transaction`** (calf spawn, **alive-only** lactation increment, `ESTIMATED→REFINED` self-healing DOB, Dystocia/Oxytocin veterinary caution, colostrum/placenta alerts, BYOS photos).

### Steps 157–162

- **Step 157 — Implement `RecordPregnancyTestUseCase.kt`**
  - **Action:** Validate Cat D (linked AI; warn `<60d` or `>100d` post-AI). On `Pregnant`: set `reproductive_status = 'Pregnant'`, compute `expected_calving_date` (override allowed within `250–320d` Cow / `280–350d` Buf), schedule dry-off & close-up evaluation. On `Not Pregnant`: if animal was previously `Pregnant` (PD override), route to **PLM trigger pathway #1** (`5.3`)! Otherwise clear dry alerts & set `Open`. On `Inconclusive`: snooze Alert 5 re-check without clearing pending AI. *(Optional manual Expense link to `Veterinary & Health > Health Treatment` if `cost > 0` — PD is **not** a 10th auto-trigger in `7.5`.)*
  - **Target Path(s):** `domain/usecase/breeding/RecordPregnancyTestUseCase.kt`
  - **Depends On:** Step 087, Step 153
  - **Acceptance Check:** Tests verify `55d` PD warns, `Inconclusive` snoozes PD alert, and `Not Pregnant` on confirmed-pregnant animal returns `TriggerPlmOverride`.

- **Step 158 — Build `PregnancyTestScreen.kt`**
  - **Action:** `<AnimalSelectSheet(PREGNANCY_DIAGNOSIS)>`, linked AI selector displaying `days_post_ai`, Quick mode (Animal, AI, Date, Result), Detailed mode (Vet `<=50`, Cost `>=0`, ECD override w/ species-range validation, Notes `<=300`).
  - **Target Path(s):** `presentation/features/breeding/PregnancyTestScreen.kt`, `presentation/features/breeding/PdViewModel.kt`
  - **Depends On:** Step 134, Step 157
  - **Acceptance Check:** Selecting `Pregnant` auto-fills ECD (`+280d` Cow / `+310d` Buf) in `Roboto Mono` and validates override bounds.

- **Step 159 — Implement `RecordCalvingAtomicUseCase.kt` (Exact 4-Write `@Transaction`)**
  - **Action:** Execute strictly inside **one Room `withTransaction { ... }`** (`5.2`):
    1. Insert `calving_records` (linking `pd_test_id`, `lactation_number`, photos).
    2. Spawn calf in `animals` **only if `calf_status == 'Alive'` AND Add Calf checked** (auto-prefix tag `[MotherName]-C[seq]` if omitted, set `mother_id`, `how_acquired = 'Born'`, `date_of_birth = calving_date`, `dob_source = 'actual'`).
    3. Update mother: `production_stage = 'Recently Calved'` (`7d` → `Milking`), **`lactation_number += 1` ONLY if `calf_status == 'Alive'`**, `total_calvings += 1`, reset `days_in_milk = 0`, clear `Pregnant`/`Dry`, upgrade `Heifer → Adult`, run **`AgeEstimationEngine.refineDobOnFirstCalving()`** (`ESTIMATED → REFINED` per `4.5`!), and exit Close-Up Tracker.
    4. Purge calving/dry alerts, spawn colostrum/follow-up reminders (placenta retained → emergency watch!), and auto-create Expense `Veterinary & Health > Calving Assistance` if `cost > 0`.
    If `calf_status == 'Stillborn'`, emit `RouteToPlmPhase4Stillbirth` flag (NO lactation increment!).
  - **Target Path(s):** `domain/usecase/breeding/RecordCalvingAtomicUseCase.kt`
  - **Depends On:** Step 073, Step 087, Step 088, Step 157
  - **Acceptance Check:** Fault-injection test failing Write #4 rolls back Writes #1, #2, #3 completely (`0` orphan calves, unchanged mother lactation!). Stillborn leaves `lactation_number` unchanged.

- **Step 160 — Build `CalvingRecordScreen.kt` (Quick/Detailed + Dystocia/Oxytocin Caution)**
  - **Action:** `<AnimalSelectSheet(CALVING_REGISTER)>`. *Quick:* Mother, Date, Type (`Normal|Assisted|C-Section`), Calf Gender, Calf Status (`Alive|Stillborn`), Colostrum Fed (warns **`>6h`**; critical risk checkbox if `No`). *Detailed:* Ease `1–5` (`Very Easy`..`Very Difficult`), Calf Weight (`20–45 kg` Cow / `30–50 kg` Buf warning), Placenta Expelled/Retained, **Dystocia / Complications** (live text check flagging non-vet **`Oxytocin`** mention with veterinary caution banner per `5.2`!), Mother Health, Vet Involved, Cost, **up to 5 BYOS photos**, Notes (`<=500`). Support Cat D prompt if no AI/PD exists (`[Create Placeholder AI]` / `[Skip & Continue]`).
  - **Target Path(s):** `presentation/features/breeding/CalvingRecordScreen.kt`, `presentation/features/breeding/CalvingViewModel.kt`
  - **Depends On:** Step 115, Step 134, Step 137, Step 159
  - **Acceptance Check:** Typing `"oxytocin"` with `veterinarian_involved = false` displays non-blocking red/amber veterinary caution notice; photo picker enforces `max 5`.

- **Step 161 — Implement Day +7 `Recently Calved → Milking` Auto-Transition Evaluator**
  - **Action:** Pure helper invoked on Dashboard read & `NightlyAuditWorker` upgrading `Recently Calved` animals `>= 7 days` post-calving to `Milking` (updating `days_in_milk` dynamically from `current_lactation_start_date` — never leaving stale stage!).
  - **Target Path(s):** `domain/usecase/breeding/RecentlyCalvedTransitionUseCase.kt`
  - **Depends On:** Step 087, Step 014
  - **Acceptance Check:** Day 6 stays `Recently Calved`; Day 7 flips `Milking` with `DIM = 7`.

- **Step 162 — Write Breeding Lifecycle Integration Tests (Heat → AI → PD → Calving)**
  - **Action:** In-memory Room end-to-end test walking a Heifer through Heat → AI (double-straw `18h` split) → PD Positive → Dry-off date check → Atomic Calving (verifies `Heifer→Adult`, `lactation 0→1`, calf created, self-healing DOB upgraded, Expense linked, alerts purged).
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/domain/BreedingLifecycleIntegrationTest.kt`
  - **Depends On:** Step 156, Step 159, Step 161
  - **Acceptance Check:** Full lifecycle test passes deterministically across both Cow (`280d`) and Buffalo (`310d`).

**Phase 27 Exit Gate:** PD + 4-write atomic calving + fault-rollback + Dystocia/Oxytocin + full Heifer→Cow lifecycle tests green.  
**Key Guardrails:** Never increment `lactation_number` on Stillbirth; never allow >5 calving photos; always keep all 4 calving writes inside one `@Transaction`.

---

## Phase 28 — Pregnancy Loss & Prolapse Management (`PLM`)

- **Track:** 06 · **Layer:** Layer 8 · **Depends On:** Phase 14, Phase 15, Phase 27 · **Unlocks:** Phases 29, 37, 41–42  
- **Parallelizable With:** None (overrides breeding/dry/close-up!) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`4.4`](../../prd/04-business-rules-and-validation/4.4-canonical-species-biological-constants.md), [`5.3`](../../prd/05-operational-modules/5.3-pregnancy-loss-prolapse-management-plm.md), [`6.2` (Alerts 17–21)](../../prd/06-alerts-and-automation/6.2-canonical-23-alert-taxonomy-zero-id-collisions.md)  
- **Primary Packages:** `domain/usecase/plm/`, `presentation/features/plm/`

**Objective:** Implement the complete `PLM` module covering all **8 loss types** (incl. **Mummification**), all **5 trigger pathways**, the **Uterine Prolapse Full-Screen Red Emergency Gate** (1–4h survival window), and phased atomic `cascade_id` execution (**EED / Mid-Term / Late-Term Dry & Open Trap / Stillbirth Post-Loss Isolation**).

### Steps 163–168

- **Step 163 — Implement `RecordPregnancyLossUseCase.kt` (4-Phase Atomic `cascade_id` `@Transaction`)**
  - **Action:** Assign shared `cascade_id = pushId()` across every side effect inside one Room `@Transaction` (`5.3`):
    - **Phase 1 (EED: Cow `0–90d` / Buf `0–100d`):** mark AI `Negative`/`Lost`; `Pregnant → Open` (keeps `Milking`); VWP lock `<60 DIM`.
    - **Phase 2 (Mid-Term: Cow `91–200d` / Buf `101–220d`):** purge ghost alerts (`Calving Expected`, `Dry 1–3`, `PD Due`, `Close-Up`); set `earliest_rebreed_date` (`+45d` Cow / `+60d` Buf); flag `brucellosis_test_ordered` warning + Alert 18.
    - **Phase 3 (Late-Term: Cow `201–260d` / Buf `221–280d`):** **Dry & Open Economic Trap** — if `Dry`, **block** return to `Milking`, set `economic_flag = 'Dry_And_Open'`, show Orange Culling Advisory; **Heifer Clause** (never upgrade `Heifer → Adult` or increment `lactation_number`); spawn 48h secondary illness cluster watch (Milk Fever, Ketosis, Metritis).
    - **Phase 4 (Stillbirth/Transition: `261+d` Cow / `281+d` Buf):** **hard block** `lactation_number` increment; if milking without calf, set `lactation_type = 'Post_Loss'` (isolates curve from herd average) & prompt Days 1–4 `waste_reason = 'colostrum_no_calf'`.
    Farm-wide check: if `>=3` losses in rolling 30d → fire Alert 19 (`Herd Epidemic`, Red). Exits Close-Up Tracker automatically (`5.4`).
  - **Target Path(s):** `domain/usecase/plm/RecordPregnancyLossUseCase.kt`
  - **Depends On:** Step 087, Step 067, Step 080
  - **Acceptance Check:** Tests execute Phases 1–4 across Cow & Buffalo asserting exact `earliest_rebreed_date`, `Dry_And_Open`, `Heifer` preservation, `Post_Loss` tag, and Alert 19 epidemic trigger at 3rd loss in 30d.

- **Step 164 — Build `UterineProlapseEmergencyScreen.kt` (Full-Screen Red Emergency Gate)**
  - **Action:** Mandatory subtype gate whenever prolapse selected (`Vaginal/Cervical` vs **`Uterine Prolapse` — uterus outside body**). Selecting `Uterine` immediately overrides navigation with a **full-screen `#D32F2F` Red Emergency Alert** stating **1–4 hour survival window**, immediate first-aid stabilization reminders (clean damp cloth, do NOT force back forcefully, keep animal calm), one-tap **`tel:1962`** Emergency Vet Helpline dialer + local vet call button, and emergency SMS escalation trigger (`CriticalSmsEscalationPort`), bypassing normal form completion friction (`5.3`).
  - **Target Path(s):** `presentation/features/plm/UterineProlapseEmergencyScreen.kt`
  - **Depends On:** Step 114, Step 121
  - **Acceptance Check:** Compose test confirms choosing `Uterine` opens full-screen red gate immediately with `1962` action and non-blocking post-stabilization record save.

- **Step 165 — Build `PlmDeclarationScreen.kt` (9-Section Form + All 8 Loss Types)**
  - **Action:** Support all **8 loss types** (*Early Embryonic Death, Early Abortion, Mid-Term Abortion, Late-Term Abortion/Prolapse, Stillbirth, Premature Live Birth, Therapeutic Termination, **Mummification***). Include 9 sections (`5.3`): Animal & Trigger source, Loss Type & Subtype, Date/Time & Gestational Age (`Auto_Calculated|Manually_Entered|Vet_Estimated`), Detection Method, **Twin Survival toggle**, Retained Placenta (`Yes|No|Unknown|Not_Applicable` → schedules **Alert 17** at `loss_time + 18h` **non-dismissible!**), Brucellosis Zoonotic Screening & Quarantine flag (Mid/Late-Term **>50% RP/Brucellosis banner**!), Safe Carcass/Fetus Disposal + Govt Reporting check, Vet/Notes/Photos.
  - **Target Path(s):** `presentation/features/plm/PlmDeclarationScreen.kt`, `presentation/features/plm/PlmViewModel.kt`
  - **Depends On:** Step 163, Step 164, Step 134
  - **Acceptance Check:** Selecting `Mummification` documents suppressed heat & links `ECD+7d` red alert rule; selecting `Retained Placenta = Yes` schedules `loss_time + 18h` alert.

- **Step 166 — Wire All 5 PLM Trigger Pathways**
  - **Action:** Connect triggers from: (1) PD Override (`Pregnant → Not Pregnant`), (2) Health Module severe repro condition (`Abortion`/`Pregnancy Prolapse`), (3) Heat Return while PD `Positive` (suspected abortion modal instead of silent fail), (4) Manual Farmer Declaration, (5) Natural Service failure (`heat >= 18d` Cow / `>=20d` Buf).
  - **Target Path(s):** `domain/usecase/plm/PlmTriggerRouter.kt`
  - **Depends On:** Step 151, Step 157, Step 165
  - **Acceptance Check:** Trigger-pathway tests prove all 5 pathways pre-populate `PlmDeclarationScreen` with originating `ai_record_id` / `health_id`.

- **Step 167 — Build `BrucellosisWarningBanner.kt` & Post-Loss Curve Isolation Check**
  - **Action:** Render prominent zoonotic PPE warning banner on Mid/Late-term loss (avoid bare-hand contact with aborted material, test herd, notify vet) + quarantine tag toggle (`animals.quarantine_flag = true`). Expose `isExcludedFromHerdAverage(animal)` filter for `lactation_type == 'Post_Loss'` consumed by Milk curves (Phase 31) and Reports (Phase 42).
  - **Target Path(s):** `presentation/features/plm/BrucellosisWarningBanner.kt`, `domain/rules/PostLossAnalyticsFilter.kt`
  - **Depends On:** Step 163
  - **Acceptance Check:** Test confirms `Post_Loss` lactation records are excluded from herd mean lactation curve while remaining visible in individual animal tab.

- **Step 168 — Author PLM Atomic Rollback & Epidemic Tests**
  - **Action:** Verify `cascade_id` links every generated record/purge, throwing mid-cascade leaves `animals` unchanged, and `retained_placenta_resolved_date` clears Alert 17 cleanly.
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/domain/PlmModuleTest.kt`
  - **Depends On:** Step 163, Step 166, Step 167
  - **Acceptance Check:** 100% pass across all 8 loss types and 5 trigger pathways.

**Phase 28 Exit Gate:** Complete PLM module, Uterine Prolapse red gate, 4-phase atomic `cascade_id`, and Brucellosis/Post-Loss rules tested.  
**Key Guardrails:** NEVER auto-increment `lactation_number` or upgrade Heifer on Stillbirth/Late-Term loss; Alert 17 (`Retained Placenta 18h`) is strictly non-dismissible.

---

## Phase 29 — Close-Up Transition Period Tracker (Module `105` / `105.3` — V11.10)

- **Track:** 06 · **Layer:** Layer 8 · **Depends On:** Phase 14, Phase 27, Phase 28 · **Unlocks:** Phases 37, 41–42  
- **Parallelizable With:** Phase 30 · **Effort Band:** 1.0 dev day  
- **PRD Specs:** [`5.4`](../../prd/05-operational-modules/5.4-close-up-transition-period-tracker-module-105-105-3.md), [`6.2` (Alerts 22–23)](../../prd/06-alerts-and-automation/6.2-canonical-23-alert-taxonomy-zero-id-collisions.md), [`9.2`](../../prd/09-design-system-ux-i18n/9.2-typography-spacing-ergonomics-motion.md)  
- **Primary Packages:** `presentation/features/transition/`, `domain/usecase/transition/`

**Objective:** Implement the authoritative **V11.10 exception-based Close-Up Tracker** ("no news is good news") — **zero extra log tables** (writes strictly `animals.transition_diet_started_at` and `health_records.is_close_up_anomaly`!), Day −26 feed procurement, Day −21 **80dp Slide-to-Confirm `85%` gate**, Day −20..0 horizontal passive carousel (`160×140.dp`), 3-second anomaly modal, and Day −1 Empty Trough trap.

### Steps 169–174

- **Step 169 — Implement `CloseUpUseCases.kt` (Alert 22/23 Actions + No-Pause Rule)**
  - **Action:** Drive `CloseUpStateMachine`: compute active close-up cohort from `expected_calving_date - today <= 26d` (active Pregnant/Dry animals only). Implement `acknowledgeProcurement(inStock: Boolean)`, `confirmRationSwitch(animalId)` (writes `animals.transition_diet_started_at = nowUtc`), and `reportCloseUpAnomaly(animalId, tag, notes)` (writes `health_records` with `is_close_up_anomaly = true`). Reject manual pause; exit exclusively via Calving or PLM.
  - **Target Path(s):** `domain/usecase/transition/CloseUpUseCases.kt`
  - **Depends On:** Step 080, Step 087
  - **Acceptance Check:** Unit test confirms zero new DB tables created and manual pause throws `UnsupportedOperationException`/returns failure verdict.

- **Step 170 — Build `SlideToConfirm80.kt` (`80.dp` Track, `85%` Threshold, Heavy Double-Haptic)**
  - **Action:** Custom gloved-hand Compose drag track (`height = 80.dp`, thumb `>=72.dp`, high-contrast `#FF6D00`/`#2E7D32` progress fill). Release **`< 85%`** smoothly snaps thumb back to `0%` (respects `reducedMotion`). Reaching **`>= 85%`** triggers `HapticsController.heavyConfirm()` (double pulse), locks visually, and fires `onConfirmed()`. Include accessible tap-and-hold alternative action label for TalkBack users (`9.2`).
  - **Target Path(s):** `presentation/features/transition/SlideToConfirm80.kt`
  - **Depends On:** Step 029, Step 121
  - **Acceptance Check:** Compose touch test dragging to `80%` snaps back (`confirmed = false`); dragging to `86%` fires `confirmed = true` and heavy haptic.

- **Step 171 — Build Day −26 Procurement Banner & Day −21 Ration Switch Overlay**
  - **Action:** Day −26 Yellow Alert 22 banner (*Buy transition feed & anionic salts*) with `[Log Feed Purchase]` (deep-links Finance Expense `Feed & Fodder > Supplements`) and `[Already in stock]`. Day −21 Mandatory Alert 23 dimmed profile overlay hosting `SlideToConfirm80` until `transition_diet_started_at != null`.
  - **Target Path(s):** `presentation/features/transition/CloseUpGates.kt`
  - **Depends On:** Step 169, Step 170
  - **Acceptance Check:** Tapping `[Log Feed Purchase]` navigates to Finance Add pre-selected to `Expense > Feed & Fodder`; sliding `>=85%` removes dimmed gate permanently.

- **Step 172 — Build `CloseUpCarousel.kt` (`160×140.dp` Cards — Reusable on Dashboard)**
  - **Action:** Horizontal `LazyRow` displaying `160×140.dp` animal cards color-coded by countdown: **Blue** safe (Day −20..−6), **Orange** imminent (Day −5..−1), **Red** critical (Day 0 / overdue / anomaly flagged). Single primary action button **`[⚠️ Report Issue]`** per card.
  - **Target Path(s):** `presentation/features/transition/CloseUpCarousel.kt`
  - **Depends On:** Step 169, Step 121
  - **Acceptance Check:** Card dimensions measure `160×140.dp`; Day −3 renders Orange, Day 0 renders Red, Day −12 renders Blue.

- **Step 173 — Build 3-Second Anomaly Sheet & Day −1 "Empty Trough" Intake Trap**
  - **Action:** Rapid bottom sheet offering 4 one-tap tags (`Off Feed / Barely Eating`, `Severe Udder Swelling`, `Foul Discharge`, `Downer Cow` → surfaces `1962` vet CTA!) saving `health_records.is_close_up_anomaly = true`. Include optional intake check (`Empty Trough / 100% Eaten`): on **Day −1 or Day 0**, trigger confirmation prompt explaining appetite normally drops 24h pre-calving (`5.4`).
  - **Target Path(s):** `presentation/features/transition/CloseUpAnomalySheet.kt`
  - **Depends On:** Step 169, Step 121
  - **Acceptance Check:** Submitting anomaly writes `is_close_up_anomaly = true` in `<50ms`; choosing `"Empty Trough"` at `Day −1` pops confirmation dialog while `Day −10` does not.

- **Step 174 — Wire `CloseUpTrackerScreen.kt` & V11.10 Tests**
  - **Action:** Assemble dedicated `/transition` screen combining pending gates + active carousel + anomaly history list (derived solely from `health_records WHERE is_close_up_anomaly = 1`). Test end-to-end Day −26 → Day −21 → Day −1 → Calving exit.
  - **Target Path(s):** `presentation/features/transition/CloseUpTrackerScreen.kt`, `presentation/features/transition/CloseUpViewModel.kt`, `app/src/test/java/com/dairysathi/app/domain/CloseUpFlowTest.kt`
  - **Depends On:** Step 171, Step 172, Step 173
  - **Acceptance Check:** Test confirms zero extra daily-log rows written; calving exits animal cleanly from carousel.

**Phase 29 Exit Gate:** V11.10 Close-Up tracker, `80.dp` slide gate, carousel, anomaly sheet, and Day −1 trap verified.  
**Key Guardrails:** Do NOT re-introduce superseded V11.5 daily close-up survey table (`3.4` footnote); keep TalkBack accessibility action alongside drag gesture.

---

## Phase 30 — Health, Vaccination, Deworming, Dehorning, Culling & Offline EVP

- **Track:** 06 · **Layer:** Layer 9 · **Depends On:** Phase 12, Phase 13, Phase 15, Phase 20, Phase 23, Phase 25 · **Unlocks:** Phases 31, 35, 37, 41–42  
- **Parallelizable With:** Phase 29 · **Effort Band:** 2.0 dev days  
- **PRD Specs:** [`1.5` (ADR-08)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`4.4`](../../prd/04-business-rules-and-validation/4.4-canonical-species-biological-constants.md), [`5.5`](../../prd/05-operational-modules/5.5-health-vaccination-deworming-dehorning-evp.md), [`7.5`](../../prd/07-finance-milk-and-pdf/7.5-canonical-9-auto-creation-financial-triggers.md)  
- **Primary Packages:** `domain/usecase/health/`, `presentation/features/health/`, `res/raw/evp_protocols.json`

**Objective:** Build the complete Health suite: **13 vaccines** (HS pre-monsoon May 15, PPR Buffalo-only, Brucellosis `<8 mo`, 500-row batch `<2s`, 5 permanent dismissal reasons), **Deworming** (active **milk withdrawal warning + mandatory audit-logged override**), **Dehorning** (cow calves only, pain mgmt, self-admin training check, +7d follow-up), **Health Episodes** (18 conditions, antibiotic withdrawal lookup, `1962` helpline, 10 photos, Severe/Critical 24h), **Culling/"Three Strikes"/Cost of Open Days**, and bundled **Offline EVP Database** (`evp_protocols.json`, Mastitis & Diarrhea protocols, ICAR rates, hard exclusions, non-dismissible disclaimer).

### Steps 175–180

- **Step 175 — Build Vaccination Module (13 Vaccines, HS May 15, Batch 500 & 5 Dismissal Reasons)**
  - **Action:** Enforce species rules (`PPR` Buffalo-only; `Brucellosis` Heifers `<8 mo` once; `FMD 180d`; `HS` auto-aligned **May 15th** pre-monsoon / `365d`; `BQ/Rabies/IBR/TB/Mastitis/Anthrax/LSD 365d`; `Theileriosis` 1-time `3m+`; `Other`). Routes: `SUBCUTANEOUS|INTRAMUSCULAR|INTRANASAL`. Implement 500-record **Batch Herd Entry** (`<2s` tx), `<7d` duplicate hard-block, `<14d` or `>2 yrs` repeat warning. Encode **5 permanent dismissal reasons** distinguishing medical/vet-exempt (zero penalty on 30% Health Score!) vs `Too Expensive` (penalizes!). Auto-create Expense `Veterinary & Health > Vaccination`.
  - **Target Path(s):** `domain/usecase/health/RecordVaccinationUseCase.kt`, `presentation/features/health/VaccinationScreen.kt`, `presentation/features/health/BatchVaccinationSheet.kt`
  - **Depends On:** Step 087, Step 088, Step 134
  - **Acceptance Check:** Batch saving 500 rows completes `<2s`; assigning `PPR` to a Cow hits Cat A hard block; `Vet-Exempt` dismissal keeps Vacc Score `100%` while `Too Expensive` lowers it.

- **Step 176 — Build Deworming Module & Milk Withdrawal Safety Override (`ADR-08`)**
  - **Action:** Support `Albendazole (4d / 96h)`, `Ivermectin (28d)`, `Fenbendazole (6d / 144h)`, `Levamisole (2d / 48h)`, `Oxfendazole`, `Other`; methods `Oral|Injectable|Topical|Drench|Bolus`; auto-schedules (`0–3m = 30d`, `3–6m = 30d`, Weaner `6–12m = 60d`, Adult `90–120d` default `60d`). Compute `milk_withdrawal_until` and expose **`ActiveWithdrawalChecker`** consumed by Milk Recording (Phase 31) displaying **Warning + mandatory Override checkbox & reason** (audit-logged). Auto-create Expense `Veterinary & Health > Deworming`.
  - **Target Path(s):** `domain/usecase/health/RecordDewormingUseCase.kt`, `domain/usecase/health/ActiveWithdrawalChecker.kt`, `presentation/features/health/DewormingScreen.kt`
  - **Depends On:** Step 087, Step 088, Step 134
  - **Acceptance Check:** `Ivermectin` sets `+28d` withdrawal; `ActiveWithdrawalChecker` blocks silent deletion of any record inside active withdrawal window (`5.5`).

- **Step 177 — Build Dehorning Module (Cow Calves Only, Pain Mgmt & `+7d` Follow-Up)**
  - **Action:** Hard-block Buffalo calves (`Cat A`). Color-code calf age: **`6–12 wks (42–84d)` green optimal** (`Hot Iron`/`Chemical Paste`), **`13–16 wks` yellow warning**, **`>16 wks / >150d` red overdue** (`Surgical` risk). Require Pain Management checkboxes (`Local anesthetic (lidocaine block)`, `Systemic analgesic (paracetamol/NSAID)`, `No pain management` → warning). Require training confirmation checkbox when `performed_by == 'Farmer'`. Support up to **5 BYOS photos**, duplicate hard-block, optional `+7d` healing follow-up alert, Notes (`<=300`), and auto Expense `Veterinary & Health > Dehorning`.
  - **Target Path(s):** `domain/usecase/health/RecordDehorningUseCase.kt`, `presentation/features/health/DehorningScreen.kt`
  - **Depends On:** Step 087, Step 115, Step 134
  - **Acceptance Check:** Attempting dehorning on Buffalo calf or duplicate Cow calf returns Cat A/E hard block; self-admin blocks save without training confirmation checked.

- **Step 178 — Build Health Episodes Register (18 Conditions, Med Classes, `1962` Helpline & Score UI)**
  - **Action:** All **18 conditions** (`5.5`, `3.3` §10: *Mastitis, Diarrhea, Fever, Ketosis, Milk Fever, Metritis, Foot Rot, Eye Infection, Respiratory, Bloat, Colic, Anemia, Injury, Skin Problems, Heat Stress, Abortion, Pregnancy Prolapse, Other* — plus `Dystocia` calving flag), `body_temperature_f` (`101–103°F` Cow / `100–102.5°F` Buf), severity (`Mild|Moderate|Severe|Critical` → surfaces toll-free **`1962` Emergency Vet Helpline** CTA immediately on `Severe/Critical`!), treatment type (`EVP|Veterinary|Combined|Monitoring Only`), `medication_given` mapped against `medicine_withdrawal_rules` (`Oxytetracycline`, `Penicillin`, `Ceftriaxone`, `Meloxicam`, `Paracetamol` — tracked strictly for withdrawal, **never prescribed by AI**!), outcome, up to **10 BYOS photos**, notes (`<=500`), active-withdrawal delete lock, auto Expense `Veterinary & Health > Health Treatment`. Show `0–100` **4-part Health Score** (`30/25/25/20`) gauge card.
  - **Target Path(s):** `domain/usecase/health/RecordHealthEpisodeUseCase.kt`, `presentation/features/health/HealthEpisodesScreen.kt`, `presentation/features/health/HealthScoreCard.kt`
  - **Depends On:** Step 077, Step 087, Step 115, Step 134
  - **Acceptance Check:** Logging `Severe` untreated episode displays `1962` dial action; `Oxytetracycline` populates withdrawal date from lookup table; deletion blocked while withdrawal active.

- **Step 179 — Build Culling & Barren Animals Module ("Three Strikes" + Open Days Drain)**
  - **Action:** Compute nightly/on-read `breeding_summary_snapshot` & `culling_candidates` (`Barren|Low Milk|Chronic Illness|Aggressive`). Auto-flag **"Three Strikes"**: `>=3` failed AIs (Red) / `2` failed (Orange), `>150d` Cow / `>180d` Buf open (Red `>730d`, Orange `120–365d`), Heifer `>3 yrs`. Display **Cost of Open Days ("Drain" Metric)** = `(Days Open − 60) × dailyFeedCost [₹150]` + Sale Value Estimator. Implement **"Last Chance" Vet Exam** (*Cystic Ovaries* → reset, *Permanent Damage* → Barren, *Nutritional* → supplement) and **`Mark for Sale`** (sets `status = 'For Sale'`, draft sale income, **suppresses future vaccination reminders** per `5.5`).
  - **Target Path(s):** `domain/usecase/health/CullingEvaluationUseCase.kt`, `presentation/features/health/CullingScreen.kt`
  - **Depends On:** Step 077, Step 087, Step 088
  - **Acceptance Check:** Animal w/ `3` failed AIs & `180d` open displays `₹18,000` drain at `₹150/d`; `Mark for Sale` suppresses future Alert 6 vaccination reminders.

- **Step 180 — Bundle Offline EVP Database (`evp_protocols.json`) & Clinical Triage UI**
  - **Action:** Ship read-only trilingual `res/raw/evp_protocols.json` (`~500 KB` max, cached in `evp_protocols_cache`, `30-day SWR` TTL) featuring: (1) **Non-dismissible medical liability disclaimer** (*"Traditional remedy — effectiveness varies. Consult vet if condition worsens or doesn't improve in 24–48 hours."*), (2) **Mastitis EVP protocol** (*100g fresh Aloe vera gel + 50g turmeric/haldi + 2 tbsp lime juice/nimbu + 50ml mustard oil/sarson ka tel, 2×/day × 5d*, clear stop/escalate triggers: fever, swelling >48h, milk drop >50%), (3) **Diarrhea EVP protocol** (*Poppy seeds + Bel fruit*), (4) **ICAR-cited success rates** (`Mastitis 92.09%`, `Diarrhea 97.41%`, `Fever/Pyrexia 97.79%`), (5) **Triage bands** (Mild → EVP first; Moderate → EVP + vet monitor; Severe/Critical → immediate vet / `1962`), and (6) **Hard exclusions list** (*FMD, Anthrax, Brucellosis, TB, surgery, fever >104°F, severe bleeding, inability to stand, convulsions, acute bloat*). Note minor alt-source dose variance transparently in source-notes metadata without fabricating prescription doses.
  - **Target Path(s):** `app/src/main/res/raw/evp_protocols.json`, `presentation/features/health/EvpLibraryScreen.kt`
  - **Depends On:** Step 058, Step 121
  - **Acceptance Check:** Screen renders 100% offline; disclaimer has no dismiss button; searching `"FMD"` or `"Anthrax"` displays red **Vet Only — Excluded from EVP** shield + `1962` button.

**Phase 30 Exit Gate:** All 5 Health sub-modules + Culling + Offline EVP library green; `ActiveWithdrawalChecker` ready for Milk Recording.  
**Key Guardrails:** Never invent per-vaccine `ml`/`mg/kg` dosages beyond spec (`5–10 ml` placeholder excluded — leave optional manual field!); never let EVP hide `1962` escalation on hard-excluded diseases; disclaimer is non-dismissible.
