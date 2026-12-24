# Dairy Sathi — Complete 50-Phase / 300-Step Dependency-Sorted Implementation Plan

> **Platform:** Native Android (`com.dairysathi.app`, Kotlin `2.5.0` + AGP `9.5.3` + Compose BOM `2026.11.00` + Material 3 `1.5.0` + Hilt `2.61` + Room `2.8.5` SQLite `v3.5.0` + FTS5 + WorkManager `2.12.0` + CameraX `1.7.0`/ML Kit `17.3.0` + `PdfDocument`/`pdfbox-android:2.0.27.0` + Firebase BoM `35.3.0` (`asia-south1`, no `-ktx`) + **Firebase AI Logic (`firebase-ai:18.3.0`)**, `SDK 26–36`, 16 KB aligned, **sub-15 MB R8 APK**)  
> **Source Specifications:** [12 PRD Modules · 63/63 Atomic Specs](../../prd/README.md) (`v12.0-consolidated` · Schema `v3.5.0`)  
> **Plan Structure:** **10 Modular Tracks** · **50 Phases (`01–50`)** · **300 Atomic Steps (`001–300`, exactly 6 per phase)** · **Strict Acyclic DAG (0 forward phase or step dependencies)**  
> **Companion Summary:** [IMPLEMENTATION_ROADMAP.md](../IMPLEMENTATION_ROADMAP.md) · **Conflicts:** [SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md](../../prd/SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md) · **Ledger:** [CONTEXT_LEDGER.md](../../../CONTEXT_LEDGER.md)  
> **Last Generated:** 2026-12-23

Every phase specifies **Objective, Track, Layer (`2.4`), Dependencies, Unlocks, Parallelization Lane, Effort Band, PRD Spec Links, 6 Detailed Steps** (each with Action/Exact Spec, Target Path(s), Step Dependencies, and Acceptance Check), **Phase Exit Gate**, and **Key Guardrails**.

---

## 1. Execution Dependency DAG (10 Tracks · 50 Phases)

```mermaid
flowchart TB
    T1["Track 01 · Phases 01–05 (Steps 001–030)\nGradle, Hilt, Manifest, Common, Security & Design System"]
    T2["Track 02 · Phases 06–10 (Steps 031–060)\nRoom v3.5.0 Entities, 20 Indexes, Migrations, FTS5 & DAOs"]
    T3["Track 03 · Phases 11–15 (Steps 061–090)\nDataStore, Cat A–F Firewall, Deterministic Math, 6 FSMs & Repos"]
    T4["Track 04 · Phases 16–20 (Steps 091–120)\nMedia/QR/RFID/Voice, Auth/Guest/OTP, Rules, Sync, BYOS & Backup"]
    T5["Track 05 · Phases 21–25 (Steps 121–150)\nUI Kit, Triadic Shell, AnimalSelectSheet, Onboarding & Animal Master"]
    T6["Track 06 · Phases 26–30 (Steps 151–180)\nHeat/AI (36h), PD & Calving Tx, PLM, Close-Up V11.10 & Health/EVP"]
    T7["Track 07 · Phases 31–35 (Steps 181–210)\nSold-First Milk, PDF Audit (±₹0.05), Finance v12, INS, Ext V12 & Mock Gen"]
    T8["Track 08 · Phases 36–40 (Steps 211–240)\n23 Alerts, Alert 12 Dry FSM, WorkManager, Zero-Cost AI/RAG/BYOK"]
    T9["Track 09 · Phases 41–45 (Steps 241–270)\nBento Dashboard, 20 Reports, 18 Settings, i18n/A11y & Automated QA"]
    T10["Track 10 · Phases 46–50 (Steps 271–300)\nR8 (<15MB), Chaos, Play/OTA, Banaskantha Beta & Gujarat Launch"]

    T1 --> T2
    T1 --> T3
    T1 --> T4
    T2 --> T3
    T2 --> T4
    T3 --> T4
    T3 --> T5
    T4 --> T5
    T5 --> T6
    T5 --> T7
    T6 --> T7
    T6 --> T8
    T7 --> T8
    T7 --> T9
    T8 --> T9
    T9 --> T10
    T4 -.->|"Sync/BYOS/Backup"| T8
    T4 -.->|"Chaos/Security"| T10
```

> **Critical Path (True Longest DAG Spine — 32 Phases):** `P01 → P02 → P03 → P06 → P07 → P08 → P09 → P10 → P11 → P15 → P17 → P18 → P19 → P22 → P23 → P25 → P26 → P27 → P28 → P29 → P37 → P38 → P39 → P40 → P43 → P44 → P45 → P46 → P47 → P48 → P49 → P50` *(diagram above shows primary spine + key dashed cross-track ties for readability; full symmetric phase-level edges are in §3)*  
> **Key Architecture Win:** Device services (`CameraX/ML Kit`, `BLE RFID`, `WebP/OCR`, honest offline `SpeechRecognizer`/`TextToSpeech`), Auth/Sync, BYOS Drive, and Backup (`Track 04`) are intentionally built **before** UI features (`Track 05–08`) consume them, eliminating placeholder stubs and forward cycles.

---

## 2. Track Index (10 Modular Files)

| Track | File | Phases | Steps | Layers (`2.4`) | Core Focus | Lines | Words |
| :-: | :--- | :-: | :-: | :--- | :--- | ---: | ---: |
| **01** | [track-01-phases-01-05-foundation-and-design.md](track-01-phases-01-05-foundation-and-design.md) | 01–05 | 001–030 | Layers 1–2 | Gradle, Hilt, Manifest, Common, Keystore/Biometric/PIN, Design System v1.0 | 265 | 4,039 |
| **02** | [track-02-phases-06-10-database-and-search.md](track-02-phases-06-10-database-and-search.md) | 06–10 | 031–060 | Layer 3 | Room `v3.5.0` entities, 20 compound `@Index`, Migrations, **FTS5**, DAOs, `query_cache` | 265 | 3,798 |
| **03** | [track-03-phases-11-15-data-and-domain-core.md](track-03-phases-11-15-data-and-domain-core.md) | 11–15 | 061–090 | Layer 4 (Data) + Domain | DataStore, i18n, Audit, Cat A–F Firewall, Math, 6 FSMs, Repositories & Seed | 271 | 4,005 |
| **04** | [track-04-phases-16-20-services-auth-sync-backup.md](track-04-phases-16-20-services-auth-sync-backup.md) | 16–20 | 091–120 | Layer 6 + Hardware | Media/QR/RFID/Voice, Auth/Guest/OTP, Firestore Rules, Sync, BYOS & 4-Layer Backup | 265 | 3,822 |
| **05** | [track-05-phases-21-25-shell-ui-onboarding-animals.md](track-05-phases-21-25-shell-ui-onboarding-animals.md) | 21–25 | 121–150 | Layers 4 (UI), 5 & 7 | UI Kit, Triadic Shell, 12-Tile FAB, `<AnimalSelectSheet />`, Onboarding & Animal Master | 265 | 3,995 |
| **06** | [track-06-phases-26-30-breeding-plm-closeup-health.md](track-06-phases-26-30-breeding-plm-closeup-health.md) | 26–30 | 151–180 | Layers 8–9 | Heat/AI (`36h`, `v4.2.2`), PD/Calving Tx, PLM, Close-Up V11.10, Health, Culling & EVP | 275 | 4,332 |
| **07** | [track-07-phases-31-35-milk-finance-ins-extended.md](track-07-phases-31-35-milk-finance-ins-extended.md) | 31–35 | 181–210 | Layers 10–12 + Mock | Sold-First Milk, SMS/OCR/Amul PDF (`±₹0.05`), Finance v12, `INS`, Ext V12 & Mock Gen | 269 | 4,056 |
| **08** | [track-08-phases-36-40-alerts-workers-ai-byok.md](track-08-phases-36-40-alerts-workers-ai-byok.md) | 36–40 | 211–240 | Layers 13–14 | 23 Unique Alerts, Dry Period FSM, WorkManager Suite, Firebase AI Logic/RAG/BYOK/Gemma 3 | 293 | 4,226 |
| **09** | [track-09-phases-41-45-settings-i18n-qa-perf.md](track-09-phases-41-45-settings-i18n-qa-perf.md) | 41–45 | 241–270 | Layer 15 + QA | Dashboard, Charts, 20 Reports (`PdfDocument`), 18 Settings, i18n/A11y & Automated CI | 285 | 4,149 |
| **10** | [track-10-phases-46-50-beta-release-launch.md](track-10-phases-46-50-beta-release-launch.md) | 46–50 | 271–300 | Layer 16 | R8 `<15 MB`, Baseline Profiles, Chaos, Play/OTA, Banaskantha Beta & Gujarat Launch | 282 | 3,980 |
| | **Total (10 Tracks · 50 Phases · 300 Steps)** | **01–50** | **001–300** | **Layers 1–16** | **100% Native Android · Zero Stubs · 0 Forward Deps** | **2,735** | **40,402** |

---

## 3. Complete 50-Phase Master Schedule

| Ph | Title | Trk | Depends On | Unlocks | Steps | Effort | Key Specs |
| :-: | :--- | :-: | :--- | :--- | :-: | :-: | :--- |
| **01** | Project Bootstrap, Gradle Kotlin DSL & Version Catalog | 01 | None | 02–03, 05–06 | 001–006 | 1.0 d | `1.1`, `1.2`, `1.5`, `2.2`–`2.4`, `12.1` |
| **02** | Application Entrypoint, Hilt DI Graph & Android Manifest | 01 | 01 | 03–04, 11, 16, 18, 22, 38–39 | 007–012 | 1.0 d | `2.2`, `2.3`, `2.6`, `10.2`, `12.1` |
| **03** | Core Common Utilities, Dual-Timestamp, IDs & i18n Base | 01 | 01–02 | 04–06, 09, 11–13, 16 | 013–018 | 1.0 d | `2.5`, `3.1`, `9.5`, `ADR-03` |
| **04** | Hardware Security Enclave, Keystore, PIN & Biometric Vault | 01 | 02–03 | 08, 17, 20, 40, 42 | 019–024 | 1.0 d | `ADR-09`, `8.1`, `10.1`, `10.2` |
| **05** | Design System v1.0 Tokens, Dual Themes & Ergonomics | 01 | 01, 03 | 21, 42 | 025–030 | 1.5 d | `ADR-06`, `9.1`, `9.2` |
| **06** | Common Sync Mixin, `ByosMediaObject` & Core Entities 1–10 | 02 | 01, 03 | 07–08 | 031–036 | 1.5 d | `3.1`, `3.3`, `3.5` |
| **07** | Core Entities 11–21 & Extended `v3.3.0–v3.5.0` Tables | 02 | 06 | 08, 16 | 037–042 | 1.5 d | `3.3`, `3.4`, `4.6`, `5.5` |
| **08** | `AppDatabase` `v3.5.0`, 20 Indexes, `@Relation` & Migrations | 02 | 04, 06–07 | 09–10, 20, 45 | 043–048 | 1.5 d | `ADR-02`, `2.6`, `3.2`, `3.6` |
| **09** | SQLite FTS5 Virtual Tables, Triggers, Translit & Dedup | 02 | 03, 08 | 10, 23, 33 | 049–054 | 1.0 d | `ADR-04`, `3.7`, `7.3`, `12.2` |
| **10** | Complete Room DAO Layer & `query_cache` TTL Engine | 02 | 08–09 | 11, 15, 36, 39 | 055–060 | 1.5 d | `3.3`, `3.4`, `3.7`, `5.8` |
| **11** | `UserPreferencesStore` (DataStore), `LocaleManager` & Audit | 03 | 02–03, 10 | 15, 17, 22, 24, 36, 43 | 061–066 | 1.0 d | `3.3`, `9.5`, `10.1`, `12.5` |
| **12** | Species Constants, 4-Layer Cat A–F Firewall & Retention | 03 | 03 | 13–15, 25–26, 30 | 067–072 | 1.5 d | `ADR-08`, `4.1`–`4.6` |
| **13** | Deterministic Domain Math Engines (Zero LLM Math) | 03 | 03, 12 | 14, 25–26, 30–31, 33, 35, 42 | 073–078 | 1.5 d | `1.2`, `4.5`, `5.2`, `5.5`, `5.7`, `7.1`, `7.2`, `11.1` |
| **14** | Kotlin Sealed-Class State Machines (6 Canonical FSMs) | 03 | 12–13 | 15, 19, 28–29, 33–34, 37 | 079–084 | 1.0 d | `5.2`–`5.4`, `5.6`, `6.3`, `7.3`, `10.3` |
| **15** | Offline-First Repositories (`Room` SSOT) & `form_drafts` | 03 | 10–12, 14 | 17–19, 23, 25–26, 28, 30–31, 33–36, 39 | 085–090 | 1.5 d | `2.1`, `3.4`, `4.1`, `5.8`, `7.4`, `7.5` |
| **16** | Media Pipeline, CameraX/ML Kit, BLE RFID & Voice/TTS | 04 | 02–03, 07 | 20–21, 23–25, 32, 34, 40 | 091–096 | 1.5 d | `2.2`, `2.6`, `3.5`, `5.1`, `7.2`, `8.4`, `10.4` |
| **17** | Firebase Auth, Guest Merge, OTP Limits & Session Guard | 04 | 04, 11, 15 | 18, 24, 43 | 097–102 | 1.5 d | `5.1`, `10.1`, `10.5` |
| **18** | Remote DataSources, `firestore.rules` & DPDP Core | 04 | 02, 15, 17 | 19–20, 40, 43, 47 | 103–108 | 1.5 d | `2.6`, `10.2`, `10.4`, `10.5` |
| **19** | Adaptive Multi-Device Sync Engine & Conflict Backend | 04 | 14–15, 18 | 22–23, 38, 46 | 109–114 | 1.5 d | `1.2`, `2.5`, `3.4`, `9.4`, `10.3` |
| **20** | BYOS Google Drive Vault & 4-Layer Backup / Restore | 04 | 04, 08, 16, 18 | 25, 27, 30, 34, 38, 43, 46 | 115–120 | 1.5 d | `ADR-09`, `3.4`, `3.5`, `10.2`, `10.4` |
| **21** | Core Gloved-Hand Compose Primitives & Feedback | 05 | 05, 16 | 22–24, 33, 40 | 121–126 | 1.5 d | `7.3`, `8.4`, `9.2`–`9.4` |
| **22** | Triadic Shell, 10-Group Drawer, Quick Actions & Routes | 05 | 02, 11, 19, 21 | 23–24, 36, 40–41 | 127–132 | 1.5 d | `9.2`–`9.4`, `12.1` |
| **23** | `<AnimalSelectSheet />`, Draft Autosave & Courtroom UI | 05 | 09, 15–16, 19, 21–22 | 25–26, 30, 33, 43 | 133–138 | 1.5 d | `3.4`, `9.3`, `9.4`, `10.3` |
| **24** | First-Launch 6-Screen Onboarding, Auth & PIN Gate | 05 | 11, 16–17, 21–22 | 25, 48 | 139–144 | 1.5 d | `5.1`, `9.5`, `10.1`, `10.5` |
| **25** | Animal Master & Lifecycle (7-Accordion, `"DEATH"`, OTP) | 05 | 12–13, 15–16, 20, 23–24 | 26, 30–31, 34–35, 38, 41–42 | 145–150 | 2.0 d | `4.3`, `4.5`, `5.1`, `9.3` |
| **26** | Heat/Estrus & AI (`36h` Split, Auto-Fail, `v4.2.2`) | 06 | 12–13, 15, 23, 25 | 27, 37, 41–42 | 151–156 | 1.5 d | `4.2`, `4.4`, `5.2`, `7.5` |
| **27** | Pregnancy Diagnosis (`60–100d`) & 4-Write Atomic Calving | 06 | 20, 26 | 28–29, 31, 37, 41–42 | 157–162 | 1.5 d | `4.2`, `4.4`, `4.5`, `5.2`, `7.5` |
| **28** | Pregnancy Loss & Prolapse Management (`PLM`) | 06 | 14–15, 27 | 29, 37, 41–42 | 163–168 | 1.5 d | `4.4`, `5.3`, `6.2` |
| **29** | Close-Up Transition Tracker (`105`/`105.3` V11.10) | 06 | 14, 27–28 | 37, 41–42 | 169–174 | 1.0 d | `5.4`, `6.2`, `9.2` |
| **30** | Health (13 Vacc, Deworm, Dehorn, Culling & Offline EVP) | 06 | 12–13, 15, 20, 23, 25 | 31, 35, 37, 41–42 | 175–180 | 2.0 d | `ADR-08`, `4.4`, `5.5`, `7.5` |
| **31** | Normalized Milk ("Sold-First") & Individual Tracking | 07 | 13, 15, 25, 27, 30 | 32, 41–42 | 181–186 | 1.5 d | `4.2`, `7.1`, `7.2`, `7.5` |
| **32** | SMS Regex, Camera OCR & Amul PDF Audit (`±₹0.05`) | 07 | 16, 31 | 39, 42 | 187–192 | 2.0 d | `3.4`, `4.4`, `7.2` |
| **33** | "No-Wallet" Finance Core, Quick Save & Dynamic Cats | 07 | 09, 13–15, 21, 23 | 34–35, 41–42 | 193–198 | 2.0 d | `ADR-07`, `7.3`–`7.5` |
| **34** | Animal Insurance Module (`INS` — 5 Screens & Claim FSM) | 07 | 14–16, 20, 25, 33 | 37, 42 | 199–204 | 1.5 d | `3.4`, `4.3`, `5.6`, `6.2` |
| **35** | Extended V12 Modules & Isolated Mock Data Generator | 07 | 13, 15, 25, 30, 33 | 38, 43, 45 | 205–210 | 2.0 d | `2.5`, `5.7`, `5.8` |
| **36** | Universal Alert Engine Core, Channels & Alerts UI | 08 | 10–11, 15, 22 | 37 | 211–216 | 1.0 d | `3.3`, `6.1`, `9.4`, `12.1` |
| **37** | All 23 Unique Alert Evaluators & Dry Period FSM (12) | 08 | 14, 26–30, 34, 36 | 38, 41 | 217–222 | 1.5 d | `ADR-05`, `6.2`, `6.3` |
| **38** | Nightly & Periodic Android WorkManager Suite (8 Jobs) | 08 | 02, 19–20, 25, 35, 37 | 39, 43, 46–47 | 223–228 | 1.5 d | `3.7`, `4.1`, `4.6`, `6.4`, `7.3`, `10.4` |
| **39** | Gemini AI Core, 4-Tier Queue, 97% Crush & Local RAG | 08 | 02, 10, 15, 32, 38 | 40 | 229–234 | 1.5 d | `ADR-09`, `1.2`, `8.1`–`8.3` |
| **40** | PII Anonymizer, Liability, Biometric BYOK, Gemma & Chat | 08 | 04, 16, 18, 21–22, 39 | 43, 45 | 235–240 | 1.5 d | `8.1`, `8.4`, `10.5` |
| **41** | Bento Dashboard, Fertility Matrix & Vico Charts | 09 | 22, 25–31, 33, 37 | 42, 44, 46 | 241–246 | 1.5 d | `2.2`, `9.2`–`9.4` |
| **42** | Complete 20 Reports, Offline `PdfDocument` & Exports | 09 | 04–05, 13, 25–34, 41 | 44 | 247–252 | 2.0 d | `4.5`, `10.2`, `11.1` |
| **43** | Complete 18 Settings Categories, Data Health & Help | 09 | 11, 17–18, 20, 23, 35, 38, 40 | 44 | 253–258 | 1.5 d | `3.4`, `5.8`, `10.5`, `12.5` |
| **44** | i18n Parity (`~2,000+`), A11y & Responsive Polish | 09 | 41–43 | 45 | 259–264 | 1.5 d | `9.1`, `9.2`, `9.5`, `12.6` |
| **45** | Automated Unit, Migration, Compose UI & CI Pipeline | 09 | 08, 35, 40, 44 | 46–47 | 265–270 | 3.0 d | `12.2`, `12.3` |
| **46** | R8 `<15 MB`, Baseline Profiles, Chaos (5) & Security | 10 | 19–20, 38, 41, 45 | 47–48 | 271–276 | 2.0 d | `10.2`, `12.2`, `12.3` |
| **47** | Signed Release Pipeline, Play/OTA Updates & Telemetry | 10 | 18, 38, 45–46 | 48–49 | 277–282 | 1.5 d | `12.1`, `12.4` |
| **48** | Banaskantha Village Beta (20–50 Farmers) & Triage | 10 | 24, 46–47 | 49 | 283–288 | 10–14 cd | `1.3`, `1.6`, `12.3` |
| **49** | Gold Master Freeze, Play Rollout & Support Runbooks | 10 | 47–48 | 50 | 289–294 | 1.5 d | `1.5`, `10.5`, `12.4` |
| **50** | Gujarat Soft Launch, Scaling Alerts & 14-Day Audit | 10 | 49 | Post-v1 | 295–300 | 14 cd | `1.4`, `1.6`, `12.4` |

*(Effort totals: **~72.5 engineering dev days** + **~24–28 calendar days** for Banaskantha beta & T+14d launch audit ≈ **16–20 weeks solo** or **10–12 weeks with 2 parallel devs** using the parallelization lanes below.)*

---

## 4. Complete 63/63 PRD Spec-to-Phase Traceability Matrix

| PRD Spec | Implementing Phase(s) | Key Steps |
| :--- | :--- | :--- |
| [`1.1` Product Identity & Mission](../../prd/01-product-and-adrs/1.1-product-identity-mission.md) | P01 | 001–003 |
| [`1.2` Core Value Propositions](../../prd/01-product-and-adrs/1.2-core-value-propositions.md) | P01, P13, P19, P39 | 002, 073–078, 113 |
| [`1.3` Target Personas](../../prd/01-product-and-adrs/1.3-target-personas.md) | P48 | 283–284 |
| [`1.4` Product Scope Boundaries](../../prd/01-product-and-adrs/1.4-product-scope-boundaries.md) | P50 (post-v1 handoff) | 300 |
| [`1.5` Canonical ADRs (01–10)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md) | P01, P03–P05, P08, P09, P12, P20, P30, P33, P37, P39, P49 | Cross-cutting |
| [`1.6` Success Metrics, KPIs & ROI](../../prd/01-product-and-adrs/1.6-success-metrics-product-kpis-farmer-roi-targets.md) | P48, P50 | 288, 296 |
| [`2.1` Offline-First Architecture](../../prd/02-architecture-and-stack/2.1-high-level-offline-first-native-android-architecture.md) | P15 | 085–090 |
| [`2.2` Native Android Stack Matrix](../../prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md) | P01, P02, P04, P16, P41 | 002, 091–096, 245 |
| [`2.3` Clean Architecture Package Layout](../../prd/02-architecture-and-stack/2.3-clean-architecture-module-package-layout.md) | P01, P02 | 005, 009–012 |
| [`2.4` 16-Layer Build Order](../../prd/02-architecture-and-stack/2.4-16-layer-dependency-sorted-build-order.md) | P01–P50 (Track mapping) | All |
| [`2.5` Dual-Timestamp & Clock Drift](../../prd/02-architecture-and-stack/2.5-dual-timestamp-clock-drift-architecture.md) | P03, P19, P35 | 014, 113, 131, 209 |
| [`2.6` Manifest Permissions & Room Config](../../prd/02-architecture-and-stack/2.6-android-manifest-permissions-room-configuration.md) | P02, P08, P16, P18 | 003, 007, 044, 093–095 |
| [`3.1` Naming, Common Fields & IDs](../../prd/03-database-schema/3.1-naming-common-fields-id-conventions.md) | P03, P06 | 013, 031 |
| [`3.2` Schema History `v1.0→v3.5`](../../prd/03-database-schema/3.2-complete-schema-history-v1-0-0-v3-5-0.md) | P08 | 045–048 |
| [`3.3` Core Entity Tables (21)](../../prd/03-database-schema/3.3-core-entity-tables-21-baseline-tables.md) | P06, P07, P10, P11, P36 | 032–038, 055–058, 061, 211 |
| [`3.4` Module & Infra Tables (`v3.3–3.5`)](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md) | P07, P10, P15, P19, P20, P23, P32, P34, P43 | 039–042, 057–058, 255, 258 |
| [`3.5` `ByosMediaObject` Descriptor](../../prd/03-database-schema/3.5-byosmediaobject-embedded-descriptor-v3-5-0.md) | P06, P16, P20 | 031, 091, 115 |
| [`3.6` 20 Compound `@Index` Defs](../../prd/03-database-schema/3.6-compound-indexes-20-total-room-sqlite-index.md) | P08 | 043, 048 |
| [`3.7` Search, Cache TTL & Eviction](../../prd/03-database-schema/3.7-search-query-cache-eviction-targets.md) | P09, P10, P38 | 049–054, 059, 225 |
| [`4.1` 4-Layer Validation Architecture](../../prd/04-business-rules-and-validation/4.1-4-layer-validation-architecture.md) | P12, P15, P38 | 068–069, 072, 223 |
| [`4.2` Severity Matrix (Cat A–F)](../../prd/04-business-rules-and-validation/4.2-severity-matrix-categories-a-f.md) | P12, P26, P27, P31 | 069, 151, 160, 181 |
| [`4.3` Immutable & Locked Fields](../../prd/04-business-rules-and-validation/4.3-immutable-locked-fields.md) | P12, P25, P34 | 070, 147–148, 198, 199 |
| [`4.4` Canonical Species Constants](../../prd/04-business-rules-and-validation/4.4-canonical-species-biological-constants.md) | P12, P26–P28, P30, P32 | 067, 153, 159, 163, 189 |
| [`4.5` Grace Period & Grandfathered](../../prd/04-business-rules-and-validation/4.5-purchased-animal-grace-period-grandfathered-records.md) | P12, P13, P25, P27, P42 | 070, 073, 147, 159, 247 |
| [`4.6` Retention, Soft-Delete & Archive](../../prd/04-business-rules-and-validation/4.6-lifecycle-retention-soft-delete-archiving.md) | P07, P12, P38 | 042, 071, 223–224 |
| [`5.1` Animal Master & Lifecycle](../../prd/05-operational-modules/5.1-animal-master-lifecycle-module.md) | P16, P17, P24, P25 | 094, 099, 139–142, 145–150 |
| [`5.2` Breeding & Reproduction](../../prd/05-operational-modules/5.2-breeding-reproduction-engine.md) | P13, P14, P26, P27 | 076, 083, 151–162 |
| [`5.3` Pregnancy Loss & Prolapse (`PLM`)](../../prd/05-operational-modules/5.3-pregnancy-loss-prolapse-management-plm.md) | P14, P28 | 163–168 |
| [`5.4` Close-Up Tracker (V11.10)](../../prd/05-operational-modules/5.4-close-up-transition-period-tracker-module-105-105-3.md) | P14, P29 | 080, 169–174 |
| [`5.5` Health, Vacc, Deworm, Dehorn, EVP](../../prd/05-operational-modules/5.5-health-vaccination-deworming-dehorning-evp.md) | P07, P13, P30 | 035, 042, 077, 175–180 |
| [`5.6` Animal Insurance (`INS`)](../../prd/05-operational-modules/5.6-animal-insurance-module-ins.md) | P14, P34 | 081, 199–204 |
| [`5.7` Extended Farm Modules (V12)](../../prd/05-operational-modules/5.7-extended-farm-modules-master-prd-2-v3-5-0.md) | P13, P35 | 077, 205–208 |
| [`5.8` Mock Data Generator](../../prd/05-operational-modules/5.8-in-place-mock-data-generator-utility.md) | P10, P15, P35, P43 | 058, 085, 209–210, 257 |
| [`6.1` Universal Alert Design Rules](../../prd/06-alerts-and-automation/6.1-universal-alert-design-rules.md) | P36 | 211–216 |
| [`6.2` 23-Alert Taxonomy (Zero Collisions)](../../prd/06-alerts-and-automation/6.2-canonical-23-alert-taxonomy-zero-id-collisions.md) | P28, P29, P34, P37 | 217–222 |
| [`6.3` 3-Phase Dry Period FSM (12)](../../prd/06-alerts-and-automation/6.3-3-phase-dry-period-alert-state-machine-alert-12.md) | P14, P37 | 079, 219 |
| [`6.4` Nightly WorkManager Automation](../../prd/06-alerts-and-automation/6.4-nightly-background-automation-android-workmanager.md) | P38 | 223–228 |
| [`7.1` Sold-First Milk Production](../../prd/07-finance-milk-and-pdf/7.1-normalized-milk-production-sold-first-allocation.md) | P13, P31 | 074, 181–186 |
| [`7.2` 3 Milk Channels + Amul PDF Audit](../../prd/07-finance-milk-and-pdf/7.2-three-milk-entry-channels-cooperative-pdf-audit-milk.md) | P13, P16, P31, P32 | 075, 091, 187–192 |
| [`7.3` Finance Core & Dynamic Cats](../../prd/07-finance-milk-and-pdf/7.3-no-wallet-financial-core-dynamic-categories-v12-0-fi.md) | P09, P14, P21, P33, P38 | 050, 082, 122, 193–198 |
| [`7.4` 12/7/5 Finance Taxonomy](../../prd/07-finance-milk-and-pdf/7.4-complete-financial-category-taxonomy-12-expense-7-in.md) | P15, P33 | 090, 198 |
| [`7.5` 9 Auto-Creation Finance Triggers](../../prd/07-finance-milk-and-pdf/7.5-canonical-9-auto-creation-financial-triggers.md) | P15, P26, P27, P30, P31, P33 | 088, 153, 159, 175–178, 181 |
| [`8.1` Free-Tier AI & Quota Guardrails](../../prd/08-ai-voice-and-safety/8.1-free-tier-reality-quota-guardrails.md) | P04, P39, P40 | 022, 229, 233–234, 237–238 |
| [`8.2` 4-Tier AI Priority Queue](../../prd/08-ai-voice-and-safety/8.2-4-tier-priority-queue-fair-share-scheduler.md) | P39 | 229 |
| [`8.3` 97% Token Crush & Local RAG](../../prd/08-ai-voice-and-safety/8.3-context-pre-processing-97-token-reduction-rag.md) | P39 | 230–231 |
| [`8.4` Multilingual, PII, Liability & Voice](../../prd/08-ai-voice-and-safety/8.4-native-multilingual-privacy-anonymization-medical-li.md) | P16, P21, P40 | 095–096, 125, 235–236, 239–240 |
| [`9.1` Color Tokens & Dual Themes](../../prd/09-design-system-ux-i18n/9.1-color-tokens-dual-theme-modes-design-system-md-v1-0.md) | P05, P44 | 026, 030, 261 |
| [`9.2` Typography, Spacing & Motion](../../prd/09-design-system-ux-i18n/9.2-typography-spacing-ergonomics-motion.md) | P05, P21, P22, P29, P41, P44 | 025, 027–029, 260, 262–264 |
| [`9.3` Shell, Action Sep & AnimalSelect](../../prd/09-design-system-ux-i18n/9.3-application-shell-action-separation-animalselect.md) | P21–P23, P25, P41 | 127–136, 146, 242–244 |
| [`9.4` UX State Machines & Empty States](../../prd/09-design-system-ux-i18n/9.4-ux-state-machines-sync-indicators-toasts-empty-state.md) | P19, P21–P23, P36, P41 | 113, 123–124, 128, 138, 246 |
| [`9.5` i18n Architecture (`gu`/`hi`/`en`)](../../prd/09-design-system-ux-i18n/9.5-internationalization-i18n-architecture.md) | P03, P11, P24, P44 | 016–018, 063, 139, 259 |
| [`10.1` Access Model, Sessions & Tiers](../../prd/10-security-sync-and-backup/10.1-access-model-sessions-critical-action-protection.md) | P04, P11, P17, P24 | 021, 024, 064–065, 097–102, 143 |
| [`10.2` Encryption & Firestore Rules](../../prd/10-security-sync-and-backup/10.2-encryption-corrected-firestore-storage-rules.md) | P02, P04, P18, P20, P42, P46 | 008, 019–020, 023, 103, 120, 276 |
| [`10.3` Adaptive Multi-Device Sync](../../prd/10-security-sync-and-backup/10.3-adaptive-multi-device-sync-engine.md) | P14, P19, P23 | 083, 109–114, 138 |
| [`10.4` Spark Opt, BYOS & 4-Layer Backup](../../prd/10-security-sync-and-backup/10.4-zero-cost-firebase-optimization-byos-v3-5-0-media-va.md) | P16, P18, P20, P38 | 091–092, 105, 115–119, 227 |
| [`10.5` India DPDP Act & GDPR](../../prd/10-security-sync-and-backup/10.5-india-dpdp-act-gdpr-compliance.md) | P17, P18, P24, P40, P43, P49 | 007, 107–108, 239, 258, 291 |
| [`11.1` 20 Reports Catalog & Exports](../../prd/11-reports-and-exports/11.1-reports-catalog-20-reports-formulas-exports.md) | P13, P42 | 078, 247–252 |
| [`12.1` Lifecycle, Shortcuts & OTA](../../prd/12-android-nfrs-qa-and-release/12.1-android-app-lifecycle-shortcuts-ota-update-strategy.md) | P01, P02, P22, P36, P47 | 003, 132, 213, 279 |
| [`12.2` NFRs & Performance SLAs](../../prd/12-android-nfrs-qa-and-release/12.2-non-functional-requirements-performance-slas.md) | P09, P45, P46 | 054, 060, 271–274 |
| [`12.3` QA, Chaos & Village Beta](../../prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md) | P45, P46, P48 | 265–270, 275, 283–288 |
| [`12.4` Distribution, Signing & SLAs](../../prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md) | P47, P49, P50 | 277–282, 292–295 |
| [`12.5` 18 Universal Settings](../../prd/12-android-nfrs-qa-and-release/12.5-18-universal-settings-categories.md) | P11, P43 | 061, 253–258 |
| [`12.6` Domain Glossary](../../prd/12-android-nfrs-qa-and-release/12.6-domain-glossary.md) | P44 | 259 |

---

## 5. Canonical Inventory Coverage Check

| Canonical Inventory | Count | Covered In |
| :--- | :-: | :--- |
| Baseline + `v3.3–v3.5` Tables (excl. dropped aliases) | 21 + 26+ | P06–P07 (Steps 031–042) |
| Compound Room `@Index` Definitions (+ 4 auxiliary) | **20** | P08 (Step 043) |
| Domain FSMs (Dry, Close-Up, Claim, Finance 7-State, Repro, Conflict) | **6** | P14 (Steps 079–084) |
| Onboarding Screens (Language → Spotlight Tutorial) | **6** | P24 (Steps 139–144) |
| Navigation Drawer Groups / Quick Action Tiles / Static Shortcuts | **10 / 12 / 4** | P22 (Steps 130–132) |
| `<AnimalSelectSheet />` `AnimalFormPreset` Filters | **10** | P23 (Step 133) |
| Empty State Contexts | **12** | P21 (Step 124) |
| Cow/Buffalo Breeds + Offline Name Bank (`50 M / 50 F`) | **All / 100** | P12 (067) & P25 (145) |
| PLM Loss Types / Trigger Pathways | **8 / 5** | P28 (Steps 163–166) |
| Vaccines / Health Conditions / EVP Exclusions | **13 / 18 / 10** | P06 (034–035) & P30 (175, 178, 180) |
| Financial Taxonomy (`Expense / Income / Debt-Loan`) | **12 / 7 / 5** | P15 (090) & P33 (198) |
| Canonical Auto-Creation Financial Triggers | **9** | P15 (088) & P33 (198) |
| Animal Insurance Schemes / Screens | **8 / 5** | P34 (Steps 199–204) |
| Mock Data Allowed Tables / Scenarios / Module Toggles | **13 / 8 / 10** | P35 (Steps 209–210) |
| Unique Alert Types (`ADR-05` — zero ID collisions) | **23** | P37 (Steps 217–222) |
| WorkManager Autonomous Jobs | **8** | P38 (Steps 223–228) |
| Reports Catalog (Deterministic Kotlin + Gujarati `PdfDocument`) | **20** | P42 (Steps 247–252) |
| Universal Settings Categories (incl. Sec 18 Insurance) | **18** | P43 (Steps 253–258) |
| Chaos Engineering Scenarios | **5** | P46 (Step 275) |
| Free-Tier Scaling Thresholds (`60% / 75% / 85% / 95%`) | **4** | P50 (Step 295) |

---

## 6. Parallelization Lanes (2-Dev Team Fast-Track)

| Window | Developer A (Platform / Data / Sync / AI) | Developer B (Design / Shell / Ops UI / QA) | Sync Point |
| :--- | :--- | :--- | :--- |
| **W1** | P01 → P02 → P03 → P04 | P05 (after P03) | End of Track 01 |
| **W2** | P06 → P07 → P08 → P09 → P10 | P12 → P13 → P14 (pure Kotlin!) | End of P14 |
| **W3** | P11 → P15 → P17 → P18 → P19 → P20 | P16 (after P07) → P21 | End of Track 04 |
| **W4** | P22 → P23 → P25 | P24 (after P22) | Start of Track 06 |
| **W5** | P26 → P27 → P28 → P29 | P30 (parallel w/ P29) | Start of Track 07 |
| **W6** | P31 → P32 → P34 | P33 → P35 | Start of Track 08 |
| **W7** | P36 → P37 → P38 | P39 → P40 (after P32) | Start of Track 09 |
| **W8** | P41 → P42 → P44 | P43 → P45 (after P44) | Start of Track 10 |
| **W9–W12** | P46 → P47 → P48 (field) → P49 → P50 | Beta support, slip QA & docs | Gold Master |

---

## 7. Mandatory Global Verification Gates (Activation-Phased)

1. `bash scripts/check-stubs.sh` *(active now; pass `app/src` once code exists)* → **`0`** stub / TODO / FIXME markers.
2. `python3 scripts/check-strings-parity.py` *(activates at **Phase 01 Step 006**)* → **`0`** missing keys or format mismatches across `values`, `values-gu`, `values-hi`.
3. `bash scripts/check-security-invariants.sh` *(activates at **Phase 45 Step 268**)* → **`0`** hardcoded `AIza` keys, `0` `firebase-storage` deps, `0` location permissions, `0` `fallbackToDestructiveMigration`, `0` main-classpath test-dep leaks.
4. `./gradlew testDebugUnitTest lintDebug` *(activates after **Phase 01 Steps 001–003**)* → **`0`** failing tests, **`0`** critical lint errors.
5. Mock Data isolation check: `sync_queue` contains **`0`** rows where `sync_status = 'excluded'` *(canonical barrier; see `10.2`)*.
6. Release gates (Track 10): APK **`< 15 MB`** target, Cold Start **`< 2.0 s`** Macrobenchmark (`< 3.0 s` field worst-case), Warm **`< 1.0 s`**, **`60 fps`** target (`<=5%` jank), Battery **`< 5% / hr`** (50% indoor brightness).

---

## 8. Source PRD Errata Noted During Plan Synthesis & Open v1.1 Items

Three minor legacy strings inside `docs/prd/` were **normalized cleanly to Native Android Kotlin** inside this plan (without modifying the PRD docs unasked):
- [`1.2`](../../prd/01-product-and-adrs/1.2-core-value-propositions.md) mentions `"JS/TS"` → implemented strictly in **pure Kotlin** (`Track 03`).
- [`1.5` (ADR-10)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md) mentions `"50 Phases / 250 Steps"` → reconciled to **50 Phases / 300 Steps** matching [IMPLEMENTATION_ROADMAP.md](../IMPLEMENTATION_ROADMAP.md) and [CONTEXT_LEDGER.md](../../../CONTEXT_LEDGER.md).
- [`4.1`](../../prd/04-business-rules-and-validation/4.1-4-layer-validation-architecture.md) mentions `"Zod + RHF"` → implemented as **pure Kotlin `FieldValidators.kt`** (`Phase 12`, Step 068).

Genuine **external domain data gaps** absent from all 106 source docs are intentionally **not fabricated** and are tracked cleanly in **Phase 50 Step 299** (`Linear Two-Axis Fat/SNF formula`, `Mastitis CMT/SCC matrix`, `Gujarat feed DM%/CP%/TDN table`, `per-vaccine exact ml/mg/kg dosages`, and the 3 minor source variances).
