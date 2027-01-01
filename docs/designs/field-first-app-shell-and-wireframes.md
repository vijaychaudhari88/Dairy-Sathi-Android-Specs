# Dairy Sathi — Field-First App Shell, Responsive Wireframes & Core Screens

- **Status:** Phase 2B Complete — Approved Contracts & Ready for Phase 3
- **Baseline:** `master` @ `691c757` (`DairySathiDatabase` `SCHEMA_VERSION = 5`, `25` Room entities, Slices 1–3 + Home layered flat design + Field-First Design System v2 merged)
- **Platform:** Native offline-first Android (`com.vghost.dairysathiapp`, Kotlin + Jetpack Compose + Material 3 + Room SQLite WAL + WorkManager, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, ₹0 runtime cost — strictly NOT a PWA)
- **Governance:** [AGENTS.md](../../AGENTS.md), [CONSTRAINTS.md](../../CONSTRAINTS.md) (§§1–8), [.interface-design/system.md](../../.interface-design/system.md), [GLOSSARY.md](../agents/GLOSSARY.md)
- **Design System Predecessor:** [design-system-field-first-v2.md](design-system-field-first-v2.md)
- **Planned Sections:**
  - **§1:** Scope, Locked Q1–Q8 Decisions, Branch Baseline, Reuse/Refactor Map, Deferred Slice 4–6 Boundaries & Responsive Breakpoints
  - **§2:** Triadic Global App Shell (`60.dp` Top Header, Bottom Nav, Drawer, Context-Aware FAB & Quick Actions Grid)
  - **§3:** Dashboard ("Command Center") Wireframe, 8 Configurable Sections & `Settings > Dashboard Preferences`
  - **§4:** Animal List Screen, Bulk Selection Mode, `OfflineSearchOverlay` Integration & Shimmer Skeletons
  - **§5:** Individual Animal Profile Sticky Header, 7 Expandable Accordions, Dam/Sire Navigation & Biological Locks
  - **§6:** Alert Detail Modal, Toasts/Undo, Theme/Indic/Accessibility Matrix & Phase 2A Readiness *(this draft)*

---

## §1. Scope, Locked Q1–Q8 Decisions, Branch Baseline, Reuse/Refactor Map, Deferred Slice 4–6 Boundaries & Responsive Breakpoints

### 1.1 Branch Baseline & Database State
- **Git `HEAD`:** `master` @ `691c757` (`chore(design-system-v2): complete Phase 7 drift audit, archive tickets, and ratchet retro`).
- **Merged Feature Sets:** Slice 1 (`f372f66`), Slice 2 (`02d125b`), Slice 3 (`82bd535`), `feat/home-dashboard-visual-polish` (`c814ed8`), and `feat/design-system-field-first-v2` (`aefa5dd`).
- **Active Schema (`Room v5`, `25` entities):** `FarmerEntity`, `UserPreferencesEntity`, `ShedEntity`, `AnimalEntity`, `AnimalFtsEntity`, `DeletionMetadataEntity`, `FormDraftEntity`, `BackupRecordEntity`, `FarmActivityEntity`, `ProductionStatusEntity`, `HeatRecordEntity`, `AiRecordEntity`, `PregnancyTestEntity`, `CalvingRecordEntity`, `CalfDetailEntity`, `DataIntegrityLogEntity`, `DismissedAlertArchiveEntity`, `FinancialTransactionEntity` *(holds Slice 2/3 `is_auto_generated` expense rows; full Slice 5 ledger UI deferred)*, `EditHistoryEntity`, `VaccinationRecordEntity`, `DewormingRecordEntity`, `DehorningRecordEntity`, `TreatmentRecordEntity`, `EvpProtocolLogEntity`, and `MastitisRecordEntity`.
- **Pre-Existing Dirty Tree (Preserved Untouched):** `docs/agents/GLOSSARY.md`, `skills-lock.json`, `.agents/skills/*` (`8` dirs), `docs/designs/slice-03-*.md`, `docs/designs/slice-04-milk-production-and-ocr.md`, and `docs/tickets/slice-03/T01–T08.md`.

### 1.2 Locked Discovery Decisions (Q1–Q8)

| ID | Decision | Locked Contract |
| :--- | :--- | :--- |
| **Q1** | **Option A** | Baseline `master` @ `691c757`. Wire **only** live Slices 1–3 data (including Phase 3 live binding of `AnimalEntity.healthScore` + `AnimalProfileCard5HealthTimeline` at `AnimalDetailScreen.kt:324–340`). Render unbuilt Slice 4–6 features as localized gated/deferred placeholders (`"Coming in Slice 4/5/6"`, following `ReadOnlySlice1StubScreens.kt`). Zero fake/mock metrics, zero dead taps. |
| **Q2** | **Option A** | Strict `UI_FLAT_OK`: `0.dp` elevation across all 3 modes (`SUNLIGHT_FLAT`, `STANDARD`, `NIGHT_VISION`); zero `.shadow(` or `.px(` literals in `ui/`. FAB uses `2.dp` `structuralBorder` + pressed tint shift. Zero bottom-nav pulse animation (`0ms` instant tab switch; static high-contrast badge dot/ring). Shimmer tokens live in `BarnColors` (`ui/theme/Color.kt`) for all 3 modes (subtle neutral/slate in `SUNLIGHT_FLAT`/`STANDARD`; low-glare dark-red `#1A0505`/`#3B0A0A` in `NIGHT_VISION` — never `#F3F4F6` pure-white at 4:00 AM). Animation stops when `ANIMATOR_DURATION_SCALE == 0f` (Reduce Motion) or load finishes. |
| **Q3** | **Option A** | `BarnTopHeader` stays at `max 2` right slots (`Search` + `Notifications`), zero language toggle, read-only `isOffline` pill in Drawer sticky header + Home subtitle on `<640.dp`. `Overflow ⋮` / extra header actions reserved for `>=640.dp` V2 tablet/large headers. |
| **Q4** | **Option A** | Keep `4` MVP bottom nav tabs (`Home`, `Animals`, `Breeding & Health`, `Settings`) at `heightIn(min = 60.dp)`, `0ms` instant switch, `IME` / full-screen media viewer auto-hide. Document `5`-tab (`Home / Animals / Events / Finance / AI`) as future Slice 4–6 expansion via `List<BottomNavDestination>`. |
| **Q5** | **Option A** | Replace `#2563EB` (`~5.2:1`) with `#1E40AF` Cobalt (`8.72:1` AAA) via `BarnColors`. Style deferred AI Insight cards using neutral/accent `BarnColors` tokens (zero blue/green/purple light in `NIGHT_VISION`). Use static `<vector>` drawables instead of `🐮/🐃/🐂` emojis or `material-icons-extended`. |
| **Q6** | **Option B** | `280.dp` mobile / `320.dp` tablet Drawer: Profile Header + quick 4-mode theme toggle + live routes + `BREEDING_HEALTH` accordion (covering inline Health sections + `EVP_GUIDE`), `Archived / 30-Day Trash`, `Settings`, `Backup`, `Help/About`, gated `"Coming in Slice 4/5/6"` rows for `Milk`/`Finance`/`Reports`, `"Lock App"` when PIN is enabled (no remote `Logout` for `guest_<UUID>`). Dynamic footer uses `DairySathiDatabase.SCHEMA_VERSION` + `PackageManager.getPackageInfo` (API 33+ `PackageInfoFlags`, zero `buildConfig = true`). Dynamic FAB clearance = measured `BarnBottomNavBar` + `navigationBarsPadding()` + `BarnDimens.FabBarClearance` (`16.dp`). Unify **both** `QuickActionsSheet` and Alert Detail modal on one `BarnColors.modalScrim` `0.80f` token in `ui/theme/Color.kt`. |
| **Q7** | **Option A** | Document all 3 breakpoints (`<640.dp`, `640–1024.dp`, `>1024.dp`). Portrait lock limited to `<640.dp`; unlocked on `>=640.dp` for `targetSdk = 36`. Ship single-column mobile + `FlowRow` wrapping (`1.0x–2.0x`) + existing `HomeScreen.kt:94` `stackSingleColumn` reflow (`fontScale >= 1.8f && screenWidthDp < 400`). Scope `72.dp` `NavigationRail`, `240.dp` persistent sidebar, and 3-col Bento to V2. |
| **Q8** | **Option A** | 100% `BarnStrings` routing (`gu-IN` / `hi-IN` / `en-IN` + inline `"EN"` fallback chip), ASCII `0–9` digits, `₹1,50,000`, `DD/MM/YYYY`, `1.45–1.6x` line-height, zero `...` truncation on animal names/tags. Budgets: `<100ms` screen/locale switch, `<300ms` cached Dashboard Room render, `<500ms` shimmer ceiling. Enforce `Sex.MALE`, `ARCHIVED`/`TRASHED`, active withdrawal (`Sold = 0`), and quarantine locks across both the 7 Animal Profile accordions and Quick Actions grid. |

### 1.3 Inherited v2 Contracts & Grounding Notes
- **Typography:** `BarnTypography` exposes `@Composable @ReadOnlyComposable` getters reading `LocalBarnTypography.current.<slot>` (`defaultTokens` retained strictly for non-composable callers/tests). `Roboto Mono v3.001` (`SIL OFL 1.1`) omits `₹` (`U+20B9`), so `BarnFontResolver.buildRobotoMono` chains `Inter` `500/700` for currency glyphs.
- **Color-Drift Gate:** `rg -n "Color\(0x|Color\.White|Color\.Black" app/src/main/java/com/vghost/dairysathiapp/ui/ --glob '!**/theme/Color.kt'` must remain at `0` hits across Phase 4/6 checks. All new shimmer/scrim tokens (`modalScrim = 0.80f`, shimmer base/highlight) are added to `ui/theme/Color.kt`.
- **Settings Separation:** Keep `Settings > Language & Display` intact. Add `Settings > Dashboard Preferences` as a distinct child/sub-section for the 8 configurable Dashboard sections (visibility, order, Standard / Compact `-30%` / Analytics Focus).
- **Non-Flaky Timing Probes:** Certify wall-clock `<300ms` Dashboard cached render and `<10ms` Room draft-write SLAs on quiet CI or on-device `androidTest`; Termux ARM64 Robolectric tests verify deterministic state/query paths and warmed `n=11, warmup=3` bounds (`min < 10.0ms`, `median < 20.0ms`, `max < 250.0ms`).
- **Suggested Future `GLOSSARY.md` Additions (Not Edited Here):** `DashboardPreferences`, `QuickActionsSheet`, `AlertDetailModal`, `ShimmerPlaceholder`, `BarnColors.modalScrim` (`0.80f`), `BarnThemePreference` (`AUTO_SCHEDULE`), `BarnDisplayCache`, `UI_FLAT_OK` (`#F1F5F9` / `#1E40AF` Cobalt / `#FCA5A5` Night Vision), and ASCII `0–9` numeral rule.

### 1.4 Existing Shell & Screen Reuse / Refactor Map (No Parallel Shell)

| Target Wireframe Area | Existing File(s) to Reuse / Extend | Current Status & Phase 3 Action |
| :--- | :--- | :--- |
| **Theme & Tokens** | `ui/theme/{Color,Typography,Dimens,Theme,BarnTheme}.kt` | Reuse `LocalBarnColors` / `BarnColors` / `BarnTypography` / `BarnDimens`. Add shimmer base/highlight tokens (`SUNLIGHT_FLAT`, `STANDARD`, `NIGHT_VISION`) and verify unified `modalScrim = 0.80f` in `Color.kt`. |
| **App Shell Chrome** | `ui/chrome/{BarnScaffold,BarnHaptics,BarnSnackbarHost}.kt` | Reuse `BarnTopHeader`, `BarnBottomNavBar`, `ModalNavigationDrawer`, `QuickActionsSheet`, `BarnSnackbarHost`. Add dynamic FAB clearance from measured bar height + `navigationBarsPadding()` + `16.dp`. |
| **Routing & Tabs** | `MainActivity.kt`, `ui/navigation/BarnNavGraph.kt` | Reuse `BarnRoutes` and `MvpBottomNavDestinations` (`4` tabs). **Verified:** only `BREEDING_HEALTH` and `EVP_GUIDE` are dedicated routes today; `Vaccination`, `Deworming`, `Dehorning`, `Clinical Treatment`, and `Mastitis Matrix` render **inline** under `BREEDING_HEALTH`. Drawer accordion must deep-link/scroll into those inline sections or open `EVP_GUIDE` directly. |
| **Dashboard** | `ui/home/{HomeScreen,HomeViewModel}.kt` | Extend existing layered flat layout with configurable 8-section model (`Settings > Dashboard Preferences`), live Slices 1–3 data, and gated placeholders for `Quick Insights` / `Quick Stats` milk+revenue+open bills. Preserve `stackSingleColumn` reflow (`fontScale >= 1.8f && screenWidthDp < 400`). |
| **Animal List & Search** | `ui/animals/{AnimalListScreen,AnimalListViewModel}.kt`, `ui/search/OfflineSearchOverlay.kt`, `ui/trash/TrashScreen.kt` | Reuse list, `@Fts4` phonetic search overlay, and 30-day Trash. Add theme-aware shimmer skeletons (`<500ms` ceiling), 3-card Quick Stats bar, and Bulk Selection mode. |
| **Animal Profile** | `ui/animals/{AnimalDetailScreen,AnimalDetailViewModel}.kt`, `ui/health/ProfileHealthCards.kt` | **Phase 3 Mandatory Fix:** `AnimalDetailScreen.kt:324–340` currently hardcodes `healthScore = 100` and passes `0` counts / `0L` cost / `emptyList()` to `AnimalProfileCard5HealthTimeline`. Replace with live `AnimalEntity.healthScore` and `HealthRepository` timeline data. Refactor into sticky compact header + 7 expandable accordions with biological locks. |
| **Gated Placeholders** | `ui/stubs/ReadOnlySlice1StubScreens.kt` | Follow established read-only stub pattern for deferred Slice 4–6 entries (`Milk`, `Finance`, `Events`, `AI Assistant`, `Reports`). |
| **Localization** | `ui/i18n/{BarnStrings,Slice3HealthStrings}.kt` | Route 100% of new shell, wireframe, drawer, shimmer/empty/stub, and modal copy through `BarnStrings` (`gu-IN` / `hi-IN` / `en-IN` + `"EN"` fallback chip). |
| **Visual Proof Tests** | `BarnVisualProofTest` / `FieldFirstV2MatrixTest` | Extend existing Robolectric Compose proofs across `w360dp` and `w412dp` (`1.0x`, `1.5x`, `1.8x`/`2.0x` font scaling) in `SUNLIGHT_FLAT` and `NIGHT_VISION`. |

### 1.5 Deferred Slice 4–6 Boundaries
- **Slice 4 (Milk Production & OCR/SMS):** `Milk` tab/drawer route, milk yield logging, `Quick Stats` today's milk (`L`), and slip OCR/SMS parsing remain gated `"Coming in Slice 4"`.
- **Slice 5 (Finance & Reports):** Full P&L, billing cycles, open bills, `Quick Stats` revenue, and `Reports & Analytics` remain gated `"Coming in Slice 5"`. Note: `financial_transactions` already stores Slice 2/3 `is_auto_generated` expense rows, but no invented P&L or revenue metrics are shown in the UI.
- **Slice 6 (AI Assistant, Voice/QR & Events Calendar):** `AI Assistant` header/tab/panel, `Quick Insights` AI carousel, Voice/QR search buttons, `Events` calendar, and remote `Logout` remain gated `"Coming in Slice 6"` (remote `Logout` replaced by `"Lock App"` for offline `guest_<UUID>` farms when PIN is enabled).

### 1.6 Responsive Breakpoints (`4.dp` Base Unit, `8–16.dp` Touch Buffers)

| Breakpoint | Width | Orientation (`targetSdk = 36`) | Margins & Grid | Navigation Chrome | MVP vs. V2 Scope |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Mobile** | `< 640.dp` | Portrait-locked (if desired) | `16.dp` margins, single-column stack (`stackSingleColumn` at `fontScale >= 1.8f && width < 400.dp`), tables-as-cards, Bottom Sheets | Fixed `60.dp` `BarnBottomNavBar`, `280.dp` Drawer | **MVP (Phase 3)** |
| **Tablet** | `640–1024.dp` | Unlocked (API 36 compliant) | `24.dp` margins, 2-col (`2×2` Dashboard), 2-col forms, centered `500.dp` max-width dialogs | Bottom Bar (portrait) / `72.dp` left `NavigationRail` (landscape), `320.dp` Drawer | `320.dp` Drawer + `500.dp` modal width in spec; `72.dp` `NavigationRail` **V2** |
| **Large Screen** | `> 1024.dp` | Unlocked (API 36 compliant) | `40.dp` margins, 3-col Bento/Masonry (Nav / Main Feed / Context-AI Panel), multi-pane views | Persistent `240.dp` Left Sidebar or labeled Rail | **V2 (post-MVP)** |

---

## §2. Triadic Global App Shell (`BarnTopHeader`, `BarnBottomNavBar`, `BarnNavigationDrawerContent`, `ContextAwareFab` & `QuickActionsSheet`)

### 2.1 `BarnTopHeader` (`60.dp`, Edge-to-Edge, Max `2` Right Slots)
- **Container:** Opaque `colors.cardSurface` (no glassmorphism/translucency), `Modifier.statusBarsPadding()`, `heightIn(min = BarnDimens.HeaderHeight)` (`60.dp`), `padding(horizontal = BarnDimens.HeaderHorizontalBuffer)` (`16.dp`), `1.dp` bottom `colors.dividerBorder`, `0.dp` elevation (`UI_FLAT_OK`).
- **Left Slot (`60×60.dp`, `BarnTestTags.HEADER_LEFT_BUTTON`):** Hamburger (`Icons.Default.Menu`) on root tabs (`HOME`, `ANIMALS`, `BREEDING_HEALTH`, `SETTINGS`); Back arrow (`Icons.AutoMirrored.Filled.ArrowBack`) on child/form screens, synchronized with Android hardware/predictive Back.
- **Center Slot (`Modifier.weight(1f)`):** `maxLines = 2` non-truncating title via `BarnText` (`LocalBarnTypography.current`), dynamic time-of-day greeting + optional read-only `isOffline` pill on Home (`<640.dp`), or entity title + live count (`"Animals (125)"`, `"Ganga (GJ-101)"`). Never truncate animal names or ear-tag IDs with `...`.
- **Right Slots (`max 2` `60×60.dp` targets on `<640.dp`):**
  1. Global Search (`BarnTestTags.HEADER_SEARCH_BUTTON`, `Icons.Default.Search`) → opens `OfflineSearchOverlay` (Voice/QR buttons inside overlay gated as `"Coming in Slice 6"`).
  2. Notification Bell (`BarnTestTags.HEADER_NOTIFICATIONS_BUTTON`, `Icons.Default.Notifications`) → opens alerts/notifications view with unread count badge (`#DC2626` red in `SUNLIGHT_FLAT`/`STANDARD`; high-contrast amber/crimson in `NIGHT_VISION`).
- **Hard Exclusions:** Zero language toggle icon in header (`BarnTestTags.HEADER_LANG_TOGGLE` reserved unused / isolated to Onboarding + `Settings > Language & Display`). Zero AI icon or `Overflow ⋮` on `<640.dp` (reserved for `>=640.dp` V2 tablet/large headers). Read-only `isOffline` pill stays in Drawer sticky header + optional Home subtitle; interactive Sync Status sheet deferred until cloud sync.
- **Contrast Lock:** Active cobalt accents use `#1E40AF` (`8.72:1` AAA) replacing `#2563EB`. `NIGHT_VISION` uses `#000000` canvas / `#1A0505` surface / `#7F1D1D` border / `#FCA5A5` text (zero blue/green/white glare).

### 2.2 `BarnBottomNavBar` (`4` MVP Tabs, `heightIn(min = 60.dp)`, `0ms` Switch)
- **Container:** Opaque `colors.cardSurface`, `Modifier.navigationBarsPadding()`, `heightIn(min = BarnDimens.BottomNavHeight)` (`60.dp`), `1.dp` top `colors.dividerBorder`, `0.dp` elevation.
- **Auto-Hide Rule:** Hides cleanly when `WindowInsets.ime.getBottom > 0` (soft keyboard visible), on `FullScreenFormRoutes` (`ANIMAL_FORM`, `HEAT_FORM`, `AI_FORM`, `PD_FORM`, `CALVING_FORM`, plus any full-screen Slice 3 health entry routes/sheets), and in full-screen photo/media viewers.
- **Active `4` MVP Tabs (`MvpBottomNavDestinations` in `BarnNavGraph.kt`):**
  1. `BarnRoutes.HOME` (`NAV_HOME`, `Icons.Default.Home` / `Icons.Outlined.Home`)
  2. `BarnRoutes.ANIMALS` (`NAV_ANIMALS`, `Icons.AutoMirrored.Filled.List` / `Outlined.List`) — red active-alert animal count badge (amber/crimson in `NIGHT_VISION`)
  3. `BarnRoutes.BREEDING_HEALTH` (`NAV_BREEDING_HEALTH`, `Icons.Default.Favorite` / `Outlined.FavoriteBorder`) — *Phase 3 cleanup note: `BarnNavGraph.kt:62` still sets `isReadOnlyStub = true` even though Slices 2 & 3 are live; clear that flag when wiring Drawer accordion deep-links.*
  4. `BarnRoutes.SETTINGS` (`NAV_SETTINGS`, `Icons.Default.Settings` / `Outlined.Settings`)
  - *Future Slice 4–6 Expansion Slot:* `List<BottomNavDestination>` accommodates a `5`-tab (`Home / Animals / Events / Finance / AI`) layout later — zero dead placeholder tabs shipped today.
- **Typography, Icons & Touch:** Equal-width (`Modifier.weight(1f)`), `>=60.dp` targets, mandatory `maxLines = 2` label below each icon (`12.sp/18.sp`, font scale clamped to `min(fontScale, 1.5f)` so `2.0x` never overflows bar height), `material-icons-core` filled/outlined pairs only (zero `material-icons-extended`), per-route scroll-position preservation.
- **States & Motion:** `0ms` instant state swap (zero horizontal slide or pulse animation). `BarnHaptics.perform(context, fallback, BarnHapticPattern.TAP)` (`10ms`, guarded by `android.permission.VIBRATE` + `vibrator?.hasVibrator() == true` + API 31+ `VibratorManager`, skipped/0ms animation when `BarnHaptics.isReduceMotionEnabled(context)` is `true`). Active pill: `#DBEAFE`/`#1E40AF` (`SUNLIGHT_FLAT`/`STANDARD`); `#450A0A`/`#F59E0B`/`#FCA5A5` (`NIGHT_VISION`).
- **Single Bottom-Padding Rule:** Root content applies `Modifier.padding(innerPadding)` once plus `80.dp` inner scroll buffer when the FAB is visible so list tail items never sit behind the FAB or bar.

### 2.3 `BarnNavigationDrawerContent` (`280.dp` Mobile / `320.dp` Tablet)
- **Dismissal & State:** Top-right `[✕]` button (`60.dp` target in Field mode), backdrop tap over unified `colors.modalScrim` (`0.80f` in `Color.kt`), swipe-left, Android Back, or route selection. Preserves session scroll offset and accordion expand/collapse states.
- **Sticky Non-Collapsible Profile Header:** `statusBarsPadding()`, `80×80.dp` circular farm photo (static `<vector>` fallback, dark-red `ColorFilter` in `NIGHT_VISION`), `18.sp` bold Farm Name, `14.sp` Owner Name + District/State, `guest_<UUID>` + read-only `isOffline` pill, `[Edit Profile]` chip, and compact wrapping `FlowRow` 1-tap `Auto / Sun / Night / Std` quick theme toggle (`BarnTestTags.DRAWER_THEME_TOGGLE_ROW`).
- **10 Main Sections / Accordions Reconciled to Live Routes:**
  1. **Dashboard** (`BarnRoutes.HOME`, single-tap live)
  2. **Animals Management** (`BarnRoutes.ANIMALS`, live alert badge + `BarnRoutes.TRASH` *Archived / 30-Day Trash* sub-link)
  3. **Breeding Records** *(accordion — deep-links/scrolls into inline sections of `BarnRoutes.BREEDING_HEALTH`: Heat, AI, PD, Calving)*
  4. **Health Records** *(accordion — deep-links/scrolls into inline sections of `BarnRoutes.BREEDING_HEALTH`: Vaccination, Deworming, Dehorning (`<30d`, cattle calves only), Clinical Treatment, 4-Quarter Mastitis Matrix; plus dedicated `BarnRoutes.EVP_GUIDE` route)*
  5. **Production & Milk** *(accordion/row — gated `"Coming in Slice 4"` stub)*
  6. **Financial** *(accordion/row — gated `"Coming in Slice 5"` stub; notes existing Slice 2/3 `is_auto_generated` rows without displaying fake P&L/revenue)*
  7. **Reports & Analytics** *(gated `"Coming in Slice 5"` stub)*
  8. **Settings** (`BarnRoutes.SETTINGS`, includes `Language & Display` + child `Dashboard Preferences` + `BarnRoutes.BACKUP_RESTORE`)
  9. **Help & Support / About** (`BarnRoutes.HELP_ABOUT`, offline help + EVP safety disclaimers)
  10. **Conditional `"Lock App"`** *(shown only when PIN/Biometric lock is enabled — replaces remote `Logout` for offline `guest_<UUID>` farms until Slice 6 sync/auth)*
- **Dynamic Sticky Footer (`BarnTestTags.DRAWER_FOOTER`):** `Room v${DairySathiDatabase.SCHEMA_VERSION}` + app version resolved via `PackageManager.getPackageInfo` (API 33+ `PackageInfoFlags`, zero `buildConfig = true`) + legal links placeholder.

### 2.4 `ContextAwareFab` & `QuickActionsSheet` (`0.dp` Flat, Dynamic Clearance)
- **Geometry & Flat Press State:** `56×56.dp` (`FabSize.NORMAL`) or `64×64.dp` (`FabSize.LARGE`, `user_preferences.fab_size`), `16.dp` end margin, **bottom clearance** = `BarnDimens.FabBarClearance` (`16.dp`) inside `Scaffold.floatingActionButton` (which already offsets above `BarnBottomNavBar` + `navigationBarsPadding()` — **zero double-padding**, per `F-08`). `0.dp` elevation, `2.dp` `colors.structuralBorder`, `fabContainer` / `fabContent` (`#1E40AF`/`#FFFFFF` Sunlight & Standard; `#F59E0B`/`#000000` Night Vision), `pressedAccent` background-tint shift on press (zero `.shadow(` or `.px(`). *Resolved (`F-04`):* `fab_position` (`'RIGHT'`) and `fab_context_awareness` (`1`) are included in the single additive `Room v5 → v6` migration (`T01`); UI toggles live under `Settings > Dashboard Preferences` (`T04`).
- **Route-Aware Primary Tap (`BarnTestTags.FAB`):**
  - `BarnRoutes.HOME` → `+` opens `QuickActionsSheet`
  - `BarnRoutes.ANIMALS` → `Cow+` (static `<vector>`) opens `BarnRoutes.ANIMAL_FORM`
  - `BarnRoutes.BREEDING_HEALTH` (active section) → jumps straight to Heat (`HEAT_FORM`), AI (`AI_FORM`), PD (`PD_FORM`), Calving (`CALVING_FORM`), or inline Health form
  - `BarnRoutes.ANIMAL_DETAIL` → opens biologically filtered `QuickActionsSheet` for that animal
  - Gated Slice 4/5 routes → disabled/stub info message (zero dead taps)
  - **Strictly hidden on:** `FormOrSettingsRoutes` (`ANIMAL_FORM`, `HEAT_FORM`, `AI_FORM`, `PD_FORM`, `CALVING_FORM`, `SETTINGS`, `BACKUP_RESTORE`), `AppLock`, and `Onboarding`.
- **1s Long-Press & `QuickActionsSheet` (`BarnTestTags.QUICK_ACTIONS_SHEET`):** `1,000ms` hold triggers `BarnHaptics.perform(..., BarnHapticPattern.FAB_LONG_PRESS)` (`50ms`, API 31+ `VibratorManager`, skipped if Reduce Motion) and opens `QuickActionsSheet` over unified `colors.modalScrim` (`0.80f`): `3`-col mobile / `4`-col tablet grid of up to `12` customizable action cards (`>=3` pinned required, `BarnDimens.QuickActionCardMinHeight = 80.dp`, quick 4-mode theme bar `BarnTestTags.QUICK_ACTIONS_THEME_TOGGLE_ROW`).
- **Animal Profile Biological / Safety Filtering Matrix:**

| Animal State / Attribute | Hidden / Blocked Actions | Allowed Actions |
| :--- | :--- | :--- |
| `Sex.MALE` | Heat (`HEAT_FORM`), AI (`AI_FORM`), PD (`PD_FORM`), Calving (`CALVING_FORM`), Dry-off, Milking *(Slice 4)* | Health, Vaccination, Deworming, Quarantine, Edit Profile |
| `Calf` / `Heifer` (`<450d`) | Heat, AI, PD, Calving *(hard-blocked `<450d`)*; Milking *(hard-blocked `<730d`)* | Growth/Health, Vaccination, Deworming |
| `Species.BUFFALO` or `ageDays >= 30` | Dehorning (`DehorningScreens`, `14–29d` active cattle-calf window; `Species.BUFFALO` and `>=30d` hard-blocked) | All other age/sex-eligible health actions |
| `is_quarantined = true` | Sale / Dispatch / Transfer *(disabled with localized quarantine lock reason)* | Health, Treatment, EVP, Clear Quarantine |
| Active Milk Withdrawal (`today <= withdrawalEnd`) | Commercial Milk Sale *(forces `Sold = 0`, routes to `Waste` unless explicit `WITHDRAWAL_CALF_FEED_OVERRIDE` warning acknowledged)*; **treatment-record delete locked** while withdrawal is active | View Treatment, End/Monitor Withdrawal, EVP |
| `ARCHIVED` / `TRASHED` | **All** mutating forms & breeding/health actions (read-only profile) | Restore (if within 30-day Trash) / Back |

### 2.5 Mobile Shell ASCII Sketch (`< 640.dp`), TestTags & Phase 4 Gate Checklist
```text
┌──────────────────────────────────────────────┐
│ [☰/←]  Dairy Sathi / Animals (125)   [Q][🔔] │  BarnTopHeader (60.dp, statusBarsPadding)
├──────────────────────────────────────────────┤
│                                              │
│  Screen Content (Modifier.padding(inner))    │
│  + 80.dp inner scroll buffer when FAB shown  │
│                                              │
│                                    ┌──────┐  │
│                                    │  +   │  │  ContextAwareFab (56/64.dp, 0.dp, 2.dp border)
│                                    └──────┘  │  clearance = measured bar + navInsets + 16.dp
├──────────────────────────────────────────────┤
│ [Home] [Animals•] [Breed/Hlth] [Settings]    │  BarnBottomNavBar (60.dp, navigationBarsPadding)
└──────────────────────────────────────────────┘
```
- **Reused `BarnTestTags`:** `TOP_HEADER`, `HEADER_LEFT_BUTTON`, `HEADER_SEARCH_BUTTON`, `HEADER_NOTIFICATIONS_BUTTON`, `BOTTOM_NAV`, `bottomTab(route)`, `DRAWER_SHEET`, `DRAWER_FOOTER`, `DRAWER_THEME_TOGGLE_ROW`, `drawerItem(route)`, `FAB`, `QUICK_ACTIONS_SHEET`, `quickActionCard(id)`, `QUICK_ACTIONS_THEME_TOGGLE_ROW`, `SNACKBAR_HOST`, `EN_BADGE`.
- **New `BarnTestTags` (Phase 3):** `DRAWER_CLOSE_BUTTON`, `DRAWER_LOCK_APP_ITEM`, `HEADER_UNREAD_BADGE`, `BOTTOM_TAB_BADGE_<route>`.
- **New `BarnStrings` Key Families (Phase 3, `gu-IN` / `hi-IN` / `en-IN` + `"EN"` chip):** `DRAWER_SECTION_*`, `DRAWER_COMING_SLICE_{4,5,6}`, `DRAWER_LOCK_APP`, `OFFLINE_BADGE_READ_ONLY`, `FAB_LOCKED_MALE`, `FAB_LOCKED_DEHORNING`, `FAB_LOCKED_QUARANTINE`, `FAB_LOCKED_WITHDRAWAL`.
- **Phase 4 Audit Checklist:** `0` `.shadow(` / `.px(` in `ui/`; `0` `Color(0x|Color.White|Color.Black` outside `ui/theme/Color.kt`; `0` `material-icons-extended` imports; `0` emojis used as UI icons; `NIGHT_VISION` verified zero blue/green/pure-white glare; `BarnHaptics.isReduceMotionEnabled` respected.

---

## §3. Dashboard ("Command Center") Wireframe, 8 Configurable Sections & `Settings > Dashboard Preferences`

### 3.1 Load, Refresh, Layered Flat Hierarchy & Responsive Grid
- **Render & Cache Budget:** `<300ms` cached Room SQLite render on quiet CI / on-device `androidTest` (Termux ARM64 Robolectric verifies deterministic state/query paths without wall-clock flakiness). `5`-minute query cache + `1`-minute foreground auto-refresh guidance (zero write storms).
- **Pull-to-Refresh (`>80.dp` vertical swipe):** Reloads local Room SQLite offline; cloud sync hook deferred until Slice 6.
- **Layered Flat Design (`UI_FLAT_OK`, `0.dp` elevation, zero double-nested heavy black cages):**
  - `SUNLIGHT_FLAT`: `#F1F5F9` canvas, `#FFFFFF` outer section cards (`1.dp` `#CBD5E1`, `16.dp` radius), soft semantic-tinted inner KPI tiles with `4.dp` solid left/top accent strip + muted styling for `0` counts (`#1E40AF` Cobalt `8.72:1` AAA replacing `#2563EB`).
  - `NIGHT_VISION`: `#000000` canvas, `#1A0505` outer cards, `#260909` inner KPI tiles, `1–2.dp` `#7F1D1D` / `#F59E0B` borders & accents, `#FCA5A5` text (`>=9.8:1` AAA), zero blue/green/purple/white glare.
- **Layout & Scroll Safety:** Preserve `HomeScreen.kt:94` `stackSingleColumn` reflow (`fontScale >= 1.8f && screenWidthDp < 400`), `FlowRow` wrapping (`1.0x–2.0x`), single `Modifier.padding(innerPadding)` + `80.dp` inner scroll buffer when FAB is visible, and ASCII `0–9` digits + `Roboto Mono` (`tabular-nums`, `Inter` `₹` chaining).
- **Alert 19 Override Banner (Herd Epidemic — `>=3` pregnancy losses in `30d`):** Computable read-time from existing Slice 2 `calving_records` / `pregnancy_tests` (zero new table required). Renders conditionally at the top of the Dashboard using `BarnColors` danger tokens (`#FEF2F2` / `#DC2626` / `#991B1B` in `SUNLIGHT_FLAT`; `#450A0A` / `#991B1B` / `#FCA5A5` in `NIGHT_VISION`) when threshold is met.

### 3.2 All 8 Configurable Dashboard Sections
1. **Herd Summary / Count Cards (Live — Slice 1):** Active animals **only** (excluding `SOLD`, `DECEASED`, `TRANSFERRED`, and `is_deleted = 1` soft-deleted `TRASHED` rows). Anchored to Slice 2 `DailyLifeClock` integer `ageDays` bounds (`Calf < 210d`, `Weaner 210–394d`, `Heifer >= 395d` female, `Young Bull 395–729d`, `Bull >= 730d` male). Supports `2×2` mobile (`4-col` tablet) or `6`-card ticker (`Cows`, `Buffaloes`, `Heifers`, `Weaners`, `Calves`, `Bulls`). `28–32.sp` bold `Roboto Mono` count, top-right `24.dp` static `<vector>` icon (toggleable off for compact density), muted weight for `0`, tap navigates to `ANIMALS` pre-filtered. Empty state (`totalActive == 0`): `0` counts + Setup Guide + `72.dp` `#1E40AF` (`#F59E0B` Night Vision) `+ Add First Animal` CTA.
2. **Fertility Summary (`3×2` Grid — Live Slices 1–2):** Breeding-age females **only** (`Heifers >= 395d`, `Cows`, `Buffaloes`; excluding `Males`, `Calves < 210d`, `Weaners 210–394d`, `SOLD`/`DECEASED`/`TRANSFERRED`, and `is_deleted = 1` `TRASHED` rows). Categories may overlap (`Pregnant` + `Milking`). Six cards (`Pregnant`, `Milking`, `Dry`, `Open`, `Barren`, `Heifer`), flexible `~100×100.dp` grid (`stackSingleColumn` at `>=1.8f` on `<400.dp`), `12.dp` radius, `32.dp` static `<vector>` icon, count + toggleable percentage. **Color-blind & `NIGHT_VISION` rule:** Icons + localized labels differentiate all 6 states alongside colors (zero green/blue/purple in `NIGHT_VISION`). Tap navigates to `ANIMALS` filtered (`Barren` → barren-risk filter).
3. **Alerts & Reminders (Top `6` urgent, slider `3–10` — Live Slices 2–3):** Dynamic **read-time** overdue calculation (zero DB writes). Deterministic 3-factor sort: (1) Priority Tier (`Red` overdue/critical → `Orange` due today → `Yellow` upcoming `1–7d`), (2) Urgency (`dueOrExpiryEpochDay ASC`), (3) Alert Type weight (`Calving > Severe Health > Deworming > Health Follow-up > Vaccination > PD > Heat > Post-Calving > Dehorning > Barren > Failed AI > Long-Term Review`). `Retained Placenta 18h` stays **non-dismissible**; snooze/dismiss writes target `dismissed_alerts_archive`. Card anatomy: `8.dp` radius, `16.dp` padding, `4.dp` solid left border, `48.dp` left indicator inside `>=60.dp` hit target (static `16.dp` dot — **zero pulse per Q2=A**, toggling to bulk checkbox on long-press), 3-line center (`[Alert Type]` + tappable `#1E40AF` `[Animal Name]` / tag, due status, pipe metadata), right inline actions (`Snooze`, `Quick Action` bolt, `More Options` — `>=60.dp` hit boxes + `16.dp` separation, wrapping onto a bottom action row on `w360dp` / `>=1.5x` so center text never crushes). Footer `[View All Alerts (N)]` opens `BarnRoutes.ANIMALS` filtered to `Alerts` (or dedicated alerts modal/sheet — zero dangling route). Healthy empty state with green-tinted badge (amber/red in `NIGHT_VISION`). Slice 4/6 alert types remain deferred.
4. **Quick Insights (AI Powered — Gated `"Coming in Slice 6"`):** Placeholder slot for `1–3` rotating cards visually distinct from deterministic alerts via neutral/accent `BarnColors` tint + static Sparkle `<vector>` icon (zero light-purple/blue wash in `NIGHT_VISION`, zero fake insights per Q1=A/Q5=A).
5. **Recent Activities (Last `6` events — Live Slices 1–3):** Reverse-chronological feed from `farm_activities`. `40×40.dp` color-coded static `<vector>` circular icon (Breeding, Health, Finance/`is_auto_generated`, Status — remapped in `NIGHT_VISION`), 3-line block (Line 1 bold type + tappable `#1E40AF` name, Line 2 details e.g. `Cost: ₹200` in `Roboto Mono`, Line 3 `DD/MM/YYYY` timestamp + source badge `MANUAL` / `AUTO`), trailing relative time + chevron. Footer `[View All Activities]`. Empty state with inline outlined CTA (`+ Add Animal / Event`).
6. **Quick Navigation Buttons (`LazyRow` — Live + Gated):** Equal-width `100–120.dp` cards (`32.dp` static `<vector>` icon + `maxLines = 2` non-truncating label) linking to `All Animals`, `Heat`, `AI`, `Calving`, `Vaccination`, `Deworming`, `Health`, `Dehorning (<30d cattle)` *(inline `BREEDING_HEALTH` section deep-links)*, plus gated `"Coming in Slice 4/5"` cards for `Milk` and `Finance`.
7. **Upcoming Events Strip (`7`-Day Horizontal Calendar — Live Slices 2–3):** Slice 2/3 alert due dates only (no fake Slice 4/6 items), ASCII `0–9` dates, static indicator dots/shapes (zero green/blue in `NIGHT_VISION`), tap date filters Section 3 Alerts with clear reset chip.
8. **Quick Stats Column (Gated Slice 4/5):** Today's milk (`L`), revenue (`₹`), and open bills remain explicitly gated `"Coming in Slice 4/5"` (zero invented figures).

### 3.3 `Settings > Dashboard Preferences` & Room `v5 → v6` Persistence Finding
- **Distinct Section:** Kept separate from `Settings > Language & Display`.
- **Controls:**
  - View Mode: `STANDARD` / `COMPACT` (`-30%` spacing) / `ANALYTICS_FOCUS` *(zero fake charts for deferred Slice 4/5 data)*
  - Section Visibility toggles (minimum `2` visible sections enforced)
  - Section Reorder: accessible `>=60.dp` **Up / Down** controls for TalkBack/gloved hands alongside optional drag handle
  - `Show Fertility %` toggle, `Show Species Icons` toggle
  - Alert Carousel count slider (`3–10`, default `6`)
  - `Reset to Default Layout` button
- **Read-Only Schema Finding (`Entities.kt:22–42`, `Room v5`):** `UserPreferencesEntity` uses single-row PK `pref_id = 1` with **no `updated_at` column** (column-scoped `@Query UPDATE` SQL must never reference `updated_at`). It does **not** currently contain `dashboard_layout`, `dashboard_view_mode`, `show_fertility_pct`, `show_species_icons`, `dashboard_alert_count`, `fab_position`, or `fab_context_awareness`. Phase 3 implementation defaults to an additive **`Room v5 → v6` migration** (central `ALL_MIGRATIONS`, `PRAGMA table_info("user_preferences")` idempotency, pre-open `PRAGMA wal_checkpoint(FULL)` + SHA-256 `PRE_ACTION` backup guard matching `Migration3To4`/`Migration4To5`, `5.json`/`6.json` schema parity, and column-scoped `@Query UPDATE` — never full-row `REPLACE`) so preferences travel with local JSON/ZIP backups. Restoring a `v5` JSON/ZIP backup onto `v6` applies backward-compatible defaults: `STANDARD`, default section order, `show_fertility_pct = true`, `show_species_icons = true`, `dashboard_alert_count = 6`, `fab_position = RIGHT`, `fab_context_awareness = true`. (`BarnDisplayCache` remains the non-migrating fallback if `v6` is deferred.)

### 3.4 Mobile Dashboard ASCII Sketch (`< 640.dp`), TestTags & Keys
```text
┌──────────────────────────────────────────────┐
│ [☰]  Dairy Sathi (Good Morning)      [Q][🔔] │  BarnTopHeader (60.dp)
│      ● Offline (Local Room v${SCHEMA_VERSION})│  Read-only subtitle
├──────────────────────────────────────────────┤
│ [!] Alert 19 Banner (conditional >=3/30d)    │
│ ┌─ Herd Summary (2×2 / 6-card ticker) ─────┐ │  Section 1 (live)
│ │ [Cows  42]  [Buffaloes 38]               │ │
│ │ [Heif  20]  [Wean/Calf/Bull 25]          │ │
│ └──────────────────────────────────────────┘ │
│ ┌─ Fertility Summary (3×2) ────────────────┐ │  Section 2 (live)
│ │ [Preg] [Milk] [Dry]                      │ │
│ │ [Open] [Barr] [Heif]                     │ │
│ └──────────────────────────────────────────┘ │
│ ┌─ Alerts & Reminders (Top 6) ─────────────┐ │  Section 3 (live)
│ │ │ ● Calving • Ganga (GJ-101)  [Snz][⚡] │ │
│ │ [View All Alerts (N)]                    │ │
│ └──────────────────────────────────────────┘ │
│ [Quick Insights — Coming in Slice 6]         │  Section 4 (gated)
│ [Recent Activities — last 6]                 │  Section 5 (live)
│ [Quick Nav LazyRow — 10 registers]           │  Section 6 (live + gated)
│ [7-Day Upcoming Events strip]                │  Section 7 (live)
│ [Quick Stats — Coming in Slice 4/5]          │  Section 8 (gated)
│            80.dp FAB scroll buffer           │
└──────────────────────────────────────────────┘
```
- **TestTags (Phase 3):** `DASHBOARD_ALERT_19_BANNER`, `DASHBOARD_SECTION_<id>`, `DASHBOARD_VIEW_ALL_ALERTS`, `DASHBOARD_VIEW_ALL_ACTIVITIES`, `DASHBOARD_EVENT_DAY_<epochDay>`, `SETTINGS_DASHBOARD_PREFS`, `DASHBOARD_REORDER_UP_<id>`, `DASHBOARD_REORDER_DOWN_<id>`, `DASHBOARD_RESET_DEFAULT`.
- **String Key Families (`gu-IN` / `hi-IN` / `en-IN` + `"EN"` chip):** `HOME_SECTION_*`, `HOME_EMPTY_SETUP_CTA`, `HOME_ALERT_19_BANNER`, `HOME_QUICK_INSIGHTS_STUB`, `HOME_QUICK_STATS_STUB`, `SETTINGS_DASHBOARD_*`.

---

## §4. Animal List Screen, Bulk Selection Mode, `OfflineSearchOverlay` Integration & Shimmer Skeletons

### 4.1 Read-Only Codebase Reconciliation (No Parallel List)
- **`AnimalListScreen.kt` (`ui/animals/`):** Already ships `5` sticky tabs (`AnimalTab.ALL_ACTIVE`, `MILKING`, `DRY_PREGNANT`, `CALVES_YOUNG`, `ARCHIVED`) plus a secondary `horizontalScroll` chip row (`Cow/Buffalo`, `Shed`, `Quarantined`, `Withdrawal`). §4 **extends** this single list with the 3-card Quick Stats bar, Bulk Selection Mode, and theme-aware Shimmer Skeletons (zero parallel duplicate screen).
- **`OfflineSearchOverlay.kt` (`ui/search/`):** Already implements `>=2` chars, `300ms` debounce, `60.dp` `CLOSE_BUTTON`, and `AnimalDao.searchFts(farmerId, ftsQuery, limit = 200)` (`Daos.kt:211–218`, `@Fts4` scoped by `animals.farmer_id = :farmerId`). Voice and QR triggers do **not** exist today and remain gated `"Coming in Slice 6"`.
- **`AnimalDao` (`Daos.kt:163`):** `observeByFarmer(farmerId)` filters `status != 'TRASHED'` scoped by `farmer_id`. (`TRASHED` routes to `BarnRoutes.TRASH` 30-day recovery.)

### 4.2 Header, 3-Card Quick Stats Bar & Filter Chips
- **Header (`BarnTopHeader`):** Localized `"Animals List (N)"` dynamic count (`maxLines = 2`, non-truncating, max `2` right slots: `Search` + `Notifications`).
- **3-Card Quick Stats Bar (`UI_FLAT_OK`, `0.dp` elevation, `1.dp` `cardBorder`, `FlowRow` / `stackSingleColumn` at `fontScale >= 1.8f && screenWidthDp < 400`):**
  - `Total`: All non-trashed animals (`status != 'TRASHED'`, `farmer_id`-scoped). Cobalt `#1E40AF` AAA (`SUNLIGHT_FLAT`) / `#FCA5A5`+`#F59E0B` (`NIGHT_VISION`).
  - `Active`: Active herd only (excludes `SOLD`/`DECEASED`/`TRANSFERRED`/`TRASHED`). Green dot/bar/border `#16A34A` + darker AAA text `#14532D` (`SUNLIGHT_FLAT`) / amber-remapped (`NIGHT_VISION`, zero green photons).
  - `Alerts`: Distinct active animals with `>=1` active alert. Red/Orange dot/bar/border `#DC2626`/`#EA580C` + darker AAA text `#991B1B`/`#7C2D12` (`SUNLIGHT_FLAT`) / `#450A0A`/`#FCA5A5` (`NIGHT_VISION`).
  - ASCII `0–9` digits in `Roboto Mono` (`tabular-nums`). Tapping a stat card selects the corresponding filter tab/chip.
- **Filter Chips (`LazyRow`, `heightIn(min = 60.dp)` hit box, `8.dp` radius, `16.dp` horizontal gap buffer for gloved hands):** Reconciles quick-access `[All]`, `[Active]`, `[Pregnant]`, `[Alerts]`, `[Archived]` with existing `AnimalTab` (`MILKING`, `DRY_PREGNANT`, `CALVES_YOUNG`, `ARCHIVED`) and species/shed/safety chips (`Cow/Buffalo`, `Shed`, `Quarantined`, `Withdrawal`). `SOLD`/`DECEASED`/`TRANSFERRED` live under `[Archived]`; `TRASHED` opens `BarnRoutes.TRASH`. All queries remain `farmer_id`-partitioned (`INDEX(farmer_id, status)` target for `EXPLAIN QUERY PLAN`).

### 4.3 Animal List Card Skeleton (`UI_FLAT_OK`, Zero-Truncation, `NIGHT_VISION` Filter)
- **Container:** `>=72.dp` min height (expanding for `80×80.dp` standard or `64×64.dp` compact avatar + `16.dp` padding), `12.dp` radius, `1.dp` `cardBorder`, `0.dp` shadow.
- **Left Avatar (`80×80.dp` / `64×64.dp` circular):** Displays EXIF-stripped local photo (`<200 KB` target / `500 KB` cap) with `colorFilter = LocalBarnColors.current.mediaColorFilter` (`NightVisionRedTintFilter`, `G = 0, B = 0` at 4:00 AM). `ARCHIVED` (`SOLD`/`DECEASED`/`TRANSFERRED`) cards apply subtle muted grayscale photo treatment in `SUNLIGHT_FLAT`, while keeping `NightVisionRedTintFilter` in `NIGHT_VISION`. Fallback uses **static `<vector>` species silhouettes** (Cow, Buffalo, Bull — zero `🐮/🐃/🐂` emojis, zero `material-icons-extended`), with status border ring (amber/crimson in `NIGHT_VISION`).
- **Top-Right Status Indicator (`12.dp` static dot + icon/shape cue):** Red (`Urgent Alert`), Yellow/Amber (`Upcoming`), Green (`Healthy` — amber/neutral in `NIGHT_VISION`), Gray (`Archived`). Non-pulsing per Q2=A.
- **Center (`4` Lines, Zero `...` Truncation on Names/Tags):**
  1. Bold vernacular **Name** (`#1E40AF` Cobalt AAA / `#FCA5A5` Night) + **Tag Number** (`Roboto Mono`, `#374151` / `#FCA5A5`) — wraps cleanly.
  2. `Species • Operational Status • Production Stage` (`BarnStrings`, `1.45–1.6x` Indic line-height, `"EN"` fallback chip if needed).
  3. Dynamic read-time biological state (`"Calving in 45 days | Lact. 3"`, `"Days in Milk: 120"`, `"Age: 18 months"`, or `"Quarantined"` / `"Withdrawal until DD/MM/YYYY"` lock chip).
  4. Last recorded activity summary (`DD/MM/YYYY` + `MANUAL`/`AUTO` source).
- **Gestures & Accessibility:** Tap → `BarnRoutes.ANIMAL_DETAIL`; long-press (`50ms` `BarnHaptics`) → **Bulk Selection Mode**. Any swipe shortcut MUST expose an equivalent non-swipe action button / TalkBack custom semantics action.

### 4.4 Bulk Selection Mode (Safety-Locked Batch Vaccination & Deworming)
- **Contextual Selection Bar:** `Selected: N`, `Select All Visible`, `Clear`, `[✕]` exit (`>=60.dp` hit boxes, zero overflow on `w360dp`). Entry via `1s` long-press (`50ms` `BarnHaptics`) **plus** a visible `[Select]` toolbar/row button for gloved discoverability. Batch writes chunk cleanly (`10–50+` rows per Room `@Transaction`).
- **Allowed MVP Batch Actions (Live Slice 3):** Batch **Vaccination** and Batch **Deworming** ONLY. (Dehorning stays strictly single-animal cattle-calf `14–29d`; mass delete excluded or routed via `PRE_ACTION` backup + `"DELETE"` guard in `TrashScreen`.)
- **Pre-Flight Safety Gate (`PreventiveCareValidators.kt` pure Kotlin, single Room `@Transaction`, `AND farmer_id = :farmerId`, `@Update`/`@Upsert`, never `REPLACE`):** Preview surfaces a **Skipped / Blocked Breakdown** before commit:
  - Exclude `ARCHIVED` (`SOLD`/`DECEASED`/`TRANSFERRED`) & `TRASHED` (`is_deleted = 1`).
  - Verified Slice 3 rules (`PreventiveCareValidators.kt:44–99`): `DiseaseTarget.PPR` hard-blocked for non-`BUFFALO` (`PPR_BUFFALO_ONLY`); `BRUCELLOSIS` checks `hasPriorBrucellosis` (one-time female); `FMD`, `HS`, `BQ`, `LSD`, `RABIES` follow disease-target interval rules.
  - Deworming: `albendazole` (`ignoreCase`) with `reproStatus == ReproStatus.PREGNANT && (daysPostAi == null || daysPostAi < 45)` is caught by the teratogenic safety gate.
  - Flag active-withdrawal / `is_quarantined` animals cleanly.
  - Emit `financial_transactions` `is_auto_generated` rows atomically when cost `> 0L` paise (`Long` integer math).
- **Feedback:** `BarnSnackbarHost` (styled for `NIGHT_VISION`, never unstyled `Toast`).

### 4.5 `OfflineSearchOverlay` Integration (`<50ms`, Voice/QR Gated)
- Reuses `OfflineSearchOverlay.kt`: `300ms` global debounce (`150ms` optional in lightweight pickers), `>=2` chars, `@Fts4` (`contentEntity = AnimalEntity::class`, `minSdk = 26` / 16 KB safe, indexing `previous_tags_json`, excluding `is_deleted = 1`, `LIMIT 200` candidate cap) abugida consonant-skeleton cross-script phonetic search (`gu-IN`/`hi-IN`/`en-IN`) + bounded Levenshtein (`1–2`) fallback across `1,500+` rows (`<50ms` quiet CI/`androidTest` target; deterministic Robolectric verification).
- `60.dp` Clear/Close buttons, `IME` auto-focus, `BarnBottomNavBar` hidden while overlay/keyboard open.
- **Voice Dictation & QR/Barcode Ear-Tag Scan:** Rendered as gated `"Coming in Slice 6"` placeholders (zero fake scanner, zero mic permission in MVP).

### 4.6 Theme-Aware Shimmer Skeleton Cards (`<500ms` Ceiling — Q2=A)
- Displays `5–8` Animal-Card-mirrored skeletons (`12.dp` radius, `1.dp` `cardBorder`, `80×80.dp` left circle, 3 center bars `60%`/`40%`/`80%`, `12.dp` top-right circle) during initial Room load, capped at `<500ms` before showing populated list or Empty State (`72.dp` `+ Add First Animal` CTA).
- **Zero raw hex literals outside `ui/theme/Color.kt` (`COLOR_DRIFT = 0`):** Reads `BarnColors.shimmerBase` and `BarnColors.shimmerHighlight` (`SUNLIGHT_FLAT`: subtle slate sweep; `STANDARD`: subtle indoor sweep; `NIGHT_VISION`: low-glare dark-red `#1A0505` → `#3B0A0A` sweep — never `#F3F4F6` pure-white at 4:00 AM).
- **Reduce Motion Stop Rule:** Stops immediately (`0ms`) to static flat placeholder blocks when `BarnHaptics.isReduceMotionEnabled(context)` (`ANIMATOR_DURATION_SCALE == 0f`) is `true`.

### 4.7 Mobile Animal List ASCII Sketch (`<640.dp`), TestTags & Keys
```text
┌──────────────────────────────────────────────┐
│ [☰]  Animals List (125)              [Q][🔔] │  BarnTopHeader (60.dp)
├──────────────────────────────────────────────┤
│ [Total 125]   [Active 118]   [Alerts 7]      │  3-Card Quick Stats Bar
│ [All] [Active] [Pregnant] [Alerts] [Archived]│  Filter Chips (>=60.dp)
├──────────────────────────────────────────────┤
│ ┌──────────────────────────────────────────┐ │
│ │ (80dp)  Ganga  GJ-101                  ● │ │  Animal Card (0.dp, 1.dp border)
│ │  Cow • Active • Pregnant • Milking       │ │  No ... truncation on name/tag
│ │  Calving in 45 days | Lact. 3            │ │
│ │  Last: 18/12/2026 [AUTO]                 │ │
│ └──────────────────────────────────────────┘ │
│  ... (5–8 Shimmer skeletons <500ms on boot)  │
└──────────────────────────────────────────────┘
```
- **Reused `BarnTestTags` / `AnimalListTestTags`:** `tab(tab)`, `row(animalId)`, `OfflineSearchTestTags.{OVERLAY,SEARCH_INPUT,CLOSE_BUTTON,resultRow}`.
- **New Tags (Phase 3):** `LIST_QUICK_STAT_{TOTAL,ACTIVE,ALERTS}`, `LIST_BULK_BAR`, `LIST_BULK_VACCINATE`, `LIST_BULK_DEWORM`, `LIST_SHIMMER_SKELETON`, `SEARCH_VOICE_STUB`, `SEARCH_QR_STUB`.
- **String Key Families (`gu-IN`/`hi-IN`/`en-IN` + `"EN"` chip):** `LIST_STAT_*`, `LIST_BULK_*`, `LIST_EMPTY_*`, `SEARCH_VOICE_SLICE6_STUB`, `SEARCH_QR_SLICE6_STUB`.
- **Edge Cases:** `0` animals (Empty State + `72.dp` CTA), `0` search results, `ARCHIVED` read-only cards, `1.8x–2.0x` font scaling (`stackSingleColumn`), `NIGHT_VISION` (`G=0, B=0` photo filter + dark-red shimmer).

---

## §5. Individual Animal Profile Sticky Header, 7 Expandable Accordions, Dam/Sire Navigation & Biological Locks

### 5.1 Read-Only Findings (`AnimalDetailScreen.kt` & `Entities.kt`)
- `health_score` (`healthScore: Int = 100`) **is persisted** on `AnimalEntity` (`Entities.kt:159`, `Room v5`).
- **Mandatory Phase 3 Fix:** `AnimalDetailScreen.kt:324–340` currently hardcodes `healthScore = 100` and passes `0` counts / `0L` cost / `emptyList()` to `AnimalProfileCard5HealthTimeline`. Phase 3 replaces those literals with live `animal.healthScore` and `HealthRepository` data.
- Existing `AnimalDetailTestTags` (`CARD_IDENTITY`, `CARD_AGE_ACQUISITION`, `CARD_LINEAGE`, `CARD_SHED`, `CARD_REPRO`, `CARD_HEALTH_SAFETY`, `CARD_TAG_TIMELINE`, `DEHORNING_BADGE`, `ARCHIVED_BANNER`, `DELETE_BUTTON`) are preserved and mapped cleanly onto the 7 expandable accordions below.

### 5.2 Sticky Compact Header, Stats Grid & Lock Banners (`UI_FLAT_OK`, `0.dp` Elevation)
- **Header:** Renders beneath `BarnTopHeader` (`60.dp`, left `←` Back, center `"Ganga (GJ-101)"` non-truncating title, max `2` right slots `Search` + `Notifications`). Collapses gracefully on scroll so `w360dp` at `1.8x–2.0x` font scaling retains vertical reading room.
- **Identity Row:** `80×80.dp` tappable circular avatar (`mediaColorFilter` `G = 0, B = 0` in `NIGHT_VISION`, muted grayscale if `ARCHIVED` in `SUNLIGHT_FLAT`, static `<vector>` species fallback; tap opens full-screen photo viewer which auto-hides `BarnBottomNavBar`). `24.sp` bold Name (zero `...` truncation), `18.sp` `Roboto Mono` copyable Tag (`BarnSnackbarHost` confirmation; localized `"Untagged"` fallback), Species/Breed/Sex/Age subtitle (`ACTUAL` / `AGE_GROUP` / `LACTATION` estimator + `REFINED` post-first-calving).
- **Stats Grid (`4-col` `>=640.dp` / `2×2` mobile, `stackSingleColumn` at `fontScale >= 1.8f && screenWidthDp < 400`):** `Status`, `Production Stage` (`"N/A - Male"` / hidden for `Sex.MALE`), `Lactation #` (`"Not Bred"` / hidden for `Sex.MALE`), `Group / Shed`.
- **Status & Safety Lock Banners:**
  - `ARCHIVED` (`SOLD`/`DECEASED`/`TRANSFERRED`): muted avatar (`NightVisionRedTintFilter` in Night), badge (showing sale `₹` strictly from live DB rows if recorded), read-only banner (`"This animal is [Status]. Restore to Active to add new records."`), mutating actions blocked; actions limited to View / Limited Edit / Restore to Active (prompting review of auto-generated Sale Income row) / Delete Permanently (`PRE_ACTION` backup + `"DELETE"` or exact `tag_number` typing).
  - `TRASHED` (`is_deleted = 1`): read-only banner + remaining days until 30-day purge + Restore action.
  - Active `is_quarantined` banner (static `<vector>` biosecurity icon — zero `☣️` emoji per `Q5=A`; blocks Sale/Transfer), Active Milk/Meat Withdrawal countdown banner (`withdrawal_end_epoch_day` + `meat_withdrawal_until_epoch_day` at `23:59:59` safe-date boundary; `Sold = 0`, `WITHDRAWAL_CALF_FEED_OVERRIDE` warning, treatment-record delete lock, automatic **Withdrawal Expiry Release Alert** when `todayEpochDay > withdrawal_end_epoch_day`), `7-day Purchased Grace Period` / `is_grandfathered` / `Needs Review` badge, and `14–29d` cattle-calf Dehorning badge (`Species.BUFFALO` & `>=30d` hard-blocked).

### 5.3 All 7 Expandable Accordion Cards (`heightIn(min = 60.dp)` Headers, `0ms` / Reduce-Motion-Safe Expand)
1. **Card 1 — Current Status (`CARD_IDENTITY` / Chameleon Card, Default Open):** Pure Kotlin read-time math adapting by state:
   - *Milking:* `DIM` color-coded (`0–100` / `101–200` / `201+`, AAA tokens; amber/crimson in `NIGHT_VISION`), last calving (`DD/MM/YYYY`); **7d avg yield (`L`)** gated `"Coming in Slice 4"`.
   - *Pregnant:* ECD countdown (`280d` Cow / `310d` Buffalo), AI date, PD `POSITIVE`, flat `0.dp` dry-period progress bar (`ECD - 75d` Cow / `- 90d` Buffalo; `60d`/`45d` 3-phase Dry-Off thresholds live in `user_preferences`).
   - *Open:* Days Open (red `>120d`), Next Expected Heat (Slice 2 WMA prediction).
   - *Calf / Weaner / Male:* `DailyLifeClock` integer `ageDays`, weaning countdown (`210d`), Dehorning status (`14–29d` cattle-only / blocked Buffalo & `>=30d`), weight only if recorded.
   - Context-aware quick-action buttons (`>=60.dp`, `16.dp` gaps, filtered by §2.4 biological matrix).
2. **Card 2 — Active Alerts (Conditional: hidden if `0`, auto-expanded if `>0`):** Up to `5` priority-bordered mini-cards (deterministic 3-factor sort, static `16.dp` dot — zero pulse per Q2=A), inline Quick Action (`⚡`) + Snooze (`Retained Placenta 18h` non-dismissible; writes to `dismissed_alerts_archive`) + `[View All Alerts]`.
3. **Card 3 — Basic Information (`CARD_AGE_ACQUISITION` / `CARD_LINEAGE` / `CARD_SHED`, Default Collapsed):** DOB (`dob_source` tilde + confidence dots: `actual`, `age_group_estimate`, `lactation_estimate`), Breed, Color/Markings, Weight, Origin (`BORN`/`PURCHASED` + grace status), `5`-photo gallery default (`1–10` configurable), `previous_tags_json` Replace-Tag history, Notes, copyable Tag, and **tappable Dam (`mother_id`) & Sire (`father_id`) links** navigating to `ANIMAL_DETAIL/{parentId}` (external semen/bull codes in `father_id` render as read-only muted text; `farmer_id`-isolated; `launchSingleTop` / bounded back-stack guard against `Dam → Daughter → Dam` loops).
4. **Card 4 — Breeding History (`CARD_REPRO`, Default Collapsed; hidden / `"N/A - Male"` for `Sex.MALE`):** Summary (`X calvings • Y% success • Last calved DD/MM/YYYY`), `4`-stat grid (`Total AIs`, `Successful`, `Success Rate`, `Calves Born`), Repeat Breeder banner (`>=3` consecutive failed AIs), last `5` events (`pd_result` locks `POSITIVE` as notes-only with delete blocked once linked to `calving_records`), `[View Complete Breeding History]` deep-linking into `BREEDING_HEALTH` filtered to this animal.
5. **Card 5 — Health History (`CARD_HEALTH_SAFETY`, Default Collapsed — Mandatory Live Binding Fix):** Binds live `animal.healthScore` + `HealthRepository` counts (Vaccinations, Dewormings, Dehornings, Mastitis/Clinical Issues, **Total Health Cost in `Long` paise formatted `₹` via `Roboto Mono` + `Inter`**). Tiers (`0–100`): `90–100` Excellent, `75–89` Good/Fair, `<75` Poor / Attention Needed, `<50` Culling/Vet Review flag — with text/icon cues for color-blindness & `NIGHT_VISION`. Flat `0.dp` `Canvas` circular Health Score gauge (no shadows; red/amber arc in `NIGHT_VISION`, zero blue/green). Spec point deductions (`-20` Active Illness, `-15` Chronic, `-5` Recent `<30d`, `-10` per Overdue Mandatory Vaccine, `-5` Overdue Deworming, `-5` `>3` episodes/12m — verify exact formula weights in `domain/` during Phase 3). Last `5` health events, `[View Complete Health History]`, and gated `"Coming in Slice 6"` AI Health Insights slot. *(Verify Brucellosis `government_reporting_done` + vet `quarantine_end_date` clearance in `Room v5` vs. deferred during Phase 3.)*
6. **Card 6 — Offspring (Conditional: hidden if `0` calves, Default Collapsed):** `M/F` breakdown (ASCII `0–9`), tappable Offspring mini-cards (`farmer_id`-scoped query on `mother_id`/`father_id`) with active/sold/deceased/trashed badges, and gated `"Coming in Slice 6"` `[Genetic Performance Analysis]` slot.
7. **Card 7 — Activities Timeline (`CARD_TAG_TIMELINE`, Default Collapsed):** Filter chips (`[All]`, `[Health]`, `[Breeding]`, `[Financial]` *Slice 2/3 `is_auto_generated` rows only — resist direct/bulk deletion*, `[Status]`, `>=60.dp`), date-grouped feed (`DD/MM/YYYY` + `MANUAL`/`AUTO`), paged loading (`20–50`/page for `<100ms` render & 60fps), `[View All Activities for This Animal]`.

### 5.4 Profile Identity & Destructive Guards
- **Replace Tag Flow:** Ear tag is immutable inline; Replace Tag validates `^[A-Z0-9-]+$` (max `20` chars, `ON_BLUR` uniqueness check, archived soft-confirm, `TrashedTagCollision` restore prompt), atomically appends old tag to `previous_tags_json`, and syncs `animals_fts`.
- **Delete / Soft-Delete Entry:** `"Archive Instead"` warning with linked record counts + `"DELETE"` / exact `tag_number` typing confirmation + `PRE_ACTION` backup + `30`-day `deletion_metadata` soft-delete. *(Undo Snackbar duration `3s` vs. `10s` reconciled in §6.)*

### 5.5 Mobile Profile ASCII Sketch (`<640.dp`), TestTags & Keys
```text
┌──────────────────────────────────────────────┐
│ [←]  Ganga (GJ-101)                  [Q][🔔] │  BarnTopHeader (60.dp)
├──────────────────────────────────────────────┤
│ (80dp) Ganga   GJ-101 [Copy]                 │  Sticky Compact Header
│        Cow • Gir • Female • 4y 2m (ACTUAL)   │
│  [Active] [Pregnant] [Lact. 3] [Shed A]      │  2×2 Stats Grid
│ [!] Lock Banner (if Quarantined/Withdrawal)  │
├──────────────────────────────────────────────┤
│ [▾] 1. Current Status (Default Open)         │
│ [▾] 2. Active Alerts (auto-open if >0)       │
│ [▸] 3. Basic Info & Dam/Sire Links           │
│ [▸] 4. Breeding History (hidden if Male)     │
│ [▸] 5. Health History (Live Score + ₹ Cost)  │
│ [▸] 6. Offspring (hidden if 0)               │
│ [▸] 7. Activities Timeline (paged 20–50)     │
│            80.dp FAB scroll buffer           │
└──────────────────────────────────────────────┘
```
- **Reused `AnimalDetailTestTags`:** `CARD_IDENTITY`, `CARD_AGE_ACQUISITION`, `CARD_LINEAGE`, `CARD_SHED`, `CARD_REPRO`, `CARD_HEALTH_SAFETY`, `CARD_TAG_TIMELINE`, `DEHORNING_BADGE`, `ARCHIVED_BANNER`, `DELETE_BUTTON`.
- **New Tags (Phase 3):** `PROFILE_STICKY_HEADER`, `PROFILE_AVATAR_FULLSCREEN`, `PROFILE_COPY_TAG`, `PROFILE_DAM_LINK`, `PROFILE_SIRE_LINK`, `PROFILE_HEALTH_GAUGE`, `PROFILE_OFFSPRING_CARD_<id>`, `PROFILE_REPLACE_TAG_BUTTON`.
- **String Key Families (`gu-IN`/`hi-IN`/`en-IN` + `"EN"` chip):** `PROFILE_TAB_*`, `PROFILE_LOCK_*`, `PROFILE_REPLACE_TAG_*`, `PROFILE_DELETE_CONFIRM_*`, `PROFILE_AI_INSIGHTS_STUB`, `PROFILE_GENETIC_ANALYSIS_STUB`.
- **Edge Cases:** `Sex.MALE`, `ARCHIVED`, `TRASHED`, active withdrawal/quarantine, external/null Dam/Sire, `0` offspring, `1.8x–2.0x` font scaling (`stackSingleColumn`), `NIGHT_VISION` (`G=0, B=0` photo filter + flat red/amber gauge).

---

## §6. Alert Detail Modal, Toasts/Undo, Theme/Indic/Accessibility Matrix & Phase 2A Readiness

### 6.1 `AlertDetailModal` (Bottom Sheet Mobile / Centered Dialog Tablet)
- **Geometry & Flat Surface (`UI_FLAT_OK`, `0.dp` Elevation):** Bottom-sliding modal on `<640.dp` (`90%` width / safe margins, `16.dp` top radius); centered dialog (`500.dp` max width) on `>=640.dp`. `2.dp` `structuralBorder` / priority border, `navigationBarsPadding()` + `imePadding()`.
- **Unified Scrim (`Q6=B`):** Uses **`BarnColors.modalScrim` (`0.80f`)** defined once in `ui/theme/Color.kt` (matching `QuickActionsSheet`; zero raw `#00000099` literal, `COLOR_DRIFT = 0`).
- **Header & Content:** `24.dp` static priority dot (non-pulsing per `Q2=A` + icon/shape cue for color-blindness & `NIGHT_VISION`), `20.sp` bold localized title (`maxLines = 2`, zero truncation), `>=60.dp` Close (`✕`) button. Body shows tappable animal `Name (Tag)` (`#1E40AF` Cobalt AAA / `#FCA5A5` Night), read-time due/overdue status (`DD/MM/YYYY`), pipe metadata, and rule context (`Retained Placenta 18h`, active withdrawal safe date, `Albendazole <45d`, `Alert 14` severe health, Brucellosis reporting lock if modeled).
- **Actions (`>=60.dp` hit boxes, `72.dp` primary CTA, `16.dp` gaps):** `[Quick Action]`, `[Snooze 1d / 3d / 7d]`, and `[Dismiss with Reason]` (writes permitted dismissals to `dismissed_alerts_archive`, `365d` retention).
  - **Non-Dismissible Locks:** Hide/disable Dismiss for `Retained Placenta 18h`, `Alert 14` (severe health, no treatment `24h`, repeats `12h`), `Alert 7` (Deworming — snooze-only for Females, dismissible for Males), and active Milk Withdrawal safety banner. `Alert 6` (Vaccination) is the only health alert permitting permanent cycle dismissal.
- **Dismissal & A11y:** Close button, scrim tap, swipe-down (with non-swipe button equivalent), Android Back. TalkBack focus moves to modal title on open and returns to trigger card on close.

### 6.2 `BarnSnackbarHost` (Toasts / Snackbars & Reconciled Undo Timing)
- Zero unstyled OS `Toast` calls; all transient notices route through `BarnSnackbarHost` (`0.dp` elevation, `2.dp` solid border, `#1A0505` / `#7F1D1D` / `#FCA5A5` in `NIGHT_VISION`, high-contrast flat surface in `SUNLIGHT_FLAT`).
- **Positioning:** Anchored above `BarnBottomNavBar` + `navigationBarsPadding()`, clearing `ContextAwareFab` dynamically.
- **Reconciled Auto-Dismiss Timing:**
  - Standard info (tag copied, draft saved, theme switched, stub notice): **`3s` (`3,000ms`)**.
  - Reversible mutation / destructive `[UNDO]` (soft-delete to 30-day Trash or alert snooze/dismiss): **`8–10s`** (respects `AccessibilityManager.getRecommendedTimeoutMillis` for TalkBack, `>=60.dp` inline `[UNDO]`). Distinct from **`24h` Edit Undo** (`edit_history`) and **`30d` Soft-Delete Trash** (`deletion_metadata`).
- **Queue Rule:** One visible Snackbar at a time; incoming low-priority info notices never silently overwrite an active destructive `[UNDO]`.

### 6.3 Consolidated Theme, Typography, Indic Script & Accessibility Matrix

| Token / Rule | `SUNLIGHT_FLAT` (`06:00–20:00`) | `STANDARD` (Indoor/Office) | `NIGHT_VISION` (`04:00–06:00` / Manual) |
| :--- | :--- | :--- | :--- |
| **Canvas** | `#F1F5F9` | `STANDARD` neutral canvas | `#000000` (OLED black) |
| **Outer Card / Inner KPI** | `#FFFFFF` / `#F8FAFC` tinted | Neutral surface / subtle tile | `#1A0505` / `#260909` |
| **Borders** | `1.dp` `#CBD5E1` / `2.dp` `#111827` | `1.dp` subtle / `2.dp` outline | `1–2.dp` `#7F1D1D` / `#F59E0B` |
| **Primary / Secondary Text** | `#111827` / `#374151` *(zero `#9CA3AF`)* | Dark neutral / muted neutral | `#FCA5A5` (`>=9.8:1` AAA) |
| **Brand Accent** | `#1E40AF` Cobalt (`8.72:1` AAA) | `#1E40AF` Cobalt | `#F59E0B` Amber |
| **Primary Save CTA** | `#111827` fill / `#FFFFFF` text | `#1E40AF` fill / `#FFFFFF` text | `#F59E0B` fill / `#000000` text |
| **Shimmer (`Color.kt`)** | `shimmerBase` / `shimmerHighlight` slate | Indoor neutral sweep | `#1A0505` → `#3B0A0A` *(zero `#F3F4F6`)* |
| **Unified Scrim** | `BarnColors.modalScrim` (`0.80f`) | `BarnColors.modalScrim` (`0.80f`) | `BarnColors.modalScrim` (`0.80f`) |
| **Media Filter** | None *(grayscale on `ARCHIVED`)* | None | `NightVisionRedTintFilter` (`G=0, B=0`) |
| **Elevation** | `0.dp` | `0.dp` | `0.dp` |

- **Typography & Indic:** `Inter` + `Noto Sans Gujarati` + `Noto Sans Devanagari` + `Roboto Mono v3.001` (`SIL OFL 1.1`, `tabular-nums`, `Inter` `₹` `U+20B9` chaining), `1.45–1.6x` line-height, `+30%` horizontal buffer, ASCII `0–9` numerals, `₹1,50,000`, `DD/MM/YYYY`, `L`/`kg`, `gu-IN` → `hi-IN` → `en-IN` + `"EN"` chip, `1.0x / 1.5x / 1.8x / 2.0x` font scaling (`min(fontScale, 1.5f)` bottom-nav clamp, `stackSingleColumn` at `>=1.8f && <400.dp`).
- **Accessibility:** `>=60.dp` targets (`72.dp` CTAs, `16.dp` gaps), color + icon + text on all statuses/alerts/health tiers, non-swipe alternatives, `>=60.dp` Up/Down Dashboard reorder buttons, `BarnHaptics` (`VIBRATE` + `hasVibrator()` + `ANIMATOR_DURATION_SCALE == 0f` stopping shimmer/transitions to `0ms`).

### 6.4 Consolidated Performance, Security & Multi-Tenant Checklists

| Budget / Gate | Target | Certification Environment |
| :--- | :--- | :--- |
| Draft write (`form_drafts`) | `< 10ms` median | Quiet CI / `androidTest` *(ARM64 Robolectric: `n=11, warmup=3`, `min<10`, `med<20`, `max<250`)* |
| `@Fts4` search (`1,500+` rows, `LIMIT 200`) | `< 50ms` | Quiet CI / `androidTest` *(Robolectric checks deterministic query paths)* |
| Screen / locale hot-swap | `< 100ms` | Quiet CI / `androidTest` |
| Cached Dashboard Room render | `< 300ms` | Quiet CI / `androidTest` |
| Shimmer skeleton ceiling | `< 500ms` | UI state transition cap |

- **Security / Room:** `AND farmer_id = :farmerId` on list + single-row `getById` DAOs; `OnConflictStrategy.ABORT` + `@Update`/`@Upsert` (zero `REPLACE` on FK-parents); `PRE_ACTION` `PRAGMA wal_checkpoint(FULL)` + SHA-256 backup before `v5 → v6`; `FLAG_SECURE` when App Lock enabled.

### 6.5 ASCII Wireframe (`AlertDetailModal` + `BarnSnackbarHost`), TestTags & Phase 2A Readiness
```text
┌──────────────────────────────────────────────┐
│  (dimmed background: modalScrim = 0.80f)     │
│  ┌────────────────────────────────────────┐  │
│  │ ● [Icon] Calving Overdue          [✕]  │  │  AlertDetailModal (16.dp top radius,
│  │          Ganga (GJ-101)                │  │  0.dp, 2.dp border, 90% width mobile /
│  │          Due: 18/12/2026 | Lact. 3     │  │  500.dp max tablet)
│  │  [   Quick Action (72.dp CTA)       ]  │  │
│  │  [Snooze 1d/3d/7d]  [Dismiss*]         │  │  *hidden if non-dismissible
│  └────────────────────────────────────────┘  │
│ ┌──────────────────────────────────────────┐ │
│ │ Tag copied • GJ-101             [UNDO]   │ │  BarnSnackbarHost (3s info / 8–10s undo)
│ └──────────────────────────────────────────┘ │
├──────────────────────────────────────────────┤
│ [Home] [Animals•] [Breed/Hlth] [Settings]    │  BarnBottomNavBar (60.dp)
└──────────────────────────────────────────────┘
```
- **TestTags (`BarnTestTags`, Phase 3):** `ALERT_DETAIL_MODAL`, `ALERT_DETAIL_CLOSE`, `ALERT_DETAIL_QUICK_ACTION`, `ALERT_DETAIL_SNOOZE_<days>`, `ALERT_DETAIL_DISMISS`, `SNACKBAR_HOST`, `SNACKBAR_UNDO`.
- **String Key Families (`gu-IN`/`hi-IN`/`en-IN` + `"EN"` chip):** `ALERT_MODAL_*`, `SNACKBAR_*`.
- **Phase 2A Stateless Goldfish Readiness Summary:**
  - *Bundled Phase 3 items:* `Room v5 → v6` additive `user_preferences` migration (`pref_id = 1`, no `updated_at`, `5.json`/`6.json`, `ALL_MIGRATIONS`, `v5` restore defaults), `BarnNavGraph.kt:62` `isReadOnlyStub = true` cleanup, `AnimalDetailScreen.kt:324–340` live `animal.healthScore` + `AnimalProfileCard5HealthTimeline` binding.
  - *8 Attack Surfaces for `/egm:egm-review`:* (1) `v5 → v6` backup/restore round-trip & missing `updated_at`; (2) dynamic FAB clearance under `IME` + gesture/3-button nav + `LARGE` `64.dp` FAB; (3) bulk selection partial-failure atomicity & `farmer_id` scoping; (4) `Dam → Daughter → Dam` back-stack loops; (5) `w360dp @ 2.0x` sticky header collapse height; (6) `AlertDetailModal` non-dismissible bypass paths; (7) `NIGHT_VISION` photon-leak audit on shimmer/gauge/snackbar/photos; (8) `3s` vs. `8–10s` Snackbar queue starvation.
  - *Deferred Slice 4–6 & Proposed `GLOSSARY.md` Terms:* Listed in §1.3 & §1.5 (`GLOSSARY.md` left untouched during Phase 1).

---

## Phase 2B Resolution Log (`F-01`–`F-12`)

| ID | Severity | Resolution Applied |
| :--- | :--- | :--- |
| **F-01** | `[BLOCKER]` | `LocalBackupManager` expanded to export/restore `user_preferences` (`pref_id = 1`) via column-scoped `@Query UPDATE` (never `REPLACE`) with older-backup fallback defaults; `DisplayPreferenceStore` (`writeMutex` + `mutationVersion`) remains single coordinator (`T01`). |
| **F-02** | `[BLOCKER]` | Add `AND farmer_id = :farmerId` to `AnimalDao.{getById,observeById,updateStatus,restoreActive,replaceTagFields}` and update all callers/tests (`T02`). |
| **F-03** | `[MAJOR]` | Extract central `DairySathiDatabase.ALL_MIGRATIONS: Array<Migration>` reused by `Room.databaseBuilder` and all migration tests (`T01`). |
| **F-04** | `[MAJOR]` | Include `fab_position` (`'RIGHT'`) and `fab_context_awareness` (`1`) in `Room v5 → v6`; removed "deferred" wording in `§2.4` (`T01`, `T04`). |
| **F-05** | `[MAJOR]` | Replace `BREEDING_STUB`/`HEALTH_STUB` in `BarnScaffold.kt:410–411`, clear `isReadOnlyStub = true` at `BarnNavGraph.kt:62`, and update `QuickActionsSheet` from `GridCells.Fixed(2)` to `3`-col mobile / `4`-col tablet / `2`-col at `fontScale >= 1.8f && width < 400.dp` (`T03`). |
| **F-06** | `[MAJOR]` | Bind live `animal.healthScore` + `HealthRepository` timeline + filtered `onQuickLogHealth` at `AnimalDetailScreen.kt:324–343`; replace `launchSingleTop` lineage with `popBackStack` / max `<=5` hops loop guard (`T06`). |
| **F-07** | `[MINOR]` | Distinguished backup JSON semver `schema_version` (`"3.2.0"` → `"3.3.0"`) from Room `SCHEMA_VERSION` (`5 → 6`); aligned checkpoint pragma to **`PRAGMA wal_checkpoint(TRUNCATE)`** matching `Migration3To4.kt:313` & `LocalBackupManager.kt:44` (`T01`). |
| **F-08** | `[MINOR]` | Clarified `Scaffold.floatingActionButton` offsets above `bottomBar` + `navigationBarsPadding()`; `ContextAwareFab` applies only `BarnDimens.FabBarClearance` (`16.dp`) — zero double-padding (`T03`). |
| **F-09** | `[MINOR]` | Sticky Profile header collapse ceiling locks `>=50%` accordion viewport height at `w360dp @ 2.0x` (stats grid scrolls away; compact `Name (Tag)` pins) (`T06`). |
| **F-10** | `[MINOR]` | Scrim tap, swipe-down, and Back only close `AlertDetailModal` UI; non-dismissible locks enforced in both UI and `domain/`/`repository` dismissal logic (`T02`, `T07`). |
| **F-11** | `[MINOR]` | `BarnSnackbarController` priority wrapper (`INFO` `3s` dropped/deferred while `UNDO` `8–10s` active) + `AccessibilityManager.getRecommendedTimeoutMillis(ms, FLAG_CONTENT_TEXT or FLAG_CONTENT_CONTROLS)` (`T03`). |
| **F-12** | `[MINOR]` | Disambiguated count copy in `BarnStrings`: Dashboard `"Active Herd"` excludes `ARCHIVED`/`TRASHED`; Animal List `"Total"` = all non-trashed vs. `"Active"` = active herd vs. `"Alerts"` = distinct active animals with `>=1` alert (`T04`, `T05`). |
