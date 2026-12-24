**User**: Given response in app technical specification document format. Give detailed long response. Include all related details. Use best of best technology architect and ignore bundle size limitations. Use latest inter compatible technical architecture versions.

Let's discuss new feature transition period tracker in app.

**Gemini**: **DAIRY SATHI - TECHNICAL SPECIFICATION DOCUMENT**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion) **Document Type:** Technical Specification & Implementation Blueprint **Module:** 105. Transition Period Tracker (Pre-Calving to Fresh Cow Recovery) **Architecture Paradigm:** Unconstrained Edge Compute, WebAssembly (WASM) Predictive Modeling, Hybrid Offline-First, XState Biological Finite State Machine **Target Platform:** Progressive Web Application (PWA) / Native Android Wrapper (Jetpack Compose) **Document Status:** PROPOSED PRODUCTION SPECIFICATION (V11.5)

---

### 1. EXECUTIVE SUMMARY & BIOLOGICAL CONTEXT

The **Transition Period Tracker** is an advanced physiological monitoring module designed to cover the most critical window in a dairy animal's lifecycle: **21 days pre-calving to 21 days post-calving (Fresh Cow phase).** Biologically, over 80% of metabolic and infectious diseases (Milk Fever, Ketosis, Mastitis, Displaced Abomasum) occur during this 42-day window due to severe negative energy balance and immunosuppression.

By discarding strict bundle-size limitations for this specific module, Dairy Sathi integrates a highly sophisticated WebAssembly (WASM) mathematical forecasting engine and an XState-driven biological state machine. This module overlays the existing "3-Phase Dry Period System," transforming it from a simple date-based alert into a high-fidelity, predictive health monitoring dashboard.

---

### 2. CORE ARCHITECTURE & TECHNOLOGY STACK

To process high-frequency daily health inputs without compromising the "Sub-2-Second" rendering budget, this module utilizes an unconstrained "Best-in-Class" technology stack:

- **Biological State Management:** `XState (v5+)` - Implements a rigid Finite State Machine (FSM) to handle the complex transitions between *Close-up Dry*, *Calving*, and *Fresh Cow* states, mathematically preventing impossible status overlaps.
- **Edge-Compute Predictive Engine:** `TensorFlow.js / WebAssembly (WASM)` - Executes on-device, offline matrix multiplications to predict Ketosis and Milk Fever risks based on Body Condition Score (BCS) trajectories and historical parity data.
- **Local Persistence Grid:** `Dexie.js (v3.2+)` / `Android Room (FTS5)` - Utilizes dedicated compound indexes for ultra-fast, zero-latency timeline querying.
- **Validation Layer:** `Zod (v3.22+)` bound to `React Hook Form (v7.48+)` for extreme client-side mathematical type-narrowing before data hits the offline database.
- **Visualization:** `Recharts (v2.10+)` (Web) / `Vico` (Native Android) - Renders interactive, high-contrast physiological trajectory curves.

---

### 3. BIOLOGICAL STATE MACHINE (THE 3-PHASE TRACKER)

The Transition Period is strictly compartmentalized into three mutually exclusive phases controlled by the XState engine.

#### Phase 1: Close-Up Phase (Day -21 to Day -1)

- **Trigger:** Automatically derived from `expected_calving_date` minus 21 days.
- **UI Focus:** Body Condition Score (BCS) maintenance, udder edema observation, and feed intake tracking.
- **Integration:** Runs synchronously with the existing "Dry Period Phase 1 & 2" alerts, but specifically mandates active health parameter logging.

#### Phase 2: Calving Window (Day 0 to Day +2)

- **Trigger:** The physical logging of a `Calving Record` or the triggering of the biological due date.
- **UI Focus:** Colostrum yield, placenta expulsion tracking (Retention of Fetal Membranes), and immediate postpartum temperature.

#### Phase 3: Fresh Cow Recovery (Day +3 to Day +21)

- **Trigger:** Automated transition 72 hours post-calving.
- **UI Focus:** Rumination index, appetite scoring, milk yield ramp-up, and uterine discharge (lochia) monitoring.

---

### 4. DATABASE SCHEMA SPECIFICATIONS (v3.3.0 EXTENSION)

To support this without bloating the core `animals` or `health_records` tables, a new high-frequency time-series table is introduced.

**Table:** `transition_monitoring_logs` *Architecture Note: Implements the Dairy Sathi standard Dual-Timestamp architecture for LWW (Last-Write-Wins) conflict resolution.*

| Field Name | Data Type | Validation / Constraints | Description |
| --- | --- | --- | --- |
| `log_id` | UUID (PK) | Firebase Auto-ID Standard | Unique identifier |
| `animal_id` | UUID (FK) | Must exist in `animals` | Link to the specific animal |
| `phase_indicator` | Enum | `close_up`, `calving`, `fresh` | Derived via XState at time of logging |
| `log_date` | Date | `<= Today` | Date of observation |
| `bcs_score` | Decimal | `1.0` to `5.0` (0.25 steps) | Body Condition Score |
| `appetite_status` | Enum | `excellent`, `normal`, `reduced`, `off_feed` | Feed intake observation |
| `rumination_status` | Enum | `normal`, `reduced`, `none` | Cud-chewing activity |
| `temperature_c` | Decimal | `35.0` to `42.0` (Optional) | Rectal temperature (Celsius) |
| `abnormal_discharge` | Boolean | `true` / `false` | Flags potential metritis |
| `user_recorded_at` | Timestamp | Standard Dual-Timestamp | Local device time (immutable) |
| `server_normalized_at` | Timestamp | Standard Dual-Timestamp | Cloud sync time |

**Compound Indexes Created:**

1. `[animal_id + log_date]` - For rendering individual animal physiological curves.
2. `[phase_indicator + appetite_status]` - For the global "Critical Attention" dashboard widget.

---

### 5. UI/UX & COMPONENT ARCHITECTURE (FIELD-FIRST DESIGN)

The UI adheres strictly to the "Gloved-Hand Standard" (minimum 60dp touch targets) and supports both "Sunlight Mode" (High Contrast) and "Night Vision Mode" (Red Hue).

#### 5.1 The "Transition Hub" Dashboard Widget

- **Placement:** Inserted as a priority carousel directly below the "Active Alerts" on the main dashboard.
- **Logic:** Aggregates all animals currently within the -21 to +21 day window.
- **Visuals:** Each animal displays a **Progress Bar** (Red for Close-up, Yellow for Calving, Green for Fresh). A severe anomaly (e.g., `off_feed` status) turns the entire card flashing Red.

#### 5.2 Transition Data Entry Form (Rapid Logging)

To prevent survey fatigue, data entry is optimized for 5-second completion.

- **Input Controls:**
  - **BCS:** A horizontal, tactile slider with haptic feedback at every 0.25 increment. Visual icons show corresponding cow silhouettes (Thin to Fat).
  - **Appetite/Rumination:** Segmented tap-buttons (Large block toggles, e.g., 😀 / 😐 / 🤒).
- **Defaults:** When opening the form, it pre-populates with yesterday's values, allowing the farmer to simply tap "Confirm No Change" or adjust deltas.

#### 5.3 Physiological Trajectory Chart (WebWorker Rendered)

- **Functionality:** A unified `Recharts` graph plotting BCS changes against standard lactation curve models.
- **WebWorker Offloading:** To preserve main-thread UI 60fps rendering, the interpolation of the data points and trend-line smoothing is executed in a background WebWorker thread.

---

### 6. BUSINESS LOGIC & DATA INTEGRITY (ZOD VALIDATION MATRIX)

The validation layer guarantees biological reality. Invalid states physically cannot be serialized to IndexedDB.

```typescript
const TransitionLogSchema = z.object({
  animal_id: z.string().uuid(),
  log_date: z.date().max(new Date(), { message: "Cannot log future health data" }),
  bcs_score: z.number().min(1.0).max(5.0).multipleOf(0.25).optional(),
  appetite_status: z.enum(["excellent", "normal", "reduced", "off_feed"]),
  temperature_c: z.number().min(35.0).max(42.0).optional()
}).superRefine((data, ctx) => {
  // Biologic State Guard: Prevent fresh cow logging for pregnant animals
  const animalState = getXStateStatus(data.animal_id);
  if (animalState === 'Pregnant' && data.phase_indicator === 'fresh') {
    ctx.addIssue({
      code: z.ZodIssueCode.custom,
      message: "Biological Conflict: Animal has not calved. Cannot log 'Fresh Cow' metrics.",
    });
  }
});
```

---

### 7. EDGE AI & GEMINI ZERO-COST INTEGRATION

Taking advantage of the unconstrained architectural environment, the module integrates advanced predictive capabilities without triggering cloud compute costs.

#### 7.1 On-Device Edge ML (Risk Forecasting)

- A lightweight WebAssembly (WASM) neural network is bundled into the Service Worker.
- **Action:** When a farmer logs a `BCS_score` drop of > 0.5 points within 7 days, combined with an `appetite_status` of `reduced`, the Edge ML instantly flags a **"High Ketosis Risk"**.
- **Cost:** \$0.00 (Runs entirely on the user's CPU via WebAssembly).

#### 7.2 Gemini Context-Aware RAG (Rescue Protocol)

- **Trigger:** If the Edge ML flags a severe risk, or if `abnormal_discharge` is flagged post-calving.
- **Execution:** A highly compressed JSON payload containing the animal's 21-day transition history is sent to the Gemini Free Tier API.
- **Output:** Gemini returns a tailored, biologically sound, vernacular (Gujarati/Hindi) care protocol.
  - *Example Prompt Construction:* "Dairy cow, 5 days post-calving. Temp 40.5C. Reduced appetite. Foul discharge. Generate immediate farmer intervention protocol in Gujarati, advising veterinary consult for suspected metritis."

---

### 8. ALERT ENGINE EXTENSION

The module extends the established 14-Type Alert Engine taxonomy with two new critical alert types.

- **Alert Type 15: Transition Risk Indicator (Pre-Calving)**
  - *Trigger:* Edge ML detects rapid body condition loss during the Close-Up phase.
  - *Priority:* Red (Critical).
  - *Dismissibility:* Requires Mandatory Reason (Universal Dismissibility Framework).
- **Alert Type 16: Fresh Cow Monitoring Due**
  - *Trigger:* Animal enters Day +1 to Day +7 post-calving with missing daily logs.
  - *Priority:* Orange (Due Today).
  - *Action:* Prompts the user to complete the rapid 5-second health check.

---

### 9. PERFORMANCE REQUIREMENTS & COMPLIANCE

Because bundle constraints have been lifted to accommodate XState, WASM, and Recharts, the application relies on aggressive code-splitting and Workbox PWA caching to ensure the Initial Load Time remains pristine.

1. **Lazy Loading:** The Transition Module (`/modules/transition-tracker`) is heavily code-split. The WASM binary and charting libraries are *only* downloaded when the user actively navigates to the Transition Hub.
2. **Local Indexing:** IndexedDB compound indexes guarantee that aggregating 42 days of time-series data for a herd of 50 animals takes `< 50ms` locally.
3. **Sync Priority:** Transition logs are classified as "High Priority" in the background Sync Queue. If a device reconnects to 3G, transition alerts sync to Firebase *before* historical milk yields or financial data.

**User**: Update required technical stack to our discussed latest versions for this feature.

**Gemini**: **DAIRY SATHI - TECHNICAL SPECIFICATION DOCUMENT**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
**Document Type:** Master Technology Stack & Implementation Blueprint
**Module:** 105. Transition Period Tracker (Pre-Calving to Fresh Cow Recovery)
**Architecture Paradigm:** Unconstrained Edge Compute, WebGPU/WASM Predictive Modeling, Hybrid Offline-First, XState Biological Finite State Machine
**Target Platform:** Progressive Web Application (PWA) / Native Android Wrapper (Jetpack Compose)
**Document Status:** PROPOSED PRODUCTION SPECIFICATION (V11.6 - Tech Stack Revision)

---

### 1. EXECUTIVE SUMMARY & ARCHITECTURAL SHIFT

Following the mandate to discard all bundle-size constraints and utilize the absolute "Best-in-Class" inter-compatible technology stack, the **Transition Period Tracker** module has been architecturally upgraded. The focus shifts entirely to extreme high-fidelity client-side computation (Edge AI), instant offline reactivity, and rigid mathematical state management.

By leveraging the latest 2026 enterprise-grade framework versions (React 19, Dexie 4, Vite 6, Tailwind 4), the system can process complex matrix multiplications for Ketosis/Milk Fever predictions directly on the device GPU/CPU via WebAssembly and WebGPU, without ever hitting a network boundary.

---

### 2. UPDATED CORE ARCHITECTURE & TECHNOLOGY STACK (V11.6)

This matrix represents the latest stable, inter-compatible versions selected for maximum unconstrained performance.

#### 2.1 Core Framework & Build Engine

- **Engine / SPA Framework:** `React v19.0+`
  - *Justification:* Utilizes the new React Compiler and native `useActionState` / `useOptimistic` hooks. This completely eliminates the need for external async state managers for form submissions, allowing hyper-fluid UI updates when logging daily Body Condition Scores (BCS) offline.
- **Build Pipeline:** `Vite v6.0+ (with Rolldown Engine)`
  - *Justification:* The Rust-based Rolldown bundler handles massive WebAssembly (WASM) binaries and Edge ML models without the memory heap crashes associated with older Node-based bundlers.
- **Type Safety:** `TypeScript v5.5+`
  - *Justification:* Advanced inferred type predicates ensure absolute strictness when bridging XState biological state machines to React components.

#### 2.2 Biological State Management

- **Finite State Machine (FSM):** `XState v5.0+`
  - *Justification:* XState v5 utilizes the Actor model. Each animal in the "Transition Period" becomes an independent, localized "Actor" living in the app's memory. It mathematically maps the strict transitions: `[Close-up Dry] -> [Calving Window] -> [Fresh Cow Recovery]`.

#### 2.3 Offline Persistence & Local Database Layer

- **Primary Edge Database:** `Dexie.js v4.0+ (IndexedDB Wrapper)`
  - *Justification:* Dexie v4 introduces native robust `liveQuery()` integration with React 19 via `useSyncExternalStore`. As the farmer logs a cow's rumination drop, the dashboard automatically re-renders across the app in `< 16ms` without prop-drilling.
- **Native Android DB Bridge:** `Room Database (FTS5) v2.6+`
  - *Justification:* For the native wrapper, Room provides raw SQLite access with Full-Text Search and seamless coroutine flows mapped to Jetpack Compose.

#### 2.4 Edge Compute & AI (Zero-Cost Risk Forecasting)

- **On-Device Machine Learning:** `TensorFlow.js v4.17+ (WASM & WebGPU Backend)`
  - *Justification:* Unconstrained by bundle limits, we ship a 15MB pre-trained Deep Neural Network directly to the browser cache via the Service Worker. It uses WebGPU to calculate 21-day trajectory matrices for Ketosis/Mastitis risks natively on the farmer's smartphone chip.
- **Cloud RAG Processing:** `Google Gemini 1.5 Pro API`
  - *Justification:* Used exclusively as a fallback RAG (Retrieval-Augmented Generation) layer when the local WebGPU model flags a critical health anomaly.

#### 2.5 Styling & UI Component Layer

- **Styling Engine:** `Tailwind CSS v4.0+ (Oxide Engine)`
  - *Justification:* The Rust-based Oxide engine compiles styling instantly. We utilize heavy CSS variables to instantly hot-swap between the "High-Contrast Sunlight Mode" and the "Red-Hue Night Vision Mode" without JavaScript overhead.
- **Data Visualization:** `Recharts v2.12+` (Web) / `Vico v2.0+` (Android Native)
  - *Justification:* Leverages HTML5 Canvas/SVG to plot highly detailed physiological curves (BCS, Temperature, Milk Yield) plotting 42-days of continuous data without dropping below 60 FPS.

#### 2.6 Form Architecture & Validation

- **Form State:** `React Hook Form v7.51+`
- **Mathematical Validation:** `Zod v3.23+`
  - *Justification:* Zod intercepts all input before database serialization. A transition cow mathematically cannot have a temperature of `10C` or a BCS of `6.0`. Zod enforces physical/biological realities instantly at the UI level.

---

### 3. DEEP DIVE: XSTATE BIOLOGICAL ACTOR MODEL

Using `XState v5`, the Transition Period Tracker is governed by an immutable state graph. This prevents "Garbage In, Garbage Out" (GIGO) scenarios.

```typescript
// XState v5 Architecture Example (Conceptual)
import { setup, createMachine } from 'xstate';

export const transitionMachine = setup({
  types: {
    context: {} as { animal_id: string; days_to_calving: number; current_bcs: number },
    events:
      | { type: 'LOG_DAILY_VITALS'; bcs: number; appetite: 'normal' | 'reduced' }
      | { type: 'CALVING_EVENT_RECORDED' }
  },
  guards: {
    isCriticalKetosis: ({ context, event }) => event.bcs < 2.5 && event.appetite === 'reduced',
  },
}).createMachine({
  id: 'transition_tracker',
  initial: 'close_up_dry',
  states: {
    close_up_dry: {
      on: {
        CALVING_EVENT_RECORDED: { target: 'calving_window' },
        LOG_DAILY_VITALS: { actions: 'updateVitals' }
      }
    },
    calving_window: {
      after: {
        // Automatically transition to Fresh Cow after 72 hours
        259200000: { target: 'fresh_cow_recovery' } 
      }
    },
    fresh_cow_recovery: {
      type: 'final' // Exits transition period at Day +21
    }
  }
});
```

---

### 4. DATA PIPELINE & DEXIE 4.0 REACTIVITY

The database schema `transition_monitoring_logs` leverages Dexie 4.0's reactive queries.

**Data Flow:**

1. Farmer inputs a BCS drop via the 60dp touch-target slider.
2. `React 19` executes a `useActionState` transition.
3. `Zod` validates the schema constraint (`1.0 - 5.0`).
4. `Dexie v4` writes to the `IndexedDB` local cache with a Dual-Timestamp (`user_recorded_at`).
5. `Dexie liveQuery` instantly pushes the new data point to the `Recharts` WebWorker rendering thread.
6. The `TensorFlow.js` WebGPU model detects a negative trajectory slope and flags the animal's profile card Red.
7. Background `Workbox 7.0` Service Worker silently queues the JSON payload to push to Firebase Firestore `v11` once a 4G connection is detected.

---

### 5. UI/UX: UNCONSTRAINED RENDERING

Because we are ignoring bundle-size limitations, the UI ships with high-fidelity, uncompressed SVG assets and robust animation libraries (`Framer Motion v11`).

- **Skeletal Loaders & Suspense:** Utilizing React 19's `<Suspense>` architecture, the Transition Dashboard never shows a blocking spinner. WebWorkers crunch the 42-day historical data while the UI remains fully responsive.
- **Haptic Feedback Engine:** Bound to the browser's `navigator.vibrate()`. When a farmer slides the BCS scale, the device outputs a distinct 10ms micro-vibration for every 0.25 increment, allowing completely "eyes-free" data entry in bright sunlight.
- **Gloved-Hand Dominance:** All touch targets within the Transition Tracker strictly adhere to a minimum `64x64 dp` box. Checkboxes are replaced by massive, color-coded block toggles (`[EXCELLENT] [NORMAL] [OFF-FEED]`).

---

### 6. PERFORMANCE & HARDWARE UTILIZATION BUDGET

By intentionally breaking standard PWA bundle limits (allowing a payload up to 10-15MB initially, cached permanently), the application trades initial download time over Wi-Fi for **absolute zero-latency field performance**.

1. **Main Thread Liberation:** All heavy chart interpolations and AI tensor matrix calculations are explicitly banned from the browser's Main UI Thread. They execute in dedicated WebWorkers and WebGPU contexts.
2. **Initial Load Strategy:** The main shell loads in `< 1.5s`. The Transition Module and its associated TensorFlow WebAssembly binaries (`~8MB`) are aggressively pre-fetched in the background by Workbox *after* the dashboard has successfully mounted.
3. **Battery Conservation Protocol:** If the device battery drops below 15%, the app disables WebGPU predictive modeling and defers the RAG AI processing to the cloud (Firebase Functions) to preserve the farmer's device uptime.

**User**: For translation period i only want to track close up period.

**Gemini**: **DAIRY SATHI - TECHNICAL SPECIFICATION DOCUMENT**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion) **Document Type:** Master Technology Stack & Implementation Blueprint (Scope Modification) **Module:** 105. Close-Up Period Tracker (Pre-Calving Isolation) **Architecture Paradigm:** Unconstrained Edge Compute, WebGPU/WASM Predictive Modeling, Hybrid Offline-First, XState Biological Finite State Machine **Target Platform:** Progressive Web Application (PWA) / Native Android Wrapper (Jetpack Compose) **Document Status:** PROPOSED PRODUCTION SPECIFICATION (V11.7 - Scope Adjusted)

---

### 1. EXECUTIVE SUMMARY & SCOPE REDUCTION

Following the latest architectural mandate, the scope of the "Transition Period Tracker" has been explicitly narrowed. We are discarding post-calving (Fresh Cow) tracking from this specific module. The module is now strictly defined as the **Close-Up Period Tracker**, focusing exclusively on the most biologically precarious window: **21 days prior to the Expected Calving Date up to the moment of birth (Day -21 to Day 0).**

By isolating the Close-Up phase, the mathematical and predictive models can be hyper-focused on preparing the dam for parturition. The goal is singular: zero metabolic crashes (Milk Fever/Ketosis) at the moment of calving and ensuring optimal colostrum synthesis. Once the calving event is registered, the animal automatically exits this module and returns to the standard herd management flow.

---

### 2. CORE ARCHITECTURE & TECHNOLOGY STACK (V11.7)

The unconstrained, "Best-in-Class" technology stack remains intact to power this high-fidelity offline tracking, with specific tuning for the Close-Up phase.

- **Engine & Reactivity:** `React v19.0+` with the React Compiler and `Vite v6.0+` (Rolldown bundler).
- **Biological State Machine:** `XState v5.0+` utilizing the Actor Model.
- **Offline Persistence:** `Dexie.js v4.0+` (PWA) bridging to `Room Database FTS5` (Native Android).
- **Edge Compute & ML:** `TensorFlow.js v4.17+` (WebGPU) bundled at 15MB to process Matrix multiplications for predicting dystocia (calving difficulty) and pre-calving Ketosis.
- **UI & Visualization:** `Tailwind CSS v4.0+` (Oxide Engine) and `Recharts v2.12+` using off-main-thread WebWorkers.
- **Validation Layer:** `Zod v3.23+` bound to `React Hook Form v7.51+`.

---

### 3. REVISED BIOLOGICAL STATE MACHINE (XSTATE V5)

Because the Fresh Cow phase is removed, the State Machine is vastly simplified but mathematically more rigid regarding the "Exit" condition.

**The "Close-Up" Actor Logic:**

1. **Entry Trigger:** The system calculates `Expected_Calving_Date - 21 Days`. The XState engine automatically spawns a new Actor for the expectant dam, moving her from `Standard_Pregnancy` to `Active_Close_Up`.
2. **State Constraints:** While in `Active_Close_Up`, the UI requires specific high-frequency logging (BCS, Udder Edema).
3. **Exit Trigger (Terminal State):** The *only* way to exit this state machine is the logging of a `Calving Event` or an `Abortion/Prolapse Event`. Once logged, the Actor is destroyed, and the animal returns to the global herd state.

```typescript
// XState v5 Architecture (Close-Up Scope)
import { setup, createMachine } from 'xstate';

export const closeUpMachine = setup({
  types: {
    context: {} as { animal_id: string; days_remaining: number; bcs_trend: number[] },
    events:
      | { type: 'LOG_DAILY_PRE_CALVING_VITALS'; bcs: number; udder_edema: boolean }
      | { type: 'CALVING_EVENT_RECORDED' }
      | { type: 'PREGNANCY_LOSS_RECORDED' }
  },
  guards: {
    isCriticalCondition: ({ context, event }) => event.bcs < 2.5 || event.udder_edema,
  },
}).createMachine({
  id: 'close_up_tracker',
  initial: 'active_close_up',
  states: {
    active_close_up: {
      on: {
        LOG_DAILY_PRE_CALVING_VITALS: { actions: 'updateVitals' },
        CALVING_EVENT_RECORDED: { target: 'completed_successfully' },
        PREGNANCY_LOSS_RECORDED: { target: 'terminated_anomaly' }
      }
    },
    completed_successfully: { type: 'final' },
    terminated_anomaly: { type: 'final' }
  }
});
```

---

### 4. REVISED DATABASE SCHEMA (CLOSE-UP SPECIFIC)

The data model is optimized for the pre-calving countdown.

**Table:** `close_up_monitoring_logs`

| Field Name | Data Type | Validation / Constraints | Description |
| --- | --- | --- | --- |
| `log_id` | UUID (PK) | Auto-generated | Unique identifier |
| `animal_id` | UUID (FK) | Must exist in `animals` | Link to the pregnant dam |
| `days_to_calving` | Integer | `-21` to `+5` | The biological countdown integer |
| `log_date` | Date | `<= Today` | Date of observation |
| `bcs_score` | Decimal | `1.0` to `5.0` (0.25 steps) | Body Condition Score |
| `udder_edema` | Enum | `none`, `mild`, `severe` | Swelling of the udder pre-calving |
| `appetite_status` | Enum | `normal`, `reduced`, `off_feed` | Feed intake observation |
| `vulva_discharge` | Enum | `none`, `clear_string`, `cloudy/foul` | Approaching labor indicator |
| `user_recorded_at` | Timestamp | Dual-Timestamp Standard | Local device time |

**Indexing:** `Dexie` Compound Index: `[animal_id + log_date]` - Optimized for rendering the 21-day timeline graph instantly.

---

### 5. UI/UX: THE "MATERNITY WARD" DASHBOARD

Because we are focusing solely on the Close-Up period, the UI is conceptualized as a "Maternity Ward" or "Pre-Calving Watchlist."

#### 5.1 The "Close-Up Watchlist" Widget

- **Placement:** Prominently featured above standard herd metrics.
- **Visual Design:** A horizontal scrolling carousel of cards. Each card represents a cow in the final 21 days.
- **Data Display:** \* Massive countdown typography (e.g., **"T-Minus 8 Days"**).
  - A micro-sparkline (using `Recharts`) showing her BCS trend over the last 14 days.
  - Color coding: Background shifts from Blue (Safe) to Yellow (Action Needed) to Red (Critical ML Flag).

#### 5.2 The 3-Second Assessment Form

Farmers must not be bogged down. The daily check-in is built with unconstrained UI components (`Framer Motion` physics).

- **BCS Slider:** A massive 80dp slider with haptic feedback (`navigator.vibrate()`).
- **Visual Toggles:** Huge tap-targets for *Udder Swelling* (Yes/No) and *Discharge* (Yes/No) using SVG iconography instead of text checkboxes.

---

### 6. ON-DEVICE EDGE AI (PRE-CALVING FOCUS)

The 15MB WebGPU/WASM TensorFlow.js model is now specifically trained on *late-gestation biological collapse*.

- **Dystocia (Difficult Birth) Predictor:** If the model detects a massive BCS gain (animal getting too fat) combined with severe udder edema at Day -5, it calculates an 85% probability of Dystocia.
- **Pre-Calving Ketosis Predictor:** If the model detects `appetite_status: 'reduced'` for three consecutive days between Day -14 and Day -7, it triggers a local alert for impending Ketosis *before* the cow calves.
- **Zero Cost:** All matrix calculations run directly on the farmer's smartphone GPU. Firebase is only pinged for syncing the text payload post-calculation.

---

### 7. ZOD VALIDATION & BIOLOGICAL INTEGRITY

The schema strictly forbids impossible inputs using TypeScript inferences and `Zod`.

```typescript
const CloseUpLogSchema = z.object({
  animal_id: z.string().uuid(),
  days_to_calving: z.number().int().min(-25).max(5), // Allows 5 days past due date
  bcs_score: z.number().min(1.0).max(5.0).multipleOf(0.25).optional(),
  udder_edema: z.enum(["none", "mild", "severe"]),
  appetite_status: z.enum(["normal", "reduced", "off_feed"])
}).superRefine((data, ctx) => {
  const animalState = getXStateStatus(data.animal_id);
  // Biological Lock: Cannot log close-up data if the cow has already calved or is not pregnant
  if (animalState !== 'active_close_up') {
    ctx.addIssue({
      code: z.ZodIssueCode.custom,
      message: "Biological Conflict: Animal is not in the 21-day pre-calving window.",
    });
  }
});
```

---

### 8. INTEGRATION WITH ALERT ENGINE

- **Alert Type: Close-Up Initiation (Day -21)**
  - *Trigger:* Automatically fires 21 days before the expected calving date.
  - *Action:* Prompts the farmer to physically move the cow to the maternity pen and begin the new dietary ration.
- **Alert Type: Immediate Labor Warning**
  - *Trigger:* Farmer logs `vulva_discharge: 'clear_string'` and `appetite_status: 'reduced'` simultaneously.
  - *Action:* Triggers a high-priority push notification (bypassing silent mode if native API allows) advising the farmer to monitor for active labor within the next 24-48 hours.

**User**: Transition feed during close up period.

**Gemini**: **DAIRY SATHI - TECHNICAL SPECIFICATION DOCUMENT**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
**Document Type:** Technical Sub-System Specification
**Module:** 105.1 Close-Up Period Nutritional & Feed Transition Tracker
**Architecture Paradigm:** Unconstrained Edge Compute, Reactive Offline-First, XState Biological Finite State Machine
**Target Platform:** Progressive Web Application (PWA) / Native Android Wrapper (Jetpack Compose)
**Document Status:** PROPOSED PRODUCTION SPECIFICATION (V11.8 - Nutritional Extension)

---

### 1. EXECUTIVE SUMMARY & BIOLOGICAL CONTEXT (THE "TRANSITION DIET")

Within the isolated 21-day **Close-Up Period**, the most critical variable dictating the dam's survival and future milk production is her **nutritional transition**.

Biologically, as the calf grows exponentially in the final 3 weeks, it crushes the cow's rumen, reducing her physical capacity to eat (Dry Matter Intake drops by up to 30%). Simultaneously, her metabolic demand skyrockets. If the farmer does not switch her to a specific **Close-Up Ration** (manipulated DCAD - Dietary Cation-Anion Difference, controlled calcium, and high-bypass protein), the cow is mathematically guaranteed to suffer from Milk Fever (Hypocalcemia), Ketosis, or a Retained Placenta.

This specification details the technical implementation of tracking the **Feed Transition Event** and daily **Dry Matter Intake (DMI)** within the Close-Up Watchlist.

---

### 2. XSTATE BIOLOGICAL ACTOR (NUTRITIONAL ENFORCEMENT)

We update the `XState v5` Actor model to enforce the physical switching of the feed ration. The State Machine ensures the farmer acknowledges the dietary change.

```typescript
// XState v5 Architecture (Feed Transition Extension)
import { setup, createMachine } from 'xstate';

export const closeUpNutritionalMachine = setup({
  types: {
    context: {} as { 
      animal_id: string; 
      days_to_calving: number; 
      ration_switched: boolean;
      consecutive_low_intake_days: number;
    },
    events:
      | { type: 'CONFIRM_RATION_SWITCH' }
      | { type: 'LOG_DAILY_FEED'; intake_percentage: number }
      | { type: 'CALVING_EVENT_RECORDED' }
  },
  actions: {
    incrementLowIntake: /* ... */,
    triggerKetosisWarning: /* WebGPU inference trigger */
  }
}).createMachine({
  id: 'close_up_nutrition',
  initial: 'awaiting_ration_switch',
  states: {
    awaiting_ration_switch: {
      on: {
        CONFIRM_RATION_SWITCH: { target: 'active_close_up_feeding' }
      }
    },
    active_close_up_feeding: {
      on: {
        LOG_DAILY_FEED: {
          actions: ['recordFeedIntake', 'evaluateKetosisRisk']
        },
        CALVING_EVENT_RECORDED: { target: 'completed_successfully' }
      }
    },
    completed_successfully: { type: 'final' }
  }
});
```

---

### 3. DATABASE SCHEMA: NUTRITIONAL TRACKING EXTENSION

The `close_up_monitoring_logs` table (managed via `Dexie.js v4.0+`) is expanded to capture high-resolution feed intake data without relying on generalized "Appetite" strings.

| Field Name | Data Type | Validation / Constraints | Description |
| --- | --- | --- | --- |
| `log_id` | UUID (PK) | Auto-generated | Unique identifier |
| `animal_id` | UUID (FK) | Must exist in `animals` | Link to the pregnant dam |
| `days_to_calving` | Integer | `-21` to `+5` | The biological countdown integer |
| `ration_type` | Enum | `standard_dry`, `close_up_transition` | Tracks if the specific diet was fed |
| `target_dmi_kg` | Decimal | Calculated `~2.0% of Body Wt` | System-calculated expected intake |
| `actual_intake_pct` | Integer | `0` to `120` | Farmer logs % of provided feed eaten |
| `anionic_salts_fed` | Boolean | `true` / `false` | Critical for Milk Fever prevention |
| `user_recorded_at` | Timestamp | Dual-Timestamp Standard | Local device time |

**Compound Index:** `[animal_id + ration_type + days_to_calving]` - Enables instantaneous queries to check if a cow has been on the transition ration for the required minimum of 14 days before calving.

---

### 4. UI/UX: THE "FEED TROUGH" INTERFACE

Because farmers do not weigh un-eaten feed with a scale daily, the UI must translate visual observations into mathematical data instantly.

#### 4.1 Day -21 "Ration Switch" Gate

- When a cow hits Day -21, her profile card on the Dashboard enters a "Locked" visual state with an Orange outline.
- **Prompt:** A massive, full-width Action Card appears: *"Has \[Cow Name\] been moved to the Maternity Pen and started on the Close-Up Ration?"*
- **Action:** The user must physically drag a slider (Slide-to-Confirm pattern) to unlock the rest of the 21-day tracking features. This satisfies the `CONFIRM_RATION_SWITCH` XState event.

#### 4.2 Daily Feed Bunk Scoring (Bunk Read)

Instead of asking "How many KGs did she eat?", the app uses the industry-standard **Bunk Score System (0-4)** disguised as a highly intuitive visual component.

- **UI Component:** 5 massive, horizontally scrolling graphical cards representing the feed trough.
  - **Empty Trough (100% Intake):** "Cleaned up entirely."
  - **Crumbs Left (95% Intake):** "A few scattered handfuls."
  - **Thin Layer (75% Intake):** "Feed covering the bottom."
  - **Half Full (50% Intake):** "Barely touched."
  - **Untouched (0% Intake):** "Off feed entirely."
- **Haptics:** Selecting any intake under 75% triggers a double-vibration pulse to alert the farmer to a potential issue.

---

### 5. EDGE AI PREDICTIVE FEED MODELING (WEBGPU)

The unconstrained bundle size allows the integration of a TensorFlow.js predictive model specifically trained on **Pre-partum Dry Matter Intake (DMI) Depression**.

- **The Matrix Calculation:** The local WebGPU model constantly compares the expected natural DMI drop (cows naturally eat 30% less in the final 5 days) against the farmer's logged data.
- **Ketosis / Displaced Abomasum Predictor:**
  - *Rule:* If `actual_intake_pct` drops below 60% *before* Day -5, the animal's risk matrix for post-calving Ketosis spikes to 88%.
  - *Action:* The UI flashes a **Red Action Protocol**: *"DMI crash detected prematurely. Administer Propylene Glycol drench immediately to prevent fatty liver."*

---

### 6. ZOD VALIDATION & BUSINESS RULES

Ensuring that financial/feed tracking matches biological reality.

```typescript
const CloseUpNutritionalSchema = z.object({
  animal_id: z.string().uuid(),
  days_to_calving: z.number().int().min(-25).max(0),
  actual_intake_pct: z.number().int().min(0).max(120),
  anionic_salts_fed: z.boolean(),
}).superRefine((data, ctx) => {
  // Biological Rule: DMI should never be 100%+ on Day -1 or Day 0. 
  // If it is, the farmer is likely logging "dummy data" without checking the cow.
  if (data.days_to_calving >= -2 && data.actual_intake_pct > 95) {
    ctx.addIssue({
      code: z.ZodIssueCode.custom,
      message: "Data Quality Warning: Cows rarely eat 100% of their ration 24 hours before calving. Please physically verify the feed bunk.",
    });
  }
});
```

---

### 7. ALERT ENGINE INTEGRATION

The alert engine specifically tracks the operational execution of the feed transition.

- **Alert Type: Transition Diet Initiation (Day -21)**
  - *Trigger:* `days_to_calving === -21`
  - *Action:* Forces the "Slide-to-Confirm" UI for the Ration Switch.
  - *Priority:* Orange (Elevates to Red if ignored for 48 hours).
- **Alert Type: Anionic Salt / Mineral Mixer Reminder**
  - *Trigger:* Daily during the close-up phase if `anionic_salts_fed` was marked `false` the previous day.
  - *Action:* Pop-up notification: *"Warning: Without close-up minerals/salts, \[Cow Name\] is at high risk of sitting down (Milk Fever) at birth."*

**User**: Create two alerts for close up period. One for five days ago to remind farmer to buy close up transition feed and second alert when close up period start.

**Gemini**: To schedule these alerts accurately for you, I need to know the **Expected Calving Date** of the animal.

Once you provide the date, I will calculate the exact timeline and set up the following reminders:

1. **Buy close-up transition feed:** Scheduled for **26 days before** the expected calving date (giving you a 5-day head start before the close-up phase).
2. **Start close-up period / Switch ration:** Scheduled for **21 days before** the expected calving date.

Please let me know the expected calving date, and I'll create the alerts right away!

**User**: Create two alerts for close up period. One for five days ago to remind farmer to buy close up transition feed and second alert when close up period start.

This is new alerts feature in my app. Please write technical specifications for this feature.

**Gemini**: **DAIRY SATHI - TECHNICAL SPECIFICATION DOCUMENT**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
**Document Type:** Technical Specification & Implementation Blueprint
**Module:** 105.2 Close-Up Period Automation & Alert Engine
**Architecture Paradigm:** Unconstrained Edge Compute, WebWorker Cron Processing, XState Event Driven, Reactive Offline-First
**Target Platform:** Progressive Web Application (PWA) / Native Android Wrapper (Jetpack Compose)
**Document Status:** PROPOSED PRODUCTION SPECIFICATION (V11.9 - Alert Extension)

---

### 1. EXECUTIVE SUMMARY & OPERATIONAL CONTEXT

To successfully execute the Close-Up Nutritional Transition (Module 105.1), the farmer must have the specialized feed physically available on the farm *before* Day -21.

This specification introduces a two-stage automated alert pipeline designed to prevent logistical failure. By utilizing unconstrained client-side compute power, the application continually evaluates the `expected_calving_date` of all pregnant animals in the background and spawns sequential alerts.

1. **The Procurement Alert (Day -26):** Triggers exactly 5 days *before* the Close-Up period begins, giving the farmer a 5-day window to purchase transition feed and anionic salts.
2. **The Execution Alert (Day -21):** Triggers on the exact day the Close-Up period begins, requiring the farmer to physically switch the animal's ration and move her to the maternity pen.

---

### 2. ALERT DEFINITIONS & MATHEMATICAL TRIGGERS

Both alerts are generated dynamically on the client-side using `date-fns` for strict timezone-aware calculations, entirely bypassing Firebase Cloud Functions to maintain the "Zero Cost Forever" architecture.

#### 2.1 Alert Type A: Procurement Reminder (Buy Close-Up Feed)

- **System ID:** `ALERT_TRANSITION_FEED_PROCUREMENT`
- **Trigger Formula:** `expected_calving_date - 26 Days`
- **Priority Progression (Traffic Light System):**
  - **🟡 YELLOW (Upcoming):** Day -26 to Day -23 (Farmer has time to purchase).
  - **🟠 ORANGE (Due Today):** Day -22 (Tomorrow is the ration switch).
  - **🔴 RED (Critical):** Day -21+ (The cow has entered the close-up phase, but feed procurement was never confirmed).
- **Auto-Clear Condition:** Clears automatically when the farmer taps the quick-action button: `[Mark Feed as Purchased]`.
- **Dismissibility:** ❌ Non-dismissible. Must be completed or snoozed.

#### 2.2 Alert Type B: Execution Reminder (Start Close-Up Ration)

- **System ID:** `ALERT_CLOSE_UP_START`
- **Trigger Formula:** `expected_calving_date - 21 Days`
- **Prerequisite:** Requires the cow to have a `pd_test_result` of `Pregnant`.
- **Priority Progression:**
  - **🟠 ORANGE (Action Required):** Day -21 (The exact day to switch the feed).
  - **🔴 RED (Overdue):** Day -20 to Day 0 (Every day the cow is not on the transition diet increases Milk Fever risk).
- **Auto-Clear Condition:** Clears automatically when the `ration_switched` boolean is toggled to `true` in the `close_up_monitoring_logs` table (The "Slide-to-Confirm" UI).
- **Dismissibility:** ❌ Non-dismissible.

---

### 3. EDGE COMPUTE & BACKGROUND PROCESSING (WEBWORKER)

Because we are ignoring bundle size constraints, the alert generation logic is completely detached from the React Main Thread. It operates within a dedicated background `WebWorker`.

**The Daily Cron Cycle (Local Device):**

1. Every time the app is launched (or via Appilix background polling at 6:00 AM), the WebWorker boots up.
2. It pulls the localized `IndexedDB` table for all animals where `production_stage === 'Pregnant'`.
3. It maps a matrix calculation comparing `current_device_date` against `expected_calving_date`.
4. If a threshold (`-26` or `-21`) is crossed, it spawns an `AlertEntity` directly into Dexie 4.0.
5. Dexie's `liveQuery` instantly pushes the new alert to the React UI, triggering the Notification Bell badge to increment and pulsing the app icon.

```typescript
// WebWorker Alert Generator Logic (Conceptual)
import { differenceInDays, subDays } from 'date-fns';
import { db } from '../database/dexieStore';

self.onmessage = async () => {
  const pregnantCows = await db.animals.where('production_stage').equals('Pregnant').toArray();
  const today = new Date();

  pregnantCows.forEach(async (cow) => {
    const daysToCalving = differenceInDays(cow.expected_calving_date, today);

    // Trigger Procurement Alert
    if (daysToCalving === 26) {
      await db.alerts.put({
        alert_id: crypto.randomUUID(),
        animal_id: cow.id,
        alert_type: 'ALERT_TRANSITION_FEED_PROCUREMENT',
        priority: 'yellow',
        created_at: today,
        status: 'active'
      });
    }

    // Trigger Ration Switch Alert
    if (daysToCalving === 21) {
      await db.alerts.put({
        alert_id: crypto.randomUUID(),
        animal_id: cow.id,
        alert_type: 'ALERT_CLOSE_UP_START',
        priority: 'orange',
        created_at: today,
        status: 'active'
      });
    }
  });
};
```

---

### 4. UI/UX: ALERT CARD DESIGN (THE "FARMER NOTIFICATION")

These alerts populate in the top "Alerts & Reminders" carousel on the main Dashboard.

#### 4.1 Procurement Card UI (Day -26)

- **Visual Priority Bar:** Thick Yellow (`#FCD34D`) left border.
- **Iconography:** A prominent 🛒 (Shopping Cart) or 🌾 (Feed Bag) SVG icon.
- **Typography:** \* *Title:* "Buy Transition Feed"
  - *Body:* "\[Cow Name\] enters her close-up period in 5 days. Ensure Anionic Salts and Transition Ration are in stock."
- **Action Area (Bottom Row):**
  - `[Confirm Purchased]` - Instantly clears the alert.
  - `[Snooze 2 Days]` - Temporarily hides it.

#### 4.2 Ration Switch Card UI (Day -21)

- **Visual Priority Bar:** Thick Orange (`#F59E0B`) left border (escalating to Red tomorrow).
- **Iconography:** A 🔄 (Switch/Rotate) SVG icon.
- **Typography:** \* *Title:* "Start Close-Up Period"
  - *Body:* "Move \[Cow Name\] to the maternity pen and switch her to the Transition Diet today."
- **Action Area:**
  - `[Log Ration Switch]` - Opens the dedicated Close-Up module with the large "Slide-to-Confirm" UI.
  - `[View Protocol]` - Uses the local AI RAG database to pull up the exact feeding quantities (e.g., "Feed 2.5kg of transition concentrate...").

---

### 5. INTEGRATION WITH XSTATE (BIOLOGICAL GUARDS)

The alerts are directly tied to the `closeUpNutritionalMachine` defined in the previous module.

- **Guard 1:** If the farmer taps `[Confirm Purchased]` on the Procurement Alert, an XState event `FEED_PROCURED` is fired. If this is *not* fired by Day -21, the Ration Switch Alert will append a warning: *"⚠️ Warning: System shows feed was not purchased."*
- **Guard 2 (Abortion/Loss Override):** If the animal suffers a pregnancy loss (recorded via the Health Module) between Day -26 and Day -21, XState fires the `PREGNANCY_LOSS_RECORDED` event. This triggers a **Retroactive Cascade**, instantly destroying both of these pending/active alerts from the database to prevent the farmer from being reminded to feed a cow that is no longer pregnant.

---

### 6. NOTIFICATION DELIVERY SYSTEM (APPILIX & NATIVE APIs)

To ensure the farmer sees these alerts without needing to open the app, we utilize native device bridges.

1. **PWA App Badging:** The internal React logic calculates active alerts. Using the W3C Badging API (`navigator.setAppBadge`), the Dairy Sathi app icon on the Android home screen will display a red dot or number.
2. **Rich Push Notifications:** When the WebWorker generates the Day -26 or Day -21 alert, it hooks into the native Android notification tray.
   - The notification appears on the lock screen.
   - *Direct Actions:* The user can tap `[Mark Purchased]` directly from the Android lock screen notification. The Service Worker intercepts this action, writes it to `IndexedDB`, and syncs it to Firebase in the background without the user ever opening the app interface.

**User**: Create two alerts for close up period. One for five days ago to remind farmer to buy close up transition feed and second alert when close up period start.

Please write technical specifications for this feature.

**Gemini**: **DAIRY SATHI - TECHNICAL SPECIFICATION DOCUMENT**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
**Document Type:** Technical Sub-System Specification
**Module:** 105.2 Close-Up Period Alerting & Procurement Engine
**Architecture Paradigm:** Unconstrained Edge Compute, Offline-First Client-Side Evaluation, XState Timer Logic
**Target Platform:** Progressive Web Application (PWA) / Native Android Wrapper (Jetpack Compose)
**Document Status:** PROPOSED PRODUCTION SPECIFICATION (V11.9 - Alert Engine Extension)

---

### 1. EXECUTIVE SUMMARY & OPERATIONAL CONTEXT

In previous iterations, the Close-Up Tracker (Day -21 to Day 0) assumed the farmer already possessed the specialized transition feed on the farm. Operationally, rural supply chains require lead time. If the farmer is notified to change the diet exactly on Day -21, there is often a 3-to-5-day delay in procuring the anionic salts and specialized bypass-protein feed, compromising the biological safety window.

To eliminate this supply chain friction, the Alert Engine is being expanded with two synchronized, deterministically calculated alerts linked to the dam's **Expected Calving Date (ECD)**.

By utilizing our unconstrained architectural stack (React 19, Dexie 4.0 live queries, and XState v5 Actor models), these alerts are calculated entirely client-side without relying on Firebase cloud cron-jobs.

---

### 2. ALERT ENGINE DEFINITIONS (TECHNICAL LOGIC)

The system introduces two new distinct Alert Types to the universal 14-Type Alert Taxonomy (bringing the total tracked logic trees to 16).

#### 2.1 Alert A: Transition Feed Procurement Reminder (Day -26)

- **System ID:** `alert_type_17_procure_transition_feed`
- **Trigger Condition:** `Expected_Calving_Date - 26 Days` (exactly 5 days before the Close-Up period begins).
- **Target Audience:** The farm manager/owner responsible for purchasing.
- **Priority Escalation Matrix:**
  - **Day -26 to Day -22:** 🟡 Yellow (Upcoming / Planning).
  - **Day -21 (Close-Up Start):** 🔴 Red (Critical Failure - Diet switch is impossible without feed).
- **Dismissibility:** `true` (Requires a Mandatory Reason, e.g., "Purchased today", "Already in stock").
- **Action Routing:** Tapping the alert triggers a Quick Action modal to "Log Feed Expense" integrating directly with the Financial Ledger module.

#### 2.2 Alert B: Close-Up Ration Initiation (Day -21)

- **System ID:** `alert_type_18_initiate_close_up_diet`
- **Trigger Condition:** `Expected_Calving_Date - 21 Days` (The biological threshold).
- **Priority Escalation Matrix:**
  - **Day -21:** 🟠 Orange (Action Required Today).
  - **Day -19 & Beyond:** 🔴 Red (Critical - Animal is losing prime preparation days).
- **Dismissibility:** `false` (Cannot be dismissed. It can only be cleared by completing the `CONFIRM_RATION_SWITCH` XState event in the Maternity Ward Dashboard).
- **Action Routing:** Tapping the alert deep-links the farmer directly to the "Feed Trough" UI to confirm the animal has been moved to the maternity pen and the diet has physically changed.

---

### 3. CLIENT-SIDE COMPUTATION ENGINE (DEXIE 4.0 INTEGRATION)

To maintain absolute offline functionality, the alerts are not stored statically in the database with hardcoded dates. They are **Virtual Computed Views** generated dynamically when the application mounts or the local midnight threshold crosses.

```typescript
// Client-Side Alert Computation Logic (WebWorker Context)
import { db } from './dexie-database';
import { addDays, differenceInDays, startOfDay } from 'date-fns';

export async function computeCloseUpAlerts(farmerId: string) {
  const today = startOfDay(new Date());
  
  // 1. Fetch all pregnant animals
  const pregnantCows = await db.animals
    .where('[farmer_id+status]')
    .equals([farmerId, 'Pregnant'])
    .toArray();

  const generatedAlerts = [];

  for (const cow of pregnantCows) {
    const daysToCalving = differenceInDays(cow.expected_calving_date, today);

    // 2. Evaluate Alert A: Procurement (Day -26)
    if (daysToCalving <= 26 && daysToCalving > 21) {
       generatedAlerts.push({
         alert_type: 'procure_transition_feed',
         animal_id: cow.id,
         priority: 'yellow',
         title: `Buy Close-Up Feed for ${cow.name}`,
         message: `${cow.name} starts her close-up period in ${daysToCalving - 21} days. Secure anionic salts and transition ration now.`,
         action_type: 'LOG_PURCHASE'
       });
    }

    // 3. Evaluate Alert B: Initiation (Day -21)
    // Checks the XState context to see if the ration was already switched
    const rationSwitched = await checkRationStatus(cow.id); 
    if (daysToCalving <= 21 && daysToCalving >= 0 && !rationSwitched) {
       generatedAlerts.push({
         alert_type: 'initiate_close_up_diet',
         animal_id: cow.id,
         priority: daysToCalving <= 19 ? 'red' : 'orange',
         title: `Switch Ration for ${cow.name}`,
         message: `Move ${cow.name} to the maternity pen and begin the Close-Up transition diet immediately.`,
         action_type: 'CONFIRM_RATION_SWITCH'
       });
    }
  }
  
  // Push to local UI state via React 19 useSyncExternalStore
  return generatedAlerts;
}
```

---

### 4. XSTATE v5 TIMING INTEGRATION

The XState biological machine orchestrates the transition from standard pregnancy to the Close-Up state. We use XState's internal delayed transitions (`after`) combined with the device clock.

```typescript
export const pregnancyLifecycleMachine = setup({
  // ... types and actions
}).createMachine({
  id: 'pregnancy_lifecycle',
  initial: 'standard_gestation',
  states: {
    standard_gestation: {
      on: {
        // Triggered exactly at Day -26 by the background Sync Worker
        PROCUREMENT_WINDOW_REACHED: { 
          actions: ['spawnProcurementAlert'] 
        },
        // Triggered exactly at Day -21
        CLOSE_UP_WINDOW_REACHED: {
          target: 'active_close_up',
          actions: ['spawnRationSwitchAlert']
        }
      }
    },
    active_close_up: {
      // Governed by the Module 105.1 logic
    }
  }
});
```

---

### 5. UI/UX: ALERT SURFACING & PUSH NOTIFICATIONS

The alerts must intercept the farmer without causing alarm fatigue.

#### 5.1 Push Notification Strategies (Service Worker)

Because Firebase Cloud Messaging (FCM) is unreliable on rural 2G connections, the PWA Service Worker uses the **Web Push API / Notification API** triggered locally by the device's own internal alarm manager.

- **Notification Payload (Day -26):** "🛒 *Dairy Sathi:* \${cow.name} needs transition feed in 5 days. Tap to add to your shopping list."
- **Notification Payload (Day -21):** "⚠️ *Dairy Sathi:* Today is Day -21 for \${cow.name}. Move her to the maternity pen and switch her feed now."

#### 5.2 Dashboard Display

- These alerts populate in the **"Top 6 Urgent Alerts"** carousel on the main dashboard.
- If a farmer clicks "Resolve" on the Procurement Alert (Day -26), they are presented with a highly compressed Bottom Sheet:
  - *\[Toggle\]* "I have the feed in stock." (Dismisses alert).
  - *\[Button\]* "Record Purchase" -> Opens a pre-filled expense form (Category: Feed/Minerals, Description: "Transition Ration for \[Cow Name\]").

---

### 6. EDGE CASES & ANOMALY HANDLING

- **Date Corrections:** If the farmer updates the original Insemination (AI) date—perhaps realizing a prior record was incorrect—the `expected_calving_date` shifts. The Dexie 4.0 reactive query instantaneously recalculates `daysToCalving`. If the cow is suddenly pushed back to Day -30, both alerts instantly disappear from the dashboard until mathematically relevant again.
- **Premature Calving/Abortion:** If a `PREGNANCY_LOSS_RECORDED` or early `CALVING_EVENT_RECORDED` is triggered before Day -21, the entire `pregnancy_lifecycle` XState actor is terminated. All pending Day -26 and Day -21 alerts are mathematically wiped from the UI within `< 16ms`.
- **The "Grace Period" Bypass:** If a farmer purchases a cow that is already 10 days away from calving (Day -10), the system bypasses the Day -26 procurement alert entirely and immediately fires the Red-priority Day -21 Ration Switch alert, as the window is already dangerously narrow.

**User**: Please now write a complete final detailed technical specifications for close up period and alerts as discussed above. Don't write any code code example code snippet.

**Gemini**: **DAIRY SATHI - TECHNICAL SPECIFICATION DOCUMENT**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
**Document Type:** Final Master Technical Specification & Implementation Blueprint
**Module:** 105. Close-Up Period & Nutritional Transition Tracker
**Architecture Paradigm:** Unconstrained Edge Compute, WebGPU Predictive Modeling, Hybrid Offline-First, XState Biological Finite State Machine
**Target Platform:** Progressive Web Application (PWA) / Native Android Wrapper (Jetpack Compose)
**Document Status:** FINAL APPROVED SPECIFICATION (V11.9 - Consolidated)

---

### 1. EXECUTIVE SUMMARY & MODULE SCOPE

The **Close-Up Period Tracker** is a highly specialized, unconstrained physiological and nutritional monitoring module. Its scope is strictly mathematically isolated to the **21 days prior to an animal's Expected Calving Date (ECD) up to the exact moment of birth (Day -21 to Day 0).**

Biologically, the sudden exponential growth of the calf in the final three weeks crushes the dam's rumen, naturally depressing her Dry Matter Intake (DMI) while her metabolic energy and calcium demands skyrocket. Failure to transition the animal to a specialized Close-Up Ration (high-bypass protein, manipulated dietary cation-anion difference) during this window guarantees metabolic collapse (Milk Fever, Ketosis) at calving.

This module utilizes unconstrained client-side Edge AI and rigid state-machine logic to ensure the farmer procures the feed, physically transitions the animal, and accurately monitors daily feed intake and body condition, preventing life-threatening dystocia and metabolic diseases.

---

### 2. CORE ARCHITECTURE & UNCONSTRAINED TECHNOLOGY STACK

To achieve zero-latency offline performance and handle heavy mathematical predictive models without cloud computing costs, the module discards all bundle-size limitations, utilizing a "Best-in-Class" 2026 enterprise-grade stack.

- **Core Engine & Reactivity:** The application shell utilizes the React 19 Compiler alongside the Vite 6 Rolldown engine to seamlessly handle massive local WebAssembly binaries without memory heap crashes.
- **Biological State Management:** XState v5 (Actor Model) mathematically isolates the pregnant cow. Once she hits Day -21, she becomes an independent local actor governed by strict transition rules, preventing impossible biological overlaps.
- **Offline Database Layer:** Dexie.js v4.0 handles browser-level IndexedDB storage, using reactive "live queries" to instantly push data to the UI. For the native Android wrapper, Room Database (FTS5) bridges the local SQLite instance.
- **Edge Compute Predictive AI:** TensorFlow.js v4.17+ powered by the device's WebGPU. A 15MB pre-trained Neural Network is permanently cached by the Service Worker, running complex matrix multiplications entirely on the local device chipset to predict metabolic collapse.
- **Data Visualization & Styling:** Recharts v2.12+ computes 21-day timeline graphs in background WebWorkers to maintain 60FPS UI performance. Tailwind CSS v4 (Oxide Engine) manages instantaneous switching between High-Contrast Sunlight Mode and Red-Hue Night Vision Mode.

---

### 3. BIOLOGICAL STATE MACHINE (XSTATE V5 ACTOR LOGIC)

The lifecycle of the Close-Up period is governed by an immutable finite state machine to prevent "Garbage In, Garbage Out" data entry.

**Phase 1: Standard Gestation (Pre-Close-Up)** The animal exists in the standard pregnant state. The system silently calculates the days remaining until the Expected Calving Date.

**Phase 2: The Nutritional Gate (Awaiting Ration Switch)** Exactly at Day -21, the Actor transitions into a locked "Awaiting Ration Switch" state. The system visually locks standard tracking features for this animal until the farmer explicitly confirms that the animal has been physically moved to the maternity pen and the Close-Up diet has begun.

**Phase 3: Active Close-Up Feeding & Monitoring** Once the gate is unlocked, the system demands high-frequency daily logging. The Actor calculates feed intake percentages against Body Condition Score (BCS) drops.

**Phase 4: Terminal Exit States** The Close-Up Actor can only be destroyed and exited via two mutually exclusive biological events:

1. The farmer logs a successful Calving Event (Dam transitions to "Fresh Cow/Milking").
2. The farmer logs a Pregnancy Loss / Abortion Event (Dam transitions to "Open/Health Recovery").

---

### 4. ALERT ENGINE & PROCUREMENT LOGIC (CLIENT-SIDE VIRTUAL COMPUTATION)

Rural supply chains require lead time. The system utilizes Dexie 4.0 virtual computed views to generate procurement and operational alerts dynamically on the client device, without relying on Firebase cloud cron-jobs.

**Alert A: Transition Feed Procurement Reminder (Day -26)**

- **Trigger Mechanism:** The background sync worker identifies any animal where the difference between today and the Expected Calving Date is exactly 26 days (5 days before the Close-Up period starts).
- **Message Payload:** Instructs the farmer to purchase the Close-Up feed, anionic salts, and specific minerals required for the upcoming transition.
- **Visual Priority:** Yellow (Planning Phase).
- **Dismissibility:** Fully dismissible by providing a mandatory reason (e.g., "Purchased Today" or "Already in Inventory").
- **Quick Action:** Deep-links directly to the Financial Ledger to log the feed expense instantly.

**Alert B: Close-Up Ration Initiation & Pen Transfer (Day -21)**

- **Trigger Mechanism:** The system identifies an animal hitting the exact Day -21 threshold.
- **Message Payload:** Instructs the farmer to physically move the animal to the maternity pen and initiate the new feed ration.
- **Visual Priority:** Orange (Action Required Today). Escalates automatically to Red (Critical) if ignored by Day -19, as the biological window for dietary adjustment is closing.
- **Dismissibility:** Strictly Non-Dismissible. This alert can only be cleared by completing the "Ration Switch Confirmation" in the Maternity Ward Dashboard.

---

### 5. DATABASE SCHEMA DEFINITION

To preserve the cleanliness of the core animal table, all Close-Up specific tracking is routed to a dedicated high-frequency time-series table.

**Entity Name:** Close Up Monitoring Logs

- **Unique Identifier:** Auto-generated UUID.
- **Animal Linkage:** Foreign Key mapping directly to the pregnant Dam.
- **Biological Countdown:** An integer representing the Days to Calving (ranging from -25 to +5, allowing for slightly premature or overdue births).
- **Ration Verification:** An enumerator tracking whether the animal was fed the standard dry cow ration or the specialized close-up transition ration.
- **Target Dry Matter Intake:** A system-calculated decimal estimating the daily feed requirement based on 2% of the dam's overall body weight.
- **Actual Intake Percentage:** An integer field (0 to 120) where the farmer logs the visually observed feed consumption.
- **Body Condition Score:** A decimal field allowing values from 1.0 to 5.0 in strictly enforced 0.25 increments.
- **Udder Edema Observation:** An enumerator tracking swelling (None, Mild, Severe).
- **Vulva Discharge:** An enumerator indicating labor proximity (None, Clear String, Cloudy/Foul).
- **Timestamp Architecture:** Dual-timestamp strategy capturing both the local device time (User Recorded At) and the eventual cloud sync time (Server Normalized At) for perfect conflict resolution.

**Compound Indexing:** The local database implements a dedicated compound index matching the Animal ID, the Ration Type, and the Days to Calving to guarantee query execution in under 16 milliseconds.

---

### 6. UI/UX: THE "MATERNITY WARD" DASHBOARD & FIELD-FIRST INPUTS

The UI is optimized for a farmer standing in a dusty, sunlit environment, wearing gloves, holding a feed bucket.

**The Watchlist Carousel** A horizontally scrolling, top-level dashboard widget entirely dedicated to animals in the Day -26 to Day 0 window. It features massive countdown typography (e.g., "T-Minus 8 Days") and dynamic background colors that shift from Safe Blue to Action-Required Yellow to AI-Warning Red.

**The "Slide-to-Confirm" Gate (Day -21)** Upon opening a cow's profile on Day -21, the screen is dominated by a large, swipeable toggle. The farmer must physically drag the slider from left to right to confirm: "Yes, I have moved this cow to the maternity pen and started the Close-Up diet."

**Daily Bunk Read (Feed Intake Logging)** Farmers do not use scales to weigh leftover feed. The system translates visual observation into data via a 5-card horizontal selector using massive 80dp touch targets representing the "Bunk Score":

1. **Empty Trough:** Translates to 100% Intake.
2. **Crumbs Left:** Translates to 95% Intake.
3. **Thin Layer:** Translates to 75% Intake (Triggers mild haptic vibration).
4. **Half Full:** Translates to 50% Intake (Triggers double haptic vibration).
5. **Untouched:** Translates to 0% Intake (Off feed entirely, flashes screen Red).

**Body Condition Scoring (BCS)** A heavy, tactile horizontal slider representing a 1.0 to 5.0 scale. Every 0.25 increment movement triggers a micro-vibration using the device's native haptic API, enabling eyes-free adjustments in bright sunlight.

---

### 7. EDGE AI & WEBGPU PREDICTIVE MODELING

The unconstrained application payload includes a 15MB TensorFlow.js Neural Network operating entirely on the device's WebGPU. It executes predictive matrix calculations without ever pinging the cloud.

**Pre-Calving Ketosis Predictor** The biological reality is that all cows eat 30% less in the final 5 days of pregnancy. However, if the local ML model detects that the "Actual Intake Percentage" drops below 60% *prior* to Day -5, the algorithm mathematically flags a severe fat-mobilization event. The UI instantly outputs a Red Action Protocol advising the immediate administration of a Propylene Glycol drench to prevent Fatty Liver Disease before the cow even calves.

**Dystocia (Difficult Birth) Predictor** The ML engine continuously evaluates the trajectory of the Body Condition Score against the Udder Edema enumerator. If the engine determines the cow has gained excessive condition (becoming too fat) combined with severe udder swelling by Day -5, it calculates a high-probability Dystocia risk, alerting the farmer to secure a veterinarian on standby for the expected calving date.

---

### 8. BUSINESS LOGIC & DATA INTEGRITY VALIDATION

Client-side mathematical narrowing prevents physical impossibilities from being saved to the local database, ensuring the predictive AI is fed perfect data.

- **Chronological Lock:** The system fundamentally rejects any "Close-Up" data entry if the animal's XState Actor resolves to "Not Pregnant" or "Already Calved".
- **The Day -1 Logic Trap:** If a farmer attempts to log "100% Feed Intake" on Day -1 or Day 0, the system triggers a hard logic warning. Because cows biologically stop eating entirely right before the onset of active labor, a 100% entry indicates the farmer is likely inputting "dummy data" without physically checking the feed trough. The system demands an explicit override confirmation to proceed.
- **Timestamp Rigidity:** Validations strictly utilize UTC server-normalized time parameters, neutralizing scenarios where the farmer's offline device clock has drifted or is manually manipulated.

**User**: Now write complete detailed requirement for above features as discussed.

**Gemini**: **DAIRY SATHI - PRODUCT REQUIREMENTS DOCUMENT (PRD)**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
**Document Type:** Detailed Product Requirements Document (PRD)
**Module:** 105. Close-Up Period & Nutritional Transition Tracker
**Target Audience:** Product Managers, UX/UI Designers, and Engineering Teams
**Document Status:** FINAL APPROVED REQUIREMENTS

---

### 1. PRODUCT OVERVIEW & SCOPE

**1.1 Objective** The Close-Up Period Tracker is a specialized herd management module designed to guide the dairy farmer through the critical 21 days immediately preceding a cow or buffalo's expected calving date.

**1.2 Biological Problem Statement** In the final three weeks of pregnancy, the rapidly growing calf compresses the mother's rumen, reducing her physical ability to eat (Dry Matter Intake drops by up to 30%). Simultaneously, the mother's body begins producing colostrum, creating a massive drain on her calcium and energy reserves. If the farmer does not explicitly switch the animal to a "Close-Up Transition Diet" (featuring anionic salts and manipulated minerals), the animal is at an extreme risk of metabolic collapse at birth (Milk Fever, Ketosis, or Retained Placenta).

**1.3 Scope Boundary** This module is strictly time-boxed. It activates precisely at **Day -26** (for procurement) and ends at **Day 0** (the moment the calving event is registered). It does *not* track post-calving recovery.

---

### 2. DYNAMIC ALERTING & WORKFLOW REQUIREMENTS

The system must proactively drive farmer behavior through a synchronized, two-stage alert system based on the animal's Expected Calving Date (ECD).

**2.1 Alert A: The Procurement Reminder (Day -26)**

- **Trigger:** Automatically generated exactly 26 days before the ECD.
- **Purpose:** Rural supply chains are slow. The farmer needs a 5-day lead time to purchase specialized transition feed and anionic salts before the Close-Up period officially begins.
- **Priority Level:** Yellow (Planning).
- **User Experience:** The alert appears in the main dashboard's notification carousel.
- **Resolution:** The farmer can dismiss this alert by tapping a quick-action button indicating "Purchased" or "Already in Stock." If "Purchased" is tapped, the app must deep-link the user directly to the Financial Ledger to record the feed expense.

**2.2 Alert B: The Ration Switch & Pen Transfer (Day -21)**

- **Trigger:** Automatically generated exactly 21 days before the ECD.
- **Purpose:** Instructs the farmer to physically move the pregnant animal away from the main milking herd into a dedicated maternity pen and to begin feeding the transition ration.
- **Priority Level:** Orange (Action Required). Escalates to Red (Critical) if ignored by Day -19.
- **Resolution:** This alert is **strictly non-dismissible** via standard swipe gestures. It can only be cleared by completing the physical "Slide-to-Confirm" gate in the Maternity Ward Dashboard (detailed below).

---

### 3. USER INTERFACE (UI) & DASHBOARD REQUIREMENTS

**3.1 The "Maternity Ward" Watchlist**

- **Location:** Displayed prominently at the top of the main Animal Management screen.
- **Format:** A horizontally scrolling carousel of "Watchlist Cards."
- **Card Anatomy:** Each card represents one animal in the Day -21 to Day 0 window. It must display:
  - The animal's Name and Tag Number.
  - Massive, bold countdown typography (e.g., "T-Minus 14 Days").
  - A color-coded background indicating health status (Blue for stable, Yellow for missed feed logs, Red for AI-predicted risks).

**3.2 The Day -21 "Slide-to-Confirm" Gate**

- **Interaction Design:** When the farmer opens the profile of an animal that has just hit Day -21, the daily health tracking features must be locked.
- **The Gate:** A massive, full-width slider component dominates the screen. The text must read: *"Have you moved \[Animal Name\] to the maternity pen and started the Close-Up Ration?"*
- **Action:** The farmer must physically drag the slider thumb from left to right to unlock the tracking module. This creates a psychological commitment to the physical task.

---

### 4. FIELD-FIRST DATA ENTRY REQUIREMENTS

Farmers will use this module while standing in bright sunlight, wearing gloves, and assessing physical feed troughs. Typing numbers is strictly prohibited in this daily workflow.

**4.1 Visual Feed Bunk Scoring (Dry Matter Intake)** Instead of typing "Kilograms Eaten," the farmer will log feed intake using visual assessments (Bunk Scoring).

- **Component Design:** A selection of 5 massive, distinct, tap-friendly cards representing the physical feed trough:
  1. **Empty Trough:** Represents 100% feed consumed.
  2. **Crumbs Left:** Represents 95% consumed.
  3. **Thin Layer:** Represents 75% consumed (Device vibrates once upon selection).
  4. **Half Full:** Represents 50% consumed (Device vibrates twice).
  5. **Untouched:** Represents 0% consumed / Off-feed (Triggers immediate red warning UI).

**4.2 Tactile Body Condition Score (BCS) Slider** The farmer must track the animal's fat reserves to ensure she is not getting too thin or too fat right before labor.

- **Component Design:** A thick, horizontal slider ranging from 1.0 (Emaciated) to 5.0 (Obese) in strict 0.25 increments.
- **Haptics:** As the user drags the slider, the phone must vibrate at every 0.25 stop, allowing the farmer to adjust the score without looking at the screen in bright glare.

**4.3 Pre-Calving Vitals Toggles**

- **Udder Edema (Swelling):** Three large icon-buttons (None / Mild / Severe).
- **Vulva Discharge:** Three large icon-buttons (None / Clear String / Cloudy-Foul). Selecting "Clear String" must immediately notify the farmer that active labor will likely begin within 24 to 48 hours.

---

### 5. ON-DEVICE AI & PREDICTIVE REQUIREMENTS

The application must silently evaluate the data logged by the farmer using local device processing to predict and prevent disasters.

**5.1 Pre-Calving Ketosis Warning**

- **Requirement:** If the daily feed log shows the animal's intake drops below 60% ("Half Full" or "Untouched") for two consecutive days *prior* to Day -5, the AI must trigger a Red Medical Alert.
- **Output Action:** The system must immediately advise the farmer to administer an energy drench (e.g., Propylene Glycol) to prevent the liver from failing before the calf is born.

**5.2 Dystocia (Difficult Labor) Predictor**

- **Requirement:** The AI must track the BCS slider entries. If the animal's BCS increases significantly during the close-up period (indicating the farmer is overfeeding her) AND she presents with "Severe" Udder Edema around Day -5, the system must calculate a high risk for calving difficulty.
- **Output Action:** Advise the farmer to place a local veterinarian on standby for the expected calving date.

---

### 6. BUSINESS LOGIC & DATA INTEGRITY RULES

To maintain perfect herd records, the system must enforce strict biological boundaries.

**6.1 The "Day -1" Intake Trap**

- **Rule:** Biologically, a cow's appetite drops drastically 24 hours before calving as labor begins. If a farmer attempts to log "Empty Trough" (100% consumed) on Day -1 or Day 0, the system must pause the submission.
- **Enforcement:** An intervention dialog must appear asking, "Cows rarely finish all their feed the day before calving. Have you physically checked the trough?" The farmer must explicitly confirm the entry.

**6.2 Module Exit Conditions**

- **Rule:** The Close-Up module cannot be paused or exited manually.
- **Enforcement:** The only actions that will remove an animal from the "Maternity Ward" watchlist are:
  1. The user logs a successful "Calving Event" (moving the cow to the Milking herd).
  2. The user logs a "Pregnancy Loss / Abortion" event (moving the cow to the Health Recovery herd).

**User**: Write complete details ui for above feature.

**Gemini**: **DAIRY SATHI - UI/UX DESIGN SPECIFICATION**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)
**Document Type:** Detailed UI/UX & Component Specification
**Module:** 105. Close-Up Period & Nutritional Transition Tracker
**Design Philosophy:** "Field-First" (Gloved-hand operation, high-glare sunlight mode, zero-typing data entry)

---

### 1. DASHBOARD COMPONENT: "MATERNITY WARD" WATCHLIST

This component sits at the top of the main dashboard, immediately below the primary Alert Carousel, ensuring the farmer sees animals approaching labor immediately upon opening the app.

**1.1 Layout & Container**

- **Container:** Full-width horizontal scrolling container (`overflow-x-auto`) with hidden scrollbars.
- **Header:** Title "Maternity Watchlist" (Gujarati: મેટરનિટી લિસ્ટ) alongside a small info icon (ℹ️) and a count badge (e.g., "3 Cows").

**1.2 Watchlist Card Anatomy (per animal)**

- **Dimensions:** 160dp width x 140dp height (square-ish cards, optimized for horizontal swiping).
- **Background & Border (Semantic Status):**
  - *Safe (Day -21 to -6, stable DMI):* Solid White background, 4dp Left-Border in Primary Blue (#2563EB).
  - *Warning (Missed feed log or Day -5 to -1):* Solid White background, 4dp Left-Border in Alert Orange (#F59E0B).
  - *Critical (AI flagged health risk):* Light Red tinted background (#FEF2F2), 4dp Left-Border in Alert Red (#EF4444).
- **Card Content (Top to Bottom):**
  - **Top Row:** Circular 32x32dp Animal Avatar (or deterministic colored initials) next to the Animal Tag Number in bold, dark gray text.
  - **Middle Row (The Countdown):** A massive, 24px bold typography block displaying the countdown (e.g., **"T-Minus 12 Days"** or **"Due Today"**).
  - **Bottom Row (Micro-Chart):** A 40px high SVG sparkline (Recharts) plotting the last 7 days of Body Condition Score (BCS) to provide an instant visual trajectory of the animal's weight.

---

### 2. DAY -21 "RATION SWITCH" GATE (INTERACTIVE LOCK)

When an animal hits Day -21, the app locks her standard tracking profile to force the farmer to acknowledge the transition phase.

**2.1 The "Locked" Profile View**

- **Visual Overlay:** The standard Animal Profile screen is dimmed by a 40% white scrim.
- **Focus Card:** A massive white card elevates in the center of the screen with a 12dp shadow.
- **Illustration:** A crisp SVG illustration of a cow moving into a fenced pen with a feed trough.
- **Typography:** Bold Header: *"Time for the Close-Up Diet!"* Subtext: *"Move \[Animal Name\] to the maternity pen and begin feeding anionic salts and transition ration."*

**2.2 The "Slide-to-Confirm" Component**

- **Design:** A full-width, 80dp high horizontal track (pill-shaped) sitting at the bottom of the Focus Card.
- **The Thumb:** A 64x64dp circular button on the left side of the track containing a chevron-right icon (>>). The thumb uses Primary Action Orange to stand out.
- **Track Text:** Centered text inside the empty track reading: *"Slide to Confirm Pen Transfer"*.
- **Interaction Physics (Framer Motion):** \* As the user drags the thumb to the right, the empty track fills with Success Green (#10B981).
  - If released before 85% completion, it snaps elastically back to the left (rejected).
  - If dragged past 85%, it snaps to the end, triggers a **heavy haptic double-vibration**, transforms the chevron icon into a Checkmark (✓), and dismisses the lock overlay to reveal the active Close-Up tracking UI.

---

### 3. THE DAILY CLOSE-UP ASSESSMENT FORM (ZERO-TYPING UX)

This is the daily workflow screen. It is engineered so a farmer can complete it in under 5 seconds while holding a feed bucket in direct sunlight.

**3.1 Visual Feed Bunk Scoring (Dry Matter Intake)**

- **Label:** "How much feed is left in the trough today?" (માણ માં કેટલો ચારો બાકી છે?)
- **Component Type:** 5-Card Horizontal Segmented Control.
- **Card Design (80dp height, 70dp width):**
  1. **Empty (100% Eaten):** Icon of a sparkling clean trough. Text: "Empty".
  2. **Crumbs (95% Eaten):** Icon of a trough with a few specs. Text: "Crumbs".
  3. **Thin Layer (75% Eaten):** Icon of a shallow layer of feed. Text: "Layer".
  4. **Half Full (50% Eaten):** Icon of a half-filled trough. Text: "Half".
  5. **Untouched (0% Eaten):** Icon of a full, overflowing trough. Text: "Untouched".
- **Interaction:** Tapping a card fills it with Primary Blue and slightly scales it up (1.05x). Tapping "Half" or "Untouched" triggers a warning toast and a double-haptic vibration.

**3.2 Tactile Body Condition Score (BCS) Input**

- **Label:** "Body Condition Score (BCS)"
- **Component Type:** Thick Horizontal Slider (60dp track height for fat-finger accuracy).
- **Scale:** 1.0 (Left) to 5.0 (Right) with visible tick marks every 0.25 steps.
- **Visual Aides:** Above the left side of the slider is a minimalist SVG of a skeletal cow. Above the right side is an SVG of an obese cow. Above the center (3.0) is a perfectly conditioned cow.
- **Dynamic Readout:** As the slider moves, a massive floating tooltip directly above the thumb displays the exact number (e.g., **"3.25"**).
- **Haptics:** The device triggers a sharp, 10ms micro-vibration every time the thumb passes a 0.25 tick mark, allowing the farmer to "feel" the score without staring at the glare on the screen.

**3.3 Pre-Calving Vitals Toggles** Dropdowns are banned. We use massive segmented tap-blocks (minimum 64dp height).

- **Udder Edema (Swelling):**
  - Layout: 3 equal-width columns.
  - Labels: `[ No Swelling ]` | `[ Mild Swelling ]` | `[ Severe Swelling ]`
- **Vulva Discharge:**
  - Layout: 3 equal-width columns.
  - Labels: `[ Dry/None ]` | `[ Clear String ]` | `[ Cloudy/Foul ]`

**3.4 The Floating Action Button (Save)**

- **Placement:** Fixed bottom-right.
- **Design:** Extended FAB (Pill shaped). Orange background, White text.
- **Label:** "💾 Save Daily Log".

---

### 4. ALERT ENGINE SURFACING UI

**4.1 Procurement Alert (Day -26)**

- **Location:** Appears in the main Dashboard Alerts list.
- **Card Visuals:** Yellow left-border. Icon: A shopping cart. Text: *"Buy Transition Feed for \[Cow Name\]"*.
- **Tap Behavior:** Triggers a Bottom Sheet sliding up from the bottom.
- **Bottom Sheet UI:**
  - Title: "Procurement Action Required"
  - Subtitle: "\[Cow Name\] starts her close-up phase in 5 days. Secure anionic salts today."
  - Button 1 (Primary): "Log Feed Purchase" (Deep-links to Add Expense form, pre-filled with the category "Feed & Minerals").
  - Button 2 (Secondary): "I already have this in stock" (Dismisses the alert completely).

**4.2 AI Predictive Warning Modal (Red Alert)** If the on-device Edge AI detects a metabolic crash (e.g., Feed drops below 60% on Day -12).

- **Component Type:** Full-Screen Interruptive Modal.
- **Visuals:** The background fades to 80% Black. A pure White modal box appears in the center with a thick Red border and a pulsing Red warning triangle icon (⚠️).
- **Typography:** \* Header (Red): **"CRITICAL KETOSIS RISK DETECTED"**
  - Body (Dark Gray): *"Ganga's feed intake has crashed prematurely. This indicates severe fat mobilization."*
  - AI Recommendation Box (Light Red background): *"Administer 300ml Propylene Glycol drench immediately to protect liver function."*
- **Action:** A single, massive primary button taking up the bottom width of the modal: "Acknowledge & Treat" (Dismisses the modal and logs a health note).

---

### 5. ACCESSIBILITY & ENVIRONMENTAL THEMING

- **Sunlight Mode (Default Day):** All backgrounds are `#FFFFFF`. All text is `#111827` (Gray-900). Contrast ratios exceed 7:1. Shadows are intensified to establish depth where glare usually washes out subtle grays.
- **Night Vision Mode (Barn Use):** Toggled via OS settings or the app header. The entire UI shifts to a monochromatic red scale. Backgrounds turn `#450a0a` (Deep Red-900), text turns `#fecaca` (Red-100), and primary actions turn `#ef4444` (Bright Red-500). This prevents the screen light from dilating the farmer's pupils while doing pre-dawn barn checks.
- **Hit Areas:** Strictly enforced padding of 16px around all SVG icons to ensure a true 64x64px clickable area, guaranteeing a 99% hit rate for users operating the device with one thumb while walking.

**User**: Remove daily log , this is very much time consuming.

**Gemini**: **DAIRY SATHI - TECHNICAL SPECIFICATION DOCUMENT (REVISION)**

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion) **Document Type:** Technical Specification & Workflow Revision **Module:** 105.3 Exception-Based Close-Up Period Tracker (Frictionless Workflow) **Revision Goal:** Eliminate daily survey fatigue; Pivot to "Exception-Based" logging. **Document Status:** REVISED PRODUCTION SPECIFICATION (V11.10 - Zero-Friction Update)

---

### 1. ARCHITECTURAL PIVOT: "NO NEWS IS GOOD NEWS" (EXCEPTION-BASED TRACKING)

Based on the feedback that daily logging (Bunk Scoring and daily Body Condition Scoring) is too time-consuming for busy dairy farmers, we are fundamentally altering the architectural approach of this module.

We are moving from a **High-Frequency Time-Series Architecture** to an **Exception-Based Event Architecture**.

**The New Philosophy:** The system assumes the pregnant dam is healthy and eating her transition ration normally *unless* the farmer explicitly tells the system otherwise. The requirement for daily data entry is **completely removed**.

---

### 2. THE REVISED WORKFLOW (3-STEP MINIMALIST APPROACH)

The entire 21-day Close-Up period is now reduced to a maximum of **two mandatory interactions**, with a third optional interaction only for emergencies.

#### Step 1: Procurement Alert (Day -26) - *\[Unchanged\]*

- The system silently calculates Day -26 and alerts the farmer to buy the transition feed and anionic salts.

#### Step 2: The "Ration Switch Gate" (Day -21) - *\[Mandatory - One Time\]*

- When the cow hits 21 days before calving, the orange alert fires: *"Move \[Cow Name\] to maternity pen & start transition feed."*
- The farmer completes the massive **"Slide-to-Confirm"** UI element.
- **That is it.** Once the slider is swiped, the system records the start of the transition period and requires no further daily input.

#### Step 3: Passive Watchlist & Exception Reporting (Day -20 to Day 0)

- The cow sits on the "Maternity Watchlist" carousel at the top of the dashboard.
- Instead of a daily log, the cow's card simply shows the countdown (e.g., "T-Minus 12 Days").
- The card features a single prominent button: **\[ ⚠️ Report Issue \]**.
- If the cow is eating fine and looks normal, the farmer **does nothing**.

---

### 3. REVISED UI/UX: THE "REPORT ISSUE" QUICK-FORM

If the farmer notices the cow is sick, not eating, or showing premature labor signs, they tap the **\[ ⚠️ Report Issue \]** button on her Watchlist card. This opens a highly compressed, 3-second diagnostic form.

**The Anomaly Form (Only used when something goes wrong):**

- **Feed Intake:** Massive toggle `[ Off Feed / Barely Eating ]`
- **Physical Signs:** Toggles for `[ Severe Udder Swelling ]`, `[ Foul Discharge ]`, `[ Downer Cow (Can't Stand) ]`.
- **Save:** Tapping save immediately triggers the WebGPU Edge ML to output an emergency protocol.

---

### 4. REVISED XSTATE BIOLOGICAL MACHINE

The State Machine is vastly simplified. We remove the `LOG_DAILY_FEED` event and replace it with `LOG_HEALTH_ANOMALY`.

```typescript
// XState v5 Architecture (Exception-Based)
import { setup, createMachine } from 'xstate';

export const frictionlessCloseUpMachine = setup({
  types: {
    context: {} as { animal_id: string; days_to_calving: number },
    events:
      | { type: 'CONFIRM_RATION_SWITCH' }
      | { type: 'LOG_HEALTH_ANOMALY'; symptoms: string[] }
      | { type: 'CALVING_EVENT_RECORDED' }
  }
}).createMachine({
  id: 'close_up_tracker_minimal',
  initial: 'awaiting_ration_switch',
  states: {
    awaiting_ration_switch: {
      on: {
        CONFIRM_RATION_SWITCH: { target: 'passive_monitoring' }
      }
    },
    passive_monitoring: {
      on: {
        LOG_HEALTH_ANOMALY: { actions: 'triggerEmergencyEdgeML' },
        CALVING_EVENT_RECORDED: { target: 'completed' }
      }
    },
    completed: { type: 'final' }
  }
});
```

---

### 5. REVISED EDGE AI (EVENT-DRIVEN INSTEAD OF TREND-DRIVEN)

Because we no longer have daily data points to plot a gradual decline curve, the WebGPU AI model shifts to **Event-Driven Risk Assessment**.

- **Old Logic:** AI notices Feed Intake dropping from 100% -> 80% -> 60% over 4 days and predicts Ketosis.
- **New Logic:** The farmer taps `[ Off Feed ]` on Day -5. The Edge AI instantly calculates: *"Animal is Off Feed within 7 days of calving. 90% Probability of Pre-Partum Ketosis or Displaced Abomasum."* It immediately surfaces the Propylene Glycol drench protocol.

---

### 6. DATABASE SCHEMA REDUCTION

We no longer need the high-frequency `close_up_monitoring_logs` table.

We can completely handle this workflow using the existing core tables:

1. `animals` **table:** We update a single field `transition_diet_started_at: Timestamp` when the Day -21 slider is swiped.
2. `health_records` **table:** If the farmer taps "Report Issue," it simply generates a standard health record flagged with `is_close_up_anomaly: true`.

**Benefits of this approach:**

1. **Saves Farmer Time:** Reduces data entry from \~21 interactions per pregnant cow down to just 1 interaction.
2. **Reduces Database Bloat:** Eliminates thousands of useless rows of "Cow ate normally today" from the local IndexedDB, keeping the app ultra-fast.
3. **Maximizes Compliance:** Farmers are much more likely to use a system that only bothers them when they need to report an emergency, rather than nagging them with daily surveys.