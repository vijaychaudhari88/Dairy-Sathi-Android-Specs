# Dairy Sathi — Native Android Implementation Roadmap (50 Phases / 300 Steps)

> **Master Spec:** [Native Android Modular PRD & Spec Suite (12 Modules / 63 Specs)](../prd/README.md)  
> **Elaborated Plan:** **[50-Phase / 300-Step Dependency-Sorted Implementation Plan →](implementation-plan/README.md)** (10 modular tracks covering all 63/63 specs, strict DAG ordering, step-level target files, dependencies, and exit gates)  
> **Platform:** Native Android (`com.dairysathi.app`, Kotlin, Jetpack Compose, Material 3, Dagger-Hilt, Room SQLite + FTS5, WorkManager, CameraX + ML Kit, `PdfDocument`, `SDK 26–35`, sub-15 MB R8 APK).  
> **Source Note:** The source export's Native Android plans already cover **Phases 1–12 (Steps 1–68)** and **Phases 26–50 (Steps 151–300)**. The elaborated [50-Phase / 300-Step Implementation Plan](implementation-plan/README.md) fills that missing middle gap explicitly and aligns every phase strictly by dependency order across all 12 PRD modules.

---

## 1. Execution Track Overview

```mermaid
flowchart LR
    T1["Ph 1–6\nGradle, Hilt, Theme & Room v3.5"] --> T2["Ph 7–12\nDAOs, FTS5, Repos & DataStore"]
    T2 --> T3["Ph 13–25\nViewModels, Shell & Core Modules\n(Fills Export Gap)"]
    T3 --> T4["Ph 26–32\nCameraX, Voice, Alerts & AI"]
    T4 --> T5["Ph 33–38\nCharts, PDF, Sync, Audits & QA"]
    T5 --> T6["Ph 39–41\nR8, Chaos & Security"]
    T6 --> T7["Ph 42–50\nPlay Console, Beta & Launch"]
```

---

## 2. Phase-by-Phase Milestone Schedule (Native Android — 50 Phases)

| Phases | Steps | Workstream | Key Deliverables & Exit Gate |
| :--- | :--- | :--- | :--- |
| **1–3** | 1–18 | Project Init & Core Setup | Android Studio / Gradle Kotlin DSL, `libs.versions.toml` (`SDK 26–35`), Hilt, Compose, KSP, Room, Retrofit/OkHttp, Firebase BoM, GenAI SDK, `IdGenerator` (`pushID`/`UUIDv7`), `java.time` dual-timestamp helpers, Kotlin Sealed Classes. |
| **4–6** | 19–36 | Design System & Room Schema `v3.5.0` | `Color.kt` (Sunlight AAA + Night Vision `#000000`/`#FF0000`), `Type.kt` (`Noto Sans Gujarati` + `Roboto Mono`), `Dimens.kt` (`60dp`/`72dp`), `AppDatabase` (`v3.5.0`), core `@Entity` tables, `SyncQueueEntity`, 20 compound `@Index` annotations. |
| **7–10** | 37–60 | Breeding, Health, Milk, Finance & FTS5 | Remaining entities (Insurance `INS`, `PLM`, `milk_coop_ledger`, `individual_milk_logs`, Extended V12), SQLite **FTS5** virtual tables + triggers + Kotlin EN↔GU transliteration (`<20–50ms`), Retrofit/Firestore adapters. |
| **11–12** | 61–68 | DataStore & Core Repositories | `UserPreferencesStore` (`gu`/`hi`/`en`, theme, sync freq), `AnimalRepository` contract + offline-first SSOT wiring. |
| **13–17** *(Gap filled)* | 69–102 | Remaining Repositories, ViewModels & Shell | Complete Breeding/Health/Milk/Finance/Insurance/Alert repositories, `HiltViewModel` + `StateFlow`/`SharedFlow`, `NavGraph` (47+ type-safe routes), `MainScaffold` (60dp TopAppBar, 56dp 5-tab BottomBar, Context FAB), `<AnimalSelectSheet />` (`LazyColumn` + `form_drafts`). |
| **18–21** *(Gap filled)* | 103–126 | Animal Master, Breeding, PLM & Close-Up | Dual-ID + BLE LF RFID, 7-day grace period, Cat A–F firewall, Heat (13 mo) / AI (15 mo, 36h split) / PD (75d), 4-write `@Transaction` Calving, **PLM** + Uterine Prolapse red alert, **3-Phase Dry Period**, **V11.10 Close-Up** (80dp Slide-to-Confirm). |
| **22–25** *(Gap filled)* | 127–150 | Health, Milk PDF Audit, Finance & Insurance | Vaccination (PPR Buf-only, Brucellosis `<8 mo`), Deworming (withdrawal override), Dehorning (cow calves only), EVP + disclaimer, Sold-First + `pdfbox-android` Amul import (`±₹0.05`), v12.0 Quick Save Finance + keypad + `#hashtags`, **Insurance (`INS`)** 5 screens & Claim FSM, **Mock Data Generator** (`sync_status: 'excluded'`). |
| **26–28** | 151–168 | CameraX, Voice & 23-Alert Engine | CameraX + ML Kit QR/Ear Tag scan, WebP `~300 KB` + `1.5 KB` thumb, `SpeechRecognizer` (honest offline lock) + `TextToSpeech`, 23-type computed Alert Engine, Boomerang snooze, universal dismiss (except 15 & 17), `ShortcutBadger`. |
| **29–32** | 169–192 | Gemini AI, BYOK Vault & Local RAG | GenAI SDK (`gemini-1.5-flash` / Vision), Coroutines Channel Priority Queue (T1 300 RPD reserved), 97% Kotlin token crush + `SyncQueueDao` RAG, medical waiver filter, **BiometricPrompt + Keystore BYOK** (`100 req/d`, `500K tok/d` breaker), optional MediaPipe Gemma-2B, 2 AM proactive insights. |
| **33–36** | 193–216 | Charts, `PdfDocument`, Settings & WorkManager | Vico/MPAndroidChart, offline `PdfDocument` (Base64/font *Noto Sans Gujarati*) + WhatsApp `ACTION_SEND`, 18 Settings categories, BYOS Google Drive (`drive.file`), `NightlyAuditWorker` (02:00 AM), `CacheCleanupWorker` (03:00 AM), Conflict Courtroom modal, `"DELETE"` Fresh Start. |
| **37–38** | 217–228 | Automated Unit & Compose UI Tests | JUnit4/5 + MockK + Turbine + in-memory Room DB tests, Compose `ui-test-junit4` (`60dp` target & WCAG AAA assertions, offline mic lock, Mock zero-sync check), CI `strings.xml` parity check. |
| **39–41** | 229–246 | R8, Performance, Chaos & Security | R8 minify + resource shrink + **Baseline Profiles** (**sub-15 MB APK**, `<2.0s` cold start), 2G/100% loss & mid-migration kill chaos QA, `<5%/hr` battery test, Firestore rules + optional SQLCipher + Keystore SHA-1/SHA-256. |
| **42–46** | 247–276 | Play Console, Sideload OTA & Village Beta | Fastlane/GitHub Actions signed AAB (`com.dairysathi.app`), direct APK sideload + 15-min OTA check, Banaskantha Village Beta (20–50 farmers, `$100` phones), Crashlytics/Performance tuning. |
| **47–50** | 277–300 | Gold Master & Gujarat Launch | Lock `libs.versions.toml` & disclaimers, Gujarat soft launch → national scale monitoring (`60/75/85/95%` thresholds), P0 `<24h` / P1 `<1 wk` SLA runbooks, 14-day post-launch audit. |

---

## 3. Mandatory Verification Gates (Zero Slop Debt)

Before closing any phase:
1. `bash scripts/check-stubs.sh` → **0** stub/TODO/FIXME markers.
2. `./gradlew testDebugUnitTest lintDebug` → **0** test failures, **0** critical lint issues.
3. `strings.xml` parity check across `values`, `values-gu`, `values-hi` → **0** missing keys.
4. APK size gate: release signed APK **`<15 MB`**; Macrobenchmark cold start **`<2.0 s`**.
5. Mock Data isolation check: `sync_queue` contains **0** rows with `is_mock_data = 1`.
