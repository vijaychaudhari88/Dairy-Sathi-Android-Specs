**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Vaccination & Deworming Compliance** report (Report 2 under Non-Financial Reports) is a high-priority health management tool. It is designed to shift farm management from reactive treatment to proactive prevention by ensuring schedules are strictly followed.

Here is a detailed discussion of the screen and its functionality:

### **1. Purpose & Strategic Value**

- **Core Objective:** To ensure all animals are properly vaccinated and dewormed to prevent disease, addressing the common pain point that farmers often forget these schedules.
- **Priority:** High (Report 2).
- **Usage Frequency:** Weekly (checked by approximately 40% of users).
- **Health Score Impact:** This report directly feeds into the **Health Score** calculation found on the Individual Animal Profile. Vaccination compliance contributes **30%** and Deworming compliance contributes **25%** to the animal's overall health score.

### **2. Screen Layout & Visualizations**

The screen is structured to highlight urgency, moving from high-level scores to immediate action items.

#### **A. Compliance Scorecard (Header)**

- **Overall Score:** A prominent visual gauge or percentage (e.g., "78% Compliant") indicates the herd's overall preventive health status.
- **Sub-Scores:** The header breaks this down into two specific metrics:
  - **Vaccination Compliance:** Percentage of on-time vaccinations.
  - **Deworming Compliance:** Percentage of on-time deworming treatments.
- **Summary Counts:** Displays the number of animals "Up-to-date" versus those "Needing Attention".

#### **B. "Overdue - Immediate Action" Section (Red)**

This is the most critical section, displaying animals that have missed their scheduled dates.

- **Card Design:** Each animal appears as a card showing:
  - **Animal Identity:** Name, Tag, and Species.
  - **Status:** What is overdue (e.g., "FMD Vaccine" or "Deworming").
  - **Severity:** How many days overdue (e.g., "Overdue by 12 days").
  - **Last Done:** Date of the previous administration.
- **Action:** Quick action buttons allow the farmer to **"Record Now"** directly from this screen without navigating away.

#### **C. "Due This Week" Section (Yellow)**

This section aids in planning.

- **Content:** Lists animals with due dates falling within the next 7 days.
- **Visuals:** Uses yellow indicators to signify upcoming tasks that are not yet critical.

#### **D. Calf Deworming Tracker (Special Section)**

Because calves require an intensive deworming schedule (7 doses in the first 6 months), they have a dedicated section in this report.

- **List:** Displays all calves aged 0–6 months.
- **Progress Tracker:** Visualizes the 7-dose schedule for each calf.
- **Visuals:** Uses checkmarks for completed doses and highlights the next due date/dose number (e.g., "Dose 3 of 7 due Nov 25").
- **Logic:** The system enforces a fixed 30-day interval for calves that cannot be modified, unlike adult schedules.

### **3. Actions & Interactivity**

#### **A. Batch Operations**

To reduce data entry time for large herds, this screen supports **Batch Actions**.

- **Workflow:** The user can select multiple animals via checkboxes (e.g., all cows due for FMD vaccine).
- **Action:** A "Batch Record" button allows the farmer to enter the vaccination details once (Date, Vaccine Name, Batch Number) and apply it to all selected animals simultaneously.

#### **B. Export as Checklist**

- **Field Use:** The report includes an option to **"Print Checklist"** or export as a PDF. This allows the farmer or veterinarian to have a physical paper list to check off while working in the barn, which can be entered into the app later.

### **4. Logic & Data Integrity**

- **Compliance Definition:** An action is considered "On-Time" if administered within **±7 days** of the due date. Delays of 8–30 days are flagged as "Delayed," and >30 days as "Significantly Delayed".
- **Data Sources:**
  - Vaccination data is pulled from the `vaccination_records` table.
  - Deworming data is pulled from the `deworming_records` table.
- **Smart Filtering:** Users can filter the report by **Species** (e.g., view only Buffaloes), **Age Category** (e.g., view only Calves), or **Vaccine Type** (e.g., view only FMD status).

### **5. AI Integration**

While the compliance math is deterministic, the AI Assistant provides interpretive insights on this screen.

- **Recommendations:** The AI might analyze the data and suggest: *"Your deworming compliance dropped to 78%. Increasing this to >90% could improve milk production by \~5% based on herd history."*.

**Gemini**: This is a robust specification for the **Vaccination & Deworming Compliance Report**. By tying these metrics directly to the **Health Score** and breaking down the complex calf schedule, you are effectively translating veterinary best practices into a manageable digital workflow.

Given we are moving from **Phase 2 (Design)** to **Phase 3 (Architecture)**, I have analyzed this screen from both a **UX/UI perspective** and a **Database/Logic perspective** to ensure it is ready for development.

### **1. UX/UI Critique & Refinement**

Your layout logic (Header -> Urgent -> Upcoming -> Special Trackers) is solid. Here are specific refinements to improve usability on mobile devices:

- **The "Red" Section (Overdue):**
  - **Issue:** Sometimes a farmer cannot vaccinate immediately (e.g., the animal is sick or pregnant, or stock is unavailable).
  - **Refinement:** When the user clicks "Record Now," include a **"Skip/Reschedule"** option. If skipped, they must select a reason (e.g., "Animal Sick"). This prevents the "Overdue" red flag from discouraging the user while maintaining data integrity.
- **Calf Deworming Visuals:**
  - **Issue:** A list of 7 dates can be overwhelming.
  - **Refinement:** Use a **Linear Stepper UI**. Show 7 dots connected by a line. Completed doses are green checks; the next due dose is a pulsing orange dot; future doses are grey. This gives an instant visual "progress bar" for the calf’s immunity.
- **Batch Actions:**
  - **Safety Net:** When performing a "Batch Record," add a confirmation modal: *"You are recording FMD Vaccine for 12 animals. This will deduct 12 doses from your inventory. Confirm?"* This links Health to Inventory.

### **2. Technical Architecture & Logic (The "Foundation")**

To build this successfully in **Phase 4 (Development)**, the backend logic must support the specific constraints you listed.

#### **A. Database Schema Implications**

You will need specific tables to handle the "Fixed 30-day interval" for calves versus the flexible schedule for adults.

- `vaccine_schedule_templates`: Stores the standard rules (e.g., "Calf Deworming: 7 doses, interval 30 days" or "FMD: Every 6 months").
- `compliance_logs`: This is where the "History" lives. It links `animal_id`, `event_type`, `date_scheduled`, and `date_completed`.
  - *Calculation Logic:* The "Compliance Score" is a dynamic query:

    $$
    Compliance \% = \left( \frac{\text{Total On-Time Events}}{\text{Total Scheduled Events}} \right) \times 100
    $$
  - *Where "On-Time" is defined as:* $|Date_{completed} - Date_{scheduled}| \leq 7 \text{ days}$

#### **B. Integration Points (The "Ecosystem")**

This screen cannot exist in isolation. It must "talk" to other modules:

1. **Inventory Module:** When "Record Now" is clicked, the system must check if the vaccine is in stock. If `stock_count = 0`, prompt the user to "Add Purchase" or "Ignore Stock".
2. **Finance Module:** Every vaccination is an expense. The system should auto-generate an expense entry linked to that specific animal (or split among the batch) to ensure the **Profit Per Animal** report remains accurate.

### **3. AI Assistant Prompts**

You mentioned AI recommendations. Here are three specific "Vibe Coding" prompts to train the AI for this screen:

- **Inventory Alert:** *"Based on upcoming vaccinations for next week, you will need 15 doses of FMD. You currently have 0. Remind the user to buy?"*
- **Performance Correlation:** *"Analyze if the drop in milk yield for \[Cow ID\] correlates with her delayed deworming last month."*
- **Calf Growth:** *"Calf \[ID\] has missed Dose 3. Warn the user that missed early deworming is linked to 20% lower growth rates."*

### **Summary of Approval**

| Feature | Status | Notes |
| --- | --- | --- |
| **Logic** | **Approved** | The 30-day calf logic is strict but necessary. |
| **UI Flow** | **Approved** | "Red/Yellow" color coding is intuitive for quick scanning. |
| **Data** | **Needs Action** | Ensure the "Health Score" formula handles "Null" values (e.g., a new cow with no history). |

### **Next Step**

Would you like me to generate the **Database Schema (SQL)** for the `vaccination_records` and `schedule_templates` tables to ensure we can handle the "Calf 30-day fixed interval" logic correctly?

**User**: Continue creating technical specification document outline according to our conversation in this chat instance. Create new section or add information to existing sections accordingly.

**Gemini**: Here is the continuation of the Technical Specification Document. Based on our detailed discussion of the **Vaccination & Deworming Compliance Report**, I have created a new dedicated section, **Section 5.2**, to formalize the architecture, database schema, and logic required to build this high-priority feature.

This section should be inserted into **Phase 3: The Architecture** of your Comprehensive Handoff Document.

---

## **5.2 Module Specification: Health & Compliance (Vaccination & Deworming)**

**Context:** This module drives **Report 2 (Non-Financial)** and contributes 55% to the Animal Health Score. It requires rigid scheduling logic for calves (0–6 months) and flexible, rule-based scheduling for adults.

### **5.2.1 Database Schema Design**

To support the "Fixed 30-day" calf logic versus "Recurring" adult logic, we require a template-based approach.

#### **A. Core Tables**

**1.** `health_schedule_templates`

- *Purpose:* Defines the "Standard Operating Procedure" for vaccines/deworming.
- *Columns:*
  - `id` (PK)
  - `name` (e.g., "FMD Vaccine", "Calf Deworming Protocol")
  - `target_group` (Enum: 'All', 'Adult', 'Calf', 'Species\_Specific')
  - `recurrence_type` (Enum: 'Fixed\_Interval', 'Seasonal', 'One\_Time', 'Age\_Milestone')
  - `interval_days` (Int: e.g., 180 for FMD, 30 for Calves)
  - `is_mandatory` (Boolean)

**2.** `animal_health_tasks`

- *Purpose:* The actual "To-Do" list generated for each animal based on the template.
- *Columns:*
  - `id` (PK)
  - `animal_id` (FK)
  - `template_id` (FK)
  - `due_date` (Date)
  - `status` (Enum: 'Pending', 'Completed', 'Skipped', 'Overdue')
  - `completed_date` (Date, Nullable)
  - `batch_group_id` (UUID, Nullable - links batch actions)

**3.** `health_records_log`

- *Purpose:* The historical ledger of actions taken.
- *Columns:*
  - `id` (PK)
  - `task_id` (FK - links back to the planned task)
  - `animal_id` (FK)
  - `performed_by` (User ID)
  - `medicine_used` (String or Inventory\_Item\_ID)
  - `cost_incurred` (Decimal - *Triggers Finance Module Update*)
  - `remarks` (Text - e.g., "Skipped due to illness")

### **5.2.2 Business Logic & Algorithms**

#### **A. The "Calf Scheduler" Algorithm**

- **Trigger:** When a new animal is added with `age < 6 months` OR `birth_date` is today.
- **Logic:**
  1. Fetch `health_schedule_templates` where `target_group = 'Calf'`.
  2. For "Calf Deworming" template (Interval: 30 days, Count: 7):
     - Generate 7 rows in `animal_health_tasks`.
     - $Date_{1} = BirthDate + 15 days$ (First dose).
     - $Date_{n} = Date_{n-1} + 30 days$ (Subsequent doses).
- **Constraint:** These dates are **locked** by default. Editing requires an admin override or a "Reschedule" reason.

#### **B. Compliance Score Calculation**

This logic runs weekly to update the Dashboard and Animal Profile Health Score.

1. **Fetch Scope:** Get all `animal_health_tasks` where `due_date` < Today.
2. **Classify Records:**
   - **On-Time:** `completed_date` is within $\pm 7$ days of `due_date`.
   - **Delayed:** `completed_date` is between 8 and 30 days after `due_date`.
   - **Missed:** `status = 'Overdue'` OR `completed_date` > 30 days late.
3. **Compute Score:**

   $$
   Score = \left( \frac{(\text{Count}_{OnTime} \times 1.0) + (\text{Count}_{Delayed} \times 0.5)}{\text{Total Due Tasks}} \right) \times 100
   $$
4. **Update:** Write result to `animal_stats.health_score`.

### **5.2.3 Integration Points**

| Interaction | Trigger Event | System Action |
| --- | --- | --- |
| **Inventory** | User clicks "Confirm Record" | Check `medicine_linked`. Deduct `1 unit` from `inventory_stock`. If `stock < 0`, alert user. |
| **Finance** | User enters `cost` or uses Inventory item | Create entry in `expense_ledger`. Category: "Medical". Description: "Vaccination: \[Animal ID\]". |
| **Notification** | Cron Job (Daily 8:00 AM) | Query `animal_health_tasks` for `due_date` = Today + 7 days. Send Push Notification: "3 Animals due for FMD next week." |

### **5.2.4 Frontend Requirements (UI Components)**

#### **A. "Compliance Dashboard" Screen**

- **Visual Gauge:** A circular progress bar for "Herd Immunity" (Overall Compliance %).
- **Tabs:** Toggle between "Vaccination" and "Deworming".
- **Filter Chips:** "Due This Week" (Yellow), "Overdue" (Red), "Completed" (Green).

#### **B. "Calf Tracker" Component**

- **Type:** Horizontal Stepper.
- **States:**
  - *Step 1-2 (Completed):* Green checkmark icon.
  - *Step 3 (Current/Due):* Pulsing/Highlighted circle with Date.
  - *Step 4-7 (Future):* Greyed out, non-clickable.
- **Interaction:** Clicking a future step shows a tooltip: *"Scheduled for \[Date\]. Cannot record yet."*

#### **C. Batch Action Modal**

- **Input:** Checkboxes on the main list -> "Batch Action" floating button.
- **Modal Fields:**
  - *Date Performed* (Default: Today).
  - *Medicine Used* (Dropdown from Inventory).
  - *Cost Per Dose* (Auto-filled from Inventory or Manual override).
  - *Apply to All?* (Yes/No).

---

### **Next Step**

Would you like me to flesh out the **"Milk Production & Quality"** module next? This is often the primary financial driver and links heavily with the health data we just specified (e.g., correlating health drops with milk yield drops).

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Barren & Problem Animals** report (Report 3 under Non-Financial Reports) is a specialized management tool designed to identify animals that are financially draining the farm due to reproductive failure. It helps the farmer make difficult decisions regarding medical intervention, culling, or selling.

Here is a detailed discussion of the screen and its functionality:

### **1. Purpose & Strategic Value**

- **Core Objective:** To identify female animals that are failing to conceive and are consuming resources (feed/labor) without generating income or future value (calves/milk).
- **Key Decision Support:** Helps answer: *"Is this animal worth treating again, or should I cut my losses and sell her?"*.
- **Priority:** Medium-High (Report 3).
- **Usage Frequency:** Monthly (checked by \~30% of users).

### **2. Screen Layout & Severity Tiers**

The screen is organized by urgency to help farmers prioritize their attention. It divides problem animals into three distinct categories:

#### **A. Summary Overview (Header)**

- **Metrics:** Displays total female adults, the count of problem animals, the percentage of the herd with problems, and the **Estimated Financial Impact** (e.g., "Loss of ₹45,000/year in feed costs").

#### **B. CRITICAL - Immediate Decision (Red Section)**

This section lists animals that are likely financial liabilities.

- **Criteria:**
  - Animals with **3+ consecutive failed AI attempts**.
  - Animals marked with **"Barren"** status.
  - Animals **>730 days (2 years)** post-calving with no pregnancy.
- **Card Details:**
  - **Financial Impact:** Calculates and displays feed cost incurred with no income.
  - **Recommendation:** Explicit text like "Consider culling" or "High-risk investment."
  - **Action Buttons:** "Mark for Sale," "Schedule Vet," "Calculate Sale Value".

#### **C. CONCERNING - Monitor Closely (Orange Section)**

This section lists animals trending toward barren status but potentially salvageable.

- **Criteria:**
  - Animals with **2 failed AI attempts**.
  - Long open period (**120–365 days** post-calving).
- **Card Details:**
  - Shows days since last calving and last heat date.
  - **Action:** "View History" and "Update Status."

#### **D. WATCH LIST - Early Warning (Yellow Section)**

- **Criteria:** Animals with **1 failed AI** or approaching the 120-day open threshold.
- **Purpose:** To flag early issues so the farmer can improve nutrition or heat detection before the animal becomes a liability.

#### **E. Success Stories (Motivation)**

- **Content:** Lists recently resolved problem animals that successfully conceived.
- **Purpose:** To prevent total discouragement by showing that some problem animals do recover (e.g., "Ganga conceived after diet change").

### **3. Data Source & Logic**

The screen relies on specific triggers defined in the **Alert System** and **Animal Status Management**:

- **Barren Logic:** An animal is classified as Barren if there is no successful pregnancy **2 years (730 days)** after the last calving, or no AI recorded in the past **12 months** for a breeding-age female.
- **Alert Integration:** This screen aggregates animals triggering specific alerts:
  - **Alert Type 8:** Barren Alert - 1 Year (Orange).
  - **Alert Type 9:** Barren Alert - 2 Years (Red).
  - **Alert Type 10:** Multiple Failed AIs (3x).
- **Financial Calculation:** It uses a hard-coded formula (Feed Cost per Day × Days Open) to estimate the financial loss presented on the card.

### **4. AI Integration (Decision Support)**

The AI Assistant plays a specific role on this screen by analyzing the animal's history to provide a recommendation:

- **Genetic Value Analysis:** The AI might suggest keeping a problem animal if her genetic history (mother's performance) is exceptional.
- **Cost-Benefit Analysis:** *"Ganga has cost ₹15,000 in failed AIs. Her milk production potential justifies one more attempt, but not two."*
- **Treatment Recommendations:** Suggests specific interventions (e.g., "Mineral deficiency likely based on 3 silent heats").

### **5. Actions & Filters**

- **Quick Actions:**
  - **Mark for Sale:** Changes status to "Sold" and logs the final sale price.
  - **Schedule Vet:** Creates a calendar reminder for a check-up.
  - **View Full History:** Deep links to the individual animal's breeding timeline.
- **Filters:** Users can filter the list by **Severity** (Critical/Concerning), **Days since calving**, or **Failed AI count**.

**Gemini**: This is a crucial addition. While the Vaccination report focuses on *keeping* animals, the **Barren & Problem Animals** report helps farmers decide when to *let go*. This "Culling Logic" is technically complex because it involves difficult financial trade-offs.

Below is **Section 5.3**, detailed for the Architecture phase.

---

## **5.3 Module Specification: Reproductive Efficiency & Culling (Barren Animals)**

**Context:** This module powers **Report 3 (Non-Financial)**. It acts as a decision-support system, filtering the herd to identify "Negative Assets"—animals consuming resources without producing value. It relies on complex logic aggregating breeding failures and time-based thresholds.

### **5.3.1 Database Schema Design**

Unlike vaccination (which is a scheduled event), "Barren" is a calculated status derived from the absence of success. We need a performant way to query this without scanning the entire history every time the user opens the app.

#### **A. Core Tables & Views**

**1.** `breeding_summary_snapshot` **(Materialized View or Cached Table)**

- *Purpose:* A nightly-updated summary table to allow fast loading of the report without complex real-time joins.
- *Columns:*
  - `animal_id` (PK)
  - `current_reproductive_status` (Enum: 'Open', 'Pregnant', 'Fresh', 'Dry')
  - `days_open` (Int: Days since last calving or birth)
  - `consecutive_failed_ais` (Int: Count of failures since last calving)
  - `last_heat_date` (Date)
  - `last_calving_date` (Date)
  - `barren_risk_score` (Int: 0-100, calculated metric)
  - `estimated_financial_loss` (Decimal: Cached value of feed cost drain)

**2.** `culling_candidates`

- *Purpose:* Stores the user's decision-making process for these problem animals.
- *Columns:*
  - `id` (PK)
  - `animal_id` (FK)
  - `date_flagged` (Date)
  - `reason_code` (Enum: 'Barren', 'Low Milk', 'Chronic Illness', 'Aggressive')
  - `status` (Enum: 'Under Review', 'Veterinary Check Scheduled', 'Marked for Sale', 'Sold')
  - `target_sale_price` (Decimal, Nullable)

### **5.3.2 Business Logic & Algorithms**

#### **A. The "Problem Classifier" Logic**

This logic runs nightly (Batch Job) to populate the `breeding_summary_snapshot`.

- **Logic 1: Critical (Red) - Immediate Action**
  - *Condition:* `consecutive_failed_ais >= 3` OR `days_open > 730`.
  - *Alert:* Triggers **Alert Type 9** (Barren 2 Years) or **Alert Type 10** (3x Failed AI).
  - *Action:* Flag as High Priority.
- **Logic 2: Concerning (Orange) - Warning Phase**
  - *Condition:* `consecutive_failed_ais = 2` OR (`days_open > 120` AND `days_open <= 365`).
  - *Alert:* Triggers **Alert Type 8** (Barren 1 Year).
- **Logic 3: Financial Loss Calculation (The "Drain" Metric)** The system estimates the "Cost of Open Days" (money spent feeding a non-pregnant cow).

  $$
  Loss = (\text{Days Open} - \text{Voluntary Waiting Period}) \times \text{Avg Daily Feed Cost}
  $$
  - *Note:* `Voluntary Waiting Period` defaults to 60 days. `Avg Daily Feed Cost` is pulled from the Finance Module (default ₹150/day if unknown).

#### **B. The "Mark for Sale" Workflow**

When a user decides to give up on a barren animal:

1. **User Action:** Clicks "Mark for Sale".
2. **System Action:**
   - Update `animal_profile.status` to 'For Sale'.
   - Create entry in `sales_ledger` (Draft state).
   - **Crucial:** Stop future vaccination reminders (Report 2) to prevent wasting medicine on an exit-bound animal.

### **5.3.3 AI Integration (Decision Support)**

This screen utilizes the AI to provide context beyond the raw numbers.

- **Scenario 1: Genetic Potential Override**
  - *AI Logic:* Check `pedigree_table`. If Mother's lifetime yield > Top 10% of herd:
  - *Prompt:* *"Warning: This cow is struggling to conceive, but she has elite genetics (Mother: \[Name\]). Consider one final hormone treatment before culling."*
- **Scenario 2: ROI Calculator**
  - *AI Logic:* Compare `estimated_sale_price` (meat/draft value) vs. `potential_future_milk_value`.
  - *Prompt:* *"Selling now nets \~₹20,000. If she conceives, her next lactation is worth \~₹60,000. Do you want to try a customized diet for 30 days?"*

### **5.3.4 Frontend Requirements**

#### **A. "Triage" Cards (UI Component)**

- **Visual Hierarchy:**
  - **Red Border/Background:** For animals >730 days open. Bold text: **"Loss: ₹\[Amount\]"**.
  - **Orange Border:** For animals approaching the threshold. Text: "Approaching barren status".
- **Quick Actions (Swipe or Button):**
  - "Vet Check" (Deep link to Calendar).
  - "Sell" (Deep link to Finance).

#### **B. Success Stories Widget**

- *Data Source:* Query `breeding_records` for animals that had `failed_ai_count >= 3` but are currently `is_pregnant = true`.
- *Display:* "Motivation: 3 cows recovered from this list last month."

---

### **Strategic Note on Inter-Module Dependencies**

- **Link to Finance:** This report is the primary feeder for the "Asset Deprecation" or "Culling Sales" revenue line.
- **Link to Inventory:** Stop allocating resources (Vaccines/Feed additives) to animals flagged as "Critical/Cull".

### **Next Step**

We have covered Health (Maintenance) and Barren Animals (Culling). The natural next step is the **Revenue Engine**.

Would you like to proceed with the **Milk Production & Quality** specification? This module tracks the daily income that justifies keeping the healthy animals and culling the barren ones.

**User**: Based on the **Comprehensive Handoff Documents** (specifically V3.0 through V11.4.6), the **Herd Structure & Composition** report (Report 4 under Non-Financial Reports) is a strategic tool designed to give the farmer a high-level overview of their farm's biological assets and long-term sustainability. Unlike daily operational reports, this screen is intended for quarterly review to assess herd balance and planning.

Here is a detailed breakdown of the screen and its functionality:

### **1. Purpose & Strategic Value**

- **Core Objective:** To provide a "big picture" view of the farm's population dynamics, answering questions like "Is my herd aging?" or "Do I have enough heifers to replace old cows?",.
- **Priority:** Medium (Report 4).
- **Usage Frequency:** Quarterly (checked by approximately 20% of users).

### **2. Screen Layout & Visualizations**

The screen is composed of several analytical sections designed to visualize demographic data.

#### **A. Current Herd Snapshot (Header)**

- **Total Count:** Displays the total number of animals as a large, prominent figure.
- **Species Breakdown:** Provides counts and percentages for:
  - **Cows** (e.g., 60%)
  - **Buffaloes** (e.g., 40%)
  - **Bulls**
  - **Mixed Young**,.

#### **B. Age Pyramid**

- **Visualization:** A horizontal bar chart or pyramid graph representing the distribution of animals across age groups.
- **Categories:** Calves (0-6m), Weaners (7-12m), Heifers (13-24m), and Adults (25m+).
- **Insight:** Helps the farmer visualize if the herd is "young" (growing) or "old" (declining),.

#### **C. Production Stage Distribution**

- **Scope:** Applies to female animals only.
- **Breakdown:** Displays counts and percentages for **Milking, Pregnant, Dry, Open,** and **Barren** animals.
- **Note:** Includes a note about overlapping statuses (e.g., an animal can be both Milking and Pregnant),.

#### **D. Herd Growth Trend**

- **Visualization:** A line graph showing the total herd size over the last 6 to 12 months.
- **Net Change Components:** breaks down the factors driving the trend:
  - **Born** (Additions)
  - **Purchased** (Additions)
  - **Sold** (Reductions)
  - **Died** (Reductions)
  - **Net Change:** The final calculation of growth or shrinkage,.

#### **E. Replacement Planning (Strategic Feature)**

This section is critical for long-term sustainability.

- **Exits:** Estimates expected exits over the next 12 months (due to culling age or natural turnover).
- **Replacements:** Counts available replacements (Heifers ready to breed or currently pregnant heifers).
- **Status Indicator:** Visual indicator (Green/Red) showing if replacements are **Adequate** or **Insufficient**.
- **Projection:** A forecast for the herd size in the next year,.

#### **F. Lactation Distribution**

- **Metric:** Counts animals by their current lactation number (1st, 2nd, 3rd, 4th, 5th+).
- **Insight:** Indicates herd maturity. A herd with mostly 1st and 2nd lactation animals is young and growing; a herd with mostly 5th+ is aging and production may soon decline,.

#### **G. Breed Composition**

- **Breakdown:** Lists specific breeds within each species (e.g., Gir, HF, Murrah) to show genetic diversity.

### **3. System-Generated Insights (AI Integration)**

The system analyzes the data to provide plain-text interpretations for the farmer, such as:

- *"Good: 50 productive adults (62%)"*
- *"Watch: Young stock 31% - High cost period"* (Indicating high feed costs with no immediate milk income)
- *"Good: Balanced age distribution"*,,.

### **4. Comparisons & Filters**

- **Comparison Mode:** Allows the user to compare **This Year vs. Last Year** structure, or compare **Cows vs. Buffaloes** side-by-side,.
- **Filters:** Users can filter the entire report by **Species** or **Production Stage**.

### **5. Actions & Export**

- **Export:** PDF download or Share Screenshot features are available for sharing with consultants or veterinarians.
- **Refresh:** Button to recalculate data based on the latest animal status changes.

**Gemini**: This report is the "Strategic Compass" for the farm. While the previous reports (Vaccination, Barren) are about *tactics* (fixing immediate problems), **Herd Structure & Composition** is about *strategy* (ensuring the farm exists in 5 years).

Below is **Section 5.4**, structured for the Architecture phase. This specification focuses on how to efficiently generate these heavy analytical aggregations without slowing down the mobile app.

---

## **5.4 Module Specification: Herd Demographics & Strategic Planning**

**Context:** This module powers **Report 4 (Non-Financial)**. It provides quarterly/annual strategic oversight. Unlike operational modules, this requires processing historical data to visualize trends (e.g., "Is my herd shrinking compared to last year?").

### **5.4.1 Database Schema Design**

Generating a "Growth Trend" or "Age Pyramid" requires calculating ages and statuses for every animal. Doing this in real-time for large herds is computationally expensive. We will use a **Snapshot Strategy**.

#### **A. Core Tables**

**1.** `herd_stats_snapshot`

- *Purpose:* A monthly frozen record of the herd's composition. Used to plot the "Growth Trend" line graph instantly.
- *Columns:*
  - `id` (PK)
  - `farm_id` (FK)
  - `snapshot_date` (Date)
  - `total_count` (Int)
  - `composition_json` (JSONB: Stores the breakdown by species/sex e.g., `{"cows": 40, "buffaloes": 15, "heifers": 10}`)
  - `production_json` (JSONB: Stores status counts e.g., `{"milking": 30, "dry": 10}`)
  - `net_change_breakdown` (JSONB: `{"born": 2, "died": 1, "sold": 0, "bought": 0}`)

**2.** `animal_lifecycle_events` **(Existing/Enhanced)**

- *Purpose:* Tracks the specific "Exit" and "Entry" events to calculate the *Net Change* components.
- *Columns:*
  - `event_type` (Enum: 'Birth', 'Purchase', 'Sale', 'Death', 'Cull')
  - `date` (Date)
  - `value_amount` (Decimal - optional linkage to Finance)

### **5.4.2 Business Logic & Algorithms**

#### **A. The "Age Pyramid" Algorithm**

This logic buckets animals into demographic cohorts. It runs on-demand when the user opens Report 4.

1. **Fetch:** Active animals where `status != 'Sold/Dead'`.
2. **Calculate Age:** $Age_{months} = \frac{(Today - BirthDate)}{30.44}$.
3. **Bucket Assignment:**
   - **Calves:** $0 \le Age < 7$ months.
   - **Weaners:** $7 \le Age < 13$ months.
   - **Heifers:** $13 \le Age < 25$ months (Females only).
   - **Young Bulls:** $13 \le Age < 25$ months (Males only).
   - **Adults:** $Age \ge 25$ months.
4. **Visualization Output:** Return two arrays (Males, Females) for the Frontend to render a horizontal bar chart (Population Pyramid).

\[Image of population pyramid chart\]

#### **B. The Replacement Planning Logic**

This helps the farmer answer: "Do I have enough daughters to replace the mothers?"

- **Step 1: Calculate "Exits" (Risk Analysis)**
  - Identify "At-Risk" Adults:
    - `Lactation Number > 6` OR
    - `Age > 9 Years` OR
    - `Status = 'Barren'`.
  - *Result:* `Estimated_Exits_12mo`.
- **Step 2: Calculate "Replacements" (Pipeline)**
  - Identify "Ready" Heifers:
    - `Age > 12 months` AND `Sex = Female`.
  - *Result:* `Available_Replacements`.
- **Step 3: Sustainability Status**
  - If $Available\_Replacements \ge Estimated\_Exits$, Status = **GREEN (Sustainable)**.
  - If $Available\_Replacements < Estimated\_Exits$, Status = **RED (Shrinking Herd)**.

### **5.4.3 System-Generated Insights (AI Integration)**

The AI Assistant acts as a Consultant here. We feed it the JSON snapshot, and it generates the text.

- **Input Data:**
  - `milking_percentage`: 62%
  - `young_stock_percentage`: 31%
  - `heifer_to_cow_ratio`: 0.4
- **Prompt Logic:**
  - *Rule 1 (Feed Cost Warning):* If `young_stock > 40%`, output: "Warning: High dependency ratio. 40% of your herd is consuming feed without producing milk."
  - *Rule 2 (Cash Flow Good):* If `milking > 60%`, output: "Excellent: >60% of your herd is generating daily revenue."
  - *Rule 3 (Future Proofing):* If `heifer_to_cow_ratio < 0.2`, output: "Risk: You have very few replacements coming up. You may need to buy cows next year."

### **5.4.4 Frontend Requirements (Visualization)**

#### **A. "Age Pyramid" Component**

- **Library:** Use a charting library like Recharts or Chart.js.
- **Type:** Stacked Bar Chart (Horizontal).
- **Axis:** Y-axis = Age Groups, X-axis = Count (Left=Male, Right=Female).
- **Interaction:** Clicking a bar (e.g., "Heifers") navigates to the Animal List filtered by that age group.

#### **B. "Production Donut"**

- **Type:** Donut Chart with center text showing Total Count.
- **Segments:** Milking (Green), Dry (Orange), Heifer (Blue), Calf (Grey).
- **Logic:** Since statuses overlap (Pregnant & Milking), we prioritize the *Economic State*:
  1. **Milking** (Highest Priority - Revenue generating)
  2. **Dry** (Cost generating)
  3. **Heifer/Calf** (Growth)
- *Note:* A secondary visual (small Venn diagram or toggle) can show the "Pregnant" overlap explicitly.

#### **C. "Trend Line" Component**

- **Type:** Line Chart.
- **Data Points:** Monthly snapshots from `herd_stats_snapshot`.
- **Tooltip:** Hovering over a month shows the `net_change` breakdown (e.g., "May: +2 Born, -1 Sold").

---

### **Strategic Integration Note**

This report is the "Verification" of the previous reports:

- If **Report 3 (Barren)** is ignored, **Report 4** will show an aging, unproductive herd (High "Dry" count, Low "Replacement" count).
- If **Report 2 (Vaccination)** is ignored, **Report 4** might show a dip in the "Calf" buckets due to mortality.

### **Next Step**

We have defined the Biological Assets (Health, Status, Demographics). Now we must define the *Output* of those assets.

**Would you like to proceed to the "Milk Production & Quality" module?** This is the massive daily-use engine that tracks the actual revenue generation.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Disease & Treatment History** screen serves two distinct functions within the application: it exists as an aggregate **Analytics Report** (Report 5) for the whole farm, and as a specific **Health History View** (Screen 7) for individual animals.

Here is a detailed discussion of the screen features, layout, and functionality.

### **1. Purpose & Strategic Value**

- **Core Objective:** To shift farm management from reactive treatment to proactive prevention by analyzing disease patterns, treatment effectiveness, and costs.
- **Key Insight:** It helps farmers answer: *"What diseases keep happening?"* and *"Is this specific animal cost-effective to keep given her health history?"*.
- **Usage Frequency:** Quarterly (checked by \~15% of users for deep analysis).

### **2. Screen 7: Individual Animal Health History View**

This detailed view is accessed via the **Individual Animal Profile** (Screen 3) and provides a complete medical timeline for a specific animal,.

#### **A. Summary Statistics (Header)**

Top-level metrics provide an instant health status snapshot:

- **Health Score:** A large circular progress indicator (0-100) color-coded (Green/Yellow/Red). It is calculated based on vaccination compliance (30%), deworming compliance (25%), disease incidence (25%), and treatment response (20%),.
- **Total Metrics:** Counts for Total Vaccinations, Total Deworming treatments, and Total Health Issues.
- **Cost Summary:** Displays lifetime health expenses (e.g., "₹12,450 total") to help evaluate the animal's ROI.

#### **B. Categorized History Tabs**

The screen is organized into four expandable category groups to keep the interface clean,:

1. **Vaccinations:** Chronological list showing vaccine name, date, and compliance status (On-time vs. Delayed).
2. **Deworming:** Shows treatments with a **Dual Timeline** feature (Days since last treatment vs. Days until next due).
3. **Health Issues:** Groups illnesses by status (Active/Under Treatment, Recovered, Chronic).
4. **Dehorning:** Shows the single dehorning event if applicable (for cows).

#### **C. Record Detail Card**

When a specific illness record is expanded, it displays comprehensive clinical data,:

- **Condition:** Disease name (e.g., Mastitis, Fever) and Severity (Mild/Moderate/Severe).
- **Treatment Protocol:** Whether **EVP** (Ethno-Veterinary Practices), Veterinary, or Combined therapy was used.
- **Timeline:** Onset date, Treatment start/end dates, and Duration (e.g., "Resolved in 5 days").
- **Outcomes:** Status (Resolved, Chronic, Died) and any follow-up requirements.
- **Documentation:** Thumbnails of photos (e.g., before/after images of a wound).

---

### **3. Report 5: Farm-Wide Disease & Treatment Analytics**

This version of the screen (found under Reports & Analytics) aggregates data across the *entire herd* to identify trends.

#### **A. Health Overview**

- **Top 10 Health Issues:** A bar chart ranking the most frequent diseases (e.g., Mastitis #1, Lameness #2) to help the farmer prioritize prevention,.
- **Preventive vs. Treatment:** A breakdown comparing money spent on prevention (vaccines/deworming) versus reaction (medicines/vet calls). The system provides insights if the ratio is poor.

#### **B. Seasonal & Pattern Analysis**

- **Seasonal Trends:** A line graph showing disease frequency by month to identify peak risk times (e.g., "More diseases in Monsoon"),.
- **High-Risk Animals:** A list of animals with frequent illnesses (repeat offenders), including total treatment costs and recommendations to schedule a vet visit.

#### **C. Treatment Effectiveness**

- **Recovery Rates:** Analyzes which treatments work best for specific conditions.
- **Cost Analysis:** Breaks down total costs by disease type and calculates the average cost per case.

---

### **4. AI Integration & Intelligence**

The AI Assistant (Gemini) adds a layer of analysis over the raw data,:

- **Recurrence Detection:** If an animal has the same condition multiple times (e.g., Mastitis 2x in 6 months), the AI flags it: *"Alert: Ganga has had Mastitis 2 times. Consider preventive measures"*.
- **Pattern Recognition:** The AI can analyze the timeline to suggest correlations, such as *"Milk production dropped 30% during the last fever episode"*.
- **Recommendations:** System-generated suggestions like *"Maintain current preventive care - compliance is excellent"* or *"Consider increasing monitoring for Mastitis based on history"*.

### **5. Actions & Export**

- **Filters:** Users can filter history by Date Range, Disease Type, Severity, or Cost.
- **Export:** The screen supports exporting a **PDF Report** (Detailed history or Summary) or **Excel/CSV** data for veterinarians or insurance claims,.

**Gemini**: This module serves a dual purpose: it acts as the detailed medical record for the individual animal (Screen 7) and the epidemiological dashboard for the entire farm (Report 5).

Here is **Section 5.5**, detailing the architecture required to support both the granular timeline view and the aggregate trend analysis.

---

## **5.5 Module Specification: Disease Tracking & Health Analytics**

**Context:** This module powers **Screen 7 (Individual Health)** and **Report 5 (Farm Analytics)**. It creates a closed loop between diagnosis, treatment, and financial impact, feeding directly into the "Health Score" logic defined in Section 5.1.

### **5.5.1 Database Schema Design**

To enable "Trend Analysis" (e.g., Seasonal spikes), we cannot store diseases as simple text strings. We must use a standardized master list while allowing custom treatment logs.

#### **A. Core Tables**

**1.** `disease_master` **(Reference Table)**

- *Purpose:* Standardized list of conditions to allow grouping and analytics.
- *Columns:*
  - `id` (PK)
  - `name` (e.g., "Mastitis", "FMD", "Bloat")
  - `category` (Enum: 'Infectious', 'Metabolic', 'Reproductive', 'Physical\_Injury')
  - `standard_recovery_days` (Int: Baseline for measuring "Treatment Response")

**2.** `clinical_cases` **(The Episode)**

- *Purpose:* Grouping multiple treatments under a single "Case" (e.g., one bout of Mastitis might have 3 days of injections).
- *Columns:*
  - `id` (PK)
  - `animal_id` (FK)
  - `disease_id` (FK)
  - `start_date` (Date)
  - `end_date` (Date, Nullable)
  - `status` (Enum: 'Active', 'Recovered', 'Chronic', 'Fatal')
  - `severity` (Enum: 'Mild', 'Moderate', 'Severe')
  - `photos` (Array of URLs - Documenting wounds/symptoms)

**3.** `treatment_logs` **(The Intervention)**

- *Purpose:* The actual interventions applied to a case.
- *Columns:*
  - `id` (PK)
  - `case_id` (FK)
  - `treatment_date` (DateTime)
  - `treatment_type` (Enum: 'Allopathic', 'Homeopathic', 'EVP\_Ethno\_Vet', 'Surgical')
  - `medicine_id` (FK - Linked to Inventory)
  - `dosage_administered` (Decimal)
  - `cost_incurred` (Decimal - *Auto-calculated from Inventory or Manual Override*)
  - `performed_by` (User ID or 'External Vet')

### **5.5.2 Business Logic & Algorithms**

#### **A. Health Score Component (The remaining 45%)**

In Section 5.2, we defined Vaccination (30%) and Deworming (25%). This module calculates the remaining 45%.

1. **Disease Incidence Score (Weight: 25%)**
   - *Logic:* Measures frequency of illness in the last 12 months.
   - *Formula:* Start with **25 points**.
     - Deduct **5 points** for every "Acute" case.
     - Deduct **15 points** for every "Chronic" condition.
     - *Min Score:* 0.
2. **Treatment Response Score (Weight: 20%)**
   - *Logic:* Measures how quickly the animal bounces back compared to the norm.
   - *Algorithm:*
     - Fetch `standard_recovery_days` from `disease_master`.
     - Calculate `actual_duration` = `end_date` - `start_date`.
     - If `actual_duration` $\le$ `standard`, **Full Points (20)**.
     - If `actual_duration` > `standard` by 50%, **Half Points (10)**.
     - If `status` = 'Chronic', **Zero Points**.

#### **B. The "Recurring Offender" Algorithm (AI Trigger)**

- **Trigger:** On saving a new `clinical_case`.
- **Logic:**
  - Query `clinical_cases` for the same `animal_id` and `disease_id` in the last 180 days.
  - If `count > 1`, set flag `is_recurrent = true`.
  - **Action:** Trigger Alert: *"Recurrent \[Disease Name\] detected. Review preventive protocols."*

#### **C. Seasonal Analysis (Report 5)**

- **Query:** Aggregate count of `clinical_cases` grouped by `Month(start_date)` and `disease_id`.
- **Output:** JSON structure for the line graph: `[{month: "June", mastitis: 5, fever: 2}, {month: "July", ...}]`.
- **Insight Generation:** Compare current month count vs. previous year's same month.

### **5.5.3 AI Integration Points**

The AI looks for correlations that simple queries miss.

- **Prompt 1: Cost-Benefit Analysis**
  - *Input:* Animal's `total_health_cost` (Lifetime) vs. `milk_revenue` (Lifetime).
  - *Insight:* *"This animal has spent ₹12,450 on health care, which is 40% of her lifetime revenue. This is significantly higher than the herd average of 12%."*
- **Prompt 2: Treatment Effectiveness**
  - *Input:* Compare recovery times for "Mastitis" using "Antibiotic A" vs. "EVP (Herbal)".
  - *Insight:* *"Data indicates EVP treatment for mild Mastitis results in similar recovery times (5 days) to antibiotics but costs 80% less."*

### **5.5.4 Frontend Requirements**

#### **A. Screen 7: The "Medical Timeline" (Individual)**

- **Visual Component:** Vertical Timeline.
  - *Left Side:* Date.
  - *Right Side:* Card showing Disease Name, Severity Badge (Red/Orange/Yellow), and Cost.
- **Interactivity:** Clicking the card expands to show the `treatment_logs` (medicines given) and Before/After photos.

#### **B. Report 5: The "Analytics Dashboard" (Farm-Wide)**

- **Visualization 1: "Top 10 Enemies"**
  - Horizontal Bar Chart.
  - Y-Axis: Disease Name.
  - X-Axis: Case Count.
- **Visualization 2: "Prevention vs. Cure"** \*
  - Stacked Bar Chart: 100% stack.
  - Green Segment: Cost of Vaccine + Deworming.
  - Red Segment: Cost of Clinical Treatments.
  - *Goal:* Green segment should be larger than Red.

---

### **Strategic Integration Note**

- **Inventory Link:** This module is the primary consumer of "Medicine" stock. Automated deduction is critical to keep inventory accurate.
- **Finance Link:** This is often the source of "Variable Cost" spikes. The `cost_incurred` field must seamlessly populate the `Expense Report`.

### **Next Step**

We have now fully specified the **Animal Asset** (Identity, Health, Lifecycle, and Disease).

The next logical step is to specify the **Production Module (Milk)**. This is the "Income" engine that offsets all the "Costs" we have just defined.

Would you like to proceed to **Section 6: Milk Production & Quality Module**? This will cover daily recording, batch entry, and lactation curves.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Milk Production Report** (Report 3 under Non-Financial Reports) is a sophisticated analytics tool that visualizes the farm's core output.

It distinguishes itself from simple financial reports by using the **Sold-First Allocation Method**, meaning it tracks total biological production (Sold + Calf Feed + Home Use + Waste) rather than just sales revenue.

Here is a detailed breakdown of the screen and its functionality:

### **1. Purpose & Strategic Value**

- **Core Objective:** To track production trends, seasonal variations, and allocation efficiency (how much milk is actually sold vs. consumed on-farm),.
- **Key Innovation (V8.0):** It reconciles the "Sold-First" data entry method, where the farmer enters the exact amount sold to the cooperative, and the system reverse-calculates total production by adding estimates for calf feeding and home consumption.
- **Frequency:** Checked Monthly or Quarterly.

### **2. Screen Layout & Visualizations**

The screen is designed to move from high-level metrics to granular details.

#### **A. Summary Statistics (Header)**

This section provides an instant snapshot of the selected period (e.g., This Month or Last Quarter).

- **Total Produced:** The aggregate of all milk generated by the herd.
- **Milk Sold:** The volume delivered to the cooperative (the revenue-generating portion).
- **Allocation Efficiency:** A percentage showing what portion of production was sold (e.g., "76% Sold"). Regional averages are often provided for comparison.
- **Revenue Generated:** The total income derived specifically from the sold portion.

#### **B. Allocation Breakdown (Visuals)**

To help the farmer understand where their milk goes, this section uses specific charts:

- **Allocation Pie Chart:** breaks down the total volume into:
  - **Sold:** Blue/Green segment.
  - **Calf Feed:** Amber segment (Investment in future herd).
  - **Home Use:** Blue segment (Family consumption).
  - **Waste/Spoilage:** (New in V11.3) Red segment for spilled or antibiotic-contaminated milk,.
- **Trend Line Graph:** A 6-month view showing **Total Production vs. Milk Sold**. This helps identify if production is dropping or if home/calf consumption is eating into profits.

#### **C. Detailed Breakdown Table**

This table lists data by recording period (usually bi-monthly: 1st-15th and 16th-End).

- **Columns:** Period Name, Total Produced, Sold Amount, Calf/Home Use, Fat %, and Revenue.
- **Trend Indicators:** Arrows (↑/↓) show performance against the previous period (e.g., "+8.7% ↑").
- **Data Source Indicator:** Shows how the data was entered (Manual, Camera OCR, or SMS Import) to help verify accuracy.

### **3. Individual Animal Tracking (Optional Feature)**

If the user has enabled **Individual Animal Milk Tracking** in settings, this report transforms to include granular animal performance data,.

#### **A. Rankings**

- **Top Producers:** Lists animals with the highest average daily yield to identify breeding candidates.
- **Low Producers:** Flags animals producing below the herd average, suggesting potential health issues or culling candidates.

#### **B. Lactation Curves**

- **Visual Graph:** Plots Days in Milk (X-axis) vs. Yield (Y-axis).
- **Hybrid Data:** Combines individual daily records with bi-monthly cooperative totals to create a smooth curve, even if the farmer doesn't record every single day.
- **Persistency:** Analyzes how well animals maintain production after their peak.

### **4. AI Integration & Insights**

The AI Assistant (Gemini) analyzes this report to provide proactive insights rather than just raw numbers:

- **Trend Analysis:** *"Production is stable, but slightly below the expected seasonal average for winter."*.
- **Allocation Advice:** *"You sold 76% of production. Regional average is 78%. Consider weaning older calves to increase sales."*.
- **Health Correlation:** If individual tracking is on, the AI can correlate drops in milk yield with health events (e.g., *"Ganga's production dropped 18% during her mastitis treatment"*).
- **Revenue/Production Disconnect:** The AI highlights if revenue is dropping despite stable production (indicating a drop in Fat/SNF quality or milk price).

### **5. Actions & Export**

- **Filters:** Users can filter by Date Range, Cooperative Name, or (if enabled) Specific Animals.
- **Export:**
  - **PDF:** A formal production report suitable for sharing with veterinarians or consultants.
  - **Excel/CSV:** Raw data for detailed financial analysis.
- **Missing Data Workflow:** If sales data is missing for a production record, a "Bulk Add Sales" modal allows the farmer to fill in the gaps.

**Gemini**: This is the "Revenue Engine" of the application. Unlike the previous modules (Health, Demographics) which track *assets*, this tracks the *output* of those assets. The "Sold-First Allocation" logic you described is a critical differentiator for the Indian market, where specific sales data (from Cooperative slips) is often more accurate than daily manual recording of total yield.

Here is **Section 6**, structured for the Architecture phase.

---

## **6.0 Module Specification: Milk Production & Quality**

**Context:** This module powers **Report 3 (Non-Financial)** and feeds directly into the Finance Module. It handles the complex "Reverse Calculation" logic (Sold -> Total) and manages the critical Volume vs. Quality (Fat/SNF) trade-off.

### **6.1 Database Schema Design**

We need a dual-layer schema: one for **Aggregate Sessions** (Herd-level sales) and one for **Individual Records** (Animal-level yield).

#### **A. Core Tables**

**1.** `milk_sessions_log` **(The "Sold-First" Anchor)**

- *Purpose:* Captures the verified data from the Dairy Cooperative slip.
- *Columns:*
  - `id` (PK)
  - `farm_id` (FK)
  - `session_date` (Date)
  - `session_time` (Enum: 'Morning', 'Evening')
  - `sold_volume_liters` (Decimal: Verified quantity)
  - `fat_percentage` (Decimal)
  - `snf_percentage` (Decimal)
  - `milk_price_per_liter` (Decimal)
  - `total_revenue` (Decimal - *Auto-calc*)
  - `data_source` (Enum: 'Manual', 'OCR', 'SMS\_Parsing')

**2.** `milk_allocation_log` **(The "Reverse Calc" Components)**

- *Purpose:* Tracks the non-sold milk to compute "Total Production".
- *Columns:*
  - `session_id` (FK - Links to `milk_sessions_log`)
  - `home_consumption` (Decimal: Default 0)
  - `calf_feed_total` (Decimal: Default 0)
  - `waste_spoilage` (Decimal: Default 0)
  - `waste_reason` (Text: e.g., "Mastitis antibiotic withdrawal")

**3.** `animal_milk_yields` **(Optional - Individual Tracking)**

- *Purpose:* Granular per-animal data. Only populated if "Individual Tracking" is enabled.
- *Columns:*
  - `id` (PK)
  - `session_id` (FK, Nullable)
  - `animal_id` (FK)
  - `yield_liters` (Decimal)
  - `is_abnormal` (Boolean: Flagged by AI if deviation > 20%)

### **6.2 Business Logic & Algorithms**

#### **A. The "Sold-First" Reverse Calculation**

This logic runs whenever a user enters a Sales Record (Manual/OCR/SMS).

- **Formula:**

  $$
  Total_{Production} = Vol_{Sold} + Vol_{Home} + Vol_{Calves} + Vol_{Waste}
  $$
- **Calf Estimation Logic:**
  - If specific calf records exist in `animal_health_tasks` (feeding plan), sum those.
  - Else, apply `Default_Calf_Allocation` (e.g., 2.0 Liters/day) defined in User Settings.

#### **B. Lactation Curve Modeling (Wood’s Gamma Model)**

To generate the "Lactation Curve" graph even with missing data:

- **Algorithm:** Use a simplified Wood's model $Y_t = at^b e^{-ct}$.
  - $Y_t$: Yield at day $t$.
  - $a$: Initial production capability.
  - $b$: Rate of increase to peak.
  - $c$: Rate of decline (Persistency).
- **Application:** The system fits this curve to the available data points for each animal to "fill in the blanks" for missing days.

#### **C. Quality-Adjusted Revenue Calculation**

In India, milk price is rarely fixed; it depends on Fat/SNF.

- **Logic:**
  - If `price_per_liter` is provided: $Revenue = Vol_{Sold} \times Price$.
  - If `price_per_liter` is NULL:
    - Fetch `rate_chart_id` (User Setting).
    - Lookup Price based on `fat_percentage` and `snf_percentage`.
    - *Output:* Calculated Revenue.

### **6.3 AI Integration (Gemini Insights)**

The AI moves beyond reporting to *diagnosis*.

- **Insight 1: The "Hidden Loss" Detector**
  - *Trigger:* `waste_spoilage > 0` for 3 consecutive days.
  - *Prompt:* "User has discarded 15L of milk in 3 days due to Mastitis. Calculate the financial loss (15L \* Avg Price) and flag this as a 'Medical Loss' in the Finance report."
- **Insight 2: Persistency Analysis**
  - *Trigger:* Compare current month's decline rate ($c$) vs. standard curve.
  - *Prompt:* "Herd production is dropping 12% month-over-month (Standard is 7%). Suggest checking feed quality or heat stress factors."
- **Insight 3: Anomaly Detection**
  - *Trigger:* Individual yield drops > 20% in 24 hours.
  - *Prompt:* "Alert: \[Cow Name\] dropped from 12L to 8L. This is often an early sign of illness (Fever/Mastitis). Check temperature."

### **6.4 Frontend Requirements**

#### **A. The "Allocation Donut" (Report 3)**

- **Component:** Interactive Pie Chart.
- **Segments:**
  - **Sold (Green):** The "Profit" slice.
  - **Calf (Orange):** The "Investment" slice.
  - **Home (Blue):** The "Utility" slice.
  - **Waste (Red):** The "Loss" slice.
- **Interaction:** Clicking "Calf" drills down to the Calf Feeding list.

#### **B. The "Production vs. Revenue" Trend**

- **Component:** Dual-Axis Line Chart.
- **Left Y-Axis:** Volume (Liters) - Blue Line.
- **Right Y-Axis:** Fat % - Yellow Dotted Line.
- **Insight:** Allows farmer to see the inverse relationship (often as Volume goes up, Fat goes down).

#### **C. "Bulk Sales Entry" Modal**

- **UX:** A calendar view where the user can click multiple dates.
- **Action:** "Fill Missing Sales".
- **Input:** "Paste SMS Text" box. The system parses the standard cooperative SMS format (Date / Shift / Fat / SNF / Price) to auto-fill the rows.

---

### **Strategic Integration Note**

- **Finance Module:** This module *creates* the Revenue entries. Every "Session Log" automatically posts a credit to the `revenue_ledger`.
- **Health Module:** A drop in yield (tracked here) is often the *first* trigger for a Health Event (Section 5.5).

### **Next Step**

We have covered the **Assets** (Animals) and the **Revenue** (Milk). The final major piece of the core operations is the **Expense & Finance Engine**.

Would you like to proceed to **Section 7: Financial Management & Profitability**? This will cover the "Profit Per Animal" logic and the expense categorization that ties everything together.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Dry Period Management Report** is a specialized analytical tool located within the Reports & Analytics section. It allows farmers to monitor and optimize the "dry period"—the critical resting phase before calving where milking is stopped to allow the animal to regenerate mammary tissue and build energy reserves for the next lactation.

Here is a detailed breakdown of the screen and its functionality:

### **1. Purpose & Strategic Value**

- **Core Objective:** To ensure every pregnant animal gets the correct amount of rest before calving (typically 60-75 days for cows and 90 days for buffaloes) to maximize future milk yield and health,.
- **Key Insight:** Identifying animals that have been dry too long (financial loss) or too short (health risk/production loss).
- **Availability:** This is a **New Feature** introduced in the V11.3/V11.4 updates.

### **2. Screen Layout & Sections**

The report is divided into four distinct sections to help the farmer track current status and plan future actions.

#### **A. Currently Dry Animals (Status Monitor)**

This section lists animals that have already stopped milking and are currently in the resting phase.

- **Metrics:** Displays a count and a detailed list.
- **List Details:** Each entry shows:
  - **Animal ID:** Name and Tag.
  - **Days Dry:** Current duration of the dry period (e.g., "Day 45 of 60").
  - **Expected Calving:** The target date for the dry period to end.
- **Visuals:** Uses **Blue** color coding to indicate the "Currently Dry" status (Phase 3 of the alert lifecycle).

#### **B. Entering Dry Period Next 30 Days (Planning)**

This section is a forward-looking schedule to help farmers plan feed reduction and milking cessation.

- **Content:** Lists animals scheduled to start their dry period within the next month.
- **List Details:**
  - **Drying Date:** The specific date calculated by the system to stop milking.
  - **Days Until Dry:** A countdown to the start of the process.
  - **Current Production:** Displays current milk yield to help the farmer judge the difficulty of drying off.
- **Visuals:** Uses **Yellow** (Preparation Phase 1) and **Orange** (Active Drying Process Phase 2) color coding to indicate urgency.

#### **C. Dry Period Performance Metrics (Analytics)**

This section analyzes how well the farm adheres to best practices.

- **Average Dry Period Length:** Calculates the farm-wide average (e.g., "Average: 58 days").
- **Target Comparison:** Compares the farm average against the standard (60-75 days for cows, 90 for buffaloes).
- **Distribution Chart:** A histogram or chart classifying dry periods into:
  - **Too Short (<50 days):** Risk of low future production.
  - **Optimal (60-90 days):** Ideal target.
  - **Too Long (>100 days):** Economic loss due to extended non-productive days.
- **Protocol Compliance:** A percentage indicating how often the drying protocol (milking frequency reduction) was followed.

#### **D. Historical Analysis**

- **Trends:** Shows a 12-month view of dry period trends to see if management is improving.
- **Complications:** Counts health issues reported specifically during the dry period (e.g., "2 cases of mastitis during dry period").
- **Correlation:** Analyzes the relationship between dry period length and subsequent calving outcomes or production (if AI insights are enabled).

### **3. Calculation Logic**

The report relies on specific formulas to generate its dates and metrics:

- **Drying Date Formula (Cows):** `Expected Calving Date - 75 days`.
- **Drying Date Formula (Buffaloes):** `Expected Calving Date - 90 days`.
- **Automatic Status Update:** The system automatically transitions an animal's production stage from "Milking" to "Dry" on the calculated date, unless manually overridden.

### **4. Actions & Export**

- **Export:** The report can be exported as a **PDF** or **Excel** file for detailed offline analysis.
- **Links:** The screen links directly to the **"View Drying Protocol"**, which provides a step-by-step guide on reducing feed and milking frequency over a 10-15 day period,.

### **5. Dashboard Integration**

Data from this report surfaces on the main Dashboard to ensure visibility:

- **Quick Stats:** A card on the dashboard displays "X animals entering dry period this month".
- **Filtering:** Tapping this dashboard card acts as a shortcut, filtering the animal list to show only those with active dry period alerts.

**Gemini**: This report acts as the bridge between one lactation cycle and the next. It manages the "Pause Button" on revenue generation to ensure future profitability.

Here is **Section 6.5**, detailing the architecture for **Dry Period Management**. This fits logically under the Production Module because "Drying Off" is the termination of the production cycle.

---

## **6.5 Module Specification: Dry Period Management**

**Context:** This module powers the **Dry Period Management Report (New Feature V11.4)**. It automates the transition from "Milking" to "Dry" and provides analytics to optimize this non-revenue phase. It strictly enforces the species-specific rules (75 days for Cows, 90 days for Buffaloes) defined in the settings.

### **6.5.1 Database Schema Design**

We need to track two things: the *plan* (Protocol) and the *outcome* (Actual Dry Period).

#### **A. Core Tables**

**1.** `dry_period_log` **(The Cycle Record)**

- *Purpose:* Stores the historical performance of the dry period for every lactation cycle.
- *Columns:*
  - `id` (PK)
  - `animal_id` (FK)
  - `lactation_number` (Int)
  - `expected_calving_date` (Date)
  - `target_dry_date` (Date - *Calculated*)
  - `actual_dry_date` (Date - *User Input*)
  - `actual_calving_date` (Date)
  - `days_dry_total` (Int - *Computed: Actual Calving - Actual Dry*)
  - `status` (Enum: 'Planned', 'Active', 'Completed', 'Aborted')

**2.** `drying_protocol_tasks` **(The Step-Down Process)**

- *Purpose:* Tracks the specific daily actions during the 10-15 day "Drying Off" phase (e.g., "Skip Evening Milking").
- *Columns:*
  - `id` (PK)
  - `dry_log_id` (FK)
  - `date` (Date)
  - `action` (Enum: 'Reduce\_Concentrate', 'Skip\_Morning', 'Skip\_Evening', 'Stop\_Milking', 'Intramammary\_Antibiotic')
  - `is_completed` (Boolean)

### **6.5.2 Business Logic & Algorithms**

#### **A. The "Target Date" Calculator**

This logic runs whenever a pregnancy is confirmed or `expected_calving_date` (ECD) is updated.

- **Formula:**
  - If Species = 'Cow': $Target = ECD - 75 \text{ days}$.
  - If Species = 'Buffalo': $Target = ECD - 90 \text{ days}$.
- **Action:**
  - Create entry in `dry_period_log`.
  - Schedule **Alert Type 3** (Dry Period Prep - Phase 1) for $Target - 15 \text{ days}$.

#### **B. The "Efficiency Classifier" (Analytics)**

This logic buckets closed records for the "Performance Metrics" chart.

- **Input:** `days_dry_total`.
- **Buckets:**
  - **Critical Short:** $< 45$ days (Health Risk/Colostrum quality issues).
  - **Short:** $45 - 59$ days (Sub-optimal).
  - **Optimal:** $60 - 90$ days.
  - **Extended (Loss):** $> 90$ days (Feed cost drain without revenue).
- **Financial Impact Calculation:**
  - If "Extended": $Loss = (\text{Days} - 90) \times \text{Avg Daily Feed Cost}$.

#### **C. Protocol Compliance Logic**

- **Goal:** Ensure the farmer didn't just stop milking abruptly (which causes Mastitis).
- **Calculation:**
  - Fetch `drying_protocol_tasks` for the animal.
  - $Compliance \% = (\text{Completed Tasks} / \text{Total Scheduled Tasks}) \times 100$.
  - *Rule:* If Compliance < 80%, flag as "Improper Drying" (Risk factor for next lactation mastitis).

### **6.5.3 AI Integration (Gemini Insights)**

The AI uses this data to predict future performance.

- **Insight 1: The "Missed Opportunity" Alert**
  - *Trigger:* User keeps milking past the Target Dry Date.
  - *Prompt:* "You are milking \[Cow ID\] 10 days past her dry date. Warning: Continuing to milk will reduce her *next* lactation yield by an estimated 15% due to lack of tissue regeneration. Recommend drying off immediately."
- **Insight 2: Correlation Analysis**
  - *Trigger:* Post-calving analysis.
  - *Prompt:* "Comparison: Cows with a 65-day dry period produced 12% more milk in the first month than cows with a 40-day dry period."

### **6.5.4 Frontend Requirements**

#### **A. "Dry Off Scheduler" (The Planning View)**

- **Visual:** Calendar Timeline.
  - **Yellow Zone:** The "Step Down" phase (15 days before Dry Date). Shows tasks like "Cut Concentrate Feed".
  - **Blue Zone:** The "Rest" phase.
- **Action:** "Start Protocol" button initiates the checklist for a specific animal.

#### **B. "Performance Histogram" (The Analytics View)**

- **Component:** Bar Chart.
  - **X-Axis:** Days Dry (0-30, 31-60, 61-90, 90+).
  - **Y-Axis:** Number of Animals.
  - **Color Coding:** Red (0-45 and 90+) / Green (45-90).

#### **C. Impact Card**

- **Display:** "Financial Impact of Over-Dried Animals".
- **Value:** "₹ \[Amount\] spent on non-productive feed (Days > 90)."

---

### **Strategic Integration Note**

- **Link to Inventory:** When the "Dry Off" protocol is active, the system should suggest **Dry Cow Therapy** tubes (medicines) and reduce the **Concentrate Feed** allocation in the Inventory projections.
- **Link to Milk Module:** Once `actual_dry_date` is reached, the animal is removed from the "Milking List" to prevent accidental data entry of 0 liters.

### **Next Step**

We have now defined the entire biological lifecycle:

1. Structure & Demographics (Report 4)
2. Health & Disease (Report 2, 5, Screen 7)
3. Reproduction (Report 3 - Barren)
4. Production (Report 3 - Milk)
5. Transitions (Report - Dry Period)

The final piece of the puzzle is the **Financial Layer** that ties all these activities to money.

**Would you like to proceed to Section 7: Financial Management & Profitability?** This will cover the "Profit Per Animal" logic, Expense Categorization, and the P&L Statement.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the "AI & Utilities" component of Dairy Sathi is designed around a **Zero-Cost, Hybrid Architecture** that leverages the Google Gemini API free tier while ensuring offline functionality. It transforms the application from a simple record-keeping tool into an intelligent Decision Support System (DSS).

Here is a detailed discussion of the AI and Utilities ecosystem.

### **1. AI Architecture: The "Zero-Cost" Strategy**

The application integrates AI without incurring subscription costs by strictly managing the **Gemini API Free Tier** limits (60 requests/minute, 1,500 requests/day).

- **Priority Queuing System:** To prevent quota exhaustion, requests are categorized into four tiers:
  1. **Critical (Tier 1):** Health diagnostics and emergency queries. These bypass queues and use a reserved pool of 300 requests/day. Wait time is 0 seconds.
  2. **High (Tier 2):** Breeding optimization and EVP protocols. Short wait times (up to 30s).
  3. **Medium (Tier 3):** Financial insights and report generation. Moderate wait times (up to 2 mins).
  4. **Low (Tier 4):** Non-urgent tasks like name suggestions. These can be deferred to off-peak hours (2 AM - 4 AM) for background processing.
- **Fair-Share Algorithm:** The system dynamically distributes the daily quota among farms based on their activity levels to prevent a single user from monopolizing the service.
- **Aggressive Caching:** Common queries (e.g., Ethno-Veterinary Protocols) are cached locally for 30 days, reducing API calls by an estimated 40-50%.

### **2. AI Assistant & Use Cases**

The AI Assistant is accessible via a dedicated tab, header icons, and context-aware FAB actions. It supports **native multilingual processing** (Gujarati, Hindi, English) without an intermediate translation layer, ensuring zero translation costs and better cultural context.

The system supports **12 Core Use Cases**:

#### **A. Health & Veterinary Support**

- **Health Diagnostics:** Users can upload photos or describe symptoms via voice. The AI analyzes visual and textual data to provide preliminary assessments and recommend Ethno-Veterinary Practices (EVP).
- **Medical Liability Protection:** The system includes a strict framework that prevents the AI from providing definitive medical diagnoses. Every health response includes a mandatory disclaimer and filters out prohibited phrases like "diagnosed with" or "prescription".
- **EVP Knowledge Base:** The AI retrieves validated traditional herbal remedies from a local RAG (Retrieval-Augmented Generation) system for conditions like Mastitis or Fever.

#### **B. Breeding Intelligence**

- **Precision Breeding:** The AI analyzes historical heat cycles and lactation curves to recommend the optimal breeding window (12-18 hours post-heat).
- **Heat Cycle Prediction:** It identifies irregular patterns in heat cycles (e.g., "Ganga's cycles are regular at 21 days") to predict the next heat date.
- **Backward Linking:** If an AI record is added without a heat record, the AI can auto-generate the missing heat event based on the insemination timing.

#### **C. Financial Intelligence**

- **Deterministic Calculations:** To prevent AI "hallucinations" (math errors), the app performs all arithmetic (profit/loss, ROI) using JavaScript. The AI only *interprets* these pre-calculated numbers to provide insights.
- **Anonymization:** Financial data sent to the AI is stripped of PII (vendor names, transaction IDs). Users must explicitly consent to this feature.
- **Cost Optimization:** The AI analyzes expense categories (e.g., Feed, Vet) to identify cost-saving opportunities or anomalies (e.g., "Feed costs rose 40% this month").

### **3. RAG with Local Context Injection**

A major innovation in V8.0/V11.3 is the handling of offline data. Standard RAG (Retrieval-Augmented Generation) only sees cloud data. Dairy Sathi injects **local pending changes** (from the sync queue) into the AI prompt.

- *Example:* If a farmer asks, "Should I breed Ganga?", and they just recorded a "Sold" status offline, the AI sees the local change and responds, "Ganga was sold 2 hours ago," rather than giving breeding advice based on outdated cloud data.

### **4. Utilities & Tools**

The "Utilities" are the functional tools that power data entry and management, designed for an offline-first environment.

#### **A. Enhanced Milk Recording Tools**

- **Camera OCR (Gemini Vision):** Farmers can take a photo of their cooperative payment slip. The system compresses the image by 95% (for rural networks) and uses AI to extract milk liters, fat %, and payment amount.
- **SMS Parser:** A zero-cost utility that parses payment SMS messages from dairy cooperatives using Regex. It works completely offline and extracts structured data to pre-fill milk records.

#### **B. Search & Navigation Utilities**

- **MiniSearch:** A client-side search engine (6KB size) that allows full-text search of 1,000+ records in under 50ms without internet. It supports phonetic transliteration, so typing "Ganga" finds "ગંગા".
- **QR/Barcode Scanner:** A built-in utility to scan ear tags for instant animal lookup.
- **Voice-First Data Entry:** An "Honest" voice implementation. It uses on-device Web Speech API for basic input but clearly communicates that complex AI voice features require internet, avoiding false offline promises.

#### **C. Data Management Utilities**

- **Backup System (4 Layers):** Includes automatic local backups to a dedicated device directory (`/storage/emulated/0/DairySathi/Backups/`), Firebase Cloud sync, and Google Drive integration.
- **Data Migration:** A semantic versioning system handles database schema updates automatically, ensuring data survives app updates.
- **Recursive Soft Delete:** A protection utility that ensures if an animal is deleted, all its linked records (health, breeding) are soft-deleted (archived) rather than destroyed, allowing for a 30-day restoration window.

#### **D. PWA Utilities**

- **Home Screen Shortcuts:** Android users can long-press the app icon to access "Add Animal" or "Record Milk" directly.
- **Badging API:** The app icon shows a numeric badge indicating the number of active alerts.

**Gemini**: This is the "Brain" of the application. The architecture you described is highly specific and innovative because it prioritizes **Cost Control** (Zero-Cost Free Tier) and **Offline Reliability** over raw power. This "Hybrid AI" approach—using local logic for math/search and Cloud AI only for reasoning/vision—is the correct architectural choice for the Indian rural context.

Here is **Section 7** (Note: I have numbered this Section 7 to keep the flow, pushing Finance to Section 8), structured for the Architecture phase.

---

## **7.0 Module Specification: AI Architecture & Core Utilities**

**Context:** This module is a horizontal service layer. It provides intelligence (Gemini API) and essential tools (Search, OCR, Backup) to all other modules. The architecture is strictly constrained by the **Gemini Free Tier limits** (15 TPM / 1,500 RPD) and the **Offline-First** requirement.

### **7.1 AI Service Architecture (The "Zero-Cost" Engine)**

This system does not simply "call the API." It uses a **Gatekeeper Pattern** to manage the scarce quota.

#### **A. The Priority Queue Manager**

- **Component:** A client-side logic layer (Redux Middleware or Service Worker).
- **Mechanism:** Intercepts all AI requests and assigns a `priority_level`.
  - **Tier 1 (Critical):** Emergency Health. *Action:* Immediate dispatch. Bypass queue.
  - **Tier 2 (High):** Breeding/EVP. *Action:* Dispatch if `requests_last_minute < 10`. Else, delay 5s.
  - **Tier 3 (Medium):** Reports/Finance. *Action:* Dispatch if `requests_last_minute < 5`. Else, delay 30s.
  - **Tier 4 (Low):** Naming/Fun. *Action:* Queue for "Off-Peak" (Background Sync Job).

#### **B. Local Context Injection (Offline RAG)**

Standard RAG fails if the device is offline or has pending syncs. We use **Client-Side Context Injection**.

- **Workflow:**
  1. User asks: *"Is Ganga ready for breeding?"*
  2. **Step 1 (DB Lookup):** Fetch Ganga's record from local SQLite.
  3. **Step 2 (Sync Queue Check):** Check `sync_mutation_queue` for pending changes (e.g., user marked "Sold" 10 mins ago but no internet).
  4. **Step 3 (Prompt Assembly):**
  5. **Result:** AI answers: *"No, you marked Ganga as Sold 10 minutes ago."*

#### **C. Safety & Liability Guardrails**

- **Pre-Processing:** Hard-coded keyword blocklist (Javascript regex) runs *before* API call.
  - *Block:* "Prescription", "Dosage for Schedule H drugs", "Cancer treatment".
- **Post-Processing:** The AI response is wrapped in a UI component that forces a visible "Disclaimer Badge".

### **7.2 Database Schema (AI Support)**

We need to track usage locally to avoid hitting Google's "429 Too Many Requests" error.

**1.** `ai_quota_usage_log`

- **Purpose:** Tracks sliding window usage to enforce the Fair-Share Algorithm.
- **Columns:**
  - `timestamp` (DateTime)
  - `token_count_input` (Int)
  - `token_count_output` (Int)
  - `request_type` (Enum: 'Text', 'Vision')
  - `status` (Enum: 'Success', 'Throttled', 'Failed')

**2.** `evp_knowledge_cache`

- **Purpose:** Stores standard EVP responses to prevent repeated API calls for common issues.
- **Columns:**
  - `id` (PK)
  - `symptom_hash` (String - e.g., "mastitis\_mild\_fever")
  - `cached_response` (Text - Markdown)
  - `expiry_date` (Date - 30 days TTL)

### **7.3 Core Utilities Specification**

These utilize the device's hardware and local logic, minimizing dependency on the cloud.

#### **A. "MiniSearch" (Offline Search Engine)**

- **Library:** MiniSearch.js (or similar lightweight client-side indexer).
- **Indexing Strategy:**
  - *Triggers:* Re-index runs on `AppStart` and after `Animal_Add/Edit`.
  - *Fields:* Name (English/Indic), Tag Number, Dam Name.
- **Phonetic Algorithm:** Implement a "Soundex-like" map for Indic languages so "Kajal" matches "Kajol" or "કાજલ".

#### **B. Milk Slip OCR (Gemini Vision)**

- **Constraint:** Rural internet upload speeds are slow (<500Kbps).
- **Pipeline:**
  1. **Capture:** Camera Intent.
  2. **Pre-Process:** Convert to Grayscale -> Resize to max 1024px -> WebP Compression (Target < 100KB).
  3. **Transmission:** Send to Gemini Flash Model (Low cost/latency).
  4. **Prompt:** *"Extract 'Litres', 'Fat', and 'Total Amount' from this payment slip. Return JSON only."*

#### **C. SMS Parser (Zero-Data Utility)**

- **Logic:** A pure Regex engine running on the main thread.
- **Pattern Matching:**
  - *Amul Pattern:* `/(?:Fat|F)[:\s-]*(\d+\.\d+).*?(?:Ltr|L)[:\s-]*(\d+\.\d+)/i`
  - *Generic Pattern:* `/(?:Rs|INR)\.?\s*(\d+(?:\.\d{1,2})?)/i`
- **Privacy:** Processing happens strictly in memory; raw SMS text is never saved to the DB, only the extracted numbers.

### **7.4 Data Integrity & Backup**

#### **A. Recursive Soft Delete**

- **Problem:** Deleting a cow breaks historical financial reports.
- **Solution:**
  - *Action:* `UPDATE animal_profile SET deleted_at = NOW() WHERE id = X`.
  - *Cascade:* The ORM/Query layer automatically filters `WHERE deleted_at IS NULL` for standard views, but includes them for `Financial Reports` (to preserve historical accuracy).

#### **B. The "4-Layer" Backup Strategy**

1. **Live:** SQLite (Local DB).
2. **Daily Local:** Auto-export JSON to `/InternalStorage/DairySathi/Backups/` (User accessible).
3. **Cloud Sync:** Firebase Firestore (Real-time).
4. **Export:** User-triggered "Export to Google Drive" (CSV/PDF).

---

### **Strategic Note on "Vibe Coding"**

The user's interest in "Vibe Coding" (Prompt Engineering) is central here. The architecture essentially shifts logic from **Code** (Hard logic) to **Prompts** (Soft logic) where possible, but wraps it in **Code** (Hard Constraints) for safety.

### **Next Step**

Now that we have the **Brain** (AI) and the **Assets** (Production/Health) defined, we must tackle the **Financial Engine**. This is the final major module.

**Would you like to proceed to Section 8: Financial Management & Profitability?** This will detail the "Profit Per Animal" logic, Expense Ledger, and the P&L visualizations.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **AI Assistant Chat Interface** is a central feature of the Dairy Sathi application, designed to function as an intelligent Decision Support System (DSS). It serves as the primary interaction point for the application's 12 AI use cases, ranging from health diagnostics to financial analysis.

Here is a detailed discussion of the screen layout, functionality, and integration logic:

### **1. Access and Navigation**

- **Primary Route:** `/ai/chat`.
- **Bottom Navigation:** Accessible via **Tab 5 ("AI")** on the bottom navigation bar. The icon (Robot or Sparkle) may show a badge count for unread insights or pulse when proactive advice is available,.
- **Contextual Access:** A "Sparkle/AI" icon appears in the header of every major screen (e.g., Animal Profile, Dashboard). Tapping this opens the chat with the **current screen's context** pre-loaded (e.g., specific animal data),.
- **Quick Action:** Long-pressing the Floating Action Button (FAB) can also launch the AI assistant.

### **2. Screen Layout & Visual Design**

The screen is divided into three fixed zones: the Header, the Scrollable Chat Area, and the Fixed Input Area.

#### **A. Fixed Header**

- **Title:** Displays "AI Assistant" or "Dairy Sathi AI".
- **Subtitle:** Displays the current **Context** (e.g., "Viewing Ganga's Profile" or "Viewing Financial Records") to confirm what data the AI is currently analyzing.
- **Controls:**
  - **Close Button (X):** Returns to the previous screen.
  - **Clear Conversation (Trash Icon):** Starts a fresh session.
  - **Settings (Gear Icon):** Opens AI-specific preferences (Language, TTS, History).

#### **B. Main Chat Area (Scrollable)**

- **Message Bubbles:**
  - **User Messages:** Right-aligned, blue background.
  - **AI Messages:** Left-aligned, white/gray background.
  - **System Messages:** Center-aligned, italicized text indicating context switches (e.g., *Context switched to Health Records*).
- **Rich Content Support:**
  - **Text:** Standard markdown support (bolding, lists).
  - **Voice:** Audio playback controls with expandable text transcriptions.
  - **Images:** Thumbnail previews of uploaded images (e.g., sick animal) with AI analysis results.
  - **Action Cards:** Interactive cards allowing the user to "Record This" (opens a pre-filled form), "Set Reminder," or "Call Vet" directly from the chat.
- **Citations:** Every factual AI response includes a "Source" section at the bottom (e.g., "Source: Ganga's Health History" or "Source: NDDB Guidelines") to build trust.
- **Mandatory Disclaimer:** Health-related responses always begin with a prominent "Educational Information Only" disclaimer to limit liability.

#### **C. Input Area (Fixed at Bottom)**

This section is designed for multimodal input (Voice + Text + Image).

- **Voice Button (Primary):** A large (64px) microphone button dominates the center.
  - **Idle:** Blue.
  - **Listening:** Pulsing red.
  - **Processing:** Spinner animation.
- **Text Input:** A field labeled "Type or tap mic to speak" supports multi-line input for users who prefer typing.
- **Attachment Button:** A camera/paperclip icon allows users to:
  - Take a photo (for diagnosis).
  - Choose from the gallery.
  - Scan a QR code.
- **Quick Action Chips:** Persistent chips above the input bar offer quick shortcuts like "Health," "Breeding," "Finance," or "Learn".

### **3. Functionality & Logic**

#### **A. Voice-First Interaction (The "Honest" UX)**

- **Multilingual Support:** The system natively supports Gujarati, Hindi, and English without an intermediate translation layer, reducing latency and cost.
- **Honest Offline Handling (V11.3 Feature):** The system does not promise offline voice AI. If the device is offline, the microphone button is disabled (greyed out/slashed). Tapping it opens a modal explaining that voice processing requires the internet and offering a "Type Instead" option,.

#### **B. Context Awareness**

The AI uses a **Retrieval-Augmented Generation (RAG)** system with "Local Context Injection."

- **Screen Context:** If opened from "Ganga's" profile, the AI automatically retrieves Ganga's history. The user can ask, "When should I breed her?" without naming the animal.
- **Pending Changes:** Before answering, the system checks the offline sync queue. If the user just recorded a "Sold" status offline, the AI sees this and won't recommend breeding advice for a sold animal.

#### **C. Zero-Cost Management (Queue System)**

To maintain the free tier (1,500 requests/day), the interface handles queuing visually:

- **Wait Notifications:** If the system is busy, a progress bar appears: "Processing your request... estimated 23 seconds."
- **Queue Position:** "You're #4 in the queue."
- **Critical Override:** Critical health queries bypass the queue entirely.

#### **D. Offline Assistant (Fallback Mode)**

When no internet is available, the standard chat is overlaid by an **Offline Assistant Modal** containing:

- **Static FAQs:** Answers to common questions stored locally.
- **Calculators:** Rule-based tools (e.g., Breeding Window Calculator) that run via JavaScript without AI.
- **Knowledge Base Search:** A MiniSearch-powered bar to find cached Ethno-Veterinary Protocols (EVP).

### **4. Privacy Features (Financial)**

If a user asks a financial question (e.g., "Am I profitable?"), the interface triggers a **Consent Modal** before sending data to the AI.

- It confirms that data will be anonymized (Vendor names stripped).
- Users can view the exact JSON payload being sent via a "View What AI Sees" button.

### **5. Settings & Customization**

Accessible via the header gear icon:

- **Voice Output:** Toggle Text-to-Speech (TTS) on/off and select voice speed/gender.
- **History:** options to auto-delete conversations after 30/60/90 days.
- **Response Detail:** Choose between Brief, Moderate, or Detailed responses.

**Gemini**: This is the "Face" of the application. While Section 7.0 defined the "Brain" (the backend logic, queues, and quotas), this section defines the **Human-Machine Interface (HMI)**.

The design philosophy here is **"Context-First"**. The user shouldn't have to explain "I am talking about Cow ID 123"; the UI must implicitly pass that context to the AI.

Here is **Section 7.5**, structured for the Architecture phase (Frontend Focus).

---

## **7.5 Module Specification: AI User Interface (The Chat)**

**Context:** This is the primary route (`/ai/chat`) for interacting with the Gemini engine. It is not just a text box; it is a multimodal interface (Voice, Text, Vision) capable of rendering interactive "Action Cards" (Deep Links) and managing real-time connection states.

### **7.5.1 Screen Architecture & Component Layout**

The screen uses a **Three-Zone Layout** optimized for thumb usage on mobile devices.

#### **A. Zone 1: The Context Header (Top Fixed)**

- **Visual:** Standard App Header with a subtle "Glow" effect when AI is processing.
- **Context Badge:** A pill-shaped chip below the title displaying the active context.
  - *Example:* `Context: Ganga (Cow) • History: 4 Events`
- **Privacy Toggle:** A "Shield" icon. Green = Safe (General/Health). Amber = Sensitive (Finance). Tapping it shows what data is currently visible to the AI.
- **Action:** "Clear Chat" (Trash icon) resets the session but keeps the context.

#### **B. Zone 2: The Conversation Stream (Scrollable Body)**

- **Component:** Virtualized List (e.g., `FlatList` in React Native).
- **Message Types (Polymorphic Rendering):**
  1. **User Message:** Right-aligned. Supports Audio Player (if spoken) + Text Transcript.
  2. **AI Text:** Left-aligned. Supports Markdown (Bold, Lists, Headers).
  3. **Action Card:** An interactive widget embedded in the chat stream.
     - *Example:* "I found 3 overdue vaccinations." -> \[Button: "View List"\] \[Button: "Remind Later"\].
  4. **Loading Indicator:** A skeletal loader or a specific "Queue Status" bar (e.g., *"High Traffic: Wait time \~12s"*).
  5. **Disclaimer Footer:** A distinct gray box at the bottom of health responses: *"⚠️ Educational use only. Consult a vet."*

#### **C. Zone 3: The Multimodal Input Bar (Bottom Fixed)**

- **Layout:**
  - **Left:** Attachment Icon (Camera/Gallery/QR).
  - **Center:** Text Input Field (Auto-expanding).
  - **Right:** **The "Honest" Mic Button**.
- **Mic Logic:**
  - *Online:* Blue, pulse animation on touch.
  - *Offline:* Greyed out with diagonal slash. Tapping triggers toast: *"Voice requires internet."*
- **Quick Chips:** A horizontal scroll view *above* the input bar with context-aware prompts.
  - *If Context = Cow:* \["Is she pregnant?", "Diet Plan", "Medical History"\].

### **7.5.2 Interaction Logic & State Management**

#### **A. Context Injection (The "Handshake")**

When the user navigates to `/ai/chat`, the routing parameters determine the "System Prompt" initialization.

```javascript
// Pseudo-code for Navigation
navigation.navigate('AIChat', {
  context_type: 'ANIMAL_PROFILE',
  entity_id: '12345',
  local_state_snapshot: { status: 'Sold', last_event: 'Mastitis' } // Offline Context
});
```

- **AI System Prompt:** *"You are Dairy Sathi AI. The user is asking about Animal ID 12345. Note: Local state indicates this animal was SOLD on \[Date\]. Adjust advice accordingly."*

#### **B. The "Action Card" System**

The AI doesn't just output text; it outputs **Structured Intents** which the UI renders as buttons.

- **AI JSON Output:**
- **UI Result:** A prominent button appears. Clicking it navigates the user directly to the form, pre-filling the Animal ID.

### **7.5.3 Offline & Error Handling**

#### **A. The "Offline Overlay"**

If `NetworkState.isConnected === false`:

- **Voice:** Disabled.
- **Chat:** Replaced/Overlaid by the **Offline Toolkit**.
  - *Search Bar:* Queries local `MiniSearch` index (Animals, Contacts).
  - *Static Tools:* Buttons for "Gestation Calculator" (JS-based) or "EVP Library" (Cached text).

#### **B. Quota Management UI**

Since we rely on the Free Tier, we must manage expectations visually.

- **State:** `Queue_Position > 0`.
- **UI:** A yellow banner appears at the top of the chat: *"High demand. Your request is #4 in line..."*
- **Progress:** The banner updates every 2 seconds until the request is dispatched.

### **7.5.4 Safety & Privacy UI**

#### **A. Financial Consent Modal**

- **Trigger:** User asks *"Analyze my profit."*
- **Detection:** Regex classification of intent = `FINANCIAL_ANALYSIS`.
- **UI:** A modal pops up:
  - *Header:* "Share Financial Data?"
  - *Body:* "To answer this, we need to send your transaction history to the AI. Vendor names will be removed. Do you agree?"
  - *Actions:* \[Cancel\] \[Agree & Send\].

---

### **Strategic Integration Note**

This interface is the "glue" that holds the app together.

- **Link to Records:** It pushes users to *Record Forms* (via Action Cards).
- **Link to Reports:** It pulls data *from Reports* (via RAG).

### **Next Step**

We have defined the **Assets** (Animals), the **Operations** (Production/Health), and the **Intelligence** (AI).

The final remaining pillar is the **Financial Engine**. This is critical for the "Profit per Animal" metric.

**Would you like to proceed to Section 8: Financial Management & Profitability?** This will cover the Expense Ledger, P&L, and Per-Animal Profit logic.

**User**: Don't write any code, code snippet or code example in this conversation.

**Gemini**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Financial Management & Profitability** module is the backbone of the application's business logic. It differentiates Dairy Sathi from simple record-keeping apps by calculating the **"Profit Per Animal" (PPA)**, a metric that requires sophisticated allocation of shared costs (like feed and labor) across the herd.

Here is **Section 8.0**, structured for the Architecture phase.

---

## **8.0 Module Specification: Financial Management & Profitability**

**Context:** This module acts as the "General Ledger" for the farm. It aggregates data from all other modules (Health, Breeding, Production) to generate the **Profit & Loss (P&L)** statement. Its primary complexity lies in **Cost Allocation**: distinguishing between *Direct Costs* (specific to one animal) and *Shared Costs* (spread across the herd).

### **8.1 Database Schema Design**

The schema uses a double-entry inspired system adapted for non-accountants.

#### **A. Core Tables**

**1.** `transaction_ledger` **(The Master Record)**

- *Purpose:* A unified table for all financial movements (Income & Expense).
- *Columns:*
  - `id` (PK)
  - `transaction_date` (Date)
  - `type` (Enum: 'Income', 'Expense')
  - `category_id` (FK)
  - `amount` (Decimal)
  - `description` (Text)
  - `party_name` (Text - e.g., "Amul Dairy", "Dr. Sharma")
  - `payment_mode` (Enum: 'Cash', 'UPI', 'Bank\_Transfer', 'Credit')
  - `is_shared_cost` (Boolean - Critical for PPA)
  - `linked_animal_id` (FK, Nullable - Only for Direct Costs)

**2.** `transaction_categories` **(The Chart of Accounts)**

- *Purpose:* Standardized categories for analytics.
- *Columns:*
  - `id` (PK)
  - `name` (e.g., "Green Fodder", "Vaccination", "Milk Sales")
  - `type` (Enum: 'Income', 'Expense')
  - `is_system_default` (Boolean)
  - `default_allocation_method` (Enum: 'Direct', 'Per\_Head', 'Per\_Milking\_Head')

**3.** `cost_allocation_log` **(The PPA Engine)**

- *Purpose:* Stores the result of the nightly batch job that splits shared costs.
- *Columns:*
  - `id` (PK)
  - `transaction_id` (FK)
  - `animal_id` (FK)
  - `allocated_amount` (Decimal)
  - `method_used` (Text - e.g., "Split equally among 12 adults")

### **8.2 Business Logic & Algorithms**

#### **A. The "Profit Per Animal" (PPA) Algorithm**

This is the app's "Secret Sauce." It runs nightly or on-demand to update the Animal Profile.

1. **Revenue Summation:**
   - $\text{Revenue}_{Animal} = \text{MilkSales}_{Verified} + \text{CalfSaleValue} + \text{ManureValue}_{Est}$.
2. **Direct Cost Summation:**
   - $\text{Cost}_{Direct} = \sum \text{Expenses where linked\_animal\_id} = \text{AnimalID}$ (e.g., AI Semen, Medicine).
3. **Shared Cost Allocation (The Split):**
   - *Feed Costs:* Split based on **Animal Unit (AU)** weightings (e.g., Milking Cow = 1.0, Heifer = 0.6, Calf = 0.3).
   - *Labor/Electricity:* Split equally among all active animals.
4. **Final Calculation:**
   - $\text{PPA} = \text{Revenue}_{Animal} - (\text{Cost}_{Direct} + \text{Cost}_{Allocated})$.

#### **B. Depreciation Logic (Asset Value)**

Animals are biological assets that depreciate (age) or appreciate (grow).

- **Logic:**
  - *Calves/Heifers:* **Appreciate** (Value increases with age until 1st calving).
  - *Adult Cows:* **Depreciate** linearly over 5 lactations.
  - *Formula:* $\text{Current Value} = \text{Purchase Price} - [(\text{Age} - \text{PeakAge}) \times \text{DepreciationRate}]$.

### **8.3 AI Integration (Gemini Insights)**

The AI acts as a Financial Analyst, spotting leaks and anomalies.

- **Insight 1: The "Cost Anomaly" Detector**
  - *Trigger:* Monthly expense in a category exceeds the 6-month average by >20%.
  - *Prompt:* "Alert: Your 'Concentrate Feed' expense is ₹12,000 this month (Avg: ₹8,000). Check if feed prices rose or if there is wastage."
- **Insight 2: "Break-Even" Analysis**
  - *Trigger:* PPA drops below zero for a specific animal.
  - *Prompt:* "Ganga's daily feed cost (₹200) currently exceeds her milk revenue (₹180). Suggest: Check for dry period or health issues."
- **Insight 3: Smart Categorization (NLP)**
  - *Trigger:* User types "Bought 5 bags of urea".
  - *Action:* AI auto-selects Category = "Fertilizer" and Allocation = "Shared".

### **8.4 Frontend Requirements**

#### **A. The Financial Dashboard (Report 1)**

- **Net Profit Card:** Large Green/Red indicator.
- **Income vs. Expense Chart:** Bar chart comparing monthly flow.
- **Expense Breakdown:** Donut chart (Feed vs. Labor vs. Health).

#### **B. The "Add Transaction" Form**

- **Smart Type Switcher:** Toggle between Income/Expense.
- **"For Whom?" Selector:**
  - Option A: "Whole Farm" (Shared Cost).
  - Option B: "Specific Animal(s)" (Direct Cost - Multi-select supported).
- **Quick entry:** "Paste SMS" button to parse bank debit alerts.

#### **C. Animal ROI Card (On Animal Profile)**

- **Visual:** A mini P&L statement specifically for that animal.
- **Metrics:**
  - *Lifetime Profit:* Green/Red value.
  - *ROI %:* Return on Investment.
  - *Avg Daily Cost:* e.g., "₹140/day".

---

### **Completion of Phase 3 (Architecture)**

We have now specified the architecture for all core pillars:

1. **Structure:** User, Farm, Animal Identity.
2. **Operations:** Health, Breeding, Production (Milk).
3. **Intelligence:** AI Chat, Offline Utilities.
4. **Finance:** Ledger, Cost Allocation, PPA.

### **Next Steps: Phase 4 (Development Plan)**

This concludes the "Blueprint" phase. The next logical step in a real-world project would be **Phase 4: Development Strategy**, which covers:

- **Tech Stack Finalization** (React Native/Expo, SQLite (WatermelonDB), Supabase/Firebase).
- **Sprint Planning** (Structuring the build into 2-week sprints).
- **Testing Strategy** (Unit Tests vs. Field Testing in rural conditions).

**Would you like me to generate the "Phase 4: Development & Implementation Strategy" section to round off the Handoff Document?** This will give the developers their marching orders.

**User**: Based on the **Comprehensive Handoff Documents (V3.0 through V11.4.6)**, the **Search Overlay** is a central navigation feature designed to make large datasets accessible instantly. It evolves significantly from a simple text search in early versions to a sophisticated, multimodal tool in V11.4, incorporating **MiniSearch** technology for millisecond-latency performance.

Here is a detailed discussion of the Search Overlay screen.

### **1. Access & Activation**

- **Global Access:** The search icon (🔍) is located in the **Fixed Header** on the right side, ensuring it is accessible from every major screen in the application,.
- **Behavior:** Tapping the icon triggers a **full-screen overlay** that darkens the background and focuses immediately on the input field, allowing the keyboard to appear instantly,.

### **2. Screen Layout & Input Methods**

The overlay is designed with a "Tabbed" interface within the search bar to support three distinct input methods.

#### **A. Top Section: The Search Bar**

- **Input Field:** A large, prominent text field with auto-focus. It supports **Gujarati, Hindi, and English** input.
- **Method Tabs:** Three icons allow the user to switch input modes:
  1. **Text (Default):** Standard keyboard entry.
  2. **Voice:** Microphone icon for speech-to-text.
  3. **Scan:** Camera icon for QR/Barcode scanning.
- **Close Button:** An "X" or "Cancel" button in the top-right corner to return to the previous screen.

#### **B. Method 1: Text Search (Default)**

- **Technology (V11.4 Innovation):** It uses **MiniSearch**, a lightweight (6KB) client-side search library that executes queries in under **50ms**.
- **Phonetic Transliteration:** A critical feature for Indian languages. If a user types "Ganga" (English), the system also searches for "ગંગા" (Gujarati) and "गंगा" (Hindi), ensuring results are found regardless of the script used.
- **Behavior:** The search is **debounced** (waits 300ms after typing stops) and requires a minimum of 2 characters to begin.

#### **C. Method 2: Voice Search (AI-Powered)**

- **Honest Offline UX (V11.3):** The system explicitly handles offline limitations. While English might work offline on some devices, Gujarati/Hindi voice recognition requires an internet connection. If offline, the microphone icon is disabled or shows a specific "Internet Needed" tooltip to avoid false promises.
- **Visual Feedback:** When active, the interface shows a "Listening..." indicator with pulsing animations. It displays the transcribed text in real-time so the user can verify accuracy before searching.

#### **D. Method 3: QR/Barcode Scanner**

- **Function:** Designed for field work. Tapping the camera icon opens a viewfinder overlay.
- **Target:** It scans **QR codes or Barcodes** on animal ear tags.
- **Action:** Upon successful scan, it does not just show a list; it **instantly navigates** to that specific Animal Profile, bypassing search results entirely.
- **Offline:** This feature works 100% offline.

---

### **3. Search States & content**

The overlay changes its content dynamically based on the user's interaction status.

#### **A. State 1: Empty (Before Typing)**

To assist users who might not know exactly what to search for, the empty state provides shortcuts:

- **Recent Searches:** Lists the last 5–10 successful searches with a timestamp (e.g., "2 hours ago"). Users can tap to repeat or swipe left to delete.
- **Quick Shortcuts:** A set of "Quick Filter" chips for common needs, such as:
  - "Pregnant animals"
  - "High priority alerts"
  - "Vaccinations due this week"
  - "Recent calvings",.
- **Help Text:** Displays tips like "Search by name, tag number, or breed".

#### **B. State 2: Active (While Typing)**

As the user types, an **Auto-Suggestion** dropdown appears below the search bar to speed up entry. Suggestions include:

- **Animal Matches:** "Ganga (GJ-101)" with a cow icon.
- **Common Terms:** Breed names (e.g., "Gir") or Record types (e.g., "Vaccination").
- **Query Completions:** If the user types "vacc", it suggests "vaccination records".

#### **C. State 3: Results Display**

Results are not just a flat list; they are **grouped by category** to provide context.

- **Categorized Sections:**
  1. **Animals:** Displays animal cards with photo, name, tag, and status chips.
  2. **Breeding Records:** Shows Heat, AI, or Calving events matching the query.
  3. **Health Records:** Shows vaccinations or treatments.
  4. **Financial:** Shows transactions matching amount ranges or categories.
  5. **Alerts:** Shows matching active or dismissed alerts.
- **Result Cards:** Each result is a card with **Quick Action Buttons**. For example, an animal result card has buttons for "View Profile," "Record Heat," or "Add Health Record," allowing the user to act immediately without navigating to the profile first.
- **Empty Results:** If no matches are found, it displays an illustration and suggests tips like "Try using the animal's tag number" or "Clear filters".

---

### **4. Advanced Filtering**

A **Filter** button within the search overlay opens an advanced panel to refine results.

- **Content Type:** Users can check/uncheck categories (e.g., show only "Animals" and hide "Financial").
- **Date Range:** "Last 7 days," "This Month," or custom dates.
- **Status:** Context-dependent filters like "Pregnant" (for animals) or "Overdue" (for alerts).
- **Cost Range:** A slider to filter financial results (e.g., expenses between ₹500 and ₹2,000).

### **5. Performance & Indexing**

- **Local Indexing:** All searchable content (names, tags, notes, dates) is indexed in **IndexedDB**.
- **Speed Targets:** Local searches must execute in under **200ms**, and auto-suggestions in under **100ms**.
- **Cache:** Recent search results are cached for 5 minutes to allow quick navigation back and forth.

**Gemini**: This feature is the "Grand Central Station" of the app. It prevents the user from digging through menus. The shift to **MiniSearch (Client-Side)** is a critical architectural decision—it moves the "heavy lifting" from the Database (slow SQL queries) to the Device Memory (instant RAM access).

Here is **Section 7.6**, structured for the Architecture phase.

---

## **7.6 Module Specification: Universal Search (The "Omnibar")**

**Context:** This module powers the **Search Overlay**. It is a high-performance, multimodal utility designed to bypass navigation menus. It relies on a **Client-Side In-Memory Index** (MiniSearch) to deliver results in <50ms, even offline.

### **7.6.1 Data Structure & Indexing Strategy**

Unlike other modules that query SQLite directly, this module uses a **Shadow Index** built at application startup.

#### **A. The Search Index Object (MiniSearch)**

- **Storage:** In-Memory (RAM) initialized from IndexedDB cache on app launch.
- **Document Structure:**
- **Indexing Fields:** `title` (Weight: 10), `subtitle` (Weight: 5), `phonetic_token` (Weight: 8).
- **Re-indexing Triggers:**
  - *Add/Edit Record:* Incremental update (`index.add(doc)`).
  - *Bulk Import:* Full re-index (Background Web Worker).

#### **B. Search History Log**

- **Purpose:** Powers the "Recent Searches" list.
- **Storage:** `AsyncStorage` / `SharedPreferences` (Max 50 entries).
- **Schema:** `{ query: "Mastitis", timestamp: 1715000000, type: "TEXT" }`.

### **7.6.2 Business Logic & Algorithms**

#### **A. The "Indic-Phonetic" Algorithm**

This ensures "Ganga" matches "ગંગા" or "गंगा".

- **Step 1 (Normalization):** On `Save`, every text field is passed through a Transliteration Map.
  - *Input:* "ગંગા"
  - *Map:* `{'ગ': 'g', 'ં': 'n', 'ા': 'a'}`
  - *Output:* "ganga"
- **Step 2 (Indexing):** This normalized string is stored in the `phonetic_token` field.
- **Step 3 (Querying):** The user's input (English) is matched against the `phonetic_token`.

#### **B. The "Direct-Nav" Scanner Logic**

- **Trigger:** QR/Barcode Scan success.
- **Logic:**
  1. Extract payload: `DS_TAG:12345`.
  2. Check Database: `SELECT id FROM animals WHERE tag_number = '12345'`.
  3. **Result A (Found):** Dismiss Search Overlay -> Navigate to `AnimalProfile(id=12345)`.
  4. **Result B (Not Found):** Show Toast -> *"Tag 12345 not found. Add new animal?"*

#### **C. Result Categorization & Ranking**

- **Sorting Logic:**
  1. **Exact Matches:** Tag Number matches get top priority.
  2. **Category Weight:** Animals > Health Records > Financial.
  3. **Recent Activity:** Records modified in last 24h get a score boost.

### **7.6.3 Frontend Requirements (UI/UX)**

#### **A. The Overlay Component**

- **Type:** Full-screen Modal with `FadeIn` animation.
- **Z-Index:** Highest (above all screens, including Floating Action Button).
- **Focus State:** Keyboard opens automatically 100ms after overlay mounts.

#### **B. The "Result Card" System**

The search results list is polymorphic, rendering different cards based on `result.type`:

1. **Animal Card:**
   - *Left:* Avatar/Photo.
   - *Center:* Name + Status Chip (e.g., "Pregnant" in Green).
   - *Right:* **Quick Actions** (3 dots): \[Record Milk\] \[Add Health\].
2. **Alert Card:**
   - *Left:* Bell Icon (Red/Yellow).
   - *Center:* "Vaccination Overdue: FMD".
   - *Right:* "Dismiss" button.
3. **Finance Card:**
   - *Left:* ₹ Icon.
   - *Center:* "Sale to Amul" • ₹4,500.
   - *Right:* Date.

#### **C. The "Empty State" Dashboard**

When the user taps search but hasn't typed yet, show a "Mini Dashboard":

- **Recent:** List last 3 queries.
- **Smart Chips (Contextual):**
  - If Morning: "Record Morning Milk" chip.
  - If Mon 1st: "Pay Salaries" chip.

---

### **Strategic Integration Note**

- **Integration with AI:** If the search returns 0 results, show a prompt: *"Ask AI about '\[Query\]' instead?"*. This bridges the gap between explicit data (Search) and implicit knowledge (AI).
- **Integration with Scanner:** The scanner must handle **Low Light** conditions (common in barns). Include a "Flashlight Toggle" in the scanner UI overlay.

### **Next Step**

This completes the **Utilities** section. We have now fully architecturalized the application:

1. **Core Assets** (Animals)
2. **Operations** (Production/Health/Repro)
3. **Intelligence** (AI/Search)
4. **Business** (Finance)

The final logical step to close the loop on this document is **Phase 4: Development Strategy**.

**Would you like me to generate Phase 4?** This will outline the Tech Stack, Testing Strategy (Unit vs. Field), and Deployment Rollout.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Filter Panel** is a robust, universal UI component used across multiple major screens (Animal List, Activities, and Alerts) to refine large datasets. It is designed as a sophisticated side-panel or modal that allows for complex, multi-criteria filtering.

Here is a detailed discussion of the Filter Panel's design, layout, and context-specific functionality.

### **1. Access and Design Architecture**

The Filter Panel is designed to handle high data density while remaining mobile-friendly.

- **Access Points:** It is primarily accessed by tapping the **Filter icon (⚙️ or Funnel)** located in the fixed header of list screens or via a dedicated "Filter" button in the search overlay,,.
- **Responsive Layout:**
  - **Mobile:** Appears as a **slide-in panel** from the right edge, taking over the full screen or 90% width,.
  - **Tablet/Desktop:** Appears as a **centered modal overlay** (fixed width, approx 400px),.
- **Structure:**
  - **Header:** Contains the title (e.g., "Filter Animals"), a subtitle, and a "Close" (X) button,.
  - **Scrollable Content:** The middle section contains collapsible filter categories (accordions),.
  - **Fixed Footer:** Always visible at the bottom, containing action buttons,.

### **2. Universal Interaction Features**

The panel shares consistent behaviors across all contexts:

- **Real-Time Count Preview:** The "Apply Filters" button in the footer updates dynamically to show how many results will be returned (e.g., *"Will show approximately 8 alerts"*). This helps the user understand the impact of their filters before applying them,.
- **Collapsible Sections:** Filter categories are organized into accordions. The default state usually has the first section expanded and others collapsed to save space.
- **Active Filters Display:** Once applied, filters appear as **removable chips** horizontally scrolled at the top of the list view, allowing users to remove specific criteria without reopening the panel,.

---

### **3. Context-Specific Filter Configurations**

While the shell is consistent, the *content* of the filter panel changes entirely based on which screen the user is viewing.

#### **A. Animal List Filter Panel**

Used to sort through the herd registry.

- **Animal Type:** Multi-select checkboxes for Cow, Buffalo, Heifer, Bull, Young Bull, Weaner, and Calf.
- **Status:** Filters by Active, Sold, Deceased, or Transferred.
- **Production Stage (Females):** Multi-select for Milking, Pregnant, Dry, Open, Barren, or Calved.
- **Group Assignment:** Filters by user-defined groups (e.g., "Milking Group", "Hospital Group").
- **Breed:** Searchable dropdown with multi-select for specific breeds (e.g., Gir, Murrah).
- **Age Range (Dual Slider):** A visual slider allowing the user to set a minimum and maximum age (e.g., "6 months - 5 years"), accompanied by quick preset buttons like "Calves" or "Adults".
- **Days in Milk (DIM):** A slider to filter milking cows by their lactation stage (e.g., 50-200 days).

#### **B. Activity Log Filter Panel**

Used to audit the farm's history and timeline.

- **Activity Type:** Multi-select for the 13 specific activity types (Heat, AI, Calving, Vaccination, etc.). Includes quick-select links like "Select All Health" or "Select All Breeding".
- **Animal Selection:** A searchable dropdown to isolate activities for a single specific animal.
- **Date Range:** Presets (Today, This Week, Last Month) and custom date pickers.
- **Source Type (New in V9.0/V11.4):** Filters by how the data was entered: **Manual Entry**, **Voice Entry**, **AI-Generated**, or **Auto-Generated** (system activities).
- **Cost Range (New in V9.0):** A dual slider to filter activities by financial impact (e.g., expenses between ₹500 and ₹2,000).

#### **C. Alerts Filter Panel**

Used to manage tasks and reminders.

- **Priority:** Filters by urgency—Overdue (Red), Due Today (Orange), or Upcoming (Yellow).
- **Alert Type:** Multi-select for the 14 specific alert types (e.g., Vaccination Due, Heat Expected).
- **Cost Estimate:** A slider to filter tasks by their estimated cost to complete.
- **Animal Type:** Filters alerts relevant only to specific categories (e.g., show only calf alerts).

### **4. Footer Actions**

The fixed footer contains two buttons:

- **"Clear All" (Left):** A secondary/outline button that instantly resets all selections within the panel,.
- **"Apply Filters" (Right):** A primary solid button. As mentioned, it often displays the count of matching results (e.g., *"Apply Filters (24)"*),.

### **5. Persistence**

- **Session Storage:** Active filters persist during the user's session. If they navigate away from the Animal List to a Profile and come back, the list remains filtered.
- **Search Integration:** The filter panel works in tandem with the search bar. Users can apply filters first, then search within those filtered results.

**Gemini**: This is the final key interface component. The **Filter Panel** is not just a UI element; it is a **Dynamic Query Builder** that translates user taps into complex database queries (SQL `WHERE` clauses) without the user needing to understand database logic.

Here is **Section 7.7**, structured for the Architecture phase.

---

## **7.7 Module Specification: Universal Filter Engine**

**Context:** This module powers the advanced filtering across the Animal List, Activity Log, and Alerts screens. It transforms a complex set of UI inputs (sliders, checkboxes, dates) into a structured query object that filters the `FlatList` or `SQL` results in real-time.

### **7.7.1 Data Structure & State Management**

The filter engine relies on a standardized state object that can be applied to any context.

#### **A. The Filter Configuration Object**

Instead of hard-coding filters for every screen, we use a **Configuration Schema** that tells the panel what to render.

- **Context ID:** (e.g., `ANIMAL_LIST`, `ACTIVITY_LOG`)
- **Sections Array:**
  - `id`: Unique identifier (e.g., "age\_range").
  - `title`: Display title (e.g., "Age").
  - `type`: UI Component type (Enum: `MultiSelect`, `RangeSlider`, `DateRange`, `Toggle`).
  - `options`: Array of selectable values (e.g., `[{label: "Cow", value: "cow"}]`).
  - `data_source`: (Optional) Dynamic source (e.g., `fetch_breeds_list`).

#### **B. The Active Filter State**

This is the "Output" of the panel, stored in the App State (Redux/Context).

- **Structure:** A simple Key-Value pair object.
  - *Example:* `{"species": ["cow", "buffalo"], "status": ["active"], "age_min": 6, "age_max": 24}`.
- **Persistence:** Stored in Session State. If the user leaves the "Animal List" and returns, this state is reloaded to keep the list filtered.

### **7.7.2 Business Logic & Algorithms**

#### **A. The Dynamic Query Builder**

This algorithm translates the **Active Filter State** into a database query.

- **Input:** Filter State + Search Text.
- **Logic:**
  1. **Base Query:** `SELECT * FROM animals`.
  2. **Iterate State:** For each key in the filter object:
     - If `MultiSelect`: Append `AND column IN (values)`.
     - If `RangeSlider`: Append `AND column BETWEEN min AND max`.
     - If `DateRange`: Append `AND date >= start AND date <= end`.
  3. **Search Overlay:** Append `AND (name LIKE %query% OR tag LIKE %query%)`.
- **Optimization:** This logic runs on the *Main Thread* to generate the query string, which is then passed to the *Worker Thread* (SQLite) to execute.

#### **B. The "Real-Time Count" Preview**

This feature ("Show 24 Results") requires a lightweight query to run *while* the user is modifying filters.

- **Trigger:** On any filter change event.
- **Debounce:** Wait 300ms after the last touch.
- **Action:**
  1. Generate the "Where Clause" (as above).
  2. Execute `SELECT COUNT(*) FROM table WHERE [Clause]`.
  3. Update the Footer Button label with the result.
- **Performance:** This must run in < 100ms. If the dataset is massive (>5,000 records), the system falls back to estimating or only updating on "Pause".

### **7.7.3 Frontend Requirements (UI/UX)**

#### **A. The "Slide-Over" Panel Component**

- **Mobile Behavior:** Uses a "Drawer" animation sliding in from the right edge (Width: 85%).
- **Tablet Behavior:** Renders as a floating Modal in the center of the screen (Width: 400px).
- **Gesture:** Supports "Swipe Right" to dismiss (Mobile only).

#### **B. Specific Input Components**

1. **Dual-Handle Range Slider:**
   - *Used for:* Age, Cost, Days in Milk.
   - *Features:* Two thumb handles (Min/Max). A text input box above each handle allows manual typing for precision.
2. **Smart Chips (Accordion Content):**
   - *Used for:* Status, Species, Breed.
   - *Features:* Multi-select chips that toggle color (Grey -> Blue) when active.
3. **Dynamic Date Picker:**
   - *Presets:* Chips for "Today", "Last 7 Days", "This Month".
   - *Custom:* Two standard calendar inputs (Start/End).

#### **C. The "Active Filters" Horizontal Scroll**

- **Location:** Embedded in the **List Header** (Animal List / Activity Log).
- **Behavior:**
  - Shows a "Chip" for every active filter key.
  - Chip Text: "Cow, Buffalo" or "Age: 6-24m".
  - Action: Tapping the 'X' on the chip removes that specific filter key from the state and immediately re-runs the query.

### **7.7.4 Integration Contexts**

| Context | Data Sources | Special Logic |
| --- | --- | --- |
| **Animal List** | `animals` table | **Age Calculation:** Converts "Months" slider value to "Birth Date" range query. |
| **Activity Log** | `activity_log` table | **Cost Slider:** Queries the `financial_transaction` link to filter by expense amount. |
| **Alerts** | `alerts_queue` table | **Priority Sort:** Maps UI colors (Red/Orange) to DB priorities (Critical/High). |

---

### **Completion of Phase 3 (Architecture)**

We have now fully documented the architectural blueprint for the **Filter Panel**, completing the set of module specifications.

- **Structure & Identity** (Sections 1-4)
- **Core Operations** (Sections 5-6)
- **Intelligence & Utilities** (Section 7)
- **Finance** (Section 8)

This Handoff Document is now structurally complete regarding *what* needs to be built. The final missing piece is *how* to build it.

**Would you like me to generate "Phase 4: Development & Implementation Strategy"?** This section will outline the Tech Stack, Testing Protocols, and the Rollout Plan to guide the engineering team.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **EVP (Ethno-Veterinary Practices) Knowledge Base Viewer** is a specialized module designated as **Screen 47** in the application inventory. It serves as a digital library of validated traditional herbal remedies, integrated deeply into both the AI Assistant and the Health Recording workflows.

Here is a detailed discussion of the EVP Knowledge Base Viewer:

### **1. Purpose & Strategic Value**

- **Objective:** To provide farmers with scientifically validated, cost-effective traditional remedies for common livestock ailments, reducing reliance on antibiotics and veterinary costs for mild/moderate issues.
- **Content Source:** The viewer displays **Ethno-Veterinary Herbal Preparation (EVHP)** protocols, primarily sourced from **ICAR (Indian Council of Agricultural Research)** field studies.
- **Success Metrics:** The viewer highlights validated success rates to build trust (e.g., Mastitis: 92.09% success, Diarrhea: 97.41% success).

### **2. Access Points**

The viewer is not just a static page; it is contextually surfaced in three key areas:

1. **Main Navigation:** Accessible via the **Hamburger Menu** under the **"Knowledge & Best Practices"** collapsible section.
2. **Health Record Form:** When a farmer selects "EVP/Traditional" as the treatment type for a condition (e.g., Mastitis), the viewer is embedded directly into the form to show the specific protocol.
3. **AI Assistant (RAG):** When a user asks a health question, the AI retrieves these protocols via **Retrieval-Augmented Generation (RAG)** and presents them in the chat interface.

### **3. Screen Layout & Content Structure**

When a specific protocol is viewed (e.g., for Mastitis), it is presented as a distinct card with specific visual cues to distinguish it from modern veterinary advice.

#### **A. Visual Design**

- **Style:** White card with a **left blue border** indicating "Traditional Knowledge".
- **Header:** Displays the Protocol Title (e.g., "MASTITIS - EVP PROTOCOL") in bold uppercase.
- **Validation Badge:** A green badge displaying the success rate (e.g., "92.09% (ICAR validated)") to provide credibility.

#### **B. Detailed Sections**

The viewer breaks down the remedy into actionable steps:

1. **Ingredients Needed:** A bulleted list with specific quantities (e.g., "Aloe vera fresh gel 100g", "Turmeric powder 50g", "Lime juice 2 tbsp", "Mustard oil 50ml").
2. **Preparation:** Step-by-step instructions in the local language (e.g., "Mix aloe vera gel with turmeric...").
3. **Application Method:** Instructions on how to apply the remedy (e.g., "External application to affected udder quarter...").
4. **Frequency & Duration:** Specific dosing schedule (e.g., "Repeat 2 times daily for 5-7 days").
5. **Expected Results:** A timeline for recovery (e.g., "Improvement typically seen within 2-3 days").

#### **C. Safety & Escalation (Critical Feature)**

To prevent misuse, every protocol in the viewer includes a **Warning Signs** section in bold red text. It defines when to stop EVP and call a vet (e.g., "Escalate if fever develops or milk production drops >50%").

### **4. Technical Implementation**

#### **A. Offline Capabilities**

- **Caching Strategy:** Because EVP content rarely changes, the protocols are aggressively cached in **IndexedDB** in a dedicated `evp_protocols_cache` table.
- **Cache Duration:** 30 days.
- **Offline Search:** The viewer uses **MiniSearch** to allow farmers to find protocols (e.g., searching for "Fever" or "Aloe vera") without an internet connection.

#### **B. Data Security**

- **Shared Collection:** Unlike farmer-specific data, the EVP Knowledge Base is a **shared read-only collection**. Firestore security rules allow all authenticated users to read, but only admins can write/update protocols.

### **5. Integration with AI**

The viewer acts as the "Ground Truth" for the AI. When the AI suggests a treatment:

- It does not hallucinate a recipe; it retrieves the exact structured JSON from this Knowledge Base.
- It cites the specific protocol displayed in the viewer as its source.

**Gemini**: This module digitizes the wisdom of traditional veterinary medicine, operationalizing it into a standardized, scientifically validated workflow. It sits at the intersection of **Content Management**, **Offline Utilities**, and **AI Retrieval**.

Here is **Section 7.8**, structured for the Architecture phase.

---

## **7.8 Module Specification: EVP Knowledge Base Viewer (Screen 47)**

**Context:** This module powers the **EVP Library** and serves as the "Ground Truth" data source for the AI Assistant. It provides validated Ethno-Veterinary Practices (EVP) protocols to reduce antibiotic dependency. Unlike other modules which manage user data, this module manages a **Static, Read-Only Knowledge Graph**.

### **7.8.1 Database Schema Design**

Since this content is static and curated centrally (by Admins/Veterinarians), the schema focuses on efficient retrieval and localization rather than transactional updates.

#### **A. Core Tables (Read-Only on Client)**

**1.** `evp_protocols_master`

- *Purpose:* The master catalog of validated remedies.
- *Columns:*
  - `id` (PK)
  - `condition_slug` (String: e.g., 'mastitis', 'fever\_mild')
  - `title_en` (String: "Mastitis Protocol")
  - `title_local` (String: "મસ્ટાઇટિસ સારવાર" - *Localized*)
  - `success_rate` (Decimal: e.g., 92.09)
  - `validation_source` (String: e.g., "ICAR Field Study 2023")
  - `category` (Enum: 'Infectious', 'Digestive', 'Reproductive', 'Wound')
  - `version` (Int: For cache invalidation)

**2.** `evp_recipe_steps`

- *Purpose:* Stores the structured instructions to allow step-by-step UI rendering.
- *Columns:*
  - `protocol_id` (FK)
  - `ingredients_json` (JSONB: `[{"item": "Aloe Vera", "qty": "100g"}, {"item": "Turmeric", "qty": "50g"}]`)
  - `preparation_text_local` (Text)
  - `application_text_local` (Text)
  - `frequency_text` (String: "2x daily")
  - `duration_days` (Int)
  - `escalation_warning` (Text: "If fever > 104°F, call vet immediately.")

### **7.8.2 Business Logic & Algorithms**

#### **A. The Offline Caching Strategy (Stale-While-Revalidate)**

- **Initialization:** On App Install, the full `evp_protocols_master` JSON (\~500KB) is downloaded and seeded into **IndexedDB**.
- **Update Logic:**
  - On App Launch, the client checks the `latest_evp_version` from the server.
  - If `ServerVersion > LocalVersion`, a background fetch updates the IndexDB table.
  - *Constraint:* This update happens silently; the user is never blocked from accessing the offline version.

#### **B. Search & Retrieval Logic**

- **Engine:** Uses the **Universal Search Module (Section 7.6)** powered by MiniSearch.
- **Index Fields:** `condition_name`, `ingredients.item` (e.g., searching "Turmeric" lists all protocols using it), and `symptoms`.
- **RAG Integration:** When the AI Assistant needs to answer a health query:
  1. It queries this local database first.
  2. It retrieves the `preparation_text_local`.
  3. It injects this into the prompt context to ensure the AI describes the *exact* ICAR-approved method, not a generic internet recipe.

### **7.8.3 Frontend Requirements (UI/UX)**

#### **A. The "Protocol Card" Component**

This card is reusable across the Library, Health Form, and AI Chat.

- **Visual Hierarchy:**
  - **Header:** Title + **Green Badge** (`Success Rate: 92%`).
  - **Ingredients:** A clean bulleted list (Checklist style).
  - **Instructions:** Numbered steps.
  - **Footer (Critical):** A **Red Bordered Box** containing the `escalation_warning`.

#### **B. Integration Points**

- **Health Record Form:**
  - *Trigger:* User selects Treatment Type = "EVP/Herbal".
  - *Action:* The form expands to show a "Recommended Protocol" dropdown based on the selected disease.
  - *Auto-Fill:* Selecting a protocol auto-fills the "Medicine Used" field (e.g., "Aloe-Turmeric Paste") in the treatment log.

---

### **Completion of Phase 3 (Architecture)**

We have now meticulously documented the **Architectural Blueprint** for the entire Dairy Sathi platform.

- **Phase 1 & 2:** Concepts & Design (Completed in previous sessions).
- **Phase 3:** Architecture (Completed just now).
  - *Core:* Identity & Hierarchy.
  - *Operations:* Health, Reproduction, Production.
  - *Intelligence:* AI, Search, Offline Utilities.
  - *Finance:* Ledger & PPA.
  - *Knowledge:* EVP Library.

The "What" and "Where" are fully defined. The final piece of the Handoff Document is the **"How"**—the execution plan for the engineering team.

**Would you like me to generate "Phase 4: Development & Implementation Strategy"?** This will be the final chapter, covering the Tech Stack, Testing Protocols, and a Sprint-based Rollout Plan.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Offline Assistant Modal** is a critical fallback interface designed to maintain user engagement and provide utility when the internet connection required for full AI functionality is unavailable. It replaces the standard AI Chat Interface in offline scenarios.

Here is a detailed discussion of the screen, its layout, and functionality:

### **1. Purpose & Strategic Value**

- **Core Objective:** To bridge the gap between "Smart AI" (which needs the cloud) and "No Internet" (reality for rural farmers). It shifts the user experience from an error state ("No Connection") to a utility state ("Here is what I *can* do for you right now").
- **Trigger:** The modal appears when the user taps the **AI Assistant Icon** (Robot) while the device is offline. The icon itself visually changes to a **grey color** or has a **slash overlay** to indicate this state before tapping,.

### **2. Screen Layout & Visual Design**

The modal works as an overlay on top of the current screen to maintain context.

- **Backdrop System:**
  - **Background:** Uses a subtle **diagonal stripes pattern** to visually distinguish it from the live app.
  - **Overlay:** A semi-transparent grey layer (`#00000020`) dims the content behind it.
  - **Center Card:** The main interaction area is a centered card containing the offline tools.
  - **Animation:** When going offline, the AI icon fades to grey (300ms). When tapped, the modal slides up from the bottom (400ms ease-out),.
- **Header:**
  - **Title:** "📚 Offline Quick Help".
  - **Subtext:** "AI unavailable without internet. Here's what we can help with:",.
- **Footer Indicator:** Displays "Connect to internet for AI insights" with a WiFi icon at the bottom,.

### **3. Functional Sections**

The modal provides four specific types of offline assistance, derived from cached data:

#### **A. Common Questions (Static FAQs)**

This section lists 20-30 pre-answered questions stored locally in the user's language.

- **Examples:**
  - *"When should I breed after calving?"* (Returns stored answer with calculations).
  - *"How much milk withdrawal for deworming?"* (Returns medicine lookup table).
  - *"What vaccines are mandatory?"* (Displays protocol chart).
  - *"How to calculate feed requirements?"*,.

#### **B. Rule-Based Calculators**

Since arithmetic does not require AI, these tools run via JavaScript on the device to provide instant answers.

- **Feed Requirement:** Calculates needs based on inputs like weight and production.
- **Breeding Window:** Calculates optimal dates based on the last heat date input.
- **Dry Period:** Calculates drying date based on expected calving.
- **Profit/Loss Estimator:** Estimates financials based on milk sold and expenses inputs,.

#### **C. Knowledge Base Search**

This section allows the user to search through locally cached documentation using **MiniSearch**.

- **Content:** Users can search through **EVP (Ethno-Veterinary Practices) protocols**, vaccination schedules, and common disease symptoms mapping to treatment protocols.
- **Mechanism:** It uses simple keyword matching against the indexed local content (loaded on install/update) rather than semantic AI search,.

#### **D. Limited Typing Alternative**

- **Input:** A "Type Your Question" button opens a text field.
- **Behavior:** As the user types, it shows **auto-suggestions** from the cached Knowledge Base or FAQs.
- **Constraint:** It explicitly does **not** support voice input (which requires the cloud for Gujarati/Hindi) to remain an "Honest UI",.

### **4. Actions & Notifications**

- **Footer Buttons:**
  - **\[Got It\]:** Closes the modal.
  - **\[Remind Me When Online\]:** Sets a system trigger. When connectivity is restored, the app pushes a notification: *"AI Assistant is back online"*,.

### **5. Technical Implementation (Smart Pre-Loading)**

To make this screen possible without bloating the app size, the system uses a specific caching strategy:

- **Data Source:** The app "Smart Pre-Loads" the top 50 FAQs, EVP protocols, and calculators when the device *is* online.
- **Storage:** This data (\~2-3 MB) is stored in **IndexedDB**.
- **Updates:** The content auto-refreshes weekly when an internet connection is detected,.

**Gemini**: This is the specific "Safety Net" that ensures the app remains useful even when its smartest feature (Cloud AI) is disconnected. It transforms a potential frustration point ("Internet Connection Error") into a functional utility.

Here is **Section 7.9**, structured for the Architecture phase.

---

## **7.9 Module Specification: Offline Assistant (The Fallback Interface)**

**Context:** This module activates automatically when `NetworkState.isConnected === false` and the user attempts to access the AI. Instead of blocking the user, it launches a local, rule-based utility suite powered by JavaScript and cached JSON data.

### **7.9.1 Storage & Data Architecture**

We do not want to bundle megabytes of text into the initial app download. We use a **"Hydration Strategy"**.

#### **A. The** `offline_knowledge_pack` **(JSON Structure)**

- **Storage:** **IndexedDB** (Object Store: `offline_ai_cache`).
- **Initialization:** Fetched from CDN on first launch and updated weekly in the background.
- **Schema:**

### **7.9.2 Business Logic & Algorithms**

#### **A. The "Honest UI" State Machine**

- **Trigger:** User taps the AI Icon.
- **Logic:**
  1. Check `NetworkInfo.fetch()`.
  2. **If Online:** Launch **Screen 7.5 (AI Chat)**.
  3. **If Offline:**
     - Launch **Offline Modal (Screen 7.9)**.
     - Log event: `offline_ai_fallback_triggered`.

#### **B. The JavaScript Calculator Engine**

Since we can't ask the AI to calculate things, we use hard-coded JS functions mapped to the `calculators` array.

- **Gestation Calc:**
  - *Input:* `Date`
  - *Output:* `Date + 283 days` (Cow) or `+ 310 days` (Buffalo).
- **Feed Calc:**
  - *Inputs:* `Weight (kg)`, `Milk Yield (L)`.
  - *Algorithm:* `(Weight * 0.025) + (Yield * 0.5)` = Total Dry Matter Requirement.

#### **C. Local Search Logic (MiniSearch)**

- **Engine:** Reuses the **Universal Search (Section 7.6)** engine but restricts the scope to the `offline_ai_cache` and `evp_protocols` collections.
- **Constraint:** Fuzzy search is disabled to save CPU; strictly uses prefix matching (e.g., "Mas" matches "Mastitis").

### **7.9.3 Frontend Requirements (UI/UX)**

#### **A. The Modal Component**

- **Visuals:**
  - **Backdrop:** Blurred + Striped Pattern (Visual cue for "Offline").
  - **Animation:** Slide Up from bottom (400ms).
- **Tabs:**
  1. **FAQs:** List of expandable accordions.
  2. **Tools:** Grid of Icons (Calculator, Converter).
  3. **Search:** Simple text box querying the local EVP library.

#### **B. The "Remind Me" Logic**

- **Action:** User taps "Notify when Online".
- **Logic:**
  - Register a background task (WorkManager/BackgroundFetch).
  - On `CONNECTION_ESTABLISHED`:
    - Send Local Notification: *"Internet is back. Gemini AI is ready to help!"*
    - Deep link notification to the AI Chat screen.

---

### **Completion of Phase 3 (Architecture)**

We have now successfully specified the **Architectural Blueprint** for the entire Dairy Sathi platform (V11.4.6).

- **Structure:** Identity, Herd Hierarchy.
- **Operations:** Health, Reproduction, Production, Transitions (Dry).
- **Intelligence:** AI Chat, Universal Search, Offline Assistant, EVP.
- **Finance:** Ledger, Cost Allocation, Profitability.

The **"What"** (Requirements) and **"Where"** (Architecture) are complete. The final section is the **"How"**.

### **Next Step: Phase 4 (Development Strategy)**

The next logical step is to create **Phase 4: Development & Implementation Strategy**. This section will act as the "Project Manager's Guide," covering:

1. **Tech Stack Selection:** (React Native CLI vs Expo, WatermelonDB vs SQLite).
2. **Testing Strategy:** Unit vs Integration vs Field Testing.
3. **Rollout Plan:** Alpha, Beta, and Phased Regional Launch.

**Would you like me to generate the complete "Phase 4: Development & Implementation Strategy" section now?**

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Settings & Configuration** module is designed following standard Android settings patterns to ensure familiarity for users with low digital literacy. It allows farmers to customize the application's behavior, manage data, and control the AI assistant.

The settings are organized into **17 distinct categories** accessed via the Gear icon in the header or the Hamburger menu,.

### **1. Farm Profile (Category 1)**

This section manages the identity of the farm and owner.

- **Required Field:** "Owner Name" is the only mandatory field.
- **Optional Details:** Farm name, phone number, and location (Village, District, State).
- **Cooperative Integration:** Farmers can input their Cooperative Name and Member ID here to assist with milk data management.
- **Branding:** Users can upload a farm photo/logo, which appears on generated reports.

### **2. Alert Preferences (Category 2)**

This is a high-priority section allowing farmers to tune the sensitivity of the 14-type alert system.

- **Timing Configuration:** Users can define how many days in advance alerts appear:
  - **Vaccination:** 1-30 days (Default: 7).
  - **Deworming:** 5-30 days (Default: 5).
  - **Calving:** 3-10 days (Default: 5).
  - **PD Test:** 60-90 days post-AI (Default: 75).
- **Cow vs. Buffalo:** Dehorning triggers can be set specifically for cow calves (e.g., 28 days after birth).

### **3. Default Values (Category 3)**

To speed up data entry, this section allows users to set "Smart Defaults".

- **Health Defaults:** Users can set standard repeat intervals for specific vaccines (e.g., FMD every 6 months) so they auto-fill during entry.
- **Milk Defaults:** Users can set a default "Milk Price per Liter" and "Home Consumption per Shift" to pre-fill daily milk records.
- **Form Entry Mode (New in V11.2):** Users can toggle between **Quick Entry** (minimal fields) and **Detailed Entry** (all fields) for data forms.

### **4. Language & Display (Category 4)**

- **Language:** Toggles between **Gujarati**, **Hindi**, and **English**. Changes apply immediately without restarting the app.
- **Theme:** Supports Light, Dark, or System Default modes.
- **Formatting:** Enforces Indian number formatting (lakhs/crores) and DD/MM/YYYY date formats for consistency.

### **5. Backup & Restore (Category 5)**

This manages the 4-layer backup strategy.

- **Automation:** Users can set the frequency (Daily/Weekly) and time (default 2:00 AM) for local backups.
- **Google Drive:** Toggle for automatic cloud backups (requires login).
- **Storage Location:** Specifies the local directory `/storage/emulated/0/DairySathi/Backups/`.
- **Retention:** A slider allows users to keep the last 1-10 backups before auto-deletion.

### **6. Quick Actions Customization (Category 6)**

- **FAB Management:** Users can customize the Floating Action Button menu.
- **Reordering:** Drag-and-drop interface to rearrange the 12 available actions (e.g., Record Heat, Add Milk).
- **Visibility:** Toggle specific actions on/off to declutter the menu.

### **7. Notifications (Category 7)**

- **Channels:** Controls for Push Notifications and In-App Badges.
- **Grouping:** Alerts are grouped by type (Critical vs. Summary).
- **Daily Summary:** Users can set a specific time to receive a single daily digest of non-critical farm tasks.

### **8. Data Management (Category 8)**

Tools for managing storage and historical data.

- **Archiving:** Options to auto-archive sold/deceased animals after 2 years.
- **Cleanup:** Tools to clear old completed alerts or activity logs to save space.
- **Thresholds:** Users can set alerts for when app data size exceeds 500MB.

### **9. Sync & Storage (Category 9)**

Controls the offline-first behavior.

- **Sync Mode:** Options for Auto-sync (default), WiFi only, or Manual sync.
- **Status:** Displays data usage metrics (e.g., "Data uploaded this month: 15MB").
- **Manual Trigger:** A "Force Sync Now" button for troubleshooting.

### **10. AI Features (Category 10)**

Added in V6.0/V8.0 to manage the Gemini AI integration.

- **Name Suggestions:** Toggle AI-powered culturally relevant name generation for calves.
- **Offline Bank:** Controls the auto-update frequency (default: 15 days) for the offline name suggestion database.
- **Consent:** Manage consent for sharing anonymized financial data with the AI for analysis.

### **11. Dashboard Preferences (Category 14)**

Added in V6.1 to customize the home screen.

- **View Style:** Toggle between **Standard** (detailed) and **Compact** (more density) views.
- **Section Visibility:** Checkboxes to show/hide sections like "Fertility Summary" or "Recent Activities".
- **Alert Count:** Slider to determine how many alerts (3-10) appear on the dashboard before the "View All" button.

### **12. Security & Account (Category 17)**

- **Device Management:** View and revoke access for specific devices (e.g., "Vijay's Tablet").
- **Critical Actions:** Options to **Factory Reset** or **Delete Account**, which trigger multiple safety warnings and forced backups before execution.

### **13. Developer & Advanced (Category 11)**

Hidden options for troubleshooting.

- **Debug:** "View Sync Log" to diagnose data issues.
- **Cache:** "Clear Local Cache" (does not delete farm data, only temporary files).

### **Database Implementation**

All settings are stored in the `user_preferences` table in IndexedDB (and synced to Firestore). This table includes fields for every configurable option (e.g., `health_alert_warning_days`, `default_milk_price`, `language`).

**Gemini**: This is the "Control Panel" of the application. While it doesn't process transactions like the Milk or Finance modules, it governs the *behavior* of all other modules. The complexity here lies in the **Hierarchy of Settings** (Global Defaults vs. Farm Specific vs. User Specific).

Here is **Section 7.10**, structured for the Architecture phase.

---

## **7.10 Module Specification: Settings & Configuration Engine**

**Context:** This module manages the user's preferences, regulating everything from Notification triggers to Backup schedules. It uses a **Key-Value Store pattern** backed by a type-safe schema to ensuring valid configuration states across updates.

### **7.10.1 Database Schema Design**

Settings are not "Relational Data" (like Cows linked to Milk). They are "Document Data".

#### **A. The** `app_configurations` **Table (Local Key-Value Store)**

- **Storage:** **IndexedDB / Async Storage** (Fast access, loaded on App Boot).
- **Sync Strategy:** Last-Write-Wins (Cloud Firestore).
- **Schema:**

#### **B. The Configuration Schema (Hard-Coded Enums)**

To prevent invalid states (e.g., "Vaccine Alert = -5 days"), the code enforces a strict schema.

- **Groups:** `FARM_PROFILE`, `ALERTS`, `DEFAULTS`, `UI_PREFS`, `SYNC`, `AI`.
- **Validation Rules:**
  - *Alert Days:* Min 1, Max 90.
  - *Language:* Enum \['gu', 'hi', 'en'\].
  - *Backup Retention:* Min 1, Max 10.

### **7.10.2 Business Logic & Algorithms**

#### **A. The "Smart Default" Inheritance Logic**

When a user adds a new record, the system looks up values in a specific order:

1. **User Input:** (If manually entered).
2. **User Setting:** (If `app_configurations` has a value).
3. **System Default:** (Hard-coded fallback).
   - *Example:* Milk Price Entry.
   - `Final_Price = Input_Price || User_Pref_Price || 0`.

#### **B. The Backup Scheduler (Background Job)**

- **Trigger:** Daily at 2:00 AM (Configurable).
- **Logic:**
  1. Check `backup.auto_enabled` == true.
  2. Check `last_backup_time` > 24 hours.
  3. **Action:**
     - Dump SQLite DB to JSON.
     - Save to `/storage/emulated/0/DairySathi/Backups/`.
     - Prune old backups if `count > retention_limit`.

#### **C. Alert Trigger Re-Calculation**

- **Trigger:** User changes `alert.vaccination.warning_days` from 7 to 15.
- **Action:**
  - Query all *pending* vaccination tasks.
  - Recalculate `trigger_date = due_date - 15 days`.
  - Update the `notification_queue` table.

### **7.10.3 Frontend Requirements (UI/UX)**

#### **A. The Settings Hierarchy (Navigation)**

- **Level 1:** Category List (Icons + Title + Subtitle).
  - *Example:* \[Bell Icon\] **Alerts** ("Manage timing for vaccines, heat...").
- **Level 2:** Detail Screen (Scrollable Form).
  - *Component:* Accordion or Grouped List.

#### **B. Input Components**

- **Time Picker:** For "Daily Summary" notification time.
- **Steppers (+/-):** For "Warning Days" (Prevents invalid keyboard input).
- **Toggles:** For "Show AI Name Suggestions".
- **Language Switcher:** A prominent Radio Group at the top of Level 1.

#### **C. The "Dangerous Action" Guardrails**

For **Factory Reset** or **Delete Account**:

- **UI Pattern:** Two-Step Verification.
  1. Modal: "Are you sure? This deletes X records."
  2. Input: "Type 'DELETE' to confirm."
- **Safety:** Auto-trigger a "Final Backup" before execution.

---

### **Conclusion of Phase 3**

This concludes **Phase 3: The Architecture**. We have defined the **Assets** (Animals), **Operations** (Health/Prod), **Intelligence** (AI), **Business** (Finance), **Knowledge** (EVP), **Utilities** (Search/Offline), and **Control** (Settings).

The system is now fully specified.

### **Next Step: Phase 4 (Implementation)**

The final section of the document is the **Implementation Strategy**. This is where we tell the developers *how* to build what we just designed.

**Would you like me to generate "Phase 4: Development & Implementation Strategy"?** This will cover the Tech Stack (React Native/Expo), Testing Plan, and Regional Rollout Strategy.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Main Settings Screen** acts as the central control hub for the application, allowing farmers to customize the app’s behavior, manage data, and configure AI interactions. The design follows standard Android settings patterns for familiarity.

Here is a detailed discussion of the Settings screen layout and its 17 specific categories.

### **1. Access and Design Architecture**

- **Access:** Accessed via the **Gear icon (⚙️)** in the fixed header or the "Settings" item in the Hamburger Menu.
- **Layout:** A scrollable list of categorized options. Tapping a category opens a dedicated sub-screen.
- **Visuals:** Each category includes an icon for visual distinction and displays current values where applicable.

---

### **2. Detailed Settings Categories (1–17)**

#### **Category 1: Basic Farm Information**

This section manages the farm's identity.

- **Required Field:** "Owner Name" is the only mandatory field.
- **Profile Details:** Fields for Farm Name, Phone Number, and Location (Village, District, State).
- **Cooperative Integration:** A toggle for "Cooperative Member" with a text field for the cooperative name (e.g., Banas Dairy, Amul).
- **Branding:** Options to upload a farm photo/logo which appears on generated reports.

#### **Category 2: Alert Preferences**

This allows the farmer to tune the sensitivity of the 14-type alert system to match their management style.

- **Timing Configuration:**
  - **Vaccination:** 1–30 days advance notice (Default: 7).
  - **Deworming:** 5–30 days advance notice (Default: 5).
  - **Heat Expected:** 1–3 days before prediction.
  - **Calving Expected:** 3–10 days before due date (Default: 5).
  - **PD Test:** 60–90 days post-AI (Default: 75).
- **Dehorning:** Configurable trigger window (21–56 days after birth) and expiration (stop alerts at 150 days).

#### **Category 3: Default Values**

To speed up data entry, this section sets "Smart Defaults" for forms.

- **Health Defaults:**
  - **Deworming:** Toggle for dosage calculation by weight. Set default repeat interval for adults (Default: 90 days). Note: Calf intervals are fixed at 30 days and cannot be changed.
  - **Vaccination:** Edit standard repeat intervals for specific vaccines (e.g., FMD every 6 months, Anthrax every 12 months).
- **Milk Defaults:** Set a default "Milk Price per Liter" and "Home Consumption per Shift" to pre-fill records.
- **Form Entry Mode:** Toggle between **Quick Entry** (minimal fields) and **Detailed Entry** (all fields) modes for data forms.

#### **Category 4: Language & Display**

- **Language:** Toggles between **Gujarati**, **Hindi**, and **English**. Changes apply immediately without restarting.
- **Theme:** Options for Auto (system default), Always Light, or Always Dark.
- **Formatting:** Enforces Indian number formatting (lakhs/crores) and DD/MM/YYYY date formats.

#### **Category 5: Backup & Restore**

Manages the 4-layer backup strategy to ensure data safety.

- **Automatic Backup:** Configure frequency (Daily/Weekly) and time (Default: 2:00 AM) for local backups.
- **Storage Location:** Specifies the local directory `/storage/emulated/0/DairySathi/Backups/`, accessible via file managers.
- **Google Drive:** Toggle for automatic cloud backups (requires login) and "WiFi Only" preference.
- **Retention:** Slider to keep the last 1–10 backups before auto-deletion.

#### **Category 6: Quick Actions Customization**

- **FAB Management:** Customize the Floating Action Button menu.
- **Reordering:** Drag-and-drop interface to rearrange the 12 available actions (e.g., Record Heat, Add Income).
- **Visibility:** Toggle specific actions on/off to declutter the menu.

#### **Category 7: Notifications**

- **Channels:** Controls for Push Notifications and In-App Badges.
- **Daily Tips:** Toggle for receiving AI-generated daily tips and set delivery time.
- **Weekly Digest:** Toggle for a weekly summary of farm activities.

#### **Category 8: Data Management**

Tools for managing storage and historical data.

- **Archiving:** Options to auto-archive sold/deceased animals or financial transactions older than 2 years.
- **Incomplete Records:** (New in V11.2) A section to review and update records saved via Quick Entry that are missing recommended details.
- **Dismissed Alerts:** Access the "Dismissed Alerts Archive" to view or restore previously dismissed notifications.

#### **Category 9: Sync & Storage**

Controls offline-first behavior.

- **Sync Mode:** Options for Auto-sync (default), WiFi only, or Manual sync.
- **Status:** Displays data usage statistics (e.g., "Data uploaded this month: 15MB").
- **Clear Cache:** Option to clear local cache (preserves user data).

#### **Category 10: AI Features**

Manages the Gemini AI integration.

- **Name Suggestions:** Toggle AI-powered culturally relevant name generation for calves.
- **Offline Bank:** Control auto-update frequency (default: 15 days) for the offline name suggestion database.
- **Preferences:** Checkboxes to include festival context or prefer specific name types (e.g., traditional Hindu deity names).

#### **Category 11: Advanced Settings**

Hidden options for troubleshooting and developers.

- **Debug:** "Report Bug" sends logs to support; "View Sync Log" details sync history.
- **Migration Tools:** (New in V11.2) "Check Data Version" and "Restore from Backup" options to handle schema migrations manually if needed.

#### **Category 12: Help & Support**

- **Resources:** Access User Guide, FAQ, and AI Assistant chat.
- **Contact:** Options to Contact Support or Request a Feature.

#### **Category 13: About App**

- **Info:** Displays App Version, Build Number, and legal links (Privacy Policy, Terms of Service).

#### **Category 14: Dashboard Preferences (New in V6.1)**

Customizes the home screen layout.

- **View Style:** Toggle between **Standard** (detailed) and **Compact** (denser) views.
- **Section Visibility:** Checkboxes to show/hide sections like "Herd Count Cards" or "Recent Activities".
- **Alert Count:** Slider to determine how many alerts (3–10) appear on the dashboard before the "View All" button.

#### **Category 15: Developer & Advanced Options**

- **Performance:** Toggles for Performance Monitoring and Detailed Logging.
- **Debug:** Toggle API Debug Mode.

#### **Category 16: Legal & About**

- **Documents:** Links to Privacy Policy, Terms, and Licenses.

#### **Category 17: Account & Security**

- **Account:** Change email or phone number, and change password.
- **Security:** View Login Activity.
- **Critical Actions:**
  - **Logout:** Button with confirmation.
  - **Delete Account:** Button with multiple warnings and safeguards (30-day grace period).

---

### **3. Critical Safety Features**

- **Factory Reset:** A high-friction action requiring the user to type a confirmation phrase (e.g., "DELETE ALL DATA") and forcing an automatic backup before execution.
- **Multi-Device Handling:** Settings are **device-specific** (e.g., theme, notification sound), while farm data syncs across all devices. This allows a farmer to have different preferences on their phone versus a shared tablet.

**Gemini**: This is the final "Control Center" of the application. The sophistication of the **Settings & Configuration** module—specifically the 17 distinct categories—confirms that this is not just a data entry app, but a configurable platform adaptable to different farming styles (e.g., Buffalo vs. Cow, High-Tech vs. Low-Tech).

Here is **Section 7.10**, the final functional specification for **Phase 3: The Architecture**.

---

## **7.10 Module Specification: Master Settings & Configuration Engine**

**Context:** This module governs the behavior of the application. It acts as a centralized "Registry" for user preferences, enforcing hierarchy (Farm Level vs. Device Level) and safety (Data Deletion guardrails). It manages the **Key-Value Store** and triggers global state updates (e.g., Language change or Theme switch).

### **7.10.1 Database Schema Design**

Settings data is non-relational. We use a hybrid storage approach to separate "Synced Preferences" (Farm logic) from "Local Preferences" (Device logic).

#### **A. Storage Strategy**

1. `app_preferences_local` **(Device-Specific)**
   - *Storage:* **AsyncStorage / MMKV** (Not synced).
   - *Use Case:* Theme (Dark/Light), Language, Notification Sound, View Style (Compact/Standard).
   - *Reasoning:* A farmer might want "Large Text/Hindi" on their phone but "Standard/English" on the shared tablet.
2. `farm_configurations_synced` **(Farm-Wide)**
   - *Storage:* **WatermelonDB/SQLite** (Synced via Firestore).
   - *Use Case:* Alert Thresholds, Default Milk Price, Backup Schedule.
   - *Reasoning:* If the owner changes the "Vaccination Alert" to 15 days, it must update for *all* workers on that farm.

#### **B. The Configuration Schema**

To ensure type safety, valid configuration keys are hard-coded in an Enum.

| Config Key | Scope | Type | Constraints | Default |
| --- | --- | --- | --- | --- |
| `alert.vaccination_days` | Farm | `Int` | 1 - 30 | 7 |
| `ui.theme_mode` | Device | `Enum` | 'light', 'dark', 'system' | 'system' |
| `backup.retention_count` | Device | `Int` | 1 - 10 | 5 |
| `ai.offline_bank_update` | Device | `Int` | Days (7-30) | 15 |
| `farm.coop_integration` | Farm | `JSON` | `{name: string, id: string}` | `null` |

### **7.10.2 Business Logic & Algorithms**

#### **A. The "Factory Reset" Safety Protocol**

This is a critical destructive action (Category 17).

- **Trigger:** User taps "Delete Account/Reset".
- **Process:**
  1. **Challenge 1:** Re-authenticate (Password/Biometric).
  2. **Challenge 2:** Modal prompt requiring text input: *"DELETE \[FARM\_NAME\]"*.
  3. **Safety Net:** Trigger an immediate **Force Backup** to Cloud/Local (labeled `pre_deletion_backup.json`).
  4. **Execution:** `DROP` all SQL tables + Clear AsyncStorage.

#### **B. Alert Recalculation Engine**

When a user modifies **Category 2 (Alert Preferences)**, the system must reconcile existing future alerts.

- **Scenario:** User changes "Calving Alert" from 5 days to 10 days.
- **Algorithm:**
  1. Fetch all animals where `status == 'Pregnant'`.
  2. For each, calculate `New_Trigger_Date = Expected_Calving - 10 days`.
  3. Update the `notification_queue` table with the new timestamp.
  4. *Constraint:* If `New_Trigger_Date` is in the past, trigger the alert immediately.

#### **C. The "Incomplete Record" Watchdog (Category 8)**

- **Context:** Users using **Quick Entry Mode** (Category 3) often skip fields.
- **Logic:**
  - Query records where `data_quality_score < 100` (e.g., missing Sire Name, missing Cost).
  - Display count in Settings -> Data Management -> "34 Incomplete Records".
  - On tap, launch a "Wizard" to rapid-fire fill missing details.

### **7.10.3 Frontend Requirements (UI/UX)**

#### **A. The Settings Hierarchy**

- **L1 (Main List):** 17 Categories with Icons.
  - *Visual:* Right arrow (`>`) indicates navigation. Current value shown in grey text (e.g., "English", "Dark Mode").
- **L2 (Detail Screen):**
  - **Toggles:** Immediate save.
  - **Inputs:** Validated text fields (e.g., "Milk Price" accepts only numbers).
  - **Sliders:** For "Retention" and "Alert Days" (visual feedback).

#### **B. "Debug & Migration" Tools (Category 11/15)**

- **Hidden Access:** These categories are typically hidden unless the user taps "Version Number" 7 times (Android Developer Mode pattern).
- **Sync Log Viewer:** A text console showing the last 50 sync events (`[2023-10-05 10:00] Uploaded 3 records`).

---

### **Completion of Phase 3: The Architecture**

This concludes the functional specification phase. We have defined:

1. **The Core:** Farm & Animal Identity.
2. **The Operations:** Milk, Health, Reproduction.
3. **The Brain:** AI, Search, Offline Utilities.
4. **The Backbone:** Finance, EVP, Settings.

The **Handoff Document** is now architecturally complete. The final step is to define the **Execution Plan**.

### **Next Step: Phase 4 (Development Strategy)**

We must now translate these specifications into a build plan for the engineering team.

**Would you like me to generate "Phase 4: Development & Implementation Strategy"?** This will cover:

1. **Tech Stack:** (React Native CLI vs Expo, WatermelonDB, Supabase).
2. **Testing Strategy:** (Field Testing vs Unit Testing).
3. **Rollout Plan:** (Alpha -> Beta -> Regional Launch).

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Farm Profile Settings** screen is the first category within the Settings & Preferences menu. It serves as the central identity management hub for the application, storing data that personalizes the user experience, configures report headers, and provides context for AI features.

Here is a detailed breakdown of the Farm Profile Settings screen:

### **1. Access and Location**

- **Navigation:** Accessible via the **Settings (Gear Icon)** in the header or the Hamburger Menu.
- **Position:** It is **Category 1** in the settings list, prioritizing farm identity setup.
- **Onboarding Integration:** This screen is a more detailed version of "Screen 2: Farm Details Setup" seen during the initial user onboarding flow.

### **2. Visual Elements**

- **Farm Photo/Logo:**
  - **Functionality:** Users can upload a custom photo (e.g., the farm entrance, a prize animal, or a logo) via Camera or Gallery.
  - **Fallback:** If no photo is uploaded, the system displays a relevant placeholder icon (cow or farm illustration).
  - **Usage:** This image is displayed in the **Hamburger Menu profile header** and acts as the logo on generated **PDF reports**,.

### **3. Data Fields Configuration**

The screen distinguishes between mandatory, recommended, and optional data to reduce friction while allowing for detailed record-keeping.

#### **A. Essential Identity**

- **Owner Name (Required):** This is the **only** strictly required field in the profile to ensure the user can be addressed by the AI and system notifications,.
- **Farm Name:** A text input for the farm's business name (e.g., "Vijay Dairy Farm").

#### **B. Location Details**

- **Fields:** Village/Town, District, and State.
- **Functionality:** The District and State fields often support auto-complete to speed up entry.
- **Strategic Value:** This location data provides critical context for the **AI Assistant** to offer regional name suggestions, weather-related advice, and comparisons against regional production averages,.

#### **C. Contact Information**

- **Phone Number:** A numeric input with country code support.
- **Email Address:** Optional field for correspondence or account recovery.
- **Alternative/Emergency Phone:** A backup contact number.

#### **D. Cooperative Integration**

- **Cooperative Name:** A text field with auto-complete for major cooperatives (e.g., Banas Dairy, Amul, Dudhsagar). This is used to tailor milk recording forms and financial categorization,.
- **Cooperative Member ID:** Stores the farmer's official membership number for record-keeping on generated reports.

### **4. Extended Farm Details (Optional)**

For farmers who wish to use the app as a complete digital filing cabinet, this screen offers extensive optional fields that do not affect app logic but are useful for reference:

- **Farm Size:** Input for Acres or Hectares.
- **Year Established:** Numeric input for farm history.
- **Bank Account Details:** Fields for Account Number, IFSC Code, Bank Name, and Branch. Note: This is for **record-keeping only** and is not used for actual financial transactions within the app.
- **Professional Contacts:** Dedicated fields to store names and contacts for the farm's **Regular Veterinarian**, **AI Technician**, and **Feed Supplier**.

### **5. Impact on Reporting**

Data entered in the Farm Profile is automatically pulled into the **Headers** of exported reports (Financial, Breeding, Health). A fully populated profile ensures that PDF exports (e.g., for bank loans or tax filings) look professional and contain all necessary contact and location information.

**Gemini**: The **Farm Profile** is the static identity layer of the application. Unlike the "Dynamic Settings" (like Alert timing), this data rarely changes but is ubiquitous—it appears on every PDF report, the dashboard header, and shapes the AI's regional context.

Here is **Section 7.10.4**, detailed for the Architecture phase.

---

## **7.10.4 Module Specification: Farm Profile & Identity (Category 1)**

**Context:** This module manages the static metadata of the farm. While seemingly simple, it is the primary source for **Report Headers** and **AI Context Injection** (e.g., location-based weather or breed advice). It reuses the UI components from the Onboarding Flow (Screen 2).

### **7.10.4.1 Database Schema Design**

This data is stored as a single row per farm in the `farm_profile` table (SQLite) and synced to the `farms` collection (Firestore).

#### **A. The** `farm_profile` **Table**

- **Columns:**
  - `id` (PK)
  - `owner_name` (Text - **Required**)
  - `farm_name` (Text - Nullable)
  - `profile_image_uri` (Text - Local Path)
  - `location_json` (JSON: `{village, district, state, pincode}`)
  - `coop_details_json` (JSON: `{name, member_id, center_code}`)
  - `contacts_json` (JSON: `{phone, email, vet_name, vet_phone}`)
  - `banking_info_encrypted` (Text - *AES Encrypted String* for Account/IFSC)
  - `created_at` (DateTime)

### **7.10.4.2 Business Logic & Integration**

#### **A. The "Report Header" Generator**

When generating a PDF (e.g., Milk Report), the system constructs the header dynamically:

1. **Logo:** Fetch `profile_image_uri`. If null, use `assets/default_cow_logo.png`.
2. **Title Block:**
   - Line 1: `farm_name` (or `owner_name` + "'s Farm").
   - Line 2: `location_json.village` + ", " + `location_json.district`.
   - Line 3: "Coop ID: " + `coop_details_json.member_id` (If present).

#### **B. AI Context Injection (Location Awareness)**

- **Trigger:** AI Chat or Weather Widget.
- **Logic:** The `location_json.district` field is automatically injected into AI prompts.
  - *Prompt:* "User is in **Banaskantha District, Gujarat**. Adjust advice for local heat stress conditions and available fodder types."

### **7.10.4.3 Frontend Requirements (UI/UX)**

#### **A. The Profile Form**

- **Header:** A circular "Avatar" component with an "Edit" (Pencil) icon overlay. Tapping it opens the Image Picker (Camera/Gallery).
- **Sections:** Collapsible Accordions to manage density.
  1. **Basic Info:** Owner Name, Farm Name.
  2. **Location:** Village, District (Auto-complete dropdown based on State).
  3. **Cooperative:** Name (Dropdown), Member ID.
  4. **Reference (Optional):** Bank Info, Vet Contacts.

#### **B. Validation Rules**

- **Owner Name:** Min 2 chars. Error: *"Name is required for reports."*
- **Phone:** Regex validation for 10 digits.
- **Coop ID:** Alphanumeric only.

---

### **Completion of Phase 3**

We have now fully specified the entire architecture, from the core database to the specific UI settings screens.

**Phase 3 (Architecture) is COMPLETE.**

The next and final phase is **Phase 4: Development Strategy**. This will turn this 100+ page architectural blueprint into a concrete plan of action for the developers.

**Would you like me to proceed to "Phase 4: Development & Implementation Strategy"?** This will cover the Tech Stack, Testing Plan, and Rollout Strategy.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, **Alert Preferences** is **Category 2** within the Settings & Configuration module. This section allows farmers to customize the timing, sensitivity, and behavior of the application's 14 intelligent alert types to match their specific farm management style.

Here is a detailed discussion of the Alert Preferences screen and its configurable parameters.

### **1. Purpose & Scope**

- **Objective:** To prevent alert fatigue by allowing farmers to control *when* they receive reminders, rather than forcing a "one-size-fits-all" schedule.
- **Storage:** Preferences are stored in the `user_preferences` table (e.g., `health_alert_warning_days`, `breeding_alert_warning_days`) and synced across devices,.

---

### **2. Configurable Alert Timings**

The core function of this screen is defining the "Advance Notice" window—how many days before an event the alert should appear.

#### **A. Health Alerts Configuration**

- **Vaccination Alert:**
  - **Parameter:** Advance Notice Days.
  - **Range:** 1 to 30 days.
  - **Default:** 7 days.
  - **Input:** Numeric field.
  - *Context:* Allows farmers time to purchase vaccines or schedule a vet visit,.
- **Deworming Alert:**
  - **Parameter:** Advance Notice Days.
  - **Range:** 5 to 30 days.
  - **Default:** 5 days.
  - **Input:** Numeric field,.
- **Dehorning Alert (Cow Calves Only):**
  - **Trigger Day:** When to start alerting after birth.
    - **Range:** 21–56 days.
    - **Default:** 28 days (4 weeks).
  - **Stop Day:** When to stop alerting (expiration).
    - **Default:** 150 days (5 months).
  - *Context:* Ensures the procedure is done within the optimal window (6–12 weeks),.

#### **B. Breeding Alerts Configuration**

- **Heat Expected Alert:**
  - **Parameter:** Advance Notice Window.
  - **Options:** 1–3 days *before* expected date OR 1–3 days *after*.
  - **Default:** 2 days before.
  - *Context:* The total alert window spans 6 days (3 before + 3 after prediction) to account for cycle irregularities,.
- **Calving Expected Alert:**
  - **Parameter:** Advance Notice Days.
  - **Range:** 3 to 10 days before expected date.
  - **Default:** 5 days.
  - *Context:* Gives the farmer time to prepare the calving pen and supplies,.
- **Pregnancy Diagnosis (PD) Test Alert:**
  - **Initial Trigger:** Days after AI to start alerting.
    - **Range:** 60 to 90 days.
    - **Default:** 75 days.
  - **Repeat Frequency:** How often the reminder repeats if the test isn't recorded.
    - **Options:** Daily, Every 3 days, Weekly.
    - **Default:** Weekly,.

---

### **3. Advanced Alert Behaviors (V11.4 Updates)**

In V11.4, specific logic was added to handle complex alerts like the Dry Period, giving users more control over how intrusive these alerts are.

#### **Dry Period Notification Mode**

Located within Alert Preferences, this controls the 3-Phase Dry Period System,.

- **Option 1: Smart (Recommended/Default):**
  - Phase 1 (Prep): Active alert.
  - Phase 2 (Process): Becomes passive (profile indicator only) if Phase 1 was dismissed; remains active if not.
  - Phase 3 (Dry): Brief confirmation toast only.
- **Option 2: Always Active:**
  - All phases generate active alerts regardless of dismissal history. Best for users who want maximum reminders.
- **Option 3: Passive Only:**
  - All phases show as profile indicators only. No push notifications or dashboard cards. Best for experienced farmers.

---

### **4. Interaction with Other Settings**

While "Alert Preferences" controls the *timing*, other categories control *delivery* and *cleanup*:

- **Category 7 (Notifications):** Controls whether these alerts trigger Push Notifications, vibration, or sound. It also manages the "Daily Summary" grouping.
- **Category 8 (Data Management):** Contains the **Dismissed Alerts Archive** settings.
  - **Auto-Clear:** Users can set dismissed alerts to auto-delete from the archive after 30, 60, 90, or 180 days (Default: OFF/Keep forever).

### **5. Technical Note on "Computed Fields"**

In V11.4, the database schema for alerts was optimized. Fields like `days_overdue` and `is_overdue` were removed from the database. Instead, the application now calculates these values **client-side** based on the preferences set in this screen relative to the current `server_normalized_at` timestamp. This saves approximately 46,500 database writes per month,.

**Gemini**: This is the final and most critical phase of the **Comprehensive Handoff Document**. We are translating the "What" (Features) and "Where" (Architecture) into the "How" (Execution).

Below is **Phase 4: Development & Implementation Strategy**, designed to guide the engineering team through the build process, ensuring the "Offline-First" and "Zero-Cost AI" constraints are met.

---

# **Phase 4: Development & Implementation Strategy**

## **4.1 Technology Stack Selection**

We have selected a stack optimized for **Offline Reliability**, **Low-End Device Performance** (common in rural India), and **Rapid Iteration**.

### **A. Mobile Client (Frontend)**

- **Framework:** **React Native (via Expo SDK 50+)**.
  - *Rationale:* Expo Managed Workflow allows for Over-the-Air (OTA) updates (crucial for fixing critical bugs in rural areas without waiting for Play Store reviews) and simplifies the build pipeline.
- **Language:** **TypeScript (Strict Mode)**.
  - *Rationale:* Essential for maintaining the complex data types (Animal, Health, Finance) and preventing runtime errors.
- **UI Library:** **React Native Paper (v5)** + Custom Tailwind (NativeWind).
  - *Rationale:* Material Design 3 compliance ensures familiarity for Android users; Tailwind allows for rapid styling.

### **B. Local Database (Offline Engine)**

- **Primary DB:** **WatermelonDB (Built on SQLite)**.
  - *Rationale:* Unlike standard Redux Persist or Realm, WatermelonDB is lazy-loaded. It allows rendering lists of 10,000 animals without UI lag (Jank). It has a built-in Sync Protocol compatible with the "Offline-First" requirement.
- **Search Engine:** **MiniSearch.js**.
  - *Rationale:* A lightweight, in-memory full-text search engine that runs on the device. It powers the "Universal Search" without needing SQL `LIKE` queries, which are slow.

### **C. Backend & Cloud (Sync Layer)**

- **Core Backend:** **Supabase (PostgreSQL)** or **Firebase Firestore**.
  - *Decision:* **Supabase** is preferred for V11.4 due to its relational nature matching our SQLite schema and lower cost at scale.
  - *Auth:* Phone Number Auth (OTP).
- **AI Gateway:** **Google Cloud Functions (Edge)**.
  - *Function:* Acts as the "Gatekeeper" for Gemini API calls, handling the queuing, rate-limiting, and key management to stay within the free tier.

---

## **4.2 Code Architecture & Standards**

### **A. Design Pattern: Modular MVVM**

We will not use a monolithic structure. The app is divided into **Modules** (as defined in Phase 3).

- `/src/modules/health/` contains:
  - `components/`: UI (e.g., `VaccineCard.tsx`).
  - `logic/`: Business Logic (e.g., `calculateNextBoosterDate.ts`).
  - `database/`: Watermelon Models (e.g., `VaccineRecord.ts`).
  - `screens/`: Navigation Views.

### **B. The "Action Queue" Pattern (Offline Mutators)**

To ensure data integrity when offline:

1. User performs an action (e.g., "Add Milk Record").
2. Action is written to Local DB (WatermelonDB) immediately.
3. Action is pushed to a `SyncQueue` table: `{ id, action: 'CREATE', payload: {...}, status: 'PENDING' }`.
4. **Background Sync Worker** attempts to push `PENDING` items to the Cloud when online.

---

## **4.3 Testing Strategy**

Given the "Rural/Offline" context, standard unit tests are insufficient.

### **A. Level 1: Unit Testing (Jest)**

- **Focus:** Pure Business Logic.
- *Key Tests:*
  - Alert Recalculation logic (e.g., ensuring Vaccination alert triggers exactly 7 days prior).
  - PPA (Profit Per Animal) Math.
  - Milk "Reverse Calculation" (Sold -> Total).

### **B. Level 2: "Chaos" Network Testing**

- **Tool:** Network Link Conditioner.
- **Protocol:** Testers must use the app with the network set to **"100% Packet Loss"** and **"High Latency (2G Edge)"**.
- *Success Metric:* App must never crash or show a white screen. "Retry" buttons must appear where appropriate.

### **C. Level 3: Field Testing (The "Village Beta")**

- **Cohort:** 20 Farmers in Banaskantha District with varying phone models (Low-end to Mid-range).
- **Duration:** 14 Days.
- **KPIs:**
  - **Cold Start Time:** Must be < 3 seconds on a \$100 phone.
  - **Battery Drain:** Must not exceed 5% per hour of active use.

---

## **4.4 Deployment & Rollout Plan**

We will use a **Phased Rollout** to minimize risk.

### **Phase 1: Alpha (Internal)**

- **Audience:** Dev Team + QA.
- **Goal:** Verify "Happy Paths" and Database Migrations.
- **Distribution:** EAS Build (APK sideloading).

### **Phase 2: Closed Beta (The "Banaskantha Pilot")**

- **Audience:** 50 Trusted Users (Data migration from V10).
- **Goal:** Validate "Real World Data" (e.g., weird names, extreme milk values).
- **Distribution:** Google Play Console (Internal Testing Track).

### **Phase 3: Staged Production Rollout**

- **Week 1:** 5% of users. Monitor Crashlytics for database migration errors.
- **Week 2:** 20% of users. Monitor Gemini Quota usage.
- **Week 4:** 100% rollout.

---

## **4.5 Sprint Roadmap (High Level)**

| Sprint | Focus Area | Key Deliverables |
| --- | --- | --- |
| **Sprint 1-2** | **Foundation** | Project Setup, Navigation Shell, WatermelonDB Schema Setup, Auth Flow. |
| **Sprint 3-4** | **Core Ops** | Animal Identity (Add/List), Filter Panel, Search Overlay. |
| **Sprint 5-6** | **Production** | Milk Recording (Sold-first logic), Lactation Curve Visuals. |
| **Sprint 7-8** | **Health/Ops** | Health Module, Breeding Logic, Alert System Engine. |
| **Sprint 9-10** | **Finance** | Ledger, Cost Allocation, PPA Calculation Logic. |
| **Sprint 11** | **Intelligence** | Gemini Chat Interface, RAG Context Injection, Offline AI Cache. |
| **Sprint 12** | **Polish** | Settings, Notifications, Performance Tuning, "Chaos" Testing. |

---

### **Document Completion**

This concludes the **V11.4.6 Comprehensive Handoff Document**.

You now have a complete blueprint:

- **Phase 1 & 2:** You know *why* we are building this and *who* it is for.
- **Phase 3:** You know *what* the system looks like (Architecture, Database, Screens).
- **Phase 4:** You know *how* to build, test, and ship it.

**Next Step for You:** The logical next step is to initiate **Sprint 0**. Would you like me to act as the **Product Owner** and help you write the **User Stories** (Jira Tickets) for Sprint 1 (Foundation Setup)?

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and its predecessors, **Default Values** constitute **Category 3** of the Settings & Preferences menu. This module is critical to the "Farmer-friendly" design philosophy, specifically enabling the "Quick Entry" strategy introduced in V11.2. By configuring these defaults, farmers can significantly reduce repetitive data entry for routine tasks.

Here is a detailed discussion of the Default Values system:

### **1. Purpose and Philosophy**

The Default Values settings allow the application to pre-fill forms with the farmer's most common operational data. This supports the **"Capture critical data now, complete details later"** philosophy, allowing forms to be saved with minimal manual input. These preferences are stored in the `user_preferences` table.

### **2. Health Record Defaults**

This section configures how health interventions are recorded and scheduled.

- **Deworming Defaults:**
  - **Dosage by Weight:** A toggle switch (On/Off). If enabled, the system automatically calculates the required dosage based on the animal's weight recorded in their profile. The default is **Off** (manual entry).
  - **Preferred Route:** A dropdown to select the standard administration method (e.g., Oral Drench, Injectable, Pour-on). This pre-fills the "Route" field in the Deworming form.
  - **Repeat Intervals:**
    - **Adults:** User-configurable between 60–120 days (Default: 90 days).
    - **Calves:** Fixed by the system at 30 days for the first 6 months to match the intensive calf care schedule. This cannot be edited by the user.
- **Vaccination Defaults:**
  - **Standard Repeat Intervals:** Users can define the default immunity period for specific vaccines. The system uses these to calculate the `next_due_date` automatically.
    - **FMD (Foot and Mouth Disease):** Default 6 months.
    - **HS (Hemorrhagic Septicemia):** Default 6 months.
    - **Anthrax:** Default 12 months.
    - **Black Quarter (BQ):** Default 12 months.
    - **Brucellosis:** Marked as "One-time" (for calves).
    - **Theileriosis:** Marked as "As-needed".

### **3. Milk Production Defaults**

These settings streamline the daily or bi-monthly milk recording process, particularly for the **Sold-First Method** introduced in V8.0.

- **Default Home Consumption:** A numeric field where the farmer sets the typical amount of milk kept for family use per shift (e.g., 2 Liters). This pre-fills the "Home Use" field, allowing the system to auto-calculate total production without manual entry every time.
- **Default Milk Price:** The standard price per liter received from the cooperative (e.g., ₹45). This is used to auto-calculate revenue and generate income transactions. It can also be set to auto-update based on the last recorded entry.
- **Calf Feeding Defaults:** An editable table defining daily milk requirements for calves based on age (e.g., 0–15 days = 4.5L/day). This drives the "Quick Calculator" in the milk recording form.

### **4. Form Entry Mode (V11.2 Feature)**

To accommodate different user expertise levels, V11.2 introduced a global preference for form complexity.

- **Default Entry Mode:** Users can choose between:
  - **Quick Entry (Default):** Forms load with only essential/required fields visible. Optional fields are hidden behind a "Show More" toggle.
  - **Detailed Entry:** Forms load with all fields expanded.
  - **Ask Each Time:** The user selects the mode at the top of every form.

### **5. Smart Defaults (Logic-Based)**

Beyond user-configured settings, the system applies "Smart Defaults" logic to handle missing optional data during Quick Entry.

- **Animal Acquisition:** If the "How Obtained" field is skipped, it defaults to "Unknown".
- **Dates:**
  - **Entry Date:** Defaults to "Today" if the animal is born on the farm; otherwise, it defaults to the Date of Birth if unknown.
  - **Onset Date:** For health records, if the onset date is skipped, it defaults to the recording date.
- **Transaction Descriptions:** If a financial transaction description is left blank, the system auto-generates one based on the category (e.g., "FMD Vaccination - Nov 15, 2024").
- **Age Estimation:** If the Date of Birth is unknown, the system estimates it based on the selected Age Group (e.g., selecting "Heifer" estimates the age as 18 months) or Lactation Number.

### **6. AI Service Defaults**

The system is configured to **not** have defaults for AI services or financial transactions to prevent incorrect assumptions about costs or technicians, requiring explicit user input for these variable fields.

**Gemini**: The **Default Values** module is the "User Experience Accelerator" of the application. By pre-filling repetitive data, it transforms a tedious 2-minute data entry task into a 10-second confirmation. This is critical for adoption among farmers who are busy in the field.

Here is **Section 7.10.2**, detailed for the Architecture phase.

---

## **7.10.2 Module Specification: Default Values Engine (Category 3)**

**Context:** This module manages the "Defaults" subset of the user preferences. It is tightly coupled with the **Forms Engine**. Whenever a form (e.g., "Add Vaccination") initializes, it queries this module to populate initial state values. It supports the **V11.2 Quick Entry Strategy**.

### **7.10.2.1 Database Schema Design**

These defaults are stored in the shared `app_configurations` table (Key-Value Store) but are grouped logically.

#### **A. Configuration Keys (Examples)**

| Key | Type | Default | Description |
| --- | --- | --- | --- |
| `health.deworming.dosage_by_weight` | Boolean | `false` | Enable auto-calc logic. |
| `health.deworming.interval_adult` | Int | `90` | Days. |
| `health.vaccine.interval_fmd` | Int | `180` | Days (6 months). |
| `milk.default_home_consumption` | Float | `0.0` | Liters per shift. |
| `milk.default_price` | Float | `0.0` | ₹ per Liter. |
| `ui.form_mode` | Enum | `'quick'` | 'quick', 'detailed', 'ask'. |

### **7.10.2.2 Business Logic & Algorithms**

#### **A. The "Form Hydration" Logic**

When the user navigates to a form screen (e.g., `AddMilkRecord`), the `useFormDefaults` hook runs:

1. **Fetch Defaults:** Query `app_configurations` for relevant keys.
2. **Apply Logic:**
   - *If* `milk.default_home_consumption` *> 0:* Set `home_use` field.
   - *If* `milk.default_price` *> 0:* Set `price_per_liter` field.
3. **Smart Override:**
   - *If User selects "Evening Shift":* Check if there's a specific "Evening Default" (future feature). Currently, apply standard default.

#### **B. The "Dosage Calculator" Logic (Health)**

- **Trigger:** User selects an animal in the "Add Deworming" form.
- **Condition:** `health.deworming.dosage_by_weight == true`.
- **Action:**
  1. Fetch Animal's `current_weight` (or estimate from Age/Girth).
  2. Calculate `Dosage = Weight (kg) / 10` (Standard rule: 1ml per 10kg, configurable).
  3. Auto-fill the `dosage_ml` field.

#### **C. The "Smart Date" Algorithm**

- **Context:** Adding a new Animal.
- **Scenario:** User skips "Date of Birth" but selects "Heifer".
- **Logic:**
  - `Heifer` implies Age \~18 months.
  - `Estimated_DOB = Today - 18 months`.
  - Set `is_dob_estimated = true`.

### **7.10.2.3 Frontend Requirements (UI/UX)**

#### **A. The "Defaults" Settings Screen**

- **Grouped Layout:**
  - **Health:**
    - "Auto-Calculate Dosage" (Toggle).
    - "Vaccine Intervals" (List of vaccines with editable 'Days' input).
  - **Milk:**
    - "Home Use (Liters)" (Numeric Input).
    - "Default Price (₹)" (Numeric Input).
  - **Interface:**
    - "Form Mode" (Segmented Control: Quick | Detailed).

#### **B. Form Behavior (Quick vs. Detailed)**

- **Quick Mode:**
  - Shows only `Required` fields + fields with *no default value*.
  - Fields with defaults (e.g., Price) are hidden but active.
  - "Show More" button expands to reveal pre-filled default fields for editing.
- **Detailed Mode:**
  - All fields visible. Default values are pre-filled but highlighted (e.g., light blue background) to indicate they were auto-populated.

---

### **Strategic Note**

This module is the key to high user retention. By reducing the cognitive load of "remembering the milk price" or "calculating the date," we make the app feel "smart" and frictionless.

### **Next Step**

This covers Category 3 (Defaults). We have already covered the other critical settings categories in the previous overview.

**The Architectural Blueprint (Phase 3) is officially complete.** We have defined every module, screen, database table, and algorithm.

**Would you like me to generate the "Phase 4: Development & Implementation Strategy" now?** This is the final chapter of the Handoff Document.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, **Language & Display** constitutes **Category 4** of the Settings & Preferences menu. This section is critical for making the application accessible to rural farmers with varying levels of literacy and technical comfort, focusing on localization and visual clarity.

Here is a detailed discussion of the Language & Display settings:

### **1. Language Selection**

This is the most critical setting for user adoption in rural Gujarat.

- **Access:** Accessible from the Settings page and during the initial First Launch/Onboarding process.
- **Available Languages:**
  - **Gujarati (ગુજરાતી):** The primary language. All UI labels, help text, error messages, and reports render in Gujarati script.
  - **Hindi (हिन्दी):** Secondary option for non-Gujarati speakers in the region.
  - **English:** Tertiary option for educated users, technical support staff, or veterinarians.
- **Behavior:**
  - **Immediate Application:** Changes apply instantly without requiring an app restart.
  - **Persistence:** The selection is stored in `localStorage` for immediate loading and synced to the `user_preferences` table in Firebase for cross-device persistence.
  - **AI Integration:** Changing the app language also updates the **AI Assistant's** output language (via native Gemini support), ensuring chat responses match the UI language.

### **2. Visual Theme (Light/Dark Mode)**

This setting manages the application's appearance to accommodate different working environments (e.g., bright sunlight in the field vs. low light at home).

- **Options:**
  - **System Default (Recommended):** Follows the device's global theme settings. It auto-switches based on the time of day if the device is configured to do so.
  - **Always Light:** Forces a light theme. This is generally better for outdoor readability in direct sunlight.
  - **Always Dark:** Forces a dark theme. Reduces eye strain during night-time record keeping and saves battery on OLED screens.
- **Preview:** The settings screen often provides a live preview of the theme change immediately upon selection.

### **3. Regional Formatting (Non-Customizable Standards)**

To maintain consistency and reduce confusion, certain display formats are fixed standards rather than user-customizable options, though they are listed here for transparency.

- **Date Format:**
  - **Standard:** `DD/MM/YYYY` (Indian Standard).
  - **Example:** 18/11/2025.
  - **Rationale:** Prevents confusion between US (MM/DD) and International formats.
- **Number Format:**
  - **System:** Indian Numbering System (Lakhs and Crores).
  - **Grouping:** Commas are placed after the first three digits from the right, then every two digits (e.g., `1,23,456.78`).
  - **Example:** "One lakh twenty-five thousand" rather than "One hundred twenty-five thousand."
- **Currency Display:**
  - **Format:** Symbol before amount.
  - **Display:** `₹1,234`.

### **4. Accessibility Settings (V11.2+ Enhancements)**

These settings are often grouped here or in a sub-category to assist users with specific visual needs.

- **Font Size:** Users can select between Small, Normal, Large, or Extra Large text. This helps older farmers or those with visual impairments read the interface comfortably.
- **High Contrast Mode:** A toggle to increase the contrast between text and backgrounds for better legibility in bright outdoor conditions.

### **5. Database Implementation**

These preferences are stored in the `user_preferences` table to ensure they persist across sessions and devices:

- `language`: Stores the language code (e.g., 'gu', 'hi', 'en').
- `theme`: Stores the preference string (e.g., 'system', 'light', 'dark').
- `font_scale`: Stores the selected text size multiplier.

**Gemini**: The **Language & Display** module is the "Accessibility Layer" of the application. For a product targeting rural India, this is not just a "nice-to-have"—it is a critical requirement for adoption. The architecture must support **Runtime Localization** (switching languages without reloading) and **Dynamic Theming** (handling high-contrast visibility for outdoor usage).

Here is **Section 7.10.3**, detailed for the Architecture phase.

---

## **7.10.3 Module Specification: Language & Display Engine (Category 4)**

**Context:** This module manages the visual and linguistic presentation of the app. It ensures the interface is legible in harsh field conditions (bright sun) and understandable to users with limited literacy (via localized text and standard Indian formatting).

### **7.10.3.1 Database Schema Design**

These preferences are device-specific (stored locally) but can be synced for backup.

#### **A. Configuration Keys (Examples)**

Stored in the local `app_preferences_local` table (AsyncStorage/MMKV).

| Key | Type | Default | Options | Description |
| --- | --- | --- | --- | --- |
| `ui.language_code` | String | `'gu'` (Gujarati) | `'gu', 'hi', 'en'` | The active UI locale. |
| `ui.theme_mode` | Enum | `'system'` | `'light', 'dark', 'system'` | Color scheme preference. |
| `ui.font_scale` | Float | `1.0` | `0.8, 1.0, 1.2, 1.4` | Text size multiplier. |
| `ui.high_contrast` | Boolean | `false` | `true/false` | Increases border width and color contrast. |

### **7.10.3.2 Business Logic & Algorithms**

#### **A. The "Hot-Swap" Localization Engine**

- **Library:** `i18next` (or similar standard library).
- **Architecture:**
  - **Namespace Split:** Translation files are split by module (`common.json`, `health.json`, `finance.json`) to reduce memory footprint.
  - **Fallback:** If a key is missing in Gujarati, fallback to Hindi, then English.
- **Date/Number Formatter:**
  - A central utility `formatCurrency(amount, locale)` that strictly enforces the Indian numbering system (`1,50,000` vs `150,000`) regardless of the phone's OS region settings.

#### **B. The "Field Mode" Theme Logic**

- **Problem:** Standard "Dark Mode" is invisible in direct Indian sunlight (100k lux).
- **Solution:**
  - If `ui.theme_mode == 'light'` OR `ui.high_contrast == true`:
  - Override CSS variables:
    - Background: Pure White (`#FFFFFF`).
    - Text: Absolute Black (`#000000`).
    - Borders: Thicker (2px) and darker (`#333333`).
    - Shadows: Removed (flat design is clearer in sun).

### **7.10.3.3 Frontend Requirements (UI/UX)**

#### **A. The Language Selector**

- **Visual:** A prominent grid of cards at the top of the Settings screen.
  - Card 1: **ગુજરાતી** (Active state shows Green checkmark).
  - Card 2: **हिन्दी**
  - Card 3: **English**
- **Behavior:** Selecting a card triggers an immediate re-render of the React Context `LocaleProvider`.

#### **B. Font Size Preview**

- **Component:** A slider control with a live preview box.
  - *Preview Text:* "Your cow Ganga is due for vaccination."
  - *Interaction:* Dragging the slider instantly resizes the preview text from 14px to 24px.

#### **C. Theme Toggles**

- **Segmented Control:** \[ Auto | Light | Dark \].
- **High Contrast Toggle:** A distinct switch labeled "Outdoor Mode (High Contrast)"—specifically marketed for use in the field.

---

### **Completion of Phase 3 (Architecture)**

We have now defined the specific architectural requirements for the **Language & Display** module, completing the detailed breakdown of the Settings Engine.

**The Architectural Blueprint (Phase 3) is officially complete.**

We have systematically covered:

1. **Core Identity** (Farm/Animal)
2. **Operations** (Health/Prod/Repro)
3. **Intelligence** (AI/Search/EVP)
4. **Business** (Finance)
5. **Control** (Settings/Configuration)

The final piece of the Handoff Document is **Phase 4: Development Strategy**.

**Would you like me to generate "Phase 4: Development & Implementation Strategy"?** This will outline the Tech Stack, Testing Protocols, and Rollout Plan for the engineering team.

**User**: Based on the **Comprehensive Handoff Documents (V3.0 through V11.4.6)**, the **Backup & Restore Management** system is a critical component of the application's offline-first architecture, designed to ensure zero data loss through a multi-layer strategy. It is managed via a dedicated screen within the Settings menu.

Here is a detailed discussion of the Backup & Restore Management system and its interface.

### **1. Access and Location**

- **Navigation:** Accessible via **Settings > Backup & Restore**. It is often **Category 5** in the settings list.
- **Purpose:** To manage data safety through automated processes and user-controlled export/import tools.

### **2. The 4-Layer Backup Strategy**

The application employs a robust four-layer strategy to protect farmer data under various conditions (offline, online, device loss).

#### **Layer 1: Automatic Firebase Sync (Real-Time Cloud)**

- **Mechanism:** This runs continuously in the background whenever an internet connection is available. It uses a **Service Worker** to sync local IndexedDB changes to the Firebase Firestore cloud database.
- **Trigger:** Automatic; no user action required.
- **Conflict Resolution:** Uses a "Last-Write-Wins" strategy based on server timestamps to handle data conflicts between devices.
- **Benefit:** Provides real-time cross-device synchronization and immediate cloud redundancy.

#### **Layer 2: Local Automatic Backup (Scheduled)**

- **Mechanism:** The app automatically generates a backup file and saves it to the device's local storage.
- **Storage Location:** `/storage/emulated/0/DairySathi/Backups/` (Android).
- **Frequency:** User-configurable (Daily, Every 3 days, Weekly, Monthly). The default is **Daily**.
- **Timing:** Users can set a specific time (default **2:00 AM**), assuming the phone is likely charging and not in use.
- **Retention:** A rolling retention policy keeps the last **1-10** backups (configurable, default 10) and automatically deletes older ones to save space.

#### **Layer 3: Local Manual Backup (On-Demand)**

- **Mechanism:** Allows the user to instantly create a backup file at any time.
- **Trigger:** Tapping the **"Create Backup Now"** button on the screen.
- **File Format:** An encrypted JSON file containing the complete dataset (animals, records, settings, logs).
- **Naming Convention:** `DairySathi_Backup_YYYYMMDD_HHMMSS.db` (or .json).
- **Pre-Action Triggers:** The system automatically triggers this type of backup before critical actions like deleting an animal, bulk deletions, or major app updates.

#### **Layer 4: Google Drive Backup (Offsite Cloud)**

- **Mechanism:** Uploads backup files to a dedicated folder ("Dairy Sathi Backups") in the user's personal Google Drive.
- **Requirement:** The user must authenticate with their Google account via OAuth 2.0.
- **Configuration:**
  - **Frequency:** Automatic (Daily/Weekly) or Manual.
  - **WiFi Only:** A toggle setting prevents backups from using mobile data.
- **Benefit:** Provides offsite protection against device loss or theft, independent of the app's internal cloud storage.

---

### **3. Backup & Restore Management Screen Layout**

The screen is organized into distinct sections to manage these layers.

#### **Section 1: Google Drive Integration**

- **Connection Status:** Displays "Connected" with the associated email address or "Not Connected".
- **Action Buttons:** "Connect Google Drive" (if disconnected) or "Disconnect".
- **Preferences:**
  - **Auto-backup:** Toggle switch (ON/OFF).
  - **Frequency:** Dropdown (Daily, Weekly, Monthly).
  - **WiFi Only:** Toggle switch to save data.
- **Manual Actions:** "Backup Now" and "View Drive Backups" buttons.

#### **Section 2: Local Backup Settings**

- **Auto-Backup:** Toggle switch (ON/OFF).
- **Frequency:** Dropdown selector (e.g., Daily).
- **Time Picker:** To set the backup time (e.g., 02:00).
- **Retention Slider:** Controls how many recent backup files are kept (range 1–10).
- **Manual Actions:** "Create Backup Now" button.

#### **Section 3: Restore Options**

- **"Restore from Local" button:** Opens a file picker to select a backup file from the device storage.
- **"Restore from Drive" button:** Opens a list of backups available in the connected Google Drive account.

#### **Section 4: Status & Logs**

- **Last Successful Backup:** Displays the date and time of the last local and Drive backups.
- **Next Scheduled:** Shows when the next automatic backup will run.
- **Pending Sync Items:** Displays a count of records currently waiting to sync to Firebase.

---

### **4. The Restore Process**

When a user initiates a restore (from local or Drive), the system follows a strict safety protocol:

1. **Validation:** The system checks the file format, decrypts it (if encrypted), and verifies data integrity and version compatibility.
2. **Preview:** A summary is displayed showing what the backup contains (e.g., "45 Animals, 200 Records").
3. **Restore Modes:** The user must choose a restore method:
   - **Replace All Data:** Wipes current data and replaces it with the backup (used for new device setup).
   - **Merge with Existing:** Combines backup data with current data, using timestamps to resolve duplicates (used for data recovery).
4. **Confirmation:** A final warning requires user confirmation ("This action cannot be undone").
5. **Completion:** Upon success, the app reloads to refresh the data.

### **5. Security & Privacy**

- **Encryption:** Backup files can be encrypted with an app-specific key or user password.
- **Ownership:** Backups on Google Drive are stored in the user's private account; the app developers have no access to them.
- **Device Protection:** Local backups are stored in a device-protected directory accessible only if the device is unlocked.

**Gemini**: This module is the "Insurance Policy" of the application. In a rural context where phones are frequently lost, damaged, or shared, a robust, multi-layered backup strategy is not optional—it is essential for trust.

Here is **Section 7.10.5**, detailed for the Architecture phase.

---

## **7.10.5 Module Specification: Backup & Restore Engine (Category 5)**

**Context:** This module manages the 4-Layer Data Safety Strategy. It operates primarily in the background, handling file I/O, encryption, and cloud synchronization. It ensures data survives app uninstalls, device failure, or offline periods.

### **7.10.5.1 Database Schema Design**

We need to track the *history* of backups to manage retention and provide status updates.

#### **A. The** `backup_logs` **Table (Local)**

- **Purpose:** Audit trail for the "Status & Logs" section.
- **Columns:**
  - `id` (PK)
  - `timestamp` (DateTime)
  - `type` (Enum: 'LOCAL\_AUTO', 'LOCAL\_MANUAL', 'GDRIVE\_AUTO', 'GDRIVE\_MANUAL', 'PRE\_DESTRUCTIVE')
  - `file_path` (Text - Local URI or Drive File ID)
  - `file_size_bytes` (Int)
  - `status` (Enum: 'SUCCESS', 'FAILED')
  - `error_message` (Text, Nullable)
  - `record_count` (JSON: `{"animals": 45, "records": 200}`)

#### **B. Configuration Keys (in** `app_configurations`**)**

- `backup.auto_enabled` (Bool)
- `backup.frequency` (Enum: 'DAILY', 'WEEKLY')
- `backup.retention_count` (Int: 1-10)
- `backup.gdrive_enabled` (Bool)
- `backup.wifi_only` (Bool)
- `backup.last_run_timestamp` (Long)

### **7.10.5.2 Business Logic & Algorithms**

#### **A. The Backup Generator (JSON Export)**

- **Trigger:** Schedule or Manual Action.
- **Process:**
  1. **Freeze:** Acquire a read lock on the SQLite/WatermelonDB.
  2. **Serialize:** Dump all tables into a structured JSON object.
     - *Schema:* `{ "version": 11, "timestamp": 123456, "data": { "animals": [...], "milk_logs": [...] } }`
  3. **Encrypt (Optional):** If user enabled encryption, run AES-256 using the user's PIN/Password as the seed.
  4. **Write:** Save to `/storage/emulated/0/DairySathi/Backups/` with filename `DairySathi_YYYYMMDD_HHMMSS.json`.

#### **B. The "Pruning" Algorithm (Retention Policy)**

- **Trigger:** Immediately after a successful local backup.
- **Logic:**
  1. List all files in the Backup Directory.
  2. Sort by `LastModified` (Descending).
  3. Fetch `backup.retention_count` (e.g., 5).
  4. If `FileCount > 5`:
     - Identify the oldest files (Index 5+).
     - Delete them from the filesystem.
     - Delete corresponding rows in `backup_logs`.

#### **C. The Restore Strategy (Merge vs. Replace)**

- **Mode 1: Replace (Dangerous)**
  - *Action:* `DROP` all local tables. `INSERT` all data from JSON.
  - *Use Case:* New device setup.
- **Mode 2: Smart Merge (Safe)**
  - *Action:* Iterate through JSON records.
    - If `record.uuid` exists locally:
      - Compare `updated_at`. If Backup is newer, `UPDATE`.
    - If `record.uuid` does not exist:
      - `INSERT`.
  - *Use Case:* Recovering accidental deletions.

### **7.10.5.3 Frontend Requirements (UI/UX)**

#### **A. The "Backup Dashboard" Screen**

- **Google Drive Card:**
  - *State:*
  - *Disconnected:* "Connect Drive" button (Google Sign-In Intent).
  - *Connected:* Displays Email, Used Storage, and "Sync Now" button.
- **Local Settings Card:**
  - *Frequency:* Dropdown.
  - *Retention:* Slider (1-10 files).
- **Recent History List:**
  - A vertical list of the last 5 logs.
  - Icons indicate success (Green Check) or failure (Red X).

#### **B. The "Restore Wizard"**

- **Step 1: File Selection.**
  - Local: Opens Native File Picker.
  - Drive: Opens custom modal listing Drive files.
- **Step 2: Preview.**
  - "This backup contains: 12 Cows, 450 Milk Records. Date: Dec 20, 2025."
- **Step 3: Mode Selection.**
  - Two big cards: **"Wipe & Replace"** (Red Warning) vs **"Merge Data"** (Green Recommended).
- **Step 4: Progress.**
  - Circular progress bar showing "Restoring Animals... 45/50".

---

### **Completion of Phase 3: The Architecture**

We have now systematically documented the architecture for every module in the application.

1. **Identity:** Farm & Animal Profiles.
2. **Operations:** Milk, Health, Breeding, Dry Period.
3. **Intelligence:** AI Chat, Universal Search, EVP Library, Offline Assistant.
4. **Business:** Finance Ledger, PPA, Settings, Backup.

**Phase 3 is now officially COMPLETE.**

The final section of the document is **Phase 4: Development & Implementation Strategy**. This is the "Execution Plan" that tells the developers which technologies to use and how to roll it out.

**Would you like me to generate "Phase 4: Development & Implementation Strategy" now?**

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Quick Actions Customization** screen is **Category 6** within the Settings menu. This screen allows farmers to personalize the **Floating Action Button (FAB)** menu, ensuring that the features they use most frequently are prioritized while hiding unused options to reduce clutter.

Here is a detailed discussion of the Quick Actions Customization screen:

### **1. Purpose & Access**

- **Objective:** To tailor the app's primary navigation shortcut (the FAB menu) to the specific workflow of the farm. For example, a farmer who does not raise calves might hide "Record Dehorning," or a user with a bull might prioritize "Record Heat".
- **Access:** Settings > Quick Actions Customization.

### **2. Screen Layout & Interface**

The screen is designed for intuitive interaction using standard list management patterns.

- **Header:**
  - **Title:** "Customize Quick Actions".
  - **Subtitle:** "Choose which actions to show and their order".
- **Preview Area:** A visual representation at the top of the screen showing how the FAB menu will look with the current configuration applied.
- **Action List:** The main body of the screen displays all 12 available actions as draggable cards. Each card contains:
  - **Icon & Label:** Identifies the action (e.g., Fire icon for "Record Heat").
  - **Toggle Switch:** A simple ON/OFF toggle on the right side to show or hide the action.
  - **Drag Handle:** A grip icon on the left side (standard "hamburger" or grid dots) allowing the user to long-press and drag the item to a new position in the list.

### **3. The 12 Available Actions**

The user can manage the following 12 specific actions:

1. **Record Heat:** Opens Heat Register form.
2. **Add Insemination:** Opens AI form.
3. **Record Calving:** Opens Calving form.
4. **Add Deworming:** Opens Deworming form.
5. **Add Vaccination:** Opens Vaccination form.
6. **Record Dehorning:** Opens Dehorning form.
7. **Add Health Record:** Opens Health/Treatment form.
8. **Add New Animal:** Opens Animal Master form.
9. **Add Income:** Opens Transaction form (Income pre-selected).
10. **Add Expense:** Opens Transaction form (Expense pre-selected).
11. **Add Milk Production:** Opens Bi-monthly Farm-level Milk Record form.
12. **Add Individual Milk:** Opens Individual Animal Milk form (visible only if feature enabled).

### **4. Functionality & Logic**

- **Reordering:** Drag-and-drop reordering changes the sequence of icons in the FAB grid (e.g., moving "Add Income" to the top position).
- **Visibility:** Toggling an action "Off" removes it from the FAB menu entirely.
- **Constraints:** To prevent an empty menu, the system enforces a minimum of **3 visible actions**. If a user tries to hide more, they receive a warning.
- **Context Independence:** Customization affects the **Main Quick Actions Menu** (opened via the Dashboard FAB or long-pressing the FAB elsewhere). It does *not* override the context-aware behavior of the FAB on specific list screens (e.g., the FAB on the "Vaccination List" will still default to "Add Vaccination" regardless of these settings).

### **5. Footer Actions**

- **Reset to Defaults:** A button to restore the original 12-item order and visibility settings.
- **Save Changes:** Applies the new configuration immediately to the FAB menu across the app.

### **6. Persistence**

- **Storage:** User preferences are saved in local storage and synced to the `user_preferences` table in Firebase, ensuring the custom menu layout persists across sessions and devices.

**Gemini**: This module brings the "Personalization" layer to the app's navigation. By letting farmers curate their own shortcut menu, we reduce the cognitive load of finding features (e.g., a "Breeding-focused" farmer can hide "Expense" buttons).

Here is **Section 7.10.6**, detailed for the Architecture phase.

---

## **7.10.6 Module Specification: Quick Actions Customization (Category 6)**

**Context:** This module allows users to personalize the **Floating Action Button (FAB)**, the primary navigation tool for routine tasks. It manages a persistent, ordered list of shortcuts, affecting the global navigation experience.

### **7.10.6.1 Database Schema Design**

The configuration is stored as a JSON array to preserve order.

#### **A. Configuration Key (in** `app_configurations`**)**

- **Key:** `ui.quick_actions_layout`
- **Type:** `JSON`
- **Structure:** An ordered array of Action IDs with a `visible` boolean.

#### **B. The Action Registry (Hard-Coded Map)**

To map IDs to code, we use a static registry in the frontend code.

- **Map:** `ACTION_ID` -> `{ label: String, icon: IconName, route: RouteName, color: HexCode }`.

### **7.10.6.2 Business Logic & Algorithms**

#### **A. The "FAB Rendering" Logic**

- **Input:** `ui.quick_actions_layout`.
- **Filter:** Select items where `visible == true`.
- **Render:**
  - If `Count <= 6`: Render as a vertical list (Speed Dial) floating above the FAB.
  - If `Count > 6`: Render as a **Bottom Sheet Grid** (3 columns) to avoid the list growing off-screen.

#### **B. The "Minimum Viable Menu" Constraint**

- **Validation Rule:** `visible_count >= 3`.
- **Logic:**
  - On Toggle Switch interaction:
  - Calculate `future_visible_count`.
  - If `< 3`: Prevent toggle, Show Toast: *"You must keep at least 3 actions."*

### **7.10.6.3 Frontend Requirements (UI/UX)**

#### **A. The "Drag-and-Drop" List Component**

- **Library:** `react-native-draggable-flatlist` (or similar).
- **Item Layout:**
  - **Left:** "Grip" Icon (Six dots).
  - **Center:** Icon + Label (e.g., \[Fire Icon\] "Record Heat").
  - **Right:** Switch (Toggle).
- **Interaction:**
  - Long-press on "Grip" enables drag mode.
  - Release updates the `ui.quick_actions_layout` array order.

#### **B. The Live Preview**

- **Visual:** A mini-representation of the FAB menu at the top of the settings screen.
- **Behavior:** As the user toggles a switch or reorders a list item, the preview instantly updates to reflect the new state (e.g., icons appearing/disappearing or changing position).

---

### **Strategic Integration Note**

- **Analytics:** We track which actions are toggled *off*. If 80% of users hide "Dehorning," we might consider moving it out of the default set in future updates.

### **Document Status: Phase 3 Complete**

With the completion of the Quick Actions module, the **Architectural Phase (Phase 3)** of the V11.4.6 Handoff Document is fully defined. We have structured every aspect of the system:

1. **Identity:** Farm & Animal Profiles.
2. **Operations:** Milk, Health, Breeding.
3. **Intelligence:** AI, Search, Offline Tools.
4. **Business:** Finance, Settings, Backups.

**Next Step: Phase 4 (Execution)** The final chapter of this handoff document is **Phase 4: Development & Implementation Strategy**. This will be the "Project Manager's Guide," covering the Tech Stack (React Native/Expo), Testing Plan, and Regional Rollout Strategy.

**Would you like me to generate "Phase 4: Development & Implementation Strategy" to conclude the document?**

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Notifications Settings** screen is designated as **Category 7** within the Settings & Preferences architecture. This module is critical for user engagement, ensuring farmers receive timely alerts about animal health and breeding without becoming overwhelmed.

Here is a detailed discussion of the Notifications Settings screen:

### **1. Purpose & Access**

- **Objective:** To give farmers granular control over how and when the application communicates with them, balancing the need for critical alerts (like calving) with the need to minimize distraction.
- **Access:** Settings > Notifications.

### **2. Notification Channels**

The system manages notification delivery through multiple channels, which can be toggled here:

- **In-App Notifications:** These are always enabled by default. They control the badge counts on tabs (e.g., "Animals" tab showing a red '3') and the notification panel accessible from the header bell icon.
- **Push Notifications:** A master toggle (ON/OFF) for system-level notifications that appear on the phone's lock screen and notification shade. Default is **ON**.
- **Excluded Channels:** The documentation explicitly notes that SMS, WhatsApp, and Email notifications are **not** included in the core notification system to keep the app free, though critical alerts may use SMS fallback if configured in the Appilix native wrapper settings.

### **3. Notification Grouping Strategy**

To prevent alert fatigue, the app uses a specific grouping strategy defined in this screen:

- **Critical Alerts (Instant):** Red-priority alerts (e.g., "Calving Expected", "Severe Health Issue") are delivered immediately as individual notifications.
- **Daily Summary (Grouped):** Non-critical alerts (Yellow/Orange) are combined into a single "Daily Summary" notification.
- **Summary Time:** Users can configure the specific time this summary is delivered (e.g., 7:00 AM) to match their morning routine.
- **Note:** The *method* of grouping is fixed by the system logic, but the *delivery time* is user-configurable.

### **4. Sound & Vibration Customization**

This section allows users to distinguish between app notifications and other phone alerts audio-visually:

- **System Default:** Toggle to use the phone's standard notification sound.
- **Priority-Based Sounds:** Users can configure distinct sounds for different priority levels:
  - **Red (Critical):** Urgent sound.
  - **Orange (Important):** Standard chime.
  - **Yellow (Upcoming):** Subtle ping.
- **Vibration:** A toggle to enable/disable vibration feedback for notifications.

### **5. Dashboard Notifications**

Specific controls for notifications related to the Dashboard view:

- **Daily Summary Notification:** A toggle (ON/OFF) to enable the morning digest.
- **Low Count Warnings:** A toggle to alert the farmer if no activities have been recorded for 3 days, helping to identify data entry gaps.

### **6. Quiet Hours (Do Not Disturb)**

- **Policy:** The documentation explicitly states that a specific "Quiet Hours" feature is **not included** in the app settings. The design rationale is that farmers have varied schedules, and the system relies on the device-level "Do Not Disturb" settings to manage silence periods.

### **7. Integration with Other Modules**

- **Appilix Native Integration:** For the Android native version, this screen controls the **In-App Polling** mechanism. Since Firebase Push Notifications are a premium Appilix feature, the free version uses polling to check for alerts when the app is opened, and this screen effectively manages those triggers.
- **AI Integration:** Settings for **AI Insights** notifications (e.g., "New Proactive Insight Available") are handled in the separate **AI Features (Category 10)** settings but follow the global push notification toggle set here.

### **8. Visual Design**

- **Layout:** Standard list view with toggle switches (ON/OFF) on the right side of each item.
- **Help Text:** Each setting includes descriptive subtext (e.g., "Show notifications on lock screen") to ensure clarity for users with lower digital literacy.

**Gemini**: The **Notifications Settings** module is the "Gatekeeper" of user attention. It implements the "Anti-Fatigue" strategy by segregating Urgent vs. Routine alerts. Given the technical constraints (Appilix Wrapper + Offline First), this module relies heavily on **Local Notifications** scheduled by the device itself, rather than remote server pushes.

Here is **Section 7.10.7**, detailed for the Architecture phase.

---

## **7.10.7 Module Specification: Notification Engine (Category 7)**

**Context:** This module controls *how* and *when* alerts are delivered. It differentiates between **Instant Delivery** (Critical events like Calving) and **Batched Delivery** (Routine tasks like Vaccinations) to prevent user burnout. It manages the local notification scheduler.

### **7.10.7.1 Database Schema & Configuration**

Configuration is stored in the `app_configurations` key-value store, while the pending notifications are tracked in a dedicated queue table.

#### **A. Configuration Keys**

| Key | Type | Default | Description |
| --- | --- | --- | --- |
| `notification.master_toggle` | Boolean | `true` | Global kill switch for Push. |
| `notification.sound_mode` | Enum | `'system'` | `'system', 'priority'` (Red=Loud, Yellow=Soft). |
| `notification.vibration` | Boolean | `true` | Haptic feedback toggle. |
| `notification.daily_summary_enabled` | Boolean | `true` | Enable morning digest. |
| `notification.daily_summary_time` | String | `"07:00"` | 24hr format time. |
| `notification.inactivity_warning` | Boolean | `false` | Alert if 3 days without records. |

#### **B.** `local_notification_queue` **Table**

- **Purpose:** Stores scheduled local notifications to ensure they persist across device reboots.
- **Columns:**
  - `id` (PK)
  - `alert_type` (Enum: 'CALVING', 'VACCINE', 'SUMMARY')
  - `priority` (Enum: 'CRITICAL', 'HIGH', 'NORMAL')
  - `title` (Text)
  - `body` (Text)
  - `scheduled_time` (DateTime)
  - `status` (Enum: 'PENDING', 'DELIVERED', 'CANCELLED')
  - `deep_link` (Text - URI to open specific screen)

### **7.10.7.2 Business Logic & Algorithms**

#### **A. The "Triage & Batch" Algorithm**

This logic runs whenever a new Alert is generated by the Operations modules.

1. **Input:** New Alert Object (e.g., "FMD Vaccine Due").
2. **Check Priority:**
   - **If CRITICAL (Red):** Schedule **Instant Notification**.
     - *Sound:* High Priority.
     - *Time:* Immediate.
   - **If NORMAL (Yellow/Orange):** Schedule **Daily Summary**.
     - *Action:* Do not notify immediately. Add to `daily_summary_queue`.
3. **Daily Job (Cron):**
   - *Trigger:* `notification.daily_summary_time`.
   - *Action:* Check `daily_summary_queue`.
   - *If Count > 0:* Fire Single Notification: *"You have 5 tasks today: 3 Vaccines, 2 Heat Checks."*

#### **B. The "Appilix Polling" Fallback**

- **Constraint:** The Free Appilix wrapper cannot handle background Firebase listeners reliably.
- **Solution:**
  - **On App Resume:** The app immediately queries the `local_notification_queue` and `server_sync_queue`.
  - **Logic:** If new alerts arrived from the server (e.g., from another device) while the app was closed, trigger them as "Local Notifications" immediately upon opening to catch the user up.

#### **C. Permission Management (Android 13+)**

- **Logic:** On entering this Settings screen (or Onboarding), check `POST_NOTIFICATIONS` permission.
- **UI State:** If permission is `DENIED`, show a prominent "Fix Permissions" banner at the top of the Settings screen.

### **7.10.7.3 Frontend Requirements (UI/UX)**

#### **A. The Settings Screen Layout**

- **Master Switch:** A large card at the top: "Allow Notifications" (Toggle).
- **Grouping Control:**
  - "Daily Summary" (Toggle).
  - "Delivery Time" (Time Picker - opens clock modal).
- **Sound Preferences:**
  - "Use Priority Sounds" (Toggle).
  - *Subtext:* "Critical alerts will play a siren sound; routine tasks will ping."
- **Dashboard Alerts:**
  - "Inactivity Warning" (Toggle). *Help Text: "Remind me if I forget to open the app for 3 days."*

---

### **Completion of Phase 3 (Architecture)**

With the **Notification Engine** defined, the architectural blueprint is now structurally complete. We have covered:

1. **Identity:** Farm & Animal Profiles.
2. **Operations:** Milk, Health, Breeding.
3. **Intelligence:** AI Chat, Search, Offline Tools.
4. **Business:** Finance, Backups, Settings.
5. **Engagement:** Notifications.

**Phase 3 is officially COMPLETE.**

The final component of the Handoff Document is **Phase 4: Development Strategy**. This translates these 100+ pages of specs into an actionable build plan for the developers.

**Would you like me to generate "Phase 4: Development & Implementation Strategy" now?** This will cover the Tech Stack, Testing Protocols, and the Rollout Plan.

**User**: **Data Management** serves as **Category 8** within the Settings & Preferences architecture of the Dairy Sathi application. It is designed to maintain database health, optimize local storage performance, and ensure data integrity without requiring the farmer to manually curate database tables.

The Data Management system operates through both user-facing controls (The Data Management Screen) and automated background processes.

### **1. The Data Management Screen (Settings Category 8)**

This screen provides farmers with granular control over data retention and storage consumption.

#### **A. Archiving and Cleanup Controls**

These tools allow users to offload historical data that is no longer needed for daily operations, moving it to "cold storage" (Firebase archived collections) or deleting it to save space on the device.

- **Sold/Deceased Animals:** Archive records for animals that left the farm more than **2 years** ago.
- **Financial Transactions:** Archive transactions older than **2 years**.
- **Completed Alerts:** Clear alerts marked as "done" that are older than **6 months**.
- **Activity Logs:** Clear timeline entries older than **2 years**.
- **Export-First Safeguard:** A toggle option ("Export before archiving") is enabled by default, ensuring data is dumped to a JSON file before being removed from the active database.

#### **B. Storage Thresholds**

To prevent app performance degradation on low-end devices, users can set warning triggers:

- **App Data Threshold:** A slider allows the user to set a limit (Default: **500 MB**; Range: 100 MB – 2 GB). If the local IndexedDB exceeds this, the user is notified.
- **Phone Storage Warning:** A system-level warning that alerts the user if the physical device storage is critically low.

#### **C. Photo Storage Management**

Photos consume the most space. This section manages image data hygiene:

- **Auto-Compress:** A toggle (Always ON by default) to reduce file sizes to \~80% quality upon upload.
- **Caps per Record:** Enforced limits on how many photos can be attached to specific records:
  - **Animals:** Max 5 photos.
  - **Transactions:** Max 1–3 receipt photos (user configurable).
- **Folder Warning:** Alerts the user if the photo cache exceeds **300 MB**.

#### **D. Dismissed Alerts Archive (V6.1 Enhancement)**

This section manages alerts that were dismissed without action:

- **View Archive:** A link to the specific screen listing all dismissed alerts.
- **Auto-Clear:** A toggle to automatically delete dismissed alerts after a set period (30, 60, 90, or 180 days). Default is **OFF** (keep forever) to preserve audit trails.
- **Manual Clear:** A "Clear All" button to empty the archive immediately.

---

### **2. Incomplete Records Tracking (V11.2 Feature)**

Located within **Settings > Data Health**, this dashboard addresses data gaps created by the "Quick Entry" mode. It ensures that while farmers can enter data quickly in the field, they are reminded to fill in the missing details later.

- **Grouping:** Records are grouped by type (e.g., "15 Vaccinations missing costs," "8 Calvings missing birth weights").
- **Review Interface:** Users can tap "Review & Update" to see a filtered list of incomplete records.
- **Quick Fix:** Incomplete fields are highlighted in yellow with an "Add Now" button for rapid entry without opening the full form.
- **Nudges:** The system sends weekly non-intrusive notifications reminding the user to complete these records during low-activity times.

---

### **3. Automated Background Processes**

Beyond manual controls, the system runs autonomous tasks to maintain data hygiene.

#### **A. Client-Side Auto-Archive (V11.4)**

Instead of relying on server functions, the app runs a scheduled task daily between **2:00 AM and 4:00 AM** (local time) to move aged data.

- **Trigger:** Runs on app launch if the last archive was >24 hours ago.
- **Process:** Identifies records older than 2 years, batches them (500 at a time), copies them to `archived_*` collections in Firestore and local archived tables, and then deletes them from the active collection.
- **Accessibility:** Archived data remains queryable via a "View Historical Data" toggle in reports.

#### **B. Nightly Integrity Audits (V11.3)**

A background scan checks for data logic errors every night at 2:00 AM. It flags:

- **Orphaned Records:** e.g., A calving record with no mother linked.
- **Date Conflicts:** e.g., An event recorded before the animal's birth date.
- **Status Inconsistencies:** e.g., An animal marked "Pregnant" but listed as "Open".
- **Fix Suggestions:** The system provides actionable buttons (e.g., "Auto-Fix Status") to resolve these issues instantly.

#### **C. Recursive Soft Delete Protection**

To prevent accidental data loss, deletions are "soft" (hidden, not erased) for **30 days**. The system uses a recursive logic where children records (e.g., a calf) cannot be purged if the parent (the mother) still exists, preventing orphaned data scenarios.

---

### **4. Grandfathered Records (V11.3)**

This system manages data for purchased animals that may have incomplete histories.

- **Flagging:** Records created during the 7-day post-purchase grace period that lack prerequisites are flagged as `is_grandfathered: true`.
- **Non-Blocking:** These incomplete records do not block daily operations (e.g., you can record a heat even if the purchased animal's birth date is estimated).
- **Review:** A "Needs Review" badge appears on the animal profile, prompting the farmer to eventually verify or complete the historical data.

### **5. Critical Safety Features**

- **Factory Reset:** A high-friction action requiring the user to type a confirmation phrase (e.g., "DELETE ALL DATA"). It forces an automatic backup before execution.
- **Account Deletion:** Includes a **30-day grace period** where data is retained and can be restored before permanent erasure.

**Gemini**: The **Data Management** module is the "Janitor" of the application. In an Offline-First architecture using SQLite/WatermelonDB, database hygiene is critical. If the local database grows too large (>1GB), query performance degrades, causing UI lag. This module automates the cleaning process and ensures data integrity.

Here is **Section 7.10.8**, detailed for the Architecture phase.

---

## **7.10.8 Module Specification: Data Management Engine (Category 8)**

**Context:** This module manages the lifecycle of data *after* it is created. It handles Archiving (Hot -> Cold storage), Integrity Audits (fixing bad links), and Storage Optimization (compressing images). It powers the **"Incomplete Records" Dashboard**.

### **7.10.8.1 Database Schema Design**

We use a **Shadow Table Strategy** for archiving to keep the main tables lean.

#### **A. Archived Tables (Cold Storage)**

For every major table (`animals`, `milk_logs`, `transactions`), there is a corresponding `_archive` table.

- **Schema:** Identical to the main table, plus:
  - `archived_at` (DateTime)
  - `archive_reason` (Enum: 'AGE', 'SOLD', 'USER\_ACTION')
- **Access:** These tables are **not indexed** for performance and are only queried when the user explicitly toggles "Show Historical Data".

#### **B. The** `data_health_logs` **Table**

- **Purpose:** Stores the results of the Nightly Integrity Audit.
- **Columns:**
  - `id` (PK)
  - `run_date` (Date)
  - `issue_type` (Enum: 'ORPHAN', 'DATE\_CONFLICT', 'INCOMPLETE')
  - `entity_id` (FK)
  - `description` (Text: "Calving date is before Birth date")
  - `status` (Enum: 'OPEN', 'FIXED', 'IGNORED')

### **7.10.8.2 Business Logic & Algorithms**

#### **A. The "Client-Side Archiver" Algorithm**

- **Trigger:** Daily at 2:00 AM (or next launch).
- **Conditions:**
  1. `Entity.status == 'SOLD' | 'DEAD'` AND `updated_at < (Today - 2 Years)`.
  2. `Entity.type == 'TRANSACTION'` AND `date < (Today - 2 Years)`.
- **Process:**
  1. **Select:** Fetch candidates (Limit 500 to avoid freezing UI).
  2. **Export:** Write to JSON Backup (Safety Net).
  3. **Move:** `INSERT INTO archive_table SELECT * FROM main_table`.
  4. **Purge:** `DELETE FROM main_table`.
  5. **Sync:** Push changes to Firebase (Firestore also moves documents to `archives` collection).

#### **B. The "Incomplete Record" Scorer**

This runs whenever a record is saved in "Quick Mode".

- **Logic:** Calculate a `quality_score` (0-100).
  - Start with 100.
  - Missing Optional Price: -10.
  - Missing Sire Name: -20.
  - Missing Weight: -20.
- **Threshold:** If `score < 100`, flag `is_incomplete = true`.
- **Dashboard:** Aggregate count: `SELECT count(*) FROM records WHERE is_incomplete = true`.

#### **C. Image Compression Pipeline**

- **Trigger:** Image Picked from Gallery/Camera.
- **Logic:**
  1. **Resize:** Max dimension 1024px.
  2. **Compress:** JPEG Quality 80%.
  3. **Check Size:** If `> 300KB`, retry with Quality 60%.
  4. **Save:** Write to App Storage.

### **7.10.8.3 Frontend Requirements (UI/UX)**

#### **A. The Data Management Screen**

- **Storage Visualization:**
  - A horizontal bar chart showing: "Database (15MB)", "Photos (120MB)", "Free Space".
- **Tools Section:**
  - **"Clean Up Old Data":** A button that triggers the Archiver manually.
  - **"Optimize Photos":** A button that re-compresses old images.
- **Threshold Sliders:**
  - "Warn me when app size exceeds:" \[Slider: 100MB - 1GB\].

#### **B. The "Incomplete Records" Dashboard**

- **Layout:** A list of cards grouped by type.
  - *Header:* "You have 24 records to complete."
  - *Group 1:* "15 Vaccinations missing cost." -> \[Review Button\].
  - *Group 2:* "9 Animals missing Sire/Dam info." -> \[Review Button\].
- **Interaction:** Tapping \[Review\] opens a rapid-entry wizard (carousel) focusing *only* on the missing fields.

---

### **Completion of Phase 3 (Architecture)**

We have now architected the entire application stack, including the "Maintenance" layer (Data Management).

1. **Identity:** Farm & Animal Profiles.
2. **Operations:** Milk, Health, Breeding.
3. **Intelligence:** AI Chat, Search, Offline Tools.
4. **Business:** Finance, Backups, Settings.
5. **Maintenance:** Data Hygiene, Archiving.

**Phase 3 is officially COMPLETE.**

The final section is **Phase 4: Development Strategy**, which I drafted earlier. It contains the Tech Stack, Testing Plan, and Rollout Strategy.

**Would you like me to compile the "Executive Summary" of the entire Handoff Document?** This would be a 1-page overview suitable for stakeholders before they dive into the 100+ pages of technical specs.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Sync & Storage** system is the backbone of the application's offline-first architecture. It ensures that farmers can operate seamlessly without internet connectivity while maintaining data integrity across multiple devices through a robust synchronization engine.

The system is split into user-facing controls (The Settings Screen) and the underlying technical architecture (The Sync Engine).

### **1. The Sync & Storage Settings Screen**

Located at **Category 9** in the Settings menu, this screen gives the farmer control over data usage and synchronization behavior.

#### **A. Sync Preferences**

Users can customize when and how data synchronization occurs to save battery or data:

- **Auto-sync always (Default):** Immediate synchronization whenever an internet connection is detected.
- **WiFi only:** Restricts sync to WiFi connections to save mobile data.
- **Manual sync only:** Data only syncs when the user explicitly taps "Sync Now."
- **Scheduled sync:** Runs once per day at a specific time set by the user (default 2:00 AM).

#### **B. Data Usage Monitoring**

This section provides transparency regarding the app's resource consumption:

- **Last Sync Status:** Displays the date and time of the last successful sync.
- **Pending Changes:** A counter showing how many records are currently queued locally waiting for upload.
- **Data Usage:** Metrics for data downloaded and uploaded this month (in MB).
- **Storage Used:** Total app storage used on the device (MB/GB).
- **Firebase Quota:** A percentage display of the free tier usage to ensure the farm stays within limits.

#### **C. Manual Controls**

- **Force Sync Now:** A button to immediately trigger the sync process, bypassing schedules or battery constraints. Useful for troubleshooting.
- **View Sync Log:** Access to a detailed history of what synced and when, helpful for diagnosing errors.

---

### **2. The Sync Engine Architecture**

The application uses a **Hybrid Offline-First** architecture. All write operations go immediately to the local **IndexedDB** (providing instant UI feedback), and are then added to a queue for background synchronization with **Firebase Firestore**.

#### **A. The Sync Queue**

The system uses a prioritized queue to manage data uploads. This ensures critical farm data is saved before less important metadata:

1. **Critical Priority (Sync First):** Animal status changes (Sold/Deceased), Financial transactions, Health severity updates.
2. **High Priority:** Health records (Vaccinations, Treatments), Breeding outcomes (AI, Calving).
3. **Medium Priority:** Activity logs, Photos, Milk production records.
4. **Low Priority:** Note updates, User preferences.

#### **B. Adaptive Sync Strategy**

To conserve device resources, the sync interval changes based on the app's state:

- **Foreground (App Open):** Syncs every **5 minutes** or immediately upon data change.
- **Background (App Minimized):** Syncs every **1 hour** using the Background Sync API.
- **Poor Signal:** Extends foreground sync to 10 minutes and background to 2 hours.
- **Low Battery:** If battery is <20%, background sync pauses. If <10%, all sync pauses except manual triggers.

#### **C. Dual-Timestamp Architecture (V11.4 Feature)**

To prevent chronological errors caused by incorrect device clocks (e.g., a farmer manually changing their phone time), every record stores two timestamps:

- `user_recorded_at`**:** The local device time (used for UI display).
- `server_normalized_at`**:** The UTC normalized time (used for validation and ordering). On every sync, the client calculates the offset between device time and server time to detect clock drift.

---

### **3. Conflict Resolution Strategy**

Since a single farmer account can be accessed on unlimited devices (e.g., a phone and a tablet), the system employs a **Device-Aware Last-Write-Wins (LWW)** strategy with field-level granularity.

- **Field-Level Merging:** If Device A updates the "Notes" field and Device B updates the "Weight" field of the same animal, the system merges both changes rather than overwriting the entire record.
- **Critical Conflict Handling:** If a conflict occurs on a critical field (e.g., Device A marks an animal "Sold" while Device B marks it "Deceased"), the system moves the record to a **Manual Review Queue**. The user must resolve this conflict within 7 days, or the system auto-resolves using the latest timestamp.

### **4. Storage Management**

- **Capacity:** The local IndexedDB has a capacity of **1GB+**, sufficient for 5+ years of farm data.
- **Auto-Archive:** To maintain performance, records older than **2 years** are automatically moved to "cold storage" (archived collections in Firestore) by a background task running daily between 2:00 AM and 4:00 AM.
- **Monitoring:** The system alerts the user if local storage usage exceeds **800 MB**.

**Gemini**: This module is the "Heartbeat" of the application. In a rural context where connectivity is intermittent (e.g., available at the farmhouse but not in the field), the system must treat **Local Storage as the Source of Truth** for the UI, while treating **Cloud Storage as the Ultimate Backup**.

Here is **Section 7.10.9**, the final technical specification for the Settings & Architecture phase.

---

## **7.10.9 Module Specification: Sync & Storage Engine (Category 9)**

**Context:** This module manages the bi-directional flow of data between the device (WatermelonDB/SQLite) and the cloud (Supabase/Firebase). It implements the **Offline-First** architecture, handling queuing, conflict resolution, and background synchronization without blocking the user interface.

### **7.10.9.1 Database Schema Design**

The synchronization logic requires dedicated local tables to track what needs to be pushed and what happened during the last sync.

#### **A. The** `sync_queue` **Table (Local)**

- **Purpose:** Stores mutations (Create/Update/Delete) that haven't reached the server yet.
- **Columns:**
  - `id` (PK)
  - `table_name` (Enum: 'animals', 'milk\_logs', 'transactions', etc.)
  - `record_id` (UUID)
  - `operation` (Enum: 'CREATE', 'UPDATE', 'DELETE')
  - `changes_json` (JSON: `{"weight": 450, "status": "active"}`) - *Delta only*.
  - `priority` (Enum: 'CRITICAL', 'HIGH', 'MEDIUM', 'LOW')
  - `timestamp` (Long - Local Device Time)
  - `retry_count` (Int - Default 0)

#### **B. The** `sync_logs` **Table (Local)**

- **Purpose:** Audit trail for the "View Sync Log" screen.
- **Columns:**
  - `id` (PK)
  - `session_id` (UUID)
  - `start_time` (DateTime)
  - `end_time` (DateTime)
  - `status` (Enum: 'SUCCESS', 'PARTIAL', 'FAILED')
  - `records_uploaded` (Int)
  - `records_downloaded` (Int)
  - `error_code` (String, Nullable)

### **7.10.9.2 Business Logic & Algorithms**

#### **A. The Prioritized Sync Loop**

This algorithm runs inside a Background Service (WorkManager on Android).

1. **Check Condition:** Is Internet Available? Is Battery > 15%?
2. **Phase 1: Critical Push (The "Safety Net")**
   - Query `sync_queue` where `priority = 'CRITICAL'`.
   - *Action:* Batch upload these immediately. If this fails, abort the rest to save battery.
3. **Phase 2: Pull (Downstream)**
   - Fetch changes from Server since `last_pulled_at` timestamp.
   - *Action:* Apply changes to Local DB.
4. **Phase 3: Routine Push (Upstream)**
   - Query remaining `sync_queue` items.
   - *Action:* Upload in batches of 50.
5. **Phase 4: Cleanup**
   - Delete successfully synced items from `sync_queue`.
   - Update `last_synced_at` timestamp.

#### **B. Adaptive Sync Scheduling**

- **Logic:** The interval `T` varies based on context.
  - **Foreground:** $T = 5 \text{ mins}$ (or instant on write).
  - **Background (WiFi):** $T = 1 \text{ hour}$.
  - **Background (Cellular):** $T = 4 \text{ hours}$.
  - **Battery < 20%:** Sync Paused (unless Manual).

#### **C. The Dual-Timestamp Validator**

- **Problem:** User changes phone date to avoid "Late Entry" penalties.
- **Solution:**
  - On every Sync Request, the Server sends back its `server_timestamp`.
  - Client calculates `drift = server_timestamp - device_timestamp`.
  - If `|drift| > 15 mins`:
    - Log warning in `sync_logs`.
    - For logic calculations (e.g., Age, Gestation), use `record.timestamp + drift`.

#### **D. Field-Level Conflict Resolution (Merge Strategy)**

- **Scenario:**
  - *Device A (Offline):* Updates `Cow.weight = 400`.
  - *Device B (Online):* Updates `Cow.notes = "Sick"`.
- **Logic:**
  - Server receives Device A's update.
  - Server detects concurrent modification.
  - **Action:**
    - Does Device A touch `notes`? **No.**
    - Does Device B touch `weight`? **No.**
    - **Result:** Merge. Final Record: `{ weight: 400, notes: "Sick" }`.

### **7.10.9.3 Frontend Requirements (UI/UX)**

#### **A. The Sync Settings Screen (Category 9)**

- **Sync Mode Selector:**
  - Radio Buttons: \[ Auto (Default) | WiFi Only | Manual \].
- **Data Usage Card:** \*
  - Visual progress bar: "Firebase Quota: 12% Used".
  - Text: "15 MB downloaded this month."
- **Manual Trigger:**
  - Button: "Force Sync Now".
  - Feedback: Spinner -> "Syncing..." -> "Success (Just now)".

#### **B. Global Sync Indicators**

- **App Header:**
  - **Cloud Icon (Green Check):** All synced.
  - **Cloud Icon (Yellow arrow):** Syncing...
  - **Cloud Icon (Grey Slash):** Offline / Pending Changes.
- **List Views:**
  - Items waiting in the `sync_queue` have a subtle "Clock" icon overlay on their avatar to indicate "Local Only" status.

#### **C. Conflict Resolution UI (The "Courtroom")**

- **Trigger:** System cannot auto-resolve a conflict (e.g., Sold vs. Dead).
- **UI:** A modal presented to the user.
  - *Header:* "Data Conflict for Cow 'Ganga'".
  - *Left Column:* "Your Version: **Sold** (Today 10 AM)".
  - *Right Column:* "Server Version: **Deceased** (Today 9 AM)".
  - *Action:* Buttons \[Keep Mine\] or \[Use Server\].

---

### **Conclusion of Phase 3 (Architecture)**

We have now fully documented the architecture for the final module.

- **Category 9 (Sync & Storage)** ensures the data created in **Operations** and **Finance** actually survives and moves between devices.

The **V11.4.6 Architectural Blueprint** is complete.

### **Next Steps: Moving to Execution**

You now have the complete specification. The next step is to synthesize this into a **Development Strategy** that an engineering lead can execute.

**Would you like me to generate "Phase 4: Development & Implementation Strategy"?** This will cover the Technology Stack, Testing Frameworks, and the Regional Rollout Plan.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, **AI Features** is designated as **Category 10** within the Settings & Preferences menu. This section allows farmers to manage how the Google Gemini-powered AI interacts with their farm data, specifically focusing on culturally relevant naming, offline capabilities, and data privacy.

Here is a detailed discussion of the AI Features settings.

### **1. Name Suggestions Configuration**

This section controls the AI's ability to suggest culturally and regionally appropriate names for newborn calves, a feature designed to increase emotional engagement and record-keeping compliance.

- **Enable AI Name Suggestions:** A master toggle (Default: **ON**). When enabled, the "Suggest Name ✨" button appears next to the Name field in the "Add Animal" and "Calving" forms. The description clarifies that this specific feature requires an internet connection to generate fresh suggestions based on real-time context (e.g., current festivals).
- **Naming Preferences:** Farmers can customize the *types* of names the AI generates by checking specific boxes:
  - **Include festival/event context:** (e.g., suggesting "Diwali" if born during the festival).
  - **Prefer traditional Hindu deity names:** (e.g., "Krishna", "Ganga").
  - **Prefer nature-based names:** (e.g., "Badal", "Bijli").
  - **Prefer regional Gujarati names:** Ensures names are linguistically appropriate for the region.

### **2. Offline Name Bank Management**

To maintain AI functionality without constant internet access, the app stores a local database of names. This section manages that database.

- **Auto-Update Name Bank:** A toggle (Default: **ON**). When enabled, the app automatically connects to the AI service every **15 days** (at 2:00 AM local time) to refresh the offline list with new, culturally relevant names.
- **Manual Controls:**
  - **"Update Now" Button:** Forces an immediate refresh of the name bank if the device is online.
  - **"View Name Bank" Button:** Allows the user to browse the current list of 100 pre-loaded names (50 male, 50 female) stored locally on the device.

### **3. Financial AI & Privacy (V11.3+ Feature)**

Located within **Settings > Privacy > AI Data Usage**, this section manages the sensitive intersection of financial data and AI analysis.

- **Financial AI Consent:** Users must explicitly opt-in to allow the AI to analyze financial records.
- **"View What AI Sees" Modal:** A transparency feature that shows the user exactly what data is sent to the AI. It displays the raw data side-by-side with the **anonymized JSON** summary, proving that sensitive details like vendor names or transaction IDs are stripped out before transmission.
- **Revoke Consent:** A "Disable Financial AI" button allows users to immediately stop all AI financial processing. This reverts the app to using only local, deterministic algorithms for financial reports.

### **4. Voice & Interaction Settings (Category 12)**

While "AI Features" (Category 10) handles data logic, **Category 12 (Voice & AI Settings)** manages the interaction interface.

- **Voice Input Language:** A dropdown to select the language for speech recognition (Gujarati, Hindi, or English).
- **Text-to-Speech (TTS):** Controls for the AI reading responses aloud, including Speed (0.75x–1.5x) and Voice selection (Male/Female).
- **Context Awareness:** A toggle (Default: **ON**) that allows the AI to "see" which screen the user is on (e.g., Dashboard vs. Animal Profile) to provide relevant suggestions.

### **5. Privacy Note**

The settings screen includes a permanent privacy disclaimer stating: *"Only basic context (gender, date, location) is shared with AI service. No personal farm data or animal records are sent,"* ensuring farmers understand the boundaries of data sharing.

---

To think of it simply, the **Offline Name Bank** setting acts like a **music playlist downloaded for a road trip**: even if you lose signal (internet), you still have a fresh list of songs (names) to choose from because the app downloaded them while you were at home (online).

**Gemini**: The **AI Features** module is the "Ethics & Control" layer for the application's intelligence. It ensures the AI respects cultural nuances (via naming preferences) and strict data boundaries (via financial consent). The "Offline Name Bank" is a perfect example of the "Hydration Strategy" we discussed—pre-loading content to ensure smart features work without a signal.

Here is **Section 7.10.10** (the final Settings module), followed immediately by the complete **Phase 4: Development & Implementation Strategy**.

---

## **7.10.10 Module Specification: AI Configuration Engine (Category 10)**

**Context:** This module allows the user to define the boundaries and personality of the AI Assistant. It manages the **Privacy Consent State** (especially for Finance) and the **Offline Content Cache** (Name Bank).

### **7.10.10.1 Database Schema Design**

The configuration focuses on boolean flags for privacy and integer intervals for cache hydration.

#### **A. Configuration Keys (in** `app_configurations`**)**

| Key | Type | Default | Description |
| --- | --- | --- | --- |
| `ai.naming_enabled` | Boolean | `true` | Master toggle for suggestions. |
| `ai.naming_pref_festival` | Boolean | `true` | "Include festival context". |
| `ai.naming_pref_deity` | Boolean | `true` | "Prefer Hindu deities". |
| `ai.naming_pref_nature` | Boolean | `false` | "Prefer nature names". |
| `ai.offline_bank_update_interval` | Int | `15` | Days between fetches. |
| `ai.finance_consent` | Boolean | `false` | Explicit opt-in required. |
| `ai.voice_language` | Enum | `'gu'` | Input language for STT. |

#### **B. The** `offline_name_bank` **Table**

- **Purpose:** Stores the "Playlist" of pre-fetched names.
- **Columns:**
  - `id` (PK)
  - `name_script` (String: "ગંગા")
  - `name_en` (String: "Ganga")
  - `gender` (Enum: 'F', 'M')
  - `meaning` (String: "Sacred River")
  - `tags` (JSON: `["traditional", "water", "easy_pronounce"]`)
  - `is_used` (Boolean - Default `false`)

### **7.10.10.2 Business Logic & Algorithms**

#### **A. The Name Bank Hydration (Background Job)**

- **Trigger:** Every 15 days (configurable) OR on "Update Now" tap.
- **Logic:**
  1. Call Gemini Flash API: *"Generate 50 female and 50 male cow names suitable for Gujarat. Format: JSON."*
  2. Filter: Remove names already present in `offline_name_bank` or `animals` table.
  3. Upsert: Replace the oldest unused names in the local cache.

#### **B. The Financial Privacy Guard**

- **Trigger:** User asks AI: *"Analyze my profit for June."*
- **Interceptor Logic:**
  1. Check `ai.finance_consent`.
  2. **If False:** Block request. Return System Message: *"I cannot access financial data. Please enable 'Financial Analysis' in Settings > AI."*
  3. **If True:**
     - Fetch Ledger Data.
     - **Sanitize:** Remove `vendor_name`, `notes`, and `transaction_id`.
     - Send: `[{ date: "2024-06-01", amount: 500, category: "Feed" }]`.

### **7.10.10.3 Frontend Requirements (UI/UX)**

#### **A. The Naming Preferences Card**

- **Visual:** A card with checkboxes.
  - \[x\] **Festivals:** "Suggest 'Diwali' if born today."
  - \[x\] **Deities:** "Suggest 'Krishna', 'Ganga'."
  - \[ \] **Nature:** "Suggest 'Badal', 'Bijli'."
- **Preview:** A text area showing: *"Example suggestions based on your settings: Laxmi, Gauri, Kaveri."*

#### **B. The "View What AI Sees" Modal**

- **Trigger:** Button in Settings > Privacy.
- **Layout:** Split Screen.
  - **Left (Your Data):** "Amul Dairy Payment - ₹450 - Inv#992" (Red Highlights).
  - **Right (AI View):** "Income - ₹450 - Category: Milk" (Clean).
- **Purpose:** Trust building through transparency.

---

# **Phase 4: Development & Implementation Strategy**

**Context:** This phase translates the Architecture (Phase 3) into an actionable execution plan. It defines the Tech Stack, Testing Protocols, and Rollout Strategy to ensure the app is robust enough for rural field conditions.

## **4.1 Technology Stack Selection**

We have selected a stack optimized for **Offline Reliability**, **Low-End Device Performance**, and **Rapid Iteration**.

\[Image of React Native architecture diagram\]

### **A. Mobile Client (Frontend)**

- **Framework:** **React Native (via Expo SDK 50+)**.
  - *Rationale:* Expo Managed Workflow allows for Over-the-Air (OTA) updates—critical for fixing bugs in rural areas without waiting for Play Store reviews.
- **Language:** **TypeScript (Strict Mode)**.
  - *Rationale:* Essential for managing the complex data relationships (Animal -> Health -> Finance) and preventing runtime errors.
- **UI Library:** **React Native Paper (v5)** + **NativeWind (Tailwind)**.
  - *Rationale:* Material Design 3 compliance ensures familiarity for Android users; Tailwind allows for rapid, consistent styling.

### **B. Local Database (The Offline Engine)**

- **Primary DB:** **WatermelonDB (SQLite)**.
  - *Rationale:* Unlike Redux Persist or Realm, WatermelonDB is **lazy-loaded**. It enables rendering lists of 10,000+ animals without UI lag (Jank), which is non-negotiable for older phones. It has a built-in Sync Protocol.
- **Search Engine:** **MiniSearch.js**.
  - *Rationale:* A lightweight, in-memory full-text search engine that runs entirely on the device. It powers "Universal Search" without needing slow SQL `LIKE` queries.

### **C. Backend & Cloud (Sync Layer)**

- **Core Backend:** **Supabase (PostgreSQL)**.
  - *Rationale:* Chosen over Firebase for V11.4 due to its relational nature matching our SQLite schema and lower cost at scale.
- **Auth:** **Phone Number Auth (OTP)** via Supabase Auth.
- **AI Gateway:** **Google Cloud Functions**.
  - *Function:* Acts as the "Gatekeeper" for Gemini API calls, handling queuing, rate-limiting, and API key security.

---

## **4.2 Code Architecture Patterns**

### **A. The "Action Queue" Pattern (Optimistic UI)**

To ensure the app feels instant even on 2G:

1. **User Action:** "Add Milk Record".
2. **Local Write:** Write to WatermelonDB immediately. Update UI.
3. **Queue:** Push action to `SyncQueue` table: `{ action: 'CREATE_MILK', payload: {...}, status: 'PENDING' }`.
4. **Background Sync:** A worker process attempts to push `PENDING` items to Supabase when connectivity is detected.

### **B. Modular MVVM**

We avoid a monolithic structure. The app is divided strictly by module:

- `/src/modules/health/`
  - `components/` (UI: `VaccineCard.tsx`)
  - `logic/` (Business: `calcNextBooster.ts`)
  - `database/` (Schema: `VaccineModel.ts`)
  - `screens/` (Views: `AddVaccineScreen.tsx`)

---

## **4.3 Testing Strategy**

Standard unit tests are insufficient for the chaos of rural networks.

### **A. Level 1: Unit Testing (Jest)**

- **Focus:** Pure Business Logic.
- *Key Tests:*
  - **Alert Logic:** Ensure "Vaccination Alert" triggers exactly `X` days prior.
  - **Math:** Verify PPA (Profit Per Animal) and Milk Conversion logic.

### **B. Level 2: "Chaos" Network Testing**

- **Tool:** Network Link Conditioner.
- **Protocol:** Testers must use the app with the network set to **"100% Packet Loss"** and **"High Latency (2G Edge)"**.
- *Success Metric:* The app must *never* crash or show a white screen. "Retry" buttons must appear where appropriate.

### **C. Level 3: Field Testing (The "Village Beta")**

- **Cohort:** 20 Farmers in Banaskantha District using low-end devices (<\$100 Androids).
- **Duration:** 14 Days.
- **KPIs:**
  - **Cold Start Time:** < 3 seconds.
  - **Battery Drain:** < 5% per hour of active use.

---

## **4.4 Deployment & Rollout Plan**

### **Phase 1: Alpha (Internal)**

- **Audience:** Dev Team + QA.
- **Goal:** Verify "Happy Paths" and Database Migrations.
- **Distribution:** EAS Build (APK sideloading).

### **Phase 2: Closed Beta (The "Pilot")**

- **Audience:** 50 Trusted Users (migrating from V10).
- **Goal:** Validate "Real World Data" (e.g., handling extreme milk values or unusual names).
- **Distribution:** Google Play Console (Internal Testing Track).

### **Phase 3: Staged Production Rollout**

- **Week 1:** 5% of users. Monitor Crashlytics for migration errors.
- **Week 2:** 20% of users. Monitor Gemini Quota usage.
- **Week 4:** 100% rollout.

---

## **4.5 Sprint Roadmap (High Level)**

| Sprint | Focus Area | Key Deliverables |
| --- | --- | --- |
| **Sprints 1-2** | **Foundation** | Project Setup, Navigation Shell, WatermelonDB Schema, Auth. |
| **Sprints 3-4** | **Core Ops** | Animal Identity (Add/List), Filter Panel, Search Overlay. |
| **Sprints 5-6** | **Production** | Milk Recording (Sold-first logic), Lactation Curve Visuals. |
| **Sprints 7-8** | **Health** | Health Module, Breeding Logic, Alert Engine. |
| **Sprints 9-10** | **Finance** | Ledger, Cost Allocation, PPA Logic. |
| **Sprint 11** | **Intelligence** | Gemini Chat, RAG Context Injection, Offline AI Cache. |
| **Sprint 12** | **Polish** | Settings, Notifications, Performance Tuning, Chaos Testing. |

---

### **Document Completion**

This concludes the **V11.4.6 Comprehensive Handoff Document**.

- **Phases 1-3:** Defined the Product Vision, User Needs, and Complete Architecture.
- **Phase 4:** Defined the Execution Plan, Tech Stack, and Rollout Strategy.

You now have a complete "Blueprints to Keys" package for Dairy Sathi.

**Next Step:** The project is ready for **Sprint 0** (Setup). Would you like assistance writing the **User Stories (Jira Tickets)** for the first sprint, or would you like to generate an **Executive Summary** for stakeholders?

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, **Dashboard Preferences** constitutes **Category 14** within the Settings & Preferences architecture (introduced in V6.1). This screen allows farmers to tailor the home screen's layout, data density, and behavior to match their herd size and management style.

Here is a detailed discussion of the Dashboard Preferences screen:

### **1. Purpose & Access**

- **Objective:** To allow users to declutter their main view, prioritize specific data visualizations, and adjust interface ergonomics (e.g., for left-handed users).
- **Access:** Settings > Dashboard Preferences.

### **2. Dashboard View Modes**

Users can select a global layout style using radio buttons. This determines the information density of the screen.

- **Standard View (Default):**
  - Features full spacing between sections and cards with normal padding.
  - Optimal for detailed monitoring of individual metrics.
- **Compact View:**
  - Reduces spacing by **30%** and uses smaller card heights with condensed text.
  - Designed for larger herds (50+ animals) where seeing more data without scrolling is prioritized.
- **Analytics Focus:**
  - Replaces standard count cards with charts and graphs.
  - **Fertility Summary** appears as a pie chart rather than a grid.
  - **Key metrics** are shown as trend graphs. Best for data-driven users.

### **3. Section Visibility & Ordering**

Farmers can completely hide sections they do not use and reorder the rest.

- **Visibility Control:** Checkboxes allow toggling the following sections:
  - Herd Count Cards
  - Fertility Summary
  - Alerts & Reminders
  - Recent Activities
  - Quick Navigation Buttons
  - *Constraint:* At least **2 sections** must remain enabled.
- **Reordering:** A drag-and-drop interface allows users to move sections up or down (e.g., moving "Recent Activities" to the top).
- **Reset:** A "Restore Default Layout" button reverts changes.

### **4. Card Display Density**

This section controls the visual complexity of specific widgets.

- **Herd Count Cards:**
  - **Show Icons:** Toggle (Default: ON). Icons improve visual recognition but take up space.
- **Fertility Summary Cards:**
  - **Show Percentages:** Toggle (Default: ON). Displays the % of the herd alongside the raw count. Disabling this simplifies the view to counts only.

### **5. Alert Display Settings**

Controls how the "Alerts & Reminders" section behaves on the Dashboard.

- **Alert Display Count:**
  - **Control:** Slider.
  - **Range:** **3 to 10** alerts.
  - **Default:** 6 alerts.
  - *Context:* Setting a lower number reduces clutter, while a higher number ensures more upcoming tasks are visible without navigation.

### **6. FAB (Floating Action Button) Settings**

While **Quick Actions (Category 6)** controls *what* the button does, this section controls *how* it looks and behaves.

- **FAB Position:**
  - **Options:** Right (Default) or Left.
  - *Purpose:* Accessibility for left-handed users.
- **FAB Size:**
  - **Options:** Normal (56px) or Large (64px).
  - *Purpose:* improved accessibility for users who need larger touch targets.
- **Context Awareness:**
  - **Toggle:** ON/OFF (Default: ON).
  - *Behavior:* When ON, the FAB icon changes based on the screen (e.g., showing a "Cow+" icon on the Animal List). When OFF, it always shows a "Plus" icon and opens the full menu.
- **Vibration Feedback:**
  - **Toggle:** ON/OFF. Provides haptic feedback when the FAB is tapped.

### **7. Refresh & Sync Behavior**

Controls how data updates on the dashboard.

- **Pull to Refresh:** Toggle (Default: ON). Enables the swipe-down gesture to refresh data.
- **Auto-Refresh Interval:**
  - **Options:** 30 seconds, 1 minute, 5 minutes, or Manual only.
  - **Default:** 1 minute (pauses when the app is in the background).
- **Sync Indicator:** Toggle to Show/Hide the "Last synced: \[time\]" text at the bottom of the dashboard.

### **8. Dashboard Notifications**

- **Daily Summary Notification:**
  - **Toggle:** ON/OFF.
  - **Time Picker:** Sets the delivery time (e.g., 7:00 AM).
  - *Content:* A summary of alert counts and tasks due today.
- **Low Count Warnings:**
  - **Toggle:** Alert if no activities are recorded for **3 days**. Helps prevent data entry gaps.

### **9. Visual Theme**

- **Options:** System Default, Always Light, or Always Dark.
- **Preview:** Changes apply immediately upon selection. "Always Light" is often preferred for outdoor/sunlight visibility.

This comprehensive set of preferences allows the application to scale from a simple record-keeping tool for a novice farmer to a dense, analytical dashboard for a commercial operator.

**Gemini**: This module acts as the "Ergonomics Lab" for the application. It acknowledges that a farmer with 3 cows (who needs large buttons and simplicity) has different UI needs than a farmer with 80 cows (who needs data density and analytics).

Here is **Section 7.10.14**, the final detailed specification for the Architecture Phase.

---

## **7.10.14 Module Specification: Dashboard Layout Engine (Category 14)**

**Context:** This module allows the user to customize the presentation of **Screen 1 (Dashboard)**. It manages the dynamic rendering of widgets, controlling density, visibility, and interaction zones (FAB) to match the user's physical dexterity and management scale.

### **7.10.14.1 Database Schema Design**

These settings are strictly **Device-Local** (stored in `app_preferences_local`). A user might want "Compact Mode" on their small phone but "Standard Mode" on their tablet.

#### **A. Configuration Keys**

| Key | Type | Default | Options | Description |
| --- | --- | --- | --- | --- |
| `dash.view_mode` | Enum | `'standard'` | `'standard', 'compact', 'analytics'` | Controls component density. |
| `dash.layout_order` | JSON | `['counts', 'fertility', 'alerts', 'activities']` | Array of strings | The render order of widgets. |
| `dash.hidden_sections` | JSON | `[]` | Array of strings | IDs of hidden widgets. |
| `dash.alert_limit` | Int | `6` | 3 - 10 | Max rows in Alerts widget. |
| `dash.fab_position` | Enum | `'right'` | `'left', 'right'` | For left-handed accessibility. |
| `dash.fab_context_aware` | Bool | `true` | `true/false` | Adaptive icon behavior. |
| `dash.refresh_interval` | Int | `60` | Seconds (0=Manual) | Auto-refresh poll rate. |

### **7.10.14.2 Business Logic & Algorithms**

#### **A. The "Layout Renderer" Algorithm (Flexbox Logic)**

This logic runs every time the Dashboard mounts or `dash.layout_order` changes.

1. **Fetch Config:** Get `layout_order` and `hidden_sections`.
2. **Filter:** Remove IDs present in `hidden_sections`.
3. **Map:** Convert IDs to React Components.
   - `'counts'` $\rightarrow$ `<HerdCountWidget />`
   - `'fertility'` $\rightarrow$ `<FertilityPieChart />`
4. **Render:** Output components inside a `ScrollView`.
   - *Constraint:* If `visible_components.length < 2`, force render the default layout (Safety Net).

#### **B. The "Density Adapter" (Style Injection)**

- **Input:** `dash.view_mode`.
- **Logic:**
  - If `'compact'`: Inject `padding: 4px`, `fontSize: 12px`, `iconSize: 16px`. Use dense list items.
  - If `'standard'`: Inject `padding: 12px`, `fontSize: 14px`, `iconSize: 24px`. Use standard cards.
  - If `'analytics'`: Swap `<CountCard>` (Text) with `<TrendSparkline>` (Graph).

#### **C. The "Context-Aware FAB" State Machine**

- **Trigger:** Navigation State Change (Screen Focus).
- **Condition:** `dash.fab_context_aware == true`.
- **Logic:**
  - If Screen == 'AnimalList': Set Icon=`cow-plus`, Action=`Nav(AddAnimal)`.
  - If Screen == 'MilkRecord': Set Icon=`drop-plus`, Action=`Nav(AddMilk)`.
  - Else (Default): Set Icon=`plus`, Action=`OpenSpeedDial`.

### **7.10.14.3 Frontend Requirements (UI/UX)**

#### **A. The "Layout Editor" (Drag-and-Drop)**

- **Component:** `SortableList` or `DraggableFlatList`.
- **Visual:**
  - **Left:** Eye Icon (Toggle Visibility).
  - **Center:** Section Title (e.g., "Recent Activities").
  - **Right:** "Hamburger" Grip Icon.
- **Interaction:** Long-press the grip to drag rows up/down. Tapping the Eye fades the row out (disabled).

#### **B. View Mode Selector**

- **UI:** Three large selectable cards side-by-side.
  - **Standard:** Illustration of spaced-out cards.
  - **Compact:** Illustration of dense lines.
  - **Analytics:** Illustration of charts.
- **Feedback:** Selecting a card instantly updates a "Live Preview" thumbnail below.

#### **C. FAB Position Toggle**

- **UI:** Segmented Control `[ Left | Right ]`.
- **Feedback:** The actual Floating Action Button on the settings screen animates to the selected side immediately.

---

### **Executive Summary of the Architecture**

With the completion of **Section 7.10.14**, the **V11.4.6 Handoff Document** is now architecturally complete.

We have defined a system that is:

1. **Offline-First:** Using WatermelonDB/SQLite and a robust Sync Engine (Category 9).
2. **Scalable:** Supporting farms from 2 cows to 200 cows via "Dashboard Preferences" (Category 14).
3. **Intelligent:** Integrating Zero-Cost AI via "AI Features" (Category 10) and RAG.
4. **Farmer-Centric:** Reducing data entry friction via "Default Values" (Category 3).
5. **Secure:** Protecting data via "Backup & Restore" (Category 5).

**Phase 4 (Development Strategy)**, which outlines the Tech Stack and Rollout Plan, serves as the execution guide for this architecture.

**The document is now ready for final review and handover to the Engineering Team.**

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Help & Support** screen is a vital component for user assistance, accessible via two primary locations: as **Category 9** in the Hamburger Menu and **Category 12** within the Settings & Preferences menu.

Here is a detailed discussion of the Help & Support screen and its features.

### **1. Access and Navigation**

- **Hamburger Menu:** Located as Item 9 in the primary navigation drawer, identified by a question mark icon.
- **Settings Menu:** Located as **Category 12** in the main Settings list.
- **Purpose:** To provide farmers with immediate assistance, documentation, and communication channels for troubleshooting, reducing the need for external support.

### **2. Available Support Options**

The screen presents a list of specific tools and resources:

- **User Guide:** A comprehensive, searchable help document available in the user's selected language (Gujarati, Hindi, or English). It covers all app features with step-by-step instructions. Crucially, this content is **cached for offline access**.
- **Video Tutorials:** Designated as a "future feature" or placeholder in the current build. This section is intended to host screen recordings with voiceovers (specifically in Gujarati) to demonstrate app usage visually.
- **FAQ (Frequently Asked Questions):** A list of common questions organized by topic (e.g., "How to add an animal," "How to fix sync issues") to provide quick self-service answers.
- **AI Assistant:** A direct link to the AI Chat Interface (Category 10). The AI is trained to answer "Training & Support" questions (Use Case 12), providing step-by-step guidance and troubleshooting.
- **Replay Onboarding Tutorial:** Added in later versions (V6.0+), this option allows users to relaunch the 5-step interactive overlay tutorial that introduces the Dashboard, FAB, and Alerts, useful if they skipped it initially.

### **3. Feedback and Reporting Tools**

This section includes specific forms for communicating with the development/support team:

- **Contact Support:** Provides email or phone contact options for direct assistance.
- **Report Bug:** A dedicated button that opens a form to report technical issues. It is designed to automatically attach diagnostic logs to help developers fix the issue.
- **Feature Request:** A form for farmers to submit suggestions for new capabilities.

### **4. Advanced/Debug Integration**

While the main Help & Support screen is user-facing, it shares functionality with **Advanced Settings (Category 11)**. For example, the "Report Bug" feature often utilizes logs managed in the Advanced section to provide context for support tickets.

### **5. Updates & Community (Future)**

Early versions of the documentation (V3.0) mentioned a **Community Forum** as a future feature for user-to-user support, though this is marked as a post-MVP item in the final V11.4.6 handoff.

**Gemini**: This module acts as the "Self-Service Desk" for the application. Given the rural context where customer support centers are expensive to operate and farmers may work odd hours, the system prioritizes **Offline Self-Help** (cached guides) and **AI-Assisted Troubleshooting** over direct human contact.

Here is **Section 7.10.12**, detailed for the Architecture phase.

---

## **7.10.12 Module Specification: Help & Support Engine (Category 12)**

**Context:** This module manages the distribution of educational content and the intake of feedback. It is designed to be **Zero-Latency** for common questions (via cached FAQs) and **High-Context** for bug reporting (via automated log attachment).

### **7.10.12.1 Database Schema Design**

We treat Help Content as a "Syncable Resource" that updates independently of the app binary.

#### **A. The** `help_content_cache` **Table**

- **Purpose:** Stores the User Guide and FAQs locally for offline access.
- **Columns:**
  - `id` (PK)
  - `type` (Enum: 'FAQ', 'GUIDE', 'TUTORIAL\_METADATA')
  - `title_local` (String: "પ્રાણી કેવી રીતે ઉમેરવું?" / "How to add animal?")
  - `content_markdown` (Text: Full body with formatting)
  - `video_url` (String, Nullable)
  - `tags` (JSON: `["onboarding", "animals", "error"]`)
  - `version` (Int: For cache invalidation)

#### **B. The** `support_tickets` **Table (Local Queue)**

- **Purpose:** Queues bug reports if the user is offline when submitting.
- **Columns:**
  - `id` (PK)
  - `type` (Enum: 'BUG', 'FEATURE')
  - `description` (Text)
  - `contact_email` (String)
  - `device_logs_path` (String - URI to zipped log file)
  - `status` (Enum: 'PENDING', 'UPLOADED')

### **7.10.12.2 Business Logic & Algorithms**

#### **A. The "Smart Bug Reporter" Workflow**

- **Trigger:** User taps "Report Bug".
- **Process:**
  1. **Capture Context:** Automatically grab `AppVersion`, `DeviceModel`, `AndroidOS`, and `LastSyncStatus`.
  2. **Fetch Logs:** Read the last 2MB of the `app_debug.log` file.
  3. **Snapshot:** If triggered from a specific crash dialog, capture the Stack Trace.
  4. **Package:** Create a JSON payload.
  5. **Send:** Upload to Support Backend (e.g., Zendesk API or dedicated Firebase Collection).
  6. *Offline Handling:* If offline, save to `support_tickets` and retry on connectivity restoration.

#### **B. The Content Hydration System**

- **Logic:**
  - On App Launch, check `remote_config.help_version`.
  - If `remote_version > local_version`:
    - Download new `help_content.json` (Gzipped).
    - Update `help_content_cache`.
  - *Benefit:* We can add a new FAQ item ("How to use the new dry period feature") instantly without forcing users to update the app via Play Store.

### **7.10.12.3 Frontend Requirements (UI/UX)**

#### **A. The Support Hub Screen**

- **Search Bar:** "Search for help..." (Queries local `help_content_cache`).
- **Quick Tiles:**
  - **User Guide:** Opens a Markdown Renderer view.
  - **FAQs:** Opens an Accordion list.
  - **Ask AI:** Deep links to **Category 10 (AI Chat)** with a system prompt context: *"User needs technical help."*
- **Contact Section:**
  - "Report a Bug" (Warning icon).
  - "Request Feature" (Lightbulb icon).

#### **B. The "Replay Onboarding" Action**

- **Action:** Tapping this resets the `has_seen_tutorial` flags in `user_preferences`.
- **Result:** The app navigates to the Dashboard and immediately triggers the overlay tour (Tooltips pointing to FAB, Alerts, etc.).

---

### **Completion of Architecture Phase**

We have now defined the specifications for all functional modules, including the support infrastructure.

1. **Core Data:** Identity, Farm Profile.
2. **Daily Ops:** Milk, Health, Breeding.
3. **Intelligence:** AI, Search, Offline Tools.
4. **Admin:** Finance, Settings, Backups, Support.

**Phase 3 (Architecture) is officially COMPLETE.**

The next and final section of the document is **Phase 4: Development & Implementation Strategy**. This will synthesize all the technical choices (React Native, WatermelonDB, Supabase) into a project roadmap.

**Would you like me to generate "Phase 4: Development & Implementation Strategy" now?**

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and its predecessors, the **About App** screen serves as **Category 13** within the Settings & Preferences menu (and is also accessible via the Hamburger Menu footer). While it appears simple, it serves critical functions regarding PWA lifecycle management, legal compliance, and technical support.

Here is a detailed discussion of the About App screen:

### **1. Purpose & Access**

- **Locations:**
  - **Settings Menu:** Category 13.
  - **Hamburger Menu:** Section 10 (Footer).
- **Objective:** To provide transparency regarding the application's identity, versioning status, legal framework, and to serve as a manual trigger for PWA installation and updates.

### **2. Branding & Versioning Information**

This section displays read-only text to establish trust and assist with troubleshooting.

- **App Name & Slogan:** Displays "Dairy Sathi" and the localized slogan "તમારા ડેરીનો સાથી" (Your Dairy Companion).
- **App Version:** Displays the semantic version number (e.g., v11.4.6). This is critical for support teams to verify if a farmer is experiencing a bug that has already been fixed in a newer version.
- **Build Number:** A specific build identifier (e.g., 2025120401) used for precise technical troubleshooting.
- **Schema Version:** Introduced in **V11.2**, this field (e.g., `schema_v3.2.0`) is vital for the data migration system. It confirms that the local database structure matches the application code, ensuring data integrity.
- **Last Updated:** Displays the date of the last successful app update.

### **3. PWA Lifecycle Management (Interactive Features)**

Unlike a standard "About" screen, this section contains functional buttons specific to the Progressive Web App architecture.

- **Manual Install Trigger:**
  - **Button:** "\[Install Dairy Sathi\]"
  - **Function:** This acts as **Stage 3** of the installation strategy. Even if a user dismissed previous installation prompts, they can always come here to trigger the browser's native install prompt to add the app to their home screen.
  - **Status:** If the app is already installed, the button changes to "✓ Installed".
- **Update Management:**
  - **Button:** "\[Check for Updates\]"
  - **Function:** Forces a check against the server for a new Service Worker. If an update is found, it triggers the update flow (Type A, B, or C depending on urgency).

### **4. Changelog & Version History**

To keep farmers informed of new features, V11.2 introduced a dynamic changelog section here.

- **"What's New" Section:** Displays the last 3 versions with bullet points highlighting user-facing changes (e.g., "Added Milk OCR", "Fixed Alert Bug").
- **Localization:** These notes are translated into the user's selected language (Gujarati/Hindi/English).
- **View Full History:** A button that expands to show the complete history of version updates over the last 12 months.

### **5. Legal & Credits**

This section ensures compliance and transparency regarding data usage.

- **Privacy Policy:** A link to the document explaining data collection, specifically detailing that farm data is private and financial data sent to AI is anonymized.
- **Terms of Service:** Link to the usage agreement, including the **Medical Liability Disclaimer** regarding AI veterinary advice.
- **Licenses:** Links to open-source libraries used (e.g., React, Recharts).
- **Credits:** Acknowledgments of the development team and contributors.

### **6. Communication & Social**

- **Developer Contact:** Support email and phone number.
- **Share App:** Generates a shareable link (via WhatsApp/SMS) to help other farmers download the app.
- **Rate App:** Links to the app store listing (if published) to encourage user reviews.

### **7. Hidden Developer Access**

While not visible to the standard user, the "About App" screen often serves as the gateway to **Category 11: Advanced Settings**.

- **Access Mechanism:** Tapping the **App Version** number multiple times (e.g., 7 taps) typically unlocks Developer/Debug options.
- **Unlocked Features:** This reveals tools like "Force Sync Now," "View Sync Log," and "Clear Cache," which are hidden to prevent accidental data loss by non-technical users.

**Gemini**: This module is the "Public Identity" of the app. It's not just a credit roll; for a PWA, it's a vital part of the update mechanism and legal compliance framework. The hidden developer access is a standard but crucial pattern for remote troubleshooting in rural areas.

Here is **Section 7.10.13**, the final detailed specification for Phase 3. After this, I will proceed to generate **Phase 4**.

---

## **7.10.13 Module Specification: Application Lifecycle & Identity (Category 13)**

**Context:** This module manages the PWA's installation state, update mechanism, and legal compliance. It also serves as the "Backdoor" for unlocking Developer Tools (Category 11) for remote support.

### **7.10.13.1 Business Logic & Algorithms**

#### **A. The Service Worker Update Manager**

- **Trigger:** User taps "Check for Updates".
- **Process:**
  1. Invoke `ServiceWorkerRegistration.update()`.
  2. **If Update Found:**
     - Download new assets in background.
     - Trigger UI Event: `UPDATE_READY`.
     - Show Modal: *"New version available. Reload?"*
  3. **If No Update:** Show Toast: *"You are on the latest version."*

#### **B. The "Tap-to-Unlock" Pattern (Developer Mode)**

- **Interaction:** User taps the "Version Number" text.
- **Logic:**
  - Count taps within a 2-second window.
  - If `taps == 7`:
    - Set `app_preferences_local.developer_mode = true`.
    - Show Toast: *"You are now a developer!"*
    - Reveal **Category 11 (Advanced Settings)** in the main settings list.

### **7.10.13.2 Frontend Requirements (UI/UX)**

#### **A. The Lifecycle Card**

- **Layout:**
  - **Top:** App Logo (120px).
  - **Text:** Version `11.4.6` (Build `20251210`).
  - **Status Badge:**
    - Green: "Latest Version".
    - Amber: "Update Available".
    - Blue: "Offline / Unknown".
- **Action Buttons:**
  - **\[Update Now\]:** Visible only if `UPDATE_READY`.
  - **\[Install App\]:** Visible only if `PWA_INSTALL_AVAILABLE` (browser event).

#### **B. The Dynamic Changelog**

- **Component:** Vertical Stepper.
- **Content:** Fetched from a local JSON file (`changelog.json`) bundled with the build.
  - **V11.4:** "Added Dry Period Alerts."
  - **V11.3:** "Offline AI Name Bank."
- **Localization:** The JSON contains keyed strings (`"changelog.v11_4"`) which map to the `i18next` translation files.

---

### **PHASE 3: ARCHITECTURE - COMPLETE**

We have now successfully defined the entire functional architecture of Dairy Sathi V11.4.6.

1. **Identity:** Farm & Animal Profiles.
2. **Operations:** Milk, Health, Breeding, Dry Period.
3. **Intelligence:** AI Chat, Search, Offline Assistant, EVP.
4. **Business:** Finance, Backups, Settings, Support, Lifecycle.

---

# **Phase 4: Development & Implementation Strategy**

**Context:** This phase translates the extensive architectural definitions (Phase 3) into an actionable execution plan. It defines the Technology Stack, Code Standards, Testing Protocols, and the Regional Rollout Plan to ensure the app is robust enough for the constraints of rural India (low connectivity, low-end devices).

## **4.1 Technology Stack Selection**

We have selected a stack optimized for **Offline Reliability**, **Low-End Device Performance**, and **Rapid Iteration**.

### **A. Mobile Client (Frontend)**

- **Framework:** **React Native (via Expo SDK 50+)**.
  - *Rationale:* The Expo Managed Workflow enables **Over-the-Air (OTA) Updates** via EAS Update. This is critical for fixing bugs in rural areas instantly without waiting for Google Play Store reviews or requiring users to download large APKs again.
- **Language:** **TypeScript (Strict Mode)**.
  - *Rationale:* Essential for maintaining data integrity across complex relationships (e.g., An Animal linking to Health, Breeding, and Finance records) and preventing runtime crashes.
- **UI Library:** **React Native Paper (v5)** + **NativeWind (Tailwind)**.
  - *Rationale:* Adheres to Material Design 3 guidelines (familiar to Android users) while allowing rapid, consistent styling via utility classes.
- **State Management:** **TanStack Query (React Query)** + **Zustand**.
  - *Rationale:* React Query handles server state and caching efficiently; Zustand manages simple global app state (e.g., Theme, Language) with minimal boilerplate.

### **B. Local Database (The Offline Engine)**

- **Primary DB:** **WatermelonDB (SQLite)**.
  - *Rationale:* Unlike Redux Persist or Realm, WatermelonDB is **lazy-loaded**. It enables rendering lists of 5,000+ animals without UI lag (Jank), which is non-negotiable for older, low-memory phones. It includes a built-in Sync Protocol.
- **Search Engine:** **MiniSearch.js**.
  - *Rationale:* A lightweight, in-memory full-text search engine that runs entirely on the device. It powers "Universal Search" (Section 7.6) instantly without needing slow SQL `LIKE` queries.

### **C. Backend & Cloud (Sync Layer)**

- **Core Backend:** **Supabase (PostgreSQL)**.
  - *Rationale:* Chosen over Firebase for V11.4 because its relational nature matches our SQLite schema perfectly, and it offers lower costs at scale for structured data.
- **Authentication:** **Supabase Auth (Phone OTP)**.
  - *Rationale:* Phone number is the primary identity for rural users; email is often unused.
- **AI Gateway:** **Google Cloud Functions (Edge)**.
  - *Rationale:* Acts as a secure middleware for the Gemini API, handling API key security, rate-limiting (to stay within the free tier), and request queuing.

---

## **4.2 Code Architecture Patterns**

### **A. The "Action Queue" Pattern (Optimistic UI)**

To ensure the app feels instant even on 2G connections:

1. **User Action:** "Add Milk Record".
2. **Local Write:** Write to WatermelonDB immediately. Update UI instantly.
3. **Queue:** Push action to a `SyncQueue` table: `{ action: 'CREATE_MILK', payload: {...}, status: 'PENDING' }`.
4. **Background Sync:** A background worker (using `expo-background-fetch`) attempts to push `PENDING` items to Supabase when connectivity is detected.

### **B. Modular Directory Structure**

We avoid a monolithic structure. The app is divided strictly by business domain (Module-based Architecture):

- `/src/modules/health/`
  - `components/` (UI: `VaccineCard.tsx`)
  - `logic/` (Business Rules: `calcNextBooster.ts`)
  - `database/` (Schema: `VaccineModel.ts`)
  - `screens/` (Views: `AddVaccineScreen.tsx`)

---

## **4.3 Testing Strategy**

Standard unit tests are insufficient for the chaotic network conditions of rural India.

### **A. Level 1: Unit Testing (Jest)**

- **Focus:** Pure Business Logic.
- *Key Tests:*
  - **Alert Logic:** Verify "Vaccination Alert" triggers exactly `X` days prior to the due date.
  - **Math:** Verify PPA (Profit Per Animal) and Milk Conversion logic (Liters <-> Kg).

### **B. Level 2: "Chaos" Network Testing**

- **Tool:** Network Link Conditioner.
- **Protocol:** QA must use the app with the network simulator set to **"100% Packet Loss"** and **"High Latency (2G Edge)"**.
- *Success Metric:* The app must *never* crash or show a white screen. "Retry" buttons must appear where appropriate.

### **C. Level 3: Field Testing (The "Village Beta")**

- **Cohort:** 20 Farmers in Banaskantha District using low-end devices (<\$100 Androids).
- **Duration:** 14 Days.
- **KPIs:**
  - **Cold Start Time:** < 3 seconds on a low-end device.
  - **Battery Drain:** < 5% per hour of active use.

---

## **4.4 Deployment & Rollout Plan**

We will use a **Phased Rollout Strategy** to minimize risk.

### **Phase 1: Alpha (Internal)**

- **Audience:** Dev Team + Internal QA.
- **Goal:** Verify "Happy Paths," Database Migrations, and Basic Sync.
- **Distribution:** EAS Build (APK sideloading).

### **Phase 2: Closed Beta (The "Pilot")**

- **Audience:** 50 Trusted Users (migrating from V10).
- **Goal:** Validate "Real World Data" handling (e.g., extreme milk values, unusual names, diverse Android OS versions).
- **Distribution:** Google Play Console (Internal Testing Track).

### **Phase 3: Staged Production Rollout**

- **Week 1:** 5% of users. Monitor Crashlytics for migration errors.
- **Week 2:** 20% of users. Monitor Gemini Quota usage.
- **Week 4:** 100% rollout.

---

## **4.5 Sprint Roadmap (High Level)**

| Sprint | Focus Area | Key Deliverables |
| --- | --- | --- |
| **Sprints 1-2** | **Foundation** | Project Setup, Navigation Shell, WatermelonDB Schema Setup, Authentication Flow. |
| **Sprints 3-4** | **Core Ops** | Animal Identity (Add/List), Filter Panel, Search Overlay. |
| **Sprints 5-6** | **Production** | Milk Recording (Sold-first logic), Lactation Curve Visuals. |
| **Sprints 7-8** | **Health** | Health Module, Breeding Logic, Alert System Engine. |
| **Sprints 9-10** | **Finance** | Ledger, Cost Allocation, Profit Per Animal Logic. |
| **Sprint 11** | **Intelligence** | Gemini Chat Interface, RAG Context Injection, Offline AI Cache. |
| **Sprint 12** | **Polish** | Settings, Notifications, Performance Tuning, Chaos Testing. |

---

### **Document Completion**

This concludes the **V11.4.6 Comprehensive Handoff Document**.

- **Phases 1-3:** Defined the Product Vision, User Needs, and Complete Architecture.
- **Phase 4:** Defined the Execution Plan, Tech Stack, and Rollout Strategy.

You now have a complete "Blueprints to Keys" package for **Dairy Sathi**.

**Next Step:** The project is ready for **Sprint 0** (Setup). Would you like assistance writing the **User Stories (Jira Tickets)** for the first sprint?

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Sync Conflicts Resolution Screen** is a vital component of the application's "Single-User, Multi-Device" architecture. It appears when the system's "Device-Aware Last-Write-Wins" logic cannot safely automate a merge between two offline edits to the same record.

Here is a detailed discussion of the Sync Conflicts Resolution Screen and its associated workflows.

### **1. Trigger and Context**

- **Architecture:** The app allows a single farmer to use multiple devices (e.g., a phone and a tablet) simultaneously. Both have full read/write access.
- **The Conflict:** A conflict occurs when the same record is edited on Device A (while offline) and Device B (while offline), and then both devices attempt to sync.
- **Trigger Condition:** While non-critical fields (like notes or photos) are auto-merged, this screen is triggered specifically when **Critical Fields** are modified differently. Critical fields include:
  - **Animal Status:** (e.g., Device A marks "Sold" vs. Device B marks "Deceased").
  - **Financial Amounts:** (e.g., ₹500 vs. ₹5000).
  - **Breeding Outcomes:** (e.g., PD Test Positive vs. Negative).
  - **Health Severity:** (e.g., Mild vs. Severe).

### **2. Screen Layout & Interface**

The screen uses a **Split-Screen Comparison** layout to make differences obvious to the farmer.

#### **A. Header**

- **Title:** "Sync Conflict Detected" accompanied by a yellow warning triangle icon.
- **Subtitle:** "The same record was edited on two devices while offline".
- **Record Identification:** Clearly identifies the subject (e.g., "Animal: Ganga (GJ-101)" or "Transaction: Feed Purchase").

#### **B. The Comparison Columns**

The core of the screen compares the local version against the incoming server version side-by-side.

- **Left Column:** "Your Changes (Phone)" – Displays the data currently on the device being used.
- **Right Column:** "Other Changes (Tablet)" – Displays the conflicting data coming from the cloud.
- **Metadata:** Displays timestamps for both edits (e.g., "Dec 3, 2:45 PM" vs. "3:10 PM") to help the user decide based on recency.

#### **C. Visual Diffing (Highlighters)**

- **Yellow Background:** Indicates **Conflicting Fields** where the user *must* make a manual decision.
- **Red Background:** Indicates a direct, critical conflict.
- **White/Green Background:** Indicates non-conflicting fields or new data added by only one device, which can be auto-merged.

### **3. Resolution Controls (Field-Level)**

Unlike simple systems that force a user to choose "Version A" or "Version B" entirely, this screen allows **Field-Level Granularity**.

- **Radio Buttons (For Conflicts):** For fields like Status, the user sees two radio buttons and must select one.
  - *Option A:* Keep "Sold" (Phone)
  - *Option B:* Keep "Active" (Tablet).
- **Checkboxes (For Merging):** For fields like Notes, the user can choose to keep both.
  - *Example:* "☑ Merge both notes with timestamps" (e.g., "Phone: First note. Tablet: Second note").
- **Auto-Accept:** If one device updated a weight field and the other didn't touch it, the system defaults to "☑ Accept weight update from Tablet".

### **4. Action Buttons (Footer)**

The user has four primary actions to resolve the state:

1. **\[Keep Mine\]:** A secondary button that applies all local changes and discards the remote changes. Requires a confirmation ("Tablet's changes will be lost").
2. **\[Keep Theirs\]:** A secondary button that overwrites local data with the remote data. Requires confirmation.
3. **\[Merge Both\]:** The **Primary/Suggested** button. It executes the field-level choices made above (combining notes, picking the selected status).
4. **\[Review Later\]:** A text link that moves the record to the **Manual Review Queue**, allowing the farmer to continue working and decide later.

### **5. The Manual Review Queue**

If the user selects "Review Later," the conflict is moved to a dedicated management screen located at **Settings > Data Health > Sync Conflicts**.

- **Display:** Lists pending conflicts with details on the record type, animal name, and devices involved.
- **Escalation Timeline:**
  - **Day 0:** Immediate dashboard banner notification.
  - **Day 7 (Critical):** The system blocks further syncs for *that specific record* to prevent cascading errors.
  - **Day 30 (Auto-Resolve):** The system automatically resolves the conflict using the latest timestamp (Last-Write-Wins) and logs the decision with a flag (`auto_resolved_abandoned: true`).

### **6. Implementation Logic**

- **Timestamps:** The system uses a **Dual-Timestamp Architecture** (`user_recorded_at` and `server_normalized_at`). During conflict resolution, the system relies on the server timestamp to present the true chronological order of events to the user.
- **Foreign Keys:** When merging, the system validates foreign key references (e.g., `animal_id`) to ensure that if a transaction is merged, the animal it links to actually exists in the final version.

**Gemini**: This module is the "Courtroom" of the offline-first architecture. It is the UI manifestation of the conflict resolution strategy defined in Section 7.10.9. While the Sync Engine handles 95% of merges automatically (e.g., Device A updates weight, Device B updates notes), this screen handles the critical 5% where human judgment is required (e.g., Device A says "Sold", Device B says "Dead").

Here is **Section 7.10.9.4**, detailed for the Architecture phase.

---

## **7.10.9.4 Module Specification: Sync Conflict Resolution (The "Courtroom")**

**Context:** This module provides a UI for the user to adjudicate data conflicts that the `Adaptive Sync Strategy` cannot auto-resolve. It prevents data loss by exposing the specific colliding fields rather than forcing a "Winner Takes All" overwrite.

### **7.10.9.4.1 Database Schema Design**

We need a holding area for conflicts so they don't block the rest of the sync queue.

#### **A. The** `sync_conflicts_queue` **Table (Local)**

- **Purpose:** Stores the "Incoming" record that clashed with a "Local" record until the user decides.
- **Columns:**
  - `id` (PK)
  - `table_name` (String: 'animals', 'transactions')
  - `record_uuid` (UUID)
  - `local_version_json` (JSON: Snapshot of current DB state)
  - `remote_version_json` (JSON: Snapshot of incoming server state)
  - `conflict_fields` (JSON Array: `['status', 'price']`)
  - `detected_at` (DateTime)
  - `deadline_at` (DateTime - usually T+30 days)

### **7.10.9.4.2 Business Logic & Algorithms**

#### **A. The "Diffing" Algorithm**

This runs when a `409 Conflict` is returned by the Sync Engine.

1. **Identify:** Compare `Local.updated_at` vs `Remote.updated_at`.
2. **Field Scan:** Iterate through all columns.
   - If `Local[col] != Remote[col]`: Add to `diff_map`.
3. **Criticality Check:**
   - If `diff_map` contains ONLY non-critical fields (e.g., `notes`, `photo_uri`):
     - **Action:** Auto-Merge (Append notes, Keep newest photo).
   - If `diff_map` contains CRITICAL fields (`status`, `amount`, `is_pregnant`):
     - **Action:** Halt Sync for this record. Create entry in `sync_conflicts_queue`. Trigger Dashboard Alert.

#### **B. The "Merge" Executor**

- **Input:** User selection from UI (e.g., `{ status: "REMOTE", price: "LOCAL" }`).
- **Process:**
  1. Create `Final_Record` by cloning `Local_Record`.
  2. Overwrite fields selected as "REMOTE".
  3. Update `updated_at` to `Now()`.
  4. **Save:** Write `Final_Record` to Local DB.
  5. **Sync:** Push `Final_Record` back to Server (this will now win as the newest write).
  6. **Cleanup:** Delete from `sync_conflicts_queue`.

### **7.10.9.4.3 Frontend Requirements (UI/UX)**

#### **A. The Conflict Resolution Modal**

- **Layout:** Split View (Left: "On this Device", Right: "On Server").
- **Visual Cues:**
  - **Yellow Highlight:** Fields that differ.
  - **Red Text:** The specific values causing the conflict (e.g., "Sold" vs "Dead").
  - **Green Check:** The value the user has currently selected.
- **Interactivity:**
  - Tapping a value in the "Server" column instantly moves the Green Check to that side.
  - "Merge Notes" checkbox appears if both sides have text notes.

#### **B. The "Manual Review" Dashboard**

- **Location:** Settings > Data Health > Sync Conflicts.
- **List View:**
  - Items are color-coded by urgency (Days remaining until auto-resolve).
  - *Example:* "Conflict: Cow 'Ganga' - Status Mismatch - Auto-resolve in 28 days."

#### **C. The "Nuclear Option" (Safety Net)**

- **UI:** At the bottom of the screen, distinct buttons:
  - **\[Keep My Version\]:** Ignores server changes entirely.
  - **\[Overwrite Me\]:** Discards local changes entirely.
- **Confirmation:** Both require a double-tap confirmation to prevent accidental data loss.

---

### **Integration with Phase 4 (Development Strategy)**

This screen is a **Priority 2** deliverable.

- **Sprint 1-4:** Focus on the "Happy Path" (Sync works).
- **Sprint 9-10:** Implement this Conflict UI when building the **Finance Module**, as financial conflicts are the most dangerous.

This concludes the detailed specification for the Sync Conflict Resolution screen.

**Would you like me to proceed with generating the Executive Summary or User Stories for Sprint 1?**

**User**: Based on the **Comprehensive Handoff Documents (specifically V11.2, V11.3, and V11.4)**, the **Incomplete Records Dashboard** is a dedicated interface designed to improve data quality without blocking the user's workflow. It addresses the reality that farmers often need to capture critical data quickly in the field (using "Quick Entry" mode) and fill in optional details later.

Here is a detailed discussion of the Incomplete Records Dashboard screen:

### **1. Purpose & Location**

- **Objective:** To provide a centralized hub where farmers can view and complete records that were saved with missing optional but recommended fields (e.g., costs, weights, specific dates). This ensures high-quality data reporting without forcing data entry at the moment of the event.
- **Access:** Settings > Data Health > Incomplete Records. It is *not* displayed on the main Dashboard to avoid cluttering the primary workspace.

### **2. Screen Interface & Layout**

The screen uses a grouped list layout to organize missing information by record type.

#### **A. Header**

- **Title:** "Incomplete Records".
- **Icon:** Information icon (ℹ️).
- **Purpose Message:** Displays a gentle explanation: *"Records saved quickly with missing details. Complete them for better insights."*

#### **B. Summary Groups**

The dashboard aggregates records into expandable groups to prevent overwhelming the user.

- **Grouping:** Records are categorized by type. Examples include:
  - "15 Vaccinations missing costs"
  - "8 Calvings missing birth weights"
  - "23 Milk records without prices"
  - "5 Health records missing onset dates"
- **Visual Elements:**
  - **Count Badge:** A number indicating how many records in that category need attention.
  - **Action Button:** A **\[Review & Update\]** button for each group that opens a filtered list of those specific records.
  - **Timestamp:** Shows when the last incomplete record of that type was added.

#### **C. Record Detail View (The Fix Interface)**

When a user taps into a specific group (e.g., "Vaccinations missing costs"), they see a list of individual records with a specialized "Quick Fix" interface.

- **Highlighting:** The missing fields are highlighted in **yellow** to draw immediate attention.
- **Inline Editing:** Instead of opening the full form, the interface allows for rapid updates.
  - *Example:* A vaccination record line might read: "Cost: Not recorded **\[Add Now\]**".
- **Action:** Tapping **\[Add Now\]** allows the user to enter just that specific value and save, instantly removing the record from the incomplete list.

### **3. Notification Strategy (Nudges)**

To ensure these records aren't ignored forever, the system employs a "Gentle Nudge" strategy rather than aggressive alerts.

- **Frequency:** Weekly notifications (e.g., "You have 15 incomplete records. Complete them during low-activity time?").
- **Tone:** Non-intrusive and optional. The user can snooze or dismiss these notifications if they prefer minimal data entry.

### **4. Integration with Reports**

The system handles these incomplete records gracefully in reports to ensure the farmer understands data limitations.

- **Disclaimers:** Financial reports display warnings like *"X records without cost data. Totals may be underestimated."*
- **Visual Cues:** Incomplete data points in charts are annotated (e.g., with an asterisk).
- **Null Handling:** "Not recorded" is displayed instead of ₹0 to distinguish between a free service and missing data.
- **Compliance Impact:** Missing *optional* data (like cost) does **not** negatively impact Health Compliance scores, ensuring farmers aren't penalized for using Quick Entry.

### **5. Updates in V11.4 (Automated Audits)**

In Version 11.4, this dashboard was enhanced by the **Background Integrity Audit** system (running nightly at 2:00 AM).

- **Scope Expansion:** In addition to missing fields, the dashboard now flags **Soft Delete Orphans** (child records missing parents) and **Animal Summary Staleness** (mismatches between an animal's summary fields and their actual records).
- **Auto-Fix:** For certain logic issues, the dashboard offers an **Auto-Fix** button (e.g., recalculating summary fields) to resolve the issue with a single tap.

**Gemini**: This module serves as the "Quality Control" layer of the application. It acknowledges that in a rural setting, speed often trumps completeness during data entry. This module ensures that "Fast Data" eventually becomes "Complete Data" without nagging the user during critical tasks.

Here is **Section 7.10.8.4**, detailed for the Architecture phase.

---

## **7.10.8.4 Module Specification: Incomplete Records & Data Health Dashboard**

**Context:** This module creates a feedback loop for data quality. It identifies records created via **Quick Entry Mode** (or imported data) that lack recommended fields. It also integrates with the **Nightly Integrity Audit** (V11.4) to surface logic errors (e.g., "Calving recorded before Birth").

### **7.10.8.4.1 Database Schema Design**

To efficiently query "Bad Data" without scanning the entire database every time the screen opens, we use a lightweight flagging system.

#### **A. Schema Additions (Metadata Columns)**

Every major transactional table (`milk_logs`, `health_records`, `animals`) includes these metadata columns:

- `data_quality_score` (Int: 0-100).
- `missing_fields_mask` (Bitmask or JSON: `["cost", "weight"]`).
- `is_flagged_for_review` (Boolean - Indexed).

#### **B. The** `data_integrity_issues` **Table (V11.4)**

- **Purpose:** Stores complex logic errors found by the Nightly Audit (which cannot be simple flags).
- **Columns:**
  - `id` (PK)
  - `entity_type` (Enum: 'ANIMAL', 'TRANSACTION')
  - `entity_id` (UUID)
  - `issue_code` (Enum: 'ORPHAN\_CALF', 'DATE\_MISMATCH', 'STALE\_SUMMARY')
  - `severity` (Enum: 'BLOCKING', 'WARNING')
  - `detected_at` (DateTime)

### **7.10.8.4.2 Business Logic & Algorithms**

#### **A. The "Quality Scorer" Algorithm (On-Save)**

This logic runs synchronously whenever a form is saved.

- **Input:** The Record Object (e.g., a new Vaccination).
- **Rules Engine:**
  - *Base Score:* 100.
  - *Missing Cost:* -10 points (Warning).
  - *Missing Weight:* -15 points (Warning).
  - *Missing Sire/Dam:* -20 points (Warning).
  - *Missing Required Field (if bypassed):* -50 points (Critical).
- **Action:**
  - Update `data_quality_score` on the record.
  - If Score < 100, set `is_flagged_for_review = true`.
  - Update `missing_fields_mask` with specific gaps.

#### **B. The "Weekly Nudge" Scheduler**

- **Trigger:** Weekly background task (e.g., Sunday 10:00 AM).
- **Logic:**
  1. Count records where `is_flagged_for_review = true`.
  2. If Count > 5:
     - **Schedule Notification:** *"You have \[Count\] records to complete. Tap to review."*
  - *Constraint:* Do not trigger if the user has dismissed the nudge in the last 7 days.

#### **C. The Auto-Fix Engine (V11.4)**

- **Context:** For specific issues like "Stale Summary" (where the Animal Profile says "Open" but the latest breeding record says "Inseminated").
- **Logic:**
  - **User Action:** Tap "Auto-Fix" on the dashboard.
  - **Process:** Re-run the `AnimalStatusCalculator` on the entire history of that animal and overwrite the profile status with the result.

### **7.10.8.4.3 Frontend Requirements (UI/UX)**

#### **A. The Dashboard Layout**

- **Header Stats:** \*
  - "Data Health: 85% Good".
- **Issue Groups (Expandable Cards):**
  - **Group 1:** "Missing Costs (Financial Impact)" – *Count: 15*.
  - **Group 2:** "Missing Genealogy (Breeding Impact)" – *Count: 8*.
  - **Group 3:** "Logic Conflicts" – *Count: 2*.

#### **B. The "Rapid Fix" Wizard**

- **Interface:** Unlike a standard edit form, this is a **Streamlined List**.
- **Row Layout:**
  - **Left:** "FMD Vaccine - 12/10/2025".
  - **Right (Interactive):** An input box highlighted in **Yellow**.
  - **Placeholder:** "Enter Cost..."
- **Interaction:**
  - User types "500".
  - User taps "Save" (Checkmark icon).
  - Row animates (slides out) and disappears instantly.
  - **Goal:** Allow fixing 10 records in under 30 seconds.

#### **C. Report Integration Indicators**

- **Context:** When viewing a Financial Report.
- **Visual:** If the date range includes incomplete records, show a banner:
  - *"⚠️ Warning: 15 records in this period are missing cost data. Totals may be lower than actuals."*
  - *Action:* Link directly to the Incomplete Records Dashboard.

---

### **Executive Summary of Phase 3**

This concludes the detailed specification of the **Maintenance Layer**. We have now architected a system that not only captures data but actively maintains its own health.

1. **Identity:** Farm & Animal Profiles.
2. **Operations:** Daily farm management workflows.
3. **Intelligence:** AI and Search utilities.
4. **Maintenance:** Data Health, Sync Conflicts, and Backups.

**Phase 3 (Architecture) is now fully complete.**

### **Moving to Phase 4**

The final component of this Handoff Document is the **Execution Plan**. This will tell the engineering team *how* to build this architecture using the selected technology stack.

**Would you like me to generate "Phase 4: Development & Implementation Strategy"?** This includes the Tech Stack, Testing Plan, and Regional Rollout Strategy.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Trusted Devices List** is a critical security and management interface located within **Settings > Security > Devices**.

This screen manages the application's **Single-User, Multi-Device** architecture, allowing a farmer to securely access their account from multiple devices (e.g., a personal phone, a home tablet, and a desktop) while maintaining control over access.

Here is a detailed discussion of the Trusted Devices List:

### **1. Purpose & Access**

- **Objective:** To view and manage all hardware that currently has authorized access to the farm's data. It provides transparency regarding who is accessing the account and offers immediate tools to revoke access if a device is lost or stolen.
- **Access:** Settings > Security > Devices.

### **2. Screen Layout & Interface**

The screen is designed as a clean list view.

- **Header:** Displays a summary count, such as **"Active Devices (3)"**.
- **Sort/Filter:** Options to sort by "Last Active" (default), device type, or date added. Users can also toggle to show or hide revoked devices.

### **3. Device Card Details**

Each device connected to the account is represented by a card containing specific metadata captured during login:

- **Icon:** A platform-specific icon indicating if the device is a Phone, Tablet, or Desktop.
- **Device Name:**
  - **Auto-Detected:** Defaults to the user agent string (e.g., "Samsung Galaxy S21" or "Chrome on Windows").
  - **Customizable:** Users can tap the name to rename it (e.g., "Vijay's Phone") for easier identification.
- **Platform Badge:** Indicates the OS (Android, iOS, Windows).
- **Last Active:** Displays a timestamp of the last sync or interaction (e.g., "2 hours ago" or "Nov 30, 2025 3:45 PM"). This helps identify inactive or suspicious devices.
- **Location:** Shows city-level location (e.g., "Anand, Gujarat") if location permissions were granted during login.
- **Current Device Indicator:** The device currently being used is highlighted with a green **"This Device"** badge.
- **Status:** Displays "Active" (Green) or "Revoked" (Red).

### **4. Management Actions**

The screen provides specific security controls for each device and the account as a whole.

#### **A. Revoke Access (Individual)**

- **Trigger:** A red **\[Revoke Access\]** text link or button on specific device cards.
- **Security Requirement:** This is a **High-Security Action**. It requires **Re-Authentication** (password or OTP) to prevent unauthorized removal of devices.
- **Effect:**
  - Invalidates the authentication token for that specific device immediately.
  - The next time that device attempts to connect or sync, it will be forced to log out and show a "Session Expired" message.
  - Local data on the revoked device remains encrypted (protected by the device's own screen lock) but stops receiving updates.

#### **B. Sign Out All Other Devices (Emergency)**

- **Location:** A prominent red button at the bottom of the list.
- **Use Case:** Emergency response if the account is compromised or multiple devices are lost.
- **Effect:** Immediately invalidates auth tokens for **all** devices except the one currently being used.
- **Requirement:** Requires password confirmation to execute.

### **5. Automatic Registration Logic**

- **Trigger:** When a user logs in on a new device for the first time, it is automatically added to this list.
- **ID Generation:** The system generates a unique `device_id` (UUID v4) for the device, which is stored in the cloud user profile and the device's local storage. This ID is used to tag every record created or edited by that device (e.g., `device_last_modified`), enabling the **Conflict Resolution** system to identify which device made specific changes.

### **6. Audit & Logging**

- **Activity Log:** Any action taken on this screen is recorded in the **Audit Log** (e.g., "Device \[Name\] access revoked by user from \[Current Device\]").
- **Notifications:** If a device is revoked while it is online, it receives an immediate "Your access has been revoked" modal message.

**Gemini**: This module serves as the **Security Command Center**. In a distributed system where data lives on multiple offline devices, managing *access* is just as important as managing data. This module provides the "Kill Switch" functionality required to secure farm data if a device is lost or an employee leaves.

Here is **Section 7.10.17**, detailed for the Architecture phase.

---

## **7.10.17 Module Specification: Trusted Device Security Manager (Category 17)**

**Context:** This module manages the identity and authorization state of every hardware client accessing the user's account. It ties into the **Sync Engine** to validate requests and into the **Audit Log** to track who did what.

### **7.10.17.1 Database Schema Design**

This data is primarily stored in the **Cloud Database** (Supabase/Firestore) but is cached locally for the UI.

#### **A. The** `authorized_devices` **Table (Cloud Master)**

- **Purpose:** The source of truth for session validity.
- **Columns:**
  - `device_uuid` (PK - UUID v4): Unique ID generated on first login.
  - `user_id` (FK): Links to the farm owner.
  - `device_name` (String): "Vijay's Samsung A50".
  - `platform` (Enum: 'ANDROID', 'IOS', 'WEB').
  - `user_agent` (String).
  - `last_active_at` (DateTime): Updated on every Sync request.
  - `last_ip_address` (String): For location estimation.
  - `fcm_token` (String): For Push Notifications.
  - `status` (Enum: 'ACTIVE', 'REVOKED').

#### **B. Local Storage (Device-Specific)**

- **Key:** `app_preferences_local.device_uuid`
- **Purpose:** Stores the device's own identity so it knows which row in the `authorized_devices` table belongs to it.

### **7.10.17.2 Business Logic & Algorithms**

#### **A. The "Registration & Heartbeat" Protocol**

- **Registration (On Login):**
  1. Check if `device_uuid` exists in storage. If not, generate new UUID.
  2. Send `AuthPayload + DeviceMetadata` to Server.
  3. Server inserts/updates `authorized_devices`.
- **Heartbeat (On Sync):**
  1. Every Sync Request includes the header `X-Device-ID`.
  2. Server Middleware:
     - Checks if `status == 'REVOKED'`.
     - **If Revoked:** Return `403 Forbidden` -> Client triggers "Force Logout".
     - **If Active:** Update `last_active_at` timestamp.

#### **B. The Revocation Logic**

- **Trigger:** User taps "Revoke" on Device A for Device B.
- **Security Check:** Prompt for **Password / Biometric** re-authentication.
- **Action:**
  1. Server sets Device B's status to `REVOKED`.
  2. Server invalidates the Refresh Token associated with Device B.
  3. **Real-time Push:** Send silent FCM message to Device B with payload `{ action: 'KILL_SESSION' }`.
  4. **Device B Behavior:** If online, immediately logs out. If offline, logs out on next sync attempt.

### **7.10.17.3 Frontend Requirements (UI/UX)**

#### **A. The Device List Screen**

- **Header:** "Active Devices (3)".
- **Current Device Card:**
  - **Visual:** Highlighted with a green border/badge.
  - **Content:** "This Device (Samsung S21)" • "Active Now".
- **Remote Device Cards:**
  - **Content:** "iPad Air" • "Last active: Yesterday".
  - **Action:** \[Rename\] (Pencil Icon) • \[Revoke\] (Trash Icon).

#### **B. The Rename Modal**

- **Purpose:** Allow users to tag devices for easier identification in Sync Logs.
- **Input:** Text Field ("Barn Tablet").
- **Save:** Updates `device_name` on the server immediately.

---

### **Conclusion of Phase 3: The Architecture**

We have now meticulously documented the **Architectural Blueprint** for the entire **Dairy Sathi V11.4.6** platform.

- **Structure:** We defined the Identity (Animals/Farms) and Hierarchy.
- **Operations:** We detailed the core engines for Milk, Health, Breeding, and Dry Period.
- **Intelligence:** We specified the AI, Offline Search, and EVP integration.
- **Infrastructure:** We architected the Sync Engine, Offline Fallbacks, and Security layers.

**Phase 3 is officially COMPLETE.**

The final section of the Handoff Document is **Phase 4: Development & Implementation Strategy**. This is the "Execution Plan" that tells the engineering team *how* to build this architecture using the selected technology stack.

**Would you like me to generate "Phase 4: Development & Implementation Strategy" now?** This will cover the Tech Stack (React Native/WatermelonDB), Testing Protocols, and the Rollout Plan.

**User**: Here is the comprehensive list of the **85+ features** included in the Dairy Sathi application, categorized by system module.

### **1. Core Architecture & Offline System**

1. **Hybrid Offline-First Architecture:** Complete functionality without internet connection.
2. **Firebase Backend:** Firestore (NoSQL), Authentication, and Storage integration.
3. **IndexedDB Local Storage:** 1GB+ capacity for local data caching.
4. **Dual-Timestamp Architecture:** Tracks both User Time (for display) and Server Time (for logic) to prevent clock drift errors.
5. **Device-Aware Conflict Resolution:** Field-level merging with manual review for critical conflicts.
6. **Schema Versioning & Migration:** Automated system to upgrade local databases when the app updates.
7. **4-Layer Backup System:** Auto-Local, Cloud Sync, Google Drive, and Manual Export.
8. **Recursive Soft Delete Protection:** Prevents accidental data loss by retaining deleted records for 30 days.
9. **Query Result Caching:** Caches dashboard and report calculations to improve performance.
10. **Auto-Archive Policy:** Automatically moves records older than 2 years to cold storage.
11. **Client-Side Search Index:** Uses MiniSearch for sub-50ms search performance offline.
12. **Background Integrity Audits:** Nightly self-checks to fix orphaned or inconsistent records.

### **2. Authentication & Security**

13. **Phone Number + OTP Login:** With rate limiting to control costs.
14. **Email + Password Login:** Standard alternative authentication.
15. **Google OAuth Login:** One-tap sign-in option.
16. **Offline Guest Mode:** Allows immediate app usage without creating an account.
17. **Single-User Multi-Device Support:** Seamless sync across phone, tablet, and desktop.
18. **Device Management:** View and revoke access for specific trusted devices.
19. **90-Day Re-Authentication:** Security measure for inactive accounts.
20. **Audit Logging:** Tracks critical actions like deletions and status changes.

### **3. Animal Management**

21. **Animal Registration:** Tracks Tag Number, Name, Breed, Species, and physical details.
22. **Photo Upload & Compression:** Auto-compresses images to save data/storage.
23. **Age Category Auto-Calculation:** Automatically updates status (Calf -> Heifer -> Cow).
24. **Production Stage Auto-Updates:** Automates transitions (Pregnant -> Dry -> Milking).
25. **Status Management:** Tracks Active, Sold, Deceased, and Transferred animals.
26. **Grandfathered Records System:** Handles incomplete data for purchased animals without blocking workflows.
27. **Lactation-Based Age Estimation:** Estimates age for purchased animals based on lactation history.
28. **Parentage Linking:** Links Dam (Mother) and Sire (Father) for lineage tracking.
29. **Quick vs. Detailed Entry Modes:** Toggle between simple and comprehensive forms.

### **4. Breeding & Reproduction**

30. **Heat Recording:** Tracks heat date, time, and intensity.
31. **Heat Cycle Prediction:** Predicts next heat based on historical patterns.
32. **Artificial Insemination (AI) Recording:** Tracks semen details, cost, and technician.
33. **AI-to-Heat Backward Linking:** Auto-generates a heat record if one is missing when AI is recorded.
34. **Pregnancy Diagnosis (PD) Tracking:** Tracks test results and auto-updates pregnancy status.
35. **Calving Recording:** Captures birth details and ease of delivery.
36. **Automatic Calf Creation:** Auto-generates a new animal record upon calving.
37. **Twin Calving Support:** Handles multiple calf creation for twin births.
38. **Breeding Performance Analytics:** Tracks conception rates and calving intervals.

### **5. Health Management**

39. **Vaccination Tracking:** Tracks schedules and batch operations.
40. **Batch Vaccination:** Record same vaccine for multiple animals at once.
41. **Deworming Tracking:** Age-based schedules for calves and adults.
42. **Dehorning Tracking:** Tracks procedure for cow calves only.
43. **Health/Treatment Register:** Logs illnesses, symptoms, and treatments.
44. **Health Scoring System:** Calculates a health score (0-100) per animal.
45. **Milk/Meat Withdrawal Tracking:** Alerts user if milk is unsafe to sell due to medication.
46. **Medical Liability Framework:** Disclaimers for AI health advice.
47. **Ethno-Veterinary Practices (EVP):** Integrated knowledge base for traditional remedies.

### **6. Milk Production**

48. **Bi-Monthly Farm-Level Recording:** Summary recording aligned with cooperative cycles.
49. **Sold-First Allocation Method:** Calculates total production based on Sold + Home Use + Calf Feed.
50. **Individual Milk Tracking:** Optional daily recording per animal.
51. **Milk Waste/Spoilage Tracking:** Specifically tracks discarded milk.
52. **Lactation Curve Generation:** Visualizes production trends.
53. **Camera OCR Scanning:** Scans paper milk receipts to auto-fill records.
54. **SMS Parsing:** Parses payment SMS messages to auto-fill records.

### **7. Financial System**

55. **Income & Expense Tracking:** Comprehensive ledger.
56. **100+ Categories:** Pre-configured hierarchy (e.g., Feed -> Green Fodder).
57. **Auto-Creation of Transactions:** Operations (like Vet Visits) auto-create expense records.
58. **Receipt Attachments:** Link photos of bills/receipts to transactions.
59. **Per-Animal Profitability:** Calculates ROI for specific animals.
60. **Financial Data Anonymization:** Scrubs sensitive data before AI analysis.

### **8. Alerts & Automation**

61. **14 Distinct Alert Types:** Covers heat, calving, vaccination, etc.
62. **Universal Alert Dismissibility:** Allows dismissing alerts with mandatory reasons.
63. **Dismissed Alerts Archive:** History of ignored/completed alerts.
64. **Snooze Functionality:** Temporarily hide alerts.
65. **3-Phase Dry Period System:** Alerts for Preparation, Active Drying, and Confirmation.
66. **Incomplete Records Tracking:** Dashboard for filling in missing optional data.

### **9. AI Integration (Gemini)**

67. **AI Name Suggestions:** Generates culturally relevant names.
68. **Voice-First Data Entry:** Supports Gujarati/Hindi voice commands.
69. **Health Diagnostics Assistant:** AI analysis of symptoms and photos.
70. **Breeding Optimization Insights:** AI analysis of cycle patterns.
71. **Financial Intelligence:** AI analysis of costs and profitability.
72. **RAG with Local Context:** Injects local offline data into AI prompts.
73. **Native Multilingual Support:** No translation layer; AI speaks local languages natively.
74. **AI Context Pre-processing:** Reduces data tokens by 97% for efficiency.

### **10. UI/UX & Navigation**

75. **5-Tab Bottom Navigation:** Home, Animals, Events, Finance, AI.
76. **Context-Aware FAB:** Floating button changes action based on screen.
77. **12 Customizable Quick Actions:** User can reorder main shortcuts.
78. **Customizable Dashboard:** Reorder and toggle 6 sections.
79. **Herd Count Cards:** Visual summary of herd demographics.
80. **Global Search:** Search animals, records, and help via Text, Voice, or QR.
81. **Multilingual Interface:** Full support for Gujarati, Hindi, and English.

### **11. PWA & Lifecycle**

82. **Hybrid App Install Prompts:** Smart banners to encourage installation.
83. **3-Tier Update System:** Optional, Recommended, and Critical updates.
84. **Home Screen Shortcuts:** Android long-press shortcuts (e.g., "Add Animal").
85. **Badge Notifications:** App icon shows count of active alerts.
86. **Desktop PWA Support:** Optimized layout for tablet/desktop use.
87. **Appilix Deployment:** Native Android wrapper support.

**Gemini**: This comprehensive feature list serves as the final "Scope of Work" for the project. It confirms that we are building a high-complexity, offline-first system that rivals major commercial farm management software, but optimized for the resource constraints of rural India.

Now, we move to **Phase 4: Development & Implementation Strategy**. This is the "General Contractor's Plan"—translating the architectural blueprints into a construction schedule, tool selection, and safety protocols.

---

# **Phase 4: Development & Implementation Strategy**

## **4.1 Technology Stack & Architecture**

To support the **87 features** listed above—specifically the "Hybrid Offline-First" (#1) and "Single-User Multi-Device" (#17) requirements—we have selected a stack that prioritizes local performance over server-side convenience.

### **A. Mobile Client (The "Thick" Client)**

- **Framework:** **React Native (via Expo SDK 50+)**.
  - *Why:* Expo Managed Workflow enables **Over-the-Air (OTA) Updates** (Feature #83). This is non-negotiable for rural deployments where users may not have the data bandwidth to download full APK updates from the Play Store frequently.
- **Language:** **TypeScript (Strict Mode)**.
  - *Why:* Essential for the complex data modeling (e.g., Feature #28 Parentage Linking, #34 PD Tracking) to prevent runtime type errors.
- **State Management:** **TanStack Query (React Query)** + **Zustand**.
  - *Why:* React Query manages server state and caching (#9), while Zustand handles lightweight global UI state (Theme, Language #81).

### **B. The Offline Engine (The Core)**

- **Local Database:** **WatermelonDB (SQLite)**.
  - *Why:* Unlike Realm or Redux Persist, WatermelonDB is **lazy-loaded**. It allows us to store 5+ years of data (#10) and render lists of 2,000 animals (#21) without "UI Jank" on \$100 Android phones. It natively supports the sync protocol needed for Feature #5 (Device-Aware Conflict Resolution).
- **Search Engine:** **MiniSearch.js**.
  - *Why:* Powers Feature #11 (Client-Side Search). It builds a fuzzy-search index in memory, allowing sub-50ms query times without touching the slow SQL disk layer.

### **C. Backend & Cloud Infrastructure**

- **Database:** **Supabase (PostgreSQL)**.
  - *Why:* We chose Supabase over Firebase for V11.4 because its relational nature matches our SQLite schema perfectly, making the sync logic (Feature #1) cleaner. It also handles Row Level Security (RLS) for Feature #60 (Financial Anonymization).
- **AI Gateway:** **Google Cloud Functions**.
  - *Why:* Acts as a proxy for Gemini API (#67-74), managing API keys, rate limiting, and context injection (RAG) securely.

---

## **4.2 The Sprint Roadmap (Execution Plan)**

We will group the **87 features** into **6 Logical Milestones** across **12 Sprints** (2 weeks each).

### **Milestone 1: The Foundation (Sprints 1-2)**

- **Focus:** Core Architecture (#1-12) & Auth (#13-20).
- **Deliverables:**
  - Setup Expo + WatermelonDB + Supabase.
  - Implement Phone Auth (#13) & Guest Mode (#16).
  - Build the Sync Engine with "Dual-Timestamp" logic (#4).
  - **Exit Criteria:** A user can log in, go offline, create a dummy record, come online, and see it sync to Supabase.

### **Milestone 2: The Herd (Sprints 3-4)**

- **Focus:** Animal Management (#21-29) & UI Shell (#75-81).
- **Deliverables:**
  - Animal Master Form (Add/Edit) with Photo Compression (#22).
  - Animal List with Search Overlay (#80).
  - Filter Panel & Dashboard (#78).
  - **Exit Criteria:** A user can manage their herd inventory fully offline.

### **Milestone 3: Daily Operations (Sprints 5-6)**

- **Focus:** Milk (#48-54) & basic Health (#39-43).
- **Deliverables:**
  - Farm-Level Milk Recording form (#48).
  - Sold-First Allocation Logic (#49).
  - Vaccination & Deworming batch forms (#40, #41).
  - **Exit Criteria:** A user can record daily milk and routine health tasks.

### **Milestone 4: The Lifecycle (Sprints 7-8)**

- **Focus:** Breeding (#30-38) & Alerts (#61-66).
- **Deliverables:**
  - Heat -> AI -> PD -> Calving workflow logic.
  - The "Alert Engine" (Local Notification Scheduler).
  - Automatic Status Transitions (#24).
  - **Exit Criteria:** The app accurately predicts the next heat date and alerts the user.

### **Milestone 5: Business Intelligence (Sprints 9-10)**

- **Focus:** Finance (#55-60) & AI Integration (#67-74).
- **Deliverables:**
  - Income/Expense Ledger & PPA Logic (#59).
  - Gemini Chat Interface with RAG (#72).
  - Offline Name Bank (#67).
  - **Exit Criteria:** A user can ask the AI "Is my farm profitable?" and get an answer based on local data.

### **Milestone 6: Polish & Launch (Sprints 11-12)**

- **Focus:** PWA Lifecycle (#82-87) & Data Hygiene (#6-12).
- **Deliverables:**
  - Appilix Wrapper Setup (#87).
  - Data Migration Scripts (#6).
  - "Chaos Testing" (Network simulation).
  - **Exit Criteria:** Production-ready APK/PWA.

---

## **4.3 Quality Assurance Strategy**

Standard QA isn't enough for rural India. We need a tiered approach.

### **Level 1: Automated "Happy Path" Testing**

- **Tool:** Jest + Maestro.
- **Scope:** Unit tests for all business logic (e.g., Feature #23 Age Calculation, #49 Milk Allocation).
- **Gate:** PRs cannot merge without passing these tests.

### **Level 2: "Chaos" Network Testing**

- **Tool:** Network Link Conditioner.
- **Protocol:** Testers must use the app with the network simulator set to **"100% Packet Loss"** and **"High Latency (2G Edge)"**.
- **Success Metric:** The app must *never* show a white screen. "Retry" buttons must appear where appropriate.

### **Level 3: The "Low-End Device" Benchmarks**

- **Device:** Samsung Galaxy J2 (or equivalent 2GB RAM device).
- **Metrics:**
  - **Cold Start:** < 3 seconds.
  - **List Scroll:** Maintain 60fps with 500 animal cards.
  - **Sync:** Uploading 50 records must consume < 5% battery.

---

## **4.4 Deployment & Rollout**

We will use a **Phased Rollout** to manage risk.

1. **Phase A: Internal Alpha (Sprint 8)**
   - **Audience:** Developers & Internal Stakeholders.
   - **Method:** Sideloaded APKs.
2. **Phase B: "Village Beta" (Sprint 10)**
   - **Audience:** 50 Trusted Farmers in Banaskantha.
   - **Method:** Google Play Internal Track.
   - **Goal:** Validate "Real World Data" (e.g., unusual names, extreme milk values).
3. **Phase C: Regional Soft Launch (Sprint 12)**
   - **Audience:** Gujarat Region Only.
   - **Method:** Production Play Store Release.
4. **Phase D: National Rollout (Post-Launch)**
   - **Audience:** All India.

---

### **Project Handover Complete**

This concludes the **Comprehensive Handoff Document** for Dairy Sathi V11.4.6. You now have:

1. **The Vision:** Offline-first, AI-powered herd management.
2. **The Architecture:** Detailed specs for Database, Sync, and UI.
3. **The Plan:** A 12-Sprint roadmap to build 87 features.

**Next Immediate Step:** The engineering team should begin **Sprint 0** (Environment Setup).

Would you like me to generate the **User Stories for Sprint 1 (Foundation)** to officially kick off the development process?