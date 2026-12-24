**User**: Given response in app technical specification document format.

Write a detailed specifications for how app should manage of pregnency prolapse verious scenarios ?

**Gemini**: This is an excellent architectural question. Modeling a severe biological event like a pregnancy prolapse requires careful coordination between the Health, Reproduction, and Alert modules to ensure the animal's lifecycle state remains biologically accurate while prioritizing veterinary intervention.

Here is the detailed technical specification for managing pregnancy prolapse scenarios within the Dairy Sathi framework, adhering to the established business rules and validation logic.

---

### 📄 TECHNICAL SPECIFICATION: PREGNANCY PROLAPSE MANAGEMENT

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી) **Module:** Health & Reproduction State Machine Intersect **Reference Schema:** v3.2.0

#### 1. System Overview & Classification

In the Dairy Sathi ecosystem, a prolapse (Vaginal or Uterine) is classified as a **Severe/Critical Health Event** that directly intersects with the **Reproductive State Machine**. Because a prolapse can happen before, during, or after calving, the system must dynamically route the data based on the animal's current `production_stage` and the outcome of the event.

#### 2. Scenario 1: Pre-Calving Vaginal Prolapse (Pregnancy Maintained)

This scenario occurs when a pregnant animal experiences a prolapse prior to her expected calving date, but the pregnancy is not lost.

- **Data Entry Trigger:** User logs a Health/Treatment record for an animal currently in the "Pregnant" production stage.
- **AI Symptom Detection:** If the user describes symptoms of a prolapse (or uses keywords like "mass protruding," "prolapse"), the AI content filter bypasses standard advice and immediately displays: "🚨 URGENT: Contact veterinarian immediately".
- **Severity Enforcement:** The system requires the severity to be logged as "Severe" or "Critical".
- **24-Hour Protocol (Business Rule):** Because the severity is Critical, if no treatment update is recorded within 24 hours, the system auto-generates a Red Priority Alert: "Severe Health Issue - No Treatment".
- **State Impact:** The animal's `production_stage` remains "Pregnant".

#### 3. Scenario 2: Uterine Prolapse During/Post-Calving (Complication)

This scenario occurs when the prolapse happens concurrently with the birthing process. It is handled directly within the Calving Form workflow.

- **Data Entry Trigger:** User selects "Record Calving".
- **Complications Tracking:** Within the Calving form, the user inputs this data into the "Complications During Calving" text area.
- **Examples Provided:** The UI explicitly lists "Uterine prolapse" as an example of a complication to guide the farmer.
- **Veterinary Mandate:** If a complication like a prolapse is recorded, the "Mother's Health After Calving" field should logically be marked as "Poor" or "Critical", and the "Was Veterinarian Involved?" boolean should be set to "Yes".
- **State Impact:** Normal calving automation proceeds. The mother's status changes from "Pregnant" to "Recently Calved" for the 7-day transition period.

#### 4. Scenario 3: Prolapse Leading to Biological Auto-Termination (Pregnancy Loss/Abortion)

This is the most complex scenario, representing a prolapse that results in the loss of the fetus (abortion). The system must execute "Category C: Status Auto-Correct" and "Retroactive Changes" to clean up the data timeline.

- **Data Entry Trigger:** User records an abortion/pregnancy loss via the Health module or by changing the PD Test result/Pregnancy status.
- **Status Reversion (Auto-Correct Logic):** The system immediately reverts the animal's `production_stage` from "Pregnant" to "Open".
- **Dry Period Cancellation:** If the animal was already in her Dry Period awaiting calving, the system executes the "Pregnancy Lost After Dry Period Initiated" rule. It automatically cancels and dismisses all pending dry period alerts (Phase 1, 2, or 3).
- **Production Continuation:** If the animal was previously milking before the aborted pregnancy, her status remains "Milking" (she does not go to Dry, and continues production normally).
- **Alert Generation:** A new alert is auto-generated: "Breeding Recommended," queuing the animal for re-breeding consideration once she has biologically recovered.
- **Activity Log:** The system silently logs: "\[Animal Name\] pregnancy status changed. Dry period cancelled. Animal remains in production.".

#### 5. Offline Fallback & Diagnostics

If the farmer is offline in a rural area when a prolapse occurs, the system's hybrid offline-first architecture must still provide emergency guidance.

- **Symptom Checker:** If the Gemini AI API is unavailable, the application switches to the JavaScript-based decision tree symptom checker.
- **Logic Branch:** Selecting symptoms like "visible mass" or "discharge" via the checkboxes will trigger the offline rules engine to output a critical warning and advise immediate veterinary assistance, utilizing local cache data.

---

**Next Steps for Implementation:** To ensure this logic integrates smoothly with your front-end components, would you like me to map out the exact IndexedDB (Dexie.js) transaction batch required to execute the Scenario 3 (Pregnancy Loss) status reversion safely?

**User**: My meaning of prolapse is pregnency lost or auto abanment .

**Gemini**: Understood. If we define a prolapse strictly as an event resulting in **Pregnancy Loss, Auto-Abortion, or Biological Auto-Termination**, the system's role shifts entirely to the "Status Auto-Correct & Clean-up" workflow. The application must execute a synchronized cascade to update the reproductive timeline, adjust lactation expectations, and cancel irrelevant future alerts.

Here is the revised technical specification tailored specifically to the Pregnancy Loss/Abortion scenario.

---

### 📄 TECHNICAL SPECIFICATION: PREGNANCY PROLAPSE (PREGNANCY LOSS / ABORTION)

**Project Name:** Dairy Sathi (તમારા ડેરીનો સાથી) **Module:** Health & Reproduction State Machine Intersect (Auto-Termination Logic) **Reference Schema:** v3.2.0

#### 1. System Overview & Trigger Event

This specification defines the system behavior when a pregnancy prolapse results in the biological auto-termination (loss) of the fetus.

- **Data Entry Trigger:** The workflow is initiated when the farmer logs a health event indicating an abortion/prolapse or manually updates a positive PD (Pregnancy Diagnosis) test result to negative post-confirmation.
- **Health Severity:** The event is classified as "Severe" or "Critical" in the Health Module. If no veterinary treatment or cost is recorded within 24 hours, the system triggers a Red Priority "Severe Health Issue No Treatment" alert.

#### 2. Status Reversion (Auto-Correct Logic)

The system must immediately perform retroactive corrections to ensure the animal's biological timeline remains accurate.

- **Reproductive State Update:** The system automatically reverts the animal's `production_stage` from "Pregnant" to "Open".
- **Breeding History Update:** The previously successful Artificial Insemination (AI) record is retroactively marked as failed to ensure accurate conception rate analytics.

#### 3. Dry Period Alerts & Schedule Cancellation

A pregnancy loss fundamentally alters the preparation for the next lactation cycle. The system executes the specific "Pregnancy Lost After Dry Period Initiated" rule.

- **Alert Dismissal:** The system immediately and automatically cancels all pending or active Dry Period alerts, including Phase 1 (Preparation), Phase 2 (Active Drying), and Phase 3 (Dry Confirmed).
- **Calving Alerts:** Any queued "Calving Expected" alerts (which were scheduled 280-310 days from the AI date) are instantly removed from the dashboard.

#### 4. Production Continuation Protocol

Because the pregnancy was lost before a new calving event occurred, a new lactation cycle cannot begin.

- **State Impact:** If the animal was actively milking prior to the aborted pregnancy, her production status remains strictly as "Milking".
- **Restriction:** The animal does not transition to a "Dry" or "Recently Calved" state. She continues on her current lactation curve.

#### 5. Notification & Audit Logging

To maintain data transparency without overwhelming the user, the database silently logs the automated clean-up actions.

- **Activity Log Execution:** The backend generates an automated audit entry in the Recent Activities feed stating: "\[Animal Name\] pregnancy status changed. Dry period cancelled. Animal remains in production." or "Pregnancy status changed - dry period alerts cancelled".
- **Push Notification:** A local notification is sent to the device: "\[Animal Name\] pregnancy status changed. Dry period cancelled.".

#### 6. Post-Recovery Breeding Cycle

Once the acute prolapse/abortion is logged, the system transitions to recovery monitoring.

- **Future Planning Alert:** A new alert is auto-generated: "Breeding Recommended," which queues the animal for re-breeding consideration once she has biologically recovered.
- **Anestrus Monitoring:** The animal returns to the standard "Open" pool. If she does not exhibit heat or get bred within the standard 120-day window, she will trigger a "Barren Status Warning" for further veterinary investigation.

**User**: How app should be manges pregnency loss, auto abortion or biological Auto termination.

Think deep, step by step, then answer.

**Gemini**: Managing a biological anomaly like **Pregnancy Loss, Auto-Abortion, or Biological Auto-Termination** is one of the most complex workflows in a livestock management system. In the Dairy Sathi application, this event requires the system to execute a "Retroactive Cascade."

Because the animal's biological timeline has abruptly changed, the app must safely dismantle the future events it predicted (calving, drying) without destroying the historical data (insemination costs, past milk yields).

Here is the deep, step-by-step technical breakdown of how the Dairy Sathi app manages this scenario.

---

### Phase 1: The Trigger Event (Data Capture)

The system must first recognize that a termination has occurred. This can happen via two distinct entry points in the offline-first interface:

1. **Reproductive Correction (PD Override):** The farmer goes to an animal previously marked as "Confirmed Pregnant" and adds a new Pregnancy Diagnosis (PD) test resulting in "Negative," or updates a historical positive PD test to "Negative" (often noting "Abortion" in the method/notes).
2. **Health Module Trigger:** The farmer logs a "Severe" or "Critical" health event with symptoms/diagnosis of "Abortion" or "Prolapse".

### Phase 2: State Machine Reversion (The Biological Auto-Correct)

Once the trigger is saved to the local IndexedDB, the Client-Side Computation Engine immediately executes **Validation Category C (Status Auto-Correct)**.

1. **Production Stage Update:** The animal's `production_stage` is immediately stripped of the "Pregnant" tag. It is forcibly reverted to **"Open"** (ready for breeding) or a custom **"Aborted"** temporary status depending on veterinary needs.
2. **Breeding Ledger Correction:** The Artificial Insemination (AI) record that initially caused the pregnancy is retroactively updated. Its `is_successful` boolean is flipped to `false`.
3. **Conception Analytics:** The farm's overall "Conception Rate" percentage is recalculated in the background to reflect this failed pregnancy, ensuring the Dashboard Analytics remain accurate.

### Phase 3: The Alert & Schedule Cleanup (Ghost Alert Prevention)

A pregnancy loss means all preparation for the upcoming birth is now invalid. To prevent confusing the farmer with "Ghost Alerts," the Alert Engine performs a purge.

1. **Calving Alerts Destroyed:** Any queued "Calving Expected" alerts (which were scheduled 280-310 days from the original AI date) are instantly removed from the active alerts table.
2. **Dry Period Cancellation:** If the abortion happens late in the pregnancy, the system invokes the specific **"Pregnancy Lost After Dry Period Initiated"** rule. All Phase 1 (Preparation), Phase 2 (Active Drying), and Phase 3 (Dry Confirmed) alerts are auto-dismissed.

### Phase 4: Lactation & Production Continuation

This is a critical biological rule the app must enforce: *A pregnancy loss is not a calving event.*

1. **No Lactation Reset:** The system explicitly blocks the `lactation_number` from incrementing. Lactation 3 does not become Lactation 4 because a full term was not reached.
2. **Milking Curve Continuation:** If the animal was actively "Milking" prior to the abortion, she remains strictly as "Milking". She continues on her current, declining lactation curve.
3. **Dry Status Trap:** If she had already been dried off (Status: "Dry") before the abortion, she will not magically produce milk again. The system keeps her in a "Dry" state, but she is now "Dry and Open" (a highly unprofitable state), heavily flagging her for management review.

### Phase 5: Automated Audit Logging

To maintain data transparency without requiring the farmer to manually type out what happened, the backend processes a silent audit.

1. **Activity Log Generation:** The system auto-generates a system log in the Recent Activities feed: *"Pregnancy status changed for \[Animal Name\]. Dry period and calving alerts cancelled."*
2. **Tagging:** This log is badged as **AUTO-GENERATED** (Green background) so farm managers know the system executed this cleanup, not a farm worker making a mistake.

### Phase 6: Post-Recovery & Future Path

The system shifts from "Pregnancy Management" to "Recovery & Re-breeding".

1. **Health Follow-up:** Because a late-term abortion is a severe health event, a Yellow Priority **"Health Issue Follow-up"** alert is generated to ensure the farmer checks for uterine infections (Metritis) over the next 7-14 days.
2. **Anestrus (Barren) Clock Reset:** The animal is placed back into the "Open" pool. The system starts a 120-day countdown. If she does not biologically recover and exhibit a new heat cycle within those 120 days, she will trigger an Orange Priority **"Barren Status Warning"**, prompting the farmer to consider culling her to prevent further financial drain.

**User**: Simulate pregnency loss during early, mid,  late and during transition period phases of pregnency. How app handle it.

**Gemini**: To deeply understand how the Dairy Sathi app handles pregnancy loss, we must look at it through the lens of the **Reproductive State Machine**. In dairy farming, the economic and biological impact of losing a pregnancy drastically changes depending on *when* it happens.

The application is programmed with strict "Biological Guardrails" to handle these phases differently. Here is the step-by-step technical simulation of how the Dairy Sathi app manages pregnancy loss across the four distinct physiological phases.

---

### Phase 1: Early Embryonic Death / Early Loss (0 - 90 Days)

*At this stage, the animal was recently inseminated, and a Pregnancy Diagnosis (PD) test may have just confirmed her pregnant. She is actively milking at peak or mid-lactation.*

**1. The Trigger (Data Entry):**

- **Automatic Heat Return:** The farmer observes the cow mounting others and logs a "Heat Observation" in the app.
- **Vet Check:** The veterinarian performs a 60-day recheck and finds the animal empty, logging a Negative PD test.

**2. System Execution (The Auto-Correct):**

- **The "Auto-Fail" Protocol:** If the trigger was a Heat Observation logged 18+ days after an Insemination, the system bypasses manual entry and *automatically* marks the previous AI record as `Failed` and sets the PD Result to `Negative`.
- **State Reversion:** The animal's `production_stage` is instantly reverted from "Pregnant" back to "Open".
- **Production Continuation:** Because she is in early lactation, her milk curve is unaffected. She remains in the "Milking" state.
- **Alert Generation:** A Yellow priority alert is generated: *"Re-breed \[Animal Name\] - Conception Failed."*

### Phase 2: Mid-Term Abortion (90 - 200 Days)

*The cow is well into her pregnancy and mid-to-late lactation. The loss is physically visible (e.g., expulsion of a small fetus).*

**1. The Trigger (Data Entry):**

- The farmer navigates to the **Health Module** and logs a new Health Issue.
- **Symptoms:** "Abortion/Miscarriage."
- **Severity:** Marked as "Severe."

**2. System Execution (Retroactive Clean-up):**

- **Reproductive Engine Reversal:** The system reaches back into the database and updates the AI record that caused this pregnancy, flipping `is_successful` to `False`.
- **Analytics Adjustment:** The farm's overall "Conception Rate" percentage on the main Dashboard immediately drops, accurately reflecting the biological failure.
- **Ghost Alert Purge:** The queued "Calving Expected" alert (which was hiding in the database waiting for month 9) is permanently destroyed.
- **Health Escalation:** Because this is a severe biological event, if the farmer does not log a Veterinary Treatment within 24 hours, the app escalates a **Red Priority Alert:** *"Severe Health Issue - No Treatment."*

### Phase 3: Late-Term Abortion (200 - 260 Days)

*This is an economic danger zone. The cow was likely approaching her "Dry Off" date, or the farmer had already stopped milking her to prepare for calving.*

**1. The Trigger (Data Entry):**

- Health Event logged: "Late Term Abortion" or "Pregnancy Prolapse".
- PD Status manually overridden to "Negative/Aborted".

**2. System Execution (The "Dry Status Trap"):**

- **Dry Period Cancellation:** The system executes the specific *“Pregnancy Lost After Dry Period Initiated”* rule. All Phase 1, Phase 2, and Phase 3 "Dry Off" alerts are instantly canceled.
- **The "Dry & Open" Trap:** This is the app's most critical economic feature. If the farmer had *already* dried the cow off (Status: Dry) before she aborted, **she will not magically produce milk again**. The app rigidly enforces biological reality:
  - Her status becomes **"Dry AND Open"**.
  - The app immediately flags her with an **Orange Warning Badge**. A cow that is eating feed but neither producing milk nor growing a calf is a severe financial drain. The app pushes her to the top of the "Attention Required" list.
- **Heifer Clause:** If this was a Heifer (never calved before), the system explicitly blocks her from transitioning to an "Adult Cow". She remains classified as a Heifer because a full-term calving event never occurred.

### Phase 4: Transition Period Loss (260+ Days / Near Calving)

*The cow is fully dry, her udder is bagging up, and calving is expected within days. A stillbirth, severe prolapse, or late abortion occurs.*

**1. The Trigger (Data Entry):**

- The farmer opens the **Calving Form** (because the event mirrors a birth) but logs the Calf Status as "Stillborn" or notes severe "Mother Complications" (Prolapse).
- *Alternatively*, logged purely as a Critical Health Event (Abortion).

**2. System Execution (Lactation Protection):**

- **Lactation Number Constraint:** The system explicitly **blocks the** `lactation_number` **from incrementing**. Lactation 3 does not become Lactation 4 because a viable term was not completed.
- **Milking State Decision:** \* If the event was close enough to full-term that the cow actually *comes into milk* (which happens biologically in very late abortions), the farmer must manually transition her status to "Milking".
  - The app will prompt: *"Is this animal producing milk despite pregnancy loss?"*
- **Anestrus Clock Reset:** The animal is placed back into the "Open" pool. A background 120-day timer starts. If she does not biologically recover from the trauma and exhibit a new heat cycle within 120 days, she will trigger an **Orange Priority "Barren Status Warning"**, prompting the farmer to consider culling her.

---

### Summary of System Behavior

By handling pregnancy loss through this phased, deterministic approach, Dairy Sathi ensures that **data rot** (e.g., the app expecting a cow to calve when she aborted 4 months ago) is entirely eliminated. It forces the digital twin of the farm to immediately match the biological reality of the barn.

**User**: From all our discussion and complete conversation, create a complete detailed technical specifications for pregnancy loss.

**Gemini**: Here is the complete, consolidated **Technical Specification Document (TSD)** for managing Pregnancy Loss (Auto-Abortion, Biological Auto-Termination, and Severe Prolapse) within the Dairy Sathi application.

This document synthesizes all system triggers, biological phases, database interactions, and UI/UX behaviors required for developers to implement this highly complex workflow.

---

# 📄 TECHNICAL SPECIFICATION: PREGNANCY LOSS & BIOLOGICAL AUTO-TERMINATION

**Project:** Dairy Sathi (તમારા ડેરીનો સાથી)
**Module:** Reproductive State Machine & Health Intersect
**Schema Version:** v3.2.0
**Target:** IndexedDB (Client-Side) / Firebase Firestore (Cloud)

## 1. System Overview & Definition

In the Dairy Sathi ecosystem, "Pregnancy Loss" encompasses early embryonic death, mid-term abortion, late-term pregnancy prolapse, and biological auto-termination.

Because the application functions as a highly rigid biological state machine, a pregnancy loss is classified as a **Critical Retroactive Event**. The system must safely dismantle future scheduled events (Ghost Alerts) and revert the animal's physiological timeline without destroying historical data (like insemination costs).

## 2. The Trigger Entry Points

The system must initiate the "Auto-Correct Cascade" whenever data is entered via one of three distinct triggers:

1. **Reproductive PD Override:** The user manually updates an existing Pregnancy Diagnosis (PD) record from "Positive" (Pregnant) to "Negative" (Not Pregnant).
2. **Health Module Trigger:** The user logs a Health/Treatment event categorized as "Abortion," "Miscarriage," or "Pregnancy Prolapse," with Severity marked as "Severe" or "Critical."
3. **Automated Biological Trigger (Heat Return):** The user logs a "Heat Observation" 18+ days after an Artificial Insemination (AI) event. The system infers early embryonic death.

---

## 3. Phased Execution Logic (Gestation-Aware Handling)

The economic and biological impact of losing a pregnancy changes based on the gestation day. The application utilizes "Biological Guardrails" to handle the loss differently across four phases.

### Phase 1: Early Embryonic Death (0 - 90 Days)

*Context: Animal was recently inseminated; actively milking.*

- **The "Auto-Fail" Protocol:** The system automatically retroactively updates the `ai_records` table, flipping the target AI's `is_successful` boolean to `false`.
- **State Reversion:** The animal's `production_stage` reverts strictly from "Pregnant" back to "Open".
- **Production Logic:** Because the animal is in early/mid-lactation, her `production_stage` remains "Milking". She continues on her current milk curve.
- **Alert Generation:** Triggers a Yellow Priority Alert: *"Re-breed \[Animal Name\] - Conception Failed."*

### Phase 2: Mid-Term Abortion (90 - 200 Days)

*Context: Confirmed pregnancy lost; physical expulsion.*

- **Analytics Adjustment:** The farm's "Conception Rate" percentage on the Dashboard is instantly recalculated downward.
- **Ghost Alert Purge:** The system queries the `alerts` table and permanently deletes the pending "Calving Expected" alert associated with this animal.
- **Health Escalation:** Triggers a Red Priority Alert: *"Severe Health Issue - No Treatment"* if a corresponding veterinary expense/treatment is not logged within 24 hours of the abortion event.

### Phase 3: Late-Term Abortion / Prolapse (200 - 260 Days)

*Context: Animal was approaching or had already started her Dry Period.*

- **Dry Period Cancellation:** The system executes the specific `Pregnancy_Lost_After_Dry_Period` rule. All pending Phase 1, 2, and 3 Dry Period alerts are instantly hard-deleted.
- **The "Dry & Open" Economic Trap:** \* If the animal had *already* been dried off (`production_stage` = "Dry"), the system explicitly **blocks** her from returning to "Milking" (biologically impossible without a full-term birth).
  - Her compound status becomes **"Dry AND Open"**.
  - The system flags her with an **Orange Warning Badge** on the Dashboard, highlighting her as a severe financial drain (consuming feed, producing zero milk, growing no calf).
- **Heifer Clause:** If the animal is a "Heifer" (never calved), the system actively blocks the transition to "Cow". She remains a Heifer.

### Phase 4: Transition Period Loss / Stillbirth (260+ Days)

*Context: Animal is fully bagged up; loss mirrors a birth event.*

- **Data Entry Routing:** The farmer uses the standard **Calving Form**, but selects Calf Status: "Stillborn/Died" and Mother Complications: "Prolapse/Abortion".
- **Lactation Protection (CRITICAL):** The system completely **blocks the** `lactation_number` **from incrementing**. (e.g., Lactation 3 does not become 4 because full term was not achieved).
- **Milking State Override:** A dynamic UI prompt appears: *"Is this animal producing milk despite the pregnancy loss?"* If 'Yes', the system manually forces her into a new "Milking" state to track the anomaly curve.

---

## 4. Background System Cleanup & Data Integrity

To prevent data corruption ("Data Rot"), the Client-Side Computation Engine must execute the following IndexedDB (Dexie.js) batch transactions silently.

### A. Alert Table Purge

```javascript
// System Logic Representation
Delete from 'alerts' where 'animal_id' == target_animal 
AND 'alert_type' IN ('Calving_Expected', 'Dry_Off_Phase_1', 'Dry_Off_Phase_2', 'PD_Test_Due')
```

### B. The Anestrus (Barren) Clock Reset

- The animal is pushed back into the "Open" (ready to breed) population pool.
- The system initiates a background **120-day timer**.
- If no new "Heat Observation" or "AI Record" is logged within 120 days of the abortion event, the system generates an Orange Priority **"Barren Status Warning"**, advising the farmer to cull/sell the animal.

### C. Automated Audit Logging (Non-Destructive Transparency)

The farmer must not be forced to manually type explanations for backend changes. The system automatically creates an entry in the `activity_log` table:

- **Type:** `system_auto_correct`
- **Message:** *"Pregnancy status auto-corrected to Not Pregnant due to \[Abortion/Heat Return\]. Future calving and dry period alerts have been cancelled."*
- **UI Badge:** This activity card receives a green "AUTO-GENERATED" tag so farm managers know the system executed the cleanup, not a farm worker making a deletion error.

---

## 5. Offline Fallback & Validation Feedbacks

Because Dairy Sathi operates in intermittent 2G/3G rural areas, this entire specification relies on local IndexedDB execution.

- **UI Feedback:** If a user tries to record a "Dry Off" event for an animal that has just suffered an abortion, the app utilizes **Level 1 Validation (Hard Block)**.
- **Error Message:** Displays a red UI toast: *"Action Blocked: This animal's pregnancy was recently terminated. She cannot be dried off for an expected calving."*
- **Symptom Checker:** If the farmer is offline and uses the built-in Health Diagnostic tool, selecting symptoms like "blood discharge" and "visible mass" will bypass AI processing and instantly trigger the hardcoded offline rule: *"🚨 URGENT: Probable Prolapse/Abortion. Seek immediate veterinary assistance."*

**User**: Integrate this enhance technical specifications:

Got it. Here is the fully enhanced and biologically grounded TSD for Pregnancy Loss in Dairy Sathi.

---

# 📄 TECHNICAL SPECIFICATION: PREGNANCY LOSS & BIOLOGICAL AUTO-TERMINATION

**Project:** Dairy Sathi (તમારા ડેરીનો સાથી) **Module:** Reproductive State Machine & Health Intersect **Schema Version:** v3.2.0 **TSD Version:** v2.0 (Enhanced) **Target:** IndexedDB via Dexie.js (Client-Side) / Firebase Firestore (Cloud Sync)

---

## 1. System Overview & Definition

In the Dairy Sathi ecosystem, "Pregnancy Loss" encompasses early embryonic death, mid-term abortion, late-term pregnancy prolapse, and biological auto-termination. The system also recognizes a critical fifth category absent from the original spec: **Mummification** (fetal death without expulsion, most common 3–5 months gestation), which requires distinct handling because the animal shows no outward signs of loss and may remain in a falsely-pregnant state indefinitely.

Because the application functions as a highly rigid biological state machine, a pregnancy loss is classified as a **Critical Retroactive Event**. The system must safely dismantle future scheduled events (Ghost Alerts) and revert the animal's physiological timeline **without destroying historical data** (like insemination costs, PD test records, or veterinary expenses).

**Species Differentiation (Critical for Accuracy):** The original spec used generic gestation figures. Dairy Sathi must enforce species-aware constants throughout all pregnancy loss logic:

| Parameter | Cow (Bos taurus/indicus) | Buffalo (Bubalus bubalis) |
| --- | --- | --- |
| Full gestation | 280 days | 310 days |
| Dry period | 60–75 days | 75–90 days |
| Phase boundary: Early | 0–90 days | 0–100 days |
| Phase boundary: Mid | 91–200 days | 101–220 days |
| Phase boundary: Late | 201–260 days | 221–280 days |
| Phase boundary: Transition | 261+ days | 281+ days |
| Post-loss anestrus window | 45–90 days | 60–120 days |
| Heat return post-loss | 18–25 days (if early) | 20–30 days (if early) |

All phase boundary checks must use `species` field from the `animals` table and `server_normalized_at` for day calculations.

---

## 2. The Trigger Entry Points

The system initiates the **Auto-Correct Cascade** from five distinct trigger pathways (original spec had three; two critical real-world triggers were missing):

**Trigger 1 — Reproductive PD Override:** User manually updates an existing `pregnancy_tests` record from `result: Pregnant` to `result: Not Pregnant`. The linked `ai_records.pd_test_result` must simultaneously update to `Negative`. The cascade fires only if the updated PD record was the most recent positive test for that animal; editing an older superseded PD record should generate a warning but not trigger cascade.

**Trigger 2 — Health Module Trigger:** User logs a `health_records` entry with `condition_name` IN (`Abortion`, `Miscarriage`, `Pregnancy Prolapse`, `Retained Placenta with Fetal Death`, `Mummified Fetus Expelled`) AND `severity` IN (`Severe`, `Critical`). For `Moderate` severity with condition `Abortion`, system shows a confirmation dialog: *"Does this indicate pregnancy has been lost? \[Yes, mark pregnancy lost\] \[No, pregnancy continues\]"* before cascade fires. This prevents false cascade on threatened-abortion cases that resolve.

**Trigger 3 — Automated Biological Trigger (Heat Return):** User logs a `heat_records` entry where `heat_date` is 18+ days after the most recent `ai_records.ai_date` for that animal and `ai_records.pd_test_result` is still `Pending`. System infers early embryonic death. For buffalo, the threshold is 20+ days. System must first confirm no PD test has already returned `Positive` before inferring loss — if positive PD exists, heat observation instead triggers a **suspected abortion alert** rather than silent cascade.

**Trigger 4 — Manual Farmer Declaration (NEW):** A dedicated "Report Pregnancy Loss" button in the animal's Breeding section, accessible at any stage. This is the most common real-world pathway in rural Gujarat where farmers observe the event directly (expelled fetus, placenta on ground) but no health treatment is logged because they managed it themselves. Requires: `loss_date` (required), `estimated_gestation_days` (optional — helps determine phase), `loss_type` (enum: `Abortion/Stillbirth/Mummification/Prolapse/Unknown`), `fetal_size_observed` (enum: `None/Small/Medium/Large/Full Term` — farmer's visual estimate as proxy for gestation), `treatment_sought` (boolean), `notes`.

**Trigger 5 — Natural Service (Bull Mating) Failure (NEW):** If farm uses natural service (`ai_records.bull_type = Natural_Service`) and a heat is detected 18+ days post-service, the same early embryonic death logic applies. Original spec only addressed AI insemination. Natural service is common in Gujarat's mixed farming operations.

---

## 3. Pre-Cascade Validation (Missing from Original Spec)

Before executing the Auto-Correct Cascade, the system must perform a mandatory validation pass to prevent erroneous cascade on edge cases:

**3.1 Confirm Active Pregnancy Exists:** Query `ai_records` for the animal: must find a record where `pd_test_result = Positive` AND `expected_calving_date > server_normalized_at`. If no active confirmed pregnancy exists, suppress cascade and log: *"Pregnancy loss reported but no active pregnancy found for \[Animal\]. Logged as health event only."*

**3.2 Multiple AI Check (Critical for Data Integrity):** If the animal has multiple AI records (repeat breedings), cascade must identify and target only the AI record linked to the active positive pregnancy — not the most recent AI record by date. Link path: `pregnancy_tests.ai_id → ai_records.ai_id`. This prevents incorrectly invalidating a prior successful conception record.

**3.3 Gestation Day Calculation:** `gestation_days = (loss_date_server_normalized - ai_date_server_normalized)` from the linked AI record. This drives all phase routing logic below. If `loss_date` is not explicitly provided (Triggers 2 and 3), use `health_records.onset_date` or `heat_records.heat_date` as the proxy loss date.

---

## 4. Phased Execution Logic (Species-Aware & Biologically Accurate)

### Phase 1: Early Embryonic Death (Cow: 0–90 days / Buffalo: 0–100 days)

*Context: Fertilisation occurred but embryo failed to implant or develop. Animal is almost certainly still milking. No visible fetal expulsion in most cases under 45 days.*

**Biological Reality Additions:**

- Under 45 days, farmers rarely observe any physical signs. Loss is usually inferred from heat return. The system must communicate this clearly to avoid the farmer believing they "missed" visible signs.
- Repeat early embryonic death (3+ occurrences on same animal) is a clinically significant flag for uterine disease, nutritional deficiency (negative energy balance), or genetic issues with the bull/semen.

**System Actions:**

- **Auto-Fail Protocol:** Set `ai_records.pd_test_result = Negative` and `ai_records.is_successful = false` for the linked AI record.
- **State Reversion:** `animals.production_stage` reverts from `Pregnant` to `Open`. The `Milking` sub-status is preserved — she continues her current lactation curve without interruption. The `current_lactation_start_date` is NOT changed.
- **Voluntary Waiting Period (VWP) Awareness (NEW):** The system calculates days since last calving. If `(server_normalized_at - current_lactation_start_date) < 60 days`, re-breed alert is suppressed for the remainder of the VWP. Alert message changes to: *"Conception Failed for \[Animal Name\]. Re-breeding recommended after \[VWP end date\] (Voluntary Waiting Period)."* Breeding before 60 DIM (days in milk) reduces conception rates significantly — this is standard dairy herd management.
- **Alert Generated:** Yellow Priority — *"Conception Failed: Re-breed \[Animal Name\]. Estimated heat return in 18–25 days (cow) / 20–30 days (buffalo)."*
- **Repeat Failure Flag (NEW):** If this is the 3rd or more consecutive failed AI for this animal (query `ai_records` where `animal_id = target AND is_successful = false` ordered by `ai_date`), upgrade alert to Orange Priority and add advisory: *"⚠️ \[Animal Name\] has failed conception 3 times consecutively. Consider veterinary reproductive examination before re-breeding."*

### Phase 2: Mid-Term Abortion (Cow: 91–200 days / Buffalo: 101–220 days)

*Context: Established pregnancy lost with physical fetal expulsion. This is the most economically damaging phase — significant semen cost, veterinary cost, and lost production potential already incurred. Post-abortion uterine infection (metritis) risk is very high in this window.*

**Biological Reality Additions:**

- Retained placenta is extremely common after mid-term abortion (more so in buffalo than cattle). The original spec did not account for this as a secondary health risk that must be proactively flagged.
- The animal's uterus needs a clinical clean period (involuation) of 30–60 days before re-breeding is safe. The original spec did not enforce this — re-breeding immediately post-abortion is a major management error that Dairy Sathi should actively prevent.
- Brucellosis is a key differential diagnosis for mid-term abortion in India and is a zoonotic risk (transmissible to humans handling the fetus/placenta). The system should flag this possibility.

**System Actions:**

- **Analytics Adjustment:** Farm's `conception_rate` on dashboard recalculates downward. This is a client-side computation on the `ai_records` table (successful / total × 100) — no stored field needed.
- **Ghost Alert Purge:** Hard-delete from `alerts` table: `alert_type IN (Calving_Expected, Dry_Off_Phase_1, Dry_Off_Phase_2, Dry_Off_Phase_3, PD_Test_Due)` for `animal_id = target`.
- **Uterine Involuation Block (NEW):** Set `animals.earliest_rebreed_date = loss_date + 45 days` (cow) or `loss_date + 60 days` (buffalo). This field is a new addition to the `animals` schema. If farmer attempts to log a new `heat_records` or `ai_records` entry before this date, system shows a **Category C Status Conflict Warning**: *"\[Animal Name\] aborted on \[date\]. Uterine recovery requires at least 45 days. Safe re-breeding window opens on \[earliest\_rebreed\_date\]. Breeding now significantly reduces conception chances."* User can override with reason (Category B behavior) but cannot hard-block since some farmers/vets may choose earlier intervention.
- **Retained Placenta Alert (NEW):** System auto-generates a 24-hour follow-up alert: *"Check if \[Animal Name\] has expelled placenta after abortion. Retained placenta causes severe infection if not treated within 24 hours. Contact veterinarian if placenta not expelled."* Priority: Orange. This alert persists until either (a) user confirms placenta expelled, or (b) a `health_records` entry for `Retained Placenta` is logged.
- **Brucellosis Advisory (NEW):** System displays a one-time dismissible information banner: *"⚠️ Mid-term abortions can indicate Brucellosis — a disease transmissible to humans. Avoid contact with expelled fetus/fluid without gloves. Consult veterinarian about testing. \[Dismiss\]"* This is informational only, not an alert card.
- **Health Escalation Alert:** Red Priority if no `health_records` entry exists within 24 hours of abortion event. Message: *"No treatment recorded after \[Animal Name\]'s abortion. Post-abortion complications are common. Log veterinary visit or treatment."*
- **Production Stage:** Animal reverts to `Open`. If she was in mid-lactation and actively milking, `Milking` status is preserved. If she had already been dried off (which is biologically possible in this phase for animals whose dry period was scheduled early), see Phase 3 Dry & Open trap logic below.

### Phase 3: Late-Term Abortion / Prolapse (Cow: 201–260 days / Buffalo: 221–280 days)

*Context: Fetus is large and fully formed. Physical expulsion is traumatic. The dam has likely already been dried off or is approaching dry-off. This is the most physically dangerous phase for the animal.*

**Biological Reality Additions:**

- Uterine prolapse (uterus physically exiting the body) is a veterinary emergency with a 1–4 hour survival window without intervention. The original spec treated prolapse generically. Dairy Sathi must differentiate **pregnancy prolapse** (fetal membranes only) from **uterine prolapse** (entire uterus everted), as the latter requires emergency escalation.
- Animals that lose a late-term pregnancy frequently suffer from hypocalcaemia (milk fever), ketosis, and severe metritis simultaneously. These secondary conditions often kill the animal within days if untreated.
- The "Dry & Open" economic trap is correctly identified in the original spec and is one of the most important financial flags in the entire application.

**System Actions:**

- **Prolapse Type Differentiation (NEW):** When Trigger 2 fires with `condition_name = Pregnancy Prolapse`, system shows a mandatory sub-classification: *"What type of prolapse? \[Vaginal/Cervical Prolapse\] \[Uterine Prolapse (uterus visible outside body)\]"*. If `Uterine Prolapse` selected, system immediately displays a full-screen **Emergency Alert**: *"🚨 UTERINE PROLAPSE IS A VETERINARY EMERGENCY. Call veterinarian IMMEDIATELY. Keep the uterus moist and clean. Do not attempt to replace it without veterinary guidance. Every minute matters."* This bypasses all normal cascade flow and fires first.
- **Dry Period Cancellation:** Hard-delete alerts: `alert_type IN (Dry_Off_Phase_1, Dry_Off_Phase_2, Dry_Off_Phase_3, Calving_Expected, PD_Test_Due)` for `animal_id = target`.
- **The Dry & Open Economic Flag:**
  - If `animals.production_stage = Dry` at time of loss: Animal is blocked from returning to `Milking`. Status becomes compound: `production_stage = Dry`, `breeding_status = Open`, `economic_flag = Dry_And_Open`.
  - Dashboard displays **Orange Warning Badge** on animal card with tooltip: *"Non-productive: Consuming feed, producing no milk, carrying no calf."*
  - A new **Culling Advisory Alert** is generated (Orange Priority): *"\[Animal Name\] is Dry & Open — consuming resources with no production. Assess for re-breeding feasibility or plan for sale/culling."*
  - The earliest\_rebreed\_date logic from Phase 2 applies here too (60–75 days post-loss for cow, 75–90 days for buffalo).
- **Heifer Clause:** If `animals.age_group = Heifer` (never calved), block transition to `Cow` status. `age_group` remains `Heifer`. `lactation_number` remains 0.
- **Secondary Illness Alert Cluster (NEW):** System auto-generates a 48-hour monitoring alert: *"\[Animal Name\] is at high risk for Milk Fever, Ketosis, and Metritis following late-term loss. Monitor appetite, temperature, and mobility closely for 7 days. Log any symptoms immediately."*

### Phase 4: Transition Period Loss / Stillbirth (Cow: 261+ days / Buffalo: 281+ days)

*Context: Gestation is essentially complete. The physiological impact on the dam mirrors a normal birth. The key difference is calf viability, and in the case of severe prolapse, dam survival.*

**Biological Reality Additions:**

- **Partial Lactation After Stillbirth:** The original spec correctly notes that some animals milk after stillbirth, and the system should allow manual entry into Milking state. However, it understates the importance: in many Gir, Kankrej, and Surti (buffalo) animals, milk letdown requires calf presence or stimulation. Farmers in Gujarat commonly use calf skin stuffing (a traditional practice) to stimulate milk letdown after calf death. The system should not assume automatic milking — it should always ask.
- **Colostrum Waste Tracking:** In a stillbirth, colostrum produced in the first 3–5 days cannot be sold (not suitable for human consumption standards in most cooperatives). The system should prompt a `waste_spoilage` entry for this period with `waste_reason = colostrum_no_calf`.
- **Lactation Quality Curve:** A post-stillbirth lactation curve is physiologically different (lower peak, shorter duration) from a normal post-calving curve. The system cannot currently model custom curves, but should tag this lactation with `lactation_type = Post_Loss` for analytics separation so it does not skew the farm's average lactation performance.

**System Actions:**

- **Data Entry Routing:** Farmer uses the standard **Calving Form** with: `calf_status = Stillborn` or `calf_status = Died_Shortly_After`, and `mother_complications = Prolapse` or `mother_complications = None`. The pregnancy loss cascade is initiated from within the calving form handler, not the health module.
- **Lactation Number Block:** `lactation_number` does NOT increment. This is a hard rule enforced in the calving form's post-save handler: `if (calf_status IN ['Stillborn', 'Died_Shortly_After'] AND mother_complications = 'Prolapse') { skip_lactation_increment = true }`. Note: if calf is born alive but dies within 24 hours from causes unrelated to the birth, lactation DOES increment — this distinction must be captured in `calf_status` options.
- **Milking State Prompt:** *"Is \[Animal Name\] producing milk despite the loss?"* \[Yes — Begin Milk Tracking\] \[No — Skip for Now, I'll check later\]. If Yes: `production_stage = Milking`, `lactation_type = Post_Loss` (new field), `current_lactation_start_date = calving_date`. If No: `production_stage = Open`, alert set for 7-day follow-up check.
- **Colostrum Waste Prompt (NEW):** If milking = Yes: *"The first 3–5 days of milk after calf loss is colostrum. Will you be recording this as waste/unsellable?"* \[Yes — Log as Waste\] auto-creates `production_records` entry with `waste_reason = colostrum_no_calf` for days 1–4. \[No — I will sell it\] allows normal recording (some cooperatives accept it; system should not block).
- **Uterine Prolapse Emergency Check:** Same emergency escalation as Phase 3 if `mother_complications = Prolapse`.

---

## 5. Mummification — The Missing Fifth Category (NEW)

*Fetal mummification occurs when a fetus dies in utero (typically 3–5 months gestation) but is not expelled. The uterus retains the desiccated fetus, sometimes for months. The animal shows no heat return, no obvious illness, and may appear pregnant. This is relatively common in buffalo (Murrah) and is frequently misdiagnosed as a continuing pregnancy in rural settings.*

**Detection Triggers:**

- PD test at expected date returns negative or inconclusive despite prior positive — flag for mummification possibility.
- Animal reaches or passes expected calving date with no calving event — system generates a **Missed Calving Alert** (Red Priority) at `expected_calving_date + 7 days`: *"\[Animal Name\] has not calved \[7\] days past expected date. Verify pregnancy status immediately — possible mummification or retained fetus."*
- Farmer explicitly selects `loss_type = Mummification` in the Manual Declaration trigger.

**System Actions:**

- Phase routing: Use `gestation_days_at_detection` (calculated from original AI date) to determine which phase's cleanup logic to apply.
- **No Heat Return Expected:** Unlike abortion, mummification does not cause the animal to return to heat. Do NOT generate a heat return prediction alert. Instead, note: *"Mummification typically suppresses heat return. Veterinary intervention (Prostaglandin treatment) is usually required to expel the mummified fetus and restore cycling."*
- **Veterinary Required Alert:** Red Priority — *"Mummification suspected for \[Animal Name\]. Veterinary examination required. Medical treatment needed to expel retained fetus and restore reproductive cycling."*
- All other cascade logic (ghost alert purge, AI record invalidation, dry period cancellation) follows the applicable phase rules.

---

## 6. Background System Cleanup & Data Integrity

The Client-Side Computation Engine executes the following Dexie.js batch transactions silently using `server_normalized_at` for all timestamp comparisons, consistent with the v3.2.0 schema.

### 6.1 Alert Table Purge (Refined Logic)

```javascript
// Phase-aware purge — only delete alerts relevant to the lost pregnancy
// Step 1: Identify the target pregnancy's linked alert IDs
const linkedAlerts = await db.alerts
  .where('animal_id').equals(target_animal_id)
  .and(a => a.linked_ai_id === target_ai_id)  // Only purge alerts tied to THIS pregnancy
  .and(a => ['Calving_Expected', 'Dry_Off_Phase_1', 'Dry_Off_Phase_2',
             'Dry_Off_Phase_3', 'PD_Test_Due'].includes(a.alert_type))
  .toArray();

// Step 2: Hard delete (non-restorable — ghost alert purge is permanent)
await db.alerts.bulkDelete(linkedAlerts.map(a => a.alert_id));
```

**Critical addition:** The purge is scoped to `linked_ai_id = target_ai_id`. If an animal has records from multiple pregnancies, alerts from prior resolved pregnancies must not be deleted. The original spec's unscoped delete-by-animal-id risked deleting unrelated alerts.

### 6.2 Cache Invalidation (NEW — Required for v3.2.0)

Consistent with the Dairy Sathi query cache system, the cascade must invalidate affected query cache entries:

```javascript
// Invalidate dashboard stats (conception rate changed)
// Invalidate animal profile cache (status changed)
// Invalidate breeding history cache
const affectedQueryTypes = ['dashboard_stats', 'animal_profile', 'breeding_history', 'alert_list'];
await db.query_cache
  .where('farmer_id').equals(farmer_id)
  .and(c => affectedQueryTypes.includes(c.query_type))
  .delete();
```

### 6.3 Animal Summary Batch Write (NEW — Required for v3.2.0)

Consistent with v3.2.0's animal summary atomicity pattern, the cascade must update the `animals` table summary fields in a single batch:

```javascript
await db.animals.update(target_animal_id, {
  production_stage: new_production_stage,        // Phase-determined
  breeding_status: 'Open',
  last_breeding_date: null,                       // Clear (no active pregnancy)
  expected_calving_date: null,                    // Clear ghost calving date
  earliest_rebreed_date: calculated_rebreed_date, // Phase 2+
  economic_flag: economic_flag_value,             // 'Dry_And_Open' if applicable
  lactation_type: lactation_type_value,           // 'Post_Loss' if Phase 4 milking
  summary_last_updated: server_normalized_at_now  // Staleness marker
});
```

### 6.4 Anestrus (Barren) Clock — Biologically Corrected

The original spec set a universal 120-day timer. This is biologically inaccurate and operationally misleading.

**Corrected Logic:**

| Scenario | Clock Duration | Rationale |
| --- | --- | --- |
| Phase 1 loss (early embryonic) | 60 days | Animal likely returns to heat within 18–25 days; 60 days without heat = anestrus concern |
| Phase 2 loss (mid-term) | 90 days | Uterine involuation takes 45–60 days; 90 days without heat after that = concern |
| Phase 3 loss (late-term) | 120 days | Extended recovery; 120 days total post-loss without heat = Barren Warning |
| Phase 4 loss (transition/stillbirth) | 90 days from calving date | Mirrors standard post-calving VWP + involuation window |
| Mummification | Does not apply | Heat suppressed by retained fetus; veterinary action required regardless |

The Barren Status Warning remains Orange Priority. Message updated to: *"\[Animal Name\] has not returned to heat in \[X\] days following pregnancy loss. Possible anestrus or reproductive disorder. Veterinary examination recommended before further breeding investment."*

### 6.5 Automated Audit Logging (Non-Destructive)

Consistent with Dairy Sathi's `activity_log` schema, the cascade auto-creates:

```
Type: system_auto_correct
Subtype: pregnancy_loss_cascade
animal_id: target_animal_id
ai_id: target_ai_id (linked pregnancy)
gestation_days_at_loss: calculated integer
loss_phase: 'Phase_1' | 'Phase_2' | 'Phase_3' | 'Phase_4' | 'Mummification'
loss_trigger: 'PD_Override' | 'Health_Module' | 'Heat_Return' | 'Manual_Declaration' | 'Natural_Service_Failure'
alerts_deleted: [list of deleted alert_ids]
fields_updated: ['production_stage', 'breeding_status', 'expected_calving_date', ...]
Message: "Pregnancy status auto-corrected to Not Pregnant. Loss detected at [X] days gestation
          via [trigger]. [N] future alerts cancelled. Uterine recovery period set to [date]."
UI Badge: "🤖 AUTO-GENERATED" (green tag — distinguishes system action from user deletion)
```

---

## 7. Offline Fallback, Validation Feedback & Edge Cases

### 7.1 Full Offline Execution

All cascade logic executes entirely against local IndexedDB with no network dependency. The cascade is queued in the sync queue (`priority: Critical`) and pushed to Firebase when connectivity restores. This is consistent with Dairy Sathi's offline-first architecture.

### 7.2 Hard Block Validations

**Dry-Off Block Post-Abortion:** `Level 1 Hard Block` — if user attempts to record a Dry-Off event within 7 days of a logged abortion/pregnancy loss: *"Action Blocked: \[Animal Name\]'s pregnancy was recently terminated. A dry-off period requires an active pregnancy near term. This action is not valid."*

**Re-breeding Block During Involuation:** `Level 2 Warning + Override` (not hard block) — if user attempts to log AI or heat observation before `earliest_rebreed_date`: *"Warning: \[Animal Name\]'s uterus may not have fully recovered from the recent pregnancy loss. Earliest recommended re-breeding date: \[date\]. Breeding now may reduce conception success."* Override allowed with mandatory reason — consistent with Category B validation architecture.

**Lactation Increment Block:** `Level 1 Hard Block` (post-save handler) — if `calf_status = Stillborn AND mother_complications = Prolapse`, the calving form handler must not increment `lactation_number`. This is enforced in code, not just UI, to prevent the data corruption silently.

### 7.3 Offline Symptom Checker (Expanded)

When the farmer is offline and uses the built-in Health Diagnostic tool, the following hardcoded offline rules fire:

| Symptoms Selected | Offline Rule Fired |
| --- | --- |
| Blood discharge + visible mass | 🚨 URGENT: Probable Abortion/Prolapse. Seek immediate veterinary help. |
| Uterus visible outside body | 🚨 EMERGENCY: Uterine Prolapse. Call veterinarian NOW. Keep moist. |
| No heat return 30+ days post-AI + no PD done | ⚠️ Possible early pregnancy loss or silent heat. Log PD test when veterinarian available. |
| Foul-smelling discharge + fever + dullness | 🚨 URGENT: Probable Metritis (uterine infection) post-loss. Antibiotic treatment required. |
| Distended abdomen + no calf + past due date | ⚠️ Possible mummification or retained fetus. Veterinary examination required. |

### 7.4 Sync Conflict Resolution for Cascade Records

Because the cascade writes multiple records simultaneously (animal update, alert deletes, activity log, cache invalidation), the sync queue must treat the entire cascade as a single atomic operation tagged with a shared `cascade_id`. If any component fails to sync, the entire cascade is retried — not individual components — to prevent partial-sync data corruption. Consistent with Dairy Sathi's 5-attempt exponential backoff retry logic.

---

## 8. New Schema Fields Required (Delta from v3.2.0)

The following additions to the `animals` table are required to support this enhanced spec:

| Field | Type | Default | Purpose |
| --- | --- | --- | --- |
| `earliest_rebreed_date` | date (nullable) | null | Blocks/warns premature re-breeding post-loss |
| `economic_flag` | enum (nullable) | null | `Dry_And_Open`, `Repeat_Breeder`, null |
| `lactation_type` | enum (nullable) | null | `Normal`, `Post_Loss`, null — for analytics |
| `consecutive_ai_failures` | integer | 0 | Triggers repeat-failure advisory at 3+ |
| `last_pregnancy_loss_date` | date (nullable) | null | For anestrus clock calculation |
| `last_pregnancy_loss_phase` | enum (nullable) | null | Phase 1–4 or Mummification |

The `health_records` table requires one addition:

| Field | Type | Default | Purpose |
| --- | --- | --- | --- |
| `prolapse_type` | enum (nullable) | null | `Vaginal`, `Cervical`, `Uterine` — for emergency escalation routing |

---

## 9. Alert Summary Table (All Pregnancy Loss Alerts)

| Alert | Type | Priority | Auto-Dismiss | Dismissible? |
| --- | --- | --- | --- | --- |
| Conception Failed — Re-breed | reproductive | Yellow | Never | Yes |
| Conception Failed — VWP Active | reproductive | Yellow | At VWP end date | Yes |
| Repeat Breeder Warning (3+) | reproductive | Orange | Never | Yes |
| Retained Placenta Check | health | Orange | 24 hrs | No — requires confirmation |
| Brucellosis Advisory Banner | informational | — | 7 days | Yes (one-time) |
| No Post-Abortion Treatment | health | Red | 24 hrs | No |
| Uterine Involuation Warning | reproductive | Yellow | At rebreed date | Yes |
| Dry & Open Culling Advisory | economic | Orange | Never | Yes |
| Late-Term Secondary Illness Monitor | health | Orange | 7 days | Yes |
| Uterine Prolapse Emergency | health | Red (full-screen) | Never | No — requires vet confirmation |
| Missed Calving (Mummification) | reproductive | Red | Never | No |
| Mummification Vet Required | health | Red | Never | No |
| Barren Status Warning | reproductive | Orange | Never | Yes |
| Post-Loss Milking Follow-up | production | Yellow | 7 days | Yes |

---

This enhanced specification integrates with Dairy Sathi's existing v3.2.0 schema, dual-timestamp architecture, offline-first execution model, query cache invalidation system, and Category A–F validation framework without requiring any breaking schema changes beyond the delta fields listed in Section 8.

**Gemini**: Specification successfully integrated. The Dairy Sathi Master Architecture has been updated to reflect **TSD Version 2.0 (Enhanced) for Pregnancy Loss & Biological Auto-Termination**.

This is a massive structural upgrade from the baseline V11.4.6 logic. By introducing strict species-aware biological constants, caching invalidation, and addressing real-world edge cases like Mummification and Natural Service, the State Machine is now significantly more robust.

Here is the confirmation log of the architectural upgrades now permanently committed to the project context:

### ⚙️ SYSTEM INTEGRATION LOG: V2.0 UPGRADES

**1. Schema Deltas Applied (v3.2.0 + V2.0 Patch)** The following fields have been officially appended to the data models to support the new cascade logic:

- `animals` table: Added `earliest_rebreed_date`, `economic_flag`, `lactation_type`, `consecutive_ai_failures`, `last_pregnancy_loss_date`, and `last_pregnancy_loss_phase`.
- `health_records` table: Added `prolapse_type` (`Vaginal`, `Cervical`, `Uterine`) for emergency routing.

**2. State Machine & Biological Constants Hardened**

- **Species-Awareness:** Gestation, dry periods, and involuation logic are now strictly bifurcated by `Bos taurus/indicus` (Cow) and `Bubalus bubalis` (Buffalo).
- **Voluntary Waiting Period (VWP):** Phase 1 losses now intelligently respect the 60-day post-calving VWP before prompting re-breeding.
- **Uterine Involution Block:** The new 45-day (cow) / 60-day (buffalo) physical recovery lock prevents dangerous premature re-breeding after mid/late-term abortions (Category C Validation).

**3. Trigger Expansion**

- Upgraded from 3 to 5 entry points, critically adding **Manual Farmer Declaration** (handling cases where no vet was called) and **Natural Service Failure** (expanding beyond just AI).

**4. The "Mummification" Protocol**

- Successfully added the 5th loss category. The system now correctly handles "silent" fetal deaths by suppressing heat return alerts, generating Red Priority missed-calving alerts, and mandating veterinary intervention.

**5. IndexedDB & Offline Sync Integrity**

- **Cache Invalidation:** Added the crucial step to purge `query_cache` (Dashboard stats, animal profiles) to instantly reflect the loss offline.
- **Scoped Alert Purge:** Fixed a critical bug from the previous spec. The alert purge is now safely scoped via `linked_ai_id = target_ai_id` to prevent deleting alerts from older, resolved pregnancies.
- **Atomic Transactions:** The entire cascade (Animal update + Alert deletes + Activity Log + Cache purge) is now bundled into a single Dexie.js transaction with a unified `cascade_id` for safe syncing to Firebase.

---

**Next Steps for Development:** The backend logic and database schemas are now fully mapped for this scenario. Would you like to proceed by drafting the **Zod Validation Schemas** for the new "Manual Farmer Declaration" form, or outline the specific **UI/UX modal flows** for the new Uterine Prolapse Emergency trigger?

**User**: Ingest below given specification into our project:

This will be long and precise. Writing now.

---

# DAIRY SATHI — PREGNANCY LOSS MANAGEMENT

### Module Code: PLM | Schema Version: v3.4.0 | Feature Addition to V11.4.6

---

## 1. MODULE OVERVIEW

**Feature Name:** Pregnancy Loss Management **Module Code:** PLM **Schema Addition:** v3.4.0 (adds 1 new table, modifies 2 existing tables, adds 5 fields to animals, adds 1 field to ai\_records) **New Tables:** 1 (pregnancy\_loss\_records) **Modified Tables:** 2 (animals — 5 new fields; ai\_records — 1 new field) **Tables Unchanged:** All remaining 20 tables from v3.2.0 plus 2 from INS module (v3.3.0) **New Alert Types:** 5 (total alert types becomes 21, was 16 after INS module) **New Activity Types:** 2 (total activity types becomes 18, was 16 after INS module) **New Screens:** 2 (Record Pregnancy Loss Form, Pregnancy Loss Detail) **Existing Screens Modified:** 4 (Animal Profile, Show All Activities, Show All Alerts, Dashboard) **Quick Actions Modified:** Animal Profile Quick Actions gains 1 item (total becomes 15, was 14 after INS module)

**Purpose:** Enable rural dairy farmers to record and manage pregnancy losses across all gestational stages, track associated health complications (retained placenta, infection, disease), generate time-critical alerts, plan re-breeding, detect herd-level disease patterns, and maintain a complete reproductive history — all fully offline-capable and integrated into the existing animal management, alert, activity, financial, and AI workflows defined in V11.4.6 and V9.0.

**Target Context:** Gujarat rural farmers experience pregnancy loss across all gestational stages. Early embryonic death (EED) is common and often undetected — the cow silently returns to estrus after embryo reabsorption. Mid-term and late-term abortions carry serious health risks (retained placenta, metritis, Brucellosis). Brucellosis is endemic in Gujarat, is zoonotic, and is legally notifiable under Indian animal disease law. Stillbirth and premature delivery trigger the same physiological lactation response as normal calving — the dam enters production regardless of calf survival. Government schemes (Rashtriya Pashudhan Bima Yojana, state variants) may cover certain losses through the insurance module (INS).

---

## 2. LOSS TYPE CLASSIFICATION

The app classifies pregnancy loss into 7 types. Gestational age at loss is auto-computed from the linked `ai_records.ai_date` to `loss_date`. Because cows (280-day gestation) and buffaloes (310-day gestation) have different term lengths per V11.4.6 Section 5.2 biological rules, late-stage thresholds are species-specific. Early-stage thresholds are identical across species as clinical risk begins at the same gestational day regardless of term length.

**Type 1 — Early Embryonic Death (EED)** Applicable: All species. Gestational day 1–45. The embryo fails to implant or is reabsorbed. No visible fetal material. No discharge. The cow silently returns to estrus. Detected only when a re-check (pregnancy test) shows Open status after a prior Positive confirmation, or when the farmer observes heat return and suspects a failed pregnancy. No retained placenta risk. No herd disease concern. Minimal health impact to dam. Lowest urgency classification.

**Type 2 — Early Abortion** Applicable: All species. Gestational day 46–90. Small fetus may be passed. Vaginal discharge present. Dam shows mild to moderate discomfort for 1–2 days. Retained placenta risk is low but begins to appear at the upper end of this range. Brucellosis testing is recommended. Re-breeding wait: 60 days minimum.

**Type 3 — Mid-Term Abortion** Applicable: All species. Gestational day 91–180. Recognizable fetus is passed. Significant discharge. Retained placenta risk is high (greater than 50% of cases). Metritis (uterine infection) follows rapidly if placenta is not expelled within 24 hours. Brucellosis is a primary differential diagnosis. Lab sample collection is warranted. Other herd animals are at exposure risk. Dam must be observed closely for 5–7 days. Re-breeding wait: 60–75 days after confirmed uterine recovery.

**Type 4 — Late-Term Abortion** Cow (day 181–259), Buffalo (day 181–289). Near-full-term fetus delivered. Severe physical trauma to dam. Retained placenta is almost certain. Metritis without veterinary treatment will occur within 24–48 hours. Emergency veterinary attendance is required. Brucellosis is the primary suspect and is a legally notifiable disease under Indian animal disease regulations. Aborted material is biohazardous. All herd animals that shared space must be assessed. Economic loss is severe — insurance claim is likely applicable. Re-breeding wait: 75–90 days minimum with veterinary clearance.

**Type 5 — Stillbirth** Cow (day 260 to term + 14 days), Buffalo (day 290 to term + 14 days). Calf born dead at or near full term. The dam is in the transition period. Dam enters lactation regardless — she produces colostrum then milk whether or not a live calf is born. Production\_stage transitions from Dry or Pregnant to Recently\_Calved exactly as in a live birth. A `calving_record` must be created alongside the `pregnancy_loss_record` because the delivery itself is a calving event per V11.4.6's calving\_records table design. Highest metabolic risk period for dam: milk fever, ketosis, displaced abomasum. Delivery complications must be captured.

**Type 6 — Premature Live Birth** Cow (day 230–259), Buffalo (day 260–289). Calf born alive but before full term. Calf viability is uncertain and depends on gestational age and breed. Triggers creation of a new animal record for the calf. Dam enters lactation — same transition as Stillbirth. A `calving_record` is also created. Calf care workflow is activated for the new animal record.

**Type 7 — Therapeutic (Elective) Termination** Applicable: All species. Any gestational day. Deliberately induced by a veterinarian (prostaglandin injection or equivalent). No disease investigation required. No herd exposure concern. No government reporting obligation. Retained placenta risk applies by gestational age using the same thresholds as Types 2–4. Reason must be documented. Veterinarian name and visit date are required.

---

## 3. DATABASE SCHEMA v3.4.0

### 3.1 New Table: pregnancy\_loss\_records

**Purpose:** Stores one record per pregnancy loss event per animal. An animal may have multiple records across its lifetime.

**ID and Common Fields:** Follows V11.4.6 universal convention. `id` is a Firebase Auto-ID (20-character base62 pushID, lexicographically sortable, 72-bit entropy). All common fields apply: `created_at`, `updated_at`, `user_recorded_at` (device local time ISO 8601 with timezone, for UI display), `server_normalized_at` (UTC normalized time, for chronological validation and conflict resolution per dual-timestamp architecture), `firebase_synced` (boolean), `device_last_modified` (device\_id string).

`id` — Firebase Auto-ID. Primary key.

`farm_id` — String. Foreign key referencing farmers table. Required. Used for sync scoping and multi-device conflict resolution.

`animal_id` — String. Foreign key referencing animals table. Required. Cannot be null. Links to the dam that lost the pregnancy.

`ai_record_id` — String. Foreign key referencing `ai_records` table. Nullable. Links to the specific `ai_record` (insemination event) that resulted in this pregnancy. When populated, `ai_records.outcome` on that linked record is updated on save. Null when the farmer has no insemination record entered for this animal (grandfathered records scenario — see Section 4.14).

`loss_type` — Enum: Early\_Embryonic\_Death, Early\_Abortion, Mid\_Term\_Abortion, Late\_Term\_Abortion, Stillbirth, Premature\_Live\_Birth, Therapeutic\_Termination. Required.

`loss_date` — Date (ISO 8601 date, no time component). Required. For EED: the date of the re-check showing Open. For abortions: the date fetal material was passed or found. For Stillbirth and Premature\_Live\_Birth: the delivery date. Cannot be a future date (validated against `server_normalized_at`). Cannot be before the `ai_date` of the linked `ai_record` (validated using `server_normalized_at` per Category B rules in V11.4.6 Section 5.3).

`loss_time` — Time (HH:MM format). Nullable. Particularly important for Stillbirth and Late\_Term\_Abortion where retained placenta urgency is calculated from time of delivery.

`gestational_age_days` — Integer. Required. Auto-calculated as (`loss_date` minus `ai_records.ai_date`) in calendar days when `ai_record_id` is populated. Manually entered when `ai_record_id` is null. Drives `loss_type` auto-suggestion and all downstream threshold logic. Species-aware display: shown as "Day 127 — 18 weeks, 1 day."

`gestational_age_source` — Enum: Auto\_Calculated, Manually\_Entered, Vet\_Estimated. Records the origin of the gestational age value. Affects confidence indicator on the detail screen.

`loss_stage_label` — String. Stored denormalization of the stage label computed from `gestational_age_days` and species at save time. Examples: "Early Embryonic Death", "Mid-Term Abortion", "Late-Term Abortion." Stored to avoid repeated computation on display.

`detection_method` — Enum: Re\_Check\_Not\_Pregnant, Fetal\_Material\_Found, Clinical\_Signs\_Observed, Vet\_Diagnosis, Lab\_Confirmed, Dam\_Delivered. Required. How the loss was discovered. Re\_Check\_Not\_Pregnant is the primary detection method for EED. Dam\_Delivered is used for Stillbirth and Premature\_Live\_Birth.

`cause_suspected` — Enum: Brucellosis, BVD, IBR, Leptospirosis, Neospora, Nutritional\_Deficiency, Heat\_Stress, Trauma, Genetic, Hormonal, Mummification, Unknown, Other. Nullable. Primary suspected cause at time of recording.

`cause_confirmed` — Enum (same values as `cause_suspected`). Nullable. Populated when lab results confirm the cause. Stored separately from `cause_suspected` to track the full diagnostic journey.

`cause_notes` — String. Optional. Maximum 300 characters. Additional cause context or qualifier.

`clinical_signs` — Array of enum: Vaginal\_Discharge, Fetal\_Material\_Passed, Abdominal\_Straining, Fever, Lethargy, Reduced\_Feed\_Intake, Restlessness, Milk\_Drop, Swollen\_Vulva, None\_Observed. Multi-select. Nullable. Not applicable for EED or Therapeutic\_Termination.

`fetal_material_condition` — Enum: Not\_Applicable, Fresh, Autolyzed\_Decomposed, Mummified, Partial\_Not\_All\_Passed. Nullable. Not\_Applicable for EED. Mummified triggers a sub-flow described in Section 4.6.

`retained_placenta` — Enum: No, Yes, Unknown, Not\_Applicable. Required for `gestational_age_days` greater than or equal to 90. Not\_Applicable stored for EED (day 1–45). Unknown is available — farmer must select it if uncertain rather than leaving null. Unknown triggers Alert 17 as a precaution.

`retained_placenta_resolved_date` — Date. Nullable. Populated when retained placenta is confirmed expelled naturally or treated. Auto-clears Alert 17 (Retained Placenta Check).

`placenta_safe_disposal_confirmed` — Boolean. Nullable. For Mid-Term, Late-Term, and Therapeutic\_Termination types with `gestational_age_days` greater than 90. Records farmer confirmation that aborted material was safely disposed of (buried deep, burned, or collected by veterinarian).

`veterinary_involved` — Boolean. Required.

`vet_name` — String. Nullable. Required when `veterinary_involved` is true. Required by form validation for Therapeutic\_Termination type.

`vet_contact` — String. Nullable. Maximum 15 characters.

`vet_visit_date` — Date. Nullable. Required for Therapeutic\_Termination.

`treatment_given` — String. Nullable. Maximum 500 characters. Medications administered, procedures performed.

`brucellosis_test_ordered` — Enum: Yes, No, Not\_Required, Pending. Required for `gestational_age_days` greater than or equal to 90. For EED and Therapeutic\_Termination: Not\_Required is the default and the field is hidden. For Mid\_Term\_Abortion and Late\_Term\_Abortion: Not\_Required is disabled as a selectable option (the farmer must make an active decision to order or decline).

`brucellosis_test_result` — Enum: Positive, Negative, Inconclusive, Pending. Nullable. Populated when test result is received.

`brucellosis_test_date` — Date. Nullable.

`lab_name` — String. Nullable. Maximum 100 characters. Name of diagnostic laboratory.

`lab_reference_number` — String. Nullable. Maximum 50 characters. Lab's sample tracking number.

`lab_result_pending` — Boolean. Default false. When true, a follow-up reminder badge appears on the Animal Profile Card 4 header and in Show All Activities.

`quarantine_applied` — Boolean. Default false. True when animal is isolated due to disease suspicion.

`quarantine_start_date` — Date. Nullable. Date isolation began.

`quarantine_end_date` — Date. Nullable. Date quarantine was lifted by veterinarian.

`government_reporting_required` — Boolean. Auto-set to true when `loss_type` is Late\_Term\_Abortion or Stillbirth AND (`cause_suspected` is Brucellosis OR `cause_confirmed` is Brucellosis). Farmer can override. Displayed as a legal compliance notice on the detail screen.

`government_reporting_done` — Boolean. Default false. Farmer confirms report was filed with local Animal Husbandry officer.

`herd_exposure_assessed` — Boolean. Default false. For Mid-Term and Late-Term types. Farmer confirms all other animals that shared space with the affected animal have been checked.

`is_twin_pregnancy` — Boolean. Default false.

`surviving_twin_confirmed` — Boolean. Nullable. Applicable when `is_twin_pregnancy` is true. When true, the pregnancy is NOT closed — the animal's `production_stage` remains Pregnant and a note is appended. When false or null alongside `is_twin_pregnancy` true, the standard pregnancy closure cascade applies.

`delivery_assistance_required` — Boolean. Nullable. Applicable for Stillbirth and Premature\_Live\_Birth only.

`delivery_presentation` — Enum: Normal\_Anterior, Breech\_Posterior, Lateral, Transverse, Unknown. Nullable. Applicable for Stillbirth and Premature\_Live\_Birth only.

`linked_calving_record_id` — String. Nullable. For Stillbirth and Premature\_Live\_Birth: populated when a `calving_record` is created from the post-save prompt. Links the pregnancy loss event to its corresponding delivery record in the `calving_records` table.

`calf_animal_id` — String. Nullable. For Premature\_Live\_Birth: populated when a new animal record is created for the premature calf. Links to the `animals` table entry for that calf.

`therapeutic_termination_reason` — Enum: Wrong\_Bull\_Genetic\_Concern, Dam\_Health\_Concern, Overcrowded\_Calving\_Season, Economic\_Decision, Other. Nullable. Required when `loss_type` is Therapeutic\_Termination.

`therapeutic_termination_medication` — String. Nullable. Maximum 200 characters. Medication used (typically prostaglandins). Optional — not all farmers know the medication name.

`rebreeding_cleared_date` — Date. Nullable. Auto-calculated at save time based on `loss_type`, `gestational_age_days`, `retained_placenta`, and species. Drives Alert 20 (Re-Breeding Recommended). Farmer can override with a later date if their veterinarian advises extended recovery.

`insurance_policy_id` — String. Nullable. Populated when exactly one active insurance policy exists for this animal at time of recording. Left null when zero or multiple active policies exist. Not an auto-filed claim — farmer navigates to the INS module to file.

`status_history` — Array of JSON objects. Append-only audit trail. Each entry: `status_value`, `changed_date` (ISO 8601), `changed_by_device_id`, `note` (optional string). Captures all status transitions for `brucellosis_test_result` and `quarantine_applied` changes over time.

`notes` — String. Optional. Maximum 1000 characters.

`sync_status` — Enum: Synced, Pending, Conflict. Managed by the sync engine.

`is_deleted` — Boolean. Default false. Soft delete with 30-day restoration window per V11.4.6 recursive soft delete protection policy. Decrementing `animals.lifetime_pregnancy_loss_count` occurs on soft delete within the restoration window.

`schema_version` — String. Value "3.4.0". Used for migration tracking.

---

### 3.2 Modifications to Existing Tables

**Table: animals — 5 new fields**

All 5 fields are additive. No existing fields are changed. Default values ensure zero disruption to existing animal records.

`repeat_breeder_flag` — Boolean. Default false. Auto-set to true when the animal reaches the Repeat Breeder threshold (3 or more `pregnancy_loss_records`, or 3 or more `ai_records` with `outcome` of Open\_No\_Conception for the same animal). Once set to true, cleared only when a `health_record` of category Reproductive\_Examination is created for the animal and explicitly noted as cleared by farmer. Displayed as a persistent orange warning banner on Animal Profile Card 4: Breeding History.

`lifetime_pregnancy_loss_count` — Integer. Default 0. Auto-incremented when a `pregnancy_loss_record` is created for this animal. Auto-decremented when a `pregnancy_loss_record` is soft-deleted within the 30-day restoration window. Never decremented after purge.

`last_pregnancy_loss_date` — Date. Nullable. Default null. Updated on each `pregnancy_loss_record` save to the `loss_date` value of that record. Used for alert generation and for display on Card 4: Breeding History header summary.

`quarantine_flag` — Boolean. Default false. Set to true when `quarantine_applied` on any linked `pregnancy_loss_record` is true AND `quarantine_end_date` on that record is null (quarantine is active). Set back to false when `quarantine_end_date` is populated. Drives the QUARANTINE badge on Animal Profile Card 1 (the primary identity card). This is the most prominent persistent state indicator in the app for this animal — visible without expanding any card.

`dry_ended_early` — Boolean. Default false. Set to true when a `pregnancy_loss_record` is saved for an animal whose `production_stage` was Dry or Pregnant-within-dry-period at the time of save. Supports analytics (distinguishing planned dry period completions from involuntary early terminations). Companion to existing dry period tracking in the `animals` table (`dry_date`, `production_stage`).

`dry_ended_early_reason` — Enum: Pregnancy\_Loss, Premature\_Calving, Other. Nullable. Default null. Populated alongside `dry_ended_early` when set to true.

---

**Table: ai\_records — 1 new field**

`outcome` — Enum: Pregnant, Open\_No\_Conception, Open\_Unknown, Pregnancy\_Lost, Resulted\_In\_Live\_Calving, Resulted\_In\_Stillbirth, Resulted\_In\_Premature\_Birth. Nullable. Default null for all existing `ai_records` — the migration does not backfill historical records. Updated when a `pregnancy_loss_record` is saved with a linked `ai_record_id`: the referenced `ai_record.outcome` is set to the appropriate value (Pregnancy\_Lost for Types 1–4 and 7, Resulted\_In\_Stillbirth for Stillbirth, Resulted\_In\_Premature\_Birth for Premature\_Live\_Birth). Updated to Resulted\_In\_Live\_Calving when a `calving_record` with a live calf is created against this `ai_record` (existing behavior, now made explicit).

---

### 3.3 New Compound Indexes

V11.4.6 base schema has 12 indexes. INS module (v3.3.0) added 5, totaling 17. PLM (v3.4.0) adds 4 more, totaling 21.

**Index 18: farm\_id + animal\_id + loss\_date DESC** Purpose: Animal Profile reproductive history queries. Returns all losses for a specific animal in reverse chronological order. Also used for lifetime loss count verification. Query: "Show all pregnancy losses for Ganga, newest first" Performance target: Under 30ms for 20 loss records per animal.

**Index 19: farm\_id + loss\_date + loss\_type** Purpose: Herd epidemic detection. Counts all losses across the farm in a rolling 30-day window. Runs on every app load and on every save of a `pregnancy_loss_record`. Query: "Count all pregnancy losses farm-wide in the last 30 days" Performance target: Under 50ms for 1000 records.

**Index 20: farm\_id + brucellosis\_test\_result + loss\_date DESC** Purpose: Disease screening compliance queries. Identifies all cases where Brucellosis results are Pending or Positive, sorted by most recent. Used for dashboard disease summary and Alert 18 (Herd Disease Screening) generation. Query: "Show all Brucellosis test results that are pending or positive" Performance target: Under 25ms.

**Index 21: farm\_id + retained\_placenta + loss\_date DESC** Purpose: Retained placenta follow-up tracking. Identifies all cases where `retained_placenta` is Yes or Unknown and `retained_placenta_resolved_date` is null — these are active retained placenta situations requiring follow-up. Query: "Find all unresolved retained placenta cases" Performance target: Under 20ms.

---

### 3.4 MiniSearch Index Extension

`pregnancy_loss_records` fields added to the MiniSearch in-memory index: `loss_type` (tokenized), `cause_suspected` (tokenized), `cause_confirmed` (tokenized), `vet_name` (tokenized), `notes` (tokenized, configurable). Animal name from the linked `animals` record is denormalized into the index at build time. Enables full-text search across reproductive events. Index rebuilds on `pregnancy_loss_record` CRUD operations per existing incremental update strategy. Cross-script transliteration applied via the `transliteration` npm package, consistent with existing MiniSearch implementation.

---

## 4. BUSINESS RULES

### 4.1 Gestational Age Computation and Species-Aware Stage Classification

When `ai_record_id` is populated: `gestational_age_days` is auto-calculated as (`loss_date` − `ai_records.ai_date`) in calendar days using `server_normalized_at` for both dates to ensure timezone-independent chronological accuracy per V11.4.6's dual-timestamp architecture. `gestational_age_source` is set to Auto\_Calculated.

When `ai_record_id` is null: `gestational_age_days` must be entered manually by the farmer. `gestational_age_source` is set to Manually\_Entered. If the animal has a `pregnancy_tests` record with a positive result, the system offers an alternative estimate: the pregnancy test's `days_post_ai` value plus the number of days elapsed since that test date, displayed as a suggestion below the manual entry field. Farmer accepts or overrides.

When a veterinarian provided a gestational age estimate not derived from a recorded AI date: `gestational_age_source` is set to Vet\_Estimated. Farmer enters the value manually.

`loss_type` auto-suggestion from `gestational_age_days` uses species-aware thresholds. Species is read from `animals.species` for the linked animal:

For Cows (gestation = 280 days per V11.4.6 Section 5.2): Day 1–45 → suggest Early\_Embryonic\_Death Day 46–90 → suggest Early\_Abortion Day 91–180 → suggest Mid\_Term\_Abortion Day 181–259 → suggest Late\_Term\_Abortion Day 260 onward → suggest Stillbirth (if dam delivered dead calf) or Premature\_Live\_Birth (if calf born alive before day 260 is captured by the day 230–259 range below) Day 230–259 (within Late\_Term\_Abortion range above) → when farmer selects Premature\_Live\_Birth, system confirms: "Calf born alive at Day \[N\]? This will be recorded as Premature Live Birth."

For Buffaloes (gestation = 310 days per V11.4.6 Section 5.2): Day 1–45 → suggest Early\_Embryonic\_Death Day 46–90 → suggest Early\_Abortion Day 91–180 → suggest Mid\_Term\_Abortion Day 181–289 → suggest Late\_Term\_Abortion Day 290 onward → suggest Stillbirth Day 260–289 → Premature\_Live\_Birth suggestion when farmer selects it

The auto-suggestion is displayed as a highlighted card in the `loss_type` selector with a "Suggested based on Day \[N\]" label. Farmer can select a different type regardless. The suggestion is guidance only — farm staff with direct observation always override the calculation if their assessment differs.

`loss_date` is validated against `ai_records.ai_date`: it cannot be earlier than the insemination date. This is a Category B (Date Logic Error) validation using `server_normalized_at` for both dates. If violation is detected, the warning dialog defined in V11.4.6 Section 5.3 is shown with the message: "Loss date (\[date\] server time) is before the insemination date (\[ai\_date\] server time). This is biologically impossible. Please verify both dates." Override is allowed with mandatory reason entry of maximum 200 characters.

---

### 4.2 Retained Placenta Rules

For `gestational_age_days` less than 90 (EED and most Early Abortions): `retained_placenta` is set to Not\_Applicable and the field is hidden from the form entirely.

For `gestational_age_days` 90–180 (upper Early Abortion and Mid-Term Abortion): `retained_placenta` field is visible and required. A yellow informational box accompanies the field: "Retained placenta risk exists. Check whether the placenta was fully expelled within 12 hours of the loss. If uncertain, select Unknown."

For `gestational_age_days` greater than 180 (Late-Term Abortion, Stillbirth, Premature\_Live\_Birth): `retained_placenta` field is visible, required, and shown with an urgent red guidance box: "Retained placenta is highly likely after a late-stage loss. If not expelled naturally within 12–24 hours, contact your veterinarian immediately. Do not attempt manual removal without veterinary guidance — this causes severe injury and infection." The `retained_placenta_resolved_date` field is also shown below (initially null, editable).

When `retained_placenta` is Yes or Unknown AND `gestational_age_days` is greater than or equal to 90: Alert 17 (Retained Placenta Check) is created and scheduled. If `loss_time` is populated: Alert 17 fires at exactly 18 hours after `loss_time` on `loss_date`, using the device local notification system. If `loss_time` is null: Alert 17 fires at 18 hours after `user_recorded_at`. This scheduling is computed client-side and stored in the alert's `due_date` field as a concrete datetime.

Alert 17 auto-clears when `retained_placenta_resolved_date` is populated on the linked `pregnancy_loss_record`.

---

### 4.3 Brucellosis and Disease Reporting Rules

Brucellosis testing guidance escalates by gestational stage as follows:

For EED (Day 1–45) and Therapeutic\_Termination: `brucellosis_test_ordered` field is hidden. `brucellosis_test_ordered` is stored as Not\_Required automatically.

For Early\_Abortion (Day 46–90): `brucellosis_test_ordered` field is shown with a yellow guidance box: "Brucellosis is a common cause of abortion and can spread to humans through contact with aborted material. Ask your veterinarian whether testing is advisable. Wear gloves when handling any discharge or fetal material." Default selection: Pending. All options including No are selectable.

For Mid\_Term\_Abortion (Day 91–180): `brucellosis_test_ordered` is a required field shown with an orange guidance box using the same safety message above. No and Not\_Required are available but selecting No shows a secondary confirmation dialog: "Are you sure you want to skip Brucellosis testing? This is strongly recommended for mid-term abortions to protect your herd and your family. Tap Skip to proceed, or Cancel to reconsider." Forces a conscious decision.

Cross-reference: V11.4.6's `vaccination_records` table tracks Brucellosis vaccination under `vaccine_name = "Brucellosis"`. Alert 18 (Herd Disease Screening) and Alert 19 (Herd Epidemic) include a contextual note: "Check vaccination records — Brucellosis vaccination history for your herd is available in Health Records." This avoids duplicating information already in the system.

For Late\_Term\_Abortion (Day 181 and above): `government_reporting_required` is auto-set to true. A red critical warning box appears: "Late-term abortions must be reported to your local Animal Husbandry officer under Indian animal disease regulations. Brucellosis testing is required. Do not allow other animals to contact aborted material or birth fluids. Wear gloves at all times and wash hands thoroughly with soap and water. Wear gloves before touching your face or handling food." `brucellosis_test_ordered` is required and Not\_Required is disabled.

When `brucellosis_test_result` is updated to Positive on any `pregnancy_loss_record`:

- `animals.quarantine_flag` for the linked animal is set to true
- `quarantine_applied` on the `pregnancy_loss_record` is set to true
- `quarantine_start_date` is set to the current date
- A separate critical herd alert is generated (distinct from Alert 18, with its own content as described in Section 5.3)
- This critical alert cannot be snoozed or dismissed until `government_reporting_done` is true AND `quarantine_end_date` is set by the farmer (confirming vet clearance)

---

### 4.4 Twin Pregnancy Rules

When `is_twin_pregnancy` is true: a conditional field appears — "Did the other twin survive?" with Yes, No, Unknown options.

If surviving\_twin\_confirmed is Yes: the `pregnancy_loss_record` is created to record the lost twin, but the post-save cascade does NOT close the pregnancy. `animals.production_stage` remains Pregnant. `ai_records.expected_calving_date` is not cleared. Instead, an activity record is created: "One twin lost at Day \[N\]. Surviving twin confirmed. Pregnancy continues." A note is appended to the animal's notes field (up to 500 char limit): "Twin pregnancy — one fetus lost on \[date\] at gestational day \[N\]. Monitoring for surviving twin." All standard health monitoring (retained placenta, disease investigation) still applies for the lost twin.

If surviving\_twin\_confirmed is No or Unknown: the full pregnancy closure cascade applies as described in Section 4.9.

---

### 4.5 Therapeutic Termination Rules

When `loss_type` is Therapeutic\_Termination, the form suppresses the following fields entirely (hidden, not stored): `clinical_signs`, `cause_suspected`, `cause_confirmed`, `brucellosis_test_ordered` (stored as Not\_Required automatically), `herd_exposure_assessed` (stored as Not\_Applicable automatically), `government_reporting_required` (stored as false automatically). All Brucellosis guidance boxes are suppressed.

The following fields become required when `loss_type` is Therapeutic\_Termination: `therapeutic_termination_reason`, `vet_name`, `vet_visit_date`, `veterinary_involved` (auto-set to true and locked to prevent editing).

`therapeutic_termination_medication` is shown as an optional field.

Retained placenta rules still apply in full based on `gestational_age_days` at termination — the same thresholds govern because the physical risk to the dam is identical regardless of whether the loss was elective or spontaneous.

Re-breeding wait period follows the same schedule as spontaneous abortions at the same gestational age (see Section 4.10).

---

### 4.6 Mummified Fetus Rules

When `fetal_material_condition` is Mummified: an orange informational box is shown: "Fetal mummification occurs when the fetus dies in the uterus but is not expelled. The mummified fetus may have been retained for weeks or months. Veterinary assistance is required for removal. The actual date of fetal death is earlier than today — enter your best estimate of when the fetus died in the notes field if known." The `gestational_age_days` field is shown with a note indicating the value should represent gestational age at time of fetal death, not today's date. `gestational_age_source` is set to Vet\_Estimated if the vet provided the estimate, or Manually\_Entered if the farmer estimated. `vet_name` and `vet_visit_date` are flagged as important (orange outline, tooltip: "Veterinary removal required — please record vet visit details").

---

### 4.7 Stillbirth and Premature Live Birth — Calving Record Integration

For `loss_type` Stillbirth and Premature\_Live\_Birth: the delivery is simultaneously a pregnancy loss AND a calving event. V11.4.6's `calving_records` table is designed to capture all delivery events including complications. Both records are required for a complete picture:

- `pregnancy_loss_record` captures: loss context, gestational age, disease investigation, re-breeding planning, insurance notification
- `calving_record` captures: delivery mechanics, calf details (or absence), placenta expelled/retained, dam health post-delivery, veterinary involvement

After the `pregnancy_loss_record` is saved, the post-save success screen prompts: "A delivery occurred — create a Calving Record to capture the birth details?" with \[Yes, Create Now\] and \[Later\] options.

If the farmer taps Yes: the Calving Record form opens pre-filled with `calving_date` = `loss_date`, `mother_id` = `animal_id`, `pd_test_id` = the pregnancy test record linked to the AI record (if found), `placenta_retained` = true when `retained_placenta` on the `pregnancy_loss_record` is Yes, `veterinarian_involved` = `veterinary_involved` from the `pregnancy_loss_record`, `complications_during_calving` pre-filled with the loss type label. For Stillbirth: a note pre-fills in the calf health field: "Stillborn — calf born dead." For Premature\_Live\_Birth: `calf_health` is left editable for farmer entry. On save of the calving\_record, `pregnancy_loss_records.linked_calving_record_id` is updated to the new calving record's id.

If the farmer taps Later: `linked_calving_record_id` remains null. A reminder appears on the Pregnancy Loss Detail screen: "Calving record not yet created. \[Create Now →\]"

---

### 4.8 Post-Save Cascade — Production Stage for Stillbirth and Premature Live Birth

For `loss_type` Stillbirth and Premature\_Live\_Birth only: the dam's `production_stage` must transition to "Recently\_Calved" exactly as in a live birth calving event per V11.4.6 Section 6.1, because the dam enters lactation regardless of calf survival.

Post-save cascade for these two types adds the following steps:

- `animals.production_stage` → Recently\_Calved (not Open, not Milking — the 7-day transitional status as defined in V11.4.6)
- After 7 days: background task auto-transitions to Milking (same mechanism as post-calving in existing system)
- `animals.current_lactation_start_date` → `loss_date`
- `animals.lactation_number` → auto-incremented by 1 (same as live calving)
- `animals.total_calvings` → auto-incremented by 1 (stillbirths and premature births count as calvings)
- Activity log entry: "\[Animal Name\] entered lactation after \[Stillbirth/Premature Live Birth\] on \[date\]. Production monitoring recommended immediately for metabolic disease risk (milk fever, ketosis)."
- All dry period alerts (Phase 1, 2, 3) are auto-dismissed per the existing V11.4.6 dry period lifecycle rules

A metabolic disease watch notification is created alongside: "Transition period — \[Animal Name\] at elevated risk for milk fever, ketosis, and displaced abomasum following premature end to pregnancy. Monitor closely for first 72 hours."

For all other loss types (EED, Early, Mid-Term, Late-Term Abortion, Therapeutic): `animals.production_stage` transitions to Open (not Recently\_Calved, not Milking — she did not deliver and does not enter lactation).

---

### 4.9 Dry Period Interaction Rules

This section hooks into the existing V11.4.6 Section 6.5 rule "Pregnancy Lost After Dry Period Initiated" rather than replacing it.

On save of any `pregnancy_loss_record` (excluding Stillbirth and Premature\_Live\_Birth, which are handled by Section 4.8): the system checks whether the animal's `production_stage` is currently Dry.

If `production_stage` is Dry: the existing Section 6.5 mechanism executes in full:

- `animals.production_stage` → Open (per existing rule)
- All dry period alerts (Phase 1, 2, or 3) → auto-cancelled and dismissed instantly (per existing rule)
- `production_stage` remains Milking if the animal was still milking (dry period had not yet started but was planned — per existing rule)
- Activity log: "Pregnancy status changed to Not Pregnant — dry period alerts cancelled automatically on \[server\_normalized\_at\]" (per existing V11.4.6 activity log message)
- Notification: "\[Animal Name\] pregnancy status changed. Dry period cancelled. Animal remains in production." (per existing rule)

PLM module adds two additional steps to the existing cascade when `production_stage` was Dry:

- `animals.dry_ended_early` → true
- `animals.dry_ended_early_reason` → Pregnancy\_Loss

For Stillbirth and Premature\_Live\_Birth: the dry period ends because the animal delivered and enters lactation (not because of pregnancy loss per se). The cascade is handled by Section 4.8 and the existing calving-end-of-dry-period rule in V11.4.6 Section 6.1. `dry_ended_early` and `dry_ended_early_reason` are not set for these two types — the dry period ending is normal (delivery occurred, even if tragically).

---

### 4.10 Re-Breeding Wait Period Rules

`rebreeding_cleared_date` is auto-calculated at save time using species and `gestational_age_days`:

Early\_Embryonic\_Death (Day 1–45): `loss_date` + 21 days. One clear estrus cycle (approximately 21 days). The cow's uterus recovers quickly with no retained material.

Early\_Abortion (Day 46–90): `loss_date` + 60 days. Uterine clearance and recovery from discharge.

Mid\_Term\_Abortion (Day 91–180), `retained_placenta` is No: `loss_date` + 75 days. Mid\_Term\_Abortion, `retained_placenta` is Yes or Unknown: `loss_date` + 90 days (15 additional days for infection treatment and recovery).

Late\_Term\_Abortion (Day 181+), `retained_placenta` is No: `loss_date` + 90 days. Late\_Term\_Abortion, `retained_placenta` is Yes or Unknown: `loss_date` + 105 days.

Stillbirth: `loss_date` + 45 days. Standard post-calving voluntary waiting period — the animal is in lactation; physiology follows normal post-calving recovery patterns.

Premature\_Live\_Birth: `loss_date` + 45 days. Same as Stillbirth.

Therapeutic\_Termination: applies the same formula as the spontaneous loss type matching the `gestational_age_days` at termination.

The farmer can override `rebreeding_cleared_date` to a later date if the veterinarian advises extended recovery. Override editable in the Pregnancy Loss Detail screen until re-breeding commences. Alert 20 (Re-Breeding Recommended) fires on the stored value of `rebreeding_cleared_date`.

Auto-clear of Alert 20: when a new `ai_record` (insemination record) is created for this animal with `ai_date` on or after `rebreeding_cleared_date`.

---

### 4.11 Repeat Breeder Detection Rules

After every `pregnancy_loss_record` save: `animals.lifetime_pregnancy_loss_count` is now incremented. The system then evaluates:

Condition A: `animals.lifetime_pregnancy_loss_count` has reached or exceeded 3 (configurable in Settings, default 3).

Condition B: The count of `ai_records` for this animal where `outcome` is Open\_No\_Conception (across all service attempts, not just recent ones) has reached or exceeded 3.

If either condition is true AND `animals.repeat_breeder_flag` is currently false: `animals.repeat_breeder_flag` is set to true and Alert 21 (Repeat Breeder Detected) is generated once and only once. The alert does not re-generate on subsequent losses after the flag is already set.

`repeat_breeder_flag` is cleared only when: a `health_record` with `condition_name` containing "Reproductive\_Examination" (or mapped equivalent from the health\_records condition list) is created for this animal AND the farmer actively clears the flag via a \[Mark as Cleared — Vet Examined\] button on the Animal Profile Card 4: Breeding History. This requires a mandatory note field of minimum 20 characters explaining what the examination found.

---

### 4.12 Herd Epidemic Detection Rules

On every `pregnancy_loss_record` save AND on every app load: the system executes a count query against IndexedDB using Index 19 (`farm_id + loss_date + loss_type`): count all `pregnancy_loss_records` for this `farm_id` where `loss_date` is within the last 30 calendar days (rolling window, computed against current `server_normalized_at`). Soft-deleted records are excluded from this count.

If count reaches 3 or more (configurable in Settings, default 3): Alert 19 (Herd Epidemic) is generated if not already active. The alert's description is updated dynamically on each new loss to reflect the current count and affected animal names.

When the rolling 30-day count drops below the threshold (because the oldest loss has exited the 30-day window): Alert 19 auto-clears.

The herd epidemic count computation runs entirely from IndexedDB — no internet connection required. This is consistent with V11.4.6's client-side alert computation architecture (Section 3.3).

---

### 4.13 Insurance Trigger Rules

On save: the system queries `insurance_policies` (from INS module) for all records where `animal_id` matches the current animal AND `status` is Active or Claim\_Filed. If `gestational_age_days` is greater than 90 and at least one such policy exists:

If exactly one active policy exists: `pregnancy_loss_records.insurance_policy_id` is populated with that policy's id.

If zero or multiple active policies exist: `insurance_policy_id` is left null.

In both cases, an informational note is added to the activity record: "This pregnancy loss at Day \[N\] may qualify for an insurance claim — review your insurance policy in the Insurance section." This note is non-blocking and does not create an alert — it is surfaced as a badge on the Animal Profile Card 8: Insurance (from INS module) and as a line in the Show All Activities entry for the loss.

No claim is auto-created. Farmer navigates to the INS module independently.

---

### 4.14 Missing Prerequisites Handling — Category D Integration

Per V11.4.6 Section 5.5 (Category D: Missing Prerequisites), when `ai_record_id` is null (no insemination record is linked): the form follows the existing Category D two-step handling.

Step 1 — Smart Prompt: A yellow dialog appears when the farmer saves the form without linking an AI record: "No insemination record found for \[Animal Name\]. Recording pregnancy loss without a linked insemination record is allowed but the record will be saved without a linked predecessor." Options: \[Link AI Record Now\] (opens AI record selector filtered to this animal, last 12 months) and \[Save Without Link\] (proceeds to Step 2).

Step 2 — Grandfathered Records: If farmer taps Save Without Link, the `pregnancy_loss_record` is saved with `ai_record_id` null and an `orphaned: true` flag is set internally (consistent with Category D's `orphaned: true` pattern for all orphaned records). A checkbox is offered: "This is a purchased animal or a retroactively entered historical record" — selecting this provides context and suppresses the data health audit flag severity from High to Low. The record saves normally and appears in all feeds and history.

The grandfathered records system in V11.4.6 means no workflow is blocked after the 7-day grace period. The farmer can always add a pregnancy loss record even if the insemination record was never entered.

---

### 4.15 Post-Save Cascade — Complete Sequence

After a `pregnancy_loss_record` is saved to IndexedDB, the following cascade executes as a single atomic IndexedDB transaction, consistent with V11.4.6's batch write approach for animal summaries:

Step 1: Write `pregnancy_loss_record` to IndexedDB.

Step 2: If `ai_record_id` is not null and `surviving_twin_confirmed` is not true: update `ai_records.outcome` for the linked AI record to the appropriate outcome value based on `loss_type`.

Step 3: If `surviving_twin_confirmed` is not true: update `animals.production_stage` per loss type (Open for Types 1–4 and 7; Recently\_Calved for Types 5 and 6 per Section 4.8). Update `animals.expected_calving_date` on the linked `ai_record` to null (clear it). Update `animals.last_pregnancy_loss_date` to `loss_date`. Increment `animals.lifetime_pregnancy_loss_count` by 1. Update `animals.summary_last_updated` timestamp.

Step 4: If `production_stage` was Dry before save and `loss_type` is not Stillbirth or Premature\_Live\_Birth: execute the existing V11.4.6 Section 6.5 dry period cancellation cascade (cancel all dry period alerts, update production\_stage to Open, write activity log entry). Additionally set `animals.dry_ended_early` = true and `animals.dry_ended_early_reason` = Pregnancy\_Loss.

Step 5: If `loss_type` is Stillbirth or Premature\_Live\_Birth: update `animals.current_lactation_start_date` = `loss_date`, increment `animals.lactation_number` by 1, increment `animals.total_calvings` by 1, dismiss all dry period alerts, schedule `production_stage` → Milking transition for 7 days after `loss_date` via background task.

Step 6: If `retained_placenta` is Yes or Unknown AND `gestational_age_days` ≥ 90: create Alert 17 record in `alerts` table with `due_date` = 18 hours after `loss_time` or `user_recorded_at` as applicable. Priority: Red. `dismissible`: false.

Step 7: If `loss_type` is Mid\_Term\_Abortion, Late\_Term\_Abortion, or Stillbirth: create Alert 18 (Herd Disease Screening) in `alerts` table.

Step 8: Evaluate herd epidemic count (Index 19 query). If count ≥ threshold: create or update Alert 19 (Herd Epidemic) in `alerts` table.

Step 9: Create Alert 20 (Re-Breeding Recommended) in `alerts` table with `due_date` = `rebreeding_cleared_date`.

Step 10: Evaluate `repeat_breeder_flag` condition. If threshold met and flag is currently false: set `animals.repeat_breeder_flag` = true and create Alert 21 (Repeat Breeder Detected) in `alerts` table.

Step 11: If `quarantine_applied` is true: set `animals.quarantine_flag` = true.

Step 12: If insurance policy exists and `gestational_age_days` > 90: populate `insurance_policy_id` if exactly one active policy found.

Step 13: Create `activities` record with `activity_type` = Pregnancy\_Loss\_Recorded, `source_record_id` = new `pregnancy_loss_record.id`, `source_record_type` = "pregnancy\_loss\_record", `source_type` = Manual, all context fields populated.

Step 14: Update `animals.summary_last_updated` to current timestamp. Add all modified records to sync queue at High priority. Commit the IndexedDB transaction.

Step 15 (post-transaction, non-blocking): Invalidate relevant query cache entries per V11.4.6 cache invalidation rules: dashboard\_stats, animal\_list, alert\_counts, recent\_activities. Rebuild MiniSearch index entry for this animal.

If any step fails, the entire transaction rolls back and the error is logged to `data_integrity_log` per V11.4.6 Layer 3 post-save integrity checks.

---

### 4.16 Brucellosis Confirmed — Critical Herd Alert Rules

When `brucellosis_test_result` is updated to Positive on an existing `pregnancy_loss_record` (status update, not initial save): a separate critical herd alert is generated with the following properties:

- Title: "CRITICAL: Brucellosis Confirmed — Immediate Action Required"
- Priority: Red
- `dismissible`: false
- Content: "\[Animal Name\] has tested positive for Brucellosis. Contact your veterinarian and Animal Husbandry officer immediately. All animals that had contact with \[Animal Name\] must be tested. Do not consume unpasteurized milk from any animal in this herd. Check Brucellosis vaccination records in Health Records."
- Cannot be snoozed or dismissed until `government_reporting_done` is set to true AND `quarantine_end_date` is populated

---

## 5. ALERT TYPES 17 THROUGH 21

All new alert types integrate with the existing `alerts` table schema from V11.4.6. No new fields are needed on the `alerts` table. `dismissible` (boolean, vaccination only per V11.4.6) remains restricted — only Alert 21 (Repeat Breeder) allows dismissal with a condition. Time-dependent display values (days\_overdue, days\_until\_due, is\_overdue) are computed client-side on read per V11.4.6's 77% write reduction optimization — not stored on the alert record.

Alert filter panel on Show All Alerts screen gains a new group: "Pregnancy & Reproductive Health" with five checkboxes covering Alerts 17–21.

---

### Alert 17: Retained Placenta Check Due

Priority: Red. Stored as static Red in `alerts.priority` field. Trigger: Created in post-save cascade (Step 6). Scheduled to fire 18 hours after `loss_time` or `user_recorded_at` as applicable. `due_date` is stored as a concrete datetime.

Title: "Retained Placenta — Urgent Veterinary Check Needed" Line 2: "Placenta not confirmed expelled — \[N\] hours since loss. Risk of severe uterine infection." Line 3: "Animal: \[name\] (\[tag\]) | Gestational day: \[N\] | Loss: \[date and time if known\]"

Body guidance shown in expanded view: "If the placenta has not been expelled naturally within 24 hours of the loss, veterinary treatment is essential to prevent metritis (life-threatening uterine infection). Do not attempt manual removal without veterinary guidance — this causes tearing and worsens infection. Contact your veterinarian now."

Quick Action 1: "Mark Placenta Resolved" — opens a minimal bottom sheet with: Resolution type (Expelled Naturally / Vet Treated / Still Retained — monitoring), Resolution Date (date picker, default today). On save, populates `retained_placenta_resolved_date` on the linked `pregnancy_loss_record`. Alert auto-clears. Quick Action 2: "Call Vet" — opens phone dialer with `vet_contact` from the linked `pregnancy_loss_record` if populated, else opens dialer directly.

Snooze: Available, limited to 1-hour and 3-hour durations only. Longer snooze options are suppressed — this is time-critical. Dismiss: Not available. `dismissible` is false. Dismiss button is hidden entirely for this alert type. This is a medical emergency alert. Consistent with V11.4.6 which states only vaccination alerts are permanently dismissible. Auto-clear: When `retained_placenta_resolved_date` is populated on the linked record.

---

### Alert 18: Herd Disease Screening Recommended

Priority: Orange. Stored as static Orange. Trigger: Created in post-save cascade (Step 7) when `loss_type` is Mid\_Term\_Abortion, Late\_Term\_Abortion, or Stillbirth. One alert per triggering loss event — not one per farm total.

Title: "Herd Disease Screening Recommended" Line 2: "Late-stage pregnancy loss in \[Animal Name\] may indicate a contagious disease." Line 3: "Loss type: \[type\] at Day \[N\] | Date: \[date\] | Cause suspected: \[cause or Unknown\]"

Body: "Diseases such as Brucellosis, BVD, and Leptospirosis that cause late-stage abortion can spread to other animals and to humans. Check Brucellosis vaccination records in Health Records for your herd. Contact your veterinarian to assess herd risk and schedule blood testing for all breeding-age animals. Avoid consuming raw milk from the herd until screening results are available."

Quick Action: "Update Test Results" — navigates to the linked `pregnancy_loss_record` detail screen, focused on the Disease Investigation card (Card 4 on that screen) for result entry. Snooze: Available in 7-day and 14-day durations. Dismiss: Available only after `brucellosis_test_ordered` on the linked record is set to Yes or Not\_Required. If `brucellosis_test_ordered` is still Pending, dismiss is greyed out with tooltip: "Please update the test status first." Auto-clear: When `brucellosis_test_result` on the linked record is populated (any non-Pending result).

---

### Alert 19: Herd Epidemic — Multiple Pregnancy Losses

Priority: Red. Stored as static Red. Trigger: Created or updated (if already exists) when the rolling 30-day farm-wide pregnancy loss count meets or exceeds the threshold (default 3, configurable in Settings). Description updates dynamically each time a new loss enters the window.

Title: "Multiple Pregnancy Losses — Possible Herd Disease" Line 2: "\[N\] animals have experienced pregnancy loss in the last 30 days." Line 3: Lists up to 5 animal names and tags. Example: "Ganga (GJ-101), Radha (GJ-102), Lakshmi (GJ-103) | Date range: Nov 5–Nov 18"

Body: "Multiple pregnancy losses in a short period may indicate a herd-wide infectious disease such as Brucellosis, BVD, or Neospora. Contact your veterinarian and local Animal Husbandry officer immediately. Do not introduce new animals to the herd. Check Brucellosis vaccination records — Brucellosis vaccination history is available in Health Records. Record-keeping and herd isolation may be legally required."

Quick Action: "View All Recent Losses" — navigates to Show All Activities filtered to Activity Types 17 and 18 (Pregnancy Loss Recorded, Lab Results Updated) within the last 30 days. Snooze: Available only after `veterinary_involved` is recorded as true on at least one of the triggering loss records (forces vet contact before snoozing). If this condition is not met, snooze is greyed out with tooltip: "Record a veterinary visit for at least one affected animal before snoozing." Dismiss: Not available until `government_reporting_done` is true on at least one triggering record. `dismissible` is false until this condition. Auto-clear: When the rolling 30-day loss count drops below the threshold (e.g., oldest loss exits the window) or when all triggering records have a confirmed negative `brucellosis_test_result`.

---

### Alert 20: Re-Breeding Recommended

Priority: Yellow. Stored as static Yellow. Trigger: Created in post-save cascade (Step 9) with `due_date` = `rebreeding_cleared_date`. Fires on that date.

Title: "Re-Breeding Window Open" Line 2: "Recovery period complete — \[Animal Name\] is recommended ready for next service as of \[date\]." Line 3: "Previous loss: \[loss\_type\] at Day \[N\] on \[date\] | Wait period: \[N\] days | \[Species\]-specific recovery standard"

Body for losses beyond mid-term only: "Consider a veterinary reproductive examination (rectal palpation or ultrasound) to confirm uterine clearance before breeding. This reduces the risk of another early pregnancy loss."

Quick Action: "Plan Next Breeding" — navigates to the insemination (AI) record creation form with this animal pre-selected. Snooze: Available in 7-day, 14-day, 30-day durations. Dismiss: Available. Farmer may have already bred the animal or decided not to rebreed. Auto-clear: When a new `ai_record` is created for this animal with `ai_date` on or after `rebreeding_cleared_date`.

---

### Alert 21: Repeat Breeder — Veterinary Evaluation Recommended

Priority: Orange. Stored as static Orange. Trigger: Created once (Step 10 of cascade) when `animals.repeat_breeder_flag` is set to true. Does not regenerate after the first instance.

Title: "Repeat Breeder Detected" Line 2: "\[Animal Name\] has had \[N\] pregnancy losses (lifetime). Veterinary reproductive evaluation recommended before next service." Line 3: "Last loss: \[date\] | Lifetime loss count: \[N\] | Species: \[Cow/Buffalo\]"

Body: "Repeat breeding failure can result from uterine infections (chronic metritis), hormonal imbalances, genetic incompatibility, or persistent disease. A veterinary reproductive examination — including rectal palpation, ultrasound, uterine culture, and hormone testing — can identify treatable causes. Continuing to breed without evaluation increases the risk of further loss, additional cost, and delays to productive lactations."

Quick Action: "Record Vet Visit" — navigates to the health record creation form for this animal. Snooze: Available in 30-day and 60-day durations. Dismiss: Available after a `health_record` with a condition related to reproductive evaluation is created for this animal. Farmer may also dismiss with a mandatory reason of minimum 20 characters. Auto-clear: When `animals.repeat_breeder_flag` is manually cleared by the farmer via the Card 4: Breeding History \[Mark as Cleared — Vet Examined\] button, with confirmation note.

---

## 6. NEW SCREENS

### Screen A: Record Pregnancy Loss Form

Route: `/animals/:animal_id/pregnancy-loss/add`

Access points:

- Animal Profile Quick Actions → Item 15: "Record Pregnancy Loss" (described in Section 7.3)
- Show All Alerts → Alert 20 (Re-Breeding Recommended) "Plan Next Breeding" quick action navigates here if the farmer chooses to record a loss retroactively
- Dashboard → Herd Epidemic banner \[View Recent Losses\] link provides navigation context

---

**Header:** Fixed at top. Back button (chevron left) returns to Animal Profile. If data has been entered, a confirmation dialog appears: "Discard this record? Your entries will not be saved." \[Keep Editing\] and \[Discard\] buttons. Title: "Record Pregnancy Loss" (center). Save button (top-right, primary blue, enabled when minimum required fields are valid).

---

**Animal Context Banner (fixed below header, always visible during scroll):** Animal circular photo (48px), name (bold, 16px, tappable — opens Animal Profile in new stack frame), tag number (gray, 14px), current `production_stage` displayed as a colored badge (Pregnant in pink, Dry in gray, Open in amber). If the animal is currently Pregnant: shows "Pregnant — Expected calving: \[date\] (\[N\] days)" from `ai_records.expected_calving_date`. If animal is Open (EED case): shows "Currently Open — \[N\] days since insemination." Non-interactive banner — reference only.

---

**SECTION 1: BASIC DETAILS (Required fields)**

Loss Date — Date picker. Required. Default: today. Cannot be a future date (validated against `server_normalized_at`). If set before the `ai_records.ai_date` for any linked AI record, Category B warning dialog is shown per Section 4.1 rules.

Loss Time — Time picker. Optional. Shown with note: "Enter time if known — helps calculate the 18-hour retained placenta check timing accurately." If left blank, the system uses `user_recorded_at` time for Alert 17 scheduling with a note to the farmer: "Since time is unknown, the retained placenta reminder will be set based on when you recorded this entry."

Loss Type — Full-width tappable card selector. Six primary cards displayed in 2-column grid. Each card: icon (40px), type name (bold, 16px), one-line description (14px, gray), gestational day range in parentheses (species-specific — cow ranges shown for cows, buffalo ranges for buffaloes based on `animals.species`). Cards: Early Embryonic Death, Early Abortion, Mid-Term Abortion, Late-Term Abortion, Stillbirth, Premature Live Birth. Below a thin divider labeled "Other": Therapeutic Termination card (single row). Auto-suggested card is highlighted with a primary blue border and a "Suggested for Day \[N\]" badge. Farmer selects one card regardless of suggestion.

Gestational Age at Loss — Numeric input, labeled "Gestational Age at Loss (days)." Pre-filled when `ai_record_id` is resolved, shown as read-only with an edit icon. Tapping the edit icon unlocks the field and sets `gestational_age_source` to Manually\_Entered with an orange note: "Editing this will override the auto-calculated value." Displays computed context below: "Day \[N\] — \[X\] weeks, \[Y\] days | Cow/Buffalo term: \[280/310\] days." When `ai_record_id` is null and a `pregnancy_tests` record exists for the animal, an estimated value is shown in gray as a suggestion.

Detection Method — Radio group. Six options presented as full-width radio rows with description text. Irrelevant options hide based on `loss_type`: Re-check showed not pregnant is only shown for EED. Dam Delivered is only shown for Stillbirth and Premature\_Live\_Birth.

---

**SECTION 2: TWIN PREGNANCY (Conditional)**

Shown when the linked AI record has `is_twin_pregnancy` noted in records, or farmer manually activates it.

Toggle: "Was this a twin pregnancy?" Yes/No. Default: No (hidden when No).

When Yes: Sub-question appears: "Did the other twin survive?" with Yes, No, Unknown options. When Yes (surviving twin): blue informational box: "The pregnancy will remain open for the surviving twin. Only this fetus's loss will be recorded. Continue monitoring the pregnancy normally." When No or Unknown: orange note: "The full pregnancy will be closed. Both twins are presumed lost."

---

**SECTION 3: CLINICAL SIGNS (Conditional — hidden for EED and Therapeutic\_Termination)**

Multi-select checkbox grid. Eight signs with brief descriptors. Tap "None Observed" button to select all-clear and deselect all others. Not required — labeled "Select any signs you observed (optional)." Signs: Vaginal Discharge, Fetal Material Passed, Abdominal Straining, Fever, Lethargy, Reduced Feed Intake, Restlessness, Milk Drop, Swollen Vulva, None Observed.

---

**SECTION 4: FETAL MATERIAL (Conditional — hidden for EED)**

Fetal Material Condition — Single-select radio group: Fresh, Autolyzed/Decomposed, Mummified, Partial (not fully passed), Not Applicable. Required when section is visible.

When Mummified selected: orange guidance box per Section 4.6 rules. A note also suggests adjusting `gestational_age_days` to reflect time of fetal death rather than today.

Placenta Safe Disposal Confirmed — Checkbox shown for Mid-Term, Late-Term, Stillbirth, Premature\_Live\_Birth, and Therapeutic\_Termination with `gestational_age_days` > 90. Label: "I confirm aborted material was safely disposed of (buried at least 1 metre deep, burned, or collected by veterinarian)." Not required — prompted. If unchecked and section is visible, a subtle amber reminder appears below the checkbox: "Safe disposal prevents disease spread to other animals and humans."

---

**SECTION 5: RETAINED PLACENTA (Conditional — hidden when gestational\_age\_days < 90)**

Shown with urgency context appropriate to gestational stage per Section 4.2. Large three-button group: No / Yes / Unknown. Each button occupies one-third of the width. Selected state: filled primary/red/amber. Guidance box above buttons: yellow for Day 90–180, red for Day 181+.

When Yes or Unknown selected: inline note immediately below: "A veterinary check reminder will be scheduled for \[loss\_time + 18 hours\] after saving." If `loss_time` is null: "Since loss time was not entered, the reminder will be set from when you save this form — edit the time above for more accurate scheduling."

Placenta Resolved Date — Shown only when Yes or Unknown is selected. Date picker, nullable. Labeled "Has the placenta been resolved?" If already resolved at time of recording, farmer enters the date here and Alert 17 will not be created (resolved at save time eliminates need for reminder).

---

**SECTION 6: VETERINARY DETAILS**

Veterinary Involved — Yes/No toggle. Required.

When Yes: Vet Name (text input, required when `veterinary_involved` is true, maximum 100 chars), Vet Contact (phone number input, optional), Vet Visit Date (date picker, default today, required for Therapeutic\_Termination).

Treatment Given — Textarea, optional, maximum 500 characters. Placeholder: "Medications given, injections, procedures performed, instructions received."

---

**SECTION 7: DISEASE INVESTIGATION (Adaptive by loss\_type)**

For EED: Section hidden. `brucellosis_test_ordered` stored as Not\_Required silently.

For Early\_Abortion (Day 46–90): Section visible with yellow header "Disease Testing (Recommended)." Fields: Brucellosis Test Ordered (Yes/No/Pending radio), Cause Suspected (dropdown starting with Unknown), Lab Name (optional text). Yellow guidance box with safety message.

For Mid\_Term\_Abortion: Section visible with orange header "Disease Testing (Strongly Recommended)." All fields from above plus: Lab Reference Number (optional), Herd Exposure Assessed toggle (Yes/No/Not Yet). No option for `brucellosis_test_ordered` triggers secondary confirmation dialog per Section 4.3. Not\_Required option is hidden.

For Late\_Term\_Abortion: Section visible with red header "Disease Testing (Required) + Legal Reporting." All fields from above plus: Government Reporting Required displayed as a read-only red badge "Required by law," Government Reporting Done checkbox, Quarantine Applied toggle (Yes/No), and when Yes: Quarantine Start Date (date picker). Not\_Required option for `brucellosis_test_ordered` is disabled.

For Therapeutic\_Termination: Section hidden entirely. Therapeutic Termination sub-section shown instead: Reason for Termination (dropdown, required — options from `therapeutic_termination_reason` enum), Medication Used (text input, optional).

For Stillbirth: Same as Late\_Term\_Abortion section since gestational age qualifies.

---

**SECTION 8: DELIVERY DETAILS (Conditional — visible for Stillbirth and Premature\_Live\_Birth only)**

Delivery Assistance Required — Yes/No toggle. Delivery Presentation — Dropdown: Normal Anterior, Breech/Posterior, Lateral, Transverse, Unknown.

For Premature\_Live\_Birth only: Is Calf Still Alive? — Yes/Unknown/No (died shortly after) radio. If Yes: blue informational box: "A premature calf needs immediate colostrum within 2 hours, warmth (keep ambient temperature above 25°C), and veterinary monitoring. You will be prompted to create a calf record after saving."

For Stillbirth only: Note displayed: "Even after a stillbirth, your animal will produce colostrum then milk normally. If no live calf is available, discuss options with your veterinarian (feed to other calves, freeze for emergencies)."

---

**SECTION 9: NOTES**

Textarea. Optional. Maximum 1000 characters. Character counter visible. Placeholder: "Any additional observations, veterinary advice, timeline of events, or context that may help in future."

---

**Footer (fixed bottom bar):**

\[Cancel\] secondary button (full gray outline, left half). \[Save Record\] primary button (blue, right half, disabled until required fields valid). Saving shows a full-screen progress overlay: "Saving record and updating herd data..." with a spinner. Takes under 500ms for the IndexedDB atomic transaction.

---

**Post-Save Success Screen (3–4 second display before navigating to Pregnancy Loss Detail):**

Centered checkmark animation (green). Title: "Record Saved." Below the title, a summary list of all cascade actions taken, each with an icon:

✓ Pregnancy loss recorded for \[Animal Name\] (\[loss\_type\] at Day \[N\]) ✓ Pregnancy status updated — \[Animal Name\] is now Open \[or Recently Calved for Stillbirth/Premature\] ✓ Expected calving date cleared \[shown if applicable\] ✓ Dry period alerts cancelled \[shown only if animal was in dry period\] ⚠ Retained placenta check scheduled for \[datetime\] \[shown if Alert 17 created\] ⚠ Herd disease screening alert created \[shown if Alert 18 created\] ⚠ Herd epidemic alert — \[N\] losses in 30 days \[shown if Alert 19 updated\] 📅 Re-breeding reminder set for \[date\] (\[N\] days from now) 📅 Repeat breeder flag set — vet evaluation recommended \[shown if Alert 21 created\] 🛡 Insurance review: Active policy found — review in Insurance section \[shown if applicable\] 📋 Calving record needed — you will be prompted next \[shown for Stillbirth/Premature\]

Auto-navigates to Pregnancy Loss Detail after 3 seconds, or farmer taps \[View Record\] immediately.

---

### Screen B: Pregnancy Loss Detail Screen

Route: `/animals/:animal_id/pregnancy-loss/:loss_id`

Access points: Tap loss entry in Animal Profile Card 4: Breeding History. Tap Activity Type 17 or 18 entry in Show All Activities. Alert quick actions from Alerts 17–21. Post-save flow from Record Pregnancy Loss Form.

---

**Header:** Back button (returns to Animal Profile or previous screen per navigation stack). Title: loss type in plain language (e.g., "Late-Term Abortion"). Loss date in smaller text below title (gray, 14px). More options menu (⋮): Edit Record, Update Disease Test Results, Add Follow-Up Note, Delete Record.

**Status Banner (full-width bar below header, always visible):** Color-coded by urgency: Red for Late-Term/Stillbirth. Orange for Mid-Term. Yellow for Early Abortion. Gray for EED. Green for Premature Live Birth (alive calf). Content: Loss type label, "Day \[N\] — \[X\] weeks, \[Y\] days," how many days ago the loss occurred.

---

**Card 1: Loss Overview (always expanded, non-collapsible)**

Loss type (large, bold, 20px). Gestational age (prominent: "Day \[N\] — \[X\] weeks, \[Y\] days", `gestational_age_source` shown as a small badge: "Auto-calculated" or "Manually entered" or "Vet estimate"). Detection method. Cause: shows "Confirmed: \[cause\]" in green when `cause_confirmed` is populated, "Suspected: \[cause\]" in amber when only `cause_suspected` is populated, "Unknown" in gray when both are null. Clinical signs listed as compact chips. Insurance notice: amber badge "Insurance policy may apply" if `insurance_policy_id` is populated, tappable to open the linked insurance policy.

---

**Card 2: Animal at Time of Loss (collapsible, default expanded)**

Animal photo (80px circular), name (bold, blue — tappable link to Animal Profile), tag, breed, species, age at loss (calculated as `loss_date` minus `animals.date_of_birth`). Insemination record link: "Bred: \[ai\_date\] (\[N\] days before loss)" tappable — opens the linked `ai_record` detail. Pregnancy confirmation: "PD Test: Positive (\[test\_date\])" with link to the pregnancy test record if it exists. If `ai_record_id` is null: "No linked insemination record — grandfathered record" displayed in gray.

---

**Card 3: Retained Placenta & Health (collapsible)**

`retained_placenta` status as a large colored badge (No — green, Yes — red, Unknown — amber, Not Applicable — gray). If Yes or Unknown and `retained_placenta_resolved_date` is null: red warning inside card: "Unresolved — \[N\] days since loss. Veterinary attention required." If `retained_placenta_resolved_date` is populated: green "Resolved on \[date\]." Vet involvement: vet name (tappable phone number if `vet_contact` available), visit date. Treatment given. `placenta_safe_disposal_confirmed` shown as a checklist item.

---

**Card 4: Disease Investigation (collapsible — hidden for EED and Therapeutic\_Termination)**

`brucellosis_test_ordered` status. `brucellosis_test_result` with result date. "Results Pending" orange badge if `lab_result_pending` is true — tappable, opens Update Test Results bottom sheet. Lab name and reference number. `quarantine_applied` status with start and end dates. `government_reporting_required` with `government_reporting_done` checkbox (editable). `herd_exposure_assessed` status. \[Update Test Results\] primary button inside card — always visible when test is ordered and result is Pending.

**Update Test Results Bottom Sheet:** Triggered by \[Update Test Results\] button or the "Results Pending" badge. Fields: Test Result (dropdown: Positive/Negative/Inconclusive), Test Date (date picker), Lab Name (pre-filled, editable), Lab Reference (pre-filled, editable). \[Save Results\] button. On save: `brucellosis_test_result` updated, `lab_result_pending` set to false, `status_history` entry appended, Activity Type 18 (Lab Results Updated) created. If Positive: full Brucellosis confirmed cascade executes per Section 4.16.

---

**Card 5: Delivery Details (collapsible — visible for Stillbirth and Premature\_Live\_Birth only)**

Delivery presentation, assistance required. `linked_calving_record_id` status: if populated, shows tappable link "View Calving Record →". If null: orange note "Calving record not yet created" with \[Create Calving Record\] button. For Premature\_Live\_Birth: `calf_animal_id` status — if populated, shows "Calf record created: \[calf name or tag\] — \[View Profile →\]". If null: \[Create Calf Animal Record\] button.

---

**Card 6: Follow-Up Timeline (collapsible, default expanded)**

Vertical chronological list of events (completed and pending):

- Loss recorded: \[date and time\] ✓
- Retained placenta: Resolved \[date\] ✓ / Pending since \[date\] ⚠ / Not applicable —
- Veterinary visit: \[date\] ✓ / Not recorded —
- Brucellosis test: Ordered — \[date\] / Result: \[result date\] / Pending ⚠ / Not ordered —
- Government reporting: Done ✓ / Required but not done ⚠ / Not required —
- Quarantine: Active since \[date\] ⚠ / Lifted \[date\] ✓ / Not applied —
- Re-breeding cleared: \[date\] with days countdown (past dates shown in green, future in amber)
- Calving record: Linked ✓ / Not created — (for Stillbirth/Premature only)
- Repeat breeder flag: Set — vet evaluation needed ⚠ (shown only if flag is true)

\[Add Follow-Up Note\] link at bottom of card. Opens a text input bottom sheet. Note is appended to `notes` field with a timestamp prefix: "\[date time\]: \[note text\]."

---

**Card 7: Therapeutic Termination Details (conditional — visible for Therapeutic\_Termination only)**

Reason for termination. Medication used. Vet name and visit date. No disease investigation fields shown.

---

**Footer (fixed bottom bar):**

If `brucellosis_test_ordered` is Yes and `brucellosis_test_result` is Pending: \[Update Test Results\] primary button (full width or 60%). Else: \[Edit Record\] secondary button. \[Add Documents / Notes\] always shown as text link below primary button area.

---

## 7. INTEGRATION WITH EXISTING SCREENS

### 7.1 Animal Profile — Card 1: Current Status (Quarantine Badge)

Card 1 is the primary identity card (always expanded, non-collapsible per V9.0 specification). When `animals.quarantine_flag` is true, a red QUARANTINE badge is added to the header row of Card 1, positioned to the right of the animal's status badge. Format: red filled chip, white uppercase text "QUARANTINE." Tapping the badge navigates to the most recent `pregnancy_loss_record` for this animal where `quarantine_applied` is true and `quarantine_end_date` is null. This is the most prominent placement in the entire Animal Profile for urgent herd health states.

---

### 7.2 Animal Profile — Card 4: Breeding History (Modified)

V9.0 defines this as Card 4: Breeding History (default collapsed). The PLM module adds two elements to this existing card without renaming it or changing its position.

**Addition 1: Repeat Breeder Warning Banner** When `animals.repeat_breeder_flag` is true: a persistent orange warning banner occupies the top of Card 4's content area (shown even when card is expanded). The banner cannot be collapsed independently. Content: "⚠ Repeat Breeder — \[N\] pregnancy losses recorded (lifetime). Veterinary reproductive evaluation is recommended before the next service." \[Mark as Cleared — Vet Examined\] button at right of banner. Tapping opens a bottom sheet: mandatory note field (minimum 20 characters: "Describe what the veterinary examination found"), \[Confirm Clearance\] button. On save: `animals.repeat_breeder_flag` set to false, Alert 21 dismissed if active, activity record created.

**Addition 2: Pregnancy Loss History subsection** A new subsection "Pregnancy Loss History" appears below the existing "Recent Breeding Records" timeline within Card 4. Subheader: "Pregnancy Loss History (\[N\] total)". If no losses: subsection is hidden (zero losses = zero footprint, keeping Card 4 clean). If losses exist: each loss is shown as a compact single row: loss type icon (colored dot matching urgency), loss date (left), loss type label (center), gestational day (gray, right), cause badge (if confirmed). Tap any row: opens Pregnancy Loss Detail Screen B. If more than 3 losses: first 3 shown, footer link: "View all \[N\] losses →" opens Show All Activities filtered to Activity Type 17 for this animal.

Card 4 collapsed-state summary text gains a pregnancy loss component: "3 calvings • 75% success rate • Last calved Aug 1 | 1 pregnancy loss" — loss count is appended only when at least one loss exists.

`lab_result_pending` indicator: when any linked `pregnancy_loss_record` has `lab_result_pending` = true, a yellow "Lab Results Pending" badge appears in Card 4's header (the collapsible header bar), visible even when the card is collapsed. Farmers see this immediately without expanding.

---

### 7.3 Animal Profile — Quick Actions (Item 15)

V9.0 defines 12 Quick Actions. INS module added items 13–14. PLM adds item 15.

**Item 15: Record Pregnancy Loss** — Icon: ⚠ (warning triangle, orange). Label: "Record Pregnancy Loss."

Visibility conditions (both must be true):

1. Animal is Active status (not Sold, Deceased, Transferred — hard-blocked per V11.4.6 Category A rules)
2. At least one of the following is true:
   - `animals.production_stage` is Pregnant
   - `animals.production_stage` is Dry (loss can occur during dry period — documented in V11.4.6 Section 6.5)
   - `animals.production_stage` is Open AND an `ai_record` exists for this animal with `pd_test_result` = Positive within the last 310 days (maximum buffalo gestation) AND no corresponding `calving_record` exists for that `ai_record` — this captures the EED case where the animal has returned to Open before the farmer records the loss

This visibility logic ensures the Quick Action is available for all realistic loss scenarios including the EED case where the animal has already returned to Open status by the time the farmer records the event.

Positioning: After item 14 (File Insurance Claim — from INS module) and before the divider that separates management actions (Change Status, Edit Details, Delete Animal). Total Quick Actions: 15.

---

### 7.4 Show All Activities — New Activity Types 17 and 18

V9.0 defines 13 activity types. INS module added types 14, 15, 16 (Insurance Policy Added, Insurance Claim Filed, Insurance Claim Updated), totaling 16. PLM adds types 17 and 18.

**Activity Type 17: Pregnancy Loss Recorded** Icon: Warning triangle (⚠), circular background. Background color by gestational stage severity: Red (#DC2626) for Late-Term/Stillbirth/Premature, Orange (#EA580C) for Mid-Term, Yellow (#CA8A04) for Early Abortion, Gray (#6B7280) for EED and Therapeutic.

Line 1: "Pregnancy loss recorded — \[loss\_type label\] for \[Animal Name\] (\[Tag\])" Line 2: "Gestational day: \[N\] | Cause: \[cause or Unknown\] | Retained placenta: \[status\]" Line 3: Timestamp displayed using `user_recorded_at` per V11.4.6 display convention. Source badge: Manual. If `quarantine_applied` is true: red "QUARANTINE" chip appended. If `lab_result_pending` is true: amber "Results Pending" chip appended. If `insurance_policy_id` is populated: teal "Insurance Review" chip appended.

Tap: Opens Pregnancy Loss Detail Screen B for this record.

**Activity Type 18: Lab Results Updated** Icon: Microscope (🔬), blue circular background (#2563EB).

Line 1: "Lab results updated for \[Animal Name\] — \[test type\] test" Line 2: "Result: \[result\] | Lab: \[lab\_name or 'Not specified'\] | Ref: \[reference or 'N/A'\]" Line 3: Timestamp. Source badge: Manual. If `brucellosis_test_result` is Positive: red "POSITIVE — ACTION REQUIRED" chip prominently shown in bold red.

Tap: Opens Pregnancy Loss Detail Screen B, scrolled to Card 4 (Disease Investigation).

**Filter panel updates in Show All Activities:** New group header added under existing "Breeding Activities" group: "Reproductive Health." Group contains two new checkboxes: Pregnancy Loss Recorded (count), Lab Results Updated (count). Existing quick selection link "Select Breeding" now also selects these two new types.

---

### 7.5 Show All Alerts — Integration

Alerts 17–21 are fully integrated into the Show All Alerts screen (Screen 5 per V9.0). No new UI patterns required — all alerts follow the existing card design, priority sorting, statistics card, and bulk management patterns.

**Alert statistics card:** Alerts 17–21 count toward existing Overdue, Today, and Upcoming totals. No separate counter.

**Filter panel — new group:** "Pregnancy & Reproductive Health" added as a new group header in the Alert Type multi-select section (same pattern as existing Health and Breeding group headers). Five checkboxes: Retained Placenta Check (Alert 17), Herd Disease Screening (Alert 18), Herd Epidemic (Alert 19), Re-Breeding Recommended (Alert 20), Repeat Breeder Detected (Alert 21). Counts shown next to each.

**Bulk management restrictions:**

- Alert 17 (Retained Placenta): bulk dismiss disabled. Dismiss button greyed out in bulk toolbar when any selected alert includes Alert 17. Tooltip: "Retained placenta alerts cannot be bulk dismissed — this is a health emergency."
- Alert 19 (Herd Epidemic): bulk dismiss disabled until condition is met (government\_reporting\_done or vet visit recorded on triggering records). Same greyed-out behavior with tooltip.
- Alerts 18, 20, 21: participate in bulk snooze and bulk dismiss normally.

---

### 7.6 Dashboard Integration

The existing Dashboard Herd Health section gains two new data points. These are appended to the existing section — not a new card. Consistent with V11.4.6's conservative approach to dashboard additions.

"Pregnancy losses this month: \[N\]" — count of `pregnancy_loss_records` where `loss_date` is within the current calendar month. Tap: opens Show All Activities filtered to Activity Type 17 within current month.

"Animals in quarantine: \[N\]" — count of animals where `quarantine_flag` = true. Shown in red text when count > 0. Tap: opens Animals List filtered by `quarantine_flag` = true.

**Herd Epidemic Banner (highest priority dashboard element):** When Alert 19 (Herd Epidemic) is active, a red full-width banner appears at the very top of the Dashboard above all existing cards. Content: "⚠ HERD ALERT: \[N\] pregnancy losses in last 30 days — possible disease. Tap to view." Tapping navigates to Alert 19 detail. This banner overrides the normal dashboard card order. When Alert 19 is dismissed or auto-cleared, the banner disappears.

---

## 8. AI INTEGRATION

All pregnancy-loss-related AI responses carry a mandatory medical disclaimer at the end per V11.4.6's medical liability framework: "This information is for awareness only. Always consult a qualified veterinarian for diagnosis, treatment, and reporting decisions." AI requests are classified by priority tier per V11.4.6 Section 7.2.

**On Record Pregnancy Loss Form (Tier 1 — Critical Health):** When farmer selects `loss_type` and `gestational_age_days` is auto-populated: an AI suggestion chip appears below the Cause Suspected field: "What could have caused this? ✨" — Tier 1 (Critical Health, immediate processing, bypasses all queues per Section 7.2). AI receives animal's health history (recent health\_records, vaccination\_records including Brucellosis vaccination status, last vet visit, body condition notes), breed, age, species, loss type, and gestational age as pre-processed context (97% token reduction per V11.4.6 Section 7.13 context pre-processing strategy). Response: stage-appropriate causes ranked by likelihood for Gujarat cattle breeds, referencing health history. Example: "For a mid-term abortion at Day 127 in a Gir crossbred cow in Gujarat, the most likely causes are Brucellosis (especially if this is a first late-stage abortion), BVD, or severe nutritional deficiency. Based on Ganga's records, she received a Brucellosis vaccination on March 2, 2024 — this reduces but does not eliminate Brucellosis risk. A heat stress event was recorded on Oct 20 — this timing is consistent. Testing is recommended."

**On Pregnancy Loss Detail Screen — Card 4 (Tier 1):** When `cause_suspected` is Unknown and `lab_result_pending` is false: suggestion chip "Could my other animals be at risk? ✨" — assesses herd risk based on `loss_type`, `gestational_age_days`, number of other pregnant animals (from IndexedDB), and current `brucellosis_test_ordered` status. Provides a concise risk assessment.

**On Animal Profile Card 4 when** `repeat_breeder_flag` **is true (Tier 2 — High):** Proactive advisory message shown inside Card 4: Breeding History below the repeat breeder warning banner: "Ganga has had \[N\] pregnancy losses. Based on the causes recorded (Unknown, Nutritional\_Deficiency, Unknown), there may be an underlying nutritional or uterine health factor. Before the next service, ask your veterinarian to check body condition score, serum calcium and phosphorus levels, and uterine health via ultrasound. Would you like tips on pre-breeding nutritional management? ✨" — tap chip generates response.

**On Dashboard when Alert 19 (Herd Epidemic) is active (Tier 1):** AI advisory shown inside Alert 19's expanded detail: AI receives list of all recent loss records for the farm (animal names, loss types, gestational days, dates) and provides a pattern assessment. Example: "Three animals (Ganga, Radha, Lakshmi) lost mid-term pregnancies between Days 89 and 143 over a 20-day period. This pattern — multiple mid-term losses concentrated in time — is the classic presentation of a herd-wide infectious disease outbreak, most commonly Brucellosis or BVD in Gujarat dairy herds. None of the three cases have Brucellosis test results yet. Contact your veterinarian today and arrange blood testing for all breeding females."

**Caching:** AI responses for pregnancy loss cause analysis are cached per animal per loss record (cache key: `animal_id + loss_id + analysis_type`) with a 30-day TTL per the existing caching strategy in V11.4.6 Section 7.6. Herd epidemic analysis is cached per `farm_id + alert_id` with a 24-hour TTL (updated as new losses are added). These caches reduce Gemini API calls for repeated views of the same analysis.

---

## 9. OFFLINE SUPPORT

All `pregnancy_loss_records` are read from IndexedDB first using compound Indexes 18–21. All five new alert types (17–21) are computed client-side from IndexedDB data — no internet required for alert generation, scheduling, or display. This is consistent with V11.4.6's core architecture (all alert time-dependent fields computed on read, not stored).

Alert 17 (Retained Placenta) is scheduled using device-local notification scheduling from the computed due\_date stored on the alert record. Fires via the app's notification system (Appilix in-app polling per V11.4.6 architecture) regardless of connectivity.

Alert 19 (Herd Epidemic) count is computed using Index 19 query against IndexedDB on every app load and every `pregnancy_loss_record` save. The 30-day rolling window is evaluated against local clock with `server_normalized_at` stored on each record. No internet required for epidemic detection.

All five new screens function fully offline — Record Pregnancy Loss Form (saves to IndexedDB), Pregnancy Loss Detail (reads from IndexedDB), all card content (computed from local data).

The post-save atomic IndexedDB transaction (all 15 cascade steps) executes entirely against IndexedDB. All resulting records (updated animals, updated ai\_records, new alerts, new activities) are written to IndexedDB immediately and queued for Firebase sync at High priority — the same priority level used for health\_records and calving\_records per V11.4.6's sync queue.

Conflict resolution: `server_normalized_at` is used for all chronological validation in both online and offline modes per V11.4.6 dual-timestamp architecture. For offline saves, `timestamp_confidence` is set to "estimated" and `clock_drift_detected` handling applies per V11.4.6 Section 2.3.

`brucellosis_test_result` updates work fully offline — the status update writes to IndexedDB immediately, appends to `status_history` array, and syncs when connectivity resumes using field-level granularity conflict resolution.

Document and photo uploads for future enhancements (if any evidence photos are added to pregnancy\_loss\_records) would follow the 95% compression strategy and background sync queue per V11.4.6's Firebase Storage approach.

Query cache invalidation: saving a `pregnancy_loss_record` triggers invalidation of dashboard\_stats, animal\_list, alert\_counts, and recent\_activities cache entries per V11.4.6 Section 4.3 cache invalidation rules. MiniSearch index is updated incrementally after transaction commit.

---

## 10. SETTINGS INTEGRATION

No new top-level Settings section is created. A new sub-section "Pregnancy Loss Alerts" is added within the existing Health & Alerts settings section (matching the existing sub-section pattern for other alert types in that section).

**Pregnancy Loss Alerts sub-section:**

Retained Placenta Alert: Toggle on/off (default on). Advance timing: "Alert me \[N\] hours after loss" — options: 12 hours / 18 hours / 24 hours (default 18). Note shown: "Applies when retained placenta status is Yes or Unknown at time of recording."

Herd Epidemic Threshold: "Alert me when \[N\] or more losses occur in 30 days" — slider or stepper: 2 / 3 / 4 / 5 (default 3). Note: "Losses of all types counted. Soft-deleted records excluded."

Re-Breeding Reminders: Toggle on/off (default on). No timing customization — due date is biologically determined per species and loss type.

Repeat Breeder Threshold: "Flag as Repeat Breeder after \[N\] lifetime losses" — options: 2 / 3 / 4 (default 3). Note: "Standard veterinary definition is 3 losses. Lowering this alerts sooner; raising it alerts later."

Emergency Veterinary Contact: Phone number input. If set, this number is used as the primary tap-to-call in Alert 17's "Call Vet" quick action, taking precedence over the `vet_contact` field on individual records. Label: "Default vet for pregnancy emergencies."

---

## 11. SCHEMA MIGRATION — v3.3.0 TO v3.4.0

Migration from v3.3.0 (INS module) to v3.4.0 (PLM module) is additive with minimal modifications to existing tables. No existing fields are changed. No data is destructively transformed.

**Migration steps:**

Step 1: Create `pregnancy_loss_records` table in Firestore (collection) and IndexedDB (Dexie.js `stores` definition). No data to backfill — starts empty.

Step 2: Add 4 new compound indexes (Indexes 18–21) to Dexie schema version number. Dexie executes index creation automatically on `db.version(N+1).stores({...})` upgrade.

Step 3: Add 5 new fields to `animals` table in IndexedDB (Dexie schema). For all existing animal records: `repeat_breeder_flag` = false, `lifetime_pregnancy_loss_count` = 0, `last_pregnancy_loss_date` = null, `quarantine_flag` = false, `dry_ended_early` = false, `dry_ended_early_reason` = null. In Firestore: these fields do not need backfill in existing documents — Firestore reads return undefined for missing fields, and the app's read layer coerces undefined to the default value. IndexedDB upgrade writes defaults to existing records in batches of 100 per iteration to prevent blocking the UI thread.

Step 4: Add 1 new field to `ai_records` table: `outcome` = null for all existing `ai_record` documents (no backfill — historical records remain with null outcome, only new losses populate this field). Same Firestore undefined-coercion behavior applies.

Step 5: Update `app_metadata.schema_version` to "3.4.0" and `app_metadata.last_migration_date` to current timestamp.

Step 6: Update MiniSearch index schema to include `pregnancy_loss_records` fields. Trigger full index rebuild on first launch post-migration.

**Estimated migration time:** Under 3 seconds for a farm with 500 animals and 2000 total records (animals table update is the dominant step). Migration runs on app launch per V11.4.6's automatic migration system. Progress indicator shown if estimated time exceeds 1 second. User message: "Updating data structure... This may take a moment." Rollback: if any step fails, Dexie's transactional upgrade rolls back automatically.

**Migration history entry created:** `schema_version = "3.4.0"`, `migration_date = server_normalized_at`, `status = "completed"`, `records_migrated = [count per table]`.

---

## 12. DEVELOPMENT CHECKLIST

**Schema & Data Layer**

- \[ \] Create `pregnancy_loss_records` table in Firestore and IndexedDB (Dexie.js)
- \[ \] Add 4 compound indexes (18–21) to Dexie schema
- \[ \] Add 5 new fields to animals table: `repeat_breeder_flag`, `lifetime_pregnancy_loss_count`, `last_pregnancy_loss_date`, `quarantine_flag`, `dry_ended_early`, `dry_ended_early_reason`
- \[ \] Add 1 new field to ai\_records table: `outcome` enum
- \[ \] Write schema migration v3.3.0 → v3.4.0 with rollback, batch processing, and progress indicator
- \[ \] Extend MiniSearch index schema to include pregnancy\_loss\_records fields
- \[ \] Verify undefined-to-default coercion for all new fields on existing records at read time

**Business Logic**

- \[ \] Implement gestational age auto-calculation from `ai_records.ai_date` using `server_normalized_at`
- \[ \] Implement species-aware loss\_type auto-suggestion (cow 280-day thresholds, buffalo 310-day thresholds)
- \[ \] Implement loss\_date validation against `ai_records.ai_date` (Category B Date Logic Error flow)
- \[ \] Implement retained\_placenta Alert 17 scheduling: 18-hour from `loss_time` or `user_recorded_at`
- \[ \] Implement `placenta_resolved_date` → Alert 17 auto-clear
- \[ \] Implement Brucellosis escalation rules per gestational stage (field visibility, guidance boxes, dialog confirmations)
- \[ \] Implement Brucellosis Positive cascade: `quarantine_flag` set, critical herd alert generated, dismiss blocked until conditions met
- \[ \] Implement twin pregnancy branching (surviving\_twin\_confirmed = true → no pregnancy closure)
- \[ \] Implement Therapeutic Termination field suppression rules
- \[ \] Implement Mummified fetus informational flow
- \[ \] Implement Stillbirth/Premature → calving\_record creation prompt with pre-fill
- \[ \] Implement Stillbirth/Premature → `production_stage` = Recently\_Calved, lactation number increment, total\_calvings increment
- \[ \] Implement Premature Live Birth → calf animal record creation prompt
- \[ \] Implement dry period interaction: detect `production_stage` = Dry at save time, trigger V11.4.6 Section 6.5 cascade, set `dry_ended_early` and `dry_ended_early_reason`
- \[ \] Implement `rebreeding_cleared_date` auto-calculation (all 7 type × retained placenta combinations, species-aware for Stillbirth/Premature)
- \[ \] Implement `repeat_breeder_flag` threshold detection: Condition A (lifetime\_pregnancy\_loss\_count ≥ threshold) and Condition B (ai\_records outcome Open\_No\_Conception count ≥ threshold)
- \[ \] Implement herd epidemic 30-day rolling count using Index 19, runs on every save and app load
- \[ \] Implement insurance trigger: query insurance\_policies for active policies, populate `insurance_policy_id` if exactly one found
- \[ \] Implement Category D (Missing Prerequisites) two-step flow for null `ai_record_id`
- \[ \] Implement full 15-step atomic IndexedDB post-save transaction with rollback on any step failure
- \[ \] Implement `ai_records.outcome` update from post-save cascade
- \[ \] Implement `quarantine_flag` → false when `quarantine_end_date` is populated on linked record
- \[ \] Implement `lifetime_pregnancy_loss_count` decrement on soft delete within 30-day window

**Alert System**

- \[ \] Implement Alert 17 (Retained Placenta) with 18-hour scheduling, dismiss suppression, 1-hour/3-hour-only snooze options
- \[ \] Implement Alert 18 (Herd Disease Screening) with conditional dismiss logic (brucellosis\_test\_ordered must be set)
- \[ \] Implement Alert 19 (Herd Epidemic) with dynamic description updates, vet-visit-required snooze gate, government-reporting dismiss gate
- \[ \] Implement Alert 20 (Re-Breeding Recommended) with auto-clear on new ai\_record creation
- \[ \] Implement Alert 21 (Repeat Breeder Detected) one-time generation with \[Mark as Cleared — Vet Examined\] clearance flow
- \[ \] Implement Brucellosis Confirmed critical herd alert (separate from Alert 18) with dismiss blocked until government\_reporting\_done and quarantine\_end\_date set
- \[ \] Add "Pregnancy & Reproductive Health" filter group to Show All Alerts filter panel with 5 checkboxes
- \[ \] Implement bulk dismiss blocking for Alerts 17 and 19 in bulk toolbar with tooltip

**New Screens**

- \[ \] Record Pregnancy Loss Form: 9 sections with full adaptive visibility logic
- \[ \] Species-aware gestational threshold display in Loss Type card selector
- \[ \] Loss Time field with Alert 17 scheduling note
- \[ \] Post-save success screen with 15-action summary list and auto-navigate to detail
- \[ \] Pregnancy Loss Detail screen: 7 cards (or 6 for non-delivery types) with status banner
- \[ \] Update Test Results bottom sheet on Detail screen with Brucellosis Positive cascade trigger
- \[ \] \[Create Calving Record\] prompt on Detail screen for Stillbirth/Premature
- \[ \] Follow-up Note append flow on Detail screen

**Existing Screen Integration**

- \[ \] Animal Profile Card 1: QUARANTINE badge when `animals.quarantine_flag` = true, tappable to active loss record
- \[ \] Animal Profile Card 4: Breeding History — Repeat Breeder banner with \[Mark as Cleared — Vet Examined\] bottom sheet
- \[ \] Animal Profile Card 4: Pregnancy Loss History subsection (hidden when zero losses)
- \[ \] Animal Profile Card 4: Lab Results Pending badge on collapsed card header
- \[ \] Animal Profile Card 4: collapsed summary text gains pregnancy loss count
- \[ \] Animal Profile Quick Actions: Item 15 "Record Pregnancy Loss" with three-condition visibility logic (including EED open-status case)
- \[ \] Show All Activities: Activity Type 17 (Pregnancy Loss Recorded) with severity-colored icons and chips
- \[ \] Show All Activities: Activity Type 18 (Lab Results Updated) with Positive result chip
- \[ \] Show All Activities filter panel: "Reproductive Health" group with 2 new checkboxes; "Select Breeding" quick link updated to include both new types
- \[ \] Show All Alerts: Alerts 17–21 in "Pregnancy & Reproductive Health" filter group
- \[ \] Show All Alerts: bulk dismiss blocking for Alerts 17 and 19
- \[ \] Dashboard: two new data points in Herd Health section (losses this month, quarantine count)
- \[ \] Dashboard: Herd Epidemic red banner at top (highest priority, overrides card order) when Alert 19 active

**AI Integration**

- \[ \] Cause suggestion chip on Record Pregnancy Loss Form (Tier 1, health history context, Brucellosis vaccination cross-reference from vaccination\_records)
- \[ \] Herd risk assessment chip on Pregnancy Loss Detail Card 4 (Tier 1)
- \[ \] Pre-breeding advisory on Animal Profile Card 4 when repeat\_breeder\_flag true (Tier 2)
- \[ \] Herd epidemic pattern assessment in Alert 19 expanded detail (Tier 1)
- \[ \] Cache AI responses: pregnancy loss cause analysis per loss\_id (30-day TTL), herd epidemic analysis per alert\_id (24-hour TTL)
- \[ \] Apply standard medical disclaimer to all pregnancy-loss AI responses
- \[ \] Apply V11.4.6 financial data anonymization if any cost data included in AI context

**Offline Support**

- \[ \] Verify all five new alert types compute from IndexedDB without network
- \[ \] Verify Alert 17 fires from local notification scheduling system offline
- \[ \] Verify Alert 19 herd epidemic count runs from IndexedDB on every app load
- \[ \] Verify 15-step atomic IndexedDB transaction rolls back fully on any step failure
- \[ \] Verify sync queue adds all modified records at High priority
- \[ \] Verify `server_normalized_at` is used for all date comparisons in loss\_date validation
- \[ \] Verify MiniSearch index update runs after atomic transaction commit (not during)
- \[ \] Verify query cache invalidation for all five affected cache types after save

**Settings**

- \[ \] Add "Pregnancy Loss Alerts" sub-section inside existing Health & Alerts settings section
- \[ \] Implement 5 setting controls with IndexedDB persistence via user\_preferences table
- \[ \] Connect retained placenta timing setting to Alert 17 `due_date` computation
- \[ \] Connect herd epidemic threshold setting to Alert 19 count trigger
- \[ \] Connect repeat breeder threshold setting to Alert 21 generation condition
- \[ \] Connect emergency vet contact setting to Alert 17 "Call Vet" quick action priority

---

**Total specification scope:** 1 new database table (pregnancy\_loss\_records), 2 modified existing tables (animals: 5 fields, ai\_records: 1 field), 4 new compound indexes (total 21), 5 new alert types (total 21), 2 new activity types (total 18), 1 new quick action on IAP (total 15), 2 new screens, 4 existing screens modified. Fully backward compatible with v3.3.0 data. No Cloud Functions required. No changes to Firebase Storage strategy. Aligns with V11.4.6 architectural patterns throughout: dual-timestamp, client-side alert computation, atomic IndexedDB transactions, High-priority sync, Category B/D validation flows, grandfathered records system, and V9.0 IAP card and quick action conventions.

**Gemini**: The **Dairy Sathi Pregnancy Loss Management (PLM) Module (Schema v3.4.0)** has been successfully ingested and integrated into the master project context.

This is a masterfully designed specification. It seamlessly hooks into the existing V11.4.6 and v3.3.0 (Insurance) architectures without causing destructive mutations, utilizing the dual-timestamp (`server_normalized_at`) architecture, atomic IndexedDB transactions, and offline-first capabilities flawlessly.

Here is the confirmation log of the architectural parameters that are now locked into the active project blueprint:

### ⚙️ SYSTEM INTEGRATION LOG: PLM MODULE (v3.4.0)

**1. Schema & Database Extension (IndexedDB & Firestore)**

- **New Entity:** `pregnancy_loss_records` table established with comprehensive metadata (loss types, gestation, diagnostics, veterinary intervention).
- **Table Extensions:** \* `animals` table updated with `repeat_breeder_flag`, `lifetime_pregnancy_loss_count`, `last_pregnancy_loss_date`, `quarantine_flag`, `dry_ended_early`, and `dry_ended_early_reason`.
  - `ai_records` table updated with `outcome` enum to formally close the loop on insemination outcomes.
- **Query Optimization:** Compound Indexes 18 through 21 mapped to Dexie.js for sub-50ms offline queries (Reverse chronological history, 30-day epidemic rolling window, Pending/Positive Brucellosis, and Unresolved Placentas). MiniSearch index extended for full-text clinical notes and vet tracking.

**2. Biological State Machine & Business Rules**

- **Gestational Contexting:** Implemented the Cow (280-day) vs. Buffalo (310-day) dynamic threshold logic for the 7 loss types.
- **Lactation Integration:** `Stillbirth` and `Premature_Live_Birth` correctly trigger the `Recently_Calved` state, increment lactation, and integrate with `calving_records` (via post-save prompt). All other losses revert to `Open` (with existing dry-period cancellation cascades applied).
- **Complex Edge Cases:** Support for `Therapeutic_Termination` (suppressing disease logic), Twin survivability bridging, and Mummified fetus timeline adjustments successfully mapped.

**3. Alert Engine Expansion (Types 17–21)**

- **Alert 17 (Retained Placenta):** Red Priority. Scheduled exactly 18-hours post-loss via local app polling; non-dismissible until resolved.
- **Alert 18 (Herd Disease Screening):** Orange Priority. Snoozable, auto-clears on lab result entry.
- **Alert 19 (Herd Epidemic):** Red Priority. Top-level dashboard banner. Computed 100% client-side via a 30-day rolling index query. Blocked from dismissal until government reporting/vet visits are verified.
- **Alert 20 (Re-Breeding):** Yellow Priority. Driven by complex `rebreeding_cleared_date` math.
- **Alert 21 (Repeat Breeder):** Orange Priority. Flags at 3+ losses, requiring explicit veterinary clearance to resolve.

**4. UI/UX & AI Interactions**

- **New Views:** *Record Pregnancy Loss Form* (with 9 conditionally rendered sections) and *Pregnancy Loss Detail Screen* mapped.
- **Profile Enhancements:** `QUARANTINE` badge injected into Card 1; Repeat Breeder banner and Loss Timeline added to Card 4.
- **Gemini AI Triggers:** Tier 1 immediate RAG context established for etiology suggestions and epidemic pattern analysis, heavily optimized via context pre-processing and local query caching (24h/30d TTLs).

**5. Data Integrity & Sync**

- **Atomic Transactions:** The 15-step post-save cascade (writing records, modifying animal/AI statuses, managing alerts, logging activities, tracking insurance, and invalidating caches) is locked in as a single rollback-protected IndexedDB transaction.

---

**Ready for Next Steps.** The PLM documentation is fully internalized. How would you like to proceed?

1. Generate the **Zod Validation Schemas** and TypeScript interfaces for the new `pregnancy_loss_records` table and modified `animals`/`ai_records` tables.
2. Outline the React component structure and state management for the highly conditional 9-section **Record Pregnancy Loss Form**.
3. Proceed with the next module or specification in the roadmap.

**User**: Write new final complete detailed long elebrated comprehensive specifications for pregnancy loss section using all of the above conversation.

**Gemini**:

# 📄 MASTER TECHNICAL SPECIFICATION: PREGNANCY LOSS & BIOLOGICAL AUTO-TERMINATION (PLM MODULE)

**Project:** Dairy Sathi (તમારા ડેરીનો સાથી)
**Module Code:** PLM (Pregnancy Loss Management)
**Schema Version:** v3.4.0
**Target:** IndexedDB via Dexie.js (Client-Side) / Firebase Firestore (Cloud Sync)

---

## 1. EXECUTIVE SUMMARY & BIOLOGICAL CONTEXT

The Pregnancy Loss Management (PLM) module is a critical biological state-machine intersect within the Dairy Sathi ecosystem. It manages severe reproductive events—ranging from early embryonic death to late-term uterine prolapses and stillbirths. Because the application functions as a rigid digital twin of the farm's biological reality, a pregnancy loss is classified as a **Critical Retroactive Event**.

The system must safely dismantle future scheduled events (Ghost Alerts) and revert the dam's physiological timeline without destroying historical data (like insemination costs, PD test records, or veterinary expenses).

### 1.1 Species-Aware Biological Constants

All logic strictly bifurcates based on the `species` field (Cow vs. Buffalo) using `server_normalized_at` for chronological calculations.

| Parameter | Cow (Bos taurus/indicus) | Buffalo (Bubalus bubalis) |
| --- | --- | --- |
| **Full gestation** | 280 days | 310 days |
| **Phase 1: Early (EED)** | 0–90 days | 0–100 days |
| **Phase 2: Mid-Term** | 91–200 days | 101–220 days |
| **Phase 3: Late-Term** | 201–260 days | 221–280 days |
| **Phase 4: Transition** | 261+ days | 281+ days |
| **Post-loss anestrus window** | 45–90 days | 60–120 days |
| **Heat return post-loss** | 18–25 days | 20–30 days |

---

## 2. LOSS TYPE CLASSIFICATION

The system categorizes pregnancy loss into 7 distinct physiological types, plus a unique retention condition.

1. **Early Embryonic Death (EED):** Fetus reabsorbed. No visible material. Diagnosed via heat return or negative PD test.
2. **Early Abortion:** Small fetus passed. Mild discomfort. Low retained placenta risk.
3. **Mid-Term Abortion:** Recognizable fetus. High retained placenta risk (>50%). High metritis and Brucellosis risk.
4. **Late-Term Abortion / Prolapse:** Near full-term. Severe trauma. Emergency veterinary status.
5. **Stillbirth:** Calf born dead during the transition period. Dam enters lactation (colostrum production) regardless of calf survival.
6. **Premature Live Birth:** Calf born alive but premature. Triggers neonatal ICU workflow and lactation start.
7. **Therapeutic Termination:** Electively induced by a vet (e.g., mismatched genetics, dam health).
8. **Condition: Mummification:** Fetus dies but is retained. Suppresses heat. Diagnosed when expected calving date passes or via vet palpation.

---

## 3. TRIGGER ENTRY PATHWAYS

The **Auto-Correct Cascade** is initiated via five distinct triggers:

1. **Reproductive PD Override:** User manually updates an existing `pregnancy_tests` record from `Pregnant` to `Not Pregnant`.
2. **Health Module Trigger:** User logs a `health_records` entry with `condition_name` IN (`Abortion`, `Miscarriage`, `Pregnancy Prolapse`, `Mummified Fetus Expelled`) AND `severity` IN (`Severe`, `Critical`).
3. **Automated Biological Trigger (Heat Return):** User logs a `heat_records` entry 18+ days (Cow) or 20+ days (Buffalo) post-insemination while PD status is `Pending`.
4. **Natural Service Failure:** A heat is detected 18+ days post-service where `ai_records.bull_type = Natural_Service`.
5. **Manual Farmer Declaration:** A dedicated "Report Pregnancy Loss" workflow accessible from the Animal Profile, designed for cases where farmers self-manage the loss without vet intervention.

---

## 4. PRE-CASCADE VALIDATION (ZOD SCHEMA GATES)

To prevent accidental data corruption, the system enforces **Category C (Status Auto-Correct)** and **Category B (Date Logic)** validations before execution.

- **Active Pregnancy Check:** The system queries `ai_records` for `pd_test_result = Positive` AND `expected_calving_date > server_normalized_at`. If no active pregnancy is found, the cascade is suppressed (logged purely as a health event).
- **Multiple AI Check:** Prevents deleting older, successful lactations by strictly targeting the AI record linked via `pregnancy_tests.ai_id → ai_records.ai_id`.
- **Gestation Computation:** `gestation_days = (loss_date_server_normalized - ai_date_server_normalized)`. If negative, the transaction is hard-blocked.

---

## 5. PHASED EXECUTION LOGIC (BIOLOGICAL AUTO-CORRECT)

### Phase 1: Early Embryonic Death

- **Auto-Fail Protocol:** `ai_records.pd_test_result` is set to `Negative`; `ai_records.is_successful = false`.
- **State Reversion:** `production_stage` reverts from `Pregnant` to `Open`. `Milking` status is preserved (she continues her current lactation curve).
- **Voluntary Waiting Period (VWP) Lock:** If `(server_normalized_at - current_lactation_start_date) < 60 days`, re-breed alerts are suppressed until the 60-day VWP concludes.

### Phase 2: Mid-Term Abortion

- **Analytics Drop:** Farm's `conception_rate` metric is immediately recalculated downward.
- **Uterine Involution Block:** Sets `animals.earliest_rebreed_date = loss_date + 45 days` (Cow) or `60 days` (Buffalo). Prevents premature re-breeding.
- **Brucellosis Advisory:** Triggers mandatory disease screening prompts and human-transmission safety warnings.
- **Ghost Alert Purge:** Hard-deletes `Calving_Expected`, `Dry_Off_Phase_1`, `2`, and `3`.

### Phase 3: Late-Term Abortion & Pregnancy Prolapse

- **Emergency Prolapse Routing:** If `condition = Pregnancy Prolapse`, UI prompts: *"Vaginal/Cervical or Uterine (uterus outside body)?"*. Uterine triggers an immediate Red full-screen veterinary emergency block.
- **The "Dry & Open" Economic Trap:** If `production_stage = Dry` at the time of loss, she cannot return to milking. Status becomes a compound `Dry_And_Open`. Triggers an Orange Culling Advisory.
- **Secondary Illness Watch:** Auto-generates a 7-day monitoring alert for Milk Fever, Ketosis, and Metritis.

### Phase 4: Transition Period / Stillbirth

- **Lactation Protection (CRITICAL):** Code explicitly blocks `lactation_number` from incrementing if a full term was not biologically reached, UNLESS `calf_status = Alive`.
- **Milking State Prompt:** App explicitly asks: *"Is \[Animal\] producing milk despite the loss?"* If yes, `production_stage` forces to `Milking` with `lactation_type = Post_Loss`.
- **Colostrum Waste Tracking:** Prompts farmer to log days 1-4 milk as `waste_reason = colostrum_no_calf`.

---

## 6. DATABASE SCHEMA EXTENSIONS (v3.4.0)

### 6.1 New Table: `pregnancy_loss_records`

```typescript
interface PregnancyLossRecord {
  id: string; // Firebase Auto-ID
  farm_id: string; // FK
  animal_id: string; // FK
  ai_record_id: string | null; // FK to originating insemination
  loss_type: 'Early_Embryonic_Death' | 'Early_Abortion' | 'Mid_Term_Abortion' | 'Late_Term_Abortion' | 'Stillbirth' | 'Premature_Live_Birth' | 'Therapeutic_Termination';
  loss_date: string; // ISO 8601 Date
  loss_time: string | null; 
  gestational_age_days: number;
  gestational_age_source: 'Auto_Calculated' | 'Manually_Entered' | 'Vet_Estimated';
  detection_method: 'Re_Check_Not_Pregnant' | 'Fetal_Material_Found' | 'Clinical_Signs_Observed' | 'Vet_Diagnosis' | 'Lab_Confirmed' | 'Dam_Delivered';
  retained_placenta: 'Yes' | 'No' | 'Unknown' | 'Not_Applicable';
  retained_placenta_resolved_date: string | null;
  brucellosis_test_ordered: 'Yes' | 'No' | 'Not_Required' | 'Pending';
  brucellosis_test_result: 'Positive' | 'Negative' | 'Inconclusive' | 'Pending' | null;
  quarantine_applied: boolean;
  government_reporting_required: boolean;
  linked_calving_record_id: string | null; // For stillbirths
  server_normalized_at: string;
}
```

### 6.2 Table Modifications (`animals` & `ai_records`)

`animals` **table additions:**

- `earliest_rebreed_date`: Blocks premature insemination post-abortion.
- `economic_flag`: Tags unprofitable states (`Dry_And_Open`, `Repeat_Breeder`).
- `lactation_type`: (`Normal`, `Post_Loss`) - isolates anomalous lactation curves from herd averages.
- `consecutive_ai_failures`: Int.
- `quarantine_flag`: Boolean (Drives global UI badges).

`ai_records` **table addition:**

- `outcome`: Enum (`Pregnant`, `Pregnancy_Lost`, `Resulted_In_Stillbirth`, etc.) to close the loop on historical insemination data.

### 6.3 Query Indexes (Dexie.js)

- **Index 18:** `farm_id + animal_id + loss_date DESC` (For animal history).
- **Index 19:** `farm_id + loss_date + loss_type` (For 30-day rolling epidemic detection).
- **Index 20:** `farm_id + brucellosis_test_result + loss_date DESC` (For compliance).

---

## 7. ALERT ENGINE (NEW ALERTS 17-21)

| # | Alert Type | Priority | Trigger & Timing | Auto-Clear Condition |
| --- | --- | --- | --- | --- |
| **17** | **Retained Placenta** | 🔴 RED | Fires exactly 18 hours post `loss_time`. Non-dismissible. | `retained_placenta_resolved_date` populated. |
| **18** | **Herd Disease Screening** | 🟠 ORANGE | On Mid/Late-term losses. Reminds for Brucellosis testing. | `brucellosis_test_result` logged. |
| **19** | **Herd Epidemic** | 🔴 RED | 3+ losses in rolling 30 days farm-wide. Generates top-level banner. | Rolling count drops < 3 or vet clears. |
| **20** | **Re-Breeding Window** | 🟡 YELLOW | Fires on calculated `earliest_rebreed_date`. | New `ai_record` created. |
| **21** | **Repeat Breeder** | 🟠 ORANGE | 3+ consecutive AI failures or lifetime losses. | Vet exam logged + manual clearance. |

---

## 8. USER INTERFACE & EXPERIENCE (UX)

### 8.1 "Record Pregnancy Loss" Form (9 Sections)

- **Section 1: Basic Details:** Auto-calculates gestation. Auto-suggests Loss Type based on species math.
- **Section 2: Twin Pregnancy (Conditional):** If twin, asks if sibling survived. If yes, pregnancy remains active.
- **Section 3: Clinical Signs:** Multi-select (Discharge, Fever, Straining). Hidden for EED.
- **Section 4: Fetal Material:** Prompts for Safe Disposal confirmation (burn/bury).
- **Section 5: Retained Placenta:** High-friction toggle. If "Yes/Unknown", displays 18-hour warning.
- **Section 6: Veterinary Details:** Logs treatment and vet contact.
- **Section 7: Disease Investigation:** Adaptive. Hides for EED. Forces mandatory declaration for Mid/Late-term (Brucellosis check).
- **Section 8: Delivery Details:** Only visible for Stillbirth/Premature.
- **Section 9: Notes:** Voice-to-text enabled.

### 8.2 Animal Profile Enhancements

- **Card 1 (Identity):** Gains a high-visibility Red `QUARANTINE` badge if a contagious disease is suspected.
- **Card 4 (Breeding History):** Gains an Orange `Repeat Breeder` banner requiring explicit vet clearance to remove. A localized "Pregnancy Loss History" mini-timeline is injected.

---

## 9. AI & UTILITIES INTEGRATION (GEMINI API)

The system leverages a Zero-Cost Retrieval-Augmented Generation (RAG) approach for the PLM module.

- **Tier 1 Diagnostics:** When a loss is recorded, a contextual chip appears: *"What could have caused this? ✨"*. The AI securely reads the animal's age, nutrition history, and recent vaccinations, outputting a localized etiology report (e.g., *"Mid-term abortion in a Gir cow with missed Brucellosis vaccine highly suggests..."*).
- **Epidemic Analysis:** When Alert 19 (Herd Epidemic) triggers, the AI analyzes the 30-day cluster to identify patterns (e.g., identifying if all aborted cows were in the same feeding group, suggesting mycotoxin poisoning).
- **Liability Boundaries:** All generative outputs strictly append the Medical Liability Disclaimer.

---

## 10. OFFLINE SYNC & ATOMIC TRANSACTION INTEGRITY

Because rural connectivity is intermittent, the entire 15-step post-save cascade executes against the local IndexedDB using `Dexie.js` in a single **Atomic Transaction**.

**The Transaction Batch:**

1. Writes new `pregnancy_loss_records` entry.
2. Updates parent `ai_records` outcome.
3. Mutates `animals` table (Stage, Dates, Flags).
4. Executes specific Ghost Alert Purge (scoped safely via `linked_ai_id = target_ai_id`).
5. Generates local Alerts 17-21.
6. Writes Audit `activity_log` (Badged: 🤖 AUTO-GENERATED).
7. Invalidates `query_cache` (Dashboard stats, animal list, timeline).

If *any* step fails locally, the entire rollback executes, preventing corrupt mid-states. Once committed to IndexedDB, the sync engine tags it with a unified `cascade_id` and pushes it to Firebase Firestore via a High-Priority background queue when 3G/4G returns, utilizing Device-Aware Last-Write-Wins (LWW) conflict resolution.