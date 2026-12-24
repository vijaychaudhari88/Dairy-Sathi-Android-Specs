**User**: Given response in app technical specification document format.

---

# DAIRY SATHI — INSURANCE MODULE SPECIFICATION

### Feature Addition to V11.4.6 | Complete Standalone Specification

---

## 1. MODULE OVERVIEW

**Feature Name:** Animal Insurance Management & Claims
**Module Code:** INS
**Schema Addition:** v3.3.0 (adds 2 new tables to existing v3.2.0 schema)
**New Tables:** 2 (insurance\_policies, insurance\_claims)
**New Alert Types:** 2 (total alert types becomes 16)
**New Screens:** 5
**Existing Screens Modified:** 5 (Animal Profile, Show All Activities, Show All Alerts, Dashboard, Financial Reports)
**New Settings Category:** 1 (Insurance Alerts — total becomes 18 categories)
**New Activity Types:** 3
**New Financial Categories:** 2

**Purpose:** Enable rural dairy farmers to record and manage livestock insurance policies per animal, track premium payments, monitor policy validity, file and track insurance claims, and receive proactive reminders — all fully offline-capable and integrated into existing animal management, financial, and alert workflows.

**Target Context:** Gujarat rural farmers commonly use government livestock insurance schemes such as Rashtriya Pashudhan Bima Yojana, state-specific Gujarat Pashudhan Bima Yojana, and private insurer products from National Insurance, New India Assurance, Oriental Insurance, United India Insurance, IFFCO-Tokio, and Bajaj Allianz. Premium payment is frequently a one-time advance payment covering the full policy term. Policy terms are typically 1, 2, or 3 years. Claims commonly involve death, accident, disease, or theft. Ear tag number is the primary identifier required by all insurers and is already captured in the animals table.

---

## 2. DATABASE SCHEMA v3.3.0

### 2.1 Table: insurance\_policies

**Purpose:** Stores one record per insurance policy per animal. One animal may have multiple policies across different insurers, coverage types, or time periods.

**Fields:**

`id` — Firebase Auto-ID (20-character base62 pushID, collision-resistant, lexicographically sortable, consistent with all other table IDs in v3.2.0 schema)

`farm_id` — Foreign key referencing farms table. Required. Used for multi-device sync scoping.

`animal_id` — Foreign key referencing animals table. Required. Cannot be null. Linking is mandatory — policies without an animal are not permitted.

`policy_number` — String, required, maximum 50 characters. The insurer-assigned policy number as it appears on the policy document. No uniqueness constraint enforced at database level (farmer manages duplicates with system warning).

`insurer_name` — String, required, maximum 100 characters. Free text with autocomplete suggestions from common insurer list. Stored as entered by farmer.

`scheme_type` — Enum: Government, Private. Required. Government includes central and state government-sponsored schemes. Private includes all commercial insurers.

`scheme_name` — String, optional, maximum 150 characters. Specific scheme name such as "Rashtriya Pashudhan Bima Yojana" or "Cattle Insurance — Comprehensive Plan". Stored for reference and display.

`coverage_types` — Array of enum values: Death, Accident, Disease, Theft. Minimum one value required. Stored as array for multi-select support. Display as comma-separated badges on UI.

`sum_insured_amount` — Numeric (decimal, 2 places), required, must be greater than zero. Maximum supported value 9,999,999 (₹99 lakhs). Represents the maximum claim amount the insurer will pay.

`policy_term_years` — Integer, nullable. Values: 1, 2, 3, 4, 5. When set, policy\_end\_date is auto-calculated as policy\_start\_date plus policy\_term\_years years. If null, policy\_end\_date is set manually (Custom mode).

`policy_start_date` — Date (ISO 8601 date, no time component), required. The date from which coverage begins.

`policy_end_date` — Date (ISO 8601 date, no time component), required. The date on which coverage ends. Auto-calculated from policy\_start\_date + policy\_term\_years when term is selected. Editable only in Custom mode.

`premium_payment_type` — Enum: One\_Time, Recurring. Required. Determines whether premium alert system is activated.

`premium_amount` — Numeric (decimal, 2 places), optional. The total premium amount for One\_Time policies or the per-period amount for Recurring policies. Stored for record and financial transaction creation.

`premium_frequency` — Enum: Annual, Semi\_Annual, Quarterly. Nullable. Only applicable when premium\_payment\_type is Recurring. Null when One\_Time.

`premium_paid_date` — Date (ISO 8601), nullable. The date the one-time premium was paid. Applicable only for One\_Time policies. Used to create the linked expense transaction.

`next_premium_due_date` — Date (ISO 8601), nullable. Only populated for Recurring policies. Null for One\_Time policies. Updated each time a premium payment is recorded — incremented by the frequency interval.

`ear_tag_number` — String, read-only copy from animals table at time of policy creation. Stored here for insurance document verification purposes. Not updated if animal tag changes (historical record of tag at policy creation).

`agent_name` — String, optional, maximum 100 characters. Insurance agent or government scheme representative name.

`agent_contact` — String, optional, maximum 15 characters. Phone number of agent or insurer helpline.

`policy_document_photo_url` — String, nullable. Firebase Storage URL of compressed policy document photo. Compressed to 95% reduction per existing image strategy.

`status` — Enum: Active, Expired, Cancelled, Claim\_Filed, Claim\_Settled. System-managed with farmer override option for Cancelled. Active is default at creation. Expired is set automatically when policy\_end\_date passes. Claim\_Filed is set when first claim is filed. Claim\_Settled is set when claim reaches Paid status (reverts to Active or Expired depending on current date vs end date).

`notes` — String, optional, maximum 500 characters. Free text for any additional farmer notes.

`user_recorded_at` — ISO 8601 datetime with timezone. Device local time at record creation. Used for display.

`server_normalized_at` — ISO 8601 UTC datetime. Server-normalized time. Used for chronological validation and conflict resolution per dual-timestamp architecture.

`created_by_device_id` — String. Device identifier for conflict resolution.

`sync_status` — Enum: Synced, Pending, Conflict. Managed by sync engine.

`is_deleted` — Boolean, default false. Soft delete flag. 30-day restoration window per recursive soft delete protection policy.

`schema_version` — String, value "3.3.0". For migration tracking.

---

### 2.2 Table: insurance\_claims

**Purpose:** Stores one record per claim filed against a policy. One policy may have multiple claims.

**Fields:**

`id` — Firebase Auto-ID, same generation strategy as all other tables.

`farm_id` — Foreign key referencing farms table. Required.

`policy_id` — Foreign key referencing insurance\_policies table. Required. Cannot be null.

`animal_id` — Foreign key referencing animals table. Required. Denormalized for efficient querying without joining through policies.

`claim_number` — String, optional, maximum 50 characters. Insurer-assigned claim reference number. Optional at filing time (farmer may not have it yet) but encouraged to add once received.

`claim_type` — Enum: Death, Injury, Disease, Theft. Required. Matches against coverage\_types on the linked policy — system warns if claim type is not covered under the policy but does not block.

`incident_date` — Date (ISO 8601), required. The date the incident (death, injury, disease onset, theft) occurred. Validated to fall within policy\_start\_date and policy\_end\_date inclusive. Cannot be a future date.

`incident_description` — String, required, minimum 20 characters, maximum 1000 characters. Farmer's description of the incident. Used in AI-assisted description generation.

`claim_filed_date` — Date (ISO 8601), nullable. The date the claim was formally submitted to the insurer. Set when status changes from Draft to Filed. Defaults to current date when filing.

`claim_amount_requested` — Numeric (decimal, 2 places), required. Must be greater than zero and cannot exceed sum\_insured\_amount of the linked policy. Validated on save.

`claim_amount_approved` — Numeric (decimal, 2 places), nullable. Populated when status changes to Approved or Partially\_Approved. Cannot exceed claim\_amount\_requested.

`claim_amount_received` — Numeric (decimal, 2 places), nullable. Populated when status changes to Paid. Cannot exceed claim\_amount\_approved. Triggers auto-creation of income transaction in financial\_transactions table.

`status` — Enum: Draft, Filed, Under\_Review, Approved, Partially\_Approved, Rejected, Paid. Draft allows incomplete information. Filed indicates formal submission to insurer. Under\_Review indicates insurer is processing. Approved/Partially\_Approved/Rejected are insurer decisions. Paid is final state — record becomes read-only after Paid.

`rejection_reason` — String, nullable, maximum 500 characters. Required when status changes to Rejected. Stores insurer's stated reason.

`vet_certificate_photo_url` — String, nullable. Firebase Storage URL. Compressed photo of veterinary certificate.

`death_certificate_photo_url` — String, nullable. Firebase Storage URL. Applicable for Death claims.

`post_mortem_report_photo_url` — String, nullable. Firebase Storage URL. Applicable for Death claims.

`incident_photo_urls` — Array of strings, nullable, maximum 5 URLs. Firebase Storage URLs of incident scene or condition photos.

`bank_account_number` — String, optional, maximum 20 characters. For claim settlement. Stored encrypted in transit.

`bank_ifsc` — String, optional, exactly 11 characters. Validated against standard IFSC format pattern on input.

`settlement_date` — Date (ISO 8601), nullable. Populated when status changes to Paid. The date the settlement amount was received.

`adjuster_name` — String, optional, maximum 100 characters. Insurance adjuster or surveyor name assigned to the claim.

`adjuster_contact` — String, optional, maximum 15 characters. Adjuster phone number.

`follow_up_date` — Date (ISO 8601), nullable. Farmer-set reminder date to follow up with insurer. Drives follow-up reminder in notification system.

`linked_deceased_record_id` — String, nullable. References the status change record in the activities table when animal was marked Deceased. Auto-linked when claim\_type is Death and a matching deceased record exists for this animal within 7 days of incident\_date.

`status_history` — Array of objects stored as JSON: each entry contains status value, changed\_date, changed\_by\_device\_id, and note. Append-only. Provides complete audit trail of status transitions.

`notes` — String, optional, maximum 1000 characters. Running notes log. Farmer can append notes at any stage.

`user_recorded_at` — ISO 8601 datetime with timezone.

`server_normalized_at` — ISO 8601 UTC datetime.

`created_by_device_id` — String.

`sync_status` — Enum: Synced, Pending, Conflict.

`is_deleted` — Boolean, default false. Soft delete with 30-day restoration.

`schema_version` — String, value "3.3.0".

---

### 2.3 IndexedDB Compound Indexes (additions to existing 12 indexes)

`[farm_id, animal_id, status]` — Supports animal profile insurance card query and active policy lookup.

`[farm_id, status, policy_end_date]` — Supports expiring soon filter and alert generation.

`[farm_id, next_premium_due_date, status]` — Supports premium due alert generation for Recurring policies.

`[farm_id, policy_id]` — Supports claims lookup by policy.

`[farm_id, animal_id, claim status]` — Supports active claims display on animal profile.

Total indexes becomes 17 (was 12).

---

### 2.4 MiniSearch Index Extension

Insurance policies indexed on: insurer\_name, scheme\_name, policy\_number, animal name (denormalized at index build time). Supports cross-script transliteration consistent with existing MiniSearch implementation. Search queries return under 50ms for up to 1000 policies.

---

## 3. BUSINESS RULES

### 3.1 Policy Creation Rules

Rule A: animal\_id is mandatory. Policy cannot be saved without linking to an existing animal in the farm's animals table.

Rule B: policy\_end\_date must be strictly after policy\_start\_date. Minimum policy duration is 1 day. Typical minimum is 1 year for livestock insurance.

Rule C: When policy\_term\_years is set, policy\_end\_date is auto-calculated as policy\_start\_date plus the exact number of years using calendar arithmetic (accounts for leap years). The calculated end date is displayed as read-only with a label indicating it is auto-calculated. Farmer can switch to Custom term to override.

Rule D: sum\_insured\_amount must be greater than zero. System displays a warning if sum insured is less than ₹5,000 (unusually low for livestock) but does not block save.

Rule E: For One\_Time premium\_payment\_type, next\_premium\_due\_date is set to null and remains null permanently. No premium alert is generated. The premium\_amount records what was paid and premium\_paid\_date records when.

Rule F: For Recurring premium\_payment\_type, next\_premium\_due\_date is required. It is initially set to policy\_start\_date plus one frequency period. Each time a premium payment is recorded, next\_premium\_due\_date advances by one frequency period automatically.

Rule G: Duplicate detection — when farmer adds a policy, system checks for existing active policies on the same animal from the same insurer with overlapping date ranges. If found, a non-blocking warning dialog appears: "A policy from \[Insurer\] for \[Animal\] already exists covering this period. Do you want to add another policy?" Farmer can proceed or cancel.

Rule H: ear\_tag\_number is copied from animals table at policy creation time and stored as a snapshot. This historical record is never auto-updated, as the tag number on the actual policy document is what matters for claims — any tag change on the animal record after policy creation does not affect the stored ear\_tag\_number on the policy. A visual note in the policy detail informs the farmer of this behavior.

Rule I: When an animal's status changes to Sold, Deceased, or Transferred, all Active insurance policies for that animal are flagged with a soft warning in the policy list ("Animal archived — review policy"). The policy status itself is not auto-changed. Farmer must manually cancel or let it expire.

Rule J: Policy status transitions are system-managed: Active (at creation if start date is today or past) → Expired (auto, when current date passes end date, evaluated client-side on app load) → Cancelled (manual, farmer action). Claim\_Filed and Claim\_Settled are claim-driven transitions described under claim rules.

---

### 3.2 Claim Creation and Management Rules

Rule A: A claim can only be created against a policy with status Active or Claim\_Filed. Expired and Cancelled policies do not accept new claims. System shows an explanatory message if farmer attempts to file against an expired policy.

Rule B: incident\_date must fall within the policy's coverage period (between policy\_start\_date and policy\_end\_date inclusive). If incident\_date is outside this range, a blocking validation error prevents saving: "The incident date \[date\] is outside this policy's coverage period (\[start\] to \[end\])."

Rule C: incident\_date cannot be a future date. Validated against server\_normalized\_at.

Rule D: claim\_amount\_requested must be greater than zero and cannot exceed the linked policy's sum\_insured\_amount. If the combined total of all approved claims on a policy would exceed sum\_insured\_amount, a non-blocking warning is shown but save is not blocked (farmer manages this with insurer).

Rule E: When claim\_type is Death, the system automatically checks for a deceased status change record on the same animal within 7 days of the incident\_date. If found, a confirmation prompt appears: "This claim appears related to \[Animal\]'s death record on \[date\]. Link them? This helps with record keeping." Farmer confirms or skips. If linked, linked\_deceased\_record\_id is populated.

Rule F: claim\_type is warned (not blocked) if the selected type is not in the linked policy's coverage\_types array. Warning message: "This policy does not list \[claim type\] as a covered risk. Verify with your insurer before filing."

Rule G: Status transitions follow a strict forward-only path with one exception: Draft → Filed → Under\_Review → Approved or Partially\_Approved or Rejected → Paid. Rejected is terminal. Paid is terminal and makes the record read-only. The only backward transition allowed is Filed → Draft (if farmer needs to edit before formal submission). All other backward transitions are blocked with the message "This status change cannot be reversed."

Rule H: When status changes to Paid, claim\_amount\_received is required and must be greater than zero. Settlement\_date is required. On save, the system auto-creates an Income transaction in financial\_transactions table with category "Insurance Claim Settlement", amount equal to claim\_amount\_received, date equal to settlement\_date, linked\_record\_id pointing to this claim's id, and source\_type set to "auto\_generated".

Rule I: When a claim's status changes to Filed, the linked policy's status auto-updates to Claim\_Filed.

Rule J: When a claim reaches Paid or Rejected status, the linked policy's status auto-updates back to Active (if current date is within policy coverage period) or Expired (if current date is past policy\_end\_date).

Rule K: Multiple simultaneous claims are permitted on one policy. Policy status is Claim\_Filed as long as any claim is in Draft, Filed, Under\_Review, Approved, or Partially\_Approved state. Policy returns to Active/Expired only when all claims are in Paid or Rejected state.

Rule L: When a claim is in Draft state, all fields are editable. When status is Filed or beyond, incident\_date, claim\_type, and claim\_amount\_requested become read-only. Documents, notes, adjuster details, and bank details remain editable until Paid status.

Rule M: IFSC code is validated on input: must be exactly 11 characters, first 4 characters alphabetic (bank code), 5th character is zero, last 6 characters alphanumeric. Invalid format shows inline error.

---

### 3.3 Financial Transaction Auto-Creation Rules

When a policy is created with One\_Time premium payment type and premium\_amount is provided and premium\_paid\_date is provided: system auto-creates an Expense transaction in financial\_transactions with category "Insurance Premium", amount equal to premium\_amount, date equal to premium\_paid\_date, linked\_record\_id pointing to the policy id, source\_type "auto\_generated", and note "Premium for \[insurer\_name\] policy \[policy\_number\] — \[animal name\]".

When a Recurring premium payment is recorded through the premium payment action (available from the alert quick action or policy detail screen): system auto-creates an Expense transaction with category "Insurance Premium", amount equal to premium\_amount, date equal to payment date entered, linked\_record\_id pointing to the policy id, source\_type "auto\_generated". After creating the transaction, next\_premium\_due\_date on the policy advances by one frequency period.

When a claim status changes to Paid: system auto-creates an Income transaction with category "Insurance Claim Settlement", amount equal to claim\_amount\_received, date equal to settlement\_date, linked\_record\_id pointing to the claim id, source\_type "auto\_generated", note "Claim settlement for \[claim\_type\] — \[animal name\] from \[insurer\_name\]".

All auto-created transactions appear in Show All Activities with AUTO-GENERATED badge and cannot be edited directly. Edit link redirects to the source record (policy or claim) per existing auto-generated activity behavior.

---

## 4. ALERT TYPES 15 AND 16

### Alert 15: Insurance Premium Due

Applicability: Only for insurance\_policies where premium\_payment\_type is Recurring. Never generated for One\_Time policies.

Trigger logic computed client-side on app load and sync, consistent with existing alert computation approach (no Firebase writes for alert fields per v3.2.0 optimization):

- 45 days before next\_premium\_due\_date: Yellow alert
- 15 days before next\_premium\_due\_date: Orange alert
- On next\_premium\_due\_date and every day after until payment recorded: Red alert with escalating overdue count

Alert title: "Insurance Premium Due" Line 2 (status detail): "Premium ₹\[amount\] due \[date\] | Overdue by X days" (Red) or "Due in X days | \[date\]" (Yellow/Orange) Line 3 (context): "Policy: \[policy\_number\] | Insurer: \[insurer\_name\] | Animal: \[name\] (\[tag\])"

Quick Action button: "Record Premium Payment" — opens a minimal form with Payment Date (default today) and Amount (pre-filled from policy premium\_amount, editable). On save, creates expense transaction and advances next\_premium\_due\_date. Alert auto-clears immediately.

Snooze: Available, all standard durations. Snooze does not affect alert recalculation — alert will reappear at snooze expiry if premium still unpaid.

Dismiss: Not available. Premium is a financial obligation. Dismiss button is hidden entirely for this alert type (unlike Vaccination alerts which allow dismissal).

Auto-clear: Immediately when next\_premium\_due\_date advances past current date (i.e., payment recorded).

---

### Alert 16: Policy Expiring Soon

Applicability: All insurance\_policies regardless of premium\_payment\_type, when status is Active or Claim\_Filed.

Trigger logic:

- 45 days before policy\_end\_date: Yellow alert
- 15 days before policy\_end\_date: Orange alert
- 1 to 7 days before policy\_end\_date: Red alert
- On and after policy\_end\_date (if policy not renewed): policy auto-status changes to Expired, alert stops generating (policy is now Expired, not Active)

Alert title: "Insurance Policy Expiring Soon" Line 2: "Expires in X days | \[policy\_end\_date\]" or "Expires today" Line 3: "Policy: \[policy\_number\] | Insurer: \[insurer\_name\] | Coverage: \[types\] | Animal: \[name\] (\[tag\]) | Sum Insured: ₹\[amount\]"

Quick Action button: "Renew / Update Policy" — opens the Edit Policy form for this policy, pre-focused on policy\_end\_date field. Farmer updates end date (and any other changed terms) and saves. On save, alert auto-clears.

Snooze: Available.

Dismiss: Available. Some farmers may knowingly choose not to renew. Dismiss moves to dismissed archive with optional reason. Dismissed policy expiry alerts are archived (not re-generated for same policy unless policy is edited and re-saved).

Auto-clear: When policy\_end\_date is updated to a future date beyond the trigger threshold.

---

### Integration with Existing Alert Infrastructure

Both new alert types fully participate in:

- Alert statistics card on Show All Alerts screen (counts included in totals)
- Priority-based sorting (Red → Orange → Yellow)
- Quick filter tabs (All, Overdue, Today, Upcoming)
- Comprehensive filter panel — both new types appear under Section 2 (Alert Type) multi-select, grouped under a new "Insurance" category header within the filter list
- Bulk management (snooze selected, export selected)
- Export with AI summaries
- Settings → Insurance Alerts for configuration

---

## 5. NEW SCREENS

### Screen: Insurance List (Farm-Wide View)

Route: `/insurance` Access: Hamburger menu → Insurance (new menu item with 🛡️ icon), Dashboard insurance shortcut card, Animal Profile Insurance card "View All Policies" link.

**Header:** Fixed at top. Title "Insurance" with total active policy count badge. Right section: Search icon (opens search overlay), Filter icon (opens filter panel), Add Policy button (+).

**Summary Statistics Card (non-collapsible, always visible below header):** Four-column grid. Column 1: Total active policies count (blue). Column 2: Total sum insured — sum of sum\_insured\_amount across all active policies (green, ₹ formatted). Column 3: Premiums due this month — count of premium due alerts active (orange). Column 4: Active claims — count of claims in non-terminal status (red/orange). Each column is tappable and applies corresponding filter to the list below.

**Quick Filter Tabs (below stats card):** Four tabs: All | Active | Expiring Soon (within 45 days) | Claims Active. Tab badges show counts. Default tab is All.

**Active Filters Display (conditional, below tabs):** Scrollable chip row showing applied filters when filters are active. Clear All button at row end. Format and behavior identical to Show All Activities filter chips.

**Policy Card Design:** White background, 12px rounded corners, subtle shadow, 4px left border (color = policy status: green for Active, orange for Claim\_Filed, red for Expiring within 15 days, gray for Expired/Cancelled).

Left section: Animal photo (circular, 48px) with species placeholder emoji if no photo. Gender icon overlay.

Center section: Animal name (bold, 16px, primary color — tappable link to Animal Profile). Tag number in parentheses (gray, 14px). Insurer name (medium, 15px, dark). Coverage type badges (compact colored chips — Death in red, Accident in orange, Disease in yellow, Theft in purple). Sum Insured (bold, 16px, green, ₹ formatted).

Right section: Policy end date with days remaining (color coded: green >45 days, orange 15–45 days, red <15 days). Status badge. Claim indicator icon — shield with exclamation mark, colored by worst active claim status (orange if any claim in progress, green if last claim paid, hidden if no claims). More options icon (⋮).

Tap card: Opens Policy Detail screen. Long-press card: Activates selection mode (for bulk actions).

**More Options menu per card:** View Details, Edit Policy, Add Claim (disabled if status not Active or Claim\_Filed), Cancel Policy, Delete Policy.

**Sort Options:** Expiry Date (Soonest first — default), Animal Name A-Z, Insurer Name, Sum Insured (Highest first), Status.

**Empty State (no policies at all):** Shield illustration (large, centered). Title: "No Insurance Policies Yet". Subtext: "Add insurance policies to protect your animals. Insured animals give you financial security if something goes wrong." Primary button: \[Add First Policy\].

**Empty State (filter returns no results):** Standard no results pattern with Clear Filters button.

**FAB (Floating Action Button):** Fixed bottom-right, primary blue, plus icon, 56px diameter. Tap: Opens Add Policy form. Always visible.

---

### Screen: Add / Edit Insurance Policy Form

Route: `/insurance/add` or `/insurance/:policy_id/edit` Access: FAB on Insurance List, Quick Actions on Animal Profile (Add Insurance Policy option), Edit option on Policy Detail.

**Mode indicator:** Toggle at top of form — "Quick Entry" (default, shows required fields only) and "Detailed Entry" (shows all fields). Toggle is a segmented control. Switching modes preserves entered data — no data loss on toggle.

**Form Header:** Back button. Title: "Add Insurance Policy" or "Edit Insurance Policy". Save button (top-right, disabled until required fields complete).

**SECTION 1: ANIMAL (required)**

Animal selector — searchable dropdown. Shows animal photo (24px circular), name, tag, species, current status badge. Pre-filtered to Active animals only by default, with toggle to also show Archived. Pre-filled and locked if form is opened from a specific animal's profile. Displays ear tag note below selector: "Ear tag \[GJ-101\] will be recorded on this policy. Verify it matches your physical policy document." Read-only informational display.

**SECTION 2: INSURER DETAILS (required in Quick and Detailed)**

Insurer Name: Text input with tap-to-expand suggestion list showing common insurers — National Insurance Company, New India Assurance, Oriental Insurance, United India Insurance, IFFCO-Tokio General Insurance, Bajaj Allianz General Insurance, Government Scheme (Other). Selecting a suggestion fills the field. Farmer can type custom insurer name.

Scheme Type: Segmented toggle — Government / Private. Default: Government (most common for target users). When Government is selected, Scheme Name field shows a suggestions list including Rashtriya Pashudhan Bima Yojana, Gujarat Pashudhan Bima Yojana, and Other (type your own).

Scheme Name: Text input with suggestions based on Scheme Type selection. Optional in Quick Entry, shown in both modes.

Policy Number: Text input, required, maximum 50 characters. No keyboard-specific formatting — some policy numbers contain letters, slashes, and hyphens.

**SECTION 3: COVERAGE (required in Quick, shown in Detailed)**

Coverage Type: Multi-select checkbox group — Death, Accident, Disease, Theft. At least one required. Each option has a brief descriptor: Death (animal dies from any covered cause), Accident (injury from external event), Disease (illness not covered by standard health), Theft (animal stolen). In Quick Entry mode: shown as a horizontal pill row for space efficiency.

Sum Insured: Numeric input, required, ₹ prefix, 2 decimal places. Soft warning if below ₹5,000. Format helper shows value in words below field (e.g., "Forty-Five Thousand Rupees") — aids verification for low-literacy users consistent with app's farmer-friendly approach.

**SECTION 4: POLICY PERIOD (required in Quick and Detailed)**

Policy Start Date: Date picker, required. Default: today's date.

Policy Term: Segmented options — 1 Year, 2 Years, 3 Years, 4 Years, 5 Years, Custom. Required selection. Default: 1 Year. When any year option is selected, Policy End Date is auto-calculated and displayed below as read-only: "Policy ends on \[calculated date\] (auto-calculated from \[X\]-year term)." When Custom is selected, Policy End Date becomes an editable date picker.

Policy End Date: Read-only when term is selected (1-5 years). Editable date picker when Custom is selected. Always displayed. Must be after Policy Start Date.

**SECTION 5: PREMIUM (Quick Entry optional, Detailed Entry shown)**

Premium Payment Type: Prominent toggle — "One-Time Payment" / "Recurring Payments". Default: One-Time (most common for target users).

When One-Time is selected:

- Label changes to "Total Premium Paid (one-time)"
- Premium Amount: Numeric input, ₹ prefix
- Premium Paid Date: Date picker, default today
- Auto-creation note shown in a light blue info box: "A ₹\[amount\] expense will be automatically recorded when you save this policy."
- next\_premium\_due\_date field is hidden entirely
- No premium alert will be generated (note shown: "No premium reminders — one-time payment already made")

When Recurring is selected:

- Label: "Premium Amount per Period"
- Premium Amount: Numeric input, ₹ prefix
- Frequency: Segmented toggle — Annual / Semi-Annual / Quarterly
- Next Premium Due Date: Date picker. Auto-suggested as policy\_start\_date plus one frequency period. Editable.
- Alert preview shown: "You will receive a reminder 45 days before each premium due date"

**SECTION 6: AGENT & DOCUMENTS (Detailed Entry only)**

Agent Name: Text input, optional. Agent Contact: Numeric input with phone formatting, optional. Policy Document Photo: Camera/Gallery upload button. Shows thumbnail after upload. Compressed 95% before upload. Optional.

**SECTION 7: NOTES (Detailed Entry only)** Textarea, optional, 500 character limit, character counter.

**Footer Buttons:** \[Cancel\] secondary button (gray, left). Confirms discard if data entered. \[Save Policy\] primary button (blue, right). Disabled until required fields valid.

**Validation behavior:** Inline errors appear below each field immediately on blur (not on submit). Required field errors use red underline + error message. Non-blocking warnings use orange text below field.

**Save behavior:** On valid save — writes to IndexedDB immediately. Queues for Firebase sync. Creates expense transaction if One-Time premium with amount and date provided. Shows success toast: "Policy saved for \[animal name\]". Navigates to Policy Detail screen for the new policy.

---

### Screen: Policy Detail

Route: `/insurance/:policy_id` Access: Tap policy card on Insurance List. Insurance card on Animal Profile (tap policy entry). Links from claim screens.

**Header:** Back button (returns to Insurance List or Animal Profile depending on navigation source — breadcrumb-aware). Center: Policy number as title (truncated if long). Right: Edit icon and More options (⋮) menu. More options contains: Edit Policy, Add Claim, Cancel Policy, Export Policy Details, Delete Policy.

**Status Banner (below header, always visible):** Full-width colored bar. Green for Active, orange for Claim\_Filed, amber for expiring within 15 days, gray for Expired, red for Cancelled. Text: "\[Status\] — \[contextual message\]". Examples: "Active — Coverage until Oct 31, 2026 (305 days remaining)", "Expiring Soon — Renews or expires in 12 days", "Expired — Coverage ended Nov 1, 2024".

**Card 1: Policy Overview (always expanded, non-collapsible)**

Insurer name (large, bold, 20px). Scheme name below insurer (gray, 14px). Coverage type badges (colored chips). Sum Insured: prominently displayed (28px, bold, green, ₹ formatted). Policy period: "Nov 1, 2024 → Oct 31, 2026" with term label "(2-year policy)". Days remaining countdown: color-coded number with label.

**Card 2: Premium Details (collapsible, default expanded)**

Payment Type badge: "ONE-TIME PAYMENT" (green badge) or "RECURRING — \[Frequency\]" (blue badge). This is the primary quick indicator.

For One-Time: "Total Premium: ₹3,000 paid on Nov 1, 2024". Linked expense transaction shown as tappable row: "₹3,000 expense — view in financial records →". Note: "No further premium payments due — fully paid for the policy term."

For Recurring: Premium amount per period, frequency, next due date with days countdown (color-coded). Premium payment history: list of all auto-created expense transactions linked to this policy, chronological, showing amount and date of each payment. \[Record Premium Payment\] button shown at bottom of section — opens minimal payment form (date + amount, pre-filled from policy, saves and auto-advances next\_premium\_due\_date).

**Card 3: Animal Details (collapsible, default expanded)**

Animal photo (80px circular). Name (bold, 18px, blue — tappable link to Animal Profile). Tag number, breed, species, age, current status. Ear tag note: "Ear tag recorded on policy: \[tag\] — verify this matches your policy document." \[View Animal Profile\] tappable link.

**Card 4: Documents (collapsible, default collapsed)**

Policy document photo thumbnail (if uploaded): tap to full-screen viewer with pinch-zoom, download, and share options. Placeholder with upload button if no document. \[Add/Replace Document\] button.

**Card 5: Claims (collapsible, default expanded if claims exist, hidden if no claims)**

Header shows claim count: "Claims (2)". Each claim shown as a compact card within the section: claim type icon + type label, incident date, amount requested, status badge (color-coded), days since filed. Tap claim card: navigates to Claim Detail screen. \[Add New Claim\] button at bottom of section, disabled if policy status is Expired or Cancelled with tooltip "Cannot file claims on an expired policy."

**Footer Actions (fixed bottom bar):**

\[Add Claim\] primary button (blue, full width or 60% width). \[Edit Policy\] secondary button (outline, remaining width). Both buttons shown unless policy is Expired or Cancelled, in which case \[Add Claim\] is hidden.

---

### Screen: Add Insurance Claim Form

Route: `/insurance/:policy_id/claim/add` Access: Policy Detail footer \[Add Claim\] button. Animal Profile Quick Actions "File Insurance Claim" option. More options on policy card.

**Header:** Back button. Title: "File Insurance Claim". Save as Draft button (top-left, secondary). Submit Claim button (top-right, primary blue, enabled when required fields complete).

**Policy Summary Banner (read-only, top of form):** Light blue background card showing: Insurer name, Policy number, Coverage types, Sum Insured, Validity period. Non-interactive — for farmer reference while filling the form.

**Animal Banner (read-only):** Animal photo, name, tag, current status. Non-interactive.

**SECTION 1: INCIDENT DETAILS (required)**

Claim Type: Radio button group with icons — 💀 Death, 🤕 Injury, 🦠 Disease, 🔒 Theft. Each option has a one-line descriptor. If selected type is not in the linked policy's coverage\_types, orange warning box appears below: "This policy does not list \[type\] as covered. Check with your insurer before filing." Farmer can still proceed.

Incident Date: Date picker, required. Validated to be within policy coverage period and not future. If date is outside coverage period, red error shown: "Incident date must be within policy coverage period (\[start\] to \[end\])."

Death-claim detection (automatic): When Claim Type is Death and Incident Date is selected, system searches for deceased status change records on this animal within 7 days of Incident Date. If found, a light blue suggestion box appears: "This appears related to \[Animal\]'s death record on \[date\]. Link them for better record keeping?" with \[Yes, Link\] and \[No, Skip\] buttons. Tapping Yes populates linked\_deceased\_record\_id.

Incident Description: Textarea, required, minimum 20 characters, maximum 1000 characters. Placeholder: "Describe what happened in detail — date, symptoms, circumstances, what treatment was given, and outcome." Character counter shown. AI suggestion button (sparkle icon ✨) inside the textarea — tapping it opens AI assistant pre-loaded with the animal's health history and prompts: "Based on \[Animal\]'s health records, here's a suggested incident description for your \[claim type\] claim. Edit as needed before submitting."

**SECTION 2: CLAIM AMOUNT (required)**

Claim Amount Requested: Numeric input, ₹ prefix, required. Helper text: "Maximum claimable: ₹\[sum\_insured\_amount\]". Real-time validation — if amount exceeds sum insured, red error shown immediately. Value in words shown below field.

**SECTION 3: DOCUMENTS (encouraged, not required for Draft)**

Veterinary Certificate: Camera/gallery upload. Shows thumbnail after upload. For all claim types. Labeled "Strongly recommended — most insurers require this."

Death Certificate: Camera/gallery upload. Shown only when Claim Type is Death. Labeled "Required for death claims by most insurers."

Post-Mortem Report: Camera/gallery upload. Shown only when Claim Type is Death. Labeled "Required if post-mortem was conducted."

Incident Photos: Multi-photo upload, up to 5 photos. Camera/gallery/file picker. Shows thumbnail grid. Each removable with X button. Labeled "Photos of the incident, injury, or condition."

Document completeness indicator: Progress bar or checklist showing which recommended documents are uploaded for the selected claim type.

**SECTION 4: CLAIM REFERENCE (optional)**

Claim Number: Text input. Note: "You can add this later once the insurer assigns a claim number." Adjuster Name: Text input. Adjuster Contact: Phone number input.

**SECTION 5: BANK DETAILS FOR SETTLEMENT (optional)**

Explainer: "Add your bank details so settlement payment can be sent directly. You can also add this after filing." Bank Account Number: Numeric input, masked for privacy (shows last 4 digits after entry). IFSC Code: Text input, uppercase forced, real-time format validation.

**SECTION 6: FOLLOW-UP (optional)**

Follow-up Date: Date picker. Note: "Set a date to remind yourself to check claim status with the insurer."

**SECTION 7: NOTES (optional)**

Textarea, 1000 character limit.

**Footer:**

\[Save as Draft\] secondary button: Saves with status Draft. Skips required field validation for Description minimum length and document requirements. Policy\_id, animal\_id, claim\_type, and incident\_date are still required even for Draft.

\[Submit Claim\] primary button: Validates all required fields, sets status to Filed, sets claim\_filed\_date to today. Shows confirmation dialog: "Submit this claim to \[Insurer Name\]? Once submitted, some fields cannot be changed." Buttons: Cancel / Yes, Submit.

---

### Screen: Claim Detail & Status Tracker

Route: `/insurance/:policy_id/claim/:claim_id` Access: Tap claim entry in Policy Detail Claims card. Animal Profile Insurance card active claim link. Show All Activities claim entries.

**Header:** Back button (returns to Policy Detail). Title: "Insurance Claim". Status badge (color-coded, large). More options (⋮) menu: Edit Claim, Update Status, Add Documents, Delete Claim.

**Status Progress Tracker (always visible, below header):**

Vertical timeline showing: Draft → Filed → Under Review → Approved / Partially Approved / Rejected → Paid

Each step shown as a node on the timeline. Completed steps: filled circle (primary color) with checkmark and completion date. Current step: pulsing filled circle with "Current" label. Future steps: empty circle with gray border. Rejected is shown as a red terminal node branching from the main line. Partially Approved shown as a yellow node.

For Rejected status: timeline ends at Rejected node. Red color. Rejection reason displayed prominently below timeline in a red-bordered box.

For Partially Approved: both Approved amount and Requested amount shown at the Approved node with visual comparison.

**Card 1: Claim Summary (always expanded)**

Claim Type badge with icon. Incident Date. Claim Number (if assigned, else "Not yet assigned — add when received"). Amount Requested: ₹ formatted (large, bold). Amount Approved: shown when status is Approved/Partially\_Approved/Paid — ₹ formatted, color (green if equal to requested, orange if less). Amount Received: shown when Paid — ₹ formatted, green. Settlement Date: shown when Paid.

**Card 2: Incident Description (collapsible)**

Full text of incident description. \[Edit\] icon in header — only enabled for non-Paid status. Linked death record (if linked): tappable "View death record →" link.

**Card 3: Documents (collapsible)**

Thumbnail grid of all uploaded documents. Each thumbnail labeled (Vet Certificate, Death Certificate, Post-Mortem, Incident Photo 1-5). Tap thumbnail: full-screen viewer. \[Add Documents\] button — available until Paid status.

**Card 4: Bank Details (collapsible, shown only when bank details are provided or status is Approved/Partially\_Approved)**

Account number (masked, last 4 visible). IFSC. Edit icon enabled for non-Paid status.

**Card 5: Follow-Up & Adjuster (collapsible)**

Adjuster name and contact (tappable phone number — opens dialer). Next follow-up date with days countdown. \[Update Follow-Up Date\] link. Notes field — append-only text log showing all notes with timestamps.

**Card 6: Status History (collapsible, default collapsed)**

Chronological list of all status transitions. Each entry: old status → new status, date and time, note (if any). Provides complete audit trail.

**Footer Actions:**

\[Update Status\] primary button (full width or 60% width). Opens status update bottom sheet. \[Add Documents\] secondary button. Opens document upload directly.

**Status Update Bottom Sheet:**

Title: "Update Claim Status". Current status shown. New Status dropdown — only shows valid next transitions. Disabled transitions are grayed out. Transition-specific fields:

- Moving to Approved: Approved Amount field (₹, required, max = requested amount)
- Moving to Partially Approved: Approved Amount (₹, required, max = requested amount) + Reason for partial approval (text, optional)
- Moving to Rejected: Rejection Reason (textarea, required, minimum 10 characters)
- Moving to Paid: Amount Received (₹, required), Settlement Date (date picker, required), note shown: "Recording settlement will automatically create an income transaction of ₹\[amount\]"
- Moving to Under Review: Note field optional
- Moving to Filed from Draft: Confirmation dialog shown

\[Cancel\] and \[Update Status\] buttons in sheet footer.

---

## 6. INTEGRATION WITH EXISTING SCREENS

### 6.1 Animal Profile — New Card 8: Insurance

Position: After Card 7 (Activities Timeline). Card 8 is the last card.

Visibility: Completely hidden (not rendered) if the animal has zero insurance policies. Shown if at least one policy exists.

Card Header: Icon: 🛡️ shield icon (teal/green color). Title: "Insurance". Summary when collapsed: "\[N\] policies • ₹\[total sum insured\] covered\[• 1 active claim\]" — claim count only shown if claims exist.

Expand/collapse: Default expanded if any active claim exists or any policy expiring within 15 days. Default collapsed otherwise.

**Content when expanded:**

Coverage summary line: "Total coverage: ₹\[sum of all active policy sum insured amounts\]" in bold green.

Active Policies list (compact cards): Each policy shown as a single row — Insurer name (bold), Coverage type badges (compact), Sum insured (₹), Expiry date with days remaining (color-coded). Status badge on right. Tap row: opens Policy Detail screen.

If more than 3 policies: shows first 3 and a "View all \[N\] policies →" tappable link opening Insurance List filtered to this animal.

Active Claims section (shown only if claims exist in non-terminal status): Subheader: "Active Claims (\[count\])". Each claim as compact row: claim type icon, Insurer (small), Amount requested, Status badge (color-coded), days since filed. Tap row: opens Claim Detail screen.

Uninsured notice (shown when animal has no active policies — but then card itself is hidden, so this applies to edge cases like all policies expired): "No active coverage — this animal is currently uninsured." Warning orange styling.

Footer actions: \[Add Policy\] button — always available. Opens Add Policy form with animal pre-selected and locked. \[File Claim\] button — shown only if at least one Active or Claim\_Filed policy exists. Opens Add Claim form with pre-selection of most recently active policy (overridable in form).

---

### 6.2 Animal Profile Quick Actions System (updated)

Two new items added to the existing 12-item Quick Actions menu (both header ⋮ menu and FAB menu):

Item 13: "Add Insurance Policy" — shield icon (🛡️). Always available for Active animals. Opens Add Policy form with animal pre-selected and locked. Positioned after "Add Health Record" and before "Record Milk Production" in the menu order.

Item 14: "File Insurance Claim" — document with claim icon. Visible only if the animal has at least one Active or Claim\_Filed insurance policy. If no eligible policy exists, item is hidden (not grayed out — hidden entirely to reduce menu clutter). Opens Add Claim form. Positioned after "Add Insurance Policy".

Total Quick Actions menu items: 14 (was 12).

---

### 6.3 Show All Activities — Insurance Activity Types

Three new activity types added to existing 13 types (total becomes 16 activity types):

**Activity Type 14: Insurance Policy Added** Icon: 🛡️ Shield, teal/green circular background (#0D9488 background). Line 1: "Insurance policy added for **\[Animal Name\] (\[Tag\])**" Line 2: "Insurer: \[insurer\_name\] | Coverage: \[types\] | Sum Insured: ₹\[amount\] | Term: \[X years or date range\]" Line 3: Timestamp + source badge (Manual or Auto-Generated for policy-linked expense) Tap: Opens Policy Detail screen.

**Activity Type 15: Insurance Claim Filed** Icon: 📋 Clipboard, orange circular background (#EA580C background). Line 1: "Insurance claim filed for **\[Animal Name\] (\[Tag\])**" Line 2: "Type: \[claim type\] | Amount: ₹\[requested\] | Insurer: \[insurer\_name\] | Status: Filed" Line 3: Timestamp + Manual badge Tap: Opens Claim Detail screen.

**Activity Type 16: Insurance Claim Updated** Icon: 🔄 Circular arrows, color matches new status (green for Paid, orange for Approved, red for Rejected, blue for Under Review). Line 1: "Claim status updated for **\[Animal Name\] (\[Tag\])**" Line 2: "Status: \[old status\] → \[new status\] | \[Insurer\] | \[claim type\] claim" Line 3: If Paid: "Settlement received: ₹\[amount\] on \[date\]". If Rejected: "Reason: \[rejection\_reason truncated to 60 chars\]". If Approved: "Approved: ₹\[amount\]" Timestamp + Manual badge. Tap: Opens Claim Detail screen.

Auto-created financial transactions (Insurance Premium expense, Insurance Claim Settlement income) also appear in Show All Activities with AUTO-GENERATED badge, consistent with existing milk record → income transaction behavior.

**Filter panel update:** Activity Type section in filter panel gains 3 new checkboxes under a new "Insurance Activities" group header: Insurance Policy Added, Insurance Claim Filed, Insurance Claim Updated. Counts shown next to each.

Quick filter buttons: existing \[Financial\] quick filter also captures insurance-related expense and income auto-transactions. No new quick filter button needed (Insurance activities are accessible via the comprehensive filter).

---

### 6.4 Show All Alerts — Integration

Both new alert types (Premium Due and Policy Expiring Soon) are fully integrated into the existing Show All Alerts screen.

**Alert Statistics Card:** Both new alert types are counted in the existing Overdue, Today, and Upcoming totals. No separate insurance counter needed.

**Alert Type filter in filter panel:** Insurance section added under Alert Type multi-select with two checkboxes: "Insurance Premium Due" and "Insurance Policy Expiring Soon". Displayed under a new "Insurance" group header within the filter section, consistent with existing Health and Breeding category groups.

**Alert card display:** Both new alert types follow the same card design as all existing alerts — priority-colored left border, priority dot, three content lines, three action buttons (Snooze, Quick Action, More Options). Quick action labels are context-aware as described in alert definitions above.

**Bulk actions:** Both new alert types participate in bulk snooze and bulk export. Bulk dismiss for Policy Expiring Soon is allowed (farmer may choose not to renew). Bulk dismiss for Premium Due is blocked — dismiss button disabled in bulk toolbar when any selected alerts include Premium Due type. Explanatory tooltip shown.

---

### 6.5 Dashboard Integration

New insurance summary card added to the existing 6-section dashboard layout as a seventh section, positioned between the Financial Summary section and the Recent Activities section.

**Dashboard Insurance Card Design:** Card title: "Insurance" with shield icon. White background, 12px rounded corners.

Three stat items displayed horizontally:

- Policies expiring this month: count (amber, tappable → opens Insurance List with Expiring Soon filter)
- Premiums due this month: ₹ total amount of upcoming premiums (orange, tappable → opens Show All Alerts filtered to Premium Due type)
- Active claims: count (blue, tappable → opens Insurance List with Claims Active filter)

If all three values are zero: Card shows "All policies current — no action needed" in green with shield checkmark. Collapsible (farmer can collapse if not relevant).

If farm has no insurance policies at all: Card shows "No policies added yet" with a subtle \[Add Policy\] link.

---

### 6.6 Financial Reports Integration

Two new subcategories automatically appear in existing financial reports:

Under Expenses report: "Insurance Premium" subcategory (from auto-created expense transactions). Shows total premiums paid in selected period, broken down per animal if detailed view is selected.

Under Income report: "Insurance Claim Settlement" subcategory (from auto-created income transactions). Shows total claim settlements received in selected period.

No changes to the financial reports screens or code needed — the new transactions flow through the existing financial\_transactions table with new category values, and existing report queries group by category dynamically.

---

## 7. AI INTEGRATION

**On Insurance List screen:** Pre-loaded AI suggestion chips: "Which animals are uninsured?", "Show me policies expiring this month", "How much have I spent on premiums this year?", "Which claims are still pending?"

**On Policy Detail screen:** Context-aware AI loaded with policy details, animal profile, health history. Suggestion chips: "Is ₹\[sum insured\] adequate for \[animal name\]?", "What documents do I need if I file a claim?", "When should I renew this policy?", "Estimate \[animal name\]'s current market value."

AI response for adequacy check: Uses animal's age, breed, production level, local market price estimates, and historical profitability analysis to estimate current replacement value. Compares to sum insured. Recommends increase if gap is large: "Ganga's estimated current value is ₹65,000 but she is only insured for ₹45,000. Consider requesting a policy amendment to increase coverage."

**On Add Claim form:** AI suggestion for incident description (sparkle button inside description field). AI accesses animal's recent health records, vaccination history, and any health issues to generate a structured incident description draft. Always prefaced with: "Here is a suggested description — please verify accuracy and edit as needed." Farmer must actively edit before submitting — AI draft is not auto-submitted.

**On Animal Profile when insurance card is visible:** If animal has no insurance or coverage is expiring soon, AI proactively surfaces in health or status cards: "Ganga has no active insurance. Given her production level and value (\~₹65,000 estimated), livestock insurance could protect your investment. Government schemes may cover a portion of the premium cost."

**Standard AI disclaimers apply:** "Consult your insurance agent or insurer for official guidance." AI does not advise on legal claim rights, insurer disputes, or regulatory matters. Financial data anonymization applied when sending to Gemini API per existing V11.4.6 policy (amounts replaced with ranges, insurer names retained as they are not personally identifiable).

AI rate limits: Insurance-related queries deducted from the existing 1,500/day free tier Gemini quota per the zero-cost strategy. No additional AI cost.

---

## 8. OFFLINE SUPPORT

Insurance data reads from IndexedDB first using compound indexes for all list and detail queries. All 5 new screens are fully functional offline — list, filter, sort, search, and detail views all operate on local IndexedDB data.

Policy and claim creation and editing work fully offline. Records are written to IndexedDB immediately and queued for Firebase sync with High priority (same priority as health and breeding records).

Status updates on claims work offline — status\_history array is appended locally and synced when online. Conflict resolution uses server\_normalized\_at for chronological ordering per existing dual-timestamp architecture.

Document photo uploads are compressed 95% client-side before upload. Photo URLs are stored as null in IndexedDB until sync completes. Placeholder thumbnail shown for unsynced photos with an "Uploading when online" indicator.

Auto-created financial transactions (expense for premium, income for settlement) are created in IndexedDB immediately alongside the policy/claim save. They sync with the same queue entry as the parent record.

Alert calculations for Premium Due and Policy Expiring Soon are computed entirely client-side from local IndexedDB data — no internet required. Alerts appear correctly even in fully offline mode.

MiniSearch index for insurance policies is built from IndexedDB data on app load and updated on each policy save. Search works offline with sub-50ms response time.

---

## 9. SETTINGS INTEGRATION

New section added to Settings screen — total becomes 18 categories (was 17).

**Section 18: Insurance Alerts**

Premium Due Reminders: Toggle on/off (default on). Advance notice selector: 7 days / 14 days / 30 days / 45 days (default 30 days). Note: "Only applies to recurring premium policies. One-time paid policies have no premium reminders."

Policy Expiry Reminders: Toggle on/off (default on). Advance notice selector: 15 days / 30 days / 45 days / 60 days (default 45 days).

Claim Follow-Up Reminders: Toggle on/off (default on). Advance notice for follow-up dates: 1 day before / 3 days before / 7 days before follow-up\_date (default 3 days before).

Default Insurer Name: Text input. Pre-fills insurer name field when adding a new policy. Useful for farms that use the same insurer for all animals.

Default Scheme Name: Text input. Pre-fills scheme name field. Useful when all animals are enrolled in the same government scheme.

Default Coverage Types: Multi-select. Pre-selects coverage type checkboxes when adding a new policy.

---

## 10. SCHEMA MIGRATION

Migration from v3.2.0 to v3.3.0 is non-destructive and additive. No existing tables are modified. Two new tables (insurance\_policies, insurance\_claims) are created with appropriate indexes. Five new compound indexes are added to IndexedDB. MiniSearch index schema is updated to include insurance policy fields.

Migration executes automatically on first app launch after update, consistent with the existing automatic migration system with rollback capability. Migration\_history entry created with version "3.3.0", migration date, and status. Estimated migration time: under 500ms (new empty tables, no data transformation required).

Two new financial transaction categories (Insurance Premium, Insurance Claim Settlement) are added to the category enum list available in the financial\_transactions table — additive change, no migration needed for existing records.

---

## 11. DEVELOPMENT CHECKLIST

Schema & Data Layer:

- \[ \] Create insurance\_policies table in Firestore and IndexedDB via Dexie.js
- \[ \] Create insurance\_claims table in Firestore and IndexedDB via Dexie.js
- \[ \] Add 5 new compound indexes to Dexie schema
- \[ \] Extend MiniSearch index to include insurance policy fields
- \[ \] Write schema migration 3.2.0 → 3.3.0 with rollback
- \[ \] Add Insurance Premium and Insurance Claim Settlement to financial transaction categories enum
- \[ \] Implement auto-creation of expense transaction on One-Time premium save
- \[ \] Implement auto-creation of expense transaction on Recurring premium payment record
- \[ \] Implement auto-creation of income transaction on claim status change to Paid
- \[ \] Implement policy status auto-update when claim status changes

Business Logic:

- \[ \] Implement policy end date auto-calculation from term years
- \[ \] Implement duplicate policy detection and warning
- \[ \] Implement ear tag snapshot on policy creation
- \[ \] Implement animal status change → policy soft warning
- \[ \] Implement claim validation rules (date range, amount ceiling, status transitions)
- \[ \] Implement Death claim → deceased record auto-linking logic
- \[ \] Implement Recurring premium next\_due\_date auto-advancement
- \[ \] Implement policy status Expired auto-computation on app load (client-side, no writes)
- \[ \] Implement claim type vs coverage type mismatch warning
- \[ \] IFSC validation pattern

Alert System:

- \[ \] Implement Alert 15 (Insurance Premium Due) client-side computation
- \[ \] Implement Alert 16 (Policy Expiring Soon) client-side computation
- \[ \] Add both new types to alert filter panel with Insurance group header
- \[ \] Implement dismiss blocking for Alert 15 in bulk toolbar
- \[ \] Add Premium Due quick action (Record Premium Payment mini-form)
- \[ \] Add Policy Expiring Soon quick action (open Edit Policy focused on end date)

New Screens:

- \[ \] Insurance List screen with stats card, tabs, sort, filter, search
- \[ \] Add/Edit Insurance Policy form (Quick and Detailed modes, both premium types)
- \[ \] Policy Detail screen with all 5 cards and footer actions
- \[ \] Add Insurance Claim form with all sections and Draft/Submit modes
- \[ \] Claim Detail & Status Tracker with vertical timeline and status update sheet

Existing Screen Integration:

- \[ \] Add Insurance Card 8 to Animal Profile (IAP)
- \[ \] Add 2 new items to Animal Profile Quick Actions (header menu + FAB menu)
- \[ \] Add 3 new activity types to Show All Activities (list, filter, detail popup)
- \[ \] Add insurance activity types to filter panel with Insurance group header
- \[ \] Add 2 new alert types to Show All Alerts filter panel Insurance group
- \[ \] Add insurance dashboard card to Dashboard (7th section)
- \[ \] Verify Insurance Premium and Settlement appear correctly in Financial Reports

AI Integration:

- \[ \] Insurance List AI context and suggestion chips
- \[ \] Policy Detail AI context (adequacy check, market value comparison)
- \[ \] Add Claim AI description suggestion (sparkle button in incident description field)
- \[ \] Animal Profile proactive insurance recommendation when uninsured
- \[ \] Apply financial anonymization to insurance amounts before Gemini API calls

Offline Support:

- \[ \] Verify all 5 new screens read from IndexedDB correctly
- \[ \] Verify sync queue correctly handles policy and claim records
- \[ \] Verify alert computation works from IndexedDB data without internet
- \[ \] Verify photo upload queuing and placeholder display for unsynced photos
- \[ \] Verify auto-created transactions sync with parent records

Settings:

- \[ \] Add Insurance Alerts as Section 18 in Settings screen
- \[ \] Implement 6 settings controls with persistence
- \[ \] Connect advance notice settings to alert trigger computation

---

**Total specification coverage:** 2 database tables, 17 compound indexes (5 new), 2 new alert types, 5 new screens, 5 modified existing screens, 3 new activity types, 2 new financial categories, 1 new settings section, full offline support, AI integration, schema migration 3.2.0 → 3.3.0. Zero changes to existing tables. Fully backward compatible. No Cloud Functions required.

**Gemini**:

# DAIRY SATHI — APP TECHNICAL SPECIFICATION DOCUMENT

### INSURANCE MODULE (v3.3.0)

**Document Status:** Complete Standalone Specification (Feature Addition to V11.4.6) **Target Audience:** Development, QA, and Product Management Teams

---

## 1. MODULE OVERVIEW

**Feature Name:** Animal Insurance Management & Claims
**Module Code:** INS
**Schema Addition:** v3.3.0 (Adds 2 new tables to existing v3.2.0 schema)

### Feature Footprint

- **New Tables:** 2 (`insurance_policies`, `insurance_claims`)
- **New Alert Types:** 2 (Total alert types becomes 16)
- **New Screens:** 5
- **Existing Screens Modified:** 5 (Animal Profile, Show All Activities, Show All Alerts, Dashboard, Financial Reports)
- **New Settings Category:** 1 (Insurance Alerts — Total becomes 18 categories)
- **New Activity Types:** 3
- **New Financial Categories:** 2

**Purpose:** Enable rural dairy farmers to record and manage livestock insurance policies per animal, track premium payments, monitor policy validity, file and track insurance claims, and receive proactive reminders. This module is fully offline-capable and integrated into the existing animal management, financial, and alert workflows.

**Target Context:** Gujarat rural farmers utilizing government livestock insurance schemes (e.g., Rashtriya Pashudhan Bima Yojana, Gujarat Pashudhan Bima Yojana) and private insurer products (e.g., National Insurance, New India Assurance, Oriental Insurance, United India Insurance, IFFCO-Tokio, Bajaj Allianz).

---

## 2. DATABASE SCHEMA v3.3.0

### 2.1 Core Table: `insurance_policies`

**Purpose:** Stores one record per insurance policy per animal. Multiple policies per animal are supported.

| Field Name | Data Type | Constraints | Description |
| --- | --- | --- | --- |
| `id` | String | PK, Required | Firebase Auto-ID (20-char base62 pushID). |
| `farm_id` | String | FK, Required | References `farms` table for multi-device sync scoping. |
| `animal_id` | String | FK, Required | References `animals` table. Mandatory linking. |
| `policy_number` | String | Required | Max 50 chars. Assigned policy number. No DB-level uniqueness constraint. |
| `insurer_name` | String | Required | Max 100 chars. Farmer-entered with autocomplete suggestions. |
| `scheme_type` | Enum | Required | `Government`, `Private`. |
| `scheme_name` | String | Optional | Max 150 chars. Specific scheme name. |
| `coverage_types` | Array\[Enum\] | Required | `Death`, `Accident`, `Disease`, `Theft`. Min 1 required. |
| `sum_insured_amount` | Decimal | Required | > 0. Max 9,999,999 (₹99 lakhs). Maximum claim payout. |
| `policy_term_years` | Integer | Nullable | 1, 2, 3, 4, 5. Null means Custom end date. |
| `policy_start_date` | Date | Required | ISO 8601 (no time component). Coverage begin date. |
| `policy_end_date` | Date | Required | ISO 8601. Auto-calculated if term set; editable in Custom mode. |
| `premium_payment_type` | Enum | Required | `One_Time`, `Recurring`. Drives the alert system. |
| `premium_amount` | Decimal | Optional | Total premium (One\_Time) or per-period amount (Recurring). |
| `premium_frequency` | Enum | Nullable | `Annual`, `Semi_Annual`, `Quarterly`. Null if One\_Time. |
| `premium_paid_date` | Date | Nullable | ISO 8601. Only applicable for One\_Time policies. |
| `next_premium_due_date` | Date | Nullable | ISO 8601. Incremented on payment. Null for One\_Time. |
| `ear_tag_number` | String | Read-Only | Snapshot copy from `animals` table at policy creation. |
| `agent_name` | String | Optional | Max 100 chars. Name of agent/rep. |
| `agent_contact` | String | Optional | Max 15 chars. Phone number. |
| `policy_document_photo_url` | String | Nullable | Firebase Storage URL. Compressed to 95%. |
| `status` | Enum | System-Managed | `Active`, `Expired`, `Cancelled`, `Claim_Filed`, `Claim_Settled`. |
| `notes` | String | Optional | Max 500 chars. Farmer notes. |
| `user_recorded_at` | Datetime | Required | ISO 8601 (local timezone). Display time. |
| `server_normalized_at` | Datetime | Required | ISO 8601 (UTC). Validation and conflict resolution. |
| `created_by_device_id` | String | Required | Device identifier. |
| `sync_status` | Enum | System-Managed | `Synced`, `Pending`, `Conflict`. |
| `is_deleted` | Boolean | Default False | Soft delete flag (30-day restoration). |
| `schema_version` | String | Default "3.3.0" | Migration tracking. |

### 2.2 Core Table: `insurance_claims`

**Purpose:** Stores one record per claim filed against a policy. Multiple claims per policy are supported.

| Field Name | Data Type | Constraints | Description |
| --- | --- | --- | --- |
| `id` | String | PK, Required | Firebase Auto-ID. |
| `farm_id` | String | FK, Required | References `farms` table. |
| `policy_id` | String | FK, Required | References `insurance_policies` table. |
| `animal_id` | String | FK, Required | References `animals` table. Denormalized for rapid queries. |
| `claim_number` | String | Optional | Max 50 chars. Insurer claim reference. |
| `claim_type` | Enum | Required | `Death`, `Injury`, `Disease`, `Theft`. System checks vs policy coverage. |
| `incident_date` | Date | Required | ISO 8601. Must fall within policy active dates and not be future. |
| `incident_description` | String | Required | 20-1000 chars. |
| `claim_filed_date` | Date | Nullable | ISO 8601. Set when transitioning from Draft to Filed. |
| `claim_amount_requested` | Decimal | Required | > 0. Cannot exceed `sum_insured_amount`. |
| `claim_amount_approved` | Decimal | Nullable | Cannot exceed requested amount. |
| `claim_amount_received` | Decimal | Nullable | Cannot exceed approved amount. Triggers Income auto-creation. |
| `status` | Enum | System-Managed | `Draft`, `Filed`, `Under_Review`, `Approved`, `Partially_Approved`, `Rejected`, `Paid`. |
| `rejection_reason` | String | Cond. Req. | Max 500 chars. Required if status is Rejected. |
| `vet_certificate_photo_url` | String | Nullable | Firebase Storage URL. |
| `death_certificate_photo_url` | String | Nullable | Firebase Storage URL. Applicable for Death claims. |
| `post_mortem_report_photo_url` | String | Nullable | Firebase Storage URL. Applicable for Death claims. |
| `incident_photo_urls` | Array\[Str\] | Nullable | Max 5 URLs. |
| `bank_account_number` | String | Optional | Max 20 chars. Encrypted in transit. |
| `bank_ifsc` | String | Optional | Exactly 11 chars. Validated against IFSC regex. |
| `settlement_date` | Date | Nullable | ISO 8601. Set when status is Paid. |
| `adjuster_name` | String | Optional | Max 100 chars. |
| `adjuster_contact` | String | Optional | Max 15 chars. |
| `follow_up_date` | Date | Nullable | Drives follow-up reminders. |
| `linked_deceased_record_id` | String | Nullable | Links to `activities` deceased event (Death claims only). |
| `status_history` | JSON Array | Append-only | Audit trail of status transitions (status, date, device, note). |
| `notes` | String | Optional | Max 1000 chars. Running log. |
| `user_recorded_at` | Datetime | Required | ISO 8601 (local timezone). |
| `server_normalized_at` | Datetime | Required | ISO 8601 (UTC). |
| `created_by_device_id` | String | Required | Device identifier. |
| `sync_status` | Enum | System-Managed | `Synced`, `Pending`, `Conflict`. |
| `is_deleted` | Boolean | Default False | Soft delete flag. |
| `schema_version` | String | Default "3.3.0" | Migration tracking. |

### 2.3 IndexedDB Compound Indexes

Five new indexes added (Total expands from 12 to 17):

1. `[farm_id, animal_id, status]` — Animal profile insurance lookup.
2. `[farm_id, status, policy_end_date]` — Expiring soon filters.
3. `[farm_id, next_premium_due_date, status]` — Premium due alerts (Recurring).
4. `[farm_id, policy_id]` — Claims lookup by policy.
5. `[farm_id, animal_id, claim_status]` — Active claims on animal profile.

### 2.4 MiniSearch Index Extension

Policies indexed on: `insurer_name`, `scheme_name`, `policy_number`, `animal_name` (denormalized). Fully supports cross-script transliteration and < 50ms lookup times offline.

---

## 3. BUSINESS RULES & AUTOMATION

### 3.1 Policy Constraints

- **Mandatory Linkage:** Policies cannot exist without a valid `animal_id`.
- **Temporal Logic:** `policy_end_date` must strictly succeed `policy_start_date` (Minimum 1 day). Term-based inputs (1-5 years) auto-calculate the end date accounting for leap years.
- **Duplicate Detection:** Adding a policy triggers an overlapping date check for the same animal and insurer. A non-blocking warning is displayed.
- **Immutable Historical Tag:** `ear_tag_number` is captured at creation and permanently locked to reflect the physical policy document.
- **Lifecycle Awareness:** If an animal transitions to `Sold`, `Deceased`, or `Transferred`, active policies receive a soft UI warning: *"Animal archived — review policy."*

### 3.2 Claims Constraints

- **Temporal Bounds:** `incident_date` must fall strictly between policy start and end dates inclusive, and cannot exceed `server_normalized_at` (no future dates).
- **Smart Linking:** If `claim_type` is `Death`, the system searches for a deceased status change for the animal within a 7-day window. Prompts user to link records (`linked_deceased_record_id`).
- **Financial Bounds:** `claim_amount_requested` cannot exceed the parent policy's `sum_insured_amount`.
- **State Machine Routing:**
  - **Forward Only:** Draft → Filed → Under Review → Approved / Partially Approved / Rejected → Paid.
  - **Backward Exceptions:** Filed → Draft (only).
  - **Terminal States:** Paid, Rejected. Reaching terminal states auto-reverts policy status to `Active` or `Expired`.

### 3.3 Auto-Generated Financial Transactions

- **One-Time Premium Creation:** Saving a `One_Time` policy with an amount and date auto-generates an Expense transaction: `Insurance Premium`.
- **Recurring Premium Updates:** Resolving a premium alert auto-generates the Expense transaction and increments `next_premium_due_date` by the set frequency.
- **Claim Settlement Creation:** Reaching `Paid` status auto-generates an Income transaction: `Insurance Claim Settlement` matching `claim_amount_received` on `settlement_date`.

---

## 4. ALERT TYPES (15 & 16)

### Alert 15: Insurance Premium Due

- **Trigger:** Computed client-side. Triggers 45 days (Yellow), 15 days (Orange), and 0+ days (Red) before `next_premium_due_date`.
- **Applicability:** Recurring policies only.
- **Action:** Quick Action button opens mini payment form. Auto-creates financial transaction and advances due date.
- **Rules:** Snoozable. **Not Dismissible** (financial obligation). Auto-clears upon payment entry.

### Alert 16: Policy Expiring Soon

- **Trigger:** Computed client-side. Triggers 45 days (Yellow), 15 days (Orange), and 1-7 days (Red) before `policy_end_date`.
- **Action:** Quick Action button opens `Edit Policy` focused on the End Date field.
- **Rules:** Snoozable. **Dismissible** (farmer may intentionally lapse). Auto-clears on end date modification.

---

## 5. USER INTERFACE & NEW SCREENS

### 5.1 Insurance List (Farm-Wide View)

- **Route:** `/insurance`
- **UI Components:**
  - Stats Grid: Total Policies, Total Sum Insured, Premiums Due, Active Claims.
  - Quick Filters: All, Active, Expiring Soon, Claims Active.
  - Policy Cards: Status-colored left borders, animal photo/tag, coverage badges, ₹ values.
  - Interactivity: Long-press for bulk actions, Tap to view details. FAB opens Add Policy.

### 5.2 Add / Edit Insurance Policy Form

- **Modes:** Segmented toggles for Quick Entry (required fields) vs. Detailed Entry.
- **Smart Suggestions:** Auto-completes government schemes and major private insurers.
- **UX Helpers:** Sum insured value spelled out (e.g., "Forty-Five Thousand Rupees").
- **Premium Logic UI:** Toggling One-Time vs. Recurring actively hides/shows dependent due-date and alert-preview fields.

### 5.3 Policy Detail

- **Route:** `/insurance/:policy_id`
- **Layout:** Status banner followed by 5 collapsible cards (Overview, Premium Details, Animal Details, Documents, Claims).
- **Actions:** Add Claim, Cancel Policy, Delete, Edit.

### 5.4 Add Insurance Claim Form

- **Route:** `/insurance/:policy_id/claim/add`
- **Features:** Read-only summary banners. AI generation button (✨) for incident description (utilizes animal health history).
- **Validation:** Real-time limit checking against `sum_insured_amount`.
- **Action Paths:** Save as Draft vs. Submit Claim (enforces full validation).

### 5.5 Claim Detail & Status Tracker

- **Route:** `/insurance/:policy_id/claim/:claim_id`
- **Visualizer:** Vertical timeline node tracker (Draft → Paid/Rejected).
- **Status Update Sheet:** Context-aware bottom sheet modifying required inputs based on the target state (e.g., requiring Rejection Reason if moving to Rejected).

---

## 6. INTEGRATION WITH EXISTING SYSTEM

- **Animal Profile (IAP):** New Card 8 (Insurance). Displays if policies > 0.
- **Quick Actions (IAP):** Two new FAB menu items: "Add Insurance Policy" and "File Insurance Claim" (conditional).
- **Show All Activities:** 3 new tracking events:
  - Type 14: Insurance Policy Added
  - Type 15: Insurance Claim Filed
  - Type 16: Insurance Claim Updated
- **Dashboard:** 7th Section card added showing Expiring this month, Premiums due, and Active claims.
- **Financial Reports:** Auto-creates "Insurance Premium" (Expenses) and "Insurance Claim Settlement" (Income) subcategories.

---

## 7. AI INTEGRATION (GEMINI)

- **Zero-Cost Quota:** Deducted from 1,500/day free tier. Strict financial anonymization applied before transmission.
- **Value Adequacy Check:** On Policy Detail, AI contextualizes animal age/breed/lactation to estimate market value, recommending coverage increases if `sum_insured_amount` is misaligned.
- **Incident Generation:** In the Claim Form, AI drafts incident descriptions using local health history logs to assist low-literacy users.
- **Proactive Prompts:** Flags high-value uninsured animals on the Animal Profile.

---

## 8. OFFLINE ARCHITECTURE

- **IndexedDB First:** 100% operational offline. Searching, filtering, and sorting execute locally against 17 compound indexes.
- **Sync Engine:** Queued with `High` priority (matching health/breeding tasks). Utilizes `server_normalized_at` for strict chronological LWW (Last-Write-Wins) resolution.
- **Media Handling:** Documents/photos compressed by 95% client-side, held in local state with "Uploading when online" placeholders until Firebase Storage connectivity resumes.

---

## 9. CONFIGURATION & SETTINGS

**New Section 18: Insurance Alerts** Provides farmer autonomy over alert lead times:

- `Premium Due Reminders`: Toggle On/Off. Notice threshold: 7, 14, 30, or 45 days.
- `Policy Expiry Reminders`: Toggle On/Off. Notice threshold: 15, 30, 45, or 60 days.
- `Claim Follow-Up Reminders`: 1, 3, or 7 days prior.
- `Defaults System`: Define default Insurer Name, Scheme Name, and Coverage Types to accelerate bulk data entry.

---

## 10. MIGRATION STRATEGY

- **Non-Destructive Update:** v3.2.0 to v3.3.0 is purely additive.
- **Execution Time:** Evaluates client-side under 500ms on first launch post-update.
- **Log Generation:** Writes to `migration_history` with rollback safety markers. Existing financial records remain untouched while the global transaction enum is expanded.

---

## 11. IMPLEMENTATION CHECKLIST

### Schema & Backend

- \[ \] Create `insurance_policies` & `insurance_claims` tables in Dexie.js and Firestore.
- \[ \] Implement 5 new IndexedDB compound indexes.
- \[ \] Extend MiniSearch configurations.
- \[ \] Implement v3.2.0 → v3.3.0 migration script.

### Automation & Logic

- \[ \] Build end-date auto-calculator (leap-year aware).
- \[ \] Implement duplicate policy warning and tag-snapshot logics.
- \[ \] Build financial transaction generators (Premium Expense, Settlement Income).
- \[ \] Build client-side generators for Alert 15 and 16.

### UX & Frontend

- \[ \] Develop 5 new screens (Insurance List, Policy Add/Edit, Policy Detail, Claim Add, Claim Detail).
- \[ \] Connect AI Sparkle (✨) contextual generator to Gemini API.
- \[ \] Append Insurance Card to Animal Profile UI.
- \[ \] Add Insurance section to global Settings configuration.