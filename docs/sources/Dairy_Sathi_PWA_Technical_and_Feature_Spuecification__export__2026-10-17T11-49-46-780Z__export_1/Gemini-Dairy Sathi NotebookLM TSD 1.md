# Dairy Sathi NotebookLM TSD

**Exported:** 6/18/2026 7:22:23
**Link:** [https://gemini.google.com/app/62be9356bb73ec28](https://gemini.google.com/app/62be9356bb73ec28)

## Prompt:

# 1. Executive Summary & Project Definition

\*\*Project Name:\*\* Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)

\*\*Document Version:\*\* V11.4.6 (Consolidated Master Specification)

\*\*Client:\*\* Vijay Choudhari, Nandotra Village, Gujarat, India

\*\*Target Platform:\*\* Hybrid Offline-First Progressive Web Application (PWA) / Native Android Wrapper

\*\*Development Status:\*\* Production Ready Specification

---

## 1.1 Project Overview and Vision

\*\*Dairy Sathi\*\* is a comprehensive, zero-cost, offline-first digital ecosystem designed to transform small-scale dairy farming in rural India. It bridges the technological divide by providing enterprise-grade herd management tools tailored specifically for farmers with limited technical literacy and intermittent internet connectivity.

The application serves as a centralized operational hub for the dairy farmer, replacing scattered paper records and memory-based management with a robust, data-driven system. It moves beyond simple record-keeping to offer proactive intelligence—predicting breeding cycles, ensuring health compliance, and analyzing financial profitability—all accessible in the user's native language (Gujarati).

\*\*Strategic Vision:\*\* To empower every small dairy farmer in Gujarat with intelligent, accessible tools that work anywhere, anytime, for free, thereby increasing milk productivity, reducing inter-calving periods, and optimizing farm economics.

---

## 1.2 Target Audience and User Persona

The application is architected around the specific constraints and needs of the rural Indian dairy farmer.

\* \*\*Primary User Persona:\*\* Vijay Choudhari (Representative)

\* \*\*Demographics:\*\* 25–50 years old, residing in rural Gujarat.

\* \*\*Farm Profile:\*\* Mixed herd of 5–50 animals (Cows and Buffaloes).

\* \*\*Technical Environment:\*\*

\* \*\*Device:\*\* Budget Android smartphones (₹8,000–₹15,000 range).

\* \*\*Connectivity:\*\* Intermittent 2G/3G; reliable high-speed internet is rare in the field.

\* \*\*Digital Literacy:\*\* Proficient with WhatsApp and basic phone functions but unfamiliar with complex SaaS navigation patterns.

\* \*\*Pain Points:\*\* Missed heat cycles (economic loss), forgotten vaccination dates (health risk), inability to track per-animal profitability, and fear of data loss.

---

## 1.3 Core Architectural Philosophy

The project definition rests on four non-negotiable architectural pillars designed to ensure sustainability and usability in a rural context.

### 1.3.1 Hybrid Offline-First Architecture

The application is built on a \*\*"Local-First"\*\* paradigm. The primary data source is the device's local `IndexedDB`, ensuring 100% functionality (CRUD operations, reporting, search, and AI fallback) regardless of network status. Cloud synchronization via Google Firebase occurs transparently in the background only when connectivity permits, utilizing a conflict-resolution strategy optimized for a single-user, multi-device environment.

### 1.3.2 Zero-Cost Sustainability Strategy

To ensure the application remains free forever for the end-user, the technical architecture is strictly optimized to stay within "Free Tier" limits of infrastructure providers:

\* \*\*Infrastructure:\*\* Optimized for Firebase Spark Plan (Free) through aggressive client-side caching, write-batching, and client-side alert computation.

\* \*\*Intelligence:\*\* Utilizes Google Gemini API Free Tier with a request throttling and queuing system (Fair-Share Algorithm).

\* \*\*Deployment:\*\* Deployed as a PWA wrapped in a native Android shell via Appilix (Free Plan), avoiding recurring app store or server costs.

### 1.3.3 Inclusive Design (Field-First)

The user interface is designed for "field conditions"—high sunlight, single-handed use, and urgency.

\* \*\*Language:\*\* Native Gujarati support is hardcoded into the architecture, not an overlay.

\* \*\*Data Entry:\*\* Features "Quick Entry" modes for rapid capture and "Detailed Entry" for comprehensive records.

\* \*\*Input Methods:\*\* Supports multimodal input including manual typing, Voice-to-Text (Cloud ASR), and Camera OCR for receipt scanning.

### 1.3.4 Data Sovereignty and Safety

The system employs a 4-Layer Backup Strategy to guarantee zero data loss, a critical requirement for user trust.

1. \*\*Real-time Cloud Sync:\*\* Firebase Firestore.

2. \*\*Auto-Local Backup:\*\* Scheduled dumps to device storage.

3. \*\*Manual Export:\*\* JSON/CSV portability.

4. \*\*Google Drive Integration:\*\* User-controlled offsite backup.

---

## 1.4 Scope of Functionality (V11.4.6 Standard)

The project scope has evolved from a basic record-keeper to an intelligent farm operating system. The production-ready specification includes the following critical modules:

### 1.4.1 Core Herd Management

\* \*\*Animal Master:\*\* Comprehensive lifecycle tracking (Birth/Purchase to Sold/Deceased) with support for 7-day grace periods on new purchases and "Grandfathered" records for historical data.

\* \*\*Identification:\*\* Dual-identifier system using Name (Colloquial) and Ear Tag (Government/Formal).

\* \*\*Status Management:\*\* Robust state machine handling Active, Archived, Sold, and Deceased statuses with recursive soft-delete protection to prevent orphaned records.

### 1.4.2 Production and Financial Intelligence

\* \*\*Milk Recording:\*\* Dual-mode tracking supporting \*\*Bi-Monthly Farm-Level\*\* (payment focused) and \*\*Individual Daily\*\* (productivity focused). It utilizes a "Sold-First" allocation method to reconcile production versus sales and tracks waste/spoilage.

\* \*\*Financial System:\*\* Full double-entry style tracking for Income, Expenses, and Debts with 100+ dairy-specific categories. Includes explicit user consent flows for AI financial analysis and anonymization.

### 1.4.3 Reproductive and Health Assurance

\* \*\*Breeding Engine:\*\* Tracks Heat, AI (with backward linking to Heat), Pregnancy Diagnosis (PD), and Calving. Includes logic for "Biological Impossibilities" (Validation Category A) to prevent erroneous data entry.

\* \*\*Health Suite:\*\* Management of Vaccinations, Deworming, and Treatments with a specific "Medical Liability Protection Framework" for AI-assisted diagnostics.

\* \*\*Dry Period Automation:\*\* A sophisticated 3-Phase Alert System (Preparation, Active Drying, Confirmed Dry) to optimize lactation cycles.

### 1.4.4 Artificial Intelligence Integration

The V11.4.6 specification integrates Google Gemini API to provide:

\* \*\*RAG (Retrieval-Augmented Generation):\*\* Context-aware answers combining user data with Ethno-Veterinary Practices (EVP).

\* \*\*Deterministic Calculations:\*\* Separates arithmetic (done via JS) from interpretation (done via AI) to prevent hallucinations.

\* \*\*Multimodal Input:\*\* Receipt scanning (OCR) and voice command processing.

---

## 1.5 Success Metrics and KPIs

The project defines success through measurable adoption and performance targets:

\* \*\*Adoption:\*\* 100–200 active farms within the first 6 months.

\* \*\*Engagement:\*\* >60% Daily Active Users (DAU) among registered farms.

\* \*\*Performance:\*\*

\* \*\*Time to Interactive (TTI):\*\* <3.5 seconds on 3G.

\* \*\*Search Latency:\*\* <50ms for local queries (via MiniSearch).

\* \*\*Sync Reliability:\*\* >99.9% data integrity with device-aware conflict resolution.

\* \*\*Impact:\*\* Reduction of record-keeping time from 2-3 hours/week to <1 hour/week.

---

## 1.6 Project Deliverable Definition

The final deliverable is a self-contained, installable software package consisting of:

1. \*\*PWA Codebase:\*\* React/Vite application optimized for mobile browsers.

2. \*\*Native Android APK:\*\* Generated via Appilix for Play Store or direct distribution.

3. \*\*Backend Infrastructure:\*\* Configured Firebase project (Firestore, Auth, Functions) within free tier limits.

4. \*\*Local Database:\*\* Schema-versioned IndexedDB structure (v3.2.0) with automated migration scripts.

This definition serves as the single source of truth for the project's scope, constraints, and architectural intent as of Document Version 11.4.6.

## Prompt:

# 2. Technical Architecture (Hybrid Offline-First)

\*\*Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Architectural Pattern:\*\* Local-First Progressive Web Application (PWA)

\*\*Primary Constraint:\*\* Zero-Cost Operations & Intermittent Connectivity (Rural 2G/3G)

---

## 2.1 Architectural Paradigm: "Local-First"

The application is architected not as a cloud app that caches data, but as a \*\*local application that synchronizes with the cloud\*\*. This inversion of control is critical for the target environment (rural Gujarat), ensuring the application remains 100% functional regardless of network status.

\* \*\*Primary Source of Truth:\*\* The local `IndexedDB` on the user's device.

\* \*\*Eventual Consistency:\*\* The Cloud (Firestore) acts as a backup and synchronization hub, not the critical path for read/write operations.

\* \*\*Optimistic UI:\*\* All state changes are applied locally immediately (0ms latency perception), with network operations occurring asynchronously in the background.

---

## 2.2 Technology Stack Specification

### 2.2.1 Frontend Core

\* \*\*Framework:\*\* \*\*React 18.2+\*\* (Component-based architecture, extensive ecosystem).

\* \*\*Build Tool:\*\* \*\*Vite 5.0+\*\* (Fast HMR, optimized production bundles, tree-shaking).

\* \*\*Styling:\*\* \*\*Tailwind CSS 3.4+\*\* (Utility-first, low bundle size, design system token integration).

\* \*\*Language:\*\* \*\*JavaScript/TypeScript\*\* (TypeScript recommended for type safety in business logic).

\* \*\*Routing:\*\* \*\*React Router 6.20+\*\* (Client-side routing with protected routes).

\* \*\*State Management:\*\* \*\*React Context API\*\* + `useReducer` (Global state for Auth/Theme; localized state for data). \*Note: Redux is explicitly avoided to reduce boilerplate.\*

### 2.2.2 Critical Libraries & Utilities

\* \*\*Data Persistence:\*\* \*\*Dexie.js 3.2+\*\* (Wrapper for IndexedDB, providing fluent API and robust error handling).

\* \*\*Form Management:\*\* \*\*React Hook Form 7.48+\*\* (Performance-focused, minimizes re-renders).

\* \*\*Validation:\*\* \*\*Zod\*\* (Schema declaration and validation for "Biological Impossibilities" and business rules).

\* \*\*PWA Management:\*\* \*\*Workbox 7.0+\*\* (Service Worker lifecycle, precaching strategies, background sync).

\* \*\*Search Engine:\*\* \*\*MiniSearch 6.0+\*\* (In-memory full-text search index, \~6KB gzipped).

\* \*\*Visualization:\*\* \*\*Recharts 2.10+\*\* (SVG-based charting, lazy-loaded for dashboard performance).

\* \*\*Internationalization:\*\* \*\*react-i18next 13.5+\*\* (Dynamic locale switching without reload).

\* \*\*Virtualization:\*\* \*\*react-window 1.8+\*\* (Efficient rendering of large animal lists).

\* \*\*Utilities:\*\* \*\*date-fns 3.0+\*\* (Immutable date manipulation), \*\*transliteration\*\* (Phonetic search support).

\* \*\*PDF Generation:\*\* \*\*react-pdf/renderer 3.1+\*\* (Client-side report generation).

---

## 2.3 Backend Infrastructure (Serverless)

The backend is entirely serverless, hosted on the Google Firebase platform, optimized to remain within the "Spark" (Free) tier indefinitely for the target user base (50-100 farms).

\* \*\*Database:\*\* \*\*Firebase Firestore\*\* (NoSQL).

\* \*Role:\* Cloud master copy, multi-device synchronization hub.

\* \*Structure:\* Normalized collections, isolated by `farmer\_id`.

\* \*\*Authentication:\*\* \*\*Firebase Authentication\*\*.

\* \*Methods:\* Phone (OTP), Email/Password, Google OAuth.

\* \*Session:\* Long-lived tokens persisted in `localStorage`.

\* \*\*Storage:\*\* \*\*Firebase Storage\*\*.

\* \*Content:\* User-uploaded photos (Animals, Receipts), Backup files.

\* \*Rules:\* Authenticated read/write only, path-based isolation.

\* \*\*Compute:\*\* \*\*Firebase Cloud Functions\*\* (Node.js v18+).

\* \*Role:\* Limited usage for background triggers (e.g., auth triggers) that cannot be handled client-side. \*Note: Most logic is moved client-side to save costs.\*

\* \*\*Hosting:\*\* \*\*Firebase Hosting\*\*.

\* \*Role:\* Serving static PWA assets via global CDN.

---

## 2.4 Local Persistence Layer (The "Offline Engine")

This layer allows the app to function without internet. It uses a tiered storage strategy.

### 2.4.1 Primary Data Store: IndexedDB (via Dexie.js)

\* \*\*Capacity:\*\* Up to 1GB (Browser dependent, typically 50-80% of free disk space).

\* \*\*Schema:\*\* Full replication of Firestore schema (20 Tables: 18 Core + `app\_metadata` + `search\_index`).

\* \*\*Indexing Strategy (12 Compound Indexes):\*\*

1. `farmer\_id + created\_at` (Timeline feeds).

2. `farmer\_id + animal\_id + record\_type` (Animal history).

3. `farmer\_id + alert\_type + due\_date` (Alert dashboard).

4. `animal\_id + health\_record\_type + date` (Health history).

5. `farmer\_id + transaction\_type + transaction\_date` (Financial reports).

6. `animal\_id + status + production\_stage` (Animal lists).

7. `farmer\_id + species + breed + status` (Herd filtering).

8. `heat\_date + animal\_id` (Breeding cycle logic).

9. `ai\_date + pd\_test\_result` (Pregnancy logic).

10. `vaccination\_date + next\_due\_date` (Compliance).

11. `farmer\_id + query\_key` (Query Caching).

12. `farmer\_id + expires\_at` (Cache Eviction).

### 2.4.2 Search Index: MiniSearch

\* \*\*Storage:\*\* Persisted as a serialized JSON blob in IndexedDB `search\_index` table.

\* \*\*Loading:\*\* Deserialized into memory on app launch.

\* \*\*Features:\*\* Fuzzy matching, prefix search, and phonetic transliteration (English/Gujarati/Hindi mixed inputs).

### 2.4.3 Volatile Storage: localStorage

\* \*\*Usage:\*\* Strictly limited to configuration data to prevent storage quota issues.

\* \*\*Keys:\*\* `auth\_tokens`, `user\_preferences` (Language, Theme), `sync\_queue\_meta` (pointers only).

---

## 2.5 AI Integration Architecture (Hybrid Edge/Cloud)

To maintain the "Zero-Cost" promise while providing advanced AI, a hybrid routing architecture is used.

### 2.5.1 Input Processing Layer

\* \*\*Voice Input:\*\*

\* \*Tier 1 (Offline/Free):\* \*\*Web Speech API\*\* (Browser native) for basic text transcription.

\* \*Tier 2 (Cloud):\* \*\*Google Cloud Speech-to-Text\*\* (Fallback for low confidence, strictly rate-limited).

\* \*\*Vision Input:\*\* \*\*Gemini Pro Vision\*\* (via API) for receipt OCR and symptom analysis.

### 2.5.2 Intelligence Layer (Gemini API)

\* \*\*Model:\*\* `gemini-pro` and `gemini-pro-vision`.

\* \*\*Optimization:\*\* \*\*Context Pre-processing Pipeline\*\*.

\* Raw data (e.g., 3 years of milk records) is aggregated client-side into statistical summaries (JSON) \*before\* prompt injection.

\* \*Impact:\* Reduces token usage by 97%.

\* \*\*RAG Architecture (Retrieval-Augmented Generation):\*\*

\* \*Knowledge Base:\* Ethno-Veterinary Practices (EVP) protocols stored locally.

\* \*Context Injection:\* System scans local `sync\_queue` for pending changes (e.g., "Cow just sold") and injects this into the prompt to ensure AI advice reflects reality even if data hasn't synced to the cloud.

### 2.5.3 Rate Limiting & Fairness

\* \*\*Quota:\*\* 1,500 requests/day (Shared across all users).

\* \*\*Queuing:\*\* Priority Queue system (Critical Health > Breeding > Financial).

\* \*\*Fair Share:\*\* Dynamic allocation based on current traffic and per-user daily usage limits.

---

## 2.6 Data Flow & Synchronization Strategy

### 2.6.1 The "Optimistic" Write Path

1. \*\*User Action:\*\* User submits a form (e.g., Record Milk).

2. \*\*Validation:\*\* Zod schema validation runs synchronously.

3. \*\*Local Commit:\*\* Data written to IndexedDB immediately.

4. \*\*UI Update:\*\* Interface reflects change instantly (0ms latency).

5. \*\*Queue:\*\* Operation added to `sync\_queue` table in IndexedDB (tagged with `device\_id` and `timestamp`).

6. \*\*Background Sync:\*\* Service Worker detects connectivity and attempts flush.

### 2.6.2 Synchronization Engine

\* \*\*Trigger:\*\* Network `online` event, App launch, or periodic interval (adaptive based on battery).

\* \*\*Conflict Resolution:\*\* \*\*Device-Aware Last-Write-Wins (LWW)\*\*.

\* Uses `server\_normalized\_at` timestamps.

\* \*Field-Level Merging:\* Non-conflicting fields from different devices are merged.

\* \*Critical Conflicts:\* Status changes (e.g., Sold vs. Deceased) prompt manual resolution via UI.

\* \*\*Retry Logic:\*\* Exponential backoff (5s, 15s, 45s, 1h, 7h).

---

## 2.7 Infrastructure Optimization (Zero-Cost Strategy)

Architecture choices explicitly designed to minimize Firestore writes/reads.

\* \*\*Computed Fields:\*\* Fields like `days\_overdue`, `is\_overdue`, and `alert\_priority` are \*\*never stored\*\* in the database. They are computed dynamically on the client-side during read.

\* \*Impact:\* Saves \~46,500 writes/month.

\* \*\*Batch Writes:\*\* Animal summary fields (`total\_milk`, `last\_calving\_date`) are updated in the same write batch as the event record, avoiding Cloud Function triggers.

\* \*\*Query Caching:\*\* Complex query results (e.g., Financial Reports) are cached in IndexedDB (`query\_cache` table) for 1 hour.

\* \*\*Auto-Archive:\*\* A client-side scheduled task (running at 2 AM) moves records older than 2 years to a cold storage collection, keeping active indexes light.

\* \*\*Milk Normalization:\*\* Production data (`production\_records`) is decoupled from financial data (`financial\_transactions`), allowing operational logging without requiring financial entry overhead.

---

## 2.8 Performance Standards & Budgets

| Metric | Target | Enforced By |

| :--- | :--- | :--- |

| \*\*Time to Interactive (TTI)\*\* | < 3.5s (3G) | Bundle Analysis / Lazy Loading |

| \*\*Local Write Latency\*\* | < 100ms | IndexedDB (Dexie) |

| \*\*Local Read (Single)\*\* | < 50ms | IndexedDB Indexes |

| \*\*Local Read (List 50+)\*\* | < 200ms | Virtualization (react-window) |

| \*\*Search Query\*\* | < 50ms | MiniSearch |

| \*\*Cloud Sync (Single)\*\* | < 2s | Firestore SDK |

| \*\*Bundle Size\*\* | < 500KB (Gzipped) | Code Splitting |

---

## 2.9 Security & Privacy Architecture

### 2.9.1 Model: Single-User, Multi-Device

\* \*\*Authentication:\*\* 90-day re-authentication cycle.

\* \*\*Device Management:\*\* Each login generates a unique `device\_id`. All write operations are tagged with this ID for audit trails.

\* \*\*Access Control:\*\* Strict Firestore Security Rules enforcing `request.auth.uid == resource.data.farmer\_id`.

### 2.9.2 Data Protection

\* \*\*Encryption:\*\* All data encrypted in transit (TLS 1.3) and at rest (Google Cloud managed keys).

\* \*\*Local Encryption:\*\* Reliance on device-level security (PIN/Biometric). \*Sensitive exports (PDF/JSON) allow user-defined passwords.\*

\* \*\*Anonymization:\*\* Financial data sent to AI for analysis is stripped of PII (Names, IDs) before API transmission; user consent is explicitly required.

### 2.9.3 Disaster Recovery

\* \*\*Recursive Soft Deletes:\*\* "Deleted" records are flagged `is\_deleted=true` and retained for 30 days. Deletion of a parent (Animal) checks for child records (Events) to prevent orphans.

\* \*\*Backup:\*\* 4-Layer Redundancy (Cloud Sync, Auto-Local, Manual Export, Google Drive).

## Prompt:

# 3. Database Schema Specification (20 Tables)

\*\*Schema Version:\*\* `v3.2.0`

\*\*Architecture:\*\* Relational Schema adapted for NoSQL (Firestore) + Local Persistence (IndexedDB)

\*\*Primary Keys:\*\* Firebase Auto-ID (20-char base62, lexicographically sortable)

\*\*Constraint:\*\* Zero-Cost Optimization (Client-side computation favored over read/write heavy triggers)

---

## 3.1 Schema Architecture & Global Standards

### 3.1.1 Dual-Timestamp Architecture (Timezone Integrity)

To resolve conflicts in a single-user, multi-device environment with potential clock drift, every record maintains two distinct timestamp sets.

\* \*\*`user\_recorded\_at`\*\*: The local device timestamp when the record was created/edited. Used for UI display to preserve the user's context.

\* \*\*`server\_normalized\_at`\*\*: The UTC timestamp established upon synchronization or normalized relative to server time. Used for all business logic, sorting, and validation (e.g., ensuring AI date > Birth date).

### 3.1.2 Global Field Definitions

All 20 tables inherit the following \*\*Infrastructure Fields\*\* to support sync, audit, and offline capabilities:

| Field Name | Data Type | Description |

| :--- | :--- | :--- |

| `\[table\]\_id` | `String (UUID)` | \*\*Primary Key\*\*. Firebase Auto-ID format. |

| `farmer\_id` | `String (UUID)` | \*\*Foreign Key\*\*. Tenant isolation. Indexed for security rules. |

| `created\_at` | `ISO 8601` | Record creation timestamp. |

| `updated\_at` | `ISO 8601` | Last modification timestamp. |

| `user\_recorded\_at` | `ISO 8601` | Local device time at entry (UI Display). |

| `server\_normalized\_at` | `ISO 8601` | Normalized UTC time (Logic/Ordering). |

| `firebase\_synced` | `Boolean` | Sync status flag (`false` = pending upload). |

| `device\_last\_modified` | `String` | ID of the device that performed the last write. |

| `is\_deleted` | `Boolean` | Soft-delete flag (records retained 30 days before purge). |

---

## 3.2 Core Entity Tables

### 3.2.1 `farmers` (Profile & Configuration)

Stores farm-level identity and global configuration state.

\* \*\*Primary Key:\*\* `farmer\_id`

\* \*\*Fields:\*\*

\* `phone`: `String` (Unique, Indexed)

\* `email`: `String` (Unique, Indexed, Nullable)

\* `farm\_name`: `String` (Required)

\* `district`: `String`

\* `state`: `String` (Default: "Gujarat")

\* `total\_animals`: `Integer` (Client-updated counter)

\* `cooperative\_member`: `Boolean`

\* `cooperative\_name`: `String` (Nullable)

\* `preferred\_language`: `Enum` (`gu`, `hi`, `en`)

\* `schema\_version`: `String` (e.g., "3.2.0")

\* `server\_time\_offset`: `Decimal` (Rolling average of last 5 syncs)

\* `ai\_disclaimer\_accepted`: `Boolean` (Liability protection)

\* `financial\_ai\_consent`: `Boolean` (Privacy protection)

### 3.2.2 `animals` (Master Record)

The central entity linked to all operational records. Contains "Smart Summary" fields updated via client-side batch writes to reduce read costs.

\* \*\*Primary Key:\*\* `animal\_id`

\* \*\*Fields:\*\*

\* `tag\_number`: `String` (Unique per farm, Nullable)

\* `name`: `String` (Required, Indexed)

\* `species`: `Enum` (`Cow`, `Buffalo`)

\* `breed`: `String` (Predefined list + Custom)

\* `gender`: `Enum` (`Male`, `Female`)

\* `date\_of\_birth`: `Date`

\* `dob\_source`: `Enum` (`actual`, `age\_estimate`, `lactation\_estimate`)

\* `age\_group`: `Enum` (`Calf`, `Weaner`, `Heifer`, `Adult`)

\* `date\_of\_entry`: `Date` (Required)

\* `how\_acquired`: `Enum` (`Born`, `Purchased`, `Gift`)

\* `status`: `Enum` (`Active`, `Sold`, `Deceased`, `Transferred`)

\* `group\_assignment`: `String` (e.g., "Milking Group A")

\* \*\*Lineage:\*\* `mother\_id` (FK), `father\_id` (FK)

\* \*\*Smart Summaries (Client-Maintained):\*\*

\* `current\_lactation\_number`: `Integer`

\* `total\_calvings`: `Integer`

\* `last\_breeding\_date`: `Date`

\* `last\_vaccination\_date`: `Date`

\* `current\_weight\_kg`: `Decimal`

\* `summary\_last\_updated`: `Timestamp`

---

## 3.3 Breeding Management Tables

### 3.3.1 `heat\_records`

Tracks estrus cycles. V11.3 adds backward linking for AI-generated heats.

\* \*\*Primary Key:\*\* `heat\_id`

\* \*\*Fields:\*\*

\* `animal\_id`: `String (FK)`

\* `heat\_date`: `Date` (Required)

\* `heat\_time`: `Time` (Optional)

\* `intensity`: `Enum` (`Strong`, `Moderate`, `Weak`, `Silent`)

\* `symptoms\_observed`: `Array<String>`

\* `entry\_method`: `Enum` (`Manual`, `Voice`, `Auto`)

\* `is\_auto\_generated`: `Boolean` (True if created retroactively from AI record)

\* `generated\_from\_ai\_id`: `String (FK)` (Nullable)

### 3.3.2 `ai\_records` (Insemination)

Tracks artificial insemination events. Triggers PD test scheduling.

\* \*\*Primary Key:\*\* `ai\_id`

\* \*\*Fields:\*\*

\* `animal\_id`: `String (FK)`

\* `ai\_date`: `Date` (Required)

\* `heat\_date`: `Date` (Reference to `heat\_records`)

\* `bull\_type`: `String`

\* `semen\_quality`: `String`

\* `ai\_technician`: `String`

\* `cost`: `Decimal` (Required)

\* `pd\_test\_scheduled`: `Date` (Calculated: `ai\_date` + 75 days)

\* `pd\_test\_result`: `Enum` (`Pending`, `Positive`, `Negative`)

\* `expected\_calving\_date`: `Date` (Calculated if Positive)

\* `heat\_record\_missing`: `Boolean` (Flag for data integrity)

### 3.3.3 `pregnancy\_tests`

Records results of PD checks. Updates `ai\_records` status.

\* \*\*Primary Key:\*\* `pd\_id`

\* \*\*Fields:\*\*

\* `animal\_id`: `String (FK)`

\* `ai\_id`: `String (FK)`

\* `test\_date`: `Date` (Required)

\* `result`: `Enum` (`Pregnant`, `Not Pregnant`, `Inconclusive`)

\* `veterinarian`: `String`

\* `cost`: `Decimal`

### 3.3.4 `calving\_records`

Captures birth events. Triggers auto-creation of calf records in `animals` table.

\* \*\*Primary Key:\*\* `calving\_id`

\* \*\*Fields:\*\*

\* `mother\_id`: `String (FK to animals)`

\* `pd\_test\_id`: `String (FK)`

\* `calving\_date`: `Date` (Required)

\* `calving\_type`: `Enum` (`Normal`, `Assisted`, `C-Section`)

\* `calf\_gender`: `Enum` (`Male`, `Female`)

\* `calf\_weight\_kg`: `Decimal`

\* `colostrum\_fed`: `Boolean`

\* `placenta\_expelled`: `Boolean`

\* `lactation\_number`: `Integer` (Incremented from mother's summary)

\* `calf\_animal\_id`: `String (FK)` (Reference to new animal record if added to herd)

---

## 3.4 Health Management Tables

### 3.4.1 `vaccination\_records`

\* \*\*Primary Key:\*\* `vaccination\_id`

\* \*\*Fields:\*\*

\* `animal\_id`: `String (FK)`

\* `vaccine\_name`: `Enum` (Predefined list: FMD, HS, BQ, etc.)

\* `vaccination\_date`: `Date`

\* `next\_due\_date`: `Date` (Calculated based on `next\_due\_interval\_days`)

\* `next\_due\_interval\_days`: `Integer`

\* `batch\_number`: `String`

\* `cost`: `Decimal`

### 3.4.2 `deworming\_records`

\* \*\*Primary Key:\*\* `deworming\_id`

\* \*\*Fields:\*\*

\* `animal\_id`: `String (FK)`

\* `medicine\_name`: `String`

\* `deworming\_date`: `Date`

\* `dose\_amount`: `Decimal`

\* `milk\_withdrawal\_days`: `Integer` (Safety lockout)

\* `milk\_withdrawal\_until`: `Date` (Calculated)

### 3.4.3 `dehorning\_records`

\* \*\*Primary Key:\*\* `dehorning\_id`

\* \*\*Fields:\*\*

\* `animal\_id`: `String (FK)` (Validation: Calf < 6 months only)

\* `dehorning\_date`: `Date`

\* `method`: `Enum` (`Hot Iron`, `Paste`)

\* `pain\_management`: `String` (Required: "Local Anesthetic", etc.)

### 3.4.4 `health\_records`

General sickness and treatment tracking. Includes EVP integration.

\* \*\*Primary Key:\*\* `health\_id`

\* \*\*Fields:\*\*

\* `animal\_id`: `String (FK)`

\* `condition\_name`: `String` (e.g., "Mastitis")

\* `onset\_date`: `Date`

\* `severity`: `Enum` (`Mild`, `Moderate`, `Severe`)

\* `treatment\_type`: `Enum` (`EVP`, `Veterinary`, `Combined`)

\* `outcome`: `Enum` (`Resolved`, `Chronic`, `Died`)

\* `medication\_given`: `Array<String>`

\* `photos`: `Array<URL>`

---

## 3.5 Production & Financial Tables

### 3.5.1 `production\_records` (Normalized V11.4)

Stores physical milk output separate from financial sales. Supports bi-monthly or daily entry.

\* \*\*Primary Key:\*\* `production\_id`

\* \*\*Fields:\*\*

\* `recording\_date`: `Date`

\* `period\_type`: `Enum` (`shift`, `daily`, `bi-monthly`)

\* `period\_start`: `Date`

\* `period\_end`: `Date`

\* `total\_produced\_liters`: `Decimal` (Calculated)

\* `calf\_consumption\_liters`: `Decimal`

\* `home\_consumption\_liters`: `Decimal`

\* `waste\_spoilage\_liters`: `Decimal` (New V11.4)

\* `waste\_reason`: `Enum` (`spill`, `mastitis`, `withdrawal`)

\* `available\_for\_sale\_liters`: `Decimal`

\* `entry\_method`: `Enum` (`manual`, `camera\_ocr`, `sms\_import`)

\* `data\_source`: `String`

### 3.5.2 `financial\_transactions`

Double-entry style financial tracking. Links to production and animal records.

\* \*\*Primary Key:\*\* `transaction\_id`

\* \*\*Fields:\*\*

\* `transaction\_type`: `Enum` (`Income`, `Expense`)

\* `category`: `String` (100+ standardized categories)

\* `subcategory`: `String`

\* `amount`: `Decimal`

\* `transaction\_date`: `Date`

\* `payment\_status`: `Enum` (`Paid`, `Pending`)

\* `linked\_animal\_id`: `String (FK)` (Nullable)

\* `linked\_production\_id`: `String (FK)` (Nullable, link to `production\_records`)

\* `is\_anonymized`: `Boolean` (Flag for AI analysis consent)

\* `receipt\_url`: `String` (Storage URL)

---

## 3.6 System & Metadata Tables

### 3.6.1 `alerts` (Optimized V11.4)

Computed fields (`days\_overdue`) removed to save writes.

\* \*\*Primary Key:\*\* `alert\_id`

\* \*\*Fields:\*\*

\* `animal\_id`: `String (FK)`

\* `alert\_type`: `Enum` (14 Types)

\* `priority`: `Enum` (`red`, `orange`, `yellow`)

\* `due\_date`: `Date` (Static)

\* `is\_dismissible`: `Boolean`

\* `phase\_1\_dismissed`: `Boolean` (Dry period logic)

\* `snooze\_until`: `Date`

### 3.6.2 `activities` (Audit Log)

Immutable log of all farm operations.

\* \*\*Primary Key:\*\* `activity\_id`

\* \*\*Fields:\*\*

\* `activity\_type`: `Enum`

\* `description`: `String`

\* `source\_type`: `Enum` (`Manual`, `Voice`, `AI`, `Auto-Generated`)

\* `linked\_transaction\_id`: `String (FK)`

\* `details`: `JSON` (Snapshot of change)

### 3.6.3 `dismissed\_alerts\_archive`

Stores history of user actions on alerts.

\* \*\*Primary Key:\*\* `archive\_id`

\* \*\*Fields:\*\*

\* `alert\_id`: `String (FK)`

\* `dismissal\_reason`: `String`

\* `dismissal\_date`: `Date`

\* `retention\_until`: `Date` (Auto-purge date)

### 3.6.4 `user\_preferences`

Device-agnostic settings synced across user devices.

\* \*\*Primary Key:\*\* `preference\_id`

\* \*\*Fields:\*\*

\* `language`: `Enum` (`gu`, `hi`, `en`)

\* `form\_entry\_mode`: `Enum` (`quick`, `detailed`)

\* `dry\_period\_alert\_mode`: `Enum` (`smart`, `active`, `passive`)

\* `default\_milk\_price`: `Decimal`

\* `filter\_preferences`: `JSON`

### 3.6.5 `app\_metadata` (Versioning)

Controls migration triggers.

\* \*\*Primary Key:\*\* `metadata\_id`

\* \*\*Fields:\*\*

\* `schema\_version`: `String` (e.g., "3.2.0")

\* `last\_migration\_date`: `Timestamp`

\* `app\_version`: `String`

\* `last\_cache\_cleanup`: `Timestamp`

### 3.6.6 `deletion\_metadata` (Soft Delete Protection)

Enables recursive restoration of deleted data.

\* \*\*Primary Key:\*\* `deletion\_id`

\* \*\*Fields:\*\*

\* `parent\_record\_id`: `String`

\* `parent\_record\_type`: `String`

\* `child\_record\_ids`: `JSON Array` (List of cascade-deleted IDs)

\* `purge\_scheduled\_date`: `Date` (Deleted + 30 days)

### 3.6.7 `search\_index` (Local Search)

Persists the MiniSearch index to disk to speed up cold starts.

\* \*\*Primary Key:\*\* `index\_id`

\* \*\*Fields:\*\*

\* `index\_data`: `JSON` (Serialized MiniSearch structure)

\* `record\_count`: `Integer`

\* `last\_rebuild`: `Timestamp`

### 3.6.8 `query\_cache` (Performance Layer)

New in V11.4. Stores complex query results to bypass recalculation.

\* \*\*Primary Key:\*\* `cache\_key` (Composite: `farmer\_id` + `query\_hash`)

\* \*\*Fields:\*\*

\* `data`: `JSON` (Cached result set)

\* `expires\_at`: `Timestamp`

\* `created\_at`: `Timestamp`

## Prompt:

# 4. Database Indexing & Query Optimization

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Primary Constraint:\*\* Low-latency performance (<100ms) on budget Android hardware with large datasets (>5 year retention).

\*\*Architectural Strategy:\*\* "Local-First Read Optimization" utilizing a tiered indexing strategy across IndexedDB, In-Memory Search, and Cloud Firestore.

---

## 4.1 Indexing Strategy Overview

The application employs a \*\*Hybrid Indexing Architecture\*\* designed to minimize computation during the "Hot Path" (user interaction) and shift sorting/filtering costs to write time or background processes.

### 4.1.1 Tiered Performance Model

1. \*\*Tier 1: Compound IndexedDB Indexes (Primary):\*\* Handles 90% of standard list filtering and sorting.

2. \*\*Tier 2: In-Memory Search Index (MiniSearch):\*\* Handles full-text search, fuzzy matching, and phonetic transliteration.

3. \*\*Tier 3: Query Result Cache:\*\* Stores pre-computed complex aggregations (e.g., dashboard stats) to bypass recalculation.

4. \*\*Tier 4: Firestore Composite Indexes (Cloud):\*\* Enables efficient multi-field queries during background synchronization.

---

## 4.2 IndexedDB Compound Indexes (Local Persistence)

To ensure sub-50ms query response times on budget devices, standard single-field indexes are insufficient. The schema utilizes \*\*12 Performance-Critical Compound Indexes\*\* defined in `Dexie.js`. These indexes are optimized for the specific query patterns used in the application's major list views.

### 4.2.1 Operational Indexes

| Index Name | Composite Key | Usage Scenario | Query Pattern |

| :--- | :--- | :--- | :--- |

| \*\*`idx\_activity\_feed`\*\* | `\[farmer\_id+created\_at\]` | \*\*Global Activity Timeline\*\* | `where('farmer\_id').equals(uid).reverse().sortBy('created\_at')` |

| \*\*`idx\_animal\_records`\*\* | `\[farmer\_id+animal\_id+record\_type\]` | \*\*Individual Animal Profile\*\* | `where('\[farmer\_id+animal\_id+record\_type\]').equals(\[uid, aid, 'vaccination'\])` |

| \*\*`idx\_dashboard\_alerts`\*\* | `\[farmer\_id+alert\_type+due\_date\]` | \*\*Active Alerts Widget\*\* | `where('\[farmer\_id+alert\_type\]').between(\[uid, min\], \[uid, max\]).sortBy('due\_date')` |

| \*\*`idx\_health\_history`\*\* | `\[animal\_id+health\_record\_type+date\]` | \*\*Health History View\*\* | `where('\[animal\_id+health\_record\_type\]').equals(\[aid, 'treatment'\]).reverse()` |

| \*\*`idx\_financial\_reports`\*\* | `\[farmer\_id+transaction\_type+date\]` | \*\*Financial Reporting\*\* | `where('\[farmer\_id+type\]').equals(\[uid, 'expense'\]).between(startDate, endDate)` |

### 4.2.2 Management & Analytical Indexes

| Index Name | Composite Key | Usage Scenario | Query Pattern |

| :--- | :--- | :--- | :--- |

| \*\*`idx\_animal\_list`\*\* | `\[animal\_id+status+production\_stage\]` | \*\*Animal Management List\*\* | Filter active milking cows without in-memory filtering. |

| \*\*`idx\_herd\_stats`\*\* | `\[farmer\_id+species+breed+status\]` | \*\*Herd Composition Analytics\*\* | Rapid aggregation of specific breeds (e.g., "Active Gir Cows"). |

| \*\*`idx\_breeding\_logic`\*\* | `\[heat\_date+animal\_id\]` | \*\*Cycle Prediction\*\* | Analyzing heat intervals for regularity checks. |

| \*\*`idx\_pregnancy\_track`\*\* | `\[ai\_date+pd\_test\_result\]` | \*\*PD Due Alerts\*\* | Identifying AIs greater than 90 days old with no PD result. |

| \*\*`idx\_vaccine\_schedule`\*\*| `\[vaccination\_date+next\_due\_date+farmer\_id\]` | \*\*Compliance Tracking\*\* | Range queries for upcoming vaccinations in the next 30 days. |

### 4.2.3 Caching Infrastructure Indexes (New in V11.4)

| Index Name | Composite Key | Usage Scenario |

| :--- | :--- | :--- |

| \*\*`idx\_cache\_lookup`\*\* | `\[farmer\_id+query\_key\]` | \*\*Cache Hit/Miss Check\*\* (Unique Constraint). |

| \*\*`idx\_cache\_expiry`\*\* | `\[farmer\_id+expires\_at\]` | \*\*Garbage Collection\*\* (Finding expired entries efficiently). |

---

## 4.3 Client-Side Search Architecture (MiniSearch)

Standard IndexedDB indexes cannot efficiently handle partial string matching (`LIKE %query%`) or cross-script searching. We implement \*\*MiniSearch\*\*, an in-memory full-text search engine, to bridge this gap.

### 4.3.1 Index Construction

\* \*\*Library:\*\* `MiniSearch` (v6.0+, \~6KB gzipped).

\* \*\*Storage:\*\* The serialized search index JSON blob is persisted in the `search\_index` IndexedDB table to prevent rebuilding on every app launch.

\* \*\*Memory Footprint:\*\* Approximately 50KB per 100 animals.

### 4.3.2 Tokenization & Transliteration Pipeline

To support the linguistic reality of rural Gujarat, the search index employs a custom tokenizer that processes inputs through three stages:

1. \*\*Normalization:\*\* Converts text to lowercase, strips special characters (except hyphens in tag numbers).

2. \*\*Segmentation:\*\* Splits text on spaces, hyphens, and underscores.

3. \*\*Transliteration (The "Phonetic Bridge"):\*\*

\* Using the `transliteration` npm package (2KB), every term is converted into phonetic equivalents across supported scripts.

\* \*Input:\* "Ganga"

\* \*Indexed Tokens:\* `\["ganga", "ગંગા", "गंगा"\]`

\* \*Result:\* A user typing in English ("Gan") finds the record written in Gujarati ("ગંગા"), and vice versa.

### 4.3.3 Index Rebuild Triggers

To maintain consistency between the primary database and the search index:

\* \*\*Incremental Update:\*\* Triggered on `animal.create` or `animal.update` (adds/modifies single document).

\* \*\*Full Rebuild:\*\* Triggered on App Launch if `last\_index\_build` timestamp > 24 hours old.

\* \*\*Manual Trigger:\*\* Available via \*Settings > Advanced > Rebuild Search Index\*.

---

## 4.4 Query Result Caching Strategy (V11.4)

Complex aggregations (e.g., "Total Profit vs Loss Last 12 Months") are computationally expensive to run on every screen load. We utilize a dedicated `query\_cache` table in IndexedDB.

### 4.4.1 Cache Schema

\* \*\*`cache\_id`\*\*: PK.

\* \*\*`query\_key`\*\*: Hash of `query\_type + parameters` (e.g., `dashboard\_stats\_2025\_11`).

\* \*\*`result\_data`\*\*: The computed JSON object.

\* \*\*`expires\_at`\*\*: ISO Timestamp (TTL).

### 4.4.2 TTL (Time-To-Live) Configuration

| Data Type | TTL | Rationale |

| :--- | :--- | :--- |

| \*\*Dashboard Stats\*\* | 5 Minutes | High-frequency view; data changes slowly. |

| \*\*Alert Counts\*\* | 2 Minutes | Requires near-real-time accuracy for urgency. |

| \*\*Animal Lists\*\* | 10 Minutes | Expensive DOM rendering; list order rarely changes rapidly. |

| \*\*Financial Summaries\*\* | 1 Hour | Heavy calculation; financial data entry is periodic. |

| \*\*Search Results\*\* | 5 Minutes | Prevents re-running search logic during rapid navigation. |

### 4.4.3 Cache Invalidation Logic

A "Write-Through Invalidation" strategy is employed using the `cache\_invalidation\_rules` table:

\* \*\*Trigger:\*\* User adds a new Financial Transaction.

\* \*\*Action:\*\* System looks up rules for `collection: financial\_transactions`.

\* \*\*Result:\*\* Automatically deletes cache entries for keys starting with `financial\_summary\_\*` and `dashboard\_stats\_\*`.

---

## 4.5 Firestore Composite Indexes (Cloud Layer)

To support the syncing engine and potential server-side admin queries, specific composite indexes are deployed in `firestore.indexes.json`.

\* `collection: farmers` -> `fields: \[farmer\_id ASC, firebase\_synced ASC, updated\_at DESC\]`

\* \*Purpose:\* Efficiently identifying which records need to be pulled/pushed during delta syncs.

\* `collection: animals` -> `fields: \[district ASC, cooperative\_member ASC, status ASC\]`

\* \*Purpose:\* Future-proofing for regional analytics and cooperative-level reporting.

---

## 4.6 Auto-Archive Policy & Optimization

To prevent IndexedDB performance degradation over years of usage, an \*\*Auto-Archive\*\* strategy keeps the "Hot" dataset small.

### 4.6.1 Execution Logic

\* \*\*Schedule:\*\* Runs via client-side background task daily at \*\*02:00 AM\*\*.

\* \*\*Criteria:\*\* Any operational record (Milk, Heat, AI, Treatment) where `date < (current\_date - 2 years)`.

\* \*\*Action:\*\*

1. Records are serialized and moved to a separate `archived\_records` IndexedDB table (Cold Store).

2. Records are removed from the active queryable tables.

3. \*Note:\* Animal Master records are never auto-archived; only their transactional history is moved.

\* \*\*User Access:\*\* Archived data is excluded from standard dashboards but available via "View Historical Data" toggles in Reports.

---

## 4.7 Performance Budgets & Monitoring

The system enforces strict latency budgets to ensure usability on low-end devices.

### 4.7.1 Latency Targets

\* \*\*Local Single Read:\*\* < 50ms

\* \*\*Local List Read (50 items):\*\* < 200ms

\* \*\*Complex Filtered Query:\*\* < 500ms

\* \*\*Full Text Search:\*\* < 50ms

\* \*\*Query Cache Hit:\*\* < 20ms

### 4.7.2 Monitoring Triggers

The application logs performance anomalies to `audit\_log` if thresholds are breached:

1. \*\*Slow Query:\*\* Any local query exceeding \*\*500ms\*\*.

2. \*\*Storage Warning:\*\* IndexedDB usage exceeding \*\*800MB\*\*.

3. \*\*Cache Overflow:\*\* Query Cache size exceeding \*\*100MB\*\* (triggers LRU eviction).

4. \*\*Index Rebuild Lag:\*\* MiniSearch rebuild taking longer than \*\*500ms\*\*.

## Prompt:

Based on the \*\*Comprehensive Handoff Documents (V1.0 – V11.4.6)\*\*, specifically \*\*Section 13 of V11.2\*\*, \*\*Section 13 of V11.3\*\*, \*\*Section 13 of V11.4\*\*, and \*\*Section 14 of V11.4.6\*\*, here is the detailed technical specification for \*\*Section 5: Data Migration & Versioning Strategy\*\*.

# 5. Data Migration & Versioning Strategy

\*\*Technical Status:\*\* Production Ready (Schema v3.2.0)

\*\*Architecture:\*\* Client-Side Execution (IndexedDB)

\*\*Constraint:\*\* Zero Data Loss Guarantee with Rollback Capabilities

---

## 5.1 Schema Semantic Versioning System

To ensure long-term stability and smooth evolution of the local IndexedDB structure without relying on heavy server-side migrations, the application employs a strict Semantic Versioning (SemVer) strategy for the data schema.

### 5.1.1 Versioning Format: `SCHEMA\_MAJOR.MINOR.PATCH`

\* \*\*Format:\*\* `schema\_vX.Y.Z` (e.g., `schema\_v3.2.0`)

\* \*\*MAJOR (X):\*\* Incremented for \*\*Breaking Changes\*\*.

\* \*Triggers:\* Deletion of tables, renaming of critical columns, restructuring relationships that break backward compatibility, or changes requiring significant user downtime for processing.

\* \*User Impact:\* Blocking modal during update; requires mandatory migration.

\* \*\*MINOR (Y):\*\* Incremented for \*\*Additive/Transformative Changes\*\*.

\* \*Triggers:\* Adding new tables, adding new columns (with default values), creating new indexes, or splitting tables where data can be transformed safely in the background.

\* \*User Impact:\* Background processing or brief "Optimizing" progress bar.

\* \*\*PATCH (Z):\*\* Incremented for \*\*Non-Structural Changes\*\*.

\* \*Triggers:\* Constraint updates, default value adjustments, validation rule refinements, or documentation updates.

\* \*User Impact:\* Instant, invisible to the user.

### 5.1.2 Version Storage & Source of Truth

To prevent schema drift between the application code and the local database, version tags are stored in three synchronized locations:

1. \*\*Local Persistence:\*\* The `app\_metadata` table in IndexedDB stores the current local `schema\_version`.

2. \*\*Cloud Profile:\*\* The `farmers/{farmer\_id}` document in Firestore stores the `schema\_version` to track fleet-wide update status.

3. \*\*Application Logic:\*\* The Service Worker cache holds the target schema version required by the currently installed application bundle.

---

## 5.2 Migration File Architecture

Migrations are defined as atomic, reversible modules. The system scans for the difference between the \*Local Persistence\* version and the \*Application Logic\* version to build a migration chain.

### 5.2.1 Naming Convention

Files are named to ensure deterministic ordering:

`v\[FROM\_VERSION\]\_to\_v\[TO\_VERSION\]\_\[DESCRIPTION\].js`

\* \*Example:\* `v3.1.0\_to\_v3.2.0\_normalize\_milk\_records.js`

### 5.2.2 Migration Module Structure

Each migration module must export a strictly defined interface to ensure safety and testability:

1. \*\*Metadata:\*\* Contains version info, author, creation date, and estimated execution time per 1,000 records.

2. \*\*Up Function (Execute):\*\* The logic to transform data from the old state to the new state. Must be idempotent where possible.

3. \*\*Down Function (Rollback):\*\* The logic to reverse the changes if a failure occurs mid-migration or during post-migration validation.

4. \*\*Validation Function:\*\* A dedicated integrity check specific to this migration (e.g., verifying record counts match before and after a table split).

5. \*\*Dry Run Mode:\*\* A flag allowing the migration to run in memory or on a copy of the data to test viability without committing.

---

## 5.3 Migration Types & Execution Strategies

### 5.3.1 Type A: Additive (Minor)

\* \*\*Scenario:\*\* Adding `user\_recorded\_at` and `server\_normalized\_at` fields (V11.3).

\* \*\*Execution:\*\* Non-blocking background process.

\* \*\*Logic:\*\* Iterates through existing records to append new fields with default `null` or calculated values.

\* \*\*Risk:\*\* Zero. Existing code handles missing fields via defensive programming.

### 5.3.2 Type B: Transformative (Minor/Major)

\* \*\*Scenario:\*\* Splitting `milk\_records` into `production\_records` and `financial\_transactions` (V11.4).

\* \*\*Execution:\*\* Blocking "Optimizing" modal.

\* \*\*Logic:\*\*

1. Create new destination tables.

2. Read source table.

3. Transform and distribute data to new tables (preserving UUIDs).

4. Verify integrity (Sum of new records == Source records).

5. Archive/Drop source table.

### 5.3.3 Type C: Field Removal (Minor)

\* \*\*Scenario:\*\* Removing computed fields (`days\_overdue`, `is\_overdue`) from the `alerts` table (V11.4).

\* \*\*Execution:\*\* Instant.

\* \*\*Logic:\*\* Schema definition update only. The database engine ignores the orphaned data until the next vacuum/compact operation, or a specific script removes the keys to save space.

### 5.3.4 Type D: Restructuring (Major)

\* \*\*Scenario:\*\* Future re-architecture of the Alert system.

\* \*\*Execution:\*\* Full-screen blocking modal with progress indicators.

\* \*\*Logic:\*\* Requires a complete database backup prior to execution. Involves complex logic, re-indexing, and potential data pruning.

---

## 5.4 Automatic Migration Workflow

The migration engine is triggered automatically upon app launch if a schema mismatch is detected.

1. \*\*Version Detection:\*\* Service Worker compares the running app version against `app\_metadata`. If `App > Local`, the migration flow initiates.

2. \*\*Pre-Migration Environment Checks:\*\*

\* \*\*Storage:\*\* Verifies device has sufficient free space (2x current DB size) to perform atomic operations.

\* \*\*Power:\*\* For Major migrations, checks if battery > 20% or charging.

3. \*\*User Notification (Blocking):\*\* Displays "Updating Database" modal. For Major updates, provides details ("Optimizing 5,000 records...") and prevents interaction.

4. \*\*Automatic Safety Backup (Critical):\*\*

\* Exports the entire IndexedDB state to a localized JSON file in the device's secure storage.

\* Filename: `dairy\_sathi\_backup\_pre\_v\[VERSION\]\_\[TIMESTAMP\].json`.

\* \*Constraint:\* This step is non-skippable for Major migrations.

5. \*\*Sequential Execution:\*\* Runs migration scripts in strict order (e.g., v3.0 -> v3.1 -> v3.2). Each step updates the temporary state.

6. \*\*Post-Migration Validation:\*\*

\* Runs the `Validation Function` for the specific migration.

\* Checks referential integrity (no orphaned foreign keys).

\* Verifies `MiniSearch` index integrity.

7. \*\*Metadata Update:\*\* Commits the new `schema\_version` to `app\_metadata`.

8. \*\*Cloud Sync Trigger:\*\* Marks migrated records with `migration\_pending\_sync: true` to ensure the cloud schema matches the local schema (background priority).

9. \*\*Cleanup:\*\* Removes temporary structures and logs completion.

---

## 5.5 Rollback Capability & Safety Nets

To prevent data corruption during failed updates, the system includes an automated circuit breaker.

### 5.5.1 Automatic Rollback Triggers

\* \*\*Script Failure:\*\* Uncaught exception during the `Up Function`.

\* \*\*Validation Failure:\*\* Post-migration integrity check fails (e.g., record count mismatch).

\* \*\*Timeout:\*\* Migration takes longer than 5 minutes (indicating a hang).

### 5.5.2 Rollback Logic

1. \*\*Halt:\*\* Stop execution immediately.

2. \*\*Reverse:\*\* Execute `Down Function` for any partially applied steps in reverse order.

3. \*\*Restore:\*\* If `Down Function` fails or data is suspect, wipe the database and restore from the \*\*Automatic Safety Backup\*\* created in Step 4.

4. \*\*Preservation:\*\* Specifically safeguards the `deletion\_metadata` and `search\_index` tables to prevent soft-delete/search state loss.

5. \*\*Notification:\*\* Inform user: "Update failed. Data restored to previous version. Please contact support."

6. \*\*Lock:\*\* Prevent further migration attempts until a hotfix is deployed.

---

## 5.6 Compatibility Matrix

The system enforces strict rules regarding which app versions can access which data schemas to prevent corruption.

| App Version | Schema Version | Compatibility Status | Action |

| :--- | :--- | :--- | :--- |

| \*\*V11.0\*\* | schema\_v2.x.x | \*\*Incompatible\*\* | Force Update Required |

| \*\*V11.1\*\* | schema\_v3.0.0 | \*\*Compatible\*\* | Standard Operation |

| \*\*V11.2\*\* | schema\_v3.0.x | \*\*Compatible\*\* | Standard Operation |

| \*\*V11.3\*\* | schema\_v3.1.x | \*\*Compatible\*\* | Standard Operation |

| \*\*V11.4\*\* | schema\_v3.2.0 | \*\*Current\*\* | Standard Operation |

| \*\*V12.0\*\* | schema\_v4.0.0+ | \*\*Pending\*\* | Migration Required |

\* \*\*Forward Compatibility:\*\* Newer app versions contain logic to read older schemas temporarily or trigger immediate migration.

\* \*\*Backward Compatibility:\*\* Older app versions detect newer schemas and display a "Update Required" blocking message to prevent corrupting the new data structure.

---

## 5.7 Testing Protocol for Migrations

Migrations are treated as high-risk code and undergo rigorous verification.

1. \*\*Unit Testing:\*\* `Up` and `Down` functions tested in isolation against mock data.

2. \*\*Integration Testing:\*\* Full migration chain tested against snapshots of real-world databases (anonymized) representing various states (V1.0 data, V2.0 data, etc.).

3. \*\*Volume Testing:\*\* Verified against datasets of 1,000, 5,000, and 10,000 records to ensure execution falls within the 5-second target for Minor updates and 30-second target for Major updates.

4. \*\*Edge Case Testing:\*\*

\* Empty database.

\* Database with corrupted/partial records.

\* Network loss simulation mid-migration.

\* Battery die simulation (rollback test).

---

## 5.8 Emergency Procedures

Protocols for handling migration failures in production.

\* \*\*Scenario A: Infinite Loop/Hang:\*\* Detected by watchdog timer. Triggers auto-rollback and disables migration flag.

\* \*\*Scenario B: Data Corruption:\*\* Detected by validation checksums. Triggers restoration from Pre-Migration Backup.

\* \*\*Scenario C: Widespread Failure:\*\* Admin usage of Remote Config (Firebase) to halt migration triggers globally.

\* \*\*Scenario D: Network Loss Mid-Migration:\*\* Migration state is paused and saved. Resume capability is activated upon app restart; if resume fails, rollback is triggered.

---

## 5.9 Migration Monitoring (Admin)

Admins have visibility into migration health via the Firebase Console (aggregated from client logs).

\* \*\*Success Rate:\*\* Target > 99%.

\* \*\*Average Duration:\*\* Monitoring for performance regression.

\* \*\*Rollback Count:\*\* Identifying problematic device models or data states.

\* \*\*Schema Distribution:\*\* Tracking fleet updates (e.g., 80% on v3.2.0, 20% on v3.1.0).

## Prompt:

# 6. Backup & Restore System (4-Layer Strategy)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Architecture:\*\* Hybrid Local-First/Cloud Redundancy

\*\*Objective:\*\* Guarantee Zero Data Loss through a multi-tiered redundancy model independent of internet connectivity.

---

## 6.1 System Architecture Overview

The application employs a \*\*"Defense in Depth"\*\* strategy for data preservation, utilizing four distinct layers of redundancy to protect against device failure, accidental deletion, corruption, and loss of connectivity. This system operates independently of the operational `IndexedDB` (active workspace), treating backups as immutable snapshots stored in separate physical or logical locations.

| Layer | Type | Storage Location | Trigger Mechanism | Retention Policy | Purpose |

| :--- | :--- | :--- | :--- | :--- | :--- |

| \*\*Layer 1\*\* | \*\*Firebase Sync\*\* | Cloud (Firestore) | Real-time / Background Sync | Indefinite (Active Account) | Operational sync & multi-device access. |

| \*\*Layer 2\*\* | \*\*Auto-Local\*\* | Device Storage | Scheduled (Daily 2:00 AM) | Rolling 30 Days | Silent protection against device crashes or bugs. |

| \*\*Layer 3\*\* | \*\*Manual/Pre-Action\*\* | Device Storage | User Action / Event Trigger | User Managed / 7 Days | Safety net before destructive actions (Delete/Update). |

| \*\*Layer 4\*\* | \*\*Google Drive\*\* | Cloud (User Drive) | Manual / Scheduled | User Managed | Offsite disaster recovery & data portability. |

---

## 6.2 Layer 1: Automatic Firebase Sync (Operational)

This layer functions as the primary "live" backup, ensuring that the local state is mirrored to the cloud whenever connectivity permits.

### 6.2.1 Synchronization Logic

\* \*\*Mechanism:\*\* Service Worker background sync using the `sync\_queue` in IndexedDB.

\* \*\*Trigger:\*\* Immediate upon data modification (if online), or upon connection restoration (`online` event listener).

\* \*\*Data Scope:\*\* Incremental updates (Delta Sync). Only modified records are transmitted.

\* \*\*Conflict Resolution:\*\* Device-Aware Last-Write-Wins (LWW) as detailed in \*Section 6 (Offline Sync & Conflict Resolution)\*.

\* \*\*Security:\*\* Data is encrypted in transit (HTTPS/TLS 1.3) and at rest (Google Cloud-managed AES-256).

---

## 6.3 Layer 2: Automatic Local Backup (Persistence)

This layer provides a "set-and-forget" safety net stored directly on the user's device, ensuring recovery capability even without internet access.

### 6.3.1 Storage Configuration

\* \*\*Directory Path:\*\* `/storage/emulated/0/DairySathi/Backups/` (Android Internal Storage).

\* \*\*Accessibility:\*\* Files are accessible via standard File Manager apps, allowing users to copy/move files externally (SD Card, PC) manually.

\* \*\*File Naming Convention:\*\* `Auto\_DairySathi\_Backup\_\[YYYYMMDD\]\_\[HHMMSS\].json` (or `.db` if compressed).

### 6.3.2 Scheduling & Execution

\* \*\*Default Schedule:\*\* Daily at \*\*02:00 AM\*\* (Local Time).

\* \*\*Rationale:\*\* Targeted for low-usage periods when the device is likely charging.

\* \*\*Execution:\*\* Handled by a background worker process.

\* \*\*Configuration:\*\* Users can adjust frequency via \*Settings > Backup & Restore\* (Daily, Weekly, Monthly, Disabled).

### 6.3.3 Rolling Retention Policy

To prevent storage bloat, the system enforces a strict retention policy for automatic files:

\* \*\*Limit:\*\* Default of \*\*30 files\*\* (approx. 1 month history).

\* \*\*Eviction:\*\* FIFO (First-In, First-Out). When the 31st backup is created, the oldest file in the directory with the `Auto\_` prefix is permanently deleted.

\* \*\*Storage Impact:\*\* Estimated 1-5MB per file; max storage usage \~150MB.

---

## 6.4 Layer 3: Manual & Pre-Action Local Backup (Safety)

This layer acts as an immediate safety buffer triggered by specific user intents or high-risk system events.

### 6.4.1 User-Initiated Manual Backup

\* \*\*Trigger:\*\* User taps "Create Backup Now" in \*Settings\*.

\* \*\*Naming Convention:\*\* `Manual\_DairySathi\_Backup\_\[YYYYMMDD\]\_\[HHMMSS\].json`.

\* \*\*Retention:\*\* Exempt from the automatic rolling deletion policy. Users must manually delete these files.

\* \*\*Export Options:\*\* Immediate share prompt (WhatsApp, Email, Bluetooth) upon completion.

### 6.4.2 Pre-Action Safety Backups (Mandatory)

The system automatically triggers a temporary backup \*before\* executing destructive or irreversible operations. This feature cannot be disabled.

\* \*\*Triggers:\*\*

1. \*\*Permanent Deletion:\*\* Before hard-deleting an animal or bulk records.

2. \*\*Data Import/Restore:\*\* Before overwriting current data with a restore file.

3. \*\*Major App Update:\*\* Before applying a schema migration (e.g., v3.0 to v4.0).

4. \*\*Factory Reset:\*\* Before executing a "Delete All Data" command.

\* \*\*Naming Convention:\*\* `PreAction\_\[EventType\]\_\[YYYYMMDD\]\_\[HHMMSS\].json`.

\* \*\*Retention:\*\* Short-term (7 days auto-purge) to conserve space while offering an "Undo" window.

---

## 6.5 Layer 4: Google Drive Integration (Offsite)

This layer provides user-controlled cloud redundancy using the farmer's own storage quota, ensuring data sovereignty and portability.

### 6.5.1 Authentication & Scope

\* \*\*Protocol:\*\* OAuth 2.0.

\* \*\*Scope:\*\* `drive.file` (Restricted). The application can \*only\* view and manage files it created within the dedicated folder. It has no access to the user's personal documents.

\* \*\*Folder Structure:\*\* Automatically creates a root folder named `Dairy Sathi Backups`.

### 6.5.2 Backup Logic

\* \*\*Trigger:\*\* Manual button tap or User-Configured Schedule (Daily/Weekly) if WiFi is available.

\* \*\*Content:\*\* Identical full-state snapshot as Local Backups.

\* \*\*Management:\*\*

\* In-app browser to view, restore, or delete Drive backups.

\* Metadata display: File size, Record count (Animals/Events), Creation date.

---

## 6.6 Restore Workflows & Logic

The restoration process is designed to prevent accidental data corruption, particularly when restoring older backups to a newer app version.

### 6.6.1 Pre-Restore Validation

Before any data is written, the system performs a three-step validation on the selected file:

1. \*\*Integrity Check:\*\* Validates JSON structure and checksums to ensure the file is not truncated or corrupted.

2. \*\*Schema Version Check:\*\* Reads the `schema\_version` metadata from the backup file.

\* \*Match:\* Proceeds to restore options.

\* \*Older Version:\* Triggers \*\*Pre-Restore Migration\*\* (running migration scripts on the backup file in memory before restoring).

\* \*Newer Version:\* Blocks restore with a "App Update Required" error.

3. \*\*Safety Backup:\*\* A `PreAction` local backup of the \*current\* live data is forced before the restore begins.

### 6.6.2 Restore Modes

The user is presented with two distinct restore strategies:

\* \*\*Mode A: Replace All (Destructive)\*\*

\* \*\*Action:\*\* Wipes the current `IndexedDB` completely and repopulates it with the backup data.

\* \*\*Use Case:\*\* Device migration, factory reset recovery, corrupted database repair.

\* \*\*Warning:\*\* Explicit confirmation required ("Current data will be lost").

\* \*\*Mode B: Merge (Additive)\*\*

\* \*\*Action:\*\* Iterates through backup records and inserts them into the current database.

\* \*\*Conflict Strategy:\*\*

\* \*New Records:\* Inserted.

\* \*Existing Records (ID Match):\* Last-Write-Wins based on `updated\_at` timestamp.

\* \*\*Use Case:\*\* Recovering accidentally deleted records without losing recent work.

---

## 6.7 Security, Encryption & Privacy

### 6.7.1 Local Encryption

\* \*\*Standard:\*\* Backups stored in the public file system (Layer 2/3) are stored as \*\*Encrypted JSON\*\* (AES-256) if the user has enabled "Password Protect Backups" in Settings.

\* \*\*Default:\*\* Without password protection, files rely on the device's OS-level encryption (Android Full Disk Encryption).

### 6.7.2 Export Sanitization (Privacy)

When exporting data for sharing (e.g., with a Vet), users can toggle \*\*"Sanitize Data"\*\*:

\* \*\*Removes:\*\* Financial transaction amounts, personal notes, phone numbers.

\* \*\*Retains:\*\* Animal IDs, biological history, health records.

---

## 6.8 Backup Content Scope

A "Full Backup" file (JSON/DB) is a comprehensive snapshot containing:

1. \*\*Core Entities:\*\* All Animal records (Active & Archived/Sold/Deceased).

2. \*\*Operational Data:\*\* Breeding, Health, Production, and Activity logs.

3. \*\*Financials:\*\* All transactions and linked receipt references (URLs).

4. \*\*Configuration:\*\* User Preferences, Custom Settings, and Learning data (e.g., frequent search terms).

5. \*\*Metadata:\*\* Schema Version, App Version, Export Timestamp, Device ID source.

\*Note: Large media files (photos) are NOT embedded in the JSON backup to maintain manageable file sizes. They are referenced via Firebase Storage URLs. Local restoration relies on re-downloading images from the cloud or local cache.\*

---

## 6.9 Version Compatibility Matrix

| Backup Schema Ver. | App Schema Ver. | Action |

| :--- | :--- | :--- |

| \*\*v3.0\*\* | \*\*v3.0\*\* | \*\*Direct Restore\*\* (Compatible) |

| \*\*v3.0\*\* | \*\*v3.2\*\* | \*\*Migration Restore\*\* (App upgrades backup data in-memory before restoring) |

| \*\*v3.2\*\* | \*\*v3.0\*\* | \*\*Blocked\*\* (User must update App to restore this backup) |

## Prompt:

# 7. Offline-First Sync & Conflict Resolution

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Architectural Pattern:\*\* Local-First / Optimistic UI

\*\*Primary Constraint:\*\* Intermittent 2G/3G Connectivity & Single-User Multi-Device Consistency

---

## 7.1 Core Architectural Paradigm

The application operates on a \*\*"Local-First"\*\* philosophy. The local device database (`IndexedDB`) is treated as the primary source of truth for the user interface, ensuring zero-latency interactions regardless of network status. The cloud (`Firestore`) serves as a synchronization hub and backup repository, not the critical path for operational data flow.

### 7.1.1 Operational Guarantees

\* \*\*Zero-Latency Writes:\*\* All create/update/delete operations commit locally immediately (<100ms).

\* \*\*Optimistic UI:\*\* The interface reflects changes instantly, managing the "eventual consistency" state in the background.

\* \*\*Availability:\*\* 100% of application features (forms, search, reports, dashboards) function without a network connection.

\* \*\*Resilience:\*\* The synchronization queue persists across app restarts, device reboots, and application updates.

---

## 7.2 Local Persistence Layer

### 7.2.1 Primary Store: IndexedDB (via Dexie.js)

\* \*\*Role:\*\* Mirrors the Firestore schema completely on the client device.

\* \*\*Capacity:\*\* Up to 1GB (Browser dependent).

\* \*\*Security:\*\* OS-level encryption (Android Full Disk Encryption).

\* \*\*Schema Versioning:\*\* Managed via `app\_metadata` table to ensure local schema matches application logic versions.

### 7.2.2 The Sync Queue Table (`sync\_queue`)

A dedicated IndexedDB table acts as the persistent buffer for all outgoing changes.

| Field | Type | Description |

| :--- | :--- | :--- |

| `queue\_id` | `Auto-Increment` | Primary Key for local ordering (FIFO). |

| `operation\_type` | `Enum` | `CREATE`, `UPDATE`, `DELETE`, `BATCH\_WRITE`. |

| `collection` | `String` | Target Firestore collection (e.g., `animals`). |

| `document\_id` | `UUID` | The unique identifier of the record being modified. |

| `payload` | `JSON` | Complete data snapshot or field-level delta. |

| `priority` | `Enum` | `CRITICAL`, `HIGH`, `MEDIUM`, `LOW`. |

| `status` | `Enum` | `PENDING`, `SYNCING`, `FAILED`. |

| `timestamp` | `ISO 8601` | When the user performed the action. |

| `device\_id` | `String` | UUID of the device originating the change. |

| `retry\_count` | `Integer` | Number of failed upload attempts. |

---

## 7.3 Data Flow & Operations

### 7.3.1 The Write Path (Optimistic)

1. \*\*User Action:\*\* User submits a form (e.g., Record Vaccination).

2. \*\*Local Commit:\*\* Data is written to the relevant IndexedDB table (e.g., `vaccination\_records`).

3. \*\*Dual-Timestamp Generation:\*\*

\* `user\_recorded\_at`: Local device time (for UI/History).

\* `server\_normalized\_at`: Estimated UTC time (based on last known server offset).

4. \*\*Queue Injection:\*\* The operation is serialized and added to `sync\_queue`.

5. \*\*UI Update:\*\* The interface refreshes immediately using the local data.

6. \*\*Sync Trigger:\*\* If the `navigator.onLine` status is true, the Background Sync Manager is invoked.

### 7.3.2 The Read Path (Local-First)

1. \*\*Query:\*\* UI components query `IndexedDB` using compound indexes.

2. \*\*Render:\*\* Data is displayed instantly.

3. \*\*Background Refresh:\*\*

\* If online, the system queries Firestore for documents where `updated\_at > last\_sync\_timestamp`.

\* Incoming changes are merged into IndexedDB silently.

\* If the merge alters currently visible data, the UI triggers a re-render.

---

## 7.4 Synchronization Engine

### 7.4.1 Priority Queuing Strategy

The sync engine processes the queue based on business criticality rather than strict FIFO, ensuring vital data reaches the cloud first.

| Priority Tier | Data Types | Sync Behavior |

| :--- | :--- | :--- |

| \*\*Tier 1: Critical\*\* | Status Changes (Sold/Deceased), Financials, Severity Updates. | Immediate sync attempt; never batched. |

| \*\*Tier 2: High\*\* | Health Records, Breeding Outcomes (AI/PD), Alert Dismissals. | Sync within 5 mins; small batches (5-10). |

| \*\*Tier 3: Medium\*\* | Activity Logs, Milk Production, Photos (Compressed). | Sync within 15 mins; batches of 20. |

| \*\*Tier 4: Low\*\* | Notes, Preference Changes, Non-critical edits. | Sync when idle; large batches (50+). |

### 7.4.2 Atomic Batching

To maintain referential integrity, related records are "pinned" together during sync.

\* \*\*Scenario:\*\* Adding a Calf (creates `animals` record + `calving\_record` + `activity\_log`).

\* \*\*Mechanism:\*\* These items are flagged with a shared `batch\_id`. The sync engine sends them in a single Firestore Write Batch. If any part fails, the entire batch rolls back in the cloud (but remains pending locally).

---

## 7.5 Conflict Resolution System (Device-Aware LWW)

In a single-user, multi-device environment (e.g., Farmer uses phone in field, tablet at home), strict "Last-Write-Wins" can cause data loss. The system implements \*\*Field-Level Device-Aware Resolution\*\*.

### 7.5.1 Conflict Detection Logic

A conflict is detected during sync if:

`Local.updated\_at < Remote.updated\_at` AND `Local.device\_id != Remote.device\_last\_modified`.

### 7.5.2 Resolution Strategy by Field Type

1. \*\*Critical Fields (Manual Review Required):\*\*

\* \*Fields:\* `status` (Active vs Sold), `amount` (Financials), `pd\_result` (Pregnant vs Open).

\* \*Action:\* Sync is paused for this record. The item is moved to the \*\*Manual Review Queue\*\*.

\* \*UI:\* User sees a "Sync Conflict" dashboard alert.

2. \*\*Mergeable Fields (Auto-Resolution):\*\*

\* \*Fields:\* `notes`, `symptoms`, `tags`.

\* \*Action:\* Both values are preserved.

\* \*Result:\* "Cow not eating (Phone 10:00 AM) / Fever observed (Tablet 2:00 PM)".

3. \*\*Last-Write-Wins (LWW) Fields:\*\*

\* \*Fields:\* `weight`, `color\_markings`, `photo\_url`.

\* \*Action:\* The record with the latest `server\_normalized\_at` timestamp prevails.

### 7.5.3 Manual Review Queue UI

Located in \*Settings > Data Health\*, this interface allows the user to arbitrate conflicts.

\* \*\*Visual Diff:\*\* Displays "Your Change (Phone)" vs "Cloud Version (Tablet)" side-by-side.

\* \*\*Actions:\*\*

\* \*\*Keep Mine:\*\* Overwrites cloud with local data.

\* \*\*Keep Theirs:\*\* Discards local change, updates IndexedDB from cloud.

\* \*\*Merge:\*\* Opens a form pre-filled with combined data for manual editing.

---

## 7.6 Adaptive Sync Intervals

To conserve battery and data in rural environments, the sync interval adjusts dynamically based on device state.

\* \*\*Foreground (App Open):\*\* Syncs every \*\*5 minutes\*\* or immediately upon write.

\* \*\*Background (App Minimized):\*\* Syncs every \*\*1 hour\*\* using the Background Sync API.

\* \*\*Low Battery / Data Saver:\*\*

\* If battery < 20% or Data Saver is ON: Background sync is suspended.

\* Sync only occurs when the user manually pulls-to-refresh or adds critical data.

\* \*\*Poor Network:\*\* If latency > 2000ms, the system switches to "Conservative Mode" (syncs text only, defers images).

---

## 7.7 Error Handling & Retry Logic

### 7.7.1 Exponential Backoff Strategy

When a sync attempt fails (e.g., network timeout, server 503), the system retries with increasing delays:

1. \*\*Attempt 1:\*\* 5 seconds.

2. \*\*Attempt 2:\*\* 15 seconds.

3. \*\*Attempt 3:\*\* 45 seconds.

4. \*\*Attempt 4:\*\* 1 hour.

5. \*\*Attempt 5:\*\* 7 hours.

### 7.7.2 Terminal Failure Handling

If Attempt 5 fails:

\* The item is flagged as `FAILED`.

\* A user notification is generated: "Unable to sync \[Record Type\]. Tap to review."

\* The item stays in the queue until manually retried or deleted by the user.

---

## 7.8 Feature-Specific Offline Fallbacks

### 7.8.1 AI & Intelligence

\* \*\*Online:\*\* Full Gemini API access for diagnosis and complex queries.

\* \*\*Offline:\*\*

\* \*\*Search:\*\* Uses MiniSearch (local index) instead of vector search.

\* \*\*Health:\*\* Falls back to a deterministic "Decision Tree" symptom checker (JS-based).

\* \*\*Names:\*\* Suggests from a locally cached bank of 100 culturally appropriate names.

### 7.8.2 Image Handling

\* \*\*Capture:\*\* Photos are saved to IndexedDB as Blobs immediately.

\* \*\*Compression:\*\* Client-side compression (to \~150KB) happens before queuing.

\* \*\*Sync:\*\* Images are uploaded to Firebase Storage separately. The record in Firestore is updated with the `downloadURL` only after successful upload.

---

## 7.9 Lifecycle & Connectivity Management

\* \*\*App Updates:\*\* The `sync\_queue` is stored in IndexedDB, which is decoupled from the Service Worker cache. This ensures pending data persists even if the PWA updates to a new version.

\* \*\*Clock Drift:\*\* The system calculates `server\_time\_offset` on every successful handshake. If the device clock drifts > 1 hour from server time, a warning prompts the user to correct their device settings to ensure chronological integrity.

## Prompt:

Don't write any code, code snippet or code example in this chat.

## Prompt:

# 8. Data Integrity & Background Audits

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Architecture:\*\* Client-Side Validation & Asynchronous Verification

\*\*Objective:\*\* Maintain eventual consistency and logical accuracy in a distributed, offline-first environment where race conditions and user errors are inevitable.

---

## 8.1 Validation Architecture (The 4-Layer Defense)

The system employs a "Defense in Depth" strategy, applying validation logic at four distinct stages of the data lifecycle to ensure that invalid data is caught as early as possible while allowing for the necessary flexibility of field operations.

### 8.1.1 Layer 1: Client-Side Immediate (UI Level)

\* \*\*Trigger:\*\* User interaction events (`onBlur`, `onChange`, `onSubmit`).

\* \*\*Scope:\*\* Syntax, type safety, and required fields.

\* \*\*Mechanism:\*\* React Hook Form schema validation using \*\*Zod\*\*.

\* \*\*UX Pattern:\*\*

\* Real-time inline feedback (Red text below field).

\* Submit button disabled until Layer 1 passes.

\* Input masking (e.g., preventing non-numeric input in cost fields).

### 8.1.2 Layer 2: Pre-Save Cross-Record (Business Logic)

\* \*\*Trigger:\*\* Immediately upon form submission, before writing to `IndexedDB`.

\* \*\*Scope:\*\* Contextual business rules involving historical data (e.g., "Is this animal already pregnant?").

\* \*\*Mechanism:\*\* Querying local `IndexedDB` to check against existing records.

\* \*\*Time Basis:\*\* Validations use `server\_normalized\_at` timestamps to ensure chronological integrity regardless of device clock drift.

\* \*\*UX Pattern:\*\* Blocking modals, confirmation dialogs, or "Reason for Override" prompts.

### 8.1.3 Layer 3: Post-Save Integrity (Consistency)

\* \*\*Trigger:\*\* Immediately after a successful write to `IndexedDB`.

\* \*\*Scope:\*\* Maintaining denormalized data and aggregate fields.

\* \*\*Mechanism:\*\* Atomic batch writes to update related records.

\* \*\*Actions:\*\*

\* Updating `animals` table summary fields (`last\_calving\_date`, `total\_milk`).

\* Updating `production\_status` flags.

\* Generating `activity\_log` entries.

### 8.1.4 Layer 4: Background Nightly Audits (Deep Clean)

\* \*\*Trigger:\*\* Scheduled background task (Service Worker) running daily at \*\*02:00 AM\*\* local time.

\* \*\*Scope:\*\* Global dataset analysis to detect silent corruptions, sync anomalies, or logic rot that occurred due to merge conflicts.

\* \*\*Mechanism:\*\* Comprehensive scan of all tables against defined heuristic models.

---

## 8.2 Business Rule Validation Categories

To manage the complexity of biological rules versus operational reality, validation failures are classified into six categories (A-F), each with a distinct handling protocol.

### 8.2.1 Category A: Biological Impossibilities (Hard Block)

Rules based on immutable biological facts. These cannot be overridden.

\* \*\*Examples:\*\*

\* Recording "Calving" for a Male animal.

\* Recording "Insemination" for an animal < 15 months old.

\* Recording activity for an animal marked "Deceased".

\* \*\*System Action:\*\* `THROW\_ERROR`.

\* \*\*User Resolution:\*\* Must correct the data entry.

### 8.2.2 Category B: Date Logic Errors (Warning + Override)

Temporal paradoxes that usually indicate typos but may be valid during historical data backfilling.

\* \*\*Examples:\*\*

\* Event Date < Date of Birth.

\* Event Date > Current Date (Future).

\* \*\*System Action:\*\* `SHOW\_WARNING`.

\* \*\*User Resolution:\*\* Can proceed by providing a \*\*Mandatory Reason\*\* (e.g., "Correcting clerical error"). The record is saved with `has\_date\_override: true`.

### 8.2.3 Category C: Status Conflicts (Auto-Correct + Warning)

Actions that contradict the animal's current system status.

\* \*\*Examples:\*\*

\* Recording "Insemination" for an animal already marked "Pregnant".

\* Recording "Milk" for an animal marked "Dry".

\* \*\*System Action:\*\* `PROMPT\_AUTO\_CORRECT`.

\* \*\*User Resolution:\*\*

\* \*\*Option 1:\*\* "Update Status & Save" (System changes Pregnant -> Open, then saves AI).

\* \*\*Option 2:\*\* "Keep Current Status" (Requires explanation).

### 8.2.4 Category D: Missing Prerequisites (Smart Prompt)

Records that logically require a preceding event which is absent.

\* \*\*Examples:\*\*

\* "Calving" recorded without a prior "Insemination" or "Pregnancy" record.

\* "PD Test" recorded without a preceding "AI".

\* \*\*System Action:\*\* `SMART\_PROMPT`.

\* \*\*User Resolution:\*\*

\* \*\*Create Placeholder:\*\* Opens a minimal form to create the missing parent record.

\* \*\*Skip:\*\* Saves as "Orphaned Record" (Flagged for audit).

### 8.2.5 Category E: Duplicate Prevention (Hard Block + Smart Check)

\* \*\*Exact Match (Hard Block):\*\* Same `animal\_id`, `record\_type`, `date`, and `subtype`. Rejected automatically.

\* \*\*Fuzzy Match (Soft Warning):\*\*

\* Vaccination with same vaccine within 7 days.

\* Deworming with same medicine within 3 days.

\* Heat record on the same date.

\* \*\*System Action:\*\* `SHOW\_DUPLICATE\_WARNING`.

\* \*\*User Resolution:\*\* Confirm intent to add duplicate or edit existing.

### 8.2.6 Category F: Retroactive Changes (Cascade + Manual Fix)

Editing a past record that affects the validity of subsequent records.

\* \*\*Example:\*\* Changing a Calving Date shifts the calf's Date of Birth, which might make a subsequent Dehorning record invalid (too young).

\* \*\*System Action:\*\* `CASCADE\_UPDATE\_DIALOG`.

\* \*\*User Resolution:\*\*

\* \*\*Auto-Fix:\*\* System attempts to shift dependent dates.

\* \*\*Flag Conflicts:\*\* Saves change but flags dependent records for manual review.

---

## 8.3 Background Integrity Audits (Nightly Scan)

The system performs 8 specific scan modules every night to ensure data health. Results are logged to the `data\_integrity\_log` table and aggregated into a "Data Health Score".

### 8.3.1 Scan Module 1: Orphaned Records

\* \*\*Logic:\*\* Checks for foreign keys pointing to non-existent records.

\* \*\*Target:\*\* `calving\_records` without `ai\_id`; `financial\_transactions` linked to missing `production\_records`.

\* \*\*Fix:\*\* Prompts user to create missing parent or unlink.

### 8.3.2 Scan Module 2: Date Conflicts

\* \*\*Logic:\*\* Re-validates chronological sequences using `server\_normalized\_at`.

\* \*\*Target:\*\* Ensures `Birth < Heat < AI < PD < Calving`.

\* \*\*Fix:\*\* Flags impossible sequences for manual date adjustment.

### 8.3.3 Scan Module 3: Status Inconsistencies

\* \*\*Logic:\*\* Compares `animals.status` against the latest event in `activity\_log`.

\* \*\*Target:\*\* Animals marked "Active" with no activity > 365 days; Animals marked "Milking" with no milk records > 30 days.

\* \*\*Fix:\*\* Suggests status change (e.g., "Mark as Sold?").

### 8.3.4 Scan Module 4: Missing Expected Records

\* \*\*Logic:\*\* Identifies process gaps based on time elapsed.

\* \*\*Target:\*\*

\* AI without PD result > 85 days.

\* Pregnancy without Calving > 310 days (Cows) / 350 days (Buffalo).

\* \*\*Fix:\*\* Generates high-priority alerts.

### 8.3.5 Scan Module 5: Data Quality Issues

\* \*\*Logic:\*\* Detects statistical anomalies and duplicate identifiers.

\* \*\*Target:\*\* Duplicate Tag Numbers; Birth Weights < 10kg or > 60kg; Negative financial amounts.

\* \*\*Fix:\*\* Flags for review.

### 8.3.6 Scan Module 6: Incomplete Records

\* \*\*Logic:\*\* Identifies "Quick Entry" records missing optional but recommended fields.

\* \*\*Target:\*\* Vaccinations without Cost; Calvings without Birth Weight.

\* \*\*Fix:\*\* Populates the "Incomplete Records" dashboard widget.

### 8.3.7 Scan Module 7: Soft Delete Orphans

\* \*\*Logic:\*\* Recursively checks `deletion\_metadata` to ensure deleted parents (Animals) have no active children (Events).

\* \*\*Target:\*\* Active `vaccination\_records` linked to a deleted `animal\_id`.

\* \*\*Fix:\*\* Auto-archives or soft-deletes the orphaned children.

### 8.3.8 Scan Module 8: Animal Summary Staleness

\* \*\*Logic:\*\* Re-aggregates transactional data and compares it to the cached summary fields on the `animals` table.

\* \*\*Target:\*\* `total\_milk` vs. sum of `production\_records`; `last\_calving\_date` vs. max `calving\_date`.

\* \*\*Fix:\*\* One-tap "Recalculate Summaries" button.

---

## 8.4 Special Handling & Exceptions

### 8.4.1 Purchased Animal Grace Period

\* \*\*Logic:\*\* For animals with `how\_acquired = 'Purchased'`, validation rules B (Date Logic) and D (Prerequisites) are relaxed for \*\*7 days\*\* after entry.

\* \*\*Purpose:\*\* Allows farmers to backfill historical data (e.g., "Calved 2 years ago") without triggering errors about missing AI records or dates before farm entry.

### 8.4.2 Grandfathered Records System

\* \*\*Logic:\*\* Records imported during migration or added during the grace period that fail strict validation are flagged `is\_grandfathered = true`.

\* \*\*Behavior:\*\* These records do not block workflow but are visually distinguished (e.g., "Needs Review" badge). They are excluded from strict analytics until verified.

### 8.4.3 Conflict Resolution Integration

\* \*\*Logic:\*\* If a background audit finds a record modified by two devices with conflicting values (detected via `device\_last\_modified` and `server\_normalized\_at`), it flags the record for the \*\*Manual Review Queue\*\*.

---

## 8.5 Data Integrity Log Schema (`data\_integrity\_log`)

| Field | Type | Description |

| :--- | :--- | :--- |

| `log\_id` | `UUID` | Primary Key. |

| `farmer\_id` | `String` | Foreign Key. |

| `issue\_type` | `Enum` | `ORPHAN`, `DATE\_CONFLICT`, `STATUS\_MISMATCH`, `QUALITY`, `STALE\_SUMMARY`. |

| `record\_id` | `String` | ID of the problematic record. |

| `table\_name` | `String` | Table containing the record. |

| `severity` | `Enum` | `LOW`, `MEDIUM`, `HIGH`. |

| `description` | `String` | Human-readable explanation (e.g., "Calving recorded before AI"). |

| `detected\_at` | `Timestamp` | When the audit found the issue. |

| `status` | `Enum` | `OPEN`, `FIXED`, `IGNORED`. |

| `auto\_fix\_available`| `Boolean` | True if the system can resolve it automatically. |

## Prompt:

# 9. Security & Access Control (Single-User Multi-Device)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Architectural Model:\*\* Single-Tenant / Multi-Device

\*\*Primary Constraint:\*\* Offline-First Data Availability vs. Device Security

---

## 9.1 Single-User, Multi-Device Access Model

### 9.1.1 Architectural Philosophy

The application eschews complex Role-Based Access Control (RBAC) in favor of a simplified, trust-based \*\*Single-User, Multi-Device\*\* model optimized for family-run farms in rural India.

\* \*\*Account Structure:\*\* One unique account per farm entity, authenticated via Phone, Email, or Google OAuth.

\* \*\*Device Entitlement:\*\* The same account credentials can be used simultaneously on an unlimited number of devices (e.g., Farmer's phone, Spouse's tablet, Desktop computer).

\* \*\*Permission Scope:\*\* All authenticated devices possess complete Read/Write access to the entire farm dataset. There is no distinction between "Admin" or "Viewer" roles.

\* \*\*Rationale:\*\* This removes barriers to entry for low-literacy users and reflects the reality of shared family ownership in Indian agriculture, while eliminating the administrative burden of managing multiple user accounts.

### 9.1.2 Usage Scenarios Handled

1. \*\*Concurrent Collaboration:\*\* Multiple family members recording different data points (e.g., Milking vs. Breeding) simultaneously on different devices.

2. \*\*Device Substitution:\*\* Seamless continuity if a primary device is lost or runs out of battery; the user simply logs into a secondary device to access the full state.

3. \*\*Field vs. Office:\*\* Mobile usage for data capture in the barn, synchronized with a Desktop/Tablet view for analysis in the home.

---

## 9.2 Device Management System

To secure the open access model, the system implements rigorous device tracking and management capabilities.

### 9.2.1 Automatic Registration

Upon the first successful login on any hardware endpoint, the system automatically registers the device in the `user\_devices` collection and local storage.

\* \*\*Device ID Generation:\*\* A cryptographically secure UUID v4 is generated and persisted in `localStorage`.

\* \*\*Metadata Capture:\*\* The system records the Browser User Agent, Platform (Android/iOS/Web), Screen Size Class, and initial Timestamp.

\* \*\*Naming Convention:\*\* Auto-assigned names (e.g., "Chrome on Android") are editable by the user (e.g., "Vijay's Phone").

### 9.2.2 Trusted Devices List (Settings UI)

Located under \*\*Settings > Security\*\*, this interface provides visibility and control over all access points.

\* \*\*Visual Interface:\*\* A card-based list showing all registered devices.

\* \*\*Status Indicators:\*\*

\* \*\*"This Device":\*\* Green badge identifying the current session.

\* \*\*Last Active:\*\* Relative timestamp (e.g., "Active 2 hours ago").

\* \*\*Location:\*\* City-level geolocation (if permission granted) to help identify unauthorized access.

### 9.2.3 Revocation & Emergency Controls

\* \*\*Individual Revocation:\*\* Users can tap "Revoke Access" on a specific device card. This invalidates the authentication token for that specific Device ID, forcing a logout on the next sync attempt.

\* \*\*Emergency Sign-Out:\*\* A "Sign Out All Other Devices" global action invalidates all tokens except the current session. This requires re-authentication (Password/OTP) to execute and is logged as a Critical Security Event.

---

## 9.3 Session Management

### 9.3.1 Persistence Policy

\* \*\*Indefinite Sessions:\*\* To support the offline-first requirement, sessions do not automatically time out during normal usage. A farmer may be offline for days; forcing a logout would render the local data inaccessible.

\* \*\*90-Day Inactivity Rule:\*\* As a security countermeasure for abandoned devices, the system enforces a re-authentication trigger if the app has not been opened or interacted with for 90 consecutive days.

### 9.3.2 Concurrent Session Handling

\* \*\*Synchronization:\*\* All active devices synchronize changes bidirectionally in real-time when online.

\* \*\*Isolation:\*\* Signing out on one device isolates that specific endpoint; it does not affect the session state of other trusted devices.

\* \*\*Conflict Indicators:\*\* If the system detects the same record is being edited on another device simultaneously, a yellow warning banner ("Editing active on \[Device Name\]") appears to prevent overwrite collisions.

---

## 9.4 Critical Action Protection (Graduated Security)

To prevent accidental data loss or malicious actions by unauthorized users who might access an unlocked device, the system enforces a three-tier protection strategy.

### 9.4.1 High-Risk Actions (Re-Authentication Required)

These actions require the user to prove their identity by re-entering their Password or verifying an OTP.

\* \*\*Scope:\*\* Permanently Deleting an Animal, Exporting Complete Dataset, Changing Recovery Phone Number, Revoking Device Access.

\* \*\*Workflow:\*\* User initiates action -> System challenges for credential -> Identity verified against Firebase Auth -> Action proceeds.

### 9.4.2 Medium-Risk Actions (Type-to-Confirm)

These actions require cognitive friction to ensure intent but do not require credentials.

\* \*\*Scope:\*\* Deleting individual records, Bulk status changes (e.g., marking animal as Sold).

\* \*\*Workflow:\*\* User initiates action -> Dialog prompts "Type \[TAG-NUMBER\] to confirm" -> User types exact text -> Action enabled.

### 9.4.3 Low-Risk Actions (Simple Confirmation)

\* \*\*Scope:\*\* Editing non-critical fields, discarding unsaved forms.

\* \*\*Workflow:\*\* Standard "Are you sure? \[Cancel\] \[Confirm\]" modal.

---

## 9.5 Data Encryption & Secure Storage

### 9.5.1 Data at Rest

\* \*\*Cloud (Firebase Firestore):\*\* All data is encrypted automatically using Google-managed AES-256 encryption.

\* \*\*Local (IndexedDB):\*\* Relies on the operating system's filesystem encryption. Security is dependent on the device's screen lock (PIN/Biometric).

\* \*\*Local (localStorage):\*\* Sensitive authentication tokens are encrypted using the Web Crypto API (AES-GCM 256-bit) with a key derived from the unique Device ID before storage.

\* \*\*Backup Files:\*\* Exported JSON/ZIP files offer optional AES-256 encryption with a user-defined password.

### 9.5.2 Data in Transit

\* \*\*Protocol:\*\* Strict HTTPS enforcement for all data transmission. HTTP requests are automatically redirected.

\* \*\*TLS Version:\*\* Minimum TLS 1.3 required for all connections to Firebase services.

### 9.5.3 Photo & Media Security

\* \*\*Access Control:\*\* Files in Firebase Storage are protected by Security Rules ensuring `request.auth.uid` matches the file owner.

\* \*\*URL Obfuscation:\*\* Signed URLs are generated with time-limited tokens, preventing permanent public access to private farm images.

---

## 9.6 Audit Logging System

A comprehensive, immutable log tracks all significant interactions to provide accountability within the shared-account model.

### 9.6.1 Logged Events

The `audit\_log` table captures:

1. \*\*Security Events:\*\* Login, Logout, Device Registration, Device Revocation, Password Changes.

2. \*\*Data Lifecycle:\*\* Record Creation, Modification, and Deletion (specifically noting the \*User\* and \*Device\* responsible).

3. \*\*High-Sensitivity Actions:\*\* Full Data Exports, Financial Transaction deletions.

4. \*\*AI Interactions:\*\* Health diagnostic queries (retained for 2 years for medical liability protection).

### 9.6.2 Log Entry Schema

Each entry includes:

\* \*\*Timestamp:\*\* Dual-timestamp (`user\_recorded\_at` and `server\_normalized\_at`) to resolve chronological order across timezones.

\* \*\*Actor:\*\* The `device\_id` and `device\_name` identifying the specific hardware used.

\* \*\*Action:\*\* Categorized Enum (e.g., `ANIMAL\_STATUS\_CHANGE`).

\* \*\*Delta:\*\* A JSON snapshot of the "Before" and "After" states for modified fields.

### 9.6.3 User Interface

\* \*\*Access:\*\* Settings > Security > Activity Log.

\* \*\*Capabilities:\*\* Users can filter logs by Date, Device, or Action Type to investigate discrepancies (e.g., "Who deleted the milk record from yesterday?").

---

## 9.7 Data Isolation (Multi-Tenant Security)

### 9.7.1 Server-Side Enforcement

Security is enforced at the database level using \*\*Firebase Security Rules\*\*, ensuring that client-side tampering cannot breach data isolation.

\* \*\*Rule Logic:\*\* Every Read/Write request is validated against the authenticated user's UID.

\* `allow read, write: if request.auth != null && request.auth.uid == resource.data.farmer\_id;`

\* \*\*Query Filtering:\*\* All database queries automatically append a `where('farmer\_id', '==', currentUserId)` clause. Rules reject any query that attempts to access data crossing tenant boundaries.

### 9.7.2 Shared Resource Protection

\* \*\*Public/Shared Collections:\*\* Resources like the Ethno-Veterinary Practices (EVP) Knowledge Base are governed by separate rules allowing universal Read access but restricting Write access strictly to Administrator accounts.

---

## 9.8 Backup Security

### 9.8.1 Local Backup Storage

\* \*\*Location:\*\* Backups are written to the application-specific private storage directory (`/storage/emulated/0/DairySathi/Backups/` on Android).

\* \*\*Access:\*\* Access to these files requires the device to be unlocked.

### 9.8.2 Cloud Backup Integration

\* \*\*Google Drive:\*\* Integration uses the restricted `drive.file` scope. The application can \*only\* access and modify files it created itself; it has absolutely no access to the user's personal documents or other Drive contents.

\* \*\*Token Management:\*\* OAuth tokens for Drive access are securely stored and refreshed automatically.

---

## 9.9 Account Recovery

### 9.9.1 Compromise Recovery Flow

If a user suspects account compromise:

1. \*\*Remote Lockout:\*\* Log in from any trusted device.

2. \*\*Global Sign-Out:\*\* Execute "Sign Out All Devices" to invalidate all other active sessions immediately.

3. \*\*Credential Reset:\*\* Change the authentication method (Password/Phone).

4. \*\*Audit:\*\* Review the Activity Log to identify and revert unauthorized changes.

### 9.9.2 Device Loss Protocol

If a device is lost or stolen:

1. \*\*Revocation:\*\* The user logs in via a secondary device or web browser.

2. \*\*Targeted Wipe:\*\* The user revokes access for the lost device ID.

3. \*\*Effect:\*\* The lost device is disconnected from the cloud. Local data on the lost device remains encrypted by the OS screen lock, preventing unauthorized extraction.

---

## 9.10 Privacy Compliance

### 9.10.1 Data Minimization & Transparency

\* \*\*Collection Policy:\*\* The system collects strictly operational farm data. No personal identifiers (government IDs, biometric data) are stored.

\* \*\*Location Data:\*\* Coarse location (City/District) is collected only if explicitly permitted for weather services; fine-grained GPS tracking is disabled.

### 9.10.2 User Rights

\* \*\*Right to Erasure:\*\* A "Delete Account" function allows users to permanently purge their data. This triggers a 30-day "soft delete" grace period before irrevocable removal from all servers.

\* \*\*Right to Portability:\*\* Users can export their entire dataset in machine-readable JSON or CSV formats at any time without restriction.

### 9.10.3 AI Data Privacy

\* \*\*Financial Anonymization:\*\* Financial data sent to the AI for analysis is stripped of personally identifiable information (PII) client-side.

\* \*\*Explicit Consent:\*\* Users must opt-in via a "Financial AI Consent" toggle. The interface includes a transparency view showing exactly what JSON payload is being sent to the AI service.

\* \*\*Retention:\*\* AI queries are transactional; the system does not allow the AI model to train on or retain user-specific farm data.

## Prompt:

# 10. Audit Logging System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Security & Data Integrity Infrastructure

\*\*Architectural Role:\*\* Accountability Layer for Single-User/Multi-Device Model

---

## 10.1 System Overview and Objectives

The Audit Logging System serves as the immutable "black box" recorder for the Dairy Sathi application. Given the application's unique \*\*Single-User, Multi-Device\*\* architecture—where multiple family members may access the same farm account simultaneously from different devices without individual user logins—the Audit Log provides the necessary accountability, security monitoring, and error recovery capabilities.

### 10.1.1 Core Objectives

1. \*\*Accountability:\*\* Distinguish which specific physical device performed an action (e.g., "Was this record deleted by the Tablet or the Father's Phone?").

2. \*\*Security Intelligence:\*\* Detect and log suspicious activities such as failed login attempts, unauthorized device registrations, or bulk data exports.

3. \*\*Data Recovery:\*\* Capture "Before" and "After" states of modified records to facilitate manual restoration in case of accidental overwrites or deletions.

4. \*\*Liability Protection:\*\* Maintain a legally defensible record of AI health interactions and financial data processing for compliance and medical liability standards.

---

## 10.2 Database Schema: `audit\_log`

The audit log is distinct from the operational `activities` timeline. While the activities table tracks farm events (e.g., "Cow milked"), the `audit\_log` tracks system-level state changes and security events.

### 10.2.1 Table Structure

\* \*\*`log\_id`\*\*: (Primary Key) Firebase Auto-ID. Unique identifier for the log entry.

\* \*\*`farmer\_id`\*\*: (Foreign Key) The account owner's ID. Used for strict data isolation.

\* \*\*`action\_type`\*\*: (Enum) Categorization of the event (e.g., `LOGIN`, `RECORD\_DELETE`, `STATUS\_CHANGE`, `AI\_QUERY`).

\* \*\*`user\_id`\*\*: The authenticated User UID (in this architecture, identical to `farmer\_id`).

\* \*\*`device\_id`\*\*: The unique UUID v4 generated and stored locally on the specific hardware device performing the action.

\* \*\*`device\_name`\*\*: Human-readable label for the device (e.g., "Vijay's Samsung M31").

\* \*\*`timestamp`\*\*: Dual-timestamp object containing both `user\_recorded\_at` (local time) and `server\_normalized\_at` (UTC) to resolve chronological order across time zones.

\* \*\*`details`\*\*: (JSON) A flexible payload containing context-specific data, including "snapshot\_before" and "snapshot\_after" for edits.

\* \*\*`ip\_address`\*\*: The IP address of the request (recorded only if online; null if offline).

\* \*\*`result`\*\*: (Enum) `SUCCESS` or `FAILURE`.

\* \*\*`severity`\*\*: (Enum) `LOW` (Routine), `MEDIUM` (Edits), `HIGH` (Deletions/Auth), `CRITICAL` (Security Breaches).

---

## 10.3 Event Classification & Scope

The system comprehensively tracks four categories of events to ensure full visibility into the farm's digital operations.

### 10.3.1 Critical Security Events

\* \*\*Device Management:\*\* Registration of new devices, manual revocation of trusted devices, and "Sign Out All Devices" emergency actions.

\* \*\*Authentication:\*\* Successful logins, failed login attempts (potential brute force), and password changes.

\* \*\*Identity Verification:\*\* Re-authentication events for high-risk actions (e.g., entering password to delete an animal).

### 10.3.2 Data Lifecycle & Modification

\* \*\*Status Changes:\*\* Transitions of animal status (e.g., Active → Sold/Deceased). The log captures the specific date and reason for the status change.

\* \*\*Financial Integrity:\*\* Creation, modification, or deletion of financial transactions. Edits to amounts trigger a log entry containing the old amount and the new amount.

\* \*\*Record Deletion:\*\* Permanent removal of any core record (Animal, Health, Breeding). The log retains a JSON snapshot of the deleted record to allow for manual reconstruction if needed.

\* \*\*Bulk Operations:\*\* Execution of batch actions (e.g., "Batch Vaccination") noting the number of records affected.

### 10.3.3 Sensitive Operations & Privacy

\* \*\*Data Export:\*\* Generation of full or filtered data dumps. Logs include file format, file size, and timestamp to track potential data exfiltration.

\* \*\*Backup Generation:\*\* Creation of manual local backups or cloud backups.

\* \*\*Data Import:\*\* Ingestion of CSV files or restoration from backup files, logging the source and record count.

### 10.3.4 AI & External API Interactions

\* \*\*AI Health Queries:\*\* To mitigate medical liability, every health-related query sent to the Gemini API is logged with the prompt text, the AI's response, the disclaimer displayed to the user, and the timestamp.

\* \*\*Milk Recording Inputs:\*\* usage of OCR (Optical Character Recognition) or SMS parsing features, including the success/confidence score of the extraction.

---

## 10.4 Log Retention & Lifecycle Management

To balance storage costs with security requirements, the system employs a tiered retention strategy.

### 10.4.1 Local Persistence (IndexedDB)

\* \*\*Capacity:\*\* The local device retains the last \*\*1,000 log entries\*\*.

\* \*\*Rotation:\*\* A First-In-First-Out (FIFO) eviction policy automatically purges the oldest local entries once the limit is exceeded to conserve device storage.

### 10.4.2 Cloud Persistence (Firebase)

\* \*\*Standard Logs:\*\* Operational logs (edits, status changes) are retained indefinitely.

\* \*\*Compliance Logs:\*\*

\* \*\*AI Health Queries:\*\* Strictly retained for a minimum of \*\*2 years\*\* to provide legal protection regarding veterinary advice.

\* \*\*Financial Logs:\*\* Retained for \*\*7 years\*\* to align with standard tax and accounting compliance requirements.

\* \*\*Storage Efficiency:\*\* Logs are stored in a dedicated collection with efficient text compression to minimize database costs.

---

## 10.5 User Interface: Activity Log Screen

Located at \*\*Settings > Security > Activity Log\*\*, this interface allows the farmer to audit their farm's data history.

### 10.5.1 List Presentation

\* \*\*Chronological Feed:\*\* Displays the last 100 actions by default, sorted by newest first.

\* \*\*Visual Indicators:\*\*

\* \*\*Icon:\*\* Action type icon (e.g., Lock for security, Trash can for delete, Pencil for edit).

\* \*\*Primary Text:\*\* Description of the event (e.g., "Ganga status changed from Active to Sold").

\* \*\*Secondary Text:\*\* Metadata including timestamp and specific device name (e.g., "Dec 3, 2:45 PM from Vijay's Phone").

\* \*\*Severity Badge:\*\* Color-coded badges (Green/Yellow/Red) indicating the risk level of the action.

### 10.5.2 Expandable Details (JSON Viewer)

Tapping a log entry expands a card to reveal the `details` JSON in a readable format.

\* \*\*Edits:\*\* Displays "Previous Value" vs. "New Value" side-by-side.

\* \*\*Deletions:\*\* Displays the summary of the deleted record.

\* \*\*AI:\*\* Displays the full conversation context.

### 10.5.3 Filtering & Search

\* \*\*Date Range:\*\* Presets (Last 7 Days, Last 30 Days) and Custom Range picker.

\* \*\*Device Filter:\*\* Dropdown to isolate actions performed by a specific device (e.g., "Show me only what the Tablet did").

\* \*\*Action Type:\*\* Multi-select filter (e.g., "Show only Deletions and Exports").

\* \*\*Search:\*\* Free text search across device names, animal tags, and action descriptions.

---

## 10.6 Export & Reporting

For external auditing or dispute resolution, the system supports generating a formal audit report.

### 10.6.1 Export Options

\* \*\*Button:\*\* "Export Activity Log" located in the header of the Activity Log screen.

\* \*\*Scope:\*\* Options to export "Current Filtered View" or "Complete History."

\* \*\*Formats:\*\*

\* \*\*PDF:\*\* Human-readable report with summary statistics (e.g., "Total Deletions by Device").

\* \*\*CSV:\*\* Spreadsheet-compatible format for detailed analysis.

\* \*\*JSON:\*\* Machine-readable format for archival.

### 10.6.2 Anonymization Settings

\* \*\*IP Address Logging:\*\* A user-configurable toggle in Settings allows the user to disable the logging of IP addresses if strict privacy is preferred over security tracking. All other device metadata remains active.

---

## 10.7 Data Isolation & Security Rules

The Audit Logging System adheres to the strict Multi-Tenant Security architecture of the application.

\* \*\*Access Control:\*\* Firebase Security Rules enforce that a user can \*only\* read audit logs where `resource.data.farmer\_id == request.auth.uid`. Cross-farm log viewing is cryptographically impossible.

\* \*\*Admin Access:\*\* Support staff can only view a farmer's audit logs if explicitly granted temporary permission via a support ticket. This access is time-limited (7 days) and the act of the Admin viewing the log is itself logged in a separate system-level audit trail.

## Prompt:

# 11. User Authentication System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Service Provider:\*\* Google Firebase Authentication

\*\*Architectural Model:\*\* Hybrid (Cloud Auth + Offline Access)

\*\*Cost Strategy:\*\* Tiered "Free-First" prioritization to minimize SMS costs

---

## 11.1 System Architecture & Strategy

The authentication system is designed to balance ease of access for rural farmers with strict cost controls to maintain the "Zero-Cost" promise. It employs a \*\*Tiered Prioritization Strategy\*\* that aggressively promotes free authentication methods (Google, Email) while treating cost-incurring methods (SMS OTP) as a fallback.

### 11.1.1 Core Principles

\* \*\*Cost Minimization:\*\* Minimizes usage of Firebase Phone Authentication (which has free tier limits) by prioritizing Google OAuth and Email.

\* \*\*Offline Tolerance:\*\* Supports a "Continue Offline" mode allowing full app functionality without an immediate account, with data synced later upon registration.

\* \*\*Single-Tenant Identity:\*\* One `farmer\_id` (UID) serves as the root key for all data isolation.

\* \*\*Multi-Device Concurrency:\*\* Supports simultaneous active sessions across unlimited devices under a single account.

---

## 11.2 Authentication Methods (Tiered Specification)

The UI presents login options in a specific hierarchy to guide user behavior toward zero-cost methods.

### 11.2.1 Tier 1: Google OAuth (Primary & Recommended)

\* \*\*Status:\*\* \*\*Strongly Recommended\*\* (Visual Badge: "Fastest & Most Reliable")

\* \*\*Implementation:\*\* `firebase.auth().signInWithPopup` / `signInWithRedirect`

\* \*\*Benefits:\*\* Zero cost, one-tap login, automatic profile population (Name/Photo), automatic Google Drive scope access for backups.

\* \*\*Data Mapping:\*\*

\* `email` → `farmers.email`

\* `displayName` → `farmers.owner\_name`

\* `photoURL` → `farmers.farm\_photo\_url`

### 11.2.2 Tier 2: Email & Password (Standard)

\* \*\*Status:\*\* \*\*Standard Option\*\* (Free)

\* \*\*Password Policy:\*\* Minimum 8 characters. Complexity is recommended but not enforced strictly to avoid friction for low-literacy users.

\* \*\*Verification:\*\* Mandatory Email Verification link sent via Firebase (No-cost SMTP).

\* \*\*Recovery:\*\* "Forgot Password" flow via email link.

### 11.2.3 Tier 3: Phone Number + OTP (Fallback)

\* \*\*Status:\*\* \*\*Secondary Option\*\* (Cost-Controlled)

\* \*\*UX Positioning:\*\* Displayed below Google/Email options to reduce primary selection.

\* \*\*Implementation:\*\* `firebase.auth().signInWithPhoneNumber` with reCAPTCHA verifier (invisible where possible).

\* \*\*Rate Limiting (Strict):\*\*

\* \*\*Per Session:\*\* Max 3 OTP requests per 5-minute window.

\* \*\*Per Day:\*\* Max 5 OTP requests per phone number per 24 hours.

\* \*\*Cooldown:\*\* 60-second lockout between resend attempts.

\* \*\*Cost Control Logic:\*\* If a user hits the rate limit, the UI forces a prompt: \*"SMS limit reached. Please use Google Sign-In or try again tomorrow."\*

---

## 11.3 "Continue Offline" Mode (Deferred Authentication)

To lower the barrier to entry, the application supports a fully functional mode without an account.

### 11.3.1 Operational Scope

\* \*\*Capabilities:\*\* Full access to Animal Management, Breeding, Health, and Financial modules using `IndexedDB` locally.

\* \*\*Limitations:\*\* No Cloud Backup, No Multi-Device Sync, No Google Drive Export.

\* \*\*Data Persistence:\*\* Data is stored in the browser's `IndexedDB` indefinitely.

### 11.3.2 Conversion Flow

When an offline user decides to sign up (triggered by tapping "Backup Data" or "Sync"):

1. \*\*Account Creation:\*\* User authenticates via Google/Email/Phone.

2. \*\*Data Merge Strategy:\*\*

\* \*\*Scenario A (New Account):\*\* Local `IndexedDB` data is bulk-uploaded to Firestore under the new `farmer\_id`.

\* \*\*Scenario B (Existing Account):\*\* Local data is merged with Cloud data. Conflicts are resolved via Last-Write-Wins (LWW).

---

## 11.4 Session Management

### 11.4.1 Persistence Policy

\* \*\*Standard Behavior:\*\* Sessions persist indefinitely (`firebase.auth.Auth.Persistence.LOCAL`). Rural users with intermittent connectivity must not be logged out due to network failures.

\* \*\*Token Management:\*\*

\* \*\*ID Tokens:\*\* Short-lived (1 hour), auto-refreshed by the Firebase SDK.

\* \*\*Refresh Tokens:\*\* Long-lived, stored securely.

### 11.4.2 The "90-Day Inactivity" Security Rule

To mitigate risks associated with lost or shared devices in a non-logout environment:

\* \*\*Trigger:\*\* If the app has not been opened or synchronized for \*\*90 consecutive days\*\*.

\* \*\*Action:\*\* The client forces a local logout on the next launch.

\* \*\*UX:\*\* A modal appears: \*"For your security, please sign in again. Your data is safe."\*

\* \*\*Data Safety:\*\* Local `IndexedDB` data is \*\*NOT\*\* cleared; it remains encrypted/inaccessible until re-authentication succeeds.

### 11.4.3 Multi-Device Handling

\* \*\*Concurrency:\*\* Unlimited simultaneous logins allowed (Phone + Tablet + Desktop).

\* \*\*Sync:\*\* All active sessions subscribe to Firestore snapshots for real-time updates.

\* \*\*Remote Logout:\*\* A "Sign Out All Devices" function (in Settings) invalidates the refresh tokens for all sessions except the current one (requires re-authentication).

---

## 11.5 Security & Critical Action Protection

While general access is seamless, high-risk actions require step-up authentication (Re-Auth).

### 11.5.1 Re-Authentication Triggers

The user must re-enter credentials (Password or OTP) before executing:

1. \*\*Permanent Deletion:\*\* Deleting an animal record or the entire account.

2. \*\*Full Data Export:\*\* Downloading the complete farm dataset (Privacy protection).

3. \*\*Device Revocation:\*\* Removing a trusted device from the access list.

4. \*\*Credential Change:\*\* Changing the recovery phone number or email.

### 11.5.2 Local Storage Security

\* \*\*Auth Tokens:\*\* Stored in `localStorage` but encrypted using the Web Crypto API (AES-GCM 256-bit) with a key derived from the unique `device\_id`.

\* \*\*IndexedDB Access:\*\* Protected by the OS-level sandbox and device screen lock.

---

## 11.6 Integration & Error Handling

### 11.6.1 Network Resilience

\* \*\*Offline Login:\*\* Users who have previously logged in can launch the app offline. The Firebase SDK caches the user session.

\* \*\*Token Refresh Failures:\*\* If token refresh fails due to network, the app degrades gracefully to "Offline Mode," queuing all writes to `IndexedDB` until connectivity returns.

### 11.6.2 Error Mapping (User-Friendly)

| Error Code | Technical Cause | User Message |

| :--- | :--- | :--- |

| `auth/quota-exceeded` | SMS limit hit | "SMS limit reached. Please use Google Sign-In." |

| `auth/network-request-failed` | No Internet | "You are offline. Changes will save locally." |

| `auth/invalid-verification-code` | Wrong OTP | "Incorrect code. Please try again." |

| `auth/too-many-requests` | Spamming login | "Too many attempts. Please wait 5 minutes." |

## Prompt:

# 12. User Onboarding Flow & Interactive Tutorial

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Design Philosophy:\*\* Progressive Disclosure & "Time-to-Value" Optimization

\*\*Primary Constraint:\*\* Zero-Barrier Entry (Must support low digital literacy and offline usage)

---

## 12.1 Architectural Overview & Strategy

The User Onboarding module is architected to minimize friction for rural farmers. It abandons traditional "sign-up walls" in favor of a \*\*"Value-First"\*\* approach. The system allows users to interact with the application immediately, deferring complex configuration until after the user has engaged with core features.

### 12.1.1 Core Principles

\* \*\*Language First:\*\* The very first interaction determines the interface language, ensuring no user faces a UI they cannot read.

\* \*\*Offline Capability:\*\* The entire onboarding flow, including profile creation and tutorials, functions without internet connectivity.

\* \*\*Minimal Data Collection:\*\* Only \*Owner Name\* is strictly required to reach the dashboard. All other profile data is optional.

\* \*\*State Persistence:\*\* Onboarding progress is tracked in `localStorage`. If a user abandons the app mid-flow, they resume at the same step upon return.

---

## 12.2 Onboarding Screen Sequence

The flow consists of a linear sequence of 3 screens followed by a conditional interactive tutorial.

### 12.2.1 Screen 1: Welcome & Language Selection

This screen serves as the application entry point. It initializes the `i18n` context for the entire session.

\* \*\*UI Layout:\*\*

\* \*\*Branding:\*\* Large centered App Logo with the slogan "Your Dairy Companion" translated dynamically.

\* \*\*Selection Interface:\*\* Three large, equal-width cards/buttons arranged vertically (Mobile) or horizontally (Tablet).

1. \*\*Gujarati (ગુજરાતી)\*\* - \*Default Selection\*

2. \*\*Hindi (हिन्दी)\*\*

3. \*\*English\*\*

\* \*\*Action:\*\* Primary "Continue" button. Initially disabled until a selection is made.

\* \*\*Technical Behavior:\*\*

\* \*\*State Change:\*\* Tapping a language immediately updates the React Context `appLanguage` state. All UI strings re-render instantly without page reload.

\* \*\*Persistence:\*\* The selection is written to `localStorage` key `preferred\_language`.

### 12.2.2 Screen 2: Farm Profile Setup

Designed for speed, this form collects only the metadata necessary to personalize the experience.

\* \*\*UI Layout:\*\*

\* \*\*Header:\*\* "Farm Profile" with "Step 1 of 2".

\* \*\*Field 1: Owner Name (Required):\*\*

\* \*Validation:\* Min 2 characters.

\* \*Error State:\* Inline red text "Name is required".

\* \*\*Field 2: Farm Name (Optional):\*\* Placeholder "e.g., Vijay Dairy Farm".

\* \*\*Field 3: Location (Optional):\*\* Three inputs (Village, District, State). State defaults to "Gujarat".

\* \*\*Field 4: Contact Preference (Optional):\*\* Radio buttons (Phone/Email).

\* \*\*Action Logic:\*\*

\* \*\*"Skip for Now":\*\* Saves provided data (even if just Name) and proceeds.

\* \*\*"Continue":\*\* Validates Owner Name and proceeds.

\* \*\*Data Storage:\*\* Writes to the `farmers` table in IndexedDB. UUID `farmer\_id` is generated at this stage if not already authenticated.

### 12.2.3 Screen 3: Data Strategy Decision

This screen forks the user journey based on whether they are a new or returning user.

\* \*\*UI Layout:\*\* Three distinct cards.

1. \*\*Start Fresh (Primary):\*\*

\* \*Icon:\* Plus (+).

\* \*Description:\* "Create a new farm. We'll guide you through adding your first animal."

\* \*Action:\* Navigates to \*\*Screen 4A (Add First Animal)\*\*.

2. \*\*Import Data:\*\*

\* \*Icon:\* Upload/File.

\* \*Description:\* "Restore from a backup file or Google Drive."

\* \*Action:\* Opens the `BackupRestore` module.

3. \*\*Quick Tutorial:\*\*

\* \*Icon:\* Play Button.

\* \*Description:\* "Learn how the app works in 2 minutes."

\* \*Action:\* Launches \*\*Screen 4B (Interactive Overlay)\*\*.

---

## 12.3 Conditional Flow A: "Add First Animal" (Micro-Form)

If the user selects "Start Fresh," they are not dumped onto an empty dashboard. Instead, they are presented with a simplified version of the Animal Master form to populate the database immediately.

\* \*\*Simplified Interface:\*\*

\* Hides all non-essential fields (Parentage, Purchase Details, Notes).

\* \*\*Visible Fields:\*\* Name, Species (Cow/Buffalo), Gender, Age Group.

\* \*\*Success Logic:\*\*

\* Upon saving, a "Success" animation plays.

\* The user is redirected to the Dashboard, which is now populated with their first animal data, preventing the "Empty State" psychological barrier.

---

## 12.4 Conditional Flow B: Interactive Tutorial Overlay

If the user selects "Quick Tutorial" (or if triggered automatically for first-time users), a 4-step interactive tour activates. This is implemented as a `Z-Index: 999` overlay with a "Spotlight" effect (darkened background with a transparent cutout over the active UI element).

### 12.4.1 Tutorial Steps Configuration

| Step | Target Element | Spotlight Position | Message Content |

| :--- | :--- | :--- | :--- |

| \*\*1\*\* | \*\*Dashboard Grid\*\* | Center Screen | \*\*"Your Farm at a Glance."\*\*<br>View total animals, production stats, and health summaries here. |

| \*\*2\*\* | \*\*FAB (Floating Button)\*\* | Bottom Right | \*\*"The Magic Button."\*\*<br>Tap the + button to record milk, add animals, or log health issues. |

| \*\*3\*\* | \*\*Alerts Section\*\* | Dashboard Top | \*\*"Never Miss a Task."\*\*<br>We will remind you when vaccinations or breeding checks are due. |

| \*\*4\*\* | \*\*Navigation Bar\*\* | Bottom | \*\*"Easy Navigation."\*\*<br>Switch between Animals, Finance, and Reports here. |

### 12.4.2 Tutorial Features

\* \*\*Skip Logic:\*\* A "Skip Tutorial" button is always visible.

\* \*\*Progress Indicator:\*\* "Step 1 of 4" displayed at the bottom of the overlay.

\* \*\*Voice Narration (Accessibility):\*\* Tapping a speaker icon plays a TTS (Text-to-Speech) version of the tutorial text in the selected language.

\* \*\*Completion Flag:\*\* Upon finishing, a boolean `tutorial\_completed: true` is written to `user\_preferences`.

---

## 12.5 Post-Onboarding Contextual Support

Onboarding continues passively after the initial setup through a \*\*"Just-in-Time" Discovery System\*\*. This prevents information overload by showing tips only when relevant.

### 12.5.1 Implementation Strategy

\* \*\*Trigger:\*\* The first time a user navigates to a specific complex route (e.g., Financial Dashboard).

\* \*\*UI Component:\*\* A dismissible "Coach Mark" or bottom-sheet tip.

\* \*\*Storage:\*\* Tracked via a `seen\_tips` array in `user\_preferences` (e.g., `\['finance\_intro', 'milk\_entry\_intro'\]`).

### 12.5.2 Defined Contextual Tips

1. \*\*Animals List:\*\* "Use the Search bar to find animals by Tag Number or Name."

2. \*\*Milk Recording:\*\* "You can scan your dairy receipt using the Camera icon for faster entry."

3. \*\*Finance:\*\* "Tap the tabs to switch between Income, Expense, and Loans."

4. \*\*AI Chat:\*\* "Tap the microphone to ask questions like 'Why is Ganga not eating?'"

---

## 12.6 Dashboard Empty States

If a user skips the "Add First Animal" flow, they land on the Dashboard. The "Empty State" design is critical to drive action.

\* \*\*Visual:\*\* Friendly illustration of a cow/farm.

\* \*\*Copy:\*\* "Welcome to Dairy Sathi! Let's get started."

\* \*\*Primary Action Button:\*\* Large, pulse-animated button: \*\*"Add Your First Animal"\*\*.

\* \*\*Secondary Link:\*\* "Import existing data".

---

## 12.7 Technical Implementation Details

### 12.7.1 State Management

\* \*\*Context:\*\* `OnboardingContext` manages the current step index and form data.

\* \*\*Persistence:\*\* `localStorage` is used to persist draft data between steps (e.g., `onboarding\_draft\_profile`). This ensures that if the user closes the browser on Step 2, they return to Step 2 with their name already filled.

### 12.7.2 Offline Handling

\* All onboarding assets (SVGs, Tutorial Images, Language Files) are precached by the Service Worker (`Workbox`).

\* The entire flow executes without a single network request.

\* If the user chooses "Login with Google" while offline, a graceful error modal appears: \*"Internet required for Google Login. Please continue offline and link your account later in Settings."\*

### 12.7.3 Performance Targets

\* \*\*Time to Interactive:\*\* < 2.0 seconds for the first screen.

\* \*\*Language Switch Latency:\*\* < 100ms (Instant).

\* \*\*Tutorial Overlay Render:\*\* < 50ms (Must feel native).

## Prompt:

## Prompt:

# 13. Settings & Preferences System (17 Categories)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Design Pattern:\*\* Android Settings App Style (Hierarchical Categorization)

\*\*Architectural Role:\*\* Centralized Configuration Management with Local & Cloud Sync

---

## 13.1 System Overview & Architecture

The Settings & Preferences module acts as the control center for the entire Dairy Sathi ecosystem. It allows users to customize the application to their specific farm operations, regional preferences, and workflow habits. Unlike standard app settings, this module includes critical farm management configurations (e.g., biological alert timing, financial defaults) that directly impact business logic.

### 13.1.1 Navigation Structure

\* \*\*Entry Point:\*\* Accessed via the Gear Icon in the global header or the "Settings" item in the Hamburger Menu.

\* \*\*Layout Strategy:\*\*

\* \*\*Root Level:\*\* A scrollable list of 17 distinct categories, each represented by a specific icon and title.

\* \*\*Level 2 (Detail Screens):\*\* Tapping a category opens a dedicated sub-screen with back navigation context.

\* \*\*Level 3 (Dialogs/Pickers):\*\* Specific settings trigger modals (time pickers, language selection) or toggle states immediately.

### 13.1.2 Data Persistence & Sync

\* \*\*Storage Location:\*\* `user\_preferences` table in `IndexedDB`.

\* \*\*Synchronization:\*\* Preferences are synced to Firebase under the `farmers/{farmer\_id}` document.

\* \*\*Device Specificity:\*\*

\* \*Global Settings:\* Account-level settings (e.g., Alert Timing, Farm Name) sync across all devices.

\* \*Local Settings:\* Device-specific settings (e.g., Push Notification permissions, Theme) remain local to the specific hardware.

---

## 13.2 Detailed Specifications by Category

### 13.2.1 Category 1: Basic Farm Information

Manages the core identity of the farm used in reports and headers.

\* \*\*Farm Name:\*\* Text input (Optional). Displayed on dashboard header.

\* \*\*Owner Name:\*\* Text input (Required). Used for greetings and report footers.

\* \*\*Location:\*\*

\* \*\*Village/Town:\*\* Text input.

\* \*\*District:\*\* Dropdown (pre-filled with Gujarat districts).

\* \*\*State:\*\* Dropdown (Default: "Gujarat").

\* \*\*Cooperative Details:\*\*

\* \*\*Member Status:\*\* Toggle (Yes/No).

\* \*\*Cooperative Name:\*\* Text input (visible only if Member = Yes). Used for milk slip parsing context.

\* \*\*Total Animals:\*\* Numeric input. Manually adjustable estimate (auto-updates based on active records).

### 13.2.2 Category 2: Language & Localization

Controls the application's cultural adaptation.

\* \*\*App Language:\*\*

\* \*\*Options:\*\* Gujarati (Primary), Hindi, English.

\* \*\*Behavior:\*\* Immediate application-wide text refresh via `react-i18next`. No restart required.

\* \*\*Timezone:\*\* Dropdown (Default: "Asia/Kolkata").

\* \*\*Date Format:\*\* Radio Selection (DD/MM/YYYY \[Default\] or MM/DD/YYYY).

\* \*\*Number Format:\*\* Radio Selection (Indian System \[Lakhs/Crores\] or International \[Millions\]).

### 13.2.3 Category 3: Notification Preferences

Manages how the user receives alerts outside the application.

\* \*\*Master Toggle:\*\* "Allow Notifications" (System level permission check).

\* \*\*Channels:\*\*

\* \*\*Push Notifications:\*\* Toggle (ON/OFF).

\* \*\*Email Digest:\*\* Toggle (ON/OFF).

\* \*\*SMS Alerts:\*\* Toggle (Only for Critical/Red alerts).

\* \*\*Scheduled Summaries:\*\*

\* \*\*Daily Morning Brief:\*\* Toggle + Time Picker (Default: 7:00 AM).

\* \*\*Weekly Report:\*\* Toggle + Day Picker (Default: Monday).

### 13.2.4 Category 4: Dashboard Preferences

Customizes the "Home" screen layout.

\* \*\*View Mode:\*\* Radio Selection (Standard / Compact / Analytics-Focus).

\* \*\*Section Visibility:\*\* Multi-select checkboxes to show/hide sections (Herd Summary, Alerts, Activities, etc.).

\* \*\*Widget Order:\*\* Drag-and-drop interface to reorder dashboard sections.

\* \*\*Alert Display Count:\*\* Slider (3 to 10 items). Controls density of the "Active Alerts" widget.

### 13.2.5 Category 5: Animal List Preferences

Configures the default behavior of the "Animals" tab.

\* \*\*Default View:\*\* Radio (Active Animals / All Animals / By Group).

\* \*\*Sort Preference:\*\* Dropdown (Name / Tag / Last Updated / Status).

\* \*\*Card Density:\*\* Radio (Comfortable / Compact / List View).

\* \*\*Default Filter:\*\* Option to save current filter state as default.

### 13.2.6 Category 6: Default Values

Sets smart defaults to speed up data entry forms.

\* \*\*Milk Production:\*\*

\* \*\*Home Consumption:\*\* Decimal input (Liters). Pre-fills milk record form.

\* \*\*Default Price:\*\* Decimal input (₹). Pre-fills price field.

\* \*\*Calf Needs:\*\* Editable table defining default milk allocation by age (0-3m, 3-6m).

\* \*\*Auto-Fill:\*\* Toggle "Use last recorded value" for repetitive tasks.

### 13.2.7 Category 7: Health Management Settings

Configures the logic for health-related alerts.

\* \*\*Vaccination Warning:\*\* Numeric Input (1-30 days). Default: 7 days before due date.

\* \*\*Deworming Warning:\*\* Numeric Input (5-30 days). Default: 5 days before due date.

\* \*\*Dehorning Window:\*\* Range Input (Start: 21-56 days, End: 120-180 days). Defines "Optimal" window.

\* \*\*Health Score:\*\* "Reset Baselines" button to recalibrate health scoring algorithms.

### 13.2.8 Category 8: Breeding Management Settings

Defines the biological parameters used for cycle predictions.

\* \*\*Expected Heat Cycle:\*\* Numeric Input (Days). Default: 21. Used for "Heat Expected" alerts.

\* \*\*PD Test Timing:\*\* Numeric Input (Days post-AI). Default: 75. Triggers PD alert.

\* \*\*Gestation Period:\*\*

\* \*\*Cow:\*\* Numeric (Default: 280).

\* \*\*Buffalo:\*\* Numeric (Default: 310).

\* \*\*Voluntary Waiting Period:\*\* Numeric (Days post-calving). Default: 60.

### 13.2.9 Category 9: Alert Management

Controls the behavior of the Alert Engine.

\* \*\*Dismissibility:\*\*

\* \*\*Vaccination:\*\* Checkbox (Always checked/locked).

\* \*\*Other Types:\*\* View-only list (managed by system rules).

\* \*\*Snooze Defaults:\*\* Radio (1 Day, 3 Days, 1 Week). Sets default snooze button action.

\* \*\*Retention Policy:\*\* Radio (Keep Dismissed for: 30 / 90 / 365 Days).

\* \*\*Sound & Vibration:\*\* Toggles for in-app alert feedback.

### 13.2.10 Category 10: Offline & Sync Settings

Manages data synchronization strategies.

\* \*\*Sync Interval:\*\* Radio (Real-time / 15 min / 1 Hour / Manual).

\* \*\*Network Preference:\*\* Toggle "Sync on Wi-Fi Only".

\* \*\*Conflict Resolution:\*\* Link to "Manual Review Queue" (See Section 7).

\* \*\*Cache Management:\*\* "Clear Local Cache" button (Does not delete data, only temp files).

### 13.2.11 Category 11: Data Backup & Privacy

Controls the 4-layer backup system.

\* \*\*Auto-Backup:\*\* Toggle (ON/OFF) + Frequency Dropdown (Daily/Weekly).

\* \*\*Google Drive:\*\* "Connect Account" button + OAuth status indicator.

\* \*\*Manual Actions:\*\*

\* "Create Local Backup Now"

\* "Export Data (PDF/CSV)"

\* "Delete All Data" (Factory Reset - Requires strict confirmation).

### 13.2.12 Category 12: Voice & AI Settings

Configures the interaction with Gemini and Voice features.

\* \*\*Voice Input Language:\*\* Dropdown (Auto-detect / Gujarati / Hindi).

\* \*\*Text-to-Speech (TTS):\*\* Toggle. Controls if the app reads alerts aloud.

\* \*\*AI Context:\*\* Toggle "Allow AI to analyze screen content".

\* \*\*Proactive Insights:\*\* Toggle "Show AI Suggestions on Dashboard".

### 13.2.13 Category 13: FAB Customization

Personalizes the Floating Action Button (Quick Actions).

\* \*\*Position:\*\* Radio (Right / Left).

\* \*\*Context Awareness:\*\* Toggle (Adapt FAB icon to screen vs. Always show menu).

\* \*\*Action Menu:\*\*

\* Checklist of 12 available actions.

\* Drag-and-drop interface to reorder menu items.

### 13.2.14 Category 14: Accessibility Settings

Ensures usability for all farmers.

\* \*\*Font Size:\*\* Slider (Small to Extra Large).

\* \*\*High Contrast Mode:\*\* Toggle (Enhances visibility in sunlight).

\* \*\*Color Blind Mode:\*\* Dropdown (Red-Green / Blue-Yellow / Monochrome).

\* \*\*Haptic Feedback:\*\* Toggle (Vibration on interactions).

### 13.2.15 Category 15: Developer & Advanced Options

Hidden menu for debugging and support.

\* \*\*API Debug Mode:\*\* Toggle.

\* \*\*Performance Stats:\*\* Toggle (Show FPS / Memory overlay).

\* \*\*Sync Logs:\*\* Button "View Sync History".

\* \*\*Build Info:\*\* Read-only display of Version, Build Number, Schema Version.

### 13.2.16 Category 16: Legal & About

Information and compliance.

\* \*\*Legal:\*\* Links to Privacy Policy, Terms of Service, Open Source Licenses.

\* \*\*Feedback:\*\* "Report a Bug" and "Suggest Feature" forms.

\* \*\*About:\*\* App version description and credits.

### 13.2.17 Category 17: Account & Security

Manages authentication and access.

\* \*\*Profile:\*\* Update Email / Phone Number.

\* \*\*Security:\*\* "Change Password" button.

\* \*\*Device Management:\*\* Link to "Trusted Devices" list.

\* \*\*Account Actions:\*\* "Log Out" and "Delete Account" (Permanent).

---

## 13.3 Implementation Constraints & Notes

\* \*\*Persistence:\*\* All settings changes must be written to `IndexedDB` immediately to persist across app restarts/offline mode.

\* \*\*Sync Logic:\*\* Changes to "Global" categories (Farm Profile, Breeding Settings) trigger a background sync to update the Firestore document, propagating changes to other devices logged into the same farm. "Local" categories (Display, Accessibility) are stored with a `local\_only: true` flag.

\* \*\*Validation:\*\* Numeric inputs (e.g., Alert Days) must validate ranges (1-365) to prevent logic errors in the Alert Engine.

## Prompt:

# 14. Language & Localization (i18n) Architecture

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Core Library:\*\* `react-i18next` (v13.5+)

\*\*Architectural Goal:\*\* Native-grade linguistic experience for rural Gujarati farmers with zero-latency switching and comprehensive AI integration.

---

## 14.1 Architectural Overview & Strategy

The localization architecture moves beyond simple string replacement to provide a culturally adaptive interface. It is built on a \*\*"Native-First"\*\* philosophy, ensuring that the primary user demographic (Gujarati speakers) experiences the application as if it were built natively for them, rather than translated from English.

### 14.1.1 Supported Locales

| Language | Code | Script | Role | Fallback Chain |

| :--- | :--- | :--- | :--- | :--- |

| \*\*Gujarati\*\* | `gu-IN` | Gujarati | \*\*Primary\*\* (Default) | `en-IN` |

| \*\*Hindi\*\* | `hi-IN` | Devanagari | Secondary | `en-IN` |

| \*\*English\*\* | `en-IN` | Latin | Tertiary/Technical | `root` |

### 14.1.2 Translation Coverage Levels

The system enforces strict coverage tiers to ensure no "mixed-language" broken experiences.

1. \*\*Tier 1: Critical UI (100% Coverage)\*\*

\* \*\*Scope:\*\* Navigation, Buttons, Form Labels, Headers, Footers, Settings, Onboarding.

\* \*\*Requirement:\*\* Must be professionally translated and verified by native speakers. Hardcoded English strings trigger build failures in the CI/CD pipeline.

2. \*\*Tier 2: Dynamic & Template Content (90% Coverage)\*\*

\* \*\*Scope:\*\* Alert messages, Success toasts, Activity logs.

\* \*\*Mechanism:\*\* Uses variable substitution templates (e.g., `"Vaccination due for {{animalName}} in {{days}} days"`).

\* \*\*Constraint:\*\* User-entered data (Animal Names, Notes) remains in the original script entered by the user.

3. \*\*Tier 3: AI-Generated Content (Native Generation)\*\*

\* \*\*Scope:\*\* Health insights, Financial analysis, Breeding recommendations.

\* \*\*Strategy:\*\* \*\*Zero-Translation Layer.\*\* The application passes the user's language code (`gu`, `hi`, `en`) directly to the Gemini API. The AI generates the response natively in the target language, preserving cultural nuance and eliminating translation API costs.

---

## 14.2 Technical Implementation Specifications

### 14.2.1 Translation Key Naming Convention

To maintain scalability across 2,000+ strings, a strict hierarchical naming convention is enforced:

`category.subcategory.element.variant`

\* \*\*Forms:\*\* `animal.form.label.name`, `financial.form.placeholder.amount`

\* \*\*Alerts:\*\* `alert.type.vaccination\_due`, `alert.message.heat\_expected`

\* \*\*Errors:\*\* `error.validation.required`, `error.network.offline`

\* \*\*Actions:\*\* `action.save`, `action.cancel`, `action.delete\_confirm`

### 14.2.2 Pluralization Logic

The architecture utilizes `i18next`'s robust pluralization handling to address grammatical differences between languages.

\* \*\*English:\*\* Uses three forms (zero, one, other).

\* \*Keys:\* `animal\_count\_zero`, `animal\_count\_one`, `animal\_count\_other`

\* \*\*Gujarati:\*\* Uses suffix-based pluralization.

\* \*Logic:\* Adds "ઓ" (o) suffix.

\* \*Keys:\* `animal\_count\_one`, `animal\_count\_other`

\* \*\*Hindi:\*\* Uses context-dependent forms (often identical for singular/plural nouns).

\* \*Implementation:\* The translation string adapts the verb/adjective rather than the noun where grammatically appropriate.

---

## 14.3 Formatting Standards (Locale-Specific)

### 14.3.1 Number & Currency Formatting

The system overrides standard Western formatting to adhere to the Indian Numbering System (Lakhs/Crores), critical for financial trust.

\* \*\*Library:\*\* `Intl.NumberFormat` with custom formatters.

\* \*\*Grouping:\*\* `1,25,000` (First group of 3, subsequent groups of 2).

\* \*\*Currency:\*\*

\* \*\*Symbol:\*\* `₹` (Rupee) placed \*before\* the amount.

\* \*\*Decimals:\*\* Two decimal places for currency (`₹45.50`), zero for cattle counts.

\* \*\*Large Numbers:\*\* Auto-abbreviated in dashboards (e.g., `1.2L` for 1.2 Lakhs, `2.5Cr` for 2.5 Crores).

### 14.3.2 Date & Time Formatting

\* \*\*Library:\*\* `date-fns` with locale imports (`gu`, `hi`, `en-IN`).

\* \*\*Standard Date:\*\* `DD/MM/YYYY` (e.g., 15/11/2025). This format is fixed across all languages to prevent confusion.

\* \*\*Relative Time:\*\* Localized strings for "Today" (આજે), "Yesterday" (ગઈકાલે), and "2 hours ago".

\* \*\*Calendar:\*\* Gregorian calendar used universally, with month names transliterated into local scripts.

---

## 14.4 Persistence & Synchronization Strategy

Language preference is managed via a \*\*Two-Layer Storage Strategy\*\* to ensure instant loading and cross-device consistency.

1. \*\*Layer 1: Local Persistence (Immediate Load)\*\*

\* \*\*Storage:\*\* `localStorage` key `dairy\_sathi\_language`.

\* \*\*Behavior:\*\* On app launch, this key is read synchronously to render the UI immediately in the correct language without a "flash of untranslated content."

2. \*\*Layer 2: Cloud Sync (Cross-Device)\*\*

\* \*\*Storage:\*\* Firestore `user\_preferences` document.

\* \*\*Behavior:\*\* When a user changes language on one device (e.g., Phone), the change syncs to the cloud. Other active devices (e.g., Tablet) listening to the stream receive the update and switch languages automatically in real-time.

---

## 14.5 Fallback & Error Handling Strategy

To prevent the application from ever breaking due to missing translations, a robust \*\*Three-Level Cascade Logic\*\* is implemented.

1. \*\*Level 1: Primary Language Check\*\*

\* System attempts to resolve key in the active locale (e.g., `gu.json`). If found, render.

2. \*\*Level 2: English Fallback (Graceful Degradation)\*\*

\* If missing in Primary, system resolves against `en.json`.

\* \*\*UI Behavior:\*\* Displays the English text accompanied by a subtle "EN" badge or visual indicator to denote fallback status.

\* \*\*Logging:\*\* Triggers a non-blocking warning log for developers to address in the next patch.

3. \*\*Level 3: Key Fallback (Last Resort)\*\*

\* If missing in both Primary and English, system renders the raw key (e.g., `alert.type.new\_feature`).

\* \*\*Logging:\*\* Triggers a Critical Error log.

---

## 14.6 Search & Transliteration (Cross-Script)

To support users who may type phonetically, the architecture includes a client-side transliteration engine within the Search module.

\* \*\*Function:\*\* Enables cross-script searching. A user typing "Ganga" (Latin script) will find records named "ગંગા" (Gujarati script).

\* \*\*Implementation:\*\*

\* On record creation/update, the system generates phonetic tokens.

\* `search\_tokens` array stores: `\["Ganga", "ગંગા", "गंगा"\]`.

\* `MiniSearch` index includes these tokens, enabling sub-50ms fuzzy retrieval across languages.

---

## 14.7 Quality Assurance & Translation Workflow

### 14.7.1 Validation Tools

\* \*\*Automated Linting:\*\* A pre-build script scans the React codebase for hardcoded strings not wrapped in the translation function `t()`. The build fails if untranslated strings are detected.

\* \*\*Key Parity Check:\*\* Automated tests ensure that every key present in `en.json` also exists in `gu.json` and `hi.json`.

### 14.7.2 Feedback Loop

\* \*\*In-App Reporting:\*\* A "Report Translation Issue" context menu item allows users to flag confusing or incorrect translations directly from the UI.

\* \*\*Metadata Capture:\*\* The report automatically captures the Screen ID, Key Name, and Current Translation for rapid remediation.

---

## 14.8 Future-Proofing: RTL Readiness

While current languages are LTR (Left-to-Right), the codebase uses \*\*CSS Logical Properties\*\* to ensure future compatibility with RTL languages (like Urdu) without refactoring.

\* Margins/Padding defined as `margin-inline-start` instead of `margin-left`.

\* Text alignment defined as `text-align: start`.

\* Icons configured to auto-flip based on the `dir="rtl"` attribute.

## Prompt:

# 15. Navigation Structure (Header, Bottom Nav, Hamburger)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Design System Compliance:\*\* Field-First Design (High-Contrast, Large Touch Targets)

\*\*Core Libraries:\*\* `React Router 6.20+`, `Lucide React 0.263+`

\*\*Architectural Goal:\*\* Ensure zero-latency navigation and context awareness across a deep hierarchy of 47+ screens, optimized for single-handed mobile use in field conditions.

---

## 15.1 Architectural Overview

The application utilizes a \*\*Triadic Navigation Pattern\*\* to manage the complexity of dairy farm operations on small screens. This structure distributes navigation actions based on frequency and context:

1. \*\*Bottom Navigation Bar:\*\* Immediate access to the five most critical high-frequency modules (Home, Animals, Events, Finance, AI).

2. \*\*Hamburger Menu (Drawer):\*\* Hierarchical access to the complete feature set (38+ items), reports, and settings.

3. \*\*Global Header:\*\* Contextual actions (Search, AI, Notifications) and hierarchical "Back" navigation.

\*\*State Management:\*\*

\* \*\*Active Route:\*\* Managed via `React Router`.

\* \*\*Drawer State:\*\* Boolean toggles in `LayoutContext`.

\* \*\*Scroll Persistence:\*\* Scroll position is preserved per route key in `sessionStorage` to maintain context when navigating back (e.g., returning to a long list of animals).

---

## 15.2 Fixed Global Header (Top App Bar)

A persistent, context-aware bar anchored to the top of the viewport. It handles global actions and navigational orientation.

### 15.2.1 Layout Specifications

\* \*\*Dimensions:\*\* Fixed height of \*\*60px\*\*.

\* \*\*Z-Index:\*\* `100` (Stays above all content).

\* \*\*Position:\*\* `fixed`, `top: 0`, `left: 0`, `right: 0`.

\* \*\*Visual Styling:\*\*

\* Background: White (`#FFFFFF`) or Brand Primary (`#2563EB`) depending on theme.

\* Elevation: `shadow-sm` (0 1px 2px 0 rgba(0, 0, 0, 0.05)).

\* Border: 1px solid `gray-200` (bottom).

\* Padding: `0 16px`.

### 15.2.2 Component Structure (Left to Right)

| Section | Element | Interaction & Logic |

| :--- | :--- | :--- |

| \*\*Left\*\* | \*\*Navigation Trigger\*\* | \*\*Conditional Render:\*\*<br>• \*Root Screens (Dashboard):\* Renders \*\*Hamburger Menu Icon\*\* (3 horizontal lines). Tap opens the Navigation Drawer.<br>• \*Child Screens (Animal Profile):\* Renders \*\*Back Arrow\*\*. Tap executes `history.back()`. |

| \*\*Center\*\* | \*\*Context Title\*\* | \*\*Dynamic Content:\*\*<br>• \*Dashboard:\* Displays App Logo + "Dairy Sathi".<br>• \*Lists:\* Displays Screen Title + Count (e.g., "Animals (125)").<br>• \*Details:\* Displays Entity Name (e.g., "Ganga (GJ-101)"). |

| \*\*Right\*\* | \*\*Action Group\*\* | \*\*Fixed Set (Always Visible):\*\*<br>1. \*\*Search (🔍):\*\* Opens full-screen Global Search Overlay.<br>2. \*\*AI Assistant (✨):\*\* Opens AI Chat with \*current screen context\* pre-loaded.<br>3. \*\*Notifications (🔔):\*\* Shows Red Badge with unread alert count. Opens Notification Panel.<br>4. \*\*More Options (⋮):\*\* Opens dropdown for screen-specific actions (e.g., "Export", "Select"). |

### 15.2.3 AI Context Integration

The header's AI Icon is not static. It observes the current route to inject context into the chat session:

\* \*\*Route:\*\* `/animals/:id` → \*\*Context:\*\* "Focus on Animal ID \[id\]".

\* \*\*Route:\*\* `/alerts` → \*\*Context:\*\* "Focus on Alert Management".

\* \*\*Behavior:\*\* Tapping the icon opens the chat sheet with a suggested prompt relevant to that screen (e.g., "Why is Ganga's milk production dropping?").

---

## 15.3 Bottom Navigation Bar

The primary navigation mechanism for rapid switching between high-level operational domains.

### 15.3.1 Layout Specifications

\* \*\*Dimensions:\*\* Fixed height of \*\*56px\*\*.

\* \*\*Position:\*\* `fixed`, `bottom: 0`, `left: 0`, `right: 0`.

\* \*\*Z-Index:\*\* `100`.

\* \*\*Safe Area:\*\* Incorporates `env(safe-area-inset-bottom)` for notched devices.

\* \*\*Visual Styling:\*\*

\* Background: White (`#FFFFFF`).

\* Border: 1px solid `gray-200` (top).

\* Shadow: `shadow-\[0\_-1px\_2px\_rgba(0,0,0,0.05)\]` (upward shadow).

### 15.3.2 Tab Configuration (5-Tab Layout)

The bar is divided into five equal-width touch targets.

| Position | Label | Icon (Lucide) | Target Route | Badge Logic |

| :--- | :--- | :--- | :--- | :--- |

| \*\*1\*\* | \*\*Home\*\* | `Home` | `/dashboard` | None. |

| \*\*2\*\* | \*\*Animals\*\* | `MessageCircle` (Cow Silhouette) | `/animals` | \*\*Red Dot:\*\* Count of animals with \*Active\* alerts. |

| \*\*3\*\* | \*\*Events\*\* | `Calendar` | `/events` | \*\*Number Badge:\*\* Sum of today's events + overdue alerts. |

| \*\*4\*\* | \*\*Finance\*\* | `Banknote` (₹) | `/finance` | None. |

| \*\*5\*\* | \*\*AI\*\* | `Bot` / `Sparkles` | `/ai-chat` | \*\*Pulse Animation:\*\* Triggered when Proactive Insights are generated. |

### 15.3.3 Visual States & Interaction

\* \*\*Inactive State:\*\*

\* Icon: Outlined (`stroke-width: 2px`), Color: `gray-500` (`#6B7280`).

\* Label: Regular weight, Color: `gray-500`.

\* \*\*Active State:\*\*

\* Icon: Filled, Color: `primary-600` (`#2563EB`).

\* Label: Bold weight, Color: `primary-600`.

\* Background: Subtle circular highlight (optional).

\* \*\*Feedback:\*\*

\* \*\*Haptic:\*\* Light vibration (10ms) on tap.

\* \*\*Animation:\*\* Icon scales down to `0.95x` and springs back on press.

---

## 15.4 Hamburger Menu (Side Navigation Drawer)

Provides hierarchical access to the complete application feature set, reports, and configuration. It is designed to handle deep navigation without cluttering the main interface.

### 15.4.1 Drawer Specifications

\* \*\*Dimensions:\*\* Width: \*\*280px\*\* (Mobile) / \*\*320px\*\* (Tablet). Height: 100%.

\* \*\*Animation:\*\* Slide-in from \*\*Left\*\* (Duration: 200ms, Easing: `ease-in-out`).

\* \*\*Backdrop:\*\* Black overlay at 50% opacity. Tapping backdrop or swiping left closes drawer.

\* \*\*Interaction:\*\* Tapping a parent category expands/collapses it (Accordion style).

### 15.4.2 Profile Header (Sticky Top)

A non-collapsible section at the top of the drawer for immediate context.

\* \*\*Content:\*\*

\* \*\*Farm Photo:\*\* 64x64px circular image (or default placeholder).

\* \*\*Farm Name:\*\* Text `lg` bold (`text-gray-900`).

\* \*\*Owner Name:\*\* Text `sm` (`text-gray-500`).

\* \*\*Location:\*\* District, State.

\* \*\*Action:\*\* "Edit Profile" link (navigates to Settings > Farm Profile).

### 15.4.3 Menu Structure (10 Major Sections)

The menu is optimized into 10 high-level items to prevent scroll fatigue.

1. \*\*Dashboard:\*\* (Single) Navigates to `/dashboard`.

2. \*\*Animals Management:\*\* (Single) Navigates to `/animals`.

3. \*\*Breeding Records\*\* (Collapsible):

\* Heat Tracking

\* Artificial Insemination

\* Pregnancy Records

\* Calving Records

4. \*\*Health Records\*\* (Collapsible):

\* Vaccinations

\* Dewormings

\* Dehorning (Cow only)

\* Health Issues (Treatments)

5. \*\*Production & Milk\*\* (Collapsible):

\* Milk Records (Bi-Monthly)

\* Production Analytics

6. \*\*Financial\*\* (Collapsible):

\* All Transactions (Ledger)

\* Financial Reports

7. \*\*Reports & Analytics\*\* (Collapsible):

\* Farm Overview

\* Health Management

\* Financial Summary

8. \*\*Settings\*\* (Optimized - 3 Quick Links):

\* \*\*All Settings:\*\* Navigates to main Settings screen (17 categories).

\* \*\*Language:\*\* Quick toggle (Gujarati/Hindi/English).

\* \*\*Backup:\*\* Direct link to Backup & Restore.

9. \*\*Help & Support\*\* (Collapsible):

\* User Guide (Offline cached)

\* FAQ

\* Contact Support

10. \*\*About & Legal\*\* (Footer):

\* App Version (e.g., "v11.4.6")

\* Privacy Policy link

\* Terms of Service link

### 15.4.4 Footer Section

\* \*\*Position:\*\* Pinned to bottom of drawer content.

\* \*\*Elements:\*\*

\* \*\*Logout Button:\*\* Red text/icon. Triggers confirmation dialog.

\* \*\*Sync Status:\*\* Small indicator ("Last synced: 2m ago").

---

## 15.5 Navigation Logic & Routing

### 15.5.1 Breadcrumb Handling

While visual breadcrumbs are minimal (shown in the Header Center text), the router maintains a strict history stack.

\* \*\*Deep Linking:\*\* If a user opens the app via a URL like `/animals/123/vaccinations`, the Back button correctly navigates to `/animals/123` (Profile) -> `/animals` (List) -> `/dashboard`.

### 15.5.2 Active State Resolution

\* The logic determines the "Active" state of Bottom Nav items based on the root path segment.

\* \*Example:\* Browsing `/animals/123/breeding/add-heat` keeps the \*\*Animals\*\* tab active because the root segment is `/animals`.

### 15.5.3 Accessibility (A11y)

\* \*\*Focus Management:\*\* Opening the Hamburger menu traps focus within the drawer. Closing it restores focus to the Menu Trigger button.

\* \*\*ARIA Labels:\*\*

\* `aria-label="Main Navigation"` for Bottom Nav.

\* `aria-current="page"` for the active link.

\* `aria-expanded` states for collapsible menu items.

\* \*\*Touch Targets:\*\* All clickable list items in the drawer are minimum \*\*48px height\*\*.

## Prompt:

# 16. Dashboard Layout & Widgets

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core UI / Feature Hub

\*\*Design Philosophy:\*\* "Field-First" Information Density (High visibility in sunlight, large touch targets)

\*\*Data Source:\*\* Local IndexedDB (with Query Caching)

---

## 16.1 Architectural Overview & Purpose

The Dashboard serves as the central command center for the Dairy Sathi application. It is designed not merely as a navigation menu, but as a \*\*decision support interface\*\*, providing the farmer with immediate visibility into the farm's operational health, urgent tasks, and financial status.

### 16.1.1 Core Objectives

1. \*\*Immediate Situational Awareness:\*\* Answer "What do I need to do right now?" within 2 seconds of app launch.

2. \*\*Performance Priority:\*\* Render in < 300ms using cached data from `IndexedDB`, ensuring instant access even on budget devices.

3. \*\*Customizability:\*\* Adapt to different farm sizes (5 vs. 50 animals) via view modes (Standard/Compact).

4. \*\*Offline Resilience:\*\* Fully functional without network; displays "Last synced" timestamp to indicate data currency.

### 16.1.2 Layout Strategy

\* \*\*Structure:\*\* Vertical scrolling single-column layout (Mobile) / 3-column grid (Desktop).

\* \*\*Hierarchy:\*\* Ordered by urgency (Alerts/Tasks first) followed by analytical trends.

\* \*\*Visual Language:\*\* Uses the "Sunlight Mode" high-contrast palette (White background, #111827 Text) with semantic color coding for status indicators.

---

## 16.2 Fixed Header Configuration

The Dashboard utilizes the universal application header but with context-specific configurations.

\* \*\*Left Section:\*\* Hamburger Menu Icon (Trigger for Navigation Drawer).

\* \*\*Center Section:\*\*

\* \*\*Title:\*\* "Dairy Sathi"

\* \*\*Subtitle:\*\* Dynamic Greeting (e.g., "Good Morning, Vijay ☀️") based on local device time.

\* \*\*Right Section:\*\*

\* \*\*Search (🔍):\*\* Opens Global Search Overlay.

\* \*\*AI Assistant (✨):\*\* Context-aware. Tapping here pre-loads the prompt "What is the summary of my farm status today?".

\* \*\*Notification Bell:\*\* Shows unread badge count (Systems + Alerts).

---

## 16.3 Section 1: Herd Summary Cards (The "Big 4")

\*\*Purpose:\*\* Provide the highest-level quantitative snapshot of the farm.

\*\*Layout:\*\* 2x2 Grid (Mobile) / 4-Column Row (Tablet/Desktop).

\*\*Interaction:\*\* Entire card is tappable, deep-linking to filtered list views.

| Card Position | Metric Label | Visual Elements | Logic & Data Binding | Target Route |

| :--- | :--- | :--- | :--- | :--- |

| \*\*1 (Top-Left)\*\* | \*\*Total Animals\*\* | \*\*Icon:\*\* Cow Silhouette (Blue)<br>\*\*Value:\*\* Large Integer (3XL) | Count of all records where `status == 'Active'` (excludes Archived). | `/animals` (Filter: Active) |

| \*\*2 (Top-Right)\*\* | \*\*Active Alerts\*\* | \*\*Icon:\*\* Bell<br>\*\*Value:\*\* Large Integer<br>\*\*Color:\*\* Dynamic (Red/Orange/Yellow) | Count of `active` records in `alerts` table.<br>\*\*Color Logic:\*\* Red if ANY urgent exists; otherwise Orange; else Yellow. | `/alerts` |

| \*\*3 (Bottom-Left)\*\* | \*\*Due Today\*\* | \*\*Icon:\*\* Calendar (Orange)<br>\*\*Value:\*\* Large Integer | Count of alerts/events where `due\_date == current\_date`. | `/alerts` (Filter: Due Today) |

| \*\*4 (Bottom-Right)\*\* | \*\*Month Status\*\* | \*\*Icon:\*\* Money/Trend<br>\*\*Value:\*\* Currency (₹)<br>\*\*Color:\*\* Green (Profit) / Red (Loss) | Calculation: `Sum(Income) - Sum(Expense)` for current month.<br>Negative values displayed in Red. | `/finance` |

---

## 16.4 Section 2: Quick Stats (Key Metrics)

\*\*Purpose:\*\* Operational performance indicators showing trends and efficiency.

\*\*Layout:\*\* 3-Column Layout (stacked vertically on very narrow screens <320px).

### 16.4.1 Milk Production Widget

\* \*\*Primary Value:\*\* Total liters produced in current bi-monthly period.

\* \*\*Trend Indicator:\*\* Arrow (↑/↓) and percentage change vs. previous period.

\* \*\*Icon:\*\* Milk Bottle (🥛).

\* \*\*Tap Action:\*\* Navigates to `/milk-records`.

### 16.4.2 Health Compliance Widget

\* \*\*Primary Value:\*\* Percentage (%) of completed health tasks vs. scheduled tasks in rolling 30-day window.

\* \*\*Trend Indicator:\*\* "X alerts resolved" text.

\* \*\*Icon:\*\* Medical Cross (🏥).

\* \*\*Visual:\*\* Circular progress ring (Green if >90%, Yellow 70-90%, Red <70%).

\* \*\*Tap Action:\*\* Navigates to `/health`.

### 16.4.3 Breeding Status Widget

\* \*\*Primary Value:\*\* Count of "Open" animals (Ready to breed).

\* \*\*Secondary Value:\*\* Count of "Pregnant" animals.

\* \*\*Icon:\*\* Heart (❤️).

\* \*\*Tap Action:\*\* Navigates to `/breeding` (Breeding Dashboard).

---

## 16.5 Section 3: Recent Activities Timeline

\*\*Purpose:\*\* Chronological audit trail of farm operations.

\*\*Layout:\*\* Vertical timeline list.

\*\*Limit:\*\* Shows last 6 entries.

### 16.5.1 Entry Component Design

\* \*\*Icon:\*\* 40x40px circle background, color-coded by activity type (Green=Health, Pink=Breeding, Blue=Finance).

\* \*\*Primary Text:\*\* Natural language description (e.g., "Ganga vaccinated with FMD"). Animal name is bolded.

\* \*\*Secondary Text:\*\* Relative timestamp (e.g., "2 hours ago").

\* \*\*Source Badge:\*\* Small indicator if `entry\_method` was "VOICE", "OCR", or "AUTO".

### 16.5.2 Footer Action

\* \*\*Button:\*\* "View All Activities".

\* \*\*Action:\*\* Navigates to Screen 4 (Show All Activities).

---

## 16.6 Section 4: Alerts & Reminders (Priority Feed)

\*\*Purpose:\*\* The actionable "To-Do" list for the farmer.

\*\*Layout:\*\* Vertical stack of cards.

\*\*Limit:\*\* Maximum 6 items (configurable 3-10).

### 16.6.1 Sorting Logic (Critical)

The display order is strictly enforced by the following hierarchy:

1. \*\*Priority:\*\* Red (Overdue) > Orange (Due Today) > Yellow (Upcoming).

2. \*\*Date:\*\* Soonest due date first.

3. \*\*Type:\*\* Biological urgency (Calving > Health > Breeding > Admin).

### 16.6.2 Alert Card Specification

\* \*\*Visual Indicator:\*\* Left-border strip (4px wide) matching priority color.

\* \*\*Header:\*\* Alert Title + Animal Name (e.g., "Vaccination Due - Ganga").

\* \*\*Body:\*\* Context text (e.g., "12 days overdue").

\* \*\*Actions:\*\*

\* \*\*Quick Action Button (⚡):\*\* Opens the specific form (e.g., Vaccination Form) with animal pre-selected.

\* \*\*Snooze Button (🕒):\*\* Opens snooze modal.

\* \*\*Swipe Gesture:\*\* Swipe Right to Dismiss (if allowed by alert type), Swipe Left to Snooze.

---

## 16.7 Section 5: AI Insights (Proactive Intelligence)

\*\*Purpose:\*\* Surface non-obvious patterns and recommendations generated by the Gemini API.

\*\*Visibility:\*\* Dynamic (Hidden if no insights available).

\*\*Layout:\*\* Horizontal scrolling cards (Carousel).

### 16.7.1 Card Types

1. \*\*Performance Insight:\*\* "Ganga is your top performer. Milk production up 12%."

2. \*\*Action Needed:\*\* "3 animals due for vaccination next week. Schedule vet?"

3. \*\*Opportunity:\*\* "Feed costs are 40% above regional average. View optimization tips."

### 16.7.2 Interaction

\* \*\*Dismiss (X):\*\* Removes insight from view.

\* \*\*Action Button:\*\* Deep link to relevant report or tool (e.g., "View Report").

\* \*\*Visual:\*\* "Sparkle" icon in header to denote AI origin.

---

## 16.8 Section 6: Upcoming Events (Calendar Preview)

\*\*Purpose:\*\* Planning view for the next 7 days.

\*\*Layout:\*\* Mini-Calendar strip or Condensed List.

### 16.8.1 Visualization

\* \*\*Header:\*\* "Next 7 Days".

\* \*\*Display:\*\* Horizontal strip of dates.

\* \*\*Indicators:\*\*

\* \*\*Blue Dot:\*\* Scheduled event exists.

\* \*\*Red Dot:\*\* Urgent deadline.

\* \*\*Circle:\*\* Indicates "Today".

\* \*\*Detail View:\*\* Tapping a date expands a small accordion list of events for that specific day below the strip.

---

## 16.9 Dashboard Customization (Settings Integration)

Users can configure the dashboard via \*\*Settings > Dashboard Preferences\*\*.

### 16.9.1 View Modes

\* \*\*Standard (Default):\*\* Full spacing, all sections visible.

\* \*\*Compact:\*\* Reduced padding, smaller font size, higher information density (good for 50+ animals).

\* \*\*Analytics Focus:\*\* Prioritizes charts/graphs over lists.

### 16.9.2 Visibility Toggles

Users can toggle visibility for:

\* Herd Count Cards

\* Fertility Summary

\* Alerts & Reminders

\* Recent Activities

\* Quick Navigation Buttons (Note: Hidden by default in V11.4.6, replaced by Context-Aware FAB).

---

## 16.10 Data Refresh & Caching Strategy

To meet the <300ms render target, the dashboard relies heavily on the `query\_cache`.

\* \*\*Cache Strategy:\*\* Stale-While-Revalidate.

\* \*\*Initial Render:\*\* Loads immediately from `query\_cache` (IndexedDB).

\* \*\*Background Update:\*\* Checks for changes.

\* \*Triggers:\* New record addition, Alert dismissal, Sync completion.

\* \*Frequency:\* Auto-refresh every minute (foreground).

\* \*\*Pull-to-Refresh:\*\* Swipe down gesture triggers a forced recalculation of stats and a cloud sync attempt.

## 16.11 Empty State (Onboarding)

When `total\_animals == 0`:

\* \*\*Hero Image:\*\* Friendly farm illustration.

\* \*\*Title:\*\* "Welcome to Dairy Sathi!"

\* \*\*Primary Action:\*\* Large CTA button "Add Your First Animal".

\* \*\*Secondary Action:\*\* "Import Data".

\* \*\*Hidden Sections:\*\* Alerts, Activities, and Stats sections are hidden to reduce noise until data exists.

## Prompt:

# 17. Global & Contextual Search System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Core Engine:\*\* `MiniSearch` (Client-Side In-Memory) with Transliteration

\*\*Architectural Goal:\*\* <50ms query latency on low-end devices without network dependency.

---

## 17.1 Architectural Overview

The search system is architected as a \*\*Local-First Search Engine\*\*. Unlike traditional web apps that query a server, Dairy Sathi builds and maintains a lightweight, full-text search index entirely within the user's device memory and `IndexedDB`. This ensures instant results regardless of connectivity and eliminates search-related API costs.

### 17.1.1 Core Components

\* \*\*Search Library:\*\* \*\*MiniSearch (v6.0+)\*\*. Selected for its small footprint (\~6KB gzipped), zero dependencies, and ability to handle prefix search and fuzzy matching.

\* \*\*Persistence Layer:\*\* The serialized search index is stored in the `search\_index` table in `IndexedDB`. It is loaded into memory (`RAM`) upon application launch to ensure sub-50ms query times.

\* \*\*Linguistic Engine:\*\* \*\*`transliteration` npm package (2KB)\*\*. Provides cross-script capabilities, allowing users to type in English ("Ganga") and find records stored in Gujarati ("ગંગા") or Hindi ("गंगा").

---

## 17.2 Search Scope & Indexing Strategy

The system maintains a unified index covering all major entities, allowing for a "Spotlight-style" global search, while also supporting scoped contextual searches.

### 17.2.1 Global Search Scope (Header)

Accessible via the magnifying glass icon in the Global Header. Queries the entire index across:

1. \*\*Animals:\*\* Name, Tag Number (Partial/Exact), Breed, Species, Group.

2. \*\*Breeding Records:\*\* Heat dates, AI Bull names, Technician names, Calving outcomes.

3. \*\*Health Records:\*\* Condition names (e.g., "Mastitis"), Vaccine names, Medicine brands.

4. \*\*Financials:\*\* Transaction categories, descriptions, amounts, vendor names.

5. \*\*Alerts:\*\* Alert types, animal tags involved.

6. \*\*Activity Log:\*\* User notes, descriptions, timestamps.

### 17.2.2 Contextual Search Scopes

Specific modules implement filtered views of the global index:

\* \*\*Animal List:\*\* Restricted to `type: 'animal'`. Supports filtering by Status, Gender, and Production Stage.

\* \*\*Financial Dashboard:\*\* Restricted to `type: 'transaction'`. Supports amount range queries (e.g., "> 5000") and date parsing.

\* \*\*Health Register:\*\* Restricted to `type: 'health'`. Prioritizes disease names and medicine batches.

### 17.2.3 Indexing Logic & Tokenization

To support the linguistic reality of rural Gujarat, the indexer employs a custom tokenization pipeline:

1. \*\*Normalization:\*\* Converts text to lowercase; strips special characters (keeping hyphens for Tag IDs like `GJ-101`).

2. \*\*Segmentation:\*\* Splits text on spaces, hyphens, and underscores.

3. \*\*Phonetic Transliteration:\*\*

\* \*\*Input:\*\* "Ganga"

\* \*\*Generated Tokens:\*\* `\["ganga", "ગંગા", "गंगा"\]`

\* \*\*Outcome:\*\* A user typing phonetically in Latin script finds native script records.

---

## 17.3 Input Methods (Multimodal)

The search interface supports three distinct input modalities designed for field conditions.

### 17.3.1 Text Search (Default)

\* \*\*Behavior:\*\* Real-time filtering (Debounced 300ms).

\* \*\*Minimum Query:\*\* 2 characters.

\* \*\*Matching:\*\* Prefix matching (default) + Fuzzy matching (Edit distance = 1) to handle typos in animal names.

### 17.3.2 Voice Search (Web Speech API)

\* \*\*Architecture:\*\* Hybrid. Uses device-native ASR (Edge ML) for basic commands; falls back to Google Cloud Speech-to-Text if confidence is low (requires internet).

\* \*\*Workflow:\*\*

1. User taps Microphone icon.

2. Visual pulse indicator ("Listening...").

3. User speaks (e.g., "Ganga vaccination").

4. Speech transcribed to text -> injected into search field -> auto-executed.

\* \*\*Language Support:\*\* Auto-detects between English, Hindi, and Gujarati based on device settings.

### 17.3.3 QR/Barcode Scanner

\* \*\*Hardware Access:\*\* `navigator.mediaDevices.getUserMedia`.

\* \*\*Target:\*\* Ear tags with printed QR/Barcodes.

\* \*\*Workflow:\*\*

1. User taps Camera icon.

2. Camera overlay opens with viewfinder guide.

3. System scans code.

4. \*\*Direct Action:\*\* If the code matches a Tag Number, the app navigates \*directly\* to that Animal Profile, bypassing the results list.

---

## 17.4 User Interface Specifications

### 17.4.1 Global Search Overlay

\* \*\*Presentation:\*\* Full-screen modal (Mobile) / Large Dropdown (Desktop).

\* \*\*Header:\*\*

\* Large input field (Auto-focused).

\* Mode toggles (Keyboard / Mic / Camera).

\* "Cancel" button.

\* \*\*Empty State (Zero Query):\*\*

\* \*\*Recent Searches:\*\* Last 10 queries stored in `localStorage`, timestamped.

\* \*\*Quick Shortcuts:\*\* "Pregnant Animals", "Vaccination Due", "High Priority Alerts".

\* \*\*Help Text:\*\* "Search by Name, Tag (GJ-101), or Activity".

### 17.4.2 Auto-Suggestions (Type-Ahead)

Appears below input after 2 characters are typed.

1. \*\*Animal Matches:\*\* Icon + "Name (Tag)" + Species.

2. \*\*Common Terms:\*\* "Mastitis", "FMD Vaccine", "Milk Sale".

3. \*\*Query Completion:\*\* Completes partial phrases (e.g., user types "vac" -> suggests "vaccination records").

### 17.4.3 Search Results Layout

Results are grouped by category to prevent data clutter:

1. \*\*Animals Group:\*\* Shows first 3 matches. Animal cards include status chips (e.g., "Pregnant").

2. \*\*Records Group:\*\* Shows matching events (e.g., "Heat recorded - Nov 12").

3. \*\*Financial Group:\*\* Shows matching transactions.

4. \*\*"View All" Link:\*\* Expands a category if >3 matches exist.

---

## 17.5 Advanced Filtering Logic

The search system integrates with the filter panel to allow complex queries.

\* \*\*Logic:\*\* `Search Query (Text)` \*\*AND\*\* `Active Filters`.

\* \*\*Filter Panel Options:\*\*

\* \*\*Content Type:\*\* Animals, Breeding, Health, Financial, Alerts.

\* \*\*Date Range:\*\* Presets (Today, Last Month) + Custom Picker.

\* \*\*Status:\*\* Active vs. Archived.

\* \*\*Cost Range:\*\* Slider (₹0 - ₹5000).

\* \*\*UX:\*\* Active filters appear as dismissible chips below the search bar (e.g., `\[Type: Cow\] \[Status: Pregnant\]`).

---

## 17.6 Performance & Index Management

### 17.6.1 Performance Budgets

\* \*\*Query Execution:\*\* < 50ms (for 1,000 records).

\* \*\*Results Rendering:\*\* < 200ms (using `react-window` virtualization).

\* \*\*Index Load Time:\*\* < 500ms (on cold start).

### 17.6.2 Index Lifecycle

\* \*\*Creation:\*\* Built on first launch from IndexedDB data.

\* \*\*Updates (Incremental):\*\* When a record is created/updated/deleted, the index is patched in real-time (no full rebuild required).

\* \*\*Rebuilds (Full):\*\* Triggered if `app\_version` changes or via \*Settings > Advanced > Rebuild Search Index\* (troubleshooting).

\* \*\*Memory Management:\*\* The search index is garbage collected when the search overlay is closed to free up RAM on low-end devices.

### 17.6.3 Caching

\* \*\*Result Cache:\*\* Search results for identical queries are cached in memory for \*\*5 minutes\*\* to support rapid back-and-forth navigation.

---

## 17.7 Accessibility (WCAG 2.1 AA)

\* \*\*Keyboard Nav:\*\* Arrow keys navigate suggestions; Enter selects.

\* \*\*Screen Readers:\*\*

\* Search input has `aria-label="Global Search"`.

\* Results region has `aria-live="polite"` to announce "Found X results" dynamically.

\* \*\*Focus Management:\*\* Trap focus within overlay; return focus to trigger icon on close.

\* \*\*Visuals:\*\* High contrast borders for input fields; distinct focus states.

## Prompt:

# 18. Context-Aware Floating Action Button (FAB)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Primary Action Trigger / Global Navigation Element

\*\*Design Philosophy:\*\* "Thumb-Zone" Accessibility with Contextual Intelligence

\*\*Related Systems:\*\* Navigation Structure, Quick Actions System, Settings Module

---

## 18.1 Architectural Overview & Purpose

The \*\*Context-Aware Floating Action Button (FAB)\*\* serves as the primary "action initiation point" for the application. Unlike static FABs that perform a single function (e.g., "Add New"), the Dairy Sathi FAB utilizes an intelligent context-detection engine to predict the user's intent based on the currently active screen.

This system resolves the conflict between the need for deep functionality (12+ types of records) and the constraints of a mobile screen, providing instant access to the most relevant action while retaining a fallback mechanism to access the full suite of tools.

### 18.1.1 Core Behaviors

1. \*\*Adaptive Iconography:\*\* The button visually transforms to match the active module (e.g., displaying a "Syringe" icon when viewing Vaccination Records).

2. \*\*Smart Routing:\*\* Tapping the button routes directly to the specific data entry form relevant to the current view, bypassing intermediate menus.

3. \*\*Universal Fallback:\*\* A long-press gesture acts as a "super key," overriding context to display the full global Quick Actions menu from anywhere.

---

## 18.2 Visual Specifications

### 18.2.1 Dimensions & Styling

\* \*\*Shape:\*\* Perfectly circular.

\* \*\*Size Options:\*\*

\* \*\*Standard:\*\* 56px × 56px (Default).

\* \*\*Large (Accessibility Mode):\*\* 64px × 64px (Configurable via Settings).

\* \*\*Background:\*\* Primary Brand Color (Blue 600 - `#2563EB`) with a subtle radial gradient for depth.

\* \*\*Icon:\*\* White (`#FFFFFF`), centered, 24px × 24px standard size.

\* \*\*Elevation:\*\* High elevation (Shadow-6dp) to float distinctly above scrolling content.

\* \*Resting:\* 6dp shadow.

\* \*Pressed:\* 12dp shadow (visual feedback).

### 18.2.2 Positioning (Fixed)

The FAB maintains a fixed position relative to the viewport, floating above all content layers including the Bottom Navigation Bar.

\* \*\*Vertical Offset:\*\* 72px from the bottom edge of the screen.

\* \*Rationale:\* This places the FAB 16px clear above the 56px Bottom Navigation Bar, preventing accidental tab switches.

\* \*\*Horizontal Offset:\*\* 16px from the right screen edge (Default).

\* \*Left-Handed Mode:\* Configurable to 16px from the left screen edge.

\* \*\*Z-Index:\*\* `99`. Positioned below the Global Header (`100`) and Overlays, but above standard page content.

### 18.2.3 Animations & Transitions

\* \*\*Entrance:\*\* Smooth slide-up from the bottom upon screen load (`300ms`, `ease-out`).

\* \*\*Context Switch:\*\* When navigating between screens, the FAB does not disappear. Instead, the icon rotates (`180deg`) and morphs into the new symbol (`200ms` transition).

\* \*\*Scroll Behavior:\*\* The FAB remains visible during scrolling; it does \*not\* retract or hide, ensuring action availability at all times.

---

## 18.3 Context-Aware Logic Matrix

The FAB listens to the active route path via the Router. Based on the path, it dynamically assigns the icon and single-tap click handler.

| Screen Context | Route Path | FAB Icon | Single Tap Action |

| :--- | :--- | :--- | :--- |

| \*\*Dashboard (Home)\*\* | `/dashboard` | \*\*Plus (➕)\*\* | Opens \*\*Quick Actions Overlay Menu\*\* (Full Grid). |

| \*\*Animals List\*\* | `/animals` | \*\*Plus + Cow\*\* | Opens \*\*Add New Animal\*\* form directly. |

| \*\*Heat Register\*\* | `/breeding/heat` | \*\*Flame (🔥)\*\* | Opens \*\*Add Heat Record\*\* form. |

| \*\*AI Records\*\* | `/breeding/ai` | \*\*Syringe (💉)\*\* | Opens \*\*Add Artificial Insemination\*\* form. |

| \*\*Calving Records\*\* | `/breeding/calving` | \*\*Calf (🐄)\*\* | Opens \*\*Record Calving\*\* form. |

| \*\*Vaccination List\*\* | `/health/vaccine` | \*\*Syringe + Drop\*\* | Opens \*\*Add Vaccination\*\* form. |

| \*\*Deworming List\*\* | `/health/deworm` | \*\*Pill (💊)\*\* | Opens \*\*Add Deworming\*\* form. |

| \*\*Dehorning List\*\* | `/health/dehorn` | \*\*Knife/Horn\*\* | Opens \*\*Record Dehorning\*\* form. |

| \*\*Health Records\*\* | `/health/treatments` | \*\*Medical Cross (🏥)\*\* | Opens \*\*Add Health Record\*\* form. |

| \*\*Financial List\*\* | `/finance/\*` | \*\*Currency (₹)\*\* | Opens \*\*Add Transaction\*\* form (requires Type selection). |

| \*\*Milk Records\*\* | `/production/milk` | \*\*Milk Bottle (🥛)\*\* | Opens \*\*Record Milk Production\*\* form. |

| \*\*Animal Profile\*\* | `/animals/:id` | \*\*Vertical Dots (⋮)\*\* | Opens \*\*Contextual Actions Menu\*\* pre-filtered for that specific animal. |

| \*\*Reports/Settings\*\* | `/reports`, `/settings` | \*\*Plus (➕)\*\* | Opens \*\*Quick Actions Overlay Menu\*\* (Fallback). |

---

## 18.4 Interaction Patterns

To maximize utility, the FAB supports two distinct interaction modes differentiated by press duration.

### 18.4.1 Single Tap (Primary Action)

\* \*\*Trigger:\*\* Rapid press and release (< 500ms).

\* \*\*Feedback:\*\* Visual ripple effect confined to the circle; button scales down to 95%.

\* \*\*Action:\*\* Executes the context-specific action defined in the Logic Matrix above.

\* \*Example:\* User is on the "Vaccination List" -> Tap -> "Add Vaccination Form" opens immediately.

### 18.4.2 Long Press (Universal Override)

\* \*\*Trigger:\*\* Press and hold for > 1 second.

\* \*\*Feedback:\*\* Medium Haptic Vibration (50ms pulse); button scales up to 105%.

\* \*\*Action:\*\* Overrides the specific context and forces the \*\*Quick Actions Overlay Menu\*\* to open.

\* \*Use Case:\* User is on the "Vaccination List" but suddenly remembers they need to record a "Heat" event. Instead of navigating back to Home, they long-press the FAB to access the Heat form directly.

---

## 18.5 Quick Actions Overlay Menu

When triggered (via Dashboard Tap or Long Press), the FAB expands into a full-screen modal overlay that provides access to the complete suite of data entry tools.

### 18.5.1 Layout & Structure

\* \*\*Backdrop:\*\* Full-screen semi-transparent dark overlay (60% opacity black) with a background blur effect. Tapping the backdrop closes the menu.

\* \*\*Container:\*\* A centered grid floating in the middle of the screen (or anchored bottom-right on tablets).

\* \*\*Grid Configuration:\*\*

\* \*\*Mobile:\*\* 3 Columns × 4 Rows (12 items).

\* \*\*Tablet:\*\* 4 Columns × 3 Rows.

### 18.5.2 Action Card Design

Each of the 12 items is presented as a tappable card:

\* \*\*Icon:\*\* Large (32px) centered icon.

\* \*\*Label:\*\* Concise text label (1-2 words) below the icon.

\* \*\*Dimensions:\*\* 80px × 80px touch target.

\* \*\*Spacing:\*\* 8px gap between cards.

\* \*\*Styling:\*\* White/Off-white background, rounded corners (12px), high contrast text.

### 18.5.3 The 12 Standard Actions

1. \*\*Record Heat\*\* (🔥)

2. \*\*Add Insemination\*\* (💉)

3. \*\*Record Calving\*\* (🐄)

4. \*\*Add Vaccination\*\* (💉)

5. \*\*Add Deworming\*\* (💊)

6. \*\*Record Dehorning\*\* (🔪)

7. \*\*Add Health Record\*\* (🏥)

8. \*\*Add New Animal\*\* (➕)

9. \*\*Add Income\*\* (💰) – \*Pre-selects "Income"\*

10. \*\*Add Expense\*\* (💸) – \*Pre-selects "Expense"\*

11. \*\*Add Milk Production\*\* (🥛) – \*Farm Level\*

12. \*\*Add Individual Milk\*\* (🥛) – \*Optional Feature\*

### 18.5.4 Footer & Controls

\* \*\*Close Button:\*\* A prominent "X" icon at the top-right or bottom-center.

\* \*\*Customize Link:\*\* A text link ("Customize Menu") at the bottom of the grid that deep-links to the \*Quick Actions Customization\* settings page.

---

## 18.6 Customization & Configuration

The FAB system is highly configurable to accommodate left-handed users, accessibility needs, and workflow preferences. Settings are located at \*\*Settings > Dashboard Preferences > FAB Settings\*\*.

### 18.6.1 Layout Options

\* \*\*Horizontal Position:\*\*

\* \*Right (Default):\* Standard Android placement.

\* \*Left:\* Mirrors position to the bottom-left corner for left-handed ergonomics.

\* \*\*Size Scaling:\*\*

\* \*Normal:\* 56px (Standard).

\* \*Large:\* 64px (For users with motor impairments or visual needs).

### 18.6.2 Behavior Options

\* \*\*Context Awareness Toggle:\*\*

\* \*ON (Default):\* Icon changes per screen; Single tap creates specific record.

\* \*OFF:\* Icon remains a static "Plus"; Single tap always opens the full Quick Actions Menu (consistent behavior preference).

\* \*\*Haptic Feedback:\*\* Toggle ON/OFF for vibration on press.

### 18.6.3 Menu Customization

Users can curate the 12 items in the Quick Actions Menu:

\* \*\*Reorder:\*\* Drag-and-drop interface to move frequently used actions to the bottom (easier reach).

\* \*\*Visibility:\*\* Checkbox toggles to hide unused actions (e.g., if a farm only has cows, they might hide "Dehorning" if not practiced). \*Constraint: Minimum 3 actions must remain visible.\*

---

## 18.7 Accessibility Compliance

\* \*\*Screen Readers:\*\* The FAB is tagged with a dynamic `aria-label` that updates based on context.

\* \*Example:\* On the Dashboard, it reads "Open Quick Actions Menu". On the Animal List, it reads "Add New Animal".

\* \*\*Focus Management:\*\* When the Quick Actions Overlay opens, focus is trapped within the modal until dismissed.

\* \*\*Keyboard Navigation:\*\*

\* The FAB is the last element in the page tab order (before the footer).

\* Pressing `Enter` triggers the primary action.

\* Pressing `Shift+Enter` (or a specific hotkey like `c`) triggers the Long-Press override.

\* \*\*Contrast:\*\* The White icon on Blue-600 background meets WCAG AA contrast ratio standards (4.5:1).

## Prompt:

# 19. Quick Actions Customization System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* User Configuration / UI State Management

\*\*Architectural Role:\*\* Personalization Engine for High-Frequency Workflows

\*\*Related Systems:\*\* Navigation Structure, Floating Action Button (FAB), User Preferences Schema

---

## 19.1 System Overview & Objectives

The Quick Actions Customization System empowers farmers to tailor the primary data entry interfaces of the application to match their specific operational rhythms. Recognizing that a breeding-focused farm has different daily needs than a fattening farm, this system allows the modification of the "Quick Actions Menu" accessed via the Floating Action Button (FAB) and context menus.

### 19.1.1 Core Capabilities

1. \*\*Visibility Control:\*\* Users can toggle specific actions ON/OFF to declutter the interface.

2. \*\*Priority Reordering:\*\* Users can drag-and-drop actions to prioritize frequently used tasks.

3. \*\*Context Propagation:\*\* Customizations apply globally to the Dashboard FAB overlay and adaptively to Animal Profile context menus.

4. \*\*Sync Persistence:\*\* Preferences are stored locally in `IndexedDB` and synced to Firebase, ensuring consistent layouts across all user devices.

---

## 19.2 Action Repository (Standard Definitions)

The system maintains a registry of 12 immutable action definitions. These are the primitive units available for customization.

| ID | Action Label | Icon (Lucide) | Target Route | Context-Aware Behavior |

| :--- | :--- | :--- | :--- | :--- |

| `record\_heat` | \*\*Record Heat\*\* | `Flame` (🔥) | `/breeding/heat/new` | Pre-fills animal if triggered from Profile. |

| `add\_ai` | \*\*Add Insemination\*\* | `Syringe` (💉) | `/breeding/ai/new` | Pre-fills animal; Validates female/age. |

| `record\_calving` | \*\*Record Calving\*\* | `Milk` (as Calf 🐄) | `/breeding/calving/new` | Pre-fills mother; Checks pregnancy status. |

| `add\_vaccine` | \*\*Add Vaccination\*\* | `Syringe` (drop) | `/health/vaccine/new` | Pre-fills animal. |

| `add\_deworm` | \*\*Add Deworming\*\* | `Pill` (💊) | `/health/deworm/new` | Pre-fills animal. |

| `record\_dehorn` | \*\*Record Dehorning\*\* | `Scissors` (🔪) | `/health/dehorn/new` | Only valid for calves < 6 months. |

| `add\_health` | \*\*Add Health Record\*\* | `Cross` (🏥) | `/health/treatment/new` | Pre-fills animal. |

| `add\_animal` | \*\*Add New Animal\*\* | `Plus` (➕) | `/animals/new` | N/A (Always creates new). |

| `add\_income` | \*\*Add Income\*\* | `Banknote` (💰) | `/finance/new?type=income` | Pre-selects "Income" tab. |

| `add\_expense` | \*\*Add Expense\*\* | `Banknote` (💸) | `/finance/new?type=expense` | Pre-selects "Expense" tab. |

| `add\_milk\_farm` | \*\*Record Milk (Farm)\*\* | `Milk` (🥛) | `/milk/new/farm` | Opens bi-monthly recording form. |

| `add\_milk\_indiv` | \*\*Individual Milk\*\* | `Milk` (Cow) | `/milk/new/individual` | Hidden if feature disabled in Settings. |

---

## 19.3 Configuration Interface Specification

\*\*Location:\*\* `Settings > Quick Actions Customization`

\*\*Route:\*\* `/settings/quick-actions`

### 19.3.1 Interface Layout

The screen is divided into three functional areas:

1. \*\*Live Preview (Sticky Top):\*\*

\* \*\*Visual:\*\* A scaled-down (0.8x) rendering of the FAB Overlay Menu.

\* \*\*Behavior:\*\* Updates in real-time as the user toggles or reorders items in the list below.

\* \*\*Purpose:\*\* Immediate visual feedback on how the grid layout will appear.

2. \*\*Action List (Draggable Sortable List):\*\*

\* \*\*Component:\*\* Vertical list of cards.

\* \*\*Item Structure:\*\*

\* \*\*Left:\*\* Drag Handle (Six-dot grip icon).

\* \*\*Center:\*\* Icon + Action Label.

\* \*\*Right:\*\* Toggle Switch (iOS style).

\* \*\*Interaction:\*\*

\* \*\*Long Press on Handle:\*\* Initiates drag state. Item lifts (elevation increase) and follows touch.

\* \*\*Tap Toggle:\*\* Changes `isVisible` state. Animated fade of the item in the Preview area.

3. \*\*Footer Actions:\*\*

\* \*\*Reset to Default:\*\* Text button to restore original order and visibility.

\* \*\*Save Changes:\*\* Primary button (though auto-save is implemented, this confirms exit).

### 19.3.2 Interaction Logic

\* \*\*Reordering:\*\* Uses `dnd-kit` or similar library for smooth sorting. Dropping an item updates the `order\_index` in the local state definition.

\* \*\*Hiding Items:\*\* Toggling an item "OFF" does \*\*not\*\* remove it from the configuration list; it visually dims the list item and removes it from the Live Preview.

\* \*\*Disabled State:\*\* If a feature (e.g., Individual Milk) is globally disabled in "Farm Preferences," its toggle in this menu is locked in the "OFF" position with a tooltip explaining why.

---

## 19.4 Business Rules & Validation

To ensure the application remains usable, specific constraints are enforced during customization.

### 19.4.1 Minimum Viability Constraint

\* \*\*Rule:\*\* A minimum of \*\*3 actions\*\* must remain visible at all times.

\* \*\*Logic:\*\* If a user attempts to toggle OFF the 3rd to last item, the system prevents the action and displays a Toast message: \*"At least 3 actions must be visible."\*

\* \*\*Rationale:\*\* Prevents an empty or broken FAB menu state.

### 19.4.2 Context-Aware Fallbacks

\* \*\*Rule:\*\* Customization applies strictly to the \*\*Global Overlay\*\* (triggered by FAB on Dashboard) and the \*\*Long-Press Menu\*\*.

\* \*\*Exception:\*\* Context-specific single taps (e.g., tapping FAB on "Vaccination List" to add a vaccine) are \*\*immutable\*\*. They always open the relevant form, ignoring visibility settings, to ensure the primary function of a specific screen is never broken.

---

## 19.5 Data Persistence & Schema

User preferences are stored in the `user\_preferences` table in `IndexedDB` and synced to the `farmers/{farmer\_id}` document in Firestore.

### 19.5.1 Data Structure

The configuration is stored as an array of objects to maintain order and state.

```json

// Path: user\_preferences.quick\_actions\_config

$$
{ "id": "record\_heat", "isVisible": true, "order": 0 },

{ "id": "add\_ai", "isVisible": true, "order": 1 },

{ "id": "add\_milk\_farm", "isVisible": true, "order": 2 },

{ "id": "add\_expense", "isVisible": false, "order": 3 },

// ... remaining 8 items
$$

```

### 19.5.2 Synchronization Strategy

\* \*\*Local Write:\*\* Updates `IndexedDB` immediately (`ON\_CHANGE`).

\* \*\*Cloud Sync:\*\* Debounced write (2-second delay) to Firestore to prevent excessive writes during drag-and-drop operations.

\* \*\*Conflict Resolution:\*\* Last-Write-Wins. Device-specific preferences are \*\*not\*\* supported for this feature; the layout syncs across all devices to maintain muscle memory for the user.

---

## 19.6 Consumer Components

The configuration defined here is consumed by two primary UI elements.

### 19.6.1 The FAB Overlay (Global)

\* \*\*Filter Logic:\*\* Reads `quick\_actions\_config`, filters where `isVisible === true`.

\* \*\*Sort Logic:\*\* Sorts by `order`.

\* \*\*Layout:\*\* Renders the resulting list in a Grid (3 columns on Mobile, 4 on Tablet).

### 19.6.2 The Animal Profile Context Menu

\* \*\*Adaptation:\*\* This menu uses the same sort order defined in settings but applies a secondary filter: \*\*Sex/Age Relevance\*\*.

\* \*\*Logic:\*\*

1. Get customized list.

2. Filter `isVisible === true`.

3. Filter `isApplicableTo(currentAnimal)`.

\* \*Example:\* Even if "Record Dehorning" is #1 in settings, it will NOT appear in the menu for an Adult Cow, maintaining biological logic over user preference.

---

## 19.7 Accessibility

\* \*\*Drag Handles:\*\* Must support keyboard reordering (Space to lift, Arrow keys to move, Space to drop).

\* \*\*Announcements:\*\* Screen readers must announce "Item moved to position X" during reordering.

\* \*\*Touch Targets:\*\* Toggles and drag handles meet the 48x48px minimum touch target standard.

## Prompt:

# 20. Animal Master & Classification System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Domain Model & State Machine

\*\*Dependencies:\*\* Database Schema (`animals` table), Business Rules Engine, AI Module (Naming)

---

## 20.1 System Overview

The \*\*Animal Master System\*\* serves as the central registry and source of truth for the entire application. It acts as the anchor entity for all operational modules (Breeding, Health, Production, Finance). Unlike static database records, the Animal Master object is dynamic, utilizing a deterministic state machine to automatically transition animals between age categories and production stages based on biological events and temporal progression.

### 20.1.1 Core Taxonomy

The system enforces a strict biological taxonomy to ensure data integrity for breeding logic and reporting.

\* \*\*Primary Keys:\*\*

\* `animal\_id`: Immutable UUID (Firebase Auto-ID).

\* `farmer\_id`: Tenant isolation key.

\* \*\*Biological Constraints:\*\*

\* \*\*Species:\*\* Mutually exclusive (`Cow` vs. `Buffalo`). Determines gestation periods (280 vs. 310 days) and breed lists.

\* \*\*Gender:\*\* Mutually exclusive (`Male` vs. `Female`). Determines available workflow options (e.g., Males cannot have Milk records).

---

## 20.2 Classification & Breed Taxonomy

The system supports a localized list of breeds specific to the Indian subcontinent, with capabilities for custom entry.

### 20.2.1 Species Definition

| Species | Scientific Name | Gestation Period | Dry Period Recommendation |

| :--- | :--- | :--- | :--- |

| \*\*Cow\*\* | \*Bos taurus\* / \*Bos indicus\* | \~280 Days | 60-75 Days |

| \*\*Buffalo\*\* | \*Bubalus bubalis\* | \~310 Days | 90 Days |

### 20.2.2 Breed Registry

Breeds are filtered dynamically based on the selected Species.

\* \*\*Cow Breeds (Native & Exotic):\*\*

\* \*Indigenous:\* Gir, Sahiwal, Red Sindhi, Tharparkar, Kankrej, Rathi.

\* \*Exotic:\* Holstein Friesian (HF), Jersey.

\* \*Cross:\* HF Cross, Jersey Cross.

\* \*\*Buffalo Breeds:\*\*

\* Murrah, Surti, Mehsana, Jaffarabadi, Banni, Nili-Ravi.

---

## 20.3 Age Category Logic (Auto-Calculation)

The system employs a deterministic algorithm to calculate `age\_category` in real-time based on `date\_of\_birth`. This removes the need for manual updates as the animal matures.

### 20.3.1 Calculation Rules Engine

| Age Range | Gender | Calculated Category | Transition Trigger |

| :--- | :--- | :--- | :--- |

| \*\*0 - 6 Months\*\* | Any | \*\*Calf\*\* | Turns 7 months old |

| \*\*7 - 12 Months\*\* | Any | \*\*Weaner\*\* | Turns 13 months old |

| \*\*13+ Months\*\* | Female | \*\*Heifer\*\* | First Calving Event |

| \*\*13 - 24 Months\*\* | Male | \*\*Young Bull\*\* | Turns 25 months old |

| \*\*First Calving\*\* | Female | \*\*Adult (Cow/Buffalo)\*\* | Permanent Status |

| \*\*25+ Months\*\* | Male | \*\*Bull\*\* | Permanent Status |

### 20.3.2 Special Handling: Purchased Animals

For animals purchased without a known DOB, the system enables \*\*Lactation-Based Age Estimation\*\*:

\* \*\*Input:\*\* `Lactation Number` (e.g., 3rd Lactation).

\* \*\*Algorithm:\*\* `(Lactation Count \* Calving Interval) + Age at First Calving`.

\* \*Example:\* 3 Lactations ≈ (3 \* 1.5 years) + 2.5 years = \~7 years old.

\* \*\*Confidence Score:\*\* Marked as `Low` confidence until verified by a farm event (e.g., next calving).

---

## 20.4 Production Status State Machine (Females)

Female animals utilize a multi-state logic system to track their reproductive and productive lifecycle. States can overlap where biologically valid.

### 20.4.1 Valid States

1. \*\*Open:\*\* Not pregnant and past the voluntary waiting period. Ready for breeding.

2. \*\*Pregnant:\*\* Confirmed via PD Test.

3. \*\*Milking:\*\* Currently lactating.

4. \*\*Dry:\*\* Not lactating (resting before calving).

5. \*\*Recently Calved:\*\* Temporary state (Days 0-7 post-calving).

6. \*\*Barren:\*\* Reproductive failure flagged after multiple failed AIs or extended Open period (>120 days).

### 20.4.2 State Transition Logic

\* \*\*Milking ↔ Dry:\*\* Mutually Exclusive.

\* \*Transition:\* Auto-switches to "Dry" when `Dry Period Alert` (Phase 3) is confirmed.

\* \*Transition:\* Auto-switches to "Milking" upon `Calving` record creation.

\* \*\*Pregnant ↔ Open:\*\* Mutually Exclusive.

\* \*Transition:\* Becomes "Pregnant" upon positive `PD Test`.

\* \*Transition:\* Becomes "Open" upon `Calving` or Abortion event.

### 20.4.3 Automatic State Updates

| Event Recorded | Affected Status | New State |

| :--- | :--- | :--- |

| \*\*Calving\*\* | Breeding | \*\*Open\*\* |

| | Production | \*\*Recently Calved\*\* (Day 0-7) → \*\*Milking\*\* |

| \*\*PD Test (+)\*\* | Breeding | \*\*Pregnant\*\* |

| \*\*Dry Date\*\* | Production | \*\*Dry\*\* |

| \*\*Heat/AI\*\* | Breeding | \*\*Open\*\* (Reaffirmed) |

---

## 20.5 Identification System

The system uses a dual-identification strategy to satisfy both government compliance and farmer usability.

### 20.5.1 Primary ID: Ear Tag Number

\* \*\*Format:\*\* Alphanumeric (e.g., `GJ-101`, `1234-5678`).

\* \*\*Constraint:\*\* Globally Unique within the farm scope (Active + Archived).

\* \*\*Immutability:\*\* Locked after creation to prevent data integrity issues with linked QR codes.

\* \*Exception:\* Admin unlock available for typo correction within 24 hours.

\* \*\*Usage:\*\* QR Code generation, official reports, insurance claims.

### 20.5.2 Secondary ID: Animal Name

\* \*\*Format:\*\* Free text (Gujarati/Hindi/English).

\* \*\*Constraint:\*\* Unique only among \*Active\* animals. Names can be reused if the previous holder is Archived.

\* \*\*AI Name Suggestions:\*\*

\* \*Trigger:\* New Animal Form.

\* \*Input:\* Species, Gender, Color.

\* \*Output:\* 5 culturally relevant names (e.g., "Ganga", "Lakshmi") via Gemini API.

\* \*Offline Fallback:\* Local bank of 100 common names.

---

## 20.6 Lifecycle & Status Management

Animals move through a lifecycle state that determines their visibility and interactivity within the app.

### 20.6.1 Status Types

1. \*\*Active:\*\* Fully operational. Appears in Dashboard counts, Alerts, and Dropdowns.

2. \*\*Sold:\*\* Archived. Requires `Sale Price` and `Sale Date`. Auto-generates Income Transaction.

3. \*\*Deceased:\*\* Archived. Requires `Death Date` and `Cause`.

4. \*\*Transferred:\*\* Archived. Moved to another location/farm.

### 20.6.2 Archive Logic

\* \*\*Data Preservation:\*\* Archiving an animal \*\*never\*\* deletes its data.

\* \*\*History:\*\* All Heat, AI, Vaccination, and Milk records remain accessible via the "Archived Animals" view.

\* \*\*Lineage:\*\* Archived animals remain visible as Parents (Mother/Father) in lineage trees.

\* \*\*Restoration:\*\* Animals can be restored to Active status (e.g., if a sale falls through), triggering a prompt to review/reverse any auto-generated financial transactions.

---

## 20.7 Data Integrity & Validation Rules

To prevent "garbage-in, garbage-out," the Animal Master applies strict validation logic (Category A & F from the Validation Framework).

### 20.7.1 Immutable Constraints (Hard Blocks)

\* \*\*Species Lock:\*\* Cannot change Species after creation (would invalidate breed, gestation logic).

\* \*\*Gender Lock:\*\* Cannot change Gender for Adults (would invalidate breeding/milk history).

\* \*\*Future Dates:\*\* Date of Birth, Date of Entry cannot be in the future.

\* \*\*Chronology:\*\* Date of Entry cannot be before Date of Birth.

### 20.7.2 Referential Integrity

\* \*\*Parentage:\*\* `mother\_id` must reference a Female animal; `father\_id` must reference a Male.

\* \*\*Offspring:\*\* Deleting a mother triggers a warning if linked offspring exist in the database.

---

## 20.8 Special Handling: Purchased Animals

Detailed logic to handle animals entering the farm with unknown history.

### 20.8.1 The "Grace Period" (7 Days)

\* \*\*Validation Relaxation:\*\* Strict prerequisite checks (e.g., "Must have AI before Calving") are relaxed for 7 days post-entry.

\* \*\*Fast-Track Setup:\*\*

\* \*\*Pregnant Purchase:\*\* Allows setting status to "Pregnant" and estimating "Expected Calving Date" without a recorded AI. Creates a "Placeholder AI" record marked `is\_grandfathered=true`.

\* \*\*Milking Purchase:\*\* Allows setting status to "Milking" without a recorded Calving. Creates a "Placeholder Calving" record.

### 20.8.2 Grandfathered Records

\* \*\*Definition:\*\* System-generated placeholder records created to support the current status of purchased animals.

\* \*\*Visuals:\*\* Marked with a "Rewind/Backfilled" icon in history timelines.

\* \*\*Analytics:\*\* Excluded from efficiency metrics (e.g., "Services per Conception") to prevent skewing farm performance data.

## Prompt:

# 21. Animal Identification System (Tag + Name)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Identity Management & Validation Logic

\*\*Dependencies:\*\* Animal Master System, AI Module (Gemini), Search Engine (MiniSearch)

\*\*Architectural Goal:\*\* Dual-layer identification ensuring unique traceability (Government/Cooperative compliance) while maintaining farmer-friendly usability (Cultural relevance).

---

## 21.1 Dual-Identification Architecture

The system implements a \*\*Dual-Identification Strategy\*\* to resolve the conflict between formal traceability requirements and the informal, affectionate nature of small-scale dairy farming in India.

### 21.1.1 Primary Identifier: Ear Tag Number (Hard ID)

\* \*\*Role:\*\* The system-of-record identifier. Used for unique database constraints, QR code generation, government reporting, and cooperative integration.

\* \*\*Nature:\*\* Immutable, Globally Unique, Alphanumeric.

\* \*\*Context:\*\* Critical for large herds, insurance claims, and veterinary history.

### 21.1.2 Secondary Identifier: Animal Name (Soft ID)

\* \*\*Role:\*\* The display identifier for UI/UX. Used for voice commands, search, and daily farmer interactions.

\* \*\*Nature:\*\* Mutable, Locally Unique (Active Scope), Multi-script (Gujarati/Hindi/English).

\* \*\*Context:\*\* Critical for user adoption, emotional connection, and ease of use in small herds.

### 21.1.3 Display Formatting Standard

To ensure consistent recognition across the application, a unified display formatter is applied to all UI components (Lists, Headers, Reports, Alerts).

\* \*\*Logic:\*\* `Format = \${Name} + (\${Tag\_Number})`

\* \*\*Example (Standard):\*\* "Ganga (GJ-101)"

\* \*\*Example (No Tag):\*\* "Ganga"

\* \*\*Example (Calf/No Name):\*\* "Calf-01 (GJ-C20)"

---

## 21.2 Ear Tag Number Specification (Primary ID)

### 21.2.1 Data Structure & Constraints

\* \*\*Data Type:\*\* `String`

\* \*\*Length:\*\* Maximum 20 characters.

\* \*\*Allowed Characters:\*\* Uppercase Alphanumeric (`A-Z`, `0-9`) and Hyphens (`-`).

\* \*\*Storage Field:\*\* `animals.tag\_number`

\* \*\*Index:\*\* Unique Index (Compound: `farmer\_id + tag\_number`).

### 21.2.2 Uniqueness Logic (Global Scope)

The Tag Number must be globally unique within the `farmer\_id` scope, covering \*\*ALL\*\* status types.

\* \*\*Scope:\*\* Active + Sold + Deceased + Transferred.

\* \*\*Rationale:\*\* Prevents historical data corruption. If "GJ-101" died in 2023, a new animal cannot be registered as "GJ-101" in 2025, as this would merge breeding/health histories in reports.

\* \*\*Validation:\*\*

\* \*On Blur/Submit:\* Checks `IndexedDB` for exact match.

\* \*Error Message:\* "Tag number \[TAG\] is already assigned to \[Animal Name\] (Status: \[Status\])."

### 21.2.3 Immutability & Editing Rules

To preserve data integrity with external physical tags (QR codes, insurance tags):

\* \*\*Creation:\*\* Editable during the "Add New Animal" process.

\* \*\*Post-Creation:\*\* \*\*Locked\*\*. Read-only in Edit Profile forms.

\* \*\*Correction Workflow:\*\*

\* Editing is restricted to Admin/Support channels or a specific "Correction Flow" requiring re-authentication.

\* \*Warning:\* "Changing the tag number affects all historical records. QR codes printed with the old tag will stop working."

### 21.2.4 QR Code & Barcode Integration

\* \*\*Generation:\*\* The system generates a QR code string based on: `app\_domain/animal/\${animal\_id}`.

\* \*\*Scanning:\*\* The Global Search scanner parses standard QR codes and Barcodes (Code-128).

\* \*\*Action:\*\*

1. Scanner decodes string.

2. System queries `animals` table for matching `tag\_number` OR `animal\_id`.

3. If found: Navigates directly to \*\*Individual Animal Profile\*\*.

4. If not found: Prompts "Tag not found. Add new animal?"

---

## 21.3 Animal Name Specification (Secondary ID)

### 21.3.1 Data Structure & Constraints

\* \*\*Data Type:\*\* `String`

\* \*\*Length:\*\* 2 - 50 characters.

\* \*\*Allowed Characters:\*\* Unicode (Supports Gujarati `ગુજરાતી`, Hindi `हिन्दी`, English).

\* \*\*Storage Field:\*\* `animals.name`

\* \*\*Index:\*\* Non-Unique Index (for Search).

### 21.3.2 Uniqueness Logic (Active Scope)

\* \*\*Scope:\*\* \*\*Active Animals Only\*\*.

\* \*\*Rationale:\*\* Farmers often reuse names of favorite animals after they pass away. "Ganga" (Active) cannot coexist with another "Ganga" (Active), but can exist if the previous "Ganga" is (Deceased).

\* \*\*Validation:\*\* Checks `IndexedDB` for `name + status='Active'`.

### 21.3.3 AI-Powered Name Suggestions

To assist farmers with culturally appropriate naming, especially for new calves, an AI suggestion engine is integrated into the "Add Animal" and "Calving" forms.

#### \*\*A. AI Generation Logic (Online)\*\*

\* \*\*Trigger:\*\* User taps "Suggest Name ✨" button.

\* \*\*Context Payload Sent to Gemini API:\*\*

\* `Species` (Cow/Buffalo)

\* `Gender` (Male/Female)

\* `Breed` (e.g., Gir, Murrah)

\* `Current Date` (for Festival/Seasonal relevance)

\* `Location` (District/State)

\* `App Language` (Gujarati/Hindi)

\* \*\*Prompt Strategy:\*\* "Suggest 5 culturally auspicious names for a female Gir calf born during Diwali in Gujarat. Include meanings."

\* \*\*Output:\*\* List of 5 names with meanings (e.g., "Lakshmi - Goddess of Wealth").

#### \*\*B. Offline Name Bank (Fallback Strategy)\*\*

\* \*\*Mechanism:\*\* A locally cached JSON object stored in `localStorage`.

\* \*\*Capacity:\*\* 100 names (50 Male, 50 Female).

\* \*\*Categories:\*\* Deities, Rivers, Flowers, Gemstones.

\* \*\*Refresh Cycle:\*\* The application silently queries the AI API every \*\*15 days\*\* (when online) to fetch a fresh batch of names and update the local cache, ensuring variety even without active connectivity.

---

## 21.4 Visual Identification (Photo & Placeholder)

### 21.4.1 Photo Management

\* \*\*Storage:\*\* Firebase Storage (with offline queueing via IndexedDB).

\* \*\*Compression:\*\* Client-side compression to max \*\*800px width\*\*, 80% JPEG quality (Target size <200KB).

\* \*\*Constraints:\*\* Max 5 photos per animal (1 Primary Profile Picture).

### 21.4.2 Dynamic Placeholders

When no photo is uploaded, the system renders a specific SVG icon based on classification to aid visual scanning:

\* \*\*Cow (Female):\*\* 🐮 Standard Cow Icon.

\* \*\*Buffalo (Female):\*\* 🐃 Buffalo Icon (distinct horns).

\* \*\*Bull (Male):\*\* 🐂 Bull Icon.

\* \*\*Calf (Young):\*\* 🐄 Calf/Heifer Icon.

---

## 21.5 Search & Indexing Optimization

### 21.5.1 Tokenization & Transliteration

To ensure animals are findable regardless of input language:

\* \*\*Engine:\*\* `MiniSearch` (Client-side).

\* \*\*Process:\*\*

1. User input: "Ganga"

2. Indexer generates tokens: `\["ganga", "ગંગા", "गंगा"\]` (using `transliteration` library).

3. Database Search: Matches against `search\_tokens` array in animal record.

\* \*\*Result:\*\* A user typing in English finds the animal registered in Gujarati.

### 21.5.2 Performance Targets

\* \*\*Lookup Speed:\*\* < 50ms for Tag Number scan.

\* \*\*Search Latency:\*\* < 100ms for Name text search (debounced).

\* \*\*Duplicate Check:\*\* < 200ms (Async IndexedDB query).

## Prompt:

# 22. Add New Animal Form (Quick & Detailed Modes)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Entry Interface / CRUD Module

\*\*Design Philosophy:\*\* "Capture critical data now, encourage complete data later" via Progressive Disclosure.

\*\*Related Systems:\*\* Animal Master System, AI Name Suggestion, Search Indexing, Offline Sync Queue.

---

## 22.1 Architectural Overview & Strategy

The "Add New Animal" form is the primary entry point for populating the farm database. To resolve the conflict between the need for comprehensive data (lineage, purchase history, physical traits) and the reality of field operations (dirty hands, limited time, low patience), the system implements a \*\*Dual-Mode Entry Strategy\*\*.

### 22.1.1 Core Principles

\* \*\*Mode Persistence:\*\* The application remembers the user's last selected mode (Quick vs. Detailed) via `user\_preferences`.

\* \*\*Zero-Latency Save:\*\* Form submission writes immediately to `IndexedDB` and returns control to the user, managing Cloud Sync in the background.

\* \*\*Smart Defaults:\*\* All optional fields hidden in Quick Mode are populated with logical defaults (e.g., "Unknown", "Mixed Breed", Today's Date) to ensure database integrity without user input.

\* \*\*AI Integration:\*\* Embedded AI Name Generation reduces cognitive load during registration.

### 22.1.2 Entry Modes Defined

| Feature | \*\*🚀 Quick Entry Mode\*\* | \*\*📋 Detailed Entry Mode\*\* |

| :--- | :--- | :--- |

| \*\*Focus\*\* | Speed & Volume | Accuracy & Completeness |

| \*\*Visible Fields\*\* | 6 (Essential) | 18+ (Comprehensive) |

| \*\*Validation\*\* | Minimal (Biological blocks only) | Strict (Cross-field logic) |

| \*\*Use Case\*\* | Initial herd setup, busy field work | Record keeping, high-value animals |

| \*\*Est. Time\*\* | < 30 seconds | 2-3 minutes |

---

## 22.2 Interface Layout & Controls

\*\*Route:\*\* `/animals/new`

\*\*Access Points:\*\* FAB (Animals List), Quick Actions Overlay, Dashboard Empty State.

### 22.2.1 Mode Toggle Control

Located prominently at the top of the form, below the header.

\* \*\*Component:\*\* Segmented Control / Tab Switcher.

\* \*\*Options:\*\* `\[ 🚀 Quick Entry \]` | `\[ 📋 Detailed Entry \]`

\* \*\*Behavior:\*\* Tapping toggles visibility of non-essential field groups immediately (no page reload).

\* \*\*Persistence:\*\* Selection saves to `localStorage.form\_mode\_preference`.

---

## 22.3 Quick Entry Mode Specification (6 Essential Fields)

This mode exposes \*only\* the fields strictly necessary to create a valid `animal\_id` and enable breeding/health logic.

### 22.3.1 Section 1: Basic Identity

\* \*\*Field 1: Animal Name OR Tag Number\*\* (At least one required)

\* \*Input:\* Text (Name) / Text (Tag).

\* \*Validation:\*

\* \*\*Name:\*\* Max 50 chars. Unique among \*Active\* animals.

\* \*\*Tag:\*\* Max 20 chars (Alphanumeric + Hyphens). Globally unique.

\* \*AI Feature:\* "Suggest Name ✨" button (right of Name field). Generates culturally relevant names via Gemini API based on Species/Gender.

\* \*\*Field 2: Species\*\* (Required)

\* \*Input:\* Radio Buttons (Large Targets).

\* \*Options:\* `Cow` | `Buffalo`.

\* \*Trigger:\* Updates placeholder image and Breed dropdown options.

\* \*\*Field 3: Gender\*\* (Required)

\* \*Input:\* Radio Buttons.

\* \*Options:\* `Male` | `Female`.

\* \*Logic:\* Selecting 'Male' hides Production Stage options; selecting 'Female' reveals them.

### 22.3.2 Section 2: Biological Context

\* \*\*Field 4: Breed\*\* (Auto-selected or Required)

\* \*Input:\* Searchable Dropdown.

\* \*Quick Logic:\* Defaults to "Mixed/Unknown" if skipped in Quick Mode settings, otherwise requires selection.

\* \*\*Field 5: Age Estimation\*\* (Required - Choose One)

\* \*Option A:\* \*\*Date of Birth\*\* (Date Picker).

\* \*Option B:\* \*\*Age Group\*\* (Dropdown).

\* \*Values:\* `Calf` (0-6m), `Weaner` (7-12m), `Heifer` (1-2y), `Adult` (>2y).

\* \*Auto-Calculation:\* If Age Group selected, system back-calculates an estimated DOB (e.g., "Adult" = Today - 3 years) and flags `dob\_source = 'age\_group\_estimate'`.

\* \*\*Field 6: Production Stage\*\* (Conditional - Females > 13mo only)

\* \*Input:\* Multi-select Chips.

\* \*Options:\* `Milking`, `Dry`, `Pregnant`, `Open`.

\* \*Validation:\* Mutually exclusive logic (e.g., Cannot be `Milking` + `Dry`).

---

## 22.4 Detailed Entry Mode Specification (Comprehensive)

Expands to reveal all fields available in Quick Mode, plus the following sections.

### 22.4.1 Section 3: Detailed Identity & Acquisition

\* \*\*Date of Entry:\*\* (Date Picker) Defaults to Today.

\* \*\*How Acquired:\*\* (Dropdown)

\* \*Options:\* `Born on Farm`, `Purchased`, `Gift/Loan`.

\* \*Conditional:\* If `Born on Farm` selected → Reveals `Mother ID` field.

\* \*Conditional:\* If `Purchased` selected → Reveals `Purchase Price`, `Seller Name`, and \*\*Purchased Animal Grace Period\*\* options (see 22.6).

\* \*\*Color/Markings:\*\* (Text) Visual identifiers (e.g., "White patch on left flank").

### 22.4.2 Section 4: Parentage (Lineage)

\* \*\*Mother Animal:\*\* (Searchable Dropdown) Filters to active females > 2 years old.

\* \*\*Father/Bull:\*\* (Searchable Dropdown/Text) Links to internal male animal or accepts external Bull ID (e.g., "NDDB-123").

### 22.4.3 Section 5: Physical Metrics

\* \*\*Weight (kg):\*\* (Numeric)

\* \*\*Weighing Date:\*\* (Date Picker) Defaults to Today if weight entered.

### 22.4.4 Section 6: Grouping & Media

\* \*\*Group Assignment:\*\* (Dropdown + Custom) E.g., "Milking Group A", "Sick Bay".

\* \*\*Photo Upload:\*\* (File Input/Camera)

\* \*Compression:\* Client-side resizing to max 800px width (JPEG 80%).

\* \*Storage:\* Queued for Firebase Storage upload; local blob used immediately for UI.

### 22.4.5 Section 7: Notes

\* \*\*Comments:\*\* (Text Area) Max 500 chars. Supports voice-to-text input.

---

## 22.5 Smart Defaults & Auto-Calculations (Quick Mode)

When saving in \*\*Quick Mode\*\*, the system automatically populates hidden fields to maintain data integrity:

| Field | Smart Default Value | Rationale |

| :--- | :--- | :--- |

| `date\_of\_entry` | `Current Date` | Assumes animal is being entered as it arrives or is being cataloged today. |

| `how\_acquired` | `"Unknown"` | Prevents null pointers; prompts user to clarify later. |

| `breed` | `"Mixed/Unknown"` | Ensures field is not null; placeholder until Vet confirms. |

| `status` | `"Active"` | Default operational state. |

| `dob\_source` | `"estimate"` | Flags record for future refinement/correction. |

| `is\_grandfathered`| `true` | Marks record as potentially incomplete for Data Integrity Audits. |

---

## 22.6 Purchased Animal Special Handling

If `How Acquired` is set to \*\*"Purchased"\*\* (in Detailed Mode) or inferred via context, the form enables \*\*Fast-Track Setup\*\* options to handle historical data gaps.

### 22.6.1 Purchase Context Options (Checkboxes)

\* \*\*"Already Pregnant?"\*\*

\* \*Action:\* Reveals `Expected Calving Date` field. Creates a placeholder AI record (flagged `is\_external=true`) to satisfy database constraints.

\* \*\*"Calf at Foot?"\*\*

\* \*Action:\* Reveals minimal calf entry fields (Gender/Name). Auto-creates calf record linked to this mother upon save.

\* \*\*"Previous Lactation History?"\*\*

\* \*Action:\* Reveals `Lactation Number` input. Used to estimate age if DOB is unknown (e.g., Lactation 3 ≈ 6-7 years old).

---

## 22.7 Validation Logic (The 4-Layer Defense)

### 22.7.1 Layer 1: UI Constraints (Immediate)

\* \*\*Required Fields:\*\* Save button disabled until Name/Tag, Species, and Gender are filled.

\* \*\*Input Masking:\*\* Tag number forced to uppercase; Weight accepts numbers only.

### 22.7.2 Layer 2: Biological Logic (Pre-Save)

\* \*\*Male Block:\*\* Cannot select "Pregnant" or "Milking" for Male gender.

\* \*\*Age Block:\*\* Cannot select "Milking" for Age Group "Calf" or "Weaner".

\* \*\*Future Dates:\*\* DOB and Date of Entry cannot be in the future.

### 22.7.3 Layer 3: Duplicate Check (Async)

\* \*\*Tag Uniqueness:\*\* Checks `IndexedDB` for existing `tag\_number`. If found, blocks save and shows error: \*"Tag GJ-101 already exists."\*

\* \*\*Name Warning:\*\* If name exists (e.g., "Ganga"), warns but allows save (names are not unique, but duplicates are confusing).

---

## 22.8 Success Flow & Post-Save Actions

### 22.8.1 Save Execution

1. \*\*Construct Object:\*\* Merges form data with Smart Defaults.

2. \*\*Generate ID:\*\* Creates `animal\_id` (Firebase Auto-ID format) locally.

3. \*\*Write Local:\*\* Commits to `animals` table in `IndexedDB`.

4. \*\*Queue Sync:\*\* Adds job to `sync\_queue` for background upload.

### 22.8.2 Feedback & Routing

\* \*\*Toast Notification:\*\* "✓ Animal Saved Successfully!"

\* \*\*Next Action Prompt (Bottom Sheet):\*\*

\* \*Option A:\* \*\*"Add Another Animal"\*\* (Resets form, keeps mode).

\* \*Option B:\* \*\*"Record Heat/Vaccination"\*\* (Navigates to respective form with new animal pre-selected).

\* \*Option C:\* \*\*"View Profile"\*\* (Navigates to new animal's profile).

\* \*\*Default Behavior:\*\* If no selection within 3 seconds, redirects to \*\*Animals List\*\*.

---

## 22.9 Visual Specifications

### 22.9.1 Header

\* \*\*Title:\*\* "Add New Animal"

\* \*\*Right Action:\*\* Mode Toggle (Segmented Control).

### 22.9.2 Field Styling

\* \*\*Required:\*\* Marked with red asterisk (\*).

\* \*\*Optional:\*\* Labeled "(Optional)" in grey text.

\* \*\*Input Height:\*\* 56px (Standard touch target).

\* \*\*Icons:\*\* Use representative icons (Cow, Calendar, Ruler) inside inputs for visual cueing.

### 22.9.3 Empty State (Photo)

\* \*\*Cow Selected:\*\* Shows silhouette of Cow.

\* \*\*Buffalo Selected:\*\* Shows silhouette of Buffalo.

\* \*\*Default:\*\* Generic paw/hoof print.

## Prompt:

# 23. Animal Status Management (Active/Sold/Deceased)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core State Machine & Lifecycle Logic

\*\*Dependencies:\*\* Animal Master System, Financial Transaction System, Alert System, Activity Log, Data Integrity Module

\*\*Architectural Goal:\*\* Preserve data integrity and historical lineage while managing the operational lifecycle of herd animals through irreversible and reversible state transitions.

---

## 23.1 System Overview & Philosophy

The Animal Status Management module governs the lifecycle of an animal record within the application. Unlike simple deletion, this system implements a \*\*"Preservation-First"\*\* architecture. When an animal leaves the active herd (via sale, death, or transfer), its record is \*\*Archived\*\*, not deleted. This ensures that historical breeding data, lineage connections, and financial records remain intact for long-term farm analytics.

### 23.1.1 Status Types & Operational Behavior

The system recognizes four distinct primary statuses.

| Status | Type | Description | Operational Scope |

| :--- | :--- | :--- | :--- |

| \*\*Active\*\* | \*\*Operational\*\* | The animal is physically present on the farm and part of daily management. | • Included in all Dashboard counts.<br>• Generates Alerts.<br>• Available in all data entry forms.<br>• Visible in default lists. |

| \*\*Sold\*\* | \*\*Archived\*\* | The animal has been sold to a third party. | • Excluded from operational counts.<br>• Alerts stopped immediately.<br>• Visible only in "Archived" views.<br>• \*\*Triggers Income Transaction.\*\* |

| \*\*Deceased\*\* | \*\*Archived\*\* | The animal has died. | • Excluded from operational counts.<br>• Alerts stopped immediately.<br>• Visible only in "Archived" views.<br>• \*\*Triggers Mortality Analytics.\*\* |

| \*\*Transferred\*\* | \*\*Archived\*\* | The animal has been moved to another location (e.g., temporary loan). | • Excluded from operational counts.<br>• Alerts stopped immediately.<br>• Maintained for lineage tracking. |

---

## 23.2 Database Schema Integration

The status management logic relies on specific fields within the `animals` table to track state changes and the reasons behind them.

### 23.2.1 Core Fields (`animals` Table)

| Field Name | Type | Description | Constraints |

| :--- | :--- | :--- | :--- |

| `status` | `Enum` | Current state. | `\['Active', 'Sold', 'Deceased', 'Transferred'\]` (Default: 'Active') |

| `status\_change\_date` | `Date` | The effective date of the status change. | Cannot be in the future. |

| `status\_change\_reason` | `String` | Contextual reason (e.g., "Low milk yield", "Old age"). | Max 200 chars. |

| `sale\_price` | `Decimal` | Amount received (if Sold). | Required if Status = Sold. |

| `death\_cause` | `Enum` | Primary cause of death. | Required if Status = Deceased. |

| `transfer\_location` | `String` | Destination (if Transferred). | Required if Status = Transferred. |

| `buyer\_name` | `String` | Name of the purchaser. | Optional (Sold only). |

---

## 23.3 Active Status (Default State)

### 23.3.1 Definition & Scope

"Active" is the default state assigned upon animal creation (unless explicitly set to "Archived" during data import). An active animal is the primary entity for all farm operations.

### 23.3.2 Visual Indicators

\* \*\*List View:\*\* Green status dot (🟢).

\* \*\*Profile Header:\*\* Green "Active" badge.

\* \*\*Search:\*\* Prioritized in global search results.

---

## 23.4 Archived Status Workflows

Transitioning an animal from "Active" to an archived state triggers a specific workflow involving data capture, validation, and automated system actions.

### 23.4.1 Sold Status Workflow

Used when an animal leaves the farm in exchange for revenue.

1. \*\*Trigger:\*\* User selects "Change Status" → "Sold".

2. \*\*Data Capture Form:\*\*

\* \*\*Sale Date (Required):\*\* Date picker.

\* \*\*Sale Price (Required):\*\* Numeric input (₹). Critical for financial reporting.

\* \*\*Buyer Name (Optional):\*\* Text input.

\* \*\*Sale Reason (Optional):\*\* Dropdown (Low Production, Infertility, Age, Surplus, Cash Need).

\* \*\*Notes (Optional):\*\* Free text.

3. \*\*Validation:\*\*

\* Sale Date cannot be in the future.

\* Sale Price must be \$\\ge 0\$.

\* Warning: "Marking as Sold will cancel all active alerts."

4. \*\*Automatic Actions (Post-Save):\*\*

\* \*\*Status Update:\*\* `status` set to 'Sold'.

\* \*\*Financial Transaction:\*\* Auto-generates an \*\*Income\*\* record.

\* \*Category:\* `Animal Sales > \[Species\] Sale`

\* \*Amount:\* `sale\_price`

\* \*Date:\* `status\_change\_date`

\* \*Description:\* "Sold - \[Animal Name\] - \[Tag\]"

\* \*Linked Record:\* `animal\_id`

\* \*\*Alert Cleanup:\*\* All pending alerts for this animal are marked `is\_dismissed = true` (System Auto-Dismiss).

\* \*\*Dry Period:\*\* If animal was in a Dry Period, it is marked as incomplete.

### 23.4.2 Deceased Status Workflow

Used when an animal dies, requiring cause analysis.

1. \*\*Trigger:\*\* User selects "Change Status" → "Deceased" OR updates a Health Record with outcome "Died/Euthanized".

2. \*\*Data Capture Form:\*\*

\* \*\*Date of Death (Required):\*\* Date picker.

\* \*\*Cause of Death (Required):\*\* Dropdown.

\* \*Options:\* Disease/Illness, Accident/Injury, Old Age, Calving Complications, Unknown, Other.

\* \*\*Specific Disease (Conditional):\*\* Visible if "Disease" selected. Link to existing Health Record if applicable.

\* \*\*Disposal Method (Optional):\*\* Text input (Burial, etc.).

3. \*\*Validation:\*\*

\* Confirmation Dialog: "Marking as Deceased is permanent. Continue?"

4. \*\*Automatic Actions (Post-Save):\*\*

\* \*\*Status Update:\*\* `status` set to 'Deceased'.

\* \*\*Alert Cleanup:\*\* Immediate cancellation of all alerts.

\* \*\*Activity Log:\*\* "\[Animal Name\] marked Deceased. Cause: \[Reason\]."

\* \*\*Production Stop:\*\* If status was "Milking" or "Dry", current lactation is capped.

### 23.4.3 Transferred Status Workflow

Used for loans, gifting, or moving animals to a secondary farm location without financial exchange.

1. \*\*Trigger:\*\* User selects "Change Status" → "Transferred".

2. \*\*Data Capture Form:\*\*

\* \*\*Transfer Date (Required):\*\* Date picker.

\* \*\*Destination/Recipient (Required):\*\* Text input.

\* \*\*Reason (Optional):\*\* Dropdown (Gift, Temporary Loan, Farm Relocation).

3. \*\*Automatic Actions:\*\*

\* \*\*Status Update:\*\* `status` set to 'Transferred'.

\* \*\*Alert Cleanup:\*\* Alerts deactivated.

\* \*\*Financials:\*\* No transaction generated (unless specific costs entered manually).

---

## 23.5 Restoration (Reversing Status)

The system allows for error correction (e.g., accidental "Sold" status) via a restoration workflow.

### 23.5.1 Restoration Logic

\*\*Access:\*\* From the \*Archived Animals\* view → \*Animal Profile\* → "Restore to Active" button.

1. \*\*Validation Check:\*\*

\* If Status = \*\*Sold\*\*: System detects the auto-generated Financial Transaction.

\* If Status = \*\*Deceased\*\*: Displays warning "Restoring a deceased animal is unusual. Ensure this is an error correction."

2. \*\*Financial Reconciliation (Sold Animals Only):\*\*

\* \*\*Prompt:\*\* "This animal has a linked Sale Income transaction of ₹\[Amount\]. How should this be handled?"

\* \*\*Option A:\*\* "Delete Transaction" (Removes the income record).

\* \*\*Option B:\*\* "Keep Transaction" (Retains money received, e.g., if sale fell through but deposit kept).

3. \*\*Execution:\*\*

\* `status` reverts to 'Active'.

\* `status\_change\_date` cleared or moved to history log.

\* Animal reappears in "Active" lists.

\* \*\*Alert Reactivation:\*\* The Alert Engine re-scans the animal's records. If a vaccination or heat is due based on current dates, the alerts are re-generated.

---

## 23.6 Data Preservation & Referential Integrity

The architecture ensures that removing an animal from the active herd \*\*does not\*\* break historical data.

### 23.6.1 Parentage & Lineage

\* \*\*Scenario:\*\* A Mother cow is sold, but her calf remains on the farm.

\* \*\*Integrity:\*\* The calf's `mother\_id` field retains the UUID of the sold cow.

\* \*\*UI:\*\* In the calf's profile, the Mother link remains clickable. It navigates to the mother's profile, which opens in \*\*Read-Only / Archived Mode\*\*.

### 23.6.2 Financial Reporting

\* \*\*Scenario:\*\* Calculating "Total Farm Expenses" for the year.

\* \*\*Integrity:\*\* Expenses (Feed, Vet) linked to Deceased animals are \*\*included\*\* in financial reports to ensure accurate Profit/Loss calculations. The costs incurred before death are valid farm expenses.

### 23.6.3 Breeding Analytics

\* \*\*Scenario:\*\* Calculating "Services per Conception".

\* \*\*Integrity:\*\* Breeding attempts on animals that were later sold are included in the farm's efficiency metrics (unless explicitly filtered out), providing a true picture of breeding performance.

---

## 23.7 Delete vs. Archive (Protection System)

To prevent data loss, the system actively discourages permanent deletion in favor of archiving.

### 23.7.1 Delete Confirmation Dialog

When a user attempts to "Delete" an animal record, the system intercepts the action:

1. \*\*Analysis:\*\* The system scans for linked records (Heat, AI, Health, Finance).

2. \*\*Warning:\*\* "This animal has \*\*\[X\]\*\* associated records. Deleting will permanently remove all history and break lineage links for offspring."

3. \*\*The "Archive Instead" Nudge:\*\*

\* A prominent \*\*Primary Button\*\* labeled \*\*"Archive Instead"\*\* (opens Status Change dialog).

\* A secondary, less prominent button labeled \*\*"Delete Permanently"\*\*.

4. \*\*Hard Delete Requirement:\*\* If "Delete Permanently" is chosen, the user must type the animal's \*\*Tag Number\*\* (e.g., "GJ-101") to confirm the destructive action.

---

## 23.8 Visual Indicators & UI Behavior

### 23.8.1 Animal List Screen

\* \*\*Tabs:\*\* The screen is split into \*\*\[Active Animals\]\*\* and \*\*\[Archived\]\*\*.

\* \*\*Archived Tab:\*\* Cards in this list show a \*\*Gray Status Dot\*\* and a prominent badge indicating the specific status (Sold/Deceased).

\* \*\*Search:\*\* Default global search prioritizes Active animals. Archived animals appear in search results with a `\[Archived\]` suffix.

### 23.8.2 Dashboard Exclusion

\* \*\*Herd Counts:\*\* Sold/Deceased animals are \*\*excluded\*\* from the "Total Animals" count.

\* \*\*Production:\*\* Milk recorded for an animal \*before\* it was sold is included in historical production reports but excluded from "Current Daily Yield".

---

## 23.9 Activity Log Tracking

Status changes are high-priority audit events.

\* \*\*Event:\*\* `ANIMAL\_STATUS\_CHANGE`

\* \*\*Log Data:\*\*

\* `prev\_status`: 'Active'

\* `new\_status`: 'Sold'

\* `reason`: 'Low Milk Production'

\* `financial\_impact`: '+ ₹45,000'

\* \*\*Display:\*\* "\[Animal Name\] status changed to Sold. Price: ₹45,000."

## Prompt:

# 24. Archived Animals View & Restoration

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* List View / Workflow Engine

\*\*Related Systems:\*\* Animal Master, Financial Transaction System, Alert Engine, Activity Log

\*\*Architectural Role:\*\* Historical Data Preservation & Lifecycle Management

---

## 24.1 System Overview & Philosophy

The Archived Animals module is a dedicated subsystem designed to manage animals that have been removed from the active herd (Sold, Deceased, or Transferred) while rigorously preserving their historical data. The system enforces a \*\*"Preservation-First"\*\* architecture, treating data deletion as a last resort. This ensures that genetic lineage, breeding history, and financial performance metrics remain accurate for long-term farm analytics, even after an animal has left the premises.

### 24.1.1 Core Objectives

1. \*\*Operational Clarity:\*\* Separate active production animals from historical records to declutter the daily workflow.

2. \*\*Data Integrity:\*\* Maintain all foreign key relationships (parentage, offspring, financial transactions) indefinitely.

3. \*\*Traceability:\*\* Provide a complete audit trail of when, why, and how an animal left the herd.

4. \*\*Reversibility:\*\* Allow for error correction via a robust restoration workflow (e.g., cancelling a sale).

---

## 24.2 Status Taxonomy & Data Requirements

The system recognizes three distinct archived statuses, each requiring specific metadata upon transition.

| Status | Definition | Operational Impact | Required Data for Transition | Auto-Generated Actions |

| :--- | :--- | :--- | :--- | :--- |

| \*\*Sold\*\* | Animal ownership transferred for financial return. | Removed from herd counts; Alerts stopped. | • Sale Date<br>• Sale Price (₹)<br>• Buyer Name (Optional) | • \*\*Income Transaction\*\* generated.<br>• Dry period marked incomplete (if active). |

| \*\*Deceased\*\* | Animal died due to natural or accidental causes. | Removed from herd counts; Alerts stopped. | • Date of Death<br>• Cause (Enum)<br>• Disposal Method (Optional) | • \*\*Mortality Record\*\* created.<br>• Alerts auto-dismissed. |

| \*\*Transferred\*\* | Animal moved location without sale (e.g., Loan). | Removed from herd counts; Alerts suspended. | • Transfer Date<br>• Destination/Location<br>• Reason | • Activity Log entry only. |

---

## 24.3 User Interface: Archived Animals Screen

\*\*Screen Route:\*\* `/animals/archived`

\*\*Access:\*\* "Archived" Tab on the main Animals List screen.

### 24.3.1 Summary Statistics Header

Located at the top of the view, providing high-level metrics for the archived population.

\* \*\*Total Archived:\*\* Aggregate count.

\* \*\*Status Breakdown:\*\* Count of Sold, Deceased, and Transferred.

\* \*\*Total Realized Value:\*\* Sum of `sale\_price` for all Sold animals.

\* \*\*Mortality Rate (Last 12M):\*\* Calculated percentage based on Deceased count vs. Average Herd Size.

### 24.3.2 List Presentation (Card View)

The list utilizes the same card architecture as the Active Animals list but with distinct visual cues to prevent confusion.

\* \*\*Visual Modifiers:\*\*

\* \*\*Grayscale Overlay:\*\* Animal photos have a subtle 10% grayscale filter or reduced opacity.

\* \*\*Status Dot:\*\* Top-right indicator is \*\*Gray (⚪)\*\* (vs. Green/Red for active).

\* \*\*Status Badge:\*\* Prominent badge displaying the specific status (e.g., `\[ SOLD - ₹45,000 \]` or `\[ DECEASED \]`).

\* \*\*Card Content:\*\*

\* \*\*Primary:\*\* Name, Tag Number, Breed.

\* \*\*Secondary:\*\* Age at archiving, Date of status change.

\* \*\*Context:\*\* "Last Activity: \[Date\]" (showing the final record before archival).

### 24.3.3 Sorting & Filtering

\* \*\*Filters:\*\*

\* \*\*By Status:\*\* Sold, Deceased, Transferred.

\* \*\*By Year:\*\* Archive Date (Year selector).

\* \*\*By Reason:\*\* Cause of death or Sale reason.

\* \*\*Sorting:\*\*

\* \*\*Default:\*\* Archive Date (Newest First).

\* \*\*Financial:\*\* Sale Price (Highest First).

\* \*\*Lifespan:\*\* Age at Archiving (Oldest First).

---

## 24.4 Profile View (Read-Only Mode)

Tapping an archived animal opens the \*\*Individual Animal Profile\*\* in a restricted state.

### 24.4.1 Interaction Restrictions

\* \*\*Disabled Actions:\*\* "Record Heat", "Add Vaccination", "Record Milk" buttons are disabled/hidden.

\* \*\*Banner:\*\* A persistent banner at the top of the profile reads: \*"This animal is \[Status\]. Restore to Active to add new records."\*

\* \*\*Allowed Actions:\*\*

\* View all historical timelines (Health, Breeding, Production).

\* Generate Reports (PDF export).

\* \*\*Restore to Active\*\* (Primary Action Button).

\* \*\*Delete Permanently\*\* (Destructive Action).

---

## 24.5 Restoration Workflow (Re-Activation)

The system includes a transactional restoration process to handle accidental archiving or cancelled sales.

### 24.5.1 Validation Logic

1. \*\*User Action:\*\* User taps "Restore to Active".

2. \*\*System Check:\*\*

\* \*\*If Deceased:\*\* Displays warning: \*"Restoring a deceased animal is unusual. Ensure this is an error correction."\*

\* \*\*If Sold:\*\* Checks for the linked \*\*Income Transaction\*\*.

3. \*\*Financial Reconciliation (Critical):\*\*

\* If a linked Financial Transaction exists, the system prompts:

\* \*"This animal has a linked Sale Income of ₹\[Amount\]."\*

\* \*\*Action Required:\*\* User must choose to \*\*"Delete Transaction"\*\* (reversing the income) or \*\*"Keep Transaction"\*\* (retain revenue, e.g., if the animal was returned but a fee was kept).

4. \*\*Execution:\*\*

\* `status` updates to `'Active'`.

\* `status\_change\_date` is cleared/moved to history.

\* \*\*Alert Regeneration:\*\* The Alert Engine scans the animal's last known biological data (e.g., Last AI Date, Last Vaccination) and immediately regenerates any pending or overdue alerts.

---

## 24.6 Status Change Workflows (Archiving)

### 24.6.1 "Mark as Sold" Workflow

1. \*\*Trigger:\*\* User selects "Mark as Sold" from Quick Actions.

2. \*\*Input Form:\*\*

\* \*\*Sale Date:\*\* (Required) Defaults to today.

\* \*\*Sale Price:\*\* (Required) Numeric input.

\* \*\*Buyer Name:\*\* (Optional).

\* \*\*Reason:\*\* (Dropdown) Low Production, Infertility, Cash Need, Surplus.

3. \*\*Post-Save Actions:\*\*

\* Set `status = 'Sold'`.

\* \*\*Auto-Create Transaction:\*\* Income record created in `financial\_transactions` table linked to `animal\_id`.

\* \*\*Alert Cleanup:\*\* All active alerts for this animal are marked `is\_dismissed = true` with reason `system\_auto\_archive`.

### 24.6.2 "Mark as Deceased" Workflow

1. \*\*Trigger:\*\* User selects "Mark as Deceased".

2. \*\*Input Form:\*\*

\* \*\*Date of Death:\*\* (Required).

\* \*\*Cause:\*\* (Dropdown) Disease, Accident, Calving Complication, Old Age.

\* \*\*Specific Disease:\*\* (Optional, linked to Health Record).

3. \*\*Confirmation:\*\* Strict "Are you sure?" modal.

4. \*\*Post-Save Actions:\*\*

\* Set `status = 'Deceased'`.

\* \*\*Lactation Closure:\*\* If currently milking, the lactation record is finalized with the death date as the end date.

\* \*\*Alert Cleanup:\*\* Immediate cancellation of all alerts.

---

## 24.7 Auto-Archive Policy (Storage Optimization)

To maintain performance on low-end devices, the system implements a client-side auto-archiving policy for \*records\* associated with animals (not the animals themselves).

### 24.7.1 Policy Rules

\* \*\*Schedule:\*\* Runs daily via background service worker at \*\*02:00 AM\*\*.

\* \*\*Target:\*\* Operational records (Milk, Heat, AI, Treatment).

\* \*\*Criteria:\*\* Record date is older than \*\*2 Years\*\*.

\* \*\*Action:\*\*

\* Records are moved from the active `IndexedDB` stores to a compressed `archived\_records` store or strictly cloud-based storage (depending on user settings).

\* Animal Master records are \*\*NEVER\*\* auto-archived based on time; they persist as long as the animal is relevant.

---

## 24.8 Deletion Protection (The "Archive Instead" Pattern)

The system actively discourages hard deletion to prevent "Orphaned Record" corruption.

### 24.8.1 Interception Logic

When a user attempts to \*\*Delete\*\* an animal:

1. \*\*Dependency Scan:\*\* System scans `breeding\_records`, `health\_records`, and `offspring` tables.

2. \*\*Intervention Dialog:\*\*

\* \*Header:\* "Delete \[Animal Name\]?"

\* \*Body:\* "This animal has \*\*\[X\] history records\*\* and \*\*\[Y\] offspring\*\* linked to it. Deleting will permanently remove this history."

\* \*Primary Action:\* \*\*"Archive Instead"\*\* (Redirects to Status Change flow).

\* \*Secondary Action:\* "Delete Permanently" (Requires typing Tag Number to confirm).

### 24.8.2 Recursive Soft Delete

If "Delete Permanently" is chosen:

\* The system performs a \*\*Soft Delete\*\* (`is\_deleted = true`, `deleted\_at = timestamp`) on the animal and \*\*all\*\* linked records.

\* \*\*Retention Window:\*\* Data is recoverable for \*\*30 Days\*\* via \*Settings > Data Health > Recently Deleted\*.

\* \*\*Hard Purge:\*\* After 30 days, the data is permanently wiped by the nightly audit task.

## Prompt:

# 25. Individual Animal Profile (Screen 3)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Detail View / Dashboard

\*\*Route:\*\* `/animals/:animal\_id/profile`

\*\*Architectural Role:\*\* Central data hub for a single animal entity, aggregating Master Data, Breeding, Health, Production, and Financial history into a unified, progressive-disclosure interface.

---

## 25.1 Screen Overview & Navigation Context

The Individual Animal Profile (IAP) serves as the detailed "single source of truth" for a specific animal. It is designed using a \*\*Progressive Disclosure\*\* pattern: essential real-time status information is visible immediately, while deep historical data is organized into expandable cards to manage information density on mobile screens.

### 25.1.1 Access Points

\* \*\*Animal List:\*\* Tapping any animal card.

\* \*\*Dashboard Alerts:\*\* Tapping an animal name within an alert card.

\* \*\*Search Results:\*\* Selecting an animal from Global Search.

\* \*\*Activity Logs:\*\* Tapping an animal name link in the timeline.

\* \*\*Lineage Links:\*\* Tapping "Mother" or "Offspring" links from other profiles.

\* \*\*QR Scan:\*\* Scanning a physical ear tag opens this screen directly.

---

## 25.2 Header & Identification Zone

A compact, sticky header design optimized to provide context while maximizing screen real estate for data.

### 25.2.1 Navigation Bar (Fixed Top)

\* \*\*Left Section:\*\*

\* \*\*Back Button:\*\* Returns to the previous screen (maintaining history stack).

\* \*\*Breadcrumb:\*\* "Animals > \[Animal Name\]" (Truncated if long).

\* \*\*Center Section:\*\*

\* \*\*Photo:\*\* 40px circular thumbnail.

\* \*\*Title:\*\* "\[Name\] (\[Tag\])" - Bold, 16px.

\* \*\*Badge:\*\* Species pill (e.g., "Cow").

\* \*\*Right Section (Action Group):\*\*

\* \*\*Search (🔍):\*\* Searches within this animal's specific records.

\* \*\*AI Assistant (✨):\*\* Opens AI chat context-loaded with this animal's data.

\* \*\*Notifications (🔔):\*\* Animal-specific alert count.

\* \*\*More Options (⋮):\*\* Triggers the Contextual Quick Actions Menu.

### 25.2.2 Primary Identity Panel (Scrollable)

Located immediately below the sticky header.

\* \*\*Photo:\*\* Large 80x80px circular image with an \*\*Alert Indicator Dot\*\* on the top-right rim (Red=Urgent, Yellow=Upcoming, Green=Healthy, Gray=Archived).

\* \*\*Primary Text:\*\* Animal Name (24px, Bold, Primary Color).

\* \*\*Secondary Text:\*\* Tag Number (18px, Gray, e.g., "(GJ-101)").

\* \*\*Meta Row:\*\* "Breed • Gender • Age" (e.g., "Gir • Female ♀ • 3y 2m").

\* \*Logic:\* Age is auto-calculated daily from DOB.

### 25.2.3 Key Statistics Grid

A 4-column grid (2x2 on mobile) providing immediate operational status.

| Stat Label | Value Display | Visual Indicator | Interaction |

| :--- | :--- | :--- | :--- |

| \*\*Status\*\* | \*\*Active\*\* / Archived | Green Dot (Active) / Gray Dot (Archived) | None |

| \*\*State\*\* | \*\*Pregnant\*\* / Open / Dry | Pink Badge (Pregnant) / Blue Badge (Milking) | None |

| \*\*Lactation\*\* | \*\*3\*\* (Integer) | Numeric Value | None |

| \*\*Group\*\* | \*\*Milking Group\*\* | Text Link | Tap to Reassign |

---

## 25.3 Expandable Card Architecture (The 7 Sections)

The core content is organized into 7 distinct cards. State persistence is required: if a user expands "Health History", it remains expanded upon returning to the profile during the same session.

### 25.3.1 Card 1: Current Status (Always Expanded)

\*\*Purpose:\*\* Dynamic, real-time snapshot of the animal's biological and production state.

\*\*Logic:\*\* Content changes based on the `production\_stage` and `gender`.

\* \*\*Scenario A: Milking Female (Not Pregnant)\*\*

\* \*\*Display:\*\* "Milking" icon + "120 Days in Milk (DIM)".

\* \*\*Visual:\*\* DIM color-coded (Green <100, Blue 100-200, Orange >200).

\* \*\*Metric:\*\* "Last Calving: Aug 1, 2024 (4 months ago)".

\* \*\*Metric:\*\* "Current Production: 18 L/day (7-day avg)" with Trend Arrow (↑/↓).

\* \*\*Scenario B: Pregnant Female\*\*

\* \*\*Display:\*\* "Pregnant" icon + "Expected Calving: Jan 15, 2025".

\* \*\*Countdown:\*\* "Due in 45 days" (Color-coded: Green >30, Orange 15-30, Red <15).

\* \*\*Dry Period Logic:\*\* If approaching dry date, shows \*\*Dry Period Progress Bar\*\*: "Drying Date: Dec 1 (in 15 days)".

\* \*\*Reference:\*\* "Bred: Sept 15 (Confirmed PD)".

\* \*\*Scenario C: Young Stock / Male\*\*

\* \*\*Display:\*\* Age Category (e.g., "Heifer") + Age.

\* \*\*Metric:\*\* "Weight: 350kg (Recorded 10 days ago)".

\* \*\*Context:\*\* "Ready for First Breeding" (if age > 13 months).

### 25.3.2 Card 2: Active Alerts (Conditional)

\*\*Visibility:\*\* Only rendered if `alerts.length > 0` for this animal.

\*\*Header:\*\* "Active Alerts" with Badge Count.

\*\*Content:\*\* Vertical list of active alerts cards (Max 3, then "View All").

\* \*\*Card Elements:\*\* Priority Color Bar (Left), Alert Title ("Vaccination Due"), Due Date ("Tomorrow").

\* \*\*Action:\*\* Quick Action Button (e.g., "Record Vaccine") directly on the card.

### 25.3.3 Card 3: Basic Information (Default Expanded)

\*\*Purpose:\*\* Master data and identification details.

\*\*Layout:\*\* Two-column label-value pairs.

\* \*\*Identity:\*\* Name (Editable), Tag (Copyable), Species, Breed, Gender.

\* \*\*Dates:\*\* DOB (Age), Date of Entry (Days on farm).

\* \*\*Lineage (Interactive):\*\*

\* \*\*Mother:\*\* Displays Name/Tag. \*\*Tappable Link\*\* navigates to Mother's Profile.

\* \*\*Father:\*\* Displays Name/Tag. Tappable if internal bull; static text if external.

\* \*\*Acquisition:\*\* "Born on Farm" or "Purchased" (with \*\*Grace Period Badge\*\* if within 7 days).

\* \*\*Attributes:\*\* Color/Markings, Current Weight.

\* \*\*Notes:\*\* Expandable text area.

\* \*\*Footer Actions:\*\* `\[Edit Details\]` `\[Export Profile\]`.

### 25.3.4 Card 4: Breeding History (Default Collapsed)

\*\*Header Summary:\*\* "3 calvings • 75% success • Last calved Aug 1, 2024".

\*\*Content:\*\*

\* \*\*Summary Stats:\*\* Total AI Attempts, Successful Pregnancies, Success Rate (%), Calves Born (M/F split).

\* \*\*Recent Timeline (Last 5):\*\* Vertical list of Heat, AI, PD, and Calving events.

\* \*AI Entries:\* Show "Linked Heat" status and PD outcome.

\* \*Purchased Animals:\* Show "Placeholder Record" badges for backfilled history.

\* \*\*Footer Action:\*\* `\[View Complete Breeding History\]` (Opens dedicated screen grouped by lactation).

### 25.3.5 Card 5: Health History (Default Collapsed)

\*\*Header Summary:\*\* "Health Score: 85 (Good) • Last Vacc: Oct 15".

\*\*Content:\*\*

\* \*\*Health Score Visualization:\*\* Circular gauge (0-100) color-coded (Green/Yellow/Red).

\* \*Breakdown:\* Tapping score shows factors (e.g., "-5 Recent Mastitis", "+10 Vaccination Compliant").

\* \*\*AI Insight:\*\* "Health is stable. Score is top 20% of herd."

\* \*\*Recent Records:\*\*

\* \*\*Vaccinations:\*\* Last dose + Next due date.

\* \*\*Deworming:\*\* Last dose + Withdrawal status.

\* \*\*Issues:\*\* Active/Chronic conditions listed with severity badges.

\* \*\*Footer Action:\*\* `\[View Complete Health History\]` (Opens dedicated screen grouped by category).

### 25.3.6 Card 6: Offspring (Conditional)

\*\*Visibility:\*\* Hidden if `offspring\_count == 0`.

\*\*Header Summary:\*\* "3 Calves (2 Female, 1 Male)".

\*\*Content:\*\* List of direct offspring cards.

\* \*\*Card UI:\*\* Calf Photo + Name + Tag + Age/Status Badge (Active/Sold).

\* \*\*Interaction:\*\* Tapping a calf card navigates to the \*Offspring's\* Profile.

\* \*\*AI Analysis:\*\* "Genetic Performance" button (Optional) compares offspring stats to mother.

### 25.3.7 Card 7: Activities Timeline (Default Collapsed)

\*\*Header Summary:\*\* "Last activity: Milk Recording (Today)".

\*\*Content:\*\*

\* \*\*Filter Tabs:\*\* `\[All\]` `\[Health\]` `\[Breeding\]` `\[Financial\]`.

\* \*\*Timeline:\*\* Chronological list of all events linked to this `animal\_id`.

\* \*\*Visuals:\*\* Icons match event type (e.g., Syringe for Vaccine, Flame for Heat).

\* \*\*Action:\*\* `\[View All Activities\]` opens the filtered global timeline.

---

## 25.4 Interaction & Action Systems

### 25.4.1 Context-Aware Quick Actions

Accessible via the Header Menu (⋮) or Long-Pressing the FAB. The menu items are dynamic based on the animal's biological state.

| Condition | Available Actions (Top Priority) |

| :--- | :--- |

| \*\*Breeding Female (Open)\*\* | Record Heat, Add Insemination, Add Health Record |

| \*\*Pregnant Female\*\* | Record Calving, Update PD Result, Change Status |

| \*\*Lactating\*\* | Record Milk (Individual), Dry Off |

| \*\*Calf\*\* | Record Dehorning (if age appropriate), Update Weight |

| \*\*All Animals\*\* | Add Vaccination, Add Deworming, Add Photo, Change Status, Delete |

### 25.4.2 Edit Workflow

\* \*\*Trigger:\*\* `\[Edit Details\]` button.

\* \*\*Behavior:\*\* Opens `Animal Master Form` in "Edit Mode".

\* \*\*Constraints:\*\*

\* \*\*Locked Fields:\*\* Species, Gender (Adults), DOB (if validated).

\* \*\*Editable Fields:\*\* Name, Tag (with warning), Breed, Group, Notes.

\* \*\*Save:\*\* Updates `IndexedDB` immediately and queues Sync.

### 25.4.3 Status Change (Archive)

\* \*\*Trigger:\*\* "Change Status" action.

\* \*\*Flow:\*\* Select New Status (Sold/Deceased/Transferred) -> Enter Reason/Price/Date -> Confirm.

\* \*\*Result:\*\* Animal moves to Archived tab; Alert generation stops; Financial transaction auto-created (if Sold).

### 25.4.4 Delete Protection

\* \*\*Trigger:\*\* "Delete Animal" action.

\* \*\*Safety Net:\*\* System displays a \*\*"Delete vs. Archive"\*\* intercept dialog detailing the cascade of data loss (linked records).

\* \*\*Hard Delete:\*\* Requires typing the Tag Number to confirm permanent removal.

---

## 25.5 AI Integration (Screen Specific)

The \*\*AI Assistant Icon (✨)\*\* in the header is context-aware for this specific profile.

\* \*\*Context Payload:\*\* When tapped, the system feeds the AI: Animal ID, Species, Age, Reproductive Status, Recent Health History, and Production Data.

\* \*\*Suggested Prompts:\*\*

\* "Why is \[Name\]'s milk production dropping?"

\* "When is the optimal time to breed \[Name\]?"

\* "Analyze \[Name\]'s profitability compared to the herd."

\* "Generate a health optimization plan for \[Name\]."

---

## 25.6 Performance & Offline Behavior

\* \*\*Load Time:\*\* < 400ms (Data fetched from local `IndexedDB` by `animal\_id`).

\* \*\*Image Loading:\*\* Lazy-loaded; placeholders used immediately.

\* \*\*Offline Mode:\*\* Full read/write capability. Users can edit details, record events, or change status while offline. Changes sync automatically when connectivity returns.

\* \*\*Caching:\*\* Breeding and Health history summaries are cached in the animal object to prevent expensive queries on initial load.

---

## 25.7 Export Functionality

\* \*\*Trigger:\*\* `\[Export Profile\]` button.

\* \*\*Format:\*\* PDF or Excel.

\* \*\*Options:\*\* "Basic Info Only" vs. "Complete History".

\* \*\*AI Summary:\*\* Toggle to include an AI-generated paragraph summarizing the animal's lifetime performance and value.

## Prompt:

# 26. Animal List Management Screen

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Screen Route:\*\* `/animals`

\*\*Component Type:\*\* Primary List View / Operational Hub

\*\*Architectural Role:\*\* Central directory for herd management, offering filtering, sorting, and direct access to animal-specific operations.

---

## 26.1 Screen Overview & Layout Architecture

The Animal List Management Screen is designed as a high-performance, virtualized list view capable of handling herds ranging from 5 to 1,000+ animals. It serves as the primary gateway for viewing herd composition, identifying animals requiring attention via visual indicators, and executing record-level operations.

### 26.1.1 Layout Structure

\* \*\*Header (Fixed):\*\* Universal application header with context-specific tools (Search, AI, Filter).

\* \*\*Quick Filter Bar (Sticky):\*\* Horizontal scrolling chips for rapid state filtering.

\* \*\*Main Content Area (Scrollable):\*\* Virtualized list of animal cards.

\* \*\*Floating Action Button (Fixed):\*\* Context-aware action trigger anchored to the bottom-right.

---

## 26.2 Header & Navigation Specifications

\*\*Dimensions:\*\* Fixed height \*\*60px\*\*, Z-Index `100`.

### 26.2.1 Header Elements

| Section | Element | Behavior |

| :--- | :--- | :--- |

| \*\*Left\*\* | \*\*Back Arrow / Hamburger\*\* | Navigates to Dashboard or opens Navigation Drawer (depending on entry point). |

| \*\*Center\*\* | \*\*Title & Count\*\* | Displays \*\*"Animals List"\*\*. <br> Dynamic counter: `(125)` total or `(18)` filtered. Updates in real-time. |

| \*\*Right\*\* | \*\*Search Icon (🔍)\*\* | Opens full-screen Global Search overlay with text, voice, and QR scanning capabilities. |

| | \*\*AI Assistant (✨)\*\* | Context-aware. Pre-loads prompt: \*"Which animals are due for vaccination?"\* or \*"Compare top milk producers"\*. |

| | \*\*Filter Icon (⚙️)\*\* | Opens the Advanced Filter Panel (Slide-up bottom sheet). |

| | \*\*More Options (⋮)\*\* | Dropdown for "Select Multiple" (Batch Mode), "Import/Export", "View Archived". |

---

## 26.3 Filtering & Sorting Logic

### 26.3.1 Quick Filter Chips (Sticky Bar)

Located immediately below the header. Horizontal scroll container.

\* \*\*Behavior:\*\* Single-tap toggle. Multiple chips can be active (AND logic).

\* \*\*Default Chips:\*\* `\[Active\]`, `\[Cows\]`, `\[Buffaloes\]`, `\[Milking\]`, `\[Pregnant\]`, `\[Heifers\]`, `\[Alerts\]`.

\* \*\*Visual State:\*\*

\* \*Inactive:\* Gray border, white background.

\* \*Active:\* Primary Blue background, white text.

\* \*\*"Clear All" Action:\*\* Appears at the end of the list when any filter is active.

### 26.3.2 Advanced Filter Panel (Modal)

Accessed via the Filter Icon. Supports complex query construction.

| Section | Selection Type | Options | Data Source |

| :--- | :--- | :--- | :--- |

| \*\*Status\*\* | Multi-select | Active (Default), Sold, Deceased, Transferred. | `active\_status` |

| \*\*Species\*\* | Radio | All, Cow, Buffalo. | `species` |

| \*\*Gender\*\* | Radio | All, Male, Female. | `gender` |

| \*\*Prod. Stage\*\* | Multi-select | Milking, Pregnant, Dry, Open, Barren, Calved. | `production\_status` |

| \*\*Groups\*\* | Multi-select | Milking Group, Dry Group, Hospital, Custom Groups. | `group\_assignment` |

| \*\*Alert Status\*\* | Radio | All, Has Alerts, Urgent (Red), No Alerts (Green). | Derived from `alerts` table |

### 26.3.3 Sorting Logic

Accessible via "More Options" or a dedicated sort button in the filter panel.

1. \*\*Status (Default):\*\* Prioritizes animals needing attention (Red Alert → Yellow Alert → Green Active → Gray Archived).

2. \*\*Name (A-Z):\*\* Alphabetical.

3. \*\*Tag Number:\*\* Alphanumeric sort (e.g., GJ-1, GJ-2, GJ-10).

4. \*\*Age (Youngest):\*\* Date of Birth descending.

5. \*\*Last Activity:\*\* Most recently updated records first (`updated\_at`).

---

## 26.4 Animal Card Design (List Item)

Each animal is represented by a standardized card component designed for high information density and scanability.

### 26.4.1 Card Anatomy

\* \*\*Dimensions:\*\* Full width (mobile), Grid (tablet). Padding: 12px.

\* \*\*Visual Status Indicator:\*\* 4px wide colored strip on the left edge OR colored ring around the photo.

\* 🔴 \*\*Red:\*\* Urgent/Overdue Alert.

\* 🟠 \*\*Orange:\*\* Action Due Today.

\* 🟡 \*\*Yellow:\*\* Upcoming Task / Watchlist.

\* 🟢 \*\*Green:\*\* Active & Healthy (No alerts).

\* ⚪ \*\*Gray:\*\* Archived.

### 26.4.2 Content Layout

\* \*\*Left: Avatar (56x56px)\*\*

\* Circular photo thumbnail.

\* \*\*Fallback:\*\* Species-specific SVG icon (Cow/Buffalo/Calf) if no photo exists.

\* \*\*Center: Primary Info\*\*

\* \*\*Line 1 (Title):\*\* \*\*Name\*\* (Bold, 16px) + `(Tag Number)` (Regular, Gray). Example: \*\*Ganga\*\* (GJ-101).

\* \*\*Line 2 (Subtitle):\*\* `Breed` • `Age` • `Status`. Example: Gir • 3y 2m • Pregnant.

\* \*\*Line 3 (Context):\*\* Dynamic context based on priority.

\* \*If Alert:\* "Vaccination Overdue (2 days)" (Red text).

\* \*If Milking:\* "12.5 L/day (Avg)" (Blue text).

\* \*Default:\* "Last active: 2 days ago".

\* \*\*Right: Action Chevron\*\*

\* Simple `>` icon indicating tappability.

### 26.4.3 Interaction Gestures

\* \*\*Single Tap:\*\* Navigates to \*\*Individual Animal Profile (Screen 3)\*\*.

\* \*\*Long Press:\*\* Opens \*\*Quick Actions Context Menu\*\* (Bottom Sheet).

---

## 26.5 Quick Actions Context Menu

Triggered via long-press on an animal card. Provides shortcut access to common operations without entering the full profile. Options are \*\*context-aware\*\* (filtered by animal sex/age).

| Action | Icon | Condition | Target Destination |

| :--- | :--- | :--- | :--- |

| \*\*View Profile\*\* | 👁️ | Always | `/animals/:id/profile` |

| \*\*Record Heat\*\* | 🔥 | Female, >13mo, Not Pregnant | `/breeding/heat/new` (Pre-filled) |

| \*\*Add Insemination\*\* | 💉 | Female, >13mo, Open | `/breeding/ai/new` (Pre-filled) |

| \*\*Record Calving\*\* | 🐄 | Female, Pregnant | `/breeding/calving/new` (Pre-filled) |

| \*\*Add Vaccination\*\* | 💉 | Active | `/health/vaccine/new` (Pre-filled) |

| \*\*Add Health Record\*\* | 🏥 | Active | `/health/treatment/new` (Pre-filled) |

| \*\*Record Milk\*\* | 🥛 | Female, Milking | `/milk/individual/new` (Pre-filled) |

| \*\*Change Status\*\* | 🔄 | Active | Status Change Dialog (Sold/Deceased) |

| \*\*Edit Details\*\* | ✏️ | Always | Animal Master Form (Edit Mode) |

| \*\*Delete\*\* | 🗑️ | Always | Delete Confirmation (with Archive nudge) |

---

## 26.6 Context-Aware Floating Action Button (FAB)

\*\*Position:\*\* Fixed, Bottom-Right.

\*\*Visual:\*\* Primary Color Circle (56px) with \*\*Plus (+)\*\* icon overlaying a small \*\*Cow\*\* silhouette.

\* \*\*Action:\*\* Tapping the FAB on this screen directly opens the \*\*Add New Animal Form\*\*.

\* \*\*Rationale:\*\* Bypasses the generic "Quick Actions" menu to streamline the most likely intent on this specific screen.

---

## 26.7 Performance & User Experience

### 26.7.1 Virtualization & Pagination

\* \*\*Implementation:\*\* Uses `react-window` or similar virtualization to render only visible list items.

\* \*\*Infinite Scroll:\*\*

\* Initial Load: 20 records.

\* Threshold: Loads next 20 records when user scrolls within 500px of bottom.

\* Loading State: Subtle spinner at list footer.

### 26.7.2 Pull-to-Refresh

\* \*\*Action:\*\* Swipe down from top of list.

\* \*\*Behavior:\*\* Triggers an immediate sync check with Firestore and refreshes the local `IndexedDB` query.

\* \*\*Feedback:\*\* "Syncing..." spinner → "Updated just now" toast.

### 26.7.3 Empty States

\* \*\*No Animals (Zero State):\*\* Large illustration of a farm. Text: \*"Your herd is empty. Add your first animal to get started."\* Button: \[Add Animal\].

\* \*\*No Search/Filter Results:\*\* Illustration of a magnifying glass. Text: \*"No animals found matching 'Holstein' in 'Milking Group'."\* Button: \[Clear Filters\].

---

## 26.8 Technical Implementation Details

### 26.8.1 Data Source & Caching

\* \*\*Primary Source:\*\* `IndexedDB` (Local First).

\* \*\*Table:\*\* `animals`.

\* \*\*Query Cache:\*\* Results of complex filter queries are cached in memory for 5 minutes or until a write operation invalidates them (as per V11.4 optimizations).

### 26.8.2 Indexing Strategy

To ensure `<200ms` query performance, specific compound indexes are utilized (from Section 34 of Hand-off):

\* \*\*Index 6:\*\* `animal\_id + status + production\_stage` (For tab filtering).

\* \*\*Index 7:\*\* `farmer\_id + species + breed + status` (For breed/species filtering).

\* \*\*MiniSearch:\*\* Client-side full-text search index is used for Name/Tag filtering with transliteration support.

### 26.8.3 Auto-Archive Integration

The list automatically excludes animals marked as `Sold`, `Deceased`, or `Transferred` from the default view unless the "Archived" filter/tab is explicitly selected. This utilizes the `status` field index.

---

## 26.9 Accessibility (A11y)

\* \*\*Screen Readers:\*\*

\* Cards have `aria-label`: \*"Ganga, Cow, Active, Pregnant, Alert: Vaccination Overdue"\*.

\* Status colors use text alternatives (e.g., "Urgent" for Red).

\* \*\*Touch Targets:\*\* All interactive elements (Filter chips, Cards, FAB) meet minimum 48x48px target size.

\* \*\*Contrast:\*\* Text labels meet WCAG AA 4.5:1 contrast ratio against backgrounds.

## Prompt:

Here is the detailed technical specification for \*\*Section 27. Group Management System\*\*, synthesized from the provided handoff documents and architectural references.

# 27. Group Management System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Logical Organization & Batch Processing Layer

\*\*Architectural Role:\*\* Intermediate classification layer between individual Animal entities and Farm-level aggregation.

\*\*Dependencies:\*\* Animal Master System, Bulk Action Engine, Search & Filter Module.

---

## 27.1 System Overview & Objectives

The Group Management System provides a flexible organizational layer that allows farmers to categorize animals based on operational needs (e.g., "Barn A", "Sick Bay") rather than strictly biological status. While the \*\*Production Status\*\* (Milking/Dry/Pregnant) is biologically deterministic and automated, \*\*Groups\*\* are operationally defined and manually assigned.

### 27.1.1 Core Objectives

1. \*\*Operational Segmentation:\*\* Allow farmers to isolate specific subsets of the herd for physical management (e.g., "Feeding Group A").

2. \*\*Batch Processing Target:\*\* Serve as the primary selector for bulk actions (e.g., "Select 'Heifer Group' -> Record Deworming").

3. \*\*Reporting Granularity:\*\* Enable financial and production analysis per group to identify high-performing cohorts.

4. \*\*Hybrid Taxonomy:\*\* Support both immutable System Presets (Best Practice suggestions) and mutable User Custom Groups.

---

## 27.2 Group Taxonomy & Logic

The system distinguishes between three categories of groups to balance structure with flexibility.

### 27.2.1 Tier 1: System Presets (Immutable Suggestions)

These groups are hardcoded into the application logic as "Smart Defaults" but are not automatically assigned; they serve as quick-select options during onboarding and data entry.

| Group Name | Intended Use Case | Recommended Logic |

| :--- | :--- | :--- |

| \*\*Milking Group\*\* | Active producers. | Suggested for animals with `production\_status = 'Milking'`. |

| \*\*Dry Group\*\* | Pregnant/Resting animals. | Suggested for animals with `production\_status = 'Dry'`. |

| \*\*Heifer Group\*\* | Young females pre-calving. | Suggested for females 13mo+ who have not calved. |

| \*\*Calf Group\*\* | Young stock (0-12mo). | Suggested for animals with `age\_category = 'Calf'`. |

| \*\*Bull Group\*\* | Breeding males. | Suggested for animals with `gender = 'Male'`. |

### 27.2.2 Tier 2: Operational Presets (Mutable)

These are standard groups provided by the system but can be renamed or deleted by the user.

\* \*\*Hospital / Sick Bay:\*\* For animals currently undergoing treatment or quarantine.

\* \*\*Special Care:\*\* For elderly animals or those requiring specific nutritional attention.

\* \*\*Quarantine:\*\* For newly purchased animals during the observation period.

### 27.2.3 Tier 3: User Custom Groups

Users can create unlimited custom groups to match their physical farm layout or management style (e.g., "North Shed", "High Yielders", "Batch Oct-2025").

---

## 27.3 Data Model & Persistence

To maintain offline-first performance and schema simplicity, groups are handled via a hybrid storage approach.

### 27.3.1 Animal Record Assignment

On the individual animal record, group assignment is stored as a string. This denormalization ensures high-performance filtering without complex joins.

\* \*\*Table:\*\* `animals`

\* \*\*Field:\*\* `group\_assignment`

\* \*\*Type:\*\* `String` (Nullable)

\* \*\*Index:\*\* Compound Index (`farmer\_id` + `group\_assignment`) for rapid filtering.

### 27.3.2 Group Definitions Storage

The list of available groups is stored in the `farmers` table metadata to ensure consistency across dropdowns.

\* \*\*Table:\*\* `farmers`

\* \*\*Field:\*\* `custom\_groups\_list`

\* \*\*Type:\*\* `Array<String>`

\* \*\*Default Value:\*\* `\['Milking Group', 'Dry Group', 'Heifer Group', 'Calf Group', 'Bull Group', 'Hospital'\]`

\* \*\*Sync Strategy:\*\* Synced via Firebase to ensure the same dropdown options appear on all user devices.

---

## 27.4 User Interface & Interaction

### 27.4.1 Assignment in Forms

\*\*Location:\*\* Section 4 (Current Status & Group) of the \*\*Add New Animal Form\*\* and \*\*Edit Profile Form\*\*.

\* \*\*UI Component:\*\* Searchable Dropdown (Select/Combobox).

\* \*\*Behavior:\*\*

\* Displays list of existing groups from `custom\_groups\_list`.

\* \*\*"Create New" Feature:\*\* User can type a name that does not exist. The system prompts: \*"Create new group 'Barn B'?"\*. Upon confirmation, this string is saved to the animal record AND added to the `custom\_groups\_list` array locally and queued for sync.

### 27.4.2 Visual Representation (Chips/Badges)

\*\*Location:\*\* \*\*Individual Animal Profile\*\* (Key Stats Grid) and \*\*Animal List Cards\*\*.

\* \*\*Visual:\*\* Pill-shaped chip.

\* \*\*Style:\*\*

\* Background: Surface color (`#F3F4F6` or `gray-100`).

\* Text: Primary text color (`#1F2937` or `gray-800`).

\* Icon: Tiny group/users icon (`Lucide: Users`).

\* \*\*Interaction:\*\* Tapping the group chip on a profile acts as a deep link, navigating the user to the \*\*Animal List\*\*, pre-filtered by that specific group.

### 27.4.3 Group Management Screen

\*\*Location:\*\* Settings > Farm Profile > Manage Groups.

\* \*\*Functionality:\*\*

\* \*\*List View:\*\* Shows all active groups and the count of animals currently assigned to each.

\* \*\*Rename:\*\* Allows global renaming. \*Note: This triggers a batch update operation to update the `group\_assignment` string on all affected animal records.\*

\* \*\*Delete:\*\* Allows deletion of a group.

\* \*Validation:\* If animals are currently assigned, prompt user: \*"Reassign 5 animals to \[Select Group\] or set to Unassigned?"\*

---

## 27.5 Batch & Bulk Operations

The primary utility of groups is facilitating batch operations for health and breeding tasks.

### 27.5.1 Bulk Assignment (Organization)

\*\*Location:\*\* \*\*Animal List\*\* (Long-press selection mode).

1. User selects multiple animals via checkboxes.

2. Action Toolbar appears at bottom.

3. User selects \*\*"Assign Group"\*\*.

4. Modal opens with Group Dropdown.

5. Selection updates `group\_assignment` for all selected animal IDs in a single batch write.

### 27.5.2 Operational Targeting (Action)

\*\*Location:\*\* \*\*Vaccination/Deworming Forms\*\* (Batch Mode).

1. User enters Vaccination Form.

2. Selection Mode: Toggle from "Individual" to "Group".

3. Dropdown allows selecting "Heifer Group".

4. System auto-selects all active animals where `group\_assignment == 'Heifer Group'`.

5. User can manually deselect specific animals if exceptions exist (e.g., sick animal).

---

## 27.6 Integration with Reporting & Analytics

Groups serve as a primary dimension for comparative analytics, allowing farmers to A/B test management strategies.

### 27.6.1 Financial Reports

\* \*\*Per-Group Profitability:\*\* Reports allow filtering by Group to compare costs (Feed/Medical) vs. Income (Milk) for specific cohorts (e.g., "Are animals in Barn A outperforming Barn B?").

### 27.6.2 Production Analysis

\* \*\*Yield Comparison:\*\* The \*\*Milk Production\*\* dashboard widget allows toggling between "Herd Average" and "Group Average" to identify high-performing segments.

---

## 27.7 Logic & Validation Rules

### 27.7.1 Conflict Logic

\* \*\*Status vs. Group:\*\* There is \*\*NO\*\* hard validation enforcing alignment between Biological Status and Group.

\* \*Allowed:\* A cow with status `Milking` \*can\* be assigned to `Hospital Group`.

\* \*Rationale:\* Operational reality often deviates from biological perfection (e.g., a milking cow isolated for injury).

\* \*\*Multiple Groups:\*\* Current architecture supports \*\*Single Group Assignment\*\* per animal to maintain UI simplicity on mobile devices. (One animal = One Group).

### 27.7.2 Soft Deletion Handling

\* If a Group is deleted from the `custom\_groups\_list`, animals assigned to that group retain the string value until manually updated, but the group will no longer appear in the "Assign New" dropdowns to prevent new assignments to deprecated groups.

### 27.7.3 Synchronization

\* Group creation/renaming events are logged in the \*\*Activity Log\*\* (e.g., \*"Group 'Heifers 2024' created by Device A"\*).

\* Conflict Resolution: If Device A renames a group and Device B deletes it, the "Last-Write-Wins" logic applies to the `farmers` metadata document.

---

## 27.8 Accessibility & Localization

\* \*\*Translation:\*\* System Presets (Milking, Dry) are fully translated (Gujarati/Hindi/English) via `i18n` keys.

\* \*\*Custom Groups:\*\* User-defined custom groups are displayed exactly as entered (no translation), supporting mixed-script input (e.g., user can type "ઉત્તર શેડ" in Gujarati).

\* \*\*Touch Targets:\*\* Group chips in lists meet the \*\*44x44px\*\* minimum touch target size for ease of selection in field conditions.

## Prompt:

# 28. Photo Upload & Management

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Infrastructure / Media Handling Pipeline

\*\*Core Libraries:\*\* `browser-image-compression` (v2.0+), `idb` (IndexedDB Wrapper)

\*\*Architectural Goal:\*\* Zero-latency visual feedback with aggressive client-side compression to minimize rural bandwidth usage and storage costs.

---

## 28.1 Architectural Overview

The Photo Management module acts as a hybrid storage engine designed for intermittent connectivity. It decouples the \*user experience\* of adding a photo from the \*network operation\* of uploading it. The system employs an \*\*Optimistic UI\*\* pattern: images are processed, compressed, and stored locally immediately, allowing the user to continue their workflow while synchronization occurs transparently in the background.

### 28.1.1 The 3-Stage Processing Pipeline

To ensure performance on low-end devices (`< 2GB RAM`) and restricted networks (`2G/3G`), every image passes through a strict pipeline before persistence.

1. \*\*Acquisition:\*\* Native Camera Intent or Gallery Selection.

2. \*\*Transformation:\*\* Client-side resizing, format conversion (to JPEG/WebP), and compression.

3. \*\*Persistence:\*\*

\* \*\*Immediate:\*\* Write Blob to `IndexedDB` (Local).

\* \*\*Queued:\*\* Add reference to `sync\_queue`.

\* \*\*Eventual:\*\* Upload to \*\*Firebase Storage\*\* (Cloud).

---

## 28.2 Client-Side Processing Specification

Raw images from modern smartphone cameras (often 5MB - 12MB) are prohibitively large for rural data plans and app storage quotas. The system enforces strict compression \*before\* any storage occurs.

### 28.2.1 Compression Logic

\* \*\*Library:\*\* `browser-image-compression`

\* \*\*Target Output:\*\*

\* \*\*Format:\*\* `image/jpeg` (Universal compatibility).

\* \*\*Max Width/Height:\*\* `1024px` (Maintains sufficient detail for identification/OCR).

\* \*\*Quality:\*\* `0.7` (70%).

\* \*\*Max File Size:\*\* \*\*200KB\*\* (Hard limit).

\* \*\*Metadata Stripping:\*\* EXIF data (GPS, Camera Model) is stripped during compression to protect privacy, unless explicitly required for specific geo-tagged reports.

### 28.2.2 Processing Workflow

```javascript

// Pseudo-code for Pipeline

async function handleImageSelect(originalFile) {

const options = {

maxSizeMB: 0.2, // 200KB

maxWidthOrHeight: 1024,

useWebWorker: true // Prevent UI freeze

};

try {

const compressedFile = await imageCompression(originalFile, options);

return compressedFile; // Ready for IndexedDB & Upload

} catch (error) {

console.error("Compression failed:", error);

// Fallback: Use original if < 200KB, else reject

}

}

```

---

## 28.3 Storage Strategy & Schema

### 28.3.1 Cloud Storage Structure (Firebase)

Files are organized hierarchically to facilitate security rules and logical grouping.

\*\*Path Pattern:\*\*

`farmers/{farmer\_id}/{entity\_type}/{entity\_id}/{filename}`

\* \*\*Animal Profile:\*\* `farmers/uid\_123/animals/animal\_456/profile\_v1.jpg`

\* \*\*Receipts:\*\* `farmers/uid\_123/finance/txn\_789/receipt\_01.jpg`

\* \*\*Health:\*\* `farmers/uid\_123/health/rec\_999/wound\_01.jpg`

\*\*Naming Convention:\*\*

`{timestamp}\_{random\_string}.jpg` (e.g., `1715629400\_x8z9a.jpg`) ensures uniqueness and ordering.

### 28.3.2 Local Storage (IndexedDB)

To support offline viewing, images are stored as binary Blobs in the local database.

\* \*\*Store Name:\*\* `media\_store`

\* \*\*Key:\*\* `cloud\_path` (Matches the intended Firebase path).

\* \*\*Value:\*\* `{ blob: ArrayBuffer, created\_at: Timestamp, is\_synced: Boolean }`

\*\*Cache Eviction Policy:\*\*

To prevent device storage bloat, a \*\*Least Recently Used (LRU)\*\* eviction policy runs during the Nightly Audit (Section 8.1.4).

\* \*\*Cap:\*\* Max 100MB local media cache.

\* \*\*Logic:\*\* If cache > 100MB, delete oldest Blobs where `is\_synced == true`. (Cloud remains the source of truth).

---

## 28.4 Synchronization & Offline Handling

### 28.4.1 Upload Queue Integration

When a photo is saved locally:

1. The Blob is written to `media\_store`.

2. A metadata entry is added to the `sync\_queue` table with type `IMAGE\_UPLOAD`.

\* `payload: { local\_id: '...', target\_path: '...', mime\_type: 'image/jpeg' }`

### 28.4.2 Background Sync Process

\* \*\*Service Worker:\*\* Listens for `sync` events.

\* \*\*Execution:\*\*

1. Reads Blob from `media\_store`.

2. Initiates Resumable Upload to Firebase Storage.

3. \*\*On Success:\*\*

\* Updates `media\_store` entry: `is\_synced = true`.

\* Updates the parent entity (e.g., `animals` table) with the `downloadURL` string if necessary.

\* Removes task from `sync\_queue`.

4. \*\*On Failure (Network):\*\* Retains task in queue; exponentially backs off retry.

### 28.4.3 UI States

The UI must reflect the sync status to the user.

\* \*\*Pending:\*\* Image displays with a small "Cloud with Slash" icon or transparent spinner overlay.

\* \*\*Synced:\*\* Image displays clean.

\* \*\*Error:\*\* Image displays with Red Warning icon (Retry button available).

---

## 28.5 Use Cases & Constraints

### 28.5.1 Animal Profile Photos

\* \*\*Constraint:\*\* Max \*\*5 photos\*\* per animal.

\* \*\*Primary Photo:\*\* The most recent upload is flagged as `is\_primary`.

\* \*\*Usage:\*\* Used in Lists, Profiles, and generated PDF Reports.

### 28.5.2 Financial Receipts (OCR)

\* \*\*Resolution:\*\* Compression is relaxed slightly for receipts to ensure text legibility (`maxSizeMB: 0.5`, `maxWidth: 1600`).

\* \*\*Security:\*\* These images are never public. STRICT security rules apply.

\* \*\*OCR Trigger:\*\* Uploading a receipt triggers a Cloud Function to process text (Section 31 - AI Modules).

### 28.5.3 Health & Diagnosis

\* \*\*Context:\*\* Photos of wounds, skin conditions, or medicine labels.

\* \*\*AI Analysis:\*\* Used by the Gemini AI module for visual diagnostics (e.g., "Is this Lumpy Skin Disease?").

\* \*\*Privacy:\*\* These images are retained for medical history but are flagged `sensitive`.

---

## 28.6 Security & Access Control

### 28.6.1 Firebase Security Rules

Access is strictly scoped to the authenticated user.

```javascript

match /farmers/{userId}/{allPaths=\*\*} {

// Only the owner can read/write their own files

allow read, write: if request.auth != null && request.auth.uid == userId;

// File size and type validation at server level

allow write: if request.resource.size < 1 \* 1024 \* 1024 // Max 1MB server limit

&& request.resource.contentType.matches('image/.\*');

}

```

### 28.6.2 Signed URLs

\* \*\*Direct Access:\*\* The app uses the Firebase SDK to fetch `downloadURLs`.

\* \*\*Sharing:\*\* If a farmer shares an animal profile via WhatsApp, the system generates a \*\*publicly accessible but obfuscated\*\* URL for the image that allows caching but prevents directory enumeration.

---

## 28.7 Error Handling & Recovery

### 28.7.1 Storage Quota Exceeded

\* \*\*Firebase Free Tier:\*\* Spark Plan allows 5GB.

\* \*\*Logic:\*\* If the quota is approached (checked via Cloud Function hook):

\* \*\*User Alert:\*\* "Storage nearly full. Older photos will be archived."

\* \*\*Action:\*\* System blocks new uploads until space is cleared or plan upgraded (future feature).

### 28.7.2 Corrupt Uploads

\* \*\*Validation:\*\* MD5 hash checksum comparison between Local Blob and Cloud File after upload.

\* \*\*Recovery:\*\* If hash mismatch, trigger immediate retry.

### 28.7.3 File Type Restrictions

\* \*\*Input:\*\* Accepts `image/jpeg`, `image/png`, `image/heic`, `image/webp`.

\* \*\*Sanitization:\*\* All inputs are converted to `image/jpeg` to ensure consistency and prevent malicious payload execution via obscure image formats.

## Prompt:

# 29. Heat Tracking System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Breeding Logic & Predictive Engine

\*\*Dependencies:\*\* Animal Master, Alert System, AI (Insemination) Module, Gemini AI (Pattern Analysis)

\*\*Architectural Role:\*\* Primary data ingestion point for reproductive lifecycle management and fertility optimization.

---

## 29.1 System Overview & Objectives

The Heat Tracking System is the foundational component of the breeding module, designed to capture estrus (heat) observations. Unlike simple event logging, this system functions as a \*\*predictive engine\*\*. It aggregates historical data to calculate individual animal cycle patterns, predict future heat dates, and determine the optimal window for Artificial Insemination (AI).

### 29.1.1 Core Objectives

1. \*\*Prediction Accuracy:\*\* Achieve >90% heat detection accuracy through weighted cycle analysis.

2. \*\*Timing Optimization:\*\* Guide the farmer to the specific 12–18 hour window for AI to maximize conception rates.

3. \*\*Data Completeness:\*\* Support "Backward Linking" to auto-generate heat records when an AI is recorded without a preceding heat observation.

4. \*\*Pattern Recognition:\*\* Identify irregular cyclists (potential health issues) versus regular cyclists (optimal breeders).

---

## 29.2 Database Schema: `heat\_records`

The system utilizes the V11.4 normalized schema with dual-timestamp architecture for chronological integrity.

### 29.2.1 Field Definitions

\* \*\*`heat\_id`\*\*: (Primary Key) Firebase Auto-ID. Unique identifier.

\* \*\*`farmer\_id`\*\*: (Foreign Key) Owner reference for multi-tenant isolation.

\* \*\*`animal\_id`\*\*: (Foreign Key) Reference to the specific female animal.

\* \*\*`heat\_date`\*\*: (Date) The biological date the heat occurred. Validated against `server\_normalized\_at`.

\* \*\*`heat\_time\_period`\*\*: (Enum) Context for AI timing (`Morning` / `Afternoon` / `Evening`). Nullable.

\* \*\*`intensity`\*\*: (Enum) Evaluation of heat strength (`Strong`, `Moderate`, `Weak`, `Silent`, `Not Specified`). Critical for prediction weighting.

\* \*\*`symptoms\_observed`\*\*: (Array<String>) List of specific signs (e.g., "Mounting", "Mucus Discharge").

\* \*\*`cycle\_length\_days`\*\*: (Integer) Calculated interval from the previous valid heat record.

\* \*\*`linked\_ai\_id`\*\*: (Foreign Key) Reference to a subsequent AI record, establishing the Breeding Event Chain.

\* \*\*`entry\_method`\*\*: (Enum) `Manual`, `Voice`, `Auto\_From\_AI`.

\* \*\*`is\_auto\_generated`\*\*: (Boolean) Flag for records created via Backward Linking logic.

\* \*\*`notes`\*\*: (Text) Qualitative observations.

---

## 29.3 Data Entry Interface (Dual-Mode Form)

The interface employs the V11.2 \*\*Optional Fields Strategy\*\*, offering two distinct entry modes to balance speed with detail.

### 29.3.1 Quick Entry Mode (Field-First)

Designed for rapid data capture in the barn.

\* \*\*Animal Selection:\*\* Searchable dropdown.

\* \*Filter Logic:\* Shows only Active Females, Age > 13 months. Excludes animals currently confirmed "Pregnant".

\* \*Visual Context:\* Displays "Days Open" (e.g., "Ganga - 45 days open").

\* \*\*Heat Date:\*\* Date picker. Defaults to Today.

\* \*\*Heat Intensity:\*\* Radio buttons. Defaults to "Not Specified" if skipped.

### 29.3.2 Detailed Entry Mode (Precision Breeding)

Expands to include all Quick Entry fields plus:

\* \*\*Heat Time:\*\* Radio buttons (`Morning`, `Afternoon`, `Evening`).

\* \*Logic:\* Used to calculate the "AI Traffic Light" indicator.

\* \*\*Symptoms:\*\* Multi-select chips (Mounting, Bellowing, Swollen Vulva, Clear Discharge).

\* \*Validation:\* If "Standing Heat" is selected, Intensity auto-suggests "Strong".

\* \*\*Notes:\*\* Text area for behavioral observations.

### 29.3.3 Voice-First Entry (AI Powered)

\* \*\*Trigger:\*\* Tap Microphone icon.

\* \*\*Command:\*\* "Record strong heat for Ganga seen this morning."

\* \*\*Processing:\*\* Gemini AI parses intent:

\* `Animal`: Ganga (fuzzy match to Tag ID)

\* `Intensity`: Strong

\* `Date`: Today

\* `Time`: Morning

\* \*\*Confirmation:\*\* Pre-fills the form for user review.

---

## 29.4 Predictive Algorithms & Business Logic

### 29.4.1 Weighted Cycle Prediction

The system calculates the \*\*Expected Next Heat Date\*\* using a weighted average of the last 3-5 historical records.

\* \*\*Weighting Factors:\*\*

\* \*\*Strong Heat:\*\* 1.5x weight (High confidence).

\* \*\*Moderate Heat:\*\* 1.0x weight (Standard).

\* \*\*Weak/Silent:\*\* 0.7x weight (Low confidence).

\* \*\*Calculation:\*\* `Sum(Interval \* Weight) / Sum(Weights)`.

\* \*\*Fallback:\*\* If history < 2 records, defaults to standard \*\*21 days\*\*.

### 29.4.2 AI Timing Guidance (The "Traffic Light")

Based on the `heat\_time\_period` input, the system displays a visual guide for when to perform Artificial Insemination.

| Heat Observation | Optimal AI Window (Green) | Acceptable (Yellow) |

| :--- | :--- | :--- |

| \*\*Morning\*\* (5 AM - 12 PM) | Same Day Evening | Next Day Morning |

| \*\*Afternoon\*\* (12 PM - 5 PM) | Same Day Evening OR Next Morning | Next Day Afternoon |

| \*\*Evening\*\* (5 PM - 10 PM) | Next Day Morning | Next Day Afternoon |

### 29.4.3 Regularity Assessment

The system analyzes the variance (standard deviation) of cycle lengths.

\* \*\*Regular:\*\* Variance ±2-3 days. (Green indicator)

\* \*\*Irregular:\*\* Variance >5 days. (Red indicator - suggests veterinary consult for cystic ovaries or nutritional deficits).

---

## 29.5 Backward Linking & Auto-Generation (V11.3)

To maintain data integrity when a farmer records an AI without a preceding heat record, the system employs \*\*Backward Linking\*\*.

1. \*\*Trigger:\*\* User creates an AI Record.

2. \*\*Check:\*\* System scans for a Heat Record within the preceding 48 hours.

3. \*\*Action (If Missing):\*\*

\* \*\*Prompt:\*\* "No heat recorded for this AI. Auto-generate heat record?"

\* \*\*Auto-Generation:\*\* Creates a `heat\_records` entry.

\* `heat\_date`: AI Date minus 1 day.

\* `intensity`: "Not Specified".

\* `is\_auto\_generated`: True.

\* `entry\_method`: `Auto\_From\_AI`.

4. \*\*Linkage:\*\* The new Heat ID is written to the AI record's `linked\_heat\_id` field.

---

## 29.6 Alert Integration

The Heat Tracking System drives specific alerts in the Alert Engine.

### 29.6.1 Heat Expected Alert

\* \*\*Trigger:\*\* 2 days before the predicted date (calculated via Weighted Cycle Prediction).

\* \*\*Priority:\*\* Yellow (Upcoming) → Orange (Due Today).

\* \*\*Auto-Clear:\*\* Automatically dismissed if a new Heat or AI record is created for the animal.

\* \*\*Reappearance:\*\* If no heat is recorded after 18-24 days post-AI (potential negative pregnancy), the alert resumes logic based on the \*previous\* cycle.

---

## 29.7 User Interface Specifications

### 29.7.1 Heat Tracking List View

\*\*Route:\*\* `/breeding/heat-records`

A specialized list view optimized for analyzing patterns.

\* \*\*Card Layout:\*\*

\* \*\*Header:\*\* Animal Name + Tag.

\* \*\*Primary Data:\*\* Date + Time + Intensity (Color-coded Badge).

\* \*Strong:\* Red Badge.

\* \*Moderate:\* Orange Badge.

\* \*Weak:\* Yellow Badge.

\* \*\*Cycle Info:\*\* "21 days since last heat" (Calculated field).

\* \*\*Context:\*\* "Regular Cycle" or "Irregular" badge.

\* \*\*Visual History:\*\* A visual "sparkline" or dot-plot showing the last 5 intervals to visualize regularity.

### 29.7.2 Deletion Protection

To prevent orphaned breeding chains:

\* \*\*Constraint:\*\* If a Heat Record is linked to an AI Record (`linked\_ai\_id` is not null).

\* \*\*Action:\*\* User attempts delete.

\* \*\*Warning:\*\* "This heat record is linked to an AI event. Deleting it will decouple the breeding history. Continue?"

\* \*\*Soft Delete:\*\* Data is flagged `deleted: true` but retained for 30 days before purge.

---

## 29.8 Validation Rules (Category A & B)

\* \*\*Future Dates:\*\* Blocked. Heat cannot be in the future.

\* \*\*Frequency Cap:\*\* Warning if a new heat is recorded < 10 days from a previous heat ( biologically unlikely, suggests split heat or error).

\* \*\*Pregnancy Conflict:\*\* Warning if recording heat for an animal marked "Pregnant". (Prompt: "Animal is marked Pregnant. Is this a heat return/abortion?"). This ensures status transitions are intentional.

## Prompt:

# 30. Artificial Insemination (AI) System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Entry & Lifecycle Management

\*\*Architectural Role:\*\* Critical bridge between Heat Detection and Calving/Lactation cycles.

\*\*Dependencies:\*\* Animal Master, Heat Records, Financial System, Alert Engine, Google Gemini API.

---

## 30.1 System Overview

The Artificial Insemination (AI) System is the pivotal component of the breeding management module. It manages the recording, tracking, and outcome analysis of insemination events. Unlike simple data logging, this system acts as a logic engine that predicts calving dates, schedules pregnancy diagnosis (PD) tests, and automatically invalidates breeding attempts based on biological signals (heat return).

### 30.1.1 Core Capabilities

\* \*\*Integrated Workflow:\*\* Tightly couples Heat records to AI records to track conception rates based on timing.

\* \*\*Backward Linking (V11.3):\*\* Automatically generates missing Heat records if an AI is recorded without a precursor, ensuring data continuity for cycle prediction.

\* \*\*Dual-Mode Entry:\*\* Supports both "Quick Entry" (field-optimized) and "Detailed Entry" (record-keeping) modes.

\* \*\*Outcome Management:\*\* Manages the transition of AI records from "Pending" to "Successful" (Pregnant) or "Failed" (Open) based on PD tests or subsequent heat events.

---

## 30.2 Database Schema: `ai\_records`

This table serves as the primary source of truth for breeding attempts. It includes fields for the event itself and the subsequent pregnancy check.

### 30.2.1 Table Definition

\* \*\*`ai\_id`\*\*: (Primary Key) UUID / Firebase Auto-ID.

\* \*\*`farmer\_id`\*\*: (Foreign Key) Owner reference for tenant isolation.

\* \*\*`animal\_id`\*\*: (Foreign Key) Reference to the female animal.

\* \*\*`ai\_date`\*\*: (Date, Required) The date of insemination. Serves as day 0 for gestation calculations.

\* \*\*`ai\_time`\*\*: (Time, Optional) Used to calculate the Heat-to-AI interval (optimal window 12-18 hours).

\* \*\*`heat\_date`\*\*: (Date, Reference) The date of the heat event that prompted this AI.

\* \*\*`bull\_type`\*\*: (String, Optional) Name, Tag, or Breed of the sire.

\* \*\*`semen\_quality`\*\*: (String, Optional) User notes on straw quality/motility.

\* \*\*`ai\_technician`\*\*: (String, Optional) Name of the inseminator (for performance tracking).

\* \*\*`cost`\*\*: (Decimal, Optional) Service fee. Triggers financial transaction creation.

\* \*\*`pd\_test\_scheduled`\*\*: (Date, Computed) Automatically set to `ai\_date` + 75 days.

\* \*\*`pd\_test\_result`\*\*: (Enum) `Pending` (Default), `Positive` (Pregnant), `Negative` (Failed), `Inconclusive`.

\* \*\*`expected\_calving\_date`\*\*: (Date, Computed) Calculated only if PD is Positive/Pending.

\* \*\*`heat\_record\_missing`\*\*: (Boolean) Flag indicating if this AI was entered without a prior heat record.

\* \*\*`auto\_generated\_heat\_id`\*\*: (Foreign Key) Link to a system-created placeholder heat record.

\* \*\*`is\_successful`\*\*: (Boolean) Derived field based on final PD result and calving.

### 30.2.2 Indexing Strategy

To ensure <200ms list loading performance, the following compound indexes are enforced in IndexedDB:

1. \*\*`ai\_date + pd\_test\_result`\*\*: Optimizes queries for "Pending PD Tests" and "Success Rate" calculations.

2. \*\*`farmer\_id + animal\_id + ai\_date (DESC)`\*\*: Optimizes the retrieval of the breeding history timeline for specific animals.

---

## 30.3 Data Entry Workflows

The system employs a dual-mode strategy to accommodate different user contexts (busy field work vs. detailed evening record keeping).

### 30.3.1 Mode 1: Quick Entry (3 Fields)

Designed for speed during the insemination procedure.

1. \*\*Female Animal:\*\* Searchable dropdown. Filters for Active females, Age > 13 months, Status = Open.

2. \*\*Heat Date Reference:\*\* Auto-suggests the most recent heat date.

3. \*\*AI Date:\*\* Defaults to "Today".

### 30.3.2 Mode 2: Detailed Entry (Comprehensive)

Includes all Quick Entry fields plus:

\* \*\*AI Time:\*\* Logic checks for realistic service hours (7 AM - 7 PM).

\* \*\*Bull/Semen Information:\*\*

\* \*Option A (Registered):\* Dropdown from Cooperative Catalog (e.g., "Gir Premium - GP-101").

\* \*Option B (Local):\* Free text entry.

\* \*Default:\* "Unknown Bull" if skipped.

\* \*\*Technician:\*\* Auto-complete based on previously entered names.

\* \*\*Cost:\*\* Numeric input.

### 30.3.3 Logic: AI-to-Heat Backward Linking (V11.3 Feature)

To maintain the integrity of cycle prediction algorithms, every AI record \*must\* have a mathematical predecessor (a Heat event).

\* \*\*Scenario:\*\* Farmer records AI but forgot to record the Heat yesterday.

\* \*\*System Action:\*\* The system detects the missing heat record.

\* \*\*User Prompt:\*\* "No heat record found for yesterday. Create one automatically?"

\* \*Choice A (Yes):\* System generates a Heat Record dated `AI Date - 12 hours`, flagged as `is\_auto\_generated`, and links it.

\* \*Choice B (No):\* AI record is saved with `heat\_record\_missing = true`. User is warned that cycle predictions will be less accurate.

---

## 30.4 Business Rules & Validation

### 30.4.1 Validation Rules (Category A & B)

\* \*\*Biological Impossibility:\*\* Cannot record AI for Male animals, Calves (<13 months), or animals currently confirmed Pregnant.

\* \*\*Date Logic:\*\* AI Date cannot be in the future. AI Date cannot be \*before\* the referenced Heat Date.

\* \*\*Duplicate Check:\*\* Hard block if an AI record already exists for the same animal on the same date.

### 30.4.2 Realistic Timing Constraints (V11.3)

The system applies logic based on rural service availability.

\* \*\*Constraint:\*\* AI technicians are typically unavailable between 7 PM and 7 AM.

\* \*\*Warning:\*\* If a user logs an AI time during these night hours, a soft warning appears: "Verify time. AI services are typically unavailable at night." This prevents AM/PM confusion errors.

### 30.4.3 Auto-Fail Logic (The "Heat Return" Rule)

The system monitors for biological signals that contradict a pending pregnancy.

\* \*\*Trigger:\*\* User records a new Heat event or new AI event for an animal.

\* \*\*Condition:\*\* The animal has a previous AI record dated >18 days ago with `pd\_test\_result = 'Pending'`.

\* \*\*Action:\*\* The system automatically marks the \*previous\* AI record as `pd\_test\_result = 'Negative'` (Failed).

\* \*\*Rationale:\*\* Physiologically, if an animal returns to heat 18+ days after insemination, the previous conception failed. This automates record cleanup.

---

## 30.5 Pregnancy Diagnosis (PD) Integration

The AI System integrates PD testing directly into the lifecycle of the AI record, rather than treating it as a disconnected event.

### 30.5.1 PD Fields within AI Record

\* \*\*Schedule:\*\* Upon saving an AI record, `pd\_test\_scheduled` is calculated (`AI Date` + 75 days).

\* \*\*Alert:\*\* A "Pregnancy Check Due" alert is queued for that date.

### 30.5.2 Result Recording

Users can update the result via the AI Record Detail view or the Alert Action.

\* \*\*Positive:\*\*

\* Animal Status updates to \*\*Pregnant\*\*.

\* `expected\_calving\_date` is solidified.

\* "Calving Expected" alert is scheduled.

\* "Dry Off" alert is scheduled (Expected Calving - 75/90 days).

\* \*\*Negative:\*\*

\* Animal Status remains/reverts to \*\*Open\*\*.

\* "Heat Expected" alert is re-calculated based on cycle history.

\* \*\*Inconclusive:\*\*

\* Status remains Pending.

\* PD Alert is snoozed for 7 days.

---

## 30.6 Financial Integration

The AI module acts as a source for the Financial Transaction System.

\* \*\*Trigger:\*\* Value entered in the `cost` field of the AI form.

\* \*\*Action:\*\* Auto-generates an \*\*Expense\*\* transaction.

\* \*\*Category:\*\* `Breeding & Reproduction > AI Service Fee`.

\* \*\*Description:\*\* "AI Service - \[Animal Name\] - \[Bull Name\]".

\* \*\*Linkage:\*\* The transaction is hard-linked to the `ai\_record\_id`, ensuring that if the AI record is deleted, the financial entry is flagged for review.

---

## 30.7 User Interface Specifications

### 30.7.1 AI Records List View (Screen 12)

\* \*\*Route:\*\* `/breeding/ai-records`

\* \*\*Sorting:\*\* Default is Date (Newest First).

\* \*\*Card Anatomy:\*\*

\* \*\*Header:\*\* Date | Animal Name (Bold) | Tag

\* \*\*Body:\*\* Bull Name | Technician Name

\* \*\*Status Badge:\*\*

\* ⏳ \*\*Pending:\*\* (Yellow) Awaiting PD test. Shows "PD Due: \[Date\]".

\* ✅ \*\*Pregnant:\*\* (Green) PD Positive. Shows "Calving: \[Date\]".

\* ❌ \*\*Failed:\*\* (Red) PD Negative or Heat Returned.

\* \*\*Quick Actions:\*\* "Update PD Result" (if pending), "View Profile".

### 30.7.2 AI Breeding Recommendations (Visual Widget)

Displayed on the Heat Record form and Animal Profile.

\* \*\*Logic:\*\* Calculates optimal window (Heat Time + 12 to 18 hours).

\* \*\*Visual:\*\*

\* \*\*Green Zone:\*\* Optimal timing.

\* \*\*Yellow Zone:\*\* Acceptable timing (0-12 hrs or 18-24 hrs).

\* \*\*Red Zone:\*\* Low probability (>24 hrs).

---

## 30.8 Analytics & Reporting

Data from this system feeds into the \*\*Breeding Performance Report\*\*.

\* \*\*Conception Rate:\*\* (Total Positive PDs / Total AI Attempts) × 100.

\* \*\*Services per Conception:\*\* Average number of AI records required to achieve one Positive PD.

\* \*\*Bull Performance:\*\* Success rates grouped by `bull\_type`.

\* \*\*Technician Efficiency:\*\* Success rates grouped by `ai\_technician`.

---

## 30.9 AI & Gemini Integration (V11.3)

\* \*\*Optimization:\*\* The Gemini AI analyzes the `ai\_records` history to identify animals with "Silent Heat" or "Repeat Breeder" patterns.

\* \*\*Recommendations:\*\* "Ganga has failed 3 consecutive AIs with Bull GP-101. Consider switching bulls or scheduling a veterinary reproductive exam."

\* \*\*Cycle Prediction:\*\* Uses AI dates as proxy heat dates to predict the next estrus cycle if the AI fails.

## Prompt:

# 31. Pregnancy Detection (PD) System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Logic Engine & Data Entry Module

\*\*Architectural Role:\*\* Critical decision gate in the breeding lifecycle, determining the transition from "Breeding Mode" to "Gestation Mode" or "Re-breeding Mode."

\*\*Dependencies:\*\* Artificial Insemination (AI) System, Animal Master (Status Machine), Alert Engine, Financial Transaction System.

---

## 31.1 System Overview & Objectives

The Pregnancy Detection (PD) System is not merely a data entry form but a \*\*state transition engine\*\*. It manages the verification of Artificial Insemination (AI) outcomes. Unlike standalone veterinary records, this module is tightly coupled with the AI record that preceded it. It serves as the authoritative source for updating an animal's biological status (Open vs. Pregnant), scheduling future events (Calving, Dry Off), and calculating herd fertility metrics.

### 31.1.1 Core Capabilities

1. \*\*Integrated Lifecycle:\*\* PD tests are logically treated as the \*outcome\* of an AI event, not isolated health checks.

2. \*\*Automated State Transitions:\*\* A "Positive" result triggers a cascade of updates (Status change, Alert generation, Expected Calving Date confirmation).

3. \*\*Heat Return Logic:\*\* Automatically invalidates pending PD tests if a biological heat event is observed >18 days post-insemination.

4. \*\*Dual-Mode Entry:\*\* Supports rapid status updates via the AI List (Quick Action) and detailed veterinary logging (Detailed Form).

---

## 31.2 Database Schema & Data Model

The system utilizes a dual-storage strategy: the \*current\* status is denormalized onto the `ai\_records` table for performance, while the specific test event is logged in the `pregnancy\_tests` table for historical audit trails (e.g., handling re-tests).

### 31.2.1 Primary Integration: `ai\_records` Table

These fields on the AI record represent the \*\*current breeding status\*\* of that specific attempt.

| Field Name | Type | Description | Logic/Constraint |

| :--- | :--- | :--- | :--- |

| `pd\_test\_result` | `Enum` | Current outcome status. | `\['Pending', 'Positive', 'Negative', 'Inconclusive'\]` (Default: 'Pending') |

| `pd\_test\_date` | `Date` | Date of the \*latest\* test. | Validated via `server\_normalized\_at`. |

| `pd\_test\_scheduled` | `Date` | Calculated target date. | `ai\_date` + 75 days. |

| `expected\_calving\_date` | `Date` | Confirmed due date. | Nullable. Set only if `pd\_test\_result == 'Positive'`. |

| `is\_successful` | `Boolean` | Derived success flag. | `true` if Pregnant; `false` if Negative/Heat Return. |

### 31.2.2 Historical Log: `pregnancy\_tests` Table

Used for the immutable record of the veterinary examination.

\* \*\*`pd\_id`\*\*: (Primary Key) Firebase Auto-ID.

\* \*\*`ai\_id`\*\*: (Foreign Key) Links to the specific insemination event.

\* \*\*`animal\_id`\*\*: (Foreign Key) Reference to the female animal.

\* \*\*`test\_date`\*\*: (Date, Required) When the physical exam occurred.

\* \*\*`days\_post\_ai`\*\*: (Integer, Calculated) `test\_date - ai\_records.ai\_date`.

\* \*\*`result`\*\*: (Enum) The clinical result found.

\* \*\*`method`\*\*: (Enum) `Rectal Palpation`, `Ultrasound`, `Blood Test`, `Urine Test`.

\* \*\*`veterinarian`\*\*: (String, Optional) Name of the professional performing the diagnosis.

\* \*\*`cost`\*\*: (Decimal, Optional) Service fee (triggers Expense Record).

\* \*\*`notes`\*\*: (Text) Observations (e.g., "Fetal heartbeat detected", "Cystic ovary suspected").

\* \*\*`timestamps`\*\*: `created\_at`, `updated\_at`, `server\_normalized\_at` (Dual-Timestamp Architecture).

---

## 31.3 Logic & State Machine (Outcomes)

The system enforces strict business logic based on the PD result.

### 31.3.1 Outcome A: Positive (Pregnant)

\* \*\*Trigger:\*\* User selects "Pregnant" status.

\* \*\*Biological Logic:\*\*

\* \*\*Animal Status:\*\* Updates from `Open` → `Pregnant`.

\* \*\*Production Stage:\*\* Updates to include `Pregnant` (e.g., `Milking + Pregnant`).

\* \*\*Heifer Logic:\*\* If animal is a Heifer, status remains `Heifer` (does not become Cow/Buffalo until Calving). Internal flag `has\_conceived = true`.

\* \*\*System Actions:\*\*

\* \*\*Calving Calculation:\*\* Sets `expected\_calving\_date`:

\* \*Cow:\* AI Date + 280 days.

\* \*Buffalo:\* AI Date + 310 days.

\* \*\*Alert Generation:\*\*

\* Creates \*\*"Calving Expected"\*\* alert (Due: Expected Date).

\* Creates \*\*"Dry Period"\*\* alerts (Phase 1 triggers 92 days pre-calving).

\* \*\*Cleanup:\*\* Auto-dismisses the "PD Test Due" alert.

### 31.3.2 Outcome B: Negative (Not Pregnant)

\* \*\*Trigger:\*\* User selects "Not Pregnant".

\* \*\*Biological Logic:\*\*

\* \*\*Animal Status:\*\* Reverts/Remains `Open`.

\* \*\*Failure Tracking:\*\* Increments `failed\_ai\_count` for the animal.

\* \*\*System Actions:\*\*

\* \*\*Alert Generation:\*\* Creates \*\*"Re-breed Needed"\*\* alert (Priority: Orange).

\* \*\*Prediction:\*\* Re-calculates "Next Heat Expected" based on the animal's historical cycle pattern.

\* \*\*Cleanup:\*\* Auto-dismisses "PD Test Due" alert.

### 31.3.3 Outcome C: Inconclusive

\* \*\*Trigger:\*\* User selects "Inconclusive" (e.g., test too early).

\* \*\*System Actions:\*\*

\* \*\*Status:\*\* Remains `Pending`.

\* \*\*Alert Handling:\*\* Snoozes the "PD Test Due" alert for \*\*7 days\*\* (or user-defined retest date).

### 31.3.4 Outcome D: Auto-Fail (Heat Return)

\* \*\*Trigger:\*\* User records a \*\*Heat Event\*\* > 18 days after an AI event that is still `Pending`.

\* \*\*Logic:\*\* Biologically, a return to heat implies the pregnancy failed.

\* \*\*System Action:\*\*

\* Auto-updates previous AI record: `pd\_test\_result = 'Negative'`.

\* Log Reason: `System Auto-Fail (Heat Return Observed)`.

\* User Notification: Toast message \*"Previous AI marked as failed due to new heat record."\*

---

## 31.4 Data Entry Interfaces

### 31.4.1 Integrated Update (Quick Action)

Accessible directly from the \*\*AI Records List\*\* or \*\*Alert Card\*\*. Designed for 5-second updates.

\* \*\*UI:\*\* Small Modal / Bottom Sheet.

\* \*\*Fields:\*\*

1. \*\*Result:\*\* Segmented Control (`Positive` | `Negative`).

2. \*\*Date:\*\* Defaults to Today.

\* \*\*Action:\*\* Updates `ai\_records` directly. Does not require full form entry.

### 31.4.2 Detailed Form (Full Veterinary Record)

Accessible via "Add PD Test" in Quick Actions or Animal Profile.

\* \*\*Field 1: Related AI Record (Required):\*\*

\* \*Input:\* Dropdown showing pending AIs.

\* \*Validation:\* Must link to an existing AI event within the last 60-120 days.

\* \*Warning:\* If selected AI date is < 60 days ago: \*"Testing early. Reliability may be low."\*

\* \*\*Field 2: Test Method (Optional):\*\*

\* \*Input:\* Dropdown (Rectal Palpation, Ultrasound).

\* \*\*Field 3: Expected Calving Date (Conditional):\*\*

\* \*Visibility:\* Only if Result = Positive.

\* \*Default:\* Auto-calculated standard gestation.

\* \*Editability:\* User can override if Vet estimates different fetal age.

\* \*\*Field 4: Cost (Optional):\*\*

\* \*Input:\* Numeric (₹). Triggers integration with \*\*Financial Module\*\*.

---

## 31.5 Alert System Integration

### 31.5.1 "Pregnancy Check Due" Alert

\* \*\*Trigger:\*\* 75 days post-AI (Configurable 60-90 days in Settings).

\* \*\*Priority Escalation:\*\*

\* \*\*Yellow (Upcoming):\*\* Days 60-74.

\* \*\*Orange (Due):\*\* Day 75-84.

\* \*\*Red (Overdue):\*\* Day 85+.

\* \*\*Actions:\*\* \[Update Result\], \[View Animal\], \[Snooze\].

---

## 31.6 Financial & Analytics Integration

### 31.6.1 Financial Transaction

If `cost` is entered during the PD record creation:

\* \*\*Auto-Create:\*\* Expense Transaction.

\* \*\*Category:\*\* `Breeding & Reproduction > Pregnancy Testing`.

\* \*\*Linkage:\*\* Transaction ID linked to `pregnancy\_tests` record for audit trail.

### 31.6.2 Breeding Analytics

The PD System feeds the \*\*Breeding Performance Report\*\*:

\* \*\*Conception Rate:\*\* (Total Positives / Total PD Tests) %.

\* \*\*Services per Conception:\*\* Average number of AI records per confirmed Positive PD.

\* \*\*Days Open:\*\* Tracking the gap between calving and successful conception.

---

## 31.7 Validation & Business Rules (Category A & B)

1. \*\*Prerequisite Check:\*\* A PD Test \*cannot\* be created without a preceding AI Record.

\* \*Exception:\* \*\*Purchased Pregnant Animal Flow\*\* (See Section 35.1) allows creating an "External Pregnancy" record without internal AI history.

2. \*\*Date Logic:\*\* Test Date cannot be \*before\* AI Date.

3. \*\*Duplicate Prevention:\*\* Warn if a PD result already exists for the selected AI ID.

4. \*\*Status Locking:\*\* If a \*\*Calving Record\*\* exists linked to this pregnancy, the PD Result is \*\*LOCKED\*\* to `Positive` and cannot be edited to `Negative` to preserve lineage integrity.

---

## 31.8 User Experience (UX) Specifications

\* \*\*Positive Result Feedback:\*\*

\* Animation: Confetti or Success Checkmark.

\* Toast: \*"Congratulations! \[Animal\] is pregnant. Calving expected \[Date\]."\*

\* Prompt: \*"Schedule Dry-Off Reminder?"\* (If not auto-set).

\* \*\*Negative Result Feedback:\*\*

\* Tone: Supportive/Neutral.

\* Toast: \*"Status updated to Open. Watch for next heat."\*

\* Recommendation: \*"View Heat Prediction"\* button.

## Prompt:

# 32. Calving Record System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Breeding Logic & Lifecycle Event Manager

\*\*Architectural Role:\*\* Critical transition point connecting Breeding (Pregnancy termination) to Production (Lactation start) and Herd Management (New animal creation).

\*\*Dependencies:\*\* Animal Master System, AI/Breeding System, Alert Engine, Financial System, Activity Log.

---

## 32.1 Architectural Overview & Objectives

The Calving Record System is not merely a data entry form; it is a complex state machine trigger. Recording a calving event initiates a cascade of database updates, status transitions, and future scheduling across the entire application ecosystem.

### 32.1.1 Core Objectives

1. \*\*Lifecycle Transition:\*\* Transition the mother from "Pregnant" to "Milking" via a temporary "Recently Calved" state.

2. \*\*Herd Expansion:\*\* Automatically create and link new Animal Master records for offspring (Single or Twin).

3. \*\*Health Criticality:\*\* Trigger immediate high-priority alerts for colostrum feeding and neonatal care.

4. \*\*Data Continuity:\*\* Link the birth to the specific Artificial Insemination (AI) record that caused the pregnancy, closing the breeding loop.

---

## 32.2 Database Schema: `calving\_records`

The schema is designed to capture the biological event, the outcome for the offspring, and the health status of the mother in a single transaction.

### 32.2.1 Table Definition

\* \*\*`calving\_id`\*\*: (Primary Key) UUID / Firebase Auto-ID.

\* \*\*`farmer\_id`\*\*: (Foreign Key) Owner reference.

\* \*\*`mother\_id`\*\*: (Foreign Key) Reference to the dam (must be a female animal).

\* \*\*`pd\_test\_id`\*\*: (Foreign Key, Nullable) Link to the specific pregnancy diagnosis record confirmed prior to this birth.

\* \*\*`calving\_date`\*\*: (Date) The biological birth date. Serves as the DOB for the calf.

\* \*\*`calving\_time`\*\*: (Time, Optional) Used for calculating precise colostrum feeding windows (0-2 hours).

\* \*\*`calving\_type`\*\*: (Enum) `Normal` (Unassisted), `Assisted` (Manual help), `C-Section` (Surgical).

\* \*\*`calving\_ease`\*\*: (Integer 1-5) Standardized scoring: 1 (Easy) to 5 (Extreme Difficulty).

\* \*\*`number\_of\_calves`\*\*: (Enum) `Single`, `Twin`.

\* \*\*`lactation\_number`\*\*: (Integer) Auto-incremented from the mother's previous record.

\* \*\*`mother\_condition`\*\*: (Enum) `Excellent`, `Good`, `Fair`, `Poor`, `Critical`.

\* \*\*`placenta\_expelled`\*\*: (Boolean) Critical health indicator.

\* \*\*`colostrum\_fed`\*\*: (Boolean) Critical calf survival indicator.

\* \*\*`veterinarian\_involved`\*\*: (Boolean) Flag for cost/medical tracking.

\* \*\*`cost`\*\*: (Decimal) Total expenses associated with the birth (Vet fees + Medicine).

\* \*\*`notes`\*\*: (Text) Qualitative observations.

\* \*\*`photos`\*\*: (Array<URL>) Visual documentation of the calf/mother.

### 32.2.2 Linked Table: `calf\_details`

To support twin births without schema duplication, specific calf data is stored in a linked table or JSON array.

\* \*\*`calf\_animal\_id`\*\*: (Foreign Key) Link to the newly created Animal Master record for the calf.

\* \*\*`gender`\*\*: (Enum) Male/Female.

\* \*\*`birth\_weight\_kg`\*\*: (Decimal).

\* \*\*`status\_at\_birth`\*\*: (Enum) `Alive & Healthy`, `Weak`, `Stillborn`, `Died Shortly After`.

---

## 32.3 Data Entry Interfaces (Dual-Mode)

The system supports Quick Entry for rapid field recording and Detailed Entry for comprehensive record-keeping.

### 32.3.1 Mode 1: Quick Entry (5 Fields)

Designed for immediate capture during or right after the event.

1. \*\*Mother:\*\* Searchable dropdown (Filters: Pregnant females).

2. \*\*Calving Date:\*\* Defaults to Today.

3. \*\*Calf Gender:\*\* Male/Female toggle.

4. \*\*Calf Health:\*\* Healthy/Weak/Dead.

5. \*\*Colostrum Fed:\*\* Yes/No toggle (Critical validation).

### 32.3.2 Mode 2: Detailed Entry (Comprehensive)

Includes all Quick Entry fields plus:

\* \*\*Calving Time:\*\* Time picker.

\* \*\*Calving Difficulty:\*\* Dropdown (Normal/Assisted/C-Section).

\* \*\*Complications:\*\* Multi-select (Retained Placenta, Prolapse, Milk Fever).

\* \*\*Birth Weight:\*\* Numeric input (kg).

\* \*\*Veterinarian Name:\*\* Text input.

\* \*\*Cost:\*\* Numeric input.

\* \*\*Photos:\*\* Upload capability.

---

## 32.4 Automated System Actions (The "Cascade")

Saving a calving record triggers a complex sequence of background operations (The "Cascade") to maintain data integrity across the farm.

### 32.4.1 Action 1: New Animal Creation (Auto-Calf)

The system automatically generates a new record in the `animals` table for the offspring.

\* \*\*Name:\*\* Auto-generated placeholder (e.g., "Ganga-C01") if not provided.

\* \*\*ID/Tag:\*\* Left blank for later assignment.

\* \*\*DOB:\*\* Set to `calving\_date`.

\* \*\*Dam (Mother):\*\* Linked to `mother\_id`.

\* \*\*Sire (Father):\*\* Auto-linked to the Bull used in the mother's last successful AI record.

\* \*\*Breed/Species:\*\* Inherited from Mother (unless cross-breed logic applies).

\* \*\*Status:\*\* "Active" (unless Stillborn).

### 32.4.2 Action 2: Mother Status Transition

\* \*\*Production Stage:\*\* Updates from `Pregnant` → `Recently Calved` (Day 0-7).

\* \*Note:\* After 7 days, a scheduled task updates this to `Milking`.

\* \*\*Lactation Counter:\*\* `current\_lactation` incremented by 1.

\* \*\*Status Flags:\*\* `is\_pregnant` set to `false`; `is\_milking` set to `true`.

### 32.4.3 Action 3: Alert Logic Execution

\* \*\*Clear:\*\* "Calving Expected" alert is dismissed.

\* \*\*Clear:\*\* "Dry Period" alerts are dismissed.

\* \*\*Create (Health):\*\* "Colostrum Feeding Check" (Due in 6 hours).

\* \*\*Create (Management):\*\* "Dehorning Due" (For Cow calves only, set for +28 days).

\* \*\*Create (Breeding):\*\* "Post-Calving Breeding Window" (Set for +90 days).

### 32.4.4 Action 4: Financial Transaction

\* If `cost > 0`, an Expense transaction is auto-generated.

\* \*\*Category:\*\* `Livestock Care > Calving Expenses`.

\* \*\*Description:\*\* "Calving - \[Mother Name\]".

---

## 32.5 Business Rules & Validation

### 32.5.1 Prerequisite Checks (Category D Validation)

\* \*\*Rule:\*\* A calving record ideally requires a preceding "Pregnant" status.

\* \*\*Scenario:\*\* If user records calving for an "Open" animal.

\* \*\*Action:\*\*

\* \*Smart Prompt:\* "No pregnancy record found. Is this a purchased animal or a missing record?"

\* \*Auto-Fix:\* If user confirms, system backfills a "Placeholder AI" and "Positive PD" record to maintain biological logic.

### 32.5.2 Biological Constraints

\* \*\*Future Dates:\*\* Calving date cannot be in the future.

\* \*\*Frequency:\*\* Minimum 240 days must have passed since the mother's \*previous\* calving date.

\* \*\*Twin Logic:\*\* If "Twin" is selected, the form dynamically expands to require gender/status for \*two\* calves.

### 32.5.3 Data Integrity (Deletion Protection)

\* \*\*Constraint:\*\* A Calving Record cannot be simply deleted if it has linked offspring.

\* \*\*Error Message:\*\* "Cannot delete calving record because calf \[ID\] is linked. Please delete or archive the calf record first."

---

## 32.6 AI & Intelligence Integration

### 32.6.1 AI Name Suggestions (Gemini API)

\* \*\*Trigger:\*\* "Suggest Name ✨" button next to Calf Name field.

\* \*\*Context Sent:\*\* Mother's name, Calf Gender, Breed, Date (for astrological/festival relevance).

\* \*\*Output:\*\* 5 culturally appropriate names (e.g., "Gauri", "Nandi").

### 32.6.2 Calving Ease Analysis

\* The system aggregates `calving\_ease` scores over time.

\* \*\*Insight:\*\* "Bull \[Bull Name\] is associated with 40% difficult births. Consider using for mature cows only."

---

## 32.7 User Interface Specifications

### 32.7.1 List View (Calving History)

\* \*\*Route:\*\* `/breeding/calving-records`

\* \*\*Display:\*\* Chronological list.

\* \*\*Card Info:\*\* Date, Mother Name, Calf Gender Icon (♂/♀), Outcome Badge (Alive/Dead).

\* \*\*Visual Cues:\*\*

\* 🟢 Green border: Normal/Healthy.

\* 🔴 Red border: Stillborn/Died.

\* 🟠 Orange border: Assisted/Difficult.

### 32.7.2 Detail View

\* \*\*Linkage:\*\* Tappable links to Mother's Profile and Calf's Profile.

\* \*\*Timeline:\*\* Visual placement within the mother's lactation cycle.

\* \*\*Media:\*\* Gallery of uploaded photos (if any).

## Prompt:

# 33. Breeding History & Timeline

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Screen Route:\*\* `/animals/:animal\_id/breeding-history`

\*\*Component Type:\*\* Complex List View / Timeline Visualization

\*\*Architectural Role:\*\* comprehensive historical view of an animal's reproductive life, organizing scattered events (Heat, AI, PD, Calving) into logical biological cycles (Lactations).

---

## 33.1 Architectural Overview & Logic

The Breeding History module transforms raw database records into a structured narrative. Unlike a simple chronological list, this system groups events by \*\*Lactation Cycle\*\*. This allows farmers to analyze reproductive efficiency per cycle (e.g., "How many AIs did it take to conceive in Lactation 2 vs. Lactation 3?").

### 33.1.1 Grouping Logic (Lactation Cycles)

The view parses the animal's history into discrete sections based on `calving\_records`:

1. \*\*Before First Calving (Heifer Stage):\*\* Contains all events prior to `lactation\_number = 1`.

2. \*\*Lactation N:\*\* Contains all events starting from Calving N up to (but not including) Calving N+1.

3. \*\*Current Cycle:\*\* The open-ended period following the most recent calving (or the current period if never calved).

### 33.1.2 Event Chaining Visualization

To provide visual clarity on reproductive success, the system draws connecting lines between related events within a cycle:

\* \*\*Successful Chain:\*\* Heat (Date X) → AI (Date X+1) → PD Positive (Date X+75) → Calving. (Rendered with \*\*Green\*\* connectors).

\* \*\*Failed Chain:\*\* Heat → AI → PD Negative / Heat Return. (Rendered with \*\*Red\*\* termination indicators).

\* \*\*Broken Chain:\*\* AI recorded without preceding Heat (indicated by "Backfilled/Auto-generated" styling).

---

## 33.2 Screen Layout & UI Specifications

### 33.2.1 Header & Navigation (Sticky)

\* \*\*Left:\*\* Back Arrow (Navigates to Individual Animal Profile).

\* \*\*Center:\*\*

\* \*\*Title:\*\* "Breeding History"

\* \*\*Subtitle:\*\* `\[Animal Name\] (\[Tag\]) • \[Breed\] • \[Age\]`

\* \*\*Right:\*\*

\* \*\*Filter Icon (⚙️):\*\* Opens filtering bottom sheet (Date, Event Type).

\* \*\*Export Icon (📤):\*\* Triggers PDF/Excel generation.

### 33.2.2 Summary Statistics Dashboard (Top Section)

A fixed, non-scrollable summary card providing high-level metrics for the animal's lifetime performance.

| Metric | Display Format | Logic/Calculation |

| :--- | :--- | :--- |

| \*\*Total Inseminations\*\* | `Integer` | Count of all `ai\_records` for this animal. |

| \*\*Success Rate\*\* | `Percentage` | `(Successful Pregnancies / Total AIs) \* 100`. Color-coded (Green >70%, Yellow 50-70%, Red <50%). |

| \*\*Calves Born\*\* | `Total (M/F)` | E.g., "3 (2F, 1M)". derived from `calving\_records`. |

| \*\*Avg. Calving Interval\*\* | `Days` | Average days between consecutive `calving\_date` entries. Target: 365-400 days. |

| \*\*Heat Consistency\*\* | `Label` | "Regular (21d)" or "Irregular". Derived from `heat\_records` variance analysis. |

---

## 33.3 Main Content: Lactation Cycle Lists

The core view consists of collapsible accordion sections, one for each lactation cycle, sorted descending (Current Cycle at top).

### 33.3.1 Section Header (Collapsed State)

Each accordion header summarizes the cycle's outcome.

\* \*\*Title:\*\* "Lactation \[N\]" or "Heifer Stage".

\* \*\*Status Badge:\*\*

\* \*\*Current:\*\* (Green) Ongoing cycle.

\* \*\*Completed:\*\* (Gray) Past cycle ended by next calving.

\* \*\*Date Range:\*\* `\[Start Date\] - \[End Date/Present\]`

\* \*\*Efficiency Metric:\*\* "2 AIs • 1 Calf" (Quick summary of effort vs. result).

\* \*\*Offspring Link:\*\* If cycle ended in birth, display clickable Calf Name/Tag (Deep link to Calf Profile).

### 33.3.2 Expanded Timeline Content

When expanded, the section displays a vertical timeline of events.

#### \*\*A. Heat Record Entry\*\*

\* \*\*Icon:\*\* 🔥 (`Flame`, Orange/Red based on intensity).

\* \*\*Primary Text:\*\* "Heat Observed - \[Intensity\]".

\* \*\*Secondary Text:\*\* Date • Time • "Symptoms: \[List\]".

\* \*\*Visual Context:\*\* If linked to a subsequent AI, a vertical line connects them down to the next entry.

#### \*\*B. Artificial Insemination (AI) Entry\*\*

\* \*\*Icon:\*\* 💉 (`Syringe`, Pink).

\* \*\*Primary Text:\*\* "Insemination".

\* \*\*Secondary Text:\*\* Date • Bull: `\[Bull Name\]` • Tech: `\[Name\]`.

\* \*\*Cost Badge:\*\* `₹\[Amount\]` (if financial tracking enabled).

\* \*\*Context:\*\* If `heat\_record\_missing == true`, displays "⚠️ No heat recorded" warning badge.

#### \*\*C. Pregnancy Diagnosis (PD) Entry\*\*

\* \*\*Icon:\*\* 🔬 (`Microscope` or `Clipboard`).

\* \*\*Primary Text:\*\* "PD Test: \[Result\]".

\* \*\*Status Indicators:\*\*

\* \*\*Positive:\*\* Green text + Checkmark. Shows "Exp. Calving: \[Date\]".

\* \*\*Negative:\*\* Red text + X. Triggers "Failed Cycle" visual break.

\* \*\*Pending:\*\* Yellow text + Hourglass.

#### \*\*D. Calving Entry (Cycle Terminator)\*\*

\* \*\*Icon:\*\* 🐄 (`Cow+Calf`, Green).

\* \*\*Primary Text:\*\* "Calving - \[Type\]" (e.g., Normal, Assisted).

\* \*\*Secondary Text:\*\* Date • Calf: `\[Gender\] \[Weight\]`kg.

\* \*\*Link:\*\* Tappable Calf Name (navigates to Calf Profile).

\* \*\*Visual:\*\* Ends the timeline line for this cycle.

---

## 33.4 Analytics & Performance Section (Bottom)

Located below the timeline, this section utilizes charts to visualize trends.

1. \*\*Conception Rate Trend:\*\* Line chart showing success rate over lactations.

2. \*\*Services Per Conception:\*\* Bar chart showing how many AIs were needed for each successful pregnancy (Lower is better).

3. \*\*Calving Interval:\*\* Timeline visualization comparing actual intervals against the 365-day target.

---

## 33.5 Interaction & Management

### 33.5.1 Detail View

Tapping any timeline entry opens a \*\*Detail Modal\*\* containing:

\* Full record data (notes, timestamps, user ID).

\* \*\*Quick Actions:\*\*

\* \*For AI:\* "Update PD Result", "Edit Record", "View Receipt".

\* \*For Calving:\* "View Calf Profile", "Edit Health Data".

### 33.5.2 Editing & Deletion Rules

\* \*\*Cascading Deletion Prevention:\*\* The system blocks deletion of a Calving record if a linked Calf record exists. User must archive/delete the calf first.

\* \*\*Locked History:\*\* PD Tests linked to a "Calved" event are read-only to preserve history integrity.

---

## 33.6 Export Functionality

\* \*\*Formats:\*\* PDF (Print-ready report), Excel (Data analysis).

\* \*\*Scope Options:\*\*

\* "Current Lactation Only"

\* "Lifetime History"

\* "Failed Attempts Only" (for vet analysis).

\* \*\*AI Summary (V9.0 Feature):\*\* Option to include an AI-generated paragraph summarizing the animal's fertility issues (e.g., "Ganga shows repeated silent heats in Lactation 2. Consider nutritional review.").

---

## 33.7 Technical Implementation Details

### 33.7.1 Data Fetching & Indexing

To ensure `<300ms` load time for animals with long histories:

\* \*\*Index:\*\* IndexedDB uses the compound index `\[animal\_id + record\_type + date\]` to fetch all breeding-related records in a single range query.

\* \*\*In-Memory Grouping:\*\* The client application performs the "Lactation Grouping" logic after fetching the flat list of records, sorting them by `server\_normalized\_at` timestamp.

### 33.7.2 Placeholder Records (Purchased Animals)

If the animal was purchased pregnant:

\* The timeline renders a \*\*"Placeholder AI"\*\* entry.

\* \*\*Visual:\*\* Marked with a Blue Diamond badge ("External/Estimated").

\* \*\*Tooltip:\*\* "Record created based on purchase information."

### 33.7.3 Empty States

\* \*\*No Records:\*\* Display illustration of a cow/calf. Text: "No breeding history found. Start by recording a Heat or AI." Button: `\[Record Heat\]`.

\* \*\*Heifer:\*\* Display "Pre-breeding stage. Record first heat when observed."

## Prompt:

# 34. Heat Cycle Prediction Logic

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Algorithmic Engine / Business Logic

\*\*Architectural Role:\*\* Predictive Analytics & Decision Support

\*\*Dependencies:\*\* `heat\_records`, `ai\_records`, `animals`, `Alert Engine`, `IndexedDB` (Cache)

---

## 34.1 System Overview & Objectives

The Heat Cycle Prediction Logic is a deterministic algorithmic engine designed to analyze historical reproductive data to forecast future estrus events. Unlike simple calendar reminders, this system employs a \*\*Weighted Moving Average (WMA)\*\* model that adjusts predictions based on the \*intensity\* and \*regularity\* of previous observations.

### 34.1.1 Core Objectives

1. \*\*Precision Forecasting:\*\* Predict the next estrus date with a confidence interval of ±2 days.

2. \*\*Timing Optimization:\*\* Calculate the specific 12-18 hour "Golden Window" for Artificial Insemination (AI) to maximize conception rates.

3. \*\*Health Anomaly Detection:\*\* Identify irregular cycling patterns (Cystic Ovaries, Anoestrus) by analyzing cycle variance.

4. \*\*Data Continuity:\*\* Integrate both explicit `heat\_records` and implicit heat signals from `ai\_records` to build a complete biological timeline.

---

## 34.2 Data Inputs & Normalization

The engine aggregates data from two primary sources to construct the "Cycle History."

### 34.2.1 Primary Inputs

1. \*\*Heat Records:\*\* Explicit observations recorded by the farmer.

\* \*Critical Field:\* `intensity` (Strong, Moderate, Weak, Silent).

2. \*\*AI Records:\*\* Insemination events (which imply a heat occurred \~12-24 hours prior).

\* \*Usage:\* Used as "Proxy Heat" events if no direct heat record exists.

### 34.2.2 Normalization Logic

Before analysis, records are normalized to standard UTC midnight timestamps (`server\_normalized\_at`) to prevent timezone shifts from affecting day-count calculations.

\* \*\*Filtering:\*\* Only records from the \*current\* reproductive phase (post-last-calving) are used for prediction. Historic data from previous lactations is archived for long-term trend analysis but excluded from immediate next-cycle prediction.

---

## 34.3 Core Prediction Algorithm: Weighted Moving Average

The system calculates the \*\*Expected Next Heat Date\*\* using a weighted analysis of the last 3-5 cycle intervals.

### 34.3.1 Weighting Factors

Weights are assigned based on the reliability of the observation. Stronger signs imply a more definitive biological event, thus carrying more weight in the prediction.

| Observation Intensity | Weight Factor | Rationale |

| :--- | :--- | :--- |

| \*\*Strong / Very Strong\*\* | \*\*1.5x\*\* | Clear standing heat; high confidence anchor point. |

| \*\*Moderate\*\* | \*\*1.0x\*\* | Standard observation; baseline reliability. |

| \*\*Weak\*\* | \*\*0.7x\*\* | Subtle signs; lower confidence, potentially false positive. |

| \*\*Silent\*\* | \*\*0.5x\*\* | Inferred heat; lowest confidence. |

| \*\*AI Record (Proxy)\*\* | \*\*1.0x\*\* | Implied biological event; standard reliability. |

### 34.3.2 Algorithm Execution

1. \*\*Sort\*\* records chronologically.

2. \*\*Calculate Intervals\*\* (\$I\$) between consecutive dates (\$D\_n - D\_{n-1}\$).

3. \*\*Apply Weights\*\* (\$W\$) to each interval based on the intensity of the \*terminating\* record.

4. \*\*Compute Weighted Average (\$Avg\_{cycle}\$):\*\*

\$\$Avg\_{cycle} = \\frac{\\sum (I \\times W)}{\\sum W}\$\$

5. \*\*Project Next Date:\*\*

\$\$Date\_{next} = Date\_{last} + Avg\_{cycle}\$\$

### 34.3.3 Fallback Mechanics

\* \*\*Insufficient Data (< 2 records):\*\* System defaults to species-standard cycle lengths.

\* \*\*Cow:\*\* 21 Days.

\* \*\*Buffalo:\*\* 21 Days.

\* \*\*Outlier Exclusion:\*\* Intervals < 10 days (Split Heat) or > 45 days (Missed Heat) are flagged as outliers and excluded from the average calculation to prevent skewing.

---

## 34.4 Cycle Regularity Analysis

The system analyzes the variance (Standard Deviation) of the intervals to assign a "Regularity Score" to the animal.

### 34.4.1 Classification Thresholds

| Status | Variance Criteria | UX Indicator | Biological Implication |

| :--- | :--- | :--- | :--- |

| \*\*Regular\*\* | Deviation ≤ 2 days | 🟢 Green Badge | Healthy reproductive system. High AI success probability. |

| \*\*Slightly Irregular\*\* | Deviation 3-5 days | 🟡 Yellow Badge | Monitor nutrition/stress. Standard fertility. |

| \*\*Irregular\*\* | Deviation > 5 days | 🔴 Red Badge | Potential reproductive issue (Cysts/Nutrition). Vet consult recommended. |

### 34.4.2 Dashboard Integration

\* \*\*Animal Profile:\*\* Displays "Cycle Pattern: Regular (21 days)" in the Breeding History card.

\* \*\*Alert Generation:\*\* Irregular animals trigger a "Reproductive Health Review" suggestion in the AI Insights module.

---

## 34.5 AI Timing Guidance (The "Traffic Light" System)

This logic determines the optimal window for Artificial Insemination relative to the observed heat start time.

### 34.5.1 The "Golden Window" Rule

Veterinary science dictates the optimal AI window is \*\*12 to 18 hours\*\* after the onset of standing heat.

### 34.5.2 Calculation Logic

Based on the `heat\_time\_period` input:

| Heat Observed | Time Range | Optimal AI Window (Green Zone) | Acceptable AI Window (Yellow Zone) |

| :--- | :--- | :--- | :--- |

| \*\*Morning\*\* | 5 AM - 12 PM | \*\*Same Day Evening\*\* (5 PM - 10 PM) | Next Day Morning (before 10 AM) |

| \*\*Afternoon\*\* | 12 PM - 5 PM | \*\*Next Day Morning\*\* (5 AM - 10 AM) | Same Day Late Evening |

| \*\*Evening\*\* | 5 PM - 10 PM | \*\*Next Day Morning\*\* (8 AM - 12 PM) | Next Day Afternoon |

### 34.5.3 Realistic Availability Constraints (V11.3)

The system applies a "Service Availability Mask" (7 AM - 7 PM).

\* If the \*Optimal Window\* falls entirely during night hours (e.g., 2 AM - 5 AM), the system expands the recommendation to the \*\*earliest available slot\*\* (e.g., "7:00 AM sharp") with a specialized urgency notice.

---

## 34.6 Validation & Anomaly Detection

To ensure data integrity, specific biological rules validate user inputs before they affect the prediction model.

### 34.6.1 Short Cycle Warning (Split Heat)

\* \*\*Trigger:\*\* New heat recorded \*\*< 14 days\*\* after previous heat.

\* \*\*Logic:\*\* Biologically unlikely to be a true new cycle. Often indicates "Split Heat" (hormonal fluctuation) or data entry error.

\* \*\*System Action:\*\*

\* Display Warning: "Unusually short cycle detected ({X} days)."

\* Recommendation: "Consult vet if pattern continues."

\* \*Effect on Prediction:\* This interval is \*\*excluded\*\* from the Weighted Average calculation to avoid reducing the predicted cycle length to \~10 days.

### 34.6.2 Long Cycle Warning (Missed Heat)

\* \*\*Trigger:\*\* New heat recorded \*\*> 35 days\*\* after previous heat.

\* \*\*Logic:\*\* Indicates a "Missed Heat" (farmer failed to observe the intermediate cycle).

\* \*\*System Action:\*\*

\* Display Warning: "Long interval detected ({X} days). Likely missed a heat cycle."

\* \*Effect on Prediction:\* The system attempts to divide the interval by 21. If the remainder is small (e.g., 42 days = 2 \* 21), it treats it as two regular cycles rather than one long irregular one.

---

## 34.7 Alert Integration

The prediction logic directly drives the \*\*Alert Engine\*\*.

### 34.7.1 "Heat Expected" Alert

\* \*\*Creation Trigger:\*\* Upon recording a Heat or AI event.

\* \*\*Target Date:\*\* \$Date\_{next}\$ (Calculated via WMA).

\* \*\*Alert Lifecycle:\*\*

\* \*\*T-2 Days (Yellow):\*\* "Heat expected for Ganga in 2 days."

\* \*\*T-0 Days (Orange):\*\* "Heat expected TODAY. Watch for signs."

\* \*\*T+3 Days (Auto-Clear):\*\* If no heat recorded, alert auto-dismisses (assumed missed or silent).

\* \*\*Regeneration:\*\* If a PD Test returns \*\*Negative\*\*, the system immediately regenerates the "Heat Expected" alert using the last AI date as the anchor.

---

## 34.8 Edge Cases: AI-to-Heat Backward Linking

### 34.8.1 The "Proxy Heat" Problem

Farmers often record AI without recording the preceding heat. This creates data gaps.

### 34.8.2 Resolution Logic

1. \*\*Trigger:\*\* User enters AI record. System checks for Heat record in preceding 48 hours.

2. \*\*Action (If Missing):\*\*

\* System auto-generates a `heat\_record` linked to the AI.

\* \*\*Date:\*\* `AI\_Date` minus 12 hours (Standard heuristic).

\* \*\*Intensity:\*\* "Not Specified" (Neutral weight 1.0x).

\* \*\*Flag:\*\* `is\_auto\_generated = true`.

3. \*\*Impact:\*\* This auto-generated record is fed back into the WMA algorithm, ensuring the cycle history remains continuous for future predictions.

---

## 34.9 Performance & Caching

To maintain the offline-first <200ms performance target, calculation results are cached.

\* \*\*Cache Location:\*\* `IndexedDB` table `animal\_analysis\_cache`.

\* \*\*Cache Key:\*\* `animal\_id + "breeding\_pattern"`.

\* \*\*TTL (Time To Live):\*\* 72 hours (Patterns evolve slowly).

\* \*\*Invalidation:\*\* Instant invalidation upon adding/editing any `heat\_record` or `ai\_record` for that animal.

\* \*\*Computation Cost:\*\* < 15ms for 10 records. Calculations are performed client-side in JavaScript; no cloud function required.

## Prompt:

# 35. Barren Status Management

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Logic Engine & Decision Support System

\*\*Architectural Role:\*\* Critical Economic Loss Prevention Module

\*\*Dependencies:\*\* Animal Master System, Breeding System (Heat/AI/Calving), Alert Engine, Financial Intelligence System

---

## 35.1 System Overview & Objectives

The Barren Status Management module is a specialized subsystem designed to identify, track, and manage female animals that have failed to reproduce within economically viable timeframes. Unlike standard production stages (Milking/Dry), "Barren" represents a negative deviation from the production cycle. The system utilizes historical breeding data to calculate "Days Open" and "Insemination Failures," surfacing high-risk animals to the farmer to prevent invisible financial losses caused by feeding non-productive cattle.

### 35.1.1 Core Objectives

1. \*\*Early Detection:\*\* Identify reproductive issues before they become permanent economic liabilities using "Days Open" thresholds.

2. \*\*Financial Clarity:\*\* Quantify the exact cost of maintaining a non-pregnant animal (Feed Cost vs. Zero Production).

3. \*\*Decision Support:\*\* Provide clear data to support "Treat vs. Cull/Sell" decisions.

4. \*\*Workflow Management:\*\* Manage the transition of animals from "Breeding Pool" to "Barren" status without deleting historical data.

---

## 35.2 Definitions & Business Logic

### 35.2.1 Barren Classification Criteria

The system identifies animals as "Barren" or "At Risk" based on specific biological thresholds derived from the `calving\_date` and `ai\_records`.

\*\*Barren Status Definition:\*\* A production stage classification applicable only to breeding-age female animals. An animal is flagged for Barren classification if it meets \*\*ANY\*\* of the following conditions:

| Condition Category | Threshold Logic | Biological Implication |

| :--- | :--- | :--- |

| \*\*Time Since Calving\*\* | > 730 Days (2 Years) post-calving with NO confirmed pregnancy. | Severe reproductive failure; likely irreversible. |

| \*\*Breeding Inactivity\*\* | > 365 Days (1 Year) post-calving with NO Heat or AI recorded. | "Silent Heat" or Anoestrus; requires immediate vet intervention. |

| \*\*Repeated Failures\*\* | 3+ consecutive failed Artificial Inseminations (PD Negative or Heat Return). | "Repeat Breeder" syndrome; potential anatomical or hormonal defects. |

| \*\*Veterinary Diagnosis\*\* | Manual designation based on Vet input (e.g., Uterine adhesions). | Confirmed infertility. |

### 35.2.2 Calculation Algorithms

\* \*\*Days Open Calculation:\*\* `Current Date - Last Calving Date`. (Active only if `is\_pregnant == false`).

\* \*\*Financial Impact:\*\* `(Days Open - Voluntary Waiting Period \[90 days\]) \* Daily Feed Cost`.

\* \*Note:\* This calculation visualizes the "Lost Income" due to delayed conception.

---

## 35.3 Alert System Integration

The Barren Status module drives specific alerts within the global Alert Engine to ensure no animal remains "Open" unnoticed.

### 35.3.1 Warning Alert: 120 Days Open (Alert Type 10)

\* \*\*Trigger:\*\* 120 days post-calving with no active pregnancy.

\* \*\*Priority:\*\* \*\*Yellow\*\* (Caution).

\* \*\*Message:\*\* "Breeding Pending. Animal has been open for 4 months. Recommended: Schedule Heat Detection."

\* \*\*Goal:\*\* Prompt immediate breeding action before the animal becomes a liability.

### 35.3.2 Critical Alert: 1 Year Open (Alert Type 8)

\* \*\*Trigger:\*\* 365 days post-calving with no breeding activity.

\* \*\*Priority:\*\* \*\*Orange\*\* (Action Required).

\* \*\*Message:\*\* "Barren Warning (1 Year). No heat/breeding activity recorded. Consider veterinary consultation."

\* \*\*Action Buttons:\*\* `\[Consult Vet\]`, `\[Mark as Barren\]`, `\[Dismiss\]`.

### 35.3.3 Severe Alert: 2 Years Open (Alert Type 9)

\* \*\*Trigger:\*\* 730 days post-calving with no confirmed pregnancy.

\* \*\*Priority:\*\* \*\*Red\*\* (Critical Economic Risk).

\* \*\*Message:\*\* "High Risk: Barren (2 Years). Animal is non-productive. Recommended: Evaluate for culling/sale."

\* \*\*Action Buttons:\*\* `\[Calculate Sale Value\]`, `\[Mark as Barren\]`.

---

## 35.4 User Interface Specifications

### 35.4.1 Barren & Problem Animals List View

\*\*Access:\*\* Dashboard > Fertility Summary > Tap "Barren" or "Problem" card.

\*\*Route:\*\* `/animals/barren-risk`

This specialized list view filters the herd to show only animals meeting the risk criteria defined in 35.2.1.

\*\*Card Layout:\*\*

\* \*\*Visual Indicator:\*\* Red border on left edge.

\* \*\*Header:\*\* Animal Photo + Name + Tag.

\* \*\*Primary Metric:\*\* Large bold text showing \*\*"Days Open: \[X\]"\*\*.

\* \*\*Reason Badge:\*\* e.g., `\[Repeat Breeder (4 failed AIs)\]` or `\[No Heat (400 days)\]`.

\* \*\*Financial Badge:\*\* "Est. Loss: ₹\[Amount\]" (Calculated based on feed cost without milk income).

\* \*\*Quick Actions:\*\*

\* \*\*Schedule AI:\*\* If the farmer wants to try one last time.

\* \*\*View History:\*\* Deep link to Breeding History.

\* \*\*Mark Barren:\*\* Changes production stage to "Barren".

### 35.4.2 Dashboard Integration

\* \*\*Fertility Summary Widget:\*\* A specific counter for "Barren/Problem" animals allows one-tap access to the risk list.

\* \*\*Card Design:\*\* Red background or heavy red accent to denote urgency/negativity compared to the blue/green of Milking/Pregnant counters.

---

## 35.5 Data Management & Status Transition

### 35.5.1 "Mark as Barren" Workflow

This action changes the animal's \*\*Production Stage\*\*, NOT its Active Status (it remains on the farm until sold).

1. \*\*Trigger:\*\* User taps "Mark as Barren" from Alert or Quick Actions.

2. \*\*Confirmation Dialog:\*\*

\* \*Title:\* "Confirm Barren Status"

\* \*Body:\* "Marking \[Animal\] as Barren indicates it is no longer reproductive. This will stop 'Heat Expected' alerts."

\* \*Input:\* "Reason/Diagnosis" (Dropdown: Age, Repeat Breeder, Vet Diagnosis, Unknown).

3. \*\*System Actions:\*\*

\* Update `production\_stage` to `Barren`.

\* Stop `Heat Cycle Prediction` logic for this animal.

\* Stop `Breeding Pending` alerts.

\* \*\*Log Activity:\*\* "Marked as Barren - Reason: \[Input\]".

### 35.5.2 Reversal (Error Correction)

If a "Barren" animal surprises the farmer by showing heat or conceiving:

\* \*\*Trigger:\*\* Recording a \*\*Positive PD Test\*\* or \*\*Calving\*\* record.

\* \*\*Logic:\*\* The system automatically removes the `Barren` status and transitions the animal to `Pregnant` or `Milking`.

\* \*\*User Feedback:\*\* Toast notification: "Barren status removed automatically due to confirmed pregnancy."

---

## 35.6 Financial Intelligence Integration

The module calculates the specific economic drain of barren animals to support culling decisions.

### 35.6.1 Cost of Carry Calculation

Displayed on the Animal Profile for any animal Open > 150 days.

\* \*\*Formula:\*\* `Daily Feed Cost (Global Setting) \* Days Since Last Calving`.

\* \*\*Context:\*\* Displayed as "Cost since last calf: ₹25,000".

\* \*\*Comparison:\*\* Compared against "Milk Income since last calf". If Cost > Income, the metric is highlighted in \*\*Red\*\*.

### 35.6.2 Sale Decision Support

When a user considers selling a barren animal, the system provides a "Sale Value Calculator" (Estimator).

\* \*\*Inputs:\*\* Weight, Meat Price (if applicable/configurable), Skin Value.

\* \*\*Output:\*\* Estimated salvage value vs. cost of keeping the animal for another month.

---

## 35.7 Reporting & Analytics

\*\*Report:\*\* "Barren & Problem Animals Report" (Non-Financial Report 3).

### 35.7.1 Report Structure

1. \*\*Summary:\*\* Total count of problem animals and total estimated daily loss (₹).

2. \*\*Segmentation:\*\*

\* \*\*Critical (Red):\*\* 3+ Failed AIs or >730 Days Open. Immediate action recommended.

\* \*\*Concerning (Orange):\*\* 2 Failed AIs or >365 Days Open. Vet consult recommended.

\* \*\*Watch List (Yellow):\*\* 1 Failed AI or approaching 120 Days Open.

3. \*\*Success Stories:\*\* List of animals previously marked "Problem" that successfully conceived (motivation/data correction).

### 35.7.2 Export Formats

\* \*\*PDF:\*\* "Culling Guide" format, listing animals with their reproduction history and financial loss metrics for discussion with a veterinarian or buyer.

---

## 35.8 Validation Rules (Category C - Status Conflicts)

\* \*\*Conflict:\*\* User attempts to record `Artificial Insemination` for an animal marked `Barren`.

\* \*\*Behavior:\*\*

\* \*\*System Prompt:\*\* "Status Mismatch: Animal is marked 'Barren'. Recording AI implies it is reproductive."

\* \*\*Resolution:\*\* "Change status to 'Open' and record AI?"

\* \*\*Action:\*\* Auto-updates status to `Open` upon saving the AI record.

---

## 35.9 AI & Gemini Integration

\* \*\*Pattern Recognition:\*\* The AI analyzes the `ai\_records` of barren animals to identify farm-wide issues (e.g., "40% of your barren animals were last serviced by Bull X or Technician Y").

\* \*\*Recommendation Engine:\*\* "Ganga has failed 3 AIs. Based on her age (4 years) and high previous yield, a veterinary hormonal treatment protocol (Doublesynch) may be cost-effective before culling."

## Prompt:

# 37. Vaccination System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Health Management & Preventive Care Module

\*\*Architectural Role:\*\* Critical compliance tracking system integrated with financial, alert, and health scoring engines.

\*\*Dependencies:\*\* Animal Master System, Alert Engine (Dismissible Exception Logic), Financial Transaction System, Activity Log, AI Diagnostic Engine.

---

## 37.1 System Overview & Objectives

The Vaccination System is a comprehensive preventive care module designed to track immunization details, schedule future doses via smart defaults, and generate specialized compliance alerts. This system is critical for herd immunity, regulatory compliance, and cooperative milk sale eligibility.

### 37.1.1 Core Capabilities

1. \*\*Dual-Mode Data Entry:\*\* Supports "Quick Entry" for field speed and "Detailed Entry" for comprehensive medical records.

2. \*\*Batch Processing:\*\* Enables simultaneous recording of mass farm vaccination events across multiple animals, saving significant data entry time.

3. \*\*Unique Alert Logic:\*\* The \*only\* subsystem in the application that permits permanent alert dismissal, accompanied by mandatory reason tracking for accountability.

4. \*\*Automated Compliance:\*\* Automatically calculates "Health Scores" (weighted at 30%) and tracks on-time vs. delayed administration,.

---

## 37.2 Database Schema: `vaccination\_records`

The system utilizes the V11.4.6 normalized schema with dual-timestamp architecture to maintain strict chronological integrity.

| Field Name | Data Type | Constraint/Index | Description |

| :--- | :--- | :--- | :--- |

| `vaccination\_id` | `UUID` | Primary Key | Firebase Auto-ID unique identifier. |

| `farmer\_id` | `UUID` | Foreign Key, Index | Owner reference for tenant isolation. |

| `animal\_id` | `UUID` | Foreign Key, Index | Reference to the vaccinated animal. |

| `vaccination\_date` | `Date` | Index | Date vaccine was administered. |

| `vaccine\_name` | `String` | Index | Predefined list or custom entry. |

| `vaccine\_company` | `String` | Optional | Manufacturer name. |

| `vaccine\_batch` | `String` | Optional | Batch/Lot number for traceability. |

| `dose\_volume\_ml` | `Decimal` | Optional | Volume administered. |

| `vaccination\_site` | `String` | Optional | Injection location (e.g., Neck, Rump). |

| `veterinarian` | `String` | Optional | Name of professional administering. |

| `cost` | `Decimal` | Optional | Financial cost; triggers expense auto-creation. |

| `next\_due\_date` | `Date` | Index | Calculated date for the next required dose. |

| `next\_due\_interval\_days`| `Integer` | Optional | The repeat interval applied. |

| `adverse\_reactions` | `String` | Optional | Standardized reaction or custom details. |

| `notes` | `Text` | Optional | Max 200 chars for observations. |

| `user\_recorded\_at` | `Timestamp` | - | Device local time. |

| `server\_normalized\_at` | `Timestamp` | - | UTC time for validation and ordering. |

| `firebase\_synced` | `Boolean` | - | Cloud synchronization status. |

---

## 37.3 Data Entry Interfaces

To accommodate different farm scenarios, the system provides both individual animal recording (with Quick/Detailed modes) and a robust Batch Recording workflow,.

### 37.3.1 Predefined Vaccine Types

The system provides a localized list of common Indian dairy vaccines to standardize data:

\* \*\*FMD\*\* (Foot and Mouth Disease) - Quarterly/Biannual.

\* \*\*HS\*\* (Hemorrhagic Septicemia) - Yearly.

\* \*\*BQ\*\* (Black Quarter) - Yearly.

\* \*\*Rabies\*\* - Yearly / As needed.

\* \*\*Brucellosis\*\* - One-time for calves.

\* \*\*PPR\*\*, \*\*IBR\*\*, \*\*TB\*\*, \*\*Mastitis Vaccine\*\*.

\* \*\*Other\*\* (Reveals custom text input field).

### 37.3.2 Individual Entry: Quick Mode (3 Fields)

Designed for immediate field capture.

1. \*\*Animal Selection:\*\* Searchable dropdown filtering active animals. Red "Vaccination Overdue" badges prioritize animals needing attention.

2. \*\*Vaccination Date:\*\* Date picker, defaulting to Today.

3. \*\*Vaccine Name:\*\* Dropdown selection.

\*Smart Defaults Applied on Quick Save:\* System applies standard intervals automatically (e.g., FMD = 90 days, HS/BQ = 365 days, Brucellosis = One-time) and skips optional financial/dose fields.

### 37.3.3 Individual Entry: Detailed Mode

Expands the form to capture comprehensive medical and administrative data.

\* \*\*Vaccine Details:\*\* Company and Batch/Lot Number (critical for recalls).

\* \*\*Dose Information:\*\* Volume (ml) with dynamic standard dose help text (e.g., "Standard dose: 2-5ml").

\* \*\*Vaccination Site:\*\* Dropdown prioritizing "Neck" (minimizes meat damage) over Rump/Shoulder.

\* \*\*Veterinarian:\*\* Autocomplete text input.

\* \*\*Cost (₹):\*\* Numeric input.

\* \*\*Adverse Reactions:\*\* Multi-select checkboxes (Mild Fever, Swelling, Loss of Appetite). If selected, opens a detailed text area.

\* \*\*Next Dose Required:\*\* Allows manual override of the smart default interval.

### 37.3.4 Batch Vaccination Workflow

Allows farmers to record mass vaccination days (e.g., herd-wide FMD camp) in a single operation.

\* \*\*Step 1: Animal Selection.\*\* List view with checkboxes. Shows last vaccination date and overdue status per animal. Features "Select All", "Clear", and quick filters,.

\* \*\*Step 2: Common Details.\*\* User enters Vaccine Name, Date, Batch, Company, and \*Cost Per Animal\* once,.

\* \*\*Step 3: Confirmation & Generation.\*\* System calculates Total Cost (Cost Per Animal × N). Upon save, it generates individual `vaccination\_records` for each selected animal, each with its own independent timeline and auto-calculated `next\_due\_date`,.

---

## 37.4 Business Rules & Data Validation

The module enforces strict validation (Categories A, E, and F) to ensure medical data integrity.

### 37.4.1 Interval & Chronological Validation

\* \*\*Future Dates:\*\* `vaccination\_date` cannot be in the future.

\* \*\*Chronological Order:\*\* New date cannot be before a previous dose of the \*same\* vaccine type.

\* \*\*Too Short Interval:\*\* If `< 14 days` since previous dose: Warning ("Unusually short interval").

\* \*\*Very Short Interval:\*\* If `< 7 days`: \*\*Hard Error\*\* block ("Cannot vaccinate same vaccine twice within 7 days").

\* \*\*Too Long Interval:\*\* If `> 730 days`: Warning.

\* \*\*Very Long Interval:\*\* If `> 1095 days` (3 years): \*\*Hard Error\*\* block.

### 37.4.2 Duplicate Prevention

\* \*\*Fuzzy Duplicate Check:\*\* System checks for the same `vaccine\_name` applied to the same `animal\_id` within a 7-day window. Prompts user to confirm if it's an intentional double-entry or an error.

### 37.4.3 Deletion Protection

\* \*\*Only Record Lock:\*\* If a user attempts to delete the \*only\* existing record for a specific vaccine type for an animal, the system blocks the deletion. Error: "Cannot delete only vaccination record for this vaccine. Required for historical tracking." Recommends archiving instead.

---

## 37.5 The Alert System (Unique Dismissibility)

The Vaccination module integrates deeply with the Alert Engine, featuring a \*\*unique exception\*\*: Vaccination Alerts are the \*only\* alerts in the entire system that allow permanent dismissal,.

### 37.5.1 Alert Generation & Escalation

\* \*\*Trigger:\*\* Automatically calculated from `next\_due\_date`.

\* \*\*Advance Notice:\*\* Defaults to 7 days before due date (configurable 1-30 days globally or per-vaccine),.

\* \*\*Priority Progression:\*\*

\* 🟡 \*\*Yellow:\*\* 7 days before (Upcoming).

\* 🟠 \*\*Orange:\*\* On due date (Due Today).

\* 🔴 \*\*Red:\*\* 1+ days past due (Overdue).

### 37.5.2 The Permanent Dismissal Workflow

If a farmer chooses not to vaccinate (e.g., animal sold, advised by vet, vaccine shortage), they can dismiss the alert to prevent fatigue.

1. \*\*User Action:\*\* Taps "Dismiss Alert".

2. \*\*Confirmation Dialog:\*\* "This alert will NOT reappear until the next vaccination cycle.".

3. \*\*Mandatory Reason Tracking:\*\* User must provide a reason (min 10 characters). Predefined chips offered: "Vaccinated elsewhere", "Vet advised skipping", "Vaccine unavailable".

4. \*\*Archival:\*\* Alert is moved to the \*\*Dismissed Alerts Archive\*\* where it is retained for 1 year before auto-purging.

5. \*\*Next Cycle:\*\* The dismissal only affects the \*current\* cycle. The system will still generate the alert for the \*subsequent\* cycle based on standard intervals.

---

## 37.6 Automated Actions & Integration (Post-Save)

Saving a vaccination record executes a cascade of background operations:

1. \*\*Alert Resolution:\*\* Any existing "Vaccination Due" alert for that specific vaccine/animal is instantly marked resolved.

2. \*\*Alert Generation:\*\* A new alert is queued for the calculated `next\_due\_date`.

3. \*\*Financial Linkage:\*\* If a `cost` is entered, an Expense transaction is auto-generated (`Category: Livestock Care > Vaccination > \[Vaccine Name\]`) and bidirectionally linked to the vaccination record.

4. \*\*Activity Log:\*\* An entry is added to the timeline: `💊 \[Animal Name\] was vaccinated with \[Vaccine\] on \[Date\]`.

5. \*\*Health Score & Compliance Recalculation:\*\* The animal's preventive care compliance percentage is updated (Formula: `(On-time vaccinations / Total vaccinations) × 100`). This compliance score contributes 30% to the animal's overall 0-100 Health Score.

---

## 37.7 Vaccination Certificate Generation

To support cooperative compliance, sales, and insurance claims, the system generates official documentation.

\* \*\*Access:\*\* "Generate Certificate" button on the record detail view.

\* \*\*Format:\*\* Exportable to PDF or sharable via WhatsApp.

\* \*\*Contents:\*\*

\* Header: "VACCINATION CERTIFICATE - Dairy Sathi".

\* Farm Details (Name, Location).

\* Animal Details (Name, Tag, Species, Breed, Age, Gender).

\* Vaccination Details (Vaccine Name, Date, Batch, Manufacturer, Administering Vet).

\* Official Certification Statement and Signature Line.

---

## 37.8 User Interface & View Specifications

### 37.8.1 Farm-Wide Vaccination Records List (Screen 8)

\*\*Route:\*\* `/health/vaccinations`.

A centralized hub for managing herd-wide immunizations.

\* \*\*Top Statistics Bar:\*\* Total vaccinations (year), Overdue count (Red highlight), Due this month, Total cost, Compliance rate gauge.

\* \*\*Sorting:\*\* Default prioritizes upcoming/overdue dates first, then chronologically newest.

\* \*\*List Cards:\*\* Displays Vaccine Icon (💊), color-coded status border (Green=Complete, Yellow=Due Soon, Orange=Due Today, Red=Overdue), Animal Thumbnail, Next Due Date.

\* \*\*Filters:\*\* Filter by Vaccine Type, Animal, Date Range, Status (Due Soon/Overdue/Completed).

\* \*\*Empty State:\*\* Syringe illustration with "No vaccinations recorded yet" and primary CTA to "Add First Vaccination".

## Prompt:

# 36. AI-to-Heat Backward Linking

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Breeding Logic & Data Integrity Engine

\*\*Architectural Role:\*\* Workflow gap resolution, cycle continuity, and predictive analytics stabilization.

\*\*Dependencies:\*\* `heat\_records` table, `ai\_records` table, Alert Engine, Heat Cycle Prediction Algorithm.

---

## 36.1 System Overview & Problem Statement

The AI-to-Heat Backward Linking system is a critical data integrity feature introduced in V11.3 to solve the "Proxy Heat" problem. In practical farm operations, farmers frequently record an Artificial Insemination (AI) event but forget to log the preceding estrus (heat) observation.

Because the Heat Cycle Prediction Logic relies heavily on continuous intervals to calculate the Weighted Moving Average for cycle predictions, missing heat records break the predictive chain. The Backward Linking system resolves this by detecting orphaned AI records and automatically generating a mathematically derived "Proxy Heat" record, ensuring the biological timeline remains intact without blocking the user's immediate workflow.

---

## 36.2 Detection & Trigger Logic

The system actively monitors data entry to detect breeding sequence anomalies in real-time.

### 36.2.1 The 48-Hour Precursor Scan

\* \*\*Trigger Event:\*\* A user submits a new AI record for a female animal.

\* \*\*Execution:\*\* Before committing the save, the system queries the `heat\_records` table using the compound index `animal\_id + heat\_date`.

\* \*\*Condition:\*\* It searches for any existing heat record for this specific animal within the preceding \*\*48 hours\*\* of the entered `ai\_date`.

\* \*\*Outcome:\*\* If no heat record is found, the system intercepts the save operation and triggers the Auto-Generation Dialog.

---

## 36.3 Resolution Workflow & User Interface

When an orphaned AI is detected, the user is presented with a non-blocking dialog offering three distinct resolution paths.

### 36.3.1 Choice A: Yes, Create Heat Record (Auto-Generation)

The user permits the system to backfill the missing data mathematically.

\* \*\*Action:\*\* The system creates a linked `heat\_record` alongside the AI record in a single atomic batch write.

\* \*\*Derived Data:\*\*

\* `heat\_date`: Calculated as `ai\_date` minus 12 to 24 hours (a standard veterinary heuristic for optimal AI timing).

\* `heat\_time`: Defaults to "Morning" (editable by the user).

\* `intensity`: Defaults to "Not Specified" (neutral weight of 1.0x in cycle predictions).

\* `entry\_method`: Set to `'auto\_from\_ai'`.

\* `is\_auto\_generated`: `true`.

\* \*\*Activity Log:\*\* Generates a unified timeline entry: "Heat and AI recorded for \[Animal Name\]".

### 36.3.2 Choice B: No, AI Only (Flagged as Missing)

The user declines heat generation, preferring to log only the verified AI action.

\* \*\*Action:\*\* The AI record is saved without a preceding heat event.

\* \*\*Flags:\*\* Sets `heat\_record\_missing = true` on the AI record.

\* \*\*UI Consequence:\*\* A warning badge is permanently displayed in the AI record details: "⚠️ No heat record - breeding cycle incomplete".

\* \*\*Recovery:\*\* Provides an `\[Add Missing Heat\]` button in the AI detail view for future correction.

### 36.3.3 Choice C: I'll Add Heat Manually (Guided Entry)

The user remembers the heat details and wants to log them accurately.

\* \*\*Action:\*\* The AI record is saved as-is, and the system immediately transitions the user to the "Add Heat Record" form.

\* \*\*Context Passing:\*\* The animal selection is pre-filled, and the user enters the exact date, time, and intensity.

\* \*\*Linkage:\*\* Upon saving the heat record, the bidirectional database links are established.

---

## 36.4 Database Schema Integration

The system employs a bidirectional foreign key structure to tightly couple the auto-generated records, ensuring referential integrity.

### 36.4.1 `heat\_records` Table Updates

\* \*\*`is\_auto\_generated` (Boolean):\*\* Flags the record as system-created rather than human-observed.

\* \*\*`generated\_from\_ai\_id` (UUID, Foreign Key):\*\* Links the proxy heat record to the specific AI record that spawned it. Nullable for standard heat entries.

### 36.4.2 `ai\_records` Table Updates

\* \*\*`heat\_record\_missing` (Boolean):\*\* True if the user explicitly chose "No, AI Only".

\* \*\*`auto\_generated\_heat\_id` (UUID, Foreign Key):\*\* Links back to the system-created placeholder heat record.

---

## 36.5 Visual Indicators & Data Verification

To maintain a clear distinction between actual biological observations and system-generated proxies, strict visual coding is applied across the UI.

### 36.5.1 Status Badges

On the Heat Record card and Breeding History timeline:

\* \*\*Auto-Generated:\*\* Marked with a Blue badge reading "🤖 Auto".

\* \*\*Manually Entered:\*\* No special badge (standard display).

\* \*\*User-Confirmed:\*\* Marked with a Green badge reading "✓ Verified".

### 36.5.2 The Verification Workflow

Farmers can upgrade the confidence level of auto-generated records:

1. User taps an auto-generated heat record.

2. User reviews the estimated data and taps "Mark as Verified".

3. \*\*System Action:\*\* Removes the `is\_auto\_generated` flag and updates the `entry\_method` to `'user\_confirmed'`.

4. \*\*Result:\*\* Increases the data confidence score for future AI predictions.

---

## 36.6 Data Health Dashboard Integration

To handle historical data or records skipped during busy field operations, the module includes a batch-processing utility.

\* \*\*Location:\*\* Settings → Data Health → "AI Without Heat".

\* \*\*Batch Utility:\*\* The "Auto-Fill All Missing" button.

\* \*\*Execution:\*\* System identifies all AI records where `heat\_record\_missing = true` and batch-creates proxy heat records.

\* \*\*Logic Applied:\*\* Uses the standard `ai\_date minus 12-24 hours` formula, while applying night constraints (respecting 7 PM - 7 AM standard unavailability).

\* \*\*Notification:\*\* "3 heat records created. Please verify details when convenient.".

---

## 36.7 Impact on Analytics & Predictions

The backward linking system ensures that the application's intelligence engines function optimally without skewing financial or performance metrics.

### 36.7.1 Heat Cycle Prediction Engine

\* \*\*Integration:\*\* The predictive algorithm uses the proxy heat dates (AI date - 12 hours) to maintain continuous cycle intervals.

\* \*\*Pattern Learning:\*\* After 3+ Heat-AI pairs are established (even auto-generated ones), the algorithm successfully projects the next expected heat date.

### 36.7.2 Breeding Success Analytics (Adjusted)

\* \*\*Metric Protection:\*\* When calculating the "Heat Detection Rate" and "AI Success Rate", the analytics engine filters out auto-generated records.

\* \*\*Logic:\*\* It only counts manually entered or "✓ Verified" heat records.

\* \*\*Rationale:\*\* Counting an auto-generated heat as a "detected heat" would artificially inflate the farmer's heat detection efficiency metric, providing a false sense of performance. Auto-generated heats are noted separately in the reports.

## Prompt:

# 38. Deworming System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Health Management & Preventive Care Module

\*\*Architectural Role:\*\* Critical parasite control tracking system integrated with biological scheduling, milk withdrawal safety protocols, dual-timeline visualization, and financial tracking.

\*\*Dependencies:\*\* Animal Master System, Alert Engine (Non-Dismissible Logic), Financial Transaction System, Milk Recording System (Withdrawal Lock), Activity Log.

---

## 38.1 Architectural Overview & Purpose

The Deworming System is a comprehensive module designed to track parasite control treatments across the farm. Unlike basic record-keeping, this system features intelligent \*\*Age-Based Scheduling\*\* (differentiating between intensive calf protocols and standard adult intervals), a strict \*\*Milk/Meat Withdrawal Safety Lock\*\* to ensure compliance with dairy cooperative standards, and an innovative \*\*Dual Timeline Tracking\*\* visualization to help farmers manage treatment windows proactively.

---

## 38.2 Database Schema: `deworming\_records`

The system utilizes the V11.4.6 normalized database schema, utilizing a dual-timestamp architecture for timezone integrity and conflict resolution.

| Field Name | Data Type | Constraint / Default | Description |

| :--- | :--- | :--- | :--- |

| `deworming\_id` | `UUID` | Primary Key | Firebase Auto-ID unique identifier. |

| `farmer\_id` | `UUID` | Foreign Key | Owner reference for tenant isolation. |

| `animal\_id` | `UUID` | Foreign Key | Reference to the treated animal. |

| `deworming\_date` | `Date` | Required | Actual date treatment was administered. |

| `medicine\_name` | `String` | Optional (NULLABLE) | Name of medicine (e.g., Albendazole). Nullable in V6.1+. |

| `medicine\_company` | `String` | Optional | Manufacturer tracking. |

| `dose\_amount` | `Decimal` | Required | Numeric dosage amount. |

| `dosage\_units` | `Enum` | Optional | `ml`, `tablets`, `cc`, `mg`. |

| `administration\_method`| `Enum` | Required | `Oral`, `Injectable`, `Topical`, `Drench`. |

| `batch\_lot\_number` | `String` | Optional | Inventory tracking. |

| `expiry\_date` | `Date` | Optional | Medicine expiry date for validation. |

| `repeat\_interval\_days` | `Integer` | Optional (NULLABLE) | Days until next dose. Nullable in V6.1+. |

| `next\_due\_date` | `Date` | Required | Auto-calculated date for next treatment. |

| `milk\_withdrawal\_days` | `Integer` | Optional | Days milk is unsafe to sell. |

| `milk\_safe\_date` | `Date` | Calculated | Exact date milk becomes safe to sell. |

| `meat\_withdrawal\_days` | `Integer` | Optional | Days meat is unsafe for consumption. |

| `meat\_safe\_date` | `Date` | Calculated | Exact date meat becomes safe. |

| `cost` | `Decimal` | Optional | Treatment cost (₹), triggers expense. |

| `veterinarian` | `String` | Optional | Administered by person/vet name. |

| `reason` | `Enum` | Optional | `Routine`, `Infestation`, `Post-calving`. |

| `target\_parasites` | `JSON Array`| Optional | Types of parasites targeted (e.g., Roundworms). |

| `animal\_response` | `Enum` | Optional | `Normal`, `Mild Side Effects`, `Severe Reaction`. |

| `effectiveness` | `Enum` | Optional | `Improvement`, `No Improvement`, `Not Yet Assessed`. |

| `notes` | `Text` | Optional | Free text observations (max 200 chars). |

| `user\_recorded\_at` | `Timestamp` | System | Device local time for UI display. |

| `server\_normalized\_at` | `Timestamp` | System | UTC time for chronology and conflict resolution. |

| `device\_last\_modified` | `String` | System | Tracks which device made the last change. |

---

## 38.3 Age-Based Scheduling Logic

The system utilizes deterministic biological logic to apply the correct scheduling regimen based on the animal's age at the time of deworming.

### 38.3.1 Calves (0-6 Months) - Intensive Schedule

Calves require a strict, non-editable 30-day interval schedule to prevent high mortality from parasitic loads.

\* \*\*7 Mandatory Doses:\*\* Automatically scheduled at 15, 30, 60, 90, 120, 150, and 180 days after birth.

\* \*\*System Enforcement:\*\* The `repeat\_interval\_days` field is locked to \*\*30 days\*\* and grayed out. It cannot be modified by the user.

\* \*\*Progress Tracking:\*\* The UI displays a checklist progress indicator (e.g., "Calf Deworming Progress: Dose 3 of 7").

### 38.3.2 Adults (6+ Months) - Standard Schedule

\* \*\*Default Interval:\*\* 90 days (3 months), but fully user-configurable between 30-180 days.

\* \*\*Transition:\*\* At 180 days of age, the calf schedule automatically terminates, and the system transitions the animal to the adult 90-day interval.

### 38.3.3 Missed Dose Recovery Logic

\* \*\*Logic Rule:\*\* The system strictly calculates the `next\_due\_date` based on the \*\*actual administration date\*\*, not the originally scheduled birth-based date.

\* \*Example:\* If Dose 2 (due at Day 30) is given 5 days late (Day 35), Dose 3 will be scheduled 30 days from Day 35, not Day 60. The UI notes: \*"Schedule adjusted for late Dose 2"\*.

---

## 38.4 Data Entry Interfaces & Validation

Following the V11.2 Optional Fields Strategy, the module supports dual entry modes to reduce data entry friction.

### 38.4.1 Form Modes

\* \*\*🚀 Quick Entry Mode (Field-Optimized):\*\* Requires only the Animal, Deworming Date, and Administration Method. Cost, dosage, and medicine name are skipped/optional.

\* \*\*📋 Detailed Entry Mode:\*\* Reveals all optional clinical, safety, and financial fields (Medicine Company, Expiry Date, Target Parasites, Cost, etc.).

### 38.4.2 Smart Defaults & Null Value Handling (V6.1+)

\* \*\*Medicine Name:\*\* Marked as \*(Recommended)\* rather than required. If left empty, a confirmation dialog appears explaining the benefits of recording it (tracking effectiveness and withdrawal). If skipped, it saves as `NULL` and displays as "Medicine: Not recorded".

\* \*\*Interval Defaults:\*\* If the `repeat\_interval\_days` field is left empty for an adult, the system automatically applies the farm's global default (e.g., 90 days).

### 38.4.3 Medicine Expiry Validation

If an expiry date is entered, the system validates `Deworming Date > Expiry Date`.

\* \*\*Expired:\*\* Hard block error (Red banner). "Medicine expired! Cannot use expired medicine... Please use unexpired medicine or update expiry date." Save is blocked.

\* \*\*Expiring Soon:\*\* If the date is within 30 days of expiry, a soft yellow warning is displayed, but the save is permitted.

### 38.4.4 Batch Deworming Workflow

Allows recording mass treatments (e.g., whole-herd parasite sweep).

\* \*\*Selection:\*\* Users multi-select animals from a list.

\* \*\*Entry:\*\* Common details (Date, Medicine, Route, Batch) are entered once.

\* \*\*Execution:\*\* Calculates total cost dynamically, then generates distinct `deworming\_records` with independent tracking IDs and unique `next\_due\_date` alerts per animal based on their history.

---

## 38.5 Milk & Meat Withdrawal Safety System

A critical food-safety feature to prevent contaminated milk or meat from entering the supply chain and to protect dairy cooperative compliance.

### 38.5.1 Withdrawal Calculation

\* When a medicine is selected (e.g., Albendazole, Ivermectin), the system queries a predefined database and populates the `milk\_withdrawal\_days` (e.g., 5 days for Albendazole, up to 28 days for some Ivermectin variants).

\* \*\*Calculation:\*\* `Milk Safe Date = Deworming Date + Milk Withdrawal Days`.

### 38.5.2 Enforcement & UI Locks

\* \*\*Warning Box:\*\* The entry form displays a light red box: \*"Do NOT sell milk during withdrawal. Protects consumer health and dairy compliance. Milk can be fed to calves or discarded."\*.

\* \*\*Profile Banner:\*\* An informational badge appears persistently on the Animal's Profile: \*"ℹ️ MILK WITHDRAWAL PERIOD - Safe after: \[Date\] (\[X\] days remaining)"\*.

\* \*\*Milk Recording Blocker:\*\* If the user attempts to record milk sales for the affected animal in the Individual Milk Tracking module, the system blocks the entry with an error banner until the withdrawal period expires.

\* \*\*Deletion Protection:\*\* To prevent bypassing the safety protocol, a deworming record \*\*cannot be deleted\*\* while the withdrawal period is active without typing a manual override confirmation phrase.

---

## 38.6 Alert System Integration (Non-Dismissible)

Unlike Vaccination alerts, Deworming alerts are classified as \*\*strictly mandatory\*\* for parasite control and cannot be permanently dismissed.

### 38.6.1 Alert Lifecycle

\* \*\*Trigger:\*\* Automatically generated based on `next\_due\_date`. Appears 5 days prior (configurable 5-30 days).

\* \*\*Priority Escalation:\*\*

\* 🟡 \*\*Yellow:\*\* 5 days before due (Upcoming).

\* 🟠 \*\*Orange:\*\* On due date (Due Today).

\* 🔴 \*\*Red:\*\* Past due date (Overdue).

\* \*\*Dismissal Block:\*\* The alert does not have a "Dismiss" button for female animals (breeding stock). It can only be snoozed temporarily (1 day, 3 days, 1 week) but will forcefully reappear.

\* \*\*Auto-Clear:\*\* The alert is \*only\* resolved when a new `deworming\_records` entry is successfully saved for that animal.

---

## 38.7 Dual Timeline Tracking & List View

The Deworming Records List View (`/health/dewormings`) features a unique \*\*Dual Timeline\*\* visualization to help farmers instantly grasp both the efficacy window and the scheduling urgency.

### 38.7.1 Retrospective Timeline (Days Since Treatment)

Indicates how long the current treatment has been protecting the animal.

\* \*\*Display:\*\* \*"Days Since: 45 days"\*.

\* \*\*Visual:\*\* A progress bar filling up from 0% (treatment date) to 100% (typical 60-day mark).

\* \*\*Color coding:\*\* Green (0-50 days, safe/recent), Yellow (51-70 days, approaching end of efficacy), Orange (71-90 days, edge of interval), Red (91+ days, overdue).

### 38.7.2 Prospective Timeline (Days Until Next Due)

Indicates the planning horizon for the next required intervention.

\* \*\*Display:\*\* \*"Due In: 15 days"\*.

\* \*\*Visual:\*\* A progress bar emptying from 100% to 0% as the due date approaches.

\* \*\*Color coding:\*\* Green (15+ days, comfortable buffer), Yellow (5-14 days, plan soon), Orange (1-4 days, imminent), Red (0 or negative, overdue).

### 38.7.3 Pattern Analysis

The view calculates and displays farm-level compliance:

\* \*\*Average Actual Interval\*\* vs. \*\*Recommended Standard Interval\*\*.

\* \*\*Compliance Rate:\*\* `(On-time dewormings / Total due) × 100%`.

\* \*\*Most Used Product\*\* (e.g., "Albendazole: 67%").

---

## 38.8 Automatic System Actions

Saving a deworming record executes an atomic, multi-step transaction across the system:

1. \*\*Commit to DB:\*\* Save to `deworming\_records` via IndexedDB.

2. \*\*Safety Lock:\*\* Initiate the `Milk Withdrawal Alert` (Orange priority) and lock milk sale logging for the calculated duration.

3. \*\*Future Schedule:\*\* Queue the `Deworming Due` alert for the `next\_due\_date`.

4. \*\*Activity Audit:\*\* Write a timeline entry to `activity\_log` (e.g., \*"💊 Ganga dewormed with Albendazole"\*), logging dose, route, and device source.

5. \*\*Financial Linkage:\*\* If a cost was entered, automatically generate an Expense entry in `financial\_transactions` (`Category: Livestock Care > Deworming`) linked directly to the `deworming\_id`.

6. \*\*Health Score Impact:\*\* The animal's underlying Health Score recalculates, positively weighting the timely preventive care.

---

## 38.9 Settings & Global Configuration

Located under `Settings > Default Values > Health Records > Deworming Defaults`, farmers can tailor the module to their operational standard operating procedures (SOPs).

\* \*\*Calculate Dosage by Weight:\*\* Toggle (On/Off). When enabled, the UI automatically suggests the mL/mg dose based on the animal's `current\_weight\_kg` retrieved from the Animal Master.

\* \*\*Preferred Route:\*\* Dropdown setting to auto-fill the form (e.g., pre-select `Oral Drench`).

\* \*\*Default Adult Interval:\*\* Numeric input (Range: 60-180 days). Defaults to 90 days if left empty.

\* \*\*Strict Mode Toggle:\*\* Toggle to "Make medicine name mandatory", overriding the V6.1 default which treats it as optional but recommended.

## Prompt:

# 39. Dehorning System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Health Management & Animal Welfare Module

\*\*Architectural Role:\*\* Procedure tracking, welfare compliance enforcement, and batch management for young stock.

\*\*Dependencies:\*\* Animal Master System, Alert Engine, Financial Transaction System, Activity Log.

---

## 39.1 System Overview & Architectural Purpose

The Dehorning System is a specialized health management module dedicated to tracking the dehorning (disbudding) procedures of young calves. Unlike general health records, this module features strict, age-based biological windows, dynamic welfare compliance warnings, and species-specific exclusions. It is designed to encourage best practices in animal welfare (optimal timing and pain management) while providing farmers with efficient bulk-entry tools for when a veterinarian visits the farm.

### 39.1.1 Core Scope & Exclusions

\* \*\*Species Targeting:\*\* The Dehorning System is strictly enforced for \*\*Cow calves only\*\* (`species = 'Cow'`).

\* \*\*Buffalo Exclusion:\*\* Buffalo calves are biologically excluded from this workflow. No automated alerts are generated for buffaloes, and the system restricts dehorning UI prompts for them.

\* \*\*Age Constraints:\*\* The optimal biological window targeted by the system is between 4 and 16 weeks of age. The system auto-expires dehorning alerts once a calf reaches 150 days (5 months), as the procedure becomes highly invasive and inadvisable.

---

## 39.2 Database Schema: `dehorning\_records`

The module utilizes the V11.4.6 normalized schema with a dual-timestamp architecture to maintain chronological integrity, even across offline syncs and timezone differences.

| Field Name | Data Type | Constraint | Description |

| :--- | :--- | :--- | :--- |

| `dehorning\_id` | `UUID` | Primary Key | Firebase Auto-ID unique identifier. |

| `farmer\_id` | `UUID` | Foreign Key | Owner reference for tenant isolation. |

| `animal\_id` | `UUID` | Foreign Key | Reference to the calf (Cow species only). |

| `dehorning\_date` | `Date` | Required | The actual date the procedure was performed. |

| `calf\_age\_weeks` | `Integer` | System-Calc | Age of the calf in weeks at the time of procedure. |

| `dehorning\_method` | `Enum` | Required | `Hot Iron`, `Chemical Paste`, `Electric`, `Surgical`, `Laser`, `Other`. |

| `method\_other` | `String` | Conditional | Custom text if `Other` is selected. |

| `pain\_management` | `Array<Enum>` | Required | `Local Anesthetic`, `Systemic Analgesic`, `Sedation`, `None`, `Combination`. |

| `performed\_by` | `Enum/String` | Optional | `Veterinarian`, `Trained Technician`, `Farmer`. |

| `complications` | `Boolean` | Default: `false` | Flag indicating if issues occurred during/after. |

| `complication\_details`| `Text` | Conditional | Required if `complications = true`. |

| `healing\_time\_days` | `Integer` | Optional | Tracked upon follow-up to measure recovery. |

| `cost` | `Decimal` | Optional | Procedure cost (₹); triggers financial transaction. |

| `photos` | `Array<URL>`| Optional | Max 5 photos (Before, After, Healing progress). |

| `notes` | `Text` | Optional | Max 300 characters for post-procedure monitoring. |

| `user\_recorded\_at` | `Timestamp` | System | Device local time for UI display. |

| `server\_normalized\_at`| `Timestamp` | System | UTC time for chronology and conflict resolution. |

| `firebase\_synced` | `Boolean` | System | Sync status indicator. |

\*Indexes:\* Compound indexes include `animal\_id + dehorning\_date` and `farmer\_id + animal\_id` for rapid filtering.

---

## 39.3 Age-Based Logic & Visual Indicators

The system heavily relies on real-time age calculations (`Current Date - DOB`) to provide dynamic UI feedback to the farmer regarding the quality of their timing.

### 39.3.1 Form UI Age Color-Coding

When a calf is selected, its age is immediately calculated and displayed with a highly visible, color-coded background:

\* 🟢 \*\*Green (6-12 weeks):\*\* "Optimal window - Best practice".

\* 🟡 \*\*Yellow (4-6 weeks OR 13-16 weeks):\*\* "Acceptable - Slightly early/late".

\* 🔴 \*\*Red (<4 weeks OR >16 weeks):\*\* "Suboptimal / Too young / Past optimal".

### 39.3.2 Method Recommendations

The system dynamically suggests methods based on the calf's age:

\* \*\*1-2 Weeks:\*\* Recommends \*Chemical Paste\*.

\* \*\*6-12 Weeks:\*\* Displays a light blue "Best Practice" note recommending the \*Hot Iron\* method for fastest recovery and lowest infection risk.

\* \*\*>12 Weeks:\*\* Suggests \*Surgical\* method and strongly advises veterinary intervention.

---

## 39.4 Data Entry Interfaces & Validation

Following the V11.4 Optional Fields Strategy, the module supports dual entry modes to reduce friction in field conditions.

### 39.4.1 Quick Entry Mode (4 Fields)

Designed for immediate field capture.

1. \*\*Calf Selection:\*\* Searchable dropdown filtering to cow calves aged 6-16 weeks.

2. \*\*Dehorning Date:\*\* Defaults to Today.

3. \*\*Dehorning Method:\*\* Radio buttons.

4. \*\*Pain Management:\*\* Multi-select checkboxes.

\*Smart Defaults:\* `Performed By` defaults to "Farmer self-administered", `Complications` defaults to "None", and `Cost` is skipped.

### 39.4.2 Detailed Entry Mode

Expands to include all fields, adding `Procedure Performed By`, `Complications`, `Post-Dehorning Monitoring`, `Cost`, `Healing Time` (often added later), and `Photos`.

### 39.4.3 Strict Welfare Validations

\* \*\*Pain Management Warning:\*\* If a user selects "No Pain Management", the system generates a \*\*Strong Warning Dialog\*\* stating: \*"⚠️ Pain Relief Required. Dehorning without pain relief causes severe pain... Are you sure you want to proceed?"\*. To proceed, the user must explicitly type \*\*"I CONFIRM"\*\* to bypass the block, ensuring accountability.

\* \*\*Self-Administration Check:\*\* If "Farmer (Self)" is selected for `Performed By`, a mandatory checkbox appears requiring the user to acknowledge: \*"☑ I have received training in proper dehorning technique."\*.

### 39.4.4 Bulk Dehorning Workflow (Batch Mode)

Farmers frequently dehorn multiple calves on the same day during a single veterinary visit. The system provides a Bulk Action tool to accommodate this.

1. \*\*Selection:\*\* User taps "\[Select Multiple\]" on the Dehorning List view.

2. \*\*Checkbox Targeting:\*\* UI displays all eligible cow calves (4-20 weeks).

3. \*\*Unified Form:\*\* User fills out shared details once (Date, Method, Pain Management, Performed By).

4. \*\*Cost Distribution:\*\* User can apply a single cost per calf or check "Different costs" to reveal individual inputs.

5. \*\*Execution:\*\* The system atomic-batches the creation of individual `dehorning\_records` for each calf, clearing their respective alerts simultaneously.

---

## 39.5 Alert System Integration

The Dehorning System drives Alert Type 6 in the global Alert Engine, characterized by context-aware messaging and biological expiration.

### 39.5.1 Alert Lifecycle & Priority Escalation

\* \*\*Trigger:\*\* Auto-created 28 days (4 weeks) after a cow calf's birth.

\* \*\*Priority Progression:\*\*

\* 🟡 \*\*Yellow (28-56 days / 4-8 weeks):\*\* Optimal window.

\* 🟠 \*\*Orange (57-84 days / 8-12 weeks):\*\* Acceptable window.

\* 🔴 \*\*Red (85-150 days / 12-21 weeks):\*\* Suboptimal window/Urgent.

\* \*\*Expiration:\*\* Alert automatically stops and expires at 150 days (5 months). A final notification states the window has passed and veterinary consultation is now required.

### 39.5.2 Best Practices Info Box

The alert card features a collapsible "Best Practices" section.

\* \*\*Collapsed State:\*\* Shows summary: \*"Optimal age: 4-8 weeks • Use anesthesia"\*.

\* \*\*Expanded State:\*\* Displays a checklist detailing optimal age, mandatory pain management warnings, recommended methods, and weather considerations (e.g., \*"Avoid during monsoon season"\*).

### 39.5.3 Dismissibility

\* The alert is conditionally dismissible. Farmers can dismiss it for \*\*Male calves\*\*, but it is highly discouraged (or blocked depending on configuration) for Female breeding stock.

\* Dismissals require logging a reason (e.g., \*"Waiting for optimal weather"\*, \*"Calf has health issue"\*).

---

## 39.6 Automated System Actions (Post-Save)

Saving a dehorning record triggers a cascade of automated operations.

1. \*\*Alert Clearance:\*\* Instantly resolves the pending "Dehorning Due" alert for that calf.

2. \*\*Activity Log:\*\* Generates a timeline entry: \*"🔪 Calf-05 dehorned using Hot Iron on \[Date\] (Age: 6 weeks)"\*.

3. \*\*Financial Integration:\*\* If a `cost` is entered, automatically creates an Expense record mapped to `Livestock Care > Dehorning` and hard-linked to the `dehorning\_id`.

4. \*\*Follow-Up Alert:\*\* Queues an optional Yellow alert for 7 days post-procedure: \*"Check dehorning site for healing."\*.

5. \*\*AI Feedback Loop:\*\* If the procedure lacked anesthesia or was performed past the optimal window, an AI Toast generates educational feedback: \*"⚠️ Future tip: Optimal window is 6-12 weeks for faster recovery."\*.

---

## 39.7 List View & Analytics (Screen 10)

\*\*Route:\*\* `/health/dehorning`

A dedicated management screen tracking compliance across the herd.

### 39.7.1 Summary Statistics Header

Features dynamic KPI cards to assess farm compliance:

\* \*\*Total Dehorned (Green):\*\* Count of completed procedures.

\* \*\*Pending (Orange):\*\* Count of eligible cow calves currently in the optimal/acceptable window (4-21 weeks) without a record.

\* \*\*Overdue (Red):\*\* Count of calves older than 12 weeks lacking a procedure.

\* \*\*Average Age:\*\* Calculates the farm's historical average age at dehorning (benchmarked against the 6-12 week ideal).

### 39.7.2 List UI & Interactions

\* \*\*Visual Cues:\*\* The list highlights the `calf\_age\_weeks` field with the green/yellow/red color-coding to instantly visualize how well the farmer timed historical procedures.

\* \*\*Filters:\*\* Users can filter by Method (Hot Iron, Chemical, etc.), Status (Completed vs. Pending), and Age ranges.

---

## 39.8 Special Contexts & Edge Cases

### 39.8.1 Purchased Animal Grace Period

To prevent new farmers from being bombarded with red alerts for animals they inherited with poor management, the system applies \*\*Context-Aware Messaging\*\* for purchased calves.

\* If a calf is marked as `how\_acquired = Purchased` and is entered into the system already past the optimal window, the standard harsh red alerts are suppressed for the first 60 days.

\* The system adopts a supportive tone (e.g., \*"You're addressing this responsibly"\*) rather than punitive warnings regarding the missed optimal window.

## Prompt:

# 40. Health/Treatment Register

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Health Management & Clinical Workflow Module

\*\*Architectural Role:\*\* Central repository for tracking animal illnesses, injuries, treatments, and recovery lifecycles. Integrated with Financial, Alert, and AI Diagnostic modules.

\*\*Dependencies:\*\* Animal Master System, Financial Transaction System, Alert Engine, AI Integration System (Gemini), Ethno-Veterinary Practices (EVP) Knowledge Base.

---

## 40.1 System Overview & Objectives

The Health/Treatment Register is a critical clinical tracking module designed to document disease occurrences and manage their lifecycle from onset to recovery,. Moving beyond a simple logging tool, this system functions as an intelligent diagnostic assistant and treatment tracker, heavily utilizing the V11.4.6 Optional Fields Strategy to accommodate varying field conditions (rushed entry vs. detailed veterinary documentation),.

### 40.1.1 Core Objectives

1. \*\*Lifecycle Management:\*\* Track the state of a health issue across discrete stages (Under Treatment, Recovering, Recovered, Chronic, Deceased).

2. \*\*Frictionless Data Entry:\*\* Provide "Quick Entry" for immediate field capture and "Detailed Entry" for comprehensive medical history,.

3. \*\*Treatment Effectiveness & ROI:\*\* Link treatment costs directly to farm financials to evaluate the ROI of specific interventions and veterinarians,.

4. \*\*AI & Traditional Medicine Integration:\*\* Incorporate validated Ethno-Veterinary Practices (EVP) and AI-driven diagnostic assistance to reduce reliance on expensive professional interventions for mild issues,.

---

## 40.2 Database Schema: `health\_records`

The module utilizes the V11.4.6 normalized schema with a dual-timestamp architecture, ensuring chronological integrity regardless of offline entry and device clock drift,.

| Field Name | Data Type | Constraint/Index | Description |

| :--- | :--- | :--- | :--- |

| `health\_id` | `UUID` | Primary Key | Firebase Auto-ID unique identifier. |

| `farmer\_id` | `UUID` | Foreign Key, Index | Owner reference for tenant isolation. |

| `animal\_id` | `UUID` | Foreign Key, Index | Reference to the affected animal. |

| `condition\_name` | `String` | Index | Predefined list (Mastitis, Diarrhea, etc.) or custom. |

| `onset\_date` | `Date` | Index | Date symptoms were first observed. |

| `severity` | `Enum` | Index | `Mild`, `Moderate`, `Severe`, `Critical`. |

| `symptoms` | `JSON Array`| - | List of specific clinical signs observed. |

| `body\_temperature`| `Decimal` | Optional | Recorded temperature in Fahrenheit. |

| `body\_weight\_kg` | `Decimal` | Optional | Weight at time of illness (updates animal summary). |

| `treatment\_type` | `Enum` | Required | `EVP`, `Veterinary`, `Combined`, `Monitoring Only`. |

| `treatment\_description`| `Text` | Optional | Detailed clinical notes on the protocol applied. |

| `treatment\_start\_date`| `Date` | Optional | Date treatment formally commenced. |

| `treatment\_end\_date`| `Date` | Optional | Date treatment was completed. |

| `treatment\_duration\_days`| `Integer`| Calculated | Auto-calculated interval (end\_date - start\_date). |

| `treatment\_cost` | `Decimal` | Optional | Financial cost; triggers auto-expense creation. |

| `medication\_given`| `JSON Array`| Optional | List of medicines, antibiotics, NSAIDs used. |

| `veterinarian\_consulted`| `Boolean` | Optional | Flag indicating professional intervention. |

| `outcome` | `Enum` | Conditional | `Resolved`, `Ongoing`, `Chronic`, `Died`, `Euthanized`. |

| `follow\_up\_required`| `Boolean` | Default: `false`| Triggers follow-up scheduling. |

| `follow\_up\_date` | `Date` | Conditional | Triggers "Health Follow-up Due" alert. |

| `photos` | `Array<URL>`| Optional | Images of condition (pre/post-treatment). |

| `notes` | `Text` | Optional | Free text observations (max 500 chars). |

| `user\_recorded\_at`| `Timestamp` | System | Device local time at creation. |

| `server\_normalized\_at`| `Timestamp` | System | UTC time used for chronological validation. |

| `device\_last\_modified`| `String` | System | Device tracking for conflict resolution. |

---

## 40.3 Data Entry Interface (Dual-Mode Architecture)

To support varying field constraints, the form includes a top-level segmented toggle switching between \*\*🚀 Quick Entry\*\* and \*\*📋 Detailed Entry\*\* modes.

### 40.3.1 Quick Entry Mode (Field-Optimized)

Exposes only the absolute minimum fields necessary to establish a valid health record and enable severe-issue tracking.

1. \*\*Animal Selection:\*\* Searchable dropdown prioritizing active animals.

2. \*\*Condition/Illness:\*\* Searchable dropdown with a predefined list of common dairy issues (e.g., Mastitis, Fever, Foot Rot, Diarrhea) + "Other".

3. \*\*Severity Level:\*\* Radio buttons (`Mild`, `Moderate`, `Severe`, `Critical`).

4. \*\*Symptoms Observed:\*\* Checkboxes; at least one must be selected to proceed.

\*Smart Defaults applied on Save:\* `onset\_date` defaults to recording date, `treatment\_type` defaults to 'Monitoring Only', outcome defaults to 'Ongoing'.

### 40.3.2 Detailed Entry Mode (Comprehensive)

Reveals the full clinical form organized into five logical sections.

#### \*\*Section 1: Initial Presentation\*\*

\* \*\*Animal & Condition:\*\* Same as Quick Mode.

\* \*\*Onset Date:\*\* Allows backdating. Validated to prevent future dates or dates before birth,.

\* \*\*Severity:\*\* Visual color coding (`Mild` = Yellow, `Moderate` = Orange, `Severe`/`Critical` = Red).

#### \*\*Section 2: Symptoms & Clinical Signs\*\*

\* \*\*Symptoms Observed:\*\* Multi-select options dynamically filter based on the condition chosen (e.g., if Mastitis: Swollen Udder, Abnormal Milk).

\* \*\*Body Temperature (°F):\*\* Decimal input. System provides normal range indicator (101.0-102.5°F). Displays real-time warning if input represents hypothermia or high fever.

\* \*\*Detailed Description:\*\* Text area (max 500 chars). Serves as critical input if user requests AI diagnostic assistance.

#### \*\*Section 3: Treatment Approach & EVP Integration\*\*

\* \*\*Treatment Type:\*\* Radio buttons (`EVP`, `Veterinary`, `Combined`, `Monitoring Only`).

\* \*\*Treatment Description (Conditional - EVP/Combined):\*\* If EVP is selected, the system surfaces protocols from the Ethno-Veterinary Practices Knowledge Base.

\* \*Display:\* Shows ingredients (e.g., Turmeric, Aloe Vera), preparation steps, application methods, expected timeline, and clinically validated success rates (e.g., "92.09% ICAR validated").

\* \*Warning Signs:\* Displays explicit escalation triggers (e.g., "If swelling worsens after 48 hours, seek veterinary care").

\* \*\*Medicines Used (Conditional - Vet/Combined):\*\* Checkboxes categorized by drug class (Antibiotics, Anti-inflammatory, Antipyretic) + custom text entry.

\* \*\*Veterinarian Consulted:\*\* Options for `No`, `Consulted by phone`, `Visited on-farm`, `Taken to clinic`.

#### \*\*Section 4: Monitoring & Recovery\*\*

\* \*\*Treatment Duration:\*\* Numeric input. Automatically calculates expected `treatment\_end\_date`.

\* \*\*Treatment Outcome:\*\* Tracks state transitions. Options include `Resolved`, `Ongoing`, `Chronic`, `Died`, `Euthanized`.

\* \*Logic:\* If `Resolved` is selected, system calculates "Days to resolution".

\* \*\*Follow-up Required:\*\* Toggle. If Yes, exposes a date picker. Maps directly to the Alert Engine.

#### \*\*Section 5: Cost & Documentation\*\*

\* \*\*Treatment Cost (₹):\*\* Numeric input. Links health interventions to farm profitability.

\* \*\*Photos:\*\* Max 5 uploads (pre-treatment, mid-treatment, recovery). Handled via offline-capable upload queue with 95% image compression for rural networks,.

\* \*\*Detailed Log:\*\* Text area for day-by-day clinical notes.

---

## 40.4 Status Tracking & State Machine

The module governs the clinical lifecycle of the animal, seamlessly updating Dashboard widgets and alert pipelines based on the recorded status.

| Status | Operational Impact & System Behavior |

| :--- | :--- |

| \*\*Under Treatment\*\* | Appears in "Active Health Issues" dashboard widget. Warning icon added to Animal Profile. Triggers "Long-term Treatment Review" alert if unchanged for >14 days,. |

| \*\*Recovering\*\* | Moved to "Monitoring Required" dashboard section. Monitored for follow-up dates. |

| \*\*Recovered\*\* | Cleared from active health lists. Recorded in historical analytics to calculate recovery rates. |

| \*\*Chronic/Ongoing\*\* | Listed permanently under "Special Care Animals". Does not penalize ongoing health scores heavily but alerts user to long-term management needs,. |

| \*\*Deceased/Euthanized\*\*| Instantly triggers the Animal Status Management workflow. Archives the animal, stops all future breeding/preventive alerts, and terminates active milk recording. |

---

## 40.5 AI Diagnostics & Triage Workflow (V11 Feature)

Integrated with Gemini AI, the system serves as a diagnostic copilot.

1. \*\*Input Collection:\*\* User records symptoms and uploads photos.

2. \*\*Tier 1 Execution:\*\* If network is active, the query is routed to the "Critical Health" priority queue (0-second wait time, bypassing general AI limits).

3. \*\*RAG Processing:\*\* The system retrieves farm history (e.g., "Animal had mastitis 3 months ago") and localized veterinary guidelines,.

4. \*\*Triage Output:\*\*

\* \*\*Mild:\*\* Suggests EVP protocol with local ingredients.

\* \*\*Moderate/Severe:\*\* Recommends immediate veterinary intervention while suggesting supportive care.

5. \*\*Medical Liability Protection:\*\* All AI health outputs carry a mandatory disclaimer enforcing that the AI provides educational triage, not definitive veterinary diagnoses,.

6. \*\*Offline Fallback:\*\* If internet is unavailable, a Javascript-based Decision Tree Symptom Checker executes locally, matching 20 common conditions (e.g., Fever + Abnormal Milk = Likely Mastitis) and pulling cached EVP documents,.

---

## 40.6 Alert System Integration

The module acts as the primary publisher for specific health alerts within the 14-type Alert Engine.

### 40.6.1 Severe Health Issue - No Treatment (Alert Type 11)

\* \*\*Trigger:\*\* Health record marked `Severity = Severe` or `Critical` \*\*AND\*\* no outcome update/treatment logged for 24 hours,.

\* \*\*Priority:\*\* 🔴 Red (Urgent). Repeats every 12 hours.

\* \*\*Dismissible:\*\* No.

\* \*\*Clear Condition:\*\* Logging a treatment protocol, entering a cost, or updating the status to Recovering/Resolved.

### 40.6.2 Health Follow-up Due (Alert Type 12)

\* \*\*Trigger:\*\* `follow\_up\_date` approaches.

\* \*\*Priority:\*\* 🟡 Yellow (1 day before) → 🟠 Orange (On due date).

\* \*\*Clear Condition:\*\* Creating a new health record for the follow-up, or updating the existing record's status to `Recovered`.

### 40.6.3 Long-term Treatment Review (Alert Type 13)

\* \*\*Trigger:\*\* Status remains `Under Treatment` or `Ongoing` for >14 days without an update.

\* \*\*Priority:\*\* 🟠 Orange. Weekly reminder.

\* \*\*Dismissible:\*\* ✅ Yes (Prevents alert fatigue for stubborn conditions).

---

## 40.7 Automated System Actions (Post-Save Cascade)

Saving a health record is an atomic operation that initiates several background updates:

1. \*\*Health Score Recalculation:\*\* The animal's 0-100 Health Score is dynamically updated. Recent illness lowers the score, while rapid, successful treatment (`Resolved` in few days) mitigates the penalty.

2. \*\*Financial Auto-Generation:\*\* If `treatment\_cost` > 0, an Expense transaction is instantly generated in the `financial\_transactions` table under `Livestock Care > Health Treatment`, linked directly to the `health\_id`.

3. \*\*Activity Log Audit:\*\* A timeline entry is written (e.g., "🏥 Ganga health record: Mastitis - Under Treatment").

4. \*\*AI Recurrence Check:\*\* If the AI detects the same condition happening repeatedly to the same animal (e.g., 3x in 6 months), it surfaces a proactive "Anomaly Detection" insight suggesting a systemic review of environment or nutrition,.

---

## 40.8 Validation & Data Integrity Rules

The module implements the V11.4.6 4-Layer validation architecture.

\* \*\*Category B (Date Logic):\*\* `onset\_date` and `treatment\_start\_date` cannot pre-date the animal's Date of Birth. `treatment\_end\_date` cannot pre-date `treatment\_start\_date`,.

\* \*\*Category F (Retroactive Cascade):\*\* If a health record is edited to change the status from `Deceased` back to `Recovered` (correcting a mistake), the system invokes a cascade update to restore the animal to Active status across the farm,.

\* \*\*Conflict Resolution (Sync):\*\* If a farm worker logs "Mild" offline on a phone, and the farm manager simultaneously logs "Severe" offline on a tablet, the system flags the `severity` field for manual review during sync to prevent inappropriate medical downgrades,.

## Prompt:

# 41. Health History & Scoring

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Analytics, UI View, and Algorithmic Engine

\*\*Dependencies:\*\* Health/Treatment Register, Vaccination System, Deworming System, Dehorning System, AI Integration System (Gemini)

\*\*Architectural Role:\*\* Centralized aggregation of all medical, preventive, and clinical data for a single animal, powered by an algorithmic scoring engine to provide objective health assessments and AI-driven insights.

---

## 41.1 System Overview & Objectives

The Health History & Scoring module transforms fragmented medical records (vaccinations, dewormings, treatments) into a cohesive, actionable narrative. It replaces subjective farmer estimations of an animal's health with a deterministic, data-driven \*\*Health Score\*\* (0-100), supplemented by AI-generated insights.

### Core Objectives:

1. \*\*Unified Medical Record:\*\* Consolidate all health-related events (preventive and reactive) into a single, filterable timeline.

2. \*\*Objective Benchmarking:\*\* Calculate a dynamic Health Score based on compliance, disease incidence, and recovery metrics.

3. \*\*Proactive Interventions:\*\* Utilize AI to identify recurring health patterns and suggest preventive care.

4. \*\*Financial Context:\*\* Track the lifetime cost of health interventions, comparing preventive vs. reactive expenses.

---

## 41.2 The Health Scoring Algorithm

The Health Score provides an objective 0-100 rating indicating the animal's overall wellbeing and the farmer's management compliance. The score is recalculated dynamically whenever a new health record is added or edited, and cached for 24 hours to optimize performance.

### 41.2.1 Score Components & Weighting

The algorithm evaluates five distinct factors to calculate the final score:

1. \*\*Vaccination Compliance (30% Weight):\*\*

\* \*Logic:\* `(On-time vaccinations / Total vaccinations) × 100`.

\* \*Definition:\* "On-time" implies the vaccine was administered within ±7 days of the calculated due date.

2. \*\*Disease Frequency/Incidence (25% Weight):\*\*

\* \*Logic:\* Evaluates the number of health issues recorded in the last 12-24 months.

\* \*Threshold:\* Maximum of 3 issues per year is considered "normal" baseline (100 points for this component). More than 3 results in a proportional reduction.

3. \*\*Treatment Effectiveness (20% Weight):\*\*

\* \*Logic:\* `(Recovered cases / Total health issues) × 100`.

\* \*Exclusions:\* Excludes currently ongoing treatments; evaluates only completed cases (Resolved vs. Chronic/Deceased).

4. \*\*Recovery Time (15% Weight):\*\*

\* \*Logic:\* Analyzes the average days to resolution (Treatment End Date - Onset Date) compared to standard acceptable recovery windows.

5. \*\*Current Active Issues (10% Weight):\*\*

\* \*Logic:\* Binary/Deductive scoring based on whether the animal currently has an active, ongoing health issue.

### 41.2.2 Score Display & Color Coding

The calculated score translates into a visual rating system using the application's standard semantic colors:

\* \*\*90-100:\*\* 🟢 Green Gradient - "Excellent Health"

\* \*\*80-89:\*\* 🟢 Light Green - "Very Good Health"

\* \*\*70-79:\*\* 🟡 Yellow - "Good Health"

\* \*\*60-69:\*\* 🟠 Orange - "Fair Health - Monitor Closely"

\* \*\*Below 60:\*\* 🔴 Red - "Poor Health - Attention Needed"

---

## 41.3 Interface 1: Health History Card (Animal Profile)

Located on the Individual Animal Profile (Card 5), this view provides a high-level summary. It defaults to a collapsed state and expands via progressive disclosure.

### 41.3.1 Header (Collapsed State)

\* \*\*Icon:\*\* 🏥 Medical cross.

\* \*\*Title:\*\* "Health History".

\* \*\*Summary:\*\* Dynamic text summarizing totals (e.g., "18 vaccinations • 12 dewormings • 3 health issues • Total cost: ₹12,450").

### 41.3.2 Summary Statistics (Expanded State)

Displays a 4-column grid (2x2 on mobile):

\* \*\*Total Vaccinations:\*\* Count, plus a compliance indicator (e.g., "95% on-time ✓") and a syringe icon 💉.

\* \*\*Total Dewormings:\*\* Count, date of last administration, and a pill icon 💊.

\* \*\*Health Issues:\*\* Count, resolution status (e.g., "All resolved" or "1 active"), and a stethoscope icon 🩺.

\* \*\*Health Costs:\*\* Total expenditure (₹) over the last 12 months with a trend comparison arrow (↑/↓/→) and a money icon 💰.

### 41.3.3 AI Health Insights Panel

Directly below the score breakdown, a collapsible section titled "AI Health Analysis" (marked with a ✨ sparkle icon) displays Gemini-generated insights:

\* \*\*Health Strengths:\*\* Bulleted list of positive patterns (e.g., "Excellent vaccination compliance (top 10% in your herd)").

\* \*\*Areas to Monitor:\*\* Identification of recurring issues (e.g., "Mastitis episodes: 2 occurrences in last year").

\* \*\*Recommendations:\*\* Actionable advice (e.g., "Consider udder hygiene protocol review").

\* \*\*Predicted Risk:\*\* Probability estimation of health issues in the next 3 months.

### 41.3.4 Recent Records Timeline

A vertical timeline showing the 5 most recent medical events, color-coded by category:

\* \*\*Vaccinations (Blue accent):\*\* Date, vaccine name, cost, next due date, and compliance badge.

\* \*\*Dewormings (Green accent):\*\* Date, medicine, dose, cost, and active/completed withdrawal status.

\* \*\*Dehorning (Gray accent):\*\* (For calves only) Date, method, age at dehorning.

\* \*\*Health Issues (Red/Orange accent):\*\* Date, condition, treatment used, duration, outcome, and severity dot indicator.

A footer button, "\[View Complete Health History\]", navigates to the dedicated full-page screen.

---

## 41.4 Interface 2: Complete Health History Page (Screen 7)

A dedicated, standalone screen detailing the lifetime medical record of the animal.

### 41.4.1 Layout & Navigation

\* \*\*Route:\*\* `/animals/:animal\_id/health-history`.

\* \*\*Header:\*\* Features back navigation, title "Health History - \[Name\] (\[Tag\])", an AI analysis chat icon, filter icon, and export icon.

\* \*\*Grouping Toggle:\*\* Users can switch the layout between "Group by: Category" (default) or "Chronological".

### 41.4.2 Category Grouping View

When grouped by category, the content is split into four collapsible sections:

1. \*\*Vaccinations:\*\* Timeline of all doses. Includes a "Vaccination Schedule Overview" table detailing the required intervals for specific vaccines (e.g., FMD every 6 months).

2. \*\*Dewormings:\*\* Complete timeline. Features the \*\*Dual Timeline Tracking\*\* visual, displaying "Days Since last treatment" (retrospective) alongside "Days Until Next Due" (prospective).

3. \*\*Dehorning (Conditional):\*\* Displays the single procedure record (if the animal is a cow and was dehorned as a calf), including method, age, and photos.

4. \*\*Health Issues & Treatments:\*\* Expandable cards for every illness. Contains sub-timelines showing initial diagnosis, daily treatment applications, follow-up checks, and resolution dates. Grouped internally by status (Active, Recovered, Chronic).

### 41.4.3 Record Detail Popups

Tapping any individual record opens a comprehensive modal:

\* \*\*Vaccination/Deworming:\*\* Shows batch numbers, route of administration, withdrawal periods, and compliance context.

\* \*\*Treatments:\*\* Shows complete symptom lists, body temperature, EVP protocols or veterinary regimens used, exact medication dosages, and cost breakdown. Offers actions to edit, delete, or schedule a follow-up.

### 41.4.4 Cost Analysis Section

Located at the bottom of the screen, this section evaluates the financial impact of the animal's health:

\* \*\*Total Lifetime Health Costs:\*\* Large numeric display.

\* \*\*Breakdown:\*\* Visual pie or bar chart dividing costs into Vaccinations, Dewormings, Health Issues, and Dehorning.

\* \*\*Preventive vs. Reactive Ratio:\*\* Evaluates the balance of spending (e.g., spending more on vaccines vs. emergency treatments).

\* \*\*Cost Trend:\*\* A 12-month line graph showing expenditure spikes.

---

## 41.5 Search, Filtering & Export

To manage animals with extensive multi-year histories, the module includes robust data retrieval tools.

### 41.5.1 Filter Panel

Accessed via the settings/filter icon, supporting compound queries:

\* \*\*By Category:\*\* Checkboxes for Vaccinations, Dewormings, Dehorning, Health Issues (OR logic).

\* \*\*By Date Range:\*\* Presets (Last 30 days, Last 6 months, All time) and custom pickers.

\* \*\*By Status:\*\* On-time/Delayed (preventive), Resolved/Ongoing (issues), Active withdrawal.

\* \*\*By Severity:\*\* Mild, Moderate, Severe.

\* \*\*By Cost:\*\* Dual slider (₹0 - ₹10,000+).

\* \*\*Search Field:\*\* Real-time text search targeting condition names, medicine names, and free-text notes.

### 41.5.2 Export Functionality

Users can export the complete or filtered history for veterinary review or cooperative compliance.

\* \*\*Formats:\*\* PDF (formatted clinical report) or Excel/CSV (tabular data).

\* \*\*Inclusions:\*\* Checkboxes allow users to optionally include the health score graph, cost breakdowns, compliance metrics, animal photos, and detailed treatment logs.

\* \*\*AI Summary (V9.0):\*\* A checkbox labeled "Include AI health summary" prompts Gemini to analyze the exported dataset and prepend an executive summary regarding health trends, risk factors, and herd comparisons directly onto the PDF.

## Prompt:

# 42. Medical Liability & Disclaimer Framework

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Security, Compliance & AI Guardrail System

\*\*Architectural Role:\*\* Legal risk mitigation, user safety enforcement, and boundary management for AI health diagnostics.

\*\*Dependencies:\*\* AI Integration System (Gemini API), User Settings (State Management), Audit Logging System, Terms of Service Module.

---

## 42.1 System Overview & Problem Statement

The integration of the Gemini AI for animal health diagnostics introduces significant medical liability risks. If a misdiagnosis or incorrect treatment recommendation generated by the AI causes harm to an animal or economic loss to the farmer, the application creators could face liability.

The \*\*Medical Liability & Disclaimer Framework\*\* is a multi-layered defense mechanism designed to strictly enforce the boundary between "educational information" and "professional veterinary medical advice." It ensures that the application operates legally as a decision-support and educational tool rather than a diagnostic medical device.

### 42.1.1 Core Objectives

1. \*\*Risk Mitigation:\*\* Prevent the AI from generating definitive diagnoses or prescribing specific drug dosages.

2. \*\*User Transparency:\*\* Ensure farmers explicitly understand and acknowledge the limitations of the AI Assistant before use.

3. \*\*Auditability:\*\* Maintain an immutable, long-term log of all AI health interactions for legal defense.

4. \*\*Safe Fallbacks:\*\* Proactively route severe or critical health cases to human veterinary professionals.

---

## 42.2 The Informational vs. Medical Advice Boundary (Tier 1 Constraints)

The system enforces strict operational boundaries regarding what the AI is permitted to generate. These constraints must be hardcoded into both the AI System Prompts and the output validation parsers.

### 42.2.1 Prohibited AI Outputs (What AI CANNOT Provide)

The AI engine is strictly blocked from providing the following:

\* \*\*Definitive Diagnosis:\*\* e.g., \*"Your animal definitely has Mastitis."\*

\* \*\*Treatment Prescriptions:\*\* e.g., \*"Give 500mg of Amoxicillin immediately."\*

\* \*\*Emergency Decisions:\*\* e.g., \*"This is not an emergency, you can wait."\*

\* \*\*Severity Assessments:\*\* e.g., \*"This is a minor issue."\*

### 42.2.2 Permitted AI Outputs (What AI CAN Provide)

The AI is encouraged to provide the following supportive context:

\* \*\*Educational Context:\*\* e.g., \*"The symptoms described are consistent with conditions like Mastitis or Udder Edema."\*

\* \*\*Veterinary Consultation Prompts:\*\* e.g., \*"Consider discussing these specific symptoms with your veterinarian."\*

\* \*\*EVP Information Retrieval:\*\* e.g., \*"According to the ICAR database, the traditional Ethno-Veterinary protocol for these symptoms includes..."\*

\* \*\*Pattern Observations:\*\* e.g., \*"Similar cases in your herd history often involved..."\*

---

## 42.3 User Interface (UI) & Acknowledgment Workflows

To ensure informed consent, the application utilizes a progressive disclaimer system.

### 42.3.1 First-Time User Acknowledgment Modal

Triggered the very first time a user submits a query to the AI Assistant that is classified as health-related.

\* \*\*UI Component:\*\* Center-screen Modal (Cannot be bypassed without interaction).

\* \*\*Content:\*\* Full explanation of the AI's limitations as an educational tool.

\* \*\*Action Required:\*\* User must tap a primary button labeled \*\*\[I Understand\]\*\* to proceed.

\* \*\*State Persistence:\*\* Upon acknowledgment, the system stores the following in `IndexedDB` and syncs to `Firebase`:

\* `ai\_disclaimer\_accepted: true`

\* `accepted\_date: <ISO\_Timestamp>`

\* \*\*Toggle:\*\* A checkbox labeled \*"Don't show again"\* allows the user to dismiss the full modal for future queries, but the system continues to apply condensed disclaimers.

### 42.3.2 Mandatory Persistent Disclaimer (Every Response)

Regardless of previous acknowledgments, every AI response pertaining to animal health MUST prepend a prominent disclaimer banner.

\* \*\*Placement:\*\* Displayed prominently at the TOP of the chat bubble or response card.

\* \*\*Visual Design:\*\* Warning styling (yellow/amber background, alert icon).

\* \*\*Exact Required Text:\*\* \*"⚠️ \*\*Educational Information Only.\*\* This is NOT medical advice. Always consult a qualified veterinarian for diagnosis and treatment. Dairy Sathi is not liable for decisions based on AI suggestions."\*

\* \*\*Translation:\*\* This exact phrasing must be strictly translated into Gujarati and Hindi by professional translators to ensure legal validity in the user's primary language.

---

## 42.4 Content Filtering & Response Interception Pipeline

To prevent AI hallucinations from violating the medical boundary, the system implements a two-step prompt and parser filtration system.

### 42.4.1 Step 1: System Prompt Guardrails

Every health-related query sent to the Gemini API is automatically wrapped with the following system instruction:

\\> \*"You are an educational assistant, NOT a veterinarian. Never diagnose. Always recommend professional consultation for serious symptoms."\*

### 42.4.2 Step 2: Response Parser (Output Interception)

Before the AI response is rendered to the user interface, a client-side (and cloud-side) Regex parser scans the output for prohibited deterministic phrasing.

\*\*Prohibited Phrase Dictionary (includes localized variants):\*\*

\* \*"diagnosed with"\*

\* \*"definitely has"\*

\* \*"no need for vet"\*

\* \*"you should give \[specific drug/dose\]"\*

\*\*Interception Logic:\*\*

If any prohibited phrase is detected by the parser, the original AI response is completely blocked. It is replaced with a safe, hardcoded fallback message:

\\> \*"Please consult a veterinarian for proper diagnosis and treatment."\*

### 42.4.3 Severity Escalation (Automatic Vet Referral)

If the AI detects symptoms that indicate a severe or critical condition (e.g., inability to stand, severe bleeding, bloat), the system triggers an automatic veterinary referral flow, suspending standard troubleshooting.

---

## 42.5 Legal Documentation & Audit Trails

To provide robust legal defense and compliance, the application architecture includes comprehensive documentation and logging mechanisms.

### 42.5.1 Terms of Service (ToS) Integration

The application's Terms of Service includes a dedicated clause explicitly addressing the AI module:

\* \*\*Section:\*\* "AI Assistant Limitations".

\* \*\*Clause Definition:\*\* The user legally acknowledges the AI is an educational tool only.

\* \*\*Liability Waiver:\*\* Explicitly states that Anthropic, Google (Gemini), and the Dairy Sathi app creators are not responsible or liable for any AI-based farm decisions.

\* \*\*Veterinary Relationship:\*\* Clarifies that the app does not replace a valid veterinarian-client-patient relationship (VCPR).

### 42.5.2 Immutable Audit Trail

A specialized logging protocol is enforced for all health-related AI interactions to prove that the disclaimer was shown and to document exactly what the AI recommended.

\* \*\*Logging Trigger:\*\* Every AI health query executed by the user.

\* \*\*Data Captured:\*\*

\* Original `Query text` (including transcribed voice input).

\* Exact `AI response` generated.

\* Boolean flag indicating `disclaimer shown`.

\* `user\_id` and device timestamp (`user\_recorded\_at`).

\* \*\*Retention Policy:\*\* These specific logs are retained for a minimum of \*\*2 years\*\* to ensure coverage during potential liability disputes.

\* \*\*User Transparency:\*\* Users can access their own AI query history via \*Settings → Data & Privacy → AI Usage History\*.

### 42.5.3 Operational Prerequisite (Insurance)

As a final layer of the liability framework, the technical specification mandates an operational prerequisite before the application goes live to production.

\* \*\*Requirement:\*\* The development/business team must obtain Professional Liability Insurance (Errors & Omissions / E&O).

\* \*\*Coverage Scope:\*\* The policy must explicitly cover claims arising from "AI misinterpretation" or software-provided insights.

## Prompt:

# 43. Milk Allocation Strategy (Sold-First Method)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Business Logic & Data Entry Workflow

\*\*Architectural Role:\*\* Reverses traditional production tracking by deriving "Total Production" from verified "Sales" and estimated "Consumption" to ensure financial alignment.

\*\*Dependencies:\*\* `production\_records`, `financial\_transactions`, Animal Master (for Calf counts), Enhanced Milk Recording System (OCR/SMS Inputs).

---

## 43.1 System Overview & Philosophy

The Milk Allocation System represents a fundamental redesign of farm-level milk production tracking. Traditionally, dairy software asks farmers to input their "Total Production," a number they rarely measure precisely. However, farmers know exactly what they \*sell\* because they receive a printed payment slip from their dairy cooperative.

The \*\*"Sold-First Method"\*\* aligns the software with the farmer's reality. It designates the "Milk Sold" volume as the primary, highly-accurate anchor data point. The system then prompts the farmer to estimate secondary allocations (Calf Feeding, Home Consumption, Waste). Finally, the application calculates the "Total Production" mathematically from these combined variables.

### 43.1.1 Core Objectives

1. \*\*Financial Accuracy:\*\* Ensure that revenue calculations strictly match the dairy cooperative's payment slips.

2. \*\*Cognitive Offloading:\*\* Remove the mental math burden from the farmer by calculating totals automatically based on simple per-shift or age-based inputs.

3. \*\*Comprehensive Accounting:\*\* Track all milk produced on the farm, preventing "lost" liters that were fed to calves or consumed by the household.

---

## 43.2 The Core Mathematical Model

The allocation strategy is governed by a deterministic, client-side JavaScript equation.

\*\*Total Production Formula:\*\*

\$\$Total\\\_Production = Milk\\\_Sold + Calf\\\_Consumption + Home\\\_Consumption + Waste\\\_Spoilage\$\$

\* \*\*Milk Sold:\*\* Verified anchor data (Manual input, OCR, or SMS parsing).

\* \*\*Calf Consumption:\*\* System-estimated or user-overridden.

\* \*\*Home Consumption:\*\* Calculated from user's per-shift estimate.

\* \*\*Waste/Spoilage:\*\* Optional user input for discarded milk.

---

## 43.3 Data Entry Workflow & Component Specifications

The user interface for the Sold-First Method is designed as a single-page scrollable form, structured sequentially to build the final calculation.

### 43.3.1 Primary Input: Milk Sold (The Anchor)

Located at the top of the form, this section is visually emphasized to denote its status as the most critical input.

\* \*\*Visual Design:\*\* Light blue background (`#EFF6FF`), solid blue border, with a receipt icon to establish connection to physical payment slips.

\* \*\*Input Field (`milk\_sold\_liters`):\*\* Large (18px) numeric input with a decimal keyboard.

\* \*\*Contextual Help:\*\* A collapsible "Show Example Slip" component displays a sample dairy cooperative receipt with a red arrow pointing to the "Milk Delivered" line, explicitly showing the farmer where to find this anchor number.

\* \*\*Real-Time Display:\*\* Dynamically updates a readout stating: "Milk sold: \[X\] L" and "Remaining to allocate: \[Y\]".

### 43.3.2 Consumption Allocation 1: Calf Feeding

Milk fed to calves represents a significant, often untracked investment. The system offers two input methods for flexibility.

\* \*\*Method A: Quick Calculator (Recommended):\*\* An intelligent bottom-sheet/modal calculator.

\* \*Logic:\* The system queries the `animals` table for all active calves aged 0-90 days.

\* \*Age-Based Daily Need Formula\*:

\* \*\*0-15 days:\*\* 4.5 L/day (High demand, 2.25L per shift × 2)

\* \*\*16-30 days:\*\* 4.5 L/day (Full milk diet)

\* \*\*31-60 days:\*\* 3.5 L/day (Starter feed introduced)

\* \*\*61-90 days:\*\* 2.5 L/day (Weaning phase)

\* \*\*91+ days:\*\* 0 L/day (Weaned)

\* \*Execution:\* The system multiplies each calf's daily need by the period length (e.g., 15 days) and sums the total. The farmer taps "Use This Amount" to auto-fill the field.

\* \*\*Method B: Manual Entry:\*\* A standard decimal input field allowing the farmer to bypass the calculator and input a known total estimate directly.

### 43.3.3 Consumption Allocation 2: Home Use

Farmers struggle to estimate 15-day home consumption totals, but easily know their per-milking usage.

\* \*\*Per-Shift Input (`home\_per\_shift\_liters`):\*\* The user enters the volume consumed per single milking shift (e.g., "2 L").

\* \*\*Real-Time Calculation Engine:\*\* A dynamic display box shows the math: \*Per shift: 2 L, Shifts per day: 2 (morning + evening), Days in period: 15. Total: 60 Liters\*.

\* \*\*Advanced Overrides (Collapsible):\*\*

\* \*Different Shift Amounts:\* Allows separate inputs for Morning and Evening shifts if usage varies.

\* \*Days Adjusted:\* Allows changing the default period days (e.g., 13 instead of 15 if the family traveled).

### 43.3.4 Consumption Allocation 3: Waste & Spoilage (V11.3+ Addition)

Ensures the math balances without forcing farmers to falsely inflate "Home Use" to account for lost milk.

\* \*\*Input Field (`waste\_spoilage\_liters`):\*\* Decimal input.

\* \*\*Reason Tracking (`waste\_reason`):\*\* Dropdown tracking the cause (Spill, Mastitis/Antibiotic Withdrawal, Quality Rejection, Storage Spoilage, Other).

### 43.3.5 The Calculated Output: Total Production (Read-Only)

The culmination of the form is a prominent, read-only display box that calculates the grand total.

\* \*\*Visual Design:\*\* Bold, uppercase header ("YOUR FARM'S TOTAL PRODUCTION") with a subtle shadow and 2px primary color border.

\* \*\*Allocation Breakdown:\*\* Displays a three-line summary (Sold, Calf Feed, Home Use) with calculated percentages (e.g., "• Milk Sold: 380 L (71.7%)").

\* \*\*Immutability Indicator:\*\* Features a lock icon with a tooltip ("Automatically calculated - not editable") to reinforce the Sold-First philosophy.

---

## 43.4 Revenue Calculation & Financial Linkage

A critical feature of the Sold-First method is preventing false revenue projections based on total production.

\* \*\*Financial Isolation:\*\* The system explicitly notes: \*"Revenue calculated from milk sold only... not total production. This ensures your income records match actual dairy payments."\*.

\* \*\*Rate Input (`price\_per\_liter`):\*\* The farmer enters the per-liter rate (pre-filled from the previous record or cooperative defaults).

\* \*\*Atomic Batch Write (V11.4 Schema Normalization):\*\*

\* Upon saving, the system creates the operational record in `production\_records`.

\* Simultaneously, if a price is entered, an auto-generated Income transaction is created in `financial\_transactions`.

\* Amount = `milk\_sold\_liters` × `price\_per\_liter`.

\* Linkage: The transaction's `linked\_production\_id` points to the generated `production\_records` ID.

---

## 43.5 Integration with Advanced Input Methods

The Sold-First strategy serves as the foundation for the application's automated entry workflows.

1. \*\*Camera OCR (Receipt Scan):\*\* The Gemini Vision API parses the physical dairy slip. It extracts the "Milk Sold" and "Price" values and pre-fills the Anchor Data section.

2. \*\*SMS Import (Regex Parser):\*\* The local parser extracts the "Milk Sold" and "Price" from the cooperative's SMS.

3. \*\*Completion Requirement:\*\* Regardless of whether OCR or SMS is used to import the \*Sold\* data, the form enters an incomplete state, requiring the user to manually verify or input the \*Calf\* and \*Home\* estimates before the Total Production calculation can finalize and unlock the Save button.

---

## 43.6 Validation & Business Rules

Rigorous client-side validation enforces logic across the allocations.

\* \*\*Zero Milk Sold:\*\* If `milk\_sold\_liters == 0` but consumption > 0, an intervention dialog appears ("No Milk Sold? You produced milk but didn't sell. Correct?") with options to review or confirm.

\* \*\*Extremely High Values:\*\* If `milk\_sold\_liters > 2000` for a 15-day period, a warning prompts verification against historical averages.

\* \*\*Zero Total Production:\*\* A hard block prevents saving if Sold, Calf, Home, and Waste are all exactly 0.

\* \*\*Waste Threshold:\*\* A soft warning triggers if `waste\_spoilage\_liters` represents >10% of total production, indicating a potential operational crisis.

---

## 43.7 Backward Compatibility & Historical Data Migration

To accommodate data from legacy versions (pre-V8.0) where farmers guessed "Total Production" upfront, the system employs a migration strategy.

\* \*\*Database Flag:\*\* New records include `entry\_method = 'sold\_first'`. Legacy records are marked `entry\_method = 'total\_first'`.

\* \*\*Migration Option 1 (Default):\*\* Assumes 100% Sold. For historical records, `milk\_sold\_liters` is set equal to `total\_production\_liters`, with consumption fields set to 0. A badge notes "Pre-allocation tracking".

\* \*\*Migration Option 2 (Advanced):\*\* An AI/algorithmic wizard retroactively estimates historical calf consumption based on calf ages at that specific historical date, adjusts home consumption, and reverse-calculates the actual sold amount.

---

## 43.8 Analytics & Reporting Impact

The Sold-First method transforms the "Milk Production Report" by shifting the focus from gross volume to \*\*Allocation Efficiency\*\*.

\* \*\*Visualizations:\*\* The report dashboard replaces simple volume bar charts with \*\*Allocation Pie Charts\*\*, dividing production into Sold (Revenue), Calves (Investment), and Home (Family).

\* \*\*Benchmarking:\*\* Generates AI-driven insights (e.g., \*"You sold 76% of total production this month. Regional average: 78%. Consider weaning calves earlier to increase sales percentage."\*).

## Prompt:

# 44. Bi-Monthly Milk Recording Form

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Entry Workflow & Financial Bridge

\*\*Route:\*\* `/milk-records/add`

\*\*Architectural Role:\*\* Primary data ingestion point for farm-level milk production, utilizing the "Sold-First Method" to guarantee financial accuracy and seamlessly bridging production metrics with financial tracking via atomic batch operations.

---

## 44.1 System Overview & Philosophy

The Bi-Monthly Milk Recording Form represents a fundamental redesign of farm-level milk tracking. Traditional dairy software asks farmers to input their "Total Production"—a number they rarely measure accurately. However, farmers know exactly what they \*sold\* because they receive a printed payment slip or SMS from their dairy cooperative every 15 days.

This system employs the \*\*"Sold-First Method"\*\*. It designates the "Milk Sold" volume as the primary, highly accurate anchor data point. The application then prompts the farmer to estimate secondary allocations (Calf Feeding, Home Consumption, and Waste). Finally, the system's deterministic logic calculates the "Total Production" mathematically from these combined variables.

### 44.1.1 Core Objectives

1. \*\*Financial Accuracy:\*\* Ensure that revenue calculations strictly match the dairy cooperative's payment slips.

2. \*\*Cognitive Offloading:\*\* Remove mental math burdens via smart calculators for calf and home consumption.

3. \*\*Comprehensive Accounting:\*\* Track all milk produced (including waste and spoilage), preventing "lost" liters.

4. \*\*Schema Normalization (V11.4):\*\* Decouple production tracking from sales transactions to maintain rigorous financial data integrity.

---

## 44.2 Data Input Architecture (The 3 Methods)

To accommodate varying levels of digital literacy and cooperative technical maturity, the form header features a segmented control allowing the user to select from three distinct input methods.

### 44.2.1 Method 1: Manual Entry

\* \*\*Behavior:\*\* The traditional form-based approach where the user types all details.

\* \*\*Target User:\*\* Farmers with irregular cooperative formats or those who prefer manual verification.

\* \*\*UI:\*\* Standard input fields with dynamic calculators.

### 44.2.2 Method 2: Camera OCR (Receipt Scan)

\* \*\*Behavior:\*\* The user taps the Camera icon to scan a physical dairy slip. A camera overlay opens with a bounding box guideline.

\* \*\*Processing:\*\* The image is compressed by 95% (to 150-250KB) for rural network optimization and sent to the Gemini Vision API.

\* \*\*Extraction:\*\* The AI extracts Period Dates, Milk Sold, Price, and Total Amount, auto-filling the form.

\* \*\*Confidence Indicators:\*\*

\* 🟢 \*\*High (>95%):\*\* Green checkmark icon with "Verified ✓" badge.

\* 🟡 \*\*Medium (80-95%):\*\* Yellow warning triangle with "Please verify" badge.

\* 🔴 \*\*Low (<80%):\*\* Red flag with "Review carefully" badge.

### 44.2.3 Method 3: SMS Import (Regex Parser)

\* \*\*Behavior:\*\* The user taps the Clipboard icon to paste a cooperative payment SMS into a text area.

\* \*\*Processing:\*\* A client-side, zero-cost Regex parser scans the text against known cooperative formats (e.g., Banas Dairy, Amul). It executes instantly and completely offline.

\* \*\*Extraction:\*\* Auto-fills Period Dates, Milk Sold, and Price. The original SMS text is preserved in the `sms\_text\_imported` database field for audit trails.

---

## 44.3 Data Entry Modes (V11.2 Optional Fields Strategy)

To minimize data entry friction in the field, the form employs a global toggle: \*\*🚀 Quick Entry\*\* vs \*\*📋 Detailed Entry\*\*.

\* \*\*Quick Entry Mode (Minimum 3 Fields):\*\* Requires only `Period Start Date`, `Period End Date`, and `Milk Sold Liters`. The system assumes 0 for all other parameters and skips financial transaction generation. Saves in under 30 seconds.

\* \*\*Detailed Entry Mode:\*\* Exposes all 8 sections for comprehensive tracking (Calf, Home, Waste, Finance).

---

## 44.4 Detailed Form Specifications (Section-by-Section)

### 44.4.1 Section 1: Period Selection

\* \*\*Period Start Date (Required):\*\* Date picker. Defaults to the 1st or 16th of the current month based on standard bi-monthly cooperative boundaries.

\* \*\*Period End Date (Required):\*\* Date picker. Defaults to the 15th or the last day of the month.

\* \*Validation:\* Must be after the start date.

\* \*Dynamic Display:\* A real-time readout calculates "Period length: \[X\] days". A soft warning appears if the duration deviates from the standard 14-16 days.

\* \*\*Recording Date (Optional):\*\* Defaults to today. Captures when the farmer is physically logging the data.

### 44.4.2 Section 2: Primary Input - Milk Sold (Anchor Data)

Visually emphasized to denote its status as the foundational anchor metric.

\* \*\*Visual Design:\*\* Light blue background container with a prominent 2px solid primary blue border and a receipt icon.

\* \*\*Example Slip Display:\*\* A collapsible helper showing a sample dairy receipt with a red arrow pointing to "Milk Delivered", educating new users on which number to extract.

\* \*\*Input Field (`milk\_sold\_liters`):\*\* Large 18px font with a decimal keyboard.

\* \*\*Real-Time Context:\*\* Below the input, dynamic text reads: \*"Milk sold: \[X\] L | Remaining to allocate: \[Y\]"\*.

### 44.4.3 Section 3: Calf Consumption (Estimated)

Milk fed to calves represents an invisible financial investment. The system offers two sub-methods:

\* \*\*Method A: Quick Calculator (Recommended):\*\* An intelligent bottom-sheet calculator.

\* \*Logic:\* Queries the `animals` table for all active calves aged 0-90 days.

\* \*Algorithm:\*

\* 0-15 days: 4.5 L/day

\* 16-30 days: 4.5 L/day

\* 31-60 days: 3.5 L/day

\* 61-90 days: 2.5 L/day

\* 91+ days: 0 L/day.

\* \*Execution:\* Multiplies the daily need by the period length per calf, displaying a list. The user taps "Use This Amount" to auto-fill the field.

\* \*\*Method B: Manual Entry:\*\* Standard numeric input if the farmer bypasses the calculator.

### 44.4.4 Section 4: Home Consumption (Estimated)

\* \*\*Per-Shift Input (`home\_per\_shift\_liters`):\*\* The user enters the volume consumed per \*single\* milking shift (e.g., "2"). This is easier to estimate than a 15-day total.

\* \*\*Real-Time Calculation Display:\*\* A visual box dynamically updates: \*Per shift: 2 L → Shifts per day: 2 → Days: 15 → Total: 60 Liters\*.

\* \*\*Advanced Overrides (Collapsible):\*\*

\* \*Different Shifts:\* Allows separate morning/evening amounts (e.g., 2.5L Morning, 1.5L Evening).

\* \*Days Adjusted:\* Allows adjusting the period (e.g., 13 days if the family traveled).

### 44.4.5 Section 5: Waste & Spoilage (V11.3 Feature)

Prevents false reporting of home consumption to balance math when milk is lost.

\* \*\*Input Field (`waste\_spoilage\_liters`):\*\* Numeric decimal.

\* \*\*Waste Reason (Dropdown):\*\* Spill/Accident, Mastitis/Antibiotic Withdrawal, Quality Rejection at Dairy, Storage Spoilage, Other.

### 44.4.6 Section 6: Calculated Total Production (Read-Only)

The culmination of the form's logic.

\* \*\*Visual Design:\*\* A highly prominent card with an elevation shadow, thick borders, and a lock icon indicating immutability.

\* \*\*Allocation Breakdown:\*\* Displays a 4-line summary (Sold, Calf, Home, Waste) with calculated percentages relative to the total (e.g., "• Milk Sold: 380 L (67.9%)").

\* \*\*Validation Checkmark:\*\* Displays text: \*"This is calculated automatically from your inputs above"\*.

### 44.4.7 Section 7: Financial Information (Revenue)

\* \*\*Rate Input (`price\_per\_liter`):\*\* Decimal input. Pre-filled from the last recorded period or cooperative default.

\* \*\*Total Revenue Display:\*\* Auto-calculates `milk\_sold\_liters \* price\_per\_liter`.

\* \*\*Educational Banner:\*\* A yellow info box explicitly states: \*"Revenue calculated from milk sold only... not total production. This ensures your income records match actual dairy payments."\*.

---

## 44.5 Validation & Business Rules

Rigorous client-side and pre-save validation (Categories A, B, and E) enforce data integrity.

\* \*\*Zero Milk Sold Logic:\*\* If `milk\_sold\_liters == 0` but consumption inputs are > 0, an intervention dialog intercepts: \*"You produced milk but didn't sell any. Is this correct?"\* (Options: Review / Confirm No Sales).

\* \*\*Extremely High Values:\*\* If `milk\_sold\_liters > 2000` for a 15-day period, a warning prompts verification against the farm's historical averages.

\* \*\*Zero Total Production (Hard Block):\*\* The system prevents saving if Sold, Calf, Home, and Waste are all exactly 0.

\* \*\*Waste Threshold Warning:\*\* Triggers if `waste\_spoilage\_liters` represents >10% of total production, indicating a potential farm management crisis.

---

## 44.6 State Management & Draft Recovery

To protect against data loss during long data entry sessions or app crashes:

\* \*\*Auto-Save:\*\* Fires every 30 seconds to LocalStorage (`draft\_milk\_record`), capturing all field values and a timestamp.

\* \*\*Draft Recovery:\*\* Upon re-entering the route, if a draft exists (under 24 hours old), a dialog prompts: \*"Resume Previous Entry?"\* detailing the draft date and partial volume.

---

## 44.7 Database Schema & Atomic Save Workflow (V11.4)

The V11.4 schema normalizes milk records to decouple biological production from financial transactions, executed as an \*\*Atomic Batch Write\*\*.

### 44.7.1 The Atomic Execution Steps

1. \*\*Validation Check:\*\* Form passes all client-side logic.

2. \*\*Entity 1 (`production\_records`):\*\* Record created containing period dates, `total\_produced\_liters`, allocations, `entry\_method`, and data source flags.

3. \*\*Entity 2 (`financial\_transactions`):\*\* IF `price\_per\_liter` is provided, an Income transaction is generated:

\* `category`: "Income > Milk Sales"

\* `amount`: Auto-calculated revenue.

\* `linked\_production\_id`: Hard-linked to Entity 1.

\* `is\_auto\_created`: True.

4. \*\*IndexedDB Commit & Sync Queue:\*\* Both records are committed locally via IndexedDB transaction and pushed to the background Service Worker sync queue as an "all-or-nothing" batch.

5. \*\*Success State:\*\* User receives a toast: \*"✓ Milk Record Saved! Period: Nov 1-15 | Total: 560L | Revenue: ₹17,100"\*.

6. \*\*Quick Actions:\*\* Bottom sheet presents logical next steps: `\[View Record Details\]`, `\[Add Next Period\]`, `\[Back to Dashboard\]`.

## Prompt:

# 45. Individual Milk Tracking System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Advanced Production Tracking & Analytics Module

\*\*Architectural Role:\*\* Optional, high-granularity data ingestion subsystem. Provides detailed per-animal performance metrics, feeds into the hybrid lactation curve generator, and cross-validates against farm-level bi-monthly records.

\*\*Dependencies:\*\* Animal Master System, Bi-Monthly Milk Recording System, Activity Log, Settings Module.

---

## 45.1 System Overview & Objectives

The Individual Milk Tracking System is an advanced, user-enabled feature designed to track daily milk production at the per-animal level. While the required Bi-Monthly Farm-Level module handles financial compliance via cooperative slips, the Individual Tracking module exists purely for biological and productivity analysis.

### 45.1.1 Core Objectives

1. \*\*Productivity Analysis:\*\* Identify high-performing animals and under-producers to inform culling and breeding decisions.

2. \*\*Lactation Curve Generation:\*\* Build accurate, per-animal lactation curves (Days in Milk vs. Yield).

3. \*\*Frictionless Entry:\*\* Utilize a "Smart Batch Entry" interface allowing farmers to record data for the entire herd in 3-5 minutes, rather than navigating to individual profiles.

4. \*\*Data Quality Control:\*\* Cross-validate individual daily totals against bi-monthly cooperative payment slips via a reconciliation engine.

---

## 45.2 Feature Activation & User Education

Because daily recording requires a significant time commitment, this feature is strictly optional and must be explicitly enabled by the user.

### 45.2.1 Activation Flow

\* \*\*Location:\*\* `Settings > Milk Production > Individual Animal Tracking`.

\* \*\*Toggle:\*\* "Enable Individual Animal Milk Tracking" (Default: OFF).

\* \*\*Warning Message:\*\* "This requires daily data entry and may take 30-45 minutes if recording all animals.".

\* \*\*UI Impact When Enabled:\*\*

\* "Add Animal Milk Record" appears in the FAB Quick Actions menu.

\* "Individual Animal Milk" option appears in the Hamburger menu under Milk Production.

\* Animal profiles reveal the "Milk Production" tab and lactation curves.

### 45.2.2 User Education (First-Time Onboarding)

Upon enabling the feature for the first time, a tip screen appears:

\* \*\*Message:\*\* "Track daily milk production per animal to identify high and low producers, generate accurate lactation curves, and make better breeding decisions.".

\* \*\*Reassurance:\*\* "Recording is optional! You don't need to record every animal every day. Record when convenient or when you notice changes.".

\* \*\*Tips Provided:\*\* Recommends using 'Estimate' mode for speed, focusing on high-priority animals (recent calvers), and notes that even recording 30% of days provides highly useful data.

---

## 45.3 Smart Batch Entry Interface

The system utilizes a Smart Batch Entry screen to handle large volumes of data entry efficiently.

### 45.3.1 Header & Session Controls

\* \*\*Date Picker:\*\* Defaults to today; supports retroactively logging up to 7 past days.

\* \*\*Session Selector (Radio/Toggle):\*\*

\* \*\*Morning Only:\*\* Renders single input field "Morning (L)".

\* \*\*Evening Only:\*\* Renders single input field "Evening (L)".

\* \*\*Full Day Total (Default):\*\* Allows either two separate fields ("Morning" + "Evening") with auto-calculation, or a single "Total Day (L)" field.

### 45.3.2 Filtering & Sorting

To optimize the workflow for large herds (e.g., 50+ animals), robust filtering is provided:

\* \*\*"Show Only" Filter:\*\*

\* `All Milking Animals` (Default).

\* `High Priority` (Filters for recent calvers, low producers, active health issues).

\* `Not Recorded Today`.

\* `Recorded Today`.

\* \*\*Sort Options:\*\* By Tag Number, By Name (A-Z), By Last Recorded (oldest first), By Average Production (lowest first).

### 45.3.3 Recording Methods (Precision Indicator)

Farmers can toggle the precision level of their entry to maintain data integrity.

\* \*\*"Exact" Mode (Default):\*\* Standard black text. Indicates the milk was precisely measured using a scale/weighing machine. Tagged internally as high precision.

\* \*\*"Estimate" Mode:\*\* Input field takes on a slight color tint (light blue/gray) with a `\~` symbol. Indicates a visual estimation by the farmer. Tagged internally as moderate precision.

---

## 45.4 Intelligent Pre-fill & Validation Engine

To achieve the 3-5 minute total entry time target, the system heavily relies on algorithmic pre-filling.

### 45.4.1 Smart Pre-Fill Behavior

If an animal has a consistent recording history, the input fields are pre-populated (shown in light gray text).

\* \*\*Algorithm Factors:\*\* Calculates expected yield based on the last 7 days' average, adjusted for current lactation stage (DIM), and factoring in the recent increasing/decreasing trend.

\* \*\*Interaction:\*\* The farmer can tap a checkmark button to "Quick Confirm" the pre-filled value, tap the field to overwrite it, or leave it empty to skip that animal for the day.

\* \*\*No History:\*\* If production is highly irregular or no history exists, the field remains empty with an "Enter amount" placeholder.

### 45.4.2 Significant Variation Detection (Health Linkage)

The system acts as an early warning mechanism for health issues.

\* \*\*Trigger:\*\* If the entered amount differs from the animal's rolling average by \*\*±30% or more\*\*.

\* \*\*Visual Alert:\*\* An orange dot indicator appears on the row, and a warning badge shows on the animal card.

\* \*\*Warning Dialog:\*\* "\[Animal Name\]'s milk significantly different from usual. Average: \[X\]L, Today: \[Y\]L. Possible health issue?".

\* \*\*Resolution Options:\*\*

\* `Confirm Amount` (accepts the outlier).

\* `Recheck` (returns to edit).

\* `Add Health Note` (Opens a quick note field with a checkbox option to "Create health record for this animal", establishing a direct clinical link to the production drop).

---

## 45.5 Supported Workflow Scenarios

The Smart Batch Entry accommodates diverse farm management styles:

1. \*\*Small Herd (Complete Daily):\*\* Farm with 10 milking animals. Farmer views all 10 without scrolling, uses smart defaults to confirm all in 2-3 minutes. Total time: <5 minutes.

2. \*\*Large Herd (Selective Recording):\*\* Farm with 50 animals. Farmer applies "High Priority" filter, sees 8 animals (recent calvers), records only those 8 in 1-2 minutes. The remaining 42 are skipped.

3. \*\*Rotation System:\*\* Farmer records animals 1-10 on Monday, 11-20 on Tuesday, etc. Over time, the algorithm builds sufficient data to generate reliable curves without daily full-herd entry.

4. \*\*Time-Constrained (Estimates):\*\* Farmer switches all animals to "Estimate" mode and rapidly inputs visual approximations without weighing. Useful for maintaining trend tracking.

---

## 45.6 Database Schema: `individual\_milk\_records`

This table is strictly normalized and utilizes the dual-timestamp architecture.

| Field Name | Data Type | Constraint/Requirement | Description |

| :--- | :--- | :--- | :--- |

| `record\_id` | `UUID` | Primary Key | Firebase Auto-ID |

| `animal\_id` | `UUID` | Foreign Key | Link to the specific animal |

| `farmer\_id` | `UUID` | Foreign Key | Owner reference |

| `recording\_date` | `Date` | Required | Date the milk was produced |

| `session` | `Enum` | Required | `Morning`, `Evening`, `FullDay` |

| `morning\_amount\_liters`| `Decimal` | Nullable | Entered morning yield |

| `evening\_amount\_liters`| `Decimal` | Nullable | Entered evening yield |

| `daily\_total\_liters` | `Decimal` | Required | Final total (calculated or entered) |

| `recording\_method` | `Enum` | Required | `Exact` or `Estimated` |

| `lactation\_number` | `Integer` | Required | Current lactation (from Animal Master) |

| `days\_in\_milk` | `Integer` | Required | Calculated (recording\_date - last\_calving\_date) |

| `notes` | `Text` | Nullable | Optional text/health notes |

| `created\_at` | `Timestamp`| System | Record creation |

| `updated\_at` | `Timestamp`| System | Last modification |

| `firebase\_synced` | `Boolean` | System | Cloud sync status |

\*\*Indexes:\*\* `animal\_id`, `recording\_date`, `farmer\_id`, `lactation\_number`.

\*\*Unique Constraint:\*\* `animal\_id` + `recording\_date` (Ensures maximum of one record per animal per day).

---

## 45.7 Animal Profile Integration

When the feature is enabled, a dedicated "Milk Production" tab populates on the Individual Animal Profile (Screen 3).

### 45.7.1 Summary Metrics Cards

\* \*\*Current Production Card:\*\* Shows Today's milk, Yesterday's milk, 7-day average, and a trend indicator (↑/↓ with percentage).

\* \*\*Lactation Summary Card:\*\* Displays Current Lactation Number, current Days in Milk (DIM), Peak Milk (Yield + Day achieved), Current vs. Peak comparison (%), and Cumulative Lactation Total (Liters).

\* \*\*Recording Status Card:\*\* Assesses data quality by showing "Days recorded this month (X of Y)", "Recording frequency (%)", and a Consistency Rating (`High`, `Medium`, `Low`).

---

## 45.8 Hybrid Lactation Curve Generation

The system renders a visual Lactation Curve Graph mapping Days in Milk (X-Axis, 0-305+ days) against Milk Production (Y-Axis, Liters).

### 45.8.1 The Hybrid Algorithm

Because farmers are not strictly forced to record every day, the system uses a hybrid data model to generate the curve.

1. \*\*Primary Data:\*\* Exact data points from `individual\_milk\_records`. Plotted as dots.

2. \*\*Secondary Data:\*\* Farm-wide bi-monthly cooperative totals. Used to validate trends and establish bounds.

3. \*\*Gap Filling (Interpolation):\*\* Uses intelligent interpolation bridging recorded data points against standard expected bovine lactation curve shapes (Wood's model equivalents).

### 45.8.2 Confidence Zones

The graph visually indicates the reliability of the curve using confidence zones:

\* \*\*High Confidence (Days 0-60):\*\* Typically heavily recorded by farmers post-calving. Solid line.

\* \*\*Moderate Confidence (Days 61-180):\*\* Characterized by occasional/rotation recording. Dashed line interpolation.

\* \*\*Low Confidence (Days 181-305+):\*\* Relies heavily on bi-monthly aggregate inferences. Dotted line.

---

## 45.9 Data Reconciliation System

To ensure financial and biological data match, the system routinely cross-checks the sum of `individual\_milk\_records` against the anchor data in the `milk\_records` (Bi-Monthly) table.

\*\*Variance Triggers:\*\*

\* \*\*Match (±5% Variance):\*\* Green checkmark. "Individual tracking matches cooperative data" (High reliability).

\* \*\*Moderate Difference (5-15% Variance):\*\* Yellow warning. "Individual tracking differs... This is normal due to: Not all days recorded, Home milk consumption not tracked.".

\* \*\*Significant Difference (>15% Variance):\*\* Orange alert. "Significant difference detected. Individual: X L, Cooperative: Y L. Difference: Z L." Provides an "Add Note to Explain" button to document discrepancies.

---

## 45.10 Integration & Background Processes

### 45.10.1 Analytics & Reporting

Individual milk data heavily populates the \*\*Animal Productivity Report\*\*. It enables:

\* Peak production comparisons across the herd.

\* Persistency rate tracking.

\* Breeding performance overlay (analyzing production drops post-insemination).

### 45.10.2 Activity Log Generation

Saving a batch of records generates a single, clean timeline entry in the `activity\_log`:

\* \*\*Type:\*\* `individual\_milk\_recorded`

\* \*\*Description:\*\* "\[X\] animals milk recorded - \[Total\]L".

### 45.10.3 Storage Optimization

Because daily entry creates significant data volume (18,250 records/year for 50 animals), the local IndexedDB is heavily utilized.

\* \*\*Payload Size:\*\* \~200 bytes per record.

\* \*\*Annual Cost (50 Animals):\*\* \~3.65 MB per year. This falls well within the IndexedDB storage limits, ensuring the application remains lightweight despite high-frequency data ingestion. Background sync processes these records in low-priority batches to preserve battery and bandwidth.

## Prompt:

# 46. Milk Waste & Spoilage Tracking

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Entry & Financial Analytics Subsystem

\*\*Architectural Role:\*\* Ensures exact material reconciliation in the Sold-First Milk Allocation Method, providing accurate production accounting and quantifying financial losses.

---

## 46.1 System Overview & Architectural Purpose

Milk Waste & Spoilage Tracking is a critical operational feature introduced in V11.3 and fully normalized in V11.4. In traditional farm management tracking, farmers who experienced milk loss (due to contamination, spills, or medical reasons) often falsely inflated their "Home Consumption" figures to make their mathematical totals balance.

By providing an explicit, dedicated tracking mechanism for waste and spoilage, the system achieves the following objectives:

1. \*\*Data Integrity:\*\* Prevents the false reporting of home consumption to balance the math when milk is lost.

2. \*\*Economic Visibility:\*\* Calculates and displays "lost revenue" to help farmers understand the direct financial impact of poor storage or health issues.

3. \*\*Health Correlation:\*\* Captures milk discarded due to medical treatments (e.g., Mastitis, Antibiotic Withdrawal), providing structured data for AI health anomaly detection.

---

## 46.2 Database Schema Integration

Waste tracking is integrated directly into the `production\_records` table, which was separated from financial transactions in the V11.4 schema normalization.

### 46.2.1 Field Definitions

| Field Name | Data Type | Constraint | Description |

| :--- | :--- | :--- | :--- |

| `waste\_spoilage\_liters` | Decimal(10,2) | Optional, Default `0` | The exact volumetric quantity of milk discarded during the period. |

| `waste\_reason` | Enum | Nullable | Standardized categorization of the loss event. |

| `waste\_notes` | Text | Optional | Free-text field for additional context or clarification. |

### 46.2.2 Allowed Enum Values for `waste\_reason`

The system strictly enforces categorization using the following enum values:

\* `spill`: Accidental physical loss during milking or transport.

\* `mastitis`: Milk discarded due to active udder infection.

\* `withdrawal`: Milk safely discarded during an active medicine/antibiotic withdrawal period.

\* `quality`: Rejection at the dairy cooperative due to poor fat/SNF or contamination.

\* `storage`: Spoilage due to cooling failures or extended holding times.

\* `other`: Custom reason (prompts the use of the `waste\_notes` field).

---

## 46.3 User Interface & Data Entry Workflow

The Waste & Spoilage module is presented as an optional, expandable section within the Bi-Monthly Milk Recording Form (accessible across Manual, OCR, and SMS input methods).

### 46.3.1 Form Layout Specifications

\* \*\*Default State:\*\* The section is marked as `OPTIONAL` and defaults to `0`. If the value is > 0, the section automatically expands to reveal the categorization fields.

\* \*\*Input Field (`waste\_spoilage\_liters`):\*\* A numeric decimal input allowing precision up to 2 decimal places.

\* \*\*Helper Text:\*\* The UI provides explicit guidance below the input: \*"Include: Spilled, contaminated, or unsellable milk"\*.

\* \*\*Reason Dropdown (`waste\_reason`):\*\* A searchable select menu populating the enum values mapped to natural language labels (e.g., "Mastitis / Antibiotic Withdrawal", "Spill / Accident", "Quality Rejection at Dairy", "Storage Spoilage").

\* \*\*Notes Field (`waste\_notes`):\*\* A multi-line text area specifically for detailing the waste event.

### 46.3.2 Real-Time Calculation Display

As the user enters a waste volume, the "Calculated Total Production" (Read-Only) display box updates instantly.

\* The breakdown section explicitly lists the waste volume alongside its calculated percentage of the total.

\* \*\*Formula:\*\* `(waste\_spoilage\_liters / total\_production\_liters) \* 100%`.

---

## 46.4 Business Logic & Validations

The tracking system applies strict client-side and pre-save validation rules to ensure data quality and alert the farmer to operational crises.

### 46.4.1 The 10% Spoilage Threshold (Warning)

\* \*\*Logic:\*\* The system continuously evaluates the ratio of `waste\_spoilage\_liters` to the auto-calculated `total\_production\_liters`.

\* \*\*Trigger:\*\* If waste represents \*\*> 10%\*\* of the total production volume.

\* \*\*Behavior:\*\* The system triggers a Category B validation warning.

\* \*\*Message:\*\* \*"High Spoilage Detected: Your discarded milk exceeds 10% of total production. This indicates a potential operational or herd health crisis. Please verify this amount is correct."\*.

\* \*\*Action:\*\* The user must explicitly review and confirm the entry to bypass the warning and save the record.

### 46.4.2 Total Production Mathematical Model

The Waste parameter is a fundamental variable in the deterministic Sold-First allocation equation.

\* \*\*Equation:\*\* `Sold + Calf + Home + Waste = Total Production`.

\* This calculation ensures zero AI math hallucinations, as standard JavaScript handles the arithmetic deterministically.

---

## 46.5 Reporting & Analytics Integration

Waste and spoilage data is routed directly into the Financial and Production reporting engines to provide actionable business intelligence.

### 46.5.1 Lost Revenue Calculation

\* \*\*Metric:\*\* The system automatically quantifies the economic damage of the discarded milk.

\* \*\*Formula:\*\* `waste\_spoilage\_liters \* price\_per\_liter` (using the rate established in the current bi-monthly period).

\* \*\*Display:\*\* Shown prominently in financial dashboards as "Lost Revenue" to incentivize better management practices.

### 46.5.2 Production Reports

\* \*\*Dedicated Metric:\*\* Reports feature a separate \*\*"Waste This Month"\*\* metric.

\* \*\*Trend Tracking:\*\* Data visualizations (bar charts) track the trend of waste over time to identify seasonal spikes (e.g., higher storage spoilage in summer, higher mastitis rates in monsoon).

\* \*\*Chart Clarity:\*\* Chart legends explicitly separate "Sellable Milk" from "Discarded Milk" to ensure data transparency.

---

## 46.6 AI Integration & Cross-Module Correlation

The Gemini AI engine utilizes the structured `waste\_reason` data to generate proactive insights and anomaly detection warnings.

\* \*\*Pattern Recognition:\*\* If the AI detects recurring waste categorized as `mastitis` or `withdrawal`, it cross-references the `health\_records` table.

\* \*\*Proactive Alerts:\*\* If milk is discarded due to withdrawal but no recent health record exists, the AI may prompt: \*"You recorded milk loss due to medication withdrawal, but no recent treatments are logged. Do you need to update a health record?"\*.

\* \*\*Financial Impact Summaries:\*\* AI-generated financial narratives will highlight the lost revenue: \*"Your farm lost ₹3,400 to milk spoilage this month. Consider investing in improved cooling equipment or reviewing your mastitis prevention protocols."\*.

## Prompt:

# 47. Enhanced Input Methods (OCR & SMS Parsing)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Advanced Data Ingestion & Processing Pipeline

\*\*Architectural Role:\*\* Reduces data entry friction by automating the extraction of structured data from physical cooperative receipts and digital SMS messages, directly feeding the Milk Allocation System.

\*\*Dependencies:\*\* Gemini Vision API, Device Camera API, Client-Side Compression Engine, Web Regex Parser, Firebase Storage.

---

## 47.1 System Overview & Architectural Purpose

The Enhanced Input Methods module provides alternatives to manual data entry for the bi-monthly milk recording process. By leveraging AI-powered Optical Character Recognition (OCR) and local deterministic text parsing (Regex), the system allows farmers to digitize their cooperative payment slips in seconds.

This system acts as a critical enabler for the "Sold-First" allocation method, ensuring that the primary anchor data (Milk Sold Volume and Revenue) is captured accurately directly from the source of truth (the cooperative), rather than relying on farmer memory or manual calculation.

### 47.1.1 Method Selection Architecture

At the top of the data entry form, a segmented control or set of three distinct, equal-width buttons allows the user to choose their input method:

1. \*\*Camera OCR (Scan Receipt)\*\*

2. \*\*Text Parser (Paste SMS)\*\*

3. \*\*Manual Entry\*\* (Fallback/Default)

The application features a "Smart Default" memory system, saving the user's last utilized method to `user\_preferences.milk\_entry\_default\_method` and automatically proposing it during their next session, while keeping all other options accessible.

---

## 47.2 Method A: Camera Scan & OCR Pipeline

This method utilizes the device camera to capture a physical receipt, applies aggressive client-side optimization, and leverages the Gemini Vision API to extract structured financial and production data.

### 47.2.1 Camera Interface & Acquisition

\* \*\*Activation:\*\* The user taps the "Scan Receipt" button. The system requests camera permissions (with a graceful fallback to manual entry if denied).

\* \*\*UI Overlay:\*\* A full-screen live camera preview opens. It features a semi-transparent rectangle acting as a viewfinder guideline for optimal receipt placement.

\* \*\*Instructions:\*\* On-screen text prompts the user to "Position receipt within frame" and "Ensure text is clear and well-lit".

\* \*\*Controls:\*\* Includes a large primary capture button, a flash toggle (hardware dependent), and a cancel action to return to the form.

\* \*\*Preview:\*\* After capture, a preview screen allows the user to verify legibility and choose to either "Use This Image" or "Retake Photo".

### 47.2.2 Client-Side Image Compression Engine

To ensure functionality in rural areas with restricted 2G/3G bandwidth, raw camera images (typically 3-5 MB) undergo a strict multi-step compression pipeline \*before\* any network transmission.

\* \*\*Resizing:\*\* The image is proportionally downscaled to a maximum dimension of 1024 pixels (e.g., 1024x768).

\* \*\*Format & Quality:\*\* The image is converted to a JPEG format at 70% quality.

\* \*\*OCR-Specific Optimization:\*\* The image is converted to grayscale, contrast is enhanced, and it is cropped to the identified receipt area.

\* \*\*Target Output:\*\* The final payload size is reduced to approximately 80KB to 250KB (a 95% reduction from the original).

### 47.2.3 Network-Aware Upload Routing

The system checks the device's network capability via the Network Information API and adapts its upload strategy:

\* \*\*WiFi / 4G:\*\* Uploads the compressed image immediately to the API with a 30-second timeout.

\* \*\*3G:\*\* Displays a warning ("Slow connection detected. Analysis may take 15-30 seconds") and offers the user the choice to upload immediately or save offline for later analysis.

\* \*\*2G / Offline:\*\* Automatically saves the compressed image locally to IndexedDB, queues it for background upload, and notifies the user that analysis will complete when connectivity is restored.

### 47.2.4 Gemini Vision Data Extraction

\* \*\*Processing:\*\* The compressed image is sent to the Gemini Vision API (`gemini-pro-vision` model).

\* \*\*Prompting:\*\* The AI is instructed via a strict system prompt to act as a data extractor, targeting specific keys (Period Dates, Milk Volume, Rate, Total Amount, Fat Percentage, SNF) from Gujarati/Hindi/English receipt layouts.

\* \*\*Output:\*\* The API returns a structured JSON payload mapping the extracted text to form fields, accompanied by field-level confidence scores.

---

## 47.3 Method B: SMS & Message Parsing Engine

A zero-cost, completely offline alternative for farmers who receive their cooperative payment details via SMS.

### 47.3.1 Activation & UI Dialog

\* \*\*Workflow:\*\* The user copies the SMS from their device's native messaging app, returns to Dairy Sathi, and taps "Paste Message".

\* \*\*Dialog Overlay:\*\* A modal appears with a large, scrollable text area. It includes visual instructions (numbered steps with icons) guiding the user to paste the text.

\* \*\*Auto-Paste:\*\* The system detects clipboard contents and auto-pastes if appropriate permissions are granted.

### 47.3.2 Regex-Based Parsing Logic

Unlike the OCR method, SMS parsing relies entirely on deterministic Regular Expressions (Regex) executed client-side.

\* \*\*Zero AI Cost & Offline:\*\* Operates instantly (under 1 second) and without any network requests or API usage.

\* \*\*Format Libraries:\*\* The system iterates through a dictionary of known cooperative SMS templates until a match is found. Supported structures include:

\* \*Hyphen-Separated:\* Looks for patterns associating dates to keywords (e.g., extracting "30-11-25" from a "Dt-" prefix, or quantity from an "EQty-" prefix).

\* \*Space-Separated:\* Looks for natural language keywords (e.g., "Quantity:", "Rate:").

\* \*\*Year Ambiguity Resolution:\*\* If an SMS contains days and months but omits the year, the system assumes the current year if the date falls within 45 days of the current system date; otherwise, it assumes the previous year.

### 47.3.3 Original Text Preservation

\* \*\*Audit Trail:\*\* The exact raw string pasted by the user is preserved in the database field `sms\_text\_imported`.

\* \*\*UI Display:\*\* In the record's detail view, an expandable section allows the farmer to view the original SMS text. This is critical for resolving potential disputes with the cooperative or auditing parser errors.

---

## 47.4 Unified Confidence Scoring & UI Feedback

Regardless of whether data is imported via Camera OCR or SMS Parser, the extracted data populates the form alongside a standardized visual confidence system.

### 47.4.1 Confidence Tiering

1. \*\*High Confidence (95%+ Accuracy Probability):\*\*

\* Visual: Green background tint, green left border.

\* Badge: "Verified" with a checkmark.

\* Behavior: Auto-proceed enabled, user quick-review suggested.

2. \*\*Medium Confidence (80-95% Accuracy Probability):\*\*

\* Visual: Yellow/Amber background tint.

\* Badge: "Please verify" with a warning triangle.

\* Behavior: Fields explicitly highlighted for user review.

3. \*\*Low Confidence (<80% Accuracy Probability / Missing Data):\*\*

\* Visual: Red/Orange background tint.

\* Badge: "Review carefully" with a red flag.

\* Behavior: Mandatory review. The system blocks the final save action until the user explicitly taps and acknowledges the flagged field.

### 47.4.2 Partial Import & Unrecognized Formats

\* If the parser or OCR fails entirely, a dialog informs the user ("Could not read receipt clearly" or "Message format not recognized") and provides options to retry or switch to manual entry.

\* If partial extraction occurs, the successfully extracted fields populate with green badges, while missing fields are left blank and highlighted with a prompt to "Please enter manually."

---

## 47.5 Automated Cross-Validation Logic

To guarantee data integrity before the imported data is committed to the database, the system runs five background cross-validation checks:

1. \*\*Mathematical Consistency:\*\* Validates that the extracted `Milk Sold Quantity` multiplied by the `Price per Liter` equals the `Total Amount` (allowing a standard 5% tolerance for cooperative rounding practices).

2. \*\*Period Length:\*\* Checks the extracted start and end dates. If the duration deviates from the standard 15-day bi-monthly cooperative cycle, a soft warning is displayed.

3. \*\*Date Range Validity:\*\* Ensures extracted dates are not in the future and do not overlap with existing production records using the `server\_normalized\_at` comparative logic.

4. \*\*Anomaly Detection:\*\* Flags extracted volumes or prices that fall drastically outside the farm's historical averages (e.g., detecting a missing decimal point where 38.0L is read as 380L).

---

## 47.6 Database Schema & Normalization Integration

The V11.4 architecture normalizes milk production (biological reality) from financial tracking (sales). The enhanced input methods integrate seamlessly into this structure.

### 47.6.1 Data Persistence

When the imported form is saved, an atomic batch write occurs:

\* \*\*Table `production\_records`:\*\* Stores the physical milk volume and period dates.

\* \*\*Table `financial\_transactions`:\*\* Auto-generates an income record storing the price and total amount, linked via `linked\_production\_id`.

### 47.6.2 Audit Metadata Fields

To track the performance and usage of the input methods, the following metadata is appended to the records:

\* `entry\_method`: String indicating the UI path used ("Camera OCR", "SMS Import", or "Manual").

\* `data\_source`: String indicating the data origin ("Receipt Scan", "SMS Parse", or "User Typed").

\* `receipt\_photo\_url`: Stores the Firebase Storage reference to the compressed receipt image (if OCR was used).

\* `sms\_text\_imported`: Stores the raw text block (if SMS was used).

\* `device\_last\_modified`: Captures the ID of the device that performed the scan or import.

## Prompt:

# 48. Lactation Curve Analysis

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Advanced Analytics & Visual Dashboard Module

\*\*Architectural Role:\*\* Algorithmic visualization engine that synthesizes raw individual and farm-level milk data into biological productivity curves to drive culling, breeding, and health decisions.

\*\*Dependencies:\*\* Individual Milk Tracking System, Bi-Monthly Milk Recording System, Animal Master System, AI Integration System (Gemini), IndexedDB Cache.

---

## 48.1 System Overview & Objectives

The Lactation Curve Analysis module is a sophisticated biological and financial tracking tool. It visualizes an animal's milk production over the course of a single lactation cycle, plotting Days in Milk (DIM) against daily yield. Because farmers in rural settings may not record every animal's production every single day, this system employs a \*\*Hybrid Lactation Curve Generation Algorithm\*\* that seamlessly bridges high-fidelity daily data with interpolated baselines derived from farm-wide cooperative sales.

### 48.1.1 Core Objectives

1. \*\*Productivity Benchmarking:\*\* Identify an animal's exact peak production date and yield to benchmark genetic potential.

2. \*\*Persistency Calculation:\*\* Measure how effectively an animal maintains milk yield after peak production.

3. \*\*Breeding Optimization:\*\* Utilize the curve's trajectory to calculate the optimal breeding window (typically before production naturally drops too low).

4. \*\*Health Anomaly Detection:\*\* Provide a visual baseline so sudden drops in production can be instantly correlated with health events (e.g., mastitis).

---

## 48.2 The Hybrid Curve Generation Algorithm

To accommodate varying levels of data entry compliance, the system does not fail if daily records are missing. Instead, it aggregates multiple data sources to mathematically project the curve.

### 48.2.1 Data Sources

1. \*\*Primary Data (Individual Daily Records):\*\* The most accurate data source. Consists of actual measured or visually estimated daily production records logged by the farmer for the specific animal.

2. \*\*Secondary Data (Bi-Monthly Cooperative Totals):\*\* A continuous, highly reliable data stream used for grounding and validation. It provides the farm's total milk volume sold every 15 days.

3. \*\*Intelligent Interpolation (Wood's Model Equivalent):\*\* For days without individual records, the system applies biological standard expected bovine lactation curve shapes to connect known data points naturally rather than using linear, unrealistic straight lines.

---

## 48.3 Data Quality & Confidence Scenarios

The system dynamically assesses the density of data provided by the farmer and renders the curve using visual confidence indicators, preventing farmers from making critical decisions on hallucinated data. A Data Quality Banner sits at the top of the graph explaining the curve's reliability.

### 48.3.1 Scenario A: High Recording Frequency (>60% Days Recorded)

\* \*\*Logic:\*\* The system plots all recorded data points, connects them with a smooth curve, identifies the exact peak production, and uses minimal interpolation for small gaps.

\* \*\*Visual Representation:\*\* Solid blue line. Data points are clearly visible.

\* \*\*Banner:\*\* "Based on \[X\] days of individual tracking. High confidence curve.".

### 48.3.2 Scenario B: Moderate Recording Frequency (30% - 60% Days Recorded)

\* \*\*Logic:\*\* The system uses bi-monthly averages to fill larger gaps, applying standard lactation models for smoothing between the known individual data points.

\* \*\*Visual Representation:\*\* Dashed blue line with dots. Moderate uncertainty zones are marked.

\* \*\*Banner:\*\* "Based on \[X\] days of individual tracking plus bi-monthly totals. Moderate confidence curve.".

### 48.3.3 Scenario C: Low Recording Frequency (<30% Days Recorded)

\* \*\*Logic:\*\* The system plots the sparse data points but relies heavily on the bi-monthly cooperative averages to anchor the total volume. Wide interpolation is applied.

\* \*\*Visual Representation:\*\* Dotted gray line indicating heavy interpolation. A light blue shaded area indicates a wide uncertainty range showing possible biological variation.

\* \*\*Banner:\*\* "Based on limited tracking. Record more days for better accuracy.".

### 48.3.4 Scenario D: No Individual Records (Bi-Monthly Only)

\* \*\*Logic:\*\* The system utilizes only the bi-monthly cooperative data (two points per month), divides it by the number of active milking animals, and applies a standard lactation curve model, estimating the peak at typical 40-60 days in milk.

\* \*\*Visual Representation:\*\* Entirely dotted line. Represents a generalized herd-average trend rather than individual performance.

---

## 48.4 User Interface & Interactive Graph Specifications

The Lactation Curve is accessed via the "View Lactation Curve" button within the Milk Production section of the Individual Animal Profile.

### 48.4.1 Graph Axes & Scaling

\* \*\*X-Axis (Time):\*\* Maps "Days in Milk (DIM)" starting from 0 (Calving Date) up to 305+ days.

\* \*\*Y-Axis (Volume):\*\* Maps Milk Production in Liters per day. Dynamically scales based on the animal's maximum historical yield.

### 48.4.2 Interactive Graph Features

\* \*\*Pinch-to-Zoom & Pan:\*\* Farmers can zoom into specific weeks (e.g., the peak phase) for granular analysis.

\* \*\*Tooltip on Tap:\*\* Tapping any data point (dot) reveals a tooltip showing the exact Date, DIM, and Liters produced.

\* \*\*Current Position Marker:\*\* A distinct vertical line indicates "Today" on the DIM timeline.

\* \*\*Peak Production Marker:\*\* A specialized star or highlighted node explicitly marks the highest recorded yield and the DIM it was achieved.

### 48.4.3 Advanced Overlays (Toggleable)

Users can toggle additional contextual layers over the primary curve:

\* \*\*Previous Lactation Overlay:\*\* Superimposes the animal's previous lactation curve (in a muted, secondary color) for direct YoY performance comparison.

\* \*\*Breed Standard Overlay:\*\* Superimposes the ideal/standard curve for the animal's breed (e.g., Ideal Gir Cow Curve) to benchmark genetic fulfillment.

\* \*\*Health Event Markers:\*\* Displays small medical cross (🏥) or pill (💊) icons directly on the X-axis for days when treatments or dewormings occurred, allowing visual correlation of production drops to illness.

---

## 48.5 Integration with Business Logic & AI

The output of the Lactation Curve Analysis drives deeper insights across the platform.

### 48.5.1 AI Profitability & Culling Assessment

The Gemini AI analyzes the area under the curve (total lactation yield) and the persistency metric.

\* \*\*High/Low Producer Ranking:\*\* Animals are ranked based on their curve performance. Bottom 10% producers are automatically flagged by AI as potential culling candidates or health investigations.

\* \*\*Genetic Value:\*\* Top performers' curves are highlighted, generating AI recommendations to retain their specific offspring for herd expansion.

### 48.5.2 Breeding Sync

The curve informs optimal breeding timelines. The AI generates recommendations such as, "Ganga is at 85 DIM and past peak production. Initiating breeding now ensures she does not suffer extended, low-yield late lactation.".

---

## 48.6 Performance & Caching Architecture

Because mathematical interpolation and rendering complex SVG/Canvas charts are computationally heavy for low-end rural devices, strict performance limits apply.

\* \*\*Background Calculation:\*\* All curve generation math (Wood's model interpolation, averaging) executes in a Web Worker background thread to prevent UI freezing.

\* \*\*IndexedDB Caching:\*\* Once a curve array is generated for an animal, the result payload is cached in the `animal\_analysis\_cache` table.

\* \*\*Invalidation:\*\* The cache remains valid until a new `individual\_milk\_records` entry is saved for that specific animal, triggering an immediate background recalculation.

\* \*\*Progressive Rendering:\*\* The UI instantly loads the cached curve while silently fetching any delta updates in the background, ensuring a zero-latency experience for the farmer.

## Prompt:

# 49. Financial Transaction System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Financial Management & Analytics Engine

\*\*Architectural Role:\*\* Centralized ledger for all farm economics, bridging operational activities (milk production, health, breeding) with deterministic accounting and AI-driven financial intelligence.

\*\*Dependencies:\*\* Animal Master System, Milk Recording System (V11.4 Normalized), Health & Breeding Modules, AI Integration System, Offline Sync Engine.

---

## 49.1 System Overview & Architectural Purpose

The Financial Transaction System is a comprehensive, offline-first accounting module designed specifically for the economic realities of rural dairy farming. Moving beyond simple income/expense tracking, it features a deeply nested, dairy-specific hierarchical categorization structure encompassing over 100 categories.

The system operates on a dual-input philosophy: it seamlessly accepts manual entries while functioning as an automated sink for other operational modules (e.g., automatically generating expenses from veterinary records or income from milk sales). With the introduction of V11.3 and V11.4, the system boasts stringent separation of deterministic math from AI interpretation, explicit data anonymization for privacy, and normalized linkage to production records.

---

## 49.2 Database Schema: `financial\_transactions`

The schema is heavily optimized for offline-first querying, robust referential integrity, and synchronization across devices.

### 49.2.1 Table Definition

| Field Name | Data Type | Constraints/Indexes | Description |

| :--- | :--- | :--- | :--- |

| `transaction\_id` | `UUID` | Primary Key | Firebase Auto-ID unique identifier. |

| `farmer\_id` | `UUID` | Foreign Key, Index | Owner reference for strict multi-tenant data isolation. |

| `transaction\_type` | `Enum` | Required, Index | `Income`, `Expense`, `Debt`, `Loan`. |

| `category` | `String` | Required, Index | Main hierarchical classification (e.g., "Animal Nutrition & Feed"). |

| `subcategory` | `String` | Optional | Nested classification (e.g., "Concentrate Feed"). |

| `sub\_sub\_category` | `String` | Optional | Deepest classification level (e.g., "Cotton Seed Cake"). |

| `full\_category\_path` | `String` | Required | Denormalized display path (e.g., "Feed & Fodder > Green Fodder > Maize"). |

| `amount` | `Decimal` | Required, Index | Transaction value in ₹. Must be positive. |

| `transaction\_date` | `Date` | Required, Index | Date the transaction occurred. |

| `payment\_method` | `Enum` | Optional | `Cash`, `Bank Transfer`, `Cheque`, `Digital Payment` (UPI/Paytm), `Credit`, `Other`. |

| `payment\_status` | `Enum` | Required | `Completed`, `Pending`, `Partially Received`/`Paid`. |

| `description` | `String` | Optional | Contextual text, max 200 chars. |

| `animal\_id` | `UUID` | FK, Optional | Link to specific animal for profitability tracking. |

| `linked\_record\_id` | `UUID` | FK, Optional | ID of source record if auto-generated. |

| `linked\_record\_type` | `String` | Optional | Context of source (e.g., "vaccination\_record", "ai\_record"). |

| `linked\_production\_id` | `UUID` | FK, Optional | V11.4: Link to `production\_records` table. |

| `quantity\_liters` | `Decimal` | Optional | V11.4: Volume tracking for milk sales. |

| `price\_per\_liter` | `Decimal` | Optional | V11.4: Rate tracking for milk sales. |

| `receipt\_url` | `String` | Optional | Firebase Storage URL for uploaded bills/receipts. |

| `vendor\_name` | `String` | Optional | Supplier/Buyer name (e.g., "Amul Feed Store"). |

| `is\_auto\_created` | `Boolean` | Default: `false` | True if generated by another module. |

| `is\_anonymized` | `Boolean` | Default: `false` | Indicates if data is cleared for AI processing. |

| `user\_recorded\_at` | `Timestamp` | System | Local device time for UI rendering. |

| `server\_normalized\_at` | `Timestamp` | System | UTC normalized time for chronological validation. |

| `firebase\_synced` | `Boolean` | System | Cloud synchronization status. |

| `device\_last\_modified` | `String` | System | Device tracking for LWW conflict resolution. |

### 49.2.2 Indexing Strategy

To ensure `<200ms` rendering of financial dashboards, compound indexes are strictly maintained in IndexedDB:

1. `farmer\_id + transaction\_type + transaction\_date DESC` (Core list sorting).

2. `farmer\_id + category + transaction\_date DESC` (Category breakdowns).

3. `linked\_animal\_id + transaction\_type` (Per-animal profitability calculations).

---

## 49.3 Data Entry Interfaces & Workflows

Leveraging the V11.2 Optional Fields Strategy, the system provides varying levels of friction depending on the farmer's immediate operational context.

### 49.3.1 Quick Entry Mode (4 Fields)

Designed for immediate capture while working in the field or at the market.

\* \*\*Transaction Type:\*\* Toggle tabs (Income / Expense).

\* \*\*Category:\*\* Searchable nested dropdown.

\* \*\*Amount:\*\* Large numeric keypad input with inline `₹` symbol.

\* \*\*Transaction Date:\*\* Defaults to Today.

\* \*Smart Defaults:\* `payment\_method` defaults to "Not Specified", `payment\_status` to "Completed", and `description` is auto-generated (e.g., "FMD Vaccination - Nov 15, 2024").

### 49.3.2 Detailed Entry Mode (Comprehensive)

Reveals advanced tracking parameters for meticulous record-keeping.

\* \*\*Payment Details:\*\* Exact Payment Method and Status (Completed vs. Pending).

\* \*\*Animal Linkage:\*\* Dropdown to attach the cost/revenue to a specific tag (e.g., "Veterinary expense for Ganga GJ-101").

\* \*\*Vendor Details:\*\* Supplier tracking to enable vendor-wise expense analysis (e.g., "Dr. Patel Clinic").

\* \*\*Documentation:\*\* Camera upload for physical receipt/invoice storage, automatically compressed to 500KB.

\* \*\*Notes:\*\* Free text area for custom context.

---

## 49.4 Transaction Categories Structure

The system ships with over 100 localized, pre-configured categories specific to Indian dairy operations, minimizing manual text entry and enabling robust AI benchmarking.

### 49.4.1 Expense Hierarchy (12 Main Categories)

1. \*\*Animal Nutrition & Feed:\*\* Concentrate Feed (pellets, oil cakes), Green Fodder (maize, napier), Dry Fodder (wheat/rice straw), Mineral Supplements, Silage.

2. \*\*Animal Health:\*\* Vet Consultations, Vaccinations, Deworming, Treatments, Antibiotics, Lab Tests, Emergencies.

3. \*\*Breeding & Reproduction:\*\* AI Service, PD Tests, Bull Semen, Breeding Stock, Calving Assistance.

4. \*\*Animal Acquisition:\*\* Cow/Buffalo/Heifer/Bull/Calf Purchase, Transport.

5. \*\*Facilities & Equipment:\*\* Shelter Construction, Milking Equipment, Cooling Tanks, Water/Electricity Utilities.

6. \*\*Labor & Services:\*\* Worker Wages, Milking Staff, Consultant Fees.

7. \*\*Administrative & Misc:\*\* Record Books, Bank Charges, Loan Interest, Marketing, Insurance, Permits.

### 49.4.2 Income Hierarchy (7 Main Categories)

1. \*\*Milk Sales:\*\* Dairy cooperative payments (directly linked to milk production records).

2. \*\*Livestock Sales:\*\* Adult animals sold.

3. \*\*Calf Sales:\*\* Separated from adult sales for herd tracking.

4. \*\*Byproducts:\*\* Manure/Dung Sale, Whey.

5. \*\*Value-Added Dairy:\*\* Ghee, Butter, Paneer.

6. \*\*Subsidies/Grants:\*\* Government schemes, Insurance payouts.

7. \*\*Other Agricultural Income:\*\* Mixed farm revenue.

### 49.4.3 Debt & Loan Hierarchy (5 Categories)

1. \*\*Loan Taken:\*\* Bank Loans (KCC, Dairy, Equipment), Cooperative Society, Microfinance.

2. \*\*Loan Repayment:\*\* Principal, Interest, EMI.

3. \*\*Money Lent to Others\*\*.

4. \*\*Money Received Back\*\*.

5. \*\*Outstanding Payments:\*\* Milk Payment Pending, Animal Sale Pending, Advances.

### 49.4.4 Category Selection Interface

\* \*\*UI Mechanism:\*\* Hierarchical collapsible tree view.

\* \*\*Search:\*\* Real-time fuzzy text matching (e.g., typing "seed" surfaces "Cotton Seed Cake").

\* \*\*Customization:\*\* "New Category" / "Other - Specify" option to handle edge cases.

---

## 49.5 Automated Transaction Generation & Normalization

To enforce double-entry logic without increasing the farmer's burden, operational activities automatically spin off financial records.

### 49.5.1 Auto-Generation Triggers

\* \*\*Milk Recording (V11.4 Schema):\*\* Saving a `production\_record` with a `price\_per\_liter` value automatically generates a `financial\_transaction` (Income > Milk Sales). It calculates `Quantity \* Price`, links via `linked\_production\_id`, and utilizes an atomic batch write to ensure database consistency.

\* \*\*Health & Breeding:\*\* Submitting a Vaccination, Deworming, AI, Calving, or Treatment record with the optional `cost` field populated creates an auto-linked Expense transaction.

\* \*\*Animal Status Changes:\*\* Changing an animal to "Sold" creates an Income transaction. Registering a "Purchased" animal creates an Expense transaction.

### 49.5.2 Editing & Protection Rules

\* \*\*UI Flag:\*\* Generated transactions wear a permanent `AUTO-GENERATED` green badge.

\* \*\*Field Locks:\*\* The `Amount`, `Date`, and `Category` fields on an auto-generated financial record are \*\*LOCKED\*\*. They can only be modified by editing the parent operational record (e.g., editing the AI record to change the AI fee).

\* \*\*Deletion Safety:\*\* Directly deleting an auto-generated transaction is blocked. The user is prompted to delete or decouple the source record first.

---

## 49.6 Payment Status & Cash Flow Management

The system differentiates between Accrual (expected) and Cash (realized) accounting via the `payment\_status` flag.

\* \*\*Completed:\*\* Money has physically changed hands. Immediately impacts the Cash Flow dashboard.

\* \*\*Pending / Partially Paid:\*\* Revenue expected (e.g., cooperative milk payment due next week) or bills owed (feed supplier tab). These feed into the "Outstanding Payments" and "Aging Analysis" reports.

---

## 49.7 AI Integration, Anonymization & Security (V11.3)

The integration of the Gemini AI for financial insights involves stringent safeguards against data leakage and arithmetic hallucination.

### 49.7.1 Financial Data Anonymization Pipeline

Before any financial query is routed to the LLM, the data undergoes an explicit sanitization process.

\* \*\*Consent:\*\* First-time use triggers a mandatory, non-dismissible "Financial Data & Privacy" consent modal outlining the anonymization process.

\* \*\*Data Stripping:\*\* The system systematically redacts PII. Vendor names ("Dr. Patel") become `\[VENDOR\_001\]`, exact dates become `Month 11`, and animal links ("Ganga") become `\[ANIMAL\_A\]`.

\* \*\*Transparency:\*\* Users can view the exact stripped JSON payload sent to the AI via `Settings > Privacy > View What AI Sees`.

### 49.7.2 Deterministic Calculation Boundary

Large Language Models cannot reliably perform arithmetic. The architecture enforces a strict separation of concerns.

\* \*\*Client JavaScript (Deterministic):\*\* Performs 100% of arithmetic (Profit/Loss, Cost per liter, Profit margins, standard deviations, moving averages).

\* \*\*Gemini AI (Interpretive):\*\* Receives the pre-calculated metrics and provides contextual narratives, identifies anomalies (e.g., "Month 3: 40% spike in Health category"), and benchmarks against industry standards.

---

## 49.8 Conflict Resolution & Data Integrity

\* \*\*Offline Handling:\*\* Transactions saved offline are pushed to the IndexedDB `Sync\_Queue`.

\* \*\*Validation Rules (Category E - Duplicate Prevention):\*\* The system scans for fuzzy duplicates. If a transaction has the same `category`, `amount`, and `server\_normalized\_at` date as an existing record, a "Near-Duplicate Warning" intercepts the save operation, requiring the user to explicitly confirm if it is a double entry.

\* \*\*LWW Conflict Resolution:\*\* If financial transaction amounts are edited concurrently across multiple devices (e.g., phone sets ₹5000, tablet sets ₹5500 offline), the `amount` field is flagged as a \*\*Critical Field\*\*. It bypasses automated Last-Write-Wins and is routed to the Manual Review Queue, requiring the farmer to pick the correct value within 7 days.

---

## 49.9 User Interface & List Views (Screen 16, 17, 18)

Financial data is presented across three dedicated, highly filterable list views.

### 49.9.1 All Transactions List (Screen 16)

\* \*\*Route:\*\* `/finance/all-transactions`

\* \*\*Layout:\*\* Chronological feed mixing Income (Green accents/borders) and Expense (Red accents/borders).

\* \*\*Dynamic Header:\*\* Displays period specific "Total Income", "Total Expense", and color-coded "Net Profit/Loss".

\* \*\*Cards:\*\* Display Category Icon, Amount, Date, Payment Status Badge, and linked animal thumbnail.

### 49.9.2 Income & Expense specific Views (Screens 17 & 18)

\* \*\*Income List:\*\* Features pie charts breaking down Milk Sales vs. Livestock Sales vs. Subsidies.

\* \*\*Expense List:\*\* Highlights major cost centers (Feed vs. Health vs. Labor) and tracks cost per animal metrics.

\* \*\*Filtering & Sorting:\*\* Robust panel allowing combination filters: Category hierarchy + Date Range + Amount Range + Animal Link + Payment Status + Source Type (Manual vs. Auto-Generated). Sortable by Highest/Lowest Amount or Date.

## Prompt:

# 50. Financial Categories Hierarchy (100+)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Architecture & Business Logic

\*\*Architectural Role:\*\* Standardized classification taxonomy for all financial transactions, enabling granular profit/loss analysis, AI-driven financial intelligence, and deterministic accounting.

\*\*Dependencies:\*\* Financial Transaction System, Milk Recording System, Animal Master System, Health & Breeding Modules.

---

## 50.1 Architectural Overview & Data Model

The Financial Categories Hierarchy is a robust, dairy-specific taxonomy comprising over 100 predefined classifications. This strict hierarchical structure eliminates the data fragmentation typically caused by free-text entry, ensuring that farm expenditures and revenues are standardized for accurate reporting and AI-driven benchmarking.

### 50.1.1 Database Representation

In the `financial\_transactions` table, the hierarchy is stored using a denormalized approach to optimize read performance for the Financial Dashboard and filtering queries.

\* \*\*`transaction\_type`\*\*: (Enum) The root level determining the applicable tree (`Income`, `Expense`, `Debt`, `Loan`).

\* \*\*`category`\*\*: (String) The primary parent category (e.g., "Feed & Fodder").

\* \*\*`subcategory`\*\*: (String, Optional) The secondary child level (e.g., "Green Fodder").

\* \*\*`sub\_sub\_category`\*\*: (String, Optional) The tertiary leaf level (e.g., "Maize").

\* \*\*`full\_category\_path`\*\*: (String) The complete compiled path used for UI display and fuzzy search (e.g., "Feed & Fodder > Green Fodder > Maize").

---

## 50.2 Income Categories Taxonomy (7 Main, \~30 Sub-categories)

Income categories capture all revenue streams flowing into the farm, moving beyond simple milk checks to capture the holistic economic value of the operation.

### 1. Milk Sales (Primary Revenue)

Auto-generated predominantly from the Milk Recording module.

\* \*\*Dairy Cooperative Sale:\*\* Cow Milk, Buffalo Milk, Mixed Milk.

\* \*\*Direct Customer Sale\*\*.

\* \*\*Hotel/Restaurant Sale\*\*.

\* \*\*Sweet Shop Sale\*\*.

\* \*\*Milk Product Sale (Value-Added):\*\* Ghee (Clarified Butter), Curd/Yogurt, Paneer (Cottage Cheese), Buttermilk, Other Dairy Products.

### 2. Animal Sales (Livestock Liquidation)

Auto-generated when an animal's status is changed to "Sold".

\* Cow Sale, Buffalo Sale, Bull Sale, Heifer Sale.

\* Male Calf Sale, Female Calf Sale.

\* Culled/Old Animal Sale, Pregnant Animal Sale.

### 3. Manure & By-products

\* Fresh Manure Sale, Composted Manure Sale, Vermicompost Sale.

\* Biogas Production, Urine Sale (Organic Farming).

### 4. Fodder Sales

Revenue from selling excess farm-grown feed.

\* Green Fodder Sale, Dry Fodder Sale, Hay Bales Sale, Silage Sale.

### 5. Subsidies & Government Schemes

\* Breeding Subsidy, Insurance Claim Payout, Equipment Subsidy.

\* Loan Subsidy/Interest Subsidy, Training/Skill Development Grant, Other Government Benefit.

### 6. Competitions & Prizes

\* Cattle Show Prize, Milk Quality Award, Farm Competition Prize, Recognition/Certificate.

### 7. Other Income

\* Animal Rental (e.g., Bull for Breeding service).

\* Farm Visit/Tourism, Consultation Fee, Equipment Rental, Land Rental, Miscellaneous Income.

---

## 50.3 Expense Categories Taxonomy (12 Main, \~85 Sub-categories)

Expense categories provide highly granular cost-center tracking to calculate precise Return on Investment (ROI) and identify specific areas for cost reduction.

### 1. Animal Acquisition

Capital expenditures for expanding the herd.

\* Cow Purchase, Buffalo Purchase, Heifer Purchase, Bull Purchase, Calf Purchase, Animal Transportation Cost.

### 2. Feed & Fodder (Largest Cost Center)

\* \*\*Green Fodder:\*\* Maize (Corn), Sorghum (Jowar), Berseem (Lucerne), Napier Grass, Other Green Fodder.

\* \*\*Dry Fodder:\*\* Wheat Straw, Rice Straw, Groundnut Hay, Sorghum Stalks, Other Dry Fodder.

\* \*\*Concentrate Feed:\*\* Cattle Feed Pellets, Cotton Seed Cake, Groundnut Cake, Soybean Meal, Maize (Grain), Wheat Bran, Rice Bran, Mineral Mixture.

\* \*\*Silage\*\*.

\* \*\*Feed Supplements:\*\* Calcium Supplements, Vitamins, Growth Promoters.

### 3. Veterinary & Health

Highly integrated with automated triggers from Health/Treatment modules.

\* \*\*Direct Items:\*\* Vaccination, Deworming, Pregnancy Detection, Doctor Visit Fee, Surgery/Operation, Emergency Treatment, Dehorning, Castration.

\* \*\*Treatment & Medicine:\*\* Antibiotics, Pain Relievers, Fever Medicine, Mastitis Treatment, Digestive Medicine, Wound Care, Other Medicine.

\* \*\*Artificial Insemination:\*\* AI Service Fee, Semen Cost.

### 4. Labor & Wages

\* \*\*Permanent Staff Salary:\*\* Cattle Caretaker, Milking Staff, Cleaning Staff.

\* \*\*Direct Items:\*\* Temporary/Daily Wage Labor, Seasonal Labor, Family Labor (Record Keeping), Bonus/Incentives.

### 5. Utilities

\* \*\*Direct Items:\*\* Electricity Bill, Water Bill, LPG/Gas.

\* \*\*Diesel/Fuel:\*\* Generator Diesel, Tractor/Vehicle Fuel, Water Pump Diesel.

### 6. Equipment & Machinery

\* \*\*Milking Equipment:\*\* Milking Machine, Milk Cans/Containers, Milk Cooling Tank.

\* \*\*Farm Equipment:\*\* Chaff Cutter, Fodder Grinder, Water Pump, Generator, Weighing Scale.

\* \*\*Vehicles:\*\* Tractor, Trolley/Cart, Motorcycle/Bicycle.

\* \*\*Tools & Accessories:\*\* Ropes & Chains, Buckets & Drums, Cleaning Tools, Other Tools.

\* \*\*Maintenance:\*\* Equipment Maintenance & Repair.

### 7. Infrastructure & Shed

\* \*\*Shed Construction/Renovation:\*\* Cattle Shed, Calf Shed, Bull Shed, Isolation/Sick Pen.

\* \*\*Shed Maintenance:\*\* Roof Repair, Floor Repair, Wall Repair, Door/Gate Repair.

\* \*\*Materials:\*\* Flooring Materials (Cement, Bricks, Rubber Mats), Roofing Materials (Tin Sheets, Asbestos, Tarpaulin).

\* \*\*Direct Items:\*\* Fencing & Boundary, Drainage System, Ventilation/Fans, Lighting Installation, Fodder Storage Facility.

### 8. Hygiene & Sanitation

\* \*\*Cleaning Supplies:\*\* Disinfectants, Detergents/Soap, Brushes & Brooms, Buckets & Mugs.

\* \*\*Waste Management:\*\* Manure Removal, Waste Disposal.

\* \*\*Fly/Pest Control:\*\* Insecticides, Mosquito Nets, Pest Control Service.

\* \*\*Personal Protective Equipment:\*\* Gloves, Boots, Aprons.

### 9. Milk Production & Handling

\* Milk Collection Equipment, Milk Quality Testing Kit, Milk Transportation Cost, Milk Can Rental, Cooling/Refrigeration Cost.

### 10. Breeding & Reproduction

Costs specific to non-clinical breeding support.

\* \*\*Bull Maintenance:\*\* Bull Feed, Bull Healthcare.

\* \*\*Pregnancy Care:\*\* Pregnancy Supplements, Dry Period Feed.

\* \*\*Calf Care:\*\* Colostrum Supplements, Calf Starter Feed, Calf Health Products.

\* \*\*Direct Items:\*\* Calving Assistance.

### 11. Insurance & Registration

\* Cattle Insurance Premium, Farm Insurance, Animal Registration Fee, Health Certificate Fee, Tag/Identification Cost.

### 12. Administrative & Miscellaneous

\* \*\*Direct Items:\*\* Record Books/Stationery, Phone/Internet Bill, Bank Charges, Loan Interest Payment, Marketing & Advertising, Transportation (General), Packaging Materials, Other Miscellaneous.

\* \*\*Professional Consultation:\*\* Veterinary Consultant, Nutritionist Consultant, Farm Management Advisor.

\* \*\*Training & Education:\*\* Workshop/Seminar Fee, Training Materials.

---

## 50.4 Debt & Loan Categories Taxonomy (5 Main, \~18 Sub-categories)

Distinct from operational expenses, these categories manage capital flow and liabilities.

### 1. Loan Taken (Inflow)

\* \*\*Bank Loan:\*\* Kisan Credit Card (KCC), Dairy Loan, Equipment Loan, Working Capital Loan.

\* \*\*Other Sources:\*\* Cooperative Society Loan, Private/Individual Loan, Microfinance Loan, Government Scheme Loan.

### 2. Loan Repayment (Outflow)

\* Principal Payment, Interest Payment, EMI Payment.

### 3. Money Lent to Others (Outflow)

\* Loan Given to Family, Loan Given to Other Farmers, Other Lending.

### 4. Money Received Back (Inflow)

\* Loan Recovery from Family, Loan Recovery from Farmers, Other Recovery.

### 5. Outstanding Payments (Accounts Receivable/Payable)

\* Milk Payment Pending (from cooperative), Animal Sale Payment Pending, Other Receivables, Advance Given (to be adjusted).

---

## 50.5 System Integration & Auto-Generation Mapping

To eliminate double data entry and ensure accurate classification, the system automatically routes operational activities into the correct financial category.

| Source Module | Action Trigger | Auto-Generated Transaction Category Mapping |

| :--- | :--- | :--- |

| \*\*Vaccination Form\*\* | `cost` entered | Expense → `Veterinary & Health > Vaccination` |

| \*\*Deworming Form\*\* | `cost` entered | Expense → `Veterinary & Health > Deworming` |

| \*\*AI Record Form\*\* | `cost` entered | Expense → `Veterinary & Health > AI Service Fee` |

| \*\*Health Treatment\*\* | `treatment\_cost` entered | Expense → `Veterinary & Health > Treatment & Medicine` |

| \*\*Dehorning Form\*\* | `cost` entered | Expense → `Veterinary & Health > Dehorning` |

| \*\*Calving Record\*\* | Vet `cost` entered | Expense → `Veterinary & Health > Calving Assistance` |

| \*\*Animal Master\*\* | `acquisition\_cost` entered | Expense → `Animal Acquisition > \[Species\] Purchase` |

| \*\*Animal Master\*\* | Status → `Sold` + `sale\_price` | Income → `Animal Sales > \[Species\] Sale` |

| \*\*Milk Recording\*\* | Total Calculated + `price` | Income → `Milk Sales > Dairy Cooperative Sale` |

\*Rule:\* All auto-generated records possess the `is\_auto\_created: true` database flag. The `amount`, `transaction\_date`, and `category` fields are locked from direct editing in the financial module to preserve referential integrity with the source biological record.

---

## 50.6 UI/UX: Category Selection Interface

The sheer volume of categories necessitates an optimized, hierarchical selection user interface (Accessible via Screen 32: Financial Transaction Form).

### 50.6.1 Hierarchical Tree View

\* \*\*Tab Navigation:\*\* Three tabs align with the root transaction type: `EXPENSE`, `INCOME`, `DEBT/LOAN`.

\* \*\*Collapsible Accordions:\*\* Main categories are displayed as root items. Tapping a main category expands its sub-categories. Tapping a sub-category reveals its leaf sub-sub-categories.

\* \*\*Selection Rule:\*\* A user \*must\* select a final leaf node category (i.e., they cannot assign a cost generally to "Feed & Fodder", they must drill down to "Maize" or "Other Green Fodder").

### 50.6.2 Quick Search & Autocomplete

\* A persistent search bar at the top of the modal enables real-time filtering.

\* \*Fuzzy Matching Logic:\* Typing "seed" instantly returns "Feed & Fodder > Concentrate Feed > Cotton Seed Cake".

### 50.6.3 "Other - Specify" Protocol

To handle edge cases without corrupting the standardized hierarchy:

\* A custom option (`Other - Specify`) is permanently positioned at the bottom of the list.

\* Selection triggers the appearance of a conditional text input field: `Specify Category` (Max 50 chars).

\* \*V11.2 Normalization Protocol:\* The system automatically logs these inputs. If a specific "Other" string (e.g., "Lime Powder") is used >10 times across the user base, a nightly cloud function flags it for administrative review to be promoted into the standard permanent taxonomy.