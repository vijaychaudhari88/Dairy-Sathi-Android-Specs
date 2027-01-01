# Track 08 — 23-Alert Engine, WorkManager Automation & Zero-Cost AI / RAG / BYOK (Phases 36–40 · Steps 211–240)

> **Master Plan:** [Implementation Plan Index](README.md) · **Previous:** [← Track 07](track-07-phases-31-35-milk-finance-ins-extended.md) · **Next:** [Track 09: Dashboard, 20 Reports, 18 Settings, i18n/A11y & Tests →](track-09-phases-41-45-settings-i18n-qa-perf.md)  
> **Architecture Layers (`2.4`):** Layers 13–14 · **Specs Covered:** `6.1`–`6.4`, `8.1`–`8.4`, `12.1` (channels/badges)  
> **Exit Milestone:** Zero-stored-derived-fields Alert Engine covering ALL **23 unique Alert IDs (`1–23`)** + 3-Phase Dry Period FSM, complete **WorkManager** background suite (`02:00`, `02–04:00`, `03:00`, `15m`, `Sync`, `BYOS`, `Backup`, `15d NameBank`), **Firebase AI Logic + App Check** (dynamic AI Studio limits, `15 RPM` safety limiter) + 4-Tier Coroutines Channel queue + **97% Kotlin token crush** + Local RAG + Semantic Cache + 4-pillar offline pack + **3-step PII anonymization** + `"View What AI Sees"` + blocklist + 2-yr liability log + **Biometric BYOK vault** + optional **LiteRT-LM Gemma 3** + **AI Chat UI**.

---

## Phase 36 — Universal Alert Engine Core, Notification Channels & Alerts UI

- **Track:** 08 · **Layer:** Layer 13 · **Depends On:** Phase 10, Phase 11, Phase 15, Phase 22 · **Unlocks:** Phase 37  
- **Parallelizable With:** Phase 39 · **Effort Band:** 1.0 dev day  
- **PRD Specs:** [`6.1`](../../prd/06-alerts-and-automation/6.1-universal-alert-design-rules.md), [`3.3` §13](../../prd/03-database-schema/3.3-core-entity-tables-21-baseline-tables.md), [`9.4`](../../prd/09-design-system-ux-i18n/9.4-ux-state-machines-sync-indicators-toasts-empty-state.md), [`12.1`](../../prd/12-android-nfrs-qa-and-release/12.1-android-app-lifecycle-shortcuts-ota-update-strategy.md)  
- **Primary Packages:** `domain/alerts/`, `presentation/features/alerts/`, `core/notifications/`

**Objective:** Build the client-side computed Alert Engine (**zero stored derived fields**, saving **46,500 Firestore writes/mo** vs V11.0!), traffic-light escalation, universal dismiss-with-reason (except **Alert 15** & **Alert 17**!), Boomerang snooze, 1-yr `dismissed_alerts_archive`, Android Notification Channels, native `NotificationCompat.setNumber()` (`99+`), and Alerts screens.

### Steps 211–216

- **Step 211 — Implement `AlertComputedProjection.kt` (Zero Stored Derived Fields)**
  - **Action:** Define immutable domain view `ComputedAlert` wrapping persisted `AlertEntity` + dynamically calculated on read via `DualTimestampProvider`: `daysOverdue`, `daysUntilDue`, `isOverdue`, `priorityColor` (`Yellow` upcoming 1–7d/lead | `Orange` due today/warning | `Red` overdue/critical — using Amber `#D97706`, no pure yellow!), and localized `statusText`. Verify zero mutations hit Firestore just because a day rolled over!
  - **Target Path(s):** `domain/alerts/AlertComputedProjection.kt`, `domain/alerts/TrafficLightCalculator.kt`
  - **Depends On:** Step 014, Step 037
  - **Acceptance Check:** Changing mocked clock forward `+1 day` recomputes `daysOverdue = 1` & `priorityColor = Red` with **0** Room/Firestore writes.

- **Step 212 — Implement `DismissAndSnoozeAlertUseCase.kt` (1-Yr Archive & Non-Dismissible Guard)**
  - **Action:** Enforce `6.1` & `ADR-08`: **Alert 15 (`Insurance Premium Due`)** is snoozable only (**non-dismissible**); **Alert 17 (`Retained Placenta 18h`)** is **non-dismissible** emergency alert. All others dismiss with **mandatory reason (`<=200` chars)** inserting into `dismissed_alerts_archive` (`retention_until = +1 yr`). Support Boomerang snooze (`1d / 3d / 7d`, clears automatically on `snooze_until` expiry) and **`10 s` Undo** restoration.
  - **Target Path(s):** `domain/alerts/DismissAndSnoozeAlertUseCase.kt`
  - **Depends On:** Step 089, Step 014
  - **Acceptance Check:** Tests verify Alert 15 rejects dismiss (allows snooze), Alert 17 rejects both dismiss and snooze, and Alert 6 dismisses with reason + archives `+365d`.

- **Step 213 — Build `NotificationChannelsManager.kt` & `BadgeCountManager.kt`**
  - **Action:** Create 3 Android Notification Channels (API 26+): `emergency_red` (`IMPORTANCE_HIGH`, vibration/sound for Alerts 3/14/17/19/23 & Uterine Prolapse), `action_orange` (`IMPORTANCE_DEFAULT`), `info_yellow` (`IMPORTANCE_LOW`), plus `ai_offpeak` (`06:00 AM` deferred AI delivery). Compute active badge count (`dismissed == 0 && snoozed == 0`), cap display at **`"99+"`**, update TopAppBar bell & launcher badge via `NotificationManager` / native `NotificationCompat.Builder.setNumber()` (replaces abandoned `ShortcutBadger`), and clear dot on app focus (`6.1`).
  - **Target Path(s):** `core/notifications/NotificationChannelsManager.kt`, `core/notifications/BadgeCountManager.kt`
  - **Depends On:** Step 009, Step 058
  - **Acceptance Check:** Unit test asserts `105` un-dismissed alerts format badge `"99+"` and `10` snoozed alerts are excluded from count.

- **Step 214 — Build `AlertsScreen.kt` (`/alerts`, `/alerts/all`) & Dismissed Archive Tab**
  - **Action:** Segmented tabs: `Active`, `Snoozed`, `Dismissed Archive (1-yr)`. Filter chips by Category (`Breeding`, `Health`, `Status`, `Insurance`, `PLM`, `Transition`) & Priority (`Red`, `Orange`, `Yellow`). Inline action CTAs deep-link straight to the target form (e.g., `Record PD`, `Pay Premium`, `Report Issue`, `tel:1962`). Mandatory reason dialog on dismiss + **`10 s` Undo snackbar** (`9.4`). Empty State #6 (*"Your farm is all caught up!"*) & #7 (*No Dismissed Alerts*).
  - **Target Path(s):** `presentation/features/alerts/AlertsScreen.kt`, `presentation/features/alerts/DismissAlertDialog.kt`, `presentation/features/alerts/AlertsViewModel.kt`
  - **Depends On:** Step 123, Step 124, Step 211, Step 212
  - **Acceptance Check:** Alert 15 hides `Dismiss` button (shows `Snooze`); Alert 17 hides both & shows `tel:1962` + `Mark RP Resolved`.

- **Step 215 — Implement Alert Deduplication & Reconciliation Helper**
  - **Action:** Idempotent `upsertComputedAlert(farmerId, alertType, animalId, relatedRecordId, dueDate)` preventing duplicate rows when evaluators run repeatedly (`15-min` poll / nightly audit / record save). Preserves farmer's existing `dismissed`/`snoozed`/`phase_1_dismissed` state unless source record date changed.
  - **Target Path(s):** `domain/alerts/AlertReconciler.kt`
  - **Depends On:** Step 058, Step 211
  - **Acceptance Check:** Running reconciler 5 times consecutively yields exact `1` alert row per `(alert_type, animal_id, related_record_id)`.

- **Step 216 — Write Core Alert Engine Unit Tests**
  - **Action:** Verify zero stored derived fields, non-dismissible locks on 15 & 17, 1-yr archive retention, Undo recovery, and `99+` badge cap.
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/domain/AlertCoreTest.kt`
  - **Depends On:** Step 211, Step 212, Step 213, Step 215
  - **Acceptance Check:** 100% pass rate.

**Phase 36 Exit Gate:** Alert core projection, dismiss/snooze, Notification Channels, `99+` badge, and Alerts UI green.  
**Key Guardrails:** Never persist `days_overdue`/`is_overdue`/`priority_color`; Alert 15 = snooze-only, Alert 17 = non-dismissible.

---

## Phase 37 — All 23 Unique Alert Evaluators (`1–23`) & 3-Phase Dry Period FSM

- **Track:** 08 · **Layer:** Layer 13 · **Depends On:** Phase 14, Phase 26–30, Phase 34, Phase 36 · **Unlocks:** Phases 38, 41  
- **Parallelizable With:** Phase 39 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`1.5` (ADR-05)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`6.2`](../../prd/06-alerts-and-automation/6.2-canonical-23-alert-taxonomy-zero-id-collisions.md), [`6.3`](../../prd/06-alerts-and-automation/6.3-3-phase-dry-period-alert-state-machine-alert-12.md)  
- **Primary Packages:** `domain/alerts/evaluators/`

**Objective:** Implement deterministic evaluators for **ALL 23 collision-free Alert IDs (`1–23`)** matching `6.2` verbatim — Baseline `1–14`, Insurance `15–16`, PLM `17–21`, Transition `22–23` — plus the complete **3-Phase Dry Period Alert State Machine (Alert 12)**.

### Steps 217–222

- **Step 217 — Implement Breeding Evaluators (Alerts `1–5` & `13`)**
  - **Action:**
    - **1 (`Heat Expected`):** `last_heat + 18–24d` Cow / `20–24d` Buf (`Yellow → Orange`).
    - **2 (`Calving Expected`):** `ECD − 7d` (`Yellow → Red` on due date).
    - **3 (`Calving Overdue`):** `today > ECD` (persistent `Red`; flags **mummification check** at **`ECD + 7d`** per `5.3`).
    - **4 (`Breeding Pending`):** Open `>120d` post-calving (`Orange`).
    - **5 (`PD Due`):** `ai_date + 75d` w/ no PD (`Yellow @75d → Orange @80d → Red @85+d`).
    - **13 (`Post-Calving Breeding Pending`):** `90d` post-calving without heat/AI (`Yellow → Orange`).
    Skip `Deceased`/`Sold`/`Transferred` animals automatically ("anti-ghost alert").
  - **Target Path(s):** `domain/alerts/evaluators/BreedingAlertEvaluator.kt`
  - **Depends On:** Step 067, Step 215
  - **Acceptance Check:** Tests verify `ECD + 7d` adds mummification note, PD flips `Yellow@75 → Orange@80 → Red@85`, and Deceased emits `0` alerts.

- **Step 218 — Implement Health & Status Evaluators (Alerts `6–11` & `14`)**
  - **Action:**
    - **6 (`Vaccination Due/Overdue`):** `next_due_date` (`FMD 180d`, `HS May 15` / `365d`, others `365d`; suppresses `For Sale` animals per `5.5`).
    - **7 (`Deworming Due/Overdue`):** `next_due_date` (`30d` calf / `60–120d` adult).
    - **8 (`Dehorning Due/Overdue`):** **Cow calves `28d–150d`** (stops at 5 mo; **excluded for Buffalo**).
    - **9 (`Health Issue Follow-up`):** `follow_up_date` reached (`Orange`).
    - **10 (`Barren Status Warning`):** `>120d` open or `>=3` failed AIs (`Orange`; Type 8 `365d` / Type 9 `730d` report flags).
    - **11 (`Cull Age Approaching`):** age/productivity threshold (`Yellow`).
    - **14 (`Severe Health Untreated`):** `Severe/Critical` health record untreated `>=24h` (`Red`, surfaces `1962`).
  - **Target Path(s):** `domain/alerts/evaluators/HealthAndStatusAlertEvaluator.kt`
  - **Depends On:** Step 067, Step 179, Step 215
  - **Acceptance Check:** Buffalo calf emits `0` Alert 8; Cow calf at `151d` stops emitting active window alert; untreated `Severe` at `25h` fires Alert 14 Red.

- **Step 219 — Implement Alert 12 (`3-Phase Dry Period`) Evaluator & Toast Integration**
  - **Action:** Connect `DryPeriodStateMachine` (Phase 14) with `user_preferences.dry_period_alert_mode` (`smart` default / `always_active` / `passive_only`), Cow `ECD − 75d` / Buf `ECD − 90d`. Execute Phase 1 (`Day −17..−16` Yellow, snooze `3d`, `phase_1_dismissed = true`), Phase 2 (`Day −15..−1`: Smart mode shows **passive blue dot** if dismissed vs active Orange `15–11` daily / `10–6` alt-day / `5–1` stopped), Phase 3 (`Day 0`: auto `Milking → Dry`, `is_milking = false`, **5-second Green Toast** *"now dry"*, auto-dismiss Day +1 midnight). Handle early-dry (`>100d` red welfare warn) and extended-milking (`+7/14/21d`, flag `>30d`).
  - **Target Path(s):** `domain/alerts/evaluators/DryPeriodAlertEvaluator.kt`
  - **Depends On:** Step 079, Step 215, Step 061
  - **Acceptance Check:** Test confirms `Smart Mode` with `phase_1_dismissed = true` emits `0` dashboard alerts & `0` badge count, showing profile dot only.

- **Step 220 — Implement Insurance Evaluators (Alerts `15–16`)**
  - **Action:**
    - **15 (`Insurance Premium Due` — NON-DISMISSIBLE, snooze-only):** `Recurring` policies using `insurance_premium_lead_days` (`45d` Y, `15d` O, `0d+` R).
    - **16 (`Policy Expiring Soon`):** `Active|Claim_Filed` using `insurance_expiry_lead_days` (`45d` Y, `15d` O, `1–7d` R; auto-sets status `Expired` after `policy_end_date` while retaining claim visibility).
  - **Target Path(s):** `domain/alerts/evaluators/InsuranceAlertEvaluator.kt`
  - **Depends On:** Step 089, Step 215
  - **Acceptance Check:** One-time policy emits `0` Alert 15; recurring policy at `15d` flips Orange and blocks dismissal.

- **Step 221 — Implement PLM (`17–21`) & Transition (`22–23`) Evaluators**
  - **Action:**
    - **17 (`Retained Placenta` — NON-DISMISSIBLE Red):** `loss_time + 18h` if `retained_placenta == 'Yes'` and `resolved_date == null`.
    - **18 (`Herd Disease Screening`):** Brucellosis test recommended post Mid/Late-term loss (`Orange`).
    - **19 (`Herd Epidemic` Red):** **`3+` pregnancy losses in rolling `30d`** farm-wide.
    - **20 (`Re-Breeding Window` Yellow):** `earliest_rebreed_date` (`+45d` Cow / `+60d` Buf).
    - **21 (`Repeat Breeder` Orange):** `>=3` consecutive AI failures or lifetime losses.
    - **22 (`Close-Up Feed Procurement` Yellow):** `ECD − 26d`.
    - **23 (`Close-Up Ration Switch Gate` Orange → Red):** `ECD − 21d` until `transition_diet_started_at != null`.
  - **Target Path(s):** `domain/alerts/evaluators/PlmAndTransitionAlertEvaluator.kt`
  - **Depends On:** Step 080, Step 163, Step 215
  - **Acceptance Check:** Unique ID registry check confirms exact `23` distinct IDs (`1..23`, zero collisions!).

- **Step 222 — Implement `AlertEvaluationOrchestrator.kt` & 23-Alert Golden Matrix Test**
  - **Action:** Run all 23 evaluators cleanly inside one read-phase pass returning delta changes to `AlertReconciler` + emitting critical alerts to `NotificationChannelsManager` and `CriticalSmsEscalationPort` (when offline & emergency). Write golden JUnit matrix exercising every single ID `1..23`.
  - **Target Path(s):** `domain/alerts/AlertEvaluationOrchestrator.kt`, `app/src/test/java/com/dairysathi/app/domain/All23AlertsMatrixTest.kt`
  - **Depends On:** Step 217, Step 218, Step 219, Step 220, Step 221
  - **Acceptance Check:** Test suite asserts exact ID set `{1..23}` triggered cleanly with zero collisions and zero false ghost alerts on `Deceased`/`Sold`.

**Phase 37 Exit Gate:** All 23 unique alerts + Alert 12 3-phase Dry Period FSM pass golden matrix.  
**Key Guardrails:** Zero ID collision (`ADR-05`: `15–16` = Insurance, `17–21` = PLM, `22–23` = Transition); never skip Alert 17 even if farm notifications muted (show inside app header).

---

## Phase 38 — Nightly & Periodic Android WorkManager Suite

- **Track:** 08 · **Layer:** Layer 13 · **Depends On:** Phase 02, Phase 19, Phase 20, Phase 25, Phase 35, Phase 37 · **Unlocks:** Phases 39, 43, 46–47  
- **Parallelizable With:** Phase 39 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`4.1`](../../prd/04-business-rules-and-validation/4.1-4-layer-validation-architecture.md), [`6.4`](../../prd/06-alerts-and-automation/6.4-nightly-background-automation-android-workmanager.md), [`3.7`](../../prd/03-database-schema/3.7-search-query-cache-eviction-targets.md), [`4.6`](../../prd/04-business-rules-and-validation/4.6-lifecycle-retention-soft-delete-archiving.md), [`7.3`](../../prd/07-finance-milk-and-pdf/7.3-no-wallet-financial-core-dynamic-categories-v12-0-fi.md), [`10.4`](../../prd/10-security-sync-and-backup/10.4-zero-cost-firebase-optimization-byos-v3-5-0-media-va.md)  
- **Primary Packages:** `data/worker/`

**Objective:** Schedule and harden every `@HiltWorker` `CoroutineWorker` for autonomous offline/online upkeep matching `6.4` — `02:00 AM` Nightly Audit, `02:00–04:00 AM` Archive + Off-Peak AI Drain (`06:00 AM` notify), `03:00 AM` Cache/LRU/FTS5 cleanup, `15-min` Alert Poll (+ SMS fallback), `SyncWorker`, `ByosMediaWorker`, `AutoBackupWorker`, and `15d` Name-Bank refresh — resilient to Doze mode and device reboot.

### Steps 223–228

- **Step 223 — Implement `NightlyAuditWorker.kt` (`02:00 AM` Local Time)**
  - **Action:** Scan full farm for: orphaned records, negative weights, future DOBs, status mismatches (incl. Day +7 `Recently Calved → Milking` & Day 7/30 Conflict Courtroom lifecycle), expired `form_drafts` (`>7d`), local **"Other – Specify" `>10×` (or bimonthly `>5`) category promotion**, Feed Inventory nightly **"Daily Burn"** deduction from active Ration Profiles (`5.7`), Day-30 soft-delete purge (`deletion_metadata`), 1-yr `dismissed_alerts_archive` purge, and `breeding_summary_snapshot` refresh. Log every finding + safe auto-fix flag into **`data_integrity_log`** and queue unresolved items in **`incomplete_records_queue`**.
  - **Target Path(s):** `data/worker/NightlyAuditWorker.kt`
  - **Depends On:** Step 058, Step 071, Step 112, Step 161, Step 194, Step 205
  - **Acceptance Check:** `WorkManagerTest` runs worker synchronously against seeded anomaly DB, verifies findings written to `data_integrity_log`, stale drafts deleted, and `>10×` custom category promoted.

- **Step 224 — Implement `ArchiveAndAiWorker.kt` (`02:00–04:00 AM` + `06:00 AM` Notify)**
  - **Action:** Move operational records **`>2 years` old** into cold archive (`archived_*` / `ArchivedRecordEntity`) in Firestore-safe batches of **`500`** (`4.6`), logging to `archive_activity_log`. Drain `deferred_requests` off-peak AI queue (when online + within quota — uses Phase 39 `DeferredAiRunner` interface!) and schedule **`06:00 AM` local notification** summarizing completed answers so farmers aren't woken at 3 AM (`6.4`).
  - **Target Path(s):** `data/worker/ArchiveAndAiWorker.kt`
  - **Depends On:** Step 071, Step 058, Step 213
  - **Acceptance Check:** Test with `1,200` `>2 yr` rows chunks into batches `[500, 500, 200]` and notification fires only at `06:00` window.

- **Step 225 — Implement `CacheCleanupWorker.kt` (`03:00 AM` + Launch `>24h` Fallback)**
  - **Action:** Delete expired `query_cache` rows + run LRU trim (`>50 MB → <40 MB` per `3.7`), delete expired AI caches (`evp_protocols_cache` 30d SWR, `breeding_insights_cache` 14d, `animal_analysis_cache` 72h, `financial_insights_cache` 7d/30d, cap `~50 MB`), trim app-private WebP media cache (`>500 MB → <400 MB` per `10.4`), and call `FtsIndexRebuilder.rebuildIfStale(>24h)`. Also trigger safely on app launch if `last_cache_cleanup > 24h` (handles phones powered off overnight!).
  - **Target Path(s):** `data/worker/CacheCleanupWorker.kt`
  - **Depends On:** Step 053, Step 059, Step 092, Step 058
  - **Acceptance Check:** Test confirms expired caches deleted, media LRU trimmed, and `app_metadata.last_cache_cleanup` updated.

- **Step 226 — Implement `AlertPollWorker.kt` (`15-min` Interval + Critical SMS Fallback)**
  - **Action:** Run `AlertEvaluationOrchestrator` every **`15 min`** (WorkManager minimum periodic interval — replaces paid FCM push server per `1.4` & `6.4`), update launcher badge (`99+`), fire Notification Channels honoring quiet hours (except Emergency Red), and invoke `CriticalSmsEscalationPort` if critical emergency alert triggers offline.
  - **Target Path(s):** `data/worker/AlertPollWorker.kt`
  - **Depends On:** Step 114, Step 213, Step 222
  - **Acceptance Check:** `WorkManagerTest` validates idempotent alert polling and zero duplicate notifications across consecutive ticks.

- **Step 227 — Implement `SyncWorker.kt`, `ByosMediaWorker.kt`, `AutoBackupWorker.kt` & `NameBankRefreshWorker.kt`**
  - **Action:** Wire remaining constraint-aware Hilt workers: `SyncWorker` (wraps `SyncExecutor`, honors battery `<20%` & `NetworkType.CONNECTED`), `ByosMediaWorker` (drains `media_sync_queue`, `UNMETERED` when `wifiOnly = true`), `AutoBackupWorker` (daily `02:00 AM` Layer 2 SAF + Layer 4 Drive encrypted backup honoring configurable `1/3/7/14/30d`), and `NameBankRefreshWorker` (checks every `15 days` @ `02:00 AM` online).
  - **Target Path(s):** `data/worker/BackgroundSyncWorkers.kt`
  - **Depends On:** Step 113, Step 115, Step 117, Step 118, Step 145
  - **Acceptance Check:** Constraints inspect accurately (`ByosMediaWorker` requires `UNMETERED` when `wifiOnly=true`; `SyncWorker` skips under `requiresBatteryNotLow`).

- **Step 228 — Build `WorkScheduler.kt` (Exact Initial Delays, `KEEP` Policy & Boot Receiver)**
  - **Action:** Centralize `ExistingPeriodicWorkPolicy.KEEP` scheduling computed against IST local target hours (`02:00`, `02:30`, `03:00`, `06:00`), exponential backoff policy, and ensure scheduling is idempotent inside `DairySathiApp.onCreate()` and post-reboot. Expose instant `"Run Now"` triggers for Data Health / Settings.
  - **Target Path(s):** `data/worker/WorkScheduler.kt`, `app/src/test/java/com/dairysathi/app/data/WorkSchedulerTest.kt`
  - **Depends On:** Step 223, Step 224, Step 225, Step 226, Step 227
  - **Acceptance Check:** Unit test checks IST initial-delay calculation for `23:00 → 02:00` (`3h`) and `04:00 → 02:00` (`22h`); duplicate `scheduleAll()` keeps existing work without resetting timers.

**Phase 38 Exit Gate:** All 8 WorkManager jobs compiled, Hilt-injected, constraint-verified, and idempotent.  
**Key Guardrails:** Never use paid FCM push server; never kill device battery with tight `<15m` polling; handle overnight powered-off phones via `>24h` launch fallback.

---

## Phase 39 — Zero-Cost Gemini AI Core, 4-Tier Queue, 97% Token Crush & Local RAG

- **Track:** 08 · **Layer:** Layer 14 · **Depends On:** Phase 02, Phase 10, Phase 15, Phase 32, Phase 38 · **Unlocks:** Phase 40  
- **Parallelizable With:** Phases 36–38 (until integration) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`1.2`](../../prd/01-product-and-adrs/1.2-core-value-propositions.md), [`1.5` (ADR-09)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`8.1`](../../prd/08-ai-voice-and-safety/8.1-free-tier-reality-quota-guardrails.md), [`8.2`](../../prd/08-ai-voice-and-safety/8.2-4-tier-priority-queue-fair-share-scheduler.md), [`8.3`](../../prd/08-ai-voice-and-safety/8.3-context-pre-processing-97-token-reduction-rag.md)  
- **Primary Packages:** `data/remote/gemini/`, `domain/ai/`, `res/raw/offline_knowledge_pack.json`

**Objective:** Implement the free-tier-resilient AI brain (**Firebase AI Logic + App Check**, dynamic per-project AI Studio limits with conservative `15 RPM` safety limiter, `$0.00` billing protection!), **Coroutines Channel 4-Tier Priority Queue** (`T1` **`20%` Remote Config headroom** reserved!), **97% Kotlin Token Crush** (`200`-token header, `8,000`-token prompt guard, `10 animals/batch` `5s` gap), **Local Pending RAG** (`SyncQueueDao`), **Semantic Cache (`>0.92` cosine + SWR TTLs)**, **4-Pillar Offline Fallback (`2–3 MB` pack)**, and optional **Backup Free REST Adapters** (Groq/Cerebras/OpenRouter).

### Steps 229–234

- **Step 229 — Implement `AiPriorityQueue.kt` (`T1` 20% Headroom + Fair-Share Scheduler)**
  - **Action:** Build Coroutines Channel scheduler honoring service hours (`07:00–19:00 IST`) via **Remote Config percentage caps** (`8.2` — no hardcoded global `1,500 RPD` pool on Spark!) and **exact 4 tiers**:
    - **T1 Critical Health** (emergency/prolapse/toxicity): **`0 s` wait**, preempts local queue, **`20%` reserved headroom**, never locally throttled.
    - **T2 High** (EVP/breeding/anomalies): `<=30 s` SLA, shared **`80%`** dynamic pool (T2–T4).
    - **T3 Medium** (anonymized finance/reports): `<=2 min` SLA, fair-share throttle `>20 req/day/farmer`.
    - **T4 Low** (calf names/how-to/chat): `<=5 min` SLA, deferrable to `deferred_requests` (`02:00–04:00 AM`, notify `06:00 AM`).
    Enforce token-bucket **`15 RPM`** limiter + `5 scans/day/farmer` OCR cap under central key (`8.1`). Emit wait UX states (`<10s` spinner, `10–60s` countdown, `>60s` queue pos + Cancel + Defer).
  - **Target Path(s):** `data/remote/gemini/AiPriorityQueue.kt`, `domain/ai/AiQuotaTracker.kt`
  - **Depends On:** Step 058, Step 011
  - **Acceptance Check:** Test confirms `T1` preempts local queued `T3`/`T4`, hitting the Remote Config dynamic `80%` T2–T4 UX cap preserves remaining `20%` headroom exclusively for `T1`, and `16th` call in same minute waits. *(Per-device UX caps reset `midnight IST` locally; AI Studio resets `midnight PT`.)*

- **Step 230 — Implement `KotlinContextCompressor.kt` (97% Token Crush) & `LocalPendingRag.kt`**
  - **Action:** Enforce **Kotlin-Before-LLM** (`8.3` — zero `AI_MATH_ERROR`!): aggregate herd totals, averages, and anomaly tags in pure Kotlin SQL/math BEFORE prompt assembly. Cap header block **`<= 200 tokens`**, hard prompt guard **`<= 8,000 tokens`**, batch analyzer **`<= 10 animals/batch`** with **`5 s` gap**. Inject **unsynced Room mutations** via `SyncQueueDao.getPendingForRag()` so AI never gives stale answers about animals just updated offline!
  - **Target Path(s):** `domain/ai/KotlinContextCompressor.kt`, `domain/ai/LocalPendingRag.kt`
  - **Depends On:** Step 058, Step 078
  - **Acceptance Check:** 50-animal JSON raw (`~18,000` tokens) compresses to `<= 550` tokens (`~97%` reduction); pending offline `HealthRecord` appears in RAG snippet immediately.

- **Step 231 — Implement `AiSemanticCache.kt` (`>0.92` Cosine + Entity SWR TTLs)**
  - **Action:** Implement lightweight offline token-vector TF-IDF/character-trigram cosine similarity matcher (**`> 0.92`** returns cached answer, `0` API calls!). Enforce exact table TTLs (`8.3`): `evp_protocols_cache` `30d SWR`, Calf names `30d`, `breeding_insights_cache` `14d`, `animal_analysis_cache` `72h`, `financial_insights_cache` `7d weekly / 30d monthly`, total AI cache cap `~50 MB` (`CacheCleanupWorker` trims `03:00 AM`).
  - **Target Path(s):** `domain/ai/AiSemanticCache.kt`
  - **Depends On:** Step 058, Step 017
  - **Acceptance Check:** Near-identical Gujarati/English query scoring `0.94` returns cached response with `cache_hit = true` in `ai_telemetry_logs` (`0` network calls).

- **Step 232 — Implement `GeminiClient.kt` & Wire `GeminiSlipOcrProvider.kt` (Phase 32 Slot)**
  - **Action:** Wrap **Firebase AI Logic** (`com.google.firebase:firebase-ai:18.3.0` + **App Check Play Integrity**, replacing deprecated `com.google.ai.client.generativeai`) defaulting to **`gemini-3.5-flash-lite`** (high-volume) / **`gemini-3.8-flash`** (Vision/complex) — never hardcoding an unrestricted central API key inside APK (`$0.00` billing protection `8.1`) — plus farmer's own decrypted BYOK key passed in-memory only when unlocked. Implement `SlipOcrProvider` from Phase 32 returning field values + confidence scores (`>=95%`/`80–95%`/`<80%`). Record every call in `ai_telemetry_logs` (`UUIDv7`, tokens in/out, latency ms, provider, tier, `date_ist`).
  - **Target Path(s):** `data/remote/gemini/GeminiClient.kt`, `data/remote/gemini/GeminiSlipOcrProvider.kt`
  - **Depends On:** Step 188, Step 229, Step 230, Step 231
  - **Acceptance Check:** APK binary scan confirms **zero** hardcoded `AIza` keys; OCR parser handles `429` cleanly returning `QuotaExceeded` fallback.

- **Step 233 — Implement Backup Free REST Adapters (Groq, Cerebras, OpenRouter `:free`)**
  - **Action:** Define clean `AiCompletionProvider` interface with optional Retrofit adapters (`8.1` benchmarked Dec 2026 fallbacks: Groq `30 RPM / 1,000 RPD / 8K TPM / 200K TPD`, Cerebras free *trial* `5 RPM / 30K uncached TPM`, OpenRouter `:free` `20 RPM / 50 RPD` `<$10` or `1,000 RPD` `>=$10` credit), disabled by default unless configured via Remote/Settings flag so zero unused network noise ships.
  - **Target Path(s):** `data/remote/gemini/BackupFreeAiAdapters.kt`
  - **Depends On:** Step 012, Step 232
  - **Acceptance Check:** MockWebServer test validates provider failover from primary → fallback adapter returning unified `AiResponse`.

- **Step 234 — Bundle 4-Pillar `offline_knowledge_pack` (`2–3 MB` Offline Fallback Suite)**
  - **Action:** Build deterministic offline assistant engine (`8.1`): (1) **20–30 Static Trilingual FAQs** (`gu`/`hi`/`en`), (2) **4 Deterministic Calculators** (Gestation/Dry-Off, Ration `400g/L`, Schaeffer's Weight, Milk Sold-First), (3) **Local EVP Search** (reuses `evp_protocols.json`), (4) **20-condition Kotlin decision tree** (`70–80%` triage baseline) + **Offline Queue + `"Remind Me When Online"`** WorkManager notification! Keep bundled pack `<= 3 MB`.
  - **Target Path(s):** `app/src/main/res/raw/offline_knowledge_pack.json`, `domain/ai/OfflineFallbackAssistant.kt`
  - **Depends On:** Step 074, Step 077, Step 180
  - **Acceptance Check:** Airplane-mode test serves FAQ, all 4 calculators, EVP search, and queues unanswered prompt for online reminder; asset size `<= 3 MB`.

**Phase 39 Exit Gate:** 4-tier queue (`T1` `20%` Remote Config headroom), 97% token crush, Local RAG, Semantic Cache (`>0.92`), Gemini client (0 hardcoded keys), and 4-pillar offline fallback green.  
**Key Guardrails:** Never hardcode unrestricted central `AIza...` keys in APK; never let AI bypass `T1` reservation or perform arithmetic.

---

## Phase 40 — Privacy Anonymization, Liability Log, Biometric BYOK, LiteRT-LM Gemma 3 & AI Chat UI

- **Track:** 08 · **Layer:** Layer 14 · **Depends On:** Phase 04, Phase 16, Phase 18, Phase 21, Phase 22, Phase 39 · **Unlocks:** Phases 43, 45  
- **Parallelizable With:** None (completes AI vertical) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`8.1`](../../prd/08-ai-voice-and-safety/8.1-free-tier-reality-quota-guardrails.md), [`8.4`](../../prd/08-ai-voice-and-safety/8.4-native-multilingual-privacy-anonymization-medical-li.md), [`10.5`](../../prd/10-security-sync-and-backup/10.5-india-dpdp-act-gdpr-compliance.md)  
- **Primary Packages:** `domain/ai/safety/`, `data/remote/gemini/byok/`, `data/local/edge/`, `presentation/features/ai/`

**Objective:** Close the AI vertical with **native `gu`/`hi`/`en` prompts**, **3-step Financial PII Anonymization + `"View What AI Sees"` preview**, **Pre-Flight Safety Blocklist**, **2-yr Medical Liability Log**, **Opt-in Biometric BYOK Vault** (live `400/403/429` probe + `100 req/d` & `500K tok/d` circuit breaker), optional **LiteRT-LM Gemma 3 1B-IT / Gemma 3n (`~500–980 MB` INT4 Wi-Fi download)**, and the full **AI Sathi Chat UI**.

### Steps 235–240

- **Step 235 — Implement 3-Step Financial PII Anonymizer & Pre-Flight Safety Blocklist**
  - **Action:** Per `8.4`: (1) strip vendor names → tokens, animal names/tags → `"Animal A"`, strip IDs/notes/photos, truncate dates → `Month/Year`; (2) **Anti-Fingerprinting Rounding**: sums **`> ₹10,000`** rounded to nearest **`₹100`**; (3) compress payload to **`150–250` tokens/query** (gated by `farmers.financial_ai_consent == true`). Implement **Pre-Flight Regex Blocklist** stopping prompts containing **`"Prescription"`**, **`"Dosage for Schedule H drugs"`**, or **`"Cancer treatment"`** (plus GU/HI equivalents!) BEFORE calling Gemini, returning safe vet-referral message (`1962`).
  - **Target Path(s):** `domain/ai/safety/FinancialPiiAnonymizer.kt`, `domain/ai/safety/AiSafetyBlocklist.kt`
  - **Depends On:** Step 107, Step 230
  - **Acceptance Check:** Tests assert `"₹14,760"` → `"₹14,800"`, `"Ganga / GJ-101"` stripped, payload `<=250` tokens, and `"Prescription for mastitis"` blocked before network call.

- **Step 236 — Implement 2-Yr Medical Liability Logger & Native `gu`/`hi`/`en` Prompt Builder**
  - **Action:** Prompt Gemini directly in active `AppLanguage` (`gu`/`hi`/`en`, zero Translate API cost!), optional bilingual toggle, injecting instruction prohibiting fabricated numbers or vet replacement. Every health/EVP AI response persists `(prompt, response, disclaimer, timestamp_utc, retention_until = +2 yrs)` into **`ai_liability_logs`** (`8.4`). Support `"Report translation issue"` saving row to `translation_feedback`.
  - **Target Path(s):** `domain/ai/safety/AiPromptBuilder.kt`, `domain/ai/safety/AiLiabilityLogger.kt`
  - **Depends On:** Step 058, Step 063, Step 235
  - **Acceptance Check:** Unit test confirms every health AI reply logs full disclaimer & `+730d` retention; non-health calf-name prompt skips liability table.

- **Step 237 — Implement Opt-In BYOK Manager, Live Probe (`400/403/429`) & Circuit Breaker**
  - **Action:** Wire `BiometricByokVault` (Phase 04) with **Live Validation Probe** (`POST .../gemini-3.5-flash-lite:generateContent` with **`x-goog-api-key` HTTP header — never URL `?key=...`**, plus OkHttp header redaction, body `{"contents":[{"parts":[{"text":"OK"}]}]}` per `8.1`), mapping exact HTTP errors: **`400`** (Invalid key), **`403`** (Restricted/billing disabled), **`429`** (Quota → `CircuitBreakerError`). Enforce daily client-side UX breaker from `ai_telemetry_logs` (`date_ist`): **`100 req / 24h` OR `500,000 tokens / day`** soft-stop falling back to Offline Assistant!
  - **Target Path(s):** `data/remote/gemini/byok/ByokManager.kt`, `data/remote/gemini/byok/ByokCircuitBreaker.kt`
  - **Depends On:** Step 022, Step 058, Step 232
  - **Acceptance Check:** MockWebServer tests verify `400`, `403`, `429` messages and assert the request URL contains **no `key=` query param**; telemetry sum `100` reqs or `500,001` tokens trips circuit breaker until `00:00 IST`.

- **Step 238 — Implement Optional On-Device Edge AI Adapter (LiteRT-LM + Gemma 3 / 3n)**
  - **Action:** Behind opt-in Settings toggle (`default OFF`, hidden/disabled on `<4 GB` RAM or API `<28` budget phones — never bloats base `<15 MB` APK!). Use **`com.google.ai.edge.litertlm:litertlm-android`** *(version pinned via `libs.versions.toml` when Phase 40 opt-in lands; model URL + SHA-256 fetched from Remote Config)* with GPU/NPU delegation and lazy **Wi-Fi** download of **Gemma 3 1B-IT** (`~500–980 MB` INT4 `.litertlm`) or **Gemma 3n E2B/E4B** with SHA-256 verification and free-space guard, offloading 60–80% of Tier 3/4 chat queries completely offline (`8.1`).
  - **Target Path(s):** `data/local/edge/LocalGemmaEngine.kt`
  - **Depends On:** Step 106, Step 232
  - **Acceptance Check:** RAM check cleanly reports `UnsupportedDevice` on 3 GB emulator without crashing; metered cell network blocks download unless overridden.

- **Step 239 — Build `"View What AI Sees"` Privacy Comparison Sheet**
  - **Action:** Side-by-side preview UI (`8.4`) comparing a real sample local record (e.g., `"Ganga · GJ-101 · ₹14,760 · Vendor Ramesh"`) directly against the exact anonymized JSON payload sent to Gemini (`"Animal A · Month/Year · ₹14,800 · Vendor_1"`), paired with revocable `financial_ai_consent` toggle (`10.5`).
  - **Target Path(s):** `presentation/features/ai/ViewWhatAiSeesSheet.kt`
  - **Depends On:** Step 235, Step 121
  - **Acceptance Check:** Sheet renders zero raw PII on right-hand anonymized column and toggling consent off disables T3 financial queries immediately.

- **Step 240 — Build `AiChatScreen.kt` (Verified Math Isolation, Chips, Voice/TTS, Offline Modal)**
  - **Action:** Implement `/ai/chat`: route-scoped **Chat Suggestion Chips** (e.g., `/animals/GJ-101` suggests lactation/health prompts), distinct monospace card isolating **`[v] EXACT SYSTEM CALCULATION`** from generative prose (`8.4`), persistent non-dismissible vet disclaimer on health/EVP bubbles, **`VoiceListeningSheet`** mic + **`TtsSpeakerService`** audio readback, wait-SLA progress bar (`<10s`/`10–60s`/`>60s` + Defer/Cancel), `"Report translation issue"` feedback button, and seamless **Offline Assistant Modal** (`EmptyState #3` + 4-pillar pack!).
  - **Target Path(s):** `presentation/features/ai/AiChatScreen.kt`, `presentation/features/ai/AiChatViewModel.kt`, `app/src/test/java/com/dairysathi/app/domain/AiSafetyTest.kt`
  - **Depends On:** Step 096, Step 125, Step 234, Step 236, Step 237, Step 239
  - **Acceptance Check:** Compose test confirms health response renders persistent disclaimer, `[v] EXACT SYSTEM CALCULATION` renders in `Roboto Mono`, and offline mic locks gracefully.

**Phase 40 Exit Gate:** Full zero-cost AI vertical verified — PII anonymization, `"View What AI Sees"`, blocklist, 2-yr liability log, Biometric BYOK breaker, LiteRT-LM Gemma 3 option, and AI Chat UI.  
**Key Guardrails:** Never include Gemma weights inside base APK (`<15 MB` limit); never allow AI to skip safety blocklist or drop medical disclaimer.
