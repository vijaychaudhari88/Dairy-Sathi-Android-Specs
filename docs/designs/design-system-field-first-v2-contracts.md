# Dairy Sathi — Field-First Design System v2 Locked Contracts

> **Status:** **Merged to `master` @ `aefa5dd` (Phase 7 archived)** *(Phase 2A `17/17` findings closed; `T01`–`T06` + `63770c6` merged, uncached `38` suites / `230` tests passed, `app-debug.apk` `17,614,022` bytes)*  
> **Parent Spec:** [design-system-field-first-v2.md](design-system-field-first-v2.md)  
> **Baseline:** `feat/home-dashboard-visual-polish` @ `c814ed8` (`Room v5`, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`)  
> **Package Root:** `com.vghost.dairysathiapp`

---

## 1. Pure Kotlin Domain (`domain/` — `ZERO_ANDROID_IMPORTS`)

### 1.1 Persisted Preference vs. Runtime Mode (`domain/model/BarnThemeModels.kt`)
*Replaces `BarnThemeMode` inside `DomainModels.kt` cleanly or moves to `BarnThemeModels.kt` in the same package `com.vghost.dairysathiapp.domain.model` so all existing imports keep compiling:*
```kotlin
package com.vghost.dairysathiapp.domain.model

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
            else -> SUNLIGHT_FLAT // Safe fallback for null/unknown backup or corrupt value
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

### 1.2 Clock Schedule Resolver (`domain/theme/ThemeScheduleResolver.kt`)
```kotlin
package com.vghost.dairysathiapp.domain.theme

import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import java.time.Clock
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime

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

---

## 2. Data Layer: Room Column-Scoped `UPDATE`s & DataStore Sync Bridge (`data/`)

### 2.1 `DairySathiDatabase.SCHEMA_VERSION` (`data/local/DairySathiDatabase.kt`)
- Retain `@Database(..., version = 5, exportSchema = true)` (`Room v5` unchanged; zero schema JSON bump).
- Add explicit runtime constant in `DairySathiDatabase.companion`:
```kotlin
const val SCHEMA_VERSION = 5
```

### 2.2 Column-Scoped `UserPreferencesDao` (`data/local/dao/Daos.kt`)
Eliminates ALL competing read-modify-write `upsert(...)` (`OnConflictStrategy.REPLACE`) mutations across `SettingsViewModel`, `RoomOnboardingRepository`, `RoomAppLockRepository`, and `ThemeController` (`UserPreferencesEntity` has NO `updated_at` column):
```kotlin
@Dao
interface UserPreferencesDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(prefs: UserPreferencesEntity): Long

    @Query("SELECT * FROM user_preferences WHERE pref_id = 1")
    fun observe(): Flow<UserPreferencesEntity?>

    @Query("SELECT * FROM user_preferences WHERE pref_id = 1")
    suspend fun get(): UserPreferencesEntity?

    // --- Column-scoped display updates (zero clobbering of PIN/lockout/backup state) ---
    @Query("UPDATE user_preferences SET theme_mode = :themeMode WHERE pref_id = 1")
    suspend fun updateThemeMode(themeMode: String): Int

    @Query("UPDATE user_preferences SET locale_code = :localeCode WHERE pref_id = 1")
    suspend fun updateLocaleCode(localeCode: String): Int

    @Query("UPDATE user_preferences SET fab_size = :fabSize WHERE pref_id = 1")
    suspend fun updateFabSize(fabSize: String): Int

    @Query("UPDATE user_preferences SET form_mode = :formMode WHERE pref_id = 1")
    suspend fun updateFormMode(formMode: String): Int

    @Query("UPDATE user_preferences SET pinned_quick_actions_json = :pinnedJson WHERE pref_id = 1")
    suspend fun updatePinnedQuickActions(pinnedJson: String): Int

    @Query("UPDATE user_preferences SET backup_retention_count = :count WHERE pref_id = 1")
    suspend fun updateBackupRetentionCount(count: Int): Int

    @Query("UPDATE user_preferences SET drive_backup_enabled = :enabled WHERE pref_id = 1")
    suspend fun updateDriveBackupEnabled(enabled: Boolean): Int

    @Query(
        """
        UPDATE user_preferences
        SET active_farmer_id = :farmerId,
            locale_code = :localeCode,
            theme_mode = :themeMode,
            onboarding_completed = 1
        WHERE pref_id = 1
        """
    )
    suspend fun updateOnboardingCompleted(
        farmerId: String,
        localeCode: String,
        themeMode: String
    ): Int

    // --- Column-scoped AppLock / Biometric updates ---
    @Query(
        """
        UPDATE user_preferences
        SET pin_hash = :pinHash,
            pin_salt = :pinSalt,
            failed_pin_attempts = 0,
            lockout_until_epoch_ms = NULL,
            is_locked = 0,
            last_backgrounded_epoch_ms = NULL
        WHERE pref_id = 1
        """
    )
    suspend fun updatePinConfigured(pinHash: String, pinSalt: String): Int

    @Query("UPDATE user_preferences SET biometric_enabled = :enabled WHERE pref_id = 1")
    suspend fun updateBiometricEnabled(enabled: Boolean): Int

    @Query("UPDATE user_preferences SET last_backgrounded_epoch_ms = :epochMs WHERE pref_id = 1")
    suspend fun updateLastBackgrounded(epochMs: Long): Int

    @Query("UPDATE user_preferences SET is_locked = :locked WHERE pref_id = 1")
    suspend fun updateIsLocked(locked: Boolean): Int

    @Query(
        """
        UPDATE user_preferences
        SET is_locked = 0,
            failed_pin_attempts = 0,
            lockout_until_epoch_ms = NULL,
            last_backgrounded_epoch_ms = NULL
        WHERE pref_id = 1
        """
    )
    suspend fun updateUnlocked(): Int

    @Query(
        """
        UPDATE user_preferences
        SET is_locked = 1,
            failed_pin_attempts = :attempts,
            lockout_until_epoch_ms = :lockoutUntilEpochMs
        WHERE pref_id = 1
        """
    )
    suspend fun updateFailedPinAttempt(attempts: Int, lockoutUntilEpochMs: Long?): Int
}
```
- **Row-1 Bootstrap Contract:** Whenever onboarding finishes (`completeOnboarding`) or a display write sees `update*(...) == 0`, call `insertIfAbsent(UserPreferencesEntity(activeFarmerId = ..., themeMode = BarnThemePreference.AUTO_SCHEDULE.name, ...))` once before retrying the column-scoped `UPDATE`. Keep legacy `upsert(prefs)` `@Deprecated` or remove if zero callers remain.

### 2.3 DataStore Cache, Snapshot & Centralized `ThemeController` (`data/preferences/`)
```kotlin
package com.vghost.dairysathiapp.data.preferences

import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FormMode

data class BarnDisplaySnapshot(
    val themePreference: BarnThemePreference = BarnThemePreference.AUTO_SCHEDULE,
    val locale: BarnLocale = BarnLocale.GU,
    val fabSize: FabSize = FabSize.NORMAL,
    val formMode: FormMode = FormMode.QUICK,
    val onboardingCompleted: Boolean = false,
    val isCacheHydrated: Boolean = false
)

interface BarnDisplayCache {
    suspend fun readSnapshot(): BarnDisplaySnapshot
    suspend fun writeSnapshot(snapshot: BarnDisplaySnapshot)
    suspend fun writeTheme(preference: BarnThemePreference)
    suspend fun writeLocale(locale: BarnLocale)
    suspend fun writeFabSize(fabSize: FabSize)
    suspend fun writeFormMode(formMode: FormMode)
    suspend fun writeOnboardingCompleted(completed: Boolean)
}
```
- **`DataStoreBarnDisplayCache` Implementation Details:**
  - Singleton DataStore via `PreferenceDataStoreFactory.create(corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }) { context.preferencesDataStoreFile("barn_display_cache") }` (also injectable `DataStore<Preferences>` constructor for Robolectric/TempDir unit tests).
  - Keys (`Preferences.Key`):
    - `CACHE_SCHEMA_VERSION = intPreferencesKey("cache_schema_version")` (`CURRENT_CACHE_VERSION = 1`)
    - `THEME_PREFERENCE = stringPreferencesKey("theme_preference")`
    - `LOCALE_CODE = stringPreferencesKey("locale_code")`
    - `FAB_SIZE = stringPreferencesKey("fab_size")`
    - `FORM_MODE = stringPreferencesKey("form_mode")`
    - `ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")`
  - Missing/corrupt file returns `BarnDisplaySnapshot(themePreference = BarnThemePreference.AUTO_SCHEDULE, isCacheHydrated = false)` without throwing.

```kotlin
class DisplayPreferenceStore(
    private val db: DairySathiDatabase,
    private val displayCache: BarnDisplayCache,
    private val initialSnapshot: BarnDisplaySnapshot,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val writeMutex = Mutex()
    private var mutationVersion: Long = 0L

    private val _snapshotFlow = MutableStateFlow(initialSnapshot)
    val snapshotFlow: StateFlow<BarnDisplaySnapshot> = _snapshotFlow.asStateFlow()

    private val _activeThemeFlow = MutableStateFlow(
        ThemeScheduleResolver.resolve(initialSnapshot.themePreference, clock)
    )
    val activeThemeFlow: StateFlow<BarnThemeMode> = _activeThemeFlow.asStateFlow()

    fun refreshSchedule(nowClock: Clock = clock) {
        val currentPref = _snapshotFlow.value.themePreference
        _activeThemeFlow.value = ThemeScheduleResolver.resolve(currentPref, nowClock)
    }

    suspend fun updateThemePreference(preference: BarnThemePreference): Result<Unit>
    suspend fun updateLocale(locale: BarnLocale): Result<Unit>
    suspend fun updateFabSize(fabSize: FabSize): Result<Unit>
    suspend fun updateFormMode(formMode: FormMode): Result<Unit>
    suspend fun reconcileFromDb(): BarnDisplaySnapshot
}
```
- **Serialized Concurrency & Rollback Contract:**
  - Every `update*(...)` acquires `writeMutex.withLock`:
    1. Saves `previous = _snapshotFlow.value`.
    2. Increments `mutationVersion` and optimistically publishes updated `BarnDisplaySnapshot` + `_activeThemeFlow` (`< 100ms` UI recomposition).
    3. Runs column-scoped `UserPreferencesDao` `UPDATE` inside `withContext(ioDispatcher + NonCancellable)` (`insertIfAbsent` fallback if row `1` is missing during onboarding/test edge cases).
    4. Mirrors updated key to `displayCache` **only after Room succeeds**.
    5. On `Throwable` (e.g., `SQLiteException`), restores `_snapshotFlow.value = previous`, updates `_activeThemeFlow`, leaves `displayCache` untouched, and returns `Result.failure(e)`.
  - Room `observe()` reconciliation ignores emissions while `writeMutex.isLocked` or older than `mutationVersion`, and updates `BarnDisplayCache` whenever Room differs cleanly (v1→v2 upgrade backfill or post-reset DB change).

### 2.4 `MainActivity.kt` Zero-Flicker Boot & SDK 36 Clock Receiver
- `onCreate`:
  1. Construct `BarnDisplayCache`, run bounded initial read:
     `val initialSnapshot = runBlocking(Dispatchers.IO) { withTimeoutOrNull(150L) { displayCache.readSnapshot() } } ?: BarnDisplaySnapshot()`
  2. Resolve initial theme `val initialTheme = ThemeScheduleResolver.resolve(initialSnapshot.themePreference, clock)`.
  3. Call `enableEdgeToEdge(...)` matching `initialTheme == BarnThemeMode.NIGHT_VISION` **before** `setContent { ... }`.
  4. Register `ON_START` / `ON_STOP` `BroadcastReceiver` for `Intent.ACTION_TIME_CHANGED` + `Intent.ACTION_TIMEZONE_CHANGED` using **`ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)`** (`targetSdk = 36` safe) calling `displayStore.refreshSchedule(clock)`.
  5. Observe `Lifecycle.Event.ON_RESUME` → `displayStore.refreshSchedule(clock)`.
  6. Single-shot `LaunchedEffect(snapshot.themePreference, activeTheme)`: when `AUTO_SCHEDULE`, suspend `delay(ThemeScheduleResolver.nextBoundaryMillis(clock))` then call `displayStore.refreshSchedule(clock)` (zero polling).
  7. Gate `OnboardingScreen` on `if (!effectiveOnboardingCompleted && prefs?.onboardingCompleted != true)` using `BarnDisplaySnapshot.onboardingCompleted` initially (no 1-frame Onboarding flash when `prefs == null`).

---

## 3. UI Theme Layer (`ui/theme/`)

### 3.1 Modular File Split & Backward-Compatible Wrappers
- `ui/theme/Color.kt`: `BarnColors`, `SunlightFlatColors`, `StandardColors`, `NightVisionColors`, `NightVisionRedTintFilter`, `toMaterialColorScheme(BarnColors, BarnThemeMode)`, semantic `TileTone` helper tokens.
- `ui/theme/Typography.kt`: `BarnFontFamilies`, `BarnTypography` (preserving 5 core properties at `1.50x` + additive v2 properties), `toMaterialTypography(BarnLocale)`.
- `ui/theme/Dimens.kt`: `BarnDimens` object preserving all legacy property names + additive spacing/radius/min-height constants.
- `ui/theme/Theme.kt`: `DairySathiTheme(...)` + `@Composable fun BarnTheme(themeMode: BarnThemeMode = BarnThemeMode.SUNLIGHT_FLAT, locale: BarnLocale = LocalBarnLocale.current, content: @Composable () -> Unit)` delegating to `DairySathiTheme` so all 15 existing test files and Slice 1–3 screens compile cleanly.
- `ui/theme/BarnTheme.kt`: Deprecated or removed once all symbols stay in package `com.vghost.dairysathiapp.ui.theme` (same package name preserves every existing import across app & tests!).

### 3.2 Complete `BarnColors` (`ui/theme/Color.kt`)
```kotlin
@Immutable
data class BarnColors(
    val canvas: Color,
    val cardSurface: Color,
    val tileSurface: Color,
    val tileMutedSurface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val structuralBorder: Color,
    val cardBorder: Color,
    val dividerBorder: Color,
    val primaryCtaContainer: Color,
    val primaryCtaContent: Color,
    val brandAccent: Color,
    val fabContainer: Color,
    val fabContent: Color,
    val urgencyContainer: Color,
    val urgencyContent: Color,
    val pressedAccent: Color,
    val focusRing: Color,
    val selectedPillContainer: Color,
    val selectedPillContent: Color,
    val dangerContainer: Color,
    val dangerBorder: Color,
    val dangerAccent: Color,
    val dangerText: Color,
    val warningContainer: Color,
    val warningBorder: Color,
    val warningAccent: Color,
    val warningText: Color,
    val cautionContainer: Color,
    val cautionBorder: Color,
    val cautionAccent: Color,
    val cautionText: Color,
    val healthyContainer: Color,
    val healthyBorder: Color,
    val healthyAccent: Color,
    val healthyText: Color,
    val infoContainer: Color,
    val infoBorder: Color,
    val infoAccent: Color,
    val infoText: Color,
    val modalScrim: Color = Color.Black.copy(alpha = 0.80f),
    val isNightVision: Boolean,
    val mediaColorFilter: ColorFilter?
)
```
- **`NightVisionRedTintFilter` (strict zero G/B leakage):**
  `ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(0.1807f, 0.6079f, 0.0614f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f)))`
- **Complete Material 3 `ColorScheme` Mapping (Zero Unmapped Slots):**
  - `toMaterialColorScheme(colors, mode)` explicitly populates **every** M3 parameter (`primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`, `secondary`, `onSecondary`, `secondaryContainer`, `onSecondaryContainer`, `tertiary`, `onTertiary`, `tertiaryContainer`, `onTertiaryContainer`, `background`, `onBackground`, `surface`, `onSurface`, `surfaceVariant`, `onSurfaceVariant`, `surfaceDim`, `surfaceBright`, `surfaceTint`, `surfaceContainerLowest`, `surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh`, `surfaceContainerHighest`, `inverseSurface`, `inverseOnSurface`, `inversePrimary`, `scrim`, `outline`, `outlineVariant`, `error`, `onError`, `errorContainer`, `onErrorContainer`) per §3.4 (`#260909`/`#FCA5A5`/`#F59E0B` for `inverse*` in `NIGHT_VISION`).
- **Exact Palette Tokens Locked:** `SunlightFlatColors.canvas = #F1F5F9`, `fabContainer = #1E40AF`, `primaryCtaContainer = #111827`; `StandardColors.canvas = #F9FAFB`, `secondaryText = #6B7280`; `NightVisionColors.canvas = #000000`, `cardSurface = #1A0505`, `tileSurface = #260909`, `primaryText/secondaryText = #FCA5A5`, `fabContainer = #F59E0B`.

### 3.3 `BarnTypography` & Asset Font Builder (`ui/theme/Typography.kt`)
```kotlin
object BarnFontResolver {
    fun buildIndicSans(
        context: Context?,
        locale: BarnLocale,
        useBundledFonts: Boolean = true
    ): FontFamily

    fun buildRobotoMono(
        context: Context?,
        useBundledFonts: Boolean = true
    ): FontFamily
}
```
- **API `29+` (`Build.VERSION_CODES.Q`):** Weight-keyed `Typeface.CustomFallbackBuilder` (`400`, `500`, `600`, `700`) preserving `Inter` `400/500/600/700` while chaining locale-primary `Noto Sans Gujarati`/`Devanagari` (`500 -> 400`, `600 -> 700`). `Roboto Mono v3.001` (`SIL OFL 1.1`, `docs/licenses/FONTS_ATTRIBUTION.md:8`, relicensed upstream from `Apache-2.0`) omits `₹` (`U+20B9`), so `buildRobotoMono` chains `Inter` `500/700` fallback. Bundled footprint: `10` static `.ttf` files (`2,238,584` B raw / `1,042,787` B deflated in `17,614,022`-byte `app-debug.apk`).
- **API `26–28` (`minSdk = 26`) & Robolectric fallback:** Explicitly resolves cleanly to `FontFamily.SansSerif` / `FontFamily.Monospace` inside `runCatching` (no XML `<font-family>` multi-script chaining assumption).
- **`BarnTypography` slots (`63770c6`):** All `16` style properties on `object BarnTypography` expose `@Composable @ReadOnlyComposable` getters reading `LocalBarnTypography.current.<slot>`, keeping `defaultTokens` strictly for non-composable callers/tests. Preserves `headline` (`22/33.sp`), `title` (`18/27.sp`), `body` (`16/24.sp`), `label` (`14/21.sp`), `mono` (`16/24.sp`, `"tnum"`) at **`1.50x`** (`BarnVisualProofTest` ratio `1.45..1.60` invariant) + adds `heroKpi` (`32/40.sp` `1.25x` ASCII-only), `kpiTileDigit` (`28/35.sp` `1.25x` ASCII-only), `pageTitle` (`24/36.sp`), `sectionHeader` (`20/30.sp`), `bodyMedium` (`14/21.sp`), `buttonLabel` (`16/24.sp`), `badgeLabel` (`12/18.sp`), `currencyMono` (`20/28.sp` `1.40x` ASCII-only).

### 3.4 `BarnDimens` (`ui/theme/Dimens.kt`)
- Preserves legacy tokens: `MinTouchTarget = 60.dp`, `HeaderHeight = 60.dp`, `HeaderHorizontalBuffer = 16.dp`, `BottomNavHeight = 60.dp`, `DrawerWidth = 280.dp`, `FabNormal = 56.dp`, `FabLarge = 64.dp`, `StructuralBorder = 2.dp`, `DividerBorder = 1.dp`, `ZeroElevation = 0.dp` *(unused duplicate `FabBottomClearance` removed in `63770c6`; `FabBarClearance = 16.dp` retained)*.
- Adds: `Space4 = 4.dp`, `Space8 = 8.dp`, `Space12 = 12.dp`, `Space16 = 16.dp`, `Space20 = 20.dp`, `Space24 = 24.dp`, `Space32 = 32.dp`, `Space48 = 48.dp`, `Space64 = 64.dp`, `PrimaryCtaHeight = 72.dp`, `ListRowMinHeight = 72.dp`, `QuickActionCardMinHeight = 80.dp`, `InteractiveGap = 16.dp`, `FabBarClearance = 16.dp`, `DrawerTabletWidth = 320.dp`, `CardRadius = 12.dp`, `HeroCardRadius = 16.dp`, `ChipRadius = 8.dp`, `NavPillRadius = 12.dp`, `CardBorder = 1.dp`.
- **Single Bottom-Padding Rule:** Root screen composables keep `Modifier.padding(innerPadding)` from `Scaffold`, and internal scrollable containers add **only** `FabLarge + FabBarClearance` (`80.dp`) when FAB is rendered (or `0.dp` on `FormOrSettingsRoutes` where FAB is hidden).

---

## 4. Chrome, Navigation, Haptics & Settings Contracts (`ui/chrome/`, `ui/navigation/`, `ui/settings/`)

### 4.1 `BottomNavDestination` & `FormRoutes` (`ui/navigation/BarnNavGraph.kt`)
```kotlin
data class BottomNavDestination(
    val route: String,
    val labelResKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector = selectedIcon,
    val isReadOnlyStub: Boolean = false
)

val FullScreenFormRoutes: Set<String> = setOf(
    BarnRoutes.ANIMAL_FORM,
    BarnRoutes.HEAT_FORM,
    BarnRoutes.AI_FORM,
    BarnRoutes.PD_FORM,
    BarnRoutes.CALVING_FORM
)

val FormOrSettingsRoutes: Set<String> = FullScreenFormRoutes + setOf(
    BarnRoutes.SETTINGS,
    BarnRoutes.BACKUP_RESTORE
)
```
- **Icon Verification (`material-icons-core` only):** Active/selected tabs use `Icons.Default.Home`, `Icons.AutoMirrored.Filled.List`, `Icons.Default.Favorite`, `Icons.Default.Settings`; inactive/unselected tabs use `Icons.Outlined.Home`, `Icons.AutoMirrored.Outlined.List`, `Icons.Outlined.FavoriteBorder`, `Icons.Outlined.Settings` (or lightweight `<vector>` drawables in `res/drawable/`; never `material-icons-extended`).

### 4.2 `BarnScaffold` Chrome Updates (`ui/chrome/BarnScaffold.kt`)
- **`BarnTestTags` additions:** `DRAWER_FOOTER = "barn_drawer_footer"`, `DRAWER_THEME_TOGGLE_ROW = "barn_drawer_theme_toggle_row"`, `SNACKBAR_HOST = "barn_snackbar_host"`.
- **`BarnTopHeader`:** `statusBarsPadding()` + `heightIn(min = 60.dp)` + `padding(horizontal = 16.dp)`, `maxLines = 2`, strictly max `2` right `60.dp` slots (`Search`, `Notifications`); zero language toggle.
- **`BarnBottomNavBar`:**
  - Hidden when `WindowInsets.ime.getBottom(LocalDensity.current) > 0`, `currentRoute in FullScreenFormRoutes`, or `isMediaViewerOpen == true`.
  - Renders `heightIn(min = 60.dp)` + `navigationBarsPadding()` + `1.dp` top `dividerBorder`.
  - Nav-tab labels: `12.sp/18.sp` (`1.50x`), `maxLines = 2`, `softWrap = true`, `TextOverflow.Clip`, with `LocalDensity` `fontScale` locally clamped to `min(fontScale, 1.5f)` inside tab label text so `2.0x` system font scaling never clips `90.dp` `w360dp` tabs.
- **`BarnNavigationDrawerContent`:**
  - Responsive width: `BarnDimens.DrawerTabletWidth` (`320.dp`) when `LocalConfiguration.current.screenWidthDp >= 600` else `BarnDimens.DrawerWidth` (`280.dp`).
  - Header includes compact `FlowRow` `Auto / Sun / Night / Std` quick theme switch (`onThemePreferenceSelect: (BarnThemePreference) -> Unit`).
  - Footer (`BarnTestTags.DRAWER_FOOTER`) renders `"Room v${DairySathiDatabase.SCHEMA_VERSION}"` + `resolveAppVersionName(context)` via `PackageManager.getPackageInfo` (API `33+` `PackageInfoFlags.of(0L)`, zero `buildFeatures.buildConfig = true`, `runCatching` fallback `"1.0"`).
  - Compact Home reflow (`HomeScreen.kt:94`): `stackSingleColumn = fontScale >= 1.8f && screenWidthDp < 400`.
  - Resolved launch cache & latency probe: `androidx.datastore:datastore-preferences:1.3.0`; `DairySathiDatabaseContractTest` (`n=11, warmup=3`) asserts `min < 10.0ms`, `median < 20.0ms`, `max < 250.0ms` on Termux ARM64 Robolectric (quiet CI / device `androidTest` certifies median `< 10.0ms`).
- **`QuickActionsSheet` & `EligibleFemalePickerSheet`:**
  - Both enforce `scrimColor = colors.modalScrim` (`Color.Black.copy(alpha = 0.80f)`), `containerColor = colors.cardSurface`, `QuickActionCardMinHeight = 80.dp` cards on `colors.tileSurface`/`colors.cardSurface` (`quickThemeBar` included in `QuickActionsSheet`).
- **`BarnSnackbarHost` (`ui/chrome/BarnSnackbarHost.kt`):**
  - Renders mode-locked `Surface` (`cardSurface`, `structuralBorder`, `primaryText`, `brandAccent`/`fabContainer` action color) eliminating bright M3 default snackbars & OS white `Toast`s in `NIGHT_VISION`.

### 4.3 `BarnHaptics` (`ui/chrome/BarnHaptics.kt`)
```kotlin
enum class BarnHapticPattern {
    TAP,            // 10ms one-shot
    SAVE_CONFIRM,   // 30ms one-shot
    FAB_LONG_PRESS, // 50ms one-shot
    ERROR_LOCK      // double-pulse timings [0, 20, 40, 20]
}

object BarnHaptics {
    fun perform(context: Context, fallback: HapticFeedback?, pattern: BarnHapticPattern)
    fun isReduceMotionEnabled(context: Context): Boolean
}
```
- Uses `VibratorManager.defaultVibrator` on `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S`, and `@Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator` on API `26–30`.
- Guards every `vibrate(...)` with `vibrator?.hasVibrator() == true`; falls back safely to `fallback?.performHapticFeedback(...)` when absent (tablets / Robolectric).

### 4.4 `Settings > Language & Display` (`ui/settings/SettingsScreen.kt` & `SettingsViewModel.kt`)
- Replace `SettingsAction.SetTheme(val mode: BarnThemeMode)` with `SettingsAction.SetTheme(val preference: BarnThemePreference)` (updating `ProfileHomeAndSettingsTest.kt:383`).
- `SettingsState` adds `val activeThemePreference: BarnThemePreference = BarnThemePreference.AUTO_SCHEDULE` and `val activeResolvedTheme: BarnThemeMode = BarnThemeMode.SUNLIGHT_FLAT`.
- All section headings/chip labels under `SettingsTestTags.SECTION_APPEARANCE` route through `BarnStrings` across `gu-IN`, `hi-IN`, and `en-IN` (`"Settings > Language & Display"`, schedule summary subtitle, localized `Auto (Clock)` / `Sunlight` / `Night Vision` / `Standard`, plus embedded `< 100ms` **Live Preview Card** displaying sample ear-tag `GJ-18-042`, `₹1,50,000`, `12` KPI digit, and localized semantic badge).

---

## 5. Static Hygiene & Regression Verification Contracts
- **`domain/` check:** Zero `android.*` / `androidx.*` imports (`ZERO_ANDROID_IMPORTS`).
- **`ui/` flat check (`UI_FLAT_OK`):** Zero `.shadow(` or `.px(` literals across `app/src/main/java/com/vghost/dairysathiapp/ui/`.
- **`ui/` color drift check:** Zero non-theme `Color(0x...)`, `Color.White`, or `Color.Black` literals outside `ui/theme/Color.kt` (barring `BarnTheme.kt` removal & `NightVisionRedTintFilter`/scrim definitions inside `Color.kt`).
- **`BarnStrings.kt` digit check:** `0` Gujarati (`૦–૯`) or Devanagari (`०–९`) digit characters in `app/src/main/` and `app/src/test/`.
- **Single-process Gradle gate per ticket:** `adev ./gradlew testDebugUnitTest --no-daemon` then `adev ./gradlew assembleDebug --no-daemon` (Phase 6 merge uses `--rerun-tasks`).
