**APPLICATION TECHNICAL SPECIFICATION DOCUMENT** **Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion) **Document Type:** Final Master PWA Architecture & Technical Blueprint **Target Platform:** Progressive Web Application (PWA) & Appilix Native Wrapper **Architecture Paradigm:** "Reasonable Freedom" Enterprise PWA (< 3.0 MB Budget), Hybrid Offline-First, Cloud-Offloaded Edge AI **Status:** Definitve Default for Future Development (2026 Standards)

## 1. EXECUTIVE SUMMARY & ARCHITECTURAL PARADIGM

This document serves as the definitive Master Technical Specification for the Dairy Sathi Progressive Web Application (PWA). It adopts the **"Pragmatic Enterprise PWA"** architecture, establishing a strict but accommodating **< 3.0 MB (Gzipped) initial payload budget**. This architecture guarantees sub-3-second load times on rural 3G networks and prevents Out-Of-Memory (OOM) crashes on budget Android devices (3GB-4GB RAM), while granting developers the freedom to utilize robust, mathematically rigorous libraries for biological validation, offline data grids, and fluid UI animations. The application operates on a **Local-First Authority** model. The local device database is the absolute source of truth for the user interface, resulting in zero network latency during daily farm operations. The cloud acts strictly as a background synchronization relay and an intensive compute offload for Artificial Intelligence.

## 2. BUILD ENGINE & CORE FRAMEWORK (2026 STACK)

The foundation of the PWA abandons legacy bundlers in favor of Rust-compiled toolchains and modern concurrent rendering.

- **Core UI Library:** **React 19.0+ Stable**
  - *Implementation:* Utilizes the **React Compiler** to automatically memoize components, completely eliminating the developer overhead of useMemo and useCallback. This guarantees 60fps scrolling on low-end devices without manual optimization boilerplate.
  - *Transitions:* Leverages the React 19 *Actions API* combined with useOptimistic for seamless, non-blocking UI updates when a farmer saves an offline record.
- **Compilation Engine:** **Vite 8.0+ powered by Rolldown**
  - *Implementation:* Replaces Rollup/Webpack with the Rust-based Rolldown engine. Delivers instant Hot Module Replacement (HMR) and performs hyper-aggressive dead-code elimination (tree-shaking) to strictly enforce the 3.0 MB production bundle limit.
- **Type System:** **TypeScript 5.9+ (Strict Mode)**
  - *Implementation:* Absolute type-narrowing across the entire repository. Interfaces map 1:1 with the v3.2.0 database schema, ensuring impossible states cannot be compiled.

## 3. STATE MANAGEMENT & DATA FLOW PIPELINE

Dairy Sathi's biological validation requirements (e.g., locking out milk production for a cow in a "Dry Period") require absolute state predictability.

- **Global Ephemeral State:** **Zustand (v5.0+)**
  - *Usage:* Replaces the React Context API. Manages lightweight, non-persistent session data such as the active language dictionary (Gujarati/Hindi), the active visual theme (Sunlight/Night Vision), and the Side Drawer open/closed state.
- **Asynchronous & Server State:** **TanStack Query (React Query v5.0+)**
  - *Usage:* The backbone of the background synchronization engine. It hooks directly into the local IndexedDB to manage query caching, garbage collection, and the intelligent queuing of offline mutations.
- **Form Engine:** **React Hook Form (v7.80+)**
  - *Usage:* Manages all 40+ complex data entry scenarios using an uncontrolled input architecture to prevent keystroke UI jank.
- **Mathematical Schema Validation:** **Zod (v4.4+)**
  - *Usage:* Enforces the "Category A-F Validation Matrix" entirely on the client side. Zod physically blocks mathematically or biologically invalid entries (e.g., logging a calving event for an animal tagged as "Male") before it ever hits the local database.

## 4. UI, STYLING & INTERACTION LAYER ("FIELD-FIRST" DESIGN)

The UI layer is engineered for extreme rural environments: bright midday sun, dark barns, and gloved hands.

- **Styling Engine:** **Tailwind CSS (v4.0+)**
  - *Implementation:* CSS-first configuration using native @theme CSS variables. It drives the High-Contrast (7:1) "Sunlight Mode" and the red-monochrome "Night Vision Mode" to preserve scotopic vision in dark barns.
- **Component Architecture:** **Radix Primitives / Shadcn UI**
  - *Implementation:* Unstyled, highly accessible (a11y) base components mapped with Tailwind. This ensures screen-reader compatibility and perfect ARIA labeling.
- **Touch Ergonomics:** **The 60dp Standard**
  - *Implementation:* All touch targets (buttons, inputs, dropdowns) are strictly enforced at a minimum height and width of 60dp, allowing operation by farmers wearing gloves.
- **Animation Engine:** **Framer Motion (v11+)**
  - *Implementation:* Provides hardware-accelerated, native-feeling gestures, such as swipe-to-dismiss for the 14 types of Farm Alerts and fluid Bottom Sheet interactions.
- **Iconography:** **Lucide React (v0.400+)** (Strictly tree-shaken SVG imports).
- **Data Visualization:** **Recharts (v2.12+)** for interactive SVG lactation curves.

## 5. LOCAL PERSISTENCE & OFFLINE ENGINE

The application functions completely independently of an internet connection.

- **Primary Offline Database:** **Dexie.js (v4.4+) over IndexedDB**
  - *Implementation:* Implements the fully normalized Dairy Sathi Database Schema (v3.2.0) across 20+ tables. Utilizes dexie-react-hooks to bind directly to the UI, meaning the screen updates instantly when background data arrives. Handles 10,000+ local records with sub-50ms query times.
- **In-Memory Client Search:** **Orama Search (v2.0+)**
  - *Implementation:* A next-generation, edge-optimized full-text search engine. It pre-loads phonetic dictionaries and Gujarati-to-English transliteration maps into the browser RAM. A user typing "Ganga" on an English keyboard will instantly query and match "ગંગા" in the offline database.
- **On-Device PDF Rendering:** **react-pdf/renderer (v3.1+)**
  - *Implementation:* Generates complex Gujarati financial statements and KCC Loan reports entirely using client-side CPU, outputting a downloadable Blob without server interaction.

## 6. PWA LIFECYCLE, SYNC & SERVICE WORKERS

This layer transforms the web codebase into a resilient, installable application.

- **Service Worker Engine:** **Workbox (v7.3+)**
  - *Implementation:* Employs a Stale-While-Revalidate strategy for the App Shell. Intercepts offline network errors and routes mutations to an outbound sync\_queue table in Dexie.js.
- **Conflict Resolution Engine:** **Dual-Timestamp Last-Write-Wins (LWW)**
  - *Implementation:* To support Single-User, Multi-Device (SUMD) operations, every database row contains a user\_recorded\_at (local device time) and server\_normalized\_at (Firebase cloud time) stamp. This cleanly merges offline edits made on different devices simultaneously.
- **App Manifest & Native Integrations:**
  - *W3C Badging API:* Displays a red notification dot on the Android home screen icon corresponding to critical pending farm alerts.
  - *App Shortcuts:* Defines static long-press OS shortcuts for "Add Animal" and "Record Milk".
- **Update Strategy:** A 3-tier update protocol (Optional, Recommended, Critical) utilizing the Service Worker skipWaiting command to forcefully eject old browser caches during critical version migrations.

## 7. CLOUD RELAY & HYBRID AI INFRASTRUCTURE

To stay under the 3.0 MB bundle size and prevent draining budget Android batteries, massive AI processing is offloaded, while data transfer is ruthlessly minimized.

- **Cloud Ledger & Auth:** **Firebase v11+ (Modular SDK)**
  - *Firestore:* NoSQL real-time relay for the offline databases.
  - *Firebase Auth:* Secure Phone OTP validation and Google OAuth.
  - *Firebase Storage:* Blob storage for receipts and animal imagery.
  - *Cloud Functions:* Node.js 22 LTS microservices for data anonymization, nightly audits, and routing API calls.
- **AI Tier (Decision Support System):** **Google Gemini 1.5 Flash/Pro API**
  - *RAG Diagnostics:* The PWA complies offline animal health history into a highly compressed JSON prompt. Cloud Functions inject Ethno-Veterinary Practices (EVP) context, ping Gemini, and return native Gujarati advice to the farmer.
- **Multimodal Optimization (Pre-Processing):**
  - *Image Compression:* When a farmer photographs a physical milk slip for OCR, the PWA intercepts the massive 5MB camera file, utilizes the native HTML5 <canvas> API to resize, greyscale, and compress it down to \~150KB WebP *before* uploading to Gemini Vision, saving significant rural bandwidth.
  - *Voice-to-Text:* Bypasses heavy WASM models in favor of the OS-native Web Speech API / Android SpeechRecognizer for zero-cost, offline-capable Gujarati dictation.

## 8. DEPLOYMENT & WRAPPER ARCHITECTURE

- **PWA Hosting:** Deployed to Firebase Hosting with global Edge CDN distribution, utilizing HTTP/3 and Brotli compression.
- **Native Android Wrapper:** Processed via **Appilix** (or equivalent Trusted Web Activity wrapper) to generate a < 30 MB APK file. This bypasses the Google Play Store entirely, allowing farmers to distribute the application peer-to-peer in remote villages via WhatsApp and Bluetooth sharing.