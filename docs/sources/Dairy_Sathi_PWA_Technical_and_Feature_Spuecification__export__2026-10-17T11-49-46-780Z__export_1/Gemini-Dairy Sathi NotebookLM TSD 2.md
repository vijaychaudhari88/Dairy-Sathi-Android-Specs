## Prompt:

# 51. Financial Dashboard & Analytics

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Analytics, Visual Dashboard, and Reporting Engine

\*\*Architectural Role:\*\* Transforms raw transactional data (`financial\_transactions`) and operational data (`production\_records`) into actionable economic intelligence. Features a strict decoupling of deterministic mathematical calculations from AI-driven interpretive analytics.

\*\*Dependencies:\*\* Financial Transaction System, Animal Master System, Milk Recording System, AI Integration System (Gemini), `react-pdf/renderer` (Offline PDF generation).

---

## 51.1 System Overview & Objectives

The Financial Dashboard & Analytics module is the economic control center of the Dairy Sathi application, accessed primarily via the "Finance" tab on the Bottom Navigation Bar. It replaces fragmented paper ledgers with real-time, offline-capable financial visualizations and compliance-ready reporting.

### 51.1.1 Core Objectives

1. \*\*Real-Time Economic Visibility:\*\* Provide instant, offline calculations of Net Profit, Profit Margins, and Cash Flow without requiring cloud processing.

2. \*\*Strict Calculation Boundary:\*\* Enforce absolute deterministic accounting. The client-side JavaScript engine performs 100% of the arithmetic, while the AI is strictly limited to interpreting the pre-calculated results to prevent hallucinated figures.

3. \*\*Privacy-Preserving AI Intelligence:\*\* Deliver AI-driven financial insights (cost-saving opportunities, budget analysis) exclusively through a rigorous data anonymization and user-consent pipeline.

4. \*\*Compliance & Documentation:\*\* Generate professional, tax-ready, and bank-loan-ready (Kisan Credit Card) annual reports directly on the device.

---

## 51.2 Dashboard Layout & Visual Architecture

The main Financial Dashboard (Route: `/finance/dashboard`) provides a high-level, interactive summary optimized for mobile-first vertical scrolling.

### 51.2.1 Global Controls (Sticky Header)

\* \*\*Period Selector:\*\* A persistent dropdown controlling the timeframe for all metrics displayed below.

\* \*Options:\* This Month (Default), Last Month, Last 3 Months, Last 6 Months, This Year (Financial Year), Custom Range.

\* \*\*Filter Panel Access:\*\* Tappable filter icon to refine calculations by specific Animal, Payment Status (Completed/Pending), or Transaction Type.

### 51.2.2 Hero KPI Cards (Section 1)

A 2x2 grid displaying the most critical top-line metrics:

1. \*\*Total Income:\*\* Aggregated sum of all `Income` transactions for the period. Rendered in semantic Green (`#10B981`).

2. \*\*Total Expenses:\*\* Aggregated sum of all `Expense` transactions. Rendered in semantic Red (`#EF4444`).

3. \*\*Net Profit/Loss:\*\* `Total Income - Total Expenses`. Dynamically colored Green for Profit, Red for Loss. Features a large typography display (24px+ bold).

4. \*\*Profit Margin:\*\* `(Net Profit / Total Income) \* 100`. Displayed as a percentage.

\* \*Trend Indicators:\* Each card includes a small arrow (↑/↓) and a percentage indicating month-over-month (MoM) changes.

### 51.2.3 Analytics Visualizations (Section 2)

Utilizing the lazy-loaded `Recharts` library to render lightweight SVG charts:

\* \*\*Income vs. Expense Trend (Line Chart):\*\* Maps chronological performance over the selected period. X-axis represents time (days/weeks/months), Y-axis represents Amount (₹). Displays two distinct lines (Green for Income, Red for Expense).

\* \*\*Cost Centers (Donut/Pie Chart):\*\* Visualizes the distribution of the top 6-8 expense categories (e.g., Feed, Health, Labor) with remaining items grouped as "Other".

### 51.2.4 Quick Insights & Navigation (Section 3)

\* \*\*AI Financial Insight Card:\*\* A dedicated UI card presenting a daily or weekly AI-generated narrative (e.g., "Feed costs are optimized, focus on health prevention"). Includes a "Tell Me More" action button.

\* \*\*Report Quick Links:\*\* A horizontal scrollable list of buttons providing deep links to the 5 Core Financial Reports.

---

## 51.3 The 5 Core Financial Reports

The system categorizes deep-dive analytics into five distinct, specialized reports, each addressing a specific farm management use case.

### 51.3.1 Report 1: Monthly Profit & Loss Statement

\* \*\*Purpose:\*\* The fundamental health check ("Am I making or losing money?").

\* \*\*Data Structure:\*\* A hierarchical table grouping total income by main categories (Milk Sales, Animal Sales, Subsidies) and total expenses by main categories.

\* \*\*Comparison:\*\* Includes a dedicated column comparing the current period against the previous period, highlighting percentage variances.

### 51.3.2 Report 2: Category-Wise Expense Breakdown

\* \*\*Purpose:\*\* Identifying cost leakages ("Where can I save money?").

\* \*\*Interactivity:\*\* Features a drill-down list. Tapping a main category (e.g., "Animal Nutrition & Feed") expands to show sub-categories (e.g., "Concentrate Feed", "Green Fodder"), revealing exact amounts, percentages of the total budget, and transaction counts.

### 51.3.3 Report 3: Per-Animal Profitability

\* \*\*Purpose:\*\* Supporting strategic decisions ("Should I sell or cull this animal?").

\* \*\*Calculation Logic:\*\*

\* \*Revenue:\* Aggregates Individual Milk records (valued at current prices) + Calf sales linked to the animal.

\* \*Costs:\* Aggregates Feed costs (proportionally allocated or directly linked) + Veterinary/Treatment costs linked to the specific `animal\_id` + AI/Breeding costs.

\* \*\*Display:\*\* Sorted list from most profitable to least. Uses traffic-light visual indicators: Green (Profitable), Yellow (Break-even), Red (Loss-making).

### 51.3.4 Report 4: Cash Flow Summary

\* \*\*Purpose:\*\* Managing liquidity and accounts receivable ("When will the cooperative pay me?").

\* \*\*Logic:\*\* Distinct from accrual P&L, this report filters strictly by `payment\_status`.

\* \*\*Sections:\*\*

\* \*Completed:\* Actual cash in hand.

\* \*Money You Will Receive:\* Pending income (e.g., expected cooperative payments).

\* \*Money You Need to Pay:\* Pending expenses (e.g., outstanding feed supplier bills).

\* \*\*Aging Analysis:\*\* Categorizes overdue pending payments into 0-7 days, 8-30 days, and 30+ days buckets.

### 51.3.5 Report 5: Annual Summary for Tax & Loans

\* \*\*Purpose:\*\* Official documentation generation (Bank Loans, Kisan Credit Card applications, Tax filing).

\* \*\*Structure:\*\* Aligns with the Indian Financial Year (April to March). Includes farm details header, total financial summaries, month-by-month grid breakdowns, and herd composition stats.

\* \*\*Export Action:\*\* Generates a professional, print-ready PDF using `react-pdf/renderer` entirely offline. Features options to include a signature declaration line and a ZIP bundle of all associated receipt photos.

---

## 51.4 Deterministic Calculation Engine

To guarantee 100% financial accuracy and eliminate LLM math hallucinations, the application strictly separates calculations from AI interpretations.

1. \*\*Client-Side Execution:\*\* All mathematical aggregations (Sums, Averages, Medians, Standard Deviations) are executed deterministically by native JavaScript utility functions running in a non-blocking Web Worker.

2. \*\*Caching (`query\_cache`):\*\* Because processing thousands of transactions is computationally heavy on budget Android devices, financial summaries are cached in IndexedDB with a 1-hour Time-To-Live (TTL). The cache is instantly invalidated and recalculated if a new transaction is added or edited.

---

## 51.5 AI Financial Intelligence & Anonymization Pipeline

When a user requests AI analysis of their finances, the system employs a strict privacy and summarization pipeline before transmitting data to the Gemini API.

### 51.5.1 The Explicit Consent Workflow

\* \*\*Trigger:\*\* First-time access of the AI financial features.

\* \*\*UI:\*\* A non-dismissible modal titled "🔒 Financial Data & Privacy" explains that anonymized summary data (no PII, no vendor names, no exact dates) will be shared.

\* \*\*Requirement:\*\* The user must explicitly check consent boxes. This sets `financial\_ai\_consent: true` in the database.

\* \*\*Transparency:\*\* The user can navigate to \*Settings > Privacy > AI Data Usage\* and tap "View What AI Sees" to inspect the exact JSON payload the app transmits.

### 51.5.2 Data Anonymization & Aggregation

To adhere to the 97% token reduction strategy and privacy rules, raw transactions are never sent.

\* \*\*Stripped:\*\* Vendor names (replaced with `\[VENDOR\_001\]`), transaction IDs, specific animal names (`\[ANIMAL\_A\]`), exact dates (converted to "Month 11").

\* \*\*Aggregated JSON Payload:\*\* The JS engine compiles a lightweight JSON object containing:

\* `period`: "Last 12 months"

\* `total\_income`: Rounded string (e.g., "₹4,50,000")

\* `expense\_breakdown`: Key-value percentages (e.g., `"Feed": "55%"`)

\* `monthly\_trend`: Array of percentage changes

\* `anomalies`: String array of statistical outliers.

### 51.5.3 System Prompt Guardrails

The Gemini prompt is wrapped with strict instructions to enforce the deterministic calculation boundary:

\\> "RULES: 1. ALL calculations are already complete. 2. You interpret numbers, you do NOT calculate. 3. Use EXACT numbers provided, never compute new ones. 4. If user asks for calculation, reply: 'The calculation shows \[exact provided number\]...'".

---

## 51.6 UI/UX & Accessibility Specifications

The visual presentation of financial data must adhere to the V11 Field-First Design System to accommodate rural environments and varying digital literacy.

\* \*\*Typography (Critical Rule):\*\* All tabular financial data, currency amounts, and calculations MUST utilize the `--font-data` (Monospace, e.g., Roboto Mono) font family. This ensures vertical decimal alignment, making large tables of numbers easily readable.

\* \*\*Number Formatting:\*\* Numbers must strictly follow the Indian Numbering System (Lakhs and Crores, e.g., `₹1,23,456.78`). This is handled globally via `Intl.NumberFormat('gu-IN')`.

\* \*\*Color Semantics:\*\* Pure Green (`#10B981`) and Pure Red (`#EF4444`) must maintain a minimum 7:1 contrast ratio against their backgrounds to ensure visibility in intense sunlight.

\* \*\*Export Accessibility:\*\* The "Export" Floating Action Button or menu item must clearly offer options prioritizing user habits: 1. View in App, 2. WhatsApp Share (Text Summary), 3. Print-Friendly PDF, 4. Excel/CSV (for advanced analysis).

## Prompt:

# 52. Transaction List Views (Income/Expense)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* UI View / Financial Data Management Hub

\*\*Screen Designations:\*\* Screen 16 (All Transactions), Screen 17 (Income), Screen 18 (Expenses)

\*\*Architectural Role:\*\* Centralized financial ledger interface for tracking, filtering, analyzing, and managing all farm revenue and expenditures. Integrated heavily with the auto-generation engine and offline-first IndexedDB cache.

\*\*Dependencies:\*\* Financial Transaction System, Animal Master System, Alert Engine, Export Module.

---

## 52.1 System Overview & Objectives

The Transaction List Views constitute the primary interface for farmers to audit their financial health. The system is split into three distinct routes to provide both comprehensive oversight and focused, category-specific analysis.

1. \*\*Unified Visibility:\*\* Present a combined chronological feed of all cash flows (Screen 16).

2. \*\*Revenue Tracking:\*\* Provide a dedicated view for tracking incoming cash, pending payments, and milk sales (Screen 17).

3. \*\*Cost Control:\*\* Provide a dedicated view for analyzing cost centers, recurring expenses, and per-animal expenditures (Screen 18).

4. \*\*Data Integrity:\*\* Clearly differentiate manual entries from auto-generated records, enforcing strict editing and deletion rules to maintain referential integrity with biological records.

---

## 52.2 Screen 16: All Transactions List View

\*\*Route:\*\* `/finance/all-transactions`

\*\*Access:\*\* Main menu > Financial Management > "All Transactions", Bottom Navigation Finance tab, or Quick Actions.

This view provides a full-page, combined history of all income and expenses, delivering a comprehensive financial overview.

### 52.2.1 Dynamic Summary Statistics (Top Section)

A fixed or sticky header section calculating totals for the currently \*selected period/filtered view\*:

\* \*\*Total Income:\*\* Aggregated sum, rendered in semantic Green (`#10B981`).

\* \*\*Total Expenses:\*\* Aggregated sum, rendered in semantic Red (`#EF4444`).

\* \*\*Net Profit or Loss:\*\* Calculated as `(Income - Expenses)`. Color-coded (Green for profit, Red for loss).

\* \*\*Transaction Count:\*\* Total number of entries in the current view.

\* \*\*Average Transaction Size:\*\* Calculated separately for income and expenses.

\* \*\*Profit Margin:\*\* Percentage calculation `(Net / Income × 100)`.

### 52.2.2 List Display Format & Card Anatomy

Transactions are displayed chronologically (newest first by default). Each transaction card contains:

\* \*\*Type Badge:\*\* Green left border/badge for Income; Red left border/badge for Expense.

\* \*\*Category Indicator:\*\* 32px icon matching the primary category (e.g., 🌾 for Feed, 💉 for Vet) alongside the category name.

\* \*\*Amount:\*\* Large, bold, right-aligned numeric value with the `₹` currency symbol. \*Design System Rule:\* MUST use `--font-data` (monospace font) for strict vertical decimal alignment.

\* \*\*Date & Description:\*\* Brief contextual text below the category.

\* \*\*Payment Status Badge:\*\* Pill indicator showing `Received`, `Pending`, or `Paid`.

\* \*\*Animal Link:\*\* A tappable thumbnail and name/tag if the transaction is linked to a specific animal.

\* \*\*Receipt Thumbnail:\*\* Small preview icon if a physical receipt was uploaded.

\* \*\*Source Indicator:\*\* Visual badge denoting if the entry is `Manual` or `Auto-Generated`.

---

## 52.3 Screen 17: Income List View

\*\*Route:\*\* `/finance/income`

\*\*Access:\*\* Main menu > Financial Management > "Income", or via tabs/filters from All Transactions.

A specialized view restricting data strictly to revenue streams, styled uniformly with green visual accents.

### 52.3.1 Income-Specific Analytics & Data

\* \*\*Source Breakdown:\*\* Features a pie chart or bar graph visually splitting revenue into percentages (e.g., Milk Sales 95%, Livestock Sales 5%).

\* \*\*Payment Tracking Lifecycle:\*\* Prominently highlights payment status to manage cash flow:

\* \*\*Received:\*\* Payment completed.

\* \*\*Pending:\*\* Payment expected but not yet received (with aging tracking).

\* \*\*Partially Received:\*\* Partial payment received, balance tracked.

\* \*\*Trend Tracking:\*\* Displays "Average Income per Month" and "Growth trend compared to previous period".

### 52.3.2 Monitored Income Categories

Filters and groupings strictly cover:

\* \*\*Milk Sales:\*\* Usually auto-generated from bi-monthly milk records.

\* \*\*Livestock/Calf Sales:\*\* Auto-generated upon changing animal status to "Sold".

\* \*\*Byproducts:\*\* Manure/Dung, Whey.

\* \*\*Value-Added:\*\* Dairy Product Sales (Ghee, Butter, Paneer).

\* \*\*Subsidies/Schemes:\*\* Government grants, insurance payouts.

---

## 52.4 Screen 18: Expense List View

\*\*Route:\*\* `/finance/expenses`

\*\*Access:\*\* Main menu > Financial Management > "Expenses", or via tabs/filters from All Transactions.

A specialized view for analyzing farm expenditures, styled uniformly with red visual accents.

### 52.4.1 Expense-Specific Analytics & Data

\* \*\*Cost Centers Chart:\*\* A breakdown chart (donut or bar) showing major cost centers (e.g., Feed vs. Health vs. Labor).

\* \*\*Cost Per Animal:\*\* Dynamically calculates `Total Expenses / Total Active Animals` for the selected period.

\* \*\*Budget vs. Actual:\*\* If budgets are configured in settings, visually compares spending against set limits, triggering alerts when over budget.

\* \*\*Preventive vs. Reactive Ratio:\*\* Categorizes health expenses to show the ratio of spending on prevention (vaccines) vs. reaction (treatments).

### 52.4.2 Monitored Expense Categories (Nested)

Filters allow drilling down into specific hierarchies:

\* \*\*Animal Nutrition:\*\* Concentrate, Green Fodder, Dry Fodder, Minerals.

\* \*\*Health:\*\* Vaccinations, Deworming, Treatments (auto-generated).

\* \*\*Breeding:\*\* AI Service (auto-generated), Bull Semen, PD Tests.

\* \*\*Operations:\*\* Labor, Utilities, Infrastructure, Equipment.

### 52.4.3 Recurring Expenses Feature

\* \*\*Functionality:\*\* Expense forms and lists include a "Recurring Expense" toggle for predictable costs (e.g., Staff salary, Utilities).

\* \*\*Management:\*\* Users can set frequency (Daily/Weekly/Monthly/Yearly), view a calendar of upcoming recurrences, and execute "Edit All" or "Edit Single instance" operations.

---

## 52.5 Interaction & Detail View Workflows

### 52.5.1 Quick Actions & Gestures

\* \*\*Swipe Gestures:\*\* Swiping a card left reveals the `\[Delete\]` action; swiping right reveals the `\[Edit\]` action.

\* \*\*Quick Menu:\*\* A three-dot vertical menu (⋮) on each card provides direct access to actions.

### 52.5.2 Transaction Detail Modal

Tapping any transaction card opens a comprehensive Detail Modal containing:

\* Large Type Badge and Amount (Color-coded).

\* Full Category Path (e.g., `Feed & Fodder > Green Fodder > Maize`).

\* Complete Payment Status (with progress bar if partially paid).

\* \*\*Related Links:\*\* Tappable animal profile photo/name, and links to source biological records.

\* \*\*Receipt Viewer:\*\* Full-screen expandable view of uploaded invoice/receipt images.

\* \*\*Audit Metadata:\*\* Created date, modified date, and device ID.

### 52.5.3 Auto-Generated Record Protections

To maintain strict referential integrity between biological events (like AI or Vaccination) and financial data, the system enforces "Read-Only" constraints on certain transactions.

\* \*\*Visual Indicator:\*\* Displays an `AUTO-GENERATED` green badge.

\* \*\*Attribution Box:\*\* Reads "System: Auto-created from \[Source Record Type\]" with a tappable link to the source.

\* \*\*Edit Restrictions:\*\* Users \*cannot\* edit the `Amount`, `Date`, or `Category` directly. The UI displays a warning: "This transaction was automatically created. Edit source record to change amount or date." Users \*can\* edit notes, payment status, and upload receipts.

\* \*\*Deletion Lock:\*\* Users cannot delete an auto-generated transaction directly. They must delete or decouple the parent source record.

---

## 52.6 Advanced Filtering, Sorting & Search

The list views utilize a comprehensive filtering engine to parse the IndexedDB cache.

### 52.6.1 Filter Panel

Accessed via the Filter icon (⚙️). Users can construct complex compound queries:

\* \*\*Transaction Type:\*\* All, Income Only, Expense Only.

\* \*\*Category:\*\* Dropdown of all 100+ categories (searchable and nested).

\* \*\*Date Range:\*\* Presets (This Month, Last 3 Months, This Year, Last Year) or Custom range pickers.

\* \*\*Payment Method:\*\* Cash, Bank Transfer, Cheque, Digital UPI, Credit, Other.

\* \*\*Payment Status:\*\* Received/Paid, Pending, Partially Received.

\* \*\*Animal Link:\*\* Filter by specific animal to isolate individual costs.

\* \*\*Cost Range:\*\* Dual-slider (Min to Max amount).

\* \*\*Source Type:\*\* Manual vs. Auto-Generated.

### 52.6.2 Sorting & Search

\* \*\*Sort Options:\*\* Date (Latest/Oldest), Amount (Highest/Lowest), Category (Alphabetical), Type (Income/Expense first).

\* \*\*Search Bar:\*\* Real-time text search utilizing the `MiniSearch` indexing engine. Queries against description, category name, vendor name, animal name, and notes.

---

## 52.7 Export & Reporting Functionality

Users can export the currently filtered view directly from the list screen.

\* \*\*Export Scope:\*\* Complete list or currently filtered selection.

\* \*\*PDF Formats:\*\*

\* \*Transaction Register:\* Detailed chronological list of all entries.

\* \*Financial Summary:\* Aggregated totals, charts, and analysis.

\* \*Tax Report:\* Categorized totals optimized for accounting/tax purposes.

\* \*\*Excel/CSV Formats:\*\*

\* \*Complete Data:\* Raw export of all fields.

\* \*Summary by Category:\* Aggregated totals.

\* \*Custom Fields:\* User selects specific columns to include.

---

## 52.8 Empty States & UI Polish

\* \*\*Empty State:\*\* If no transactions exist, the UI displays a Syringe/Money icon with an empty state illustration.

\* \*\*Messaging:\*\* "No financial transactions recorded. Track income and expenses to manage farm finances effectively. Many transactions auto-created from other records.".

\* \*\*Call to Action:\*\* A prominent `\[Add First Transaction\]` button.

\* \*\*Pull-to-Refresh:\*\* Supports native swipe-down gestures to force a sync with Firebase and refresh the IndexedDB cache.

## Prompt:

# 53. Alert System (14 Types)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Business Logic & Notification Engine

\*\*Architectural Role:\*\* Centralized, deterministic event-tracking engine driving user engagement and proactive farm management through a strict 14-type taxonomy.

\*\*Dependencies:\*\* Animal Master System, Breeding & Health Modules, `alerts` table, `dismissed\_alerts\_archive` table, Client-Side Compute Engine.

---

## 53.1 System Overview & Architectural Philosophy

The Alert System is an intelligent, deterministic notification engine designed to ensure timely farm management actions. It operates on a strict taxonomy of 14 alert types categorized into Breeding, Health, and Status events.

A major architectural shift introduced in V11.4 removed all time-dependent fields (`days\_overdue`, `days\_until\_due`, `is\_overdue`) from the database schema to eliminate daily cloud function updates. These fields are now computed entirely client-side on read, resulting in a 77% reduction in Firebase writes (saving approximately 46,500 writes/month).

The system incorporates a \*\*Universal Alert Dismissibility Framework\*\* where alerts can be dismissed or snoozed with mandatory reason tracking, providing farmer control while maintaining strict accountability.

---

## 53.2 Alert Priority & Visual Classification

The system employs a strict 3-tier progressive priority escalation model. The priority is dynamically calculated client-side based on the `due\_date` compared to the current system date.

| Priority Level | Visual Indicator | Urgency | Trigger Condition / Meaning |

| :--- | :--- | :--- | :--- |

| \*\*Red (🔴)\*\* | Red dot / 4px Left Border | \*\*Overdue/Critical\*\* | Immediate action required. Past the scheduled due date or represents a critical health emergency. Card features a subtle 2-second pulsing animation. |

| \*\*Orange (🟠)\*\* | Orange dot / Left Border | \*\*Due Today / Important\*\* | Prompt action needed. Scheduled for the current date or represents a high-priority warning. |

| \*\*Yellow (🟡)\*\* | Yellow dot / Left Border | \*\*Upcoming\*\* | Advance preparation. Due within the next 1-7 days based on user-configured advance notice settings. |

---

## 53.3 The 14 Alert Types (Complete Specification)

The application utilizes exactly 14 tightly defined alert types, divided into three operational categories.

### 53.3.1 Breeding Alerts

1. \*\*Heat Expected:\*\*

\* \*\*Trigger:\*\* 2 days before the predicted heat date (configurable 1-3 days before/after). Prediction utilizes a weighted average of the last 3-5 cycles (Strong heat = 1.5x weight, Weak heat = 0.7x weight).

\* \*\*Priority:\*\* Yellow (upcoming) → Orange (on date).

\* \*\*Auto-Clear:\*\* When a new heat or Artificial Insemination (AI) is recorded, or 3 days past the due date.

2. \*\*Calving Expected:\*\*

\* \*\*Trigger:\*\* Generated when a positive Pregnancy Diagnosis (PD) is recorded. Due date is AI Date + 280 days (cows) or 310 days (buffaloes). Alerts 7 days before expected date.

\* \*\*Priority:\*\* Yellow (7 days before) → Orange (3 days before) → Red (on date/overdue).

\* \*\*Auto-Clear:\*\* When a calving record is created.

3. \*\*Calving Overdue:\*\*

\* \*\*Trigger:\*\* 5 days after the expected calving date has passed without a record.

\* \*\*Priority:\*\* Red (Critical). Persistent until resolved.

\* \*\*Auto-Clear:\*\* When a calving record is created.

4. \*\*Breeding Pending:\*\*

\* \*\*Trigger:\*\* Female animal is in "Open" status (not pregnant) for more than 120 days post-calving.

\* \*\*Priority:\*\* Yellow (120-150 days) → Orange (151-180 days) → Red (181+ days).

\* \*\*Auto-Clear:\*\* When a heat or AI event is recorded.

5. \*\*Pregnancy Check (PD) Due:\*\*

\* \*\*Trigger:\*\* 75 days post-AI (configurable 60-90 days) without a PD test result.

\* \*\*Priority:\*\* Yellow (75-80 days) → Orange (80-85 days) → Red (85+ days). Repeats weekly.

\* \*\*Auto-Clear:\*\* When the `pd\_test\_result` is updated to Positive, Negative, or Inconclusive.

### 53.3.2 Health Alerts

6. \*\*Vaccination Due/Overdue:\*\*

\* \*\*Trigger:\*\* Based on the `next\_due\_date` of a previous vaccination record. Alerts 7 days before due.

\* \*\*Priority:\*\* Yellow (7 days before) → Orange (on date) → Red (overdue).

\* \*\*Special Rule:\*\* This is the \*\*ONLY\*\* alert type that can be permanently dismissed without taking the biological action. The dismissed alert will not reappear until the next biological cycle.

\* \*\*Auto-Clear:\*\* When a new vaccination is recorded.

7. \*\*Deworming Due/Overdue:\*\*

\* \*\*Trigger:\*\* Based on `next\_due\_date` (typically 60-90 days). Alerts 5 days before.

\* \*\*Priority:\*\* Yellow (5 days before) → Orange (on date) → Red (overdue).

\* \*\*Special Rule:\*\* NOT dismissible. This ensures critical parasite control is not accidentally skipped.

\* \*\*Auto-Clear:\*\* When a new deworming record is added.

8. \*\*Dehorning Due/Overdue:\*\*

\* \*\*Trigger:\*\* 28 days (4 weeks) after the birth of a \*\*Cow\*\* calf (Buffaloes are strictly excluded).

\* \*\*Priority:\*\* Yellow (4-8 weeks, optimal window) → Orange (8-12 weeks, acceptable) → Red (12+ weeks, past optimal).

\* \*\*Display:\*\* Includes an expandable "Best Practices" info box highlighting anesthesia requirements. Stops generating at 150 days (5 months).

\* \*\*Auto-Clear:\*\* When dehorning is recorded or the animal type changes.

9. \*\*Health Issue Follow-up:\*\*

\* \*\*Trigger:\*\* Generated when `follow\_up\_required = true` on a health record. Alerts 1 day before the scheduled check.

\* \*\*Priority:\*\* Yellow (upcoming) → Orange (on date) → Red (overdue).

\* \*\*Auto-Clear:\*\* When a follow-up health record is added or the original issue outcome is marked as "Resolved".

### 53.3.3 Status Alerts

10. \*\*Barren Status Warning:\*\*

\* \*\*Trigger:\*\* Female animal has not conceived after 120+ days open.

\* \*\*Priority:\*\* Orange (120-150 days) → Red (151+ days).

\* \*\*Auto-Clear:\*\* When pregnancy is confirmed.

11. \*\*Cull Age Approaching:\*\*

\* \*\*Trigger:\*\* Animal is reaching the end of its productive life based on species-specific lifespans and declining production metrics.

\* \*\*Priority:\*\* Yellow.

12. \*\*Dry Period Reminder (3-Phase System):\*\*

\* \*\*Phase 1 (Preparation):\*\* -17 days before drying date. Yellow priority. Dismissible. If dismissed, reappears at Phase 2.

\* \*\*Phase 2 (Active Drying):\*\* -15 to 0 days. Orange priority. Full protocol checklist displayed. Dismissible. Reappears at Phase 3.

\* \*\*Phase 3 (Confirmed):\*\* Day 0. Green priority. Auto-dismisses at Day +1. Triggers status update to "Dry".

13. \*\*Post-Calving Breeding Pending:\*\*

\* \*\*Trigger:\*\* 90 days after calving if no heat or AI is recorded.

\* \*\*Priority:\*\* Orange (90-120 days) → Red (121+ days).

\* \*\*Auto-Clear:\*\* When a heat or AI is recorded.

14. \*\*Severe Health Issue - No Treatment:\*\*

\* \*\*Trigger:\*\* Health record severity is "Severe" or "Critical" with no treatment updates for 24+ hours.

\* \*\*Priority:\*\* Red (Urgent).

\* \*\*Auto-Clear:\*\* When the health record is updated with a treatment protocol, outcome, or progress notes.

---

## 53.4 Universal Dismissal & Snooze Framework

Introduced in V6.1, the Universal Dismissibility framework allows users to interact with alerts flexibly while maintaining farm accountability.

### 53.4.1 The Snooze Functionality

All 14 alert types support "Snoozing".

\* \*\*Behavior:\*\* Snoozing hides the alert from the active list and marks its status as "snoozed".

\* \*\*Options:\*\* 1 Day, 3 Days, 1 Week, "Until Next Cycle" (for recurring events), or a Custom Date.

\* \*\*Reappearance:\*\* The alert automatically returns to the active list upon snooze expiration, recalculating its priority based on the current date.

### 53.4.2 Permanent Dismissal (Vaccinations Only)

\* \*\*Unique Exception:\*\* The `Vaccination Due` alert is the \*only\* alert type that allows for permanent dismissal.

\* \*\*Dismissal Dialog:\*\* Prompts the user with: "This will hide the alert... You can record the action later or reactivate this alert anytime".

\* \*\*Mandatory Reason Tracking:\*\* Users must select a reason (e.g., "Already completed elsewhere", "Veterinarian not available", "Animal sold/deceased", or "Other" with a text field).

\* \*\*System Action:\*\* The alert is moved to the `dismissed\_alerts\_archive`, an activity log entry is generated ("Alert dismissed - \[Reason\]"), and the alert will \*not\* reappear until the next full vaccination cycle.

---

## 53.5 Dismissed Alerts Archive

To preserve data history and accountability, dismissed alerts are retained in a dedicated archive.

\* \*\*Access:\*\* Settings → Alert Management → "Dismissed Alerts Archive".

\* \*\*Display:\*\* List view featuring grayed-out cards with a "DISMISSED" badge, showing the original due date, dismissal date, and the user-provided reason.

\* \*\*Reactivation:\*\* Users can tap "Reactivate" to return the alert to the active Dashboard, recalculating its priority relative to today's date.

\* \*\*Retention Policy:\*\* Entries are automatically purged after 1 year (`retention\_until` field).

---

## 53.6 Display Rules & UI Integration

### 53.6.1 Dashboard Top 6 Sorting Logic

To prevent overwhelming the user, the Dashboard strictly displays only the top 6 most urgent alerts. The sorting logic applies sequentially:

1. \*\*Priority Level:\*\* Red (Critical) → Orange (Important) → Yellow (Upcoming).

2. \*\*Urgency (Due Date):\*\* Within the same priority, the soonest/most overdue date appears first.

3. \*\*Alert Type Hierarchy:\*\* If priority and date are identical, types are sorted hierarchically: Calving Expected (Highest) → Severe Health Issue → Deworming Due → Health Follow-up → Vaccination Due → PD Test Due → Heat Expected → Post-Calving Breeding → Dehorning Due → Barren Alerts → Failed AI Alert → Long-term Treatment Review (Lowest).

### 53.6.2 View All Alerts Page (Screen 5)

\* \*\*Access:\*\* Tapping "View All Alerts" opens a dedicated page containing the complete list.

\* \*\*Filter Panel:\*\* Includes comprehensive multi-select filters for Priority, Alert Type, Specific Animal, Animal Type, Date Range, and a Cost Estimate slider (₹0 - ₹5,000).

\* \*\*Bulk Management:\*\* Users can long-press to select multiple alerts to batch-snooze or export to PDF/Excel.

### 53.6.3 System-Wide Badging

\* \*\*Bottom Navigation:\*\* The "Animals" tab displays a red badge indicating the count of animals with active Red or Yellow alerts.

\* \*\*Animal Profile Indicator:\*\* A 12px dot on the animal's profile photo reflects its highest alert status (Red, Yellow, Green for healthy, Gray for archived).

\* \*\*App Icon Badge:\*\* The PWA utilizes the native Badge API (`navigator.setAppBadge(count)`) to display the unread active alert count directly on the device's home screen app icon.

---

## 53.7 Data Model & Client-Side Computation (V11.4 Schema)

The V11.4 architecture optimized the `alerts` table by storing only static data and delegating time-based logic to the client application, ensuring instant UI rendering and drastically reducing cloud costs.

\*\*Table:\*\* `alerts`

| Field | Type | Constraint | Description |

| :--- | :--- | :--- | :--- |

| `alert\_id` | `UUID` | Primary Key | Firebase Auto-ID |

| `farmer\_id` | `UUID` | Foreign Key | Tenant isolation |

| `animal\_id` | `UUID` | Foreign Key | Associated animal (nullable for farm-wide) |

| `alert\_type` | `Enum` | Required | Maps to the 14 defined alert types |

| `priority` | `Enum` | STATIC | Base priority (red/orange/yellow) at creation |

| `due\_date` | `Date` | STATIC | The anchor date for client-side calculations |

| `dismissible` | `Boolean` | Required | True only for Vaccination alerts |

| `dismissed` | `Boolean` | Default: `false` | True if residing in the archive |

| `dismissal\_reason` | `String` | Optional | Reason code/text from the universal framework |

| `snoozed` | `Boolean` | Default: `false` | True if currently hidden |

| `snooze\_until` | `Date` | Optional | Wake-up trigger date |

| `server\_normalized\_at`| `Timestamp`| System | UTC tracking for chronologic integrity |

\*\*Client-Side Computation Engine (JavaScript):\*\*

On data read, utility functions instantly evaluate the static `due\_date` against the device's `current\_date`:

\* `days\_overdue` = `(current\_date > due\_date) ? (current\_date - due\_date) : 0`

\* `days\_until\_due` = `(current\_date < due\_date) ? (due\_date - current\_date) : 0`

\* `is\_overdue` = `(current\_date > due\_date)`

\* `priority\_color` = Overrides static base priority if a Yellow alert has crossed into Orange/Red thresholds due to time passing.

## Prompt:

# 54. Universal Alert Dismissibility Framework

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Business Logic & Alert Management Engine

\*\*Architectural Role:\*\* Balances user autonomy with biological compliance by managing how and when farmers can silence, postpone, or permanently dismiss system-generated alerts.

\*\*Dependencies:\*\* Alert Engine, Animal Master System, `alerts` table, `dismissed\_alerts\_archive` table, Activity Log System.

---

## 54.1 System Overview & Architectural Philosophy

The Universal Alert Dismissibility Framework was heavily refined across the V6.1 to V11.4.6 updates to solve a critical issue in farm management software: \*\*Alert Fatigue\*\*. If farmers are bombarded with non-actionable or mistimed alerts, they begin ignoring the system entirely.

However, simply allowing users to swipe away alerts creates a liability and compliance risk (e.g., skipping deworming or hiding critical health issues). To resolve this, the framework enforces a \*\*Strict Permission Matrix\*\* combined with \*\*Mandatory Reason Tracking\*\*. While the interface provides a universal interaction pattern for \*snoozing\* alerts, \*permanent dismissal\* is strictly limited to biologically safe scenarios, accompanied by an immutable audit trail.

### 54.1.1 Core Objectives

1. \*\*Reduce Cognitive Overload:\*\* Allow farmers to clear their dashboard of tasks they have intentionally decided not to perform or have performed outside the app.

2. \*\*Enforce Accountability:\*\* Require a documented reason for every dismissal to ensure farm workers cannot hide negligence.

3. \*\*Maintain Compliance:\*\* Hard-block the permanent dismissal of critical biological events (e.g., Deworming, Severe Health Issues).

4. \*\*Context-Aware Reappearance:\*\* Utilize intelligent logic to determine if and when a dismissed alert should return (e.g., the Dry Period 3-Phase logic).

---

## 54.2 The Dismissal Workflow & User Interface

The interaction design provides a consistent, multi-step workflow accessible from any alert card (Dashboard, Animal Profile, or the Show All Alerts page).

### 54.2.1 Activation & Dialog Presentation

\* \*\*Trigger:\*\* The user taps the "Dismiss" (✕) button or selects "Dismiss Alert" from the context menu (⋮) on an alert card.

\* \*\*UI Component:\*\* A centered modal dialog with a semi-transparent backdrop (60% black opacity).

\* \*\*Header:\*\* "Dismiss \[Alert Type\] Alert?" accompanied by a warning icon (⚠️).

\* \*\*Body Text:\*\* "This will hide the alert for \[Animal Name\] (\[Tag\]). You can record the action later or reactivate this alert anytime from the archive."

### 54.2.2 Mandatory Reason Tracking

To finalize a dismissal, the user \*must\* select a reason. This enforces mindful decision-making.

\* \*\*Input Type:\*\* Required Dropdown / Select Menu.

\* \*\*Standardized Options:\*\*

\* \*Already completed elsewhere\* (e.g., Vet administered off-record).

\* \*Veterinarian advised to skip this cycle.\*

\* \*Vaccine / Medicine not available.\*

\* \*Financial constraints.\*

\* \*Animal sold/deceased\* (Prompts the user to update animal status).

\* \*Not applicable for this animal.\*

\* \*Other\* (Selecting this expands a mandatory free-text `textarea` with a 200-character limit).

### 54.2.3 The Snooze Alternative

Within the same dialog, the framework offers a "Snooze" alternative for temporary postponement.

\* \*\*Component:\*\* Checkbox labeled "Remind me again in:".

\* \*\*Options (Dropdown):\*\* 1 Day / 3 Days / 1 Week / 14 Days / Until Next Cycle / Custom Date.

\* \*\*Behavior:\*\* If checked, the action transforms from a "Dismissal" to a "Snooze". The reason field becomes optional.

### 54.2.4 Execution & Feedback

\* \*\*Action Buttons:\*\* `\[Cancel\]` (Gray/Secondary) and `\[Confirm Action\]` (Primary/Action Color).

\* \*\*Post-Execution:\*\*

1. The alert instantly disappears from the active list via a smooth collapse animation.

2. A 10-second Toast Notification appears: "Alert dismissed/snoozed. \[Undo\]".

3. The system executes the database state changes and writes to the Activity Log.

---

## 54.3 Permission Matrix & Reappearance Logic

The framework does not treat all alerts equally. The underlying business logic applies strict rules based on the `alert\_type`.

### 54.3.1 Permanent Dismissal (Vaccinations Only)

\* \*\*Scope:\*\* `Vaccination Due/Overdue` alerts.

\* \*\*Logic:\*\* This is the \*\*ONLY\*\* alert type that can be permanently dismissed.

\* \*\*Biological Rationale:\*\* Vaccinations are preventive. If a farmer misses the window or the vet advises skipping, the biological cycle is essentially reset to the next interval.

\* \*\*Reappearance:\*\* The alert will \*\*NOT\*\* reappear. The system waits until the \*next\* vaccination cycle (e.g., 6 months later) to generate a completely new alert.

### 54.3.2 Strict Snooze-Only (Deworming & Critical Health)

\* \*\*Scope:\*\* `Deworming Due/Overdue`, `Severe Health Issue`.

\* \*\*Logic:\*\* The "Permanent Dismissal" option is completely hidden or disabled for these types. The user may \*only\* utilize the Snooze function.

\* \*\*Biological Rationale:\*\* Parasite control and severe illness require definitive resolution (a recorded treatment). They cannot be skipped safely.

### 54.3.3 Dismissal-Aware Progressive Logic (Dry Period)

\* \*\*Scope:\*\* `Dry Period Reminder` (3-Phase System).

\* \*\*Logic:\*\* The system utilizes the `phase\_1\_dismissed` flag to dynamically alter the UI of subsequent alerts.

\* \*\*If Phase 1 is Dismissed:\*\* The system assumes the farmer is aware and preparing. The Phase 2 alert is downgraded to a \*Passive Indicator\* (no push notification, no red badge) to prevent fatigue.

\* \*\*If Phase 1 is NOT Dismissed:\*\* The system assumes the farmer missed the preparation, and Phase 2 triggers as a high-priority \*Active Alert\*.

### 54.3.4 Event-Cleared Alerts (Breeding)

\* \*\*Scope:\*\* `Heat Expected`, `Calving Expected`, `Breeding Pending`.

\* \*\*Logic:\*\* These can be snoozed, but true dismissal is handled automatically by the system when the prerequisite biological event is recorded (e.g., recording a Calf automatically dismisses the "Calving Expected" alert).

---

## 54.4 The Dismissed Alerts Archive

To preserve data integrity, auditing, and recoverability, dismissed alerts are never deleted immediately. They are moved to a specialized historical view.

### 54.4.1 Archive Interface

\* \*\*Access:\*\* `Settings` → `Alert Management` → `Dismissed Alerts Archive`.

\* \*\*Display Format:\*\* A list view displaying grayed-out (70% opacity) alert cards. Each card features a prominent "DISMISSED" badge.

\* \*\*Card Details:\*\* Shows the original alert type, animal name, original due date, dismissal timestamp, and the specific reason provided by the user.

### 54.4.2 Archive Capabilities

\* \*\*Filtering & Sorting:\*\* Users can filter the archive by Animal, Alert Type, Dismissal Date Range, and Reason Category.

\* \*\*Reactivation (`\[Restore Alert\]`):\*\*

\* Users can tap a button to pull an alert out of the archive and back into active status.

\* \*\*Confirmation:\*\* "Restore alert for \[Animal\]'s vaccination? It will return to your active list immediately."

\* \*\*Dynamic Recalculation:\*\* Because V11.4.6 computes time-dependent fields on read, restoring an alert instantly recalculates its priority (e.g., a Yellow alert dismissed a month ago will restore as a Red overdue alert based on today's date).

\* \*\*Retention Policy:\*\* Archived alerts are subject to an automated background purge after \*\*1 Year\*\* (`retention\_until` field) to optimize database size.

---

## 54.5 Bulk Management Integration

Farmers managing large herds (30+ animals) require bulk operational capabilities for dismissals and snoozes.

\* \*\*Activation:\*\* The user long-presses any alert card to enter Selection Mode, revealing checkboxes.

\* \*\*Bulk Snooze:\*\* The user selects multiple alerts and applies a unified snooze duration (e.g., "Snooze all selected for 3 days").

\* \*\*Bulk Dismissal:\*\*

\* Only valid for homogeneous selections (e.g., selecting only Vaccination alerts).

\* If a user selects a mix of dismissible and non-dismissible alerts, the "Dismiss Selected" button is grayed out with a tooltip: "Selection contains non-dismissible alerts (e.g., Deworming)."

\* A single reason is applied to the entire batch, optimizing data entry for events like farm-wide vaccination camps handled by external agencies.

---

## 54.6 Database Schema & Data Integrity

The framework relies on a normalized dual-table structure to keep the active `alerts` table lightweight and highly performant.

### 54.6.1 Table Updates

1. \*\*`alerts` Table (Active / Snoozed):\*\*

\* `dismissible` (Boolean): Defines if the specific alert type permits permanent dismissal.

\* `snoozed` (Boolean): Flag indicating hidden status.

\* `snooze\_until` (Timestamp): The wake-up date for the alert.

\* `phase\_1\_dismissed` (Boolean): Specialized flag for Dry Period progression logic.

2. \*\*`dismissed\_alerts\_archive` Table (Historical):\*\*

\* `archive\_id` (UUID, PK)

\* `alert\_id` (UUID, FK): Link to the original alert data.

\* `dismissal\_reason` (Text): Standardized enum/string.

\* `dismissal\_notes` (Text): Custom user input.

\* `dismissed\_by` (UUID): Tracks the specific device/user.

\* `retention\_until` (Date): Auto-calculated as `dismissal\_date + 365 days`.

### 54.6.2 Offline Sync & Conflict Resolution

Dismissal and snooze actions are highly time-sensitive.

\* \*\*Sync Priority:\*\* Dismissals are treated as \*\*Tier 2 (High Priority)\*\* in the background sync queue, ensuring that an alert dismissed on a smartphone is quickly hidden on a synced tablet.

\* \*\*Conflict Resolution (LWW):\*\* If Device A snoozes an alert for 3 days, and Device B snoozes the same alert for 7 days while offline, the system uses the `server\_normalized\_at` timestamp of the action. The most recently submitted action overwrites the previous state upon syncing.

## Prompt:

# 55. Dismissed Alerts Archive

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Historical Audit & Data Management View

\*\*Architectural Role:\*\* Ensures compliance, accountability, and recoverability for user-dismissed system alerts while keeping the active operational dashboard uncluttered.

\*\*Dependencies:\*\* Alert Engine, Universal Alert Dismissibility Framework, `dismissed\_alerts\_archive` table, Activity Log System.

---

## 55.1 System Overview & Objectives

Introduced in V6.1 and refined through the V11.4.6 architecture, the Dismissed Alerts Archive serves as a critical compliance and historical tracking module. While the Universal Alert Dismissibility Framework allows farmers to clear specific alerts (primarily Vaccination Due alerts) from their active dashboard to reduce alert fatigue, regulatory and operational accountability mandates that these dismissals are not permanently deleted immediately.

The Archive provides a dedicated, searchable repository for all dismissed (and snoozed) alerts, capturing the exact timestamp, the user who performed the action, and the mandatory reason provided.

### 55.1.1 Core Objectives

1. \*\*Auditability & Compliance:\*\* Maintain an immutable record of why critical preventive tasks (like vaccinations) were skipped or delayed.

2. \*\*Recoverability:\*\* Allow users to instantly reactivate an alert if it was dismissed by mistake or if farm circumstances change.

3. \*\*Data Lifecycle Management:\*\* Automatically purge historical dismissal records after a 1-year retention period to optimize database storage.

---

## 55.2 Database Schema: `dismissed\_alerts\_archive`

The archive relies on a dedicated, normalized table to keep the active `alerts` table lightweight and performant.

| Field Name | Data Type | Constraint / Default | Description |

| :--- | :--- | :--- | :--- |

| `archive\_id` | `UUID` | Primary Key | Firebase Auto-ID unique identifier. |

| `farmer\_id` | `UUID` | Foreign Key, Index | Owner reference for strict tenant isolation. |

| `alert\_id` | `UUID` | Foreign Key | Link to the original alert data. |

| `animal\_id` | `UUID` | Foreign Key, Index | Reference to the associated animal. |

| `alert\_type` | `Enum` | Required, Index | The specific classification of the alert (e.g., Vaccination Due). |

| `dismissed\_at` | `Timestamp` | Required, Index | Exact UTC time the dismissal action occurred. |

| `dismissed\_by` | `UUID` | Foreign Key | User/Device ID that executed the dismissal. |

| `reason\_code` | `Enum` | Required | Standardized reason category (e.g., "Vaccine not available"). |

| `reason\_text` | `Text` | Optional | Custom input if the reason was marked "Other". |

| `snoozed\_duration` | `Integer` | Optional | Number of days if the alert was snoozed rather than permanently dismissed. |

| `snooze\_until` | `Timestamp` | Optional | The calculated wake-up date for snoozed alerts. |

| `reactivated\_at` | `Timestamp` | Optional | Timestamp if the alert is pulled back to active status. |

| `reactivated\_by` | `UUID` | Optional | User ID who restored the alert. |

| `original\_due\_date`| `Date` | Required | The biological due date of the original alert. |

| `created\_at` | `Timestamp` | System | Record creation timestamp. |

| `retention\_until` | `Date` | System | Auto-calculated as `created\_at` + 365 days. |

| `firebase\_synced` | `Boolean` | System | Cloud synchronization status. |

---

## 55.3 Access & Navigation

The archive is intentionally decoupled from the primary daily workflow to maintain focus, but remains easily accessible for audits.

\* \*\*Primary Access Route:\*\* `Settings` → `Alert Management` → `Dismissed Alerts Archive`.

\* \*\*Alternative Access:\*\* From the "Show All Alerts" screen (Screen 5), users can access it via the More Options (⋮) menu → "View Snoozed/Dismissed".

---

## 55.4 Screen Layout & User Interface

### 55.4.1 Header & Summary Statistics

\* \*\*Header:\*\* Features a back navigation button, the title "Dismissed Alerts Archive", and the subtitle "View previously dismissed alerts".

\* \*\*Summary Statistics (Top Section):\*\* A quick-glance visual grid displaying:

\* \*\*Total dismissed alerts:\*\* Overall count.

\* \*\*Dismissed this month:\*\* Recent velocity metric.

\* \*\*Most dismissed type:\*\* Dynamic text identifying systemic bottlenecks (e.g., "Most common: Vaccination Due").

### 55.4.2 List View & Card Design

To clearly differentiate archived items from active alerts, the UI applies strict visual dimming.

\* \*\*Card Styling:\*\* The background is set to a light gray (`#F3F4F6`) with the entire card's opacity reduced to 0.7.

\* \*\*Status Badge:\*\* A prominent gray badge reading "DISMISSED" is displayed.

\* \*\*Information Hierarchy:\*\*

\* Animal name and tag (bold, prominent).

\* Alert type and description.

\* Dismissal date displayed with relative time (e.g., "Dismissed 3 days ago").

\* The explicit \*\*Dismissal Reason\*\* provided by the user (including custom text if applicable).

\* Original due date.

\* If the alert was snoozed rather than dismissed, a badge reads "Snoozed until \[Date\]".

---

## 55.5 Filtering & Sorting System

Given that the archive stores a year's worth of data, robust retrieval tools are integrated.

\* \*\*Filter Bar:\*\*

\* \*\*Animal:\*\* Searchable, multi-select dropdown to audit a specific animal's history.

\* \*\*Alert Type:\*\* Multi-select checkboxes for all 14 alert categories.

\* \*\*Date Range:\*\* Custom date pickers targeting the `dismissal\_date`.

\* \*\*Reason:\*\* Dropdown targeting the `reason\_code`.

\* \*\*Status Filter:\*\* Toggle between All / Dismissed / Snoozed.

\* \*\*Sort Options:\*\* Users can sort by Dismissal Date (Newest/Oldest first), Alert Type, or Animal Name.

---

## 55.6 State Transitions & Reactivation Workflows

The archive is not a read-only graveyard; it permits bidirectional data flow back to the active operational state.

### 55.6.1 Reactivating a Dismissed Alert

If a farmer acquires a previously unavailable vaccine, they can restore the alert to prompt the workflow.

1. \*\*Trigger:\*\* User taps the primary `\[Restore Alert\]` or `\[Reactivate\]` button on an archive card.

2. \*\*Confirmation Dialog:\*\* "Restore alert for \[Animal Name\]'s \[Alert Type\]? This alert will return to your active alerts list.".

3. \*\*System Action:\*\*

\* The alert is moved from the archive back to the active `alerts` table.

\* \*\*Dynamic Recalculation:\*\* Because V11.4.6 computes time-dependent fields dynamically on read, the system instantly recalculates the alert's priority based on the \*current\* date versus the `original\_due\_date`. (e.g., A Yellow alert dismissed a month ago will instantly restore as a Red overdue alert).

\* The `reactivated\_at` timestamp is written.

\* An Activity Log entry is generated: "Alert reactivated: \[Alert Type\] for \[Animal Name\]".

### 55.6.2 Waking Up a Snoozed Alert

\* \*\*Trigger:\*\* User taps `\[Wake Up Now\]` on a snoozed alert.

\* \*\*Confirmation:\*\* "End Snooze? This will wake up the alert immediately instead of \[Date\].".

\* \*\*System Action:\*\* The snooze parameters are cleared, and the alert instantly returns to the active Dashboard.

### 55.6.3 Permanent Deletion from Archive

\* \*\*Trigger:\*\* User taps `\[Delete Permanently\]`.

\* \*\*Strong Confirmation:\*\* "Permanently delete from archive? This cannot be undone. This does NOT reactivate the alert.".

\* \*\*Action:\*\* The record is hard-deleted from the database, satisfying right-to-delete privacy requirements.

---

## 55.7 Bulk Management & Compliance Export

To support herd-wide management and formal audits (e.g., cooperative compliance checks), the archive supports batch operations.

\* \*\*Bulk Selection:\*\* Users can long-press a card to enter selection mode, revealing checkboxes.

\* \*\*Bulk Actions:\*\* Includes `\[Reactivate Selected\]` and `\[Delete Selected\]`.

\* \*\*Export Archive:\*\* Users can tap `\[Export Archive\]` to generate a formal report.

\* \*\*Formats:\*\* PDF or Excel/CSV.

\* \*\*Contents:\*\* All dismissed alert details, original dates, dismissal dates, and specifically the recorded reasons.

\* \*\*Use Case:\*\* Acts as a compliance audit trail to prove to veterinarians or dairy cooperatives why certain protocols were skipped.

---

## 55.8 Data Retention & Auto-Cleanup Policy

To prevent the `dismissed\_alerts\_archive` table from causing local IndexedDB bloat over multiple years, a strict data lifecycle is enforced.

\* \*\*Retention Period:\*\* Records are retained for exactly \*\*1 year\*\* from their dismissal date.

\* \*\*Background Purge:\*\* The V11.4 client-side scheduled background task (running at 2:00 AM) evaluates the `retention\_until` field.

\* \*\*Execution:\*\* Any record where `retention\_until < current\_date` is automatically hard-deleted from both local and cloud storage.

---

## 55.9 Empty State

If the farmer has never dismissed an alert, or if all archive records have been purged/reactivated, the system displays a positive empty state.

\* \*\*Visual:\*\* An empty archive box illustration or a checkmark.

\* \*\*Message:\*\* "No Dismissed Alerts".

\* \*\*Subtext:\*\* "Alerts you dismiss will appear here for reference.".

\* \*\*Educational Note:\*\* "Only Vaccination Due alerts can be dismissed. All others must be completed or snoozed.".

## Prompt:

# 56. Dry Period Alert System (3-Phase)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Automation & Preventive Health Workflow

\*\*Architectural Role:\*\* An intelligent, context-aware scheduling engine designed to manage the biological transition of pregnant dairy animals from lactation to resting phase, utilizing "Dismissal-Aware Logic" to prevent alert fatigue.

\*\*Dependencies:\*\* Pregnancy Detection System, Alert Engine, Individual Animal Profile, Bi-Monthly Milk Recording System, User Preferences.

---

## 56.1 System Overview & Objectives

The Dry Period Alert System automates one of the most critical lifecycle transitions in dairy farming. Stopping lactation (drying off) before calving is essential for udder tissue regeneration, colostrum production, and the health of the upcoming calf.

Introduced as a multi-phase system and highly refined in V11.3/V11.4 to include \*\*Dismissal-Aware Logic\*\*, this module provides a 3-step guided workflow (Preparation → Active Drying → Confirmed). It adapts its invasiveness based on how the farmer interacts with the initial notifications, ensuring critical awareness without overwhelming the user interface.

---

## 56.2 Core Calculation & Trigger Logic

The entire 3-phase lifecycle is mathematically anchored to a single biological data point: the `expected\_calving\_date`.

### 56.2.1 Formula & Initialization

\* \*\*Trigger Condition:\*\* An animal enters the `Pregnant` status following a positive Pregnancy Diagnosis (PD) test.

\* \*\*Drying Date Calculation:\*\*

\* \*\*Cows (Bovine):\*\* `expected\_calving\_date` minus \*\*75 days\*\* (2.5 months standard dry period).

\* \*\*Buffaloes (Bubaline):\*\* `expected\_calving\_date` minus \*\*90 days\*\* (3 months standard dry period).

\* \*\*Timestamp Integrity:\*\* All calculations strictly utilize `server\_normalized\_at` to prevent timezone drifting and device clock manipulation errors.

---

## 56.3 The 3-Phase Alert Lifecycle

The system progresses through three distinct operational phases, adjusting the UI urgency as the target date approaches.

### 56.3.1 Phase 1: Preparation Alert (Day -17 to -16)

Provides advance notice to allow the farmer to plan dietary and routine changes.

\* \*\*Trigger Date:\*\* Calculated Drying Date minus 17 days.

\* \*\*Priority & Visuals:\*\* 🟡 Yellow (Upcoming/Informational). Non-urgent.

\* \*\*Title:\*\* "Prepare for Drying: \[Animal Name\]".

\* \*\*Message:\*\* "Start mental and physical preparation for dry period. Drying process begins in 15 days. Review best practices now.".

\* \*\*UI Actions:\*\* `\[View Best Practices\]`, `\[Dismiss\]`, `\[Snooze 3 Days\]`.

\* \*\*Best Practices Content (Expandable):\*\* Features protocols for gradual feed reduction, milking frequency adjustments, udder health monitoring, and visual production decline curves.

\* \*\*Data Flag:\*\* If the user dismisses this alert, the system logs `phase\_1\_dismissed: true` alongside the `dismissed\_date`. This is a critical variable for Phase 2.

### 56.3.2 Phase 2: Active Drying (Day -15 to Day 0) - Dismissal-Aware

The core actionable phase where milking ceases. The UI adapts based on the farmer's interaction with Phase 1.

\*\*Scenario A: Phase 1 WAS Dismissed (Passive Mode)\*\*

The system assumes the farmer has acknowledged the timeline and is handling the protocol independently.

\* \*\*Alert Dashboard:\*\* No active alert card is shown. Alert counts do not increment.

\* \*\*Notifications:\*\* Completely suppressed (No push, SMS, or in-app polling).

\* \*\*Animal Profile Indicator:\*\* A quiet 🔵 Blue indicator appears on the Animal Profile reading "Drying Process Active" with a countdown ("Days until dry: 12"). It features a `\[View Drying Protocol\]` button for on-demand access.

\*\*Scenario B: Phase 1 WAS NOT Dismissed (Active Mode)\*\*

The system assumes the farmer missed the preparation phase and requires active reminders.

\* \*\*Alert Dashboard:\*\* An active alert card appears on Day -15.

\* \*\*Priority & Visuals:\*\* 🟠 Orange (Action Required). Features an animated pulse.

\* \*\*Title:\*\* "Drying Process Underway: \[Animal Name\]".

\* \*\*Message:\*\* "Reduce milking frequency now according to protocol. Follow drying checklist daily.".

\* \*\*UI Actions:\*\* `\[View Protocol\]`, `\[Mark Complete Early\]`, `\[Dismiss\]`, `\[Extend Drying Period\]`.

\* \*\*Interactive Checklist:\*\* "Days 15-11: Reduce to once daily", "Days 10-6: Every other day", "Days 5-1: Stop milking completely".

### 56.3.3 Phase 3: Animal Now Dry - Status Confirmed (Day 0)

The biological milestone is reached. The system executes background state changes and provides a final, non-intrusive confirmation.

\* \*\*Trigger Date:\*\* The exact calculated Drying Date at midnight local time.

\* \*\*Priority & Visuals:\*\* 🟢 Green (Confirmation/Success).

\* \*\*Format:\*\* Delivered as a brief Toast Notification on app launch rather than a persistent card: \*"✓ \[Animal Name\] is now dry. Calving expected in \[X\] days."\* (Duration: 5 seconds).

\* \*\*Post-Dry Care Content:\*\* An optional `\[View Care Guidelines\]` link details daily udder monitoring, body condition management, and late pregnancy nutrition.

\* \*\*Auto-Dismissal:\*\* The Phase 3 alert/toast completely auto-dismisses 1 day after the Drying Date (at midnight) to prevent dashboard clutter.

---

## 56.4 Alert Reappearance & State Matrix

The following logic table dictates how the alert behaves if the user attempts to hide it.

| Phase | Days Before Dry | User Dismissed Phase 1? | Phase 2 Behavior | Reappears Day 0? | Auto-Dismiss |

| :--- | :--- | :--- | :--- | :--- | :--- |

| \*\*Phase 1 Prep\*\* | -17 to -16 | Yes (Dismissed) | Passive indicator only | Yes (Toast only) | No |

| \*\*Phase 1 Prep\*\* | -17 to -16 | No (Ignored) | Transitions to Phase 2 Active | Yes (Toast only) | No |

| \*\*Phase 2 Active\*\* | -15 to 0 | Phase 1 Dismissed | Passive Mode (Profile only) | Yes (Toast) | No |

| \*\*Phase 2 Active\*\* | -15 to 0 | Phase 1 Not Dismissed| Active Alert (Orange Priority) | Yes (Toast) | No |

| \*\*Phase 2 Active\*\* | -15 to 0 | Dismissed during Ph. 2 | Transitions to Passive instantly | Yes (Toast) | No |

| \*\*Phase 3 Dry\*\* | Day 0 | Either Scenario | Brief toast confirmation only | No | Day +1 |

\*Reference: Compiled from source metrics.\*

---

## 56.5 Business Logic & Cross-Module Integration

The Dry Period system is deeply embedded into the application's core data models, automatically triggering constraints in other modules.

### 56.5.1 Automatic Status & Data Mutations

\* \*\*Day 0 Execution:\*\* At midnight on Phase 3, the `animals` table updates automatically:

\* `production\_stage` changes from `"Milking"` to `"Dry"`.

\* `is\_milking` boolean flag is set to `false`.

\* \*\*Activity Log:\*\* Generates a system entry: \*"\[Animal Name\] entered dry period automatically on \[Date\]"\*.

\* \*\*Post-Calving Reversion:\*\* Upon logging a calving record, the animal spends 7 days in the `"Recently Calved"` status before automatically reverting to `"Milking"`.

### 56.5.2 Production Recording Blocker

To enforce data integrity, the system hard-blocks invalid data entry.

\* \*\*Validation Check:\*\* When the user attempts to log milk (Individual or Bi-Monthly) for a specific animal.

\* \*\*Condition:\*\* IF `production\_stage === 'Dry'`.

\* \*\*Action:\*\* The form blocks submission.

\* \*\*Error Message:\*\* \*"\[Animal Name\] is in dry period. Cannot record production until after calving. Expected calving: \[Date\] (\[X\] days remaining)."\*.

### 56.5.3 Extended Milking (Past Due Date)

If the animal is still manually marked as `Milking` past the calculated drying date:

\* \*\*Trigger:\*\* `calculated\_dry\_date < current\_server\_time` AND `production\_stage === 'Milking'`.

\* \*\*Action:\*\* An Orange priority warning triggers: \*"Calculated drying date was \[Date\]. Animal still producing milk. Extending milking reduces dry period and may affect next lactation."\*.

\* \*\*Resolution Options:\*\* `\[Mark as Dry Now\]`, `\[Extend Milking Period\]` (adjusts date forward by 7/14 days), or `\[Recalculate Calving Date\]`.

---

## 56.6 Edge Case Handling & Overrides

### 56.6.1 Early Drying (User-Initiated Manual Override)

Farmers may need to dry an animal early due to low yield or health issues.

\* \*\*Action:\*\* User manually updates `production\_stage` to `Dry` before the calculated date.

\* \*\*Dialog Prompt:\*\* "Drying \[Animal Name\] Early? Calculated drying date is \[Date\]. You're marking dry early.".

\* \*\*Mandatory Reason:\*\* Dropdown required (Health issue, Low production, Veterinary advice, Other).

\* \*\*System Action:\*\* Overwrites `drying\_date`. Recalculates `expected\_calving\_date` relative to the new manual date (+75/90 days).

\* \*\*Welfare Warning (>100 Days Early):\*\* If dried >100 days before expected calving, a strict warning blocks the action unless a "Veterinarian recommended" checkbox is ticked, flagging the data health audit.

### 56.6.2 Pregnancy Loss / Abortion

If a subsequent PD Test marks the animal as "Not Pregnant" (Negative) after a dry period cycle was initiated:

\* \*\*Action:\*\* `production\_stage` changes to `Open`.

\* \*\*Alert Wipe:\*\* All pending Phase 1/2/3 Dry Period alerts are instantly auto-cancelled and dismissed.

\* \*\*Log:\*\* "Pregnancy status changed to Not Pregnant - dry period alerts cancelled automatically.".

### 56.6.3 Animal Sold or Deceased

If the animal leaves the farm during an active dry period:

\* \*\*Action:\*\* All active dry period alerts auto-dismiss.

\* \*\*Historical Record:\*\* The dry period is flagged as `incomplete\_reason: 'animal\_sold'` or `'animal\_deceased'` to preserve statistical accuracy for farm analytics.

---

## 56.7 Configuration & User Preferences

Farmers can override the default Dismissal-Aware ("Smart") logic via \*\*Settings → Alerts → Dry Period Notifications\*\*.

1. \*\*⦿ Smart (Default):\*\* Respects Phase 1 dismissals. Uses active/passive modes.

2. \*\*○ Always Active:\*\* Disables passive mode. All phases show active, colored alert cards and trigger push notifications regardless of previous dismissals (designed for users wanting maximum oversight).

3. \*\*○ Passive Only:\*\* Completely mutes Phase 1 and 2 alert cards. Only shows blue indicators on the animal profile. Only the Phase 3 confirmation toast is shown globally.

---

## 56.8 UI/UX & Notification Delivery

### 56.8.1 Delivery Timings

To align with the farmer's daily workflow, push/SMS notifications are scheduled intelligently:

\* \*\*Phase 1 & 2 (Prep/Active):\*\* Delivered at \*\*8:00 AM\*\* local time (ideal for morning planning and protocol adjustments).

\* \*\*Phase 3 (Confirmed):\*\* Delivered at \*\*6:00 PM\*\* local time (typically after the evening milking session, confirming that no milk was produced that day).

### 56.8.2 Dashboard & Analytics Integration

\* \*\*Quick Stats Widget:\*\* The Dashboard displays a counter: \*"X animals entering dry period this month"\*. Tapping this filters the animal list to subjects actively in Phase 1 or 2.

\* \*\*Color Syntax:\*\* When viewing the filtered list, animals are color-coded: Green (Phase 1), Orange (Phase 2), Blue (Phase 3/Currently Dry).

\* \*\*Dry Period Report:\*\* A dedicated analytics report tracks farm-wide average dry period lengths (benchmarking against the 60-75 day standard) and tracks any recorded health complications that arose during drying.

## Prompt:

# 57. Show All Alerts Page (Screen 5)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Major Application Screen (List & Management View)

\*\*Screen Route:\*\* `/alerts/all`

\*\*Architectural Role:\*\* Centralized mission control hub for farm-wide automated reminders, task prioritization, and bulk management. Drives proactive farm management through a heavily filtered, locally computed, and AI-enhanced interface.

\*\*Dependencies:\*\* Alert Engine, Animal Master System, AI Integration System (Gemini API), IndexedDB (`alerts` table), Client-Side Computation Engine.

---

## 57.1 Screen Overview & Navigation Context

The "Show All Alerts" page provides comprehensive visibility and control over all active system-generated reminders, transcending the dashboard's limited 6-entry display.

\* \*\*Primary Access Route:\*\* Dashboard → Alerts & Reminders Section → `\[View All Alerts\]` button.

\* \*\*Secondary Access Route:\*\* Individual Animal Profile → Active Alerts Card → `\[View All Alerts\]` button (auto-filters results for that specific animal).

\* \*\*Back Navigation:\*\* Context-aware; returns to the Dashboard or Animal Profile depending on the entry point.

---

## 57.2 Header & AI Context Integration

The header adheres to the V9.0+ universal fixed-header pattern, remaining visible during vertical scrolling.

\* \*\*Left Section:\*\* Back arrow button.

\* \*\*Center Section:\*\* Title (`All Alerts`), alongside a dynamically updating count reflecting the currently applied filters (e.g., `(24)` total or `(8)` filtered).

\* \*\*Right Section:\*\*

\* 🔍 \*\*Search Icon:\*\* Opens the global search overlay.

\* ✨ \*\*AI Assistant Icon:\*\* Opens the Gemini AI chat interface pre-loaded with alert-management context.

\* ⚙️ \*\*Settings Icon:\*\* Direct access to Alert Preferences (advance notice days, snooze defaults).

\* ⋮ \*\*More Options:\*\* Context menu for bulk selection, export, and link to "View Dismissed Alerts".

### 57.2.1 AI Context Awareness

When the AI icon is tapped from this screen, the assistant initiates with: \*"Viewing alerts. I can help prioritize tasks, explain alerts, or suggest actions."\*

\*\*Pre-loaded Suggestion Chips:\*\*

\* \*"Which alerts are most urgent?"\*

\* \*"Create a task schedule from my alerts"\*

\* \*"Show me all overdue health alerts"\*

\* \*"Which animals need attention?"\*

---

## 57.3 Alert Statistics & Insight Card

Positioned at the top of the page below the header, this non-collapsible card provides an immediate, at-a-glance summary of the alert landscape.

### 57.3.1 KPI Grid (4-Column Layout)

\* \*\*Total Alerts:\*\* Displayed in Blue. Count of all active alerts.

\* \*\*Overdue (🔴 Red):\*\* Critical alerts past their due date. \*Tappable to instantly apply the Overdue filter.\*

\* \*\*Due Today (🟠 Orange):\*\* Action needed before the end of the day. \*Tappable to apply the Today filter.\*

\* \*\*Upcoming (🟡 Yellow):\*\* Scheduled within 1-7 days. \*Tappable to apply the Upcoming filter.\*

### 57.3.2 Additional Insights Row

\* \*\*Most Common Alert:\*\* e.g., \*"Most common: \*\*Vaccination Due\*\* (9 alerts)"\*.

\* \*\*Animals Needing Attention:\*\* e.g., \*"\*\*12 animals\*\* need attention"\*. Tapping this expands an inline list of affected animals (e.g., "Ganga (3 alerts), Lakshmi (2 alerts)...") which can be tapped to filter the view.

\* \*\*Trend Indicator:\*\* Small arrow (↑/↓) showing volume trend (e.g., "3 more than yesterday" in red/green).

---

## 57.4 Quick Filter Tabs & Sorting Logic

Below the statistics card sits a horizontal, non-scrollable row of Quick Filter tabs designed for instant state switching.

### 57.4.1 Quick Tabs

1. \*\*\[All\]:\*\* Solid blue when active. Shows all alerts (Default).

2. \*\*\[Overdue\]:\*\* Red accent. Shows only past-due alerts (Highest priority).

3. \*\*\[Today\]:\*\* Orange accent. Shows alerts strictly due today.

4. \*\*\[Upcoming\]:\*\* Amber/Yellow accent. Shows alerts due in 1-7 days.

\*Interaction:\* Tapping a tab triggers a smooth 200ms slide animation for the active indicator. The list resets to the top, and counts update in real-time.

### 57.4.2 Priority-First Hierarchical Sorting

The list employs a deterministic sorting algorithm on initial load:

1. \*\*Level 1 (Priority):\*\* 🔴 Red (Top) → 🟠 Orange → 🟡 Yellow.

2. \*\*Level 2 (Urgency/Date):\*\* Within Red/Yellow, sorted by the absolute distance from the current date (most overdue or soonest due first). Orange (Today) sorted chronologically.

---

## 57.5 Alert List Display & Card Anatomy

Alerts are rendered as distinct, vertically stacked cards with a white background (`#FFFFFF`), 12px rounded corners, and a subtle elevation shadow (`0 2px 4px rgba(0,0,0,0.1)`).

### 57.5.1 Left Section (Priority Indicator)

\* A 4px solid left border matching the priority color (Red/Orange/Yellow).

\* A 16px diameter colored dot. \*\*Red (Overdue) dots feature a subtle 2-second pulsing animation\*\* to draw attention.

### 57.5.2 Center Section (Alert Content)

\* \*\*Line 1 (Primary):\*\* `\*\*\[Alert Type\]\*\* for \*\*\[Animal Name\]\*\* (\[Tag\])`. The animal name is rendered in primary blue (`#3B82F6`) and acts as a tappable link to the Individual Animal Profile.

\* \*\*Line 2 (Status):\*\* `\*\*\[Status Detail\]\*\* | Due date: \[Date\]`. Varies contextually (e.g., `\*\*12 days overdue\*\* | Due: Nov 10` in Red; `\*\*Due today\*\* | Scheduled: Nov 25` in Orange).

\* \*\*Line 3 (Context):\*\* Alert-specific metadata (e.g., `Vaccine: FMD | Last dose: Oct 15`). For Dry Period alerts, it displays the current phase and countdown.

### 57.5.3 Right Section (Quick Actions)

Three horizontal, 36x36px icon buttons align to the right:

1. 🕐 \*\*Snooze Icon:\*\* Opens the snooze bottom sheet.

2. ⚡ \*\*Quick Action Icon:\*\* Opens the specific pre-filled data entry form (e.g., Vaccination Form).

3. ⋮ \*\*More Options Icon:\*\* Context menu for specific overrides.

---

## 57.6 Interactive Workflows & State Management

### 57.6.1 Alert Detail Popup (Modal)

Tapping the body of an alert card opens a centered modal overlay (60% opacity backdrop with background blur).

\* \*\*Content:\*\* Large due date display, context-specific recommended actions (e.g., "View heat detection guide"), and an \*\*AI-Enhanced Historical Pattern\*\* section for recurring alerts (e.g., "Vaccination compliance: Usually 3 days late").

\* \*\*Primary Action Buttons:\*\* Full-width buttons for `\[Record Action Now\]`, `\[View Animal Profile\]`, and `\[Snooze Alert\]`.

### 57.6.2 The Snooze System

Triggered via the clock icon or modal button. Opens a bottom sheet menu:

\* \*\*Options:\*\* `For 1 Day`, `For 3 Days`, `For 1 Week`, `Until Next Cycle` (for recurring tasks), or `Custom Date`.

\* \*\*State Impact:\*\* Removes the alert from the active UI, updates the `snoozed` flag, sets the `snooze\_until` timestamp, and writes an Activity Log entry.

### 57.6.3 Dismissal System (Strict Constraints)

Per system architecture, \*\*only Vaccination Due alerts can be permanently dismissed\*\*.

\* \*\*UI Trigger:\*\* `\[Dismiss This Alert\]` red text link in the detail popup.

\* \*\*Confirmation Dialog:\*\* Displays a strong warning: \*"This alert will NOT reappear until the next vaccination cycle."\*.

\* \*\*Reason Tracking:\*\* Requires selecting/inputting a reason (e.g., "Vaccine not available", "Administered off-record").

\* \*\*Database Action:\*\* Migrates the record to the `dismissed\_alerts\_archive` table, logging the user ID and timestamp.

---

## 57.7 Comprehensive Filtering & Sorting Engine

Accessed via the `⚙️ Filter` or `Sort` buttons, this system parses the client-side cache for instantaneous (<200ms) results.

### 57.7.1 Slide-in Filter Panel (6 Sections)

1. \*\*Priority (Multi-select):\*\* Overdue (Red), Due Today (Orange), Upcoming (Yellow).

2. \*\*Alert Type (Multi-select):\*\* 14 categorized types (Health, Breeding, Status) with quick options like "Select All Health".

3. \*\*Animal (Single Select):\*\* Searchable dropdown showing only animals with current alerts.

4. \*\*Animal Type (Multi-select):\*\* Cow, Buffalo, Heifer, Bull, Calf.

5. \*\*Due Date Range:\*\* Presets (Overdue only, Today, This week) and Custom Date Pickers.

6. \*\*Cost Estimate (Slider - V9.0):\*\* ₹0 - ₹5,000 range. Allows budget-conscious task prioritization.

### 57.7.2 Sorting Options

Selectable via radio buttons:

1. Priority (Most Urgent) - Default

2. Date (Soonest First)

3. Date (Latest First)

4. Animal Name (A-Z)

5. Animal Name (Z-A)

6. Alert Type

7. Cost (Highest First)

8. Cost (Lowest First)

---

## 57.8 Bulk Management System

To support herd-wide management (e.g., mass vaccination days), users can execute bulk actions.

\* \*\*Activation:\*\* Long-press any alert card (>1 second) or tap "Select" in the header.

\* \*\*UI Shift:\*\* Header transforms to show a dynamic selection counter (e.g., "8 selected"). Checkboxes appear on the left of all cards.

\* \*\*Bottom Toolbar Actions:\*\*

\* `\[Snooze Selected\]`: Applies a uniform snooze duration to all chosen alerts.

\* `\[Dismiss Selected\]`: Strictly validates that \*only\* Vaccination alerts are in the selection batch; blocked otherwise.

\* `\[Export Selected\]`: Pipes the selected batch directly into the Export Dialog.

---

## 57.9 Export Functionality & AI Summaries

Users can generate compliance and planning documents directly from the list.

\* \*\*Export Scope:\*\* All Alerts, Selected Only, Overdue Only, or Filtered View.

\* \*\*Format:\*\* PDF or Excel/CSV.

\* \*\*Grouping:\*\* Priority, Alert Type, Animal, or Chronological.

\* \*\*AI Enhancement (V9.0):\*\* Checking `\[Add AI-generated summary and insights\]` utilizes the Gemini API to analyze the exported dataset. It prepends an executive summary to the PDF containing priority analysis, cost summaries, and actionable recommendations.

---

## 57.10 Data Architecture & Performance Rules

\* \*\*Client-Side Computation (V11.4 Architecture):\*\* The fields `days\_overdue`, `days\_until\_due`, and `is\_overdue` are \*\*not\*\* stored in the database. They are calculated dynamically by client-side JavaScript on read via the `server\_normalized\_at` comparative logic against the static `due\_date`. This guarantees 0 Firebase writes for time-passing, saving \~46,500 operations monthly.

\* \*\*Performance Benchmarks:\*\*

\* Initial load of alerts list: `<200ms`.

\* Filter application: `<200ms`.

\* Alert detail popup rendering: `<100ms`.

\* \*\*Empty State:\*\* If the active alert list is 0, the UI displays a celebration emoji or empty bell icon with the message: \*"No Active Alerts - Your farm is all caught up!"\* and provides a link to review the Dismissed Alerts Archive.

## Prompt:

# 58. Activity Log System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Management & Audit Trail Module

\*\*Architectural Role:\*\* A central, chronological ledger that tracks every user action, AI interaction, and system-generated event across the farm, serving as the definitive operational audit trail and timeline engine.

\*\*Dependencies:\*\* All CRUD Modules (Animal Master, Breeding, Health, Milk, Financial), AI Integration System, Offline Sync Engine, Universal Alert Framework.

---

## 58.1 System Overview & Objectives

The Activity Log System is a critical, read-optimized tracking engine designed to answer three operational questions: \*What happened, when did it happen, and how was it recorded?\* It captures the operational pulse of the dairy farm, aggregating disparate events into a unified, human-readable timeline.

### 58.1.1 Core Objectives

1. \*\*Operational Traceability:\*\* Maintain an immutable, chronological timeline of all activities for historical review and worker accountability.

2. \*\*Data Provenance (Source Tracking):\*\* Distinguish whether data was entered manually, via voice commands, guided by AI, or auto-generated by the system.

3. \*\*Cross-Module Aggregation:\*\* Act as the central sink for all biological and financial events, funneling them into unified Dashboard feeds and individual Animal Profiles.

4. \*\*Performance & Offline Readiness:\*\* Leverage IndexedDB compound indexes to ensure `<200ms` rendering of timeline feeds even when offline with thousands of records.

---

## 58.2 Database Schema: `activities`

The schema incorporates the V11.4.6 dual-timestamp architecture, ensuring robust conflict resolution across multiple devices while accurately tracking the biological time of the event versus the digital time of entry.

| Field Name | Data Type | Constraint/Index | Description |

| :--- | :--- | :--- | :--- |

| `activity\_id` | `UUID` | Primary Key | Firebase Auto-ID unique identifier. |

| `farmer\_id` | `UUID` | Foreign Key, Index | Owner reference for tenant isolation. |

| `animal\_id` | `UUID` | Foreign Key, Index | Reference to the related animal (nullable for farm-wide events like general expenses). |

| `activity\_type` | `Enum` | Required, Index | Maps to one of the 13 defined system activity types. |

| `description` | `String` | Required | Natural language summary (e.g., \*"Ganga vaccinated with FMD"\*). |

| `details` | `JSON` | Optional | Type-specific metadata (e.g., `{vaccine\_name: "FMD", cost: 200}`). |

| `source\_record\_id`| `UUID` | Foreign Key | Direct link back to the originating record (e.g., `vaccination\_id`). |

| `source\_record\_type`| `String` | Required | Context of the source record (e.g., "health\_record", "milk\_record"). |

| `source\_type` | `Enum` | Required, Index | `Manual`, `Voice`, `AI`, or `Auto-Generated`. |

| `is\_auto\_generated`| `Boolean` | Default: `false`| Flags records instantiated by system business logic. |

| `linked\_transaction\_id`| `UUID` | FK, Optional | Link to an auto-created financial entry, if applicable. |

| `cost` | `Decimal` | Optional | Associated cost, cached here for quick list rendering. |

| `timestamp` | `Timestamp` | Required, Index | The actual time the biological/financial event occurred. |

| `recorded\_timestamp`| `Timestamp` | Required | When the entry was formally committed to the database. |

| `recorded\_by` | `String` | Required | Name of the user/worker who executed the record. |

| `entry\_method`| `Enum` | Required | UI mechanism (`Manual`, `Voice`, `AI`). |

| `device\_id` | `String` | System | Device tracking for Last-Write-Wins (LWW) conflict resolution. |

| `user\_recorded\_at` | `Timestamp` | System | Local device time for UI rendering. |

| `server\_normalized\_at`| `Timestamp`| System | UTC tracking for chronological validation and drift protection. |

| `firebase\_synced` | `Boolean` | System | Background sync queue status indicator. |

---

## 58.3 Activity Types & Semantic Mapping

The system tracks 13 highly standardized activity types, alongside UI-specific iconography and natural language templating rules to guarantee readability.

### 58.3.1 Biological & Breeding Events

1. \*\*Animal Added (➕):\*\*

\* \*Description Template:\* "New animal: \*\*\[Name\]\*\* (\[Tag\]) added to herd".

2. \*\*Heat Recorded (🔥):\*\*

\* \*Description Template:\* "\*\*\[Name\]\*\* heat observed - \[Intensity\]".

3. \*\*Insemination Added (💉):\*\*

\* \*Description Template:\* "AI performed on \*\*\[Name\]\*\* with \[Bull Name\]".

4. \*\*Pregnancy Test (PD) Updated (🔬):\*\*

\* \*Description Template:\* "\*\*\[Name\]\*\* PD result: \[Result\]".

5. \*\*Calving Recorded (🐄):\*\*

\* \*Description Template:\* "\*\*\[Name\]\*\* gave birth to \[Gender\] calf".

### 58.3.2 Health & Preventive Events

6. \*\*Vaccination Given (💉/💊):\*\*

\* \*Description Template:\* "\*\*\[Name\]\*\* vaccinated with \[Vaccine Name\]".

\* \*Detail Data:\* Contains `next\_due\_date` and `cost`.

7. \*\*Deworming Given (💊):\*\*

\* \*Description Template:\* "\*\*\[Name\]\*\* dewormed with \[Medicine Name\]".

\* \*Detail Data:\* Contains withdrawal period constraints.

8. \*\*Dehorning Performed (🔪):\*\*

\* \*Description Template:\* "\*\*\[Name\]\*\* dehorned using \[Method\]".

9. \*\*Health Record Added (🏥):\*\*

\* \*Description Template:\* "\*\*\[Name\]\*\* health record: \[Condition\]".

\* \*Detail Data:\* Severity, primary treatment modality.

### 58.3.3 Production, Financial & Status Events

10. \*\*Animal Status Changed (🔄/📊):\*\*

\* \*Description Template:\* "\*\*\[Name\]\*\* status changed to \[New Status\]".

11. \*\*Milk Recorded - Farm Level (🥛):\*\*

\* \*Description Template:\* "Milk recorded - \[Total\] liters for \[Period\]".

12. \*\*Individual Milk Recorded (🥛):\*\*

\* \*Description Template:\* "\[Count\] animals milk recorded for \[Date\]".

13. \*\*Financial Transaction (💰):\*\*

\* \*Description Template:\* "Income/Expense recorded: \[Category\] - ₹\[Amount\]".

\*Alert Interactions:\* Additionally, the system dynamically logs alert resolutions: \*\*Alert Dismissed (🔕)\*\*, \*\*Alert Snoozed (⏰)\*\*, and \*\*Alert Reactivated (🔔)\*\*, detailing the user-provided reason for the action.

---

## 58.4 Data Provenance & Source Attribution Framework (V9.0)

A major innovation in the V9.0+ specification is the explicit tracking of \*how\* data was generated. This ensures high data quality and provides clear audit trails.

### 58.4.1 Source Badging System

Every activity card in the UI displays a metadata badge indicating its origin:

\* \*\*MANUAL (Gray):\*\* User manually typed the entry via standard UI forms.

\* \*\*VOICE (Blue):\*\* Data was parsed using the Voice-First multimodal interface.

\* \*\*AI DIAGNOSTIC (Purple):\*\* Activity was generated through the AI Health Triage or EVP module recommendations.

\* \*\*AUTO-GENERATED (Green):\*\* Entry was systematically instantiated by business logic.

### 58.4.2 Auto-Generated Record Protection Rules

To maintain strict referential database integrity, activities flagged as `is\_auto\_generated = true` are subject to strict interaction locks:

\* \*\*Edit Lock:\*\* Auto-generated activities cannot be edited directly. The "Edit" button is disabled and replaced with a tooltip: \*"Auto-generated activities cannot be edited directly. Edit the source record instead."\*.

\* \*\*Attribution Box:\*\* The detail modal displays a blue attribution box: \*"AUTO-GENERATED BY SYSTEM: This transaction was automatically created from \[Source Record\]. Changes will automatically update this transaction."\*.

\* \*\*Bulk Delete Exclusion:\*\* If a user selects 10 records for bulk deletion and 2 are auto-generated, the system warns: \*"Auto-generated activities (2) will be skipped and cannot be deleted through bulk action."\*.

---

## 58.5 Integration & System Triggers

The Activity Log is not manually authored; it acts as a passive subscriber to events fired across the application's ecosystem.

1. \*\*Form Submission Hook:\*\* Whenever a user successfully submits a form (e.g., `Add Vaccination`), the client-side logic performs an atomic write: creating the source record (`vaccination\_records`) and its corresponding `activities` record simultaneously in IndexedDB.

2. \*\*Status Change Engine:\*\* If an animal's status is modified (e.g., Dry Period Day 0 triggers a change from `Milking` to `Dry`), a system-authored activity log is silently written in the background: \*"\[Animal\] entered dry period automatically on \[Date\]"\*.

3. \*\*Financial Cascade:\*\* If a farmer records a calving event and includes an ₹800 veterinary cost, the system generates the Calving Activity Log \*and\* the Financial Activity Log concurrently.

---

## 58.6 User Interface (Timeline View & Cards)

The system exposes the activity logs through progressive disclosure across the UI, utilizing the V11.2 Field-First Design System.

### 58.6.1 Dashboard Recent Activities (Widget)

\* \*\*Location:\*\* Dashboard Section 4.

\* \*\*Display:\*\* A vertical timeline of strictly the \*\*last 6 activities\*\*.

\* \*\*Data Density:\*\* Limits text to a single primary line and relative timestamp (e.g., "2 hours ago").

### 58.6.2 Complete Timeline (Screen 4: Show All Activities)

\* \*\*Route:\*\* `/activities/all`

\* \*\*Grouping:\*\* Activities are clustered by sticky date headers (`Today, Nov 26`, `Yesterday`, `This Week`, `Older by Month`).

\* \*\*Infinite Scroll:\*\* Loads 30 activities initially, fetching 20 more as the user scrolls to 80% viewport depth (`<150ms` latency).

\* \*\*Filters:\*\* Robust slide-in panel allowing compounding filters: By Activity Type (13 checkboxes), Animal Link, Source Type (Manual/Voice/AI/Auto), and Financial Cost Range.

\* \*\*Search Integration:\*\* Real-time text search utilizing the `MiniSearch` engine searches against descriptions, notes, and parsed JSON details in `<50ms`.

### 58.6.3 Activity Detail Modal

Tapping an activity card triggers a bottom-up modal overlay showing the raw JSON-extracted `details`.

\* \*\*Header:\*\* Large 48x48px icon, Bold Title.

\* \*\*Grid Data:\*\* Displays precise Date & Time, Recorded By (`Vijay Choudhari`), and Entry Method.

\* \*\*Action Row:\*\* `\[View Source Record\]`, `\[Edit Record\]`, `\[Delete Record\]` (subject to auto-generated locks).

---

## 58.7 Data Management, Indexing & Offline Sync

Due to the high volume of events generated daily on an active farm, the Activity Log System is rigorously optimized for offline performance and cloud cost reduction.

### 58.7.1 Indexing Strategy

To support instantaneous filtering, the `activities` table utilizes pre-calculated compound indexes in local IndexedDB:

\* `farmer\_id + created\_at DESC`: Used for the primary chronological timeline feed.

\* `farmer\_id + animal\_id + activity\_type`: Used when rendering the specific Activity Card (Card 7) on the Individual Animal Profile.

### 58.7.2 Sync Queue Priority

Activity log writes are assigned \*\*Tier 3 - Medium Priority\*\* in the background sync queue. They sync within 15 minutes of network restoration, trailing behind critical Health (Tier 1) and Breeding (Tier 2) updates.

### 58.7.3 Data Archiving Lifecycle

To prevent IndexedDB bloat on rural budget smartphones, activity logs are subjected to automated lifecycle management:

\* \*\*Retention Policy:\*\* The system retains activity logs in active memory for \*\*2 years\*\*.

\* \*\*Background Archiving:\*\* The V11.4 client-side Scheduled Task (running at 2:00 AM) identifies `activities` with a `timestamp < (current\_date - 2 years)` using `server\_normalized\_at`.

\* \*\*Execution:\*\* These logs are securely moved to the `archived\_activities` collection locally and in the cloud, removing them from the daily operational cache while preserving them for long-term export.

## Prompt:

# 59. Show All Activities Page (Screen 4)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Major Application Screen (List & Management View)

\*\*Screen Route:\*\* `/activities/all`

\*\*Architectural Role:\*\* Comprehensive, farm-wide chronological audit trail of every recorded operation. Transforms the dashboard's limited 6-entry view into a powerful searchable, filterable, and AI-enhanced history tool.

\*\*Dependencies:\*\* Activity Log System, Animal Master System, AI Integration System (Gemini API), Export Module, Client-Side Search Engine (MiniSearch), Offline Sync Engine.

---

## 59.1 Screen Overview & Navigation Context

The "Show All Activities" page serves as the centralized timeline for the dairy farm, meticulously tracking biological events, financial transactions, and system operations.

\* \*\*Primary Access Route:\*\* Dashboard → Recent Activities Section → `\[Show All Activities\]` button.

\* \*\*Secondary Access Route:\*\* Individual Animal Profile → Activities Timeline Card → `\[View All Activities\]` (auto-filters results for that specific animal).

\* \*\*Other Access:\*\* Bottom Navigation Bar → Events tab (related calendar view).

\* \*\*Breadcrumb Awareness:\*\* The back arrow button dynamically returns to the Dashboard or the Animal Profile depending on the entry point.

---

## 59.2 Header & AI Context Integration

The header adheres to the V9.0+ universal fixed-header pattern, remaining visible during vertical scrolling.

### 59.2.1 Header Layout

\* \*\*Left Section:\*\* Back arrow button.

\* \*\*Center Section:\*\* Title `All Activities`, alongside a dynamically updating count reflecting the currently applied filters (e.g., `(1,247)` total or `(47)` filtered).

\* \*\*Right Section:\*\*

\* 🔍 \*\*Search Icon:\*\* Opens the full-screen global search overlay.

\* ✨ \*\*AI Assistant Icon:\*\* Opens the Gemini AI chat interface pre-loaded with activity log context.

\* ⚙️ \*\*Filter Icon:\*\* Direct access to the comprehensive filter panel.

\* ⋮ \*\*More Options:\*\* Context menu for bulk selection, export capabilities, and settings.

### 59.2.2 AI Context Awareness

When the AI icon is tapped from this screen, the assistant initiates with context specifically tuned to activity management.

\*\*Pre-loaded Suggestion Chips:\*\*

\* \*"Show all breeding activities this month"\*

\* \*"Find activities for Ganga"\*

\* \*"Why haven't I recorded heat in 45 days?"\*

\* \*"Compare this month vs last month"\*

---

## 59.3 Activity Statistics & Quick Filters

Positioned at the top of the page below the header, a non-collapsible card provides an immediate summary, followed by a horizontal row of quick filter tabs.

### 59.3.1 KPI Statistics Grid (4-Column Layout)

\* \*\*Total Activities:\*\* Total count matching the current view (e.g., `1,247`).

\* \*\*Most Common:\*\* Identifies the highest frequency event type (e.g., `Vaccination (186)`).

\* \*\*Animals Active:\*\* Number of unique animals with activities in the selected timeframe (e.g., `12 animals need attention`).

\* \*\*Recording Trend:\*\* Trend indicator arrow (↑/↓) showing volume trend (e.g., `↓ 3 fewer than yesterday`).

### 59.3.2 Quick Filter Tabs (Horizontal Scroll)

Instantly toggles standard views with a smooth 200ms slide indicator animation.

1. \*\*\[All\]:\*\* Shows all activities (Default).

2. \*\*\[Today\]:\*\* Filters strictly to the current date.

3. \*\*\[This Week\]:\*\* Filters to current week (Sunday-Saturday).

4. \*\*\[Breeding\]:\*\* Applies a multi-select filter for Heat, AI, Calving, and PD Tests. Features a pink/red color accent.

5. \*\*\[Health\]:\*\* Applies a multi-select filter for Vaccinations, Deworming, Dehorning, and Health Records. Features a green accent.

6. \*\*\[Financial\]:\*\* Filters Income/Expense transactions and Milk sale records. Features a blue accent.

---

## 59.4 Timeline View & Card Anatomy

The main content area utilizes a chronological timeline grouped by sticky date headers.

### 59.4.1 Date Grouping Headers

\* \*\*Sticky Positioning:\*\* The headers stay at the top of the viewport while scrolling through their respective sections.

\* \*\*Format Examples:\*\* `"Today, November 26"`, `"Yesterday, November 25"`, `"This Week (Nov 18-24)"`, and older entries grouped by month (`"October 2024"`).

### 59.4.2 Activity Card Design

Each activity is rendered as an individual card with a white background, 12px rounded corners, and a subtle shadow.

\* \*\*Left Section (Activity Icon):\*\* A 40x40px circular background holding a color-coded icon. Breeding (Pink), Health (Green), Financial (Blue), Status (Gray).

\* \*\*Center Section (Content):\*\*

\* \*Line 1 (Primary):\* Natural language sentence. E.g., `Vaccination Given for Ganga (GJ-101)`. The animal name is bolded in primary blue and acts as a tappable link to the Animal Profile.

\* \*Line 2 (Details):\* Context-specific information. E.g., `Vaccine: FMD • Cost: ₹200`.

\* \*Line 3 (Metadata):\* Timestamp on the left (e.g., `2:30 PM`), Source Badge on the right.

\* \*\*Source Badges (V9.0 Data Provenance):\*\* Badges explicitly define how data entered the system: `MANUAL` (gray), `VOICE` (blue), `AI DIAGNOSTIC` (purple), and `AUTO-GENERATED` (green, indicating system creation).

---

## 59.5 Activity Detail Modal (Popup)

A single tap on any activity card triggers a slide-up modal overlay (60% black opacity backdrop with background blur) detailing the complete record.

### 59.5.1 Modal Content

\* \*\*Header:\*\* Large 48x48px activity icon, bold title, and close (X) button.

\* \*\*Animal Info Bar:\*\* Small circular photo, name, tag, and status indicator.

\* \*\*Grid Data:\*\* Label-value pairs displaying exact Date & Time, Recorded By (`Vijay Choudhari`), and Entry Method.

\* \*\*Images/Attachments:\*\* Horizontal scrollable gallery of thumbnails (80x80px). Tapping opens a full-screen viewer with pinch-to-zoom.

### 59.5.2 Auto-Generated Attribution Box

If the activity is `AUTO-GENERATED` (e.g., income from milk), a light blue warning box appears reading: \*"AUTO-GENERATED BY SYSTEM: This transaction was automatically created from \[Source Record\]. This activity cannot be edited directly. To modify, edit the source record."\*.

### 59.5.3 Action Footer

\* \*\*\[View Animal Profile\]:\*\* Secondary button linking to Screen 3.

\* \*\*\[Edit Record\]:\*\* Opens the relevant form. \*Disabled\* with a tooltip for Auto-Generated activities.

\* \*\*\[Delete Record\]:\*\* Danger button. Triggers a strong confirmation dialog.

---

## 59.6 Comprehensive Filter & Sort Engine

Accessed via the filter icon, the slide-in panel (mobile) or modal (tablet) offers 6 advanced filter sections supporting compound AND/OR logic.

### 59.6.1 The 6 Filter Sections

1. \*\*Activity Type (Multi-select):\*\* 13 checkboxes covering Heat, AI, Calving, Vaccination, Deworming, Milk Record, Income, Expense, etc..

2. \*\*Animal (Single Select):\*\* Searchable dropdown showing only animals with activities. Selected animal displays as a chip.

3. \*\*Date Range:\*\* Presets (Today, This Week, Last Month) plus Custom From/To date pickers.

4. \*\*Animal Type (Multi-select):\*\* Checkboxes for Cow, Buffalo, Heifer, Bull, Calf.

5. \*\*Source Type (Single Select):\*\* Filters by Manual Entry, Voice Entry, AI-Generated, or Auto-Generated to support strict data quality audits.

6. \*\*Cost Range (Slider):\*\* ₹0 - ₹5,000+ range for budget-conscious prioritization.

\*Footer Panel:\* An "Apply Filters" button displays a real-time preview count: \*"Will show approximately 47 activities"\*.

### 59.6.2 Sorting Options

Selectable via the Sort button, supporting 7 logic paths:

1. Date (Newest First) - Default

2. Date (Oldest First)

3. Animal Name (A-Z)

4. Animal Name (Z-A)

5. Activity Type

6. Cost (Highest First)

7. Cost (Lowest First).

---

## 59.7 Global & Contextual Search

Powered by the `MiniSearch` client-side engine with transliteration, executing queries in `<50ms`.

\* \*\*Three Input Methods:\*\* Standard Text Keyboard, Voice Search (ASR), and QR Tag Scanner.

\* \*\*Search Scope:\*\* Queries against Animal names, Tag numbers, Activity types, Details/notes, and Medicine/Vaccine names.

\* \*\*Auto-Suggestions:\*\* Populates after 2 characters, categorizing matches (e.g., `Activity Type - 186 activities`, `Tag: GJ-101`).

\* \*\*Filter Combination:\*\* Users can apply filters and \*then\* search within that constrained subset.

---

## 59.8 Bulk Management System

To support herd-wide management (e.g., mass vaccination days or corrections), users can execute bulk actions.

\* \*\*Activation:\*\* Long-press any activity card (>1 second) or tap "Select Multiple" in the header menu.

\* \*\*UI Shift:\*\* Header transforms to show a dynamic selection counter (e.g., "12 selected"). Checkboxes appear on the left of all cards.

\* \*\*Bottom Toolbar Actions:\*\*

\* `\[Delete Selected\]`: Opens a confirmation dialog. \*\*Crucial Rule:\*\* If the batch contains Auto-Generated activities, an amber warning box states: \*"Auto-generated activities (2) will be skipped and cannot be deleted through bulk action."\*.

\* `\[Export Selected\]`: Pipes the selected batch directly into the Export Dialog.

\* \*\*Undo Option:\*\* Post-deletion, an "Undo" toast persists for 10 seconds to restore the records.

---

## 59.9 Export & Reporting Framework

Users can generate compliance and planning documents directly from the timeline view.

### 59.9.1 Export Configuration Dialog

\* \*\*Scope:\*\* All Activities, Selected Only, Filtered Activities, or Custom Date Range.

\* \*\*Format:\*\* PDF or Excel/CSV.

\* \*\*Grouping:\*\* By Date (Chronological), Activity Type, Animal, or Cost.

\* \*\*Detail Level:\*\* Checkboxes to optionally include animal photos, detailed notes, and cost breakdowns.

\* \*\*AI Enhancement (V9.0):\*\* A checkbox labeled \*"Add AI-generated summary and analysis"\*. When checked, Gemini analyzes the exported dataset and prepends an executive summary containing pattern analysis, cost summaries, and actionable recommendations.

\* \*\*Security:\*\* Optional password protection for the generated PDF.

### 59.9.2 Delivery & File Structure

\* \*\*Delivery:\*\* Download to Device, Share (WhatsApp/Email), Upload to Google Drive, or Open in App.

\* \*\*PDF Structure:\*\* Includes Cover Page, AI-Generated Summary (if selected), Visual Dashboard (Pie charts for distribution, Line graphs for timeline), Detailed Activity Log, and Appendices for data dictionary/abbreviations.

---

## 59.10 Performance & Empty States

\* \*\*Pagination / Infinite Scroll:\*\* To maintain `<200ms` rendering speeds, the view initially loads the 30 most recent activities. It silently fetches 20 more as the user scrolls to 80% viewport depth.

\* \*\*Pull-to-Refresh:\*\* Supports native swipe-down gestures to force a sync with Firebase and refresh the IndexedDB cache.

\* \*\*Empty State (No Activities):\*\* Displays an empty clipboard illustration with the message: \*"No activities recorded yet"\* and provides a prominent `\[Record First Activity\]` CTA.

\* \*\*Empty State (No Search Results):\*\* Displays a magnifying glass with an X, reading \*"No activities found for '\[query\]'"\*, and offers quick chips to clear search or view search tips.

## Prompt:

# 60. Auto-Generated Activity Logic

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Business Logic & Data Integrity Engine

\*\*Architectural Role:\*\* Ensures complete, immutable operational traceability by systematically instantiating activity logs for background system actions and cascading operational events without requiring manual user input.

\*\*Dependencies:\*\* Activity Log System, Animal Master System, Breeding Module, Financial Transaction System, Offline Sync Engine.

---

## 60.1 System Overview & Architectural Purpose

The Auto-Generated Activity Logic is a foundational data provenance framework introduced to ensure complete operational transparency across the dairy farm. While standard activities are recorded when a user explicitly submits a form (e.g., "Add Vaccination"), the application contains numerous automated business rules (e.g., background status changes, cascading financial auto-generation, and automated lifecycle transitions).

To guarantee that farmers and auditors can trace \*how\* and \*why\* a background system change occurred, this logic engine automatically authors distinct, protected activity logs. These records are explicitly badged, read-only, and strictly bound to their source triggers to maintain referential integrity.

### 60.1.1 Core Objectives

1. \*\*Data Provenance:\*\* Clearly distinguish between activities recorded by a human (Manual/Voice) and those instantiated systematically by the application's business logic.

2. \*\*Lifecycle Transparency:\*\* Provide a human-readable timeline for invisible background processes, such as biological stage transitions.

3. \*\*Referential Integrity Protection:\*\* Enforce strict edit and deletion locks on system-authored logs to prevent database inconsistencies between biological reality and operational timelines.

---

## 60.2 Database Schema & Identification

The system utilizes specific fields within the normalized `activities` table to flag and manage auto-generated entries.

### 60.2.1 Critical Schema Fields

| Field Name | Data Type | Behavior for Auto-Generated Logic |

| :--- | :--- | :--- |

| `source\_type` | `Enum` | Set explicitly to `Auto-Generated`. |

| `is\_auto\_generated`| `Boolean` | Set to `true` to trigger UI locks and cascade rules. |

| `source\_record\_id` | `UUID` | Hard-link to the parent record (e.g., the parent `milk\_record\_id` or `calving\_id`). |

| `source\_record\_type`| `String` | Context of the parent record for proper routing. |

| `server\_normalized\_at`| `Timestamp`| UTC tracking for chronological validation of the exact moment the system triggered the logic. |

---

## 60.3 Core Auto-Generation Triggers (The Event Handlers)

The application implements several deterministic triggers that automatically author activity logs.

### 60.3.1 Biological Lifecycle Transitions (Dry Period)

Background scheduled tasks handle critical biological state transitions. When these occur, the system authors an activity log to notify the farmer.

\* \*\*Drying Date Execution:\*\* At Day 0 (midnight) of the calculated drying date, the animal's `production\_stage` changes from `"Milking"` to `"Dry"`. The system generates an activity: \*"\[Animal Name\] entered dry period automatically on \[Date\]"\*.

\* \*\*Post-Calving Reversion:\*\* Upon calving, the status transitions to `"Recently Calved"` and then `"Milking"`. The system authors: \*"\[Animal Name\] calved - dry period ended"\*.

### 60.3.2 Calving & Newborn Creation Cascade

When a farmer logs a calving event, the system performs a batch write that creates the mother's calving record and automatically instantiates the newborn calf's profile.

\* \*\*Trigger:\*\* Successful submission of the Calving Form.

\* \*\*Auto-Generated Log:\*\* The system creates a secondary activity under the `Animal Added` or `Birth` category for the newborn.

\* \*\*Description:\*\* \*"\[Calf Name\] born to \[Mother Name\]"\*.

### 60.3.3 Financial Transaction Cascades

When operational activities containing costs (e.g., Vaccination, AI, Milk Records) are saved, the system auto-generates a financial transaction. The creation of this auto-transaction triggers a corresponding auto-generated activity log.

\* \*\*Trigger:\*\* System successfully commits an auto-generated expense or income transaction.

\* \*\*Auto-Generated Log:\*\* An activity log is created to reflect the financial change.

\* \*\*Example Description:\*\* \*"Auto: Income recorded: Milk Sales ₹17,100"\*.

\* \*\*Source Linking:\*\* The `source\_type` is set to `"Auto-Generated"` and linked to the transaction.

### 60.3.4 Heat Auto-Generation from AI

If a farmer records an Artificial Insemination without a preceding heat observation, the system can auto-generate a backward-linked heat record to complete the biological cycle.

\* \*\*Trigger:\*\* User selects "Yes, Create Heat Record" from the Auto-Generation Dialog.

\* \*\*Auto-Generated Log:\*\* \*"\[Animal Name\] heat observed - Not Specified"\* and a unified log stating \*"Heat and AI recorded for \[Animal Name\]"\*.

---

## 60.4 Visual Presentation & UI Identification

To ensure farmers immediately recognize system-authored data, auto-generated activities possess distinct visual styling within the Activity Timeline (Screen 4).

### 60.4.1 Timeline Card Identifiers

1. \*\*Source Badge:\*\* A prominent badge labeled `AUTO-GENERATED` rendered with a green background (`#10B981` at 20% opacity) and green text.

2. \*\*Icon Overlay:\*\* A small gear or robot icon (⚙️/🤖) superimposed on the bottom-right corner of the main activity circular icon.

3. \*\*Description Prefix:\*\* The primary descriptive text is prefixed with gray text stating `"System: "` or `"Auto: "` (e.g., \*"Auto: Ganga (GJ-101) status updated: Dry → Milking"\*).

### 60.4.2 The Source Attribution Box (Detail Modal)

When a user taps an auto-generated activity to view its detail modal, a highly visible attribution box explains the data provenance.

\* \*\*Design:\*\* Light blue background (`#EFF6FF`) with a solid blue border (`#BFDBFE`) and an info icon (ℹ️).

\* \*\*Heading:\*\* \*"AUTO-GENERATED BY SYSTEM"\*.

\* \*\*Explanation Text:\*\* e.g., \*"This income transaction was automatically created from Milk Record #MR-245. The system generated this entry when you recorded milk production."\*.

\* \*\*Action Link:\*\* A primary blue `\[View Source Record\]` button allowing immediate navigation to the parent record.

---

## 60.5 Interaction Constraints & Protection Rules

To maintain referential integrity, auto-generated activities are protected by strict interaction locks. They cannot be modified independently of their source triggers.

### 60.5.1 Edit Restrictions

\* \*\*Rule:\*\* Auto-generated activities are strictly read-only.

\* \*\*UI Behavior:\*\* The `\[Edit Record\]` button in the detail modal is grayed out and disabled.

\* \*\*User Feedback:\*\* Tapping the disabled button reveals a tooltip: \*"Auto-generated activities cannot be edited directly. Edit the source record instead."\*.

### 60.5.2 Single Deletion Protection

\* \*\*Rule:\*\* Users cannot directly delete an auto-generated activity.

\* \*\*UI Behavior:\*\* Tapping the `\[Delete Record\]` button opens a specialized "Cannot Delete Directly" modal.

\* \*\*Modal Messaging:\*\* \*"This \[transaction/activity\] was auto-generated from a \[source\]. To remove it, delete the source \[source\] record."\*.

\* \*\*Modal Actions:\*\* Instead of a simple delete, the modal offers a `\[View Source Record\]` button and a warning-styled `\[Delete Source Record\]` button, routing the deletion to the parent.

\* \*\*Exception:\*\* If the parent source record was already deleted (creating an orphaned activity), the protection drops, displaying: \*"Source record deleted. This transaction can now be deleted if needed."\*.

### 60.5.3 Bulk Management Exclusion Logic

When farmers utilize the bulk management system (e.g., selecting 15 activities to delete at once), the system intelligently filters out auto-generated logic.

\* \*\*Execution:\*\* The system proceeds with deleting the manual activities but skips any record flagged as `is\_auto\_generated = true`.

\* \*\*Warning UI:\*\* An amber warning box (`#FEF9C3` background, `#FDE047` border) appears inside the bulk confirmation dialog: \*"⚠️ Auto-generated activities (X) will be skipped and cannot be deleted through bulk action. To remove them, delete their source records."\*.

\* \*\*Success Toast:\*\* Post-execution, the system notifies the user of the skipped records: \*"12 activities deleted (2 skipped)"\*.

---

## 60.6 Offline Sync & Batch Execution

Because auto-generated activities are instantiated by parent operational records, their execution is tightly coupled to IndexedDB batch transactions.

\* \*\*Atomicity:\*\* The parent record (e.g., Calving) and the auto-generated activity (e.g., Calf Birth) are committed to IndexedDB in a single atomic transaction. If the parent save fails, the auto-generated activity is never created, preventing orphaned logs.

\* \*\*Sync Queue:\*\* The auto-generated activity rides along with its parent in the `sync\_queue`. When connectivity is restored, the sync engine guarantees that both the source record and the auto-generated activity reach the Firebase backend simultaneously.

## Prompt:

# 61. AI Integration Framework (Gemini API)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Decision Support & Automation System

\*\*Architectural Role:\*\* Transforms the application from a passive tracking tool into an intelligent, proactive farm management assistant using edge-to-cloud multimodal AI, retrieval-augmented generation (RAG), and zero-cost optimization strategies.

\*\*Dependencies:\*\* Google Gemini API (`gemini-pro`, `gemini-pro-vision`), Firebase Cloud Functions, IndexedDB (for caching and local context), Web Speech API, Native Android/Browser Media APIs.

---

## 61.1 System Overview & Hybrid Architecture

The AI Integration Framework establishes Dairy Sathi as an intelligent Decision Support System (DSS). The architecture utilizes a hybrid Edge-to-Cloud model to balance instantaneous offline capabilities with deep, cloud-based analytical power.

### 61.1.1 Technology Stack

\* \*\*Primary Cloud AI:\*\* Google Gemini API utilizing `gemini-pro` for text generation and complex reasoning, and `gemini-pro-vision` for image analysis (health diagnostics and OCR).

\* \*\*Knowledge Retrieval:\*\* RAG System via Gemini File Search Tool and Gemini Embedding APIs.

\* \*\*Voice Processing:\*\* Web Speech API for on-device edge Automatic Speech Recognition (ASR) with Google Cloud Text-to-Speech fallbacks.

\* \*\*Data Transport:\*\* JSON-based deterministic payloads to reduce token overhead.

### 61.1.2 The Edge-to-Cloud Delegation Pipeline

1. \*\*Edge ML (On-Device):\*\* Handles basic command routing, intent detection, and offline voice-to-text data entry. If confidence is high, it bypasses the cloud entirely. It utilizes a local cache of the 500 most frequent queries.

2. \*\*Cloud AI (Gemini):\*\* Invoked for complex reasoning (e.g., diagnostic advice, financial forecasting, precision breeding recommendations), RAG knowledge retrieval, and multimodal image analysis.

3. \*\*Fallback Mechanism:\*\* If the AI is busy or offline, the system defaults to deterministic decision trees (e.g., a rule-based symptom checker) and an offline bank of 100 culturally appropriate animal names.

---

## 61.2 Zero-Cost Strategy & Quota Management

A foundational requirement of Dairy Sathi is that it remains free forever. The framework is strictly architected to operate within Google Gemini's free tier limits while supporting a sustainable user base.

### 61.2.1 Free Tier Constraints & Capacity

\* \*\*Limits:\*\* 60 requests per minute; 1,500 requests per day (shared across all farmers).

\* \*\*Capacity Goal:\*\* 50-75 farms sustainable on a single free-tier key, averaging 15-20 requests per farm per day.

### 61.2.2 Daily Budget Distribution (Fair-Share Algorithm)

To prevent API exhaustion, the 1,500 daily requests are programmatically divided:

\* \*\*Reserved Pool (300 requests, 20%):\*\* Strictly reserved for "Critical Tier 1" health diagnostics. This pool is never throttled, ensuring emergency veterinary assistance is always available.

\* \*\*Dynamic Pool (1,200 requests, 80%):\*\* Distributed dynamically across farms based on hourly recalculations. High-activity farms receive more quota, while unused quota from inactive farms is automatically redistributed.

### 61.2.3 Wait-Time UX & Priority Queuing

Queries are assigned tiers. If the dynamic pool is exhausted or rate limits (60/min) are hit, the system implements a graceful degradation UX:

\* \*\*Tier 1 (Critical Health):\*\* Immediate processing, utilizing the reserved pool.

\* \*\*Tier 2 (High):\*\* Breeding/EVP recommendations. Maximum 30-second wait.

\* \*\*Tier 3 (Medium):\*\* Financial analysis and reports. 2-minute wait. Background processing notifies the user when the report is ready.

\* \*\*Tier 4 (Low):\*\* Name suggestions and general queries. Up to 5 minutes. The UI displays animated progress indicators (e.g., "You're #4 in queue - estimated 1 minute 45 seconds") with a clear option to cancel.

### 61.2.4 Aggressive Caching

To slash redundant API calls, AI responses are cached locally in IndexedDB:

\* \*\*EVP Protocols:\*\* Cached for 30 days (stable knowledge).

\* \*\*Animal Name Suggestions:\*\* Cached for 30 days.

\* \*\*Breeding Analysis:\*\* Cached for 72 hours.

\* \*\*Financial Insights:\*\* Cached for 7 days (invalidates immediately if a new transaction is recorded).

### 61.2.5 Batch Processing

The system automatically bundles requests to maximize token usage per call. Instead of querying health status for three cows individually (3 API calls), the UI multi-select allows bundling: \*"Analyze health status of these 3 animals: \[Data 1\], \[Data 2\], \[Data 3\]"\*, reducing API calls by 67-90%.

---

## 61.3 RAG System & Local Context Injection

The Retrieval-Augmented Generation (RAG) system anchors Gemini's responses in factual, farm-specific data, preventing hallucination and generic advice.

### 61.3.1 Indexed Knowledge Bases

The Gemini File Search Tool indexes proprietary agricultural documents:

\* \*\*Ethno-Veterinary Practices (EVP):\*\* Herbal preparation protocols, ingredient lists, and localized success rates.

\* \*\*ICAR Guidelines & Regional Data:\*\* Gujarat-specific weather, disease outbreak records, and market prices.

### 61.3.2 Local Context Injection (Offline Sync Queue)

Because Dairy Sathi is offline-first, cloud-based AI might lack the latest farm events (e.g., an animal sold 10 minutes ago offline). V11.3 introduced \*\*Local Context Injection\*\*:

\* \*\*Mechanism:\*\* Before querying Gemini, the app scans the local IndexedDB `sync\_queue` for unsynced records related to the query target.

\* \*\*Injection:\*\* It prepends a strict summary (max 200 tokens) to the prompt. Example: \*"RECENT LOCAL CHANGES (Not yet synced): Ganga (GJ-101) status changed to 'Sold' 2 hours ago."\*.

\* \*\*Outcome:\*\* The AI prioritizes this local reality, responding: \*"Ganga is no longer in your herd. Would you like breeding advice for another animal?"\* instead of hallucinating a breeding schedule.

\* \*\*UI Indicator:\*\* Responses utilizing unsynced data display a badge: \*"📱 Using latest offline data"\*.

---

## 61.4 Native Multilingual Processing

To eliminate API latency and monetary costs associated with Google Translate, the framework utilizes Gemini's native language capabilities.

\* \*\*Supported Languages:\*\* Gujarati, Hindi, and English are processed natively.

\* \*\*Implementation:\*\* The user's language preference is passed directly into the system prompt: \*"Respond in \[Gujarati/Hindi/English\] based on user preference."\*.

\* \*\*Benefits:\*\* This results in culturally nuanced, grammatically accurate responses utilizing proper regional agricultural terminology (e.g., proper Gujarati veterinary terms instead of awkward literal translations), and eliminates 2x translation API calls.

\* \*\*Bilingual Display:\*\* A user setting allows viewing the English translation side-by-side with the Gujarati/Hindi response for terminology verification.

---

## 61.5 Multimodal Interface & Context Awareness

### 61.5.1 Voice-First Input

\* \*\*Activation:\*\* Prominent 64px microphone button via the AI Chat interface or specific form headers.

\* \*\*Escalation Flow:\*\* If edge ASR captures poor quality audio (confidence <70%), it visually prompts the user: \*"I didn't catch that. Upload a photo of the animal?"\*.

\* \*\*Offline Honesty:\*\* If cloud voice processing is unavailable, it switches to "Quick voice mode" (Edge ML) with a prominent red warning requiring the user to manually verify text accuracy before saving.

### 61.5.2 Vision Analysis

The `gemini-pro-vision` model powers two primary visual workflows:

\* \*\*Diagnostic Imaging:\*\* Users upload photos of hooves, lesions, or udders. The AI cross-references the image against user voice descriptions to identify conditions like Mastitis or Foot Rot.

\* \*\*Receipt OCR:\*\* Analyzes physical cooperative payment slips. Images are aggressively compressed by 95% (to 150-250KB) to handle slow 2G rural networks before being sent to Gemini Vision to extract milk volumes and pricing.

### 61.5.3 UI Context Awareness

The AI Assistant icon is present in the header of every major screen. When tapped, the system passes the current UI context to Gemini, generating pre-loaded prompt chips.

\* \*If on Animal Profile (Ganga):\* Pre-loads "When should I breed Ganga?" or "Is Ganga profitable?".

\* \*If on Alerts Page:\* Pre-loads "Which alerts are most urgent?".

---

## 61.6 AI Context Pre-Processing & Token Reduction

Sending years of raw transactional data to an LLM exhausts token limits. V11.3 implements a strict 97% token reduction pipeline.

\* \*\*Client-Side Aggregation:\*\* A non-blocking Web Worker runs deterministic JavaScript to calculate monthly totals, expense percentages, profit margins, and standard deviations.

\* \*\*Payload Construction:\*\* Only these lightweight JSON summaries (\~200 tokens) are sent to the AI instead of thousands of raw transaction rows (10,000+ tokens).

### 61.6.1 Deterministic Calculations Boundary

Large Language Models are prone to arithmetic hallucinations. The framework strictly enforces a separation of concerns:

\* \*\*JavaScript Does:\*\* All mathematical operations (ROI, sums, standard deviations, predictive days in milk).

\* \*\*Gemini AI Does:\*\* Only interpretive analysis (explaining trends, suggesting cost cuts, summarizing data).

\* \*\*Prompt Guardrails:\*\* The system prompt hardcodes: \*"RULES: ALL calculations are already complete. You interpret numbers, you do NOT calculate. Use EXACT numbers provided."\*.

\* \*\*Regex Validator:\*\* Before displaying the AI response, a client-side parser checks any numbers in the response against the JS-provided JSON. If the AI hallucinated a mismatched number, the system corrects it and logs an `AI\_MATH\_ERROR\_CORRECTED` flag.

---

## 61.7 Security, Liability & Compliance Guardrails

Given the high-stakes nature of farm economics and animal health, the AI is constrained by strict liability and privacy frameworks.

### 61.7.1 Medical Liability Protection Framework

To prevent legal liability for animal harm:

\* \*\*System Prompts:\*\* Forces the AI to act as an "educational assistant," never a veterinarian.

\* \*\*Output Parsing:\*\* A dictionary of prohibited phrases (e.g., "diagnosed with", "definitely has", "give 500mg of") is monitored. If detected, the AI response is completely blocked and replaced with a hardcoded fallback: \*"Please consult a veterinarian for proper diagnosis and treatment."\*.

\* \*\*Audit Trail:\*\* Every AI health query, alongside the user ID and timestamp, is logged and retained for 2 years for legal protection.

### 61.7.2 Financial Data Anonymization

Farmers must opt-in via a mandatory, un-bypassable consent modal before using Financial AI.

\* \*\*Data Stripping:\*\* Before transmittal, the system removes all Personally Identifiable Information (PII), exact dates (replaced with "Month 11"), vendor names (replaced with `\[VENDOR\_001\]`), and exact entity names.

\* \*\*Transparency UI:\*\* Users can navigate to "View What AI Sees" in settings to inspect the exact anonymized JSON payload transmitted to Gemini.

---

## 61.8 The 12 Core AI Use Cases

The Gemini API drives twelve foundational intelligent workflows across the application:

1. \*\*AI Health Diagnostic System:\*\* Symptom triage using vision and voice, recommending EVP protocols while enforcing medical liability constraints.

2. \*\*Precision Breeding Optimization:\*\* Analyzes historical heat cycles and lactation curves to calculate the optimal 12-18 hour insemination window.

3. \*\*Financial Intelligence & Analysis:\*\* Interprets JavaScript-calculated profit/loss trends, identifying feed anomalies or cost-saving opportunities.

4. \*\*Ethno-Veterinary Protocols (EVP):\*\* RAG-based retrieval of local herbal treatments, complete with preparation steps and validated success rates.

5. \*\*Conversational Data Analysis:\*\* Allows natural language queries like \*"Compare Ganga and Lakshmi's milk production"\* outputting structured tabular comparisons.

6. \*\*Seasonal Advisory System:\*\* Proactive alerts integrating local festival calendars, Gujarat weather patterns, and disease outbreak data.

7. \*\*Voice-First Data Entry:\*\* NLP parsing to extract form variables (Animal, Intensity, Date) directly from spoken vernacular sentences.

8. \*\*Culturally Relevant Name Suggestions:\*\* Generates 5-8 gender and breed-appropriate names (e.g., Hindu deities, rivers) with contextual meaning explanations.

9. \*\*Report Generation:\*\* Transforms raw numerical PDF exports into natural-language executive summaries for cooperatives or veterinarians.

10. \*\*Predictive Alerts:\*\* Identifies subtle behavioral changes to forecast health issues or impending heat cycles before they manifest.

11. \*\*Benchmarking:\*\* Compares individual farm metrics (e.g., calf mortality, milk fat %) against ICAR regional standards.

12. \*\*Training & Support:\*\* In-app contextual help, troubleshooting workflows, and operational guidance directly via the chat interface.

## Prompt:

# 62. AI Assistant Chat Interface

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Decision Support & Multimodal UI System

\*\*Route:\*\* `/ai/chat`

\*\*Architectural Role:\*\* The primary conversational interface for the Gemini API, transforming the application from a passive data tracker into an intelligent, context-aware farm management assistant.

\*\*Dependencies:\*\* Gemini API (`gemini-pro`, `gemini-pro-vision`), Web Speech API, RAG Knowledge Base, Device Camera/Storage APIs, Application State (for Context Awareness).

---

## 62.1 System Overview & Access Points

The AI Assistant Chat Interface is designed as a highly accessible, multimodal hub that provides rural dairy farmers with expert insights, diagnostic assistance, and natural language data entry capabilities. It operates heavily on a "Voice-First" philosophy to overcome literacy and technical barriers.

### 62.1.1 Access Mechanisms

Users can access the AI Chat Interface through multiple global entry points to ensure it is always within reach:

\* \*\*Bottom Navigation Bar:\*\* Tab 5, marked with a Robot or Sparkle (✨) icon, labeled "AI".

\* \*\*Universal Header Icon:\*\* Present on the right side of every major screen's fixed header.

\* \*\*FAB Alternative:\*\* Long-pressing the Floating Action Button (FAB) serves as an alternative access method.

\* \*\*Voice Trigger (Optional):\*\* Supports a wake word system ("Hey Sathi") for hands-free activation.

---

## 62.2 UI/UX Layout & Anatomy

The interface follows standard chat application paradigms but is heavily optimized for agricultural field conditions and low digital literacy.

### 62.2.1 Fixed Header

The top header remains fixed while scrolling and provides contextual metadata:

\* \*\*Title:\*\* "AI Assistant" or "Dairy Sathi AI".

\* \*\*Context Subtitle:\*\* Dynamically displays the current operating context (e.g., "Viewing Animals List" or "Ganga's Profile").

\* \*\*Controls:\*\* A Close button (X) to return to the previous screen, a "Clear conversation" trash icon, and a Settings gear icon (⚙️) strictly for AI preferences.

### 62.2.2 Main Chat Area (Scrollable)

The central messaging feed differentiates actors visually:

\* \*\*User Messages:\*\* Right-aligned, featuring a blue background and the user's avatar/photo.

\* \*\*AI Messages:\*\* Left-aligned, featuring a white or light gray background and the AI robot icon.

\* \*\*System Messages:\*\* Center-aligned and italicized to indicate background state shifts (e.g., \*"Context switched to Health Records"\*).

\* \*\*Metadata:\*\* Subtle timestamps are positioned below each message, alongside animated loading indicators ("AI thinking") and waveforms for voice messages.

### 62.2.3 Context Awareness Indicator

\* \*\*Pill Badge:\*\* A small pill-shaped badge persists in the chat feed to remind the user of the AI's current focus (e.g., "Context: Animal List" or "Context: Ganga's Profile").

\* \*\*Interaction:\*\* Tapping this badge allows the user to clear or manually switch the AI's context.

---

## 62.3 Multimodal Input Area (Fixed Bottom)

The bottom input area is fixed to the viewport and prioritizes voice over text typing, optimized for gloved or dirty hands.

### 62.3.1 Primary Voice Input

\* \*\*Component:\*\* A highly prominent, 64px diameter circular microphone button.

\* \*\*Visual States:\*\* Idle (Blue), Listening (Pulsing Red), and Processing (Spinner).

\* \*\*Technology:\*\* Utilizes the Web Speech API with a cloud fallback, automatically detecting Gujarati, Hindi, or English.

\* \*\*Transcription:\*\* Renders real-time text transcription above the input area as the user speaks.

### 62.3.2 Secondary Inputs

\* \*\*Text Field:\*\* Labeled with the placeholder \*"Type your question..."\* or \*"Tap mic to speak"\*. It supports multi-line expansion up to 4 lines and includes a character counter for lengthy inputs.

\* \*\*Attachment Button:\*\* A paperclip or camera icon that opens a bottom sheet offering "Take Photo", "Choose from Gallery", or "Scan QR Code". This is critical for visual diagnostics (e.g., uploading an image of an infected udder).

\* \*\*Send Button:\*\* Dynamically appears (replacing or adjoining the mic icon) only when text is entered or an attachment is selected.

---

## 62.4 Message Modalities & Output Formats

The AI responds using rich, interactive components rather than just plain text.

1. \*\*Text & Markdown:\*\* Standard chat bubbles support markdown formatting (bold, lists, links) for readability.

2. \*\*Voice Playback:\*\* AI responses can be synthesized into speech (Google Cloud TTS / Gemini-TTS) featuring a play button, waveform visualization, and duration display.

3. \*\*Image Analysis:\*\* User-uploaded thumbnails can be expanded full-screen, with the AI's diagnostic result appended directly below.

4. \*\*Action Cards:\*\* The AI generates embedded UI cards that act as pre-filled forms. For example, if the AI recommends a vaccination, it provides a "Record This" button that opens the Vaccination Form with the animal and vaccine pre-populated.

5. \*\*Structured Data:\*\* The AI outputs tabular data with sortable columns or integrates with Recharts to render bar charts, line graphs, and comparison matrices for financial/production queries.

6. \*\*Citations & Grounding:\*\* Every factual claim generated via the RAG system includes a prominent "Source: \[Document name, section\]" link at the bottom of the bubble, which is tappable to view the full source.

---

## 62.5 Conversation Management & Discovery

To ensure farmers can easily navigate complex tasks, the interface provides robust history and follow-up tools.

### 62.5.1 Quick Reply & Action Chips

\* \*\*Persistent Category Chips:\*\* Located just above the input area, offering top-level categories like "Health", "Breeding", "Finance", and "Learn".

\* \*\*Follow-up Chips:\*\* Below every AI message, the system generates 3-4 contextually relevant follow-up questions as tappable chips (e.g., \*"Show me the treatment protocol"\*), which instantly send as a new message when tapped.

### 62.5.2 History & Bookmarking

\* \*\*Retention:\*\* The local IndexedDB stores the last 20 conversations automatically.

\* \*\*Interactions:\*\* Users can search past chats, swipe right to "Pin" a conversation indefinitely, or swipe left to delete it.

\* \*\*Bookmarks:\*\* Users can tap a Star icon on any specific AI message to save it to a dedicated "Saved Responses" library (useful for keeping EVP protocols handy).

\* \*\*Sharing:\*\* A share button allows exporting the conversation as a text or PDF summary via WhatsApp or Email, particularly useful for consulting remote veterinarians.

---

## 62.6 Context Awareness & Pre-Loading

The AI Assistant is deeply integrated into the application's routing state, eliminating the need for the user to explain what they are looking at.

\* \*\*Dashboard Context:\*\* AI greets with \*"I can see your dashboard. How can I help?"\* and pre-loads chips like \*"Show me today's priority tasks"\* or \*"What's my profit margin?"\*.

\* \*\*Animal Profile Context:\*\* If opened on Ganga's profile, the AI automatically loads Ganga's full history and prompts: \*"Viewing Ganga's profile. I can analyze her complete history..."\*.

\* \*\*Health Context:\*\* If opened in Health Records, it pre-loads symptom diagnostic tools and recurring health issue analyses.

---

## 62.7 Offline Fallback Experience (Visuals & Flow)

Because the Gemini API requires internet, the chat interface features an intelligent offline degradation system.

### 62.7.1 Offline UI States

\* \*\*Header Badge:\*\* A small "Offline" badge appears in the chat header.

\* \*\*Icon State:\*\* The AI robot icon receives a diagonal slash overlay or is greyed out (#9E9E9E), with a tooltip stating \*"AI unavailable offline - Quick answers available"\*.

\* \*\*Background:\*\* The chat background shifts to a subtle diagonal stripe pattern with a semi-transparent gray overlay to indicate a disconnected state.

### 62.7.2 The "Offline Assistant" Modal

Tapping the offline AI icon triggers the "Offline Quick Help" modal, providing local utility without API access:

1. \*\*Static FAQs:\*\* 20-30 pre-answered common questions (e.g., \*"How much milk withdrawal for deworming?"\*) answered from the local database.

2. \*\*Rule-Based Calculators:\*\* Instant, non-AI calculation forms for Feed Requirements, Breeding Windows, and Profit/Loss estimation.

3. \*\*Local Knowledge Search:\*\* Allows keyword searching through cached EVP protocols and vaccination schedules via the local `MiniSearch` index.

4. \*\*Queue System:\*\* Complex questions asked via voice/text while offline are queued with a status of \*"Will answer when online"\*. A notification triggers when connectivity is restored.

---

## 62.8 AI Settings & User Configurations

A dedicated settings panel (accessible via the gear icon in the chat header) allows users to fine-tune the AI's behavior.

\* \*\*Voice Preferences:\*\*

\* Dropdown for Input Language (Gujarati, Hindi, English).

\* Text-to-Speech (TTS) Toggle (ON/OFF).

\* TTS Speed Slider (0.75x to 1.5x) and Voice Selection (Male/Female).

\* \*\*Content Preferences:\*\*

\* Response Detail Level (Brief, Moderate, Detailed).

\* Toggle to show/hide technical explanations.

\* Citation preferences (Always, When requested, Never).

\* \*\*Privacy & Data Retention:\*\*

\* Auto-delete conversation history dropdown (30 days, 60 days, 90 days, or Never).

\* Toggles for allowing anonymous farm data to be used for AI benchmarking.

## Prompt:

63. AI-Powered Health Diagnostics

Technical Status: Production Ready (V11.4.6 Standard) Component Type: Core Decision Support & Automation System Architectural Role: Advanced medical triage and symptom analysis engine transforming raw multimodal inputs into actionable, safety-bound veterinary recommendations. Dependencies: Gemini API (gemini-pro, gemini-pro-vision), Web Speech API, RAG Knowledge Base, Health/Treatment Register, Alert Engine.

63.1 System Overview & Objectives

The AI-Powered Health Diagnostics module is a "Tier 1 Critical" feature engineered to act as an intelligent Decision Support System (DSS) for livestock health. It is explicitly designed to provide preliminary triage and educational information, rather than serving as a replacement for certified veterinary professionals.

63.1.1 Core Capabilities

Multimodal Analysis: Analyzes a combination of visual inputs (images) and verbal/textual symptom descriptions simultaneously to improve diagnostic accuracy.

Context-Aware Triage: Categorizes symptom severity into Mild, Moderate, or Severe/Critical tiers, recommending traditional Ethno-Veterinary Practices (EVP) for minor issues and mandating professional intervention for emergencies.

Seamless Workflow Integration: Converts diagnostic conclusions directly into pre-filled clinical records, reducing data entry friction.

Offline Resilience: Maintains continuous diagnostic capabilities via an onboard rule-based decision tree when network connectivity is lost.

63.2 Multimodal Input Pipeline

To construct an accurate clinical picture, the system synthesizes three distinct data streams before invoking the AI generation.

Verbal and Textual Input: Farmers can describe symptoms natively using the Voice-First interface (e.g., "Cow not eating since yesterday, looking weak"). The AI parses behavioral patterns, symptom durations, and clinical identifiers from the natural language.

Diagnostic Imaging: Users can upload photographs of visible symptoms (e.g., swollen udders, skin lesions, eye discharge). The application utilizes the gemini-pro-vision model to analyze these images, cross-referencing visual dermatological or physical anomalies with the verbal descriptions.

Historical Context Injection (RAG): Using Retrieval-Augmented Generation, the application silently injects the specific animal's recent health history, reproductive state, and vaccination compliance into the prompt. For example, injecting "Animal is 3 months pregnant. Vaccinated for FMD 6 months ago" ensures the AI weights conditions accurately based on the biological timeline.

63.3 The Analysis & Triage Engine

The diagnostic process follows a strict three-step pipeline to prioritize animal safety and optimize API bandwidth.

63.3.1 Step 1: Severity Check (The "Red Cord" Protocol)

Before initiating any network request to the Large Language Model (LLM), a local JavaScript logic engine intercepts the user's input to check for life-threatening conditions.

Trigger Keywords: The system scans for critical indicators such as "Not standing", "Downer", "Bleeding", "Bloat", "Seizure", or "Temp > 104".

Execution: If triggered, the system aborts the AI generation entirely. It instantly displays a red urgent screen reading "🚨 EMERGENCY. Call Vet Immediately," accompanied by a direct action button to dial the pre-configured veterinarian.

63.3.2 Step 2: Cloud AI Analysis (Gemini API)

If the symptoms are non-critical, the prompt is dispatched to the Gemini API.

Risk Scoring: The AI evaluates the symptoms and assigns an internal severity score. A score above 80 triggers a veterinary referral, while a score below 50 initiates an Ethno-Veterinary Practice (EVP) retrieval.

EVP Integration: The system prompt instructs the AI to prioritize herbal remedies validated by the National Dairy Development Board (NDDB) for mild cases. RAG vector search matches the symptoms to the local knowledge base (e.g., retrieving an Aloe Vera and Turmeric paste protocol for mild mastitis).

63.3.3 Step 3: Offline Fallback (Decision Tree)

Because the application must function in zero-connectivity environments, a fallback mechanism ensures uninterrupted triage.

Rule Engine: If the internet is unavailable or the API quota is exceeded, the application activates a hard-coded local JavaScript Decision Tree.

Logic Execution: It utilizes pre-built branching logic covering the 20 most common cattle conditions (e.g., Fever + Reduced Appetite + Discharge = Likely Metritis). It provides a preliminary assessment and links to the locally cached EVP protocols without requiring a cloud request.

63.4 Medical Liability & Safety Framework

Because AI diagnostic tools carry significant legal and operational risks, the module enforces a rigorous liability shield. The system establishes a hard operational boundary, classifying itself solely as an "Educational Decision Support Tool".

63.4.1 Prompt Guardrails and Disclaimers

System Prompt Constraint: Every health-related query is wrapped with a mandatory instruction: "You are an educational assistant, NOT a veterinarian. Never diagnose. Always recommend professional consultation for serious symptoms.".

Persistent UI Banner: The application injects an unremovable orange warning banner reading "⚠️ Educational Information Only. This is NOT medical advice. Always consult a qualified veterinarian..." at the top of every AI health response. First-time users must click a mandatory "\[I Understand\]" acknowledgment modal to proceed.

63.4.2 Output Interception & Content Filtering

The raw AI output is passed through a deterministic middleware sanitization layer before rendering.

Regex Parser: The system scans the generated text for prohibited phrases, including "diagnosed with", "definitely has", "no need for vet", or specific dosage prescriptions (e.g., "give 500mg of").

Interception Logic: If a prohibited phrase is detected, the AI's response is entirely blocked and replaced with a safe, hardcoded fallback message: "Please consult a veterinarian for proper diagnosis and treatment.".

63.4.3 Immutable Audit Trail

To protect developers and clients against liability claims, every AI health interaction is securely logged. The audit\_log records the transcribed query, the exact AI output, the user ID, and a timestamp confirming the disclaimer was displayed. These specific logs are preserved for 2 years.

63.5 Workflow Integration & Actionable Outputs

The Health Diagnostics module bridges the gap between conversation and structured database recording.

The "One-Tap Record": Following a diagnostic response, the AI chat interface surfaces an embedded action card containing an \[ ✚ Add to Health Register \] (or "Record This") button.

Automated Pre-filling: Tapping this button opens the application's standard Health Record form, instantly pre-filled with the AI-extracted diagnosis (flagged as 'Tentative'), the identified symptoms array, and the recommended treatment approach.

Recurrence & Anomaly Detection: Upon saving the record, the system queries the health\_records table. If the same diagnosis has occurred multiple times in the last 6 months for the same animal, the AI generates a proactive dashboard insight: "Alert: This is the 3rd time Ganga has had Mastitis. Review hygiene protocols".

63.6 Resource Management & Token Optimization

Operating sophisticated multimodal AI within Google Gemini's Free Tier requires strict resource conservation.

63.6.1 Priority Allocation

Health Diagnostics queries are classified strictly as Tier 1 (Highest Priority).

Zero-Wait Execution: These requests bypass all queuing delays associated with non-urgent queries (like name suggestions).

Reserved Quota Pool: Out of the 1,500 daily requests allowed per API key, a fixed pool of 300 requests (20%) is strictly ring-fenced for emergency health triage, ensuring diagnostic availability even during peak usage spikes.

Queue Cannibalization: If the global daily quota is depleted, the system will cannibalize allocations from lower-tier requests (Tier 3/Tier 4) to allow critical health diagnostics to pass.

63.6.2 AI Context Pre-Processing

To prevent token exhaustion when injecting historical data via RAG, a client-side aggregation script executes before the API request. Instead of transmitting thousands of raw health log rows, the JavaScript engine generates a highly compressed JSON summary mapping disease frequencies and compliance metrics (e.g., {"mastitis\_count\_12m": 3, "last\_vaccine": "FMD (6mo ago)"}). This pre-processing reduces token payloads by up to 97%.

## Prompt:

64. AI Name Suggestions

Technical Status: Production Ready (V11.4.6 Standard) Component Type: Core Data Entry Utility & Multimodal AI UI System Architectural Role: Reduces data entry friction and fosters emotional connection by utilizing Google Gemini API and local caching to generate culturally, seasonally, and genealogically appropriate livestock names. Dependencies: Gemini API (gemini-pro), IndexedDB/localStorage (ai\_name\_bank), Device Network Status API, User Settings State.

64.1 System Overview & Strategic Purpose

In rural Indian dairy farming, naming cattle carries significant cultural and emotional weight, often reflecting religious beliefs, physical traits, or the astrological/temporal context of birth. The AI Name Suggestions module transforms the mundane task of data entry into a "delightful utility" by replacing generic system IDs (e.g., "Cow 1") with culturally resonant names.

Engineered under the "Offline-First" and "Zero-Cost" architecture, this system utilizes a dual-path execution model: it queries the Google Gemini API for highly contextual real-time suggestions when online, and gracefully degrades to a locally cached, auto-refreshing semantic name bank when offline.

64.2 UI/UX Placement and Visual States

The AI Name Suggestion trigger is embedded directly within the primary data entry workflows to ensure seamless access.

64.2.1 Component Locations

Add New Animal Form: Positioned directly adjacent to or immediately below the "Animal Name" text input field.

Calving Record Form: Positioned next to the "Calf Name" field. In the event of a twin birth, the button is rendered independently for both "Calf 1" and "Calf 2" to support paired naming.

64.2.2 Dynamic Visual States

The button acts as a secondary action component (Outline or Ghost style) to avoid dominating the form, and its visual state adapts instantaneously to network connectivity:

Active StateButton LabelIconographySystem BehaviorOnlineSuggest Name ✨ (AI)Sparkle (✨)Instructs the system to query the Gemini API for a fresh, context-aware payload.OfflineSuggest Name 📱 (Offline)Smartphone (📱)Bypasses the network to instantly query the local ai\_name\_bank in localStorage.ProcessingGenerating... ⏳Spinner (⏳)Disabled state presented while the system awaits API response or local retrieval.

64.3 Online Execution Architecture (Real-Time Generation)

When internet connectivity is available, the system initiates a real-time Prompt Engineering pipeline to maximize relevance.

64.3.1 Context Payload Gathering

Before dispatching the request, the client application aggregates specific operational and environmental metadata:

Biological Context: Captures the selected Species (Cow/Buffalo), Gender (Male/Female), and Breed (e.g., Gir, Murrah).

Temporal Context: Ingests the current system date and season (e.g., Monsoon, Winter) to identify ongoing or upcoming festivals (e.g., Diwali, Navratri).

Geographic Context: Retrieves the farm's Village, District, and State from the user profile to ensure regional and linguistic accuracy (e.g., specific Gujarati dialects).

Lineage & Twin Context: If triggered from the Calving form, the system passes the Mother's name to generate complimentary names (e.g., Mother "Ganga" generates Calf "Yamuna"). If twins are selected, the prompt requests paired names (e.g., "Luv & Kush" for males, "Riddhi & Siddhi" for females).

64.3.2 Response Processing & Display Modal

Output Format: The Gemini API is strictly instructed to return 5 to 8 name options natively in the user's selected language (Gujarati, Hindi, or English).

Presentation: The suggestions render within a Bottom Sheet (mobile) or Centered Modal (tablet) titled "Suggested Names for Your \[Gender\] \[Species\]".

Semantic Detail: Every generated name is paired with a brief subtext explaining its meaning or cultural significance (e.g., "Gauri - Another name for Goddess Parvati") to assist the farmer in decision-making.

Action: Tapping the \[Use This Name\] button automatically populates the form input field and closes the modal. The user retains the freedom to manually edit the populated name. A \[Generate More\] button allows fetching a new batch.

64.4 Offline Execution Architecture (The Local Name Bank)

To guarantee 100% functionality without an internet connection, the system maintains a robust offline fallback engine.

64.4.1 Local Storage Mechanism

Storage Definition: A static cache stored within localStorage under the key ai\_name\_bank.

Capacity: Maintains exactly 100 culturally curated names (50 Male, 50 Female).

Retrieval Logic: Upon tapping the offline button, the system instantly filters this local cache by the gender selected in the form, presenting a scrollable and searchable list.

64.4.2 The "Freshness Engine" (Auto-Update Protocol)

To prevent the offline list from becoming stale and repetitive, an automated hydration strategy is deployed:

Trigger: A background synchronization job executes every 15 days at 2:00 AM local time, provided the device is online.

Mechanism: The application silently queries the Gemini API with the upcoming season and festival context to generate a fresh batch of 100 names.

Overwrite: The new array completely overwrites the existing ai\_name\_bank, ensuring that a farmer opening the app offline in July sees monsoon-related names (e.g., "Megha"), while in October they see names reflecting Diwali (e.g., "Lakshmi"). A subtle toast notification ("Name suggestions refreshed ✨") confirms the update.

64.5 Semantic Categories & Context Rules

The system restricts the AI to specific cultural and physical taxonomies tailored for rural Indian dairy practices:

Deities: Traditional Hindu names (e.g., Krishna, Nandini, Gauri).

Nature & Elements: Sacred rivers, plants, and natural phenomena (e.g., Ganga, Tulsi, Godavari).

Auspicious Qualities: Traits implying luck or strength (e.g., Mangal, Shubh, Veer).

Physical Appearance: Names derived from color or markings (e.g., "Kali" for a black buffalo, "Gori" for a white cow).

Temporal/Festivals: Names directly related to the birth month's festivals (e.g., "Durga" during Navratri).

64.6 User Configuration & Preferences

Farmers can heavily bias the AI's output through the dedicated Settings > AI Features menu.

Master Toggle: A global ON/OFF switch for "Enable AI Name Suggestions".

Algorithmic Preferences: Checkboxes to prioritize specific themes:

\[x\] Include festival/event context.

\[x\] Prefer traditional Hindu deity names.

\[ \] Prefer nature-based names.

\[x\] Prefer regional Gujarati names.

Manual Cache Management: An \[Update Name Bank Now\] button forces an immediate refresh of the offline storage.

64.7 Privacy and Resource Management

Tier 4 Priority Queue: To enforce the zero-cost strategy within the 1,500 requests/day free tier, name generation is classified as a "Tier 4 (Low Priority)" request. If the API is busy, the user may see a wait time up to 5 minutes or the request is deferred to off-peak hours (using the offline bank immediately instead to prevent frustration).

Privacy Assurance: A permanent UI disclaimer confirms that only basic, non-identifiable context (gender, date, location) is transmitted to the AI service. No proprietary financial data, farm identifiers, or specific animal performance records are exposed during name generation.

## Prompt:

# 65. Voice-First Data Entry

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Accessibility & Multimodal Input System

\*\*Architectural Role:\*\* The primary data ingestion interface designed to lower the barrier to entry for farmers with limited digital literacy or those operating in demanding field conditions. Transforms natural spoken language directly into structured database records.

\*\*Dependencies:\*\* Web Speech API, Google Cloud Speech API, Gemini API, Network Status Monitor.

---

## 65.1 System Overview & Strategic Philosophy

The Voice-First Data Entry module is a central component of the Dairy Sathi application, designed to bridge the digital literacy gap by allowing users to interact with the system using natural spoken commands instead of navigating complex forms.

A critical evolution in the application's design is the strict adherence to the \*\*"Honest Voice UX"\*\* principle. Because on-device Automatic Speech Recognition (ASR) for regional Indian languages like Gujarati and Hindi is often unreliable in browser environments, the system prioritizes transparency. It explicitly disables full voice capabilities when offline rather than offering a broken or frustrating user experience, building trust through honest communication of system limitations.

---

## 65.2 Technical Architecture & Processing Pipeline

The voice input system leverages a Cloud-Native Architecture to ensure accurate understanding of agricultural terminology and localized dialects.

### 65.2.1 Hybrid Processing Model

\* \*\*Primary Engine (Cloud):\*\* When online, the system utilizes the Cloud Speech API and Gemini API for complex queries and high-accuracy diagnostic parsing.

\* \*\*Fallback Engine (Edge):\*\* When applicable, the system leverages the browser-native Web Speech API (`webkitSpeechRecognition`) for basic commands or as a "Quick Voice Mode" fallback.

\* \*\*Low-Confidence Escalation:\*\* If the Edge ASR captures audio with a confidence score below 70%, the system triggers a multimodal escalation, visually prompting the user to upload a photo or switch to manual text input to ensure data accuracy.

### 65.2.2 "Speech-to-Intent" Parsing

Unlike standard transcription services that merely convert speech to text, the integration with Gemini performs "Speech-to-Intent" translation.

\* The system analyzes the audio stream to extract structured parameters such as Animal Name, Event Type, Date, Intensity, and Financial Values.

\* For example, an utterance like \*"Record heat for Ganga, strong intensity, today morning"\* is parsed directly into a structured JSON payload: `{"animal": "Ganga", "event": "Heat", "intensity": "Strong", "time": "Morning"}`.

### 65.2.3 Native Multilingual & Code-Mixing Support

\* \*\*Zero Translation Layer:\*\* The system parses spoken Gujarati or Hindi commands directly without an intermediate translation to English, preserving cultural nuances and reducing API latency and cost.

\* \*\*Farm-Hinglish Support:\*\* The AI is trained to handle "code-mixing," accommodating the reality of rural India where sentences frequently mix local grammar with English nouns (e.g., "Ganga ne FMD vaccine આપ્યું").

\* \*\*Dynamic Configuration:\*\* The `recognition.lang` property is set dynamically (e.g., `'gu-IN'`) based on the user's selected application language.

---

## 65.3 User Interface & State Machine

Because voice input is inherently invisible, the UI provides immediate and robust visual feedback through a strictly defined four-state machine to confirm system status in noisy outdoor settings.

### 65.3.1 Interaction Modes

\* \*\*Push-to-Talk (Default):\*\* Accessed via a prominent 64px diameter circular microphone button. Users can utilize "Tap-to-toggle" (tap to start, tap to stop) or "Hold-to-speak" (walkie-talkie style) interactions.

\* \*\*Cancellation:\*\* Users can swipe down on the recording button to immediately cancel the audio capture.

\* \*\*Continuous Listening & Wake Word:\*\* Supports a toggle for continuous listening during long narratives, alongside an experimental "Hey Sathi" hands-free activation phrase.

### 65.3.2 The Four Visual States

1. \*\*State A: Inactive (Idle)\*\*

\* \*Visual:\* Standard microphone icon.

\* \*Color:\* Primary Blue for the global 64px chat button, or standard Gray when embedded inline within form inputs.

2. \*\*State B: Listening (Active)\*\*

\* \*Visual:\* The icon pulses with a dynamic audio waveform visualization showing input levels.

\* \*Color:\* Changes to Red in the AI Chat, or Primary Blue with a glowing ring in standard forms.

\* \*Label:\* Displays "Listening..." alongside a "Tap to Stop" control.

3. \*\*State C: Processing\*\*

\* \*Visual:\* The microphone icon is replaced by a spinning loader or indeterminate progress bar to indicate network latency during cloud processing.

\* \*Label:\* Text updates to "Processing..." or "Analyzing...".

4. \*\*State D: Transcription (Review)\*\*

\* \*Visual:\* The transcribed text is instantly populated into the associated text field, and the field is brought into focus.

\* \*Validation:\* The UI displays a prompt (e.g., "Verify accuracy") explicitly encouraging the user to check the text for dialect errors before saving.

---

## 65.4 Data Entry Workflows & Form Automation

The voice system is deeply embedded into the application's operational workflows, enabling hands-free navigation and data submission.

### 65.4.1 Pre-Filling and Multi-Turn Dialogue

\* \*\*Automated Navigation:\*\* Upon intent extraction, the system automatically opens the relevant form (e.g., Vaccination Form) and populates the fields.

\* \*\*Missing Information Routing:\*\* If the parsed command lacks mandatory data (e.g., the user says \*"Record AI"\*), the system initiates a multi-turn dialogue, asking, \*"For which cow?"\*.

### 65.4.2 Verification & Correction Workflow

To guarantee database integrity, the application never commits voice-transcribed records blindly.

\* \*\*Confirmation Card:\*\* The AI presents a summary card displaying the parsed intent (e.g., \*"I heard: Heat Record for Ganga (Strong). Save this?"\*).

\* \*\*Manual Override:\*\* The user is required to manually confirm the action or tap "Edit" to modify specific incorrectly transcribed fields (e.g., fixing a misheard animal name) before the record is saved.

### 65.4.3 Specific Operational Contexts

\* \*\*Breeding & Health:\*\* Users can log complex events in a single breath, such as \*"Vaccinated cow 5 with FMD vaccine today, cost 200 rupees"\*. The system extracts the cost, date, and medicine, and automatically calculates the next due date.

\* \*\*Search Overlay:\*\* Voice is one of the three primary tabs in the Global Search Overlay. Tapping the mic icon allows the user to execute deep queries like \*"Show vaccinations for Ganga"\*.

---

## 65.5 Offline Fallback Protocols & "Honest UX"

The requirement for high-fidelity Gujarati/Hindi transcription creates a strict dependency on cloud connectivity. The system manages this via the "Honest Voice UX" protocol.

### 65.5.1 Offline State Representation

\* \*\*Visual Disablement:\*\* If `navigator.onLine` is false, the microphone icon is instantly grayed out and overlaid with a diagonal slash.

\* \*\*User Communication:\*\* Tapping the disabled icon triggers a modal or toast notification stating: \*"Voice input requires internet to understand Gujarati accurately. Please type manually"\*.

### 65.5.2 "Quick Voice Mode" (On-Device Fallback)

If the user insists on using voice while disconnected from the cloud (or if the AI API quota is exhausted), the system can fall back to the browser-native Web Speech API.

\* \*\*Warning Banner:\*\* Because edge-based Indic language recognition has a higher error rate, this mode displays a prominent red warning box: \*"⚠️ Verify accuracy before submitting - Quick mode may have errors"\*.

\* \*\*Mandatory Review:\*\* The user must explicitly interact with the transcribed text to fix errors via the keyboard before the submission button is unlocked.

## Prompt:

66. Zero-Cost AI Strategy & Rate Limiting

Technical Status: Production Ready (V11.4.6 Standard) Component Type: Core Resource Management & Cloud Architecture System Architectural Role: Ensures the sustainable, free-forever operation of the application's intelligence layer by strictly managing Google Gemini API Free Tier constraints through advanced queuing, caching, and payload optimization. Dependencies: Google Gemini API, IndexedDB Cache, Client-Side JavaScript Engine, Background Service Workers.

66.1 Architectural Philosophy & Core Constraints

The "Zero-Cost Strategy" acts as the economic constitution of the Dairy Sathi application, guaranteeing that the platform remains entirely free for farmers without incurring ongoing cloud intelligence costs for the developers. The architecture is ruthlessly optimized to function permanently within the strict limits of the Google Gemini API Free Tier.

The primary constraints enforced globally across the system are:

Hard Quota Limits: The system is restricted to 60 Requests Per Minute (RPM) and a maximum of 1,500 Requests Per Day (RPD).

Sustainable Capacity: This daily quota supports a target capacity of 50 to 75 active farms.

Daily Budget: The system calculates a theoretical maximum budget of 20 requests per farm per day (1,500 requests ÷ 75 farms). However, it targets a practical average of 15 requests per farm daily to maintain a 25% safety buffer for handling unexpected peak usage spikes, such as seasonal disease outbreaks.

66.2 The Fair-Share Quota Distribution Algorithm

To prevent heavy users from monopolizing the limited 1,500 daily requests and blocking critical functionality for others, the system implements a "Two-Pool Economy" driven by the Fair-Share Algorithm.

66.2.1 Reserved Pool (Emergency Guardrail)

Allocation: 20% of the total daily API budget (exactly 300 requests per day) is ring-fenced strictly for "Tier 1" Critical Health diagnostics.

Execution: This pool is never throttled, queued, or reallocated to other tiers during active hours. This ensures that a farmer generating a low-priority financial report will never consume the API call required to diagnose a sick animal.

Overflow: If the reserved requests are unused by the end of the day, they automatically roll into the dynamic pool to prevent wasted quota.

66.2.2 Dynamic Pool (Activity-Based Allocation)

Allocation: The remaining 80% (1,200 requests) handles all other AI operations (Breeding, Finance, Naming).

Distribution: The quota is recalculated dynamically every hour based on consumption patterns. High-activity farms receive more dynamic allocation, while inactive farms do not waste unused capacity.

Throttling: If a single user exceeds their individual fair share limit (e.g., executing >50 non-critical queries), their AI features are automatically temporarily downgraded to "Offline Mode" until the midnight quota reset.

66.3 Priority Queuing & Wait-Time Management

When the system reaches the 60 RPM rate limit or faces high global load, it implements a four-tier priority queuing system to execute tasks sequentially rather than failing with API errors.

Tier 1 (Critical Health): Processed immediately with 0 seconds of wait time. These requests possess override capability, meaning they will preempt lower-priority tasks to ensure immediate execution. If the global quota is entirely depleted, Tier 1 requests will actively cannibalize allocations from lower tiers to ensure health diagnostics proceed.

Tier 2 (High Priority): Breeding insights, optimal insemination windows, and Ethno-Veterinary Protocol (EVP) recommendations. Users may experience a maximum wait time of 30 seconds.

Tier 3 (Medium Priority): Complex financial reports, OCR receipt scanning, and budget forecasting. Users face a maximum wait of 2 minutes.

Tier 4 (Low Priority): General chit-chat, name suggestions, and bulk historical analyses. These may be delayed for up to 5 minutes.

Wait-Time UX: If a request is queued, the user interface gracefully handles the delay by displaying an animated progress indicator (e.g., "You're #4 in queue - estimated 1 minute 45 seconds"), offering the user a clear cancellation option.

66.4 Token & Payload Optimization Architecture

Sending unoptimized, raw database arrays to an LLM quickly exhausts token limits, increases latency, and risks mathematical hallucinations. The framework utilizes aggressive client-side optimization.

66.4.1 Context Pre-Processing Pipeline

Local Aggregation: A non-blocking Web Worker runs deterministic JavaScript locally to compute all sums, profit margins, anomalies, and standard deviations before sending data to the cloud.

Token Diet: The AI receives only a highly compressed, lightweight JSON summary. This converts what would normally be \~10,000 tokens of raw transaction rows into an optimized payload of \~200-300 tokens, achieving a massive 97% reduction in token usage.

Token Watchdog: Every outgoing request is scanned by estimateTokenCount(). If a query exceeds 1,000 tokens, the system actively truncates non-essential historical logs or forces further auto-summarization to protect the quota.

66.4.2 Batch Processing (The 10-to-1 Rule)

To perform herd-wide analytics without depleting the daily quota, the system bundles queries.

Aggregation: Instead of firing 10 individual HTTP requests for 10 animals, the system groups them into a single JSON array submitted in one prompt (e.g., "Analyze the health status of these 3 animals: Ganga, Radha, and Lakshmi").

Auto-Splitting: The maximum batch limit is rigidly set to 10 animals. If a farmer selects 15 animals for review, the system automatically splits the payload into two batches (8 and 7). It processes them sequentially with a forced 5-second delay between dispatches to safely bypass the 60 RPM rate limit. This yields a 3x to 10x reduction in API volume.

66.5 Aggressive Caching Mechanisms

To ensure identical or recurring queries cost nothing, AI responses are systematically stored in the local IndexedDB with specific Time-To-Live (TTL) expiration rules.

EVP Protocols: Cached for 30 days. Since traditional herbal medicine recipes remain static, they are rarely refetched.

Animal Name Suggestions: Cached for 30 days per refresh cycle.

Breeding Insights: Cached for 14 days.

Financial Intelligence: Cached for 7 days. However, if the user records a new financial transaction, the cache is instantly invalidated and the insight is recalculated.

Efficiency Impact: Caching avoids redundant processing, slashing raw API demand by 40-50%. The 1,500 daily requests act more like 800-1,000 actual API calls, functionally increasing the platform's capacity to 100-120 farms.

66.6 Deferral to Off-Peak Processing (The "Night Shift")

Usage metrics project that 70% of operations occur during Peak Hours (8 AM to 8 PM). To load-balance the system, Tier 3 and Tier 4 non-urgent requests (such as bulk anomaly detection, comprehensive report generation, or generating AI name banks) are actively deferred to Off-Peak Hours (2 AM to 4 AM local time).

Queue Mechanics: If the user initiates a heavy analytical request while the daily quota is stressed, the UX prompts an option to "Process Overnight".

Morning Delivery: The request is processed silently between 2 AM and 4 AM, and the result is deposited directly into the user's query\_cache. At 6:00 AM, the user receives an in-app notification ("Your Report is Ready"), allowing them to view complex AI insights instantly upon waking, with zero load-time perceived.

66.7 Zero-Translation Architecture

Traditional applications rely on paid Google Translate API layers to support local dialects, tripling API overhead (Translate Input → Process AI → Translate Output). Dairy Sathi entirely bypasses this cost.

Direct Processing: The system sends spoken or typed queries directly to Gemini in the user's selected native language (Gujarati or Hindi).

Native Generation: The system prompt explicitly instructs Gemini to reason and generate its output in the identical regional language (e.g., "You are an expert dairy veterinarian assistant. Reply in Gujarati"), effectively skipping translation costs while retaining deeper cultural nuances.

66.8 Graceful Degradation & Intelligent Fallbacks

When the user goes offline, or if the global 1,500 RPD quota hits zero, the application will absolutely not crash or present generic "Service Unavailable" errors. It employs a sophisticated fallback sequence:

Health Diagnostics: Fails over to a purely local, JavaScript-driven Rule-Based Decision Tree symptom checker.

Voice Interface: Switches from the Cloud Speech API down to the on-device browser Web Speech API (Edge ML), clearly updating the UI to warn users of reduced accuracy.

Breeding Calculations: Reverts from AI-predictive insights to hardcoded biological mathematical averages (e.g., 21-day heat cycles, 280-day gestation).

Name Suggestions: Disables the API sparkle toggle and loads names strictly from the 100-item local offline JSON bank.

## Prompt:

# 67. Ethno-Veterinary Practices (EVP) Knowledge Base

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Static Knowledge Graph, RAG Source, & UI Module

\*\*Architectural Role:\*\* A digital library of scientifically validated traditional herbal remedies integrated into the AI Assistant and Health Recording workflows to reduce input costs and antibiotic dependency.

\*\*Dependencies:\*\* Gemini API (RAG), IndexedDB (`evp\_protocols\_cache`), Health/Treatment Register, Universal Search Module (MiniSearch).

---

## 67.1 System Overview & Strategic Purpose

The Ethno-Veterinary Practices (EVP) Knowledge Base digitizes the wisdom of traditional veterinary medicine and operationalizes it into a standardized, scientifically validated workflow. It acts as the "Ground Truth" data source for the application's AI, grounding responses in verified agricultural science rather than hallucinated internet data.

### 67.1.1 Core Objectives

1. \*\*Reduce Antibiotic Usage:\*\* Mitigate Antimicrobial Resistance (AMR) by offering herbal alternatives as a first-line defense for mild/moderate ailments.

2. \*\*Cost-Effectiveness:\*\* Lower veterinary input costs for farmers by utilizing locally available ingredients.

3. \*\*Cultural Alignment:\*\* Provide treatments that align with regional practices in Gujarat.

4. \*\*Validation & Trust:\*\* Build farmer confidence by displaying clinically validated success metrics sourced from reputable institutions (e.g., ICAR, NDDB).

### 67.1.2 Validated Success Metrics

The system highlights specific ICAR/NDDB field study data to establish credibility:

\* \*\*Mastitis Protocols:\*\* 92.09% success rate.

\* \*\*Diarrhea/Dysentery Protocols:\*\* 97.41% success rate.

\* \*\*Pyrexia/Fever Protocols:\*\* 97.79% success rate.

---

## 67.2 Knowledge Base Architecture & Data Storage

Because EVP content is static and curated centrally by veterinarians and administrators, the schema prioritizes efficient client-side retrieval and localization over transactional updates.

### 67.2.1 Cloud Storage (Source of Truth)

\* \*\*Location:\*\* Stored as a shared, read-only collection in Firebase Firestore (`evp\_protocols`).

\* \*\*Permissions:\*\* All authenticated users have Read access; only system administrators have Write/Update privileges.

\* \*\*Vectorization:\*\* Protocols are embedded using the Gemini Embedding model to allow semantic search matching (e.g., mapping user input like "swollen udder" to the "Mastitis Protocol").

### 67.2.2 Local Schema Definition (IndexedDB)

Data is mirrored to the local device across two primary structures to enable offline rendering:

\*\*Table 1: `evp\_protocols\_master`\*\* (Catalog of remedies)

| Field | Type | Description |

| :--- | :--- | :--- |

| `id` | `String` | Primary Key. |

| `condition\_slug` | `String` | Unique identifier (e.g., 'mastitis', 'fever\_mild'). |

| `title\_en` | `String` | English title (e.g., "Mastitis Protocol"). |

| `title\_local` | `String` | Localized title (e.g., "મસ્ટાઇટિસ સારવાર"). |

| `success\_rate` | `Decimal` | Validated success percentage (e.g., 92.09). |

| `validation\_source` | `String` | Citation source (e.g., "ICAR Field Study 2023"). |

| `category` | `Enum` | 'Infectious', 'Digestive', 'Reproductive', 'Wound'. |

| `version` | `Integer` | Version number for cache invalidation tracking. |

\*\*Table 2: `evp\_recipe\_steps`\*\* (Structured Instructions)

| Field | Type | Description |

| :--- | :--- | :--- |

| `protocol\_id` | `String` | Foreign Key linking to master table. |

| `ingredients\_json` | `JSONB` | Array of objects (e.g., `\[{"item": "Aloe Vera", "qty": "250g"}\]`). |

| `preparation\_text\_local` | `Text` | Localized step-by-step prep logic. |

| `application\_text\_local` | `Text` | Localized usage instructions. |

| `frequency\_text` | `String` | Frequency (e.g., "10 times a day"). |

| `duration\_days` | `Integer` | Treatment length (e.g., 3 to 5 days). |

| `escalation\_warning` | `Text` | Critical warning limits (e.g., "If fever > 104°F, call vet"). |

---

## 67.3 Integration & Retrieval Logic (RAG System)

The system avoids "hallucinations" regarding medical treatments by retrieving fixed protocols instead of generating generic internet recipes.

### 67.3.1 Client-Side Retrieval-Augmented Generation (RAG)

When the AI Assistant processes a health query, it utilizes an "Offline-Aware" RAG architecture:

1. \*\*Local Context Scan:\*\* The system queries the local `evp\_protocols\_cache` using MiniSearch.

2. \*\*Symptom Matching:\*\* Matches user symptoms (e.g., "Cure for diarrhea") to the exact JSON structure (e.g., `EVP\_Protocol\_05`).

3. \*\*Prompt Injection:\*\* Extracts the `preparation\_text\_local` and injects it into the LLM context, instructing Gemini to describe the \*exact\* ICAR-approved method.

4. \*\*Localization Translation:\*\* Gemini translates the fixed ingredients into the user's specific dialect (e.g., translating "Cumin" to "Jeera") and adjusts dosages based on the animal's profile (Calf vs. Adult).

### 67.3.2 Triage Flow (The Gatekeeper)

Before presenting an EVP protocol, the system performs a strict safety triage:

\* \*\*Input Assessment:\*\* User enters symptoms (e.g., "Swollen udder, watery milk") and selects severity indicators.

\* \*\*Routing Logic:\*\*

\* \*Mild/Moderate Stage:\* Recommends EVP protocol first, or EVP + Vet monitoring.

\* \*Severe/Critical Stage:\* \*\*BLOCKS EVP\*\*. Displays "Call Vet Immediately" with EVP suggested only as a secondary adjunct.

---

## 67.4 Offline Capabilities & Caching Strategy

Rural connectivity constraints necessitate a robust caching strategy that preserves high-value API limits.

### 67.4.1 Aggressive Caching Model

\* \*\*Storage Location:\*\* All protocol data is mirrored in IndexedDB (`evp\_store` / `evp\_protocols\_cache`).

\* \*\*TTL (Time-To-Live):\*\* Because traditional recipes are static, the cache duration is set to \*\*30 Days\*\*.

\* \*\*API Savings:\*\* Bypassing the cloud for static knowledge saves an estimated \*\*180+ API requests per day\*\*, protecting the 1,500 requests/day Gemini Free Tier.

### 67.4.2 Sync & Stale-While-Revalidate Logic

\* \*\*Initial Seed:\*\* On App Install/Onboarding, the full JSON payload (\~500KB) is downloaded locally.

\* \*\*Updates:\*\* On app launch, the client checks `latest\_evp\_version`. If a newer version exists on the server, a silent background fetch updates IndexedDB. The user is never blocked from accessing the cached offline version.

\* \*\*Offline Search:\*\* MiniSearch enables offline keyword finding across `condition\_name` and `ingredients.item` (e.g., typing "Turmeric" returns all protocols containing it).

---

## 67.5 User Interface & Integration Points

The EVP Knowledge Base is embedded directly into the operational workflows, not just kept as a static wiki.

### 67.5.1 Access Routes

1. \*\*Main Navigation:\*\* Hamburger Menu > "Knowledge & Best Practices" > EVP Library.

2. \*\*AI Assistant Chat:\*\* Embedded dynamically as a rich card within conversational responses.

3. \*\*Health Record Form:\*\* Triggered contextually during active sickness logging.

### 67.5.2 Health Record Integration (Workflow)

\* \*\*Trigger:\*\* User selects "Diagnosis" (e.g., Mastitis) and toggles "Treatment Type" to \*\*EVP/Traditional\*\* or \*\*Combined\*\*.

\* \*\*Action:\*\* The "Medicine/Drug" fields are dynamically replaced by the \*\*EVP Protocol Card\*\*.

\* \*\*Auto-Fill Convenience:\*\* A `\[Use This Protocol\]` button auto-fills the "Treatment Details" and "Medicines Used" text boxes with the exact EVP recipe for the permanent medical record.

### 67.5.3 The "Protocol Card" Component (Visual Design)

The UI clearly distinguishes traditional remedies from modern veterinary science:

\* \*\*Visual Border:\*\* White card featuring a prominent \*\*Left Blue Border\*\* indicating "Traditional Knowledge".

\* \*\*Header:\*\* Bold uppercase Protocol Title (e.g., "MASTITIS - EVP PROTOCOL").

\* \*\*Validation Badge:\*\* A \*\*Green Badge\*\* showcasing the ICAR success rate (e.g., "92.09% (ICAR validated)").

\* \*\*Ingredients:\*\* Clean checklist/bulleted format with localized names and quantities.

\* \*\*Instructions:\*\* Sequentially numbered steps for preparation and application.

---

## 67.6 Medical Liability & Safety Framework

To mitigate legal risk and protect animal welfare, the system restricts the AI from dispensing risky advice.

### 67.6.1 Automatic Exclusions

The system is hard-coded to \*\*NEVER\*\* suggest EVP for high-risk profiles:

1. \*\*Notifiable/Contagious Diseases:\*\* FMD (Foot & Mouth), Anthrax, Brucellosis, Lumpy Skin Disease, Rabies, TB.

2. \*\*Surgical Interventions:\*\* Fractures, foreign bodies, prolapse.

3. \*\*Critical Emergencies:\*\* Acute bloat, snake bites, hypocalcemia.

\* \*Action:\* In these cases, the AI bypasses EVP logic and strictly outputs: "Isolate animal and call Vet Immediately".

### 67.6.2 Mandatory Disclaimers

Every EVP interface or AI response includes mandatory safety text to establish the system as an "Educational Decision Support Tool".

\* \*\*Persistent Banner:\*\* "⚠️ Educational Information Only. This is NOT medical advice".

\* \*\*Contextual Warning:\*\* "Note: Traditional remedy. Effectiveness varies. Consult vet if condition worsens or doesn't improve in 24-48 hours".

### 67.6.3 Red Escalation Footer

Every Protocol Card concludes with a \*\*Red Bordered Box\*\* displaying the `escalation\_warning` field (e.g., "Escalate to Vet If: Fever develops above 103°F, swelling worsens after 48 hours") to ensure farmers do not improperly delay necessary professional care.

## Prompt:

68. RAG Architecture & Context Pre-processing

Technical Status: Production Ready (V11.4.6 Standard) Component Type: Core AI Infrastructure & Token Optimization Engine Architectural Role: Ensures the sustainable, zero-cost operation of the Gemini API by intercepting, aggregating, and injecting both historical cloud data and unsynced local data into highly compressed prompt payloads. Dependencies: Gemini API (gemini-pro), IndexedDB (sync\_queue), Web Worker API, Client-Side JavaScript Engine, Universal Search Module.

68.1 System Overview & Architectural Philosophy

The RAG (Retrieval-Augmented Generation) Architecture and Context Pre-processing pipeline form the "Compressor" of the application's intelligence layer. To maintain the strict "Zero-Cost Forever" strategy using the Google Gemini Free Tier, the application cannot transmit raw, unoptimized database arrays (e.g., three years of financial transactions) to the Large Language Model (LLM). Sending raw data exhausts token limits, increases API latency, and severely risks mathematical hallucinations.

To resolve this, the architecture dictates a rigid separation of concerns and a two-stage hybrid context assembly:

Context Pre-Processing: A client-side JavaScript layer aggregates and computes statistical summaries locally to compress the context payload by approximately 97%.

Hybrid RAG Integration: The system seamlessly merges established cloud-based knowledge retrieval (e.g., validated veterinary protocols) with a dynamic "Local Context Injection" that feeds the AI the absolute latest offline actions pending in the local synchronization queue.

68.2 Context Pre-Processing Pipeline (Token Optimization)

The Context Pre-processing Pipeline ensures that the LLM functions strictly as an analyst rather than a calculator. By performing deterministic math locally, the system bypasses AI hallucination risks and minimizes payload sizes.

68.2.1 The "Aggregation-First" Protocol

Before any API request is dispatched to Gemini, a non-blocking Web Worker intercepts the payload and executes deterministic JavaScript calculations locally.

Execution: The engine calculates total incomes, expense breakdowns, trend indicators (e.g., month-over-month percentage changes), standard deviations, and profit margins.

Token Diet Output: The AI receives only a highly compressed, lightweight JSON summary. For example, 10,000+ tokens of raw transactional rows are converted into a concise 200-300 token JSON object.

Token Watchdog: Every outgoing request is evaluated via an estimateTokenCount() function. If the assembled payload exceeds 1,000 tokens, the watchdog active-truncates non-essential historical logs or forces a secondary layer of aggressive auto-summarization to protect the quota limit.

68.2.2 Domain-Specific Summarization Rules

The system dynamically applies distinct pre-processing logic based on the user's conversational context and query intent:

Financial Intelligence:

Payload: Sends calculated category totals (e.g., "Feed: ₹12,000") and statistical anomalies.

Excluded: Line-by-line receipt data and individual transaction rows.

Health Analysis:

Payload: Sends symptom frequency summaries, herd vaccination compliance percentages, and the most recent 0-100 Health Score.

Excluded: The entirety of historical treatment logs and routine vaccination logs unless directly requested by the query context.

Breeding Optimization:

Payload: Sends aggregate success rates (e.g., "75% conception rate"), average services per conception, and established heat cycle patterns.

Excluded: Individual historical heat or artificial insemination event rows.

Herd Performance:

Payload: Sends average milk yield per animal, top/bottom 5 performers, and herd-wide average trends.

Excluded: Daily individual milk recording logs for all animals.

68.3 Hybrid RAG Architecture (Local + Cloud Context)

Standard RAG architectures query cloud-based vector databases, creating a critical vulnerability for an offline-first application: the "Offline Gap". If a user modifies data without internet access, the cloud database remains ignorant, leading to outdated AI recommendations.

68.3.1 Local Context Injection

To bridge the offline gap, the architecture enforces a pre-query local environment scan.

Pending Changes Scan: Before dispatching an AI query, the client queries the local IndexedDB sync\_queue for unsynced records relevant to the prompt's context (e.g., querying for a specific animal filters for that animal's pending changes).

The ai\_context\_summary Tag: Parsing heavy JSON blobs from the sync queue during an active query is inefficient. To resolve this, every offline action (e.g., database.write()) instantly generates a lightweight, NLP-ready string tag mapped to an ai\_context\_summary field (e.g., "Milk: 12L @ 5% Fat", "Vaccine: FMD", "Sold to Trader"). These tags are capped at 50 characters.

Prompt Assembly & Injection: Key extracted facts are prepended directly into the Gemini prompt header under a strict 200-token budget. The system filters context by recency and relevance, discarding routine records older than 7 days.

Format Example: "RECENT LOCAL CHANGES (Not yet synced to cloud): Ganga (GJ-101): Status changed to "Sold" 2 hours ago. User Query: Should I breed Ganga?".

AI Response Adjustment: Gemini evaluates both the historical cloud RAG baseline and the local pending changes. Conflict resolution rules dictate that the AI must prioritize local pending reality over historical cloud data. The AI seamlessly replies: "Ganga is no longer in your herd (Sold 2 hours ago). Would you like advice for another animal?".

68.3.2 Cloud Knowledge Base Retrieval (Static RAG)

For non-transactional knowledge, the system relies on the Gemini File Search Tool and Gemini Embedding APIs.

Ethno-Veterinary Practices (EVP): Validated herbal preparation protocols, ingredient lists, and success rates sourced from NDDB and ICAR. To optimize API requests, static protocols retrieved by the RAG system are cached locally in evp\_protocols\_cache using IndexedDB for 30 days.

Regional Grounding: Gujarat-specific agricultural datasets, disease outbreak records, and seasonal farming calendars are mapped contextually.

68.4 Sync Coordination & Cache Invalidation

Data states must be strictly reconciled when the device regains network connectivity to ensure context injection does not duplicate data now resident in the cloud base.

The "Handoff" Event: When the Network Status Monitor detects an active connection and the background sync is successfully completed, the sync\_queue is flushed.

Context Clearance: The Local Context Injection buffer is immediately returned to a null state for the synced records.

Cache Invalidation: The AI query response cache for the affected conversation thread is marked as "Stale". This invalidates local responses and forces a fresh generation from the Cloud RAG system during the next interaction, ensuring strict architectural synchronization.

68.5 User Experience & Transparency Indicators

To build user trust regarding data provenance and AI awareness, the UI explicitly surfaces when Local Context Injection has manipulated an AI response.

Offline Awareness Badge: If the RAG system utilized unsynced IndexedDB data, the AI chat bubble renders a distinct indicator badge: "📱 Using latest offline data".

Contextual Tooltip: Tapping the badge provides an explanatory tooltip: "Some data not synced yet. Recommendations based on your most recent changes.".

Discrepancy Warnings: If the system detects a severe logic conflict (e.g., Cloud RAG asserts an animal is "Pregnant", while Local Context asserts a "Failed PD Test"), the AI explicitly flags the warning in the output: "⚠️ I see conflicting data. Please sync to ensure accurate advice.".

## Prompt:

# 69. Proactive AI Content Generation

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core AI Infrastructure & User Engagement Module

\*\*Architectural Role:\*\* Transforms the application from a passive record-keeping tool into an active "Virtual Consultant" (Sathi) by leveraging predictive analytics, behavioral observation, and Retrieval-Augmented Generation (RAG) to deliver actionable insights.

\*\*Dependencies:\*\* Gemini API (gemini-pro), IndexedDB (`ai\_insights` collection), Dashboard Widget Engine, Local Sync Queue, Background Service Workers.

---

## 69.1 System Overview & Strategic Purpose

The Proactive AI Content Generation module represents a strategic shift from reactive logging to predictive farm management. Rather than waiting for the user to query the AI assistant, the system observes patterns in the background and surfaces high-value, low-volume intelligence.

To avoid "Notification Fatigue," this content is carefully curated, batched, and presented contextually. It strictly adheres to the "Zero-Cost Forever" strategy by utilizing off-peak background processing to maximize the Google Gemini Free Tier.

---

## 69.2 The "Quick Insights" UI System (Dashboard)

Proactive insights are surfaced primarily through the "Quick Insights" section on the main Dashboard, acting as the intelligent "Brain" of the interface.

### 69.2.1 Location & Visual Separation

\* \*\*Placement:\*\* Positioned in Dashboard Section 5 (Standard View), directly below system alerts to maintain a strict separation of concerns.

\* \*\*Visual Distinction:\*\* To differentiate "Probabilistic AI Advice" from "Deterministic System Alerts" (which use white backgrounds with Red/Orange/Yellow borders), AI Insight cards utilize a \*\*Light Purple/Lavender tint (#F3E5F5 to #EEF2FF)\*\*.

\* \*\*Iconography:\*\* Every card prominently features the AI Sparkle icon (✨) and a relevant category tag (e.g., #Health, #Finance, #Productivity).

### 69.2.2 Carousel Layout & Rotation Logic

\* \*\*Display Capacity:\*\* The widget uses a swipeable carousel (`PagerView`) rendering a maximum of 1 to 3 cards simultaneously to prevent UI clutter.

\* \*\*Auto-Rotation:\*\* Cards automatically rotate every 5 seconds or upon user swipe.

### 69.2.3 Interaction Model & Personalization Loop

Each Insight Card features interactive elements to drive action and train the model:

\* \*\*\[Tell Me More\]:\*\* Opens the AI Chat Interface pre-loaded with the specific insight's context for a deep-dive conversation.

\* \*\*\[Take Action\]:\*\* A deep link directly to the relevant operational form (e.g., "Add Feed Record" or "View Profile").

\* \*\*\[Dismiss\] (X):\*\* Removes the card from the active carousel.

\* \*\*Feedback Mechanism:\*\* Thumbs Up (👍) and Thumbs Down (👎) icons are provided. If a user downvotes financial tips, the AI personalization engine learns to reduce the frequency of that category for that specific farmer.

---

## 69.3 Proactive Content Categories (RAG-Driven)

The system generates insights across four primary domains by analyzing both cloud-stored history and the local IndexedDB.

### 69.3.1 Performance Insights

Highlights animals outperforming or underperforming relative to the herd average to drive culling or breeding decisions.

\* \*\*Logic:\*\* Benchmarking individual yield against the herd mean.

\* \*\*Example:\*\* \*"📊 Performance Insight: Ganga is your top performer. Milk production up 12% this month compared to herd average."\*.

### 69.3.2 Actionable Intelligence

Identifies batched tasks or compliance gaps that rule-based deterministic alerts might miss.

\* \*\*Logic:\*\* Groups similar upcoming biological or preventive tasks.

\* \*\*Example:\*\* \*"🎯 3 animals due for vaccination this week. Schedule a batch now to stay compliant."\*.

### 69.3.3 Financial Opportunities

Analyzes expenditure patterns against regional ICAR benchmarks.

\* \*\*Logic:\*\* Identifies standard deviation anomalies in categorized expenses.

\* \*\*Example:\*\* \*"💡 Feed costs are 40% above the regional average. Tap for optimization recommendations."\*.

### 69.3.4 Health Patterns & Seasonal Advisory

Predicts disease risk vectors by combining biological records with external environmental data.

\* \*\*Logic:\*\* Weather-based risk correlation (e.g., detecting temperature/humidity spikes) and lineage pattern detection.

\* \*\*Example:\*\* \*"✨ 3 animals showed heat cycle delays. Possible nutritional gap."\*. Or, \*"Heat wave expected tomorrow. Ensure adequate water access to prevent milk drop."\*.

---

## 69.4 Contextual Tricks & "Farming Partner" Tips

In addition to deep analytical insights, the AI acts as a subtle application coach and daily farming partner.

### 69.4.1 Behavioral Shortcuts (Feature Discovery)

\* \*\*Trigger Logic:\*\* The system tracks user navigation paths and repetitive manual tasks.

\* \*\*Delivery:\*\* Subtle tooltips overlaying UI elements or bottom-sheet tips appearing post-action.

\* \*\*OCR Discovery Example:\*\* If the system detects a user manually typing out 10 fields for a milk slip, it triggers a tooltip: \*"Next time, just snap a photo of your slip!"\*.

\* \*\*Batch Action Discovery:\*\* Suggesting bulk tools when a user repeatedly edits single records.

### 69.4.2 Daily "Morning Briefing" Integration

\* Generated daily to coincide with the farmer's morning wake-up time (e.g., 6:00 AM).

\* Delivered as part of the Dashboard greeting or via a non-intrusive push notification, offering a highly personalized tip based on herd size and recent activities.

---

## 69.5 Technical Implementation & Zero-Cost Strategy

To fulfill the strict requirement of operating within the Google Gemini Free Tier (1,500 requests/day), proactive generation relies on asynchronous, off-peak processing.

### 69.5.1 Off-Peak Processing Pipeline (The "Night Shift")

\* \*\*Execution Window:\*\* Heavy anomaly detection, benchmarking, and insight generation tasks are deferred to off-peak hours (strictly between \*\*2:00 AM and 4:00 AM local time\*\*).

\* \*\*Storage & Zero-Latency Access:\*\* The AI outputs are saved silently to the local IndexedDB `ai\_insights` collection. When the farmer opens the app in the morning, the Dashboard reads the cache instantly, ensuring zero API hits on load and zero visual latency.

\* \*\*Frequency Caps:\*\* To prevent annoyance, the background job generates a maximum of \*\*1 new insight per day\*\*. Unread insights rotate in the cache for 3 days before automatically expiring.

### 69.5.2 RAG with Local Context Injection

To prevent the "Offline Gap," proactive insights must reflect the most current reality of the farm.

\* \*\*Mechanism:\*\* The background processor scans the local `sync\_queue` for unsynced actions.

\* \*\*Injection:\*\* It injects pending offline changes (e.g., \*"Pending expenses: ₹12,500 feed"\*) into the system prompt. This ensures that the generated morning insight does not recommend buying feed if the farmer already recorded a bulk feed purchase offline the previous evening.

## Prompt:

# 70. Intelligent Offline Fallback System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Application Resilience & User Experience Module

\*\*Architectural Role:\*\* Ensures continuous usability and graceful degradation of AI and cloud-dependent features when network connectivity is lost or API quotas are exhausted, replacing broken states with functional local utilities.

\*\*Dependencies:\*\* IndexedDB (`offline\_knowledge\_pack` / `offline\_ai\_cache`), Network Status API, MiniSearch Engine, Service Workers, User Settings.

---

## 70.1 System Overview & Philosophy

The Intelligent Offline Fallback System serves as a critical safety net that prevents the application from locking up or displaying generic "Network Error" states when offline. Because the application relies on the Google Gemini API for advanced decision support, rural connectivity drops could severely impact usability.

To counter this, the module implements an \*\*"Honest UX"\*\* philosophy. It transparently communicates system limitations to the user and seamlessly transitions the interface from cloud-based generative AI to deterministic, rule-based local utilities. It operates not just as an error handler, but as a "Brain in a Box" maintaining operational continuity.

---

## 70.2 The "Offline Assistant" Modal (UI/UX)

When the user attempts to access the AI Chat interface without a network connection, the system overrides standard navigation and launches the Offline Assistant Modal.

### 70.2.1 Visual States & Triggers

\* \*\*Trigger Condition:\*\* User taps the global AI Icon while `navigator.onLine === false` or API quota is fully depleted.

\* \*\*Icon State Indicator:\*\* The standard AI sparkle icon is replaced by a Grey Robot icon (`#9E9E9E`) featuring a diagonal slash overlay. Tapping or hovering reveals a tooltip: \*"AI unavailable offline - Quick answers available"\*.

\* \*\*Transition & Backdrop:\*\* The modal slides up from the bottom of the screen (400ms ease-out animation). The background backdrop dims with a semi-transparent gray overlay (`#00000020`) and features a subtle \*\*diagonal stripes pattern\*\* to serve as a persistent visual cue that the app is in an offline state.

### 70.2.2 Modal Header & Structure

\* \*\*Title:\*\* "📚 Offline Quick Help".

\* \*\*Subtext:\*\* "AI unavailable without internet. Here's what we can help with:".

---

## 70.3 Core Offline Tools (The 4-Pillar Suite)

The modal provides four primary utilities driven entirely by locally cached data and JavaScript logic.

1. \*\*Common Questions (Static FAQs):\*\*

\* Displays an accordion list of 20 to 30 high-frequency, pre-answered questions stored in the user's native language.

\* \*Examples:\* "When should I breed after calving?", "What vaccines are mandatory?".

2. \*\*Rule-Based Calculators:\*\*

\* Provides instant, JavaScript-based mathematical forms that require no AI interpretation.

\* \*Included Tools:\* Feed Requirement Calculator, Breeding Window/Gestation Calculator, Profit/Loss Estimator, and Dry Period Calculator.

3. \*\*Local Knowledge Base Search:\*\*

\* Enables offline searching through the cached Ethno-Veterinary Practices (EVP) library.

\* Powered by the client-side \*\*MiniSearch\*\* engine, matching user queries against symptoms and ingredients without network calls.

4. \*\*Limited Typing & Queue System:\*\*

\* Replaces open-ended generative chat with a constrained input field ("Type Your Question").

\* As the user types, it auto-suggests matches from the local FAQ and Knowledge Base.

\* If a complex question is submitted, it enters the \*\*Offline Queue\*\* with the status \*"Will answer when online"\*, executing the prompt automatically upon reconnection.

---

## 70.4 Feature-Specific Degradation Protocols

Beyond the dedicated modal, the fallback system dictates how specific AI-integrated modules gracefully degrade across the application.

### 70.4.1 Health Diagnostics Fallback

\* \*\*Cloud Behavior:\*\* Multimodal AI analysis (images + text) mapping to veterinary protocols.

\* \*\*Offline Behavior:\*\* Instantly switches to a pre-built \*\*JavaScript Decision Tree\*\* symptom checker. Users select symptoms from checkboxes, and deterministic logic (e.g., \*Fever + Reduced Appetite + Discharge = Likely Metritis\*) provides a preliminary assessment and links to cached EVP protocols.

### 70.4.2 AI Name Suggestions Fallback

\* \*\*Cloud Behavior:\*\* Gemini generates culturally, seasonally, and gender-appropriate names.

\* \*\*Offline Behavior:\*\* The "Suggest Name" button icon changes from ✨ (AI) to 📱 (Offline). The system queries the `ai\_name\_bank` in `localStorage`, retrieving names from a locally cached list of 100 culturally curated names (50 male, 50 female).

### 70.4.3 Voice-First Data Entry Fallback (Honest UX)

\* \*\*Cloud Behavior:\*\* Cloud Speech API + Gemini for code-mixed ASR intent parsing.

\* \*\*Offline Behavior:\*\* The microphone icon is visually disabled (greyed out with a diagonal slash). Tapping it displays a toast: \*"Voice input requires internet connection to understand Gujarati accurately. Please type manually"\*. It avoids relying on poor-quality on-device recognition unless explicitly forced into "Quick Voice Mode" via settings, which displays a prominent red warning requiring manual text verification.

### 70.4.4 Financial Intelligence Fallback

\* \*\*Cloud Behavior:\*\* AI generates interpretive narratives, anomaly detection, and cost optimization strategies.

\* \*\*Offline Behavior:\*\* The "AI Insights" narrative card is hidden from the top of the P&L Report. The system defaults to displaying standard raw charts and calculated tables (driven by deterministic JavaScript), prompting the user: \*"Connect to internet and enable AI permissions to get strategic analysis"\*.

---

## 70.5 Data Architecture: Smart Pre-Loading (Hydration)

To make offline tools possible without bloating the initial PWA download size, the system uses a strict hydration strategy.

\* \*\*Data Structure (`offline\_knowledge\_pack`):\*\*

\* A compressed JSON structure stored within \*\*IndexedDB\*\* under the object store `offline\_ai\_cache` (or `evp\_protocols\_cache` for health).

\* Contains the top 50 FAQs, deterministic calculator logic, and the EVP symptom matrices.

\* \*\*Storage Footprint:\*\* Strictly capped at \*\*\~2–3 MB\*\* to protect limited storage on rural budget devices.

\* \*\*The "Freshness Engine":\*\*

\* The cache is not static. A background synchronization job executes weekly (or every 15 days for the name bank) when an active internet connection is detected.

\* The job silently queries the CDN/API to download updated seasonal FAQs, names, and protocols, updating the IndexedDB cache without interrupting the user.

---

## 70.6 "Remind Me When Online" Logic

To prevent users from abandoning tasks due to connectivity issues, the Offline Assistant Modal incorporates an intent-deferral mechanism.

\* \*\*Trigger:\*\* The user taps the primary `\[Remind Me When Online\]` footer button within the modal.

\* \*\*System Action:\*\*

1. Registers a background task listener via the Service Worker (or WorkManager in the Android wrapper).

2. Listens for the `CONNECTION\_ESTABLISHED` network event.

3. Upon reconnection, it dispatches a local Push Notification: \*"Internet is back. Gemini AI is ready to help!"\*.

4. Tapping the notification deep-links the user directly back into the active AI Chat interface to resume their query.

## Prompt:

# 71. Financial Reports (5 Types)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Analytics, Reporting Engine, & Data Output Layer

\*\*Architectural Role:\*\* Transforms raw transactional data (`financial\_transactions`) and operational data (`production\_records`) into actionable economic intelligence through five specialized financial reports.

\*\*Dependencies:\*\* Financial Transaction System, Animal Master System, Milk Recording System, AI Integration System (Gemini), `react-pdf/renderer` (Offline PDF generation), Client-Side Computation Engine.

---

## 71.1 System Overview & Objectives

The Financial Reports module is the economic control center of the Dairy Sathi application, accessed primarily via the "Finance" tab on the Bottom Navigation Bar and the Reports module. It replaces fragmented paper ledgers with real-time, offline-capable financial visualizations and compliance-ready reporting.

The system categorizes deep-dive analytics into five distinct, specialized reports (the "Big 5"), each addressing a specific farm management use case. It strictly decouples deterministic mathematical calculations from AI-driven interpretive analytics to guarantee 100% accuracy.

---

## 71.2 Common Architecture & Data Integrity

All five financial reports share a foundational architectural approach designed for rural, offline environments.

### 71.2.1 Deterministic Calculation Engine

\* \*\*The "Truth in Math" Rule:\*\* To eliminate Large Language Model (LLM) mathematical hallucinations, all arithmetic aggregations (Sums, Averages, Medians, ROI, Profit Margins) are executed deterministically by native JavaScript utility functions running locally.

\* \*\*AI Boundary:\*\* The Google Gemini AI is strictly limited to interpreting the pre-calculated results (e.g., explaining cost anomalies) and is forbidden from performing arithmetic operations.

\* \*\*Caching:\*\* Processing thousands of transactions is computationally heavy on budget Android devices. Financial summaries are cached in IndexedDB with a 7-day Time-To-Live (TTL) for standard reports, or instantly invalidated if a new transaction is recorded.

### 71.2.2 Incomplete Data Handling (V11.2 Graceful Degradation)

Because the application supports "Quick Entry Mode" (which allows saving records without immediate cost data), the reports must handle null values gracefully to avoid skewing averages.

\* \*\*Disclaimer Banner:\*\* If records exist within the selected period without cost data, a warning banner appears at the top: \*"Note: \[X\] records exclude costs. Net Profit may be lower than shown. Totals may be underestimated"\*.

\* \*\*Visual Representation:\*\* Missing values display as `"Not recorded"`, `--`, or `N/A` rather than `₹0`, preserving mathematical integrity.

\* \*\*Chart Annotations:\*\* Incomplete data points in charts are marked with an asterisk (\*) or a hatched pattern.

### 71.2.3 Universal Controls

\* \*\*Period Selector:\*\* A persistent control allowing users to toggle between views: \*This Month\*, \*Last Month\*, \*Last 3 Months\*, \*Last 6 Months\*, \*This Year\*, or a \*Custom Date Range\*.

\* \*\*Filtering:\*\* Options to filter by specific Animal, Payment Status (Completed/Pending), or Transaction Type, plus a toggle for "Complete records only".

---

## 71.3 Report 1: Monthly Profit & Loss Statement (P&L)

\*\*Priority:\*\* Highest (Core Financial Health Check).

\*\*Usage Frequency:\*\* Monthly active review by \~60% of the user base.

\*\*Core Purpose:\*\* To answer the fundamental question: \*"Am I making money or losing money this month?"\*.

### 71.3.1 Structure & Calculation Logic

\* \*\*Formula:\*\* `Net Profit = Total Income - Total Expenses`.

\* \*\*Income Aggregation:\*\* Sums Milk Sales (Cooperative + Private), Animal Sales, Manure, and Subsidies.

\* \*\*Expense Aggregation (COGS & OpEx):\*\* Sums Feed (Concentrate, Fodder), Medicine, Labor, Electricity, and Repairs.

\* \*\*Profit Margin Calculation:\*\* `(Net Profit / Total Income) \* 100`.

### 71.3.2 UI & Visualizations

\* \*\*The "Big 3" Summary Cards:\*\*

\* \*Total Income:\* Rendered in semantic Green (#10B981).

\* \*Total Expenses:\* Rendered in semantic Red (#EF4444).

\* \*Net Profit/Loss:\* Color-coded (Blue/Green for Profit, Orange/Red for Loss).

\* \*\*Visual Trend Chart:\*\* A stacked bar chart or simple bar chart comparing Income vs. Expense over the last 6 months.

\* \*\*Month-over-Month (MoM) Comparison:\*\* A detailed table comparing current period performance against the previous period, highlighting absolute change (₹) and percentage variance (e.g., "↑ 12% vs Last Month").

---

## 71.4 Report 2: Category-Wise Expense Breakdown

\*\*Priority:\*\* High (Cost Control & Optimization).

\*\*Usage Frequency:\*\* Monthly review by \~40% of users.

\*\*Core Purpose:\*\* Identifies cost leakages by answering \*"Where is the money going?"\*.

### 71.4.1 Structure & Drill-Down Architecture

\* \*\*Data Structure:\*\* Aggregates transactions strictly based on the 100+ Category Hierarchy (Nutrition, Health, Breeding, Labor).

\* \*\*Level 1 (Main Cards):\*\* High-level categories (e.g., \*Veterinary & Health\*) displaying the total amount spent and percentage of total expenses (e.g., "₹5,460 - 30%").

\* \*\*Level 2 (Expansion):\*\* Expanding a main category reveals sub-categories (e.g., \*Veterinary -> Vaccination / Deworming / Treatments\*).

\* \*\*Level 3 (Transaction List):\*\* Deep links direct the user to the individual `financial\_transaction` records composing those totals.

### 71.4.2 Visualizations & Insights

\* \*\*Distribution Chart:\*\* A prominent Donut Chart or Pie Chart segmenting the top 6-8 major expense categories. Smaller, fragmented expenses are aggregated into an "Other" segment to maintain visual clarity. Tapping a slice dynamically filters the list below.

\* \*\*"Top 5 Spenders":\*\* A dedicated highlight section surfacing the single largest expense items (e.g., "Concentrate Feed Purchase - ₹15,000") to immediately flag major cost drivers.

\* \*\*Trend Analysis:\*\* Directional arrows (↑/↓) marking categories that have spiked compared to the last period.

---

## 71.5 Report 3: Per-Animal Profitability Analysis

\*\*Priority:\*\* Strategic Asset Management.

\*\*Usage Frequency:\*\* Quarterly evaluation (\~30% of users).

\*\*Core Purpose:\*\* Critical for culling decisions. Evaluates individual unit economics to identify which animals are assets and which are liabilities ("Which cow is paying for the others?").

### 71.5.1 Unit Economics & Allocation Algorithm

\* \*\*Calculation Logic:\*\* Calculates Net Profit for a specific UUID (`animal\_id`) over a given time window.

\* \*\*Formula:\*\* `Net\_Profit = (Milk Revenue + Calf Revenue + Manure Value) - (Direct Costs + Allocated Shared Costs)`.

\* \*\*Direct Cost Attribution:\*\* Links specific expenses (Veterinary treatments, AI Service Fees) directly to the animal via `linked\_animal\_id`.

\* \*\*"Adult Unit" Logic (Shared Costs):\*\* Shared farm expenses (e.g., Bulk Feed, Electricity, General Labor) are programmatically divided by the total number of adult animals to establish a baseline per-cow overhead cost.

### 71.5.2 Analytics Output

\* \*\*Ranking:\*\* Generates a sorted list from "Most Profitable" (Best Earner) to "Loss-Making" (Biggest Loser).

\* \*\*Visual Flags:\*\* Employs traffic light indicators: Green (Profitable), Yellow (Break-even), and Red (Loss). High-maintenance animals are explicitly flagged for attention.

\* \*\*Lifetime Value (LTV) Projection:\*\* Predicts future profitability based on current lactation decline rates (e.g., \*"At current decline rates, Cow 104 will become unprofitable in 3 months. Plan to dry off or cull."\*).

---

## 71.6 Report 4: Cash Flow Summary

\*\*Priority:\*\* Medium (Liquidity Management).

\*\*Usage Frequency:\*\* Weekly Check (\~20% user base).

\*\*Core Purpose:\*\* Distinguishes between "Paper Profit" and "Cash on Hand" to assess operational solvency. Answers: \*"Can I afford to buy feed right now?"\*.

### 71.6.1 Data Logic

\* \*\*Filtering:\*\* The report bypasses standard accrual logic and filters records strictly by the `payment\_status` enum (`Completed` vs. `Pending`).

\* \*\*Current Position:\*\* `Sum(Completed Income) - Sum(Completed Expenses)`.

\* \*\*Projected Position:\*\* `Current Cash + Sum(Pending Income) - Sum(Pending Expense)`.

### 71.6.2 Layout & Features

\* \*\*Pending Ledger (Receivables & Payables):\*\*

\* \*Money You Will Receive:\* Lists Pending Income (e.g., milk payments owed by the cooperative on the 10-day cycle).

\* \*Money You Need to Pay:\* Lists Pending Expenses (e.g., outstanding feed supplier bills).

\* \*\*Aging Analysis Buckets:\*\* Breaks down overdue payments by timeframe: 0-7 days (Immediate Action), 8-30 days (Watch List), and 30+ days (Critical/Overdue).

\* \*\*Projection Engine:\*\* A forecast card and line graph mapping the projected cash trajectory for the next 30 days based on pending due dates.

---

## 71.7 Report 5: Annual Summary for Tax & Loans

\*\*Priority:\*\* Medium (Critical for External Compliance).

\*\*Usage Frequency:\*\* Low/Annual (\~10% user base).

\*\*Core Purpose:\*\* Generation of professional, consolidated financial statements tailored for external stakeholders, such as bank managers, loan officers, and tax authorities.

### 71.7.1 Structure & Configuration

\* \*\*Fiscal Year Alignment:\*\* Defaults strictly to the Indian Financial Year (\*\*April 1st to March 31st\*\*).

\* \*\*Formal Header (Letterhead):\*\* Automatically maps data from the Farm Profile settings to generate a professional document header including Farm Name, Owner Name, Location (Village/District), Phone Number, and Current Herd Size.

\* \*\*Month-wise Tabular View:\*\* An accounting grid demonstrating Income, Expense, and Profit for each month of the selected financial year to prove seasonal cash flow stability to lenders.

\* \*\*Operational KPIs (Bank Requirements):\*\* Beyond pure cash, the report calculates banking KPIs including:

\* \*Herd Composition:\* Total animal breakdown (Cows vs. Buffaloes).

\* \*Efficiency Metrics:\* Cost per Liter of milk production, Revenue per Liter.

\* \*ROI:\* Return on Investment percentage.

---

## 71.8 Export & Delivery Engine

All five reports leverage a robust, offline-capable export system designed for sharing with external partners.

### 71.8.1 Formatting & Typography Specifications

\* \*\*Data Typography Rule:\*\* All numerical tabular data (currency amounts, decimals) \*\*MUST\*\* utilize `--font-data` (the `Roboto Mono` monospace font family) to guarantee vertical decimal alignment.

\* \*\*Number Formatting:\*\* Adheres globally to the Indian Numbering System (`Intl.NumberFormat('gu-IN')`), utilizing the Lakhs/Crores format (e.g., `1,23,456.78`) rather than Western millions.

\* \*\*Currency Symbol:\*\* The Indian Rupee symbol (`₹`) is prepended with no space.

### 71.8.2 Export Capabilities

\* \*\*PDF Generation (`react-pdf/renderer`):\*\* Generates a professional, branded A4 document entirely on the client-side (offline). Includes options for password protection, signature declaration placeholders (Date/Place/Signature), and appending a ZIP bundle of linked digital receipts.

\* \*\*Bank Loan Package (KCC Format):\*\* A specific PDF template dynamically formatted to match the exact application requirements of the Indian Kisan Credit Card (KCC) scheme.

\* \*\*Excel/CSV (Raw Data Dump):\*\* Outputs flat tables of transactions for advanced manual analysis on desktop computers.

\* \*\*WhatsApp Summary:\*\* Compiles a plain-text, condensed summary optimized for immediate sharing via mobile messaging.

### 71.8.3 AI Enhancement Layer (V11.3)

If the user provides explicit consent (and PII is scrubbed via the Anonymization Pipeline), the export engine queries the Gemini API to prepend an \*\*"AI Executive Summary"\*\* to the top of the generated report. This feature translates the raw financial grids into a 3-sentence natural language interpretation (e.g., \*"Your profit is up 10%, driven by higher milk prices. However, feed costs have also risen. Consider checking for wastage."\*).

## Prompt:

# 72. Non-Financial Reports (5 Types)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Analytics, Operational Engine, and Data Visualization

\*\*Architectural Role:\*\* Transforms raw biological and operational farm data into actionable intelligence, prioritizing herd biology, health compliance, and productivity tracking.

\*\*Dependencies:\*\* Animal Master System, Breeding Module, Health Register, Alert Engine, Client-Side Computation Engine, AI Integration System (Gemini API).

---

## 72.1 System Overview & Objectives

While the Financial Reports analyze the farm's economic output, the Non-Financial Reports (Operational Reports) act as the biological command center. These five core reports are designed to manage herd health, optimize reproductive efficiency, and track physical assets. They translate complex, scattered operational events into high-level strategic visualizations and daily actionable checklists.

All non-financial reports utilize a local-first computation architecture, drawing data instantly from IndexedDB to ensure 100% offline availability. To maintain data integrity without causing alert fatigue, these reports gracefully handle incomplete data (e.g., records submitted via Quick Entry mode) by calculating metrics based on the existence of biological events rather than exhaustive metadata.

---

## 72.2 Report 1: Breeding Calendar & Timeline

\*\*Priority:\*\* Highest (Most Critical Operational Report).

\*\*Usage Frequency:\*\* Daily/Weekly (\~60% of users check daily).

\*\*Core Purpose:\*\* Acts as the farmer's daily "To-Do List" by transforming abstract dates and intervals into concrete, scheduled tasks.

### 72.2.1 Structure & Visualizations

\* \*\*Visual Format:\*\* A Gantt-style timeline or visual calendar showing upcoming breeding events.

\* \*\*Time Views:\*\* Users can toggle between "Today Only" (default), "This Week", "Next 30 Days", and "Custom" views.

\* \*\*Priority Color-Coding:\*\*

\* \*\*🔴 Red (Overdue):\*\* High-priority alerts such as calving overdue (+5 days) or PD tests missed.

\* \*\*🟠 Orange (Due Today):\*\* Immediate actions like deworming or scheduled vaccinations.

\* \*\*🟡 Yellow (Upcoming):\*\* Preparatory alerts like expected heat (-2 days) or expected calving (-5 days).

\* \*\*Forecasting Engine:\*\* Integrates the deterministic prediction algorithm to display expected heat cycles, scheduled Pregnancy Diagnosis (PD) tests (typically 75 days post-AI or user-configured), and estimated calving dates.

---

## 72.3 Report 2: Health & Vaccination Compliance

\*\*Priority:\*\* High (Regulatory & Herd Immunity Tracking).

\*\*Core Purpose:\*\* Evaluates how strictly the farm is adhering to preventive care protocols and establishes an objective baseline for herd health.

### 72.3.1 Key Metrics & Analytics

\* \*\*Compliance Score (%):\*\* Displays a calculated percentage reflecting on-time vaccinations and deworming administration. A vaccination is considered "on-time" if administered within ±7 days of the due date.

\* \*\*Calf Tracker Focus:\*\* Features a specialized tracking section dedicated to the intensive 7-dose deworming schedule required for calves aged 0–6 months.

\* \*\*Data Completeness Independence:\*\* Missing optional data (e.g., vaccine cost) does not penalize the compliance score; compliance is based strictly on the existence of the biological event. A separate "Data Completeness Score" metric (e.g., 85%) is displayed in the header to give veterinarians context on record quality.

---

## 72.4 Report 3: Barren & Problem Animals Analysis

\*\*Priority:\*\* High (Culling Decision Support & Waste Reduction).

\*\*Core Purpose:\*\* Identifies reproductive failures to prevent ongoing financial bleed, effectively flagging "Negative Assets" consuming resources without producing value.

### 72.4.1 Classification & Financial Impact

\* \*\*Detection Criteria:\*\* Automatically flags animals that meet critical failure thresholds, such as 3+ failed Artificial Inseminations (AIs), remaining "Open" (non-pregnant) for >120 days, or being formally classified as "Barren".

\* \*\*Severity Tiers:\*\* Segments animals into actionable categories:

\* \*Critical (Red):\* 3+ failed AIs or >730 days open. Immediate culling or veterinary action recommended.

\* \*Concerning (Orange):\* 2 failed AIs or >365 days open.

\* \*Watch List (Yellow):\* 1 failed AI or approaching 120 days open.

\* \*\*Economic Impact Visualization:\*\* Calculates the estimated daily feed cost wasted on these non-productive animals to strongly incentivize culling or intervention decisions.

---

## 72.5 Report 4: Herd Structure & Composition

\*\*Priority:\*\* Strategic Planning (Quarterly/Annual Review).

\*\*Core Purpose:\*\* Provides a high-level overview of the farm's biological capital, evaluating long-term sustainability and operational balance.

### 72.5.1 Demographics & Forecasting

\* \*\*Age Pyramid Visualization:\*\* Utilizes a stacked horizontal bar chart (Age Pyramid) to contrast the balance between productive adults and growing young stock.

\* \*\*Segment Tracking:\*\* Categorizes the herd visually into Calves (0-1y), Heifers (1y-Calving), Milking Cows, and Dry Cows.

\* \*\*Production State Distribution:\*\* Uses a "Production Donut" chart highlighting the economic states (Milking, Dry, Heifer, Calf) to identify ideal ratio deviations (e.g., "Too many dry cows" or "Not enough replacement heifers").

\* \*\*Replacement Forecasting:\*\* Helps farm managers project future milk production capacity based on the pipeline of heifers nearing lactating age versus older cows requiring replacement.

---

## 72.6 Report 5: Disease & Treatment History

\*\*Priority:\*\* Medium (Epidemiology & ROI of Prevention).

\*\*Core Purpose:\*\* Detects recurring health patterns and analyzes the financial efficacy of preventive medicine versus reactive treatments.

### 72.6.1 Analytics & Trend Identification

\* \*\*Top 10 Enemies Chart:\*\* A horizontal bar chart mapping specific disease incidence frequencies across the herd (e.g., charting the highest case counts).

\* \*\*Seasonal Pattern Analysis:\*\* Identifies time-based trends and outbreaks (e.g., detecting sudden spikes in Mastitis during the monsoon season) to inform future preventive measures.

\* \*\*Prevention vs. Cure Analysis:\*\* A 100% stacked bar chart breaking down the cost ratios between preventive care (vaccines, deworming) in green, and reactive clinical treatments in red. The objective visualization proves the ROI of investing in prevention.

---

## 72.7 Common Reporting Architecture & Features

All non-financial reports share a unified presentation and interaction framework.

### 72.7.1 Filtering & UI Mechanics

\* \*\*Global Filters:\*\* Users can filter reports dynamically by Time/Date Range (e.g., Last Month, This Year, Custom), specific Animal, Species (Cow/Buffalo), or Status (Active/Archived).

\* \*\*Visual Hierarchy:\*\* Key summary metrics are presented in top-level cards with bold text. Color coding strictly follows the "Traffic Light" logic (Green = Positive/Healthy, Red = Critical/Warning).

\* \*\*Handling Incomplete Data:\*\* Charts gracefully accommodate missing data (such as skipped production consumption stats). Broken lines, asterisks, or hatch patterns indicate gaps, alongside footnotes like \*"Totals represent minimum confirmed production"\*.

### 72.7.2 AI Integration & Exports

\* \*\*Executive Summaries:\*\* Reports incorporate the Gemini API to generate 3-sentence natural language summaries at the header (e.g., \*"Vaccination compliance dropped 10% this month. Schedule FMD boosters immediately."\*).

\* \*\*Export Formats:\*\*

\* \*\*PDF:\*\* High-resolution, professional documents branded with the Farm Name for sharing with veterinarians or cooperative officers.

\* \*\*Excel/CSV:\*\* Raw data exports allowing advanced users to conduct independent analysis.

\* \*\*WhatsApp/Image:\*\* Compressed snapshot generation of specific charts optimized for low-bandwidth sharing.

## Prompt:

# 73. Export Functionality (PDF/Excel)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Output & Compliance Generator

\*\*Architectural Role:\*\* Transforms the application's local IndexedDB operational and financial data into professional, shareable, and compliance-ready documents entirely offline.

\*\*Dependencies:\*\* `react-pdf/renderer` (PDF generation), `xlsx` (Excel/CSV generation), AI Integration System (Gemini API for summaries), File System Access API, Native OS Share APIs.

---

## 73.1 System Overview & Architectural Philosophy

The Export Functionality module is designed to bridge the gap between digital farm management and the physical documentation requirements of the Indian dairy ecosystem. Rural farmers frequently require formal printed reports for visiting veterinarians, cooperative auditors, and bank loan officers.

### 73.1.1 Offline-First Generation Constraint

Because these reports are often required in environments with poor or non-existent connectivity, the application \*\*MUST NOT\*\* rely on cloud functions (e.g., AWS Lambda or Firebase Cloud Functions) to generate documents.

\* \*\*PDF Generation:\*\* The system uses `react-pdf/renderer` to construct, style, and render complex PDF documents directly within the device's browser/WebView using locally cached IndexedDB data.

\* \*\*Data Privacy:\*\* By executing report generation entirely on the client side, sensitive financial and farm data remains strictly on the device, ensuring maximum privacy.

---

## 73.2 The Export Configuration Dialog (UI)

Users trigger the export engine via the "Export" icon (📥) in the global header, the "Bulk Export" button during selection modes, or via the "More Options" (⋮) context menu. This opens a comprehensive modal overlay allowing deep customization of the output.

### 73.2.1 Scope Selection

The dialog first defines the dataset to be exported:

\* \*\*All Records:\*\* Exports the entire history of the active module.

\* \*\*Selected Only:\*\* Exports only the records checked during Bulk Selection mode.

\* \*\*Filtered View:\*\* Exports records matching the currently applied filters (e.g., "Only Feed Expenses").

\* \*\*Custom Date Range:\*\* Provides "From" and "To" date pickers to isolate specific operational periods.

### 73.2.2 Format Selection

\* \*\*PDF (Formatted Document):\*\* Professional report with branding, layout formatting, and embedded images. Estimated file size (\~2-5 MB) is displayed dynamically.

\* \*\*Excel/CSV (Spreadsheet):\*\* Raw tabular data optimized for desktop analysis and custom calculations. Estimated file size (\~500 KB).

\* \*\*JSON:\*\* Machine-readable backup format for developer troubleshooting or database porting.

### 73.2.3 Detail Level Configuration

Users can toggle the inclusion of specific data layers via multi-select checkboxes:

\* `\[x\]` Activity descriptions / Basic Information (Required)

\* `\[x\]` Animal details (breed, age, status)

\* `\[x\]` Metadata (recorded by, date/time, entry method)

\* `\[ \]` Animal photos or receipt thumbnails

\* `\[ \]` Detailed notes and comments

\* `\[ \]` Cost breakdown and financial summaries

\* `\[ \]` Related records (links to connected activities).

---

## 73.3 Core Export Templates & Use Cases

The engine dynamically formats the output based on the specific module triggering the export, supporting several highly specialized document templates.

### 73.3.1 Financial & Compliance Exports

\* \*\*Standard Financial Statement:\*\* A clean, print-friendly Profit & Loss summary detailing income versus expenses.

\* \*\*Bank Loan Package (KCC Format):\*\* A specific PDF template dynamically formatted to match the exact application requirements of the Indian Kisan Credit Card (KCC) scheme. It includes herd valuation, projected cash flow, and vaccination certificates to prove risk mitigation.

\* \*\*Tax Filing Report:\*\* Categorized financial totals optimized for formal accounting and Income Tax Return (ITR) submissions.

### 73.3.2 Biological & Veterinary Exports

\* \*\*The "Medical File" (Health Certificate):\*\* Contains the farm details header, animal ID/photo, and a complete chronological table of vaccinations, dewormings, and illnesses. Crucial for veterinary review or animal sales.

\* \*\*Production Certificate:\*\* Highlights peak milk yield, total current lactation volume, and the rendered Lactation Curve graph to prove genetic value to buyers.

\* \*\*Activity Audit Log:\*\* A complete chronological timeline of every event recorded, grouped by date or activity type, serving as an operational audit trail.

---

## 73.4 Advanced Export Features

### 73.4.1 AI Enhancement Layer (V9.0/V11.3)

If the user checks the `\[x\] Add AI-generated summary and insights` option, the system leverages the Gemini API to analyze the exported dataset before PDF compilation.

\* \*\*Execution:\*\* PII (Personally Identifiable Information) and vendor names are strictly stripped from the payload.

\* \*\*Output:\*\* The AI generates an "Executive Summary" (e.g., \*"Your profit is up 10%, driven by higher milk prices. However, feed costs have also risen. Consider checking for wastage."\*) which is prepended to the first page of the PDF.

\* \*\*UI Warning:\*\* An info icon alerts the user that \*"AI analysis adds 10-15 seconds to export time"\*.

### 73.4.2 Evidence Export (ZIP Bundling)

For rigorous financial audits, the system supports generating a "With Receipts" package.

\* \*\*Process:\*\* The system generates the PDF Report, fetches all linked receipt/invoice images for the period, renames them contextually (e.g., `Date\_Amount\_Category.jpg`), and bundles them together into a single `.ZIP` file.

### 73.4.3 Security & Protection

\* \*\*PDF Password Protection:\*\* Users can select `\[x\] Password protect file` and input a minimum 8-character password. The PDF is encrypted locally, ensuring unauthorized persons cannot view the document even if the file is intercepted.

\* \*\*Confidentiality Footer:\*\* A toggleable option to append a "Confidential Farm Data" disclaimer to all pages.

---

## 73.5 Formatting & Styling Specifications

### 73.5.1 PDF Typography & Standards

To ensure professional, official-looking documents, strict rendering rules are enforced:

\* \*\*Data Typography Rule:\*\* All numerical tabular data (currency amounts, decimal measurements) \*\*MUST\*\* utilize `--font-data` (`Roboto Mono` monospace font family) to guarantee perfect vertical decimal alignment.

\* \*\*Number Formatting:\*\* Global adherence to the Indian Numbering System (`Intl.NumberFormat('gu-IN')`), rendering values in the Lakhs/Crores format (e.g., `1,23,456.78`).

\* \*\*Currency Symbol:\*\* The Indian Rupee symbol (`₹`) is prepended with no space.

\* \*\*Letterhead Branding:\*\* Every PDF auto-populates a formal header pulling from the Farm Profile settings, including the Farm Logo, Farm Name, Owner Name, Location, Phone Number, and Export Date.

### 73.5.2 Excel/CSV Structure

When spreadsheet formats are selected, data is output across multiple tabs:

\* \*\*Sheet 1 (Raw Log):\*\* Flat data table with distinct columns for ID, Date, Time, Type, Animal Details, Cost, Recorded By, and Notes.

\* \*\*Sheet 2 (Summary Statistics):\*\* Aggregated metrics, pivot-ready category totals, and KPI counts.

\* \*\*Sheet 3 (AI Summary):\*\* The text-based AI analysis (if enabled).

\* \*\*Sheet 4 (Data Dictionary):\*\* Column definitions and data type explanations to assist accountants.

---

## 73.6 Generation, Delivery, & File Management

### 73.6.1 Processing Workflow

1. \*\*Preparation:\*\* Upon clicking `\[Export\]`, the system calculates the file size and prepares the IndexedDB data query.

2. \*\*Generation:\*\* A loading spinner displays progress (e.g., \*"Generating export... 45%"\*). If AI is enabled, the UI indicates \*"AI analyzing profile..."\*.

3. \*\*File Naming:\*\* The system auto-generates a standardized filename based on scope and date (e.g., `DairySathi\_Activities\_Filtered\_Nov2024.pdf`), which the user can edit.

### 73.6.2 Delivery Mechanisms

Once rendering completes, a bottom sheet titled "Export Complete" slides up with the exact file size and four delivery options:

1. \*\*\[Download to Device\] (📥):\*\* Saves the file directly to the OS "Downloads" folder.

2. \*\*\[Share\] (🔗):\*\* Triggers the Native OS Share Sheet. This is optimized for \*\*WhatsApp\*\*, the primary sharing method for rural Indian farmers, attaching the PDF directly to a message.

3. \*\*\[Upload to Google Drive\]:\*\* If the user's account is linked, silently uploads the file to the auto-created `/DairySathi/Exports/` directory in their cloud storage.

4. \*\*\[Open in App\] (📄):\*\* Launches the device's default document viewer for immediate inspection or Wi-Fi/Bluetooth printing.

### 73.6.3 Export History

A "Recent Exports" section under Settings > Data Management retains the last 10 generated exports in local storage for 30 days, allowing the user to re-download or share them without re-running heavy local processing tasks.

## Prompt:

# 74. PWA Features & Lifecycle Management

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Application Infrastructure & User Experience Module

\*\*Architectural Role:\*\* Manages the deployment, installation, background execution, and update lifecycles of the application, ensuring it behaves indistinguishably from a native application across mobile and desktop environments while functioning completely offline.

\*\*Dependencies:\*\* Service Worker API, Cache Storage API, Web App Manifest, Workbox (v7.0+), IndexedDB, Client-Side JavaScript Engine.

---

## 74.1 Architectural Overview & Core Components

The Progressive Web App (PWA) architecture acts as the native shell for Dairy Sathi, specifically engineered to navigate the unreliable 2G/3G network conditions prevalent in rural environments. It guarantees a seamless application lifecycle without risking offline data loss during updates.

### 74.1.1 The Hybrid Shell Strategy

\* \*\*Core Architecture:\*\* The application is constructed as a Single Page Application (SPA) leveraging React.

\* \*\*Service Worker Engine:\*\* Utilizes Workbox 7.0+ to manage the complex precaching of the "App Shell" (HTML, CSS, JS, Fonts, Icons) and the runtime caching of dynamic assets.

\* \*\*Data Separation:\*\* Application code and static assets are cached strictly via the Service Worker, whereas user data is isolated entirely within IndexedDB (via Dexie.js). This separation guarantees that clearing the browser cache or updating the application code never destroys the user's operational farm data.

\* \*\*Persistent Storage API:\*\* Invoked to protect the local IndexedDB and Service Worker caches from being automatically purged by the browser during low-storage events.

---

## 74.2 Installation Strategy (Hybrid Approach)

To maximize installation rates among rural farmers without causing disruption, the system implements a "Progressive Installation" funnel consisting of three graduated stages.

### 74.2.1 Stage 1: The Subtle Banner (First Visit)

\* \*\*Trigger:\*\* Appears exactly 3 seconds after the initial page load to avoid blocking the first-time user experience.

\* \*\*UI Placement:\*\* A compact 60px height banner fixed at the bottom of the screen, layered above the bottom navigation bar.

\* \*\*Design:\*\* Features a light blue background (`#E3F2FD`), a download icon, and the message: \*"Install Dairy Sathi for better offline access and faster loading"\*.

\* \*\*Dismissal Logic:\*\* Includes a close (X) button and a `\[Not Now\]` link. If dismissed, the banner is programmatically hidden for 7 days, returning on the 8th day.

### 74.2.2 Stage 2: Engagement-Based Prompt (Modal)

\* \*\*Trigger:\*\* Activated only after the user has demonstrated engagement (e.g., completing 3 sessions, hitting 5 minutes of total usage time, or completing 1 meaningful action like adding an animal).

\* \*\*UI Pattern:\*\* A centered modal overlay with a dimmed background.

\* \*\*Content:\*\* Clearly enumerates the PWA benefits tailored to the farmer: "Works offline, Faster loading, Home screen access, No app store needed".

\* \*\*Dismissal Logic:\*\* If the user selects `\[Not Now\]`, the system suppresses this prompt for 30 days.

### 74.2.3 Stage 3: Manual Installation Trigger

\* \*\*Location:\*\* Permanently accessible via `Settings > About` (Category 13).

\* \*\*Action:\*\* A dedicated `\[Install Dairy Sathi\]` button manually invokes the browser's native installation prompt. If the PWA is already installed, the button state updates to a read-only \*"✓ Installed"\*.

---

## 74.3 Update Strategy & Service Worker Lifecycle

Because network drops are frequent in rural areas, pushing code updates presents a high risk of application corruption ("White Screen of Death"). The architecture mitigates this using a deterministic 3-Tier Update System combined with a "Safe Update Protocol".

### 74.3.1 Remote Configuration Logic

\* \*\*Detection:\*\* The app gauges update urgency by fetching a lightweight JSON manifest (`https://updates.dairysathi.com/meta.json`) on app launch and upon foregrounding (if more than 1 hour has elapsed).

\* \*\*Silent Download:\*\* The Service Worker fetches new assets silently in the background and places them into a temporary waiting cache, preventing disruption to the active session.

### 74.3.2 The 3-Tier Notification System

Once assets are 100% downloaded and verified, the application triggers a notification based on the update's defined urgency:

1. \*\*Type A: Optional Updates (Minor):\*\* A non-blocking bottom snackbar appears. If ignored, the update automatically applies upon the next natural application restart.

2. \*\*Type B: Recommended Updates (Significant):\*\* A modal dialog surfaces containing localized release notes and a `\[Remind Later\]` option. These escalate to Type C forced updates after 2 weeks.

3. \*\*Type C: Critical/Force Updates (Security/Schema Migration):\*\* A full-screen blocking modal appears preventing further application use. The only action available is `\[Update Now\]`, explicitly utilized for major database schema transitions.

### 74.3.3 The `skipWaiting` Execution Protocol

\* \*\*Action:\*\* When the user explicitly accepts the update prompt, the UI posts a `{ type: 'SKIP\_WAITING' }` message to the Service Worker.

\* \*\*Activation:\*\* The new Service Worker instantly takes control of all clients and purges outdated caches.

\* \*\*Data Protection:\*\* During the forced page reload, the active offline `sync\_queue` persisting in IndexedDB remains entirely untouched, guaranteeing zero data loss. Any active form data is auto-saved to `localStorage` just prior to the reload, allowing the user to seamlessly resume entry post-update.

---

## 74.4 Mobile & Desktop OS Integration

Dairy Sathi integrates deeply with device operating systems to minimize friction and replicate a compiled native experience.

### 74.4.1 Android Home Screen Shortcuts

\* \*\*Mechanism:\*\* Implemented via the `shortcuts` array within the Web App Manifest, providing "Zero-Tap Navigation" directly from the Android home screen.

\* \*\*Shortcut Configurations:\*\*

1. \*\*View Dashboard\*\* (`/dashboard`)

2. \*\*Add Animal\*\* (`/animals/add`)

3. \*\*Record Milk\*\* (`/milk/add`)

4. \*\*View Alerts\*\* (`/alerts`)

\* \*\*Interaction:\*\* Long-pressing the app icon reveals these shortcuts, allowing farmers to bypass the app shell and jump directly to high-frequency tasks.

### 74.4.2 Badge Notification System

\* \*\*API Usage:\*\* Utilizes the W3C Badging API (`navigator.setAppBadge` / `navigator.clearAppBadge`) to render a notification counter directly on the application's home screen icon.

\* \*\*State Management:\*\* The badge count synchronizes in real-time with the total number of active, non-snoozed alerts across the system.

\* \*\*Clearance:\*\* The badge is programmatically cleared or decremented immediately when the user navigates to the Alerts screen or dismisses tasks.

### 74.4.3 Desktop PWA Support

\* \*\*Window Management:\*\* On desktop OS environments (Windows, macOS, Linux), the app launches in a standalone window, stripping standard browser chrome (URL bar, navigation buttons).

\* \*\*Multi-Window Synchronization:\*\* Fully supports multi-tasking across distinct windows. Since all windows bind to the exact same IndexedDB instance, adding a record in Window A instantly triggers storage events that update the UI in Window B in real-time.

\* \*\*Keyboard Accelerators:\*\* Exposes desktop-specific keyboard shortcuts (e.g., `Ctrl + S` to Save Form, `Ctrl + /` to focus Global Search, `Esc` to close modals).

---

## 74.5 Code Splitting & Performance Budgets

To conform to the strict <2.0-second offline cold-start requirement on 2G connections and low-memory Android devices, the PWA implements aggressive bundle partitioning.

### 74.5.1 Route-Based Code Splitting

\* \*\*`main.js` (Core Bundle):\*\* The critical path bundle, heavily optimized to remain under 500KB (gzipped). It contains the React framework, the IndexedDB connection engine, core forms, and the navigation shell.

\* \*\*`dashboard.js` & `settings.js`:\*\* Segregated chunks that are injected dynamically only when the user navigates to the corresponding tabs.

### 74.5.2 Feature-Based Lazy Loading

\* \*\*Heavy External Libraries:\*\* Massive dependencies are strictly lazy-loaded on-demand to preserve the initial payload size.

\* \*\*PDF Generation (`react-pdf/renderer`):\*\* Injected into memory only when the user explicitly triggers a document export.

\* \*\*AI Diagnostics & Chat:\*\* The Gemini API interaction libraries and the chat interface components (\~80KB) are dynamically fetched only when the user taps the AI Assistant floating icon.

\* \*\*Network Intelligence:\*\* If the browser detects a WiFi connection, the Service Worker silently pre-fetches these heavy chunks in the background; on cellular data, they remain strictly load-on-demand.

---

## 74.6 Web App Manifest Specifications

The application's `manifest.json` acts as the definitive configuration file dictating how the PWA interfaces with the host operating system.

\* \*\*`name`:\*\* `"Dairy Sathi - Your Dairy Companion"`

\* \*\*`short\_name`:\*\* `"Dairy Sathi"`

\* \*\*`start\_url`:\*\* `"/dashboard"` (Ensuring users initialize on the authenticated shell rather than deep links).

\* \*\*`display`:\*\* `"standalone"` (Enforces full-screen app experience, hiding native browser elements).

\* \*\*`orientation`:\*\* `"portrait-primary"` on mobile environments to lock standard data-entry views, falling back to `"any"` for desktop resizing.

\* \*\*`theme\_color`:\*\* Maps to the Primary Brand Color (`#00695C`, Teal 800) to natively tint the Android status bar.

\* \*\*`background\_color`:\*\* `#FFFFFF` (Prevents visual white flashes during initial paint load).

\* \*\*`icons`:\*\* Provides standard and maskable icon arrays (192x192px and 512x512px PNGs) ensuring pixel-perfect adaptive rendering across Android squircle/circular UI shapes.

## Prompt:

# 75. Appilix Deployment Strategy

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard),.

\*\*Component Type:\*\* Infrastructure & Native Deployment Strategy,.

\*\*Architectural Role:\*\* Converts the Dairy Sathi Progressive Web App (PWA) into a native Android application package (.apk) to leverage native hardware capabilities while strictly maintaining the zero-cost operational promise,.

\*\*Dependencies:\*\* PWA Build (Vite/React), Appilix Web-to-Native Converter, Firebase Storage (APK Hosting), Local SMS Gateway,.

---

## 75.1 Tool Selection & Strategy

The deployment architecture bypasses traditional Google Play Store deployment to eliminate the \$25 developer fee and avoid rural update friction,.

\* \*\*Platform Choice:\*\* The project utilizes Appilix.com, a web-to-native converter tool,.

\* \*\*Cost Strategy:\*\* The application utilizes the 30-day free trial features for initial setup, followed by a permanent transition to ongoing Free Plan capabilities,.

\* \*\*Objective:\*\* To deliver a "Real App" experience—featuring a home screen icon, splash screen, and hardware access—to farmers who inherently trust APK files more than browser-based shortcuts, while maintaining a completely zero-cost footprint,.

---

## 75.2 Free Plan Features & Native Capabilities

The Appilix Free Plan natively supports the critical features required for the application's offline-first architecture,.

### 75.2.1 Core Functionality

\* \*\*Real-Time Sync:\*\* Content synchronizes in real-time with the web application source,. Any deployment pushed to Firebase Hosting updates the native app instantly over-the-air (OTA), requiring no manual user downloads,.

\* \*\*Resource Caching:\*\* The wrapper respects the application's Service Worker, enabling full offline resource caching and functionality,.

\* \*\*Branding:\*\* A custom Splash Screen displays the Dairy Sathi logo during initial load times,.

### 75.2.2 Interface & Hardware Components

\* \*\*Native UI Integration:\*\* The wrapper renders a native App Bar (Navigation + Title) and a native Bottom Navigation Bar supporting the 5 core tabs (Dashboard, Animals, Records, Alerts, Settings),. The web-rendered context-aware Floating Action Button (FAB) sits naturally above this native nav bar,.

\* \*\*Hardware Access:\*\* Bridges permissions to access the Camera (for QR code scanning and animal photos), Storage (for backups and file downloads), and Location,.

\* \*\*Extended Web Functionality:\*\* Supports file upload/download, custom CSS/JS injection, and built-in QR code scanning capabilities,.

---

## 75.3 Limitation Management & Workarounds

The transition to the permanent Free Plan removes native Firebase Cloud Messaging (FCM) Push Notifications and Native Biometrics,. The system implements explicit software workarounds to replace these features at zero cost.

### 75.3.1 Push Notification Alternatives

\* \*\*In-App Polling Mechanism:\*\* The application utilizes background interval checks (running every 15 minutes) to poll for new alerts locally, substituting expensive external push services,.

\* \*\*Visual Indicators:\*\* Badge updates are dynamically pushed to the app icon and the in-app notification bell when the polling mechanism detects new alerts,.

### 75.3.2 Critical Alert Fallback

\* \*\*SMS Fallback:\*\* For life-critical events (e.g., "Calving Overdue"), the system triggers an SMS fallback via a connected low-cost SMS gateway,.

\* \*\*Manual Sharing:\*\* Supports manual WhatsApp sharing options triggered from a family member's device,.

---

## 75.4 Build Configuration Parameters

The following exact parameters are configured within the Appilix Dashboard during the build process.

### 75.4.1 Application Identity & Permissions

\* \*\*Target URL:\*\* `https://dairy-sathi.vercel.app`,.

\* \*\*App Name:\*\* "Dairy Sathi",.

\* \*\*Package Name:\*\* `com.dairysathi.app`,.

\* \*\*Permissions Required:\*\*

\* `android.permission.CAMERA`: Essential for receipt scanning (OCR) and animal profile photos,.

\* `android.permission.WRITE\_EXTERNAL\_STORAGE`: Essential for generating PDF reports, photo storage, and executing the local backup system,.

\* `android.permission.ACCESS\_FINE\_LOCATION`: Optional, utilized for geotagging farm locations and transfer tracking,.

\* `android.permission.INTERNET`: Mandatory for data synchronization,.

### 75.4.2 Custom Code Injection

\* \*\*CSS Injection:\*\* A small custom CSS snippet is injected to hide the PWA website's standard footer, as the Appilix Native Bottom Bar replaces its functionality,.

---

## 75.5 Distribution & Update Strategy

To completely bypass Play Store barriers and associated fees, the application utilizes direct APK Distribution,.

### 75.5.1 APK Hosting & Installation

\* \*\*Hosting:\*\* The generated `.apk` file is hosted securely on Firebase Storage and linked via a simplified download landing page (`dairysathi.com/download`),.

\* \*\*Installation Process:\*\* Farmers download the file directly. The landing page includes a pictorial Installation Guide (provided in both Gujarati and English) detailing how to enable "Install from Unknown Sources" (side-loading) on Android devices,.

### 75.5.2 Wrapper Update Mechanism

\* \*\*Version Polling:\*\* The application checks a `meta.json` file on launch to compare `remote\_apk\_version` against `local\_apk\_version`.

\* \*\*In-App Prompt:\*\* If a newer native wrapper is available, an in-app modal prompts the user: \*"New App Version Available. Tap to Download."\*,.

\* \*\*Execution:\*\* Tapping the prompt downloads the new `.apk` and triggers the native Android intent to install it directly over the existing version.

---

## 75.6 Testing & Validation Checklist

Before releasing an Appilix-generated build, the following validation protocols must be executed,.

\* \*\*Offline Functionality Check:\*\* Enable Airplane Mode, launch the application, and execute a data entry workflow (e.g., Add Milk Record). The operation must succeed instantly,.

\* \*\*In-App Alert Verification:\*\* Verify that the polling mechanism successfully detects and badges new alerts upon application foregrounding.

\* \*\*Hardware Operation Verification:\*\* Open the "Add Animal" form and tap the camera icon. It must successfully trigger the Native Camera application, not a standard file picker.

\* \*\*Web OAuth Flow Verification:\*\* Execute Google Sign-In. The process must properly open a system browser window and correctly redirect back into the application via Deep Linking,.

\* \*\*Performance Benchmarking:\*\* The application must sustain a rendering target of 60fps on budget hardware models (e.g., Samsung Galaxy M-series),.

---

## 75.7 Cost & Financial Analysis

The Appilix deployment strategy achieves the strict zero-cost objectives defined in the project architecture,.

| Component | Cost Strategy | Annual Cost |

| :--- | :--- | :--- |

| \*\*App Generator\*\* | Appilix Free Plan | \*\*\$0.00 / year\*\*,. |

| \*\*Play Store Fee\*\* | Skipped (Direct APK Distribution) | \*\*\$0.00 / year\*\*. |

| \*\*Push Notifications\*\* | SMS Fallback (Critical Alerts Only) | \*\*\~₹1,200 / year\*\* (Estimated for 50 farms),. |

| \*\*Total Operational Cost\*\* | | \*\*\~₹1,200 / year\*\*,. |

\* \*\*Per Farm Metric:\*\* The overall deployment and critical notification strategy equates to approximately \*\*₹24 per farm per year\*\* (\~₹2/month), maintaining extreme affordability,.

## Prompt:

76. Performance Requirements & Budgets

Technical Status: Production Ready (V11.4.6 Standard) Component Type: Non-Functional Requirements & System Constraints Architectural Role: Establishes strict performance benchmarks, asset budgets, and hardware constraints to ensure the application functions seamlessly on low-end budget Android devices operating in intermittent 2G/3G rural environments. Dependencies: Lighthouse CI, Service Worker (Workbox), Vite Build Optimizer, IndexedDB (Dexie.js), React Profiler.

76.1 Performance Philosophy & Core Constraints

In rural dairy farming environments, a slow application is functionally equivalent to a broken application. The system enforces strict performance budgets targeted at budget-tier hardware (e.g., Samsung Galaxy M series, Redmi 9A with \~2GB RAM) operating on degraded cellular networks. Because the application utilizes an offline-first architecture, network latency is deliberately removed from the critical path of the User Interface; local data operations must be instantaneous.

76.2 Loading & Startup Benchmarks

The application must meet strict Core Web Vitals to ensure rapid access for farmers in the field.

76.2.1 Core Web Vitals Targets

First Contentful Paint (FCP): < 1.5 seconds. The user must see the "Skeleton Loader" or App Shell almost immediately.

Time to Interactive (TTI): < 3.5 seconds on a Slow 3G network connection. Essential navigation elements must be interactive before background dashboard data finishes resolving.

Largest Contentful Paint (LCP): < 2.5 seconds. The main Dashboard "Herd Count" cards must be fully visible.

Cumulative Layout Shift (CLS): < 0.1. Layout jumping is strictly forbidden; all images and lazy-loaded components must reserve layout space via predefined aspect ratios.

First Input Delay (FID): < 100 milliseconds.

76.2.2 App Launch Speeds

Cold Start (Offline): < 2.0 seconds from app icon tap to interactive state.

Warm Start: < 1.0 second when returning from the background.

Dashboard Initial Render: < 300 milliseconds utilizing cached data from IndexedDB.

Splash Screen Duration: < 1.5 seconds maximum visibility.

76.3 Local Data & Query Performance

Because all CRUD operations execute against local IndexedDB via Dexie.js, the system must enforce strict latency targets for querying, preventing UI blocking.

76.3.1 IndexedDB Response Targets

Single Record Retrieval (Primary Key Lookup): < 50 milliseconds.

List Queries (e.g., 50 records): < 200 milliseconds, utilizing compound indexes for rapid filtering.

Complex Filtered Queries: < 500 milliseconds for operations requiring multiple sort/filter parameters.

Query Cache Hit Retrieval: < 20 milliseconds to instantly render complex financial or dashboard summaries.

76.3.2 Client-Side Search Engine (MiniSearch)

Search Execution: < 50 milliseconds for queries against datasets up to 1,000 records.

Auto-Suggestion Response: < 100 milliseconds response time for type-ahead input.

Results Display Render: < 300 milliseconds total round-trip time from keystroke to DOM paint.

Index Rebuild Time: < 500 milliseconds upon app launch or significant background data sync.

76.4 UI Rendering & Device Constraints

76.4.1 Rendering & Motion

Frame Rate: The application must maintain a strict 60 frames per second (fps) during list scrolling. This is achieved via react-window virtualization, rendering only the 10-15 visible DOM nodes at any time.

Jank Reduction: Dropped frames must constitute < 1% of total frames during animations, modal opens, and menu toggles.

Page Transitions: Navigation between distinct routes must execute in < 500 milliseconds.

Modal Operations: Opening or closing bottom sheets/dialogs must take < 100 milliseconds.

76.4.2 Memory (RAM) & Hardware Usage

Baseline RAM Usage: < 100 MB. The application must operate comfortably in the background without being aggressively killed by Android OS while the user accesses WhatsApp or the Camera.

Peak RAM Usage: < 200 MB. This limit applies even during heavy operations like parsing 500+ records, generating client-side PDF reports, or performing local image compression.

Battery Impact: < 5% per hour of active use. Background synchronization must gracefully pause if the device detects a low battery state to preserve the user's hardware.

76.5 Network & Synchronization Latency

While UI interactions do not wait for the network, the background synchronization processes have defined SLA limits.

Connection Status Check: < 1.0 second.

Single Record Cloud Sync: < 2.0 seconds to update Firestore after local commit.

Bulk Operations (10+ records): < 5.0 seconds to complete batch writes.

Sync Queue Processing Start: < 500 milliseconds after network connection is re-established.

Form Submission to Local DB: < 100 milliseconds.

Input Validation Feedback: < 50 milliseconds (debounced) using Zod schema evaluation.

Save Confirmation Toast Appearance: < 200 milliseconds.

76.6 AI & Compute Performance

76.6.1 Cloud AI Latency

AI Chat Response: < 2.0 seconds total turnaround time, encompassing token pre-processing, payload transmission, Gemini API cloud latency, and rendering.

Voice Recognition Processing: < 2.0 seconds utilizing Web Speech API or Cloud Speech fallbacks.

OCR Receipt Analysis: < 5.0 seconds on a stable WiFi/4G connection.

76.6.2 Deterministic Client-Side Computation

Context Pre-Processing: Aggregating data payloads before sending to AI must complete in < 500 milliseconds to avoid freezing the main thread.

Mathematical Operations: Milk production totals, health scores, and financial summary aggregations must execute deterministically via JavaScript in < 50-100 milliseconds.

76.7 Asset & Bundle Optimization Budgets

To ensure rapid downloads and caching in 2G environments, code and media assets adhere to severe file-size limits.

76.7.1 JavaScript & CSS Budgets

Main JS Bundle: < 500 KB (gzipped). This encompasses the core application shell, React framework, local routing, and Dexie IndexedDB engine.

Total CSS Bundle: < 50 KB (gzipped) leveraging Tailwind CSS utility classes.

Critical Path Payload: < 100 KB. The absolute minimum required to paint the Dashboard Skeleton or Auth screen.

Lazy-Loaded Chunks: Specialized routes and libraries (e.g., Recharts, react-pdf/renderer, AI interfaces) must be code-split into discrete chunks of < 150 KB each, requested strictly on-demand.

76.7.2 Image Optimization Pipeline

Compression Target: 95% reduction from raw camera capture. A 5MB source file must compress client-side to \~200 KB (WebP/JPEG at 70-80% quality) prior to Firebase Storage upload.

Image Lazy Loading: < 200 milliseconds to render.

Thumbnails: Restrained to a maximum resolution of 200x200px for optimal list view rendering.

Receipts/Documents: < 500 KB maximum, heavily compressed (e.g., converted to high-contrast grayscale) to save network overhead.

76.8 Monitoring & Thresholds (System Watchdogs)

The application implements automated client-side telemetry to protect performance over the lifetime of the application. If thresholds are breached, the system records errors to the audit\_logs or displays warnings.

76.8.1 Automated Performance Alerts

Slow Query Watchdog: Any local IndexedDB query taking > 500 milliseconds is immediately flagged and recorded to the audit log.

Cloud Sync Timeout: Sync duration exceeding > 3.0 seconds.

Sync Queue Overflow: If the pending sync\_queue expands beyond > 100 items, a system notification alerts the user ("Sync is slow, please check internet connection").

Local Storage Warning: If browser storage estimation detects total usage > 800 MB, a proactive storage warning is displayed to the user.

Cache Overflow: If the Query Cache size exceeds > 100 MB, an LRU (Least Recently Used) eviction protocol is forcibly triggered.

Index Rebuild Lag: MiniSearch rebuilding requiring > 500 milliseconds.

76.8.2 Schema Migration Performance

During app updates requiring database schema transitions (e.g., v3.1.0 to v3.2.0):

Batch Processing Speed: < 500 milliseconds per chunk of records.

Total Migration Time: The entire migration of 5,000 records must complete in < 2.0 minutes to prevent app lockups.

Success Rate Target: > 99% success rate without triggering rollback protocols.

## Prompt:

# 77. Business Rules & Validation (Categories A-F)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Integrity & Business Logic Engine

\*\*Architectural Role:\*\* The foundational "Validation Matrix" enforcing "Biology First" rules. It acts as the definitive gatekeeper for all CRUD operations, ensuring that the farm database accurately mirrors the physical and chronological reality of the herd without unnecessarily blocking field workflows.

\*\*Dependencies:\*\* Animal Master System, Breeding Module, Health/Treatment Register, Milk Recording System.

---

## 77.1 Validation Architecture & Strategy (The 4-Layer Defense)

To maintain rigorous data integrity in an offline-first distributed environment, the application employs a "Defense in Depth" strategy. This ensures that invalid data is intercepted as early as possible, while providing fallback mechanisms if validations are bypassed via background synchronization.

### 77.1.1 Layer 1: Client-Side Immediate (UI Level)

\* \*\*Trigger:\*\* Immediate feedback on user interaction events (onBlur, onChange, onSubmit).

\* \*\*Scope:\*\* Form field-level validation, data type checking (numbers, dates, text formats), required fields, and range validation (min/max values).

\* \*\*UX Pattern:\*\* Real-time inline feedback (red text below the field) debounced for performance. The submit button is disabled until Layer 1 checks pass.

### 77.1.2 Layer 2: Pre-Save Cross-Record (Business Logic)

\* \*\*Trigger:\*\* Immediately upon form submission, before committing any writes to IndexedDB.

\* \*\*Scope:\*\* Contextual business rules and logic checks against historical data (e.g., "Is this animal already pregnant?").

\* \*\*Time Basis:\*\* All date comparisons strictly utilize the `server\_normalized\_at` timestamp rather than the device's local clock to ensure chronological integrity and prevent clock manipulation errors.

\* \*\*Handling:\*\* Manages rule violations according to the 6 Category Matrix (A-F), issuing warnings, prompts, overrides, or hard blocks.

### 77.1.3 Layer 3: Post-Save Integrity Checks

\* \*\*Trigger:\*\* Immediately after local database commit.

\* \*\*Scope:\*\* Verifies that data relationships are maintained and executes cascading updates to dependent records (e.g., updating client-side animal summaries via batch writes or auto-updating production stages).

### 77.1.4 Layer 4: Background Nightly Audits

\* \*\*Trigger:\*\* Silent background script executed at 2:00 AM local time.

\* \*\*Scope:\*\* Scans all farm data tables for inconsistencies accumulated during offline states or sync conflicts. It logs, notifies, and flags complex logic errors (e.g., orphaned records or status mismatches) and provides one-tap auto-fix suggestions to the user.

---

## 77.2 Technical Implementation Stack

The validation engine utilizes a "Best-in-Class" technology stack optimized for offline-first React applications:

\* \*\*Schema Validation (Zod):\*\* The industry standard for strict TypeScript schema definition. Defines the structural boundaries (e.g., `z.number().min(0)` to prevent negative milk values).

\* \*\*Form State Management (React Hook Form):\*\* Handles UI-side validation rendering seamlessly alongside Zod without performance lag.

\* \*\*Date Logic Processing (date-fns):\*\* Manages the complex chronological math required for breeding cycles, gestation predictions (280/310 days), and dry period calculations.

\* \*\*State Machine Logic (XState):\*\* Enforces rigid status transition pipelines (e.g., Heifer \$\\to\$ Pregnant \$\\to\$ Lactating \$\\to\$ Dry) to actively prevent illegal biological state combinations.

---

## 77.3 The 6-Category Business Rule Matrix (A-F)

To balance biological constraints against the practical reality of rural farming, the validation engine classifies every rule violation into one of six protocols.

### 77.3.1 Category A: Biological Impossibilities (HARD BLOCK)

Rules based on immutable biological facts. These cannot be overridden under any circumstances.

\* \*\*Gender-Based Rules:\*\* Male animals cannot have heat, pregnancy, calving, or milk production records. The system triggers an immediate hard block with a clear error: \*"Male animals cannot be milked. Please select a female animal."\*.

\* \*\*Species-Based Rules:\*\* Breed selections are strictly filtered by species (e.g., "Murrah" is incompatible if the species is "Cow"). Gestation periods differ strictly (Cow: 280 days vs. Buffalo: 310 days).

\* \*\*Age-Based Rules:\*\* Animals must be at least 15 months old to have a breeding record, and at least 24 months old to have a milk record.

\* \*\*Status-Based Rules:\*\* Deceased animals cannot have new activity records. The system blocks inputs explaining: \*"Cannot add records for deceased animals."\*.

### 77.3.2 Category B: Date Logic Errors (WARNING + OVERRIDE)

Rules ensuring the sequence of events follows a logical timeline.

\* \*\*Temporal Sequence Violations:\*\* An event date cannot precede the animal's Date of Birth; calving dates cannot precede the associated AI date.

\* \*\*Future Dates:\*\* Historical records cannot be logged in the future (except specific expected outcome dates like `expected\_calving\_date`).

\* \*\*Override Mechanism:\*\* The system surfaces a Warning Dialog ("Date Conflict Detected") detailing the specific mismatch. The user is required to fill a Mandatory Reason Field (max 200 characters) to proceed with saving. The record is then marked with a `has\_date\_override` flag.

### 77.3.3 Category C: Status Conflicts (AUTO-CORRECT + WARNING + OVERRIDE)

Handles records that contradict the animal's current lifecycle state.

\* \*\*Conflict Detection:\*\* E.g., attempting to record milk for an animal marked "Dry", or logging a "Heat" record for an animal currently marked "Pregnant".

\* \*\*Two-Step Resolution Workflow:\*\*

1. \*\*Smart Auto-Correct Prompt:\*\* The system dialog states: \*"Status Mismatch: Animal is marked 'Dry'. Change status to 'Milking' and save?"\*.

2. \*\*Override (Keep Current):\*\* If the user chooses not to auto-correct, they must provide a text explanation. The record saves with a `status\_override` flag for review.

### 77.3.4 Category D: Missing Prerequisites (WARNING + SMART PROMPT)

Handles hierarchical events where a dependent record is logged but the preceding foundation is absent.

\* \*\*Prerequisite Chains:\*\* A Pregnancy Diagnosis (PD) Test requires a preceding AI record. A Lactation record requires a preceding Calving.

\* \*\*Resolution Workflow:\*\*

1. \*\*Smart Prompt:\*\* The dialog alerts the user to the missing foundation.

2. \*\*Placeholder Creation:\*\* Offers an actionable button to instantly "Create Placeholder Record" (e.g., an estimated historical AI date).

3. \*\*Skip & Continue:\*\* If bypassed, the record saves with an `orphaned` flag and user-provided reason, acknowledging the missing linkage.

### 77.3.5 Category E: Duplicate Prevention (HARD BLOCK + SMART CHECK)

Designed to prevent accidental double-entry without overly restricting field operations.

\* \*\*Exact Match (Hard Block):\*\* Triggered if a user submits identical parameters (Same `animal\_id` + `record\_type` + `date` + `identifier`). The save is aborted entirely, offering options to \*\[View Existing Record\]\* or \*\[Edit Existing\]\*.

\* \*\*Fuzzy Match (Soft Warning):\*\* Triggers a "Near-Duplicate Warning" for suspicious patterns, such as administering the same vaccine type within 7 days, deworming within 3 days, or adding a financial transaction with the exact same category and amount on the same date.

### 77.3.6 Category F: Retroactive Changes (CASCADE + MANUAL FIX)

The "Butterfly Effect" protocol. Invoked when editing a past record breaks subsequent dependent logic.

\* \*\*Impact Analysis:\*\* The system scans for dependent records and surfaces a pre-edit dialog ("Edit Will Affect X Dependent Records").

\* \*\*Auto-Fix (Safe Cascades):\*\* Safe chronological cascades (e.g., updating a mother's calving date automatically shifts the calf's `date\_of\_birth` and recalibrates the mother's lactation counter) execute automatically.

\* \*\*Manual Fix Flagging:\*\* For unsafe cascades, the system flags the conflict for manual review by the farmer.

\* \*\*Critical Field Locking:\*\* Immutable fields like `species` or `tag\_number` are locked to prevent irreversible corruption of gestation math and historical lineages.

---

## 77.4 Exceptional Integrity Handling

### 77.4.1 Purchased Animal Grace Period

To eliminate onboarding friction, newly acquired adult livestock benefit from a 7-day lenient validation window. If `purchase\_mode` is true and within 7 days, prerequisite checks are relaxed, allowing farmers to backfill estimated historical placeholder records without hitting Category D hard blocks.

### 77.4.2 Grandfathered Records System

Legacy records created before newer schema enforcements receive an `is\_grandfathered: true` flag. These historical entries are exempt from blocking new daily operations, though strict validation rules will still engage if the user opens the legacy record to edit it.

---

## 77.5 Validation Error Messaging Standards

Because the application targets a demographic with varying digital literacy, technical database jargon is strictly banned.

### 77.5.1 Message Structure

Every validation error must contain three human-readable elements:

1. \*\*What's wrong:\*\* Issue description.

2. \*\*Why it's a problem:\*\* Context linking to the biological or business rule.

3. \*\*How to fix:\*\* Actionable buttons or steps.

### 77.5.2 Tone and Language

\* \*\*Conversational UX:\*\* Messages utilize a natural, conversational tone. \*Good example:\* "Vaccination date (Jan 5 2024) cannot be before animal's birth date (Mar 15 2024). Please choose a date after March 15." \*Bad example:\* "Invalid date constraint violation error code 403".

\* \*\*Localization Strictness:\*\* Messages are rendered entirely natively in Gujarati, Hindi, or English. "Hinglish" or mixed-language coding inside an error prompt is prohibited.

## Prompt:

# 78. Purchased Animal Handling (Grace Period)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Business Logic, Data Integrity & Onboarding Workflow

\*\*Architectural Role:\*\* Reconciles the acquisition of mature livestock possessing unrecorded biological histories with the application's strict chronological validation engine, ensuring rapid onboarding without compromising long-term data integrity.

\*\*Dependencies:\*\* Animal Master System, Breeding Module, Financial Transaction System, Alert Engine, Background Integrity Audits.

---

## 78.1 System Overview & Philosophy

The "Purchased Animal Handling" module is engineered to resolve the "History Gap". When a dairy farmer purchases an adult animal from a market, they frequently inherit incomplete biological data, relying on verbal estimations from the seller regarding pregnancy status or previous lactations. Standard application validation rules (specifically Category D: Missing Prerequisites) would typically block a user from creating a calving record if no prior insemination record exists.

To eliminate this onboarding friction, the system utilizes a specialized 7-day "Setup Grace Period" workflow that temporarily relaxes validation constraints, coupled with "Fast-Track" data entry flows to establish the animal's baseline state rapidly.

---

## 78.2 Setup Grace Period Strategy

The Grace Period functions as a controlled, temporary suspension of strict data validation, providing farmers a window to backfill historical records.

### 78.2.1 Activation and Duration

\* \*\*Trigger:\*\* The lenient validation mode activates immediately when the `how\_acquired` field in the Animal Master form is explicitly set to `"Purchased"`.

\* \*\*Duration:\*\* The Grace Period remains active for exactly 7 days (168 hours) calculated from the animal's `date\_of\_entry`.

\* \*\*Lenient Validation Rules:\*\* During this window, the system suspends strict prerequisite checks, permits the creation of orphaned records, and allows the entry of estimated historical dates.

### 78.2.2 Expiry and Notifications

\* \*\*Proactive Warning:\*\* To ensure the user completes the historical backfilling, the system dispatches a notification on Day 5 stating: \*"Setup period ending in 2 days - complete animal history"\*.

\* \*\*Automatic Transition:\*\* At the conclusion of the 7-day window (168 hours post-entry), the system automatically enforces normal, strict validation rules for all subsequent data entries.

---

## 78.3 Fast-Track Entry Flows

To instantiate the animal's current biological reality immediately upon onboarding, the acquisition workflow presents specialized checkboxes to initiate "Fast-Track" data generation.

### 78.3.1 Flow A: Purchased Pregnant Animal

\* \*\*Trigger:\*\* User selects the `"Already Pregnant"` checkbox.

\* \*\*Automation:\*\* The system auto-creates a "Placeholder AI Record" based on an estimated date derived from the farmer's approximate pregnancy month input.

\* \*\*State Resolution:\*\* An External Pregnancy record is simultaneously created, instantly updating the animal's production stage to `"Pregnant"` and correctly initializing the calving alert timeline.

### 78.3.2 Flow B: Purchased with Calf (Cow + Calf)

\* \*\*Trigger:\*\* User selects the `"Recently Calved"` checkbox.

\* \*\*Automation:\*\* The system generates a backfilled calving record to satisfy database prerequisite constraints.

\* \*\*Linkage:\*\* The system prompts for calf details (gender, name) and automatically spawns a new Calf Profile, linking the `mother\_id` directly to the purchased cow. The mother's status immediately updates to `"Milking"`.

### 78.3.3 Flow C: Purchased Dry/Lactating Animal

\* \*\*Trigger:\*\* Expanding the "Previous Lactation History" section.

\* \*\*Data Capture:\*\* The system captures the "Number of Previous Calvings" to apply a Manual Lactation Override (e.g., initiating the animal at Lactation 3).

\* \*\*Age Estimation:\*\* The system utilizes the lactation count to power "Lactation-Based Age Estimation" (e.g., Lactation 3 \$\\approx\$ 4+ years old) ensuring biological plausibility if the exact Date of Birth is unknown.

\* \*\*Historical Anchoring:\*\* Captures the "Last Calving Date" at the previous farm to correctly initialize days-in-milk (DIM) metrics.

### 78.3.4 Flow D: Purchased Orphaned Calf

\* \*\*Trigger:\*\* Registering a calf with `how\_acquired` set to `"Purchased"`.

\* \*\*Resolution:\*\* The system allows a null `mother\_id` without validation failure. The lineage UI renders the parentage as \*"Unknown (Purchased)"\* and suppresses required breeding history prerequisites for the missing dam.

---

## 78.4 Financial Integration & Automation

The physical acquisition of livestock is a capital expenditure, which the system tightly couples to the Financial Transaction System.

\* \*\*Auto-Expense Creation:\*\* If the user enters a value in the optional `Purchase Price` field during registration, the system atomically generates an Expense Transaction linked to the new `animal\_id`.

\* \*\*Categorization:\*\* This automated transaction is strictly categorized under \*Animal Acquisition > \[Species\] Purchase\* (e.g., "Cow Purchase").

\* \*\*Financial Integrity:\*\* If the user subsequently alters the `how\_acquired` status to "Born on Farm," the application will actively prompt the user to manually remove the associated purchase expense record to prevent skewed ROI metrics.

---

## 78.5 Post-Grace Period: The Grandfathered Records System

To prevent incomplete historical data from blocking a farmer's daily operations once the Grace Period expires, the application utilizes a Grandfathering Protocol.

### 78.5.1 Record Assessment Logic

\* \*\*Scan & Flag:\*\* Immediately following the expiration of the 7-day grace period, the system scans the purchased animal's records.

\* \*\*State Application:\*\* Any placeholder or incomplete records (such as an AI record missing bull details) are permanently flagged with `is\_grandfathered: true` and a `grace\_period\_expired: \[date\]` timestamp.

\* \*\*UI Status:\*\* A "Needs Review" badge appears on the animal profile to encourage eventual data completion.

### 78.5.2 Non-Blocking Operational Rules

\* \*\*Continuity:\*\* Grandfathered status ensures that incomplete legacy data does not paralyze ongoing application functionality. A farmer can record a new calving event today, even if the corresponding pregnancy record from the previous owner is flagged as grandfathered.

\* \*\*Editing Restrictions:\*\* If a user attempts to edit a grandfathered placeholder record, the leniency is revoked. Strict validation is enforced, requiring the user to fulfill all mandatory fields (or delete the inaccurate record) to save the edit.

\* \*\*Audit Exceptions:\*\* Grandfathered records are intentionally excluded from "Missing Prerequisite" flags within the nightly data integrity audits to prevent recurring false-positive warnings.

---

## 78.6 Visual Indicators and Badging

To provide immediate transparency regarding data provenance, records generated via the Purchased Animal workflows receive explicit visual badging across the UI.

1. \*\*Shopping Cart Badge:\*\* Displayed prominently on the animal profile header to indicate the animal was `"Purchased"`.

2. \*\*Blue Diamond ("External/Estimated"):\*\* Applied to placeholder records (e.g., estimated AI dates) created during fast-track flows.

3. \*\*Rewind Icon ("Backfilled"):\*\* Overlaid on retrospective data logged during the setup grace period, informing veterinarians or subsequent users that the specific event dates may be approximate.

4. \*\*Grace Period Badge:\*\* A yellow "Setup Grace Period: X days remaining" banner displays within the Basic Information card of the Animal Profile.

---

## 78.7 Context-Aware Messaging & Exceptions

The application modifies its standard operational alerts to accommodate purchased livestock thoughtfully, preventing "alert fatigue" or unfair punitive messaging.

\* \*\*Dehorning Logic Exceptions:\*\* For cow calves purchased at an age older than 60 days (past the optimal 6-12 week dehorning window), standard urgent red alerts and "missed window" warnings are suppressed.

\* \*\*Supportive Messaging:\*\* Instead of confronting the user with severe warnings for inherited mismanagement, the UI adopts supportive messaging (e.g., \*"You're addressing this responsibly"\*).

\* \*\*Adult Animal Suppression:\*\* Adult purchased animals are strictly excluded from generating retroactive dehorning alerts.

## Prompt:

# 79. Grandfathered Records System

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Integrity, Legacy Support, & Decision Logic Module

\*\*Architectural Role:\*\* Reconciles the presence of incomplete, legacy, or estimated historical data with the strict chronological validation engine, ensuring continuous farm operations without workflow blockages.

\*\*Dependencies:\*\* Animal Master System, Validation Engine (Categories A-F), Data Health Dashboard, Reporting & Analytics Module.

---

## 79.1 System Overview & Architectural Philosophy

The Grandfathered Records System is a critical data integrity feature engineered to solve the "History Gap" and "Dirty Data" problems inherent in agricultural digitization. When farmers purchase adult livestock, they frequently inherit incomplete biological histories, or during major system migrations, legacy data may fail newly implemented strict schema validations.

### 79.1.1 Core Philosophy (Tolerance vs. Compliance)

The architecture operates on a principle of "Tolerance vs. Compliance". It ensures that incomplete historical records act as immutable "anchors" for an animal's history, rather than strict prerequisites that paralyze ongoing software usage. Strict validation logic (e.g., "AI requires a prior Heat Record") applies exclusively to new records created after the implementation date or outside of the onboarding grace period, while grandfathered records are exempt from dependency checks during standard read operations.

---

## 79.2 Trigger Mechanisms & State Transition

Records are transitioned into the "Grandfathered" state through automated system triggers rather than manual user assignment.

### 79.2.1 Post-Grace Period Assessment

\* \*\*Trigger:\*\* Expiration of the 7-day "Setup Grace Period" for purchased animals.

\* \*\*Action:\*\* On Day 8, the application's Background Integrity Audit scans the records of the newly acquired animal.

\* \*\*Flagging:\*\* The system identifies incomplete or placeholder records (e.g., an AI record missing sire details or an external pregnancy with estimated dates) and permanently applies the `is\_grandfathered: true` flag. The system also appends a `grace\_period\_expired: \[date\]` timestamp.

### 79.2.2 System Migration Assessment

\* \*\*Trigger:\*\* Upgrades to the application schema (e.g., migrating from V3 to V11).

\* \*\*Action:\*\* Older legacy records that fail the new, stricter schema validation criteria are automatically flagged as grandfathered to prevent app-breaking errors during runtime.

---

## 79.3 Data Model Extensions

To securely track and manage these non-compliant records without altering the core schema logic, every transactional table (e.g., `breeding\_events`, `health\_records`, `milk\_records`) is extended with specific metadata fields.

| Field Name | Data Type | Description |

| :--- | :--- | :--- |

| `is\_grandfathered` | Boolean | Set to `true` if the record fails current strict validation or was created as a placeholder during the grace period. |

| `grace\_period\_expired` | Date | Timestamp indicating when the setup leniency window concluded. |

| `missing\_fields` | Array | A programmatic list of specific validation issues or missing data (e.g., `\['semen\_straw\_id', 'heat\_date'\]`). |

| `user\_verified\_complete` | Boolean | Set to `true` if the user manually overrides the warning and acknowledges the partial data as the best available truth. |

---

## 79.4 Operational Business Rules

The system implements distinct Read and Write policies to balance operational continuity with data integrity.

### 79.4.1 The "Non-Blocking" Read Policy (Operations Continuity)

Grandfathered data is structurally isolated so that it never blocks the recording of new daily activities.

\* \*\*Execution:\*\* A farmer can add new Heat, AI, Vaccination, or Milk records immediately and successfully.

\* \*\*Dependency Override:\*\* If an integrity check requires a prerequisite (e.g., a new Calving record requires a preceding Pregnancy), and the existing Pregnancy record is grandfathered (missing an AI date), the system explicitly \*\*ALLOWS\*\* the Calving record to be saved. Daily farming operations are never paralyzed by historical data gaps.

### 79.4.2 The "Strict" Write Policy (Editing Restrictions)

While read operations are lenient, modifying a grandfathered record immediately revokes its exempt status.

\* \*\*Trigger:\*\* The user opens a placeholder or grandfathered record to edit a value.

\* \*\*Validation Engagement:\*\* The system runs the \*current\*, strict validation rules against the data.

\* \*\*UI Enforcement:\*\* The "Save" button remains disabled until the user satisfies all missing criteria. The system displays a warning: \*"This record is incomplete. Please add \[missing fields\] or delete if inaccurate."\*.

---

## 79.5 User Interface & Visual Indicators

The UI provides persistent, non-intrusive transparency regarding data provenance, distinguishing between "Farm-Verified" and legacy data.

### 79.5.1 Profile & Record Badging

\* \*\*Animal Profile Header:\*\* Displays a persistent yellow warning banner: \*"⚠️ \[X\] historical records are incomplete"\* or \*"⚠️ \[X\] historical records need review"\* alongside a button to `\[Review Historical Data\]`.

\* \*\*Timeline Cards:\*\* Individual record cards in the activity timeline surface a prominent `"📦 Grandfathered Record (Needs Review)"` badge, explicitly listing missing details (e.g., \*"Bull information: Not recorded"\*).

\* \*\*Iconography:\*\* Placeholders and estimated records display a Blue Diamond 🔹 ("External/Estimated") or a Rewind Icon ⏪ ("Backfilled") to notify veterinarians or auditors of the data's approximate nature.

### 79.5.2 Notification Suppression

To prevent alert fatigue, grandfathered records do not trigger the recurring weekly notifications that standard "Incomplete Records" (from Quick Entry mode) generate. This prevents users from being continuously nagged about years-old, unfixable data.

---

## 79.6 Resolution Workflows

Farmers are provided with four distinct, unforced pathways to manage grandfathered records via the Data Health Wizard (accessible under `Settings > Data Health > Grandfathered Records`).

1. \*\*Option 1: Complete Later (Non-Blocking):\*\* The farmer can indefinitely ignore the incomplete records; the profile maintains the persistent badge, and reports append a note stating \*"Some historical data incomplete"\*.

2. \*\*Option 2: Review & Complete:\*\* The user taps `\[Review Historical Data\]`, opening a modal listing all grandfathered records. Completing missing fields updates the record and removes it from the queue, decrementing the warning badge count.

3. \*\*Option 3: Acknowledge as Accurate:\*\* For records that are genuinely missing data but remain the best available truth, the user taps `\[Mark as Accurate\]`. The system prompts: \*"This record is correct as-is"\*, removes the `is\_grandfathered` flag, and sets `user\_verified\_complete: true`.

4. \*\*Option 4: Delete Placeholder:\*\* If the historical record is entirely useless or inaccurate, the user selects `\[Delete Record\]`. The system issues a dependency warning (\*"This will remove the record. Linked data may be affected"\*) and executes a recursive soft delete with 30-day retention.

---

## 79.7 Impact on Analytics and Reporting

To maintain statistical accuracy without losing financial accountability, grandfathered data is intelligently routed within the reporting engine.

\* \*\*Breeding Efficiency Reports:\*\* Grandfathered placeholder records are strictly \*\*excluded\*\* from metrics such as "Conception Rate" or "Services per Conception". Including "Unknown" bulls or estimated timelines would artificially skew farm performance data. Reports include a disclaimer: \*"Calculation based on verified records only"\*.

\* \*\*Financial Reports (P&L):\*\* Financial totals \*\*include\*\* all transactions, regardless of the record's grandfathered status. Money spent or earned remains financially valid regardless of biological data quality.

\* \*\*Health History:\*\* Records are \*\*included\*\* in the medical file, as knowing an animal previously suffered from an illness is clinically vital, even if associated treatment costs are absent.

## Prompt:

# 80. Optional Fields Strategy (Quick vs. Detailed Entry)

\*\*Technical Status:\*\* Production Ready (V11.4.6 Standard)

\*\*Component Type:\*\* Core Data Entry UX Strategy & Form Architecture

\*\*Architectural Role:\*\* Reduces data entry friction by balancing operational speed in the field with comprehensive data richness for analytics.

\*\*Dependencies:\*\* User Preferences Schema, Form Engine (React Hook Form), Validation Layer (Zod), Incomplete Records Tracking, Smart Defaults Engine.

---

## 80.1 Core Philosophy & Rationale

The Optional Fields Strategy resolves the inherent conflict between the need for high-quality, comprehensive analytical data and the chaotic reality of farm workflows. It is governed by the principle: \*\*"Capture critical data now, encourage complete data later"\*\* via Progressive Disclosure.

### 80.1.1 Operational Rationale

\* \*\*Field Conditions:\*\* Data entry frequently occurs outdoors in direct sunlight, amidst noise, or with dirty/gloved hands.

\* \*\*Time Constraints:\*\* Long forms induce "decision fatigue," leading to task abandonment. The architecture mandates that the "Time to Save" for routine tasks must be under \*\*10 seconds\*\*.

\* \*\*Asynchronous Completion:\*\* Non-critical metadata (e.g., medicine costs, batch numbers) can be deferred to evening "Account Keeping" sessions without blocking the immediate biological record.

---

## 80.2 The Dual-Mode Entry Architecture

All major data entry forms are architected with a "Dual-Mode" system, allowing users to dynamically switch between minimum viable data entry and comprehensive record-keeping.

### 80.2.1 Toggle Control Interface

\* \*\*Location:\*\* Fixed prominently at the top of the form, immediately below the header.

\* \*\*UI Component:\*\* A segmented control or tab switcher.

\* \*\*Visual Options:\*\*

\* \*\*🚀 Quick Entry:\*\* (Left option, Default). Emphasizes speed.

\* \*\*📋 Detailed Entry:\*\* (Right option). Emphasizes richness and completeness.

\* \*\*Behavior:\*\* Toggling triggers an immediate visibility change of form fields (`display: none/block`) without requiring a page reload.

### 80.2.2 Quick vs. Detailed Mode Comparison

| Feature | 🚀 Quick Entry Mode | 📋 Detailed Entry Mode |

| :--- | :--- | :--- |

| \*\*Focus\*\* | Speed & Volume (Minimum Viable Data) | Accuracy & Completeness |

| \*\*Visible Fields\*\* | Strictly mandatory fields only (max 3-5 fields) | All fields (Required + Optional metadata) |

| \*\*Validation\*\* | Client-side validation applies \*only\* to visible fields. | Strict (Cross-field logic runs on all fields). |

| \*\*Target User\*\* | Farmers in the field; hurried entry. | Power users; evening record-keeping. |

| \*\*Defaults Used\*\* | Relies heavily on background "Smart Defaults". | Allows manual input/override of all defaults. |

---

## 80.3 Persistence & User Configuration

To streamline workflows across devices, the system persists the user's entry mode preference.

\* \*\*Global Configuration:\*\* Managed under \*\*Settings > Forms > Default Entry Mode\*\*.

\* \*\*Available Options:\*\*

1. Quick Entry (Default)

2. Detailed Entry

3. Ask Each Time.

\* \*\*Storage:\*\* The chosen setting is saved in the local `user\_preferences` table under the `form\_entry\_mode` field.

\* \*\*Cloud Sync:\*\* This preference synchronizes via Firebase, ensuring consistency between a user's phone (field usage) and tablet (desktop usage).

---

## 80.4 Form-Specific Implementations (The 9 Major Forms)

The toggle functionality is standardized across the following specific modules to ensure consistency:

### 80.4.1 Animal Master System

\* \*\*Quick Mode:\*\* Name/Tag, Species, Gender, Age Group.

\* \*\*Detailed Mode:\*\* Reveals Breed, Parentage (Sire/Dam), Date of Entry, Purchase Price, Physical Traits, Insurance details.

### 80.4.2 Breeding & Reproduction Forms

\* \*\*Heat Register:\*\*

\* \*Quick:\* Animal, Date, Intensity.

\* \*Detailed:\* Adds Time, Symptoms Observed, Behavioral Notes.

\* \*\*AI Record:\*\*

\* \*Quick:\* Animal, Date, Bull ID.

\* \*Detailed:\* Adds Technician Name, Semen Company, Batch Number, Cost.

\* \*\*Calving Record:\*\*

\* \*Quick:\* Dam ID, Date, Sex.

\* \*Detailed:\* Birth Weight, Calf Tag ID, Colostrum Status, Placenta Status.

### 80.4.3 Health & Veterinary Forms

\* \*\*Vaccination:\*\*

\* \*Quick:\* Animal, Date, Vaccine Type.

\* \*Detailed:\* Adds Dose Volume, Cost, Batch Number, Veterinarian.

\* \*\*Deworming:\*\*

\* \*Quick:\* Animal, Date, Administration Method/Medicine.

\* \*Detailed:\* Adds Dose, Batch, Cost, Expiry Date, Target Parasites.

\* \*\*Dehorning:\*\*

\* \*Quick:\* Animal, Date, Method.

\* \*Detailed:\* Adds Pain Management, Complications, Cost, Photos.

\* \*\*Health/Treatment:\*\*

\* \*Quick:\* Animal, Condition/Illness, Severity.

\* \*Detailed:\* Adds Onset Date, Treatment Duration, Symptoms, Medication Given, Follow-up Date, Cost, Temp.

### 80.4.4 Production & Financial Forms

\* \*\*Milk Recording:\*\*

\* \*Quick:\* Period Dates, Milk Sold (Liters).

\* \*Detailed:\* Adds Calf Consumption, Home Consumption, Waste/Spoilage tracking, Fat %, SNF, Price per Liter.

\* \*\*Financial Transaction:\*\*

\* \*Quick:\* Transaction Type, Amount, Category, Date.

\* \*Detailed:\* Adds Payment Method, Payment Status, Vendor Name, Receipt Photo, Description, Linked Animal.

---

## 80.5 Smart Defaults & Auto-Calculations (The Safety Net)

When records are saved via Quick Entry Mode, the system must populate the hidden optional fields to satisfy database `NOT NULL` constraints and maintain referential integrity without user input.

### 80.5.1 Temporal and Financial Defaults

\* \*\*Dates:\*\* Skipped dates (e.g., Onset Date in Health) default to the "Current Recording Date" (Today).

\* \*\*Financials:\*\* Skipped cost fields default to `₹0` (or "Pending" status). If a milk price is skipped, it defaults to the last recorded price.

\* \*\*Payment Status:\*\* Assumes "Completed" by default to simplify standard cash flows.

### 80.5.2 Age Group to DOB Estimation (Biological Defaults)

If a user uses Quick Mode for adding an animal and provides an "Age Group" instead of an exact Date of Birth (DOB), the system back-calculates an estimated DOB:

\* \*\*Calf (0-6m):\*\* Estimates birth date 3 months ago.

\* \*\*Weaner (7-12m):\*\* Estimates birth date 9 months ago.

\* \*\*Heifer (13-24m):\*\* Estimates birth date 18 months ago.

\* \*\*Adult (25+m):\*\* Estimates birth date 36 months ago.

\* \*\*Visual Display:\*\* The UI renders these backfilled dates with a tilde to indicate estimation (e.g., "Age: \~3 years (estimated)").

\* \*\*Acquisition Status:\*\* Auto-defaults `how\_acquired` to "Born on Farm" or "Unknown".

---

## 80.6 Visual Labeling & Feedback Strategy ("No-Guilt" UX)

The user interface explicitly removes punitive messaging for missing data to foster continuous engagement.

### 80.6.1 Explicit Labeling Standards

\* \*\*Optional Fields:\*\* Explicitly marked with gray text reading "(Optional)".

\* \*\*Helpful Context:\*\* Key optional fields (e.g., Cost) use a lightbulb icon: "💡 Optional - add later for insights" to educate the user on the value of the field without mandating it.

\* \*\*Required Fields:\*\* Explicitly marked with a red asterisk (\*) or "(Required)" text.

### 80.6.2 Encouraging Post-Save Feedback

\* Rather than deploying blocking validation errors for missing non-critical data, the system utilizes "Success Toasts" with constructive nudges.

\* \*Example:\* "✓ Vaccination Saved! (Tip: Add the cost later to track farm expenses)".

---

## 80.7 Incomplete Records Tracking Integration

Quick Entry inherently creates a "Technical Debt" of missing analytical data. The system captures this safely via the \*\*Data Health Engine\*\*.

### 80.7.1 Tracking Mechanism

\* When a record is saved in Quick Mode lacking recommended metadata (e.g., a Vaccination without a Cost, or Calving without Birth Weight), the system immediately applies an internal flag (`is\_incomplete: true` or modifies the `data\_quality\_score`).

### 80.7.2 Dashboard & Rapid Fix Workflow

\* \*\*Location:\*\* These records bypass the main dashboard to avoid clutter and reside entirely within \*\*Settings > Data Health > Incomplete Records\*\*.

\* \*\*Grouped Display:\*\* Identifies gaps contextually (e.g., "15 Vaccinations missing costs").

\* \*\*Inline Editing:\*\* Tapping into a group provides a "Rapid Fix" interface. The UI highlights the exact missing field in yellow with an inline `\[Add Now\]` action button, allowing the user to type a value (e.g., "200") and hit save without ever rendering the full edit form.

### 80.7.3 Impact on Analytics & Reports

The reporting engine handles partial data sets gracefully.

\* \*\*Financial Reports:\*\* Uses dynamic disclaimers ("Totals may be underestimated due to missing cost data"). Null costs display as "Not recorded" rather than `₹0`.

\* \*\*Health Compliance:\*\* Compliance calculation operates purely on the \*existence\* of the biological event, ignoring metadata completeness. A vaccine recorded with no cost is still biologically 100% "Compliant".

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 81. Incomplete Records Tracking

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* Data Integrity, Quality Assurance & User Engagement Module

\*\*Architectural Role:\*\* Monitors and manages records created via "Quick Entry" modes that lack recommended metadata, ensuring high analytical utility without sacrificing field-level data entry speed.

\*\*Dependencies:\*\* Form Engine (React Hook Form/Zod), IndexedDB (`incomplete\_records\_queue`), Data Health Dashboard, Settings Module.

---

#### 81.1 System Overview & Strategic Purpose

The Incomplete Records Tracking module is engineered to resolve the "Data Quality vs. Input Speed" paradox inherent in agricultural digitization. To enable rapid field usage, Dairy Sathi permits farmers to save records using a "Quick Entry" mode, intentionally omitting non-essential fields (e.g., vaccine batch numbers, precise medicine costs, or exact calf birth weights).

This module functions as a background auditor that identifies these "technically incomplete" records and systematically surfaces them for user review during dedicated "Account Keeping" sessions. It operates on the core philosophy of "Capture critical data now, encourage complete data later," acting as a safety net that improves data density for analytics over time without blocking non-optional operational workflows.

#### 81.2 Data Provenance & Flagging Strategy

Records missing optional data are not categorized as "broken" but rather as "pending enrichment". The system employs a sophisticated internal tagging and scoring mechanism to track these gaps without altering the primary biological timelines.

##### 81.2.1 The Flagging Mechanism

\* \*\*The `is\_incomplete` Flag:\*\* Upon saving any record where optional fields remain empty, the form engine appends an `is\_incomplete: true` flag to the record's metadata.

\* \*\*Missing Fields Array:\*\* A corresponding `missing\_fields` array (or `missing\_fields\_mask` bitmask) is generated containing the specific list of omitted keys (e.g., `\["cost", "weight"\]`).

\* \*\*Storage & Indexing:\*\* Flagged records are stored securely within their primary operational tables (e.g., `vaccination\_records`) but are simultaneously indexed in a dedicated `incomplete\_records\_queue` within the local IndexedDB to allow for rapid, zero-latency retrieval by the Data Health Wizard.

##### 81.2.2 The "Quality Scorer" Algorithm

The system dynamically calculates a `data\_quality\_score` (0-100) synchronously upon record creation.

\* \*\*Base Score:\*\* 100.

\* \*\*Deductions:\*\* -10 points for missing costs (Warning), -15 points for missing weights (Warning), and -20 points for missing lineage like Sire/Dam (Warning).

\* \*\*Threshold:\*\* If the score drops below 100, the record triggers the `is\_flagged\_for\_review` parameter.

#### 81.3 Detection & Scanning Logic

The tracking engine utilizes a hybrid approach of real-time interception and scheduled background audits to guarantee comprehensive coverage.

##### 81.3.1 Trigger Mechanisms

\* \*\*Real-Time Flagging:\*\* Immediate evaluation occurs at the exact moment a "Quick Entry" form submission commits to IndexedDB.

\* \*\*Background Nightly Audits:\*\* The system executes a sweeping background scan (Scan Category 6) daily at exactly 2:00 AM local time (a designated low-usage period) to catch any synchronization anomalies or incomplete payloads imported from external sources.

##### 81.3.2 Targeted Field Gaps

The audit specifically targets fields with high analytical value:

\* \*\*Financial Gaps:\*\* Missing cost allocations in Health, Breeding, and Dehorning records.

\* \*\*Production Gaps:\*\* Omitted price-per-liter parameters or home/calf consumption breakdowns in bulk Milk records.

\* \*\*Biological Gaps:\*\* Unrecorded birth weights or offspring tag links in Calving records.

\* \*\*Temporal Gaps:\*\* Missing specific onset dates or duration intervals in Health Treatment records.

#### 81.4 The Data Health Wizard (UX Interface)

To prevent overwhelming the primary workspace and avoiding alert fatigue, the management interface is entirely excluded from the main Dashboard. It operates as a focused, non-intrusive utility accessible via \*\*Settings > Data Health > Incomplete Records\*\*.

##### 81.4.1 Dashboard Layout & Metrics Display

\* \*\*Header Elements:\*\* The dashboard features the title "Incomplete Records" paired with an informational icon and a supportive purpose message: \*"Records saved quickly with missing details. Complete them for better insights"\*.

\* \*\*Grouped Presentation:\*\* To allow for batch-focused attention, records are categorically grouped by module type. The UI displays aggregate count badges (e.g., "15 Vaccinations missing costs", "8 Calvings missing birth weights") accompanied by the timestamp of the most recent incomplete entry.

\* \*\*Navigation Actions:\*\* Each categorical group presents a `\[Review & Update\]` button to launch a filtered correction view, alongside an option to `\[Dismiss/Ignore\]` the gap if the farmer chooses not to track that specific metric.

#### 81.5 Quick Update & Rapid Fix Workflow

Tapping into a group launches a specialized, spreadsheet-like interface rigorously optimized for speed, deviating from standard full-page form loads.

\* \*\*Visual Highlighting:\*\* Within the filtered list view, only the records missing recommended data are displayed. The specific empty fields are distinctly highlighted with a soft yellow background/border to draw immediate focus.

\* \*\*Inline Editing Interactions:\*\* An inline `\[Add Now\]` quick action button appears directly on the list card. Tapping it triggers a targeted single-field update modal (such as a localized numeric keypad for costs).

\* \*\*Auto-Save & Animation:\*\* Upon entering the value and hitting save, the record automatically saves, the `is\_incomplete` flag is stripped, and the row instantly animates (slides out) from the queue.

\* \*\*Batch Action Capabilities:\*\* For universally applicable missing data (e.g., a "Vet Name" for 10 vaccinations on the same day), users can select multiple records and execute an "Apply to All" command.

#### 81.6 User Notification Strategy (Nudges)

The application leverages a "Gentle Nudge" strategy to prompt engagement without devolving into intrusive nagging.

\* \*\*Frequency Control:\*\* Active alerts are suppressed during high-activity milking hours. The system relies instead on a weekly digest notification, typically delivered on Sunday evenings.

\* \*\*Message Content:\*\* Notifications utilize contextual phrasing, such as \*"You have 15 incomplete records. Complete them during low-activity time for better financial insights?"\*.

\* \*\*Just-in-Time Nudges:\*\* If a user navigates to an individual Animal Profile that possesses incomplete historical data, a subtle, dismissible banner appears locally: \*"You have 2 incomplete vaccination records for this animal. Update now?"\*.

\* \*\*User Preferences:\*\* Farmers have full control to toggle incomplete record tracking ON/OFF or apply snooze parameters globally within the Settings menu.

#### 81.7 Impact on Reporting & Analytics

The reporting engine is explicitly engineered to handle partial data sets gracefully, maintaining mathematical truth without crashing.

\* \*\*Financial Reports Disclaimers:\*\* If the selected date range contains incomplete cost data, a dynamic disclaimer banner is injected at the top of the P&L: \*"Note: \[X\] records exclude costs. Totals may be underestimated"\*.

\* \*\*Null Handling & Visuals:\*\* Missing financial values render explicitly as "Not recorded", "N/A", or "--", differentiating them strictly from a free interaction (₹0). Chart annotations utilize asterisks (\*) or hatched patterns on data points containing incomplete inputs.

\* \*\*Health Compliance Algorithms:\*\* Compliance percentages are calculated based purely on the \*existence\* of the biological event (e.g., the vaccination was administered), ignoring the completeness of its metadata. An independent "Data Completeness Score" metric (0-100%) is displayed separately to indicate analytical depth.

\* \*\*Filtering Controls:\*\* Users can apply a toggle filter for "Complete records only" to generate strict analytical exports.

#### 81.8 Grandfathered Records Distinction (Legacy Handling)

The system enforces a distinct boundary between modern "Quick Entry" gaps and older, pre-digitization legacy data.

\* \*\*Historical Segmentation:\*\* Records generated prior to the V11.2 update, or created via the "Purchased Animal Grace Period," that fail new validation rules are flagged uniquely as `is\_grandfathered` (or `legacy\_incomplete`).

\* \*\*Notification Suppression:\*\* These legacy records are surfaced via a persistent "Needs Review" badge on historical profiles but are strictly excluded from the weekly notification cycles to prevent alert fatigue concerning unresolvable past events.

\* \*\*Resolution Paths:\*\* If historical data is genuinely lost, the user can select "Mark as Accurate" (which acknowledges the gap as permanent, stripping the flag and setting `user\_verified\_complete: true`), or select "Delete Record" to initiate a placeholder cleanup.

#### 81.9 Technical Implementation Details & Performance Metrics

\* \*\*Validation Firewall:\*\* Form submission is governed by a combination of Zod schema typing and React Hook Form. While the UI layer permits saving with blank optional fields, the validation engine still processes the payload. It authorizes the IndexedDB write operation while concurrently assigning the metadata tags (`is\_incomplete`).

\* \*\*Performance Constraints:\*\* The background audit queries parsing the `incomplete\_records\_queue` must execute with a latency of `< 500ms`, scalable up to datasets containing 1,000+ records on low-end hardware.

\* \*\*Storage Efficiency:\*\* The appended metadata flags (`is\_incomplete`, `missing\_fields`) are optimized to add negligible storage overhead (\~200 bytes per record).

\* \*\*Sync Protocol Integration:\*\* Incomplete records sync normally to Firebase. If a user completes missing fields on an alternate synchronized device (e.g., a tablet at home), the background sync engine merges the update payload, globally clearing the `is\_incomplete` flag across all authenticated devices seamlessly.

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 82. Animal Summary Field Management (Client-Side)

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* Data Optimization, Performance Engineering & State Management

\*\*Architectural Role:\*\* Ensures zero-latency rendering of animal lists and profiles by maintaining denormalized aggregate data directly on the master animal record. Executes these updates via client-side atomic batch operations, eliminating the need for costly cloud functions and preserving the "Zero-Cost Forever" strategy.

\*\*Dependencies:\*\* Animal Master System, All Operational Modules (Health, Breeding, Milk), IndexedDB (Dexie.js), Background Integrity Audits (Scan Category 8), Offline Sync Engine.

---

#### 82.1 System Overview & Strategic Purpose

The Animal Summary Field Management system is a critical performance optimization introduced in V11.4. In a standard relational database, rendering an animal list with metrics like "Total Calvings" or "Last Vaccination Date" requires executing complex `JOIN` queries or aggregate `COUNT` operations. In a NoSQL, offline-first hybrid architecture (Firebase + IndexedDB), executing these dynamic queries across thousands of operational records for every item in a list view degrades local device performance and dramatically inflates cloud read costs.

To resolve this, Dairy Sathi employs a \*\*Client-Side Denormalization Strategy\*\*. The system stores computed "Summary Objects" directly on the master `animals` table. The core innovation is that the maintenance of these fields is entirely decentralized to the client application rather than relying on Firebase Cloud Functions, ensuring that the application remains 100% functional offline while adhering to strict zero-cost infrastructure limits.

#### 82.2 Database Schema Integration (Denormalized Fields)

To support instant list rendering, the master `animals` table is augmented with a suite of read-optimized summary fields. These fields act as a cached snapshot of the animal's operational history.

\* \*\*Reproductive Summaries:\*\*

\* `last\_breeding\_date`: Sourced from the most recent Artificial Insemination or Natural Service event.

\* `last\_calving\_date`: Sourced from the latest calving record, serving as the anchor for "Days in Milk" (DIM) calculations.

\* `total\_calvings`: An integer count tracking the lifetime calving events of the animal.

\* `current\_lactation\_number`: An integer representing the current active milking cycle.

\* \*\*Health & Clinical Summaries:\*\*

\* `last\_health\_check\_date`: Represents the most recent general health or treatment log.

\* `last\_vaccination\_date`: Tracks the administration date of the last recorded vaccine.

\* `last\_deworming\_date`: Tracks the administration date of the last recorded dewormer.

\* \*\*Production & Physical Summaries:\*\*

\* `current\_weight\_kg`: Sourced from the latest recorded weight metric during any operational event.

\* `lifetime\_milk\_yield`: An aggregated float sum of all finalized milk records.

\* \*\*System Metadata:\*\*

\* `summary\_last\_updated`: A critical client-generated timestamp used by the background audit system to detect cache staleness.

#### 82.3 The Client-Side Batch Write Strategy

To guarantee data consistency without a backend server, the application utilizes an Atomic Batch Write protocol exclusively on the client side.

##### 82.3.1 Atomicity Execution

When a user records an operational event, the system decouples the user action from the database execution. Instead of performing a single insertion, the system builds a transaction payload containing multiple operations.

For example, when recording a Calving Event:

1. The system prepares the insertion of the new record into the `calving\_records` table.

2. The system prepares the insertion of the resulting activity into the `activity\_log` table.

3. The system prepares an update operation targeting the specific parent animal in the `animals` table, specifically incrementing the `total\_calvings` counter by one and overwriting the `last\_calving\_date` with the new event date.

4. All operations are committed to IndexedDB (local storage) in a single, atomic transaction. If any component of the transaction fails, the entire operation is rolled back, preventing orphaned records or misaligned summaries.

##### 82.3.2 Centralized Update Management

To prevent fragmented logic across the application, all summary mutations are routed through a dedicated, centralized utility service. Forms do not mutate animal summaries directly; they dispatch their payloads to these central handlers. For example, logging an Artificial Insemination triggers a central function that simultaneously writes the AI record, updates the `last\_breeding\_date` on the animal profile, and commits the batch to local storage safely.

#### 82.4 Offline Handling & Conflict Resolution

Because summary fields are updated locally, the system must navigate synchronization conflicts when multiple devices belonging to the same farm come online simultaneously.

##### 82.4.1 Conflict Matrix for Summaries

The system applies Field-Level Merge logic based on the Device-Aware Last-Write-Wins (LWW) architecture.

\* \*\*Date Fields (e.g., `last\_vaccination\_date`):\*\* The synchronization engine evaluates the `server\_normalized\_at` timestamp. The most chronologically recent date always overwrites older dates, regardless of the device sync order.

\* \*\*Incremental Fields (e.g., `total\_calvings`):\*\* To prevent overwrites where two devices register separate calvings, the system treats summary increments as derived metrics rather than absolute truths. If a conflict is detected in the sync queue, the system defers to the raw event tables and triggers a silent recalculation (see Background Audits).

\* \*\*Numeric Updates (e.g., `current\_weight\_kg`):\*\* Follows the standard LWW rule. The latest recorded weight based on the normalized server timestamp is accepted as the definitive summary.

#### 82.5 Background Integrity Audits (Staleness Detection)

Client-side calculations carry an inherent risk of "Logic Rot" if a batch write fails partially or a sync conflict resolves incorrectly. To mitigate this, Dairy Sathi employs a self-healing background mechanism.

##### 82.5.1 Scan Category 8: Animal Summary Staleness

As part of the Nightly Audit scheduled at 2:00 AM local time, the application executes \*\*Scan Category 8\*\*.

1. \*\*Verification:\*\* The background service worker queries the raw transactional tables (e.g., counting the exact number of rows in `calving\_records` for a specific animal ID).

2. \*\*Comparison:\*\* It compares the raw count against the denormalized `total\_calvings` field residing on the animal master record.

3. \*\*Silent Remediation:\*\* If a discrepancy is detected (e.g., raw records = 4, summary = 3), the system recognizes the summary as stale. The system automatically recalculates the correct summary from the raw data and updates the animal document.

4. \*\*Logging:\*\* The auto-fix event is recorded silently in the `data\_integrity\_log` table.

5. \*\*Synchronization:\*\* The corrected summary is placed in the sync queue to update the cloud and other devices.

#### 82.6 Manual Recalculation Tool

While the nightly audit provides automated safety, the application also includes a manual override feature for power users or support scenarios.

Located deep within the user settings hierarchy (`Settings > Data Health > Recalculate Summaries`), this tool allows the farmer to force an immediate, full-database recalculation of all summary fields. When triggered, the system wipes the current cached summary fields on the `animals` table and perfectly reconstructs them by iterating through the complete historical logs of the farm. This acts as the ultimate fail-safe against data corruption.

#### 82.7 Performance Impact & UI Integration

The implementation of Client-Side Summary Field Management radically transforms the application's rendering capabilities.

\* \*\*Zero-Join Rendering:\*\* The Animal List Screen (Screen 2) can now render complex data arrays—such as an animal's age, lactation number, and days since last health check—by reading solely from the `animals` table. Zero database joins or secondary queries are required.

\* \*\*Latency Benchmarks:\*\* This architecture guarantees that scrolling through lists of 500+ animals maintains a 60fps framerate, with initial list loading times reliably falling under the 200ms target on low-end Android hardware.

\* \*\*Cloud Cost Evasion:\*\* By computing these fields on the client device during the entry phase and syncing the final calculated document, the architecture completely eliminates the need for Firebase Cloud Functions, safeguarding the zero-cost sustainability model of the product.

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 83. Design System Specifications (Colors/Typography)

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* UI/UX Framework & Visual Guidelines

\*\*Architectural Role:\*\* Single source of truth for the application's visual language, establishing the global rules for color application, typographic hierarchy, and theme configuration to ensure optimal performance in rural agricultural environments.

\*\*Dependencies:\*\* Tailwind CSS 3.4+, React 18.2+, PostCSS.

---

#### 83.1 Design System Philosophy: "Field-First" Paradigm

The Dairy Sathi Design System explicitly abandons standard Silicon Valley aesthetic trends in favor of a strict \*\*"Field-First Design"\*\* philosophy. Every visual decision is engineered to overcome specific physical and environmental constraints found in rural Gujarat:

\* \*\*Intense Glare:\*\* The UI must remain legible under direct noon sunlight (up to 100,000 lux).

\* \*\*Scotopic Preservation:\*\* The UI must be usable in pitch-black milking sheds at 4:00 AM without destroying the user's natural night vision.

\* \*\*Digital Literacy:\*\* Colors and typography must communicate functional meaning deterministically, reducing cognitive load.

---

#### 83.2 Theme Architecture

The application features three dynamically switching visual environments. These are functional tools triggered by time or ambient conditions, rather than user aesthetic preferences.

##### 83.2.1 Sunlight Mode (Default: 6:00 AM – 8:00 PM)

Optimized for high-glare outdoor operations.

\* \*\*Contrast Maximization:\*\* Utilizes pure white backgrounds (`#FFFFFF`) and deep charcoal/black text (`#111827` or `#000000`).

\* \*\*The "No Light Grey" Rule:\*\* Strictly forbids the use of light grey text (e.g., `#9CA3AF`) for vital information, as it washes out entirely under direct sun.

\* \*\*Elevation Strategy:\*\* Shadows are drastically reduced or removed because natural sunlight washes them out. The UI relies instead on high-contrast \*\*1px or 2px solid borders\*\* to define component edges.

##### 83.2.2 Night Vision Mode (4:00 AM – 6:00 AM)

Designed for early morning milking hours to preserve scotopic vision.

\* \*\*Monochromatic Red Scheme:\*\* Replaces the entire standard palette with a pure black background (`#000000`) and varying shades of Red (`#EF4444`, `#1A0505`). Red light prevents the breakdown of rhodopsin in rod cells.

\* \*\*Flat UI:\*\* All elevation shadows are completely disabled. The interface relies solely on red borders for spatial separation.

\* \*\*Blue-Light Blocking:\*\* All green, blue, and yellow semantic colors are dynamically stripped and mapped to red equivalents.

##### 83.2.3 Standard Mode

A balanced theme for indoor or office use (e.g., cooperative staff reviewing reports).

\* \*\*Nuanced Contrast:\*\* Reintroduces subtle hierarchy using lighter grays for secondary text (`#6B7280`).

\* \*\*Standard Elevation:\*\* Utilizes traditional Material Design-style box shadows (0 2px 4px) to convey depth and component hierarchy.

---

#### 83.3 Global Color System

Colors are strictly functional and semantic. They communicate state and urgency instantly.

##### 83.3.1 Primary Brand & Action Palette

\* \*\*Primary Brand (`bg-blue-600`):\*\* `#2563EB`. The core interactive color for active navigation tabs, text links, and primary buttons.

\* \*\*Primary Dark (`bg-blue-800`):\*\* `#1E40AF`. Used for button hover states (desktop) and active press states (mobile).

\* \*\*Primary Light (`bg-blue-500`):\*\* `#3B82F6`. Used for focus rings and accent borders.

\* \*\*Primary Subtle (`bg-blue-100`):\*\* `#DBEAFE`. Used for background tints on active list items.

\* \*\*High-Vis Action (`--action-primary`):\*\* \*\*Orange\*\*. Strictly reserved for Floating Action Buttons (FABs) and critical calls-to-action to ensure maximum visibility against dirt or green foliage.

##### 83.3.2 Semantic Alert & Status Palette (The "Traffic Light" System)

Used to instantly convey biological or task status.

| Priority / Status | Background | Text / Border | Usage Context |

| :--- | :--- | :--- | :--- |

| \*\*🔴 Critical / Overdue\*\* | Red 400 (`#F87171`) | Red 600 (`#DC2626`) | Missed vaccinations, severe health issues, expense transactions. |

| \*\*🟠 Important / Due Today\*\* | Orange 400 (`#FB923C`) | Orange 600 (`#EA580C`) | Tasks scheduled for today, active heat events. |

| \*\*🟡 Upcoming / Caution\*\* | Yellow 300 (`#FDE047`) | Yellow 600 (`#CA8A04`) | Tasks due in 1-7 days, dry period preparations. |

| \*\*🟢 Success / Healthy\*\* | Green 400 (`#4ADE80`) | Green 600 (`#16A34A`) | Active animals, income transactions, completed tasks. |

##### 83.3.3 Neutral & Surface Palette

\* \*\*Main Background:\*\* Pure White (`#FFFFFF`).

\* \*\*Surfaces / Cards:\*\* Gray 50 (`#F9FAFB`).

\* \*\*Borders:\*\* Gray 200 (`#E5E7EB`).

\* \*\*Text Primary:\*\* Gray 900 (`#111827`).

\* \*\*Text Secondary:\*\* Gray 500 (`#6B7280`) - Permitted only in Standard Mode.

\* \*\*Text Disabled:\*\* Gray 400 (`#9CA3AF`).

---

#### 83.4 Typography System

Typography in Dairy Sathi is engineered to resolve the collision of complex regional scripts, critical numerical precision, and low-end display readability.

##### 83.4.1 Font Architecture (The Three-Typeface Stack)

1. \*\*Primary UI Interface:\*\* \*\*Inter\*\* (with fallbacks: Segoe UI, Roboto).

\* \*Usage:\* All standard English interface text, headings, buttons, and navigation labels. Chosen for its high x-height and clear distinction between similar characters (e.g., '1', 'l', 'I').

2. \*\*Regional Localization:\*\* \*\*Noto Sans Gujarati\*\* (Primary) and \*\*Noto Sans Devanagari\*\* (Hindi).

\* \*Usage:\* Native script support. Hand-selected to ensure complex conjuncts (joḍākṣara) and vertical vowels render perfectly without generating "tofu" missing-character boxes.

3. \*\*Data & Financials:\*\* \*\*Roboto Mono\*\*.

\* \*Usage:\* \*\*Strictly enforced\*\* for all tabular data, milk records, financial tables, and dashboard counters.

\* \*Rationale:\* Monospacing ensures decimal points align perfectly in vertical lists, which is mission-critical for accurately scanning financial data or milk yields rapidly in the field.

##### 83.4.2 The Type Scale (Mobile-First)

Defined in scale-independent pixels (`sp` / `px`) to support native accessibility zooming natively without breaking containers.

| Size Class | Pixel Value | Semantic Application |

| :--- | :--- | :--- |

| \*\*Extra Small (text-xs)\*\* | 12sp | Captions, relative timestamps (e.g., "2h ago"), metadata, status badges. |

| \*\*Small (text-sm)\*\* | 14sp | Secondary text, input field labels, helper text, detailed alert context. |

| \*\*Base (text-base)\*\* | 16sp | \*\*Body text, standard buttons, and Form Inputs.\*\* \*Constraint: Must be at least 16sp to prevent iOS devices from forcibly auto-zooming when focusing an input\*. |

| \*\*Large (text-lg)\*\* | 18sp | Card titles, Animal Names in lists, and section subheadings. |

| \*\*Extra Large (text-xl)\*\* | 20sp | Section headers, prominent labels, total summary lines. |

| \*\*2XL (text-2xl)\*\* | 24sp | Page titles (Header text) and Animal Names on profile headers. |

| \*\*3XL (text-3xl)\*\* | 30sp | Dashboard summary numbers (small cards) and hero text. |

| \*\*4XL (text-4xl)\*\* | 36sp | Large display numbers for extreme emphasis (e.g., "Total Herd Count"). |

##### 83.4.3 Semantic Font Weights

Weights are leveraged to establish hierarchy without relying on color variations, which fail in bright sunlight.

\* \*\*Normal (400):\*\* Standard body paragraphs, descriptions, and non-critical content.

\* \*\*Medium (500):\*\* Emphasis text, form field labels, navigation drawer items, and table numbers.

\* \*\*Semibold (600):\*\* Button text, Card Headers, and Section Titles.

\* \*\*Bold (700):\*\* Restricted usage for Critical financial numbers (e.g., \*\*₹5,000\*\*), Alert Headings, and \*\*Cow Tag Numbers\*\*.

##### 83.4.4 Formatting & Localization Standards

\* \*\*Line Height (Leading):\*\*

\* \*Tight (1.25):\* Display text and large headings.

\* \*Normal (1.5):\* Standard body text.

\* \*Relaxed (1.75):\* Enforced for Gujarati/Hindi to accommodate tall vertical glyph extensions (matras) without clipping.

\* \*\*Numeric Formatting (Indian System):\*\*

\* Values are globally formatted using the Lakh/Crore system (e.g., `1,23,456.78`) using `Intl.NumberFormat('gu-IN')`.

\* The Indian Rupee symbol (`₹`) is prepended dynamically with no space.

\* \*\*Date Standards:\*\* Enforced strictly as `DD/MM/YYYY` (e.g., `25/08/2025`) across all interface readouts and pickers.

---

#### 83.5 Accessibility & Contrast Compliance

The design system enforces rigid Web Content Accessibility Guidelines (WCAG 2.1) compliance, scaling targets upward for the specific use case of agriculture.

\* \*\*AAA Contrast Mandate for Critical Data:\*\* Vital data points (e.g., Tag Numbers, Financial Amounts, Medical Dosages) \*\*must maintain a 7:1 contrast ratio\*\* against their backgrounds.

\* \*\*AA Standard for Body:\*\* Standard interface text must clear a 4.5:1 ratio, and large headings a 3:1 ratio.

\* \*\*Dynamic Type Tolerance:\*\* Component containers are engineered using Flexbox/Grid to withstand a systemic \*\*200% text scaling\*\* override without breaking constraints or causing horizontal scroll issues. Button labels must wrap gracefully up to 150% text scale rather than truncating with ellipses.

\* \*\*No Truncation of IDs:\*\* The UI explicitly forbids truncating Animal IDs or Names with ellipses (`...`). A truncated ID (e.g., "Ganga 15...") destroys data utility; IDs must wrap to the next line.

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 84. Field-First UI Principles (Sunlight/Night Modes)

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* UI/UX Framework & Environmental Adaptation

\*\*Architectural Role:\*\* Dictates the adaptive visual rendering and ergonomic layout configurations to ensure safe, zero-latency usability in extreme agricultural environments, serving as the core philosophy for the application's entire Design System.

\*\*Dependencies:\*\* Tailwind CSS 3.4+, React 18.2+, PostCSS, Global Theme Context.

---

#### 84.1 Design System Philosophy: The "Field-First" Paradigm

The Dairy Sathi application explicitly abandons standard aesthetic trends in favor of a strict \*\*"Field-First Design"\*\* philosophy. The interface is engineered as a robust tool intended to overcome specific physical and environmental constraints prevalent in rural dairy farming:

\* \*\*Intense Glare:\*\* The UI must remain perfectly legible under direct, high-noon sunlight (up to 100,000 lux).

\* \*\*Scotopic Preservation:\*\* The application must be usable in pitch-black milking sheds during pre-dawn shifts (e.g., 4:00 AM) without destroying the user's natural night vision.

\* \*\*Physical Dexterity:\*\* The interface must accommodate users interacting with the device while wearing gloves, or with wet and soiled hands.

\* \*\*Cognitive Load:\*\* Colors, typography, and navigation must communicate functional meaning deterministically, completely eliminating ambiguity for users with varying levels of digital literacy.

---

#### 84.2 Environmental Adaptation Architecture (The Themes)

Dairy Sathi utilizes three dynamic, purpose-built visual environments. Unlike standard "Light/Dark" aesthetic modes, these are functional tools triggered by temporal or ambient conditions.

##### 84.2.1 Sunlight Mode (Default: 6:00 AM – 8:00 PM)

Optimized for high-glare outdoor operations to combat screen washout.

\* \*\*Contrast Maximization:\*\* Utilizes pure white backgrounds (`#FFFFFF`) and pure black (`#000000`) or deep charcoal (`#111827`) text.

\* \*\*The "No Light Grey" Rule:\*\* The system strictly forbids the use of light grey text (e.g., `#9CA3AF`) for vital information, as it becomes completely invisible under direct solar glare.

\* \*\*Borders Over Shadows:\*\* Natural sunlight creates glare that obscures subtle software shadows. Elevation shadows are drastically reduced or entirely removed. The UI relies strictly on high-contrast \*\*1px or 2px solid borders\*\* (e.g., Gray 200/300) to define component edges, cards, and inputs.

\* \*\*Filled Iconography:\*\* Active UI states mandate \*\*filled icons\*\* (solid shapes) rather than thin outlines, as they possess higher visual density and are easier to perceive in bright light.

\* \*\*Critical Contrast Mandate:\*\* Vital data points (e.g., Cow Tag Numbers, Financial Amounts, Medical Dosages) must maintain a strict \*\*7:1 AAA contrast ratio\*\* against their backgrounds.

##### 84.2.2 Night Vision Mode (4:00 AM – 6:00 AM)

Engineered for early morning milking hours to prevent "flashbang" blindness in unlit barns.

\* \*\*Monochromatic Red Scheme:\*\* Replaces the entire standard palette with a pure black background (`#000000`) and varying shades of Red (`#EF4444` to `#1A0505`). Red light has the longest wavelength in the visible spectrum and prevents the breakdown of rhodopsin in the user's rod cells, maintaining scotopic (night) vision.

\* \*\*Absolute Shadow Removal:\*\* Low-light environments drastically reduce contrast perception. All elevation shadows are completely disabled. The interface relies solely on high-contrast red borders for spatial separation.

\* \*\*Blue-Light Blocking:\*\* All green, blue, and yellow semantic status colors are dynamically stripped from the DOM and mapped to red-tone equivalents to eliminate blue-light emissions.

\* \*\*Image Filtering:\*\* Animal photos and media elements are dynamically overlaid with a red multiply filter (e.g., `brightness(0.7) sepia(1) hue-rotate(-50deg) saturate(5)`) to prevent sudden blinding flashes of white pixels.

\* \*\*Feedback Adjustment:\*\* Transient messages (toasts/snackbars) shift their background color from green/white to dark red or black to maintain scotopic adaptation.

##### 84.2.3 Standard Mode (Indoor / Office Use)

A balanced theme for indoor or office use, tailored for cooperative staff or evening reporting.

\* \*\*Nuanced Contrast:\*\* Relaxes the strict glare rules, reintroducing subtle hierarchy using lighter grays for secondary text and labels (`#6B7280`).

\* \*\*Standard Elevation:\*\* Utilizes traditional Material Design-style box shadows (`0 2px 4px`) to convey depth, stacking, and component hierarchy.

\* \*\*Surface Colors:\*\* Uses Off-White or Gray 50 (`#F9FAFB`) for card surfaces.

##### 84.2.4 Mode Activation & Manual Overrides

\* \*\*Time-Based Triggers:\*\* The application listens to local device time, automatically switching modes at defined intervals (4 AM for Night Vision, 6 AM for Sunlight).

\* \*\*User Configuration:\*\* Farmers retain total manual control via \*\*Settings > Dashboard Preferences\*\* (`Always Light`, `Always Dark`, `System Default`).

\* \*\*Persistent Quick Toggle:\*\* A persistent "Sun/Moon" icon is accessible in the header to allow instantaneous overriding of the time-based system.

---

#### 84.3 Physical Ergonomics & Target Sizing

The layout prioritizes motor control over aesthetic compactness, accommodating farm reality.

\* \*\*"Fat Finger" & Gloved-Hand Standard:\*\* All interactive elements (Inputs, Dropdowns, Action Buttons) enforce a strict minimum vertical height of \*\*60dp\*\*. This is significantly larger than the standard OS requirement of 44dp/48dp, compensating for reduced motor precision.

\* \*\*Non-Interactive Buffer Zones:\*\* All interactive elements within close proximity of each other MUST maintain a \*\*16dp non-interactive buffer\*\* margin. This eliminates accidental mis-taps when walking or operating moving machinery.

\* \*\*Input Minimization:\*\* The UI actively discourages manual typing. Forms prioritize Radio Buttons, Multi-Select Choice Chips (min 32px height), Voice Input, and Optical Character Recognition (OCR) over standard text entry.

\* \*\*Thumb-Zone Optimization:\*\* The 5-Tab Bottom Navigation Bar (56px) and Context-Aware Floating Action Button (FAB) ensure that primary operational actions are always reachable with a single thumb while holding the phone one-handed.

---

#### 84.4 Cognitive Load & Feedback Mechanisms

Field-first UI must reduce the mental processing required to execute farm tasks.

\* \*\*Honest UX (Connectivity Transparency):\*\* The interface never uses generic loading spinners when disconnected. Instead, it utilizes absolute visual honesty regarding offline states. For example, if the device lacks an internet connection required for rural dialect voice recognition, the microphone icon is visually disabled (greyed out with a slash) alongside a tooltip stating \*"Voice input requires internet connection"\*, preventing user frustration.

\* \*\*Progressive Disclosure:\*\* To prevent "Information Fatigue," initial views (like the Animal Card or Quick Entry forms) display only the most critical, mission-vital data (e.g., Status: "In Heat"). Deep historical metadata is hidden behind expandable sections or tabs.

\* \*\*Motion & Animation:\*\* Animations are purposeful, fast (`<300ms`), and strictly used to guide attention (e.g., form expansion or slide-ins). The UI respects the OS-level `prefers-reduced-motion` setting, falling back to instant transitions to aid performance on budget Android devices and prevent motion sickness.

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 85. Accessibility Standards & Dynamic Type

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* UI/UX Framework & Inclusive Design Guidelines

\*\*Architectural Role:\*\* Establishes the non-negotiable usability mandates required for the application to function in extreme rural environments. It dictates how the system adapts to visual impairments, physical limitations, low digital literacy, and system-level accessibility settings.

\*\*Dependencies:\*\* Tailwind CSS 3.4+, React 18.2+, PostCSS, react-i18next, Global Theme Context.

---

#### 85.1 System Overview & Philosophy

In the context of the Dairy Sathi application, accessibility is not merely a compliance checklist; it is treated as a matter of operational survival. If a farmer cannot read critical medical data in blinding sunlight, or cannot tap an action button while wearing soiled work gloves, the application fails its primary directive.

The architecture rigorously enforces the \*\*POUR principles\*\* (Perceivable, Operable, Understandable, Robust) but scales them beyond standard web guidelines to meet the specific physical realities of agricultural labor in Gujarat.

---

#### 85.2 Visual Accessibility & Contrast Standards

The application enforces strict Web Content Accessibility Guidelines (WCAG 2.1) Level AA as a baseline, escalating to Level AAA for mission-critical farm data.

##### 85.2.1 Contrast Ratio Mandates

Contrast rules are dynamically enforced via the theme architecture (Sunlight Mode and Night Vision Mode).

\* \*\*Level AAA (7:1 Ratio):\*\* Mandatory for all "Life or Death" critical data points. This includes Cow Tag Numbers, Financial Amounts, and Medical Dosages. Pure Black (`#000000`) on Pure White (`#FFFFFF`) is utilized in Sunlight Mode to guarantee compliance against intense glare.

\* \*\*Level AA (4.5:1 Ratio):\*\* Enforced for all standard body text and interface labels.

\* \*\*Large Text (3:1 Ratio):\*\* Permitted only for headlines exceeding 18px and large UI graphical components.

##### 85.2.2 Color Independence (Deuteranopia/Protanopia Support)

Information is never conveyed through color alone, ensuring safety for color-blind users.

\* \*\*Status Indicators:\*\* Color states must be paired with geometric shape variations or specific iconography (e.g., Red + Exclamation Octagon for Critical; Green + Checkmark Circle for Success).

\* \*\*Data Visualization:\*\* Bar charts and line graphs must utilize varying hatch patterns or textures in addition to solid colors to differentiate datasets (e.g., distinguishing "Home Consumption" from "Milk Sold").

---

#### 85.3 Dynamic Type & Scaling Architecture

To accommodate presbyopia and other vision declines common in the target demographic, the UI is engineered to stretch and adapt without breaking structural containers.

##### 85.3.1 Fluid Typography Constraints

\* \*\*200% Scaling Requirement:\*\* All layouts are constructed using Flexbox and CSS Grid, ensuring the application can withstand a systemic \*\*200% dynamic text scaling\*\* override triggered by OS-level accessibility settings.

\* \*\*Wrapping vs. Truncation:\*\* Text elements must utilize `flex-wrap: wrap`. The UI explicitly forbids truncating critical identifiers (Animal IDs, Names, Medical Conditions) with ellipses (`...`). A truncated ID (e.g., "Ganga 15...") destroys data utility; containers must expand vertically to accommodate the text.

\* \*\*Button Label Tolerance:\*\* Primary action button labels are engineered to fit within their containers without wrapping even when text is scaled to \*\*150%\*\*.

##### 85.3.2 Regional Font Optimization (Vertical Metrics)

\* Line heights (leading) are actively manipulated (e.g., relaxed to 1.75) for the primary Gujarati (`Noto Sans Gujarati`) and Hindi scripts. This architectural adjustment prevents the clipping of complex vertical conjuncts and vowel markers (matras) that extend above or below the standard Latin baseline.

---

#### 85.4 Physical Interaction & Motor Control (Ergonomics)

Motor precision is significantly reduced when working outdoors, walking, or wearing protective equipment.

##### 85.4.1 "Field-First" Sizing Standards

\* \*\*The "Gloved-Hand" Standard:\*\* Primary interactive elements (Floating Action Buttons, Primary Form Submits, Quick Navigation Tiles) strictly enforce a \*\*60dp x 60dp\*\* minimum touch target.

\* \*\*Universal Minimum:\*\* Standard navigation icons, text links, and secondary toggles adhere to the ISO/Android accessibility minimum of \*\*44px x 44px\*\*.

\* \*\*List Item Height:\*\* Row items (e.g., Animal Lists, Activity Logs) must maintain a minimum height of \*\*72dp\*\* to ensure the entire card functions as an easily tappable surface.

##### 85.4.2 Spacing & Buffer Zones

\* \*\*Non-Interactive Buffer:\*\* Any interactive elements placed within 60dp of each other must implement a mandatory \*\*16dp non-interactive buffer\*\* margin to eradicate accidental mis-taps.

\* \*\*Minimum Target Separation:\*\* A baseline of \*\*8px\*\* physical spacing is enforced between any two distinct interactive elements globally.

---

#### 85.5 Screen Reader & Assistive Technology Integration

The application bridges the digital literacy gap by offering comprehensive semantic support optimized for native regional languages.

##### 85.5.1 ARIA Implementation (Gujarati-First)

\* \*\*Semantic HTML:\*\* Strict adherence to semantic HTML5 structuring (`<nav>`, `<main>`, `<header>`, `<footer>`) establishes a predictable DOM tree for TalkBack (Android) and NVDA.

\* \*\*Localized Labels:\*\* Every icon-only button (FAB, Hamburger Menu, Settings Gear) must possess an `aria-label` localized into the user's active language (e.g., Gujarati first, fallback to Hindi/English).

\* \*\*Live Regions:\*\* Dynamic UI updates (e.g., Toast notifications appearing, Sync statuses changing) utilize `role="alert"` or `aria-live="polite"` to guarantee immediate screen reader announcement without manual focus.

\* \*\*Decorative Elements:\*\* Purely decorative graphics and empty-state illustrations are explicitly masked from assistive technologies using `aria-hidden="true"` to eliminate audio clutter.

##### 85.5.2 Focus Management

\* \*\*Visible Focus Indicators:\*\* Keyboard and D-Pad navigation triggers a highly visible, \*\*2px solid Primary Blue outline\*\* with a 2px offset on all active interactive elements. This indicator is never removed or hidden.

\* \*\*Focus Trapping:\*\* When modal dialogs, search overlays, or bottom sheets are triggered, the keyboard focus is strictly trapped within the active container to prevent users from accidentally interacting with obscured background elements.

---

#### 85.6 Cognitive Accessibility & Motion

Cognitive load is actively managed to support users unfamiliar with complex digital ecosystems.

##### 85.6.1 Reduced Motion Constraints

\* \*\*System Preference Adherence:\*\* The application listens for the OS-level `prefers-reduced-motion` media query.

\* \*\*Motion Replacement:\*\* If reduced motion is requested, all spatial animations (slide-ins, scale-ups, parallax) are completely disabled. They are replaced by instant state transitions or subtle cross-fades (200ms) to prevent motion sickness and vestibular disruption.

##### 85.6.2 Error Prevention & "Honest UX"

\* \*\*Reversible Actions:\*\* Destructive or critical actions prioritize recovery via transient "Undo" toast notifications rather than relying solely on blocking confirmation dialogs.

\* \*\*Honest Connectivity Status:\*\* The system avoids abstract loading spinners when a feature requires the internet but the device is offline. Instead, it explicitly disables the feature (e.g., greyed-out microphone icon with a slash) and provides immediate, simple language explaining the limitation ("Voice input requires internet connection").

\* \*\*Simple Language:\*\* Technical jargon is explicitly banned from error messages. Notifications follow a clear "What went wrong \$\\rightarrow\$ Why \$\\rightarrow\$ How to fix it" structure using a conversational, 5th-grade reading level tone.

---

#### 85.7 Localization Accessibility (RTL Future-Readiness)

While current target scripts (Gujarati, Devanagari, Latin) are Left-to-Right (LTR), the CSS architecture future-proofs the application for Right-to-Left (RTL) languages (e.g., Urdu).

\* \*\*Logical Properties:\*\* Spatial CSS definitions strictly utilize logical properties (e.g., `margin-inline-start` instead of `margin-left`, `text-align: start` instead of `text-align: left`) to allow the UI to flip seamlessly when the `dir="rtl"` attribute is invoked.

---

#### 85.8 Testing & Validation Standards

Accessibility compliance is enforced through continuous integration and physical field simulation.

\* \*\*Automated Audits:\*\* Every build pipeline incorporates Lighthouse CI and Axe DevTools. A minimum accessibility score of \*\*90/100\*\* acts as a strict compilation gate.

\* \*\*Manual Field Simulation:\*\* Quality Assurance (QA) protocols mandate manual testing on budget hardware (e.g., Redmi 9A) under specific conditions: utilizing the device with the lowest brightness setting outdoors, and navigating workflows while wearing standard agricultural work gloves.

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 86. Batch Operations System

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* Core Operational Efficiency & Data Processing Engine

\*\*Architectural Role:\*\* Resolves the friction of large-scale, herd-wide data entry and management by enabling users to perform mass updates, bulk edits, and aggregated AI queries. It ensures atomic database integrity across multiple records and strictly preserves the Zero-Cost API strategy.

\*\*Dependencies:\*\* IndexedDB (Dexie.js), Financial Transaction System, Group Management System, AI Integration Framework (Gemini), Alert Engine, Activity Log.

---

#### 86.1 System Overview & Strategic Purpose

In rural dairy farming, interventions frequently occur at the herd level rather than the individual level (e.g., a cooperative-sponsored veterinary camp where 50 animals receive Foot and Mouth Disease \[FMD\] vaccinations simultaneously). Traditional farm software requires users to repeat the data entry process 50 times, leading to severe "form fatigue" and high abandonment rates.

The \*\*Batch Operations System\*\* is architected to mirror the physical reality of herd-wide farming. It provides a robust, highly optimized framework for processing mass operations seamlessly. By utilizing smart filtering, group targeting, and atomic local transactions, this module allows farmers to manage dozens of records in seconds while maintaining strict, itemized analytical integrity in the database.

---

#### 86.2 Core Architectural Execution: Atomic Batch Writes

The most critical technical challenge of batch operations is maintaining data integrity. If a user attempts to update 50 records and the app crashes at record 25, the database must not be left in a corrupted or semi-completed state.

##### 86.2.1 IndexedDB Transactional Wrappers

All bulk modifications utilize an \*\*Atomic Batch Write Strategy\*\* leveraging IndexedDB (`db.transaction()`).

\* \*\*All-or-Nothing Execution:\*\* The system bundles the entire batch of operations (e.g., 50 inserts) into a single transactional wrapper. If any individual operation fails (e.g., a biological validation rule is violated for one animal), the entire transaction rolls back cleanly.

\* \*\*Operational Separation vs. Financial Aggregation:\*\* The system resolves the "Many-to-One" accounting paradox natively.

\* \*Example:\* A farmer vaccinates 50 cows at ₹20 each (Total ₹1,000).

\* \*Database Action (Operational):\* The system creates \*\*50 distinct rows\*\* in the `vaccination\_records` table, assigning individual `next\_due\_date` alerts tailored to each animal.

\* \*Database Action (Financial):\* The system aggregates the cost and creates \*\*exactly ONE row\*\* in the `financial\_transactions` table for ₹1,000 (Category: Veterinary > Vaccination). This prevents the financial ledger from being cluttered with 50 microscopic entries while preserving per-animal medical history.

---

#### 86.3 Group-Based Targeting & Selection Interfaces

To make batch operations lightning-fast, the system integrates deeply with the \*\*Group Management System\*\* (Module 27) and utilizes intuitive UI selection mechanics.

##### 86.3.1 Long-Press Multi-Select Mode

\* \*\*Trigger:\*\* Users can long-press (>1 second) any animal card, activity log, or alert to enter "Selection Mode."

\* \*\*UI Shift:\*\* A contextual action bar replaces the standard header, displaying a dynamic count (e.g., "12 Selected") alongside "Select All" and "Deselect All" options. Checkboxes fade in on the left side of all list items.

\* \*\*Action Execution:\*\* A persistent bottom toolbar presents available batch actions (e.g., \[Delete Selected\], \[Export Selected\], \[Apply Treatment\]).

##### 86.3.2 Smart Targeting via User Groups

When entering a batch workflow (like Bulk Deworming), the user can bypass manual selection entirely by targeting pre-defined cohorts:

\* \*\*Dropdown Selector:\*\* The UI presents a "Target Entity" dropdown. The user selects a logical group (e.g., "Heifer Group" or "Shed B").

\* \*\*Auto-Population:\*\* The system instantly queries the database and pre-selects all active animals possessing that specific `group\_assignment` flag, allowing the farmer to deselect exceptions (e.g., skipping one sick heifer) rather than manually selecting 49 healthy ones.

---

#### 86.4 Health & Preventive Care Batch Workflows

Batch processing is heavily utilized across the preventive health modules to ensure rapid compliance tracking.

##### 86.4.1 Batch Vaccination & Deworming

\* \*\*Unified Form:\*\* The user selects multiple eligible animals, then fills out the common details \*once\* (Date, Vaccine/Medicine Name, Route of Administration, Batch/Lot Number, Total Cost).

\* \*\*Individualized Alert Reset:\*\* Upon saving, the system calculates and assigns a unique `next\_due\_date` for every individual animal in the batch, ensuring the automated alert cycle accurately resets for each specific cow.

##### 86.4.2 Bulk Dehorning (The Welfare Filter)

\* \*\*Smart Eligibility Filter:\*\* When initiating a "Bulk Dehorning" session, the system automatically filters out all Buffalo calves (due to species-specific rules) and any cow calf older than 20 weeks.

\* \*\*Action:\*\* It presents a targeted checklist of only the eligible calves, allowing the farmer to apply unified method details (e.g., Hot Iron, Local Anesthesia) across the cohort in one transaction.

---

#### 86.5 Production: Daily Milk Recording (Bulk Grid)

For daily individual milk tracking (Module 45), standard forms are too slow. The system uses a dedicated \*\*Smart Batch Entry Interface\*\*.

\* \*\*Spreadsheet-Like Ergonomics:\*\* A vertically scrollable list optimized for one-handed thumb typing in the milking parlor. It lists all lactating animals with a single numeric input field per row.

\* \*\*Copilot Defaults:\*\* The system pre-fills the input fields with \*Yesterday's Values\* in light gray ghost text. The user only needs to overwrite the values that have changed significantly, dramatically reducing keystrokes.

\* \*\*The "Totalizer" Footer:\*\* A sticky bottom bar maintains a running, real-time summation (e.g., "Recorded: 12/15 Cows | Total: 65.5 Liters").

\* \*\*Batch Commit:\*\* Tapping \[Save All\] commits the entire grid of data to the `individual\_milk\_records` table as a unified session.

---

#### 86.6 Bulk Management for Audits & Alerts

The Activity Log (Screen 4) and All Alerts Page (Screen 5) utilize batch operations to keep the mission control dashboards clean.

##### 86.6.1 Alert Triage

\* \*\*Bulk Snooze:\*\* A user can select 10 non-critical alerts and apply a uniform "Snooze for 7 Days" action, updating the `snooze\_until` timestamps across all selected records simultaneously.

\* \*\*Bulk Dismissal:\*\* Users can batch-dismiss alerts, provided they select a uniform "Mandatory Reason" from the dismissal framework.

##### 86.6.2 Activity Log Safety Locks (Smart Deletion)

\* \*\*The "Skip" Protocol:\*\* If a user selects 50 activities and hits \[Delete Selected\], the system scans the batch for the `is\_auto\_generated` flag.

\* \*\*Protection Banner:\*\* The UI displays an amber warning: \*"Auto-generated activities (3) will be skipped and cannot be deleted through bulk action."\* This prevents users from breaking relational integrity (e.g., deleting a financial transaction without deleting the parent milk record).

---

#### 86.7 AI & API Optimization (The 10-to-1 Rule)

Batch Operations are the cornerstone of the \*\*Zero-Cost AI Strategy\*\*, protecting the application from exceeding the strict 1,500 requests/day Gemini API limit.

\* \*\*Batch AI Queries:\*\* If a farmer wishes to generate health diagnostics or performance insights for a group of animals, sending individual API requests is wasteful.

\* \*\*The Aggregation Prompt:\*\* The system bundles the pre-processed (token-reduced) context for multiple animals into a single structured prompt (e.g., \*"Analyze the health status of these 5 animals: \[Animal 1 Data\], \[Animal 2 Data\]..."\*).

\* \*\*The Constraint (Max 10):\*\* The system imposes a hard limit of 10 animals per prompt to prevent LLM hallucination and context window overflow.

\* \*\*Auto-Splitting & Throttling:\*\* If a user selects 15 animals for batch AI analysis, the system automatically splits the request into Sub-Batch A (8 animals) and Sub-Batch B (7 animals). It executes Sub-Batch A, enforces a mandatory \*\*5-second delay\*\* (to respect the 60 requests/minute rate limit), and then executes Sub-Batch B, merging the JSON responses cleanly in the UI before display.

---

\*This technical specification comprehensively details Section 86: Batch Operations System, serving as the definitive guide for implementing large-scale data manipulation, UI efficiency, and backend atomic integrity.\*

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 87. Data Anonymization Framework

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* Core Security, Privacy & AI Guardrail System

\*\*Architectural Role:\*\* Ensures the protection of sensitive farm economic data and Personally Identifiable Information (PII) through a strict client-side data stripping pipeline prior to any external AI transmission.

\*\*Dependencies:\*\* Financial Transaction System, AI Integration System (Gemini API), User Settings (State Management), Audit Logging System.

---

#### 87.1 System Overview & Architectural Purpose

The Data Anonymization Framework is the definitive privacy firewall for the Dairy Sathi application. Because financial data and farm operational metrics are highly sensitive, the application must protect the user's ledger while still enabling powerful cloud-based analytical features (such as profitability analysis and cost-saving AI recommendations).

To achieve this without violating user trust or regional data protection regulations, the framework employs a strict client-side anonymization pipeline. The raw financial ledger, biological identifiers, and personal vendor details never leave the user's device in their original form. Instead, the system locally extracts, strips, and aggregates the required data into a generalized summary before transmitting it to the Google Gemini API.

#### 87.2 Consent & Opt-In Architecture

Before any data is processed by the AI integration layer, the system enforces a strict, explicit opt-in protocol.

##### 87.2.1 First-Time Query Modal

The first time a user attempts to utilize an AI-powered financial feature (e.g., requesting a breakdown of feed costs or profit trends), a mandatory, non-dismissible modal intercepts the workflow.

\* \*\*Header Design:\*\* The modal is prominently titled "Financial Data & Privacy".

\* \*\*Transparency Text:\*\* It explicitly explains the data handling process, assuring the farmer that no personal data, exact names, or exact transaction IDs will be shared.

\* \*\*Required Verification:\*\* The user must explicitly check two validation boxes: one acknowledging an understanding of the anonymization process, and another granting active consent for AI financial analysis.

\* \*\*Action Flow:\*\* The modal provides action buttons to View Details, Decline, or Accept.

##### 87.2.2 Stored Consent Logic

\* \*\*Database Storage:\*\* Upon acceptance, a boolean parameter for financial AI consent is set to true within the primary farm profile record, accompanied by a timestamp recording the exact date of consent.

\* \*\*Decline Behavior:\*\* If the user declines, the financial AI features are immediately disabled. The application gracefully degrades, falling back to local-only deterministic reports (standard charts and calculated tables driven by local JavaScript). The UI prompts the user that internet connectivity and AI permissions are required for strategic analysis.

##### 87.2.3 Revocation Capabilities

Consent is fully revocable. Users can navigate to the application settings under Privacy and AI Data Usage to toggle the permission off. Tapping the disable button takes immediate effect on all subsequent queries. Because the AI service does not retain data, no retroactive deletion requests are required for the external API.

#### 87.3 The Anonymization Pipeline (Pre-Transmission)

When an AI query is authorized, the application does not transmit raw transaction logs. Instead, it processes the data locally on the device through a three-step data stripping pipeline.

##### 87.3.1 Step 1: Data Stripping (PII Removal)

The system systematically filters out fields that could identify the farmer, their partners, specific animals, or individual transactions.

\* \*\*Vendor and Supplier Names:\*\* Explicit names (e.g., "Dr. Patel Veterinary" or "Ram Feed Store") are completely removed and replaced with generic placeholder tokens, such as a localized vendor identifier.

\* \*\*Transaction Identifiers:\*\* Specific database UUIDs and transaction IDs are redacted to prevent mapping back to local records.

\* \*\*Animal Links:\*\* Specific animal names and tag numbers (e.g., "Ganga (GJ-101)") are scrubbed and replaced with generic sequence markers like "Animal A".

\* \*\*Temporal Precision:\*\* Exact dates (e.g., "Nov 15, 2024") are reduced to a Month/Year format (e.g., "Month 11" or "Oct 2024") to prevent exact event correlation.

\* \*\*Media and Notes:\*\* All receipt photos, invoice images, and personal text notes attached to the transaction are excluded entirely to prevent accidental leaks of handwritten phone numbers or signatures. Payment methods (Cash/Bank) are also stripped.

##### 87.3.2 Step 2: Data Preservation & Formatting

Only the high-level structural data necessary for economic analysis is retained, allowing the AI to spot trends without identifying the entities involved.

\* \*\*Categorization:\*\* Broad hierarchical categories are preserved (e.g., "Veterinary Services" or "Feed and Fodder").

\* \*\*Amount Rounding (Anti-Fingerprinting):\*\* To prevent "re-identification attacks" based on highly specific transaction sums, exact amounts greater than a specific threshold (e.g., ₹10,000) are programmatically rounded to the nearest 100 before transmission. Small routine transactions retain their exact values to ensure ratio accuracy.

\* \*\*Frequency Classification:\*\* Transactions are grouped and classified as recurring or one-time events.

##### 87.3.3 Step 3: Aggregation Strategy

To comply with the strict token-reduction strategy required by the Zero-Cost architecture, the application compiles the scrubbed data into a highly compressed, lightweight summary object.

\* Rather than transmitting hundreds of individual scrubbed rows, the local JavaScript engine calculates period totals for income and expenses, categorical breakdown percentages, and monthly trend indicators.

\* The final transmitted payload is minimized to approximately 150-250 tokens, representing the macroscopic financial health of the farm rather than a ledger transcript.

#### 87.4 User Transparency Interface

To build and maintain user trust, the application provides radical transparency into the anonymization mechanics.

##### 87.4.1 "View What AI Sees" Diagnostic Modal

Within the privacy settings, users have access to a side-by-side comparison view.

\* \*\*Left Panel (Your Data):\*\* Displays the raw, local financial record exactly as it exists in the farmer's IndexedDB, complete with vendor names, exact dates, unrounded decimals, and attached notes.

\* \*\*Right Panel (Anonymized Payload):\*\* Displays the exact output payload that is transmitted to the cloud.

This real-time example generation provides concrete proof to the farmer that the system is honoring its privacy guarantees.

#### 87.5 Regulatory Compliance & Documentation

This framework aligns with international privacy-by-design principles and future-proofs the application for stringent data protection regulations.

\* \*\*Policy Integration:\*\* The application's Terms of Service and Privacy Policy contain an explicit section outlining AI Financial Analysis. It provides a data minimization guarantee and certifies a zero-PII transmission standard.

\* \*\*Data Retention Boundaries:\*\* The system guarantees a transient processing policy. The Gemini API processes the data entirely in-memory during the query execution and does not store the anonymized payload in any persistent logs, nor does it utilize user-specific farm data for subsequent model training.

\* \*\*Regional Alignment:\*\* The architecture strictly adheres to GDPR principles, including explicit consent, purpose limitation (data used strictly for requested financial insights), and the right to withdraw consent. It is built to align with Indian Data Protection (DPDP Act) standards, utilizing anonymization to safely navigate cross-border data transfer protections.

#### 87.6 Database Integration & Auditing

\* \*\*Schema Support:\*\* The core financial transaction schema includes an operational flag to mark transactions processed through the framework, and supports an optional field to store the generated anonymized summary for auditing purposes.

\* \*\*Activity Logging:\*\* When the user initiates a financial insight query, the application's audit logging system automatically records an event indicating that an AI analysis was requested and specifically notes that anonymized data was processed, ensuring an immutable record of the privacy action.

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 90. Genetic Performance Analysis

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* Advanced Analytics, AI Integration, & Lineage Tracking Engine

\*\*Architectural Role:\*\* Evaluates intergenerational livestock productivity to validate breeding strategies, calculate genetic gain or regression, and project lifetime economic value.

\*\*Dependencies:\*\* Animal Master System (Lineage Linking), Breeding Module (AI Records), Milk Recording System, AI Integration System (Gemini API), Client-Side Computation Engine.

---

#### 90.1 System Overview & Strategic Purpose

The Genetic Performance Analysis module is a sophisticated, AI-enhanced analytical tool designed to answer a fundamental farm management question: \*"Is my herd getting better?"\*. Moving beyond basic record-keeping, this module transforms isolated animal profiles into a connected genetic "Family Tree".

By comparing an offspring's production statistics directly against its mother's historical data at the same physiological stage, the system provides deterministic proof of genetic transmission and the true value of specific sire selections. It identifies whether the farm's breeding program is yielding improvements (genetic gain) or declining in productivity (genetic regression).

#### 90.2 Lineage Data Foundation (The Prerequisites)

Genetic Performance Analysis relies entirely on the structural integrity of the farm's lineage mapping. The database utilizes an Adjacency List hierarchy, linking animals via specific pointer fields (`mother\_id` and `father\_id`).

##### 90.2.1 Automatic Binding ("Zero-Effort" Links)

\* \*\*Instantiation:\*\* When a Calving Record is successfully saved, the system automatically creates the new calf's profile.

\* \*\*Foreign Key Assignment:\*\* The system instantly populates the calf's `mother\_id` (from the calving dam) and `father\_id` (pulled automatically from the linked Artificial Insemination record).

\* \*\*Integrity Enforcement:\*\* A "Deletion Defense" mechanism blocks users from deleting a mother if she possesses linked offspring, forcing an "Archive" (Sold/Deceased) status instead to preserve the genetic history required for analysis.

##### 90.2.2 Tappable Ancestry UI

\* The "Mother" and "Father" fields on the Individual Animal Profile (Card 3: Basic Information) act as deep, tappable links navigating the user seamlessly through the genetic tree.

#### 90.3 Analytical Architecture & Data Assembly

To avoid AI hallucinations and adhere to the "Deterministic Math" principle, all performance metrics are pre-calculated by the local JavaScript client before being passed to the Gemini API for interpretation.

##### 90.3.1 Dam vs. Daughter Performance Matrix

The system extracts and aligns specific production windows to ensure a biologically accurate comparison:

\* \*\*Data Assembly:\*\* The module extracts the Daughter's Average Daily Yield (e.g., over the first 90 days or the projected 305-day yield) and compares it against the Mother's Average Daily Yield from the exact same stage of \*her first lactation\*.

\* \*\*Metric Calculation:\*\* The client-side engine calculates the percentage difference in yield mathematically (e.g., \$+15\\%\$ or \$-5\\%\$) prior to AI injection.

##### 90.3.2 Sire Performance Benchmarking

The module evaluates the efficacy of the chosen bull genetics across the entire farm.

\* \*\*Aggregation:\*\* The system groups conception rates and female offspring yields by `sire\_name` or `semen\_company`.

\* \*\*Insight Generation:\*\* This allows the system to generate actionable intelligence, such as \*"Bulls from 'ABS Gir' are producing 20% higher yielding daughters than 'Local Bull'"\*.

#### 90.4 AI Integration (Gemini Execution Pipeline)

The generative AI layer serves as the interpretive analyst, synthesizing the deterministic mathematical payload into clear, strategic advice for the farmer.

##### 90.4.1 Payload Injection & Prompt Engineering

\* \*\*Trigger:\*\* The analysis is triggered when a user taps the "Genetic Performance Analysis" button located at the bottom of the Offspring List (Card 6).

\* \*\*Prompt Structure:\*\* The client sends an engineered payload: \*"Compare milk production of Daughter (12.5L avg) vs Mother (10.0L avg). Calculate percentage improvement and assess if the Sire (Bull ID: Gir-105) provided genetic gain."\*.

\* \*\*AI Output Format:\*\* The Gemini API returns a structured, natural-language narrative.

\* \*Positive Example:\* "Daughter (+15% Yield). Keep using this Sire.". "Genetic Gain: +25%. The sire 'Gir-105' has successfully improved milk traits.".

\* \*Negative Example:\* "Daughter (-5% Yield). Change Bull genetics.". "Genetic Regression. Check Sire choice.".

##### 90.4.2 Value Projection & Breeding Strategy

Beyond historical comparison, the AI projects future economic returns.

\* \*\*Lifetime Value Estimation:\*\* If offspring demonstrate stable production trends, the system projects their lifetime value (e.g., estimating returns if both offspring complete 3 lactations at current levels, outputting \*"Estimated lifetime value: ₹4.5 - 5.2 lakhs each"\* ).

\* \*\*Strategic Recommendations:\*\* Concludes with direct breeding advice, such as \*"Recommend breeding Ganga again (if physically capable) - proven genetic line"\*.

#### 90.5 User Interface (UI) Implementation

\* \*\*Location:\*\* Integrated within \*\*Card 6: Offspring\*\* on the Individual Animal Profile (Screen 3).

\* \*\*Visibility:\*\* The card displays a summary of offspring gender breakdowns and performance notes (e.g., "Consistently produces healthy calves").

\* \*\*Interaction:\*\* The dedicated "\[Genetic Performance Analysis\]" button executes the RAG pipeline. The resulting AI-generated insights are displayed within an expanding UI container underneath the offspring list, styled distinctively (e.g., with purple/blue AI indicators) to denote interpretive AI content.

## Prompt:

### APPLICATION TECHNICAL SPECIFICATION DOCUMENT

\*\*Project:\*\* Dairy Sathi Native Android & PWA

\*\*Module:\*\* 91. User-Defined Custom Groups (Group Management System)

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

---

#### 1. SYSTEM OVERVIEW & OBJECTIVES

\*\*1.1 Architectural Role\*\*

The User-Defined Custom Groups module (also designated as the Group Management System) acts as a logical organization and batch processing layer within the Dairy Sathi application. It serves as an intermediate classification layer bridging individual animal entities and farm-level aggregation. While biological production statuses (e.g., Milking, Dry, Pregnant) are deterministic and automated, groups are operationally defined and manually assigned to reflect physical realities.

\*\*1.2 Core Objectives\*\*

\* \*\*Operational Segmentation:\*\* Empowers farmers to isolate specific subsets of their herd based on physical layout or daily management needs (e.g., "Feeding Group A", "Barn A").

\* \*\*Batch Processing Target:\*\* Serves as the primary filtering selector for executing bulk actions, such as applying a batch deworming record to a specific "Heifer Group".

\* \*\*Reporting Granularity:\*\* Enables detailed financial and production analysis segmented by group, allowing farmers to identify high-performing cohorts within the herd.

\* \*\*Hybrid Taxonomy:\*\* Supports a seamless blend of immutable system preset suggestions and fully mutable user-defined custom groups.

---

#### 2. GROUP TAXONOMY & CLASSIFICATION LOGIC

The application categorizes groups into three distinct tiers to balance structured best practices with absolute farmer flexibility.

\*\*2.1 Tier 1: System Presets (Immutable Suggestions)\*\*

These groups are hardcoded into the application logic as "Smart Defaults". They are not automatically assigned but are immediately available as quick-select options during animal onboarding and data entry.

\* \*\*Milking Group:\*\* Suggested for animals where `production\_status = 'Milking'`.

\* \*\*Dry Group:\*\* Suggested for pregnant or resting animals where `production\_status = 'Dry'`.

\* \*\*Heifer Group:\*\* Suggested for young pre-calving females aged 13 months and older.

\* \*\*Calf Group:\*\* Suggested for young stock aged 0-12 months with `age\_category = 'Calf'`.

\* \*\*Bull Group:\*\* Suggested for breeding males where `gender = 'Male'`.

\*\*2.2 Tier 2: Operational Presets (Mutable)\*\*

These standard operational groups are provided by default upon farm initialization but can be freely renamed or deleted by the user.

\* \*\*Hospital / Sick Bay:\*\* Designated for animals actively undergoing medical treatment or quarantine.

\* \*\*Special Care:\*\* Designated for elderly livestock or animals requiring targeted nutritional interventions.

\* \*\*Quarantine:\*\* Used to isolate newly purchased animals during their observation grace period.

\*\*2.3 Tier 3: User Custom Groups\*\*

Farmers possess the capability to create an unlimited number of custom groups tailored to their unique physical farm layouts or specific management styles (e.g., "North Shed", "High Yielders", "Batch Oct-2025").

---

#### 3. DATA MODEL & PERSISTENCE ARCHITECTURE

To ensure high-performance filtering and maintain the offline-first schema simplicity, the system utilizes a hybrid storage and denormalization approach.

\*\*3.1 Animal Record Assignment (Denormalized String)\*\*

On the individual animal record level, the group assignment is denormalized and stored as a direct string parameter. This strategy guarantees high-performance list filtering without necessitating complex database joins.

\* \*\*Table Target:\*\* `animals`.

\* \*\*Target Field:\*\* `group\_assignment`.

\* \*\*Data Type:\*\* String (Nullable).

\* \*\*Indexing:\*\* Utilizes a Compound Index (`farmer\_id` + `group\_assignment`) to ensure rapid querying.

\*\*3.2 Group Definitions & Metadata Storage\*\*

The master list of available groups is stored within the farm's metadata payload to guarantee synchronization and consistency across all dropdown menus across devices.

\* \*\*Table Target:\*\* `farmers`.

\* \*\*Target Field:\*\* `custom\_groups\_list`.

\* \*\*Data Type:\*\* `Array<String>`.

\* \*\*Default Initialization Payload:\*\* `\['Milking Group', 'Dry Group', 'Heifer Group', 'Calf Group', 'Bull Group', 'Hospital'\]`.

\* \*\*Synchronization Strategy:\*\* Managed via Firebase background sync to ensure identical dropdown populations on all authenticated user devices.

\* \*\*Extended Metadata (Alternative Architecture Option):\*\* A dedicated `groups` table in IndexedDB may also be utilized to map rich metadata, possessing fields such as `group\_id` (UUID), `name` (String), `color` (Hex Code), and an `animal\_ids` array.

---

#### 4. USER INTERFACE & INTERACTION SPECIFICATIONS

\*\*4.1 Form Assignment Mechanics\*\*

Group assignment occurs within Section 4 (Current Status & Group) of the "Add New Animal" and "Edit Profile" forms.

\* \*\*UI Component:\*\* Searchable Dropdown (Combobox).

\* \*\*Behavior:\*\* The component renders the dynamic list mapped from `custom\_groups\_list`.

\* \*\*"Create New" Flow:\*\* If a user types a non-existent group name (e.g., 'Barn B'), the system dynamically prompts: \*"Create new group 'Barn B'?"\*. Upon user confirmation, the string is assigned to the animal record, appended to the `custom\_groups\_list` array locally, and immediately queued for Firebase synchronization.

\*\*4.2 Visual Representation (Chips/Badges)\*\*

Group affiliations are visually surfaced on the Individual Animal Profile (within the Key Stats Grid) and on Animal List Cards.

\* \*\*Visual Form:\*\* Rendered as a pill-shaped chip component.

\* \*\*Styling Specs:\*\* The background utilizes the surface color (#F3F4F6 or gray-100), primary text color (#1F2937 or gray-800), and incorporates a tiny `Users` icon from the Lucide library.

\* \*\*Interaction Routing:\*\* Tapping a group chip directly from an animal profile functions as a deep link, routing the user to the master Animal List pre-filtered exclusively to that specific group.

\*\*4.3 Group Management Dashboard\*\*

A dedicated management screen is accessible via `Settings > Farm Profile > Manage Groups` or the `/groups` route.

\* \*\*List View:\*\* Renders all active groups alongside real-time counts of animals currently assigned to each cohort.

\* \*\*Creation/Editing Modal:\*\* Features a text input field (Maximum 20 characters) and a Color Picker offering 8 distinct, high-contrast palette presets (Blue, Green, Red, Orange, Purple, Teal, Grey, Brown).

\* \*\*Renaming Logic:\*\* Modifying a group name triggers a batch update operation that systematically overwrites the `group\_assignment` string across all affected animal records simultaneously.

\* \*\*Deletion Logic:\*\* Deleting a group prompts validation logic. If animals are presently assigned, the UI triggers a modal asking: \*"Reassign 5 animals to \[Select Group\] or set to Unassigned?"\*.

---

#### 5. BATCH & BULK OPERATIONS INTEGRATION

The Group Management System is the foundational pillar facilitating rapid batch operations.

\*\*5.1 Bulk Assignment Routing\*\*

Located within the Animal List's long-press selection mode.

1. The user selects multiple animals via rendered checkboxes.

2. The Action Toolbar surfaces at the viewport bottom.

3. The user taps \*\*"Assign Group"\*\*, opening the Group Dropdown modal.

4. The final selection overwrites the `group\_assignment` value for all targeted `animal\_id` parameters in a single, atomic IndexedDB batch write.

\*\*5.2 Operational Module Usage\*\*

\* \*\*List Filtering:\*\* The Animal List's slide-over filter panel includes a dedicated "Groups" parameter. Selecting a group instantly filters the active list view.

\* \*\*Batch Medical Events:\*\* When initiating a Batch Vaccination or Deworming operation, the user can select a target (e.g., "Apply to Group: Shed A") to instantly pre-fill the medical administration roster.

\* \*\*Financial & Production Reporting:\*\* The reporting engine permits segmentation by group, enabling comparative analysis (e.g., "Compare Milk Yield: Shed A vs. Shed B").

---

#### 6. LOGIC, CONSTRAINTS & VALIDATION RULES

\*\*6.1 Conflict Logic & Exclusivity\*\*

\* \*\*Status Agnostic:\*\* The system enforces \*\*NO\*\* hard validation blocks demanding alignment between an animal's Biological Status and its Operational Group. For example, an actively milking cow can be assigned to the "Hospital Group". This accounts for operational realities deviating from biological perfection.

\* \*\*Single Assignment Constraint:\*\* To maintain UI simplicity and robust mobile performance, the current architectural iteration restricts animals to a \*\*Single Group Assignment\*\* (One animal = One Group).

\*\*6.2 Soft Deletion Handling\*\*

If a user deletes a group from the master `custom\_groups\_list`, any animals holding that string value retain it until they are manually updated. However, the deleted group is instantly removed from all "Assign New" dropdown menus to prevent any future assignments to the deprecated category.

\*\*6.3 Activity Synchronization & Audit Trails\*\*

\* \*\*Logging:\*\* All group creation or renaming events are captured by the Activity Log (e.g., \*"Group 'Heifers 2024' created by Device A"\*).

\* \*\*Conflict Resolution:\*\* Governed by the "Device-Aware Last-Write-Wins" algorithm. If Device A renames a group while Device B simultaneously deletes it offline, the system evaluates the synchronization timestamps to determine the final state of the `farmers` metadata document.

---

#### 7. ACCESSIBILITY & LOCALIZATION (A11Y/I18N)

\* \*\*Translation Mapping:\*\* All Tier 1 System Presets (e.g., Milking, Dry) are fully translated into Gujarati, Hindi, and English utilizing mapped `i18n` keys.

\* \*\*Custom Input Support:\*\* User-defined custom groups are persisted and rendered exactly as the user inputs them. The system explicitly supports mixed-script typing, enabling farmers to construct group names directly in regional languages (e.g., "ઉત્તર શેડ" in Gujarati).

\* \*\*Touch Targets:\*\* All group chips and interactive assignment components enforce the "Field-First" \*\*44x44px minimum touch target size\*\* standard to guarantee ease of selection by gloved hands in agricultural environments.

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 92. Data Reconciliation System (Individual vs Farm Milk)

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* Data Integrity & Analytics Engine

\*\*Architectural Role:\*\* Acts as the computational "Truth Check" layer, cross-referencing aggregate farm-level financial data (Tier 1) against granular biological production data (Tier 2) to detect anomalies, measurement errors, and operational leakage.

\*\*Dependencies:\*\* Bi-Monthly Milk Recording System (`production\_records`), Individual Milk Tracking System (`individual\_milk\_records`), Alert Engine, Dashboard Module, Client-Side Computation Engine.

---

#### 92.1 System Overview & Strategic Purpose

The Data Reconciliation System addresses a universal challenge in small-to-medium dairy farming: \*\*The "Bucket vs. Tank" Problem\*\*. In operational reality, the sum of individual cows' daily milk recordings (measured via buckets or visual estimation) rarely matches the exact volume recorded on the cooperative's dairy payment slip (the bulk tank).

To maintain both financial accuracy and genetic tracking without corrupting either dataset, Dairy Sathi employs a dual-tiered architecture:

\* \*\*Tier 1 (Farm-Level / Cooperative Slip):\*\* Represents the "Financial Truth." This data is anchored by verified sales receipts and estimated consumption.

\* \*\*Tier 2 (Individual Animal Tracking):\*\* Represents the "Biological Truth." This data is used to track an individual animal's genetic potential and plot lactation curves.

The Data Reconciliation System sits between these two tiers. It dynamically calculates the variance between them, applying algorithmic extrapolation for missing days, and triggers specific UI indicators to alert the farmer of data entry errors, unrecorded home consumption, or potential milk theft.

---

#### 92.2 Computational Logic & Extrapolation Engine

Because Individual Milk Tracking (Tier 2) is an optional, advanced feature, farmers may not record every cow every single day. The system must account for sparse data when running reconciliation against the 15-day Bi-Monthly cooperative cycles.

##### 92.2.1 Data Retrieval & Extrapolation Formula

The system computes the variance using a deterministic client-side JavaScript calculation.

1. \*\*Define Tier 1 Baseline (B):\*\* The system queries the `production\_records` table for the specific bi-monthly period (e.g., Nov 1 - 15) and retrieves the calculated Total Production using the Sold-First Allocation method:

`B = Milk Sold + Calf Feed + Home Use + Waste`.

2. \*\*Define Tier 2 Aggregate (A):\*\* The system queries the `individual\_milk\_records` table for all entries within the exact same date range.

3. \*\*Extrapolation for Partial Data:\*\* If the farmer records individual data sporadically (e.g., only 2 days a week), the system extrapolates those ratios to the full 15-day period to establish a comparable volume.

\* \*Calculation:\* The system calculates the average daily yield for the recorded days across the herd and multiplies it by the total days in the period (e.g., 15).

4. \*\*Variance Calculation:\*\* The absolute percentage difference is derived from comparing the extrapolated Tier 2 aggregate (A) against the Tier 1 baseline (B).

---

#### 92.3 Variance Thresholds & Status Indicators

Based on the calculated variance, the system triggers distinct visual indicators and contextual messages to guide the user. The logic uses a strict "Traffic Light" taxonomy.

##### 92.3.1 Green Checkmark: Match (< 5% Variance)

\* \*\*Condition:\*\* Extrapolated sum of individual records matches the cooperative total within a 5% margin of error.

\* \*\*Confidence Rating:\*\* High reliability.

\* \*\*UI Message:\*\* \*"Individual tracking matches cooperative data (±5%)"\*.

\* \*\*System Action:\*\* No further action required. The data is deemed excellent.

##### 92.3.2 Yellow Warning: Moderate Difference (5% – 15% Variance)

\* \*\*Condition:\*\* Extrapolated sum deviates between 5% and 15%.

\* \*\*Confidence Rating:\*\* Acceptable.

\* \*\*UI Message:\*\* \*"Individual tracking differs from cooperative by \[X\]%. This is normal due to: Not all days recorded, Home milk consumption not tracked, Measurement differences."\*.

\* \*\*System Action:\*\* Acts as an educational nudge, acknowledging that bucket measurement errors and sparse recording naturally cause minor discrepancies.

##### 92.3.3 Orange Alert: Significant Difference (> 15% Variance)

\* \*\*Condition:\*\* Variance exceeds the 15% threshold.

\* \*\*Confidence Rating:\*\* Low reliability / Anomaly detected.

\* \*\*UI Message:\*\* \*"Significant difference detected. Please review: Individual tracking: \[X\] liters, Cooperative total: \[Y\] liters, Difference: \[Z\] liters (\[%\])"\*.

\* \*\*Contextual Diagnostic Prompt:\*\* The system lists probable causes for the discrepancy:

\* Many days not recorded.

\* Milk consumed at home not tracked.

\* Milk sold elsewhere not recorded.

\* Data entry errors.

\* Theft or unrecorded spillage/leakage.

\* \*\*Actionable UI Workflow:\*\* A mandatory \*\*\[Add Note to Explain\]\*\* button is rendered, prompting the user to document the reason (e.g., "Calves drank extra milk today") to maintain audit trail integrity.

---

#### 92.4 Proactive Analytics & Reporting Integration

The output of the Data Reconciliation System dynamically informs the broader reporting and analytics modules of the application.

##### 92.4.1 Display Locations

The reconciliation status and variance badges are selectively displayed to avoid alert fatigue, appearing only where contextually relevant:

1. \*\*Bi-Monthly Milk Record Detail View:\*\* Displayed at the bottom of the aggregate record for direct comparison.

2. \*\*Milk Production Reports:\*\* Integrated into the overarching production analytics views.

3. \*\*Farm Dashboard:\*\* The Orange Alert (>15% variance) is escalated to the primary Dashboard's "Alerts & Reminders" feed as a Data Quality Alert, ensuring the farmer immediately sees potential theft or gross measurement errors.

##### 92.4.2 Yield Adjustment for Financial Reports

To ensure financial reports (e.g., Per-Animal Profitability) are perfectly accurate despite individual measurement errors, the system applies a proportional adjustment.

\* \*\*Logic:\*\* If the sum of individual tracking equals 100L but the verified Cooperative Sales Record (Tier 1) equals 90L, the system algorithmically adjusts each animal's "Effective Yield" down by -10% for the purpose of financial analytics. This guarantees that the sum of the individual cows' profitability never exceeds the actual cash deposited in the farmer's bank account.

## Prompt:

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

\*\*Module:\*\* 93. Schema Versioning System

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* Data Integrity & Core Infrastructure

\*\*Architectural Role:\*\* Manages the controlled evolution, safe migration, and backward/forward compatibility of the local offline-first database (IndexedDB) without relying on server-side transformations.

\*\*Dependencies:\*\* IndexedDB (Dexie.js), App Metadata Table, Service Worker, Cloud Firestore, Firebase Crashlytics.

---

#### 93.1 System Overview & Architectural Strategy

The Schema Versioning System is designed to handle database structural updates completely on the client side, ensuring that the offline-first application can evolve without risking data loss or corruption. Since data is primarily stored on thousands of offline devices, the application code acts as its own Database Administrator, detecting legacy schema formats and automatically upgrading them upon app launch. The system guarantees "Zero Data Loss" via mandatory pre-flight backups and autonomous rollback capabilities.

#### 93.2 Semantic Versioning Architecture

To ensure predictable stability, the local IndexedDB structure employs a strict Semantic Versioning (SemVer) framework, entirely independent of the main application build version.

##### 93.2.1 Version Format (SCHEMA\_MAJOR.MINOR.PATCH)

\* \*\*MAJOR (e.g., v3.0.0, v4.0.0):\*\* Incremented for \*\*Breaking Changes\*\*. This includes dropping tables, restructuring critical foreign key relationships, or altering core data types. Major updates trigger a "Blocking Migration" modal, rendering the app unusable until the process is securely finished.

\* \*\*MINOR (e.g., v3.1.0, v3.2.0):\*\* Incremented for \*\*Additive or Transformative Changes\*\*. Triggers include adding new tables, appending columns with default values, or defining new compound indexes. These migrations run silently in the background or with a brief "Optimizing database" progress bar.

\* \*\*PATCH (e.g., v3.2.1):\*\* Incremented for \*\*Non-Structural Changes\*\*. This covers adjustments to validation constraints, rule refinements, or default value modifications, executing instantly without user visibility.

##### 93.2.2 Version Storage Locations (Source of Truth)

To prevent schema drift and manage compatibility, the current schema version (presently `v3.2.0`) is synchronized across three distinct locations:

1. \*\*Local Persistence:\*\* Stored within the `app\_metadata` table in IndexedDB (e.g., `{ key: 'schema\_version', value: '3.2.0' }`).

2. \*\*Cloud Profile:\*\* Mirrored in the `farmers/{farmer\_id}` document within Firestore to enable fleet-wide migration tracking.

3. \*\*Application Logic:\*\* Cached by the Service Worker to perform offline version validation before rendering the UI.

#### 93.3 Migration File Structure

Migrations are encapsulated as atomic, strictly ordered, and reversible modules.

##### 93.3.1 Naming Convention

Files follow a deterministic naming structure: `v\[FROM\_VERSION\]\_to\_v\[TO\_VERSION\]\_\[DESCRIPTION\].js` (e.g., `v3.1.0\_to\_v3.2.0\_normalize\_milk\_records.js`).

##### 93.3.2 Script Components

Each migration script must export a standardized interface:

1. \*\*Metadata:\*\* Defines version origin/target, creation date, author, and estimated duration per 1,000 records.

2. \*\*Up Function:\*\* Executes the forward data transformation logic, written to be idempotent.

3. \*\*Down Function:\*\* Provides the exact rollback logic to reverse the schema changes if post-migration validation fails.

4. \*\*Validation Function:\*\* Executes post-migration integrity checks (e.g., ensuring source row counts match destination row counts after a table split).

5. \*\*Dry Run Mode:\*\* Enables the migration to execute in-memory against a cloned dataset to verify logic without committing to IndexedDB.

#### 93.4 Typology of Migrations

The system categorizes database schema changes into four distinct operational strategies:

\* \*\*Type A: Additive (MINOR):\*\* Adds new columns (with default values) or tables without data transformation. Carries zero data loss risk and executes seamlessly in the background.

\* \*\*Type B: Transformative (MINOR/MAJOR):\*\* Restructures existing data safely, such as splitting an old table into two new normalized tables. Requires a blocking progress bar.

\* \*\*Type C: Optimization/Removal (MINOR):\*\* Deprecates legacy fields or shifts field logic entirely to client-side computation (e.g., removing static alert status fields).

\* \*\*Type D: Breaking (MAJOR):\*\* Demands complete data restructuring, requiring a mandatory pre-migration backup and displaying an un-dismissible "Important Update - Preparing your data" UI overlay.

#### 93.5 Automatic Migration Workflow

The migration engine is designed to be autonomous and self-healing.

1. \*\*Detection & Trigger:\*\* Upon application launch, the system checks if the local `app\_metadata.schema\_version` is older than the hardcoded `CURRENT\_SCHEMA\_VERSION` in the application code. If a mismatch exists, rendering is blocked.

2. \*\*Pre-Flight Safety Check:\*\* The system verifies sufficient local device storage (minimum 2x total data size) and checks that battery levels exceed 20% or the device is charging.

3. \*\*Auto-Backup:\*\* A complete, mandatory JSON export backup (`pre\_migration\_v\[X\].json`) is generated silently before any logic is applied.

4. \*\*Sequential Execution:\*\* Migration scripts are executed strictly in order (e.g., 3.0.0 to 3.1.0, then 3.1.0 to 3.2.0) using transactional, atomic commits.

5. \*\*Post-Migration Validation:\*\* The system verifies referential integrity (checking for orphaned data) and ensures search indexes (MiniSearch) are rebuilt successfully.

6. \*\*Finalization:\*\* The `schema\_version` is updated, affected records are queued for cloud synchronization (`migration\_pending\_sync`), and temporary files are purged.

#### 93.6 Emergency Rollback & Disaster Recovery

To protect against catastrophic failures (e.g., device power loss during migration), the system utilizes automatic rollback safety nets.

\* \*\*Failure Detection:\*\* Rollbacks are triggered instantly by script execution errors, failing validation counts, or migration timeouts exceeding 5 minutes.

\* \*\*Rollback Protocol:\*\* The transaction aborts, all sync operations are paused, and the "Down" functions are executed. If the "Down" functions fail, the system restores the database using the `pre\_migration\_v\[X\].json` backup.

\* \*\*User Feedback & Logging:\*\* The application reloads in "Safe Mode", displays "Update failed. Restored to previous version", and dispatches a detailed error report to Firebase Crashlytics for administrative review.

#### 93.7 App-Schema Compatibility Matrix

The system enforces backward compatibility with safeguards against forward-schema corruption.

\* \*\*Graceful Degradation:\*\* An older application bundle encountering a newer database schema will immediately block usage, prompting the user with "Please update app to latest version" to prevent data corruption.

\* \*\*Forward Compatibility:\*\* A newer application version can read older databases and will immediately invoke the automated migration pipeline.

\* \*\*Backup Restoration:\*\* If a farmer restores a backup from an older version, the system performs a version check and silently executes the required migration scripts on the JSON payload \*before\* committing it to the active IndexedDB state.

#### 93.8 Quality Assurance & Documentation Standards

\* \*\*Testing Protocols:\*\* Migrations are treated as high-risk deployments. They undergo rigorous testing including Unit testing for Up/Down logic, Integration testing on sample payloads, Performance testing on sets of 10,000+ records, and "Battery Die" simulations to verify rollback capabilities.

\* \*\*Centralized Registry:\*\* The design mandates a centralized Schema Registry (`/docs/database/schema\_versions/`) holding version definitions, ER Diagrams, and comprehensive change logs grading the complexity of every database mutation.

## Prompt:

### APPLICATION TECHNICAL SPECIFICATION DOCUMENT

\*\*Project:\*\* Dairy Sathi Native Android & PWA

\*\*Module:\*\* 94. Conflict Resolution User Interface

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* Core Data Integrity & UI Modals

\*\*Architectural Role:\*\* Acts as the manual merge tooling and safety net for the offline-first synchronization engine, enabling users to explicitly adjudicate critical data collisions that bypass automated Last-Write-Wins (LWW) logic.

\*\*Dependencies:\*\* Device-Aware Sync Engine, IndexedDB (Dexie.js) / Room Database, Data Health ViewModel, Single-User Multi-Device Access Model.

---

#### 94.1 System Overview & Strategic Purpose

The Conflict Resolution User Interface, internally designated as "The Courtroom," represents a critical intervention layer within the application's offline-first architecture. Because the Dairy Sathi system utilizes a Single-User, Multi-Device framework (e.g., a farmer utilizing a smartphone in the field and a tablet at home), concurrent offline edits to the exact same database record are inevitable.

While the Adaptive Sync Strategy seamlessly auto-merges 95% of non-destructive updates (e.g., appending notes) utilizing a field-level Last-Write-Wins (LWW) algorithm, it explicitly traps critical biological and financial data overlaps. When two devices submit conflicting truths for a high-stakes field, the backend halts the automated overwrite to prevent database corruption. The Conflict Resolution UI surfaces these trapped operations, providing a granular, split-screen comparison that empowers the farmer to make the final determination before data is committed to the cloud.

---

#### 94.2 Trigger Conditions & Synchronization Logic

The module does not arbitrarily flag all simultaneous edits; it strictly filters for high-risk data collisions based on chronological metadata.

\* \*\*Trigger Mechanism:\*\* The interface is invoked when the synchronization engine detects concurrent edits to the exact same Record ID originating from two separate offline devices (Device A and Device B) involving \*\*Critical Fields\*\*.

\* \*\*Targeted Critical Fields:\*\* Manual adjudication is strictly required for Animal Status changes (e.g., one device logging "Sold" while another logs "Deceased"), Financial Transaction amounts (e.g., logging ₹500 vs. ₹5,000), Breeding Outcomes (e.g., conflicting Pregnancy Detection test results), and Health Severity levels.

\* \*\*Dual-Timestamp Evaluation:\*\* To accurately present the timeline of the clash, the interface ignores local device clocks, relying entirely on the `server\_normalized\_at` (UTC) timestamp to determine chronological order and render the events securely.

---

#### 94.3 Local Data Structure (`sync\_conflicts\_queue`)

To ensure that blocked synchronization tasks do not halt the rest of the FIFO sync queue, conflicting entries are quarantined locally.

\* \*\*Storage Location:\*\* A dedicated local table titled `sync\_conflicts\_queue` acts as the holding area.

\* \*\*Schema Parameters:\*\* The queue stores the `id` (Primary Key), `table\_name` (e.g., 'animals', 'transactions'), the target `record\_uuid`, a complete `local\_version\_json` snapshot representing the current device state, a `remote\_version\_json` snapshot representing the incoming server state, and a JSON Array mapping the exact `conflict\_fields` (e.g., `\['status', 'price'\]`).

\* \*\*Temporal Tracking:\*\* Records track `detected\_at` and a `deadline\_at` timestamp to manage auto-resolution escalation.

---

#### 94.4 The Conflict Dialog (Modal Interface)

When the user accesses the application and unresolved conflicts exist, the system presents a blocking modal interface to compel review.

##### 94.4.1 Header Anatomy

\* \*\*Primary Identification:\*\* The header prominently displays the text "Sync Conflict Detected" accompanied by a yellow warning triangle icon (⚠️).

\* \*\*Instructional Subtitle:\*\* Reads, "The same record was edited on two devices while offline.".

\* \*\*Context Bar:\*\* Explicitly identifies the subject in dispute (e.g., "Animal: Ganga (GJ-101)" or "Transaction: Feed Purchase ₹5,000").

##### 94.4.2 Split-Screen Comparison (Two-Column Layout)

The core viewport leverages a split-screen design to map differences side-by-side.

\* \*\*Left Column (Local):\*\* Titled "Your Changes (Current Device)" or "On this Device". Includes a dynamic device badge (e.g., "Phone") and the relative `server\_normalized\_at` timestamp (e.g., "Dec 3, 2:45 PM").

\* \*\*Right Column (Remote):\*\* Titled "Other Changes (Conflicting Device)" or "On Server". Includes the conflicting device badge (e.g., "Tablet") and its respective timestamp.

##### 94.4.3 Visual Highlighting Protocol

To draw immediate attention, a strict background color-coding matrix is applied to the comparison rows:

\* \*\*Yellow Background:\*\* Denotes \*\*Conflicting Values\*\* where fields differ and manual human selection is strictly required (e.g., Status: "Active" vs. "Sold").

\* \*\*Red Background:\*\* Indicates a \*\*Direct Clash\*\* where the exact same field was mutated to entirely different values simultaneously. Furthermore, red text explicitly calls out the conflicting strings.

\* \*\*White/Gray Background:\*\* Used for identical or non-conflicting background data to provide surrounding context without causing visual fatigue.

---

#### 94.5 Field-Level Resolution Controls

The interface avoids forcing users to unilaterally overwrite entire documents ("Winner Takes All"), instead offering granular, field-by-field intervention.

##### 94.5.1 Type A: Critical Fields (Manual Pick)

\* \*\*Target Scope:\*\* Status, Pregnancy Result, Transaction Amount.

\* \*\*Interaction:\*\* Driven by Radio Buttons positioned next to the values (e.g., `○ Keep "Sold" (Phone)` vs. `○ Keep "Active" (Tablet)`).

\* \*\*Feedback:\*\* An instructional help text reads, "These status values conflict. Choose which one is correct". The actively selected option highlights the row entirely in \*\*Blue\*\* or renders a \*\*Green Checkmark\*\* next to the selected side. Tapping a value directly moves the active selection.

##### 94.5.2 Type B: Mergeable Fields (Auto-Merge)

\* \*\*Target Scope:\*\* Notes, Photo Arrays, Tag Arrays.

\* \*\*Interaction:\*\* Driven by Checkboxes. The system defaults to checked for items like \*\*"☑ Merge both notes with timestamps"\*\*.

\* \*\*Preview Generation:\*\* The UI generates a real-time combined preview indicating how the data will merge (e.g., "Sold \[Phone 2:45 PM\] Added Vax \[Tablet 3:10 PM\]").

---

#### 94.6 Resolution Actions & Execution Logic

The footer of the modal dictates the final commit mechanics.

\* \*\*Primary Action - \[Merge Both\] (Solid Blue Button):\*\* Applies the granular user radio selections and executes the auto-merge algorithms for compatible string/array fields.

\* \*\*Secondary Action - \[Keep Mine\] (Gray Button):\*\* Discards the remote server data completely, overwriting the cloud state with the local snapshot. Requires a double-tap confirmation prompt ("Are you sure? Data will be lost") to prevent accidental erasure.

\* \*\*Secondary Action - \[Keep Theirs\] (Gray Button):\*\* Discards the local device changes completely, importing the remote server truth. Requires identical double-tap confirmation.

\* \*\*Deferral Action - \[Review Later\] (Text Link):\*\* Allows the user to bypass the modal without making a decision, routing the trapped operation directly to the Manual Review Queue and unblocking their immediate workflow.

\*\*Execution Pipeline (The Merge Executor):\*\*

When a selection is finalized, the client generates the `Final\_Record` by cloning the local snapshot, overwrites it with any attributes explicitly selected as "REMOTE", updates the `updated\_at` parameter, commits it to the local IndexedDB, pushes the new canonical truth to the Firebase server, and executes a cleanup operation to purge the entry from the `sync\_conflicts\_queue`.

---

#### 94.7 Manual Review Queue System

Conflicts deferred via the \[Review Later\] action are routed to a dedicated administrative dashboard to ensure they are not forgotten.

\* \*\*Location:\*\* Accessible via `Settings > Data Health > Sync Conflicts`.

\* \*\*Queue Display Interface:\*\* Lists items color-coded by urgency (e.g., "Conflict: Cow 'Ganga' - Status Mismatch - Auto-resolve in 28 days"). Includes dynamic count badges and sorting dropdowns (Newest/Oldest/Severity).

\* \*\*Escalation Timeline:\*\*

\* \*\*Day 0:\*\* A transient dashboard banner states, "1 conflict needs review".

\* \*\*Day 7 (Critical Checkpoint):\*\* Escalates to a Red Notification badge. The affected operational record becomes \*\*Locked\*\* across the application to prevent cascading data contamination (e.g., logging milk against a cow whose 'Dead vs Alive' status is disputed).

\* \*\*Day 30 (Auto-Resolution):\*\* If ignored for thirty consecutive days, the system executes an automated stalemate protocol, forcing resolution using the strict Last-Write-Wins (LWW) timestamp rule and permanently logging the event in the audit trail as `auto\_resolved\_abandoned`.

## Prompt:

### APPLICATION TECHNICAL SPECIFICATION DOCUMENT

\*\*Project:\*\* Dairy Sathi Native Android & PWA

\*\*Module:\*\* 96. Interaction Patterns & Gestures

\*\*Version Baseline:\*\* V11.4.6 (Production Ready)

\*\*Component Type:\*\* UI/UX Interaction Framework & Global Behaviors

\*\*Architectural Role:\*\* Dictates the standardized physical interaction models, gesture logic, touch ergonomics, and motion parameters to ensure consistent, highly responsive, and error-proof usability in harsh agricultural environments.

\*\*Dependencies:\*\* Jetpack Compose Gestures / React UseGesture, Haptic Feedback API, Intersection Observer (Virtualization), OS-Level Accessibility Settings.

---

#### 96.1 System Overview & "Field-First" Philosophy

The Interaction Patterns & Gestures module acts as the kinesthetic nervous system of the Dairy Sathi application. Traditional digital interaction models presume a seated user with fine motor control. The "Field-First" interaction architecture assumes the user is standing, potentially holding a restless animal or bucket with one hand, wearing work gloves, or operating in direct sunlight.

To accommodate this, the system relies on gross motor gestures (swiping, long-pressing), extreme touch targets, and unmistakable haptic and visual feedback loops to confirm every action.

---

#### 96.2 Core Gesture Protocols

Gestures serve as secondary accelerators and primary data management mechanisms throughout the application.

##### 96.2.1 Pull-to-Refresh Strategy

The pull-to-refresh pattern is the standard mechanism to manually force a data synchronization loop and refresh local datasets.

\* \*\*Trigger Condition:\*\* The user must be at the exact top of the scrollable container (Scroll Y = 0).

\* \*\*Execution Threshold:\*\* A vertical swipe downwards exceeding \*\*80px\*\* must be executed to trigger the reload.

\* \*\*Visual Feedback:\*\* A circular loading spinner appears at the top center. It scales up dynamically during the pull drag, rotates infinitely during processing, and executes a smooth fade-out upon completion.

\* \*\*Haptic Mapping:\*\*

\* A light vibration (\*\*10ms\*\*) triggers the exact moment the 80px threshold "snaps," confirming activation.

\* A brief confirmation vibration pulses when the data refresh successfully completes.

\* \*\*Performance Bounds:\*\* Local IndexedDB refreshes must resolve in \*\*< 200ms\*\*. Online synchronization incrementally resolves in 1–3 seconds, all while maintaining a 60fps animation frame rate.

##### 96.2.2 The Long-Press Override (Secondary Access)

The long-press gesture is reserved exclusively for accessing secondary menus, overriding context, and activating bulk management models without cluttering the primary UI.

\* \*\*Temporal Threshold:\*\* Press and hold for \*\*1+ second\*\*.

\* \*\*Haptic Confirmation:\*\* The device must emit a \*\*Medium Vibration (50ms)\*\* upon reaching the 1-second threshold to confirm the hidden action has been triggered.

\* \*\*Universal Use Cases:\*\*

\* \*\*FAB Global Override:\*\* Long-pressing the Context-Aware FAB on any screen bypasses its local context and forces open the 12-item Quick Actions Menu.

\* \*\*Selection Mode:\*\* Long-pressing any Animal List card, Activity card, or Alert card transforms the list into Bulk Selection Mode (converting status dots into selection checkboxes).

\* \*\*Quick Edit:\*\* Long-pressing the Animal Name within the Profile Header triggers an inline text manipulation "Quick Edit" state.

##### 96.2.3 Swipe Actions

Swiping on horizontal axes is utilized for fast triage of lists and tasks.

\* \*\*Action Mapping:\*\*

\* \*\*Swipe Left:\*\* Reveals destructive or contextual actions (e.g., Delete, Archive).

\* \*\*Swipe Right:\*\* Reveals completion or positive actions (e.g., Edit, Complete).

\* \*\*Kinematics:\*\* The swiped item tracks the user's finger on a 1:1 ratio. Upon release, it automatically "snaps" to a fully open or closed state using a 200ms transition.

##### 96.2.4 Infinite Scroll & Virtualization

To manage vast datasets (e.g., multi-year Activity Logs or large herds) without crashing memory-constrained rural devices, the app utilizes infinite scrolling.

\* \*\*Threshold:\*\* Background data fetching triggers automatically when the user scrolls to \*\*80% depth\*\* of the visible list.

\* \*\*Data Chunking:\*\* The initial load renders 30 items; subsequent scroll triggers silently fetch in chunks of 20.

\* \*\*Sticky Grouping:\*\* During infinite scroll, date headers (e.g., "Yesterday", "November 2024") inject dynamically. The system merges appended records into existing date groups without generating duplicate header tags.

\* \*\*Hybrid Limitation:\*\* On the Animal Profile summary screen, infinite scroll is intentionally blocked. The system loads 6–10 items and provides a manual "\[Load More Activities...\]" button to prevent an infinitely expanding feed from burying the footer.

---

#### 96.3 Ergonomics & Touch Target Architecture

Because physical precision is compromised in the field, "fat finger" errors are actively mitigated through aggressive sizing rules.

##### 96.3.1 The "Gloved-Hand" Standard

\* \*\*Primary Interactive Elements:\*\* Form submit buttons, Quick Navigation Tiles, and the FAB strictly adhere to a \*\*60dp x 60dp\*\* minimum touch target.

\* \*\*Universal Minimum:\*\* Standard icons (Header icons, text links) adhere strictly to the ISO/Android accessibility minimum of \*\*44px x 44px\*\*.

\* \*\*Row Surfaces:\*\* List items (Animal cards, Activity logs) maintain a minimum vertical height of \*\*72dp\*\*, transforming the entire row into a safe, tappable surface.

\* \*\*Selection Controls:\*\* Radio buttons and checkboxes are padded with an invisible \*\*60dp\*\* hit area surrounding the visual 24dp icon.

##### 96.3.2 Physical Buffer Zones

\* \*\*Non-Interactive Margin:\*\* Any two interactive elements positioned within 60dp of each other MUST include a mandatory \*\*16dp non-interactive buffer\*\*.

\* \*\*Target Separation:\*\* A baseline minimum of \*\*8px\*\* physical spacing is enforced globally between distinct touch targets.

##### 96.3.3 The "Thumb Zone" Paradigm

Interface elements are positioned based on ergonomic reachability while holding a device one-handed.

\* \*\*Green Zone (Bottom 30%):\*\* Reserved for primary navigation and data entry. Holds the Bottom Navigation Bar (56px) and Context-Aware FAB.

\* \*\*Yellow Zone (Middle 50%):\*\* Reserved for safe, scrollable content reading and input fields.

\* \*\*Red Zone (Top 20%):\*\* Strictly reserved for destructive (Delete) or administrative (Settings) actions, requiring an intentional hand-shift to reach, thereby preventing accidental triggers.

---

#### 96.4 Haptic & Visual Feedback Mechanisms

Under direct 100,000 lux sunlight, on-screen visual changes may go unnoticed. The system requires multimodal feedback loops.

##### 96.4.1 Haptic Matrix

Vibration patterns are triggered systematically to confirm inputs without looking.

\* \*\*Light Vibration (10ms):\*\* Emitted upon standard navigation taps and successful Pull-to-Refresh threshold crossing.

\* \*\*Success Vibration (30ms):\*\* Confirms an action completion or save.

\* \*\*Medium Vibration (50ms):\*\* Acknowledges a successful Long-Press activation.

\* \*\*Error Vibration (Two 20ms pulses):\*\* Fired upon an invalid action, hard block, or validation error.

##### 96.4.2 Interactive Visual States

\* \*\*Active Press Downs:\*\* Tappable elements (Buttons, Cards, Quick Access Icons) instantly scale down to \*\*0.95x - 0.98x\*\* upon press, returning to 1.0x upon release.

\* \*\*Ripple Effects:\*\* A standard material ripple effect (darkened 10-20% opacity black in Sunlight Mode) radiates from the exact touch origin point.

---

#### 96.5 Animation & Motion Control

Motion is utilized strictly to guide attention or confirm state changes, never for decoration. "Field-First" animation must be highly performant and non-nauseating.

##### 96.5.1 Duration & Timing Standards

\* \*\*100ms (Instant Feedback):\*\* Touch feedback scaling and button state changes.

\* \*\*200ms (Micro-interactions):\*\* Toggle switches sliding, checkboxes filling, side-drawers opening, and FAB morphs.

\* \*\*300ms (Layout/Navigation):\*\* Page transitions, modal slide-ups, and full-screen overlays.

##### 96.5.2 Navigation Transitions

\* \*\*Forward Drill-Down:\*\* The incoming child screen slides in smoothly from the \*\*Right\*\* (300ms).

\* \*\*Backward Return:\*\* The current screen slides out to the \*\*Right\*\* (300ms).

\* \*\*Tab Switching:\*\* To prevent vestibular motion sickness, bottom tab navigation utilizes an instant or hyper-fast \*\*150ms cross-fade\*\* (No sliding).

\* \*\*Drawer Integration:\*\* The Hamburger Menu executes a smooth slide-in from the \*\*Left\*\* (200ms) while simultaneously dimming the backdrop.

##### 96.5.3 Reduced Motion Accessibility

To ensure WCAG compliance and rural device hardware optimization:

\* The system actively listens for the OS-level `prefers-reduced-motion` media query setting.

\* If activated, all spatial animations (slides, scales, zooms) are immediately stripped from the DOM rendering pipeline and replaced with instant state toggles or simple opacity cross-fades.

\* GPU acceleration is strictly enforced by applying animations exclusively to `transform` and `opacity` CSS properties, specifically utilizing the `will-change` property on complex elements like the FAB.

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

**Module:** 95. Component Library & Naming Conventions **Version Baseline:** V11.4.6 (Production Ready) **Component Type:** UI Architecture & Codebase Standardization **Architectural Role:** Serves as the definitive structural and semantic foundation for the application's frontend. It dictates strict naming protocols to ensure codebase scalability across a distributed or AI-assisted team, and provides a unified catalog of reusable UI components engineered for the "Field-First" operational environment. **Dependencies:** React 18.2+, Tailwind CSS 3.4+, Lucide React 0.263+, react-i18next 13.5+, Zod.

---

#### 95.1 System Overview & Architectural Purpose

The Component Library & Naming Conventions module is designed to enforce structural consistency across the Dairy Sathi codebase. In a hybrid offline-first Progressive Web Application (PWA) with a complex UI adapting to extreme physical environments (e.g., intense sunlight, gloved hands), absolute uniformity in how components are named, stored, and rendered is critical to preventing technical debt. This specification acts as the single source of truth for both developers and the Google Antigravity/Gemini generative AI coding agents to ensure seamless scaling.

#### 95.2 Global Naming Conventions (The Lexicon)

To maintain strict code quality and prevent semantic drift across the application's domain-specific modules, all developers and automated tools must adhere to the following rigid naming standards.

##### 95.2.1 Component & Interface Naming

- **Format:** `PascalCase`.
- **Rule:** All React components, interfaces, and type definitions must use PascalCase. The name must be heavily descriptive of its domain and function.
- **Examples:** `AnimalCard`, `ProductionForm`, `SyncQueueEntity`.

##### 95.2.2 Utility Functions & Hooks

- **Format:** `camelCase`.
- **Rule:** All helper functions, custom React hooks, state variables, and local logic operations must utilize camelCase. Hook names must always be prefixed with `use`.
- **Examples:** `formatMilkVolume`, `calculateDaysInMilk`, `useSyncStatus`, `useAnimalSummary`.

##### 95.2.3 CSS & Styling Architecture

- **Format:** `kebab-case`.
- **Rule:** Because the project utilizes a Tailwind CSS utility-first approach with custom design tokens, any custom CSS classes or global theme overrides must use kebab-case.
- **Examples:** `.animal-card`, `.sync-indicator`, `.theme-sunlight`, `.theme-night`.

##### 95.2.4 System Constants & Environment Variables

- **Format:** `SCREAMING_SNAKE_CASE`.
- **Rule:** Immutable application constants, threshold values, and environment variables (housed in `.env.local`) must use capitalized snake case.
- **Examples:** `TAP_MINIMUM`, `ACTION_PRIMARY`, `GEMINI_API_KEY`.

##### 95.2.5 Translation & Localization Keys (i18n)

- **Format:** Hierarchical Dot Notation (`category.subcategory.element.variant`).
- **Rule:** To manage translation files efficiently without namespace collisions across Gujarati, Hindi, and English dictionaries, keys must follow a strict taxonomic path. Hardcoded strings in the UI are explicitly forbidden.
- **Examples:**
  - `animal.form.label.name`
  - `animal.form.placeholder.tag`
  - `alert.type.vaccination_due`
  - `error.validation.required`.

##### 95.2.6 Database Schema Entities

- **Format:** `snake_case`.
- **Rule:** To maintain consistency between the frontend JavaScript environment and potential backend data science/AI environments (like Python), all local IndexedDB tables, Room database entities, and column names must strictly use snake\_case.
- **Examples:** `tag_number` (not `tagNumber`), `user_recorded_at`, `financial_transactions`.

##### 95.2.7 Migration File Nomenclature

- **Format:** `v[FROM_VERSION]_to_v[TO_VERSION]_[DESCRIPTION].js`.
- **Rule:** Migration scripts must follow a deterministic naming structure to ensure they execute safely and in exact sequential order.
- **Example:** `v3.1.0_to_v3.2.0_normalize_milk_records.js`.

---

#### 95.3 Core Component Library Catalog

All reusable components are meticulously engineered to satisfy the "Field-First" constraints, requiring minimum touch targets of 44x44px (with 60dp minimums highly preferred for gloved hands) and maintaining strict AAA contrast ratios in Sunlight Mode.

##### 95.3.1 Buttons & Action Elements

- **Primary Action Button:** Solid background (Brand Blue `#2563EB`). Standard height is 48px, expanding to 72px/60dp height bounds specifically for "Field Mode" workflows (e.g., milking inputs) to ensure usability with wet or gloved hands.
- **Secondary Action Button:** Bordered outline design with a transparent background.
- **Floating Action Button (FAB):** Primary dynamic trigger fixed at the bottom right. Uses a 56dp x 56dp circle as a standard, or an expanded 64dp x 64dp format. Capable of single-tap contextual actions or long-press overlay grid expansion.
- **Icon Buttons:** Standardized to a 48dp touch target, inheriting colors from the parent text (`currentColor`) unless conveying semantic status (e.g., Red for delete).

##### 95.3.2 Input Fields & Form Controls

- **Text Inputs:** Standard outlined fields supporting dynamic floating labels and localized error validation borders. Must feature a minimum height of 48px.
- **Numeric Inputs / Steppers:** Decimal-aligned components ensuring inline units (kg, L, ₹) display dynamically. Employs the `Roboto Mono` typeface strictly for numerical column alignment.
- **Selection Inputs:** Native mobile-optimized date pickers and searchable dropdowns (utilizing virtual scrolling for lists of 100+ items).
- **Multi-Select Chips:** Tappable pill-shaped buttons (32px minimum height, fully rounded) capturing multiple non-exclusive attributes concurrently. Includes an embedded 'X' icon for quick dismissal.
- **Voice Input Field:** Specialized text field rendering a microphone trigger. Integrates a visual waveform visualizer when recording.

##### 95.3.3 Cards & Data Containers

- **Entity Cards (Animal/Transaction):** The baseline rendering container. Constructed with a white background (`#FFFFFF`), an 8px-12px border radius, and a subtle shadow (`0 2px 4px`) in Standard Mode. In Sunlight Mode, shadows are replaced by high-contrast 1px solid borders.
- **Alert Cards:** Characterized by a thick 4px colored border on the left edge denoting strict semantic priority (Red for Critical, Orange for Action Due, Yellow for Upcoming).
- **Collapsible Section Header (Accordion):** Implements Progressive Disclosure. Features a 16px bold title, summary metadata text, and a chevron icon indicating expansion state.

##### 95.3.4 Navigation Components

- **Top App Bar (Fixed Header):** Fixed 60px height. Houses the Hamburger/Back trigger on the left, Context Title in the center, and Global Actions (Search, AI Assistant, Notifications) on the right. Z-Index enforced at 100.
- **Bottom Navigation Bar:** Fixed 56px height, divided into 5 equal-width touch tabs. Features filled icons for the active state and outlined gray icons for inactive states.
- **Hamburger Menu (Drawer):** Slide-in navigation drawer defined with a 280px width for mobile, housing secondary administrative settings and user profiles.

##### 95.3.5 Data Visualization & Feedback Indicators

- **Toast / Snackbar Notification:** Bottom-aligned, ephemeral success/error message overlays (e.g., "Animal Saved ✓") that auto-dismiss and sit immediately above the bottom navigation bar to avoid blocking touch targets.
- **Status Badges / Chips:** Colored background chips (e.g., Pink for Pregnant, Blue for Milking) providing immediate visual context in list views.
- **Skeleton Loader:** Animated shimmer effect masks matching the exact dimensions of target cards, deployed specifically during the <300ms local IndexedDB retrieval windows to prevent Cumulative Layout Shifts (CLS).
- **Empty States:** Deployed when no data exists. Must contain a friendly illustration, explanatory text, and a primary actionable Call-To-Action (CTA) button to guide the user rather than leaving a dead end.

---

#### 95.4 Folder Hierarchy & Modular Architecture

To prevent the application from devolving into a monolithic structure, components are not housed in a single global directory. The codebase strictly maps to a **Modular MVVM** architecture.

- **Domain-Driven Folders:** Components belong to their specific business domains (e.g., `/src/modules/health/components/VaccineCard.tsx`).
- **Global Components:** Only universally shared UI elements (like the Primary Action Button or Form Inputs) are permitted to reside in the root `/src/components/` directory.
- **Decoupled State:** To prevent excessive prop drilling across complex component trees, global variables (Theme, Language, Sync Status) must leverage the React Context API, while complex localized states (Forms) rely on libraries like React Hook Form.

### APPLICATION TECHNICAL SPECIFICATION DOCUMENT

**Project:** Dairy Sathi Native Android & PWA **Module:** 97. Error States & Empty States Design **Version Baseline:** V11.4.6 (Production Ready) **Component Type:** UI/UX Component & Interaction Specification **Architectural Role:** Dictates the visual rendering, interaction patterns, and user messaging for exception handling and data absence, preventing user frustration and guiding workflows in offline or low-literacy environments. **Dependencies:** Global Theme Context, React Hook Form/Zod (Validation Engine), Network Status API, Design System v1.0.

---

#### 1. DESIGN PRINCIPLES & PHILOSOPHY

The Error and Empty States in Dairy Sathi abandon traditional "dead end" interface designs in favor of active user guidance and "Honest UX". The design philosophy strictly adheres to four core pillars:

- **Helpful:** The system must explicitly explain *why* a state is empty or an error occurred (e.g., "No animals recorded yet" rather than just displaying "No data").
- **Informative:** The interface must visually distinguish between a "Fresh" state (no data exists in the database) and a "Filtered" state (data exists but is currently hidden by active filters).
- **Actionable:** Every empty or error state must provide a clear next step or primary recovery button.
- **Visual:** Friendly illustrations or large icons must be utilized to prevent the application from presenting a stark, "broken" appearance.

---

#### 2. EMPTY STATE ARCHITECTURE

Empty states are deployed when queries return zero results or when a user first initializes the application. They are heavily utilized across lists, dashboards, and search overlays.

##### 2.1 Universal Empty State Component Structure

The universal empty state component follows a strict vertical layout:

- **Visual Illustration:** A monochrome illustration (SVG) relevant to the module's context (e.g., a sleeping cow for "No Alerts").
- **Heading:** A bold, simple statement defining the exact state.
- **Subtext/Description:** Explanatory text guiding the user on the purpose of the screen.
- **Primary Action (CTA):** A prominent button (typically in the primary brand color or orange action color) to initiate data entry.

##### 2.2 Specific Empty State Scenarios

- **No Animals (New Farm Initialization):**
  - *Visual:* Large, friendly cow illustration positioned in the center.
  - *Message:* Heading reads "No animals in your herd yet" with subtext "Let's get started! Add your first animal to begin managing your dairy farm.".
  - *Actions:* A large, primary color button labeled "Add First Animal" featuring a plus icon, accompanied by a smaller secondary text link below stating "Import existing data instead".
- **Show All Activities (Audit Trail):**
  - *Visual:* An empty clipboard illustration.
  - *Message:* "No activities recorded yet. Start by adding your first animal or recording an event.".
  - *Action:* Prominent "Record First Activity" or "Add New Animal" CTA button.
- **Financial Transactions:**
  - *Visual:* A Syringe/Money icon combined with an empty state illustration.
  - *Message:* "No financial transactions recorded. Track income and expenses to manage farm finances effectively. Many transactions auto-created from other records.".
  - *Action:* A prominent \[Add First Transaction\] button.
- **Search Overlay (Before First Search):**
  - *Content:* Displays "Quick Shortcut Chips" (e.g., "Pregnant animals", "Due for vaccination", "High Priority Alerts") instead of an empty search history.
  - *Help Text:* "Search by name, tag number, or breed".
- **Search Overlay (No Results):**
  - *Visual:* A magnifying glass with an 'X'.
  - *Message:* "No activities/animals found for '\[query\]'".
  - *Actions:* Quick chips to clear the search input or view search tips.

---

#### 3. ERROR HANDLING & VALIDATION STATES

The error handling system is designed to provide specific, non-blocking feedback utilizing a conversational, 5th-grade reading level tone to overcome digital literacy barriers.

##### 3.1 Validation Feedback Architecture

The UI responds to validation breaches with three distinct intensity levels to minimize user frustration during field operations:

- **Level 1: Hard Block (Red):** Deployed for biological impossibilities (e.g., a male animal calving) and status conflicts. The submit button is completely disabled. The UI displays a red error message stating: "This record cannot be saved: \[Specific Error\]".
- **Level 2: Warning/Override (Orange):** Deployed for date logic errors or missing prerequisites. The system allows the user to override the warning by selecting a checkbox (e.g., "I confirm this data is correct") and providing a short mandatory reason.
- **Level 3: Soft Suggestion (Yellow):** Deployed for data completeness issues (missing optional fields like costs). The system highlights the missing fields but permits submission, often following up with a success toast that includes a constructive nudge (e.g., "✓ Vaccination Saved! (Tip: Add the cost later to track farm expenses)").

##### 3.2 Visual Error States for Inputs

When an input field fails Layer 1 client-side validation (e.g., on field blur or form submit), it triggers specific visual changes:

- **Border & Shadow:** The input container receives a Red 500 border accompanied by a Red 200 Ring shadow.
- **Inline Text:** Localized error text appears immediately below the specific invalid field.
- **Scroll-to-Error:** Upon form submission, if validation fails, the viewport automatically scrolls to the first invalid field.

##### 3.3 Messaging Standards & Terminology

- **Conversational Language:** Error messages must follow a "What went wrong $\rightarrow$ Why $\rightarrow$ How to fix it" structure using natural spoken phrases.
- **Banned Terminology:** Technical database jargon (e.g., "FK constraint failed", "Sync queue processing"), system error codes (e.g., "Error 403"), and mixed-language "Hinglish" are strictly prohibited in the UI.

---

#### 4. SYSTEM EXCEPTIONS & HONEST UX

System-level errors (network drops, hardware permission denials, or sync failures) follow the "Honest UX" paradigm, ensuring absolute transparency regarding the application's capabilities.

##### 4.1 Connectivity & Hardware Errors

- **Honest Connectivity Status:** The system actively avoids abstract infinite loading spinners when a feature requires cloud access but the device is offline. The feature is visually disabled (e.g., a greyed-out microphone icon with a diagonal slash for Voice Input) and accompanied by a tooltip stating "Voice input requires internet connection".
- **Offline Fallback Modal:** If the user attempts to access the cloud-dependent AI Assistant while offline, the system intercepts the error and launches a fallback modal ("📚 Offline Quick Help") offering local rule-based calculators and cached FAQs.

##### 4.2 Recovery & Logging Mechanisms

- **Non-Blocking Recovery:** Error states must suggest how to fix the issue natively (e.g., offering a "Retry" button, or suggesting to clear cache).
- **Transient Reversals:** Destructive actions rely on transient "Undo" toast notifications for recovery rather than solely relying on blocking confirmation dialogs, reducing interaction friction.
- **Silent Telemetry:** Detailed stack traces, API failures, and unhandled promise rejections are logged silently to the background audit system (Sentry/Firebase Crashlytics) for developer debugging, but these technical logs are never exposed to the end-user.

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

**Module:** 98. Data Visualization & Chart Specifications **Version Baseline:** V11.4.6 (Production Ready) **Component Type:** UI/UX Framework & Analytics Engine **Architectural Role:** Dictates the standardized rendering of analytical graphics, mapping raw operational and financial data into interactive, mobile-optimized visual components. This specification serves as the definitive guide for implementing all charting logic while respecting strict "Zero-Cost," offline-first, and "Field-First" constraints. **Dependencies:** Recharts 2.10+, react-pdf/renderer 3.1+, Tailwind CSS 3.4+, Design System v1.0.

---

#### 98.1 System Overview & Architectural Strategy

The Data Visualization engine is built exclusively around **Recharts 2.10+**, an SVG-based charting library selected for its lightweight footprint and declarative component structure that seamlessly integrates with the React ecosystem. To prevent bundle bloat and adhere to the strict <500KB gzipped JavaScript payload limit, all charting components are rigorously lazy-loaded.

Visualizations are engineered for "Glanceability," optimizing rapid comprehension in a busy farm environment rather than demanding deep analytical precision. Consequently, reports are restricted to a maximum of 1-2 charts per screen to maintain rendering performance, prevent UI clutter, and guarantee a 60fps scrolling experience on budget Android hardware.

---

#### 98.2 Visual Design & Semantic Standards

All charts must comply with the overarching "Field-First Design" philosophy, ensuring clarity in high-glare environments and accommodating color blindness.

- **Colorblind-Safe Data Palette:** For multi-series charts, a strict accessible palette is enforced: Series A utilizes Blue (#3B82F6), Series B uses Orange (#F97316), Series C uses Teal (#14B8A6), and Series D uses Purple (#A855F7).
- **Semantic Consistency:** Operational and financial statuses enforce universal color mapping: Green strictly represents Income, Prevention, or Healthy states, whereas Red represents Expenses, Clinical Treatments, or Critical Alerts.
- **Typography:** Chart axes, legends, and tooltip values strictly mandate the use of the `Roboto Mono` font family (`--font-data` token) to guarantee vertical decimal alignment of financial and volumetric figures.
- **Handling Incomplete Data:** The visualization engine gracefully handles data payloads missing optional inputs (e.g., Quick Entry forms without costs). Bar charts or donut slices containing incomplete data points are rendered with a hatched pattern or annotated with asterisks (\*) to indicate informational gaps without crashing the rendering cycle.

---

#### 98.3 Interaction Patterns & Gestures

Data visualizations in Dairy Sathi are highly interactive but optimized for "thumb-zone" mobile usability.

- **Exploration Gestures:** All standard charts support pinch-to-zoom capabilities for detailed inspection of dense data clusters.
- **Tooltip Triggers:** Tapping or hovering over a specific data point, bar, or curve segment triggers a localized tooltip overlay displaying the exact metric value, relevant date, and contextual data.
- **Dynamic Filtering:** For compositional graphs like the Expense Breakdown Donut, tapping a specific graphical slice (e.g., the "Veterinary" section) acts as an active filter, dynamically updating the detailed transaction list rendered directly below the chart.

---

#### 98.4 Core Chart Types & Configurations

The system utilizes a specific taxonomy of chart configurations mapped to precise agricultural and economic use cases.

##### 98.4.1 Lactation Curve Analytics (Hybrid Interpolation Graph)

This is the most complex visualization in the application, utilizing a Scatter Plot overlaid with a Standard Curve (Line Chart) to map an animal's daily yields against her Days in Milk (DIM).

- **Confidence Indicators:** Because farm data can be sparse, the engine visualizes data quality. A **Solid Blue Line** represents high confidence derived from actual recorded data points. A **Dashed Blue Line** denotes moderate confidence, interpolating gaps of less than 14 days. A **Dotted Gray/Light Line** indicates low confidence or synthetic projections based on breed standards.
- **Uncertainty Band:** A light blue shaded halo surrounds the trendline to visually represent the margin of error or "Uncertainty Range".
- **Specific Markers:** Actual recorded values appear as interactive dots on the line. The peak production yield is highlighted with a distinct Star or Diamond marker, while the animal's current DIM position is marked with a persistent vertical line.

##### 98.4.2 Donut & Pie Charts (Compositional Data)

Utilized primarily for the Financial Dashboard and Herd Demographics.

- **Expense Breakdown Donut:** Explicitly segments the top 6-8 major expense categories (Feed, Health, Labor, etc.) to maintain scanability. All remaining micro-expenses are mathematically aggregated into a single "Other" segment to prevent visual fragmentation.
- **Herd Status Donut:** Breaks down the biological state of the herd (Milking, Dry, Pregnant, Heifer). For space efficiency on mobile layouts, the Total Animal Count is rendered prominently in the empty center of the donut structure.

##### 98.4.3 Bar & Stacked Bar Charts (Comparative Analytics)

- **Herd Demographics (Age Pyramid):** Constructed as a Horizontal Stacked Bar Chart. The Y-axis represents chronological Age Groups, while the X-axis maps the count, diverging with Male subjects on the left and Female subjects on the right.
- **Health Economics (Prevention vs. Cure):** Rendered as a 100% stacked bar chart that breaks down the financial ratio between preventive care (colored Green) and reactive clinical treatments (colored Red) to objectively prove the ROI of proactive management.
- **Disease Epidemiology:** The "Top 10 Enemies" visualization maps specific disease incidence frequencies across the herd using a standard horizontal bar chart, with Disease Names on the Y-Axis and Case Counts on the X-Axis.

##### 98.4.4 Sparklines (Dashboard Mini-Trends)

When the user configures the Dashboard Preferences to "Analytics Focus Mode," standard numerical KPI cards (e.g., Quick Stats) are automatically replaced with Sparkline Charts. These miniature, axis-free line graphs are embedded directly into the widget boundaries to provide immediate visual context for the trailing 7-day trend of each metric.

---

#### 98.5 Offline Export Integration

All data visualizations must support the "Zero-Cost" offline generation mandate. To produce official, print-ready documents such as the Kisan Credit Card (KCC) Bank Loan Package, the application captures the rendered SVG output of the Recharts components and embeds them directly into the `react-pdf/renderer` engine. This ensures that professional, chart-heavy PDF reports can be synthesized entirely on the client device without requiring cloud-based PDF generation servers or active internet connectivity.

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

**Project:** Dairy Sathi Native Android & PWA
**Module:** 99. Voice Interface Design Patterns
**Version Baseline:** V11.4.6 (Production Ready)
**Component Type:** UI/UX Framework & Multimodal Input System
**Architectural Role:** Dictates the visual rendering, state management, and interaction protocols for all voice-activated features. It bridges the digital literacy gap for rural farmers by mapping natural spoken language into structured database records, strictly governed by "Honest UX" principles for offline scenarios.
**Dependencies:** Web Speech API, Google Cloud Speech API, Gemini API, Android `SpeechRecognizer` (Native), `android.speech.tts`, Network Status API, Global Theme Context.

---

#### 99.1 System Overview & Philosophy

The Voice Interface Design Patterns module is a cornerstone of the "Field-First" design paradigm. Recognizing that typing on a small screen in a noisy, bright, or dirty agricultural environment is highly restrictive, voice is elevated from a secondary feature to the primary data entry mechanism.

The architecture strictly enforces the **"Honest UX"** principle. Because on-device Automatic Speech Recognition (ASR) for regional Indian languages (Gujarati and Hindi) is highly unreliable or non-existent in offline browser environments, the application explicitly refuses to offer broken functionality. Voice capabilities dynamically enable or disable based on real-time network connectivity, visually setting correct expectations and preserving user trust.

---

#### 99.2 The Core Voice Input State Machine

To provide unmistakable visual feedback in harsh outdoor environments, the voice interface operates on a strictly defined 4-step state machine.

##### 99.2.1 State A: Inactive (Idle)

- **Visual Representation:** Standard microphone icon.
- **Coloring:** Primary Blue (`#2563EB`) in primary chat/global interfaces, or Gray (`#9CA3AF`) when embedded inside standard form input fields.
- **Touch Targets:**
  - *AI Chat Interface:* Rendered as a massive **64px** circular button anchored at the bottom center to encourage voice-first interaction.
  - *Search/Form Inline:* Rendered as a standard **24px** icon nested within the input container.
- **Action:** Tapping initiates the hardware microphone request and transitions to the Listening state.

##### 99.2.2 State B: Listening (Active)

- **Visual Representation:** The microphone icon transforms or receives an overlay featuring a **Pulsing Animation**.
- **Coloring:**
  - *AI Chat Interface:* Transitions to **Red** to universally denote active recording.
  - *Form Fields:* Remains Primary Blue but emits a continuous **Glowing Ring**.
- **Real-Time Feedback:**
  - **Waveform Visualization:** Dynamic vertical bars render relative to incoming audio decibel levels, proving the microphone is actively capturing sound.
  - **Text Label:** A "Listening..." text indicator appears adjacent to or below the icon.
  - **Cancel Control:** A specific "Tap to stop" button or directive becomes visible to allow manual termination.

##### 99.2.3 State C: Processing

- **Visual Representation:** The microphone icon is temporarily replaced by an **Indeterminate Spinning Loader**.
- **Text Label:** The text string updates to "Processing..." or "Analyzing...".
- **System Function:** This state masks the network latency required to transmit the audio payload to the Cloud Speech API and parse the intent via the Gemini API.

##### 99.2.4 State D: Transcription & Review

- **Visual Representation:** The transcribed text instantly populates the targeted input field or the AI Chat prompt bar.
- **Validation & Focus:** The input field automatically receives focus, prompting the user for immediate visual review.
- **Cue Mechanism:** A visual prompt (e.g., "Verify accuracy") is displayed to encourage the user to check for dialect misinterpretations or edge-case translation errors before committing the data.

---

#### 99.3 Specialized States & Error Handling

To protect the integrity of the database, the voice module is equipped with aggressive fallback and error-handling states.

##### 99.3.1 The Offline State ("Honest UX")

- **Trigger:** `navigator.onLine === false` or network ping failure.
- **Visual Treatment:** The microphone icon is completely **Grayed Out** and overlaid with a **Diagonal Slash**.
- **Interaction:** Tapping the disabled microphone executes a rejection pathway. A modal or toast notification appears stating: *"Voice input requires internet connection to understand Gujarati accurately. Please type manually."*

##### 99.3.2 Low Confidence State (<70%)

- **Trigger:** The Cloud ASR or native `SpeechRecognizer` returns a transcription confidence score below the 70% threshold.
- **Visual Treatment:** A yellow/orange warning prompt is surfaced.
- **Multimodal Fallback Action:** The system explicitly prompts a modality shift to preserve accuracy: *"I didn't catch that clearly. Upload a photo or select an option?"*

##### 99.3.3 Hardware Permission Denial

- **Trigger:** The OS blocks audio recording.
- **Interaction:** Triggers a Level 1 Hard Block notification: *"Microphone permission needed."* and safely reverts the UI to standard text input mode.

---

#### 99.4 Usage Contexts & Interaction Gestures

The behavior of the voice interface adapts polymorphically depending on the user's location within the application layout.

##### 99.4.1 AI Chat Assistant Interface

- **Primary Interaction:** **Push-to-Talk (Hold to speak)** or **Tap-to-Toggle** (Walkie-Talkie style logic).
- **Cancellation Gesture:** A rapid **Swipe Down** directly on the 64px microphone button instantly cancels the recording and flushes the audio buffer.
- **Wake Word:** Supports an experimental continuous listening toggle utilizing the *"Hey Sathi"* wake phrase, coupled with explicit battery drain warnings for the user.

##### 99.4.2 Global Search Overlay

- **Primary Interaction:** When the user taps the "Voice" tab within the Search Overlay, the interface **Auto-starts listening** immediately without requiring a secondary tap.
- **Termination:** The system utilizes silence detection; it auto-submits the query after 1.5 seconds of detected silence.

##### 99.4.3 Data Entry Forms (Inline)

- **Primary Interaction:** Tapping the 24px inline microphone icon nestled inside specific text fields (e.g., Description, Notes).
- **Scope Constraint:** The transcription is strictly bounded to fill *only* the specific field that triggered it, rather than attempting to parse a multi-field intent.

---

#### 99.5 NLP Processing & Code-Mixing Support

Dairy Sathi farmers do not speak in clinical, textbook languages; they speak in regional dialects. The voice pattern architecture is built to ingest highly unstructured linguistic input.

- **Language Auto-Detection:** The engine automatically detects Gujarati, Hindi, and English phonetics.
- **"Gujlish/Hinglish" Entity Extraction:** The system is explicitly prompted to handle code-mixed inputs. For example, if a user speaks *"Ganga ne 5 liter milk diya"* (mixing Hindi grammar with English nouns and Gujarati names), the Gemini API intent parser algorithmically extracts `{ Animal: "Ganga", Event: "Milk Record", Value: 5 }` regardless of grammatical purity.

---

#### 99.6 Verification & Auto-Fill Workflow

To guarantee zero database corruption, spoken data is never committed blindly.

1. **Intent Parsing & Navigation:** Once audio is transcribed and the intent is mapped, the system automatically routes the user to the correct UI form (e.g., navigating to the "Artificial Insemination Form") and auto-populates the fields.
2. **Missing Parameter Dialogue:** If the voice command is incomplete (e.g., *"Record AI"*), the system initiates a conversational loop: *"For which cow?"*.
3. **The Confirmation Card:** The AI renders a summary UI card stating exactly what it parsed: *"I heard: Heat Record for Ganga (Strong). Save this?"*.
4. **Manual Override:** The user is forced to tap a primary `[Confirm]` button to execute the save, or an `[Edit]` button to manually correct specific fields using the keyboard.

---

#### 99.7 Text-to-Speech (TTS) Integration & Accessibility

Because a significant percentage of the target demographic possesses low reading literacy, the Voice Interface Design Patterns also govern the *output* of the system.

- **Audio Playback:** Every AI text response is accompanied by a speaker icon to synthesize the response aloud.
- **Speed Control:** The UI provides an adjustable playback speed slider ranging from **0.75x to 1.5x** to accommodate the user's listening comfort.
- **Voice Selection:** Supports toggling between Male and Female localized, high-fidelity native Indian voices.
- **Visual Tracking:** During TTS playback, a waveform visualization tracks the audio output, and an expandable text transcript ensures multimodal learning reinforcement.

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

**Module:** 100. Manual Review Queue System **Version Baseline:** V11.4.6 (Production Ready) **Component Type:** Data Integrity, Exception Handling & Security Infrastructure **Architectural Role:** Acts as the ultimate safety net and administrative holding area for the offline-first synchronization engine. It quarantines trapped operations, persistent network failures, and unresolved critical data collisions, preventing immediate workflow blockage while safeguarding against silent data loss. **Dependencies:** Device-Aware Sync Engine, IndexedDB (`sync_conflicts_queue`), Universal Alert Framework, Conflict Resolution User Interface, Data Health ViewModel.

---

#### 100.1 System Overview & Strategic Purpose

In Dairy Sathi’s Single-User, Multi-Device offline-first architecture, the vast majority of synchronization events are handled silently via background processes using a granular Last-Write-Wins (LWW) algorithm. However, system integrity demands that critical collisions (e.g., conflicting pregnancy results or financial amounts) and persistent transmission failures are not silently overwritten or discarded.

The Manual Review Queue System is designed as a secure "quarantine zone". It intercepts unresolvable data anomalies and network transmission failures, routing them to a dedicated administrative dashboard. This ensures that the primary data pipelines are not blocked by a single corrupted or conflicting record (e.g., allowing milk recording to continue for the herd even if one cow's status is disputed) while compelling the farmer to adjudicate the issue before permanent database corruption occurs.

#### 100.2 Queue Ingestion Triggers

Records are ingested into the Manual Review Queue strictly under two deterministic conditions:

##### 100.2.1 Synchronization Exhaustion (The 5-Retry Limit)

If a background sync operation fails due to flaky network conditions or server-side errors, the WorkManager executes an Exponential Backoff strategy.

- The retry intervals are: 5 seconds $\rightarrow$ 15 seconds $\rightarrow$ 45 seconds $\rightarrow$ 1 hour $\rightarrow$ 7 hours.
- If the 5th and final retry (at the 7-hour mark) fails, the sync payload is permanently deferred. The item is moved into the Manual Review Queue accompanied by specific error details, guaranteeing that data is never silently lost.

##### 100.2.2 Deferred Conflict Resolution

When concurrent edits to critical fields (e.g., Animal Status, Financial Transaction Amounts) are detected, the system immediately presents the blocking Conflict Resolution Modal.

- If the user cannot immediately decide the correct truth, they may select the **\[Review Later\]** deferral text link.
- This action bypasses the mandatory modal, unblocking the farmer's immediate field workflow, and routes the trapped operation directly into the Manual Review Queue for future administrative adjudication.

#### 100.3 Interface Location & Dashboard Layout

To avoid overwhelming the daily operational Dashboard, the Manual Review Queue is nested within the application's administrative settings.

- **Access Pathway:** The queue is accessible via `Settings > Data Health > Sync Conflicts`.
- **Notification Badge:** A persistent red indicator badge sits on the Settings icon, explicitly displaying the integer count of currently unresolved conflicts.
- **Queue Display Mechanics:** The interface lists quarantined items, color-coded by urgency and severity (e.g., *"Conflict: Cow 'Ganga' - Status Mismatch - Auto-resolve in 28 days"* ).
- **List Controls:** The UI is equipped with dynamic count badges and sorting dropdowns, allowing the user to filter items by Newest, Oldest, or Severity.

#### 100.4 Escalation Timeline & Auto-Resolution Stalemate Protocol

Data quarantined in the Manual Review Queue is subject to a strict chronological escalation path to prevent stale data from permanently resting in limbo.

- **Day 0 (Detection):** Upon ingestion, a transient dashboard banner is generated, stating: *"1 conflict needs review"*.
- **Day 1:** The system dispatches a daily reminder notification through the universal alert framework.
- **Day 7 (Critical Lock Checkpoint):** Escalates to a Red Notification badge. The affected operational record becomes **Locked** (Read-Only) across the entire application. This strict measure prevents cascading data contamination—for instance, prohibiting a user from logging new milk yields against a cow whose 'Alive vs. Deceased' status is currently locked in dispute.
- **Day 30 (Auto-Resolution Execution):** If the conflict remains ignored for thirty consecutive days, the system triggers an automated stalemate protocol. It forces an automated resolution by applying the strict Last-Write-Wins (LWW) rule using the normalized Server Time. The system cleans up the database and permanently records the override in the audit log utilizing the `auto_resolved_abandoned` flag.

#### 100.5 Resolution Execution Framework

When a user selects a queued item for review, they are provided with granular resolution controls depending on the nature of the trapped item.

##### 100.5.1 Resolving Sync Failures

For items ingested due to reaching the 5-retry limit, the UI surfaces the specific error details (e.g., network timeout or server validation error). The user is provided a manual **\[Retry Sync\]** action, which re-injects the payload into the active `sync_queue` and attempts a fresh upload.

##### 100.5.2 Resolving Data Conflicts ("The Courtroom")

For deferred data collisions, selecting the item launches the Visual Diff Split-Screen comparison, displaying "Your Change (Phone)" versus "Cloud Version (Tablet)" side-by-side. The user must execute one of the following final decisions:

1. **\[Keep Mine\]:** Overwrites the cloud state with the local snapshot, fully discarding the remote server data.
2. **\[Keep Theirs\]:** Discards the local device changes completely and imports the remote server's truth into the local IndexedDB.
3. **\[Merge / Merge Both\]:** For compatible data (e.g., appending notes from both devices), the system executes an auto-merge algorithm. For complex divergent fields, it opens a form pre-filled with the combined data elements, allowing the user to manually edit and finalize the definitive record before it is processed by the sync engine.

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

**Module:** 101. Automated Batch AI Detection **Version Baseline:** V11.4.6 (Production Ready) **Component Type:** Core AI Infrastructure & Processing Engine **Architectural Role:** Acts as the critical optimization and aggregation layer for herd-wide AI analysis. It dynamically bundles multiple animal queries into highly compressed, token-optimized single API requests to maintain the "Zero-Cost Forever" constraint while delivering comprehensive diagnostic and performance insights. **Dependencies:** Gemini API (gemini-pro), Context Pre-Processing Pipeline, Group Management System, UI Multi-Select Engine, IndexedDB (Cache).

---

#### 101.1 System Overview & Strategic Purpose

The Automated Batch AI Detection module is the cornerstone of scaling Dairy Sathi's intelligence from individual animal care to herd-wide management without violating the Google Gemini Free Tier limits (1,500 requests/day, 60 requests/minute).

Instead of dispatching redundant, individual HTTP requests for every animal requiring analysis (e.g., "Analyze Ganga," "Analyze Radha"), the system intelligently intercepts these tasks and compiles them into a unified execution payload. This architecture achieves a 3x to 10x reduction in API volume, transforming costly multi-animal assessments into a single, efficient unit of quota consumption.

#### 101.2 User Interface Triggers & Selection Mechanics

The batch AI process is seamlessly embedded into the standard list management views to ensure low friction for the farmer.

##### 101.2.1 Selection Phase

- **Checkbox Mode Activation:** Tapping any animal card or executing a long-press instantly converts the standard list into a multi-select mode.
- **Visual Feedback:** Selected animal cards receive an explicit highlight, featuring a primary blue border and a checkmark overlay with a subtle state-change animation.
- **Batch Indicator:** A top header and a floating count badge dynamically update to display the exact number of selected assets (e.g., "3 selected"). Tapping the count badge renders a preview thumbnail list of the selected animals (utilizing their avatar photos) to allow the user to verify the cohort before executing the action.
- **Action Execution:** The primary trigger is a specialized bulk action button located at the top of the list or within a contextual long-press menu, labeled explicitly (e.g., *"Analyze Selected Animals (3)"*) alongside an AI Sparkle icon.

#### 101.3 Backend Batch Assembly & Context Pre-Processing

Upon initiating a batch analysis, the local JavaScript engine must prepare the data efficiently to prevent context window overflow and token truncation.

##### 101.3.1 Data Collection Layer

For every selected animal in the batch, the system executes a rapid local IndexedDB query to aggregate the following parameters:

- Recent health records (specifically tracking the trailing 30 days from the `health_records` table).
- Current biological status and production stage (sourced from the `animals` table).
- Active system alerts or pending concerns (from the `alerts` table).
- Recent timeline activity, including completed vaccinations, treatments, or breeding events (from the `activities` table).

##### 101.3.2 Context Summarization

To prevent massive JSON blobs from consuming the token budget, the system executes the Context Pre-Processing algorithm. The raw database rows for each animal are mathematically and textually summarized into a highly compact string array, strictly limiting the data footprint to approximately **50-100 tokens per animal context**.

##### 101.3.3 Prompt Construction

The assembled, token-crushed summaries are then concatenated into a strict, programmatic prompt structure:

- *Template:* "Analyze the health status of these \[N\] animals: \[Animal 1 Name\]: \[Summarized data\], \[Animal 2 Name\]: \[Summarized data\]...".
- *Parameter Enforcement:* The system requests a structured JSON response to ensure the returned data can be programmatically mapped back to specific animal IDs in the UI.

#### 101.4 Execution Logic & Throttling (The "10-to-1 Rule")

Because transmitting overly large batches risks LLM hallucination and exceeds safe context windows, the module employs rigid execution limits.

- **The Hard Constraint:** The system imposes a strict limit of **10 animals maximum per batch payload**.
- **Auto-Splitting Algorithm:** If a user selects a cohort larger than the constraint (e.g., 15 animals), the system intercepts the request and mathematically divides it into balanced sub-batches (e.g., Batch A: 8 animals, Batch B: 7 animals).
- **Sequential Throttling:** To strictly adhere to the 60 Requests-Per-Minute (RPM) limitation of the Gemini Free Tier, auto-split sub-batches are executed sequentially with a mandatory **5-second delay** injected between API calls.

#### 101.5 Processing UX & Asynchronous Resolution

While the batch is processing over the network, the UI must keep the user informed and prevent redundant taps.

##### 101.5.1 The Progress Modal

- **Screen Takeover:** A full-screen overlay with a dimmed backdrop renders to block conflicting background interactions.
- **Active Status:** The modal displays an animated, pulsing AI icon with dynamic text (e.g., *"Analyzing 3 animals..."*).
- **Processing Stages:** The UI updates through explicit steps: *Gathering data → Querying AI → Parsing results*.
- **Time Estimation:** The system calculates and displays a countdown timer based on an empirically measured execution speed of approximately 3-5 seconds per animal.
- **Cancellability:** A persistent `[Cancel]` button allows the user to abort the network request at any time. If cancelled during an auto-split sequence, any partial results already resolved are gracefully rendered.

##### 101.5.2 Result Parsing & Display

Once the Gemini API returns the structured JSON, the local client parses the response, splitting the narrative by animal names or section markers. The output is then rendered into individual, expandable UI cards natively bound to each respective animal. This critical architectural step ensures that the individual context is maintained, allowing the farmer to launch follow-up AI chat queries specifically for one of the analyzed animals seamlessly.

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

**Module:** 102. Lactation-Based Age Estimation Logic **Version Baseline:** V11.4.6 (Production Ready) **Component Type:** Business Logic, Algorithmic Engine & Data Integrity **Architectural Role:** Reverses-engineers a "Biological Date of Birth" for purchased adult livestock with unknown histories, ensuring that age-dependent features (like alerts, vaccination schedules, and health metrics) remain functional and biologically plausible without requiring precise historical records. **Dependencies:** Animal Master System, Breeding Module, Data Validation Engine (Categories A-F), UI Component Library (Confidence Indicators).

---

#### 102.1 System Overview & Strategic Purpose

Lactation-Based Age Estimation is an intelligent calculation feature introduced in V11.3, specifically designed to address the "History Gap" for Purchased Animals where the exact Date of Birth (DOB) is often unknown. Dairy farmers frequently purchase adult cattle with only anecdotal knowledge of their reproductive history (e.g., "She has calved twice").

If forced to guess an exact date, users input inaccurate data that permanently skews the farm's demographic reporting. This module allows the system to generate a "Best Guess" DOB based on the animal's reproductive history, ensuring that age-dependent features remain fully functional without precise birth records.

#### 102.2 The "Biological Clock" Algorithm

When the exact DOB is unknown, the system's algorithmic engine reverse-engineers a "Biological DOB" using standard dairy lifecycle metrics.

##### 102.2.1 Core Formula & Constants

The system relies on biological baselines to calculate age when specific lactation data is provided. The default standard model operates on the following assumptions:

- **Assumption A (First Calving):** Occurs at **24 months** of age.
- **Assumption B (Inter-Calving Interval):** Averages **12 months**.
- **Standard Equation:** `Estimated Age (Months) = 24 + ((Lactation Number - 1) * 12)`.
- **Derived DOB:** `DOB = Today - (Estimated Age * 30.4 days)`.

*Note: Depending on system configurations for specific breeds/species, alternate constants may be applied by the logic engine, such as assuming First Calving at 30 Months for Cows or 40 Months for Buffaloes, coupled with a 15-month Calving Interval.*

##### 102.2.2 Calculation Example

- **Input:** The farmer enters *"3rd Lactation"* during the Quick Entry mode.
- **Math:** `24 + ((3 - 1) * 12) = 24 + 24 = 48 Months`.
- **Result:** The system determines the animal is approximately 4 years old, setting the estimated DOB to exactly 4 years prior to the current date.

#### 102.3 The Confidence Hierarchy (Priority Logic)

The system calculates age using a multi-tiered "waterfall" priority method, stopping at the highest quality data point provided by the user.

##### Priority 1: Explicit DOB (High Confidence)

- **Condition:** The exact Date of Birth is provided by the farmer.
- **Calculation:** `Age = Today - DOB`. No estimation is required.

##### Priority 2: Lactation + Age Group (Medium-High Confidence)

- **Condition:** Both the Lactation Number and an Age Group (e.g., "Adult") are provided.
- **Calculation:** The system applies the Lactation Formula to derive the estimated DOB.
- **Cross-Validation Check:** The system verifies if the calculated age conflicts with the selected Age Group.
- **Conflict Scenario:** If the user manually selects "Heifer" (13-24 months) but enters "3rd Lactation" (requiring 46+ months), the system throws a warning: *"⚠️ Age group and lactation don't match. Lactation suggests older animal."*.
- **Resolution:** The system recommends updating the age group to 'Adult' but allows the save to proceed with a `age_lactation_mismatch: true` metadata flag.

##### Priority 3: Lactation Only (Medium Confidence)

- **Condition:** The farmer knows the lactation history but is unsure of the specific age group.
- **Calculation:** Uses the Lactation Formula to derive an estimated DOB of 36 months for a 2nd Lactation animal.
- **Action:** The system automatically fills the Age Group as "Adult".
- **Display:** Renders as *"Age: \~3 years (from lactation)"*.

##### Priority 4: Age Group Only (Low-Medium Confidence)

- **Condition:** Neither DOB nor Lactation history is known.
- **Calculation:** The system estimates the DOB based on the midpoint of the selected Age Group.
- **Midpoint Logic:** Calf = 3 months, Weaner = 9 months, Heifer = 18 months, Adult = 36 months (Default).
- **Display:** Renders as *"Age: \~1 year 6 months (estimated)"*.

##### Priority 5: Neither Provided (Low Confidence)

- **Condition:** No age, group, or lactation data is supplied.
- **Calculation:** Estimated age is set to "Unknown".
- **Display:** The `DOB` is logged as `null`.

#### 102.4 Dynamic Calibration ("Self-Healing" Data)

The initial age estimation is not a static endpoint. The system continuously refines the "Biological DOB" when verifiable, real-world events occur on the farm.

- **Trigger Mechanism:** A "Purchased" animal possessing an Estimated DOB records her first on-farm Calving event.
- **Analysis:** The system observes the interval between the previously estimated calving timeframe and the new, actual calving event.
- **Correction Engine:** If the interval implies the animal is actually younger or older than originally estimated (e.g., a significantly shorter interval than the standard 12 months), the system silently adjusts the underlying DOB to align perfectly with the new, verified biological timeline.
- **Metadata Upgrade:** The internal `dob_accuracy` flag is upgraded from `ESTIMATED` to `REFINED`, subsequently increasing the UI Confidence Score. The system appends an audit note: *"Age estimate refined based on first calving observation"*.

#### 102.5 Visual Communication (UI Specifications)

Farmers must easily understand *why* the application assigns a specific age to an animal and the reliability of that data.

##### 102.5.1 The Confidence Scoring Display

A visual dot system is rendered adjacent to the Age field on the Individual Animal Profile to communicate data reliability.

- **High (●●●●●):** Actual DOB provided; represents verified birth on the farm.
- **Medium-High (●●●●○):** Lactation and Age Group provided and mathematically match.
- **Medium (●●●○○):** Calculated from Lactation data only. Displays explanatory tooltip: *"Estimated from 3rd Lactation"*.
- **Low-Medium (●●○○○):** Estimated from Age Group selection with a wide range. Displays explanatory tooltip: *"Estimated from Age Group"*.
- **Low (●○○○○):** No information provided.

##### 102.5.2 Validation Conflict UI

When real-time input generates a biological impossibility during the estimation process, the UI actively guides the user to a resolution.

- **Trigger Scenario:** User selects **"Heifer"** (Max age 24m) but inputs **"3rd Lactation"** (Min age 48m).
- **UI Response:** A blocking error surfaces: *"Conflict Detected: An animal in 3rd lactation must be an Adult (\~4 years old). Change Group to 'Adult'?"*.
- **Action Command:** An actionable button labeled **\[Auto-Fix to Adult\]** is rendered, allowing immediate, one-tap remediation of the data conflict.

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

**Module:** 103. Cross-Script Transliteration (Search) **Version Baseline:** V11.4.6 (Production Ready) **Component Type:** Search & Linguistic Processing Engine **Architectural Role:** Acts as the "Phonetic Bridge" for client-side search engines, resolving the critical usability gap between English keyboard input and native script storage (Gujarati/Hindi), ensuring seamless data retrieval without requiring users to switch keyboard languages. **Dependencies:** `transliteration` npm package (PWA), Kotlin String Manipulators (Native Android), MiniSearch (PWA), Room FTS5 (Native Android).

---

#### 103.1 System Overview & Strategic Purpose

A major architectural challenge in rural dairy farming software is accommodating the linguistic reality of users who have mixed script literacy. A farmer may name an animal using the Gujarati script (e.g., "ગંગા"), but might attempt to search for that animal using an English keyboard by typing "Ganga". Standard text-matching algorithms inherently fail this operation.

To solve this "Ganga Problem," the Cross-Script Transliteration module establishes a phonetic bridge. It automatically translates keystrokes and stored strings across scripts, allowing users to find specific records instantaneously regardless of the script they are currently typing in. This feature is considered a "killer feature" for rural usability, as it drastically reduces the friction of data retrieval.

#### 103.2 Technical Stack & Constraints

The transliteration engine is engineered to maintain the application's strict offline-first, high-performance constraints on budget hardware.

- **PWA Implementation:** The progressive web app utilizes the `transliteration` npm package. This library was explicitly selected because of its highly optimized, ultra-lightweight footprint of just 2KB. It avoids the bloat of large internationalization libraries while providing robust support for Gujarati and Hindi to Latin character mapping.
- **Native Android Implementation:** For the native Android wrapper, the architecture relies on native Kotlin transliteration logic and string manipulators to process English keystrokes into matching Gujarati data strings.

#### 103.3 The Dual-Tokenization Pipeline

The core mechanism powering cross-script functionality is a dual-tokenization strategy executed entirely on the client device during data write operations.

##### 103.3.1 Normalization and Mapping

1. **Input Interception:** When a user creates or edits a text field (such as an animal's name), the system captures the raw string (e.g., "ગંગા").
2. **Phonetic Mapping:** The string is passed through a Transliteration Map. For example, Gujarati characters are mapped directly to their Latin equivalents (e.g., `{'ગ': 'g', 'ં': 'n', 'ા': 'a'}`), yielding the normalized Latin string "ganga".
3. **Token Generation:** The engine generates phonetic equivalents across the supported scripts, creating a comprehensive array structure. For example, the input "Ganga" will generate the array `search_tokens: ["ganga", "ગંગા", "गंगा"]`.

##### 103.3.2 Indexing and Storage

- This generated `search_tokens` array is appended to the animal's record as a hidden field.
- In the PWA, the MiniSearch engine indexes this hidden token array directly into its in-memory state.
- In the native Android build, database trigger hooks bind modifications in the Animal entity to automatically populate a Room FTS5 (Full-Text Search) virtual text-indexing table.

#### 103.4 Query Execution & Resolution Logic

The transliteration engine transforms how the search overlays and dropdowns resolve user input.

##### 103.4.1 Real-Time Query Matching

When a user begins typing in the search bar using an English keyboard (e.g., inputting "Gan"), the local search engine queries both the original fields and the hidden `search_tokens` array simultaneously.

- The query "Gan" successfully matches against the transliterated Latin token "ganga".
- Because "ganga" is securely linked to the original record, the engine returns the Gujarati record "ગંગા" in the UI.
- This works bi-directionally; a user typing "ગંગા" using a Gujarati keyboard will successfully retrieve a record explicitly named "Ganga" in English.

##### 103.4.2 Integration Points

This transliteration capability is deeply embedded across the application's search interfaces:

- **Global Search Overlay:** Users can type phonetically into the main search bar to retrieve animals, financial records, and activities.
- **Contextual List Search:** Search bars embedded at the top of specific list views instantly match cross-script inputs.
- **Searchable Dropdowns:** Virtual scrolling dropdowns (e.g., for animal selection or financial categories) utilize transliteration to power their fuzzy matching and prefix algorithms.

#### 103.5 Performance Benchmarks

To ensure the phonetic bridging does not degrade the user experience on low-end devices, strict performance targets are enforced:

- **Query Latency:** The system must resolve cross-script phonetic queries and return ranked matches in `<50ms` when scanning datasets of 1,000+ records.
- **Native Validation:** Android FTS5 MATCH operations specifically designed for these virtual tables are mathematically validated via JUnit to consistently execute under the 50ms threshold.

### DAIRY SATHI TECHNICAL SPECIFICATION DOCUMENT

**Module:** 104. Receipt Scanning & Compression Pipeline **Version Baseline:** V11.4.6 (Production Ready) **Component Type:** Advanced Data Ingestion, AI Integration & Media Handling Pipeline **Architectural Role:** Automates the extraction of structured data from physical cooperative receipts and invoices, utilizing an aggressive client-side compression engine and the Gemini Vision API to reduce manual data entry friction while operating efficiently on restricted 2G/3G rural networks. **Dependencies:** Gemini Vision API (`gemini-1.5-flash`/`gemini-pro-vision`), Device Camera API, Browser Image Compression API, Firebase Storage, Network Status API, IndexedDB.

---

#### 104.1 System Overview & Strategic Purpose

The Receipt Scanning & Compression Pipeline is a foundational utility designed to support the "Sold-First" milk allocation method and the financial transaction system. By digitizing physical thermal paper receipts, the pipeline bridges the gap between physical cooperative payment slips and structured digital accounting. To overcome the severe bandwidth limitations inherent to rural Indian dairy farms, the system implements an aggressive client-side processing architecture, ensuring that raw, multi-megabyte camera files are structurally optimized and compressed before any cloud transmission is attempted.

#### 104.2 Camera Interface & Acquisition UX

The acquisition phase is designed to guide the user toward capturing optimal source material for optical character recognition (OCR).

- **Trigger & Permissions:** The workflow is initiated via a dedicated `[📷 Scan Receipt]` or `Upload Receipt/Invoice` button. The system requests camera permissions explicitly, providing a graceful fallback to manual entry if hardware access is denied.
- **Viewfinder Overlay:** The camera interface launches a full-screen live preview featuring a semi-transparent rectangular guideline box configured to a 2:3 aspect ratio. This overlay encourages strict vertical alignment of the slip.
- **Instructional Prompts:** On-screen directives prompt the user to "Position receipt within frame" and "Ensure text is clear and well-lit".
- **Hardware Controls:** The interface provides a large, primary circular capture button at the bottom-center (72px diameter), a flash toggle (if supported by the device hardware), and a cancel button.
- **Verification Preview:** Following image capture, a preview screen is rendered, prompting the user to evaluate text legibility and select either "Use This Image" or "Retake Photo".

#### 104.3 Client-Side Image Compression Engine

To prevent high data costs, network timeouts, and storage bloat, raw images must be processed exclusively on the client device's main thread or Web Worker prior to any API request. This multi-step processing sequence executes locally within 200–500 milliseconds.

- **Dimensional Resizing:** The raw 3–5 MB image (often capturing resolutions of \~4000x3000px) is proportionally downscaled so its maximum dimension does not exceed 1024 pixels. This maintains sufficient text clarity for an A4 document while drastically reducing the pixel matrix.
- **Format & Quality Conversion:** The file is transcoded to JPEG or WebP formats, applying a lossy compression algorithm locked at 70% to 80% quality.
- **OCR-Specific Image Tuning:** For receipts designated for OCR, the pipeline executes additional binarization filtering. The image is converted to grayscale, and a contrast boost (+20%) is applied to maximize the visibility of faded text common on thermal cooperative slips. The image is also cropped strictly to the identified receipt area.
- **Metadata Stripping:** The system systematically strips all EXIF data (including GPS coordinates and device models) to ensure privacy and further reduce the byte payload.
- **Output Payload:** The resulting file size is aggressively reduced to between 80KB and 250KB, representing a 95% to 96% reduction in total data overhead. A visual "Optimizing image..." spinner masks this local computation.

#### 104.4 Network-Aware Upload Routing

The pipeline dynamically evaluates the user's connection utilizing the `navigator.connection.effectiveType` API to determine the appropriate upload routing strategy.

- **High Bandwidth (WiFi / 4G):** The compressed payload is dispatched immediately to the cloud with a 30-second request timeout.
- **Degraded Bandwidth (3G):** The interface triggers a warning state, displaying: "Slow connection detected. Analysis may take 15-30 seconds". The user is provided options to "Upload Now" or "Save Offline, Analyze Later".
- **Zero Connectivity (2G / Offline):** The network request is bypassed entirely. The compressed WebP/JPEG blob is serialized and persisted locally within IndexedDB. It is appended to the background synchronization queue, and the UI notifies the farmer that analysis will automatically resume and complete when connectivity is restored.

#### 104.5 Gemini Vision Data Extraction

Once the payload reaches the cloud, it is processed via the AI integration framework.

- **Model Selection:** The image is routed to the Google Gemini Vision API, specifically targeting the `gemini-1.5-flash` or `gemini-pro-vision` endpoints for optimal cost and latency efficiency. The model temperature is locked at 0.1 to enforce strictly deterministic outputs and prevent hallucinatory data generation.
- **Prompt Engineering:** A strict system prompt commands the AI to extract precise parameters: "You are a data extraction engine for Indian Dairy Receipts. Analyze the image and extract the following fields into a strict JSON format...".
- **Data Targets:** The engine targets Period Start/End Dates, Total Liters (Volume), Average Fat Percentage, SNF, Rate (Price per liter), and Total Net Amount.

#### 104.6 Form Hydration & Confidence Scoring

The returned JSON payload hydrates the associated user interface form (e.g., the Milk Recording Form) while surfacing a transparent, three-tier confidence validation system to ensure human oversight.

- **High Confidence (>95% probability):** Input fields are bordered in green, accompanied by a Green Checkmark (✓) and a "Verified" badge.
- **Medium Confidence (80–95% probability):** Fields are bordered in yellow and marked with a Yellow Warning Triangle (⚠) alongside a "Please verify" badge, prompting the user to double-check ambiguous text (e.g., distinguishing an "8" from a "3").
- **Low Confidence (<80% probability):** Fields are bordered in red, accompanied by a Red Flag (🚩) and a "Review carefully" badge. The system blocks the final save action until the user explicitly acknowledges or manually corrects these values.
- **UI Context:** A thumbnail of the scanned receipt remains docked at the top of the form under an "Imported from Receipt" banner, allowing users to tap and magnify specific regions of the original image for visual verification against the extracted digits.

#### 104.7 Storage Architecture, Audit Trail & Security

Processed receipts form the backbone of the farm's digital ledger and are securely preserved for compliance and dispute resolution.

- **Storage Hierarchy:** Compressed images are stored in Firebase Storage utilizing isolated, tenant-specific bucket paths, such as `farmers/{uid}/milk_slips/{year}/{month}/{record_id}.webp`.
- **Database Linkage:** The uploaded storage URL is bound directly to the `financial_transactions` or `production_records` table via the `receipt_photo_url` relational field.
- **Access Control:** Strict Firebase Security Rules (`auth.uid == $uid`) guarantee that buckets are entirely private and owner-exclusive. Public access is permanently disabled, and images are retrieved in-app exclusively via temporary signed URLs featuring a 1-hour expiration limit to prevent unauthorized hotlinking.
- **Economic Constraint:** API execution costs (\~\$0.0025 per receipt scan) are heavily monitored and mapped against the application's "Zero-Cost Strategy," drawing strictly from the "Critical Tier" quota allocation to fit within the 1,500 requests/day Gemini free tier.

#### 104.8 Exception Handling & Edge Case Fallbacks

The pipeline anticipates and gracefully intercepts visual, processing, and network failures.

- **Complete OCR Failure:** If the AI engine cannot detect structured text (e.g., due to extreme motion blur or scanning an irrelevant object), the transaction intercepts the null response. A modal alerts the user: "Could not read receipt clearly. Try again or enter manually?" and provides explicit `[Retake Photo]` or `[Manual Entry]` fallback pathways.
- **Partial Extraction:** If the receipt is torn or partially legible, successfully extracted metrics pre-fill the form, while unreadable fields are left blank. The missing inputs are highlighted in yellow with a contextual prompt stating, "Please enter manually".
- **Upload Timeout Handling:** If the upload process hangs indefinitely due to a dead network connection, the system triggers a timeout exception. A toast notification states, "Upload taking longer than expected," offering immediate recovery options including `[Keep Trying]`, `[Save Offline]`, or `[Reduce Quality & Retry]`.

---

Powered by [Gemini Exporter](https://www.ai-chat-exporter.com)