# Graph Report - dairy Sathi app prd and specs  (2026-12-24)

## Corpus Check
- 90 files · ~37,642 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 592 nodes · 1980 edges · 13 communities
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Spec 3.4: Module & Infrastructure Tables
- Phase 25: Animal Master
- Phase 16: Media Pipeline
- Phase 46: R8 Shrinking
- Phase 38: Nightly
- Phase 14: Kotlin Sealed-Class State Machines
- Phase 41: Bento Dashboard
- Spec 6.2: Canonical 23-Alert Taxonomy
- Phase 11: UserPreferencesStore
- Phase 15: Offline-First Repository Layer
- Phase 42: Complete 20-Report Catalog
- Phase 43: Complete 18 Universal Settings
- Phase 39: Zero-Cost Gemini AI Core

## God Nodes (most connected - your core abstractions)
1. `3.4 — 3.4 Module & Infrastructure Tables Added in v3.3.0–v3.5.0` - 41 edges
2. `Phase 15: Offline-First Repository Layer (Room SSOT) & form_drafts` - 40 edges
3. `Phase 43: Complete 18 Universal Settings Categories, Data Health & Help Center` - 38 edges
4. `Step 058: Implement Alert, Activity, Queue, Audit & AI Telemetry DAOs` - 33 edges
5. `Phase 33: "No-Wallet" Financial Core, v12.0 Quick Save & Dynamic Categories` - 31 edges
6. `6.2 — 6.2 Canonical 23-Alert Taxonomy (Zero ID Collisions)` - 28 edges
7. `3.3 — 3.3 Core Entity Tables (21 Baseline Tables)` - 27 edges
8. `Phase 25: Animal Master & Lifecycle Module` - 26 edges
9. `Phase 13: Deterministic Domain Math Engines (Zero LLM Arithmetic)` - 25 edges
10. `Phase 16: Media Pipeline, CameraX/ML Kit, BLE RFID & Honest Offline Voice/TTS` - 25 edges

## Surprising Connections (you probably didn't know these)
- `Phase 01: Project Bootstrap, Gradle Kotlin DSL & Version Catalog` --implements--> `1.1 — 1.1 Product Identity & Mission`  [EXTRACTED]
  docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md → docs/prd/01-product-and-adrs/1.1-product-identity-mission.md
- `Phase 05: Design System v1.0 Tokens, Dual Theme Modes, Typography & Ergonomics` --enforces--> `ADR-06: Design System & A11y`  [EXTRACTED]
  docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md → docs/prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md
- `Phase 33: "No-Wallet" Financial Core, v12.0 Quick Save & Dynamic Categories` --enforces--> `ADR-07: Financial Category Save`  [EXTRACTED]
  docs/plan/implementation-plan/track-07-phases-31-35-milk-finance-ins-extended.md → docs/prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md
- `Phase 36: Universal Alert Engine Core, Notification Channels & Alerts UI` --implements--> `6.1 — 6.1 Universal Alert Design Rules`  [EXTRACTED]
  docs/plan/implementation-plan/track-08-phases-36-40-alerts-workers-ai-byok.md → docs/prd/06-alerts-and-automation/6.1-universal-alert-design-rules.md
- `Phase 37: All 23 Unique Alert Evaluators (1–23) & 3-Phase Dry Period FSM` --enforces--> `ADR-05: Alert Taxonomy`  [EXTRACTED]
  docs/plan/implementation-plan/track-08-phases-36-40-alerts-workers-ai-byok.md → docs/prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md

## Communities (13 total, 0 thin omitted)

### Community 0 - "Spec 3.4: Module & Infrastructure Tables"
Cohesion: 0.06
Nodes (87): 3.3 — 3.3 Core Entity Tables (21 Baseline Tables), 3.4 — 3.4 Module & Infrastructure Tables Added in v3.3.0–v3.5.0, Phase 10: Complete Room DAO Layer & query_cache / Invalidation Engine, Step 010: Create MainActivity.kt (@AndroidEntryPoint) with edge-to-edge & locale hook, Step 013: Implement IdGenerator.kt (pushId() + uuidV7()), Step 031: Implement SyncAuditMixin (@Embedded), ByosMediaObject & RoomTypeConverters, Step 032: Create FarmerEntity (Table 1: farmers) & AnimalEntity (Table 2: animals), Step 033: Create Breeding Entities (Tables 3–6: heat_records, ai_records, pregnancy_tests, calving_records) (+79 more)

### Community 1 - "Phase 25: Animal Master"
Cohesion: 0.06
Nodes (78): plan-index — Dairy Sathi — Complete 50-Phase / 300-Step Dependency-Sorted Implementation Plan, Track 03 (P11–P15), Track 05 (P21–P25), Track 06 (P26–P30), Track 07 (P31–P35), Track 08 (P36–P40), roadmap — Dairy Sathi — Native Android Implementation Roadmap (50 Phases / 300 Steps), 4.1 — 4.1 4-Layer Validation Architecture (+70 more)

### Community 2 - "Phase 16: Media Pipeline"
Cohesion: 0.07
Nodes (57): Track 01 (P01–P05), Track 02 (P06–P10), Track 04 (P16–P20), 1.5 — 1.5 Canonical Architecture Decision Records (ADRs), 2.2 — 2.2 Canonical Native Android Technology Stack Matrix, 2.3 — 2.3 Clean Architecture Module & Package Layout, 2.4 — 2.4 16-Layer Dependency-Sorted Build Order, 2.5 — 2.5 Dual-Timestamp & Clock Drift Architecture (+49 more)

### Community 3 - "Phase 46: R8 Shrinking"
Cohesion: 0.07
Nodes (63): Track 09 (P41–P45), Track 10 (P46–P50), 1.1 — 1.1 Product Identity & Mission, 1.2 — 1.2 Core Value Propositions, 1.3 — 1.3 Target Personas, 1.4 — 1.4 Product Scope Boundaries, 1.6 — 1.6 Success Metrics, Product KPIs & Farmer ROI Targets, 12.2 — 12.2 Non-Functional Requirements & Performance SLAs (+55 more)

### Community 4 - "Phase 38: Nightly"
Cohesion: 0.08
Nodes (43): 6.4 — 6.4 Nightly Background Automation (Android WorkManager), Phase 19: Adaptive Multi-Device Sync Engine & Conflict Courtroom Backend, Phase 35: Extended Farm Modules (Master PRD 2) & In-Place Mock Data Generator, Phase 38: Nightly & Periodic Android WorkManager Suite, Step 012: Create core/di/NetworkModule.kt with adaptive OkHttp timeouts, Step 014: Implement DualTimestamp.kt & rolling 5-offset clock-drift tracker, Step 071: Implement RetentionAndArchiveRules.kt (4.6 Soft-Delete & Orphan Prevention), Step 077: Implement HealthScoreAndCullingMath.kt + RationAndWeightMath.kt (+35 more)

### Community 5 - "Phase 14: Kotlin Sealed-Class State Machines"
Cohesion: 0.12
Nodes (42): synthesis-plan — Dairy Sathi — Master PRD & Technical Specification Synthesis Plan, 5.1 — 5.1 Animal Master & Lifecycle Module, 5.2 — 5.2 Breeding & Reproduction Engine, 5.3 — 5.3 Pregnancy Loss & Prolapse Management (PLM), 5.4 — 5.4 Close-Up Transition Period Tracker (Module 105 / 105.3 — V11.10 Authoritative), 5.5 — 5.5 Health, Vaccination, Deworming, Dehorning & EVP, 5.6 — 5.6 Animal Insurance Module (INS), 5.7 — 5.7 Extended Farm Modules (Master PRD 2 — v3.5.0) (+34 more)

### Community 6 - "Phase 41: Bento Dashboard"
Cohesion: 0.11
Nodes (40): 9.1 — 9.1 Color Tokens & Dual Theme Modes (DESIGN_SYSTEM.md v1.0 — ADR-06), 9.2 — 9.2 Typography, Spacing, Ergonomics & Motion, 9.3 — 9.3 Application Shell, Action Separation & <AnimalSelect />, 9.4 — 9.4 UX State Machines, Sync Indicators, Toasts & Empty States, Phase 05: Design System v1.0 Tokens, Dual Theme Modes, Typography & Ergonomics, Phase 21: Core Gloved-Hand Compose UI Primitives & Feedback Components, Phase 22: Triadic Application Shell, Drawer, Quick Actions, Navigation & Shortcuts, Phase 29: Close-Up Transition Period Tracker (Module 105 / 105.3 — V11.10) (+32 more)

### Community 7 - "Spec 6.2: Canonical 23-Alert Taxonomy"
Cohesion: 0.11
Nodes (39): 6.2 — 6.2 Canonical 23-Alert Taxonomy (Zero ID Collisions), Phase 36: Universal Alert Engine Core, Notification Channels & Alerts UI, Phase 37: All 23 Unique Alert Evaluators (1–23) & 3-Phase Dry Period FSM, Step 211: Implement AlertComputedProjection.kt (Zero Stored Derived Fields), Step 212: Implement DismissAndSnoozeAlertUseCase.kt (1-Yr Archive & Non-Dismissible Guard), Step 213: Build NotificationChannelsManager.kt & BadgeCountManager.kt, Step 214: Build AlertsScreen.kt (/alerts, /alerts/all) & Dismissed Archive Tab, Step 215: Implement Alert Deduplication & Reconciliation Helper (+31 more)

### Community 8 - "Phase 11: UserPreferencesStore"
Cohesion: 0.16
Nodes (29): 9.5 — 9.5 Internationalization (i18n) Architecture, 10.1 — 10.1 Access Model, Sessions & Critical Action Protection, 10.5 — 10.5 India DPDP Act & GDPR Compliance, Phase 11: UserPreferencesStore (DataStore), LocaleManager & AuditLogger, Phase 17: Firebase Auth, Guest Mode Merge, Phone OTP Limits & Session Guard, Phase 24: First-Launch 6-Screen Onboarding, Auth Screens & PIN Gate, Step 020: Implement SecurePrefsStore.kt (DataStore 1.3.0 + Google Tink 1.24.0), Step 021: Implement PinManager.kt (4-digit offline PIN + 15-min inactivity lock) (+21 more)

### Community 9 - "Phase 15: Offline-First Repository Layer"
Cohesion: 0.16
Nodes (27): 2.1 — 2.1 High-Level Offline-First Native Android Architecture, 7.4 — 7.4 Complete Financial Category Taxonomy (12 Expense / 7 Income / 5 Debt-Loan), 7.5 — 7.5 Canonical 9 Auto-Creation Financial Triggers, Phase 09: SQLite FTS5 Virtual Tables, Triggers, Transliteration & Fuzzy Dedup, Phase 15: Offline-First Repository Layer (Room SSOT) & form_drafts, Phase 33: "No-Wallet" Financial Core, v12.0 Quick Save & Dynamic Categories, Step 017: Implement UnicodeNormalizer.kt & Gujarati/Devanagari script helpers, Step 049: Implement IndicTransliterator.kt (EN ↔ GU ↔ HI phonetic tokens) (+19 more)

### Community 10 - "Phase 42: Complete 20-Report Catalog"
Cohesion: 0.15
Nodes (28): 11.1 — 11.1 Reports Catalog (20 Reports), Formulas & Exports, Phase 42: Complete 20-Report Catalog, Offline Gujarati PdfDocument & Exports, Step 247: Build Offline Gujarati PdfDocumentRenderer.kt & ShareIntentHelper.kt, Step 248: Implement Financial Reports (1–5: P&L, Category, Animal, Cash Flow, FY Tax/KCC), Step 249: Implement Ops & Health Reports (6–10), Step 250: Implement Advanced Reports (11–16), Step 251: Implement Log & Passport Reports (17–20), Step 252: Build ReportsCatalogScreen.kt & ReportViewerScreen.kt (+20 more)

### Community 11 - "Phase 43: Complete 18 Universal Settings"
Cohesion: 0.16
Nodes (23): 12.5 — 12.5 18 Universal Settings Categories, Phase 43: Complete 18 Universal Settings Categories, Data Health & Help Center, Step 210: Build MockDataGeneratorScreen.kt (5 Sections + 8 Scenarios + "DELETE" Fresh Start), Step 257: Build Category 17 (Developer Options & Mock Data Generator — src/debug/ / staging Only), Step 258: Build Category 18 (About, Changelog, Trilingual Offline Help & DPDP Center), Setting 1: Account & Auth / PIN, Setting 2: Language (gu/hi/en) & Regional, Setting 3: Theme (Sunlight / Night / Auto) (+15 more)

### Community 12 - "Phase 39: Zero-Cost Gemini AI Core"
Cohesion: 0.19
Nodes (20): 8.1 — 8.1 Free-Tier Reality & Quota Guardrails, 8.2 — 8.2 4-Tier Priority Queue & Fair-Share Scheduler, 8.3 — 8.3 Context Pre-Processing (97% Token Reduction) & RAG, 8.4 — 8.4 Native Multilingual, Privacy Anonymization & Medical Liability, Phase 39: Zero-Cost Gemini AI Core, 4-Tier Queue, 97% Token Crush & Local RAG, Phase 40: Privacy Anonymization, Liability Log, Biometric BYOK, LiteRT-LM Gemma 3 & AI Chat UI, Step 180: Bundle Offline EVP Database (evp_protocols.json) & Clinical Triage UI, Step 229: Implement AiPriorityQueue.kt (T1 20% Headroom + Fair-Share Scheduler) (+12 more)

## Knowledge Gaps
- **7 isolated node(s):** `conflict-matrix — Source Coverage & Conflict Resolution Matrix`, `roadmap — Dairy Sathi — Native Android Implementation Roadmap (50 Phases / 300 Steps)`, `synthesis-plan — Dairy Sathi — Master PRD & Technical Specification Synthesis Plan`, `Worker AutoBackupWorker`, `Worker ByosMediaWorker` (+2 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 9 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Phase 38: Nightly & Periodic Android WorkManager Suite` connect `Phase 38: Nightly` to `Spec 3.4: Module & Infrastructure Tables`, `Phase 25: Animal Master`, `Phase 16: Media Pipeline`, `Phase 46: R8 Shrinking`, `Phase 14: Kotlin Sealed-Class State Machines`, `Phase 43: Complete 18 Universal Settings`, `Phase 39: Zero-Cost Gemini AI Core`?**
  _High betweenness centrality (0.006) - this node is a cross-community bridge._
- **What connects `conflict-matrix — Source Coverage & Conflict Resolution Matrix`, `roadmap — Dairy Sathi — Native Android Implementation Roadmap (50 Phases / 300 Steps)`, `synthesis-plan — Dairy Sathi — Master PRD & Technical Specification Synthesis Plan` to the rest of the system?**
  _7 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Spec 3.4: Module & Infrastructure Tables` be split into smaller, more focused modules?**
  _Cohesion score 0.05987703822507351 - nodes in this community are weakly interconnected._
- **Why does `Phase 43: Complete 18 Universal Settings Categories, Data Health & Help Center` connect `Phase 43: Complete 18 Universal Settings` to `Spec 3.4: Module & Infrastructure Tables`, `Phase 46: R8 Shrinking`, `Phase 38: Nightly`, `Phase 14: Kotlin Sealed-Class State Machines`, `Spec 6.2: Canonical 23-Alert Taxonomy`, `Phase 11: UserPreferencesStore`, `Phase 39: Zero-Cost Gemini AI Core`?**
  _High betweenness centrality (0.005) - this node is a cross-community bridge._
- **Should `Phase 25: Animal Master` be split into smaller, more focused modules?**
  _Cohesion score 0.05966724039013196 - nodes in this community are weakly interconnected._
- **Why does `Step 085: Implement SyncEnqueueHelper.kt & BaseOfflineWriter.kt` connect `Spec 3.4: Module & Infrastructure Tables` to `Phase 11: UserPreferencesStore`, `Phase 25: Animal Master`, `Phase 16: Media Pipeline`?**
  _High betweenness centrality (0.004) - this node is a cross-community bridge._
- **Should `Phase 16: Media Pipeline` be split into smaller, more focused modules?**
  _Cohesion score 0.06806526806526807 - nodes in this community are weakly interconnected._