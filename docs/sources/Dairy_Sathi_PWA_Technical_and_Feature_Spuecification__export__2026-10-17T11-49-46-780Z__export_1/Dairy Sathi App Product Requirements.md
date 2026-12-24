**User**: Given response in app technical specification document format.

Please write a complete detailed product requirement document.

**Gemini**: Here is the complete, detailed Product Requirements Document (PRD) and Technical Specification for the **Dairy Sathi** application, synthesized from the comprehensive handoff materials (up to Version 11.4.6 Complete Standalone).

---

# 📄 PRODUCT REQUIREMENTS DOCUMENT (PRD) & TECHNICAL SPECIFICATION

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી - Your Dairy Companion) **Document Version:** Final Master (Based on V11.4.6 Standalone Edition) **Target Platform:** Progressive Web Application (PWA) / Native Android Wrapper **Target Audience:** Small-to-medium dairy farmers in rural Gujarat (5-50 animals)

---

## 1. EXECUTIVE SUMMARY & PROJECT VISION

### 1.1 Project Overview

Dairy Sathi is a comprehensive, multi-lingual (Gujarati, Hindi, English), hybrid offline-first Progressive Web Application. It acts as a digital ecosystem for rural Indian dairy farmers to manage livestock, breeding cycles, health records, and finances.

### 1.2 Core Value Propositions

- **100% Offline Capability:** Daily farm operations have zero internet dependency, solving the rural connectivity problem.
- **Zero-Cost Architecture:** Designed to remain completely free for farmers forever by ruthlessly optimizing the free tiers of Firebase, Google Gemini API, and Appilix.
- **Proactive Intelligence:** Automated lifecycle tracking, breeding cycle predictions, and financial profitability insights via intelligent "Decision Support Systems" (DSS).
- **Field-First Usability:** UI/UX optimized for harsh field conditions (intense sunlight, dark barns, gloved hands, basic digital literacy).

---

## 2. TECHNICAL ARCHITECTURE

### 2.1 Technology Stack

- **Frontend Framework:** React 18.2+
- **Build Tool:** Vite 5.0+ (Optimized for PWA)
- **Styling:** Tailwind CSS 3.4+
- **State Management/Forms:** React Hook Form 7.48+ coupled with Zod for strict validation.
- **Service Worker / PWA:** Workbox 7.0
- **Deployment (Native Wrapper):** Appilix (Free Plan strategy) generating the `.apk`.

### 2.2 Storage Architecture (4-Layer System)

1. **Primary Cache (IndexedDB):** Powered by Dexie.js 3.2+. Contains 12 compound indexes and a 1GB query cache. Acts as the primary database for instant UI reads/writes (< 2 second load times).
2. **Local Settings/Auth (localStorage):** Used for encrypted auth tokens and minimal UI settings.
3. **Device Storage (Backup):** Local Android backup routing (`/storage/emulated/0/DairySathi/Backups/`).
4. **Cloud Sync (Firebase):** Ultimate cloud repository. Uses a **Device-Aware Last-Write-Wins (LWW)** conflict resolution logic with a background sync queue for intermittent 2G/3G connectivity.

### 2.3 AI & Machine Learning Integration (Zero-Cost Strategy)

Integrates Google Gemini API under strict constraints (Max 60 RPM, 1,500 RPD).

- **Multimodal Input:** Voice-first data entry with transliteration for Gujarati/Hindi.
- **OCR Pipeline:** Scans milk slips, compressing them locally by 95% before processing.
- **AI Processing Queue:** Processes complex queries silently between 2 AM and 4 AM, depositing results directly into the user's local `query_cache` for instant morning access.

---

## 3. DATABASE SCHEMA & DATA INTEGRITY

### 3.1 Core Database (v3.2.0)

The schema consists of 20 core tables (e.g., `animals`, `health_records`, `production_records`) normalized for efficiency.

### 3.2 Business Rules & Validation (Categories A-F)

A rigorous validation matrix prevents biological impossibilities and bad data entry:

- **Category A (Biological Blocks):** Hard blocks (e.g., A male animal cannot have a calving record; cannot breed a pregnant cow).
- **Category B (Date Warnings):** Gestation timeline checks.
- **Category C (Status Auto-Correct):** Cascading updates (e.g., Calving record automatically transitions a "Heifer" to a "Cow").
- **Category E (Duplicate Prevention):** Hard block + smart check for duplicate entries.

---

## 4. CORE MODULES & FEATURES

### 4.1 Animal Master (The Core Registry)

- **Identity Tracking:** Physical animal attributes, tags, and AI-suggested naming.
- **Status Management:** Active, Sold, Deceased, Transferred.
- **Quick vs. Detailed Entry:** Optional fields strategy allowing farmers to capture critical data instantly and fill details later.

### 4.2 Breeding & Lifecycle Automation

- **Heat & AI Tracking System:** Real-time logging with backwards linking and 21-day cycle predictions.
- **Pregnancy Diagnosis (PD):** Wait-time validation (e.g., PD test requires AI record 60-90 days prior).
- **Dry Period Alert System:** 3-phase automated lifecycle (Preparation → Drying Process → Dry Confirmed).

### 4.3 Health & Compliance

- **Vaccination & Deworming:** Batch operations system to update entire herds simultaneously.
- **Ethno-Veterinary Protocols (EVP):** Searchable, locally-cached knowledge base for traditional treatments (always preceded by a mandatory medical disclaimer).
- **Withdrawal Periods:** Tracks milk withdrawal logic post-medication.

### 4.4 Milk Production & Financials

- **Milk Allocation (Sold-First Method):** Farmers enter exact amounts sold to the cooperative. The system reverse-calculates total production by adding estimates for calf feeding and home consumption.
- **Milk Entry Inputs:** Manual Entry, Receipt Scanning (OCR), and SMS Paste Dialog (parses cooperative SMS texts).
- **Reporting:** 5 Financial Reports (Profit/Loss, Tax Summaries) and 5 Non-Financial Reports (Health Compliance, Breeding Timelines).

---

## 5. UI/UX & DESIGN SYSTEM (FIELD-FIRST)

The design explicitly prioritizes usability in rural environments over Silicon Valley aesthetics.

- **Sunlight Mode:** AAA contrast (7:1) utilizing pure white backgrounds and black text for 6 AM - 8 PM outdoor use.
- **Night Vision Mode:** Red monochrome interface (4-6 AM) to preserve scotopic vision in dark barns.
- **"Fat Finger" Standard:** All interactive elements (inputs, dropdowns, buttons) enforce a minimum height of **60dp** with 16dp minimum margins to accommodate dirty/gloved hands.
- **Typography & Language:** Gujarati-first layout using *Noto Sans Gujarati* for complex conjunct legibility. Fallback cascade ensures missing translations show in English rather than breaking the UI.
- **Context-Aware FAB:** Floating Action Button adapts based on the active screen (e.g., changes to "Add Milk" on production screens).

---

## 6. SECURITY & ACCESS CONTROL

### 6.1 Single-User, Multi-Device Model

- **Farm-Level Access:** One account per farm (Phone/Email/Google OAuth).
- **Unlimited Devices:** The same account can run concurrently on unlimited devices (e.g., Farmer's phone + Spouse's tablet).
- **No RBAC:** No complex role-based access controls to maximize simplicity.

---

## 7. PWA LIFECYCLE & DEPLOYMENT

### 7.1 Installation Strategy

- **Engagement Prompt:** After 3 sessions or 5 minutes of usage, the app triggers a full install dialog detailing offline benefits.
- **Home Screen Integration:** Android long-press shortcuts (e.g., "Add Animal").
- **Badge API:** App icon displays real-time counts of active alerts.

### 7.2 Versioning & Migrations

- **Semantic Versioning:** Follows `MAJOR.MINOR.PATCH`.
- **Client-Side Migrations:** Built-in schema versioning system safely upgrades IndexedDB structures across updates without data loss.