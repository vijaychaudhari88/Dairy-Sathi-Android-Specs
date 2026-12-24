**User**: Given response in app technical specification document format.

You are an expert technical architect. I am building "Dairy Sathi" (ડેરી સાથી), an offline-first Progressive Web App for rural Gujarati dairy farmers.

Two technical specification documents are attached to this conversation. Read both attached technical specification documents completely and understand every section, subsection, data model, business rule, module specification, and architecture decision fully before doing anything else.

---

YOUR TASK:

Generate a complete, detailed implementation plan with exactly 60 phases, each phase organized into one or more groups of closely related steps, totaling exactly 500 steps across the entire plan.

---

BEFORE GENERATING THE PLAN:

Think step by step. Do the following in order:

1. Read and fully understand both attached technical specification documents.
2. Identify all major modules, minor modules, features, and systems described across both documents.
3. Sort out the complete dependency tree for all steps — no step should depend on something not yet built.
4. Within each phase, cluster closely related steps into logical groups (for example: schema definition, UI screens, business logic, data layer, validation) so each group represents one coherent unit of work inside that phase.
5. Organize all 60 phases, and all groups within each phase, in dependency-resolved order.
6. Present your proposed phase list, the group structure within each phase, and dependency tree summary to me.
7. Wait for me to type "continue" before writing the full 500-step plan.

---

IMPLEMENTATION STEP FORMAT:

Every single step must follow this exact format:

Step No Group No: Group Title Phase No: Phase Title Step No: Step Title Description: Short, compact description of exactly what to build and how it should behave. Reference: Full name of every relevant section, subsection, module specification, data model, business rule, or architecture detail from the attached technical specification documents that this step is based on. Dependency: Full name of every previous step that must be completed before this step can begin.

---

STRICT RULES FOR THE PLAN:

1. No code, code examples, code snippets, or pseudocode anywhere in the plan.
2. No testing phases, test suites, or quality assurance steps.
3. No deployment, CI/CD, hosting configuration, or production launch steps.
4. Every step must reference specific sections and subsections from the attached technical specification documents by their full names — never abbreviate or shorten reference names.
5. Every dependency must be written as the full step title — never use step numbers alone.
6. Every step must be actionable and specific enough for an AI coding tool to implement without ambiguity.
7. No step should depend on a step that appears later in the plan.
8. Steps within the same phase may depend on earlier steps in the same phase.
9. Steps within the same group must be ordered so each step only depends on earlier steps within the same group, the same phase, or an earlier phase.
10. Every group must contain at least two closely related steps; do not create single-step groups.
11. The plan must cover every module, feature, service, screen, component, and system described across both attached technical specification documents.
12. Each description must be compact but complete — one to four sentences maximum.

---

PLAN SCOPE — MUST INCLUDE BUT NOT LIMITED TO:

- Project initialization and folder architecture
- PWA manifest and service worker configuration
- Design token and theme system
- IndexedDB schema definition and migration engine
- Offline sync queue and background sync
- Application shell, routing, and navigation
- Authentication, PIN lock, and user roles
- Multilingual engine and all language translation files
- Voice input system
- Reusable UI component library
- Form validation system
- Animal Master module — all screens and data layer
- Herd grouping module
- Milk recording module — all screens and data layer
- Health event logging module — all screens and data layer
- Vaccination scheduler
- Breeding and reproduction module — all screens and data layer
- Pregnancy and calving management
- Financial management module — all screens and data layer
- Feed and nutrition module — all screens and data layer
- Receipt capture and OCR pipeline
- Gemini AI context assembly and retrieval augmented generation
- AI query interface and response rendering
- AI fair-share throttling and priority queue
- Notification and alert system
- Dashboard and all home screen widgets
- All report pages and data visualizations
- Firebase sync write engine
- Firebase sync read and pull engine
- Conflict resolution system
- Data export and backup
- All settings pages and configuration screens

---

THIS PLAN IS FOR AI STUDIO VIBE CODING:

Each step will be given one at a time to an AI coding assistant in AI Studio. The AI will read both attached technical specification documents and implement exactly what the step describes. Therefore every step must be self-contained, precisely scoped, and unambiguous. The Group field tells the AI which cluster of related work this step belongs to. The Reference field is how the AI knows which part of the technical specification documents to read. The Dependency field is how the AI knows what already exists before it begins.

---

BEGIN NOW:

Read both attached technical specification documents fully, analyze all content, resolve the full dependency tree, propose your 60-phase and group structure, and wait for my "continue" before writing all 500 steps.

**Gemini**: I have successfully parsed, analyzed, and synthesized the attached comprehensive handoff documents (ranging through V11.4.6 Standalone Edition) for "Dairy Sathi" (ડેરી સાથી).

I have mapped the strict "Field-First" offline architecture, the multi-layered IndexedDB structure, the exact validation matrix rules (Categories A-F), the single-user multi-device Firebase sync mechanics with dual-timestamp LWW conflict resolution, the AI RAG integration strategy, the localization system, and all domain modules (Animal, Milk, Breeding, Health, Finance, Feed).

Below is the proposed 60-phase implementation plan, strictly organized into groups within each phase, alongside the global dependency tree summary.

---

### PROPOSED 60-PHASE IMPLEMENTATION PLAN & GROUP STRUCTURE

**PART 1: FOUNDATION, THEME & SYSTEM SHELL**

- **Phase 01: Project Initialization & Build Configuration**
  - Group 1: Workspace & SPA Engine Setup
  - Group 2: Environment Configuration & Globals
- **Phase 02: Design Token & Theming System**
  - Group 1: Sunlight & Night Vision Palettes
  - Group 2: Typography & Field-First Spacing Tokens
- **Phase 03: Internationalization (i18n) Engine & Dictionaries**
  - Group 1: i18n Core Initialization
  - Group 2: Multilingual Translation Dictionaries
- **Phase 04: Base UI Component Library**
  - Group 1: Standard Touch-Target Elements (60dp)
  - Group 2: Inputs, Toggles & Core Form Elements
- **Phase 05: Advanced UI Component Library**
  - Group 1: Modals, Bottom Sheets & Overlays
  - Group 2: Feedback Components (Toasts & Loaders)

**PART 2: DATA LAYER & OFFLINE CORE ARCHITECTURE**

- **Phase 06: IndexedDB Core Initialization & Architecture**
  - Group 1: Dexie.js Wrapper Setup
  - Group 2: Core Table Registration & Compound Indexes
- **Phase 07: Animal & Master Data Schema Definition**
  - Group 1: Biological Profile Schema
  - Group 2: Grouping & Archive Schemas
- **Phase 08: Operations Data Schema Definition**
  - Group 1: Breeding & Health Event Schemas
  - Group 2: Milk Production & Finance Schemas
- **Phase 09: System, AI & Sync Data Schema Definition**
  - Group 1: Notification & AI Prompt Caches
  - Group 2: Sync Queue & Offline Mutation Logs
- **Phase 10: Database Migration Engine & Fallback Logic**
  - Group 1: Version Control & Rollback Engine
  - Group 2: Schema Hydration Scripts

**PART 3: APPLICATION SHELL & SECURITY**

- **Phase 11: Routing Architecture & Navigation State**
  - Group 1: Main Application Router
  - Group 2: Route Guards & Deep Linking
- **Phase 12: Authentication State & Flow**
  - Group 1: Firebase Auth Integrations (OTP/OAuth)
  - Group 2: Auth Context & Session Management
- **Phase 13: PIN Lock & Local Security Roles**
  - Group 1: Device-Level PIN Enforcement
  - Group 2: Application Idle & Lock States
- **Phase 14: Application Header & Bottom Navigation**
  - Group 1: Sticky Top App Bar
  - Group 2: 5-Tab Bottom Navigation Bar
- **Phase 15: Context-Aware Floating Action Button (FAB) & Menus**
  - Group 1: FAB State Machine & UI
  - Group 2: Hamburger Drawer Navigation

**PART 4: CROSS-CUTTING UTILITIES & ENGINES**

- **Phase 16: Form Validation System & Business Rules**
  - Group 1: Zod Schema Registry (Categories A-F)
  - Group 2: React Hook Form Bindings
- **Phase 17: Voice Input System & Transliteration**
  - Group 1: Web Speech API Integrations
  - Group 2: Cross-Script Transliteration Hooks
- **Phase 18: File Storage System & Image Compression**
  - Group 1: Local Image Caching Engine
  - Group 2: Client-Side Compression Utilities
- **Phase 19: Universal Search Engine**
  - Group 1: MiniSearch Index Builder
  - Group 2: Global Search Overlay UI
- **Phase 20: Notification & Alerting Engine Base**
  - Group 1: Alert Calculation Daemons
  - Group 2: Universal Dismissibility Logic

**PART 5: ANIMAL MASTER MODULE**

- **Phase 21: Add Animal Form & Quick Entry Mode**
  - Group 1: Required Identity Fields & Logic
  - Group 2: Form Submission & State
- **Phase 22: Add Animal Detailed Entry Mode & AI Naming**
  - Group 1: Lactation & Background Fields
  - Group 2: AI Name Suggestion Bank Integration
- **Phase 23: Animal Master List & Filtering System**
  - Group 1: Virtualized List Architecture
  - Group 2: Herd Filtering & Sort Chips
- **Phase 24: Individual Animal Profile Shell & Data Bindings**
  - Group 1: Profile Header & Core Stats
  - Group 2: History Timelines (Health/Breeding)
- **Phase 25: Animal Status Management & Custom Groups**
  - Group 1: Archive, Sell, and Death Handlers
  - Group 2: Custom Herd Subdivision Logic

**PART 6: BREEDING & REPRODUCTION MODULE**

- **Phase 26: Heat Observation & Tracking Engine**
  - Group 1: Heat Input Forms & Intensity Logging
  - Group 2: Next Cycle Prediction Algorithms
- **Phase 27: Artificial Insemination (AI) Record System**
  - Group 1: AI Entry & Backward Heat Linking
  - Group 2: Overdue Status Automations
- **Phase 28: Pregnancy Diagnosis (PD) System**
  - Group 1: PD Validation Scenarios
  - Group 2: Gestation Timeline Updaters
- **Phase 29: Calving Management & Auto-Calf Creation**
  - Group 1: Calving Event Form
  - Group 2: Automated Heifer/Calf Generation
- **Phase 30: Lactation Lifecycle & Barren Management**
  - Group 1: Dry Period Alert State Machine
  - Group 2: Barren Flagging & Archive Cascades

**PART 7: HEALTH, WELLNESS & NUTRITION MODULE**

- **Phase 31: Vaccination Scheduling & Batch System**
  - Group 1: Batch Administration UI
  - Group 2: Recurring Schedule Automations
- **Phase 32: Deworming Protocol & Age-Based Logic**
  - Group 1: Deworming Data Entry
  - Group 2: Milk Withdrawal Lockouts
- **Phase 33: Dehorning Register**
  - Group 1: Calf-Specific Dehorning Rules
  - Group 2: Recovery & Observation Logs
- **Phase 34: General Health Treatment & Diagnostics**
  - Group 1: Disease & Symptom Matrix
  - Group 2: Health Score Calculators
- **Phase 35: Ethno-Veterinary Practices (EVP) Local Cache**
  - Group 1: EVP Local Database Hydration
  - Group 2: EVP Context Renderers
- **Phase 36: Feed & Nutrition Logging System**
  - Group 1: Daily Feed Ration Logs
  - Group 2: Concentrate vs. Fodder Classifications

**PART 8: MILK PRODUCTION MODULE**

- **Phase 37: Farm-Level Bi-Monthly Milk Recording**
  - Group 1: Bi-Monthly Period Selection
  - Group 2: Aggregate Entry Forms
- **Phase 38: Sold-First Milk Allocation & Calculators**
  - Group 1: Sold-First Arithmetic Logic
  - Group 2: Waste & Home Consumption Adjustments
- **Phase 39: Individual Animal Milk Tracking**
  - Group 1: Animal-Specific Yield Entry
  - Group 2: Farm vs. Individual Data Reconciliation
- **Phase 40: Milk Receipt Extraction (OCR & SMS)**
  - Group 1: Hardware Camera & Layout Guides
  - Group 2: Gemini OCR Pipeline & SMS Parsing

**PART 9: FINANCIAL MODULE**

- **Phase 41: Expense Logging & Categorization**
  - Group 1: Financial Hierarchy Selector
  - Group 2: Expense Event Triggers
- **Phase 42: Income Logging & Ledger Views**
  - Group 1: Revenue Registration Logic
  - Group 2: General Ledger List View
- **Phase 43: Debt/Loan Tracking**
  - Group 1: Loan Principal & Interest Records
  - Group 2: Installment Payment Automations
- **Phase 44: Financial Anonymization & Security**
  - Group 1: Currency Display Masks
  - Group 2: Analytics Privacy Shields

**PART 10: ARTIFICIAL INTELLIGENCE SUBSYSTEM**

- **Phase 45: Gemini API Integration Base & Auth**
  - Group 1: HTTP Client & Header Mgmt
  - Group 2: Error Boundaries & Retries
- **Phase 46: AI Fair-Share Throttling & Priority Queue**
  - Group 1: Token Usage Trackers
  - Group 2: Local Queuing & Backoff Logic
- **Phase 47: Context Assembly & RAG Pipeline**
  - Group 1: Local IndexedDB Scrapers
  - Group 2: Prompt Context Ingestion
- **Phase 48: AI Chat Interface & Message Rendering**
  - Group 1: Chat UI Shell & Bubbles
  - Group 2: Actionable Suggestion Chips
- **Phase 49: Voice-to-AI Processing & Audio Feedback**
  - Group 1: Voice Payload Handlers
  - Group 2: "Honest UX" Connection Toggles

**PART 11: CLOUD SYNC & DATA INTEGRITY**

- **Phase 50: Sync Queue Manager & Background Interceptor**
  - Group 1: Local Mutation Observers
  - Group 2: Foreground/Background State Detectors
- **Phase 51: Firebase Upstream Write Engine (Push)**
  - Group 1: Firestore Batch Builders
  - Group 2: Dual-Timestamp Injectors
- **Phase 52: Firebase Downstream Read/Pull Engine**
  - Group 1: Delta Query Fetchers
  - Group 2: Local State Rehydration
- **Phase 53: Device-Aware LWW Conflict Resolution**
  - Group 1: Collision Detection Math
  - Group 2: Server Normalized Timestamp Ranks
- **Phase 54: Manual Review Queue & Conflict UI**
  - Group 1: Orphaned Record Modals
  - Group 2: User-Override Handlers
- **Phase 55: Nightly Background Integrity Audits**
  - Group 1: Orphaned Logic Checkers
  - Group 2: Auto-Correct Event Dispatchers

**PART 12: DASHBOARDS, REPORTS, SETTINGS & PWA**

- **Phase 56: Dashboard Layout & Active Alerts Widget**
  - Group 1: 2x2 Macro Stat Cards
  - Group 2: Critical Alerts Carousel
- **Phase 57: Data Visualizations & Reporting**
  - Group 1: Lactation Curve Renderers
  - Group 2: Profit/Loss Ledger Charts
- **Phase 58: Data Export (PDF/JSON) & Backup Archiving**
  - Group 1: JSON Blob Generators
  - Group 2: PDF Document Compilation
- **Phase 59: Settings UI, User Preferences & Audits**
  - Group 1: General Preferences UI
  - Group 2: Storage & Sync Diagnostics
- **Phase 60: PWA Manifest, Service Worker & Offline Fallbacks**
  - Group 1: Workbox Configurations
  - Group 2: Manifest & App Install Prompts

---

### GLOBAL DEPENDENCY TREE SUMMARY

1. **Phases 1-5 (Foundation)** act as the absolute root. No UI or Data layers can be built without the Vite environment, Tailwind theme tokens, i18n hooks, and primitive UI components.
2. **Phases 6-10 (Data Layer)** depend entirely on the Foundation. IndexedDB architecture must be stable before any domain logic is written.
3. **Phases 11-15 (App Shell)** depend on Foundation and Data Layer. Routes and Auth require the UI components and the local settings store.
4. **Phases 16-20 (Utilities)** depend on Foundation. Validation, Search, and Voice act as middleware for the Domain modules.
5. **Phases 21-25 (Animal Master)** depend on *all* prior phases. This is the central biological registry. Every other module requires the `animal_id` generated here.
6. **Phases 26-44 (Domain Modules: Breeding, Health, Milk, Finance)** all sit parallel to each other, but **all strictly depend on Animal Master**. Finance also sits slightly downstream of Milk/Breeding/Health to auto-capture event costs.
7. **Phases 45-49 (AI Subsystem)** depend on Foundation, Data Layer, and Domain Modules. The AI needs the local database populated to assemble RAG context.
8. **Phases 50-55 (Sync Engine)** depend on Data Layer, App Shell, and Auth. Firebase cannot sync without user contexts and the populated IndexedDB schemas.
9. **Phases 56-60 (Presentation & PWA Lifecycle)** are the terminal nodes. Dashboards, Exports, and Workbox rely on all features, UI, and data engines being fully built.

---

I am ready. Please type "**continue**" and I will output the exact 500 actionable AI Studio Vibe Coding steps, carefully mapped to the group structures above and adhering strictly to your formatting and dependency rules.