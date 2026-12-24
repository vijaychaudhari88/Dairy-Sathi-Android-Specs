# Dairy Sathi — Native Android Implementation Roadmap (50 Phases / 300 Steps)

> **Master Spec:** [Native Android Modular PRD & Spec Suite (12 Modules / 63 Specs)](../prd/README.md)  
> **Single Source of Truth Plan:** **[50-Phase / 300-Step Dependency-Sorted Implementation Plan →](implementation-plan/README.md)** (10 modular tracks covering all 63/63 specs, strict DAG ordering, step-level target files, dependencies, and exit gates)  
> **Platform:** Native Android (`com.dairysathi.app`, `SDK 26–36`, **JDK 21 min**, 16 KB aligned, target `<15 MB` R8 APK) — exact dependency pins live solely in [`2.2`](../prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md).  
> **Last Synced:** 2026-12-24 *(aligned 1:1 with `implementation-plan/README.md`; all legacy export phase splits superseded)*

---

## 1. Execution Track Overview (10 Tracks · 50 Phases · 300 Steps)

```mermaid
flowchart LR
    T1["T1 · P01–05\nBootstrap, Hilt, Security & Design"] --> T2["T2 · P06–10\nRoom v3.5, Indexes & FTS5"]
    T2 --> T3["T3 · P11–15\nDataStore, Rules, Math & Repos"]
    T3 --> T4["T4 · P16–20\nMedia/Auth/Rules/Sync/BYOS"]
    T4 --> T5["T5 · P21–25\nUI Kit, Shell, Onboarding & Animals"]
    T5 --> T6["T6 · P26–30\nBreeding, PLM, Close-Up & Health"]
    T6 --> T7["T7 · P31–35\nMilk, PDF, Finance, INS & Ext V12"]
    T7 --> T8["T8 · P36–40\n23 Alerts, Workers & AI/BYOK"]
    T8 --> T9["T9 · P41–45\nDashboard, 20 Reports, i18n & QA"]
    T9 --> T10["T10 · P46–50\nR8, Chaos, Play/OTA, Beta & Launch"]
```

---

## 2. Track-by-Track Milestone Schedule (1:1 with `implementation-plan/README.md`)

| Track | Phases | Steps | Workstream | Key Deliverables & Exit Gate |
| :-: | :-: | :-: | :--- | :--- |
| **01** | **01–05** | 001–030 | Foundation & Design System | Gradle `9.6` Kotlin DSL (`JDK 21 min`), `libs.versions.toml` (`2.2`), Hilt `2.61`, Manifest, dual-timestamp & ID helpers, Keystore/Biometric/PIN enclave, Design System v1.0 (Sunlight AAA & Night Vision). |
| **02** | **06–10** | 031–060 | Database Schema & Search | Room `2.8.5` (`WAL` mode + optional SQLCipher), core + `v3.3–3.5` entities, 20 compound `@Index` + 4 aux, `MigrationTestHelper`, **SQLite FTS5** virtual tables + triggers, DAOs. |
| **03** | **11–15** | 061–090 | Data, Rules & Domain Core | `UserPreferencesStore` (DataStore), `LocaleManager`, species constants, Cat A–F firewall, pure Kotlin math engines, 6 sealed-class FSMs, offline-first repositories & `form_drafts`. |
| **04** | **16–20** | 091–120 | Device Services, Auth, Sync & Backup | CameraX/Play Code Scanner, BLE RFID, WebP/OCR, Voice/TTS, Credential Manager/Guest auth, corrected `firestore.rules` (explicit allowlist, default-deny, `sync_status != 'excluded'`), delta-cursor WorkManager sync, BYOS Drive & 4-layer backup. |
| **05** | **21–25** | 121–150 | Shell, UI Kit, Onboarding & Animals | Gloved-hand Compose primitives, Triadic Shell (10-group drawer, 12-tile FAB, 4 shortcuts), `<AnimalSelectSheet />` + draft autosave, 6-screen onboarding, Animal Master & lifecycle. |
| **06** | **26–30** | 151–180 | Breeding, PLM, Close-Up & Health | Heat/AI (`36h` split), PD (`60–100d`) & 4-write atomic Calving, PLM + Uterine Prolapse, Close-Up V11.10 (`Day -26/-21`), Health (13 vaccines, deworming, dehorning, culling, offline EVP). |
| **07** | **31–35** | 181–210 | Milk, Finance, `INS`, Ext V12 & Mock | Sold-First Milk, SMS/OCR/Amul PDF audit (`±₹0.05`), "No-Wallet" Finance Core + Quick Save + 9 triggers, Animal Insurance (`INS`, 5 screens), Extended V12 modules & `src/debug/` Mock Data Generator. |
| **08** | **36–40** | 211–240 | Alerts, Workers & Zero-Cost AI | Universal Alert Engine, 23 unique alerts (`ADR-05`), Alert 12 Dry Period FSM, 8 WorkManager jobs, Firebase AI Logic (`gemini-3.5-flash-lite`/`3.8-flash` + App Check), local RAG, Biometric BYOK (`x-goog-api-key`), opt-in LiteRT-LM Gemma 3. |
| **09** | **41–45** | 241–270 | Dashboard, Reports, Settings, i18n & QA | Bento Dashboard & Vico charts, 20 offline `PdfDocument` reports, 18 Settings categories, `gu`/`hi`/`en` parity & A11y, JUnit 4 + Roborazzi `1.82.0` + Robolectric `4.16.0` + `ui-test-junit4` + Maestro CLI `v2.14.0` + CI Fast Gate & Device Tier. |
| **10** | **46–50** | 271–300 | R8, Chaos, Play/OTA, Beta & Launch | R8 + Baseline Profiles (target `<15 MB` APK, `<2.0 s` Macrobenchmark cold start), 5 chaos scenarios, signed Play/OTA release (`v*.*.*`), Banaskantha village beta (20–50 farmers), Gold Master & Gujarat launch (`60/75/85/95%` scaling thresholds). |

*(Total: **50 phases · 300 steps, exactly 6 per phase** · **~72.5 engineering dev days** + **~24–28 calendar days** for beta & post-launch audit.)*

---

## 3. Verification Gates (Activation-Phased)

1. `bash scripts/check-stubs.sh` *(active now; scope to `app/src` once scaffolded)* → **0** stub/TODO/FIXME markers.
2. `python3 scripts/check-strings-parity.py` *(activates at **Phase 01 Step 006**)* → **0** missing keys across `values`, `values-gu`, `values-hi`.
3. `./gradlew testDebugUnitTest lintDebug` *(activates after **Phase 01 Steps 001–003**)* → **0** failing tests, **0** critical lint issues.
4. `bash scripts/check-security-invariants.sh` *(activates at **Phase 45 Step 268**)* → **0** hardcoded `AIza` keys, `0` `firebase-storage`, `0` location perms, `0` `fallbackToDestructiveMigration`, `0` main-classpath test-dep leaks.
5. Mock Data isolation check: `sync_queue` contains **0** rows with `sync_status = 'excluded'`.
6. Release gates (Track 10): APK **`<15 MB`** target, Cold Start **`<2.0 s`** Macrobenchmark (`<3.0 s` field worst-case), Warm **`<1.0 s`**, Battery **`<5%/hr`** (50% indoor brightness).
