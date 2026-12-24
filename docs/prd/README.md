# Dairy Sathi (તમારા ડેરીનો સાથી) — Modular Native Android PRD & Specifications

> **Platform:** **Native Android** (`com.dairysathi.app`, Kotlin `2.5.0` + AGP `9.5.3` + Jetpack Compose BOM `2026.11.00` + Material 3 `1.5.0` + Room `2.8.5` SQLite + FTS5 + Hilt `2.61` + WorkManager `2.12.0`, SDK `26–36`, 16 KB aligned, sub-15 MB APK)  
> **Specification Version:** `v12.0-consolidated` · **Target Schema:** `v3.5.0`  
> **Structure:** **12 Domain Modules** · **63 Atomic Section/Feature Specs** · **1,688 lines** · **22,890 words** *(actual `wc -lw` across all 63 specs: `1,709` / `23,299`; untouched modules `03–06, 08, 10` carry minor pre-existing drift from `dbd6c01`)*  
> **Source Corpus:** 106 Markdown documents (`docs/sources/`, 19.48 MB / 371,721 lines, 3 full extraction sweeps)  
> **Last Updated:** 2026-12-24

Each domain module lives in its own folder with a sub-index (`README.md`) and one focused Markdown file per section/feature so engineers and AI agents load **only the exact spec they need**.

---

## 1. Domain Modules Overview

| # | Module Folder | Specs | Lines | Words |
| :-: | :--- | ---: | ---: | ---: |
| **01** | [Product Vision, Personas, Scope & ADRs](01-product-and-adrs/README.md) | 6 | 139 | 2,283 |
| **02** | [System Architecture & Native Android Stack](02-architecture-and-stack/README.md) | 6 | 223 | 2,474 |
| **03** | [Database Schema v3.5.0, Indexing & Search](03-database-schema/README.md) | 7 | 240 | 3,322 |
| **04** | [Business Rules, Constants & Validation Firewall](04-business-rules-and-validation/README.md) | 6 | 127 | 1,357 |
| **05** | [Core Operational Modules & Workflows](05-operational-modules/README.md) | 8 | 203 | 3,354 |
| **06** | [Alert Engine (23 Types), Dry Period & Workers](06-alerts-and-automation/README.md) | 4 | 97 | 1,269 |
| **07** | [Financial Core, Milk Accounting & PDF Audit](07-finance-milk-and-pdf/README.md) | 5 | 129 | 1,869 |
| **08** | [Zero-Cost AI, Voice, RAG & Medical Liability](08-ai-voice-and-safety/README.md) | 4 | 87 | 1,099 |
| **09** | [Design System, UI/UX, Wireframes & i18n](09-design-system-ux-i18n/README.md) | 5 | 118 | 1,740 |
| **10** | [Security, Sync, BYOS Storage, Backup & DPDP](10-security-sync-and-backup/README.md) | 5 | 127 | 1,365 |
| **11** | [Reports Catalog (20 Reports), Formulas & Exports](11-reports-and-exports/README.md) | 1 | 39 | 628 |
| **12** | [Android Lifecycle, NFRs, QA, Release & Glossary](12-android-nfrs-qa-and-release/README.md) | 6 | 159 | 2,130 |
| | **Total (12 Modules / 63 Feature Specs)** | **63** | **1,688** | **22,890** |

---

## 2. Complete Hierarchical Section & Feature Index

### [01. Product Vision, Personas, Scope & ADRs](01-product-and-adrs/README.md) (6 specs)
- `1.1` — [Product Identity & Mission](01-product-and-adrs/1.1-product-identity-mission.md)
- `1.2` — [Core Value Propositions](01-product-and-adrs/1.2-core-value-propositions.md)
- `1.3` — [Target Personas](01-product-and-adrs/1.3-target-personas.md)
- `1.4` — [Product Scope Boundaries](01-product-and-adrs/1.4-product-scope-boundaries.md)
- `1.5` — [Canonical Architecture Decision Records (ADRs)](01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md)
- `1.6` — [Success Metrics, Product KPIs & Farmer ROI Targets](01-product-and-adrs/1.6-success-metrics-product-kpis-farmer-roi-targets.md)

### [02. System Architecture & Native Android Stack](02-architecture-and-stack/README.md) (6 specs)
- `2.1` — [High-Level Offline-First Native Android Architecture](02-architecture-and-stack/2.1-high-level-offline-first-native-android-architecture.md)
- `2.2` — [Canonical Native Android Technology Stack Matrix](02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md)
- `2.3` — [Clean Architecture Module & Package Layout](02-architecture-and-stack/2.3-clean-architecture-module-package-layout.md)
- `2.4` — [16-Layer Dependency-Sorted Build Order](02-architecture-and-stack/2.4-16-layer-dependency-sorted-build-order.md)
- `2.5` — [Dual-Timestamp & Clock Drift Architecture](02-architecture-and-stack/2.5-dual-timestamp-clock-drift-architecture.md)
- `2.6` — [Android Manifest Permissions & Room Configuration](02-architecture-and-stack/2.6-android-manifest-permissions-room-configuration.md)

### [03. Database Schema v3.5.0, Indexing & Search](03-database-schema/README.md) (7 specs)
- `3.1` — [Naming, Common Fields & ID Conventions](03-database-schema/3.1-naming-common-fields-id-conventions.md)
- `3.2` — [Complete Schema History (`v1.0.0` → `v3.5.0`)](03-database-schema/3.2-complete-schema-history-v1-0-0-v3-5-0.md)
- `3.3` — [Core Entity Tables (21 Baseline Tables)](03-database-schema/3.3-core-entity-tables-21-baseline-tables.md)
- `3.4` — [Module & Infrastructure Tables Added in `v3.3.0`–`v3.5.0`](03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md)
- `3.5` — [`ByosMediaObject` Embedded Descriptor (`v3.5.0`)](03-database-schema/3.5-byosmediaobject-embedded-descriptor-v3-5-0.md)
- `3.6` — [Compound Indexes (20 Total — Room SQLite `@Index`)](03-database-schema/3.6-compound-indexes-20-total-room-sqlite-index.md)
- `3.7` — [Search, Query Cache & Eviction Targets](03-database-schema/3.7-search-query-cache-eviction-targets.md)

### [04. Business Rules, Constants & Validation Firewall](04-business-rules-and-validation/README.md) (6 specs)
- `4.1` — [4-Layer Validation Architecture](04-business-rules-and-validation/4.1-4-layer-validation-architecture.md)
- `4.2` — [Severity Matrix (Categories A–F)](04-business-rules-and-validation/4.2-severity-matrix-categories-a-f.md)
- `4.3` — [Immutable & Locked Fields](04-business-rules-and-validation/4.3-immutable-locked-fields.md)
- `4.4` — [Canonical Species & Biological Constants](04-business-rules-and-validation/4.4-canonical-species-biological-constants.md)
- `4.5` — [Purchased Animal Grace Period & Grandfathered Records](04-business-rules-and-validation/4.5-purchased-animal-grace-period-grandfathered-records.md)
- `4.6` — [Lifecycle Retention, Soft-Delete & Archiving](04-business-rules-and-validation/4.6-lifecycle-retention-soft-delete-archiving.md)

### [05. Core Operational Modules & Workflows](05-operational-modules/README.md) (8 specs)
- `5.1` — [Animal Master & Lifecycle Module](05-operational-modules/5.1-animal-master-lifecycle-module.md)
- `5.2` — [Breeding & Reproduction Engine](05-operational-modules/5.2-breeding-reproduction-engine.md)
- `5.3` — [Pregnancy Loss & Prolapse Management (`PLM`)](05-operational-modules/5.3-pregnancy-loss-prolapse-management-plm.md)
- `5.4` — [Close-Up Transition Period Tracker (Module `105` / `105.3` — V11.10 Authoritative)](05-operational-modules/5.4-close-up-transition-period-tracker-module-105-105-3.md)
- `5.5` — [Health, Vaccination, Deworming, Dehorning & EVP](05-operational-modules/5.5-health-vaccination-deworming-dehorning-evp.md)
- `5.6` — [Animal Insurance Module (`INS`)](05-operational-modules/5.6-animal-insurance-module-ins.md)
- `5.7` — [Extended Farm Modules (Master PRD 2 — `v3.5.0`)](05-operational-modules/5.7-extended-farm-modules-master-prd-2-v3-5-0.md)
- `5.8` — [In-Place Mock Data Generator Utility](05-operational-modules/5.8-in-place-mock-data-generator-utility.md)

### [06. Alert Engine (23 Types), Dry Period & Workers](06-alerts-and-automation/README.md) (4 specs)
- `6.1` — [Universal Alert Design Rules](06-alerts-and-automation/6.1-universal-alert-design-rules.md)
- `6.2` — [Canonical 23-Alert Taxonomy (Zero ID Collisions)](06-alerts-and-automation/6.2-canonical-23-alert-taxonomy-zero-id-collisions.md)
- `6.3` — [3-Phase Dry Period Alert State Machine (Alert 12)](06-alerts-and-automation/6.3-3-phase-dry-period-alert-state-machine-alert-12.md)
- `6.4` — [Nightly Background Automation (Android WorkManager)](06-alerts-and-automation/6.4-nightly-background-automation-android-workmanager.md)

### [07. Financial Core, Milk Accounting & PDF Audit](07-finance-milk-and-pdf/README.md) (5 specs)
- `7.1` — [Normalized Milk Production ("Sold-First" Allocation)](07-finance-milk-and-pdf/7.1-normalized-milk-production-sold-first-allocation.md)
- `7.2` — [Three Milk Entry Channels + Cooperative PDF Audit (`MILK-PDF-IMP`)](07-finance-milk-and-pdf/7.2-three-milk-entry-channels-cooperative-pdf-audit-milk.md)
- `7.3` — ["No-Wallet" Financial Core & Dynamic Categories (`v12.0` + `FIN-CAT-DYNAMIC-INGESTION`)](07-finance-milk-and-pdf/7.3-no-wallet-financial-core-dynamic-categories-v12-0-fi.md)
- `7.4` — [Complete Financial Category Taxonomy (`12 Expense / 7 Income / 5 Debt-Loan`)](07-finance-milk-and-pdf/7.4-complete-financial-category-taxonomy-12-expense-7-in.md)
- `7.5` — [Canonical 9 Auto-Creation Financial Triggers](07-finance-milk-and-pdf/7.5-canonical-9-auto-creation-financial-triggers.md)

### [08. Zero-Cost AI, Voice, RAG & Medical Liability](08-ai-voice-and-safety/README.md) (4 specs)
- `8.1` — [Free-Tier Reality & Quota Guardrails](08-ai-voice-and-safety/8.1-free-tier-reality-quota-guardrails.md)
- `8.2` — [4-Tier Priority Queue & Fair-Share Scheduler](08-ai-voice-and-safety/8.2-4-tier-priority-queue-fair-share-scheduler.md)
- `8.3` — [Context Pre-Processing (97% Token Reduction) & RAG](08-ai-voice-and-safety/8.3-context-pre-processing-97-token-reduction-rag.md)
- `8.4` — [Native Multilingual, Privacy Anonymization & Medical Liability](08-ai-voice-and-safety/8.4-native-multilingual-privacy-anonymization-medical-li.md)

### [09. Design System, UI/UX, Wireframes & i18n](09-design-system-ux-i18n/README.md) (5 specs)
- `9.1` — [Color Tokens & Dual Theme Modes (`DESIGN_SYSTEM.md` v1.0 — ADR-06)](09-design-system-ux-i18n/9.1-color-tokens-dual-theme-modes-design-system-md-v1-0.md)
- `9.2` — [Typography, Spacing, Ergonomics & Motion](09-design-system-ux-i18n/9.2-typography-spacing-ergonomics-motion.md)
- `9.3` — [Application Shell, Action Separation & `<AnimalSelect />`](09-design-system-ux-i18n/9.3-application-shell-action-separation-animalselect.md)
- `9.4` — [UX State Machines, Sync Indicators, Toasts & Empty States](09-design-system-ux-i18n/9.4-ux-state-machines-sync-indicators-toasts-empty-state.md)
- `9.5` — [Internationalization (i18n) Architecture](09-design-system-ux-i18n/9.5-internationalization-i18n-architecture.md)

### [10. Security, Sync, BYOS Storage, Backup & DPDP](10-security-sync-and-backup/README.md) (5 specs)
- `10.1` — [Access Model, Sessions & Critical Action Protection](10-security-sync-and-backup/10.1-access-model-sessions-critical-action-protection.md)
- `10.2` — [Encryption & Corrected Firestore / Storage Rules](10-security-sync-and-backup/10.2-encryption-corrected-firestore-storage-rules.md)
- `10.3` — [Adaptive Multi-Device Sync Engine](10-security-sync-and-backup/10.3-adaptive-multi-device-sync-engine.md)
- `10.4` — [Zero-Cost Firebase Optimization & BYOS v3.5.0 Media Vault](10-security-sync-and-backup/10.4-zero-cost-firebase-optimization-byos-v3-5-0-media-va.md)
- `10.5` — [India DPDP Act & GDPR Compliance](10-security-sync-and-backup/10.5-india-dpdp-act-gdpr-compliance.md)

### [11. Reports Catalog (20 Reports), Formulas & Exports](11-reports-and-exports/README.md) (1 spec)
- `11.1` — [Reports Catalog (20 Reports), Formulas & Exports](11-reports-and-exports/11.1-reports-catalog-20-reports-formulas-exports.md)

### [12. Android Lifecycle, NFRs, QA, Release & Glossary](12-android-nfrs-qa-and-release/README.md) (6 specs)
- `12.1` — [Android App Lifecycle, Shortcuts & OTA Update Strategy](12-android-nfrs-qa-and-release/12.1-android-app-lifecycle-shortcuts-ota-update-strategy.md)
- `12.2` — [Non-Functional Requirements & Performance SLAs](12-android-nfrs-qa-and-release/12.2-non-functional-requirements-performance-slas.md)
- `12.3` — [Automated QA, Chaos Engineering & Village Beta Gates](12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md)
- `12.4` — [Distribution, Signing, Monitoring, Scaling & Support SLAs](12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md)
- `12.5` — [18 Universal Settings Categories](12-android-nfrs-qa-and-release/12.5-18-universal-settings-categories.md)
- `12.6` — [Domain Glossary](12-android-nfrs-qa-and-release/12.6-domain-glossary.md)
---

## 3. Role-Based Reading Paths

- **Product / Domain:** `01` → `04` → `05` → `06` → `07` → `11`
- **Android UI / Compose / UX:** `02` → `09` → `05` → `07` → `12`
- **Room DB / Sync / Security / DPDP:** `03` → `04` → `10` → `06`
- **AI / Voice / Zero-Cost Engineering:** `08` → `02` → `10` → `12`
- **QA / Release / Launch:** `12` → `04` → `06` → [IMPLEMENTATION_ROADMAP.md](../plan/IMPLEMENTATION_ROADMAP.md)

---

## 4. Companion Documents

- **[SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md](SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md)** — Complete 106/106 file register + 24-row Conflict Resolution Register.
- **[IMPLEMENTATION_ROADMAP.md](../plan/IMPLEMENTATION_ROADMAP.md)** — Unified 50-Phase / 300-Step Native Android roadmap (incl. Phases 13–25).
- **[PRD_TSD_SYNTHESIS_PLAN.md](../plan/PRD_TSD_SYNTHESIS_PLAN.md)** — Synthesis execution record.
- **[CONTEXT_LEDGER.md](../../CONTEXT_LEDGER.md)** — Anchored invariants ledger for agent sessions.
- **Known Source PRD Errata (normalized in plan):** See [`implementation-plan/README.md` §8](../plan/implementation-plan/README.md#8-source-prd-errata-noted-during-plan-synthesis--open-v11-items) (`"JS/TS"` in `1.2`, `"250 Steps"` in `1.5` ADR-10, `"Zod + RHF"` in `4.1`).
