### Dairy Sathi Technical Specification: Comprehensive Dependency Map

# DAIRY SATHI - TECHNICAL SPECIFICATION: COMPREHENSIVE DEPENDENCY MAP

**Document Version:** V11.4.6 (Complete Standalone Edition) **Component Type:** Architecture & Systems Integration Mapping **Status:** Production Ready

This specification details the complete hierarchy of system dependencies within the Dairy Sathi application, categorized from high-level infrastructural dependencies (Macro/Big) to granular data-level constraints (Micro).

---

## 1. Macro/Big Dependencies (Infrastructure & System Architecture)

Macro-level dependencies represent the foundational platforms, cloud infrastructure, and core frameworks upon which the entire Progressive Web Application (PWA) is built.

- **Cloud Infrastructure & Synchronization:** The application heavily depends on the **Google Firebase** ecosystem (Spark Free Tier) to function as the cloud backup and synchronization hub. This includes Firebase Firestore (NoSQL database), Firebase Authentication (Phone OTP, Email, Google OAuth), Firebase Storage (media storage), Firebase Hosting (CDN), and Firebase Cloud Functions \[1, 2\].
- **Offline Data Persistence Engine:** The primary "Local-First" architecture strictly depends on **IndexedDB** acting as the single source of truth for the UI, managed via the **Dexie.js (v3.2+)** wrapper \[1, 2\]. Without IndexedDB, the application cannot function offline.
- **Artificial Intelligence Engine:** The application's intelligence layer depends completely on the **Google Gemini API** (`gemini-1.5-flash`, `gemini-pro`, `gemini-pro-vision`) operating under a strict limit of 1,500 requests per day \[2-4\].
- **Frontend Framework Stack:** The UI rendering and build pipeline depend on **React 18.2+**, **Vite 5.0+**, and **Tailwind CSS 3.4+** \[2\].
- **Native Deployment:** The distribution of the web application as a native Android APK depends on the **Appilix** web-to-native converter (Free Plan) \[5, 6\].
- **PWA Lifecycle Management:** Offline caching, background synchronization, and the 3-tier update strategy depend entirely on **Workbox 7.0+** Service Workers \[1, 2\].

---

## 2. Medium Dependencies (Module Interoperability)

Medium-level dependencies map how the distinct business modules within Dairy Sathi rely on one another to form a cohesive management ecosystem.

- **Animal Master System (The Core Anchor):** This is the root dependency for all other operational modules. The Breeding Module, Health Register, Milk Recording System, and Financial System cannot function without referencing a valid `animal_id` established in the Animal Master \[7, 8\].
- **Financial Transaction System:** The financial ledger depends dynamically on operational modules to prevent double data entry. It relies on atomic triggers from the Milk Recording System (income generation), Health Module (vaccination/treatment expenses), and Breeding Module (AI/calving costs) to auto-generate financial transactions \[9\].
- **Alert Engine:** The proactive notification system depends on data from the Animal Master, Breeding, and Health modules to populate the `alerts` table. It heavily depends on the **Client-Side Computation Engine** to calculate time-dependent fields (like `days_overdue`) on the fly, rather than querying the database \[10, 11\].
- **RAG Architecture (Context Injection):** The AI Assistant depends on the `sync_queue` (IndexedDB) to intercept unsynced local data, the **MiniSearch** module, and the **Ethno-Veterinary Practices (EVP)** local cache to aggregate prompt contexts before dispatching requests to Gemini \[12, 13\].
- **Lactation Curve Analysis:** This advanced analytical module depends on data aggregated from the Individual Milk Tracking System, Bi-Monthly Farm-Level Records, and the Animal Master to generate biological productivity visualizations \[14\].

---

## 3. Small Dependencies (Libraries, Packages, & Utilities)

Small-level dependencies represent the specific third-party npm packages and libraries that execute distinct, isolated functional requirements within the application.

- **Validation & Form Management:** The 6-category Business Rules matrix (Categories A-F) strictly depends on **React Hook Form (v7.48+)** coupled with **Zod** schema validation to enforce biological impossibilities and block invalid data entry instantly \[15-17\].
- **Chronological Computation:** Gestation calculations (e.g., 280/310 day cycles) and dry-period date math depend heavily on the `date-fns` **(v3.0+)** library \[15, 17, 18\].
- **Virtual Scrolling:** To maintain 60fps performance on low-end hardware, any list or searchable dropdown exceeding 50 items (like the Animal List) strictly depends on the `react-window` **(v1.8+)** rendering engine \[2, 19, 20\].
- **Client-Side Search:** The "Zero-Latency" offline search depends on `MiniSearch` **(v6.0+)** running in-memory. Cross-script phonetic search (e.g., matching English typing to Gujarati data) depends on the `transliteration` npm package \[2, 20\].
- **Offline Document Export:** Generating KCC loan reports, Health certificates, and financial PDFs offline depends entirely on the `react-pdf/renderer` **(v3.1+)** package \[21, 22\].
- **Data Visualization:** Rendering lactation curves and financial pie charts depends on the lazy-loaded `Recharts` **(v2.10+)** library \[2\].
- **State Machine Logic:** Complex animal status transitions (e.g., Heifer $\\to$ Pregnant $\\to$ Lactating) depend on `XState` \[17\].
- **Media Compression:** Compressing uploaded receipt photos or animal images by 95% client-side before uploading depends on `browser-image-compression` or native Canvas API utilities \[23\].

---

## 4. Micro Dependencies (Data Linkages, Constraints, & Logic Gates)

Micro-level dependencies govern the atomic, field-level constraints, relational linkages, and low-level logical operations that prevent data corruption and hallucination.

- **Dual-Timestamp Synchronization:** The Last-Write-Wins (LWW) conflict resolution logic strictly depends on comparing the `server_normalized_at` (UTC timestamp) against the `device_last_modified` ID to maintain chronological ordering and resolve concurrent multi-device edits \[24, 25\].
- **Atomic Batch Executions:** Complex biological events depend on transactional batch writes. For example, a calving event cannot be saved unless 4 dependent database writes succeed simultaneously: inserting the `calving_record`, inserting the new calf into `animals`, updating the mother's status/lactation number in `animals`, and inserting alerts into the `alerts` table \[26\]. If any micro-step fails, the entire transaction rolls back.
- **Parentage & Lineage Linking:** Offspring records depend on a strict Foreign Key reference (`mother_id` and `father_id`) mapped to the Animal Master table. Even if a mother is sold or dies, the lineage link persists as a read-only dependency \[27, 28\].
- **Operational Linkage (Financial Integrity):** Financial records (like milk revenue) structurally depend on parent records. An income record depends on the presence of a `linked_production_id`, and health expense transactions depend on a `linked_record_id` to trace costs back to specific animal treatments, preventing "ghost expenses" \[29-31\].
- **Milk Withdrawal Safety Lock:** The Milk Recording form physically depends on a query verifying that the animal's `withdrawal_end_date` (set by the Deworming/Treatment tables) is in the past; otherwise, milk sales are blocked for that animal \[32\].
- **Deterministic Calculation Separation:** AI generation strictly depends on pre-calculated outputs. The Gemini prompt structure depends on JavaScript executing the exact arithmetic (profit margin, total yield) locally first, passing only the final static numbers to the AI to interpret, thereby isolating the system from LLM arithmetic hallucinations \[33, 34\].