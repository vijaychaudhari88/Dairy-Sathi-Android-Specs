# Module 05 — Core Operational Modules & Workflows

> **Breadcrumb:** [Master Index](../README.md) / **Module 05**  
> **Sections:** **8** feature specs · **Lines:** 203 · **Words:** 3,605  
> **Companion:** [Source Coverage Matrix](../SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md) · [Roadmap](../../plan/IMPLEMENTATION_ROADMAP.md)

---

Every major operational form supports **Quick Entry** (minimum required fields for `<10 s` rural entry) and **Detailed Entry** (full veterinary/traceability fields), controlled globally via `user_preferences.form_entry_mode` and locally via a segmented toggle. Unsaved forms auto-save to `form_drafts` (`1,000 ms` debounce + `30 s` interval, 7-day TTL).

---

## Section / Feature Index

| Section | Specification File | Lines | Words |
| :-: | :--- | ---: | ---: |
| **5.1** | [Animal Master & Lifecycle Module](5.1-animal-master-lifecycle-module.md) | 34 | 542 |
| **5.2** | [Breeding & Reproduction Engine](5.2-breeding-reproduction-engine.md) | 40 | 683 |
| **5.3** | [Pregnancy Loss & Prolapse Management (`PLM`)](5.3-pregnancy-loss-prolapse-management-plm.md) | 21 | 385 |
| **5.4** | [Close-Up Transition Period Tracker (Module `105` / `105.3` — V11.10 Authoritative)](5.4-close-up-transition-period-tracker-module-105-105-3.md) | 21 | 299 |
| **5.5** | [Health, Vaccination, Deworming, Dehorning & EVP](5.5-health-vaccination-deworming-dehorning-evp.md) | 29 | 772 |
| **5.6** | [Animal Insurance Module (`INS`)](5.6-animal-insurance-module-ins.md) | 19 | 266 |
| **5.7** | [Extended Farm Modules (Master PRD 2 — `v3.5.0`)](5.7-extended-farm-modules-master-prd-2-v3-5-0.md) | 21 | 358 |
| **5.8** | [In-Place Mock Data Generator Utility](5.8-in-place-mock-data-generator-utility.md) | 18 | 300 |

---

| Previous Module | Master Index | Next Module |
| :--- | :---: | ---: |
| [← 04-business-rules-and-validation](../04-business-rules-and-validation/README.md) | [docs/prd Index](../README.md) | [06-alerts-and-automation →](../06-alerts-and-automation/README.md) |
