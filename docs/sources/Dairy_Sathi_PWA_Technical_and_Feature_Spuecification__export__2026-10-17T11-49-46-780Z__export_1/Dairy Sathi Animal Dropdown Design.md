**Timestamp**: 2026-10-09 05:51:23

**User**: I want to brainstorm about animal selection searchable drop-down for every fourms, which required animal selection.

**Gemini**:

## 1. Unified Component Architecture & Visual Anatomy

To maintain consistency across Dairy Sathi, the **Animal Selection Dropdown** should function as a reusable composite input (`<AnimalSelect/>`) with two visual states: collapsed (field trigger) and expanded (search viewport)\[cite: 1, 3\].

### Collapsed Trigger State

- **Touch Target & Sizing:** Minimum height of 48px to adhere to field-first touch guidelines for gloved or busy farm hands\[cite: 8, 22\].
- **Visual Identifiers:**
  - Left: Small circular avatar (24px) showing the uploaded photo or a species placeholder emoji (Cow 🐮, Buffalo 🐃, Bull 🐂, Heifer 🐄)\[cite: 1\].
  - Center: Primary label formatted as **Name (Ear Tag)** (e.g., `Ganga (GJ-101)`) without text truncation, accompanied by a status chip\[cite: 1, 32\].
  - Right: A chevron dropdown indicator or a direct "Clear" (`✕`) icon when an animal is currently selected\[cite: 1, 8\].
- **Empty / Unselected State:** Displays an animal icon, placeholder text (e.g., *"Select an animal..."*), and a right chevron\[cite: 1, 8\].

### Expanded Viewport (Mobile Bottom Sheet vs. Desktop Flyout)

- **Mobile-First Paradigm:** On mobile devices, tapping the trigger should open a slide-up **Bottom Sheet** (occupying \~75% viewport height) rather than a cramped inline dropdown menu\[cite: 3\]. On desktop, it falls back to an anchored popover\[cite: 3\].
- **Internal Search Bar:**
  - Fixed at the top of the sheet with auto-focus\[cite: 33\].
  - Prefix search icon (`🔍`), a clear text button (`✕`), and an inline **QR/Barcode scanner button** (`📷`) to instantly target an animal by scanning an ear tag in the barn\[cite: 1, 13, 17\].
- **List Row Layout (48px–56px height per row):**
  - **Avatar:** 32px circular thumbnail\[cite: 1, 8\].
  - **Primary Line:** **Animal Name** (Bold) + `(Tag Number)` in muted gray\[cite: 1, 22\].
  - **Secondary Context Line:** Dynamic metadata that changes according to the calling form (e.g., Species, Stage, Days Open, or Yield)\[cite: 3, 21\].
  - **Selection Feedback:** Radio-style check indicator or blue highlight on the active item\[cite: 1, 32\].
- **List Footer / Utility Action:**
  - A persistent *"Quick Add New Animal (+)"* action row at the bottom if the animal has not yet been registered in the system\[cite: 3\].

---

## 2. Form-Specific Context & Preset Engine

Rather than showing every animal in every form, `<AnimalSelect/>` must accept a `formType` or `filterPreset` prop that automatically applies biological constraints, query filtering, and form-relevant metadata badges\[cite: 3, 4\].

| Form Module | Allowed Population (Filters) | Excluded Population | Secondary Context Line / Badge |
| --- | --- | --- | --- |
| **Heat Register**\[cite: 21\] | Active females $\ge$ 13 months (Cows, Buffaloes, Heifers)\[cite: 21\] | Males, calves (<13m), confirmed pregnant females\[cite: 4, 21\] | **Days Open Badge:** Green (60–90d), Yellow (91–120d), Red (121d+)\[cite: 21\] |
| **Artificial Insemination (AI)**\[cite: 4, 34\] | Active breeding females in heat or open\[cite: 4, 34\] | Males, calves, confirmed pregnant females\[cite: 4\] | **Heat Context:** *"Heat: Yesterday Morning"* or *"Days Open: 75d"*\[cite: 4, 21\] |
| **Pregnancy Diagnosis (PD)**\[cite: 4, 9\] | Females with insemination logged (past 60–100 days)\[cite: 9\] | Males, calves, open animals without recorded AI\[cite: 4, 9\] | **Insemination Link:** *"AI: 65 days ago (Bull: Murrah-02)"*\[cite: 9\] |
| **Calving Register**\[cite: 4, 9\] | Confirmed pregnant females only\[cite: 4, 9\] | Non-pregnant females, males, calves\[cite: 4\] | **Gestation Due:** Expected date, e.g., *"Due in 3 days"* or *"Overdue 2 days"*\[cite: 9\] |
| **Individual Milk Recording**\[cite: 4, 9\] | Active adult females currently in "Milking" stage\[cite: 4, 9\] | Dry cows, barren heifers, calves, males\[cite: 4\] | **Yield Metric:** *"Last: 9.5L • Avg: 10.0L/day • DIM: 110d"*\[cite: 9\] |
| **Vaccination / Deworming**\[cite: 9, 11\] | All herd animals matching vaccine profile (species/age)\[cite: 9, 11\] | Animals too young or contraindicated\[cite: 17\] | **Compliance Status:** *"Overdue: FMD (8 mos ago)"* or *"Due Today"*\[cite: 11, 17\] |
| **Dehorning**\[cite: 5, 19\] | Cow calves only, aged 6–12 weeks\[cite: 5, 16\] | Buffaloes, adult cows, adult bulls, calves > 12 weeks\[cite: 5, 16\] | **Age Context:** *"Age: 8 weeks (Cow Calf)"*\[cite: 16\] |
| **Health / Disease Register**\[cite: 5, 19\] | All active animals in the herd\[cite: 19\] | Deceased / Archived animals (unless auditing)\[cite: 4\] | **Health History:** Age, Species, and last health issue (if any)\[cite: 19\] |
| **Mother (Dam) Link** (Add Animal)\[cite: 7, 12\] | Active adult females (Cow/Buffalo)\[cite: 7, 12\] | Male animals, calves\[cite: 7, 12\] | **Lineage Context:** Species, breed, and total calvings\[cite: 11, 12\] |
| **Financial / Expense Tagging**\[cite: 11, 35\] | Full herd (Active + Archived animals)\[cite: 1, 35\] | None (expenses can be tied to sold/deceased stock)\[cite: 35\] | **Status Badge:** Active (Green) or Archived/Sold (Gray)\[cite: 1, 35\] |

---

## 3. Search Mechanics & Rural Usability

### Search Pipeline & Multilingual Matching

- **Sub-50ms Offline Search:** Built on top of client-side `MiniSearch` querying the local IndexedDB cache\[cite: 3, 5\].
- **Phonetic & Cross-Script Transliteration:** Farmers should be able to search using English, Hindi, or Gujarati characters\[cite: 11, 15\]. Typing `"Ganga"`, `"ગંગા"`, or `"गंगा"` must return the exact same entity\[cite: 3, 11\].
- **Multi-Field Indexing:** Queries should match against:
  1. Ear Tag Number (prefix & partial match, e.g., typing `"101"` matches `GJ-101`)\[cite: 8, 17\].
  2. Animal Name\[cite: 8, 17\].
  3. Breed (e.g., typing `"Gir"` suggests all Gir cows)\[cite: 8, 17\].
  4. Custom Group (e.g., typing `"Milking Group"`)\[cite: 8, 32\].

### Smart Sorting & Top-of-List Prioritization

When the search input is empty (0 characters typed), avoid showing a simple flat A–Z list. Instead, present prioritized groups\[cite: 3, 11\]:

1. **Context-Urgent Animals:** For breeding forms, sort by highest urgency (e.g., animals 120+ days open or overdue for PD at the top)\[cite: 3, 21\]. For vaccination forms, place overdue animals first\[cite: 11, 17\].
2. **Recently Updated / Viewed:** The last 3 animals accessed or recorded\[cite: 11, 17\].
3. **Alphabetical List:** Remaining animals sorted by Name (A–Z)\[cite: 1, 17\].

### Hardware & Input Accelerators

- **Ear Tag QR/Barcode Scan:** A scanner trigger directly within the search bar opens the camera viewfinder to instantly scan a physical ear tag and lock the selection\[cite: 13, 17\].
- **Voice Search Fallback:** A microphone icon allowing the farmer to speak the animal's name in Gujarati, Hindi, or English via the Web Speech API\[cite: 15, 17\].

---

## 4. Performance & Technical Constraints

- **Virtual Scrolling with** `react-window`**:** When a farm has 50+ animals (and up to 1,000+ records), the dropdown viewport renders only the 10–15 items visible on screen to preserve 60fps scrolling on budget Android devices\[cite: 3, 8\]. Standard DOM lists are used only when the filtered candidate pool is under 50 items\[cite: 8\].
- **Zero Truncation Rule:** In accordance with Dairy Sathi UI design rules, animal identifiers and names must **never** be truncated with ellipses (`...`)\[cite: 32\]. If an animal has a long name or combined tag, the text must wrap to a second line so critical IDs remain readable in bright sunlight\[cite: 32\].
- **Pre-population via Contextual Navigation:** If a user navigates to a form from an animal's Individual Profile (via the Quick Actions context menu), `<AnimalSelect/>` must automatically pre-populate with that animal, lock the field, and provide a small `[Change Animal]` link to prevent accidental re-selection\[cite: 11, 21\].

---

Would you like to detail the React component prop schema (e.g., TypeScript interface and Zod validation rules) or walk through the step-by-step UX flow for when an animal search returns zero results?

**Timestamp**: 2026-10-09 06:05:48

**User**: Both.

**Gemini**:

## 1. TypeScript Interface & Zod Validation Engine

The `<AnimalSelect/>` component integrates with React Hook Form and Zod to enforce Category A (Biological Impossibilities) and Category C (Status Conflicts) validation rules before data is committed to IndexedDB\[cite: 7, 32, 38\].

### Component Props & Types (`AnimalSelect.types.ts`)

```typescript
import { Control, FieldValues, Path } from 'react-hook-form';

export type AnimalFormPreset =
  | 'heat_register'
  | 'artificial_insemination'
  | 'pregnancy_diagnosis'
  | 'calving_register'
  | 'milk_recording'
  | 'vaccination_deworming'
  | 'health_issue'
  | 'parentage_dam'
  | 'expense_ledger';

export interface AnimalSelectOption {
  animal_id: string;
  name: string;
  tag_number: string | null;
  species: 'Cow' | 'Buffalo';
  gender: 'Male' | 'Female';
  age_category: 'Calf' | 'Weaner' | 'Heifer' | 'Adult';
  production_stages: Array<'Milking' | 'Pregnant' | 'Dry' | 'Barren' | 'Open' | 'Calving'>;
  status: 'Active' | 'Sold' | 'Deceased' | 'Transferred';
  photo_url?: string | null;
  days_open?: number;
  last_calving_date?: string | null;
  last_vaccination_date?: string | null;
  is_urgent?: boolean;
}

export interface AnimalSelectProps<TFieldValues extends FieldValues> {
  name: Path<TFieldValues>;
  control: Control<TFieldValues>;
  formPreset: AnimalFormPreset;
  label?: string;
  placeholder?: string;
  required?: boolean;
  disabled?: boolean;
  allowArchived?: boolean;
  onAnimalSelect?: (animal: AnimalSelectOption | null) => void;
  className?: string;
}
```

---

### Biological Zod Validation Firewall (`animalSelection.schema.ts`)

To ensure data integrity, the schema performs validation against the selected animal's biological profile\[cite: 7, 32\]:

```typescript
import { z } from 'zod';

export const animalMetadataSchema = z.object({
  animal_id: z.string().uuid(),
  gender: z.enum(['Male', 'Female']),
  species: z.enum(['Cow', 'Buffalo']),
  age_category: z.enum(['Calf', 'Weaner', 'Heifer', 'Adult']),
  production_stages: z.array(z.enum(['Milking', 'Pregnant', 'Dry', 'Barren', 'Open', 'Calving'])),
  status: z.enum(['Active', 'Sold', 'Deceased', 'Transferred']),
});

/**
 * Higher-order schema builder validating an animal_id within a specific operational form.
 */
export const createFormAnimalSelectionSchema = (preset: AnimalSelectProps<any>['formPreset']) => {
  return z.object({
    animal_id: z.string({ required_error: 'Please select an animal.' }).min(1, 'Please select an animal.'),
    _animalRef: animalMetadataSchema, // Injected reference for biological checks
  }).superRefine((data, ctx) => {
    const animal = data._animalRef;

    // Global Check: Prevent operational logging on archived stock (unless auditing ledger)
    if (preset !== 'expense_ledger' && animal.status !== 'Active') {
      ctx.addIssue({
        code: z.ZodIssueCode.custom,
        path: ['animal_id'],
        message: `${animal.animal_id} is marked as ${animal.status} and cannot receive new operational logs.`,
      });
      return;
    }

    // Preset Biological Invariants
    switch (preset) {
      case 'heat_register':
      case 'artificial_insemination':
        if (animal.gender === 'Male') {
          ctx.addIssue({
            code: z.ZodIssueCode.custom,
            path: ['animal_id'],
            message: 'Breeding events cannot be recorded for male animals.',
          });
        }
        if (animal.age_category === 'Calf' || animal.age_category === 'Weaner') {
          ctx.addIssue({
            code: z.ZodIssueCode.custom,
            path: ['animal_id'],
            message: 'Animal has not reached breeding age (Calf/Weaner).',
          });
        }
        if (animal.production_stages.includes('Pregnant')) {
          ctx.addIssue({
            code: z.ZodIssueCode.custom,
            path: ['animal_id'],
            message: 'Category C conflict: Animal is confirmed pregnant and not open for breeding.',
          });
        }
        break;

      case 'calving_register':
        if (animal.gender === 'Male') {
          ctx.addIssue({
            code: z.ZodIssueCode.custom,
            path: ['animal_id'],
            message: 'Calving events cannot be recorded for male animals.',
          });
        }
        if (!animal.production_stages.includes('Pregnant')) {
          ctx.addIssue({
            code: z.ZodIssueCode.custom,
            path: ['animal_id'],
            message: 'Only confirmed pregnant animals can have a calving event recorded.',
          });
        }
        break;

      case 'milk_recording':
        if (animal.gender === 'Male') {
          ctx.addIssue({
            code: z.ZodIssueCode.custom,
            path: ['animal_id'],
            message: 'Milk production cannot be recorded for male animals.',
          });
        }
        if (animal.production_stages.includes('Dry')) {
          ctx.addIssue({
            code: z.ZodIssueCode.custom,
            path: ['animal_id'],
            message: 'Status conflict: Animal is currently marked as Dry.',
          });
        }
        break;

      default:
        break;
    }
  });
};
```

---

## 2. Step-by-Step UX Flow for Zero Search Results

When a farmer searches for an ear tag or name and returns zero matches, the system transitions from an autocomplete list to an interactive diagnostic and recovery state\[cite: 1, 9\].

```
[User Types Query]
       │
       ▼
 [MiniSearch: 0 Hits] ────► Check Hidden Population via Presets?
                                 │
                 ┌───────────────┴───────────────┐
                 ▼                               ▼
       [No Hidden Match]               [Found in Hidden Pool]
   (Truly Unregistered/Typo)        (Biological/Status Filter Mismatch)
                 │                               │
                 ▼                               ▼
   Render "No Results Found"       Render "Diagnostic Filter Match"
   • Crossed Glass Icon            • Explanatory Conflict Notice
   • Spelling & Keyword Tips       • "Show Ganga Anyway" Override
   • Mic & QR Scan Shortcuts
   • [+ Quick Add Animal] CTA
```

### Step 1: Query Execution & In-Flight Evaluation

1. **Debounce Threshold:** The query fires after 300ms of typing inactivity or immediately upon entering $\ge$ 2 characters\[cite: 2, 9\].
2. **Dual-Index Query:** MiniSearch scans both the **active candidate pool** (animals meeting `formPreset` criteria) and the **full herd database** in local IndexedDB\[cite: 3, 7\].

---

### Step 2: Diagnostic Differentiation

The system classifies the zero-result scenario into one of two root causes\[cite: 3, 9\]:

- **Scenario A (Hidden Filter Mismatch):** The animal exists in the herd, but the current form's biological preset filtered it out (e.g., searching for `"Ganga"` in a Milk Entry form, but Ganga is currently marked as `"Dry"`)\[cite: 3, 7\].
- **Scenario B (True Negative / Typo):** The query matches no animal name, ear tag, or breed anywhere on the farm\[cite: 2, 9\].

---

### Step 3: Visual Anatomy of the Zero-Result Viewport

#### Case A: Diagnostic Filter Conflict UI

Instead of a generic rejection, the bottom sheet reveals an informational alert card\[cite: 3, 9\]:

- **Icon:** Info amber circle (`⚠️`).
- **Heading:** *"1 animal found matching '\[query\]', but hidden by form filters"*\[cite: 9\].
- **Explanation:** *"Ganga (GJ-101) is currently designated as* ***Dry****. Milk recording is only available for* ***Milking*** *females."*\[cite: 3, 7\]
- **Recovery Actions:**
  - Primary Button: `[View Ganga's Profile]` (Opens animal record in a sub-modal to inspect or update production stage)\[cite: 2, 11\].
  - Secondary Text: `[Clear Filter]` (Resets input to select another animal)\[cite: 9\].

#### Case B: Standard "No Results Found" UI

When no match exists across the herd, the bottom sheet presents the standardized empty state container\[cite: 1, 9\]:

- **Illustration:** Crossed magnifying glass icon (`🔍` with `✕`) centered with subtle drop shadow\[cite: 1, 9\].
- **Primary Copy:** *"No animals found for '\[search query\]'."*\[cite: 9\]
- **Tactical Advice List:**
  - *"Check spelling or try phonetic variations (e.g., 'Ganga' / 'ગંગા')."*\[cite: 3, 9\]
  - *"Verify the ear tag digits without hyphens (e.g., '101' instead of 'GJ-101')."*\[cite: 1, 9\]
  - *"Ensure the animal hasn't been archived as Sold or Deceased."*\[cite: 1, 9\]
- **One-Tap Re-Search Triggers:**
  - `[📷 Scan Ear Tag]`: Directly invokes the device camera overlay for QR/Barcode decoding\[cite: 2, 9\].
  - `[🎙️ Speak Name]`: Activates Web Speech API voice capture\[cite: 7, 9\].
  - `[Clear Search]`: Empties the input field and restores the initial prioritized list\[cite: 2, 9\].

---

### Step 4: The "+ Quick Add Animal" Escape Hatch

If the animal is standing in front of the farmer but has never been registered in Dairy Sathi, the user should not be forced to exit the form, navigate to the main herd roster, register the animal, and restart\[cite: 1, 2\].

1. **Persistent Footer Trigger:** Below the empty-state illustration, a sticky button labeled `[+ Quick Add "[Query]" as New Animal]` appears\[cite: 1, 2\].
2. **Micro-Modal Invocation:** Tapping the button opens the **Quick Entry Animal Sheet** (Screen 4A) layered directly above the current form\[cite: 1, 2\].
3. **Form Pre-Filling:**
   - If the search query was numeric/alphanumeric (e.g., `"GJ-108"`), it pre-populates the **Ear Tag Number** field\[cite: 1, 2\].
   - If the search query was alphabetic (e.g., `"Radha"`), it pre-populates the **Animal Name** field\[cite: 1, 2\].
   - The **Species** and **Gender** fields default to match the calling form's constraints (e.g., Female Cow/Buffalo if opened from Heat Register)\[cite: 3, 7\].
4. **Seamless Return Flow:** Once saved (written to Dexie IndexedDB in <10 seconds), the micro-modal dismisses\[cite: 1, 2\]. The newly registered animal is automatically injected into `<AnimalSelect/>`, the field passes Zod validation, and the parent form remains intact without lost inputs\[cite: 1, 7, 32\].

---

Would you like to examine the exact client-side MiniSearch indexing configuration (including phonetic transliteration stop-words and field weights) for the search engine?

**Timestamp**: 2026-10-09 06:09:41

**User**: When user open any form from animal profile then, this animal is pre selected for that perticular forum.

**Gemini**: When a user opens an operational form directly from an **Individual Animal Profile (Screen 3)**, Dairy Sathi initiates a **Contextual Pre-Selection Pattern**\[cite: 2, 5, 15\]. This eliminates redundant searching, prevents data entry errors, and streamlines record keeping in the field\[cite: 1, 5, 15\].

---

## 1. Access Triggers & Context Hand-off

Pre-selection is automatically activated whenever a form is launched from an animal-specific viewport:

- **Header Options Menu (⋮):** Tapping the header menu on Screen 3 exposes the 12 context-aware Quick Actions (e.g., *Record Heat*, *Add Insemination*, *Record Calving*, *Add Vaccination*) filtered specifically for that animal’s sex, age, and physiological status\[cite: 2, 9, 15\].
- **Context-Aware FAB:** Long-pressing or tapping the Floating Action Button while on an animal’s profile triggers operations tied directly to that animal\[cite: 2, 9, 15\].
- **Profile Card Alert Triggers:** Tapping action buttons within specific cards—such as the *Active Alerts Card* ("Vaccination Due") or the *Breeding Card* ("Record Calving" for a near-term pregnant cow)—launches the target form with that animal already active\[cite: 2, 6, 21\].
- **Calving-to-Calf Transition:** Opening the *Add New Animal Form* from a completed calving event marks the acquisition mode as *"Born on Farm"* and automatically pre-populates the **Mother Animal (Dam)** field\[cite: 1, 6\].

---

## 2. Visual Anatomy: The "Locked with Override" Pattern

To prevent accidental changes while working in high-friction farm environments, the animal selection field adapts its presentation from a searchable combobox to a locked trigger\[cite: 1, 5\]:

```
┌─────────────────────────────────────────────────────────────┐
│ Animal (Required) *                                         │
├─────────────────────────────────────────────────────────────┤
│ 🐮  Ganga (GJ-101)                 [ 110 Days Open ]        │
│     Gir • Cow (Adult)             🔒 [Change Animal]        │
└─────────────────────────────────────────────────────────────┘
```

- **Read-Only / Disabled Appearance:** The main input field is locked, grayed out, or visually framed as a confirmed record to prevent accidental taps while handling the device\[cite: 1, 5\].
- **Full Context Display:** Renders the standardized format: **Photo/Avatar + Name (Ear Tag)** (e.g., `Ganga (GJ-101)`), followed by the species, breed, and calling-form-specific context badge (such as *Days Open*, *Due in X days*, or *Lactation Stage*)\[cite: 1, 2, 5\].
- **The** `[Change Animal]` **Escape Hatch:** Rather than an active dropdown chevron, a dedicated `[Change]` or `[Edit]` text link appears on the right edge\[cite: 1, 5\]. Tapping this link prompts an intentional confirmation:

*"Change animal? Form-specific draft values will be reset."* Once confirmed, it unlocks the standard `<AnimalSelect/>` searchable bottom sheet, restoring full search capabilities across the herd\[cite: 1, 3, 5\].

---

## 3. Routing & State Management Protocol

To ensure seamless offline performance, pre-selection is handled via lightweight router parameters backed by IndexedDB retrieval\[cite: 3, 5\]:

### A. Deep-Linking via URL & Route State

Forms accept an optional `animal_id` query parameter (or React Router navigation state):

- **Route Structure:** `/records/heat/new?animal_id=c4b14d89-9b93...` or `/records/vaccination/new?animal_id=c4b14d89-9b93...`
- **Deep-Link Durability:** If the user reloads the PWA or reopens an auto-saved draft, the form immediately recognizes the URL parameter and pulls the corresponding record from IndexedDB\[cite: 3, 4\].

### B. Form Hook Initialization (React Hook Form)

```typescript
interface FormRouteParams {
  animal_id?: string;
}

// Inside the Target Form Component:
const [searchParams] = useSearchParams();
const preselectedId = searchParams.get('animal_id');

const { setValue, control, watch } = useForm<FormSchema>({
  defaultValues: {
    animal_id: preselectedId || '',
    is_preselected: Boolean(preselectedId), // Enforces read-only UI state
  }
});

// Fast local hydrated lookup (<50ms)
useEffect(() => {
  if (preselectedId) {
    db.animals.get(preselectedId).then((animal) => {
      if (animal) {
        setValue('_animalRef', animal);
      }
    });
  }
}, [preselectedId]);
```

---

## 4. Form-Specific Pre-population & Smart Defaults Matrix

Pre-selecting the animal initiates a cascade of pre-filled fields and automated business logic across different modules:

| Form Opened | Injected Context & Cascade Rules | Preventative Barriers |
| --- | --- | --- |
| **Heat Register**\[cite: 2, 6\] | Auto-populates `animal_id`. Calculates and shows *Days Open* badge. Pre-fills date to today\[cite: 5, 6\]. | Form blocks entry if animal is confirmed pregnant\[cite: 5, 6\]. |
| **Artificial Insemination (AI)**\[cite: 2, 6\] | Auto-populates female animal. If an active Heat Record exists from the last 48 hours, it auto-links that heat timestamp\[cite: 1, 28\]. | Suppressed for male animals\[cite: 2, 15\]. |
| **Pregnancy Diagnosis (PD)**\[cite: 6\] | Injects animal and auto-links the most recent AI record (Bull Name, AI Date, Days Elapsed)\[cite: 6\]. | Requires an existing unconfirmed insemination\[cite: 6\]. |
| **Calving Register**\[cite: 2, 6\] | Injects mother; displays expected gestation due date and lactation number\[cite: 6, 7\]. | Only available for confirmed pregnant animals\[cite: 6, 9\]. |
| **Vaccination / Deworming**\[cite: 1, 2\] | Injects animal; checks age and weight history to auto-calculate dosage and route defaults\[cite: 1, 32\]. | Warns if recent duplicate vaccination was recorded\[cite: 1, 2\]. |
| **Milk Recording**\[cite: 2, 4\] | Injects animal; pre-fills expected yield based on previous 7-day average and current DIM\[cite: 3\]. | Hard-blocked if animal’s status is currently marked as **Dry**\[cite: 12, 33\]. |
| **Add New Animal** (Lineage Link)\[cite: 1, 6\] | Pre-selects animal as **Mother Animal (Dam)**, sets acquisition method to *"Born on Farm"*, and locks the mother link\[cite: 1, 6\]. | Only female cows/buffaloes can be linked as mothers\[cite: 1, 6\]. |

---

Would you like to design the confirmation dialog pattern when a user taps `[Change Animal]`, or look into handling offline unsaved form drafts when switching animals?

**Timestamp**: 2026-10-09 07:34:19

**User**: Yes.

**Gemini**:

## 1. The `[Change Animal]` Confirmation Dialog Pattern

When a user initiates an operational form from an animal profile, the animal field is locked to prevent accidental field edits\[cite: 25\]. Tapping `[Change Animal]` triggers an adaptive confirmation pattern that differentiates between a clean form and a modified draft\[cite: 1, 6, 25\].

```
┌─────────────────────────────────────────────────────────────┐
│ ⚠️ Change Selected Animal?                                  │
├─────────────────────────────────────────────────────────────┤
│ Switching from Ganga (GJ-101) will reset animal-specific     │
│ biological values (Days Open, linked AI, and dosages).      │
│                                                             │
│ What would you like to do with your current inputs?         │
├─────────────────────────────────────────────────────────────┤
│ [ Save Draft & Switch ]   [ Discard & Switch ]   [ Keep Ganga ]│
└─────────────────────────────────────────────────────────────┘
```

### Visual & Structural Anatomy

- **Modal Overlay:** Centered modal container with a 16px corner radius over a semi-transparent dimmed backdrop (60% opacity)\[cite: 3, 9, 13\].
- **Header:** Prominent amber caution badge (`⚠️`) paired with the title **"Change Selected Animal?"**\[cite: 3, 14, 25\].
- **Context Summary:** Displays the currently locked animal identity: **Name (Tag)** (e.g., `Ganga (GJ-101)`)\[cite: 1, 3\].
- **Dynamic Warning Copy:** Adjusts based on the calling form preset\[cite: 2, 16\]:
  - *Breeding Forms (AI, PD, Calving):* *"Switching animals will clear linked heat timestamps, AI records, and gestation calculations."*\[cite: 2, 16\]
  - *Health & Treatment Forms:* *"Dosages calculated for Ganga's weight and age category will be cleared."*\[cite: 8, 16\]
  - *Milk Recording:* *"Lactation stage and expected yield baseline will reset."*\[cite: 2, 16\]

### Two-Tier Interaction Logic

```
                    [User Taps "Change Animal"]
                                │
                 Is Form "Dirty" (Inputs Modified)?
                                │
                ┌───────────────┴───────────────┐
                ▼                               ▼
             NO (Clean)                      YES (Dirty)
                │                               │
        Bypass Modal Dialog             Launch Confirmation
                │                             Modal Dialog
                │                               │
                ▼                               ▼
    Unlock Field & Launch          User Selects Action:
    <AnimalSelect/> Bottom Sheet   ├── [Keep Current Animal] ──► Cancel & Retain
                                   ├── [Discard & Switch]   ──► Reset Form State
                                   └── [Save Draft & Switch]──► Stash to IndexedDB
```

1. **Clean State (Bypass Tier):** If the user has only viewed the form and has not modified any fields (e.g., hasn't picked a date, changed an intensity slider, or entered dosages), tapping `[Change Animal]` bypasses the dialog entirely\[cite: 3\]. The input converts immediately into an expanded `<AnimalSelect/>` bottom sheet\[cite: 3, 25\].
2. **Dirty State (Confirmation Tier):** If any form field has been altered, the system interrupts the action with three responsive buttons\[cite: 1, 3, 6\]:
   - **\[Save Draft & Switch\] (Primary Blue):** Serializes current inputs, stashes them to the local offline database under the current animal's ID, resets dependent fields, and launches the search picker\[cite: 16, 19\].
   - **\[Discard & Switch\] (Destructive / Outline Red):** Clears all form fields, deletes any pending local draft for this animal, and opens the search picker\[cite: 3, 10, 19\].
   - **\[Keep Animal\] (Secondary Gray):** Dismisses the dialog without making changes, keeping the user in the active form\[cite: 1, 3, 10\].

---

## 2. Offline Draft Management & State Handling

To prevent data loss while working in the field without connectivity, Dairy Sathi runs an offline-first draft persistence engine using IndexedDB (via Dexie.js)\[cite: 9, 16, 19\].

### Scoped Storage Schema (`form_drafts` Table)

Drafts cannot be stored under generic keys like `draft_heat_register` because switching between animals would overwrite or cross-contaminate unsubmitted work. Instead, drafts use a compound key combining the form type and animal ID\[cite: 16, 19\]:

```typescript
export interface FormDraftRecord {
  id: string; // Composite key: `${form_preset}:${animal_id}`
  form_preset: string; // e.g., 'heat_register', 'artificial_insemination'
  animal_id: string; // Target animal UUID
  farmer_id: string; // Multi-tenant isolation key
  payload: Record<string, any>; // Serialized form values
  is_dirty: boolean;
  updated_at: number; // Client timestamp (epoch ms)
  expires_at: number; // Purge timestamp (updated_at + 7 days)
}
```

### Auto-Save Lifecycle

```
[User Modifies Input] ──► Debounce (1000ms) ──► IndexedDB (form_drafts)
                                                    │
[Every 30 Seconds]   ────► Background Flush ────────┤ (Auto-Save Interval)
                                                    ▼
                                           Persisted Locally (<50ms)
```

- **Interval & Trigger:** Forms auto-save locally every 30 seconds or 1,000ms after user typing stops\[cite: 19\].
- **Write Pipeline:** Data commits directly to IndexedDB without network requests, completing in under 50ms\[cite: 9, 16, 19\].
- **Dirty Field Tracking:** The draft engine flags dirty fields relative to the animal's smart defaults to avoid saving unedited placeholder values\[cite: 16, 19\].

---

## 3. Form State Reset vs. Field Preservation Matrix

When changing animals, fields containing universal operational context are preserved, while biological or animal-specific metadata is cleared to avoid Category A (Biological Impossibility) and Category C (Status Mismatch) validation conflicts\[cite: 2, 8, 16\].

| Form Field | State Action | Rationale |
| --- | --- | --- |
| **Selected Animal (**`animal_id`**)** | **Replaced** | Points to the newly selected animal\[cite: 25\]. |
| **Event Date & Time** | **Preserved** | The farmer is logging an event that occurred at a specific time regardless of which animal was involved\[cite: 8, 9\]. |
| **Technician / Inseminator / Vet Name** | **Preserved** | The attending professional usually treats the herd during the same visit\[cite: 16, 19\]. |
| **Medicine / Semen Straw Cost (₹)** | **Preserved** | Service or material charges generally remain identical across animals during bulk sessions\[cite: 4, 16\]. |
| **Days Open / Heat Cycle References** | **Reset** | Biologically specific to the prior animal's calving history\[cite: 2, 16\]. |
| **Linked AI Record (PD Form)** | **Reset** | A pregnancy diagnosis must link to the specific animal's prior AI record\[cite: 2\]. |
| **Dosage & Route** | **Recalculated** | Must be recalculated to match the new animal's species, age, and weight\[cite: 8, 16\]. |
| **Lactation / Yield Estimates** | **Recalculated** | Recalculated from the new animal's recent 7-day average and milking stage\[cite: 2, 16\]. |
| **General Form Notes** | **Preserved (with Toast)** | Retained so field notes do not have to be retyped, accompanied by an informational banner\[cite: 4, 16\]. |

---

## 4. Rehydration Protocol When Selecting an Animal with a Saved Draft

When the farmer switches to another animal in the `<AnimalSelect/>` bottom sheet, the system immediately checks the local database for an existing draft for that animal\[cite: 3, 19\]:

```
[New Animal Selected]
          │
          ▼
Query `form_drafts` where id = `${form_preset}:${new_animal_id}`
          │
          ├───────────────────────────────┐
          ▼                               ▼
    [Draft Found]                   [No Draft Found]
          │                               │
  Show Restore Banner                     Apply Smart Defaults:
  "Draft found from 2 hours ago"          • Calculated Days Open
          │                               • Expected Calving Date
  ┌───────┴───────┐                       • Recent AI Link
  ▼               ▼                       • Form Ready
[Restore]     [Discard]
  │               │
Populate      Purge Record &
Fields        Apply Defaults
```

### Banner UX Anatomy

If an unexpired draft exists for the newly selected animal, a non-blocking toast banner appears at the top of the form\[cite: 3, 19\]:

- **Notice:** *"Unsaved draft from today, 10:45 AM found for Radha (GJ-102)."*\[cite: 3, 19\]
- **Action 1:** `[Restore]` — Hydrates all form fields with the saved values\[cite: 19\].
- **Action 2:** `[Discard]` — Deletes the draft record from IndexedDB and keeps the fresh smart defaults\[cite: 16, 19\].

### Cleanup & Purge Policy

- **On Successful Save:** When the user taps **Save Record**, the form commits the new event to IndexedDB, creates an activity log entry, and purges the draft record (`${form_preset}:${animal_id}`) in the same local batch transaction\[cite: 16, 19, 23\].
- **Automatic Expiration:** Drafts older than 7 days are removed during the 2:00 AM nightly database audit, preventing orphaned storage build-up on the device\[cite: 4, 16\].

**Timestamp**: 2026-10-09 07:35:31

**User**: Ui

**Gemini**:

### 1. Trigger Field Anatomy (Collapsed Form States)

The `<AnimalSelect/>` trigger adapts dynamically based on whether the form is opened blank or initiated from an Individual Animal Profile\[cite: 1, 21\]. Every state complies with the **60dp minimum touch target** and thick-border contrast requirements for outdoor sunlight visibility\[cite: 1, 2, 33\].

#### State A: Unselected / Empty Trigger

```
┌─────────────────────────────────────────────────────────────────┐
│ Animal Selection *                                              │
├─────────────────────────────────────────────────────────────────┤
│ 🔍  Select an animal (Search by tag or name)...               ▼ │
└─────────────────────────────────────────────────────────────────┘
  * Required field • Tap to search or scan ear tag
```

- **Height & Padding:** 60dp height, 16px horizontal padding\[cite: 2, 33\].
- **Border & Background:** 2px solid Gray 200 (`#E5E7EB`) in Standard Mode; 2px solid Gray 900 (`#111827`) in Sunlight Mode (no shadows)\[cite: 1, 2, 3\].
- **Typography:** 16sp Inter Regular in Gray 500 (`#6B7280`)\[cite: 2, 3\].
- **Touch Target:** Entire container is tappable (60dp $\times$ 100% width)\[cite: 2, 33\].

---

#### State B: Active Selected Trigger

```
┌─────────────────────────────────────────────────────────────────┐
│ Animal Selection *                                              │
├─────────────────────────────────────────────────────────────────┤
│ 🐮  Ganga                                   [ 110 Days Open ]   │
│     (GJ-101) • Gir Cow                      [ ✕ Clear ]         │
└─────────────────────────────────────────────────────────────────┘
```

- **Avatar:** 40px circular badge displaying the photo thumbnail or species emoji (`🐮`, `🐃`)\[cite: 1, 2\].
- **Primary Label:** **Name** in bold 16sp Inter (`#111827`)\[cite: 2, 3\].
- **Secondary Line:** **Ear Tag Number** + Breed/Species in 14sp\[cite: 2\]. Under the **No-Truncation Rule**, if the identifier is long, it wraps to a second line rather than truncating with ellipses\[cite: 3\].
- **Status Badge:** Semantic colored chip (e.g., Red chip `#EF4444` for $\ge$ 120 Days Open; Green `#16A34A` for normal range)\[cite: 2, 3\].
- **Clear Action:** 48dp $\times$ 48dp touch target with clear hit feedback to reset the field\[cite: 1, 2\].

---

#### State C: Locked Trigger (Pre-Selected from Profile)

```
┌─────────────────────────────────────────────────────────────────┐
│ Animal (Locked to Profile)                                      │
├─────────────────────────────────────────────────────────────────┤
│ 🔒 🐮  Ganga                                [ Milking • 9.5L ]  │
│        (GJ-101) • Gir Cow Adult             [ Change Animal ]   │
└─────────────────────────────────────────────────────────────────┘
```

- **Visual Treatment:** Subdued Gray 50 (`#F9FAFB`) surface with a locked padlock icon (`🔒`)\[cite: 3\].
- **Override Action:** Text button `[ Change Animal ]` on the right (Blue 600 `#2563EB`, min 48dp touch area) that routes to the dirty-state confirmation dialog\[cite: 2, 14\].

---

### 2. Expanded Mobile Bottom Sheet Viewport

When triggered on mobile devices, the component opens a slide-up **Bottom Sheet** occupying 75% to 85% of viewport height\[cite: 33\].

```
┌─────────────────────────────────────────────────────────────────┐
│                           ══════                                │ ◄── Drag Handle
│  Select Female Animal                             [ ✕ Close ]   │ ◄── Sheet Header
│  Heat Register • 14 Eligible Females Found                      │
├─────────────────────────────────────────────────────────────────┤
│ ┌─────────────────────────────────────────────────────────────┐ │
│ │ 🔍  Type Name, Tag, or Breed...       [🎙️] [📷 Scan Tag] [✕]│ │ ◄── 60dp Search Input
│ └─────────────────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│ QUICK FILTER: [ All (14) ]  [ Overdue Heat (4) ]  [ Heifers (3) ]│ ◄── Filter Chips
├─────────────────────────────────────────────────────────────────┤
│ RECENTLY VIEWED                                                 │ ◄── Section Header
│ ┌─────────────────────────────────────────────────────────────┐ │
│ │ 🐮  Ganga (GJ-101)                    [ 124d Open • URGENT ]│ │ ◄── 72dp Row Height
│ │     Gir • Adult Cow                   Last AI: 45 days ago  │ │
│ └─────────────────────────────────────────────────────────────┘ │
│ ALL ELIGIBLE ANIMALS (SORTED BY URGENCY)                        │
│ ┌─────────────────────────────────────────────────────────────┐ │
│ │ 🐮  Radha (GJ-108)                    [ 95d Open ]          │ │ ◄── 72dp Row Height
│ │     Kankrej • Adult Cow               Calved: 3 months ago  │ │
│ ├─────────────────────────────────────────────────────────────┤ │
│ │ 🐄  Kaveri (GJ-115)                   [ First Breeding ]    │ │
│ │     Gir • Heifer (15 mos)             Weight: 260 kg        │ │
│ └─────────────────────────────────────────────────────────────┘ │
├─────────────────────────────────────────────────────────────────┤
│ ➕  Register New Animal to Herd                                  │ ◄── Sticky 60dp Footer
└─────────────────────────────────────────────────────────────────┘
```

#### Search & List Specifications

- **Drag Handle:** Centered 36px $\times$ 4px rounded bar with touch gestures for dismissal\[cite: 2, 33\].
- **Multimodal Search Bar:**
  - Height: 60dp with a 2px active focus ring in Primary Blue (`#2563EB`)\[cite: 1, 2, 33\].
  - Voice Search Button (`🎙️`): Invokes Web Speech API with fallback\[cite: 1, 3\].
  - Ear Tag Scanner Button (`📷`): Launches device camera overlay for instant Barcode/QR tag recognition\[cite: 1, 3\].
- **Filter Chips:** 40dp height horizontal scrolling row for one-tap demographic narrowing\[cite: 1, 2\].
- **List Rows:** Enforced **72dp minimum row height** to ensure zero mis-taps when working with rough or gloved hands\[cite: 2\].
- **Haptics:** 10ms light haptic feedback on row selection; 50ms on scanning completion\[cite: 2\].

---

### 3. Zero-Result & Filter Diagnostic Viewports

When a query yields no direct candidates, the UI differentiates between a biological filter collision and a missing animal\[cite: 1, 3\].

#### Case A: Diagnostic Filter Conflict UI (Animal Exists but Hidden)

```
┌─────────────────────────────────────────────────────────────────┐
│ 🔍 Search: "Ganga"                                         [✕]  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│                 ⚠️  1 ANIMAL HIDDEN BY FORM RULES               │
│                                                                 │
│   Ganga (GJ-101) was found, but cannot be selected for          │
│   Milk Recording because her stage is marked as "Dry".          │
│                                                                 │
│   ┌─────────────────────────────────────────────────────────┐   │
│   │ 🐮 Ganga (GJ-101) • Gir Cow                             │   │
│   │    Current Stage: Dry (Dried off 12-Jan-2026)           │   │
│   └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│   [ Open Ganga's Profile to Update Stage ]                      │ ◄── 60dp Primary Button
│   [ Clear Search & Pick Another Animal ]                        │ ◄── 60dp Outline Button
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

- **Amber Diagnostic Card:** Light amber surface with a 2px border explaining the biological exclusion reason directly\[cite: 1, 3\].
- **Resolution Button:** 60dp height button navigating straight to the animal's profile card to resolve the status discrepancy\[cite: 1, 2, 33\].

---

#### Case B: Standard Empty State (Unregistered Animal / Typo)

```
┌─────────────────────────────────────────────────────────────────┐
│ 🔍 Search: "GJ-999"                                        [✕]  │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│                       🔍✕                                       │
│                No Animal Found Matching "GJ-999"                │
│                                                                 │
│   • Check ear tag digits without hyphens (e.g. 999)             │
│   • Try native script search (e.g. ગંગા or गंगा)                │
│   • Check if animal is archived under "Sold / Deceased"         │
│                                                                 │
│   ┌───────────────────────────┐   ┌─────────────────────────┐   │
│   │  📷  Scan Physical Tag    │   │  🎙️  Speak Animal Name   │   │ ◄── 60dp Quick Actions
│   └───────────────────────────┘   └─────────────────────────┘   │
│                                                                 │
├─────────────────────────────────────────────────────────────────┤
│ [ ➕  Quick-Add "GJ-999" as New Animal ]                         │ ◄── Sticky 60dp CTA
└─────────────────────────────────────────────────────────────────┘
```

- **Illustration / Icon:** Large centered crossed-search icon (48px)\[cite: 1, 3\].
- **Helper List:** Clear guidance addressing regional script variations and tag format discrepancies\[cite: 2, 3\].
- **One-Tap Quick Add CTA:** Sticky bottom button pre-filling the query directly into the registration flow\[cite: 1, 3\].

---

### 4. `[Change Animal]` Dialog & Draft Banner UI

#### Center Confirmation Dialog (Dirty Form State)

Appears when the user attempts to switch away from a pre-selected animal after altering form fields\[cite: 1\].

```
┌─────────────────────────────────────────────────────────────────┐
│ ⚠️  Change Selected Animal?                                     │
├─────────────────────────────────────────────────────────────────┤
│ Switching from Ganga (GJ-101) will reset animal-specific data:  │
│                                                                 │
│ • Calculated Days Open (110 days) will be cleared.              │
│ • Linked Artificial Insemination record will detach.            │
│ • Service date and technician notes will be preserved.          │
│                                                                 │
│ What would you like to do with your changes?                    │
├─────────────────────────────────────────────────────────────────┤
│ [ Save Draft & Switch Animal ]                                  │ ◄── 60dp Blue 600
│                                                                 │
│ [ Discard Changes & Switch ]                                    │ ◄── 60dp Red Outline
│                                                                 │
│ [ Cancel (Keep Ganga) ]                                         │ ◄── 60dp Gray Flat
└─────────────────────────────────────────────────────────────────┘
```

- **Modal Framing:** Centered overlay with a 16px corner radius, 2px border, and high-contrast backdrop\[cite: 1, 3\].
- **Button Architecture:** Full-width stacked buttons, each meeting the 60dp height specification with a 12px gap to prevent accidental button presses\[cite: 2, 33\].

---

#### Draft Restoration Toast Banner

Renders fixed at the bottom of the screen, floating directly above the bottom navigation bar when switching to an animal that has a stored offline draft\[cite: 1, 2\].

```
┌─────────────────────────────────────────────────────────────────┐
│ 📝 Unsaved draft found for Radha (GJ-108) from Today, 10:45 AM  │
│    [ Restore Draft ]                     [ Discard Draft (✕) ]  │
└─────────────────────────────────────────────────────────────────┘
```

- **Position:** Fixed at bottom, layered immediately above the 56px bottom navigation bar with a z-index above form elements\[cite: 1, 2\].
- **Height & Styling:** 60px height container with Blue 100 (`#DBEAFE`) background and 2px Blue 600 (`#2563EB`) border\[cite: 1, 2\].
- **Touch Actions:** Direct 48dp target buttons for restoring or purging the IndexedDB record\[cite: 1, 2\].

**Timestamp**: 2026-10-10 06:49:27

**User**: <AnimalSelect/> all translation strings.

**Gemini**: The translation strings for `<AnimalSelect/>` are organized according to Dairy Sathi’s hierarchical i18n naming schema (`category.subcategory.element.variant`) across English (`en.json`), Gujarati (`gu.json`), and Hindi (`hi.json`)\[cite: 1, 2, 5, 6, 25\].

---

### 1. English (`en.json`)

```json
{
  "animal_select": {
    "trigger": {
      "label": "Animal Selection",
      "required_marker": "*",
      "placeholder": "Select an animal (Search by tag or name)...",
      "locked_hint": "Animal (Locked to Profile)",
      "change_action": "Change Animal",
      "clear_action": "Clear selection",
      "field_helper": "Required field • Tap to search or scan ear tag"
    },
    "bottom_sheet": {
      "title": "Select Animal",
      "title_female": "Select Female Animal",
      "subtitle_count_zero": "No eligible animals found",
      "subtitle_count_one": "{{preset}}: {{count}} eligible animal found",
      "subtitle_count_other": "{{preset}}: {{count}} eligible animals found",
      "close": "Close",
      "recent_section": "Recently Viewed",
      "all_section_urgency": "All Eligible Animals (Sorted by Urgency)",
      "all_section_alpha": "All Animals (A to Z)"
    },
    "search": {
      "placeholder": "Type Name, Tag, or Breed...",
      "voice_search_tooltip": "Speak animal name",
      "scan_tag_tooltip": "Scan physical ear tag",
      "clear_query": "Clear search text"
    },
    "filters": {
      "all": "All ({{count}})",
      "overdue_heat": "Overdue Heat ({{count}})",
      "heifers": "Heifers ({{count}})",
      "milking": "Milking ({{count}})",
      "dry": "Dry ({{count}})",
      "urgent_only": "Urgent Tasks ({{count}})"
    },
    "context_badges": {
      "days_open_urgent": "{{days}}d Open • URGENT",
      "days_open_warning": "{{days}}d Open",
      "days_open_normal": "{{days}}d Open",
      "first_breeding": "First Breeding",
      "milking_summary": "Milking • {{yield}}L",
      "dim_summary": "DIM: {{days}}d • Avg: {{yield}}L/day",
      "last_ai_elapsed": "Last AI: {{days}} days ago",
      "calved_elapsed": "Calved: {{timeAgo}}",
      "gestation_due_in": "Due in {{days}} days",
      "gestation_overdue": "Overdue by {{days}} days",
      "vaccine_overdue": "Overdue: {{vaccine}} ({{timeAgo}})",
      "age_weeks": "Age: {{weeks}} weeks",
      "weight_metric": "Weight: {{weight}} kg"
    },
    "diagnostic": {
      "badge": "1 Animal Hidden by Form Rules",
      "title": "Biological Filter Conflict",
      "explanation_dry": "{{name}} ({{tag}}) was found, but cannot be selected for Milk Recording because her stage is marked as 'Dry'.",
      "explanation_pregnant": "{{name}} ({{tag}}) is confirmed pregnant and cannot be logged for new breeding events.",
      "explanation_male": "{{name}} ({{tag}}) is male and cannot be selected for reproduction or milking forms.",
      "explanation_age": "{{name}} ({{tag}}) has not reached breeding age.",
      "action_view_profile": "Open {{name}}'s Profile to Update Stage",
      "action_clear": "Clear Search & Pick Another Animal"
    },
    "empty": {
      "title": "No Animal Found Matching \"{{query}}\"",
      "tip_spelling": "Check spelling or try native script search (e.g. ગંગા or गंगा)",
      "tip_digits": "Check ear tag digits without hyphens (e.g., {{digits}})",
      "tip_archived": "Ensure the animal hasn't been archived as Sold or Deceased",
      "action_scan": "Scan Physical Tag",
      "action_voice": "Speak Animal Name",
      "action_clear": "Clear Search"
    },
    "quick_add": {
      "button_label": "+ Quick-Add \"{{query}}\" as New Animal",
      "sheet_title": "Quick Register Animal",
      "success_toast": "✓ {{name}} ({{tag}}) registered and selected!"
    },
    "change_dialog": {
      "title": "Change Selected Animal?",
      "description": "Switching from {{name}} ({{tag}}) will reset animal-specific data:",
      "impact_breeding": "• Calculated Days Open and linked breeding records will detach.",
      "impact_health": "• Weight-based dosages and vaccination history will clear.",
      "impact_milk": "• Production baseline and lactation cycle data will reset.",
      "impact_preserved": "• Service date and technician notes will be preserved.",
      "prompt": "What would you like to do with your changes?",
      "action_save_draft": "Save Draft & Switch Animal",
      "action_discard": "Discard Changes & Switch",
      "action_cancel": "Cancel (Keep {{name}})"
    },
    "draft_banner": {
      "notice": "Unsaved draft found for {{name}} ({{tag}}) from {{timestamp}}",
      "action_restore": "Restore Draft",
      "action_discard": "Discard Draft"
    },
    "validation": {
      "required": "Please select an animal.",
      "archived_blocked": "{{tag}} is marked as {{status}} and cannot receive new operational logs.",
      "male_breeding_blocked": "Breeding events cannot be recorded for male animals.",
      "too_young_breeding": "Animal has not reached breeding age (Calf/Weaner).",
      "pregnant_breeding_blocked": "Animal is confirmed pregnant and not open for breeding.",
      "calving_not_pregnant": "Only confirmed pregnant animals can have a calving event recorded.",
      "male_milk_blocked": "Milk production cannot be recorded for male animals.",
      "dry_milk_blocked": "Animal is currently marked as Dry."
    }
  }
}
```

---

### 2. Gujarati (`gu.json`)

```json
{
  "animal_select": {
    "trigger": {
      "label": "પશુ પસંદગી",
      "required_marker": "*",
      "placeholder": "પશુ પસંદ કરો (ટેગ અથવા નામથી શોધો)...",
      "locked_hint": "પશુ (પ્રોફાઇલ સાથે લિંક થયેલ)",
      "change_action": "પશુ બદલો",
      "clear_action": "પસંદગી દૂર કરો",
      "field_helper": "આ ક્ષેત્ર આવશ્યક છે • શોધવા અથવા કાનનો ટેગ સ્કેન કરવા ટેપ કરો"
    },
    "bottom_sheet": {
      "title": "પશુ પસંદ કરો",
      "title_female": "માદા પશુ પસંદ કરો",
      "subtitle_count_zero": "કોઈ યોગ્ય પશુ મળ્યા નથી",
      "subtitle_count_one": "{{preset}}: {{count}} યોગ્ય પશુ મળ્યું",
      "subtitle_count_other": "{{preset}}: {{count}} યોગ્ય પશુઓ મળ્યા",
      "close": "બંધ કરો",
      "recent_section": "તાજેતરમાં જોયેલા",
      "all_section_urgency": "બધા યોગ્ય પશુઓ (તાકીદ મુજબ ક્રમબદ્ધ)",
      "all_section_alpha": "બધા પશુઓ (કક્કાવારી મુજબ)"
    },
    "search": {
      "placeholder": "નામ, ટેગ અથવા જાતિ લખો...",
      "voice_search_tooltip": "પશુનું નામ બોલો",
      "scan_tag_tooltip": "કાનનો ટેગ સ્કેન કરો",
      "clear_query": "શોધ લખાણ સાફ કરો"
    },
    "filters": {
      "all": "બધા ({{count}})",
      "overdue_heat": "ગરમી બાકી ({{count}})",
      "heifers": "વાછરડી/પાડી ({{count}})",
      "milking": "દૂધ આપતી ({{count}})",
      "dry": "સૂકી ({{count}})",
      "urgent_only": "તાકીદના કાર્યો ({{count}})"
    },
    "context_badges": {
      "days_open_urgent": "{{days}} દિવસ ખુલ્લી • તાકીદનું",
      "days_open_warning": "{{days}} દિવસ ખુલ્લી",
      "days_open_normal": "{{days}} દિવસ ખુલ્લી",
      "first_breeding": "પ્રથમ બ્રીડિંગ",
      "milking_summary": "દૂધ આપતી • {{yield}} લિટર",
      "dim_summary": "વેતરના દિવસો: {{days}} • સરેરાશ: {{yield}} લિટર/દિવસ",
      "last_ai_elapsed": "છેલ્લું કૃત્રિમ બીજદાન: {{days}} દિવસ પહેલા",
      "calved_elapsed": "વિયાણ: {{timeAgo}}",
      "gestation_due_in": "{{days}} દિવસમાં વિયાણ બાકી",
      "gestation_overdue": "વિયાણ {{days}} દિવસ મોડું થયું છે",
      "vaccine_overdue": "બાકી રસીકરણ: {{vaccine}} ({{timeAgo}})",
      "age_weeks": "ઉંમર: {{weeks}} અઠવાડિયા",
      "weight_metric": "વજન: {{weight}} કિગ્રા"
    },
    "diagnostic": {
      "badge": "નિયમો અનુસાર 1 પશુ છુપાયેલું છે",
      "title": "જૈવિક ફિલ્ટર સંઘર્ષ",
      "explanation_dry": "{{name}} ({{tag}}) મળી આવી છે, પરંતુ દૂધ નોંધણી માટે પસંદ કરી શકાતી નથી કારણ કે તે 'સૂકી' તરીકે નોંધાયેલ છે.",
      "explanation_pregnant": "{{name}} ({{tag}}) ગાભણ સાબિત થયેલ છે, તેથી નવી ગરમી કે બીજદાન નોંધણી થઈ શકે નહીં.",
      "explanation_male": "{{name}} ({{tag}}) નર પશુ છે અને પ્રજનન કે દૂધના ફોર્મ માટે પસંદ કરી શકાતું નથી.",
      "explanation_age": "{{name}} ({{tag}}) હજુ બ્રીડિંગ ઉંમરે પહોંચેલ નથી.",
      "action_view_profile": "સ્થિતિ અપડેટ કરવા {{name}} ની પ્રોફાઇલ ખોલો",
      "action_clear": "શોધ સાફ કરો અને બીજું પશુ પસંદ કરો"
    },
    "empty": {
      "title": "\"{{query}}\" સાથે મેળ ખાતું કોઈ પશુ મળ્યું નથી",
      "tip_spelling": "જોડણી તપાસો અથવા ગુજરાતી લિપિમાં લખી જુઓ (દા.ત. ગંગા)",
      "tip_digits": "હાઇફન વગર ટેગ નંબર લખી જુઓ (દા.ત. {{digits}})",
      "tip_archived": "ખાતરી કરો કે પશુ વેચેલ અથવા મૃત્યુ પામેલ તરીકે આર્કાઇવ થયેલ નથી",
      "action_scan": "કાનનો ટેગ સ્કેન કરો",
      "action_voice": "પશુનું નામ બોલો",
      "action_clear": "શોધ સાફ કરો"
    },
    "quick_add": {
      "button_label": "+ નવું પશુ \"{{query}}\" ઝડપથી ઉમેરો",
      "sheet_title": "ઝડપી પશુ નોંધણી",
      "success_toast": "✓ {{name}} ({{tag}}) નોંધાઈ ગયું અને પસંદ થઈ ગયું!"
    },
    "change_dialog": {
      "title": "પસંદ કરેલ પશુ બદલવું છે?",
      "description": "{{name}} ({{tag}}) બદલવાથી પશુ-સંબંધિત વિગતો રીસેટ થશે:",
      "impact_breeding": "• ગણતરી કરેલ દિવસો અને લિંક થયેલ પ્રજનન વિગતો અલગ થઈ જશે.",
      "impact_health": "• વજન આધારિત દવાની માત્રા અને રસીકરણ ઇતિહાસ સાફ થશે.",
      "impact_milk": "• દૂધ ઉત્પાદન અને વેતર ચક્રની માહિતી રીસેટ થશે.",
      "impact_preserved": "• તારીખ અને ડૉક્ટર/ટેકનિશિયનની નોંધો યથાવત રહેશે.",
      "prompt": "તમે દાખલ કરેલ ફેરફારોનું શું કરવા માંગો છો?",
      "action_save_draft": "ડ્રાફ્ટ સાચવો અને પશુ બદલો",
      "action_discard": "ફેરફારો રદ કરો અને બદલો",
      "action_cancel": "રદ કરો ({{name}} રાખો)"
    },
    "draft_banner": {
      "notice": "{{name}} ({{tag}}) માટે {{timestamp}} નો અણસાચવેલ ડ્રાફ્ટ મળ્યો છે",
      "action_restore": "ડ્રાફ્ટ પાછો લાવો",
      "action_discard": "ડ્રાફ્ટ કાઢી નાખો"
    },
    "validation": {
      "required": "કૃપા કરીને પશુ પસંદ કરો.",
      "archived_blocked": "{{tag}} ની સ્થિતિ {{status}} છે, તેથી તેમાં નવી એન્ટ્રી થઈ શકે નહીં.",
      "male_breeding_blocked": "નર પશુઓ માટે પ્રજનનની વિગતો નોંધી શકાતી નથી.",
      "too_young_breeding": "પશુ પ્રજનન ઉંમરે પહોંચ્યું નથી (વાછરડું/પાડરડું).",
      "pregnant_breeding_blocked": "પશુ પહેલેથી ગાભણ છે અને પ્રજનન માટે ખુલ્લું નથી.",
      "calving_not_pregnant": "માત્ર ગાભણ સાબિત થયેલ પશુ માટે જ વિયાણ નોંધી શકાય છે.",
      "male_milk_blocked": "નર પશુ માટે દૂધ ઉત્પાદન નોંધી શકાતું નથી.",
      "dry_milk_blocked": "પશુ હાલમાં 'સૂકી' તરીકે નોંધાયેલ છે."
    }
  }
}
```

---

### 3. Hindi (`hi.json`)

```json
{
  "animal_select": {
    "trigger": {
      "label": "पशु चयन",
      "required_marker": "*",
      "placeholder": "पशु चुनें (टैग या नाम से खोजें)...",
      "locked_hint": "पशु (प्रोफ़ाइल से लॉक किया गया)",
      "change_action": "पशु बदलें",
      "clear_action": "चयन हटाएं",
      "field_helper": "यह फ़ील्ड आवश्यक है • खोजने या ईयर टैग स्कैन करने के लिए टैप करें"
    },
    "bottom_sheet": {
      "title": "पशु चुनें",
      "title_female": "मादा पशु चुनें",
      "subtitle_count_zero": "कोई पात्र पशु नहीं मिला",
      "subtitle_count_one": "{{preset}}: {{count}} पात्र पशु मिला",
      "subtitle_count_other": "{{preset}}: {{count}} पात्र पशु मिले",
      "close": "बंद करें",
      "recent_section": "हाल ही में देखे गए",
      "all_section_urgency": "सभी पात्र पशु (प्राथमिकता के आधार पर)",
      "all_section_alpha": "सभी पशु (वर्णमाला क्रम में)"
    },
    "search": {
      "placeholder": "नाम, टैग या नस्ल लिखें...",
      "voice_search_tooltip": "पशु का नाम बोलें",
      "scan_tag_tooltip": "ईयर टैग स्कैन करें",
      "clear_query": "खोज टेक्स्ट साफ़ करें"
    },
    "filters": {
      "all": "सभी ({{count}})",
      "overdue_heat": "गर्मी बकाया ({{count}})",
      "heifers": "बछिया/पड़िया ({{count}})",
      "milking": "दुधारू ({{count}})",
      "dry": "सूखी ({{count}})",
      "urgent_only": "ज़रूरी कार्य ({{count}})"
    },
    "context_badges": {
      "days_open_urgent": "{{days}} दिन खुली • ज़रूरी",
      "days_open_warning": "{{days}} दिन खुली",
      "days_open_normal": "{{days}} दिन खुली",
      "first_breeding": "पहला प्रजनन",
      "milking_summary": "दुधारू • {{yield}} लीटर",
      "dim_summary": "ब्यात के दिन: {{days}} • औसत: {{yield}} लीटर/दिन",
      "last_ai_elapsed": "पिछला गर्भाधान: {{days}} दिन पहले",
      "calved_elapsed": "ब्यांत: {{timeAgo}}",
      "gestation_due_in": "{{days}} दिनों में प्रसव होने वाला है",
      "gestation_overdue": "प्रसव में {{days}} दिन की देरी",
      "vaccine_overdue": "टीकाकरण बकाया: {{vaccine}} ({{timeAgo}})",
      "age_weeks": "उम्र: {{weeks}} सप्ताह",
      "weight_metric": "वज़न: {{weight}} किग्रा"
    },
    "diagnostic": {
      "badge": "नियमों के कारण 1 पशु छिपा हुआ है",
      "title": "जैविक फ़िल्टर विरोध",
      "explanation_dry": "{{name}} ({{tag}}) मिला है, लेकिन दूध रिकॉर्डिंग के लिए नहीं चुना जा सकता क्योंकि यह 'सूखी' के रूप में दर्ज है।",
      "explanation_pregnant": "{{name}} ({{tag}}) गर्भवती है, इसलिए नई गर्मी या गर्भाधान दर्ज नहीं किया जा सकता।",
      "explanation_male": "{{name}} ({{tag}}) नर पशु है और इसे प्रजनन या दूध के फ़ॉर्म के लिए नहीं चुना जा सकता।",
      "explanation_age": "{{name}} ({{tag}}) अभी प्रजनन की उम्र तक नहीं पहुंचा है।",
      "action_view_profile": "स्थिति अपडेट करने के लिए {{name}} की प्रोफ़ाइल खोलें",
      "action_clear": "खोज साफ़ करें और दूसरा पशु चुनें"
    },
    "empty": {
      "title": "\"{{query}}\" से मेल खाता कोई पशु नहीं मिला",
      "tip_spelling": "वर्तनी जांचें या हिंदी लिपि में लिखकर देखें (उदा. गंगा)",
      "tip_digits": "बिना हाइफ़न के टैग नंबर लिखकर देखें (उदा. {{digits}})",
      "tip_archived": "जांच लें कि पशु बेचा गया या मृत तो दर्ज नहीं है",
      "action_scan": "ईयर टैग स्कैन करें",
      "action_voice": "पशु का नाम बोलें",
      "action_clear": "खोज साफ़ करें"
    },
    "quick_add": {
      "button_label": "+ नया पशु \"{{query}}\" तुरंत जोड़ें",
      "sheet_title": "त्वरित पशु पंजीकरण",
      "success_toast": "✓ {{name}} ({{tag}}) पंजीकृत और चुना गया!"
    },
    "change_dialog": {
      "title": "चुना हुआ पशु बदलना चाहते हैं?",
      "description": "{{name}} ({{tag}}) को बदलने से पशु-विशिष्ट डेटा रीसेट हो जाएगा:",
      "impact_breeding": "• गणना किए गए दिन और जुड़े हुए प्रजनन रिकॉर्ड हट जाएंगे।",
      "impact_health": "• वज़न आधारित दवा की खुराक और टीकाकरण इतिहास हट जाएगा।",
      "impact_milk": "• दूध उत्पादन और ब्यात चक्र डेटा रीसेट हो जाएगा।",
      "impact_preserved": "• सेवा तिथि और डॉक्टर/तकनीशियन के नोट्स सुरक्षित रहेंगे।",
      "prompt": "आप अपने बदलावों के साथ क्या करना चाहते हैं?",
      "action_save_draft": "ड्राफ़्ट सहेजें और पशु बदलें",
      "action_discard": "बदलाव रद्द करें और बदलें",
      "action_cancel": "रद्द करें ({{name}} रखें)"
    },
    "draft_banner": {
      "notice": "{{name}} ({{tag}}) के लिए {{timestamp}} का असहेजा गया ड्राफ़्ट मिला है",
      "action_restore": "ड्राफ़्ट पुनर्स्थापित करें",
      "action_discard": "ड्राफ़्ट हटाएं"
    },
    "validation": {
      "required": "कृपया एक पशु चुनें।",
      "archived_blocked": "{{tag}} को {{status}} के रूप में चिह्नित किया गया है और इसमें नई प्रविष्टि नहीं हो सकती।",
      "male_breeding_blocked": "नर पशुओं के लिए प्रजनन रिकॉर्ड दर्ज नहीं किया जा सकता।",
      "too_young_breeding": "पशु प्रजनन की उम्र तक नहीं पहुंचा है (बछड़ा)।",
      "pregnant_breeding_blocked": "पशु पहले से गर्भवती है और प्रजनन के लिए खुला नहीं है।",
      "calving_not_pregnant": "केवल गर्भवती प्रमाणित पशु के लिए ही प्रसव दर्ज किया जा सकता है।",
      "male_milk_blocked": "नर पशु के लिए दूध उत्पादन दर्ज नहीं किया जा सकता।",
      "dry_milk_blocked": "पशु वर्तमान में 'सूखी' के रूप में चिह्नित है।"
    }
  }
}
```