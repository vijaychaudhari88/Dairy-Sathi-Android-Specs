# Track 05 — UI Primitives, Navigation Shell, Onboarding & Animal Master (Phases 21–25 · Steps 121–150)

> **Master Plan:** [Implementation Plan Index](README.md) · **Previous:** [← Track 04](track-04-phases-16-20-services-auth-sync-backup.md) · **Next:** [Track 06: Breeding, PLM, Close-Up & Health/EVP →](track-06-phases-26-30-breeding-plm-closeup-health.md)  
> **Architecture Layers (`2.4`):** Layers 4 (UI), 5 & 7 · **Specs Covered:** `5.1`, `9.2`, `9.3`, `9.4`, `10.1`, `12.1` (shortcuts)  
> **Exit Milestone:** Gloved-hand Compose component library, triadic `MainScaffold` + 10-group drawer + 12-tile Quick Actions overlay + 47+ type-safe routes + `shortcuts.xml`, `<AnimalSelectSheet />` with live QR/Voice & 10 presets, 6-screen onboarding/auth/PIN UI, and full Animal Master & Lifecycle module.

---

## Phase 21 — Core Gloved-Hand Compose UI Primitives & Feedback Components

- **Track:** 05 · **Layer:** Layer 5 · **Depends On:** Phase 05, Phase 16 · **Unlocks:** Phases 22–24, 33, 40  
- **Parallelizable With:** None (shared UI kit) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`9.2`](../../prd/09-design-system-ux-i18n/9.2-typography-spacing-ergonomics-motion.md), [`9.3`](../../prd/09-design-system-ux-i18n/9.3-application-shell-action-separation-animalselect.md), [`9.4`](../../prd/09-design-system-ux-i18n/9.4-ux-state-machines-sync-indicators-toasts-empty-state.md), [`7.3`](../../prd/07-finance-milk-and-pdf/7.3-no-wallet-financial-core-dynamic-categories-v12-0-fi.md), [`8.4`](../../prd/08-ai-voice-and-safety/8.4-native-multilingual-privacy-anonymization-medical-li.md)  
- **Primary Packages:** `presentation/components/`

**Objective:** Build reusable, WCAG AAA, `60dp`/`72dp` gloved-hand Compose primitives so every feature screen stays consistent, accessible, fast (60 fps), and Night-Vision compliant (zero shadows!).

### Steps 121–126

- **Step 121 — Build `GlovedButtons.kt`, `StageChips.kt` & `FilterChipAccessible.kt`**
  - **Action:** Create `DairyPrimaryButton` (`#FF6D00` Safety Orange / `#FF3333` Night, `minHeight = 60.dp`, critical variant `72.dp`, `0.96f` press scale, `10ms` haptic, single-line ellipsis-safe at `150%` font scale with `gujaratiBuffer()`), `DairySecondaryButton`, `DairyDangerButton`, `BioStatusChip` (Healthy/Heat/Pregnant/Dry/Sick colors from `9.1`), and `RemovableFilterChip` whose `semantics` announce both label **and** removal action (`"Remove filter Species Cow"` per `9.2`). Add `2.dp` focus outline modifier on every focusable control.
  - **Target Path(s):** `presentation/components/GlovedButtons.kt`, `presentation/components/Chips.kt`
  - **Depends On:** Step 030
  - **Acceptance Check:** Compose UI test asserts minimum `60.dp` height, `16.dp` spacing buffer helper, and accessible removal semantics string.

- **Step 122 — Build `CalculatorKeypad.kt` (Custom Arithmetic Keypad)**
  - **Action:** Build numeric keypad suppressing the native soft keyboard when Amount/Liters fields focus (`7.3`): digits `0–9`, decimal `.` (max 2 places), operators `+ − × ÷`, live evaluated preview (`Roboto Mono`, `"--"` if malformed — never `NaN`!), `Clear`/`Backspace`, and `Done` (`60.dp` key height, `10ms` tap haptic, safe for gloved wet thumbs).
  - **Target Path(s):** `presentation/components/CalculatorKeypad.kt`, `presentation/components/KeypadEvaluator.kt`
  - **Depends On:** Step 015, Step 121
  - **Acceptance Check:** Evaluator unit test verifies `"120+30*2"` evaluates safely, `"12++"` returns error without crash, and divide-by-zero returns `"--"`.

- **Step 123 — Build `ShimmerSkeletons.kt`, `DairyToastHost.kt` & `PullToRefreshWrapper.kt`**
  - **Action:** Implement border-first `SkeletonCard` (`1.5s` infinite shimmer honoring `reducedMotion`; bridges `<500ms` Room reads, fallback spinner `>500ms` per `9.4`). Build `DairyToastHost` layered above bottom nav & below modals with exact durations: **`3s`** standard success, **`4s`** milk summary, **`10s`** alert-dismiss/delete Undo (`8–10s` spec), persistent educational tip. Set Compose `LiveRegionMode.Assertive` (`alert` role) for errors/warnings and `LiveRegionMode.Polite` (`status` role) for confirmations (`9.2`). Wrap Material 3 `PullToRefreshBox` triggering at **`>80.dp`**, `10ms` haptic snap, `1–3s` online / `<200ms` offline.
  - **Target Path(s):** `presentation/components/ShimmerSkeletons.kt`, `presentation/components/DairyToastHost.kt`, `presentation/components/PullToRefreshWrapper.kt`
  - **Depends On:** Step 029, Step 030
  - **Acceptance Check:** Compose test confirms error toast uses `LiveRegionMode.Assertive` and Undo toast stays visible `10_000ms` (virtual clock).

- **Step 124 — Build `EmptyStateCatalog.kt` (All 12 Core Contexts)**
  - **Action:** Implement reusable `DairyEmptyState(icon, title, body, primaryAction, secondaryAction)` plus preset factories covering ALL **12 contexts** from `9.4`: (1) Global Search, (2) Filtered List (shows active chips + `Clear All Filters`), (3) AI Offline (triggers Offline Assistant Modal w/ FAQs & calculators), (4) Dashboard New User (`Add First Animal` / `Import data`), (5) All Animals Archived (`View Archived`), (6) No Active Alerts (`"Your farm is all caught up!"`), (7) No Dismissed Alerts, (8) No Activities (`Record First Activity`), (9) Empty Breeding/Health/Finance logs (`[Add First ...]`), (10) Milk Calc `0` calves (`Enter Manually` / `Add Calves`), (11) Pre-Search (`10` recent searches + quick chips), (12) Error / 404 recovery.
  - **Target Path(s):** `presentation/components/EmptyStateCatalog.kt`
  - **Depends On:** Step 121
  - **Acceptance Check:** Preview/test catalog instantiates all 12 contexts with non-empty trilingual strings and `>=60.dp` CTA buttons.

- **Step 125 — Build `VoiceListeningSheet.kt` & `CameraScanModalSheet.kt`**
  - **Action:** Wire UI sheets directly to Phase 16 services: (a) **`VoiceListeningSheet`** (`8.4`): `#FFEBEE` tint (Sunlight) / dark red border (Night), **5-bar live `rmsDb` waveform** (`0.8s` pulse), `60.dp` stop button, live transcript highlighting low-confidence words with **amber underline**, and honest **`OfflineUnavailable` explanatory modal** locking mic while keeping keyboard field active! (b) **`CameraScanModalSheet`**: CameraX `PreviewView` overlay with aiming reticle wired to `QrTagScannerService`, torch toggle, permission-rationale card, and `completion()` haptic on detect.
  - **Target Path(s):** `presentation/components/VoiceListeningSheet.kt`, `presentation/components/CameraScanModalSheet.kt`
  - **Depends On:** Step 093, Step 095, Step 121
  - **Acceptance Check:** Compose test confirms offline state disables mic button cleanly and never blocks adjacent `OutlinedTextField` keyboard typing.

- **Step 126 — Build `CriticalConfirmDialog.kt` & `AutoScrollFormHost.kt`**
  - **Action:** Create `CriticalConfirmDialog` supporting `ActionProtectionPolicy` (`LOW` simple confirm, `MEDIUM` type-to-confirm dialog, `HIGH` password/PIN/OTP + exact typed `"DEATH"` / `"DELETE"` / `tag_number` gate + non-disableable `Auto_` backup indicator). Create `AutoScrollFormHost` automatically scrolling `ScrollState` to the first invalid field on submit (`9.4`) and displaying `ByosPhotoThumb` (local WebP → blurred `1.5 KB` Base64 thumb → `?alt=media` tap reload).
  - **Target Path(s):** `presentation/components/CriticalConfirmDialog.kt`, `presentation/components/AutoScrollFormHost.kt`, `presentation/components/ByosPhotoThumb.kt`
  - **Depends On:** Step 024, Step 092, Step 121
  - **Acceptance Check:** Dialog keeps confirm button disabled until `"DEATH"` matches case-sensitively; `ByosPhotoThumb` renders `1.5 KB` Base64 placeholder offline with zero crash.

**Phase 21 Exit Gate:** Complete component showcase preview & Compose accessibility tests pass for Sunlight + Night Vision modes.  
**Key Guardrails:** Every interactive button `>=60.dp` (`72.dp` critical), `16.dp` separation, zero native keyboard pop on custom calculator keypad fields.

---

## Phase 22 — Triadic Application Shell, Drawer, Quick Actions, Navigation & Shortcuts

- **Track:** 05 · **Layer:** Layer 4 (UI) · **Depends On:** Phase 02, Phase 11, Phase 19, Phase 21 · **Unlocks:** Phases 23–24, 36, 40–41  
- **Parallelizable With:** None (host shell) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`9.2`](../../prd/09-design-system-ux-i18n/9.2-typography-spacing-ergonomics-motion.md), [`9.3`](../../prd/09-design-system-ux-i18n/9.3-application-shell-action-separation-animalselect.md), [`9.4`](../../prd/09-design-system-ux-i18n/9.4-ux-state-machines-sync-indicators-toasts-empty-state.md), [`12.1`](../../prd/12-android-nfrs-qa-and-release/12.1-android-app-lifecycle-shortcuts-ota-update-strategy.md)  
- **Primary Packages:** `presentation/shell/`, `res/xml/shortcuts.xml`

**Objective:** Build the responsive triadic shell (`60.dp` TopAppBar w/ 4 live sync indicators, `56.dp` 5-tab BottomBar, persistent `64/72.dp` Context FAB + `1s` long-press 12-tile Quick Actions Overlay, **10-group Navigation Drawer**), type-safe Kotlin Serialization `NavGraph` (47+ routes + deep links + 404), `WindowSizeClass` tablet adaptation, and 4 static launcher shortcuts.

### Steps 127–132

- **Step 127 — Define Type-Safe `DairyRoutes.kt` (47+ Routes, Deep Links & 404)**
  - **Action:** Declare `@Serializable` Navigation Compose routes matching `9.3` & modules: Core (`Dashboard`, `Settings`, `AiChat`, `GlobalSearch`), Onboarding/Auth (`Onboarding(step)`, `Auth`, `PinUnlock`), Animals (`Animals`, `AnimalAdd`, `AnimalProfile(id)`, `AnimalBreedingHistory(id)`, `AnimalHealthHistory(id)`, `AnimalTransfer`), Ops (`ActivitiesAll`, `Alerts`, `AlertsAll`, `HeatRecords`, `AiRecords`, `BreedingRecordsList`, `PdRecords`, `CalvingRecords`, `PlmLoss(animalId?)`, `UterineProlapseEmergency(animalId)`, `CloseUpTracker`, `Vaccinations`, `Deworming`, `Dehorning`, `HealthEpisodes`, `EvpLibrary`, `Culling`), Milk (`MilkRecord`, `MilkPdfImport`, `IndividualMilk`), Finance (`FinanceAll`, `FinanceIncome`, `FinanceExpenses`, `FinanceCategories`, `FinanceAdd(type)`), Insurance (`InsuranceList`, `InsuranceAdd`, `InsuranceDetail(policyId)`, `ClaimAdd(policyId)`, `ClaimDetail(policyId, claimId)`), Extended (`Inventory`, `Sheds`, `Rations`, `WeightBcs`), Reports (`ReportsCatalog`, `ReportViewer(reportId)`), Settings sub-routes (`QuickActionsSettings`, `DataHealth`, `SyncConflicts`, `BackupSettings`, `ByosSettings`, `AiByokSettings`, `HelpCenter`, `MockDataGenerator`), and `NotFound(path)`. Each feature package registers destinations via `NavGraphBuilder.<feature>Graph(...)`.
  - **Target Path(s):** `presentation/shell/DairyRoutes.kt`, `presentation/shell/DairyNavHost.kt`
  - **Depends On:** Step 010
  - **Acceptance Check:** All 47+ routes serialize/deserialize cleanly with `?animal_id=` and `?source=shortcut` deep-link arguments; unknown URI lands on `NotFound`.

- **Step 128 — Build `TopAppBar60.kt` & 4 Live Header Sync Indicators**
  - **Action:** Implement `60.dp` sticky TopAppBar (`[=] Drawer`, Screen Title, `[🔍] Search`, `[★] Theme/Quick Night toggle`, `[(!) count] Alerts` badge capped `"99+"`). Directly beneath (collapsible), render live `HeaderSyncIndicator` from `SyncExecutor.state`: `AllSynced` (green check), `Syncing(count)` (orange spinner + count), `SyncFailed` (red warning + **`Retry Now`**), `OtherDeviceSyncing` (blue info + **`Refresh Now`**), pending badge (`Green <10 | Amber 10–50 | Red >50`), dismissible Offline banner, Battery `<20%` paused banner, and 2G delay banner (`9.4`).
  - **Target Path(s):** `presentation/shell/TopAppBar60.kt`, `presentation/shell/SyncStatusBanner.kt`
  - **Depends On:** Step 113, Step 121
  - **Acceptance Check:** Compose test verifies all 4 header sync states, badge color cutoffs (`9 → Green`, `10 → Amber`, `51 → Red`), and `"99+"` cap.

- **Step 129 — Build `BottomNav56.kt` & Expanded Navigation Rail (`WindowSizeClass`)**
  - **Action:** Implement fixed `56.dp` 5-tab BottomBar on Compact (`<600dp`): *Home, Animals, Records, Finance, AI Sathi* (adapts cleanly with `10ms` haptic + active state restoration across tabs). On Medium (`600–839dp`) use 2-column content (`24.dp` padding); on Expanded (`>=840dp` tablet/foldable) swap BottomBar to a collapsible **Navigation Rail** + 3-column bento grid (`9.2`).
  - **Target Path(s):** `presentation/shell/BottomNav56.kt`, `presentation/shell/AdaptiveNavContainer.kt`
  - **Depends On:** Step 127, Step 121
  - **Acceptance Check:** Window-size test checks Compact (`360dp`) shows BottomBar, Medium (`720dp`) applies `24dp` pad, Expanded (`960dp`) shows Navigation Rail.

- **Step 130 — Build `ContextFab.kt` & `QuickActionsOverlay.kt` (1s Long-Press 12-Tile Grid)**
  - **Action:** Implement persistent FAB in thumb zone (`64.dp` Normal / `72.dp` Large, `Left`/`Right` configurable via DataStore, context-aware primary action per current route!). **Action Separation (`9.3`):** short tap fires context primary action; **`1.0 s` long-press** (`50ms` haptic) opens **Quick Actions Overlay** (`3×4` mobile / `4×3` tablet grid, **`80.dp+`** tiles, dialog focus trap, Predictive Back / `BackHandler` + Swipe dismiss): *Add Animal, Heat, AI, Vaccination, Deworming, PD, Calving, Milk, Income, Expense, Batch Entry, Ask Sathi*. Honors user custom tile ordering/visibility (enforcing **min 3 visible**).
  - **Target Path(s):** `presentation/shell/ContextFab.kt`, `presentation/shell/QuickActionsOverlay.kt`
  - **Depends On:** Step 061, Step 121
  - **Acceptance Check:** Compose test checks `1000ms` long-press opens 12-tile overlay, tiles measure `>=80.dp`, and Back dismisses overlay with focus restored to FAB.

- **Step 131 — Build `NavigationDrawer10Groups.kt` & `MainScaffold.kt`**
  - **Action:** Implement full **10-group drawer** (`9.3`): (1) Dashboard, (2) Animals, (3) Breeding (`4` items), (4) Health (`4` items), (5) Production & Milk (`2` items), (6) Financial (`2` items), (7) Reports & Analytics (`3` items), (8) Settings (`3` items), (9) Help & Support (`4` items), (10) About & Legal — plus quick links to Insurance, Inventory, Sheds, Rations, and Weight/BCS. Wire `MainScaffold` uniting TopAppBar, Drawer, BottomBar/Rail, Context FAB, ToastHost, and `ClockDriftWarningDialog` (`>1h` drift per `2.5`).
  - **Target Path(s):** `presentation/shell/NavigationDrawer10Groups.kt`, `presentation/shell/MainScaffold.kt`
  - **Depends On:** Step 128, Step 129, Step 130
  - **Acceptance Check:** Drawer lists all 10 groups with accurate item counts; scrolling preserves stack & state across tab switches.

- **Step 132 — Author Static Launcher Shortcuts (`res/xml/shortcuts.xml`) & Deep-Link Router**
  - **Action:** Create exact **4 static shortcuts** (`12.1`): Dashboard (`dairysathi://dashboard?source=shortcut`), Add Animal (`dairysathi://animals/add?source=shortcut`), Record Milk (`dairysathi://milk/record?source=shortcut`), Alerts (`dairysathi://alerts?source=shortcut`). Connect `MainActivity`'s deep-link `StateFlow<Uri?>` to `NavController` (re-routing after PIN unlock / onboarding if locked).
  - **Target Path(s):** `app/src/main/res/xml/shortcuts.xml`, `presentation/shell/DeepLinkHandler.kt`, `MainActivity.kt`
  - **Depends On:** Step 010, Step 127
  - **Acceptance Check:** `adb shell am start -a android.intent.action.VIEW -d "dairysathi://milk/record?source=shortcut"` routes directly to `MilkRecord`.

**Phase 22 Exit Gate:** Full app shell compiles, renders triadic layout + drawer + 12-tile overlay + 4 shortcuts, and honors `WindowSizeClass`.  
**Key Guardrails:** Preserve strict Action Separation (tap = context primary; 1s hold = 12-tile grid); never allow `<3` visible quick-action tiles.

---

## Phase 23 — `<AnimalSelectSheet />`, Draft Auto-Save & Sync Conflict Courtroom UI

- **Track:** 05 · **Layer:** Layer 5 · **Depends On:** Phase 09, Phase 15, Phase 16, Phase 19, Phase 21, Phase 22 · **Unlocks:** Phases 25–26, 30, 33, 43  
- **Parallelizable With:** Phase 24 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`3.4`](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md), [`9.3`](../../prd/09-design-system-ux-i18n/9.3-application-shell-action-separation-animalselect.md), [`9.4`](../../prd/09-design-system-ux-i18n/9.4-ux-state-machines-sync-indicators-toasts-empty-state.md), [`10.3`](../../prd/10-security-sync-and-backup/10.3-adaptive-multi-device-sync-engine.md)  
- **Primary Packages:** `presentation/components/animalselect/`, `presentation/features/settings/conflicts/`

**Objective:** Build the signature reusable **`<AnimalSelectSheet />`** selector shared by all breeding/health/milk/finance/insurance forms (live FTS5, QR, Voice, 10 `AnimalFormPreset` filters, dual-index zero-result recovery, locked pre-selection & 3-way dirty-switch dialog), the `30s` `form_drafts` auto-save hook, and the **Sync Conflict Courtroom Modal**.

### Steps 133–138

- **Step 133 — Define all 10 `AnimalFormPreset` Filter Engines**
  - **Action:** Implement pure filter predicates matching `9.3` (incl. fixed `DEHORNING`): `HEAT_REGISTER` (active female `>=13m`, not pregnant), `ARTIFICIAL_INSEMINATION` (active female `>=13m`, warn `13–14m`), `PREGNANCY_DIAGNOSIS` (active female w/ pending AI), `CALVING_REGISTER` (active pregnant/dry female), `MILK_RECORDING` (active female `>=24m`, milking/recent), `VACCINATION_DEWORMING` (all active), `DEHORNING` (**Cow calves only**, `<=180d`, non-dehorned), `HEALTH_ISSUE` (all active), `PARENTAGE_DAM` (female cows/buffaloes older than child), `EXPENSE_LEDGER` (all active + optional archived).
  - **Target Path(s):** `presentation/components/animalselect/AnimalFormPreset.kt`
  - **Depends On:** Step 067, Step 086
  - **Acceptance Check:** Unit test asserts `DEHORNING` excludes Buffalo calves and `HEAT_REGISTER` excludes males and `<13 mo` calves.

- **Step 134 — Build `<AnimalSelectSheet />` (`ModalBottomSheet` 75% / Tablet Dropdown + `LazyColumn`)**
  - **Action:** Collapsed trigger min `48–60.dp`. Expanded: **75%-height `ModalBottomSheet`** on Compact, anchored dropdown on Expanded tablet. Sticky search bar with **`300ms` debounce cross-script FTS5 search**, live **`QrTagScannerService` `📷`** button (`CameraScanModalSheet`), live **`VoiceRecognitionService` `🎙️`** button (`VoiceListeningSheet` w/ offline lock), keyed **`LazyColumn`** with `derivedStateOf` for 60 fps (`72.dp` animal rows, non-truncated ear tag up to 2 lines, `12.dp` R/O/G alert dot, `80×80` silhouette/photo).
  - **Target Path(s):** `presentation/components/animalselect/AnimalSelectSheet.kt`, `presentation/components/animalselect/AnimalSelectViewModel.kt`
  - **Depends On:** Step 052, Step 125, Step 133
  - **Acceptance Check:** Compose test with 300 seeded animals scrolls at smooth frame pacing and matches `"ગંગા"` to `"Ganga"` within `<350ms` (including `300ms` debounce).

- **Step 135 — Implement Dual-Index Zero-Result Recovery (Case A vs Case B)**
  - **Action:** When preset-filtered query returns 0 rows, run unfiltered FTS5 lookup: **Case A** (match exists outside preset, e.g., searching a `Bull` inside `CALVING_REGISTER` or `Buffalo` in `DEHORNING`) → show amber card explaining why hidden + `[View Profile]` / `[Clear Filter]`; **Case B** (true negative) → show `[+ Quick Add "[Query]"]` opening `<10s` micro-modal saving minimal Quick Animal (`name`, `tag_number`, `species`, `gender`, `age_group`) and auto-selecting it!
  - **Target Path(s):** `presentation/components/animalselect/ZeroResultRecovery.kt`, `presentation/components/animalselect/QuickAddAnimalDialog.kt`
  - **Depends On:** Step 134, Step 086
  - **Acceptance Check:** Test verifies searching a male bull in `HEAT_REGISTER` shows Case A amber card (NOT duplicate-create prompt!), while unknown tag shows Case B Quick Add.

- **Step 136 — Implement Locked Pre-Selection & 3-Way Dirty-Switch Dialog**
  - **Action:** When deep-linked with `?animal_id=...`, display lock icon `🔒 [Change Animal]`. Tapping unlock when form is dirty opens 3-way dialog: **`Save Draft & Switch`**, **`Discard & Switch`**, **`Keep Animal`** (`9.3`).
  - **Target Path(s):** `presentation/components/animalselect/LockedAnimalHeader.kt`
  - **Depends On:** Step 134, Step 086
  - **Acceptance Check:** Compose test verifies tapping `Change Animal` on a dirty form blocks switch until one of the 3 options is chosen.

- **Step 137 — Build `FormDraftAutosaveEffect.kt` (`30s` debounce + `"Resume Draft?"`)**
  - **Action:** Reusable Compose `LaunchedEffect` serializing active form state JSON into `form_drafts` (`${form_preset}:${animal_id}`, `expires_at = +7d`) every **`30 s`** while dirty and on `ON_PAUSE`. On re-open, checks unexpired draft and displays `"Resume Draft?"` (`Resume` / `Discard`). Auto-clears draft on successful save.
  - **Target Path(s):** `presentation/components/FormDraftAutosaveEffect.kt`
  - **Depends On:** Step 086
  - **Acceptance Check:** Test simulates process pause at `31s`, re-opens form, confirms `"Resume Draft?"` restores exact field values, and save clears draft row.

- **Step 138 — Build `ConflictCourtroomModal.kt` (Side-by-Side Diff + Day-7 Freeze Banner)**
  - **Action:** Present unresolved `sync_conflicts_queue` items with side-by-side local vs remote columns (`amber` highlight on conflicting fields, auto-merged preview for notes/photos), `[Keep Mine]` / `[Keep Other Device]` / per-field picker, Day-7 record-frozen urgent badge, and Day-30 auto-resolved history tab (`9.4`, `10.3`).
  - **Target Path(s):** `presentation/features/settings/conflicts/ConflictCourtroomScreen.kt`, `presentation/features/settings/conflicts/ConflictCourtroomViewModel.kt`
  - **Depends On:** Step 112, Step 121
  - **Acceptance Check:** Compose test verifies amber highlight on differing `amount`, unfreezes record after resolution, and writes `audit_log`.

**Phase 23 Exit Gate:** `<AnimalSelectSheet />`, `form_drafts` autosave, and Conflict Courtroom UI verified with Compose tests.  
**Key Guardrails:** Never truncate ear tags; always query unfiltered index on zero results before showing Quick Add (prevents duplicate tags!).

---

## Phase 24 — First-Launch 6-Screen Onboarding, Auth Screens & PIN Gate

- **Track:** 05 · **Layer:** Layer 6/7 UI · **Depends On:** Phase 11, Phase 16, Phase 17, Phase 21, Phase 22 · **Unlocks:** Phases 25, 48  
- **Parallelizable With:** Phase 23 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`5.1`](../../prd/05-operational-modules/5.1-animal-master-lifecycle-module.md), [`9.5`](../../prd/09-design-system-ux-i18n/9.5-internationalization-i18n-architecture.md), [`10.1`](../../prd/10-security-sync-and-backup/10.1-access-model-sessions-critical-action-protection.md), [`10.5`](../../prd/10-security-sync-and-backup/10.5-india-dpdp-act-gdpr-compliance.md)  
- **Primary Packages:** `presentation/features/onboarding/`, `presentation/features/auth/`

**Objective:** Deliver the complete **6-screen first-launch Onboarding** from `5.1` (forced native-script language picker → 3-slide carousel → Tier-3 Auth/Guest → Farm Profile → Import/Add First Animal → Interactive Spotlight Tutorial with TTS narration), plus `PinUnlockScreen` and `POST_NOTIFICATIONS` permission moment.

### Steps 139–144

- **Step 139 — Screen 1 & 2: Forced Native-Script Language Picker & 3-Slide Welcome Carousel**
  - **Action:** Screen 1 displays full-screen oversized `72.dp` buttons in native scripts (**`ગુજરાતી`**, **`हिन्दी`**, **`English`**) — immediately invokes `LocaleManager.setLanguage()` on tap so Screens 2–6 render in chosen script. Screen 2 presents 3-slide `HorizontalPager` (milk & expenses, breeding alerts, offline-first guarantee) with skip & high-contrast indicator dots.
  - **Target Path(s):** `presentation/features/onboarding/LanguagePickerScreen.kt`, `presentation/features/onboarding/WelcomeCarouselScreen.kt`
  - **Depends On:** Step 063, Step 121
  - **Acceptance Check:** Selecting `ગુજરાતી` flips Screen 2 immediately to Gujarati script without restart flicker.

- **Step 140 — Screen 3: Tier-3 Auth Screen (Google First, Email, OTP Fallback, `"Continue Offline"`)**
  - **Action:** Layout strictly promotes **Google Sign-In** at top (highlights free 15 GB Google Drive backup benefit), secondary Email/Password modal, collapsible **Phone OTP fallback** (displaying `"SMS may take 2–5 minutes"` + live rate-limit countdown from `PhoneOtpRateLimiter`), and clear tertiary **`"Continue Offline"` / `"Skip Login"`** button creating local Guest session (`5.1`).
  - **Target Path(s):** `presentation/features/auth/AuthScreen.kt`, `presentation/features/auth/AuthViewModel.kt`
  - **Depends On:** Step 097, Step 098, Step 099
  - **Acceptance Check:** Tapping `"Continue Offline"` opens Screen 4 instantly with zero network calls; OTP displays wait warning and disables after 3rd attempt.

- **Step 141 — Screen 4 & 5: Farm Profile Setup & Import / Add First Animal**
  - **Action:** Screen 4 collects Owner Name, Farm Name (req), Village, District (dropdown w/ Gujarat districts incl. Banaskantha, Anand, Mehsana), State (default `Gujarat`), Co-op toggle + dropdown (`Amul`, `Banas Dairy`, `Dudhsagar`, etc.), Herd Size slider (`1–300`), Default Species (`Cow`/`Buffalo`/`Both`) — coarse location only, zero GPS (`10.5`). Screen 5 offers **`Import Local Backup JSON`** (routes to `RestoreEngine`) or guided **`"Add First Animal"`**.
  - **Target Path(s):** `presentation/features/onboarding/FarmProfileScreen.kt`, `presentation/features/onboarding/SetupChoiceScreen.kt`
  - **Depends On:** Step 061, Step 085, Step 119
  - **Acceptance Check:** Farm row saved to Room `farmers` with `preferred_language` synced; GPS permission never requested.

- **Step 142 — Screen 6: Interactive Spotlight Tutorial + TTS Narration & First-Visit Tips**
  - **Action:** Overlay spotlight walkthrough pointing at Dashboard, Quick Add FAB, Milk, and Alerts with Next/Prev, Exit link, and **voice narration toggle** wired to `TtsSpeakerService` (`5.1`). Persist `onboarding_completed = true` and per-feature `seen_tips` flags in DataStore. Prompt API 33+ **`POST_NOTIFICATIONS`** gracefully upon completing Screen 6 (`2.6`).
  - **Target Path(s):** `presentation/features/onboarding/SpotlightTutorialOverlay.kt`, `presentation/features/onboarding/OnboardingViewModel.kt`
  - **Depends On:** Step 096, Step 061, Step 131
  - **Acceptance Check:** Tutorial skips cleanly, narration degrades cleanly if TTS pack missing, and notification permission prompt fires only post-onboarding.

- **Step 143 — Build `PinUnlockScreen.kt` & Re-Auth Banner (90-day Expiry)**
  - **Action:** Oversized `72.dp` gloved numeric PIN pad enforcing `PinManager` backoff timer (`30s/2m/5m`), biometric quick-unlock button when device enrolled, and non-destructive 90-day re-auth banner (`10.1`: never wipes or blocks offline read of farm records).
  - **Target Path(s):** `presentation/features/auth/PinUnlockScreen.kt`, `presentation/features/auth/SessionExpiryBanner.kt`
  - **Depends On:** Step 102, Step 121
  - **Acceptance Check:** Background >15 min shows `PinUnlockScreen`; 5 wrong entries show lockout timer without losing data.

- **Step 144 — Wire Guest-to-Cloud Merge Prompt & Auth Navigation Tests**
  - **Action:** Add Settings/Auth banner for guest accounts inviting one-tap Google merge (`MergeGuestToCloudAccountUseCase`), confirming zero data loss and previewing record count to sync (excluding mock data). Write end-to-end onboarding navigation Compose test.
  - **Target Path(s):** `presentation/features/auth/GuestMergeDialog.kt`, `app/src/androidTest/java/com/dairysathi/app/OnboardingFlowTest.kt`
  - **Depends On:** Step 140, Step 141, Step 142
  - **Acceptance Check:** Compose test completes Screens 1→6 offline and lands on populated Dashboard empty state.

**Phase 24 Exit Gate:** Full 6-screen onboarding + Guest merge + PIN gate working offline end-to-end.  
**Key Guardrails:** Never block onboarding behind network/login; always keep Screen 1 native scripts (`ગુજરાતી`, `हिन्दी`, `English`).

---

## Phase 25 — Animal Master & Lifecycle Module

- **Track:** 05 · **Layer:** Layer 7 · **Depends On:** Phase 12, Phase 13, Phase 15, Phase 16, Phase 20, Phase 23, Phase 24 · **Unlocks:** Phases 26, 30–31, 34–35, 38, 41–42  
- **Parallelizable With:** None (anchor entity UI) · **Effort Band:** 2.0 dev days  
- **PRD Specs:** [`4.3`](../../prd/04-business-rules-and-validation/4.3-immutable-locked-fields.md), [`4.5`](../../prd/04-business-rules-and-validation/4.5-purchased-animal-grace-period-grandfathered-records.md), [`5.1`](../../prd/05-operational-modules/5.1-animal-master-lifecycle-module.md), [`9.3`](../../prd/09-design-system-ux-i18n/9.3-application-shell-action-separation-animalselect.md)  
- **Primary Packages:** `presentation/features/animals/`, `domain/usecase/animal/`, `res/raw/name_bank_100.json`

**Objective:** Deliver the complete **Animal Master** module — full Cow/Buffalo breeds, Dual-ID + QR/BLE RFID, bundled **100-name bank**, Custom Groups, Quick/Detailed Add/Edit form with 7-day grace & Purchased fast-track, Animal List w/ `72.dp` cards & pagination, **7-Accordion Animal Profile**, Retagging, **`"DEATH"` Cleanup Cascade**, and **6-Digit OTP Farm-to-Farm Transfer** (financial history stripped!).

### Steps 145–150

- **Step 145 — Seed Offline 100-Name Bank (`50 M / 50 F`) & Implement `AnimalNameBankProvider.kt`**
  - **Action:** Author `res/raw/name_bank_100.json` containing **50 male + 50 female** culturally authentic dairy names across 4 categories (*festival, Hindu deity, nature, regional Gujarati*) with Gujarati/Hindi/English meanings; expose `suggestNames(gender, count = 5..8)` rotating suggestions cleanly and refresh hook metadata (`15d` interval at 02:00 AM online wired in Phase 38).
  - **Target Path(s):** `app/src/main/res/raw/name_bank_100.json`, `domain/usecase/animal/AnimalNameBankProvider.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** JSON validation test asserts exact `50` male + `50` female names, zero duplicates, all 3 scripts + meanings present.

- **Step 146 — Build `AnimalListScreen.kt` (Pagination, Filters, Sort & Custom Groups)**
  - **Action:** Render `72.dp+` **Animal Master Cards** (`80×80.dp` circular photo/silhouette via `ByosPhotoThumb`, bold name, **non-truncated ear tag wrapping up to 2 lines**, `12.dp` R/O/G alert dot, stage chips, `Roboto Mono` metrics). Support `30 + 20` infinite `LazyColumn` pagination (`80%` scroll trigger), FTS5 search, multi-filter chips (Species, Stage, Status, Group, Grace/Grandfathered), `Archived` view, and **Custom Groups** CRUD modal (`animal_group_mappings` w/ group-level milk/cost aggregates).
  - **Target Path(s):** `presentation/features/animals/AnimalListScreen.kt`, `presentation/features/animals/CustomGroupsSheet.kt`, `presentation/features/animals/AnimalListViewModel.kt`
  - **Depends On:** Step 086, Step 121, Step 123, Step 134
  - **Acceptance Check:** 300-animal list loads page 1 (`30` rows) `<200ms`, scrolls smoothly at 60 fps, never truncates 12-digit NDDB ear tags.

- **Step 147 — Build `AddEditAnimalScreen.kt` (Quick vs Detailed, QR/RFID, Grace Fast-Track)**
  - **Action:** Quick/Detailed toggle matching `5.1`: *Quick* (`name` w/ 100-name bank picker, `tag_number` w/ CameraX QR scan + optional BLE RFID stick read, `species`, `gender`, `dob` XOR `age_group` using `AgeEstimationEngine`, `how_acquired` + `purchase_price` auto-expense hook); *Detailed* (species-locked **complete breed catalog** incl. Red Sindhi, Tharparkar, Nili-Ravi, Crossbreeds, `short_code`, `rfid_uid`, `color_markings`, `mother_id`/`father_id` via `<AnimalSelectSheet PARENTAGE_DAM>`, weight, BCS, group, shed, `manual_lactation_override` + source/confidence, photo via `ByosMediaVault`, notes). For `Purchased`, show 7-day grace badge + fast-track *"Already Pregnant"* / *"Recently Calved"* checkboxes (`4.5`). Enforce `ImmutableFieldGuard` on edit + `FormDraftAutosaveEffect` (`30s`).
  - **Target Path(s):** `presentation/features/animals/AddEditAnimalScreen.kt`, `presentation/features/animals/AddEditAnimalViewModel.kt`
  - **Depends On:** Step 069, Step 070, Step 073, Step 093, Step 094, Step 115, Step 137, Step 145
  - **Acceptance Check:** Saving Purchased cow auto-sets `grace_period_ends_at = +7d` and auto-creates Expense `Animal Acquisition > Animal Purchase`; editing locks `species` & `tag_number`.

- **Step 148 — Build 7-Accordion `AnimalProfileScreen.kt` & Retagging Flow**
  - **Action:** Implement all **7 collapsible accordions** (`5.1`): (1) Identity & Photo/Tag/RFID + Lost-Tag Retagging dialog (moves old tag to `previous_tags[]` while preserving history & insurance snapshot!), (2) Lineage (`getAnimalWithLineage` — survives dam/sire sale/death!), (3) Breeding & Repro Timeline (live Flow + links to Phase 26–29), (4) Lactation & Milk History (live Flow + Phase 31), (5) Health/Vacc/Deworm/Dehorn (live Flow + Phase 30), (6) Finance/Profitability/Insurance (live Flow + Phase 33–34), (7) Documents, Notes & Audit History + **Digital Passport PDF** trigger (wired Phase 42).
  - **Target Path(s):** `presentation/features/animals/AnimalProfileScreen.kt`, `presentation/features/animals/RetagDialog.kt`, `presentation/features/animals/AnimalProfileViewModel.kt`
  - **Depends On:** Step 044, Step 070, Step 086, Step 126
  - **Acceptance Check:** Retagging `GJ-001 → GJ-001-NEW` keeps `previous_tags = ["GJ-001"]`, updates FTS5 index, and leaves `insurance_policies.ear_tag_number` unchanged.

- **Step 149 — Implement Deceased `"DEATH"` Cleanup Cascade & Animal Sale Flow**
  - **Action:** Red action gated by `CriticalConfirmDialog` requiring exact typed **`"DEATH"`** (`5.1`, `10.1`). Single `@Transaction` use case: sets `status = 'Deceased'`, **cancels all future alerts** ("anti-ghost alert"), removes animal from active Ration Profile daily-burn loop, prompts post-mortem cause, flags any active `insurance_policies` as *"Bank / Claim To-Do"* (soft archival guard per `5.6`, never auto-cancels policy!), and offers optional carcass disposal Expense entry. Add **`Mark as Sold`** flow (`MEDIUM` confirm) creating Income `Animal Sales > [Species] Sale` (`7.5`) + soft insurance warning.
  - **Target Path(s):** `domain/usecase/animal/MarkAnimalDeceasedUseCase.kt`, `domain/usecase/animal/MarkAnimalSoldUseCase.kt`, `presentation/features/animals/LifecycleDialogs.kt`
  - **Depends On:** Step 086, Step 088, Step 089, Step 126
  - **Acceptance Check:** Transaction test proves marking animal Deceased cancels 5 future pending alerts, leaves insurance policy active with review flag, and rejects `"death"` lowercase.

- **Step 150 — Implement 6-Digit OTP Digital Farm-to-Farm Transfer**
  - **Action:** Seller side: generates 6-digit time-limited OTP transfer packet (biological, lineage, health, vaccination, lactation, breeding history — **strictly strips ALL `financial_transactions`, purchase prices, sale prices, vet costs, and bank/insurance data** per `5.1`!) plus computes **Sale Lifetime Value** report card for seller. Buyer side: enters OTP/imports JSON packet creating animal as `how_acquired = 'Transferred'`, preserving history with zero seller financials.
  - **Target Path(s):** `domain/usecase/animal/FarmTransferUseCase.kt`, `presentation/features/animals/AnimalTransferScreen.kt`
  - **Depends On:** Step 086, Step 078, Step 121
  - **Acceptance Check:** Unit test asserts exported transfer JSON contains **0** occurrences of `purchase_price`, `cost`, `amount`, `bank_account_number`, or `financial_transactions`.

**Phase 25 Exit Gate:** Full Animal Master CRUD, 7-Accordion Profile, QR/RFID capture, Retagging, `"DEATH"` cascade, and zero-financial OTP Transfer verified.  
**Key Guardrails:** Never hard-delete an animal with active children (`4.6`); never expose seller financials in OTP transfer payloads; never cancel active insurance silently on Sold/Deceased.
