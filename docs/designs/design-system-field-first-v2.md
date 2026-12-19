# Dairy Sathi — Field-First Design System v2 (Delta Spec)

> **Status:** **Merged to `master` @ `aefa5dd` (Phase 7 archived)** *(17/17 Phase 2A findings resolved; Phase 3 `T01`–`T06`, Phase 4 `63770c6`, Phase 5 Path B waived `PENDING_DEVICE`, Phase 6 uncached `38` suites / `230` tests passed; see [design-system-field-first-v2-contracts.md](design-system-field-first-v2-contracts.md) & [design-system-v2/](../tickets/design-system-v2/README.md))*  
> **Baseline:** `feat/home-dashboard-visual-polish` @ `c814ed8` (`Room v5`, `DairySathiDatabase`)  
> **Package:** `com.vghost.dairysathiapp` | **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`  
> **Planned Sections:** §1 Scope, Locked Decisions, Persistence & Refactor Map → §2 3-Mode Adaptive Theme Engine & Clock Schedule → §3 `Color.kt` Semantic & AAA Contrast Tokens → §4 `Typography.kt`, Bundled `res/font/*.ttf` & `1.0x/1.5x/2.0x` Scaling → §5 `Dimens.kt`, Gloved Ergonomics, Chrome & `Settings > Language & Display` → §6 Visual Proof, Test Updates & Phase 2 Contracts

---

## Section 1: Scope, Locked Decisions, Persistence & Layer Migration Map

### 1.1 Scope & Non-Compromise Principles
Field-First Design System v2 upgrades Dairy Sathi's presentation layer from monolithic [BarnTheme.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/java/com/vghost/dairysathiapp/ui/theme/BarnTheme.kt) tokens into a modular, zero-flicker, 3-mode barn-ergonomic design system split across `Color.kt`, `Typography.kt`, `Dimens.kt`, and `DairySathiTheme` (`BarnTheme` alias/entry), while **preserving and extending** existing contracts:
- **Zero Parallel Competing Theme:** Refactor/extend existing `LocalBarnColors`, `BarnColors`, `BarnTypography`, `BarnDimens`, `BarnScaffold`, and `BarnStrings` in place so all already-built Slice 1–3 screens (`Home`, `Animals`, `AnimalDetail`, `AnimalForm`, `BreedingHub`, `Heat/AI/PD/Calving`, `HealthHub`, `Vaccination/Deworming/Dehorning/Treatment/Mastitis/EVP`, `Settings`, `AppLock`, `Onboarding`, `Trash`) inherit v2 tokens seamlessly without dual `CompositionLocal` trees.
- **No Unwired Code Churn in Phase 1:** Strictly documentation in `docs/`; zero `.kt`, `.xml`, `.toml`, or `.gradle.kts` edits during spec drafting.
- **Preserved Hard Invariants (`CONSTRAINTS.md` §§1–8):**
  - `domain/` stays pure Kotlin (`ZERO_ANDROID_IMPORTS`).
  - `ui/` stays `0.dp` shadow-free with `0` `.shadow(` or `.px(` literals (`UI_FLAT_OK`).
  - Offline-first `₹0` budget; LTR layout locked (`LayoutDirection.Ltr`).
  - Gujarati (`gu-IN`), Hindi (`hi-IN`), and English (`en-IN`) routed 100% through `BarnStrings` + inline `"EN"` fallback chip.

### 1.2 Locked Architectural Decisions (Q1–Q7)
| Decision | Locked Choice | Design Consequence |
| :--- | :--- | :--- |
| **Q1. Persistence** | Room `user_preferences` (sync/backup truth) + Jetpack `androidx.datastore:datastore-preferences` (zero-flicker launch cache, mirrored on write) | Eliminates `initial = null` startup theme flash in `MainActivity`; preserves existing Room backup/restore (`LocalBackupManager`, `DriveUploadWorker`, `DailyBackupWorker`) without breaking schema backup parity. Adding DataStore dependency requires explicit approval at Phase 3. |
| **Q2. Night Vision Palette** | `#000000` OLED canvas, `#1A0505` cards, `#FCA5A5` primary/secondary text (`10.36:1`–`11.06:1` AAA), `#7F1D1D` borders, `#F59E0B` Amber FAB/CTA (`#000000` text, `9.78:1` AAA) | Restricts `#EF4444` (`~5.6:1`), `#FF3333` (`~5.8:1`), `#CC0000` (`~3.6:1`), and `#991B1B` (`~2.5:1`) strictly to large display icons, borders, and severity fills (never small body text). |
| **Q3. Sunlight CTAs & FAB** | `#111827` (`#FFFFFF` text, `~17.7:1` AAA) for `72.dp` form CTAs; upgrade Sunlight primary accent & FAB from `#2563EB` (`~5.2:1`) to **`#1E40AF`** (`#FFFFFF` icon/text, `~8.7:1` AAA); reserve **`#F97316`** (`#000000` text, `~7.5:1` AAA) for high-urgency orange actions | Eliminates AA-only (`5.2:1`) contrast gap on `ContextAwareFab` (`BarnScaffold.kt`) and primary home accents while retaining `#111827` form submit CTAs locked by `CONSTRAINTS.md` §6. |
| **Q4. `STANDARD` Elevation** | Shadow-free everywhere (`0.dp` elevation, `1.dp` `#E5E7EB`/`#CBD5E1` borders + tonal fills) | Keeps `UI_FLAT_OK` (`0` `.shadow(` literals) strict with zero conditional elevation escapes. |
| **Q5. Auto-Schedule & Header Toggle** | `04:00–05:59` → `NIGHT_VISION`, `06:00–19:59` → `SUNLIGHT_FLAT`, `20:00–03:59` → `STANDARD`; `BarnTopHeader` capped at `2` right slots (`Search` + `Notifications`) | Manual theme override (and quick Sun/Moon/Auto switch) lives in `Settings > Language & Display` plus `QuickActionsSheet` / Drawer header, protecting `360dp` Indic title space in the `60.dp` header. |
| **Q6. Bottom Nav & Settings** | Keep 4-tab `60.dp` MVP `BarnBottomNavBar` (5-tab ready via `List<BottomNavDestination>`, zero placeholder tabs); unify/localize under `Settings > Language & Display` | Avoids dead tabs before Slice 4/5 Milk & Ledger implementation while replacing raw English `"Theme, Language & Controls"` / `mode.name` strings in `SettingsScreen.kt` with `BarnStrings` keys. |
| **Q7. Fonts & Scale Ceiling** | Bundle `Inter`, `Roboto Mono`, `Noto Sans Gujarati`, `Noto Sans Devanagari` `.ttf` assets in `res/font/` with deterministic fallback; raise visual proof ceiling to **`1.0x`, `1.5x`, `2.0x`** `fontScale` | Guarantees consistent Indic matra rendering and tabular monospace numerals across OEMs; `>= 1.5x` multi-control rows wrap cleanly via `FlowRow`. |

### 1.3 Persistence Contract: Room Truth + DataStore Launch Cache
1. **Why Dual-Layer Sync (Not DataStore-Only):**
   - `DairySathiDatabase` (`user_preferences`, `pref_id = 1`) is already wired into `RoomOnboardingRepository`, `RoomAppLockRepository`, `SettingsViewModel`, `DailyBackupWorker`, `DriveUploadWorker`, and `LocalBackupManager`. Moving display preferences out of Room would fragment backup/restore exports and onboarding initialization.
   - However, `MainActivity.kt` currently collects `onboardingRepo.observePreferences().collectAsState(initial = null)`, which renders the first frame using hardcoded `BarnThemeMode.SUNLIGHT_FLAT` until Room finishes async disk I/O — causing a bright white flash when launching at 04:00 AM in `NIGHT_VISION`.
2. **Write & Read Path:**
   - **Canonical Write:** Every preference change (`themeMode` / `BarnThemePreference`, `localeCode`, `fabSize`, `formMode`, `onboardingCompleted`) writes to Room `user_preferences` first via column-scoped `@Query UPDATE` (preserving atomic `UserPreferencesDao` + backup fidelity without full-row `REPLACE` clobbering) and immediately mirrors display-bootstrap keys (`theme_preference`, `locale_code`, `fab_size`, `form_mode`, `onboarding_completed`) to `BarnDisplayCache` (`DataStore<Preferences>`).
   - **Bootstrap Read (Zero-Flicker):** `MainActivity.onCreate` resolves the initial synchronous snapshot from `BarnDisplayCache` before `setContent` renders frame 1 (bounded `Dispatchers.IO` read) and seeds `onboardingCompleted`, preventing both frame-1 theme flashes and 1-frame `OnboardingScreen` flashes.
   - **Backfill & DB Reconciliation:** On first upgrade (when DataStore is empty but Room `user_preferences` exists) and after any factory reset or DB preference sync, `DisplayCacheSynchronizer.reconcileFromDb()` re-hydrates `BarnDisplayCache` from Room `user_preferences`. (`LocalBackupManager` exports/restores `sheds` and `animals` only and keeps its existing `3.2.0` backup schema unchanged in this slice.)
   - **No Room Migration Required for `theme_mode`:** `UserPreferencesEntity.theme_mode` is already `TEXT NOT NULL DEFAULT 'SUNLIGHT_FLAT'`. Storing `"AUTO_SCHEDULE"`, `"SUNLIGHT_FLAT"`, `"NIGHT_VISION"`, or `"STANDARD"` in `theme_mode` (with `"AUTO"` supported as read alias per §2.1) reuses the existing column cleanly without altering `5.json` (fresh onboarding defaults to `"AUTO_SCHEDULE"`, reconciled consistently).

### 1.4 Existing Codebase Refactor & Compatibility Map
| Existing Artifact | Current State (Observed) | v2 Delta Target (Phase 3) | Compatibility Strategy |
| :--- | :--- | :--- | :--- |
| `domain/model/DomainModels.kt` | `enum class BarnThemeMode { SUNLIGHT_FLAT, NIGHT_VISION }` | Keep/extend `BarnThemeMode` (`SUNLIGHT_FLAT`, `NIGHT_VISION`, `STANDARD`) + add `BarnThemePreference` (`AUTO_SCHEDULE`, `SUNLIGHT_FLAT`, `NIGHT_VISION`, `STANDARD`) and pure `ThemeScheduleResolver` in `domain/` (`ZERO_ANDROID_IMPORTS`). | Existing `BarnThemeMode.SUNLIGHT_FLAT` / `NIGHT_VISION` call sites keep compiling; default fallback on unknown string resolves cleanly. |
| `ui/theme/BarnTheme.kt` | Single file housing `BarnColors`, `SunlightFlatColors`, `NightVisionColors`, `BarnDimens`, `BarnTypography`, `LocalBarnColors`, `BarnTheme(...)` | Split cleanly into `ui/theme/Color.kt`, `ui/theme/Typography.kt`, `ui/theme/Dimens.kt`, and `ui/theme/Theme.kt` (`DairySathiTheme`). | Retain `BarnTheme(...)`, `LocalBarnColors`, `BarnColors`, `BarnDimens`, and `BarnTypography` as top-level wrappers/aliases delegating to `DairySathiTheme` so existing screens & tests remain source-compatible while incrementally adopting new semantic tokens. |
| `ui/home/HomeScreen.kt` (`c814ed8`) | Local `val homeCanvas = Color(0xFFF1F5F9)`, `AccentCobalt = Color(0xFF2563EB)`, etc. | Replace local inline hex literals with semantic `LocalBarnColors` tokens (`appCanvas`, `cardSurface`, `primaryAccent` upgraded to `#1E40AF`, `tileInfoFill`, etc.). | Eliminates color drift between `HomeScreen` and the rest of the app across all 3 modes (`SUNLIGHT_FLAT`, `STANDARD`, `NIGHT_VISION`). |
| `ui/chrome/BarnScaffold.kt` | `ContextAwareFab` hardcodes `Color(0xFF2563EB)` in Sunlight; `BottomNavBar` hardcodes `Color(0xFFDBEAFE)` active pill. | Route both through `LocalBarnColors` (`fabContainer` `#1E40AF` in Sunlight/Standard, `#F59E0B` in Night; `navSelectedIndicator` token). | Preserves `BarnScaffold` signature, `BarnTestTags`, `60.dp` bar heights, and max-2 right header slot budget. |
| `ui/settings/SettingsScreen.kt` | Raw English `"Theme, Language & Controls"` and `mode.name` / `loc.tag` buttons. | Refactor Section 3 into localized `Settings > Language & Display` (`BarnStrings` keys across `gu-IN`, `hi-IN`, `en-IN`) with `Auto (Clock)` + 3 explicit theme chips, Language chips, FAB size, Form mode. | Retains `SettingsTestTags.SECTION_APPEARANCE` and `SettingsViewModel` state contract so existing settings tests remain green or upgrade cleanly. |
| `ui/BarnVisualProofTest.kt` & `BarnLocaleAndThemeTest.kt` | Assert old `SunlightFlatColors.canvas == #FFFFFF` & `fabContainer == #111827`, and `1.0x`/`1.5x` font scales. | Update token assertions in tandem with `Color.kt` (Phase 3), add `STANDARD` mode + `Auto` clock boundary tests + `2.0x` `fontScale` `FlowRow` & clipping proofs. | Keeps `BarnVisualProofTest` and `HomeDashboardVisualCraftTest` as mandatory CI/CLI regression gates. |

### 1.5 Non-Code Phase 1 & Dependency Gate Notes
- No `.kt`, `.xml`, `.toml`, or `.gradle.kts` files are modified in Phase 1.
- Two external/contract additions are deferred to Phase 3 approval:
  1. Adding `androidx.datastore:datastore-preferences` to [libs.versions.toml](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/gradle/libs.versions.toml) and [app/build.gradle.kts](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/build.gradle.kts).
  2. Supplying/bundling verified `.ttf` files (`Inter`, `Roboto Mono`, `Noto Sans Gujarati`, `Noto Sans Devanagari`) under `app/src/main/res/font/` with license attribution (`SIL OFL 1.1` — `Roboto Mono v3.001` relicensed upstream from `Apache-2.0`).
  3. Adding `<uses-permission android:name="android.permission.VIBRATE" />` to [AndroidManifest.xml](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/AndroidManifest.xml).
  4. Amending Cobalt accent `#2563EB` → `#1E40AF` (`8.72:1` AAA) in [CONSTRAINTS.md](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/CONSTRAINTS.md) §6 and [.interface-design/system.md](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/.interface-design/system.md) upon user approval.

---

## Section 2: 3-Mode Adaptive Theme Engine, Clock Schedule, DataStore ↔ Room Bridge & Override Precedence

### 2.1 Persisted Preference vs. Runtime Resolved Mode (`domain/`, `ZERO_ANDROID_IMPORTS`)
Separates **what the user chose/persisted** from **what palette `DairySathiTheme` renders right now**, keeping all scheduling and parsing logic pure Kotlin inside `domain/`:

```kotlin
// domain/model/BarnThemeModels.kt (pure Kotlin, zero Android imports)
enum class BarnThemePreference {
    AUTO_SCHEDULE,
    SUNLIGHT_FLAT,
    NIGHT_VISION,
    STANDARD;

    companion object {
        fun fromPersisted(raw: String?): BarnThemePreference = when (raw?.trim()?.uppercase()) {
            "AUTO_SCHEDULE", "AUTO" -> AUTO_SCHEDULE
            "SUNLIGHT_FLAT" -> SUNLIGHT_FLAT
            "NIGHT_VISION" -> NIGHT_VISION
            "STANDARD" -> STANDARD
            else -> SUNLIGHT_FLAT // Safe fallback on null/unknown/corrupt string
        }
    }
}

enum class BarnThemeMode {
    SUNLIGHT_FLAT,
    NIGHT_VISION,
    STANDARD;

    companion object {
        fun fromPersisted(raw: String?): BarnThemeMode = when (raw?.trim()?.uppercase()) {
            "NIGHT_VISION" -> NIGHT_VISION
            "STANDARD" -> STANDARD
            else -> SUNLIGHT_FLAT
        }
    }
}
```

- **Zero Room Migration (`v5` unchanged):** `UserPreferencesEntity.themeMode` (`@ColumnInfo(name = "theme_mode")`) stays `TEXT NOT NULL DEFAULT 'SUNLIGHT_FLAT'`.
  - Existing v3–v5 farmer databases holding `"SUNLIGHT_FLAT"` or `"NIGHT_VISION"` preserve their explicit choice untouched (`fromPersisted` parses them directly).
  - New installs initialized through onboarding default to `"AUTO_SCHEDULE"` (while schema default stays `"SUNLIGHT_FLAT"` for raw entity fallbacks), and both `"AUTO_SCHEDULE"` (canonical) and `"AUTO"` (alias) resolve to `BarnThemePreference.AUTO_SCHEDULE`.
  - Unknown/future enum strings in restored backups safely degrade to `SUNLIGHT_FLAT` without throwing `IllegalArgumentException` (replacing the current `BarnThemeMode.valueOf(...)` pattern in `MainActivity.kt:135`).

### 2.2 Injectable Clock & Deterministic Boundary Transitions (`domain/theme/ThemeScheduleResolver.kt`)
All time-window evaluation uses an injectable `java.time.Clock` (`minSdk = 26` guarantees native `java.time.*` with zero desugaring and zero Android imports):

| Local Time Window (Half-Open) | Hour Rule (`ZonedDateTime.now(clock)`) | Resolved `BarnThemeMode` | Physical Barn Context |
| :--- | :--- | :--- | :--- |
| `04:00:00` – `05:59:59` | `hour in 4..5` | `NIGHT_VISION` | Pre-dawn milking & heat checks; preserves rod dark-adaptation |
| `06:00:00` – `19:59:59` | `hour in 6..19` | `SUNLIGHT_FLAT` | Direct glare in open yard/shed (`>= 7:1` AAA) |
| `20:00:00` – `03:59:59` | `hour >= 20 \|\| hour < 4` | `STANDARD` | Evening indoor accounting/log review (soft neutral slate, zero glare) |

```kotlin
// domain/theme/ThemeScheduleResolver.kt (pure Kotlin, zero Android imports)
object ThemeScheduleResolver {
    fun resolve(
        preference: BarnThemePreference,
        clock: Clock = Clock.systemDefaultZone()
    ): BarnThemeMode = when (preference) {
        BarnThemePreference.SUNLIGHT_FLAT -> BarnThemeMode.SUNLIGHT_FLAT
        BarnThemePreference.NIGHT_VISION -> BarnThemeMode.NIGHT_VISION
        BarnThemePreference.STANDARD -> BarnThemeMode.STANDARD
        BarnThemePreference.AUTO_SCHEDULE -> resolveForLocalHour(ZonedDateTime.now(clock).hour)
    }

    fun resolveForLocalHour(hour24: Int): BarnThemeMode = when (hour24) {
        in 4..5 -> BarnThemeMode.NIGHT_VISION
        in 6..19 -> BarnThemeMode.SUNLIGHT_FLAT
        else -> BarnThemeMode.STANDARD // 20..23 and 0..3
    }

    fun nextBoundaryMillis(clock: Clock = Clock.systemDefaultZone()): Long {
        val now = ZonedDateTime.now(clock)
        val today = now.toLocalDate()
        val zone = now.zone
        val nextTransition = when {
            now.hour < 4 -> ZonedDateTime.of(today, LocalTime.of(4, 0), zone)
            now.hour < 6 -> ZonedDateTime.of(today, LocalTime.of(6, 0), zone)
            now.hour < 20 -> ZonedDateTime.of(today, LocalTime.of(20, 0), zone)
            else -> ZonedDateTime.of(today.plusDays(1), LocalTime.of(4, 0), zone)
        }
        return Duration.between(now, nextTransition).toMillis().coerceAtLeast(1_000L)
    }
}
```

- **Foreground Live Boundary Execution (Zero Polling, Owned by `ThemeController`):**
  1. **Process/Controller Ownership:** `ThemeController` owns the live `activeThemeFlow: StateFlow<BarnThemeMode>` and `refreshSchedule(clock)` helper so Compose (`MainActivity`), workers, or tests always observe one authoritative resolved `BarnThemeMode`.
  2. **On Resume / Time Change:** `MainActivity` observes `Lifecycle.Event.ON_RESUME` (and an `ON_START`/`ON_STOP`-scoped `ACTION_TIME_CHANGED` / `ACTION_TIMEZONE_CHANGED` `BroadcastReceiver` registered with `ContextCompat.RECEIVER_NOT_EXPORTED`) and calls `themeController.refreshSchedule(clock)`, updating `activeThemeFlow` immediately after OS sleep, timezone travel, or manual clock changes.
  3. **While Foregrounded Across `04:00` / `06:00` / `20:00`:** `LaunchedEffect(preference, activeTheme)` runs **only** when `preference == BarnThemePreference.AUTO_SCHEDULE`, computes `ThemeScheduleResolver.nextBoundaryMillis(clock)`, suspends with `delay(delayMs)` (no `while(true)` loop), and calls `themeController.refreshSchedule(clock)` once upon wakeup.
  4. **Testability:** Unit tests inject `Clock.fixed(Instant, ZoneId)` for `03:59`, `04:00`, `05:59`, `06:00`, `19:59`, `20:00`, `23:59`, and DST/timezone edge cases (`millis >= 1_000L` clamp prevents infinite instant-reschedule loops).

### 2.3 DataStore Preferences ↔ Room Sync Bridge & Zero-Flicker Boot
*(Note: Adding `androidx.datastore:datastore-preferences` in [libs.versions.toml](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/gradle/libs.versions.toml) and [app/build.gradle.kts](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/build.gradle.kts) is deferred to Phase 3 approval.)*

1. **DataStore File & Keys (`BarnDisplayCache`, singleton per `Context`):**
   - File: `preferencesDataStore(name = "barn_display_cache")` (`barn_display_cache.preferences_pb`).
   - Keys:
     - `cache_schema_version: Int` (`CURRENT_CACHE_VERSION = 1`) — triggers clean reset if schema changes in future versions.
     - `theme_preference: String` (`"AUTO_SCHEDULE" | "SUNLIGHT_FLAT" | "NIGHT_VISION" | "STANDARD"`).
     - `locale_code: String` (`"gu-IN" | "hi-IN" | "en-IN"`).
     - `fab_size: String` (`"NORMAL" | "LARGE"`).
     - `form_mode: String` (`"QUICK" | "DETAILED"`).
     - `onboarding_completed: Boolean` (`false` default until onboarding finishes or Room reconciles — eliminates frame-1 `OnboardingScreen` flash when `prefs == null`).
2. **Zero-Flicker Frame 1 Startup (`MainActivity.onCreate`):**
   - Committed bootstrap mechanism (no un-gated `core-splashscreen` dependency): before `setContent { ... }` executes frame 1, `MainActivity` loads `BarnDisplayCache` synchronously on `Dispatchers.IO` bounded by `150L` ms (`runBlocking(Dispatchers.IO) { withTimeoutOrNull(150L) { displayCache.readSnapshot() } }`).
   - **Cold-Install & One-Time Upgrade Behavior:** If DataStore is empty (fresh install, cleared data, or one-time pre-v2 upgrade), frame 1 defaults `theme_preference` to `BarnThemePreference.AUTO_SCHEDULE` resolved via `ThemeScheduleResolver.resolve(AUTO_SCHEDULE, clock)` (and `onboarding_completed = false` only until Room hydrates), while `DisplayCacheSynchronizer.reconcileFromDb()` immediately backfills DataStore from Room `user_preferences`.
   - `initialSnapshot` feeds `enableEdgeToEdge(...)` prior to `setContent`, seeds `ThemeController.activeThemeFlow`, and prevents `MainActivity.kt:123,200`'s `initial = null` theme & onboarding flash.
3. **Unified Column-Scoped `UserPreferencesDao` Writes & `DisplayPreferenceStore` (`Settings`, `Onboarding`, `AppLock`):**
   - **No Competing `REPLACE` `upsert(...)` Writers:** `UserPreferencesEntity` (`Entities.kt:21-42`) has no `updated_at` column and Room `v5` stays unchanged. Convert **all** `UserPreferencesDao` mutations (`theme_mode`, `locale_code`, `fab_size`, `form_mode`, `pinned_quick_actions_json`, `backup_retention_count`, `drive_backup_enabled`, `onboarding_completed`, and `RoomAppLockRepository` PIN/salt/lockout/biometric fields) to **column-scoped `@Query UPDATE user_preferences SET <col> = :val WHERE pref_id = 1`** (using `INSERT OR IGNORE` row-1 bootstrap only on first initialization) so concurrent `SettingsViewModel`, `RoomOnboardingRepository`, and `RoomAppLockRepository` writes never clobber each other.
   - User display taps route through `DisplayPreferenceStore` (`ThemeController` mutex + monotonic `mutationVersion: Long`):
     1. Increments `mutationVersion` and optimistically updates `MutableStateFlow<BarnDisplaySnapshot>` (`ThemeController.activeThemeFlow` recomposes via `CompositionLocalProvider(LocalBarnColors provides ...)` in **`< 100ms`** without recreating `MainActivity`). Room emissions with `emissionVersion < mutationVersion` are ignored while serialized writes run.
     2. Executes column-scoped Room `@Query UPDATE` (`UPDATE user_preferences SET theme_mode = :themeMode WHERE pref_id = 1`, etc.) on `Dispatchers.IO`.
     3. Mirrors `theme_preference`, `locale_code`, `fab_size`, `form_mode`, or `onboarding_completed` into `BarnDisplayCache` only after Room write succeeds.
4. **Authoritative Reconciliation (Room Always Wins on Disagreement):**
   - **Upgrade Backfill & DB Sync:** On first run where DataStore lacks `cache_schema_version` (`null`) while Room `user_preferences` exists, and after any DB restore/reset/onboarding completion, `DisplayCacheSynchronizer.reconcileFromDb()` writes Room's `themeMode`, `localeCode`, `fabSize`, `formMode`, and `onboardingCompleted` into `BarnDisplayCache` and updates `ThemeController.activeThemeFlow`. (`LocalBackupManager.restoreFromBackup(...)` continues restoring `sheds`/`animals` cleanly without modifying JSON backup schema `3.2.0`.)

### 2.4 Override Precedence, Night Vision Rules & Cross-Mode Transitions
- **Override Precedence:**
  1. **Manual Override (`SUNLIGHT_FLAT`, `NIGHT_VISION`, `STANDARD`)** unconditionally overrides `ThemeScheduleResolver` across clock boundaries (`04:00`, `06:00`, `20:00`), `ON_RESUME`, and process death until the farmer switches back to `AUTO_SCHEDULE`.
  2. **Quick Override Affordance (`QuickActionsSheet` / Drawer Header):** Tapping the compact `Auto / Sunlight / Night / Standard` cycle or chip selector inside the `BarnNavigationDrawerContent` header / `QuickActionsSheet` invokes the exact same `ThemeController.updateThemePreference(...)` write path (persisting to Room + DataStore synchronously before sheet dismissal). Selecting `AUTO_SCHEDULE` immediately snaps back to the current local-hour mode.
  3. **Hardware Brightness Invariant:** App theme switches never mutate OS `WindowManager.LayoutParams.screenBrightness`; `NIGHT_VISION` stays hardware-friendly via `#000000` canvas and red-spectrum emission.
- **Night Vision Readable Contrast & Zero Non-Red Light Leaks:**
  - **AAA Text Rule:** Primary **and** secondary readable copy/labels in `NIGHT_VISION` lock to **`#FCA5A5`** (`11.06:1` on `#000000` canvas, `10.36:1` on `#1A0505` cards, `9.83:1` on `#260909` inner KPI tiles — clearing `>= 7:1` AAA across every surface). `#F87171` is **excluded** from readable text because it drops to `6.75:1` on `#260909` inner KPI tiles. `#991B1B` (`~2.5:1`), `#CC0000` (`~3.6:1`), `#EF4444` (`~5.6:1`), and `#FF3333` (`~5.8:1`) are strictly forbidden on small/body text and restricted to borders, large (`>= 24.dp`) icons, and badge fills (paired with `#000000` or `#FCA5A5` high-contrast foreground text).
  - **System Bars (`enableEdgeToEdge`):** Whenever resolved `BarnThemeMode == NIGHT_VISION`, `MainActivity` applies `SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)` for both status and navigation bars, backed by `#000000` root canvas behind `statusBarsPadding()` / `navigationBarsPadding()` so zero bright white/blue scrims leak behind `7:25` or system gesture bars.
  - **Feedback Surfaces (Snackbars, Banners, Dialogs, Media):** User feedback routes through `BarnSnackbarHost` (styled strictly with `cardSurface = #1A0505`, `structuralBorder = #7F1D1D`, `primaryText = #FCA5A5`, amber `#F59E0B` action button) — never unstyled Material 3 purple/blue `Snackbar` defaults or OS bright-white `Toast.makeText(...)` overlays during Night Vision. Photos/thumbnails retain `NightVisionRedTintFilter` via `BarnColors.mediaColorFilter`.
- **Cross-Mode Transition Speed & Reduce Motion:**
  - All transitions (`AUTO_SCHEDULE` boundary, manual toggle, `Reduce Motion` / `ANIMATOR_DURATION_SCALE == 0`) execute as **instant state swaps (`0ms` crossfade, `< 100ms` total recomposition)** — preventing bright-frame interpolation flashes when entering `NIGHT_VISION` and matching `0.dp` flat determinism.

### 2.5 Failure Modes & Edge-Case Matrix
| Failure / Edge Case | Handling Contract | Verification Requirement |
| :--- | :--- | :--- |
| **Corrupt DataStore `.preferences_pb`** | Configure `PreferenceDataStoreFactory` with `ReplaceFileCorruptionHandler { emptyPreferences() }`. On read, empty cache falls back to `ThemeScheduleResolver.resolve(AUTO_SCHEDULE, clock)` for frame 1, then re-hydrates from Room `UserPreferencesDao` once emission arrives. | Unit test feeding corrupt bytes to DataStore reads cleanly without exception and recovers via Room sync. |
| **Room Write Failure (Disk Full / `SQLiteException`)** | Do **not** mirror failed preference to DataStore; roll back in-memory `StateFlow` to last confirmed Room `themeMode` and emit a localized error event (`BarnSnackbarHost`). | Repository test verifying DataStore & UI revert when column-scoped `UPDATE user_preferences SET theme_mode = :themeMode WHERE pref_id = 1` fails. |
| **Process Death / Immediate Swipe-Kill After Toggle** | Quick Drawer/Settings override awaits column-scoped `UPDATE user_preferences SET theme_mode = :themeMode WHERE pref_id = 1` + DataStore `edit` completion in `viewModelScope` / `NonCancellable` write block before closing UI; relaunch reads identical preference from DataStore frame 1. | Integration test verifying `DataStore` + Room persistence across re-created `SettingsViewModel` / `MainActivity` state. |
| **Clock / Timezone Jump While App Open** | Commit strictly to `ON_RESUME` re-evaluation **plus** an `ON_START`/`ON_STOP`-scoped `BroadcastReceiver` (`ContextCompat.registerReceiver(..., ContextCompat.RECEIVER_NOT_EXPORTED)` for `targetSdk = 36`) listening to `Intent.ACTION_TIME_CHANGED` and `Intent.ACTION_TIMEZONE_CHANGED`. Either signal calls `themeController.refreshSchedule(clock)`, updating `activeThemeFlow` cleanly across day rollover (`23:59 -> 04:00`). | Deterministic `Clock.fixed` unit tests crossing `03:59->04:00`, `05:59->06:00`, `19:59->20:00`, and `23:59->04:00`, plus lifecycle `RECEIVER_NOT_EXPORTED` register/unregister proof. |

---

## Section 3: `Color.kt` Semantic Tokens, Material 3 `ColorScheme`, `NightVisionRedTintFilter` & WCAG Contrast Matrix

### 3.1 Complete `BarnColors` Surface, Chrome & Action Tokens (`ui/theme/Color.kt`)
Extends existing `BarnColors` (`LocalBarnColors`) in place across all 3 modes (`SunlightFlatColors`, `StandardColors`, `NightVisionColors`) while keeping `BarnTheme(...)` / `DairySathiTheme` backwards-compatible:

| Token Name (`BarnColors`) | `SUNLIGHT_FLAT` | `STANDARD` (Indoor Evening) | `NIGHT_VISION` (`04:00–05:59` Red Spectrum) | Role / Rule |
| :--- | :--- | :--- | :--- | :--- |
| `canvas` | `#F1F5F9` | `#F9FAFB` | `#000000` | Screen root background (`statusBars`/`navigationBars` edge). Reconciles `HomeScreen.kt` `#F1F5F9` drift. |
| `cardSurface` | `#FFFFFF` | `#FFFFFF` | `#1A0505` | Outer section cards, dialogs, sheets, `TopHeader`, `BottomNavBar` (`0.dp` shadow everywhere). |
| `tileSurface` | `#F8FAFC` | `#F3F4F6` | `#260909` | Nested KPI tiles & muted sub-containers inside `cardSurface` (distinct tonal step without double black cages). |
| `tileMutedSurface` | `#F1F5F9` | `#F3F4F6` | `#120303` | `0`-count / inactive tile fill preserving legibility. |
| `primaryText` | `#111827` | `#111827` | `#FCA5A5` | Headlines, KPI digits, animal tags, button text on light cards (`>= 10.3:1` across all modes). |
| `secondaryText` | `#374151` | `#6B7280` | `#FCA5A5` | **Strict "No Light Grey" in Sunlight** (`#374151` = `9.41:1`–`10.31:1` AAA). `#6B7280` (`4.63:1`–`4.83:1` AA) indoor evening only; `#4B5563` (`7.23:1`–`7.56:1` AAA) when evening text requires AAA. |
| `structuralBorder` | `#111827` | `#CBD5E1` | `#7F1D1D` | `2.dp` focus/structural input frames, radio/alert borders (`>= 7:1` structural contrast in Sunlight). |
| `cardBorder` | `#CBD5E1` | `#E5E7EB` | `#7F1D1D` | `1.dp` crisp section-card & tile border (`UI_FLAT_OK` shadow replacement). |
| `dividerBorder` | `#CBD5E1` | `#E5E7EB` | `#7F1D1D` | `1.dp` horizontal list dividers & header/nav hairlines. |
| `primaryCtaContainer` | `#111827` | `#1E40AF` | `#F59E0B` | `72.dp` Form Submit CTAs (`CONSTRAINTS.md` §6 lock in Sunlight; Amber `#F59E0B` in Night). |
| `primaryCtaContent` | `#FFFFFF` | `#FFFFFF` | `#000000` | Label/icon on `primaryCtaContainer` (`17.74:1`, `8.72:1`, `9.78:1` AAA). |
| `brandAccent` / `fabContainer` | `#1E40AF` | `#1E40AF` | `#F59E0B` | Primary brand cobalt & `ContextAwareFab` (`#1E40AF` upgrades `c814ed8`'s `#2563EB` `5.17:1` → `8.72:1` AAA). |
| `fabContent` | `#FFFFFF` | `#FFFFFF` | `#000000` | `+` icon on `ContextAwareFab`. |
| `urgencyContainer` | `#F97316` | `#F97316` | `#F59E0B` | High-urgency warning CTA (`#F97316` + `#000000` text = `7.49:1` AAA vs. `#EA580C`+white `3.56:1`). |
| `urgencyContent` | `#000000` | `#000000` | `#000000` | Label/icon on `urgencyContainer`. |
| `pressedAccent` | `#1E3A8A` | `#1D4ED8` | `#D97706` | Transient-press-only state tint (`#D97706`/`#000000` is `6.59:1` AA, press feedback only — never resting text/CTA fill). |
| `focusRing` | `#1E40AF` | `#3B82F6` | `#F59E0B` | `2.dp` keyboard/switch-access focus ring. |
| `selectedPillContainer` | `#DBEAFE` | `#DBEAFE` | `#450A0A` | Active `BottomNavBar` pill & selected filter chip fill. |
| `selectedPillContent` | `#1E40AF` | `#1E40AF` | `#FCA5A5` | Text/icon on `selectedPillContainer` (`7.15:1` / `8.51:1` AAA). |
| `modalScrim` | `#000000` @ `80%` | `#000000` @ `80%` | `#000000` @ `80%` | Explicit `scrimColor = colors.modalScrim` on `QuickActionsSheet`, `EligibleFemalePickerSheet`, and every `ModalBottomSheet` (superseding M3 `32%` default). |

- **Token Migration Note:** Retain legacy `BarnColors` constructor property names (`canvas`, `cardSurface`, `primaryText`, `secondaryText`, `structuralBorder`, `dividerBorder`, `fabContainer`, `fabContent`, `isNightVision`, `mediaColorFilter`) with additive semantic fields + defaults so existing callers keep compiling while all `HomeScreen`/`BarnScaffold` hex drift resolves cleanly. Note `SunlightFlatColors.canvas` transitions from `#FFFFFF` → `#F1F5F9` and `fabContainer` transitions from `#111827` → `#1E40AF` in Phase 3 (`BarnLocaleAndThemeTest` and `BarnVisualProofTest` updated in lockstep per §6).

### 3.2 Semantic "Traffic Light" & Functional Palette Across All 3 Modes
In **`NIGHT_VISION`**, green (`#16A34A`), blue (`#1E40AF`/`#2563EB`), and bright white are **strictly eliminated** — every semantic state remaps cleanly onto OLED `#000000` / dark crimson `#1A0505`–`#450A0A` surfaces paired with `#FCA5A5` or `#F59E0B` foregrounds:

| Semantic State (Domain Meaning) | Mode | Container (`Fill`) | Border (`1.dp`–`2.dp`) | Accent / Strip (`4.dp` + `>= 24.dp` Icon) | Foreground Text (`AAA >= 7:1` Target) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Danger / Critical Red** *(Quarantine, Active Milk Withdrawal, Overdue `>120d`, Clinical Alert)* | `SUNLIGHT_FLAT` / `STANDARD` | `#FEF2F2` | `#DC2626` | `#DC2626` | `#991B1B` (`7.60:1`) / `#111827` (`16.22:1`) |
| | `NIGHT_VISION` | `#450A0A` | `#991B1B` | `#EF4444` (icon/bar only) | `#FCA5A5` (`8.51:1`) |
| **Urgency / Alert Orange** *(2nd Warning Tier, Heat Missed, High Expense Spike)* | `SUNLIGHT_FLAT` / `STANDARD` | `#FFF7ED` | `#EA580C` | `#F97316` | `#7C2D12` (`8.83:1`) / `#000000` on `#F97316` (`7.49:1`) |
| | `NIGHT_VISION` | `#2D0A0A` | `#991B1B` | `#F59E0B` | `#FCA5A5` (`9.54:1`) / `#000000` on `#F59E0B` (`9.78:1`) |
| **Caution / Amber-Yellow** *(Due Today, Dry-Off Pending, Calibration Warning, PD Window Caution)* | `SUNLIGHT_FLAT` / `STANDARD` | `#FEFCE8` | `#CA8A04` | `#CA8A04` | `#713F12` (`8.38:1`) / `#111827` (`17.15:1`) |
| | `NIGHT_VISION` | `#260909` | `#F59E0B` | `#F59E0B` | `#FCA5A5` (`9.83:1` on `#260909`) — **zero G/B bleed** |
| **Healthy / Positive Green** *(Clear Herd, Eligible Dehorning `<30d`, Optimal AI, Co-op Income)* | `SUNLIGHT_FLAT` / `STANDARD` | `#F0FDF4` | `#16A34A` | `#16A34A` | `#14532D` (`8.70:1`) / `#111827` |
| | `NIGHT_VISION` *(Remapped)* | `#1A0505` | `#7F1D1D` | `#F59E0B` (amber check) | `#FCA5A5` (`10.36:1`) — **zero green photons** |
| **Info / Milk / Species Cobalt** *(Milking Herd, Buffalo/Cow Count, Sync Status, Selected Tab)* | `SUNLIGHT_FLAT` / `STANDARD` | `#EFF6FF` | `#1E40AF` | `#1E40AF` | `#1E40AF` (`8.01:1`) / `#111827` |
| | `NIGHT_VISION` *(Remapped)* | `#260909` | `#7F1D1D` | `#F59E0B` / `#FCA5A5` | `#FCA5A5` (`9.83:1`) — **zero blue photons** |

### 3.3 Computed WCAG 2.1 Contrast Verification Matrix
All ratios verified against WCAG 2.1 relative luminance math (`AAA >= 7.0:1` for `SUNLIGHT_FLAT` and `NIGHT_VISION`; `AA >= 4.5:1` minimum / `AAA >= 7.0:1` on primary CTAs in `STANDARD`):

| Foreground | Background | Mode / Usage | Computed Ratio | Gate Verdict |
| :--- | :--- | :--- | :--- | :--- |
| `#111827` | `#FFFFFF` | `SUNLIGHT` / `STANDARD` card title & KPI digits | **`17.74:1`** | Pass AAA (`>= 7:1`) |
| `#111827` | `#F1F5F9` | `SUNLIGHT` app canvas headings | **`16.19:1`** | Pass AAA (`>= 7:1`) |
| `#111827` | `#F8FAFC` | `SUNLIGHT` KPI tile digits | **`16.96:1`** | Pass AAA (`>= 7:1`) |
| `#374151` | `#FFFFFF` | `SUNLIGHT` card secondary text | **`10.31:1`** | Pass AAA (`>= 7:1`) |
| `#374151` | `#F1F5F9` | `SUNLIGHT` canvas secondary text | **`9.41:1`** | Pass AAA (`>= 7:1`) |
| `#6B7280` | `#F9FAFB` | `STANDARD` indoor evening muted timestamp/caption | **`4.63:1`** | Pass AA (`>= 4.5:1`; forbidden in `SUNLIGHT`) |
| `#FFFFFF` | `#111827` | `SUNLIGHT` `72.dp` Form Submit CTA | **`17.74:1`** | Pass AAA (`>= 7:1`) |
| `#FFFFFF` | `#1E40AF` | `SUNLIGHT` / `STANDARD` Cobalt FAB & `Save` CTA | **`8.72:1`** | Pass AAA (`>= 7:1`; replaces `#2563EB` `5.17:1`) |
| `#1E40AF` | `#DBEAFE` | `SUNLIGHT` / `STANDARD` selected nav pill & chip text | **`7.15:1`** | Pass AAA (`>= 7:1`) |
| `#000000` | `#F97316` | `SUNLIGHT` / `STANDARD` high-urgency orange pill/CTA | **`7.49:1`** | Pass AAA (`>= 7:1`; replaces `#EA580C`+white `3.56:1`) |
| `#991B1B` | `#FEF2F2` | `SUNLIGHT` / `STANDARD` danger/withdrawal badge text | **`7.60:1`** | Pass AAA (`>= 7:1`) |
| `#7C2D12` | `#FFF7ED` | `SUNLIGHT` / `STANDARD` orange warning badge text | **`8.83:1`** | Pass AAA (`>= 7:1`) |
| `#713F12` | `#FEFCE8` | `SUNLIGHT` / `STANDARD` amber caution badge text | **`8.38:1`** | Pass AAA (`>= 7:1`) |
| `#14532D` | `#F0FDF4` | `SUNLIGHT` / `STANDARD` healthy/income badge text | **`8.70:1`** | Pass AAA (`>= 7:1`) |
| `#1E40AF` | `#EFF6FF` | `SUNLIGHT` / `STANDARD` info tile label & badge text | **`8.01:1`** | Pass AAA (`>= 7:1`) |
| `#FCA5A5` | `#000000` | `NIGHT_VISION` canvas primary/secondary text | **`11.06:1`** | Pass AAA (`>= 7:1`) |
| `#FCA5A5` | `#1A0505` | `NIGHT_VISION` card primary/secondary text | **`10.36:1`** | Pass AAA (`>= 7:1`) |
| `#FCA5A5` | `#260909` | `NIGHT_VISION` inner KPI tile text | **`9.83:1`** | Pass AAA (`>= 7:1`) |
| `#FCA5A5` | `#450A0A` | `NIGHT_VISION` critical danger banner text | **`8.51:1`** | Pass AAA (`>= 7:1`) |
| `#F87171` | `#260909` | *(Rejected comparison)* | `6.75:1` | **FAIL AAA** (`< 7:1`; disallowed on body text) |
| `#000000` | `#F59E0B` | `NIGHT_VISION` Amber FAB & Submit CTA | **`9.78:1`** | Pass AAA (`>= 7:1`) |

### 3.4 Material 3 `ColorScheme` Slot Mapping (`DairySathiTheme` / `Theme.kt`)
Prevents default Material 3 purple/blue surfaces in `AlertDialog`, `ModalBottomSheet`, `DatePicker`, `NavigationBar`, `TextField`, and `Snackbar`:

| Material 3 Slot | `SUNLIGHT_FLAT` (`lightColorScheme`) | `STANDARD` (`lightColorScheme`) | `NIGHT_VISION` (`darkColorScheme`) |
| :--- | :--- | :--- | :--- |
| `primary` | `#1E40AF` | `#1E40AF` | `#F59E0B` |
| `onPrimary` | `#FFFFFF` | `#FFFFFF` | `#000000` |
| `primaryContainer` | `#DBEAFE` | `#DBEAFE` | `#450A0A` |
| `onPrimaryContainer` | `#1E40AF` | `#1E40AF` | `#FCA5A5` |
| `secondary` | `#111827` | `#374151` | `#FCA5A5` |
| `onSecondary` | `#FFFFFF` | `#FFFFFF` | `#000000` |
| `secondaryContainer` | `#F8FAFC` | `#F3F4F6` | `#260909` |
| `onSecondaryContainer` | `#111827` | `#111827` | `#FCA5A5` |
| `tertiary` | `#14532D` | `#166534` | `#F59E0B` |
| `onTertiary` | `#FFFFFF` | `#FFFFFF` | `#000000` |
| `tertiaryContainer` | `#F0FDF4` | `#F0FDF4` | `#2D0A0A` |
| `onTertiaryContainer` | `#14532D` | `#14532D` | `#FCA5A5` |
| `background` | `#F1F5F9` | `#F9FAFB` | `#000000` |
| `onBackground` | `#111827` | `#111827` | `#FCA5A5` |
| `surface` | `#FFFFFF` | `#FFFFFF` | `#1A0505` |
| `onSurface` | `#111827` | `#111827` | `#FCA5A5` |
| `surfaceVariant` | `#F8FAFC` | `#F3F4F6` | `#260909` |
| `onSurfaceVariant` | `#374151` | `#6B7280` | `#FCA5A5` |
| `surfaceDim` | `#E2E8F0` | `#E5E7EB` | `#000000` |
| `surfaceBright` | `#FFFFFF` | `#FFFFFF` | `#260909` |
| `surfaceTint` | `#FFFFFF` | `#FFFFFF` | `#1A0505` |
| `surfaceContainerLowest` | `#FFFFFF` | `#FFFFFF` | `#000000` |
| `surfaceContainerLow` | `#F8FAFC` | `#F9FAFB` | `#120303` |
| `surfaceContainer` | `#F1F5F9` | `#F3F4F6` | `#1A0505` |
| `surfaceContainerHigh` | `#E2E8F0` | `#E5E7EB` | `#260909` |
| `surfaceContainerHighest` | `#CBD5E1` | `#D1D5DB` | `#450A0A` |
| `inverseSurface` | `#111827` | `#1F2937` | `#260909` |
| `inverseOnSurface` | `#FFFFFF` | `#F9FAFB` | `#FCA5A5` |
| `inversePrimary` | `#DBEAFE` | `#DBEAFE` | `#F59E0B` |
| `scrim` | `#000000` @ `80%` | `#000000` @ `80%` | `#000000` @ `80%` |
| `outline` | `#111827` | `#CBD5E1` | `#7F1D1D` |
| `outlineVariant` | `#CBD5E1` | `#E5E7EB` | `#7F1D1D` |
| `error` | `#DC2626` | `#DC2626` | `#EF4444` |
| `onError` | `#FFFFFF` | `#FFFFFF` | `#000000` |
| `errorContainer` | `#FEF2F2` | `#FEF2F2` | `#450A0A` |
| `onErrorContainer` | `#991B1B` | `#991B1B` | `#FCA5A5` |

- **M3 `error` Slot AAA Guardrail:** `error`/`onError` (`#DC2626`/`#FFFFFF` = `4.83:1`, `#EF4444`/`#000000` = `5.58:1`) clear AA only (safe for large strokes/icons); any filled destructive button or alert banner requiring `>= 7:1` AAA text must bind `errorContainer`/`onErrorContainer` (`#FEF2F2`/`#991B1B` = `7.60:1` Sunlight/Standard, `#450A0A`/`#FCA5A5` = `8.51:1` Night Vision) or `#991B1B`/`#FFFFFF` (`8.31:1` Sunlight/Standard).

### 3.5 `NightVisionRedTintFilter` Exact `ColorMatrix` & Media Rules
Replaces legacy `BarnTheme.kt:50-57`'s `(0.85f, 0.10f, 0.05f)` matrix (which still leaked `10%` green + `5%` blue on diagonal!) with strict **ITU-R BT.709 luminance projection onto Red only (`G = 0`, `B = 0`)**:

```kotlin
// 0.85f * ITU-R BT.709 [0.2126, 0.7152, 0.0722] -> strict zero Green & Blue photon emission
private val NightVisionRedTintFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.1807f, 0.6079f, 0.0614f, 0f, 0f, // Red output preserves full subject contrast
            0f,      0f,      0f,      0f, 0f, // Strict G = 0 (zero green leak)
            0f,      0f,      0f,      0f, 0f, // Strict B = 0 (zero blue leak)
            0f,      0f,      0f,      1f, 0f  // Alpha preserved
        )
    )
)
```

- **Applied Surfaces:** Animal photos, ear-tag thumbnails, and decorative raster previews apply `colorFilter = LocalBarnColors.current.mediaColorFilter`.
- **QR Code, PDF Export & Camera OCR Scannability Exception:**
  - Camera viewfinder (`CameraX` slip OCR, Slice 4+) and printable PDF exports remain un-tinted.
  - On-screen QR codes / verification barcodes in `NIGHT_VISION` must show a non-intrusive dark banner warning that camera scanners need normal light, with an explicit single-tap `"Temporary Bright QR Scan"` modal (amber `#F59E0B` or temporary `#FFFFFF` high-contrast card strictly scoped to the modal while open, closing cleanly back to `NIGHT_VISION`).

### 3.6 Hardcoded `Color(0x...)` Drift Elimination Targets (Phase 3 Execution List)
Verified across `ui/` (`16` files currently contain inline `Color(0x...)` literals plus named `Color.White`/`Color.Black` literals) for token replacement in Phase 3:
1. **Structural / Chrome & Canvas Drift (Fix First):**
   - [BarnScaffold.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/java/com/vghost/dairysathiapp/ui/chrome/BarnScaffold.kt) — replace hardcoded `Color(0xFF2563EB)` (`ContextAwareFab`), `Color(0xFF1D4ED8)` FAB border, and `Color(0xFFDBEAFE)` (`BottomNavBar` pill) with `fabContainer`, `cardBorder`/`brandAccent`, and `selectedPillContainer`.
   - [HomeScreen.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/java/com/vghost/dairysathiapp/ui/home/HomeScreen.kt) — replace local `homeCanvas = Color(0xFFF1F5F9)`, `AccentCobalt = Color(0xFF2563EB)`, etc. with `LocalBarnColors` (`canvas`, `brandAccent`, semantic tile/badge tokens).
   - [AnimalFormScreen.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/java/com/vghost/dairysathiapp/ui/animals/AnimalFormScreen.kt) (`:529`) — replace `Color(0xFF2563EB)` save button with `colors.brandAccent` (`#1E40AF`) or `colors.primaryCtaContainer`.
   - [AnimalDetailScreen.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/java/com/vghost/dairysathiapp/ui/animals/AnimalDetailScreen.kt) (`:299`, `:313`) — replace `Color(0xFFF59E0B)` warning text directly on light cards (`2.15:1` fail!) with `colors.cautionText` (`#713F12` in Sunlight/Standard, `#FCA5A5` in Night).
2. **Domain-Scoped Semantic Components (Map to Semantic `BarnColors` Tokens):**
   - `ui/breeding/`: `BreedingHubScreen.kt`, `HeatFormScreen.kt`, `AiFormScreen.kt`, `PdFormScreen.kt`, `CalvingFormScreen.kt`, `BreedingFormComponents.kt`.
   - `ui/health/`: `TreatmentScreens.kt`, `QuarantineAndWithdrawalComponents.kt`, `ProfileHealthCards.kt`, `MastitisMatrixScreen.kt`, `EvpFormularyScreen.kt` (replace hardcoded `#FFFEF3C7`, `#FFD97706`, `#FF78350F`, `#FF991B1B`, `#FF7F1D1D`, and `Color.White` at `:76-110` so Night Vision mode stays strictly red-spectrum).
   - `ui/theme/`: `BarnTheme.kt` (split into `Color.kt`, `Typography.kt`, `Dimens.kt`, `Theme.kt`).

---

## Section 4: `Typography.kt`, Bundled `res/font/*.ttf` Assets, Digit Standardization, Indic Layout & `1.0x / 1.5x / 2.0x` Scaling

### 4.1 Complete `Typography.kt` Scale & Material 3 `Typography` Slot Mapping
Retains all 5 existing `BarnTypography` slots (`headline`, `title`, `body`, `label`, `mono`) at exact `1.50x` line-height so existing Slice 1–3 screens and `BarnVisualProofTest.kt:263-267` (`ratio in 1.45f..1.60f`) stay intact, while adding semantic KPI/currency/chrome slots and mapping Material 3 `Typography`:

| Semantic Token (`BarnTypography`) | Material 3 `Typography` Slot | `FontFamily` | `fontSize` | `lineHeight` (`Ratio`) | `fontWeight` | `fontFeatureSettings` & Script Scope |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `heroKpi` / `kpiDisplay` | `displayLarge` | `RobotoMonoFontFamily` | `32.sp` | `40.sp` (`1.25x`) | `700` (`Bold`) | `"tnum"` — **ASCII digits `0–9`, `₹`, `.`, `-`, `+` only** (zero Indic glyphs; tight stack on 2×2/3×2 KPI tiles) |
| `kpiTileDigit` | `displayMedium` | `RobotoMonoFontFamily` | `28.sp` | `35.sp` (`1.25x`) | `700` (`Bold`) | `"tnum"` — **ASCII digits only** (`HomeScreen` / `BreedingHub` KPI tiles) |
| `pageTitle` | `headlineLarge` | `IndicSansFontFamily(locale)` | `24.sp` | `36.sp` (`1.50x`) | `700` (`Bold`) | Top-level screen headings (`gu-IN` / `hi-IN` / `en-IN` matra-safe `1.50x`) |
| `headline` *(preserved)* | `headlineMedium` | `IndicSansFontFamily(locale)` | `22.sp` | `33.sp` (`1.50x`) | `700` (`Bold`) | Section titles & card group headings |
| `sectionHeader` | `titleLarge` | `IndicSansFontFamily(locale)` | `20.sp` | `30.sp` (`1.50x`) | `600` (`SemiBold`) | Outer card headers (`પશુ ગણતરી`, `પ્રજનન સ્થિતિ`) |
| `title` *(preserved)* | `titleMedium` | `IndicSansFontFamily(locale)` | `18.sp` | `27.sp` (`1.50x`) | `600` (`SemiBold`) | Sheet headers, animal profile titles, alert titles |
| `body` *(preserved)* / `bodyLarge` | `bodyLarge` | `IndicSansFontFamily(locale)` | `16.sp` | `24.sp` (`1.50x`) | `400` (`Normal`) | Primary body prose, form input text, animal notes (`>= 16.sp` outdoor legibility) |
| `bodyMedium` | `bodyMedium` | `IndicSansFontFamily(locale)` | `14.sp` | `21.sp` (`1.50x`) | `400` (`Normal`) | Helper descriptions, timeline metadata |
| `buttonLabel` | `labelLarge` | `IndicSansFontFamily(locale)` | `16.sp` | `24.sp` (`1.50x`) | `700` (`Bold`) | `72.dp` CTAs, bottom-sheet confirm buttons, quick-action buttons |
| `label` *(preserved)* / `chipLabel` | `labelMedium` | `IndicSansFontFamily(locale)` | `14.sp` | `21.sp` (`1.50x`) | `500` (`Medium`) | Filter chips, field labels, bottom-nav labels (`13.sp–14.sp`), KPI subtitles |
| `badgeLabel` | `labelSmall` | `IndicSansFontFamily(locale)` | `12.sp` | `18.sp` (`1.50x`) | `600` (`SemiBold`) | Alert severity badges, status pills, `"EN"` fallback chip (`11.sp–12.sp` / `16.sp–18.sp`) |
| `mono` *(preserved)* / `tagMono` | *(extension)* | `RobotoMonoFontFamily` | `16.sp` | `24.sp` (`1.50x`) | `500` (`Medium`) | `"tnum"` — Ear tags (`GJ-18-042`), `DD/MM/YYYY` dates, mixed tabular text (`1.50x`) |
| `currencyMono` | *(extension)* | `RobotoMonoFontFamily` | `20.sp` | `28.sp` (`1.40x`) | `700` (`Bold`) | `"tnum"` — **ASCII currency `₹1,50,000` & milk totals `14.50 L` only** |

- **Line-Height Justification (`1.25x`–`1.40x` vs. `1.50x`) & Strict Numeric Slot Guard:**
  - Every slot capable of rendering Gujarati (`U+0A80–U+0AFF`) or Devanagari (`U+0900–U+097F`) glyphs enforces **`1.50x`** line-height (`1.45x..1.60x` contract in `CONSTRAINTS.md` §6 and `BarnVisualProofTest.kt:266`) so top/bottom matras (*kana-matra*, *anusvara*, *rakaar*, *uchchar*) never clip or collide across multi-line wraps.
  - Only `heroKpi` (`32.sp/40.sp`, `1.25x`), `kpiTileDigit` (`28.sp/35.sp`, `1.25x`), and `currencyMono` (`20.sp/28.sp`, `1.40x`) tighten below `1.45x`, and are **strictly guarded for ASCII digits / `₹` / numeric symbols (`0–9`, `.`, `,`, `+`, `-`, `%`) only**. Localized unit labels (`લિ`, `કિ.ગ્રા.`, `L`, `kg`) and prose words adjacent to numeric tiles must render in a separate `1.50x` `body` / `label` `Text` slot (splitting unit labels out of compact `formatLiters`/`formatKg` calls where displayed beside oversized KPIs).

### 4.2 Bundled Offline `res/font/*.ttf` Manifest & `FontFamily` Resolution Policy
Zero runtime font downloads (`androidx.core` downloadable font providers forbidden; `₹0` offline-first). Static weights only (avoiding multi-axis variable `.ttf` bloat on low-storage rural handsets):

| Target Font | Lowercase Android Resource (`app/src/main/res/font/`) | Bundled Static Weights | License | Est. Size Impact | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Inter** | `inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf`, `inter_bold.ttf` | `400`, `500`, `600`, `700` | `SIL OFL 1.1` | `~440 KB` total | Clean Latin UI, button labels, mixed English badges |
| **Roboto Mono** | `roboto_mono_medium.ttf`, `roboto_mono_bold.ttf` | `500`, `700` | `SIL OFL 1.1` | `158,060 B` raw | Tabular KPI counts, ear tags, `DD/MM/YYYY` dates (`"tnum"`); omits `₹` (`U+20B9`), so `BarnFontResolver.buildRobotoMono` chains `Inter` `500/700` fallback |
| **Noto Sans Gujarati** | `noto_sans_gujarati_regular.ttf`, `noto_sans_gujarati_bold.ttf` | `400`, `700` | `SIL OFL 1.1` | `~280 KB` total | Deterministic Gujarati script (`gu-IN` primary) across all OEMs |
| **Noto Sans Devanagari** | `noto_sans_devanagari_regular.ttf`, `noto_sans_devanagari_bold.ttf` | `400`, `700` | `SIL OFL 1.1` | `~360 KB` total | Deterministic Hindi script (`hi-IN`) across all OEMs |

- **Total APK Size Budget Impact (Measured):** `10` static `.ttf` files total **`2,238,584` B raw / `1,042,787` B deflated** inside `17,614,022`-byte `app-debug.apk` (zero runtime network dependency; verified in `docs/licenses/FONTS_ATTRIBUTION.md`). Note `Roboto Mono v3.001` (`SIL OFL 1.1`, relicensed upstream from `Apache-2.0`) omits `₹` (`U+20B9`), so `BarnFontResolver.buildRobotoMono` chains `Inter` `500/700` as fallback.
- **Android-Valid Per-Glyph Fallback Strategy (`API 26+`):**
  - Compose `FontFamily(Font(...), Font(...))` throws/fails to fall back across duplicate `(FontWeight, FontStyle)` descriptors on Android (it does **not** mimic CSS per-glyph font stacks).
  - **API 29+ (`Build.VERSION_CODES.Q`, true per-glyph fallback):** Construct **weight-keyed `Typeface.CustomFallbackBuilder` instances** (`400`, `500`, `600`, `700`) so **`Inter` preserves true `Medium (500)` and `SemiBold (600)` weights**, while chaining locale-primary `Noto Sans` (`Gujarati` for `gu-IN`, `Devanagari` for `hi-IN`) → secondary Indic `FontFamily`, then wrap via `androidx.compose.ui.text.font.FontFamily(typeface)`.
  - **Indic Weight Mapping (`400`/`700`):** Bundling static `Regular (400)` and `Bold (700)` Indic `.ttf` files keeps APK size lean; inside each weight-keyed builder (`400/500/600/700`), `Noto` weight `500` maps to `noto_sans_*_regular.ttf` (`400`) and `600` maps to `noto_sans_*_bold.ttf` (`700`) (Phase 3 may optionally add `noto_sans_*_medium.ttf` if APK headroom allows).
  - **API 26–28 (`minSdk = 26` legacy fallback):** Android `26–28` lacks `Typeface.CustomFallbackBuilder` and XML `<font-family>` cannot perform multi-script per-glyph chaining across `Inter` + `Noto` files. Explicitly lock API `26–28` to **`FontFamily.SansSerif` / `FontFamily.Monospace`** (OEM system per-glyph fallback) with zero crashes, while API `29+` activates full deterministic `Typeface.CustomFallbackBuilder` chaining.
  - **Robolectric / Pre-Asset Fallback:** Wrap bundled `R.font.*` resolution in a safe `barnFontFamily(useBundledFonts: Boolean)` / `runCatching` helper defaulting cleanly to `FontFamily.SansSerif` / `FontFamily.Monospace` in JVM/Robolectric tests where font binaries or native builders are absent.

### 4.3 Numeral & Formatting Standardization (`<30દિ` / `0–9` Rule)
Fixes the mixed-script digit inconsistency observed in live phone testing (`1000186423.jpg`, where `<૩૦દિ શિંગડા` showed Gujarati digits while KPI tiles rendered Latin `1` / `0`):
- **Locked Global Rule (`gu-IN`, `hi-IN`, `en-IN` — Supersedes Optional Indic Numerals):** **All numerals across every screen, KPI tile, badge, date, currency figure, milk volume, and animal tag MUST use Latin ASCII digits `0–9`** formatted with `Roboto Mono` (`fontFeatureSettings = "tnum"`) for standalone numbers/metrics/IDs, or `Inter` (`0–9`) when embedded inline inside Indic label copy. This explicitly supersedes earlier spec drafts permitting optional Gujarati-script numerals.
  - Examples locked: `<30દિ શિંગડા` (not `<૩૦દિ`), `30-દિવસ` (not `૩૦-દિવસ`), `06:00–07:00`, `DD/MM/YYYY` (`18/12/2026`), `₹1,50,000`, `12.5 L`.
- **Phase 3 `BarnStrings.kt` & Formatter Cleanup Target:** Audit `domain/rules/IndianLocaleFormatter.kt` (already `Locale.ENGLISH` for digits) plus existing `BarnStrings` / `BarnVisualProofTest` / locale unit tests before updating all **`23`** Indic-numeral lines verified in [BarnStrings.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/java/com/vghost/dairysathiapp/ui/i18n/BarnStrings.kt) (`HOME_KPI_DEHORNING`, `NAV_TRASH`, `QA_OPEN_TRASH`, `ONBOARDING_SPOTLIGHT`, `APPLOCK_LOCKED_OUT`, `FORM_MODE_QUICK/DETAILED`, `SEARCH_HINT`, `TRASH_EMPTY`, `BREEDING_DATE_TWO_DAYS_AGO`, `HEAT_AI_WINDOW_NIGHT_SHIFT`, `AI_*`, `PD_WINDOW_*`, `CALVING_*`; verified `0` Indic-digit hits in `hi-IN` or `app/src/test/`) to ASCII `0–9` while keeping Gujarati/Hindi words intact.

### 4.4 Indic Layout, Zero-Truncation & `"EN"` Fallback Chip Rules
- **LTR Lock:** `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)` stays locked at `DairySathiTheme` root for `gu-IN`, `hi-IN`, and `en-IN`.
- **`+30%` Horizontal Buffer:** Button labels, chip groups, and card headers budget `+30%` horizontal room beyond English width (`16.dp`–`24.dp` minimum horizontal slack per row).
- **Zero `...` Ellipsis on Vital Identifiers:**
  - `BarnText` currently defaults to `maxLines = 2, overflow = TextOverflow.Ellipsis` (`BarnStrings.kt:1040-1041`).
  - **Mandatory Override Rule:** Every composable rendering **animal names**, **farmer/owner names**, **ear-tag IDs**, **vaccine/medicine names**, or **quarantine/withdrawal lock reasons** must pass `maxLines = Int.MAX_VALUE` and `overflow = TextOverflow.Clip` so long Indic names wrap cleanly onto additional vertical lines instead of truncating crucial herd IDs. (`TextOverflow.Ellipsis` is allowed solely on `BarnTopHeader` title when constrained by `2` right icon slots at `2.0x` on `360dp`.)
- **`"EN"` Fallback Chip Contract (`BarnTestTags.EN_BADGE`):**
  - Renders whenever `BarnStrings.resolve(key, locale).isEnglishFallback == true`: `11.sp` / `16.sp` (`1.45x`) Bold uppercase `"EN"` inside a `4.dp` rounded `Surface` (`cardSurface` fill, `1.dp` `cardBorder` or `2.dp` `structuralBorder` in Sunlight, `4.dp` H × `1.dp` V padding, `>= 7:1` `primaryText`).
  - At `fontScale >= 1.5f` or narrow widths, fallback labels wrap in `FlowRow` (spacing `6.dp` H / `4.dp` V) instead of rigid single-line `Row` so `"EN"` moves cleanly to line 2 without clipping or compressing text width below `50%`.

### 4.5 Dynamic Font Scaling Matrix (`1.0x`, `1.5x`, `2.0x` across `w360dp` & `w412dp`)
All Compose components must pass bounds/clipping verification across `w360dp-h800dp-xhdpi` and `w412dp-h915dp-xxhdpi` at all three `LocalDensity.fontScale` tiers:

| Surface / Layout Pattern | `1.0x` Baseline | `1.5x` Accessibility | `2.0x` Ceiling (Maximum Supported) |
| :--- | :--- | :--- | :--- |
| **Action Rows / Filter Chips / Quick Actions** | Single horizontal `Row` or `FlowRow` (`>= 60.dp` target height) | Mandatory `FlowRow` wrap (`8.dp` H/V spacing); buttons expand vertically (`heightIn(min = 60.dp)`) | Stacks 1 chip/pill per row seamlessly (`width <= maxContentWidth`, zero clipped Gujarati matras) |
| **Home / Hub KPI Grids** | `2×2` or `3×2` equal-width cards; `28.sp` digit top-left + `22.dp` icon top-right + `14.sp` label | Multi-line labels inside `heightIn(min = 96.dp)` cards; switches from `3×2` → `2×3` on `w360dp` | Reflows cleanly to **`1`-column stacked cards (`1×N`)** when `fontScale >= 1.8f` on `w360dp` so labels + `Roboto Mono` counts never squeeze |
| **`BarnTopHeader`** | `60.dp` fixed min-height, `16.dp` horizontal buffer, 1-line title + max `2` right slots | `heightIn(min = 60.dp)` expands safely if needed; `maxLines = 1` on title with `<= 2` `60.dp` right icons | Preserves `2` `60.dp` touch targets unobstructed (`modifier.weight(1f)` title slot never overlaps Search/Bell) |
| **`BarnBottomNavBar`** | `60.dp` height, 4 tabs (`Home`, `Animals`, `Health`, `Settings`), icon + `12.sp/18.sp` (`1.50x`) `1`-line label | `heightIn(min = 60.dp)`, `maxLines = 2`, `softWrap = true`, `TextOverflow.Clip` | Locked rule: `heightIn(min = 60.dp)`, `12.sp/18.sp` (`1.50x`), `maxLines = 2`, `softWrap = true`, `TextOverflow.Clip`, with nav-bar label `fontScale` clamped via `min(fontScale, 1.5f)` (body/cards/forms still scale to `2.0x`) |
| **Forms, Dialogs & Sheets** | Single-column inputs, `72.dp` sticky bottom CTA | Scrollable `Column` / `LazyColumn`; inline helper labels wrap vertically | Full vertical scroll inside `ModalBottomSheet` / `AlertDialog` with `72.dp` CTA wrapping `2` lines inside `heightIn(min = 72.dp)` |

---

## Section 5: `Dimens.kt`, Gloved Ergonomics, Navigation Chrome, Haptics/Motion & `Settings > Language & Display`

### 5.1 Complete `Dimens.kt` Token Contract (`ui/theme/Dimens.kt`)
Extends existing `BarnDimens` (`BarnTheme.kt:73-85`) in place with progressive `4.dp` rhythm and expansion-safe minimum dimensions (preserving existing `BarnDimens.*` symbol names):

| Token (`BarnDimens`) | Value | Contract & Field Ergonomics Rule |
| :--- | :--- | :--- |
| `Space4`, `Space8`, `Space12`, `Space16`, `Space20`, `Space24`, `Space32`, `Space48`, `Space64` | `4.dp` .. `64.dp` | Progressive `4.dp` spacing scale (`ScreenHorizontalMargin = Space16 = 16.dp`). |
| `MinTouchTarget` *(preserved)* | `60.dp` | Applied via **`heightIn(min = 60.dp)` / `defaultMinSize(minWidth = 60.dp, minHeight = 60.dp)`** (never fixed `height(60.dp)`). Wraps smaller `24.dp–32.dp` icons, checkboxes, radios, and filter chips inside full `60.dp` hit boxes. |
| `PrimaryCtaHeight` / `ListRowMinHeight` | `72.dp` / `72.dp` | Applied via `heightIn(min = 72.dp)` for form Save/Submit/Delete sticky CTAs (`CONSTRAINTS.md` §6) and tappable herd/action list rows. |
| `QuickActionCardMinHeight` | `80.dp` | `QuickActionsSheet` tile minimum height (`min 72.dp × 72.dp` gloved target inside 2-column grid). |
| `InteractiveGap` | `16.dp` | Minimum non-interactive dead zone separating adjacent interactive actions (e.g., Cancel vs. Save, Delete vs. Restore, FAB above nav bar) to stop wet/gloved fat-finger misfires. |
| `HeaderHeight` *(preserved)* | `60.dp` | `heightIn(min = 60.dp)` plus `statusBarsPadding()` (`HeaderHorizontalBuffer = 16.dp`). |
| `BottomNavHeight` *(preserved)* | `60.dp` | `heightIn(min = 60.dp)` plus `navigationBarsPadding()`. |
| `DrawerWidth` / `DrawerTabletWidth` | `280.dp` / `320.dp` | Mobile `280.dp`; `320.dp` when `WindowSizeClass` width is Medium/Expanded (`>= 600.dp`). |
| `FabNormal` / `FabLarge` *(preserved)* | `56.dp` / `64.dp` | `FabBarClearance = 16.dp` measured **relative** to the rendered `BarnBottomNavBar`. **Single Bottom-Padding Rule (No Double Stacking):** Root screen composables keep `Modifier.padding(innerPadding)` from `Scaffold` (which already accounts for `BarnBottomNavBar` + `navigationBarsPadding()`), and inner scrollable containers add **only** `FabLarge + FabBarClearance` (`80.dp` when FAB is visible, `0.dp` on `FormOrSettingsRoutes` where FAB is hidden) — removing `HomeScreen.kt:98`'s hardcoded `104.dp` double-stack. |
| `CardRadius`, `HeroCardRadius`, `ChipRadius`, `NavPillRadius` | `12.dp`, `16.dp`, `8.dp`, `12.dp` | Standardized shapes (`SettingsCard` upgrades from `8.dp` -> `12.dp`; outer dashboard section cards `16.dp`; filter/action chips `8.dp`). |
| `DividerBorder` / `CardBorder`, `StructuralBorder`, `ZeroElevation` | `1.dp`, `2.dp`, `0.dp` | `UI_FLAT_OK` (`0` `.shadow(` or `.px(` literals across all 3 modes). |

- **Bottom-40% Dominant Thumb-Zone Invariant:** Read-only herd metrics and alert summaries sit in the upper `60%`; primary CTAs, `BarnBottomNavBar`, `ContextAwareFab`, `QuickActionsSheet`, and form step confirmations live inside the bottom `40%` thumb arc. Optional V2 left-handedness toggle (`Spec 20.1.12`) stays cleanly deferred behind future `FabAlignment` extension.

### 5.2 Navigation Chrome Contracts (`targetSdk = 36` Edge-to-Edge, [BarnScaffold.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/java/com/vghost/dairysathiapp/ui/chrome/BarnScaffold.kt))
1. **`BarnTopHeader` (Strict Max-2 Right Slots):**
   - Root container applies opaque `cardSurface` (or `canvas`) + `statusBarsPadding()` + `heightIn(min = 60.dp)` + `padding(horizontal = 16.dp)` so status-bar clock/battery glyphs never collide with topbar text (`edge-to-edge`).
   - Left (`60.dp` box): `☰` Menu on root tabs (`Home`, `Animals`, `Breeding/Health`, `Settings`) or `←` Back on child/form screens (`BarnTestTags.HEADER_LEFT_BUTTON`).
   - Center (`Modifier.weight(1f)`): `maxLines = 2` localized title (`BarnText`), clipping/ellipsizing only at extreme `2.0x` on `360dp`.
   - Right (**max 2 `60.dp` slots**): `Search` (`HEADER_SEARCH_BUTTON`) and `Notifications` (`HEADER_NOTIFICATIONS_BUTTON`, with semantic unread dot/count badge). **Zero language toggle icon** (`Spec 21.1.6`), keeping Indic titles legible at `360dp`.
   - **Offline / Sync Status Placement:** Offline-first status (`isOffline` pill) lives in `BarnNavigationDrawerContent` sticky header (`BarnScaffold.kt:291`) and optionally a subtle `HomeScreen` header subtitle — **never** consuming a 3rd right-hand header slot. Currently **read-only status** (`Local-only offline mode`); interactive Sync Status bottom-sheet stays deferred until V2 cloud sync.
2. **`BarnBottomNavBar` (4 Active Tabs, Zero Animation, IME/Form/Media Auto-Hide):**
   - Root container applies `cardSurface` + `navigationBarsPadding()` + `1.dp` top `dividerBorder` + `heightIn(min = 60.dp)`. **Automatically hides** when the software keyboard is open (`WindowInsets.ime.getBottom(LocalDensity.current) > 0`, avoiding `@ExperimentalLayoutApi` `WindowInsets.isImeVisible`), when `currentRoute in FormOrSettingsRoutes` (full-screen data entry forms — keeping `SETTINGS`/`BACKUP_RESTORE` visible or split as `FullScreenFormRoutes`), or when a full-screen media/photo viewer is open.
   - Renders **`4` active MVP tabs** (`Home`, `Animals`, `સંવર્ધન/આરોગ્ય` Breeding & Health, `Settings`) driven by `List<BottomNavDestination>` (`BarnNavGraph.kt`, extensible to `5` tabs in Slice 4/5 with **zero placeholder tabs** now).
   - **Zero Slide Animation (`animation: none`):** Immediate `BarnTestTags.bottomTab(route)` selection swap; equal-width (`weight(1f)`) `60.dp` hit boxes; `12.sp/18.sp` (`1.50x`) `maxLines = 2`, `softWrap = true`, `TextOverflow.Clip` label capped at `min(fontScale, 1.5f)` below every icon.
   - Selection styling via `LocalBarnColors`: `#DBEAFE` pill + `#1E40AF` (or `#111827`) filled icon/text (`#374151` inactive in `SUNLIGHT_FLAT`, `#6B7280` in `STANDARD`), `#450A0A` pill + `#F59E0B`/`#FCA5A5` in `NIGHT_VISION`.
3. **`BarnNavigationDrawerContent` (`280.dp` Mobile / `320.dp` Tablet):**
   - **Sticky Farm Profile Header:** (`statusBarsPadding()` + `16.dp` padding) displays `ownerName`, `farmSubtitle`, `farmerId` (`guest_<UUID>`), read-only `isOffline` pill, **plus a compact `FlowRow` 1-tap `Auto / Sun / Night / Std` quick theme switch** (persisting synchronously per §2.3) so field workers switch themes in 2 taps without leaving Home.
   - Lists MVP routes (`Home`, `Animals`, `Trash`, `Breeding`, `Health`, `EVP Guide`, `Settings`, `Backup`, `Help/About`).
   - **Dynamic Sticky Schema Footer:** Replaces the stale `"schema_v3.2.0"` string at `BarnScaffold.kt:422` with dynamic runtime constants (`Room v${DairySathiDatabase.SCHEMA_VERSION} • ${resolveAppVersionName(context)}` sourced from `DairySathiDatabase.SCHEMA_VERSION = 5` + `PackageManager.getPackageInfo(...)` with `runCatching` fallback so `buildFeatures.buildConfig = true` is not required, tagged `BarnTestTags.DRAWER_FOOTER`).
4. **`ContextAwareFab` & `QuickActionsSheet`:**
   - Visible on root tabs inside `Scaffold` (`56.dp` Normal / `64.dp` Large, `16.dp` end margin & `FabBarClearance = 16.dp` relative to the rendered `BarnBottomNavBar`); **strictly hidden** on `FormOrSettingsRoutes` (`AnimalForm`, Breeding/Health forms, `Settings`, `AppLock`, `Onboarding`).
   - Uses `LocalBarnColors.fabContainer` / `fabContent` (`#1E40AF`/`#FFFFFF` in Sunlight & Standard; `#F59E0B`/`#000000` in Night Vision — eliminating hardcoded `#2563EB` drift).
   - Single tap triggers primary route action (e.g., Add Animal / Session Entry); `1s` long-press fires `50ms` haptic and opens `QuickActionsSheet` (`>= 3` pinned `QuickActionCardMinHeight = 80.dp` cards on `colors.cardSurface`, upgraded from `colors.canvas`/`60.dp` + quick theme bar) over **`scrimColor = colors.modalScrim`** (`Color.Black.copy(alpha = 0.80f)`, applied identically to `EligibleFemalePickerSheet` and all `ModalBottomSheet`s — intentionally superseding earlier `60%` / M3 `32%` defaults).

### 5.3 Tactile Haptics (`BarnHaptics`), Visual Feedback & Motion Compliance
Replaces ad-hoc `HapticFeedbackType.TextHandleMove` / `LongPress` calls in `BarnScaffold.kt` with a centralized `BarnHaptics` utility backed by `VibratorManager.defaultVibrator` on `API 31+` (`Build.VERSION_CODES.S`) and `@Suppress("DEPRECATION") VIBRATOR_SERVICE` on `API 26–30` with `VibrationEffect` (API 26+):
- **Manifest & Device Guards (Phase 3 Pre-Flight):** `android.permission.VIBRATE` is currently **absent** from [AndroidManifest.xml](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/AndroidManifest.xml) and must be added in Phase 3 (`T04`). Every `VibrationEffect` call guards with `vibrator?.hasVibrator() == true` (safe no-op fallback to Compose `LocalHapticFeedback` on tablets, Chromebooks, and Robolectric):

| Interaction Event | Duration / Pattern | Paired Visual Feedback |
| :--- | :--- | :--- |
| **Tab / Action Button / Chip Tap** | `10ms` crisp one-shot pulse | Instant `selectedPillContainer` / `pressedAccent` state swap |
| **Record Save / Backup Confirmed** | `30ms` firm one-shot pulse | `BarnSnackbarHost` themed confirmation banner (mode-locked, zero OS white `Toast`) |
| **`1s` FAB Long-Press (`QuickActionsSheet`)** | `50ms` deep confirmation pulse | `80%` black scrim + `QuickActionsSheet` elevation-free slide/open |
| **Validation Error / Hard Safety Lock** *(Male milking, withdrawal, `<30d` calf)* | `2×20ms` double pulse (`[0, 20, 40, 20]`) | `structuralBorder`/`dangerBorder` (`2.dp`) + semantic error banner (`>= 7:1` AAA) |

- **Motion & `Reduce Motion` Compliance:** Bottom navigation transitions stay `0ms` animated (`animation: none`). Theme switches stay `0ms` instant (`< 100ms` total recomposition, zero bright-frame fade into `NIGHT_VISION`). Any subtle sheet/dialog motion inspects OS `Settings.Global.ANIMATOR_DURATION_SCALE` and snaps to `0ms` when Reduce Motion is enabled.

### 5.4 Unified `Settings > Language & Display` (`SettingsScreen.kt` Refactor)
Preserves `SettingsTestTags.SECTION_APPEARANCE` (`SettingsScreen.kt:150-199`) and `SettingsViewModel` state while replacing all hardcoded English strings (`"Theme, Language & Controls"`, `mode.name`, `loc.tag`, `"FAB: ..."`, `"Form: ..."`) with `BarnStrings` keys across `gu-IN`, `hi-IN`, and `en-IN`:
- **Theme Preference Chips (`FlowRow`, `heightIn(min = 60.dp)`):** `Auto (Clock)` (`AUTO_SCHEDULE`), `Sunlight` (`SUNLIGHT_FLAT`), `Night Vision` (`NIGHT_VISION`), `Standard` (`STANDARD`), paired with localized schedule subtitle (`04:00–05:59 Night • 06:00–19:59 Sunlight • 20:00–03:59 Standard`).
- **`< 100ms` Live Preview Card:** Embedded directly below theme & language controls rendering a compact live card with sample ear-tag (`GJ-18-042`, `tagMono`), Indian currency (`₹1,50,000`, `currencyMono`), KPI count (`12`, `kpiTileDigit`), and localized semantic badge (`BarnText`) — proving instant contrast and indic-script rendering before leaving Settings.
- **Language, FAB Size, Form Mode & Pinned Actions:** Localized `FlowRow` chips (`ગુજરાતી`, `हिन्दी`, `English`; FAB `56.dp Normal` / `64.dp Large`; Form `Quick (6)` / `Detailed (9)`; Pinned Quick Actions enforcing `>= 3` minimum with `BarnStrings` labels).

### 5.5 High-Density Iconography & `material-icons-core` Asset Rule
- **Filled Active / Outlined Inactive Contrast:** Extend `BottomNavDestination(route, labelResKey, selectedIcon, unselectedIcon = selectedIcon, ...)` so active tabs render **filled** icons (`Icons.Default.Home`, `Icons.AutoMirrored.Filled.List`, `Icons.Default.Favorite`, `Icons.Default.Settings`) and inactive tabs render **outlined** icons (`Icons.Outlined.Home`, `Icons.AutoMirrored.Outlined.List`, `Icons.Outlined.FavoriteBorder`, `Icons.Outlined.Settings`) with `>= 2.dp` visual stroke thickness (`primaryText` / `secondaryText` contrast `>= 7:1` in `SUNLIGHT_FLAT` & `NIGHT_VISION`).
- **APK Size Discipline (`material-icons-core` Only):** [gradle/libs.versions.toml](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/gradle/libs.versions.toml) only pulls `androidx.compose.material:material-icons-core`. **Do NOT add `material-icons-extended`** (bloats APK size on rural handsets). Verify exact `Icons.Outlined.*` presence (`FavoriteBorder` rather than `Favorite`) and add any missing outlined/filled or dairy-specific glyph (cow/buffalo species, syringe/deworming, ear-tag, milk can) in Phase 3 as lightweight static `<vector>` XML drawables (`24.dp`, `2.dp` stroke) inside `app/src/main/res/drawable/`.

---

## Section 6: Visual Proof Matrix, Existing Test Update Ledger, Phase 2A/2B Contracts & Pre-Implementation Gates

### 6.1 Visual Proof & Accessibility Matrix (`BarnVisualProofTest` + v2 Expansions)
Executed uncached via `adev ./gradlew testDebugUnitTest --rerun-tasks --no-daemon` across all dimensions below before merging Phase 3:

| Proof Axis | Required Verification Targets | Pass Criteria / Assertions |
| :--- | :--- | :--- |
| **Viewports** | `w360dp-h800dp-xhdpi` (compact), `w412dp-h915dp-xxhdpi` (standard) | Non-zero bounds on all CTAs/nav tabs/FAB, zero horizontal overflow, zero system-bar overlap. |
| **Dynamic Font Scale** | `1.0x`, `1.5x`, `2.0x` | `FlowRow` wrapping verified at `>= 1.5x`; `1`-column KPI stack at `2.0x` on `w360dp`; Indic line-height ratio `1.45..1.60` (`1.50x`) across all Indic-capable `BarnTypography` slots (`heroKpi`/`kpiTileDigit`/`currencyMono` numeric-only tested separately); zero `...` ellipsis truncation on animal names, ear tags, or lock reasons. |
| **3 Themes + Auto Clock** | `SUNLIGHT_FLAT`, `STANDARD`, `NIGHT_VISION` + `AUTO_SCHEDULE` (`Clock.fixed`) | Exact `LocalBarnColors` surface/border/accent/FAB tokens (`#F1F5F9`/`#FFFFFF`/`#1E40AF` Sunlight; `#F9FAFB`/`#FFFFFF`/`#1E40AF` Standard; `#000000`/`#1A0505`/`#260909`/`#FCA5A5`/`#F59E0B` Night); zero G/B leaks in `NightVisionRedTintFilter` (`G == 0f`, `B == 0f` matrix check). |
| **Locales & Digits** | `gu-IN` (primary), `hi-IN`, `en-IN` | Zero raw English enum keys (`SUNLIGHT_FLAT`, `mode.name`, `loc.tag`) under `gu-IN`/`hi-IN`; `BarnTestTags.EN_BADGE` visible on fallback probe; ASCII `0–9` digits enforced (`<30દિ`, `₹1,50,000`, `DD/MM/YYYY`) across all 3 locales. |
| **Edge-to-Edge & Chrome** | `BarnTopHeader`, `BarnBottomNavBar`, `BarnNavigationDrawerContent`, `ContextAwareFab`, `QuickActionsSheet`, `Settings` | `statusBarsPadding()` + `navigationBarsPadding()`, `HEADER_LANG_TOGGLE` absent (`count == 0`, max `2` right header slots), `>= 60.dp` controls, `>= 72.dp` CTAs/list rows & `>= 80.dp` quick-action tiles, dynamic `>= 16.dp` FAB clearance above `BarnBottomNavBar` (no double `innerPadding`), `BottomNav` hidden on IME (`WindowInsets.ime.getBottom > 0`) and `FormRoutes`, `modalScrim` `0.80f` on sheets. |
| **Static Hygiene Gates** | Source tree static checks + optional device check | `ZERO_ANDROID_IMPORTS` in `domain/`, `UI_FLAT_OK` (`0` `.px(` or `.shadow(` in `ui/`), zero inline non-theme `Color(0x|Color\.White|Color\.Black` drift in `ui/`, plus optional user-approved `adb install -r` + `adb logcat -d *:E` smoke check on device. |

### 6.2 Verified Existing Test & Assertion Update Ledger
Read-only audit across `app/src/test/` verified exact existing assertions that intentionally change with Design System v2 (all remaining suites — including `HomeDashboardVisualCraftTest.kt`, `Slice2BarnVisualProofTest.kt`, and `Slice3BarnVisualProofTest.kt` — contain zero conflicting hex literals and stay intact + expand for v2):

| Existing Test File | Verified Outdated Assertion / Call Site | v2 Replacement Assertion / Target | Owner |
| :--- | :--- | :--- | :--- |
| [BarnLocaleAndThemeTest.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/test/java/com/vghost/dairysathiapp/ui/BarnLocaleAndThemeTest.kt) (`:89-95`) | Asserts `SunlightFlatColors.canvas == Color(0xFFFFFFFF)` and `fabContainer == Color(0xFF111827)`. | Update to `Color(0xFFF1F5F9)` canvas, `Color(0xFFFFFFFF)` `cardSurface`, `Color(0xFF1E40AF)` `fabContainer`, `Color(0xFF111827)` `primaryCtaContainer`; add `BarnThemeMode.STANDARD` assertions. | `T06` |
| [BarnLocaleAndThemeTest.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/test/java/com/vghost/dairysathiapp/ui/BarnLocaleAndThemeTest.kt) (`:236`) | Asserts `onNodeWithText("schema_v3.2.0").assertIsDisplayed()`. | Update to `BarnTestTags.DRAWER_FOOTER` matching dynamic `Room v${DairySathiDatabase.SCHEMA_VERSION}` + `packageInfo.versionName` string. | `T04` / `T06` |
| [BarnVisualProofTest.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/test/java/com/vghost/dairysathiapp/ui/BarnVisualProofTest.kt) (`:250`, `:263-267`) | Asserts `SunlightFlatColors.canvas == Color(0xFFFFFFFF)` and `BarnTypography` core list ratios `1.45..1.60`. | Update `canvas` to `Color(0xFFF1F5F9)` + `fabContainer == Color(0xFF1E40AF)`; keep core 5 Indic slots at `1.50x` (`1.45..1.60`), add separate numeric-only (`1.25x`/`1.40x`) + `2.0x` scale & `STANDARD` proofs. | `T06` |
| [ProfileHomeAndSettingsTest.kt](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/test/java/com/vghost/dairysathiapp/ui/ProfileHomeAndSettingsTest.kt) (`:383`) | Calls `SettingsAction.SetTheme(BarnThemeMode.NIGHT_VISION)` directly. | Update signature to `BarnThemePreference` (or keep backward-compatible adapter), verify `"AUTO_SCHEDULE"` & `"STANDARD"` persistence plus localized `Settings > Language & Display` labels & live preview card. | `T05` / `T06` |

### 6.3 New Unit & Integration Test Contracts
- **`ThemeScheduleResolverTest` (`domain/`, pure JVM):** `Clock.fixed` boundary tests across `03:59 -> 04:00 -> 05:59 -> 06:00 -> 19:59 -> 20:00 -> 23:59`, `nextBoundaryMillis` `>= 1_000L` clamp & midnight wrap (`23:59 -> 04:00`), DST/TZ changes, plus `BarnThemePreference.fromPersisted` (`"AUTO_SCHEDULE"`, `"AUTO"` alias, legacy `"SUNLIGHT_FLAT"`/`"NIGHT_VISION"`, corrupt/null fallback).
- **`DisplayCacheAndSyncTest` (DataStore + Room integration):**
  - `ReplaceFileCorruptionHandler` recovery when `barn_display_cache.preferences_pb` contains corrupt bytes.
  - Zero-flicker frame-1 boot read resolving cached `NIGHT_VISION` / cold-start `AUTO_SCHEDULE` (`04:30 AM` test) and `onboarding_completed` flag before first Compose draw.
  - `DisplayPreferenceStore` / `ThemeController` `Mutex` + `mutationVersion` + `activeThemeFlow` preventing stale Room emissions from snapping back optimistic `StateFlow` updates; column-scoped `UPDATE user_preferences SET theme_mode = :themeMode WHERE pref_id = 1` rollback when DAO throws `SQLiteException`, leaving `pin_hash` / `lockout_until_epoch_ms` / `locale_code` untouched and DataStore un-mirrored.
  - Authoritative Room → DataStore overwrite via `DisplayCacheSynchronizer.reconcileFromDb()` after DB preference mutation, v1→v2 upgrade backfill, or reset (scoped strictly to DB state without modifying `LocalBackupManager` JSON format).
- **`TypographyAndHapticsTest`:**
  - `BarnTypography` API `29+` weight-keyed `Typeface.CustomFallbackBuilder` + API `26–28` / Robolectric fallback behavior (`ZERO` crash when font resource missing or API `< 29`).
  - `BarnHaptics` `vibrator?.hasVibrator() == false` safe no-op, expected durations (`10ms`, `30ms`, `50ms`, `[0,20,40,20]`), and OS `Reduce Motion` (`ANIMATOR_DURATION_SCALE == 0f`) `0ms` transition check.
  - `NightVisionRedTintFilter` pixel/channel matrix assertion verifying green row & blue row coefficients `== 0f`.

### 6.4 Phase 2B Tracer-Bullet Ticket Preview (`T01`–`T06`) & Phase 3 Pre-Flight Gates
- **Dependency-Ordered Ticket Sketch:**
  1. **`T01` — Pure Domain Models & Schedule Clock (`domain/`):** `BarnThemePreference`, `BarnThemeMode.STANDARD`, `ThemeScheduleResolver`, `ThemeScheduleResolverTest` (`ZERO_ANDROID_IMPORTS`).
  2. **`T02` — DataStore Cache, Column-Scoped Room `UPDATE`s & Zero-Flicker Boot:** `BarnDisplayCache` (including `onboarding_completed`), `UserPreferencesDao` column-scoped `@Query UPDATE`s across all writers (`Settings`, `Onboarding`, `AppLock`) + `INSERT OR IGNORE` row-1 bootstrap, `DisplayPreferenceStore`/`ThemeController` (`Mutex`/`mutationVersion`/`activeThemeFlow`), `DisplayCacheSynchronizer`, `MainActivity` zero-flicker init + `ON_RESUME`/`ON_START`-`ON_STOP` `RECEIVER_NOT_EXPORTED` clock receiver.
  3. **`T03` — `res/font/*.ttf` Assets + `Color.kt`/`Typography.kt`/`Dimens.kt`/`Theme.kt`:** Asset pre-flight + licenses, full 3-mode `BarnColors` & complete M3 `ColorScheme` (`inverseSurface`, `tertiary*`, `modalScrim`), `G=0`/`B=0` `NightVisionRedTintFilter`, weight-keyed `CustomFallbackBuilder` (`API 29+`) + `SansSerif`/`Monospace` (`API 26–28`), `BarnDimens` extensions (keeping `BarnTheme.kt` wrappers intact).
  4. **`T04` — `BarnScaffold`, `BarnHaptics` & Color Drift Cleanup:** Dynamic `FabBarClearance` (no double `innerPadding`), IME/Form/media `BarnBottomNavBar` auto-hide + clamped `12.sp/18.sp` labels + `BottomNavDestination` icon pairs, `SCHEMA_VERSION` + `PackageManager` drawer footer, `BarnHaptics` (`API 31+` `VibratorManager`) + `VIBRATE` permission, `0.80f` `modalScrim` on sheets, replace all `Color(0x|Color\.White|Color\.Black` literals across `ui/` + lightweight `<vector>` drawables where needed.
  5. **`T05` — Unified `Settings > Language & Display`, Quick Toggle & Digit Cleanup:** Localized Settings section + `<100ms` live preview card, Drawer/Sheet quick theme switch, cleanup of `23` Indic-numeral strings in `BarnStrings.kt` to ASCII `0–9`.
  6. **`T06` — Full Visual Proof & Regression Suite:** Update test ledger suites (`§6.2`) + expand `w360dp`/`w412dp` × `1.0x`/`1.5x`/`2.0x` × 3 modes × 3 locales proofs.
- **Phase 3 Pre-Implementation Approval Gates (Do NOT Run Until Approved):**
  1. Add `androidx.datastore:datastore-preferences:1.3.0` to [libs.versions.toml](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/gradle/libs.versions.toml) & [app/build.gradle.kts](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/build.gradle.kts).
  2. Bundle & verify offline `.ttf` font assets (`Inter`, `Roboto Mono`, `Noto Sans Gujarati`, `Noto Sans Devanagari`) + `SIL OFL 1.1` license attribution under `docs/licenses/`.
  3. Add `<uses-permission android:name="android.permission.VIBRATE" />` to [AndroidManifest.xml](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/app/src/main/AndroidManifest.xml).
  4. **Contract Amendment (`[MAJOR] #7`):** Approve updating `#2563EB` → `#1E40AF` (`8.72:1` AAA) in [CONSTRAINTS.md](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/CONSTRAINTS.md) §6 and [.interface-design/system.md](file:///data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi/.interface-design/system.md).
  5. **Clean Branch Hygiene Before Editing Code:** Isolate uncommitted Slice 3/4 docs, `GLOSSARY.md`, `skills-lock.json`, and `.agents/skills/` cleanly from `feat/home-dashboard-visual-polish` (`c814ed8`) — commit or branch cleanly from `master` per user direction so Design System v2 commits stay atomic.

### 6.5 Phase 2B Exit Criteria & Next Step (`Phase 3`)
- **Phase 2A Resolution Status:** **`17 / 17` findings closed (`4` `[BLOCKER]`, `9` `[MAJOR]`, `4` `[MINOR]`)**.
- **Phase 2B Artifacts Locked:** [design-system-field-first-v2-contracts.md](design-system-field-first-v2-contracts.md) & [docs/tickets/design-system-v2/](../tickets/design-system-v2/README.md) (`T01`–`T06`).
- **Phase 7 Merged-Contract Drift Sync (`master` @ `aefa5dd`, 2026-12-20):**
  - **Runtime Versioning:** `DairySathiDatabase.SCHEMA_VERSION = 5` + `PackageManager.getPackageInfo` (API `33+` `PackageInfoFlags.of(0L)`, zero `buildFeatures.buildConfig = true`).
  - **Dynamic Typography & Reflow:** `BarnTypography` exposes `@Composable @ReadOnlyComposable` getters reading `LocalBarnTypography.current` (`defaultTokens` retained for non-composable callers/tests, `63770c6`); `HomeScreen.kt:94` sets `stackSingleColumn = fontScale >= 1.8f && screenWidthDp < 400`; unused `FabBottomClearance` deleted (`FabBarClearance = 16.dp` retained).
  - **DataStore & Fonts (Measured):** `androidx.datastore:datastore-preferences:1.3.0`; `10` static `.ttf` files (`2,238,584` B raw / `1,042,787` B deflated) inside `17,614,022`-byte `app-debug.apk`. `Roboto Mono v3.001` is `SIL OFL 1.1` (`docs/licenses/FONTS_ATTRIBUTION.md:8`) and omits `₹` (`U+20B9`), handled by chaining `Inter` `500/700` inside `BarnFontResolver.buildRobotoMono`.
  - **Draft-Write SLA Probe (`11aba5e`):** `DairySathiDatabaseContractTest` runs `n=11, warmup=3` against on-disk SQLite asserting `min < 10.0ms`, `median < 20.0ms`, `max < 250.0ms` under Termux ARM64 Robolectric contention (Phase 6 measured `min=4.884ms median=8.632ms max=22.915ms`); quiet CI / on-device `androidTest` certifies median `< 10.0ms`.
  - **Post-Merge Phone Checks:** `6` `PENDING_DEVICE` checks waived for post-merge handset smoke verification (tracked in `progress.md` and `retro.md`).
