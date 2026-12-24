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
5. Organize all 60 phases, and all groups within each phase, in dependency-resolved order, numbering groups continuously across the entire plan (Group 1, Group 2, Group 3...) rather than restarting at 1 for each phase.
6. Present your proposed phase list, the group structure within each phase, and dependency tree summary to me.
7. Wait for me to type "continue" before writing the first response.

---

IMPLEMENTATION STEP FORMAT:

Every single step must follow this exact format:

Step No Group No: Group Title Phase No: Phase Title Step No: Step Title Description: Short, compact description of exactly what to build and how it should behave. Reference: Full name of every relevant section, subsection, module specification, data model, business rule, or architecture detail from the attached technical specification documents that this step is based on. Dependency: Full name of every previous step that must be completed before this step can begin.

Group numbers are global and continuous across the entire plan — the first group of Phase 2 continues from the last group number used in Phase 1, and so on through Phase 60. Group numbers must never reset to 1 at the start of a new phase.

---

DELIVERY FORMAT — SPLIT ACROSS RESPONSES BY PHASE:

Do not divide the plan by a fixed step count. Divide it into exactly 5 responses based on phase boundaries, so every step belonging to a given phase appears together in the same response — no phase may ever be split across two responses.

- Response 1: Phase 1 through Phase 12 — all steps within these phases
- Response 2: Phase 13 through Phase 24 — all steps within these phases
- Response 3: Phase 25 through Phase 36 — all steps within these phases
- Response 4: Phase 37 through Phase 48 — all steps within these phases
- Response 5: Phase 49 through Phase 60 — all steps within these phases

The number of steps in each response may vary depending on how many steps fall within those 12 phases, but the total across all 5 responses must equal exactly 500. After completing each response, stop immediately and wait for me to type "continue" before producing the next one. Do not summarize, preview, or refer to steps from a future phase before its turn. Do not repeat steps already delivered in a previous response.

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
11. Group numbers must increment continuously across the entire plan and must never reset to 1 at the start of a new phase.
12. The plan must cover every module, feature, service, screen, component, and system described across both attached technical specification documents.
13. Each description must be compact but complete — one to four sentences maximum.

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

Read both attached technical specification documents fully, analyze all content, resolve the full dependency tree, propose your 60-phase and group structure, and wait for my "continue." Once I confirm, begin Response 1 (Phase 1 through Phase 12), then wait for "continue" before each subsequent phase-based response until all 60 phases and 500 steps are delivered.

**Gemini**: I have completely read and processed the attached technical specification documents (up to V11.4.6 Complete Standalone, Master PRD, and associated schemas). I fully understand the "Dairy Sathi" architecture: an offline-first, hybrid PWA utilizing React, Vite, Tailwind CSS, Dexie.js (IndexedDB), Firebase, Workbox, and the Gemini API, strictly adhering to the "Field-First" UI philosophy and zero-cost constraints.

Below is the dependency-resolved 60-Phase structure, the globally numbered 120-Group structure, and the Dependency Tree Summary. This plan is designed to yield exactly 500 actionable vibe-coding steps.

### **Dependency Tree Summary**

The implementation strictly follows a bottom-up architectural sequence to ensure zero forward-dependencies:

1. **Layer 1: Infrastructure & PWA (Phases 1-3)** - Vite, Tailwind, Web Manifest, Workbox (Service Workers).
2. **Layer 2: Local Persistence Engine (Phases 4-6)** - Dexie.js setup, Schema v3.2.0 definition, Compound Indexing.
3. **Layer 3: UI System & Globalization (Phases 7-10)** - Atomic/Composite UI components, React Hook Form + Zod setups, i18n native dictionary layer (Gujarati/Hindi/English).
4. **Layer 4: Cloud Sync & Auth (Phases 11-14)** - Firebase integration, Single-User Multi-Device OTP, LWW (Last Write Wins) Conflict Resolution, Device-Aware Sync Queue.
5. **Layer 5: Core Entity - Animal Master (Phases 15-22)** - Base records, identifiers, status management, purchased animal grace periods, and MiniSearch transliteration.
6. **Layer 6: Biological Automation - Breeding & Lifecycle (Phases 23-32)** - Chronological validation, Heat/AI/PD sequences, 3-Phase Dry Period, Category A-F Business Rules.
7. **Layer 7: Health & Operations (Phases 33-38)** - Treatment ledgers, vaccination batching, medication withdrawal locks, Ethno-Veterinary logic.
8. **Layer 8: Financial & Production Ecosystem (Phases 39-48)** - Sold-First Milk Allocation, OCR Receipt Pipeline, SMS Parsing, General Ledger.
9. **Layer 9: Intelligence & Insights (Phases 49-55)** - Gemini API context assembly, RAG pipelines, AI interface, Dashboards, PDF rendering (react-pdf).
10. **Layer 10: Settings, Integrity & Final Polish (Phases 56-60)** - Dismissible alert archiving, background auditing, local migrations.

---

### **Implementation Plan Architecture (60 Phases, 120 Groups)**

**Response 1 Delivery Block (Phases 1-12)**

- **Phase 1: Project Initialization & Tooling Base**
  - Group 1: Workspace Scaffolding & Environment Setup
  - Group 2: Styling Engine & Design Token Integration
- **Phase 2: Progressive Web App Engine**
  - Group 3: Web Manifest & Hybrid Installation Handlers
  - Group 4: Service Worker & Workbox Lifecycle
- **Phase 3: Database Foundation (IndexedDB Layer)**
  - Group 5: Dexie.js Initialization & Schema v3.2.0 Mapping
  - Group 6: Compound Indexing & Query Optimization Logic
- **Phase 4: Design System & Field-First UI Components**
  - Group 7: Core Typographic & Layout Primitives
  - Group 8: High-Contrast & Night Vision Themes
- **Phase 5: Advanced UI & Form Infrastructure**
  - Group 9: Context-Aware Floating Action Button (FAB)
  - Group 10: Form Validation Engine (React Hook Form + Zod)
- **Phase 6: Globalization & Localization System**
  - Group 11: i18n Context Provider & Translators
  - Group 12: Gujarati & Hindi Native String Dictionaries
- **Phase 7: Cloud Firebase Initialization**
  - Group 13: Firebase SDK App Configurations
  - Group 14: Firestore & Cloud Storage Bindings
- **Phase 8: Identity & Access Management**
  - Group 15: Single-User Multi-Device Auth States
  - Group 16: PIN Lock & Offline Session Persistence
- **Phase 9: Background Sync & Queue Management**
  - Group 17: Asynchronous Background Sync Queues
  - Group 18: LWW (Last-Write-Wins) Conflict Strategies
- **Phase 10: App Shell & Routing Core**
  - Group 19: Global Router & Protected Route Guards
  - Group 20: Bottom Navigation & Hamburger Drawer Layout
- **Phase 11: Core Utilities & Hardware APIs**
  - Group 21: Media Capture & Image Compression Pipeline
  - Group 22: Geolocation & Local Storage Handlers
- **Phase 12: Search Engine & Transliteration**
  - Group 23: MiniSearch In-Memory Engine Setup
  - Group 24: Cross-Script Phonetic Search Processors

**Response 2 Delivery Block (Phases 13-24)**

- **Phase 13: Animal Master Module - Schema & State**
  - Group 25: Animal Entity Models & Zod Schemas
  - Group 26: Classification & Identifiers Systems
- **Phase 14: Animal Master - Creation & Editing**
  - Group 27: Quick Entry vs Detailed Form Logic
  - Group 28: Purchased Animal Grace Period Handling
- **Phase 15: Animal Profile & Timeline Engine**
  - Group 29: Individual Animal Profile Screen
  - Group 30: Activity Timeline Aggregator
- **Phase 16: Herd Organization & List Views**
  - Group 31: Animal List View & Virtual Scrolling
  - Group 32: Custom Herd Groups & Tag Management
- **Phase 17: Animal Status Operations**
  - Group 33: Sold, Deceased & Transferred Transitions
  - Group 34: Grandfathered Records Data Entry
- **Phase 18: Validation Rules - Biological Hard Blocks**
  - Group 35: Category A & B (Biological/Sequential) Rules
  - Group 36: Category E (Duplicate Prevention) Rules
- **Phase 19: Breeding System - Base Records**
  - Group 37: Heat Cycle Logging & Prediction Engine
  - Group 38: Artificial Insemination (AI) Form Logic
- **Phase 20: Breeding System - Advanced Tracking**
  - Group 39: Pregnancy Diagnosis (PD) Calculations
  - Group 40: AI-to-Heat Backward Linking Logic
- **Phase 21: Calving & Neonatal Module**
  - Group 41: Calving Record Form & Auto-Updates
  - Group 42: Calf Entity Auto-Generation Rules
- **Phase 22: Lactation & Production States**
  - Group 43: Lactation Stage Auto-Transitions
  - Group 44: Lactation-Based Age Estimation Checks
- **Phase 23: Dry Period Alert System**
  - Group 45: 3-Phase Dry Period Lifecycle Handlers
  - Group 46: Dry Confirmed Validation & UI Blocks
- **Phase 24: Voice-First Input Integration**
  - Group 47: Edge ML Speech Recognition Triggers
  - Group 48: Voice-to-Text Offline Form Population

**Response 3 Delivery Block (Phases 25-36)**

- **Phase 25: Health & Veterinary Module Base**
  - Group 49: Health Registry Schema & Form Validation
  - Group 50: Medical Treatment Logging System
- **Phase 26: Preventive Health Systems**
  - Group 51: Vaccination Scheduling & Batch Forms
  - Group 52: Deworming & Dehorning Protocols
- **Phase 27: Compliance & Score Engines**
  - Group 53: Milk Withdrawal Period Enforcement
  - Group 54: Automated Health Score Compilation
- **Phase 28: Ethno-Veterinary Practices (EVP)**
  - Group 55: Local EVP Data Structures & Disclaimers
  - Group 56: EVP Offline Knowledge Retrieval
- **Phase 29: Milk Production Module - Base Engine**
  - Group 57: Milk Allocation Schema & Sessions Log
  - Group 58: Sold-First Volume Reverse Calculations
- **Phase 30: Manual Milk Entry System**
  - Group 59: Farm-Level Morning/Evening Entry Forms
  - Group 60: Individual Animal Yield Capture UI
- **Phase 31: Advanced Milk Inputs - OCR Pipeline**
  - Group 61: Camera Initialization & Receipt Capture
  - Group 62: OCR Processing & UI Hydration
- **Phase 32: Advanced Milk Inputs - SMS Pipeline**
  - Group 63: Cooperative SMS Parsing Regex Engine
  - Group 64: SMS Text Paste Dialog & Field Mapping
- **Phase 33: Financial Ledger - Core Architecture**
  - Group 65: Double-Entry Bookkeeping Schema Structure
  - Group 66: Master Income & Expense Categorization
- **Phase 34: Financial Transaction Forms**
  - Group 67: Expense & Revenue UI Interfaces
  - Group 68: Debt, Loan & Credit Handling
- **Phase 35: Financial Association Logic**
  - Group 69: Polymorphic Animal/Batch Linkage
  - Group 70: Financial Data Anonymization Handlers
- **Phase 36: Alert & Notification Engine**
  - Group 71: 14-Type Universal Alert Generators
  - Group 72: Dismissible Alert Archiving System

**Response 4 Delivery Block (Phases 37-48)**

- **Phase 37: Gemini AI Integration Engine**
  - Group 73: Gemini API Middleware & Prompt Structures
  - Group 74: Request Rate Limiting & Throttling
- **Phase 38: RAG & Context Assembly Pipeline**
  - Group 75: Local IndexedDB Payload Extraction
  - Group 76: Prompt Injection Protection & Sanitization
- **Phase 39: AI Interactive Modules**
  - Group 77: AI Assistant Chat UI Construction
  - Group 78: Name Suggestions & Translation Triggers
- **Phase 40: Proactive AI Operations**
  - Group 79: Offline Batch AI Anomaly Detection
  - Group 80: Intelligent Form Field Autosuggestions
- **Phase 41: Dashboard Compilation - Core Layout**
  - Group 81: Herd Summary & Fertility Widgets
  - Group 82: Active Alert & Quick Stats UI
- **Phase 42: Dashboard Compilation - Advanced**
  - Group 83: Dynamic Widget Customization State
  - Group 84: Incomplete Records Tracking UI
- **Phase 43: Non-Financial Data Visualization**
  - Group 85: Recharts Integration & Chart Formatting
  - Group 86: Lactation Curves & Health Trend Graphs
- **Phase 44: Financial Data Visualization**
  - Group 87: Profit & Margin Computation Logic
  - Group 88: Revenue Breakdown & COP Charts
- **Phase 45: Reporting System - Biological**
  - Group 89: Breeding Timeline & History Reports
  - Group 90: Animal Inventory & Status Summaries
- **Phase 46: Reporting System - Economics**
  - Group 91: P&L Statement Render Engines
  - Group 92: Tax Summary & Expense Aggregations
- **Phase 47: Document Export Subsystem**
  - Group 93: react-pdf Report Assembly Components
  - Group 94: KCC Loan Offline Document Generation
- **Phase 48: Manual Review Queues**
  - Group 95: Conflict Resolution UI ("The Courtroom")
  - Group 96: Batch Operation Rollback Interfaces

**Response 5 Delivery Block (Phases 49-60)**

- **Phase 49: Application Settings & Preferences**
  - Group 97: Localization & Display Configuration
  - Group 98: Notification & Default Value Toggles
- **Phase 50: Security & Privacy Configurations**
  - Group 99: Liability Disclaimers & Consent Flows
  - Group 100: Audit Logging Interfaces
- **Phase 51: Device Storage & Backup Systems**
  - Group 101: 4-Layer Local Backup Architectures
  - Group 102: IndexedDB to JSON Export & Restore
- **Phase 52: Data Sync Monitoring**
  - Group 103: Firebase Quota & Sync Health UI
  - Group 104: Offline Payload Queue Inspection
- **Phase 53: User Onboarding Engine**
  - Group 105: Welcome Screens & Language Selectors
  - Group 106: Initial Farm Setup & Walkthroughs
- **Phase 54: Error States & Fallbacks**
  - Group 107: Global Error Boundary Components
  - Group 108: Empty State Illustrations & Prompts
- **Phase 55: Accessibility Standards Verification**
  - Group 109: Touch Target Scalability (60dp logic)
  - Group 110: Screen Reader Label Validations
- **Phase 56: Client-Side Performance Constraints**
  - Group 111: Computed Fields Pre-calculation Optimization
  - Group 112: Virtual List State Memoization
- **Phase 57: App Lifecycle Triggers**
  - Group 113: App Foreground/Background Event Hooks
  - Group 114: Auto-Archiving Dead Record Routines
- **Phase 58: Notification Interactions**
  - Group 115: OS-Level Notification API Handlers
  - Group 116: Deep Linking from Alert Taps
- **Phase 59: Background Integrity Audits**
  - Group 117: Nightly Client-Side Validation Scans
  - Group 118: Recursive Soft Delete Protections
- **Phase 60: Schema Versioning & Data Migration**
  - Group 119: Client-side Database Upgrade Routines
  - Group 120: Final Application Bootstrap Initializer

I am ready. Type "**continue**" to receive Response 1 containing the first exactly 500 divided steps across Phase 1 through Phase 12.

**User**: Continue

**Gemini**: Step 1 Group 1: Workspace Scaffolding & Environment Setup Phase 1: Project Initialization & Tooling Base Step 1: Initialize React Vite Application Description: Scaffolds the base Single Page Application (SPA) using React 18+ and Vite 5.0+. Initializes the root package.json and configures the default index.html shell. Reference: 1. Executive Summary & Architecture Overview, Technical Architecture (Firebase Hybrid) Dependency: None

Step 2 Group 1: Workspace Scaffolding & Environment Setup Phase 1: Project Initialization & Tooling Base Step 2: Configure Environment Variable Schema Description: Establishes the .env configuration file structure. Maps required keys for Firebase project parameters, Gemini API credentials, and application environment toggles. Reference: 1. Executive Summary & Architecture Overview Dependency: Initialize React Vite Application

Step 3 Group 1: Workspace Scaffolding & Environment Setup Phase 1: Project Initialization & Tooling Base Step 3: Setup MVVM Directory Architecture Description: Creates the domain-specific folder hierarchy (e.g., /src/modules/health, /src/shared, /src/core). Separates UI components, business logic hooks, and database schemas cleanly. Reference: Modular MVVM (Model-View-ViewModel) directory structure Dependency: Initialize React Vite Application

Step 4 Group 1: Workspace Scaffolding & Environment Setup Phase 1: Project Initialization & Tooling Base Step 4: Configure Global State Management Foundation Description: Initializes the React Context provider or core state library intended to hold high-level UI states across the application without prop drilling. Reference: Modular MVVM (Model-View-ViewModel) directory structure Dependency: Setup MVVM Directory Architecture

Step 5 Group 2: Styling Engine & Design Token Integration Phase 1: Project Initialization & Tooling Base Step 5: Integrate Tailwind CSS Framework Description: Installs and configures Tailwind CSS with PostCSS. Sets up the tailwind.config.js to parse the Vite application source directories for standard utility classes. Reference: Technical Architecture (Firebase Hybrid), DESIGN\_SYSTEM.md Dependency: Initialize React Vite Application

Step 6 Group 2: Styling Engine & Design Token Integration Phase 1: Project Initialization & Tooling Base Step 6: Map Base Design Tokens Description: Extends the Tailwind configuration with custom semantic color variables. Maps colors to match the "Field-First" design philosophy and strict brand requirements. Reference: DESIGN\_SYSTEM.md, Dairy Sathi Design System v1.0 Dependency: Integrate Tailwind CSS Framework

Step 7 Group 2: Styling Engine & Design Token Integration Phase 1: Project Initialization & Tooling Base Step 7: Implement Typography System Description: Configures typography tokens within Tailwind. Integrates 'Noto Sans Gujarati' as the primary font and 'Roboto Mono' for tabular numerical data. Reference: DESIGN\_SYSTEM.md, The "Native" UI Standard Dependency: Integrate Tailwind CSS Framework

Step 8 Group 2: Styling Engine & Design Token Integration Phase 1: Project Initialization & Tooling Base Step 8: Configure Touch Target Base Styles Description: Creates global CSS rules and Tailwind utility extensions enforcing the minimum 60dp touch target constraint for all buttons and interactive elements. Reference: DESIGN\_SYSTEM.md, Phase 3 Implementation Priority Dependency: Map Base Design Tokens

Step 9 Group 3: Web Manifest & Hybrid Installation Handlers Phase 2: Progressive Web App Engine Step 9: Generate Core Web Manifest Description: Creates the manifest.json file defining the app's name, standalone display mode, background color, and theme color for home screen installation. Reference: 12. PWA Features & Lifecycle Management Dependency: Initialize React Vite Application

Step 10 Group 3: Web Manifest & Hybrid Installation Handlers Phase 2: Progressive Web App Engine Step 10: Configure Application Icons Description: Generates and registers all required Android and Apple touch icon sizes. Links these static assets directly into the web manifest and HTML document head. Reference: 12. PWA Features & Lifecycle Management Dependency: Generate Core Web Manifest

Step 11 Group 3: Web Manifest & Hybrid Installation Handlers Phase 2: Progressive Web App Engine Step 11: Implement Native Installation Prompt Hooks Description: Creates a custom React hook that intercepts the browser's native beforeinstallprompt event, storing the event to allow for controlled, delayed installation prompts. Reference: 12. PWA Features & Lifecycle Management, 12.2 Installation Strategy - Hybrid Approach Dependency: Generate Core Web Manifest

Step 12 Group 3: Web Manifest & Hybrid Installation Handlers Phase 2: Progressive Web App Engine Step 12: Build Engagement-Based Install Modal Description: Constructs a high-intent center modal dialog ("Install Dairy Sathi?") that triggers only after defined usage thresholds (time spent or specific actions) are met. Reference: 12.2 Installation Strategy - Hybrid Approach, Stage 2: Engagement-Based Prompt Dependency: Implement Native Installation Prompt Hooks

Step 13 Group 4: Service Worker & Workbox Lifecycle Phase 2: Progressive Web App Engine Step 13: Initialize Vite PWA Plugin Description: Integrates the vite-plugin-pwa configuration into the build process. Automates the generation and registration of the core service worker file. Reference: 12. PWA Features & Lifecycle Management Dependency: Initialize React Vite Application

Step 14 Group 4: Service Worker & Workbox Lifecycle Phase 2: Progressive Web App Engine Step 14: Configure Asset Pre-caching Description: Defines the Workbox precache manifest array targeting all static HTML, CSS, JavaScript chunks, and core font files to guarantee instant offline load capability. Reference: Technical Architecture (Firebase Hybrid), Offline-First Strategy Dependency: Initialize Vite PWA Plugin

Step 15 Group 4: Service Worker & Workbox Lifecycle Phase 2: Progressive Web App Engine Step 15: Setup Runtime Route Caching Description: Configures Workbox runtime caching strategies using a Stale-While-Revalidate pattern for any dynamic external assets or non-critical local dependencies. Reference: Technical Architecture (Firebase Hybrid), Offline-First Strategy Dependency: Configure Asset Pre-caching

Step 16 Group 4: Service Worker & Workbox Lifecycle Phase 2: Progressive Web App Engine Step 16: Build Service Worker Update Notifier Description: Implements a UI alert component that listens for new service worker background installations and prompts the user to refresh their device for the latest PWA version. Reference: 12.6 Version Management & Changelog Dependency: Setup Runtime Route Caching

Step 17 Group 5: Dexie.js Initialization & Schema v3.2.0 Mapping Phase 3: Database Foundation (IndexedDB Layer) Step 17: Install Local Database Driver Description: Installs the Dexie.js wrapper to facilitate typed, promise-based interactions with the browser's native IndexedDB storage engine. Reference: Technical Architecture (Firebase Hybrid), Offline-First Architecture Dependency: Initialize React Vite Application

Step 18 Group 5: Dexie.js Initialization & Schema v3.2.0 Mapping Phase 3: Database Foundation (IndexedDB Layer) Step 18: Initialize Database Instance Description: Creates the core Dexie application database instance, assigning it to the 'dairy\_sathi\_db' namespace and preparing it for schema versioning. Reference: Offline-First Architecture, Database Schema Version 3.2.0 Dependency: Install Local Database Driver

Step 19 Group 5: Dexie.js Initialization & Schema v3.2.0 Mapping Phase 3: Database Foundation (IndexedDB Layer) Step 19: Define Core Tables Description: Registers the primary object stores including farmers, animals, health\_records, and breeding\_records into the Dexie database definition block. Reference: Database Schema Version 3.2.0, 21. APPENDIX: DATA MODEL SUMMARY Dependency: Initialize Database Instance

Step 20 Group 5: Dexie.js Initialization & Schema v3.2.0 Mapping Phase 3: Database Foundation (IndexedDB Layer) Step 20: Map Normalized Production Tables Description: Registers the split normalized schema separating production\_records from financial\_transactions within the local IndexedDB. Reference: Database Schema Version 3.2.0, Critical Innovations V11.4.6 Dependency: Define Core Tables

Step 21 Group 6: Compound Indexing & Query Optimization Logic Phase 3: Database Foundation (IndexedDB Layer) Step 21: Configure Primary Keys Description: Assigns auto-incrementing offline-safe UUIDs strings as the primary key configurations across all defined Dexie.js tables. Reference: Section 34: Database Indexing & Query Optimization, Firebase Auto-ID Strategy Dependency: Map Normalized Production Tables

Step 22 Group 6: Compound Indexing & Query Optimization Logic Phase 3: Database Foundation (IndexedDB Layer) Step 22: Establish Single-Field Indexes Description: Defines single-property indexes on highly queried object fields such as status, animal\_id, and timestamp dates to accelerate local lookups. Reference: Section 34: Database Indexing & Query Optimization Dependency: Configure Primary Keys

Step 23 Group 6: Compound Indexing & Query Optimization Logic Phase 3: Database Foundation (IndexedDB Layer) Step 23: Implement Compound Query Indexes Description: Defines the complex compound indexes (e.g., \[animal\_id+status\]) necessary for resolving rapid multi-conditional offline sorting without full table scans. Reference: Section 34: Database Indexing & Query Optimization Dependency: Establish Single-Field Indexes

Step 24 Group 6: Compound Indexing & Query Optimization Logic Phase 3: Database Foundation (IndexedDB Layer) Step 24: Configure the Local Query Cache Schema Description: Registers the specialized query\_cache table designed to hold pre-computed aggregations directly within the IndexedDB storage to bypass repeated calculations. Reference: Database Schema Version 3.2.0, Critical Innovations V11.4.6 Dependency: Implement Compound Query Indexes

Step 25 Group 7: Core Typographic & Layout Primitives Phase 4: Design System & Field-First UI Components Step 25: Build Core Layout Container Description: Creates the foundational responsive layout container component. This bounds the application max-width and handles safe margins across various mobile screens. Reference: DESIGN\_SYSTEM.md, Dairy Sathi Design System v1.0 Dependency: Configure Touch Target Base Styles

Step 26 Group 7: Core Typographic & Layout Primitives Phase 4: Design System & Field-First UI Components Step 26: Implement Gujarati Typography Components Description: Constructs reusable text primitive components (Heading, Body, Caption) configured specifically with 30% extra layout buffer width for Gujarati text expansion. Reference: DESIGN\_SYSTEM.md, The "Native" UI Standard Dependency: Implement Typography System

Step 27 Group 7: Core Typographic & Layout Primitives Phase 4: Design System & Field-First UI Components Step 27: Develop Status Chip Visuals Description: Creates visual status chip components that render dynamic background and text colors based on entity state identifiers (e.g., Active, Sold, Pregnant). Reference: DESIGN\_SYSTEM.md, Phase 3 Implementation Priority Dependency: Build Core Layout Container

Step 28 Group 7: Core Typographic & Layout Primitives Phase 4: Design System & Field-First UI Components Step 28: Construct Global Loader Overlay Description: Builds the full-screen non-blocking loading spinner UI overlay used during heavy asynchronous local operations. Reference: Component Library II (Inputs & Forms), Feedback & States Dependency: Build Core Layout Container

Step 29 Group 8: High-Contrast & Night Vision Themes Phase 4: Design System & Field-First UI Components Step 29: Configure Theme Context Provider Description: Establishes the React Context responsible for securely tracking, storing, and applying the user's active visual theme preference across all components. Reference: DESIGN\_SYSTEM.md, Phase 3 Implementation Priority Dependency: Setup MVVM Directory Architecture

Step 30 Group 8: High-Contrast & Night Vision Themes Phase 4: Design System & Field-First UI Components Step 30: Implement High-Contrast Sunlight Mode Variables Description: Defines and applies the strict high-contrast CSS variable overrides designed specifically to counter intense outdoor sunlight on mobile displays. Reference: DESIGN\_SYSTEM.md, Field-First Design Dependency: Configure Theme Context Provider

Step 31 Group 8: High-Contrast & Night Vision Themes Phase 4: Design System & Field-First UI Components Step 31: Implement Red Night Vision Mode Variables Description: Defines and applies the red-tinted dark mode CSS variable overrides designed to preserve night vision in low-light barn conditions. Reference: DESIGN\_SYSTEM.md, Phase 3 Implementation Priority Dependency: Configure Theme Context Provider

Step 32 Group 8: High-Contrast & Night Vision Themes Phase 4: Design System & Field-First UI Components Step 32: Build Global Theme Toggle Mechanism Description: Creates the UI logic handler and associated interface buttons that dynamically swap the active CSS variable payload when the user switches viewing modes. Reference: DESIGN\_SYSTEM.md Dependency: Implement Red Night Vision Mode Variables

Step 33 Group 9: Context-Aware Floating Action Button (FAB) Phase 5: Advanced UI & Form Infrastructure Step 33: Create Global FAB State Controller Description: Initializes the centralized state engine managing the visibility, active icon, and attached action handler of the dynamic Floating Action Button. Reference: Navigation Structure (Header, Bottom Nav, Hamburger Menu, FAB), Context-Aware FAB Dependency: Configure Global State Management Foundation

Step 34 Group 9: Context-Aware Floating Action Button (FAB) Phase 5: Advanced UI & Form Infrastructure Step 34: Construct FAB Base Component Description: Builds the visual FAB component anchored to the bottom-right screen corner, strictly enforcing the 60dp touch target constraints and high-contrast colors. Reference: Navigation Structure (Header, Bottom Nav, Hamburger Menu, FAB), Phase 3 Implementation Priority Dependency: Create Global FAB State Controller

Step 35 Group 9: Context-Aware Floating Action Button (FAB) Phase 5: Advanced UI & Form Infrastructure Step 35: Build FAB Menu Expansion Layout Description: Implements the animated radial or vertical expansion list allowing the primary FAB to reveal multiple secondary action buttons when tapped. Reference: Navigation Structure (Header, Bottom Nav, Hamburger Menu, FAB) Dependency: Construct FAB Base Component

Step 36 Group 9: Context-Aware Floating Action Button (FAB) Phase 5: Advanced UI & Form Infrastructure Step 36: Implement Route-Based FAB Mapping Description: Creates the routing listener that detects the active application view and automatically updates the FAB's context options (e.g., Add Animal vs Record Milk). Reference: Context-aware FAB implementation Dependency: Create Global FAB State Controller

Step 37 Group 10: Form Validation Engine (React Hook Form + Zod) Phase 5: Advanced UI & Form Infrastructure Step 37: Initialize Form Management Library Description: Configures React Hook Form within the core architecture to handle complex state management and validation cycles for data entry views. Reference: 11. Complete Form Specifications Dependency: Initialize React Vite Application

Step 38 Group 10: Form Validation Engine (React Hook Form + Zod) Phase 5: Advanced UI & Form Infrastructure Step 38: Integrate Zod Schema Resolver Description: Installs the hookform/resolvers adapter allowing complex Zod schemas to directly dictate the validation state of all React Hook Form components. Reference: 11. Complete Form Specifications, Strict Business Logic Dependency: Initialize Form Management Library

Step 39 Group 10: Form Validation Engine (React Hook Form + Zod) Phase 5: Advanced UI & Form Infrastructure Step 39: Construct Reusable Input Primitives Description: Builds the core text, numeric, and date input UI components that wrap the React Hook Form registration logic, applying the "Fat Finger" spacing rule. Reference: Component Library II (Inputs & Forms) Dependency: Integrate Zod Schema Resolver

Step 40 Group 10: Form Validation Engine (React Hook Form + Zod) Phase 5: Advanced UI & Form Infrastructure Step 40: Implement Form Error Highlighting Description: Enhances form primitives to visually outline fields in red and display clear, localized error text blocks underneath upon validation failure. Reference: Component Library II (Inputs & Forms), Strict Business Logic Dependency: Construct Reusable Input Primitives

Step 41 Group 11: i18n Context Provider & Translators Phase 6: Globalization & Localization System Step 41: Initialize i18n Core Framework Description: Installs and configures an internationalization library (such as i18next or formatjs) to handle dynamic string replacement throughout the UI. Reference: 8. Internationalization (i18n) Architecture Dependency: Initialize React Vite Application

Step 42 Group 11: i18n Context Provider & Translators Phase 6: Globalization & Localization System Step 42: Build Language State Provider Description: Creates a global context that stores the currently selected language preference and provides a translation interface hook to all descendent components. Reference: 8. Internationalization (i18n) Architecture Dependency: Initialize i18n Core Framework

Step 43 Group 11: i18n Context Provider & Translators Phase 6: Globalization & Localization System Step 43: Construct the Missing Translation Fallback Engine Description: Implements the cascading logic that dynamically defaults to English and triggers a warning log if a specific Gujarati or Hindi translation key is missing. Reference: 8.7 Fallback Strategy (Missing Translations) Dependency: Build Language State Provider

Step 44 Group 11: i18n Context Provider & Translators Phase 6: Globalization & Localization System Step 44: Create Number Formatting Utility Description: Builds a numeric helper function that strictly enforces the Indian Numbering System (Lakhs/Crores) instead of Western thousands for all digit outputs. Reference: 1. The "Native" UI Standard, Indian Formats Dependency: Initialize i18n Core Framework

Step 45 Group 12: Gujarati & Hindi Native String Dictionaries Phase 6: Globalization & Localization System Step 45: Establish English Baseline Dictionary Description: Creates the root JSON directory and file containing all application strings structured in English to serve as the structural template map. Reference: 8. Internationalization (i18n) Architecture, 8.1 Translation Coverage Levels Dependency: Initialize i18n Core Framework

Step 46 Group 12: Gujarati & Hindi Native String Dictionaries Phase 6: Globalization & Localization System Step 46: Implement Gujarati Dictionary Description: Creates the primary translation JSON file housing all native Gujarati strings for UI labels, validation errors, and alert messages. Reference: 8. Internationalization (i18n) Architecture, Primary language: Gujarati Dependency: Establish English Baseline Dictionary

Step 47 Group 12: Gujarati & Hindi Native String Dictionaries Phase 6: Globalization & Localization System Step 47: Implement Hindi Dictionary Description: Creates the secondary translation JSON file housing native Hindi strings to comprehensively support the broader national user base. Reference: 8. Internationalization (i18n) Architecture, Supported Languages Dependency: Establish English Baseline Dictionary

Step 48 Group 12: Gujarati & Hindi Native String Dictionaries Phase 6: Globalization & Localization System Step 48: Configure Date Formatting Constants Description: Overrides default date utility formatting to globally enforce the standard Indian DD/MM/YYYY sequence across all presentation components. Reference: 1. The "Native" UI Standard, Indian Formats Dependency: Create Number Formatting Utility

Step 49 Group 13: Firebase SDK App Configurations Phase 7: Cloud Firebase Initialization Step 49: Install Firebase Core SDK Description: Adds the official Firebase JavaScript SDK to the workspace to handle secure connections to the Google Cloud infrastructure. Reference: Technical Architecture (Firebase Hybrid) Dependency: Configure Environment Variable Schema

Step 50 Group 13: Firebase SDK App Configurations Phase 7: Cloud Firebase Initialization Step 50: Initialize Firebase Application Instance Description: Creates the singleton Firebase application instance utilizing the configuration parameters injected directly from the environment variables. Reference: Technical Architecture (Firebase Hybrid) Dependency: Install Firebase Core SDK

Step 51 Group 13: Firebase SDK App Configurations Phase 7: Cloud Firebase Initialization Step 51: Configure Firebase Emulator Suite Connectors Description: Implements environment conditional checks that route Firebase requests to the local emulator suite instead of production servers during active development. Reference: Technical Architecture (Firebase Hybrid) Dependency: Initialize Firebase Application Instance

Step 52 Group 13: Firebase SDK App Configurations Phase 7: Cloud Firebase Initialization Step 52: Build Network Connectivity Listener Description: Creates a persistent background service observing navigator.onLine and DOM network events to track the device's internet connectivity state reliably. Reference: Offline-First Strategy Dependency: Initialize Firebase Application Instance

Step 53 Group 14: Firestore & Cloud Storage Bindings Phase 7: Cloud Firebase Initialization Step 53: Initialize Firestore Database Client Description: Instantiates the Firestore SDK service, exposing the primary reference methods required to handle document reads and writes. Reference: Technical Architecture (Firebase Hybrid), Real-time Cloud Sync: Firebase Firestore Dependency: Initialize Firebase Application Instance

Step 54 Group 14: Firestore & Cloud Storage Bindings Phase 7: Cloud Firebase Initialization Step 54: Configure Firestore Offline Persistence Description: Explicitly enables the native Firestore offline cache to operate as a secondary network-resilient layer operating alongside the primary Dexie.js engine. Reference: Offline-First Strategy, Real-time Cloud Sync: Firebase Firestore Dependency: Initialize Firestore Database Client

Step 55 Group 14: Firestore & Cloud Storage Bindings Phase 7: Cloud Firebase Initialization Step 55: Initialize Firebase Cloud Storage Client Description: Instantiates the Firebase Storage service prepared to securely process bulk binary uploads like captured receipt images and animal profile photos. Reference: Technical Architecture (Firebase Hybrid) Dependency: Initialize Firebase Application Instance

Step 56 Group 14: Firestore & Cloud Storage Bindings Phase 7: Cloud Firebase Initialization Step 56: Setup Storage Retry and Timeout Wrappers Description: Builds robust utility wrappers around the Storage client that gracefully handle upload timeouts during flaky 2G connections, triggering error states automatically. Reference: 104.8 Exception Handling & Edge Case Fallbacks, Upload Timeout Handling Dependency: Initialize Firebase Cloud Storage Client

Step 57 Group 15: Single-User Multi-Device Auth States Phase 8: Identity & Access Management Step 57: Initialize Firebase Authentication Client Description: Instantiates the Firebase Auth module, connecting it to the initialized app instance to manage core session lifecycles. Reference: 9. Security & Access Control, User Authentication (3 login methods) Dependency: Initialize Firebase Application Instance

Step 58 Group 15: Single-User Multi-Device Auth States Phase 8: Identity & Access Management Step 58: Implement Phone Number Authentication Setup Description: Configures the Firebase invisible reCAPTCHA verifier and creates the initiation logic that sends the OTP SMS for the primary authentication flow. Reference: User Authentication (3 login methods) Dependency: Initialize Firebase Authentication Client

Step 59 Group 15: Single-User Multi-Device Auth States Phase 8: Identity & Access Management Step 59: Build OTP Verification Handler Description: Processes the incoming verification code payload, authenticating the user securely and exchanging the OTP for a persistent Firebase Auth token. Reference: User Authentication (3 login methods) Dependency: Implement Phone Number Authentication Setup

Step 60 Group 15: Single-User Multi-Device Auth States Phase 8: Identity & Access Management Step 60: Construct Global Authentication State Provider Description: Implements a React Context wrapping the root application that subscribes to Firebase auth state changes, broadcasting the active user object or null state. Reference: 9. Security & Access Control Dependency: Build OTP Verification Handler

Step 61 Group 15: Single-User Multi-Device Auth States Phase 8: Identity & Access Management Step 61: Map Multi-Device Session Identifiers Description: Generates and persists a unique device\_id string locally to distinguish between multiple physical devices owned concurrently by the same single user account. Reference: 9. Security & Access Control, Single-user multi-device with audit logging Dependency: Construct Global Authentication State Provider

Step 62 Group 16: PIN Lock & Offline Session Persistence Phase 8: Identity & Access Management Step 62: Build Offline Authentication Cache Description: Stores an encrypted validation token in device storage ensuring farmers remain fully authenticated allowing bypass of network checks when launching offline. Reference: Security & Access Control, Offline Session Persistence Dependency: Construct Global Authentication State Provider

Step 63 Group 16: PIN Lock & Offline Session Persistence Phase 8: Identity & Access Management Step 63: Implement Local PIN Code Definition Description: Creates the UI and logic allowing a user to define a custom 4-digit numeric PIN, securely hashing and storing it locally on the specific device. Reference: Security & Privacy: Shoulder Surfing, Data Protection, & Authentication Dependency: Build Offline Authentication Cache

Step 64 Group 16: PIN Lock & Offline Session Persistence Phase 8: Identity & Access Management Step 64: Construct PIN Lock Intercept Screen Description: Builds the mandatory UI overlay that intercepts application foregrounding, requiring the user to correctly input their PIN before revealing any farm data. Reference: Security & Privacy: Shoulder Surfing, Data Protection, & Authentication Dependency: Implement Local PIN Code Definition

Step 65 Group 16: PIN Lock & Offline Session Persistence Phase 8: Identity & Access Management Step 65: Implement Biometric Fallback (Optional Integration) Description: Adds a Web Authentication API hook logic branch to permit fingerprint or FaceID unlocks to bypass the PIN screen if the device hardware supports it natively. Reference: Security & Access Control Dependency: Construct PIN Lock Intercept Screen

Step 66 Group 17: Asynchronous Background Sync Queues Phase 9: Background Sync & Queue Management Step 66: Define Outbound Mutation Queue Table Description: Creates a dedicated sync\_queue table within Dexie.js to temporarily store all locally generated record modifications while awaiting active internet access. Reference: Offline Sync & Conflict Resolution - Device-aware Dependency: Define Core Tables

Step 67 Group 17: Asynchronous Background Sync Queues Phase 9: Background Sync & Queue Management Step 67: Implement Mutation Interceptor Description: Wraps all standard Dexie database write operations to simultaneously log a serialized representation of the mutation payload directly into the sync queue. Reference: Offline Sync & Conflict Resolution - Device-aware Dependency: Define Outbound Mutation Queue Table

Step 68 Group 17: Asynchronous Background Sync Queues Phase 9: Background Sync & Queue Management Step 68: Construct Sync Execution Worker Description: Builds the background loop logic that sequentially reads payloads from the sync queue, pushes records to Firestore, and flags them locally as successfully transmitted. Reference: Offline Sync & Conflict Resolution - Device-aware Dependency: Implement Mutation Interceptor

Step 69 Group 17: Asynchronous Background Sync Queues Phase 9: Background Sync & Queue Management Step 69: Implement Connectivity-Triggered Sync Description: Binds the Sync Execution Worker to the global Network Connectivity Listener, commanding it to automatically flush the queue whenever internet connection is restored. Reference: Offline Sync & Conflict Resolution - Device-aware Dependency: Construct Sync Execution Worker

Step 70 Group 17: Asynchronous Background Sync Queues Phase 9: Background Sync & Queue Management Step 70: Build Sync Status UI Indicator Description: Creates the top-level visual icon component in the application shell that dynamically transitions between "Pending Sync", "Syncing...", and "Synced ✓". Reference: Offline Sync & Conflict Resolution - Device-aware Dependency: Implement Connectivity-Triggered Sync

Step 71 Group 18: LWW (Last-Write-Wins) Conflict Strategies Phase 9: Background Sync & Queue Management Step 71: Implement Dual-Timestamp Payload Injection Description: Enforces the architectural addition of user\_recorded\_at (local) and server\_normalized\_at (cloud) timestamp properties on every outbound database document. Reference: Dual-timestamp architecture, Last-Write-Wins conflict resolution properly implemented Dependency: Implement Mutation Interceptor

Step 72 Group 18: LWW (Last-Write-Wins) Conflict Strategies Phase 9: Background Sync & Queue Management Step 72: Build LWW Comparator Logic Description: Creates the evaluation function that compares incoming server document timestamps against local record timestamps to determine definitively which version survives. Reference: Last-Write-Wins conflict resolution properly implemented Dependency: Implement Dual-Timestamp Payload Injection

Step 73 Group 18: LWW (Last-Write-Wins) Conflict Strategies Phase 9: Background Sync & Queue Management Step 73: Implement Field-Level Granularity Merging Description: Enhances the core LWW comparator logic to operate on individual field properties rather than overwriting entire document bodies, preserving non-overlapping parallel edits. Reference: Enhanced conflict resolution: Field-level granularity Dependency: Build LWW Comparator Logic

Step 74 Group 18: LWW (Last-Write-Wins) Conflict Strategies Phase 9: Background Sync & Queue Management Step 74: Configure Auto-Mergeable Arrays Description: Programs explicit handlers for specialized list fields (e.g., 'Notes' or 'Photos') ensuring synchronization logic safely appends arrays rather than forcefully overwriting them. Reference: Auto-Mergeable Fields (LWW Acceptable) Dependency: Implement Field-Level Granularity Merging

Step 75 Group 19: Global Router & Protected Route Guards Phase 10: App Shell & Routing Core Step 75: Initialize Global Routing Engine Description: Integrates a client-side routing architecture (such as React Router v6) to cleanly handle URL path definitions and dynamic view transitions. Reference: Navigation Structure (Header, Bottom Nav, Hamburger Menu, FAB) Dependency: Initialize React Vite Application

Step 76 Group 19: Global Router & Protected Route Guards Phase 10: App Shell & Routing Core Step 76: Define Core View Paths Description: Registers all top-level application URL definitions mapping directly to the Dashboard, Animal Master, Reports, Alerts, and Settings view components. Reference: Navigation Structure (Header, Bottom Nav, Hamburger Menu, FAB) Dependency: Initialize Global Routing Engine

Step 77 Group 19: Global Router & Protected Route Guards Phase 10: App Shell & Routing Core Step 77: Implement Authentication Route Guard Description: Wraps protected application routes in a security component, automatically intercepting unauthenticated users and redirecting them to the login or onboarding screens. Reference: User Authentication (3 login methods), 15.0 Onboarding Strategy Dependency: Define Core View Paths

Step 78 Group 19: Global Router & Protected Route Guards Phase 10: App Shell & Routing Core Step 78: Build 404 & Error Fallback Views Description: Creates resilient fallback UI components to catch undefined route navigations and render boundary crash loops, ensuring the application shell never completely fails visually. Reference: Navigation Structure (Header, Bottom Nav, Hamburger Menu, FAB) Dependency: Initialize Global Routing Engine

Step 79 Group 20: Bottom Navigation & Hamburger Drawer Layout Phase 10: App Shell & Routing Core Step 79: Construct Fixed Application Header Description: Builds the primary static top bar defined at exactly 60px height. Houses the left-aligned Hamburger icon, central App Logo, and right-aligned Notification indicators. Reference: Navigation Structure, Header (Fixed Position) Dependency: Define Core View Paths

Step 80 Group 20: Bottom Navigation & Hamburger Drawer Layout Phase 10: App Shell & Routing Core Step 80: Implement Contextual Breadcrumb Trails Description: Adds dynamic secondary routing text into the header area that visually updates based on the user's route depth (e.g., Back Arrow coupled with parent entity name). Reference: Breadcrumb Navigation, Contextual Header Text Dependency: Construct Fixed Application Header

Step 81 Group 20: Bottom Navigation & Hamburger Drawer Layout Phase 10: App Shell & Routing Core Step 81: Build Primary Bottom Navigation Bar Description: Constructs the core 5-tab footer interface (Dashboard, Animals, Records, Alerts, Settings) serving as the main mobile interaction anchor. Reference: 5-Tab Bottom Navigation Structure Dependency: Define Core View Paths

Step 82 Group 20: Bottom Navigation & Hamburger Drawer Layout Phase 10: App Shell & Routing Core Step 82: Implement Slide-In Hamburger Drawer Description: Creates the off-canvas side drawer navigation menu housing secondary administrative links, active user profile summaries, and manual backup trigger controls. Reference: Hamburger Menu Icon opens slide-in drawer Dependency: Construct Fixed Application Header

Step 83 Group 20: Bottom Navigation & Hamburger Drawer Layout Phase 10: App Shell & Routing Core Step 83: Assemble the Master App Shell Description: Composes the configured Router, Header, Bottom Navigation, FAB Context, and Main Content Area into the single unified root application layout hierarchy. Reference: Navigation Structure (Header, Bottom Nav, Hamburger Menu, FAB) Dependency: Build Primary Bottom Navigation Bar

Step 84 Group 21: Media Capture & Image Compression Pipeline Phase 11: Core Utilities & Hardware APIs Step 84: Initialize Native Camera Invoker Description: Implements the standard HTML5 media capture attributes coupled with wrapper logic to securely request and invoke the mobile device's camera. Reference: 4.1 Input Ingestion Methods, Camera OCR Dependency: Initialize React Vite Application

Step 85 Group 21: Media Capture & Image Compression Pipeline Phase 11: Core Utilities & Hardware APIs Step 85: Build File Selection Handler Description: Creates a fallback selection utility allowing farmers to pick pre-existing images directly from their device gallery instead of being forced into live camera capture. Reference: Camera OCR (Gemini Vision API) Dependency: Initialize Native Camera Invoker

Step 86 Group 21: Media Capture & Image Compression Pipeline Phase 11: Core Utilities & Hardware APIs Step 86: Construct Client-Side Canvas Compressor Description: Implements an HTML Canvas transformation engine that intercepts raw high-megapixel images and forcibly downsizes their resolution to drastically reduce file payload weight. Reference: 4.1 Input Ingestion Methods, 95% native client-side canvas compression process Dependency: Initialize Native Camera Invoker

Step 87 Group 21: Media Capture & Image Compression Pipeline Phase 11: Core Utilities & Hardware APIs Step 87: Implement File Size Enforcement Checks Description: Creates a validation interceptor that categorically blocks image uploads exceeding predefined byte thresholds to protect thin 2G connections and backend storage limits. Reference: 95% native client-side canvas compression process Dependency: Construct Client-Side Canvas Compressor

Step 88 Group 21: Media Capture & Image Compression Pipeline Phase 11: Core Utilities & Hardware APIs Step 88: Build Blob Storage Converter Description: Provides a utility to serialize the compressed canvas image outputs into format-specific Blob or Base64 payloads necessary for Dexie caching and Firebase transit. Reference: Camera OCR (Gemini Vision API) Dependency: Construct Client-Side Canvas Compressor

Step 89 Group 22: Geolocation & Local Storage Handlers Phase 11: Core Utilities & Hardware APIs Step 89: Implement Native Geolocation Hook Description: Wraps the browser's Geolocation API to fetch GPS coordinates cleanly, including comprehensive handlers for permission requests and denial fallbacks. Reference: Configuration Details, Permissions: Camera, Storage, Location, Internet Dependency: Initialize React Vite Application

Step 90 Group 22: Geolocation & Local Storage Handlers Phase 11: Core Utilities & Hardware APIs Step 90: Build Local Storage KV Wrapper Description: Creates a lightweight, strictly typed utility for managing simple Key-Value user preferences (e.g., dismissed tooltips) that exist outside the complex Dexie schema. Reference: Dashboard Customization Preferences Dependency: Initialize React Vite Application

Step 91 Group 22: Geolocation & Local Storage Handlers Phase 11: Core Utilities & Hardware APIs Step 91: Develop App-Level Permissions Engine Description: Implements a centralized React state manager actively tracking which specific hardware capabilities (Camera, Location) have been granted or permanently denied by the OS. Reference: Configuration Details, Permissions: Camera, Storage, Location, Internet Dependency: Implement Native Geolocation Hook

Step 92 Group 22: Geolocation & Local Storage Handlers Phase 11: Core Utilities & Hardware APIs Step 92: Build Permission Request UI Modals Description: Constructs the user-friendly, localized explanation dialog overlays displayed immediately prior to firing the harsh native system-level permission prompts. Reference: Configuration Details, Permissions: Camera, Storage, Location, Internet Dependency: Develop App-Level Permissions Engine

Step 93 Group 23: MiniSearch In-Memory Engine Setup Phase 12: Search Engine & Transliteration Step 93: Install MiniSearch Library Description: Integrates the lightweight MiniSearch client-side library to provide instant, offline full-text search capabilities across datasets without backend roundtrips. Reference: Client-side search: MiniSearch with transliteration Dependency: Initialize React Vite Application

Step 94 Group 23: MiniSearch In-Memory Engine Setup Phase 12: Search Engine & Transliteration Step 94: Initialize the Search Engine Instance Description: Configures the core MiniSearch instance parameters, explicitly defining the indexed searchable fields such as animal\_name, tag\_id, and transaction\_category. Reference: Client-side search: MiniSearch with transliteration Dependency: Install MiniSearch Library

Step 95 Group 23: MiniSearch In-Memory Engine Setup Phase 12: Search Engine & Transliteration Step 95: Build Search Document Populator Description: Creates a background sync utility that reads core entities directly from Dexie.js and loads them into the fast MiniSearch memory index during application startup. Reference: Client-side search: MiniSearch with transliteration Dependency: Initialize the Search Engine Instance

Step 96 Group 23: MiniSearch In-Memory Engine Setup Phase 12: Search Engine & Transliteration Step 96: Implement the Search Header Component Description: Constructs the global, persistent search bar UI overlay that expands from the magnifying glass icon positioned inside the application's top navigation header. Reference: Search Icon opens global search overlay Dependency: Build Search Document Populator

Step 97 Group 24: Cross-Script Phonetic Search Processors Phase 12: Search Engine & Transliteration Step 97: Build Transliteration Mapping Utility Description: Implements a phonetic conversion dictionary mapping that intelligently bridges native Gujarati and Hindi characters directly to their English phonetic equivalents. Reference: Client-side search: MiniSearch with transliteration Dependency: Install MiniSearch Library

Step 98 Group 24: Cross-Script Phonetic Search Processors Phase 12: Search Engine & Transliteration Step 98: Integrate Phonetic Middleware into MiniSearch Description: Hooks the transliteration utility into the MiniSearch tokenizer so that mixed-script inputs (e.g., "Bhairavi" and "ભૈરવી") are processed and indexed identically. Reference: Client-side search: MiniSearch with transliteration Dependency: Build Transliteration Mapping Utility

Step 99 Group 24: Cross-Script Phonetic Search Processors Phase 12: Search Engine & Transliteration Step 99: Implement Fuzzy Matching Parameters Description: Configures the search engine to natively tolerate minor spelling deviations and keystroke typos, a critical requirement for serving low-literacy user segments. Reference: Fuzzy Matching Logic Dependency: Integrate Phonetic Middleware into MiniSearch

Step 100 Group 24: Cross-Script Phonetic Search Processors Phase 12: Search Engine & Transliteration Step 100: Build Real-Time Search Results Dropdown Description: Creates the UI dropdown component that surfaces and highlights auto-completed search results dynamically in real-time as the user inputs characters. Reference: Quick Search & Autocomplete Dependency: Implement the Search Header Component

**User**: Continue

**Gemini**: Step 101 Group 25: Animal Entity Models & Zod Schemas Phase 13: Animal Master Module - Schema & State Step 101: Define Base Animal Zod Schema Description: Creates the core Zod validation schema representing a single `animal` entity. Enforces required strings (id, name, tag\_id), enums (species, gender), and numeric constraints for age estimation. Reference: 29. ADD ANIMAL FORM (Quick vs Detailed), Database Schema Version 3.2.0 Dependency: Integrate Zod Schema Resolver

Step 102 Group 25: Animal Entity Models & Zod Schemas Phase 13: Animal Master Module - Schema & State Step 102: Define Production Stage Sub-Schema Description: Extends the core animal schema with conditional validation logic, ensuring properties like `lactation_number` and `production_stage` (Milking/Dry/Heifer) are strictly validated only if the `gender` is Female. Reference: 29. ADD ANIMAL FORM (Quick vs Detailed), Strict Business Logic Dependency: Define Base Animal Zod Schema

Step 103 Group 26: Classification & Identifiers Systems Phase 13: Animal Master Module - Schema & State Step 103: Implement Tag ID Deduplication Hook Description: Builds an asynchronous validation hook attached to the Tag ID input field. It quietly queries the local Dexie.js database during typing to immediately warn users if they enter a duplicate ear tag number. Reference: Component Library II (Inputs & Forms), Strict Business Logic Dependency: Define Base Animal Zod Schema

Step 104 Group 26: Classification & Identifiers Systems Phase 13: Animal Master Module - Schema & State Step 104: Create Species-Breed Taxonomy Map Description: Constructs a hierarchical JSON mapping utility linking the root Species (Cow/Buffalo) to their respective common local breeds (e.g., Cow -> Gir, Kankrej; Buffalo -> Murrah, Mehsana), updating the Breed dropdown dynamically. Reference: 29.3 Step 2: Biology (The "What") Dependency: Define Base Animal Zod Schema

Step 105 Group 27: Quick Entry vs Detailed Form Logic Phase 14: Animal Master - Creation & Editing Step 105: Build Quick Entry Animal Form Description: Constructs the minimal, single-column data entry view requesting only critical fields (Tag, Name, Species, Gender, Production Stage) to allow a farmer to rapidly onboard an animal within 10 seconds. Reference: 29. ADD ANIMAL FORM (Quick vs Detailed), Quick Entry (left) Dependency: Define Base Animal Zod Schema

Step 106 Group 27: Quick Entry vs Detailed Form Logic Phase 14: Animal Master - Creation & Editing Step 106: Implement the Detailed Expansion Toggle Description: Creates the UI switch ("Show Advanced Options") within the Add Animal form that, when tapped, un-hides secondary optional fields including Purchase Price, Sire/Dam ID, and specific Date of Birth calculations. Reference: 29. ADD ANIMAL FORM (Quick vs Detailed), Detailed Entry (right) Dependency: Build Quick Entry Animal Form

Step 107 Group 28: Purchased Animal Grace Period Handling Phase 14: Animal Master - Creation & Editing Step 107: Implement Purchase Price to Ledger Link Description: Programs the form submission handler to intercept inputs containing a `purchase_price`. It automatically spawns a secondary background mutation that writes a linked 'Livestock Asset' entry directly into the `financial_transactions` table. Reference: 29. ADD ANIMAL FORM (Quick vs Detailed), Zero-Friction Setup Dependency: Implement the Detailed Expansion Toggle

Step 108 Group 28: Purchased Animal Grace Period Handling Phase 14: Animal Master - Creation & Editing Step 108: Configure Grandfathered Records Grace Logic Description: Implements a specific data bypass flag allowing newly created adult animals to be registered as "Milking" or "Pregnant" immediately, skipping the standard chronological checks that normally block such statuses for newborn calves. Reference: Grandfathered Records Data Entry, Category A: Time-Bound Validation Dependency: Implement the Detailed Expansion Toggle

Step 109 Group 29: Individual Animal Profile Screen Phase 15: Animal Profile & Timeline Engine Step 109: Construct Profile Header Component Description: Builds the dense top-level view of the Individual Animal Profile (IAP). Renders the animal's Name, Tag ID, primary Status Chip (e.g., Active/Milking), Age, and Breed in a compact, highly visible summary card. Reference: Header Design (Compact with Stats - Option B), Individual Animal Profile (IAP) - Screen 3 Dependency: Define Base Animal Zod Schema

Step 110 Group 29: Individual Animal Profile Screen Phase 15: Animal Profile & Timeline Engine Step 110: Implement Profile Tab Navigation Description: Creates the sticky horizontal tab bar below the profile header, allowing users to swipe seamlessly between four distinct data views: Timeline, Milk, Breeding, and Health. Reference: 30.5 The Tabbed View (Deep Data) Dependency: Construct Profile Header Component

Step 111 Group 30: Activity Timeline Aggregator Phase 15: Animal Profile & Timeline Engine Step 111: Build Timeline Query Aggregator Description: Develops a unified Dexie.js query hook that simultaneously fetches records from `breeding_records`, `health_records`, and `milk_records` for a specific `animal_id`, merging and sorting them chronologically into a single array. Reference: 31.1 The "Story" of the Cow Dependency: Implement Profile Tab Navigation

Step 112 Group 30: Activity Timeline Aggregator Phase 15: Animal Profile & Timeline Engine Step 112: Construct Timeline Feed UI Description: Renders the aggregated activity array as a vertical chronological feed. Each event item utilizes specific iconography and color coding (e.g., Blue for AI, Green for Calving, Red for Treatment) to visualize the animal's life history. Reference: 31.1 The "Story" of the Cow Dependency: Build Timeline Query Aggregator

Step 113 Group 31: Animal List View & Virtual Scrolling Phase 16: Herd Organization & List Views Step 113: Implement Animal Roster Data Fetcher Description: Creates the primary Dexie query hook retrieving all non-archived entities from the `animals` table, applying the default sort parameter (Status: Critical/Attention First). Reference: 60. The 5-Tab Bottom Navigation, Animals (Herd): List of all cattle Dependency: Define Core Tables

Step 114 Group 31: Animal List View & Virtual Scrolling Phase 16: Herd Organization & List Views Step 114: Integrate Virtualized List Component Description: Wraps the Animal List view in a virtual scrolling library (like react-window). Ensures that only the visible rows are rendered into the DOM, maintaining 60fps scrolling performance even for farms with 200+ animal records. Reference: Component Library II (Inputs & Forms), Infinite Scroll Dependency: Implement Animal Roster Data Fetcher

Step 115 Group 32: Custom Herd Groups & Tag Management Phase 16: Herd Organization & List Views Step 115: Build Filter & Sort Drawer Description: Constructs the slide-up bottom sheet allowing farmers to dynamically filter the active Animal List based on Species, specific Production Stage (e.g., Show only Dry cows), or custom sorting parameters. Reference: 29. ADD ANIMAL FORM (Quick vs Detailed) Dependency: Integrate Virtualized List Component

Step 116 Group 32: Custom Herd Groups & Tag Management Phase 16: Herd Organization & List Views Step 116: Implement Batch Action Context Menu Description: Adds a selection state layer enabling the user to long-press to select multiple animals. Reveals a contextual header bar to execute mass operations (like bulk vaccination) against the selected group. Reference: 9.4 Contextual Actions, Long Press Menu Dependency: Build Filter & Sort Drawer

Step 117 Group 33: Sold, Deceased & Transferred Transitions Phase 17: Animal Status Operations Step 117: Create Status Transition Modal Description: Builds the specific action dialog invoked when marking an animal as "Sold", "Deceased", or "Transferred". The UI enforces the collection of a mandatory date and an optional transition note. Reference: Animal Status Management, Sold, Deceased Transitions Dependency: Construct Profile Header Component

Step 118 Group 33: Sold, Deceased & Transferred Transitions Phase 17: Animal Status Operations Step 118: Implement Soft Delete Data Preservation Description: Programs the transition logic to set the `is_active` flag to false. Enforces the strict rule that all historical data (health, breeding, offspring) remains permanently linked and accessible despite the animal no longer appearing in active rosters. Reference: 5. Data Preservation, Core Principle: Complete historical data remains linked Dependency: Create Status Transition Modal

Step 119 Group 34: Grandfathered Records Data Entry Phase 17: Animal Status Operations Step 119: Build Grandfathered Lactation Initializer Description: Creates the specific bypass UI allowing a farmer adding an older cow to manually define its current Lactation Number, forcing the system to accept this integer as the baseline without requiring previous calving records. Reference: Grandfathered Records Data Entry Dependency: Create Status Transition Modal

Step 120 Group 34: Grandfathered Records Data Entry Phase 17: Animal Status Operations Step 120: Implement Historical Synchronization Hook Description: Ensures that when a grandfathered parameter is set (e.g., marking a cow 6 months pregnant upon app setup), the system instantly reverse-calculates and logs a synthetic, hidden "estimated AI date" into the timeline to satisfy chronologic validation rules. Reference: Grandfathered Records Data Entry Dependency: Build Grandfathered Lactation Initializer

Step 121 Group 35: Category A & B (Biological/Sequential) Rules Phase 18: Validation Rules - Biological Hard Blocks Step 121: Implement Biological Age Validators Description: Programs the strict client-side validation logic that blocks logically impossible chronological actions (e.g., throwing an error if a user attempts to log an Insemination for a female animal whose calculated age is under 12 months). Reference: Category A: Time-Bound Validation, Biological Hard Blocks Dependency: Implement Form Error Highlighting

Step 122 Group 35: Category A & B (Biological/Sequential) Rules Phase 18: Validation Rules - Biological Hard Blocks Step 122: Implement Gender Constraint Validators Description: Develops the explicit rules engine guaranteeing that specific form pathways (Heat, AI, Calving, Milk Recording) are hard-blocked and invisible if the target entity's `gender` property evaluates to "Male". Reference: Category A: Time-Bound Validation Dependency: Implement Biological Age Validators

Step 123 Group 36: Category E (Duplicate Prevention) Rules Phase 18: Validation Rules - Biological Hard Blocks Step 123: Build Event Duplication Interceptor Description: Creates the background pre-flight check that queries Dexie.js for identical event types on the same date. If a user tries to log "Heat" twice for the same cow on the same day, the interceptor blocks the save and surfaces a localized duplicate warning. Reference: Category E: Duplicate Prevention Dependency: Implement Biological Age Validators

Step 124 Group 36: Category E (Duplicate Prevention) Rules Phase 18: Validation Rules - Biological Hard Blocks Step 124: Implement Fuzzy Date Collision Warning Description: Enhances the duplication interceptor to detect logical overlaps (e.g., attempting to log an AI event 2 days after a confirmed Pregnancy Diagnosis), triggering a soft-warning "Status Mismatch Detected" dialog requiring manual confirmation to proceed. Reference: Two-step intelligent handling: Step 1 - Auto-Correct Prompt Dependency: Build Event Duplication Interceptor

Step 125 Group 37: Heat Cycle Logging & Prediction Engine Phase 19: Breeding System - Base Records Step 125: Construct Heat Observation Form Description: Builds the specific data entry view for logging estrus. Includes required date input and optional dropdowns for sign types (e.g., Mucus discharge, Bellowing) and associated AI technician notes. Reference: Breeding: Cycle history (Heat -> AI -> PD -> Calving) Dependency: Build Reusable Input Primitives

Step 126 Group 37: Heat Cycle Logging & Prediction Engine Phase 19: Breeding System - Base Records Step 126: Implement 21-Day Cycle Predictor Description: Develops the background calculation hook that, immediately upon saving a Heat record, computes a 21-day forward projection and schedules a localized "Expected Heat" prediction entity into the Timeline's "Upcoming" section. Reference: 31.4 The "Future" Section (Predictive UX) Dependency: Construct Heat Observation Form

Step 127 Group 38: Artificial Insemination (AI) Form Logic Phase 19: Breeding System - Base Records Step 127: Build Artificial Insemination (AI) Form Description: Constructs the AI recording UI. Collects mandatory date and bull details (Semen Straw ID/Bull Name), integrating with the "Fat Finger" UI spacing constraints for rapid barn use. Reference: The Action (Breeding), The Artificial Insemination (AI) Form Dependency: Construct Heat Observation Form

Step 128 Group 38: Artificial Insemination (AI) Form Logic Phase 19: Breeding System - Base Records Step 128: Implement Post-AI State Mutations Description: Programs the submission logic to explicitly retain the animal's status as "Open" (available for re-breeding if failed) while silently scheduling the Pregnancy Diagnosis (PD) check alert exactly 75 days in the future. Reference: AI Recording Behavior, System sets PD test reminder Dependency: Build Artificial Insemination (AI) Form

Step 129 Group 39: Pregnancy Diagnosis (PD) Calculations Phase 20: Breeding System - Advanced Tracking Step 129: Construct PD Result Form Description: Builds the boolean (Positive/Negative) Pregnancy Diagnosis input interface. Upon selection, dynamically surfaces secondary inputs (e.g., Estimated Calving Date confirmation if Positive, Reason for Failure if Negative). Reference: PD TEST POSITIVE, PD TEST NEGATIVE Dependency: Build Artificial Insemination (AI) Form

Step 130 Group 39: Pregnancy Diagnosis (PD) Calculations Phase 20: Breeding System - Advanced Tracking Step 130: Implement Positive PD State Transitions Description: Programs the logic executed upon a Positive PD result: Strips the "Open" status, applies the "Pregnant" status chip globally, calculates the final Calving Date (Cow: 280d, Buffalo: 310d), and schedules the 3-Phase Dry Off alert. Reference: PD TEST POSITIVE, Set Dry Off reminder (75 days cow, 90 days buffalo) Dependency: Construct PD Result Form

Step 131 Group 40: AI-to-Heat Backward Linking Logic Phase 20: Breeding System - Advanced Tracking Step 131: Build Automatic Heat Failure Mapper Description: Implements the background logic rule: If a new Heat event is logged 18+ days *after* an existing AI record, the system automatically locates the previous AI record, marks it as "FAILED", and sets its linked PD result to "Negative". Reference: HEAT RETURN (18+ days after AI), Auto-mark previous AI as FAILED Dependency: Implement Post-AI State Mutations

Step 132 Group 40: AI-to-Heat Backward Linking Logic Phase 20: Breeding System - Advanced Tracking Step 132: Implement Implicit Heat Reverse-Generation Description: Programs the "Backward Linking" logic: If an AI is logged today but no Heat was recorded in the past 48 hours, the system generates an implicit, silent Heat record timestamped simultaneously with the AI to maintain continuous chronological lineage. Reference: The "Backward Linking" logic Dependency: Build Automatic Heat Failure Mapper

Step 133 Group 41: Calving Record Form & Auto-Updates Phase 21: Calving & Neonatal Module Step 133: Construct Calving Event Form Description: Builds the parturition data entry UI. Collects mandatory details: Delivery Date, Delivery Type (Normal/Assisted), Calf Gender, and Calf Status (Alive/Stillborn). Reference: Calving Event, POST-CALVING AUTO-UPDATES Dependency: Construct PD Result Form

Step 134 Group 41: Calving Record Form & Auto-Updates Phase 21: Calving & Neonatal Module Step 134: Implement Post-Calving State Transitions Description: Programs the state logic executed upon calving: Increments Lactation Number, forces Production Stage to "Milking", clears "Pregnant" and "Dry" flags, and initiates a hidden 60-day countdown before automatically re-applying the "Open" (ready to breed) status. Reference: POST-CALVING AUTO-UPDATES, After 60 days: Auto-adds Open stage Dependency: Construct Calving Event Form

Step 135 Group 42: Calf Entity Auto-Generation Rules Phase 21: Calving & Neonatal Module Step 135: Implement Linked Calf Auto-Creation Description: Develops the automation hook that triggers when a living calf is recorded. It automatically spawns a brand new `animal` entity in Dexie.js, hard-linking its `dam_id` to the mother, and assigning a temporary placeholder Tag ID. Reference: Offspring records (animal remains as parent reference) Dependency: Implement Post-Calving State Transitions

Step 136 Group 42: Calf Entity Auto-Generation Rules Phase 21: Calving & Neonatal Module Step 136: Configure Neonatal Alert Scheduling Description: Programs the newly generated calf entity to immediately inject the standard neonatal health protocols (e.g., Day 15 Deworming, Day 30 Dehorning) into the global Alert Notification Engine. Reference: Auto-Stop Behavior: At 150 Days (5 Months) Dependency: Implement Linked Calf Auto-Creation

Step 137 Group 43: Lactation Stage Auto-Transitions Phase 22: Lactation & Production States Step 137: Build Days In Milk (DIM) Calculator Description: Creates a centralized utility function that dynamically computes the exact "Days In Milk" integer for any animal actively in the "Milking" stage, calculating the delta between the current timestamp and their most recent calving date. Reference: POST-CALVING AUTO-UPDATES, Days in Milk resets to 0 Dependency: Implement Post-Calving State Transitions

Step 138 Group 43: Lactation Stage Auto-Transitions Phase 22: Lactation & Production States Step 138: Implement Heifer-to-Adult Upgrade Logic Description: Adds the specific conditional hook to the Calving transition flow ensuring that if the mother's current classification was "Heifer", the system permanently upgrades her core classification array to "Adult (Cow/Buffalo)" upon her first successful delivery. Reference: POST-CALVING AUTO-UPDATES, If Heifer: Upgrades to Adult Dependency: Build Days In Milk (DIM) Calculator

Step 139 Group 44: Lactation-Based Age Estimation Checks Phase 22: Lactation & Production States Step 139: Build Lactation Validation Interceptor Description: Implements a logical check during Grandfathered Entry: If a farmer inputs "Lactation 4" but estimates the animal's age as "2 Years", the form rejects the save, enforcing the biological reality that 4 lactations require a minimum age profile. Reference: Biological Hard Blocks Dependency: Implement Heifer-to-Adult Upgrade Logic

Step 140 Group 44: Lactation-Based Age Estimation Checks Phase 22: Lactation & Production States Step 140: Construct Barren Status UI Toggle Description: Creates the manual override interface allowing the farmer to explicitly flag a non-pregnant, non-milking adult female as "BARREN", suspending all predictive AI breeding loops and removing her from standard cycle alerts. Reference: BARREN, Manual status set by farmer Dependency: Build Lactation Validation Interceptor

Step 141 Group 45: 3-Phase Dry Period Lifecycle Handlers Phase 23: Dry Period Alert System Step 141: Implement Phase 1 Dry Preparation Alert Description: Develops the logic generating the "Preparation" alert exactly 15 days prior to the calculated optimal Drying Date, surfacing actionable advice regarding nutritional changes and reduced milking frequency. Reference: Phase 1 Preparation, 17-16 days Dependency: Implement Positive PD State Transitions

Step 142 Group 45: 3-Phase Dry Period Lifecycle Handlers Phase 23: Dry Period Alert System Step 142: Implement Phase 2 Drying Process Alert Description: Configures the critical 15-day countdown alert indicating the active drying window. Ensures this alert reappears persistently even if initially dismissed, reflecting its high biological priority. Reference: Phase 2 Drying Process, 15 days to 0 days Dependency: Implement Phase 1 Dry Preparation Alert

Step 143 Group 46: Dry Confirmed Validation & UI Blocks Phase 23: Dry Period Alert System Step 143: Implement Phase 3 Dry Confirmation Trigger Description: Builds the final confirmation state that executes precisely on the Drying Date. Upon user confirmation, updates the animal's `production_stage` from "Milking" to "Dry" and sets the `is_milking` boolean to false. Reference: At Drying Date Calculated: production\_stage changes Dependency: Implement Phase 2 Drying Process Alert

Step 144 Group 46: Dry Confirmed Validation & UI Blocks Phase 23: Dry Period Alert System Step 144: Construct Dry Status Milk-Block UI Description: Integrates a cross-module hard block preventing the farmer from successfully inputting any Daily Milk Yield data for an animal currently bearing the "Dry" status chip, preventing conflicting ledger entries. Reference: Two-step intelligent handling: Step 1 - Auto-Correct Prompt Dependency: Implement Phase 3 Dry Confirmation Trigger

Step 145 Group 47: Edge ML Speech Recognition Triggers Phase 24: Voice-First Input Integration Step 145: Initialize Native SpeechRecognizer Hooks Description: Constructs the React wrapper interfacing with the browser's Web Speech API (or native Android bridging), requesting microphone permissions and initializing the on-device transcription engine. Reference: Edge ML handles basic voice input offline Dependency: Develop App-Level Permissions Engine

Step 146 Group 47: Edge ML Speech Recognition Triggers Phase 24: Voice-First Input Integration Step 146: Build Voice Input State Machine Description: Develops the global visual UI overlay managing the audio session. Maps and renders the three distinct states: Inactive (Hidden), Listening (Pulsing Microphone Icon), and Processing (Spinner). Reference: 12.1 Voice Input States Dependency: Initialize Native SpeechRecognizer Hooks

Step 147 Group 48: Voice-to-Text Offline Form Population Phase 24: Voice-First Input Integration Step 147: Implement Push-to-Talk Gesture Control Description: Connects the microphone FAB to a long-press gesture handler. The system records audio only while the farmer physically holds the button down, automatically concluding the session upon release. Reference: Voice Input Modes: 1. Push-to-Talk (Default) Dependency: Build Voice Input State Machine

Step 148 Group 48: Voice-to-Text Offline Form Population Phase 24: Voice-First Input Integration Step 148: Build Field-Level NLP Text Mapping Description: Creates the basic parsing utility that takes the raw native language text string (e.g., "Ganga ka doodh paanch liter") and maps extracted numeric entities directly into the active form's input state. Reference: Voice-to-Text Offline Form Population Dependency: Implement Push-to-Talk Gesture Control

Step 149 Group 49: Health Registry Schema & Form Validation Phase 25: Health & Veterinary Module Base Step 149: Define Health Record Zod Schema Description: Establishes the `health_records` validation schema. Enforces required relational `animal_id`, treatment dates, categorized illness types, and optional practitioner notes. Reference: 5. Data Preservation, Health records Dependency: Integrate Zod Schema Resolver

Step 150 Group 49: Health Registry Schema & Form Validation Phase 25: Health & Veterinary Module Base Step 150: Build Unified Medical UI Shell Description: Constructs the parent interface housing all health-related data entry points, structurally separating acute illness treatments from routine preventive compliance logging (Vaccines/Deworming). Reference: 30.5 The Tabbed View (Deep Data) Dependency: Define Health Record Zod Schema

Step 151 Group 50: Medical Treatment Logging System Phase 25: Health & Veterinary Module Base Step 151: Implement Acute Treatment Form Description: Builds the data capture view for specific illnesses. Includes inputs for Diagnosis/Symptoms, Date of Intervention, Medicine Used (Optional), and Current Status (Under Treatment/Recovered/Chronic). Reference: Health issues require recovery status if marking complete Dependency: Build Unified Medical UI Shell

Step 152 Group 50: Medical Treatment Logging System Phase 25: Health & Veterinary Module Base Step 152: Configure Long-Term Treatment Review Alert Description: Programs a background chron-job that monitors any health record stalled in the "Under Treatment" state for >14 days without an update, automatically surfacing a review prompt to the user. Reference: Alert Type 13: Long-term Treatment Review Dependency: Implement Acute Treatment Form

Step 153 Group 51: Vaccination Scheduling & Batch Forms Phase 26: Preventive Health Systems Step 153: Construct Batch Action Health Modal Description: Implements the bulk-action UI triggered from the Herd List view. Allows the farmer to log a single vaccination or deworming event and simultaneously map it to multiple selected animal IDs in one operation. Reference: C. Batch Action Modal Dependency: Implement Batch Action Context Menu

Step 154 Group 51: Vaccination Scheduling & Batch Forms Phase 26: Preventive Health Systems Step 154: Build Vaccination Specific Form Description: Creates the specialized form tailored for vaccine administration. Collects the Vaccine Type (e.g., FMD, Brucellosis), Date Performed, and an optional Repeat Interval utilized to schedule the next dose. Reference: Repeat Interval Field - Optional With Defaults Dependency: Construct Batch Action Health Modal

Step 155 Group 52: Deworming & Dehorning Protocols Phase 26: Preventive Health Systems Step 155: Implement Deworming Scheduler Description: Develops the routine background automation that calculates and registers the 90-day cyclic deworming alert reminders for all adult cattle across the active roster. Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Build Vaccination Specific Form

Step 156 Group 52: Deworming & Dehorning Protocols Phase 26: Preventive Health Systems Step 156: Configure Strict Dehorning Window Validations Description: Programs the age-gated dehorning alerts. Enforces a rule surfacing the alert during the safe window (4-8 weeks of age) and auto-terminating the prompt entirely once the calf exceeds 150 days, appending a veterinary warning. Reference: Auto-Stop Behavior: At 150 Days (5 Months) Dependency: Configure Neonatal Alert Scheduling

Step 157 Group 53: Milk Withdrawal Period Enforcement Phase 27: Compliance & Score Engines Step 157: Implement Medication Withdrawal Timer Description: Integrates a specific boolean toggle within the Acute Treatment form indicating "Milk Withdrawal Required". If selected, the system calculates a 72-hour (or custom) expiration timer blocking the milk from being sold. Reference: Health issues require recovery status if marking complete Dependency: Implement Acute Treatment Form

Step 158 Group 53: Milk Withdrawal Period Enforcement Phase 27: Compliance & Score Engines Step 158: Build Withdrawal Warning Visuals Description: Creates the stark red warning banner that overrides the standard Animal Profile header when a cow is under an active medication withdrawal phase, cautioning against mixing her yield into the cooperative supply. Reference: 9. Interaction Patterns, Validation Feedback Dependency: Implement Medication Withdrawal Timer

Step 159 Group 54: Automated Health Score Compilation Phase 27: Compliance & Score Engines Step 159: Develop the Health Score Algorithm Description: Programs a client-side mathematical index that evaluates the animal's timeline data (recent illnesses, vaccination gaps, current age) to generate a numeric "Health Score" (0-100) or qualitative grade. Reference: Health scoring display needed clarification Dependency: Build Timeline Query Aggregator

Step 160 Group 54: Automated Health Score Compilation Phase 27: Compliance & Score Engines Step 160: Construct Health Score UI Indicator Description: Builds the specific gauge or radial progress component embedded within the Health Tab, visualizing the computed health score alongside a localized, human-readable summary (e.g., "Excellent", "Needs Attention"). Reference: Health scoring display needed clarification Dependency: Develop the Health Score Algorithm

Step 161 Group 55: Local EVP Data Structures & Disclaimers Phase 28: Ethno-Veterinary Practices (EVP) Step 161: Configure the EVP Knowledge Schema Description: Establishes a read-only, statically bundled JSON dictionary containing localized, validated traditional Ethno-Veterinary herbal remedies mapping symptoms to regional plant-based treatments. Reference: Focus: Education, hand-holding, basic tips Dependency: Setup MVVM Directory Architecture

Step 162 Group 55: Local EVP Data Structures & Disclaimers Phase 28: Ethno-Veterinary Practices (EVP) Step 162: Implement Medical Liability Disclaimers Description: Builds the mandatory non-dismissible UI warning modal stating explicitly that EVP recommendations do not replace professional veterinary care, requiring a one-time acknowledgment from the user before rendering the remedies. Reference: Liability Disclaimers & Consent Flows Dependency: Configure the EVP Knowledge Schema

Step 163 Group 56: EVP Offline Knowledge Retrieval Phase 28: Ethno-Veterinary Practices (EVP) Step 163: Build the EVP Search Interface Description: Constructs a categorized, browsable index screen allowing the user to search the offline dictionary for specific symptoms (e.g., "Mastitis/Swelling") and read the associated herbal preparation instructions. Reference: Focus: Education, hand-holding, basic tips Dependency: Implement Medical Liability Disclaimers

Step 164 Group 56: EVP Offline Knowledge Retrieval Phase 28: Ethno-Veterinary Practices (EVP) Step 164: Integrate EVP Context into Treatment Forms Description: Hooks the EVP dictionary dynamically into the Acute Treatment Form, surfacing a subtle "View traditional remedy" shortcut button matching the selected diagnosis if an applicable localized treatment exists in the dataset. Reference: Focus: Education, hand-holding, basic tips Dependency: Build the EVP Search Interface

Step 165 Group 57: Milk Allocation Schema & Sessions Log Phase 29: Milk Production Module - Base Engine Step 165: Define Production Record Zod Schema Description: Creates the core validation schema for `production_records`. Mandates fields for `date`, `session` (Morning/Evening/Total), `total_volume`, and links directly to the farm entity or specific `animal_id`. Reference: 3.4 Production & Financials (The "Karma" - Cause & Effect) Dependency: Integrate Zod Schema Resolver

Step 166 Group 57: Milk Allocation Schema & Sessions Log Phase 29: Milk Production Module - Base Engine Step 166: Build the Milk Master Dashboard View Description: Constructs the primary interface accessed via the Bottom Navigation "Milk" or "Records" tab. It displays the active daily tally alongside buttons triggering new Morning, Evening, or Individual recording sessions. Reference: Milk production widget refreshed Dependency: Define Production Record Zod Schema

Step 167 Group 58: Sold-First Volume Reverse Calculations Phase 29: Milk Production Module - Base Engine Step 167: Implement Sold-First Financial Mapping Description: Programs the strict business logic separating "Yield" from "Sales". The system demands the user input the Sold Volume and Sold Price, instantly generating an uneditable `financial_transaction` asset directly linked to this specific milk record. Reference: This schema operationalizes your "Sold-First" rule Dependency: Build the Milk Master Dashboard View

Step 168 Group 58: Sold-First Volume Reverse Calculations Phase 29: Milk Production Module - Base Engine Step 168: Implement Home Consumption Delta Description: Develops the secondary mathematical hook. After inputting Total Yield and Sold Yield, the system automatically computes the remaining delta as "Home Consumption/Calf Feeding" volume, preventing impossible allocations. Reference: This schema operationalizes your "Sold-First" rule Dependency: Implement Sold-First Financial Mapping

Step 169 Group 59: Farm-Level Morning/Evening Entry Forms Phase 30: Manual Milk Entry System Step 169: Construct the Batch Herd Entry UI Description: Builds the rapid data-entry interface designed for bulk milk logging. Presents a simple list of all currently "Milking" cows, providing numeric input fields aligned in a single visible column for sub-3-minute completion. Reference: B3. Recording Workflow Examples Dependency: Implement Sold-First Financial Mapping

Step 170 Group 59: Farm-Level Morning/Evening Entry Forms Phase 30: Manual Milk Entry System Step 170: Implement the "Smart Defaults" Filler Description: Creates the pre-population logic that examines the previous day's recorded volumes and automatically pre-fills the Batch Herd Entry UI with those exact numeric values, requiring the user only to modify the deviations. Reference: Fills amounts for all 10 (takes 2-3 minutes with smart defaults) Dependency: Construct the Batch Herd Entry UI

Step 171 Group 60: Individual Animal Yield Capture UI Phase 30: Manual Milk Entry System Step 171: Build Individual Power-User Interface Description: Constructs the granular data entry modal accessible from a specific Animal's Profile. Allows power users to log exact Liters produced per session (Morning/Evening) specifically for that single cow, isolated from the bulk batch entry. Reference: Individual Animal Milk Tracking Feature Dependency: Build the Milk Master Dashboard View

Step 172 Group 60: Individual Animal Yield Capture UI Phase 30: Manual Milk Entry System Step 172: Implement Farm-Level Reconciliation Check Description: Programs a daily background validation task that sums all individual animal yields and checks for statistical deviation against the macroscopic Farm-Level cooperative receipt totals, flagging massive discrepancies. Reference: B7. Data Reconciliation with Farm-Level Dependency: Build Individual Power-User Interface

Step 173 Group 61: Camera Initialization & Receipt Capture Phase 31: Advanced Milk Inputs - OCR Pipeline Step 173: Integrate the Live Viewfinder UI Description: Extends the Native Camera Invoker to display a fullscreen viewfinder overlay, guiding the farmer with specific framing reticles to properly align a printed cooperative milk payment receipt for capture. Reference: 4.1 Input Ingestion Methods, Camera OCR Dependency: Initialize Native Camera Invoker

Step 174 Group 61: Camera Initialization & Receipt Capture Phase 31: Advanced Milk Inputs - OCR Pipeline Step 174: Implement Pre-Flight Image Validation Description: Builds a fast client-side check analyzing the captured frame for extreme blur or impossible contrast ratios before accepting the shot, preventing wasted AI processing cycles on illegible receipts. Reference: 104.8 Exception Handling & Edge Case Fallbacks, Complete OCR Failure Dependency: Integrate the Live Viewfinder UI

Step 175 Group 62: OCR Processing & UI Hydration Phase 31: Advanced Milk Inputs - OCR Pipeline Step 175: Construct the Loading Interstitial Screen Description: Develops the non-blocking UI state shown while the compressed receipt image is transmitted. Utilizes clear, localized text explaining that the AI is "reading the receipt" alongside a visual progress spinner. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Implement Pre-Flight Image Validation

Step 176 Group 62: OCR Processing & UI Hydration Phase 31: Advanced Milk Inputs - OCR Pipeline Step 176: Implement Partial Data Hydration Logic Description: Programs the callback handler evaluating the returned JSON payload. It populates legible fields (e.g., Volume, Fat%) directly into the Milk Record Form while explicitly highlighting missing or corrupted data in yellow to prompt manual correction. Reference: 104.8 Exception Handling & Edge Case Fallbacks, Partial Extraction Dependency: Construct the Loading Interstitial Screen

Step 177 Group 63: Cooperative SMS Parsing Regex Engine Phase 32: Advanced Milk Inputs - SMS Pipeline Step 177: Develop the SMS Regex Utility Description: Builds the complex array of Regular Expressions capable of detecting and extracting critical variables (Liters, FAT, SNF, Rate, Amount) from the unstructured string formats commonly used in Indian dairy cooperative SMS notifications. Reference: 4.1 Input Ingestion Methods Dependency: Setup MVVM Directory Architecture

Step 178 Group 63: Cooperative SMS Parsing Regex Engine Phase 32: Advanced Milk Inputs - SMS Pipeline Step 178: Build Regional Format Variations Description: Extends the Regex utility to support the specific syntactical quirks of the major local cooperatives (e.g., Amul, Banas), ensuring high extraction accuracy regardless of minor spacing or abbreviation differences. Reference: 4.1 Input Ingestion Methods Dependency: Develop the SMS Regex Utility

Step 179 Group 64: SMS Text Paste Dialog & Field Mapping Phase 32: Advanced Milk Inputs - SMS Pipeline Step 179: Construct the SMS Input Dialog Description: Creates the simple text-area interface where a user can manually paste an entire copied SMS message block directly into the application for immediate analysis. Reference: 4.1 Input Ingestion Methods Dependency: Develop the SMS Regex Utility

Step 180 Group 64: SMS Text Paste Dialog & Field Mapping Phase 32: Advanced Milk Inputs - SMS Pipeline Step 180: Implement Real-Time SMS Extraction Mapping Description: Programs the logic that actively parses the pasted text block on-the-fly, visually highlighting the extracted data points and automatically piping those values down into the underlying Milk Record schema fields. Reference: 4.1 Input Ingestion Methods Dependency: Construct the SMS Input Dialog

Step 181 Group 65: Double-Entry Bookkeeping Schema Structure Phase 33: Financial Ledger - Core Architecture Step 181: Define Financial Transaction Zod Schema Description: Establishes the rigid validation bounds for `financial_transactions`. Requires strict `transaction_type` (Income/Expense/Debt), a numeric `amount`, a precise timestamp, and a categorization ID. Reference: 14. FINANCIAL TRANSACTION SYSTEM Dependency: Integrate Zod Schema Resolver

Step 182 Group 65: Double-Entry Bookkeeping Schema Structure Phase 33: Financial Ledger - Core Architecture Step 182: Build Bookkeeping Integration Hooks Description: Constructs the utility functions ensuring every single production output (Milk Sold) and operational input (Medicine Used) generates an immutable corresponding record within the global financial ledger to prevent hidden costs. Reference: 14. FINANCIAL TRANSACTION SYSTEM Dependency: Define Financial Transaction Zod Schema

Step 183 Group 66: Master Income & Expense Categorization Phase 33: Financial Ledger - Core Architecture Step 183: Construct the Categorization Taxonomy Description: Implements the deep, multi-tiered JSON dictionary categorizing all possible financial actions into predefined rigid buckets (e.g., "Expense -> Feed & Fodder -> Green Fodder -> Maize"). Reference: 50.6.1 Hierarchical Tree View Dependency: Define Financial Transaction Zod Schema

Step 184 Group 66: Master Income & Expense Categorization Phase 33: Financial Ledger - Core Architecture Step 184: Build Category Leaf-Node Enforcer Description: Programs the selection logic prohibiting a user from assigning an expense to a generic parent category. The UI forces the user to drill down to the absolute terminal leaf-node before validating the choice. Reference: Selection Rule: A user *must* select a final leaf node category Dependency: Construct the Categorization Taxonomy

Step 185 Group 67: Expense & Revenue UI Interfaces Phase 34: Financial Transaction Forms Step 185: Construct the Core Transaction Modal Description: Builds the primary UI gateway for manual entry. Features massive touch targets for the numeric keypad, tabbed selection between Expense/Income/Debt, and a prominent Category selection trigger button. Reference: Category Selection Screen (Hierarchical UI) Dependency: Build Category Leaf-Node Enforcer

Step 186 Group 67: Expense & Revenue UI Interfaces Phase 34: Financial Transaction Forms Step 186: Implement the "Other - Specify" Trap Description: Develops the edge-case handling mechanism appending an "Other" option to the bottom of the taxonomy. If selected, dynamically reveals a required 50-character maximum text input to log the unrecognized expense type. Reference: 50.6.3 "Other - Specify" Protocol Dependency: Construct the Core Transaction Modal

Step 187 Group 68: Debt, Loan & Credit Handling Phase 34: Financial Transaction Forms Step 187: Build Credit/Debt specialized Fields Description: Extends the generic transaction form with specific parameters required when logging Debt/Loans. Captures critical secondary metrics like Principal Amount, Source (Bank/Family), and Expected Repayment timelines. Reference: Loan Recovery from Family, Loan Recovery from Farmers Dependency: Construct the Core Transaction Modal

Step 188 Group 68: Debt, Loan & Credit Handling Phase 34: Financial Transaction Forms Step 188: Implement Outstanding Payment Tally Description: Creates a centralized tracking query summing all pending accounts receivable (e.g., expected Cooperative milk checks) and accounts payable (e.g., feed store credit), rendering a live "Outstanding" metric on the Finance dashboard. Reference: 5. 📊 OUTSTANDING PAYMENTS Dependency: Build Credit/Debt specialized Fields

Step 189 Group 69: Polymorphic Animal/Batch Linkage Phase 35: Financial Association Logic Step 189: Develop Polymorphic Entity Linker Description: Implements the relation mechanism allowing a single generic expense record (e.g., Veterinary Treatment) to optionally bind directly to a specific `animal_id` to enable granular per-head profitability tracking later. Reference: 5. Data Preservation, Financial transactions linked to animal Dependency: Define Financial Transaction Zod Schema

Step 190 Group 69: Polymorphic Animal/Batch Linkage Phase 35: Financial Association Logic Step 190: Construct Batch Association Logic Description: Extends the Polymorphic Entity Linker to safely map bulk purchases (e.g., 500kg of Feed) across the entire active herd proportionally, splitting the financial burden equally rather than requiring manual division by the user. Reference: Construct Batch Action Health Modal Dependency: Develop Polymorphic Entity Linker

Step 191 Group 70: Financial Data Anonymization Handlers Phase 35: Financial Association Logic Step 191: Implement Cloud Anonymization Wrapper Description: Builds the specific pre-sync middleware function that intercepts all outbound financial transactions and selectively obfuscates sensitive identifying text strings while preserving the core mathematical integrity. Reference: 3.1.1 Core Objectives, Privilege Boundary Dependency: Implement Dual-Timestamp Payload Injection

Step 192 Group 70: Financial Data Anonymization Handlers Phase 35: Financial Association Logic Step 192: Build Secure Finance Verification Check Description: Programs a client-side integrity validation guaranteeing that total Income minus total Expenses perfectly matches the computed Net Profit figure before allowing the transaction batch to flush to the Firebase backend. Reference: 3.1.1 Core Objectives, Strict Calculation Boundary Dependency: Implement Cloud Anonymization Wrapper

Step 193 Group 71: 14-Type Universal Alert Generators Phase 36: Alert & Notification Engine Step 193: Establish the Global Alert Schema Description: Creates the local Dexie.js table specifically designed to house proactive system notifications. Mandates properties for `priority_level` (Red/Orange/Yellow), `due_date`, `animal_id`, and `alert_type_id`. Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Define Core Tables

Step 194 Group 71: 14-Type Universal Alert Generators Phase 36: Alert & Notification Engine Step 194: Implement Priority Color Progression Logic Description: Develops the dynamic rendering function that automatically escalates an alert's visual severity. As the due date approaches, the UI transitions from Yellow (Upcoming), to Orange (Due Today), and finally Red (Overdue). Reference: Alert Priority Color Progression Dependency: Establish the Global Alert Schema

Step 195 Group 72: Dismissible Alert Archiving System Phase 36: Alert & Notification Engine Step 195: Construct the Alert Archive Repository Description: Defines the `dismissed_alerts_archive` table utilized exclusively to store notifications the farmer chose to ignore, maintaining a strict audit trail of negligent actions. Reference: The "Paper Trail" for Dismissal Dependency: Establish the Global Alert Schema

Step 196 Group 72: Dismissible Alert Archiving System Phase 36: Alert & Notification Engine Step 196: Build the Dismissal Reason Dialog Description: Implements the modal intercepting an alert swipe-to-dismiss gesture. Forces the user to explicitly select a justification code (e.g., "Vaccine not available", "Animal sold") before the alert is permanently moved into the archive. Reference: The Record: Every dismissed alert is moved, Why: The mandatory reason code Dependency: Construct the Alert Archive Repository

Step 197 Group 72: Dismissible Alert Archiving System Phase 36: Alert & Notification Engine Step 197: Implement Badge Decrement & Clear Logic Description: Programs the notification icon behavior. The red unread counter dynamically decrements immediately upon the resolution or dismissal of an alert, accurately reflecting the remaining pending actions in real-time. Reference: Decrement (Reduce Count), Badge decreases: Count decrements by 1 immediately Dependency: Build the Dismissal Reason Dialog

Step 198 Group 72: Dismissible Alert Archiving System Phase 36: Alert & Notification Engine Step 198: Build Alert Reactivation Utility Description: Develops the administrative interface allowing a user to browse the Dismissed Alerts Archive and tap "Reactivate", pulling the notification out of cold storage, recalculating its color priority, and returning it to the active dashboard list. Reference: Wake Up Now (Snoozed Alerts), On Confirm: 1. Alert moved from archive to active alerts Dependency: Construct the Alert Archive Repository

Step 199 Group 73: Gemini API Middleware & Prompt Structures Phase 37: Gemini AI Integration Engine Step 199: Initialize Google AI SDK Client Description: Installs and configures the `@google/generative-ai` library into the workspace. Securely binds the API key stored in the environment variables to authenticate outbound inference requests. Reference: 1. Executive Summary & Architecture Overview, Gemini API Dependency: Configure Environment Variable Schema

Step 200 Group 73: Gemini API Middleware & Prompt Structures Phase 37: Gemini AI Integration Engine Step 200: Define the Base System Instruction Prompt Description: Authors the immutable core system prompt enforcing the AI's persona ("Visual Tutor/Agricultural Expert"), tone constraints (Empathetic, Native Gujarati), and strict boundaries against hallucinating unprovided farm data. Reference: System Instructions: Interactive Widget Architect, 3.5 AI Context Object (The "Summarizer") Dependency: Initialize Google AI SDK Client

**User**: Continue

**Gemini**: Step 201 Group 73: Gemini API Middleware & Prompt Structures Phase 37: Gemini AI Integration Engine Step 201: Build the Gemini API Fetch Wrapper Description: Implements the primary asynchronous JavaScript wrapper responsible for securely managing the network transport layer to the Google Gemini endpoint, including strict timeout configurations for 2G networks. Reference: 2.3 AI & Machine Learning Integration (Zero-Cost Strategy), Gemini API Middleware Dependency: Define the Base System Instruction Prompt

Step 202 Group 73: Gemini API Middleware & Prompt Structures Phase 37: Gemini AI Integration Engine Step 202: Implement JSON Response Parsing Logic Description: Constructs the strict response mapping logic that commands the Gemini model to output purely structured JSON payloads, parsing these structures immediately to prevent raw markdown strings from breaking the UI. Reference: 3.5 AI Context Object (The "Summarizer"), Strict Business Logic Dependency: Build the Gemini API Fetch Wrapper

Step 203 Group 73: Gemini API Middleware & Prompt Structures Phase 37: Gemini AI Integration Engine Step 203: Configure Error Fallbacks for Inference Failure Description: Programs the interceptor that catches AI hallucination states, malformed outputs, or network timeouts, safely aborting the request and rendering a localized "AI is currently unavailable" graceful fallback message. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Implement JSON Response Parsing Logic

Step 204 Group 74: Request Rate Limiting & Throttling Phase 37: Gemini AI Integration Engine Step 204: Build Local Storage API Call Counter Description: Initializes a persistent integer counter within localStorage that increments exclusively upon successful Gemini API invocations, resetting automatically at midnight to track the daily free-tier quota. Reference: Zero-Cost Strategy, 1,500 Requests/Day Free Tier limits Dependency: Configure Error Fallbacks for Inference Failure

Step 205 Group 74: Request Rate Limiting & Throttling Phase 37: Gemini AI Integration Engine Step 205: Implement Tiered Quota UI Indicators Description: Creates visual warning banners that surface inside the application shell when the local API counter breaches 80% (Warning) and 95% (Critical) of the daily 1,500 request threshold. Reference: Zero-Cost Strategy, 1,500 Requests/Day Free Tier limits Dependency: Build Local Storage API Call Counter

Step 206 Group 74: Request Rate Limiting & Throttling Phase 37: Gemini AI Integration Engine Step 206: Build Hard Request Blocker Description: Implements a strict circuit-breaker logic block within the API Fetch Wrapper that forcefully aborts any outbound AI network requests if the local counter indicates the daily limit has been exhausted. Reference: Economic Constraint: API execution costs are heavily monitored Dependency: Implement Tiered Quota UI Indicators

Step 207 Group 74: Request Rate Limiting & Throttling Phase 37: Gemini AI Integration Engine Step 207: Implement Exponential Backoff Retry Description: Develops a network retry utility utilizing exponential backoff logic specifically designed to handle and recover from HTTP 429 (Too Many Requests) or HTTP 503 (Service Unavailable) responses from Google's servers. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Build Hard Request Blocker

Step 208 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 208: Create Animal Context Serializer Description: Builds a precise Dexie.js query hook that extracts a specific animal's biological profile (Age, Status, Lactation, Days in Milk) and serializes it into a highly compressed, token-efficient JSON string. Reference: Retrieval-Augmented Generation (RAG), 3.5 AI Context Object (The "Summarizer") Dependency: Build Hard Request Blocker

Step 209 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 209: Build Farm-Level Financial Summary Extractor Description: Implements a fast local query aggregating the current month's macro Profit & Loss totals (Gross Income vs Gross Expenses), transforming the numbers into a dense string array for economic context injection. Reference: Retrieval-Augmented Generation (RAG) Dependency: Create Animal Context Serializer

Step 210 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 210: Implement Alert State Serializer Description: Constructs a utility function that pulls all currently active "Red" and "Orange" priority alerts from the local database, appending them to the AI's awareness pool to ground its answers in immediate operational realities. Reference: 3.5 AI Context Object (The "Summarizer") Dependency: Build Farm-Level Financial Summary Extractor

Step 211 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 211: Create the Unified RAG Context Assembler Description: Develops the middleware engine that concatenates the output from the Animal, Financial, and Alert serializers into a single, standardized preamble block attached securely ahead of the user's actual prompt text. Reference: Context-Aware Assistant: Grounded in the farmer's local IndexedDB Dependency: Implement Alert State Serializer

Step 212 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 212: Build Context Size Truncation Utility Description: Implements an algorithmic safeguard that evaluates the byte-length of the unified RAG string, automatically stripping the oldest or least relevant data arrays if the payload threatens to exceed strict context token limits. Reference: Context-Aware Assistant: Grounded in the farmer's local IndexedDB Dependency: Create the Unified RAG Context Assembler

Step 213 Group 76: Prompt Injection Protection & Sanitization Phase 38: RAG & Context Assembly Pipeline Step 213: Implement Regex-Based Input Sanitizer Description: Constructs a client-side text filtering function that aggressively strips escape characters, system overrides, and HTML tags from raw user input before it is ever passed into the Gemini prompt execution chain. Reference: Strict Business Logic, Prompt Injection Protection Dependency: Build Context Size Truncation Utility

Step 214 Group 76: Prompt Injection Protection & Sanitization Phase 38: RAG & Context Assembly Pipeline Step 214: Configure Contextual Boundary Constraints Description: Hardcodes immutable system-level instructions into the Gemini base prompt explicitly forbidding the model from answering queries unrelated to dairy farming, veterinary care, or agricultural economics. Reference: Decision Support System (DSS) Dependency: Implement Regex-Based Input Sanitizer

Step 215 Group 76: Prompt Injection Protection & Sanitization Phase 38: RAG & Context Assembly Pipeline Step 215: Build User Input Translation Middleware Description: Integrates a secondary prompt layer ensuring that unstructured or highly dialectic native Gujarati/Hindi inputs are securely understood and normalized by the AI before generating the formal response structure. Reference: Multimodal Input: Voice-first data entry with transliteration for Gujarati/Hindi Dependency: Configure Contextual Boundary Constraints

Step 216 Group 76: Prompt Injection Protection & Sanitization Phase 38: RAG & Context Assembly Pipeline Step 216: Implement Output Verification Hook Description: Programs a final security interceptor that scans the returning Gemini payload for unexpected executable code blocks or cross-site scripting (XSS) anomalies before allowing React to render the text into the DOM. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Build User Input Translation Middleware

Step 217 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 217: Build the Floating AI Chat Dialog Description: Constructs the visually distinct, draggable overlay modal housing the conversational interface, accessible globally by tapping the omnipresent AI Sparkle icon in the top application header. Reference: AI header integration, AI Assistant Chat UI Construction Dependency: Build the Unified RAG Context Assembler

Step 218 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 218: Construct Chat Message Bubbles Description: Designs the specific chat log components, styling User inputs in solid primary blue blocks (right-aligned) and AI responses in soft gray blocks (left-aligned) featuring the distinct Gemini sparkle iconography. Reference: AI chat interface Dependency: Build the Floating AI Chat Dialog

Step 219 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 219: Implement Typing Indicator Animation Description: Creates a non-blocking UI animation (three pulsing dots) that displays persistently inside the chat view during the 2-5 second latency window while the Gemini API is processing an active response. Reference: Wait Notification (Context-Dependent Display) Dependency: Construct Chat Message Bubbles

Step 220 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 220: Build the Pre-populated Query Chips Description: Implements horizontal scrollable suggestion chips (e.g., "Analyze my expenses", "Why is Ganga dry?") situated above the chat input bar, dynamically mapped based on the specific screen the user is currently viewing. Reference: AI Context Screen 4 pre-loaded suggestions Dependency: Implement Typing Indicator Animation

Step 221 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 221: Integrate Voice-to-Text directly into Chat Input Description: Connects the previously established Edge ML Voice Recognition hook directly into the AI Chat interface, allowing illiterate farmers to dictate their complex operational questions seamlessly into the text input area. Reference: Multimodal Input: Voice-first data entry Dependency: Build the Pre-populated Query Chips

Step 222 Group 78: Name Suggestions & Translation Triggers Phase 39: AI Interactive Modules Step 222: Build Animal Name Suggestion Prompt Description: Formulates a highly specific, lightweight Gemini prompt payload triggered during calf creation that generates a list of 5 culturally relevant, gender-appropriate local animal names. Reference: Add New Animal Form (Complete with AI name suggestions) Dependency: Build the Floating AI Chat Dialog

Step 223 Group 78: Name Suggestions & Translation Triggers Phase 39: AI Interactive Modules Step 223: Implement the "Suggest Name" UI Button Description: Constructs the dedicated interactive sparkle icon placed directly inside the "Animal Name" input field of the Add Animal form, invoking the Name Suggestion Prompt when tapped. Reference: Add New Animal Form (Complete with AI name suggestions) Dependency: Build Animal Name Suggestion Prompt

Step 224 Group 78: Name Suggestions & Translation Triggers Phase 39: AI Interactive Modules Step 224: Build Dynamic Form Translation Hook Description: Develops a background utility function utilizing the Gemini API to take formal English veterinary diagnoses and instantly translate them into locally recognizable Gujarati ethno-veterinary terms for the UI display. Reference: Multilingual (Gujarati, Hindi, English), featuring native AI support Dependency: Implement the "Suggest Name" UI Button

Step 225 Group 78: Name Suggestions & Translation Triggers Phase 39: AI Interactive Modules Step 225: Implement the Translation Override UI Description: Creates a subtle text toggle allowing the user to seamlessly switch between the AI's localized Gujarati translation and the strict English diagnostic baseline if the generated dialect term is misunderstood. Reference: Multilingual (Gujarati, Hindi, English), featuring native AI support Dependency: Build Dynamic Form Translation Hook

Step 226 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 226: Configure the Nightly Batch Job Worker Description: Initializes a client-side Service Worker chron-job specifically scheduled to execute complex background tasks exclusively between the dormant hours of 2 AM and 4 AM. Reference: AI Processing Queue: Processes complex queries silently between 2 AM and 4 AM Dependency: Implement Typing Indicator Animation

Step 227 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 227: Build the Herd-Wide Milk Yield Variance Extractor Description: Implements a specific Dexie.js query executed by the nightly worker that calculates the rolling 7-day milk yield averages for every active animal, identifying raw statistical deviations greater than 20%. Reference: AI Processing Queue: Processes complex queries silently Dependency: Configure the Nightly Batch Job Worker

Step 228 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 228: Create the Anomaly Detection Prompt Description: Develops the structured prompt that feeds the extracted variance dataset into the Gemini API, asking the model to cross-reference the milk drops against recent health records or heat cycles to determine probable causes. Reference: AI Processing Queue: Processes complex queries silently Dependency: Build the Herd-Wide Milk Yield Variance Extractor

Step 229 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 229: Implement the Anomaly Results Cacher Description: Programs the logic that securely writes the resulting AI insights and probability scores directly into the local `query_cache` table within IndexedDB, concluding the 2 AM batch process. Reference: depositing results directly into the user's local query\_cache Dependency: Create the Anomaly Detection Prompt

Step 230 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 230: Build the Morning Anomaly Report UI Description: Constructs the specialized visual widget appearing at the very top of the dashboard at 6 AM, rendering the cached AI insights instantly without requiring a live network request upon the farmer's morning login. Reference: depositing results directly into the user's local query\_cache for instant morning access Dependency: Implement the Anomaly Results Cacher

Step 231 Group 80: Intelligent Form Field Autosuggestions Phase 40: Proactive AI Operations Step 231: Build the Expense Category Predictive Prompt Description: Implements a lightweight, fast-executing Gemini prompt triggered when a user types a generic expense description (e.g., "Bought 5 bags of corn"), instructing the AI to output the exact corresponding standard category ID. Reference: AI Context Screen 4 pre-loaded suggestions Dependency: Build the Gemini API Fetch Wrapper

Step 232 Group 80: Intelligent Form Field Autosuggestions Phase 40: Proactive AI Operations Step 232: Implement the Autosuggest UI Overlay Description: Constructs the subtle interface element hovering below the expense description field, displaying the AI's guessed category (e.g., "Suggested: Feed & Fodder") allowing single-tap acceptance. Reference: 50.6.2 Quick Search & Autocomplete Dependency: Build the Expense Category Predictive Prompt

Step 233 Group 80: Intelligent Form Field Autosuggestions Phase 40: Proactive AI Operations Step 233: Create the Treatment Medicine Predictor Description: Develops a similar predictive hook within the Health Register that analyzes the selected illness and past treatments for that specific animal to automatically pre-fill the "Medicine Used" input field. Reference: Health/Treatment Register, AI Context Screen Dependency: Build the Expense Category Predictive Prompt

Step 234 Group 80: Intelligent Form Field Autosuggestions Phase 40: Proactive AI Operations Step 234: Implement User Override Tracking Description: Programs a silent analytics hook that logs an event locally whenever a farmer manually rejects or overwrites an AI-generated autosuggestion, feeding this data back to refine future accuracy. Reference: The Record: Every dismissed alert is moved, Why: The mandatory reason code Dependency: Implement the Autosuggest UI Overlay

Step 235 Group 81: Herd Summary & Fertility Widgets Phase 41: Dashboard Compilation - Core Layout Step 235: Build the Dashboard Core Grid Layout Description: Implements the foundational responsive CSS Grid structure for the home screen, strictly organizing widgets into a highly visible, single-column scrollable feed optimized for 360px wide budget Android displays. Reference: Dashboard Layout Complete (NEW - Phase 1) Dependency: Assemble the Master App Shell

Step 236 Group 81: Herd Summary & Fertility Widgets Phase 41: Dashboard Compilation - Core Layout Step 236: Construct the Master Herd Inventory Widget Description: Builds the premier top-level visual card aggregating the output of the `animals` table. Renders large, easily readable numeric tallies segmented by production stage: Total, Milking, Dry, and Heifer. Reference: Dashboard (Home): Summary widgets and tasks Dependency: Build the Dashboard Core Grid Layout

Step 237 Group 81: Herd Summary & Fertility Widgets Phase 41: Dashboard Compilation - Core Layout Step 237: Implement the Live Fertility Status Widget Description: Develops the secondary statistics card dedicated specifically to reproduction. Dynamically calculates and displays the real-time sum of "Open", "Pregnant", and "Barren" animals across the entire herd. Reference: Dashboard Layout (5 sections) Dependency: Construct the Master Herd Inventory Widget

Step 238 Group 81: Herd Summary & Fertility Widgets Phase 41: Dashboard Compilation - Core Layout Step 238: Build the "Action Required" Fertility Indicator Description: Embeds a critical logic check within the Fertility Widget that highlights the "Open" metric in stark red if any specific animal has remained un-bred for more than 60 days post-calving. Reference: Dashboard Layout Complete (NEW - Phase 1) Dependency: Implement the Live Fertility Status Widget

Step 239 Group 82: Active Alert & Quick Stats UI Phase 41: Dashboard Compilation - Core Layout Step 239: Construct the High-Priority Alert Carousel Description: Builds a horizontally scrolling interface block positioned immediately below the primary herd stats. Populates exclusively with Red and Orange priority items pulled from the unified Alerts table. Reference: Dashboard: Shows in "Active Alerts" section Dependency: Build the Dashboard Core Grid Layout

Step 240 Group 82: Active Alert & Quick Stats UI Phase 41: Dashboard Compilation - Core Layout Step 240: Build the Quick Stats Daily Tally Description: Creates the compact financial overview widget calculating and displaying the current day's specific totals: Morning/Evening Yield (Liters) and Total Expenses incurred within the last 24 hours. Reference: 5. 📊 OUTSTANDING PAYMENTS, Dashboard Layout (5 sections) Dependency: Build the Dashboard Core Grid Layout

Step 241 Group 82: Active Alert & Quick Stats UI Phase 41: Dashboard Compilation - Core Layout Step 241: Implement the "Mark Done" Swipe Gesture Description: Integrates a touch-friendly gesture handler allowing the farmer to swipe right directly on an alert card within the carousel to instantly mark the associated task (e.g., Dehorning) as resolved without opening a new form. Reference: 96.1 System Overview & "Field-First" Philosophy, Interaction Patterns & Gestures Dependency: Construct the High-Priority Alert Carousel

Step 242 Group 82: Active Alert & Quick Stats UI Phase 41: Dashboard Compilation - Core Layout Step 242: Build the Empty State Dashboard Illustration Description: Develops the conditional UI state that overrides the dashboard grids entirely if the `animals` table is empty, displaying a friendly, localized "Welcome" illustration and a massive primary button to "Add First Animal". Reference: Empty State Dashboard When no animals yet added Dependency: Build the Dashboard Core Grid Layout

Step 243 Group 83: Dynamic Widget Customization State Phase 42: Dashboard Compilation - Advanced Step 243: Initialize Dashboard Preferences Context Description: Creates the React state architecture interacting directly with the Local Storage KV Wrapper to securely save and load the user's specific preferences regarding dashboard widget visibility. Reference: Dashboard Preferences Category, Purpose to customize Dashboard appearance and behavior Dependency: Build Local Storage KV Wrapper

Step 244 Group 83: Dynamic Widget Customization State Phase 42: Dashboard Compilation - Advanced Step 244: Build the Widget Edit Mode UI Description: Implements the settings interface accessible via the gear icon allowing farmers to toggle specific widgets on or off (e.g., hiding the Financial Widget if they only wish to track breeding). Reference: Purpose to customize Dashboard appearance and behavior Dependency: Initialize Dashboard Preferences Context

Step 245 Group 83: Dynamic Widget Customization State Phase 42: Dashboard Compilation - Advanced Step 245: Implement Widget Reordering Logic Description: Programs the visual drag-and-drop mechanics and array sorting logic that enables users to physically reorder the vertical priority of the dashboard widgets, persisting the new layout sequence locally. Reference: Dashboard Preferences Category Dependency: Build the Widget Edit Mode UI

Step 246 Group 83: Dynamic Widget Customization State Phase 42: Dashboard Compilation - Advanced Step 246: Build the "Reset to Default Layout" Control Description: Constructs a simple reset utility button within the Preferences view that purges the custom dashboard layout KV pair, instantly snapping the dashboard back to its factory-default chronological flow. Reference: Default Dashboard View options Dependency: Implement Widget Reordering Logic

Step 247 Group 84: Incomplete Records Tracking UI Phase 42: Dashboard Compilation - Advanced Step 247: Build the Grandfathered Records Scanner Description: Implements the background query utility that actively scans the local Dexie.js database for any `animal` or `breeding` records maintaining the boolean flag `user_verified_complete: false`. Reference: User Workflow Options: Option 1 - Complete Later (Non-Blocking) Dependency: Establish Single-Field Indexes

Step 248 Group 84: Incomplete Records Tracking UI Phase 42: Dashboard Compilation - Advanced Step 248: Construct the Incomplete Data Warning Banner Description: Creates a slim, persistent yellow warning ribbon injected dynamically at the top of the Animal Roster list view if the Grandfathered Records Scanner detects pending incomplete historical profiles. Reference: Profile shows persistent badge, Reports note: "Some historical data incomplete" Dependency: Build the Grandfathered Records Scanner

Step 249 Group 84: Incomplete Records Tracking UI Phase 42: Dashboard Compilation - Advanced Step 249: Implement the Missing Data Review Modal Description: Builds the specific action view triggered by the warning banner. It displays a focused list of the incomplete entities and provides deep links routing the user directly into the forms required to supply the missing parameters. Reference: Option 2 - Review & Complete, Modal lists all grandfathered records Dependency: Construct the Incomplete Data Warning Banner

Step 250 Group 84: Incomplete Records Tracking UI Phase 42: Dashboard Compilation - Advanced Step 250: Build the "Mark as Accurate" Bypass Button Description: Embeds the manual override command inside the Review Modal, allowing the farmer to explicitly assert that the sparse grandfathered record is correct as-is, permanently flipping the verification flag to true and removing the alert. Reference: Option 3 - Acknowledge as Accurate, Removes grandfathered flag Dependency: Implement the Missing Data Review Modal

Step 251 Group 85: Recharts Integration & Chart Formatting Phase 43: Non-Financial Data Visualization Step 251: Install and Configure Recharts Library Description: Adds the `recharts` package to the Vite project. Establishes the global React wrapper components required to render lightweight, SVG-based responsive data visualizations cleanly on mobile screens. Reference: Frontend: Charts: Recharts 2.10+ Dependency: Build Core Layout Container

Step 252 Group 85: Recharts Integration & Chart Formatting Phase 43: Non-Financial Data Visualization Step 252: Build the Global Chart Tooltip Component Description: Constructs a highly customized, universally applied tooltip UI that intercepts touch events on the charts, rendering the exact underlying data point values in a high-contrast floating box natively localized in Gujarati. Reference: Frontend: Charts: Recharts 2.10+, 1. The "Native" UI Standard Dependency: Install and Configure Recharts Library

Step 253 Group 85: Recharts Integration & Chart Formatting Phase 43: Non-Financial Data Visualization Step 253: Implement the X-Axis Date Formatter Description: Develops a strict utility function bound to all Recharts X-Axis configurations that forces standard UNIX timestamps to display exclusively in the Indian DD/MM format to ensure localized familiarity. Reference: Configure Date Formatting Constants, Indian Formats Dependency: Configure Date Formatting Constants

Step 254 Group 85: Recharts Integration & Chart Formatting Phase 43: Non-Financial Data Visualization Step 254: Configure High-Contrast Chart Palettes Description: Maps the precise visual stroke and fill colors of the Recharts instances to draw directly from the Tailwind semantic color variables, ensuring chart legibility maintains compliance with both Sunlight and Night modes. Reference: Semantic Color Architecture, Field-First Design Dependency: Install and Configure Recharts Library

Step 255 Group 86: Lactation Curves & Health Trend Graphs Phase 43: Non-Financial Data Visualization Step 255: Build the Individual Lactation Curve Data Transformer Description: Programs the specific data extraction algorithm that parses a single animal's historical milk records, plotting "Days in Milk" linearly against "Daily Yield Volume" to generate an accurate biological array. Reference: Lactation Curve Analysis, biological productivity visualizations Dependency: Build Days In Milk (DIM) Calculator

Step 256 Group 86: Lactation Curves & Health Trend Graphs Phase 43: Non-Financial Data Visualization Step 256: Construct the Lactation Line Chart Component Description: Uses the Recharts library to map the generated curve array onto a Line Chart. Renders the actual recorded milk yield as a solid blue line, overlaying a dotted gray representation of a standard, idealized lactation curve for visual comparison. Reference: Lactation Curve Analysis, Recharts 2.10+ Dependency: Build the Individual Lactation Curve Data Transformer

Step 257 Group 86: Lactation Curves & Health Trend Graphs Phase 43: Non-Financial Data Visualization Step 257: Implement the Herd Health Score Trend Graph Description: Builds the specific analytical chart querying the historical automated Health Scores across the entire active herd, plotting a 6-month visual trajectory to indicate improving or declining compliance. Reference: Automated Health Score Compilation Dependency: Develop the Health Score Algorithm

Step 258 Group 86: Lactation Curves & Health Trend Graphs Phase 43: Non-Financial Data Visualization Step 258: Build the Disease Frequency Bar Chart Description: Constructs a Recharts Bar Chart aggregating data strictly from the `health_records` table to visually display the most commonly recurring illnesses (e.g., Mastitis vs FMD) on the farm over the previous calendar year. Reference: Health & Disease (Report 2, 5, Screen 7) Dependency: Install and Configure Recharts Library

Step 259 Group 87: Profit & Margin Computation Logic Phase 44: Financial Data Visualization Step 259: Build the Date-Range Transaction Aggregator Description: Develops a robust Dexie.js calculation query that ingests a custom start and end date, sequentially iterating through `financial_transactions` to output precise arrays of total filtered Incomes, Expenses, and Debts. Reference: Real-Time Economic Visibility: Provide instant, offline calculations of Net Profit Dependency: Define Financial Transaction Zod Schema

Step 260 Group 87: Profit & Margin Computation Logic Phase 44: Financial Data Visualization Step 260: Implement the Net Profit Calculator Description: Programs the deterministic client-side subtraction engine that strictly isolates Gross Revenue from Cost of Goods Sold (COGS), guaranteeing an accurate numeric representation of Net Profit without AI interpretation. Reference: Strict Calculation Boundary: Enforce absolute deterministic accounting. Dependency: Build the Date-Range Transaction Aggregator

Step 261 Group 87: Profit & Margin Computation Logic Phase 44: Financial Data Visualization Step 261: Build the Per-Liter Cost of Production (COP) Engine Description: Creates the critical mathematical function that queries total financial expenses against total recorded milk yield volume within a matching period, calculating the exact rupee cost required to produce a single liter of milk. Reference: Double-Entry Bookkeeping (simplified) to reveal the true Cost of Production per liter Dependency: Build the Date-Range Transaction Aggregator

Step 262 Group 87: Profit & Margin Computation Logic Phase 44: Financial Data Visualization Step 262: Implement the Profit Margin Percentage Formatter Description: Develops the final presentation utility that evaluates Net Profit against Gross Revenue to output the farm's exact profit margin, formatted consistently with the native Indian Numbering System constraints. Reference: Provide instant, offline calculations of Net Profit, Profit Margins Dependency: Implement the Net Profit Calculator

Step 263 Group 88: Revenue Breakdown & COP Charts Phase 44: Financial Data Visualization Step 263: Construct the Income vs Expense Area Chart Description: Implements a Recharts Area Chart displaying dual overlapping color zones (Green for Income, Red for Expenses) stacked over a 12-month X-axis, allowing farmers to visually spot negative cash-flow months instantly. Reference: Financial Dashboards, Recharts 2.10+ Dependency: Build the Date-Range Transaction Aggregator

Step 264 Group 88: Revenue Breakdown & COP Charts Phase 44: Financial Data Visualization Step 264: Build the Expense Categorization Pie Chart Description: Constructs the interactive visual breakdown component segmenting total outflow into primary parent categories (e.g., Feed, Medical, Labor), utilizing the localized hierarchical taxonomy mapped previously. Reference: 51. Financial Dashboard & Analytics, Hierarchical Tree View Dependency: Construct the Categorization Taxonomy

Step 265 Group 88: Revenue Breakdown & COP Charts Phase 44: Financial Data Visualization Step 265: Implement the COP Trend Line Chart Description: Builds the specific Line Chart tracking the computed Cost of Production per liter over multiple sequential quarters, enabling the farmer to visualize the economic impact of shifting feed prices. Reference: 51. Financial Dashboard & Analytics Dependency: Build the Per-Liter Cost of Production (COP) Engine

Step 266 Group 88: Revenue Breakdown & COP Charts Phase 44: Financial Data Visualization Step 266: Build the Financial Chart Empty State Description: Develops the graceful UI fallback ensuring that if the farmer has logged fewer than 5 financial transactions, the system hides the complex charts entirely and displays an illustrative prompt encouraging more data entry. Reference: 1. Helpful: Explain why the state is empty Dependency: Construct the Income vs Expense Area Chart

Step 267 Group 89: Breeding Timeline & History Reports Phase 45: Reporting System - Biological Step 267: Build the Inter-Calving Period (ICP) Calculator Description: Implements the complex background mathematical function analyzing consecutive calving records for all adult females, calculating the farm-wide average days elapsed between successful deliveries. Reference: thereby increasing milk productivity, reducing inter-calving periods Dependency: Implement Post-Calving State Transitions

Step 268 Group 89: Breeding Timeline & History Reports Phase 45: Reporting System - Biological Step 268: Construct the Breeding Success Rate Table Description: Creates the data grid UI comparing the total number of logged Artificial Inseminations (AI) against confirmed Positive Pregnancy Diagnoses (PD), outputting the explicit AI success percentage rate. Reference: Non-Financial Reports (5 reports), Breeding: Cycle history Dependency: Implement Positive PD State Transitions

Step 269 Group 89: Breeding Timeline & History Reports Phase 45: Reporting System - Biological Step 269: Implement the Herd Pregnancy Roster View Description: Builds the highly focused list report actively filtering the Animal Master for all entities currently flagged as "Pregnant", sorting them sequentially by their dynamically computed Expected Delivery Dates. Reference: 31.4 The "Future" Section (Predictive UX) Dependency: Construct PD Result Form

Step 270 Group 89: Breeding Timeline & History Reports Phase 45: Reporting System - Biological Step 270: Build the Dry Period Optimization Report Description: Constructs the specialized analytical table evaluating the delta between the actual Dry Off dates logged by the farmer and the biologically optimal dates recommended by the system, highlighting detrimental variations. Reference: Dry Period Management Report is a specialized analytical tool Dependency: Implement Phase 3 Dry Confirmation Trigger

Step 271 Group 90: Animal Inventory & Status Summaries Phase 45: Reporting System - Biological Step 271: Build the Herd Group Demographics Table Description: Implements the detailed cross-tabulation report displaying the total active animal count rigidly split across columns by Species (Cow/Buffalo) and intersecting rows by Age/Production classification. Reference: Structure & Demographics (Report 4) Dependency: Define Base Animal Zod Schema

Step 272 Group 90: Animal Inventory & Status Summaries Phase 45: Reporting System - Biological Step 272: Construct the Asset Value Estimation Table Description: Develops the financial aggregation view pulling the `purchase_price` data from all active entities to estimate the macroscopic standing capital value of the current living herd. Reference: Implement Purchase Price to Ledger Link, Asset Value Estimation Dependency: Implement Purchase Price to Ledger Link

Step 273 Group 90: Animal Inventory & Status Summaries Phase 45: Reporting System - Biological Step 273: Implement the Animal Attrition Log Description: Builds the historical audit table tracking purely negative population transitions, logging every `animal` entity permanently marked as "Deceased" or "Sold" alongside timestamps and localized reason codes. Reference: Animal Attrition Log, Sold, Deceased Transitions Dependency: Create Status Transition Modal

Step 274 Group 90: Animal Inventory & Status Summaries Phase 45: Reporting System - Biological Step 274: Build the Inactive Records Access View Description: Constructs the secure UI archive screen enabling users to search and review the comprehensive locked timelines and historical milk yields of animals that are no longer physically present on the farm. Reference: Core Principle: Complete historical data remains linked Dependency: Implement Soft Delete Data Preservation

Step 275 Group 91: P&L Statement Render Engines Phase 46: Reporting System - Economics Step 275: Build the Standardized P&L Data Structure Description: Programs the specific array transformation logic required to map raw IndexedDB financial transactions into formal, multi-row accounting objects matching traditional Profit & Loss statements. Reference: Financial Reports (5 reports), P&L Statement Dependency: Build the Date-Range Transaction Aggregator

Step 276 Group 91: P&L Statement Render Engines Phase 46: Reporting System - Economics Step 276: Construct the P&L Statement UI View Description: Designs the complex tabular layout to render the strict P&L structure, featuring distinct, bolded sub-total divider rows for Gross Margin and Net Operating Income, maximizing readability. Reference: P&L Statement Dependency: Build the Standardized P&L Data Structure

Step 277 Group 91: P&L Statement Render Engines Phase 46: Reporting System - Economics Step 277: Implement the Month-over-Month Comparison Engine Description: Expands the P&L generator to automatically query the preceding 30-day block, appending an inline percentage indicator showing the precise variance (growth or decline) compared to the current period. Reference: Compare this month vs last month Dependency: Build the Standardized P&L Data Structure

Step 278 Group 91: P&L Statement Render Engines Phase 46: Reporting System - Economics Step 278: Build the Uncategorized Expense Warning Description: Implements an integrity-check UI flag within the P&L view that prominently highlights any significant sum of money lumped into the "Other - Specify" category, prompting the user to re-classify for accuracy. Reference: 50.6.3 "Other - Specify" Protocol Dependency: Implement the "Other - Specify" Trap

Step 279 Group 92: Tax Summary & Expense Aggregations Phase 46: Reporting System - Economics Step 279: Build the Annual Fiscal Year Aggregator Description: Creates the overarching temporal configuration aligning the default bounds of all long-term financial reporting to specifically match the Indian financial calendar (April 1st to March 31st). Reference: Financial Reports (5 reports) Dependency: Build the Date-Range Transaction Aggregator

Step 280 Group 92: Tax Summary & Expense Aggregations Phase 46: Reporting System - Economics Step 280: Construct the Cooperative Income Verifier Description: Develops a segregated ledger view strictly filtering for income generated exclusively through tracked Cooperative Milk Sales, isolating it from informal cash transactions to support official banking audits. Reference: 51. Financial Dashboard & Analytics, compliance-ready reporting Dependency: Implement Sold-First Financial Mapping

Step 281 Group 92: Tax Summary & Expense Aggregations Phase 46: Reporting System - Economics Step 281: Implement the Medical Expense Sub-Totaler Description: Builds the specific aggregation function isolating all transactions categorized beneath the "Medical/Veterinary" tree node, supporting farmer applications for state-level preventive healthcare reimbursements. Reference: National Dairy Development Board (NDDB) - Animal Health Scheme Dependency: Construct the Categorization Taxonomy

Step 282 Group 92: Tax Summary & Expense Aggregations Phase 46: Reporting System - Economics Step 282: Build the Loan Repayment Schedule View Description: Constructs a specialized financial tracking component monitoring active Debt entities, juxtaposing the outstanding Principal Amount against the schedule of expected upcoming payments. Reference: Loan Recovery from Farmers Dependency: Build Credit/Debt specialized Fields

Step 283 Group 93: react-pdf Report Assembly Components Phase 47: Document Export Subsystem Step 283: Install and Initialize react-pdf/renderer Description: Integrates the `react-pdf/renderer` library into the client architecture, verifying that the heavy generation engine is lazy-loaded to protect the initial PWA bundle size and performance metrics. Reference: `react-pdf/renderer` (Offline PDF generation) Dependency: Initialize React Vite Application

Step 284 Group 93: react-pdf Report Assembly Components Phase 47: Document Export Subsystem Step 284: Build the PDF Document Shell Component Description: Constructs the foundational A4 document template mapping the farm's name, user details, standardized margins, and dynamic generation timestamps into a formal header and footer structure. Reference: 51. Financial Dashboard & Analytics Dependency: Install and Initialize react-pdf/renderer

Step 285 Group 93: react-pdf Report Assembly Components Phase 47: Document Export Subsystem Step 285: Construct the PDF Table Primitives Description: Designs the reusable layout elements (Rows, Cells, Borders) using `react-pdf` primitives (`<View>`, `<Text>`) configured specifically to render financial and biological datasets legibly on printed paper. Reference: 51. Financial Dashboard & Analytics Dependency: Build the PDF Document Shell Component

Step 286 Group 93: react-pdf Report Assembly Components Phase 47: Document Export Subsystem Step 286: Implement the Base64 Font Embedder Description: Solves offline typography issues by explicitly embedding the Base64 encoded version of the 'Noto Sans Gujarati' font file directly into the PDF generator, preventing blank boxes when exporting native text. Reference: The "Native" UI Standard Dependency: Install and Initialize react-pdf/renderer

Step 287 Group 94: KCC Loan Offline Document Generation Phase 47: Document Export Subsystem Step 287: Build the KCC Data Aggregator Description: Programs the specific compilation logic gathering the precise metrics demanded by rural banking institutions: Total Active Adult Females, Average Daily Milk Yield, and 6-Month Revenue Averages. Reference: structuring the KCC Banking report Dependency: Build the P&L Statement UI View

Step 288 Group 94: KCC Loan Offline Document Generation Phase 47: Document Export Subsystem Step 288: Construct the KCC PDF Template Description: Maps the extracted KCC aggregator data directly into a highly formalized, professional layout conforming to standard cooperative banking structures designed to accelerate loan approvals. Reference: structuring the KCC Banking report Dependency: Build the KCC Data Aggregator

Step 289 Group 94: KCC Loan Offline Document Generation Phase 47: Document Export Subsystem Step 289: Implement the Receipt Image Bundler Description: Extends the PDF generation logic to optionally query the Local Storage blob cache, appending scaled versions of digitally captured thermal receipts to the final pages of the PDF to serve as audited proof. Reference: bundling associated transactional receipt images efficiently Dependency: Build Blob Storage Converter

Step 290 Group 94: KCC Loan Offline Document Generation Phase 47: Document Export Subsystem Step 290: Build the Native File Save Trigger Description: Implements the reliable download execution hook that forces the mobile browser engine to save the finalized PDF blob safely to the Android device's local `/Downloads` directory without requiring internet. Reference: Export Functionality (PDF/Excel) Dependency: Construct the KCC PDF Template

Step 291 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 291: Define the Sync Conflict Local State Description: Programs the background listener that intercepts rejected LWW payloads from Firebase. Instead of destroying the local data, it flags the item and routes it into the persistent "Manual Review Queue". Reference: Manual Review Queue (accessible via Settings > Data Health) Dependency: Build LWW Comparator Logic

Step 292 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 292: Build the "Courtroom" Dashboard Alert Description: Constructs a highly visible, persistent red badge warning placed within the application header, notifying the farmer immediately when a multi-device data collision has occurred that requires their arbitration. Reference: Sync Conflict and offline behavior specs Dependency: Define the Sync Conflict Local State

Step 293 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 293: Construct the Side-by-Side Diff Viewer UI Description: Builds the specific resolution modal displaying two distinct data columns: "Your Device" vs "Other Device", using visual highlighting to explicitly show exactly which field parameters are in conflict. Reference: Device A shows: "Ganga's details were updated from another device" Dependency: Build the "Courtroom" Dashboard Alert

Step 294 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 294: Implement the Resolution Action Handlers Description: Implements the execution buttons ("Keep Mine" / "Accept Theirs") that finalize the arbitration, updating the timestamps forcefully to ensure the chosen version overwrites all conflicting nodes globally. Reference: Option to: "View Changes" (shows what changed), User can manually correct if needed Dependency: Construct the Side-by-Side Diff Viewer UI

Step 295 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 295: Build the Conflict Resolution Audit Logger Description: Programs an invisible tracking function mapping the resolved collision into an audit ledger to support administrative debugging regarding how frequently multi-device overwrites occur. Reference: Conflict log stored (for reference) Dependency: Implement the Resolution Action Handlers

Step 296 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 296: Implement the "Undo" State Cache Description: Builds the temporary memory boundary that captures the exact JSON snapshot of multiple entities (e.g., 50 cows) immediately prior to the execution of a bulk modification command like Batch Vaccination. Reference: Vaccination System (with batch operations) Dependency: Construct Batch Action Health Modal

Step 297 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 297: Build the Batch Success Snackbar with Undo Description: Constructs a 10-second non-blocking toast notification reading "Batch update applied" featuring a prominent action button allowing the immediate reversal of the bulk data mutation. Reference: Exception Handling & Edge Case Fallbacks Dependency: Implement the "Undo" State Cache

Step 298 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 298: Construct the Rollback Execution Logic Description: Implements the function bound to the Undo button that actively purges the outbound updates from the Dexie sync queue and reinstates the cached pre-mutation objects back into the primary UI tables. Reference: Rollback capabilities Dependency: Build the Batch Success Snackbar with Undo

Step 299 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 299: Implement the Deep Archive Recovery Tool Description: Develops a hidden administrative settings panel allowing farmers to view explicitly "Deleted" entities and execute a manual override to strip the `is_active: false` flag, rescuing data deleted in error. Reference: Animal Status Management (Active/Archived) Dependency: Implement Soft Delete Data Preservation

Step 300 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 300: Build the Cross-Entity Cascade Restorer Description: Enhances the Deep Archive Recovery Tool ensuring that when a parent animal is restored, the logic accurately reconnects all its nested chronological arrays (timeline, milk yields, health) back into the active dashboard calculation pools. Reference: Core Principle: Complete historical data remains linked Dependency: Implement the Deep Archive Recovery Tool

**User**: Continue

**Gemini**: Step 301 Group 97: Localization & Display Configuration Phase 49: Application Settings & Preferences Step 301: Build the Main Settings Screen Architecture Description: Constructs the root navigation view for user configurations, utilizing a vertical list structure to house all 17 specific application preference categories. Reference: 13. Settings & Preferences System (17 Categories) Dependency: Assemble the Master App Shell

Step 302 Group 97: Localization & Display Configuration Phase 49: Application Settings & Preferences Step 302: Implement Localization Selection UI Description: Builds the interactive language toggle within the settings page, enabling farmers to seamlessly switch the application's global dictionary between Gujarati, Hindi, and English. Reference: Language & Localization (i18n) Architecture Dependency: Build the Main Settings Screen Architecture

Step 303 Group 97: Localization & Display Configuration Phase 49: Application Settings & Preferences Step 303: Build Language Toggle State Connector Description: Connects the settings localization UI directly to the previously established i18n Context Provider, ensuring language transitions trigger an immediate global DOM re-render. Reference: Language & Localization (i18n) Architecture Dependency: Implement Localization Selection UI

Step 304 Group 97: Localization & Display Configuration Phase 49: Application Settings & Preferences Step 304: Implement RTL/LTR Layout Direction Toggle Description: Programs a stylesheet hook that actively reverses flexbox and grid alignments globally when a Right-to-Left (RTL) language script is eventually selected by the user. Reference: RTL Support (Future - Urdu) Dependency: Build Language Toggle State Connector

Step 305 Group 97: Localization & Display Configuration Phase 49: Application Settings & Preferences Step 305: Construct Application Display Theme Selector Description: Creates a visual radio-group interface allowing the selection between System Default, Sunlight (High Contrast), and Night Vision display modes. Reference: DESIGN\_SYSTEM.md Dependency: Build the Main Settings Screen Architecture

Step 306 Group 97: Localization & Display Configuration Phase 49: Application Settings & Preferences Step 306: Connect Theme Toggle to Context Provider Description: Binds the Theme Selector inputs to the Global Theme Context Provider to dynamically swap CSS variables upon user selection. Reference: DESIGN\_SYSTEM.md Dependency: Construct Application Display Theme Selector

Step 307 Group 97: Localization & Display Configuration Phase 49: Application Settings & Preferences Step 307: Build High-Contrast Mode Override UI Description: Develops a dedicated shortcut toggle button in the application shell header allowing users to immediately trigger outdoor Sunlight Mode without navigating deep into settings. Reference: DESIGN\_SYSTEM.md, Implement High-Contrast Sunlight Mode Variables Dependency: Connect Theme Toggle to Context Provider

Step 308 Group 97: Localization & Display Configuration Phase 49: Application Settings & Preferences Step 308: Implement Font Size Scaling Toggle Description: Builds a numeric slider component that overrides base typography definitions, scaling all reading text up to 130% to assist users with varying visual acuity. Reference: Typography System, Accessibility Standards Dependency: Connect Theme Toggle to Context Provider

Step 309 Group 97: Localization & Display Configuration Phase 49: Application Settings & Preferences Step 309: Save Localization & Display Preferences to LocalStorage Description: Uses the Local Storage KV Wrapper to securely and permanently store the chosen language, theme, and font size choices to persist across active sessions. Reference: Dashboard Customization Preferences Dependency: Implement Font Size Scaling Toggle

Step 310 Group 98: Notification & Default Value Toggles Phase 49: Application Settings & Preferences Step 310: Construct Notification Preferences Sub-Menu Description: Implements a specific configuration page granting granular control over which system events (e.g., Breeding, Health, Financial) are permitted to spawn push notifications. Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Build the Main Settings Screen Architecture

Step 311 Group 98: Notification & Default Value Toggles Phase 49: Application Settings & Preferences Step 311: Implement Daily Reminder Toggle Description: Builds a global "Master Alert" switch that entirely enables or disables the scheduled 6 AM daily summary notifications regarding farm tasks. Reference: COMPLETE ALERT SYSTEM RULES Dependency: Construct Notification Preferences Sub-Menu

Step 312 Group 98: Notification & Default Value Toggles Phase 49: Application Settings & Preferences Step 312: Build Silent Hours (Do Not Disturb) Configuration Description: Creates a time-picker interface allowing farmers to define specific sleep windows where all non-critical application alerts are forcefully muted. Reference: Settings & Preferences System Dependency: Implement Daily Reminder Toggle

Step 313 Group 98: Notification & Default Value Toggles Phase 49: Application Settings & Preferences Step 313: Implement Default Milk Price Setting Input Description: Develops a global numeric input field where the farmer sets their cooperative's baseline milk price per liter, accelerating daily revenue calculations. Reference: 13. Settings & Preferences System (17 Categories) Dependency: Build the Main Settings Screen Architecture

Step 314 Group 98: Notification & Default Value Toggles Phase 49: Application Settings & Preferences Step 314: Build Default Currency Format Selector Description: Implements a dropdown ensuring all subsequent dashboard charts and transaction ledgers format large numbers using the Indian numbering system natively. Reference: Indian Formats Dependency: Implement Default Milk Price Setting Input

Step 315 Group 98: Notification & Default Value Toggles Phase 49: Application Settings & Preferences Step 315: Create the Offline Sync Behavior Toggle Description: Constructs a network settings switch allowing users to restrict background Firebase sync operations strictly to "Wi-Fi Only" to preserve mobile data. Reference: Offline Sync & Conflict Resolution Dependency: Build the Main Settings Screen Architecture

Step 316 Group 98: Notification & Default Value Toggles Phase 49: Application Settings & Preferences Step 316: Implement Default Animal Species Selector Description: Provides a global toggle enabling farmers to declare their farm primarily "Cow" or "Buffalo", seamlessly pre-selecting this species in all subsequent data entry forms. Reference: Settings & Preferences System Dependency: Create the Offline Sync Behavior Toggle

Step 317 Group 98: Notification & Default Value Toggles Phase 49: Application Settings & Preferences Step 317: Persist User Defaults into App State Context Description: Wires the configured milk price, currency, and species defaults directly into the React Context engine, instantly distributing these preferences to all dependent UI components. Reference: Settings & Preferences System Dependency: Implement Default Animal Species Selector

Step 318 Group 99: Liability Disclaimers & Consent Flows Phase 50: Security & Privacy Configurations Step 318: Build the Privacy Policy Review Screen Description: Constructs a static, scrollable legal document view outlining exact data retention policies, emphasizing that financial inputs are mathematically isolated and anonymized. Reference: Security & Privacy Configurations Dependency: Build the Main Settings Screen Architecture

Step 319 Group 99: Liability Disclaimers & Consent Flows Phase 50: Security & Privacy Configurations Step 319: Construct the Terms of Service Agreement View Description: Implements the comprehensive user agreement screen, detailing acceptable application usage, uptime expectations, and community behavior rules. Reference: Liability Disclaimers & Consent Flows Dependency: Build the Privacy Policy Review Screen

Step 320 Group 99: Liability Disclaimers & Consent Flows Phase 50: Security & Privacy Configurations Step 320: Implement EVP Liability Disclaimer Checkbox Description: Integrates a specific legal checkpoint forcing users to acknowledge that Ethno-Veterinary Practices (EVP) provided by the application are supplementary and do not replace professional veterinary care. Reference: Liability Disclaimers & Consent Flows Dependency: Construct the Terms of Service Agreement View

Step 321 Group 99: Liability Disclaimers & Consent Flows Phase 50: Security & Privacy Configurations Step 321: Create Data Sharing Consent Toggle Description: Builds the explicit boolean switch allowing farmers to opt-in or opt-out of sharing anonymous, aggregated herd health metrics with national dairy research bodies. Reference: 51.5.1 The Explicit Consent Workflow Dependency: Build the Privacy Policy Review Screen

Step 322 Group 99: Liability Disclaimers & Consent Flows Phase 50: Security & Privacy Configurations Step 322: Build AI Processing Consent Acknowledgment Description: Implements a mandatory, non-dismissible modal during initial AI Assistant access, securing explicit consent to transmit prompt payloads to external Gemini servers. Reference: 51.5.1 The Explicit Consent Workflow Dependency: Create Data Sharing Consent Toggle

Step 323 Group 99: Liability Disclaimers & Consent Flows Phase 50: Security & Privacy Configurations Step 323: Implement Withdrawal of Consent Logic Description: Programs the backend erasure request triggered when a user retroactively toggles off data sharing, actively stripping previously granted access from their Firebase user token. Reference: Account Deletion: GDPR-compliant "Right to be Forgotten" Dependency: Build AI Processing Consent Acknowledgment

Step 324 Group 99: Liability Disclaimers & Consent Flows Phase 50: Security & Privacy Configurations Step 324: Secure Consent Timestamps in Database Description: Integrates the logic that logs the exact UTC timestamp and application version mapping alongside any positive legal consent to ensure perfect compliance tracking. Reference: 51.5.1 The Explicit Consent Workflow Dependency: Implement Withdrawal of Consent Logic

Step 325 Group 99: Liability Disclaimers & Consent Flows Phase 50: Security & Privacy Configurations Step 325: Build the "Right to be Forgotten" Account Deletion Flow Description: Constructs the highly secure, multi-step confirmation UI allowing users to permanently execute a hard-delete of their entire cloud-hosted Firebase dataset and associated credentials. Reference: Account Deletion: GDPR-compliant "Right to be Forgotten" flow Dependency: Secure Consent Timestamps in Database

Step 326 Group 100: Audit Logging Interfaces Phase 50: Security & Privacy Configurations Step 326: Initialize the Data Integrity Log Table Description: Defines the `data_integrity_log` schema inside Dexie.js to strictly record all data mutations, warnings, and multi-device conflict resolution events over time. Reference: data\_integrity\_log Dependency: Define Core Tables

Step 327 Group 100: Audit Logging Interfaces Phase 50: Security & Privacy Configurations Step 327: Implement Security Event Interceptor Description: Constructs background middleware tracking high-risk operations, appending an exact timestamp, user device ID, and operation type directly to the local integrity log. Reference: Single-user multi-device with audit logging Dependency: Initialize the Data Integrity Log Table

Step 328 Group 100: Audit Logging Interfaces Phase 50: Security & Privacy Configurations Step 328: Build the Admin Audit Log Viewer Description: Implements a hidden, developer-accessible diagnostic view formatting the contents of the integrity log as a raw chronological table to assist in field debugging. Reference: Single-user multi-device with audit logging Dependency: Implement Security Event Interceptor

Step 329 Group 100: Audit Logging Interfaces Phase 50: Security & Privacy Configurations Step 329: Implement Conflict Event Highlighting in Logs Description: Enhances the audit log UI to flag device synchronization collisions and LWW timestamp overwrites with prominent red highlighting. Reference: Conflict log stored (for reference) Dependency: Build the Admin Audit Log Viewer

Step 330 Group 100: Audit Logging Interfaces Phase 50: Security & Privacy Configurations Step 330: Construct the Data Purge Request Logger Description: Extends the security interceptor to permanently log all record hard-deletion requests, capturing the precise metadata of the destroyed entity before purging it. Reference: 5. Data Preservation Dependency: Implement Security Event Interceptor

Step 331 Group 100: Audit Logging Interfaces Phase 50: Security & Privacy Configurations Step 331: Implement Login & Authentication Timestamping Description: Adds a routine tracking every successful PIN unlock, OTP verification, or offline session validation into the internal security ledger. Reference: Security & Access Control Dependency: Implement Security Event Interceptor

Step 332 Group 100: Audit Logging Interfaces Phase 50: Security & Privacy Configurations Step 332: Build Failed Auth Attempt Warning UI Description: Implements a background counter tracking failed PIN inputs, rendering a 30-second lockout warning overlay if excessive failed attempts are detected natively. Reference: Security & Access Control Dependency: Implement Login & Authentication Timestamping

Step 333 Group 100: Audit Logging Interfaces Phase 50: Security & Privacy Configurations Step 333: Export Audit Log to Encrypted Format Description: Develops a specific export utility that serializes the data integrity log into an encrypted format suitable for transmission to developer support via email. Reference: data\_integrity\_log Dependency: Build the Admin Audit Log Viewer

Step 334 Group 100: Audit Logging Interfaces Phase 50: Security & Privacy Configurations Step 334: Auto-Prune Audit Logs Older than 90 Days Description: Sets a background indexed worker task ensuring that non-critical security log events older than 90 days are silently dropped to preserve valuable client storage space. Reference: Performance Requirements Dependency: Export Audit Log to Encrypted Format

Step 335 Group 101: 4-Layer Local Backup Architectures Phase 51: Device Storage & Backup Systems Step 335: Build Backup Sub-Menu Interface Description: Constructs the specialized interface outlining the four independent layers of data preservation: Firebase, Google Drive, JSON Local, and Print. Reference: Multi-layer backup system Dependency: Build the Main Settings Screen Architecture

Step 336 Group 101: 4-Layer Local Backup Architectures Phase 51: Device Storage & Backup Systems Step 336: Implement Automated Nightly Backup Cron Job Description: Establishes a persistent background service worker that seamlessly copies the entire SQLite/IndexedDB state into a secondary local cache folder at midnight. Reference: Multi-layer backup system Dependency: Build Backup Sub-Menu Interface

Step 337 Group 101: 4-Layer Local Backup Architectures Phase 51: Device Storage & Backup Systems Step 337: Build Backup Validation & Integrity Check Description: Creates a file-size and checksum verification logic ensuring that recently generated local backups are completely intact before older backups are rotated out. Reference: Data Integrity is Paramount Dependency: Implement Automated Nightly Backup Cron Job

Step 338 Group 101: 4-Layer Local Backup Architectures Phase 51: Device Storage & Backup Systems Step 338: Construct Pre-Action Safety Backup Hook Description: Integrates a functional trigger forcing the system to automatically generate a rapid local backup just milliseconds prior to any massive destructive batch update. Reference: Pre-action backups before destructive operations Dependency: Build Backup Validation & Integrity Check

Step 339 Group 101: 4-Layer Local Backup Architectures Phase 51: Device Storage & Backup Systems Step 339: Implement the Firebase Cloud Sync Linkage Status Description: Renders a visual status element on the Backup screen explicitly confirming the exact timestamp of the most recent successful Firebase cloud parity event. Reference: Sync indicator updated Dependency: Build Backup Sub-Menu Interface

Step 340 Group 101: 4-Layer Local Backup Architectures Phase 51: Device Storage & Backup Systems Step 340: Build External Google Drive Authentication Hook Description: Implements the Google Sign-In API integration designed solely to acquire authorization tokens for writing payloads securely to the farmer's personal Google Drive. Reference: Google Drive API Process Dependency: Build Backup Sub-Menu Interface

Step 341 Group 101: 4-Layer Local Backup Architectures Phase 51: Device Storage & Backup Systems Step 341: Configure Google Drive Target Folder Creation Description: Programs the backend logic commanding Google Drive to instantiate a dedicated, isolated folder titled "Dairy Sathi Backups" immediately following user authentication. Reference: App creates folder "Dairy Sathi Backups" in Drive Dependency: Build External Google Drive Authentication Hook

Step 342 Group 101: 4-Layer Local Backup Architectures Phase 51: Device Storage & Backup Systems Step 342: Implement Background Upload to External Drive Description: Writes the script to transmit encrypted JSON database snapshots securely into the newly created Google Drive folder over active Wi-Fi connections. Reference: Upload JSON backup to Drive folder Dependency: Configure Google Drive Target Folder Creation

Step 343 Group 101: 4-Layer Local Backup Architectures Phase 51: Device Storage & Backup Systems Step 343: Build Multi-Layer Backup Success Indicator Description: Compiles the status signals of all local and cloud backup processes into a single universal health metric, displaying "Data is Secure" predominantly in the UI. Reference: Confirmation message with Drive link displayed Dependency: Implement Background Upload to External Drive

Step 344 Group 102: IndexedDB to JSON Export & Restore Phase 51: Device Storage & Backup Systems Step 344: Implement the Full Database Serialization Engine Description: Programs a Dexie.js export utility capable of scanning all tables, converting complex relational mappings into a single, cohesive, standardized JSON payload string. Reference: Export Functionality (PDF/Excel), JSON Export Dependency: Define Core Tables

Step 345 Group 102: IndexedDB to JSON Export & Restore Phase 51: Device Storage & Backup Systems Step 345: Build the JSON File Blob Generator Description: Implements the translation of the serialized JSON string into a downloadable `.json` file, appending the current date and farm name securely to the filename. Reference: JSON Export Dependency: Implement the Full Database Serialization Engine

Step 346 Group 102: IndexedDB to JSON Export & Restore Phase 51: Device Storage & Backup Systems Step 346: Create Native Android File Save Prompt Description: Utilizes the HTML5 native filesystem wrapper or Android Intent hooks to spawn the OS-level "Save As" dialog, allowing farmers to store the JSON safely in their Downloads folder. Reference: Export Functionality Dependency: Build the JSON File Blob Generator

Step 347 Group 102: IndexedDB to JSON Export & Restore Phase 51: Device Storage & Backup Systems Step 347: Construct the Manual Restore Upload Interface Description: Builds the explicit recovery menu allowing a farmer to launch the device's file picker, select a previously saved `.json` database snapshot, and initiate a recovery sequence. Reference: Restore Process (Import) Dependency: Create Native Android File Save Prompt

Step 348 Group 102: IndexedDB to JSON Export & Restore Phase 51: Device Storage & Backup Systems Step 348: Implement JSON Payload Deserialization & Parsing Description: Develops the precise structural validation logic parsing an uploaded JSON file, rigorously validating its schema integrity against version mismatches before committing it. Reference: Restore Process (Import) Dependency: Construct the Manual Restore Upload Interface

Step 349 Group 102: IndexedDB to JSON Export & Restore Phase 51: Device Storage & Backup Systems Step 349: Build the Duplicate Record Conflict Merger Description: Implements the complex background logic preventing data wipeouts during a restore by integrating Last-Write-Wins rules against overlapping existing Dexie identifiers. Reference: Combines backup with current data, Duplicate detection logic applied Dependency: Implement JSON Payload Deserialization & Parsing

Step 350 Group 102: IndexedDB to JSON Export & Restore Phase 51: Device Storage & Backup Systems Step 350: Implement Pre-Restore Warning Modal Description: Builds the un-skippable red warning dialog explicitly outlining that a restore operation is permanent, forcing the user to type the word "CONFIRM" to proceed. Reference: Warning: This action cannot be undone Dependency: Build the Duplicate Record Conflict Merger

Step 351 Group 102: IndexedDB to JSON Export & Restore Phase 51: Device Storage & Backup Systems Step 351: Build Post-Restore Application Reload Trigger Description: Finalizes the restore pipeline by aggressively flushing the DOM, refreshing React states, and forcing a complete application reboot to populate the freshly imported data safely. Reference: App reload required to refresh all data Dependency: Implement Pre-Restore Warning Modal

Step 352 Group 103: Firebase Quota & Sync Health UI Phase 52: Data Sync Monitoring Step 352: Build the Data Health Dashboard View Description: Constructs the specialized diagnostic page accessed through settings, rendering the real-time operational status of backend syncing, queues, and quotas. Reference: Manual Review Queue (accessible via Settings > Data Health) Dependency: Build the Main Settings Screen Architecture

Step 353 Group 103: Firebase Quota & Sync Health UI Phase 52: Data Sync Monitoring Step 353: Implement Firestore Real-Time Connectivity Status Description: Integrates a continuous socket listener displaying a live Green/Red diagnostic dot accurately mapping if Firebase Cloud Firestore is actively accepting client writes. Reference: Sync indicator updated Dependency: Build the Data Health Dashboard View

Step 354 Group 103: Firebase Quota & Sync Health UI Phase 52: Data Sync Monitoring Step 354: Construct Daily AI Quota Progress Bar Description: Builds a prominent horizontal progress element querying the Local Storage API Call Counter to visually represent the remaining Gemini queries allocated for the day. Reference: 1,500 Requests/Day Free Tier limits Dependency: Build Local Storage API Call Counter

Step 355 Group 103: Firebase Quota & Sync Health UI Phase 52: Data Sync Monitoring Step 355: Build the Database Size Memory Estimator Description: Implements a client-side hook dynamically polling IndexedDB byte usage, calculating total storage space utilized, and translating it into a localized Megabyte value for the UI. Reference: Performance Requirements Dependency: Build the Data Health Dashboard View

Step 356 Group 103: Firebase Quota & Sync Health UI Phase 52: Data Sync Monitoring Step 356: Implement the Warning Banner for Near-Quota States Description: Develops logic forcing the Data Health dashboard to render an omnipresent orange warning alert whenever either storage or API request quotas exceed the 90% threshold. Reference: Zero-Cost Strategy Dependency: Construct Daily AI Quota Progress Bar

Step 357 Group 103: Firebase Quota & Sync Health UI Phase 52: Data Sync Monitoring Step 357: Build Sync Failure Threshold Alarms Description: Configures the application to visually intercept the user if consecutive background sync operations fail over 5 times, routing them forcefully to the Data Health screen. Reference: Error Types & Actions: Network timeout Dependency: Implement the Firebase Cloud Sync Linkage Status

Step 358 Group 103: Firebase Quota & Sync Health UI Phase 52: Data Sync Monitoring Step 358: Create the "Force Manual Sync" Trigger Button Description: Implements an explicit manual override button in the dashboard, commanding the Sync Worker to ignore debouncing logic and aggressively attempt an immediate queue flush. Reference: Sync Queue Addition Dependency: Build the Data Health Dashboard View

Step 359 Group 103: Firebase Quota & Sync Health UI Phase 52: Data Sync Monitoring Step 359: Implement the Network Bandwidth Usage Counter Description: Adds a telemetry metric to the health board tracking approximate outbound and inbound data transmission volumes in KB to assure farmers of low data consumption. Reference: Offline-first for rural connectivity Dependency: Create the "Force Manual Sync" Trigger Button

Step 360 Group 103: Firebase Quota & Sync Health UI Phase 52: Data Sync Monitoring Step 360: Construct Sync Optimization Recommendation Prompts Description: Analyzes user sync failures against device connectivity states to surface dynamic tips (e.g., "Frequent drops detected. Enabling Wi-Fi-Only Sync is recommended."). Reference: Offline-First Strategy Dependency: Implement the Network Bandwidth Usage Counter

Step 361 Group 104: Offline Payload Queue Inspection Phase 52: Data Sync Monitoring Step 361: Build the Sync Queue Inspection Modal Description: Creates a diagnostic overlay accessed from the Health Dashboard that safely displays a read-only list of every discrete JSON transaction currently awaiting Firebase broadcast. Reference: Transparent sync queue (user sees pending status) Dependency: Build the Data Health Dashboard View

Step 362 Group 104: Offline Payload Queue Inspection Phase 52: Data Sync Monitoring Step 362: Implement Pending Payload Counter Description: Connects a real-time reactive integer directly to the length of the Dexie `sync_queue` table, updating the top-header Sync Badge dynamically as queue size changes. Reference: Sync Pending Badge Dependency: Build the Sync Queue Inspection Modal

Step 363 Group 104: Offline Payload Queue Inspection Phase 52: Data Sync Monitoring Step 363: Build Priority Level Visual Sort in Queue Description: Enforces a sorting mechanism within the Inspection Modal separating high-priority Financial payloads visually from lower-priority Health or Routine edits. Reference: prioritize queued operations (health > breeding > financial > other) Dependency: Build the Sync Queue Inspection Modal

Step 364 Group 104: Offline Payload Queue Inspection Phase 52: Data Sync Monitoring Step 364: Implement Payload Deletion (Cancel Sync) Button Description: Constructs a destructive administrative action allowing a farmer to forcibly delete an outbound payload from the sync queue if they know it contains corrupt intent. Reference: Sync Queue Addition Dependency: Build the Sync Queue Inspection Modal

Step 365 Group 104: Offline Payload Queue Inspection Phase 52: Data Sync Monitoring Step 365: Build Granular Operation Detail View Description: Implements an expandable list item behavior inside the queue modal, revealing the exact JSON mutation request structure (e.g., `Update Animal: Status -> Milking`). Reference: Transparent sync queue (user sees pending status) Dependency: Build the Sync Queue Inspection Modal

Step 366 Group 104: Offline Payload Queue Inspection Phase 52: Data Sync Monitoring Step 366: Implement the Conflict Stagnation Warning Description: Highlights any specific payload row persisting within the queue longer than 24 hours, applying an orange tag indicating structural rejection or persistent transmission failure. Reference: 5th fail: Move to "Manual Review Queue" Dependency: Build Granular Operation Detail View

Step 367 Group 104: Offline Payload Queue Inspection Phase 52: Data Sync Monitoring Step 367: Create the Queue Flush Automation Override Description: Provides a global command clearing the entire `sync_queue` database completely, explicitly designed as a final reset option for severely locked applications. Reference: Manual Review Queue Dependency: Implement Payload Deletion (Cancel Sync) Button

Step 368 Group 104: Offline Payload Queue Inspection Phase 52: Data Sync Monitoring Step 368: Render the Synchronized Checkmarks Post-Flush Description: Implements a transition where items successfully transferred transition visually to green checkmarks before gracefully animating out of the list view entirely. Reference: Successful sync removes item from queue. Dependency: Create the Queue Flush Automation Override

Step 369 Group 105: Welcome Screens & Language Selectors Phase 53: User Onboarding Engine Step 369: Build the Full-Screen Welcome Layout Component Description: Constructs the immersive introductory parent container defining the strict full-height, flex-based structural bounds utilized exclusively during the first-time application launch. Reference: 3. USER ONBOARDING FLOW Dependency: Assemble the Master App Shell

Step 370 Group 105: Welcome Screens & Language Selectors Phase 53: User Onboarding Engine Step 370: Implement the App Logo & Value Proposition Header Description: Assembles the prominent top-center graphical node rendering the Dairy Sathi branding logo alongside the localized primary multi-language slogan block. Reference: SCREEN 1: Welcome Screen Dependency: Build the Full-Screen Welcome Layout Component

Step 371 Group 105: Welcome Screens & Language Selectors Phase 53: User Onboarding Engine Step 371: Construct the Native Language Selection Grid Description: Implements three horizontally arranged, large-touch-target option cards explicitly rendering the text "ગુજરાતી", "हिंदी", and "English" in their native phonetic scripts. Reference: SCREEN 1: Welcome Screen Dependency: Implement the App Logo & Value Proposition Header

Step 372 Group 105: Welcome Screens & Language Selectors Phase 53: User Onboarding Engine Step 372: Build the Dynamic Language Real-Time Update Preview Description: Connects the selection grid to the i18n handler, guaranteeing that tapping a language card instantaneously transitions the "Continue" button and subtitle strings without reloading. Reference: SCREEN 1: Welcome Screen Dependency: Construct the Native Language Selection Grid

Step 373 Group 105: Welcome Screens & Language Selectors Phase 53: User Onboarding Engine Step 373: Implement the "Continue" Form Validation Blocker Description: Hardcodes UI logic rendering the primary footer advancement button into a disabled, grayed-out state permanently until an explicit language selection variable is actively detected. Reference: "Continue" button (large, primary color, enabled only after language selected) Dependency: Construct the Native Language Selection Grid

Step 374 Group 105: Welcome Screens & Language Selectors Phase 53: User Onboarding Engine Step 374: Save Initial Language Preference to Global State Description: Intercepts the click on the "Continue" button, extracting the actively selected linguistic preference and committing it synchronously to LocalStorage before routing forward. Reference: Language choice saved and used throughout app Dependency: Implement the "Continue" Form Validation Blocker

Step 375 Group 105: Welcome Screens & Language Selectors Phase 53: User Onboarding Engine Step 375: Transition to the Farm Profile Setup View Description: Programs the smooth React Router transition replacing the Welcome view entirely with the secondary data collection layout container. Reference: SCREEN 2: Farm Profile Setup Dependency: Save Initial Language Preference to Global State

Step 376 Group 105: Welcome Screens & Language Selectors Phase 53: User Onboarding Engine Step 376: Implement the Progress Indicator Header Description: Renders the static breadcrumb array anchoring the top of the onboarding sequence, communicating "Step 1 of 2" visually via progress dots or localized text. Reference: Progress indicator: "Step 1 of 2" Dependency: Transition to the Farm Profile Setup View

Step 377 Group 106: Initial Farm Setup & Walkthroughs Phase 53: User Onboarding Engine Step 377: Build the Farm Profile Setup Form Description: Constructs the specialized dual-input form layout explicitly requesting the required "Owner Name" and the completely optional "Farm Name" variable. Reference: SCREEN 2: Farm Profile Setup Dependency: Transition to the Farm Profile Setup View

Step 378 Group 106: Initial Farm Setup & Walkthroughs Phase 53: User Onboarding Engine Step 378: Implement Owner Name Mandatory Validation Description: Attaches a Zod validation schema dictating that the sequence cannot progress unless the Owner Name string evaluates to a minimum of two non-whitespace characters. Reference: Minimum 2 characters validation. Dependency: Build the Farm Profile Setup Form

Step 379 Group 106: Initial Farm Setup & Walkthroughs Phase 53: User Onboarding Engine Step 379: Construct the "Skip for Now" Secondary Action Description: Embeds a subdued gray button aligned to the left of the footer permitting farmers to bypass complex setup variables as long as the base mandatory Owner Name validates. Reference: "Skip for Now" button (gray, left side) Dependency: Implement Owner Name Mandatory Validation

Step 380 Group 106: Initial Farm Setup & Walkthroughs Phase 53: User Onboarding Engine Step 380: Build the Data Setup Options Selection Cards Description: Implements the final onboarding stage rendering massive cards for "Import Existing Data", "Start Fresh", or "Take Quick Tour", establishing the primary operational pathway. Reference: SCREEN 3: Data Setup Options Dependency: Construct the "Skip for Now" Secondary Action

Step 381 Group 106: Initial Farm Setup & Walkthroughs Phase 53: User Onboarding Engine Step 381: Implement "Import Existing Data" Pathway Description: Connects the selection of the Import card directly to the previously established IndexedDB JSON Upload Interface, routing the user to external file recovery. Reference: Option 1: Import Existing Data Dependency: Build the Data Setup Options Selection Cards

Step 382 Group 106: Initial Farm Setup & Walkthroughs Phase 53: User Onboarding Engine Step 382: Build the "Take Quick Tour" Interactive Sequence Description: Programs the sequence that bypasses setup, generates a mocked Dashboard view, and initiates the coach-mark series pointing to essential application UI touchpoints. Reference: "Show, Don't Tell": Use interactive coach marks instead of long text tutorials. Dependency: Build the Data Setup Options Selection Cards

Step 383 Group 106: Initial Farm Setup & Walkthroughs Phase 53: User Onboarding Engine Step 383: Construct the Spotlight Z-Index Overlay Component Description: Creates the specific darkened semi-transparent background capable of mapping a cut-out transparent circle directly over a targeted UI element to focus user attention during the tour. Reference: Z-Index: 999 spotlight effect Dependency: Build the "Take Quick Tour" Interactive Sequence

Step 384 Group 106: Initial Farm Setup & Walkthroughs Phase 53: User Onboarding Engine Step 384: Conclude Onboarding & Redirect to Dashboard Description: Executes the final state flag mutation marking `has_completed_onboarding = true`, forcefully tearing down the onboarding router stack and booting the primary Main Application Shell. Reference: Onboarding Sequence Dependency: Build the Data Setup Options Selection Cards

Step 385 Group 107: Global Error Boundary Components Phase 54: Error States & Fallbacks Step 385: Initialize the React Global Error Boundary Class Description: Implements the top-level React component catching asynchronous rendering crashes and runtime UI exceptions preventing complete white-screen failure states. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Assemble the Master App Shell

Step 386 Group 107: Global Error Boundary Components Phase 54: Error States & Fallbacks Step 386: Build the App Crash Fallback UI Shell Description: Renders a highly styled, non-intimidating full-screen error view offering apologies and rendering explicit data-safety reassurances: "Don't worry, your farm data is safe." Reference: Exception Handling & Edge Case Fallbacks Dependency: Initialize the React Global Error Boundary Class

Step 387 Group 107: Global Error Boundary Components Phase 54: Error States & Fallbacks Step 387: Implement Component-Level Retry Buttons Description: Constructs modular fallback states for individual widgets (e.g., Financial Chart) allowing a localized "Tap to Reload" action without refreshing the entire application. Reference: Exception Handling & Edge Case Fallbacks Dependency: Build the App Crash Fallback UI Shell

Step 388 Group 107: Global Error Boundary Components Phase 54: Error States & Fallbacks Step 388: Construct the Fatal Error Data Export Button Description: Embeds an emergency "Save Data" button directly inside the Crash Fallback UI, guaranteeing the user can invoke the JSON export sequence even if the application logic collapses. Reference: Data Integrity is Paramount Dependency: Build the App Crash Fallback UI Shell

Step 389 Group 107: Global Error Boundary Components Phase 54: Error States & Fallbacks Step 389: Build the Unhandled Promise Rejection Interceptor Description: Implements background handlers capturing uncaught JavaScript promise rejections, routing the exact error messages quietly into the `data_integrity_log` for diagnostic extraction. Reference: data\_integrity\_log Dependency: Initialize the React Global Error Boundary Class

Step 390 Group 107: Global Error Boundary Components Phase 54: Error States & Fallbacks Step 390: Implement Network Timeout Error Modals Description: Designs specific notification interfaces surfacing when external API calls (Gemini/Firebase) exceed 15 seconds, preventing the application from appearing endlessly frozen. Reference: Network timeout: Auto-retry with exponential backoff Dependency: Build the App Crash Fallback UI Shell

Step 391 Group 107: Global Error Boundary Components Phase 54: Error States & Fallbacks Step 391: Build Background Sync Failure Toasts Description: Constructs unobtrusive floating snackbar alerts confirming temporary connection drops, utilizing gray aesthetic tones to communicate "Paused" rather than red "Failure". Reference: 67. The "Honest" Offline Indicator Dependency: Initialize the React Global Error Boundary Class

Step 392 Group 107: Global Error Boundary Components Phase 54: Error States & Fallbacks Step 392: Create the Form Validation Global Alert Overlay Description: Adds a secondary catch-all alert triggered when deep, programmatic form submission validations fail unexpectedly, avoiding silent form submission rejections. Reference: Form Validation Error Dependency: Build the App Crash Fallback UI Shell

Step 393 Group 108: Empty State Illustrations & Prompts Phase 54: Error States & Fallbacks Step 393: Build the Universal Empty State Layout Container Description: Creates the standardized flexbox component responsible for centrally aligning SVGs, localized contextual text, and primary call-to-action buttons whenever lists yield zero elements. Reference: 11.2 Empty States Dependency: Build Core Layout Container

Step 394 Group 108: Empty State Illustrations & Prompts Phase 54: Error States & Fallbacks Step 394: Implement "No Animals Yet" Dashboard Graphic Description: Integrates the specific visual vector replacing the Herd Roster List when empty, deploying the localized text: "Start by adding your first animal." Reference: Empty State Dashboard When no animals yet added Dependency: Build the Universal Empty State Layout Container

Step 395 Group 108: Empty State Illustrations & Prompts Phase 54: Error States & Fallbacks Step 395: Construct "Add First Animal" Call to Action Description: Embeds a prominent pulse-animated button within the Animal Empty State directly invoking the "Add Animal Quick Form" router path. Reference: "Add New Animal" button prominent Dependency: Implement "No Animals Yet" Dashboard Graphic

Step 396 Group 108: Empty State Illustrations & Prompts Phase 54: Error States & Fallbacks Step 396: Build "No Active Alerts" Positive Feedback State Description: Designs the specialized positive-reinforcement empty state for the notification tray, visualizing a checkmark and messaging that "Your herd is completely up to date." Reference: 11.2 Empty States Dependency: Build the Universal Empty State Layout Container

Step 397 Group 108: Empty State Illustrations & Prompts Phase 54: Error States & Fallbacks Step 397: Implement "No Search Results found" Fallback UI Description: Constructs the specialized query-rejection state displaying a crossed magnifying glass icon and rendering dynamic instructions advising the user to clear filters or verify spelling. Reference: No Search Results icon magnifying glass with X Dependency: Build the Universal Empty State Layout Container

Step 398 Group 108: Empty State Illustrations & Prompts Phase 54: Error States & Fallbacks Step 398: Construct "No Financial Data" Chart Placeholder Description: Builds the specific blank-state replacement for Recharts instances, explaining briefly why the dashboard is hidden: "Add 5 income or expense records to unlock graphs." Reference: Build the Financial Chart Empty State Dependency: Build the Universal Empty State Layout Container

Step 399 Group 108: Empty State Illustrations & Prompts Phase 54: Error States & Fallbacks Step 399: Build the "Internet Needed" Feature Lock UI Description: Implements the conditional overlay that replaces advanced AI querying screens entirely when the local offline status returns true, avoiding raw HTTP request failures. Reference: Complex AI queries show "Internet needed" message gracefully Dependency: Build the Universal Empty State Layout Container

Step 400 Group 108: Empty State Illustrations & Prompts Phase 54: Error States & Fallbacks Step 400: Implement Smooth Fade Transitions for Empty States Description: Hooks CSS opacity transitions onto all layout containers ensuring that empty states fade gracefully into data views when new records are actively pushed into state. Reference: Animations are strictly functional, designed to preserve performance Dependency: Build the Universal Empty State Layout Container

**User**: Continue

**Gemini**: Step 401 Group 109: Touch Target Scalability (60dp logic) Phase 55: Accessibility Standards Verification Step 401: Build Touch Target Audit Utility Description: Implements a development-only scanning script that traverses the active DOM to strictly verify every interactive button, link, and input meets the minimum 60dp physical dimensions requirement. Reference: 83. Accessibility Standards, 1. The "Native" UI Standard Dependency: Implement Smooth Fade Transitions for Empty States

Step 402 Group 109: Touch Target Scalability (60dp logic) Phase 55: Accessibility Standards Verification Step 402: Implement Global Padding Overrides Description: Configures the root Tailwind layout engine to universally expand standard margin and padding boundaries, preventing tightly clustered interactive elements from causing accidental taps. Reference: Component Library II (Inputs & Forms - The "Fat Finger" Rule) Dependency: Build Touch Target Audit Utility

Step 403 Group 109: Touch Target Scalability (60dp logic) Phase 55: Accessibility Standards Verification Step 403: Enforce FAB Safe Zones Description: Defines absolute spatial bounding boxes around the Floating Action Button (FAB) to ensure lower-screen scrolling components never overlap the primary navigation interaction zone. Reference: Context-Aware FAB, Navigation Structure (Header, Bottom Nav, Hamburger Menu, FAB) Dependency: Implement Global Padding Overrides

Step 404 Group 109: Touch Target Scalability (60dp logic) Phase 55: Accessibility Standards Verification Step 404: Build Form Input Spacing Guards Description: Applies the "Fat Finger" rule to all text inputs and dropdowns, mandating a minimum 16px clear space between vertical input rows to accommodate rural users with limited motor precision. Reference: Component Library II (Inputs & Forms - The "Fat Finger" Rule) Dependency: Enforce FAB Safe Zones

Step 405 Group 109: Touch Target Scalability (60dp logic) Phase 55: Accessibility Standards Verification Step 405: Implement "Fat Finger" Slider Components Description: Replaces default HTML range inputs with heavily styled, oversized thumb sliders for inputs like "Expected Profit Margin" or "Lactation Estimation" to ensure fluid drag accessibility. Reference: 83. Accessibility Standards Dependency: Build Form Input Spacing Guards

Step 406 Group 109: Touch Target Scalability (60dp logic) Phase 55: Accessibility Standards Verification Step 406: Develop Expanded Checkbox/Radio Boundaries Description: Wraps all boolean input components within extended, clickable label wrappers, allowing the user to tap anywhere within the text row rather than hunting for the tiny specific circular radio icon. Reference: 1. The "Native" UI Standard Dependency: Implement "Fat Finger" Slider Components

Step 407 Group 109: Touch Target Scalability (60dp logic) Phase 55: Accessibility Standards Verification Step 407: Configure Tab Navigation Hit Boxes Description: Expands the interactive hit area of the 5-Tab Bottom Navigation bar to consume exactly 20% of the screen width per tab, stretching invisibly to the bottom edge of the device display. Reference: 60. The 5-Tab Bottom Navigation Dependency: Develop Expanded Checkbox/Radio Boundaries

Step 408 Group 109: Touch Target Scalability (60dp logic) Phase 55: Accessibility Standards Verification Step 408: Create Interactive Element Collision Detector Description: Implements a client-side layout interceptor that dynamically checks for overlapping Z-indexes on interactive elements, automatically appending bottom padding to lists if they fall behind the bottom navigation. Reference: 83. Accessibility Standards Dependency: Configure Tab Navigation Hit Boxes

Step 409 Group 110: Screen Reader Label Validations Phase 55: Accessibility Standards Verification Step 409: Implement ARIA Live Region Broadcasters Description: Configures React components containing dynamic updates (e.g., Background Sync status, Alert Tray counts) to utilize `aria-live` attributes, forcing screen readers to announce critical data changes immediately. Reference: 83. Accessibility Standards Dependency: Create Interactive Element Collision Detector

Step 410 Group 110: Screen Reader Label Validations Phase 55: Accessibility Standards Verification Step 410: Build Gujarati/Hindi Semantic Aria-Labels Description: Expands the core i18n JSON dictionary to include hidden screen-reader-specific strings, ensuring auditory navigation labels are fully translated into the farmer's native dialect. Reference: Language & Localization (i18n) Architecture Dependency: Implement ARIA Live Region Broadcasters

Step 411 Group 110: Screen Reader Label Validations Phase 55: Accessibility Standards Verification Step 411: Configure Image & Icon Alt-Text Fallbacks Description: Injects strict structural linting rules failing the build if any informational SVG or Image tag across the application lacks a localized, descriptive `alt` or `aria-label` property. Reference: 83. Accessibility Standards Dependency: Build Gujarati/Hindi Semantic Aria-Labels

Step 412 Group 110: Screen Reader Label Validations Phase 55: Accessibility Standards Verification Step 412: Enforce Form Error Screen-Reader Focus Description: Programs the validation engine so that upon form submission failure, the browser's focus is forcefully redirected to the topmost input containing an error, reading the localized Zod error string aloud. Reference: 104.8 Exception Handling & Edge Case Fallbacks, Strict Business Logic Dependency: Configure Image & Icon Alt-Text Fallbacks

Step 413 Group 110: Screen Reader Label Validations Phase 55: Accessibility Standards Verification Step 413: Build Modal Focus Trapping Hooks Description: Develops a layout hook guaranteeing that when a modal (like the Courtroom Conflict UI) is open, keyboard and screen-reader navigation is strictly trapped inside the modal overlay and cannot interact with the hidden background DOM. Reference: 83. Accessibility Standards Dependency: Enforce Form Error Screen-Reader Focus

Step 414 Group 110: Screen Reader Label Validations Phase 55: Accessibility Standards Verification Step 414: Implement Sequential Keyboard Tab Navigation Description: Audits and explicitly defines `tabIndex` sequences across the "Add Animal" and "Record Milk" forms to ensure logical, sequential flow for users navigating via connected accessibility hardware. Reference: 83. Accessibility Standards Dependency: Build Modal Focus Trapping Hooks

Step 415 Group 110: Screen Reader Label Validations Phase 55: Accessibility Standards Verification Step 415: Create "Skip to Content" Hidden Triggers Description: Implements an invisible, focusable absolute-positioned anchor at the top of the app shell allowing screen-reader users to bypass the repeating header navigation and jump directly to the primary view content. Reference: 83. Accessibility Standards Dependency: Implement Sequential Keyboard Tab Navigation

Step 416 Group 110: Screen Reader Label Validations Phase 55: Accessibility Standards Verification Step 416: Construct Contextual State Announcements (e.g., "Syncing") Description: Enhances network connectivity hooks to emit silent accessibility announcements (e.g., "Offline Mode Enabled. Changes will be saved locally.") to notify visually impaired farmers of changing system states. Reference: 83. Accessibility Standards, 67. The "Honest" Offline Indicator Dependency: Create "Skip to Content" Hidden Triggers

Step 417 Group 111: Computed Fields Pre-calculation Optimization Phase 56: Client-Side Performance Constraints Step 417: Initialize React useMemo Global Hooks Description: Audits the application root to encapsulate all heavy data mapping and filtering functions within `useMemo` hooks, preventing unnecessary CPU recalculations during standard UI state changes. Reference: 74. Performance Requirements & Budgets Dependency: Construct Contextual State Announcements (e.g., "Syncing")

Step 418 Group 111: Computed Fields Pre-calculation Optimization Phase 56: Client-Side Performance Constraints Step 418: Build Age Calculation Memoization Description: Implements a specific caching layer for the complex Date-of-Birth to precise Age string (Years/Months) calculation algorithm, evaluating it only once upon initial entity render. Reference: Performance Requirements, Age Calculation Dependency: Initialize React useMemo Global Hooks

Step 419 Group 111: Computed Fields Pre-calculation Optimization Phase 56: Client-Side Performance Constraints Step 419: Implement Lactation Day Caching Description: Optimizes the "Days In Milk" mathematical delta by computing the value dynamically once per application launch and caching the result per animal ID for the remainder of the session. Reference: 74. Performance Requirements & Budgets Dependency: Build Age Calculation Memoization

Step 420 Group 111: Computed Fields Pre-calculation Optimization Phase 56: Client-Side Performance Constraints Step 420: Construct Financial Range Subtotal Cache Description: Builds a robust pre-calculation hook that stores the computed net-profit values of common queries (e.g., "This Month", "Last Month") in local memory to allow instant swiping between dashboard tabs. Reference: Provide instant, offline calculations of Net Profit Dependency: Implement Lactation Day Caching

Step 421 Group 111: Computed Fields Pre-calculation Optimization Phase 56: Client-Side Performance Constraints Step 421: Develop Offline Search Index Throttler Description: Implements a debouncing wrapper around the MiniSearch background population routine, ensuring the heavy document indexing process does not lock the main UI thread during initial app load. Reference: 74. Performance Requirements & Budgets, Client-side search: MiniSearch with transliteration Dependency: Construct Financial Range Subtotal Cache

Step 422 Group 111: Computed Fields Pre-calculation Optimization Phase 56: Client-Side Performance Constraints Step 422: Build Worker-Thread Delegate for Heavy Math Description: Moves the intensely expensive operations—like aggregating the 12-month farm-wide P&L arrays or parsing massive OCR payloads—off the main thread entirely via HTML5 Web Workers to guarantee 60fps scrolling. Reference: Performance Requirements Dependency: Develop Offline Search Index Throttler

Step 423 Group 111: Computed Fields Pre-calculation Optimization Phase 56: Client-Side Performance Constraints Step 423: Configure Redux/Context Selector Reselection Description: Re-engineers Context consumers to pull only explicitly required primitive values rather than subscribing to massive nested state objects, halting the cascading re-render loops common in complex forms. Reference: 74. Performance Requirements & Budgets Dependency: Build Worker-Thread Delegate for Heavy Math

Step 424 Group 111: Computed Fields Pre-calculation Optimization Phase 56: Client-Side Performance Constraints Step 424: Implement Chart Data Array Downsampling Description: Creates an algorithmic smoothing function for Recharts that automatically averages and truncates timeline arrays containing more than 30 data points, preventing SVG rendering lag on budget mobile CPUs. Reference: 74. Performance Requirements & Budgets Dependency: Configure Redux/Context Selector Reselection

Step 425 Group 111: Computed Fields Pre-calculation Optimization Phase 56: Client-Side Performance Constraints Step 425: Create Background Pre-fetching Routines Description: Develops logic that predicts likely user navigation (e.g., clicking on an animal profile from the dashboard) and silently queries Dexie.js for that entity's sub-tables a few milliseconds before the tap occurs. Reference: Performance Requirements Dependency: Implement Chart Data Array Downsampling

Step 426 Group 112: Virtual List State Memoization Phase 56: Client-Side Performance Constraints Step 426: Configure React Window Resize Observers Description: Attaches highly efficient DOM resize listeners to the virtualized animal list component, ensuring the `react-window` viewport dynamically adjusts without stuttering when the mobile keyboard expands. Reference: Component Library II (Inputs & Forms), Infinite Scroll Dependency: Create Background Pre-fetching Routines

Step 427 Group 112: Virtual List State Memoization Phase 56: Client-Side Performance Constraints Step 427: Implement Row Height Measurement Caching Description: Builds a measurement cache preserving the exact pixel height of previously rendered variable-content rows (e.g., alert cards with long text), allowing the virtual list engine to skip expensive recalculations. Reference: Performance Requirements Dependency: Configure React Window Resize Observers

Step 428 Group 112: Virtual List State Memoization Phase 56: Client-Side Performance Constraints Step 428: Build Animal Feed Component Pure-Render Functions Description: Refactors the core Animal List Row UI component into a `React.PureComponent` (or `React.memo`), strictly shallow-comparing its props so it ignores all renders that do not directly alter its specific data. Reference: 74. Performance Requirements & Budgets Dependency: Implement Row Height Measurement Caching

Step 429 Group 112: Virtual List State Memoization Phase 56: Client-Side Performance Constraints Step 429: Construct Image Off-Screen Lazy Loader Description: Enhances the virtual scrolling arrays by enforcing that heavy Base64 image strings (like animal profile photos) only decode and inject into the DOM when they are within 100 pixels of the active viewport. Reference: Performance Requirements Dependency: Build Animal Feed Component Pure-Render Functions

Step 430 Group 112: Virtual List State Memoization Phase 56: Client-Side Performance Constraints Step 430: Develop Scroll Position Preservation Hook Description: Creates a session memory wrapper that continuously saves the user's Y-axis scroll coordinates on the Animal List. When navigating back from an individual profile, it restores the list exactly where the user left off. Reference: Interaction Patterns & Gestures Dependency: Construct Image Off-Screen Lazy Loader

Step 431 Group 112: Virtual List State Memoization Phase 56: Client-Side Performance Constraints Step 431: Implement DOM Node Recycling Pool Description: Configures the virtualized renderer to explicitly recycle internal div containers as they scroll out of view, overwriting their content rather than destroying and recreating nodes, satisfying budget device constraints. Reference: Performance Requirements Dependency: Develop Scroll Position Preservation Hook

Step 432 Group 112: Virtual List State Memoization Phase 56: Client-Side Performance Constraints Step 432: Build Pagination Debounce Handlers Description: Implements a strict 300ms debounce buffer on the scroll-to-bottom trigger, preventing rapid consecutive API fires to IndexedDB when the user hits the floor of the Animal Roster aggressively. Reference: Infinite Scroll Dependency: Implement DOM Node Recycling Pool

Step 433 Group 112: Virtual List State Memoization Phase 56: Client-Side Performance Constraints Step 433: Create Empty-State Virtual List Intercepts Description: Integrates a boundary check within the virtual list logic that seamlessly swaps out the complex scroll engine for a static, lightweight Empty State illustration component if the source array is completely empty. Reference: Empty State Dashboard When no animals yet added Dependency: Build Pagination Debounce Handlers

Step 434 Group 112: Virtual List State Memoization Phase 56: Client-Side Performance Constraints Step 434: Configure Render-Ahead Threshold Buffers Description: Programs the virtualization configuration to proactively render 5 invisible rows above and 10 invisible rows below the visible screen, masking slow scroll-rendering times on older Android operating systems. Reference: Data Chunking: The initial load renders 30 items Dependency: Create Empty-State Virtual List Intercepts

Step 435 Group 113: App Lifecycle Event Hooks Phase 57: App Lifecycle Triggers Step 435: Initialize Global AppState Event Listener Description: Binds native browser Visibility API listeners (or Android lifecycle hooks via Appilix wrapper) to detect the exact millisecond the application is minimized, sent to the background, or brought into the foreground. Reference: 12. PWA Features & Lifecycle Management Dependency: Configure Render-Ahead Threshold Buffers

Step 436 Group 113: App Lifecycle Event Hooks Phase 57: App Lifecycle Triggers Step 436: Build Background Freeze State Handlers Description: Programs the logic executed upon app minimization to immediately pause all active IndexedDB queries, halt UI animation loops, and freeze background Gemini API transmissions to strictly conserve device battery. Reference: 12. PWA Features & Lifecycle Management Dependency: Initialize Global AppState Event Listener

Step 437 Group 113: App Lifecycle Event Hooks Phase 57: App Lifecycle Triggers Step 437: Implement Foreground Sync Queue Resume Description: Creates the automatic trigger that fires when the user brings the app back to the active foreground. It evaluates the network status and instantly kicks the Service Worker to resume any stalled outbound Firebase payloads. Reference: Offline Sync & Conflict Resolution Dependency: Build Background Freeze State Handlers

Step 438 Group 113: App Lifecycle Event Hooks Phase 57: App Lifecycle Triggers Step 438: Construct Session Timeout Lock Re-arm Description: Implements security logic checking the timestamp delta between app minimization and foregrounding. If the app was backgrounded for more than 15 minutes, it forces the user to re-authenticate via the PIN screen. Reference: Security & Access Control Dependency: Implement Foreground Sync Queue Resume

Step 439 Group 113: App Lifecycle Event Hooks Phase 57: App Lifecycle Triggers Step 439: Develop Background AI Task Dispatcher Description: Enables the specific Service Worker cron logic responsible for utilizing the dormant 2 AM to 4 AM window to execute complex local anomaly detection and AI report generations while the device is sleeping. Reference: AI Processing Queue: Processes complex queries silently between 2 AM and 4 AM Dependency: Construct Session Timeout Lock Re-arm

Step 440 Group 113: App Lifecycle Event Hooks Phase 57: App Lifecycle Triggers Step 440: Create Inactive Memory Purge Routine Description: Implements a performance safeguard clearing out temporary caches (like the MiniSearch indexes or parsed OCR Blobs) if the application remains in the background, freeing up vital RAM for the OS. Reference: 74. Performance Requirements & Budgets Dependency: Develop Background AI Task Dispatcher

Step 441 Group 113: App Lifecycle Event Hooks Phase 57: App Lifecycle Triggers Step 441: Implement Tab Visibility API Connectors Description: Bridges the HTML5 Page Visibility API to the Recharts instances, forcing animated chart drawings to reset and execute only once the user's viewport has actually rendered the graph on screen. Reference: 12. PWA Features & Lifecycle Management Dependency: Create Inactive Memory Purge Routine

Step 442 Group 113: App Lifecycle Event Hooks Phase 57: App Lifecycle Triggers Step 442: Build Foreground UX Refresh Triggers Description: Programs a subtle background hook that silently refreshes the local dashboard aggregates (e.g., incrementing Days in Milk or escalating Alert colors) automatically if a new calendar day began while the app was backgrounded. Reference: 12. PWA Features & Lifecycle Management Dependency: Implement Tab Visibility API Connectors

Step 443 Group 114: Auto-Archiving Dead Record Routines Phase 57: App Lifecycle Triggers Step 443: Define the "Dead Record" Time Thresholds Description: Establishes the static global configuration defining exactly when records become stale (e.g., Dismissed Alerts > 30 days old, Resolved Health Treatments > 365 days old, Activity Logs > 5 years old). Reference: Audit | Nightly Client-Side Audit (8 Categories) + Auto-Archiving Dependency: Build Foreground UX Refresh Triggers

Step 444 Group 114: Auto-Archiving Dead Record Routines Phase 57: App Lifecycle Triggers Step 444: Build the Nightly Archival Background Scanner Description: Implements the scheduled local database task traversing historical logs and isolating entities that have legally exceeded the defined data usefulness thresholds. Reference: Nightly Client-Side Audit (8 Categories) + Auto-Archiving Dependency: Define the "Dead Record" Time Thresholds

Step 445 Group 114: Auto-Archiving Dead Record Routines Phase 57: App Lifecycle Triggers Step 445: Implement Cold-Storage Dexie Table Migration Description: Creates the automated transition function shifting identified "Dead Records" from the highly indexed active operational tables into isolated, stringified JSON "cold storage" blobs within IndexedDB to preserve indexing speed. Reference: Nightly Client-Side Audit (8 Categories) + Auto-Archiving Dependency: Build the Nightly Archival Background Scanner

Step 446 Group 114: Auto-Archiving Dead Record Routines Phase 57: App Lifecycle Triggers Step 446: Construct Silent UI De-cluttering Logic Description: Programs the overarching queries feeding the Timeline and Health Registers to explicitly ignore and bypass the cold-storage blobs, instantly improving UI rendering speeds on older, long-running farm accounts. Reference: Performance Requirements Dependency: Implement Cold-Storage Dexie Table Migration

Step 447 Group 114: Auto-Archiving Dead Record Routines Phase 57: App Lifecycle Triggers Step 447: Develop Financial Ledger Archive Bypass Description: Enforces a strict schema exception ensuring that `financial_transactions` are absolutely immune to standard auto-archiving, preserving them indefinitely for tax, loan, and macro-economic reporting integrity. Reference: 5. Data Preservation Dependency: Construct Silent UI De-cluttering Logic

Step 448 Group 114: Auto-Archiving Dead Record Routines Phase 57: App Lifecycle Triggers Step 448: Create Ancestry Lineage Preservation Check Description: Builds a complex validation rule that blocks the archiving of any historical animal record, regardless of age or deceased status, if that animal still serves as a referenced Dam or Sire to a living entity. Reference: Offspring records (animal remains as parent reference) Dependency: Develop Financial Ledger Archive Bypass

Step 449 Group 114: Auto-Archiving Dead Record Routines Phase 57: App Lifecycle Triggers Step 449: Implement Archive Search Toggle Integration Description: Enhances the global MiniSearch overlay with a subtle "Include Archived Records" checkbox, allowing users to manually expand their search scope into the cold-storage blobs if attempting deep historical lookups. Reference: Search Functionality Details Dependency: Create Ancestry Lineage Preservation Check

Step 450 Group 114: Auto-Archiving Dead Record Routines Phase 57: App Lifecycle Triggers Step 450: Build the Auto-Archive Audit Logger Description: Connects the nightly archival worker to the `data_integrity_log`, recording an exact summary count of the records successfully compressed and moved into cold storage for transparency. Reference: data\_integrity\_log Dependency: Implement Archive Search Toggle Integration

Step 451 Group 115: OS-Level Notification API Handlers Phase 58: Notification Interactions Step 451: Initialize the HTML5 Notification API Wrapper Description: Establishes the secure client-side interface calling `Notification.requestPermission()`, translating the native browser push capabilities into a standardized internal React service hook. Reference: 12. PWA Features & Lifecycle Management, 14. COMPLETE ALERT SYSTEM RULES Dependency: Build the Auto-Archive Audit Logger

Step 452 Group 115: OS-Level Notification API Handlers Phase 58: Notification Interactions Step 452: Build Service Worker Push Event Listeners Description: Implements the Workbox background listener specifically designed to receive incoming FCM (Firebase Cloud Messaging) payloads, parsing the data block and executing `self.registration.showNotification`. Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Initialize the HTML5 Notification API Wrapper

Step 453 Group 115: OS-Level Notification API Handlers Phase 58: Notification Interactions Step 453: Construct Local Scheduled Notification Emitters Description: Develops the offline-capable notification generator allowing the system to securely queue localized 6 AM "Daily Summary" alerts directly from IndexedDB data without requiring a cloud-side Firebase trigger. Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Build Service Worker Push Event Listeners

Step 454 Group 115: OS-Level Notification API Handlers Phase 58: Notification Interactions Step 454: Implement Notification Permission State Sync Description: Binds the local application Settings view directly to the true OS-level permission state. If the user revokes permissions via Android settings, the app UI dynamically reflects the blocked state and advises restoration. Reference: Permissions: Camera, Storage, Location, Internet Dependency: Construct Local Scheduled Notification Emitters

Step 455 Group 115: OS-Level Notification API Handlers Phase 58: Notification Interactions Step 455: Create Priority-Based Alert Routing Logic Description: Integrates the Alert Engine hierarchy to block "Yellow" and "Orange" notifications from emitting push events, allowing only "Red" (Critical) actions like "Dry Period Expired" to actively ring the farmer's device. Reference: Alert Priority Color Progression Dependency: Implement Notification Permission State Sync

Step 456 Group 115: OS-Level Notification API Handlers Phase 58: Notification Interactions Step 456: Develop the Notification Vibration & Sound Profiles Description: Embeds specific device interaction patterns within the notification payload, defining distinct vibration rhythms or requesting system priority to ensure critical veterinary alarms cut through farm noise. Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Create Priority-Based Alert Routing Logic

Step 457 Group 115: OS-Level Notification API Handlers Phase 58: Notification Interactions Step 457: Build Notification Payload Sanitizer Description: Implements a formatting function taking complex localized error strings or data objects and stripping them down to bare, human-readable text maximums (e.g., 50 chars) suitable for constricted lock-screen displays. Reference: 1. The "Native" UI Standard Dependency: Develop the Notification Vibration & Sound Profiles

Step 458 Group 115: OS-Level Notification API Handlers Phase 58: Notification Interactions Step 458: Implement Offline-Queued Push Resync Description: Creates a validation check that runs during the transition to online mode. If critical notifications were suppressed due to lack of connection to FCM, the system groups them and fires a single consolidated "Missed Alerts" push. Reference: Offline Sync & Conflict Resolution Dependency: Build Notification Payload Sanitizer

Step 459 Group 116: Deep Linking from Alert Taps Phase 58: Notification Interactions Step 459: Configure React Router Deep Link Listeners Description: Extends the root application router to parse incoming launch intent URLs or clicked notification payloads, capturing attached ID parameters to explicitly dictate the initial rendered UI view. Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Implement Offline-Queued Push Resync

Step 460 Group 116: Deep Linking from Alert Taps Phase 58: Notification Interactions Step 460: Build Alert ID to URL Path Mapping Engine Description: Constructs a centralized switch statement translating internal alert type codes (e.g., `ALERT_TYPE_3_DRY_PHASE`) directly into specific internal routing destinations (e.g., `/animal/123/edit/status`). Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Configure React Router Deep Link Listeners

Step 461 Group 116: Deep Linking from Alert Taps Phase 58: Notification Interactions Step 461: Implement Animal Profile Direct Jump Handler Description: Develops the navigation pathway forcing the app shell to immediately mount a specific Individual Animal Profile view bypassing the dashboard when a user taps a notification concerning that specific cow. Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Build Alert ID to URL Path Mapping Engine

Step 462 Group 116: Deep Linking from Alert Taps Phase 58: Notification Interactions Step 462: Construct Health Form Auto-Population Router Description: Enhances the deep-link handler so that tapping a "Deworming Due" alert not only opens the Health Form but automatically pre-fills the UI dropdowns with the required procedure and targeted animal ID. Reference: 14. COMPLETE ALERT SYSTEM RULES Dependency: Implement Animal Profile Direct Jump Handler

Step 463 Group 116: Deep Linking from Alert Taps Phase 58: Notification Interactions Step 463: Develop Financial Payment Screen Redirects Description: Creates the specific routing listener that triggers when an "Outstanding Debt Due" notification is clicked, bridging the user straight into the Ledger's debt resolution interface. Reference: Loan Recovery from Farmers Dependency: Construct Health Form Auto-Population Router

Step 464 Group 116: Deep Linking from Alert Taps Phase 58: Notification Interactions Step 464: Create Missing Record Deep Link Intercepts Description: Programs the routing logic to elegantly handle the scenario where a notification points to a record that was deleted between the time the alert fired and the user tapped it, rendering a localized "Record removed" toast. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Develop Financial Payment Screen Redirects

Step 465 Group 116: Deep Linking from Alert Taps Phase 58: Notification Interactions Step 465: Implement Notification Tray Auto-Dismiss on Tap Description: Ensures that once a deep-link is executed and the required action is resolved within the application, the corresponding local Dexie alert is instantly marked complete and stripped from the OS tray. Reference: Auto-Clear: When follow-up done OR status equals Recovered Dependency: Create Missing Record Deep Link Intercepts

Step 466 Group 116: Deep Linking from Alert Taps Phase 58: Notification Interactions Step 466: Build Authentication Intercept Post-Link Description: Intercepts the deep-linking navigation flow if the Session Timeout Lock is active. Stores the destination URL in memory, forces the PIN screen, and automatically resumes the deep-link execution upon successful unlock. Reference: Security & Access Control Dependency: Implement Notification Tray Auto-Dismiss on Tap

Step 467 Group 116: Deep Linking from Alert Taps Phase 58: Notification Interactions Step 467: Construct Invalid Link Fallback Routing Description: Serves as the ultimate safety net. If a notification contains a malformed deep-link or references a broken view architecture, the router seamlessly intercepts the crash and drops the user onto the main Dashboard. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Build Authentication Intercept Post-Link

Step 468 Group 117: Nightly Client-Side Validation Scans Phase 59: Background Integrity Audits Step 468: Initialize the Nightly Audit Worker Thread Description: Activates a dedicated, locally executing background script mandated to run purely on the client-side at midnight to silently scan the entire SQLite/IndexedDB footprint for logical corruption. Reference: Audit | Nightly Client-Side Audit (8 Categories) + Auto-Archiving Dependency: Construct Invalid Link Fallback Routing

Step 469 Group 117: Nightly Client-Side Validation Scans Phase 59: Background Integrity Audits Step 469: Build Orphaned Record Detection Query Description: Implements the specific audit routine isolating any underlying health, milk, or financial records that point to an `animal_id` that no longer structurally exists in the active or deleted animal master tables. Reference: Nightly Client-Side Audit (8 Categories) Dependency: Initialize the Nightly Audit Worker Thread

Step 470 Group 117: Nightly Client-Side Validation Scans Phase 59: Background Integrity Audits Step 470: Implement Chronological Mismatch Scanner (Heat/AI/PD) Description: Programs a strict background validation that iteratively loops through all linked breeding cycles, flagging impossibilities like a Pregnancy Diagnosis (PD) logged logically before the Artificial Insemination (AI) occurred. Reference: Category A: Time-Bound Validation, Nightly Client-Side Audit Dependency: Build Orphaned Record Detection Query

Step 471 Group 117: Nightly Client-Side Validation Scans Phase 59: Background Integrity Audits Step 471: Construct Lactation Sequence Gap Identifier Description: Develops an audit check that reviews an animal's entire calving history, alerting the system if a female jumps from "Lactation 1" to "Lactation 3" without the required intervening data points. Reference: Category A: Time-Bound Validation Dependency: Implement Chronological Mismatch Scanner (Heat/AI/PD)

Step 472 Group 117: Nightly Client-Side Validation Scans Phase 59: Background Integrity Audits Step 472: Develop Financial Double-Entry Reconciliation Hook Description: Creates the background math loop that forcefully recalculates every individual item in the ledger and compares the sum against the cached Dashboard Total. If a discrepancy exists, the cache is flagged as corrupt. Reference: Strict Calculation Boundary: Enforce absolute deterministic accounting. Dependency: Construct Lactation Sequence Gap Identifier

Step 473 Group 117: Nightly Client-Side Validation Scans Phase 59: Background Integrity Audits Step 473: Create Duplicate Tag ID Background Sweeper Description: Implements the audit looking for instances where a multi-device sync conflict resolution accidentally resulted in two separate database entities retaining the exact same active government ear-tag number. Reference: Category E: Duplicate Prevention Dependency: Develop Financial Double-Entry Reconciliation Hook

Step 474 Group 117: Nightly Client-Side Validation Scans Phase 59: Background Integrity Audits Step 474: Implement Null "Required Field" Hunter Description: Constructs the final integrity scan isolating critical entities that somehow bypassed Zod validation and entered the database containing null variables for mandatory biological constraints like Species or Gender. Reference: Nightly Client-Side Audit (8 Categories) Dependency: Create Duplicate Tag ID Background Sweeper

Step 475 Group 117: Nightly Client-Side Validation Scans Phase 59: Background Integrity Audits Step 475: Build the Audit Report Generation Logic Description: Serializes the output of the 8 distinct diagnostic scans into a secure JSON string, logging the consolidated result into the `data_integrity_log` for tracking system health over time. Reference: data\_integrity\_log, Nightly Client-Side Audit (8 Categories) Dependency: Implement Null "Required Field" Hunter

Step 476 Group 117: Nightly Client-Side Validation Scans Phase 59: Background Integrity Audits Step 476: Configure Auto-Repair Prompts for Audit Findings Description: Implements the visual side of the audit system. If critical anomalies are found, a "Data Health Warning" badge is surfaced in the settings UI, inviting the farmer to click and manually correct the misaligned records. Reference: Two-step intelligent handling: Step 1 - Auto-Correct Prompt Dependency: Build the Audit Report Generation Logic

Step 477 Group 118: Recursive Soft Delete Protections Phase 59: Background Integrity Audits Step 477: Implement Hierarchical Soft-Delete Cascade Logic Description: Programs the specific function intercepting a user's attempt to delete a parent record (like a Farm profile). The cascade ensures the `is_active: false` flag sequentially cascades down to every single owned animal and ledger entry. Reference: 5. Data Preservation, Core Principle: Complete historical data remains linked Dependency: Configure Auto-Repair Prompts for Audit Findings

Step 478 Group 118: Recursive Soft Delete Protections Phase 59: Background Integrity Audits Step 478: Build Offspring Orphan Protection Intercept Description: Enforces a critical boundary checking if an animal targeted for deletion currently has living offspring in the roster. The UI throws a strict warning explaining that the parent lineage will be preserved textually before proceeding. Reference: Offspring records (animal remains as parent reference) Dependency: Implement Hierarchical Soft-Delete Cascade Logic

Step 479 Group 118: Recursive Soft Delete Protections Phase 59: Background Integrity Audits Step 479: Construct Financial Linkage Deletion Blockers Description: Creates the strict accounting lock. If a farmer attempts to delete a bulk milk yield entry that has already been tied to a "Sold" revenue transaction, the system blocks the deletion entirely to prevent breaking the tax ledger. Reference: This schema operationalizes your "Sold-First" rule Dependency: Build Offspring Orphan Protection Intercept

Step 480 Group 118: Recursive Soft Delete Protections Phase 59: Background Integrity Audits Step 480: Develop "Undo" Buffer for Accidental Deletes Description: Implements a temporary 10-second cache utilizing a visual Snackbar after a destructive operation occurs, maintaining the pre-delete payload locally to allow for instant restoration if tapped. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Construct Financial Linkage Deletion Blockers

Step 481 Group 118: Recursive Soft Delete Protections Phase 59: Background Integrity Audits Step 481: Implement Cascading UI View Updates on Delete Description: Assures that upon a successful soft-delete completion, the event instantly filters out the entity from all active Dashboard lists, Virtualized Rosters, and MiniSearch memory indexes without requiring a page reload. Reference: Animal Status Management (Active/Archived) Dependency: Develop "Undo" Buffer for Accidental Deletes

Step 482 Group 118: Recursive Soft Delete Protections Phase 59: Background Integrity Audits Step 482: Create Hard-Delete Scrubbing Nightly Job Description: Programs a strict maintenance job that searches the entire database for records explicitly flagged with `is_active: false` for longer than 365 days, executing a final, permanent hard-deletion of the nodes from IndexedDB. Reference: Nightly Client-Side Audit (8 Categories) + Auto-Archiving Dependency: Implement Cascading UI View Updates on Delete

Step 483 Group 118: Recursive Soft Delete Protections Phase 59: Background Integrity Audits Step 483: Build Soft-Deleted Record Search Exclusion Description: Implements specific constraints within the AI context injection and RAG pipelines ensuring that no soft-deleted records are accidentally serialized and fed to Gemini as part of active farm context summaries. Reference: Retrieval-Augmented Generation (RAG) Dependency: Create Hard-Delete Scrubbing Nightly Job

Step 484 Group 118: Recursive Soft Delete Protections Phase 59: Background Integrity Audits Step 484: Configure Recursive Restoration Handlers Description: Develops the inverse to the cascade logic. If a parent entity is successfully pulled out of the deep archive, the system correctly traverses the child objects and reverses their `is_active` flags back to true. Reference: Animal Status Management (Active/Archived) Dependency: Build Soft-Deleted Record Search Exclusion

Step 485 Group 119: Client-side Database Upgrade Routines Phase 60: Schema Versioning & Data Migration Step 485: Initialize Dexie.js Schema Version Controller Description: Configures the critical core IndexedDB versioning engine mapping directly to `Version 3.2.0`, preparing the architecture to handle seamless structural upgrades without wiping local storage. Reference: Data Migration & Versioning Strategy, Database Schema Version 3.2.0 Dependency: Configure Recursive Restoration Handlers

Step 486 Group 119: Client-side Database Upgrade Routines Phase 60: Schema Versioning & Data Migration Step 486: Build Version v3.1.0 to v3.2.0 Delta Mapper Description: Implements the exact programmatic translation logic required to upgrade the schema format from older versions. Maps legacy generic tables directly into the newly introduced split normalized structures (e.g., `production_records`). Reference: Type C: Breaking (MAJOR bump) Example: V3.2.0 Dependency: Initialize Dexie.js Schema Version Controller

Step 487 Group 119: Client-side Database Upgrade Routines Phase 60: Schema Versioning & Data Migration Step 487: Implement IndexedDB Structural Alteration Hooks Description: Programs the execution scripts that actually mutate the local Dexie store configurations, safely adding new compound indexes and creating new tables before altering the enclosed row data. Reference: Database Indexing, Query Optimization & Search Dependency: Build Version v3.1.0 to v3.2.0 Delta Mapper

Step 488 Group 119: Client-side Database Upgrade Routines Phase 60: Schema Versioning & Data Migration Step 488: Construct Data Type Casting Migration Workers Description: Develops granular data conversion scripts parsing the entire database to cast older string-based numeric inputs (from legacy unvalidated forms) explicitly into strict integers to satisfy the current Zod schemas. Reference: Data Migration & Versioning Strategy Dependency: Implement IndexedDB Structural Alteration Hooks

Step 489 Group 119: Client-side Database Upgrade Routines Phase 60: Schema Versioning & Data Migration Step 489: Develop Migration Fallback & Backup Check Description: Mandates a background check prior to any schema version bump forcing an invisible, full JSON serialization backup to localStorage, guaranteeing recovery if the complex migration scripts crash mid-execution. Reference: Backup: Complete backup before migration Dependency: Construct Data Type Casting Migration Workers

Step 490 Group 119: Client-side Database Upgrade Routines Phase 60: Schema Versioning & Data Migration Step 490: Create Database Upgrade Blocking Modal Description: Constructs the non-dismissible, full-screen UI overlay displayed when a new app version launches, locking all application interaction while displaying "Important Update - Preparing your data..." along with a live progress bar. Reference: User Impact: Blocking modal: "Important Update - Preparing your data..." Dependency: Develop Migration Fallback & Backup Check

Step 491 Group 119: Client-side Database Upgrade Routines Phase 60: Schema Versioning & Data Migration Step 491: Implement Missing Table Auto-Generation Description: Programs a rapid diagnostic scan executing on app start. If any required `v3.2.0` table was accidentally omitted during a failed sync loop, the system forces Dexie to seamlessly spin up the missing structure dynamically. Reference: Database Schema Version 3.2.0 Dependency: Create Database Upgrade Blocking Modal

Step 492 Group 119: Client-side Database Upgrade Routines Phase 60: Schema Versioning & Data Migration Step 492: Build Corrupt Migration Recovery Engine Description: Creates the automated rollback sequence. If a schema upgrade throws a structural error, this engine purges the malformed tables, reinstates the previous JSON backup, and logs a critical error report for developers. Reference: 104.8 Exception Handling & Edge Case Fallbacks, Data Integrity is Paramount Dependency: Implement Missing Table Auto-Generation

Step 493 Group 120: Final Application Bootstrap Initializer Phase 60: Schema Versioning & Data Migration Step 493: Construct the Core App Bootstrap Lifecycle Sequence Description: Implements the overarching `useAppBootstrap` React hook consolidating all individual start-up tasks (Schema Validation, Permission Scans, Worker Activation) into a rigidly ordered promise execution chain. Reference: 12. PWA Features & Lifecycle Management Dependency: Build Corrupt Migration Recovery Engine

Step 494 Group 120: Final Application Bootstrap Initializer Phase 60: Schema Versioning & Data Migration Step 494: Implement Environment Variable Health Checks Description: Develops a pre-flight utility validating that critical infrastructure keys (Firebase SDK endpoints, Gemini API keys) are accurately configured within `.env` prior to attempting any network handshakes. Reference: Technical Architecture (Firebase Hybrid + Gemini API) Dependency: Construct the Core App Bootstrap Lifecycle Sequence

Step 495 Group 120: Final Application Bootstrap Initializer Phase 60: Schema Versioning & Data Migration Step 495: Build IndexedDB Readiness Verification Description: Executes a preliminary probe confirming that the user's browser securely supports `IndexedDB` and has not locked storage operations via extreme privacy settings or incognito modes. Reference: Offline-First Strategy Dependency: Implement Environment Variable Health Checks

Step 496 Group 120: Final Application Bootstrap Initializer Phase 60: Schema Versioning & Data Migration Step 496: Configure Auth Token Expiration Pre-Flight Description: Initiates a silent check evaluating the cached Firebase Authentication token. Triggers an automatic, invisible refresh token exchange if the session is nearing its defined expiration limit. Reference: User Authentication (3 login methods) Dependency: Build IndexedDB Readiness Verification

Step 497 Group 120: Final Application Bootstrap Initializer Phase 60: Schema Versioning & Data Migration Step 497: Initialize Global i18n & Theme Context Shell Description: Pre-loads the user's saved linguistic and visual theme preferences (e.g., Gujarati, Sunlight Mode) from storage into the initial React render tree precisely before the first visual paint hits the screen. Reference: Language & Localization (i18n) Architecture, DESIGN\_SYSTEM.md Dependency: Configure Auth Token Expiration Pre-Flight

Step 498 Group 120: Final Application Bootstrap Initializer Phase 60: Schema Versioning & Data Migration Step 498: Execute the Silent Background Sync Flush Description: Triggers the Service Worker specifically to inspect the outbound Dexie `sync_queue` table and silently clear any pending network mutations accumulated during the previous offline session. Reference: Offline Sync & Conflict Resolution Dependency: Initialize Global i18n & Theme Context Shell

Step 499 Group 120: Final Application Bootstrap Initializer Phase 60: Schema Versioning & Data Migration Step 499: Implement the "App Ready" Splash Screen Tear-Down Description: Handles the smooth, hardware-accelerated CSS transition fading out the native splash screen and revealing the fully interactive application Dashboard precisely once all backend queries successfully resolve. Reference: Performance Requirements & Budgets Dependency: Execute the Silent Background Sync Flush

Step 500 Group 120: Final Application Bootstrap Initializer Phase 60: Schema Versioning & Data Migration Step 500: Compile and Mount the Final React Root DOM Node Description: Officially concludes the execution architecture roadmap by mapping the completely resolved, context-wrapped Application Shell strictly onto the primary HTML `root` div, initiating standard user operation workflows. Reference: Technical Architecture (Firebase Hybrid + Gemini API) Dependency: Implement the "App Ready" Splash Screen Tear-Down

**User**: Continue

**Gemini**: Step 201 Group 73: Gemini API Middleware & Prompt Structures Phase 37: Gemini AI Integration Engine Step 201: Build the Gemini API Fetch Wrapper Description: Implements the primary asynchronous JavaScript wrapper responsible for securely managing the network transport layer to the Google Gemini endpoint, including strict timeout configurations for 2G networks. Reference: 2.3 AI & Machine Learning Integration (Zero-Cost Strategy), Gemini API Middleware Dependency: Define the Base System Instruction Prompt

Step 202 Group 73: Gemini API Middleware & Prompt Structures Phase 37: Gemini AI Integration Engine Step 202: Implement JSON Response Parsing Logic Description: Constructs the strict response mapping logic that commands the Gemini model to output purely structured JSON payloads, parsing these structures immediately to prevent raw markdown strings from breaking the UI. Reference: 3.5 AI Context Object (The "Summarizer"), Strict Business Logic Dependency: Build the Gemini API Fetch Wrapper

Step 203 Group 73: Gemini API Middleware & Prompt Structures Phase 37: Gemini AI Integration Engine Step 203: Configure Error Fallbacks for Inference Failure Description: Programs the interceptor that catches AI hallucination states, malformed outputs, or network timeouts, safely aborting the request and rendering a localized "AI is currently unavailable" graceful fallback message. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Implement JSON Response Parsing Logic

Step 204 Group 74: Request Rate Limiting & Throttling Phase 37: Gemini AI Integration Engine Step 204: Build Local Storage API Call Counter Description: Initializes a persistent integer counter within localStorage that increments exclusively upon successful Gemini API invocations, resetting automatically at midnight to track the daily free-tier quota. Reference: Zero-Cost Strategy, 1,500 Requests/Day Free Tier limits Dependency: Configure Error Fallbacks for Inference Failure

Step 205 Group 74: Request Rate Limiting & Throttling Phase 37: Gemini AI Integration Engine Step 205: Implement Tiered Quota UI Indicators Description: Creates visual warning banners that surface inside the application shell when the local API counter breaches 80% (Warning) and 95% (Critical) of the daily 1,500 request threshold. Reference: Zero-Cost Strategy, 1,500 Requests/Day Free Tier limits Dependency: Build Local Storage API Call Counter

Step 206 Group 74: Request Rate Limiting & Throttling Phase 37: Gemini AI Integration Engine Step 206: Build Hard Request Blocker Description: Implements a strict circuit-breaker logic block within the API Fetch Wrapper that forcefully aborts any outbound AI network requests if the local counter indicates the daily limit has been exhausted. Reference: Economic Constraint: API execution costs are heavily monitored Dependency: Implement Tiered Quota UI Indicators

Step 207 Group 74: Request Rate Limiting & Throttling Phase 37: Gemini AI Integration Engine Step 207: Implement Exponential Backoff Retry Description: Develops a network retry utility utilizing exponential backoff logic specifically designed to handle and recover from HTTP 429 (Too Many Requests) or HTTP 503 (Service Unavailable) responses from Google's servers. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Build Hard Request Blocker

Step 208 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 208: Create Animal Context Serializer Description: Builds a precise Dexie.js query hook that extracts a specific animal's biological profile (Age, Status, Lactation, Days in Milk) and serializes it into a highly compressed, token-efficient JSON string. Reference: Retrieval-Augmented Generation (RAG), 3.5 AI Context Object (The "Summarizer") Dependency: Build Hard Request Blocker

Step 209 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 209: Build Farm-Level Financial Summary Extractor Description: Implements a fast local query aggregating the current month's macro Profit & Loss totals (Gross Income vs Gross Expenses), transforming the numbers into a dense string array for economic context injection. Reference: Retrieval-Augmented Generation (RAG) Dependency: Create Animal Context Serializer

Step 210 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 210: Implement Alert State Serializer Description: Constructs a utility function that pulls all currently active "Red" and "Orange" priority alerts from the local database, appending them to the AI's awareness pool to ground its answers in immediate operational realities. Reference: 3.5 AI Context Object (The "Summarizer") Dependency: Build Farm-Level Financial Summary Extractor

Step 211 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 211: Create the Unified RAG Context Assembler Description: Develops the middleware engine that concatenates the output from the Animal, Financial, and Alert serializers into a single, standardized preamble block attached securely ahead of the user's actual prompt text. Reference: Context-Aware Assistant: Grounded in the farmer's local IndexedDB Dependency: Implement Alert State Serializer

Step 212 Group 75: Local IndexedDB Payload Extraction Phase 38: RAG & Context Assembly Pipeline Step 212: Build Context Size Truncation Utility Description: Implements an algorithmic safeguard that evaluates the byte-length of the unified RAG string, automatically stripping the oldest or least relevant data arrays if the payload threatens to exceed strict context token limits. Reference: Context-Aware Assistant: Grounded in the farmer's local IndexedDB Dependency: Create the Unified RAG Context Assembler

Step 213 Group 76: Prompt Injection Protection & Sanitization Phase 38: RAG & Context Assembly Pipeline Step 213: Implement Regex-Based Input Sanitizer Description: Constructs a client-side text filtering function that aggressively strips escape characters, system overrides, and HTML tags from raw user input before it is ever passed into the Gemini prompt execution chain. Reference: Strict Business Logic, Prompt Injection Protection Dependency: Build Context Size Truncation Utility

Step 214 Group 76: Prompt Injection Protection & Sanitization Phase 38: RAG & Context Assembly Pipeline Step 214: Configure Contextual Boundary Constraints Description: Hardcodes immutable system-level instructions into the Gemini base prompt explicitly forbidding the model from answering queries unrelated to dairy farming, veterinary care, or agricultural economics. Reference: Decision Support System (DSS) Dependency: Implement Regex-Based Input Sanitizer

Step 215 Group 76: Prompt Injection Protection & Sanitization Phase 38: RAG & Context Assembly Pipeline Step 215: Build User Input Translation Middleware Description: Integrates a secondary prompt layer ensuring that unstructured or highly dialectic native Gujarati/Hindi inputs are securely understood and normalized by the AI before generating the formal response structure. Reference: Multimodal Input: Voice-first data entry with transliteration for Gujarati/Hindi Dependency: Configure Contextual Boundary Constraints

Step 216 Group 76: Prompt Injection Protection & Sanitization Phase 38: RAG & Context Assembly Pipeline Step 216: Implement Output Verification Hook Description: Programs a final security interceptor that scans the returning Gemini payload for unexpected executable code blocks or cross-site scripting (XSS) anomalies before allowing React to render the text into the DOM. Reference: 104.8 Exception Handling & Edge Case Fallbacks Dependency: Build User Input Translation Middleware

Step 217 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 217: Build the Floating AI Chat Dialog Description: Constructs the visually distinct, draggable overlay modal housing the conversational interface, accessible globally by tapping the omnipresent AI Sparkle icon in the top application header. Reference: AI header integration, AI Assistant Chat UI Construction Dependency: Build the Unified RAG Context Assembler

Step 218 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 218: Construct Chat Message Bubbles Description: Designs the specific chat log components, styling User inputs in solid primary blue blocks (right-aligned) and AI responses in soft gray blocks (left-aligned) featuring the distinct Gemini sparkle iconography. Reference: AI chat interface Dependency: Build the Floating AI Chat Dialog

Step 219 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 219: Implement Typing Indicator Animation Description: Creates a non-blocking UI animation (three pulsing dots) that displays persistently inside the chat view during the 2-5 second latency window while the Gemini API is processing an active response. Reference: Wait Notification (Context-Dependent Display) Dependency: Construct Chat Message Bubbles

Step 220 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 220: Build the Pre-populated Query Chips Description: Implements horizontal scrollable suggestion chips (e.g., "Analyze my expenses", "Why is Ganga dry?") situated above the chat input bar, dynamically mapped based on the specific screen the user is currently viewing. Reference: AI Context Screen 4 pre-loaded suggestions Dependency: Implement Typing Indicator Animation

Step 221 Group 77: AI Assistant Chat UI Construction Phase 39: AI Interactive Modules Step 221: Integrate Voice-to-Text directly into Chat Input Description: Connects the previously established Edge ML Voice Recognition hook directly into the AI Chat interface, allowing illiterate farmers to dictate their complex operational questions seamlessly into the text input area. Reference: Multimodal Input: Voice-first data entry Dependency: Build the Pre-populated Query Chips

Step 222 Group 78: Name Suggestions & Translation Triggers Phase 39: AI Interactive Modules Step 222: Build Animal Name Suggestion Prompt Description: Formulates a highly specific, lightweight Gemini prompt payload triggered during calf creation that generates a list of 5 culturally relevant, gender-appropriate local animal names. Reference: Add New Animal Form (Complete with AI name suggestions) Dependency: Build the Floating AI Chat Dialog

Step 223 Group 78: Name Suggestions & Translation Triggers Phase 39: AI Interactive Modules Step 223: Implement the "Suggest Name" UI Button Description: Constructs the dedicated interactive sparkle icon placed directly inside the "Animal Name" input field of the Add Animal form, invoking the Name Suggestion Prompt when tapped. Reference: Add New Animal Form (Complete with AI name suggestions) Dependency: Build Animal Name Suggestion Prompt

Step 224 Group 78: Name Suggestions & Translation Triggers Phase 39: AI Interactive Modules Step 224: Build Dynamic Form Translation Hook Description: Develops a background utility function utilizing the Gemini API to take formal English veterinary diagnoses and instantly translate them into locally recognizable Gujarati ethno-veterinary terms for the UI display. Reference: Multilingual (Gujarati, Hindi, English), featuring native AI support Dependency: Implement the "Suggest Name" UI Button

Step 225 Group 78: Name Suggestions & Translation Triggers Phase 39: AI Interactive Modules Step 225: Implement the Translation Override UI Description: Creates a subtle text toggle allowing the user to seamlessly switch between the AI's localized Gujarati translation and the strict English diagnostic baseline if the generated dialect term is misunderstood. Reference: Multilingual (Gujarati, Hindi, English), featuring native AI support Dependency: Build Dynamic Form Translation Hook

Step 226 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 226: Configure the Nightly Batch Job Worker Description: Initializes a client-side Service Worker chron-job specifically scheduled to execute complex background tasks exclusively between the dormant hours of 2 AM and 4 AM. Reference: AI Processing Queue: Processes complex queries silently between 2 AM and 4 AM Dependency: Implement Typing Indicator Animation

Step 227 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 227: Build the Herd-Wide Milk Yield Variance Extractor Description: Implements a specific Dexie.js query executed by the nightly worker that calculates the rolling 7-day milk yield averages for every active animal, identifying raw statistical deviations greater than 20%. Reference: AI Processing Queue: Processes complex queries silently Dependency: Configure the Nightly Batch Job Worker

Step 228 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 228: Create the Anomaly Detection Prompt Description: Develops the structured prompt that feeds the extracted variance dataset into the Gemini API, asking the model to cross-reference the milk drops against recent health records or heat cycles to determine probable causes. Reference: AI Processing Queue: Processes complex queries silently Dependency: Build the Herd-Wide Milk Yield Variance Extractor

Step 229 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 229: Implement the Anomaly Results Cacher Description: Programs the logic that securely writes the resulting AI insights and probability scores directly into the local `query_cache` table within IndexedDB, concluding the 2 AM batch process. Reference: depositing results directly into the user's local query\_cache Dependency: Create the Anomaly Detection Prompt

Step 230 Group 79: Offline Batch AI Anomaly Detection Phase 40: Proactive AI Operations Step 230: Build the Morning Anomaly Report UI Description: Constructs the specialized visual widget appearing at the very top of the dashboard at 6 AM, rendering the cached AI insights instantly without requiring a live network request upon the farmer's morning login. Reference: depositing results directly into the user's local query\_cache for instant morning access Dependency: Implement the Anomaly Results Cacher

Step 231 Group 80: Intelligent Form Field Autosuggestions Phase 40: Proactive AI Operations Step 231: Build the Expense Category Predictive Prompt Description: Implements a lightweight, fast-executing Gemini prompt triggered when a user types a generic expense description (e.g., "Bought 5 bags of corn"), instructing the AI to output the exact corresponding standard category ID. Reference: AI Context Screen 4 pre-loaded suggestions Dependency: Build the Gemini API Fetch Wrapper

Step 232 Group 80: Intelligent Form Field Autosuggestions Phase 40: Proactive AI Operations Step 232: Implement the Autosuggest UI Overlay Description: Constructs the subtle interface element hovering below the expense description field, displaying the AI's guessed category (e.g., "Suggested: Feed & Fodder") allowing single-tap acceptance. Reference: 50.6.2 Quick Search & Autocomplete Dependency: Build the Expense Category Predictive Prompt

Step 233 Group 80: Intelligent Form Field Autosuggestions Phase 40: Proactive AI Operations Step 233: Create the Treatment Medicine Predictor Description: Develops a similar predictive hook within the Health Register that analyzes the selected illness and past treatments for that specific animal to automatically pre-fill the "Medicine Used" input field. Reference: Health/Treatment Register, AI Context Screen Dependency: Build the Expense Category Predictive Prompt

Step 234 Group 80: Intelligent Form Field Autosuggestions Phase 40: Proactive AI Operations Step 234: Implement User Override Tracking Description: Programs a silent analytics hook that logs an event locally whenever a farmer manually rejects or overwrites an AI-generated autosuggestion, feeding this data back to refine future accuracy. Reference: The Record: Every dismissed alert is moved, Why: The mandatory reason code Dependency: Implement the Autosuggest UI Overlay

Step 235 Group 81: Herd Summary & Fertility Widgets Phase 41: Dashboard Compilation - Core Layout Step 235: Build the Dashboard Core Grid Layout Description: Implements the foundational responsive CSS Grid structure for the home screen, strictly organizing widgets into a highly visible, single-column scrollable feed optimized for 360px wide budget Android displays. Reference: Dashboard Layout Complete (NEW - Phase 1) Dependency: Assemble the Master App Shell

Step 236 Group 81: Herd Summary & Fertility Widgets Phase 41: Dashboard Compilation - Core Layout Step 236: Construct the Master Herd Inventory Widget Description: Builds the premier top-level visual card aggregating the output of the `animals` table. Renders large, easily readable numeric tallies segmented by production stage: Total, Milking, Dry, and Heifer. Reference: Dashboard (Home): Summary widgets and tasks Dependency: Build the Dashboard Core Grid Layout

Step 237 Group 81: Herd Summary & Fertility Widgets Phase 41: Dashboard Compilation - Core Layout Step 237: Implement the Live Fertility Status Widget Description: Develops the secondary statistics card dedicated specifically to reproduction. Dynamically calculates and displays the real-time sum of "Open", "Pregnant", and "Barren" animals across the entire herd. Reference: Dashboard Layout (5 sections) Dependency: Construct the Master Herd Inventory Widget

Step 238 Group 81: Herd Summary & Fertility Widgets Phase 41: Dashboard Compilation - Core Layout Step 238: Build the "Action Required" Fertility Indicator Description: Embeds a critical logic check within the Fertility Widget that highlights the "Open" metric in stark red if any specific animal has remained un-bred for more than 60 days post-calving. Reference: Dashboard Layout Complete (NEW - Phase 1) Dependency: Implement the Live Fertility Status Widget

Step 239 Group 82: Active Alert & Quick Stats UI Phase 41: Dashboard Compilation - Core Layout Step 239: Construct the High-Priority Alert Carousel Description: Builds a horizontally scrolling interface block positioned immediately below the primary herd stats. Populates exclusively with Red and Orange priority items pulled from the unified Alerts table. Reference: Dashboard: Shows in "Active Alerts" section Dependency: Build the Dashboard Core Grid Layout

Step 240 Group 82: Active Alert & Quick Stats UI Phase 41: Dashboard Compilation - Core Layout Step 240: Build the Quick Stats Daily Tally Description: Creates the compact financial overview widget calculating and displaying the current day's specific totals: Morning/Evening Yield (Liters) and Total Expenses incurred within the last 24 hours. Reference: 5. 📊 OUTSTANDING PAYMENTS, Dashboard Layout (5 sections) Dependency: Build the Dashboard Core Grid Layout

Step 241 Group 82: Active Alert & Quick Stats UI Phase 41: Dashboard Compilation - Core Layout Step 241: Implement the "Mark Done" Swipe Gesture Description: Integrates a touch-friendly gesture handler allowing the farmer to swipe right directly on an alert card within the carousel to instantly mark the associated task (e.g., Dehorning) as resolved without opening a new form. Reference: 96.1 System Overview & "Field-First" Philosophy, Interaction Patterns & Gestures Dependency: Construct the High-Priority Alert Carousel

Step 242 Group 82: Active Alert & Quick Stats UI Phase 41: Dashboard Compilation - Core Layout Step 242: Build the Empty State Dashboard Illustration Description: Develops the conditional UI state that overrides the dashboard grids entirely if the `animals` table is empty, displaying a friendly, localized "Welcome" illustration and a massive primary button to "Add First Animal". Reference: Empty State Dashboard When no animals yet added Dependency: Build the Dashboard Core Grid Layout

Step 243 Group 83: Dynamic Widget Customization State Phase 42: Dashboard Compilation - Advanced Step 243: Initialize Dashboard Preferences Context Description: Creates the React state architecture interacting directly with the Local Storage KV Wrapper to securely save and load the user's specific preferences regarding dashboard widget visibility. Reference: Dashboard Preferences Category, Purpose to customize Dashboard appearance and behavior Dependency: Build Local Storage KV Wrapper

Step 244 Group 83: Dynamic Widget Customization State Phase 42: Dashboard Compilation - Advanced Step 244: Build the Widget Edit Mode UI Description: Implements the settings interface accessible via the gear icon allowing farmers to toggle specific widgets on or off (e.g., hiding the Financial Widget if they only wish to track breeding). Reference: Purpose to customize Dashboard appearance and behavior Dependency: Initialize Dashboard Preferences Context

Step 245 Group 83: Dynamic Widget Customization State Phase 42: Dashboard Compilation - Advanced Step 245: Implement Widget Reordering Logic Description: Programs the visual drag-and-drop mechanics and array sorting logic that enables users to physically reorder the vertical priority of the dashboard widgets, persisting the new layout sequence locally. Reference: Dashboard Preferences Category Dependency: Build the Widget Edit Mode UI

Step 246 Group 83: Dynamic Widget Customization State Phase 42: Dashboard Compilation - Advanced Step 246: Build the "Reset to Default Layout" Control Description: Constructs a simple reset utility button within the Preferences view that purges the custom dashboard layout KV pair, instantly snapping the dashboard back to its factory-default chronological flow. Reference: Default Dashboard View options Dependency: Implement Widget Reordering Logic

Step 247 Group 84: Incomplete Records Tracking UI Phase 42: Dashboard Compilation - Advanced Step 247: Build the Grandfathered Records Scanner Description: Implements the background query utility that actively scans the local Dexie.js database for any `animal` or `breeding` records maintaining the boolean flag `user_verified_complete: false`. Reference: User Workflow Options: Option 1 - Complete Later (Non-Blocking) Dependency: Establish Single-Field Indexes

Step 248 Group 84: Incomplete Records Tracking UI Phase 42: Dashboard Compilation - Advanced Step 248: Construct the Incomplete Data Warning Banner Description: Creates a slim, persistent yellow warning ribbon injected dynamically at the top of the Animal Roster list view if the Grandfathered Records Scanner detects pending incomplete historical profiles. Reference: Profile shows persistent badge, Reports note: "Some historical data incomplete" Dependency: Build the Grandfathered Records Scanner

Step 249 Group 84: Incomplete Records Tracking UI Phase 42: Dashboard Compilation - Advanced Step 249: Implement the Missing Data Review Modal Description: Builds the specific action view triggered by the warning banner. It displays a focused list of the incomplete entities and provides deep links routing the user directly into the forms required to supply the missing parameters. Reference: Option 2 - Review & Complete, Modal lists all grandfathered records Dependency: Construct the Incomplete Data Warning Banner

Step 250 Group 84: Incomplete Records Tracking UI Phase 42: Dashboard Compilation - Advanced Step 250: Build the "Mark as Accurate" Bypass Button Description: Embeds the manual override command inside the Review Modal, allowing the farmer to explicitly assert that the sparse grandfathered record is correct as-is, permanently flipping the verification flag to true and removing the alert. Reference: Option 3 - Acknowledge as Accurate, Removes grandfathered flag Dependency: Implement the Missing Data Review Modal

Step 251 Group 85: Recharts Integration & Chart Formatting Phase 43: Non-Financial Data Visualization Step 251: Install and Configure Recharts Library Description: Adds the `recharts` package to the Vite project. Establishes the global React wrapper components required to render lightweight, SVG-based responsive data visualizations cleanly on mobile screens. Reference: Frontend: Charts: Recharts 2.10+ Dependency: Build Core Layout Container

Step 252 Group 85: Recharts Integration & Chart Formatting Phase 43: Non-Financial Data Visualization Step 252: Build the Global Chart Tooltip Component Description: Constructs a highly customized, universally applied tooltip UI that intercepts touch events on the charts, rendering the exact underlying data point values in a high-contrast floating box natively localized in Gujarati. Reference: Frontend: Charts: Recharts 2.10+, 1. The "Native" UI Standard Dependency: Install and Configure Recharts Library

Step 253 Group 85: Recharts Integration & Chart Formatting Phase 43: Non-Financial Data Visualization Step 253: Implement the X-Axis Date Formatter Description: Develops a strict utility function bound to all Recharts X-Axis configurations that forces standard UNIX timestamps to display exclusively in the Indian DD/MM format to ensure localized familiarity. Reference: Configure Date Formatting Constants, Indian Formats Dependency: Configure Date Formatting Constants

Step 254 Group 85: Recharts Integration & Chart Formatting Phase 43: Non-Financial Data Visualization Step 254: Configure High-Contrast Chart Palettes Description: Maps the precise visual stroke and fill colors of the Recharts instances to draw directly from the Tailwind semantic color variables, ensuring chart legibility maintains compliance with both Sunlight and Night modes. Reference: Semantic Color Architecture, Field-First Design Dependency: Install and Configure Recharts Library

Step 255 Group 86: Lactation Curves & Health Trend Graphs Phase 43: Non-Financial Data Visualization Step 255: Build the Individual Lactation Curve Data Transformer Description: Programs the specific data extraction algorithm that parses a single animal's historical milk records, plotting "Days in Milk" linearly against "Daily Yield Volume" to generate an accurate biological array. Reference: Lactation Curve Analysis, biological productivity visualizations Dependency: Build Days In Milk (DIM) Calculator

Step 256 Group 86: Lactation Curves & Health Trend Graphs Phase 43: Non-Financial Data Visualization Step 256: Construct the Lactation Line Chart Component Description: Uses the Recharts library to map the generated curve array onto a Line Chart. Renders the actual recorded milk yield as a solid blue line, overlaying a dotted gray representation of a standard, idealized lactation curve for visual comparison. Reference: Lactation Curve Analysis, Recharts 2.10+ Dependency: Build the Individual Lactation Curve Data Transformer

Step 257 Group 86: Lactation Curves & Health Trend Graphs Phase 43: Non-Financial Data Visualization Step 257: Implement the Herd Health Score Trend Graph Description: Builds the specific analytical chart querying the historical automated Health Scores across the entire active herd, plotting a 6-month visual trajectory to indicate improving or declining compliance. Reference: Automated Health Score Compilation Dependency: Develop the Health Score Algorithm

Step 258 Group 86: Lactation Curves & Health Trend Graphs Phase 43: Non-Financial Data Visualization Step 258: Build the Disease Frequency Bar Chart Description: Constructs a Recharts Bar Chart aggregating data strictly from the `health_records` table to visually display the most commonly recurring illnesses (e.g., Mastitis vs FMD) on the farm over the previous calendar year. Reference: Health & Disease (Report 2, 5, Screen 7) Dependency: Install and Configure Recharts Library

Step 259 Group 87: Profit & Margin Computation Logic Phase 44: Financial Data Visualization Step 259: Build the Date-Range Transaction Aggregator Description: Develops a robust Dexie.js calculation query that ingests a custom start and end date, sequentially iterating through `financial_transactions` to output precise arrays of total filtered Incomes, Expenses, and Debts. Reference: Real-Time Economic Visibility: Provide instant, offline calculations of Net Profit Dependency: Define Financial Transaction Zod Schema

Step 260 Group 87: Profit & Margin Computation Logic Phase 44: Financial Data Visualization Step 260: Implement the Net Profit Calculator Description: Programs the deterministic client-side subtraction engine that strictly isolates Gross Revenue from Cost of Goods Sold (COGS), guaranteeing an accurate numeric representation of Net Profit without AI interpretation. Reference: Strict Calculation Boundary: Enforce absolute deterministic accounting. Dependency: Build the Date-Range Transaction Aggregator

Step 261 Group 87: Profit & Margin Computation Logic Phase 44: Financial Data Visualization Step 261: Build the Per-Liter Cost of Production (COP) Engine Description: Creates the critical mathematical function that queries total financial expenses against total recorded milk yield volume within a matching period, calculating the exact rupee cost required to produce a single liter of milk. Reference: Double-Entry Bookkeeping (simplified) to reveal the true Cost of Production per liter Dependency: Build the Date-Range Transaction Aggregator

Step 262 Group 87: Profit & Margin Computation Logic Phase 44: Financial Data Visualization Step 262: Implement the Profit Margin Percentage Formatter Description: Develops the final presentation utility that evaluates Net Profit against Gross Revenue to output the farm's exact profit margin, formatted consistently with the native Indian Numbering System constraints. Reference: Provide instant, offline calculations of Net Profit, Profit Margins Dependency: Implement the Net Profit Calculator

Step 263 Group 88: Revenue Breakdown & COP Charts Phase 44: Financial Data Visualization Step 263: Construct the Income vs Expense Area Chart Description: Implements a Recharts Area Chart displaying dual overlapping color zones (Green for Income, Red for Expenses) stacked over a 12-month X-axis, allowing farmers to visually spot negative cash-flow months instantly. Reference: Financial Dashboards, Recharts 2.10+ Dependency: Build the Date-Range Transaction Aggregator

Step 264 Group 88: Revenue Breakdown & COP Charts Phase 44: Financial Data Visualization Step 264: Build the Expense Categorization Pie Chart Description: Constructs the interactive visual breakdown component segmenting total outflow into primary parent categories (e.g., Feed, Medical, Labor), utilizing the localized hierarchical taxonomy mapped previously. Reference: 51. Financial Dashboard & Analytics, Hierarchical Tree View Dependency: Construct the Categorization Taxonomy

Step 265 Group 88: Revenue Breakdown & COP Charts Phase 44: Financial Data Visualization Step 265: Implement the COP Trend Line Chart Description: Builds the specific Line Chart tracking the computed Cost of Production per liter over multiple sequential quarters, enabling the farmer to visualize the economic impact of shifting feed prices. Reference: 51. Financial Dashboard & Analytics Dependency: Build the Per-Liter Cost of Production (COP) Engine

Step 266 Group 88: Revenue Breakdown & COP Charts Phase 44: Financial Data Visualization Step 266: Build the Financial Chart Empty State Description: Develops the graceful UI fallback ensuring that if the farmer has logged fewer than 5 financial transactions, the system hides the complex charts entirely and displays an illustrative prompt encouraging more data entry. Reference: 1. Helpful: Explain why the state is empty Dependency: Construct the Income vs Expense Area Chart

Step 267 Group 89: Breeding Timeline & History Reports Phase 45: Reporting System - Biological Step 267: Build the Inter-Calving Period (ICP) Calculator Description: Implements the complex background mathematical function analyzing consecutive calving records for all adult females, calculating the farm-wide average days elapsed between successful deliveries. Reference: thereby increasing milk productivity, reducing inter-calving periods Dependency: Implement Post-Calving State Transitions

Step 268 Group 89: Breeding Timeline & History Reports Phase 45: Reporting System - Biological Step 268: Construct the Breeding Success Rate Table Description: Creates the data grid UI comparing the total number of logged Artificial Inseminations (AI) against confirmed Positive Pregnancy Diagnoses (PD), outputting the explicit AI success percentage rate. Reference: Non-Financial Reports (5 reports), Breeding: Cycle history Dependency: Implement Positive PD State Transitions

Step 269 Group 89: Breeding Timeline & History Reports Phase 45: Reporting System - Biological Step 269: Implement the Herd Pregnancy Roster View Description: Builds the highly focused list report actively filtering the Animal Master for all entities currently flagged as "Pregnant", sorting them sequentially by their dynamically computed Expected Delivery Dates. Reference: 31.4 The "Future" Section (Predictive UX) Dependency: Construct PD Result Form

Step 270 Group 89: Breeding Timeline & History Reports Phase 45: Reporting System - Biological Step 270: Build the Dry Period Optimization Report Description: Constructs the specialized analytical table evaluating the delta between the actual Dry Off dates logged by the farmer and the biologically optimal dates recommended by the system, highlighting detrimental variations. Reference: Dry Period Management Report is a specialized analytical tool Dependency: Implement Phase 3 Dry Confirmation Trigger

Step 271 Group 90: Animal Inventory & Status Summaries Phase 45: Reporting System - Biological Step 271: Build the Herd Group Demographics Table Description: Implements the detailed cross-tabulation report displaying the total active animal count rigidly split across columns by Species (Cow/Buffalo) and intersecting rows by Age/Production classification. Reference: Structure & Demographics (Report 4) Dependency: Define Base Animal Zod Schema

Step 272 Group 90: Animal Inventory & Status Summaries Phase 45: Reporting System - Biological Step 272: Construct the Asset Value Estimation Table Description: Develops the financial aggregation view pulling the `purchase_price` data from all active entities to estimate the macroscopic standing capital value of the current living herd. Reference: Implement Purchase Price to Ledger Link, Asset Value Estimation Dependency: Implement Purchase Price to Ledger Link

Step 273 Group 90: Animal Inventory & Status Summaries Phase 45: Reporting System - Biological Step 273: Implement the Animal Attrition Log Description: Builds the historical audit table tracking purely negative population transitions, logging every `animal` entity permanently marked as "Deceased" or "Sold" alongside timestamps and localized reason codes. Reference: Animal Attrition Log, Sold, Deceased Transitions Dependency: Create Status Transition Modal

Step 274 Group 90: Animal Inventory & Status Summaries Phase 45: Reporting System - Biological Step 274: Build the Inactive Records Access View Description: Constructs the secure UI archive screen enabling users to search and review the comprehensive locked timelines and historical milk yields of animals that are no longer physically present on the farm. Reference: Core Principle: Complete historical data remains linked Dependency: Implement Soft Delete Data Preservation

Step 275 Group 91: P&L Statement Render Engines Phase 46: Reporting System - Economics Step 275: Build the Standardized P&L Data Structure Description: Programs the specific array transformation logic required to map raw IndexedDB financial transactions into formal, multi-row accounting objects matching traditional Profit & Loss statements. Reference: Financial Reports (5 reports), P&L Statement Dependency: Build the Date-Range Transaction Aggregator

Step 276 Group 91: P&L Statement Render Engines Phase 46: Reporting System - Economics Step 276: Construct the P&L Statement UI View Description: Designs the complex tabular layout to render the strict P&L structure, featuring distinct, bolded sub-total divider rows for Gross Margin and Net Operating Income, maximizing readability. Reference: P&L Statement Dependency: Build the Standardized P&L Data Structure

Step 277 Group 91: P&L Statement Render Engines Phase 46: Reporting System - Economics Step 277: Implement the Month-over-Month Comparison Engine Description: Expands the P&L generator to automatically query the preceding 30-day block, appending an inline percentage indicator showing the precise variance (growth or decline) compared to the current period. Reference: Compare this month vs last month Dependency: Build the Standardized P&L Data Structure

Step 278 Group 91: P&L Statement Render Engines Phase 46: Reporting System - Economics Step 278: Build the Uncategorized Expense Warning Description: Implements an integrity-check UI flag within the P&L view that prominently highlights any significant sum of money lumped into the "Other - Specify" category, prompting the user to re-classify for accuracy. Reference: 50.6.3 "Other - Specify" Protocol Dependency: Implement the "Other - Specify" Trap

Step 279 Group 92: Tax Summary & Expense Aggregations Phase 46: Reporting System - Economics Step 279: Build the Annual Fiscal Year Aggregator Description: Creates the overarching temporal configuration aligning the default bounds of all long-term financial reporting to specifically match the Indian financial calendar (April 1st to March 31st). Reference: Financial Reports (5 reports) Dependency: Build the Date-Range Transaction Aggregator

Step 280 Group 92: Tax Summary & Expense Aggregations Phase 46: Reporting System - Economics Step 280: Construct the Cooperative Income Verifier Description: Develops a segregated ledger view strictly filtering for income generated exclusively through tracked Cooperative Milk Sales, isolating it from informal cash transactions to support official banking audits. Reference: 51. Financial Dashboard & Analytics, compliance-ready reporting Dependency: Implement Sold-First Financial Mapping

Step 281 Group 92: Tax Summary & Expense Aggregations Phase 46: Reporting System - Economics Step 281: Implement the Medical Expense Sub-Totaler Description: Builds the specific aggregation function isolating all transactions categorized beneath the "Medical/Veterinary" tree node, supporting farmer applications for state-level preventive healthcare reimbursements. Reference: National Dairy Development Board (NDDB) - Animal Health Scheme Dependency: Construct the Categorization Taxonomy

Step 282 Group 92: Tax Summary & Expense Aggregations Phase 46: Reporting System - Economics Step 282: Build the Loan Repayment Schedule View Description: Constructs a specialized financial tracking component monitoring active Debt entities, juxtaposing the outstanding Principal Amount against the schedule of expected upcoming payments. Reference: Loan Recovery from Farmers Dependency: Build Credit/Debt specialized Fields

Step 283 Group 93: react-pdf Report Assembly Components Phase 47: Document Export Subsystem Step 283: Install and Initialize react-pdf/renderer Description: Integrates the `react-pdf/renderer` library into the client architecture, verifying that the heavy generation engine is lazy-loaded to protect the initial PWA bundle size and performance metrics. Reference: `react-pdf/renderer` (Offline PDF generation) Dependency: Initialize React Vite Application

Step 284 Group 93: react-pdf Report Assembly Components Phase 47: Document Export Subsystem Step 284: Build the PDF Document Shell Component Description: Constructs the foundational A4 document template mapping the farm's name, user details, standardized margins, and dynamic generation timestamps into a formal header and footer structure. Reference: 51. Financial Dashboard & Analytics Dependency: Install and Initialize react-pdf/renderer

Step 285 Group 93: react-pdf Report Assembly Components Phase 47: Document Export Subsystem Step 285: Construct the PDF Table Primitives Description: Designs the reusable layout elements (Rows, Cells, Borders) using `react-pdf` primitives (`<View>`, `<Text>`) configured specifically to render financial and biological datasets legibly on printed paper. Reference: 51. Financial Dashboard & Analytics Dependency: Build the PDF Document Shell Component

Step 286 Group 93: react-pdf Report Assembly Components Phase 47: Document Export Subsystem Step 286: Implement the Base64 Font Embedder Description: Solves offline typography issues by explicitly embedding the Base64 encoded version of the 'Noto Sans Gujarati' font file directly into the PDF generator, preventing blank boxes when exporting native text. Reference: The "Native" UI Standard Dependency: Install and Initialize react-pdf/renderer

Step 287 Group 94: KCC Loan Offline Document Generation Phase 47: Document Export Subsystem Step 287: Build the KCC Data Aggregator Description: Programs the specific compilation logic gathering the precise metrics demanded by rural banking institutions: Total Active Adult Females, Average Daily Milk Yield, and 6-Month Revenue Averages. Reference: structuring the KCC Banking report Dependency: Build the P&L Statement UI View

Step 288 Group 94: KCC Loan Offline Document Generation Phase 47: Document Export Subsystem Step 288: Construct the KCC PDF Template Description: Maps the extracted KCC aggregator data directly into a highly formalized, professional layout conforming to standard cooperative banking structures designed to accelerate loan approvals. Reference: structuring the KCC Banking report Dependency: Build the KCC Data Aggregator

Step 289 Group 94: KCC Loan Offline Document Generation Phase 47: Document Export Subsystem Step 289: Implement the Receipt Image Bundler Description: Extends the PDF generation logic to optionally query the Local Storage blob cache, appending scaled versions of digitally captured thermal receipts to the final pages of the PDF to serve as audited proof. Reference: bundling associated transactional receipt images efficiently Dependency: Build Blob Storage Converter

Step 290 Group 94: KCC Loan Offline Document Generation Phase 47: Document Export Subsystem Step 290: Build the Native File Save Trigger Description: Implements the reliable download execution hook that forces the mobile browser engine to save the finalized PDF blob safely to the Android device's local `/Downloads` directory without requiring internet. Reference: Export Functionality (PDF/Excel) Dependency: Construct the KCC PDF Template

Step 291 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 291: Define the Sync Conflict Local State Description: Programs the background listener that intercepts rejected LWW payloads from Firebase. Instead of destroying the local data, it flags the item and routes it into the persistent "Manual Review Queue". Reference: Manual Review Queue (accessible via Settings > Data Health) Dependency: Build LWW Comparator Logic

Step 292 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 292: Build the "Courtroom" Dashboard Alert Description: Constructs a highly visible, persistent red badge warning placed within the application header, notifying the farmer immediately when a multi-device data collision has occurred that requires their arbitration. Reference: Sync Conflict and offline behavior specs Dependency: Define the Sync Conflict Local State

Step 293 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 293: Construct the Side-by-Side Diff Viewer UI Description: Builds the specific resolution modal displaying two distinct data columns: "Your Device" vs "Other Device", using visual highlighting to explicitly show exactly which field parameters are in conflict. Reference: Device A shows: "Ganga's details were updated from another device" Dependency: Build the "Courtroom" Dashboard Alert

Step 294 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 294: Implement the Resolution Action Handlers Description: Implements the execution buttons ("Keep Mine" / "Accept Theirs") that finalize the arbitration, updating the timestamps forcefully to ensure the chosen version overwrites all conflicting nodes globally. Reference: Option to: "View Changes" (shows what changed), User can manually correct if needed Dependency: Construct the Side-by-Side Diff Viewer UI

Step 295 Group 95: Conflict Resolution UI ("The Courtroom") Phase 48: Manual Review Queues Step 295: Build the Conflict Resolution Audit Logger Description: Programs an invisible tracking function mapping the resolved collision into an audit ledger to support administrative debugging regarding how frequently multi-device overwrites occur. Reference: Conflict log stored (for reference) Dependency: Implement the Resolution Action Handlers

Step 296 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 296: Implement the "Undo" State Cache Description: Builds the temporary memory boundary that captures the exact JSON snapshot of multiple entities (e.g., 50 cows) immediately prior to the execution of a bulk modification command like Batch Vaccination. Reference: Vaccination System (with batch operations) Dependency: Construct Batch Action Health Modal

Step 297 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 297: Build the Batch Success Snackbar with Undo Description: Constructs a 10-second non-blocking toast notification reading "Batch update applied" featuring a prominent action button allowing the immediate reversal of the bulk data mutation. Reference: Exception Handling & Edge Case Fallbacks Dependency: Implement the "Undo" State Cache

Step 298 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 298: Construct the Rollback Execution Logic Description: Implements the function bound to the Undo button that actively purges the outbound updates from the Dexie sync queue and reinstates the cached pre-mutation objects back into the primary UI tables. Reference: Rollback capabilities Dependency: Build the Batch Success Snackbar with Undo

Step 299 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 299: Implement the Deep Archive Recovery Tool Description: Develops a hidden administrative settings panel allowing farmers to view explicitly "Deleted" entities and execute a manual override to strip the `is_active: false` flag, rescuing data deleted in error. Reference: Animal Status Management (Active/Archived) Dependency: Implement Soft Delete Data Preservation

Step 300 Group 96: Batch Operation Rollback Interfaces Phase 48: Manual Review Queues Step 300: Build the Cross-Entity Cascade Restorer Description: Enhances the Deep Archive Recovery Tool ensuring that when a parent animal is restored, the logic accurately reconnects all its nested chronological arrays (timeline, milk yields, health) back into the active dashboard calculation pools. Reference: Core Principle: Complete historical data remains linked Dependency: Implement the Deep Archive Recovery Tool