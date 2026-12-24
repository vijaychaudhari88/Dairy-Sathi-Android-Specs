# Track 01 — Foundation, Core Infrastructure, Security Enclave & Design System (Phases 01–05 · Steps 001–030)

> **Master Plan:** [Implementation Plan Index](README.md) · **Next Track:** [Track 02: Room Schema v3.5.0, Migrations, FTS5 & DAOs →](track-02-phases-06-10-database-and-search.md)  
> **Architecture Layers (`2.4`):** Layers 1–2 · **Specs Covered:** `1.1`, `1.2`, `1.5` (`ADR-01`, `ADR-03`, `ADR-06`, `ADR-10`), `2.1`–`2.6`, `3.1`, `9.1`, `9.2`, `9.5`, `10.2` (device crypto/TLS)  
> **Exit Milestone:** Compilable Hilt + Compose + Material 3 Android app skeleton (`com.dairysathi.app`, `SDK 26–36`, 16 KB aligned), dual-timestamp & ID utilities, hardware Keystore enclave, and `DESIGN_SYSTEM.md` v1.0 dual-theme tokens verified on unit tests and Compose Preview.

---

## Phase 01 — Project Bootstrap, Gradle Kotlin DSL & Version Catalog

- **Track:** 01 · **Layer:** Layer 1 · **Depends On:** None (Root Phase) · **Unlocks:** Phases 02–03, 05–06  
- **Parallelizable With:** None (bootstraps Gradle graph) · **Effort Band:** 1.0 dev day  
- **PRD Specs:** [`1.1`](../../prd/01-product-and-adrs/1.1-product-identity-mission.md), [`1.2`](../../prd/01-product-and-adrs/1.2-core-value-propositions.md), [`1.5`](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`2.2`](../../prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md), [`2.3`](../../prd/02-architecture-and-stack/2.3-clean-architecture-module-package-layout.md), [`2.4`](../../prd/02-architecture-and-stack/2.4-16-layer-dependency-sorted-build-order.md), [`12.1`](../../prd/12-android-nfrs-qa-and-release/12.1-android-app-lifecycle-shortcuts-ota-update-strategy.md)  
- **Primary Packages:** Root Gradle project, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `app/proguard-rules.pro`

**Objective:** Establish a clean, deterministic, reproducible Gradle Kotlin DSL workspace targeting `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36` for `com.dairysathi.app`, pinning every dependency in a single Version Catalog and enforcing KSP, Compose compiler, R8 shrink readiness, 16 KB native library alignment, and Room schema export from Day 1.

### Steps 001–006

- **Step 001 — Initialize root Gradle Kotlin DSL & settings topology**
  - **Action:** Create single-module (package-layered per `2.3`) Android project with `settings.gradle.kts`, root `build.gradle.kts`, `gradle.properties` (`org.gradle.jvmargs`, parallel builds, build cache, non-transitive `R` classes, AndroidX), and Gradle wrapper pinned to an Android-Studio-compatible stable Gradle version. Set `rootProject.name = "DairySathi"`.
  - **Target Path(s):** `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradlew`, `gradle/wrapper/gradle-wrapper.properties`
  - **Depends On:** None
  - **Acceptance Check:** `./gradlew --version` resolves cleanly and reports Kotlin/Gradle compatibility without network drift warnings.

- **Step 002 — Author canonical `gradle/libs.versions.toml` Version Catalog**
  - **Action:** Declare all versions, libraries, and plugins in one catalog per `2.2`: Kotlin `2.5.0` (built-in AGP `9.5.3` / Gradle `9.6`, **JDK 21 min** required by Robolectric `4.16.0` API 36), Compose BOM `2026.11.00` + Material 3 `1.5.0` + `ui-tooling` + `material3-window-size-class`, Navigation Compose `2.10.2` (or Navigation 3 `1.2.2`), Hilt `2.61` + `hilt-navigation-compose:1.4.0` + `hilt-work:1.4.0`, KSP matching Kotlin (`2.5.0-[ver]`; or `2.3.16` for Kotlin `2.3–2.4`), `kotlinx-coroutines-android:1.11.0`, `kotlinx-serialization-json:1.13.0`, Room `2.8.5` (`room-runtime`, `testing`, `compiler` — **no redundant `room-ktx`**), optional SQLCipher (`net.zetetic:sqlcipher-android:4.22.0@aar` + `androidx.sqlite:sqlite:2.7.0` — 16 KB page-aligned since `4.6.1`; replaces deprecated `android-database-sqlcipher`), Jetpack DataStore `1.3.0` (`preferences` + `datastore-tink:1.3.0`) + Google Tink `1.24.0` (replaces deprecated `security-crypto` / `EncryptedSharedPreferences`), WorkManager `2.12.0` (`work-runtime` — **no redundant `work-runtime-ktx`**), Biometric (`androidx.biometric:biometric:1.4.0` + `biometric-compose:1.4.0`), Retrofit `3.0.0` + OkHttp `5.5.1` + Kotlinx Serialization converter, Firebase BoM `35.3.0` (Auth, Firestore, Crashlytics, Analytics, `firebase-ai:18.3.0`, App Check — **no `-ktx` modules** and **no Firebase Storage SDK** to enforce ADR-09), Credential Manager (`androidx.credentials:1.6.0` + `credentials-play-services-auth:1.6.0` + `googleid:1.2.1`), Drive Auth (`play-services-auth:22.0.0` `Identity.getAuthorizationClient` + `google-auth-library-oauth2-http:1.61.0`), SMS Retriever (`play-services-auth-api-phone:18.3.1`), CameraX `1.7.0` + ML Kit Barcode Scanning (`com.google.mlkit:barcode-scanning:17.3.0`), Play App Update (`com.google.android.play:app-update:2.1.0` + `app-update-ktx`), Vico `3.4.0` (charts), `pdfbox-android:2.0.27.0`, LiteRT-LM (`com.google.ai.edge.litertlm:litertlm-android`, optional dynamic/feature-flagged artifact), `junit:junit:4.13.2` + `mockk:1.14.13` + `turbine:1.2.1` + Roborazzi `1.82.0` + Robolectric `4.16.0` + Compose `ui-test-junit4` + `androidx.test:orchestrator:1.5.1` (`testImplementation`/`androidTestImplementation` only; verify first-build compatibility against Kotlin `2.5.0`/AGP `9.5.3`/Compose BOM `2026.11.00`), Macrobenchmark (`androidx.benchmark:benchmark-macro-junit4:1.5.0`) + ProfileInstaller (`1.4.1`).
  - **Target Path(s):** `gradle/libs.versions.toml`
  - **Depends On:** Step 001
  - **Acceptance Check:** Gradle sync succeeds with zero unresolved coordinates and zero references to `firebase-storage` or WebView/PWA libraries.

- **Step 003 — Configure `app/build.gradle.kts` SDK, Compose, KSP & Build Types**
  - **Action:** Set `namespace = "com.dairysathi.app"`, `applicationId = "com.dairysathi.app"`, `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, `versionCode = 1`, `versionName = "1.0.0"`. Enable `buildFeatures { compose = true; buildConfig = true }`, **Java 21** (required for Robolectric `4.16.0` API 36 and recommended for Gradle `9.6` / AGP `9.5.3`; `isCoreLibraryDesugaringEnabled = false` since API 26 natively includes `java.time`, verified explicitly), and define `debug`, `staging` (with `.staging` `applicationIdSuffix` and mock-data menu unlocked), and `release` (`isMinifyEnabled = true`, `isShrinkResources = true`). Configure `testOptions.unitTests { isIncludeAndroidResources = true; all { it.systemProperty("robolectric.pixelCopyRenderMode", "hardware") } }`, Android Test Orchestrator (`clearPackageData = true`), and manifest/build-type telemetry-off defaults (`firebase_crashlytics_collection_enabled=false`, `FIREBASE_ANALYTICS_COLLECTION_DEACTIVATED=true`) for `debug`/`staging` test builds. Configure `ksp { arg("room.schemaLocation", "$projectDir/schemas") }` and `room.incremental = true`, `room.expandProjection = true`. Enforce Android 16 mandatory Edge-to-Edge, Predictive Back, and `sw >= 600dp` adaptive resizing (`2.6`).
  - **Target Path(s):** `app/build.gradle.kts`, `app/schemas/` (empty version-controlled dir)
  - **Depends On:** Step 002
  - **Acceptance Check:** `./gradlew :app:tasks` lists `assembleDebug`, `assembleStaging`, `assembleRelease`, and `kspDebugKotlin`; `app/schemas` path is wired into `androidTest.assets.srcDirs`.

- **Step 004 — Create baseline ProGuard/R8 keep rules & APK budget guard**
  - **Action:** Author `app/proguard-rules.pro` with explicit keep rules for Kotlinx Serialization routes/DTOs, Room `@Entity`/`@Database`/FTS5 classes, Retrofit interfaces, `ByosMediaObject`, `pdfbox-android` font/resource loading, and Firebase Firestore model deserialization (keep `no-arg` constructors / field names for `snake_case`). Add a Gradle task stub-free verifier note/task `verifyApkSizeBudget` that inspects release APK bytes only (excluding `test`/`androidTest` and `app/src/test/screenshots/`) and fails if `> 15 * 1024 * 1024` bytes (warning threshold `14 MB`, escalation `20 MB`).
  - **Target Path(s):** `app/proguard-rules.pro`, `app/build.gradle.kts`
  - **Depends On:** Step 003
  - **Acceptance Check:** Release configuration validates ProGuard syntax; `verifyApkSizeBudget` executes cleanly against a release build artifact.

- **Step 005 — Scaffold Clean Architecture directory tree & package README anchors**
  - **Action:** Create exact package skeleton under `app/src/main/java/com/dairysathi/app/` matching `2.3`: `core/{common,di,designsystem,security,i18n}`, `data/{local/{dao,entity,datastore},remote/{firebase,drive,gemini},repository,worker}`, `domain/{model,rules,statemachine,usecase}`, `presentation/{shell,components,features/{dashboard,animals,breeding,plm,transition,health,milk,finance,insurance,inventory,sheds,rations,alerts,ai,reports,settings,mockgen,onboarding,auth}}`. Create resource folders `res/{values,values-gu,values-hi,font,xml,drawable}`.
  - **Target Path(s):** `app/src/main/java/com/dairysathi/app/**`, `app/src/main/res/**`
  - **Depends On:** Step 001
  - **Acceptance Check:** Directory layout matches `2.3` 1:1; no dead/legacy `pwa/` or JS files exist inside `app/`.

- **Step 006 — Configure static quality checks, `.gitignore` & CI pre-commit hooks**
  - **Action:** Add Android-specific `.gitignore` entries (`local.properties`, `*.jks`, `google-services.json` if unencrypted or provide `google-services.json.template`, `build/`, `.gradle/`), keeping `app/schemas/` tracked in Git. Wire Gradle task `checkStringsParity` (placeholder-free Kotlin/Groovy or Python check invoked by Gradle) and integrate existing `scripts/check-stubs.sh` into developer verification docs so zero TODO/FIXME markers enter `app/src/`.
  - **Target Path(s):** `.gitignore`, `scripts/check-strings-parity.py`, `app/google-services.json.template`
  - **Depends On:** Step 003, Step 005
  - **Acceptance Check:** `bash scripts/check-stubs.sh` exits `0`; `python3 scripts/check-strings-parity.py` exits `0` on empty/matching baseline XML files.

**Phase 01 Exit Gate:** `./gradlew :app:compileDebugKotlin` succeeds; `libs.versions.toml` excludes `firebase-storage`; `room.schemaLocation` configured.  
**Key Guardrails:** Never commit release keystores or unrestricted Gemini API keys; never enable Firebase Storage SDK (`ADR-09`); lock SDK at `26–36` (Play Store mandates `targetSdk 36`, Aug 31, 2026) with 16 KB ELF page-size alignment.

---

## Phase 02 — Application Entrypoint, Hilt DI Graph & Android Manifest Permissions

- **Track:** 01 · **Layer:** Layer 1 · **Depends On:** Phase 01 · **Unlocks:** Phases 03–04, 11, 16, 18, 22, 38–39  
- **Parallelizable With:** Phase 03, Phase 05 · **Effort Band:** 1.0 dev day  
- **PRD Specs:** [`2.2`](../../prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md), [`2.3`](../../prd/02-architecture-and-stack/2.3-clean-architecture-module-package-layout.md), [`2.6`](../../prd/02-architecture-and-stack/2.6-android-manifest-permissions-room-configuration.md), [`10.2`](../../prd/10-security-sync-and-backup/10.2-encryption-corrected-firestore-storage-rules.md), [`12.1`](../../prd/12-android-nfrs-qa-and-release/12.1-android-app-lifecycle-shortcuts-ota-update-strategy.md)  
- **Primary Packages:** `DairySathiApp.kt`, `MainActivity.kt`, `core/di/`, `AndroidManifest.xml`, `res/xml/`

**Objective:** Wire `@HiltAndroidApp`, custom `WorkManager` `Configuration.Provider` (HiltWorkerFactory), TLS 1.3 `network_security_config.xml`, minimal least-privilege `AndroidManifest.xml` permissions (strictly zero fine GPS!), and the three canonical Hilt modules (`AppModule`, `NetworkModule`, `DatabaseModule` stub-free contracts ready for later bindings).

### Steps 007–012

- **Step 007 — Author `AndroidManifest.xml` with least-privilege permissions & DPDP compliance**
  - **Action:** Declare exact permissions from `2.6`: `INTERNET`, `ACCESS_NETWORK_STATE`, `CAMERA`, `RECORD_AUDIO`, `POST_NOTIFICATIONS` (API 33+), `BLUETOOTH_SCAN` (`usesPermissionFlags="neverForLocation"`), `BLUETOOTH_CONNECT`, `USE_BIOMETRIC`, `RECEIVE_BOOT_COMPLETED`. Explicitly **omit** `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` (`10.5` data minimization). Set `android:supportsRtl="true"`, `android:allowBackup="false"` (preventing unencrypted ADB cloud leaks; backups run exclusively via our 4-layer system in Phase 20), `android:enableOnBackInvokedCallback="true"` (Android 15 **Predictive Back** opt-in), `android:networkSecurityConfig="@xml/network_security_config"`, and `android:localeConfig="@xml/locales_config"`. Declare deep-link intent filter for `dairysathi://` (`dashboard`, `animals/add`, `milk/record`, `alerts`).
  - **Target Path(s):** `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/locales_config.xml`
  - **Depends On:** Step 005
  - **Acceptance Check:** Merged manifest inspection (`./gradlew :app:processDebugManifest`) contains all 8 required permissions, zero location permissions, `allowBackup="false"`, and `dairysathi://` scheme filter.

- **Step 008 — Configure TLS 1.3 `network_security_config.xml` & `file_paths.xml`**
  - **Action:** Disallow cleartext traffic (`cleartextTrafficPermitted="false"`) globally in release; restrict debug cleartext only to localhost emulator if needed (`debug` source set override). Include `FileProvider` XML config (`res/xml/file_paths.xml`) exposing only `cache-path` (`exports/`, `media_share/`) and `files-path` (`pdfs/`) for secure WhatsApp `Intent.ACTION_SEND` sharing without exposing Room DB files.
  - **Target Path(s):** `app/src/main/res/xml/network_security_config.xml`, `app/src/main/res/xml/file_paths.xml`
  - **Depends On:** Step 007
  - **Acceptance Check:** Release manifest references `@xml/network_security_config`; `FileProvider` path config denies root/database directory access.

- **Step 009 — Create `DairySathiApp.kt` with `@HiltAndroidApp` & `Configuration.Provider`**
  - **Action:** Disable default `WorkManagerInitializer` in `AndroidManifest.xml` (`tools:node="remove"`). Implement `Configuration.Provider` injecting `HiltWorkerFactory`. Initialize Crashlytics collection flag gated by user analytics opt-out preference (default on in release, off in debug), configure StrictMode only in debug builds (detect disk reads on main thread, leaked closables), and register `onCreate()` startup timing marker for cold-start SLA telemetry (`<2.0s`).
  - **Target Path(s):** `app/src/main/java/com/dairysathi/app/DairySathiApp.kt`
  - **Depends On:** Step 007
  - **Acceptance Check:** Hilt compiles component graph; debug startup runs StrictMode without violations.

- **Step 010 — Create `MainActivity.kt` (`@AndroidEntryPoint`) with edge-to-edge & locale hook**
  - **Action:** Extend `AppCompatActivity` (required for `AppCompatDelegate.setApplicationLocales()` seamless API 26–32 + 33+ per-app locale switching). Enable edge-to-edge system bars, handle incoming `dairysathi://` shortcut intents into a `MutableStateFlow<Uri?>`, apply `WindowSizeClass` calculation (`calculateWindowSizeClass`), and install splash screen (`androidx.core.splashscreen`). Keep `MainActivity` thin — delegates UI rendering to root Composable.
  - **Target Path(s):** `app/src/main/java/com/dairysathi/app/MainActivity.kt`
  - **Depends On:** Step 009
  - **Acceptance Check:** Launches cleanly on API 26 emulator and API 36 emulator with zero `ActivityNotFoundException` and proper status bar tinting.

- **Step 011 — Create `core/di/AppModule.kt` & `core/common/AppDispatchers.kt`**
  - **Action:** Define injectable `AppDispatchers` interface (`io`, `default`, `main`, `unconfined`) with `DefaultAppDispatchers` singleton bound in `AppModule` so unit tests swap in `TestDispatcher`. Provide `ApplicationScope` (`SupervisorJob() + dispatchers.default`), `Clock` (`java.time.Clock.systemUTC()`), `SecureRandom`, and `Json` (`kotlinx.serialization.json.Json { ignoreUnknownKeys = true; encodeDefaults = true }`).
  - **Target Path(s):** `core/common/AppDispatchers.kt`, `core/di/AppModule.kt`
  - **Depends On:** Step 009
  - **Acceptance Check:** Hilt unit test / compile-time graph verifies all bindings resolve without circularity.

- **Step 012 — Create `core/di/NetworkModule.kt` with adaptive OkHttp timeouts**
  - **Action:** Provide configured `OkHttpClient` (TLS 1.2/1.3 `ConnectionSpec.MODERN_TLS`, adaptive timeout helper supporting Wi-Fi/4G `30s`, 3G `25s` warn, 2G fail-fast queue, connection pooling, zero logging of `Authorization` headers or Gemini `?key=` query strings in release via redacted interceptor). Provide Retrofit factory builder helper parameterized by base URL (used later by Drive REST, OTA check, and optional backup AI providers).
  - **Target Path(s):** `core/di/NetworkModule.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Unit test verifies logging interceptor redacts `?key=AIza...` and `Bearer ...` tokens; `OkHttpClient` forbids cleartext.

**Phase 02 Exit Gate:** `./gradlew :app:assembleDebug` installs and launches blank themed `MainActivity`; manifest audit confirms 0 location permissions and `allowBackup="false"`.  
**Key Guardrails:** Never log API keys, OTPs, phone numbers, or auth headers; keep `WorkManagerInitializer` disabled so Hilt injects workers cleanly.

---

## Phase 03 — Core Common Utilities, Dual-Timestamp Engine, IDs & i18n Foundations

- **Track:** 01 · **Layer:** Layer 1–2 · **Depends On:** Phase 01, Phase 02 · **Unlocks:** Phases 04–06, 09, 11–13, 16  
- **Parallelizable With:** Phase 04, Phase 05 · **Effort Band:** 1.0 dev day  
- **PRD Specs:** [`2.5`](../../prd/02-architecture-and-stack/2.5-dual-timestamp-clock-drift-architecture.md), [`3.1`](../../prd/03-database-schema/3.1-naming-common-fields-id-conventions.md), [`9.5`](../../prd/09-design-system-ux-i18n/9.5-internationalization-i18n-architecture.md), [`1.5` (ADR-03)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md)  
- **Primary Packages:** `core/common/`, `core/i18n/`

**Objective:** Implement the single authoritative `IdGenerator` (`pushID` 20-char base62 + `UUIDv7`), the `DualTimestamp` rolling-offset clock-drift engine (`user_recorded_at` + `server_normalized_at`), typed `AppResult`/`AppError` wrappers, and baseline locale/currency/date formatters supporting `gu-IN`, `hi-IN`, and `en-IN` Indian lakhs/crores numbering.

### Steps 013–018

- **Step 013 — Implement `IdGenerator.kt` (`pushId()` + `uuidV7()`)**
  - **Action:** Build thread-safe `IdGenerator` using `SecureRandom` per `ADR-03` & `3.1`: (a) `pushId(): String` producing exact 20-char base62 (`0-9A-Za-z`) Firebase Auto-ID (8-char monotonic timestamp prefix + 12-char 72-bit random suffix with same-millisecond monotonic increment guard); (b) `uuidV7(): String` (RFC 9562 time-ordered 48-bit Unix ms + version `7` + random bits) strictly reserved for append-only logs (`individual_milk_logs`, `financial_categories`, `ai_telemetry_logs`).
  - **Target Path(s):** `core/common/IdGenerator.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** JUnit test generates 100,000 `pushId()` values (zero collisions, exact length 20, regex `^[0-9A-Za-z]{20}$`, monotonic sort) and 10,000 `uuidV7()` values (valid version nibble `7`, chronological order).

- **Step 014 — Implement `DualTimestamp.kt` & rolling 5-offset clock-drift tracker**
  - **Action:** Build `DualTimestampProvider` per `2.5`: holds rolling window of last 5 `(serverTimeMs - deviceTimeMs)` sync offsets (default `0L`), computes `avgOffsetMs`. Produces `DualStamp(userRecordedAtIsoTz, serverNormalizedAtUtcIso, timestampConfidence, clockDriftDetected)`. `userRecordedAt` formats local ISO 8601 with offset (e.g., `+05:30` for UI display only); `serverNormalizedAt` computes `deviceNow + avgOffsetMs` in UTC ISO 8601 (validation/sorting/gestation/LWW only). Offline creation sets `timestampConfidence = "estimated"`. Flags `clockDriftDetected = abs(serverTime - deviceTime) > 3_600_000L` (1 hour). Expose explicit `rawSystemStamp()` bypass exclusively for Mock Data Generator (`2.5` exception: never applies `server_time_offset`).
  - **Target Path(s):** `core/common/DualTimestamp.kt`, `core/common/ClockDriftEvent.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Unit tests verify 5-sample rolling average, `>1h` drift flag, offline `"estimated"` confidence, and Mock raw timestamp immunity to offset.

- **Step 015 — Implement typed `AppResult<T>`, `DomainError` & safe numeric formatting**
  - **Action:** Define sealed interface `AppResult<out T>` (`Success`, `Failure(AppError)`), `AppError` hierarchy (`Validation`, `BiologicalBlock`, `DuplicateFound`, `Network`, `QuotaExceeded`, `CircuitBreakerError`, `AuthRequired`, `StorageFull`, `Encryption`, `Migration`), and `safeDisplayNumber(value: Double?, decimals: Int = 2): String` returning `"--"` for `null`/`NaN`/`Infinity` (`9.4` guardrail: never display `NaN` or raw exception codes to farmers).
  - **Target Path(s):** `core/common/AppResult.kt`, `core/common/NumberDisplay.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Unit tests confirm `Double.NaN`, `Double.POSITIVE_INFINITY`, and `null` map cleanly to `"--"`.

- **Step 016 — Implement `IndianCurrencyFormatter.kt` & `DateFormats.kt`**
  - **Action:** Build Indian numbering formatter (`en-IN` grouping: `₹1,23,456.50`, `₹99,99,999`, compact `₹1.2L` / `₹2.5Cr`), plus `amountInWords(amount: Long, locale: AppLanguage): String` supporting Insurance policy sum readback (`5.6`). Implement `DateFormats.kt` using `java.time` (`DD/MM/YYYY`, 12-hour AM/PM localized `gu`/`hi`/`en`, Indian Financial Year `Apr 1 – Mar 31` helper for Report 5).
  - **Target Path(s):** `core/i18n/IndianCurrencyFormatter.kt`, `core/i18n/DateFormats.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Unit tests verify `1000000.0` → `"₹10,00,000"`, `150000.0` → `"₹1,50,000"`, `FY` calculation for `2026-03-31` (`FY 2025-26`) vs `2026-04-01` (`FY 2026-27`).

- **Step 017 — Implement `UnicodeNormalizer.kt` & Gujarati/Devanagari script helpers**
  - **Action:** Create NFC Unicode normalization, whitespace collapsing, zero-width-joiner stripping, script detection (`\u0A80-\u0AFF` Gujarati, `\u0900-\u097F` Devanagari, Latin), and custom sort comparator implementing `MOD-FIN-CAT-SELECT-032` order: **Gujarati → Devanagari → Latin** (`7.3`).
  - **Target Path(s):** `core/i18n/UnicodeNormalizer.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Unit test confirms mixed list `["Feed", "ખાણ", "चारा", "Alpha"]` sorts strictly Gujarati → Devanagari → Latin with NFC normalization intact.

- **Step 018 — Seed baseline trilingual `strings.xml` & `plurals.xml` (`values`, `values-gu`, `values-hi`)**
  - **Action:** Create initial resource files with core app identity (`Dairy Sathi` / `તમારા ડેરીનો સાથી` / `डेयरी साथी`), language picker native labels, common actions (`Save`, `Cancel`, `Delete`, `Retry`, `Override`), validation severity titles, and empty/error labels. Enforce Gujarati script (not Devanagari!) in `values-gu/` (`9.5` explicitly corrects V11.4.6 typo). Upgrade `scripts/check-strings-parity.py` to parse XML keys, format specifiers (`%1$s`, `%1$d`), and plurals quantity keys (`one`, `other`), failing on any mismatch across `en`/`gu`/`hi`.
  - **Target Path(s):** `app/src/main/res/values/strings.xml`, `app/src/main/res/values-gu/strings.xml`, `app/src/main/res/values-hi/strings.xml`, `app/src/main/res/values*/plurals.xml`, `scripts/check-strings-parity.py`
  - **Depends On:** Step 006
  - **Acceptance Check:** `python3 scripts/check-strings-parity.py` exits `0` and verifies `%1$s` / `%1$d` placeholder parity; intentionally removing a test key makes script exit non-zero.

**Phase 03 Exit Gate:** All unit tests in `core/common` & `core/i18n` pass; `check-strings-parity.py` exits `0`.  
**Key Guardrails:** Never use `LocalDate.now()` raw for biological validation or LWW ordering — always route through `DualTimestampProvider.now()`; Gujarati strings MUST use Unicode block `\u0A80-\u0AFF`.

---

## Phase 04 — Hardware Security Enclave, Keystore, PIN Manager & Biometric Vault

- **Track:** 01 · **Layer:** Layer 1 / 6 Foundation · **Depends On:** Phase 02, Phase 03 · **Unlocks:** Phases 08, 17, 20, 40, 42  
- **Parallelizable With:** Phase 05, Phase 06 · **Effort Band:** 1.0 dev day  
- **PRD Specs:** [`1.5` (ADR-09)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`2.2`](../../prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md), [`8.1`](../../prd/08-ai-voice-and-safety/8.1-free-tier-reality-quota-guardrails.md), [`10.1`](../../prd/10-security-sync-and-backup/10.1-access-model-sessions-critical-action-protection.md), [`10.2`](../../prd/10-security-sync-and-backup/10.2-encryption-corrected-firestore-storage-rules.md)  
- **Primary Packages:** `core/security/`

**Objective:** Build hardware-backed Android Keystore encryption (`AES-256-GCM`), **Jetpack DataStore + Google Tink** wrapper (`datastore-tink:1.3.0`, replacing deprecated `EncryptedSharedPreferences`) for auth/session metadata, hashed salted offline **4-digit PIN Manager** (`15-min` inactivity lock), **BiometricPrompt** vault strictly gating opt-in BYOK Gemini API keys, and AES-256 ZIP password encryption helper for financial exports & Drive backups.

### Steps 019–024

- **Step 019 — Implement `KeystoreCrypto.kt` (Android Keystore AES-256-GCM)**
  - **Action:** Create Keystore wrapper generating non-exportable `AES/GCM/NoPadding` 256-bit keys (`KeyGenParameterSpec`), handling IV prepending, `InvalidKeyException` / key-permanently-invalidated recovery, and separate alias constants (`ALIAS_SESSION_STORE`, `ALIAS_BYOK_KEY`, `ALIAS_SQLCIPHER_PASSPHRASE`). Enforce `setUnlockedDeviceRequired` gracefully only where API 28+ supports it without breaking API 26–27 devices.
  - **Target Path(s):** `core/security/KeystoreCrypto.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Instrumented test (or Robolectric `4.16.0` / Java 21 fake keystore test from Step 002 + emulator check) confirms encrypt → decrypt round-trip and tamper rejection via GCM auth tag.

- **Step 020 — Implement `SecurePrefsStore.kt` (DataStore `1.3.0` + Google Tink `1.24.0`)**
  - **Action:** Use Jetpack DataStore encrypted via Google Tink (`AndroidKeysetManager` + Android Keystore AES-256-GCM master key; replaces deprecated `EncryptedSharedPreferences` / `security-crypto`) storing `device_id`, `auth_token_last_refresh`, `last_active_epoch_ms`, `pin_hash`, `pin_salt`, `pin_failed_attempts`, `pin_lockout_until_ms`, `sqlcipher_enabled`, and `rolling_clock_offsets_json`. Handle `KeyStoreException` corruption safely by recreating encrypted prefs while preserving Room DB intact.
  - **Target Path(s):** `core/security/SecurePrefsStore.kt`
  - **Depends On:** Step 019
  - **Acceptance Check:** Values stored in prefs are unreadable plaintext in app-data XML dump; corrupted-key recovery path doesn't crash launch.

- **Step 021 — Implement `PinManager.kt` (4-digit offline PIN + 15-min inactivity lock)**
  - **Action:** Hash 4-digit PIN with `PBKDF2WithHmacSHA256` (10,000+ iterations, 16-byte `SecureRandom` salt); never store plaintext PIN. Implement constant-time byte comparison, `15 * 60 * 1000L` ms inactivity lock evaluator (`shouldRequirePin(nowMs)`), escalating backoff after 5 consecutive wrong attempts (`30s → 2m → 5m`), and full PIN disable/reset requiring active Firebase re-auth or device credential.
  - **Target Path(s):** `core/security/PinManager.kt`
  - **Depends On:** Step 020
  - **Acceptance Check:** Unit tests verify salt uniqueness, constant-time match, 14m59s unlocked vs 15m01s locked, and 5-failure lockout timer.

- **Step 022 — Implement `BiometricByokVault.kt` (`BiometricPrompt` + Keystore enclave)**
  - **Action:** Build opt-in BYOK key vault storing the farmer's Gemini API key encrypted with Keystore key configured with `setUserAuthenticationRequired(true)` where strong biometric/device-credential exists, with clean fallback to `BIOMETRIC_STRONG or DEVICE_CREDENTIAL` (`BiometricManager.canAuthenticate`). Expose `saveKey(fragmentActivity, key)`, `unlockKey(fragmentActivity)`, `hasKey()`, and `wipeKey()`. Never expose decrypted key in `ViewModel` state logs or `toString()`.
  - **Target Path(s):** `core/security/BiometricByokVault.kt`
  - **Depends On:** Step 019
  - **Acceptance Check:** Vault rejects plaintext logging, checks hardware capability gracefully on API 26–29 phones without fingerprint sensor, and wipes key cleanly on disable.

- **Step 023 — Implement `BackupCipher.kt` (AES-256 export & Drive backup encryption)**
  - **Action:** Build streaming AES-256-GCM file cipher deriving key via `PBKDF2WithHmacSHA256` (min 8-char password validation per `10.2`) with versioned header magic bytes (`DSB1`), random salt, IV, and SHA-256 payload integrity checksum. Used later by Layer 4 Google Drive backups, password-protected PDF/ZIP exports (Reports 5 & 19), and pre-restore validation.
  - **Target Path(s):** `core/security/BackupCipher.kt`
  - **Depends On:** Step 011, Step 015
  - **Acceptance Check:** Unit tests verify `<8`-char password rejected, wrong password fails integrity check cleanly, and 5 MB JSON round-trips identically.

- **Step 024 — Implement `DeviceIdentityProvider.kt` & `ActionProtectionPolicy.kt`**
  - **Action:** Generate stable app-install `device_id` (`dev_` + `pushId()`), capture sanitized `device_name` (manufacturer + model, zero IMEI/serial/Android ID tracking per DPDP `10.5`). Define `ProtectionTier` enum (`HIGH`, `MEDIUM`, `LOW`) and typed confirmation tokens (`"DELETE"` case-sensitive for Fresh Start, `"DEATH"` for Deceased, exact `tag_number` for Delete Animal) from `10.1`.
  - **Target Path(s):** `core/security/DeviceIdentityProvider.kt`, `core/security/ActionProtectionPolicy.kt`
  - **Depends On:** Step 013, Step 020
  - **Acceptance Check:** Unit tests verify exact case-sensitive match rules (`"delete"` rejected, `"DELETE"` accepted; `"death"` rejected, `"DEATH"` accepted) and zero hardware IMEI calls.

**Phase 04 Exit Gate:** Security unit tests pass; `KeystoreCrypto`, `PinManager`, `BiometricByokVault`, `BackupCipher`, and `ActionProtectionPolicy` ready for Auth, Backup, and BYOK phases.  
**Key Guardrails:** Zero central hardcoded keys (`ADR-09`); never store raw Aadhaar/PAN/IMEI; always validate `min 8 chars` on encrypted export passwords.

---

## Phase 05 — Design System v1.0 Tokens, Dual Theme Modes, Typography & Ergonomics

- **Track:** 01 · **Layer:** Layer 2 · **Depends On:** Phase 01, Phase 03 · **Unlocks:** Phases 21, 42  
- **Parallelizable With:** Phase 04, Phase 06, Phase 07 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`1.5` (ADR-06)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`9.1`](../../prd/09-design-system-ux-i18n/9.1-color-tokens-dual-theme-modes-design-system-md-v1-0.md), [`9.2`](../../prd/09-design-system-ux-i18n/9.2-typography-spacing-ergonomics-motion.md)  
- **Primary Packages:** `core/designsystem/`, `res/font/`

**Objective:** Translate `DESIGN_SYSTEM.md` v1.0 (`ADR-06`) into strict Compose Material 3 tokens — Sunlight Mode (default `06:00–20:00`, **WCAG AAA 7:1**), Night Vision Mode (auto `04:00–06:00` or manual toggle, `#000000`/`#FF0000`, **zero drop shadows**), bundled fonts (`Noto Sans Gujarati`, `Roboto Mono`, `Inter`), gloved-hand `60dp`/`72dp` ergonomics, `200%` Dynamic Type readiness, motion durations honoring reduced-motion, and `10ms`/`50ms` haptic tokens.

### Steps 025–030

- **Step 025 — Bundle licensed font assets (`noto_sans_gujarati`, `roboto_mono`, `inter`)**
  - **Action:** Place variable or trimmed static TTF fonts in `res/font/` (`noto_sans_gujarati_regular.ttf`, `noto_sans_gujarati_bold.ttf`, `roboto_mono_medium.ttf`, `inter_regular.ttf`, `inter_semibold.ttf`). Keep total bundled font payload lean (`<1.2 MB` target to protect the `<15 MB` APK budget!). Note that `noto_sans_gujarati.ttf` is reused by offline `PdfDocument` in Phase 42 so fonts are never duplicated. Add `FontFamily` definitions (`InterFontFamily`, `RobotoMonoFontFamily`, `GujaratiFontFamily`) with `fontFeatureSettings = "tnum"` on numeric mono styles.
  - **Target Path(s):** `app/src/main/res/font/*`, `core/designsystem/FontFamilies.kt`
  - **Depends On:** Step 005
  - **Acceptance Check:** Total `res/font/` size measured `<1.5 MB`; Gujarati conjuncts (`ક્ષ`, `જ્ઞ`, `શ્ર`, `દ્ધ`) render crisply without tofu boxes.

- **Step 026 — Author `Color.kt` (Sunlight AAA + Night Vision `#000000`/`#FF0000` + Semantic Tokens)**
  - **Action:** Implement exact hex palette from `9.1`: Sunlight surfaces (`#FFFFFF`, `#F8FAFC`, `#F1F5F9`), borders (`#E2E8F0`, `#CBD5E1`), text (`#1A1A1A` 19:1, `#334155` 8:1, `#64748B` labels, `#FFFFFF` inverse — **zero `#9CA3AF` or lighter text**, forbid pure white text on light surfaces), brand (`#2E7D32`, `#1976D2`), actions (`#FF6D00`, `#F57C00`, `#E65100`), bio status (`Healthy #2E7D32`, `Heat #C2185B`, `Pregnant #4CAF50`, `Dry #6A1B9A`, `Sick #D32F2F`), alerts (`Critical #D32F2F`, `Warning #D97706` amber — **no pure yellow!**, `Info #0288D1`, `Success #388E3C`), financial (`Income #2E7D32`, `Expense #D32F2F`, `Pending #D97706`). Night Vision palette (`#000000`, `#0A0000`, `#FF0000`, `#CC0000`, `#990000`, `#FF3333`, `#660000`). Expose custom `DairySathiColors` via `CompositionLocalProvider`.
  - **Target Path(s):** `core/designsystem/Color.kt`, `core/designsystem/ContrastMath.kt`
  - **Depends On:** Step 005
  - **Acceptance Check:** Unit test using WCAG relative luminance formula asserts `textPrimary`/`surfacePrimary >= 7.0` (19:1 target), `textSecondary`/`surfacePrimary >= 7.0`, and `actionPrimary` pairing compliance. *(Forward note: `ContrastAuditTest.kt` in Phase 44 Step 261 stays luminance-math only.)*

- **Step 027 — Author `Type.kt` with script-aware `+20%` line-height & `+30%` buffer rules**
  - **Action:** Define mobile typography scale (`sp`) from `9.2`: `xs: 12`, `sm: 14`, **`base: 18`**, `lg: 20`, `xl: 24`, `2xl: 32`, `3xl: 40`. Implement `dairySathiTypography(language: AppLanguage)` switching body/display font family to `Noto Sans Gujarati` for `gu`/`hi` with **`lineHeight = fontSize * 1.44`** (`+20%` over standard 1.2) and helper modifier `Modifier.gujaratiBuffer()` adding horizontal safety padding (`+30%` effective breathing room) so matras/conjuncts never clip. Define `NumericMonoStyle` (`Roboto Mono`, `tnum`). Ensure `sp` units scale cleanly to **200%** Dynamic Type.
  - **Target Path(s):** `core/designsystem/Type.kt`
  - **Depends On:** Step 025
  - **Acceptance Check:** Compose preview renders `base 18sp` Gujarati strings at `1.0x`, `1.5x` (button single-line check), and `2.0x` font scale without vertical clipping.

- **Step 028 — Author `Dimens.kt`, Spacing Grid & Gloved-Hand Touch Token Constants**
  - **Action:** Define `Spacing` (`4, 8, 12, 16, 20, 24, 32, 40, 48, 64` `dp`), `TapTargets` (`min = 60.dp`, `critical = 72.dp`, `buffer = 16.dp`, `fab = 64.dp`, `fabCritical = 72.dp`, `fabMini = 48.dp`, `closeUpSlide = 80.dp`, `quickTile = 80.dp`, `sheetRow = 56.dp`), `ShellDimens` (`topBar = 60.dp`, `bottomBar = 56.dp`, `animalCardMin = 72.dp`, `animalAvatar = 80.dp`, `alertDot = 12.dp`, `focusOutline = 2.dp`), and `Breakpoints` (`compactMax = 599.dp`, `mediumMax = 839.dp`, `expandedMin = 840.dp`).
  - **Target Path(s):** `core/designsystem/Dimens.kt`
  - **Depends On:** Step 005
  - **Acceptance Check:** Compile-time constants expose exact dp values matching `9.2` and `9.3` (no raw magic numbers in UI).

- **Step 029 — Author `MotionTokens.kt` & `HapticsController.kt`**
  - **Action:** Define duration constants (`instant = 100`, `fast = 200`, `base = 300`, `slow = 500`, `shimmer = 1500`, `voicePulse = 800`, `reduced = 0` / `1ms`) and press scale (`0.95f..0.98f`). Respect `reducedMotion: Boolean` pref (and Android system `ANIMATOR_DURATION_SCALE == 0`). Build `HapticsController` using `VibrationEffect` (API 26+) for: `light()` (**`10ms`** nav/tabs/PTR snap), `medium()` (**`50ms`** long-press bulk/FAB menu), `duplicateAlert()` (**`[100, 50, 100]ms`** waveform from `7.3`), `saveConfirm()` (**`30ms`** from `7.3`), `heavyConfirm()` (Close-Up 80dp slide double-pulse), and `completion()` (QR detect).
  - **Target Path(s):** `core/designsystem/MotionTokens.kt`, `core/designsystem/HapticsController.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Unit test confirms `durationMs(base, reducedMotion = true) <= 1` and vibration waveforms match exact ms arrays.

- **Step 030 — Build `Theme.kt` (`DairySathiTheme`), Auto-Time Resolver & Zero-Shadow Surface**
  - **Action:** Wire `DairySathiTheme(themeMode, language, reducedMotion, content)` resolving `ThemeMode.AUTO` (`04:00–05:59` → Night Vision, `06:00–03:59` → Sunlight — manual override persisted in DataStore later). Provide `LocalDairyColors`, `LocalDairyHaptics`, `LocalReducedMotion`, `LocalIsNightVision`. Create border-first card helper `DairyCard` rendering `1.dp` border (`borderDefault` in Sunlight, `nightBorder #660000` in Night Vision) with **`0.dp` elevation/shadow in Night Vision** (zero scotopic glare). Provide `Modifier.accessibleFocusRing()` (`2.dp` solid outline).
  - **Target Path(s):** `core/designsystem/Theme.kt`, `core/designsystem/DairyCard.kt`, `core/designsystem/FocusRing.kt`, `app/src/test/java/com/dairysathi/app/designsystem/ThemeScreenshotTest.kt`
  - **Depends On:** Step 026, Step 027, Step 028, Step 029
  - **Acceptance Check:** Compose UI preview and sample `ThemeScreenshotTest.kt` (Roborazzi, report-only baseline calibration once Linux CI runs in Phase 45) render Sunlight AAA vs Night Vision side-by-side; unit test verifies `04:30` IST selects Night Vision and `06:00` IST selects Sunlight under `AUTO`.

**Phase 05 Exit Gate:** All Track 01 unit tests + `check-strings-parity.py` + `check-stubs.sh` pass; Sunlight & Night Vision theme previews verified visually.  
**Key Guardrails:** Never use pure yellow (`#FFFF00`) for warnings (use `#D97706` amber); never put shadows in Night Vision mode; never use `#9CA3AF` or lighter for text.
