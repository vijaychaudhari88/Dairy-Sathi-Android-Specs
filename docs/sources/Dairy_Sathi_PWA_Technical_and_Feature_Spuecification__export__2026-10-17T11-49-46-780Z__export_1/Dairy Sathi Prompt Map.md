### Dairy Sathi Prompt Map

The final total needed prompts for developing the complete **Dairy Sathi Progressive Web Application** via the Google AI Studio vibe coding tool is **120 Modular Prompts**.

This structure maps 2 prompts per Phase across the 60 implementation phases (covering 120 logical feature groups and 500 total micro-steps). By capping each prompt to roughly 4 micro-steps, the instructions stay well within the AI Studio token output budget, preventing code truncation, skipped logic, or hallucinated dependencies.

Below is the complete **Prompt Map** mapping out what every individual prompt covers across the 5 major architectural tiers and 60 phases.

---

# **DAIRY SATHI PWA: 120-PROMPT MASTER MAP**

### **TIER 1: Foundation, Theme & System Shell (Prompts 1 – 24)**

*Architecture, styling, global routing, local database, and offline configurations.*

#### **Phase 1: Project Initialization & Build Configuration**

- **Prompt 1 (Group 1): Workspace Scaffolding & Environment Setup**
  - Initialize React 18 / Vite SPA workspace, configure folder structure (`/components`, `/modules`, `/db`, `/services`), set `.env.local` variables for Firebase and Gemini API keys.
- **Prompt 2 (Group 2): Styling Engine & Design Token Integration**
  - Configure Tailwind CSS v4.0, define custom color design tokens for **Sunlight Mode** (high contrast outdoor) and **Night Vision Mode** (red monochrome).

#### **Phase 2: Progressive Web App Engine**

- **Prompt 3 (Group 3): Web Manifest & Hybrid Installation Handlers**
  - Build `manifest.json` (standalone mode, green/cow branding), implement custom `usePwaInstall` hook to intercept `beforeinstallprompt` for engagement-based installation modals.
- **Prompt 4 (Group 4): Service Worker & Workbox Lifecycle**
  - Configure `vite-plugin-pwa` with Workbox 7.0 for offline precaching of static assets and Stale-While-Revalidate runtime route caching with update notification banners.

#### **Phase 3: Database Foundation (IndexedDB Layer)**

- **Prompt 5 (Group 5): Dexie.js Initialization & Schema v3.2.0 Mapping**
  - Initialize Dexie.js 4.4 instance (`dairy_sathi_db`), define all 20 core tables (animals, heat, AI, calving, milk, finance, alerts, etc.) for local-first authority.
- **Prompt 6 (Group 6): Compound Indexing & Query Optimization Logic**
  - Configure 12 performance-critical compound indexes (e.g., `[farmer_id+status+user_recorded_at]`, `[farmer_id+milk_withdrawal_until]`) for sub-50ms offline queries.

#### **Phase 4: Design System & Field-First UI Components**

- **Prompt 7 (Group 7): Core Typographic & Layout Primitives**
  - Set up typography scale (Inter, Roboto Mono, Noto Sans Gujarati), implement vertical line-height offsets for native Gujarati diacritics, and create layout primitives.
- **Prompt 8 (Group 8): High-Contrast & Night Vision Themes**
  - Build theme switching context manager supporting Sunlight Mode (WCAG 2.1 AAA contrast ratio >7:1) and Night Vision Mode (#000000 backdrop with low-frequency red).

#### **Phase 5: Advanced UI & Form Infrastructure**

- **Prompt 9 (Group 9): Context-Aware Floating Action Button (FAB)**
  - Build the persistent radial FAB component with screen-sensitive quick actions (e.g., "Record Milk", "Log Heat") and long-press global overrides.
- **Prompt 10 (Group 10): Form Validation Engine & Input Components**
  - Implement React Hook Form + Zod validation wrapper, build reusable touch-friendly input components enforcing the strict **60dp minimum touch-bound** target size.

#### **Phase 6: Globalization & Localization System**

- **Prompt 11 (Group 11): i18n Context Provider & Translators**
  - Set up `react-i18next` framework with dynamic language switching, fallback handlers, and number/currency formatters (Indian numbering system: Lakhs/Crores, ₹).
- **Prompt 12 (Group 12): Gujarati & Hindi Native String Dictionaries**
  - Compile complete Gujarati (`gu-IN`) and Hindi (`hi-IN`) dictionary files using natural regional agricultural terms (e.g., "દૂધ", "વેતરમાં", "ગાભણ") avoiding literal translations.

#### **Phase 7: Cloud Firebase Initialization**

- **Prompt 13 (Group 13): Firebase SDK App Configurations**
  - Initialize Firebase SDK (Auth, Firestore, Storage) configured strictly for the zero-cost Firebase Spark Free Tier limit.
- **Prompt 14 (Group 14): Firestore & Cloud Storage Bindings**
  - Define Firestore security rules isolated by `farmer_id`, set up Storage bucket rules with local image compression wrappers before upload.

#### **Phase 8: Identity & Access Management**

- **Prompt 15 (Group 15): Single-User Multi-Device Auth States**
  - Implement auth providers (Firebase Phone OTP, Email, Google Sign-In, Continue Offline), managing single-user multi-device session states.
- **Prompt 16 (Group 16): PIN Lock & Offline Session Persistence**
  - Build offline PIN lock security overlay, local session persistence in DataStore/localStorage, and trusted device registration manager.

#### **Phase 9: Background Sync & Queue Management**

- **Prompt 17 (Group 17): Asynchronous Background Sync Queues**
  - Create local `sync_queue` table in Dexie.js to capture offline mutations (inserts, updates, deletes) with priority tagging.
- **Prompt 18 (Group 18): LWW (Last-Write-Wins) Conflict Strategies**
  - Implement dual-timestamp architecture (`user_recorded_at` vs `server_normalized_at`) and device-aware Last-Write-Wins conflict resolution algorithm.

#### **Phase 10: App Shell & Routing Core**

- **Prompt 19 (Group 19): Global Router & Protected Route Guards**
  - Configure React Router 6 with protected authentication guards, route-based code splitting, and smooth page transitions.
- **Prompt 20 (Group 20): Bottom Navigation & Hamburger Drawer Layout**
  - Build global top header with sync status indicator, bottom 5-tab bar (Home, Animals, Events, Finance, AI), and hamburger drawer menu.

#### **Phase 11: Core Utilities & Hardware APIs**

- **Prompt 21 (Group 21): Media Capture & Image Compression Pipeline**
  - Build client-side image compression utility using HTML5 Canvas/WebP, compressing raw camera photos by 95% (<200KB) before saving or uploading.
- **Prompt 22 (Group 22): Geolocation & Local Storage Handlers**
  - Create device hardware utilities for network status monitoring (`navigator.onLine`), battery status, and local file storage management.

#### **Phase 12: Search Engine & Transliteration**

- **Prompt 23 (Group 23): MiniSearch In-Memory Engine Setup**
  - Integrate MiniSearch full-text search engine operating in-memory on IndexedDB records for sub-50ms offline queries.
- **Prompt 24 (Group 24): Cross-Script Phonetic Search Processors**
  - Implement phonetic search matching engine allowing Latin keyboard queries (e.g., "Ganga") to match native Gujarati records (e.g., "ગંગા").

---

### **TIER 2: Core Entity & Biological Modules (Prompts 25 – 48)**

*Animal master, breeding cycles, calving, dry period, health, and preventive care.*

#### **Phase 13: Animal Master Module - Schema & State**

- **Prompt 25 (Group 25): Animal Entity Models & Zod Schemas**
  - Define core `animals` table entity schemas, validation rules, and TypeScript interfaces including auto-computed summary fields.
- **Prompt 26 (Group 26): Classification & Identifiers Systems**
  - Implement species (Cow/Buffalo), gender, breed, and age group auto-classification logic (Calf 0-6m, Weaner 7-12m, Heifer 13m+, Adult).

#### **Phase 14: Animal Master - Creation & Editing**

- **Prompt 27 (Group 27): Quick Entry vs Detailed Form Logic**
  - Build the 9-section Add Animal form featuring a 3-field "Quick Entry" mode and "Detailed Entry" mode with optional field grace periods.
- **Prompt 28 (Group 28): Purchased Animal Grace Period Handling**
  - Implement purchased animal fast-track onboarding with a 7-day grace period for incomplete historical records without blocking operational logging.

#### **Phase 15: Animal Profile & Timeline Engine**

- **Prompt 29 (Group 29): Individual Animal Profile Screen**
  - Build Screen 3 (Individual Animal Profile) featuring the 7 expandable card stacks, KPI summary, and dynamic 0-100 Health Score gauge.
- **Prompt 30 (Group 30): Activity Timeline Aggregator**
  - Build Screen 4 (Show All Activities) rendering a unified, reverse-chronological timeline of breeding, health, production, and financial logs per animal.

#### **Phase 16: Herd Organization & List Views**

- **Prompt 31 (Group 31): Animal List View & Virtual Scrolling**
  - Build Screen 2 (Animal List Screen) implementing virtualized scrolling (`react-window`) maintaining 60fps for 1,000+ cattle records.
- **Prompt 32 (Group 32): Custom Herd Groups & Tag Management**
  - Implement custom herd grouping (e.g., "Shed A", "North Pasture"), quick-triage horizontal tabs, and tag-based filtering.

#### **Phase 17: Animal Status Operations**

- **Prompt 33 (Group 33): Sold, Deceased & Transferred Transitions**
  - Implement status transition workflows (Active, Sold, Deceased, Lost) with mandatory reason logging and automatic archive table moves.
- **Prompt 34 (Group 34): Grandfathered Records Data Entry**
  - Create "Grandfathered Record" flag (`is_grandfathered: true`) handling legacy cattle onboarded without full historical precursor data.

#### **Phase 18: Validation Rules - Biological Hard Blocks**

- **Prompt 35 (Group 35): Category A & B (Biological/Sequential) Rules**
  - Implement Category A hard blocks (e.g., males cannot milk/breed) and Category B chronological validation ($\\text{DOB} \\le \\text{Heat} \\le \\text{AI} \\le \\text{PD} \\le \\text{Calving}$).
- **Prompt 36 (Group 36): Category E (Duplicate Prevention) Rules**
  - Implement Category E duplicate detection algorithms flagging ear-tag collisions or identical events recorded within 24 hours.

#### **Phase 19: Breeding System - Base Records**

- **Prompt 37 (Group 37): Heat Cycle Logging & Prediction Engine**
  - Build Screen 11 (Heat List View) and the heat entry form; implement weighted moving average cycle predictor (21-day cow, 22-day buffalo).
- **Prompt 38 (Group 38): Artificial Insemination (AI) Form Logic**
  - Build Screen 12 (AI List View) and entry form; implement AM-PM timing rule recommendations and 36-hour double-dose insemination merger logic.

#### **Phase 20: Breeding System - Advanced Tracking**

- **Prompt 39 (Group 39): Pregnancy Diagnosis (PD) Calculations**
  - Build Screen 14 (Pregnancy List) and PD form; calculate Expected Calving Date (AI + 280d cow / 310d buffalo) and handle inconclusive re-test timers.
- **Prompt 40 (Group 40): AI-to-Heat Backward Linking Logic**
  - Implement "Gap-Filling Interceptor" that auto-generates a hidden precursor heat record timed 12 hours prior when an AI is logged directly.

#### **Phase 21: Calving & Neonatal Module**

- **Prompt 41 (Group 41): Calving Record Form & Auto-Updates**
  - Build Screen 13 (Calving List) and parturition form (delivery ease, twins, placenta release watch, colostrum rating).
- **Prompt 42 (Group 42): Calf Entity Auto-Generation Rules**
  - Implement atomic post-calving cascade: increment lactation count, reset DIM to 0, update mother state, and auto-create new calf record in database.

#### **Phase 22: Lactation & Production States**

- **Prompt 43 (Group 43): Lactation Stage Auto-Transitions**
  - Build production stage auto-updater managing transitions ("Recently Calved" for 7 days, "Milking", "Dry", "Heifer Gate" upgrade to adult).
- **Prompt 44 (Group 44): Lactation-Based Age Estimation Checks**
  - Create biological age-vs-lactation sanity checks, flagging mismatches for manual review during data entry.

#### **Phase 23: Dry Period Alert System**

- **Prompt 45 (Group 45): 3-Phase Dry Period Lifecycle Handlers**
  - Implement automated dry period calculator ($\\text{Calving} - 75\\text{d}$ cow / $90\\text{d}$ buffalo) and 3-phase alert lifecycle (Phase 1 Prep, Phase 2 Active, Phase 3 Dry).
- **Prompt 46 (Group 46): Dry Confirmed Validation & UI Blocks**
  - Implement dismissal-aware alert behavior, early-drying manual override justification forms, and the **Hard Milk Lock** preventing milk logging for dry cows.

#### **Phase 24: Voice-First Input Integration**

- **Prompt 47 (Group 47): Edge ML Speech Recognition Triggers**
  - Integrate Web Speech API / SpeechRecognizer supporting Gujarati (`gu-IN`) and Hindi (`hi-IN`) voice inputs for form auto-population.
- **Prompt 48 (Group 48): Voice-to-Text Offline Form Population**
  - Implement "Honest UX" voice controls, disabling mic buttons with clear tooltips when offline and providing text verification confirmation sheets.

---

### **TIER 3: Healthcare, Operations & Production (Prompts 49 – 72)**

*Health, vaccinations, withdrawal safety, milk production, and financial ledgers.*

#### **Phase 25: Health & Veterinary Module Base**

- **Prompt 49 (Group 49): Health Registry Schema & Form Validation**
  - Define `health_episodes` (parent case) and `treatment_records` (child daily intervention) relational tables and validation models.
- **Prompt 50 (Group 50): Medical Treatment Logging System**
  - Build health treatment form (diagnosis, severity index, doctor name, medication, dosage, cost, notes) with emergency veterinary escalation popups.

#### **Phase 26: Preventive Health Systems**

- **Prompt 51 (Group 51): Vaccination Scheduling & Batch Forms**
  - Build vaccination tracking forms (FMD, Brucellosis, HS, BQ, Theileriosis), batch vaccination tools, and booster interval auto-calculators.
- **Prompt 52 (Group 52): Deworming & Dehorning Protocols**
  - Implement age-gated calf deworming schedule (7-dose 15-day interval sequence) and welfare dehorning alerts restricted strictly to female cow calves.

#### **Phase 27: Compliance & Score Engines**

- **Prompt 53 (Group 53): Milk Withdrawal Period Enforcement**
  - Implement chemical withdrawal safety locks: compute `milk_safe_date`, render non-dismissible warning banners, and enforce "Discarded/Spoiled" flags on milk logs.
- **Prompt 54 (Group 54): Automated Health Score Compilation**
  - Build clinical wellness scoring algorithm (0-100 index) combining vaccination compliance, deworming, active disease penalties, and recovery speed.

#### **Phase 28: Ethno-Veterinary Practices (EVP)**

- **Prompt 55 (Group 55): Local EVP Data Structures & Disclaimers**
  - Bundle static, read-only ICAR-validated Ethno-Veterinary herbal remedies dataset (`evp_protocols_master`) with non-prescription liability wrappers.
- **Prompt 56 (Group 56): EVP Offline Knowledge Retrieval**
  - Build the left-blue-bordered RAG Protocol Card UI (ingredients checklist, prep steps, application, red escalation warning box) with 1-tap form auto-fill.

#### **Phase 29: Milk Production Module - Base Engine**

- **Prompt 57 (Group 57): Milk Allocation Schema & Sessions Log**
  - Implement operational-financial decoupling architecture, storing physical milk metrics in `production_records` separate from financial transactions.
- **Prompt 58 (Group 58): Sold-First Volume Reverse Calculations**
  - Implement "Sold-First" allocation engine reverse-calculating total biological yield: $\\text{Total} = \\text{Sold} + \\text{Calf} + \\text{Home} + \\text{Waste}$.

#### **Phase 30: Manual Milk Entry System**

- **Prompt 59 (Group 59): Farm-Level Morning/Evening Entry Forms**
  - Build Tier 1 Bi-Monthly Farm Summary Form (15-day cooperative period bracketing, auto-calf consumption calculator, shift home use extrapolator).
- **Prompt 60 (Group 60): Individual Animal Yield Capture UI**
  - Build Tier 2 Individual Animal Milking Grid (optional shift-based batch entry, smart default 7-day average pre-fills, >30% yield drop health warnings).

#### **Phase 31: Advanced Milk Inputs - OCR Pipeline**

- **Prompt 61 (Group 61): Camera Initialization & Receipt Capture**
  - Build camera viewfinder interface with client-side image compression (95% WebP reduction <200KB) for capturing cooperative slip photos.
- **Prompt 62 (Group 62): OCR Processing & UI Hydration**
  - Implement client-side AI OCR slip parsing, extracting dates, quantity, Fat %, SNF %, and rate with visual confidence badges (Green/Yellow/Red).

#### **Phase 32: Advanced Milk Inputs - SMS Pipeline**

- **Prompt 63 (Group 63): Cooperative SMS Parsing Regex Engine**
  - Develop zero-cost client-side Regex parsing utility for regional dairy cooperative SMS messages (Amul, Banas Dairy) to auto-extract shift parameters.
- **Prompt 64 (Group 64): SMS Text Paste Dialog & Field Mapping**
  - Build SMS paste bottom-sheet modal, automatically mapping parsed text values directly into the Bi-Monthly milk form fields.

#### **Phase 33: Financial Ledger - Core Architecture**

- **Prompt 65 (Group 65): Double-Entry Bookkeeping Schema Structure**
  - Define `financial_transactions` table schema supporting Income, Expense, and Credit/Debt ledgers linked to animals and categories.
- **Prompt 66 (Group 66): Master Income & Expense Categorization**
  - Implement master financial category tree (100+ categories specialized for Indian dairy farming) with terminal leaf-node selection logic.

#### **Phase 34: Financial Transaction Forms**

- **Prompt 67 (Group 67): Expense & Revenue UI Interfaces**
  - Build Income and Expense recording forms with image receipt attachment, payment method selectors (Cash/UPI/Bank/Dairy Credit), and auto-ledger linking.
- **Prompt 68 (Group 68): Debt, Loan & Credit Handling**
  - Build Credit/Debt tracking register (Kisan Credit Card / KCC loan tracking, feed store credit, local lender balances) with settlement logging.

#### **Phase 35: Financial Association Logic**

- **Prompt 69 (Group 69): Polymorphic Animal/Batch Linkage**
  - Implement polymorphic linking associating transactions directly to single animals or whole herds for per-head Profit-and-Loss (P&L) analysis.
- **Prompt 70 (Group 70): Financial Data Anonymization Handlers**
  - Build privacy firewall stripping PII, vendor names, and exact timestamps prior to processing financial metrics through AI advice prompts.

#### **Phase 36: Alert & Notification Engine**

- **Prompt 71 (Group 71): 14-Type Universal Alert Generators**
  - Implement deterministic client-side alert generation engine evaluating all 14 alert rule types dynamically on read without database pollution.
- **Prompt 72 (Group 72): Dismissible Alert Archiving System**
  - Build Screen 5 (Show All Alerts) with traffic-light priority badges (Red/Orange/Yellow), universal dismissal modal with reasons, and 1-year archive history.

---

### **TIER 4: Intelligence, Dashboards & Analytics (Prompts 73 – 96)**

*Gemini AI integration, RAG pipeline, AI chat, dashboards, charting, and reports.*

#### **Phase 37: Gemini AI Integration Engine**

- **Prompt 73 (Group 73): Gemini API Middleware & Prompt Structures**
  - Configure Google Generative AI SDK (`gemini-1.5-flash`), building client-side API transport wrappers with network timeout handling.
- **Prompt 74 (Group 74): Request Rate Limiting & Throttling**
  - Build client-side request counter in localStorage tracking daily Gemini API requests against the 1,500 free-tier limit with circuit-breaker blockers.

#### **Phase 38: RAG & Context Assembly Pipeline**

- **Prompt 75 (Group 75): Local IndexedDB Payload Extraction**
  - Build local RAG context extractor summarizing animal profile, breeding status, milk yields, and recent health logs into compressed JSON strings (<300 tokens).
- **Prompt 76 (Group 76): Prompt Injection Protection & Sanitization**
  - Implement input sanitization and prompt template wrapper, appending mandatory veterinary disclaimers and restricting AI from making raw database writes.

#### **Phase 39: AI Interactive Modules**

- **Prompt 77 (Group 77): AI Assistant Chat UI Construction**
  - Build global AI Assistant chat interface (sparkle icon, message bubbles, screen-sensitive pre-loaded suggestion chips, markdown renderer).
- **Prompt 78 (Group 78): Name Suggestions & Translation Triggers**
  - Build AI Animal Name Suggestion utility (culturally relevant Gujarati/Hindi names) with offline 100-name fallback bank.

#### **Phase 40: Proactive AI Operations**

- **Prompt 79 (Group 79): Offline Batch AI Anomaly Detection**
  - Implement 2 AM scheduled background job compiling offline batch data to generate "Quick Insights" prediction cards on the dashboard.
- **Prompt 80 (Group 80): Intelligent Form Field Autosuggestions**
  - Build AI field auto-suggestion overlay predicting financial categories from raw text descriptions (e.g., "Bought 5 bags corn" -> "Feed & Fodder").

#### **Phase 41: Dashboard Compilation - Core Layout**

- **Prompt 81 (Group 81): Herd Summary & Fertility Widgets**
  - Build Screen 1 (Dashboard Layout - 6 Sections) including top header, herd count summary cards, and fertility breakdown widgets.
- **Prompt 82 (Group 82): Active Alert & Quick Stats UI**
  - Build dashboard active alert carousel, recent activity log preview, and quick financial summary cards.

#### **Phase 42: Dashboard Compilation - Advanced**

- **Prompt 83 (Group 83): Dynamic Widget Customization State**
  - Implement drag-and-drop dashboard widget customization, allowing farmers to reorder, hide, or pin preferred summary cards.
- **Prompt 84 (Group 84): Incomplete Records Tracking UI**
  - Build "Data Health Dashboard" widget exposing incomplete quick-entry records requiring optional field completion.

#### **Phase 43: Non-Financial Data Visualization**

- **Prompt 85 (Group 85): Recharts Integration & Chart Formatting**
  - Integrate Recharts visualization library, configuring responsive wrappers, high-contrast sunlight modes, and Gujarati touch tooltips.
- **Prompt 86 (Group 86): Lactation Curves & Health Trend Graphs**
  - Build 305-day hybrid lactation curve graph (mapping actual milk logs alongside Wood's Gamma curve baseline) and herd health trend charts.

#### **Phase 44: Financial Data Visualization**

- **Prompt 87 (Group 87): Profit & Margin Computation Logic**
  - Implement Profitability Per Animal (PPA) engine calculating net revenue, direct feed costs, veterinary expenses, and operating margins.
- **Prompt 88 (Group 88): Revenue Breakdown & COP Charts**
  - Build Income vs Expense bar charts, Cost of Production (COP) breakdown donut charts, and monthly profit trend lines.

#### **Phase 45: Reporting System - Biological**

- **Prompt 89 (Group 89): Breeding Timeline & History Reports**
  - Build Screen 6 (View Complete Breeding History) grouped by lactation cycles with timeline connector graphics and fertility KPIs.
- **Prompt 90 (Group 90): Animal Inventory & Status Summaries**
  - Build Herd Demographics Report, Cattle Register Summary, and Calving Success Ratio analysis tables.

#### **Phase 46: Reporting System - Economics**

- **Prompt 91 (Group 91): P&L Statement Render Engines**
  - Build Profit & Loss (P&L) Statement Report generator supporting monthly, bi-monthly, quarterly, and annual date range filters.
- **Prompt 92 (Group 92): Tax Summary & Expense Aggregations**
  - Build Dairy Cooperative Payment Summary Report and Expense Category Breakdown ledgers.

#### **Phase 47: Document Export Subsystem**

- **Prompt 93 (Group 93): react-pdf Report Assembly Components**
  - Integrate `react-pdf/renderer` for offline client-side PDF document generation formatted for standard printing.
- **Prompt 94 (Group 94): KCC Loan Offline Document Generation**
  - Build Kisan Credit Card (KCC) Loan Application Report exporter compiling certified herd valuation and milk revenue logs into printable PDFs.

#### **Phase 48: Manual Review Queues**

- **Prompt 95 (Group 95): Conflict Resolution UI ("The Courtroom")**
  - Build Conflict Resolution UI ("The Courtroom") modal displaying side-by-side field comparisons for sync collisions bypassing automated LWW logic.
- **Prompt 96 (Group 96): Batch Operation Rollback Interfaces**
  - Build batch action audit queue allowing farmers to review and undo recent bulk vaccination, deworming, or group assignment operations.

---

### **TIER 5: Settings, Synchronization & System Polish (Prompts 97 – 120)**

*Settings, backups, PWA lifecycle, native Appilix wrapping, and production launch.*

#### **Phase 49: Application Settings & Preferences**

- **Prompt 97 (Group 97): Localization & Display Configuration**
  - Build Settings Screen (17 Categories) starting with Category 1 (Farm Profile), Category 2 (User Profile), and Category 3 (Language & Display).
- **Prompt 98 (Group 98): Notification & Default Value Toggles**
  - Build Settings Category 4 (Milk Preferences), Category 7 (Health), Category 8 (Breeding), and Category 9 (Alerts & Notifications).

#### **Phase 50: Security & Privacy Configurations**

- **Prompt 99 (Group 99): Liability Disclaimers & Consent Flows**
  - Build Settings Category 10 (AI Settings), Category 11 (Security & Devices), medical liability disclaimers, and financial anonymization consent toggles.
- **Prompt 100 (Group 100): Audit Logging Interfaces**
  - Build Settings Category 15 (Audit Logs) rendering a local, immutable security log of sensitive actions (deletions, overrides, data resets).

#### **Phase 51: Device Storage & Backup Systems**

- **Prompt 101 (Group 101): 4-Layer Local Backup Architectures**
  - Build 4-layer backup system: Layer 1 (Firebase sync), Layer 2 (Scheduled local Dexie export), Layer 3 (Manual local JSON download), Layer 4 (Google Drive OAuth).
- **Prompt 102 (Group 102): IndexedDB to JSON Export & Restore**
  - Build Settings Category 14 (Backup & Restore) JSON export/import handlers with replace/merge options and pre-restore safety snapshots.

#### **Phase 52: Data Sync Monitoring**

- **Prompt 103 (Group 103): Firebase Quota & Sync Health UI**
  - Build Settings Category 12 (Sync & Storage) rendering real-time sync queue health, pending upload counts, and Firebase quota monitors.
- **Prompt 104 (Group 104): Offline Payload Queue Inspection**
  - Build offline payload inspector allowing technical users to view, pause, or retry pending sync queue items.

#### **Phase 53: User Onboarding Engine**

- **Prompt 105 (Group 105): Welcome Screens & Language Selectors**
  - Build 3-screen initial user onboarding sequence (Language selection, Farm setup, First animal registration) with skip rules.
- **Prompt 106 (Group 106): Initial Farm Setup & Walkthroughs**
  - Build "The First 5 Minutes" interactive spotlight tutorial guiding new farmers through adding their first cow and recording morning milk.

#### **Phase 54: Error States & Fallbacks**

- **Prompt 107 (Group 107): Global Error Boundary Components**
  - Implement React Error Boundaries catching UI crashes gracefully and offering a "Reload App Safely" option without losing local IndexedDB data.
- **Prompt 108 (Group 108): Empty State Illustrations & Prompts**
  - Build contextual empty state cards across all screens with encouraging Gujarati prompts and single-tap action CTAs.

#### **Phase 55: Accessibility Standards Verification**

- **Prompt 109 (Group 109): Touch Target Scalability (60dp logic)**
  - Enforce and audit 60dp touch target bounds across all interactive controls for gloved or dirty hands in field conditions.
- **Prompt 110 (Group 110): Screen Reader Label Validations**
  - Add ARIA accessibility attributes, screen reader labels, and keyboard navigation support across all core modules.

#### **Phase 56: Client-Side Performance Constraints**

- **Prompt 111 (Group 111): Computed Fields Pre-calculation Optimization**
  - Optimize client-side computed fields (DIM, age, total milk, health score), memoizing expensive calculations to maintain <50ms response times.
- **Prompt 112 (Group 112): Virtual List State Memoization**
  - Apply `useMemo`, `useCallback`, and memoized row components across virtualized animal, milk, and financial list views.

#### **Phase 57: App Lifecycle Triggers**

- **Prompt 113 (Group 113): App Foreground/Background Event Hooks**
  - Implement PWA lifecycle listeners (`visibilitychange`, `online`/`offline` events) triggering silent data health scans when the app returns to foreground.
- **Prompt 114 (Group 114): Auto-Archiving Dead Record Routines**
  - Build 2 AM client-side scheduled task moving historical archived records older than 24 months to compressed cold storage.

#### **Phase 58: Notification Interactions**

- **Prompt 115 (Group 115): OS-Level Notification API Handlers**
  - Implement Web Notification API handlers and app icon badge counter sync (reflecting unread high-priority alert counts).
- **Prompt 116 (Group 116): Deep Linking from Alert Taps**
  - Implement deep-linking router handlers opening target forms directly when an alert card or notification is tapped (e.g., tap "PD Due" -> open pre-filled PD form).

#### **Phase 59: Background Integrity Audits**

- **Prompt 117 (Group 117): Nightly Client-Side Validation Scans**
  - Implement 8-category nightly automated client-side data health audit scanning local IndexedDB for corrupted, orphaned, or impossible records.
- **Prompt 118 (Group 118): Data Health Repair Routines**
  - Build automated data repair routines and user alerts flagging incomplete quick-entry records for one-tap correction.

#### **Phase 60: Native Android Wrapper & Launch Readiness**

- **Prompt 119 (Group 119): Appilix Converter Free Tier Configuration**
  - Configure Appilix web-to-native Android wrapper integration (in-app polling strategy for notifications, Android camera/storage permissions).
- **Prompt 120 (Group 120): Final Release Bundle & PWA Deployment**
  - Execute production build optimizations (Vite asset minification, Gzip compression <3.0MB), verify PWA Service Worker precache, and finalize launch sign-off.

---

### **Execution Instructions**

When you are ready to begin generating the code, issue your prompt request using the following format:

> **"**

$$
FEATURE NAME
$$

**:"** *(Followed by the simple instruction and product requirements for the target prompt number from the map above).*

I will then generate the complete, self-contained, and comprehensive prompt payload for your AI coding tool in a single pass!