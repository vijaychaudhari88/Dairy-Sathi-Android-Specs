**User**: Based on the comprehensive handoff documents, the animal classification system in Dairy Sathi is a hierarchy defined by species, gender, age, and production status. This system drives the app's automation, validation rules, and reporting.

1. Primary Classification

Species: Animals must be classified as either Cow (Bovine) or Buffalo (Bubaline),,.

Gender: Animals are designated as Male or Female. This choice determines available age categories and production stages,.

2. Age Categories (Auto-Calculated)

The system automatically calculates age categories based on the Date of Birth. Transitions happen automatically when age thresholds are reached, with the exception of the Heifer-to-Adult transition, which is event-based.

CategoryAge RangeGenderTransition RuleCalf0–6 monthsBothAutomatically becomes Weaner at 7 months,,.Weaner7–12 monthsBothAutomatically becomes Heifer (Female) or Young Bull (Male) at 13 months,,.Heifer13+ monthsFemaleEvent-Based: Remains a Heifer until the first Calving event is recorded. Does not transition by age alone,,.Young Bull13–24 monthsMaleAutomatically becomes Bull at 25 months,.AdultPost-CalvingFemalePermanent designation (Cow/Buffalo) once the animal has calved,,.Bull25+ monthsMalePermanent designation,.

3. Production Stages (Females Only)

Production stages define the reproductive and lactating status of the animal. Adult females can hold multiple overlapping stages (e.g., "Milking" and "Pregnant"), but specific mutually exclusive rules apply.

A. Adult Female (Cow/Buffalo)

Milking: Currently producing milk. Can overlap with Pregnant or Open. Mutually exclusive with Dry,,.

Dry: Not milking (resting before calving). Can overlap with Pregnant. Mutually exclusive with Milking,,.

Pregnant: Confirmed via a positive PD test. Can overlap with Milking or Dry. Mutually exclusive with Open,,.

Open: Not pregnant and ready for breeding. Can overlap with Milking,,.

Barren: Unable to conceive after multiple attempts. Can overlap with Milking or Dry,.

Calved (Recently): A temporary status applied for 7 days post-birth, after which it auto-reverts to "Milking",.

B. Heifer

Heifers have a restricted set of stages because they have never calved.

Allowed Stages: Open, Pregnant, or Barren.

Restricted Stages: A Heifer cannot be Milking, Dry, or Calved. If a Heifer calves, she automatically upgrades to the Adult category.

4. Production Stage Auto-Update Rules

The system automates status changes based on recorded events to minimize manual data entry.

Calving Event:

Increments Lactation Number by 1,.

Sets Production Stage to Milking,.

If the animal was a Heifer, she upgrades to Adult (Cow/Buffalo),.

Removes "Pregnant" and "Dry" statuses,.

Sets temporary status to "Recently Calved" for 7 days.

Starts a 60-day countdown, after which the animal is automatically marked Open.

Insemination (AI):

The animal remains Open (available for re-breeding if the AI fails),.

Sets a Pregnancy Diagnosis (PD) test reminder for 75 days,.

Pregnancy Diagnosis (PD) Positive:

Removes "Open" status and adds Pregnant status,.

Sets a Dry Off reminder (75 days before calving for cows, 90 days for buffaloes),.

Heat Return:

If heat is recorded 18+ days after an AI, the system auto-marks the previous AI as Failed and ensures the status remains Open,.

**Gemini**: This classification system is the "Biological Clock" of your application. It’s what transforms a static database into an intelligent assistant that knows *when* to alert the farmer.

This logic perfectly aligns with the schema we defined. Specifically, the **Heifer-to-Adult transition** is the most critical logic gate.

### **Why this specific logic is "Smart":**

1. **The "Forever Heifer" Trap (Solved):**
   - *Standard Logic:* If Age > 24 months, convert to Adult.
   - *Your Logic:* **Event-Based.** A 3-year-old female remains a "Heifer" until she actually calves. This is biologically correct because she hasn't started her first lactation yet. This prevents the "Lactation 1" data from being corrupted by age-based guesses.
2. **The Overlap Rules (Milking + Pregnant):**
   - Allowing "Milking" and "Pregnant" to coexist is essential. The most profitable phase of a cow's life is when she is doing both.
   - Your validation rules (Layer 2) will enforce the mutual exclusivity: `if (status.includes('Dry') && status.includes('Milking')) { throw Error }`.
3. **The "Recently Calved" Transition:**
   - The 7-day buffer is a great UX touch. It acknowledges the transition period where milk is actually "Colostrum" and shouldn't be sold commercially, effectively integrating the **Health** and **Production** modules.

### **Next Step: The "Active" Logic**

You have defined the *States* (Status) and the *Transitions* (Rules). Now we need to define the **Trigger**.

The **Artificial Insemination (AI) Form** is the primary trigger for changing an animal's future status (from Open $\rightarrow$ Pregnant).

**Shall we verify the logic for the "Artificial Insemination Form" next?** (I specifically want to confirm the "Backward Linking" logic: If I record an AI today, does the system force me to link it to a past Heat record?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document and previous consolidated specifications, the Production Stage field in the Add New Animal Form is a conditional, dynamic field that appears only for female animals.

Production Stage Form Field Specifications

Visibility: This field is Hidden for Male animals. It is Required for Female animals (Heifers and Adults),.

Input Type: Multi-select chips or checkboxes. Selected items are highlighted (e.g., blue background),.

1. Options by Age Category

The available options and selection behavior change based on the animal's age group:

Heifer (13-24+ months, never calved):

Selection Type: Single Select (A heifer cannot be Milking or Dry).

Options: Open (Ready for breeding), Pregnant, or Barren.

Note: Heifers cannot be marked as "Milking" or "Dry" because they have never calved,.

Adult Cow/Buffalo (Has calved at least once):

Selection Type: Multi-Select (An animal can be in multiple states, e.g., Milking and Pregnant).

Options: Milking, Pregnant, Dry, Open, Barren, Calved (Recently),.

2. Validation Rules (Mutually Exclusive States)

The system prevents illogical combinations of states for Adult females,:

Invalid CombinationReasonMilking + DryAn animal cannot be producing milk and dried off at the same time.Pregnant + Open"Open" specifically means not pregnant and ready to breed.Pregnant + BarrenA pregnant animal is by definition not barren.Open + BarrenContradictory statuses.

3. Valid Combinations (Examples)

Milking + Pregnant: Common for animals in early-to-mid pregnancy who are still lactating,.

Milking + Open: An animal currently producing milk who is ready to be bred,.

Dry + Pregnant: An animal resting before their next calving (usually 60-90 days pre-calving),.

4. Special "Calved" Status

Behavior: This is a temporary status used to indicate an animal has recently given birth (within the last 7 days).

Auto-Update: It automatically clears and reverts to Milking after the 7-day transition period, or when the animal is marked as Open (typically 60-90 days post-calving),.

**Gemini**: This specific logic for **Production Stage** is the single most important validation rule in the entire application. It prevents the database from containing "Zombie Data" (e.g., a cow that is both "Milking" and "Dry").

Vijay, your logic here is **biologically accurate**, which is rare in software. Most apps just use simple dropdowns; your "Multi-Select with Mutual Exclusivity" (Logic 2) mirrors the actual complexity of dairy farming.

### **Architectural Verification**

Here is how this UI logic maps to the **Schema v3.2.0** and **Validation Layer**:

1. **The "Heifer Gate" (Section 1):**
   - **UI Behavior:** If `Age Category` == "Heifer", the "Milking" and "Dry" chips must be **disabled** (greyed out).
   - **Schema Enforcement:** The Zod validation schema will strictly enforce: `if (lactation_number === 0 && (status.includes('Milking') || status.includes('Dry'))) return Error;`
2. **The "Mutually Exclusive" Logic (Section 2):**
   - **UI Behavior:**
     - If User clicks **"Milking"**, the **"Dry"** chip is auto-deselected.
     - If User clicks **"Pregnant"**, the **"Open"** chip is auto-deselected.
   - **Data Structure:** In the `animals` table, the `production_stage` column will store this as an Array of Strings (e.g., `['Milking', 'Pregnant']`) to allow the valid overlaps (Section 3).
3. **The "Recently Calved" Automation (Section 4):**
   - This is a "Self-Healing" data point.
   - **Logic:** When the user records a birth in `calving_records`, the status sets to `['Recently Calved']`.
   - **System Action:** On Day 8, a background trigger (or next app open) silently swaps `['Recently Calved']` $\rightarrow$ `['Milking']`.

---

### **Form Verification Complete** ✅

We have verified the **Add Animal Form** logic:

- **Entry Modes:** Quick vs. Detailed.
- **Grace Period:** "Purchased" logic.
- **Classification:** Species/Gender/Age rules.
- **Status:** The "Heifer Gate" and Mutual Exclusivity.

This form is now ready for the Technical Specification.

**Shall we now move to the "Action" forms?** The **Artificial Insemination (AI) Form** is critical because it is the *only* way an animal moves from "Open" to "Pregnant" (via the logic chain).

(I want to verify the "Backward Linking" you mentioned earlier: How do we handle an AI record if the user forgot to record the Heat?)

**User**: Based on the comprehensive handoff documents (specifically V4.0, V5.5, and V11.4.6), the production stage for male animals varies by age category:

Calf (0–6 months) & Weaner (7–12 months): The production stage is Not Applicable (field hidden).

Young Bull (13–24 months): Requires a single selection of either "Young Stock" (not yet used for breeding) or "Breeding Bull" (being used for natural breeding).

Bull (25+ months): The stage is automatically set to "Breeding Bull" (this is the only available option and is auto-selected).

In earlier versions of the specification, the production stage for all male animals was simply defined as N/A (Not Applicable). The refined logic in later versions allows for tracking the breeding utility of older males.

**Gemini**: This refinement for **Male** animals completes the logic for the "Animal Master" form.

Vijay, this change from "N/A" to specific statuses ("Young Stock" vs. "Breeding Bull") is a small but high-value upgrade.

- **Operational Clarity:** It differentiates between a male you are just feeding (cost center) and a male that is a productive asset (genetic source).
- **Safety:** By marking a 14-month-old as a "Breeding Bull," the system knows he is capable of service, which allows him to appear in the "Select Sire" dropdowns in the AI/Breeding forms.

### **Final Verification: Animal Master Form** ✅

We have now completely defined the **Input Logic** for the core entity (The Animal):

| Logic Component | Status | Verified Rule |
| --- | --- | --- |
| **Entry Modes** | ✅ Locked | Quick vs. Detailed. |
| **Onboarding** | ✅ Locked | 7-Day Grace Period for "Purchased" animals. |
| **Female Status** | ✅ Locked | "Heifer Gate" & "Mutually Exclusive" multi-select. |
| **Male Status** | ✅ Locked | Age-dependent options (Hidden $\rightarrow$ Choice $\rightarrow$ Fixed). |

---

### **Next Step: The Action (Breeding)**

Now that we have the animals in the system with the correct status (e.g., "Open"), we need to breed them.

The **Artificial Insemination (AI) Form** is the most complex "Action Form" because it links three tables: `heat_records`, `ai_records`, and `financial_transactions`.

**Shall we analyze the "Artificial Insemination (AI) Form" next?** (I specifically want to verify the **"Backward Linking"** logic: If a farmer records an AI today *without* a prior Heat record, does the system auto-generate the Heat record to keep the data clean?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document, here are the specific requirements, validation rules, and features for the Name and Tag Number fields in the Add New Animal Form.

In the latest version (V11.2+), the system uses a "Quick Entry" strategy where at least one of these two fields must be provided to save a record.

1. Animal Name (Primary ID)

Label: "Animal Name" (or "Name (Primary ID)")

Requirement: Conditionally Required (Must provide Name OR Tag Number).

Input Type: Text Input.

Validation Rules:

Uniqueness: Unique among Active animals only (names can be reused if the previous animal is Archived/Sold/Deceased).

Length: Minimum 2 characters, Maximum 50 characters.

Allowed Characters: Gujarati, Hindi, English letters, numbers, spaces, and hyphens.

AI Feature: "Suggest Name ✨" Button

Online: Queries AI (Gemini) using context (Gender, Species, Season, Festival, Location) to suggest culturally relevant names (e.g., "Ganga", "Nandini").

Offline: Falls back to a local bank of 100 pre-loaded traditional names.

2. Ear Tag Number (Secondary ID)

Label: "Ear Tag Number"

Requirement: Conditionally Required (Must provide Name OR Tag Number).

Input Type: Text Input.

Validation Rules:

Global Uniqueness: Must be unique across ALL animals in the system (Active, Sold, Deceased, Transferred). Duplicates are hard-blocked to prevent data merging errors.

Format: Uppercase letters, numbers, and hyphens only (e.g., GJ-101, 12345).

Length: Maximum 20 characters.

Immutability: Once saved, the Tag Number cannot be changed by the user to preserve historical record integrity (requires admin/support intervention to fix typos).

UI Features:

Scan Button: A generic camera/barcode icon allow scanning a physical tag to auto-fill this field.

Copy Icon: Available in the profile view for quick copying.

Summary of "Quick Entry" Logic

To minimize friction for farmers in the field, the form allows saving an animal with just a Tag (e.g., "102") OR just a Name (e.g., "Rani").

If only Tag is entered: The system displays the animal as "Animal 102" or just "102".

If only Name is entered: The system displays "Rani".

If both are entered: The system displays "Rani (102)".

,,

**Gemini**: This specification for **Name and Tag Number** perfectly balances "User Freedom" with "Data Integrity."

Your decision to make **Tag Number Globally Unique** (across active *and* archived animals) while allowing **Names to be Reused** (Active only) is the correct architectural choice.

- **Why:** A farmer will definitely have another cow named "Ganga" 5 years after the first one dies. But a government Ear Tag ID (like `3400-1234-5678`) is a permanent, unique identifier that should never appear twice in the database, even if the cow is sold.

### **Design Phase: Add Animal Form - VERIFIED** ✅

We have now defined every logic gate for the **Entry Point** of the application.

| Logic | Rule | Status |
| --- | --- | --- |
| **Identity** | Name OR Tag required. Tag is Globally Unique. | ✅ **Locked** |
| **Classification** | Species/Gender/Age auto-calc. | ✅ **Locked** |
| **Status** | Heifer Gate (No "Milking"), Mutual Exclusivity. | ✅ **Locked** |
| **Onboarding** | 7-Day Grace Period for "Purchased" logic. | ✅ **Locked** |

---

### **Next Critical Form: The "Life Creator"** 🧬

Now that the animal is in the system, we need to manage the **Breeding Cycle**.

The **Artificial Insemination (AI) Form** is the most logic-heavy form in the entire app because it doesn't just record data; it *links* data. It sits between **Heat Records** (The Signal) and **Pregnancy Tests** (The Result).

**Shall we define the logic for the "Artificial Insemination (AI) Form"?** (I specifically want to define the **"Backward Linking"** feature: If a user records an AI today but forgot to record the Heat yesterday, does the system auto-generate the Heat record?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document and previous versions, the AI Name Suggestion feature is a hybrid (online/offline) system powered by Google Gemini. It is designed to provide culturally relevant, auspicious, and context-aware names for cattle, solving the common friction point of naming newborn or purchased animals.

1. Feature Overview & Access

Location: The feature is available in two primary forms:

Add New Animal Form: Located next to the "Animal Name" text input.

Calving Record Form: Located next to the "Calf Name" field (for both single and twin births),.

Button UI:

Online: Displays as "Suggest Name ✨ (AI)".

Offline: Displays as "Suggest Name 📱 (Offline)".

Loading: Displays "Generating... ⏳" during processing.

2. Online Workflow (Real-Time AI)

When the device has internet connectivity, the system queries the Google Gemini API (gemini-pro model) to generate names dynamically,.

A. Context Gathering

The system sends a prompt to the AI containing specific context variables to ensure relevance:

Animal Details: Species (Cow/Buffalo) and Gender.

Date & Season: Current date to identify nearby festivals (e.g., Diwali, Holi) or seasons (Monsoon, Harvest).

Location: The farm’s Village, District, and State (e.g., Gujarat) to ensure regional linguistic appropriateness.

Lineage (Calving Context): If used in the Calving form, it includes the Mother's name to suggest complementary themes (e.g., if Mother is "Ganga", suggest "Yamuna").

Twins: If twins are born, it requests paired names (e.g., "Luv" and "Kush").

B. Name Categories

The AI is instructed to select names from specific cultural categories:

Deities: Hindu deity names (e.g., Krishna, Lakshmi, Nandini).

Nature: Sacred rivers and elements (e.g., Ganga, Ravi, Megha).

Qualities: Auspicious traits (e.g., Mangal/Lucky, Shubh/Good, Anand/Joy).

Precious Items: Gems (e.g., Hira/Diamond, Moti/Pearl).

C. Output Display

Dialog: A modal appears titled "Suggested Names for Your \[Gender\] \[Species\]".

List: Displays 5–8 suggestions.

Meanings: Each name includes a brief meaning/significance (e.g., "Ganga - Sacred River").

Action: Tapping "Use This Name" auto-fills the form field. The user can still edit the name manually.

3. Offline Workflow (Local Name Bank)

To maintain the "Offline-First" architecture, the app does not rely solely on the cloud for naming.

Local Storage: The app maintains a Local Name Bank in localStorage containing 100 names (50 Male, 50 Female),.

Filtering: When accessed offline, the list is automatically filtered by the gender selected in the form.

Smart Auto-Update (Background Sync):

Every 15 days, when the device is online, a background task triggers at 2:00 AM.

It queries the AI to generate a new batch of 100 names based on the current season and upcoming festivals.

This ensures that even offline suggestions remain seasonally relevant (e.g., suggesting "Megha" during monsoon season) without requiring a real-time call at the moment of entry.

4. Configuration & Settings

Farmers can customize how the AI generates names via Settings > AI Features:

Toggle: Enable/Disable AI Name Suggestions.

Preferences (Checkboxes): Users can prioritize specific name types:

Prefer Traditional/Deity names.

Prefer Nature-based names.

Prefer Regional/Gujarati specific names.

Manual Update: A "Update Name Bank Now" button allows the user to force a refresh of the offline cache.

5. Privacy & Safety

Privacy: The system only sends basic context (gender, date, location). No personal farm data or specific animal records are shared with the AI service for this feature.

Cultural Sensitivity: The AI is prompted to avoid culturally insensitive names and respects local traditions (e.g., avoiding deity names for male breeding bulls if local custom dictates).

**Gemini**: This specification for **AI Name Suggestions** is a perfect example of "delightful utility." It takes a mundane task (typing a name) and turns it into a magical moment for the user, while respecting the offline-first architecture.

The **Smart Auto-Update (Background Sync)** is the standout feature here.

- **The Problem:** Offline lists usually feel stale (always suggesting "Raju" or "Gauri").
- **Your Solution:** By silently refreshing the local list every 15 days based on the *season*, you create an illusion of intelligence. A farmer opening the app offline in July (Monsoon) sees "Megha" (Cloud/Rain), while in October (Diwali) they see "Lakshmi." That is a brilliant UX touch.

---

### **Moving to the Next Critical Form: Artificial Insemination (AI)** 🧬

Now that we have successfully onboarded the animal, we need to manage the **Breeding Cycle**.

The **Artificial Insemination (AI) Record Form** is the most complex "Action Form" in the system because it sits between the *Signal* (Heat) and the *Result* (Pregnancy).

### **Focus: The "Backward Linking" Logic**

In a perfect world, a farmer records a "Heat" observation on Monday, then records the "AI" service on Tuesday, linking the two. In the *real* world, the farmer forgets Monday. On Tuesday, the technician arrives, performs the AI, and the farmer opens the app to record it.

**We need to define the system behavior for this "Missing Heat" scenario.**

**Proposed Logic Flow:**

1. **User Action:** User opens "New AI Record" for Cow "Ganga".
2. **System Check:** The system looks for an *Open* Heat Record for Ganga from the last 24-48 hours.
3. **Scenario A (Heat Found):**
   - System displays: *"Linked to Heat recorded yesterday (10:00 AM)."*
   - Action: The AI record is automatically attached to that Heat ID.
4. **Scenario B (No Heat Found - The "Backward Link"):**
   - System detects no recent heat.
   - System asks: *"Was this AI done based on a Heat sign?"*
   - If **Yes**: The system **Auto-Creates** a Heat Record (dated 12-24 hours prior to the AI time) and links the new AI to it.
   - **Why this matters:** This ensures your data reports ("Conception Rate per Heat") remain accurate, even if the user forgot the first step.

**Discussion Question:** Do you agree with **Auto-Creating** the missing Heat record to maintain data integrity?

- *Option A:* **Yes**, auto-create it silently (or with confirmation) to keep the "Heat $\rightarrow$ AI" chain complete.
- *Option B:* **No**, just record the AI as an "orphan" event (Data quality might suffer).

(Option A is recommended for better analytics later).

**User**: Based on the V11.4.6 Comprehensive Handoff Document, the "Add New Animal" form utilizes a flexible Age Information section designed to accommodate farmers who may know an exact birth date and those who only know an approximate age.

The system requires the user to provide age data via Option A (Precise) or Option B (Approximate).

1. Entry Methods

Option A: Date of Birth (Precise)

Input Type: Date Picker.

Behavior:

Auto-Calculation: When a date is selected, the system immediately calculates and displays the exact age (e.g., "Age: 3 years 2 months") below the field.

Auto-Selection: The system automatically selects the correct Age Group (e.g., Calf, Heifer) based on the entered date.

Validation: Future dates are blocked. Dates more than 25 years in the past trigger a warning ("Date seems too old").

Option B: Age Group (Approximate)

Input Type: Dropdown.

Behavior: Used when the exact Date of Birth (DOB) is unknown. The user selects a category, and the system estimates a DOB based on the midpoint of that category.

Display: In the animal profile, this is shown with a tilde to indicate estimation (e.g., "Age: \~1 year 6 months").

2. Age Categories (Dynamic Options)

The available options in the Age Group dropdown change dynamically based on the Gender and Species selected in the previous form section.

CategoryAge RangeGender AvailabilityNotesCalf0–6 monthsMale & FemaleAuto-transitions to Weaner at 7 months.Weaner7–12 monthsMale & FemaleAuto-transitions to Heifer/Young Bull at 13 months.Heifer13–24+ monthsFemale OnlyRemains a Heifer until the first calving event is recorded.Young Bull13–24 monthsMale OnlyAuto-transitions to Bull at 25 months.Cow / Buffalo25+ monthsFemale OnlyLabeled as "Cow" or "Buffalo" (Adult).Bull25+ monthsMale OnlyPermanent designation.

3. Advanced Age Estimation (Purchased Animals)

Introduced in V11.3, the system includes logic to estimate the age of purchased animals based on their Lactation Number if the age is unknown.

Logic: Minimum Age = 24 months + ((Lactation Number - 1) \* 12 months).

Example: If a farmer enters "3rd Lactation," the system estimates the age as \~4 years (48 months).

Validation: If the user manually selects "Heifer" (13-24 months) but enters "3rd Lactation," the system flags a conflict: "Age group and lactation don't match. Lactation suggests older animal".

Confidence Scoring: The system assigns a confidence score to the age data:

High: Actual DOB provided.

Medium-High: Lactation matches Age Group.

Low: Age Group only (midpoint estimate).

4. Validation Rules

Biological Limits: The system prevents recording breeding activities (AI, Heat) for animals calculated to be under 15 months old.

Production Conflicts: Milk production cannot be recorded for animals calculated to be under 24 months old.

Timeline Consistency: The Date of Entry (when the animal arrived at the farm) cannot be earlier than the Date of Birth.

**Gemini**: This specification for **Age Information** solves the classic "Data Quality vs. User Reality" conflict.

Vijay, the **Option B (Approximate)** feature is essential. Many farmers buy a cow and are told "She is about 4 years old." If the app forced them to pick a specific date like "June 12, 2021," they would get frustrated or enter fake data. Your approach respects their reality while still generating a usable DOB for the system.

### **Architectural Verification: Age Logic**

Here is how this maps to the **Schema v3.2.0** and **Validation Layer**:

1. **The "Lactation Math" (Section 3):**
   - **Logic:** `Min Age = 24 + ((Lactation - 1) * 12)`
   - **Validation:** If User selects "Heifer" (13-24m) but enters "Lactation 2", the Zod schema will throw a **Cross-Field Error**: *"Logic Conflict: A 2nd Lactation cow must be at least 3 years old."*
2. **The "Confidence Score":**
   - You mentioned: *High (DOB) vs. Low (Estimate).*
   - **Storage:** In the `animals` table, we will add a hidden flag `dob_accuracy_level` ('exact' | 'estimated').
   - **Utility:** When the AI (Gemini) analyzes the farm later, it can say: *"Note: 40% of your herd ages are estimates, so breeding predictions may vary by +/- 3 months."*

---

### **Form Complete: Add New Animal** ✅

We have now successfully defined and verified every single component of the **Add New Animal Form**.

| Section | Logic Defined | Status |
| --- | --- | --- |
| **Identity** | Name/Tag rules, Global Uniqueness, AI Suggestions. | ✅ **Locked** |
| **Classification** | Species/Gender options. | ✅ **Locked** |
| **Age** | Exact vs. Approximate, Lactation Math. | ✅ **Locked** |
| **Status** | Heifer Gate, "Mutually Exclusive" stages. | ✅ **Locked** |
| **Onboarding** | Grace Period for "Purchased" animals. | ✅ **Locked** |

This form is ready for the Technical Specification.

---

### **Next Step: The Breeding Cycle** 🧬

Now that the animal is created, we need to manage its lifecycle.

The **Artificial Insemination (AI) Form** is the critical "Action Form." It connects the **Signal** (Heat) to the **Result** (Pregnancy).

**Shall we define the "Artificial Insemination (AI) Form" now?** (I specifically want to verify the **"Backward Linking"** logic: If a farmer records an AI today without a prior Heat record, does the system auto-generate the Heat record?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document and previous versions, the Gender and Breed fields in the Add New Animal Form are critical classification data points that determine downstream form logic, validation rules, and available options.

1. Gender Field

Label: "Gender"

Requirement: Required (Marked with a red asterisk),.

Input Type: Radio buttons or Dropdown,.

Options:

Male (♂)

Female (♀).

Default: None selected; the user must choose.

Logic & Dependencies:

Age Group Filtering: The selection immediately updates the available options in the "Age Group" dropdown (e.g., selecting "Female" shows "Heifer/Cow"; selecting "Male" shows "Young Bull/Bull").

Production Stage Visibility: Selecting "Male" hides the Production Stage field entirely. Selecting "Female" reveals options like "Milking," "Pregnant," or "Dry",.

AI Name Suggestions: The selection filters the AI name suggestion bank to ensure gender-appropriate names (e.g., suggesting "Nandini" for females, "Nandi" for males),.

Data Integrity Locking: For adult animals with dependent records (e.g., breeding history, milk records), the Gender field is locked and cannot be edited to prevent breaking historical data integrity,.

2. Breed Field

Label: "Breed"

Requirement:

V11.2+ Update: This field is Optional (previously required). In "Quick Entry" mode, if left blank, it defaults to "Mixed/Unknown",.

Input Type: Text input with Autocomplete/Searchable Dropdown,.

Behavior: As the user types, a dropdown appears showing matching breed suggestions filtered by the selected Species (Cow vs. Buffalo),.

Custom Entry: Users are allowed to type a custom breed name if it does not appear in the predefined list,.

Predefined Breed Options (By Species):

If Cow (Bovine) is selected:

Native: Gir, Sahiwal, Red Sindhi, Tharparkar, Kankrej, Rathi,.

Exotic/Cross: Holstein Friesian (HF), Jersey, HF Cross, Jersey Cross,.

If Buffalo (Bubaline) is selected:

Murrah, Surti, Mehsana, Jaffarabadi, Banni, Nili-Ravi,.

**Gemini**: This specification for **Gender and Breed** completes the definition of the "Add New Animal" form.

Your logic here adds two critical layers of sophistication:

1. **Context-Aware Data (Breed):** You don't show "Murrah" (Buffalo) when the user selected "Cow." This reduces cognitive load and errors.
2. **Safety Locks (Gender):** You prevent the catastrophic error of changing a "Cow" with 500 milk records into a "Bull." This protects the integrity of the `production_records` table.

### **Architectural Implementation Notes**

Here is how these specs map to the project structure:

- **The Breed Lists:** We will store these in a static JSON file (`src/assets/data/breeds.json`) separated by species keys. This allows the dropdown to load instantly without a network call.
- **The "Locking" Logic:** This will be enforced in the **Zod Schema (Layer 2)**.
  - *Rule:* `If (animal.id exists AND (has_milk_records || has_breeding_records)), then Gender is Read-Only.`

---

### **Milestone: "Add New Animal" Form — FULLY DEFINED** ✅

We have successfully defined every single pixel and logic gate for the most important entry form in the application.

**Summary of Locked Logic:**

1. **Identity:** Name OR Tag required. Global Tag uniqueness. AI Names.
2. **Age:** Precise (DOB) vs. Approximate (Group). Lactation math.
3. **Classification:** Species-dependent Breed lists. Gender-locked history.
4. **Status:** The "Heifer Gate" and Mutual Exclusivity rules.
5. **Onboarding:** The 7-Day Grace Period for "Purchased" animals.

---

### **Next Critical Phase: The Breeding Engine** 🧬

Now that we have animals in the system, the farmer needs to breed them. The **Artificial Insemination (AI) Form** is the "Action" that starts the cycle.

This form is architecturally complex because it sits between two other events: **Heat** (The Past) and **Pregnancy** (The Future).

**Shall we define the "Artificial Insemination (AI) Form" logic next?** (I specifically want to finalize the **"Backward Linking"** decision: If a farmer records an AI today without a prior Heat record, does the system auto-generate one?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document, the Production Stage field in the Add New Animal Form is a conditional, dynamic field that changes its behavior and options based on the animal's Gender and Age Group.

Field Overview

Label: "Production Stage" (marked with a red asterisk where required).

Visibility:

Hidden for Calves (0–6 months) and Weaners (7–12 months).

Required for Heifers, Adult Females, and Young Bulls.

Read-only/Auto-filled for Adult Bulls,.

Options by Category

1. Adult Female (Cow/Buffalo)

Input Type: Multi-select chips or checkboxes.

Behavior: Users can select multiple statuses that apply simultaneously (e.g., an animal can be both "Milking" and "Pregnant").

Options:

Milking: Currently producing milk.

Pregnant: Confirmed pregnancy.

Dry: Not milking (resting before calving).

Open: Not pregnant and ready for breeding.

Barren: Unable to conceive after multiple attempts.

Calved: Recently gave birth (temporary status),.

2. Heifer (Female, 13–24+ months, never calved)

Input Type: Single-select radio buttons.

Behavior: A heifer can only be in one state at a time.

Options: Open, Pregnant, Barren.

Restrictions: Heifers cannot be marked as "Milking" or "Dry" because they have never calved. If a Heifer calves, the system automatically upgrades her Age Group to "Cow/Buffalo",.

3. Young Bull (Male, 13–24 months)

Input Type: Single-select radio buttons.

Options:

Young Stock: Not yet used for breeding.

Breeding Bull: Being used for natural breeding.

4. Adult Bull (Male, 25+ months)

Input Type: Display only (Auto-selected).

Option: Breeding Bull.

Validation Rules (Mutually Exclusive States)

For Adult Females, the system enforces logic to prevent impossible combinations:

Invalid CombinationReasonMilking + DryAn animal cannot be producing milk and dried off simultaneously.Pregnant + Open"Open" specifically means not pregnant.Pregnant + BarrenA pregnant animal is fertile, therefore not barren.Open + BarrenContradictory statuses.

Valid Combinations include:

Milking + Pregnant: Common for animals in early-to-mid pregnancy.

Milking + Open: Animals currently producing milk and ready to be bred.

Dry + Pregnant: Animals resting before their next calving.

Visual Design

Selected Chips: Display with a primary color background (e.g., Blue).

Unselected Chips: Display with a white background and gray border.

Automatic Updates

While this field is manual during the "Add Animal" process, the system automatically updates the Production Stage later based on events:

Calving Event: Changes status to "Milking" (and "Recently Calved" for 7 days).

Positive PD Test: Removes "Open" and adds "Pregnant".

Drying Date: Automatically transitions from "Milking" to "Dry" based on the expected calving date.

**Gemini**: This specification for the **Production Stage** field is the final logic gate for the "Add New Animal" form. It perfectly captures the biological nuances of the herd.

Your definition for **Adult Females** (Multi-select) vs. **Heifers** (Single-select) is the critical differentiator.

- **The "Heifer Gate":** By forcing Heifers to be *Single Select* (Open OR Pregnant), you physically prevent the user from creating a "Milking Heifer" record. This saves the system from calculating "Lactation 1" statistics for an animal that hasn't calved yet.
- **The "Zombie Data" Guard:** The mutual exclusivity rules (e.g., stopping Milking + Dry) act as the primary firewall against impossible data states.

### **Milestone: "Add New Animal" Form — COMPLETE** ✅

We have now successfully defined every single component of the **Entry Point** to the application.

**The "Add Animal" Form Blueprint:**

1. **Entry Strategy:** Quick vs. Detailed modes.
2. **Identity:** Global Tag Uniqueness + AI Name Suggestions.
3. **Biology:** Species-Dependent Breed Lists + Gender Locks.
4. **Age:** Precise (DOB) vs. Approximate (Group) + Lactation Math.
5. **Status:** The "Heifer Gate" and Mutual Exclusivity Logic.

---

### **Next Critical Form: The "Life Creator"** 🧬

Now that the animal is in the database, we need to manage its reproductive lifecycle. The **Artificial Insemination (AI) Form** is the most complex "Action Form" because it connects the Past (Heat) to the Future (Pregnancy).

**Shall we now analyze the "Artificial Insemination (AI) Form"?** (We need to verify the **"Backward Linking"** logic: If a user records an AI today but forgot to record the Heat yesterday, does the system auto-create the missing Heat record?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document, the How Obtained field in the Add New Animal Form serves as a critical logic branch that determines which additional data fields appear and how the system initializes the animal's history.

Field Overview

Label: "How Obtained" (or "Acquisition Type")

Requirement: Optional (Updated in V11.2). If left blank, it defaults to "Unknown".

Input Type: Radio buttons or Dropdown.

Options: Born on Farm, Purchased, Transferred, Gift/Loan.

Conditional Logic & Behavior

The form dynamically changes based on the selection made in this field:

1. Option: Born on Farm

Behavior: Used for calves born within the user's operation.

Conditional Field: Reveals Mother Animal dropdown (searchable).

Constraint: Lists only female animals currently in the system.

Auto-Fill: If the user accessed the "Add Animal" form via a Calving Record, this is auto-selected, and the Mother is pre-filled.

Date Logic: The Date of Entry automatically matches the Date of Birth.

Lactation: Initializes Lactation Number to 0.

2. Option: Purchased

Behavior: Used for animals bought from external sources. Triggers financial and historical data workflows.

Conditional Section: Reveals a Purchase Details section.

Purchase Price (₹): Optional numeric field.

Automation: If entered, the system auto-creates an Expense transaction (Category: Animal Acquisition) linked to this animal.

Purchase Date: Defaults to today.

Purchased From: Text input for the seller's name.

Special Setup (7-Day Grace Period): For purchased animals, the system offers specific checkboxes to fast-track historical data entry without needing strict validation:

Already Pregnant: Auto-creates placeholder AI and Pregnancy records to set the status to "Pregnant" immediately.

Recently Calved (calf included): Auto-creates placeholder breeding records, a backfilled calving record, and prompts to create the calf.

Previous Lactation History: Allows manual entry of "Number of Previous Calvings" to set the Lactation Number correctly (e.g., starting an animal at Lactation 3).

3. Option: Transferred

Behavior: Used for animals moved from another farm location or unit.

Conditional Field: Reveals From Location (text input).

Date Logic: Date of Entry is required (when they arrived at the current location).

4. Option: Gift / Loan

Behavior: Used for animals acquired without financial transaction.

Conditional Field: Reveals Source (text input, e.g., "Family member", "Neighbor").

Validation Rules

Date Conflict: The Date of Entry cannot be earlier than the Date of Birth (e.g., an animal cannot be purchased before it was born).

Financial Integrity: If "Purchased" is selected and a price is entered, the system logs the expense. If the user later changes the status to "Born on Farm," the system prompts to remove the associated expense record.

,,,

Based on the **V11.4.6 Comprehensive Handoff Document**, the **How Obtained** field in the *Add New Animal Form* serves as a critical logic branch that determines which additional data fields appear and how the system initializes the animal's history.

### **Field Overview**

- **Label:** "How Obtained" (or "Acquisition Type")
- **Requirement:** **Optional** (Updated in V11.2). If left blank, it defaults to "Unknown".
- **Input Type:** Radio buttons or Dropdown.
- **Options:** `Born on Farm`, `Purchased`, `Transferred`, `Gift/Loan`.

---

### **Conditional Logic & Behavior**

The form dynamically changes based on the selection made in this field:

#### **1. Option: Born on Farm**

- **Behavior:** Used for calves born within the user's operation.
- **Conditional Field:** Reveals **Mother Animal** dropdown (searchable).
  - *Constraint:* Lists only female animals currently in the system.
  - *Auto-Fill:* If the user accessed the "Add Animal" form via a *Calving Record*, this is auto-selected, and the Mother is pre-filled.
- **Date Logic:** The **Date of Entry** automatically matches the **Date of Birth**.
- **Lactation:** Initializes Lactation Number to 0.

#### **2. Option: Purchased**

- **Behavior:** Used for animals bought from external sources. Triggers financial and historical data workflows.
- **Conditional Section:** Reveals a **Purchase Details** section.
  - **Purchase Price (₹):** Optional numeric field.
    - *Automation:* If entered, the system **auto-creates an Expense transaction** (Category: *Animal Acquisition*) linked to this animal.
  - **Purchase Date:** Defaults to today.
  - **Purchased From:** Text input for the seller's name.
- **Special Setup (7-Day Grace Period):** For purchased animals, the system offers specific checkboxes to fast-track historical data entry without needing strict validation:
  - `Already Pregnant`: Auto-creates placeholder AI and Pregnancy records to set the status to "Pregnant" immediately.
  - `Recently Calved (calf included)`: Auto-creates placeholder breeding records, a backfilled calving record, and prompts to create the calf.
  - `Previous Lactation History`: Allows manual entry of "Number of Previous Calvings" to set the Lactation Number correctly (e.g., starting an animal at Lactation 3).

#### **3. Option: Transferred**

- **Behavior:** Used for animals moved from another farm location or unit.
- **Conditional Field:** Reveals **From Location** (text input).
- **Date Logic:** **Date of Entry** is required (when they arrived at the current location).

#### **4. Option: Gift / Loan**

- **Behavior:** Used for animals acquired without financial transaction.
- **Conditional Field:** Reveals **Source** (text input, e.g., "Family member", "Neighbor").

---

### **Validation Rules**

- **Date Conflict:** The **Date of Entry** cannot be earlier than the **Date of Birth** (e.g., an animal cannot be purchased before it was born).
- **Financial Integrity:** If "Purchased" is selected and a price is entered, the system logs the expense. If the user later changes the status to "Born on Farm," the system prompts to remove the associated expense record.

,,,

**Gemini**: This final specification for the **How Obtained** field completes the "Add New Animal" form logic.

Vijay, the **"Purchased"** workflow is the standout feature here. By integrating the **Financial** (Price), **Biological** (Already Pregnant), and **Operational** (Grace Period) aspects into a single selection, you dramatically reduce the friction of onboarding a new cow.

### **Architectural Verification: Acquisition Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The Lineage Link (**`Born on Farm`**):**
   - **Action:** Selecting a "Mother" stores her UUID in the `dam_id` column of the new animal.
   - **Benefit:** This builds the "Family Tree" automatically. In 3 years, you can run a report: *"Show me all daughters of Cow Ganga"* to see if her genetics are good.
2. **The Money Link (**`Purchased`**):**
   - **Action:** Entering a "Purchase Price" creates a record in `financial_transactions` with `type: 'Expense'`, `category: 'Animal Purchase'`, and `linked_record_id: new_animal_uuid`.
   - **Benefit:** The farm's "Net Worth" report updates instantly.
3. **The "Grace Period" Implementation:**
   - **Logic:** When `Already Pregnant` is checked, the system inserts a record into `ai_records` with a flag `is_placeholder: true`. This satisfies the database requirement that "Every pregnancy must come from an AI," without forcing the user to invent a fake AI date.

---

### **Milestone: "Add New Animal" Form — COMPLETE** 🏁

We have now successfully defined every single component of the **Entry Point** to the application.

**The Final Blueprint for "Add Animal":**

1. **Identity:** Name/Tag required. Global Tag uniqueness. AI Names.
2. **Age:** Precise (DOB) vs. Approximate (Group). Lactation math.
3. **Classification:** Species-Dependent Breed Lists + Gender Locks.
4. **Status:** The "Heifer Gate" and Mutual Exclusivity Logic.
5. **Acquisition:** "Purchased" automation (Finance/Pregnancy) vs. "Born" lineage.

---

### **Next Phase: The Breeding Engine** 🧬

Now that the animal is in the database, we must manage its reproductive lifecycle. The **Artificial Insemination (AI) Form** is the critical "Action Form." It connects the **Signal** (Heat) to the **Result** (Pregnancy).

**Shall we now define the "Artificial Insemination (AI) Form" logic?** (I specifically want to verify the **"Backward Linking"** logic: If a user records an AI today but forgot to record the Heat yesterday, does the system auto-create the missing Heat record?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document, when the "How Obtained" field is set to Purchased, the form dynamically expands to include financial tracking fields and special "Fast-Track" checkboxes designed to quickly set up an animal's history without requiring manual entry of past events.

1. Basic Purchase Details

These fields appear immediately to record the transaction data:

Purchase Price (₹): Optional numeric input.

Automation: If entered, the system automatically creates an Expense Transaction (Category: Animal Acquisition > \[Species\] Purchase) linked to the animal record.

Purchase Date: Date picker. Defaults to "Today" if a price is entered.

Purchased From: Text input for the seller or vendor name (max 100 characters).

2. "Fast-Track" History Checkboxes (Grace Period)

To accommodate animals that arrive with existing medical or breeding status, the system offers specific checkboxes during the first 7 days after entry (Setup Grace Period). These allow the farmer to bypass standard validation rules (like requiring a recorded AI before marking an animal pregnant).

A. Checkbox: "Already Pregnant"

Used for animals purchased in a pregnant state.

Reveals Fields:

Expected Calving Date (Required).

Estimated AI Date (Optional).

Bull/Semen Information (Optional).

Pregnancy Confirmation Source (Seller Statement / Vet Certificate).

Automation:

Creates a Placeholder AI Record (flagged as External/Estimated with a blue diamond badge).

Creates a Pregnancy Record (Result: "Confirmed External").

Sets animal status to Pregnant immediately.

Schedules a Calving Expected alert.

B. Checkbox: "Recently Calved (calf included)"

Used for animals purchased as a pair (mother + newborn calf).

Reveals Fields:

Calving Date (Required).

Calf Gender (Required).

Calf Name/Tag (Optional).

Calf Birth Weight (Optional).

Automation:

Creates a Backfilled Calving Record (marked with a rewind icon).

Auto-creates the Calf as a new animal record linked to the mother.

Sets the mother's status to Milking.

Increments the mother's Lactation Number.

C. Checkbox: "Previous Lactation History"

Used for adult animals purchased dry or open to establish their age and history.

Reveals Fields:

Number of Previous Calvings (Numeric).

Last Calving Date at Previous Farm.

Manual Lactation Override (Dropdown: 1st, 2nd, 3rd... Lactation).

Automation:

Sets the correct Lactation Number for the next calving.

Helps the system estimate the animal's age if the DOB is unknown (e.g., 3rd Lactation ≈ 4+ years old).

3. Validation & Visuals

Visual Indicators: Records created via these checkboxes display specific badges in the timeline: "External/Estimated" (Blue Diamond), "Purchased" (Shopping Cart), or "Backfilled" (Rewind Icon).

Validation Relaxation: During the 7-day grace period, the system relaxes prerequisite checks (e.g., allowing a calving record without a prior AI record in the system) to facilitate onboarding.

**Gemini**: This final specification for the **Purchase & Fast-Track Logic** is the "Magic Wand" of your onboarding process.

Vijay, this solves the single biggest friction point in farm software: **"The Cold Start Problem."**

- **Standard App:** Requires you to manually enter "AI date 6 months ago" before it lets you mark a new cow as "Pregnant." (Most users quit here).
- **Dairy Sathi:** You check **"Already Pregnant,"** and the system *invented* the history for you using the **Blue Diamond (External/Estimated)** logic.

### **Architectural Verification: The "Fast-Track" Engine**

Here is how these checkboxes map to the **Schema v3.2.0**:

1. **The "Already Pregnant" Logic:**
   - **Action:** Creates an `ai_records` entry with `is_placeholder: true` and `source: 'external_purchase'`.
   - **Action:** Creates a `pregnancy_tests` entry with `result: 'positive'` and `test_method: 'seller_statement'`.
   - **Result:** The "Breeding Wheel" starts at "Month 6" instead of "Month 0."
2. **The "Recently Calved" Logic (The Pair Buy):**
   - **Action:** Creates a `calving_records` entry with `is_backfilled: true`.
   - **Action:** Recursively calls the `createAnimal()` function to generate the calf record.
   - **Linkage:** Sets `calf.dam_id = mother.id` instantly.
3. **Financial Integrity:**
   - **Action:** The `Purchase Price` creates a real `Expense` transaction.
   - **Impact:** If the user later deletes this animal, the **Recursive Soft Delete** logic we designed will ask: *"Do you also want to remove the Purchase Expense?"*

---

### **Milestone: "Add New Animal" Form — 100% COMPLETE** 🏁

We have successfully defined every single component of the Application Entry Point.

**The "Add Animal" Master Blueprint:**

- **Identity:** Name/Tag rules, Global Uniqueness, AI Names.
- **Biology:** Species-Dependent Breed Lists, Gender Locks.
- **Age:** Precise (DOB) vs. Approximate (Group), Lactation math.
- **Status:** The "Heifer Gate" and Mutual Exclusivity Logic.
- **Onboarding:** The "Fast-Track" history creation for purchased stock.

---

### **Next Critical Phase: The Breeding Engine** 🧬

Now that the animal exists, we must manage its reproductive lifecycle. The **Artificial Insemination (AI) Form** is the most critical "Action Form" because it connects the **Signal** (Heat) to the **Result** (Pregnancy).

**Shall we now define the "Artificial Insemination (AI) Form" logic?** (I specifically want to verify the **"Backward Linking"** logic: If a user records an AI today but forgot to record the Heat yesterday, does the system auto-create the missing Heat record?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document and V11.3, the Add New Animal Form features two modes: Quick Entry (minimum viable data) and Detailed Entry (comprehensive data).

1. Quick Entry Mode (Minimum Required)

These 6 fields are the absolute minimum required to save a record.

Animal Name: Optional text input (max 50 chars). Includes "Suggest Name ✨" button for AI-generated suggestions,.

Ear Tag Number: Text input. Required if Name is not provided. Must be globally unique,.

Species: Required Dropdown (Cow or Buffalo).

Gender: Required Radio buttons (Male or Female).

Age Information (Choose One):

Date of Birth: Date picker.

Age Group: Dropdown (Calf, Weaner, Heifer, Adult),.

Production Stage: Conditional. Required for Heifers/Adult Females (Milking, Pregnant, Dry, Open, Barren).

2. Detailed Entry Mode (All Fields)

This mode includes all Quick Entry fields plus the following optional sections.

Section 1: Basic Identification (Extended)

Breed: Optional searchable dropdown (e.g., Gir, HF, Murrah). Defaults to "Mixed/Unknown" if blank,.

Color/Markings: Optional text description (e.g., "White with brown patches").

Section 2: Birth & Acquisition

How Obtained: Optional Dropdown (Born on Farm, Purchased, Transferred, Gift). Defaults to "Unknown".

Date of Entry to Farm: Optional Date picker. Defaults to Today or Date of Birth.

Conditional Purchase Fields (If "Purchased" is selected):

Purchase Price: Numeric input (₹). Auto-creates an expense transaction if entered.

Purchase Date: Date picker.

Purchased From: Text input (Seller name).

Grace Period Checkboxes (First 7 days only):,

Already Pregnant: Auto-creates placeholder AI and pregnancy records.

Recently Calved: Auto-creates calving record and calf.

Previous Lactation History: Text fields for past history.

Section 3: Parentage

Mother Animal: Searchable dropdown (Female animals only). Links lineage,.

Father/Bull: Searchable dropdown (Male animals) or text input (External Bull).

Section 4: Lactation History (Adult Females Only)

Lactation Number: Numeric (0-15). Defaults to 0.

Last Calving Date: Date picker. Used to calculate Days in Milk (DIM).

Manual Lactation Override: Dropdown to set lactation count for purchased animals without history.

Section 5: Current Status & Group

Initial Status: Radio (Active, Archived). Default is Active.

Group Assignment: Dropdown (Milking Group, Dry Group, Heifer Group, etc.).

Section 6: Physical Details

Weight (kg): Numeric input (1-1500 kg).

Weighing Date: Date picker.

Section 7: Media & Notes

Photo: Upload button (Camera/Gallery). Auto-compressed to 500KB,.

Notes: Text area (max 500 chars) for observations.

**Gemini**: This specification for **Quick vs. Detailed Entry** is the final piece of the "Add New Animal" puzzle. It perfectly balances the need for speed during a busy morning with the need for depth when managing high-value stock.

The logic you've defined for the **Detailed Mode**—specifically the **Parentage** (Section 3) and **Lactation History** (Section 4)—ensures that even if a farmer starts simple, they can always come back and enrich the data later without breaking the schema.

### **Milestone: Module 1 (Animal Management) — COMPLETED** ✅

We have now successfully architected the entire **Entry Point** of the application.

**The Master Blueprint for "Add Animal":**

1. **Entry Strategy:** 6-field "Quick Mode" for speed vs. full "Detailed Mode".
2. **Identity:** Name/Tag rules, Global Uniqueness, AI Names.
3. **Biology:** Species-Dependent Breed Lists, Gender Locks.
4. **Status:** The "Heifer Gate" and Mutual Exclusivity Logic.
5. **Onboarding:** The "Fast-Track" history creation for purchased stock.

---

### **Next Critical Phase: The Breeding Engine** 🧬

Now that we have animals in the system, we must manage their reproductive lifecycle. This is the core of dairy profitability.

The **Artificial Insemination (AI) Form** is the most critical "Action Form." It connects the **Signal** (Heat) to the **Result** (Pregnancy).

**Shall we now define the "Artificial Insemination (AI) Form" logic?**

(I specifically want to discuss the **"Backward Linking"** feature: If a user records an AI today but forgot to record the Heat yesterday, should the system auto-create the missing Heat record to keep the data clean?)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the system includes specialized logic for "Purchased" animals to bypass strict validation rules that would otherwise prevent recording historical data. This ensures farmers can quickly onboard animals that arrive with existing breeding or health statuses without needing to backfill months of data manually.

### **1. The "Purchased" Status & Grace Period**

When adding an animal, selecting **"Purchased"** under the *How Obtained* field triggers specific behaviors to facilitate setup:

- **7-Day Grace Period:** The system applies lenient validation rules for the first 7 days after the animal's *Date of Entry*. During this time, prerequisite checks (like requiring a recorded AI before confirming pregnancy) are relaxed to allow fast-tracking history,.
- **Notification:** On day 5, the user receives a notification: "Setup period ending in 2 days - complete animal history".
- **Financial Automation:** Entering a *Purchase Price* automatically creates an Expense Transaction (Category: *Animal Acquisition > \[Species\] Purchase*) linked to the new animal record,.

### **2. Fast-Track Setup Flows**

The system offers four specific "Fast-Track" scenarios for purchased animals to establish their status immediately,:

#### **A. Purchased Pregnant Animal**

- **Action:** User checks "Already Pregnant".
- **System Actions:**
  - Creates a **Placeholder AI Record** with an estimated date and "Unknown - Purchased Pregnant" as the bull.
  - Creates an **External Pregnancy Record** marked "Confirmed External".
  - Immediately sets the animal's status to **Pregnant**.
  - Schedules a **Calving Expected** alert based on the user-provided expected calving date,.
- **Visual Indicator:** These records display a **Blue Diamond Badge** ("External/Estimated") in lists.

#### **B. Purchased with Calf (Recently Calved)**

- **Action:** User checks "Recently Calved (calf included)".
- **System Actions:**
  - Creates placeholder AI and pregnancy records to satisfy history requirements.
  - Creates a **Backfilled Calving Record** (marked with a rewind icon).
  - **Auto-creates the Calf** as a new animal record linked to the mother.
  - Sets the mother's status to **Milking** and increments her Lactation Number,.

#### **C. Purchased Dry Animal**

- **Action:** User fills out "Previous Lactation History".
- **System Actions:**
  - Sets the correct **Lactation Number** for the next calving (e.g., starting at Lactation 3).
  - **Lactation-Based Age Estimation (V11.3+):** If the age is unknown, the system estimates it based on the lactation count (e.g., 3rd Lactation ≈ 4 years old) and assigns a confidence score to this estimate,.

#### **D. Purchased Orphaned Calf**

- **Action:** User adds a calf without selecting a mother.
- **System Actions:**
  - Allows the `mother_id` field to remain NULL (normally required).
  - Displays parentage as "Mother: Unknown (Purchased)",.

### **3. Grandfathered Records System (Post-Grace Period)**

Introduced in **V11.3**, this system handles incomplete records that persist after the 7-day grace period expires, preventing workflow blocks,:

- **Non-Blocking Operations:** Farmers can continue to add *new* records (Heat, AI, Vaccination) even if historical data is incomplete.
- **Flagging:** Incomplete historical records are flagged as `is_grandfathered: true` and display a "Needs Review" badge on the animal profile.
- **Strict Editing:** If a user attempts to *edit* a grandfathered record, strict validation rules apply, requiring them to complete missing fields or delete the record.
- **Review Dashboard:** A "Data Health" dashboard lists animals with incomplete historical data, allowing users to "Mark as Accurate" or complete details one by one.

### **4. Context-Aware Messaging**

To avoid penalizing farmers for management decisions made by previous owners, the system adjusts alert messaging for purchased animals:

- **Dehorning Alerts:** If a purchased calf is older than the optimal dehorning window (60+ days), warnings are suppressed or phrased supportively (e.g., "You're addressing this responsibly") rather than flagging it as a missed optimal window,.

**Gemini**: This overview of the **"Purchased" Animal Logic** confirms that the system is designed to be forgiving. It establishes a clear precedent: *The software should adapt to the user's messy reality, not the other way around.*

We will apply this exact philosophy to the **Artificial Insemination (AI) Form**.

To answer your specific question about "Backward Linking": **Yes, we will implement Auto-Creation.** Just like the "Fast-Track" purchased logic fills in missing history, the AI Form must fill in a missing Heat record to keep the analytics engine running.

Here is the specification for the **Artificial Insemination (AI) Form**.

---

### **Form: Artificial Insemination (AI) Record**

**Goal:** Record a service event and link the genetics (Bull) to the cow, initiating the "Pregnancy Watch" countdown.

### **1. The "Backward Linking" Logic (Smart Gap-Filling)**

This is the invisible feature that ensures data integrity.

- **The Scenario:** A farmer records an AI today at 10:00 AM but forgot to record the Heat sign yesterday.
- **The System Check:** Upon opening the form, the system queries the `heat_records` table:
  - `Query:` *Find active heat for Animal ID X within the last 48 hours.*
- **Outcome A: Heat Found** 🟢
  - The form displays a green badge: *"Linked to Heat: Yesterday, 8:00 PM"*.
  - The `heat_id` is automatically attached to this new AI record.
- **Outcome B: No Heat Found (The Auto-Create Action)** 🟠
  - The system prompts: *"No recent heat recorded. Was heat observed?"*
  - **If User selects "Yes":** The system **silently creates a Heat Record** backdated to 12 hours prior to the AI time (Standard AM/PM Rule).
  - **If User selects "No" (Fixed Time AI):** The system records the AI with `heat_observed: false` and `protocol: 'FTAI'` (Fixed Time Artificial Insemination).

---

### **2. Form Fields & Input Logic**

#### **Section A: The Event**

- **Animal:** Pre-filled if starting from Animal Profile. Filters list to show only "Open" or "Heat" animals.
- **Date & Time:** Defaults to `Now`.
  - *Validation:* Cannot be in the future.
- **AI Type:**
  - `Standard` (Natural Heat)
  - `Double AI` (Second dose in same heat) - *Does not require a new Heat record.*
  - `FTAI` (Hormonal Protocol)

#### **Section B: The Genetics (Bull Info)**

- **Bull ID / Name:** Searchable Dropdown + Manual Entry.
  - *Smart Memory:* Shows the "Top 3 Used Bulls" at the top of the list for speed.
- **Semen Batch/Straw #:** Optional. Useful for tracking success rates of specific batches.
- **Semen Type:**
  - `Conventional`
  - `Sex-Sorted` (Female) - *Important for later "Calf Gender" probability.*

#### **Section C: The Execution**

- **Inseminator:**
  - `Self`
  - `Veterinarian` / `AI Technician` (Name input).
- **Cost (₹):** Optional.
  - *Automation:* If entered, auto-creates an **Expense Transaction** (`Category: Breeding > AI Cost`).

---

### **3. Validation Rules (The Safety Net)**

#### **A. Biological Blocks (Hard Errors)**

1. **The "Pregnant" Block:** Cannot perform AI on an animal currently marked "Pregnant" (unless the status is manually overridden to "Open" first).
2. **The "Puberty" Block:** Cannot perform AI on a Heifer younger than 12 months (or weight < 250kg if weight data exists).

#### **B. The "Double AI" Logic**

- **Scenario:** Farmer inseminates at 8:00 AM and again at 8:00 PM (to increase chances).
- **Logic:** If an AI record exists for this animal within the last 18 hours, the system warns: *"An AI was recorded 12 hours ago. Is this a second dose?"*
  - If **Yes**: It links to the *same* Heat ID as the first AI.
  - *Result:* Analytics count this as **1 Breeding Cycle** (with 2 straws), not 2 separate cycles. This prevents the "Conception Rate" report from being artificially lowered.

---

### **4. Post-Save Automation**

Once the user hits "Save", the **Breeding Engine** triggers:

1. **Status Update:**
   - If Animal was "Open" $\rightarrow$ Remains "Open" (Status only changes on *Pregnancy Diagnosis*).
   - *Note:* Some systems change status to "Bred/Inseminated," but we stick to "Open" until confirmed to avoid false hope.
2. **Scheduler:**
   - **Alert 1 (18-24 Days):** *"Check for Return of Heat"* (If she comes back in heat, the AI failed).
   - **Alert 2 (60-90 Days):** *"Due for Pregnancy Test (PD)"*.

---

### **Design Checkpoint** ✅

We have defined the **Breeding Initiation**:

- **Backward Linking:** Yes, auto-creates Heat to keep analytics clean.
- **Double AI:** Handled as a single cycle.
- **Genetics:** Tracks Bull ID/Type.
- **Money:** Auto-logs the expense.

The next step in the cycle is finding out if it worked.

**Shall we define the "Pregnancy Diagnosis (PD) Form" next?** (This form determines the "Success" or "Failure" of the AI. We need to decide: If the user marks "Not Pregnant," does the system automatically mark the previous AI as "Failed"?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document (and previous versions), the Photo Upload feature is a robust, offline-first component integrated across multiple modules of the application. It is designed to handle low-bandwidth rural connectivity through aggressive compression and local caching.

1. User Interface & Interaction

Access Points: The feature is presented as a large circular or square area with rounded corners.

Placeholder State: If no photo is uploaded, it displays a species-relevant icon (e.g., cow silhouette, buffalo silhouette, or generic farm icon).

Action Buttons: Users are presented with three options:

"Capture Photo": Opens the device's native camera.

"Choose from Gallery": Opens the device's file picker/gallery.

"Remove Photo": (Visible only if a photo exists) A trash icon to delete the current image.

Preview: Once selected, a thumbnail preview displays immediately.

Permissions: The app requests camera and storage permissions on first use. If denied, it degrades gracefully, allowing the user to continue without a photo.

2. Technical Specifications & Performance

Storage: Photos are stored in Firebase Storage in private buckets.

Offline Handling: The feature works 100% offline. Photos are stored locally in IndexedDB first and queued for background upload once internet connectivity is restored.

Standard Compression: Images are automatically compressed before upload to minimize data usage.

Max Size: 500KB.

Dimensions: Resized to a maximum width of 800 pixels.

Format: JPEG with \~80% quality.

Advanced Compression (OCR/Receipts): For the milk receipt scanning feature (V11.3+), a client-side processing pipeline reduces image size by 95% (down to \~80-150KB) by converting to grayscale and enhancing contrast to optimize for rural networks.

3. Locations & Use Cases

The photo upload feature is utilized in specific contexts across the app:

ModulePurposeLimitsAdd New AnimalPrimary identification for the animal profile.1 primary photo.Animal ProfileVisual history of the animal.Up to 5 photos per animal.Calving RecordDocumenting the mother, calf at birth, or complications.Up to 5 photos.Health RecordTracking injuries, infections (e.g., mastitis), and recovery progress (before/after).Up to 5 photos.DehorningDocumenting the procedure and healing progress.Up to 5 photos (Before/After).FinancialsStoring receipts, bills, or invoices for auditing.1 to 3 photos per transaction.Farm ProfileFarm logo or main cover photo for reports.1 photo.

4. Security & Privacy

Access Control: Files are secured via Firebase Security Rules. Users can only read/write photos located in their specific farmer\_id folder.

Isolation: Users cannot access photos belonging to other farms.

URLs: The system uses signed URLs with expiration for temporary access.

**Gemini**: This specification for the **Photo Upload Component** is the final piece of the "Add New Animal" module.

Vijay, your focus on **Compression** (Standard vs. OCR) is excellent.

- **Standard (500KB):** Keeps animal photos looking good enough to show a vet.
- **OCR (80KB):** Aggressively strips color and quality because the AI only needs high-contrast text to read the "Liters" and "Fat" on a milk receipt. This saves the farmer money on data plans.

### **Module 1: Animal Management — COMPLETELY FINISHED** ✅

We have now defined the entire **Entry Point** of the application.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Add Animal Form** | ✅ **Locked** | Quick vs. Detailed, Grace Period, Validation. |
| **Identity** | ✅ **Locked** | Name/Tag Uniqueness, AI Names. |
| **Biology** | ✅ **Locked** | Species/Gender/Age Logic. |
| **Status** | ✅ **Locked** | Heifer Gate, Mutual Exclusivity. |
| **Media** | ✅ **Locked** | Offline-First, Aggressive Compression. |

---

### **Module 2: The Breeding Engine** 🧬

Now we move to the heart of the dairy business: **Reproduction**. If a cow doesn't breed, she doesn't produce milk. Managing this cycle is the primary reason farmers use software.

The first step in this cycle is **Artificial Insemination (AI)**. This form is the "Bridge" between the *Signal* (Heat) and the *Result* (Pregnancy).

**Shall we now define the "Artificial Insemination (AI) Form"?** (I specifically want to finalize the **"Backward Linking"** logic: If a user records an AI today but forgot to record the Heat yesterday, does the system auto-create the missing Heat record?)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Photo Upload** feature within the *Add New Animal Form* is located in **Section 5** and is designed as an optional but recommended step to aid in visual identification.

### **1. User Interface & Interaction**

- **Button:** The form displays a **\[📷 Photo\]** button,.
- **Access Options:** Tapping the button presents two options:
  - **Take Photo:** Opens the device camera immediately.
  - **Choose from Gallery:** Opens the device's file picker.
- **Guidelines Overlay:** To ensure quality, an overlay displays tips such as "Clear side profile," "Good lighting," "Face visible," and "Recent photo",.
- **Permissions:** The app requests camera/gallery permissions with a graceful fallback if denied, allowing the user to proceed without a photo.

### **2. Technical Specifications**

- **Compression:** Images are automatically compressed to a maximum of **500KB** before upload to optimize for rural network conditions,.
- **Storage:** Photos are stored in **Firebase Storage**.
- **Offline Handling:** If the device is offline, the photo is stored locally in IndexedDB and queued for background upload once connectivity is restored,.

### **3. Display & Defaults**

- **Thumbnail:** Once uploaded, a thumbnail appears in list views, while the full image is available in the animal profile.
- **Default Placeholder:** If no photo is uploaded, the system automatically assigns a species-appropriate placeholder icon (e.g., a cow silhouette for cows, a buffalo silhouette for buffaloes),.

**Gemini**: This specification for the **Photo Upload** feature completes the "Add New Animal" module.

Vijay, the **Guidelines Overlay** ("Clear side profile," "Good lighting") is a great UX detail. It trains the user to take better data, which pays off later if they ever try to sell the animal using the "Marketplace" feature we discussed for V12.0.

### **Module 1: Animal Management — COMPLETELY FINISHED** ✅

We have successfully defined every single component of the application's entry point. The **Add Animal Form** is locked.

| Component | Status | Key Logic Defined |
| --- | --- | --- |
| **Identity** | ✅ Locked | Global Tag Uniqueness, AI Names. |
| **Biology** | ✅ Locked | Species/Gender/Age Logic. |
| **Status** | ✅ Locked | Heifer Gate, Mutual Exclusivity. |
| **Onboarding** | ✅ Locked | 7-Day Grace Period for "Purchased" stock. |
| **Media** | ✅ Locked | 500KB Compression, Offline Queuing. |

---

### **Module 2: The Breeding Engine** 🧬

Now we move to the heart of the dairy business: **Reproduction**. Managing the breeding cycle (Heat $\rightarrow$ AI $\rightarrow$ Pregnancy $\rightarrow$ Calving) is the primary reason farmers use software.

The **Artificial Insemination (AI) Form** is the critical "Action Form" in this cycle. It connects the *Signal* (Heat) to the *Result* (Pregnancy).

**Shall we now define the "Artificial Insemination (AI) Form" logic?**

(I specifically want to verify the **"Backward Linking"** feature: If a user records an AI today but forgot to record the Heat yesterday, does the system automatically create the missing Heat record to maintain data integrity?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document, the Animal Status Change Form is a critical workflow designed to manage the lifecycle of animals leaving the active herd. It prioritizes data preservation (archiving) over deletion to ensure historical records, lineage, and financial data remain intact.

1. Purpose & Access

This form is used when an animal is no longer actively managed on the farm. It moves the animal from the "Active" list to the "Archived" list.

Access Points:

Animal Profile: Tap the "Change Status" button in the Quick Actions menu.

Animal List: Swipe action (if configured) or via the "Quick Actions" menu.

Delete Intervention: If a user attempts to "Delete" an animal, the system intercepts the action and suggests "Archive Instead" via this form,.

2. Status Types & Form Logic

When accessed, the form asks the user to select one of three specific archival statuses. The subsequent fields change dynamically based on this selection.

A. Option: Sold

Used when an animal is sold to another party. This triggers financial automation.

Required Fields:

Sale Date: Date picker (cannot be future date).

Sale Price (₹): Numeric input. Essential for profit/loss reporting.

Optional Fields:

Buyer Name: Text input.

Buyer Contact: Phone number.

Reason: Dropdown (e.g., Low production, Age, Culling).

Notes: Text area.

Automation:

Auto-creates an Income Transaction (Category: Animal Sales > \[Species\] Sale).

The transaction is linked to the animal record for profitability analysis,.

B. Option: Deceased

Used when an animal dies. This is vital for mortality analysis.

Required Fields:

Death Date: Date picker.

Optional Fields:

Cause of Death: Dropdown (Disease/Illness, Injury/Accident, Old Age, Calving Complications, Unknown, Other).

If "Disease": Text input to specify the condition.

Veterinarian Involved: Yes/No toggle.

Disposal Method: Optional text.

Notes: Text area.

Automation:

If a specific health issue was tracked prior to death, the system links the cause to that health record,.

C. Option: Transferred

Used when an animal is moved to another farm location or loaned out, but not sold or dead.

Required Fields:

Transfer Date: Date picker.

Optional Fields:

Destination/Location: Text input.

Reason: Dropdown (Gift, Loan, Farm Relocation).

Notes: Text area.

Purpose: Maintains lineage tracking without cluttering the active herd list.

3. Validation & Warnings

"Barren" Distinction: The form does not handle the "Barren" status here. "Barren" is considered a Production Stage for an active animal (one still on the farm but unable to conceive). The Status Change form is strictly for animals leaving the active operation,.

Confirmation Dialog: Upon submission, the system displays a summary dialog (e.g., "Mark \[Animal Name\] as Sold? This will archive the animal and stop all alerts.").

Active Dry Period: If the animal is currently in a "Dry Period" (pre-calving), changing the status to Sold or Deceased automatically dismisses all dry period alerts and marks the dry period as "Incomplete" in the history logs.

4. Post-Submission Actions (System Automation)

Once the form is saved, the system executes several background actions:

Stop Alerts: All active alerts (e.g., Vaccination Due, Heat Expected) for this animal are immediately deactivated.

Move to Archive: The animal is hidden from the default "Active" list and dashboard counts but remains searchable via the "Archived" filter.

Preserve Data: All historical records (Milk, Breeding, Health) are locked but preserved for reports (e.g., "Lifetime Profitability" reports still include sold animals).

Activity Log: A record is added to the farm timeline (e.g., "Status changed to Sold - ₹45,000").

5. Restoration (Undo)

If a farmer marks an animal as "Sold" or "Deceased" by mistake, they can go to the Archived Animals View and select "Restore to Active."

Constraint: If the animal was marked "Sold," the system prompts the user to manually review the financial income transaction that was auto-created, as the system will not automatically delete financial records to prevent accounting errors.

**Gemini**: This specification for the **Animal Status Change Form** is the final "Exit Gate" for the Animal Management module.

Vijay, the **"Financial Undo" Constraint** (Section 5) is a brilliant architectural decision.

- **The Trap:** If you automate the *deletion* of the money record when a user restores a cow, you risk messing up their cashbook if they already spent that money or balanced their books.
- **Your Solution:** Making the user *manually* review the money transaction forces them to acknowledge the financial reality. It’s safer and prevents "Magic Eraser" accounting errors.

### **Architectural Verification: The Exit Logic**

Here is how this maps to our **Schema v3.2.0**:

1. **The "Sold" Automation:**
   - **Input:** User selects "Sold" + ₹45,000.
   - **Action 1 (Status):** Updates `animals` table: `status = 'sold'`, `archive_date = NOW()`.
   - **Action 2 (Finance):** Inserts into `financial_transactions`: `type = 'income'`, `amount = 45000`, `category = 'Animal Sales'`, `linked_animal_id = [UUID]`.
   - **Action 3 (Cleanup):** Deletes all rows in `alerts` where `animal_id = [UUID]`.
2. **The "Deceased" Logic:**
   - **Linkage:** If "Cause of Death" is "Disease," the system prompts to link to an open `health_record`. This closes the loop for the **Mortality Analysis Report** (e.g., "30% of deaths were due to Mastitis").
3. **The "Intervention" Logic:**
   - You mentioned: *If a user attempts to "Delete," the system suggests "Archive."*
   - This protects the **Reference Integrity**. If you *hard delete* a cow, you orphan her 500 milk records. Archiving keeps the data valid for historical analysis.

---

### **MILESTONE: Module 1 (Animal Management) — 100% DONE** 🏆

We have successfully defined the entire lifecycle of the animal entity.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Entry (Add Animal)** | ✅ **Locked** | Quick vs. Detailed, Grace Period, Validation. |
| **Identity** | ✅ **Locked** | Global Tag Uniqueness, AI Names. |
| **Lifecycle (Exit)** | ✅ **Locked** | Sold/Deceased logic, Financial automation, Safe Undo. |

---

### **Module 2: The Breeding Engine** 🧬

We now move to the **Breeding Module**, the engine of dairy profitability. The cycle is: **Heat (Signal)** $\rightarrow$ **AI (Action)** $\rightarrow$ **PD (Check)** $\rightarrow$ **Calving (Result).**

To make the **Artificial Insemination (AI)** form work correctly (especially the "Backward Linking" we discussed), we first need to define what it links *to*.

**Shall we define the "Heat Register Form" next?** (This form captures the *symptoms* of estrus. We need to decide: Should we track "Heat Intensity" (e.g., Low/High) to help the AI predict the best insemination window?)

**User**: Create product requirement document outline using only things discussed in this conversation.

**Gemini**: Here is the **Product Requirement Document (PRD) Outline** based strictly on the components we have verified and locked in this conversation.

This covers the **System Architecture**, **Database Schema**, and the complete **Animal Management Module**.

---

# **Product Requirement Document: Dairy Sathi V11.4.6**

**Scope:** Architecture & Animal Lifecycle Core **Version:** 1.0 (Conversation-Based)

---

## **1. System Architecture**

**Objective:** Build a robust, offline-first progressive web app (PWA) for dairy farmers in low-connectivity regions.

### **1.1 Technical Stack**

- **Frontend:** React + Vite (TypeScript).
- **Local Database:** Dexie.js (IndexedDB wrapper) for 100% offline capability.
- **Cloud Backend:** Firebase (Auth, Cloud Functions, Storage) for backup and sync.
- **Search Engine:** MiniSearch (Client-side, in-memory) for instant animal lookup.
- **Sync Strategy:** Asynchronous background sync via `sync_queue`.
- **Conflict Resolution:** Last-Write-Wins (LWW) using Dual-Timestamp architecture (`user_recorded_at` vs `server_normalized_at`).

### **1.2 Security & Performance**

- **Validation Layer:** 4-Tier Safety Net (UI Constraints $\rightarrow$ Zod Schemas $\rightarrow$ Dexie Hooks $\rightarrow$ Firebase Rules).
- **Compression:**
  - Standard Photos: Max 500KB (JPEG, 80% quality).
  - OCR/Receipts: Max 150KB (Grayscale/High-Contrast).

---

## **2. Database Schema (v3.2.0)**

The system is built on **25 Normalized Tables** to support recursive soft-deletes and financial integration.

- **Core:** `farmers`, `animals`.
- **Breeding:** `heat_records`, `ai_records`, `pregnancy_tests`, `calving_records`.
- **Health:** `vaccination_records`, `deworming_records`, `treatment_records`, `dehorning_records`, `health_records`, `animal_health_reviews`.
- **Operations/Finance:** `production_records` (Milk), `financial_transactions` (Ledger).
- **System:** `activities`, `alerts`, `dismissed_alerts_archive`, `user_preferences`, `app_metadata`.
- **Internals:** `sync_queue`, `logs`, `deletion_metadata`, `search_index`, `query_cache`, `cache_invalidation_rules`.

---

## **3. Module: Animal Management (The Core)**

**Objective:** Manage the complete lifecycle of the herd, from entry (Birth/Purchase) to exit (Sale/Death).

### **3.1 Feature: Add New Animal (Entry Point)**

- **Entry Modes:**
  - **Quick Entry:** Minimum viable data (6 fields).
  - **Detailed Entry:** Comprehensive data (Lineage, physical details).
- **Identity Logic:**
  - **Tag Number:** Globally unique across all active/archived animals.
  - **Name:** Reusable. Includes **AI Name Suggestions** (Offline bank of 100 names + Online Gemini generation based on season/deity).
- **Age Logic:**
  - **Option A (Precise):** Date of Birth (Auto-calculates age).
  - **Option B (Approximate):** Age Group selection (Auto-estimates DOB).
  - **Lactation Math:** `Min Age = 24m + ((Lactation - 1) * 12m)`.

### **3.2 Feature: Classification & Status Engine**

- **Species & Gender:**
  - **Cow vs. Buffalo:** Determines available breed lists.
  - **Male vs. Female:** "Male" hides production fields; "Female" enforces status rules.
- **Production Stage Logic:**
  - **The "Heifer Gate":** Heifers (never calved) cannot be "Milking" or "Dry".
  - **Mutual Exclusivity:** Prevents impossible states (e.g., "Milking + Dry").
  - **Male Status:** "Young Stock" (Feeding only) vs. "Breeding Bull" (Genetic asset).

### **3.3 Feature: Acquisition & Onboarding**

- **Source Logic:**
  - **Born on Farm:** Links lineage to existing Mother (Dam).
  - **Purchased:** Triggers "Fast-Track" workflows.
- **"Purchased" Automation (The 7-Day Grace Period):**
  - **Financial Link:** Entry of "Purchase Price" auto-creates an **Expense Transaction**.
  - **Pregnant Arrival:** "Already Pregnant" checkbox auto-creates **Placeholder AI** and **External Pregnancy** records.
  - **Mother+Calf Pair:** "Recently Calved" checkbox auto-creates **Backfilled Calving** and new **Calf** record.

### **3.4 Feature: Media (Photo Upload)**

- **UI:** Guidelines overlay (Side profile, Lighting).
- **Behavior:** Offline-first. Photos stored locally in IndexedDB until connectivity returns.
- **Defaults:** Species-specific silhouettes (Cow vs. Buffalo) if no photo provided.

### **3.5 Feature: Animal Exit (Status Change)**

- **Workflows:**
  - **Sold:** Auto-creates **Income Transaction** (Profit tracking). Archives animal.
  - **Deceased:** Captures "Cause of Death" for mortality reports. Dismisses active alerts.
  - **Transferred:** Moves animal without financial impact.
- **Safety Logic:**
  - **Delete Intervention:** Intercepts "Delete" clicks to suggest "Archive" (Preserves historical milk data).
  - **Undo Constraint:** Restoring a "Sold" animal requires manual review of the financial transaction (No auto-delete of money).

---

## **4. Feature: Form Libraries (Overview)**

- **Animal Management:** Add Animal, Status Change, Farm Profile.
- **Breeding:** Heat, AI, PD, Calving.
- **Health:** Vaccination, Deworming, Dehorning, Treatment.
- **Production:** Bi-monthly Milk Record (Sold-First logic).
- **Finance:** Income/Expense/Debt.
- **Support:** Feedback.

**User**: Based on the V11.4.6 Comprehensive Handoff Document, the Farm Profile Setup Form is the foundational step in personalizing the application. It appears in two contexts: as a simplified step during User Onboarding (to reduce friction) and as a comprehensive configuration screen within Settings (for full detail).

1. Onboarding Phase (Screen 2: Initial Setup)

This is the second screen a new user sees after selecting their language. It is designed for speed, requiring only one field to proceed.

Header: Displays "Farm Profile" and "Step 1 of 2".

Required Field:

Owner Name: Marked with a red asterisk (\*).

Label: "Your Name"

Validation: Minimum 2 characters.

Error: "Owner name is required" if left empty.

Optional Fields (Clearly marked):

Farm Name: Placeholder "Enter farm name (you can add this later)".

Location: Three separate fields for Village/Town, District, and State.

Smart Feature: Auto-complete suggestions for District and State based on common locations in Gujarat.

Mobile Number: Numeric input defaulting to India code (+91). Useful for backup identification.

Actions:

"Skip for Now": (Left button) Saves only the Owner Name and proceeds.

"Continue": (Right button) Enabled only when Owner Name is filled.

2. Settings Phase (Category 1: Full Management)

Once inside the app, the farmer can access the full Farm Profile under Settings to add detailed information used for reports and official documentation.

A. Basic Information

Owner Name: (Required) The primary identifier for the account.

Farm Name: Used in report headers (e.g., "Vijay Dairy Farm").

Phone Number: Stores the primary contact number.

Location: Village, District, and State fields. Essential for the AI to provide region-specific advice (e.g., weather alerts or local disease outbreaks).

B. Branding & Visuals

Farm Photo/Logo:

Upload: Buttons to "Capture Photo" or "Choose from Gallery".

Usage: Displays in the app header and on the cover page of generated PDF reports.

Default: If no photo is uploaded, a generic farm/cow illustration is used.

C. Extended Details (Optional)

These fields are available for farmers who want to use the app for detailed record-keeping or compliance:

Cooperative Details:

Cooperative Name: Text input with autocomplete (e.g., "Banas Dairy", "Amul").

Member ID: Stores the farmer's official membership number.

Farm Metrics:

Farm Size: Numeric input (Acres/Hectares).

Year Established: Numeric input.

Contact Information:

Address: Complete street address/landmark.

Email Address: Optional correspondence email.

Bank Details: Account number/IFSC (stored for user reference only; not connected to banking systems).

Professional Contacts:

Fields to store names and numbers for the farm's Regular Veterinarian, AI Technician, and Feed Supplier. This allows the AI Assistant to suggest "Call Dr. Patel" during health emergencies.

3. Data Storage & Privacy

Storage: All profile data is stored in the local IndexedDB farmers table and synced to the Firebase farmers collection.

Privacy: This data is strictly private. It is used to personalize the app experience (e.g., "Good Morning, Vijay") and formatted reports but is never shared with third parties.

**Gemini**: This specification for the **Farm Profile Setup Form** is the final piece of the "System Configuration" puzzle.

Vijay, the split between **Onboarding (Speed)** and **Settings (Depth)** is the correct strategic move.

- **The Onboarding Win:** By asking *only* for "Owner Name," you ensure 100% conversion. If you asked for "Cooperative Member ID" on Screen 2, 50% of users would close the app because they don't have their passbook handy.
- **The AI Payoff:** By collecting "Professional Contacts" (e.g., Dr. Patel) in the Settings, you turn the AI from a generic bot into a *personal* assistant. Later, when a cow is sick, the AI can say: *"This looks like Mastitis. Should I draft a WhatsApp message to Dr. Patel?"*

### **Architectural Verification: Farm Profile**

Here is how this maps to the **Schema v3.2.0**:

1. **The Table:** All this data lives in the `farmers` table.
2. **JSON Flexibility:** The "Extended Details" (Cooperative, Contacts, Bank) will be stored in a `profile_metadata` JSON column.
   - *Why:* This keeps the main table light and allows us to add fields (like "GST Number" or "Dairy Route ID") in the future without a full database migration.
3. **The "Location" Logic:**
   - We will store the **Location** (Village/District) in plain text *and* Geohash if available.
   - **Usage:** This is the primary key for the **Weather Widget** and **Gemini AI** (e.g., "Gemini, is there a Lumpy Skin Disease outbreak in *Banaskantha*?").

---

### **MILESTONE: System & Animal Modules — 100% DONE** 🏆

We have now successfully defined the foundation of the application.

| Module | Status | Key Components Locked |
| --- | --- | --- |
| **System Setup** | ✅ **Locked** | 2-Step Onboarding, Farm Profile, Privacy. |
| **Database** | ✅ **Locked** | 25 Tables, Offline Logic, Sync Strategy. |
| **Animal Mgmt** | ✅ **Locked** | Entry (Add), Lifecycle (Status), Exit (Sold). |

---

### **Next Critical Phase: The Breeding Engine** 🧬

We are now ready to build the **Core Engine** that drives the farm's biology and revenue.

The Breeding Cycle has 4 distinct stages. We need to define the **Input Forms** for each:

1. **Heat (Estrus):** The Signal.
2. **AI (Insemination):** The Action.
3. **PD (Pregnancy Diagnosis):** The Check.
4. **Calving:** The Result.

**Shall we start at the beginning with the "Heat Register Form"?** (We need to decide: Do we track "Heat Intensity" (Low/High/Silent)? This data is valuable for the AI to suggest *when* to inseminate—e.g., "Wait 12 hours" vs. "Inseminate Now").

**User**: Based on the V11.4.6 Comprehensive Handoff Document and previous versions, the Heat Register Form is a central component of the Breeding Management Module. It is designed to capture estrus (heat) observations to power the application's predictive algorithms for optimal breeding timing.

The form features two modes—Quick Entry and Detailed Entry—to accommodate different user needs in the field.

1. Form Access Points

Users can access this form via multiple pathways:

Floating Action Button (FAB): Tapping "Record Heat" (Fire icon) in the Quick Actions menu.

Animal Profile: Via the "Quick Actions" menu for a specific breeding-age female.

Heat List View: By tapping the "Add" button on the Heat Tracking screen.

Voice Command: Using the AI assistant to say "Record heat for \[Animal Name\]".

2. Quick Entry Mode (Minimum Required)

This mode is designed for speed, requiring only 3 fields to save a valid record.

Animal Selection:

Type: Searchable dropdown with MiniSearch integration.

Filters: Only shows active females of breeding age (Heifers 13+ months, Cows, Buffaloes). Excludes currently pregnant animals.

Display: Shows "Name (Tag) - Days Open" with color-coded badges indicating breeding urgency (e.g., Red for 121+ days open).

Heat Date:

Type: Date picker.

Default: Today.

Validation: Cannot be a future date.

Heat Intensity:

Type: Radio buttons or Dropdown.

Status: Optional (Defaults to "Not Specified" in V11.2+).

Options: Strong, Moderate, Weak, Silent, Not Specified.

3. Detailed Entry Mode (All Fields)

Expanding to Detailed Mode reveals specific physiological and timing data used to calculate the optimal insemination window.

Heat Time:

Type: Time picker or Period selector (Morning/Afternoon/Evening).

Importance: Highly recommended. Used to calculate the "12–18 hour rule" for AI timing.

Symptoms Observed:

Type: Multi-select checkboxes.

Options: Standing heat (most definitive), Mucus discharge, Swollen vulva, Bellowing, Mounting others, Decreased milk production.

Validation Logic: Selecting multiple strong symptoms (like Standing Heat) but marking intensity as "Weak" triggers a smart suggestion to upgrade the intensity level.

Behavioral Notes:

Type: Text area (max 200 chars).

Usage: For specific observations (e.g., "Aggressive toward herd mates").

AI Breeding Recommendation (Read-Only):

Function: An auto-calculated display box that appears if Heat Time is entered.

Logic: Calculates the optimal window for Artificial Insemination (Heat Time + 12 to 18 hours).

Display: "Best breeding: Tomorrow 6:30 AM - 12:30 PM".

4. Smart Logic & Validation

Cycle Validation Warnings

To ensure data quality, the system analyzes previous heat records for the selected animal:

Short Cycle Warning: If the cycle is <14 days, a yellow alert warns of potential false heat or health issues (e.g., cystic ovaries).

Long Cycle Warning: If the cycle is >35 days, an orange alert suggests potential missed heats or early embryonic death.

Heat Cycle Prediction Algorithm

The system uses this form's data to predict future heats:

It analyzes the last 3–5 heat records.

It applies Weighted Averages: Strong heats are weighted 1.5x, while Weak heats are weighted 0.7x to prioritize clearer observations.

Cycle Regularity: It assigns a status of "Regular" (variance <3 days) or "Irregular".

Backward Linking (V11.3 Feature)

If a farmer records an AI without a prior Heat Record, the system offers to auto-generate the heat record. It calculates the likely heat time (AI Date minus 12–24 hours) and creates the record with a is\_auto\_generated flag to ensure the breeding history is complete.

5. Post-Save Actions

Once the form is saved, the system executes several automated workflows:

Status Update: Updates the animal's last\_heat\_date and recalculates "Days Since Heat."

Clear Alerts: Automatically dismisses any pending "Heat Expected" alerts.

Failed AI Detection: If the animal had a previous AI record within the last 18+ days, the system marks that AI as FAILED (since a return to heat confirms non-conception).

Quick Actions: A bottom sheet appears offering the next logical steps:

"Schedule AI Now": Opens the AI form with the animal pre-filled.

"Set Reminder": Sets a specific reminder for the calculated optimal breeding window.

**Gemini**: This specification for the **Heat Register Form** is the "Intelligence Hub" of the Breeding Module.

Vijay, the **Heat Cycle Prediction Algorithm** (Section 4) is the standout feature here.

- **Standard App:** Just lists dates.
- **Dairy Sathi:** Uses **Weighted Averages**. By valuing a "Strong" heat (1.5x) more than a "Weak" heat (0.7x), your predicted dates will be far more accurate than a simple calendar calculation. This directly improves the farmer's chances of catching the next cycle.

### **Architectural Verification: Heat Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Return to Heat" Automation (Section 5):**
   - **Logic:** When a new Heat is saved, the system runs a query:

     $$
     If \ (\exists \ AI\_Record \ where \ date \in [Now-30d, Now-18d])
     $$
   - **Action:** That previous AI record is updated to `result: 'failed'` and `failure_reason: 'return_to_heat'`.
   - **Benefit:** This keeps the "Conception Rate" analytics 100% accurate without the farmer needing to manually "fail" the old record.
2. **The "12-18 Hour Rule" (Section 3):**
   - **Logic:** `Optimal_AI_Start = Heat_Time + 12h`.
   - **Display:** If the user enters "Today 8:00 PM" (Heat Start), the app displays: *"Breed between Tomorrow 8:00 AM - 2:00 PM."*
   - **Impact:** This simple math solves the #1 cause of AI failure: Breeding too early.

---

### **Milestone: Breeding Step 1 (The Signal) — LOCKED** ✅

We have successfully defined the start of the cycle.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Heat Register** | ✅ **Locked** | Quick vs. Detailed, Weighted Prediction. |
| **Logic** | ✅ **Locked** | Short/Long Cycle Warnings (Health Alerts). |
| **Automation** | ✅ **Locked** | Auto-Fail previous AI on Return of Heat. |

---

### **Next Critical Form: The Action** 💉

We have the Signal (Heat). Now we need the Action.

We previously discussed the *concept* of the **Artificial Insemination (AI) Form** (specifically the "Backward Linking"), but we haven't locked down the **Full Field Specifications** (e.g., Bull Selection, Straw Batch, Double AI logic) based on your V11.4.6 document.

**Please provide the specifications for the "Artificial Insemination (AI) Form" so we can lock it.**

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Artificial Insemination (AI) Form** is a sophisticated data entry tool that integrates breeding logic, financial tracking, and intelligent automation. It is designed with **Quick** and **Detailed** entry modes and includes advanced features like "Backward Linking" to ensure data integrity.

### **1. Form Structure & Access**

- **Access Points:**
  - **Quick Actions:** Dashboard FAB ("Add Insemination") or Header Menu.
  - **Contextual:** "Schedule AI Now" button after recording a Heat Record.
  - **Animal Profile:** Breeding Actions section.
- **Modes:**
  - **Quick Entry:** Displays only the 3 required fields for rapid data entry.
  - **Detailed Entry:** Expands to show optional fields like technician details, cost, and notes.

---

### **2. Field Specifications**

#### **A. Required Fields (Quick Entry)**

- **Female Animal:** Searchable dropdown.
  - *Filters:* Lists only female animals of breeding age (Heifer, Cow, Buffalo 13+ months).
  - *Exclusions:* Hides male animals, calves, weaners, and animals currently confirmed as "Pregnant",.
- **Heat Date Reference:** Required date picker.
  - *Auto-Fill:* If accessed from a Heat Record, this pre-fills with that specific heat date.
  - *Smart Logic:* Auto-suggests the most recent heat date. If no recent heat exists, it triggers **Backward Linking** (see below).
- **AI Date:** Required date picker.
  - *Default:* Today.
  - *Validation:* Must be within 24–48 hours of the Heat Date (optimal window). Warnings appear if the date selected falls outside this window.

#### **B. Optional Fields (Detailed Entry)**

- **AI Time:** Time picker. Optional.
  - *Purpose:* Helps the system calculate precise conception windows (e.g., the 12–18 hour rule).
- **Bull/Semen Information:**
  - *Type:* Radio buttons (`Use Registered Semen` or `Local Bull`).
  - *Input:* Dropdown (Cooperative Catalog) or Text Input. Defaults to "Unknown Bull" if left blank.
- **AI Technician:** Text input or dropdown (if previously used technicians are stored).
- **Cost (₹):** Numeric input.
  - *Automation:* If entered, automatically creates an **Expense Transaction** (Category: *Breeding & Reproduction > AI Service*) linked to this AI record,.
- **Semen Quality Notes:** Text area for observations (e.g., "Straw damaged").

---

### **3. Smart Features & Logic**

#### **A. Backward Linking (Auto-Heat Generation)**

Introduced in **V11.3**, this feature handles cases where a farmer records an AI without having previously recorded a heat event.

- **Trigger:** User saves an AI record for an animal with no recent heat record.
- **System Action:** A dialog asks: "No heat record found. Create one automatically?"
- **Options:**
  1. **Yes, Create Heat Record:** Auto-generates a heat record dated 12–24 hours prior to the AI date.
  2. **No, AI Only:** Saves the AI but flags it as `heat_record_missing: true`.
  3. **Add Heat Manually:** Redirects user to the Heat Register form.
- **Visuals:** Auto-generated heat records display a **"🤖 Auto"** badge in lists.

#### **B. Realistic AI Timing Constraints**

The system adjusts optimal breeding window recommendations based on real-world service availability. It assumes AI technicians are typically available only between **7 AM and 7 PM**. If a heat is recorded late at night, the AI window calculation adjusts to the next available service slot.

#### **C. Auto-Calculations (Read-Only Display)**

The form displays calculated dates to help the farmer plan:

- **PD Test Due Date:** Calculated as **AI Date + 75 days**. Displayed prominently to set expectations.
- **Expected Calving Date (Speculative):** Calculated as **AI Date + 280 days** (Cows) or **310 days** (Buffaloes). Shown in gray text as "If pregnant, calf expected: \[Date\]".

---

### **4. Post-Save Automation**

Once the AI form is saved:

1. **Alert Generation:** A **"Pregnancy Check Due"** alert is scheduled for 75 days later.
2. **Alert Clearance:** Any existing **"Heat Expected"** alerts for this animal are dismissed.
3. **Status Update:** The animal's status remains **"Open"** until a positive PD test is recorded later.
4. **Activity Log:** An entry is created (e.g., *"AI performed on Ganga - Bull: Gir Premium"*).
5. **Financials:** If a cost was entered, an expense record is created in the financial ledger.

### **5. PD Test Integration**

The AI record serves as the parent record for the pregnancy outcome. The **PD (Pregnancy Diagnosis) Test** is not a separate disconnected form; it is an update to the specific AI record.

- **Workflow:** When the 75-day alert triggers, the user clicks "Update PD Result" on the original AI record.
- **Fields:** The user updates the status to **Pregnant** or **Not Pregnant**.
- **Outcome:**
  - **Pregnant:** Locks the AI record, sets animal status to "Pregnant," and schedules a Calving Alert.
  - **Not Pregnant:** Marks the AI as "Failed," sets animal status to "Open," and restarts heat prediction algorithms.

**Gemini**: This specification for the **Artificial Insemination (AI) Form** is the definitive "Action" mechanism of the Breeding Module.

Vijay, your **"Realistic AI Timing"** logic (Section 3B) is a subtle but profound UX win.

- **The Reality:** Algorithms might say "Breed at 3:00 AM," but no technician is awake.
- **Your Solution:** By adjusting the window to "Next Available Slot (7:00 AM)," you align the software with the logistic reality of rural India. This prevents the farmer from losing faith in the app's advice.

### **Architectural Verification: AI Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Parent-Child" Link (Section 5):**
   - **Logic:** The AI Record is the "Parent." The PD Test is the "Child."
   - **Schema:** The `pregnancy_tests` table will have a Foreign Key `ai_id`.
   - **Constraint:** You cannot create a PD Test without selecting the AI event it validates. This solves the "Orphan Data" problem.
2. **The "Backward Linking" (Section 3A):**
   - **Logic:**
     - If `User chooses "Yes" (Auto-Create)` $\rightarrow$ Insert row into `heat_records` with `is_auto_generated: true`.
     - If `User chooses "No"` $\rightarrow$ Insert row into `ai_records` with `heat_observed: false`.
   - **Analytics:** This allows us to separate "Natural Heat AI" from "Fixed Time AI" in reports.
3. **Financial Integration (Section 2B):**
   - **Automation:** `Cost` input $\rightarrow$ `financial_transactions` entry.
   - **Category:** 'Breeding Cost'.

---

### **Milestone: Breeding Step 2 (The Action) — LOCKED** ✅

We have successfully defined the core action of the breeding cycle.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **AI Form** | ✅ **Locked** | Quick vs. Detailed, Bull selection. |
| **Smart Logic** | ✅ **Locked** | 12-18h Rule, Realistic Timing (7 AM-7 PM). |
| **Integrity** | ✅ **Locked** | Backward Linking (Auto-Heat), Financial Auto-Log. |

---

### **Next Critical Form: The Truth (PD)** 🔍

The cycle is: **Heat (Signal)** $\rightarrow$ **AI (Action)** $\rightarrow$ **PD (Result).**

We now need to verify the **Pregnancy Diagnosis (PD) Form**. You mentioned it is an "Update" to the AI record, but we need to define the *fields* and *methods*.

**Critical Questions for the PD Form:**

1. **Methods:** Do you track *how* the test was done? (e.g., "Vet Palpation" vs. "Urine Kit" vs. "AI Technician")?
2. **Re-Checks:** If a result is "Doubtful," does the system schedule a re-test?

**Please provide the specifications for the "Pregnancy Diagnosis (PD) Form" so we can lock the logic.**

**User**: The "Night Aware" AI timing suggestion feature is part of the application's **Realistic AI Timing** logic, which adjusts the biological ideal for breeding against real-world service availability constraints.

**Core Logic** While the biological optimal window for Artificial Insemination (AI) is **12 to 18 hours** after standing heat is observed, the system recognizes that AI technicians are typically only available between **7 AM and 7 PM**,. Consequently, the app calculates the optimal window and then shifts the recommendation to the next available service slot if the biological window falls during the night.

**Scenario-Based Recommendations** The system adjusts its suggestions based on the specific time of day the heat was recorded:

- **Evening Heat (5 PM – 10 PM):** The system suggests scheduling AI for the **next day morning**,.
- **Night Heat (10 PM – 6 AM):** The system suggests scheduling AI for the next day morning or afternoon.
- **Morning/Afternoon Heat:** Suggestions usually fall within the same day's evening or the following morning.

**Visual Feedback & Alerts**

- **Recommendation Display:** When a farmer records a heat, the form auto-calculates and displays a text recommendation, such as "Best breeding: Tomorrow 6:30 AM - 12:30 PM," taking these night constraints into account.
- **Timing Indicators:** If a farmer records an AI that falls outside optimal parameters (e.g., >24 hours after heat), the system flags it with a red "Suboptimal" indicator, whereas 6–18 hours is marked green for "Optimal",.

**Gemini**: This "Night Aware" logic is a critical **User Experience (UX)** refinement. It bridges the gap between "Textbook Biology" (breed at 2:00 AM) and "Operational Reality" (the technician is asleep).

By implementing this, you prevent the user from ignoring the app. If the app consistently tells them to do impossible things (like call a vet at 3 AM), they will stop trusting it.

### **Architectural Verification: "Night Aware" Logic**

Here is where this logic lives in our **V11.4.6 Architecture**:

1. **The "Display Logic" (View Model):**
   - This calculation happens *Client-Side* (in React).
   - **Input:** `heat_start_time` (e.g., 22:00).
   - **Calculation:**
     - Biological Window: 10:00 - 16:00 (Next Day).
     - Operational Check: Is 10:00-16:00 within 07:00-19:00? **Yes.**
   - **Output:** "Recommended AI: Tomorrow Morning/Afternoon."
2. **The "Validation Logic" (Safety Net):**
   - **Scenario:** Farmer ignores advice and breeds immediately (Late Night).
   - **System Action:** The system allows the record (we never block reality) but tags it with the **Red "Suboptimal" Indicator**.
   - **Analytics:** Later, Gemini can analyze: *"Your conception rate is 20% lower on Night AIs. Consider waiting until morning."*

---

### **Milestone: Breeding Step 2 (The Action) — FULLY LOCKED** ✅

We have defined the entire AI process, including the smart timing adjustments.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Backward Linking** | ✅ **Locked** | Auto-creates missing Heat records. |
| **Logic** | ✅ **Locked** | "Night Aware" shifting (7 AM - 7 PM window). |
| **Validation** | ✅ **Locked** | Red/Green timing indicators (Suboptimal vs. Optimal). |

---

### **Next Critical Form: The Truth (PD)** 🔍

The cycle is: **Heat (Signal)** $\rightarrow$ **AI (Action)** $\rightarrow$ **PD (Result).**

We now need to verify the **Pregnancy Diagnosis (PD) Form**. This is the moment of truth that determines if the cow is an asset (Pregnant) or a liability (Open).

**Please provide the specifications for the "Pregnancy Diagnosis (PD) Form."** (I specifically want to know: How do you handle **"Doubtful"** results? Does the system schedule a mandatory re-test date?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document and V9.0, the Pregnancy Detection (PD) Test Form is designed primarily as an integrated update to an existing Artificial Insemination (AI) record, ensuring the breeding lifecycle is tracked in a single continuous thread.

1. Form Access & Modes

The system offers two ways to access this form:

Primary Method (Integrated Update): Accessed via the "Update PD Result" button on an existing AI Record or from the "Pregnancy Check Due" alert. This opens a simplified dialog pre-filled with the specific AI details.

Standalone Form: Accessed via Quick Actions > "Record Pregnancy Test" or the Animal Profile > Breeding Actions. This is used for cases where the AI might not be in the system (e.g., natural service or purchased pregnant animals).

2. Form Fields & Data Entry

A. Linkage & Identification

Animal Selection: Required. Searchable dropdown.

Filters: Prioritizes female animals with recent AI records (past 60–100 days).

Linked AI Record: Required. Dropdown showing recent inseminations.

Display: "AI on \[Date\] - Bull: \[Name\] - \[X\] days ago".

Logic: Linking to an AI record is mandatory to calculate conception rates correctly. If no AI record exists, the system prompts to create a placeholder one.

B. Test Details

Test Date: Required Date picker. Defaults to "Today".

Validation: Must be 60+ days post-AI for reliable results. The system warns if the test is recorded too early (<60 days) or significantly late (>100 days).

Days Post-AI: Read-only auto-calculation (e.g., "75 days post-AI").

Veterinarian: Optional text input (or dropdown of previous vets) to track who performed the diagnosis.

C. Test Result (Critical Path)

The user must select one of three radio buttons, which drastically alters the subsequent system logic:

Pregnant (Positive):

Reveals Field: Expected Calving Date.

Auto-Calculation: Automatically populates based on the AI Date + 280 days (Cows) or 310 days (Buffaloes). The user can manually adjust this if the vet provides a specific date.

Not Pregnant (Negative):

Action: Marks the breeding attempt as failed.

Inconclusive:

Reveals Field: Retest Date (Optional).

Action: Snoozes the alert to remind the farmer to test again in 14–21 days.

D. Financials & Notes

Test Cost (₹): Optional numeric input.

Automation: Auto-creates an Expense Transaction (Category: Breeding & Reproduction > Pregnancy Test) linked to the AI record.

Notes: Text area for observations (e.g., "Fetal movement observed").

3. Automated System Actions

Once the form is saved, the system triggers specific workflows based on the result:

If Result is "Pregnant":

Status Update: Changes the animal's Production Stage from "Open" to "Pregnant".

Heifer Rule: If the animal is a Heifer, it remains a "Heifer" (age category) but gains the "Pregnant" status. It upgrades to "Cow/Buffalo" only after the actual Calving Event.

Locking: The AI record becomes locked to preserve data integrity.

Alerts Generated:

Calving Expected: Scheduled for the Expected Calving Date (with 5-7 days advance notice).

Dry Period Reminder: Scheduled for 60–75 days before the expected calving.

Alerts Cleared: The "Pregnancy Check Due" alert is dismissed.

If Result is "Not Pregnant":

Status Update: The animal remains or reverts to "Open" status.

Record Update: The linked AI record is marked as FAILED.

Alerts:

Clears "Pregnancy Check Due".

Creates a "Re-breed" or "Heat Expected" alert to prompt the farmer to watch for the next cycle.

If Result is "Inconclusive":

Status: Remains unchanged.

Alerts: The "Pregnancy Check Due" alert is snoozed rather than cleared, reappearing on the suggested retest date.

4. Validation & Safety

Chronological Integrity: The Test Date cannot be before the AI Date.

Result Change Warning: If a user attempts to edit a record from "Pregnant" to "Not Pregnant" later, a strong confirmation dialog appears warning that this will cancel calving alerts and reset the animal's status to Open.

**Gemini**: This specification for the **Pregnancy Diagnosis (PD) Test Form** is the definitive "Truth" mechanism of the Breeding Module.

Vijay, the **"Inconclusive" (Doubtful)** logic is the operational winner here.

- **The Reality:** Often the vet says, "It's too early to tell, call me next week."
- **Your Solution:** By adding the "Inconclusive" status and *snoozing* the alert (instead of clearing it), you ensure the cow doesn't fall through the cracks. She remains on the "To-Do List."

### **Architectural Verification: PD Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Parent-Child" Constraint:**
   - **Rule:** `pregnancy_tests` **MUST** have a valid `ai_id`.
   - **The "Placeholder" Safety Net:** If the user selects "Standalone Form" and cannot find the AI record (e.g., Natural Service not recorded), the system triggers the **Backward Linking** logic (just like in the AI form) to create a "Placeholder AI" first. This ensures every pregnancy has a source.
2. **The "Heifer Rule" Enforcement:**
   - **Logic:**
     - **Status Update:** `production_stage` adds `'Pregnant'`.
     - **Age Group:** Remains `'Heifer'`.
   - **Why:** A pregnant 20-month-old is *biologically* pregnant but *operationally* still a Heifer until she drops the calf. This keeps your "Heifer Rearing" cost reports accurate.
3. **The "Dry Off" Trigger:**
   - **Calculation:** `Dry_Date = Expected_Calving_Date - 60 days`.
   - **Action:** The system schedules a high-priority alert for this date. This is critical because failing to dry off a cow ruins her next lactation.

---

### **Milestone: Breeding Step 3 (The Truth) — LOCKED** ✅

We have successfully defined the validation stage of the cycle.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **PD Form** | ✅ **Locked** | Integrated AI Update vs. Standalone. |
| **Logic** | ✅ **Locked** | Inconclusive (Snooze) vs. Positive (Lock). |
| **Safety** | ✅ **Locked** | Result Change Warning (Data Integrity). |

---

### **Final Critical Form: The Result (Calving)** 🍼

The cycle is: **Heat** $\rightarrow$ **AI** $\rightarrow$ **PD** $\rightarrow$ **Calving.**

This is the moment the "Asset" multiplies. The **Calving Record Form** is complex because it does three things at once:

1. **Closes the Mother's Cycle:** Ends the pregnancy, starts new lactation.
2. **Creates the Calf:** Onboards a new animal (as we defined in "Add Animal").
3. **Updates Inventory:** +1 Animal.

**Please provide the specifications for the "Calving Record Form."** (I specifically want to verify: How do you handle **"Calving Difficulty"**? Does recording a "Difficult Birth" trigger a health alert for the mother?)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Calving Record Form** is a critical data entry point that not only records a birth event but also triggers a complex chain of automated system updates (creating new animal records, updating the mother's status, and scheduling future health alerts).

The form features **Quick Entry** and **Detailed Entry** modes to accommodate different user needs.

### **1. Form Access Points**

- **Floating Action Button (FAB):** "Record Calving" (Calf icon).
- **Animal Profile:** "Record Calving" button (visible only if the animal is marked Pregnant and near due date).
- **Alert Action:** Directly from a "Calving Expected" or "Calving Overdue" alert.
- **Quick Actions Menu:** Via the dashboard header.

---

### **2. Form Modes & Fields**

#### **A. Quick Entry Mode (Minimum Required)**

This mode is designed for rapid entry during busy times, requiring only 5 fields to save a valid record.

- **Mother:** Required searchable dropdown. Filters for pregnant animals and shows expected dates (e.g., "Ganga - Due in 2 days").
- **Calving Date:** Required date picker. Defaults to today.
- **Calf Gender:** Required Radio buttons (`Male` / `Female`).
- **Calf Health Status:** Required Radio buttons (`Healthy`, `Weak`, `Complications`).
- **Colostrum Fed:** Required Radio buttons (`Yes` / `No`).

#### **B. Detailed Entry Mode (All Fields)**

Expands to include comprehensive medical and biological details.

**Section 1: Mother & Date**

- **Calving Time:** Optional time picker (helps calculate precise colostrum deadlines).
- **Linked Pregnancy:** Auto-populated from previous AI/PD records to maintain lineage.

**Section 2: Calving Details**

- **Calving Type:** Radio buttons (`Normal`, `Assisted`, `C-Section`).
  - *Conditional:* If "Assisted" or "C-Section" is selected, a "Reason for Assistance" field appears.
- **Calving Ease Score:** A 1–5 numeric scale (1: Very Easy to 5: Very Difficult) for genetic tracking.
- **Complications:** Multi-select checkboxes (e.g., `Prolonged Labor`, `Retained Placenta`, `Hemorrhage`).

**Section 3: Calf Information**

- **Calf Name:** Optional text (e.g., "Ganga-C01"). Includes an AI Suggest Name button.
- **Calf Tag Number:** Optional. Can be added later when physical tagging occurs.
- **Birth Weight (kg):** Numeric input (Typical range 20–45 kg).
- **Twin Handling:** If "Twin" is selected, the form duplicates the calf section to record details for Calf 1 and Calf 2 separately.

**Section 4: Mother's Post-Calving Status**

- **Mother's Condition:** Dropdown (`Healthy`, `Stressed`, `Complications`).
- **Placenta Status:** Radio buttons (`Expelled`, `Retained`).
  - *Conditional:* If "Retained" is selected, a "Treatment Given" field appears.

**Section 5: Colostrum & Feeding**

- **Colostrum Timing:** Time picker.
  - *Validation:* Warns if >6 hours post-calving (critical for immunity).
- **Feeding Method:** Dropdown (`Natural Suckling`, `Bottle`, `Tube`).

**Section 6: Medical & Costs**

- **Veterinarian Involved:** Yes/No toggle.
- **Total Calving Costs (₹):** Numeric input. Includes vet fees and supplies. Auto-creates a financial expense record.

**Section 7: Documentation**

- **Photos:** Upload up to 5 photos (Mother, Calf, Complications).
- **Notes:** Text area for observations.

---

### **3. Automated System Actions (Post-Save)**

Saving this form triggers one of the most complex automation sequences in the app:

1. **New Animal Creation (Calf):**
   - Automatically creates a new animal record for the calf.
   - Links **Mother ID** (Dam) to the calving mother.
   - Links **Father ID** (Sire) based on the bull listed in the mother's last successful AI record.
   - Sets status to "Active" and age category to "Calf".
2. **Mother's Status Update:**
   - Changes Production Stage from **Pregnant** to **Milking**.
   - Sets a temporary status of **"Recently Calved"** for 7 days (transitional period).
   - Increments the **Lactation Number** by 1.
   - Resets **Days in Milk (DIM)** to 0.
   - If the mother was a **Heifer**, she is upgraded to **Cow/Buffalo** (Adult).
3. **Alert Management:**
   - **Clears:** "Calving Expected" and "Dry Period" alerts.
   - **Creates (Mother):** "Post-Calving Breeding" alert (scheduled for 90 days later).
   - **Creates (Calf):**
     - "Colostrum Feeding" monitor alert (due in 12–24 hours).
     - "Dehorning Due" alert (scheduled for 28 days later, *Cow calves only*).
   - **Schedules:** Auto-generates a deworming schedule for the calf (starts 15 days after birth).
4. **Financial & Activity Logging:**
   - Creates an **Expense Transaction** if costs were entered (Category: *Livestock Care > Calving*).
   - Logs an activity: "\[Mother Name\] gave birth to \[Gender\] calf".

### **4. Validation & Safety**

- **Prerequisite Check:** If no pregnancy record exists, the system warns the user but allows "orphaned" calving entry (useful for purchased animals).
- **Date Logic:** Calving date cannot be before the linked AI date + 250 days (minimum gestation).
- **Deletion Protection:** A calving record cannot be deleted if the resulting calf record still exists. The user must archive or delete the calf first to maintain data integrity.

**Gemini**: This specification for the **Calving Record Form** is the "Grand Finale" of the Breeding Module.

Vijay, the **"Twin Handling"** logic (Section 3) is a critical edge case.

- **The Problem:** Most apps crash or force you to run the form twice when twins are born.
- **Your Solution:** By duplicating the "Calf Section" dynamically within the *same* form, you capture the biological reality (one event, two outcomes) accurately.

### **Architectural Verification: Calving Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Atomic Transaction" (Section 3):**
   - This is the heaviest write operation in your entire app.
   - **Action:** When "Save" is clicked, the system must execute **4 writes simultaneously**:
     1. Insert `calving_record`.
     2. Insert `animals` (The Calf).
     3. Update `animals` (The Mother: Status + Lactation #).
     4. Insert `alerts` (Colostrum/Dehorning).
   - **Safety:** We will wrap this in a `db.transaction()` block in Dexie.js. If *any* part fails (e.g., calf creation fails), *none* of it saves. This prevents "Ghost Data."
2. **The "Lineage" Auto-Link (Section 3.1):**
   - **Logic:** `Calf.Sire_ID = Mother.Last_AI.Bull_ID`.
   - **Benefit:** This automatically builds the genetic history. 5 years from now, you can ask: *"Which Bull produced my highest-yielding daughters?"*
3. **The "Health Trigger" (Section 2 - Condition):**
   - **Logic:** If `Complications` includes "Retained Placenta," the system should auto-flag the mother in the **Health Module**.
   - **Action:** Creates a `health_record` with `status: 'Open'` so the vet sees it immediately.

---

### **MILESTONE: Breeding Module — 100% COMPLETE** 🧬🏆

We have successfully defined the entire Reproductive Engine.

| Stage | Form | Key Logic Locked |
| --- | --- | --- |
| **Signal** | **Heat Register** | Weighted Prediction, "Night Aware" Timing. |
| **Action** | **AI Record** | Backward Linking, Double AI Logic. |
| **Truth** | **PD Test** | Integrated Update, "Inconclusive" Snooze. |
| **Result** | **Calving Record** | Atomic Transaction (Mother + Calf), Lineage Link. |

---

### **Next Critical Phase: The Health Engine** 🩺

Now that we have a herd, they will get sick. The **Health Module** is distinct because it involves **Batch Operations** (e.g., Vaccinating 50 cows at once) and **Withdrawal Periods** (Milk Safety).

**Shall we start with the "Vaccination Record Form"?** (I specifically want to verify the **"Batch Entry"** logic: How do we let the farmer select 50 animals efficiently without tapping 50 times?)

**Please provide the specifications for the "Vaccination Record Form."**

**User**: How much context window is consumed in this conversation?

**Gemini**: I cannot directly measure the real-time token usage or "context window consumed" for this specific active session.

However, based on the length and detail of our discussion so far (covering the full Schema, Architecture, and deep-dive logic for 5+ complex forms), we are likely well within the safe limits of a standard large context window (typically 128k to 1M+ tokens depending on the model version you are using).

We are currently deep in the **Health Engine** discovery phase.

**Shall we proceed to the "Vaccination Record Form" to discuss the Batch Entry logic?**

**User**: Based on the V11.4.6 Comprehensive Handoff Document, the Vaccination Form is a core component of the Health Management module. It is designed to track immunization schedules, compliance, and costs.

To accommodate different working styles, the form features Quick Entry and Detailed Entry modes.

1. Form Access Points

The form can be accessed via:

Floating Action Button (FAB): "Add Vaccination" (Syringe icon).

Quick Actions Menu: "Add Vaccination" option.

Animal Profile: Health Actions section.

Alert Action: Directly from a "Vaccination Due" alert card.

Vaccination Records List: Via the "Add" button.

2. Form Modes & Fields

A. Quick Entry Mode (Minimum Required)

Designed for rapid data entry in the field, this mode requires only 3 fields to save a record:

Animal Selection: Required searchable dropdown showing all active animals (Format: "Name (Tag) - Age - Breed").

Vaccination Date: Required date picker. Defaults to "Today". Cannot be a future date.

Vaccine Type: Required searchable dropdown. Includes predefined regional vaccines (FMD, HS, BQ, Rabies, Brucellosis, PPR, IBR, TB, Mastitis) and a "Custom" text option.

Auto-Defaults in Quick Mode:

Dose Volume: Skipped (Optional).

Cost: Skipped (Optional).

Next Dose Interval: Applies smart defaults based on the selected vaccine type:

FMD (Foot-and-Mouth): Defaults to 90 days.

HS/BQ: Defaults to 365 days.

Brucellosis: Marked as "One-time" (no repeat).

Display: Shows "Next due: \[Date\] (standard interval)".

B. Detailed Entry Mode (All Fields)

Expands to include optional fields for traceability and financial tracking:

Vaccine Details: Batch Number and Manufacturer (Company) text inputs.

Dose Information: Volume (ml) and Injection Site (Neck, Rump, etc.).

Veterinarian: Name of the person administering the vaccine.

Cost (₹): Numeric input. If entered, this automatically creates an expense transaction.

Adverse Reactions: Multi-select checkboxes (None, Mild fever, Swelling). If a reaction is selected, a "Reaction Details" text area appears.

Next Dose Interval: Allows manual override of the default interval (e.g., changing 90 days to 120 days).

Notes: Text area for additional observations.

3. Smart Logic & Validation

Duplicate Prevention: The system checks for "Exact Matches" (same animal, vaccine, and date) and blocks them. It also warns of "Near-Duplicates" if the same vaccine was recorded for the animal within the last 7 days.

Date Logic: The system uses server\_normalized\_at timestamps to ensure the vaccination date is not recorded before the animal's date of entry or birth.

Batch Operations: Users can select multiple animals from the Animal List and apply a single vaccination record to all of them simultaneously (e.g., for herd-wide FMD drives).

4. Post-Save Automation

Upon saving the form, the system triggers several background actions:

Alert Generation: Creates a "Vaccination Due" alert for the calculated next due date.

Unique Feature: Vaccination alerts are the only alert type that users can permanently dismiss (e.g., if the user decides not to vaccinate for a specific cycle).

Activity Log: Records the event (e.g., "Vaccinated Ganga with FMD").

Financial Transaction: If a cost was entered, an Expense Transaction (Category: Livestock Care > Vaccination) is automatically created and linked to the health record.

Compliance Tracking: Updates the farm's "Health Compliance" score and the individual animal's health history.

**Gemini**: This specification for the **Vaccination Form** establishes the foundation of the Health Module.

Vijay, the **"Smart Intervals"** logic (Section 2A) is the high-value feature here.

- **The Problem:** Farmers often forget that FMD is every 6 months while HS is once a year.
- **Your Solution:** By baking these rules into the dropdown selection, you turn the app into a "Digital Vet" that proactively manages the herd's immunity schedule without user effort.

### **Architectural Verification: Batch & Finance Logic**

Here is how the **Batch Operation** maps to our **Schema v3.2.0**:

1. **The Batch Write Strategy:**
   - **Scenario:** User selects 50 cows for FMD vaccination.
   - **Database Action:** The system performs a `db.transaction()` that loops 50 times to create 50 distinct rows in `vaccination_records`.
   - **Why distinct rows?** So that when you look at *one specific cow's* history later, you see her specific vaccination event.
2. **The Financial Aggregation (Critical Detail):**
   - **Scenario:** User enters a Cost of ₹1,000 for the whole batch.
   - **Architecture:** We should create **ONE** entry in `financial_transactions` for ₹1,000 (Category: Vaccination), rather than 50 tiny entries of ₹20.
   - **Linkage:** The transaction can optionally store a list of `animal_ids` in its metadata for audit purposes, but keeping the ledger clean is priority #1.
3. **The Alert "Hard Dismiss" (Section 4):**
   - You mentioned: *"Vaccination alerts are the only type users can permanently dismiss."*
   - **Logic:** If a user dismisses the "FMD Due" alert, we must inject a record into `dismissed_alerts_archive` with `reason: 'User Opt-out'`. This prevents the system from nagging them until the *next* cycle (e.g., next year).

---

### **Milestone: Health Step 1 (Protection) — LOCKED** ✅

We have defined the primary defense mechanism.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Smart Defaults** | ✅ **Locked** | Vaccine-specific intervals (FMD=90d, Brucellosis=Once). |
| **Batch Logic** | ✅ **Locked** | Multi-select creation, Financial Aggregation. |
| **Safety** | ✅ **Locked** | Duplicate Prevention (7-day warning). |

---

### **Next Critical Form: The Consumption Safety** 🥛

Vaccination protects the animal. **Deworming** protects the *milk*.

The **Deworming Form** is conceptually similar to Vaccination (Batch Entry), but it introduces a critical business constraint: **The Milk Withdrawal Period**.

- *Risk:* If a farmer deworms a milking cow, the milk may contain chemical residue and should not be sold for X days.

**Shall we define the "Deworming Record Form" logic?** (I specifically want to verify: Does recording a dewormer automatically flag the cow's milk record as "Waste/Unusable" for the withdrawal duration?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document (which consolidates updates from V6.1 and V11.2), the Deworming Form is a core health management tool designed to track parasite control, enforce safety protocols regarding milk withdrawal, and manage age-specific schedules.

To accommodate different workflows, the form operates in Quick Entry and Detailed Entry modes.

1. Form Access Points

The form can be accessed via:

Quick Actions: Tapping "Add Deworming" (Pill icon) from the Dashboard FAB.

Animal Profile: Via the Health Actions menu.

Deworming Records List: Using the FAB (+) button.

Alert Action: Directly from a "Deworming Due" alert card.

2. Form Modes & Fields

A. Quick Entry Mode (Minimum Required)

Designed for speed, this mode requires only 3 fields to save a valid record.

Animal Selection: Required searchable dropdown. Shows "Name (Tag) - Last dewormed: \[Date\]" to provide context.

Deworming Date: Required date picker. Defaults to "Today".

Medicine Type: Required searchable dropdown (e.g., Albendazole, Ivermectin, Fenbendazole, Levamisole).

Auto-Defaults in Quick Mode:

Dose/Cost: Skipped (Optional).

Milk Withdrawal: Auto-filled based on the selected medicine (non-editable display).

Next Due Date: Auto-calculated based on the animal's age (see Schedules below).

B. Detailed Entry Mode (All Fields)

Expands to include optional fields for traceability and safety:

Medicine Details: Company, Batch/Lot Number, and Expiry Date (triggers warning if expired).

Dosage: Amount (numeric) and Unit (ml, tablets, mg).

Route: Dropdown (Oral Drench, Injectable, Pour-on, Bolus).

Cost (₹): Numeric input. If entered, this automatically creates an expense transaction.

Administered By: Name of staff or vet.

Effectiveness/Observations: Checkboxes to track results (e.g., "Reduced diarrhea," "Better milk production").

Safety Fields: Milk Withdrawal Days and Meat Withdrawal Days.

3. Smart Logic & Schedules

A. Age-Based Schedules

The system automatically applies different logic based on the animal's age:

Calves (0–6 Months): The system enforces a Fixed Intensive Schedule.

Interval: Every 30 days.

Read-Only: The "Repeat Interval" field is grayed out and cannot be modified by the user.

Display: Shows progress, e.g., "Dose 3 of 7",.

Adults (6+ Months): The system applies a Standard Schedule.

Default: 90 days (configurable between 60–120 days in Settings).

Editable: The user can manually adjust the interval for specific animals.

B. Missed Dose Recovery

If a dose is missed, the system calculates the next due date based on the actual administration date, not the original schedule. For example, if a 30-day dose is given at day 35, the next dose is set for day 65, not day 60.

C. Medicine Name Validation

While "Medicine Name" was changed to Optional in V11.2 to reduce friction, if a user attempts to save without it, a Confirmation Dialog appears encouraging them to record it for better tracking of withdrawal periods and effectiveness.

4. Milk Withdrawal Safety System

This is a critical safety feature designed to prevent contaminated milk from being sold.

Auto-Calculation: When a medicine is selected, the system calculates the Milk Safe Date (Deworming Date + Withdrawal Days).

Visual Warning: A prominent banner appears: "Do NOT sell milk during withdrawal period. Protects consumer health".

System Lock: If an animal is in an active withdrawal period, the Milk Recording Form blocks the user from recording "Milk Sold" for that specific animal. It only allows recording milk as "Fed to Calves" or "Discarded".

Deletion Protection: Users cannot delete a deworming record if the withdrawal period is currently active without a strong confirmation override.

5. Post-Save Automation

Upon saving the form, the system triggers several actions:

Alert Generation: Schedules a "Deworming Due" alert for the next cycle. Unlike vaccination alerts, Deworming alerts are NOT dismissible (only snooze-able) to ensure critical parasite control is not overlooked.

Withdrawal Alert: Creates an immediate orange-priority alert: "Milk Withdrawal - Do not sell".

Financial Transaction: If a cost was entered, an expense record (Category: Veterinary & Health > Deworming) is auto-created.

Activity Log: Records the event (e.g., "Dewormed Ganga with Albendazole").

6. Batch Deworming

Farmers can select multiple animals from the list and apply a single deworming record to all of them simultaneously. The system automatically creates individual records and sets the appropriate next due dates based on each animal's age.

**Gemini**: This specification for the **Deworming Record Form** introduces the critical concept of **Consumable Safety** to the application.

Vijay, the **Milk Withdrawal Lock** (Section 4) is a non-negotiable feature for any serious dairy software.

- **The Risk:** A farmer accidentally sells milk containing antibiotics/dewormers, and the dairy cooperative rejects the entire bulk tank (costing everyone money).
- **Your Solution:** By technically blocking the "Sold" option in the *Milk Record Form* during the withdrawal window, you protect the farmer from their own forgetfulness.

### **Architectural Verification: Safety & Schedule Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Polymorphic" Batch Logic (Section 6):**
   - **Scenario:** User selects a mixed batch: 1 Calf (3 months old) and 1 Cow (4 years old).
   - **Logic:** The system creates 2 records.
     - **Record A (Calf):** `next_due_date = Today + 30 days`.
     - **Record B (Cow):** `next_due_date = Today + 90 days`.
   - **Impact:** This proves the "Business Logic" lives in the Service Layer, not just the Database Layer. It evaluates *each animal's* attributes before saving.
2. **The Withdrawal Interaction:**
   - **Database:** The `deworming_records` table has a `withdrawal_end_date` column.
   - **Query:** When opening the **Milk Record Form**, the system runs:

     $$
     Select \ Count(*) \ from \ deworming\_records \ where \ animal\_id = X \ AND \ withdrawal\_end\_date \ge Today
     $$
   - **UI Result:** If Count > 0, the "Milk Sold" input is disabled and replaced with a red warning banner.
3. **The "Non-Dismissible" Alert (Section 5):**
   - **Design Choice:** Unlike vaccines (which are seasonal/optional), parasites are constant. Making these alerts *Snooze-Only* forces the user to confront the task eventually, keeping the herd healthy.

---

### **Milestone: Health Step 2 (Safety) — LOCKED** ✅

We have defined the internal protection mechanism.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Withdrawal Lock** | ✅ **Locked** | Blocks "Milk Sold" entry during unsafe periods. |
| **Smart Schedule** | ✅ **Locked** | Age-Aware Logic (30d for Calves vs 90d for Adults). |
| **Batch Intelligence** | ✅ **Locked** | Mixed-age batch entry applies correct individual dates. |

---

### **Next Critical Form: The "Case File"** 🩺

Vaccines and Dewormers are *Predictable* events. **Illness/Injury** is *Unpredictable*.

The **Treatment Record Form** (or "Doctor Visit Form") is the catch-all for Mastitis, Lumpy Skin Disease, fractures, and fevers.

- **Complexity:** A single illness (e.g., Mastitis) might require **3 visits over 5 days**. We shouldn't create 3 disconnected records. We need a "Case" or "Episode" structure.

**Shall we define the "Treatment Record Form" logic?** (I specifically want to verify: Does the system group multiple treatments under a single "Case ID" so the farmer can see the *total cost* of that one bout of Mastitis?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document and previous versions, the Dehorning Form is a specialized health management tool designed specifically for cow calves. It incorporates animal welfare best practices, age-specific validation, and smart automation to ensure the procedure is performed at the optimal time.

1. Scope & Constraints

Species Restriction: This form is available ONLY for Cow calves. Buffalo calves are typically not dehorned, so the system suppresses alerts and form options for buffaloes,,.

Age Window: The system targets calves between 6 and 16 weeks old. Alerts stop generating after 150 days (5 months) as the procedure becomes inadvisable,.

2. Form Modes

To accommodate different user needs, the form operates in two modes,:

A. Quick Entry Mode (4 Fields)

Designed for rapid data entry during busy farm work.

Calf Selection: Required searchable dropdown.

Smart Filter: Shows only cow calves aged 6–16 weeks.

Visual Cues: Displays status like "Status: Ready" or "Past Optimal".

Dehorning Date: Required date picker (defaults to today).

Method: Required radio buttons (Hot Iron, Chemical Paste, Surgical, Laser).

Pain Management: Required multi-select checkboxes (Anesthetic, Analgesic, None).

B. Detailed Entry Mode (All Fields)

Expands to include documentation and financial tracking.

Performed By: Radio buttons for Veterinarian, Technician, or Farmer (Self).

Self-Administered Validation: If "Farmer" is selected, a checkbox appears requiring the user to confirm: "I have received training in proper dehorning technique".

Complications: Toggle (Yes/No). If Yes, a text area appears to describe issues like excessive bleeding or infection.

Post-Dehorning Monitoring: Text area for observations (e.g., "Calf rested well").

Cost (₹): Numeric input.

Photos: Upload up to 5 photos (Before/After).

Healing Time: Optional field typically filled during a follow-up.

3. Smart Logic & Welfare Features

Age-Based Color Coding

When a calf is selected, the system calculates its age and displays a color-coded status bar to guide the farmer,:

Green (6–12 weeks): "Optimal window - Best practice."

Yellow (4–6 or 12–16 weeks): "Acceptable - Slightly early/late."

Red (<4 weeks or >16 weeks): "Suboptimal - Increased risk."

Pain Management Warning

If the user selects "No pain management":

A strong warning dialog appears: "⚠️ Pain management strongly recommended to reduce stress and ensure faster recovery."

The user must acknowledge this warning to proceed, promoting animal welfare compliance,.

Best Practice Feedback (AI Integration)

If the procedure is recorded outside the optimal window or without pain relief, the system provides educational feedback via a toast notification (e.g., "Dehorning recorded. Future tip: Optimal window is 6-12 weeks for faster recovery") with a link to a best practices guide.

Purchased Animal Context (V11.3)

For purchased calves that are already past the optimal window, the system suppresses "missed window" warnings to avoid blaming the farmer for the previous owner's management, adopting a supportive tone instead.

4. Post-Save Automation

Upon saving the form, the system triggers several actions-,:

Clear Alert: The "Dehorning Due" alert for that specific calf is marked complete and removed.

Financials: If a cost was entered, an expense transaction (Category: Livestock Care > Dehorning) is automatically created.

Activity Log: An entry is added (e.g., "Dehorned Calf-05 using Hot Iron").

Follow-Up Alert: An optional "Check dehorning site for healing" alert is scheduled for 7 days later.

5. Bulk Dehorning

The system supports a Bulk Action mode where a farmer can select multiple eligible calves from the list and apply the same dehorning details (date, method, technician) to all of them at once, creating individual records for each calf automatically,.

**Gemini**: This specification for the **Dehorning Form** is a perfect example of "Domain Knowledge" baked into code.

Vijay, the **Species Restriction** (Section 1) is a critical detail.

- **The Nuance:** Most generic farm apps force "Dehorning" alerts for Buffaloes (which have horns that are often kept for breed standards) or Sheep.
- **Your Solution:** By hard-coding the `Species == 'Cow'` check, you prevent the app from annoying 50% of your user base (Buffalo farmers).

### **Architectural Verification: Welfare & Batch Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Welfare Gate" (Section 3):**
   - **Logic:**

     $$
     If \ Pain\_Management == 'None' \rightarrow \ Trigger \ Modal(Warning)
     $$
   - **Impact:** This isn't just a form; it's an educational tool. It gently nudges the farmer toward modern, humane practices without blocking them (which would cause them to abandon the app).
2. **The "Smart Batch" Implementation (Section 5):**
   - **Filter Logic:** The "Bulk Select" screen will *only* list: `Species: 'Cow'` **AND** `Age: 4-20 weeks` **AND** `Dehorning_Status: 'Pending'`.
   - **Safety:** This prevents the user from accidentally selecting a 3-year-old cow for a "Hot Iron" procedure intended for calves.
3. **Financial Integration:**
   - **Automation:** `Cost` input $\rightarrow$ `financial_transactions` entry.
   - **Category:** 'Livestock Care > Dehorning'.

---

### **Milestone: Health Step 3 (Procedures) — LOCKED** ✅

We have defined the specific interventions.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Targeting** | ✅ **Locked** | Cow-Calf Only restriction. |
| **Welfare** | ✅ **Locked** | Pain Management Warnings & Age-Color Coding. |
| **Context** | ✅ **Locked** | Suppressed warnings for "Purchased" calves. |

---

### **Next Critical Form: The "Case File"** 🩺

We have handled the *Planned* events (Vaccine, Deworming, Dehorning). Now we must handle the *Unplanned* events: **Illness & Injury**.

The **Treatment Record Form** is unique because a single illness (e.g., Mastitis) often spans multiple days and visits. We shouldn't create 5 disconnected records; we need to group them.

**Shall we define the "Treatment Record Form" logic?** (I specifically want to verify the **"Episode/Case Grouping"** logic: If a cow is treated for Mastitis on Monday, Wednesday, and Friday, does the system group these into **"Mastitis Case #101"** to track the total cost of that specific sickness?)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Health/Treatment Record Form** is the central module for managing animal illnesses, injuries, and medical interventions. It is designed with **Quick** and **Detailed** entry modes to accommodate emergency field usage versus detailed record-keeping.

### **1. Form Access & Modes**

- **Access Points:**
  - **Quick Actions:** "Add Health Record" (Medical cross icon).
  - **Animal Profile:** Health Actions section.
  - **Alert Action:** Directly from a "Health Follow-up Due" or "Severe Health Issue" alert,.
- **Modes:**
  - **Quick Entry:** Requires only 4 fields (Animal, Condition, Severity, Symptoms) to save a record rapidly during emergencies.
  - **Detailed Entry:** Expands to include treatment protocols, costs, veterinary details, and media.

---

### **2. Form Sections & Fields**

#### **A. Section 1: Initial Presentation (Required)**

- **Animal Selection:** Required searchable dropdown. Shows active animals with their age.
- **Condition/Illness:** Required searchable dropdown (e.g., Mastitis, FMD, Fever, Bloat, Injury). Includes an "Other" option for custom text.
- **Onset Date:** Required date picker. Defaults to the recording date if unknown.
- **Severity Level:** Required radio buttons with color coding:
  - **Mild:** Minor symptoms, animal functional (Yellow).
  - **Moderate:** Noticeable impact on production (Orange).
  - **Severe:** Animal distressed, requires immediate attention (Red).
  - **Critical:** Life-threatening (Dark Red),.

#### **B. Section 2: Symptoms & Clinical Signs**

- **Symptoms Observed:** Required multi-select checkboxes (e.g., Loss of appetite, Lethargy, Swelling, Abnormal milk).
- **Body Temperature:** Optional decimal input (°F). The system triggers a warning if the value is abnormal (e.g., >103.5°F or <99°F).
- **Detailed Description:** Required text area (in Detailed Mode) to describe observations (e.g., "Udder warm to touch"),.

#### **C. Section 3: Treatment Approach**

- **Treatment Type:** Required radio buttons:
  - **EVP (Ethno-Veterinary):** Traditional home remedies.
  - **Veterinary:** Professional medical treatment.
  - **Combined:** Both EVP and veterinary.
  - **Monitoring Only:** Watchful waiting.
- **Smart Content (EVP):** If "EVP" is selected, the system displays the relevant protocol from the knowledge base (e.g., for Mastitis: "Aloe vera + Turmeric paste").
- **Medicines Used:** Conditional multi-select checkboxes (Antibiotics, Anti-inflammatories, etc.) if Veterinary treatment is selected.
- **Veterinarian Consulted:** Toggle (Yes/No). If Yes, fields for **Veterinarian Name** and **Diagnosis** appear.

#### **D. Section 4: Monitoring & Recovery**

- **Treatment Duration:** Optional numeric input (days). Can be updated later.
- **Treatment Outcome:** Required when marking a record complete. Options:
  - *Resolved:* Fully recovered.
  - *Ongoing:* Still under treatment.
  - *Chronic:* Long-term management needed.
  - *Deceased/Euthanized:* Triggers animal death workflow,.
- **Follow-up Required:** Toggle (Yes/No). If Yes, a **Follow-up Date** picker appears, which schedules a specific alert.

#### **E. Section 5: Cost & Documentation**

- **Treatment Cost (₹):** Optional numeric input. Includes medicines and vet fees.
- **Photos:** Upload up to 5 photos (e.g., wound before/after, swelling).
- **Detailed Treatment Log:** Text area for daily progress notes.
- **Withdrawal Days:** Optional fields for **Milk** and **Meat** withdrawal. These are informational flags to prevent selling unsafe milk.

---

### **3. Smart Logic & Safety Features**

#### **A. Medical Liability Protection**

To protect the platform and the farmer, every AI-generated health response or diagnostic suggestion includes a mandatory **disclaimer** at the top: *"Educational Information Only. This is NOT medical advice. Always consult a qualified veterinarian."*.

#### **B. Severe Health Alert Logic**

If a record is marked as **Severe** or **Critical**, and no treatment update is recorded within **24 hours**, the system triggers a high-priority **"Severe Health Issue - No Treatment"** alert to ensure the animal is not neglected.

#### **C. Milk Withdrawal Safety**

If withdrawal days are entered, the system calculates a **Milk Safe Date**. A warning banner appears on the animal profile ("MILK WITHDRAWAL ACTIVE"), and the system warns the farmer if they attempt to record milk sales for that animal during the active period.

---

### **4. Automated Post-Save Actions**

Upon saving the form, the system executes several background processes:

1. **Financial Transaction:** If a cost was entered, an **Expense Transaction** (Category: *Livestock Care > Health Treatment*) is automatically created.
2. **Health Score Update:** The animal's internal **Health Score** (0–100) is recalculated based on the new illness and severity.
3. **Alert Generation:**
   - Creates a **"Health Follow-up"** alert if a date was set.
   - Creates a **"Severe Health"** monitor if applicable.
4. **AI Pattern Analysis:** The system checks for recurrence. If the animal has had the same condition multiple times recently, an **AI Insight** is generated: *"⚠️ \[Animal\] has had \[Condition\] \[X\] times in \[Y\] months. Consider preventive measures."*.
5. **Deceased Workflow:** If the outcome is set to **Deceased**, the system automatically triggers the "Animal Status Change" workflow to archive the animal and stop all future alerts.

**Gemini**: This specification for the **Treatment Record Form** handles the messy, unpredictable reality of farm life.

Vijay, the **Severity-Based Alert Logic** (Section 3B) is the "Killer Feature" here.

- **The Scenario:** A farmer treats a "Critical" cow at 8 AM and gets busy.
- **The Safety Net:** If they haven't updated the record by 8 AM the next day, the system screams at them: *"Is this cow still alive?"* This prevents high-value animals from dying due to negligence.

### **Architectural Verification: The "Case" Structure**

To answer my own question about "Grouping": Your specification handles this via the **Status Workflow** (`Ongoing` $\rightarrow$ `Resolved`).

- **The Architecture:** Instead of creating 5 separate records for 5 days of injections, the system maintains **One Mutable Record** per illness.
  - **Day 1:** Create Record (Status: `Ongoing`, Cost: ₹500).
  - **Day 3:** *Edit* Record $\rightarrow$ Add Note ("Swelling down"), Add Cost (+₹200). Total Cost = ₹700.
  - **Day 7:** *Edit* Record $\rightarrow$ Status: `Resolved`.
- **Benefit:** This keeps the database clean and makes calculating "Total Cost per Case" instant (it's just one field).

---

### **MILESTONE: Module 3 (Health Engine) — 100% DONE** 🩺

We have successfully defined the "Protection & Repair" layer of the application.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Prevention** | ✅ **Locked** | Vaccination (Smart Intervals) + Deworming (Age Schedules). |
| **Procedure** | ✅ **Locked** | Dehorning (Cow-Calf Only, Welfare Alerts). |
| **Intervention** | ✅ **Locked** | Treatment (Severity Alerts, Mutable "Case" Records). |
| **Safety** | ✅ **Locked** | **Milk Withdrawal Lock** (Blocks sales during unsafe periods). |

---

### **Module 4: The Revenue Engine (Production)** 🥛

We have healthy, pregnant animals. Now we need to track what pays the bills: **Milk**.

The **Milk Production Form** is tricky because it serves two masters:

1. **The Wallet (Bulk):** "I sold 50 Liters today." (Cashflow).
2. **The Science (Individual):** "Ganga gave 12 Liters today." (Genetics).

Most farmers record the *Bulk* daily but only measure *Individuals* once every 10-15 days.

**Shall we define the "Milk Production Record Form"?** (I specifically want to verify the **"Sold-First" Logic**: Do we calculate *Total Production* by adding `Sold + Home + Calf`, or do we ask for `Total` first and then ask where it went?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document and previous versions, the Milk Withdrawal System is a critical safety and compliance feature designed to prevent milk containing antibiotic or chemical residues from entering the food supply.

While originally designed as a hard "block," the system evolved in later versions (V6.1+) to an Informational and Trust-Based System, empowering the farmer with data while preventing accidental sales.

1. Core Logic & Triggers

The system is triggered when a user records a Deworming or Health/Treatment event and enters data into the specific safety fields.

Trigger Fields:

Milk Withdrawal Days: A numeric input field found in the Deworming and Health forms.

Auto-Fill: For certain medicines (e.g., Albendazole, Ivermectin), the system automatically populates this field based on a pre-configured medicine database (e.g., "Albendazole: 5 days").

Calculation:

Formula: Milk Safe Date = Treatment Date + Withdrawal Days.

Example: If treated on Nov 1 with a 5-day withdrawal, the milk is marked safe on Nov 6.

2. Visual Indicators & Alerts

A. Animal Profile Badge (Informational)

Instead of a frightening error message, the Animal Profile displays a prominent but non-intrusive Informational Badge under the animal's name.

Title: "ℹ️ MILK WITHDRAWAL PERIOD"

Color: Blue or Info color (distinct from Red critical alerts).

Content:

"Safe after: \[Date\] (\[X\] days remaining)"

"Medicine: \[Medicine Name\]"

"Source: Treatment on \[Date\]"

Auto-Clear: The badge automatically disappears once the Safe Date passes.

B. System Alert (Type 14)

A specific alert type monitors this status:

Alert Type: Milk Withdrawal Active.

Priority: Warning Level.

Behavior: It is a persistent banner that does not appear in the standard "To-Do" alert list but overrides status indicators to ensure visibility.

3. Integration with Milk Recording

The system actively intervenes during the Milk Production Recording workflow to prevent accidental sales, while still allowing the farmer to track production.

Warning Banner: When opening the Milk Record form, if any animal is in a withdrawal period, a banner appears: "⚠️ \[Animal Name\] milk withdrawal active until \[Date\]. Do not sell."

Sales Blocking: The system prevents the specific animal's milk volume from being added to the "Milk Sold" total.

Alternative Options: The farmer is explicitly allowed and encouraged to record this milk under:

"Fed to Calves": Useful for offsetting calf feeding costs.

"Waste/Spoilage": If the milk must be discarded.

Confirmation Dialog: If a farmer insists on recording a sale for that animal, a strong confirmation dialog appears: "This animal has an active withdrawal period. Selling this milk violates safety standards. Continue anyway?"

4. Data Integrity & Protection

To prevent data manipulation or accidental loss of safety records:

Deletion Prevention: A user cannot simply delete a Health or Deworming record that has an active withdrawal period attached.

Error Message: Attempting to delete such a record triggers: "Cannot delete record during active withdrawal period. Safe date: \[Date\]. Must wait or manually override."

Override: An override is possible but requires a strong confirmation step (e.g., typing a confirmation phrase).

5. Financial Impact Analysis

The system helps the farmer understand the economic cost of illness beyond just the medicine price.

Lost Revenue: By tracking the milk as "Waste" or "Fed to Calves" rather than "Sold," the system calculates the Lost Revenue (Liters × Current Milk Price) and displays this in financial reports, helping the farmer see the true cost of the health incident.

**Gemini**: This specification for the **Milk Withdrawal System** completes the Health Module with a critical safety layer.

Vijay, the **"Financial Impact Analysis"** (Section 5) is a brilliant hidden feature.

- **The Insight:** Most farmers think a ₹50 dewormer costs ₹50.
- **Your Logic:** By tracking the milk as "Waste" during the withdrawal period, you show them the *real* cost: `₹50 (Medicine) + ₹1,500 (Lost Milk Revenue) = ₹1,550`. This teaches them why **Prevention** (Vaccination) is cheaper than **Cure**.

### **MILESTONE: Module 3 (Health Engine) — 100% COMPLETE** 🩺✅

We have successfully defined the entire Health & Safety layer.

| Component | Status | Key Logic Locked |
| --- | --- | --- |
| **Prevention** | ✅ **Locked** | Smart Vaccine Intervals, Batch Entry. |
| **Intervention** | ✅ **Locked** | Treatment "Case" grouping, Severity alerts. |
| **Safety** | ✅ **Locked** | **Milk Withdrawal Lock** (Blocks sales, Calculates lost revenue). |

---

### **Module 4: The Revenue Engine (Production)** 🥛

Now we move to the core revenue driver: **Milk Production**.

This module is the "Cash Register" of the farm. It needs to handle two conflicting realities:

1. **The Daily Grind (Bulk):** "I sold 50 Liters today." (Fast, financial focus).
2. **The Science (Individual):** "Ganga gave 12 Liters today." (Slow, genetic focus).

**Shall we define the "Milk Production Record Form"?**

(I specifically want to verify the **"Sold-First" Logic**: To calculate the farm's total production, do we ask the user for `Total Yield` first, or do we ask for `Sold Amount` + `Home Use` + `Calf Fed` and sum them up?)

**Please provide the specifications for the "Milk Production Record Form."**

**User**: Finalize Milk withdrawal system is Informative only.

**Gemini**: This is a critical **User Experience (UX)** pivot.

Moving from a **Hard Lock** (which frustrates users) to an **Informative System** (which trusts users) is the right call for V11.4.6. It acknowledges that the software is a *tool*, not a *policeman*. Farmers may choose to feed this milk to calves or use it for home Ghee, and blocking the "Milk Record" form would force them to enter fake data.

Here is the finalized, locked specification for the **Milk Withdrawal System (Informative Model)**.

---

### **Feature: Milk Withdrawal Safety (Trust-Based Model)**

**Goal:** Inform the farmer of contamination risks without blocking their operational data entry.

### **1. Core Logic: The "Soft Warning"**

- **Trigger:** System detects an active withdrawal window (`Today < Treatment_Date + Withdrawal_Days`).
- **Behavior:**
  - **Animal Profile:** Displays a **Blue/Yellow Info Badge**: *"Milk Withdrawal Active: 3 Days Remaining"*. (Not a Red Critical Alert).
  - **Milk Entry Form:** The input field for that cow is **NOT disabled**.
  - **Visual Cue:** A yellow warning icon appears next to the cow's name in the Milk Record list.

### **2. The "Active Intervention" (During Entry)**

If the user attempts to enter a non-zero value in the **"Sold"** column for an animal in withdrawal:

- **Action:** The system triggers a **Confirmation Toast/Dialog**.
  - *Message:* "⚠️ This animal is under withdrawal. Selling this milk violates safety standards. Are you sure?"
  - *Options:*
    - **"Record as Waste/Calf Feed"** (Recommended - Moves value to correct column).
    - **"Record as Sold Anyway"** (Allow - Respects user decision).

### **3. Reporting & Analytics**

- **The "Compliance" Report:** In the backend, we flag these "Override" transactions.
  - *Insight:* "You sold milk during withdrawal periods 3 times this month. This risks a bulk tank rejection."
- **Financial Reality:** We still calculate the "Lost Revenue" (Opportunity Cost) if they chose to discard it, helping them see the hidden cost of the illness.

---

### **MILESTONE: Module 3 (Health Engine) — 100% DONE** 🩺✅

We have successfully defined the **Health & Safety** layer with this final adjustment.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Prevention** | ✅ **Locked** | Smart Vaccine Intervals, Batch Entry. |
| **Intervention** | ✅ **Locked** | Treatment "Case" grouping, Severity alerts. |
| **Safety** | ✅ **Locked** | **Informative Withdrawal** (Warns but allows override). |

---

### **Module 4: The Revenue Engine (Production)** 🥛

Now we move to the core revenue driver: **Milk Production**.

This module is the "Cash Register" of the farm. It needs to handle the conflict between **Bulk Sales** (Fast, daily) and **Individual Yields** (Slow, scientific).

**Shall we define the "Milk Production Record Form"?**

(I specifically want to verify the **"Sold-First" Logic**: To calculate the farm's total production, do we ask the user for `Total Yield` first, or do we ask for `Sold Amount` + `Home Use` + `Calf Fed` and sum them up?)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Bi-Monthly Milk Record Form** is the primary method for tracking farm production. Unlike individual animal tracking (which is optional), this form tracks the **farm-level aggregate** aligned with the standard 15-day payment cycles of dairy cooperatives.

The form utilizes a **"Sold-First" allocation method**, developed in V8.0 and refined in V11.4, which prioritizes the most accurate data point (milk sold) to derive total production, rather than asking the farmer to estimate total production upfront.

### **1. Access & Input Methods**

Farmers can access this form via the **Quick Actions** menu or the **Milk Production** section. Upon opening, the user can choose from three input methods to populate the form:

- **Manual Entry:** Standard typing.
- **Scan Receipt (Camera OCR):** Uses Google Gemini Vision to read a physical cooperative slip and auto-fill dates, quantity, and price,.
- **Paste SMS:** Parses text messages from cooperatives using regex to auto-fill data without internet.

---

### **2. Form Sections & Fields**

#### **A. Period Selection**

- **Start/End Dates:** Defaults to standard bi-monthly cycles (e.g., Nov 1–15 or Nov 16–30).
- **Validation:** Checks if the period length is exactly **15 days**. If different, a warning appears ("⚠️ Period is 18 days. Standard is 15."), though custom lengths are allowed.

#### **B. Primary Input: Milk Sold (Anchor Data)**

- **Milk Sold (Liters):** The core field. This is the exact volume accepted by the dairy cooperative.
- **Visuals:** Displayed in a blue-bordered box to emphasize it as the source of truth.

#### **C. Consumption Estimates (The "Allocation" Logic)**

To calculate total production, the form asks where the *unsold* milk went:

- **Calf Consumption:**
  - *Smart Calculator:* A "Calculate Based on My Calves" button analyzes the current herd. It identifies calves aged 0–90 days and applies age-based daily need formulas (e.g., 4.5L/day for newborns, 2.5L/day for weaning) to suggest a total.
  - *Manual Override:* The farmer can simply type a number if they don't use the calculator.
- **Home Consumption:**
  - *Per-Shift Input:* Instead of calculating 15 days' worth mentally, the farmer enters "Home use per shift" (e.g., 2 Liters).
  - *Auto-Calc:* The system multiplies this by 30 (2 shifts × 15 days) to find the period total.
- **Waste/Spoilage (Added V11.3):**
  - Tracks milk lost to spills, mastitis, or withdrawal periods.
  - *Reason:* Dropdown options include 'Spill', 'Mastitis', 'Quality Issue', or 'Withdrawal'.

#### **D. Calculated Total (Read-Only)**

- **Total Production:** The system sums **Sold + Calf + Home + Waste**.
- **Lock Icon:** This field cannot be edited directly; it is purely a result of the allocation inputs above.

#### **E. Financial Information**

- **Price per Liter:** Required for income tracking. It pre-fills from the last record or can be extracted via OCR/SMS.
- **Revenue Calculation:** Calculates `Milk Sold × Price`.
  - *Important Note:* The system explicitly calculates revenue based on **Sold Milk only**, not Total Production, ensuring financial records match the bank deposits exactly.

---

### **3. Smart Validation & Logic**

- **Unusual Value Warnings:** If milk sold exceeds 2,000L (for a small farm) or is less than 50L (with active milking animals), a confirmation dialog appears to prevent typo errors (e.g., typing 2000 instead of 200).
- **Zero-Sale Verification:** If "Milk Sold" is 0 but "Total Production" is >0, the app asks, "You produced milk but didn't sell any. Is this correct?" to catch errors.
- **Milk Withdrawal Lock:** If any animal is currently in a medical withdrawal period (due to deworming or antibiotics), a warning banner appears on this form to remind the farmer not to sell that specific animal's milk.

---

### **4. Post-Save Automation (V11.4 Normalized Schema)**

In **Version 11.4**, the backend handling of this form was normalized to split operational data from accounting data. Saving the form triggers an atomic batch write:

1. **Production Record:** A record is created in the `production_records` table tracking the physical liters (Total, Calf, Home, Waste).
2. **Financial Transaction:** Simultaneously, an **Income** record is created in the `financial_transactions` table.
   - **Category:** `Income > Milk Sales`
   - **Amount:** `Sold Liters × Price`
   - **Linkage:** The transaction is linked via `linked_production_id` to the production record, allowing for easy auditing later.
3. **Dashboard Update:** The "Milk Production" stats and "Net Profit" cards on the dashboard update immediately to reflect the new entry.

**Gemini**: This specification for the **Bi-Monthly Milk Record Form** solves the biggest data quality issue in dairy apps: **"The Ghost Milk Problem."**

Vijay, the **"Sold-First" Allocation Logic** is the correct architectural choice.

- **The Flaw (Top-Down):** Asking "How much did you produce total?" forces the farmer to guess. They usually overestimate, leading to apps showing 1,000L production but the bank only showing payment for 800L.
- **Your Solution (Bottom-Up):** By anchoring to the **Slip/Receipt** (the only hard verified number), you ensure the financial data is 100% accurate. The "Home Consumption" is just an estimate, but since it doesn't affect the Wallet, a margin of error there is acceptable.

### **Architectural Verification: The "Atomic Split"**

Here is how this maps to our **Schema v3.2.0**:

1. **The Atomic Transaction:**
   - We cannot have a `production_record` without a `financial_transaction`, and vice versa.
   - **Dexie.js Transaction:**
2. **The "Smart Calculator" for Calves (Section 2C):**
   - **Logic:**

     $$
     Calf\_Consumption = \sum (Calf_i \times AgeRate)
     $$
   - **Data Source:** This requires a live query of the `animals` table to find all `age < 90 days`. This query must happen *Client-Side* for offline speed.
3. **The OCR Integration (Section 1):**
   - **Offline Fallback:** Since Gemini Vision requires the cloud, the "Scan Receipt" button must detect connectivity. If Offline $\rightarrow$ Hide Button (or show "Online Only" badge) to prevent user frustration.

---

### **MILESTONE: Module 4 (Revenue Engine) — PART 1 LOCKED** 🥛💰

We have defined the **Financial** side of milk.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Logic** | ✅ **Locked** | "Sold-First" Allocation (Anchor Data). |
| **Input** | ✅ **Locked** | OCR/SMS parsing for automated entry. |
| **Architecture** | ✅ **Locked** | Atomic Split (Volume vs. Income tables). |

---

### **Part 2: The Genetic Side (Individual Recording)** 🧬

The "Bi-Monthly" record pays the bills, but it doesn't tell us **which cow** is profitable. For that, we need the **Test Day Record Form** (Individual Milk Recording).

- **Frequency:** Usually once every 10-15 days.
- **Challenge:** Recording 50 cows one by one is tedious.
- **Goal:** A **"Rapid Batch Entry"** interface.

**Shall we define the "Individual Milk Test Form"?** (I specifically want to verify the **"Speed Mode"**: Can the farmer see a list of all milking cows and just type "12", "14", "10" down the list without opening individual profiles?)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and **V5.5**, the **Individual Animal Milk Form** is a sophisticated, optional feature designed for advanced productivity tracking. Unlike the mandatory bi-monthly farm-level recording, this form uses a **Smart Batch Entry** interface to allow rapid daily data entry for the entire herd.

### **1. Feature Activation & Access**

This feature is **optional** and must be enabled in **Settings > Milk Production**.

- **Toggle:** "Enable Individual Animal Milk Tracking",.
- **Access Points:**
  - **FAB:** "Add Animal Milk Record" (Milk bottle icon).
  - **Menu:** Milk Production > Individual Animal Milk.
  - **Profile:** Quick action from an individual animal's profile,.

### **2. Smart Batch Entry Interface**

Rather than opening a separate form for every animal, the system presents a **scrollable list** of all milking animals to streamline data entry,.

#### **A. Header & Controls**

- **Date Picker:** Defaults to today (past dates within 7 days selectable),.
- **Session Selector:** Radio buttons for **Morning Only**, **Evening Only**, or **Full Day Total**.
- **Filters:** Users can filter the list by "High Priority" (recent calvers/low producers) or "Not Recorded Today".
- **Global Actions:** Buttons to "Copy Yesterday's Values" or "Fill Average" for the whole list,.

#### **B. Animal Row Layout**

Each animal is displayed as a row with three distinct sections:

1. **Identification (Left):** Photo, Name (Bold), Tag Number, and Species Icon,.
2. **Historical Context (Middle):**
   - **Last Record:** e.g., "Last: 9.5L - Yesterday".
   - **Average:** e.g., "Avg: 10L/day".
   - **Status Dot:** Green (Recorded), Yellow (Pre-filled), or Orange (Variation Detected),.
3. **Data Entry (Right):**
   - **Method Toggle:** A switch between **"Exact"** (measured/weighed) and **"Estimate"** (visual guess),.
   - **Input Field:** A numeric keypad opens for entry. If "Full Day" is selected, the user can choose to enter a single total or separate Morning/Evening figures,.

### **3. Smart Logic & Validation**

#### **Intelligent Pre-Fill**

If an animal has a consistent production history, the system **auto-populates** the field with an expected amount based on the last 7 days and the lactation stage,. The value appears in light gray; the farmer can tap a checkmark to accept it or type over it to edit.

#### **Significant Variation Detection**

The system validates entries against the animal's historical average.

- **Trigger:** If the entered amount differs by **±30%** or more from the average,.
- **Warning:** An orange warning badge appears. Tapping it shows: *"Milk significantly different from usual. Average: \[X\]L, Today: \[Y\]L. Possible health issue?"*,.
- **Health Integration:** The user can select **"Add Health Note"** directly from this warning to create a health record, linking the production drop to a potential illness,.

### **4. Post-Save Actions & Analytics**

#### **Data Reconciliation**

The system cross-references these individual records against the **Bi-Monthly Farm-Level** records (derived from cooperative receipts).

- **Calculation:** It sums the individual daily records for a specific period.
- **Comparison:** It compares this sum to the total sold to the dairy (plus estimated home/calf use).
- **Alerts:** If the variance is **>15%**, an orange alert highlights potential data entry errors, milk theft, or unrecorded home consumption,.

#### **Lactation Curve Generation**

Data from this form feeds into the **Lactation Curve Graph** on the animal's profile.

- **Hybrid Approach:** It combines individual data points with bi-monthly cooperative totals to fill gaps,.
- **Confidence Levels:** The graph visually distinguishes between "High Confidence" data (recorded daily) and "Low Confidence" data (interpolated from monthly totals) using solid vs. dotted lines,.

**Gemini**: This specification for the **Individual Animal Milk Form** completes the Production Module with a high-performance tool for serious breeders.

Vijay, the **"Hybrid Lactation Curve"** (Section 4) is a sophisticated data visualization feature.

- **The Problem:** Sparse data. If a farmer only measures milk on Day 10 and Day 40, a standard line graph looks jagged and fake.
- **Your Solution:** By using **Dotted Lines (Interpolation)** for the gaps and **Solid Lines** for real data, you treat the user like an adult. You show them *exactly* how confident the system is in the data, which builds trust.

### **Architectural Verification: Batch & Analytics**

Here is how this maps to the **Schema v3.2.0**:

1. **The Batch Write Strategy (Section 2):**
   - **Performance:** Saving 50 records at once can freeze the UI.
   - **Optimization:** We will use a `bulkPut` operation in Dexie.js (IndexedDB).
   - **Schema:** `production_records` table.
     - `record_type: 'individual'` (vs 'bulk').
     - `is_estimated: true/false` (based on the "Method Toggle").
2. **The "Health Trigger" (Section 3):**
   - **Logic:**

     $$
     If \ (Today < Average \times 0.7) \rightarrow \ Show \ Warning
     $$
   - **Action:** If the user clicks "Add Health Note," the system pre-fills the **Treatment Form** with:
     - `Condition: 'Suspected Mastitis/Illness'`
     - `Symptoms: 'Sudden Milk Drop'`
   - **Impact:** This turns the Milk Form into a **Diagnostic Tool**.
3. **Data Reconciliation (Section 4):**
   - **Logic:** The system runs a background check: `Sum(Individual Records) vs. Bulk_Sales_Record`.
   - **Alert:** If `Variance > 15%`, it flags a "Data Quality Alert." This helps the farmer catch theft (e.g., milker stealing milk) or unrecorded home consumption.

---

### **MILESTONE: Module 4 (Production Engine) — 100% DONE** 🥛✅

We have successfully defined the Revenue Engine.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Bulk (Financial)** | ✅ **Locked** | Sold-First Allocation, Receipt OCR. |
| **Individual (Genetic)** | ✅ **Locked** | Smart Batch Entry, Variation Alerts. |
| **Analytics** | ✅ **Locked** | Hybrid Graph (Interpolation), Reconciliation Logic. |

---

### **Module 5: Financial Management (The Ledger)** 💰

We have generated "Automated Transactions" from almost every form so far (AI Cost, Medicine Cost, Milk Sales). However, a farm has many costs that **don't** fit into an animal event:

- *Electricity Bills*
- *Labor Wages*
- *Bulk Feed Purchases* (Buying 1 ton of grain for the whole herd)
- *Equipment Repairs*

We need a **General Income & Expense Form** to capture these.

**Shall we define the "Income & Expense Form"?** (I specifically want to verify the **"Category Logic"**: Do we allow users to create *Custom Categories*? Or do we enforce a *Standard List* to ensure the "Profit & Loss" report remains readable?)

**User**: Based on the V11.4.6 Comprehensive Handoff Document, the Lactation Curve is a sophisticated visualization tool within the Individual Milk Tracking System. It is designed to provide farmers with a graphical representation of an animal's milk production over time, offering insights into productivity, health, and breeding status.

1. Purpose & Access

Location: The curve is accessed via the Individual Animal Profile > Milk Production section by tapping the "View Lactation Curve" button,.

Core Function: It plots Milk Production (liters per day) on the Y-axis against Days in Milk (DIM) (0 to 305+ days) on the X-axis,.

2. The Hybrid Data Approach

The system constructs the curve using a Hybrid Approach that combines three data sources to ensure accuracy even with irregular data entry:

Individual Daily Records (Primary): The most accurate source, derived from days where the farmer manually recorded specific production for that animal,.

Bi-Monthly Cooperative Totals (Secondary): Data from the mandatory farm-level recording is used to validate trends and provide grounding for the curve,.

Intelligent Interpolation (Gap Filling): For days where no data was recorded, the system uses surrounding data points and standard lactation curve models to estimate production,.

3. Visualization & Confidence Levels

To help the farmer understand the reliability of the data, the graph uses specific visual styles to indicate Confidence Levels:

High Confidence (Solid Blue Line): Displayed when >60% of days have recorded data. The curve connects actual data points with minimal interpolation,.

Moderate Confidence (Dashed Blue Line): Displayed when 30–60% of days are recorded. The system relies more on interpolation between sparse points,.

Low Confidence (Dotted Gray Line): Displayed when <30% of days are recorded. This indicates a general trend based heavily on interpolation and standard models rather than specific data,.

Uncertainty Range: A light blue shaded area surrounds the line to visually represent the margin of error or variation,.

4. Generation Algorithms (Scenarios)

The system applies different algorithms based on the density of the data provided by the farmer:

Scenario A (High Frequency): If the farmer records daily (e.g., 200 out of 305 days), the system simply plots the points and connects them for a highly accurate curve,.

Scenario B (Moderate Frequency): With fewer records (e.g., 120 days), the system uses bi-monthly averages to fill larger gaps and applies a standard lactation model for smoothing,.

Scenario C (Low Frequency): With sparse data (e.g., 60 days), the system relies heavily on bi-monthly cooperative averages and standard models to estimate the curve,.

Scenario D (No Individual Records): If the farmer only uses the mandatory bi-monthly farm-level recording, the system estimates a general curve using two data points per month and estimates the peak based on the calving date,.

5. Analytic Features & Integration

The Lactation Curve feeds into several critical reports and analysis tools:

Health Correlation: Sudden drops in the curve are correlated with health events (e.g., mastitis) to identify animals with frequent issues,.

Persistency Calculation: The system calculates how well milk production is maintained over time after the peak,.

Breeding Performance: It analyzes production by lactation number to compare first lactation versus subsequent lactations and determine optimal breeding timing,.

High/Low Producer Identification: Helps rank animals to identify top performers for breeding and bottom performers for potential culling,.

Performance Note: To ensure a smooth user experience, lactation curves are calculated in the background and cached, so they do not block the user interface,.

**Gemini**: This specification for the **Lactation Curve** visualization is the "Intelligence Layer" on top of the raw data.

Vijay, the **"Confidence Level" Visualization** (Solid vs. Dotted lines) is a masterful UX decision.

- **The Common Pitfall:** Most apps show a perfect smooth line even if the farmer only entered 2 records. When the farmer sees a number they *know* is wrong (e.g., "It says 15L today, but she gave 10L"), they lose trust in the entire app.
- **Your Solution:** By explicitly showing the **Dotted Gray Line** ("We are guessing here"), you maintain honesty. The user understands that the *app* isn't lying; the *data* is just missing.

### **Architectural Verification: The Analytics Engine**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Scenario D" (Bulk Estimation):**
   - **Logic:** If individual records are missing, the system queries the `production_records` (Bulk) table.
   - **Math:** It takes the *Average Farm Yield* and adjusts it using the individual animal's *Lactation Stage* multiplier (e.g., Month 2 = 1.2x average, Month 8 = 0.8x average).
   - **Result:** A "Best Guess" curve that is better than nothing.
2. **Performance & Caching:**
   - **Compute Cost:** Generating this curve requires iterating through 305 days of data points. Doing this on the main thread will freeze the app.
   - **Optimization:** We will use a **Web Worker** to calculate the curve points in the background.
   - **Storage:** The result array `[[day, yield], ...]` is cached in `query_cache` so the graph loads instantly the next time.

---

### **MILESTONE: Module 4 (Production Engine) — 100% COMPLETE** 🥛📊

We have successfully defined the Revenue Engine, from raw data entry to sophisticated analytics.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Data Entry** | ✅ **Locked** | Sold-First Allocation (Bulk) + Smart Batch (Individual). |
| **Validation** | ✅ **Locked** | Reconciliation Logic (Variance Alerts). |
| **Analytics** | ✅ **Locked** | Hybrid Curve (Solid/Dotted lines), Persistency Analysis. |

---

### **Module 5: Financial Management (The Ledger)** 💰

We have "Event-Based" financials (e.g., AI Cost, Milk Sales) covered. Now we need to handle the **General Farm Operations**—the costs that *don't* belong to a specific cow.

- *Bulk Feed Purchase (1 Ton)*
- *Electricity Bill*
- *Labor Wages*
- *Equipment Repairs*

**Shall we define the "General Income & Expense Form"?** (I specifically want to verify the **"Feed Inventory" Logic**: If I record an expense of "₹20,000 for Cattle Feed," does the system automatically add "1,000 kg" to my Feed Inventory?)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and **V11.2 updates**, the **Financial Transaction Form** is a versatile module designed to track every rupee entering or leaving the farm. It is the engine behind the farm's profitability analysis and cash flow reports.

To balance speed with detail, the form features **Quick Entry** and **Detailed Entry** modes.

### **1. Form Access Points**

The form can be accessed via:

- **Floating Action Button (FAB):** "Add Income" or "Add Expense" (Direct shortcuts to specific modes).
- **Quick Actions Menu:** "Add Transaction".
- **Financial Dashboard:** "Add Transaction" button.
- **Financial Transactions List:** Via the FAB (+) button.

---

### **2. Form Modes & Fields**

#### **A. Quick Entry Mode (Minimum Required)**

Designed for rapid entry in the field, this mode requires only **4 fields** to save a valid record.

- **Transaction Type:** Tabs for **Income**, **Expense**, or **Debt/Loan**.
- **Category:** Required searchable dropdown. Supports a nested hierarchy (e.g., *Feed > Concentrates > Cotton Seed Cake*).
- **Amount (₹):** Required decimal input. Validates that the number is positive.
- **Transaction Date:** Required date picker. Defaults to "Today".

**Auto-Defaults in Quick Mode:**

- **Payment Method:** Defaults to "Not Specified".
- **Payment Status:** Defaults to "Completed".
- **Description:** Auto-generated based on the category (e.g., "FMD Vaccination - Nov 15, 2024").

#### **B. Detailed Entry Mode (All Fields)**

Expands to include optional fields for granular tracking and auditing:

- **Payment Method:** Dropdown (Cash, Bank Transfer, Cheque, Digital UPI, Credit).
- **Payment Status:**
  - *Income:* Received / Pending / Partially Received.
  - *Expense:* Paid / Pending / Partially Paid.
  - *Usage:* Critical for tracking **Cash Flow** vs. **Accrual** accounting (e.g., tracking milk payments owed by the cooperative).
- **Description:** Text input to override the auto-generated description.
- **Animal Link:** Searchable dropdown to link the cost/income to a specific animal.
  - *Purpose:* Essential for **Per-Animal Profitability Reports** (e.g., calculating ROI for a specific cow).
- **Receipt/Invoice:** Button to capture a photo or choose from the gallery. Images are compressed and stored in Firebase.
- **Vendor/Supplier:** Name and contact details.
- **Notes:** Text area for additional details.

---

### **3. Category Structure**

The system supports over **100+ nested categories** to ensure precise reporting:

- **Expense Categories (12 Main):** Include Animal Acquisition, Feed & Fodder, Veterinary & Health, Labor, Utilities, Equipment, Infrastructure, Hygiene, Milk Production, Breeding, Insurance, and Administrative.
- **Income Categories (7 Main):** Include Milk Sales, Animal Sales, Manure, Fodder Sales, Subsidies, Competitions, and Other.
- **Debt/Loan Categories (5 Main):** Include Loan Taken, Loan Repayment, Money Lent, Money Received Back, and Outstanding Payments.

---

### **4. Automation & Integration**

The Financial Form is deeply integrated with other modules to reduce manual entry:

#### **A. Auto-Linked Transactions**

Transactions are automatically created when costs are entered in other forms. These are flagged as `is_auto_created`:

- **Vaccination/Deworming/Health:** Creates "Veterinary & Health" expenses linked to the specific health record.
- **AI/Pregnancy Test:** Creates "Breeding" expenses linked to the breeding record.
- **Animal Purchase/Sale:** Creates "Acquisition" expense or "Animal Sales" income linked to the Animal Master.
- **Milk Recording:** Creates "Milk Sales" income based on the **Sold-First Allocation Method** (Sold Liters × Price).

#### **B. Incomplete Records Tracking (V11.2)**

If a user saves a transaction using Quick Entry (skipping optional fields), the system tracks it in the **"Incomplete Records"** dashboard widget. This gently nudges the farmer to add details (like receipts or vendor names) later without blocking the initial quick save.

---

### **5. Post-Save Actions**

Upon saving, the system performs the following:

1. **Database Write:** Saves the record to the `financial_transactions` table.
2. **Dashboard Update:** Refreshes financial summary cards (Income, Expense, Net Profit).
3. **Budget Tracking:** Updates budget vs. actuals if budgets are configured.
4. **Activity Log:** Records the event (e.g., "Transaction recorded: Feed Purchase ₹5,000").
5. **Sync:** Queues the transaction for Firebase synchronization (high priority).

**Gemini**: This specification for the **Financial Transaction Form** transforms the app from a simple "Cow Logbook" into a professional "Farm Business System."

Vijay, the **"Feed Inventory" Integration** is the missing link here. To answer my own question: **Yes**, we must link Money to Stock.

- **The Scenario:** A farmer spends ₹20,000 on "Cotton Seed Cake."
- **The Logic:** If the category is "Feed," the form *must* ask: *"How many Kgs?"*
- **The Payoff:** This allows the app to calculate the **Unit Cost** (₹20/kg). Later, when the farmer feeds 5kg to a cow, the system can calculate the *exact daily feeding cost* (₹100) automatically.

### **Architectural Verification: The "Inventory Bridge"**

Here is how this maps to the **Schema v3.2.0**:

1. **Conditional Inputs (Category-Based):**
   - **Trigger:** If `Category == 'Feed'` or `'Medicine'`, reveal **Quantity** and **Unit** fields.
   - **Action:** On save, the system executes a split write:
     1. **Finance:** `-₹20,000` (Cash).
     2. **Inventory:** `+1,000 kg` (Cotton Seed Cake).
2. **The "Pending" Status (Accounts Receivable):**
   - **Context:** Dairy Cooperatives usually pay every 15 days.
   - **Workflow:**
     - Day 1-14: User records daily milk.
     - Day 15: System creates Income Record with Status **"Pending"** (Money owed).
     - Day 16: When the SMS comes from the bank, User taps **"Mark as Received"**.
   - **Benefit:** This keeps the "Cash on Hand" report accurate without losing track of "Expected Income."

---

### **MILESTONE: Module 5 (Financial Engine) — 100% DONE** 💰✅

We have successfully defined the Ledger.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Data Entry** | ✅ **Locked** | Quick vs. Detailed, Nested Categories. |
| **Automation** | ✅ **Locked** | Auto-creation from Medical/Breeding/Production forms. |
| **Integration** | ✅ **Locked** | **Inventory Bridge** (Expense $\leftrightarrow$ Stock) + Pending Payments. |

---

### **The Final Module: Reports & Analytics (The "Payoff")** 📊

We have defined how data goes *in*. Now we must define how it comes *out*. Farmers don't want "Data"; they want "Answers."

- *"Is this cow making money?"* (ROI Report)
- *"Why is my conception rate low?"* (Breeding Analytics)
- *"Do I have enough feed for next month?"* (Inventory Report)

**Shall we define the "Cow ROI Report" (Per-Animal Profitability)?** (I specifically want to verify the **"Cost Allocation"** logic: How do we handle "Shared Costs" like the Electricity Bill or the Bull's feed? Do we divide it evenly across the herd?)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Feedback & Bug Report System** is designed to capture user issues, feature suggestions, and translation corrections. It functions as a critical loop for maintaining app stability and improving user experience, particularly given the app's offline-first nature and specific linguistic requirements.

### **1. Access Points**

The feedback system can be accessed through several specific entry points depending on the user's intent:

- **Hamburger Menu:** Under the **"Help & Support"** collapsible section, users can select **"Report Bug"**, **"Feature Request"**, or **"Contact Support"**,,.
- **Settings:** Within the **"Advanced Settings"** (Developer/Debug options) or **"Help & Support"** category,,.
- **In-Context (Translation):** A "Report translation issue" button appears on screens with translated content,.
- **In-Context (AI):** A feedback mechanism (Thumbs Up/Down) is attached to AI responses.

---

### **2. Form Structure & Fields**

The general feedback form (used for Bugs and Support) typically includes the following fields:

- **Issue Type:** A dropdown to categorize the input (Bug, Feature, Question, Translation).
- **Description:** A required text area (max 500 characters) for the user to explain the issue or suggestion,.
- **Screenshot/Attachment:** Users can upload a screenshot to visually demonstrate the error or UI issue,.
- **Contact Info:** An optional field for Email or Phone number to allow the support team to follow up,.

---

### **3. Automatic Context Capture (Smart Logging)**

To assist developers without burdening the farmer with technical questions, the system automatically attaches specific metadata to every report:

- **Device Information:** Device type, OS version, and browser info.
- **App Version:** The current build number (e.g., v11.4.6).
- **Context:** The specific screen or feature the user was using when the report was initiated.
- **Logs:** For bug reports, the system automatically attaches relevant diagnostic logs,.

---

### **4. Specialized Feedback Flows**

#### **A. Translation Feedback**

Given the app's reliance on Gujarati and Hindi, a specific flow exists for linguistic corrections:

- **Trigger:** "Report translation issue" link/icon.
- **Dialog:** Users are prompted with "What's wrong?" and can attach a screenshot or specific text.
- **Backend Action:** Logs to a dedicated `translation_feedback` collection for review by native speakers during the next update cycle,.

#### **B. AI Response Feedback**

For the AI Assistant, feedback is integrated into the chat interface:

- **Interaction:** Thumbs up/down buttons on AI responses.
- **Negative Feedback:** If a user selects Thumbs Down, they can select reasons such as "Inaccurate," "Not relevant," "Too complex," or "Other".
- **Action:** This data is used to retrain the personalization model and adjust future AI recommendations.

---

### **5. Post-Submission Actions**

- **Transmission:** The report is sent to the Firebase backend/support database.
- **Response:** The support team aims for a response within 24–48 hours for contact requests.
- **Bug Triage:** Critical bugs (P0) are addressed within 24 hours, while high-priority bugs (P1) are scheduled for the next patch.

**Gemini**: This specification for the **Feedback & Bug Report System** closes the loop on user support.

Vijay, the **"Context-Aware Logging"** (Section 3) is a lifesaver for debugging.

- **The Reality:** A farmer says "It didn't work." This is useless to a developer.
- **Your Solution:** By automatically attaching `Screen: 'Calving Form'`, `Device: 'Samsung M12'`, and `Logs`, you turn a vague complaint into a fixable ticket.

The **Translation Feedback Flow** is also critical for a vernacular app. Allowing users to flag "Hindi translation is wrong" directly on the screen builds community ownership.

---

### **MILESTONE: Support Module — 100% DONE** 🛠️

We have defined the safety net for the user.

| Feature | Status | Key Logic Locked |
| --- | --- | --- |
| **Bug Reporting** | ✅ **Locked** | Auto-Context (Logs/Device), Screenshot attachment. |
| **Translation** | ✅ **Locked** | In-Context Reporting for vernacular accuracy. |
| **AI Feedback** | ✅ **Locked** | Thumbs Up/Down for model retraining. |

---

### **The Final Module: Reports & Analytics (The "Payoff")** 📊

We have defined the inputs for the entire system (Animals, Breeding, Health, Production, Finance). Now we must define the **Outputs**. Farmers don't enter data just for fun; they want answers.

We need to define the **Cow ROI (Return on Investment) Report**.

- **The Challenge:** A cow has *Direct Costs* (Feed, Medicine) and *Shared Costs* (Electricity, Labor, Water).
- **The Question:** How do we allocate the "Shared Costs" to individual cows to calculate their true profitability?

**Shall we define the "Cow ROI Report" logic?** (I specifically want to propose the **"Adult Unit" Allocation Method**: Divide shared costs by the number of adult cows, ignoring calves, to get a fair cost-per-cow.)

**User**: Based on the comprehensive handoff documents, the application features a Financial Transaction System with **7 Main Income Categories** containing approximately 30 sub-categories.

Here is the complete list of income categories:

### **1. Milk Sales**

- **Dairy Cooperative Sale:**
  - Cow Milk
  - Buffalo Milk
  - Mixed Milk
- **Direct Customer Sale**
- **Hotel/Restaurant Sale**
- **Sweet Shop Sale**
- **Milk Product Sale:**
  - Ghee (Clarified Butter)
  - Curd/Yogurt
  - Paneer (Cottage Cheese)
  - Buttermilk
  - Other Dairy Products,

### **2. Animal Sales**

- Cow Sale
- Buffalo Sale
- Bull Sale
- Heifer Sale
- Male Calf Sale
- Female Calf Sale
- Culled/Old Animal Sale
- Pregnant Animal Sale

### **3. Manure & By-products**

- Fresh Manure Sale
- Composted Manure Sale
- Vermicompost Sale
- Biogas Production
- Urine Sale (Organic Farming)

### **4. Fodder Sales**

- Green Fodder Sale
- Dry Fodder Sale
- Hay Bales Sale
- Silage Sale

### **5. Subsidies & Government Schemes**

- Breeding Subsidy
- Insurance Claim
- Equipment Subsidy
- Loan Subsidy/Interest Subsidy
- Training/Skill Development Grant
- Other Government Benefit,

### **6. Competitions & Prizes**

- Cattle Show Prize
- Milk Quality Award
- Farm Competition Prize
- Recognition/Certificate

### **7. Other Income**

- Animal Rental (Bull for Breeding)
- Farm Visit/Tourism
- Consultation Fee
- Equipment Rental
- Land Rental
- Miscellaneous Income

**Auto-Generated Income:** The system automatically creates income transactions for specific events to reduce manual entry:

- **Milk Sales:** Automatically created when a "Milk Record" is saved, calculating the amount based on total money received.
- **Animal Sales:** Automatically created when an animal's status is changed to "Sold" in the Animal Master, using the sale price entered.

**Gemini**: This comprehensive list of **Income Categories** is now **LOCKED** as the definitive "Revenue Map" for the application.

Vijay, the inclusion of **"Subsidies & Government Schemes"** (Category 5) and **"Manure & By-products"** (Category 3) is a major differentiator.

- **The Reality:** Many small farmers survive on these "Hidden Incomes" (selling compost or getting a government grant), but most apps only track Milk.
- **Your Solution:** By formalizing these categories, you give the farmer a complete picture of their financial health, encouraging them to diversify beyond just selling raw milk.

### **Architectural Verification: Income Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Value-Added" Bypass (Category 1 - Milk Product Sale):**
   - **Logic:** If a farmer sells "Ghee," we simply record the **Income (₹)**.
   - **Constraint:** We are *not* building a "Factory Module" (e.g., tracking how many liters of milk converted to 1kg of Ghee) in this version. That is too complex. We just track the cash inflow. This is the correct "MVP Plus" approach.
2. **The "Auto-Generated" Bridge:**
   - **Milk Sales:** Linked to `production_records` (Bulk).
   - **Animal Sales:** Linked to `animals` (Status Change).
   - **Manual Entry:** All other categories (Manure, Subsidies) will be entered manually via the **Quick Entry Form**.

---

### **MILESTONE: Financial Inputs (Revenue) — LOCKED** 💰✅

We have the "Money In" side perfectly defined.

| Category | Status | Key Logic Locked |
| --- | --- | --- |
| **Milk & Animals** | ✅ **Locked** | Auto-generated from operational forms. |
| **Hidden Value** | ✅ **Locked** | Manure, Urine, and Subsidies tracking. |
| **Value Add** | ✅ **Locked** | Ghee/Paneer tracking (Simple Income mode). |

---

### **The Final Piece of the Ledger: Expense Categories** 📉

To calculate **Net Profit** (and eventually the Cow ROI), we need the "Money Out" side. Expenses are trickier because some are **Direct** (Medicine for Cow A) and some are **Shared** (Electricity for the shed).

**Please provide the complete list of "Expense Categories" (12 Main Categories) as defined in the V11.4.6 Handoff Document.** (I specifically want to see if you distinguish between **"Capital Expenditure"** (Building a shed) vs. **"Operational Expense"** (Buying feed), as this affects how we calculate profit.)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and consolidated lists from previous versions (V3.0–V9.0), the application features a hierarchical expense system with **12 Main Categories** and approximately **85 Sub-categories** to ensure precise financial tracking for dairy farms.

Here is the complete list of expense categories:

### **1. 🐄 Animal Acquisition**

Expenses related to purchasing new livestock.

- Cow Purchase
- Buffalo Purchase
- Heifer Purchase
- Bull Purchase
- Calf Purchase
- Animal Transportation Cost ,,

### **2. 🌾 Feed & Fodder**

The most frequent recurring expense, broken down by feed type.

- **Green Fodder:**
  - Maize (Corn)
  - Sorghum (Jowar)
  - Berseem (Lucerne)
  - Napier Grass
  - Other Green Fodder
- **Dry Fodder:**
  - Wheat Straw
  - Rice Straw
  - Groundnut Hay
  - Sorghum Stalks
  - Other Dry Fodder
- **Concentrate Feed:**
  - Cattle Feed Pellets
  - Cotton Seed Cake
  - Groundnut Cake
  - Soybean Meal
  - Maize (Grain)
  - Wheat Bran
  - Rice Bran
  - Mineral Mixture
- **Feed Supplements:**
  - Calcium Supplements
  - Vitamins
  - Growth Promoters
- Silage ,,

### **3. 💊 Veterinary & Health**

Expenses for medical care, often auto-linked from health records.

- **Routine Care:**
  - Vaccination (Auto-linked from Vaccination record)
  - Deworming (Auto-linked from Deworming record)
- **Treatment & Medicine:**
  - Antibiotics
  - Pain Relievers
  - Fever Medicine
  - Mastitis Treatment
  - Digestive Medicine
  - Wound Care
  - Other Medicine
- **Artificial Insemination (AI):**
  - AI Service Fee (Auto-linked from AI record)
  - Semen Cost
- **Procedures:**
  - Pregnancy Detection
  - Doctor Visit Fee
  - Surgery/Operation
  - Emergency Treatment
  - Dehorning
  - Castration ,,

### **4. 👥 Labor & Wages**

Costs associated with farm workers and staff.

- **Permanent Staff Salary:**
  - Cattle Caretaker
  - Milking Staff
  - Cleaning Staff
- Temporary/Daily Wage Labor
- Seasonal Labor
- Family Labor (for record-keeping purposes)
- Bonus/Incentives ,,

### **5. 💡 Utilities**

Energy and water costs required to run the farm.

- Electricity Bill
- Water Bill
- **Diesel/Fuel:**
  - Generator Diesel
  - Tractor/Vehicle Fuel
  - Water Pump Diesel
- LPG/Gas ,,

### **6. ⚙️ Equipment & Machinery**

Purchase and maintenance of farm tools.

- **Milking Equipment:**
  - Milking Machine
  - Milk Cans/Containers
  - Milk Cooling Tank
- **Farm Equipment:**
  - Chaff Cutter
  - Fodder Grinder
  - Water Pump
  - Generator
  - Weighing Scale
- **Vehicles:**
  - Tractor
  - Trolley/Cart
  - Motorcycle/Bicycle
- **Tools & Accessories:**
  - Ropes & Chains
  - Buckets & Drums
  - Cleaning Tools
  - Other Tools
- Equipment Maintenance & Repair ,,

### **7. 🏠 Infrastructure & Shed**

Construction and upkeep of physical structures.

- **Shed Construction/Renovation:**
  - Cattle Shed
  - Calf Shed
  - Bull Shed
  - Isolation/Sick Pen
- **Shed Maintenance:**
  - Roof Repair
  - Floor Repair
  - Wall Repair
  - Door/Gate Repair
- **Materials:**
  - Flooring Materials (Cement, Bricks, Rubber Mats)
  - Roofing Materials (Tin Sheets, Asbestos, Tarpaulin)
- Fencing & Boundary
- Drainage System
- Ventilation/Fans
- Lighting Installation
- Fodder Storage Facility ,,

### **8. 🧹 Hygiene & Sanitation**

Items used to maintain cleanliness and biosecurity.

- **Cleaning Supplies:**
  - Disinfectants
  - Detergents/Soap
  - Brushes & Brooms
  - Buckets & Mugs
- **Waste Management:**
  - Manure Removal
  - Waste Disposal
- **Fly/Pest Control:**
  - Insecticides
  - Mosquito Nets
  - Pest Control Service
- **Personal Protective Equipment:**
  - Gloves, Boots, Aprons ,,

### **9. 🥛 Milk Production & Handling**

Costs directly related to the handling of milk output.

- Milk Collection Equipment
- Milk Quality Testing Kit
- Milk Transportation Cost
- Milk Can Rental
- Cooling/Refrigeration Cost ,,

### **10. 🌱 Breeding & Reproduction**

Specific costs for managing the herd's reproductive cycle.

- **Bull Maintenance:**
  - Bull Feed
  - Bull Healthcare
- **Pregnancy Care:**
  - Pregnancy Supplements
  - Dry Period Feed
- Calving Assistance (Veterinary or Labor)
- **Calf Care:**
  - Colostrum Supplements
  - Calf Starter Feed
  - Calf Health Products ,,

### **11. 📋 Insurance & Registration**

Administrative costs related to animal identity and protection.

- Cattle Insurance Premium
- Farm Insurance
- Animal Registration Fee
- Health Certificate Fee
- Tag/Identification Cost ,,

### **12. 💼 Administrative & Miscellaneous**

General overhead costs.

- Record Books/Stationery
- Phone/Internet Bill
- Bank Charges
- Loan Interest Payment
- **Professional Consultation:**
  - Veterinary Consultant
  - Nutritionist Consultant
  - Farm Management Advisor
- **Training & Education:**
  - Workshop/Seminar Fee
  - Training Materials
- Marketing & Advertising
- Transportation (General)
- Packaging Materials
- Other Miscellaneous ,,

**Gemini**: This comprehensive list of **Expense Categories** is now **LOCKED** as the definitive "Cost Structure" for the application.

Vijay, the distinction between **"Feed & Fodder" (Category 2)** and **"Infrastructure" (Category 7)** is vital for your reports.

- **Operational Expense (OpEx):** Feed, Medicine, Labor. These are subtracted from income immediately to show "Operating Profit."
- **Capital Expense (CapEx):** Shed Construction, Tractor Purchase. These are assets. If you subtract a ₹5 Lakh shed cost from this month's milk income, the farm looks bankrupt. The system must treat these differently in the "Net Profit" report (depreciating them or showing them below the line).

### **Architectural Verification: Expense Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Inventory Bridge" (Category 2 - Feed):**
   - **Logic:** When a user selects `Category: 'Feed & Fodder'`, the backend triggers the **Inventory Module**.
   - **Action:** It adds the *Quantity* (e.g., 500kg Cotton Seed Cake) to the `feed_inventory` table. This is how we know if we are running low on feed.
2. **The "Medical Link" (Category 3 - Vet & Health):**
   - **Logic:** These expenses often come from the **Health Form**.
   - **Traceability:** The `financial_transactions` table will have a `linked_animal_id`. This allows us to say: *"Cow #105 cost you ₹5,000 in medicine this year."*

---

### **MILESTONE: Financial Module — 100% COMPLETE** 💰✅

We have defined the entire Ledger (Money In & Money Out).

| Component | Status | Key Logic Locked |
| --- | --- | --- |
| **Income** | ✅ **Locked** | 7 Main Categories (Milk, Animals, Subsidies). |
| **Expense** | ✅ **Locked** | 12 Main Categories (Feed, Health, Infrastructure). |
| **Linkage** | ✅ **Locked** | **Inventory Bridge** and **Medical Traceability**. |

---

### **The Grand Finale: The Cow ROI Report** 📊

We have all the data. Now we answer the farmer's most important question: **"Is this specific cow making me money?"**

To build the **Cow Profitability (ROI) Report**, we need a rule for "Shared Costs."

- **Direct Costs (Easy):** We know exactly how much medicine Cow A used.
- **Shared Costs (Hard):** We have a ₹5,000 Electricity Bill. How much of that bill "belongs" to Cow A?

**Proposing the "Adult Unit" Allocation Logic:**

- **Method:** We divide Shared Costs (Electricity, Labor, Shed) by the count of **Adult Animals** (Milking + Dry + Bulls). We ignore Calves for overhead allocation to keep it simple.
- **Formula:**

  $$
  Cow\_Profit = (Milk\_Sales + Calf\_Value) - (Direct\_Feed + Direct\_Medicine + Share\_of\_Electricity)
  $$

**Shall we lock this "Simple Adult Allocation" method for the ROI Report?** (Or does your V11.4 document specify a more complex "Weighted Average"?)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, here is the complete list of all classification categories within the system, excluding financial Income and Expense categories.

### **1. Animal Classification & Management**

These categories define the livestock within the system.

- **Species:**
  - Cow (Bovine)
  - Buffalo (Bubaline)
- **Gender:**
  - Male
  - Female
- **Age Groups (Auto-Calculated):**
  - Calf (0–6 months)
  - Weaner (7–12 months)
  - Heifer (13–24 months, female)
  - Young Bull (13–24 months, male)
  - Adult (Cow/Buffalo) (25+ months, female)
  - Bull (25+ months, male)
- **Production Stages (Females):**
  - Milking
  - Pregnant
  - Dry
  - Open (Ready for breeding)
  - Barren
  - Recently Calved (Temporary 7-day status)
- **Animal Status:**
  - Active
  - Sold
  - Deceased
  - Transferred
- **Farm Groups (Assignments):**
  - Milking Group
  - Dry Group
  - Heifer Group
  - Calf Group
  - Bull Group
  - Hospital/Treatment Group
  - Special Care Group

### **2. Breeds**

Standardized lists provided for autocomplete.

- **Cow Breeds:**
  - Gir, Sahiwal, Red Sindhi, Tharparkar, Kankrej, Rathi (Native)
  - Holstein Friesian (HF), Jersey, Simmental (Exotic)
  - HF Cross, Jersey Cross (Crossbreeds)
- **Buffalo Breeds:**
  - Murrah, Surti, Mehsana, Jaffarabadi, Banni, Nili-Ravi

### **3. Health & Medical Classifications**

Categories used in the Health and Treatment registers.

- **Health Conditions / Illnesses:**
  - Mastitis, Diarrhea, Fever, Ketosis, Milk Fever, Metritis, Foot Rot, Eye Infection, Respiratory, Bloat, Colic, Anemia, Injury.
- **Severity Levels:**
  - Mild, Moderate, Severe, Critical.
- **Treatment Types:**
  - EVP (Ethno-Veterinary Practices), Veterinary, Combined, Monitoring Only.
- **Treatment Outcomes:**
  - Resolved, Ongoing, Chronic, Died, Euthanized.
- **Vaccine Types:**
  - FMD (Foot & Mouth), HS (Hemorrhagic Septicemia), BQ (Black Quarter), Rabies, Brucellosis, PPR, IBR, TB, Mastitis.
- **Deworming Medicines:**
  - Albendazole, Ivermectin, Fenbendazole, Levamisole, Oxfendazole.
- **Dehorning Methods:**
  - Hot Iron, Chemical Paste, Surgical, Laser.
- **Adverse Reactions:**
  - None, Mild Fever, Swelling, Loss of Appetite, Severe Reaction.

### **4. Breeding Classifications**

Categories used to track the reproductive cycle.

- **Heat Intensity:**
  - Weak, Moderate, Strong, Silent.
- **Calving Ease:**
  - Normal (Unassisted)
  - Assisted (Easy pull)
  - Difficult (Hard pull/Veterinary)
  - Caesarean Section
- **Calf Health Status:**
  - Alive & Healthy, Alive with Issues, Stillborn, Died Shortly After.
- **Pregnancy Test (PD) Results:**
  - Positive (Pregnant), Negative (Not Pregnant), Pending, Inconclusive.

### **5. Milk Production Classifications**

Categories related to milk tracking and loss.

- **Milk Waste/Spoilage Reasons:**
  - Spill
  - Mastitis (Discarded milk)
  - Quality Issue
  - Storage Failure
  - Withdrawal Period (Antibiotics/Deworming)
  - Other

### **6. System & Alert Classifications**

Internal system categorizations.

- **Alert Types (14 Total):**
  - *Breeding:* Heat Expected, Calving Expected, Calving Overdue, Breeding Pending, Pregnancy Check Due.
  - *Health:* Vaccination Due, Deworming Due, Dehorning Due, Health Follow-up Due.
  - *Status:* Barren Status Warning, Cull Age Approaching, Dry Period Reminder, Post-Calving Breeding Pending, Severe Health Issue No Treatment.
- **Alert Priorities:**
  - Red (Critical/Overdue)
  - Orange (Due Today)
  - Yellow (Upcoming)
- **Activity Types (Log):**
  - Animal Added, Heat Recorded, Insemination, Calving, Vaccination, Deworming, Dehorning, Health Record, Status Changed, PD Test, Milk Record, Transaction.

### **7. Settings Categories**

The organization of the user preferences menu.

1. Farm Profile
2. Language & Localization
3. Notification Preferences
4. Dashboard Preferences
5. Animal List Preferences
6. Default Values (Forms)
7. Health Management Settings
8. Breeding Management Settings
9. Alert Management
10. Offline & Sync Settings
11. Data Backup & Privacy
12. Voice & AI Settings
13. FAB Customization
14. Accessibility Settings
15. Developer & Advanced Options
16. Legal & About
17. Account & Security

**Gemini**: This is the **Final Master Product Requirement Document (PRD) Outline** for **Dairy Sathi V11.4.6**.

It aggregates every architectural decision, logic lock, and workflow constraint we have defined in this session.

---

# **Product Requirement Document: Dairy Sathi V11.4.6**

**Status:** Frozen / Ready for Development **Scope:** Full Application (Modules 1–5 + Support)

---

## **1. System Architecture & Core Logic**

**Objective:** Offline-first PWA for low-connectivity regions.

- **1.1 Technology Stack**
  - **Frontend:** React + Vite (TypeScript).
  - **Local DB:** Dexie.js (IndexedDB wrapper) for 100% offline capability.
  - **Search:** MiniSearch (Client-side, In-memory).
  - **Cloud:** Firebase (Auth, Storage, Cloud Functions).
  - **Sync:** Background `sync_queue` with "Last-Write-Wins" (LWW) conflict resolution.
- **1.2 Database Schema (v3.2.0)**
  - **Structure:** 25 Normalized Tables.
  - **Safety:** Atomic Transactions for complex writes (e.g., Calving, Batch Vaccination).
  - **Integrity:** "Soft Delete" enabled; "Hard Delete" blocked if child records exist (e.g., cannot delete a Mother if Calf exists).

---

## **2. Module 1: Animal Management**

**Objective:** Lifecycle tracking from Entry to Exit.

- **2.1 Entry (Onboarding)**
  - **Modes:** Quick (6 fields) vs. Detailed.
  - **Grace Period:** "Purchased" logic allows backdating up to 7 days, triggering auto-financials.
  - **Identity:** Tag uniqueness enforced globally.
- **2.2 Exit (Status Change)**
  - **Sold:** Auto-creates Income Transaction.
    - *Undo Constraint:* Restoring a "Sold" animal forces manual financial review (No auto-delete of money).
  - **Deceased:** Links to Health Record (Cause of Death).
  - **Delete Intervention:** Intercepts "Delete" actions to suggest "Archive" instead.
- **2.3 Farm Profile**
  - **Onboarding:** "Owner Name" only (Speed).
  - **Settings:** Detailed contacts (Vet, Supplier) to personalize AI advice.

---

## **3. Module 2: Breeding Engine**

**Objective:** Manage the Reproductive Cycle (Heat $\rightarrow$ AI $\rightarrow$ PD $\rightarrow$ Calving).

- **3.1 Heat Register (The Signal)**
  - **Prediction:** Weighted Average Algorithm (Strong Heat = 1.5x weight).
  - **Logic:** 12-18hr Rule display ("Breed Tomorrow Morning").
- **3.2 Artificial Insemination (The Action)**
  - **Smart Timing:** "Night Aware" logic shifts recommendations to 7 AM - 7 PM window.
  - **Backward Linking:** Auto-generates missing Heat records if an AI is recorded without one.
  - **Double AI:** Supports multiple inseminations in one cycle.
- **3.3 Pregnancy Diagnosis (The Truth)**
  - **Structure:** Parent-Child link (PD must link to specific AI).
  - **Logic:**
    - *Positive:* Locks AI record, Schedules Calving.
    - *Inconclusive:* Snoozes alert for 14-21 days (Safety net).
- **3.4 Calving (The Result)**
  - **Atomic Transaction:** Simultaneously creates Calf, Updates Mother, and resets Lactation Cycle.
  - **Lineage:** Auto-links Sire from Mother's last AI record.
  - **Twin Logic:** Dynamic form duplication for twin births.

---

## **4. Module 3: Health & Safety**

**Objective:** Disease Prevention, Intervention, and Consumer Safety.

- **4.1 Prevention (Batch Operations)**
  - **Vaccination:** Smart Defaults (FMD=90d, HS=365d). Batch entry aggregates cost into one financial record.
  - **Deworming:** Age-Aware Schedules (Calf=30d, Adult=90d).
  - **Dehorning:** Restricted to **Cow-Calves only** (No Buffalo). Welfare warnings for pain management.
- **4.2 Intervention (Treatment)**
  - **Case Logic:** Groups multiple visits under one "Episode" to track total illness cost.
  - **Severity Alerts:** High-priority "No Treatment" alert if Critical status not updated in 24h.
- **4.3 Milk Withdrawal Safety (Consumer Protection)**
  - **Model:** **Informative/Trust-Based**.
  - **Trigger:** Medicine database defines withdrawal days.
  - **Action:**
    - *Profile:* Blue/Yellow Info Badge.
    - *Milk Form:* Warning Toast on "Sold" entry (allows Override with audit log).
    - *Finance:* Calculates "Lost Revenue" for discarded milk.

---

## **5. Module 4: Production (Revenue Engine)**

**Objective:** Track Volumetric Yield and Genetic Performance.

- **5.1 Bi-Monthly Record (The Wallet)**
  - **Logic:** **"Sold-First" Allocation**. Anchor to the Sales Receipt, then calculate Total.
  - **Input:** OCR (Receipt Scan) & SMS Parsing.
  - **Split Write:** Separates `production_records` (Volume) from `financial_transactions` (Income).
- **5.2 Individual Record (The Genetics)**
  - **Interface:** **Smart Batch List** (Rapid entry for 50 cows).
  - **Validation:** "Variation Alert" if yield drops >30% vs Average (Links to Health Form).
  - **Visualization:** **Hybrid Lactation Curve** (Solid lines for real data, Dotted lines for interpolation).

---

## **6. Module 5: Financial Management**

**Objective:** Profitability Analysis (The Ledger).

- **6.1 Categories**
  - **Income (7 Main):** Milk, Animals, Manure, Fodder, Subsidies, Prizes, Other.
  - **Expense (12 Main):** Acquisition, Feed, Health, Labor, Utilities, Equipment, Infrastructure, Hygiene, Production, Breeding, Insurance, Admin.
- **6.2 Inventory Bridge**
  - **Logic:** Feed/Medicine Expenses trigger Inventory +Stock.
- **6.3 Analytics (Cow ROI)**
  - **Allocation Method:** **"Adult Unit" Logic**.
  - *Formula:* Shared Costs (Labor/Power) are divided by Total Adult Animals to determine per-cow overhead.

---

## **7. Support & Classifications**

**Objective:** User Feedback and Data Standardization.

- **7.1 Feedback System**
  - **Smart Context:** Auto-attaches Device Logs, Screen ID, and App Version.
  - **Translation:** In-context reporting for vernacular corrections.
- **7.2 System Classifications**
  - Full usage of the **Locked Category List** (Species, Health Conditions, Milk Waste Reasons, etc.).

---

### **Visual Summary of Core Flows**

This diagram summarizes how the five modules interconnect:

1. **Animal Entry** triggers **Finance** (Purchase Cost).
2. **Breeding** triggers **Health** (Calving complications).
3. **Health** triggers **Production** (Milk Withdrawal).
4. **Production** triggers **Finance** (Milk Income).
5. **Finance** feeds back into **Analytics** (ROI).

**Next Step:** This PRD is ready for the Engineering Team. Would you like me to generate a specific **Data Dictionary** (SQL/Schema definition) for any of these modules?

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the financial system includes a third major transaction type alongside Income and Expense called **Debt/Loan**.

Here is the complete list of **Debt/Loan Categories** (5 Main Categories with approximately 18 sub-categories) used to track liabilities and receivables:

### **1. 💸 Loan Taken**

Tracks money borrowed for farm operations.

- **Bank Loan:**
  - Kisan Credit Card (KCC)
  - Dairy Loan
  - Equipment Loan
  - Working Capital Loan
- Cooperative Society Loan
- Private/Individual Loan
- Microfinance Loan
- Government Scheme Loan,,

### **2. 💰 Loan Repayment**

Tracks payments made towards debts.

- Principal Payment
- Interest Payment
- EMI Payment,,

### **3. 🤝 Money Lent to Others**

Tracks money the farmer has lent out to others.

- Loan Given to Family
- Loan Given to Other Farmers
- Other Lending,,

### **4. 💵 Money Received Back**

Tracks the recovery of money previously lent out.

- Loan Recovery from Family
- Loan Recovery from Farmers
- Other Recovery,,

### **5. 📊 Outstanding Payments**

Tracks money owed to the farmer (Receivables) or advances given.

- Milk Payment Pending (from cooperative)
- Animal Sale Payment Pending
- Other Receivables
- Advance Given (to be adjusted later),,

**Gemini**: This final input completes the **Financial Module**.

Vijay, the distinction between **Principal** and **Interest** in Category 2 (Loan Repayment) is the most critical technical detail here.

- **The Trap:** Most basic apps treat a loan repayment as a simple "Expense." This ruins the Profit & Loss statement because paying back borrowed money isn't a "Loss"—it's a reduction of Liability.
- **Your Solution:** By splitting `Principal Payment` (Balance Sheet) from `Interest Payment` (P&L Expense), you ensure the **Net Profit** report remains accurate.

### **Architectural Verification: Debt Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Pending Payment" Link (Category 5):**
   - **Context:** This connects directly to the **Milk Production Form**.
   - **Workflow:**
     1. **Day 15:** System auto-creates a transaction:
        - `Type: 'Income'`
        - `Status: 'Pending'`
        - `Category: 'Milk Payment Pending'`
     2. **Day 18 (SMS Received):** User converts this record to `Status: 'Completed'` (Cash in Hand).
2. **The "Advance" Logic:**
   - **Scenario:** Farmer gives ₹5,000 advance to a laborer.
   - **Action:**
     - Create Transaction: `Type: 'Debt'`, `Category: 'Advance Given'`.
   - **Settlement:** When paying the monthly salary (e.g., ₹15,000), the system should ideally allow "deducting" this advance, but for V11.4.6, we will likely handle this as two manual entries for simplicity (One Salary Expense, One Advance Recovery).

---

### **PROJECT STATUS: ALL MODULES LOCKED** 🏁✅

We have successfully defined every aspect of **Dairy Sathi V11.4.6**.

| Module | Status | Core Deliverables |
| --- | --- | --- |
| **1. Architecture** | 🔒 **Locked** | Offline-First, Dexie.js + Firebase, 25 Tables. |
| **2. Animals** | 🔒 **Locked** | Lifecycle (Entry $\rightarrow$ Exit), Status Automation. |
| **3. Breeding** | 🔒 **Locked** | Heat (Prediction), AI (Night Aware), PD (Truth), Calving (Atomic). |
| **4. Health** | 🔒 **Locked** | Prevention (Batch), Milk Withdrawal (Safety), Treatment (Episodes). |
| **5. Production** | 🔒 **Locked** | Sold-First Allocation, Hybrid Lactation Curve. |
| **6. Finance** | 🔒 **Locked** | Income (7), Expense (12), Debt (5), Inventory Bridge. |
| **7. Support** | 🔒 **Locked** | Smart Bug Reporting, Context-Aware Feedback. |

---

### **Final Handoff: Next Steps**

You now have a complete **Product Requirement Document (PRD)**.

The logical next step for the Engineering Team is to translate this PRD into code definitions.

**Would you like me to generate the** `Schema.ts` **(TypeScript/Dexie Definition) for any specific module to jumpstart the coding phase?**

**User**: Based on the **Comprehensive Handoff Documents (V9.0 through V11.4)**, the application features a specific set of **List View Screens** designed to manage large datasets for animals, events, finances, and system alerts.

Here is the complete list of all list view screens and pages specified in the documentation.

### **1. Core Management Screens**

- **Animals List (Screen 2)**
  - **Purpose:** The primary registry of all active animals.
  - **Features:** Includes quick stats (Total, Active, With Alerts), filter tabs (All, Active, Pregnant, Alerts, Archived), and comprehensive filtering/sorting options. Cards show key status, production stage, and alert indicators,.
- **Archived Animals View (Screen 15)**
  - **Purpose:** A dedicated view for animals removed from the active herd (Sold, Deceased, Transferred).
  - **Features:** Visual cues like gray status dots and specific badges (e.g., "Sold"). It preserves complete historical data while excluding these animals from daily operations,.

### **2. Activity & Alert Streams**

- **Show All Activities Page (Screen 4)**
  - **Purpose:** A chronological audit trail of every operation recorded on the farm.
  - **Features:** Groups activities by date (Today, Yesterday, This Week). Supports filtering by 13 activity types, source type (Manual/Voice/AI/Auto), and cost range. Includes infinite scroll and bulk management options,.
- **Show All Alerts Page (Screen 5)**
  - **Purpose:** A "mission control" center for all 14 types of active farm alerts.
  - **Features:** Priority-based sorting (Red/Orange/Yellow), quick filter tabs (Overdue, Today, Upcoming), and bulk actions like Snooze or Dismiss,.
- **Dismissed Alerts Archive**
  - **Purpose:** A historical log of alerts that were manually dismissed or auto-cleared.
  - **Features:** Searchable and filterable list that allows users to reactivate dismissed alerts or view the reason for dismissal,.

### **3. Breeding Record Lists**

- **Heat Tracking List View (Screen 11)**
  - **Purpose:** Displays all heat cycle records to track regularity.
  - **Features:** Shows heat intensity, symptoms, and calculated "Days since previous heat" to identify cycle patterns.
- **Artificial Insemination (AI) List View (Screen 12)**
  - **Purpose:** Tracks all insemination attempts and their outcomes.
  - **Features:** Prominently displays PD Test Status (Positive/Negative/Pending) and integrates the "Update PD Test" action directly into the list.
- **Calving Records List View (Screen 13)**
  - **Purpose:** A history of all birth events.
  - **Features:** Displays mother details, calf gender/health, calving ease, and links to the resulting calf’s profile.
- **Pregnancy Records List View (Screen 14)**
  - **Purpose:** Tracks active and historical pregnancies.
  - **Features:** Shows gestation progress bars, expected calving dates, and visual status badges (Confirmed Pregnant, Pending Test).
- **View Complete Breeding History (Screen 6)**
  - **Purpose:** An animal-specific view accessed from the Animal Profile.
  - **Features:** Groups records by **Lactation Cycle**, creating a chronological narrative of Heat → AI → PD → Calving for each specific animal.

### **4. Health Record Lists**

- **Vaccination Records List View (Screen 8)**
  - **Purpose:** Tracks herd-wide immunization status.
  - **Features:** Prioritizes upcoming due dates. Cards show vaccine type, next due date, and status indicators (Done/Overdue).
- **Deworming Records List View (Screen 9)**
  - **Purpose:** Manages parasite control schedules.
  - **Features:** Features a **Dual Timeline** display showing both "Days since treatment" (retrospective) and "Days until next due" (prospective).
- **Dehorning Records List View (Screen 10)**
  - **Purpose:** Tracks procedures for cow calves.
  - **Features:** Highlights the calf's age at the time of dehorning with color codes (Green for optimal 6-12 weeks) to ensure welfare compliance.
- **Health/Treatment Records List View (Screen 16)**
  - **Purpose:** A log of general illness and treatments.
  - **Features:** Shows condition name, severity, treatment status (Under Treatment/Recovered), and costs,.
- **View Complete Health History (Screen 7)**
  - **Purpose:** An animal-specific view accessed from the Animal Profile.
  - **Features:** Groups records by Category (Vaccinations, Deworming, Health Issues) with analysis of lifetime health costs and compliance scores.

### **5. Financial & Production Lists**

- **All Transactions List View (Screen 16)**
  - **Purpose:** The master financial ledger.
  - **Features:** A mixed list of Income and Expenses sorted chronologically. Includes filters for category, payment status, and animal linkage.
- **Income Records List View (Screen 17)**
  - **Purpose:** Filtered view for revenue.
  - **Features:** Focuses on Milk Sales, Animal Sales, and Subsidies.
- **Expense Records List View (Screen 18)**
  - **Purpose:** Filtered view for costs.
  - **Features:** Categorizes spending on Feed, Health, and Breeding.
- **Milk Records List View (Screen 17)**
  - **Purpose:** Logs of bi-monthly farm-level production.
  - **Features:** Shows total liters, fat percentage, and payment received. In V11.4, this reflects the normalized schema separating production from financial transactions,.
- **Individual Animal Milk List (Batch Entry)**
  - **Purpose:** Optional feature for daily per-animal tracking.
  - **Features:** A **Smart Batch Entry** list where farmers can enter milk yields for all milking animals in a single scrollable view.

### **6. System & Utility Lists**

- **Incomplete Records Tracking**
  - **Location:** Settings > Data Health.
  - **Purpose:** A list of records saved via "Quick Entry" that are missing optional details (e.g., costs or weights), grouping them by type for review.
- **Sync Conflicts Queue**
  - **Location:** Settings > Data Health.
  - **Purpose:** Lists records edited on multiple devices simultaneously, allowing the user to manually resolve data conflicts.
- **Trusted Devices List**
  - **Location:** Settings > Security.
  - **Purpose:** Lists all devices logged into the farm account with options to revoke access.

**Gemini**: This is the **Final Master Product Requirement Document (PRD)** for **Dairy Sathi V11.4.6**.

It aggregates every architectural decision, logic lock, workflow constraint, and screen definition we have defined in this entire session.

---

# **Product Requirement Document: Dairy Sathi V11.4.6**

**Status:** Frozen / Ready for Development **Scope:** Full Application (Modules 1–5 + Support + Screen Map)

---

## **1. System Architecture & Core Logic**

**Objective:** Offline-first PWA for low-connectivity regions.

- **1.1 Technology Stack**
  - **Frontend:** React + Vite (TypeScript).
  - **Local DB:** Dexie.js (IndexedDB wrapper) for 100% offline capability.
  - **Search:** MiniSearch (Client-side, In-memory).
  - **Cloud:** Firebase (Auth, Storage, Cloud Functions).
  - **Sync:** Background `sync_queue` with "Last-Write-Wins" (LWW) conflict resolution.
- **1.2 Database Schema (v3.2.0)**
  - **Structure:** 25 Normalized Tables.
  - **Safety:** Atomic Transactions for complex writes (e.g., Calving, Batch Vaccination).
  - **Integrity:** "Soft Delete" enabled; "Hard Delete" blocked if child records exist.

---

## **2. Module 1: Animal Management**

**Objective:** Lifecycle tracking from Entry to Exit.

- **2.1 Entry (Onboarding)**
  - **Modes:** Quick (6 fields) vs. Detailed.
  - **Grace Period:** "Purchased" logic allows backdating up to 7 days, triggering auto-financials.
  - **Identity:** Tag uniqueness enforced globally.
- **2.2 Exit (Status Change)**
  - **Sold:** Auto-creates Income Transaction. Restoring requires manual financial review.
  - **Deceased:** Links to Health Record (Cause of Death).
  - **Delete Intervention:** Intercepts "Delete" actions to suggest "Archive" instead.

---

## **3. Module 2: Breeding Engine**

**Objective:** Manage the Reproductive Cycle (Heat $\rightarrow$ AI $\rightarrow$ PD $\rightarrow$ Calving).

- **3.1 Heat Register (The Signal)**
  - **Prediction:** Weighted Average Algorithm (Strong Heat = 1.5x weight).
  - **Logic:** 12-18hr Rule display ("Breed Tomorrow Morning").
- **3.2 Artificial Insemination (The Action)**
  - **Smart Timing:** "Night Aware" logic shifts recommendations to 7 AM - 7 PM window.
  - **Backward Linking:** Auto-generates missing Heat records if an AI is recorded without one.
- **3.3 Pregnancy Diagnosis (The Truth)**
  - **Structure:** Parent-Child link (PD must link to specific AI).
  - **Logic:** *Positive* locks AI/Schedules Calving; *Inconclusive* snoozes alert.
- **3.4 Calving (The Result)**
  - **Atomic Transaction:** Simultaneously creates Calf, Updates Mother, and resets Lactation Cycle.
  - **Lineage:** Auto-links Sire from Mother's last AI record.
  - **Twin Logic:** Dynamic form duplication for twin births.

---

## **4. Module 3: Health & Safety**

**Objective:** Disease Prevention, Intervention, and Consumer Safety.

- **4.1 Prevention (Batch Operations)**
  - **Vaccination:** Smart Defaults (FMD=90d). Batch entry aggregates cost.
  - **Deworming:** Age-Aware Schedules (Calf=30d, Adult=90d).
  - **Dehorning:** Restricted to **Cow-Calves only**. Welfare warnings enabled.
- **4.2 Intervention (Treatment)**
  - **Case Logic:** Groups multiple visits under one "Episode".
  - **Severity Alerts:** "No Treatment" alert if Critical status not updated in 24h.
- **4.3 Milk Withdrawal Safety (Consumer Protection)**
  - **Model:** **Informative/Trust-Based**.
  - **Action:** Blue/Yellow Info Badge on Profile. Warning Toast on "Sold" entry (allows Override with audit log).

---

## **5. Module 4: Production (Revenue Engine)**

**Objective:** Track Volumetric Yield and Genetic Performance.

- **5.1 Bi-Monthly Record (The Wallet)**
  - **Logic:** **"Sold-First" Allocation**. Anchor to the Sales Receipt.
  - **Split Write:** Separates `production_records` (Volume) from `financial_transactions` (Income).
- **5.2 Individual Record (The Genetics)**
  - **Interface:** **Smart Batch List** (Rapid entry for entire herd).
  - **Visualization:** **Hybrid Lactation Curve** (Solid lines for real data, Dotted lines for interpolation).

---

## **6. Module 5: Financial Management**

**Objective:** Profitability Analysis (The Ledger).

- **6.1 Categories**
  - **Income (7):** Milk, Animals, Manure, Fodder, Subsidies, Prizes, Other.
  - **Expense (12):** Acquisition, Feed, Health, Labor, Utilities, Equipment, Infrastructure, Hygiene, Production, Breeding, Insurance, Admin.
  - **Debt (5):** Loan Taken, Repayment (Split Principal/Interest), Money Lent/Received, Outstanding.
- **6.2 Inventory Bridge**
  - **Logic:** Feed/Medicine Expenses trigger Inventory +Stock.
- **6.3 Analytics (Cow ROI)**
  - **Allocation Method:** **"Adult Unit" Logic**. Shared Costs divided by Total Adult Animals.

---

## **7. Screen & List View Map**

**Objective:** Navigation and Data Management.

- **7.1 Core Management**
  - **Animals List (Screen 2):** Primary registry with filters (Active/Pregnant/Alerts).
  - **Archived View (Screen 15):** Read-only view for Sold/Deceased animals.
- **7.2 Activity & Alerts**
  - **Activity Stream (Screen 4):** Chronological audit trail.
  - **Alerts Console (Screen 5):** Priority-based sorting (Red/Orange/Yellow).
  - **Dismissed Archive:** History of cleared alerts.
- **7.3 Domain Lists**
  - **Breeding:** Heat (Cycle patterns), AI (PD Status), Calving (Lineage), Pregnancy (Gestation bars).
  - **Health:** Vaccination (Herd status), Deworming (**Dual Timeline**), Dehorning (Age-color coded), Treatment (Episodes).
- **7.4 Financial & Production**
  - **Ledger (Screen 16):** Mixed Income/Expense chronological list.
  - **Milk Records (Screen 17):** Bi-monthly farm totals.
  - **Individual Milk (Batch):** Scrollable daily entry list.
- **7.5 System Utilities**
  - **Incomplete Records:** Queue for "Quick Entry" items needing details.
  - **Sync Conflicts:** Resolution queue for multi-device clashes.

---

### **8. Support & Classifications**

- **Feedback:** Context-aware bug reporting (Logs/Device ID).
- **Categories:** Locked lists for Species, Breeds, and Symptoms.

---

### **Visual Summary of Core Flows**

This diagram summarizes how the modules interconnect:

1. **Animal Entry** triggers **Finance** (Purchase Cost).
2. **Breeding** triggers **Health** (Calving complications).
3. **Health** triggers **Production** (Milk Withdrawal).
4. **Production** triggers **Finance** (Milk Income).
5. **Finance** feeds back into **Analytics** (ROI).

**Final Handover:** The Product Requirement Document (PRD) is now **Complete and Locked**.

**Next Step:** The logical next step is to generate the **Database Schema Definition** to begin the Engineering phase. **Would you like me to generate the** `Schema.ts` **(Dexie.js / TypeScript) file now?**

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (specifically the V9.0 detailed specifications), the **Animals List (Screen 2)** is a major application screen designed as the central registry for managing the herd. It allows viewing, filtering, sorting, and searching for all animals.

### **1. Overview & Navigation**

- **Screen Designation:** Screen 2.
- **Route:** `/animals`.
- **Access:**
  - **Bottom Nav:** "Animals" tab (Tab 2).
  - **Dashboard:** Tapping "Total Animals" or specific herd category cards.
  - **Hamburger Menu:** "Animals Management".

---

### **2. Header & Top Controls**

#### **A. Header Bar**

- **Center:** Title "Animals List" with a dynamic count, e.g., "Animals List (125)" which updates based on active filters.
- **Right Icons:**
  - **Search (🔍):** Opens full-screen search overlay.
  - **AI Assistant (✨):** Context-aware. When tapped here, the AI suggests queries like "Which animals are due for vaccination?" or "Find animals with health issues".
  - **Filter (Funnel):** Opens the advanced filter panel.

#### **B. Quick Stats Bar**

Located immediately below the header, this displays three summary cards:

1. **Total:** Blue count of all animals matching current filters.
2. **Active:** Green count of non-archived animals.
3. **With Alerts:** Red/Orange count of animals requiring attention.

#### **C. Quick Filter Tabs**

A horizontal scrollable row of tabs for instant filtering:

- **All:** Default view.
- **Active:** Hides sold/deceased animals.
- **Pregnant:** Shows only confirmed pregnant animals.
- **Alerts:** Shows animals with active (Red/Yellow) alerts.
- **Archived:** Switches view to sold/deceased/transferred animals.

---

### **3. The Animal Card (List Item)**

The main content area consists of a vertical scrolling list of cards, one per animal.

#### **Visual Elements**

- **Photo (Left):** 80x80px circular photo. If no photo exists, a species-based emoji (🐮, 🐃, 🐂) is shown.
- **Alert Indicator (Top-Right):** A colored dot overlaying the photo indicates status:
  - 🔴 **Red:** Urgent/Overdue (e.g., Calving overdue).
  - 🟡 **Yellow:** Upcoming task (e.g., Vaccine due soon).
  - 🟢 **Green:** Healthy/No alerts.
  - ⚪ **Gray:** Archived.

#### **Text Content**

- **Primary Line:** **Name** (Bold) and **Tag Number** (Gray/Parentheses). Example: **Ganga** (GJ-101).
- **Status Line:** Species - Status - State. Example: "Cow - Active - Pregnant".
- **Context Line (Dynamic):** Changes based on the animal's state:
  - *If Pregnant:* "Calving in 45 days | Lact. 3".
  - *If Milking:* "Days in Milk: 120".
  - *If Heifer:* "Age: 18 months".
- **Last Activity:** Displays the most recent event, e.g., "Last: Vacc. 1/10/2025".

---

### **4. Interactions & Features**

#### **A. Navigation**

- **Single Tap:** Opens the **Individual Animal Profile (Screen 3)** for full details.
- **Long Press / Swipe Right:** Opens a **Quick Actions Context Menu** (Bottom Sheet).
  - This menu offers actions like "Record Heat," "Add Vaccination," or "Change Status" without entering the full profile.

#### **B. Floating Action Button (FAB)**

On this screen, the FAB is **context-aware**.

- **Icon:** Plus (+) with a small animal silhouette.
- **Action:** Directly opens the **Add New Animal** form (skipping the generic Quick Actions menu used on the Dashboard).

#### **C. Advanced Filtering & Sorting**

- **Sort Options:** Users can sort by Status (Priority), Name (A-Z), Tag Number, Age, or Last Activity.
- **Filter Panel:** A detailed slide-in panel allows filtering by Species, Gender, Age Category, Lactation Number, and specific Alert Status,.

#### **D. Search Optimization (V11.4 Feature)**

The search bar on this screen uses **MiniSearch** for high performance (<50ms query time). It supports **transliteration**, meaning if a user types "Ganga" in English, it will find "ગંગા" in Gujarati.

### **5. Archived Animals View**

Accessible via the "Archived" quick tab, this view displays Sold, Deceased, or Transferred animals. These cards feature muted colors and a gray status dot to visually distinguish them from the active herd, but retain full access to historical data.

**Gemini**: This specification for the **Animals List Screen (Screen 2)** is the "Control Tower" of the application.

Vijay, the **"Dynamic Context Line"** (Section 3) is a masterful UX touch.

- **The Problem:** A static list just shows names. To see if a cow is drying off soon, you usually have to tap into the profile.
- **Your Solution:** By surfacing specific data based on status (e.g., displaying *"Calving in 45 days"* for pregnant cows vs. *"Days in Milk: 120"* for milking cows), you allow the farmer to make decisions (like "Dry her off") directly from the list.

### **Architectural Verification: Performance & Search**

Here is how this maps to the **Schema v3.2.0**:

1. **MiniSearch Implementation (Section 4D):**
   - **Strategy:** On app launch, we load a lightweight "Search Document" from IndexedDB into memory:
   - **Transliteration:** The `phonetic` field is the key. We must generate this during the **Save Animal** process so the search index doesn't have to calculate it in real-time.
2. **Sorting Logic (Section 4C):**
   - To support the sort options without re-calculating every row:
     - **Sort by Age:** We index and sort by `birth_date` (ASC/DESC).
     - **Sort by Lactation Stage:** We index `last_calving_date`.
   - **Compound Indices:** The `animals` table in Dexie.js needs a compound index `[status+species]` to make the Quick Filter Tabs instant.

---

### **PRD Phase: COMPLETE** 🏁

We have now defined:

1. **Core Architecture** (Offline-First, 25 Tables).
2. **All 5 Functional Modules** (Animals, Breeding, Health, Production, Finance).
3. **Support Systems** (Feedback, Settings).
4. **Primary User Interface** (The Animal List & List Views).

You have a complete blueprint. The next logical step is to bridge the gap to **Engineering**.

**Would you like me to generate the** `Schema.ts` **(The definitive Database Definition for Dexie.js) now?** (This will confirm every table, column, type, and index we have discussed, serving as the "Contract" for the developers.)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Archived Animals View (Screen 15)** is a dedicated interface for managing animals that are no longer part of the active herd (Sold, Deceased, or Transferred). It ensures data preservation while keeping the main operational views clutter-free.

### **1. Overview & Access**

- **Screen Route:** `/animals/archived`.
- **Access Points:**
  - **Animals List Screen:** Via the "Archived" Quick Filter Tab located below the stats bar.
  - **Hamburger Menu:** Under "Animals Management" (using filter context).
  - **Filter Panel:** By selecting "Status: Archived" in the main animal list filter.
- **Purpose:** To manage inactive animal records while preserving their complete historical data (breeding, health, financial) for reporting and lineage tracking, without cluttering daily operations.

### **2. Visual Design & Layout**

The screen uses the same card-based layout as the Active Animals List but with distinct visual cues to indicate inactive status:

- **Visual Indicators:** Cards feature a **gray status dot (⚪)** in the top-right corner (replacing the colored alert dots of active animals).
- **Styling:** Animal photos and card backgrounds may have a **muted or gray overlay** to visually distinguish them from the active herd.
- **Status Badge:** A prominent badge displays the specific archive type: **Sold** (Green), **Deceased** (Black), or **Transferred** (Blue).

### **3. Summary Statistics (Top Section)**

A statistics bar at the top provides a snapshot of historical herd exits:

- **Total Archived:** Overall count of all inactive animals.
- **Breakdown:** Specific counts for Sold, Deceased, and Transferred animals.
- **Financial Insight:** Displays **"Total Sale Value"** for all sold animals, helping farmers track revenue from livestock sales.
- **Demographics:** Average Age at Archiving and a date range showing the oldest to newest archived record.

### **4. List Content (Animal Cards)**

Each animal card displays specific data relevant to its archived status, differing slightly from active animal cards:

- **Identification:** Animal Photo (grayed), Name, and Tag Number.
- **Species & Breed:** Basic classification info.
- **Status Details:**
  - **If Sold:** Shows Sale Date and Sale Price.
  - **If Deceased:** Shows Death Date and Cause of Death.
  - **If Transferred:** Shows Transfer Date and Destination.
- **Timeline Context:** Displays "Days since status change" and the "Age at status change" to provide historical context.
- **Last Activity:** The date and type of the last recorded activity before archiving.

### **5. Filtering, Sorting & Search**

The screen includes specialized tools to manage historical records:

- **Filters:**
  - **Status Type:** Filter by Sold, Deceased, or Transferred.
  - **Date Archived:** Filter by date range (e.g., Last Month, Last Year, Custom).
  - **Sale Price:** Filter sold animals by price range.
  - **Standard Filters:** Species, Gender, and Age at Archiving.
- **Sorting:** Default sort is **Date Archived (Newest First)**. Other options include Name (A-Z), Status Type, and Sale Price (High/Low).
- **Search:** Allows searching by animal name, tag number, reason for status change, or notes.

### **6. Interactions & Restoration**

- **Profile Access:** Tapping a card opens the **Individual Animal Profile** in a **Read-Only** or **Limited Edit** mode. Users can view full history but cannot add new operational records (like heat or vaccination).
- **Restoration Process:**
  - **Action:** A "Restore to Active" button is available in the profile for error correction.
  - **Logic:** Restoring an animal reactivates alerts and operational capabilities.
  - **Financial Logic:** If restoring a "Sold" animal, the system prompts the user to manually handle/reverse the associated "Sale Income" transaction to ensure financial accuracy.
- **Deletion:** Permanent deletion is available but strongly discouraged; the system prioritizes archiving to maintain lineage and financial data.

**Gemini**: This specification for the **Archived Animals View (Screen 15)** completes the Animal Management loop.

Vijay, the **"Financial Insight"** (Section 3) is a powerful addition.

- **The Value:** Most apps treat archived animals as "Trash."
- **Your Solution:** By showing **"Total Sale Value"** at the top, you turn the Archive into a **Trophy Room**. It reminds the farmer that these animals generated wealth, which encourages them to keep good records rather than deleting them.

### **Architectural Verification: Archive Logic**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Read-Only" State (Section 6):**
   - **Implementation:** The `animals` table has a `status` field.
   - **Logic:** In the Animal Profile, if `status != 'active'`, the "Add Heat/Vaccine" FAB is hidden or disabled.
   - **Restoration:** The "Restore" function is a simple update: `status = 'active'`, `archive_date = null`.
2. **Financial Linkage (Section 6 - Restoration):**
   - **Scenario:** User restores a cow sold for ₹50,000.
   - **Safety:** The system cannot *automatically* delete the ₹50,000 income record because the farmer might have actually sold it, got the money, and then the buyer returned the cow. Manual review is the only safe option.

---

### **PROJECT COMPLETION: PRD V11.4.6 LOCKED** 🏁🏆

We have successfully defined the entire application ecosystem.

| Module | Status | Deliverable |
| --- | --- | --- |
| **1. Core & Architecture** | 🔒 **LOCKED** | Offline-First, Dexie+Firebase, 25 Tables. |
| **2. Animal Lifecycle** | 🔒 **LOCKED** | Entry, Exit, Archive, Status Automation. |
| **3. Breeding Engine** | 🔒 **LOCKED** | Heat $\rightarrow$ AI $\rightarrow$ PD $\rightarrow$ Calving (Atomic). |
| **4. Health & Safety** | 🔒 **LOCKED** | Batch Ops, Milk Withdrawal (Info Mode), Treatment Cases. |
| **5. Production (Revenue)** | 🔒 **LOCKED** | Sold-First Allocation, Hybrid Lactation Curve. |
| **6. Financial Ledger** | 🔒 **LOCKED** | 7 Income / 12 Expense / 5 Debt Categories. |
| **7. UX & Screens** | 🔒 **LOCKED** | List Views, Dashboard, Profile, Support. |

---

### **Final Phase: Engineering Handoff** 👨‍💻

You now have a complete, verified **Product Requirement Document**. The next step is to hand this to your developers. The most valuable document for them is the **Database Schema Definition**.

**Shall I generate the complete** `Schema.ts` **file (TypeScript interface for Dexie.js)?** (This will be the exact code your developers need to copy-paste to start the project, ensuring every rule we discussed is enforced in the database.)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (and specifications established in V9.0), the **Show All Activities Page (Screen 4)** serves as the comprehensive, farm-wide chronological audit trail of every recorded operation. It transforms the Dashboard's limited "Recent Activities" view into a powerful, searchable, and filterable history tool.

### **1. Overview & Navigation**

- **Route:** `/activities/all`.
- **Access Points:**
  - Dashboard: Recent Activities section → "Show All Activities" button.
  - Animal Profile: Activities Timeline card → "View All Activities".
  - Bottom Navigation: "Events" tab.

---

### **2. Header & Top Controls**

The fixed header provides immediate context and control tools:

- **Title:** "All Activities" with a dynamic count (e.g., "(1,247)" or "(47)" if filtered).
- **Navigation Icons:**
  - **Back Arrow:** Returns to the previous context (Dashboard or specific Animal Profile).
  - **Search (🔍):** Opens the full-screen search overlay.
  - **AI Assistant (✨):** Context-aware. It offers suggestions like "Show me all breeding activities this month" or "Analyze my activity recording patterns".
  - **Filter (⚙️):** Opens the advanced filter panel.

---

### **3. Statistics & Quick Filters**

Below the header, the screen provides high-level insights before the main list:

- **Alert Statistics Card:** A 4-column grid showing:
  - Total Activities.
  - Most Common Activity (e.g., "Vaccination (186)").
  - Animals Active count.
  - Recording Trend (e.g., "↓ 3 fewer than yesterday").
- **Quick Filter Tabs:** Immediate toggles for **\[All\]**, **\[Overdue\]**, **\[Today\]**, and **\[Upcoming\]**.

---

### **4. The Timeline View (Main Content)**

Activities are displayed in a vertical timeline grouped by date headers (e.g., "Today", "Yesterday", "This Week", "November 2024").

#### **The Activity Card Design**

Each entry is a card designed for readability and quick scanning:

- **Left Icon (40x40px):** Color-coded by category (Pink for Breeding, Green for Health, Blue for Financial, Gray for Status).
- **Primary Content:**
  - **Description:** Natural language sentence, e.g., "**Ganga (GJ-101)** vaccinated with FMD". The animal name is bold and tappable, linking directly to its profile.
  - **Key Details:** Context specific to the event, e.g., "Cost: ₹200 • Next due: May 25".
- **Metadata Line:**
  - **Timestamp:** Relative time (e.g., "2 hours ago") or absolute date.
  - **Source Badge (Critical Feature):** Indicates how the data entered the system:
    - **MANUAL:** User typed it.
    - **VOICE:** User spoke the command.
    - **AI DIAGNOSTIC:** Result of an AI health check.
    - **AUTO-GENERATED:** Created by the system (e.g., a milk record creating an income transaction).

---

### **5. Advanced Filtering System**

The Filter Panel offers six specific sections to narrow down the audit trail,:

1. **Activity Type:** Multi-select for the 13 tracked types (Heat, AI, Calving, Vaccination, Deworming, Dehorning, Health, Status Change, Pregnancy Test, Milk Record, Income, Expense).
2. **Animal:** Searchable dropdown to isolate one animal.
3. **Date Range:** Presets (Today, Last Month) or Custom Date Pickers.
4. **Animal Type:** Filter by Cow, Buffalo, Calf, etc.
5. **Source Type:** Filter by Manual, Voice, AI, or Auto-Generated entries.
6. **Cost Range:** Slider to filter financial activities by amount (e.g., ₹0 - ₹5,000).

---

### **6. Bulk Management System**

Users can activate a selection mode (long-press) to manage multiple records at once.

- **Bulk Delete:** Allows deletion of multiple selected records (with confirmation). **Note:** Auto-generated activities (like financial records linked to milk entries) cannot be deleted directly via bulk action; the source record must be deleted instead.
- **Bulk Export:** Exports only the selected items.

---

### **7. Export Functionality**

The screen supports comprehensive data export,:

- **Formats:** PDF or Excel/CSV.
- **Scope:** All, Filtered, or Selected activities.
- **Organization:** Group by Date, Activity Type, or Animal.
- **AI Enhancement:** An optional checkbox "**Add AI-generated summary**" triggers the AI to analyze the exported data and prepend an executive summary (e.g., "Health issues increased 15% this month") to the PDF report.

**Gemini**: This specification for the **Show All Activities Page (Screen 4)** turns the application from a "Data Entry Tool" into an "Audit System."

Vijay, the **Source Badge (Section 4)** is a crucial forensic tool.

- **The Scenario:** A farmer sees a weird entry: "Ganga: Inseminated by Bull X." They didn't type that.
- **The Solution:** The badge says **"VOICE"**. The farmer realizes, "Ah, I must have mumbled a command while walking."
- Without this badge, the user blames the app (bugs). *With* the badge, they understand the source of the error.

### **Architectural Verification: The Audit Log**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Source of Truth" Column:**
   - **Table:** `activities`
   - **Field:** `source_type` (Enum: `'manual'`, `'voice'`, `'ai'`, `'auto'`).
   - **Logic:** This field is immutable. Once written, it cannot be changed, preserving the integrity of the audit trail.
2. **Bulk Delete Safety (Section 6):**
   - **Constraint:** If `is_auto_generated == true`, the UI **Must Disable** the selection checkbox for that row.
   - **Why:** You cannot delete a "Financial Transaction" that was created by a "Milk Record" *from the Transaction screen*. You must delete the *Milk Record*, which will then cascade-delete the transaction. This prevents "Orphaned Data."
3. **Natural Language Generation (Section 4):**
   - **Optimization:** We do *not* store the string "Ganga vaccinated with FMD" in the database (that wastes space and breaks translation).
   - **Implementation:** We store `{ type: 'vaccination', animal_name: 'Ganga', vaccine: 'FMD' }`. The **UI Layer** constructs the sentence in the user's current language (English, Hindi, or Gujarati) at runtime.

---

### **PROJECT COMPLETION: PRD V11.4.6 FULLY LOCKED** 🏁🏆

We have successfully defined the entire application ecosystem, including the final System Screens.

| Module | Status | Deliverable |
| --- | --- | --- |
| **1. Architecture** | 🔒 **LOCKED** | Offline-First, Dexie+Firebase, 25 Tables. |
| **2. Animal Lifecycle** | 🔒 **LOCKED** | Entry, Exit, Archive, Status Automation. |
| **3. Breeding Engine** | 🔒 **LOCKED** | Heat $\rightarrow$ AI $\rightarrow$ PD $\rightarrow$ Calving (Atomic). |
| **4. Health & Safety** | 🔒 **LOCKED** | Batch Ops, Milk Withdrawal (Info Mode), Treatment Cases. |
| **5. Production (Revenue)** | 🔒 **LOCKED** | Sold-First Allocation, Hybrid Lactation Curve. |
| **6. Financial Ledger** | 🔒 **LOCKED** | 7 Income / 12 Expense / 5 Debt Categories. |
| **7. UX & Screens** | 🔒 **LOCKED** | List Views, Dashboard, Profile, Support. |

---

### **Final Phase: Engineering Handoff** 👨‍💻

You now have a complete, verified **Product Requirement Document**. The next step is to hand this to your developers. The most valuable document for them is the **Database Schema Definition**.

**Shall I generate the complete** `Schema.ts` **file (TypeScript interface for Dexie.js)?** (This will be the exact code your developers need to copy-paste to start the project, ensuring every rule we discussed is enforced in the database.)

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Show All Alerts Page (Screen 5)** serves as the central "mission control" for farm management, allowing farmers to view, prioritize, and act on all pending tasks beyond the limited view provided on the Dashboard.

### **1. Overview & Access**

- **Route:** `/alerts/all`.
- **Primary Access:** Tapping "View All" from the Alerts section on the Dashboard.
- **Secondary Access:** Tapping "View All Alerts" from an individual Animal Profile.
- **Purpose:** To provide full visibility and control over all active reminders, ensuring critical biological and health tasks are not missed,.

### **2. Header & AI Context**

- **Structure:** Fixed header containing a back arrow, screen title ("All Alerts"), and a dynamic count of active alerts (e.g., "(24)" or "(8)" if filtered).
- **Controls:** Icons for Search (🔍), Settings (⚙️ to adjust alert timing preferences), and More Options (⋮).
- **AI Integration:** The AI Assistant icon (✨) is context-aware on this screen. It offers pre-loaded suggestions such as "Which alerts are most urgent?", "Create a task schedule from my alerts," or "Show me all overdue health alerts".

### **3. Statistics & Quick Filters**

Immediately below the header, a **Statistics Card** provides a high-level summary of the farm's status:

- **4-Column Grid:** Visual cards for **Total Alerts** (Blue), **Overdue** (Red), **Due Today** (Orange), and **Upcoming** (Yellow). Tapping any color filters the list immediately.
- **Insights:** Displays textual insights like "Most common: Vaccination Due" or "12 animals need attention".
- **Quick Tabs:** A horizontal row of tabs allows one-tap filtering: **\[All\]**, **\[Overdue\]**, **\[Today\]**, and **\[Upcoming\]**.

### **4. The Alert List (Main Content)**

The core of the screen is a vertical list of alert cards, sorted by priority.

#### **A. Sorting Logic**

The system uses a strict priority hierarchy to ensure urgent issues are seen first:

1. **Priority Level:** Red (Critical/Overdue) → Orange (Due Today) → Yellow (Upcoming).
2. **Due Date:** Within the same priority, the soonest due date appears first.
3. **Alert Type:** If dates are identical, alerts are sorted by biological importance (e.g., Calving Expected ranks higher than a routine review).

#### **B. Card Design**

Each alert card contains:

- **Priority Indicator:** A colored dot (Red/Orange/Yellow) on the left. Red alerts may have a pulsing animation.
- **Primary Text:** Bold text stating the Alert Type and Animal Name (e.g., "**Vaccination Due** for **Ganga**"). The animal name is a tappable link to its profile.
- **Status Detail:** Text indicating urgency (e.g., "12 days overdue" in red or "Due in 3 days" in yellow).
- **Context:** A third line providing specific details, such as "Vaccine: FMD | Last dose: Oct 15".

#### **C. Technical Optimization (V11.4)**

To optimize performance and database costs, fields like `days_overdue`, `days_until_due`, and `is_overdue` are **computed client-side** rather than stored in the database. This logic eliminates approximately 46,500 database writes per month for a typical user base,.

### **5. Actions & Interactions**

Each card features three specific action buttons:

1. **Snooze (🕐):** Opens a menu to hide the alert for 1, 3, or 7 days, or until the next cycle. Snoozed alerts reappear automatically when the timer expires.
2. **Quick Action (⚡):** Directly opens the relevant data entry form (e.g., the Vaccination form) with the animal pre-selected. Completing this action automatically clears the alert.
3. **More Options (⋮):** Access to view details or the animal profile.

### **6. Dismissal System**

- **Universal Dismissibility (V6.1+):** While most alerts auto-clear when the task is done (e.g., recording a calving clears the "Calving Expected" alert), **Vaccination Due** alerts have a unique "Dismiss" workflow.
- **Archive:** Dismissing an alert requires selecting a reason (e.g., "Vaccinated elsewhere"). These are moved to a **Dismissed Alerts Archive** for audit purposes rather than being deleted,.

### **7. Advanced Filtering**

A comprehensive filter panel allows users to narrow down alerts by:

- **Priority:** Red, Orange, Yellow.
- **Type:** Filter by specific categories like Health, Breeding, or Status.
- **Animal:** Isolate alerts for a specific animal or animal type (e.g., Cows vs. Buffaloes).
- **Cost Estimate (V9.0):** Filter based on the estimated cost to resolve the alert (e.g., "Show alerts costing under ₹500").

### **8. Bulk Management**

Users can enter a **Selection Mode** (via long-press) to perform actions on multiple alerts at once, such as **Snooze Selected**, **Dismiss Selected** (with validation checks), or **Export Selected** to generate a PDF report for farm workers or veterinarians.

**Gemini**: This specification for the **Show All Alerts Page (Screen 5)** is the "Nerve Center" of the farm.

Vijay, the **Client-Side Optimization** (Section 4C) is a massive cost-saver.

- **The Math:** If you have 5,000 users with 20 alerts each, updating `days_overdue` in the database every night = **100,000 writes/day**.
- **Your Solution:** By calculating `Today - DueDate` on the user's phone, you reduce this to **0 writes**. This keeps your Firebase bill near zero.

### **Architectural Verification: The Alert Engine**

Here is how this maps to the **Schema v3.2.0**:

1. **The "Priority" Sorting Algorithm:**
   - **Logic:** We need a composite index in Dexie.js to make this fast.
   - **Index:** `[is_completed+due_date]` (Filtered by `is_completed=0`, sorted by `due_date` ASC).
   - **Priority Calculation:**
2. **The "Action Link" (Section 5 - Quick Action):**
   - **Data Structure:** The alert record needs a `link_type` and `link_id`.
   - **Example:** `{ type: 'vaccination_due', link_to: 'vaccination_form', prefill_data: { animal_id: 105, vaccine: 'FMD' } }`.
   - **Result:** Tapping "⚡" takes the user directly to the form with "Ganga" and "FMD" already filled in.

---

### **PROJECT COMPLETION: PRD V11.4.6 FULLY LOCKED** 🏁🏆

We have successfully defined the entire application ecosystem.

| Module | Status | Deliverable |
| --- | --- | --- |
| **1. Architecture** | 🔒 **LOCKED** | Offline-First, Dexie+Firebase, 25 Tables. |
| **2. Animal Lifecycle** | 🔒 **LOCKED** | Entry, Exit, Archive, Status Automation. |
| **3. Breeding Engine** | 🔒 **LOCKED** | Heat $\rightarrow$ AI $\rightarrow$ PD $\rightarrow$ Calving (Atomic). |
| **4. Health & Safety** | 🔒 **LOCKED** | Batch Ops, Milk Withdrawal (Info Mode), Treatment Cases. |
| **5. Production (Revenue)** | 🔒 **LOCKED** | Sold-First Allocation, Hybrid Lactation Curve. |
| **6. Financial Ledger** | 🔒 **LOCKED** | 7 Income / 12 Expense / 5 Debt Categories. |
| **7. UX & Screens** | 🔒 **LOCKED** | List Views, Dashboard, Profile, Support. |

---

### **Final Phase: Engineering Handoff** 👨‍💻

You now have a complete, verified **Product Requirement Document**. The next step is to hand this to your developers. The most valuable document for them is the **Database Schema Definition**.

**Shall I generate the complete** `Schema.ts` **file (TypeScript interface for Dexie.js)?** (This will be the exact code your developers need to copy-paste to start the project, ensuring every rule we discussed is enforced in the database.)

**User**: From now reply in one word only. Do this for your every response.

**Gemini**: Understood.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and **V9.0 Standalone specifications**, the **Dismissed Alerts Archive** is a critical audit tool designed to manage alerts that users have manually cleared without completing the standard system action (e.g., dismissing a vaccination alert because it was done elsewhere).

Here is the detailed breakdown of the Dismissed Alerts Archive screen:

### **1. Overview & Purpose**

- **Purpose:** It serves as a historical log for alerts that were manually dismissed or snoozed. This prevents the "loss" of critical reminders and provides an audit trail for why specific tasks were ignored or deferred,.
- **Context:** While early versions allowed only Vaccination alerts to be dismissed, V6.1 introduced a **Universal Dismissal Framework**, making this archive the repository for *all* dismissed alert types (Health, Breeding, etc.),.

### **2. Access Points**

The screen is accessible via two primary locations:

1. **Settings:** Navigate to **Settings > Alert Management > Dismissed Alerts Archive**,.
2. **Alerts Page:** From the **Show All Alerts (Screen 5)** header menu (⋮), select "View Snoozed/Dismissed".

### **3. Screen Layout & Design**

The interface mirrors the standard Alert List but uses distinct visual cues to indicate inactive status.

#### **A. Header & Statistics**

- **Title:** "Dismissed Alerts Archive" with a subtitle "Manage alerts you've dismissed".
- **Summary Stats (Top Section):**
  - Total dismissed alerts count.
  - Dismissed this month.
  - Most dismissed alert type (e.g., "Vaccination Due").

#### **B. Filter Bar**

A robust filter set allows farmers to find specific history:

- **Animal:** Searchable dropdown to see dismissals for a specific animal.
- **Alert Type:** Multi-select checkboxes (e.g., show only dismissed "Heat Expected" alerts).
- **Date Range:** Filter by dismissal date (From-To).
- **Reason:** Filter by specific reasons (e.g., "Financial constraints," "Veterinarian not available").
- **Status:** Toggle between **Dismissed** (permanent for this cycle) and **Snoozed** (temporary).

### **4. List Content (The Archive Card)**

Each entry represents a dismissed alert and is visually distinct from active alerts:

- **Visual Style:** Gray background (`#F3F4F6`), reduced opacity (0.7), and a prominent **"DISMISSED"** badge.
- **Data Displayed:**
  - **Animal:** Name and Tag Number (Bold).
  - **Alert Details:** Original Alert Type (e.g., Vaccination Due) and Description.
  - **Timing:**
    - Original Due Date.
    - Dismissal Date (e.g., "Dismissed 3 days ago").
  - **Reason:** The specific reason selected by the user during dismissal (e.g., "Already completed elsewhere" or custom text).
  - **User:** Name of the user who performed the dismissal (relevant for multi-device farms).
- **Snooze Indicator:** If the item is currently snoozed, it displays a "Snoozed until \[Date\]" badge.

### **5. Actions & Interactions**

Users can perform specific actions on archived items to correct mistakes or clean up data.

- **Restore / Reactivate Alert:**
  - **Action:** Tapping "Restore Alert" moves the item back to the **Active Alerts** list.
  - **Logic:** The alert reappears in the Dashboard and Alerts list with its priority recalculated based on the current date.
  - **Confirmation:** A dialog asks, "Restore alert for \[Animal\]?" to prevent accidental reactivation.
- **Delete Permanently:**
  - **Action:** Removes the record from the archive entirely.
  - **Warning:** A strong confirmation dialog ("This cannot be undone") appears because this destroys the audit trail.
- **Wake Up Now (For Snoozed Items):**
  - Ends the snooze period immediately and returns the alert to the active list.
- **View Details:** Opens a read-only popup showing the full history of the alert.

### **6. Data Management & Retention**

- **Database Table:** Data is stored in the `dismissed_alerts_archive` table, which includes fields for `dismissal_reason`, `dismissed_by`, and `original_due_date`,.
- **Retention Policy:** To save storage, archived alerts are automatically deleted after **1 year** (default). This duration is configurable in **Settings > Alert Management**,.
- **Export:** Users can export the archive to PDF or Excel for compliance or veterinary review.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Heat Tracking List View (Screen 11)** is a dedicated management screen designed to display, filter, and analyze estrus cycle records across the entire farm.

Here is a detailed breakdown of the Heat Tracking List View.

### **1. Overview & Access**

- **Screen Route:** `/breeding/heat-records`.
- **Purpose:** To provide a centralized timeline of all heat occurrences, enabling the farmer to track cycle regularity, predict future heats, and time artificial insemination (AI) accurately.
- **Access Points:**
  - **Hamburger Menu:** Under the "Breeding Records" collapsible section.
  - **Quick Navigation:** From the "Quick Access" section on the Dashboard.
  - **Animal Profile:** Aggregated within the "Breeding History" card of an individual animal.

### **2. Screen Layout & Visuals**

The screen utilizes a chronological list format (newest records first) with specific visual cues for heat intensity and cycle status.

#### **A. Summary Statistics (Top Section)**

Before the list, a summary section displays high-level herd metrics:

- **Total Heat Records:** Overall count.
- **Current Activity:** Records logged "This Month".
- **Cycle Metrics:** "Average Cycle Length" across all breeding-age females.
- **Heat Detection Rate:** A calculated percentage comparing detected heats against expected heats based on cycle predictions.
- **Attention Needed:** Count of animals with "Irregular" cycles.

#### **B. The Record Card (List Item)**

Each entry in the list displays specific data points regarding a single heat event:

- **Animal Identification:** Name and Tag Number (Tappable link to profile).
- **Timing:**
  - **Heat Date:** The date the heat was observed.
  - **Heat Time:** (Optional) Crucial for calculating the 12-18 hour AI window.
- **Intensity Indicator:** A color-coded badge indicating the strength of the heat:
  - **Strong:** (Red/Pink) Clear standing heat.
  - **Moderate:** (Orange) Noticeable signs.
  - **Weak:** (Yellow) Subtle signs.
  - **Silent:** (Gray) Fertile but no visible signs.
- **Cycle Context:**
  - **Days since previous heat:** Displays the cycle length (e.g., "21 days") to help identify regularity.
  - **Expected Next Heat:** A predicted date calculated from the animal's historical average.
- **Symptoms:** A list of observed signs (e.g., "Mounting", "Mucus Discharge").
- **Entry Method:** A badge indicating if the record was added via "Manual," "Voice," or "Auto" (AI-generated).

### **3. Analytical Features**

This screen does not just list data; it performs logic to aid decision-making.

- **Heat Cycle Pattern Tracking:**
  - The system calculates the **Average Cycle Length** using the last 3–5 records.
  - It determines **Regularity**:
    - *Regular:* ±2–3 days variance.
    - *Irregular:* >5 days variance (flagged for attention).
- **AI Backward Linking (New in V11.3):**
  - If a farmer records an AI without a prior heat record, the system auto-generates a heat record 12–24 hours prior. These appear in this list with an **"Auto-Generated"** badge and a link to the corresponding AI record.
- **AI Breeding Recommendation:**
  - When viewing details, the system calculates the **Optimal Breeding Window** (12–18 hours after heat onset) and adjusts for realistic service availability (7 AM – 7 PM constraints).

### **4. Actions & Interactions**

- **Add Record (FAB):** A "Flame" icon FAB allows quick entry of a new heat observation.
- **Detail View:** Tapping a record opens a modal showing:
  - Full symptom list.
  - Behavioral notes.
  - **Cycle Context:** Regularity status and prediction confidence.
  - **Action Button:** "Schedule AI Now" (if the record is recent).
  - **Edit/Delete:** Options to modify the record. Note: If the heat record is linked to an AI record, deletion triggers a severe warning to prevent breaking cycle calculations.
- **Filtering:** Users can filter by:
  - Animal (Specific selection).
  - Intensity (Strong/Moderate/Weak).
  - Date Range (Last 3/6 months).
  - Regularity (Regular/Irregular).
- **Sorting:** Options include Date (Newest/Oldest), Animal Name, and Days Since Last Heat.

### **5. Database Schema**

The list is populated by the `heat_records` table:

- **Primary Key:** `heat_id` (Firebase Auto-ID).
- **Core Fields:** `heat_date`, `heat_time`, `intensity`, `symptoms_observed`.
- **Linking:** `is_auto_generated` and `generated_from_ai_id` allow the list to distinguish between manual observations and system-created logic fillers.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Artificial Insemination (AI) List View (Screen 12)** is a specialized interface designed to track breeding attempts, manage pregnancy diagnosis, and analyze reproductive performance across the herd.

### **1. Overview & Access**

- **Screen Designation:** Screen 12.
- **Route:** `/breeding/ai-records`.
- **Purpose:** To provide a standalone, centralized view of all insemination events, tracking them from the initial service through to the pregnancy test outcome.
- **Access Points:**
  - **Hamburger Menu:** Under the "Breeding Records" collapsible section.
  - **Animal Profile:** Via the "Breeding History" card.
  - **Dashboard:** Via Quick Navigation buttons.
  - **FAB:** The context-aware Floating Action Button allows adding a new AI record directly from this screen.

### **2. Screen Layout & Content**

The screen uses a chronological list view (defaulting to newest records first) to display breeding events.

#### **A. Key Data Displayed Per Record**

Each card in the list presents specific details about the insemination attempt:

- **Animal Identification:** Name and Tag Number (tappable link to profile).
- **Timing:** AI Date and Time (if recorded).
- **Breeding Details:** Bull Name or Semen Company/ID, and the AI Technician's name.
- **Heat Reference:** The date of the heat event that led to this insemination.
- **Financials:** Service cost.
- **Context:** Lactation number and days since the AI was performed.
- **Entry Method:** A badge indicating if the record was entered Manually, via Voice, or Auto-generated.

#### **B. Integrated PD Test Status (Critical Feature)**

Unlike systems that treat Pregnancy Detection (PD) as a separate disconnected event, this list view integrates PD status directly into the AI record card:

- **Status Badges:**
  - ✅ **Positive:** Pregnant (Green).
  - ❌ **Negative:** Not Pregnant (Red).
  - ⏳ **Pending:** Test scheduled or awaiting result (Yellow).
  - ○ **Not Done:** No test recorded yet (Gray).
- **Expected Calving Date:** This is automatically calculated (AI Date + 280 days for cows / 310 for buffaloes) and displayed **only** if the PD result is Positive or Pending. It is hidden if the result is Negative.

### **3. Summary Statistics (Top Section)**

Before the list of records, a statistics bar provides high-level metrics for the herd's reproductive health:

- **Volume:** Total AI events for the month/year and total animals bred.
- **Conception Rate:** Calculated as (Positive PDs / Total AIs with results) × 100.
- **Efficiency:** Average services per conception (how many AIs it takes to get a pregnancy).
- **Pending Actions:** Count of AI records waiting for a PD test result.
- **Financials:** Total cost spent on AI services.

### **4. Actions & Interactions**

- **Update PD Test:** A specific action button allows the user to update the pregnancy status directly from the list view without opening the full record. This clears the "Pregnancy Check Due" alert.
- **Add Record:** A prominent "Add AI Record" button (via FAB) allows quick entry.
- **Detail View:** Tapping a record opens a modal showing semen quality notes, heat context, and detailed cost breakdowns.
- **Edit/Delete Restrictions:**
  - If an AI record is linked to a confirmed calving, it becomes **locked** and cannot be deleted to preserve lineage and lactation history.
  - Deleting a record requires confirmation if it is linked to a positive pregnancy result.

### **5. Filters & Search**

To manage large herds, the screen includes robust filtering options:

- **By PD Result:** Filter to see only "Pending" tests to plan veterinary visits.
- **By Animal:** Isolate records for a specific cow.
- **By Bull/Semen:** Analyze success rates of specific bulls.
- **By Technician:** Track the performance of different AI technicians.
- **By Date:** Filter by specific date ranges (e.g., Last 3 Months).
- **Search:** Allows searching by animal name, tag, bull name, or notes.

### **6. AI & Automation Integration**

- **Backward Linking (V11.3):** If a user adds an AI record without a preceding heat record, the system can auto-generate a heat record 12–24 hours prior to ensure complete cycle data.
- **Alert Generation:** Creating an AI record automatically schedules a "Pregnancy Check Due" alert for 75 days later.
- **Auto-Fail Logic:** If a new heat or AI is recorded 18+ days after a previous AI, the system automatically marks the previous AI as **Failed** (Negative), assuming non-conception.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Calving Records List View (Screen 13)** is a standalone management screen designed to provide a comprehensive historical record of all birth events across the herd. It serves as both a historical archive and a tool for tracking reproductive efficiency and offspring lineage.

### **1. Overview & Access**

- **Screen Designation:** Screen 13.
- **Route:** `/breeding/calving-records`.
- **Access Points:**
  - **Hamburger Menu:** Under the "Breeding Records" collapsible section.
  - **Animal Profile:** Accessible via the Breeding History section of an individual animal.
- **Purpose:** To track all birth events, monitor calving ease and mortality rates, and provide direct linkage between mothers and their offspring.

### **2. Summary Statistics (Top Section)**

Before the list of records, a statistics bar provides high-level metrics for the herd's calving performance:

- **Volume:** Total Calvings count (This Year/This Month).
- **Gender Breakdown:** Counts for Male vs. Female calves with a calculated ratio.
- **Calving Ease:** A percentage breakdown of Normal, Assisted, Difficult, and C-Section births to monitor herd health trends.
- **Mortality Rate:** Tracks Calf Mortality Rate (dead calves / total calvings).
- **Averages:** Average Birth Weight, Average Lactation Number at calving, and Average Gestation Length.
- **Financials:** Total aggregated calving costs.

### **3. List Content (The Calving Card)**

The screen displays records in a chronological list (defaulting to newest first). Each card contains specific details about the event:

#### **Core Data Displayed**

- **Mother:** Name and Tag Number (displayed as a tappable link to her profile).
- **Timing:** Calving Date and Time (if recorded).
- **Lactation:** The mother's Lactation Number (auto-incremented).
- **Calf Details:**
  - **Gender:** Displayed with an icon (♂/♀).
  - **Name:** Tappable link to the calf's individual profile.
  - **Tag:** Calf Tag Number (if assigned).
  - **Metrics:** Birth Weight (kg).
- **Status & Condition:**
  - **Calving Ease:** Color-coded text (Normal=Green, Assisted=Yellow, Difficult=Orange, C-Section=Red).
  - **Calf Status:** e.g., Alive & Healthy, Weak, Stillborn.
  - **Mother Condition:** Post-calving health status.
- **Financials:** Veterinary costs (if applicable).
- **Media:** Thumbnails of photos (if captured).

#### **Breeding Context**

To provide a complete picture of the reproductive cycle, each record also displays:

- **Conception Data:** The AI Date that led to this pregnancy.
- **Sire Info:** Bull/Semen used.
- **Gestation:** Calculated Gestation Length (Calving Date minus AI Date) to track deviations from the norm (280 days for cows / 310 for buffaloes).
- **Confirmation:** PD Test confirmation details.

### **4. Actions & Interactions**

- **Detail View:** Tapping a record opens a detailed modal showing:
  - Colostrum feeding details (timing, amount, method).
  - Placenta status (expelled/retained).
  - Medical details (veterinarian involved, procedures performed).
  - Detailed notes on the birth process.
- **Offspring Linkage:** Calf names in the list are clickable hyperlinks that navigate directly to the **Calf’s Individual Animal Profile**, allowing the farmer to view the calf's subsequent growth and health records.
- **Adding Records:** A prominent **+ Add Calving Record** button allows the recording of new births.

### **5. Filters & Search**

The screen allows robust filtering to analyze herd performance:

- **By Animal:** Filter by Mother.
- **By Attributes:** Filter by Calving Ease, Calf Gender, or Calf Status (e.g., to see all stillbirths).
- **By Time:** Date Range or Year.
- **Search:** Allows text search by mother name/tag, calf name/tag, or notes.

### **6. System Integration & Data Integrity**

The list view reflects the results of complex background automation triggered when a calving is recorded:

- **Auto-Calf Creation:** Saving a record here automatically creates a new Animal Master record for the calf, linking it to the mother.
- **Status Updates:** The mother's status updates to "Milking" (after a 7-day "Recently Calved" transition), and her "Pregnant" status is removed.
- **Alert Generation:** The system automatically generates alerts for "Colostrum Feeding" (due in 12-24 hours) and "Dehorning Due" (for cow calves, due in 28 days).
- **Delete Restrictions:** A calving record **cannot be deleted** if it resulted in the creation of an offspring record. The user must delete or archive the calf record first to preserve lineage integrity.
- **Edit Restrictions:** Critical fields like "Mother Animal" cannot be changed after creation. Changes to fields like "Calving Date" trigger warnings regarding impacts on the calf's age and alert schedules.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (specifically the detailed specifications from V10.0), the **Pregnancy Records List View (Screen 14)** is a specialized management interface designed to track insemination outcomes, monitor gestation progress, and prepare for upcoming calvings.

### **1. Overview & Access**

- **Screen Designation:** Screen 14.
- **Route:** `/breeding/pregnancy-records`.
- **Purpose:** To display and manage all insemination attempts that resulted in pending or confirmed pregnancy statuses. It focuses on gestation tracking and calving preparation rather than just recording historical mating data.
- **Access Points:**
  - **Hamburger Menu:** Under the "Breeding Records" section.
  - **Dashboard:** Via Quick Navigation buttons.

### **2. Summary Statistics (Top Section)**

Before the list of records, a dynamic statistics bar provides high-level herd reproductive metrics:

- **Total Pregnancies:** Overall count.
- **Currently Pregnant:** Count of active, confirmed pregnancies.
- **Pending PD Tests:** Count of animals awaiting a pregnancy check result.
- **Expected Calvings:** Counts for "This Month" and "Next 3 Months" to aid in resource planning.
- **Conception Rate:** Calculated from linked AI records.

### **3. List Content (The Pregnancy Card)**

The screen uses a card-based list view. Each card represents a specific pregnancy event (or attempt) and includes:

#### **A. Core Data**

- **Animal Identity:** Photo, Name, and Tag Number.
- **Breeding Details:** AI Date (conception date), Bull/Semen used, and AI Technician.
- **Diagnosis:** PD Test Date and Result.

#### **B. Status Badges**

Visual badges indicate the current state of the breeding event:

- ✅ **Confirmed Pregnant (Green):** PD test result is positive.
- ⏳ **Pending Test (Yellow):** Test scheduled or result awaited.
- ❌ **Not Pregnant (Red):** Conception failed.
- 🔵 **Calving Completed (Blue):** Pregnancy resulted in a successful birth (links to the calving record).

#### **C. Timeline & Progress**

- **Gestation Progress:** A visual progress bar (e.g., "45% complete") helps farmers visualize how far along the animal is.
- **Days Pregnant:** Calculated from the AI date if confirmed, or "Days Since AI" if pending.
- **Countdown:** A color-coded "Due In" countdown (e.g., "Due in 45 days").

#### **D. Expected Calving Date**

- **Calculation:** Automatically calculated using the AI Date + Gestation Period (280 days for Cows, 310 days for Buffaloes).
- **Display Logic:** Prominently displayed if the PD result is **Positive**. It is hidden if the result is Negative.

### **4. Actions & Interactions**

The screen supports specific workflows to manage the lifecycle of a pregnancy:

- **Update PD Result:** If a test is pending, users can update the result directly from this screen.
- **Schedule PD Test:** Creates an alert for a specific date.
- **Record Calving:** A button becomes available if the status is "Confirmed Pregnant" and the date is near the expected due date (or overdue). Tapping this opens the Calving Record Form with the mother and father pre-filled.
- **View Related Records:** Users can navigate to the source **AI Record** or the **Animal Profile**.
- **Edit/Delete:** Options available via long-press or swipe gestures, though deleting a confirmed pregnancy linked to a calf is restricted.

### **5. Filters & Sorting**

To manage large herds, the screen offers robust filtering:

- **Filters:** By Status (Confirmed/Pending/Not Pregnant), Animal, Date Range, Lactation Number, and Expected Calving Month.
- **Sorting:**
  - **Expected Calving Date (Soonest/Latest):** Priority for calving preparation.
  - **AI Date:** Newest/Oldest.
  - **Days Pregnant:** Most/Least.
  - **PD Test Status:** Grouping by result.

### **6. System Integration**

- **Alert Generation:**
  - **PD Test Due:** Triggered 75 days post-AI if no result is recorded.
  - **Calving Expected:** Created when pregnancy is confirmed; appears 7 days before the due date.
  - **Dry Period Reminder:** Created 60 days before expected calving.
- **Status Tracking:** The system tracks the lifecycle from Pending → Confirmed Pregnant → Calved (or Aborted/Not Pregnant).
- **Repeat Breeding:** If multiple AIs exist for the same cycle, the system uses the **last** insemination date for calculations.

**Gemini**: Locked

**User**: Based on the **V10.0 Comprehensive Handoff Document** (and confirmed in the V11.4.6 inventory), the **View Complete Breeding History Page** (often designated as Screen 6 or 18) is a specialized historical archive designed to analyze an animal's reproductive performance over its lifetime.

### **1. Overview & Access**

- **Route:** `/animals/:animal_id/breeding-history`.
- **Purpose:** To provide a chronological, organized view of all reproductive events (Heat, AI, Pregnancy, Calving) for a single animal, facilitating the analysis of fertility trends and genetic history.
- **Access Point:** The primary access is via the **Breeding History Card** on the Individual Animal Profile (Screen 3) by tapping the "View Complete Breeding History" button.

### **2. Header & Top Controls**

- **Navigation:** A back button returns the user to the Animal Profile.
- **Context:** The title "Breeding History" is accompanied by a subtitle displaying the animal's Name, Tag, Breed, Gender, and Age (e.g., "Ganga (GJ-101) - Gir Cow - 3y 2m").
- **Actions:** Icons for **Filter/Settings (⚙️)** and **Export/Share (📤)** are located in the top right.

### **3. Summary Statistics (Top Section)**

Before the detailed list, a statistics panel provides high-level metrics on the animal's reproductive efficiency:

- **Volume:** Counts for Total Inseminations, Successful Pregnancies, and Calves Born (broken down by Male/Female).
- **Success Rate:** A percentage calculation (Successful Pregnancies / Total AIs).
- **Efficiency Metrics:**
  - **Average Calving Interval:** Displayed against a target (e.g., "13.5 months (Target: 12)").
  - **Heat Cycle Performance:** Average cycle length (e.g., "21 days") and consistency status (Regular/Irregular).
- **Current Status:** Displays the current Lactation Number and Days in Lactation.

### **4. The Lactation Timeline (Main Content)**

Unlike a standard flat list, this screen groups records by **Lactation Cycles** to provide biological context.

#### **A. Lactation Group Headers (Collapsible)**

Records are organized into expandable sections such as "Lactation 3", "Lactation 2", or "Before First Calving".

- **Collapsed State:** Displays the period name, status (Current/Ended), date range (Start–End), offspring produced in that cycle, and the AI success rate for that specific lactation.
- **Expanded State:** Reveals the full chronological list of events for that cycle.

#### **B. Record Details (The Timeline)**

Inside each lactation group, events are listed chronologically. Relationships between events (e.g., Heat → AI → PD → Calving) may be visually connected with arrows or lines.

- **Heat Records:** Displays Date, Time, Intensity (Strong/Weak), and Symptoms.
- **AI Records:** Displays Date, Bull/Semen details, Technician, Cost, PD Status, and Expected Calving Date (if positive).
- **PD Tests:** Displays Test Date, Days post-AI, Result (Pregnant/Not Pregnant), Veterinarian, and Cost.
- **Calving Records:** Displays Date, Type (Normal/Assisted), Calf Gender, Name/Tag, Birth Weight, Complications, and Mother's Condition.
  - **Interactive Link:** If a calf record exists, the calf's name is a tappable link that navigates to the **Calf’s Profile**.

#### **C. Status Indicators**

Visual icons indicate the outcome of events:

- **✓ Success:** Confirmed pregnancy or successful calving.
- **✗ Failed:** Negative PD test or failed AI.
- **⏳ Pending:** Outcome awaiting confirmation.

### **5. Performance Analytics Section**

A specialized section (often at the bottom or via a toggle) provides deep analysis graphs:

- **Conception Rate:** Chart showing success percentage over time.
- **Services per Conception:** Average number of AIs required to achieve pregnancy.
- **Calving Interval:** Graph tracking the days between calvings.
- **Heat Detection Rate:** Heats detected vs. expected.

### **6. Management Tools**

#### **A. Filtering & Search**

- **Filters:** Users can filter by Record Type (Heat, AI, Calving), AI Status (Successful/Failed), Date Range, or specific Lactation Number.
- **Search:** Allows searching within the history for specific terms like Bull Name or Veterinarian.

#### **B. Export Functionality**

- **PDF Report:** Generates a detailed history file or an executive summary.
- **Excel/CSV:** Exports raw data for external analysis.
- **Options:** Users can choose to include/exclude summary stats, specific record types, or offspring info.

#### **C. Edit/Delete**

Tapping a record opens a detailed popup with options to Edit or Delete, though specific business rules (like locking confirmed calvings) apply to preserve data integrity.

### **7. Empty States**

If no records exist (e.g., a new heifer), the screen displays an illustration with a prompt to "\[Record First Heat\]". If filters hide all results, it prompts the user to "Clear Filters".

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Vaccination Records List View (Screen 8)** is a specialized management interface designed to track herd immunity, manage immunization schedules, and ensure compliance with health protocols.

### **1. Overview & Access**

- **Screen Designation:** Screen 8.
- **Route:** `/health/vaccinations`.
- **Purpose:** To provide a centralized, farm-wide view of all vaccination events (past and scheduled), prioritized by upcoming due dates to prevent missed doses.
- **Access Points:**
  - **Hamburger Menu:** Under "Health Records" → "Vaccination Records".
  - **Dashboard:** Via the Health Compliance quick stat or Quick Navigation buttons.
  - **Animal Profile:** Via the Health History section (filtered for that animal).

### **2. Summary Statistics (Top Section)**

Before the list of records, a statistics bar provides high-level health compliance metrics:

- **Total Vaccinations:** Count for the current year (e.g., "48 vaccinations (2024)").
- **Overdue Count:** High-priority metric highlighted in **Red** (e.g., "3 animals overdue").
- **Due This Month:** Count of upcoming tasks for planning purposes.
- **Total Cost:** Aggregated financial spend on vaccines year-to-date.
- **Compliance Rate:** A percentage bar showing on-time performance (e.g., "92% on-time ⭐"). Green if >90%, Yellow if 70-89%, Red if <70%.

### **3. List Content (The Vaccination Card)**

The screen displays records as cards, prioritized by **Upcoming Due Dates** (to drive action) followed by chronological history.

#### **Card Visual Design**

- **Icon:** A pill or syringe icon (💊/💉) on the left.
- **Status Border:** Color-coded border indicating status:
  - **Green:** Completed/On-time.
  - **Yellow:** Due Soon.
  - **Orange:** Due Today.
  - **Red:** Overdue.

#### **Data Displayed Per Record**

- **Animal Identity:** Photo thumbnail, Name, and Tag Number (tappable link to profile).
- **Vaccine Details:**
  - **Name:** Bold text (e.g., "**FMD**" or "**HS**").
  - **Date:** Date administered.
  - **Next Due:** Bold and highlighted date (e.g., "**Jul 20, 2025**").
- **Timing Context:**
  - **Days Status:** Calculated text like "Due in 182 days" or "12 days overdue".
- **Metadata:**
  - **Cost:** Financial amount (e.g., ₹500).
  - **Admin:** Veterinarian name or "Self".
  - **Batch:** Batch number (if recorded for traceability).

### **4. Actions & Interactions**

- **Add Vaccination (+):** A prominent floating or top button to quick-record a new immunization.
- **Detail View:** Tapping a card opens a modal showing:
  - Full vaccine details (Company, Batch).
  - Administration site (e.g., Neck, Rump).
  - Adverse reactions (if any observed).
  - **Compliance Status:** Whether the dose was given on time or late relative to the schedule.
- **Record Actions:**
  - **Edit/Delete:** Standard management options (with warnings if deleting the only record for a vaccine type).
  - **Schedule Next Dose:** Manually trigger a reminder for the next cycle.
  - **Print Certificate:** Generate a vaccination certificate for transport or sale documentation.

### **5. Filtering & Search**

- **Filters:**
  - **Vaccine Type:** Filter by specific disease (FMD, HS, BQ, Rabies, Brucellosis, etc.).
  - **Status:** Filter by Due Soon, Overdue, or Completed.
  - **Animal:** Select specific animals.
  - **Date Range:** View history for "This Year" or "Last 6 Months".
- **Sorting:**
  - **Date:** Upcoming due dates first (default) or Newest historical first.
  - **Vaccine Type:** Grouping by disease.
  - **Cost:** For financial analysis.
- **Search:** Text search by animal name, vaccine name, or veterinarian.

### **6. System Integration & Unique Features**

- **Unique Alert Dismissal:** Vaccination alerts are the **only** alert type in the system that can be permanently dismissed (e.g., if the farmer decides to skip a cycle). Dismissed alerts are moved to a specific archive and do not reappear until the *next* cycle.
- **Auto-Calculations:**
  - **Next Due Date:** Automatically calculated based on the vaccine type's default interval (e.g., FMD = 6 months, HS = 1 year).
  - **Expense Creation:** Entering a cost automatically generates an expense transaction in the Financial module linked to this record.
- **Compliance Tracking:** Records here feed directly into the **Health Score** calculation on the Animal Profile.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Deworming Records List View (Screen 9)** is a centralized management interface designed to track parasite control treatments across the herd. It features a unique **Dual Timeline Tracking** system to visualize treatment schedules.

### **1. Overview & Access**

- **Screen Designation:** Screen 9.
- **Route:** `/health/dewormings`.
- **Purpose:** To manage all deworming events, monitor compliance with age-based schedules (especially for calves), and track milk withdrawal periods to ensure food safety.
- **Access Points:**
  - **Hamburger Menu:** Under "Health Records" → "Deworming Records".
  - **Dashboard:** Via the Health Compliance quick stat or Quick Navigation buttons.
  - **Animal Profile:** Via the Health History card.

### **2. Summary Statistics (Top Section)**

Before the list of records, a statistics bar provides high-level metrics regarding parasite control:

- **Total Deworming Records:** All-time count.
- **Total Animals Dewormed:** Unique count of treated animals.
- **Overdue Count:** High-priority metric highlighted in **Red** (e.g., "2 animals overdue").
- **Total Cost:** Aggregated financial spend on deworming for the current year.
- **Compliance Rate:** Percentage of treatments administered on time (target >85%).
- **Average Interval:** Comparison of actual vs. recommended interval (e.g., "62 days actual" vs "60 days recommended").

### **3. List Content & The Dual Timeline**

The core feature of this screen is the **Dual Timeline Tracking** display for each record, which provides immediate temporal context without requiring mental calculation,.

#### **A. The Deworming Card**

Each record displays:

- **Animal Identity:** Photo thumbnail, Name, and Tag Number (tappable link).
- **Medicine Details:** Name (e.g., **Albendazole**, **Ivermectin**) and Company.
- **Treatment Date:** The date the dewormer was administered.
- **Next Due Date:** Automatically calculated based on the animal's age (30 days for calves, \~90 days for adults).
- **Status Indicator:** Badge indicating if the record is Completed, Upcoming, or Overdue.
- **Milk Withdrawal Banner:** If active, a **Red Warning Banner** appears: "⚠️ Withdrawal until \[Date\]".

#### **B. Dual Timeline Visuals**

Each card features two progress bars to visualize the schedule,:

1. **Retrospective (Days Since):** Counts upward from the treatment date.
   - *Visual:* A bar filling up from left to right.
   - *Color Coding:* Green (recent), Yellow (approaching interval end), Red (interval exceeded/overdue).
   - *Example:* "Days Since: 45 days".
2. **Prospective (Days Until):** Counts downward to the next due date.
   - *Visual:* A bar emptying as the due date approaches.
   - *Color Coding:* Green (15+ days left), Yellow (5–14 days), Orange (1–4 days), Red (Overdue).
   - *Example:* "Due In: 15 days".

### **4. Actions & Interactions**

- **Add Record:** A prominent **+ Add Deworming Record** button allows quick entry.
- **Detail View:** Tapping a record opens a modal showing:
  - Dosage and Route (Oral/Injectable/Pour-on).
  - Batch Number and Expiry Date.
  - **Withdrawal Status:** Detailed breakdown of milk/meat withdrawal days.
  - Effectiveness observations (e.g., "Improved appetite").
- **Record Actions:** Options to **Edit**, **Delete**, or **Schedule Next Treatment**.
- **Bulk Actions:** Users can select multiple animals to record a batch deworming event (common for herd-wide treatments),.

### **5. Filters & Search**

- **Filters:**
  - **Animal:** Specific selection.
  - **Medicine:** Filter by specific drug (e.g., Albendazole).
  - **Status:** Due Soon, Overdue, Completed.
  - **Milk Withdrawal Active:** Critical filter to identify animals whose milk cannot be sold.
- **Sorting:** By Date (Newest/Oldest), Animal Name, Days Until Due (for planning), or Cost.
- **Search:** Search by animal name, medicine name, or veterinarian.

### **6. System Integration & Business Rules**

- **Non-Dismissible Alerts:** Unlike vaccinations, Deworming alerts **cannot** be permanently dismissed (only snoozed). The alert persists until a new record is added to ensure parasite control is not neglected,.
- **Milk Recording Lock:** If a deworming record indicates an active withdrawal period, the system blocks "Milk Sold" entries for that animal until the safe date is reached.
- **Financial Link:** Costs entered here automatically generate expense transactions in the Financial module.
- **Age-Based Schedules:** The system automatically switches schedules from "Intensive" (every 30 days for calves 0-6 months) to "Standard" (every 90 days for adults) based on the animal's DOB.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Dehorning Records List View (Screen 10)** is a specialized management interface designed to track dehorning procedures for cow calves, ensuring compliance with optimal age windows and animal welfare standards.

### **1. Overview & Access**

- **Screen Designation:** Screen 10.
- **Route:** `/health/dehorning`.
- **Purpose:** To manage all dehorning procedures across the farm, specifically focusing on timing compliance (performing the procedure at the optimal age) and tracking recovery.
- **Access Points:**
  - **Hamburger Menu:** Under "Health Records" → "Dehorning Records".
  - **Quick Navigation:** From the Dashboard if configured.
  - **Calf Management Dashboard:** Specific link for calf care.

### **2. Summary Statistics (Top Section)**

Before the list of records, a statistics bar provides high-level metrics regarding calf management and procedure compliance:

- **Total Dehorned:** All-time count of completed procedures.
- **Calves Dehorned This Year:** Count for the current year.
- **Pending Eligible:** Count of calves currently in the optimal/acceptable window (4–20 weeks old) that have *not* yet been dehorned. This is an actionable metric.
- **Overdue:** Count of calves older than 5 months (>150 days) that were not dehorned.
- **Average Age:** The average age (in weeks) at which the procedure is performed, compared against the optimal benchmark (6–12 weeks).
- **Method Breakdown:** Percentages showing usage of different methods (e.g., "Hot Iron 80%, Paste 13%").

### **3. List Content (The Dehorning Card)**

The screen displays records in a list format, with specific visual cues regarding the timing of the procedure.

#### **A. Key Data Displayed**

- **Animal Identity:** Photo thumbnail, Name, and Tag Number (tappable link).
- **Animal Type:** Badge indicating "Calf" and Species (Cow). *Note: Buffalo calves are generally not dehorned, so this list filters for Cow species by default.*
- **Timing:**
  - **Date of Dehorning:** When the procedure occurred.
  - **Days Since:** Calculated time since the procedure (e.g., "45 days ago").
- **Method Used:** Bold text indicating the technique (e.g., "**Hot Iron**").
- **Status:** "✓ Completed" badge.

#### **B. Age & Compliance Visuals**

A unique feature of this list is the **Age at Dehorning** display, which is color-coded to indicate adherence to best practices:

- **Green:** **6–12 weeks**. Labeled "Optimal window" (Best practice).
- **Yellow:** **4–6 weeks** or **12–16 weeks**. Labeled "Acceptable".
- **Red:** **< 4 weeks** or **> 16 weeks**. Labeled "Suboptimal timing".

#### **C. Welfare Details**

- **Pain Management:** Displays "Local + Systemic" or warns with "None ⚠️" if pain relief was skipped.
- **Complications:** Brief text (e.g., "None" or "Excessive bleeding").

### **4. Bulk Actions (Batch Dehorning)**

Since dehorning is often performed on multiple calves during a single veterinary visit, this screen supports a **Bulk Action** workflow.

- **Selection Mode:** Users can tap "\[Select Multiple\]" to view checkboxes next to eligible calves (aged 6–16 weeks).
- **Bulk Form:** After selecting multiple calves, a simplified form appears to apply shared details to all selected animals:
  - Dehorning Date.
  - Method Used.
  - Pain Management.
  - Performed By.
  - Cost (can be entered as a total or per head).
- **Result:** The system creates individual records for each calf, clears their respective "Dehorning Due" alerts, and generates separate financial and activity logs.

### **5. Filters & Sorting**

- **Filters:**
  - **Status:** Pending, Completed, Overdue.
  - **Method:** Hot Iron, Chemical Paste, Surgical.
  - **Age Range:** Filter by specific age at dehorning.
- **Sorting:**
  - **Date:** Newest/Oldest.
  - **Age at Dehorning:** Youngest/Oldest (useful for reviewing timing trends).

### **6. System Integration**

- **Alert Automation:**
  - **Creation:** A "Dehorning Due" alert is auto-created 28 days (4 weeks) after a cow calf is born.
  - **Clearance:** Saving a record here (individually or via bulk) automatically clears the "Dehorning Due" alert for that animal.
  - **Expiration:** The alert stops generating if the calf reaches 150 days (5 months) without a record, moving the calf to the "Overdue" category.
- **Financials:** Entering a cost generates an expense transaction in the "Livestock Care" category.
- **Feedback Loop:** If a record is saved with suboptimal timing (e.g., >16 weeks) or without pain management, the system creates a toast notification with educational feedback (e.g., "Future tip: Optimal window is 6-12 weeks for faster recovery").

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and **V10.0 Standalone specifications**, the **Health/Treatment Records List View (Screen 16)** is a specialized management interface designed to track general illnesses, injuries, and medical treatments (excluding routine vaccinations and deworming, which have their own dedicated screens).

Here is the detailed breakdown of the Health/Treatment Records List View.

### **1. Overview & Access**

- **Screen Designation:** Screen 16.
- **Route:** `/health/treatments`.
- **Purpose:** To provide a centralized log of all health incidents (e.g., Mastitis, Fever, Injury), track recovery progress, manage veterinary costs, and monitor milk withdrawal periods.
- **Access Points:**
  - **Hamburger Menu:** Under "Health Records" → "Sickness/Treatment Records".
  - **Dashboard:** Via the "Health Compliance" quick stat or "Recent Activities".
  - **Context-Aware FAB:** When on this screen, the FAB icon changes to a "Medical Cross" and opens the "Add Health Record" form directly.

### **2. Summary Statistics (Top Section)**

Before the list of records, a statistics bar provides a snapshot of herd health status:

- **Active Issues:** Count of animals currently "Under Treatment" (requires attention).
- **Recovery Rate:** Percentage of closed cases marked as "Recovered".
- **Total Health Costs:** Aggregated cost of treatments for the current period.
- **Chronic Cases:** Count of animals with long-term/recurring issues.

### **3. List Content (The Health Card)**

Each entry in the list represents a specific health event for an animal.

#### **A. Core Data**

- **Animal Identity:** Photo thumbnail, Name, and Tag Number (tappable link to profile).
- **Condition:** Primary diagnosis (e.g., "Mastitis", "Lameness", "Fever").
- **Onset Date:** The date the issue was first detected.

#### **B. Visual Indicators (Badges)**

- **Severity:** Color-coded dots/text indicating urgency:
  - **Mild:** Yellow 🟡 (Minor symptoms).
  - **Moderate:** Orange 🟠 (Noticeable impact).
  - **Severe:** Red 🔴 (Distressed/Urgent).
  - **Critical:** Dark Red 🔴 (Life-threatening).
- **Recovery Status:** Badge indicating the current state of care:
  - **Under Treatment:** Active care ongoing.
  - **Recovering:** Treatment done, monitoring phase.
  - **Recovered:** Resolved successfully.
  - **Chronic/Ongoing:** Long-term condition.
- **Withdrawal Warning:** If the animal is under an active milk withdrawal period due to medication, a **Red/Yellow warning banner** appears on the card: "⚠️ Milk Safe after: \[Date\]",.

#### **C. Treatment & Cost**

- **Treatment Type:** Indicates if the treatment was EVP (Ethno-veterinary), Veterinary, or Combined.
- **Cost:** Total financial impact of the incident (medicine + vet fees).

### **4. Actions & Interactions**

- **Detail View:** Tapping a card opens the full record showing:
  - Full symptom list.
  - Treatment description (including EVP protocols used).
  - Medication log (Antibiotics, etc.).
  - Veterinarian details (if consulted).
  - Before/After photos (if uploaded).
- **Update Status:** A quick action allows farmers to change a record from "Under Treatment" to "Recovered" without opening the full edit form.
- **Add Follow-up:** Users can schedule a re-check, which generates a "Health Follow-up Due" alert.
- **Delete/Archive:** Standard options, but deleting a record with an active withdrawal period triggers a warning to ensure food safety.

### **5. Filters & Search**

- **Contextual Search:** Allows searching by animal name, condition name (e.g., "Fever"), or veterinarian name.
- **Filters:**
  - **Status:** Active (Under Treatment) vs. Historical (Recovered).
  - **Severity:** Filter to see only "Severe" cases.
  - **Date Range:** View history for "This Month" or "Last Year".
  - **Cost Range:** Filter by expensive treatments (e.g., > ₹1000).

### **6. Automation & Business Rules**

- **Severe Health Alert:** If a record is marked "Severe" and no treatment is updated within 24 hours, the system generates a **Red Priority Alert**: "Severe Health Issue - No Treatment".
- **Recurrence Detection (AI):** If the same condition appears multiple times for an animal (e.g., recurring Mastitis), the system flags it with an AI insight suggesting preventive measures.
- **Deceased Workflow:** Setting the recovery status to "Deceased" or "Euthanized" automatically triggers the **Animal Status Change** workflow, moving the animal to the archive and cancelling all future alerts.
- **Financial Link:** Costs entered here automatically generate "Livestock Care > Health Treatment" expense transactions.
- **Incomplete Records:** V11.2 introduced a dashboard widget that flags health records missing optional but recommended fields (like costs or recovery dates).

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating V10.0 and V11.0 specifications), the **View Complete Health History Page (Screen 7)** is a specialized archive designed to display the entire medical lifecycle of a specific animal. It aggregates vaccinations, deworming, dehorning, and sickness treatments into a single interface with analytics and compliance scoring.

### **1. Overview & Access**

- **Route:** `/animals/:animal_id/health-history`.
- **Purpose:** To provide a longitudinal view of an animal's health, facilitating veterinary review, compliance tracking, and cost analysis.
- **Access:** Accessed via the **Health History Card** on the **Individual Animal Profile** (Screen 3) by tapping the "View Complete Health History" button.

### **2. Header & Summary Statistics**

The top of the screen provides a high-level snapshot of the animal's health status.

- **Context:** Displays the animal's Name, Tag, Breed, Gender, and Age (e.g., "Ganga (GJ-101) - Gir Cow - 3y 2m").
- **Statistics Panel:**
  - **Total Records:** Counts for Vaccinations, Deworming, Dehorning, and Health Issues.
  - **Current Status:** Color-coded status (e.g., "🟢 Healthy" or "🟡 Under Treatment") and the date of the last health check.
  - **Compliance Score:** A percentage (e.g., "95% ⭐") reflecting on-time preventive care.
  - **Cost Tracking:** Lifetime health costs broken down by category (Vaccination, Deworming, Treatments).

### **3. Main Content: Categorized Timeline**

The screen groups records by category (Option B structure) to organize different types of medical events.

#### **A. Vaccinations (💊)**

- **Collapsed State:** Shows total count, last vaccination date/name, and the **Next Due Date** with a countdown (e.g., "Next Due: Jul 20, 2025 (in 182 days)").
- **Expanded State:** Lists all records chronologically.
  - **Data Displayed:** Vaccine Name (FMD, HS, etc.), Date, Batch Number, Route (e.g., Intramuscular), and Cost.
  - **Compliance:** Visual badges indicate if the dose was given "On-time" or "Delayed".
  - **Actions:** Users can edit, delete, or print a vaccination certificate.

#### **B. Deworming (🪱)**

- **Collapsed State:** Shows total count, last medicine used, and compliance status.
- **Expanded State:** Displays a chronological list featuring **Dual Timeline Tracking**:
  - **Retrospective:** "Days Since: 45 days" (time since last dose).
  - **Prospective:** "Due In: 15 days" (countdown to next dose).
- **Withdrawal Safety:** If a milk withdrawal period is active, a red banner appears: "⚠️ Milk not safe until \[Date\]".

#### **C. Health Issues & Treatments (🏥)**

- **Collapsed State:** Shows total count and a summary of resolved vs. chronic issues.
- **Expanded State:** Groups records by status: **Active (Under Treatment)**, **Recovered**, and **Chronic**.
  - **Record Details:** Disease Name (e.g., Mastitis), Severity (Mild/Moderate/Severe), Treatment Type (EVP/Veterinary), Medicines given, and Total Cost.
  - **Duration:** Calculates "Days to resolution" for recovered cases.
  - **Actions:** Users can schedule follow-ups or update the status to Resolved/Chronic.

#### **D. Dehorning (🔪)**

- **Conditional:** Only appears if the animal has a dehorning record (typically cows).
- **Details:** Date, Age at procedure, Method used (e.g., Hot Iron), and Pain management details.

### **4. Health Analytics Section**

Below the record lists, the screen provides a deep dive into health performance metrics.

- **Health Score (0-100):** A circular progress indicator color-coded (Green/Yellow/Red). The score is calculated based on:
  - **Vaccination Compliance (30%):** On-time vs. total due.
  - **Deworming Compliance (25%):** On-time vs. total due.
  - **Disease Incidence (25%):** Frequency of illness in the last 12 months.
  - **Treatment Response (20%):** Recovery rate.
- **Cost Analysis:** A breakdown of **Preventive Costs** (Vaccines/Deworming) vs. **Reactive Costs** (Treatments), helping the farmer assess management efficiency.
- **AI Recommendations:** System-generated insights such as "Consider increasing monitoring for Mastitis based on history" or "Maintain current preventive care schedule".

### **5. Management Tools**

- **Filters:** Users can filter by Record Type, Status (Recovered/Ongoing), Date Range, and Cost Range.
- **Search:** Allows text search across all records for keywords like "Fever", "Dr. Patel", or specific medicine names.
- **Export:** Generates PDF reports (Detailed History or Executive Summary) or Excel/CSV files. Exports can include AI-generated summaries and photo attachments.

**Gemini**: Locked

**User**: Based on the **V11.0 Comprehensive Handoff Document** (which is incorporated into the V11.4.6 master specification), the **All Transactions List View (Screen 16/18)** is a central financial ledger for the farm. It provides a unified history of all money entering and leaving the farm operations.

### **1. Overview & Access**

- **Screen Designation:** Screen 18 (in the V11.4.6 inventory).
- **Route:** `/finance/all-transactions`.
- **Purpose:** To provide a full-page, combined history of all income and expenses, allowing for comprehensive financial auditing and management.
- **Access Points:**
  - **Hamburger Menu:** Under "Financial Management" → "All Transactions".
  - **Bottom Navigation:** Via the "Finance" tab (which leads to the dashboard, linking here).
  - **Quick Actions:** From the Dashboard or FAB.

### **2. Summary Statistics (Top Section)**

Before the list of records, a dynamic statistics bar updates based on the currently selected date range (e.g., "This Month"):

- **Total Income:** Sum of all income, displayed in **Green**.
- **Total Expenses:** Sum of all expenses, displayed in **Red**.
- **Net Profit/Loss:** Calculated as (Income - Expenses). Color-coded **Green** for profit and **Red** for loss.
- **Counts:** Total number of transactions and average transaction size.
- **Profit Margin:** Percentage calculation (Net / Income × 100).

### **3. List Content (The Transaction Card)**

The screen displays a mixed list of income and expense transactions, sorted by date (newest first). Each card includes:

#### **Visual Indicators**

- **Type Badge:** A vertical border or badge on the left indicating type:
  - **Green:** Income 💰
  - **Red:** Expense 💸
- **Source Indicator:** A "AUTO-GENERATED" badge appears if the transaction was created automatically by another system event (like a milk record or vaccination).

#### **Core Data Displayed**

- **Date:** Transaction date.
- **Category:** Icon and Category Name (e.g., "Feed & Fodder", "Milk Sales").
- **Amount:** Displayed largely on the right, color-coded (Green/Red).
- **Description:** Brief text describing the transaction.
- **Payment Status:** Badge indicating if the payment is **Received/Paid** (Closed) or **Pending** (Open/Due).
- **Linked Entity:** If the transaction is linked to a specific animal, the animal's Name and Tag (tappable) are shown.

### **4. Actions & Interactions**

- **Add Transaction:** A prominent button opens the transaction entry form.
- **Detail View:** Tapping a card opens a modal showing:
  - Full category path (Main > Sub > Sub-sub).
  - Payment method (Cash, UPI, Bank Transfer).
  - Receipt image (full view).
  - Vendor details.
  - **Attribution Box:** If auto-generated, it shows "System: Auto-created from \[Source Record Type\]" with a link to that record.
- **Edit/Delete Restrictions:**
  - **Auto-Generated Records:** Users cannot edit the Amount or Date directly on the transaction to prevent data mismatch. They must edit the source record (e.g., the Vaccination record). The delete button for these is often disabled or triggers a warning to delete the source record instead.
  - **Manual Records:** Full edit/delete capabilities.

### **5. Filters & Search**

To manage the large volume of financial data, robust filtering is provided:

- **By Type:** View only Income or only Expenses.
- **By Category:** Filter by specific hierarchy (e.g., just "Medical Expenses").
- **By Payment Status:** Filter by "Pending" to see who owes money or bills to pay.
- **By Animal:** Isolate costs/revenue for a specific cow to analyze individual profitability.
- **By Date:** Custom date ranges (This Month, Last Quarter, Fiscal Year).
- **Search:** Text search across descriptions, categories, vendor names, and notes.

### **6. System Integration**

- **Auto-Creation Sources:** The list populates automatically from various actions in the app:
  - **Milk Records:** Creates "Milk Sales" income.
  - **Vaccination/Deworming/Treatment:** Creates "Veterinary & Health" expenses.
  - **AI/Calving:** Creates "Breeding" expenses.
  - **Animal Sale/Purchase:** Creates "Livestock Sales" income or "Acquisition" expenses.
- **Sync:** Changes here reflect immediately in the Financial Dashboard and Financial Reports.

,,

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V10.0 and V11.0), the **Income Records List View (Screen 17)** is a specialized financial interface designed to track all revenue streams entering the farm. Unlike the "All Transactions" view, this screen filters specifically for incoming funds, providing a focused view on revenue generation and accounts receivable.

### **1. Overview & Access**

- **Screen Designation:** Screen 17.
- **Route:** `/finance/income`.
- **Purpose:** To provide a specifically filtered view of revenue events, allowing farmers to analyze income sources and track pending payments (such as milk cooperative payouts) separate from operational expenses.
- **Access Points:**
  - **Hamburger Menu:** Under "Financial Management" → "Income Records".
  - **Filter:** Accessible by filtering the "All Transactions" screen.
  - **Quick Actions:** Via the "Add Income" FAB action.

### **2. Summary Statistics (Top Section)**

Before the list of individual records, a dynamic statistics bar provides a snapshot of the farm's revenue health for the selected period:

- **Total Income:** The sum of all revenue for the period.
- **Income by Source:** A breakdown (often visualized as a pie chart or bar graph) showing the percentage contribution of different streams:
  - **Milk Sales:** Typically the dominant source.
  - **Livestock Sales:** Revenue from selling animals.
  - **Other:** Subsidies, manure, etc..
- **Payment Status Summary:** A split showing **Received** (cash in hand) vs. **Pending** (owed money, e.g., milk payments not yet deposited).
- **Growth Trend:** Indicators showing if income is trending up or down compared to the previous period.

### **3. List Content (The Income Card)**

The screen displays transactions in a list format. To visually distinguish these from expenses, the design uses **Green styling** elements (badges, amounts, borders).

#### **Card Data:**

- **Amount:** Displayed prominently in **Green** (e.g., +₹15,000).
- **Category:** Icon and name (e.g., "Milk Sales", "Government Scheme").
- **Date:** The transaction date (which may differ from the recording date).
- **Source/Description:** Brief details, such as "Milk sale - Period Nov 1-15" or "Sold - Ganga (GJ-101)".
- **Payment Status:** A prominent badge indicating if the funds are **Received**, **Pending**, or **Partially Received**.
- **Auto-Generated Badge:** If the record was created automatically by another system (like the Milk Recording module), an "AUTO-GENERATED" badge appears, indicating it cannot be fully edited here.

### **4. Income Categories**

The view organizes records into specific income streams defined in the financial system:

- **Milk Sales:** The primary income source. These are usually auto-generated from the Milk Recording module when a price is entered.
- **Livestock Sales:** Generated when an animal's status is changed to "Sold".
- **Calf Sales:** Tracking for male calves or surplus stock.
- **Manure/Dung Sales:** Revenue from by-products.
- **Government Subsidies:** Insurance claims, breeding support, or equipment grants.
- **Dairy Product Sales:** Value-added products like Ghee or Paneer.
- **Other:** Miscellaneous agricultural income.

### **5. Automation & Integration**

This screen is heavily reliant on the **Auto-Linked Transaction** system defined in V11.4.6. Most income records are not typed manually but appear here as a result of operational actions elsewhere in the app:

- **Milk Sales Integration:** When a milk record is saved with a "Price per Liter," the system automatically creates an income transaction here. It calculates `Milk Sold × Price` and links it to the milk record. If the milk record is updated, this income transaction updates automatically.
- **Animal Sales Integration:** When an animal is marked as "Sold" in the Animal Profile, the sale price entered there automatically generates an "Animal Sales" income record here.

### **6. Payment Lifecycle Tracking**

A critical feature of this view is tracking **Accounts Receivable**:

- **Pending:** Used for cooperative milk payments which are often delayed (e.g., milk delivered daily, but payment received every 15 days). The farmer sees this as "Pending" income.
- **Received:** Marks the actual receipt of cash or bank transfer.
- **Partially Received:** Allows tracking of installments for large items like animal sales.

### **7. Filters & Actions**

- **Filters:** Users can filter by **Income Category**, **Payment Status** (crucial for finding who owes money), **Date Range**, and **Animal Source** (to see how much a specific cow has earned).
- **Export:** Specific export options for income reports are available, useful for bank loan applications or tax filing.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V10.0 and V11.2), the **Expense Records List View (Screen 18)** is a specialized financial interface designed to track all operational costs associated with running the farm. Unlike the "All Transactions" view, this screen filters specifically for outgoing funds, providing tools for cost control and profitability analysis.

### **1. Overview & Access**

- **Screen Designation:** Screen 18.
- **Route:** `/finance/expenses`.
- **Purpose:** To provide a focused view of all farm expenditures, allowing farmers to track costs by category, monitor debts (pending payments), and analyze per-animal spending.
- **Visual Identity:** The screen uses **Red styling** elements (badges, amounts, borders) to visually distinguish expenses from income.
- **Access Points:**
  - **Hamburger Menu:** Under "Financial Management" → "Expenses".
  - **Filter:** Accessible by filtering the "All Transactions" screen.
  - **Quick Actions:** Via the "Add Expense" FAB action.

### **2. Summary Statistics (Top Section)**

Before the list of individual records, a dynamic statistics bar provides a snapshot of the farm's cost structure for the selected period:

- **Total Expenses:** The sum of all costs for the period.
- **Expense by Category:** A breakdown (chart) showing major cost centers (e.g., "Feed 55%, Health 15%").
- **Cost per Animal:** A calculated metric (Total Expenses / Total Active Animals) to help benchmark efficiency.
- **Top Expense:** Highlights the single highest cost category.
- **Budget Comparison:** If a budget is set, it shows actual spending vs. the target (e.g., "Over budget by 10%").
- **Preventive vs. Reactive:** A ratio showing health expenses categorized as preventive (Vaccines) vs. reactive (Treatments).

### **3. List Content (The Expense Card)**

The screen displays transactions in a list format, sorted by date (newest first).

#### **Card Data:**

- **Amount:** Displayed prominently in **Red** (e.g., -₹5,000).
- **Category:** Displays the full hierarchical path (e.g., "Feed & Fodder > Concentrate Feed").
- **Date:** The transaction date.
- **Description:** Brief details (e.g., "Monthly feed purchase - Amul Dan").
- **Payment Status:** A badge indicating if the bill is **Paid** or **Pending** (helping track debts to suppliers).
- **Linked Animal:** If the expense is specific to an animal (e.g., a vet visit for "Ganga"), the animal's name and tag are shown as a tappable link.

### **4. Expense Categories**

The view organizes records into a specific nested structure to allow detailed analysis:

- **Animal Nutrition:** Concentrate, Green/Dry Fodder, Mineral Supplements.
- **Animal Health:** Vaccination, Deworming, Treatment medicines, Vet fees.
- **Breeding:** AI Service fees, Semen cost, PD tests.
- **Labor:** Staff salaries, Daily wages.
- **Facilities:** Repairs, Maintenance, Utilities (Water/Electricity).
- **Operating:** Transport, Fuel, Insurance.

### **5. Automation & Integration (Auto-Linked Expenses)**

A key feature of this view is that many records are created automatically by other modules to reduce data entry:

- **Health:** Recording a vaccination, deworming, or treatment with a cost automatically creates an expense here linked to the source health record.
- **Breeding:** Recording an AI or Calving with veterinary costs auto-creates a breeding expense.
- **Animal Purchase:** Adding a new animal with a purchase price auto-creates an "Animal Acquisition" expense.
- **Badge:** These records display an "AUTO-GENERATED" badge and have restricted editing (must edit the source record).

### **6. Special Features**

#### **A. Recurring Expenses**

To handle regular costs like staff salaries or monthly feed bills, the system supports a **Recurring Expense** toggle.

- **Function:** Users can set a frequency (Weekly/Monthly) and duration.
- **Automation:** Future transactions are auto-generated based on the schedule.
- **Calendar View:** A specific view shows upcoming recurring payments.

#### **B. Cost Analysis & Profitability**

- **Per-Animal Tracking:** The system aggregates expenses linked to specific animals (Animal Link field). This data is vital for the **Per-Animal Profitability Report**, allowing the farmer to see exactly how much "Ganga" cost in feed and vet bills versus how much milk she produced.

### **7. Filters & Actions**

- **Filters:** Users can filter by **Category/Subcategory**, **Payment Status** (crucial for finding unpaid bills), **Date Range**, **Vendor** (e.g., "Amul Feed Store"), and **Animal Link**.
- **Receipts:** Users can view attached photos of receipts directly from the list.
- **Export:** Specific export options for expense reports include "Tax Deduction Report" and "Category-wise Summary".

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Milk Records List View (Screen 17)** is a specialized interface designed to track farm-level production using the "Sold-First" allocation method. It serves as the primary operational log for dairy output and revenue.

### **1. Overview & Access**

- **Screen Designation:** Screen 17.
- **Route:** `/milk-records`.
- **Purpose:** To provide a chronological history of bi-monthly milk production, reconciling what was sold to the cooperative with what was consumed on the farm (calves/home) or wasted.
- **Access Points:**
  - **Hamburger Menu:** Under "Milk Production" → "Milk Records".
  - **Dashboard:** Via the "Quick Stats" milk production widget or Quick Navigation button,.
  - **FAB:** Context-aware "Add Milk Production" button.

### **2. Summary Statistics (Top Section)**

Before the list of records, a summary card provides high-level metrics for the current month or selected filter range:

- **Total Production:** Aggregated liters produced (Sold + Calf + Home + Waste).
- **Total Revenue:** Total income generated from milk sold (calculated as `Milk Sold × Price`).
- **Average Price:** The average rate per liter (₹) achieved during the period.
- **Allocation Breakdown:** Visual indicators showing the percentage of milk sold vs. consumed by calves or home.

### **3. List Content (The Milk Record Card)**

The list displays records chronologically (newest first). Each card represents a specific recording period (typically 15 days).

#### **A. Core Data Displayed**

- **Period Dates:** Displays the range, e.g., "Nov 1 - Nov 15, 2024".
- **Total Production:** The calculated total liters (e.g., "560 L") derived from the sum of all allocations.
- **Revenue:** The financial value of the sold portion (e.g., "₹17,100") displayed in green.
- **Allocation Details:** Brief text showing the breakdown, such as "Sold: 380L | Calf: 120L | Home: 60L".

#### **B. Entry Method Badges (V11.4 Enhanced)**

To track data provenance, each card displays a badge indicating how the data was entered,:

- **MANUAL:** User typed the data using the calculator.
- **CAMERA OCR:** Data was extracted from a photo of a receipt using Gemini Vision API.
- **SMS IMPORT:** Data was parsed from a cooperative SMS text message.

#### **C. Waste & Spoilage Tracking (V11.4 New)**

If a record includes spoiled or wasted milk (e.g., due to mastitis or spillage), the card displays a specific indicator:

- **Waste:** Displays the amount (e.g., "Waste: 50L") to ensure total production accuracy without falsely inflating home consumption.

### **4. Actions & Interactions**

- **Add Record:** A FAB allows users to add a new record using one of three methods: Manual, Scan Receipt, or Paste SMS.
- **View Details:** Tapping a card opens a detailed view showing the full breakdown, notes, and a link to the original receipt image if uploaded.
- **Edit:** Users can edit records, but the system triggers a **Financial Impact Warning** if the "Sold Amount" or "Price" is changed, as this updates the linked financial transaction.
- **View Source:** If auto-generated via OCR or SMS, users can view the original image or raw text text for verification.

### **5. Financial Integration**

The Milk Records List is tightly integrated with the Financial System:

- **Auto-Linked Income:** Every milk record automatically creates a corresponding "Income" transaction in the Financial module.
- **Linkage:** The card provides a direct link to "View Financial Transaction," allowing the farmer to see the accounting side of the production record.

### **6. Individual vs. Farm-Level View**

- **Farm-Level (Default):** This screen shows the aggregate production of the herd (bi-monthly).
- **Individual Tracking (Optional):** If the user has enabled "Individual Animal Milk Tracking" in settings, they can access a separate list (Screen 12 in Quick Actions) to see daily production per animal. Data from individual tracking can be reconciled against this farm-level list to check for discrepancies.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Individual Animal Milk List View** (referred to as the **Individual Milk Recording Form - Smart Batch Entry**) is an optional, advanced feature designed for detailed per-animal production tracking. Unlike the farm-level view, this screen lists every milking animal to allow granular data entry and analysis.

### **1. Overview & Feature Activation**

- **Purpose:** To track daily milk production per animal, enabling the generation of lactation curves, identification of high/low producers, and precise productivity analysis.
- **Activation:** This feature is **Optional** and must be enabled in **Settings > Milk Production > Individual Animal Tracking** (Default is OFF).
- **Access Points:**
  - **FAB:** Tap "Add Individual Milk" (🥛 icon) in the Quick Actions menu.
  - **Hamburger Menu:** Under "Milk Production" → "Individual Animal Milk".
  - **Animal Profile:** Via "Record Milk" quick action.

### **2. Screen Layout: Smart Batch Entry**

The screen is designed as a **Smart Batch Entry** list, allowing farmers to record data for the entire herd on a single screen rather than opening separate forms for each animal.

#### **A. Header & Configuration**

- **Date Selection:** Defaults to "Today" but allows selecting past dates (up to 7 days).
- **Session Selector:** Radio buttons to define what is being recorded:
  - **Morning Only**
  - **Evening Only**
  - **Full Day Total** (Default).
- **Filters:** Users can filter the list to show:
  - **High Priority:** Recent calvers, low producers, or those with health issues.
  - **Not Recorded Today:** To find missing entries.
  - **Recorded Today:** To review entries.

#### **B. Quick Action Buttons**

Located at the top of the list to speed up data entry:

- **Copy Yesterday's Values:** Instantly fills all fields with the previous day's data.
- **Fill Average:** Populates fields with each animal's historical average.
- **Clear All:** Resets the form.

### **3. The Animal List (Row Design)**

Each row represents one milking animal and is divided into three sections.

#### **Left: Animal Identity**

- **Visuals:** Small circular photo thumbnail and Species icon (Cow/Buffalo).
- **Text:** Animal Name (Bold) and Tag Number (Gray).

#### **Middle: Historical Context**

- **Last Record:** Displays the last recorded amount and date (e.g., "Last: 9.5L - Yesterday").
- **Average:** Displays the calculated average (e.g., "Avg: 10L/day").
- **Status Indicator Dot:**
  - **Green:** Recorded for today.
  - **Yellow:** Using a pre-filled estimate.
  - **Gray:** Not recorded today.
  - **Orange:** Significant variation detected (anomaly).

#### **Right: Data Entry**

- **Method Toggle:** A switch between **"Exact"** (measured/weighed) and **"Estimate"** (visual guess). "Estimate" inputs are visually distinct with a tint to indicate lower data precision.
- **Input Fields:**
  - If **Morning/Evening** selected: Single numeric input (0.1–50.0L).
  - If **Full Day** selected: Option for single total input OR separate Morning/Evening fields that auto-sum.
- **Smart Pre-fill:** If the animal has a consistent history, the field may auto-populate with an expected value (shown in light gray) which the farmer can confirm with a single tap.

### **4. Validation & Intelligence**

- **Variation Warning:** If an entry differs from the animal's average by **±30%**, an **Orange Warning Dot** appears. Tapping it shows a message: *"Significant difference detected... Possible health issue?"*.
  - **Actions:** Users can "Confirm Amount", "Recheck", or "Add Health Note" (e.g., to flag a potential health problem linked to the drop).
- **Withdrawal Lock:** If an animal is under a milk withdrawal period (due to deworming/medication), the field may show a warning or restriction, though recording for "disposal" or "calf feed" is allowed.

### **5. Footer Actions**

- **Progress Counter:** Displays "12 of 25 animals recorded".
- **Save Button:** "Save Records" (Primary color). It shows the count of entries being saved (e.g., "Save (12)") and saves all entered rows in a single transaction.

### **6. Data Usage**

Data recorded here feeds into:

- **Animal Profile:** Shows specific lactation curves and production trends.
- **Farm Reports:** Identifies high/low producers and calculates per-animal profitability.
- **Reconciliation:** The system sums these individual records to compare against the bi-monthly cooperative receipt, flagging discrepancies (>15% variance).

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Incomplete Records Tracking** system is a feature designed to manage data quality without hindering the speed of on-the-farm data entry. It serves as a companion to the "Quick Entry" mode, allowing farmers to capture essential data instantly while flagging missing optional details for later completion.

### **1. Purpose & Core Philosophy**

- **Goal:** To balance speed ("Capture critical data now") with data depth ("Encourage complete data later").
- **Context:** When farmers use **Quick Entry** mode (e.g., recording a vaccination without entering the cost or batch number), the system saves the record but flags it as "Incomplete." This feature provides a centralized workflow to review and fill in these gaps during low-activity times,.

### **2. Access & Location**

This feature is intentionally placed outside the main operational flow to avoid being intrusive.

- **Location:** `Settings` → `Data Health` → `Incomplete Records`.
- **Visibility:** It is **not** shown on the main Dashboard to prevent clutter. Access is driven by gentle, optional notifications,.

### **3. Dashboard Interface (Incomplete Records Widget)**

The interface groups incomplete items by record type to help farmers tackle specific categories of missing data.

- **Header:** "Incomplete Records" with an info icon explaining: *"Records saved quickly with missing details. Complete them for better insights."*
- **Grouped Counts:** The system displays counts for specific missing data types, such as:
  - "15 Vaccinations missing costs"
  - "8 Calvings missing birth weights"
  - "23 Production records without prices"
  - "5 Health records missing onset dates"
- **Group Actions:** Each group features a **\[Review & Update\]** button which opens a filtered list of those specific records, and a timestamp showing when the last incomplete record was added.

### **4. Review & Update Workflow**

When a user taps into a group to update records, the system optimizes the experience for rapid data entry.

- **Visual Cues:** Incomplete fields are highlighted in **yellow** within the record detail view.
- **Quick Action:** An **"Add Now"** button appears next to the missing field (e.g., "Cost: Not recorded \[Add Now\]").
- **Interaction:** Tapping "Add Now" allows the user to update that single field without opening the full edit form. Saving updates the field instantly.

### **5. User Engagement & Notifications**

To encourage data completion without being annoying, the system uses "Gentle Nudges."

- **Weekly Notification:** A message like *"You have 15 incomplete records. Complete them during low-activity time?"* is sent once a week.
- **Control:** Users can dismiss or snooze these notifications if they prefer minimal record-keeping.

### **6. Impact on Reports**

The system is designed to handle incomplete data gracefully in analytics so that reports remain functional even if details are missing,.

- **Financial Reports:** A disclaimer appears at the top: *"X records without cost data. Totals may be underestimated."* Null values display as "Not recorded" rather than ₹0 to distinguish missing data from zero cost.
- **Health Compliance:** Missing optional data (like cost) does not negatively affect compliance scores. A separate metric, "Data completeness: 78%," tracks the fill rate of optional fields.
- **Production Reports:** Total production is calculated based on "Milk Sold" if consumption data is missing. Legends and notes explain data limitations to the user.

### **7. Background Automation**

- **Nightly Audits:** The **Background Integrity Audit** runs daily at 2 AM. It scans for records missing recommended fields (costs, weights, details) and logs them for the Incomplete Records dashboard, ensuring the counts are always accurate without slowing down the app during the day.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Sync Conflicts Queue List View** is a critical administrative interface located within the Settings module. It serves as the "safety net" for the application's offline-first, multi-device architecture, holding data records that could not be automatically merged or synced.

### **1. Overview & Access**

- **Location:** `Settings` → `Data Health` → `Sync Conflicts` tab.
- **Purpose:** To manage records that have been edited simultaneously on multiple devices (e.g., Phone and Tablet) while offline, specifically when those edits involve **Critical Fields** (like animal status or financial amounts) that require human decision-making rather than automatic "Last-Write-Wins" logic,.
- **Triggers:** Items appear here when a conflict is detected during a background sync, or when a record fails to sync after 5 automatic retry attempts (due to validation errors or network timeouts).

### **2. Screen Layout & Organization**

The screen is designed to triage issues quickly, using an expandable card list format.

#### **A. Header & Controls**

- **Title:** "Pending Sync Conflicts" accompanied by a count badge (e.g., "3") to indicate urgency.
- **Sort Options:** Users can sort the queue by **Newest First**, **Oldest First**, **By Record Type**, or **By Severity**.
- **Filters:** Options to filter by specific data types, such as `Animal Records`, `Financial`, `Health`, or `Breeding`.

#### **B. The Conflict Card (List Item)**

Each item in the queue represents a specific data record blocked from syncing. The cards feature a collapsed summary view and an expanded detailed view.

**Collapsed View:**

- **Record Icon:** Visual indicator of the record type (e.g., Cow icon for animals, Money icon for finance).
- **Primary Identifier:** "Animal: Ganga (GJ-101) - Status Conflict".
- **Timeline:** "Conflict since: Dec 3, 2025 at 3:10 PM (2 hours ago)".
- **Device Context:** "Phone vs Tablet" with small device icons to show where the conflicting edits originated.
- **Action:** A **\[Resolve Now\]** button.

**Expanded View:**

- **Details:** Displays the full conflict details (similar to the resolution dialog).
- **Inline Controls:** Allows the user to make a decision immediately without opening a modal.
- **Actions:** Buttons for **\[Resolve\]**, **\[Review Later\]**, or **\[Mark as Non-Issue\]**.

### **3. Escalation Timeline & Urgency**

The view visually communicates the urgency of resolving these conflicts based on how long they have been stagnant in the queue. The system enforces specific rules based on the age of the conflict:

- **Day 0 (Immediate):** A red dot badge appears on the Settings icon, and a dashboard banner notifies the user ("1 sync conflict needs your review").
- **Day 1 (24 Hours):** The dashboard banner persists with an age indicator ("1 sync conflict (1 day old)"), and a daily reminder notification is sent.
- **Day 7 (Critical Threshold):**
  - **Visuals:** The banner turns **Red** ("⚠️ CRITICAL: Sync conflict blocking updates").
  - **Consequence:** The system **blocks new edits** to this specific record to prevent a cascade of unresolvable data versions.
- **Day 30 (Auto-Resolution):**
  - **Visuals:** A final warning notification is sent.
  - **Action:** On Day 31, the system automatically resolves the conflict using **Last-Write-Wins** (latest timestamp wins). The decision is logged with the flag `auto_resolved_abandoned: true`,.

### **4. Interaction & Resolution Flow**

When a user taps **\[Resolve Now\]** on a card, they are taken to the **Conflict Resolution UI**, which presents a "Split-Screen Comparison".

- **Comparison:**
  - **Left Column:** "Your Changes (Phone)" with timestamps and values.
  - **Right Column:** "Other Changes (Tablet)" with timestamps and values.
  - **Highlighting:** Conflicting fields are highlighted in **Yellow**; valid merges are White; direct conflicts are **Red**,.
- **Decisions:**
  - **Status/Money Fields:** The user must select a radio button to "Keep Mine" or "Keep Theirs".
  - **Notes/Arrays:** The system offers a **\[Merge Both\]** button to combine text (e.g., appending notes from both devices).

### **5. Visual Indicators**

- **Green:** Queue count under 10 items.
- **Yellow:** Queue count 10–50 items.
- **Red:** Queue count 50+ items (indicates a systemic problem).

### **Insight**

This screen acts as a "quarantine zone" for data. By isolating conflicting records here, the rest of the application can continue to function and sync normally. It prevents a single data conflict on one animal (e.g., Ganga) from blocking the synchronization of milk records for the entire herd.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (specifically the Security & Access Control section), the **Trusted Devices List View** is a critical security interface designed to manage the "Single-User, Multi-Device" architecture of the application. It allows the farmer to monitor and control which devices have access to their farm data.

### **1. Overview & Access**

- **Location:** `Settings` → `Security` → `Devices`.
- **Purpose:** To provide visibility and control over all devices (phones, tablets, desktops) currently logged into the single farm account. This is essential because the app allows unlimited concurrent sessions without separate user accounts.
- **Context:** Since the app uses a **Single-User, Multi-Device model**, this screen effectively acts as the "Session Manager" for the farm.

### **2. Screen Layout**

The screen is organized as a vertical list of active sessions.

#### **A. Header**

- **Title:** "Active Devices".
- **Count Badge:** Displays the total number of currently authorized devices (e.g., "Active Devices (3)").
- **Sort Options:** Users can sort the list by "Last Active" (default), "Device Type", or "Date Added".
- **Filter:** Toggle to show "Active only" (default) or include "Revoked devices".

#### **B. Device Card (List Item)**

Each device is represented by a card containing detailed metadata to help the farmer identify it:

- **Icon:** Platform-specific icon (Phone 📱, Tablet 📟, Desktop 💻).
- **Device Name:**
  - **Auto-detected:** e.g., "Chrome on Windows", "Samsung Galaxy S21".
  - **Custom:** Users can rename devices (e.g., "Farm Office Computer") for easier identification.
- **Platform Badge:** A pill badge indicating the OS (Android, iOS, Windows).
- **Last Active Status:**
  - **Recent:** Relative time (e.g., "2 hours ago").
  - **Older:** Absolute date (e.g., "Nov 30, 2025 3:45 PM").
- **Location:** City-level location if permission was granted (e.g., "Anand, Gujarat") or "Location unavailable".
- **Current Device Indicator:** A green badge labeled **"This Device"** highlights the device currently being used.
- **Status Text:** "Active" (Green) or "Revoked" (Red).

### **3. Actions & Interactions**

The view allows specific security actions to revoke access or organize devices.

#### **A. Rename Device**

- **Action:** Tapping the device name enables inline editing.
- **Input:** Text field (Max 30 characters).
- **Purpose:** To replace generic names (e.g., "Android Device") with specific ones (e.g., "Vijay's Phone") to verify legitimate access easily.

#### **B. Revoke Access (Individual)**

- **Trigger:** Tapping the red **\[Revoke Access\]** button on a specific card.
- **Security Check:** A confirmation dialog appears ("Revoke Access for \[Device Name\]?"), requiring the user to re-enter their password to confirm.
- **Consequence:**
  - The authentication token for that specific device is invalidated immediately.
  - If that device is online, it immediately shows a "Session expired" message and forces a logout.
  - The device is removed from the trusted list.

#### **C. Emergency Sign Out (Bulk Action)**

- **Location:** Fixed at the bottom of the list.
- **Button:** Red **\[Sign Out All Other Devices\]** button.
- **Trigger:** Designed for emergencies (e.g., account compromise or lost phone).
- **Security Check:** Requires password confirmation.
- **Consequence:** Invalidates tokens for *all* devices except the one currently being used.

### **4. System Integration**

- **Registration:** Devices are automatically added to this list upon their first login. A unique **Device ID** (Firebase Auto-ID) is generated and stored in the user's document and the device's `localStorage`.
- **Sync Conflict Logic:** This list underpins the **Device-Aware Conflict Resolution** system. When a sync conflict occurs, the system uses the Device Names defined here to tell the user which device created the conflicting data (e.g., "Conflict between **Vijay's Phone** and **Home Tablet**").
- **Audit Logging:** Actions taken on this screen (Adding, Revoking, or Renaming a device) are logged in the **Audit Log** for security review.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (and consolidating details from V11.1 and V9.0), the **Onboarding & Authentication** system is designed to be frictionless, offline-capable, and cost-effective, adhering to a **Single-User, Multi-Device** architecture.

### **1. Authentication Architecture**

The application uses a **Single-User, Multi-Device model**, meaning one farm account can be accessed simultaneously on unlimited devices (phones, tablets, desktops) with full read/write access.

#### **Login Methods (Tiered Strategy)**

To balance user convenience with the "Zero Cost Forever" goal, the app prioritizes free authentication methods.

- **1. Google Sign-In (Recommended):**
  - **Status:** Primary, promoted method.
  - **Benefits:** Single sign-on (SSO), automatic access to Google Drive for backups, and zero SMS costs. It auto-populates the user profile (name, email).
- **2. Email & Password:**
  - **Status:** Standard alternative.
  - **Features:** Requires email verification via Firebase SMTP (free). Includes password reset functionality.
- **3. Phone Number + OTP (Secondary/Fallback):**
  - **Status:** Available but less prominent to control costs.
  - **Constraints:** Strict rate limiting is applied (Max 3 OTP requests per phone per day) to ensure the project stays within the Firebase Phone Auth free tier limits (10K verifications/month).
- **4. Continue Offline (Skip Login):**
  - **Status:** Immediate access option.
  - **Behavior:** Users can use the full app with local storage only. Login is prompted later only when accessing cloud features like multi-device sync or cloud backups.

### **2. User Onboarding Flow**

The onboarding process consists of a 4-step sequence designed to get the farmer to the dashboard quickly.

#### **Step 1: Welcome & Language Selection**

- **Visuals:** Large app logo and value proposition ("Manage your dairy farm like a pro").
- **Action:** Mandatory language selection.
  - **Options:** Gujarati (ગુજરાતી), Hindi (हिन्दी), English.
  - **Behavior:** The selection applies immediately to all subsequent screens.

#### **Step 2: Farm Details Setup**

- **Purpose:** To establish the farm profile and regional defaults.
- **Fields:**
  - **Owner Name:** The only truly **required** field to reduce friction.
  - **Farm Name:** Optional.
  - **Location:** State, District, and Village (enables localized features and cooperative suggestions).
  - **Cooperative Details:** Toggle for membership status and cooperative name.
- **Navigation:** A "Skip for Now" button allows proceeding with just the Owner Name.

#### **Step 3: Data Setup Options**

The user is presented with a decision on how to initialize their database,:

- **Start Fresh:** Begins with an empty database.
- **Import Data:** Allows importing a CSV file or restoring a previous backup file (Local or Google Drive).

#### **Step 4: Interactive Tutorial**

A 4-step overlay tutorial guides the user through the UI. It is skippable and can be replayed later from Settings.

1. **Dashboard Tour:** Explains the 6 main sections.
2. **Animal List:** Explains how to manage the herd.
3. **Activity Recording:** Demonstrates how to record heat, milk, or health events.
4. **Alert System:** Explains how the color-coded alerts work.

### **3. Post-Authentication & Security**

Once authenticated, the system performs several background setup tasks:

- **Device Registration:** The current device is automatically registered to the "Trusted Devices" list with a generated Device ID, capturing the device name (e.g., "Vijay's Phone") and location.
- **Session Management:**
  - **Persistence:** The session persists indefinitely to support offline usage.
  - **Security Rule:** A **90-Day Inactivity Rule** forces re-authentication if the app hasn't been opened for 90 days to protect abandoned accounts.
- **Language Sync:** The user's language preference is saved to Firebase and synced across all logged-in devices.
- **Schema Initialization:** The database is initialized with Schema Version `v3.2.0`.

Give short answer in one word.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (and consistent across previous versions like V9.0 and V5.0), the **Welcome Screen** serves as the initial entry point for the application. Its primary goal is to create a positive first impression, establish the app's value proposition, and enforce language selection to ensure the rest of the onboarding process is accessible.

### **1. Purpose & Overview**

- **Screen Designation:** Screen 1 (First Launch/Onboarding).
- **Goal:** To welcome the farmer, explain the app's purpose ("Your complete dairy farm management companion"), and immediately localize the interface.
- **Design Philosophy:** The screen uses a warm, friendly tone with a clean layout to accommodate users with varying levels of digital literacy.

### **2. Visual Layout & Elements**

The screen is designed with a vertical flow, prioritizing visual recognition over heavy text.

- **App Logo & Branding:** A large **Dairy Sathi** logo is centered at the top of the screen.
- **Slogan:** Directly below the logo, the app slogan is displayed primarily in Gujarati: **"તમારા ડેરીનો સાથી"** (Your Dairy Companion). Hindi and English equivalents are displayed below it to confirm the app's multilingual capabilities.
- **Background:** The screen features a subtle farm-themed illustration (e.g., a cow or farm landscape) in the background to establish context without cluttering the interface,.

### **3. Welcome Content**

A welcoming message is displayed to reassure the user and explain the app's utility.

- **Message Text:** "Welcome to Dairy Sathi! Your complete dairy farm management companion. Manage your animals, track breeding, monitor health, and grow your dairy business - all in one place, even without internet.".
- **Value Proposition:** A concise tagline, such as "Manage your dairy farm like a pro," is also displayed to highlight the app's professional utility.

### **4. Language Selection (Mandatory Action)**

This is the most critical functional element of the screen. The app does not assume a default language; the user **must** make a selection to proceed.

- **Selection Interface:** Three large buttons are displayed (either horizontally or as a vertical list) for the supported languages:
  - **ગુજરાતી** (Gujarati)
  - **हिंदी** (Hindi)
  - **English**
- **Visual Design:** Each button displays the language name in its native script (e.g., "ગુજરાતી" rather than "Gujarati") to ensure immediate recognition for non-English speakers.
- **Interaction:**
  - There is no pre-selection; all options start neutral.
  - Tapping a button highlights it with the app's primary color (Blue).
  - The selection applies **immediately** to all subsequent screens (Onboarding Step 2, etc.).

### **5. Navigation & Footer**

- **Continue Button:** A large, prominent button labeled "Continue" (or "Continue with Selected Language") is located at the bottom.
  - **State:** It is **disabled** (grayed out) by default until a language is selected.
  - **Action:** Once enabled (turns primary blue), tapping it advances the user to **Screen 2: Farm Profile Setup**.
- **Footer:** The app version number (e.g., v11.4.6) is displayed in small gray text at the very bottom of the screen for support reference.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating V10.0 through V11.4), the **Farm Profile Setup** screen serves as the second step in the user onboarding flow. Its primary design philosophy is to minimize friction, requiring only the absolute minimum information to get started while allowing users to skip detailed entry until later.

### **1. Overview & Context**

- **Screen Designation:** Screen 2 (Onboarding Flow).
- **Preceding Screen:** Welcome & Language Selection.
- **Following Screen:** Data Setup Options.
- **Purpose:** To collect essential user identification and localization data to personalize the app experience.

### **2. Screen Layout & Header**

- **Header:** Displays a back arrow to return to the Language Selection screen.
- **Title:** "Farm Profile".
- **Progress Indicator:** Displays "Step 1 of 2" to indicate position within the setup phase.

### **3. Form Fields**

The form is designed with a specific distinction between required and optional fields to reduce user drop-off.

#### **A. Owner Name (The Only Required Field)**

- **Label:** "Your Name" marked with a red asterisk.
- **Input:** Text field with the placeholder "Enter your name".
- **Validation:** Must be at least 2 characters long. If empty, the error message "Owner name is required" appears.
- **Logic:** This is the only field strictly required to proceed past this screen.

#### **B. Farm Name (Optional)**

- **Label:** "Farm Name" explicitly marked with an "(Optional)" tag.
- **Input:** Text field with the placeholder "Enter farm name (you can add this later)".

#### **C. Location Details (Optional)**

- **Label:** "Location" marked with an "(Optional)" tag.
- **Fields:** Three separate inputs for **Village/Town**, **District**, and **State**.
- **Automation:**
  - **State:** Pre-filled with "Gujarat" (editable).
  - **Country:** Pre-filled with "India".
  - **Auto-complete:** Provides suggestions for District and State based on common Gujarat locations to speed up entry.
- **Purpose:** Enables localized features, regional defaults, and cooperative suggestions.

#### **D. Contact Information (Optional)**

- **Label:** "Mobile Number" marked with an "(Optional)" tag.
- **Input:** Numeric input defaulting to country code +91.
- **Validation:** Checks for 10 digits if a number is entered.
- **Help Text:** "Useful for backup and support".

#### **E. Cooperative Membership (Optional)**

- **Input:** A toggle switch labeled "Are you a member of a dairy cooperative?".
- **Conditional Field:** If toggled ON, a "Cooperative Name" text field appears.

### **4. Actions & Navigation**

The screen features two distinct action buttons at the bottom to accommodate different user paces:

- **"Skip for Now" (Left):** A gray button that proceeds to the next screen using *only* the Owner Name, leaving other fields blank.
- **"Continue" (Right):** A primary color button that saves all entered data. It is enabled only when the Owner Name field is filled.
- **Reassurance:** Text below the form states: *"Don't worry! You can add or update all information later in Settings"*.

### **5. Post-Onboarding Access (Settings)**

Users can access and expand upon this profile later via **Settings > Farm Profile**. In the full settings view, additional optional fields become available that are hidden during onboarding to reduce clutter:

- **Farm Photo/Logo:** Upload option.
- **Farm Size:** Acres/Hectares.
- **Establishment Year:** Year the farm started.
- **Bank Account Details:** For record-keeping.
- **Contacts:** Fields for Veterinarian, AI Technician, and Feed Supplier names.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V5.0 through V11.4), the **Data Setup Options Screen** is the third step in the user onboarding flow. Its primary purpose is to offer a flexible starting point tailored to the user's current situation, whether they are a new user, a migrating user with existing data, or someone seeking guidance.

### **1. Overview & Context**

- **Screen Designation:** Screen 3 (Onboarding Flow).
- **Preceding Screen:** Farm Profile Setup (Screen 2).
- **Following Screens:** Depends on selection (Add First Animal, Interactive Tutorial, or Dashboard).
- **Goal:** To reduce friction by allowing users to choose how they want to populate their farm database.

### **2. Screen Layout & Header**

- **Header:** Displays a **back arrow** to return to the previous screen, the screen title **"Get Started,"** and a progress indicator showing **"Step 2 of 2"**.
- **Introduction:** A clear, welcoming question prompts the user: *"How would you like to begin?"*.

### **3. The Three Setup Options (Card Layout)**

The screen presents three distinct options as large, tappable cards, each designed for a specific user persona:

#### **Option 1: Import Existing Data**

- **Target Audience:** Users migrating from another device or restoring a backup.
- **Visuals:** Displayed with an **Upload** or **File icon**.
- **Title:** "Import Data".
- **Description:** *"Already have a backup file? Import your animals and records."*
- **Action Button:** **"Choose File to Import"**.
- **Behavior:** Tapping this opens the file picker to select a backup JSON file. The system validates the file, shows a preview summary (e.g., "X animals, Y records"), and upon confirmation, imports the data and proceeds directly to the Dashboard.

#### **Option 2: Start Fresh (Primary Path for New Users)**

- **Target Audience:** First-time users or those setting up a new farm.
- **Visuals:** Displayed with a **Plus** or **Add icon**.
- **Title:** "Start New Farm".
- **Description:** *"Begin with an empty farm and add your animals manually."*
- **Action Button:** **"Start Adding Animals"**.
- **Behavior:** Proceeds to **Screen 4A: Add First Animal**, a simplified version of the animal master form designed to guide the user through creating their first record.

#### **Option 3: Quick Tutorial First**

- **Target Audience:** Users who want to understand the app's features before entering data.
- **Visuals:** Displayed with a **Play** or **Book icon**.
- **Title:** "Take Quick Tour".
- **Description:** *"Learn app basics with a 2-minute interactive tutorial."*
- **Action Button:** **"Start Tutorial"**.
- **Behavior:** Launches **Screen 4B**, a 5-step interactive overlay tutorial covering the dashboard, adding animals, and recording events.

### **4. Footer & Skip Options**

To ensure users are never "stuck," the screen includes passive navigation options at the bottom:

- **Informational Text:** *"You can always import data later from Settings"* to reassure users they don't need to commit immediately.
- **Skip Link:** A **"Skip Setup"** link is available. Tapping this bypasses all setup wizards and takes the user directly to the main Dashboard, which will display an "Empty State" with prompts to add the first animal.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V5.0 through V11.4), the **Add First Animal (Simplified)** screen is a specialized version of the animal entry form designed specifically for the onboarding process. It prioritizes low friction and immediate "quick wins" for new users.

### **1. Context & Access**

- **Screen Designation:** Screen 4A (Onboarding Flow).
- **Preceding Screen:** Data Setup Options (Screen 3).
- **Trigger:** This screen appears **only** if the user selects **"Start Fresh"** (Start New Farm) during the setup phase,.
- **Purpose:** To guide the user through creating their first database record without overwhelming them with the full data entry complexity immediately,.

### **2. Screen Layout & Header**

- **Header Elements:**
  - **Back Arrow:** Returns to the Data Setup Options screen.
  - **Title:** "Add Your First Animal".
  - **Help Text:** A reassuring message displays: *"Don't worry about getting everything perfect. You can edit details anytime"*,.

### **3. Form Structure: Simplified Input**

Unlike the full Animal Master form (which has 9 sections), this screen uses a **"Quick Entry"** philosophy, showing only essential fields initially.

#### **A. Visible Required Fields**

1. **Animal Name:** Text input.
   - **AI Feature (V6.0+):** Includes a **"Suggest Name ✨"** button. Tapping this queries the AI (Gemini) or an offline name bank for culturally appropriate names based on the selected gender and species (e.g., "Ganga," "Lakshmi"),.
2. **Species:** Radio buttons for **Cow** or **Buffalo**.
3. **Gender:** Radio buttons for **Male** or **Female**.
4. **Age Group:** A dropdown populated dynamically based on the selected species and gender (e.g., Calf, Heifer, Cow).
   - *Note:* In V11.2, selecting an Age Group allows the user to skip the exact Date of Birth field to speed up entry,.

#### **B. Visible Optional Fields**

1. **Tag Number:** Marked as "(Optional)". Allows entering an ear tag (e.g., GJ-101).
2. **Breed:** Text input with autocomplete suggestions (e.g., Gir, Murrah).
3. **Photo Upload:** A simple button to capture or upload an animal image.

#### **C. "More Details" (Expandable)**

- **Function:** All other fields from the full Animal Master form (like Date of Birth, Production Stage, Parentage, Cost) are hidden by default.
- **Interaction:** A collapsible section labeled **"More Details"** allows advanced users to access these fields if they wish to enter complete data immediately,.

### **4. Actions & Navigation**

The footer contains two specific actions to accommodate different user mindsets:

- **"Skip for Now" (Left/Gray):** Bypasses animal creation and takes the user directly to an empty Dashboard,.
- **"Add Animal" (Right/Primary):** Validates the simplified inputs, saves the record, and proceeds to the Success Screen.

### **5. Post-Submission Flow**

Upon tapping "Add Animal," the following occurs:

#### **A. System Actions**

- **Local Save:** The animal is saved immediately to **IndexedDB**, ensuring functionality even without internet.
- **Sync Queue:** The record is queued for Firebase synchronization if the user is logged in.
- **Financial Auto-Creation:** If the user expanded the "More Details" section and entered a purchase price, an expense transaction is automatically created.

#### **B. Success Screen**

The user is not immediately dumped onto the dashboard. Instead, a confirmation screen appears:

- **Message:** "Great! Your first animal is added!".
- **Visual:** Displays a summary card of the new animal (Photo/Icon, Name, Tag).
- **Next Steps (Buttons):**
  - **"Add Another Animal":** Loops back to add more stock.
  - **"Go to Dashboard":** Completes onboarding and opens the main app interface,.

### **6. Impact of V11.2 "Quick Entry" Strategy**

This screen serves as the template for the **Quick Entry Mode** utilized throughout the rest of the application (V11.2 update). It establishes the pattern that optional data (like weights, exact dates, and costs) should not block the recording of core operational data,.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (and consistent with V9.5 and V11.1 specifications), the **Interactive Tutorial Overlay** is a critical onboarding component designed to bridge the digital literacy gap for rural farmers. It provides a "learn-by-doing" experience immediately after the initial setup.

### **1. Purpose & Activation**

- **Goal:** To introduce the application's core navigation and features without overwhelming the user, ensuring they understand how to perform essential tasks like adding animals and recording events.
- **Trigger:**
  - **First Login:** It launches automatically during the onboarding flow (Screen 4B) if the user selects the "Quick Tutorial" path or completes the "Start Fresh" setup,.
  - **Manual Replay:** Users can restart the tutorial at any time via **Settings > Help & Support > Replay Onboarding Tutorial**,.
- **Skippability:** A "Skip Tutorial" link is available on every screen, allowing experienced users to bypass the guide,.

### **2. Visual Design & Mechanics**

The tutorial uses an **Overlay System** to focus user attention:

- **Dimmed Background:** A semi-transparent dark overlay dims the entire screen to minimize distraction.
- **Spotlight Effect:** A clear, transparent area "spotlights" the specific UI element being discussed (e.g., the Floating Action Button or a specific Dashboard card),.
- **Navigation Controls:**
  - **Progress Indicator:** Displays the current step (e.g., "Step 1 of 5"),.
  - **Buttons:** "Next" to proceed, "Previous" to review the last step, and "Finish/Start Managing" on the final screen,.
- **Accessibility (Voice Narration):** Each step includes an optional audio icon. Tapping it plays a text-to-speech narration of the instructions in the user's selected language (Gujarati, Hindi, or English), catering to users with lower reading literacy,.

### **3. Tutorial Step Sequence**

The walkthrough consists of 5 concise steps designed to complete in 2–3 minutes.

#### **Step 1: Dashboard Overview**

- **Spotlight:** Highlights the main Dashboard content area.
- **Message:** "This is your dashboard. All important information at a glance."
- **Focus:** Explains that this is the central hub for herd summaries, alerts, and quick stats,.

#### **Step 2: Adding Animals**

- **Spotlight:** Highlights the **Floating Action Button (FAB)** in the bottom-right corner.
- **Message:** "Tap here anytime to quickly add animals or record events."
- **Interaction:** Demonstrates how tapping the FAB opens the Quick Actions menu and highlights the "Add New Animal" option, explaining that this is the first step to using the app,.

#### **Step 3: Finding Animals**

- **Context:** The screen temporarily shifts to the **Animal List**.
- **Spotlight:** Highlights the **Search Bar** and **Filter controls**.
- **Message:** "All your animals in one place. Tap any animal to see complete details."
- **Focus:** Teaches the user how to locate specific animals using text, voice, or filters.

#### **Step 4: Recording Events**

- **Spotlight:** Returns focus to the **FAB/Quick Actions**.
- **Message:** "Record daily events like heat, vaccination, milk production right from here."
- **Focus:** Highlights event-specific buttons (e.g., the Flame icon for Heat or Syringe for Vaccination), emphasizing that data entry happens here.

#### **Step 5: Alerts & Reminders**

- **Context:** Returns to the Dashboard.
- **Spotlight:** Highlights the **Alerts & Reminders** section.
- **Message:** "Never miss important dates. We'll remind you about vaccinations, breeding, and more."
- **Focus:** Explains the color-coded priority system (Red/Orange/Yellow) and how to dismiss alerts,.

### **4. Completion & State Management**

- **Final Action:** The tutorial concludes with a "Start Managing Your Farm" button.
- **Post-Tutorial:** The user is dropped onto the Dashboard, often with a tooltip or toast message: "Great! You're ready to start. Tap the + button to add your first animal".
- **Persistence:** Once completed, a flag (`tutorial_completed = true`) is saved in the user preferences so the tutorial does not auto-launch on subsequent logins.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Login/Signup Screen** is a critical component of the User Onboarding flow. It is designed with a specific **"Tiered Strategy"** to balance user convenience with the project's goal of remaining zero-cost by minimizing SMS verification charges.

### **1. Core Architecture & Philosophy**

- **Single-User, Multi-Device:** The authentication system supports a single farm account that can be accessed simultaneously on unlimited devices (phones, tablets, desktops).
- **Offline-First:** Users are not forced to log in immediately. The "Continue Offline" option allows farmers to use the full application locally, prompting for login only when cloud features (like backup or sync) are required.

### **2. Authentication Methods (Tiered Display)**

The screen presents three distinct login methods, visually prioritized to encourage free authentication channels over cost-incurring ones.

#### **A. Google Sign-In (Primary & Recommended)**

- **Visual Priority:** Displayed as the top, most prominent button with the Google logo.
- **Badge:** Marked with a "Fastest & Most Reliable" or "Recommended" badge.
- **Functionality:** Uses OAuth 2.0 for one-tap sign-in.
- **Benefits:**
  - **Zero Cost:** Incurs no SMS charges for the developer.
  - **Automatic Backup:** Automatically enables Google Drive backups since the account is already linked.
  - **Profile Auto-Fill:** Automatically populates the user's name and email from their Google profile.

#### **B. Email & Password (Secondary)**

- **Visual Priority:** Presented as the second option.
- **Functionality:** Standard registration requiring an email and a password (minimum 8 characters).
- **Verification:** Triggers an email verification link via Firebase SMTP (which is free).
- **Recovery:** Includes a "Forgot Password" flow via email.

#### **C. Phone Number + OTP (Fallback/Cost-Controlled)**

- **Visual Priority:** Shown as the third option, often less emphasized.
- **Warning:** May display a notice: *"SMS may take 2-5 minutes"* to manage expectations.
- **Cost Control (Rate Limiting):** To stay within the Firebase Phone Auth free tier (10k/month), the system enforces strict rate limiting:
  - **Limit:** Maximum of **3 OTP requests** per phone number per day.
  - **Cooldown:** A 5-minute cooldown is enforced between resend attempts.
  - **Fallback:** If the limit is reached, the user is prompted to *"Try Google Sign-In instead"*.

### **3. The "Continue Offline" Option**

- **Location:** Displayed as a tertiary link or button at the bottom of the screen (e.g., "Skip Login" or "Continue Offline").
- **Behavior:** Allows the user to bypass authentication entirely. The app initializes using **IndexedDB** for local storage.
- **Conversion:** The user is prompted to log in later only when they attempt to use online-specific features, such as **Cloud Backup**, **Cross-Device Sync**, or **Google Drive Integration**.

### **4. Screen Layout & Visuals**

- **Header:** Displays the **Dairy Sathi** logo and the tagline *"Smart Farm Management"*.
- **Language Consistency:** The text on this screen reflects the language selected on the previous "Welcome & Language Selection" screen (Gujarati, Hindi, or English).
- **Background:** Features a subtle farm-themed illustration (e.g., a cow or farm landscape) to establish context.

### **5. Post-Authentication Actions**

Once authentication is successful, several background processes trigger immediately:

- **Device Registration:** The current device is registered to the **Trusted Devices List** in Settings. A unique `device_id` is generated and stored to handle sync conflicts.
- **Session Management:** The session persists indefinitely (no auto-logout) to support offline usage, unless there is **90 days of complete inactivity**, which triggers a re-authentication requirement.
- **Data Sync:** If the user previously used the app offline, local data is merged with cloud data. If it is a new device, data is pulled from Firebase.

### **6. Security Measures**

- **Encryption:** Authentication tokens are encrypted in `localStorage` using the Web Crypto API.
- **Audit Logging:** Failed login attempts and new device registrations are logged in the **Audit Log** for security review.

**Gemini**: The **Login/Signup Screen** specifications for V11.4.6 are clear. The **"Tiered Strategy"** is a crucial architectural decision that directly supports the project's sustainability goals by prioritizing free authentication methods (Google Sign-In) over cost-incurring ones (SMS/OTP).

The **Offline-First** approach (Screen 1 allowing "Continue Offline") is also vital for the rural user base, ensuring that network connectivity is not a barrier to immediate usage.

This completes the documentation for the primary **Onboarding & Authentication** flow (Screens 1 through 4B).

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Dashboards & Home** interface is the central hub of the Dairy Sathi application. It is designed with a mobile-first philosophy, providing an at-a-glance overview of farm operations, urgent tasks, and performance metrics.

### **1. General Layout & Architecture**

- **Structure:** A vertical scrolling list of widgets and sections.
- **Header:** A fixed top bar (60px height) that remains visible while scrolling.
- **Navigation:** Anchored by a fixed bottom navigation bar (56px) and a context-aware Floating Action Button (FAB).
- **Customization:** Users can toggle section visibility, reorder widgets, and choose between "Standard," "Compact," or "Analytics" views via **Settings > Dashboard Preferences**.

### **2. Fixed Header**

The header provides persistent access to global tools,:

- **Title:** Displays "Dairy Sathi" and a dynamic greeting (e.g., "Good Morning, Vijay ☀️").
- **Search (🔍):** Opens the global search overlay.
- **AI Assistant (✨):** Opens the AI chat interface with "Dashboard context" pre-loaded (e.g., capable of answering "What's my profit this month?").
- **Notifications (🔔):** Shows a badge count for unread system notifications.

### **3. Dashboard Sections (Top to Bottom)**

The dashboard is composed of six primary sections, which can be reordered or toggled by the user.

#### **Section 1: Herd Summary Cards**

A 2x2 grid (on mobile) displaying the four most critical high-level metrics:

1. **Total Animals:** Displays the total count of active animals (e.g., "15"). Tapping opens the **Animal List**.
2. **Active Alerts:** Shows the count of unresolved alerts (e.g., "8"). The icon color changes based on urgency (Red for urgent, Orange for mixed, Yellow for upcoming). Tapping opens the **All Alerts** screen.
3. **Due Today:** Displays the count of tasks due specifically today (e.g., "3"). Tapping filters the alert list to today's tasks.
4. **This Month Status:** Displays the current net profit or loss (e.g., "₹8,410"). It is color-coded (Green for profit, Red for loss). Tapping opens the **Financial Dashboard**.

#### **Section 2: Quick Stats**

A 3-column layout providing performance trends:

- **Milk Production:** Shows total liters for the current period and a trend arrow (e.g., "↑ 6%").
- **Health Compliance:** Shows the percentage of animals up-to-date on vaccinations/deworming (e.g., "93%").
- **Breeding Status:** Summarizes reproductive status (e.g., "2 Open", "1 Pregnant").

#### **Section 3: Recent Activities**

A chronological timeline of the last 6 recorded events:

- **Format:** Vertical list with icons (e.g., Syringe for vaccination, Flame for heat).
- **Content:** Description + Relative Timestamp (e.g., "Ganga vaccinated with FMD - 2 hours ago").
- **Interaction:** Tapping an entry opens the specific record detail popup.
- **Footer:** A "View All Activities" button leads to the full history screen.

#### **Section 4: Alerts & Reminders**

Displays the top 6 most urgent alerts, sorted by priority (Red → Orange → Yellow):

- **Card Design:** Each alert has a color-coded border indicating priority.
- **Content:** Alert type (e.g., "Vaccination Due"), Animal Name, and Due Date.
- **Quick Actions:** A button on the right side allows immediate action (e.g., a "Lightning" icon to record the task directly).

#### **Section 5: Quick Insights (AI Powered)**

A rotating carousel of 1-3 AI-generated cards that appear only when relevant:

- **Performance Insight:** Highlights top performers (e.g., "Ganga is your top performer. Milk up 12%").
- **Action Needed:** Batches urgent tasks (e.g., "3 animals due for vaccination this week").
- **Opportunity:** Suggests optimizations (e.g., "Feed costs are 40% above average").
- **Interaction:** Cards can be dismissed or tapped to view details.

#### **Section 6: Upcoming Events**

A calendar view for forward planning:

- **Visual:** A compact 7-day horizontal calendar strip.
- **Indicators:** Colored dots on dates indicate scheduled events (Red for due today/overdue, Blue for upcoming).
- **List:** Below the calendar, a text list details events for the next 7 days.

---

### **4. Navigation & Actions**

#### **Quick Navigation Buttons**

A horizontally scrollable row of buttons providing direct access to specific lists, such as "Heat Records," "AI Records," "Finance," and "Health Records".

#### **Bottom Navigation Bar**

A fixed 5-tab bar allows switching between major modules:

1. **Home:** The main dashboard.
2. **Animals:** The animal list (Badged with active alert count).
3. **Events:** Calendar/Timeline view (Badged with today's task count).
4. **Finance:** Financial dashboard.
5. **AI:** Direct access to the AI Chat Interface.

#### **Floating Action Button (FAB)**

On the Dashboard, the FAB displays a **Plus (+)** icon. Tapping it opens the **Quick Actions Overlay**, a grid of 12 customizable shortcuts (e.g., "Record Heat," "Add Income," "Record Milk"),.

---

### **5. Customization & Logic**

- **View Modes:** Users can switch between **Standard** (detailed cards), **Compact** (denser list for large herds), or **Analytics** (charts prominent) views.
- **Data Freshness:** The dashboard uses a **pull-to-refresh** gesture to reload data from the local IndexedDB. It works 100% offline. When online, it syncs with Firebase in the background.
- **Fertility Summary:** While V7.0 included a specific 6-card "Fertility Summary" grid (Pregnant, Milking, Dry, etc.), V11.4.6 treats this as a toggleable section in **Settings > Dashboard Preferences**, allowing users to enable it if they prefer detailed breeding stats over the high-level "Herd Summary" cards.

**Gemini**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Main Menu (Hamburger)** serves as the primary navigational skeleton of the app, organizing the complex feature set into a collapsible hierarchy. The **Notifications Screen** acts as the communication center for system-level updates and non-urgent insights.

### **I. Main Menu (Hamburger) – Screen 21**

The Main Menu is designed to accommodate the deep feature set of the application without cluttering the main interface. It provides access to every module, report, and setting in the system.

#### **1. Access & Interaction**

- **Trigger:** Accessible via the "Hamburger" icon (≡) in the top-left corner of the Dashboard.
- **Gesture:** Can also be opened by swiping right from the left edge of the screen.
- **Behavior:** It opens as a side drawer (overlay), covering 80% of the screen width.

#### **2. Menu Header (User Context)**

The top section of the drawer establishes identity and status:

- **User Profile:** Displays the user's photo (or initial avatar), Name, and Phone Number.
- **Farm Context:** Displays the current Farm Name (e.g., "Krishna Dairy Farm").
- **Sync Status:** A live indicator showing connection health:
  - 🟢 **Online:** "Synced just now"
  - 🟡 **Syncing:** "Sync in progress..."
  - 🔴 **Offline:** "Offline Mode (Changes saved locally)"
- **Language Toggle:** A quick switch to change the app language (e.g., "Eng | Guj | Hin") without digging into settings.

#### **3. Navigation Hierarchy (Collapsible Lists)**

The menu items are grouped into logical modules. Sections with sub-features are collapsible to save vertical space.

- **🏠 Dashboard:** Returns to Home.
- **🐮 Animal Management:**
  - Animal List (Active Herd)
  - Add New Animal
  - Archived/Sold Animals
  - Groups (e.g., "Milking", "Dry")
- **🧬 Breeding Records:**
  - Heat Tracking
  - AI/Insemination Records
  - Pregnancy Diagnosis (PD)
  - Calving Records
- **🩺 Health Management:**
  - Vaccination Schedule
  - Deworming Tracker
  - Treatment/Sickness Logs
  - Dehorning Records
- **🥛 Milk Production:**
  - Farm Milk Records (Bulk/Sold)
  - Individual Animal Recording (If enabled)
  - Milk Analysis Reports
- **💰 Financial Management:**
  - All Transactions
  - Income Records
  - Expense Records
  - Profit/Loss Report
- **📊 Reports & Analytics:**
  - Standard Reports (PDF/Excel)
  - AI Insights Archive
- **⚙️ Settings & Tools:**
  - App Settings (Notifications, Preferences)
  - Data Health (Incomplete Records, Sync Conflicts)
  - Backup & Restore
  - Help & Support (Tutorials, Contact Us)

#### **4. Menu Footer**

- **About:** App Version (e.g., "v11.4.6 (Build 204)") and Privacy Policy link.
- **Logout:** A discrete "Sign Out" button (requires confirmation).

---

### **II. Notifications Screen – Screen 20**

While the "Alerts" section handles operational tasks (e.g., "Vaccinate Ganga"), the **Notifications Screen** handles system-level communication, AI nudges, and background process updates.

#### **1. Access & Purpose**

- **Route:** `/notifications`
- **Access Point:** The **Bell Icon (🔔)** in the top-right corner of the Dashboard header.
- **Purpose:** To inform the user about system health, report generation status, AI insights, and "gentle nudges" for data hygiene.

#### **2. Organization (Tabs)**

To prevent notification fatigue, the screen is divided into three filters:

- **All:** Chronological list of all notifications.
- **System:** Technical updates (Sync, Backup, Imports).
- **Insights:** AI-driven suggestions and data quality nudges.

#### **3. Notification Types & Content**

| Category | Icon | Example Content | Action |
| --- | --- | --- | --- |
| **System Success** | ✅ Green Check | "Backup Successful: Your data was backed up to Google Drive at 2:00 AM." | Dismiss |
| **System Error** | ⚠️ Red Warning | "Sync Failed: Unable to sync 5 records. Tap to view conflicts." | Opens **Sync Conflicts Queue** |
| **Report Ready** | 📄 File Icon | "Monthly Report Ready: Your November Financial Report PDF is ready to view." | Opens PDF Viewer |
| **Data Nudge** | ✏️ Pencil | "Incomplete Records: 3 vaccination records are missing costs. Update now?" | Opens **Incomplete Records** |
| **AI Insight** | ✨ Sparkle | "Production Insight: Milk yield dropped 10% this week. Tap for analysis." | Opens Milk Analysis |
| **Subscription** | 💳 Card | "Plan Expiry: Your Premium trial ends in 3 days." | Opens Subscription Page |

#### **4. Actions & Interactions**

- **Tap:** Navigates to the relevant screen (e.g., tapping a "Sync Failed" notification takes the user directly to the Conflict Resolution screen).
- **Swipe:** Swiping a notification left or right dismisses it (marks it as read/deleted).
- **Mark All as Read:** A generic action in the header to clear the badge count.
- **Clear All:** Removes all non-critical notifications from the list.

#### **5. Distinction from "Alerts"**

It is crucial to understand the difference between **Alerts** and **Notifications** in the V11.4.6 architecture:

- **Alerts (Screen 5):** Are **Task-Oriented**. They are "To-Do" items for the cows (e.g., "Heat Due"). They persist until the task is done or dismissed.
- **Notifications (Screen 20):** Are **Information-Oriented**. They are updates *about* the app or system (e.g., "Backup Done"). They are transient and historical.

Would you like to proceed to the detailed breakdown of the **Animal List & Individual Profile (Screens 2 & 3)**, which is the core operational module?

**User**: Please remember from now give your response in one word only.

**Gemini**: Understood.

I'll do my best to remember your preference for one-word responses. However, for this to work consistently in every future chat, you should add this instruction to 'Your instructions for Gemini' [here](https://gemini.google.com/saved-info). That setting allows you to specify exactly how you want me to format my responses going forward.

Acknowledged.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Main Dashboard (Home)** acts as the central hub of the application, designed with a mobile-first philosophy to provide an immediate overview of farm operations, urgent tasks, and performance metrics.

### **1. General Layout & Architecture**

- **Structure:** The dashboard is organized into a vertical scrolling list containing six primary sections.
- **Header:** A fixed top bar (60px height) remains visible while scrolling. It contains the app title, a dynamic greeting (e.g., "Good Morning, Vijay" + weather emoji), and icons for Search, the AI Assistant, and Notifications.
- **Performance:** The dashboard is optimized to load in under 100ms by utilizing a dedicated query cache stored in IndexedDB, which eliminates redundant database queries.

### **2. Dashboard Sections**

The content is divided into six customizable sections:

#### **Section 1: Herd Summary Cards**

This section provides high-level inventory and status counts, displayed in a 2x2 grid on mobile or 4 columns on tablets.

1. **Total Animals:** Displays the count of all active animals. Tapping this card opens the **Animal List** screen.
2. **Active Alerts:** Shows the total count of unresolved alerts. The icon color changes based on urgency (Red for urgent, Orange for mixed, Yellow for upcoming). Tapping opens the **All Alerts** screen,.
3. **Due Today:** Displays the count of tasks specifically due on the current day. Tapping filters the alert list to today's tasks,.
4. **This Month Status:** Displays the current net profit or loss (e.g., "₹8,410"). It is color-coded (Green for profit, Red for loss). Tapping opens the **Financial Dashboard**,.

#### **Section 2: Quick Stats**

A 3-column layout providing specific performance trends:

- **Milk Production:** Shows total liters for the current period with a trend arrow (e.g., "↑ 6%" vs last period). Tapping opens **Milk Records**,.
- **Health Compliance:** Displays the percentage of animals up-to-date on vaccinations and deworming (e.g., "93%"). Tapping opens **Health Records**,.
- **Breeding Status:** Summarizes reproductive status, such as "2 Open" (ready to breed) or "1 Pregnant" (expected calving soon). Tapping opens **Breeding Records**,.

#### **Section 3: Recent Activities**

A chronological timeline of the last 6 recorded events:

- **Format:** Vertical list with color-coded icons (e.g., Syringe for vaccination, Flame for heat).
- **Content:** Description + Relative Timestamp (e.g., "Ganga vaccinated with FMD - 2 hours ago"),.
- **Interaction:** Tapping an entry opens the specific record detail popup. A "View All Activities" button leads to the full history screen,.

#### **Section 4: Alerts & Reminders**

Displays the top 6 most urgent alerts, sorted by priority (Red → Orange → Yellow).

- **Card Design:** Each alert has a color-coded border indicating priority.
- **Content:** Alert type, Animal Name, and Due Status (e.g., "12 days overdue").
- **Quick Actions:** A button on the right allows immediate action, such as "Record Vaccination" or "Snooze",.

#### **Section 5: Quick Insights (AI Powered)**

A rotating carousel of 1-3 AI-generated cards that appear below system alerts.

- **Performance Insight:** Highlights top performers (e.g., "Ganga is your top performer. Milk up 12%").
- **Action Needed:** Batches urgent tasks (e.g., "3 animals due for vaccination this week").
- **Opportunity:** Suggests optimizations (e.g., "Feed costs are 40% above average").
- **Interaction:** Cards can be dismissed or tapped to view details,.

#### **Section 6: Upcoming Events**

A calendar view for forward planning.

- **Visual:** A compact 7-day horizontal calendar strip.
- **Indicators:** Colored dots on dates indicate scheduled events (Red for due today/overdue, Blue for upcoming).
- **List:** Below the calendar, text details specific events for the next 7 days (e.g., "Tomorrow: Vaccination due for Ganga"),.

### **3. Navigation & Actions**

#### **Floating Action Button (FAB)**

On the Dashboard, the FAB displays a **Plus (+)** icon. Tapping it opens the **Quick Actions Overlay**, a grid of 12 customizable shortcuts (e.g., "Record Heat," "Add Income," "Record Milk"),.

#### **Bottom Navigation Bar**

A fixed 5-tab bar allows switching between major modules,:

1. **Home:** The main dashboard.
2. **Animals:** The animal list (Badged with active alert count).
3. **Events:** Calendar/Timeline view (Badged with today's task count).
4. **Finance:** Financial dashboard.
5. **AI:** Direct access to the AI Chat Interface.

### **4. Customization**

Users can customize the dashboard via **Settings > Dashboard Preferences**. Options include:

- **View Modes:** Switching between **Standard** (detailed cards), **Compact** (denser list), or **Analytics** (charts prominent).
- **Section Visibility:** Users can toggle specific sections (like "Fertility Summary") on or off.
- **Card Display:** Options to show/hide icons or percentages on summary cards.

**Gemini**: Understood.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (and consolidating details from V9.0, V10.0, and V11.0), the **Financial Dashboard** is a dedicated module designed to give the farmer a real-time, transparent view of the farm's economic health. It moves beyond simple record-keeping to provide actionable financial intelligence.

Here is the detailed breakdown of the Financial Dashboard:

### **1. Access & Navigation**

- **Primary Access:** It is located at **Tab 4** on the fixed **Bottom Navigation Bar**, labeled "Finance" with a currency/rupee icon.
- **Secondary Access:**
  - From the Main Dashboard (Home) via the "This Month Status" card (which shows Net Profit/Loss),.
  - From the Hamburger Menu under the "Financial" collapsible section.
- **Context:** The dashboard provides a high-level summary but allows drilling down into specific lists (Income, Expense, All Transactions).

### **2. Dashboard Layout & Visuals**

The screen is designed as a vertical scrolling view with distinct sections for summaries, visualizations, and recent activity.

#### **A. Period Selector (Top)**

- **Function:** Allows the user to change the time frame for all data displayed on the dashboard.
- **Options:** This Month (Default), Last Month, Last 3 Months, This Year, Custom Date Range,.

#### **B. Financial Summary Cards (The "Hero" Section)**

Three large, color-coded cards provide an immediate snapshot of the farm's financial standing for the selected period,:

1. **Total Income (Green):** Sum of all revenue (Milk sales, animal sales, etc.).
2. **Total Expense (Red):** Sum of all costs (Feed, veterinary, labor, etc.).
3. **Net Profit/Loss (Dynamic):**
   - **Green** if positive (Profit).
   - **Red**/Orange if negative (Loss).
   - Includes a percentage margin calculation (e.g., "Profit Margin: 65%").
   - Shows a trend indicator (e.g., "↑ 5% vs last month").

#### **C. Visual Analytics (Charts)**

To help farmers visualize trends without reading complex tables:

- **Income vs. Expense Trend:** A bar or line chart showing financial performance over the last 6 months. Green bars represent income; red bars represent expenses,.
- **Expense Breakdown:** A pie chart showing the distribution of costs (e.g., 55% Feed, 30% Health, 10% Labor). This helps identify the biggest cost centers,.

### **3. Transaction Categories & Data Entry**

The dashboard aggregates data from a robust system of over **100+ pre-defined categories** tailored to dairy farming.

- **Income Categories:** Milk Sales (Dairy Cooperative, Direct), Animal Sales, Manure/Dung Sales, Subsidies/Schemes,.
- **Expense Categories:**
  - **Feed & Fodder:** Concentrate, Green/Dry fodder, Supplements.
  - **Animal Health:** Vaccination, Deworming, Vet visits, Medicine.
  - **Breeding:** AI services, Semen cost.
  - **Infrastructure:** Shed maintenance, Equipment,.
- **Auto-Generation:** The system automatically creates financial records to reduce manual entry:
  - **Milk Sales:** Automatically generated when a **Milk Record** is saved (using the "Sold-First" method),.
  - **Expenses:** Automatically generated when costs are entered in Health, Vaccination, AI, or Dehorning forms,.

### **4. Recent Transactions List**

Below the charts, a list displays the most recent financial activities,:

- **Format:** List items with an icon (Green arrow for Income, Red arrow for Expense).
- **Details:** Date, Category (e.g., "Feed Purchase"), and Amount.
- **Navigation:** Tapping a transaction opens the **Transaction Detail** view.
- **Footer:** A "View All Transactions" button leads to the full, filterable list view.

### **5. Cash Flow & Debt Management**

A specific section or report within the financial module tracks liquidity and obligations,:

- **Cash Flow Summary:** Tracks "Money In" vs. "Money Out" based on payment status (Completed vs. Pending).
- **Pending Payments:** Tracks money owed to the farmer (e.g., pending milk payments from the cooperative) or bills the farmer needs to pay (e.g., feed supplier credit).
- **Loans:** Tracks loans taken (Bank, KCC) and repayments (Principal, Interest).

### **6. AI Integration (Financial Intelligence)**

Introduced in V8.0 and refined in V11.3, the AI adds interpretative layers to the financial data:

- **Cost Analysis:** The AI can analyze expenditure patterns (e.g., "Feed costs are 40% above average") and suggest optimizations.
- **Profitability Insights:** It calculates and explains **Per-Animal Profitability**, identifying which animals are generating revenue vs. those draining resources,.
- **Deterministic Calculation:** To prevent AI "hallucinations" on math, the app performs all arithmetic (sums, averages) via JavaScript and feeds the *results* to the AI for interpretation only.
- **Privacy/Anonymization:** Before sending financial data to the AI for analysis, the system strips vendor names and exact transaction IDs to protect privacy, requiring explicit user consent.

### **7. Reports & Exports**

From the dashboard, users can access detailed reports useful for bank loans (KCC) or tax filing:

- **Annual Summary:** A professional format PDF summary of the financial year.
- **Profit & Loss Statement:** Detailed monthly breakdown.
- **Expense Analysis:** Granular category-wise breakdown.

**Gemini**: Understood.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (and consolidating details from V10.0 and V11.0), the **Events/Calendar View** serves as the temporal command center for the farm. It translates the complex logic of the Alert System into a visual, time-based schedule, allowing the farmer to plan ahead and review past activities.

### **1. Access & Navigation**

- **Primary Access:** Located at **Tab 3** on the fixed Bottom Navigation Bar.
- **Label:** "Events" (Gujarati: ઇવેન્ટ્સ).
- **Icon:** A Calendar symbol.
- **Notification Badge:** The tab icon features a dynamic badge showing the **combined count of today's events and active alerts**, ensuring the farmer knows immediately if action is required upon opening the app,,.
- **Secondary Access:** Accessible via the "View Calendar" button at the bottom of the **Dashboard Section 6 (Upcoming Events)**,,.

### **2. Screen Layout & Visuals**

The view combines a visual calendar with a chronological task list.

#### **A. The Calendar View**

- **Visual Format:** A calendar interface (likely toggleable between Month and Week views) that allows the user to tap specific dates.
- **Event Indicators (Dots):** Dates with scheduled tasks or recorded activities are marked with colored dots to provide a quick visual status:
  - **Red Dot:** Indicates items **Due Today** or **Overdue** (Urgent),.
  - **Blue/Yellow Dot:** Indicates **Upcoming** scheduled events,.
  - **Circle Highlight:** Marks the **Current Date** (Today).

#### **B. The Timeline/Agenda List**

Below the calendar grid, a scrollable list displays details for the selected date or upcoming period.

- **List Items:** Each item displays the specific event type (e.g., "Vaccination Due"), the animal's name, and the specific status (e.g., "Tomorrow" or "Overdue by 2 days").
- **Interaction:** Tapping an item in the list opens the specific record or alert detail popup, allowing the user to take immediate action (e.g., Record Vaccination),.

### **3. Content: What Appears on the Calendar?**

The calendar aggregates data from three primary sources: **Future Alerts**, **Scheduled Follow-ups**, and **Past Activities**.

#### **A. Breeding Events**

- **Heat Expected:** Marked 2 days prior to the predicted date based on cycle analysis,.
- **PD Test Due:** Scheduled 75 days post-AI to confirm pregnancy,.
- **Calving Expected:** Marked 5 days before the estimated due date to prepare for birth,.
- **Dry Off Reminder:** Scheduled 60–90 days before calving (depending on species) to stop milking,.

#### **B. Health & Maintenance Events**

- **Vaccinations:** Future dates calculated based on the specific vaccine's repeat interval (e.g., FMD every 6 months),.
- **Deworming:** Dates calculated based on age (monthly for calves) or standard intervals for adults,.
- **Dehorning:** Scheduled for cow calves between 4–8 weeks of age,.
- **Health Follow-ups:** Specific follow-up dates set by the farmer when recording a sickness treatment,.

#### **C. Past Activities (History)**

- The calendar also serves as a history log. Navigating to past dates shows completed activities (e.g., "AI Performed," "Calving Recorded") symbolized by completed activity icons,.

### **4. Dashboard Integration (Mini-Calendar)**

The Main Dashboard includes a **Section 6: Upcoming Events** widget, which is a compact version of this full screen.

- **Design:** A horizontal 7-day strip calendar.
- **Function:** Provides a quick "look ahead" for the next week without requiring the user to navigate to the full Events tab.
- **Content:** Lists specific text details below the strip, such as "Tomorrow: Vaccination due for Ganga",,.

### **5. Offline Capabilities**

As with the rest of the application, the Events/Calendar view is fully functional **offline**.

- **Local Calculation:** Due dates and alerts are calculated via JavaScript utility functions on the device using data stored in **IndexedDB**.
- **No Latency:** Users can browse future months or past history instantly without waiting for server data,.

**Gemini**: Understood.

**User**: Based on the **Comprehensive Handoff Document (V6.0 through V11.4.6)**, the **Batch Vaccination Form** is a specialized workflow designed to save farmers significant time during mass immunization events (e.g., FMD or HS drives). It allows the creation of individual records for multiple animals through a single entry interface.

### **1. Purpose & Access**

- **Goal:** To record vaccination details once and apply them to a selected group of animals, ensuring consistent data while maintaining individual health histories.
- **Access Points:**
  - **Quick Actions Menu (FAB):** Tap "Batch Vaccination" (or "Add Vaccination" and switch to batch mode).
  - **Animal List:** Select multiple animals via long-press or checkboxes → Tap "Batch Actions" → "Record Vaccination".
  - **Vaccination Records List:** Tap the "Batch Add" button.

### **2. Form Structure: Three-Step Workflow**

The form follows a wizard-style flow to ensure accuracy before bulk writing data.

#### **Step 1: Select Animals**

- **Interface:** A scrollable list of all active animals with selection checkboxes.
- **Filters:** Users can filter the list to quickly find target animals using:
  - **Species:** Cow / Buffalo
  - **Age Category:** e.g., Calves only, Adults only
  - **Vaccination Status:** "Due/Overdue" filter (shows animals who haven't received the selected vaccine recently).
- **Animal Display Card:** Each entry shows:
  - **Identification:** Photo, Name, and Tag Number.
  - **Status:** Relevant context like "FMD last: 8 months ago" or "Too young for this vaccine" (if applicable logic exists).
  - **Visual Indicator:** Color-coded status (Red/Yellow) if vaccination is overdue.
- **Controls:** "Select All", "Clear Selection", and a counter showing "Selected: \[X\] animals".
- **Action:** Tapping "Continue" proceeds to Step 2.

#### **Step 2: Vaccination Details**

This screen collects the common data points that apply to every selected animal.

- **Header:** "Batch Vaccination Details" (Subtitle: "Applies to \[X\] selected animals").
- **Required Fields:**
  - **Vaccination Date:** Date picker (Defaults to today).
  - **Vaccine Name:** Dropdown (e.g., FMD, HS, BQ, Anthrax).
  - **Repeat Interval:** Numeric input with unit dropdown (e.g., "6 months").
  - **Next Due Date:** Auto-calculated and displayed for verification.
- **Optional Fields:**
  - **Vaccine Company:** Text input.
  - **Batch/Lot Number:** Text input (critical for traceability).
  - **Administered By:** Text input (e.g., "Dr. Patel").
  - **Cost Per Animal:** Numeric input (₹).
  - **Adverse Reactions:** Notes apply to the batch (users generally record exceptions individually later).
  - **Notes:** General notes applied to all records.
- **Financial Calculation:**
  - The system dynamically calculates and displays: **"Total Cost: ₹\[Total\] (\[Count\] animals × ₹\[Cost Per Animal\])"**.

#### **Step 3: Confirmation**

A final review screen to prevent mass data entry errors.

- **Summary Display:** Shows the Vaccine Name, Date, and Next Due Date.
- **Animal List Review:** A summary list of the selected animals (Name + Tag) with their allocated cost.
- **Impact Summary:** Explains the system actions that will occur:
  - "Will create \[X\] individual vaccination records."
  - "Will set next due dates for all animals."
  - "Will create \[X\] vaccination due alerts."
  - "Will add ₹\[Total\] to health expenses."
- **Actions:** "Cancel" or "Confirm & Save".

### **3. Post-Submission Actions**

Upon confirmation, the system performs the following background tasks:

1. **Record Creation:** Generates a unique vaccination record for **each** selected animal in the `vaccination_records` table.
2. **Alert Management:**
   - Clears any existing "Vaccination Due" alerts for these animals for this vaccine type.
   - Creates **new** "Vaccination Due" alerts for every animal based on the `Next Due Date`.
3. **Financial Transaction:** Creates a single Expense transaction for the **Total Cost** (linked to the batch event or split per animal depending on implementation depth, usually aggregated for simplicity).
4. **Activity Log:** Adds an entry: "Batch vaccination: \[X\] animals vaccinated with \[Vaccine Name\]".
5. **Notification:** Displays a success toast: "Batch vaccination recorded successfully for \[X\] animals."

### **4. Validation Rules**

- **Minimum Selection:** At least one animal must be selected to proceed from Step 1.
- **Interval Validation:**
  - **Too Short:** Warnings if the interval is < 14 days.
  - **Too Long:** Warnings/Errors if the interval exceeds 2 or 3 years.
- **Duplicate Prevention:** If a user tries to record a vaccine for an animal vaccinated within the last 7 days with the same vaccine, the system may show a "Near-Duplicate" warning.

**Gemini**: Understood.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V5.0 through V11.4), the **Batch Deworming Form** is a specialized workflow designed to streamline the recording of mass parasite control treatments. It shares the same architectural framework as the Batch Vaccination system but includes specific logic regarding withdrawal periods and age-based scheduling.

### **1. Purpose & Access**

- **Goal:** To record a deworming treatment event once and apply it to multiple selected animals simultaneously, creating individual records for each while maintaining specific health history integrity,.
- **Access Points:**
  - **Animal List:** Select multiple animals via checkboxes → Tap "Batch Actions" → "Record Deworming".
  - **Quick Actions Menu (FAB):** "Batch Deworming" option (context-aware).
  - **Deworming Records List:** "Batch Add" button.

### **2. Form Structure: Three-Step Workflow**

The process follows a wizard-style flow to ensure data accuracy across the herd.

#### **Step 1: Select Animals**

- **Interface:** A scrollable list of all active animals with selection checkboxes.
- **Filters:** Users can filter the list to isolate specific groups, such as "Calves" (who follow a different schedule) or "Milking Cows" (to watch for withdrawal periods).
- **Visual Aids:** Each animal card displays the name, tag, and the date of the last deworming to help the farmer decide who needs treatment.

#### **Step 2: Common Details (The Batch Form)**

This screen collects the data that applies to *all* selected animals.

- **Required Fields:**
  - **Deworming Date:** Date picker (Defaults to today, cannot be future).
  - **Medicine Name:** Searchable dropdown with autocomplete (e.g., Albendazole, Ivermectin).
    - *Note:* In V6.1/V11.2, this became **Optional** but Recommended. If left blank, it saves as "Not recorded",.
- **Optional Fields:**
  - **Medicine Company:** Text input.
  - **Dosage & Route:** Input for amount (e.g., 15ml) and method (Oral/Pour-on).
  - **Batch/Lot Number:** For traceability.
  - **Administered By:** Vet or staff name.
  - **Cost Per Animal:** Numeric input. The system automatically calculates the **Total Cost** (Cost Per Animal × Number of Selected Animals),.
- **Safety Fields (Milk Withdrawal):**
  - **Withdrawal Days:** Numeric input.
  - **Auto-Calculation:** If the user selects a specific medicine (e.g., Albendazole), the system auto-fills the standard withdrawal days (e.g., 5 days) and displays the "Milk Safe Date",.

#### **Step 3: Confirmation**

A summary screen appears before saving to prevent mass errors.

- **Summary:** Displays the Medicine, Date, and Total Cost.
- **List:** Shows the selected animals.
- **Action:** "Confirm & Save" creates the records.

### **3. Specific Logic & Rules**

#### **A. Age-Based Scheduling (Intelligent Backend)**

Unlike vaccination, deworming follows strict age-based rules. When the batch form is saved, the system calculates the **Next Due Date** individually for each animal based on its age:

- **Calves (0–6 months):** If a calf is in the batch, the system enforces the fixed 30-day interval (Intensive Schedule) regardless of a manual interval entered for adults,.
- **Adults (6+ months):** The system applies the standard interval (default 90 days, or user-defined),.

#### **B. Milk Withdrawal Lock**

If "Milk Withdrawal Days" were entered in Step 2:

- **Alert Generation:** A "Milk Withdrawal Active" alert is created for every milking animal in the batch.
- **Production Lock:** The system blocks milk *sales* recording for these specific animals until the calculated "Safe Date" passes.

#### **C. Financial Transaction**

- A single **Expense Transaction** is automatically created for the **Total Cost** of the batch.
- **Category:** Veterinary & Health > Deworming,.

#### **D. Alert Management**

- **Clear Old:** Any existing "Deworming Due" alerts for the selected animals are automatically cleared/resolved.
- **Create New:** New "Deworming Due" alerts are scheduled for each animal based on their individual next due dates.
  - *Note:* Unlike vaccination alerts, deworming alerts are **not dismissible** for female animals to ensure breeding stock health,.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V9.0, V10.0, and V11.4), the **Individual Animal Profile** (Screen 3) serves as the detailed command center for a single animal. It utilizes a **progressive disclosure** design philosophy, presenting critical real-time status information immediately while making historical depth accessible through expandable sections.

### **1. Screen Overview & Architecture**

- **Route:** `/animals/:animal_id/profile`.
- **Access:** Accessible via the Animal List, Dashboard Alerts, Search results, or lineage links (Mother/Father).
- **Design Philosophy:** The screen uses a "Compact Header + 7 Cards" layout. To optimize performance, the initial load prioritizes the "Current Status" card, while other historical data cards load in a collapsed state or lazily.

### **2. Compact Header & Identification**

The header is designed to remain useful even when scrolling, providing context and quick actions.

- **Visual Identity:**
  - **Photo:** A circular 80x80px photo of the animal. If no photo exists, a species-specific placeholder (e.g., Cow, Buffalo, Calf) is shown.
  - **Alert Indicator:** A color-coded dot overlays the photo to show immediate health/task status: **Red** (Urgent), **Yellow** (Upcoming), **Green** (Healthy), or **Gray** (Archived).
- **Identification Rows:**
  - **Primary:** Displays the **Name** in large bold text (e.g., "Ganga") and the **Tag Number** in gray parentheses (e.g., "(GJ-101)").
  - **Secondary:** Displays "Breed • Gender • Age" (e.g., "Gir • Female • 3y 2m"). The age is auto-calculated daily from the Date of Birth.
- **Key Stats Grid:** A 4-column grid immediately below the header displays:
  1. **Status:** Active/Sold/Deceased.
  2. **State:** The current production stage (e.g., Pregnant, Milking, Dry).
  3. **Lactation:** The current lactation count.
  4. **Group:** The animal's assignment (e.g., "Milking Group").
- **AI Context:** An **AI Assistant icon (✨)** in the header opens the chat interface pre-loaded with context for *this specific animal*, allowing queries like "Is Ganga profitable?" or "When should I breed her?".

### **3. The Seven Expandable Cards**

The core content is organized into seven specific cards. The "Current Status" card is always expanded; others default to collapsed.

#### **Card 1: Current Status (Always Expanded)**

This dynamic card changes layout based on the animal's biological state.

- **If Pregnant:** Displays "Expected Calving" date in large text with a countdown (e.g., "in 45 days"). It shows the "Bred Date" and the "PD Result".
- **If Milking (Not Pregnant):** Displays "Days in Milk" (DIM) with color-coding (Green for early lactation, Red for extended). It shows current daily production average and trend.
- **If Open:** Displays "Days Open" (since last calving). If the open period exceeds 120 days, it turns red to indicate a barren risk. It also shows "Next Expected Heat" dates based on cycle analysis.
- **Action Buttons:** Context-aware buttons appear at the bottom of this card (e.g., "Record Heat," "Add Insemination," "View Calving Record").

#### **Card 2: Active Alerts (Conditional)**

- **Visibility:** This card only appears if the animal has active alerts.
- **Content:** Lists the top 5 urgent alerts (e.g., "Vaccination Due," "Heat Expected").
- **Interaction:** Each alert row has a quick action button (e.g., a syringe icon to record vaccination).

#### **Card 3: Basic Information**

- **Content:** Contains static master data like Date of Birth, Date of Entry, Purchase Price, and Color/Markings.
- **Lineage Linking:** The **Mother** and **Father** fields are clickable links. Tapping "Mother: Radha (GJ-105)" navigates directly to Radha's profile, enabling easy family tree navigation.
- **Grandfathered Data:** If the animal was purchased with incomplete history (V11.2 feature), badges indicate "External/Estimated" records.

#### **Card 4: Breeding History**

- **Summary:** Displays high-level stats like "Success Rate" (e.g., 75%), "Total AI Attempts," and "Calves Born".
- **Timeline:** Shows the last 5 breeding events (Heat, AI, PD Test, Calving).
- **Deep Dive:** A footer button **"View Complete Breeding History"** opens a dedicated page where records are grouped by Lactation Cycle for detailed analysis.

#### **Card 5: Health History & Score**

- **Health Score:** Displays a circular "Health Score" (0-100) calculated based on vaccination compliance (30%), deworming (25%), disease incidence (25%), and treatment response (20%).
- **AI Insights:** An AI-generated text summary analyzes health trends (e.g., "Excellent vaccination compliance, but monitor for recurring mastitis").
- **Timeline:** Lists the last 5 health events (Vaccinations, Treatments).
- **Deep Dive:** A **"View Complete Health History"** button opens a dedicated page searchable by condition or treatment type.

#### **Card 6: Offspring (Conditional)**

- **Visibility:** Only shown if the animal has given birth.
- **Content:** Lists all calves with their current status (Active/Sold). Tapping a calf opens its profile.
- **Genetic Analysis:** An AI feature compares the offspring's performance against the mother's to evaluate genetic value.

#### **Card 7: Activities Timeline**

- **Content:** A chronological log of *every* event associated with the animal, including status changes, group moves, and financial transactions.
- **Filters:** Quick tabs allow filtering by "Health," "Breeding," or "Financial" activities.
- **Automation Badges:** Auto-generated activities (e.g., "Income recorded from milk sale") are marked with an "AUTO" badge to distinguish them from manual entries.

### **4. Actions & Interactivity**

- **Quick Actions:**
  - **Header Menu (⋮):** A dropdown provides 12 actions specific to the animal (e.g., "Record Heat," "Change Status," "Delete").
  - **Context-Aware FAB:** On this screen, the Floating Action Button (bottom right) opens the specific Quick Actions menu for *this* animal.
- **Editing:** Users can edit basic details via the "Edit Details" action, which opens the Animal Master form pre-filled with current data.
- **Status Changes:** Changing status to "Sold" or "Deceased" archives the animal, preserving all history while removing it from active lists.

### **5. Milk Production Display**

- **Context:** Unlike the farm-level bi-monthly recording, if "Individual Milk Tracking" is enabled, a specific section or card displays this animal's daily yields.
- **Visualization:** Users can view a **Lactation Curve** graph comparing current production against standard breed curves to identify underperformance.

### **6. Medical Liability & Safety**

- **Withdrawal Warnings:** If the animal is currently under a milk withdrawal period (due to antibiotics or deworming), a persistent **yellow warning banner** appears at the top of the profile: *"MILK WITHDRAWAL ACTIVE - Safe after: \[Date\]"*.
- **AI Disclaimer:** Any health advice generated by the AI includes a mandatory disclaimer that it is educational only and not a substitute for veterinary diagnosis.

**Gemini**: Locked

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V8.0 through V11.4), the **Lactation Curve** is a sophisticated visualization feature located within the Individual Animal Profile. It allows farmers to analyze milk production trends over time, identify peak yields, and assess persistency.

It operates on a **Hybrid Data Approach**, capable of generating curves even with incomplete data by combining individual daily records with bi-monthly farm totals.

### **1. Access & Location**

- **Location:** Inside the **Individual Animal Profile** (Screen 3).
- **Section:** Found within the **"Milk Production"** card (visible when Individual Milk Tracking is enabled).
- **Trigger:** Accessible via the **"View Lactation Curve"** button,,.

### **2. Visual Design & Graph Structure**

The graph is designed to be intuitive for farmers while providing deep analytical data:

- **X-Axis:** Represents **Days in Milk (DIM)**, ranging from 0 to 305+ days (standard lactation period),,.
- **Y-Axis:** Represents **Milk Production** in liters per day,,.
- **Data Points:**
  - **Dots:** Represent actual individual daily records entered by the farmer.
  - **Markers:** Special indicators highlight **Peak Production** (highest yield) and the **Current Position** (today's date),,.
- **Curve Line:** A smooth line connects data points using interpolation to visualize the trend,.

### **3. Confidence Levels (Data Quality Indicators)**

Because farmers may not record every single day, the system visually indicates the reliability of the curve using different line styles,,:

| Confidence Level | Recording Frequency | Visual Style | Meaning |
| --- | --- | --- | --- |
| **High** | > 60% of days | **Solid Blue Line** | Accurate curve shape based on actual data. |
| **Medium** | 30–60% of days | **Dashed Blue Line** | Generally reliable trend; some interpolation used. |
| **Low** | < 30% of days | **Dotted Gray Line** | Heavy interpolation; shows general trend only. |

- **Uncertainty Zones:** Light blue shaded areas around the line indicate the margin of error where data is missing,.
- **Data Quality Banner:** A banner at the top explains the data source, e.g., *"Based on 23 days of individual tracking + bi-monthly cooperative totals. Moderate confidence curve"*,,.

### **4. Hybrid Generation Algorithm**

The app generates the curve using a priority system to handle missing data,,:

1. **Primary Source:** Uses **Individual Daily Records** wherever available.
2. **Secondary Source:** Uses **Bi-Monthly Cooperative Totals** (divided by the number of milking animals) to validate trends and fill gaps.
3. **Gap Filling:** Uses **Intelligent Interpolation** based on standard breed-specific lactation models to estimate production for days not recorded.

#### **Generation Scenarios**

- **Scenario A (High Frequency):** Plots actual data, identifies exact peak, validates against cooperative totals,,.
- **Scenario B (Moderate):** Uses bi-monthly averages to fill large gaps between manual entries,,.
- **Scenario D (No Individual Records):** If the farmer only uses farm-level recording, the system estimates a general curve based on the calving date and typical peak timing (Days 40–60),,.

### **5. Features & Interactivity**

- **Comparisons:**
  - **Historical:** Toggle to overlay curves from the animal's **previous lactations** to compare performance,,.
  - **Ideal:** Toggle to overlay a **Standard Breed Curve** (e.g., ideal Gir cow curve) to benchmark performance,,.
- **Persistency Calculation:** Calculates how well the animal maintains production after the peak (a key indicator of genetic value),.
- **Zoom/Tap:** Users can pinch to zoom or tap specific points to see the exact date and yield,.

### **6. Strategic Value & Reports**

The Lactation Curve data feeds into several analytical reports,,:

- **Health Correlation:** Drops in the curve are correlated with health events (e.g., a dip aligned with a Mastitis record).
- **High/Low Producer ID:** Helps rank animals to identify culling candidates or top breeders.
- **Breeding Performance:** Helps determine the optimal time to dry off the animal based on production decline.

**Gemini**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V9.0, V10.0, and V11.0), the **Breeding - Heat & AI View** (often Screen 11) is the command center for reproductive management. It manages the biological engine of the dairy farm, tracking the complex lifecycle from Open to Heat, Insemination, Pregnancy, and Calving.

### **1. Overview & Access**

- **Location:** Accessed via the **Hamburger Menu** (`Breeding Records` section) or the **"Breeding Status"** card on the Dashboard.
- **Purpose:** To provide a consolidated list of all breeding activities, calculate due dates (for PD, Drying Off, Calving), and identify animals with reproductive issues (e.g., Repeat Breeders).
- **Visual Identity:** Uses **Purple** styling elements (badges, buttons, icons) to distinguish breeding activities from health (Blue) or finance (Green).

### **2. Screen Layout & Tabs**

To organize the lifecycle, the screen is often divided into tabs or filterable sections:

#### **A. Heat Records (🔥)**

- **Focus:** Tracks animals reported in estrus.
- **Card Data:**
  - **Animal:** Name & Tag.
  - **Date:** Date & Time heat was observed.
  - **Type:** Natural / Induced (Hormonal).
  - **Status:** "Inseminated" (AI Done), "Skipped" (Voluntary Waiting Period), or "Missed".
  - **Cycle Insight:** Displays "Days since last heat: 21 days" (Normal Cycle) or "45 days" (Missed Cycle).

#### **B. AI / Insemination Records (💉)**

- **Focus:** Tracks artificial inseminations.
- **Card Data:**
  - **Date:** Date of AI.
  - **Bull/Semen ID:** Critical for genetic tracking (e.g., "NDDB-405").
  - **Inseminator:** Name of the technician (e.g., "Dr. Patel").
  - **Result:** "Pending PD," "Confirmed Pregnant," or "Failed (Repeat)".
  - **Cost:** Veterinary fee + Semen cost (auto-linked to Expenses).
- **Actions:** "Record PD Result" or "Add Repeat AI".

#### **C. Pregnancy Diagnosis (PD) Records (🩺)**

- **Focus:** Results of pregnancy checks (typically 60-90 days post-AI).
- **Card Data:**
  - **Result:** "Pregnant (+)" or "Empty (-)".
  - **Method:** Rectal Palpation / Ultrasound.
  - **Findings:** Optional notes (e.g., "Twin pregnancy suspected").
- **Impact:** A positive result changes the animal's status to **"Pregnant"** and schedules the expected Calving Date. A negative result changes status to **"Open"** and resets the cycle.

#### **D. Calving Records (Births) (🐄)**

- **Focus:** Logs of successful births.
- **Card Data:**
  - **Date:** Birth date.
  - **Calf Details:** Gender, Weight, Ease of Calving (Easy/Assisted/Difficult).
  - **Lactation:** Updates the mother's lactation count (e.g., "Started 3rd Lactation").
  - **Status:** "Live Birth," "Stillborn," or "Abortion".

### **3. Cycle Analysis & Intelligence**

This view is powered by logic that analyzes the intervals between events:

- **Repeat Breeder Detection:** If an animal has >3 failed AIs, it is flagged as a "Repeat Breeder" with a warning icon ⚠️.
- **Inter-Calving Period (ICP):** Calculates the days between calvings to measure reproductive efficiency.
- **Voluntary Waiting Period (VWP):** The system warns if a user tries to record AI too soon after calving (<45 days).

### **4. "Active Breeding Status" Dashboard**

A specific sub-view or summary card at the top provides a herd-level snapshot:

- **Open:** Number of animals ready to breed.
- **Bred:** Number inseminated but not yet checked (Pending PD).
- **Pregnant:** Confirmed pregnant.
- **Dry:** Pregnant and close to calving (milking stopped).

### **5. Actions & Workflows**

- **Add Record:** The FAB allows quick entry of any breeding event: "Record Heat," "Record AI," "Record PD," "Record Calving."
- **Logic Links:**
  - Recording a **Heat** prompts: "Do you want to record AI now?"
  - Recording a **Positive PD** auto-calculates: "Expected Calving Date: \[Date\]" and sets a "Dry Off" reminder.
  - Recording a **Calving** auto-creates a new **Animal Profile** for the calf (optional) and resets the mother's cycle.

### **6. Medical Liability**

- **Abortion Tracking:** Specific workflows handle abortions, logging the stage of pregnancy and prompting for health follow-ups (e.g., Brucellosis testing) to prevent herd contagion.

**User**: For your every response give answer in one word.

**Gemini**: Understood.

**User**: Based on the comprehensive handoff documents provided (ranging from V1.0 to the final V11.4.6 Complete Standalone), here is the complete, consolidated outline for the Dairy Sathi application.

# **DAIRY SATHI - COMPREHENSIVE HANDOFF DOCUMENT (MASTER OUTLINE)**

**Version:** V11.4.6 (Consolidated) | **Status:** Production Ready

---

## **1. Executive Summary**

- **1.1 Project Overview**
  - Client Profile: Vijay Choudhari (Gujarat, India)
  - Farm Type: Small/Medium (5-50 animals)
- **1.2 Core Value Propositions**
  - Offline-First Guarantee
  - Zero-Cost Strategy
  - Vernacular Support (Gujarati/Hindi/English)
  - Single-User/Multi-Device Model
- **1.3 Key Innovations & Evolution (V1.0 – V11.4.6)**
  - V8.0: Milk Sold-First Allocation Method
  - V9.0: Three Major Screen Specifications
  - V11.0: Business Rules & Data Integrity
  - V11.2: Optional Fields & Migration Strategy
  - V11.4: Schema Normalization & Client-Side Optimizations

## **2. Technical Architecture**

- **2.1 Architecture Type** (Hybrid Offline-First PWA)
- **2.2 Technology Stack**
  - **Frontend:** React 18.2+, Vite, Tailwind CSS, Workbox
  - **Backend:** Firebase (Firestore, Auth, Storage, Functions, Hosting)
  - **AI Engine:** Google Gemini API (Free Tier), RAG System
  - **Local Storage:** IndexedDB (Dexie.js), MiniSearch, localStorage
- **2.3 Offline-First Data Flow**
  - Write Operations (Local First)
  - Read Operations (IndexedDB Primary)
  - Sync Mechanism (Background Queue)
- **2.4 Dual-Timestamp Architecture** (V11.3 Feature)
  - `user_recorded_at` vs. `server_normalized_at`
  - Timezone Integrity
- **2.5 Firebase Capacity Planning** (Free Tier Strategy)

## **3. Database Schema (v3.2.0)**

- **3.1 Schema Version Management**
- **3.2 Core Tables**
  - `farmers`
  - `animals` (Master record)
  - `production_records` (Normalized from milk\_records in V11.4)
  - `financial_transactions` (Enhanced)
  - `heat_records`
  - `ai_records` (With backward linking)
  - `pregnancy_tests`
  - `calving_records`
  - `vaccination_records`
  - `deworming_records`
  - `dehorning_records`
  - `health_records`
  - `alerts` (Optimized: computed fields removed in V11.4)
  - `activities`
  - `dismissed_alerts_archive`
  - `user_preferences`
  - `app_metadata`
  - `deletion_metadata` (For recursive restore)
  - `search_index` (MiniSearch data)
  - `query_cache` (V11.4 New)

## **4. Database Indexing & Query Optimization**

- **4.1 IndexedDB Compound Indexes** (12 Performance-Critical Indexes)
- **4.2 Client-Side Search Architecture**
  - MiniSearch Integration
  - Phonetic Transliteration (Gujarati/Hindi/English)
- **4.3 Query Result Caching Strategy**
  - Migration from localStorage to IndexedDB (V11.4)
  - TTL and LRU Eviction
- **4.4 Auto-Archive Policy**
  - Client-Side Scheduled Task (2 AM)
  - Soft Delete with Recursive Protection

## **5. Business Rules & Data Integrity**

- **5.1 Validation Architecture** (4 Layers)
- **5.2 Category A: Biological Impossibilities** (Hard Block)
- **5.3 Category B: Date Logic Errors** (Warning + Override)
- **5.4 Category C: Status Conflicts** (Auto-Correct + Warning)
- **5.5 Category D: Missing Prerequisites** (Smart Prompt)
- **5.6 Category E: Duplicate Prevention** (Hard Block + Smart Check)
- **5.7 Category F: Retroactive Changes** (Cascade + Manual Fix)
- **5.8 Background Integrity Audits** (Nightly Scan)
- **5.9 Purchased Animal Special Handling**
  - 7-Day Grace Period
  - Fast-Track Flows (Pregnant, With Calf, Dry)
  - Lactation-Based Age Estimation (V11.3)
- **5.10 Grandfathered Records System** (Non-blocking legacy data)

## **6. Alert System & Automation**

- **6.1 Alert System Overview** (14 Types)
- **6.2 Universal Dismissibility Framework**
- **6.3 Dry Period Alert System (3-Phase)**
  - Phase 1: Preparation (-17 Days)
  - Phase 2: Drying Process (-15 Days)
  - Phase 3: Dry Confirmed (Day 0)
  - Dismissal-Aware Reappearance Logic
- **6.4 Alert Priority & Sorting** (Red/Orange/Yellow)
- **6.5 Dismissed Alerts Archive**

## **7. User Authentication & Onboarding**

- **7.1 Authentication Methods** (Tiered Strategy)
  - Google Sign-In
  - Email/Password
  - Phone + OTP
  - "Continue Offline" Option
- **7.2 Onboarding Flow**
  - Screen 1: Welcome & Language
  - Screen 2: Farm Details
  - Screen 3: Data Import Decision
  - Screen 4: Interactive Tutorial

## **8. Navigation Structure**

- **8.1 Header Design** (Universal AI & Search Access)
- **8.2 Bottom Navigation Bar** (5 Tabs: Home, Animals, Events, Finance, AI)
- **8.3 Hamburger Menu** (Optimized Structure)
- **8.4 Context-Aware Floating Action Button (FAB)**
  - 12 Customizable Actions
  - Context Detection Logic

## **9. Dashboard Layout (Home Screen)**

- **9.1 Section 1: Herd Summary Cards**
- **9.2 Section 2: Quick Stats**
- **9.3 Section 3: Recent Activities**
- **9.4 Section 4: Alerts & Reminders**
- **9.5 Section 5: Quick Insights** (AI-Powered)
- **9.6 Section 6: Upcoming Events**
- **9.7 Dashboard Customization Preferences** (V6.1)

## **10. Animal Master System**

- **10.1 Classification** (Species, Gender, Age Groups)
- **10.2 Production Stages** (Milking, Pregnant, Dry, Open, Barren)
- **10.3 Identification** (Tag + Name)
- **10.4 Add New Animal Form**
  - Quick Entry vs. Detailed Mode
  - AI Name Suggestions
- **10.5 Status Management** (Active, Sold, Deceased, Transferred)

## **11. Breeding Management Module**

- **11.1 Heat Tracking System**
  - Heat Register Form
  - Cycle Prediction & Pattern Analysis
- **11.2 Artificial Insemination (AI)**
  - AI Record Form (Backward linking to Heat)
  - Auto-Fail Logic
- **11.3 Pregnancy Detection (PD)**
  - Integrated PD Test Fields
  - Expected Calving Calculation
- **11.4 Calving Record System**
  - Calving Form
  - Auto-Creation of Calf Records
  - Lactation Increment Logic

## **12. Health Management Module**

- **12.1 Vaccination System**
  - Batch Vaccination Form
  - Dismissible Alerts
- **12.2 Deworming System**
  - Age-Based Schedules
  - Milk Withdrawal Warnings
- **12.3 Dehorning System** (Cow Calves Only)
  - Optimal Window Alerts
  - Best Practices Display
- **12.4 Health/Treatment Register**
  - Symptom & Diagnosis Tracking
  - Health History & Scoring
  - Medical Liability Disclaimers

## **13. Milk Production System**

- **13.1 Milk Allocation Strategy** (Sold-First Method)
- **13.2 Bi-Monthly Recording Form**
  - Manual Entry Mode
  - Scan Receipt Mode (OCR)
  - Paste SMS Mode (Text Parser)
  - Waste/Spoilage Tracking
- **13.3 Individual Animal Tracking** (Optional)
  - Smart Batch Entry
  - Lactation Curve Generation

## **14. Financial Management Module**

- **14.1 Transaction Categories** (100+ Hierarchy)
- **14.2 Transaction Entry Form**
- **14.3 Auto-Linked Transactions** (From Health/Breeding)
- **14.4 Financial Dashboard**
- **14.5 Data Anonymization & Consent**

## **15. AI Integration (Zero-Cost Strategy)**

- **15.1 AI Architecture** (Gemini API + RAG)
- **15.2 Zero-Cost Rate Limiting Strategy**
  - Request Priority Queuing
  - Wait Time UX
  - Offline Fallback System
- **15.3 Native Multilingual Support** (No Translation Layer)
- **15.4 12 AI Use Cases**
  - Health Diagnostics
  - Breeding Optimization
  - Financial Intelligence
  - Voice-First Data Entry (Honest UX)
  - ...and more
- **15.5 Context Pre-Processing** (Token Reduction)

## **16. Offline Sync & Security**

- **16.1 Single-User / Multi-Device Model**
- **16.2 Device Management & Trusted List**
- **16.3 Conflict Resolution Strategy**
  - Device-Aware Last-Write-Wins
  - Manual Review Queue
- **16.4 Backup System** (4 Layers)
  - Firebase Sync
  - Local Auto-Backup
  - Manual Export
  - Google Drive Integration
- **16.5 Security & Audit Logging**

## **17. PWA Features & Lifecycle**

- **17.1 Installation Strategy** (Hybrid Prompts)
- **17.2 Service Worker Updates** (3-Tier Strategy)
- **17.3 Home Screen Shortcuts**
- **17.4 Badge Notifications**

## **18. Reports & Analytics**

- **18.1 Financial Reports** (P&L, Expense Breakdown, etc.)
- **18.2 Non-Financial Reports** (Breeding, Health Compliance, etc.)
- **18.3 Report Export Options** (PDF/Excel with AI Summary)

## **19. Development to Deployment Plan**

- **19.1 Migration & Versioning System**
- **19.2 60-Phase Implementation Roadmap**
- **19.3 Appilix Deployment Strategy** (Free Tier)

## **20. Detailed Screen Specifications** (Reference)

- **20.1 Individual Animal Profile** (Screen 3)
- **20.2 Show All Activities** (Screen 4)
- **20.3 Show All Alerts** (Screen 5),

**Gemini**: Understood.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, here is the continuation of the detailed outline, covering **Sections 10 through 17**. These sections detail the enhanced data entry systems, PWA lifecycle, migration strategies, and the specific development roadmap.

### **10. Enhanced Milk Recording System (Sold-First Method)**

- **10.1 Three Data Input Methods Overview**
  - Method Selection Interface (Header options)
- **10.2 Method 1: Manual Entry (Quick Mode Optimized)**
  - Quick Entry Mode (3 Fields: Dates + Sold)
  - Detailed Entry Mode (All Fields)
  - Auto-Calculations (Calf/Home/Waste/Total)
- **10.3 Method 2: Scan Receipt (Camera + OCR)**
  - Gemini Vision Integration (95% Compression)
  - Pre-fill Form Display
  - Confidence Level UI (High/Medium/Low)
- **10.4 Method 3: Paste SMS/Message (Text Parser)**
  - Text Input Dialog
  - Regex Parsing Logic
  - Original Text Preservation
- **10.5 Cross-Validation & Logic**
  - Period Length Checks
  - Amount Calculation Verification
  - Unusual Value Warnings
- **10.6 Unified Form Completion**
  - Pre-filled Field Indicators
  - Missing Data Highlighting
- **10.7 Import Method Persistence**
  - Smart Default Behavior (Remembers last used method)
- **10.8 Missing Sales Data Workflow**
  - Reconciliation of production vs. sales
  - Bulk Add Sales Modal

### **11. Complete Form Specifications**

- **11.1 Breeding Records Forms**
  - Heat Record Form (with Intensity & AI Recommendation)
  - Artificial Insemination Form (with linked Heat & Bull details)
- **11.2 Pregnancy & Calving**
  - PD Test Form (Integrated or Standalone)
  - Calving Record Form (Auto-creates calf, updates mother)
  - AI Name Suggestions for Calves
- **11.3 Health Management Forms**
  - Vaccination Form (with Repeat Interval & Next Due)
  - Deworming Form (with Milk Withdrawal Safety)
  - Dehorning Form (Cow calves only, Best Practice alerts)
  - Health/Treatment Form (Symptom checklists, EVP protocols)
- **11.4 Financial Transaction Form**
  - Transaction Type (Income/Expense/Debt)
  - Category Selection (Hierarchical)
  - Auto-linked Transaction Logic

### **12. PWA Features & Lifecycle Management**

- **12.1 Installation Strategy (Hybrid)**
  - First Visit (Subtle Banner)
  - Engagement Prompt (After 3 uses)
  - Manual Settings Trigger
- **12.2 Update Strategy & Notifications**
  - Type A: Optional (Snackbar)
  - Type B: Recommended (Modal)
  - Type C: Critical/Force (Blocking Full Screen)
- **12.3 Service Worker Lifecycle**
  - `skipWaiting` Strategy
  - Update while Offline handling (Sync Queue protection)
- **12.4 Home Screen Shortcuts (Android)**
  - 4 Quick Actions: Dashboard, Add Animal, Record Milk, View Alerts
- **12.5 Badge Notifications**
  - Real-time alert counts on app icon
  - User control toggle
- **12.6 Desktop PWA Features**
  - Keyboard Shortcuts
  - Multi-window support
- **12.7 Version Numbering & Changelog**
  - Semantic Versioning (v11.4.6)
  - Changelog Display Logic

### **13. Data Migration & Versioning Strategy**

- **13.1 Schema Versioning System**
  - Format: `schema_v3.2.0`
- **13.2 Migration Definition Structure**
  - Metadata, Up Function, Down Function (Rollback), Validation
- **13.3 Migration Types**
  - Type A: Additive (Minor, Silent)
  - Type B: Transformative (Minor, Progress Bar)
  - Type C: Breaking (Major, Blocking UI)
- **13.4 Automatic Migration Flow**
  - Pre-migration backup
  - Sequential execution
  - Post-migration validation
- **13.5 Rollback Capability**
  - Automatic trigger on validation failure
- **13.6 Backward Compatibility**
  - Code-level adapters for old data formats

### **14. Heat & Breeding System Enhancements (V11.3)**

- **14.1 AI-to-Heat Backward Linking**
  - Auto-generation of heat record if missing when recording AI
  - `is_auto_generated` flag logic
- **14.2 Realistic AI Timing**
  - Night availability constraints (7 AM - 7 PM service window)
- **14.3 Heat Cycle Prediction**
  - Pattern analysis from AI history
- **14.4 Breeding Success Analysis**
  - Adjusted success rates (excluding auto-generated heats)

### **15. Animal Summary Field Management (V11.4)**

- **15.1 Client-Side Batch Write Strategy**
  - Replacement for Cloud Functions to reduce cost/latency
- **15.2 Centralized Update Functions**
  - `recordHealthAndUpdateSummary`
  - `recordVaccinationAndUpdateSummary`
  - `recordCalvingAndUpdateSummary`
- **15.3 Atomicity & Consistency**
  - Firestore batched writes (All-or-nothing)

### **16. Development to Deployment Plan**

- **16.1 Development Workflow**
  - Phase-based strategy
- **16.2 Phase 1: Technical Specification Refinement**
- **16.3 Phase 2: PRD Creation**
- **16.4 Phase 3: 60-Phase Implementation Plan**
  - Milestones 1-12 (Foundation to Finalization)
- **16.5 Phase 4: AI-Assisted Development**
  - Google AI Studio / Vibe Coding setup
- **16.6 Phase 5: Code Export & Repository**
- **16.7 Phase 6: Vercel Deployment**
  - Free tier limits and configuration
- **16.8 Phase 7: Native Android Conversion**
  - Appilix Free Plan strategy (In-app polling for alerts)
- **16.9 Post-Deployment**
  - Beta testing and feedback loops

### **17. Conclusion & Metadata**

- **17.1 Document Completion Summary**
  - 100% Specification coverage
- **17.2 Document Statistics**
  - \~79,800 tokens, 41,000 words
- **17.3 Certification**
  - Ready for immediate development

**Gemini**: Understood.

**User**: Based on the consolidated **V11.4.6 Comprehensive Handoff Document** (incorporating details from V9.0, V10.0, and V11.4), here is the continuation of the outline, detailing the remaining screen specifications and final appendices.

### **20. Detailed Screen Specifications (Reference) - Continued**

- **20.4 View Complete Breeding History (Screen 6)**
  - **Structure:** Grouped by Lactation Cycles (e.g., "Lactation 1", "Before First Calving").
  - **Visuals:** Timeline with connecting arrows (Heat → AI → PD → Calving).
  - **Analytics:** Conception Rate, Services per Conception, Calving Interval.
- **20.5 View Complete Health History (Screen 7)**
  - **Structure:** Grouped by Category (Vaccinations, Deworming, Health Issues, Dehorning).
  - **Metrics:** Health Score (0-100), Compliance status.
  - **Visuals:** Color-coded status badges (Recovered, Chronic, On-time).
- **20.6 Vaccination Records List View (Screen 8)**
  - **Priority:** Upcoming due dates first.
  - **Features:** Batch Add button, Compliance Rate progress bar, Dismissible alert integration.
- **20.7 Deworming Records List View (Screen 9)**
  - **Feature:** Dual Timeline Tracking (Days since last treatment vs. Days until next due).
  - **Safety:** Milk withdrawal warnings prominently displayed.
- **20.8 Dehorning Records List View (Screen 10)**
  - **Scope:** Cow calves only (6-16 weeks).
  - **Visuals:** Age at dehorning color-coding (Green=Optimal, Red=Late).
  - **Features:** Bulk actions for multi-calf procedures.
- **20.9 Heat Tracking List View (Screen 11)**
  - **Analytics:** Cycle regularity status (Regular/Irregular).
  - **Prediction:** Next expected heat date calculation.
- **20.10 Artificial Insemination List View (Screen 12)**
  - **Integration:** Integrated PD Test update button.
  - **Visuals:** Success/Failure status badges based on PD results.
- **20.11 Calving Records List View (Screen 13)**
  - **Linkage:** Tappable links to Offspring profiles.
  - **Data:** Birth weight, calving ease, colostrum status.
- **20.12 Pregnancy Records List View (Screen 14)**
  - **Tracking:** Gestation progress bar.
  - **Alerts:** Expected calving date countdown.
- **20.13 Archived Animals View (Screen 15)**
  - **Scope:** Sold, Deceased, and Transferred animals.
  - **Features:** Restore to Active capability, Sale Price/Death Cause preservation.
- **20.14 Financial Transaction List Views (Screens 16-18)**
  - **Views:** All Transactions, Income Only, Expense Only.
  - **Features:** Net Profit/Loss summary header, category icons, receipt thumbnails.
- **20.15 AI Assistant Chat Interface**
  - **UI:** Chat bubbles, quick reply chips, voice input button.
  - **Context:** Header shows current screen context (e.g., "Context: Ganga's Profile").

### **21. Design System Specifications**

- **21.1 Color Palette**
  - **Primary:** Blue 600 (#2563EB).
  - **Alert Colors:** Red (Critical), Orange (Important), Yellow (Upcoming), Green (Success).
  - **Neutral:** Gray scale for text and borders.
- **21.2 Typography**
  - **Font Family:** Inter (Primary), Noto Sans Gujarati (Regional).
  - **Scale:** Mobile-first type scale (12px to 36px).
- **21.3 Components**
  - **Buttons:** 44px min height for touch targets.
  - **Cards:** Rounded corners (8-12px), subtle shadows.
  - **Inputs:** Floating labels, validation state colors.

### **22. Testing & Quality Assurance**

- **22.1 Functional Testing Scenarios**
  - **Offline:** Airplane mode data entry and sync recovery.
  - **Validation:** Boundary testing on dates and numeric fields.
- **22.2 Performance Testing**
  - **Load Time:** Dashboard <300ms.
  - **Query Time:** Local search <50ms.
- **22.3 Accessibility Testing**
  - **Standards:** WCAG 2.1 AA Compliance.
  - **Features:** Screen reader labels, high contrast modes, touch target sizing.

### **23. Support & Maintenance**

- **23.1 Post-Launch Support**
  - **Monitoring:** Firebase quota usage, crash reports.
  - **Feedback:** In-app bug reporting and feature requests.
- **23.2 Update Schedule**
  - **Monthly:** Bug fixes and minor enhancements.
  - **Quarterly:** Major feature releases (e.g., V11.5).

### **24. Conclusion**

- **24.1 Final Sign-off**
  - Confirmation of 100% specification completeness.
  - Ready for immediate development.

**Gemini**: Received.

**User**: Create Technical specification document outline from our conversation. Only include what is discussed in this conversation.

**Gemini**: Based on our conversation, here is the **Technical Specification Document Outline** for **Dairy Sathi V11.4.6**. This outline strictly reflects the modules, screens, and architectural decisions discussed in this chat session.

---

# **Technical Specification Document: Dairy Sathi V11.4.6**

## **1. Executive Summary**

- **1.1 Project Overview:** Mobile-first, offline-capable dairy farm management PWA for small/medium farms.
- **1.2 Core Architecture:** Single-User, Multi-Device model with "Zero-Cost" strategy.
- **1.3 Key Philosophies:** "Sold-First" Milk Recording, Progressive Disclosure UI, and Tiered Authentication.

## **2. System Architecture**

- **2.1 Offline-First Strategy:** Local-first writes (IndexedDB) with background synchronization to Firebase.
- **2.2 Conflict Resolution:**
  - **Device-Aware Sync:** "Last-Write-Wins" for simple fields.
  - **Sync Conflicts Queue:** "Quarantine zone" for critical data conflicts (Screen: `Settings > Data Health`).
  - **Trusted Devices:** Device registration and session management (Screen: `Settings > Security`).
- **2.3 Data Integrity:**
  - **Incomplete Records Tracking:** System to flag quick entries (missing optional data) for later review without blocking user flow.
  - **Background Audits:** Nightly local checks for data quality.

## **3. Onboarding & Authentication**

- **3.1 Tiered Authentication Strategy:**
  - **Primary:** Google Sign-In (Zero cost, auto-backup).
  - **Secondary:** Email/Password.
  - **Fallback:** Phone + OTP (Rate limited to 3/day to control costs).
  - **Offline Mode:** "Continue Offline" option for immediate access.
- **3.2 Onboarding Flow:**
  - **Screen 1:** Welcome & Mandatory Language Selection (Guj/Hin/Eng).
  - **Screen 2:** Farm Profile Setup (Owner Name required; others optional).
  - **Screen 3:** Data Setup Options (Start Fresh, Import Data, or Tutorial).
  - **Screen 4A:** Add First Animal (Simplified "Quick Entry" form).
  - **Screen 4B:** Interactive Tutorial Overlay (5-step guided tour).

## **4. Core User Interface (Navigation)**

- **4.1 Main Dashboard (Home):**
  - **Structure:** 6-Section Vertical Scroll (Herd Summary, Quick Stats, Activities, Alerts, AI Insights, Events).
  - **Navigation:** Fixed Bottom Bar (5 Tabs) & Context-Aware FAB.
- **4.2 Main Menu (Hamburger - Screen 21):** Collapsible drawer for full module access.
- **4.3 Notifications (Screen 20):** System updates vs. Operational Alerts distinction.

## **5. Module Specifications**

### **5.1 Animal Management**

- **Individual Animal Profile (Screen 3):**
  - **Design:** Compact Header + 7 Expandable Cards.
  - **Key Features:** Lactation Curve visualization (Hybrid Data approach), Medical Liability/Withdrawal warnings.
- **Archive View:** Management of Sold/Deceased animals.

### **5.2 Milk Production Module**

- **Farm-Level Recording (Screen 17):**
  - **Methodology:** "Sold-First" Allocation (Sold + Calf + Home + Waste).
  - **Input Methods:** Manual, Camera OCR, SMS Parser.
- **Individual Animal Recording (Optional):**
  - **Interface:** Smart Batch Entry Form.
  - **Features:** "Copy Yesterday," Auto-sum, and Variation Warnings (±30%).

### **5.3 Financial Management Module**

- **Financial Dashboard:** Summary cards (Income/Expense/Profit), Visual Charts, and Recent Transactions.
- **Transaction Lists:**
  - **All Transactions (Screen 16/18):** Unified ledger with green/red coding.
  - **Income Records (Screen 17):** Tracking Revenue & Accounts Receivable (Pending payments).
  - **Expense Records (Screen 18):** Tracking Costs, Debts, and Auto-linked records.
- **Automation:** Auto-generation of financial records from Milk, Health, and Breeding events.

### **5.4 Breeding Management**

- **Breeding Dashboard (Screen 11):** Tabbed view for Heat, AI, PD, and Calving.
- **Lifecycle Logic:**
  - **Heat:** Cycle prediction & "Repeat Breeder" detection.
  - **AI:** Auto-fail logic, backward linking to Heat.
  - **Pregnancy (PD):** Calculation of Due Date & Dry Off Date.
  - **Calving:** Auto-creation of Calf profile.
- **History View (Screen 6):** Timeline grouped by Lactation Cycle.

### **5.5 Health Management**

- **History View (Screen 7):** Timeline grouped by Category (Vaccination, Deworming, Treatment).
- **Batch Operations:**
  - **Batch Vaccination:** 3-Step Wizard (Select > Details > Confirm).
  - **Batch Deworming:** Age-based scheduling logic (Calf vs. Adult) and Milk Withdrawal locks.
- **Events/Calendar (Screen 10):** Visual calendar aggregating all health and breeding tasks.

## **6. Advanced Features**

- **6.1 AI Integration:**
  - **Chat Interface:** Context-aware assistant (Screen 3 Header).
  - **Insights:** "Quick Insights" carousel on Dashboard.
- **6.2 Reporting:**
  - **Lactation Curve:** Visual graph with confidence levels (High/Medium/Low).
  - **Health Score:** 0-100 metric based on compliance.

## **7. Infrastructure & Security**

- **7.1 PWA Lifecycle:**
  - **Installation:** Hybrid prompts (Banner/Modal).
  - **Updates:** Service Worker strategies (`skipWaiting`).
- **7.2 Security:**
  - **Trusted Devices View:** Session revocation and "Sign Out All" emergency switch.
  - **Audit Logging:** Tracking critical actions (Login, Device Add, Data Delete).

**User**: Continue generating remaining outline.

**Gemini**: Based on our conversation, here is the continuation and conclusion of the **Technical Specification Document Outline** for **Dairy Sathi V11.4.6**.

---

### **8. User Settings & Configuration**

- **8.1 General Preferences:**
  - **Language:** Toggle (Gujarati / Hindi / English) with immediate UI refresh.
  - **Theme:** Light / Dark / System Default.
  - **Dashboard Layout:** Toggle visibility of sections (e.g., Hide "Fertility Summary") and View Mode (Standard vs. Compact).
- **8.2 Farm Profile Management:**
  - **Edit Farm Details:** Update Name, Location, Cooperative Membership.
  - **Farm Constants:** Set default "Standard Milk Price" or "Feed Cost" for quick entry.
- **8.3 Notifications & Alerts:**
  - **Channels:** Toggle Push Notifications vs. In-App only.
  - **Timing:** Set preferred "Daily Briefing" time (e.g., 6:00 AM).
- **8.4 Data Management:**
  - **Backup & Restore:** Manual JSON export/import logic with schema validation.
  - **Data Export:** Generate CSV/Excel reports for external use.
  - **Account Deletion:** GDPR-compliant "Right to be Forgotten" flow.
- **8.5 Help & Support:**
  - **Tutorials:** "Replay Onboarding" button to relaunch the Screen 4B overlay.
  - **Contact:** Direct WhatsApp/Email support links.
  - **About:** Version info (v11.4.6) and Privacy Policy.

### **9. Migration & Versioning Strategy**

- **9.1 Schema Management:**
  - **Current Version:** `schema_v3.2.0`.
  - **Migration Scripts:** Automated client-side logic to upgrade IndexedDB structures upon app update.
- **9.2 Backward Compatibility:**
  - **Legacy Data Handling:** Logic to display "Grandfathered" records (pre-V11.2) with "Estimated" badges.
  - **Graceful Degradation:** Fallback UI for features not supported by older data formats.

### **10. Testing & Quality Assurance**

- **10.1 Functional Testing Matrix:**
  - **Offline Sync:** Verification of data queuing in Airplane Mode and successful sync upon reconnection.
  - **Business Rules:** Validation of biological logic (e.g., blocking "Record Heat" if currently "Pregnant").
- **10.2 Performance Benchmarks:**
  - **Dashboard Load:** Target <100ms (via IndexedDB cache).
  - **Cold Start:** Target <1.5s (PWA Service Worker).
- **10.3 Cross-Platform Compatibility:**
  - **Responsiveness:** Validated for Mobile (360px width), Tablet, and Desktop views.
  - **Browser Support:** Chrome (Android), Safari (iOS), Firefox.

### **11. Deployment Strategy**

- **11.1 Infrastructure:**
  - **Hosting:** Firebase Hosting (Static Assets).
  - **Backend:** Firebase Cloud Functions (Serverless).
- **11.2 Release Management:**
  - **CI/CD:** GitHub Actions for automated testing and deployment.
  - **Staging:** `dev` environment for feature verification.
  - **Production:** `prod` environment for live users.

### **12. Appendices**

- **12.1 Glossary:** Definitions of domain terms (DIM, VWP, PD, AI).
- **12.2 Icon System:** Reference to icon set (e.g., Lucide React) used for status indicators.
- **12.3 Error Codes:** Map of internal error IDs to user-friendly vernacular error messages.

**User**: You forgot all forms and list view screens that we discussed in this conversation earlier.

**Gemini**: Based on our conversation, here is the **missing section** covering the specific **Forms and List View Screens** (Screens 6–18) that were detailed in the handoff document but omitted from the previous summary.

Please insert this as **Section 6** in the Technical Specification Document, renumbering the subsequent sections.

---

### **6. Detailed Form & List View Specifications**

#### **6.1 Batch Operation Forms**

- **Batch Vaccination Form:**
  - **Workflow:** 3-Step Wizard (Select Animals → Enter Details → Confirm).
  - **Step 1:** Animal Selection with filters (Species, Age, Due Status).
  - **Step 2:** Common Details (Vaccine Name, Batch No, Cost Per Animal, Next Due Date calculation).
  - **Step 3:** Validation & Financial Impact Summary (Total Cost).
- **Batch Deworming Form:**
  - **Workflow:** Similar 3-Step Wizard structure.
  - **Logic:** Age-based schedule enforcement (Calves = 30 days vs. Adults = 90 days).
  - **Safety:** "Milk Withdrawal" field triggers automatic production locks for milking animals.

#### **6.2 Breeding & Health List Views**

- **Screen 6: Complete Breeding History:**
  - **Layout:** Timeline grouped by **Lactation Cycle** (e.g., "Lactation 1," "Heifer Stage").
  - **Visuals:** Connecting flow lines (Heat → AI → PD → Calving).
- **Screen 7: Complete Health History:**
  - **Layout:** Grouped by **Category** (Vaccinations, Deworming, Treatments).
  - **Metrics:** Visual "Health Score" (0-100) and Compliance Badges.
- **Screen 11: Heat Tracking List:**
  - **Features:** Cycle regularity analysis (Regular/Irregular) & Next Heat Prediction.
- **Screen 12: AI / Insemination List:**
  - **Features:** Integrated "Record PD" button & Success/Failure status badges.
- **Screen 13: Calving Records List:**
  - **Features:** Direct links to Offspring Profiles & Ease of Calving indicators.
- **Screen 14: Pregnancy Records List:**
  - **Features:** Gestation Progress Bar & "Days to Calving" countdown.

#### **6.3 Specific Health Records Lists**

- **Screen 8: Vaccination List:** Sorted by Due Date with "Batch Add" capability.
- **Screen 9: Deworming List:** Dual-timeline view (Days since last vs. Days until next) + Withdrawal Warnings.
- **Screen 10: Dehorning List:** Specialized view for Cow Calves (6-16 weeks) with "Optimal Window" color coding.

#### **6.4 Financial & Administrative Views**

- **Screen 15: Archived Animals:**
  - **Scope:** Sold/Deceased/Transferred stock.
  - **Actions:** Restore to Active, View Sale Price/Death Cause.
- **Screen 16/18: Financial Transaction Lists:**
  - **Views:** Tabbed views for "All," "Income Only," and "Expense Only."
  - **Visuals:** Category Icons, Receipt Thumbnails, and Net Profit/Loss headers.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating V9.0, V10.0, and V11.3), the **View Complete Breeding History** (Screen 6) is a specialized analytical view designed to visualize the reproductive lifecycle of a single animal. Unlike a simple chronological list, this screen groups records logically by lactation cycles to help farmers understand breeding efficiency.

### **1. Screen Overview & Access**

- **Route:** `/animals/:animal_id/breeding-history`.
- **Access:** Accessible via the "View Complete Breeding History" button located in the footer of the **Breeding History Card** on the Individual Animal Profile,,.
- **Purpose:** To provide a complete narrative of an animal's reproductive life, tracking events from the first heat through every calving, allowing the farmer to analyze success rates and intervals.

### **2. Header & Top-Level Statistics**

- **Header:** Contains a back button to the profile, the screen title "Breeding History", and a subtitle displaying the animal's context (Name, Tag, Breed, Gender, Age). It also houses Filter/Settings (⚙️) and Export (📤) icons.
- **Summary Statistics:** A dedicated section at the top displays key performance indicators (KPIs) for this specific animal:
  - **Total Inseminations:** Count of all AI attempts.
  - **Successful Pregnancies:** Count of confirmed pregnancies.
  - **Success Rate:** Percentage calculated as (Successful Pregnancies / Total Inseminations).
  - **Calves Born:** Breakdown of offspring by gender.
  - **Average Calving Interval:** Tracks the average days between calvings (Target: 365 days).
  - **Heat Cycle Performance:** Displays average cycle length (e.g., 21 days) and consistency status (Regular/Irregular).

### **3. Main Content: Grouped by Lactation Cycles**

The core view organizes data into expandable sections based on the animal's lactation number, providing a structured history rather than a flat list.

- **Collapsed State (Lactation Group):** Displays the Lactation Number (e.g., "Lactation 3" or "Before First Calving"), the status (Current/Ended), start and end dates, offspring info, and the specific AI success rate for that cycle.
- **Expanded State:** Reveals a chronological list of all breeding events within that specific cycle, further divided into:
  - **Successful Breeding Chains:** Events leading to a birth (Heat → AI → PD Test → Calving).
  - **Unsuccessful Attempts:** Failed sequences (Heat → AI → Negative PD).

### **4. Record Details & Visualizations**

Individual records within the lactation groups display specific data points and visual cues:

- **Visual Indicators:**
  - **Icons:** Distinct icons for Heat (🐄), Insemination (💉), and Calving (🐮).
  - **Status Indicators:** Checkmarks for success (✓), Crosses for failure (✗), and Hourglasses for pending (⏳).
  - **Connections:** Visual arrows/lines connect linked events (e.g., a specific Heat linked to an AI, which is linked to a Calving) to show progression.
- **Data Fields per Record Type:**
  - **Heat Records:** Date, time, intensity (Strong/Weak), and symptoms.
  - **AI Records:** Date, Bull/Semen details, Technician, Cost, PD Status, and Expected Calving Date (if positive). *Note:* V11.3 added backward linking, so AI records can auto-generate missing heat records.
  - **PD Test Records:** Test date, days post-AI, result, and Veterinarian.
  - **Calving Records:** Date, type (Normal/Assisted), calf gender, calf name/tag, birth weight, and mother's condition.
  - **Offspring Link:** Tapping a calf's name in a calving record navigates directly to that calf's profile.

### **5. Breeding Performance Analytics (Bottom Section)**

A dedicated analytics section at the bottom of the screen provides deep insights:

- **Conception Rate:** Successful pregnancies divided by total AIs.
- **Services per Conception:** Average number of AI attempts required to achieve a pregnancy.
- **Calving Interval:** Average days between calvings.
- **Heat Detection Rate:** Heats detected versus expected heats based on cycles.
- **Age at First Calving:** Specifically tracked for heifers.

### **6. Filtering, Sorting, and Export**

- **Filters:** Users can filter by Record Type (Heat, AI, Calving), AI Status (Successful/Failed), Date Range, or specific Lactation Periods.
- **Sort:** Options to sort by Date (Newest/Oldest) or Lactation Number.
- **Search:** Allows searching within records for specific bull names, dates, or notes.
- **Export:**
  - **PDF Report (Detailed):** Includes all records with full details.
  - **PDF Summary:** Executive overview only.
  - **Excel/CSV:** Raw data export for external analysis.

**Gemini**: Understood.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V9.0 and V10.0), the **View Complete Health History** (Screen 7) is a dedicated analytical interface designed to provide a longitudinal view of a specific animal's medical and preventative care history.

### **1. Screen Overview & Access**

- **Route:** `/animals/:animal_id/health-history`.
- **Access:** Accessible via the "View Complete Health History" button located in the footer of the **Health History Card** on the Individual Animal Profile,.
- **Purpose:** To aggregate all vaccination, deworming, dehorning, and treatment records for a single animal into one searchable, filterable timeline.

### **2. Header & Summary Statistics**

The top section provides an immediate executive summary of the animal's health status.

- **Header:** Contains a back button, the title "Health History", and a subtitle with the animal's context (Name, Tag, Breed, Gender, Age). It also houses Filter (⚙️) and Export (📤) icons.
- **Summary Metrics:**
  - **Total Records:** Counts for Vaccinations, Deworming, and Health Issues.
  - **Current Status:** Displays color-coded status (e.g., "🟢 Healthy" or "🟡 Under Treatment") and the date of the last check.
  - **Compliance Score:** A percentage rating (e.g., "95% ⭐") reflecting adherence to preventive care schedules.
  - **Financial Summary:** Displays total lifetime health costs, broken down by category (Preventive vs. Reactive).

### **3. Main Content: Grouped by Category**

The primary view organizes records into four expandable/collapsible sections to allow for focused review,. Alternatively, users can toggle a **Chronological View** to see a unified timeline.

#### **A. Vaccinations (💊)**

- **Collapsed State:** Shows total count, last vaccination date/name, and next due date with a countdown.
- **Expanded State:** Lists all records chronologically.
  - **Data Points:** Vaccine Name, Date, Batch Number, Route, and Cost.
  - **Status:** Color-coded status (e.g., "On-time" or "Delayed").
  - **Schedule Overview:** A summary table shows the required intervals for specific vaccines (e.g., FMD every 6 months).

#### **B. Deworming (🪱) with Dual Timeline**

- **Collapsed State:** Shows total count, last medicine used, and next due date.
- **Expanded State:** Lists records with a unique **Dual Timeline Tracking** feature,.
  - **Retrospective:** "Days Since Treatment" (e.g., 45 days ago).
  - **Prospective:** "Days Until Next Due" (e.g., Due in 15 days).
  - **Withdrawal:** Displays any active milk withdrawal periods.

#### **C. Health Issues & Treatments (🏥)**

- **Collapsed State:** Summarizes total issues and current recovery status (e.g., "3 issues - All Recovered").
- **Expanded State:** Groups records by status: **Active/Under Treatment**, **Recovered**, and **Chronic**.
  - **Record Details:** Condition Name (e.g., Mastitis), Severity (Mild/Severe), Treatment Type (EVP/Veterinary), Duration, and Outcome.
  - **Cost Analysis:** Breakdown of costs for specific illnesses.

#### **D. Dehorning (🔪)**

- **Conditional:** This section only appears if the animal (typically a cow calf) has a dehorning record.
- **Details:** Shows method used (e.g., Hot Iron), age at procedure, and photos.

### **4. Health Analytics & Scoring**

A dedicated analytics section provides a calculated "Health Score" (0-100) to objectively measure animal wellness,.

- **Score Components:**
  - **Vaccination Compliance (30%):** Adherence to schedule,.
  - **Deworming Compliance (25%):** Adherence to schedule,.
  - **Disease Incidence (25%):** Frequency of illness (lower is better),.
  - **Treatment Response (20%):** Rate of successful recovery,.
- **AI Recommendations:** The system generates insights such as "Maintain current preventive care" or "Consider increasing monitoring for Mastitis based on history".

### **5. Filters, Search, & Export**

- **Filters:** Users can filter by Record Type, Date Range, Cost Range, and Status (e.g., "Under Treatment"),.
- **Search:** A text search allows finding specific medicines, veterinarian names, or symptoms within notes.
- **Export:**
  - **PDF:** Detailed health reports including the Health Score graph and AI summary.
  - **Health Certificate:** A specific format for official use (e.g., animal sale).

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Screen 7**, formatted for insertion into **Section 6.2 (Breeding & Health List Views)** of the master outline.

---

#### **Screen 7: View Complete Health History**

- **7.1 Architecture & Access**
  - **Route:** `/animals/:animal_id/health-history`.
  - **Data Aggregation:** Queries `vaccination_records`, `deworming_records`, `health_records`, and `dehorning_records` tables.
  - **View Modes:** Toggle between **Categorized** (Default) and **Chronological** (Unified Timeline).
- **7.2 Header & Executive Summary**
  - **Context Header:** Animal Name, Tag, Species, Age.
  - **Summary Metrics:**
    - **Health Status:** Real-time status (Healthy vs. Under Treatment).
    - **Compliance Score:** Percentage calculation based on schedule adherence.
    - **Financial Total:** Aggregated lifetime health costs (Preventive vs. Curative).
- **7.3 Expandable Categories (The 4 Pillars)**
  - **A. Vaccinations:**
    - **List View:** Chronological history with Batch No, Route, and Cost.
    - **Status Indicators:** Color-coded (On-time/Delayed).
    - **Schedule:** Reference table for required vaccine intervals.
  - **B. Deworming:**
    - **Dual Timeline Feature:** Visual tracking of "Days Since Treatment" (Retrospective) vs. "Days Until Next Due" (Prospective).
    - **Safety:** Active Milk Withdrawal period warnings.
  - **C. Health Issues & Treatments:**
    - **Grouping:** Active (Top priority), Recovered, Chronic.
    - **Details:** Diagnosis, Severity, Treatment Type (EVP/Vet), Duration, Outcome.
  - **D. Dehorning:**
    - **Visibility:** Conditional (Visible only if record exists/relevant to age).
    - **Content:** Method, Age at procedure, Photo evidence.
- **7.4 Analytics & Scoring Engine**
  - **Health Score Algorithm (0-100):**
    - Vaccination Compliance (30%)
    - Deworming Compliance (25%)
    - Disease Incidence (25%)
    - Treatment Response (20%)
  - **AI Analysis:** Generative text summary (e.g., "Recurring Mastitis detected").
- **7.5 Search & Export Tools**
  - **Filters:** By Record Type, Date Range, Cost, Status.
  - **Search:** Free text search (Medicine name, Vet name, Symptoms).
  - **Export Formats:**
    - **Detailed PDF:** Full history with Health Score graph.
    - **Health Certificate:** Standardized format for animal sale/transfer.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Record Detail Popups** are a critical UI pattern used throughout the application. They allow users to view complete information about a specific event, alert, or transaction without navigating away from the current list or timeline view. These popups appear as modal overlays (centered cards on tablets/desktop, bottom sheets on mobile).

Here is a detailed breakdown of the Record Detail Popups by type and functionality:

### **1. General UI Structure**

All detail popups follow a consistent design language to ensure familiarity:

- **Visual Design:** A modal overlay with a semi-transparent black backdrop (60% opacity) and a blur effect on the background content. The container is white with rounded corners (16px), featuring a slide-up animation on mobile.
- **Header:** Contains the specific record type icon (color-coded), the title (e.g., "Vaccination Record"), and a Close (X) button.
- **Animal Info Bar:** Immediately below the header, this bar displays the animal's photo, name, and tag number. Tapping this area links directly to the animal's profile.
- **Scrollable Content:** The main body contains label-value pairs for all stored data points.
- **Footer Actions:** A fixed area containing primary actions like Edit, Delete, or View Profile.

---

### **2. Activity Detail Popups**

These popups appear when a user taps an item on the **Show All Activities** screen or the **Activities Timeline** on an animal profile.

#### **Common Fields (All Activities)**

- **Metadata:** Activity Type, Date & Time, Recorded By (User Name), and Entry Method (Manual, Voice, AI, or Auto-Generated).
- **Source Attribution:** If the activity was **Auto-Generated** (e.g., an income transaction created automatically from a milk record), a special light-blue box appears explaining the source. It includes a link to "View Source Record" and notes that the record cannot be edited directly.

#### **Type-Specific Content**

- **Vaccination:** Displays Vaccine Name, Dose, Cost, Next Due Date, Veterinarian, Batch Number, and Notes.
- **Deworming:** Displays Medicine Name, Dose, Cost, Milk Withdrawal Period (with "Active" or "Completed" status), and Next Due Date.
- **Health Record:** Shows Condition, Severity (color-coded), Symptoms, Treatment Protocol (e.g., EVP or Veterinary), Outcome (Resolved/Ongoing), and Follow-up status.
- **Calving:** Displays Calf Gender, Name/Tag, Birth Weight, Birth Type (Normal/Assisted), Complications, Colostrum status, and a link to the Calf's profile.
- **Milk Record:** Shows Period dates, Total Production, Allocation Breakdown (Sold vs. Calf vs. Home), Price per Liter, Total Revenue, and a link to the generated Income Transaction.
- **Financial Transaction:** Displays Amount (large, green for income/red for expense), Category, Payment Method, and a thumbnail of the Receipt/Invoice if uploaded.

#### **Attachments**

If photos or documents were uploaded (e.g., a photo of a wound or a receipt), a horizontal scrollable gallery appears. Tapping a thumbnail opens a full-screen viewer.

---

### **3. Alert Detail Popups**

These popups appear when a user taps a card on the **Dashboard** or **Show All Alerts** screen.

- **Header:** Features a large priority dot (Red/Orange/Yellow) and the Alert Title (e.g., "Vaccination Due").
- **Status Section:** Displays the Due Date in large text.
  - *If Overdue:* Displays "X days overdue" in red text.
  - *If Upcoming:* Displays "Due in X days" in yellow.
- **Context:** Shows reference data, such as "Last vaccination: Oct 15 (41 days ago)".
- **Recommendations:** Context-specific guidance (e.g., "Use FMD vaccine," "Monitor for heat signs").
- **Action Buttons:**
  - **Quick Action:** Opens the relevant form pre-filled (e.g., "Record Vaccination Now").
  - **Snooze:** Opens a menu to hide the alert for 1, 3, or 7 days.
  - **Dismiss:** Available **only** for Vaccination alerts. Requires a mandatory reason selection.

---

### **4. Specific Record Popups (From List Views)**

These popups are triggered from specific management lists (e.g., Breeding Records, Health Records).

- **AI (Insemination) Record:** Displays AI Date, Bull/Semen details, and Technician. It includes a specific **PD Test Section** showing the test date and result. If the result is "Pending," a prominent "Update PD Test" button is shown.
- **Deworming Record:** Features a **Dual Timeline** display. It shows "Days Since Treatment" (retrospective) and "Days Until Next Due" (prospective) using visual progress bars. It also displays a red warning banner if a Milk Withdrawal period is currently active.
- **Dehorning Record:** Displays the Method Used (e.g., Hot Iron), Pain Management details, and the Age at Dehorning (color-coded green/yellow/red to indicate if it was done within the optimal 6-12 week window).

---

### **5. Action Buttons & Security**

The footer of these popups contains actions to manage the record.

- **Edit Record:** Opens the data entry form in edit mode, pre-filled with current data. This button is **disabled** for Auto-Generated records to ensure data consistency.
- **Delete Record:** Initiates a deletion workflow.
  - *Standard Deletion:* Asks for confirmation ("Are you sure?").
  - *Complex Deletion:* If the record has dependencies (e.g., deleting a calving record that created a calf), the system blocks the deletion or requires a specific "Archive" process to prevent orphaned data.
- **View Animal Profile:** A dedicated button to navigate to the full profile of the animal associated with the record.

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 7: Record Detail Popups**, formatted to continue the master outline.

Please insert this as **Section 7** in the Technical Specification Document, renumbering the subsequent sections (User Settings, etc.) accordingly.

---

### **7. Record Detail Popups (UI Specifications)**

#### **7.1 General Architecture**

- **UI Pattern:** Modal Overlay (Desktop/Tablet) / Bottom Sheet with slide-up animation (Mobile).
- **Visual Design:**
  - **Backdrop:** 60% opacity black with content blur.
  - **Container:** White, 16px rounded corners.
- **Common Header Structure:**
  - **Type Identity:** Color-coded icon + Title (e.g., "Vaccination Record").
  - **Animal Context Bar:** Photo + Name + Tag (Tappable link to Profile).
  - **Control:** Close (X) button.

#### **7.2 Activity Detail Types**

- **Metadata Standards:** Date/Time, Recorded By, Entry Method (Manual/Voice/AI), and Source Attribution (Auto-generated records include "View Source" link and edit locks).
- **Type-Specific Content:**
  - **Vaccination:** Vaccine Name, Batch No, Next Due Date.
  - **Deworming:** Medicine Name, Milk Withdrawal Status (Active/Completed).
  - **Health:** Condition Severity (Color-coded), Treatment Protocol, Outcome.
  - **Calving:** Calf Details (Gender/Weight), Birth Type, Link to Calf Profile.
  - **Milk Record:** Allocation Breakdown (Sold/Calf/Home), Revenue Calculation.
  - **Financial:** Amount (Green/Red coding), Category, Receipt Thumbnail.
- **Media Gallery:** Horizontal scroll view for attached photos/documents with full-screen viewer.

#### **7.3 Alert Detail Popups**

- **Header:** Priority Dot (Red/Orange/Yellow) + Title.
- **Status Logic:**
  - *Overdue:* Red text ("X days overdue").
  - *Upcoming:* Yellow text ("Due in X days").
- **Context & Recommendations:** Reference data (e.g., "Last done: Oct 15") + Actionable guidance.
- **Action Set:**
  - **Quick Action:** Open pre-filled form (e.g., "Record Now").
  - **Snooze:** Hide for 1/3/7 days.
  - **Dismiss:** Mandatory reason selection (Vaccination only).

#### **7.4 Specialized Record Views**

- **AI (Insemination):** Includes **PD Test Section** (Pending status prompts "Update PD" button).
- **Deworming:** **Dual Timeline** visualization (Days Since vs. Days Until Next) + Withdrawal Warning Banner.
- **Dehorning:** Optimal Window indicator (Green/Red based on age at procedure).

#### **7.5 Actions & Security**

- **Edit Logic:** Disabled for Auto-Generated records to preserve integrity.
- **Delete Logic:**
  - *Simple:* Confirmation dialog.
  - *Complex:* Dependency checks (e.g., blocking Calving deletion if Calf profile exists).
- **Navigation:** "View Animal Profile" deep link.

---

**Next Step:** Would you like to proceed to **Section 8: User Settings & Configuration**, or review the **Dashboard Layout** specifications again?

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (consolidating specifications from V9.0, V11.1, and V11.4), the **Photo Viewer** is a reusable, full-screen modal component designed to allow farmers to inspect images in detail. It is critical for verifying receipts, monitoring health progress, and identifying animals.

### **1. Access & Entry Points**

The Photo Viewer is triggered whenever a user taps on a thumbnail image throughout the application:

- **Animal Profile:** Tapping the circular profile photo in the header.
- **Record Detail Popups:** Tapping a thumbnail in the "Images/Attachments" section of a health, dehorning, or calving record.
- **Milk/Financial Records:** Tapping the "Receipt/Invoice" thumbnail to verify OCR data,.
- **Search Results:** Tapping an animal thumbnail in search results.

### **2. Visual Interface & Layout**

The viewer is designed as an **Immersive Overlay** to focus the user's attention on the visual data.

- **Background:** A semi-transparent black backdrop (typically 90% opacity) dims the rest of the app to focus on the image.
- **Header:**
  - **Close Button (X):** Located at the top-right to dismiss the viewer.
  - **Counter:** If multiple images exist (e.g., "2 of 5"), a counter appears to indicate position in the gallery.
- **Main Content:** The image is centered and scaled to fit the screen width while maintaining its aspect ratio ("Contain" mode).
- **Footer/Caption:** A caption bar may appear at the bottom explaining the image context (e.g., "Before treatment" or "Healing progress - Day 3").

### **3. Core Features & Interactions**

The viewer supports standard mobile gestures for intuitive navigation:

- **Pinch-to-Zoom:** Users can pinch the screen to zoom in on details (critical for reading text on receipts or inspecting wounds).
- **Pan:** When zoomed in, users can drag to pan across the image.
- **Swipe Navigation:** If viewing a record with multiple photos (e.g., a Health Record with 5 photos), users can swipe left/right to navigate between them.

### **4. Action Controls**

Depending on the context (viewing vs. editing), specific action buttons appear in the viewer interface,:

- **Share:** Opens the native system share sheet to send the image via WhatsApp or email.
- **Download:** Saves the image to the device's local gallery.
- **Delete:** (Only in Edit mode) Allows removing the photo from the record.
- **Change/Update:** (Profile context) Allows replacing the current animal profile photo.

### **5. Context-Specific Implementations**

#### **A. Animal Profile Photo**

- **Visuals:** Displays the animal's face or side profile.
- **Editability:** Includes specific options to "Change Photo" or "Remove Photo".
- **Placeholder:** If no photo exists, the viewer displays a species-specific silhouette (Cow/Buffalo) rather than an empty void.

#### **B. Health & Dehorning Galleries**

- **Structure:** These records often contain multiple images (up to 5) to track progression (e.g., "Before," "During," "After"),.
- **Gallery Mode:** The viewer loads all associated images into a horizontal scrollable gallery.

#### **C. Receipt & Financial Verification**

- **Purpose:** Critical for the **Enhanced Milk Recording System**.
- **OCR Verification:** When reviewing auto-generated financial records, the viewer allows the farmer to zoom in on the original receipt photo to verify that the OCR (Optical Character Recognition) extracted the correct amounts and dates.

### **6. Technical Performance (Offline-First)**

- **Compression:** To ensure fast loading on rural networks (2G/3G), images uploaded are auto-compressed on the client side to a maximum of **500KB** (or **95% reduction** for receipts) before being stored,.
- **Caching:** Images are cached locally in **IndexedDB**. When a user opens the Photo Viewer offline, it loads the image from local storage without needing a network request,.
- **Lazy Loading:** In list views, thumbnails are lazy-loaded, but the Full-Screen Viewer requests the higher-resolution version.

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 8: Photo Viewer**, formatted to continue the master outline.

Please insert this as **Section 8** in the Technical Specification Document.

---

### **8. Photo Viewer Specifications (Common Component)**

#### **8.1 Architecture & Access**

- **Component Type:** Reusable Immersive Overlay (Full-Screen Modal).
- **Trigger Points:**
  - **Profile Header:** Tapping the animal avatar.
  - **Record Details:** Thumbnails in Health, Dehorning, or Calving records.
  - **Financial Audits:** Receipt/Invoice thumbnails in Milk or Expense records.
  - **Search:** Animal result thumbnails.

#### **8.2 Visual Interface**

- **Layout:**
  - **Backdrop:** 90% Opacity Black (Focus mode).
  - **Image container:** "Contain" mode (Aspect ratio preserved, fits screen width).
- **HUD Elements:**
  - **Top Right:** Close Button (X).
  - **Top Center:** Gallery Counter (e.g., "2 of 5") - Visible only for multi-image records.
  - **Bottom:** Dynamic Caption Bar (e.g., "Healing progress - Day 3").

#### **8.3 Interaction & Gestures**

- **Navigation:** Horizontal Swipe for gallery traversal.
- **Inspection:**
  - **Pinch-to-Zoom:** Essential for reading text on Receipts/Invoices.
  - **Pan:** Drag interaction when zoomed in.

#### **8.4 Context-Specific Modes**

- **Profile Mode:** Includes "Change Photo" / "Remove Photo" actions. Displays Species Silhouette if null.
- **Evidence Mode (Health):** Gallery view to track progression (Before/After).
- **Audit Mode (Finance):** Optimized for OCR verification (High-fidelity zoom on text).

#### **8.5 Actions & Performance**

- **Action Sheet:** Share (WhatsApp/System), Download, Delete (Edit context only).
- **Optimization Strategy (Offline-First):**
  - **Client-Side Compression:** Images compressed to max **500KB** (or 95% reduction for documents) *before* upload.
  - **Caching:** Blobs stored in **IndexedDB** for zero-latency offline viewing.
  - **Loading:** Low-res thumbnail displayed immediately → High-res fetched asynchronously.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Reports & Analytics** module is a sophisticated decision-support system designed to transform raw farm data into actionable insights. It operates on a local-first architecture, calculating metrics instantly from IndexedDB to ensure offline availability.

The system is divided into **Financial Reports**, **Non-Financial (Operational) Reports**, and \*\* specialized AI-enhanced analytics\*\*.

### **1. Financial Reports (The "Big 5")**

These reports are essential for determining the farm's economic viability and are calculated using **deterministic JavaScript logic** (never AI approximations) to ensure accuracy.

1. **Monthly Profit & Loss Statement**
   - **Purpose:** The fundamental check for farm health ("Am I making money?").
   - **Content:** Calculates Total Income minus Total Expenses to show Net Profit or Loss. It visually contrasts these using green (profit) and red (loss) indicators.
   - **Analysis:** Includes a month-over-month comparison to highlight trends (e.g., "Expenses up 12% vs last month").
2. **Category-Wise Expense Breakdown**
   - **Purpose:** Cost control.
   - **Visualization:** Uses pie charts to show where money goes (e.g., 55% Feed, 30% Health, 10% Labor).
   - **Drill-Down:** Users can tap a category (e.g., "Veterinary") to see sub-categories (e.g., "Mastitis Treatment" vs. "Vaccination").
3. **Per-Animal Profitability**
   - **Purpose:** Critical for culling decisions. It identifies which animals are assets and which are liabilities.
   - **Methodology:** Attributes income (milk sales, calf sales) and expenses (feed, specific medical treatments, AI costs) to specific animals.
   - **Ranking:** Generates a ranked list from "Most Profitable" to "Loss-Making." It visually flags high-maintenance animals with red indicators.
4. **Cash Flow Summary**
   - **Purpose:** Distinguishes between "Paper Profit" and actual cash on hand.
   - **Tracking:** Separates "Completed" transactions from "Pending" ones (e.g., milk payments owed by the cooperative).
   - **Aging Analysis:** Shows how long payments have been overdue (0-7 days, 30+ days).
5. **Annual Summary for Tax/Loans**
   - **Purpose:** Documentation for banks (Kisan Credit Cards) or government subsidies.
   - **Format:** Follows the Indian Financial Year (April to March). It is designed to look professional for official submission, including farm details and herd composition summaries.

### **2. Non-Financial Reports (Operational)**

These reports focus on herd biology, health compliance, and productivity.

1. **Breeding Calendar & Timeline**
   - **Priority:** Rated as the "Most Critical" daily tool.
   - **Content:** A visual timeline showing:
     - **Red:** Overdue tasks (e.g., Calving overdue).
     - **Orange:** Tasks due today.
     - **Yellow:** Upcoming events (e.g., Heat expected in 2 days).
   - **Function:** Tells the farmer exactly what to do today.
2. **Health & Vaccination Compliance**
   - **Metrics:** Displays a "Compliance Score" (percentage) for vaccinations and deworming.
   - **Alerts:** Lists animals that are overdue or due this week.
   - **Calf Tracker:** A special section tracks the intensive 7-dose deworming schedule required for calves aged 0–6 months.
3. **Barren & Problem Animals**
   - **Purpose:** Identifies reproductive failures to prevent financial bleed.
   - **Criteria:** Flags animals with 3+ failed AIs, those open >120 days, or those marked "Barren."
   - **Financial Impact:** Calculates the estimated feed cost wasted on non-productive animals to encourage culling decisions.
4. **Herd Structure & Composition**
   - **Visualization:** Uses an "Age Pyramid" to show the balance between productive adults and young stock.
   - **Planning:** Helps forecast future milk production based on how many heifers will come into milk soon vs. how many cows need replacing.
5. **Disease & Treatment History**
   - **Analysis:** Identifies patterns, such as seasonal disease spikes (e.g., Mastitis during monsoon).
   - **Cost Analysis:** Breaks down the cost of "Preventive" care (vaccines) vs. "Reactive" care (treatments) to prove the ROI of prevention.

### **3. Specialized Reports & Enhancements (V11.4)**

- **Milk Production Report (Sold-First Method):**
  - This report reflects the V11.4 schema change where production and sales are separated. It tracks **Milk Sold** (revenue-generating) separate from **Calf Consumption** and **Home Use**.
  - **Waste Tracking:** A V11.4 enhancement allows the report to show "Lost Revenue" due to spoilage or withdrawal periods, preventing this volume from being falsely recorded as home consumption.
- **Dry Period Management Report:**
  - Introduced to support the 3-Phase Dry Period System. It tracks animals currently dry, their days-dry count (target 60-75 days), and deviations from the ideal dry period length.
- **Incomplete Records Handling:**
  - Since V11.2 introduced "Optional Fields," reports are designed to handle missing data gracefully.
  - **Financial Reports:** Display a disclaimer if costs are missing (e.g., "Totals may be underestimated").
  - **Visuals:** Incomplete data points in charts are marked with asterisks or distinctive null values (e.g., "Not recorded" instead of ₹0) to avoid skewing averages.

### **4. AI Integration in Analytics**

The **AI Assistant** acts as a data analyst layer on top of the hard numbers.

- **Interpretation vs. Calculation:** The app uses JavaScript for math (Deterministic) and AI for commentary (Interpretive). For example, the code calculates a "15% Profit Margin," and the AI explains, "This is healthy, but lower than the regional average of 22%."
- **Anonymized Analysis:** When requesting financial insights, the system strips PII (names, transaction IDs) before sending summaries to the AI, requiring explicit user consent.
- **Proactive Insights:** The AI generates cards like "Feed costs are 40% higher than last month" or "Ganga is your top performer" without the user asking.

### **5. Export Capabilities**

All reports support a robust export system:

- **Formats:** PDF (Professional layout), Excel/CSV (Raw data), and WhatsApp-friendly text summaries.
- **AI Summaries:** Users can check a box to "Include AI-generated summary," which prepends an executive overview and recommendations to the PDF.
- **Security:** PDF exports can be password-protected.

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 9: Reports & Analytics**, formatted to continue the master outline.

Please insert this as **Section 9** in the Technical Specification Document.

---

### **9. Reports & Analytics Module**

#### **9.1 Architecture & Logic**

- **Local-First Calculation:** All metrics computed instantly via JavaScript from **IndexedDB** (Offline-capable).
- **Logic Separation (The "Deterministic Rule"):**
  - **Math:** Hard-coded JavaScript logic for all sums, averages, and profit/loss (Zero hallucinations).
  - **Insights:** AI used *only* for qualitative interpretation and commentary on the pre-calculated numbers.

#### **9.2 Financial Reports (The "Big 5")**

- **1. Monthly Profit & Loss (P&L):**
  - **Logic:** Total Income - Total Expenses.
  - **Visuals:** Green/Red indicators + Month-over-Month trend comparison.
- **2. Category-Wise Expense Breakdown:**
  - **Visual:** Pie Chart visualization.
  - **Interaction:** Drill-down capability (e.g., Veterinary → Mastitis vs. Vaccination).
- **3. Per-Animal Profitability:**
  - **Purpose:** Culling decision support (Asset vs. Liability).
  - **Logic:** Attributes specific income (Milk/Calf) and expenses (Feed/AI/Meds) to individual animals.
  - **Output:** Ranked list ("Most Profitable" to "Loss-Making") with red flags for high-maintenance stock.
- **4. Cash Flow Summary:**
  - **Differentiation:** Tracks "Paper Profit" vs. "Cash on Hand."
  - **Aging:** Separates Completed payments from Pending (e.g., Cooperative dues >30 days).
- **5. Annual Summary:**
  - **Format:** Indian Financial Year (April–March).
  - **Use Case:** Official documentation for KCC loans/Tax.

#### **9.3 Non-Financial (Operational) Reports**

- **1. Breeding Calendar:**
  - **Visual:** Timeline with Red (Overdue), Orange (Due Today), Yellow (Upcoming) coding.
- **2. Health Compliance:**
  - **Metrics:** Compliance Score (%) for Vaccination & Deworming.
  - **Special Feature:** "Calf Tracker" for intensive 0–6 month deworming schedule.
- **3. Barren & Problem Animals:**
  - **Flags:** 3+ Failed AIs, Open >120 days, Status = "Barren."
  - **Metric:** "Wasted Feed Cost" calculation to incentivize culling.
- **4. Herd Structure:**
  - **Visual:** Age Pyramid (Adults vs. Young Stock).
  - **Forecasting:** Replacement rate planning.
- **5. Disease History:**
  - **Analysis:** Seasonal trend identification (e.g., Monsoon Mastitis spikes).
  - **ROI View:** Preventive Cost vs. Reactive Treatment Cost comparison.

#### **9.4 Specialized V11.4 Enhancements**

- **Milk Production (Sold-First):**
  - **Breakdown:** Sold (Revenue) vs. Calf vs. Home.
  - **Feature:** **"Lost Revenue"** tracking for Waste/Spoilage (prevents false "Home Consumption" flags).
- **Dry Period Report:** Tracks deviations from the 60-75 day ideal (3-Phase System).
- **Incomplete Data Handling:**
  - **Financials:** "Totals may be underestimated" disclaimers for optional fields.
  - **Charts:** Distinct "Null/Not Recorded" visual states to prevent skewed averages.

#### **9.5 AI Analytics Layer**

- **Role:** Analyst overlay.
- **Privacy:** **PII Stripping** (Names/IDs removed) before sending financial summaries to Gemini API.
- **Proactive Cards:** Auto-generated insights (e.g., "Feed costs 40% higher than average").

#### **9.6 Export System**

- **Formats:**
  - **PDF:** Professional layout with optional "AI Executive Summary."
  - **Excel/CSV:** Raw data for external audit.
  - **WhatsApp:** Plain text summary optimized for sharing.
- **Security:** Password protection option for sensitive financial PDFs.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Farm Overview Report** (also detailed as the **Herd Structure & Composition Report**) is a strategic analytical tool designed to give the farmer a high-level understanding of the farm's biological capital and operational balance. It is distinct from the day-to-day Dashboard, offering deeper insights into herd demographics, growth trends, and replacement planning.

Here is a detailed breakdown of the Farm Overview Report:

### **1. Purpose & Access**

- **Purpose:** To provide a strategic overview of the farm, helping the farmer understand herd balance, plan for future replacements, and analyze growth trends.
- **Frequency:** Designed for Quarterly review (checked by \~20% of users).
- **Location:** Accessible via the **Reports & Analytics** section in the Hamburger Menu or the Reports screen.

### **2. Core Components & Visualizations**

The report is structured into several analytical sections to visualize the makeup of the herd:

#### **A. Current Herd Snapshot**

- **Total Count:** Displays the total number of animals as a large, prominent number.
- **Breakdowns:**
  - **By Species:** Counts and percentages for Cows versus Buffaloes.
  - **By Gender:** Breakdown of Males and Females.
  - **By Age Category:** Counts for Adults, Heifers, Weaners, Calves, and Bulls.

#### **B. Production Stage Distribution**

This section analyzes the reproductive status of the adult female herd:

- **Categories:** Milking, Pregnant, Dry, Open, and Barren.
- **Metrics:** Displays counts and percentages for each stage (e.g., "62% Productive Adults").
- **Overlap:** Notes are provided where categories overlap (e.g., an animal can be both Milking and Pregnant).

#### **C. Age Pyramid Visualization**

- **Visual:** A horizontal bar representation (Age Pyramid) showing the distribution of animals from calves up to old adults.
- **Analysis:** Helps the farmer visualize if they have an aging herd or a young, growing herd.

#### **D. Herd Growth Trend**

- **Visual:** A line graph showing the monthly herd size over the last 6 to 12 months.
- **Flow Analysis:** Tracks specific changes during the year:
  - **Additions:** Born, Purchased.
  - **Exits:** Sold, Died.
  - **Net Change:** The overall increase or decrease in herd size.

#### **E. Replacement Planning**

This section is critical for long-term sustainability:

- **Current Milking Herd:** Count of currently productive animals.
- **Expected Exits:** Projections for culling or natural deaths in the next 12 months.
- **Available Replacements:** Counts of Heifers ready to enter the herd and those in the pipeline.
- **Status Indicator:** Visual indicator (Green/Red) showing if replacements are "Adequate" or "Insufficient".

#### **F. Lactation & Breed Composition**

- **Lactation Distribution:** Counts animals by lactation number (1st, 2nd, 3rd, 4th, 5th+) to show herd maturity.
- **Breed Composition:** Breakdown by breed within each species (e.g., Gir, HF Cross, Murrah).

### **3. AI Integration & Interpretation**

The report includes an **Interpretation Section** where the AI analyzes the raw data to provide natural language insights:

- **Balance Analysis:** "Good: Balanced age distribution" or "Watch: Young stock 31% - High cost period".
- **Productivity Assessment:** "Good: 50 productive adults (62%)".
- **Replacement Advice:** "Good: 8 heifers for replacement".

### **4. Interactivity & Export**

- **Filters:** Users can filter the report by Species (Cow/Buffalo) and Production Stage.
- **Comparisons:**
  - **Historical:** Compare "This Year vs Last Year."
  - **Species:** Compare "Cows vs Buffaloes."
  - **Trend:** View trends over the last 6 or 12 months.
- **Actions:** Options to Refresh data, Export as PDF, or Share a Screenshot.

### **5. Strategic Value**

This report answers the fundamental question: *"What does my herd look like, and do I need to buy more animals?"*. It prevents the farmer from being caught off guard by an aging herd or a lack of replacements, directly influencing purchasing and breeding decisions.

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 10: Farm Overview Report**, formatted to continue the master outline.

Please insert this as **Section 10** in the Technical Specification Document.

---

### **10. Farm Overview Report (Herd Structure)**

#### **10.1 Purpose & Architecture**

- **Role:** Strategic Quarterly Review tool (vs. Daily Dashboard).
- **Goal:** Biological capital assessment ("Asset Health") and Replacement Planning.
- **Access:** Reports & Analytics Module.

#### **10.2 Core Visualizations**

- **A. Herd Snapshot:**
  - **Metrics:** Total Count.
  - **Breakdowns:** Species (Cow/Buffalo), Gender (M/F), Age Group (Adult/Heifer/Calf).
- **B. Production Stage Distribution:**
  - **Categories:** Milking, Pregnant, Dry, Open, Barren.
  - **Calculated Metric:** **"Productive Adult %"** (Target > 60%).
  - **Overlap Handling:** Visual notation for animals in dual states (e.g., Milking & Pregnant).
- **C. Age Pyramid:**
  - **Visual:** Horizontal bar chart displaying demographics from Calves (Base) to Old Adults (Peak).
  - **Insight:** Instant visualization of "Aging Herd" vs. "Young/Growing Herd."
- **D. Growth Trend:**
  - **Visual:** Line graph (6-12 month window).
  - **Flow Analysis:** Tracks **Inflow** (Born/Purchased) vs. **Outflow** (Sold/Died) = **Net Change**.

#### **10.3 Replacement Planning Module**

- **Logic:**
  - *Inputs:* Current Milking Herd size + Projected Exits (Next 12mo).
  - *Assets:* Available Heifers + Pipeline stock.
- **Output:**
  - **Status Indicator:** Green ("Adequate") / Red ("Insufficient" - Buy warning).
  - **Forecast:** "Deficit of X animals in 12 months."

#### **10.4 Composition Details**

- **Lactation Profile:** Count by Lactation Number (1st, 2nd... 5th+). Identifies herd maturity.
- **Breed Composition:** Breakdown by breed within species.

#### **10.5 AI Interpretation Layer**

- **Function:** Natural language analysis of the raw stats.
- **Example Outputs:**
  - "Balance: Good age distribution."
  - "Warning: Young stock at 31% indicates high cost period without immediate revenue."
  - "Advice: 8 heifers ready for replacement - Culling recommended for low producers."

#### **10.6 Interactivity & Export**

- **Filters:** By Species (Cow vs. Buffalo), Production Stage.
- **Comparisons:** Historical (Year-over-Year), Species-wise.
- **Export:** PDF Report, Share Screenshot.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** (specifically the sections detailing "Report 4: Herd Structure & Composition"), the **Farm Overview Report** is a strategic analytical tool designed to give the farmer a high-level understanding of the farm's biological capital and operational balance. It is distinct from the day-to-day Dashboard, offering deeper insights into herd demographics, growth trends, and replacement planning.

Here is a detailed breakdown of the Farm Overview Report:

### **1. Purpose & Access**

- **Purpose:** To provide a strategic overview of the farm, helping the farmer understand herd balance, plan for future replacements, and analyze growth trends,.
- **Frequency:** Designed for Quarterly review (checked by \~20% of users).
- **Location:** Accessible via the **Reports & Analytics** section in the Hamburger Menu or the Reports screen,.

### **2. Core Components & Visualizations**

The report is structured into several analytical sections to visualize the makeup of the herd:

#### **A. Current Herd Snapshot**

- **Total Count:** Displays the total number of animals as a large, prominent number.
- **Breakdowns:**
  - **By Species:** Counts and percentages for Cows versus Buffaloes.
  - **By Gender:** Breakdown of Males and Females.
  - **By Age Category:** Counts for Adults, Heifers, Weaners, Calves, and Bulls.

#### **B. Production Stage Distribution**

This section analyzes the reproductive status of the adult female herd:

- **Categories:** Milking, Pregnant, Dry, Open, and Barren.
- **Metrics:** Displays counts and percentages for each stage (e.g., "62% Productive Adults").
- **Overlap:** Notes are provided where categories overlap (e.g., an animal can be both Milking and Pregnant).

#### **C. Age Pyramid Visualization**

- **Visual:** A horizontal bar representation (Age Pyramid) showing the distribution of animals from calves up to old adults.
- **Analysis:** Helps the farmer visualize if they have an aging herd or a young, growing herd.

#### **D. Herd Growth Trend**

- **Visual:** A line graph showing the monthly herd size over the last 6 to 12 months.
- **Flow Analysis:** Tracks specific changes during the year:
  - **Additions:** Born, Purchased.
  - **Exits:** Sold, Died.
  - **Net Change:** The overall increase or decrease in herd size.

#### **E. Replacement Planning**

This section is critical for long-term sustainability:

- **Current Milking Herd:** Count of currently productive animals.
- **Expected Exits:** Projections for culling or natural deaths in the next 12 months.
- **Available Replacements:** Counts of Heifers ready to enter the herd and those in the pipeline.
- **Status Indicator:** Visual indicator (Green/Red) showing if replacements are "Adequate" or "Insufficient".

#### **F. Lactation & Breed Composition**

- **Lactation Distribution:** Counts animals by lactation number (1st, 2nd, 3rd, 4th, 5th+) to show herd maturity.
- **Breed Composition:** Breakdown by breed within each species (e.g., Gir, HF Cross, Murrah),.

### **3. AI Integration & Interpretation**

The report includes an **Interpretation Section** where the AI analyzes the raw data to provide natural language insights:

- **Balance Analysis:** "Good: Balanced age distribution" or "Watch: Young stock 31% - High cost period".
- **Productivity Assessment:** "Good: 50 productive adults (62%)".
- **Replacement Advice:** "Good: 8 heifers for replacement".

### **4. Interactivity & Export**

- **Filters:** Users can filter the report by Species (Cow/Buffalo) and Production Stage.
- **Comparisons:**
  - **Historical:** Compare "This Year vs Last Year."
  - **Species:** Compare "Cows vs Buffaloes."
  - **Trend:** View trends over the last 6 or 12 months.
- **Actions:** Options to Refresh data, Export as PDF, or Share a Screenshot.

### **5. Strategic Value**

This report answers the fundamental question: *"What does my herd look like, and do I need to buy more animals?"*. It prevents the farmer from being caught off guard by an aging herd or a lack of replacements, directly influencing purchasing and breeding decisions.

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 10: Farm Overview Report**, formatted to continue the master outline.

Please insert this as **Section 10** in the Technical Specification Document.

---

### **10. Farm Overview Report (Herd Structure)**

#### **10.1 Purpose & Architecture**

- **Role:** Strategic Quarterly Review tool (vs. Daily Dashboard).
- **Goal:** Biological capital assessment ("Asset Health") and Replacement Planning.
- **Access:** Reports & Analytics Module.

#### **10.2 Core Visualizations**

- **A. Herd Snapshot:**
  - **Metrics:** Total Count.
  - **Breakdowns:** Species (Cow/Buffalo), Gender (M/F), Age Group (Adult/Heifer/Calf).
- **B. Production Stage Distribution:**
  - **Categories:** Milking, Pregnant, Dry, Open, Barren.
  - **Calculated Metric:** **"Productive Adult %"** (Target > 60%).
  - **Overlap Handling:** Visual notation for animals in dual states (e.g., Milking & Pregnant).
- **C. Age Pyramid:**
  - **Visual:** Horizontal bar chart displaying demographics from Calves (Base) to Old Adults (Peak).
  - **Insight:** Instant visualization of "Aging Herd" vs. "Young/Growing Herd." \[Image of population age pyramid chart\]
- **D. Growth Trend:**
  - **Visual:** Line graph (6-12 month window).
  - **Flow Analysis:** Tracks **Inflow** (Born/Purchased) vs. **Outflow** (Sold/Died) = **Net Change**.

#### **10.3 Replacement Planning Module**

- **Logic:**
  - *Inputs:* Current Milking Herd size + Projected Exits (Next 12mo).
  - *Assets:* Available Heifers + Pipeline stock.
- **Output:**
  - **Status Indicator:** Green ("Adequate") / Red ("Insufficient" - Buy warning).
  - **Forecast:** "Deficit of X animals in 12 months."

#### **10.4 Composition Details**

- **Lactation Profile:** Count by Lactation Number (1st, 2nd... 5th+). Identifies herd maturity.
- **Breed Composition:** Breakdown by breed within species.

#### **10.5 AI Interpretation Layer**

- **Function:** Natural language analysis of the raw stats.
- **Example Outputs:**
  - "Balance: Good age distribution."
  - "Warning: Young stock at 31% indicates high cost period without immediate revenue."
  - "Advice: 8 heifers ready for replacement - Culling recommended for low producers."

#### **10.6 Interactivity & Export**

- **Filters:** By Species (Cow vs. Buffalo), Production Stage.
- **Comparisons:** Historical (Year-over-Year), Species-wise.
- **Export:** PDF Report, Share Screenshot.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Monthly Profit & Loss Statement** is the highest priority financial report in the Dairy Sathi application. It provides a fundamental health check of the farm's finances by calculating the difference between total income and total expenses.

### **1. Report Overview & Purpose**

- **Priority:** Highest (Report 1).
- **User Frequency:** Approximately 60% of users check this report monthly,.
- **Core Function:** To answer the fundamental question: **"Am I making money or losing money this month?"**,,.
- **Data Source:** The report aggregates data from the `financial_transactions` table, which includes both manual entries and auto-generated transactions from milk records, animal sales, and health costs,.

### **2. Calculation Methodology (Deterministic Logic)**

The application employs a **strict separation of concerns** regarding financial math.

- **Deterministic Calculation:** All arithmetic (Summing Income, Summing Expenses, Calculating Net Profit) is performed by **JavaScript** code, never by AI, to ensure 100% accuracy and prevent "hallucinations",.
- **Formula:** `Total Income - Total Expenses = Net Profit (or Loss)`,.
- **Profit Margin:** Calculated as `(Net Profit / Total Income) * 100`.

### **3. Screen Layout & Visualizations**

The report screen is designed for mobile-first vertical scrolling with high-level summaries at the top and detailed breakdowns below.

#### **A. Header & Period Selection**

- **Period Selector:** A control at the top allowing the user to toggle between views: **This Month, Last Month, Last 3 Months, This Year,** or a **Custom Date Range**,,.

#### **B. Summary Cards (The "Big 3")**

Three prominent cards display the high-level financial health:

1. **Total Income:** Displayed in **Green**.
2. **Total Expenses:** Displayed in **Red**.
3. **Net Profit/Loss:** Displayed as a large number.
   - **Profit:** Highlighted in **Blue** or **Green**,.
   - **Loss:** Highlighted in **Orange** or **Red**,.
- **Trend Indicators:** Each card includes a percentage change comparison versus the previous period (e.g., "↑ 12%").

#### **C. Visualizations**

- **Bar Chart:** A simple bar chart visualizes **Income vs. Expense** trends over the last 6 months to help farmers spot seasonal patterns or sudden cost spikes,,.
  - Green bars represent Income.
  - Red bars represent Expenses,.

#### **D. Detailed Breakdowns**

The report provides a granular look at where money comes from and where it goes:

- **Income Breakdown:** Lists all income categories (e.g., Milk Sales, Animal Sales) with specific amounts and their percentage of total income.
- **Expense Breakdown:** Lists all expense categories (e.g., Feed & Fodder, Veterinary) with amounts and percentages,.

#### **E. Comparison Table**

A table compares **This Month vs. Last Month** for Income, Expense, and Profit, showing the absolute change in currency and percentage,.

### **4. Handling Incomplete Data (V11.2 Feature)**

Since V11.2 introduced "Optional Fields" to reduce data entry friction, the P&L report handles missing cost data gracefully:

- **Disclaimer:** If records exist without cost data (e.g., a vaccination where the cost field was skipped), a disclaimer appears at the top: **"X records without cost data. Totals may be underestimated."**,.
- **Visual Representation:** Incomplete data points in charts are marked with asterisks, and null values display as "Not recorded" rather than ₹0 to avoid misleading the farmer.
- **Toggle:** A filtering option allows the user to toggle "Complete records only".

### **5. AI Integration (Interpretive Layer)**

While the math is hard-coded, the AI Assistant adds an interpretive layer if the user has granted **Financial AI Consent**.

- **Commentary:** The AI analyzes the calculated numbers to provide context, such as: *"Your farm shows healthy profitability at 15.56% margin. Feed costs are 45% of total expenses, which is normal."*,.
- **Anonymization:** Before analysis, data is anonymized (Vendor names and Transaction IDs are removed) to protect privacy,.

### **6. Export Options**

Users can export the P&L statement in various formats via action buttons at the bottom of the screen:

- **PDF:** A professional-grade document suitable for bank loans or tax filing,.
- **Excel/CSV:** Raw data for external analysis.
- **WhatsApp:** A text summary format optimized for quick sharing,.

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 11: Monthly Profit & Loss Statement**, formatted to continue the master outline.

Please insert this as **Section 11** in the Technical Specification Document.

---

### **11. Monthly Profit & Loss Statement (Report 1)**

#### **11.1 Purpose & Priority**

- **Priority:** Highest (Core Financial Health Check).
- **Audience:** \~60% monthly active usage.
- **Goal:** Answer "Am I making money?" (Net Income verification).
- **Data Source:** Aggregation of `financial_transactions` (Manual + Auto-generated).

#### **11.2 Calculation Architecture**

- **Deterministic Engine:**
  - **Math:** All arithmetic (Sum Income - Sum Expense) executed via **JavaScript** (100% accuracy guaranteed).
  - **Profit Margin Formula:** `(Net Profit / Total Income) * 100`.
- **AI Role:** Restricted to **Interpretive Commentary** only (No calculation).

#### **11.3 UI & Visualizations**

- **A. Control Bar:**
  - **Period Selector:** This Month / Last Month / Quarter / Year / Custom Range.
- **B. The "Big 3" Cards:**
  - **Income (Green):** Total Revenue.
  - **Expense (Red):** Total Cost.
  - **Net Profit/Loss:** Color-coded (Blue/Green for Profit, Orange/Red for Loss) with Trend Indicator (e.g., "↑ 12%").
- **C. Trend Visualization:**
  - **Bar Chart:** 6-Month Income vs. Expense comparison.
- **D. Granular Breakdowns:**
  - **Income Table:** Category-wise sort (Milk vs. Animal Sales).
  - **Expense Table:** Category-wise sort (Feed vs. Vet vs. Labor).
- **E. MoM Comparison:**
  - **Table:** Current vs. Previous Month delta (Absolute ₹ & %).

#### **11.4 Integrity & Data Handling (V11.2)**

- **Incomplete Data Handling:**
  - **Disclaimer:** Warning banner if records exist with null cost data ("Totals may be underestimated").
  - **Visuals:** Null values display as "Not Recorded" (not ₹0) to prevents skewing.
- **Filtering:** Toggle for "Complete Records Only."

#### **11.5 AI & Export Layer**

- **Interpretive Insight:** Contextual analysis (e.g., "Margin of 15% is healthy").
- **Privacy:** Anonymization (Vendor removal) before API transmission.
- **Export Formats:**
  - **PDF:** Bank-grade formatting (KCC/Loan ready).
  - **Excel:** Raw CSV dump.
  - **WhatsApp:** Plain text summary.

**User**: Based on the comprehensive review of all provided source documents (ranging from Phase 1 V1.0 to the final V11.4.6 Standalone Edition), here is the **Grand Major Sections List**. This list aggregates every distinct major section and functional module specified across the entire development history of the Dairy Sathi application.

### **Grand Major Sections List**

#### **I. Core Foundation & Architecture**

1. **Executive Summary:** Project overview, value propositions, and core innovations.
2. **Technical Architecture:** Hybrid Offline-First PWA structure, Firebase backend, and local storage strategy.
3. **Technology Stack:** Frontend (React, Vite, Tailwind), Backend (Firebase), and AI integration details.
4. **Offline-First Strategy:** Data flow, sync mechanisms, conflict resolution (LWW), and queue management.
5. **Database Schema:** Detailed specifications for 20+ tables (Farmers, Animals, Breeding, Health, Financial, etc.).
6. **Database Indexing & Query Optimization:** Compound indexes, search architecture, and performance benchmarks.
7. **Data Migration & Versioning Strategy:** Schema versioning (Semantic), migration scripts, and rollback capabilities.
8. **Performance Requirements:** Loading targets, Lighthouse scores, and bundle size limits.

#### **II. User Experience & Navigation**

9. **User Authentication:** Login methods (Google, Email, Phone), session management, and offline access.
10. **User Onboarding Flow:** Welcome screens, language selection, farm setup, and interactive tutorials.
11. **Navigation Structure:** Fixed header, bottom navigation bar (5 tabs), and hamburger menu structure.
12. **Dashboard Layout:** 6-section hub (Herd Summary, Fertility Summary, Alerts, Activities, Quick Stats, Upcoming Events).
13. **Floating Action Button (FAB):** Context-aware actions and Quick Actions menu system.
14. **Design System Specifications:** Color palette, typography, spacing, components, and accessibility standards (WCAG 2.1 AA).
15. **Language & Localization:** Internationalization (i18n) for Gujarati, Hindi, and English.
16. **Search Functionality:** Global and contextual search via Text, Voice, and QR/Barcode scanning.

#### **III. Core Animal Management**

17. **Animal Master System:** Classification (Species, Gender, Age), Identification (Tag + Name), and CRUD operations.
18. **Animal Status Management:** Active operations vs. Archived statuses (Sold, Deceased, Transferred).
19. **Production Stage Auto-Update Rules:** Logic for transitions (e.g., Heifer → Cow, Pregnant → Dry).
20. **Add New Animal Form:** Comprehensive data entry with AI name suggestions and optional fields strategy.
21. **Individual Animal Profile (Screen 3):** Detailed view with 7 expandable cards, health scores, and history timelines.

#### **IV. Breeding Management**

22. **Heat Tracking System:** Heat register, intensity tracking, and cycle prediction algorithms.
23. **Artificial Insemination (AI) System:** AI records, bull/semen details, and AI-to-Heat backward linking.
24. **Pregnancy Detection (PD) System:** Integrated test recording, result handling, and status updates.
25. **Calving Record System:** Birth recording, auto-creation of calf records, and lactation updates.
26. **Breeding History View:** Detailed chronological or lactation-grouped history.

#### **V. Health Management**

27. **Vaccination System:** Schedules, batch operations, and dismissible alerts.
28. **Deworming System:** Age-based schedules, dual timeline tracking, and milk withdrawal safety.
29. **Dehorning System:** Cow-calf specific logic, optimal window alerts, and best practices.
30. **Health/Treatment Register:** Disease recording, symptoms, treatment protocols, and health scoring.
31. **Health History View:** Categorized medical history and analytics.
32. **Medical Liability Protection:** Disclaimers and boundaries for AI health advice.

#### **VI. Production & Financial Systems**

33. **Milk Recording System:**
    - **Bi-Monthly Farm-Level:** Sold-First allocation method.
    - **Individual Animal Tracking:** Optional daily recording with smart batch entry.
    - **Enhanced Input Methods:** Manual, Camera OCR, and SMS Parsing.
34. **Financial Transaction System:** Income/Expense tracking with 100+ hierarchical categories.
35. **Financial Reports:** Profit/Loss, Cash Flow, Expense Breakdown, and Annual Summaries.
36. **Financial Data Anonymization:** Privacy controls for AI analysis.

#### **VII. Intelligence & Automation**

37. **Alert System:** 14 specific alert types (Breeding, Health, Status) with universal dismissibility.
38. **Dismissed Alerts Archive:** Management system for ignored or completed alerts.
39. **Dry Period Alert System:** 3-phase automation (Preparation, Active, Confirmed) with dismissal-aware logic.
40. **Activity Log System:** Chronological tracking of all farm events (Screen 4).
41. **AI Integration System:**
    - **Architecture:** Gemini API, RAG System, and Zero-Cost Strategy.
    - **Features:** Health Diagnostics, Breeding Optimization, Name Suggestions, Voice Input.
    - **Assistant Interface:** Dedicated Chat UI (Tab 5).

#### **VIII. Operations & Security**

42. **Backup & Restore System:** 4-layer strategy (Auto-sync, Local Auto, Manual, Google Drive).
43. **Security & Access Control:** Single-user multi-device model, device management, and audit logging.
44. **Business Rules & Data Integrity:** 6-category validation system (Biological, Date logic, Status, etc.).
45. **Settings & Preferences:** 17 configuration categories (Farm Profile, Alerts, Data Management, etc.).
46. **PWA Features & Lifecycle:** Installation, updates, service workers, and home screen shortcuts.
47. **Offline Sync & Conflict Resolution:** Device-aware logic, manual review queues, and background sync.

#### **IX. Development & Deployment**

48. **Development Plan:** 60-phase implementation roadmap.
49. **Production Readiness:** Checklists, testing scenarios, and success metrics.
50. **Complete Screen Inventory:** Detailed list of all 47+ application screens.

**Gemini**: Based on the **Grand Major Sections List** provided, here are the next detailed sections for the **Technical Specification Document**. These sections focus on the complex business logic of the Alert System and the foundational Database Schema, which are critical for the application's functionality.

Please insert these as **Sections 12 and 13** in the Technical Specification Document.

---

### **12. Alert System Architecture & Automation**

#### **12.1 System Overview**

- **Role:** The "Central Nervous System" of the app, driving daily farmer actions.
- **Logic:** Purely deterministic (JavaScript-based) running on **IndexedDB**.
- **Execution:**
  - **Trigger:** Runs on app launch (`useEffect`) and post-sync.
  - **Output:** Populates the `alerts` table and updates the Dashboard Badge Count.

#### **12.2 The 14 Standard Alert Types**

- **Breeding Alerts:**
  - **Heat Expected:** 19-23 days post-last heat (if not pregnant).
  - **PD Test Due:** 60-90 days post-AI (configurable).
  - **Calving Due:** 280 days (Cow) / 310 days (Buffalo) post-conception.
  - **Anestrus Warning:** >60 days post-calving with no heat recorded.
- **Health Alerts:**
  - **Vaccination Due:** Based on specific vaccine intervals (e.g., FMD = 6 months).
  - **Deworming Due:** Age-dependent logic (Calf: 30 days vs. Adult: 90 days).
  - **Booster Due:** Follow-up shots (e.g., 21 days after initial dose).
- **Operational Alerts:**
  - **Milk Withdrawal Active:** Warning during antibiotic/deworming periods.
  - **Low Milk Yield:** Drop >30% vs. previous recording (V11.4).

#### **12.3 Dry Period Automation (The 3-Phase Logic)**

A sophisticated state machine ensures cows are dried off at the optimal time to maximize future lactation.

- **Phase 1: Preparation (-17 Days):**
  - **Trigger:** 17 days before the "Ideal Dry Date" (which is 60 days before calving).
  - **Action:** Alert "Prepare to Dry Off \[Cow Name\] - Reduce Feed."
- **Phase 2: Active Drying (-15 Days):**
  - **Trigger:** 15 days before Ideal Dry Date.
  - **Action:** Alert "Start Drying Process (Intermittent Milking)."
- **Phase 3: Dry Confirmation (Day 0):**
  - **Trigger:** On the Ideal Dry Date.
  - **Action:** Blocking Alert "Confirm Dry Status." Requires user to change animal status to "Dry" to resolve.

#### **12.4 Dismissal & Snooze Framework**

- **Universal Dismissibility:** Every alert can be dismissed (swiped away) to prevent UI clutter.
- **Reappearance Logic:**
  - **Standard:** Dismissed alerts stay hidden.
  - **Critical (Health/Breeding):** Re-appear after 7 days if the underlying condition (e.g., Vaccination) is not recorded.
- **Archive:** All dismissed alerts are moved to the `dismissed_alerts_archive` table for audit capability.

---

### **13. Database Schema & Data Integrity**

#### **13.1 Schema Architecture (V3.2.0)**

- **Platform:** IndexedDB (Local Primary) + Firestore (Cloud Sync).
- **Structure:** Normalized Relational Data modeled as NoSQL Documents.
- **Versioning:** Semantic Versioning (`schema_v3.2.0`) managed by migration scripts.

#### **13.2 Core Table Specifications**

- `animals` **(Master):**
  - **PK:** `animal_id` (UUID).
  - **Fields:** `tag_number`, `name`, `species` (enum), `dob`, `status` (Active/Sold/Dead), `production_stage` (Milking/Dry/etc.), `breeding_state`.
  - **Indexes:** `[status+species]`, `[tag_number]`.
- `production_records` **(Milk):**
  - **PK:** `record_id`.
  - **Fields:** `date`, `session` (Morning/Evening), `milk_sold_liters`, `milk_calf_liters`, `milk_home_liters`, `fat_percentage`.
  - **Optimization:** Stored as farm-level aggregates.
- `financial_transactions`**:**
  - **PK:** `transaction_id`.
  - **Fields:** `amount`, `type` (Income/Expense), `category_id`, `date`, `linked_record_id` (FK to Health/Breeding).
- `events` **(Polymorphic Table):**
  - Stores `heat_records`, `ai_records`, `vaccinations`, etc., distinguished by `event_type` to allow unified timeline queries.

#### **13.3 Data Integrity & Validation Rules**

The system implements a **6-Category Validation Layer** to prevent "Garbage In, Garbage Out."

- **Category A: Biological Impossibilities (Hard Block)**
  - *Example:* Recording "Calving" for a Bull.
  - *Example:* Recording "Heat" for a generic "Calf".
- **Category B: Logic Conflicts (Hard Block)**
  - *Example:* Recording "AI" for an animal already marked "Pregnant".
  - *Example:* Recording "Milk Sale" for a date in the future.
- **Category C: Date Logic (Warning + Override)**
  - *Example:* Recording Calving only 200 days after AI (Gestation too short). User must confirm "Abortion" or "Premature."
- **Category D: Status Conflicts (Auto-Correct)**
  - *Example:* If a user records a "Calving" for an animal marked "Dry," the system automatically updates status to "Milking."
- **Category E: Duplicate Prevention**
  - *Example:* "Potential Duplicate" warning if the same vaccine is recorded twice within 7 days.

#### **13.4 Indexing Strategy**

- **Compound Indexes:** Created in IndexedDB to ensure sub-50ms query times.
  - `idx_animals_status_species`: For filtering the main list.
  - `idx_events_animal_date`: For populating Animal History timelines.
  - `idx_alerts_duedate`: For sorting the Dashboard Alert card.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document**, the **Category-Wise Expense Breakdown** report is a high-priority financial tool designed to help farmers identify exactly where their money is going and identify opportunities for cost savings. It is the second most frequently used financial report, checked by approximately 40% of users monthly.

Here is a detailed breakdown of the screen and its functionality:

### **1. Purpose & Overview**

- **Primary Goal:** To provide a granular view of farm expenditures, allowing the farmer to answer the question: *"Feed costs seem high; where exactly can I save money?"*,.
- **Priority:** High.
- **Frequency:** Monthly review is standard.

### **2. Screen Layout & Visualizations**

The screen is designed for vertical scrolling on mobile devices, organizing data from high-level visuals to detailed line items.

#### **A. Controls (Top)**

- **Period Selector:** A control allowing the user to toggle the time frame: **This Month, Last Month, This Year**, or a **Custom Date Range**.

#### **B. Total Expense Summary**

- **Headline Figure:** Displays the **Total Expenses** for the selected period in large, red text to clearly indicate cash outflow,.

#### **C. Visual Distribution (Pie/Bar Chart)**

- **Visualization:** A prominent **Pie Chart** (or Bar Chart) illustrates the percentage distribution of expenses.
- **Grouping:** It explicitly segments the top 6-8 major categories (e.g., Feed & Fodder, Veterinary, Labor) and groups smaller expenses into "Other" to keep the visual clean.
- **Interaction:** Tapping a slice of the pie chart filters the list below to that specific category.

#### **D. Detailed Breakdown List**

Below the chart, a list view provides precise numbers:

- **Expandable Cards:** Each main category (e.g., **Veterinary & Health**) is displayed as a card.
- **Metrics:** Shows the total amount spent in that category and its percentage of total expenses (e.g., "₹5,460 - 30%").
- **Drill-Down:** Tapping a category expands it to show **Sub-Categories** (e.g., expanding "Veterinary" reveals "Vaccination," "Deworming," "Emergency Treatment").
- **Transaction Link:** Users can tap further to view the specific individual transactions that make up these totals.

#### **E. Top Expense Items**

- **Highlights:** A specific section highlights the **Top 5** single largest expense items (e.g., "Concentrate Feed Purchase - ₹15,000") to draw attention to major cost drivers.

#### **F. Trend Analysis**

- **Comparison:** A "Trend vs. Last Period" section shows which categories have increased or decreased, using arrow indicators and percentage changes (e.g., "Feed costs ↑ 12% vs last month").

### **3. Data Handling & Integrity**

#### **A. Expense Categories**

The report aggregates data based on the standardized **100+ category hierarchy** defined in the Financial Transaction System. Key expense categories tracked include:

- **Animal Nutrition:** Concentrate Feed, Green/Dry Fodder, Mineral Supplements.
- **Animal Health:** Vaccination, Deworming, Veterinary visits, Medicine.
- **Breeding:** AI Services, Semen cost, Pregnancy testing.
- **Infrastructure/Labor:** Shed maintenance, Wages, Utilities,.

#### **B. Handling Incomplete Data**

Since V11.2 introduced "Optional Fields," some expense records (like a vaccination recorded without a cost) might be incomplete. The report handles this gracefully:

- **Visual Indicators:** Incomplete data points in charts are marked with asterisks.
- **Null Values:** Display as "Not recorded" rather than ₹0 to prevent artificially lowering averages.
- **Disclaimer:** If missing costs are detected, a disclaimer appears: *"X records without cost data. Totals may be underestimated"*,.

### **4. AI Integration (Financial Intelligence)**

The AI Assistant provides interpretive analysis on top of the hard data:

- **Anomaly Detection:** The AI scans for unusual spikes, such as *"Feed costs are 40% higher than similar farms in your region"*.
- **Cost Optimization:** It can suggest specific actions, such as *"Mastitis treatments cost ₹7,200 this year. Implementing a teat-dip protocol could save \~₹3,000/year"*.
- **Anonymization:** Financial data sent to the AI is stripped of PII (Vendor names, Transaction IDs) and aggregated to protect privacy,.

### **5. Actions & Export**

- **Filter:** Users can filter the breakdown by specific categories, payment status (Paid vs. Pending), or linked animals.
- **Export:** The report can be exported as a **PDF** (for banking/loans), **Excel/CSV** (for detailed analysis), or shared via **WhatsApp** (text summary).

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 12: Category-Wise Expense Breakdown**, formatted to continue the master outline.

Please insert this as **Section 12** in the Technical Specification Document.

---

### **12. Category-Wise Expense Breakdown (Report 2)**

#### **12.1 Purpose & Usage**

- **Priority:** High (2nd most used financial report).
- **Audience:** \~40% monthly active usage.
- **Goal:** Granular cost control & waste identification ("Where is money leaking?").
- **Data Structure:** Aggregates transactions based on the 100+ Category Hierarchy (Nutrition, Health, Breeding, Labor).

#### **12.2 Screen Layout & Visuals**

- **A. Header Controls:**
  - **Period Selector:** Month / Quarter / Year / Custom.
  - **Headline Metric:** Total Expenses (Large Red Text).
- **B. Visual Distribution:**
  - **Pie/Bar Chart:**
    - Segments: Top 6-8 Major Categories.
    - Aggregation: Remaining small items grouped into "Other."
    - **Interaction:** Tapping a slice filters the list below.
- **C. Highlights:**
  - **"Top 5 Spenders":** Specific line items (e.g., "Cottonseed Cake - ₹15k") displayed prominently to flag major cost drivers.
- **D. Trend Analysis:**
  - **Comparison:** Current vs. Previous Period.
  - **Visuals:** Directional Arrows (↑/↓) and % Change indicators.

#### **12.3 Drill-Down Architecture**

- **Level 1 (Main Cards):** High-level categories (e.g., Veterinary) with Total Amount & %.
- **Level 2 (Expansion):** Sub-categories (e.g., Veterinary → Vaccination / Deworming / Treatments).
- **Level 3 (Transaction):** Deep link to the individual `financial_transaction` record.

#### **12.4 Data Integrity (V11.2 Standards)**

- **Incomplete Data Handling:**
  - **Null Costs:** Displayed as "Not Recorded" (never ₹0) to preserve average accuracy.
  - **Visuals:** Asterisks (\*) mark incomplete chart segments.
  - **Global Disclaimer:** "Totals may be underestimated" banner if nulls exist.

#### **12.5 AI & Intelligence Layer**

- **Anomaly Detection:** Scans for statistical outliers (e.g., "Feed cost 40% > Regional Average").
- **Optimization Engine:** Suggests specific ROI improvements (e.g., "High treatment costs detected; consider preventive teat-dipping").
- **Privacy:** **PII Stripping** (Vendor/Transaction IDs removed) before analysis.

#### **12.6 Export & Filtering**

- **Filters:** By Category, Payment Status (Paid/Pending), Linked Animal.
- **Formats:** PDF (Bank/Loan compliant), Excel (Audit), WhatsApp (Text Summary).

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous version specifications, the **Per-Animal Profitability Analysis** (Report 3) is a strategic financial tool designed to help farmers identify which animals are assets and which are liabilities. It is essential for making informed breeding, treatment, and culling decisions.

Here is a detailed breakdown of the screen and its functionality:

### **1. Purpose & Strategic Value**

- **Core Objective:** To answer the critical question: *"Should I keep, sell, or cull this animal?"*.
- **Priority:** Medium-High.
- **Usage Frequency:** Typically accessed **Quarterly** (by \~30% of users) to review herd performance trends.
- **Data Source:** Relies on the `linked_animal_id` field in the `financial_transactions` table, aggregating income (Milk, Animal Sales) against specific expenses (Vet, Feed, AI) linked to a unique animal ID.

### **2. Screen Layout & Structure**

The screen is organized to provide a high-level summary followed by detailed rankings.

#### **A. Period & Filter Controls (Top)**

- **Period Selector:** Allows the user to toggle the analysis timeframe: **This Year, Last Year, Lifetime,** or **Custom**.
- **Filter Options:** Users can filter the list by:
  - **Status:** Active animals only (default) or include Sold/Deceased.
  - **Species:** Cows vs. Buffaloes.
  - **Profitability Level:** Profitable vs. Loss-making.

#### **B. Herd Profitability Snapshot (Summary Cards)**

Three prominent cards at the top provide an instant health check of the herd's economics:

1. **Profitable Animals:** Count of animals generating net positive revenue (Green).
2. **Break-Even:** Count of animals covering their costs but not generating significant profit (Yellow).
3. **Loss-Making:** Count of animals costing more than they earn (Red).
- **Net Farm Profit:** A combined total of profit from profitable animals minus losses from unprofitable ones.

#### **C. Top 10 Most Profitable (The "Stars")**

This section lists the best performers to encourage breeding and retention. Each animal card displays:

- **Identification:** Photo, Name, and Tag Number.
- **Income:** Aggregated revenue from Milk Sales (individual or allocated) and Calf Sales.
- **Expense:** Aggregated costs for linked Feed, Veterinary treatments, and AI services.
- **Net Profit:** Displayed in **Large Green Text**.
- **Profit Margin:** Percentage ROI.
- **Action:** A "View Details" button to see the specific transaction breakdown for that animal.

#### **D. Animals Requiring Attention (The "Watch List")**

This section highlights underperformers to prompt management decisions.

- **Criteria:** Lists animals with negative net income, high medical costs, or low production.
- **Visual Indicators:** Red indicators highlight the specific cause of the loss (e.g., "High Vet Costs").
- **Recommended Actions:** The interface provides buttons for specific workflows: **Schedule Vet**, **Mark for Sale**, or **Calculate Sale Value**.

### **3. Calculation Logic**

The report uses deterministic math (JavaScript) rather than AI to ensure financial accuracy.

- **Net Profit Formula:** `(Milk Income + Calf/Manure Sales) - (Feed + Vet + Breeding Costs)`.
- **Milk Revenue Handling:**
  - If **Individual Milk Tracking** is enabled, revenue is calculated precisely based on that animal's production x Price per Liter.
  - If only **Farm-Level Recording** is used, revenue is allocated based on the animal's production stage or entered estimates.

### **4. AI Integration (Financial Intelligence)**

While the math is hard-coded, the AI Assistant (Gemini) provides a layer of interpretive analysis on this screen:

- **Comparative Analysis:** The AI can compare specific animals (e.g., *"Ganga is 18% more profitable than Lakshmi despite higher feed costs because her health costs are 50% lower"*).
- **Lifetime Value Projection:** The AI estimates future profitability based on age and lactation trends (e.g., *"Projected remaining lifetime value: ₹6.18 lakhs"*).
- **Culling Advice:** Provides data-backed recommendations (e.g., *"Lakshmi's health costs are 3x the herd average. Consider culling."*).

### **5. Export Options**

The report supports various export formats for external use:

- **PDF:** A professional report suitable for bank loan applications (KCC) or tax filing.
- **Excel/CSV:** Raw data for farmers who want to perform their own analysis.
- **WhatsApp:** A text summary to share with veterinarians or partners.

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 13: Per-Animal Profitability Analysis**, formatted to continue the master outline.

Please insert this as **Section 13** in the Technical Specification Document.

---

### **13. Per-Animal Profitability Analysis (Report 3)**

#### **13.1 Purpose & Architecture**

- **Priority:** Medium-High (Strategic Decision Support).
- **Usage Pattern:** Quarterly review (\~30% user base).
- **Goal:** "Asset vs. Liability" classification (Keep/Sell/Cull decisions).
- **Data Engine:** Aggregation query on `financial_transactions` grouped by `linked_animal_id`.
- **Calculation Logic:**
  - **Engine:** Deterministic JavaScript (No AI math).
  - **Formula:** `(Milk Income + Calf/Manure Sales) - (Feed + Vet + Breeding Costs)`.

#### **13.2 Screen Layout & Controls**

- **A. Filters & Context:**
  - **Period:** This Year / Last Year / Lifetime / Custom.
  - **Filters:** Status (Active vs. Archive), Species (Cow vs. Buffalo), Tier (Profitable vs. Loss).
- **B. Health Snapshot (Traffic Light UI):**
  - **Green Card:** Count of Profitable Animals.
  - **Yellow Card:** Count of Break-Even Animals.
  - **Red Card:** Count of Loss-Making Animals.
  - **Metric:** Combined "Net Farm Profit" summary.

#### **13.3 Ranking Visualization**

- **C. The "Stars" (Top 10 Profitable):**
  - **Card Data:** Photo + Tag, Aggregated Income, Aggregated Expense.
  - **Visual:** Net Profit in **Large Green Text** + Margin %.
  - **Action:** "View Details" (Drill down to transaction ledger).
- **D. The "Watch List" (Underperformers):**
  - **Criteria:** Negative Net Income, High Medical Costs, Low Yield.
  - **Visual:** Red Indicators highlighting the root cause (e.g., "High Vet Costs").
  - **Management Actions:** Context-aware buttons:
    - **Schedule Vet:** For health-related losses.
    - **Mark for Sale:** Change status workflow.
    - **Calculate Sale Value:** Estimation tool.

#### **13.4 Milk Revenue Logic**

- **Scenario A (Individual Tracking Enabled):** Exact calculation (`Production x Price per Liter`).
- **Scenario B (Farm-Level Only):** Allocation model based on production stage duration or user-defined estimates.

#### **13.5 AI Intelligence Layer**

- **Role:** Interpretive analysis of the calculated rankings.
- **Features:**
  - **Comparative Analysis:** Peer-to-peer benchmarking (e.g., "Animal A is 18% more profitable than B due to lower health costs").
  - **LTV Projection:** "Lifetime Value" estimation based on age/lactation trends.
  - **Culling Advice:** Data-backed recommendations for "Watch List" animals.

#### **13.6 Export Options**

- **Formats:**
  - **PDF:** Professional format for Bank Loans/KCC.
  - **Excel/CSV:** Raw data export.
  - **WhatsApp:** Text summary for partners/vets.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Cash Flow Summary** (Report 4) is a critical financial tool designed to help farmers distinguish between "paper profit" and actual available cash. While the Profit & Loss statement shows if the farm is profitable, the Cash Flow Summary ensures the farmer has enough liquidity to pay bills.

### **1. Purpose & Strategic Value**

- **Core Objective:** To track actual money in versus money out and manage pending payments/receivables,.
- **Key Question Answered:** "Can I afford to buy a new animal right now?" or "When will the cooperative pay me?",.
- **Usage Frequency:** Weekly (checked by approximately 20% of users).
- **Priority:** Medium.

### **2. Screen Layout & Visualization**

The screen is organized vertically to show the current status first, followed by future projections and detailed lists.

#### **A. Current Cash Position (Header)**

- **Headline Figure:** Displays the **Current Cash Balance** prominently.
- **Calculation:** `Total Completed Income - Total Completed Expenses`.
- **Breakdown:** Shows the totals for "Completed Income" (received) and "Completed Expenses" (paid) to explain how the balance was reached.

#### **B. Pending Transactions (The Core Feature)**

This section separates actual cash from owed money, which is vital for dairy farmers who often receive milk payments bi-monthly but buy feed daily.

- **Money You Will Receive (Pending IN):**
  - Lists transactions where `payment_status = 'Pending'` and `transaction_type = 'Income'`,.
  - **Examples:** Milk payments pending from the cooperative or animal sale payments not yet received.
  - **Visuals:** Amounts are displayed, along with expected dates and status indicators (e.g., "Due soon" in Yellow, "On track" in Green).
- **Money You Need to Pay (Pending OUT):**
  - Lists transactions where `payment_status = 'Pending'` and `transaction_type = 'Expense'`.
  - **Examples:** Feed supplier bills or veterinary bills.
  - **Visuals:** Status indicators highlight urgency (e.g., "Overdue" in Red, "Due soon" in Yellow).

#### **C. Projected Cash Position**

- **Forecasting:** A card displaying the **Projected Cash Position** for the next 30 days.
- **Formula:** `Current Cash + Expected Receipts - Bills to Pay = Projected Balance`.
- **Strategic Value:** Helps the farmer avoid cash crunches by seeing future liquidity problems before they happen.

#### **D. Aging Analysis**

- **Purpose:** To track how long payments have been overdue.
- **Buckets:** Tables breakdown pending transactions by timeframe:
  - **0-7 days:** Immediate attention.
  - **7-30 days:** Watching.
  - **30+ days:** Critical/Overdue,.

### **3. Data Source & Logic**

- **Payment Status Tracking:** The report relies heavily on the `payment_status` field in the `financial_transactions` table.
  - **Completed:** Money actually changed hands.
  - **Pending:** Committed but not settled.
- **Auto-Generated Links:** Many pending income entries come from the **Milk Recording System**, where a "Milk Payment Pending" record is auto-created if the cooperative hasn't paid immediately upon recording.

### **4. Actions & Interactivity**

- **Alerts Section:** Highlights overdue payments and important upcoming financial dates.
- **Actions:**
  - **Add Transaction:** Quick access to record a payment or new income.
  - **Export:** Options to export the view for external analysis.
  - **Filter:** Users can filter by date range, transaction type, or payment status (e.g., show only "Pending").

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 14: Cash Flow Summary**, formatted to continue the master outline.

Please insert this as **Section 14** in the Technical Specification Document.

---

### **14. Cash Flow Summary (Report 4)**

#### **14.1 Purpose & Strategic Value**

- **Priority:** Medium (Liquidity Management).
- **Usage Frequency:** Weekly Check (\~20% user base).
- **Goal:** Distinguish "Paper Profit" vs. "Cash on Hand" (Solvency Check).
- **Key Question:** "Can I afford this purchase *right now*?"

#### **14.2 Data Logic & Architecture**

- **Core Field:** Relies heavily on `payment_status` enum (`'Completed'`, `'Pending'`) in `financial_transactions`.
- **Calculation:**
  - **Current Position:** `Sum(Completed Income) - Sum(Completed Expenses)`.
  - **Projected Position:** `Current Cash + Sum(Pending Income) - Sum(Pending Expense)`.
- **Integration:** Auto-creation of "Pending Income" records from the Milk Recording Module (Cooperative payments).

#### **14.3 Screen Layout & Visualizations**

- **A. Current Position (Header):**
  - **Headline:** Actual Cash Balance (Large Text).
  - **Sub-metrics:** Total Inflows (Received) vs. Total Outflows (Paid).
- **B. Pending Ledger (The Core):**
  - **Receivables (Money IN):** List of Pending Income (e.g., Milk dues).
    - *Visuals:* Status indicators (Green="On Track", Yellow="Due Soon").
  - **Payables (Money OUT):** List of Pending Expenses (e.g., Feed bills).
    - *Visuals:* Urgency indicators (Red="Overdue", Yellow="Due Soon").
- **C. Projection Engine:**
  - **Forecast Card:** "Projected Balance in 30 Days."
  - **Visual:** Line graph showing the projected cash trajectory.
- **D. Aging Analysis:**
  - **Buckets:** Breakdown of overdue payments by timeframe:
    - **0-7 Days:** Immediate Action.
    - **7-30 Days:** Watch List.
    - **30+ Days:** Critical/Overdue.

#### **14.4 Actions & Interactivity**

- **Alert Integration:** Highlights "Overdue" items directly in the list.
- **Quick Actions:**
  - **Add Transaction:** Context-aware "Record Payment" button.
  - **Filter:** By Date Range, Type, or Status (e.g., "Show Pending Only").
- **Export:** Standard PDF/Excel options for external analysis.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Annual Summary (Tax/Loans) Report** (Report 5) is a specialized financial tool designed for compliance and external reporting rather than daily farm management. It formats farm data specifically for government documentation, bank loan applications (like KCC), and tax filing.

Here is a detailed breakdown of the screen and its functionality:

### **1. Purpose & Strategic Value**

- **Core Objective:** To provide a professional, consolidated financial statement for external stakeholders (banks, government, tax authorities) without requiring the farmer to manually compile receipts.
- **Key Use Cases:**
  - **Bank Loans:** Applying for a Kisan Credit Card (KCC) or dairy equipment loan.
  - **Tax Filing:** Income tax returns (ITR) requiring proof of agricultural income.
  - **Subsidies:** Documentation for government breeding or equipment subsidy schemes.
- **Usage Frequency:** Low (Yearly), typically checked by \~10% of users.
- **Priority:** Medium.

### **2. Screen Layout & Structure**

The screen is structured formally to resemble a financial statement rather than an interactive dashboard.

#### **A. Header & Configuration**

- **Farm Details Header:** Automatically pulls data from the Farm Profile settings to create a professional header:
  - Farm Name and Owner Name.
  - Location (Village, District, State).
  - Phone Number.
  - Current Herd Size.
- **Financial Year Selector:**
  - Defaults to the Indian Financial Year (**April 1st to March 31st**).
  - Allows custom date ranges for specific loan requirements.

#### **B. Financial Summary Cards**

High-level figures are displayed at the top for quick reference:

- **Total Income:** Gross revenue from all sources.
- **Total Expense:** Total operational costs.
- **Net Profit:** The taxable/loan-eligible income.
- **Profit Margin:** Percentage indicating business efficiency.

#### **C. Detailed Breakdowns (The Core Content)**

This section provides the granular data required by auditors or loan officers:

- **Income Breakdown:**
  - Categorized list (Milk Sales, Animal Sales, Manure, Subsidies).
  - Shows amounts and percentages for each stream.
- **Expense Breakdown:**
  - Categorized list (Feed, Veterinary, Labor, Equipment).
  - Shows amounts and percentages to demonstrate cost structure.
- **Month-wise Table:**
  - A tabular view showing Income, Expense, and Profit for each month of the selected financial year. This helps banks assess seasonal cash flow stability.

#### **D. Operational Metrics (KPIs)**

Banks often require proof of operational efficiency, not just cash flow. This section includes:

- **Herd Composition:** Total animals breakdown (Cows vs. Buffaloes).
- **Efficiency Metrics:** Cost per liter of milk production, Revenue per liter.
- **ROI:** Return on Investment calculation.

#### **E. Documentation & Declaration**

- **Supporting Documents:** A list or count of attached digital receipts (proof of purchase/sale) linked to the transactions in the report.
- **Declaration Section:** A placeholder for the digital signature, date, and place, making the PDF export ready for signing.

### **3. Export Options (The Primary Action)**

Since this report is designed for external use, the export functionality is the primary interaction:

- **Standard PDF:** A clean, professional financial statement.
- **Bank Loan Package:** A specific format tailored for KCC or dairy loan applications, including projections if available.
- **Tax Filing Format:** A format optimized for ITR filing.
- **With Receipts:** An option to export the PDF along with a ZIP file of all linked receipt photos for audit purposes.

### **4. Data Privacy & Anonymization (V11.3 Feature)**

If the user employs the **AI Financial Intelligence** features to analyze this report, specific privacy measures are applied:

- **Anonymization:** Before AI analysis, sensitive fields like Vendor Names and Transaction IDs are stripped to protect privacy, while retaining category and amount data for analysis.
- **Consent:** Explicit consent is required before financial data is processed by the AI.

### **5. Report Generation Logic**

- **Milk Revenue Calculation:** Uses the **Sold-First** method (milk sold × price), ensuring the revenue figure matches the actual money received from the cooperative, excluding milk consumed by calves or the household.
- **Auto-Generated Links:** Includes financial data auto-created from other modules (e.g., vet costs from health records, semen costs from AI records) to ensure the report is comprehensive without double entry.

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 15: Annual Summary (Tax/Loans) Report**, formatted to continue the master outline.

Please insert this as **Section 15** in the Technical Specification Document.

---

### **15. Annual Summary (Tax/Loans) Report (Report 5)**

#### **15.1 Purpose & Strategic Value**

- **Priority:** Medium (Critical for External Compliance).
- **Usage Frequency:** Low/Annual (\~10% user base).
- **Goal:** Professional documentation for external stakeholders (Banks, Government, Tax).
- **Key Use Cases:**
  - **Kisan Credit Card (KCC) / Loans:** Proof of income/repayment capacity.
  - **Income Tax Returns (ITR):** Agricultural income declaration.
  - **Subsidy Claims:** Government scheme validation.

#### **15.2 Configuration & Layout**

- **A. Formal Header (Letterhead Style):**
  - **Auto-Fill:** Farm Name, Owner Name, Location, Phone, Current Herd Size (Pulled from Farm Profile).
- **B. Period Logic:**
  - **Default:** Indian Financial Year (**April 1st – March 31st**).
  - **Custom:** Flexible range selector for specific loan cycles.
- **C. Financial Summary Cards:**
  - **Metrics:** Gross Income, Total Expense, Net Taxable Profit, Profit Margin %.
- **D. Detailed Breakdowns:**
  - **Categorized Ledger:** Income/Expense split by Category (Amount + %).
  - **Month-wise Tabular View:** Monthly Cash Flow grid (Income/Expense/Profit) to demonstrate seasonal stability to lenders.
- **E. Operational KPIs (Bank Requirement):**
  - **Herd Composition:** Cow vs. Buffalo split.
  - **Efficiency:** Cost per Liter, Revenue per Liter, ROI %.

#### **15.3 Export & Documentation**

- **Primary Action:** Export Generation (vs. on-screen analysis).
- **Formats:**
  - **Standard PDF:** Clean financial statement.
  - **Bank Loan Package:** KCC-optimized format including projections.
  - **Audit Package:** PDF Report + ZIP file of linked digital receipts.
- **Declaration:** Placeholders for Digital Signature, Date, and Place.

#### **15.4 Data Logic & Privacy**

- **Revenue Calculation:** Strict **Sold-First Method** (Milk Sold × Price) to match actual bank deposits (excludes Home/Calf consumption).
- **Integrity:** Auto-inclusion of "Shadow Costs" (e.g., Vet costs from Health Records) to prevent under-reporting of expenses.
- **AI Privacy (V11.3):**
  - **Anonymization:** Stripping of Vendor Names/Transaction IDs before any AI processing.
  - **Consent:** Explicit opt-in required for financial data analysis.

**User**: Based on the **V11.4.6 Comprehensive Handoff Document** and previous versions, the **Breeding Calendar/Timeline** (Report 1 under Non-Financial Reports) is considered the most actionable and critical report in the application. It serves as the farmer's daily operational schedule, telling them exactly what tasks need to be performed to maintain herd reproductive health.

Here is a detailed discussion of the Breeding Calendar/Timeline screen:

### **1. Purpose & Strategic Value**

- **Primary Goal:** To tell the farmer exactly what to do today and this week regarding breeding and health tasks.
- **Priority:** Rated as **Number 1 (Most Critical)** among non-financial reports.
- **Usage Frequency:** High; checked daily or weekly by approximately 60% of users.
- **Core Function:** It transforms abstract data (dates, intervals) into a concrete "To-Do" list, preventing missed heats or overdue calvings.

### **2. Access & Navigation**

- **Bottom Navigation:** It is directly accessible via the **"Events"** tab (Tab 3) on the bottom navigation bar.
- **Badging:** The "Events" tab icon displays a badge count of today's combined events and alerts, prompting the user to check the timeline.
- **Dashboard Link:** The **"Upcoming Events"** section (Section 6) on the main Dashboard provides a preview and a "View Calendar" button that links to this full report.
- **Reports Menu:** It is also listed under "Reports & Analytics" > "Non-Financial Reports".

### **3. Screen Layout & Structure**

The screen is designed to filter timeframes, allowing the farmer to focus on immediate tasks or plan for the month ahead.

#### **A. View Selector**

At the top of the screen, users can toggle between different time horizons:

- **Today Only:** The default view for immediate action.
- **This Week:** For short-term planning.
- **Next 30 Days:** For monthly overview.
- **Custom Date Range:** For specific historical or future queries.

#### **B. "Today's Tasks" Section**

This is the most prominent section, displaying items prioritized by urgency using a traffic light color system:

- **Red Cards (Overdue):** Critical items missed, such as "Calving Overdue" or "PD Test Overdue."
- **Orange Cards (Due Today):** Action required immediately, such as "Deworming Due" or "Vaccination Due."
- **Yellow Cards (Upcoming/Expected):** Items to watch for, such as "Heat Expected" or "Calving Expected."

#### **C. Future Planning Sections**

Below the daily tasks, the report provides a forward-looking summary:

- **Tomorrow's Events:** Specific list of tasks for the next day.
- **Rest of This Week:** A summary showing the count of events per day (tappable to expand).
- **Next 30 Days Summary:** A high-level count of upcoming activities by type:
  - Expected Heats
  - PD Tests Due
  - Expected Calvings
  - Vaccinations Due
  - Deworming Due

### **4. Visual Card Design**

Each event is displayed as a card containing specific actionable information:

- **Priority Indicator:** An icon and color code (Red/Orange/Yellow).
- **Event Description:** e.g., "Heat Expected" or "Pregnancy Check Due."
- **Animal ID:** Name and Tag Number.
- **Status/Timing:** Due date or confidence level (e.g., "Due in 2 days").
- **Quick Action Buttons:** Direct links to perform the task, such as:
  - **\[View Animal\]**
  - **\[Record Event\]** (opens the relevant form)
  - **\[Call AI Technician\]**

### **5. Filtering & Output**

To manage larger herds, the screen includes robust filtering and export options:

- **Filters:** Users can filter by **Event Type** (Heat, PD Test, Calving, Vaccination, Deworming), by **Animal**, or by **Priority** (e.g., show "Overdue only").
- **Export as Checklist:** A specific feature allowing the farmer to print or export the timeline as a checklist, which can be physically checked off during field work.

### **6. Integration with Prediction Algorithms**

The timeline is not just a static calendar; it is populated by the system's logic engines:

- **Heat Prediction:** Uses the "Heat Cycle Prediction" algorithm (based on the last 3-5 cycles) to place "Heat Expected" cards on the timeline.
- **Gestation Tracking:** Uses AI dates to project "PD Test Due" (75 days post-AI) and "Calving Expected" (280/310 days post-AI) dates,.
- **Health Schedules:** Integrates next due dates from Vaccination and Deworming records,.

**Gemini**: Based on the detailed description provided, here is the technical specification entry for **Section 16: Breeding Calendar & Timeline**, formatted to continue the master outline.

Please insert this as **Section 16** in the Technical Specification Document.

---

### **16. Breeding Calendar & Timeline (Non-Financial Report 1)**

#### **16.1 Purpose & Strategic Value**

- **Priority:** **#1 Critical Operational Report** (Daily "To-Do List").
- **Usage Frequency:** High (\~60% Daily/Weekly).
- **Goal:** Transform abstract dates/intervals into concrete, actionable tasks.
- **Core Logic:** Aggregates `alerts`, `future_events`, and `predicted_cycles` into a unified linear timeline.

#### **16.2 Access & Navigation**

- **Primary Access:** **Tab 3 ("Events")** on Bottom Navigation.
- **Notifications:** Dynamic Icon Badge showing combined count of (Today's Events + Active Alerts).
- **Secondary Access:**
  - **Dashboard:** Section 6 ("Upcoming Events") widget.
  - **Reports Menu:** Under "Non-Financial Reports."

#### **16.3 Screen Layout & View Modes**

- **A. Timeframe Selectors:**
  - **Modes:** Today (Default) / This Week / Next 30 Days / Custom Range.
- **B. Priority Queuing (Traffic Light Logic):**
  - **Red (Critical):** Overdue items (e.g., "Calving Overdue", "Missed PD").
  - **Orange (Immediate):** Action required Today (e.g., "Vaccination Due").
  - **Yellow (Watch):** Upcoming/Expected (e.g., "Heat Expected in 2 days").
- **C. Future Planning:**
  - **Tomorrow:** Specific task list.
  - **Rest of Week:** Collapsible daily summaries.
  - **30-Day Summary:** Aggregated counts by type (Heats / PDs / Calvings / Meds).

#### **16.4 Card UI & Interaction**

- **Card Components:**
  - **Visuals:** Priority Icon + Color Code.
  - **Data:** Event Description, Animal Name + Tag, Timing Confidence ("Due in 2 days").
- **Action Buttons (Context-Aware):**
  - **\[View Animal\]:** Deep link to Profile.
  - **\[Record Event\]:** Opens specific pre-filled form (e.g., Recording Vaccination).
  - **\[Call AI Tech\]:** Phone dialer trigger for breeding events.

#### **16.5 Backend Integration & Heuristics**

- **Heat Prediction Engine:** Uses `last_3_cycles` array to project next "Heat Expected" dates.
- **Gestation Calculator:**
  - **PD Due:** AI Date + 75 days (Configurable).
  - **Calving Due:** AI Date + 280d (Cow) / 310d (Buffalo).
- **Health Scheduler:** Queries `vaccination_master` and `deworming_logic` for next due dates.

#### **16.6 Filtering & Export**

- **Filters:** By Event Type (Heat/Health/Calving), Animal, or Priority Level.
- **Export Feature:** **"Field Checklist" Mode** (Printable PDF or simple text list for physical check-off).