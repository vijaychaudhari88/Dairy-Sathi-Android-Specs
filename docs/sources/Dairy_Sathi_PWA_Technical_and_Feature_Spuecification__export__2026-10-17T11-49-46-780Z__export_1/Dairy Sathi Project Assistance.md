**Timestamp**: 2026-10-10 07:27:06

**User**: Hi

**Gemini**: Hello! How can I help you with the Dairy Sathi project today?

**Timestamp**: 2026-10-10 07:29:22

**User**: Please create a detailed list of all ui components.

**Gemini**: The UI components of the Dairy Sathi Progressive Web Application (PWA) are built upon a "Field-First Design" philosophy optimized for high sunlight, dark barns, and low-literacy users wearing work gloves\[cite: 1, 6, 7\].

### 1. Global Navigation & App Shell Components

- **Universal Fixed Header (60px Height):** Positioned at `z-index: 100` with a clean background, subtle elevation border, and a minimum 44px–60dp touch clearance\[cite: 1, 17, 21, 30\].
  - **Hamburger Drawer Trigger:** Three-line icon on the far left that opens the global navigation drawer\[cite: 2, 21, 31\].
  - **App Logo & Contextual Title:** Displays the "Dairy Sathi" brand typography on dashboards or the current screen title with count indicators (e.g., `Animals (125)`) on child views\[cite: 4, 21, 40\].
  - **Dynamic Time Greeting & Weather Icon:** Located on dashboard views (e.g., "Good Morning, Vijay ☀️")\[cite: 12, 21, 29\].
  - **Global Search Action (🔍):** Launches the full-screen search and OCR overlay\[cite: 2, 21, 40\].
  - **Context-Aware AI Trigger (✨ / 🤖):** Pre-loads the AI assistant with screen-specific farm context\[cite: 12, 21, 40\].
  - **Alerts Notification Bell:** Displays dynamic badge counters indicating active, unread biological tasks and system alerts\[cite: 2, 4, 21, 31\].
  - **Settings Gear Icon:** Direct navigation shortcut to global application preferences\[cite: 2, 4, 21, 31\].
- **Hamburger Navigation Drawer (280px Mobile / 320px Tablet):** Off-canvas slide-in navigation panel with smooth gesture handling and backdrop dimming\[cite: 2, 5\].
  - **Profile Header Panel:** Displays farm photo/placeholder, farm name, owner name, location (District, State), and an "Edit Profile" button\[cite: 2, 21\].
  - **8 Collapsible Menu Accordions (38 Total Items):** Categorized sections covering Dashboard, Records, Reports, Knowledge & Best Practices, Settings, and Help & Support\[cite: 2, 5, 21\].
  - **Drawer Footer Panel:** Houses read-only App Version display, About Dairy Sathi, Privacy Policy, Terms of Service, and a protected Logout button\[cite: 2, 5, 21\].
- **Fixed Bottom Navigation Bar (56px Height):** Sticky bottom container with 5 equal-width tabs optimized for the thumb zone (Home/Dashboard, Events/Animals, Records/Finance, Alerts, and AI/Settings)\[cite: 2, 3, 17, 40\].
- **Context-Aware Floating Action Button (FAB):** Primary action trigger resting above the bottom nav bar that adapts its icon and primary action to the active screen (e.g., "+" on Dashboard, "Add Animal" on Animal List, "Add Vaccination" on Health List)\[cite: 1, 3, 21, 24\].
- **Quick Actions Menu Overlay:** Full-screen modal triggered by the dashboard FAB presenting a 3-column × 4-row grid of 12 customizable shortcut tiles (80px height cards with 32px icons)\[cite: 10, 24, 29, 36\].
- **Breadcrumb Navigation Strip:** Hierarchical navigational path trail (e.g., `Animals > Ganga`) featured on nested animal profiles and historical records\[cite: 6, 37\].

---

### 2. Form & Data Entry Controls ("Field-First" Inputs)

- **Smart Text/Numeric Inputs:** Form fields with floating labels, inline measurement units (`kg`, `L`, `₹`), minimum 48px height, and clear 2px focus outlines\[cite: 1, 6\].
- **Anchor Sold-First Input Boxes:** Prominent 18px font inputs with blue focus borders and inline currency/receipt icons specifically engineered for verified milk sales data\[cite: 1, 18, 19\].
- **Searchable Dropdowns & Autocomplete:** Virtualized select menus with type-to-filter capabilities for Breed selection, Species, and Dairy Cooperatives (e.g., Banas, Amul, Dudhsagar)\[cite: 4, 6, 22, 31\].
- **Multi-Select Production Chips:** Tappable pill buttons arranged in two rows for biological states (Milking, Pregnant, Dry, Barren, Open, Calving) with mutually exclusive state validation\[cite: 6, 22, 30\].
- **Constrained Date Pickers:** Native calendar controls paired with quick-select pill shortcuts (`[Today]`, `[Yesterday]`, `[2 Days Ago]`) that strictly prevent future dates on historical logs\[cite: 1, 6\].
- **Entry Mode Segmented Control:** Toggle switch allowing users to alternate between streamlined "Quick Entry" (essential fields only) and "Detailed Entry" (all biological parameters)\[cite: 6\].
- **AI Name Suggestion Button:** A dedicated "Suggest Name ✨" action embedded directly within the Animal Name input field that generates culturally contextual names\[cite: 6\].
- **Photo Upload & Camera Capture Control:** Camera/gallery trigger with built-in preview thumbnail, image removal option, and automated client-side WebP compression\[cite: 6, 34\].

---

### 3. Modals, Sheets & Interactive Dialogs

- **SMS Text Paste Bottom-Sheet / Dialog:** Modal dialog with a large 5–10 line scrollable text area for pasting dairy cooperative SMS messages, featuring visual step instructions and regex parsing triggers\[cite: 18, 19, 32, 34\].
- **Example Cooperative Slip Guide:** Collapsible visual guide displaying annotated sample payment receipts showing users where to locate period, liters, fat, SNF, and rate values\[cite: 18, 19, 29, 36\].
- **Milk Calculator Dialog:** Allocation pop-up calculating Total Milk based on the Sold-First formula (Sold Milk + Calf Feeding + Home Consumption)\[cite: 6\].
- **Conflict Resolution Split-Screen UI ("The Courtroom"):** Multi-device conflict resolution modal displaying side-by-side field values from conflicting devices to allow manual adjudication\[cite: 7\].
- **Global Search Overlay:** Full-screen search dialog with cross-script transliteration support (typing Gujarati in English script), voice search, and QR scanning\[cite: 2, 7, 15, 21\].
- **Comprehensive Filter Panel:** Slide-in drawer or modal featuring multi-select chips across 6 criteria (Activity Type, Animal, Date Range Presets, Animal Type, Source Type, and Cost Range Sliders)\[cite: 29, 36\].
- **PWA Hybrid Installation Modals:**
  - *Stage 1 Subtle Banner:* 60px non-intrusive bottom banner with download icon and `[Install]` / `[Not Now]` triggers\[cite: 3, 7, 19, 32\].
  - *Stage 2 Center Modal:* Centered dialog with 80×80px app icon, offline benefit checklist, and primary action buttons\[cite: 10, 18, 19, 37\].
  - *Stage 3 Settings Control:* Persistent `[Install Dairy Sathi]` trigger in Settings that converts to a disabled "✓ Installed" badge upon setup\[cite: 8, 18\].
- **Critical Confirmation Dialogs:** Modal overlays with double-confirmation barriers for destructive actions (e.g., "Delete Animal?", "Factory Reset")\[cite: 1, 5, 23\].

---

### 4. Cards, Containers & Layout Widgets

- **Herd Summary Cards (The "Big 4"):** 2×2 grid (mobile) or 4-column layout (tablet) displaying key metrics: Total Animals, Milking Cows, Dry Animals, and Active Treatments\[cite: 4, 19, 21\].
- **Fertility Status Grid:** 3×2 structured dashboard container breaking down pregnant, open, and heat-cycle counts\[cite: 4\].
- **Individual Animal Profile Cards:** Multi-card layout organizing animal data into expandable accordion sections:
  - Profile Avatar: 80×80px circular photo badge with species-specific emoji fallbacks (🐮, 🐃, 🐂, 🐄)\[cite: 6\].
  - Identity Card: Displays Tag Number, Name, Breed, Gender, and Status\[cite: 6, 22\].
  - Pedigree & Lineage Cards: Displays tappable Sire, Dam, and Offspring links for genealogical navigation\[cite: 24\].
  - Expandable History Cards: Dedicated accordion containers for Breeding, Health/Vaccination, and Milk Production\[cite: 12, 24\].
- **Universal Alert Cards:** Visual cue cards supporting 14 biological alert types with environmental high-contrast borders and action buttons ("Mark as Done", "Snooze", "Update PD Test")\[cite: 1, 6, 18, 42\]:
  - 🔴 Red: Emergency health issues, critical overdue events\[cite: 6\].
  - 🟡 Yellow: Sync warnings, upcoming vaccinations, dry period alerts\[cite: 1, 8\].
  - 🟢 Green: Success states, confirmed pregnancy\[cite: 6, 29\].
  - 🔵 Blue: Informational and standard reminders\[cite: 6, 29\].
- **Activity & Audit Timeline Cards:** Scrollable activity items with colored metadata source badges:
  - `MANUAL` (Gray badge)\[cite: 29, 36\].
  - `VOICE` (Blue badge)\[cite: 29, 36\].
  - `AI DIAGNOSTIC` (Purple badge)\[cite: 29, 36\].
  - `AUTO-GENERATED` (Green badge with locked edit protections)\[cite: 29, 36, 42\].

---

### 5. AI Assistant & Multimodal Voice Components

- **AI Chat Fixed Header:** Header displaying the title, operating context subtitle (e.g., "Context: Viewing Ganga's Profile"), Close (X) button, Clear Chat button, and AI settings gear\[cite: 7, 8, 29, 40\].
- **Scrollable Conversational Stream:** Message bubble container rendering AI responses on the left and User prompts on the right, accompanied by timestamps and loading/thinking state spinners\[cite: 29, 35, 36\].
- **Deterministic Calculation Boxes:** Highlighted green boxes featuring checkmarks (✓) to separate 100% accurate, client-calculated mathematical totals from generative AI commentary\[cite: 1, 35\].
- **AI Structured Comparison Cards:** In-chat data comparison cards that parse structured AI payloads into rendered bar charts directly inside chat bubbles\[cite: 1\].
- **Fixed Bottom Chat Input Bar:**
  - 64px Primary Microphone Button for speech-to-text recording\[cite: 29, 35, 36\].
  - Natural language text input field with placeholder "Type or tap mic to speak"\[cite: 29, 35, 36\].
  - Camera / Media attachment button for receipt or symptom analysis\[cite: 29, 35, 36\].
  - Send Action Button (dynamically displayed when input text is present)\[cite: 29, 35, 36\].
- **Voice Activity Waveform & Honest UX Indicators:** Dynamic visual waveform indicators showing speech capture, alongside offline warning banners indicating that full voice features require cloud connectivity\[cite: 7, 24, 29, 35\].

---

### 6. Analytics & Visualization Components (Recharts 2.10+)

- **Interactive Area & Line Charts:** Responsive charts mapping lactation curves, daily milk yields, and historical production trends\[cite: 1, 46\].
- **Expense Breakdown Donut Charts:** Radial diagrams featuring interactive slice taps that dynamically filter transactions listed beneath the chart\[cite: 7\].
- **Chart Tooltip & Exploration Overlays:** Touch-friendly tooltips displaying exact dates, quantities, and currency metrics upon point inspection, with pinch-to-zoom support\[cite: 7\].

---

### 7. Feedback, Status Indicators & System States

- **Toasts / SnackBars:** Ephemeral notifications positioned directly above the bottom navigation bar for non-blocking feedback (e.g., "Milk Saved"), shifting to dark red monochrome in Night Vision Mode\[cite: 1, 6\].
- **Sync & Connectivity Indicators:** Persistent header pills and warning banners displaying "Syncing", "Offline Mode", or "Working offline - changes will sync later"\[cite: 1, 10\].
- **Badging Overlays:** Numeric counter badges layered on notification bells and integrated via the PWA Badging API on device home screens\[cite: 1, 4, 10, 19\].
- **Empty State Illustrative Containers:** Non-dead-end containers featuring friendly farm illustrations, clear explanatory text, and primary action buttons (e.g., "Add First Animal")\[cite: 6, 7, 37\].
- **Skeleton Loaders & Update Progress Bars:** Visual placeholder pulses for lazy-loaded charts and real-time linear progress bars for Type B/C service worker updates\[cite: 1, 10, 37\].

---

### 8. Onboarding & Lifecycle Interfaces

- **Welcome & Greeting Screen:** Large centered Dairy Sathi logo, trilingual slogan ("તમારા ડેરીનો સાથી" / "आपके डेयरी का साथी" / "Your Dairy Companion"), and offline value proposition message\[cite: 2, 11, 13, 20\].
- **Language Selection Tile Buttons:** Three prominent, equal-width interactive buttons displaying Gujarati, Hindi, and English in their respective native scripts\[cite: 2, 11, 13, 20\].
- **Farm Setup Wizard Form:** Simple initial input flow for Farm Name, Location (State/District dropdowns), Estimated Herd Size, and Cooperative Affiliation toggle\[cite: 19, 29, 35, 39\].
- **4-Step Interactive Tutorial Overlay:** Skippable walkthrough overlays highlighting the Dashboard, Animal List, FAB recording workflows, and Alert system\[cite: 19, 31, 37\].

**Timestamp**: 2026-10-10 07:43:00

**User**: Let's brainstorm ASCII art wireframe layout ui for each and every component one by one, One at a time.

**Gemini**:

### Component 1: Universal Fixed Header (Top App Bar)

The Universal Fixed Header remains pinned at `z-index: 100` with a fixed height of 60px, maintaining minimum 60dp touch zones for gloved hands and clear visual feedback for outdoor conditions\[cite: 1, 2, 11\].

```text
+-------------------------------------------------------------------------------+
| [ ≡ ]   DAIRY SATHI                          [⚡]  [ 🔍 ]  [ ✨ ]  [🔔 ³]  [ ⚙ ] |
|  60dp   Good Morning, Vijay ☀️                Sync   Search   AI    Alerts  Settings |
+-------------------------------------------------------------------------------+
| <-- 60dp -->|<---------- Dynamic Center --------->|<------- 60dp Targets ------>|
```

#### Child / List View Variant (with Back Navigation & Entity Count)

```text
+-------------------------------------------------------------------------------+
| [ ← ]   Animals List (125)                   [☁️]   [ 🔍 ]  [ ✨ ]  [🔔 ³]  [ ⋮ ] |
|  Back   Active Herd Records                 Offline Search   AI    Alerts  More   |
+-------------------------------------------------------------------------------+
| <-- 60dp -->|<---------- Dynamic Center --------->|<------- 60dp Targets ------>|
```

---

#### Layout Specifications & Ergonomics

- **Dimensions & Hierarchy:** Fixed 60px height across mobile viewports, stretching full width (`w-full`), elevated via a crisp 1px high-contrast bottom border in Sunlight Mode or a 1px deep red border in Night Vision Mode\[cite: 1, 2, 11\].
- **Touch Targets (Gloved-Hand Standard):** All interactive icon buttons enforce a strict `60dp × 60dp` clickable hit box with at least `16dp` non-interactive buffer zones between adjacent buttons\[cite: 1, 2\].
- **Left Section:**
  - **Dashboard/Root:** Hamburger menu button `[ ≡ ]` triggering the 280px/320px off-canvas navigation drawer\[cite: 2, 5\].
  - **Child Screens:** Back navigation chevron `[ ← ]` with hardware back-button synchronization\[cite: 2\].
- **Center Section (Contextual Display):**
  - **Dashboard:** Primary typography "Dairy Sathi" paired with an automated time-of-day greeting (e.g., "Good Morning, Vijay ☀️")\[cite: 2, 12, 14\].
  - **Entity / List Views:** High-visibility title with full text wrapping (no ellipsis truncations on animal names or IDs) plus real-time count badges (e.g., `Animals (125)`)\[cite: 2, 4, 12\].
- **Right Section (Action Group):**
  - **Connectivity Pill (**`[⚡]` **/** `[☁️]`**):** Dynamic status flag indicating `Syncing`, `Synced`, or `Offline` mode\[cite: 15\].
  - **Global Search (**`[ 🔍 ]`**):** Launches full-screen client-side search overlay with Gujarati transliteration\[cite: 2, 5, 11\].
  - **Contextual AI Trigger (**`[ ✨ ]`**):** Pre-seeds the Gemini prompt with the current screen's entity ID and active filters\[cite: 2, 6, 12\].
  - **Notification Bell (**`[🔔 ³]`**):** Embedded red counter badge reflecting unread critical biological alerts\[cite: 2, 5, 11, 20\].
  - **Settings / Overflow (**`[ ⚙ ]` **or** `[ ⋮ ]`**):** Direct navigation shortcut to global app settings or view-specific actions\[cite: 2, 5, 11, 12\].

---

Would you like to modify any element of this fixed header layout, or shall we proceed to **Component 2: Hamburger Navigation Drawer**\[cite: 2, 5\]?

**Timestamp**: 2026-10-10 07:55:46

**User**: Please don't show ai icon on top bar header on homescreen or dashboard because bottom navigation bar has a ai option already, this will create duplicate icon on same screen. Do you understand?

**Gemini**: Eliminating the AI trigger from the Dashboard top bar prevents redundancy with the persistent bottom navigation bar and creates extra breathing room for touch targets under outdoor, gloved-hand conditions\[cite: 1, 2, 5\].

Here is the revised **Component 1: Dashboard Fixed Header** layout\[cite: 1, 2\]:

```text
+-------------------------------------------------------------------------------+
| [ ≡ ]   DAIRY SATHI                          [⚡]    [ 🔍 ]    [🔔 ³]    [ ⚙ ] |
|  60dp   Good Morning, Vijay ☀️                Sync   Search    Alerts  Settings |
+-------------------------------------------------------------------------------+
| <-- 60dp -->|<---------- Dynamic Center --------->|<------- 60dp Targets ------>|
```

### Layout Specifications for Dashboard View

- **Left Section:** Hamburger menu trigger `[ ≡ ]` (60dp × 60dp touch box) to open the side navigation drawer\[cite: 2, 5\].
- **Center Section:** Primary "Dairy Sathi" title paired with the dynamic device-time greeting (e.g., "Good Morning, Vijay ☀️")\[cite: 2, 12, 14\].
- **Right Section:**
  - **Connectivity Pill (**`[⚡]` **/** `[☁️]`**):** Dynamic sync status flag (`Synced`, `Syncing`, or `Offline`)\[cite: 15\].
  - **Global Search (**`[ 🔍 ]`**):** Opens full-screen search and OCR lookup\[cite: 2, 5, 11\].
  - **Notification Bell (**`[🔔 ³]`**):** Alert counter badge indicating unread biological tasks and health warnings\[cite: 2, 5, 11, 20\].
  - **Settings Gear (**`[ ⚙ ]`**):** Direct shortcut to configuration preferences (replacing the generic overflow button on the dashboard)\[cite: 2, 5, 11\].
- **Bottom Nav Coordination:** AI entry is now handled exclusively by Tab 5 in the bottom navigation bar, keeping the top bar uncluttered and standardizing the 4-action header cluster\[cite: 2, 5\].

---

If this revised header looks solid, we can move directly to **Component 2: Hamburger Navigation Drawer**\[cite: 2, 5\].

**Timestamp**: 2026-10-10 07:58:32

**User**: Please don't show ai icon on top bar header on homescreen or dashboard because bottom navigation bar has a ai option already, this will create duplicate icon on same screen. Do you understand?

But, also on any other page's except dashboard or homescreen top header bar show contextual ai icon.

**Gemini**:

### Component 1: Universal Fixed Header (Updated Wireframe)

The header conditionally excludes the AI icon on the Home/Dashboard view to eliminate redundancy with the Bottom Navigation Bar's AI tab\[cite: 1, 7\], while rendering the contextual AI trigger (`[ ✨ ]`) across all child, list, and detail views\[cite: 1, 2, 5\].

---

#### Variant A: Dashboard / Home Screen Header (No AI Icon)

On the Dashboard, the AI shortcut is excluded from the top bar because Tab 5 (`[ 🤖 AI ]`) is pinned in the Bottom Navigation Bar\[cite: 1, 7\].

```text
+-------------------------------------------------------------------------------+
| [ ≡ ]   DAIRY SATHI                                    [⚡]  [ 🔍 ]  [🔔 ³]  [ ⚙ ] |
|  60dp   Good Morning, Vijay ☀️                          Sync   Search Alerts Settings |
+-------------------------------------------------------------------------------+
| <-- 60dp -->|<---------- Dynamic Center ---------->|<------- 60dp Targets ------>|
```

- **Left (60dp):** Hamburger Menu button `[ ≡ ]` opens the Navigation Drawer\[cite: 1, 2\].
- **Center:** App Title ("DAIRY SATHI") and dynamic time-of-day greeting (e.g., "Good Morning, Vijay ☀️")\[cite: 2, 10, 15\].
- **Right (Action Group):**
  - `[⚡]`: Connectivity & IndexedDB background sync status pill\[cite: 1, 10\].
  - `[ 🔍 ]`: Global full-screen search and OCR launch button\[cite: 1, 2\].
  - `[🔔 ³]`: Active biological task & alerts notification badge\[cite: 1, 2\].
  - `[ ⚙ ]`: Quick link to Farm Settings\[cite: 1, 2\].

---

#### Variant B: Child / Entity / List View Header (With Contextual AI Trigger)

On secondary screens (e.g., `/animals`, `/animals/:id`, `/alerts/all`, `/records/*`), the contextual AI trigger is retained to pass the active route and entity parameters into the chat session\[cite: 5, 7, 10\].

```text
+-------------------------------------------------------------------------------+
| [ ← ]   Animals List (125)                     [⚡]  [ 🔍 ]  [ ✨ ]  [🔔 ³]  [ ⋮ ] |
|  Back   Active Herd Records                   Sync  Search  AI-Ctx Alerts  More   |
+-------------------------------------------------------------------------------+
| <-- 60dp -->|<---------- Dynamic Center ---------->|<------- 60dp Targets ------>|
```

- **Left (60dp):** Context-aware Back navigation chevron `[ ← ]` returning to the previous screen in the stack\[cite: 2, 7\].
- **Center:** Screen title + dynamic count or status without truncation (e.g., `Animals List (125)`)\[cite: 2, 5, 7\].
- **Right (Action Group):**
  - `[⚡]`: Connectivity indicator\[cite: 1\].
  - `[ 🔍 ]`: In-module / global scoped search\[cite: 2, 7\].
  - `[ ✨ ]`: **Contextual AI trigger** (pre-seeds prompt context like "Viewing Animals List" or "Ganga GJ-101")\[cite: 2, 5, 7\].
  - `[🔔 ³]`: Notifications bell with badge count\[cite: 1, 2\].
  - `[ ⋮ ]`: Contextual overflow menu for secondary actions (Bulk Actions, Export, Filters)\[cite: 1, 2, 5\].

---

Does this conditional header layout match what you envisioned, or would you like to adjust any action targets before we move on to **Component 2: Hamburger Navigation Drawer**\[cite: 1, 4\]?

**Timestamp**: 2026-10-10 08:00:32

**User**: Yes, Let's move on to next components.

**Gemini**:

### Component 2: Hamburger Navigation Drawer (Slide-In Drawer)

The Hamburger Navigation Drawer slides in from the left over a 50% opacity dimmed backdrop, providing full access to all secondary modules, entity records, and settings without crowding the primary app shell\[cite: 5, 11\]. It enforces a fixed width of 280px on mobile and 320px on tablet devices, featuring a minimum 48px touch height for all menu items to accommodate gloved operation\[cite: 5, 11\].

```text
+------------------------------------+------------------------------------------+
|  DAIRY SATHI - NAVIGATION DRAWER   |                                          |
|  [Width: 280px Mobile / 320px Tab] |   DIMMED BACKDROP (50% Black Overlay)    |
+------------------------------------+                                          |
| [X] Close Drawer                   |   Tap anywhere on backdrop or swipe      |
+------------------------------------+   left to dismiss drawer                 |
| [  PHOTO /   ]  Gokul Dairy Farm   |                                          |
| [ 80x80 Avtr ]  Vijay Choudhari    |                                          |
|                 Anand, Gujarat     |                                          |
| [ ✏️ Edit Farm Profile ]           |                                          |
+------------------------------------+                                          |
| --- PRIMARY SHORTCUTS ------------ |                                          |
| [ 🏠 ] Dashboard                   |                                          |
| [ 🐮 ] Animals Management    [¹²⁵] |                                          |
+------------------------------------+                                          |
| --- DATA MANAGEMENT (ACCORDIONS) - |                                          |
| [▼] [ ❤️ ] Breeding Records        |                                          |
|     |-- Heat Tracking              |                                          |
|     |-- Artificial Insemination    |                                          |
|     |-- Pregnancy Records (PD)     |                                          |
|     \-- Calving Register           |                                          |
| [►] [ 💉 ] Health & Veterinary     |                                          |
| [►] [ 🥛 ] Milk & Production       |                                          |
| [►] [ 💰 ] Financial Records       |                                          |
| [►] [ 📊 ] Reports & Analytics     |                                          |
+------------------------------------+                                          |
| --- SYSTEM & CONFIGURATION ------- |                                          |
| [►] [ ⚙️ ] Settings & Preferences   |                                          |
| [►] [ ❓ ] Help & Knowledge Base    |                                          |
+------------------------------------+                                          |
| --- STICKY FOOTER (LEGAL & APP) -- |                                          |
| Dairy Sathi v11.4 (schema_v3.2.0)  |                                          |
| [ Terms of Service ] [ Privacy ]   |                                          |
| [ 🚪 LOGOUT (Confirmation Req.) ]  |                                          |
+------------------------------------+------------------------------------------+
|<---------- 280px / 320px --------->|<----------- Remaining Viewport --------->|
```

---

#### Layout Structure & Sectional Breakdown

- **Backdrop & Dismissal Mechanics:**
  - The right side renders a semi-transparent black overlay (`opacity: 0.50`)\[cite: 11\].
  - The drawer can be dismissed by tapping the top `[X]` button, tapping anywhere on the darkened backdrop, swiping left across the drawer area, or pressing the hardware/Android system back button\[cite: 5, 27\].
- **Sticky Farm Profile Header (Non-Collapsible):**
  - **Farm Avatar:** 80×80px rounded-corner image or species-themed placeholder icon\[cite: 5, 27\].
  - **Farm Metadata:** Farm Name in 18px bold text, Owner Name in 14px subtle text, and geographical location (Village, District, State)\[cite: 2, 5, 27\].
  - **Direct Action:** Integrated `[Edit Farm Profile]` touch chip routing directly to the Farm Setup form\[cite: 2, 5, 27\].
- **Main Navigation Body (Scrollable Accordions):**
  - **Direct Primary Targets:** One-tap destinations for `Dashboard` and `Animals Management` (featuring real-time herd count and active alert badges)\[cite: 5, 13, 31\].
  - **Collapsible Groups (Accordion System):**
    - `Breeding Records`: Sub-links for Heat Tracking, Artificial Insemination, Pregnancy Records, and Calving Register\[cite: 12, 31\].
    - `Health & Veterinary`: Sub-links for Vaccinations, Deworming, Dehorning, and Medical Treatments\[cite: 19, 31\].
    - `Milk & Production`: Sub-links for Bi-Monthly Milk Records and Production Analytics\[cite: 19, 31\].
    - `Financial Records`: Sub-links for Transactions and Profit/Loss Reports\[cite: 19, 31\].
    - `Reports & Analytics`: Sub-links for Herd Summary, Veterinary Reports, and Financial Reports\[cite: 19, 31\].
    - `Settings`: Grouped quick access to Farm Preferences, Language Selection, and Offline Backup/Restore\[cite: 8, 31\].
    - `Help & Support`: User Guide, FAQs, Contact Support, and EVP Knowledge Base\[cite: 8, 31, 36\].
  - **Interaction Memory:** The drawer preserves its scroll position and the open/closed state of each accordion section throughout the active user session\[cite: 1, 5\].
- **Fixed Footer Area:**
  - Displays the client-side semantic version string (`v11.4.6`) and database schema index (`schema_v3.2.0`)\[cite: 5, 19, 28\].
  - Compact links for Privacy Policy and Terms of Service\[cite: 1, 8, 31\].
  - Full-width `[Logout]` button triggering a safety confirmation dialog to prevent accidental offline session termination\[cite: 1, 8, 31\].

---

Would you like to refine any of these drawer items or touch parameters, or should we move on to the next component: **Component 3: Fixed Bottom Navigation Bar (56px Height)**\[cite: 2, 4\]?

**Timestamp**: 2026-10-10 08:02:32

**User**: Please place close drawer cross appropriately.

**Gemini**:

### Component 2: Hamburger Navigation Drawer (Slide-In Drawer) — Updated Wireframe

The close button (`[ ✕ ]`) is placed in the **top-right corner of the drawer container**, adhering to standard mobile navigation ergonomics and the specification guidelines\[cite: 2, 4, 14\]. This keeps it easily reachable with the thumb while maintaining a dedicated 44×44px (up to 60dp) touch area separated from the profile metadata\[cite: 2, 7\].

```text
+------------------------------------+------------------------------------------+
|  DAIRY SATHI               [ ✕ ]   |                                          |
|  Menu                       Close  |   DIMMED BACKDROP (50% Black Overlay)    |
+------------------------------------+                                          |
| [  PHOTO /   ]  Gokul Dairy Farm   |   Tap anywhere on backdrop, swipe        |
| [ 80x80 Avtr ]  Vijay Choudhari    |   left, or press Android back button     |
|                 Anand, Gujarat     |   to dismiss drawer                      |
| [ ✏️ Edit Farm Profile ]           |                                          |
+------------------------------------+                                          |
| --- PRIMARY SHORTCUTS ------------ |                                          |
| [ 🏠 ] Dashboard                   |                                          |
| [ 🐮 ] Animals Management    [¹²⁵] |                                          |
+------------------------------------+                                          |
| --- DATA MANAGEMENT (ACCORDIONS) - |                                          |
| [▼] [ ❤️ ] Breeding Records        |                                          |
|     |-- Heat Tracking              |                                          |
|     |-- Artificial Insemination    |                                          |
|     |-- Pregnancy Records (PD)     |                                          |
|     \-- Calving Register           |                                          |
| [►] [ 💉 ] Health & Veterinary     |                                          |
| [►] [ 🥛 ] Milk & Production       |                                          |
| [►] [ 💰 ] Financial Records       |                                          |
| [►] [ 📊 ] Reports & Analytics     |                                          |
+------------------------------------+                                          |
| --- SYSTEM & CONFIGURATION ------- |                                          |
| [►] [ ⚙️ ] Settings & Preferences   |                                          |
| [►] [ ❓ ] Help & Support           |                                          |
+------------------------------------+                                          |
| --- STICKY FOOTER (LEGAL & APP) -- |                                          |
| Dairy Sathi v11.4 (schema_v3.2.0)  |                                          |
| [ Terms of Service ] [ Privacy ]   |                                          |
| [ 🚪 LOGOUT (Confirmation Req.) ]  |                                          |
+------------------------------------+------------------------------------------+
|<--- 280px (Mobile) / 320px (Tab) ->|<----------- Remaining Viewport --------->|
```

---

#### Placement & Interaction Specifications

- **Top-Right Positioning:** The close target (`[ ✕ ]`) is anchored in the upper-right corner of the drawer header row, aligning with the right margin of the sliding panel\[cite: 2, 4, 14\].
- **Touch Target & Padding:** The button provides a minimum touch boundary of `44px × 44px` (expandable up to `60dp × 60dp` in Field-First accessibility mode) to prevent mis-taps against the profile text or farm avatar below\[cite: 2, 7\].
- **Dismissal Methods:**
  1. Tapping the top-right `[ ✕ ]` icon\[cite: 2, 10\].
  2. Tapping anywhere on the 50% opacity darkened backdrop\[cite: 1, 2\].
  3. Swiping left across the drawer surface\[cite: 1\].
  4. Pressing the hardware or Android system back button\[cite: 2, 10\].

---

Does this close button placement work for you, or would you like any adjustments before we proceed to **Component 3: Fixed Bottom Navigation Bar (56px Height)**\[cite: 1, 4\]?

**Timestamp**: 2026-10-10 08:03:43

**User**: Please show all navigation links expanded.

**Gemini**:

### Component 2: Hamburger Navigation Drawer (Fully Expanded View)

This wireframe illustrates the Hamburger Navigation Drawer (280px mobile / 320px tablet width) with all menu accordions and sub-navigation links fully expanded\[cite: 1, 7, 10\]. Every clickable destination is rendered with a minimum 48px vertical touch target for gloved operation\[cite: 10, 17\].

```text
+------------------------------------+------------------------------------------+
|  DAIRY SATHI               [ ✕ ]   |                                          |
|  Menu                       Close  |   DIMMED BACKDROP (50% Black Overlay)    |
+------------------------------------+                                          |
| [  PHOTO /   ]  Gokul Dairy Farm   |   Tap anywhere on backdrop, swipe        |
| [ 80x80 Avtr ]  Vijay Choudhari    |   left, or press Android back button     |
|                 Anand, Gujarat     |   to dismiss drawer                      |
| [ ✏️ Edit Farm Profile ]           |                                          |
+------------------------------------+                                          |
| --- PRIMARY SHORTCUTS ------------ |                                          |
| [ 🏠 ] Dashboard                   |                                          |
| [ 🐮 ] Animals Management    [¹²⁵] |                                          |
+------------------------------------+                                          |
| --- DATA MANAGEMENT (ALL OPEN) --- |                                          |
| [▼] [ ❤️ ] Breeding Records        |                                          |
|     |-- [🔥] Heat Tracking         |                                          |
|     |-- [💉] Insemination (AI)     |                                          |
|     |-- [🔍] Pregnancy Records (PD)|                                          |
|     \-- [👶] Calving Register      |                                          |
|                                    |                                          |
| [▼] [ 🏥 ] Health & Veterinary     |                                          |
|     |-- [💉] Vaccination Records   |                                          |
|     |-- [💊] Deworming Records     |                                          |
|     |-- [✂️] Dehorning (Cows only) |                                          |
|     \-- [🩺] Treatment & Sickness  |                                          |
|                                    |                                          |
| [▼] [ 🥛 ] Milk Production         |                                          |
|     |-- [📋] Milk Records (Bi-mo)  |                                          |
|     \-- [📈] Production Analytics  |                                          |
|                                    |                                          |
| [▼] [ 💰 ] Financial Records       |                                          |
|     |-- [📑] All Transactions      |                                          |
|     \-- [📊] Financial Reports     |                                          |
|                                    |                                          |
| [▼] [ 📊 ] Reports & Analytics     |                                          |
|     |-- [📋] Farm Overview Report  |                                          |
|     |-- [❤️] Breeding Reports      |                                          |
|     |-- [🩺] Health Reports        |                                          |
|     \-- [🏆] Herd Performance      |                                          |
|                                    |                                          |
| [▼] [ 📚 ] Knowledge & Practices   |                                          |
|     |-- [📖] Breeding Guide        |                                          |
|     |-- [🛡️] Health Management    |                                          |
|     |-- [🌾] Nutrition Tips        |                                          |
|     \-- [⭐] Best Practices        |                                          |
|                                    |                                          |
| [▼] [ ⚙️ ] Settings & Preferences   |                                          |
|     |-- [🏡] Farm Profile          |                                          |
|     |-- [🔔] Alert Preferences     |                                          |
|     |-- [🌐] Language & Display    |                                          |
|     |-- [💾] Backup & Restore      |                                          |
|     |-- [⚡] Quick Actions Config  |                                          |
|     |-- [📝] Default Values        |                                          |
|     |-- [🗄️] Data Management       |                                          |
|     |-- [🤖] AI Features           |                                          |
|     |-- [📱] Dashboard Preferences |                                          |
|     \-- [🗃️] Dismissed Alerts      |                                          |
|                                    |                                          |
| [▼] [ ❓ ] Help & Support           |                                          |
|     |-- [📘] User Guide (Offline)  |                                          |
|     |-- [🎥] Video Tutorials (Fut) |                                          |
|     |-- [❔] FAQ                   |                                          |
|     |-- [🤖] AI Assistant          |                                          |
|     |-- [📞] Contact Support       |                                          |
|     |-- [🐛] Report Bug            |                                          |
|     \-- [💡] Feature Request       |                                          |
+------------------------------------+                                          |
| --- STICKY FOOTER (LEGAL & APP) -- |                                          |
| Dairy Sathi v11.4.6 (schema_v3.2.0)|                                          |
| [ About App ]                      |                                          |
| [ Terms of Service ] [ Privacy ]   |                                          |
| [ 🚪 LOGOUT (Confirmation Req.) ]  |                                          |
+------------------------------------+------------------------------------------+
|<--- 280px (Mobile) / 320px (Tab) ->|<----------- Remaining Viewport --------->|
```

---

#### Expanded Section Inventory & Target Routes

- **Non-Collapsible Profile Header:**
  - **Farm Avatar & Meta:** 80×80px photo badge, Farm Name, Owner Name, and District/State location\[cite: 1, 7\].
  - **Edit Farm Profile:** Direct route to `/settings/farm-profile`\[cite: 1, 17\].
- **Primary Navigation:**
  - **Dashboard (**`/dashboard`**):** Target to main dashboard hub\[cite: 11, 15, 17\].
  - **Animals Management (**`/animals`**):** Active herd list with badge counter showing animals requiring attention\[cite: 11, 15, 17\].
- **Breeding Records (**`/breeding/*`**):**
  - **Heat Tracking:** Heat observation log and return cycle predictions (`/breeding/heat`)\[cite: 7, 11, 15\].
  - **Insemination (AI):** AI service log and technician/bull records (`/breeding/ai`)\[cite: 7, 11, 15\].
  - **Pregnancy Records (PD):** Pregnancy diagnosis verification records (`/breeding/pregnancy`)\[cite: 7, 11, 15\].
  - **Calving Register:** Calving history and dam-offspring links (`/breeding/calving`)\[cite: 7, 11, 15\].
- **Health & Veterinary (**`/health/*`**):**
  - **Vaccination Records:** Scheduled doses and batch history (`/health/vaccinations`)\[cite: 7, 11, 15\].
  - **Deworming Records:** Internal parasite treatment logs (`/health/deworming`)\[cite: 7, 11, 15\].
  - **Dehorning Records:** Restricted to cow calves under 16 weeks (`/health/dehorning`)\[cite: 7, 11, 12, 15\].
  - **Treatment & Sickness:** Medical issue logs and withdrawal locks (`/health/treatments`)\[cite: 7, 11, 15\].
- **Milk Production (**`/milk/*`**):**
  - **Milk Records:** Bi-monthly farm-level Sold-First production logs (`/milk/records`)\[cite: 7, 11, 15\].
  - **Production Analytics:** Production trend curves and yield charts (`/milk/analytics`)\[cite: 11, 15, 31\].
- **Financial Records (**`/finance/*`**):**
  - **All Transactions:** Combined income and expense ledger (`/finance/transactions`)\[cite: 11, 15, 31\].
  - **Financial Reports:** Cash flow, P&L, and animal profitability (`/finance/reports`)\[cite: 11, 15, 31\].
- **Reports & Analytics (**`/reports/*`**):**
  - **Farm Overview Report:** Comprehensive herd productivity digest (`/reports/overview`)\[cite: 11, 15, 31\].
  - **Breeding Reports:** Conception rate and calving interval analysis (`/reports/breeding`)\[cite: 1\].
  - **Health Reports:** Vaccination compliance and sickness frequency (`/reports/health`)\[cite: 1, 11, 15\].
  - **Herd Performance:** Detailed operational metrics and yield ranks (`/reports/performance`)\[cite: 1, 31\].
- **Knowledge & Practices (**`/knowledge/*`**):**
  - **Breeding Guide:** Regional breeding rules and heat detection indicators (`/knowledge/breeding`)\[cite: 1, 3\].
  - **Health Management:** Common symptoms and seasonal disease protocols (`/knowledge/health`)\[cite: 1, 3\].
  - **Nutrition Tips:** Fodder formulation and feeding ratios (`/knowledge/nutrition`)\[cite: 1, 3\].
  - **Best Practices:** Ethnoveterinary practices (EVP) and barn hygiene standards (`/knowledge/best-practices`)\[cite: 1, 3\].
- **Settings & Preferences (**`/settings/*`**):**
  - **Farm Profile:** Owner name, farm name, and location settings (`/settings/profile`)\[cite: 1, 3\].
  - **Alert Preferences:** Alert lead-time thresholds and notification toggles (`/settings/alerts`)\[cite: 1, 3\].
  - **Language & Display:** Gujarati, Hindi, and English toggle plus theme mode (`/settings/display`)\[cite: 1, 3, 10\].
  - **Backup & Restore:** IndexedDB export, JSON downloads, and Google Drive sync (`/settings/backup`)\[cite: 1, 3, 10\].
  - **Quick Actions Config:** Reorder and hide/show FAB menu options (`/settings/quick-actions`)\[cite: 1, 3, 26\].
  - **Default Values:** Pre-populated values for milk rates, feed costs, and breeds (`/settings/defaults`)\[cite: 1, 3\].
  - **Data Management:** Cache cleanup, local DB audit, and storage stats (`/settings/data`)\[cite: 1, 3, 26\].
  - **AI Features:** Gemini API configuration and context controls (`/settings/ai`)\[cite: 3, 4\].
  - **Dashboard Preferences:** Section reordering and card visibility toggles (`/settings/dashboard`)\[cite: 3, 13, 19\].
  - **Dismissed Alerts Archive:** History of acknowledged/snoozed notifications (`/settings/dismissed-alerts`)\[cite: 3, 4\].
- **Help & Support (**`/help/*`**):**
  - **User Guide (Offline):** Fully cached offline documentation manual (`/help/guide`)\[cite: 1, 3, 26\].
  - **Video Tutorials:** Future video guides playlist links (`/help/videos`)\[cite: 1, 3, 15\].
  - **FAQ:** Frequently asked dairy management questions (`/help/faq`)\[cite: 1, 3, 15\].
  - **AI Assistant:** Direct launcher for the conversational assistant (`/ai/chat`)\[cite: 1, 3, 12\].
  - **Contact Support:** Support email and direct assistance options (`/help/contact`)\[cite: 1, 3, 15\].
  - **Report Bug:** Diagnostic logger with auto-attached client errors (`/help/report-bug`)\[cite: 1, 3, 20\].
  - **Feature Request:** Farmer feedback and idea submission form (`/help/feature-request`)\[cite: 1, 3, 20\].
- **Sticky Footer:**
  - Displays semantic release versions (`v11.4.6`) and IndexedDB schema version (`schema_v3.2.0`)\[cite: 10, 17, 31, 32\].
  - Legal links: About App (`/about`), Terms of Service (`/terms`), and Privacy Policy (`/privacy`)\[cite: 1, 3, 7, 8\].
  - **Logout:** Destructive button protected by confirmation modal to prevent accidental offline logout\[cite: 1, 6, 7\].

---

Would you like to adjust any sub-links or icon assignments before we proceed to **Component 3: Fixed Bottom Navigation Bar (56px Height)**\[cite: 1, 5, 10\]?

**Timestamp**: 2026-10-10 13:06:48

**User**: Let's brainstorm, Component 3: Fixed Bottom Navigation Bar (56px Height)

**Gemini**:

### Component 3: Fixed Bottom Navigation Bar (56px Height)

The Bottom Navigation Bar serves as the primary navigation anchor across the application, pinned at `z-index: 100` to the bottom of the viewport with a fixed height of 56px plus device safe-area insets\[cite: 1, 2, 20\]. It divides the screen into five equal-width touch targets (minimum 64px–72px width on mobile), ensuring gloved-hand thumb access and zero-latency switching between core operational domains\[cite: 1, 8, 20\].

---

#### 1. ASCII Art Wireframe & Layout Architecture

```text
+-------------------------------------------------------------------------------+
|                      CONTENT SCROLL AREA (Page Body)                          |
|                                                                               |
|                                                            +---------------+  |
|                                                            |    ( + )      |  |
|                                                            |  FAB (56/64)  |  |
|                                                            +---------------+  |
|                                                                    |          |
|<------------------------ 16px Clearance Buffer -------------------->| 16px     |
+-------------------------------------------------------------------------------+
|  1px Gray-200 Border Top / Upward Elevation Shadow (z-index: 100)             |
+---------------+---------------+---------------+---------------+---------------+
|    [ 🏠 ]     |   [ 🐮 (3) ]  |   [ 📅 (5) ]  |    [ 💰 ]     |    [ 🤖 ]     |
|   **Home**    |    Animals    |    Events     |    Finance    |      AI       |
|  (Active Tab) |  Alert Badge  |  Task Badge   |   Standard    |   Assistant   |
+---------------+---------------+---------------+---------------+---------------+
| <--- 20% ---> | <--- 20% ---> | <--- 20% ---> | <--- 20% ---> | <--- 20% ---> |
| <-------------------------- Fixed 56px Touch Height ------------------------> |
+-------------------------------------------------------------------------------+
|               DEVICE SAFE AREA INSET (env(safe-area-inset-bottom))            |
+-------------------------------------------------------------------------------+
```

---

#### 2. Tab State Details & Active Variations

```text
       ACTIVE STATE (e.g., Home)             INACTIVE WITH BADGE (e.g., Animals)
       +-----------------------+             +-----------------------+
       |         +---+         |             |       +---+ (3)       |
       |         | ■ |         |             |       | □ | Red Badge |
       |         +---+         |             |       +---+           |
       |       **Home**        |             |        Animals        |
       |   (Primary Blue-600)  |             |      (Gray-500)       |
       |   (Bold 12sp Text)    |             |   (Regular 12sp Text) |
       +-----------------------+             +-----------------------+
```

---

#### 3. Tab Inventory & Target Mapping

| Position | Tab Label | Icon Visual | Target Route | Dynamic Badge Logic |
| --- | --- | --- | --- | --- |
| **Tab 1** | **Home** | `🏠` House (Filled when active, Outline when inactive)\[cite: 5, 20\] | `/dashboard`\[cite: 8, 20\] | None\[cite: 23, 26\]. Default landing view on launch\[cite: 10, 13\]. |
| **Tab 2** | **Animals** | `🐮` Cow Silhouette (Filled when active, Outline when inactive)\[cite: 5, 20\] | `/animals`\[cite: 20, 26\] | **Red circular pill badge (**`top-right` **of icon):** Displays count of animals with active/overdue biological alerts\[cite: 5, 13, 20\]. |
| **Tab 3** | **Events** | `📅` Calendar Sheet (Filled when active, Outline when inactive)\[cite: 5, 20, 26\] | `/events` or `/activities/all`\[cite: 20, 22\] | **Orange/Blue badge:** Displays count of today's scheduled tasks, treatments, and insemination checks\[cite: 5, 13, 23\]. |
| **Tab 4** | **Finance** | `💰` Rupee / Currency (Filled when active, Outline when inactive)\[cite: 5, 20, 27\] | `/finance`\[cite: 7, 20, 26\] | None (or green dot during ledger sync reconciliations)\[cite: 20, 26\]. |
| **Tab 5** | **AI** | `🤖` Robot / Chat bubble (Filled when active, Outline when inactive)\[cite: 4, 20, 26\] | `/ai/chat`\[cite: 6, 20, 26\] | Subtle pulse glow when offline diagnostic summaries or batch milk predictions complete\[cite: 27\]. |

---

#### 4. Interaction, Ergonomics & Structural Rules

- **Geometry & Sizing:** Fixed height of **56px** stretching 100% viewport width\[cite: 1, 2, 20\]. The bottom edge incorporates `padding-bottom: env(safe-area-inset-bottom)` to lift icons and labels above iOS Home Indicators and Android system navigation bars\[cite: 2, 20\].
- **Touch Targets (Gloved Hands):** On a 360px wide budget viewport, each tab occupies exactly 72px width × 56px height, exceeding the minimum 48×48px accessible touch target guideline\[cite: 1, 8\].
- **Active Visual Styling:**
  - Filled vector icon rendered in **Primary Blue (**`#2563EB`**)**\[cite: 2, 8, 20\].
  - Tab title label rendered in 12sp bold typography\[cite: 8, 20\].
  - Optional subtle primary-tinted background highlight pill around the active tab to reinforce selection\[cite: 8, 13\].
- **Inactive Visual Styling:**
  - Outlined vector icon rendered in **Cool Gray (**`#6B7280`**)**\[cite: 8, 20\].
  - Tab title label rendered in 12sp regular typography\[cite: 8, 20\].
- **Tactile Feedback:**
  - Tapping a tab triggers a subtle scale-down transition (`transform: scale(0.95)` for 100ms) paired with a 10ms light haptic pulse via the Vibration API (`navigator.vibrate(10)`)\[cite: 8, 13\].
- **Coordination with the Floating Action Button (FAB):**
  - The FAB floats at `bottom: 72px` and `right: 16px`\[cite: 1, 2, 20\].
  - This guarantees an exact **16px non-interactive vertical buffer** above the 56px bottom bar, preventing mis-taps between the FAB and Tab 5 (AI) or Tab 4 (Finance)\[cite: 1, 8, 20\].
- **Real-Time Badge Engine:** Badges reflect live local IndexedDB updates without full page reloads\[cite: 1, 11\]. When a farmer resolves an alert (e.g., marks a vaccination as done), the badge count decrements immediately and disappears completely when zero\[cite: 11\].
- **Accessibility (WCAG 2.1 AA):**
  - Container marked with semantic `role="navigation"` and `aria-label="Main Navigation"`\[cite: 7, 20\].
  - Active tab receives `aria-current="page"`\[cite: 20\].
  - Badged items include screen reader announcements (e.g., `aria-label="Animals, 3 active alerts"`)\[cite: 8, 11\].

---

Would you like to make any adjustments to this bottom navigation layout, or should we move on to **Component 4: Context-Aware Floating Action Button (FAB & Sizing Standards)**\[cite: 1, 8, 20\]?

**Timestamp**: 2026-10-10 13:11:22

**User**: Move on to Component 4: Context-Aware Floating Action Button (FAB & Sizing Standards).

**Gemini**:

### Component 4: Context-Aware Floating Action Button (FAB & Sizing Standards)

The Context-Aware Floating Action Button (FAB) serves as the primary initiation point for high-frequency data entry, floating at `z-index: 99` above the main scroll content\[cite: 7, 8, 9\]. It utilizes an automated context-detection engine to predict user intent based on the active screen route while maintaining strict thumb-zone clearance above the fixed bottom navigation bar\[cite: 7, 9, 10\].

---

#### 1. Spatial Positioning & Ergonomics Clearance Wireframe

```text
+-------------------------------------------------------------------------------+
| SCROLLABLE CONTENT VIEWPORT AREA                                              |
|                                                                               |
| [LEFT-HANDED MODE]                                       [DEFAULT RIGHT-HAND] |
|   (Configurable)                                                              |
|                                                                               |
|   +---------------+                                     +---------------+     |
|   |   (  +  )     |                                     |   (  +  )     |     |
|   | 56dp / 64dp   |                                     | 56dp / 64dp   |     |
|   +---------------+                                     +---------------+     |
|           |                                                     |             |
|<-- 16px ->|                                                     |<--- 16px -->|
|           |<----------------- 16px Vertical Buffer ------------>|             |
|           |                   (Clearance Zone)                  |             |
+-------------------------------------------------------------------------------+
| FIXED BOTTOM NAVIGATION BAR (Height: 56px, z-index: 100)                      |
| [ 🏠 Home ]   [ 🐮 Animals ]   [ 📅 Events ]   [ 💰 Finance ]   [ 🤖 AI ]     |
+-------------------------------------------------------------------------------+
| DEVICE SAFE AREA INSET (env(safe-area-inset-bottom))                          |
+-------------------------------------------------------------------------------+
```

---

#### 2. Visual Anatomy & Context Icon Morphing

The FAB maintains a circular profile (border-radius 50%) with a Primary Blue (`#2563EB` / `#3B82F6`) background, casting a prominent 6dp shadow tinted with the primary hue in standard conditions, which transitions to a 1px solid border in high-glare Sunlight Mode\[cite: 1, 7, 9, 27\]. When routes change, the icon executes a 200ms rotation transition without unmounting\[cite: 2, 9\].

```text
       STANDARD (56px)               LARGE ACCESSIBILITY (64px)
     +-----------------+                 +-----------------+
    /     24px Icon     \               /     28px Icon     \
   |         [+]         |             |        [ + ]        |
    \    6dp Shadow     /               \    6dp Shadow     /
     +-----------------+                 +-----------------+
     <----- 56dp ------>                 <----- 64dp ------>

                   CONTEXT-AWARE ICON MORPH EXAMPLES (24px SVG)
  [ + ]          [ +🐮 ]          [ 🔥 ]          [ 💉 ]          [ ₹ ]
 Dashboard      Animal List    Heat Register    AI / Vaccine     Finance
(/dashboard)     (/animals)    (/breeding/heat)  (/health/*)    (/finance)
```

---

#### 3. Gesture Engine & Dual Interaction States

```text
          SINGLE TAP (< 500ms)                     LONG PRESS (1+ Second)
     (Triggers Context Direct Form)             (Global Override Super-Key)
         +-----------------+                       +-----------------+
        /    Scale 0.95x    \                     /    Scale 1.05x    \
       |         [+]         |                   |      (  +  )      |
        \    Ripple Anim    /                     \   [⚡ 50ms Haptic]/
         +-----------------+                       +-----------------+
                 |                                          |
                 v                                          v
      Opens Specific Data Entry Form             Opens Full 12-Item Grid Overlay
     (e.g., "Add Vaccination" Directly)          (Quick Actions Hub from Anywhere)
```

---

#### 4. Context-Aware Functional Logic Matrix

The internal state machine inspects the router pathname and switches the visual glyph and touch handler instantly\[cite: 9, 38\]:

| Active Route Path | Screen Context | FAB Icon Visual | Single Tap Action (< 500ms) | Long Press Action (> 1s) |
| --- | --- | --- | --- | --- |
| `/dashboard` | Dashboard (Home) | **Plus (**`+`**)**\[cite: 2, 9\] | Opens 12-item Quick Actions Menu\[cite: 2, 9\] | Opens 12-item Quick Actions Menu\[cite: 9\] |
| `/animals` | Herd Master List | **Plus + Cow (**`+🐮`**)**\[cite: 3, 9\] | Opens **Add New Animal** Form directly\[cite: 2, 9\] | Forces Quick Actions Grid Overlay\[cite: 3, 9\] |
| `/animals/:id` | Animal Profile View | **Three Dots (**`⋮` **/** `⋯`**)**\[cite: 15, 18, 24\] | Opens contextual actions for that animal\[cite: 15, 18\] | Forces Quick Actions Grid Overlay\[cite: 9, 18\] |
| `/breeding/heat` | Heat Register List | **Flame (**`🔥`**)**\[cite: 2, 9\] | Opens **Add Heat Record** Form\[cite: 2, 9\] | Forces Quick Actions Grid Overlay\[cite: 9\] |
| `/breeding/ai` | Insemination (AI) | **Syringe (**`💉`**)**\[cite: 2, 9\] | Opens **Add AI Record** Form\[cite: 2, 9\] | Forces Quick Actions Grid Overlay\[cite: 9\] |
| `/breeding/calving` | Calving Register | **Calf (**`🐄`**)**\[cite: 11, 18\] | Opens **Add Calving Record** Form\[cite: 11, 18\] | Forces Quick Actions Grid Overlay\[cite: 9, 11\] |
| `/health/vaccinations` | Vaccination Logs | **Syringe w/ Drop (**`💉`**)**\[cite: 11\] | Opens **Add Vaccination** Form directly\[cite: 6, 11\] | Forces Quick Actions Grid Overlay\[cite: 6, 11\] |
| `/health/deworming` | Deworming Register | **Pill (**`💊`**)**\[cite: 11, 18\] | Opens **Add Deworming** Form\[cite: 11, 18\] | Forces Quick Actions Grid Overlay\[cite: 9, 11\] |
| `/health/dehorning` | Dehorning Register | **Scissors / Horn (**`✂️`**)**\[cite: 8, 11\] | Opens **Add Dehorning** Form\[cite: 8, 11\] | Forces Quick Actions Grid Overlay\[cite: 9, 11\] |
| `/health/treatments` | Treatment Records | **Medical Cross (**`🏥`**)**\[cite: 11, 18\] | Opens **Add Health/Sickness** Form\[cite: 11, 18\] | Forces Quick Actions Grid Overlay\[cite: 9, 11\] |
| `/milk/records` | Bi-Monthly Milk | **Milk Bottle (**`🥛`**)**\[cite: 2, 9\] | Opens **Record Milk Production** Form\[cite: 2, 9\] | Forces Quick Actions Grid Overlay\[cite: 9\] |
| `/finance/*` | Finance Ledger | **Rupee (**`₹`**)**\[cite: 2, 9\] | Opens **Add Transaction** Form\[cite: 2, 9\] | Forces Quick Actions Grid Overlay\[cite: 9\] |
| `/reports/*` | Reports & Stats | **Plus (**`+`**)**\[cite: 2\] | Opens Quick Actions Menu (Non-contextual)\[cite: 2\] | Forces Quick Actions Grid Overlay\[cite: 9\] |
| `/settings/*` | Configuration | *Hidden* (`display: none`)\[cite: 2\] | None (FAB is disabled/hidden on settings)\[cite: 2\] | None\[cite: 2\] |

---

#### 5. Configuration & Accessibility Specifications

- **Physical Positioning:** Anchored at `bottom: 72px` and `right: 16px` by default\[cite: 2, 9\]. The 72px bottom offset leaves an exact **16px non-interactive safety buffer** above the 56px bottom navigation bar to avoid accidental tab triggers\[cite: 2, 9, 10\].
- **Left-Handed Ergonomics:** Configurable via `Settings > Dashboard Preferences > FAB Settings` to toggle horizontal placement from `right: 16px` to `left: 16px`\[cite: 2, 3, 9\].
- **Size Toggles:**
  - **Standard:** `56px × 56px` circular hit area\[cite: 2, 9\].
  - **Large (Field-First Accessibility):** `64px × 64px` circular hit area with an expanded `28px` icon to support gloved operations\[cite: 2, 9, 10\].
- **Context Awareness Override:** Users can toggle `Context Awareness` to **OFF** in settings, locking the FAB to a static `+` icon that consistently opens the 12-item overlay across every view\[cite: 2, 3, 9\].
- **Haptic Engine:** Delivers an immediate light pulse on tap and a dedicated **50ms medium vibration pulse** when the long-press 1-second threshold is reached\[cite: 2, 3, 9, 10\].
- **Accessibility (WCAG AA):**
  - Provides a dynamic localized `aria-label` based on active context (e.g., Gujarati: "નવું પ્રાણી ઉમેરો", English: "Add New Animal")\[cite: 9, 10\].
  - Maintains focus-trap coordination when opening forms or the 12-item overlay\[cite: 9\].
  - Keyboard navigation allows triggering the single tap via `Enter` and the long-press override via `Shift + Enter`\[cite: 9\].

---

Would you like to adjust any part of this FAB specification, or shall we proceed to **Component 5: Quick Actions Overlay Menu (12-Tile Grid)**\[cite: 1, 2, 9\]?

**Timestamp**: 2026-10-10 13:58:35

**User**: Now let's brainstorm fab overlay menu which open after touching fab button on dashboard or long press fab button on any screen.

**Gemini**:

### Component 5: Quick Actions Overlay Menu (12-Tile Grid)

The Quick Actions Overlay Menu is a modal sheet triggered either by a single tap on the FAB from the Dashboard or by a 1-second long-press on the FAB from any screen in the app\[cite: 1, 9\]. It displays a centered grid container resting on a 60% opacity darkened backdrop with background blur, providing instant access to the 12 primary data-entry workflows\[cite: 1, 9, 12\].

---

#### 1. Mobile Wireframe: 3-Column × 4-Row Grid Layout

```text
+-------------------------------------------------------------------------------+
|                      BLURRED SCREEN BACKGROUND                                |
|                 (60% Opacity Dark Backdrop - #00000099)                       |
|                                                                               |
|   +-----------------------------------------------------------------------+   |
|   |  QUICK ACTIONS                                                [ ✕ ]   |   |
|   |  Tap any action to continue                                   Close   |   |
|   +-----------------------------------------------------------------------+   |
|   |                                                                       |   |
|   |   +-------------+       +-------------+       +-------------+         |   |
|   |   |     🔥      |       |     💉      |       |     🐄      |         |   |
|   |   | Record Heat |       |   Add AI    |       | Record Calf |         |   |
|   |   +-------------+       +-------------+       +-------------+         |   |
|   |      (80px Ht)                                                        |   |
|   |   +-------------+       +-------------+       +-------------+         |   |
|   |   |     💊      |       |     💉      |       |     ✂️      |         |   |
|   |   |  Deworming  |       | Vaccination |       |  Dehorning  |         |   |
|   |   +-------------+       +-------------+       +-------------+         |   |
|   |                                                                       |   |
|   |   +-------------+       +-------------+       +-------------+         |   |
|   |   |     🏥      |       |     ➕🐮    |       |     💰      |         |   |
|   |   | Health Rec  |       | Add Animal  |       | Add Income  |         |   |
|   |   +-------------+       +-------------+       +-------------+         |   |
|   |                                                                       |   |
|   |   +-------------+       +-------------+       +-------------+         |   |
|   |   |     💸      |       |     🥛      |       |    🥛🐮     |         |   |
|   |   | Add Expense |       | Farm Milk   |       | Indiv Milk  |         |   |
|   |   +-------------+       +-------------+       +-------------+         |   |
|   |                                                                       |   |
|   +-----------------------------------------------------------------------+   |
|   |   [ ⚙️ Customize Menu ]     •     Long-press FAB for this menu anytime |   |
|   +-----------------------------------------------------------------------+   |
|                                                                               |
|            Tap backdrop outside or swipe down to dismiss                      |
+-------------------------------------------------------------------------------+
```

---

#### 2. Tablet / Large Screen Variant: 4-Column × 3-Row Grid Layout

```text
+-------------------------------------------------------------------------------+
|   +-----------------------------------------------------------------------+   |
|   |  QUICK ACTIONS                                                [ ✕ ]   |   |
|   |  Tap any action to continue                                   Close   |   |
|   +-----------------------------------------------------------------------+   |
|   |                                                                       |   |
|   |   +-----------+   +-----------+   +-----------+   +-----------+       |   |
|   |   |    🔥     |   |    💉     |   |    🐄     |   |    💊     |       |   |
|   |   |Record Heat|   |  Add AI   |   |Record Calf|   | Deworming |       |   |
|   |   +-----------+   +-----------+   +-----------+   +-----------+       |   |
|   |                                                                       |   |
|   |   +-----------+   +-----------+   +-----------+   +-----------+       |   |
|   |   |    💉     |   |    ✂️     |   |    🏥     |   |   ➕🐮    |       |   |
|   |   |Vaccination|   | Dehorning |   |Health Rec |   |Add Animal |       |   |
|   |   +-----------+   +-----------+   +-----------+   +-----------+       |   |
|   |                                                                       |   |
|   |   +-----------+   +-----------+   +-----------+   +-----------+       |   |
|   |   |    💰     |   |    💸     |   |    🥛     |   |   🥛🐮    |       |   |
|   |   |Add Income |   |Add Expense|   | Farm Milk |   |Indiv Milk |       |   |
|   |   +-----------+   +-----------+   +-----------+   +-----------+       |   |
|   |                                                                       |   |
|   +-----------------------------------------------------------------------+   |
|   |   [ ⚙️ Customize Menu ]     •     Long-press FAB for this menu anytime |   |
|   +-----------------------------------------------------------------------+   |
+-------------------------------------------------------------------------------+
```

---

#### 3. Single Action Card Anatomy & Hit Target

Each card functions as a self-contained tactile button designed to prevent mis-clicks when using gloved or damp hands in field conditions\[cite: 1, 16\]:

```text
       +-------------------------------+
       |                               |
       |             32px              |
       |            [ 🔥 ]             |   <-- High-contrast Category Icon
       |                               |
       |          Record Heat          |   <-- 14px Medium Centered Label
       |                               |
       +-------------------------------+
       <----------- 80px+ ------------->
       (Height: 80px | Spacing: 8px gap)
```

- **Default State:** Clean white background (`#FFFFFF`), subtle border (`1px solid #E5E7EB`), and `8px` rounded corners (`rounded-xl`)\[cite: 1, 9, 25\].
- **Active / Pressed State:** Scales down to `0.95x`, background turns light primary blue tint (`#EFF6FF`), border switches to 1px Primary Blue (`#2563EB`), and triggers a 10ms haptic feedback pulse\[cite: 1, 6, 8, 9\].

---

#### 4. The 12 Default Actions & Destination Mapping

| Slot | Action Label | Icon Glyph | Primary Function & Target Destination | Pre-fill Behavior |
| --- | --- | --- | --- | --- |
| **01** | **Record Heat** | `🔥` | Opens Heat Register form (`/breeding/heat/new`)\[cite: 12\] | Shows animal selector\[cite: 3\] |
| **02** | **Add Insemination** | `💉` | Opens Artificial Insemination form (`/breeding/ai/new`)\[cite: 12\] | Shows technician & bull selectors |
| **03** | **Record Calving** | `🐄` | Opens Calving Registration form (`/breeding/calving/new`)\[cite: 12\] | Filters to confirmed pregnant dams |
| **04** | **Add Deworming** | `💊` | Opens Parasite Control form (`/health/deworming/new`)\[cite: 12\] | Defaults to herd batch mode |
| **05** | **Add Vaccination** | `💉` | Opens Immunization form (`/health/vaccinations/new`)\[cite: 12\] | Pre-selects pending/scheduled vaccine |
| **06** | **Record Dehorning** | `✂️` | Opens Dehorning form (`/health/dehorning/new`)\[cite: 12\] | Constrained strictly to eligible calves\[cite: 13\] |
| **07** | **Add Health Record** | `🏥` | Opens Sickness/Treatment form (`/health/treatments/new`)\[cite: 12\] | Pre-populates symptom checklist |
| **08** | **Add New Animal** | `➕🐮` | Opens Animal Master Creation form (`/animals/new`)\[cite: 12\] | Blank intake form\[cite: 12\] |
| **09** | **Add Income** | `💰` | Opens Ledger Transaction form (`/finance/new?type=income`)\[cite: 12\] | Radio pre-locked to "Income"\[cite: 12\] |
| **10** | **Add Expense** | `💸` | Opens Ledger Transaction form (`/finance/new?type=expense`)\[cite: 12\] | Radio pre-locked to "Expense"\[cite: 12\] |
| **11** | **Add Milk Production** | `🥛` | Opens Farm-Level Milk log (`/milk/records/new`)\[cite: 5, 12\] | Anchors Sold-First bi-monthly inputs |
| **12** | **Add Individual Milk** | `🥛🐮` | Opens Individual Cow Milk form (`/milk/individual/new`)\[cite: 5, 12\] | Visible only if enabled in Settings\[cite: 5, 12\] |

---

#### 5. Layout Specifications, Ergonomics & Motion

- **Overlay Container:**
  - Width: Maximum `90%` of screen width on mobile (or fixed `440px` on tablet)\[cite: 1, 3, 9, 20\].
  - Position: Centered horizontally and vertically within viewport\[cite: 1, 3, 9\].
  - Padding: Uniform `16px` all around the grid\[cite: 1, 3, 9\].
  - Elevation: High modal shadow (`0 20px 25px -5px rgba(0, 0, 0, 0.3)`) with `16px` border-radius\[cite: 1, 3, 9\].
- **Dismissal Interactions:**
  1. Tapping the upper-right `[ ✕ ]` close icon (minimum 44×44px touch boundary)\[cite: 1, 3, 9, 25\].
  2. Tapping anywhere on the 60% darkened backdrop outside the container card\[cite: 1, 3, 9\].
  3. Dragging / swiping down directly on the menu card\[cite: 1, 3, 8, 12\].
  4. Pressing the hardware back button (Android PWA back stack integration)\[cite: 1, 3, 4, 12\].
  5. Pressing the `Escape` key on tablets/hardware keyboards\[cite: 11, 12, 13\].
- **Motion & Entrance:**
  - Scales up smoothly from `0.9x` to `1.0x` paired with a backdrop fade-in (`200ms`, `cubic-bezier(0.16, 1, 0.3, 1)`)\[cite: 8, 16\].
- **Direct Settings Integration:**
  - The footer link `[ ⚙️ Customize Menu ]` routes straight to `Settings > Quick Actions Customization` (`/settings/quick-actions`), allowing users to hide unneeded actions or drag-and-drop tiles to change grid priorities (with a system-enforced minimum of 3 visible actions)\[cite: 1, 3, 9, 19\].
- **Accessibility (WCAG AA):**
  - Focus is trapped within the overlay container while open\[cite: 9\].
  - Fully readable by screen readers using `role="dialog"` and `aria-label="Quick Actions Menu"`\[cite: 9\].

---

Would you like to customize any slot in this grid, or shall we proceed to **Component 6: Breadcrumb Navigation Strip**?

**Timestamp**: 2026-10-10 14:31:46

**User**: Now let's brainstorm ASCII art wireframe layout and user experience of Component 6: Breadcrumb Navigation Strip

**Gemini**:

### Component 6: Breadcrumb Navigation Strip

The Breadcrumb Navigation Strip maintains operational context across nested farm records, multi-generational lineage trees, and diagnostic activity logs without consuming excessive vertical screen real estate\[cite: 1, 2, 9\].

In accordance with the "Field-First" design system, it adapts between two form factors: a condensed inline path embedded within the Universal Fixed Header on compact mobile viewports, and an interactive, horizontally navigable strip on wider screens or deep-hierarchy flows\[cite: 1, 3, 31\].

---

### 1. ASCII Art Wireframe Layouts

#### Variant A: Mobile Header Integrated Breadcrumb (<640px)

On standard mobile devices, the breadcrumb trail is anchored directly alongside the Back Arrow button in the header's left zone, providing upstream orientation while keeping the bottom of the screen clear\[cite: 1, 2, 33\].

```text
+-------------------------------------------------------------------------------+
| [ ← ]   Animals  ›  Ganga (GJ-101)             [⚡]  [ 🔍 ]  [ ✨ ]  [🔔 ³]  [ ⋮ ] |
|  Back   Parent      Active Entity             Sync  Search  AI-Ctx Alerts  More   |
+-------------------------------------------------------------------------------+
| <--- 60dp --->|<--- Scroll/Wrap Title Area --->|<------- 60dp Targets ------->|
| <------------------------- Fixed Height: 60px ------------------------------> |
```

---

#### Variant B: Dedicated Mobile Sub-Header Strip (Deep Drilldowns / Lineage)

When drilling into multi-generational pedigree trees or deep veterinary histories, a dedicated 40px sub-header strip sits directly below the Fixed Header, featuring momentum-based horizontal scrolling so long animal IDs are never truncated\[cite: 2, 21, 33\].

```text
+-------------------------------------------------------------------------------+
| [ ← ]   Vaccination History                    [⚡]  [ 🔍 ]  [ ✨ ]  [🔔 ³]  [ ⋮ ] |
+-------------------------------------------------------------------------------+
| (Fade) [ 🏠 Home ]  ›  [ 🐮 Animals ]  ›  [ Ganga ]  ›  **FMD Dose 2** (Fade) |
+-------------------------------------------------------------------------------+
| <-- 8px -->|<-- 44px Min Tap Target per Segment -->| 8px |<--- 40px Height -->|
```

---

#### Variant C: Tablet & Desktop Expanded Clickable Trail (≥640px / 1024px)

On tablets and desktops, the breadcrumb expands into a distinct, high-contrast banner with fully separated interactive pill buttons and hover states\[cite: 1, 25, 31\].

```text
+---------------------------------------------------------------------------------------------+
|  BREADCRUMB WAYFINDING TRAIL                                              [ 📋 Copy Path ]  |
+---------------------------------------------------------------------------------------------+
|                                                                                             |
|   +----------+       +-------------+       +-------------------+       +----------------+   |
|   |  🏠 Home |   ›   |  🐮 Animals |   ›   |  Ganga (GJ-101)   |   ›   |  Dam: Radha ᴳ² |   |
|   +----------+       +-------------+       +-------------------+       +----------------+   |
|    Root Node          Primary List          Subject Profile             Pedigree Ancestor   |
|   (Interactive)      (Interactive)         (Interactive)               (Current Focus)      |
|                                                                                             |
+---------------------------------------------------------------------------------------------+
| <------------------------------- Container Height: 48px ----------------------------------> |
```

---

#### Variant D: RTL-Flipped Breadcrumb (Urdu & Regional Script Readiness)

Using CSS logical properties (`margin-inline-start`, `:dir(rtl)`), directional chevrons auto-mirror horizontally (`‹` instead of `›`) to maintain proper chronological order from right to left\[cite: 2, 30\].

```text
+-------------------------------------------------------------------------------+
| [ ⋮ ]  [🔔 ³]  [ ✨ ]  [ 🔍 ]  [⚡]             (GJ-101) ગંગા  ‹  પ્રાણીઓ   [ → ] |
| More  Alerts   AI    Search  Sync             Active Focus      Parent     Back   |
+-------------------------------------------------------------------------------+
| <------- 60dp Targets ------->|<--- Context Title Flow (RTL) --->|<-- 60dp -->|
```

---

### 2. Hierarchy & Usage Scenarios Matrix

The breadcrumb trail dynamically reflects the route stack managed by React Router and session history\[cite: 1, 3, 9\]:

| Scenario / Workflow | Breadcrumb Trail Format | Visual Example | Action on Tap Previous Segment |
| --- | --- | --- | --- |
| **Animal Profile**\[cite: 1, 3\] | `Animals > [Name]`\[cite: 1, 3\] | `Animals › Ganga`\[cite: 1, 3\] | Navigates back to the unfiltered herd list (`/animals`) preserving scroll position\[cite: 1, 9\]. |
| **Pedigree / Lineage Traversal**\[cite: 1\] | `Animals > [Child] > Dam: [Mother]`\[cite: 1, 9\] | `Animals › Ganga › Dam: Radha`\[cite: 1, 9\] | Returns directly to Ganga's profile without re-querying the database\[cite: 1, 9\]. |
| **Offspring Navigation**\[cite: 1\] | `Animals > [Parent] > Offspring > [Child]`\[cite: 1\] | `Animals › Ganga › Offspring › Calf-01`\[cite: 1\] | Returns to the maternal profile\[cite: 1\]. |
| **Sub-Module History**\[cite: 1\] | `[Name] > [Sub-Module] > [Detail]`\[cite: 1\] | `Ganga › Health History › Deworming`\[cite: 1\] | Steps up one tier to the combined health timeline\[cite: 1, 33\]. |
| **Financial Ledger Drilldown**\[cite: 1\] | `Finance > Transactions > [Invoice ID]` | `Finance › All Ledgers › Rec #1042` | Re-opens the filtered financial ledger view\[cite: 2, 21\]. |
| **Alert Direct Link**\[cite: 1, 4\] | `Alerts > [Category] > [Animal]` | `Alerts › Breeding Alerts › Nandini` | Routes back to the prioritized alert inbox\[cite: 1, 4\]. |

---

### 3. Anatomical Breakdown of Breadcrumb Segments

```text
       INACTIVE / PARENT SEGMENT                    CURRENT ACTIVE LEAF NODE
       +-----------------------+                    +-----------------------+
       |   [ 🐮 Animals ]      |       ›            |   **Ganga (GJ-101)**  |
       |  (Gray-500 #6B7280)   |   Separator        |  (Gray-900 #111827)   |
       |  (14px Regular Weight)|  (Gray-400 SVG)    |  (14px Bold Weight)   |
       |  (44x44px Tap Target) |                    |  (Non-Clickable Text) |
       +-----------------------+                    +-----------------------+
```

- **Parent Segments:** Clickable links styled in neutral Gray-500 (`#6B7280`), transitioning to Primary Blue (`#2563EB`) on hover/touch\[cite: 2, 9, 31\]. Each segment has a minimum touch footprint of 44×44px\[cite: 1, 4\].
- **Separator Glyph:** Right chevron (`›` / `lucide:chevron-right`) rendered with a 2px stroke width and 8px horizontal padding\[cite: 1, 4, 31\].
- **Leaf Node (Current Position):** Semi-bold or bold typography in Gray-900 (`#111827`) in Sunlight Mode\[cite: 38\]. It has `aria-current="page"` and does not trigger page reloads when tapped\[cite: 2, 3\].

---

### 4. User Experience, Ergonomics & Interaction Rules

- **Anti-Truncation Standard:** Animal names and official government tag numbers (e.g., `GJ-101-9821`) must **never be truncated with an ellipsis (**`...`**)**\[cite: 2\]. If a path exceeds the screen width:
  - On mobile headers, the title text wraps cleanly or slides smoothly via touch gestures\[cite: 2, 31\].
  - On sub-header strips, horizontal momentum scrolling is enabled with fade-out mask edges indicating hidden overflow items\[cite: 21, 31\].
- **Gloved-Hand Touch Ergonomics:** In dedicated strip mode, each path segment enforces an 8px non-interactive safety buffer between adjacent links, preventing accidental multi-level jump mis-taps\[cite: 1, 2\].
- **Single-Tap Back Synchronization:** Tapping the universal Back Arrow (`[ ← ]`) in the header always reverses exactly one step along the breadcrumb path\[cite: 1, 3\].
- **State & Filter Preservation:** Clicking upstream links (e.g., jumping from `Dam: Radha` back to `Animals`) retains previous filters, search keywords, and scroll position via `sessionStorage`\[cite: 1, 3, 9\].
- **Accessibility (WCAG 2.1 AA / Screen Readers):**
  - The strip is contained in a `<nav aria-label="Breadcrumb">` landmark\[cite: 2, 3\].
  - Rendered as an ordered list (`<ol>`) with `role="list"`\[cite: 2\].
  - Visual separators use `aria-hidden="true"` to prevent screen readers from reading out each chevron symbol\[cite: 2, 24\].

**Timestamp**: 2026-10-10 14:34:44

**User**: Please keep variant b and c and remove variant a.

**Gemini**:

### Component 6: Breadcrumb Navigation Strip

The Breadcrumb Navigation Strip is decoupled from the top app bar title and implemented as a dedicated contextual wayfinding surface across all screen sizes, preserving complete entity names and registration tags without visual truncation\[cite: 1, 2, 13\].

---

### 1. ASCII Art Wireframe Layouts

#### Variant 1: Dedicated Mobile Sub-Header Strip (<640px)

On mobile viewports, the breadcrumb sits immediately below the 60px Fixed Header as a dedicated 40px sub-navigation bar\[cite: 1, 13\]. It features smooth horizontal momentum scrolling with visual edge fades, ensuring deep lineages remain fully accessible even on narrow devices\[cite: 5, 25\].

```text
+-------------------------------------------------------------------------------+
| [ ← ]   Vaccination History                    [⚡]  [ 🔍 ]  [ ✨ ]  [🔔 ³]  [ ⋮ ] |
| Back    Screen Title / Counter                Sync  Search  AI-Ctx Alerts  More   |
+-------------------------------------------------------------------------------+
| (Fade) [ 🏠 Home ]  ›  [ 🐮 Animals ]  ›  [ Ganga ]  ›  **FMD Dose 2** (Fade) |
+-------------------------------------------------------------------------------+
| < 8px >|<------- 44px Min Interactive Touch Target per Segment ------->|< 8px >|
| <--------------------------- Container Height: 40px ------------------------> |
```

```text
                  OVERFLOW SCROLL & MOMENTUM DRAG INTERACTION
       +-----------------------------------------------------------------+
... ›  |  [ 🐮 Animals ]  |   ›   |  [ Ganga (GJ-101) ]  |   ›   | **Radha** |  ...
       +-----------------------------------------------------------------+
       <---- Drag / Swipe Horizontally (Preserves Full Tag Identity) ---->
```

---

#### Variant 2: Tablet & Desktop Expanded Clickable Trail (≥640px / 1024px)

On larger viewports, the breadcrumb expands into a distinct 48px structured banner utilizing modular interactive pill segments with explicit hover states, direct parent jumping, and quick pathway actions\[cite: 1, 9, 12\].

```text
+---------------------------------------------------------------------------------------------+
|  BREADCRUMB WAYFINDING TRAIL                                              [ 📋 Copy Path ]  |
+---------------------------------------------------------------------------------------------+
|                                                                                             |
|   +----------+       +-------------+       +-------------------+       +----------------+   |
|   |  🏠 Home |   ›   |  🐮 Animals |   ›   |  Ganga (GJ-101)   |   ›   |  Dam: Radha ᴳ² |   |
|   +----------+       +-------------+       +-------------------+       +----------------+   |
|    Root Node          Primary List          Subject Profile             Pedigree Ancestor   |
|   (Interactive)      (Interactive)         (Interactive)               (Current Focus)      |
|                                                                                             |
+---------------------------------------------------------------------------------------------+
| <------------------------------- Container Height: 48px ----------------------------------> |
```

---

#### RTL Directional Mirroring (Urdu & Regional Script Readiness)

When switching to right-to-left scripts via the `:dir(rtl)` attribute, the strip layout and directional chevron dividers auto-mirror horizontally (`‹` instead of `›`) without breaking segment spacing or interaction mechanics\[cite: 1, 13, 30\].

```text
+-------------------------------------------------------------------------------+
| (Fade) **(GJ-101) ગંગા**  ‹  [ ગાયો / ભેંસો ]  ‹  [ 🏠 હોમ ]           (Fade) |
+-------------------------------------------------------------------------------+
| <----------------------- Flow Direction: Right to Left ---------------------> |
```

---

### 2. Segment Anatomy & Touch States

Each breadcrumb step is constructed as an independent hit target meeting the field-first minimum standard of 44×44px (with 60dp preferred in Field Mode)\[cite: 1, 2, 12\]:

```text
       INTERACTIVE PARENT NODE                       ACTIVE FOCUS (LEAF NODE)
       +-----------------------+                    +-----------------------+
       |   [ 🐮 Animals ]      |       ›            |   **Ganga (GJ-101)**  |
       |  (Gray-600 #4B5563)   |   Separator        |  (Gray-900 #111827)   |
       |  (14px Regular Weight)|  (Gray-400 SVG)    |  (14px Bold Weight)   |
       |  (44x44px Tap Target) |                    |  (Non-Clickable Text) |
       +-----------------------+                    +-----------------------+
```

- **Parent Node (Interactive):** Neutral gray styling (`#4B5563`) that transitions to Primary Blue (`#2563EB`) on tap or desktop hover\[cite: 1, 9, 11\]. Provides tactile confirmation with a 10ms haptic tap feedback\[cite: 1, 3, 4\].
- **Separator Glyph:** Forward-pointing chevron (`›` / `lucide:chevron-right`) rendered at 16px with 8px horizontal clearance, strictly set to `aria-hidden="true"` so screen readers bypass decorative punctuation\[cite: 1, 3, 8\].
- **Current Focus / Leaf Node:** Rendered in Bold 14sp Gray-900 (`#111827`) in standard mode, ensuring a minimum 7:1 contrast ratio against the light surface\[cite: 1, 2\]. Marked with `aria-current="page"` and disabled from self-reloading clicks\[cite: 1, 8, 13\].

---

### 3. Usage Scenarios & Hierarchy Resolution

The breadcrumb trail dynamically reconstructs its route hierarchy from router parameters and session memory\[cite: 1, 3, 13\]:

| Scenario / Workflow | Breadcrumb Trail Layout | Visual Representation | Target Action on Tap |
| --- | --- | --- | --- |
| **Animal Profile**\[cite: 1, 26\] | `Animals > [Entity]`\[cite: 1, 26\] | `Animals › Ganga (GJ-101)`\[cite: 1, 26\] | Navigates back to the master herd list (`/animals`) while restoring prior scroll position\[cite: 1, 3, 13\]. |
| **Lineage / Pedigree**\[cite: 1, 3\] | `Animals > [Child] > Dam: [Parent]`\[cite: 1, 3\] | `Animals › Ganga › Dam: Radha`\[cite: 1, 3\] | Returns directly to Ganga's profile without re-fetching from IndexedDB\[cite: 1, 3\]. |
| **Offspring Drilldown**\[cite: 1, 3\] | `Animals > [Dam] > Offspring > [Calf]`\[cite: 1, 3\] | `Animals › Radha › Offspring › Ganga`\[cite: 1, 3\] | Navigates upward one generation to the mother's record\[cite: 1, 3\]. |
| **Sub-Module Log**\[cite: 1, 3\] | `[Entity] > Health > [Treatment]`\[cite: 1, 3\] | `Ganga › Health History › Mastitis`\[cite: 1, 3\] | Ascends to the animal's aggregated medical timeline\[cite: 1, 3\]. |
| **Financial Ledger**\[cite: 1, 5\] | `Finance > Transactions > [Record]`\[cite: 5\] | `Finance › All Ledgers › Slip #402`\[cite: 5\] | Opens the financial transactions list with existing filters intact\[cite: 3, 5, 22\]. |
| **Alert Action Deep Link**\[cite: 1, 4\] | `Alerts > [Category] > [Subject]` | `Alerts › Breeding Alerts › Nandini` | Returns to the central alert triage list\[cite: 1, 4\]. |

---

### 4. Field-First UX & Interaction Rules

- **Zero-Truncation Policy:** Full animal names, lineage prefixes, and official government ear-tag identifiers (e.g., `GJ-101-9821`) are never cut off with an ellipsis (`...`)\[cite: 1, 2\]. On narrow viewports, the strip relies entirely on horizontal momentum sliding to maintain readability\[cite: 5, 25\].
- **Gloved-Hand Separation:** Adjacent interactive links maintain a minimum of 8px horizontal spacing to prevent accidental touches when operating devices with wet hands or work gloves\[cite: 1, 2, 11\].
- **History & Filter Preservation:** Tapping an upstream breadcrumb segment returns the user to that list view with previous search keywords, active filter chips, and scroll coordinates preserved from `sessionStorage`\[cite: 1, 13, 22\].
- **Hardware Back Synchronization:** Tapping the universal Back Arrow (`[ ← ]`) in the Fixed Header steps backward through the breadcrumb hierarchy sequentially\[cite: 1, 2, 13\].

**Timestamp**: 2026-10-10 14:36:53

**User**: I didn't want any RTL Directional Mirroring (Urdu & Regional Script Readiness) variant in my app. Please remember this.

**Gemini**: Understood. All RTL mirroring, bidirectional layouts, and Urdu readiness variants are permanently excluded from Dairy Sathi\[cite: 2, 29\]. The app operates strictly in Left-to-Right (LTR) across its supported languages (Gujarati, Hindi, and English)\[cite: 1, 29\].

Here is the brainstorming and ASCII art wireframe layout for the next component:

---

### Component 7: Smart Text & Numeric Inputs ("Field-First" Form Controls)

Smart Text and Numeric Inputs are engineered for outdoor field conditions, high-glare sunlight, and one-handed thumb entry while wearing work gloves\[cite: 1, 6\]. They prioritize high contrast, large touch targets (minimum 48px height), inline measurement units, and tactile error highlighting\[cite: 1, 4, 18\].

---

#### 1. ASCII Art Wireframe Layouts

##### Variant A: Standard Text Input (with Floating Label & Clear Trigger)

```text
+-------------------------------------------------------------------------------+
|  Animal Name / ઓળખ નામ                                                        | <-- Floating Label (12sp)
| +---------------------------------------------------------------------------+ |
| |  Ganga                                                            [ ✕ ]   | | <-- 48px Min Input Box
| +---------------------------------------------------------------------------+ |
|  Enter familiar name used on farm                                             | <-- Helper Text (12sp Neutral)
+-------------------------------------------------------------------------------+
```

##### Variant B: Numeric Input with Locked Inline Unit & Number Pad Trigger

```text
+-------------------------------------------------------------------------------+
|  Current Weight / વજન                                                         |
| +---------------------------------------------------------------------------+ |
| |  [ ⚖️ ]  385.50                                                    |  kg    | | <-- Monospace / Roboto Mono
| +---------------------------------------------------------------------------+ |
|  inputmode="decimal" • strictly numbers and one decimal                       |
+-------------------------------------------------------------------------------+
```

##### Variant C: Currency Input (Indian Rupee Formatting)

```text
+-------------------------------------------------------------------------------+
|  Purchase Price / ખરીદ કિંમત                                                  |
| +---------------------------------------------------------------------------+ |
| |  ₹  |  45,000                                                     [ ✕ ]   | | <-- Indian Numbering System
| +---------------------------------------------------------------------------+ |
|  Forty-five thousand rupees                                                   | <-- Dynamic Words Confirmation
+-------------------------------------------------------------------------------+
```

##### Variant D: Validation Error State (High Sunlight Visibility)

```text
+-------------------------------------------------------------------------------+
|  Official Ear Tag Number / કાનનો ટેગ નંબર *                                    |
| +---------------------------------------------------------------------------+ |
| |  GJ-101-                                                          [ ⚠️ ]   | | <-- 2px Solid Red-600 Border
| +---------------------------------------------------------------------------+ |
|  [ ! ] Tag number must follow format: GJ-XXX-XXXX (Min 8 chars)              | <-- Red-600 Error Text
+-------------------------------------------------------------------------------+
```

---

#### 2. Input States Anatomy

```text
       DEFAULT STATE                             FOCUSED STATE (FIELD-FIRST)
+---------------------------+             +-----------------------------------------+
| Tag Number                |             | Tag Number                              |
| +-----------------------+ |             | +=====================================+ |
| | GJ-101-2024           | |             | | GJ-101-2024                       | | | <-- Blinking Cursor
| +-----------------------+ |             | +=====================================+ |
| 1px Neutral Border        |             | 2px Solid Primary Blue Ring (#2563EB)   |
+---------------------------+             +-----------------------------------------+

       DISABLED / READ-ONLY                       DIRTY / FILLED (WITH CLEAR)
+---------------------------+             +-----------------------------------------+
| Registration Date         |             | Sire / પિતા                             |
| +-----------------------+ |             | +-------------------------------------+ |
| | 12/04/2026      [ 🔒 ] | |             | | Bull-Amul-98                  [ ✕ ] | | <-- One-Tap Erase
| +-----------------------+ |             | +-------------------------------------+ |
| Muted Gray Background     |             | Clear icon with 44x44px touch target    |
+---------------------------+             +-----------------------------------------+
```

---

#### 3. Field-First Interaction & Validation Rules

- **Touch & Geometry Standards:**
  - Minimum input container height is **48px** (up to 56px for high-frequency numeric inputs)\[cite: 4, 6\].
  - Padding is set to a comfortable 12px vertical × 16px horizontal to prevent missed taps when using thumbs or soiled hands\[cite: 1, 4\].
  - The clear `[ ✕ ]` action provides an expanded 44×44px interactive hit area\[cite: 1, 3, 6\].
- **Mobile Keyboard Routing (**`inputmode`**):**
  - **Numeric & Volumes (Milk, Weight, Feed):** Triggers `inputmode="decimal"` to surface the native decimal numpad immediately without requiring symbol switching\[cite: 18, 23\].
  - **Tags & IDs:** Triggers `inputmode="text"` with `autocapitalize="characters"` for standardized tag prefixes (e.g., `GJ-`, `IN-`).
  - **Currency:** Triggers `inputmode="numeric"` with client-side formatting applying Indian comma separation (`₹1,25,000` rather than `125,000`)\[cite: 2, 3, 4\].
- **Data Typography:**
  - All numbers, decimals, and currency values render strictly in **Roboto Mono** to ensure legible tabular spacing and clear decimal alignment\[cite: 4, 6\].
  - Text entries default to **Noto Sans Gujarati** or **Inter** depending on the active script\[cite: 4, 6\].
- **Outdoor Sunlight Contrast:**
  - Active focus is indicated by a **2px solid primary ring** (`#2563EB`) rather than subtle blurred drop shadows, ensuring distinct visibility in 100,000 lux outdoor sunlight\[cite: 4, 6\].
  - In early morning Night Vision Mode (4 AM – 6 AM), borders and focus rings switch to high-contrast monochrome red\[cite: 4, 6\].

---

Would you like to modify any element of these text and numeric inputs, or shall we move on to **Component 8: Anchor Sold-First Input Boxes**\[cite: 1, 29\]?

**Timestamp**: 2026-10-10 15:10:02

**User**: User experience and user workflow of Component 7: Smart Text & Numeric Inputs ("Field-First" Form Controls)

**Gemini**:

### 1. Field-First UX Foundations & Physical Ergonomics

Smart Text and Numeric Inputs in Dairy Sathi are engineered to operate in active agricultural conditions: direct noon glare (up to 100,000 lux), pitch-black milking sheds, and one-handed thumb interaction by farmers wearing work gloves or handling livestock\[cite: 1, 4, 6\].

- **The Gloved-Hand Touch Standard:**
  - **Input Container Height:** Minimum **48px vertical height** across all standard fields, scaling to **56px–60dp** for high-frequency numeric inputs to provide a forgiving hit target\[cite: 1, 2, 6\].
  - **Interactive Buffer Zones:** A mandatory **16dp non-interactive clearance buffer** separates adjacent vertical fields or embedded action icons (such as the clear `[✕]` or microphone triggers), preventing thumb mis-taps\[cite: 1, 2, 31\].
  - **Padding & Tap Boundaries:** Inset padding is set to **12px horizontal × 10px vertical**, preventing text from crowding border boundaries\[cite: 1, 5\].
- **Typographic Hierarchy & Glare Resistance:**
  - **Anti-Zoom Baseline:** All input typography uses a minimum base size of **16px** (`16sp`) to prevent mobile browsers (especially Safari on iOS) from triggering viewport auto-zoom upon field focus\[cite: 1, 5\].
  - **Font Specialization:** Text strings render in **Noto Sans Gujarati** (for native regional script) or **Inter** (for English/Hindi), while all numerical inputs (liters, fat percentages, cow IDs, currency) strictly render in **Roboto Mono** (`--font-data`)\[cite: 1, 5\]. Monospaced tabular figures ensure exact vertical decimal alignment during quick scans\[cite: 1, 5\].
  - **Zero-Truncation Policy:** Identification tags (e.g., `GJ-101-9842`) and names never use ellipsis (`...`) clipping; containers expand vertically to preserve full identity strings\[cite: 6\].
- **Environmental Theme Adaptation:**
  - **Sunlight Mode (6:00 AM – 8:00 PM):** Backgrounds render in pure white (`#FFFFFF`) with high-contrast text (`#111827`)\[cite: 1, 6\]. Light grey text (`#9CA3AF` or lighter) is forbidden because solar glare washes it out\[cite: 1, 6\]. Focus states bypass subtle shadows in favor of a crisp **1px solid Primary Blue border with a 2px solid Primary Light ring**\[cite: 1, 5\].
  - **Night Vision Mode (4:00 AM – 6:00 AM):** To preserve scotopic vision in dark barns, inputs transition to a monochromatic red-on-black palette, eliminating box shadows and relying on solid red boundary borders\[cite: 1, 5, 6\].

```text
    SUNLIGHT MODE FOCUS (7:1 Contrast)            NIGHT VISION MODE (4-6 AM)
+=========================================+  +-----------------------------------------+
| Tag Number                              |  | Tag Number                              |
| +=====================================+ |  | +-------------------------------------+ |
| | GJ-101-2026                       | | |  | | GJ-101-2026                       | | |
| +=====================================+ |  | +-------------------------------------+ |
| 2px Solid Primary Blue (#2563EB) Ring   |  | 2px Red Monochrome (#DC2626) Border     |
+=========================================+  +-----------------------------------------+
```

---

### 2. Dual-Mode Form Strategy (Quick vs. Detailed Entry)

To resolve the conflict between rapid capture in the barn and complete record-keeping, every smart input operates within a synchronized **Dual-Mode Entry Architecture** managed by React Hook Form\[cite: 1, 5, 6\]:

```text
           FORM TOP CONTROLLER: ENTRY MODE TOGGLE
+-------------------------------------------------------------------------------+
|    [ 🚀 Quick Entry (Default) ]    |    [ 📋 Detailed Entry ]                |
+-------------------------------------------------------------------------------+
```

- **🚀 Quick Entry Mode (Default Barn Workflow):**
  - **Filtered Scope:** Renders only the **3 to 5 mandatory fields** required to instantiate a valid database record (e.g., Date, Tag/Name, Sold Volume)\[cite: 1, 3, 6\]. All optional fields are removed from the DOM to eliminate decision fatigue\[cite: 1, 14\].
  - **Smart Default Population:** Background logic quietly populates hidden fields with standard operational defaults (e.g., acquisition method defaults to `"Unknown"`, payment status defaults to `"Completed"`, dates default to today)\[cite: 1, 3, 11\].
- **📋 Detailed Entry Mode (Evening Bookkeeping):**
  - **Full Exposure:** Unveils all secondary metadata fields (batch numbers, veterinary notes, weather conditions, purchase receipts, parentage tags)\[cite: 1, 3, 6\].
  - **Cross-Device Persistence:** The user's preferred toggle mode is stored in `user_preferences` and synced across devices, ensuring quick capture on phones in the field and detailed capture on tablets at home\[cite: 1, 8\].

---

### 3. Specialized Field Behaviors & Input Modalities

Smart inputs adapt their behavior dynamically depending on the data type they handle\[cite: 1, 5\]:

#### A. Smart Numeric & Currency Inputs

- **Automated Mobile Keypad Routing:** Numeric inputs automatically declare `inputmode="decimal"` or `inputmode="numeric"`, instantly bringing up the numerical keypad with a prominent decimal separator without requiring the user to switch keyboard layouts\[cite: 1, 3, 5\].
- **Locked Inline Units:** Units of measurement (`kg`, `L`, `₹`, `%`) are permanently embedded on the right or left edge of the input box as visual labels, preventing farmers from accidentally entering alphabetic units into numeric database columns\[cite: 1, 5\].
- **Indian Currency Formatting:** Financial amount fields format raw integers on the fly using the Indian numbering system (e.g., `45000` formats to `₹45,000`; `1250000` formats to `₹12,50,000`), accompanied by subtext displaying the figure written out in words to verify large amounts\[cite: 1, 11\].
- **Live Calculation Feedback:** In production forms, numeric inputs immediately recompute client-side formulas without page reloads (e.g., changing "Calf Milk" and "Home Milk" updates the "Total Day Yield" display in real time)\[cite: 1, 22\].

#### B. AI-Assisted Text Fields ("Suggest Name ✨")

- **Context-Aware Name Generation:** When adding a new animal or recording a calf, the Animal Name input includes an embedded "Suggest Name ✨" chip\[cite: 1\].
- **Online vs. Offline Routing:**
  - *Online:* Queries the Gemini API with animal context (Species, Gender, Calving Season, Festival period) to generate culturally relevant regional names (e.g., "Ganga", "Radha", "Nandini")\[cite: 1\].
  - *Offline Fallback:* Swaps the icon to "📱" and pulls from a pre-cached local database of 100 gender-filtered Gujarati names\[cite: 1\].

#### C. Embedded Voice Input ("Honest Voice UX")

- **Single-Field Transcription:** Text inputs (Notes, Treatment Descriptions) feature an embedded 24px microphone button\[cite: 6, 7\]. Tapping the mic binds speech recognition strictly to that specific active input\[cite: 7\].
- **Connectivity Transparency:** To avoid silent failures or incorrect transcriptions in regional dialects, the voice icon is disabled (greyed out with a diagonal slash) whenever the device is offline, showing an explanatory tooltip: *"Voice input requires internet to understand Gujarati accurately. Please type manually."*\[cite: 1, 3, 6\].

```text
       ONLINE VOICE READY                           OFFLINE HONEST UX
+------------------------------------+      +------------------------------------+
| Notes / નોંધ                       |      | Notes / નોંધ                       |
| +--------------------------------+ |      | +--------------------------------+ |
| | Check udder swelling    [ 🎙️ ] | |      | | Check udder swelling    [ 📵 ] | |
| +--------------------------------+ |      | +--------------------------------+ |
| Web Speech / Cloud ASR Active      |      | "Voice requires internet connection"
+------------------------------------+      +------------------------------------+
```

---

### 4. End-to-End User Interaction Workflow

```text
  [1. USER SELECTS FORM]
             │
             ▼
  [2. ENTRY MODE CHECK] ──► (Quick Entry loads 3-5 fields / Detailed loads all)
             │
             ▼
  [3. AUTO-FOCUS & ROUTING] ──► Sets 48px+ field focus; triggers `decimal` numpad
             │
             ▼
  [4. SMART PRE-FILL ASSIST]
             │──► If historical data exists: Displays light-gray ghost estimate
             │    (e.g., 7-day milk average); [✓ Quick Confirm] accepts it
             │──► If new entry: Suggests AI Name / Scan Receipt / SMS Paste
             │
             ▼
  [5. DATA TYPING & FORMATTING]
             │──► Real-time Roboto Mono formatting + Indian comma grouping
             │──► Inline unit locking (`kg`, `L`, `₹`)
             │──► Reactive math recalculation in linked summary cards
             │
             ▼
  [6. LOCAL AUTOSAVE] ──► Serializes draft to `localStorage` every 30 seconds
             │
             ▼
  [7. 4-LAYER VALIDATION AUDIT]
             │──► Passes? ──► Writes to local IndexedDB in <10ms (Zero Latency)
             │                Queues record into Sync Queue for background sync
             │
             └──► Fails?  ──► Enters Guided Error Recovery Workflow
```

- **Step 1: Session Initialization & Mode Selection:** The user taps a form trigger (via Contextual FAB or Quick Action)\[cite: 2, 5\]. The form checks `localStorage.form_mode_preference` to render either the Quick or Detailed view\[cite: 1, 8\].
- **Step 2: Field Selection & Keyboard Invocation:** Tapping an input container applies the 2px solid Primary Blue focus ring and raises the native decimal or text keyboard without layout shifts\[cite: 1, 2, 5\].
- **Step 3: Smart Pre-Fill & Confirmation:** For daily production or repeat logs, fields display the animal's 7-day algorithmic average in light gray ghost text\[cite: 2, 20\]. The farmer can tap a single checkmark button to "Quick Confirm" the value or tap into the field to overwrite it\[cite: 2, 20\].
- **Step 4: Continuous Draft Autosave:** Every 30 seconds, all uncommitted form fields are serialized to `localStorage`\[cite: 1, 5\]. If the device powers off or the user switches to a phone call, re-opening the form triggers a "Resume Draft?" prompt with all typed data intact\[cite: 1\].
- **Step 5: Zero-Latency Local Write:** Upon tapping the primary submit button, data is validated and written immediately into browser **IndexedDB** in milliseconds\[cite: 5\]. Control returns to the farmer instantly with a confirmation toast, while the background sync worker handles cloud transmission to Firebase\[cite: 5\].

---

### 5. 4-Layer Validation & Guided Error Recovery

Dairy Sathi utilizes a four-tier validation engine designed to assist farmers rather than blocking their work in the field\[cite: 1\]:

```text
              THE 4-LAYER VALIDATION ENGINE
┌────────────────────────────────────────────────────────┐
│ Layer 1: Schema Format (Zod / React Hook Form on Blur) │
├────────────────────────────────────────────────────────┤
│ Layer 2: Business Range Logic (0–2000L, Age vs Event)  │
├────────────────────────────────────────────────────────┤
│ Layer 3: Soft Anomaly Warnings (±30% Historical Drift) │
├────────────────────────────────────────────────────────┤
│ Layer 4: Cross-Device State Adjudication (Sync Queue)  │
└────────────────────────────────────────────────────────┘
```

1. **Layer 1: Structural Format Validation (On Blur):**
   - Executes as soon as the user taps out of a field\[cite: 5\].
   - Ensures non-empty required fields, correct string syntax (e.g., ear tag masks `GJ-XXX-XXXX`), and valid numerical characters\[cite: 1, 33\].
2. **Layer 2: Biological & Physical Bounds:**
   - Validates values against physical limits (e.g., single-milking volume between `0.1L` and `50.0L`; cow age at first calving $\ge 18\text{ months}$)\[cite: 20\].
3. **Layer 3: Anomaly & Outlier Warnings (Soft Intercepts):**
   - If a value passes absolute limits but deviates significantly from farm norms (such as an entered yield differing by $\pm 30\%$ **or more** from the cow's 7-day average, or calf milk exceeding expected biological consumption)\[cite: 22, 23\]:
   - Instead of rejecting the input, the system presents an informative **Verification Dialog**\[cite: 2, 22\]:

```text
+-------------------------------------------------------------------------------+
|  ⚠️ PLEASE VERIFY MILK ENTRY                                                  |
+-------------------------------------------------------------------------------+
|  You entered: 18.5 Liters                                                     |
|  Ganga's 7-day average is 10.2 Liters (+81% variation).                       |
|                                                                               |
|  [ ] Value is correct (Special lactation feed / peak day)                     |
|  [ ] Entered total day yield instead of morning shift                         |
+-------------------------------------------------------------------------------+
|  [ ✏️ Review Field ]                         [ ✓ Confirm Anyway (Primary) ]   |
+-------------------------------------------------------------------------------+
```

4. **Layer 4: Submit-Time Error Handling & Auto-Scroll:**
   - If validation fails on form submission, the button does not trigger unguided errors\[cite: 5\].
   - The page automatically scrolls to the first invalid field, brings it into focus, applies a **Red 500 border with a Red 200 focus ring**, and displays localized, plain-language error text beneath the field\[cite: 1, 5\].

**Timestamp**: 2026-10-10 15:13:32

**User**: Now let's discuss and brainstorm about ASCII art wireframe layout, user experience and user interaction workflow of Component 8: Anchor Sold-First Input Boxes.

**Gemini**:

### Component 8: Anchor Sold-First Input Boxes

The Anchor Sold-First Input Box is the operational anchor of the bi-monthly milk recording system (`/milk-records/add`)\[cite: 4, 9, 12\]. Instead of prompting farmers to guess their herd's unmeasured total production, the interface anchors data collection around verified sales extracted directly from dairy cooperative payment slips (such as Amul, Banas, or Dudhsagar)\[cite: 1, 6, 9\].

---

### 1. ASCII Art Wireframe Layouts

#### Variant A: Primary Input Box (Collapsed Slip Guide)

The default state features a light blue container (`#EFF6FF` / `#E3F2FD`) with a 2px solid primary blue border (`#2196F3` / `#2563EB`) that immediately distinguishes verified sales data from downstream estimations\[cite: 4, 6, 11, 19\].

```text
+-------------------------------------------------------------------------------+
| [📄] WHAT YOU SOLD TO DAIRY / COOPERATIVE                                     |
|      Check your payment slip or delivery receipt                              |
+-------------------------------------------------------------------------------+
|  [👁 View Example Payment Slip ▼]                                             | <-- Tap to expand
+-------------------------------------------------------------------------------+
|  Milk Sold to Dairy (Liters) *                                                | <-- Label (16sp)
| +---------------------------------------------------------------------------+ |
| | [🧾]  380.00                                                      |   L   | | <-- 18px Roboto Mono
| +---------------------------------------------------------------------------+ |
|  💡 This is your most accurate number - from your dairy payment record.      |
|     Enter it carefully.                                                       |
+-------------------------------------------------------------------------------+
|  REAL-TIME ALLOCATION TRACKER                                                 |
|  • Milk Sold: 380.00 L                                                        |
|  • Remaining to allocate: 0.00 L (Matches total sales)                        |
+-------------------------------------------------------------------------------+
```

---

#### Variant B: Expanded Educational Payment Slip Guide

When the user taps `[👁 View Example Payment Slip]`, an annotated wireframe representing an authentic cooperative slip slides open\[cite: 6, 19\]. Callout pointers guide low-literacy users directly to the "Milk Delivered" entry\[cite: 6, 19\].

```text
+-------------------------------------------------------------------------------+
| [📄] WHAT YOU SOLD TO DAIRY / COOPERATIVE                                     |
|      Check your payment slip or delivery receipt                              |
+-------------------------------------------------------------------------------+
|  [👁 Hide Example Payment Slip ▲]                                             |
|                                                                               |
|  +-------------------------------------------------------------------------+  |
|  |       BANASKANTHA DISTRICT CO-OPERATIVE MILK PRODUCERS UNION LTD        |  |
|  |       MEMBER PAYMENT ADVICE / દૂધ ભર્યાની પહોંચ                          |  |
|  +-------------------------------------------------------------------------+  |
|  | Period: 01/10/2026 to 15/10/2026       | Society Code: 1042             |  |
|  | Member ID: 1190 - Vijay Choudhari       | Shift: Morning/Evening         |  |
|  +-------------------------------------------------------------------------+  |
|  | METRIC                | VALUE           | NOTES                         |  |
|  +-----------------------+-----------------+-------------------------------+  |
|  | Milk Delivered (L)    | 380.00          | <==== [ENTER THIS NUMBER!]    |  |
|  | Fat Percentage        | 4.20 %          | Recorded by automated tester  |  |
|  | SNF Percentage        | 8.60 %          | Solids-Not-Fat benchmark      |  |
|  | Base Rate / Liter     | ₹ 45.50         | Applied cooperative tariff    |  |
|  +-----------------------+-----------------+-------------------------------+  |
|  | GROSS PAYABLE         | ₹ 17,290.00     | Transferred to Bank / Cash    |  |
|  | Payment Date          | 16/10/2026      | Direct NEFT Confirmation      |  |
|  +-------------------------------------------------------------------------+  |
|  Find the "Milk Delivered" line on your physical paper slip and copy it.      |
+-------------------------------------------------------------------------------+
|  Milk Sold to Dairy (Liters) *                                                |
| +---------------------------------------------------------------------------+ |
| | [🧾]  380.00                                                      |   L   | |
| +---------------------------------------------------------------------------+ |
|  💡 This is your most accurate number - from your dairy payment record.      |
+-------------------------------------------------------------------------------+
```

---

#### Variant C: Active Focused State & Dynamic Real-Time Math

When focused, the input highlights with a 2px solid primary blue border and triggers the mobile decimal numpad\[cite: 1, 6, 12\]. The real-time tracker recalculates values instantly with every keystroke\[cite: 6, 19\].

```text
+-------------------------------------------------------------------------------+
|  Milk Sold to Dairy (Liters) *                                                |
| +===========================================================================+ |
| | [🧾]  412.50|                                                     |   L   | | <-- Active Focus Ring
| +===========================================================================+ |
|  (Tap [✕] to clear)                                                           |
+-------------------------------------------------------------------------------+
|  CALCULATION RECONCILIATION BOX (Light Blue #E3F2FD | 1px Solid Blue Border)  |
|  +-------------------------------------------------------------------------+  |
|  | Confirmed Sold Anchor : 412.50 L                                        |  |
|  | Calf Feeding (Est)    : + 45.00 L  (3 calves x 15 days)                 |  |
|  | Home Consumption (Est): + 30.00 L  (2 L/day family use)                 |  |
|  | ----------------------------------------------------------------------- |  |
|  | DYNAMIC PRODUCTION    : 487.50 L  [🔒 Read-Only Production Total]       |  |
|  +-------------------------------------------------------------------------+  |
|  ✓ Updates dynamically on every keystroke without lag                         |
+-------------------------------------------------------------------------------+
```

---

### 2. Component Anatomical Specifications

- **Section Container Card:**
  - **Background:** Light blue tint (`#EFF6FF` in standard sunlight mode, `#E3F2FD` in legacy contrast)\[cite: 4, 6, 11, 19\].
  - **Border:** 2px solid Primary Blue (`#2196F3` / `#2563EB`) with a bold 4px left-border accent to emphasize that this is foundational anchor data\[cite: 4, 6, 11, 19\].
  - **Border Radius:** 12px rounded corners (`rounded-xl`)\[cite: 4, 8, 11, 19\].
  - **Header Layout:** 32px vector receipt/payment slip icon (`[📄]` / `[🧾]`) positioned alongside an 18sp bold title: `"What You Sold to Dairy/Cooperative"` and 14sp subtext: `"Check your payment slip or delivery receipt"`\[cite: 4, 6, 11, 19\].
- **Collapsible Example Slip Guide:**
  - **Trigger Target:** Accessible toggle pill (`[👁 View Example Payment Slip]`) with a minimum 44×44px touch area\[cite: 6, 8, 19\].
  - **Initial State:** Collapsed by default to avoid clutter for experienced farmers, while remaining instantly expandable for first-time or low-literacy users\[cite: 19\].
  - **Content:** Annotated layout showing Period, Member ID, Milk Delivered (highlighted with bold callout arrows: `← ENTER THIS`), Fat %, SNF %, Rate, and Total Amount\[cite: 1, 6, 19\].
- **Primary Input Control (**`milk_sold_liters`**):**
  - **Geometry:** Minimum 48px height, scaling to 56px in Field Mode to provide an accessible touch target for gloved or wet hands\[cite: 1, 6, 8, 10\].
  - **Typography:** Large 18sp font rendered in **Roboto Mono** to ensure crisp decimal legibility\[cite: 1, 6, 8, 12\].
  - **Input Mode:** Declares `inputmode="decimal"` to automatically invoke the native mobile decimal keypad without requiring alphabetical keyboard shifts\[cite: 1, 6, 12\].
  - **Inline Adornments:** Left-aligned receipt/currency glyph (`🧾`); permanently locked right-aligned unit pill (`L`)\[cite: 1, 6, 12\].
  - **Validation Constraints:** Strictly required (`> 0.00 L`), with a logical upper boundary of `2000.00 L` per 15-day period\[cite: 1, 4, 7, 12\].
- **Real-Time Dynamic Reconciliation Box:**
  - **Styling:** Nested card with an 8px border radius, 12px padding, and 1px solid blue border (`#2196F3`)\[cite: 6\].
  - **Behavior:** Updates values client-side on every keystroke with zero layout shift (0ms latency)\[cite: 6, 8, 19\].
  - **Displays:** Confirmed Sold volume alongside remaining allocations for calf consumption and home use\[cite: 1, 6, 7\].

---

### 3. User Experience & Field-First Ergonomics

- **The "Sold-First" Paradigm:** Traditional dairy applications often ask farmers to estimate their herd's unmeasured "Total Production", which frequently leads to inaccurate records\[cite: 9, 39\]. Dairy Sathi reverses this workflow: verified sales receipts serve as the anchor, while calf feeding and domestic milk use are accounted for secondarily\[cite: 1, 6, 9, 39\].
- **High-Glare Legibility:** High noon sunlight washes out faint borders and thin fonts\[cite: 1, 4, 8\]. The Anchor Box utilizes bold 18sp monospaced data typography, dark blue label text (`#1565C0`), and a solid 2px blue container border to maintain clear visibility outdoors\[cite: 4, 6, 8, 11, 19\].
- **One-Handed Field Correction:** An inline clear button (`[✕]`) provides an accessible touch target, allowing users to wipe erroneous numbers with a single tap rather than holding down backspace on a virtual keyboard\[cite: 1, 6, 8\].
- **Non-Blocking Help:** The educational receipt guide lives directly within the form flow as an inline collapsible accordion, eliminating modal popups that take users away from their active typing session\[cite: 6, 19\].

---

### 4. User Interaction Workflow

```text
  [1. USER OPENS BI-MONTHLY MILK FORM (/milk-records/add)]
                           │
                           ▼
  [2. USER REVIEWS PHYSICAL COOPERATIVE PAYMENT SLIP]
                           │
                           ├─► Uncertain where to look? ──► Taps [👁 View Example Slip]
                           │                                Expands visual annotated guide
                           │
                           ▼
  [3. AUTO-FOCUS ON ANCHOR INPUT FIELD]
                           │
                           ├─► Automatically invokes mobile decimal keypad
                           ├─► Enforces 2px solid Primary Blue focus outline
                           │
                           ▼
  [4. NUMERIC KEYSTROKE DATA ENTRY (e.g., 3-8-0)]
                           │
                           ├─► Formats to monospaced "380.00 L"
                           ├─► Instantly recalculates linked production cards:
                           │   • Recomputes [Total Farm Production] read-only box
                           │   • Auto-populates [Milk Sale Revenue] (380 L x ₹45.50 = ₹17,290)
                           │
                           ▼
  [5. 4-LAYER VALIDATION CHECK]
                           │
                           ├─► Valid (0 < Liters <= 2000)? ──► Renders Green Checkmark (✓)
                           │                                  Enables form submission
                           │
                           └─► Exceeds 2000 L or < 0? ──► Displays actionable inline error
                                                          Highlights field in Red 500
```

1. **Form Arrival:** The user accesses the form via the Contextual FAB on the Milk view or through the 12-item Quick Actions overlay (`Add Milk Production`)\[cite: 4, 12, 25\].
2. **Visual Orientation:** The Light Blue Anchor container immediately draws focus to the top of the form, instructing the user to check their physical dairy receipt\[cite: 4, 6, 11, 19\].
3. **Data Entry:** The user taps into the field, opening the decimal keypad\[cite: 1, 6, 12\]. Typing values instantly streams updates into the downstream read-only **Total Production** calculation card and the **Auto-Generated Financial Income** ledger preview (`Milk Sold × Rate = Total Revenue`)\[cite: 6, 11, 19\].
4. **Draft Persistence:** Uncommitted numbers serialize to `localStorage` automatically every 30 seconds to prevent data loss from incoming calls or battery cutoffs\[cite: 5\].

---

### 5. Validation Rules & Guided Recovery

- **Hard Boundary Enforcement (Layer 1 & 2):**
  - *Zero / Negative Check:* Entering `0` or negative values displays an inline red warning: `"Milk sold must be greater than 0 Liters"` and disables the save action\[cite: 1, 4, 7, 19\].
  - *15-Day Maximum Cap:* Values exceeding `2000 L` trigger an immediate format block: `"Maximum milk sold cannot exceed 2000 Liters for a 15-day period. Please check your slip"`\[cite: 1, 4, 7\].
- **Soft Anomaly Warning (Layer 3 Intercept):**
  - If the entered volume deviates by $\pm 30\%$ **or more** from the farm's prior 15-day billing cycle, the field border shifts to amber/yellow (`#F59E0B`)\[cite: 5, 8\].
  - An advisory prompt appears beneath the field: *"You entered 380 L, but your last period was 240 L (+58%). Please double-check your cooperative slip before saving"* (allowing the user to confirm or adjust without blocking submission)\[cite: 5, 6\].

---

Would you like to fine-tune any part of this Anchor Sold-First component, or shall we proceed to **Component 9: Searchable Dropdowns & Autocomplete**\[cite: 8\]?

**Timestamp**: 2026-10-10 15:18:14

**User**: Now let's discuss and brainstorm about ASCII art wireframe layout, user experience and user interaction workflow of  Component 9: Searchable Dropdowns & Autocomplete

**Gemini**:

### Component 9: Searchable Dropdowns & Autocomplete

The Searchable Dropdown and Autocomplete component is engineered for rapid selection across datasets ranging from 5 to 1,000+ records (such as herd registries, breed databases, veterinary medicines, and dairy societies) without causing UI stutter on low-cost devices\[cite: 1, 18\].

It operates via a hybrid architecture: datasets under 50 items render directly, while lists exceeding 50 items activate client-side virtualization (`react-window`) powered by an in-memory `MiniSearch` index\[cite: 1, 18\]. On mobile devices (<640px), tapping the control opens an accessible, full-screen slide-up bottom sheet to keep thumb interactions within reach\[cite: 1\].

---

### 1. ASCII Art Wireframe Layouts

#### Variant A: Closed Field States (Default & Selected)

The closed trigger field maintains a minimum 48px height (scaling to 60dp in Field Mode) with high-contrast borders for outdoor daylight readability\[cite: 1, 5, 14\].

```text
       DEFAULT / UNSELECTED STATE
+-------------------------------------------------------------------------------+
|  Select Animal / પ્રાણી પસંદ કરો *                                             | <-- Floating Label (12sp)
| +---------------------------------------------------------------------------+ |
| |  [ 🐮 ]  Search by name or ear tag...                             |  [ ▼ ] | | <-- 48px/60dp Field
| +---------------------------------------------------------------------------+ |
|  Type English or Gujarati tag/name                                            | <-- Helper Text
+-------------------------------------------------------------------------------+

       ACTIVE SELECTED STATE (WITH CLEAR BUTTON)
+-------------------------------------------------------------------------------+
|  Select Animal / પ્રાણી પસંદ કરો *                                             |
| +---------------------------------------------------------------------------+ |
| |  [ 🐮 ]  Ganga (GJ-101) • Milking                                 |  [ ✕ ] | | <-- One-Tap Erase Target
| +---------------------------------------------------------------------------+ |
|  Selected: Cow #GJ-101 (Lactation 3)                                          |
+-------------------------------------------------------------------------------+
```

---

#### Variant B: Mobile Slide-Up Modal / Bottom Sheet (<640px)

On mobile viewports, tapping the closed field raises a focused slide-up bottom sheet over a 50% dimmed backdrop\[cite: 1\]. It includes a fixed search bar at the top, a phonetic transliteration badge, and a virtualized scroll viewport rendering 10–12 visible items at 60fps\[cite: 1, 18, 31\].

```text
+-------------------------------------------------------------------------------+
|                       DIMMED BACKDROP (50% Black Overlay)                     |
+-------------------------------------------------------------------------------+
| +---------------------------------------------------------------------------+ |
| |  SELECT ANIMAL (Herd: 125 Active)                                 [ ✕ ]   | | <-- Bottom-Sheet Header
| +---------------------------------------------------------------------------+ |
| |  [ 🔍 ] | Ganga                                            [ 🔤 EN ⇄ GU ] | | <-- 56px Search Input Bar
| +---------------------------------------------------------------------------+ |
| |  ⚡ Sub-50ms Local Search • Virtualized (Showing 4 matches)                | |
| +---------------------------------------------------------------------------+ |
| |                                                                           | |
| |  +---------------------------------------------------------------------+  | |
| |  | [ 🐮 ]  **Ganga** (GJ-101)                          [ Milking ] (✓) |  | | <-- Active Match (48dp Ht)
| |  |         Gir Cow • Lactation 3 • Pen 2                               |  | |
| |  +---------------------------------------------------------------------+  | |
| |                                                                           | |
| |  +---------------------------------------------------------------------+  | |
| |  | [ 🐮 ]  **Gangotri** (GJ-142)                       [ Pregnant ]    |  | | <-- 16dp Separator
| |  |         Kankrej • Lactation 1 • Pen 1                               |  | |
| |  +---------------------------------------------------------------------+  | |
| |                                                                           | |
| |  +---------------------------------------------------------------------+  | |
| |  | [ 🐃 ]  **Ganga-2** (GJ-089)                        [ Dry ]         |  | |
| |  |         Murrah Buffalo • Lactation 4 • Pen 4                        |  | |
| |  +---------------------------------------------------------------------+  | |
| |                                                                           | |
| |  +---------------------------------------------------------------------+  | |
| |  | [ 🐮 ]  **Gangi** (GJ-204)                          [ Heifer ]      |  | |
| |  |         Crossbred HF • Calved 0 • Pen 3                             |  | |
| |  +---------------------------------------------------------------------+  | |
| |                                                                           | |
| |  <----------------- react-window Virtual Viewport (60fps) ---------------> | |
| +---------------------------------------------------------------------------+ |
| |  [ ＋ Register New Animal Directly ]                                       | | <-- Sticky Create CTA
| +---------------------------------------------------------------------------+ |
+-------------------------------------------------------------------------------+
```

---

#### Variant C: Tablet & Large Screen Inline Popover (≥640px)

On tablets and desktops, the dropdown opens as an absolute floating popover pinned directly below the form input rather than taking over the entire viewport\[cite: 1, 14\].

```text
+-------------------------------------------------------------------------------+
|  Primary Dam / માતાનો ટેગ નંબર                                                 |
| +---------------------------------------------------------------------------+ |
| |  [ 🐮 ]  Radha|                                                   |  [ ✕ ] | |
| +---------------------------------------------------------------------------+ |
| |  DROPDOWN POPOVER (Max-Height: 320px | Width: 100% | Elevation: 8dp)       | |
| | +-----------------------------------------------------------------------+ | |
| | |  [ 🐮 ]  **Radha** (GJ-042) • Gir Cow (Active Dam)        [ Select ]  | | |
| | |  [ 🐮 ]  **Radha-Rani** (GJ-098) • Kankrej Cow            [ Select ]  | | |
| | |  [ 🐮 ]  **Radhika** (GJ-114) • Crossbred HF              [ Select ]  | | |
| | +-----------------------------------------------------------------------+ | |
| |  Use ↑ ↓ arrows to navigate • Enter to select • Esc to dismiss              | |
| +---------------------------------------------------------------------------+ |
+-------------------------------------------------------------------------------+
```

---

#### Variant D: Autocomplete with "Add New / Other" Option (Hybrid Mode)

Used for extensible open fields like Breeds, Veterinary Medicines, Vendors, or Custom Herd Groups\[cite: 1, 13\]. When a typed query does not match existing records, the system displays an inline creation trigger\[cite: 1, 13\].

```text
+-------------------------------------------------------------------------------+
|  Breed Selection / ઓલાદ પસંદ કરો                                              |
| +---------------------------------------------------------------------------+ |
| |  [ 🏷️ ]  Jersey Crossbred X|                                       |  [ ✕ ] | |
| +---------------------------------------------------------------------------+ |
| |  AUTOCOMPLETE SUGGESTIONS & EXTENSION                                      | |
| | +-----------------------------------------------------------------------+ | |
| | |  [ 🔍 ]  No exact match found in verified breed registry              | | |
| | +-----------------------------------------------------------------------+ | |
| | |  +-----------------------------------------------------------------+  | | |
| | |  | [ ➕ ]  **Add "Jersey Crossbred X" as Custom Breed**            |  | | | <-- Instant Creation CTA
| | |  |         Will save locally and sync across farm devices          |  | | |
| | |  +-----------------------------------------------------------------+  | | |
| +---------------------------------------------------------------------------+ |
+-------------------------------------------------------------------------------+
```

---

#### Variant E: Empty Search Results State

When query filters produce zero matches, the empty state displays informative copy and actionable recovery shortcuts rather than a dead-end blank box\[cite: 1, 12, 14\].

```text
+-------------------------------------------------------------------------------+
| +---------------------------------------------------------------------------+ |
| |  [ 🔍 ] | Zebra-999                                               [ ✕ ]   | |
| +---------------------------------------------------------------------------+ |
| |                                                                           | |
| |                           [ 🔍  ✕ ]                                       | |
| |                     **No Records Found**                                  | |
| |       No animal matched "Zebra-999" in your active herd.                  | |
| |                                                                           | |
| |   • Check for typing errors in the tag number                             | |
| |   • Animal might be marked as Sold or Archived                            | |
| |                                                                           | |
| |   [ 📂 Search Archived Herd ]        [ ＋ Register "Zebra-999" ]          | |
| |                                                                           | |
| +---------------------------------------------------------------------------+ |
+-------------------------------------------------------------------------------+
```

---

### 2. Anatomical Specifications & Data Presentation

- **Input Container:**
  - **Touch Boundary:** Minimum 48px height, scaling to 60dp in Field Mode to support one-handed thumb interaction with work gloves\[cite: 1, 5, 14\].
  - **Border & Focus Ring:** 1px neutral gray border (`#D1D5DB`) in idle state; transitions to a solid 2px Primary Blue ring (`#2563EB`) on focus\[cite: 1\].
  - **Action Glyphs:** Downward chevron (`[ ▼ ]`) when empty; switches dynamically to an accessible 44×44px Clear button (`[ ✕ ]`) once an item is selected\[cite: 1\].
- **Dropdown Result Item Row:**
  - **Vertical Height:** Minimum 48px (standard) to 56px (dense with secondary metadata)\[cite: 1\].
  - **Leading Graphic:** 36×36px thumbnail photo or species emoji badge (`🐮` Cow, `🐃` Buffalo)\[cite: 1\].
  - **Identity Text:** Name rendered in bold 16sp Inter or Noto Sans Gujarati; Official Ear Tag ID rendered strictly in **Roboto Mono** to keep tabular digits aligned\[cite: 1, 5, 18\].
  - **Status Pill:** Color-coded micro-badge indicating biological stage (`Milking`, `Pregnant`, `Dry`, `Heifer`)\[cite: 1, 4, 18\].
  - **Selection Marker:** Blue circular checkmark (`✓`) indicating the currently selected record\[cite: 1, 5\].

---

### 3. User Experience & Ergonomic Principles

- **Cross-Script Phonetic Transliteration:** Farmers frequently use English keyboards to search for regional names\[cite: 1, 5\]. MiniSearch tokenizes queries through a phonetic conversion dictionary, so typing `Ganga`, `ganga`, or `GNG` instantly surfaces `ગંગા` (Gujarati) or `गंगा` (Hindi)\[cite: 1, 5, 18\].
- **Sub-50ms In-Memory Search:** IndexedDB queries serialize into a localized memory index on app startup\[cite: 5, 18\]. Typographical searches execute in under 50ms without network round-trips\[cite: 1, 18\].
- **Virtual Scrolling Threshold:**
  - *Small Lists (<50 items):* Standard DOM list for fast rendering without virtualization overhead\[cite: 18\].
  - *Large Lists (50 to 1,000+ items):* Activates `react-window` to render only the 10–12 items visible on screen, maintaining 60fps scrolling performance on entry-level Android devices\[cite: 1, 18, 31\].
- **Query Debouncing:** Keyboard input is debounced at **300ms** to prevent interface lag while typing on slower device processors\[cite: 3, 18\].
- **Match Highlighting:** Characters matching the search term are highlighted in high-contrast bold text (e.g., typing `101` highlights `GJ-``101``-2024`)\[cite: 1, 2, 18\].

---

### 4. User Interaction Workflow

```text
  [1. USER TAPS DROPDOWN FIELD]
                │
                ├─► Mobile (<640px): Slides up Bottom Sheet + auto-focuses search input
                └─► Desktop (≥640px): Opens absolute floating popover below input
                │
                ▼
  [2. INITIAL PRESENTATION (EMPTY QUERY)]
                │
                ├─► Lists top 15 most-relevant records (Urgent / Active status prioritized)
                └─► Renders recent selections if previously used
                │
                ▼
  [3. USER TYPES QUERY (e.g., "Gan" or "101")]
                │
                ├─► Debounces input by 300ms
                ├─► Phonetic tokenizer maps English characters to regional records
                ├─► MiniSearch filters in-memory index (<50ms execution)
                │
                ▼
  [4. EVALUATE MATCHES]
                │
                ├─► Matches Found: Highlights query characters; virtual list updates at 60fps
                │
                └─► Zero Matches:
                     ├─► Strict Mode (e.g., Animal Selection): Shows "No Records" + Archive link
                     └─► Extensible Mode (e.g., Breed/Medicine): Shows [➕ Add "X" as New Option]
                │
                ▼
  [5. USER TAPS RESULT ITEM]
                │
                ├─► Plays 10ms haptic tap feedback
                ├─► Closes bottom sheet / popover immediately
                ├─► Fills parent field with formatted selection: "Name (Tag)"
                ├─► Swaps down-arrow glyph to Clear [✕] button
                └─► Dispatches change event to downstream dependent form fields
```

1. **Activation:** The user taps the input container. On mobile, this smoothly animates a slide-up bottom sheet and opens the virtual keyboard without layout shifts\[cite: 1\].
2. **Browsing & Auto-Suggest:** Before typing, the top 15 relevant animals appear immediately, sorted with active milking and treatment-due cattle at the top\[cite: 1, 5\].
3. **Filtering & Highlighting:** As the farmer types, the list narrows in real time (<50ms). Matching characters are highlighted directly in the row items\[cite: 1, 18\].
4. **Selection & Propagation:** Tapping an item selects it, closes the sheet, populates the parent field, and automatically enables dependent form fields (for instance, choosing an animal reveals its current lactation and parity)\[cite: 1\].
5. **Resetting:** Tapping the `[ ✕ ]` button wipes the selection with a single tap, resetting dependent fields to their default state\[cite: 1\].

---

### 5. Specialized Implementations

- **Animal Selection Dropdown (Breeding & Health Workflows):**
  - Displays Tag ID, Name, Species icon, Lactation count, and Current Status\[cite: 1, 5\].
  - Animals under active milk withdrawal or quarantine show an inline warning tag (`⚠️ Milk Withdrawn`) to prevent accidental entry errors\[cite: 5\].
- **Parentage Dropdown (Sire & Dam Selection):**
  - Dam selectors strictly filter the list to adult female animals (`Cows` / `Buffaloes`)\[cite: 4\].
  - Sire selectors include options for both farm bulls and Artificial Insemination (AI) semen straw batch codes (e.g., `SAG-Murrah-8841`)\[cite: 4, 5\].
- **Extensible Autocomplete (Breed, Medicine, Vendor, Custom Group):**
  - Operates as a hybrid between a text input and a predefined list\[cite: 1\].
  - Custom entries entered via the `[➕ Add New]` trigger are saved directly to local storage and synced to the farm's reference dataset in the background\[cite: 1, 13\].

---

Would you like to make any adjustments to this Searchable Dropdown component, or shall we proceed to **Component 10: Multi-Select Production Chips & Choice Controls**\[cite: 1\]?

**Timestamp**: 2026-10-10 15:43:04

**User**: Now let's discuss and brainstorm about ASCII art wireframe layout, user experience and user interaction workflow of   Component 10: Multi-Select Production Chips & Choice Controls

**Gemini**:

### Component 10: Multi-Select Production Chips & Choice Controls

Multi-Select Production Chips and Choice Controls capture complex, concurrent biological states (such as an animal being both actively milked and confirmed pregnant) without requiring typing or multi-level dropdowns\[cite: 1, 3, 4\].

These pill-shaped toggle buttons enforce strict biological state validation in real time, preventing contradictory records before data hits local storage\[cite: 1, 3, 4\].

---

### 1. ASCII Art Wireframe Layouts

#### Variant A: Adult Female Production Stage (Default & Multi-Selected State)

Rendered in a two-row wrapping layout with a minimum 32px visual height and expanded 48px–60dp touch boundaries\[cite: 1, 3, 4, 5\].

```text
+-------------------------------------------------------------------------------+
|  Production Stage / ઉત્પાદન સ્થિતિ *                                          | <-- Label (14sp Bold)
|  Select all active stages (Multiple allowed)                                  | <-- Guidance Text
+-------------------------------------------------------------------------------+
|                                                                               |
|  ROW 1: PRIMARY LACTATION & BREEDING CYCLE                                    |
|  +-----------------+  +------------------+  +----------+  +----------+        |
|  |   [✓] Milking   |  |   [✓] Pregnant   |  |   Dry    |  |  Barren  |        |
|  +-----------------+  +------------------+  +----------+  +----------+        |
|     (Selected #2563EB)   (Selected #2563EB)   (Idle Gray)  (Idle Gray)        |
|                                                                               |
|  ROW 2: MATERNITY TRANSITION                                                  |
|  +------------+  +------------+                                               |
|  |    Open    |  |  Calving   |                                               |
|  +------------+  +------------+                                               |
|   (Idle Gray)     (Idle Gray)                                                 |
|                                                                               |
+-------------------------------------------------------------------------------+
|  Status: Cow is currently in lactation and carrying confirmed calf.           |
+-------------------------------------------------------------------------------+
```

---

#### Variant B: Biological Conflict Interception (Error / Blocked State)

When an incompatible state combination is tapped (e.g., tapping "Dry" while "Milking" is selected, or tapping "Open" while "Pregnant" is selected), the system denies the toggle and displays an inline warning\[cite: 3, 4, 16\].

```text
+-------------------------------------------------------------------------------+
|  Production Stage / ઉત્પાદન સ્થિતિ *                                          |
+-------------------------------------------------------------------------------+
|                                                                               |
|  +-----------------+  +------------------+  +==================+              |
|  |   [✓] Milking   |  |   [✓] Pregnant   |  |  [!] Dry (DENIED)|              |
|  +-----------------+  +------------------+  +==================+              |
|                                              2px Red-600 Alert Border         |
|                                                                               |
+-------------------------------------------------------------------------------+
|  [ ⚠️ BIOLOGICAL CONFLICT ]                                                   |
|  An animal cannot be "Milking" and "Dry" at the same time.                    |
|  Please deselect "Milking" before marking this animal as "Dry".               |
+-------------------------------------------------------------------------------+
```

---

#### Variant C: Single-Select Choice Chips (Heifer & Young Stock Variant)

When the animal is classified as a young female heifer, production options (Milking, Dry) are hidden, and the control switches to single-select radio behavior\[cite: 14, 25, 26\].

```text
+-------------------------------------------------------------------------------+
|  Heifer Stage / વાછરડી સ્થિતિ * (Single Select Only)                           |
+-------------------------------------------------------------------------------+
|                                                                               |
|  +-----------------+  +------------------+  +-----------------+               |
|  |  (●) [✓] Open   |  |  (○) Pregnant    |  |  (○) Barren     |               |
|  +-----------------+  +------------------+  +-----------------+               |
|   Active Selection      Tap to Switch         Tap to Switch                   |
|                                                                               |
+-------------------------------------------------------------------------------+
|  Note: Heifers have never calved and cannot have Milking or Dry records.      |
+-------------------------------------------------------------------------------+
```

---

#### Variant D: Active Filter Chips Bar (With Dismiss `[ ✕ ]`)

Used directly beneath list headers and search views to display and clear applied filter constraints\[cite: 1, 20\].

```text
+-------------------------------------------------------------------------------+
| [ 🔍 Search Herd... ]                                [ ⚙️ Advanced Filters ]  |
+-------------------------------------------------------------------------------+
| (Fade) [ Species: Cow ✕ ]   [ Stage: Pregnant ✕ ]   [ 🗑️ Clear All ]  (Fade) |
+-------------------------------------------------------------------------------+
| <--- 32px Ht --->|<--- 12px Padding --->|<--- Red Danger Outline Button --->|
```

---

### 2. Anatomical Specifications & Field-First Styling

- **Geometry & Sizing:**
  - **Visual Height:** Exactly **32px** tall with a fully rounded **16px border-radius** (pill shape)\[cite: 1, 5, 25\].
  - **Internal Padding:** 6px to 8px vertical × 12px horizontal\[cite: 1, 20, 25\].
  - **Interactive Touch Footprint:** Incorporates an invisible **48px–60dp touch target** wrapper around the 32px visual pill to ensure responsive one-handed thumb interaction with work gloves\[cite: 1, 2, 5, 46\].
- **Visual States:**
  - **Selected State:** Solid Primary Blue background (`#2563EB`), crisp white text (`#FFFFFF`), bold font weight, and an embedded checkmark (`[✓]`)\[cite: 1, 3, 25\].
  - **Unselected (Idle) State:** Pure white background (`#FFFFFF`), 1px solid neutral gray border (`#D1D5DB`), and dark gray text (`#1F2937`) to maintain high outdoor contrast\[cite: 1, 3, 25\].
  - **Hover / Tap State:** Light primary blue wash (`#DBEAFE` / `#EFF6FF`) with a 10ms haptic feedback pulse\[cite: 1, 20, 25\].
  - **Disabled / Incompatible State:** Neutral gray background (`#F3F4F6`), light border, 50% text opacity, and `cursor: not-allowed`\[cite: 1\].
- **Sunlight Mode vs. Night Vision Mode:**
  - **Sunlight Mode:** Solid white backgrounds with dark text (WCAG AAA contrast ratio >7:1) and primary blue active highlights\[cite: 1, 6\].
  - **Night Vision Mode (4 AM – 6 AM):** Monochromatic deep red scheme (`#7F1D1D` background when selected, `#374151` when idle) to prevent glare in dark milking sheds\[cite: 2, 5, 6\].

---

### 3. Biological State Machine & Validation Engine

Dairy cattle move through interdependent reproductive and production phases\[cite: 1, 16\]. The component evaluates business logic rules on every tap\[cite: 1, 3, 4\]:

```text
                     PRODUCTION STAGE COMPATIBILITY MATRIX
┌───────────────────┬───────────┬────────────┬───────┬────────┬──────┬─────────┐
│ State             │  Milking  │  Pregnant  │  Dry  │ Barren │ Open │ Calving │
├───────────────────┼───────────┼────────────┼───────┼────────┼──────┼─────────┤
│ Milking           │     —     │     ✓      │   ✕   │   ✓    │  ✓   │    ✓    │
│ Pregnant          │     ✓     │     —      │   ✓   │   ✕    │  ✕   │    ✕    │
│ Dry               │     ✕     │     ✓      │   —   │   ✓    │  ✓   │    ✕    │
│ Barren            │     ✓     │     ✕      │   ✓   │   —    │  ✕   │    ✕    │
│ Open              │     ✓     │     ✕      │   ✓   │   ✕    │  —   │    ✕    │
│ Calving           │     ✓     │     ✕      │   ✕   │   ✕    │  ✕   │    —    │
└───────────────────┴───────────┴────────────┴───────┴────────┴──────┴─────────┘
  [✓] = Concurrently Allowed     [✕] = Hard Biological Block (Triggers Error)
```

#### Core Business Rules

1. **Milking vs. Dry Exclusion:** An animal cannot be both lactating and dry (`Milking + Dry` is blocked)\[cite: 3, 4, 16\].
2. **Pregnancy vs. Open Exclusion:** A confirmed pregnant animal cannot be open for breeding (`Pregnant + Open` is blocked)\[cite: 3, 4, 16\].
3. **Pregnancy vs. Barren Exclusion:** An infertile animal cannot carry a calf (`Pregnant + Barren` is blocked)\[cite: 16\].
4. **Mandatory Selection:** Adult female cattle must have **at least one** active stage selected; clearing all chips displays an inline warning: *"Please select at least one production stage"*\[cite: 3, 4, 16\].
5. **Dynamic Gender & Age Filtering:**
   - *Males (Bulls / Calves):* The entire component is hidden from the DOM\[cite: 3, 4, 26\].
   - *Heifers:* Restricted to single-select choice chips (`Open`, `Pregnant`, `Barren`)\[cite: 14, 25, 26\].
   - *Adult Females (Cows / Buffaloes):* Full multi-select layout displayed across two rows\[cite: 3, 4, 26\].

---

### 4. User Interaction Workflow

```text
  [1. USER SELECTS SPECIES: COW & GENDER: FEMALE]
                           │
                           ▼
  [2. COMPONENT MOUNTS TWO ROWS OF CHIPS (Row 1: 5 chips, Row 2: 1 chip)]
                           │
                           ▼
  [3. USER TAPS UNSELECTED CHIP (e.g., "Milking")]
                           │
                           ├─► 10ms haptic tap feedback
                           ├─► Evaluates compatibility against current selections
                           │
                           ├─► COMPATIBLE:
                           │   • Chip turns Primary Blue (#2563EB)
                           │   • Adds [✓] checkmark icon
                           │   • Updates form state in React Hook Form
                           │
                           └─► INCOMPATIBLE (e.g., "Dry" already active):
                               • Denies toggle selection
                               • Pulses conflicting chip with 2px Red border
                               • Displays inline error banner explaining conflict
                           │
                           ▼
  [4. DESELECTION TAP]
                           │
                           ├─► Tapping an active chip toggles it back to idle state
                           │
                           └─► If last remaining chip is tapped:
                               • Retains selection or flags mandatory requirement
                               • Error text: "Adult females require at least one stage"
                           │
                           ▼
  [5. ZERO-LATENCY COMMIT]
                           │
                           └─► Serializes chip string array (e.g., ["Milking", "Pregnant"])
                               into local IndexedDB on form save
```

1. **Trigger & Reveal:** Selecting "Female" on the Animal Intake form automatically reveals the two rows of chips directly below the Breed input\[cite: 3, 4, 17\].
2. **Thumb Tap & State Update:** The farmer taps a chip\[cite: 3, 4\]. The background inverts to Primary Blue immediately, and a 10ms haptic vibration confirms the change\[cite: 1, 3\].
3. **Conflict Prevention:** If the farmer taps a conflicting state, the button resists selection, flashes a red warning ring, and explains why the two stages cannot coexist\[cite: 3, 4, 16\].
4. **Instant Synchronization:** Selections update the central form state immediately, automatically unlocking or hiding related fields (for example, selecting "Pregnant" reveals the Artificial Insemination Date and Sire input fields)\[cite: 1, 24\].

---

Would you like to refine any aspect of these production chips, or shall we proceed to **Component 11: Constrained Date Pickers & Quick Presets**\[cite: 1\]?

**Timestamp**: 2026-10-10 15:55:17

**User**: Now let's discuss and brainstorm about ASCII art wireframe layout, user experience and user interaction workflow of   Component 11: Constrained Date Pickers & Quick Presets

**Gemini**:

### Component 11: Constrained Date Pickers & Quick Presets

The Constrained Date Picker and Quick Presets component standardizes chronological data capture across health, breeding, milk production, and financial workflows\[cite: 1, 7\].

Direct text typing into date fields is disallowed to prevent formatting errors and invalid date structures\[cite: 7\]. Instead, the system pairs a high-contrast native date trigger with a row of one-tap "Field Presets" (`[Today]`, `[Yesterday]`, `[2 Days Ago]`)\[cite: 1, 7\], backed by a deterministic chronology engine that enforces biological validity (such as barring future dates on historical logs or preventing services after death)\[cite: 1, 13\].

---

### 1. ASCII Art Wireframe Layouts

#### Variant A: Single Historical Event Picker with Barn Presets (Default State)

Used in high-frequency event forms (Heat, Artificial Insemination, Vaccinations, Deworming, Daily Milk) where over 90% of events occurred today or in the last 48 hours\[cite: 3, 11, 38\].

```text
+-------------------------------------------------------------------------------+
|  Event Date / તારીખ *                                                         | <-- Label (14sp Bold)
| +---------------------------------------------------------------------------+ |
| |  [ 📅 ]  10/10/2026                                              | [ Pick ] | | <-- 48px/60dp Container
| +---------------------------------------------------------------------------+ |
|                                                                               |
|  QUICK PRESETS (One-Tap Selection - 32px Pill Height / 48px Tap Bounds)       |
|  +----------------+  +-------------------+  +--------------------+            |
|  |   [✓] Today    |  |    Yesterday      |  |     2 Days Ago     |            |
|  +----------------+  +-------------------+  +--------------------+            |
|   (#2563EB Active)     (#FFFFFF Idle)         (#FFFFFF Idle)                  |
|                                                                               |
+-------------------------------------------------------------------------------+
|  Format: DD/MM/YYYY • Future dates strictly disabled                          | <-- Format & Rule Guidance
+-------------------------------------------------------------------------------+
```

---

#### Variant B: Dual-Date Range Selector with Period Presets (Bi-Monthly Milk & Finance)

Used in bi-monthly cooperative records and financial reporting where start and end boundaries must align with standard 15-day cooperative cycles\[cite: 3, 10, 16\].

```text
+-------------------------------------------------------------------------------+
|  RECORDING PERIOD / સમયગાળો *                                                 |
+-------------------------------------------------------------------------------+
|  QUICK PERIOD PRESETS (Horizontal Scroll Row)                                 |
|  +--------------------+  +--------------------+  +--------------------+       |
|  | [✓] Current Period |  |   Last 15 Days     |  |    Last Month      |       |
|  |     (01 - 15 Oct)  |  |    (16 - 30 Sep)   |  |     (Full Sep)     |       |
|  +--------------------+  +--------------------+  +--------------------+       |
|                                                                               |
|  START DATE                               END DATE                            |
| +-------------------------------+       +-------------------------------+     |
| | [ 📅 ] 01/10/2026   | [ Pick ]|   ›   | [ 📅 ] 15/10/2026   | [ Pick ]|     |
| +-------------------------------+       +-------------------------------+     |
|  Cycle Start Date                        Cycle End Date (Max: Today)          |
|                                                                               |
+-------------------------------------------------------------------------------+
|  [ ℹ️ Period Length: 15 Days ]  •  Standard Dairy Cooperative Cycle Valid     |
+-------------------------------------------------------------------------------+
```

---

#### Variant C: Biological Future-Block & Chronological Violation Intercept

When an impossible future date is selected or an event violates life-cycle continuity (e.g., date of birth set after a recorded vaccination, or calving entered before insemination)\[cite: 1, 13\].

```text
+-------------------------------------------------------------------------------+
|  Vaccination Date / રસીકરણ તારીખ *                                            |
| +===========================================================================+ |
| |  [ 📅 ]  14/10/2026                                              | [ ⚠️ ]   | | <-- 2px Solid Red Border
| +===========================================================================+ |
|                                                                               |
|  +-------------------------------------------------------------------------+  |
|  |  ⚠️ FUTURE DATE BLOCKED                                                 |  |
|  |  You selected a future date (14/10/2026). Historical veterinary events  |  |
|  |  cannot occur in the future.                                            |  |
|  +-------------------------------------------------------------------------+  |
|                                                                               |
|  [ 🔄 Reset to Today (10/10/2026) ]              [ 📅 Choose Past Date ]      |
+-------------------------------------------------------------------------------+
```

---

#### Variant D: Forward-Looking Date Picker (Forecasting & Alerts Mode)

Used for scheduled future reminders (e.g., Next Vaccination Due, Pregnancy Diagnosis Check, Expected Calving Date) where past dates are blocked\[cite: 13, 14\].

```text
+-------------------------------------------------------------------------------+
|  Expected Calving Date / અપેક્ષિત વિયાણ તારીખ                                  |
| +---------------------------------------------------------------------------+ |
| |  [ 🔮 ]  18/07/2027                                              | [ Pick ] | | <-- Forward Projection
| +---------------------------------------------------------------------------+ |
|                                                                               |
|  AUTO-CALCULATED FORECAST PRESETS                                             |
|  +-----------------------+  +------------------------+                        |
|  | [✓] Standard 283 Days |  | Custom Vet Adjustment  |                        |
|  +-----------------------+  +------------------------+                        |
|                                                                               |
+-------------------------------------------------------------------------------+
|  Calculated from AI Service on 08/10/2026 (+283 days gestation benchmark)     |
+-------------------------------------------------------------------------------+
```

---

### 2. Anatomical Specifications & Design System Rules

- **Input Container Properties:**
  - **Touch Dimensions:** Minimum height of **48px**, scaling to **60dp** when Field Mode is active to accommodate work gloves\[cite: 1, 5, 9\].
  - **Typographic Standard:** All date representations use the Indian standard `DD/MM/YYYY` (e.g., `10/10/2026`) rendered in **Roboto Mono** to ensure consistent digit alignment\[cite: 1, 9, 31\].
  - **Border & Focus Ring:** 1px neutral gray border (`#D1D5DB`) in idle state; becomes a solid 2px Primary Blue border (`#2563EB`) on focus\[cite: 1, 7\].
- **Quick Preset Chips:**
  - **Geometry:** Visual pill height of **32px** wrapped in a minimum **44×44px** invisible touch target\[cite: 1, 9\].
  - **Active Styling:** Solid Primary Blue background (`#2563EB`) with high-contrast white text (`#FFFFFF`) and an embedded checkmark (`[✓]`)\[cite: 1, 7\].
  - **Inactive Styling:** Pure white background (`#FFFFFF`) with a 1px solid gray border (`#D1D5DB`) and dark gray text (`#1F2937`)\[cite: 1, 7\].
- **Dual-Timestamp Architecture:**
  - The picker surface displays and edits `user_recorded_at` in the user's local timezone\[cite: 1, 10, 13\].
  - When committed, the system pairs this with a background `server_normalized_at` timestamp in UTC to maintain chronological integrity during offline sync\[cite: 1, 10, 13\].

---

### 3. Chronological Rules & Biological State Engine

The date engine applies business rules depending on the form context\[cite: 1, 13\]:

```text
               DATE VALIDATION MATRIX & CONSTRAINTS
┌─────────────────────────┬──────────────┬──────────────┬─────────────────────────────┐
│ Workflow / Form         │ Min Date     │ Max Date     │ Chronological Precursor     │
├─────────────────────────┼──────────────┼──────────────┼─────────────────────────────┤
│ Animal Birth (DOB)      │ Today - 25y  │ Today        │ Must precede all records    │
│ Heat Registration       │ DOB + 10mo   │ Today        │ Must be after last calving  │
│ Insemination (AI)       │ DOB + 12mo   │ Today        │ $\ge$ Last Heat date        │
│ Pregnancy Check (PD)    │ AI Date + 21d│ Today        │ Requires active AI event    │
│ Calving Register        │ AI + 260d    │ Today        │ AI + 260d to AI + 310d      │
│ Health / Vaccination    │ DOB          │ Today        │ $\le$ Death date (if dead)  │
│ Bi-Monthly Milk Record  │ Today - 60d  │ Today        │ Start Date $\le$ End Date   │
│ Scheduled Reminder/Alert│ Tomorrow     │ Today + 2y   │ Must be future date         │
└─────────────────────────┴──────────────┴──────────────┴─────────────────────────────┘
```

#### Core Validation Rules

1. **The Historical Barrier:** Historical records (health, milk sales, insemination) cannot be dated in the future (`Selected Date <= Today`)\[cite: 1, 13\].
2. **The Foreknowledge Barrier:** Alert schedules, dry-off targets, and expected calving events cannot be backdated (`Selected Date >= Tomorrow`)\[cite: 13\].
3. **Post-Mortem Lockout:** For animals marked deceased, no new health, breeding, or production events can be logged with a date later than the animal's `death_date`\[cite: 13\].
4. **Range Inversion Guard:** In dual-date ranges, the Start Date must be earlier than or equal to the End Date\[cite: 1, 3\]. If the user picks an End Date that precedes the Start Date, the Start Date automatically updates to match the End Date\[cite: 1, 3\].

---

### 4. User Experience & Field-First Interaction Workflow

```text
  [1. USER OPENS FORM (e.g., Log Vaccination)]
                         │
                         ▼
  [2. SMART INITIALIZATION]
                         ├─► Date field defaults to "Today" (DD/MM/YYYY)
                         └─► Preset chip "[Today]" displays in active state
                         │
                         ▼
  [3. USER EVALUATION & ACTION]
                         │
       ┌─────────────────┴─────────────────┐
       ▼                                   ▼
  [SCENARIO A: RECENT LOG]            [SCENARIO B: OLD RECORD]
  User performed action recently.     User recording backlog from last week.
  Taps preset chip:                   Taps input or "[ Pick ]" button.
  • [Yesterday]                       • Opens native OS date picker
  • [2 Days Ago]                      • Past dates valid; future dates grayed out
       │                                   │
       ├─► 10ms haptic tap feedback        ├─► User selects past date (e.g., 04/10/2026)
       ├─► Input updates instantly (<10ms) ├─► Picker dismisses
       └─► Presets swap active highlight   └─► Presets deselect (custom past date)
                         │
                         ▼
  [4. BIOLOGICAL CHRONOLOGY AUDIT]
                         │
                         ├─► Chronologically Valid? ──► Green Checkmark (✓); Ready to save
                         │
                         └─► Chronologically Impossible?
                             ├─► Denies form submission
                             ├─► Turns container border Red 500 (2px)
                             └─► Displays inline corrective action:
                                 "Event cannot occur before Cow's Birth Date"
```

1. **Default Pre-fill:** The date input pre-populates with today's date, and the `[Today]` preset chip is active by default\[cite: 1, 7, 14\].
2. **One-Tap Backdating:** If a farmer administered a vaccine yesterday or two days ago, tapping `[Yesterday]` or `[2 Days Ago]` updates the date instantly without requiring the user to open a calendar dialog\[cite: 1, 7\].
3. **Calendar Fallback:** For entries further back, tapping the input field opens the native OS date picker, with invalid future days disabled at the operating system level\[cite: 1, 7\].
4. **Instant Validation:** When a date changes, the form validates it against the animal's historical record in local IndexedDB\[cite: 1, 5, 13\]. If an anomaly occurs (such as entering a calving date only 3 months after insemination), a clear explanation appears immediately alongside recovery options\[cite: 1, 13\].

---

Would you like to adjust any presets or validation constraints here, or should we proceed to **Component 12: Entry Mode Segmented Control (Quick vs. Detailed Entry)**\[cite: 1, 2\]?

**Timestamp**: 2026-10-11 04:28:07

**User**: Now let's discuss and brainstorm about ASCII art wireframe layout, user experience and user interaction workflow of   Component 12: Entry Mode Segmented Control (Quick vs. Detailed Entry)

**Gemini**:

### Component 12: Entry Mode Segmented Control (Quick vs. Detailed Entry)

The Entry Mode Segmented Control resolves the fundamental tension between rapid data logging in the field and thorough bookkeeping during calm hours\[cite: 1, 2, 8\]. Operating under the guiding principle **"Capture critical data now, encourage complete data later"**, it rests at the top of all major data entry forms, enabling farmers to switch instantly between a streamlined view (3–5 mandatory fields) and an exhaustive view (all clinical, lineage, and accounting metadata) without losing unsaved field entries or triggering page reloads\[cite: 1, 2, 5, 8\].

---

### 1. ASCII Art Wireframe Layouts

#### Variant A: Quick Entry Mode Selected (Default State)

Positioned directly beneath the screen header\[cite: 1, 2, 5\]. The active segment utilizes a solid Primary Blue background with crisp white typography, while the inactive segment rests in neutral white with a 1px border\[cite: 1, 3\].

```text
+-------------------------------------------------------------------------------+
| [ ← ]   Add New Animal (GJ-Herd)               [⚡]  [ 🔍 ]  [ ✨ ]  [🔔 ³]  [ ⋮ ] |
+-------------------------------------------------------------------------------+
|                                                                               |
|  FORM ENTRY MODE / ફોર્મ પદ્ધતિ                                               |
|  +-------------------------------------------------------------------------+  |
|  |       [ 🚀 Quick Entry (Active) ]       |        [ 📋 Detailed Entry ]   |  |
|  +-------------------------------------------------------------------------+  |
|   ⚡ Fast 30-sec capture for the barn        Tap to show optional fields      |
|                                                                               |
+-------------------------------------------------------------------------------+
|  * EAR TAG NUMBER                                                             |
|  +-------------------------------------------------------------------------+  |
|  | GJ-101-2026                                                             |  |
|  +-------------------------------------------------------------------------+  |
|                                                                               |
|  * SPECIES                                 * GENDER                           |
|  +-------------------+ +-----------------+ +-----------------+ +-----------+  |
|  |  (●) [✓] Cow      | |  (○) Buffalo    | |  (●) [✓] Female | | (○) Male  |  |
|  +-------------------+ +-----------------+ +-----------------+ +-----------+  |
|                                                                               |
|  * PRODUCTION STAGE (CHIPS)                                                   |
|  +-----------------+ +-----------------+ +-------------+                      |
|  |   [✓] Milking   | |   [✓] Pregnant  | |     Dry     |                      |
|  +-----------------+ +-----------------+ +-------------+                      |
|                                                                               |
|  (Only 5 essential fields shown • Non-essential sections hidden)              |
+-------------------------------------------------------------------------------+
| [ Cancel ]                                         [ Save Animal Record (✓) ] |
+-------------------------------------------------------------------------------+
```

---

#### Variant B: Detailed Entry Mode Selected (Office / Evening View)

When switched to Detailed Entry, the right segment illuminates in Primary Blue\[cite: 1, 2, 3\]. The form smoothly animates into view all collapsed sections (e.g., Parentage, Physical Traits, Purchase Logistics, Health History) without clearing any data typed into the primary fields\[cite: 1, 2, 5\].

```text
+-------------------------------------------------------------------------------+
| [ ← ]   Add New Animal (GJ-Herd)               [⚡]  [ 🔍 ]  [ ✨ ]  [🔔 ³]  [ ⋮ ] |
+-------------------------------------------------------------------------------+
|                                                                               |
|  FORM ENTRY MODE / ફોર્મ પદ્ધતિ                                               |
|  +-------------------------------------------------------------------------+  |
|  |         [ 🚀 Quick Entry ]              |    [ 📋 Detailed Entry (✓) ]   |  |
|  +-------------------------------------------------------------------------+  |
|   Switch to basic view                       Comprehensive audit mode active  |
|                                                                               |
+-------------------------------------------------------------------------------+
|  SECTION 1: BASIC IDENTIFICATION                                              |
|  • Tag Number: GJ-101-2026   • Species: Cow   • Gender: Female                |
|  • Familiar Name: Ganga [ ✨ Suggest Name ]                                   |
|                                                                               |
|  SECTION 2: PARENTAGE & GENEALOGY (UNLOCKED)                                  |
|  +-------------------------------------------------------------------------+  |
|  | Dam Tag / માતા: [ 🐮 Select Dam (Radha - GJ-042)                |  [ ▼ ] ]|  |
|  | Sire Semen Straw / પિતા: [ 🐂 Select Sire (SAG-Murrah-88)        |  [ ▼ ] ]|  |
|  +-------------------------------------------------------------------------+  |
|                                                                               |
|  SECTION 3: ACQUISITION & VALUATION (UNLOCKED)                                |
|  +-------------------------------------------------------------------------+  |
|  | How Acquired: [ Born on Farm   ▼ ]   Purchase Cost: [ ₹ | 45,000      ]  |  |
|  +-------------------------------------------------------------------------+  |
|                                                                               |
|  SECTION 4: PHYSICAL CHARACTERISTICS & NOTES (UNLOCKED)                       |
|  +-------------------------------------------------------------------------+  |
|  | Weight: [ 385.5 kg ]   Coat Color: [ Brown-White ]   Notes: [ 🎙️ Mic ]   |  |
|  +-------------------------------------------------------------------------+  |
+-------------------------------------------------------------------------------+
| [ Cancel ]                                         [ Save Animal Record (✓) ] |
+-------------------------------------------------------------------------------+
```

---

#### Variant C: Micro-Feedback State During In-Form Switching

If a farmer begins typing in Detailed Mode, enters optional details, and then taps "Quick Entry", the system protects those unsaved optional entries behind a subtle warning pill rather than discarding them\[cite: 2, 5\].

```text
+-------------------------------------------------------------------------------+
|  FORM ENTRY MODE / ફોર્મ પદ્ધતિ                                               |
|  +-------------------------------------------------------------------------+  |
|  |       [ 🚀 Quick Entry (Active) ]       |        [ 📋 Detailed Entry ]   |  |
|  +-------------------------------------------------------------------------+  |
|  [ ℹ️ 3 optional details preserved in draft. Switch back anytime to review. ]  |
+-------------------------------------------------------------------------------+
```

---

### 2. Anatomical Specifications & Design System Tokens

- **Container Geometry:**
  - **Visual Height:** **48px** container height\[cite: 1, 2, 5\].
  - **Interactive Target:** Enforces a full **60dp vertical touch buffer** with 16dp horizontal page margins to guarantee seamless gloved-hand toggling\[cite: 1, 3, 14\].
  - **Border Radius:** 12px container radius (`rounded-xl`) housing two 8px inner pill segments (`rounded-lg`)\[cite: 1, 3\].
  - **Container Background:** Cool Gray-100 (`#F3F4F6`)\[cite: 1, 3, 14\].
- **Segment Tokens:**
  - **Active Segment:** Solid Primary Blue background (`#2563EB`), bold 14sp text in Pure White (`#FFFFFF`), with a crisp 1px highlight border in Sunlight Mode\[cite: 1, 3, 5\].
  - **Inactive Segment:** Transparent/Gray-100 background, 14sp medium text in Dark Slate (`#4B5563`), with a subtle hover wash on desktop/tablet\[cite: 1, 3\].
- **Tactile & Motion Ergonomics:**
  - **Haptic Pulse:** Tapping either segment triggers a **10ms light tactile vibration** (`navigator.vibrate(10)`)\[cite: 1, 3, 4\].
  - **Transition Timing:** CSS sliding indicator transforms horizontally across 150ms using `cubic-bezier(0.4, 0.0, 0.2, 1)`\[cite: 1, 3, 5\]. Respects `prefers-reduced-motion` by snapping instantaneously without layout lag\[cite: 3, 5\].

---

### 3. Scope of Field Reductions Across Major Forms

The control is standardized across 9 primary data-capture forms throughout the application\[cite: 1, 2, 5\]:

| Form Workflow | 🚀 Quick Entry Mode (Barn Speed) | 📋 Detailed Entry Mode (Comprehensive) |
| --- | --- | --- |
| **Animal Registration** (`/animals/new`)\[cite: 1, 2, 5\] | **6 Fields:** Tag ID, Species, Gender, Age Group, Production Stage, Owner\[cite: 2, 5\]. | **18+ Fields:** Adds Dam/Sire lineage, Purchase Price, Vendor, Birth Weight, Horn status, Coat color, Notes\[cite: 2, 5\]. |
| **Bi-Monthly Milk Record** (`/milk/records/new`)\[cite: 2, 5\] | **3 Fields:** Period Start, Period End, Milk Sold (Liters)\[cite: 2, 5\]. | **8 Sections:** Adds Calf intake, Domestic use, Fat %, SNF %, Milk rate, Spoilage, Incentive bonuses\[cite: 2, 5\]. |
| **Vaccination Form** (`/health/vaccinations/new`)\[cite: 2, 5\] | **3 Fields:** Animal ID, Date, Vaccine Name\[cite: 2, 5\]. | **9 Fields:** Adds Dose volume, Batch number, Admin route, Cost, Vet Name, Reaction notes, Booster due date\[cite: 2, 5\]. |
| **Heat Registration** (`/breeding/heat/new`)\[cite: 2, 5\] | **3 Fields:** Animal ID, Date, Heat Intensity\[cite: 2, 5\]. | **7 Fields:** Adds Observation time, Visual discharge symptoms, Mucus consistency, Standing heat duration, Vet notes\[cite: 2, 4, 17\]. |
| **Artificial Insemination** (`/breeding/ai/new`)\[cite: 2, 5\] | **3 Fields:** Female Animal, AI Date, Semen Straw/Bull ID\[cite: 2, 5\]. | **8 Fields:** Adds Insemination time (AM/PM), Technician name, Batch code, Insemination cost, Cervical mucus score\[cite: 2, 5\]. |
| **Calving Register** (`/breeding/calving/new`)\[cite: 2, 7\] | **4 Fields:** Dam ID, Calving Date, Calf Gender, Delivery Outcome\[cite: 2, 7\]. | **10 Fields:** Adds Calf birth weight, Twin toggle, Ease of calving (Assisted/Dystocia), Colostrum fed volume, Vet assistance fees\[cite: 2, 3\]. |
| **Deworming Register** (`/health/deworming/new`)\[cite: 2, 5\] | **3 Fields:** Animal ID (or Herd Batch), Date, Drug Category\[cite: 2, 5\]. | **8 Fields:** Adds Medicine trade name, Active ingredient, Dosage volume, Expiry date, Cost, Milk withdrawal period (days)\[cite: 2, 5\]. |
| **Treatment & Sickness** (`/health/treatments/new`)\[cite: 2, 5\] | **3 Fields:** Animal ID, Onset Date, Diagnosed Condition\[cite: 2, 5\]. | **11 Fields:** Adds Symptom checklists, Severity rating, Vet contact, EVP herbal home remedies, Antibiotic log, Quarantine tag\[cite: 2, 5\]. |
| **Financial Transaction** (`/finance/new`)\[cite: 2, 5\] | **4 Fields:** Type (Income/Expense), Category, Amount (₹), Date\[cite: 2, 5\]. | **9 Fields:** Adds Payment mode, Transaction slip photo, Counterparty vendor, Tax invoice ID, Linked animal ID, Notes\[cite: 2, 5\]. |

---

### 4. User Experience & Field-First Interaction Workflow

```text
  [1. USER OPENS DATA ENTRY FORM]
                 │
                 ▼
  [2. INITIALIZE PREFERRED MODE]
  Checks `user_preferences.form_entry_mode` (or localStorage cache)
  • If Quick (Default): Form renders 3-5 mandatory inputs (<30ms render)
  • If Detailed: Form renders all comprehensive sections
                 │
                 ▼
  [3. USER TOGGLES SEGMENTED CONTROL]
                 │
       ┌─────────┴─────────┐
       ▼                   ▼
  [TAP "DETAILED"]      [TAP "QUICK"]
  • 10ms haptic pulse   • 10ms haptic pulse
  • Unfolds hidden      • Collapses optional sections
    sections smoothly   • Preserves any data typed into optional
  • Reveals extra         fields in active component state
    optional inputs     • Shows subtle "data preserved" hint
                 │
                 ▼
  [4. SMART DEFAULTS RESOLUTION ON SAVE]
  • If saved in Quick Mode:
    System applies background defaults (e.g., Acquisition="Unknown",
    Payment="Completed", Time=12:00 PM, Dose="Standard")
                 │
                 ▼
  [5. ZERO-LATENCY INDEXEDDB WRITE]
  Record committed locally in <10ms with `is_incomplete: true` flag
```

- **Instant Dynamic Toggling:** Tapping between modes adjusts DOM visibility directly using CSS display properties (`display: none` / `block`)\[cite: 1, 2, 5\]. The page never refreshes, input focus is not lost, and virtual keyboards remain smooth\[cite: 1, 2, 5\].
- **Non-Destructive State Memory:** If a farmer starts in Detailed Mode, enters a batch number, and accidentally taps "Quick Entry", the system hides the batch input without wiping its text\[cite: 2, 5\]. Switching back to Detailed immediately re-displays the entered information\[cite: 2, 5\].
- **Background Defaults Engine:** When a record is committed via Quick Entry, all hidden optional schema fields receive logical default values (such as setting `payment_status = "Completed"` or `acquisition_type = "Unknown"`), ensuring database relational integrity and query safety across offline IndexedDB tables\[cite: 2, 5, 20\].

---

### 5. Multi-Device Persistence & "Incomplete Records" Lifecycle

- **User Preference Hierarchy:**
  - Mode preference is stored in `user_preferences.form_entry_mode` in local IndexedDB and mirrored to `localStorage.form_mode_preference` for instant startup\[cite: 1, 2, 5\].
  - Configurable via **Settings > Forms > Default Entry Mode** with three operational choices\[cite: 1, 2, 5\]:
    1. `Quick Entry` (Factory Default)\[cite: 1, 2, 5\]
    2. `Detailed Entry` (Power User Default)\[cite: 1, 2, 5\]
    3. `Ask Each Time` (Form opens with a prominent prompt selector)\[cite: 1, 5, 20\]
  - Once connectivity is restored, this preference synchronizes through Firebase, allowing a farmer to default to Quick Entry on their mobile phone in the mud, while keeping Detailed Entry defaulted on a family desktop or tablet at home\[cite: 1, 5\].
- **The "Incomplete Records" Safety Net:**
  - Every record saved in Quick Entry mode that contains empty recommended fields receives an internal database flag: `is_incomplete: true`\[cite: 2, 5, 14\].
  - A non-intrusive dashboard widget in **Settings > Data Health** (or lower on the dashboard) tracks these pending items (e.g., *"12 Vaccinations missing costs"* or *"4 Calvings missing birth weights"*)\[cite: 2, 5, 14\].
  - During low-activity evening periods, farmers can tap into these records to fill in granular details through a streamlined batch updater, keeping farm analytics accurate without disrupting barn routines\[cite: 2, 5, 14\].

---

Would you like to adjust any part of this segmented control, or shall we proceed to **Component 13: AI Name Suggestion Button ("Suggest Name ✨")**\[cite: 1, 2, 5\]?

**Timestamp**: 2026-10-11 04:31:50

**User**: Now let's discuss and brainstorm about ASCII art wireframe layout, user experience and user interaction workflow of   Component 13: AI Name Suggestion Button ("Suggest Name ✨")

**Gemini**:

### Component 13: AI Name Suggestion Button ("Suggest Name ✨")

The AI Name Suggestion Button is an integrated assistive component embedded within the **Add New Animal Form** (`/animals/new`) and the **Calving Record Form** (`/breeding/calving/new`), designed to alleviate naming friction and foster emotional bonding by generating culturally auspicious, regionally authentic, and genealogically complementary names for cattle\[cite: 1, 2, 3, 6\]. Engineered under the "Offline-First" and "Zero-Cost" strategy, it executes real-time Google Gemini API prompts when connected to the internet and falls back immediately to a locally cached, auto-refreshing 100-name library when offline\[cite: 2, 6, 21\].

---

### 1. ASCII Art Wireframe Layouts

#### Variant A: Inline Form Placement & Dynamic Connectivity States

Positioned directly adjacent to or beneath the Animal Name input field, functioning as a secondary action button with a minimum 44×44px touch footprint and 48px height\[cite: 1, 2, 3, 6\].

```text
+-------------------------------------------------------------------------------+
|  Animal Name / ઓળખ નામ (Optional)                                  [ 0/50 ]   |
| +---------------------------------------------------------------------------+ |
| |  [ 🐮 ]  e.g., Lakshmi, Ganga...                                          | |
| +---------------------------------------------------------------------------+ |
|                                                                               |
|  STATE 1: ONLINE (CONNECTED TO INTERNET)                                      |
|  +-------------------------------------------------------------------------+  |
|  |  [ ✨ ] Suggest Name ✨ (AI)                                             |  |
|  +-------------------------------------------------------------------------+  |
|   Queries Gemini API using seasonal, festival, breed, and location context    |
|                                                                               |
|  STATE 2: OFFLINE (NO INTERNET CONNECTION)                                    |
|  +-------------------------------------------------------------------------+  |
|  |  [ 📱 ] Suggest Name 📱 (Offline)                                        |  |
|  +-------------------------------------------------------------------------+  |
|   Instant local fallback • 100-name curated cultural library                  |
|                                                                               |
|  STATE 3: LOADING / QUEUED (TIER 4 RATE-LIMIT THROTTLE)                       |
|  +-------------------------------------------------------------------------+  |
|  |  [ ⏳ ] Generating... ⏳                                     [ Cancel ]  |  |
|  +-------------------------------------------------------------------------+  |
|   Disabled pulse state • Background context assembly in progress              |
+-------------------------------------------------------------------------------+
```

---

#### Variant B: Online Real-Time AI Suggestions Modal (Bottom Sheet / Centered Modal)

Triggered in online mode, rendering 5 to 8 contextual suggestions formatted in the user's selected native script alongside cultural meanings\[cite: 1, 4, 6\].

```text
+-------------------------------------------------------------------------------+
|                     DIMMED BACKDROP (50% Black Overlay)                       |
+-------------------------------------------------------------------------------+
| +---------------------------------------------------------------------------+ |
| |  SUGGESTED NAMES FOR YOUR FEMALE COW                              [ ✕ ]   | |
| |  Context: Gir Cow • Diwali Season • Anand, Gujarat                Close   | |
| +---------------------------------------------------------------------------+ |
| |                                                                           | |
| |  +---------------------------------------------------------------------+  | |
| |  |  **Lakshmi (લક્ષ્મી)**                                               |  | |
| |  |  Goddess of wealth and auspicious abundance (Diwali festival theme) |  | |
| |  |                                            [ Use This Name (✓) ]    |  | |
| |  +---------------------------------------------------------------------+  | |
| |                                                                           | |
| |  +---------------------------------------------------------------------+  | |
| |  |  **Gauri (ગૌરી)**                                                   |  | |
| |  |  Sacred cow embodiment; pure and nurturing feminine deity           |  | |
| |  |                                            [ Use This Name (✓) ]    |  | |
| |  +---------------------------------------------------------------------+  | |
| |                                                                           | |
| |  +---------------------------------------------------------------------+  | |
| |  |  **Nandini (નંદિની)**                                               |  | |
| |  |  Daughter of divine cow Kamadhenu; brings eternal joy to the home    |  | |
| |  |                                            [ Use This Name (✓) ]    |  | |
| |  +---------------------------------------------------------------------+  | |
| |                                                                           | |
| |  +---------------------------------------------------------------------+  | |
| |  |  **Mangala (મંગલા)**                                                 |  | |
| |  |  Auspicious dawn; bestower of welfare, peace, and health            |  | |
| |  |                                            [ Use This Name (✓) ]    |  | |
| |  +---------------------------------------------------------------------+  | |
| |                                                                           | |
| +---------------------------------------------------------------------------+ |
| |  [ 🔄 Generate More Names ]                         [ Enter Manually ]    | |
| +---------------------------------------------------------------------------+ |
+-------------------------------------------------------------------------------+
```

---

#### Variant C: Offline Name Bank Modal (Local Search & Selection)

When offline, the modal presents instant access to the pre-loaded 100-name library filtered by the selected animal's gender, complete with an in-memory search bar\[cite: 1, 4, 5\].

```text
+-------------------------------------------------------------------------------+
| +---------------------------------------------------------------------------+ |
| |  OFFLINE NAME SUGGESTIONS                                         [ ✕ ]   | |
| |  Internet not available. Choose from traditional library:         Close   | |
| +---------------------------------------------------------------------------+ |
| |  [ 🔍 ] | Search 50 female cattle names...                       [ ✕ ]   | |
| +---------------------------------------------------------------------------+ |
| |  Showing traditional names (Filtered: Female Cattle • Auto-refresh: 15d)   | |
| +---------------------------------------------------------------------------+ |
| |                                                                           | |
| |  • **Ganga (ગંગા)**                                                        | |
| |    Sacred Indian river; purifies the household       [ Select Name ]      | |
| |                                                                           | |
| |  • **Radha (રાધા)**                                                        | |
| |    Divine consort of Krishna; beloved and gentle     [ Select Name ]      | |
| |                                                                           | |
| |  • **Shubh (શુભ)**                                                         | |
| |    Auspicious omen; brings prosperity to the barn     [ Select Name ]      | |
| |                                                                           | |
| |  • **Kaveri (કાવેરી)**                                                     | |
| |    Perennial sacred river of bountiful waters         [ Select Name ]      | |
| |                                                                           | |
| +---------------------------------------------------------------------------+ |
| |  💡 Names auto-update when online • [ Enter Custom Name Manually ]        | |
| +---------------------------------------------------------------------------+ |
+-------------------------------------------------------------------------------+
```

---

#### Variant D: Calving Register Twin Naming Workflow

When twins are flagged during calving registration, the interface renders dual recommendation triggers that suggest culturally paired complementary names\[cite: 2, 3, 5, 6\].

```text
+-------------------------------------------------------------------------------+
|  CALF INFORMATION (TWIN BIRTH DETECTED)                                       |
+-------------------------------------------------------------------------------+
|  Mother: Ganga (GJ-101)                                                       |
|                                                                               |
|  CALF 1: FEMALE                             CALF 2: FEMALE                    |
|  +---------------------------------------+  +-------------------------------+ |
|  | Calf 1 Name: [ Yamuna               ] |  | Calf 2 Name: [ Saraswati    ] | |
|  | [ ✨ Suggest Twin Pair Names ✨ ]      |  | [ ✨ Suggest Twin Pair Names] | |
|  +---------------------------------------+  +-------------------------------+ |
|  AI paired suggestions: "Ganga's Twins -> Yamuna & Saraswati (River Sisters)" |
+-------------------------------------------------------------------------------+
```

---

### 2. Anatomical Specifications & Design System Tokens

- **Form Trigger Button:**
  - **Geometry:** Minimum 48px height (60dp in Field Mode) and 44×44px interactive touch boundary\[cite: 1, 3, 6, 35\].
  - **Visual Style:** Secondary Outline or Ghost button to avoid competing with primary form submission controls\[cite: 6, 25\].
  - **Iconography:** Sparkle icon (`✨`) for online AI mode; Smartphone/Device icon (`📱`) for offline fallback mode; Hourglass/Spinner (`⏳`) during active generation\[cite: 1, 2, 3, 4, 6\].
  - **Typography:** 14sp medium weight, rendering in **Noto Sans Gujarati** (for Gujarati) or **Inter** (for English/Hindi)\[cite: 1, 13, 21\].
- **Suggestion Modal Container:**
  - **Form Factor:** Slide-up Bottom Sheet on mobile viewports (<640px); Centered Dialog Modal (max-width 520px) on tablet viewports\[cite: 6, 7\].
  - **Z-Index & Elevation:** Positioned at `z-index: 150` with an 8dp elevation shadow and a 12px border radius\[cite: 3, 25\].
  - **Dismissal Actions:** Tap top-right `[ ✕ ]`, tap the darkened backdrop overlay, or use the hardware back button\[cite: 1, 4, 6\].
- **Item Row Layout:**
  - **Primary Label:** 18sp bold native script display of the suggested name\[cite: 1, 4, 6\].
  - **Semantic Subtitle:** 13sp regular text in Slate Gray (`#4B5563`) providing cultural context or mythological significance\[cite: 1, 4, 6\].
  - **Selection Target:** Full-width tappable row or dedicated `[ Use This Name ]` button triggering instant field injection\[cite: 1, 4, 6\].

---

### 3. Context Assembly & Prompt Construction

When invoked online, the client-side context engine gathers non-identifiable demographic variables before querying the Gemini API\[cite: 1, 2, 4, 6\]:

```text
               CLIENT-SIDE CONTEXT ASSEMBLY PIPELINE
┌───────────────────────────┬─────────────────────────────────────────────────┐
│ Input Vector              │ Source & Extraction Method                      │
├───────────────────────────┼─────────────────────────────────────────────────┤
│ Biological Gender         │ Form field: Male (♂) or Female (♀)              │
│ Species & Breed           │ Form field: Cow / Buffalo (Gir, Murrah, Kankrej)│
│ Temporal / Calendar Date  │ System Date: Identifies season & festivals      │
│ Geographical Origin       │ User Farm Profile: District & State (e.g. Anand)│
│ Maternal Lineage          │ Calving Form: Dam Name (for paired naming)      │
│ Twin Flag                 │ Calving Form: Single vs. Twin Birth             │
│ User Script Preference    │ App Settings: Gujarati, Hindi, or English       │
└───────────────────────────┴─────────────────────────────────────────────────┘
```

#### Naming Categories Considered by the Engine

1. **Hindu Deities & Mythological Figures:** Krishna, Gopal, Lakshmi, Radha, Nandini, Gauri, Parvati\[cite: 1, 3, 4, 11\].
2. **Sacred Rivers & Natural Elements:** Ganga, Yamuna, Godavari, Kaveri, Megha, Ravi, Bijli\[cite: 1, 3, 4, 18\].
3. **Auspicious Qualities & Virtues:** Mangal, Shubh, Anand, Veer, Kripa\[cite: 1, 4, 5, 21\].
4. **Gems & Precious Materials:** Hira, Moti, Ratna, Manik\[cite: 1, 4, 5, 21\].
5. **Seasonal & Festival Themes:** Names honoring upcoming festivals within the next 90 days (e.g., Diwali, Navratri, Holi, Makar Sankranti)\[cite: 1, 2, 4, 5, 21\].
6. **Phenotypic Attributes:** Coat color and physical markings (e.g., Gori for white cows, Kali/Shyama for dark buffaloes)\[cite: 3, 21\].

---

### 4. User Interaction Workflow

```text
  [1. USER OPENS "ADD ANIMAL" OR "CALVING" FORM]
                         │
                         ▼
  [2. SYSTEM MONITORS GENDER & SPECIES SELECTION]
  • Updates Suggestion Button state via navigator.onLine check:
    - Online:  [ ✨ Suggest Name ✨ (AI) ]
    - Offline: [ 📱 Suggest Name 📱 (Offline) ]
                         │
                         ▼
  [3. USER TAPS SUGGESTION BUTTON]
                         │
       ┌─────────────────┴─────────────────┐
       ▼                                   ▼
  [PATH A: ONLINE (API CALL)]         [PATH B: OFFLINE (FALLBACK)]
  • Sets state to "Generating... ⏳"   • Bypasses network immediately
  • Checks Tier 4 priority queue      • Loads `localStorage.ai_name_bank`
  • Compiles demographic prompt       • Filters 100 names by gender & species
  • Queries Gemini API                • Opens Offline Search Modal (<15ms)
  • Displays 5-8 names with meanings  • User searches or scrolls list
       │                                   │
       └─────────────────┬─────────────────┘
                         │
                         ▼
  [4. NAME SELECTION INTERACTION]
  • User reviews cultural meanings
  • Taps [ Use This Name ] or taps directly on row
  • 10ms haptic tap feedback confirms selection
  • Selected name auto-populates the "Animal Name" form input
  • Modal dismisses automatically
                         │
                         ▼
  [5. USER EDITABILITY & OVERRIDE]
  • Focus returns to the form
  • Farmer retains full freedom to edit, append digits, or type manually
```

1. **Button Presence:** The farmer navigates to create an animal or record a calf; the name input is optional, but the suggestion trigger is positioned adjacent to it\[cite: 1, 3, 7, 21\].
2. **One-Tap Generation:** Tapping the button immediately shows a loading spinner or brings up the offline modal\[cite: 1, 3, 4, 6\].
3. **Review & Selection:** The farmer browses 5 to 8 suggested names alongside their meanings\[cite: 1, 3, 4, 6\].
4. **Field Injection:** Tapping a name closes the dialog and writes the selected text directly into the `animal_name` field\[cite: 1, 3, 4, 6\].
5. **Manual Freedom:** The field remains a standard text box, allowing the user to add numbers (e.g., "Ganga-2") or overwrite it at any time\[cite: 1, 4, 7, 26\].

---

### 5. Offline Fallback & Background Freshness Engine

- **The 100-Name Local Bank (**`ai_name_bank`**):**
  - Stored in `localStorage` under the key `ai_name_bank` containing 100 curated names: 50 male and 50 female entries\[cite: 1, 2, 3, 4, 6\].
  - Each record includes the native string, Latin transliteration, gender tag, and brief significance\[cite: 1, 4, 5\].
- **The 15-Day Freshness Engine:**
  - To ensure offline suggestions remain seasonally relevant, a background service worker job executes every **15 days at 2:00 AM** local time if the device is connected to Wi-Fi/cellular data\[cite: 1, 2, 3, 4, 5, 6\].
  - It compiles the upcoming seasonal and festival calendar for the next 90 days, queries the Gemini API for a refreshed batch of 100 names, and overwrites `ai_name_bank`\[cite: 1, 2, 3, 4, 5, 6\].
  - A subtle notification confirms the refresh: *"Name suggestions refreshed ✨"*\[cite: 1, 4, 5, 6\].
- **Resource Optimization & Fair-Use Safeguards:**
  - Name suggestion requests operate on **Tier 4 (Low Priority)** in the background scheduling queue\[cite: 2, 6, 27\].
  - If the Gemini API experiences network delays exceeding 5 seconds, the request gracefully degrades to the local offline name bank, preventing UI hangs in the field\[cite: 2, 6, 27\].
- **User Customization (**`Settings > AI Features`**):**
  - **Master Toggle:** Enable/Disable AI Name Suggestions globally\[cite: 1, 4, 6, 18\].
  - **Auto-Update Toggle:** Enable/Disable the 15-day background cache refresh\[cite: 1, 4, 6, 18\].
  - **Thematic Checkboxes:** Prioritize specific categories (e.g., `Prefer traditional Hindu deity names`, `Prefer nature-based names`, `Prefer regional Gujarati names`, `Include festival context`)\[cite: 1, 2, 3, 4, 6, 18\].
  - **Manual Management:** Provides an `[ Update Name Bank Now ]` button and a `[ View Name Bank ]` browser\[cite: 1, 4, 6, 18\].
- **Data Privacy Assurance:**
  - Only generalized demographic metadata (species, gender, calendar date, district) is transmitted to the AI service\[cite: 1, 4, 6, 18, 21\].
  - No farm financial records, ear-tag sequences, milk yields, or owner names are ever attached to name generation payloads\[cite: 1, 4, 6, 18, 21\].