# Dairy Sathi — Native Android Implementation Roadmap (50 Phases / 300 Steps)

> **Master Spec:** [Native Android Modular PRD & Spec Suite (12 Modules / 63 Specs)](../prd/README.md)  
> **Elaborated Plan:** **[50-Phase / 300-Step Dependency-Sorted Implementation Plan →](implementation-plan/README.md)** (10 modular tracks covering all 63/63 specs, strict DAG ordering, step-level target files, dependencies, and exit gates)  
> **Platform:** Native Android (`com.dairysathi.app`, Kotlin `2.5.0`, Jetpack Compose BOM `2026.11.00`, Material 3 `1.5.0`, Hilt `2.61`, Room `2.8.5` SQLite + FTS5, WorkManager `2.12.0`, CameraX `1.7.0` + ML Kit `17.3.0`, `PdfDocument`, `SDK 26–36`, 16 KB aligned, sub-15 MB R8 APK).  
> **Source Note:** The source export's Native Android plans already cover **Phases 1–12 (Steps 1–68)** and **Phases 26–50 (Steps 151–300)**. The elaborated [50-Phase / 300-Step Implementation Plan](implementation-plan/README.md) fills that missing middle gap explicitly and aligns every phase strictly by dependency order across all 12 PRD modules.

---

## 1. Execution Track Overview

```mermaid
flowchart LR
    T1["Ph 1–6\nGradle, Hilt, Theme & Room v3.5"] --> T2["Ph 7–12\nDAOs, FTS5, Repos & DataStore"]
    T2 --> T3["Ph 13–25\nViewModels, Shell & Core Modules\n(Fills Export Gap)"]
    T3 --> T4["Ph 26–32\nCameraX, Voice, Alerts & AI"]
    T4 --> T5["Ph 33–45\nCharts, PDF, Settings, i18n & QA"]
    T5 --> T6["Ph 46\nR8, Chaos & Security"]
    T6 --> T7["Ph 47–50\nPlay, OTA, Beta & Launch"]
```

---

## 2. Phase-by-Phase Milestone Schedule (Native Android — 50 Phases)

| Phases | Steps | Workstream | Key Deliverables & Exit Gate |
| :--- | :--- | :--- | :--- |
| **1–3** | 1–18 | Project Init & Core Setup | Android Studio / Gradle `9.6` Kotlin DSL, `libs.versions.toml` (`SDK 26–36`, 16 KB aligned, JDK 17 min / 21 rec.), Hilt `2.61`, Compose BOM `2026.11.00`, KSP `2.5.0-[ver]`, Room `2.8.5`, Retrofit `3.0.0`/OkHttp `5.5.1`, Firebase BoM `35.3.0` (`firebase-ai`), `IdGenerator` (`pushID`/`UUIDv7`), `java.time` dual-timestamp helpers, Kotlin Sealed Classes. |
| **4–6** | 19–36 | Design System & Room Schema `v3.5.0` | `Color.kt` (Sunlight AAA + Night Vision `#000000`/`#FF0000`), `Type.kt` (`Noto Sans Gujarati` + `Roboto Mono`), `Dimens.kt` (`60dp`/`72dp`), `AppDatabase` (`v3.5.0`), core `@Entity` tables, `SyncQueueEntity`, 20 compound `@Index` annotations. |
| **7–10** | 37–60 | Breeding, Health, Milk, Finance & FTS5 | Remaining entities (Insurance `INS`, `PLM`, `milk_coop_ledger`, `individual_milk_logs`, Extended V12), SQLite **FTS5** virtual tables + triggers + Kotlin EN↔GU transliteration (`<20–50ms`), Retrofit/Firestore adapters. |
| **11–12** | 61–68 | DataStore & Core Repositories | `UserPreferencesStore` (`gu`/`hi`/`en`, theme, sync freq), `AnimalRepository` contract + offline-first SSOT wiring. |
| **13–17** *(Gap filled)* | 69–102 | Remaining Repositories, ViewModels & Shell | Complete Breeding/Health/Milk/Finance/Insurance/Alert repositories, `HiltViewModel` + `StateFlow`/`SharedFlow`, `NavGraph` (47+ type-safe routes), `MainScaffold` (60dp TopAppBar, 56dp 5-tab BottomBar, Context FAB), `<AnimalSelectSheet />` (`LazyColumn` + `form_drafts`). |
| **18–21** *(Gap filled)* | 103–126 | Animal Master, Breeding, PLM & Close-Up | Dual-ID + BLE LF RFID, 7-day grace period, Cat A–F firewall, Heat (13 mo) / AI (15 mo, 36h split) / PD (75d), 4-write `@Transaction` Calving, **PLM** + Uterine Prolapse red alert, **3-Phase Dry Period**, **V11.10 Close-Up** (80dp Slide-to-Confirm). |
| **22–25** *(Gap filled)* | 127–150 | Health, Milk PDF Audit, Finance & Insurance | Vaccination (PPR Buf-only, Brucellosis `<8 mo`), Deworming (withdrawal override), Dehorning (cow calves only), EVP + disclaimer, Sold-First + `pdfbox-android` Amul import (`±₹0.05`), v12.0 Quick Save Finance + keypad + `#hashtags`, **Insurance (`INS`)** 5 screens & Claim FSM, **Mock Data Generator** (`sync_status: 'excluded'`). |
| **26–28** | 151–168 | CameraX, Voice & 23-Alert Engine | CameraX `1.7.0` + ML Kit `17.3.0` QR/Ear Tag scan, WebP `~300 KB` + `1.5 KB` thumb, `SpeechRecognizer` (honest offline lock) + `TextToSpeech`, 23-type computed Alert Engine, Boomerang snooze, universal dismiss (except 15 & 17), native `NotificationCompat.setNumber()`. |
| **29–32** | 169–192 | Gemini AI, BYOK Vault & Local RAG | Firebase AI Logic (`gemini-3.5-flash-lite` / `3.8-flash` + App Check), Coroutines Channel Priority Queue (T1 300 RPD reserved), 97% Kotlin token crush + `SyncQueueDao` RAG, medical waiver filter, **BiometricPrompt + Keystore BYOK** (`100 req/d`, `500K tok/d` breaker), optional **LiteRT-LM Gemma 3**, 2 AM proactive insights. |
| **33–36** | 193–216 | Finance, `INS`, Extended V12 & Alerts Core | "No-Wallet" Finance Core + Quick Save, Animal Insurance (`INS`), Extended V12 & Mock Data Generator, Universal Alert Engine core. |
| **37–43** | 217–258 | Alerts, AI/BYOK, Charts, PDF & Settings | 23 unique alerts, Dry Period FSM, WorkManager suite (8 jobs), Firebase AI Logic/RAG/BYOK/Gemma 3, **Vico `3.4.0`**, offline `PdfDocument` (*Noto Sans Gujarati*) + WhatsApp `ACTION_SEND`, 18 Settings categories. |
| **44–45** | 259–270 | i18n/A11y & Automated QA Pyramid | `strings.xml` parity (`~2,000+` keys), **JUnit 4** + MockK + Turbine, **Roborazzi `1.82.0` + Robolectric `4.16.0`** (Java 21, `<= 60` PNGs), Compose `ui-test-junit4` (7 flows + `TouchTargetAuditTest`), **Maestro CLI `v2.14.0`** (3–5 OS flows), CI Fast Gate + Device Tier. |
| **46** | 271–276 | R8, Performance, Chaos & Security | R8 minify + resource shrink + **Baseline Profiles** (**sub-15 MB APK**, `<2.0s` cold start), 2G/100% loss & mid-migration kill chaos QA, `<5%/hr` battery test, Firestore rules + optional SQLCipher + Keystore SHA-1/SHA-256. |
| **47–48** | 277–288 | Play Console, Sideload OTA & Village Beta | Fastlane/GitHub Actions signed AAB (`com.dairysathi.app`), direct APK sideload + 15-min OTA check, Banaskantha Village Beta (20–50 farmers, `$100` phones), Crashlytics/Performance tuning. |
| **49–50** | 289–300 | Gold Master & Gujarat Launch | Lock `libs.versions.toml` & disclaimers, Gujarat soft launch → national scale monitoring (`60/75/85/95%` thresholds), P0 `<24h` / P1 `<1 wk` SLA runbooks, 14-day post-launch audit. |

---

## 3. Mandatory Verification Gates (Zero Slop Debt)

Before closing any phase:
1. `bash scripts/check-stubs.sh` → **0** stub/TODO/FIXME markers.
2. `./gradlew testDebugUnitTest lintDebug` → **0** test failures, **0** critical lint issues.
3. `strings.xml` parity check across `values`, `values-gu`, `values-hi` → **0** missing keys.
4. APK size gate: release signed APK **`<15 MB`**; Macrobenchmark cold start **`<2.0 s`**.
5. Mock Data isolation check: `sync_queue` contains **0** rows with `is_mock_data = 1`.
