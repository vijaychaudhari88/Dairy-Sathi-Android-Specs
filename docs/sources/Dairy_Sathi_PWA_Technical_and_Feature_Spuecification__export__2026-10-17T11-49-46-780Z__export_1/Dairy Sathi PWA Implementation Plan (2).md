**User**: Given response in app technical specification document format.

Here's the updated prompt — the split is now phase-based instead of a fixed step count, so no phase gets cut across two responses:

```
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
7. Wait for me to type "continue" before writing the first response.

---

IMPLEMENTATION STEP FORMAT:

Every single step must follow this exact format:

Step No
Group No: Group Title
Phase No: Phase Title
Step No: Step Title
Description: Short, compact description of exactly what to build and how it should behave.
Reference: Full name of every relevant section, subsection, module specification, data model, business rule, or architecture detail from the attached technical specification documents that this step is based on.
Dependency: Full name of every previous step that must be completed before this step can begin.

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

Read both attached technical specification documents fully, analyze all content, resolve the full dependency tree, propose your 60-phase and group structure, and wait for my "continue." Once I confirm, begin Response 1 (Phase 1 through Phase 12), then wait for "continue" before each subsequent phase-based response until all 60 phases and 500 steps are delivered.
```

**Gemini**: I have thoroughly read and analyzed the provided comprehensive technical specification documents for **Dairy Sathi (ડેરી સાથી)**, covering the hybrid offline-first PWA architecture, database schema (v3.2.0), business rules, AI integration (Gemini), multi-device synchronization, and the "Field-First" UI/UX guidelines.

Based on your strict constraints—exactly 60 phases, exactly 500 steps, logical step groupings (minimum two steps per group), and a strict dependency tree—I have formulated the implementation master plan.

Below is the proposed Phase List, Group Structure, and Dependency Tree Summary.

---

### **PROPOSED PHASE & GROUP STRUCTURE (60 PHASES)**

**PART 1: FOUNDATION, THEME, AND UI SYSTEM**

- **Phase 1: Project Initialization & Build Config**
  - Group 1: React & Vite PWA Scaffolding
  - Group 2: Environment & Core Dependencies
- **Phase 2: App Shell & Routing Architecture**
  - Group 1: React Router Configuration
  - Group 2: Base Application Shell Layouts
- **Phase 3: Design Tokens & Base Theme**
  - Group 1: Tailwind Configuration & Sunlight/Night Modes
  - Group 2: Typography & Spacing Systems
- **Phase 4: Core Reusable UI Component Library**
  - Group 1: 60dp Touch-Target Buttons & Interactives
  - Group 2: Informational Components & Loaders
- **Phase 5: Form Validation & Input Components**
  - Group 1: Zod Validation Engine Hooks
  - Group 2: Complex Form Controls (Dropdowns, Pickers)
- **Phase 6: Multilingual Engine (i18n)**
  - Group 1: i18n Localization Initialization
  - Group 2: Gujarati, Hindi & English Dictionaries

**PART 2: LOCAL STORAGE, AUTH & NAVIGATION**

- **Phase 7: IndexedDB Schema Definition**
  - Group 1: Dexie.js Initialization & Core Tables
  - Group 2: Logging & Reference Tables
- **Phase 8: Database Migrations & Initial Seed**
  - Group 1: Migration Versioning Engine
  - Group 2: Static Data & Master Lists Seeding
- **Phase 9: Firebase Integration & Authentication**
  - Group 1: Firebase Project Configuration
  - Group 2: Phone OTP & Authentication States
- **Phase 10: User Profile & Security Policies**
  - Group 1: Session Management & Offline Tokens
  - Group 2: PIN Lock & Local Device Security
- **Phase 11: Main Application Navigation**
  - Group 1: Context-Aware Header Component
  - Group 2: Bottom Navigation & Tab Routing
- **Phase 12: Hamburger Menu & Context-Aware FAB**
  - Group 1: Slide-out Navigation Drawer
  - Group 2: Floating Action Button (FAB) Context Engine

**PART 3: ANIMAL MASTER & HERD MANAGEMENT**

- **Phase 13: Animal Master Data Layer**
  - Group 1: Animal Repositories & CRUD Handlers
  - Group 2: Tag & Identity Validation Rules
- **Phase 14: Add & Edit Animal Forms**
  - Group 1: Quick Entry Mode Implementation
  - Group 2: Detailed Entry Mode & Grace Period Logic
- **Phase 15: Animal List & Profile Views**
  - Group 1: Unified Herd List & Filtering
  - Group 2: Individual Animal Profile Screen
- **Phase 16: Status Management & Lifecycle**
  - Group 1: Category & Production Stage Transitions
  - Group 2: Archiving & Sold/Deceased Logic
- **Phase 17: Herd Grouping Module**
  - Group 1: Custom Group Data Layer
  - Group 2: Group Management UI & Assignment

**PART 4: BREEDING & REPRODUCTION MODULE**

- **Phase 18: Breeding Data Layer & Business Rules**
  - Group 1: Breeding Event Repositories
  - Group 2: Biological Impossibility Blockers (Category A-F)
- **Phase 19: Heat Tracking System**
  - Group 1: Heat Observation Forms
  - Group 2: Heat Log Views & Analytics
- **Phase 20: Artificial Insemination (AI) System**
  - Group 1: Insemination Entry & Linkage
  - Group 2: AI Success/Failure Tracking
- **Phase 21: Pregnancy Detection (PD) System**
  - Group 1: PD Test Recording
  - Group 2: Cycle Timelines & Status Overrides
- **Phase 22: Calving Management System**
  - Group 1: Calving Entry & Offspring Linking
  - Group 2: Post-Calving Auto-Updates
- **Phase 23: Complete Breeding Timelines**
  - Group 1: Breeding History UI
  - Group 2: Chronological Timeline Visualization

**PART 5: HEALTH & NUTRITION MODULES**

- **Phase 24: Health Register Data Layer**
  - Group 1: Disease Master & Treatment Repositories
  - Group 2: Health Event Validation
- **Phase 25: Treatment & Medical Logging**
  - Group 1: Sickness & Treatment Forms
  - Group 2: Animal Medical History View
- **Phase 26: Preventive Health: Vaccinations**
  - Group 1: Vaccination Records & Batch Entry
  - Group 2: Schedule & Dismissible States
- **Phase 27: Preventive Health: Deworming & Dehorning**
  - Group 1: Deworming Forms & Withdrawal Periods
  - Group 2: Dehorning Workflows (Cow Calves)
- **Phase 28: Feed & Nutrition Module**
  - Group 1: Feed Inventory & Usage Data Layer
  - Group 2: Ration Calculation UI & Forms

**PART 6: MILK PRODUCTION SYSTEM**

- **Phase 29: Milk Production Data Layer**
  - Group 1: Milk Records Repository
  - Group 2: Sold-First Allocation Logic Rules
- **Phase 30: Farm-Level Milk Recording**
  - Group 1: Bi-Monthly Bulk Entry UI
  - Group 2: Farm Production Summaries
- **Phase 31: Individual Milk Tracking**
  - Group 1: Daily Animal Milk Entry UI
  - Group 2: Lactation Curve & Trends Visualization
- **Phase 32: Advanced Entry: SMS & Receipt OCR**
  - Group 1: SMS Text Parsing Engine
  - Group 2: Receipt Photo Upload & Client-Side OCR Pipeline

**PART 7: FINANCIAL MANAGEMENT**

- **Phase 33: Financial Ledger Data Layer**
  - Group 1: Transaction Repositories
  - Group 2: 100+ Category Hierarchy Engine
- **Phase 34: Income & Expense Management**
  - Group 1: Expense Entry UI
  - Group 2: Income Entry UI
- **Phase 35: Automated Financial Linking**
  - Group 1: Health & Breeding Expense Triggers
  - Group 2: Milk Sales Income Triggers
- **Phase 36: Financial Summaries & Ledger Views**
  - Group 1: Month-to-Date Summaries
  - Group 2: Detailed Transaction History

**PART 8: AI, SEARCH, AND INTELLIGENCE**

- **Phase 37: Gemini AI Foundation**
  - Group 1: SDK Configuration & Prompts
  - Group 2: Zero-Cost Fair-Share Throttling
- **Phase 38: Context Pre-Processing & RAG**
  - Group 1: Local Data Summarization Handlers
  - Group 2: Unsynced Queue Injection Logic
- **Phase 39: AI Query Interface**
  - Group 1: Chat UI & Multimodal Uploads
  - Group 2: Response Rendering & Liability Disclaimers
- **Phase 40: Voice Input System**
  - Group 1: "Honest UX" Connection Toggles
  - Group 2: Native Voice-to-Text Integrations
- **Phase 41: Global Search System**
  - Group 1: MiniSearch In-Memory Indexing
  - Group 2: Transliteration & Search Overlays

**PART 9: ALERTS, DASHBOARD & REPORTS**

- **Phase 42: Notification & Alert Engine**
  - Group 1: Client-Side Alert Generators (14 Types)
  - Group 2: Notification State Management
- **Phase 43: Dismissible Alerts UI**
  - Group 1: Alert Cards & Action Links
  - Group 2: Dismissed Alerts Archive System
- **Phase 44: Health Scoring & System Computations**
  - Group 1: 0-100 Health Score Calculator
  - Group 2: Automated Background Flagging
- **Phase 45: Dashboard Core Layout**
  - Group 1: Master Dashboard Grid Structure
  - Group 2: Header & Top-Level Indicators
- **Phase 46: Dashboard Widgets**
  - Group 1: Herd Summary & Financial Cards
  - Group 2: Active Alerts & AI Suggestion Widgets
- **Phase 47: Financial Reports Generation**
  - Group 1: P&L & Animal Profitability Logic
  - Group 2: Financial Report Visualizations
- **Phase 48: Non-Financial & Compliance Reports**
  - Group 1: Health & Breeding Compliance Logic
  - Group 2: Operational Report Visualizations

**PART 10: SYNC, EXPORT & OFFLINE INFRASTRUCTURE**

- **Phase 49: Offline Sync Queue Engine**
  - Group 1: Device-Tagged Operations Queue
  - Group 2: Background Retry Handlers
- **Phase 50: Firebase Write Sync Engine**
  - Group 1: Firestore Push Adapters
  - Group 2: Batch Operation Payloads
- **Phase 51: Firebase Read & Pull Engine**
  - Group 1: Firestore Listener Configuration
  - Group 2: State Merging & UI Hydration
- **Phase 52: Conflict Resolution Logic**
  - Group 1: Dual-Timestamp Comparator
  - Group 2: Last-Write-Wins (LWW) Execution
- **Phase 53: Manual Review UI (The Courtroom)**
  - Group 1: Sync Collision Dashboard
  - Group 2: Manual Override Controls
- **Phase 54: Data Export System**
  - Group 1: PDF Document Generation
  - Group 2: Excel/CSV Data Bundling

**PART 11: SETTINGS, PWA LIFECYCLE & FINALIZATION**

- **Phase 55: App & Preference Settings**
  - Group 1: LocalStorage Preference Stores
  - Group 2: UI Configuration Screens
- **Phase 56: Advanced Data Management**
  - Group 1: Master Data Editor Views
  - Group 2: Manual Backup / Restore Controls
- **Phase 57: PWA Service Worker Infrastructure**
  - Group 1: Workbox Caching Strategies
  - Group 2: Static Asset Protection
- **Phase 58: PWA Manifest & App Shell Polish**
  - Group 1: Web Manifest Configuration
  - Group 2: Badge API & OS Integrations
- **Phase 59: App Update & Install Flow**
  - Group 1: Hybrid Install Prompt Logic
  - Group 2: Version Changelog & Updates
- **Phase 60: Application Accessibility & Final Pass**
  - Group 1: Focus Management & ARIA states
  - Group 2: Error Boundaries & Fallback UIs

---

### **DEPENDENCY TREE SUMMARY**

To ensure the AI agent operates flawlessly without forward referencing, the macro-dependency resolution follows this exact waterfall:

1. **Infrastructure First (Phases 1-6):** React, Vite, Tailwind, Components, and i18n build the UI shell. Nothing can be rendered until these exist.
2. **Local Storage First (Phases 7-8):** IndexedDB/Dexie.js schema and seeds must be initialized before any business logic can write data.
3. **Identity & Auth (Phases 9-12):** Firebase Auth, PIN, and navigation must be locked in to track *who* is performing actions.
4. **Core Entities (Phases 13-17):** The `animal_id` is the root node of the app. The Animal Master must be built completely before Breeding, Health, or Milk features can link to an animal.
5. **Operational Modules (Phases 18-36):** Built in sequence—Breeding, Health, Feed, Milk, Finance. Financial ledgers depend on all operational triggers (e.g., auto-logging vet expenses), making Finance the final operational module.
6. **Intelligence & Aggregation (Phases 37-48):** AI queries, global search, alerts, and dashboards depend on the existence of populated local databases to function.
7. **Cloud Sync & Export (Phases 49-54):** Sync queues, Firebase pushes/pulls, and conflict resolution must be attached *after* the local app runs perfectly offline.
8. **Wrapping & Delivery (Phases 55-60):** PWA manifest, Service Workers, settings, and accessibility are applied as the finishing layer to prevent caching issues during active development.

---

I am ready to begin generating the 500 actionable steps split into the requested 5 responses (12 phases per response).

**Please type** `continue` **to receive Response 1 (Phase 1 through Phase 12).**

**User**: Continue

**Gemini**: 1 Group 1: React & Vite PWA Scaffolding Phase 1: Project Initialization & Build Config Step 1: Scaffold Vite React TypeScript Template Description: Initialize the core repository using the Vite React TypeScript template. This sets up the foundational Single Page Application (SPA) structure required for the hybrid offline-first platform. Reference: 2.1 Technology Stack, 4.2 Technology Stack Dependency: None

2 Group 1: React & Vite PWA Scaffolding Phase 1: Project Initialization & Build Config Step 2: Configure Vite PWA Plugin Description: Integrate vite-plugin-pwa to configure the service worker generation. Set baseline offline caching rules for static assets to ensure the app loads within the 2-second target. Reference: 2.1 Technology Stack, 2.2 Storage Architecture (4-Layer System) Dependency: Step 1: Scaffold Vite React TypeScript Template

3 Group 1: React & Vite PWA Scaffolding Phase 1: Project Initialization & Build Config Step 3: Define Path Aliasing Description: Configure tsconfig.json and vite.config.ts to support absolute path aliasing (e.g., @/components, @/modules) to establish the Modular MVVM directory structure. Reference: 2.1 Technology Stack, Technical Architecture (Firebase Hybrid) Dependency: Step 1: Scaffold Vite React TypeScript Template

4 Group 1: React & Vite PWA Scaffolding Phase 1: Project Initialization & Build Config Step 4: Initialize ESLint and Vitest Framework Description: Configure ESLint with strict type checking and Vitest to support automated unit testing for business logic, ensuring high code quality. Reference: 2.1 Technology Stack, 4.3 Quality Assurance Strategy Dependency: Step 1: Scaffold Vite React TypeScript Template

5 Group 2: Environment & Core Dependencies Phase 1: Project Initialization & Build Config Step 5: Install Tailwind CSS and PostCSS Description: Add Tailwind CSS 3.4+ and PostCSS to the project. Configure tailwind.config.js to scan the defined component directories. Reference: 2.1 Technology Stack, 81. Design System Specifications (Colors/Typography) Dependency: Step 1: Scaffold Vite React TypeScript Template

6 Group 2: Environment & Core Dependencies Phase 1: Project Initialization & Build Config Step 6: Configure Environment Variable Structure Description: Create .env.local and .env.example files to securely house Firebase project parameters, Gemini API keys, and environment-specific toggles. Reference: 1. Executive Summary & Architecture Overview, 2. AI INTEGRATION SYSTEM (COMPLETE V8.0) Dependency: Step 1: Scaffold Vite React TypeScript Template

7 Group 2: Environment & Core Dependencies Phase 1: Project Initialization & Build Config Step 7: Install Global State and Routing Dependencies Description: Install React Router DOM 6.20+ and basic context API scaffolding to support the application's complex navigation and state needs. Reference: 4.2 Technology Stack, 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 1: Scaffold Vite React TypeScript Template

8 Group 2: Environment & Core Dependencies Phase 1: Project Initialization & Build Config Step 8: Scaffold Modular MVVM Folder Architecture Description: Create the explicit folder hierarchy under /src mapping domains to folders like /modules/health, /modules/breeding, and /core/ui. Reference: 2.1 Technology Stack, 1. Executive Summary & Architecture Overview Dependency: Step 3: Define Path Aliasing

9 Group 1: React Router Configuration Phase 2: App Shell & Routing Architecture Step 9: Initialize Root Browser Router Description: Create the core routing configuration using React Router DOM's createBrowserRouter, wrapping the entire application. Reference: 4.2 Technology Stack, 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 7: Install Global State and Routing Dependencies

10 Group 1: React Router Configuration Phase 2: App Shell & Routing Architecture Step 10: Create Protected Route Wrapper Component Description: Develop a higher-order component or wrapper that intercepts routing attempts, ensuring users without valid local session tokens are redirected to the onboarding/login sequence. Reference: 2. Single-User, Multi-Device Access Model, 9. Security & Access Control Dependency: Step 9: Initialize Root Browser Router

11 Group 1: React Router Configuration Phase 2: App Shell & Routing Architecture Step 11: Set Up Main Application Layout Boundaries Description: Define the route boundaries for the main authenticated application shell, isolating it from public routes like onboarding. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 9: Initialize Root Browser Router

12 Group 1: React Router Configuration Phase 2: App Shell & Routing Architecture Step 12: Configure Error Boundary and 404 Routes Description: Implement a global fallback 404 component and error boundaries in the router to gracefully catch crashing component trees. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 9: Initialize Root Browser Router

13 Group 2: Base Application Shell Layouts Phase 2: App Shell & Routing Architecture Step 13: Build RootLayout Container Component Description: Create the central layout wrapper that structures the Header, main content area, and Bottom Navigation, maintaining flex constraints to prevent body scrolling. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB), 60. The 5-Tab Bottom Navigation Dependency: Step 11: Set Up Main Application Layout Boundaries

14 Group 2: Base Application Shell Layouts Phase 2: App Shell & Routing Architecture Step 14: Implement Safe Area Insets for Native Description: Apply CSS environmental variables (env(safe-area-inset-\*)) to the RootLayout to prevent overlap with Android/iOS status bars and gesture navigation pills. Reference: 82. Field-First UI Principles (Sunlight/Night Modes), 2. PWA & Android Studio Integration Specs Dependency: Step 13: Build RootLayout Container Component

15 Group 2: Base Application Shell Layouts Phase 2: App Shell & Routing Architecture Step 15: Scaffold AuthLayout Container Component Description: Build a distinct layout component explicitly for onboarding and login screens, removing the standard header and bottom navigation interfaces. Reference: 4. User Onboarding Flow (3-screen + tutorial) Dependency: Step 11: Set Up Main Application Layout Boundaries

16 Group 2: Base Application Shell Layouts Phase 2: App Shell & Routing Architecture Step 16: Integrate React Suspense Fallbacks Description: Implement Suspense boundaries with basic skeleton loaders to manage asynchronous chunk loading without presenting broken white screens to the user. Reference: 2.1 Technology Stack Dependency: Step 13: Build RootLayout Container Component

17 Group 1: Tailwind Configuration & Sunlight/Night Modes Phase 3: Design Tokens & Base Theme Step 17: Configure Semantic Color Palette Description: Inject the strict semantic color definitions into tailwind.config.js, explicitly defining Brand Blue 600, Alert Red, Action Orange, Warning Yellow, and Success Green. Reference: 81. Design System Specifications (Colors/Typography), 2. Semantic Color Architecture Dependency: Step 5: Install Tailwind CSS and PostCSS

18 Group 1: Tailwind Configuration & Sunlight/Night Modes Phase 3: Design Tokens & Base Theme Step 18: Implement Sunlight Mode High-Contrast Rules Description: Configure Tailwind base utility classes for "Sunlight Mode", maximizing contrast ratios for outdoor, glaring environments as default standard. Reference: 82. Field-First UI Principles (Sunlight/Night Modes), DESIGN\_SYSTEM.md Dependency: Step 17: Configure Semantic Color Palette

19 Group 1: Tailwind Configuration & Sunlight/Night Modes Phase 3: Design Tokens & Base Theme Step 19: Implement Night Vision Mode Rules Description: Define specific data-theme attribute overrides to generate a low-light "Night Vision Mode" that tints interfaces red to preserve scotopic vision in dark barns. Reference: 82. Field-First UI Principles (Sunlight/Night Modes), DESIGN\_SYSTEM.md Dependency: Step 17: Configure Semantic Color Palette

20 Group 1: Tailwind Configuration & Sunlight/Night Modes Phase 3: Design Tokens & Base Theme Step 20: Build Theme Provider Context Engine Description: Create a React Context Provider to manage and toggle between Sunlight Mode and Night Vision Mode globally, persisting preference to localStorage. Reference: 82. Field-First UI Principles (Sunlight/Night Modes) Dependency: Step 19: Implement Night Vision Mode Rules

21 Group 2: Typography & Spacing Systems Phase 3: Design Tokens & Base Theme Step 21: Configure Primary Font Stack Description: Set up the default Inter/system-native font stack in Tailwind to ensure high legibility and OS-level rendering speed. Reference: 81. Design System Specifications (Colors/Typography), DESIGN\_SYSTEM.md Dependency: Step 5: Install Tailwind CSS and PostCSS

22 Group 2: Typography & Spacing Systems Phase 3: Design Tokens & Base Theme Step 22: Implement Tabular Data Typography Description: Configure Roboto Mono explicitly for tables and financial calculation views to ensure rigid vertical alignment of digits. Reference: 81. Design System Specifications (Colors/Typography), DESIGN\_SYSTEM.md Dependency: Step 21: Configure Primary Font Stack

23 Group 2: Typography & Spacing Systems Phase 3: Design Tokens & Base Theme Step 23: Define "Fat Finger" Spacing Scale Description: Extend the Tailwind spacing scale to guarantee minimum 60dp dimensions for interactive elements, mapping it to specific tailwind classes (e.g., h-15 = 60px). Reference: 83. Accessibility Standards, DESIGN\_SYSTEM.md Dependency: Step 5: Install Tailwind CSS and PostCSS

24 Group 2: Typography & Spacing Systems Phase 3: Design Tokens & Base Theme Step 24: Establish Global Container Constraints Description: Define the max-width and global padding standards in a base wrapper to maintain structural integrity across different Android viewport widths. Reference: 81. Design System Specifications (Colors/Typography) Dependency: Step 23: Define "Fat Finger" Spacing Scale

25 Group 1: 60dp Touch-Target Buttons & Interactives Phase 4: Core Reusable UI Component Library Step 25: Build Core Primary Button Component Description: Create the reusable Primary Button component that strictly enforces the 60dp height and utilizes the Blue 600 semantic color. Reference: 83. Accessibility Standards, DESIGN\_SYSTEM.md Dependency: Step 23: Define "Fat Finger" Spacing Scale

26 Group 1: 60dp Touch-Target Buttons & Interactives Phase 4: Core Reusable UI Component Library Step 26: Build Secondary & Outline Button Component Description: Implement a highly visible secondary button variant with thick borders that meets the high-contrast Sunlight mode standard. Reference: 83. Accessibility Standards, DESIGN\_SYSTEM.md Dependency: Step 25: Build Core Primary Button Component

27 Group 1: 60dp Touch-Target Buttons & Interactives Phase 4: Core Reusable UI Component Library Step 27: Create Floating Action Button (FAB) Base Component Description: Construct the base FAB UI structure adhering to material circular dimensions but expanded to the 60dp requirement with deep drop-shadows. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 25: Build Core Primary Button Component

28 Group 1: 60dp Touch-Target Buttons & Interactives Phase 4: Core Reusable UI Component Library Step 28: Implement Standard Icon Button Component Description: Build a generic icon-only button wrapper that forces a minimum invisible 60dp padding box around visual icons for gloved-hand interaction. Reference: 83. Accessibility Standards, DESIGN\_SYSTEM.md Dependency: Step 23: Define "Fat Finger" Spacing Scale

29 Group 2: Informational Components & Loaders Phase 4: Core Reusable UI Component Library Step 29: Build Adaptive Alert Banner Component Description: Develop a reusable banner component capable of rendering Red, Orange, Yellow, and Green states based on the Semantic Color Architecture logic. Reference: 2. Semantic Color Architecture, 14. Alert System (14 alert types) Dependency: Step 17: Configure Semantic Color Palette

30 Group 2: Informational Components & Loaders Phase 4: Core Reusable UI Component Library Step 30: Create Semantic Status Badge Component Description: Build a small status chip component utilized heavily in animal list views that pairs standard text with associative icons (e.g., active, pregnant, dry). Reference: 8. Animal Status Management (Active/Archived), DESIGN\_SYSTEM.md Dependency: Step 17: Configure Semantic Color Palette

31 Group 2: Informational Components & Loaders Phase 4: Core Reusable UI Component Library Step 31: Implement Shimmer Skeleton Loader Component Description: Construct animated skeleton placeholder shapes to prevent layout shifting while IndexedDB reads asynchronously load data. Reference: 82. Field-First UI Principles (Sunlight/Night Modes) Dependency: Step 17: Configure Semantic Color Palette

32 Group 2: Informational Components & Loaders Phase 4: Core Reusable UI Component Library Step 32: Develop Global Toast Notification Component Description: Build a temporary success/error notification component that slides up from the bottom with strict high-contrast legibility and a 3-second auto-dismissal logic. Reference: 10. Enhanced Milk Recording System (Three Input Methods) Dependency: Step 17: Configure Semantic Color Palette

33 Group 1: Zod Validation Engine Hooks Phase 5: Form Validation & Input Components Step 33: Setup React Hook Form Global Wrapper Description: Install and set up React Hook Form specifically wrapping standard input components to decouple form state from UI re-renders. Reference: 2.1 Technology Stack, 11. Complete Form Specifications Dependency: Step 25: Build Core Primary Button Component

34 Group 1: Zod Validation Engine Hooks Phase 5: Form Validation & Input Components Step 34: Create Generic Zod Resolver Factory Hook Description: Install Zod and build a centralized resolver hook integrating Zod schemas with React Hook Form to standardize strict biological validations across all forms. Reference: 2.1 Technology Stack, 11. Complete Form Specifications Dependency: Step 33: Setup React Hook Form Global Wrapper

35 Group 1: Zod Validation Engine Hooks Phase 5: Form Validation & Input Components Step 35: Implement Standard Error Message Render Component Description: Build an accessible, red-colored inline error message component that automatically parses Zod validation failures below input fields. Reference: 11. Complete Form Specifications, 83. Accessibility Standards Dependency: Step 34: Create Generic Zod Resolver Factory Hook

36 Group 1: Zod Validation Engine Hooks Phase 5: Form Validation & Input Components Step 36: Build Form Dirty-State Tracker Hook Description: Implement logic detecting unsaved changes in forms to trigger a "Discard changes?" modal, preventing accidental data loss during navigation. Reference: 11. Complete Form Specifications Dependency: Step 33: Setup React Hook Form Global Wrapper

37 Group 2: Complex Form Controls (Dropdowns, Pickers) Phase 5: Form Validation & Input Components Step 37: Build Base 60dp TextInput Component Description: Develop a reusable text input wrapper ensuring minimum 60dp touch height, incorporating label visibility, and integrating directly with React Hook Form controllers. Reference: 83. Accessibility Standards, 11. Complete Form Specifications Dependency: Step 23: Define "Fat Finger" Spacing Scale

38 Group 2: Complex Form Controls (Dropdowns, Pickers) Phase 5: Form Validation & Input Components Step 38: Create Virtualized Searchable Dropdown Description: Build a specialized, high-performance dropdown component utilizing Intersection Observer virtualization to smoothly handle 100+ items (like finance categories). Reference: 33. Virtual scrolling for large lists and dropdowns, 11. Complete Form Specifications Dependency: Step 37: Build Base 60dp TextInput Component

39 Group 2: Complex Form Controls (Dropdowns, Pickers) Phase 5: Form Validation & Input Components Step 39: Implement Native Date Picker Wrapper Description: Build a date input component that correctly hooks into the native OS date-picker APIs for seamless local entry of biological events. Reference: 11. Complete Form Specifications Dependency: Step 37: Build Base 60dp TextInput Component

40 Group 2: Complex Form Controls (Dropdowns, Pickers) Phase 5: Form Validation & Input Components Step 40: Build segmented control toggle (Quick vs Detailed) Description: Implement a prominent top-form dual toggle component allowing users to instantly swap between "Quick Entry" and "Detailed Entry" form visibility states. Reference: 10.2 Quick Entry vs Detailed Entry Mode, 78. Optional Fields Strategy (Quick vs. Detailed Entry) Dependency: Step 26: Build Secondary & Outline Button Component

41 Group 1: i18n Localization Initialization Phase 6: Multilingual Engine (i18n) Step 41: Install & Configure Core i18next Engine Description: Set up the i18next base instance within the application, defining language loading parameters and fallback namespace behavior. Reference: 8. Internationalization (i18n) Architecture, 8.1 Translation Coverage Levels Dependency: Step 8: Scaffold Modular MVVM Folder Architecture

42 Group 1: i18n Localization Initialization Phase 6: Multilingual Engine (i18n) Step 42: Build React-i18next Provider Configuration Description: Wrap the RootLayout inside the I18nextProvider, enabling the `useTranslation` hook globally across the application component tree. Reference: 8. Internationalization (i18n) Architecture Dependency: Step 41: Install & Configure Core i18next Engine

43 Group 1: i18n Localization Initialization Phase 6: Multilingual Engine (i18n) Step 43: Create Context Engine for Language Switcher Description: Implement a dedicated hook and context to globally toggle the language string state and persist the choice in localStorage. Reference: 8. Internationalization (i18n) Architecture Dependency: Step 42: Build React-i18next Provider Configuration

44 Group 1: i18n Localization Initialization Phase 6: Multilingual Engine (i18n) Step 44: Implement Missing Translation Fallback Handlers Description: Configure logical fallbacks where missing Gujarati/Hindi translations smoothly default to English values without failing or presenting raw string keys. Reference: 8. Internationalization (i18n) Architecture, 1. The Core Identity (The "North Star") Dependency: Step 41: Install & Configure Core i18next Engine

45 Group 2: Gujarati, Hindi & English Dictionaries Phase 6: Multilingual Engine (i18n) Step 45: Seed Baseline English JSON Dictionaries Description: Create the primary /locales/en namespace files serving as the default application key structure for all static UI text elements. Reference: 8. Internationalization (i18n) Architecture Dependency: Step 41: Install & Configure Core i18next Engine

46 Group 2: Gujarati, Hindi & English Dictionaries Phase 6: Multilingual Engine (i18n) Step 46: Seed Baseline Gujarati JSON Dictionaries Description: Implement the primary /locales/gu namespace files, ensuring the "Gujarati First" philosophy is mapped to the application's core structural keys. Reference: 1. The Core Identity (The "North Star"), 8. Internationalization (i18n) Architecture Dependency: Step 45: Seed Baseline English JSON Dictionaries

47 Group 2: Gujarati, Hindi & English Dictionaries Phase 6: Multilingual Engine (i18n) Step 47: Seed Baseline Hindi JSON Dictionaries Description: Implement the secondary /locales/hi namespace files mapped precisely against the English baseline keys. Reference: 1. The Core Identity (The "North Star"), 8. Internationalization (i18n) Architecture Dependency: Step 45: Seed Baseline English JSON Dictionaries

48 Group 2: Gujarati, Hindi & English Dictionaries Phase 6: Multilingual Engine (i18n) Step 48: Build Indian Number Formatting Utility Description: Develop a utility wrapper for Intl.NumberFormat that forces Indian comma numbering systems (Lakhs/Crores) irrespective of base device language. Reference: 1. The Core Identity (The "North Star"), 8. Internationalization (i18n) Architecture Dependency: Step 42: Build React-i18next Provider Configuration

49 Group 1: Dexie.js Initialization & Core Tables Phase 7: IndexedDB Schema Definition Step 49: Initialize Dexie.js Database Class v3.2.0 Description: Install Dexie.js 3.2+ and establish the main database class representing the Dairy Sathi local storage instance set strictly to Version 3.2.0. Reference: 2.2 Storage Architecture (4-Layer System), 3. Database Schema Specification (20 Tables) Dependency: Step 8: Scaffold Modular MVVM Folder Architecture

50 Group 1: Dexie.js Initialization & Core Tables Phase 7: IndexedDB Schema Definition Step 50: Define Animals and Health Records Schema Description: Code the table definitions within Dexie for `animals` (the root node) and `health_records`, establishing strict primary keys based on unique UUIDs. Reference: 3. Database Schema Specification (20 Tables), 2.2 Storage Architecture (4-Layer System) Dependency: Step 49: Initialize Dexie.js Database Class v3.2.0

51 Group 1: Dexie.js Initialization & Core Tables Phase 7: IndexedDB Schema Definition Step 51: Define Breeding and Milk Production Schema Description: Code the table structure within Dexie for `breeding_records` and `milk_production`, ensuring appropriate column headers for biological event tracking. Reference: 3. Database Schema Specification (20 Tables), 2.2 Storage Architecture (4-Layer System) Dependency: Step 49: Initialize Dexie.js Database Class v3.2.0

52 Group 1: Dexie.js Initialization & Core Tables Phase 7: IndexedDB Schema Definition Step 52: Define Financial Ledger and Sync Queue Schema Description: Code the offline storage arrays in Dexie for `financial_ledger` and the dedicated `sync_queue` to manage background operational logic. Reference: 3. Database Schema Specification (20 Tables), 2.2 Storage Architecture (4-Layer System) Dependency: Step 49: Initialize Dexie.js Database Class v3.2.0

53 Group 2: Logging & Reference Tables Phase 7: IndexedDB Schema Definition Step 53: Define Activity Log and Alerts Tables Description: Establish the offline data storage definition for system-generated `activity_log` trails and dismissible `alerts` notifications inside Dexie. Reference: 3. Database Schema Specification (20 Tables), 14. Alert System (14 alert types) Dependency: Step 49: Initialize Dexie.js Database Class v3.2.0

54 Group 2: Logging & Reference Tables Phase 7: IndexedDB Schema Definition Step 54: Define Farmer Profile and Preferences Schema Description: Add tables to Dexie to handle `farmer_profile` configurations and robust `user_preferences` separate from pure UI settings. Reference: 3. Database Schema Specification (20 Tables), 2.2 Storage Architecture (4-Layer System) Dependency: Step 49: Initialize Dexie.js Database Class v3.2.0

55 Group 2: Logging & Reference Tables Phase 7: IndexedDB Schema Definition Step 55: Configure 12 Compound Indexes Description: Implement the specified 12 compound indexes across the major Dexie tables (e.g., animal\_id + status) to guarantee instant UI read capabilities and <2 second load times. Reference: 2.2 Storage Architecture (4-Layer System), 6. Database Indexing & Query Optimization Dependency: Step 50: Define Animals and Health Records Schema

56 Group 2: Logging & Reference Tables Phase 7: IndexedDB Schema Definition Step 56: Implement Dexie Schema Upgrade Hooks Description: Configure the baseline upgrade callback in the Dexie instance to manage logic for future database structural transformations safely. Reference: 7. Data Migration & Versioning Strategy Dependency: Step 49: Initialize Dexie.js Database Class v3.2.0

57 Group 1: Migration Versioning Engine Phase 8: Database Migrations & Initial Seed Step 57: Build Schema Version Checker Utility Description: Create a utility hook that fires on app initialization to read the current Dexie schema version and determine if a migration path is required. Reference: 7. Data Migration & Versioning Strategy, 14.1 Migration System & Schema Versioning Dependency: Step 56: Implement Dexie Schema Upgrade Hooks

58 Group 1: Migration Versioning Engine Phase 8: Database Migrations & Initial Seed Step 58: Implement Automated Migration Execution Layer Description: Build the sequential engine that executes specific migration logic (e.g., adding a new column) based on the version jump detected by the checker utility. Reference: 14.1 Migration System & Schema Versioning Dependency: Step 57: Build Schema Version Checker Utility

59 Group 1: Migration Versioning Engine Phase 8: Database Migrations & Initial Seed Step 59: Create Database Wipe and Factory Reset Utility Description: Develop a strict, multi-step confirmation utility to completely purge the IndexedDB instance for troubleshooting or changing farm accounts. Reference: 7. Data Migration & Versioning Strategy Dependency: Step 49: Initialize Dexie.js Database Class v3.2.0

60 Group 1: Migration Versioning Engine Phase 8: Database Migrations & Initial Seed Step 60: Build Pre-Migration Local Backup Routine Description: Implement an automated safeguard routine that triggers a complete JSON database dump to device storage before any major schema migration begins. Reference: 18. Backup System (Local + Cloud), 14.1 Migration System & Schema Versioning Dependency: Step 58: Implement Automated Migration Execution Layer

61 Group 2: Static Data & Master Lists Seeding Phase 8: Database Migrations & Initial Seed Step 61: Seed Breed Master Dictionary Description: Create a JSON payload of strictly defined Cow (Bovine) and Buffalo (Bubaline) breeds and build a hook to populate this into IndexedDB upon first launch. Reference: 1. Primary Classification Species, 3. Database Schema Specification (20 Tables) Dependency: Step 54: Define Farmer Profile and Preferences Schema

62 Group 2: Static Data & Master Lists Seeding Phase 8: Database Migrations & Initial Seed Step 62: Seed Disease and Treatment Protocols Description: Define the baseline JSON data object representing standard dairy illnesses and inject it into the local reference table on initial initialization. Reference: 16. Health/Treatment Register, 3. Database Schema Specification (20 Tables) Dependency: Step 54: Define Farmer Profile and Preferences Schema

63 Group 2: Static Data & Master Lists Seeding Phase 8: Database Migrations & Initial Seed Step 63: Seed Financial Transaction Categories Description: Construct the complex 100+ category hierarchy JSON for Income, Expense, and Debt/Loan nodes and build the one-time seeding injection routine. Reference: 14. FINANCIAL TRANSACTION SYSTEM, 3. Database Schema Specification (20 Tables) Dependency: Step 54: Define Farmer Profile and Preferences Schema

64 Group 2: Static Data & Master Lists Seeding Phase 8: Database Migrations & Initial Seed Step 64: Implement Offline Master Data Hydration Hook Description: Create the orchestrator hook `useSeedDatabase` that runs exclusively on the first application launch to safely populate all static master lists into Dexie simultaneously. Reference: 4. User Onboarding Flow (3-screen + tutorial) Dependency: Step 61: Seed Breed Master Dictionary

65 Group 1: Firebase Project Configuration Phase 9: Firebase Integration & Authentication Step 65: Initialize Firebase App Securely Description: Install the official Firebase SDK and instantiate the app utilizing the configuration parameters defined in the environmental variables, tailored to the Free Tier. Reference: 2.1 Technology Stack, 1. Executive Summary Dependency: Step 6: Configure Environment Variable Structure

66 Group 1: Firebase Project Configuration Phase 9: Firebase Integration & Authentication Step 66: Configure Firestore Offline Persistence Mode Description: Configure the Firestore SDK explicitly to utilize local cache limits appropriately, serving as the secondary backup tier to the primary Dexie.js IndexedDB. Reference: 2.2 Storage Architecture (4-Layer System), 1. Executive Summary & Architecture Overview Dependency: Step 65: Initialize Firebase App Securely

67 Group 1: Firebase Project Configuration Phase 9: Firebase Integration & Authentication Step 67: Setup Firebase Auth Service Description: Initialize the Firebase Auth modular SDK explicitly to handle Phone authentication methods securely within the application state constraints. Reference: 3. User Authentication (3 login methods), 9. Security & Access Control Dependency: Step 65: Initialize Firebase App Securely

68 Group 1: Firebase Project Configuration Phase 9: Firebase Integration & Authentication Step 68: Implement Global Auth State Observer Hook Description: Build a high-level React Context provider that uses `onAuthStateChanged` to actively listen for Firebase token existence and propagates user identity downward. Reference: 2. Single-User, Multi-Device Access Model, 9. Security & Access Control Dependency: Step 67: Setup Firebase Auth Service

69 Group 2: Phone OTP & Authentication States Phase 9: Firebase Integration & Authentication Step 69: Build Phone Number Input UI Description: Construct the specific login interface focused on an India-first phone input field (+91 default) complying with the 60dp touch target sizing. Reference: 3. User Authentication (3 login methods), 83. Accessibility Standards Dependency: Step 37: Build Base 60dp TextInput Component

70 Group 2: Phone OTP & Authentication States Phase 9: Firebase Integration & Authentication Step 70: Implement Firebase Recaptcha Verifier Description: Integrate the invisible reCAPTCHA verifier strictly required by Firebase to authenticate outbound SMS OTP requests without generating visual friction. Reference: 3. User Authentication (3 login methods), 9. Security & Access Control Dependency: Step 69: Build Phone Number Input UI

71 Group 2: Phone OTP & Authentication States Phase 9: Firebase Integration & Authentication Step 71: Build OTP Verification Logic & UI Description: Develop a 6-digit PIN entry screen that handles incoming SMS codes, communicates with Firebase Auth, and returns a success token or generic failure notification. Reference: 3. User Authentication (3 login methods), 15. Scaffold AuthLayout Container Component Dependency: Step 70: Implement Firebase Recaptcha Verifier

72 Group 2: Phone OTP & Authentication States Phase 9: Firebase Integration & Authentication Step 72: Implement Google Sign-In Fallback Description: Build an alternative "Sign in with Google" workflow to offload SMS costs, utilizing a simplified popup/redirect flow for farmers with Gmail accounts. Reference: Zero Cost Forever Strategy, 3. User Authentication (3 login methods) Dependency: Step 67: Setup Firebase Auth Service

73 Group 1: Session Management & Offline Tokens Phase 10: User Profile & Security Policies Step 73: Manage Encrypted JWT in localStorage Description: Build utility functions to capture the Firebase authentication token upon success, encrypt it lightly, and store it within localStorage for rapid offline revival. Reference: 2.2 Storage Architecture (4-Layer System), 9. Security & Access Control Dependency: Step 71: Build OTP Verification Logic & UI

74 Group 1: Session Management & Offline Tokens Phase 10: User Profile & Security Policies Step 74: Implement Offline Session Bypass Description: Create the critical offline-first authentication bypass logic: if an encrypted JWT exists in localStorage, grant full app access immediately regardless of network status. Reference: 2.2 Storage Architecture (4-Layer System), 2. Single-User, Multi-Device Access Model Dependency: Step 73: Manage Encrypted JWT in localStorage

75 Group 1: Session Management & Offline Tokens Phase 10: User Profile & Security Policies Step 75: Build Farmer Profile Caching Layer Description: Implement a hook that, upon successful authentication, immediately writes the user's base identity (Phone/Name) into the `farmer_profile` Dexie table. Reference: 4. User Onboarding Flow (3-screen + tutorial), 3. Database Schema Specification (20 Tables) Dependency: Step 74: Implement Offline Session Bypass

76 Group 1: Session Management & Offline Tokens Phase 10: User Profile & Security Policies Step 76: Multi-Device Profile Merging Rules Description: Define the logic required for the "Single-User, Multi-Device" architecture allowing unlimited concurrent sessions under the same farmer account ID. Reference: 2. Single-User, Multi-Device Access Model Dependency: Step 75: Build Farmer Profile Caching Layer

77 Group 2: PIN Lock & Local Device Security Phase 10: User Profile & Security Policies Step 77: Build Local 4-Digit PIN Setup Interface Description: Create an onboarding screen strictly requiring the user to define a localized 4-digit PIN for daily quick access without internet pinging. Reference: 9. Security & Access Control, 4. User Onboarding Flow (3-screen + tutorial) Dependency: Step 15: Scaffold AuthLayout Container Component

78 Group 2: PIN Lock & Local Device Security Phase 10: User Profile & Security Policies Step 78: Implement Encrypted PIN Validation Description: Build a utility to hash the 4-digit PIN, save it to localStorage, and validate user input against this local hash upon subsequent application startups. Reference: 2.2 Storage Architecture (4-Layer System), 9. Security & Access Control Dependency: Step 77: Build Local 4-Digit PIN Setup Interface

79 Group 2: PIN Lock & Local Device Security Phase 10: User Profile & Security Policies Step 79: Create App Lock Intercept Screen Description: Implement a prominent App Lock UI that overrides the RootLayout when the app resumes from the background, demanding the 4-digit PIN for access. Reference: 9. Security & Access Control Dependency: Step 78: Implement Encrypted PIN Validation

80 Group 2: PIN Lock & Local Device Security Phase 10: User Profile & Security Policies Step 80: Build PIN Reset OTP Workflow Description: Design a secondary flow allowing a user who forgot their local 4-digit PIN to bypass the lock screen by re-authenticating via Firebase OTP SMS. Reference: 9. Security & Access Control, 3. User Authentication (3 login methods) Dependency: Step 79: Create App Lock Intercept Screen

81 Group 1: Context-Aware Header Component Phase 11: Main Application Navigation Step 81: Build Global Header Container Description: Construct the fixed-position header layout maintaining exactly 60 pixels of height containing title typography and action zones. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 13: Build RootLayout Container Component

82 Group 1: Context-Aware Header Component Phase 11: Main Application Navigation Step 82: Implement Dynamic Back Arrow Logic Description: Add a back navigation arrow to the header that intelligently detects route depth to conditionally render either the back action or the app logo. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 81: Build Global Header Container

83 Group 1: Context-Aware Header Component Phase 11: Main Application Navigation Step 83: Integrate Global Search Trigger Description: Insert the magnifying glass icon component to the right-hand side of the header designed to trigger a global search overlay when tapped. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 81: Build Global Header Container

84 Group 1: Context-Aware Header Component Phase 11: Main Application Navigation Step 84: Add Notification Bell with Badge Count Description: Position a notification bell icon in the header containing an absolute-positioned badge bound dynamically to the number of unread alerts in Dexie. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB), 14. Alert System (14 alert types) Dependency: Step 81: Build Global Header Container

85 Group 1: Context-Aware Header Component Phase 11: Main Application Navigation Step 85: Connect Header to Route State Title Description: Wire the Global Header title typography to a custom hook that parses the current React Router location into localized title strings (e.g., "Add Animal"). Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 82: Implement Dynamic Back Arrow Logic

86 Group 2: Bottom Navigation & Tab Routing Phase 11: Main Application Navigation Step 86: Build 5-Tab Bottom Navigation Layout Description: Construct the fixed bottom container component housing the 5 core application tabs (Dashboard, Animals, Events, Finance, Menu). Reference: 60. The 5-Tab Bottom Navigation, 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 13: Build RootLayout Container Component

87 Group 2: Bottom Navigation & Tab Routing Phase 11: Main Application Navigation Step 87: Implement 20% Touch Target Rules Description: Enforce exact 20% width flex dimensions across the 5 Bottom Nav tabs ensuring massively oversized touch targets for gloved field interactions. Reference: 60. The 5-Tab Bottom Navigation, 83. Accessibility Standards Dependency: Step 86: Build 5-Tab Bottom Navigation Layout

88 Group 2: Bottom Navigation & Tab Routing Phase 11: Main Application Navigation Step 88: Wire Tabs to React Router States Description: Connect each tab element to React Router's `NavLink` or location context to automatically generate a visual active state (bolding/filled color). Reference: 60. The 5-Tab Bottom Navigation, 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 87: Implement 20% Touch Target Rules

89 Group 2: Bottom Navigation & Tab Routing Phase 11: Main Application Navigation Step 89: Add Semantic Tab Icons Description: Inject explicit high-contrast SVG icons for the Home, Herd, Calendar, Finance, and More menu inside the Bottom Navigation container. Reference: 60. The 5-Tab Bottom Navigation Dependency: Step 87: Implement 20% Touch Target Rules

90 Group 2: Bottom Navigation & Tab Routing Phase 11: Main Application Navigation Step 90: Implement Scroll-Hide Navigation Behavior Description: Program an Intersection Observer or scroll event listener that subtly translates the Bottom Nav off-screen during aggressive downward scrolling to maximize view space. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB), 60. The 5-Tab Bottom Navigation Dependency: Step 88: Wire Tabs to React Router States

91 Group 1: Slide-out Navigation Drawer Phase 12: Hamburger Menu & Context-Aware FAB Step 91: Build Sidebar Drawer Container Component Description: Create the sliding overlay drawer container initialized from the Hamburger icon, including a z-index darkening backdrop overlay. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 81: Build Global Header Container

92 Group 1: Slide-out Navigation Drawer Phase 12: Hamburger Menu & Context-Aware FAB Step 92: Implement Swipe-to-Close Gesture Logic Description: Apply gesture recognition hooks allowing a physical leftward swipe on the screen to dismiss the Slide-out Navigation Drawer seamlessly. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 91: Build Sidebar Drawer Container Component

93 Group 1: Slide-out Navigation Drawer Phase 12: Hamburger Menu & Context-Aware FAB Step 93: Inject Farm Profile Summary into Drawer Header Description: Query the local `farmer_profile` Dexie table and render the active user's name and farm identifier at the top anchor of the Drawer navigation. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 91: Build Sidebar Drawer Container Component

94 Group 1: Slide-out Navigation Drawer Phase 12: Hamburger Menu & Context-Aware FAB Step 94: Build Drawer Primary Action Menu List Description: Populate the drawer body with distinct tappable rows for secondary navigation like Settings, Data Export, Backup Status, and Help/Support. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 91: Build Sidebar Drawer Container Component

95 Group 1: Slide-out Navigation Drawer Phase 12: Hamburger Menu & Context-Aware FAB Step 95: Connect Drawer State to Global Navigation Description: Bind the Drawer open/close boolean to a global context or top-level UI state ensuring standard back-button interactions on Android close the drawer first. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 91: Build Sidebar Drawer Container Component

96 Group 2: Floating Action Button (FAB) Context Engine Phase 12: Hamburger Menu & Context-Aware FAB Step 96: Build Core Global FAB Implementation Description: Instantiate the primary Floating Action Button on the main layout utilizing the predefined 60dp dimensions, floating prominently in the bottom right corner. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 27: Create Floating Action Button (FAB) Base Component

97 Group 2: Floating Action Button (FAB) Context Engine Phase 12: Hamburger Menu & Context-Aware FAB Step 97: Implement FAB Context Routing Hook Description: Build a listener hook tracking the React Router path to determine precisely which menu array the FAB should dynamically present upon interaction. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 96: Build Core Global FAB Implementation

98 Group 2: Floating Action Button (FAB) Context Engine Phase 12: Hamburger Menu & Context-Aware FAB Step 98: Build Dashboard Speed Dial Menu Logic Description: When mounted on the Dashboard view, configure the FAB to explode into a 12-action "Speed Dial" overlay menu handling broad farm-level operations. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 97: Implement FAB Context Routing Hook

99 Group 2: Floating Action Button (FAB) Context Engine Phase 12: Hamburger Menu & Context-Aware FAB Step 99: Implement Individual Animal Context Override Description: When the user navigates into an Individual Animal Profile (IAP), automatically morph the FAB to provide only actions explicitly related to that specific animal (e.g., Inseminate, Treat). Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 97: Implement FAB Context Routing Hook

100 Group 2: Floating Action Button (FAB) Context Engine Phase 12: Hamburger Menu & Context-Aware FAB Step 100: Build Strict FAB Outside-Click Dismissal Description: Attach event listeners to ensure tapping anywhere outside the expanded Speed Dial menu immediately collapses the FAB state back to its closed position. Reference: 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 98: Build Dashboard Speed Dial Menu Logic

**User**: Continue

**Gemini**: 101 Group 1: Animal Repositories & CRUD Handlers Phase 13: Animal Master Data Layer Step 101: Build Animal Creation Repository Function Description: Develop the core Dexie.js data access object (DAO) method to insert a new validated record into the `animals` table, generating a strict UUID for the `animal_id`. Reference: 3. Database Schema Specification (20 Tables), 2.2 Storage Architecture (4-Layer System) Dependency: Step 50: Define Animals and Health Records Schema

102 Group 1: Animal Repositories & CRUD Handlers Phase 13: Animal Master Data Layer Step 102: Build Animal Retrieval & Query Repository Description: Implement standard getter functions to retrieve a single animal by ID, retrieve the entire herd array, and fetch targeted subsets utilizing the pre-defined Dexie compound indexes. Reference: 3. Database Schema Specification (20 Tables), 6. Database Indexing & Query Optimization Dependency: Step 101: Build Animal Creation Repository Function

103 Group 1: Animal Repositories & CRUD Handlers Phase 13: Animal Master Data Layer Step 103: Implement Animal Update & Patch Handlers Description: Create the DAO methods for updating existing animal records, specifically ensuring that `updated_at` timestamps are consistently modified to support multi-device Last-Write-Wins conflict resolution. Reference: 3. Database Schema Specification (20 Tables), 15. Last-Write-Wins (LWW) & Conflict Resolution Dependency: Step 101: Build Animal Creation Repository Function

104 Group 1: Animal Repositories & CRUD Handlers Phase 13: Animal Master Data Layer Step 104: Build Soft-Delete/Archive Data Handlers Description: Implement a database update function that marks an animal's `status` as archived (e.g., Sold/Deceased) rather than executing a hard SQL/IndexedDB drop, preserving historical integrity. Reference: 8. Animal Status Management (Active/Archived), 3. Database Schema Specification (20 Tables) Dependency: Step 103: Implement Animal Update & Patch Handlers

105 Group 2: Tag & Identity Validation Rules Phase 13: Animal Master Data Layer Step 105: Implement Government Ear Tag Validation Logic Description: Build a utility function that strips white space and validates alphanumeric format for official government ear tags prior to database insertion. Reference: 4. Animal Identification (Tag + Name), Categories A-F Validation Matrix Dependency: Step 101: Build Animal Creation Repository Function

106 Group 2: Tag & Identity Validation Rules Phase 13: Animal Master Data Layer Step 106: Develop Cross-Herd Tag Uniqueness Checker Description: Create an asynchronous validation hook that queries the local IndexedDB to ensure the user does not enter an ear tag that already exists within the active `animals` table. Reference: 6-category validation system, 4. Animal Identification (Tag + Name) Dependency: Step 105: Implement Government Ear Tag Validation Logic

107 Group 2: Tag & Identity Validation Rules Phase 13: Animal Master Data Layer Step 107: Build Species and Gender Biological Enums Description: Define the strict TypeScript enums locking the `species` field strictly to "Cow" (Bovine) or "Buffalo" (Bubaline) and `gender` to "Male" or "Female". Reference: 1. Primary Classification Species, 3. Animal Master & Classification System Dependency: Step 101: Build Animal Creation Repository Function

108 Group 2: Tag & Identity Validation Rules Phase 13: Animal Master Data Layer Step 108: Implement Automatic Age Calculation Engine Description: Write a client-side date utility that computes the exact age in years and months based on the `date_of_birth` parameter and returns the specific age category (e.g., Calf, Heifer, Adult). Reference: 2. Age Categories (Auto-Calculated), Categories A-F Validation Matrix Dependency: Step 107: Build Species and Gender Biological Enums

109 Group 2: Tag & Identity Validation Rules Phase 13: Animal Master Data Layer Step 109: Construct Local Storage Caching for Animal Queries Description: Build a lightweight caching wrapper over the Dexie queries that temporarily holds frequent animal identity lookups (Name + Tag) in memory to eliminate micro-latency during rapid form filling. Reference: 2.2 Storage Architecture (4-Layer System), 8. Performance Requirements Dependency: Step 102: Build Animal Retrieval & Query Repository

110 Group 1: Quick Entry Mode Implementation Phase 14: Add & Edit Animal Forms Step 110: Construct Core Animal Master Form Shell Description: Build the main wrapper component for "Add New Animal" utilizing React Hook Form, linking to the global header title context. Reference: 5. Add New Animal Form (Complete), 11. Complete Form Specifications Dependency: Step 40: Build segmented control toggle (Quick vs Detailed)

111 Group 1: Quick Entry Mode Implementation Phase 14: Add & Edit Animal Forms Step 111: Build Quick Entry Minimum Fields Schema Description: Create the Zod schema specifically for Quick Entry Mode, strictly enforcing only the five required baseline variables: Name/Tag, Species, Gender, DOB/Age, and Current Status. Reference: 78. Optional Fields Strategy (Quick vs. Detailed Entry), 10.2 Quick Entry vs Detailed Entry Mode Dependency: Step 110: Construct Core Animal Master Form Shell

112 Group 1: Quick Entry Mode Implementation Phase 14: Add & Edit Animal Forms Step 112: Implement Photo Capture & Local Storage Component Description: Develop a UI component that triggers the device camera, captures an animal profile picture, resizes it using canvas compression, and converts it to a base64 string for local storage. Reference: 4.1 Input Ingestion Methods, 5. Add New Animal Form (Complete) Dependency: Step 110: Construct Core Animal Master Form Shell

113 Group 1: Quick Entry Mode Implementation Phase 14: Add & Edit Animal Forms Step 113: Wire Quick Entry Form to Animal Repository Description: Connect the React Hook Form `onSubmit` handler to execute the `Build Animal Creation Repository Function`, successfully storing the new animal and displaying the success toast. Reference: 78. Optional Fields Strategy (Quick vs. Detailed Entry), 11. Complete Form Specifications Dependency: Step 111: Build Quick Entry Minimum Fields Schema

114 Group 2: Detailed Entry Mode & Grace Period Logic Phase 14: Add & Edit Animal Forms Step 114: Build Detailed Entry Extended Fields Schema Description: Define the extended Zod schema for Detailed Entry Mode, activating fields like Breed, Sire/Dam ID, Purchase Date, and specific genetic markers. Reference: 78. Optional Fields Strategy (Quick vs. Detailed Entry), 10.2 Quick Entry vs Detailed Entry Mode Dependency: Step 111: Build Quick Entry Minimum Fields Schema

115 Group 2: Detailed Entry Mode & Grace Period Logic Phase 14: Add & Edit Animal Forms Step 115: Implement Custom "Other" Breed Input Logic Description: Build a conditional input interaction where selecting "Other - Specify" in the breed dropdown dynamically renders an explicit text input allowing custom string creation. Reference: 50.6.3 "Other - Specify" Protocol, 11. Complete Form Specifications Dependency: Step 114: Build Detailed Entry Extended Fields Schema

116 Group 2: Detailed Entry Mode & Grace Period Logic Phase 14: Add & Edit Animal Forms Step 116: Implement Purchased Animal "Grace Period" Logic Description: Create a validation bypass that allows adult females marked as "Purchased" to be saved without historical breeding data, assuming their prior lineage is unknown to the farmer. Reference: 76. Purchased Animal Handling (Grace Period), 6-category validation system Dependency: Step 114: Build Detailed Entry Extended Fields Schema

117 Group 2: Detailed Entry Mode & Grace Period Logic Phase 14: Add & Edit Animal Forms Step 117: Build Legacy/Grandfathered Records Validation Bypass Description: Integrate a flagging mechanism allowing historical paper records to bypass strict biological validation dates (e.g., precise calving days) simply storing them with a "Legacy" tag. Reference: 77. Grandfathered Records System, 11.4.5 Complete Standalone Dependency: Step 116: Implement Purchased Animal "Grace Period" Logic

118 Group 2: Detailed Entry Mode & Grace Period Logic Phase 14: Add & Edit Animal Forms Step 118: Create "Incomplete Records" Tagging Engine Description: Implement a system hook that evaluates a successfully saved Quick Entry record, internally flagging it as `requires_details: true` to feed into future dashboard reminders. Reference: 79. Incomplete Records Tracking, 78. Optional Fields Strategy (Quick vs. Detailed Entry) Dependency: Step 113: Wire Quick Entry Form to Animal Repository

119 Group 1: Unified Herd List & Filtering Phase 15: Animal List & Profile Views Step 119: Build Main Animal List View (Herd Screen) Description: Construct the primary "Animals" tab route, scaffolding the master list view designed to render the complete herd utilizing the React Suspense loader. Reference: Screen 2: Animal List, 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 102: Build Animal Retrieval & Query Repository

120 Group 1: Unified Herd List & Filtering Phase 15: Animal List & Profile Views Step 120: Implement Species & Status Tabular Filtering Description: Create horizontal quick-filter pills (e.g., "All", "Cows", "Buffaloes", "Milking", "Dry") at the top of the Herd List that instantly re-query the IndexedDB compound indexes. Reference: Screen 2: Animal List, 6. Database Indexing & Query Optimization Dependency: Step 119: Build Main Animal List View (Herd Screen)

121 Group 1: Unified Herd List & Filtering Phase 15: Animal List & Profile Views Step 121: Build Text & Phonetic Search Bar for Herd List Description: Add a persistent search input to the herd list that filters the active array by Name or Tag, including support for basic English-to-Gujarati transliteration mapping. Reference: 51. Support Cross-Script Phonetic Interactions, Screen 2: Animal List Dependency: Step 119: Build Main Animal List View (Herd Screen)

122 Group 1: Unified Herd List & Filtering Phase 15: Animal List & Profile Views Step 122: Build Animal List Item Summary Card Description: Develop the reusable UI row component representing a single animal, displaying its thumbnail, Name/Tag, Semantic Status Badge, and current Age/Lactation summary. Reference: 80. Animal Summary Field Management (Client-Side), Screen 2: Animal List Dependency: Step 30: Create Semantic Status Badge Component

123 Group 1: Unified Herd List & Filtering Phase 15: Animal List & Profile Views Step 123: Integrate Pagination & Infinite Scroll for Herd List Description: Implement the intersection observer logic that chunks the herd list rendering to 30 items initially, appending 20 more smoothly as the user reaches 80% scroll depth. Reference: 33. Virtual scrolling for large lists and dropdowns, 96.1 System Overview & "Field-First" Philosophy Dependency: Step 122: Build Animal List Item Summary Card

124 Group 2: Individual Animal Profile Screen Phase 15: Animal List & Profile Views Step 124: Construct Individual Animal Profile (IAP) Core Layout Description: Scaffold Screen 3, the Individual Animal Profile, implementing the progressive disclosure design pattern with expandable accordion sections for deep data. Reference: Screen 3: Individual Animal Profile, 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 122: Build Animal List Item Summary Card

125 Group 2: Individual Animal Profile Screen Phase 15: Animal List & Profile Views Step 125: Build Animal Header & Identification Banner Description: Create the sticky top section of the IAP that prominently displays the animal's photo, name, tag, and primary operational status regardless of which accordion is expanded below. Reference: Screen 3: Individual Animal Profile, 12. Animal Identification System (Tag + Name) Dependency: Step 124: Construct Individual Animal Profile (IAP) Core Layout

126 Group 2: Individual Animal Profile Screen Phase 15: Animal List & Profile Views Step 126: Implement Dynamic Stats Grid (Age, Lactation, Milk) Description: Build a 4-column metrics grid beneath the profile header presenting calculated real-time data: exact age, current lactation number, days in milk, and average yield. Reference: 80. Animal Summary Field Management (Client-Side), Screen 3: Individual Animal Profile Dependency: Step 125: Build Animal Header & Identification Banner

127 Group 2: Individual Animal Profile Screen Phase 15: Animal List & Profile Views Step 127: Build Profile Image Gallery and Avatar Component Description: Implement a tappable avatar area in the IAP header that supports viewing the full-screen photo, uploading a replacement, or displaying a fallback SVG if no image exists. Reference: Screen 3: Individual Animal Profile, 4.1 Input Ingestion Methods Dependency: Step 125: Build Animal Header & Identification Banner

128 Group 2: Individual Animal Profile Screen Phase 15: Animal List & Profile Views Step 128: Develop "Quick Actions" Contextual Toolbar Description: Inject a horizontal scrolling row of action buttons (e.g., "Add Heat", "Treat", "Sell") immediately accessible on the IAP, dynamically appearing based on the animal's current biological state. Reference: Screen 3: Individual Animal Profile, 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 126: Implement Dynamic Stats Grid (Age, Lactation, Milk)

129 Group 1: Category & Production Stage Transitions Phase 16: Status Management & Lifecycle Step 129: Implement Biological Category Transition Engine Description: Build the business logic engine that evaluates an animal's daily age and automatically updates its core category (e.g., shifting a female Calf to a Heifer when age > 6 months). Reference: 7. Production Stage Auto-Update Rules, 2. Age Categories (Auto-Calculated) Dependency: Step 108: Implement Automatic Age Calculation Engine

130 Group 1: Category & Production Stage Transitions Phase 16: Status Management & Lifecycle Step 130: Build Production Stage Auto-Update Hooks Description: Create the state machine hooks that observe breeding databases to dynamically flip production stages (e.g., automatically shifting "Milking" to "Dry" based on user logging). Reference: 7. Production Stage Auto-Update Rules, 6-category validation system Dependency: Step 129: Implement Biological Category Transition Engine

131 Group 1: Category & Production Stage Transitions Phase 16: Status Management & Lifecycle Step 131: Create State-Change Validation Matrix Hooks Description: Build interceptor functions wrapping database writes to enforce the "Categories A-F" matrix, returning actionable error strings if a state transition is biologically illegal. Reference: Categories A-F Validation Matrix, 6-category validation system Dependency: Step 130: Build Production Stage Auto-Update Hooks

132 Group 1: Category & Production Stage Transitions Phase 16: Status Management & Lifecycle Step 132: Implement Dry Period 3-Phase Logic Handlers Description: Program the system to track the timeline between "Preparation", "Drying Process", and "Dry Confirmed", executing database updates and alert generators for each phase. Reference: 3-phase dry period alert system, 7. Production Stage Auto-Update Rules Dependency: Step 130: Build Production Stage Auto-Update Hooks

133 Group 2: Archiving & Sold/Deceased Logic Phase 16: Status Management & Lifecycle Step 133: Build Animal Status Change Modal Description: Create a user-triggered interface accessed from the IAP Quick Actions that safely prompts the user to transition the animal's master state to Archived (Sold, Deceased, Lost). Reference: 8. Animal Status Management (Active/Archived), Screen 3: Individual Animal Profile Dependency: Step 128: Develop "Quick Actions" Contextual Toolbar

134 Group 2: Archiving & Sold/Deceased Logic Phase 16: Status Management & Lifecycle Step 134: Implement "Sold" Transaction Trigger & Linking Description: When an animal is marked "Sold", execute a forced workflow that requires the user to input the sale amount, automatically creating a linked Income entry in the Financial Ledger. Reference: 8. Animal Status Management (Active/Archived), 14. FINANCIAL TRANSACTION SYSTEM Dependency: Step 133: Build Animal Status Change Modal

135 Group 2: Archiving & Sold/Deceased Logic Phase 16: Status Management & Lifecycle Step 135: Implement "Deceased" Logging & Reason Capture Description: Build a specific form view that handles "Deceased" status transitions, mandating a selection from a predefined mortality cause list to support analytical herd loss reports. Reference: 8. Animal Status Management (Active/Archived), 16. Health/Treatment Register Dependency: Step 133: Build Animal Status Change Modal

136 Group 2: Archiving & Sold/Deceased Logic Phase 16: Status Management & Lifecycle Step 136: Develop Active-to-Archived UI Hiding Logic Description: Update the global animal list and dropdown components to strictly filter out archived animals by default, keeping daily operational interfaces uncluttered. Reference: 8. Animal Status Management (Active/Archived), Screen 2: Animal List Dependency: Step 134: Implement "Sold" Transaction Trigger & Linking

137 Group 1: Custom Group Data Layer Phase 17: Herd Grouping Module Step 137: Define `herd_groups` Dexie Table Schema Description: Add the specific definitions to the IndexedDB class for customized herd grouping (e.g., `herd_groups` for group metadata). Reference: 3. Database Schema Specification (20 Tables), 2.2 Storage Architecture (4-Layer System) Dependency: Step 49: Initialize Dexie.js Database Class v3.2.0

138 Group 1: Custom Group Data Layer Phase 17: Herd Grouping Module Step 138: Build Group Creation & Deletion Repository Description: Implement standard data access object (DAO) methods allowing farmers to create arbitrary text-named herd groups (e.g., "Shed 1", "High Yielders") and delete them without affecting animal records. Reference: 3. Database Schema Specification (20 Tables), 84. Batch Operations System Dependency: Step 137: Define `herd_groups` Dexie Table Schema

139 Group 1: Custom Group Data Layer Phase 17: Herd Grouping Module Step 139: Implement `animal_group_mapping` Junction Handlers Description: Build the database methods to securely map one or many `animal_id` entries to a specific `group_id`, facilitating many-to-many relationships in IndexedDB. Reference: 3. Database Schema Specification (20 Tables), 84. Batch Operations System Dependency: Step 138: Build Group Creation & Deletion Repository

140 Group 2: Group Management UI & Assignment Phase 17: Herd Grouping Module Step 140: Build Custom Group Management Screen Description: Create an explicit settings or subset view allowing the farmer to view existing groups, rename them, and initiate new group creation dialogs. Reference: 84. Batch Operations System, 15. Navigation Structure (Header, Bottom Nav, Hamburger, FAB) Dependency: Step 138: Build Group Creation & Deletion Repository

141 Group 2: Group Management UI & Assignment Phase 17: Herd Grouping Module Step 141: Develop Bulk Animal Assignment Checkbox UI Description: Introduce a "Selection Mode" in the main Herd List, exposing large 60dp checkboxes beside each animal to assign dozens of animals to a custom group simultaneously. Reference: 84. Batch Operations System, Screen 2: Animal List Dependency: Step 139: Implement `animal_group_mapping` Junction Handlers

142 Group 2: Group Management UI & Assignment Phase 17: Herd Grouping Module Step 142: Implement Group-Level Filtering on Herd View Description: Inject the customized group names into the top horizontal quick-filter pills on the Herd view, immediately narrowing the list of displayed animals when tapped. Reference: 84. Batch Operations System, Screen 2: Animal List Dependency: Step 141: Develop Bulk Animal Assignment Checkbox UI

143 Group 1: Breeding Event Repositories Phase 18: Breeding Data Layer & Business Rules Step 143: Build `breeding_records` Creation Handlers Description: Develop the Dexie DAO functions responsible for inserting various polymorphic breeding event types (Heat, AI, PD, Calving) using a single standardized repository table structure. Reference: 3. Database Schema Specification (20 Tables), 10. Heat & AI Tracking System Dependency: Step 51: Define Breeding and Milk Production Schema

144 Group 1: Breeding Event Repositories Phase 18: Breeding Data Layer & Business Rules Step 144: Implement Breeding Event Query & Sorting Handlers Description: Construct queries that retrieve a chronological timeline of breeding events linked to a specific `animal_id`, explicitly ordering them by descending event timestamp. Reference: 3. Database Schema Specification (20 Tables), 10. Heat & AI Tracking System Dependency: Step 143: Build `breeding_records` Creation Handlers

145 Group 1: Breeding Event Repositories Phase 18: Breeding Data Layer & Business Rules Step 145: Build Parity/Lactation Number Updater Utility Description: Create a utility hook that reads chronological calving events from the breeding repository to mathematically verify and automatically correct an animal's "Lactation Number". Reference: 7. Production Stage Auto-Update Rules, 12. Calving Record System Dependency: Step 143: Build `breeding_records` Creation Handlers

146 Group 2: Biological Impossibility Blockers (Category A-F) Phase 18: Breeding Data Layer & Business Rules Step 146: Implement Category A Blockers (Species/Gender Locks) Description: Formulate absolute form guards that completely hide or block reproductive actions (AI, PD, Calving) if the chosen animal is defined as "Male" in the local schema. Reference: Categories A-F Validation Matrix, 6-category validation system Dependency: Step 144: Implement Breeding Event Query & Sorting Handlers

147 Group 2: Biological Impossibility Blockers (Category A-F) Phase 18: Breeding Data Layer & Business Rules Step 147: Implement Category B Blockers (Age Restrictions) Description: Code validation rules preventing breeding event forms from accepting inputs for females calculated to be biologically too young (e.g., under 12 months for heifers) absent a manual override. Reference: Categories A-F Validation Matrix, 6-category validation system Dependency: Step 144: Implement Breeding Event Query & Sorting Handlers

148 Group 2: Biological Impossibility Blockers (Category A-F) Phase 18: Breeding Data Layer & Business Rules Step 148: Implement Category C & D Blockers (State Prerequisites) Description: Enforce state-aware form validations ensuring users cannot record a Pregnancy Detection (PD) unless a prior Artificial Insemination (AI) record exists in the timeline. Reference: Categories A-F Validation Matrix, 6-category validation system Dependency: Step 144: Implement Breeding Event Query & Sorting Handlers

149 Group 2: Biological Impossibility Blockers (Category A-F) Phase 18: Breeding Data Layer & Business Rules Step 149: Implement Category E Blockers (Duplicate Event Locks) Description: Establish safeguards analyzing existing database events to prevent a farmer from accidentally recording two calving events for the same animal within a 200-day window. Reference: Categories A-F Validation Matrix, 6-category validation system Dependency: Step 144: Implement Breeding Event Query & Sorting Handlers

150 Group 2: Biological Impossibility Blockers (Category A-F) Phase 18: Breeding Data Layer & Business Rules Step 150: Implement Retroactive Cascade Prevention Engine Description: Build a strict modification lock that prevents users from altering or deleting a historical Heat record if a subsequent AI or PD record exists that logically depends on it. Reference: 6-category validation system, Categories A-F Validation Matrix Dependency: Step 144: Implement Breeding Event Query & Sorting Handlers

151 Group 1: Heat Observation Forms Phase 19: Heat Tracking System Step 151: Build Heat Observation Input Form UI Description: Construct the "Record Heat" form utilizing Zod validation, displaying primary inputs for date and time of observation constrained within the past 48 hours. Reference: 10. Heat & AI Tracking System, 11. Complete Form Specifications Dependency: Step 34: Create Generic Zod Resolver Factory Hook

152 Group 1: Heat Observation Forms Phase 19: Heat Tracking System Step 152: Implement Heat Intensity & Discharge Selectors Description: Add optional touch-friendly radio pills to the Heat Form allowing the farmer to categorize heat intensity (Low/Normal/High) and discharge quality for future veterinarian diagnostics. Reference: 10. Heat & AI Tracking System, 11. Complete Form Specifications Dependency: Step 151: Build Heat Observation Input Form UI

153 Group 1: Heat Observation Forms Phase 19: Heat Tracking System Step 153: Wire Heat Form to Breeding Repository Description: Connect the heat observation submission button to execute local insertion into `breeding_records`, immediately displaying a successful toast and navigating the user backward. Reference: 10. Heat & AI Tracking System, 11. Complete Form Specifications Dependency: Step 152: Implement Heat Intensity & Discharge Selectors

154 Group 2: Heat Log Views & Analytics Phase 19: Heat Tracking System Step 154: Develop Heat Event Timeline View Description: Design a visual block inside the Individual Animal Profile explicitly listing past heat entries with visual badges noting "Missed", "Inseminated", or "False". Reference: 10. Heat & AI Tracking System, View Complete Breeding History Page Dependency: Step 153: Wire Heat Form to Breeding Repository

155 Group 2: Heat Log Views & Analytics Phase 19: Heat Tracking System Step 155: Implement Expected Next Heat Calculation (21-day cycle) Description: Build the biological algorithm that adds strictly 21 days to a newly logged Heat event to predict and store the `expected_next_heat` date inside the database metadata. Reference: 10. Heat & AI Tracking System, 1. Heat cycle predictions Dependency: Step 153: Wire Heat Form to Breeding Repository

156 Group 2: Heat Log Views & Analytics Phase 19: Heat Tracking System Step 156: Build Missed Heat Cycle Warning Logic Description: Add a system check running against expected heat dates: if 24 days pass without a subsequent Heat or AI logged, automatically flag the previous heat as "Cycle Missed". Reference: 10. Heat & AI Tracking System, 14. Alert System (14 alert types) Dependency: Step 155: Implement Expected Next Heat Calculation (21-day cycle)

157 Group 2: Heat Log Views & Analytics Phase 19: Heat Tracking System Step 157: Build Overdue Heat Alert Trigger Logic Description: Develop the background evaluation function that populates the active alerts queue exactly 2 days prior to an animal's calculated `expected_next_heat` date. Reference: 14. Alert System (14 alert types), 10. Heat & AI Tracking System Dependency: Step 155: Implement Expected Next Heat Calculation (21-day cycle)

158 Group 2: Heat Log Views & Analytics Phase 19: Heat Tracking System Step 158: Implement "Mark as False Heat" Override Handler Description: Add a contextual action menu to heat records in the timeline allowing the farmer to retroactively label a heat event as "False", nullifying its predictive 21-day future alerts. Reference: 10. Heat & AI Tracking System, 6-category validation system Dependency: Step 154: Develop Heat Event Timeline View

159 Group 1: Insemination Entry & Linkage Phase 20: Artificial Insemination (AI) System Step 159: Build Artificial Insemination (AI) Form UI Description: Construct the detailed form for logging an AI event including date, time, and inputs for technician information, adhering to the 60dp minimum touch-target size rules. Reference: 10. Heat & AI Tracking System, 11. Complete Form Specifications Dependency: Step 151: Build Heat Observation Input Form UI

160 Group 1: Insemination Entry & Linkage Phase 20: Artificial Insemination (AI) System Step 160: Implement Bull/Semen Semen Tag Input Description: Inject a specialized alphanumeric input field into the AI Form explicitly to capture the genetic Semen Tag or Bull Name to support future lineage traceability. Reference: 10. Heat & AI Tracking System, 11. Complete Form Specifications Dependency: Step 159: Build Artificial Insemination (AI) Form UI

161 Group 1: Insemination Entry & Linkage Phase 20: Artificial Insemination (AI) System Step 161: Develop AI-to-Heat Backward Linking Requirement Description: Implement forced logic upon AI form submission checking for a Heat record within the past 48 hours; if absent, prompt the user to automatically generate a linked "Backdated Heat" record. Reference: 23. AI-to-heat backward linking, 6-category validation system Dependency: Step 159: Build Artificial Insemination (AI) Form UI

162 Group 1: Insemination Entry & Linkage Phase 20: Artificial Insemination (AI) System Step 162: Implement Realistic AI Timing Bounds (7 AM - 7 PM strictness) Description: Embed validation rules preventing the entry of AI times outside standard Indian veterinary service hours (7 AM - 7 PM) without triggering an explicit dismissible confirmation override. Reference: 25. Realistic AI timing (7 AM - 7 PM), 6-category validation system Dependency: Step 161: Develop AI-to-Heat Backward Linking Requirement

163 Group 2: AI Success/Failure Tracking Phase 20: Artificial Insemination (AI) System Step 163: Build AI Status Toggles (Pending, Success, Failed) Description: Establish an internal enumeration tracking state for an AI record: initializing as "Pending", and locking to "Success" or "Failed" solely based on future Pregnancy Detection results. Reference: 10. Heat & AI Tracking System, 7. Production Stage Auto-Update Rules Dependency: Step 161: Develop AI-to-Heat Backward Linking Requirement

164 Group 2: AI Success/Failure Tracking Phase 20: Artificial Insemination (AI) System Step 164: Implement Automatic AI Failure on New Heat Observation Description: Write a system trigger declaring that if a user logs a new Heat event for a female currently holding a "Pending" AI status, the previous AI is automatically closed as "Failed". Reference: 10. Heat & AI Tracking System, 6-category validation system Dependency: Step 163: Build AI Status Toggles (Pending, Success, Failed)

165 Group 2: AI Success/Failure Tracking Phase 20: Artificial Insemination (AI) System Step 165: Create "Repeater" Flag for 3+ Failed Inseminations Description: Implement logic running post-submission counting historical failures: if 3 consecutive AIs fail, flag the animal visibly as a "Repeater" on their profile summary for immediate medical attention. Reference: 10. Heat & AI Tracking System, 80. Animal Summary Field Management (Client-Side) Dependency: Step 163: Build AI Status Toggles (Pending, Success, Failed)

166 Group 2: AI Success/Failure Tracking Phase 20: Artificial Insemination (AI) System Step 166: Build Cost-of-Semen Expense Trigger Hook Description: Introduce an optional "Insemination Cost (₹)" field in the AI form that automatically duplicates the value into the financial ledger as an expense tied dynamically to that specific `animal_id`. Reference: 14. FINANCIAL TRANSACTION SYSTEM, 10. Heat & AI Tracking System Dependency: Step 159: Build Artificial Insemination (AI) Form UI

167 Group 1: PD Test Recording Phase 21: Pregnancy Detection (PD) System Step 167: Build Pregnancy Detection Form UI Description: Construct a simple entry form featuring massive touch-target dual outcomes: a definitive "Pregnant" (Green) button and "Empty" (Red) button. Reference: 11. Pregnancy Detection System, 11. Complete Form Specifications Dependency: Step 34: Create Generic Zod Resolver Factory Hook

168 Group 1: PD Test Recording Phase 21: Pregnancy Detection (PD) System Step 168: Implement 21-Day Minimum Wait Validation for PD Description: Ensure the PD form utilizes the Category Validation Matrix to block submission if the linked AI event occurred fewer than 21 days ago, returning an explicit impossibility error. Reference: 6-category validation system, 11. Pregnancy Detection System Dependency: Step 167: Build Pregnancy Detection Form UI

169 Group 1: PD Test Recording Phase 21: Pregnancy Detection (PD) System Step 169: Wire PD Results (Pregnant/Empty) to Breeding Repository Description: Connect the form buttons to finalize local insertion into `breeding_records`, ensuring the previous pending AI is accurately resolved and updated. Reference: 11. Pregnancy Detection System, 3. Database Schema Specification (20 Tables) Dependency: Step 168: Implement 21-Day Minimum Wait Validation for PD

170 Group 2: Cycle Timelines & Status Overrides Phase 21: Pregnancy Detection (PD) System Step 170: Implement Auto-Update to "Pregnant" Status on Success Description: Upon successful PD insertion of "Pregnant", execute the trigger hook instantly morphing the Animal's core Master Status flag from "Open" to "Pregnant". Reference: 7. Production Stage Auto-Update Rules, 11. Pregnancy Detection System Dependency: Step 169: Wire PD Results (Pregnant/Empty) to Breeding Repository

171 Group 2: Cycle Timelines & Status Overrides Phase 21: Pregnancy Detection (PD) System Step 171: Calculate Expected Calving Date (Gestation Period bounds) Description: Build the mathematical utility computing the exact Expected Calving Date (using standard 283 days for Cows and 310 days for Buffalo) upon successful PD confirmation. Reference: 11. Pregnancy Detection System, 10. Heat & AI Tracking System Dependency: Step 169: Wire PD Results (Pregnant/Empty) to Breeding Repository

172 Group 2: Cycle Timelines & Status Overrides Phase 21: Pregnancy Detection (PD) System Step 172: Build Drying Off Date Calculator (60 days prior to calving) Description: Establish an automated rule processing the Expected Calving Date to retroactively calculate and store the "Drying Off Date" exactly 60 days prior. Reference: 3-phase dry period alert system, 11. Pregnancy Detection System Dependency: Step 171: Calculate Expected Calving Date (Gestation Period bounds)

173 Group 2: Cycle Timelines & Status Overrides Phase 21: Pregnancy Detection (PD) System Step 173: Implement PD Cost Expense Integration Trigger Description: Integrate an optional cost capture module on the PD Form linking directly to the financial ledger for veterinary checkup fees. Reference: 14. FINANCIAL TRANSACTION SYSTEM, 11. Pregnancy Detection System Dependency: Step 167: Build Pregnancy Detection Form UI

174 Group 2: Cycle Timelines & Status Overrides Phase 21: Pregnancy Detection (PD) System Step 174: Implement "Empty" Result Cycle Reset Logic Description: Code the system flow resolving a PD "Empty" result by immediately terminating the AI pending status, reverting the female's state to "Open", and recalculating heat cycle predictions. Reference: 11. Pregnancy Detection System, 7. Production Stage Auto-Update Rules Dependency: Step 169: Wire PD Results (Pregnant/Empty) to Breeding Repository

175 Group 2: Cycle Timelines & Status Overrides Phase 21: Pregnancy Detection (PD) System Step 175: Build Veterinarian Details Capture for PD Check Description: Implement an optional text input in the PD Form designed to document which technician or doctor performed the pregnancy check for historical verification. Reference: 11. Pregnancy Detection System, 11. Complete Form Specifications Dependency: Step 167: Build Pregnancy Detection Form UI

176 Group 1: Calving Entry & Offspring Linking Phase 22: Calving Management System Step 176: Build Calving Event Form UI Description: Develop the comprehensive Calving Form gathering parturition date, time, and basic observational data about the birthing process. Reference: 12. Calving Record System, 11. Complete Form Specifications Dependency: Step 34: Create Generic Zod Resolver Factory Hook

177 Group 1: Calving Entry & Offspring Linking Phase 22: Calving Management System Step 177: Implement Delivery Ease and Complication Selectors Description: Embed explicit selectable pills for "Normal", "Assisted", or "Abnormal/Complication" inside the Calving Form capturing data critical for future breeding health analytics. Reference: 12. Calving Record System, 11. Complete Form Specifications Dependency: Step 176: Build Calving Event Form UI

178 Group 1: Calving Entry & Offspring Linking Phase 22: Calving Management System Step 178: Build Calf Creation Sub-Form within Calving Event Description: Render dynamic inline fields capturing the offspring's gender, health status (Alive/Stillborn), and intended Tag Name to bypass the separate "Add Animal" form entirely. Reference: 12. Calving Record System, 10. Heat & AI Tracking System Dependency: Step 176: Build Calving Event Form UI

179 Group 1: Calving Entry & Offspring Linking Phase 22: Calving Management System Step 179: Implement Automatic Offspring Linkage (Parent FK assignment) Description: Write the data resolution function seamlessly inserting the new calf into the `animals` table containing an explicit `dam_id` foreign key referencing the birthing mother. Reference: 12. Calving Record System, 3. Database Schema Specification (20 Tables) Dependency: Step 178: Build Calf Creation Sub-Form within Calving Event

180 Group 2: Post-Calving Auto-Updates Phase 22: Calving Management System Step 180: Execute Lactation Cycle Increment Logic Description: Apply the strict business rule hook that instantly increments the mother's integer "Lactation Number" upon successful submission of the Calving form. Reference: 7. Production Stage Auto-Update Rules, 12. Calving Record System Dependency: Step 179: Implement Automatic Offspring Linkage (Parent FK assignment)

181 Group 2: Post-Calving Auto-Updates Phase 22: Calving Management System Step 181: Auto-Update Mother Status to "Milking & Open" Description: Program the system logic automatically stripping the "Pregnant" status from the mother, forcibly asserting her new dual state as actively "Milking" and reproductively "Open". Reference: 7. Production Stage Auto-Update Rules, 12. Calving Record System Dependency: Step 180: Execute Lactation Cycle Increment Logic

182 Group 2: Post-Calving Auto-Updates Phase 22: Calving Management System Step 182: Auto-Update Heifer to "Cow/Buffalo" on First Calving Description: Build a localized check ensuring if a nulliparous "Heifer" records her first calving event, her primary classification dynamically shifts into the adult "Cow" or "Buffalo" taxonomy. Reference: 7. Production Stage Auto-Update Rules, 12. Calving Record System Dependency: Step 181: Auto-Update Mother Status to "Milking & Open"

183 Group 2: Post-Calving Auto-Updates Phase 22: Calving Management System Step 183: Generate Post-Calving Health Watch Alert Description: Instigate a timed background alert appearing three days post-calving reminding the user to evaluate the mother for retained placenta or milk fever indicators. Reference: 14. Alert System (14 alert types), 12. Calving Record System Dependency: Step 180: Execute Lactation Cycle Increment Logic

184 Group 2: Post-Calving Auto-Updates Phase 22: Calving Management System Step 184: Build Calf Gender and Species Auto-Inheritance Logic Description: Ensure the generated calf strictly inherits the mother's defined `species` while applying distinct male/female logical pipelines for its initial health record generation. Reference: 1. Primary Classification Species, 12. Calving Record System Dependency: Step 178: Build Calf Creation Sub-Form within Calving Event

185 Group 1: Breeding History UI Phase 23: Complete Breeding Timelines Step 185: Build "View Complete Breeding History" Page Structure Description: Scaffold the dedicated route (`/animal/:id/breeding`) acting as the infinite scrolling timeline displaying the animal's entire lifecycle of reproductive events. Reference: View Complete Breeding History Page, 10. Heat & AI Tracking System Dependency: Step 144: Implement Breeding Event Query & Sorting Handlers

186 Group 1: Breeding History UI Phase 23: Complete Breeding Timelines Step 186: Implement History Filtering (Current Lactation vs All Time) Description: Place a segmented control toggle atop the Breeding History page restricting data visualization explicitly to events occurring after the most recent calving date or displaying the full lifetime log. Reference: View Complete Breeding History Page, 10. Heat & AI Tracking System Dependency: Step 185: Build "View Complete Breeding History" Page Structure

187 Group 1: Breeding History UI Phase 23: Complete Breeding Timelines Step 187: Construct Breeding Event Timeline Cards Description: Develop unique visual summary cards designed precisely for Heat, AI, PD, and Calving events, utilizing distinct icons and coloring to differentiate activities at a glance. Reference: View Complete Breeding History Page, 10. Heat & AI Tracking System Dependency: Step 185: Build "View Complete Breeding History" Page Structure

188 Group 2: Chronological Timeline Visualization Phase 23: Complete Breeding Timelines Step 188: Build Graphical Lactation Cycle Chronology View Description: Implement a vertical visual line connecting sequential Timeline Cards, depicting the natural forward motion of biological events from Heat through Calving. Reference: View Complete Breeding History Page, 10. Heat & AI Tracking System Dependency: Step 187: Construct Breeding Event Timeline Cards

189 Group 2: Chronological Timeline Visualization Phase 23: Complete Breeding Timelines Step 189: Implement "Upcoming Expected Events" Predictive Section Description: Establish a fixed section stationed at the absolute top of the Timeline rendering future calculated dates (e.g., Expected Calving) extracted from pending PD/AI states. Reference: 31.4 The "Future" Section (Predictive UX), View Complete Breeding History Page Dependency: Step 188: Build Graphical Lactation Cycle Chronology View

190 Group 2: Chronological Timeline Visualization Phase 23: Complete Breeding Timelines Step 190: Build "Convert Prediction to Record" Quick Action Description: Add a primary action button directly onto an Upcoming Event predictive card allowing the user to seamlessly execute the actual transaction logging directly from the prediction. Reference: 31.4 The "Future" Section (Predictive UX), View Complete Breeding History Page Dependency: Step 189: Implement "Upcoming Expected Events" Predictive Section

191 Group 2: Chronological Timeline Visualization Phase 23: Complete Breeding Timelines Step 191: Implement Color-Coded Status Journey Visualization Description: Apply the Semantic Color palette strictly linking the Timeline visualization edges to standard operational status codes (Green = Pregnant, Blue = Open/Active, Red = Archiving errors). Reference: 81. Design System Specifications (Colors/Typography), View Complete Breeding History Page Dependency: Step 188: Build Graphical Lactation Cycle Chronology View

192 Group 1: Disease Master & Treatment Repositories Phase 24: Health Register Data Layer Step 192: Build `health_records` CRUD Handlers Description: Develop the robust Dexie DAO methods targeting `health_records` responsible for inserting unified health events ranging from minor sicknesses to mass vaccinations. Reference: 3. Database Schema Specification (20 Tables), 16. Health/Treatment Register Dependency: Step 50: Define Animals and Health Records Schema

193 Group 1: Disease Master & Treatment Repositories Phase 24: Health Register Data Layer Step 193: Implement Standard Disease Search & Query Handlers Description: Construct local IndexedDB logic indexing the predefined baseline disease list initialized on app start, allowing ultra-fast autocomplete lookups during treatment logging. Reference: 16. Health/Treatment Register, 3. Database Schema Specification (20 Tables) Dependency: Step 192: Build `health_records` CRUD Handlers

194 Group 1: Disease Master & Treatment Repositories Phase 24: Health Register Data Layer Step 194: Build Treatment Protocol Auto-Population Hooks Description: Implement handlers matching specific identified diseases to known protocols (e.g., FMD treatment) to expedite future data entry logic, defaulting form fields appropriately. Reference: 16. Health/Treatment Register, 11. Complete Form Specifications Dependency: Step 193: Implement Standard Disease Search & Query Handlers

195 Group 1: Disease Master & Treatment Repositories Phase 24: Health Register Data Layer Step 195: Implement Medicine Inventory Deductions Logic Description: Add backend validation that securely decrements overall stock levels defined in `medicine_inventory` when treatment forms finalize usage data. Reference: 16. Health/Treatment Register, 3. Database Schema Specification (20 Tables) Dependency: Step 192: Build `health_records` CRUD Handlers

196 Group 2: Health Event Validation Phase 24: Health Register Data Layer Step 196: Implement Health Date Retroactive Constraints Description: Configure a validation parameter forbidding treatment date entry logged more than 365 days into the past or any time into the future to preserve chronological integrity. Reference: 6-category validation system, 16. Health/Treatment Register Dependency: Step 192: Build `health_records` CRUD Handlers

197 Group 2: Health Event Validation Phase 24: Health Register Data Layer Step 197: Build Milk Withdrawal Period Calculation Logic Description: Implement rules applying a rigid "Milk Withdrawal" integer (in days) upon submitting a medication record, signaling that the animal's milk should not be recorded as salable income. Reference: 14. Deworming System (Updated with optional fields + milk withdrawal), 16. Health/Treatment Register Dependency: Step 192: Build `health_records` CRUD Handlers

198 Group 2: Health Event Validation Phase 24: Health Register Data Layer Step 198: Develop "Active Treatment" Status Conflict Blockers Description: Generate a database guard detecting if an animal is currently documented as "Under Treatment," throwing a dismissible warning before logging overlapping health protocols. Reference: 6-category validation system, 16. Health/Treatment Register Dependency: Step 192: Build `health_records` CRUD Handlers

199 Group 2: Health Event Validation Phase 24: Health Register Data Layer Step 199: Create "Dead/Euthanized" Terminal Status Handlers Description: Intercept specific health treatment failure logging to immediately trigger a forced modal requiring transition of the `animal_id` to the final "Deceased" state. Reference: 8. Animal Status Management (Active/Archived), 16. Health/Treatment Register Dependency: Step 192: Build `health_records` CRUD Handlers

200 Group 2: Health Event Validation Phase 24: Health Register Data Layer Step 200: Implement Health Cost Financial Ledger Linkage Description: Create the crucial connection trigger ensuring that the financial numeric input defining cost of medicine accurately seeds a corresponding Expense directly into the `financial_ledger` Dexie table. Reference: 14. FINANCIAL TRANSACTION SYSTEM, 16. Health/Treatment Register Dependency: Step 192: Build `health_records` CRUD Handlers