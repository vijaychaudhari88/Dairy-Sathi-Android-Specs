**User**: Given response in app technical specification document format.

Read, analyse and understand attached document.

**Gemini**:

# DAIRY SATHI - TECHNICAL SPECIFICATION DOCUMENT

**Document Version:** V11.4.6 (Complete Standalone Edition) **Status:** Production Ready **Target Audience:** Development, QA, and Product Teams **Client Target:** Small-to-medium dairy farmers in rural Gujarat (5-50 animals)

---

## 1. Executive Summary & Product Vision

**Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion)** is a multi-lingual (Gujarati, Hindi, English), hybrid, offline-first Progressive Web Application (PWA). It acts as a comprehensive, zero-cost digital ecosystem to manage livestock, breeding, health, and finances.

**Core Value Propositions:**

- **Zero-Cost Architecture:** Leverages free tiers of Firebase, Google Gemini API, and Appilix indefinitely.
- **100% Offline Capability:** Daily farm operations have zero internet dependency.
- **Field-First Usability:** Optimized for rural Indian environments, low digital literacy, and field conditions (sunlight, gloved hands).
- **Proactive Intelligence:** Automated lifecycle tracking, breeding cycle predictions, and financial profitability insights.

---

## 2. System Architecture & Tech Stack

**Architecture Type:** Hybrid Offline-First PWA wrapped as a Native Android App.

### 2.1 Frontend Framework

- **Core:** React 18.2+
- **Build Tool:** Vite 5.0+ (Optimized for PWA builds)
- **Styling:** Tailwind CSS 3.4+
- **Routing:** React Router 6.20+
- **Forms & Validation:** React Hook Form 7.48+ coupled with Zod (for strict business logic validation)
- **PWA Management:** Workbox 7.0+ (Service worker management, caching)

### 2.2 Backend & Cloud Infrastructure (Firebase Free Tier)

- **Database:** Firebase Firestore (NoSQL cloud syncing)
- **Authentication:** Firebase Auth (Single-User, Multi-Device model using Phone Auth)
- **Storage:** Firebase Storage (For photos and OCR receipts with client-side 95% compression before upload)
- **Serverless Logic:** Firebase Cloud Functions (Node.js v18+)
- **Hosting/CDN:** Firebase Hosting

### 2.3 Local Storage Strategy (4-Layer System)

- **Primary Cache:** IndexedDB via Dexie.js 3.2+ (1GB query cache, 12 compound indexes). Acts as the primary database for instant UI reads/writes.
- **Settings/Auth:** `localStorage` for encrypted tokens and minimal UI settings.
- **Device Storage:** Local Android backup routing (`/storage/emulated/0/DairySathi/Backups/`).
- **Cloud Repository:** Firebase acts as the ultimate truth when connectivity is restored.

### 2.4 Sync & Conflict Resolution

- **Strategy:** "Device-Aware Last-Write-Wins" (LWW) utilizing dual timestamps.
- **Mechanism:** Background sync queue handles intermittent 2G/3G connectivity seamlessly.

---

## 3. Core Modules & Features

### 3.1 Animal Management (The Source of Truth)

- **Classification:** Strict hierarchy defined by Species (Bovine/Bubaline), Gender, Age, and Production Status.
- **Lifecycle Automations:** Automatic stage transitions (e.g., Heifer to Cow post-calving).
- **Identification:** Tag numbers, names (with AI phonetic search/transliteration), and photo avatars.

### 3.2 Breeding & Health Intelligence

- **Breeding Cycle:** Tracks Heat, Artificial Insemination (AI), Pregnancy Detection (PD), and Calving. Includes predictive cycle mapping and AI-to-heat backward linking.
- **Health Compliance:** Tracks Vaccinations, Deworming, and Treatments. Generates a 0-100 "Health Score".
- **Alert Engine:** 14 dismissible alert types (e.g., Dry Period 3-phase alerts, Vaccination due). Vaccinations feature a unique "permanently dismissible" state logged in a dismiss archive.

### 3.3 Milk Recording & Financials

- **Milk Entry Methods:** 1. Manual Quick Entry 2. OCR Receipt Scanning (Client-side extraction) 3. SMS Parsing.
- **Allocation System:** "Sold-First" method separating production records from financial sales.
- **Financial Ledger:** Tracks income and operational expenses (100+ categories). Auto-generates linked transactions (e.g., recording a vaccination automatically adds a veterinary expense).
- **Reports:** Monthly P&L, Animal Profitability, Breeding Timelines, and Annual Summary for KCC Loans/Tax.

---

## 4. AI & Machine Learning Integration (Gemini API)

Dairy Sathi integrates a Retrieval-Augmented Generation (RAG) system to act as a Decision Support System (DSS):

- **Multimodal Input:** Voice-first data entry with transliteration for Gujarati/Hindi.
- **OCR Engine:** Scans milk slips and compresses them by 95% locally.
- **Ethno-Veterinary Protocols (EVP):** Searchable, locally-cached knowledge base for traditional treatments.
- **Context-Aware Assistant:** Grounded in the farmer's local IndexedDB data to provide personalized insights.

---

## 5. UI/UX & Design System (Field-First)

Built strictly for rural farm conditions.

- **Display Modes:**
  - *Sunlight Mode:* AAA contrast (7:1) pure white backgrounds and black text for 6 AM - 8 PM outdoor use.
  - *Night Vision Mode:* Red monochrome interface (4-6 AM) to preserve scotopic vision in dark barns.
- **Typography:** `Noto Sans Gujarati` prioritized for legibility of complex conjuncts. Indian formatting enforced (Lakhs over Thousands; DD/MM/YYYY).
- **Touch Ergonomics:** "Fat Finger" Standard enforcing a minimum **60dp** vertical height for interactive elements to accommodate gloved/dirty hands.
- **Honest Offline UX:** Clear indicators of sync status. Dynamic AI assistance falls back to rule-based static calculators when entirely offline.

---

## 6. Data Integrity & Validation Matrix

To prevent biological impossibilities and user error, a 6-category validation matrix is enforced via Zod on the client side:

- **Category A-F Rules:** Validates logic like "Male animals cannot have a calving record", "Cannot breed a pregnant cow", or preventing duplicate tag numbers.
- **Purchased Animal Grace Period:** Handles missing historical data for newly bought mature cows.

---

## 7. Deployment Strategy

- **PWA Delivery:** Installed directly via browser with Service Workers caching all static assets for sub-2-second offline loads.
- **Native Wrapper:** Appilix Free Plan used to wrap the PWA into a `.apk` file for easy sharing via WhatsApp or Bluetooth in rural areas.
- **Versioning/Updates:** 3-Tier update strategy (Optional, Recommended, Critical). Database schema versioning (currently v3.2.0) with automated data migration layers.