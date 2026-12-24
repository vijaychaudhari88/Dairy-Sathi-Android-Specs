# Track 09 — Bento Dashboard, Charts, 20 Reports, 18 Settings, i18n/A11y & Automated QA (Phases 41–45 · Steps 241–270)

> **Master Plan:** [Implementation Plan Index](README.md) · **Previous:** [← Track 08](track-08-phases-36-40-alerts-workers-ai-byok.md) · **Next:** [Track 10: R8, Chaos, Play/OTA, Village Beta & Launch →](track-10-phases-46-50-beta-release-launch.md)  
> **Architecture Layers (`2.4`):** Layer 15 + Automated QA Gate · **Specs Covered:** `1.6` (KPI hooks), `9.2`–`9.5`, `11.1`, `12.3` (unit/UI/CI), `12.5`  
> **Exit Milestone:** Complete Bento Dashboard + Vico charts, ALL **20 deterministic reports** w/ offline Gujarati `PdfDocument` & WhatsApp `ACTION_SEND`, ALL **18 Universal Settings categories** + Data Health & trilingual Help, `~2,000+` key trilingual i18n parity & WCAG AAA / `60dp` A11y polish, and full automated Unit/Migration/Compose UI CI suite.

---

## Phase 41 — Bento Dashboard, Fertility Matrix & Vico Visualizations

- **Track:** 09 · **Layer:** Layer 15 · **Depends On:** Phase 22, Phase 25–31, Phase 33, Phase 37 · **Unlocks:** Phases 42, 44, 46  
- **Parallelizable With:** Phase 42, Phase 43 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`9.2`](../../prd/09-design-system-ux-i18n/9.2-typography-spacing-ergonomics-motion.md), [`9.3`](../../prd/09-design-system-ux-i18n/9.3-application-shell-action-separation-animalselect.md), [`9.4`](../../prd/09-design-system-ux-i18n/9.4-ux-state-machines-sync-indicators-toasts-empty-state.md), [`2.2`](../../prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md)  
- **Primary Packages:** `presentation/features/dashboard/`, `presentation/components/charts/`

**Objective:** Build the sunlit-legible Bento Dashboard (Big 4 summary KPIs, **3×2 tappable Fertility Matrix**, Close-Up Watchlist Carousel, Data Health Ribbon, live Alert preview slider `3–10` default `6`, Compact mode `−30%` spacing, min `2` visible sections) backed by `query_cache` (`5 min` TTL) and hardware-accelerated Vico charts.

### Steps 241–246

- **Step 241 — Implement `DashboardAggregatorUseCase.kt` (`query_cache` 5-min TTL)**
  - **Action:** Compute in pure Kotlin (backed by `QueryCacheManager` `5 min` TTL, invalidated automatically on any write!): Big 4 counts (**Total Active, In Milk, Heifers/Calves, Tasks Due**), **3×2 Fertility Matrix** (**Pregnant, Dry, In Heat, Bred/Pending, Post-Partum, Non-Cycling**), active Close-Up cohort, active Alerts (top N from `dashboard_alert_preview_count` `3..10`), Data Health summary (`incomplete_records_queue` + `sync_conflicts_queue` + stale backup `>7d`), and 6-mo milk/profit chart snapshots.
  - **Target Path(s):** `domain/usecase/dashboard/DashboardAggregatorUseCase.kt`
  - **Depends On:** Step 059, Step 078, Step 222
  - **Acceptance Check:** Warm cache returns dashboard snapshot in `<20ms`; cold query across 300 animals completes `<200ms`.

- **Step 242 — Build Big 4 Summary Cards & Tappable 3×2 Fertility Matrix**
  - **Action:** Render high-contrast `DairyCard` bento grid (`1-col` Compact, `2-col` Medium, `3-col` Expanded tablet per `9.2`). Tapping any Big 4 or Fertility Matrix cell navigates straight to filtered `Animals` or `Alerts` view (`≥60.dp` height, `Roboto Mono` numerals, `12.dp` colored dots). New-user state renders Empty State #4 (`Add First Animal` / `Import data`).
  - **Target Path(s):** `presentation/features/dashboard/DashboardScreen.kt`, `presentation/features/dashboard/DashboardBentoCards.kt`, `presentation/features/dashboard/DashboardViewModel.kt`
  - **Depends On:** Step 124, Step 129, Step 241
  - **Acceptance Check:** Compose test confirms tapping `Pregnant` matrix tile routes to `/animals?filter=Pregnant` and empty farm shows Empty State #4.

- **Step 243 — Embed Close-Up Watchlist Carousel, Alert Preview & Data Health Ribbon**
  - **Action:** Mount reusable `CloseUpCarousel` (`Phase 29`, hidden gracefully when 0 animals within Day −26..0), top-N Alert preview (`3..10`, default `6`, tapping jumps to Alert action), and amber/red **Data Health Ribbon** (appears when Day-7 frozen conflict, failed manual-review sync, `>7d` stale backup, or unresolved `incomplete_records_queue` exists).
  - **Target Path(s):** `presentation/features/dashboard/DashboardSections.kt`
  - **Depends On:** Step 172, Step 214, Step 242
  - **Acceptance Check:** Changing preview slider in prefs from `6` to `3` limits visible alerts immediately; Day-7 conflict lights ribbon red.

- **Step 244 — Implement Dashboard Customization (Compact `−30%` & Min 2 Visible Sections)**
  - **Action:** Build quick customization sheet toggled from Dashboard: toggle section visibility (**enforcing minimum `2` visible sections** per `9.3`!), reorder sections, **Compact Mode (`−30%` vertical padding/spacing)**, and alert preview slider (`3–10`). Persist in `UserPreferencesStore`.
  - **Target Path(s):** `presentation/features/dashboard/DashboardCustomizeSheet.kt`
  - **Depends On:** Step 061, Step 242
  - **Acceptance Check:** Attempting to hide the 2nd-to-last visible section disables toggle with clear hint; Compact Mode reduces spacer height by exact `30%`.

- **Step 245 — Build Reusable Vico Chart Components (Night Vision Safe!)**
  - **Action:** Build 4 Compose chart cards using **Vico `3.4.0`** (Compose-first; pure Compose `Canvas` fallback if API 26 render quirk appears — avoiding unmaintained `MPAndroidChart`): (1) **6-Month Income vs Expense Bar Chart**, (2) **Category Cost Breakdown Donut/Bar** (color-blind-safe + labels), (3) **Lactation Yield Curve** (reused by Phase 31 w/ 3 overlays!), (4) **Health Score / Compliance Trend Line**. Ensure **Night Vision mode** switches chart strokes/fills to `#FF0000` / `#CC0000` / `#660000` on `#000000` (`9.1`).
  - **Target Path(s):** `presentation/components/charts/DairyCharts.kt`
  - **Depends On:** Step 030, Step 185
  - **Acceptance Check:** Charts render offline with zero jank (`60fps`), show `"--"`/empty state when 0 rows, and pass Night Vision contrast review.

- **Step 246 — Wire `PullToRefreshWrapper` & Shimmer Skeletons on Dashboard**
  - **Action:** Connect `PullToRefreshBox` (`>80.dp`, `10ms` haptic) triggering `SyncExecutor` online (`1–3s`) or Room reload offline (`<200ms`). Show `SkeletonCard` shimmer for `<500ms` initial DB load (`9.4`).
  - **Target Path(s):** `presentation/features/dashboard/DashboardScreen.kt`
  - **Depends On:** Step 113, Step 123, Step 242
  - **Acceptance Check:** Offline pull completes `<200ms` showing local reload snackbar without spinning network errors.

**Phase 41 Exit Gate:** Bento Dashboard, 3×2 matrix, customization (`min 2`, `-30%`, `3..10`), 4 Vico charts, and PTR verified.  
**Key Guardrails:** Zero network awaits on dashboard render; cache hit `<20ms`.

---

## Phase 42 — Complete 20-Report Catalog, Offline Gujarati `PdfDocument` & Exports

- **Track:** 09 · **Layer:** Layer 15 · **Depends On:** Phase 04, Phase 05, Phase 13, Phase 25–34, Phase 41 · **Unlocks:** Phase 44  
- **Parallelizable With:** Phase 43 · **Effort Band:** 2.0 dev days  
- **PRD Specs:** [`11.1`](../../prd/11-reports-and-exports/11.1-reports-catalog-20-reports-formulas-exports.md), [`4.5`](../../prd/04-business-rules-and-validation/4.5-purchased-animal-grace-period-grandfathered-records.md), [`10.2`](../../prd/10-security-sync-and-backup/10.2-encryption-corrected-firestore-storage-rules.md)  
- **Primary Packages:** `domain/reports/`, `core/export/`, `presentation/features/reports/`

**Objective:** Implement **ALL 20 deterministic pure-Kotlin reports (`1–20`)** matching `11.1` verbatim, **100% offline Android `PdfDocument`** embedding **`res/font/noto_sans_gujarati.ttf`**, Excel/CSV/JSON/Password-ZIP exporters (AES-256 `min 8 chars`), and WhatsApp/Email/Drive **`Intent.ACTION_SEND`** sharing via `FileProvider`.

### Steps 247–252

- **Step 247 — Build Offline Gujarati `PdfDocumentRenderer.kt` & `ShareIntentHelper.kt`**
  - **Action:** Create pagination-aware Android `PdfDocument` builder loading **`res/font/noto_sans_gujarati.ttf`** + `roboto_mono` via `ResourcesCompat.getFont()` so Gujarati conjuncts, rupees (`₹`), and tabular columns render crisply **100% offline** on A4 pages (headers, farm name, generated date, page numbers, disclaimer footer, `"Not recorded"` for missing costs — never `₹0`!). Add **UTF-8 with BOM `.csv`** (strict format for Excel Gujarati opening per `11.1`), JSON, Image bitmap snapshot (Reports 9 & 16), and **Password-protected PDF** via **`pdfbox-android` `StandardProtectionPolicy`** (since native `PdfDocument` has no encryption API; `min 8 chars` for Reports 5 & 19!) + encrypted ZIP bundle (`BackupCipher` AES-256). Share strictly through `FileProvider` URI + `Intent.ACTION_SEND` (`FLAG_GRANT_READ_URI_PERMISSION`, WhatsApp friendly!).
  - **Target Path(s):** `core/export/PdfDocumentRenderer.kt`, `core/export/TabularAndZipExporter.kt`, `core/export/ShareIntentHelper.kt`
  - **Depends On:** Step 008, Step 023, Step 025
  - **Acceptance Check:** Generated Gujarati test PDF opens visually intact in `PdfRenderer` with zero tofu glyphs; CSV opens with UTF-8 BOM intact; WhatsApp share intent grants read permission safely.

- **Step 248 — Implement Financial Reports (`1–5`: P&L, Category, Animal, Cash Flow, FY Tax/KCC)**
  - **Action:**
    - **1. Monthly P&L Statement:** `Net = Income − Expenses` (Milk Sold anchor) + 6-mo bar chart (`PDF/CSV/WhatsApp`).
    - **2. Category Expense Breakdown:** Hierarchical drill-down + period-over-period delta % (`PDF/CSV`).
    - **3. Per-Animal Profitability:** `Net = (Milk Rev + Calf Sales) − Linked Exp`; `Margin % = (Net/Rev) × 100` (`PDF/CSV`).
    - **4. Cash Flow Summary:** Aging `0–7d`, `8–30d`, `30+d`; `Projected = Balance + Pending In − Pending Out` (`PDF/CSV`).
    - **5. Annual Summary (Tax / KCC):** Indian FY (**Apr–Mar**); ROI, Cost/L, Rev/L, break-even + receipt count (`Password PDF, ITR, KCC, ZIP`).
  - **Target Path(s):** `domain/reports/FinancialReportsGenerator.kt`
  - **Depends On:** Step 078, Step 016, Step 247
  - **Acceptance Check:** Golden fixture test verifies FY `Apr 2025 – Mar 2026` totals match `BigDecimal` hand calc, excluding `Pending` from realized Cash Flow and flagging missing costs `"Not recorded"`.

- **Step 249 — Implement Ops & Health Reports (`6–10`)**
  - **Action:**
    - **6. Breeding Calendar / Timeline:** traffic light overdue/today/5–7d; PD `@75d`, Pending `@90d` (`PDF Checklist`).
    - **7. Vaccination & Deworming Compliance:** `Score = (On-time/Total Due) × 100` (`30%` Vacc / `25%` Deworm in Health Score; `PDF Checklist, Excel/CSV`).
    - **8. Barren & Problem Animals:** `>120d` open, `>=3` failed AIs; report flags Type 8 (`365d`) / Type 9 (`730d`) (`PDF, Excel`).
    - **9. Herd Structure & Composition:** age/gender/species/stage + **Replacement Rate** (target `20–25%`, warn `>30%`; `PDF, Image`).
    - **10. Disease & Treatment History:** recurrence, chronic rate, avg cost/case & per animal/yr (`PDF, Excel`).
  - **Target Path(s):** `domain/reports/OpsHealthReportsGenerator.kt`
  - **Depends On:** Step 077, Step 078, Step 247
  - **Acceptance Check:** All 5 reports reconcile identically with Health Score & Culling screens.

- **Step 250 — Implement Advanced Reports (`11–16`)**
  - **Action:**
    - **11. Dry Period Management:** validates `60–75d` Cow / `90d` Buf (`Too Short <50d`, `Optimal 60–90d`).
    - **12. Dehorning Summary:** compliance, cost, traffic light; Overdue = cow calves `>150d`.
    - **13. Data Health / Audit Report:** Nightly `02:00 AM` scan, Day-7 conflict blocker, security audit log (`PDF, JSON`).
    - **14. Animal Performance Report:** peak/total yield, `ROI %`, Services/Conception (`1.5–2.0`), `Conception Rate = Preg / Total AIs` (excludes grandfathered & auto proxy heats!).
    - **15. Milk Production Report:** Sold-First tiers, waste breakdown, co-op PDF discrepancy flags (`milk_coop_ledger`).
    - **16. Farm Overview Report:** executive snapshot for KCC/insurance asset proof (`PDF, Excel, Image`).
  - **Target Path(s):** `domain/reports/AdvancedReportsGenerator.kt`
  - **Depends On:** Step 078, Step 190, Step 247
  - **Acceptance Check:** Report 14 excludes unverified auto-generated heats; Report 15 highlights `>₹0.05` PDF variances.

- **Step 251 — Implement Log & Passport Reports (`17–20`)**
  - **Action:**
    - **17. Activity Log Report:** full operational + auto-generated audit trail (`PDF, Excel/CSV`).
    - **18. Dismissed Alerts Report:** 1-yr compliance archive (`PDF, Excel`).
    - **19. Animal Profile "Digital Passport":** header + 7 accordion cards + **optional anonymized AI narrative summary** (explicitly separated from Kotlin numbers!) + **optional password** (`Password PDF, Excel, JSON`).
    - **20. Vaccination Schedule Report:** 90-day forward calendar checklist (`PDF Checklist`).
  - **Target Path(s):** `domain/reports/LogsAndPassportReportsGenerator.kt`
  - **Depends On:** Step 148, Step 212, Step 236, Step 247
  - **Acceptance Check:** Digital Passport exports offline cleanly even when AI toggle is OFF; Report 20 covers exact `today .. today+90d` window.

- **Step 252 — Build `ReportsCatalogScreen.kt` & `ReportViewerScreen.kt`**
  - **Action:** Categorized catalog (`Financial`, `Ops/Health`, `Advanced`, `Logs`) displaying all 20 reports with date-range/FY/animal filters, live preview card, format export picker, optional password prompt, and 1-tap WhatsApp share CTA.
  - **Target Path(s):** `presentation/features/reports/ReportsCatalogScreen.kt`, `presentation/features/reports/ReportViewerScreen.kt`, `presentation/features/reports/ReportsViewModel.kt`
  - **Depends On:** Step 248, Step 249, Step 250, Step 251
  - **Acceptance Check:** Smoke test generates and previews all 20 reports on seeded mock farm (`40` animals) offline with zero crashes and zero `NaN` strings.

**Phase 42 Exit Gate:** ALL 20 reports (`1–20`) render offline in Gujarati/Hindi/English with zero LLM arithmetic and export cleanly via `FileProvider`.  
**Key Guardrails:** Every password-protected export validates `>=8` chars; missing costs ALWAYS read `"Not recorded"`.

---

## Phase 43 — Complete 18 Universal Settings Categories, Data Health & Help Center

- **Track:** 09 · **Layer:** Layer 15 · **Depends On:** Phase 11, Phase 17, Phase 18, Phase 20, Phase 23, Phase 35, Phase 38, Phase 40 · **Unlocks:** Phase 44  
- **Parallelizable With:** Phase 41, Phase 42 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`12.5`](../../prd/12-android-nfrs-qa-and-release/12.5-18-universal-settings-categories.md), [`3.4`](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md), [`10.5`](../../prd/10-security-sync-and-backup/10.5-india-dpdp-act-gdpr-compliance.md), [`5.8`](../../prd/05-operational-modules/5.8-in-place-mock-data-generator-utility.md)  
- **Primary Packages:** `presentation/features/settings/`, `res/raw/help_content_trilingual.json`

**Objective:** Wire **ALL 18 Universal Settings Categories (`1–18`)** matching `12.5` verbatim, including **Section 18 Insurance Alerts**, the **Data Health remediation wizard** (`incomplete_records_queue` + `data_integrity_log` + Sync Conflicts + Manual Review sync queue), **7-tap Developer Options → Mock Data Generator**, **trilingual offline Help Center (`help_content_cache`)**, and **DPDP Privacy/Erasure controls**.

### Steps 253–258

- **Step 253 — Build `SettingsHomeScreen.kt` + Categories 1–6 (Core & Domain Prefs)**
  - **Action:** Index all 18 sections cleanly with search bar (`60.dp` rows): **(1) Account & Auth / PIN** (Guest Merge, 4-digit PIN, Device list, Revoke/Sign Out All, Delete Account 30d), **(2) Language (`gu`/`hi`/`en`) & Regional** (`DD/MM/YYYY`, `en-IN` preview), **(3) Theme** (Sunlight / Night Vision / Auto `04–06`), **(4) Herd & Breeding Defaults** (species, default feed cost `₹150/d`, Custom Groups), **(5) Milk Production & Individual Tracking Toggle** (home shift default `1.0 L`, default milk price, `individual_milk_tracking_enabled`), **(6) Financial Categories & Currency** (custom category manager, promote/hide, delete guard).
  - **Target Path(s):** `presentation/features/settings/SettingsHomeScreen.kt`, `presentation/features/settings/SettingsCoreScreens.kt`
  - **Depends On:** Step 061, Step 063, Step 108, Step 144, Step 194
  - **Acceptance Check:** Every toggle updates DataStore + Room immediately and reflects live across screens.

- **Step 254 — Build Categories 7–10 (Alerts, Dry Mode, Close-Up & Sec 18 Insurance Alerts)**
  - **Action:** **(7) Alerts & Lead Times** (health warning `7d`, breeding warning `5d`, channels test, archive notifications), **(8) Dry Period Alert Mode** (`Smart` / `Always Active` / `Passive Only` w/ concise diagram), **(9) Close-Up / Transition Preferences** (informational summary of V11.10 Day −26/−21 flow & sound/haptic), **(10) Insurance Alerts (Sec 18)** (`insurance_premium_lead_days = 45`, `insurance_expiry_lead_days = 45`, `claim_followup_days = 3`).
  - **Target Path(s):** `presentation/features/settings/SettingsAlertPrefsScreens.kt`
  - **Depends On:** Step 061, Step 219, Step 220
  - **Acceptance Check:** Updating `insurance_premium_lead_days` from `45` → `30` updates Alert 15 trigger threshold immediately.

- **Step 255 — Build Categories 11–14 (Sync, Data Health Wizard, Backup & BYOS Drive)**
  - **Action:** **(11) Sync Frequency & Conflict Courtroom** (`Aggressive/Balanced/Conservative/Manual`, `"Sync Now"`, deep link to `ConflictCourtroomScreen`, Manual Review retry queue!), **(12) Data Health & Nightly Audit** (reads `data_integrity_log`, **`incomplete_records_queue` remediation wizard** guiding farmers to fill grandfathered/missing fields, `"Run Nightly Audit Now"`, `Activity Log` diff viewer!), **(13) Backup, Restore & SAF Export** (frequency, retention `1–10`, Export JSON/CSV, Import JSON Replace/Merge, `BackupCipher` password, mandatory `Auto_` notice), **(14) BYOS Google Drive Storage** (OAuth `drive.file` connect, Wi-Fi-only toggle, retention `1–20`, local cache usage `X / 500 MB` + safe `"Clear Cached Copies"` keeping Drive originals!).
  - **Target Path(s):** `presentation/features/settings/DataHealthScreen.kt`, `presentation/features/settings/BackupAndByosSettingsScreen.kt`
  - **Depends On:** Step 113, Step 117, Step 118, Step 119, Step 138, Step 223
  - **Acceptance Check:** Clearing cached WebP copies frees disk while leaving `driveFileId` intact for `?alt=media` re-fetch; Data Health displays last audit timestamp & auto-fix items.

- **Step 256 — Build Categories 15–16 (AI / Biometric BYOK / LiteRT-LM Gemma 3 & A11y / FAB / Haptics)**
  - **Action:** **(15) AI Assistant, BYOK Vault & LiteRT-LM Edge** (`financial_ai_consent` toggle, `"View What AI Sees"` preview, `ai_service_start/end_hour = 7..19`, opt-in **Biometric BYOK setup** w/ live probe & daily telemetry meter `X/100 req · Y/500K tok`, optional **Gemma 3 Wi-Fi download**, `analytics_opt_out` toggle), **(16) Accessibility, FAB & Haptics** (`fab_size Normal/Large`, `fab_position Right/Left`, `fab_context_awareness`, `reduced_motion`, `pull_to_refresh_enabled`, **Quick Actions Customization** enforcing `min 3` tiles, optional **SQLCipher encryption toggle**, BLE RFID stick pairing button requesting BT permissions strictly here!).
  - **Target Path(s):** `presentation/features/settings/AiByokSettingsScreen.kt`, `presentation/features/settings/AccessibilityFabSettingsScreen.kt`
  - **Depends On:** Step 094, Step 120, Step 130, Step 237, Step 238, Step 239
  - **Acceptance Check:** Attempting to remove tile #3 in Quick Actions blocks removal (`min 3`); BYOK key input triggers Biometric/DeviceCredential prompt before saving.

- **Step 257 — Build Category 17 (Developer Options & Mock Data Generator — `src/debug/` / `staging` Only)**
  - **Action:** Per `12.5`, restrict Category 17 & Mock Data Generator strictly to **`src/debug/` and `staging` builds** (excluded from production release APKs). In `debug`/`staging`, tapping App Version in Category 18 **7 times** toggles visibility (`dev_options_unlocked = true` in DataStore): hosts **Mock Data Generator** (`Phase 35`), FTS5 rebuild trigger, cache stats inspector, clock-drift simulation info, and `"Hide Developer Options"`.
  - **Target Path(s):** `presentation/features/settings/DeveloperOptionsScreen.kt` (`src/debug/` & `staging` wiring)
  - **Depends On:** Step 053, Step 210
  - **Acceptance Check:** Production `release` APK excludes Category 17 & Mock Data Generator; `debug`/`staging` supports 7-tap toggle.

- **Step 258 — Build Category 18 (About, Changelog, Trilingual Offline Help & DPDP Center)**
  - **Action:** Seed `res/raw/help_content_trilingual.json` into **`help_content_cache`** (`3.4`) with searchable trilingual FAQs, contextual tips, EVP disclaimer, `1962` Emergency Vet Helpline card, feedback/bug-report `ACTION_SEND` email/WhatsApp template, app changelog, Privacy Policy / Terms / DPDP Consent History, Support 7-day Read-Only Consent toggle (`10.2`), and version tap counter (`7×` → Cat 17).
  - **Target Path(s):** `app/src/main/res/raw/help_content_trilingual.json`, `presentation/features/settings/HelpAndAboutScreens.kt`
  - **Depends On:** Step 058, Step 107, Step 257
  - **Acceptance Check:** All 18 categories listed & navigable offline; Help Center searches FAQs offline in `gu`/`hi`/`en`.

**Phase 43 Exit Gate:** All 18 Settings categories (`1–18`), Data Health wizard, `help_content_cache`, and 7-tap Dev Options verified.  
**Key Guardrails:** Never allow disabling `Auto_` pre-action safety snapshots; always keep BT permissions requested strictly inside Settings RFID pairing.

---

## Phase 44 — Complete i18n Parity (`~2,000+` Keys), Accessibility & Responsive Polish

- **Track:** 09 · **Layer:** Quality Gate · **Depends On:** Phase 41, Phase 42, Phase 43 · **Unlocks:** Phase 45  
- **Parallelizable With:** None (cross-app sweep) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`9.1`](../../prd/09-design-system-ux-i18n/9.1-color-tokens-dual-theme-modes-design-system-md-v1-0.md), [`9.2`](../../prd/09-design-system-ux-i18n/9.2-typography-spacing-ergonomics-motion.md), [`9.5`](../../prd/09-design-system-ux-i18n/9.5-internationalization-i18n-architecture.md), [`12.6`](../../prd/12-android-nfrs-qa-and-release/12.6-domain-glossary.md)  
- **Primary Packages:** `res/values*/`, `scripts/`, `presentation/`

**Objective:** Close every hardcoded string gap across all 47+ screens, bringing `values`, `values-gu`, and `values-hi` to **`100%` key parity (`~2,000+` keys)**, run full **WCAG AAA (`7:1`)**, **`60dp`/`72dp` touch-target**, **200% Dynamic Type**, **150% button non-wrap**, **Night Vision zero-shadow**, **TalkBack semantics**, and **Compact/Medium/Expanded** audits.

### Steps 259–264

- **Step 259 — Extract Hardcoded UI Strings & Reach Full Trilingual Parity (`gu`/`hi`/`en`)**
  - **Action:** Scan all `.kt` files under `presentation/` for hardcoded user-facing string literals (`Text("...")`, `contentDescription = "..."`). Move every label, toast, empty state, validation message, report header, and settings description into `res/values/strings.xml`, **`res/values-gu/strings.xml` (Gujarati script!)**, **`res/values-hi/strings.xml` (Devanagari!)**, and `plurals.xml` (`~2,000+` keys, `90%+` templated `%1$s`/`%1$d`). Verify native Gujarati terminology matches rural Gujarat dairy vocabulary (e.g., *ખોળ*, *ઘાસચારો*, *વેતર*, *કૃત્રિમ બીજદાન*, *દૂધ ઉત્પાદન*).
  - **Target Path(s):** `app/src/main/res/values*/strings.xml`, `app/src/main/res/values*/plurals.xml`
  - **Depends On:** Phase 41, Phase 42, Phase 43
  - **Acceptance Check:** `python3 scripts/check-strings-parity.py` exits `0` with identical key sets & placeholder signatures across all 3 locales and zero Devanagari leak inside `values-gu/`.

- **Step 260 — Audit 200% Dynamic Type, 150% Button Non-Wrap & Gujarati Conjunct Buffers**
  - **Action:** Render key screens (Dashboard, Animal List, Add Animal, Heat/AI, Milk, Finance, Insurance, Alerts, AI Chat) under `fontScale = 1.5f` and `2.0f` in `gu` Sunlight (`<= 18` Roborazzi PNGs) plus `<= 8` `en`/`hi` component checks (`<= 0.1%` tolerance on cropped Gujarati *matra* headers). Fix any vertical matra clipping (`+20%` line-height), horizontal overflow (`+30%` buffer), or truncated 12-digit NDDB ear tags.
  - **Target Path(s):** Targeted adjustments in `presentation/**`, `app/src/test/java/com/dairysathi/app/i18n/TypographyScreenshotTest.kt`
  - **Depends On:** Step 259
  - **Acceptance Check:** Zero clipped Gujarati glyphs and zero wrapped button labels at `1.5f` scale; readable scrollable layouts at `2.0f`.

- **Step 261 — Automated WCAG AAA Contrast & Night Vision Zero-Shadow Audit**
  - **Action:** Keep `ContrastAuditTest.kt` (`src/test/`) strictly for WCAG relative luminance math across Sunlight Mode (`>=7:1` body `18sp+`, zero `#9CA3AF` text, zero white-on-light, zero pure yellow warning). Move rendered Night Vision Mode (`#000000`/`#FF0000` only, **zero drop shadows** / `elevation = 0.dp`, `<= 6` PNGs, `<= 0.1%` tolerance) assertions into `ThemeScreenshotTest.kt` (Roborazzi, `src/test/`).
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/designsystem/ContrastAuditTest.kt`, `app/src/test/java/com/dairysathi/app/designsystem/ThemeScreenshotTest.kt`
  - **Depends On:** Step 026, Step 259
  - **Acceptance Check:** Luminance audit passes for every semantic token pair; Roborazzi Night Vision captures show zero bright white pixels or shadows.

- **Step 262 — Audit `60dp`/`72dp` Touch Targets, `16dp` Buffers & `2dp` Focus Rings**
  - **Action:** Run Compose UI semantics bounds checker strictly on-device in `src/androidTest/` (Compose ATF is unusable under Robolectric `#8660`) across core workflows confirming interactive controls meet `>=60.dp` (`72.dp` critical), `48.dp` mini-FAB, `80.dp` Close-Up slide & Quick Action tiles, `16.dp` buffers, and `2.dp` solid keyboard/switch-access focus outlines.
  - **Target Path(s):** `app/src/androidTest/java/com/dairysathi/app/a11y/TouchTargetAuditTest.kt`
  - **Depends On:** Step 259
  - **Acceptance Check:** Zero failing nodes below `60.dp` on primary farm-entry screens.

- **Step 263 — Audit TalkBack Screen-Reader Semantics, Live Regions & RTL Readiness**
  - **Action:** Verify every icon-only button has localized `contentDescription`, filter chips announce label + removal action, toasts carry `LiveRegionMode.Assertive/Polite`, `SlideToConfirm80` exposes accessible confirm action, and layouts use `start`/`end` (never `left`/`right`) for full `supportsRtl="true"` readiness (`9.5`).
  - **Target Path(s):** Targeted adjustments in `presentation/**`
  - **Depends On:** Step 259
  - **Acceptance Check:** Android Accessibility Scanner / Lint `RtlHardcoded` + `ContentDescription` report `0` critical issues.

- **Step 264 — Responsive `WindowSizeClass` Audit (`320dp` Small Phone → `960dp` Tablet)**
  - **Action:** Run Roborazzi JVM width matrix (`gu` Sunlight, `<= 8` PNGs) across Compact (`320dp`, `360dp`), Medium (`600–839dp`), and Expanded (`>=840dp` tablet + landscape) checking 1/2/3-col grids, bottom bar ↔ nav rail swap, `<AnimalSelectSheet />` sheet ↔ dropdown swap, and Quick Actions `3×4` ↔ `4×3` grid.
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/ResponsiveLayoutScreenshotTest.kt`
  - **Depends On:** Step 260, Step 262
  - **Acceptance Check:** Zero overlapping elements or horizontal scroll crashes across `320dp`, `360dp`, `720dp`, and `1024dp` widths.

**Phase 44 Exit Gate:** `check-strings-parity.py` exits `0`, WCAG AAA + `60dp` + `200%` type + RTL + Night Vision audits pass.  
**Key Guardrails:** Never hardcode English strings in Composables; never use `padding(left=...)` instead of `padding(start=...)`.

---

## Phase 45 — Automated Unit, Migration, Integration, Compose UI & CI Pipeline

- **Track:** 09 · **Layer:** Layer 16 (QA) · **Depends On:** Phase 08, Phase 35, Phase 40, Phase 44 · **Unlocks:** Phases 46–47  
- **Parallelizable With:** None (full regression gate) · **Effort Band:** 3.0 dev days  
- **PRD Specs:** [`12.3`](../../prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md), [`12.2`](../../prd/12-android-nfrs-qa-and-release/12.2-non-functional-requirements-performance-slas.md)  
- **Primary Packages:** `app/src/test/`, `app/src/androidTest/`, `.maestro/`, `.github/workflows/android-ci.yml`

**Objective:** Consolidate and execute the complete automated QA pyramid (`JUnit 4`, `MockK`, `Turbine`, Roborazzi `1.82.0` + Robolectric `4.16.0`, in-memory Room migration/rollback, Compose `ui-test-junit4`, Maestro CLI `v2.14.0`, Android Lint, `strings.xml` parity, zero-stub check) inside a deterministic **GitHub Actions CI** workflow.

### Steps 265–270

- **Step 265 — Complete Domain Unit Suite Coverage (JUnit + MockK + Turbine)**
  - **Action:** Consolidate & fill any edge-case gaps across: `BiologicalRules` (Cat A–F), gestation `280/310d`, 36h AI split & auto-fail, `migration_v4.2.2`, Sold-First & calf consumption, `±₹0.05` PDF math, Banas `CSft-30` Jan prior-year SMS, PLM 4-phase & Uterine gate, Dry-Off 3-phase Smart Mode, Close-Up V11.10, Health Score `30/25/25/20`, Culling Drain, Schaeffer's Weight, `>=0.82` dedup, Gujarati STT cleanup, AI token crush & `T1` `20%` Remote Config headroom, PII anonymizer & blocklist, BYOK `400/403/429` breaker, and `PhoneOtpRateLimiter`.
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/**`
  - **Depends On:** Phase 44
  - **Acceptance Check:** `./gradlew testDebugUnitTest` passes `100%` with zero ignored/skipped tests.

- **Step 266 — Complete In-Memory Room Migration, Rollback & Index Plan Suite**
  - **Action:** Expand `MigrationTest.kt` to test corrupt/mid-hop rollback (`MigrationSafetyRunner`), `20` compound indexes (`EXPLAIN QUERY PLAN`), FTS5 cross-script queries, `SyncQueueDao` zero-mock barrier, and `BackupSerializer`/`RestoreEngine` Replace vs Merge LWW round-trip. Run API 26 on a **standalone headless emulator or USB phone** (not GMD, which requires API 27+) on weekly/release/`data/local/**` PR cadence.
  - **Target Path(s):** `app/src/androidTest/java/com/dairysathi/app/data/local/*Test.kt`
  - **Depends On:** Step 048, Step 265
  - **Acceptance Check:** All DB migration, rollback, and index tests pass on standalone API 26 and API 36 emulators.

- **Step 267 — Author Critical Compose `ui-test-junit4` & Maestro OS-Boundary Flows**
  - **Action:** Automate the **7 in-process UI flows** in `ui-test-junit4` (`12.3`; duplicate flow `8` `60dp`/WCAG AAA lives in Steps 261–262): (1) Offline CRUD Animal → Heat → AI → PD → Calving, (2) Amul PDF import (`±₹0.05` variance tab routing), (3) Insurance Claim FSM (`Filed → Draft` allowed, `Paid` locked), (4) Finance **v12.0 Quick Save** & `MOD-FIN-CAT-SELECT-032` sort, (5) **Mock Data Generator** seeding + **`0` sync_queue rows** assertion, (6) **Honest offline mic lock** + keyboard still usable, (7) Alert 15/17 non-dismissible locks. Add **3–5 Maestro CLI `v2.14.0` YAML flows** (no pixel diffing in v1; `appId` parameterized for `.staging`/release; root-shell `testTagsAsResourceId = true` with generic non-PII tags; `extendedWaitUntil` timeouts; `~/.maestro/` failure capture) for Photo Picker, runtime permissions, PDF `ACTION_SEND`, and R8/upgrade smoke. Document `scripts/setup-emulator-determinism.sh` (Demo Mode, animation scales `0`, `-gpu swiftshader_indirect`, `-memory 2048`, never `atd`).
  - **Target Path(s):** `app/src/androidTest/java/com/dairysathi/app/ui/*Test.kt`, `.maestro/**`, `scripts/setup-emulator-determinism.sh`
  - **Depends On:** Step 265
  - **Acceptance Check:** All 7 Compose flows and 3–5 Maestro flows pass in airplane/offline mode without flaky sleeps (`IdlingResource` / virtual clock / `extendedWaitUntil`); `maestro check-syntax` exits `0`.

- **Step 268 — Run Android Lint, Security Invariants & Zero-Stub Audit**
  - **Action:** Create `scripts/check-security-invariants.sh` verifying `0` `AIza` keys, `0` `firebase-storage` deps, `0` `ACCESS_FINE_LOCATION` permissions, `0` `fallbackToDestructiveMigration`, and `0` main-classpath test-dep leaks (no Roborazzi/Robolectric/Orchestrator in `implementation`). Run `./gradlew lintDebug` fixing every critical security, API 26 compatibility (`NewApi`), RTL, and accessibility issue. Run `bash scripts/check-stubs.sh` and `python3 scripts/check-strings-parity.py`.
  - **Target Path(s):** `app/lint.xml` (only justified suppressions), `scripts/check-security-invariants.sh`
  - **Depends On:** Step 265
  - **Acceptance Check:** `lintDebug` reports `0` errors; stub, parity, and security-invariant scripts all exit `0` (incl. `ANDROIDX_TEST_ORCHESTRATOR` + manifest-level telemetry disablement on `debug`/`staging`).

- **Step 269 — Author `.github/workflows/android-ci.yml` PR Gate & Device Tier**
  - **Action:** Build CI workflow retaining `check-stubs.sh`, `check-strings-parity.py`, `check-security-invariants.sh`, `lintDebug`, and `assembleDebug`, split into: (1) **PR Fast Gate** (`ubuntu-24.04`, `permissions: contents: read`, no `pull_request_target` with secrets, no emulator, `<= 8 min`, baseline guard `<= 60` PNGs / `<= 20 MB` in `app/src/test/screenshots/` and zero PNGs in `app/src/main/assets/`, zero `gcloud firebase test`, zero `com.android.compose.screenshot`, zero `\|\| true` scoped to `.github/workflows/**` & Gradle test scripts — not `scripts/check-stubs.sh:9,12`, `maestro check-syntax`, Roborazzi, parsed JUnit XML with per-lane min count, **pass-on-retry blocks merge**, `if: always()` `7d` artifacts); (2) **Device Tier** (nightly cron, path-filtered slices for `data/local/**`, `proguard-rules.pro`, `build.gradle.kts`, `ui/**`, `run-device-tests` label, or release tags; `max-parallel: 1`, `-Xmx2g`, Maestro JUnit XML, `if: always()` `7d` PR/nightly / `30d` release artifacts).
  - **Target Path(s):** `.github/workflows/android-ci.yml`, `app/src/test/screenshots/`
  - **Depends On:** Step 268
  - **Acceptance Check:** YAML validates cleanly; PR Fast Gate completes `<= 8 min` without booting an emulator; all checks pass on parsed JUnit XML.

- **Step 270 — Compile Pre-Release QA Sign-Off Report**
  - **Action:** Generate structured internal test summary recording exact counts (unit tests, DB tests, UI/Maestro tests, lint warnings, strings parity keys, coverage on `domain/` & `data/sync/`, baseline PNG count/MB in `app/src/test/screenshots/`, and pass-on-retry flake observations).
  - **Target Path(s):** `docs/qa/PRE_RELEASE_QA_REPORT.md`
  - **Depends On:** Step 266, Step 267, Step 269
  - **Acceptance Check:** Zero P0/P1 open defects prior to entering Track 10 hardening & Village Beta.

**Phase 45 Exit Gate:** Full automated QA suite + CI pipeline green; `0` stub/parity/security invariant violations; QA report signed off.  
**Key Guardrails:** Never delete or disable a failing test to force a green CI run (`AGENTS.md` §5).
