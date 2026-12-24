**User**: Based on the **Comprehensive Handoff Documents (V2.0 through V11.4.6)** and the **Architectural Libraries** overview, here is the complete numbered list of UI styling, components, and UX patterns/behaviors.

### **I. Global Design System & Styling**

1. **Color Palette (Primary):** Blue 600 (#2563EB) for main actions; Blue 700 (#1E40AF) for hover/active states; Blue 100 (#DBEAFE) for backgrounds/subtle highlights.
2. **Alert Colors:** Red (#DC2626) for Overdue/Critical; Orange (#EA580C) for Due Today; Yellow (#CA8A04) for Upcoming; Green (#16A34A) for Success/Healthy.
3. **Neutral Colors:** White (#FFFFFF) background; Gray 50 (#F9FAFB) for surfaces/cards; Gray 200 (#E5E7EB) for borders; Gray 900 (#111827) for primary text.
4. **Typography:** Inter font for English/Numbers; Noto Sans Gujarati for Gujarati text; Noto Sans Devanagari for Hindi text.
5. **Font Scaling:** Mobile-first scale ranging from Extra Small (12px captions) to 4XL (36px display numbers).
6. **Spacing Scale:** Based on a 4px unit (4, 8, 12, 16, 20, 24, 32, 48, 64px).
7. **Touch Targets:** Minimum 44x44px for all interactive elements; preferred 48x48px.
8. **Border Radius:** 2px for badges; 4px for inputs; 8px for cards; 12px for FAB and modals; 9999px for circles.
9. **Shadows:** Progressive levels from subtle (cards) to prominent (FAB).
10. **Focus Indicators:** 2px solid Primary Blue outline with 2px offset for keyboard navigation.

### **II. Navigation Components**

11. **Fixed Header (60px):** Contains Hamburger Menu, App Logo, Search Icon, AI Icon, Notification Bell, and Settings Gear.
12. **Hamburger Menu (Drawer):** Slide-in navigation (280px mobile) with a non-collapsible profile header and 8 collapsible menu sections.
13. **Bottom Navigation Bar (56px):** Five tabs (Home, Animals, Events, Finance, AI) with active/inactive states and notification badges.
14. **Context-Aware FAB:** Floating Action Button (56px/64px) that changes icon and function based on the active screen (e.g., "Plus" on Dashboard, "Syringe" on Vaccination List).
15. **Quick Actions Overlay:** A grid menu of 12 customizable icons/labels appearing when the FAB is tapped on general screens.

### **III. Dashboard Components**

16. **Herd Summary Cards:** 2x2 grid or 4-column layout displaying total counts for Cows, Buffaloes, Heifers, etc..
17. **Herd Count Cards (V6.1+):** 6-card grid displaying live counts for Cows, Buffaloes, Heifers, Weaners, Calves, and Bulls.
18. **Fertility Summary Grid:** Six equal-sized tappable cards (Pregnant, Milking, Dry, Open, Barren, Heifer) with icons and color coding.
19. **Alert Cards:** Cards featuring a priority color border (Red/Orange/Yellow), Alert Type title, Animal Name, and Quick Action buttons.
20. **Recent Activity Timeline:** Vertical timeline with color-coded circular icons (40px) and relative timestamps (e.g., "2 hours ago").
21. **Quick Navigation Buttons:** Horizontal scrollable row of equal-width cards for fast access to specific lists.
22. **AI Insights Cards:** Rotating cards (Performance, Action Needed, Opportunity) with "Dismiss" options, displayed below alerts.
23. **Incomplete Records Widget:** A Settings-based dashboard showing counts of records missing optional fields (e.g., "15 Vaccinations missing costs").

### **IV. Animal Profile & List Components**

24. **Animal List Card:** Displays Photo thumbnail (80x80px), Name (Bold 18px), Tag, Status chips, and a color-coded Alert Indicator dot.
25. **Profile Header:** Compact header with circular photo, Name/Tag, Species Badge, and key status stats (Status, State, Lactation, Group).
26. **Expandable Profile Cards:** Seven collapsible sections (Current Status, Active Alerts, Basic Info, Breeding, Health, Offspring, Timeline).
27. **Health Score Display:** Large circular progress indicator (0-100) with color gradients and expandable breakdown of contributing factors.
28. **Active Filters Bar:** Horizontal scrollable row of chips showing applied filters with "Clear All" button.
29. **Tappable Parent Links:** Links in the Basic Info card that navigate directly to the Mother or Father's profile.

### **V. Form & Data Entry Components**

30. **Entry Mode Toggle:** Segmented control to switch between "Quick Entry" (required fields only) and "Detailed Entry" (all fields).
31. **Smart Input Fields:** Inputs with inline units (kg, L, ₹) and validation states (Green check/Red border).
32. **Date Picker:** Native picker with logic to prevent future dates where applicable.
33. **Searchable Dropdown:** Select inputs with type-to-filter functionality.
34. **Multi-Select Chips:** Buttons for selecting attributes like Production Stage (e.g., Milking + Pregnant).
35. **AI Name Suggestion Button:** "Suggest Name ✨" button inside Animal Name input that triggers an AI generation modal.
36. **Photo Upload Button:** Triggers camera/gallery with thumbnail preview and remove option.
37. **Milk Calculator Dialog:** A modal for the "Sold-First" method, calculating total milk based on Sold + Calf + Home consumption.
38. **Receipt Scanning Overlay:** Full-screen camera view with alignment guidelines for OCR processing.
39. **SMS Paste Dialog:** Text area for pasting cooperative SMS messages with "Parse & Import" action.

### **VI. Search & Filtering Components**

40. **Search Overlay:** Full-screen interface with tabs for Text, Voice, and QR Scanner.
41. **Voice Search Interface:** Visual pulsing indicator while listening, with "Try again" fallback for errors.
42. **QR/Barcode Scanner:** Camera overlay with a viewfinder box for scanning ear tags.
43. **Filter Panel:** Slide-in (mobile) or modal (desktop) panel with multi-select checkboxes, date ranges, and sliders.
44. **Sort Dropdown:** Menu for sorting lists by Date, Name, Priority, or Cost.
45. **Cost Range Slider:** Dual-handle slider to filter records by financial amount.

### **VII. Interactive UX Patterns & Behaviors**

46. **Offline-First Sync:** Instant local writes (IndexedDB) with background synchronization and visual status indicators (e.g., "Syncing...", "Synced").
47. **Validation Feedback:**
    - **Hard Block:** Red error messages for biological impossibilities (e.g., Milking a Bull).
    - **Warning:** Yellow/Orange banners for unusual data (e.g., Milk yield > 30% variance) that allow override.
48. **Universal Alert Dismissal:** All 14 alert types are dismissible with a mandatory "Reason" dropdown to prevent alert fatigue.
49. **Snooze Functionality:** Options to hide alerts for 1 day, 3 days, or until the next cycle.
50. **Auto-Save/Drafts:** Forms auto-save progress to localStorage to prevent data loss on navigation.
51. **Skeleton Loaders:** Shimmering gray shapes displayed while data is loading.
52. **Toast Notifications:** Transient success messages (e.g., "Cow Saved ✓") appearing at the bottom of the screen.
53. **Confirmation Dialogs:** Modals for destructive actions like "Delete Animal" or "Discard Changes".
54. **Long-Press Actions:** Long-press on lists triggers "Selection Mode" for bulk actions (Delete, Export).
55. **AI Fallbacks:** If AI is offline/busy, the UI gracefully degrades to rule-based logic (e.g., offline name bank, decision trees).
56. **Scroll-to-Error:** On form submit, the screen automatically scrolls to the first invalid field.
57. **Empty States:** Friendly illustrations and "Add First \[Item\]" buttons when lists are empty.
58. **PWA Install Prompts:** Three-tier prompts: Subtle banner (visit 1), Modal (visit 3), and Settings button (always).

**Gemini**: Based on the **Comprehensive Handoff Documents (V2.0 through V11.4.6)** and the **Architectural Libraries** overview, here is the complete numbered list of UI styling, components, and UX patterns/behaviors.

### **I. Global Design System & Styling**

1. **Color Palette (Primary):** Blue 600 (#2563EB) for main actions; Blue 700 (#1E40AF) for hover/active states; Blue 100 (#DBEAFE) for backgrounds/subtle highlights.
2. **Alert Colors:** Red (#DC2626) for Overdue/Critical; Orange (#EA580C) for Due Today; Yellow (#CA8A04) for Upcoming; Green (#16A34A) for Success/Healthy.
3. **Neutral Colors:** White (#FFFFFF) background; Gray 50 (#F9FAFB) for surfaces/cards; Gray 200 (#E5E7EB) for borders; Gray 900 (#111827) for primary text.
4. **Typography:** Inter font for English/Numbers; Noto Sans Gujarati for Gujarati text; Noto Sans Devanagari for Hindi text.
5. **Font Scaling:** Mobile-first scale ranging from Extra Small (12px captions) to 4XL (36px display numbers).
6. **Spacing Scale:** Based on a 4px unit (4, 8, 12, 16, 20, 24, 32, 48, 64px).
7. **Touch Targets:** Minimum 44x44px for all interactive elements; preferred 48x48px.
8. **Border Radius:** 2px for badges; 4px for inputs; 8px for cards; 12px for FAB and modals; 9999px for circles.
9. **Shadows:** Progressive levels from subtle (cards) to prominent (FAB).
10. **Focus Indicators:** 2px solid Primary Blue outline with 2px offset for keyboard navigation.

### **II. Navigation Components**

11. **Fixed Header (60px):** Contains Hamburger Menu, App Logo, Search Icon, AI Icon, Notification Bell, and Settings Gear.
12. **Hamburger Menu (Drawer):** Slide-in navigation (280px mobile) with a non-collapsible profile header and 8 collapsible menu sections.
13. **Bottom Navigation Bar (56px):** Five tabs (Home, Animals, Events, Finance, AI) with active/inactive states and notification badges.
14. **Context-Aware FAB:** Floating Action Button (56px/64px) that changes icon and function based on the active screen (e.g., "Plus" on Dashboard, "Syringe" on Vaccination List).
15. **Quick Actions Overlay:** A grid menu of 12 customizable icons/labels appearing when the FAB is tapped on general screens.

### **III. Dashboard Components**

16. **Herd Summary Cards:** 2x2 grid or 4-column layout displaying total counts for Cows, Buffaloes, Heifers, etc..
17. **Herd Count Cards (V6.1+):** 6-card grid displaying live counts for Cows, Buffaloes, Heifers, Weaners, Calves, and Bulls.
18. **Fertility Summary Grid:** Six equal-sized tappable cards (Pregnant, Milking, Dry, Open, Barren, Heifer) with icons and color coding.
19. **Alert Cards:** Cards featuring a priority color border (Red/Orange/Yellow), Alert Type title, Animal Name, and Quick Action buttons.
20. **Recent Activity Timeline:** Vertical timeline with color-coded circular icons (40px) and relative timestamps (e.g., "2 hours ago").
21. **Quick Navigation Buttons:** Horizontal scrollable row of equal-width cards for fast access to specific lists.
22. **AI Insights Cards:** Rotating cards (Performance, Action Needed, Opportunity) with "Dismiss" options, displayed below alerts.
23. **Incomplete Records Widget:** A Settings-based dashboard showing counts of records missing optional fields (e.g., "15 Vaccinations missing costs").

### **IV. Animal Profile & List Components**

24. **Animal List Card:** Displays Photo thumbnail (80x80px), Name (Bold 18px), Tag, Status chips, and a color-coded Alert Indicator dot.
25. **Profile Header:** Compact header with circular photo, Name/Tag, Species Badge, and key status stats (Status, State, Lactation, Group).
26. **Expandable Profile Cards:** Seven collapsible sections (Current Status, Active Alerts, Basic Info, Breeding, Health, Offspring, Timeline).
27. **Health Score Display:** Large circular progress indicator (0-100) with color gradients and expandable breakdown of contributing factors. \[Image of circular progress bar ui design\]
28. **Active Filters Bar:** Horizontal scrollable row of chips showing applied filters with "Clear All" button.
29. **Tappable Parent Links:** Links in the Basic Info card that navigate directly to the Mother or Father's profile.

### **V. Form & Data Entry Components**

30. **Entry Mode Toggle:** Segmented control to switch between "Quick Entry" (required fields only) and "Detailed Entry" (all fields).
31. **Smart Input Fields:** Inputs with inline units (kg, L, ₹) and validation states (Green check/Red border).
32. **Date Picker:** Native picker with logic to prevent future dates where applicable.
33. **Searchable Dropdown:** Select inputs with type-to-filter functionality.
34. **Multi-Select Chips:** Buttons for selecting attributes like Production Stage (e.g., Milking + Pregnant).
35. **AI Name Suggestion Button:** "Suggest Name ✨" button inside Animal Name input that triggers an AI generation modal.
36. **Photo Upload Button:** Triggers camera/gallery with thumbnail preview and remove option.
37. **Milk Calculator Dialog:** A modal for the "Sold-First" method, calculating total milk based on Sold + Calf + Home consumption.
38. **Receipt Scanning Overlay:** Full-screen camera view with alignment guidelines for OCR processing.
39. **SMS Paste Dialog:** Text area for pasting cooperative SMS messages with "Parse & Import" action.

### **VI. Search & Filtering Components**

40. **Search Overlay:** Full-screen interface with tabs for Text, Voice, and QR Scanner.
41. **Voice Search Interface:** Visual pulsing indicator while listening, with "Try again" fallback for errors.
42. **QR/Barcode Scanner:** Camera overlay with a viewfinder box for scanning ear tags.
43. **Filter Panel:** Slide-in (mobile) or modal (desktop) panel with multi-select checkboxes, date ranges, and sliders.
44. **Sort Dropdown:** Menu for sorting lists by Date, Name, Priority, or Cost.
45. **Cost Range Slider:** Dual-handle slider to filter records by financial amount.

### **VII. Interactive UX Patterns & Behaviors**

46. **Offline-First Sync:** Instant local writes (IndexedDB) with background synchronization and visual status indicators (e.g., "Syncing...", "Synced").
47. **Validation Feedback:**
    - **Hard Block:** Red error messages for biological impossibilities (e.g., Milking a Bull).
    - **Warning:** Yellow/Orange banners for unusual data (e.g., Milk yield > 30% variance) that allow override.
48. **Universal Alert Dismissal:** All 14 alert types are dismissible with a mandatory "Reason" dropdown to prevent alert fatigue.
49. **Snooze Functionality:** Options to hide alerts for 1 day, 3 days, or until the next cycle.
50. **Auto-Save/Drafts:** Forms auto-save progress to localStorage to prevent data loss on navigation.
51. **Skeleton Loaders:** Shimmering gray shapes displayed while data is loading.
52. **Toast Notifications:** Transient success messages (e.g., "Cow Saved ✓") appearing at the bottom of the screen.
53. **Confirmation Dialogs:** Modals for destructive actions like "Delete Animal" or "Discard Changes".
54. **Long-Press Actions:** Long-press on lists triggers "Selection Mode" for bulk actions (Delete, Export).
55. **AI Fallbacks:** If AI is offline/busy, the UI gracefully degrades to rule-based logic (e.g., offline name bank, decision trees).
56. **Scroll-to-Error:** On form submit, the screen automatically scrolls to the first invalid field.
57. **Empty States:** Friendly illustrations and "Add First \[Item\]" buttons when lists are empty.
58. **PWA Install Prompts:** Three-tier prompts: Subtle banner (visit 1), Modal (visit 3), and Settings button (always).

---

### **Would you like me to...**

Generate a specific **CSS/Tailwind configuration file** representing the "Global Design System" (colors, fonts, shadows) so you can drop it directly into your project?

**User**: Based on the Comprehensive Handoff Documents (V11.4.6, V11.4.5, V9.0) and the specific **Design System Document (Source 24)**, here is the complete numbered list of UI styling, components, elements, and UX patterns/behaviors.

### **I. Global Design System & Styling**

1. **Theme Architecture:**
   - **Sunlight Mode:** High-contrast theme for outdoor visibility (default 6 AM - 8 PM), avoiding light grey text.
   - **Night Vision Mode:** Monochromatic red scheme for scotopic vision preservation (4-6 AM or manual toggle).
   - **Standard Mode:** Balanced theme for indoor/office use.
2. **Color Palette (Sunlight/Standard):**
   - **Primary Brand:** Blue 600 (#2563EB) for buttons, active states, links.
   - **Primary Dark:** Blue 700 (#1E40AF) for hover/press states.
   - **Backgrounds:** White (#FFFFFF) for main pages; Gray 50 (#F9FAFB) for cards/surfaces.
   - **Text:** Gray 900 (#111827) for primary text; Gray 500 (#6B7280) for secondary text.
3. **Semantic & Alert Colors:**
   - **Critical/Overdue:** Red 400 (#F87171) background / Red 600 (#DC2626) text/border.
   - **Important/Due Today:** Orange 400 (#FB923C) background / Orange 600 (#EA580C) text/border.
   - **Upcoming/Warning:** Yellow 300 (#FDE047) background / Yellow 600 (#CA8A04) text/border.
   - **Success/Good:** Green 400 (#4ADE80) background / Green 600 (#16A34A) text/border.
4. **Typography:**
   - **Primary Font:** Inter (with system fallbacks).
   - **Local Scripts:** Noto Sans Gujarati (Gujarati), Noto Sans Devanagari (Hindi).
   - **Data/Numbers:** Roboto Mono (monospace) for tabular data to ensure alignment.
5. **Type Scale:** Mobile-first scale ranging from `text-xs` (12px captions) to `text-4xl` (36px display numbers).
6. **Spacing System:** Based on a 4-pixel base unit (4, 8, 12, 16, 20, 24, 32, 40, 48, 64px).
7. **Touch Targets:**
   - **Minimum:** 44x44px (Standard).
   - **Field-Optimized:** 60x60dp for gloved hands in barn conditions.
   - **Buffer:** 16dp non-interactive buffer between elements.
8. **Borders & Radius:**
   - **Small:** 2px (badges).
   - **Default:** 4px (inputs, cards).
   - **Large:** 8px (modals).
   - **Extra Large:** 12px (FAB).
   - **Full:** 9999px (Circular avatars/badges).
9. **Shadows:** Progressive depth levels; shadows are replaced by borders in "Sunlight Mode" for better visibility.

### **II. Navigation Components**

10. **Fixed Header (60px):** Always visible top bar containing Hamburger Menu, App Logo, Search Icon, AI Icon, Notification Bell, and Settings Gear.
11. **Hamburger Menu (Drawer):** Slide-in navigation (280px mobile) with a non-collapsible profile header and 8 collapsible menu sections.
12. **Bottom Navigation Bar (56px):** Five equal-width tabs (Home, Animals, Events, Finance, AI) with active/inactive states and notification badges.
13. **Context-Aware FAB:** Floating Action Button (56px/64px) that changes icon and function based on the active screen (e.g., "+" on Dashboard, "Syringe" on Vaccination List).
14. **Quick Actions Overlay:** A full-screen grid menu of 12 customizable action cards (Icon + Label) triggered by the FAB on the Dashboard.
15. **Breadcrumb Navigation:** Text links (e.g., "Animals > Ganga") in the header for deeper navigation contexts.

### **III. Dashboard & Summary Components**

16. **Herd Count Cards:** A grid of 6 cards (3 columns × 2 rows) displaying large counts for specific animal categories (e.g., Cows, Calves) with icons and background colors.
17. **Fertility Summary Cards:** 3x2 grid of color-coded cards showing counts for production stages (Pregnant, Milking, Dry, etc.).
18. **Alert Cards:** Cards featuring a priority color left-border (Red/Orange/Yellow), Alert Type title, Animal Name, Due Date, and quick action buttons.
19. **Activity Timeline Cards:** Vertical list of compact cards showing Activity Icon, Description, Animal Name, and Relative Timestamp.
20. **Quick Navigation Buttons:** Horizontal scrollable row of equal-width buttons/cards for fast access to specific modules.
21. **AI Insights Cards:** Rotating cards (Performance, Action Needed, Opportunity) with "Dismiss" options, displayed in a dedicated dashboard section.
22. **Sync Status Indicator:** Visual indicators (Green check, Orange spinner, Red warning) in the header showing cloud synchronization status.

### **IV. Animal Profile & List Components**

23. **Animal List Card:** Displays Photo thumbnail (80x80px), Name (Bold 18px), Tag, Status chips, and a color-coded Alert Indicator dot (top-right).
24. **Profile Header (Compact):** Centered circular photo, Name/Tag, Species Badge, and key status stats (Status, State, Lactation, Group).
25. **Expandable Profile Cards:** Seven collapsible sections (Current Status, Active Alerts, Basic Info, Breeding, Health, Offspring, Timeline) with chevron indicators.
26. **Health Score Display:** Large circular progress indicator (0-100) with color gradients (Green/Yellow/Red) and status text.
27. **Quick Action Context Menu:** A list of actions (View Profile, Record Heat, etc.) accessed via long-press on a card.
28. **Filter Chips:** Horizontal scrollable row of removable chips displaying active filters (e.g., "Type: Cow", "Status: Active").
29. **Timeline Entry:** Date-grouped list items showing Icon, Activity Type, Details, and Source Badge (Manual/Voice/AI/Auto).

### **V. Form & Data Entry Components**

30. **Entry Mode Toggle:** Segmented control to switch between "Quick Entry" (essential fields) and "Detailed Entry" (all fields).
31. **Smart Input Fields:** Text/Numeric inputs with floating labels, inline units (kg, L, ₹), and validation error text.
32. **Searchable Dropdowns:** Select inputs with type-to-filter functionality and virtual scrolling for large lists.
33. **Multi-Select Chips:** Tappable buttons for selecting attributes like Production Stage (e.g., Milking + Pregnant).
34. **AI Name Suggestion Button:** A "Suggest Name ✨" button inside the Animal Name input that triggers an AI generation modal.
35. **Photo Upload Button:** Triggers camera/gallery selection with thumbnail preview and removal options.
36. **Milk Calculator Box:** A visual container with "Morning/Evening" inputs that updates a "Total Daily" display in real-time.
37. **Read-Only Calculation Display:** A prominent box showing auto-calculated totals (e.g., Total Milk Produced) with a lock icon to indicate non-editability.
38. **Source Attribution Badge:** A visual badge on forms/records indicating if data came from Manual Entry, Voice, AI, or Auto-Generation.

### **VI. Search, AI & Utility Components**

39. **Search Overlay:** Full-screen interface with tabs for Text, Voice (pulsing mic), and QR Scanner.
40. **AI Chat Interface:** A conversational UI with message bubbles, quick reply chips, and a bottom input area supporting text, voice, and image attachments.
41. **Offline Assistant Modal:** A fallback modal that appears when AI is accessed offline, offering static FAQs and calculators.
42. **Voice Input State:** Visual feedback including a pulsing microphone icon and real-time text transcription.
43. **Filter Panel:** Slide-in (mobile) or modal (tablet) panel with collapsible sections for advanced filtering.
44. **Sort Dropdown:** Menu for sorting lists by various metrics (Name, Date, Cost, Priority).

### **VII. UX Patterns & Behaviors**

45. **Offline-First Interaction:** All writes go to IndexedDB instantly (0ms latency); sync happens in the background. No "offline" error blocking.
46. **Universal Alert Dismissibility:** Users can dismiss any alert (except Dehorning for females) with a mandatory "Reason" selection to prevent alert fatigue.
47. **Three-Phase Dry Period Alerts:** Alerts transition from "Preparation" (Yellow) to "Active" (Orange) to "Dry" (Green) with logic to respect user dismissals.
48. **Conflict Resolution UI:** A split-screen dialog showing "Your Change" vs. "Cloud Change" when sync conflicts occur, allowing field-level merging.
49. **Pull-to-Refresh:** Swipe down gesture on lists to trigger a local data refresh and background sync check.
50. **Infinite Scroll:** Automatically loads more content as the user scrolls to the bottom of lists (Animal List, Activity Timeline).
51. **Skeleton Loading:** Shimmering gray shapes displayed while data is loading to reduce perceived latency.
52. **Toast Notifications:** Transient success/error messages (e.g., "Animal Saved ✓") appearing at the bottom of the screen.
53. **PWA Install Prompts:** A hybrid strategy using a subtle banner on first visit and a full modal after engagement benchmarks are met.
54. **Long-Press Actions:** Triggering "Selection Mode" or "Context Menus" via long-press on cards.
55. **Empty States:** Friendly illustrations and actionable buttons (e.g., "Add First Animal") displayed when no data exists.
56. **Context-Aware Help:** AI suggestions and "Tips" that change based on the specific screen the user is viewing.

**Gemini**: Based on the **Comprehensive Handoff Documents (V2.0 through V11.4.6)** and the **Architectural Libraries** overview, here is the organized and visualized list of UI styling, components, and UX patterns/behaviors for the application.

### **I. Global Design System & Styling**

1. **Color Palette (Primary):** Blue 600 (#2563EB) for main actions; Blue 700 (#1E40AF) for hover/active states; Blue 100 (#DBEAFE) for backgrounds/subtle highlights.
2. **Alert Colors:** Red (#DC2626) for Overdue/Critical; Orange (#EA580C) for Due Today; Yellow (#CA8A04) for Upcoming; Green (#16A34A) for Success/Healthy.
3. **Neutral Colors:** White (#FFFFFF) background; Gray 50 (#F9FAFB) for surfaces/cards; Gray 200 (#E5E7EB) for borders; Gray 900 (#111827) for primary text.
4. **Typography:** Inter font for English/Numbers; Noto Sans Gujarati for Gujarati text; Noto Sans Devanagari for Hindi text.
5. **Font Scaling:** Mobile-first scale ranging from Extra Small (12px captions) to 4XL (36px display numbers).
6. **Spacing Scale:** Based on a 4px unit (4, 8, 12, 16, 20, 24, 32, 48, 64px).
7. **Touch Targets:** Minimum **44x44px** for all interactive elements; preferred **48x48px**.
8. **Border Radius:** 2px for badges; 4px for inputs; 8px for cards; 12px for FAB and modals; 9999px for circles.
9. **Shadows:** Progressive levels from subtle (cards) to prominent (FAB).
10. **Focus Indicators:** 2px solid Primary Blue outline with 2px offset for keyboard navigation.

---

### **II. Navigation Components**

11. **Fixed Header (60px):** Contains Hamburger Menu, App Logo, Search Icon, AI Icon, Notification Bell, and Settings Gear.
12. **Hamburger Menu (Drawer):** Slide-in navigation (280px mobile) with a non-collapsible profile header and 8 collapsible menu sections.
13. **Bottom Navigation Bar (56px):** Five tabs (Home, Animals, Events, Finance, AI) with active/inactive states and notification badges.
14. **Context-Aware FAB:** Floating Action Button (56px/64px) that changes icon and function based on the active screen (e.g., "Plus" on Dashboard, "Syringe" on Vaccination List).
15. **Quick Actions Overlay:** A grid menu of 12 customizable icons/labels appearing when the FAB is tapped on general screens.

---

### **III. Dashboard Components**

16. **Herd Summary Cards:** 2x2 grid or 4-column layout displaying total counts for Cows, Buffaloes, Heifers, etc.
17. **Herd Count Cards (V6.1+):** 6-card grid displaying live counts for Cows, Buffaloes, Heifers, Weaners, Calves, and Bulls.
18. **Fertility Summary Grid:** Six equal-sized tappable cards (Pregnant, Milking, Dry, Open, Barren, Heifer) with icons and color coding.
19. **Alert Cards:** Cards featuring a priority color border (Red/Orange/Yellow), Alert Type title, Animal Name, and Quick Action buttons.
20. **Recent Activity Timeline:** Vertical timeline with color-coded circular icons (40px) and relative timestamps (e.g., "2 hours ago").
21. **Quick Navigation Buttons:** Horizontal scrollable row of equal-width cards for fast access to specific lists.
22. **AI Insights Cards:** Rotating cards (Performance, Action Needed, Opportunity) with "Dismiss" options, displayed below alerts.
23. **Incomplete Records Widget:** A Settings-based dashboard showing counts of records missing optional fields (e.g., "15 Vaccinations missing costs").

---

### **IV. Animal Profile & List Components**

24. **Animal List Card:** Displays Photo thumbnail (80x80px), Name (Bold 18px), Tag, Status chips, and a color-coded Alert Indicator dot.
25. **Profile Header:** Compact header with circular photo, Name/Tag, Species Badge, and key status stats (Status, State, Lactation, Group).
26. **Expandable Profile Cards:** Seven collapsible sections (Current Status, Active Alerts, Basic Info, Breeding, Health, Offspring, Timeline).
27. **Health Score Display:** Large circular progress indicator (0-100) with color gradients and expandable breakdown of contributing factors. \[Image of circular progress bar ui design\]
28. **Active Filters Bar:** Horizontal scrollable row of chips showing applied filters with "Clear All" button.
29. **Tappable Parent Links:** Links in the Basic Info card that navigate directly to the Mother or Father's profile.

---

### **V. Form & Data Entry Components**

30. **Entry Mode Toggle:** Segmented control to switch between "Quick Entry" (required fields only) and "Detailed Entry" (all fields).
31. **Smart Input Fields:** Inputs with inline units (kg, L, ₹) and validation states (Green check/Red border).
32. **Date Picker:** Native picker with logic to prevent future dates where applicable.
33. **Searchable Dropdown:** Select inputs with type-to-filter functionality.
34. **Multi-Select Chips:** Buttons for selecting attributes like Production Stage (e.g., Milking + Pregnant).
35. **AI Name Suggestion Button:** "Suggest Name ✨" button inside Animal Name input that triggers an AI generation modal.
36. **Photo Upload Button:** Triggers camera/gallery with thumbnail preview and remove option.
37. **Milk Calculator Dialog:** A modal for the "Sold-First" method, calculating total milk based on Sold + Calf + Home consumption.
38. **Receipt Scanning Overlay:** Full-screen camera view with alignment guidelines for OCR processing.
39. **SMS Paste Dialog:** Text area for pasting cooperative SMS messages with "Parse & Import" action.

---

### **VI. Search & Filtering Components**

40. **Search Overlay:** Full-screen interface with tabs for Text, Voice, and QR Scanner.
41. **Voice Search Interface:** Visual pulsing indicator while listening, with "Try again" fallback for errors.
42. **QR/Barcode Scanner:** Camera overlay with a viewfinder box for scanning ear tags.
43. **Filter Panel:** Slide-in (mobile) or modal (desktop) panel with multi-select checkboxes, date ranges, and sliders.
44. **Sort Dropdown:** Menu for sorting lists by Date, Name, Priority, or Cost.
45. **Cost Range Slider:** Dual-handle slider to filter records by financial amount.

---

### **VII. Interactive UX Patterns & Behaviors**

46. **Offline-First Sync:** Instant local writes (IndexedDB) with background synchronization and visual status indicators (e.g., "Syncing...", "Synced").
47. **Validation Feedback:**
    - **Hard Block:** Red error messages for biological impossibilities (e.g., Milking a Bull).
    - **Warning:** Yellow/Orange banners for unusual data (e.g., Milk yield > 30% variance) that allow override.
48. **Universal Alert Dismissal:** All 14 alert types are dismissible with a mandatory "Reason" dropdown to prevent alert fatigue.
49. **Snooze Functionality:** Options to hide alerts for 1 day, 3 days, or until the next cycle.
50. **Auto-Save/Drafts:** Forms auto-save progress to localStorage to prevent data loss on navigation.
51. **Skeleton Loaders:** Shimmering gray shapes displayed while data is loading.
52. **Toast Notifications:** Transient success messages (e.g., "Cow Saved ✓") appearing at the bottom of the screen.
53. **Confirmation Dialogs:** Modals for destructive actions like "Delete Animal" or "Discard Changes".
54. **Long-Press Actions:** Long-press on lists triggers "Selection Mode" for bulk actions (Delete, Export).
55. **AI Fallbacks:** If AI is offline/busy, the UI gracefully degrades to rule-based logic (e.g., offline name bank, decision trees).
56. **Scroll-to-Error:** On form submit, the screen automatically scrolls to the first invalid field.
57. **Empty States:** Friendly illustrations and "Add First \[Item\]" buttons when lists are empty.
58. **PWA Install Prompts:** Three-tier prompts: Subtle banner (visit 1), Modal (visit 3), and Settings button (always).

---

### **Would you like me to...**

Generate a specific **CSS/Tailwind configuration file** representing the "Global Design System" (colors, fonts, shadows) so you can drop it directly into your project?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V11.4)**, the Global Design System for Dairy Sathi is architected under a **"Field-First Design"** philosophy. This approach prioritizes usability in rural environments—specifically intense sunlight, low-light barn conditions, and usage by farmers wearing gloves or having varying digital literacy,.

Here is the comprehensive breakdown of the Global Design System & Styling:

### 1. Theming & Environmental Adaptation

The system employs a dynamic theming engine designed for specific environmental constraints rather than aesthetic preference alone.

- **Sunlight Mode (Default):** Active from 6 AM to 8 PM. It utilizes a high-contrast palette for outdoor visibility. It strictly forbids the use of light grey text or pure white text on light backgrounds to ensure readability in glare.
- **Night Vision Mode:** Active from 4 AM to 6 AM (or manual toggle). This uses a **Monochromatic Red Scheme** to preserve the farmer's scotopic (low-light) vision while working in dark barns. In this mode, shadows are removed entirely, relying on borders for component separation.
- **Standard Mode:** A balanced theme for indoor/office use.

### 2. Touch Targets & Interaction ("Gloved-Hand" Standard)

To accommodate farmers working with gloves or in rough conditions, the system enforces interaction standards significantly larger than typical mobile apps.

- **Minimum Target Size:** All interactive elements must meet a **60dp** minimum touch target (larger than the standard 44dp/48dp),.
- **Buffer Zones:** Elements placed within 60dp of each other must have a 16dp non-interactive buffer to prevent mis-taps.
- **List Items:** All list rows have a minimum height of **72dp**.

### 3. Typography & Data Presentation

The typography system is designed to handle multi-lingual content (Gujarati, Hindi, English) and financial precision.

- **Font Families:**
  - **Primary UI:** *Inter* (for clean readability),.
  - **Regional Scripts:** *Noto Sans Gujarati* (for native script support),.
  - **Data & Numbers:** *Roboto Mono* is strictly enforced for all tabular data (milk records, financial tables) to ensure decimal alignment,.
- **Scale:** The type scale is mobile-first, ranging from 12sp (captions) to 36sp (large display numbers).
- **Contrast:** Critical data (like Cow Tags and Amounts) must maintain a **7:1 contrast ratio**, exceeding standard accessibility requirements,.

### 4. Color Semantics

Colors are used strictly for functional communication, never just for decoration.

- **Primary Action:** **Orange** (`--action-primary`) is used for Floating Action Buttons (FABs) and primary Calls to Action (CTAs) for high visibility.
- **Status Colors:**
  - **Green:** Healthy, Success, Income,.
  - **Red:** Critical, Overdue, Expense, Danger,.
  - **Orange:** Important, Due Today,.
  - **Yellow:** Upcoming, Warning, Caution,.
  - **Blue:** Informational, Neutral.

### 5. Iconography

Icons follow specific rules to ensure clarity in bright sunlight.

- **Style:** **Filled** icons are used for active/selected states (easier to see in sunlight), while **Outlined** icons (with a minimum 2px stroke) are used for inactive states,.
- **Labels:** Icons are rarely used alone; they must be paired with text labels for critical actions to aid users with lower digital literacy.
- **Consistency:** Domain-specific icons are standardized (e.g., a "Milk Drop" always represents production).

### 6. Animation & Motion

Motion is functional ("Field-First Motion") rather than decorative, designed for low-end devices common in rural areas.

- **Performance:** Animations are subtle and fast to ensure they do not delay critical workflows.
- **Optimization:** The system respects the user's OS-level "Reduce Motion" setting to save battery and improve performance on budget devices.
- **Feedback:** Visual feedback (like button presses or skeleton shimmers) is used to confirm interactions instantly, crucial for the offline-first experience.

### 7. Layout & Responsiveness

The layout adapts to the device size to maximize data density without clutter.

- **Mobile (<640px):** Single column, full-width cards, vertical stacking,.
- **Tablet (640-1024px):** Two-column grids for lists, side-by-side forms (label | input),.
- **Desktop (1024px+):** Three-column dashboard grids, persistent sidebars, and hover actions,.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V11.4)**, here is the unified, definitive numbered list of UI styling, components, and UX behaviors.

This list integrates the **"Field-First"** architectural philosophy, overriding previous generic standards to ensure the application thrives in rural Indian environments (sunlight, night barns, gloved usage).

### **I. Global Design System & Field-First Styling**

1. **Adaptive Theming Engine:**
   - **Sunlight Mode (Default 6 AM - 8 PM):** High-contrast "Light Mode" forbidding light grey text; optimized for glare.
   - **Night Vision Mode (4 AM - 6 AM/Manual):** Monochromatic **Red Scheme** to preserve scotopic vision; shadows removed in favor of high-contrast borders.
2. **Color Palette (Functional):**
   - **Primary Action:** **Orange** (`--action-primary`) for FABs and primary CTAs (highest visibility against dirt/greenery).
   - **Status Colors:** Red (Critical/Expense), Green (Healthy/Income), Yellow (Warning), Blue (Neutral/Info).
   - **Contrast Standard:** Strict **7:1 contrast ratio** for critical data (Tag Numbers, Prices).
3. **Typography Architecture:**
   - **UI Elements:** *Inter* for labels and navigation.
   - **Tabular/Financial Data:** **Roboto Mono** strictly enforced for alignment of milk records and currency.
   - **Local Scripts:** *Noto Sans Gujarati* and *Noto Sans Devanagari*.
4. **"Gloved-Hand" Touch Targets:**
   - **Interactive Elements:** Minimum **60dp** (increased from standard 48dp) to accommodate gloves.
   - **Buffer Zones:** 16dp non-interactive spacing between buttons.
   - **List Row Height:** Minimum **72dp**.
5. **Iconography:**
   - **State:** Filled icons for Active/Selected; Outlined (2px stroke) for Inactive.
   - **Labeling:** Mandatory text labels paired with icons for all critical actions (accessibility for lower digital literacy).

### **II. Navigation Components**

6. **High-Contrast Header (60px):** White background (Sunlight) or Black (Night) containing Hamburger Menu, Logo, Search, and Sync Status.
7. **Navigation Drawer:** Slide-in menu (280px) with high-contrast text and 60dp row heights for easy selection.
8. **Bottom Navigation Bar (56px):** 5-Tab layout with **Orange** active state indicators and filled icons.
9. **Context-Aware FAB (Orange):** Large (56dp/64dp) **Orange** button that floats above interface; icon changes based on context (e.g., "+" on Home, "Syringe" on Health).
10. **Quick Actions Overlay:** Grid of large icon+label buttons triggered by FAB, optimized for one-thumb reachability.

### **III. Dashboard & Summary Components**

11. **Herd Summary Cards:** Grid displaying total counts; numbers rendered in **Roboto Mono** for instant readability.
12. **Fertility Status Grid:** 3x2 layout of cards (Pregnant, Open, etc.) using "Sunlight Mode" borders rather than subtle shadows.
13. **Priority Alert Cards:** High-visibility cards with left-border color coding (Red/Orange/Yellow) and large "Due Date" text.
14. **Activity Timeline:** Vertical list with **72dp** row height, connecting lines, and relative timestamps.
15. **Incomplete Records Widget:** Dashboard alert grouping missing data points (e.g., "3 Missing Costs") with a direct "Fix" button.

### **IV. Animal Profile & List Components**

16. **Animal List Card:** **72dp** height card featuring Thumbnail (80x80px), Bold Tag Number (Inter), and Status Chips.
17. **Profile Header:** Clean layout featuring circular photo, Tag ID, and a **Roboto Mono** summary row (Lactation Days | Milk Yield).
18. **Expandable Detail Cards:** Accordion-style cards (Basic Info, Breeding) with large chevron triggers (44px+ visual area).
19. **Health Score Visualizer:** Circular progress chart using high-contrast segment colors (Green/Red) rather than subtle gradients.
20. **Tappable Lineage Links:** Large, distinct links to Mother/Father profiles within the Basic Info card.

### **V. Form & Data Entry Components**

21. **Segmented Entry Toggle:** Large switch to toggle between "Quick Entry" (Essential) and "Detailed Entry".
22. **"Gloved" Input Fields:** Text inputs with **60dp** height and floating labels; inline units (kg, ₹) visible at all times.
23. **Monospace Financial Inputs:** All currency and yield fields use **Roboto Mono** to prevent reading errors.
24. **Smart Keyboards:** Numeric keypads trigger automatically for yield/cost fields; date pickers restrict future dates.
25. **Photo Evidence Button:** Large camera trigger block allowing thumbnail preview and one-tap retake.
26. **Milk Calculator Modal:** Popup with large "+" and "-" buttons for modifying yield without typing.

### **VI. Search, AI & Tools**

27. **Unified Search Overlay:** Tabs for Text, Voice, and QR; Voice tab features a pulsing **Orange** microphone indicator.
28. **QR/Tag Scanner:** Camera viewfinder with a high-contrast overlay box for scanning ear tags in bright sunlight.
29. **AI Chat Interface:** Chat bubbles with high-contrast text; "Speech-to-Text" button prominently placed for illiterate users.
30. **Filter Panel:** Bottom-sheet slide-up with large checkboxes and sliders (no delicate drag handles).

### **VII. UX Patterns & Behaviors**

31. **Offline-First Persistence:** Immediate local save (IndexedDB) with background sync; visual status icons (Cloud Check/Spinner).
32. **Field-First Motion:** Animations are fast (approx. 200ms) and purely functional (e.g., slide-ins) to support low-end devices; respects "Reduce Motion" settings.
33. **Critical Confirmation:** Destructive actions (Delete, Dry Off) require a **Red** button confirmation modal.
34. **Validation Feedback:**
    - **Hard Block:** Red banner with audio vibration.
    - **Soft Warning:** Yellow banner allowing override.
35. **Toast Notifications:** High-contrast black/white snackbars appearing at bottom screen for success messages.
36. **Empty States:** Clear illustrations with a single, large **Orange** CTA button (e.g., "Add Your First Cow").

---

### **Would you like me to...**

Draft the `tailwind.config.js` file that specifically implements this "Field-First" system (defining the Orange primary, Sunlight/Night color modes, and the specific font stacks)?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.0)**, the **Theme Architecture** for Dairy Sathi is governed by a **"Field-First Design"** philosophy. Instead of standard "Light/Dark" modes based on aesthetics, the architecture creates specific visual environments optimized for the physical realities of rural dairy farming: intense outdoor glare and pitch-black barns.

Here is the detailed breakdown of the Theme Architecture:

### 1. Environmental Adaptation Modes

The system employs a dynamic theming engine designed to switch based on time of day or environmental needs:

- **Sunlight Mode (Default):**
  - **Usage Context:** Active from **6 AM to 8 PM** or outdoors.
  - **Visual Logic:** Designed for **High Contrast** to combat glare. It strictly forbids the use of light grey text (`#9CA3AF` or lighter) or pure white text on light backgrounds to ensure readability in direct sunlight,.
  - **Elevation:** Uses reduced shadows (`0 2px 4px`) and prefers borders to define component boundaries.
- **Night Vision Mode:**
  - **Usage Context:** Active from **4 AM to 6 AM** (milking time) or via manual toggle.
  - **Visual Logic:** Utilizes a **Monochromatic Red Scheme** to preserve the farmer's scotopic (low-light) vision while working in dark barns.
  - **Design Constraint:** In this mode, **shadows are removed entirely**; the interface relies strictly on borders for component separation to maintain clarity in low light.
- **Standard Mode:**
  - **Usage Context:** Indoor or office use.
  - **Visual Logic:** A balanced theme comparable to standard mobile application design.

### 2. Semantic Color Architecture

Colors in Dairy Sathi are strictly functional, not decorative. The architecture mandates consistent color meanings across all themes to ensure immediate status recognition.

- **Primary Brand:** **Blue 600 (#2563EB)** is used for active navigation, primary buttons, and links.
- **Alert Status Colors:**
  - **🔴 Red (Critical/Overdue):** Used for emergency health issues, overdue tasks, and expense transactions (#EF4444),.
  - **🟠 Orange (Due Today/Important):** Indicates actions required immediately (#F59E0B).
  - **🟡 Yellow (Upcoming/Warning):** Used for advance notice (1–7 days) and caution states (#FCD34D).
  - **🟢 Green (Success/Healthy):** Indicates active animals, income transactions, and completed tasks (#10B981).

### 3. Accessibility & Contrast Rules

To accommodate varying eyesight and environmental conditions, the theme architecture enforces strict contrast ratios that exceed standard web guidelines.

- **Critical Data:** Key information such as **Cow Tag Numbers** and **Financial Amounts** must maintain a **7:1 contrast ratio** against the background.
- **Body Text:** Standard text uses a dark gray (#1F2937) to ensure readability against white backgrounds, avoiding the "washed out" look of lighter grays in sunlight.
- **Tabular Data:** All financial and milk production tables utilize a specific **Monospace Font (Roboto Mono)** to ensure decimal alignment and readability,.

### 4. User Configuration

While the system can automate theme switching, users retain control via **Settings > Dashboard Preferences**:

- **System Default (Recommended):** Follows the device's system settings (auto-switching).
- **Always Light:** Forces the high-contrast Sunlight mode.
- **Always Dark:** Forces the dark theme (useful for battery saving or eye strain reduction).
- **Live Preview:** Selecting an option in settings immediately applies the theme without requiring an app restart.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.0)**, here is the complete numbered list of UI styling, components, and UX patterns/behaviors, organized by the "Field-First" philosophy.

### **I. Theme Architecture & Styling**

1. **Environmental Adaptation Modes:**
   - **Sunlight Mode (6 AM - 8 PM):** High-contrast "Light Mode" designed to combat glare. Light gray text is forbidden; borders are preferred over shadows.
   - **Night Vision Mode (4 AM - 6 AM/Manual):** Monochromatic **Red Scheme** to preserve scotopic vision in dark barns. **Shadows are removed entirely** in favor of high-contrast borders.
   - **Standard Mode:** Balanced theme for indoor/office use.
2. **Color Palette (Functional):**
   - **Primary Brand:** **Blue 600 (#2563EB)** for primary buttons, active states, and links.
   - **Status Colors:** Red (Critical/Expense), Orange (Due Today), Yellow (Upcoming/Warning), Green (Success/Healthy).
   - **Neutral Text:** Gray 900 (#111827) for primary text; Gray 50 (#F9FAFB) for surfaces.
3. **Typography System:**
   - **Primary Font:** *Inter* for interface labels and navigation.
   - **Data Font:** **Roboto Mono** strictly enforced for tabular data (milk records, financials) to ensure decimal alignment.
   - **Local Scripts:** *Noto Sans Gujarati* and *Noto Sans Devanagari*.
4. **Contrast Standards:**
   - **Critical Data:** Tags and Amounts must maintain a **7:1 contrast ratio**.
   - **Body Text:** Dark Gray (#1F2937) minimum for readability in sunlight.

### **II. Navigation Components**

5. **Fixed Header (60px):** Contains Hamburger Menu, App Logo, Search Icon, AI Icon, Notification Bell, and Settings Gear.
6. **Navigation Drawer:** Slide-in menu (280px) with high-contrast text and collapsible sections.
7. **Bottom Navigation Bar (56px):** Five tabs (Home, Animals, Events, Finance, AI) with active/inactive states.
8. **Context-Aware FAB:** Floating Action Button (56px/64px) that changes icon/function based on the active screen.
9. **Quick Actions Overlay:** Grid of large icon+label buttons triggered by the FAB.

### **III. Dashboard & Summary Components**

10. **Herd Count Cards:** Grid displaying total counts for Cows, Buffaloes, etc., using **Roboto Mono** for numbers.
11. **Fertility Status Grid:** Tappable cards (Pregnant, Open, etc.) using borders for separation (Sunlight Mode friendly).
12. **Alert Cards:** High-visibility cards with left-border color coding (Red/Orange/Yellow) and large "Due Date" text.
13. **Activity Timeline:** Vertical list with relative timestamps and "Field-First" visibility.
14. **Incomplete Records Widget:** Dashboard alert grouping missing data points (e.g., "3 Missing Costs").

### **IV. Animal Profile & List Components**

15. **Animal List Card:** Displays Photo thumbnail, Bold Tag Number (Inter), and Status Chips.
16. **Profile Header:** Clean layout featuring circular photo, Tag ID, and a **Roboto Mono** summary row.
17. **Expandable Detail Cards:** Accordion-style cards (Basic Info, Breeding) with large chevron triggers.
18. **Health Score Visualizer:** Circular progress chart using high-contrast segment colors. \[Image of circular progress bar ui design\]
19. **Tappable Lineage Links:** Large, distinct links to Mother/Father profiles.

### **V. Form & Data Entry Components**

20. **Segmented Entry Toggle:** Switch between "Quick Entry" (Essential) and "Detailed Entry".
21. **Smart Input Fields:** Inputs with inline units (kg, ₹) and validation states.
22. **Monospace Financial Inputs:** Currency and yield fields use **Roboto Mono**.
23. **Photo Evidence Button:** Large camera trigger block with thumbnail preview.
24. **Milk Calculator Modal:** Popup with large "+" and "-" buttons.
25. **Date Picker:** Logic to restrict future dates where applicable.

### **VI. Search, AI & Tools**

26. **Unified Search Overlay:** Tabs for Text, Voice, and QR Scanner.
27. **QR/Tag Scanner:** Camera viewfinder with a high-contrast overlay box.
28. **AI Chat Interface:** Chat bubbles with high-contrast text.
29. **Filter Panel:** Slide-up panel with large checkboxes and sliders.
30. **Sort Dropdown:** Menu for sorting lists by Date, Name, Priority, or Cost.

### **VII. UX Patterns & Behaviors**

31. **Theme Switching:** Manual toggle in Settings > Dashboard Preferences (System, Light, Dark).
32. **Offline-First Persistence:** Immediate local save with background sync.
33. **Critical Confirmation:** Destructive actions require a confirmation modal.
34. **Validation Feedback:** Red banners for hard blocks; Yellow banners for warnings.
35. **Empty States:** Clear illustrations with a single, large CTA button.
36. **Toast Notifications:** Transient success/error messages.

---

### **Would you like me to...**

Generate a **Tailwind CSS configuration file** (`tailwind.config.js`) that implements this specific "Field-First" theme architecture, including the custom color palette, font stacks, and screen-specific breakpoints?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents**, **Sunlight Mode** is the default visual theme for Dairy Sathi during daylight hours (6 AM – 8 PM). It is architected under the **"Field-First Design"** philosophy to ensure usability in the intense glare of rural Gujarat.

Here is the detailed breakdown of Sunlight Mode:

### 1. Core Purpose & Activation

- **Context:** It is designed specifically for high outdoor visibility, combating the "washout" effect of direct sunlight on mobile screens.
- **Activation:** It activates automatically between **6:00 AM and 8:00 PM** unless the user overrides the system preference,.

### 2. Strict Visual Rules ("The Anti-Glare Rules")

To guarantee readability, Sunlight Mode enforces strict prohibitions that differ from standard "Light Modes":

- **No Light Grey Text:** The system strictly forbids the use of light grey text (`#9CA3AF` or lighter) because it becomes invisible in glare.
- **No Pure White on Light:** It avoids using pure white text on light backgrounds.
- **High Contrast Body Text:** All body text uses a dark, high-contrast primary color (`--text-primary`) rather than softer greys often found in modern apps.

### 3. Component Design for Sunlight

- **Borders Over Shadows:** Because sunlight creates natural shadows that can obscure screen depth, this mode reduces software shadows. It relies on **borders** to define component boundaries (cards, buttons) rather than elevation.
- **Filled Icons:** Active states use **filled icons** (solid shapes) because they are visually denser and easier to see in bright light compared to thin outlined icons.
- **Contrast Ratios:** Critical data points—specifically **Cow Tag Numbers** and **Financial Amounts**—must meet a **7:1 contrast ratio**, exceeding the standard AA accessibility requirement.

### 4. Implementation Priority

Implementing Sunlight Mode is listed as the **#1 Priority** in the Phase 3 Development Handoff, with a specific requirement for "Outdoor sunlight testing" at an actual farm to verify efficacy,.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents**, here is the definitive numbered list of UI styling, components, and UX behaviors specifically for **Sunlight Mode** (The Default "Field-First" Theme).

### **I. Global Design System (Sunlight Mode)**

1. **Activation Logic:**
   - **Time:** Automatically active from **6:00 AM to 8:00 PM**.
   - **Override:** User can force "Always Light" in Settings.
   - **Testing Priority:** Ranked **#1 Priority** for Phase 3; requires physical validation in outdoor farm conditions.
2. **"Anti-Glare" Color Palette:**
   - **Backgrounds:** White (#FFFFFF) for pages; Gray 50 (#F9FAFB) for cards to reduce glare reflection.
   - **Text Contrast:** **Strict Prohibition** on light gray text (`#9CA3AF` or lighter).
   - **Primary Text:** Gray 900 (#111827) for maximum readability.
   - **Secondary Text:** Gray 700 (#374151) minimum; never the standard "muted" gray.
3. **High-Visibility Typography:**
   - **Critical Data:** Cow Tags and Financial Amounts must meet a **7:1 Contrast Ratio** (AAA Standard).
   - **Font Selection:** *Inter* for UI; **Roboto Mono** for all tabular data (milk/money) to ensure character distinctness in bright light.
4. **Component Definition (Borders > Shadows):**
   - **Depth:** Software shadows are minimized or removed as sunlight washes them out.
   - **Boundaries:** Components (Cards, Inputs, Modals) rely on **1px Solid Gray 200 Borders** to define edges clearly.
5. **Iconography Strategy:**
   - **Active State:** **Filled Icons** (Solid shapes) are mandatory for active tabs/buttons for visual density.
   - **Inactive State:** Outlined icons with a minimum **2px stroke** (no thin 1px lines).

### **II. Navigation Components (Sunlight Optimized)**

6. **High-Contrast Header:**
   - **Background:** Pure White (#FFFFFF) with a distinct bottom border.
   - **Elements:** Dark Gray icons and Black text; no "transparent" or "glassmorphism" effects.
7. **Bottom Navigation Bar:**
   - **Active Indicator:** High-contrast **Blue 600** text and Filled Icon.
   - **Background:** Opaque White (no translucency).
8. **Floating Action Button (FAB):**
   - **Style:** Solid Blue 600 background with White Icon.
   - **Elevation:** Retains a hard shadow for "pop" against the flat sunlight interface.

### **III. Dashboard & Data Components**

9. **Card Styling:**
   - **Surface:** Flat White background with Gray 200 border.
   - **Separation:** Distinct spacing (8px+) between cards; no overlapping elements.
10. **Data Grids (Herd/Fertility):**
    - **Lines:** Grid lines are **Gray 300** (darker than standard) to remain visible outdoors.
    - **Headers:** Bold, Black text; not "all-caps gray".
11. **Alert Visualization:**
    - **Indicators:** Thick (4px) left-borders on cards for status color (Red/Orange/Green) rather than subtle background tints.

### **IV. UX Patterns & Behaviors**

12. **Field-First Readability:**
    - **Inputs:** Text fields have a Gray 100 background + Gray 300 border so the input area is distinct from the page background.
    - **Placeholders:** Darker gray than standard placeholders to ensure the user knows where to tap.
13. **Feedback Loops:**
    - **Taps:** Ripple effects are darker (10-20% opacity black) to be visible against the bright screen.
    - **Toasts:** Success messages use **Solid Black** backgrounds with White text for maximum contrast against the sunlit UI.

---

### **Would you like me to...**

Update the **Tailwind Configuration** to include a specific `sunlight:` variant or a custom color extension that enforces these "Anti-Glare" grays automatically?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents**, **Night Vision Mode** is a specialized theme designed specifically for the physical reality of dairy farming: working in pitch-black barns during early morning milking hours.

It functions as a critical safety and usability feature within the "Field-First Design" philosophy, ensuring the app does not blind the farmer with bright white light when their eyes are adapted to darkness,.

Here is the detailed breakdown of Night Vision Mode:

### 1. Visual Logic & Color Palette

- **Monochromatic Red Scheme:** The interface shifts to a strict red-on-black color palette,. Red light has the longest wavelength in the visible spectrum and does not degrade **scotopic (low-light) vision**, allowing the farmer to look at the phone and then back at the cow without waiting for their eyes to readjust,.
- **Removal of Shadows:** Unlike the "Sunlight Mode" which uses shadows for depth, Night Vision Mode **removes all shadows** entirely. Because low-light vision has poor contrast perception, the interface relies strictly on **high-contrast borders** to define component boundaries (cards, buttons, inputs),.

### 2. Activation Logic

The mode is designed to activate during the farmer's routine schedule:

- **Automatic Activation:** The system defaults to this mode between **4:00 AM and 6:00 AM**, which coincides with standard morning milking times,.
- **Manual Toggle:** Farmers can manually toggle this mode on or off via the Settings or a quick toggle, useful for late-night barn checks,.

### 3. Component Behavior

- **Toasts & Notifications:** To prevent sudden glare, transient messages (toasts) shift their background color to **dark red or black** to maintain the preservation of dark adaptation.
- **Research Basis:** The implementation is backed by specific research into "Interface Architectures for Precision Livestock Farming," which cites red-light preservation as a requirement for farm software.

### 4. Implementation Status

- **Phase 3 Priority:** The implementation of the red night vision mode toggle is listed as a specific priority in the **Phase 3 Development Handoff** checklist.
- **Testing Requirements:** Before launch, the mode requires specific "Night vision mode testing (dark barn)" to verify usability in actual low-light conditions.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents**, here is the definitive numbered list of UI styling, components, and UX behaviors specifically for **Night Vision Mode** (The "Dark Barn" Theme).

### **I. Global Design System (Night Vision Mode)**

1. **Core Philosophy:**
   - **Purpose:** Preserves **scotopic (low-light) vision** to ensure safety and visibility in dark barns (e.g., preventing users from tripping or losing sight of animals after checking the phone).
   - **Research Basis:** Based on "Interface Architectures for Precision Livestock Farming" requirements for red-light vision preservation.
2. **Monochromatic Red Palette:**
   - **Backgrounds:** Deep Black (#000000) for pages; Very Dark Gray/Red (#1A0505) for cards.
   - **Primary Text:** Bright Red (#EF4444) for high readability.
   - **Secondary Text:** Muted Red (#7F1D1D) for supporting details.
   - **Accents:** All standard colors (Blue/Green/Yellow) are disabled and mapped to shades of **Red** to prevent blue-light emission.
3. **"Flat" Component Definition:**
   - **No Shadows:** All elevation shadows are **completely removed** as they are indistinguishable in low light.
   - **High-Contrast Borders:** Components (Cards, Buttons, Inputs) rely strictly on **1px Solid Red Borders (#7F1D1D)** to define boundaries.

### **II. Activation & UX Logic**

4. **Activation Triggers:**
   - **Automatic:** Defaults to Night Vision between **4:00 AM – 6:00 AM** (Milking Hours).
   - **Manual Toggle:** Accessible via "Quick Settings" or Dashboard Preferences for late-night checks.
   - **Testing Priority:** Ranked as a **Phase 3 Priority** requiring "Dark Barn" validation.
5. **Component Behavior Adaptations:**
   - **Toasts/Snackbars:** Backgrounds shift to **Dark Red/Black**; Text is Bright Red. (No white backgrounds).
   - **Inputs:** Input backgrounds become Black with a Red Border; typing text is Red.

### **III. UI Component Specifics**

6. **Navigation Components:**
   - **Header/Nav Bar:** Pure Black backgrounds.
   - **Icons:** All icons are rendered in Red (#EF4444). Active tabs use Filled Red icons.
7. **Data Visualization:**
   - **Charts/Graphs:** All data segments are rendered in varying opacities of Red (e.g., Solid Red for "Milking", 50% Red for "Dry").
8. **Action Elements:**
   - **Buttons:** Outlined Red Buttons (standard) or Low-Opacity Red Backgrounds (primary).
   - **FAB:** Dark Red background with Bright Red Icon.

---

### **Would you like me to...**

Create the specific **Tailwind CSS color extension** (e.g., `colors: { night: { ... } }`) to automate this Monochromatic Red theme across your project?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents**, **Standard Mode** is one of the three primary visual themes architected for Dairy Sathi. While the app features specialized modes for extreme environments (Sunlight and Night Vision), Standard Mode is designed for the "middle ground" of usage.

Here is the detailed breakdown of Standard Mode:

### 1. Purpose & Usage Context

- **Target Environment:** It is explicitly designed for **"indoor office use"** or home environments where lighting is controlled and moderate.
- **User Scenario:** This mode is intended for farmers reviewing data at home in the evening, cooperative staff, or users entering bulk data away from the direct glare of the field.

### 2. Visual Characteristics

Standard Mode serves as the "Balanced" theme, sitting between the high-contrast extremes of the other modes:

- **Balanced Contrast:** Unlike **Sunlight Mode** (which strictly forbids light grey text to prevent washout), Standard Mode allows for a more nuanced palette typical of modern mobile applications.
- **Depth & Elevation:** Unlike **Night Vision Mode** (which removes all shadows to rely on borders), Standard Mode utilizes **shadows and elevation** to convey hierarchy and depth, making it feel like a standard material design interface.
- **Color Palette:** It utilizes the "Neutral Palette" defined in the design system, featuring white backgrounds (`#FFFFFF`), gray surfaces (`#F9FAFB`), and standard text colors (`#111827` for primary text).

### 3. Comparison in the Theme Architecture

The Design System establishes Standard Mode as part of a trio of environmental adaptations:

| Mode | Context | Key Visual Trait |
| --- | --- | --- |
| **Sunlight Mode** | Outdoors (6 AM - 8 PM) | **High Contrast:** No light grey text; relies on borders over shadows,. |
| **Night Vision Mode** | Dark Barns (4 AM - 6 AM) | **Red Monochrome:** Preserves low-light vision; no shadows,. |
| **Standard Mode** | **Indoors / Office** | **Balanced:** Standard contrast and shadow usage. |

### 4. Activation

- **Settings:** Users can select their preferred theme in **Settings > Dashboard Preferences** (or "Language & Display" in some versions),.
- **Configuration:** It typically corresponds to the "Always Light" or "System Default" options when not overridden by the time-based Sunlight/Night Vision automation.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents**, here is the definitive numbered list of UI styling, components, and UX behaviors specifically for **Standard Mode** (The "Balanced/Indoor" Theme).

### **I. Global Design System (Standard Mode)**

1. **Usage Context:**
   - **Environment:** Designed for **"Indoor Office/Home Use"** (controlled lighting).
   - **User Scenario:** Optimized for evening data reviews, cooperative staff usage, or bulk data entry away from field glare.
2. **Balanced Visual Logic:**
   - **Contrast:** Uses a nuanced palette typical of modern apps (unlike the strict "Anti-Glare" rules of Sunlight Mode). Allows for subtle hierarchy using lighter grays.
   - **Depth & Elevation:** **Uses Shadows** (`box-shadow`) to define component hierarchy and depth, unlike the border-reliant Sunlight and Night modes.
3. **Color Palette (Neutral):**
   - **Backgrounds:** Pure White (#FFFFFF) for pages; Gray 50 (#F9FAFB) for surfaces.
   - **Text:** Gray 900 (#111827) for primary; Gray 500 (#6B7280) allowed for secondary text (timestamps, captions).
   - **Borders:** Subtle Gray 200 (#E5E7EB) borders combined with shadows.

### **II. UI Component Specifics**

4. **Cards & Surfaces:**
   - **Style:** Clean white cards with a soft shadow (e.g., `shadow-sm` or `shadow-md`) to lift them off the gray background.
   - **Separation:** Uses white space and elevation rather than heavy borders.
5. **Navigation Components:**
   - **Header:** Standard white header with subtle shadow separation.
   - **Bottom Nav:** Standard transparency or blur effects are permitted (unlike the opaque requirements of Sunlight Mode).
6. **Interactive Elements:**
   - **Buttons:** Standard "Material Design" style buttons with shadow on hover/press.
   - **Inputs:** White background with standard gray borders and subtle focus rings.

### **III. Activation & Behavior**

7. **Activation Logic:**
   - **Default:** Active when not overridden by the Time-Based automation (Sunlight 6AM-8PM / Night 4AM-6AM).
   - **Manual:** Configurable via **Settings > Dashboard Preferences** (often labeled "System Default" or "Always Light").
8. **Transition Behavior:**
   - **Smooth Switching:** The system must handle the transition from Sunlight/Night to Standard mode without requiring an app restart.

---

### **Would you like me to...**

Generate the **CSS/Tailwind configuration code** that handles the *automatic switching* between these three modes (Sunlight, Night, Standard) using a time-based check?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, the Color Palette for Dairy Sathi is architected under a **"Field-First Design"** philosophy. This system distinguishes between **Sunlight Mode** (high-contrast for outdoor glare) and **Standard Mode** (balanced for indoor use).

Here is the detailed breakdown of the palette and usage rules:

### 1. Primary Brand & Action Colors

These colors remain consistent across modes to ensure brand recognition, though their application (borders vs. shadows) shifts based on the environment.

- **Primary Brand:** **Blue 600 (**`#2563EB`**)**.
  - **Usage:** Primary buttons, active navigation tabs, links, and selected states,.
- **Primary Dark:** **Blue 700 (**`#1E40AF`**)**.
  - **Usage:** Button hover states (desktop) and pressed states (mobile).
- **Action/High-Vis:** **Orange (**`--action-primary`**)**.
  - **Usage:** Reserved for Floating Action Buttons (FABs) and critical Calls to Action (CTAs) to ensure they stand out in complex views.

### 2. Semantic Status Colors (The "Traffic Light" System)

The system uses a strict semantic palette to convey status instantly. These colors are optimized to remain distinct even in bright sunlight.

- **🔴 Red (Critical / Overdue / Expense):**
  - **Hex:** `#EF4444` (Backgrounds) / `#DC2626` (Text/Borders).
  - **Usage:** Overdue alerts, severe health issues, expense transactions, and error states.
- **🟠 Orange (Due Today / Important):**
  - **Hex:** `#FB923C` (Backgrounds) / `#EA580C` (Text/Borders).
  - **Usage:** Tasks due today, important warnings, and "Need Attention" states.
- **🟡 Yellow (Upcoming / Warning):**
  - **Hex:** `#FDE047` (Backgrounds) / `#CA8A04` (Text/Borders).
  - **Usage:** Advance notice (1–7 days), caution states, and "Open" breeding status.
- **🟢 Green (Success / Healthy / Income):**
  - **Hex:** `#4ADE80` (Backgrounds) / `#16A34A` (Text/Borders).
  - **Usage:** Active animals, income transactions, success messages, and completed tasks.

### 3. Sunlight Mode vs. Standard Mode

The palette adapts to environmental conditions to maintain readability.

#### A. Sunlight Mode (Outdoor / High Glare)

- **Context:** Active from **6:00 AM to 8:00 PM** or when outdoors.
- **The "No Light Grey" Rule:** This mode **strictly forbids** the use of light grey text (`#9CA3AF` or lighter) because it becomes invisible under direct sun.
- **Elevation:** It avoids relying on shadows for depth (which get washed out by real sunlight shadows). Instead, it uses **borders** to define component boundaries.
- **Contrast:** Critical data (Cow Tags, Financial Amounts) must maintain a **7:1 contrast ratio**, exceeding standard accessibility requirements.

#### B. Standard Mode (Indoor / Office)

- **Context:** Indoor use, typically for reviewing reports or entering bulk data.
- **Palette:** Uses the standard "Neutral Palette" common in modern apps:
  - **Background:** White (`#FFFFFF`).
  - **Surface:** Gray 50 (`#F9FAFB`) for card backgrounds.
  - **Primary Text:** Gray 900 (`#111827`) — almost black for maximum readability.
  - **Secondary Text:** Gray 500 (`#6B7280`) — permissible in this mode for labels.
- **Elevation:** Uses standard software shadows (`0 2px 4px`) to create depth and hierarchy.

### 4. Special Purpose Palettes

- **Night Vision Mode (4 AM - 6 AM):** A monochromatic **Red** scheme is used to preserve scotopic (low-light) vision during early morning milking. This mode removes all shadows and relies entirely on high-contrast borders,.
- **Data & Tables:** All tabular numbers use a specific **Monospace Font (Roboto Mono)** and high-contrast text (`--font-data`) to ensure decimal alignment and readability.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, here is the definitive numbered list of Color Palette specifications, strictly organized under the **"Field-First"** philosophy to ensure visibility in all lighting conditions.

### **I. Primary & Action Palette**

1. **Primary Brand Blue:** **Blue 600 (**`#2563EB`**)** is the core brand color.
   - **Usage:** Primary buttons, active navigation tabs, links, and selected states.
2. **Primary Interaction Dark:** **Blue 700 (**`#1E40AF`**)**.
   - **Usage:** Hover states (desktop) and active press states (mobile).
3. **High-Vis Action:** **Orange (**`--action-primary`**)**.
   - **Usage:** Strictly reserved for **Floating Action Buttons (FABs)** and critical **Calls to Action (CTAs)** to ensure they stand out in complex, data-heavy views.

### **II. Semantic Status System ("Traffic Light")**

4. **Critical / Expense (Red):**
   - **Colors:** Background `#EF4444` / Text & Border `#DC2626`.
   - **Usage:** Overdue alerts, severe health issues, expense transactions, and error states.
5. **Important / Due Today (Orange):**
   - **Colors:** Background `#FB923C` / Text & Border `#EA580C`.
   - **Usage:** Tasks due today, important warnings, and "Need Attention" states.
6. **Warning / Upcoming (Yellow):**
   - **Colors:** Background `#FDE047` / Text & Border `#CA8A04`.
   - **Usage:** Advance notice (1–7 days), caution states, and "Open" breeding status.
7. **Success / Income (Green):**
   - **Colors:** Background `#4ADE80` / Text & Border `#16A34A`.
   - **Usage:** Active animals, income transactions, success messages, and completed tasks.

### **III. Environmental Theme Adaptations**

8. **Sunlight Mode (Field / High Glare):**
   - **The "No Light Grey" Rule:** Strictly forbids **Gray 400 (**`#9CA3AF`**)** or lighter text to prevent outdoor washout.
   - **Component Definition:** Uses **borders** instead of shadows to define edges.
   - **Contrast Mandate:** Critical data (Tags, Money) must meet a **7:1 contrast ratio**.
9. **Standard Mode (Indoor / Office):**
   - **Palette:** White (`#FFFFFF`) backgrounds, Gray 50 (`#F9FAFB`) surfaces.
   - **Text:** Gray 900 (`#111827`) for primary; Gray 500 (`#6B7280`) is **permitted** for secondary labels.
   - **Depth:** Uses standard software shadows (`box-shadow`) for hierarchy.
10. **Night Vision Mode (Dark Barn):**
    - **Monochromatic Red:** Replaces the entire palette with shades of Red to preserve scotopic vision.
    - **Shadow Removal:** All shadows are disabled; reliance shifts entirely to high-contrast borders.

### **IV. Typography & Data Color Rules**

11. **Primary Text:** **Gray 900 (**`#111827`**)** (Near Black) is the default for body text in all light modes to ensure maximum legibility.
12. **Financial/Tabular Data:**
    - **Font:** **Roboto Mono**.
    - **Color:** Must use high-contrast `--font-data` colors (typically Black or Dark Blue) to distinguish numbers clearly from labels.

---

### **Would you like me to...**

Create a **Color Swatch Reference Card** or a **Tailwind CSS Theme Configuration** (`tailwind.config.js`) that automatically sets up these colors (including the specific hex codes and semantic names) for your project?

**User**: Dairy Sathi employs a strict **"Field-First Design"** philosophy where color is used exclusively for functional communication rather than decoration. The color system is divided into **Alert Priority Colors** (for urgency) and **Semantic Status Colors** (for general state), with specific adaptations for environmental conditions like intense sunlight or dark barns.

### 1. Alert Priority Colors (The "Traffic Light" System)

The application utilizes a three-tier urgency system to categorize alerts. These colors apply to alert cards, status dots, and badges.

- **🔴 Red (Critical / Overdue):**
  - **Meaning:** Immediate action required, past due date, or severe health issue.
  - **Hex Codes:** Background `#F87171` (Red 400), Text/Border `#DC2626` (Red 600).
  - **Usage:** Vaccination Overdue, Calving Overdue, Severe Health Issue (No Treatment), Dehorning Critical.
  - **Visual Behavior:** In list views, red indicators often feature a **pulsing animation** to draw the eye.
- **🟠 Orange (Important / Due Today):**
  - **Meaning:** Action required today or prompt attention needed.
  - **Hex Codes:** Background `#FB923C` (Orange 400), Text/Border `#EA580C` (Orange 600).
  - **Usage:** Tasks scheduled for the current date (e.g., "Vaccination Due Today") or medium-priority warnings.
  - **Visual Behavior:** Solid indicator, no animation.
- **🟡 Yellow (Upcoming / Warning):**
  - **Meaning:** Advance notice (1–7 days) or caution.
  - **Hex Codes:** Background `#FDE047` (Yellow 300), Text/Border `#CA8A04` (Yellow 600).
  - **Usage:** Preparation phases (e.g., "Dry Period Preparation"), upcoming vaccinations, or "Heat Expected".

### 2. Semantic Status Colors

These colors define the general state of data, financial transactions, and navigation elements.

- **🔵 Primary Blue (Brand / Navigation):**
  - **Hex Codes:** `#2563EB` (Blue 600) for active elements; `#1E40AF` (Blue 700) for hover states.
  - **Usage:** Active tab icons, primary buttons, floating action buttons (FAB), and links.
- **🟢 Green (Success / Healthy / Income):**
  - **Hex Codes:** `#4ADE80` (Green 400) or `#10B981`.
  - **Usage:** Active/Healthy animals (no alerts), successful form submissions, and **Income** transactions.
- **⚪ Gray (Neutral / Archived):**
  - **Hex Codes:** `#9CA3AF` (Text Disabled) or `#6B7280` (Text Secondary).
  - **Usage:** Archived animals (Sold/Deceased), inactive tabs, and secondary text.

### 3. Visual Implementation Strategies

The system applies these colors through specific UI patterns to ensure visibility in outdoor conditions:

- **Alert Cards:** Use a **4px solid colored border** on the left side to indicate priority (Red/Orange/Yellow) without overwhelming the user with background color.
- **Animal List Indicators:** A **12px diameter circle** appears as an overlay on the top-right of animal photos. If an animal has multiple alerts (e.g., one Red and one Yellow), the dot displays the **highest priority color** (Red).
- **Navigation Badges:** The Bottom Navigation "Animals" tab displays a **Red Circle** badge containing the count of animals with active alerts, regardless of the specific alert type.

### 4. Environmental Adaptations

The color system adapts dynamically based on the farmer's physical environment:

- **Sunlight Mode (Default, 6 AM – 8 PM):**
  - Prioritizes **High Contrast**.
  - Strictly forbids the use of light grey text (`#9CA3AF` or lighter) for vital information to prevent "washout" in direct sun.
  - Critical data (like Tag Numbers and Financial Amounts) must maintain a **7:1 contrast ratio**.
- **Night Vision Mode (4 AM – 6 AM):**
  - Shifts the entire interface to a **Monochromatic Red Scheme**.
  - This preserves the farmer's **scotopic (low-light) vision**, allowing them to check the app in a dark barn without losing their ability to see the animals.
  - In this mode, all semantic colors (Green/Blue) are replaced by shades of red or removed, and shadows are disabled in favor of high-contrast borders.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents**, here is the definitive numbered list of the **Alert Priority** and **Semantic Status Colors**, organized by the "Field-First" design philosophy.

### **I. Alert Priority Colors (The "Traffic Light" System)**

This three-tier system categorizes urgency. These rules apply to Alert Cards, Status Dots, and Badges.

1. **🔴 Red (Critical / Overdue)**
   - **Definition:** Immediate action required; past due date or severe health issue.
   - **Hex Codes:** Background `#F87171` (Red 400); Text/Border `#DC2626` (Red 600).
   - **Usage:** Vaccination Overdue, Calving Overdue, Severe Health Issue (No Treatment), Dehorning Critical.
   - **Visual Behavior:** In list views, red indicators often feature a **pulsing animation** to draw the eye.
2. **🟠 Orange (Important / Due Today)**
   - **Definition:** Action required strictly **today** or prompt attention needed.
   - **Hex Codes:** Background `#FB923C` (Orange 400); Text/Border `#EA580C` (Orange 600).
   - **Usage:** Tasks scheduled for the current date (e.g., "Vaccination Due Today"), Heat Active, or medium-priority warnings.
   - **Visual Behavior:** Solid indicator; no animation.
3. **🟡 Yellow (Upcoming / Warning)**
   - **Definition:** Advance notice (1–7 days) or general caution.
   - **Hex Codes:** Background `#FDE047` (Yellow 300); Text/Border `#CA8A04` (Yellow 600).
   - **Usage:** Preparation phases (e.g., "Dry Period Preparation"), upcoming vaccinations, or "Heat Expected".

### **II. Semantic Status Colors**

These colors define the general state of data, financial transactions, and navigation elements.

4. **🔵 Primary Blue (Brand / Navigation)**
   - **Definition:** The core interactive color for the application.
   - **Hex Codes:** `#2563EB` (Blue 600) for active elements; `#1E40AF` (Blue 700) for hover/press states.
   - **Usage:** Active tab icons, Primary Buttons, Floating Action Buttons (FAB), and text links.
5. **🟢 Green (Success / Healthy / Income)**
   - **Definition:** Positive states, financial gain, or healthy animals.
   - **Hex Codes:** `#4ADE80` (Green 400) or `#10B981`.
   - **Usage:** Active/Healthy animals (zero alerts), successful form submissions, and **Income** transactions in the finance module.
6. **⚪ Gray (Neutral / Archived)**
   - **Definition:** Inactive, disabled, or historical data.
   - **Hex Codes:** `#9CA3AF` (Text Disabled) or `#6B7280` (Text Secondary).
   - **Usage:** Archived animals (Sold/Deceased), inactive tabs, and secondary timestamps.

### **III. Visual Implementation Strategies**

The system applies these colors through specific UI patterns to ensure visibility in outdoor conditions.

7. **Alert Card Borders:**
   - Alert cards utilize a **4px solid colored border** on the left side to indicate priority (Red/Orange/Yellow) without overwhelming the user with a full colored background.
8. **Animal List Indicators (Priority Logic):**
   - A **12px diameter circle** appears as an overlay on the top-right of animal photos in list views.
   - **Logic:** If an animal has multiple alerts (e.g., one Red and one Yellow), the dot displays the **highest priority color** (Red).
9. **Navigation Badges:**
   - The "Animals" tab in the Bottom Navigation displays a **Red Circle** badge containing the total count of animals with *any* active alerts, regardless of type.

### **IV. Environmental Adaptations**

10. **Sunlight Mode (High Contrast):**
    - **Rule:** Strictly forbids light grey text (`#9CA3AF` or lighter) for vital info.
    - **Contrast:** Critical data (Tags, Financials) must maintain a **7:1 contrast ratio** against the background.
11. **Night Vision Mode (Red Monochrome):**
    - **Rule:** All semantic colors (Green/Blue/Yellow) are disabled.
    - **Replacement:** The interface shifts to a **Monochromatic Red Scheme** to preserve scotopic vision. Shadows are removed in favor of high-contrast borders.

---

### **Would you like me to...**

Generate the **Tailwind CSS Configuration code** (`tailwind.config.js`) that defines these exact custom colors (e.g., `colors: { alert: { red: '#F87171', ... } }`) so you can copy-paste it into your project?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, the Typography system for Dairy Sathi is engineered to handle multi-lingual content (Gujarati/Hindi/English) and ensure readability in high-glare outdoor environments.

Here is the detailed breakdown of the Typography architecture:

### 1. Font Families

The system utilizes a three-typeface stack to handle specific content types:

- **Primary UI:** **Inter**. Used for all standard interface text, headings, and buttons due to its high legibility on digital screens,.
- **Regional Scripts:** **Noto Sans Gujarati** (and Noto Sans Devanagari for Hindi). Used for all localized content. It is paired with Inter as a fallback to ensure visual consistency,.
- **Data & Tables:** **Roboto Mono**. Strictly enforced for all tabular data, financial tables, and milk records to ensure decimal alignment and readability of dense numerical data.

### 2. Type Scale (Mobile-First)

The scale is defined in `sp` (scale-independent pixels) for mobile to support accessibility settings:

- **Extra Small (12sp):** Captions, timestamps, and small badges.
- **Small (14sp):** Secondary text, input labels, and helper text.
- **Base (16sp):** Body text, form inputs (prevents iOS auto-zoom), and standard buttons,.
- **Large (18sp):** Card titles and section subheadings.
- **Extra Large (20sp):** Section headers and prominent labels.
- **2XL (24sp):** Page titles.
- **3XL (30sp):** Dashboard summary numbers.
- **4XL (36sp):** Large display numbers for emphasis.

### 3. Font Weights

Weights are assigned semantically to create hierarchy:

- **Normal (400):** Body text, descriptions, and standard content.
- **Medium (500):** Emphasis text, form labels, and navigation items.
- **Semibold (600):** Button text, card headers, and section titles.
- **Bold (700):** Important numbers (financial/production), alert headings, and critical information.

### 4. Visibility & Contrast Rules ("Sunlight Mode")

To accommodate outdoor usage, specific typographic rules are enforced:

- **No Light Grey:** The system strictly forbids the use of light grey text (`#9CA3AF` or lighter) in Sunlight Mode, as it washes out under direct sun.
- **Critical Data Contrast:** Vital information such as **Cow Tag Numbers** and **Financial Amounts** must maintain a **7:1 contrast ratio** against the background, exceeding standard accessibility requirements.
- **Body Text Color:** All body text uses a high-contrast primary color (`--text-primary`) rather than softer greys often found in modern apps.

### 5. Formatting Standards

- **Line Height:**
  - **Tight (1.25):** Large headings and display text.
  - **Normal (1.5):** Body text and paragraphs.
  - **Relaxed (1.75):** Long-form content and help text.
- **Numeric Formatting:**
  - **Indian System:** Numbers use the Lakh/Crore system (e.g., 1,23,456.78) rather than the Western million system.
  - **Currency:** The Rupee symbol (₹) is always displayed before the amount with no space (e.g., ₹1,234).
  - **Dates:** Strictly formatted as DD/MM/YYYY to match local conventions.

### 6. Accessibility

- **Dynamic Type:** All layouts must support **200% text scaling** without breaking. Button labels are designed to not wrap even at 150% scale.
- **Screen Readers:** All text elements are compatible with screen readers, with ARIA labels prioritized in Gujarati.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, here is the definitive numbered list of the Typography System specifications, engineered for multi-lingual readability and outdoor glare.

### **I. Font Architecture (The "Three-Typeface Stack")**

1. **Primary UI Interface:**
   - **Font:** **Inter**.
   - **Usage:** All standard English interface text, headings, buttons, and navigation labels. Selected for its high x-height and legibility on mobile screens.
2. **Regional Localization:**
   - **Fonts:** **Noto Sans Gujarati** (Primary Local) and **Noto Sans Devanagari** (Hindi Fallback).
   - **Usage:** All localized content. These are paired with Inter to ensure visual weight consistency across languages.
3. **Data & Financials:**
   - **Font:** **Roboto Mono**.
   - **Usage:** **Strictly enforced** for all tabular data, milk records, financial tables, and dashboard counters.
   - **Reason:** Monospacing ensures decimal points align perfectly in vertical lists, critical for reading financial data quickly.

### **II. Type Scale (Mobile-First)**

Defined in `sp` (scale-independent pixels) to support system accessibility settings.

4. **Extra Small (12sp):** Captions, relative timestamps (e.g., "2h ago"), and small status badges.
5. **Small (14sp):** Secondary text, input field labels, and helper text.
6. **Base (16sp):** Standard body text, **Form Inputs** (mandatory 16sp to prevent iOS zoom), and standard button labels.
7. **Large (18sp):** Card titles, Animal Names in lists, and section subheadings.
8. **Extra Large (20sp):** Major section headers and prominent labels.
9. **2XL (24sp):** Page titles (Header text).
10. **3XL (30sp):** Dashboard summary counts (small cards).
11. **4XL (36sp):** Large display numbers for emphasis (e.g., "Total Milk Today").

### **III. Semantic Font Weights**

12. **Normal (400):** Standard body paragraphs, descriptions, and non-critical data.
13. **Medium (500):** Emphasis text, form field labels, and navigation drawer items.
14. **Semibold (600):** Button text, Card Headers, and Section Titles.
15. **Bold (700):**
    - **Usage:** Critical financial numbers (e.g., **₹5,000**), Alert Headings, and Cow Tag Numbers.

### **IV. "Sunlight Mode" Visibility Rules**

16. **The "No Light Grey" Rule:** Strictly forbids **Gray 400 (**`#9CA3AF`**)** or lighter text. It washes out completely in direct sun.
17. **Critical Contrast Mandate:** Vital data points (Cow Tags, Prices, Milk Yields) must maintain a **7:1 contrast ratio** against their background (AAA Standard).
18. **High-Contrast Body:** Body text uses **Gray 900 (**`#111827`**)** or a specific high-contrast primary color (`--text-primary`), avoiding the soft dark grays common in western apps.

### **V. Formatting & Localization Standards**

19. **Line Height Strategy:**
    - **Tight (1.25):** Headings and Display text.
    - **Normal (1.5):** Body text to ensure readability.
    - **Relaxed (1.75):** Long-form help content or educational tips.
20. **Numeric Formatting (Indian System):**
    - **Separators:** Uses the Lakh/Crore system (e.g., **1,23,456.78**) rather than Western millions.
    - **Currency:** Rupee symbol (**₹**) always precedes the amount with no space (e.g., **₹1,234**).
21. **Date Format:** Strictly **DD/MM/YYYY** (e.g., 25/08/2025) to match local mental models.

### **VI. Accessibility Requirements**

22. **Dynamic Type Support:** Layouts must withstand **200% text scaling** without breaking container bounds.
23. **Button Label Safety:** Button labels are designed to fit without wrapping even at **150% text scale**.
24. **Screen Reader Optimization:** ARIA labels are prioritized in **Gujarati** first for screen readers.

---

### **Would you like me to...**

Generate the `tailwind.config.js` **code block** that implements this exact typography system (including the font stack imports, custom font sizes, and weight aliases)?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, the Type Scale for Dairy Sathi is strictly "Mobile-First" and designed using `sp` (scale-independent pixels) to ensure accessibility and readability in outdoor farm environments.

### 1. Font Families

The system utilizes a three-typeface stack to handle multi-lingual content and financial precision:

- **Primary UI:** **Inter**. Used for all standard interface text, headings, and buttons due to its clean legibility on digital screens.
- **Regional Scripts:** **Noto Sans Gujarati** (and Noto Sans Devanagari for Hindi). Used for all localized content, paired with Inter to ensure visual consistency,.
- **Data & Tables:** **Roboto Mono**. Strictly enforced for all tabular data, financial tables, and milk records to ensure decimal alignment and readability of dense numerical data,.

### 2. The Type Scale (Mobile-First)

The scale follows a specific progression optimized for touch targets and readability in glare,:

| Size Class | Specifications | Usage Context |
| --- | --- | --- |
| **Extra Small** | **12sp** (12px) | Captions, timestamps, small badges, metadata, and "last updated" text,. |
| **Small** | **14sp** (14px) | Secondary text, input labels, helper text, and detailed alert context,. |
| **Base** | **16sp** (16px) | **Body text**, standard buttons, and form inputs (critical to prevent iOS auto-zoom),. |
| **Large** | **18sp** (18px) | Card titles, section subheadings, and Alert status text (e.g., "12 days overdue"),. |
| **Extra Large** | **20sp** (20px) | Section headers, prominent labels, and total summary lines,. |
| **2XL** | **24sp** (24px) | Page titles and **Animal Names** on profile headers,. |
| **3XL** | **30sp** (30px) | Dashboard summary numbers and hero text,. |
| **4XL** | **36sp** (36px) | Large display numbers for emphasis (e.g., Total Herd Count),. |

### 3. Font Weights & Hierarchy

Weights are assigned semantically to create hierarchy without relying solely on size or color, which helps in bright sunlight:

- **Normal (400):** Body text, descriptions, and general content.
- **Medium (500):** Emphasis text, form labels, navigation items, and table numbers.
- **Semibold (600):** Button text, card headers, and section titles.
- **Bold (700):** Important numbers (financial/production), alert headings, and critical information like **Cow Tag Numbers**,.

### 4. Field-First Implementation Rules

- **Contrast Requirements:** Critical data (Cow Tags, Amounts) must maintain a **7:1 contrast ratio** against the background, exceeding standard accessibility requirements,.
- **Dynamic Type:** All layouts must support **200% text scaling** without breaking. Button labels are designed to not wrap even at 150% scale to accommodate users with vision impairments.
- **Line Height:**
  - **Tight (1.25):** Large headings and display text to keep UI compact.
  - **Normal (1.5):** Body text and paragraphs for readability.
  - **Relaxed (1.75):** Long-form content and help text,.
- **Numeric Formatting:** Numbers use the Indian System (Lakh/Crore) (e.g., 1,23,456.78) and the Rupee symbol (₹) is always displayed before the amount.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, here is the definitive numbered list of the Type Scale specifications, strictly engineered for the "Field-First" mobile environment.

### **I. Font Architecture (The "Three-Typeface Stack")**

1. **Primary UI Interface:**
   - **Font:** **Inter**.
   - **Usage:** All standard English interface text, headings, buttons, and navigation labels. Chosen for its tall x-height and legibility on screens.
2. **Regional Localization:**
   - **Fonts:** **Noto Sans Gujarati** (Primary Local) and **Noto Sans Devanagari** (Hindi Fallback).
   - **Usage:** All localized content. These are paired with Inter to ensure visual consistency across languages.
3. **Data & Financials:**
   - **Font:** **Roboto Mono**.
   - **Usage:** **Strictly enforced** for all tabular data, milk records, financial tables, and dashboard counters.
   - **Reason:** Monospacing ensures decimal points align perfectly in vertical lists, which is critical for quick financial scanning.

### **II. The Mobile-First Type Scale**

Defined in `sp` (scale-independent pixels) to support system accessibility settings.

4. **Extra Small (12sp):**
   - **Usage:** Captions, relative timestamps (e.g., "2h ago"), metadata, small status badges, and "last updated" text.
5. **Small (14sp):**
   - **Usage:** Secondary text, input field labels, helper text, and detailed alert context (e.g., "Vaccination overdue by 5 days").
6. **Base (16sp):**
   - **Usage:** **Body text**, standard buttons, and **Form Inputs**.
   - **Constraint:** Must be at least 16sp to prevent iOS devices from auto-zooming when an input is focused.
7. **Large (18sp):**
   - **Usage:** Card titles, Section subheadings, and Alert status text.
8. **Extra Large (20sp):**
   - **Usage:** Section headers, prominent labels, and total summary lines.
9. **2XL (24sp):**
   - **Usage:** Page titles (Header text) and **Animal Names** on profile headers.
10. **3XL (30sp):**
    - **Usage:** Dashboard summary numbers (small cards) and hero text.
11. **4XL (36sp):**
    - **Usage:** Large display numbers for emphasis (e.g., "Total Herd Count").

### **III. Semantic Font Weights**

Weights are assigned to create hierarchy without relying solely on color, which helps in bright sunlight.

12. **Normal (400):** Standard body paragraphs, descriptions, and non-critical content.
13. **Medium (500):** Emphasis text, form field labels, navigation drawer items, and table numbers.
14. **Semibold (600):** Button text, Card Headers, and Section Titles.
15. **Bold (700):**
    - **Usage:** Critical financial numbers (e.g., **₹5,000**), Alert Headings, and **Cow Tag Numbers**.

### **IV. Field-First Implementation Rules**

16. **Critical Contrast Mandate:** Vital data points (Cow Tags, Prices) must maintain a **7:1 contrast ratio** against their background (AAA Standard).
17. **Dynamic Type Support:** Layouts must withstand **200% text scaling** without breaking container bounds.
18. **Button Label Safety:** Button labels are designed to fit without wrapping even at **150% text scale** to accommodate users with vision impairments.
19. **Line Height Strategy:**
    - **Tight (1.25):** Large headings and display text.
    - **Normal (1.5):** Body text and paragraphs.
    - **Relaxed (1.75):** Long-form help content.
20. **Numeric Formatting (Indian System):**
    - **Separators:** Uses the Lakh/Crore system (e.g., **1,23,456.78**) rather than Western millions.
    - **Currency:** Rupee symbol (**₹**) always precedes the amount with no space.

---

### **Would you like me to...**

Generate the `tailwind.config.js` **code block** that implements this exact type scale (including the custom font sizes, line heights, and font family definitions)?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6)**, the Spacing System for Dairy Sathi is built on a **4-pixel base unit**. This grid-based approach ensures visual consistency and scalability across mobile, tablet, and desktop views, while specifically accommodating the "Field-First" need for large touch targets and separation to prevent mis-taps by gloved hands.

Here is the detailed breakdown of the Spacing System:

### 1. The Spacing Scale

The system uses a progressive scale based on multiples of 4px. This standardizes the white space used throughout the application.

- **Space 1 (4px):** Micro spacing within components (e.g., between an icon and text).
- **Space 2 (8px):** Tight spacing between directly related elements.
- **Space 3 (12px):** Default vertical spacing for form fields.
- **Space 4 (16px):** Standard spacing between components; standard card padding.
- **Space 5 (20px):** Comfortable spacing for sections.
- **Space 6 (24px):** Generous spacing between major sections.
- **Space 8 (32px):** Page-level spacing.
- **Space 10 (40px):** Major section separators.
- **Space 12 (48px):** Large gap spacing.
- **Space 16 (64px):** Maximum spacing for special cases,,.

### 2. Usage Guidelines

The system defines specific applications for these spacing values to ensure rhythm and readability:

| Context | Value | Application |
| --- | --- | --- |
| **Micro** | **4px** | Icon spacing, tight element grouping. |
| **Related** | **8px** | Spacing between related buttons or list items. |
| **Forms** | **12px** | Vertical spacing between form input fields. |
| **Cards** | **16px** | Internal padding on all sides of a card,. |
| **Sections** | **24px** | Spacing between major content sections (e.g., Dashboard widgets). |
| **Page** | **32px** | Top-level page spacing. |
| **Gaps** | **48px** | Large gaps to separate distinct content areas. |

### 3. Layout & Container Padding

To ensure content never crowds the edges of the screen, strict padding rules are enforced:

- **Screen Edges:** **16px minimum** on mobile devices.
- **Card Padding:** **16px** on all sides.
- **Form Padding:** **16px horizontal** and **20px vertical** to ensure inputs are easy to target.
- **Section Spacing:** **24px** between distinct sections.
- **Desktop Padding:** Increases to **40dp** sides for larger screens.

### 4. The "Gloved-Hand" Buffer Zone

A critical rule within the Design System to accommodate farmers working with gloves or in rough conditions:

- **Non-Interactive Buffer:** Any interactive elements placed within **60dp** of each other must have a **16dp non-interactive buffer** between them. This prevents accidental taps on adjacent buttons.
- **Touch Target Spacing:** There must be a minimum of **8px** between touch targets.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6)**, here is the definitive numbered list of the Spacing System specifications, architected on the **4-pixel grid** for consistency and "Field-First" usability.

### **I. The 4-Pixel Spacing Scale**

The system uses a progressive scale based on multiples of 4px. This standardizes white space and ensures alignment.

1. **Space 1 (4px):**
   - **Usage:** Micro spacing within components (e.g., gap between an icon and its text label).
2. **Space 2 (8px):**
   - **Usage:** Tight spacing between directly related elements (e.g., buttons in a group, list items).
3. **Space 3 (12px):**
   - **Usage:** Default vertical spacing between stacked form input fields.
4. **Space 4 (16px):**
   - **Usage:** The "Standard" unit. Used for **Card Padding** (internal) and separation between unrelated components.
5. **Space 5 (20px):**
   - **Usage:** Comfortable spacing for content sections; vertical padding in forms.
6. **Space 6 (24px):**
   - **Usage:** Separation between major dashboard widgets or distinct sections.
7. **Space 8 (32px):**
   - **Usage:** Page-level top/bottom spacing.
8. **Space 10 (40px):**
   - **Usage:** Major section separators; Desktop side padding.
9. **Space 12 (48px):**
   - **Usage:** Large gaps to separate distinct modules (e.g., Header from Content).
10. **Space 16 (64px):**
    - **Usage:** Maximum spacing for hero sections or empty state illustrations.

### **II. Container & Layout Padding Rules**

Strict rules enforce "breathing room" so content never crowds the screen edges, which is critical for readability in motion.

11. **Screen Edge Padding (Mobile):** Minimum **16px** horizontal padding on all viewports.
12. **Card Internal Padding:** Fixed at **16px** on all sides.
13. **Form Container Padding:** **16px Horizontal** x **20px Vertical** to ensure input fields feel spacious and easy to target.
14. **Section Separation:** **24px** vertical gap between distinct content blocks (e.g., "Alerts" vs. "Milk Records").
15. **Desktop Side Padding:** Increases to **40dp** (Space 10) on screens larger than 1024px.

### **III. The "Gloved-Hand" Buffer Zone**

A critical safety rule for preventing mis-taps by farmers wearing gloves.

16. **Non-Interactive Buffer:** Any interactive elements placed within **60dp** of each other must have a **16dp non-interactive buffer** between them.
17. **Touch Target Separation:** There must be a minimum of **8px** physical space between any two distinct touch targets.

---

### **Would you like me to...**

Generate the `tailwind.config.js` **spacing extension** that maps these specific values (e.g., `spacing: { '4.5': '1.125rem', ... }`) to your project's utility classes?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, the Touch Target specifications for Dairy Sathi are governed by a **"Field-First Design"** philosophy. This approach specifically accounts for farmers working in rough environmental conditions, often while wearing gloves or operating devices with reduced motor precision due to physical labor.

Here is the detailed breakdown of the Touch Target architecture:

### 1. The "Gloved-Hand" Standard (Critical Specification)

While standard mobile guidelines suggest smaller targets, the Dairy Sathi Design System enforces larger dimensions to ensure usability in the field.

- **Minimum Field Target:** Interactive elements optimized for field use have a target size of **60dp x 60dp**,.
- **Buffer Zone:** To prevent accidental mis-taps, any interactive elements placed within 60dp of each other must have a **16dp non-interactive buffer** between them.
- **List Items:** All list rows (e.g., animal cards, activity logs) have a minimum height of **72dp** to ensure the entire card is easily tappable.

### 2. General Accessibility Standards (WCAG 2.1 AA)

For general interface elements (headers, standard navigation), the application adheres to strict accessibility minimums:

- **Minimum Dimensions:** All touch targets must meet the ISO/Android standard of **44px x 44px**,.
- **Spacing:** There must be a minimum of **8px** spacing between distinct interactive elements.

### 3. Component-Specific Dimensions

The system defines specific touch dimensions for key UI components:

#### A. Navigation & Menus

- **Header Icons:** Icons such as Search, AI, and Notifications have a 24px visual size but a minimum **44x44px** touch container.
- **Bottom Navigation:** The 5-tab layout ensures each tab is equally spaced, providing a generous touch area spanning the full height of the bar (56px) and 1/5th of the screen width.
- **Hamburger Menu:** The menu items are designed with sufficient vertical padding to prevent selection errors.

#### B. Floating Action Button (FAB)

The FAB is the primary action trigger and features customizable sizing:

- **Normal Size:** **56px** diameter.
- **Large Size:** **64px** diameter (User-selectable setting for enhanced accessibility),.
- **Placement:** Positioned **72px** from the bottom and **16px** from the right to ensure it does not overlap with the bottom navigation touch zones.

#### C. Forms & Inputs

- **Input Fields:** Minimum height of **48px** to ensure ease of selection.
- **Checkbox/Radio:** Designed with a **60dp** tap area, even if the visual icon is only 24dp.
- **Action Buttons:** Primary action buttons (e.g., "Save Record") have a height of **48px** to **72px** depending on priority.

### 4. Interactive Feedback

To confirm successful touches in field conditions (where screen visibility might be low due to glare), the system provides immediate feedback:

- **Visual:** Elements scale down slightly (0.95x to 0.98x) on press,.
- **Haptic:** A light vibration (10ms) confirms navigation taps, while a medium vibration (50ms) confirms long-press actions.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, here is the definitive numbered list of the Touch Target specifications, strictly engineered for the "Field-First" mobile environment.

### **I. The "Gloved-Hand" Field Standard**

This critical specification overrides standard mobile guidelines for key interactions to accommodate farmers wearing gloves or working in rough conditions.

1. **Minimum Field Target:**
   - **Size:** **60dp x 60dp** (significantly larger than the standard 48dp).
   - **Usage:** Applied to primary actions in forms (e.g., "Add Vaccine") and key workflow buttons.
2. **The "Safety Buffer" Zone:**
   - **Rule:** Any interactive elements placed within 60dp of each other must have a **16dp non-interactive buffer** between them.
   - **Purpose:** Prevents accidental mis-taps on adjacent buttons (e.g., hitting "Delete" instead of "Save").
3. **List Item Height:**
   - **Dimension:** Minimum **72dp** height for all list rows (Animal Cards, Activity Logs).
   - **Behavior:** The entire card area is tappable, not just the text.

### **II. General Accessibility Compliance (WCAG 2.1 AA)**

For standard navigation and secondary elements, the system adheres to strict accessibility minimums.

4. **Universal Minimum:**
   - **Size:** **44px x 44px** (ISO/Android Standard).
   - **Usage:** Header icons, text links, and secondary settings toggles.
5. **Interactive Spacing:**
   - **Rule:** A minimum of **8px** physical space must exist between any two distinct interactive touch targets.

### **III. Component-Specific Dimensions**

6. **Floating Action Button (FAB):**
   - **Standard Size:** **56px** diameter.
   - **Large Setting:** **64px** diameter (User-selectable accessibility setting).
   - **Positioning:** Fixed at **72px** from the bottom and **16px** from the right to avoid conflict with the Bottom Bar.
7. **Form Input Fields:**
   - **Height:** Minimum **48px** vertical height to ensure easy selection.
   - **Touch Area:** The active touch zone extends to the label area to maximize target size.
8. **Checkboxes & Radios:**
   - **Visual vs. Touch:** While the visual icon is 24dp, the invisible tappable area is **60dp** to allow "sloppy" tapping.
9. **Navigation Targets:**
   - **Header Icons:** 24px visual icon centered in a **44x44px** touch container.
   - **Bottom Tabs:** Full height (56px) and equal width (1/5th screen) touch zones.

### **IV. Haptic & Visual Feedback**

To confirm touches in high-glare environments where screen changes might be missed.

10. **Visual Confirmation:** Elements scale down slightly (0.95x - 0.98x) instantly on press.
11. **Haptic Confirmation:**
    - **Navigation Tap:** Light vibration (10ms).
    - **Long-Press:** Medium vibration (50ms).

---

### **Would you like me to...**

Generate a **CSS/Tailwind Utility Class** set (e.g., `.touch-target-gloved`, `.h-list-item`) that automatically applies these dimensions and buffer zones to your interactive elements?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)**, the usage of **Shadows** in Dairy Sathi is strictly governed by the **"Field-First Design"** philosophy. Unlike standard apps that rely heavily on shadows for depth, Dairy Sathi dynamically reduces or removes shadows based on environmental lighting conditions to ensure visibility.

Here is the detailed breakdown of the Shadow architecture:

### 1. Environmental Adaptation Rules

The Design System dictates that shadow usage must change based on the active viewing mode:

- **Sunlight Mode (Outdoors / 6 AM - 8 PM):**
  - **Rule:** **Reduced Shadows.** The system prefers **borders** over shadows to define component boundaries.
  - **Reasoning:** In intense sunlight, screen glare washes out subtle software shadows, making elements blend into the background. Borders provide the necessary hard contrast for edge detection.
- **Night Vision Mode (Dark Barns / 4 AM - 6 AM):**
  - **Rule:** **NO Shadows.** Shadows are removed entirely.
  - **Reasoning:** In the monochromatic red scheme used to preserve scotopic (low-light) vision, shadows reduce contrast and clarity. The interface relies strictly on high-contrast borders to define edges,.
- **Standard Mode (Indoors / Office):**
  - **Rule:** **Standard Elevation.** Uses standard material design-style shadows to create depth and hierarchy when lighting conditions are controlled.

### 2. Shadow Scale (Depth Levels)

When shadows are active (Standard Mode), the system uses a progressive scale to indicate elevation (z-index):

- **Shadow Small:** Subtle elevation for **Cards** and flat surfaces (e.g., `0 1px 3px rgba(0,0,0,0.1)`).
- **Shadow Default:** Standard elevation for **Buttons** and interactive elements.
- **Shadow Medium:** Used for elevated dropdowns and floating menus.
- **Shadow Large:** Used for **Modal Dialogs** and overlays to indicate they are sitting on top of the interface.
- **Shadow Extra Large:** Reserved for the **Floating Action Button (FAB)** and prominent floating elements.

### 3. Component-Specific Implementation

- **Floating Action Button (FAB):**
  - Uses a **Prominent (6dp)** shadow to ensure it floats above all content and the navigation bar.
  - **Visual Detail:** The shadow includes a **primary color tint** (Blue) rather than pure black, adding depth and vibrancy,.
- **Cards (Animal/Alert Cards):**
  - Use a **Subtle** shadow (`0 2px 4px`) in Standard Mode.
  - **Interaction:** On tap/press, the shadow reduces slightly (or the card scales down), simulating a physical button press.
  - In Sunlight Mode, this shadow is replaced or augmented by a 1px solid border,.
- **Navigation Bars:**
  - **Header:** Uses a "Subtle shadow" to separate the fixed header from scrolling content,.
  - **Bottom Navigation:** Uses a "Subtle shadow upward" to define the top edge of the bar against the content,.

### 4. Technical Specifications

- **CSS Approach:** Shadows are implemented using utility classes (Tailwind CSS) but are conditionally applied based on the theme root class (e.g., `.theme-sunlight` overrides shadow utilities to `shadow-none` or `shadow-sm`).
- **Performance:** Shadows are CSS-based (`box-shadow`) and do not use bitmap assets, ensuring fast rendering even on low-end devices.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, here is the definitive numbered list of Shadow Specifications, architected to adapt to field lighting conditions.

### **I. Environmental Shadow Architecture**

The usage of shadows is dynamic, changing based on the active "Field-First" mode to ensure visibility.

1. **Sunlight Mode (High Glare):**
   - **Rule:** **Reduced Shadows.**
   - **Implementation:** Shadows are minimized. The system relies on **1px Solid Borders** to define component edges because sunlight glare washes out subtle software shadows.
2. **Night Vision Mode (Dark Barn):**
   - **Rule:** **NO Shadows.**
   - **Implementation:** Shadows are **completely removed**. In the low-contrast red scale, shadows obscure details. Components rely strictly on high-contrast borders for separation.
3. **Standard Mode (Indoor):**
   - **Rule:** **Standard Elevation.**
   - **Implementation:** Uses a full Material Design-style shadow scale to convey depth and hierarchy.

### **II. The Elevation Scale (Standard Mode)**

When shadows are active, they follow a strict z-index hierarchy.

4. **Shadow Small (Level 1):**
   - **Usage:** **Cards** and flat surfaces.
   - **Spec:** `0 1px 3px rgba(0,0,0,0.1)` (Subtle lift).
5. **Shadow Default (Level 2):**
   - **Usage:** **Buttons** and small interactive elements.
6. **Shadow Medium (Level 3):**
   - **Usage:** Dropdown menus and Popovers.
7. **Shadow Large (Level 4):**
   - **Usage:** **Modal Dialogs** and Alert overlays (indicating they block interaction below).
8. **Shadow Extra Large (Level 5):**
   - **Usage:** **Floating Action Button (FAB)**.
   - **Detail:** Often includes a **primary color tint** (Blue/Orange) for vibrancy, rather than pure gray.

### **III. Component-Specific Implementation**

9. **Floating Action Button (FAB):**
   - **Elevation:** Uses a **Prominent (6dp)** shadow to ensure it visually "floats" above the content and bottom bar.
10. **Card Interaction:**
    - **Behavior:** On press, shadows **reduce** slightly (or the card scales down 2%) to simulate a physical button depression.
11. **Navigation Separation:**
    - **Header:** Uses a "Subtle" shadow to separate the fixed top bar from scrolling content.
    - **Bottom Nav:** Uses a "Subtle Upward" shadow to define the boundary against page content.

---

### **Would you like me to...**

Generate the **Tailwind CSS configuration** code that automatically toggles these shadows off for `.theme-night` and replaces them with borders for `.theme-sunlight`?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, the Navigation Components in Dairy Sathi are architected to provide consistent, thumb-friendly access to core features while maximizing screen real estate for data. The system comprises four primary elements: a Fixed Header, a Bottom Navigation Bar, a Hamburger Menu (Navigation Drawer), and a Context-Aware Floating Action Button (FAB).

Here is the detailed breakdown of the Navigation Components:

### 1. Fixed Header (Top App Bar)

The header provides global context and access to system-wide tools.

- **Dimensions:** Fixed height of **60px** with a Z-index of 100 to stay above content,.
- **Visuals:** White background with a subtle shadow (`0 1px 3px`),.
- **Layout Structure:**
  - **Left:** Hamburger Menu icon (opens drawer) or Back Arrow (on child screens),.
  - **Center:** Screen Title (e.g., "Animals List") with a dynamic count (e.g., "(125)"),.
  - **Right:** A standardized set of four icons:
    1. **Search (🔍):** Opens the global search overlay.
    2. **AI Assistant (✨):** Context-aware button that opens the AI chat pre-loaded with the current screen's context.
    3. **Notifications (🔔):** Shows a badge count of unread alerts.
    4. **More Options (⋮):** Dropdown for screen-specific actions (e.g., Bulk Selection, Export),.

### 2. Bottom Navigation Bar

The primary navigation method for switching between top-level views.

- **Dimensions:** Fixed height of **56px** at the bottom of the viewport,.
- **Tabs:** Five equal-width tabs,:
  1. **Home:** Dashboard (House icon).
  2. **Animals:** Animal List (Cow icon). Includes a **Red Badge** showing the count of animals with active alerts,.
  3. **Events:** Calendar/Timeline (Calendar icon). Includes a badge for today's tasks.
  4. **Finance:** Financial Dashboard (Rupee icon).
  5. **AI:** AI Assistant Chat (Robot/Sparkle icon),.
- **States:**
  - **Active:** Filled icon in **Primary Blue (#2563EB)** with bold text,.
  - **Inactive:** Outlined icon in Gray (#6B7280),.

### 3. Floating Action Button (FAB)

The FAB is the primary trigger for data entry, utilizing "Context-Aware" logic to adapt to the user's location.

- **Placement:** Fixed bottom-right, **16px** from the right edge and **72px** from the bottom. This specific bottom spacing provides clearance above the Bottom Navigation Bar,,.
- **Visuals:** Circular button (56px or 64px) with Primary Blue background and white icon. It uses a **6dp shadow** for elevation,.
- **Context-Aware Behavior:** The icon and single-tap action change based on the screen,:
  - **Dashboard:** Shows **Plus (+)** → Opens **Quick Actions Menu**.
  - **Animal List:** Shows **Plus + Animal** → Opens **Add Animal Form**.
  - **Records Lists:** Shows specific icons (e.g., Syringe for Vaccination) → Opens specific forms directly.
- **Interaction Logic:**
  - **Single Tap:** Executes the specific action defined by the screen context.
  - **Long Press (1+ sec):** Overrides the context to open the full **Quick Actions Menu** anywhere in the app,.

### 4. Hamburger Menu (Navigation Drawer)

A slide-in drawer for accessing secondary features and nested modules.

- **Dimensions:** Width of **280px** (mobile) or **320px** (tablet),.
- **Profile Header:** Non-collapsible top section displaying the Farm Name, Owner Name, Location, and an "Edit Profile" button,.
- **Menu Structure:** Optimized in V9.0 to 10 main items,:
  1. Dashboard
  2. Animals Management
  3. Breeding Records (Collapsible: Heat, AI, Pregnancy, Calving)
  4. Health Records (Collapsible: Vaccinations, Deworming, Dehorning, Treatments)
  5. Production & Milk (Collapsible)
  6. Financial (Collapsible)
  7. Reports & Analytics
  8. Settings (Optimized to 3 sub-items: Main Settings, Language, Backup).
  9. Help & Support
  10. About & Legal

### 5. Quick Actions Menu

A full-screen overlay triggered by the FAB on the Dashboard or via long-press.

- **Layout:** A grid of cards (3 columns on mobile) displaying the 12 most frequent actions (e.g., Record Heat, Add Income),,.
- **Customization:** Users can reorder these actions or toggle their visibility via Settings to match their workflow,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, here is the definitive numbered list of the Navigation Components, architected for consistent, thumb-friendly access.

### **I. Fixed Header (Top App Bar)**

The header provides global context and consistent access to system-wide tools.

1. **Dimensions & Positioning:**
   - **Height:** Fixed at **60px**.
   - **Z-Index:** **100** (Stays floating above all scrolling content).
   - **Visuals:** White background with a subtle shadow (`0 1px 3px`).
2. **Layout Structure:**
   - **Left:** **Hamburger Menu** icon (Default) or **Back Arrow** (on child screens).
   - **Center:** **Screen Title** (e.g., "Animals List") paired with a **Dynamic Count** (e.g., "(125)") for instant context.
   - **Right (Standardized Icon Set):**
     - **Search (🔍):** Opens global search overlay.
     - **AI Assistant (✨):** Context-aware button; opens chat pre-loaded with current screen data.
     - **Notifications (🔔):** Shows a red badge count for unread alerts.
     - **More Options (⋮):** Dropdown for screen-specific actions (Bulk Selection, Export).

### **II. Bottom Navigation Bar**

The primary method for switching between top-level views.

3. **Dimensions:**
   - **Height:** Fixed at **56px** at the bottom of the viewport.
4. **The 5-Tab Layout:**
   - **Home:** Dashboard (House icon).
   - **Animals:** Animal List (Cow icon). **Unique Behavior:** Displays a **Red Badge** showing the total count of animals with active alerts.
   - **Events:** Calendar/Timeline (Calendar icon) with "Today's Tasks" badge.
   - **Finance:** Financial Dashboard (Rupee icon).
   - **AI:** AI Assistant Chat (Robot/Sparkle icon).
5. **Visual States:**
   - **Active:** Filled icon in **Primary Blue (#2563EB)** with Bold text label.
   - **Inactive:** Outlined icon in Gray (#6B7280).

### **III. Context-Aware Floating Action Button (FAB)**

The FAB is the primary data entry trigger, utilizing logic to adapt to the user's specific location.

6. **Placement & Dimensions:**
   - **Position:** Fixed **Bottom-Right**.
   - **Spacing:** **16px** from the right edge; **72px** from the bottom (clears the Bottom Nav bar).
   - **Size:** **56px** (Standard) or **64px** (Large/Accessible).
   - **Visuals:** Primary Blue background, White icon, **6dp Shadow**.
7. **Context-Aware Logic:**
   - **Dashboard:** Icon is **Plus (+)** → Opens **Quick Actions Menu**.
   - **Animal List:** Icon is **Plus + Animal** → Opens **Add Animal Form**.
   - **Health Records:** Icon is **Syringe** → Opens **Add Vaccination**.
8. **Interaction Behaviors:**
   - **Single Tap:** Executes the screen-specific action defined above.
   - **Long Press (1s+):** Force-opens the **Quick Actions Menu** regardless of the current screen.

### **IV. Hamburger Menu (Navigation Drawer)**

A slide-in drawer for accessing secondary modules and deep links.

9. **Dimensions:**
   - **Width:** **280px** (Mobile) / **320px** (Tablet).
10. **Profile Header:**
    - **Content:** Non-collapsible section displaying Farm Name, Owner Name, Location, and "Edit Profile" button.
11. **Menu Structure (10 Items):**
    - **Primary:** Dashboard, Animals Management.
    - **Collapsible Sections:** Breeding Records, Health Records, Production & Milk, Financial.
    - **Utilities:** Reports & Analytics, Settings (Main, Language, Backup), Help & Support, About & Legal.

### **V. Quick Actions Menu**

A full-screen overlay optimized for speed.

12. **Trigger:** Activated by tapping the FAB on the Dashboard OR Long-Pressing the FAB anywhere.
13. **Layout:**
    - **Grid:** 3-column grid of cards.
    - **Content:** Displays the **12 most frequent actions** (e.g., Record Heat, Add Income, New Treatment).
14. **Customization:** Users can reorder these icons or toggle visibility in Settings to match their specific workflow.

---

### **Would you like me to...**

Generate the **React/Vue component code** for the **Context-Aware FAB**, including the switch-case logic that automatically changes the icon and action based on the current route?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, the **Fixed Header** (Top App Bar) is a persistent navigation element that anchors the user interface at the top of every screen.

Here is the detailed breakdown of the Fixed Header architecture:

### 1. Visual Specifications & Layout

- **Dimensions:** Fixed height of **60px**.
- **Position:** Fixed to the top of the viewport. It remains visible while the content scrolls underneath.
- **Layering:** It uses a **Z-index of 100** to ensure it stays above all scrolling content and floating elements (except the Quick Actions Overlay).
- **Appearance:**
  - **Background:** White (`#FFFFFF`) or Primary Color depending on the screen context and branding.
  - **Elevation:** It casts a **subtle shadow** (`0 1px 3px`) to create depth and separate it from the content below.
  - **Padding:** 0 to 16px horizontal padding.

### 2. Structural Components (Left-to-Right)

The header follows a strict three-section layout:

#### A. Left Section (Navigation)

This section changes based on the user's location in the app app hierarchy:

- **Hamburger Menu (☰):** Appears on top-level screens (Dashboard, Animal List). Tapping it opens the **Navigation Drawer** (Slide-in menu).
- **Back Arrow (←):** Appears on child screens (e.g., Animal Profile, Add Record forms). Tapping it returns the user to the previous screen.

#### B. Center Section (Context)

- **Screen Title:** Displays the name of the current screen (e.g., "Dairy Sathi," "Animals List," "Ganga").
- **Dynamic Information:**
  - **Counts:** On list screens, it often shows a count in parentheses, e.g., "Animals (125)".
  - **Greeting:** On the Dashboard, it displays a dynamic greeting, e.g., "Good Morning, Vijay".

#### C. Right Section (Global Actions)

This section houses standard utility icons that are consistently available:

1. **Search (🔍):** Opens the full-screen **Global Search** overlay.
2. **AI Assistant (✨ or 🤖):** A context-aware button added in V8.0+. Tapping it opens the AI Chat interface pre-loaded with the context of the current screen (e.g., analyzing the specific animal profile you are viewing).
3. **Notifications (🔔):** Displays a **badge count** of unread alerts or messages. Tapping it opens the notification panel.
4. **More Options (⋮):** A "kebab" menu that opens a dropdown for screen-specific secondary actions (e.g., "Export," "Select Multiple").

### 3. Interaction Standards

- **Touch Targets:** All icons within the header maintain a minimum touch target size of **44x44px** to ensure accessibility.
- **Safe Area:** The header respects device "safe areas" (notches/dynamic islands) on mobile devices.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, here is the definitive numbered list of specifications for the **Fixed Header (Top App Bar)**.

### **I. Visual Specifications & Layout**

1. **Dimensions & Positioning:**
   - **Height:** Fixed at **60px**.
   - **Position:** Sticky/Fixed to the top of the viewport.
   - **Z-Index:** **100** (Ensures it floats above all scrolling content).
2. **Appearance:**
   - **Background:** White (`#FFFFFF`) default; adapts to Dark/Night modes.
   - **Elevation:** Casts a **subtle shadow** (`0 1px 3px`) to visually separate it from the content scrolling underneath.
   - **Padding:** 0px to 16px horizontal padding depending on the density setting.

### **II. Structural Components (Left-to-Right)**

The header follows a strict three-section layout to ensure navigation consistency.

3. **Left Section (Navigation Trigger):**
   - **Behavior:** Dynamic based on hierarchy depth.
   - **Root Screens:** Displays **Hamburger Menu (☰)** icon to open the Navigation Drawer.
   - **Child Screens:** Displays **Back Arrow (←)** icon to navigate up the stack.
4. **Center Section (Contextual Title):**
   - **Screen Title:** Displays the current view name (e.g., "Animals List", "Ganga Profile").
   - **Dynamic Metadata:**
     - **Counts:** Automatically appends list counts, e.g., "Animals **(125)**".
     - **Dashboard:** Displays time-based greeting, e.g., "Good Morning, Vijay".
5. **Right Section (Global Actions):**
   - **Search (🔍):** Opens the Global Search overlay.
   - **AI Assistant (✨):** **Context-Aware Button**. Tapping this opens the AI Chat pre-loaded with the data of the *current screen* (e.g., viewing "Ganga" -> clicking AI -> AI knows context is "Ganga").
   - **Notifications (🔔):** Shows a Red Badge count for unread alerts.
   - **More Options (⋮):** "Kebab" menu for secondary screen actions (Export, Bulk Edit).

### **III. Interaction Standards**

6. **Accessibility Targets:**
   - All icons (Menu, Search, AI, etc.) reside within a minimum **44x44px** touch container, regardless of the visual icon size (usually 24px).
7. **Safe Area Compliance:**
   - The header automatically adds top padding to respect device notches and status bars (iOS Safe Area / Android Status Bar).

---

### **Would you like me to...**

Generate the **complete HTML/CSS (or React/Vue) code** for this **Fixed Header component**, including the flexbox layout and the logic to automatically toggle between the "Menu" and "Back" icons?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.4, V9.0)**, the **Hamburger Menu (Navigation Drawer)** serves as the secondary navigation structure, providing access to nested modules, reports, and administrative settings that do not require immediate visibility on the Bottom Navigation Bar.

### 1. Technical Specifications

- **Component Type:** Slide-over Navigation Drawer.
- **Dimensions:**
  - **Mobile:** Fixed width of **280px**,.
  - **Tablet:** Fixed width of **320px**.
  - **Height:** Full screen height (100vh).
- **Animation:** Smooth slide-in/slide-out transition (**200ms** duration).
- **Background:** White (`#FFFFFF`) with a semi-transparent black overlay (dimming) applied to the rest of the content to focus attention.
- **Closing Mechanisms:**
  - Tapping the **X** button (top-right of drawer).
  - Tapping the **backdrop** overlay.
  - Pressing the Android **Back button**.
  - Selecting a navigation destination.

### 2. Profile Header (Top Section)

The top section is **non-collapsible** and fixed at the top of the scrollable drawer area.

- **Farm Photo:** Circular thumbnail (80x80px) or default placeholder,.
- **Farm Name:** Large bold text (18px).
- **Owner Name:** Smaller gray text (14px).
- **Location:** District, State.
- **Action:** Includes an **\[Edit Profile\]** text link or button to quickly access farm settings.
- **Divider:** A border divider separates this header from the navigation list.

### 3. Navigation Structure (Optimized V9.0+)

The menu structure is optimized to **10 Main Items**, mixing single-tap destinations with collapsible accordion groups to manage density,.

#### A. Primary Navigation (Single Items)

1. **Dashboard:** (House Icon) Targets the main dashboard.
2. **Animals Management:** (Cow Icon) Targets the Animal List.

#### B. Data Management (Collapsible Groups)

These sections expand/collapse to reveal specific record lists: 3.  **Breeding Records:** (Heart Icon) Sub-items: Heat Tracking, Artificial Insemination, Pregnancy Records, Calving Records. 4.  **Health Records:** (Medical Cross Icon) Sub-items: Vaccinations, Dewormings, Dehorning, Health Issues. 5.  **Production & Milk:** (Milk Bottle Icon) Sub-items: Milk Records (Bi-monthly), Production Analytics. 6.  **Financial:** (Money Icon) Sub-items: All Transactions, Financial Reports.

#### C. Analytics & Tools (Collapsible)

7. **Reports & Analytics:** (Chart Icon) Sub-items: Farm Overview, Health Management, Financial Summary.
8. **Settings:** (Gear Icon) **Optimized to 3 sub-items**:
   - **Settings:** Main settings page (access to all 17 categories).
   - **Language Selection:** Quick language picker.
   - **Backup & Restore:** Direct access,.
9. **Help & Support:** (Question Mark Icon) Sub-items: User Guide, Video Tutorials (future), FAQ, Contact Support.

#### D. Footer (Non-Collapsible)

Located at the very bottom of the drawer list: 10. **About & Legal:** App Version display (e.g., "v11.4.6"), Privacy Policy link, Terms of Service link,.

- **Logout Button:** A distinct logout action located at the bottom.

### 4. Interaction Behaviors

- **Accordion Logic:** Tapping a main item with sub-items toggles the expansion. The menu **remembers the expand/collapse state** per user session to maintain context.
- **Active State:** The currently active screen is highlighted with a **Primary Color tint** background and bold text to indicate location,.
- **Navigation:** Tapping a sub-item navigates to that screen and automatically closes the drawer.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.4, V9.0)**, here is the definitive numbered list of specifications for the **Hamburger Menu (Navigation Drawer)**.

### **I. Technical Specifications**

1. **Component Type:** Slide-over Navigation Drawer.
2. **Dimensions:**
   - **Mobile Width:** Fixed at **280px**.
   - **Tablet Width:** Fixed at **320px**.
   - **Height:** Full screen height (100vh).
3. **Animation:** Smooth slide-in/slide-out transition with a **200ms duration**.
4. **Overlay:** Uses a semi-transparent black backdrop that dims the main content; tapping this overlay closes the drawer.
5. **Closing Mechanisms:** Triggered by the "X" button, backdrop tap, Android Back button, or selecting a destination.

### **II. Profile Header (Top Section)**

This section is **non-collapsible** and fixed at the top of the scroll view.

6. **Layout Content:**
   - **Photo:** Circular Farm/Profile thumbnail (80x80px).
   - **Farm Name:** Large Bold Text (18px).
   - **Owner Name:** Small Gray Text (14px).
   - **Location:** District, State.
7. **Primary Action:** Includes an **"Edit Profile"** link/button for quick access to farm details.
8. **Divider:** A persistent border separates this header from the scrolling menu list.

### **III. Navigation Structure (Optimized V9.0)**

The menu is architected into **10 Main Items** mixing single destinations with accordion groups.

**A. Primary Navigation (Single Items)** 9.  **Dashboard:** (House Icon) Targets the main landing page. 10. **Animals Management:** (Cow Icon) Targets the master Animal List.

**B. Data Management (Collapsible Accordions)** 11. **Breeding Records:** (Heart Icon) \* *Sub-items:* Heat Tracking, AI, Pregnancy Records, Calving Records. 12. **Health Records:** (Medical Cross Icon) \* *Sub-items:* Vaccinations, Deworming, Dehorning, Health Issues. 13. **Production & Milk:** (Milk Bottle Icon) \* *Sub-items:* Milk Records (Bi-monthly), Production Analytics. 14. **Financial:** (Money Icon) \* *Sub-items:* All Transactions, Financial Reports.

**C. Utilities & Footer** 15. **Reports & Analytics:** (Chart Icon) \* *Sub-items:* Farm Overview, Health Management, Financial Summary. 16. **Settings (Optimized):** (Gear Icon) \* *Sub-items:* Main Settings (All Categories), Language Selection, Backup & Restore. 17. **Help & Support:** (Question Mark Icon) \* *Sub-items:* User Guide, FAQ, Contact Support. 18. **Footer (About & Legal):** \* *Content:* App Version (e.g., "v11.4.6"), Privacy Policy, Terms of Service, and a distinct **Logout** button.

### **IV. Interaction Behaviors**

19. **Accordion Logic:**
    - **Toggle:** Tapping a main item expands/collapses its sub-list.
    - **Memory:** The menu **remembers** the expansion state during the user session (e.g., if you leave "Health" open, it stays open).
20. **Active State:** The current screen is highlighted with a **Primary Color Tint** background and Bold text.
21. **Navigation:** Tapping any sub-item navigates to that screen and **automatically closes** the drawer.

---

### **Would you like me to...**

Generate the **Vue/React Router configuration array** that maps these exact menu items to their respective file paths/routes?

**User**: Based on the **Comprehensive Handoff Document V11.4.6** and the **Design System**, the **Bottom Navigation Bar** is the primary method for global navigation within Dairy Sathi. It is designed as a persistent, fixed element containing five equal-width tabs, optimized for thumb reachability on mobile devices.

### 1. Visual Specifications

- **Dimensions:** Fixed height of **56px** at the bottom of the viewport.
- **Position:** Fixed (sticky) to the bottom; **Z-Index 100** to stay above scrolling content.
- **Background:** White (`#FFFFFF`) with a subtle top border (`1px solid Gray 200`) to define the edge against content.
- **Elevation:** Casts a "Subtle shadow upward" to create depth separation from the screen content.
- **Safe Area:** Includes bottom padding to accommodate device home indicators/notches (using CSS `env(safe-area-inset-bottom)`).

### 2. Tab Structure (5-Tab Layout)

The bar consists of five equally spaced tabs spanning the full screen width.

| Position | Label | Icon | Target Screen | Badge Logic |
| --- | --- | --- | --- | --- |
| **1** | **Home** | **House** (🏠) | Dashboard | None. |
| **2** | **Animals** | **Cow** (🐄) | Animal List | **Red Circle:** Count of animals with active alerts. |
| **3** | **Events** | **Calendar** (📅) | Calendar/Timeline | **Count:** Combined total of today's events and alerts. |
| **4** | **Finance** | **Rupee/Currency** (₹) | Financial Dashboard | None (Financial status shown on dashboard). |
| **5** | **AI** | **Robot/Sparkle** (🤖) | AI Chat Interface | **Pulse Animation:** When new proactive insights are available. |

### 3. State & Interaction Design

- **Active State:**
  - **Icon:** Filled variant.
  - **Color:** **Primary Blue (#2563EB)**.
  - **Label:** Bold font weight.
  - **Background:** Subtle background highlight (light tint of primary).
- **Inactive State:**
  - **Icon:** Outlined variant (2px stroke).
  - **Color:** **Gray (#6B7280)**.
  - **Label:** Normal/Regular font weight.
- **Feedback:**
  - **Visual:** Icon scales down to **0.95x** on press.
  - **Haptic:** Light vibration (**10ms**) on tap.
- **Navigation Logic:**
  - Tapping a tab navigates to the corresponding root screen.
  - The screen maintains its previous scroll position when returning.
  - Badges update in real-time as alerts are resolved or created without requiring a manual refresh.

### 4. Integration with Floating Action Button (FAB)

- **Clearance:** The FAB is positioned **72px** from the bottom edge. This provides **16px** of vertical clearance above the Bottom Navigation Bar, ensuring the FAB never overlaps or obscures the navigation tabs.
- **Scroll Behavior:** Both the Bottom Navigation Bar and the FAB remain fixed and visible while the page content scrolls behind them.

**Gemini**: Based on the **Comprehensive Handoff Document V11.4.6** and the **Design System**, here is the definitive numbered list of specifications for the **Bottom Navigation Bar**.

### **I. Visual Specifications**

1. **Dimensions & Positioning:**
   - **Height:** Fixed at **56px**.
   - **Position:** Fixed (Sticky) to the bottom of the viewport.
   - **Z-Index:** **100** (Stays floating above scrolling content).
2. **Appearance:**
   - **Background:** White (`#FFFFFF`).
   - **Border:** Top border (`1px solid Gray 200`) defines the edge.
   - **Elevation:** Casts a "Subtle Upward Shadow" to separate it from page content.
3. **Device Safety:**
   - **Safe Area:** Automatically adds bottom padding (`env(safe-area-inset-bottom)`) to respect device home indicators and notches.

### **II. Tab Structure (The 5-Tab Layout)**

The bar consists of five equally spaced tabs spanning the full screen width.

4. **Tab 1: Home**
   - **Icon:** House (🏠).
   - **Target:** Main Dashboard.
5. **Tab 2: Animals**
   - **Icon:** Cow Head (🐄).
   - **Target:** Master Animal List.
   - **Badge Logic:** Displays a **Red Circle Badge** containing the count of animals with active alerts (e.g., overdue vaccinations).
6. **Tab 3: Events**
   - **Icon:** Calendar (📅).
   - **Target:** Calendar/Timeline view.
   - **Badge Logic:** Displays a count of **Today's** events + active alerts combined.
7. **Tab 4: Finance**
   - **Icon:** Rupee/Currency Symbol (₹).
   - **Target:** Financial Dashboard.
8. **Tab 5: AI Assistant**
   - **Icon:** Robot or Sparkles (🤖/✨).
   - **Target:** AI Chat Interface.
   - **Animation:** Triggers a **Pulse Animation** on the icon when new proactive insights are generated.

### **III. State & Interaction Design**

9. **Active State:**
   - **Icon:** **Filled** variant.
   - **Color:** **Primary Blue (#2563EB)**.
   - **Label:** **Bold** font weight.
   - **Highlight:** Subtle background tint (Light Primary) indicates selection.
10. **Inactive State:**
    - **Icon:** **Outlined** variant (2px stroke).
    - **Color:** Gray (#6B7280).
    - **Label:** Regular font weight.
11. **Feedback Loops:**
    - **Visual:** Icon scales down to **0.95x** instantly on press.
    - **Haptic:** Triggers a light vibration (**10ms**) on tap.

### **IV. Layout Integration**

12. **FAB Clearance:**
    - The **Floating Action Button (FAB)** is positioned at **72px** from the bottom.
    - **Result:** This creates a **16px vertical gap** between the FAB and the Nav Bar, ensuring no overlap.
13. **Navigation Logic:**
    - **Persistence:** Tapping a tab maintains the previous scroll position of that screen.
    - **Real-Time:** Badges update instantly (via local state) without requiring a page refresh.

---

### **Would you like me to...**

Generate the **HTML/CSS (or React Native)** code block for this specific navigation bar, including the active state styling and notification badge positioning?

**User**:

### 1. Component Overview

The **Context-Aware Floating Action Button (FAB)** acts as the primary trigger for high-frequency actions. Unlike static FABs, this component dynamically adapts its icon and single-tap function based on the active screen (route), reducing navigation steps for specific workflows,.

### 2. Visual Specifications

- **Dimensions:**
  - **Standard:** 56px diameter circle.
  - **Large (Accessibility):** 64px diameter (User-selectable setting).
- **Positioning:** Fixed to the viewport.
  - **Right/Left:** 16px from the screen edge (User-configurable).
  - **Bottom:** 72px from the bottom edge. This specific spacing ensures 16px clearance above the **Bottom Navigation Bar**, preventing UI overlap,.
- **Appearance:**
  - **Background:** Primary Blue (`#3B82F6`),.
  - **Icon:** White (`#FFFFFF`), 24px size.
  - **Elevation:** 6dp shadow to establish z-index prominence above page content.
- **Animations:**
  - **Entrance:** Smooth slide-up from bottom.
  - **Transition:** Icon rotates smoothly when the screen context changes.

### 3. Functional Logic Matrix

The system must detect the current route and map the FAB's behavior and icon according to the following logic table,,:

| Screen Context | Icon Visual | Single Tap Action |
| --- | --- | --- |
| **Dashboard (Home)** | **Plus (+)** | Opens **Quick Actions Overlay Menu** (Grid of 12 customizable actions). |
| **Animal List** | **Plus (+) + Cow Silhouette** | Opens **Add New Animal** form directly. |
| **Animal Profile** | **Three Vertical Dots (⋮)** | Opens **Quick Actions Menu** pre-filtered for that specific animal context. |
| **Heat Register** | **Flame (🔥)** | Opens **Add Heat Record** form. |
| **AI Records** | **Syringe (💉)** | Opens **Add Insemination** form. |
| **Calving Records** | **Calf (🐄)** | Opens **Record Calving** form. |
| **Vaccination List** | **Syringe + Drop** | Opens **Add Vaccination** form. |
| **Deworming List** | **Pill (💊)** | Opens **Add Deworming** form. |
| **Dehorning List** | **Knife/Horn (🔪)** | Opens **Record Dehorning** form. |
| **Health Records** | **Medical Cross (🏥)** | Opens **Add Health Record** form. |
| **Financial Dashboard** | **Currency Symbol (₹)** | Opens **Add Transaction** form. |
| **Milk Records** | **Milk Bottle (🥛)** | Opens **Record Milk Production** form (Farm Level). |

### 4. Interaction Behaviors

- **Single Tap:** Executes the specific action defined in the logic matrix above.
- **Long Press (1+ Second):**
  - **Action:** Global Override. Opens the full **Quick Actions Overlay Menu** regardless of the current screen context. This allows users to access any action (e.g., "Add Expense") even while deep in a different module (e.g., "Animal List"),.
  - **Haptic Feedback:** Medium vibration (50ms) to confirm the long-press activation.
- **Feedback:** On tap, the button scales down to 0.95x size and provides a brief haptic pulse.

### 5. User Customization (Settings)

Users can modify FAB behavior via **Settings > Dashboard Preferences > FAB Settings**:

- **Context Awareness Toggle:**
  - **ON (Default):** FAB changes icon/action based on screen.
  - **OFF:** FAB always shows the Plus (+) icon and always opens the full Quick Actions Menu, providing consistent behavior for users who prefer a static interface.
- **Position:** Toggle between Right (default) and Left alignment to accommodate left-handed usage.
- **Size:** Toggle between Normal (56px) and Large (64px) for enhanced accessibility.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, here is the definitive numbered list of specifications for the **Context-Aware Floating Action Button (FAB)**.

### **I. Component Strategy**

1. **Core Function:** Acts as the primary trigger for high-frequency actions (Data Entry).
2. **Adaptive Logic:** Unlike static buttons, it dynamically changes its **Icon** and **Single-Tap Action** based on the user's current screen (Route), reducing clicks by 50% for common tasks.

### **II. Visual Specifications**

3. **Dimensions:**
   - **Standard:** **56px** diameter.
   - **Large (Accessibility):** **64px** diameter (User-selectable).
4. **Positioning (Critical):**
   - **Bottom:** Fixed at **72px** from the bottom edge.
   - *Reasoning:* This leaves exactly **16px of clearance** above the Bottom Navigation Bar (56px), preventing any UI overlap.
   - **Side:** **16px** from the Right (Default) or Left edge.
5. **Appearance:**
   - **Background:** Primary Blue (`#3B82F6`) or Action Orange depending on theme.
   - **Icon:** White (`#FFFFFF`), 24px centered.
   - **Elevation:** **6dp shadow** (Shadow Extra Large) to float above content.
6. **Animations:**
   - **Transition:** Icon rotates/morphs smoothly when navigating between screens.
   - **Press:** Scales down to **0.95x** on tap.

### **III. Context-Aware Logic Matrix (The "Brain")**

The system maps the current route to a specific icon and action.

| Screen Context | Icon Visual | Single Tap Action |
| --- | --- | --- |
| **Dashboard (Home)** | **Plus (+)** | Opens **Quick Actions Grid** (Menu). |
| **Animal List** | **Plus + Cow** | Opens **Add New Animal** form. |
| **Animal Profile** | **3 Dots (⋮)** | Opens **Profile Actions** (Edit, Move, Sell). |
| **Milk Records** | **Milk Bottle** | Opens **Record Milk (Farm Level)**. |
| **Financial** | **Rupee (₹)** | Opens **Add Transaction**. |
| **Health** | **Medical Cross** | Opens **Add Health Record**. |
| **Breeding (Heat)** | **Flame (🔥)** | Opens **Add Heat Record**. |
| **Breeding (AI)** | **Syringe (💉)** | Opens **Add Insemination**. |
| **Breeding (Calving)** | **Calf** | Opens **Record Calving**. |
| **Vaccination** | **Syringe + Drop** | Opens **Add Vaccination**. |

### **IV. Interaction Behaviors**

7. **Single Tap:** Executes the specific **Context Action** defined in the matrix above.
8. **Long Press (1+ Second):**
   - **Action:** **Global Override.** Force-opens the full **Quick Actions Menu** regardless of the current screen.
   - **Use Case:** Allows a user deep in the "Animal List" to quickly "Add Expense" without navigating back to the Dashboard.
   - **Feedback:** Triggers a **Medium Vibration (50ms)**.

### **V. User Customization Options**

Users can modify this behavior in **Settings > Dashboard Preferences**.

9. **Context Awareness Toggle:**
   - **ON (Default):** Smart switching active.
   - **OFF:** Button becomes static; always shows (+) and always opens the full menu.
10. **Alignment:** Toggle between **Right** (Default) and **Left** (Left-handed mode).
11. **Size:** Toggle between Normal (56px) and Large (64px).

---

### **Would you like me to...**

Generate the **React/Vue component code** that implements this specific "Context Switcher" logic using your router's current path state?

**User**:

### 1. Component Overview

The **Quick Actions Overlay** is a high-priority navigation modal designed to provide immediate access to the 12 most frequent farm management tasks. It serves as the primary interface for the Floating Action Button (FAB) when accessed from the Dashboard or via a global long-press override.

### 2. UI Specifications & Layout

- **Container:**
  - **Type:** Full-screen modal overlay with a semi-transparent backdrop (60% opacity black) to focus user attention.
  - **Backdrop:** Applies a blur effect to the background content.
  - **Menu Card:** Centered vertically and horizontally. White or theme-colored background with **16px rounded corners** and elevation shadow.
  - **Width:** Maximum 90% of screen width on mobile; fixed width on tablet.
  - **Padding:** 16px internal padding.
- **Header:**
  - **Title:** "Quick Actions" displayed prominently.
  - **Subtitle:** "Tap any action to continue".
  - **Controls:** A Close button ("X" icon) located at the top-right corner.
  - **Divider:** A horizontal line separates the header from the action grid.
- **Grid System:**
  - **Mobile:** 3-column layout.
  - **Tablet:** 4-column layout.
  - **Spacing:** 8px gap between action cards.
- **Action Cards:**
  - **Dimensions:** Fixed height of **80px** per card.
  - **Iconography:** 32px icons centered above text.
  - **Typography:** 1-2 word labels centered below the icon.
  - **Touch Target:** The entire card is tappable (minimum 72x72px effective target).
- **Footer:**
  - **Customization Link:** A "Customize" link at the bottom allows users to modify the menu layout.
  - **Helper Text:** "Long-press FAB for this menu anytime".

### 3. Functional Logic & Triggers

- **Primary Trigger (Context-Aware):**
  - **Context:** When the user is on the **Dashboard (Home)** screen.
  - **Interaction:** A **Single Tap** on the FAB (displaying a Plus `+` icon) opens this overlay.
- **Secondary Trigger (Global Override):**
  - **Context:** From **Any Screen** (e.g., Animal List, Reports).
  - **Interaction:** A **Long-Press (1+ second)** on the FAB overrides the screen-specific context (e.g., "Add Animal") and forces the full Quick Actions Overlay to open.
  - **Feedback:** Triggers a medium haptic vibration (50ms) to confirm the long-press activation.

### 4. Action Inventory (Default Configuration)

The menu supports 12 customizable slots. The default configuration includes:

1. **Record Heat** (🔥 Fire icon) → Opens Heat Register form.
2. **Add Insemination** (💉 Syringe icon) → Opens AI form.
3. **Record Calving** (🐄 Calf icon) → Opens Calving Register form.
4. **Add Deworming** (💊 Pill icon) → Opens Deworming form.
5. **Add Vaccination** (💉 Syringe with drop) → Opens Vaccination form.
6. **Record Dehorning** (🔪 Knife icon) → Opens Dehorning form.
7. **Add Health Record** (🏥 Hospital cross) → Opens Health/Treatment form.
8. **Add New Animal** (➕ Plus with animal) → Opens Animal Master form.
9. **Add Income** (💰 Money bag) → Opens Transaction form (Income pre-selected).
10. **Add Expense** (💸 Money with wings) → Opens Transaction form (Expense pre-selected).
11. **Add Milk Production** (🥛 Milk bottle) → Opens Bi-monthly Milk Record form.
12. **Add Individual Milk** (🥛 Milk with animal) → Opens Individual Animal Milk form (visible only if feature enabled).

### 5. User Customization

Users can modify the overlay via **Settings > Quick Actions Customization**:

- **Reordering:** Drag-and-drop interface to rearrange button positions.
- **Visibility:** Toggle switches to Show/Hide specific actions.
- **Constraint:** A minimum of **3 actions** must remain visible to prevent an empty menu.
- **Reset:** A "Reset to Default" button restores the original 12-item layout.

### 6. Dismissal Mechanisms

The overlay can be closed via the following methods:

- Tapping the **Close (X)** button in the header.
- Tapping the **Backdrop** (dimmed area outside the menu).
- Executing a **Swipe Down** gesture on the menu container.
- Pressing the **Android Back Button** or **ESC Key** (hardware).

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6)** and the **Design System**, here is the definitive numbered list of specifications for the **Quick Actions Overlay**.

### **I. Component Strategy**

1. **Purpose:** A high-priority navigation modal designed to provide immediate, thumb-friendly access to the 12 most frequent farm management tasks.
2. **Primary Interface:** Serves as the expanded menu for the **Floating Action Button (FAB)** when accessed from the Dashboard or via a global override.

### **II. UI Specifications & Layout**

3. **Modal Container:**
   - **Type:** Full-screen overlay with a semi-transparent backdrop (**60% opacity black**) to focus attention.
   - **Effect:** Applies a **blur effect** to the background content.
   - **Menu Card:** Centered vertically/horizontally. White (or theme) background with **16px rounded corners** and elevation.
   - **Width:** Max 90% (Mobile) / Fixed (Tablet).
4. **Header Section:**
   - **Title:** "Quick Actions" (Prominent).
   - **Subtitle:** "Tap any action to continue".
   - **Controls:** Close ("X") button in top-right.
   - **Divider:** Horizontal line separating header from the grid.
5. **Grid System:**
   - **Mobile:** **3-column** layout.
   - **Tablet:** **4-column** layout.
   - **Gap:** **8px** spacing between cards.

### **III. Action Card Design**

6. **Dimensions:** Fixed height of **80px** per card.
7. **Layout:**
   - **Icon:** **32px** centered at the top.
   - **Label:** 1-2 words centered below the icon.
8. **Touch Target:** The entire card surface is tappable (min **72x72px** effective target).

### **IV. Functional Logic & Triggers**

9. **Primary Trigger (Context-Aware):**
   - **Context:** **Dashboard (Home)** only.
   - **Action:** **Single Tap** on the FAB (Plus `+` icon).
10. **Secondary Trigger (Global Override):**
    - **Context:** **Any Screen** (e.g., inside Animal List).
    - **Action:** **Long-Press (1+ second)** on the FAB.
    - **Feedback:** Triggers a **Medium Haptic Vibration (50ms)** to confirm the override.

### **V. Default Action Inventory (12 Slots)**

The menu comes pre-configured with these 12 core tasks:

11. **Record Heat** (🔥) → Heat Register.
12. **Add Insemination** (💉) → AI Form.
13. **Record Calving** (🐄) → Calving Register.
14. **Add Deworming** (💊) → Deworming Form.
15. **Add Vaccination** (💉💧) → Vaccination Form.
16. **Record Dehorning** (🔪) → Dehorning Form.
17. **Add Health Record** (🏥) → Treatment Form.
18. **Add New Animal** (➕🐄) → Master Entry Form.
19. **Add Income** (💰) → Transaction (Income).
20. **Add Expense** (💸) → Transaction (Expense).
21. **Add Milk Production** (🥛) → Bulk Milk Form.
22. **Add Individual Milk** (🥛🐄) → Individual Milk Form.

### **VI. User Customization & Footer**

23. **Footer Controls:** \* **Customize Link:** Direct access to "Quick Actions Customization". \* **Helper Text:** "Long-press FAB for this menu anytime".
24. **Settings Options:**
    - **Reorder:** Drag-and-drop interface.
    - **Visibility:** Toggle Show/Hide for specific items.
    - **Constraint:** Minimum **3 actions** must remain visible.
    - **Reset:** "Restore Default" button available.

### **VII. Dismissal Mechanisms**

25. **Closing Methods:**
    - Tap **Close (X)** button.
    - Tap **Backdrop** (dimmed area).
    - **Swipe Down** gesture.
    - Android Back Button / ESC key.

---

### **Would you like me to...**

Generate the **CSS Grid / Flexbox code** for this overlay to ensure the 3-column layout is responsive and handles the customized 8px gaps correctly?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V9.0, V11.4.6)**, Breadcrumb Navigation in Dairy Sathi is a critical navigational aid designed to maintain user context within the deep hierarchy of farm data.

### 1. Component Overview

Breadcrumbs serve as a secondary navigation scheme that reveals the user's location within the app hierarchy. Due to the "Field-First" mobile constraint, this is implemented primarily as **Contextual Header Text** on mobile and **Full Breadcrumb Trails** on desktop.

### 2. Functional Specifications

- **Location:** Integrated into the **Fixed Header (Left Section)**, adjacent to the Back Arrow button.
- **Context Awareness:** The system remembers the navigation source to generate the trail dynamically.
- **RTL Support:** Breadcrumb separators (chevrons/arrows) must automatically flip horizontally when the language direction changes (e.g., if Urdu is added in the future).

### 3. Usage Scenarios & Hierarchy

The breadcrumb logic adapts based on the depth of the navigation stack:

#### A. Animal Profile Context

When viewing an individual animal, the breadcrumb establishes the relationship between the list view and the specific entity.

- **Standard View:** Displays the path from the root list to the specific animal.
  - *Format:* `Animals > [Animal Name]`
  - *Example:* "Animals > Ganga".

#### B. Lineage & Relationship Context

When navigating through family trees (tapping Parent or Offspring links), the breadcrumb extends to show the traversal path, ensuring the user knows how they arrived at the current profile.

- **Mother/Father Link:**
  - *Format:* `Animals > [Child Name] > Mother: [Mother Name]`
  - *Example:* "Animals > Ganga > Mother: Radha".
- **Offspring Link:**
  - *Format:* `Animals > [Parent Name] > Offspring > [Child Name]`
  - *Example:* "Animals > Ganga > Offspring > Ganga-C01".

#### C. Activity & History Context

When drilling down into specific history logs from a profile.

- **Format:** `[Animal Name] > [History Type]`
- *Example:* "Ganga > Health History".

### 4. Visual Design & Layout

- **Mobile (<640px):** Due to limited width, breadcrumbs are often condensed into the Header Title space. The Back Arrow acts as the primary navigation trigger, while the text provides the "breadcrumb context" (e.g., "Animals > Ganga") rather than interactive individual links.
- **Desktop (1024px+):** The Design System specifies full **Breadcrumb Navigation** for desktop layouts, allowing users to click any segment of the path to jump back multiple levels.
- **Typography:** Uses "Subtle" styling to differentiate it from the primary screen title, ensuring it provides context without dominating the UI.

### 5. Interaction Logic

- **Back Navigation:** Tapping the Back Arrow returns the user to the immediate parent defined in the breadcrumb path.
- **State Persistence:** The breadcrumb logic relies on the system remembering the navigation source (history stack) to ensure the "Back" action correctly reverses the breadcrumb trail.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V9.0, V11.4.6)**, here is the definitive numbered list of specifications for **Breadcrumb Navigation**.

### **I. Component Strategy**

1. **Core Purpose:** A secondary navigation scheme designed to maintain user context within deep data hierarchies (e.g., Lineage trees).
2. **Platform Adaptation:**
   - **Mobile:** Implemented as **Contextual Header Text** (due to limited width).
   - **Desktop:** Implemented as **Full Breadcrumb Trails** with interactive links.

### **II. Functional Specifications**

3. **Location:** Integrated into the **Fixed Header (Left Section)**, immediately adjacent to the Back Arrow.
4. **Dynamic Context:** The system uses the navigation history stack to generate the trail dynamically (it remembers *how* you arrived at the screen).
5. **RTL Support:** Separators (chevrons `>`) must automatically flip horizontally if the language direction changes (e.g., future Urdu support).

### **III. Hierarchy Scenarios (Navigation Paths)**

The logic adapts the displayed path based on the depth of the stack.

6. **Animal Profile Context:**
   - **Logic:** Establishes the relationship between the master list and the specific entity.
   - **Format:** `Animals > [Animal Name]`
   - **Example:** "Animals > Ganga"
7. **Lineage Context (Parent Traversal):**
   - **Logic:** When clicking a "Mother" link, the breadcrumb shows the traversal path.
   - **Format:** `Animals > [Child Name] > Mother: [Mother Name]`
   - **Example:** "Animals > Ganga > Mother: Radha"
8. **Lineage Context (Offspring Traversal):**
   - **Format:** `Animals > [Parent Name] > Offspring > [Child Name]`
   - **Example:** "Animals > Ganga > Offspring > Ganga-C01"
9. **History Log Context:**
   - **Logic:** Drilling down into specific logs from a profile.
   - **Format:** `[Animal Name] > [History Type]`
   - **Example:** "Ganga > Health History"

### **IV. Visual Design & Layout**

10. **Mobile Implementation (<640px):**
    - **Constraint:** Condensed into the **Header Title** space.
    - **Interaction:** The text provides visual context only (non-interactive). The **Back Arrow** acts as the primary interactive trigger to move up the chain.
11. **Desktop Implementation (1024px+):**
    - **Expansion:** Displays the full path (e.g., `Home / Animals / Ganga`).
    - **Interaction:** Users can click *any* segment of the path to jump back multiple levels instantly.
12. **Typography:** Uses **"Subtle" styling** (lighter weight or slightly smaller size than the main page title) to ensure it provides context without competing for attention.

### **V. Interaction Logic**

13. **Back Navigation:** Tapping the Back Arrow returns the user to the *immediate parent* defined in the breadcrumb path.
14. **State Persistence:** The logic relies on the system remembering the navigation source to ensure the "Back" action correctly reverses specific deep-dives (e.g., traversing 3 generations of cows).

---

### **Would you like me to...**

Generate the **React Router / Vue Router logic** to automatically generate these breadcrumb strings based on your route parameters (e.g., taking `:id` and fetching the animal name)?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.0)** and the **Design System**, the Dashboard serves as the central command center for the farm. It is architected as a **vertical scrolling view** containing six distinct functional sections, optimized for mobile usage in field conditions.

### 1. Dashboard Layout Architecture

The dashboard is structured as a vertical stack of cards and widgets, anchored by fixed navigation elements.

- **Fixed Header:** 60px height. Contains Hamburger Menu, App Title, Search, AI Assistant, and Notifications.
- **Main Content Area:** Scrollable container housing the 6 primary sections.
- **Refresh Mechanism:** "Pull to Refresh" gesture triggers data reload from IndexedDB and attempts background cloud sync.
- **Loading State:** Initial render target <300ms using cached data.

---

### 2. Section 1: Herd Count Cards

**Purpose:** Provides an immediate visual inventory of the farm's animal population.

- **Layout:** 3-column × 2-row grid (6 cards total).
- **Card Components:**
  - **Visual:** Large bold number (Count), Category Label, and Species Icon (Silhouette).
  - **Background Coding:** Subtle pastel backgrounds for quick visual differentiation.
- **Data Logic:** Real-time count of **Active** animals only (excludes Archived/Sold/Deceased).
- **Categories:**
  1. **Cows:** Adult females (Light brown/cream background).
  2. **Buffaloes:** Adult females (Darker gray/slate background).
  3. **Heifers:** Females 13+ months not yet calved (Lavender background).
  4. **Weaners:** 7–12 months (Yellow/Orange background).
  5. **Calves:** 0–6 months (Light green/mint background).
  6. **Bulls:** Adult males (Light blue/sky background).
- **Interaction:** Tapping a card opens the **Animal List** automatically filtered to that specific category.

---

### 3. Section 2: Fertility Summary

**Purpose:** Monitors the reproductive status of the breeding-age female herd.

- **Layout:** 3-column × 2-row grid (6 cards).
- **Data Logic:** Categories can overlap (e.g., an animal can be both "Pregnant" and "Milking"). Male animals are excluded.
- **Card Components:**
  1. **Pregnant:** Count of confirmed positive PD tests (Green).
  2. **Milking:** Animals currently lactating (Blue).
  3. **Dry:** Animals dried off awaiting calving (Orange).
  4. **Open:** Animals eligible for breeding (Yellow).
  5. **Barren:** Animals marked as unable to conceive (Red - Warning).
  6. **Heifer:** Pre-first-calving females (Purple).
- **Display:** Shows both the absolute **Count** and the **Percentage** of the total breeding herd.

---

### 4. Section 3: Alerts & Reminders

**Purpose:** The critical "To-Do List" for the farmer, prioritizing urgency.

- **Display Limit:** Top 6 most urgent alerts (Overflow accessible via "View All Alerts" button).
- **Sorting Logic:**
  1. **Priority:** 🔴 Red (Overdue) → 🟠 Orange (Due Today) → 🟡 Yellow (Upcoming).
  2. **Due Date:** Soonest first.
  3. **Hierarchy:** Calving > Severe Health > Vaccination > Breeding.
- **Card Design:**
  - **Visual:** White card with a **4px solid left border** indicating priority color.
  - **Content:** Alert Title ("Vaccination Due"), Animal Name/Tag, and Status Text ("Due in 2 days" or "12 days overdue").
  - **Quick Actions:** Context-aware buttons (e.g., "Record Vaccine") directly on the card.

---

### 5. Section 4: Quick Insights (AI Powered)

**Purpose:** Proactive intelligence delivered by the Gemini AI integration.

- **Layout:** Rotating carousel of 1–3 cards.
- **Content Types:**
  - **📊 Performance:** "Ganga is your top performer. Milk production up 12%."
  - **🎯 Action Needed:** "3 animals due for vaccination this week."
  - **💡 Opportunity:** "Feed costs 40% above average. AI has optimization recommendations.".
- **Interaction:** Cards are dismissible or have specific action buttons ("View Profile", "Get Recommendations").

---

### 6. Section 5: Recent Activities

**Purpose:** A chronological audit trail of farm operations.

- **Display Limit:** Last 6 recorded entries.
- **Layout:** Vertical timeline list.
- **Card Design:**
  - **Icon:** Color-coded activity icon (e.g., Syringe for Health, Flame for Heat).
  - **Text:** Natural language description (e.g., "Ganga vaccinated with FMD").
  - **Timestamp:** Relative time (e.g., "2 hours ago").
- **Interaction:** Tapping an entry opens the specific record detail popup, not just the animal profile.

---

### 7. Section 6: Quick Navigation Buttons

**Purpose:** Fast access to specific data entry modules without using the menu.

- **Layout:** Horizontal scrollable row.
- **Components:** 10 equal-width cards featuring an icon and label.
  - *Buttons:* All Animals, Heat Records, AI Records, Calving Records, Vaccination Records, Deworming Records, Health Records, Finance Records, Dehorning Records, Milk Records.
- **Design:** White background with subtle border; tap navigates directly to the filtered list view for that module.

---

### 8. User Customization (Settings)

Users can configure the dashboard layout via **Settings > Dashboard Preferences**:

- **View Density:** Standard vs. Compact view.
- **Section Visibility:** Users can hide specific sections (e.g., hide "Recent Activities" to reduce clutter).
- **Card Details:** Toggle visibility of icons on Herd Cards or percentages on Fertility Cards.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Dashboard (Command Center)**.

### **I. Dashboard Layout Architecture**

1. **Structure:** Vertical scrolling view containing a stack of 6 functional sections.
2. **Anchors:**
   - **Top:** Fixed Header (60px) with Hamburger Menu, Title, and Action Icons.
   - **Bottom:** Fixed Navigation Bar (56px).
   - **Floating:** Context-Aware FAB (Bottom-Right).
3. **Performance:**
   - **Loading:** Target render time **<300ms** using cached IndexedDB data.
   - **Refresh:** **"Pull-to-Refresh"** gesture triggers a local reload and background cloud sync.

### **II. Section 1: Herd Count Cards (Inventory)**

**Purpose:** Instant visual inventory of the animal population.

4. **Layout:** **3-column × 2-row grid** (6 cards total).
5. **Data Logic:** Counts **Active** animals only (excludes Sold/Deceased).
6. **Card Components:**
   - **Visual:** Large Bold Count (Roboto Mono), Category Label, Species Silhouette Icon.
   - **Action:** Tapping opens the **Animal List** filtered to that category.
7. **Categories & Styling:**
   - **Cows:** Adult Females (Light Brown/Cream background).
   - **Buffaloes:** Adult Females (Dark Gray/Slate background).
   - **Heifers:** Females 13m+ (Lavender background).
   - **Weaners:** 7–12 months (Yellow/Orange background).
   - **Calves:** 0–6 months (Mint Green background).
   - **Bulls:** Adult Males (Light Blue background).

### **III. Section 2: Fertility Summary**

**Purpose:** Monitors the reproductive funnel of the breeding herd.

8. **Layout:** **3-column × 2-row grid** (6 cards).
9. **Data Logic:** Overlapping categories allowed (e.g., "Pregnant" + "Milking"). Males excluded.
10. **Card Content:** Displays absolute **Count** and **Percentage** of total breeding herd.
11. **Categories:**
    - **Pregnant:** Confirmed PD+ (Green).
    - **Milking:** Currently lactating (Blue).
    - **Dry:** Dried off/Pre-calving (Orange).
    - **Open:** Eligible for breeding (Yellow).
    - **Barren:** Marked as unable to conceive (Red).
    - **Heifer:** Pre-first calving (Purple).

### **IV. Section 3: Alerts & Reminders**

**Purpose:** The farmer's prioritized "To-Do List".

12. **Display Limit:** Top **6** most urgent alerts (Overflow accessible via "View All").
13. **Sorting Logic:**
    - **Priority 1:** 🔴 Red (Overdue/Critical).
    - **Priority 2:** 🟠 Orange (Due Today).
    - **Priority 3:** 🟡 Yellow (Upcoming).
    - **Tie-Breaker:** Due Date (Soonest first) -> Hierarchy (Calving > Health > Vax > Breeding).
14. **Card Design:**
    - **Indicator:** **4px solid left border** indicating priority color.
    - **Content:** Title ("Vaccination Due"), Context ("Ganga - 12 days overdue").
    - **Action:** Direct "Quick Action" button on the card (e.g., "Record Vaccine").

### **V. Section 4: Quick Insights (AI Powered)**

**Purpose:** Proactive intelligence from the Gemini integration.

15. **Layout:** Rotating carousel of 1–3 cards.
16. **Content Types:**
    - **Performance:** "Ganga is top performer (+12% milk)."
    - **Action:** "3 animals due for vaccination."
    - **Opportunity:** "Feed costs high. Tap for optimization."
17. **Interaction:** Cards are dismissible or link to deep analysis.

### **VI. Section 5: Recent Activities**

**Purpose:** Chronological audit trail of farm operations.

18. **Display Limit:** Last **6** recorded entries.
19. **Layout:** Vertical timeline list.
20. **Card Design:**
    - **Icon:** Color-coded activity icon (Syringe, Flame, etc.).
    - **Text:** Natural language summary (e.g., "Ganga vaccinated for FMD").
    - **Timestamp:** Relative time (e.g., "2 hours ago").
21. **Interaction:** Tapping opens the specific **Record Detail Popup** (not just the profile).

### **VII. Section 6: Quick Navigation Buttons**

**Purpose:** One-tap access to specific data modules without using the drawer.

22. **Layout:** Horizontal scrollable row.
23. **Components:** 10 equal-width cards (Icon + Label).
    - *Targets:* All Animals, Heat, AI, Calving, Vaccination, Deworming, Health, Finance, Dehorning, Milk.
24. **Action:** Navigates directly to the list view for that module with filters pre-applied.

### **VIII. User Customization**

Accessible via **Settings > Dashboard Preferences**.

25. **View Density:** Toggle between **Standard** (Full cards) and **Compact** (Reduced padding).
26. **Section Visibility:** Checkboxes to Show/Hide entire sections (e.g., Hide "Recent Activities" for cleaner look).
27. **Detail Level:** Toggle Icons on Herd Cards or Percentages on Fertility Cards.

---

### **Would you like me to...**

Generate the **Vue.js / React code structure** for this Dashboard, comprising the parent container and the 6 child components (e.g., `<HerdCountGrid />`, `<AlertsList />`)?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V6.0)**, the **Herd Count Cards** serve as **Section 1** of the Dashboard. They provide an immediate, visual inventory of the farm's animal population, categorized by species, age, and gender.

Here is the detailed technical specification for the Herd Count Cards:

### 1. Functional Overview

- **Purpose:** To provide a real-time, categorized breakdown of the active herd, allowing farmers to assess inventory at a glance,.
- **Data Source:** Counts are calculated in real-time from the `active_status = 'Active'` records in the `animals` table. Archived animals (Sold/Deceased) are strictly excluded,.
- **Update Trigger:** Counts update immediately upon any animal status change (e.g., adding an animal, archiving an animal, or auto-transition of age groups).

### 2. UI/UX Layout Specifications

- **Grid Layout:** The section is structured as a **3-column × 2-row grid**, creating a total of 6 cards,.
- **Mobile Responsiveness:** On smaller screens (<640px), the grid adapts to maintain readability, ensuring touch targets remain accessible.
- **Card Structure:**
  - **Primary Element:** Extra-large, bold number representing the count.
  - **Secondary Element:** Category label text below the number.
  - **Visual Element:** Species/gender silhouette icon (positioned above or beside the count).
  - **Background:** Subtle pastel background colors are used for quick visual differentiation,.

### 3. Card Definitions & Filter Logic

The system displays six distinct categories based on specific logic rules:

| Card | Filter Logic (Where...) | Visual Specs |
| --- | --- | --- |
| **1. Cows** | `Species` = 'Cow' AND `Gender` = 'Female' AND `Age Category` = 'Cow' | **Icon:** Cow silhouette<br>**Bg:** Light brown/cream, |
| **2. Buffaloes** | `Species` = 'Buffalo' AND `Gender` = 'Female' AND `Age Category` = 'Buffalo' | **Icon:** Buffalo silhouette<br>**Bg:** Light gray/slate, |
| **3. Heifers** | `Gender` = 'Female' AND `Age Category` = 'Heifer' (13-24+ months) | **Icon:** Young cow silhouette<br>**Bg:** Light pink/peach, |
| **4. Weaners** | `Age Category` = 'Weaner' (7-12 months, both genders) | **Icon:** Young animal icon<br>**Bg:** Light yellow/gold, |
| **5. Calves** | `Age Category` = 'Calf' (0-6 months, both genders) | **Icon:** Calf silhouette<br>**Bg:** Light green/mint, |
| **6. Bulls** | `Gender` = 'Male' AND (`Age Category` = 'Bull' OR 'Young Bull') | **Icon:** Bull silhouette<br>**Bg:** Light blue/sky, |

### 4. Interaction Design

- **Tap Behavior:** Tapping any individual card navigates the user to the **Animal List Screen**.
- **Contextual Filtering:** The list opens with a **pre-applied filter** matching the tapped card category. For example, tapping "Heifers" opens the list showing *only* active Heifers,.
- **Visual Feedback:** The Animal List header displays an active filter indicator to confirm the current view.

### 5. User Customization (Settings)

Users can modify the appearance of these cards via **Settings > Dashboard Preferences**:

- **Toggle Icons:** Users can turn off icons for a more compact text-only display,.
- **Section Visibility:** The entire Herd Count section can be hidden if the user prefers to prioritize Alerts or Activities,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V6.0)**, here is the definitive numbered list of specifications for the **Herd Count Cards (Dashboard Section 1)**.

### **I. Functional Strategy**

1. **Core Purpose:** Provides an immediate, categorized inventory of the farm's population to assess herd composition at a glance.
2. **Data Source:**
   - **Live Calculation:** Counts are derived in real-time from records where `active_status = 'Active'`.
   - **Exclusion:** Strictly excludes all Archived, Sold, or Deceased animals.
3. **Update Triggers:** Updates instantly upon:
   - Adding/Deleting an animal.
   - Changing an animal's status (e.g., Active -> Sold).
   - **Auto-Transition:** Nightly jobs that promote animals to new age groups (e.g., Calf -> Weaner).

### **II. UI/UX Layout Specifications**

4. **Grid Architecture:**
   - **Layout:** **3-column × 2-row grid** (Total 6 Cards).
   - **Responsiveness:** Fluid scaling ensures readability on small mobile screens (<360px width) without breaking layout.
5. **Card Structure:**
   - **Primary:** Extra-Large Bold Number (Roboto Mono font for data).
   - **Secondary:** Category Label (Inter font).
   - **Visual:** Silhouette Icon (Species/Gender specific).
   - **Container:** Rounded corners (8px) with subtle pastel background colors.

### **III. Card Definitions & Logic Matrix**

The grid displays 6 distinct categories mapped to specific database filters.

6. **Card 1: Cows**
   - **Filter:** `Species`='Cow' + `Gender`='Female' + `Age`='Adult'.
   - **Visuals:** Cow Icon | **Bg:** Light Brown/Cream.
7. **Card 2: Buffaloes**
   - **Filter:** `Species`='Buffalo' + `Gender`='Female' + `Age`='Adult'.
   - **Visuals:** Buffalo Icon | **Bg:** Light Gray/Slate.
8. **Card 3: Heifers**
   - **Filter:** `Gender`='Female' + `Age`='Heifer' (13m - Calving).
   - **Visuals:** Young Cow Icon | **Bg:** Light Pink/Lavender.
9. **Card 4: Weaners**
   - **Filter:** `Age`='Weaner' (7-12 months).
   - **Visuals:** Generic Young Icon | **Bg:** Light Yellow/Gold.
10. **Card 5: Calves**
    - **Filter:** `Age`='Calf' (0-6 months).
    - **Visuals:** Calf Icon | **Bg:** Mint Green.
11. **Card 6: Bulls**
    - **Filter:** `Gender`='Male' + `Age` > 6 months.
    - **Visuals:** Bull Icon | **Bg:** Light Blue/Sky.

### **IV. Interaction Design**

12. **Navigation Behavior:**
    - **Action:** Tapping a card navigates to the **Animal List Screen**.
    - **Smart Filtering:** The destination list opens with the **Filter pre-applied**.
      - *Example:* Tapping "Heifers (12)" opens Animal List showing *only* those 12 active Heifers.
13. **Visual Feedback:**
    - **Press State:** Card scales down to **0.95x** opacity/size on touch.
    - **List Header:** The destination screen shows an active "Filtered by: Heifers" chip.

### **V. User Customization**

14. **Dashboard Preferences:**
    - **Compact Mode:** Toggle to hide Icons (Text + Number only).
    - **Visibility:** Option to Hide the entire Herd Count section to prioritize Alerts.

---

### **Would you like me to...**

Generate the **SQL Query** or **Supabase/Firebase logic** needed to calculate these 6 specific counts efficiently in a single database call?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V7.0, V6.0)**, the **Fertility Summary Cards** constitute **Section 2** of the Dashboard. This component provides a real-time, categorized breakdown of the reproductive status of the farm's breeding-age female population.

### 1. Functional Overview

- **Purpose:** To give farmers an immediate snapshot of herd fertility efficiency and identifying animals requiring attention (e.g., "Open" animals need breeding, "Barren" animals may need culling).
- **Target Population:** Strictly limited to **breeding-age females** (Heifers, Cows, Buffaloes).
- **Exclusions:**
  - **Males:** Bulls and Young Bulls are strictly excluded from all fertility counts.
  - **Young Females:** Calves (0-6 months) and Weaners (7-12 months) are excluded as they are not yet reproductively active.

### 2. UI Layout & Structure

- **Grid System:** A **3-column × 2-row grid**, resulting in 6 equal-sized cards.
- **Card Content:**
  - **Primary Data:** Large bold number representing the count.
  - **Secondary Data:** Percentage of the total breeding-age female herd (e.g., "12%").
  - **Label:** Status name (e.g., "Pregnant").
  - **Visual:** Status-specific icon/emoji.
  - **Background:** Color-coded background tint for quick visual recognition.

### 3. Category Definitions & Logic

The six cards are defined by specific logic rules based on the `production_stage` and `age_category` fields. Unlike the Herd Count, these categories **can overlap** (an animal can be in two categories simultaneously),.

| Card Label | Filter Logic | Visual Specs | Overlap Rules |
| --- | --- | --- | --- |
| **1. Pregnant** | `production_stage` includes 'Pregnant' | **Color:** Green/Light Green<br>**Icon:** Pregnant Cow 🤰 | Can overlap with **Milking** (early pregnancy) or **Dry** (late pregnancy)., |
| **2. Milking** | `production_stage` includes 'Milking' | **Color:** Blue/Light Blue<br>**Icon:** Milk Bucket 🥛 | Can overlap with **Pregnant** or **Open**. Cannot overlap with Dry., |
| **3. Dry** | `production_stage` includes 'Dry' | **Color:** Orange/Amber<br>**Icon:** Stop Sign/Rest 🛑 | Can overlap with **Pregnant**. Cannot overlap with Milking., |
| **4. Open** | `production_stage` includes 'Open' | **Color:** Yellow/Gold<br>**Icon:** Magnifying Glass 🔍 | Can overlap with **Milking**. Cannot overlap with Pregnant. Indicates ready for breeding., |
| **5. Barren** | `production_stage` includes 'Barren' | **Color:** Red/Pink<br>**Icon:** Warning ⚠️ | Can overlap with Milking or Dry. Indicates reproductive failure., |
| **6. Heifer** | `age_category` = 'Heifer' | **Color:** Purple/Lavender<br>**Icon:** Young Cow 🐄 | Mutually exclusive from other cards (until first calving)., |

### 4. Calculation Rules

- **Total Base for Percentages:** The denominator for percentage calculations is the sum of **Active** females in the `Heifer` and `Adult` (Cow/Buffalo) age categories.
- **Overlap Handling:** Because an animal can be both "Pregnant" and "Milking", the sum of the percentages across these cards may exceed 100%. This is intentional behavior to reflect the multi-state nature of dairy cattle,.

### 5. Interaction Design

- **Tap Action:** Tapping any card navigates the user to the **Animal List Screen**.
- **Contextual Filtering:** The list opens with a pre-applied filter corresponding to the tapped card.
  - *Example:* Tapping "Open" opens the list showing only animals where `production_stage` = 'Open',.
- **Visual Feedback:** The card highlights on touch, and the target list header displays the active filter (e.g., "Filter: Open Animals").

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V7.0, V6.0)**, here is the definitive numbered list of specifications for the **Fertility Summary Cards (Dashboard Section 2)**.

### **I. Functional Strategy**

1. **Core Purpose:** Provides a real-time snapshot of reproductive efficiency, highlighting critical groups like "Open" (Needs Breeding) or "Barren" (Needs Culling).
2. **Target Population:** Strictly limited to **Breeding-Age Females** (Heifers + Adult Cows/Buffaloes).
3. **Strict Exclusions:**
   - **Males:** Bulls and Young Bulls are excluded.
   - **Immature Females:** Calves (0-6m) and Weaners (7-12m) are excluded.

### **II. UI Layout & Structure**

4. **Grid System:** **3-column × 2-row grid** (6 equal-sized cards).
5. **Card Content:**
   - **Primary:** Large Bold Count.
   - **Secondary:** **Percentage** of the total breeding herd (e.g., "12%").
   - **Visuals:** Status Label + Status-Specific Icon.
   - **Background:** Color-coded tint matching the status semantics.

### **III. Category Definitions & Logic Matrix**

Unlike Herd Counts, these categories **can overlap** (e.g., a cow can be both Pregnant and Milking).

| Card Label | Filter Logic | Visual Specs | Overlap Rules |
| --- | --- | --- | --- |
| **1. Pregnant** | `production_stage` includes 'Pregnant' | **Color:** Green (`#DCFCE7`)<br>**Icon:** Pregnant Cow | Overlaps with **Milking** (early) or **Dry** (late). |
| **2. Milking** | `production_stage` includes 'Milking' | **Color:** Blue (`#DBEAFE`)<br>**Icon:** Milk Bucket | Overlaps with **Pregnant** or **Open**. Mutually exclusive with Dry. |
| **3. Dry** | `production_stage` includes 'Dry' | **Color:** Orange (`#FFEDD5`)<br>**Icon:** Stop Sign | Overlaps with **Pregnant**. Mutually exclusive with Milking. |
| **4. Open** | `production_stage` includes 'Open' | **Color:** Yellow (`#FEF9C3`)<br>**Icon:** Magnifying Glass | Overlaps with **Milking**. Cannot overlap with Pregnant. |
| **5. Barren** | `production_stage` includes 'Barren' | **Color:** Red (`#FEE2E2`)<br>**Icon:** Warning Triangle | Can overlap with Milking/Dry. Indicates reproductive failure. |
| **6. Heifer** | `age_category` = 'Heifer' | **Color:** Purple (`#F3E8FF`)<br>**Icon:** Young Cow | Distinct category for pre-first-calving females. |

### **IV. Calculation & Math Rules**

6. **Percentage Denominator:**
   - `Total Breeding Herd` = (Count of Active Heifers) + (Count of Active Adult Cows/Buffaloes).
   - *Note:* Percentage is calculated against this specific subset, not the total farm population.
7. **Overlap Behavior:**
   - **Sum > 100%:** The sum of percentages across all 6 cards **will exceed 100%** intentionally (e.g., a cow counted in "Pregnant" is also counted in "Milking").

### **V. Interaction Design**

8. **Navigation:** Tapping a card navigates to the **Animal List Screen**.
9. **Smart Filtering:** The destination list opens with the **Status Filter pre-applied**.
   - *Example:* Tapping "Open (5)" opens the list showing only the 5 animals needing breeding attention.
10. **Feedback:** Visual touch ripple and header confirmation ("Filtered by: Open") on the target screen.

---

### **Would you like me to...**

Generate the **SQL Logic or JavaScript function** that calculates these overlapping counts and percentages correctly from your raw animal records?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V6.1)**, the **Alert Card** is the primary UI component used to display actionable reminders within the Dashboard (Section 3) and the Show All Alerts screen (Screen 5).

Here is the detailed technical specification for the Alert Card component:

### 1. Component Architecture

The Alert Card is designed as a high-density information container that prioritizes urgency through visual cues. It follows a strict 3-section layout (Left Indicator, Center Content, Right Actions).

#### Visual Specifications

- **Dimensions:** Fluid width (responsive), auto-height based on content.
- **Background:** White (`#FFFFFF`) with conditional background tinting for high-priority states,.
- **Border Radius:** **8px** (Standard Card radius),.
- **Elevation:** Subtle shadow (`0 2px 4px rgba(0,0,0,0.1)`).
- **Padding:** **16px** on all sides.
- **Margins:** **8px** horizontal, **4px** vertical between cards in a list,.

### 2. Priority & Color System

The card utilizes a "Traffic Light" system to communicate urgency instantly. This is enforced via a **4px solid left border** and corresponding color tokens.

| Priority | Meaning | Visual Indicator | Animation |
| --- | --- | --- | --- |
| **🔴 Red** | **Overdue / Critical** | **Border:** `#EF4444` (Red 500)<br>**Text:** Bold Red status text<br>**Bg:** Optional light red tint (`#FEF2F2`) | **Pulsing Dot:** 16px circular indicator pulses (2s cycle) to draw attention,. |
| **🟠 Orange** | **Due Today / Important** | **Border:** `#F97316` (Orange 500)<br>**Text:** Bold Orange status text | Static solid dot. |
| **🟡 Yellow** | **Upcoming (1-7 Days)** | **Border:** `#F59E0B` (Amber 500)<br>**Text:** Amber status text | Static solid dot. |

### 3. Content Layout

The internal layout is divided into three distinct horizontal sections.

#### A. Left Section: Priority Indicator

- **Width:** Fixed 48px area.
- **Element:** A **16px diameter circular dot** centered vertically.
- **Color:** Matches the priority level (Red/Orange/Yellow).
- **Selection Mode:** When the user long-presses the card, this dot is replaced by a **Checkbox** for bulk actions,.

#### B. Center Section: Alert Content

This section contains three text lines with strict hierarchy rules:

- **Line 1 (Title & Subject):**
  - **Format:** `[Alert Type] for [Animal Name] ([Tag])`
  - **Typography:** 16px Medium.
  - **Styling:** "Alert Type" is Bold. "Animal Name" is **Primary Blue (#3B82F6)** to indicate it is a tappable link to the Animal Profile,.
- **Line 2 (Status Detail):**
  - **Format:** `[Days Status] | Due: [Date]`
  - **Examples:** "12 days overdue" (Red) or "Due today" (Orange).
  - **Typography:** 14px Medium. Color matches the priority level (Red/Orange/Amber),.
- **Line 3 (Contextual Data):**
  - **Format:** Context-specific metadata separated by pipes (`|`).
  - **Examples:** "Vaccine: FMD | Cost est: ₹200" or "Last dose: Oct 15".
  - **Typography:** 14px Regular, Gray 500 (`#6B7280`),.

#### C. Right Section: Action Buttons

A horizontal row of 3 icon buttons (36x36px touch targets) that provide immediate access to workflows without opening the detailed view.

1. **More Options (⋮):** Opens a context menu (View Details, View Profile, Dismiss). Leftmost in the row.
2. **Quick Action (⚡):** Opens the specific data entry form relevant to the alert (e.g., opens "Record Vaccination" form for a vaccination alert). Icon changes based on context (e.g., Syringe, Flame).
3. **Snooze (🕐):** Opens the Snooze Bottom Sheet options. Rightmost in the row,.

### 4. Special Variants

#### Dehorning Alert (Best Practices Variant)

To support animal welfare, the Dehorning Alert card includes a collapsible **"Best Practices"** section between the content and the footer.

- **Header:** "📚 Best Practices" (Collapsible).
- **Content:** Displays optimal age window (4-8 weeks) and anesthesia warnings.
- **Visuals:** Light blue informational background to distinguish it from the alert status,.

### 5. Interaction Model

- **Single Tap:** Opens the **Alert Detail Popup** (Modal) which shows full context, history, and larger action buttons,.
- **Long Press:** Activates **Selection Mode**, revealing checkboxes on all cards for bulk operations (Dismiss/Snooze/Export),.
- **Quick Action Tap:** Directly opens the associated data entry form with the animal pre-selected.
- **Auto-Clear:** The card is automatically removed from the list (archived) when the user completes the required action (e.g., recording the vaccination removes the "Vaccination Due" card),.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V6.1)**, here is the definitive numbered list of specifications for the **Alert Card Component**.

### **I. Component Architecture**

1. **Structure:** High-density container with a strict **3-section horizontal layout** (Left Indicator | Center Content | Right Actions).
2. **Visual Specifications:**
   - **Background:** White (`#FFFFFF`). *Note: High-priority cards may have a subtle Red tint (*`#FEF2F2`*) in the background.*
   - **Border Radius:** **8px** (Standard Card).
   - **Elevation:** Subtle shadow (`0 2px 4px`).
   - **Left Border:** **4px solid colored border** on the left edge acts as the primary priority indicator.
   - **Padding:** **16px** on all sides.
   - **Margins:** **8px** horizontal / **4px** vertical spacing in lists.

### **II. Priority & Color System (The "Traffic Light")**

The card communicates urgency via the Left Border and Status Text color.

3. **🔴 Red (Overdue / Critical):**
   - **Border:** Red 500 (`#EF4444`).
   - **Text:** Bold Red status text.
   - **Animation:** **Pulsing Dot** (16px circular indicator pulses on a 2s cycle).
4. **🟠 Orange (Due Today / Important):**
   - **Border:** Orange 500 (`#F97316`).
   - **Text:** Bold Orange status text.
   - **Indicator:** Static solid Orange dot.
5. **🟡 Yellow (Upcoming 1-7 Days):**
   - **Border:** Amber 500 (`#F59E0B`).
   - **Text:** Medium Amber status text.
   - **Indicator:** Static solid Yellow dot.

### **III. Content Layout (Internal Grid)**

6. **Left Section (Indicator/Select):**
   - **Width:** Fixed **48px** column.
   - **Content:** Vertically centered **16px Circular Dot** (Color-coded).
   - **Selection Mode:** On long-press, this dot transforms into a **Checkbox** for bulk actions.
7. **Center Section (Text Hierarchy):**
   - **Line 1 (Title):** `[Alert Type] for [Animal Name]`
     - *Style:* Alert Type is Bold; Animal Name is **Primary Blue (#3B82F6)** (Tappable Link).
   - **Line 2 (Status):** `[Days Overdue] | Due: [Date]`
     - *Style:* Color matches the Priority Level (Red/Orange/Yellow).
   - **Line 3 (Context):** `Vaccine: FMD | Cost: ₹200`
     - *Style:* Gray 500 (`#6B7280`), Regular weight.
8. **Right Section (Action Cluster):**
   - **Layout:** Horizontal row of 3 icon buttons (**36x36px** touch targets).
   - **Button 1 (Menu):** Vertical Ellipsis (⋮) for "View Details" or "Dismiss".
   - **Button 2 (Quick Action):** Context-specific icon (e.g., Syringe 💉) that opens the relevant entry form.
   - **Button 3 (Snooze):** Clock Icon (🕐) opening the Snooze Bottom Sheet.

### **IV. Special Variants**

9. **Dehorning Alert (Welfare Variant):**
   - **Addition:** Includes a collapsible **"Best Practices"** accordion between content and footer.
   - **Content:** Displays age window (4-8 weeks) and anesthesia warnings.
   - **Styling:** Light Blue background block to distinguish educational content from alert data.

### **V. Interaction Model**

10. **Single Tap:** Opens the **Alert Detail Popup** (Modal) showing full history.
11. **Long Press:** Triggers **Selection Mode** (Multi-select checkboxes appear).
12. **Quick Action Tap:** Directly opens the specific **Data Entry Form** (e.g., Vaccination Form) with the animal and vaccine type pre-filled.
13. **Auto-Clear Logic:** The card is automatically **removed/archived** instantly when the user completes the associated action (e.g., submitting the vaccination record).

---

### **Would you like me to...**

Generate the **Vue.js or React component code** for this Alert Card, including the props for `priority`, `title`, and the dynamic `onAction` handler?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, the **Activity Timeline Card** is the primary UI component used to represent individual farm operations within the Activity Log, Dashboard (Recent Activities), and Animal Profile timelines.

Here is the detailed technical specification for the Activity Timeline Card component:

### 1. Component Architecture

The card is designed as a high-density, chronological audit entry that prioritizes readability and quick scanning.

#### Visual Specifications

- **Container:** White (`#FFFFFF`) background with a **1px light gray** (`#E5E7EB`) border or no border if separated by dividers.
- **Dimensions:** Fluid width with **16px padding** on all sides.
- **Corner Radius:** **12px** (Standard Dashboard Card radius).
- **Elevation:** Uses a **Subtle Shadow** (`0 2px 4px rgba(0,0,0,0.1)`) to separate it from the background list.
- **Margins:** **8px** horizontal margin and **4px** vertical spacing between cards.

### 2. Content Layout (Three-Column Grid)

The internal layout is strictly divided into three horizontal sections: Left (Icon), Center (Content), and Right (Interaction).

#### A. Left Section: Activity Icon

- **Dimensions:** Fixed **40x40px** circular area.
- **Design:** A colored circular background containing a **24px white icon** centered within it.
- **Color Coding Logic:** The background color identifies the activity category for rapid visual scanning:
  - **🔴 Pink/Red:** Breeding Activities (Heat, AI, Calving, PD Test).
  - **🟢 Green:** Health Activities (Vaccination, Deworming, Health Issues).
  - **🔵 Blue:** Financial Activities (Income, Expense).
  - **🌫️ Gray:** Status Changes (Sold, Deceased, Transferred).
  - **🥣 Light Blue:** Milk Records.

#### B. Center Section: Content Hierarchy

This section contains three lines of text with strict typographic hierarchy:

- **Line 1: Primary Description (16px, Bold)**
  - **Format:** `[Activity Type] for [Animal Name] ([Tag])`
  - **Styling:** "Activity Type" is Bold. "Animal Name" is **Primary Blue (#3B82F6)** to indicate it is a tappable link to the Animal Profile.
  - *Example:* "Vaccination for **Ganga (GJ-101)**".
- **Line 2: Key Details (14px, Gray #6B7280)**
  - **Format:** Context-specific details separated by pipes (`|`) or bullets.
  - *Example:* "Vaccine: FMD | Cost: ₹200".
- **Line 3: Metadata (12px, Light Gray #9CA3AF)**
  - **Format:** `[Time/Date] | [Source Badge]`
  - *Example:* "2:30 PM | MANUAL".

#### C. Right Section: Interaction Indicators

- **Timestamp:** Relative time (e.g., "2h ago") displayed in the top-right corner for recent items.
- **Chevron:** A small chevron (`›`) indicates the card is tappable and leads to a detail view.

### 3. Source Attribution Badges (V9.0 Enhancement)

To distinguish between user entries and system automation, a **Source Badge** is displayed in the bottom-right of the card content area.

| Badge Label | Visual Style | Meaning |
| --- | --- | --- |
| **MANUAL** | Gray Bg / Dark Gray Text | Standard user entry via form. |
| **VOICE** | Blue Bg / Blue Text | Entry created via Voice Input. |
| **AI DIAGNOSTIC** | Purple Bg / Purple Text | Health record created with AI assistance. |
| **AUTO-GENERATED** | Green Bg / Green Text | System-created (e.g., Income from Milk Record). |

*Note: Auto-generated activity cards cannot be edited directly; users must edit the source record (e.g., the milk record) to update the activity.*

### 4. Interaction Model

- **Single Tap:** Opens the **Activity Detail Popup** (Modal). This popup shows full details, related records, and options to Edit or Delete.
- **Long Press:** Activates **Selection Mode**. The activity icon is temporarily replaced or overlayed by a **Checkbox**, allowing the user to select multiple activities for bulk actions (Delete, Export).
- **Animal Name Tap:** Tapping the highlighted animal name (Line 1) bypasses the detail popup and navigates directly to the **Individual Animal Profile**.

### 5. Grouping Logic

In the "Show All Activities" screen, cards are grouped visually under sticky headers:

- **Headers:** "Today," "Yesterday," "This Week," "November 2024" (Month/Year).
- **Sorting:** Default sort is **Chronological (Newest First)**, but can be toggled to group by Activity Type or Animal Name.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Activity Timeline Card Component**.

### **I. Component Architecture**

1. **Structure:** High-density chronological audit entry designed for rapid scanning.
2. **Visual Specifications:**
   - **Container:** White (`#FFFFFF`) background.
   - **Border:** **1px Light Gray** (`#E5E7EB`) or none if separated by dividers.
   - **Corner Radius:** **12px** (Standard Dashboard Card).
   - **Elevation:** **Subtle Shadow** (`0 2px 4px`).
   - **Padding:** **16px** internal padding.
   - **Margins:** **8px** horizontal / **4px** vertical spacing.

### **II. Content Layout (Three-Column Grid)**

3. **Left Section (Category Icon):**
   - **Dimensions:** Fixed **40x40px** circular container.
   - **Content:** **24px White Icon** centered.
   - **Color Coding Logic:**
     - 🔴 **Pink/Red:** Breeding (Heat, AI, Calving).
     - 🟢 **Green:** Health (Vaccination, Deworming).
     - 🔵 **Blue:** Financial (Income, Expense).
     - 🌫️ **Gray:** Status (Sold, Died).
     - 🥣 **Light Blue:** Milk Records.
4. **Center Section (Text Hierarchy):**
   - **Line 1 (Primary):** `[Activity Type] for [Animal Name]`
     - *Style:* Activity is Bold; Animal Name is **Primary Blue (#3B82F6)** (Tappable Link).
   - **Line 2 (Details):** `Vaccine: FMD | Cost: ₹200`
     - *Style:* 14px Medium Gray (`#6B7280`).
   - **Line 3 (Metadata):** `[Time] | [Source Badge]`
     - *Style:* 12px Light Gray (`#9CA3AF`).
5. **Right Section (Interaction):**
   - **Timestamp:** Relative time (e.g., "2h ago") in top-right.
   - **Indicator:** Small Chevron (`›`) indicating tappability.

### **III. Source Attribution Badges (V9.0)**

To distinguish entry methods, a badge appears in the metadata line.

6. **MANUAL:** (Gray Bg) Standard form entry.
7. **VOICE:** (Blue Bg) Entry via Voice Input.
8. **AI DIAGNOSTIC:** (Purple Bg) Health record created via AI Chat.
9. **AUTO-GENERATED:** (Green Bg) System-created (e.g., Income from Milk).
   - *Constraint:* Auto-generated cards cannot be edited directly; source record must be edited.

### **IV. Interaction Model**

10. **Single Tap:** Opens the **Activity Detail Popup** (Modal) with full history and Edit/Delete options.
11. **Long Press:** Triggers **Selection Mode** (Icon becomes a Checkbox) for bulk Delete/Export.
12. **Link Tap:** Tapping the **Blue Animal Name** bypasses the popup and navigates directly to the **Animal Profile**.

### **V. Grouping & Sorting**

13. **Visual Grouping:** Cards are grouped under sticky headers: "Today", "Yesterday", "This Week", "Month Year".
14. **Sorting:** Default is **Chronological (Newest First)**.

---

### **Would you like me to...**

Generate the **HTML/Tailwind CSS structure** for this card, including the conditional logic for the icon background colors based on the activity type?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.4.5, V9.0)** and the **Design System**, the **Quick Navigation Buttons** (also referred to as **Quick Access**) constitute a specific section within the Dashboard designed to provide rapid, one-tap access to high-frequency list views.

### 1. Component Overview

- **Location:** Dashboard Section 5 or 6 (depending on the specific layout configuration), typically placed towards the bottom of the dashboard vertical scroll,.
- **Purpose:** To flatten the navigation hierarchy, allowing farmers to jump directly to specific data logs (e.g., "Vaccination Records") without navigating through the Hamburger Menu or filtering the main Activity Log,.
- **Title:** Displayed as "QUICK ACCESS" (Gujarati: ઝડપી પ્રવેશ).

### 2. UI Layout & Visual Specifications

- **Container Layout:**
  - **Structure:** A single horizontal row.
  - **Scroll Behavior:** **Horizontal scroll** enabled when buttons exceed screen width. Includes momentum scrolling and snap-to-grid alignment to ensure buttons align neatly,,.
  - **Responsiveness:**
    - **Mobile:** 2 rows visible without scrolling or single horizontal scrollable row depending on density settings.
    - **Desktop:** Buttons spaced evenly across the width.
- **Button Card Design:**
  - **Dimensions:** Equal width cards (approximately **100-120px** wide).
  - **Composition:**
    - **Icon:** Medium size (**32px**) positioned at the top center.
    - **Label:** Text centered below the icon (maximum 2 lines).
  - **Styling:** White or light background with a subtle border or elevation for definition.
  - **Visual State:**
    - **Default:** Primary color icon.
    - **Hover (Desktop):** Border color change.
    - **Active/Press (Mobile):** Slight scale down (0.95x) and light blue background tint,,.

### 3. Button Inventory (Standard Configuration)

The system defines **10 standard navigation buttons** in the latest specifications (V11.x), providing direct deep links to specific modules:

| Label | Icon Visual | Target Screen |
| --- | --- | --- |
| **All Animals** | Cow Silhouette | **Animal List Screen** (Unfiltered) |
| **Heat Records** | Flame / Fire | **Heat Register List View** |
| **AI Records** | Syringe | **Artificial Insemination List View** |
| **Calving Records** | Calf / Baby Cow | **Calving Register List View** |
| **Vaccination Records** | Syringe with Drop | **Vaccination List View** |
| **Deworming Records** | Pill / Medicine | **Deworming List View** |
| **Health Records** | Medical Cross | **Health & Treatment List View** |
| **Finance Records** | Currency Symbol (₹) | **Financial Dashboard** (All Transactions) |
| **Dehorning Records** | Horn / Knife | **Dehorning List View** |
| **Milk Records** | Milk Bottle | **Milk Production Section** (Bi-monthly records) |

### 4. Interaction Behavior

- **Tap Action:** Navigates directly to the specific list view for that module.
- **Back Navigation:** Pressing "Back" from any of these target screens returns the user to the Dashboard,.
- **Scroll Indicators:** Visual fade effects at the edges of the row indicate to the user that more content is available off-screen.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.4.5, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Quick Navigation Buttons** (Quick Access).

### **I. Component Strategy**

1. **Location:** Dashboard Section 5 or 6 (typically anchored near the bottom of the scroll).
2. **Purpose:** Flattens the navigation hierarchy by providing "One-Tap Deep Links" to specific filtered record lists (e.g., jumping straight to "Vaccination History" without navigating the side menu).
3. **Section Title:** "QUICK ACCESS" (Gujarati: ઝડપી પ્રવેશ).

### **II. UI Layout & Visual Specifications**

4. **Container Layout:**
   - **Structure:** Single horizontal scrollable row.
   - **Behavior:** **Horizontal Momentum Scrolling** with snap-to-grid alignment.
   - **Visual Cues:** Uses gradient fade masks on the edges to indicate off-screen content.
5. **Button Card Design:**
   - **Dimensions:** Fixed width (approx **100-110px**) designed to display \~3.5 cards on a standard mobile screen.
   - **Composition:**
     - **Icon:** **32px** Centered at Top (Primary Color).
     - **Label:** Centered text below icon (Max 2 lines, 12sp).
   - **Feedback:** Scales down to **0.95x** with a Light Blue background tint on press.

### **III. Button Inventory (Standard 10 Items)**

The V11.x specification defines these 10 standard entry points.

| Label | Icon Visual | Target Screen |
| --- | --- | --- |
| **All Animals** | Cow Silhouette | Master Animal List (Unfiltered). |
| **Heat Records** | Flame (🔥) | Heat Register List. |
| **AI Records** | Syringe (💉) | Insemination History. |
| **Calving Records** | Calf (🐄) | Calving Register. |
| **Vaccination Records** | Syringe + Drop | Vaccination History. |
| **Deworming Records** | Pill (💊) | Deworming History. |
| **Health Records** | Medical Cross (🏥) | Treatment Log. |
| **Finance Records** | Rupee (₹) | Transaction List. |
| **Dehorning Records** | Horn/Knife (🔪) | Dehorning Log. |
| **Milk Records** | Milk Bottle (🥛) | Milk Production Log. |

### **IV. Interaction Behavior**

6. **Navigation Logic:** Tapping a button performs a "Deep Link" navigation to the specific route (e.g., `/health/vaccinations`).
7. **Back Stack:** Pressing "Back" from the destination returns the user strictly to the **Dashboard**.

---

### **Would you like me to...**

Generate the **Vue.js or React code** for this "Horizontal Scroll Snap" container, including the CSS to hide the scrollbar while maintaining functionality?

**User**:

### 1. Component Overview

**AI Insights Cards** constitute **Section 5** of the Dashboard, serving as a dedicated interface for proactive intelligence generated by the Google Gemini AI integration. Unlike standard system alerts (Section 4), which are rule-based triggers (e.g., "Vaccination Due"), AI Insights are analytical, derived from pattern recognition, anomaly detection, and comparative benchmarking,,.

- **Location:** Dashboard Section 5 (below Alerts & Reminders).
- **Header:** "AI Insights" accompanied by a **Sparkle/Star icon (✨)**,.
- **Layout:** A rotating carousel displaying **1–3 insight cards** at a time,.

### 2. UI Specifications & Visual Design

To distinguish AI-generated intelligence from critical system alerts, specific visual styling is enforced:

- **Background:** **Light Purple/Blue** tint. This visual distinction ensures users do not confuse probabilistic AI advice with deterministic system alerts (which use white backgrounds with Red/Orange/Yellow borders).
- **Iconography:**
  - **Primary Icon:** AI Sparkle (✨) to denote source.
  - **Category Tags:** Visual tags indicating the domain (Health, Breeding, Finance, Productivity).
- **Typography:**
  - **Primary Message:** Bold, 1-2 lines for scanability.
  - **Supporting Details:** Expandable text for deeper context.

### 3. Content Categories & Examples

The system generates insights across four primary domains, utilizing the RAG (Retrieval-Augmented Generation) architecture to ground suggestions in farm-specific data.

#### A. Performance Insights

Highlights animals outperforming or underperforming relative to the herd.

- **Example:** "📊 **Performance Insight:** Ganga is your top performer. Milk production up 12% this month compared to herd average.",.
- **Action:** \[View Profile\].

#### B. Actionable Intelligence

Identifies batched tasks or compliance gaps that standard alerts might miss.

- **Example:** "🎯 **Action Needed:** 3 animals due for vaccination this week. Schedule now to stay compliant.",.
- **Action:** \[View Alerts\].

#### C. Financial Opportunities

Analyzes expenditure patterns against regional benchmarks (requires user consent for anonymized comparison).

- **Example:** "💡 **Opportunity:** Feed costs 40% above average. AI has optimization recommendations.",.
- **Detail:** "Average: ₹12,500/month vs. Your cost: ₹17,500/month.".
- **Action:** \[Get Recommendations\].

#### D. Health Patterns

Detects subtle trends in health data that indicate systemic issues.

- **Example:** "✨ **Health Management Insight:** 3 animals showed heat cycle delays this month - breeding efficiency declining.".
- **Detail:** "Possible causes: Nutritional deficiency, heat stress.".
- **Action:** \[View Affected Animals\].

### 4. Interaction Model

The cards provide interactive elements to facilitate immediate action or feedback, critical for the Reinforcement Learning from Human Feedback (RLHF) loop.

- **Primary Actions:** Context-aware buttons such as "Tell Me More," "Take Action," "View Profile," or "Get Recommendations",.
- **Dismissal:** A standardized **X button** allows users to remove an insight. Dismissal data is used to train the personalization engine (e.g., if a user consistently dismisses financial insights, the system generates fewer of them),,.
- **Feedback Mechanism:**
  - **Thumbs Up/Down:** Embedded on the card to capture explicit user satisfaction,.
  - **Learning Logic:**
    - **Positive:** Increases confidence score for similar query patterns.
    - **Negative:** 3x thumbs down for a specific insight type will auto-disable that type.

### 5. Technical Implementation

- **Generation Frequency:** Insights are generated as needed, typically capped at **2–3 new insights per week** to prevent notification fatigue, though the carousel rotates daily,.
- **Processing:** Insight generation is categorized as **Tier 3 (Medium Priority)** or **Tier 4 (Low Priority)** in the AI rate-limiting architecture. To conserve the 1,500 daily request quota, these are often processed during **Off-Peak Hours (8 PM - 8 AM)** via the "Defer to Off-Peak" queue strategy,.
- **Data Source:** Insights are derived from the **AI Context Pre-Processing Pipeline**, which aggregates local data (monthly summaries, trend indicators) into compact JSON formats to minimize token usage before sending to the Gemini API,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, here is the definitive numbered list of specifications for the **AI Insights Cards Component**.

### **I. Component Strategy**

1. **Purpose:** Displays proactive intelligence derived from pattern recognition and benchmarking (Google Gemini AI) rather than rule-based triggers.
2. **Location:** Dashboard Section 5 (below Alerts & Reminders).
3. **Header:** "AI Insights" with a **Sparkle Icon (✨)**.
4. **Layout:** Rotating carousel displaying **1–3 cards** to prevent information overload.

### **II. UI Specifications & Visual Design**

To visually distinguish "Probabilistic AI Advice" from "Deterministic System Alerts":

5. **Background:** **Light Purple/Blue Tint** (e.g., `#EEF2FF`).
   - *Contrast:* Distinct from the white backgrounds of standard Alert Cards.
6. **Iconography:**
   - **Source Icon:** Sparkle (✨) on every card.
   - **Category Tags:** Visual badges for domain (e.g., 📊 Performance, 💡 Opportunity).
7. **Typography:**
   - **Headline:** Bold, 1-2 lines for scannability.
   - **Details:** Expandable text area for deeper context (e.g., benchmarking stats).

### **III. Content Categories (RAG-Driven)**

Insights are generated across four primary domains.

8. **Performance Insights:**
   - *Logic:* Benchmarking individual animal vs. herd average.
   - *Example:* "📊 Ganga is your top performer. Milk production up 12%."
9. **Actionable Intelligence:**
   - *Logic:* Batching similar upcoming tasks.
   - *Example:* "🎯 3 animals due for vaccination this week. Schedule batch?"
10. **Financial Opportunities:**
    - *Logic:* Expenditure analysis vs. regional benchmarks.
    - *Example:* "💡 Feed costs 40% above average. Tap for optimization."
11. **Health Patterns:**
    - *Logic:* Systemic trend detection.
    - *Example:* "✨ 3 animals showed heat cycle delays. Possible nutritional gap."

### **IV. Interaction Model & Feedback Loop**

12. **Primary Actions:** Context-aware buttons (e.g., "View Profile", "Get Recommendations").
13. **Dismissal:**
    - **Standard 'X':** Removes the card.
    - **Learning:** Dismissal acts as negative reinforcement for the personalization engine.
14. **Explicit Feedback:**
    - **Thumbs Up/Down:** Embedded feedback buttons.
    - **Rule:** 3x Thumbs Down on a specific topic auto-disables that insight type.

### **V. Technical Implementation**

15. **Frequency:** Capped at **2–3 new insights/week** to prevent fatigue.
16. **Processing Tier:** Classified as **Tier 3 (Medium) / Tier 4 (Low)** priority.
17. **Scheduling:** Processed during **Off-Peak Hours (8 PM - 8 AM)** via the "Defer to Off-Peak" queue to conserve the 1,500 daily API quota.
18. **Data Source:** Derived from the **AI Context Pre-Processing Pipeline** which aggregates monthly summaries into compact JSON before querying Gemini.

---

### **Would you like me to...**

Generate the **JSON Schema** used to structure these AI Insight objects (e.g., `type`, `confidence_score`, `action_link`) so you can mock the API response?

**User**: Based on the **Comprehensive Handoff Documents (V11.1.5, V11.4)** and the **Design System**, the **Sync Status Indicator** is a critical UI component that provides real-time transparency regarding data synchronization between the local IndexedDB (offline storage) and the Firebase Cloud. Given the application's offline-first architecture, this component is essential for building user trust in data integrity.

Here is the detailed technical specification for the Sync Status Indicator:

### 1. Component Location & Placement

- **Primary Location:** Top-right corner of the **Fixed Header (60px height)**, situated to the left of the Search and Notification icons,.
- **Secondary Location (Offline Mode):** A prominent **full-width banner** positioned immediately below the header.
- **Settings View:** A detailed "Sync Status Display" is available in **Settings > Sync & Storage**, showing last sync timestamp, pending operations count, and data usage metrics,.

### 2. State Logic & Visual Specifications

The indicator dynamically changes states based on network connectivity, the contents of the `sync_queue` table in IndexedDB, and the Service Worker's background processes.

#### A. Online States (Internet Available)

| State | Visual Icon | Text Label | Tooltip / Interaction |
| --- | --- | --- | --- |
| **All Synced** | **Green Checkmark Circle** (✅) | "All synced" (12px Gray) | **Tooltip:** "All changes saved to cloud. Last sync: \[Time\]". |
| **Syncing** | **Orange Animated Spinner** (🔄) | "Syncing..." + Count | **Display:** Shows pending count (e.g., "12 pending"). For large syncs, displays a percentage progress bar. |
| **Sync Failed** | **Red Warning Triangle** (⚠️) | "Sync failed" (Red) | **Tooltip:** "Could not sync. Check internet connection." <br>**Action:** Tap to trigger "Retry Now" manually. |
| **Remote Active** | **Blue Info Circle** (ℹ️) | "Other device syncing" | **Tooltip:** "Tablet is currently syncing. Refresh to see latest changes." <br>**Action:** Tap to "Refresh Now". |

#### B. Offline States (No Internet)

- **Header Indicator:** Displays the text "**\[X\] changes pending sync**" in small gray text below the main icons.
  - **Color Coding:**
    - **Green:** < 10 items pending.
    - **Yellow:** 10-50 items pending.
    - **Red:** > 50 items pending (Indicates a potential backlog issue).
- **Offline Banner:** A light yellow banner with a warning icon appears below the header.
  - **Message:** "Working offline - changes will sync automatically when internet available".
  - **Control:** Includes a dismiss button (X) that hides the banner but keeps the badge on the sync icon.

#### C. Adaptive & Environmental States (V11.4)

To preserve device resources, the sync strategy adapts to battery and network conditions, updating the indicator accordingly:

- **Low Battery (<20%):** Displays "Sync paused to save battery".
- **Poor Signal:** Displays "Sync delayed until better connection".

### 3. Interaction & Error Handling

- **Manual Trigger:** In the event of a "Sync Failed" state, the user can tap the Red Warning icon to initiate an immediate **"Retry Now"** action, bypassing the standard exponential backoff schedule.
- **Conflict Detection:** If a conflict occurs during sync (e.g., concurrent edits on different devices), the indicator resolves to a conflict state, prompting the user to open the **Conflict Resolution UI** to manually select the correct data version.
- **Background Behavior:** When the app is minimized, the sync status is managed by the Service Worker. Upon reopening the app, the indicator immediately reflects the current state of the `sync_queue`.

### 4. Data Usage Monitoring

For transparency, detailed metrics regarding the sync process are available in the **Data Management** section of Settings:

- **Last Sync:** Date and Time.
- **Pending Changes:** Exact count of unsynced records.
- **Data Consumption:** MB downloaded/uploaded this month.
- **Quota Usage:** Percentage of the Firebase free tier limits used.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.1.5, V11.4)** and the **Design System**, here is the definitive numbered list of specifications for the **Sync Status Indicator**.

### **I. Component Strategy**

1. **Core Purpose:** Provides real-time transparency for the **Offline-First Architecture**, building user trust that their "local-only" data will eventually reach the cloud.
2. **Locations:**
   - **Primary:** Top-right of the Fixed Header (Left of Search).
   - **Secondary (Offline):** Full-width yellow banner below header.
   - **Detailed:** **Settings > Sync & Storage** (Shows timestamps, queue count, data usage).

### **II. State Logic & Visual Specifications**

The indicator reacts to network status + `sync_queue` count.

3. **Online: All Synced**
   - **Icon:** **Green Checkmark Circle (✅)**.
   - **Label:** "All synced" (12px Gray).
   - **Tooltip:** "All changes saved to cloud. Last sync: \[Time\]".
4. **Online: Syncing (Active)**
   - **Icon:** **Orange Animated Spinner (🔄)**.
   - **Label:** "Syncing..." + Pending Count (e.g., "12 pending").
   - **Progress:** Shows percentage bar for large batches (>50 items).
5. **Online: Sync Failed**
   - **Icon:** **Red Warning Triangle (⚠️)**.
   - **Label:** "Sync failed" (Red).
   - **Action:** Tap triggers immediate **"Retry Now"** (bypassing backoff).
6. **Offline State (No Internet)**
   - **Header:** Displays "**\[X\] changes pending sync**".
   - **Color Logic:**
     - **Green:** < 10 items.
     - **Yellow:** 10-50 items.
     - **Red:** > 50 items (Backlog warning).
   - **Banner:** Light Yellow banner: "Working offline - saving locally."

### **III. Adaptive Behavior (V11.4)**

7. **Resource Preservation:**
   - **Low Battery (<20%):** Indicator changes to "Sync paused (Battery)".
   - **Poor Signal:** Indicator changes to "Sync delayed (Connection)".

### **IV. Interaction & Conflicts**

8. **Manual Retry:** Tapping a "Failed" icon forces an immediate retry.
9. **Conflict Resolution:**
   - **Trigger:** Concurrent edits on multiple devices.
   - **UI:** Indicator resolves to **Conflict State**; tapping opens the **Conflict Resolution UI** to merge data.
10. **Background Sync:** Upon app resume, the indicator immediately polls the Service Worker to update the `sync_queue` status.

---

### **Would you like me to...**

Generate the **React/Vue Hook** (e.g., `useSyncStatus()`) that listens to your IndexedDB `sync_queue` and Network State to output these exact UI states?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, the **Animal Profile & List Components** are the core interfaces for herd management. They are designed using a "Field-First" philosophy, prioritizing scanability, quick actions, and data depth via progressive disclosure.

### 1. Animal List Screen (Screen 2)

This screen serves as the primary registry and management hub for the herd.

#### A. Header & Controls

- **Header:** Displays "Animals List" with a dynamic count (e.g., "(125)"). Includes Search, AI Assistant, and Filter icons,.
- **Quick Stats Bar:** Located below the header, displaying three summary cards,:
  1. **Total:** Total count matching filters (Blue).
  2. **Active:** Count of non-archived animals (Green).
  3. **Alerts:** Count of animals with active alerts (Red/Orange).
- **Quick Access Tabs:** A horizontal scrollable row of filter chips for instant switching,:
  - **\[All\]**, **\[Active\]**, **\[Pregnant\]**, **\[Alerts\]**, **\[Archived\]**.

#### B. Animal List Card Component

The list consists of individual cards representing each animal.

- **Dimensions:** Vertical layout on mobile; adapts to grid on tablet/desktop,.
- **Visual Structure:**
  - **Left (Photo):** 80x80px circular photo. If no photo exists, a species-specific emoji/icon (Cow 🐮, Buffalo 🐃, Bull 🐂) is shown,.
  - **Top-Right (Alert Dot):** A 12px color-coded dot indicates status urgency,:
    - 🔴 **Red:** Urgent/Overdue Alert.
    - 🟡 **Yellow:** Upcoming Alert.
    - 🟢 **Green:** Active & Healthy.
    - ⚪ **Gray:** Archived/Inactive.
  - **Center (Content Lines):**
    1. **Identity:** Name (Bold, Primary Blue) + Tag Number (Gray). Example: **Ganga** (GJ-101),.
    2. **Status Line:** Type - Status - State. Example: "Cow - Active - Pregnant",.
    3. **Context Line:** Dynamic info based on state.
       - *Pregnant:* "Calving in 45 days | Lact. 3".
       - *Milking:* "Days in Milk: 120".
       - *Heifer:* "Age: 18 months".
    4. **Last Activity:** "Last: Vacc. 1/10/2025",.

#### C. Interactions & Context-Aware FAB

- **Single Tap:** Opens the **Individual Animal Profile**,.
- **Long Press / Swipe Right:** Opens a **Quick Actions Context Menu** (bottom sheet) with options like "Record Heat," "Add Health Record," or "Change Status",.
- **Context-Aware FAB:** On this screen, the Floating Action Button displays a "Plus + Animal" icon. Tapping it directly opens the **Add New Animal Form**,.

---

### 2. Individual Animal Profile (Screen 3)

This screen is the central data hub for a specific animal, utilizing a **Progressive Disclosure** design with 7 expandable cards to manage complexity,.

#### A. Compact Header & Stats

- **Header:** Displays animal photo (80px), Name, Tag, and Species badge. Includes AI Icon, Search, and More Options (⋮),.
- **Key Stats Grid:** A 4-column grid immediately below the header,:
  1. **Status:** Active/Sold (Green/Gray indicator).
  2. **State:** Pregnant/Open/Milking (Color-coded badge).
  3. **Lactation:** Current number (e.g., "3").
  4. **Group:** Assigned group (e.g., "Milking Group").

#### B. Seven Expandable Cards

1. **Current Status (Always Expanded):** The dashboard for the animal. Shows current fertility status (e.g., "Pregnant"), Days in Milk, last calving date, and current milk production trend. Contains context-aware action buttons like **\[Record Heat\]** or **\[Update Health\]**,.
2. **Active Alerts (Conditional):** Appears only if alerts exist. Lists top 5 urgent alerts (e.g., "Vaccination Due") with priority color bars,.
3. **Basic Information:** Complete master data (DOB, Breed, Color).
   - **Parent Links:** Mother and Father fields are **tappable links** that navigate to those animals' profiles,.
4. **Breeding History:** Summary stats (Success rate, Calves born). Lists the last 5 events (Heat, AI, Calving). Includes a link to the **Complete Breeding History** page,.
5. **Health History:** Summary of vaccinations, dewormings, and health issues. Displays a **Health Score** (circular progress). Includes a link to the **Complete Health History** page,.
6. **Offspring (Conditional):** Lists all calves born to this animal with their current status (Active/Sold) and links to their profiles. Includes gender breakdown stats,.
7. **Activities Timeline:** A chronological feed of all events (Health, Breeding, Financial) filtered for this animal. Includes filters for specific activity types,.

#### C. AI & Actions

- **AI Integration:** Tapping the AI icon in the header opens a chat pre-loaded with the animal's context, offering suggestions like "Why is Ganga's milk production declining?" or "When should I breed Ganga?",.
- **Quick Actions:** Accessible via the Header Menu (⋮) or long-pressing the FAB. Provides 12 actions (e.g., "Record Calving," "Edit Details," "Delete Animal") specific to the animal's gender and age,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, here is the definitive numbered list of specifications for the **Animal Profile & List Components**.

### **I. Animal List Screen (Screen 2)**

The primary registry for herd management.

1. **Header Architecture:**
   - **Title:** "Animals List" with Dynamic Count `(125)`.
   - **Quick Stats Bar:** Three summary cards below the header: **Total** (Blue), **Active** (Green), **Alerts** (Red).
   - **Filter Tabs:** Scrollable row of chips: `[All]`, `[Active]`, `[Pregnant]`, `[Alerts]`, `[Archived]`.
2. **Animal List Card Component:**
   - **Layout:** Vertical stack (Mobile); Grid (Tablet).
   - **Photo:** **80x80px Circular Thumbnail**. Fallback: Species Emoji (🐮/🐃).
   - **Status Dot (Top-Right):** **12px Color-Coded Indicator**.
     - 🔴 Red: Urgent Alert.
     - 🟡 Yellow: Upcoming.
     - 🟢 Green: Healthy/Active.
   - **Line 1 (Identity):** **Name** (Bold Blue) + **Tag** (Gray). *Example: "Ganga (GJ-101)"*.
   - **Line 2 (Status):** Type - Status - State. *Example: "Cow - Active - Pregnant"*.
   - **Line 3 (Context):** Dynamic state info (e.g., "Calving in 45 days" or "DIM: 120").
   - **Line 4 (Activity):** "Last: Vacc. 1/10/2025".
3. **Interaction Model:**
   - **Tap:** Opens **Individual Profile**.
   - **Swipe/Long-Press:** Opens **Quick Actions Sheet** (Heat, Health, Status).
   - **Context-Aware FAB:** Shows **"Plus + Animal"** icon; tapping opens **Add New Animal Form**.

### **II. Individual Animal Profile (Screen 3)**

Utilizes **Progressive Disclosure** via 7 expandable cards to manage data density.

4. **Compact Header & Stats:**
   - **Header:** Photo (80px), Name, Tag, Species Badge.
   - **Stats Grid:** 4-column row showing **Status** (Active), **State** (Pregnant), **Lactation** (#), and **Group**.
5. **Card 1: Current Status (Default Open):**
   - **Content:** The dashboard for the animal. Shows Fertility Status, Days in Milk (DIM), and Milk Trend.
   - **Actions:** Context-aware buttons like `[Record Heat]` or `[Update Health]`.
6. **Card 2: Active Alerts (Conditional):**
   - **Trigger:** Appears *only* if alerts exist.
   - **Content:** Lists top 5 urgent alerts with priority color borders.
7. **Card 3: Basic Information:**
   - **Content:** DOB, Breed, Color, Origin.
   - **Parent Links:** **Tappable Mother/Father fields** that navigate to those specific profiles.
8. **Card 4: Breeding History:**
   - **Content:** Summary stats (Success Rate, Calving Interval). Last 5 events list. Link to "Full History".
9. **Card 5: Health History:**
   - **Content:** Health Score (Circular Progress). Summary of Vax/Deworming. Link to "Full History".
10. **Card 6: Offspring (Conditional):**
    - **Content:** List of calves with current status (Active/Sold) and gender breakdown stats.
11. **Card 7: Activities Timeline:**
    - **Content:** Chronological feed of all events (Health, Financial, etc.) filtered specifically for this animal.

### **III. AI & Quick Actions**

12. **AI Integration:** Tapping the AI Header Icon opens a chat **pre-loaded with this animal's context** (e.g., "Analyze Ganga's breeding history").
13. **Profile Menu (⋮):** accessible via header; offers 12 specific actions (Edit, Move, Sell, Death, etc.).

---

### **Would you like me to...**

Generate the **JSON Data Structure** for an "Animal Profile Object" that populates all these fields, including the nested arrays for alerts and recent activities?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, the **Animal List Card** is the fundamental unit of the Animal Management interface. It is designed as a high-density, "Field-First" component that provides a comprehensive status snapshot of an animal without requiring the user to open the full profile.

### 1. Visual Architecture & Layout

The card utilizes a fluid-width, fixed-padding layout optimized for readability in outdoor conditions.

- **Container:**
  - **Background:** White (`#FFFFFF`).
  - **Dimensions:** Fluid width (fills container), auto-height (typically \~110px).
  - **Padding:** **16px** on all sides.
  - **Border Radius:** **12px** (Standard Dashboard Card radius).
  - **Elevation:** Uses a **Subtle Shadow** (`0 2px 4px`) in Standard Mode. In **Sunlight Mode**, this is augmented by a **1px solid Gray 300** border to ensure edge visibility against glare.
  - **Spacing:** 12px vertical gap between cards in the list.

### 2. Content Structure (Three-Section Grid)

The internal layout is divided into three distinct zones: **Media (Left)**, **Content (Center)**, and **Status (Top-Right)**.

#### A. Left Section: Visual Identity

- **Photo/Avatar:** Fixed **80x80px** area.
  - **Shape:** Circular (border-radius 50%) or Rounded Square (8px radius) depending on user preference setting.
  - **Image Source:** User-uploaded photo (object-fit: cover).
  - **Fallback:** If no photo exists, a species-specific emoji/icon is displayed on a light gray background:
    - **Cow:** 🐮 or Cow Silhouette.
    - **Buffalo:** 🐃 or Buffalo Silhouette.
    - **Bull:** 🐂.
    - **Calf:** 🐄 (Small/Young).

#### B. Center Section: Data Hierarchy

This section contains four lines of text with strict typographic hierarchy to maximize scanability.

- **Line 1: Identity (Primary)**
  - **Content:** `[Animal Name]` `([Tag Number])`
  - **Typography:** Name is **18px Bold** (Primary Color/Dark Gray). Tag is **16px Regular** (Gray 500).
  - **Example:** **Ganga** (GJ-101)
- **Line 2: Classification (Static Status)**
  - **Content:** `[Type] - [Status] - [State]`
  - **Typography:** 14px Medium (Gray 600).
  - **Example:** "Cow - Active - Pregnant" or "Heifer - Active - Open".
- **Line 3: Context (Dynamic State)**
  - **Purpose:** Displays the most critical metric based on the animal's current biological state.
  - **Typography:** 14px Regular (Gray 600).
  - **Logic Matrix:**
    - **Pregnant:** "Calving in **45 days** | Lactation 3" (Days calculated dynamically).
    - **Milking:** "Days in Milk: **120** | Lactation 2".
    - **Heifer:** "Age: **18 months** | First breeding due".
    - **Calf:** "Age: **4 months** | Weaning in 2 months".
    - **Bull:** "Age: 3 years | Breeding Bull".
- **Line 4: Activity Trace**
  - **Content:** `Last: [Activity Type] [Date/Time]`
  - **Typography:** 12px (Light Gray 400).
  - **Example:** "Last: Vacc. 1/10/2025" or "Last: Insem. 2 days ago".

#### C. Top-Right Section: Alert Indicator

- **Position:** Absolute positioned in the top-right corner of the card content area.
- **Element:** A **12px diameter circular dot**.
- **Function:** Communicates the highest priority active alert for this animal.
  - 🔴 **Red:** Urgent/Overdue (e.g., Calving Overdue, Vaccine Missed).
  - 🟡 **Yellow:** Upcoming/Action Needed (e.g., Heat Expected, Due Soon).
  - 🟢 **Green:** Healthy/No Alerts (Active status).
  - ⚪ **Gray:** Archived (Sold/Deceased).

### 3. Interaction Design

The card supports multiple gestures to facilitate rapid management:

- **Single Tap:**
  - **Target:** Entire card surface.
  - **Action:** Navigates to the **Individual Animal Profile (Screen 3)**.
  - **Transition:** Smooth slide-left animation.
- **Long Press (1+ Second):**
  - **Target:** Entire card surface.
  - **Action:** Opens the **Quick Actions Context Menu** (Bottom Sheet).
  - **Menu Options:** "Record Heat," "Add Vaccination," "Change Status," "Delete," "View Profile."
  - **Feedback:** Medium haptic vibration (50ms).
- **Swipe Right:**
  - **Action:** Alternative trigger for the **Quick Actions Context Menu** (for accessibility).
- **Selection Mode (Bulk Actions):**
  - **Trigger:** Triggered via the "Select" button in the list header.
  - **Visual Change:** The **Alert Indicator** (Top-Right) is replaced by a **Checkbox**.
  - **Behavior:** Tapping the card toggles the checkbox state instead of navigating to the profile.

### 4. Data Binding Specifications

The component requires the following data props from the `animals` and `alerts` tables:

| Prop | Source Field | Logic |
| --- | --- | --- |
| `name` | `animals.name` | Display Name. |
| `tag` | `animals.tag_number` | Secondary ID. |
| `photoUrl` | `animals.photo_url` | Renders image or fallback icon. |
| `type` | `animals.age_category` | E.g., "Cow", "Heifer". |
| `status` | `animals.status` | E.g., "Active", "Sold". |
| `state` | `animals.production_stage` | E.g., "Pregnant", "Milking". |
| `meta_1` | `animals.expected_calving_date` | Used for Pregnant context line. |
| `meta_2` | `animals.last_calving_date` | Used for Milking context line (DIM calc). |
| `meta_3` | `animals.dob` | Used for Age context line. |
| `lastActivity` | `activity_log` (latest linked) | Text for Line 4. |
| `alertLevel` | `alerts` (highest priority) | Determines Dot Color (Red/Yellow/Green). |

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, here is the definitive numbered list of specifications for the **Animal List Card Component**.

### **I. Component Strategy**

1. **Core Purpose:** The fundamental unit of the Animal Management interface.
2. **Design Philosophy:** High-density, "Field-First" component designed to provide a comprehensive snapshot (Identity + Status + Biology + Alerts) without requiring the user to open the full profile.

### **II. Visual Architecture & Layout**

3. **Container Styling:**
   - **Background:** White (`#FFFFFF`).
   - **Dimensions:** Fluid width (fills container); Auto-height (approx 110px).
   - **Padding:** **16px** on all sides.
   - **Border Radius:** **12px** (Standard Dashboard Card).
   - **Spacing:** **12px vertical gap** between cards.
4. **Environmental Adaptation:**
   - **Standard Mode:** Uses **Subtle Shadow** (`0 2px 4px`).
   - **Sunlight Mode:** Augments shadow with a **1px Solid Gray 300 Border** to ensure edge visibility against outdoor glare.

### **III. Content Structure (The 3-Section Grid)**

The internal layout is strictly divided into Left (Media), Center (Data), and Top-Right (Status).

5. **Zone A: Visual Identity (Left)**
   - **Dimensions:** Fixed **80x80px** area.
   - **Shape:** Circular (Default) or Rounded Square (User setting).
   - **Fallback Logic:** If no photo exists, displays a species-specific emoji on a light gray background:
     - **Cow:** 🐮 / Silhouette
     - **Buffalo:** 🐃
     - **Bull:** 🐂
     - **Calf:** 🐄
6. **Zone B: Data Hierarchy (Center)**
   - **Line 1 (Identity):** `[Name] ([Tag])`
     - *Style:* Name is **18px Bold** (Primary Color); Tag is 16px Regular (Gray).
   - **Line 2 (Classification):** `[Type] - [Status] - [State]`
     - *Example:* "Cow - Active - Pregnant"
   - **Line 3 (Dynamic Context):** Shows the most critical biological metric.
     - *Pregnant:* "Calving in **45 days** | Lact. 3"
     - *Milking:* "Days in Milk: **120**"
     - *Heifer:* "Age: **18 months**"
   - **Line 4 (Trace):** `Last: [Activity] [Date]`
     - *Example:* "Last: Vacc. 1/10/2025"
7. **Zone C: Alert Indicator (Top-Right)**
   - **Element:** **12px Circular Dot** (Absolute positioned).
   - **Logic:**
     - 🔴 **Red:** Urgent/Overdue.
     - 🟡 **Yellow:** Upcoming/Warning.
     - 🟢 **Green:** Healthy/Active (No alerts).
     - ⚪ **Gray:** Archived.

### **IV. Interaction Design**

8. **Single Tap:**
   - **Action:** Navigates to **Individual Animal Profile (Screen 3)**.
   - **Transition:** Smooth slide-left.
9. **Long Press (1s+) / Swipe Right:**
   - **Action:** Opens **Quick Actions Context Menu** (Bottom Sheet).
   - **Options:** Record Heat, Vaccinate, Change Status, Delete.
   - **Feedback:** Medium Haptic Vibration (50ms).
10. **Selection Mode (Bulk Actions):**
    - **Trigger:** Tapping "Select" in the list header.
    - **Visual Change:** The **Alert Dot** is replaced by a **Checkbox**.
    - **Action:** Tapping the card toggles selection (instead of navigation).

### **V. Data Binding Specifications**

11. **Required Props Matrix:**

| Prop | Source | Logic |
| --- | --- | --- |
| `name` | `animals.name` | Primary Display |
| `tag` | `animals.tag_number` | Secondary ID |
| `photo` | `animals.photo_url` | Renders image or Fallback Icon |
| `type` | `animals.age_category` | e.g., "Cow" |
| `state` | `animals.production_stage` | e.g., "Pregnant" |
| `meta` | Mixed | Context line logic (e.g., if Pregnant -> use `expected_calving_date`) |
| `alert` | `alerts.priority` | Determines Dot Color |

---

### **Would you like me to...**

Generate the **Vue.js or React Native component code** for this card, including the computed property logic that determines which "Context Line" string to display based on the animal's state?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.5, V9.0, V8.0)**, the **Profile Header (Compact with Stats)** is the specialized top navigation element designed specifically for the **Individual Animal Profile (Screen 3)**. It balances global navigation needs with specific animal context, utilizing a dense layout to maximize screen space for data cards below.

### 1. Visual Architecture

- **Type:** Fixed Top App Bar (Sticky).
- **Dimensions:** Standard **60px** height, expanding visually with the identification rows below it.
- **Background:** White (`#FFFFFF`) or Primary Brand Color depending on theme settings.
- **Scroll Behavior:** Fixed at the top; contents may have a minor parallax effect or shadow reveal upon scrolling content underneath.

### 2. Layout Structure (Left-to-Right)

The header is strictly divided into three sections to maintain consistency with the global navigation pattern while injecting specific animal data.

#### A. Left Section (Navigation & Context)

- **Back Arrow Button:** Navigates back to the **Animal List** or the previous screen in the history stack.
- **Breadcrumb Trail:** Displays the navigational path, e.g., "Animals > Ganga", helping the user understand their location within the hierarchy,.

#### B. Center Section (Visual Identity)

This section replaces the standard App Title ("Dairy Sathi") with the specific animal's identity.

- **Animal Photo:**
  - **Size:** **80x80px** circular avatar.
  - **Placeholder:** If no photo exists, displays a species-specific emoji/icon (Cow 🐮, Buffalo 🐃, Bull 🐂, Heifer 🐄).
- **Text Identity:** Displays the Animal Name and Tag Number (e.g., "**Ganga** (GJ-101)").
- **Species Badge:** A small pill-shaped badge indicating "Cow" or "Buffalo" for quick classification,.

#### C. Right Section (Actions)

Standard utility icons found in the global header, plus context-specific tools.

1. **Search (🔍):** Allows searching within the specific animal's records (e.g., finding a specific vaccination date).
2. **AI Assistant (✨):** Context-aware button. Tapping it opens the AI chat pre-loaded with the animal's context (e.g., "Why is Ganga's milk production dropping?"),.
3. **Notifications (🔔):** Shows animal-specific alerts if applicable.
4. **More Options (⋮):** Opens the **Quick Actions Menu** specific to this animal (e.g., Edit Details, Delete, Export),.

### 3. Alert Status Indicator

A critical component integrated directly into the header photo to show health/status at a glance.

- **Position:** Top-right corner overlay on the animal photo.
- **Size:** **12px** diameter circular dot.
- **Color Logic:**
  - 🔴 **Red:** Urgent/Overdue Alert (e.g., "Vaccination Overdue").
  - 🟡 **Yellow:** Upcoming Alert (e.g., "Heat Expected soon").
  - 🟢 **Green:** Healthy/No Alerts (Active status).
  - ⚪ **Gray:** Archived (Sold/Deceased),.

### 4. Sub-Header Information (Identification Rows)

While technically below the 60px fixed bar, these rows are visually grouped with the header to form the complete "Profile Header" unit.

- **Primary Row:** Large, bold **Animal Name** (24px) and **Tag Number** (18px, Gray).
- **Secondary Row:** Formatted string: `Breed • Gender • Age`.
  - *Example:* "Gir • Female • 3y 2m".
  - **Age Calculation:** Auto-calculated daily based on Date of Birth.
- **Key Stats Grid:** A 4-column grid (or 2x2 on mobile) immediately following the text rows:
  1. **Status:** Active (Green) / Archived (Gray).
  2. **State:** Production Stage (e.g., Pregnant 🤰, Milking 🥛).
  3. **Lactation:** Current count (e.g., "3").
  4. **Group:** Assigned farm group (e.g., "Milking Group"),.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.5, V9.0, V8.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Profile Header (Compact with Stats)** component.

### **I. Component Architecture**

1. **Composite Structure:** The "Profile Header" is a composite unit consisting of two distinct parts:
   - **The Fixed Top Bar (60px):** A sticky navigation anchor.
   - **The Identity "Hero" Section:** A scrollable area immediately below the bar containing the photo, detailed identity, and stats grid.
2. **Visual Integration:** Although technically separate, they utilize a unified background (White or Brand Color) to appear as a single cohesive header block.

### **II. Part A: The Fixed Top Bar (Sticky)**

3. **Dimensions:** Fixed **60px** height; Z-Index 100.
4. **Left Section (Navigation):**
   - **Back Arrow:** Navigates to the previous screen (History Stack).
   - **Breadcrumb:** Text displaying `Animals > [Name]` (e.g., "Animals > Ganga").
5. **Center Section (Title):**
   - **Content:** Displays **Animal Name** (Truncated) and **Tag Number**.
   - **Behavior:** In the expanded state, this might be hidden or subtle. On scroll (when the large photo disappears), this title fades in to provide persistent context.
6. **Right Section (Actions):**
   - **Search (🔍):** scoped search within this animal's records.
   - **AI Assistant (✨):** **Context-Aware Trigger.** Opens the AI Chat pre-loaded with this specific animal's data (e.g., "Analyze Ganga's health").
   - **Notifications (🔔):** Animal-specific alerts.
   - **More Options (⋮):** Kebab menu for Profile Actions (Edit, Move, Sell, Decease, Export).

### **III. Part B: The Identity "Hero" Section (Scrollable)**

This section sits immediately below the 60px bar.

7. **Visual Identity (The Photo):**
   - **Dimensions:** **80x80px** Circular Avatar.
   - **Placeholder Logic:** If no image, displays Species Emoji on Gray Background:
     - **Cow:** 🐮
     - **Buffalo:** 🐃
     - **Bull:** 🐂
     - **Heifer:** 🐄
   - **Status Indicator:** A **12px Dot** overlaid on the top-right of the photo.
     - 🔴 **Red:** Urgent Alert.
     - 🟡 **Yellow:** Warning/Upcoming.
     - 🟢 **Green:** Healthy/Active.
     - ⚪ **Gray:** Archived.
8. **Primary Identification Rows:**
   - **Row 1:** **Name** (24px Bold) + **Tag** (18px Gray).
   - **Row 2:** `[Breed] • [Gender] • [Age]`
     - *Age Calculation:* Auto-calculated daily from DOB (e.g., "3y 2m").
9. **The Key Stats Grid:**
   - **Layout:** 4-Column Grid (Desktop/Tablet) or 2x2 Grid (Mobile).
   - **Metric 1: Status:** Active (Green) / Archived (Gray).
   - **Metric 2: State:** Production Stage (e.g., Pregnant 🤰, Milking 🥛, Open 🔍).
   - **Metric 3: Lactation:** Current Lactation Number (e.g., "3").
   - **Metric 4: Group:** Assigned Farm Group (e.g., "Milking Group A").

### **IV. Interaction Design**

10. **Photo Tap:** Tapping the 80px photo opens a full-screen image viewer (Lightbox).
11. **Edit Action:** Tapping the text rows or using the "Edit" option in the menu opens the **Edit Animal Details** form.
12. **AI Context:** Tapping the ✨ icon sends a hidden system prompt to the LLM: `context: { animal_id: "GJ-101", species: "Cow", state: "Pregnant" }`, allowing the user to immediately ask "When is she due?" without typing the name.

---

### **Would you like me to...**

Generate the **HTML/Tailwind CSS code** for this composite header, including the "Sticky" positioning logic and the 4-column Stats Grid layout?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, the **Individual Animal Profile (Screen 3)** utilizes a **Progressive Disclosure** design pattern consisting of seven specific expandable cards. This architecture manages high data density by prioritizing essential information while keeping historical depth accessible.

### 1. Component Architecture & Behavior

- **Visual Design:**
  - **Container:** White (`#FFFFFF`) background with **12px rounded corners** and subtle shadow elevation.
  - **Margins:** 12px horizontal margin, 8px vertical spacing between cards.
- **Header Structure (Collapsed State):**
  - **Left:** Context-specific Icon (24px).
  - **Center:** Section Title (16px, Bold) and Summary Text (14px, Gray) showing key metrics without expansion.
  - **Right:** Chevron icon (`›` when collapsed, `∨` when expanded).
  - **Interaction:** Tapping the header toggles the expanded state.
- **State Persistence:** The system remembers the expand/collapse state of each card per user session.

---

### 2. Detailed Card Specifications

#### Card 1: Current Status (Dashboard)

- **State:** **Always Expanded** (Cannot be collapsed).
- **Purpose:** Real-time snapshot of the animal's biological and production state.
- **Dynamic Content Logic:**
  - **Milking:** Displays "Days in Milk" (color-coded: Green 0-100, Blue 101-200, Yellow 201+), last calving date, and current production trend,.
  - **Pregnant:** Displays "Expected Calving Date" (Large/Bold) with a countdown (e.g., "in 45 days"). Includes "Drying Date" countdown if within the relevant window,,.
  - **Open:** Displays "Days Open" (color-coded: Green 60-90, Yellow 91-120, Red 121+) and "Next Expected Heat" predictions based on cycle analysis,.
- **Action Buttons:** Context-aware primary actions located at the bottom (e.g., `[Record Heat]`, `[Add Insemination]`).

#### Card 2: Active Alerts (Conditional)

- **Visibility:** **Hidden** if no alerts exist. **Auto-Expanded** if active alerts are present.
- **Header:** Bell icon with badge count (e.g., "Active Alerts (3)").
- **Content:** A list of up to 5 active alerts.
  - **Visuals:** Priority bar on the left (Red/Orange/Yellow).
  - **Data:** Alert Type (e.g., "Vaccination Due"), Status Detail (e.g., "5 days overdue").
  - **Actions:** Quick action button (Lightning icon) to resolve the alert immediately,.

#### Card 3: Basic Information

- **State:** **Default Expanded**.
- **Content:** Master data fields in label-value pairs.
  - **Identity:** Name, Tag Number (with copy icon), Species, Breed, Gender.
  - **Age/Origin:** Date of Birth (auto-calculated age), Joined Date, Acquisition Method.
  - **Relationships:** **Mother** and **Father** fields are **tappable links**. Tapping them navigates directly to the parent's profile,.
  - **Group:** Current group assignment (e.g., "Milking Group") with an edit link.

#### Card 4: Breeding History

- **State:** **Default Collapsed**.
- **Header Summary:** Displays "X calvings • Y% success rate • Last calved \[Date\]".
- **Expanded Content:**
  - **Summary Stats:** 4-column grid showing Total AI Attempts, Successful Pregnancies, Success Rate, and Calves Born.
  - **Recent Records:** Vertical timeline of the last 5 events (Heat, AI, PD Test, Calving).
  - **Footer:** Button to `[View Complete Breeding History]`, which opens a dedicated page grouped by lactation cycle,.

#### Card 5: Health History

- **State:** **Default Collapsed**.
- **Header Summary:** "\[X\] vaccinations • \[Y\] health issues • Total cost: ₹\[Z\]".
- **Expanded Content:**
  - **Summary Stats:** Grid showing counts for Vaccinations, Dewormings, Health Issues, and Total Costs.
  - **Health Score (V9.0):** A prominent circular progress indicator (0-100) color-coded (Green/Yellow/Red). Includes an expandable breakdown of factors (Compliance, Disease Frequency, Recovery Time),.
  - **AI Insights:** A collapsible section providing health trend analysis (e.g., "Recovery time increasing slightly").
  - **Recent Records:** Timeline of the last 5 health events.
  - **Footer:** Button to `[View Complete Health History]`.

#### Card 6: Offspring (Conditional)

- **Visibility:** **Hidden** if the animal has no offspring.
- **State:** **Default Collapsed**.
- **Header Summary:** "\[X\] calves (\[Y\] female, \[Z\] male) • Last born: \[Date\]".
- **Expanded Content:**
  - **Stats:** Gender breakdown and performance notes.
  - **Offspring List:** Cards for each calf showing Photo, Name, Tag, Age, and Status (Active/Sold). Entire card is a **tappable link** to the offspring's profile.
  - **Genetic Analysis (V9.0):** An "Analyze Genetic Performance" button triggers AI comparison of offspring production vs. the mother,.

#### Card 7: Activities Timeline

- **State:** **Default Collapsed**.
- **Header Summary:** Total activities count and last activity date.
- **Expanded Content:**
  - **Filter Tabs:** \[All\], \[Health\], \[Breeding\], \[Financial\], \[Status\].
  - **Timeline:** Chronological feed grouped by date ("Today", "Yesterday", "This Week").
  - **Entries:** Each row shows an icon, activity type, key details, and timestamp.
  - **Load More:** Button or infinite scroll to access history beyond the most recent 6-10 items,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, here is the definitive numbered list of specifications for the **7 Expandable Cards (Profile Progressive Disclosure)**.

### **I. Component Architecture**

1. **Visual Design:**
   - **Container:** White (`#FFFFFF`) with **12px rounded corners** and subtle elevation.
   - **Spacing:** 12px horizontal margin; 8px vertical gap between cards.
2. **Header Interaction (Collapsed State):**
   - **Layout:** \[Icon\] + \[Bold Title\] + \[Gray Summary Text\] + \[Chevron\].
   - **Behavior:** Tapping the header toggles expansion.
   - **Persistence:** The system remembers the open/close state of each card per session.

### **II. Detailed Card Specifications**

**Card 1: Current Status (The Dashboard)**

- **State:** **Always Expanded** (Locked).
- **Purpose:** Real-time biological snapshot.
- **Dynamic Logic:**
  - **Milking:** Shows "Days in Milk" (Green 0-100, Blue 101-200, Yellow 201+), Last Calving Date, Production Trend.
  - **Pregnant:** Shows "Expected Calving Date" (Countdown: "in 45 days") and "Drying Date" (if applicable).
  - **Open:** Shows "Days Open" (Red if >120 days) and "Next Expected Heat" prediction.
- **Actions:** Context-aware buttons at the bottom (e.g., `[Record Heat]` or `[Dry Off]`).

**Card 2: Active Alerts (Conditional)**

- **Visibility:** **Hidden** if no alerts exist. **Auto-Expanded** if alerts are present.
- **Header:** Bell Icon + Badge Count.
- **Content:** Top 5 urgent alerts with **Priority Color Bars** (Red/Orange).
- **Action:** Quick "Resolve" button (Lightning Icon) on each row.

**Card 3: Basic Information**

- **State:** **Default Expanded**.
- **Content:** Master data pairs (Name, Tag, Species, Breed, Gender).
- **Smart Links:**
  - **Mother/Father Fields:** displayed as **Blue Tappable Links** that navigate directly to those parents' profiles.
  - **Group:** Displays current group with an inline \[Edit\] link.

**Card 4: Breeding History**

- **State:** Default Collapsed.
- **Header Summary:** `X calvings • Y% success rate • Last: [Date]`
- **Expanded Content:**
  - **Stats Grid:** AI Attempts, Pregnancies, Success Rate (%), Calves Born.
  - **Timeline:** Vertical list of last 5 events (Heat, AI, PD, Calving).
  - **Footer:** Button to `[View Complete Breeding History]` (Grouped by Lactation).

**Card 5: Health History**

- **State:** Default Collapsed.
- **Header Summary:** `X Vax • Y Issues • Cost: ₹[Z]`
- **Expanded Content:**
  - **Health Score (V9.0):** Circular Progress Indicator (0-100) color-coded (Green/Yellow/Red).
  - **Breakdown:** Expandable factors (Compliance, Disease Frequency).
  - **Timeline:** Last 5 health events.
  - **Footer:** Button to `[View Complete Health History]`.

**Card 6: Offspring (Conditional)**

- **Visibility:** **Hidden** if animal has 0 offspring.
- **State:** Default Collapsed.
- **Header Summary:** `X Calves (Y Female, Z Male)`
- **Expanded Content:**
  - **List:** Individual cards for each calf showing Photo, Age, and Status.
  - **Interaction:** Each calf card is a **Deep Link** to that animal's profile.
  - **Analysis:** "Genetic Performance" button triggers AI comparison of daughter vs. mother.

**Card 7: Activities Timeline**

- **State:** Default Collapsed.
- **Header Summary:** Total Count + Last Activity Date.
- **Expanded Content:**
  - **Filters:** In-card tabs: `[All]`, `[Health]`, `[Breeding]`, `[Financial]`.
  - **Feed:** Chronological list grouped by "Today", "Yesterday", etc.
  - **Behavior:** Shows last 5-10 items with a "Load More" trigger.

---

### **Would you like me to...**

Generate the **Vue.js/React Component structure** for this "Accordion List" pattern, including the `v-show` logic for the conditional cards (Alerts/Offspring)?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V6.1)** and the **Design System**, the **Health Score Display** is a sophisticated analytics component located within the **Health History Card** on the **Individual Animal Profile (Screen 3)**. It provides a real-time, objective metric (0–100) of an animal's health status to aid in breeding and culling decisions.

### 1. Component Overview & Location

- **Location:** Prominently displayed within the expanded **Health History (Card 5)** on the Individual Animal Profile,.
- **Purpose:** To aggregate complex health data (compliance, disease history, recovery) into a single, actionable metric that allows farmers to identify high-risk or high-performing animals at a glance.
- **Update Frequency:** Recalculated immediately whenever a new health record, vaccination, or deworming is added or edited,.

### 2. Visual Specifications

The display utilizes a high-visibility dashboard widget design.

- **Primary Element:** Large **Circular Progress Indicator** showing the score (0–100).
- **Color Coding Logic:** The visual theme dynamically changes based on the score range,:
  - **90–100 (Green Gradient):** "Excellent Health" – No issues, full compliance.
  - **80–89 (Light Green):** "Very Good Health" – Minor historical issues, good compliance.
  - **70–79 (Yellow):** "Good Health" – Average, some delayed preventatives.
  - **60–69 (Orange):** "Fair Health - Monitor Closely" – Recurring issues or poor compliance.
  - **0–59 (Red):** "Poor Health - Attention Needed" – Chronic issues, active severe illness.
- **Timestamp:** Displays "As of \[Date\]" to ensure data freshness context.

### 3. Calculation Logic (Weighted Factors)

The score is a composite metric derived from five specific weighted factors. The algorithm penalizes for negligence and disease frequency while rewarding compliance and quick recovery,.

| Factor | Weight | Calculation Logic |
| --- | --- | --- |
| **1. Vaccination Compliance** | **30%** | `(On-time vaccinations / Total vaccinations) * 100`. "On-time" is defined as administered within ±7 days of the due date,. |
| **2. Disease Frequency** | **25%** | Inverse scoring based on incidence rate. Maximum score if 0–3 issues in 24 months. Proportional reduction for frequent illness,. |
| **3. Treatment Effectiveness** | **20%** | `(Recovered cases / Total completed cases) * 100`. Excludes ongoing treatments. Penalizes for "Chronic" or "Died" outcomes,. |
| **4. Recovery Time** | **15%** | Compares animal's average recovery time against the herd average. Faster recovery yields higher scores,. |
| **5. Current Active Issues** | **10%** | Binary check. **100/100** if no active issues; **0/100** if currently "Under Treatment" or "Severe",. |

### 4. Detailed Breakdown & Analytics

The component includes interactive elements to explain the score to the user.

#### A. Expandable Breakdown

Tapping **"See Breakdown"** reveals the specific contribution of each factor:

- **Format:** List view with individual progress bars for the 5 factors.
- **Context:** Text explanation accompanying the sub-score (e.g., "Vaccination: 95/100 - 18 of 19 on-time").

#### B. Historical Trend Graph

Located below the breakdown, this line chart visualizes health stability over time,:

- **X-Axis:** Last 12 months.
- **Y-Axis:** Score (0-100).
- **Annotations:** Major events (e.g., "Calving", "Mastitis Episode") are marked on the timeline to correlate stress events with health drops.

#### C. AI Health Insights (V9.0+)

A dynamic text section generated by the AI engine based on the score components,:

- **Strengths:** e.g., "Excellent immune response; all infections resolved without complications."
- **Weaknesses:** e.g., "Recovery time increasing slightly (was 3 days, now 5 days)."
- **Prediction:** e.g., "Predicted Health Risk: Low (15% probability of issue in next 3 months)."

### 5. Interaction & Navigation

- **Tap Behavior:** Tapping the main score circle expands/collapses the detailed breakdown.
- **Link to History:** A prominent footer button **\[View Complete Health History\]** navigates to the detailed list view containing all logs (Vaccinations, Dewormings, Treatments) filtered for this animal,.
- **Manual Refresh:** While auto-calculated, a "Refresh" icon is available to force a recalculation if the user suspects sync delays.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V6.1)** and the **Design System**, here is the definitive numbered list of specifications for the **Health Score Display** component.

### **I. Component Architecture**

1. **Location:** Prominently embedded within the expanded **Health History (Card 5)** on the Individual Animal Profile.
2. **Core Purpose:** Aggregates complex medical history into a single, objective metric (0–100) to assist in breeding, culling, and insurance decisions.
3. **Update Logic:** Recalculates **immediately** (Real-time) whenever a health record, vaccination, or deworming event is created or updated.

### **II. Visual Specifications**

4. **Primary Widget:** Large **Circular Progress Indicator** displaying the score (0–100).
5. **Color Coding Logic (Traffic Light System):**
   - **90–100 (Green Gradient):** Excellent (No issues, full compliance).
   - **80–89 (Light Green):** Very Good (Minor historical issues).
   - **70–79 (Yellow):** Good (Average, some delays).
   - **60–69 (Orange):** Fair (Monitor Closely - Recurring issues).
   - **0–59 (Red):** Poor (Attention Needed - Chronic/Severe).
6. **Freshness Context:** Displays "As of \[Date\]" below the score to validate data currency.

### **III. Calculation Algorithm (Weighted Factors)**

The score is a composite of 5 specific weighted vectors.

7. **Factor 1: Vaccination Compliance (30%)**
   - *Logic:* `(On-time / Total) * 100`.
   - *Constraint:* "On-time" defined as administered within **±7 days** of the due date.
8. **Factor 2: Disease Frequency (25%)**
   - *Logic:* Inverse scoring based on incidence rate over the **last 24 months**.
   - *Benchmark:* Maximum score for 0–3 issues; proportional reduction for >3.
9. **Factor 3: Treatment Effectiveness (20%)**
   - *Logic:* `(Recovered / Total Completed) * 100`.
   - *Penalty:* Heavy penalty for "Chronic" or "Died" outcomes. Excludes ongoing cases.
10. **Factor 4: Recovery Time (15%)**
    - *Logic:* Comparison of this animal's average recovery days vs. the **Herd Average**.
11. **Factor 5: Active Issues (10%)**
    - *Logic:* **Binary Check.**
    - *Score:* **100** if 0 active issues; **0** if currently "Under Treatment".

### **IV. Analytics & Progressive Disclosure**

12. **Expandable Breakdown:**
    - *Action:* Tapping the score circle reveals a list view.
    - *Content:* Individual progress bars for all 5 factors with context text (e.g., "Vaccination: 18 of 19 on-time").
13. **Historical Trend Graph:**
    - *X-Axis:* Last 12 Months.
    - *Y-Axis:* Health Score (0-100).
    - *Annotations:* Markers for major stress events (e.g., "Calving", "Mastitis") to correlate health drops.
14. **AI Health Insights (V9.0+):**
    - *Content:* Natural language summary generated by Gemini.
    - *Output:* Strengths, Weaknesses, and **Risk Prediction** (e.g., "15% probability of issue in next 3 months").

### **V. Interaction Design**

15. **Tap Behavior:** Tapping the Score Circle toggles the **Breakdown View**.
16. **Navigation:** A primary footer button **\[View Complete Health History\]** links to the full chronological log (Treatments, Deworming, etc.).
17. **Manual Override:** A "Refresh" icon allows the user to force a recalculation (useful after offline sync).

---

### **Would you like me to...**

Generate the **JavaScript/TypeScript function** that implements this specific weighted algorithm, taking an `animalObject` with nested health records as input?

**User**: Based on the **Comprehensive Handoff Documents (V9.0, V11.4.6)**, the **Quick Actions Context Menu** is a high-efficiency interface element designed to provide immediate access to specific operations for a selected animal without requiring navigation to the full profile.

### 1. Component Overview & Triggers

This menu appears as a **Bottom Sheet** on mobile devices or a **Popup Menu** on tablets. It is context-sensitive, adapting its options based on the animal's gender, age, and status.

- **Primary Trigger:** **Long Press (1+ second)** on an Animal Card within the Animal List.
  - *Feedback:* Medium haptic vibration (50ms) confirms activation.
- **Secondary Trigger:** **Swipe Right** gesture on an Animal Card.
- **Profile Access:** Also accessible via the **More Options (⋮)** icon in the Individual Animal Profile header.

### 2. UI Layout & Design

#### A. Header

- **Content:**
  - **Thumbnail:** 40x40px circular photo of the animal.
  - **Identity:** Animal Name and Tag Number (e.g., "Ganga (GJ-101)") displayed prominently.
- **Controls:** Close button (**X** icon) located at the top-right.
- **Divider:** A horizontal line separates the header from the action list.

#### B. Action List Configuration

The menu consists of a vertical list of action buttons.

- **Button Height:** Minimum **48px** to ensure touch accessibility.
- **Layout:**
  - **Left:** 24px Icon representing the action.
  - **Center:** Action Label (Medium weight, 16px font).
  - **Right:** Chevron (**›**) indicating navigation.
- **State:** Hover/press state triggers a light gray background highlight.

### 3. Action Inventory & Context Logic

The menu dynamically filters options based on the animal's data. The standard inventory includes 10 primary actions:

| Action Label | Icon | Logic / Condition | Target Screen |
| --- | --- | --- | --- |
| **View Profile** | 👁️ Eye | Always shown (Primary Action) | Individual Animal Profile |
| **Record Heat** | 🔥 Flame | Female, Age ≥ 13 months, Status = Active | Heat Register Form |
| **Add Insemination** | 💉 Syringe | Female, Breeding Age, Open or Recent Heat | AI Form |
| **Record Calving** | 🐄 Calf | Female, Status includes "Pregnant" | Calving Form |
| **Add Vaccination** | 💉 Syringe/Drop | Always shown for Active animals | Vaccination Form |
| **Add Deworming** | 💊 Pill | Always shown for Active animals | Deworming Form |
| **Add Health Record** | 🏥 Cross | Always shown for Active animals | Health/Treatment Form |
| **Change Status** | 🔄 Status Icon | Active animals only | Status Change Dialog (Sold/Deceased) |
| **Edit Details** | ✏️ Pencil | Always shown | Animal Master Form (Edit Mode) |
| **Delete Animal** | 🗑️ Trash | Always shown (Bottom position, Red color) | Delete Confirmation Dialog |

### 4. Conditional Display Logic

The system applies strict rules to ensure only relevant actions are presented:

- **Male Animals:** Do not show breeding options (Heat, AI, Calving).
- **Pregnant Animals:** The **Record Calving** option is prioritized; Heat/AI options may be hidden or deemphasized.
- **Archived Animals:** Menu is restricted to **View Profile**, **Edit Details** (limited fields), and **Delete Animal**.
- **Calves:** Show **Record Dehorning** if within age limits (0-16 weeks).

### 5. Dismissal Mechanisms

The menu can be closed via the following interactions:

- Tapping the **Close (X)** button in the header.
- Tapping the **Backdrop** (dimmed area outside the sheet).
- Executing a **Swipe Down** gesture on the menu container.
- Selecting an action (menu closes automatically as navigation occurs).

**Gemini**: Based on the **Comprehensive Handoff Documents (V9.0, V11.4.6)**, here is the definitive numbered list of specifications for the **Quick Actions Context Menu** (Animal-Specific).

### **I. Component Strategy & Triggers**

1. **Component Type:**
   - **Mobile:** Modal Bottom Sheet.
   - **Tablet:** Pop-up Menu anchored to the trigger point.
2. **Primary Trigger:** **Long Press (1s+)** on any Animal Card within the list.
   - *Feedback:* Triggers a **Medium Haptic Vibration (50ms)**.
3. **Secondary Triggers:**
   - **Swipe Right** gesture on an Animal Card.
   - **"More Options" (⋮)** icon in the Animal Profile Header.

### **II. UI Layout & Design**

4. **Header Section:**
   - **Content:**
     - **Thumbnail:** **40x40px** circular photo of the specific animal.
     - **Identity:** Name and Tag Number (e.g., "Ganga (GJ-101)") for context confirmation.
   - **Controls:** **Close (X)** button (Top-Right).
   - **Divider:** Horizontal line separating header from actions.
5. **Action List Structure:**
   - **Item Height:** Minimum **48px** (Touch Accessible).
   - **Composition:**
     - **Left:** 24px Icon (Primary Color).
     - **Center:** Action Label (16px Medium).
     - **Right:** Chevron (`›`) or nothing.
   - **State:** Pressing triggers a Light Gray background highlight.

### **III. Action Inventory & Context Logic**

The menu content is **dynamic**, filtering options based on the animal's gender, age, and biological status.

| Action Label | Icon | Logic / Condition | Target Screen |
| --- | --- | --- | --- |
| **View Profile** | 👁️ Eye | Always Visible (Position 1). | Profile Screen. |
| **Record Heat** | 🔥 Flame | Female, Age ≥ 13m, Active. | Heat Form. |
| **Add Insemination** | 💉 Syringe | Female, Breeding Age, Not Pregnant. | AI Form. |
| **Record Calving** | 🐄 Calf | Female, Status = 'Pregnant'. | Calving Form. |
| **Add Vaccination** | 💉 Drop | Always Visible for Active. | Vaccination Form. |
| **Add Deworming** | 💊 Pill | Always Visible for Active. | Deworming Form. |
| **Add Health Record** | 🏥 Cross | Always Visible for Active. | Treatment Form. |
| **Change Status** | 🔄 Cycle | Active only. | Status Dialog (Sold/Died). |
| **Edit Details** | ✏️ Pencil | Always Visible. | Edit Master Form. |
| **Delete Animal** | 🗑️ Trash | Always Visible (Red Color). | Delete Confirmation. |

### **IV. Conditional Display Rules (The "Smart Filter")**

6. **Male Animals:** Strictly Hides all breeding options (Heat, AI, Calving).
7. **Pregnant Animals:**
   - **Priority:** Shows **"Record Calving"** near the top.
   - **Hidden:** Hides "Record Heat" and "Add Insemination" to prevent data errors.
8. **Calves (0-4m):**
   - **Addition:** Shows **"Record Dehorning"** if age is < 16 weeks.
9. **Archived Animals:**
   - **Restricted:** Menu shows *only* **View Profile**, **Edit Details**, and **Delete**.

### **V. Dismissal Mechanisms**

10. **Closing Actions:**
    - Tap **Close (X)**.
    - Tap **Backdrop** (Dimmed area).
    - **Swipe Down** on the sheet.
    - Select an action (Auto-close).

---

### **Would you like me to...**

Generate the **React/Vue code** for this **Dynamic Menu Component**, including the `v-if` or conditional rendering logic that checks the `animal` object properties to hide/show specific list items?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, **Filter Chips** are dynamic UI elements used to represent active filtering criteria or to facilitate multi-selection inputs within forms. They provide immediate visual confirmation of applied constraints and allow for rapid modification.

### 1. Visual Specifications & Design

- **Container Layout:**
  - **Position:** Located directly below Filter & Sort controls or Header sections.
  - **Arrangement:** Horizontal scrollable row.
  - **Background:** Transparent.
  - **Padding:** **12px** horizontal, **8px** vertical,.
- **Chip Styling (Active Filter State):**
  - **Background:** Light Blue (`#DBEAFE`).
  - **Text Color:** Primary Blue (`#3B82F6`).
  - **Border Radius:** **16px** (Fully rounded/pill shape).
  - **Padding:** **6px** vertical, **12px** horizontal.
  - **Height:** Minimum **32px**.
  - **Control:** Includes a Close button (**X** icon) on the right side of the chip,.
- **Typography:**
  - **Format:** `[Category]: [Value]`.
  - **Example:** "Species: Cow", "Status: Pregnant", "Date: Last 7 Days",.

### 2. Functional Behavior

- **Removal Logic:** Tapping the **X** icon on a specific chip instantly removes that individual filter and triggers a refresh of the list content.
- **Batch Clearance:** A **"Clear All"** button (Outline style, Red/Danger color) is positioned at the end of the chip row to remove all active filters simultaneously without requiring confirmation,.
- **Real-Time Feedback:** As chips are added or removed, the results count display (e.g., "Showing 24 of 125 animals") updates immediately to reflect the new dataset.
- **State Persistence:** Active filter chips persist during the user session if the user navigates away and returns to the screen (via Session Storage).

### 3. Usage Contexts

#### A. Animal List Screen

Used to display criteria applied via the Filter Panel or Quick Access Tabs.

- **Common Chips:** "Species: Cow", "Status: Pregnant", "Age: 1-3 years", "Alerts: Yes".
- **Interaction:** Clicking a Quick Filter Tab (e.g., "Pregnant") automatically generates the corresponding Filter Chip.

#### B. Activity Log & Search Results

Used to refine the chronological timeline or search query results.

- **Common Chips:** "Type: Vaccination", "Animal: Ganga", "Source: Manual Entry Only", "Cost: ₹500-₹2,000".
- **Search Integration:** When using the Search Overlay, active filters are displayed as chips below the search bar to show the scope of the query (e.g., "Searching within 47 filtered activities").

#### C. Data Entry Forms (Selection Chips)

In the **Add New Animal Form** and similar input screens, chips are used for multi-selection inputs rather than filtering.

- **Context:** Used for the **Production Stage** field (Adult Females).
- **Visual State:**
  - **Selected:** Primary Color background, White text.
  - **Unselected:** White background, Gray border, Dark text.
- **Logic:** Tapping toggles the selection on/off. Validation rules prevent invalid combinations (e.g., selecting both "Milking" and "Dry"),,.

### 4. Accessibility

- **Touch Targets:** Minimum 44px height for touch interactions to accommodate gloved hands in field conditions.
- **Focus Indicators:** Visible focus outline for keyboard navigation.
- **Screen Readers:** Each chip announces its content and the ability to remove it (e.g., "Remove filter Species Cow").

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for **Filter Chips**.

### **I. Component Strategy**

1. **Core Purpose:** Dynamic UI elements that provide immediate visual confirmation of applied constraints (Filtering) or facilitate multi-selection inputs (Forms).
2. **Placement:** Located directly below Filter/Sort controls or Header sections.

### **II. Visual Specifications & Design**

3. **Container Layout:**
   - **Arrangement:** Horizontal scrollable row.
   - **Padding:** **12px** horizontal, **8px** vertical.
   - **Background:** Transparent.
4. **Chip Styling (Active Filter State):**
   - **Shape:** **16px Border Radius** (Fully rounded/Pill shape).
   - **Height:** Minimum **32px**.
   - **Colors:** Light Blue Background (`#DBEAFE`) with Primary Blue Text (`#3B82F6`).
   - **Padding:** **6px** vertical, **12px** horizontal.
   - **Controls:** Includes a **Close (X) Icon** on the right side.
5. **Typography Format:**
   - **Syntax:** `[Category]: [Value]`
   - **Example:** "Status: Pregnant", "Age: 1-3 years".

### **III. Functional Behavior**

6. **Removal Logic:** Tapping the **X** icon instantly removes that single filter and triggers a list refresh.
7. **Batch Clearance:**
   - **Control:** A **"Clear All"** button (Red Text/Outline) appears at the end of the row.
   - **Action:** Removes all active filters simultaneously without confirmation.
8. **State Persistence:** Active chips are saved in **Session Storage**, persisting if the user navigates away and returns.
9. **Real-Time Feedback:** The results counter (e.g., "Showing 24 animals") updates immediately as chips are added/removed.

### **IV. Usage Contexts**

10. **Context A: List Filtering (Removable)**
    - **Usage:** Animal List, Activity Log, Search Results.
    - **Behavior:** Shows scope of the current view (e.g., "Searching within 47 filtered activities").
11. **Context B: Data Entry Forms (Selection Toggle)**
    - **Usage:** Add Animal Form (e.g., Production Stage selection).
    - **Visual State:**
      - **Selected:** Primary Background / White Text.
      - **Unselected:** White Background / Gray Border.
    - **Logic:** Tapping toggles selection on/off; supports validation rules (e.g., preventing "Milking" + "Dry").

### **V. Accessibility Standards**

12. **Touch Targets:** Minimum **44px height** for interaction areas to accommodate gloved hands.
13. **Screen Readers:** Chips announce content and action (e.g., "Remove filter Species Cow").
14. **Focus Indicators:** Visible outline for keyboard navigation.

---

### **Would you like me to...**

Generate the **Vue.js or React component** for a `FilterChipRow` that accepts an array of active filters and automatically handles the "Remove" and "Clear All" events?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, the **Timeline Entry** (also referred to as the **Activity Card**) is the fundamental UI component used to represent chronological farm operations. It is used within the Dashboard (Recent Activities section), the "Show All Activities" screen, and the Individual Animal Profile timeline.

### 1. Visual Architecture

The component is designed as a high-density card optimized for readability and quick scanning of historical data.

- **Container:**
  - **Background:** White (`#FFFFFF`).
  - **Border Radius:** **12px**.
  - **Elevation:** Subtle shadow (`0 2px 4px rgba(0,0,0,0.1)`) to separate it from the background list.
  - **Border:** None or 1px light gray (`#E5E7EB`) depending on the specific list view context.
  - **Padding:** **16px** internal padding.
  - **Margins:** **8px** horizontal margin and **4px** vertical spacing between cards.

### 2. Internal Layout (Three-Section Grid)

The card content is strictly divided into three horizontal sections: **Icon (Left)**, **Content (Center)**, and **Metadata (Right/Bottom)**.

#### A. Left Section: Activity Icon

- **Dimensions:** Fixed **40x40px** circular area.
- **Visuals:** A colored circular background containing a **24px white icon** centered within it.
- **Color Coding Logic:** The background color identifies the activity category for rapid visual scanning:
  - **Pink/Red (#EF4444):** Breeding Activities (Heat, AI, Calving).
  - **Green (#10B981):** Health Activities (Vaccination, Deworming, Health Issues).
  - **Blue (#3B82F6):** Financial Activities (Income, Expense).
  - **Gray (#6B7280):** Status Changes (Sold, Deceased, Transferred).
  - **Light Blue (#60A5FA):** Milk Records.

#### B. Center Section: Content Hierarchy

This section contains three lines of text with strict typographic hierarchy to ensure scanability.

- **Line 1: Primary Description (16px, Bold)**
  - **Format:** `[Activity Type]` for `[Animal Name]` `([Tag])`.
  - **Styling:** "Activity Type" is Bold. "Animal Name" is **Primary Blue (#3B82F6)** to indicate it is a tappable link that navigates directly to the Animal Profile.
  - *Example:* "Vaccination Given for **Ganga (GJ-101)**".
- **Line 2: Key Details (14px, Gray #6B7280)**
  - **Format:** Context-specific details separated by bullets (`•`) or pipes.
  - *Heat Example:* "Intensity: Strong • Expected AI window: Nov 26-27".
  - *AI Example:* "Bull: Gir Premium • Cost: ₹500 • Technician: Dr. Patel".
  - *Calving Example:* "Gender: Female • Weight: 28kg • Calf: Radha-C01".
- **Line 3: Metadata & Attribution (12px, Light Gray #9CA3AF)**
  - **Left Side:** Timestamp. Format depends on recency (e.g., "2:30 PM", "Yesterday", "Nov 15, 2024").
  - **Right Side:** Source Badge (see below).

#### C. Right Section: Interaction Indicators

- **Chevron:** A small chevron (`›`) indicates the card is tappable and leads to a detail view.

### 3. Source Attribution Badges

To distinguish between user entries and system automation, a **Source Badge** is displayed in the bottom-right of the card content area (Line 3).

| Badge Label | Visual Style | Meaning |
| --- | --- | --- |
| **MANUAL** | Gray Bg / Dark Gray Text | Standard user entry via form. |
| **VOICE** | Blue Bg / Blue Text | Entry created via Voice Input. |
| **AI DIAGNOSTIC** | Purple Bg / Purple Text | Health record created with AI assistance. |
| **AUTO-GENERATED** | Green Bg / Green Text | System-created (e.g., Income from Milk Record, Status Auto-Update). |

**Note on Auto-Generated Items:** Activities marked "AUTO-GENERATED" cannot be edited directly. The user must edit the source record (e.g., the milk record) to update the activity.

### 4. Interaction Model

- **Single Tap (Card Surface):** Opens the **Activity Detail Popup** (Modal). This popup shows full details, related records, and options to Edit or Delete.
  - *Feedback:* Card scales slightly (0.98x) and triggers light haptic vibration.
- **Single Tap (Animal Name):** Tapping the highlighted animal name (Line 1) bypasses the detail popup and navigates directly to the **Individual Animal Profile (Screen 3)**.
- **Long Press:** Activates **Selection Mode**. The activity icon is temporarily replaced by a **Checkbox**, allowing the user to select multiple activities for bulk actions (Delete, Export).

### 5. Grouping Logic

In the "Show All Activities" screen, these cards are visually grouped under sticky date headers:

- **Headers:** "Today," "Yesterday," "This Week," "November 2024" (Month/Year).
- **Sticky Behavior:** The header remains visible at the top of the viewport while scrolling through that specific section.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Timeline Entry (Activity Card)** component.

### **I. Component Strategy**

1. **Core Purpose:** The fundamental unit for representing chronological farm operations.
2. **Usage Contexts:**
   - **Dashboard:** "Recent Activities" section.
   - **Activity Log:** Master "Show All" list.
   - **Profile:** Individual Animal Timeline (Card 7).
3. **Design Philosophy:** High-density card optimized for rapid scanning of historical data.

### **II. Visual Architecture**

4. **Container Specifications:**
   - **Background:** White (`#FFFFFF`).
   - **Border Radius:** **12px**.
   - **Elevation:** Subtle shadow (`0 2px 4px`) to separate from background.
   - **Border:** None (Dashboard) or **1px Light Gray** (`#E5E7EB`) in dense lists.
   - **Padding:** **16px** internal.
   - **Margins:** **8px** horizontal / **4px** vertical spacing.

### **III. Internal Layout (The 3-Section Grid)**

The content is strictly divided into **Icon (Left)**, **Content (Center)**, and **Interaction (Right)**.

5. **Left Section: Activity Icon**
   - **Dimensions:** Fixed **40x40px** circular area.
   - **Content:** **24px White Icon** centered.
   - **Color Coding Logic:**
     - 🔴 **Pink/Red (#EF4444):** Breeding (Heat, AI, Calving).
     - 🟢 **Green (#10B981):** Health (Vaccination, Deworming).
     - 🔵 **Blue (#3B82F6):** Financial (Income, Expense).
     - 🌫️ **Gray (#6B7280):** Status (Sold, Died).
     - 🥣 **Light Blue (#60A5FA):** Milk Records.
6. **Center Section: Content Hierarchy**
   - **Line 1 (Primary):** `[Activity Type]` for `[Animal Name]`
     - *Style:* Activity is **Bold**. Animal Name is **Primary Blue (#3B82F6)** (Tappable Link).
     - *Example:* "Vaccination for **Ganga (GJ-101)**".
   - **Line 2 (Details):** `Context • Details`
     - *Style:* 14px Gray (`#6B7280`).
     - *Example:* "Bull: Gir Premium • Cost: ₹500".
   - **Line 3 (Metadata):** `[Timestamp] | [Badge]`
     - *Style:* 12px Light Gray (`#9CA3AF`).
7. **Right Section: Interaction**
   - **Indicator:** Small Chevron (`›`) indicating the card opens a detail view.

### **IV. Source Attribution Badges**

To distinguish entry methods, a badge appears in the bottom-right of the content area.

8. **Badge Inventory:**
   - **MANUAL:** (Gray Bg) Standard form entry.
   - **VOICE:** (Blue Bg) Voice Input entry.
   - **AI DIAGNOSTIC:** (Purple Bg) Created via AI Chat.
   - **AUTO-GENERATED:** (Green Bg) System-created (e.g., Milk Income).
9. **Constraint:** "AUTO-GENERATED" items cannot be edited directly; the user must edit the source record.

### **V. Interaction Model**

10. **Card Tap:** Opens **Activity Detail Popup** (Modal) with full details/edit options.
    - *Feedback:* Scale down (0.98x) + Light Haptic.
11. **Deep Link:** Tapping the **Blue Animal Name** bypasses the popup and navigates directly to the **Animal Profile**.
12. **Long Press:** Activates **Selection Mode** (Icon becomes Checkbox) for bulk actions.

### **VI. List Behavior**

13. **Grouping:** Cards are visually grouped under **Sticky Headers**: "Today", "Yesterday", "This Week", "November 2024".

---

### **Would you like me to...**

Generate the **HTML/Tailwind CSS code** for this card, including the conditional logic for the icon background colors and the "Auto-Generated" edit restriction?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, the **Form & Data Entry Components** are engineered using a "Field-First" design philosophy. This approach prioritizes speed, accuracy, and usability in outdoor, high-glare farm environments over aesthetic minimalism.

### 1. Form Architecture & Entry Modes

To accommodate different user needs (speed vs. detail), all major forms utilize a **Dual-Mode Entry System** introduced in V11.2.

- **Entry Mode Toggle:** A segmented control at the top of forms switches between **🚀 Quick Entry** and **📋 Detailed Entry**,.
  - **Quick Entry:** Displays *only* mandatory fields (e.g., 3 fields for Milk Record, 6 for Animal Master). All optional fields are hidden or auto-filled with smart defaults.
  - **Detailed Entry:** Reveals all fields, including optional metadata (e.g., Weather Notes, Batch Numbers).
- **State Persistence:** The user's preferred mode is saved in `user_preferences` and persists across sessions.

### 2. Input Component Specifications

All inputs are designed with a minimum **48px height** and **16px font size** to prevent auto-zoom on iOS devices and ensure tappability with gloved hands,.

#### A. Text & Numeric Fields

- **Dimensions:** 48px height minimum.
- **Visual States:**
  - **Default:** White background, 1px solid Gray 300 border.
  - **Focus:** 1px solid Primary Blue border with a **2px Primary Light ring** shadow.
  - **Error:** Red 500 border with Red 200 ring.
  - **Disabled:** Gray 100 background, Gray 500 text.
- **Input Types:**
  - **Numeric Stepper:** Used for counts (e.g., Number of Calves). Large +/- buttons flanking the value.
  - **Smart Placeholders:** Context-aware examples (e.g., "e.g., Ganga" for names, "e.g., 45.50" for price).

#### B. Selection Controls

- **Radio Buttons & Checkboxes:**
  - **Touch Target:** **60x60dp** invisible touch area centering a 24dp visible icon,.
  - **Usage:** Radios for mutually exclusive options (Gender); Checkboxes for multi-select (Symptoms).
- **Choice Chips:**
  - **Appearance:** Pill-shaped (fully rounded), 32px height.
  - **State:** Selected chips have a **Primary Blue background** with white text; unselected have a gray border. Used for "Production Stage" and "Symptoms".

#### C. Date & Time Pickers

- **Design:** Native OS pickers are preferred for familiarity, triggered by a custom input field with a Calendar icon.
- **Validation:** "Server Normalized" timestamps are used to prevent future-dating or illogical chronology (e.g., Calving before AI),.

### 3. Specialized Data Entry Forms

The application features distinct forms for specific farm operations, each with unique logic and validation.

#### A. Add New Animal Form

- **Structure:** 9 Sections, but only **6 Required Fields** in Quick Mode (Name/Tag, Species, Gender, Breed, Age Group, Production Stage),.
- **Smart Features:**
  - **AI Name Suggestions:** A "Suggest Name" button uses AI to generate culturally appropriate names,.
  - **Age Calculation:** Entering "Date of Birth" auto-calculates "Age Group" and "Age in Months".

#### B. Milk Production Form (Enhanced)

Uses a **"Sold-First"** architecture with three input methods to maximize accuracy,.

1. **Manual Entry:** Standard form with a calculator for calf consumption.
2. **Scan Receipt (OCR):** Uses Google Gemini Vision to extract data from a photo of the cooperative payment slip,.
3. **Paste SMS:** Parses text messages from dairy cooperatives using Regex to auto-fill fields.
- **Validation:** Cross-checks "Milk Sold" + "Home Use" + "Calf Feed" against "Total Production" logic.

#### C. Breeding Forms

- **Heat Record:** Captures "Heat Intensity" (Strong/Moderate/Weak) and symptoms.
- **AI Record:** Includes backward linking—if an AI is recorded without a prior heat record, the system can auto-generate the heat event,.
- **Calving Record:** Supports **Batch Creation**—saving a calving record can automatically create a new Animal Profile for the calf with lineage linked,.

#### D. Health Forms

- **Vaccination (Batch Mode):** Allows selecting multiple animals to apply a single vaccination record (e.g., FMD for the whole herd) in one action,.
- **Deworming:** Features age-based logic (e.g., preventing interval changes for calves <6 months),.

### 4. Validation & Feedback Architecture

The system employs a **4-Layer Validation Architecture** to ensure data integrity without blocking the user unnecessarily,.

1. **Client-Side:** Immediate feedback on field blur (e.g., "Required field").
2. **Pre-Save (Business Logic):** Checks rules like "Male animals cannot calve" or "Date cannot be in future".
3. **Post-Save (Integrity):** Updates dependent records (e.g., changing status to "Pregnant" after positive PD test).
4. **Background Audits:** Nightly scans for anomalies (e.g., "Milking" status but no milk recorded for 15 days).
- **Autosave (Drafts):** Form data is saved to `localStorage` every 30 seconds. If the app crashes or the user navigates away, a "Resume Draft?" prompt appears upon return,.

### 5. Voice & Multimodal Input

- **Voice Input Field:** A microphone icon in text fields activates **Edge-based Speech Recognition** (Web Speech API) for hands-free entry in Gujarati, Hindi, or English,.
- **Visual Feedback:** A waveform visualization indicates listening state.
- **Fallback:** If confidence is low (<70%), the system prompts for manual confirmation or photo upload,.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0)**, here is the definitive numbered list of specifications for the **Form & Data Entry Components**, engineered for the "Field-First" environment.

### **I. Form Architecture & Entry Strategy**

1. **Design Philosophy:** "Field-First" prioritization of speed and hit-accuracy over aesthetic minimalism.
2. **Dual-Mode Entry System (V11.2):**
   - **Toggle Control:** Segmented switch at the top of forms: **🚀 Quick Entry** vs. **📋 Detailed Entry**.
   - **Quick Entry:** Shows *only* mandatory fields (e.g., 3 fields for Milk, 6 for Animal Master). Optional fields are hidden/auto-filled.
   - **Detailed Entry:** Reveals all metadata fields (e.g., Weather Notes, Batch Numbers).
   - **Persistence:** User preference is saved in `user_preferences` and remembered across sessions.
3. **Draft Recovery:**
   - **Autosave:** Form state is saved to `localStorage` every **30 seconds**.
   - **Recovery:** If the app crashes or navigation occurs, a "Resume Draft?" prompt appears upon return.

### **II. Input Component Specifications**

4. **Universal Dimensions:**
   - **Height:** Minimum **48px** touch target for all inputs.
   - **Font Size:** Minimum **16px** to prevent iOS auto-zoom on focus.
5. **Text & Numeric Fields:**
   - **Default State:** White bg, 1px Gray 300 border.
   - **Focus State:** 1px **Primary Blue** border + **2px Blue Ring Shadow**.
   - **Error State:** Red 500 border + Red 200 Ring.
   - **Disabled:** Gray 100 bg, Gray 500 text.
6. **Specialized Inputs:**
   - **Numeric Stepper:** Large `+` / `-` buttons flanking the value for counts (e.g., Calves).
   - **Smart Placeholders:** Context-aware examples (e.g., "e.g., Ganga").
   - **Voice Input:** Microphone icon activates Edge-based Speech Recognition (Web Speech API) for hands-free entry in Gujarati/Hindi/English.

### **III. Selection Controls**

7. **Touch Targets:**
   - **Radios/Checkboxes:** **60x60dp** invisible touch area centering the 24dp icon.
8. **Choice Chips:**
   - **Style:** Pill-shaped (32px height).
   - **Selected:** **Primary Blue Background** / White Text.
   - **Unselected:** Transparent Background / Gray Border.
   - **Usage:** Production Stage, Symptoms, Multi-select tags.

### **IV. Specialized Data Entry Forms**

9. **Add New Animal Form:**
   - **Required Fields (Quick):** Name/Tag, Species, Gender, Breed, Age Group, Production Stage.
   - **Smart Features:**
     - **AI Name Suggest:** Generates culturally relevant names.
     - **Auto-Age:** Entering DOB auto-calculates "Age in Months".
10. **Milk Production Form (Sold-First):**
    - **Methods:** Manual Entry, **Scan Receipt (OCR)** via Gemini Vision, or **Paste SMS** (Regex Parsing).
    - **Logic:** Cross-checks "Sold + Home + Calf" against Total.
11. **Breeding Forms:**
    - **Backward Linking:** Creating an AI record without a prior heat event can auto-generate the missing Heat record.
    - **Batch Creation:** Saving a Calving record auto-creates the Calf's profile and links lineage.
12. **Health Forms:**
    - **Batch Mode:** Vaccination form supports selecting **Multiple Animals** to apply one record to the whole herd.

### **V. Validation Architecture**

13. **Layer 1 (Client):** Immediate feedback on field blur (Required, Type).
14. **Layer 2 (Business Logic):** Rule checks (e.g., "Male cannot calve", "Date > Today").
15. **Layer 3 (Integrity):** Post-save updates to dependent records (e.g., Positive PD test auto-updates status to "Pregnant").
16. **Layer 4 (Audit):** Background jobs scan for anomalies (e.g., Milking status but no records for 15 days).

---

### **Would you like me to...**

Generate the **React Hook Form / Zod schema** for the "Add Animal" form, including the conditional validation logic for the "Quick vs. Detailed" modes?

**User**: Based on the **Comprehensive Handoff Documents (V11.2, V11.3, V11.4.6)** and the **Design System**, the **Entry Mode Toggle** is a specialized UI control introduced to resolve the conflict between the need for speed in field conditions and the need for data completeness.

### 1. Component Overview

The **Entry Mode Toggle** is a segmented control located at the top of all major data entry forms. It implements the "Capture critical data now, encourage complete data later" philosophy, allowing farmers to switch instantly between a simplified view for rapid entry and a comprehensive view for detailed record-keeping.

### 2. UI Specifications

- **Location:** Prominently positioned at the very top of the form, immediately below the header.
- **Component Type:** Two-option Segmented Control or Tab Switch.
- **Visual Options:**
  - **🚀 Quick Entry:** (Left option, Default). Labels emphasize speed.
  - **📋 Detailed Entry:** (Right option). Labels emphasize completeness.
- **Behavior:** Toggling triggers an immediate visibility change of form fields without a page reload.

### 3. Mode Logic & Data Handling

#### A. Quick Entry Mode (Default)

Optimized for one-handed use in outdoor environments.

- **Visibility:** Displays **only** mandatory fields required to create a valid database record (typically 3–5 fields).
- **Validation:** Client-side validation checks only the visible fields.
- **Smart Defaults:** Upon saving, the system automatically applies smart defaults to the hidden optional fields (e.g., defaulting "How Acquired" to "Unknown" or "Home Consumption" to "0").
- **Success Feedback:** Toast notification encourages future completion (e.g., "✓ Milk saved! Add price later to track income.").

#### B. Detailed Entry Mode

Optimized for office/evening planning contexts.

- **Visibility:** Reveals all available fields, including optional metadata, notes, and secondary financial details.
- **Grouping:** Fields are organized into logical collapsible sections (e.g., "Parentage," "Purchase Details") to manage length.

### 4. Persistence & User Preference

The system remembers the user's preferred working style across sessions and devices.

- **Storage:** Saved in the `user_preferences` table under the field `form_entry_mode`.
- **Settings Configuration:** accessible via **Settings > Forms > Default Entry Mode**.
  - *Options:* Quick Entry (Default), Detailed Entry, or Ask Each Time.
- **Sync:** This preference syncs to the cloud via Firebase, ensuring a consistent experience between a user's phone (field use) and tablet (home use).

### 5. Implementation Across Modules

The toggle is standard across 9 major forms in V11.4:

1. **Animal Master:**
   - *Quick:* Name/Tag, Species, Gender, Age.
   - *Detailed:* Adds Parentage, Purchase Price, Weight history.
2. **Heat Register:**
   - *Quick:* Animal, Date.
   - *Detailed:* Adds Time, Symptoms, Intensity.
3. **Artificial Insemination:**
   - *Quick:* Animal, Heat Date, AI Date.
   - *Detailed:* Adds Bull Name, Technician, Cost, Semen Quality.
4. **Vaccination:**
   - *Quick:* Animal, Date, Vaccine Name.
   - *Detailed:* Adds Batch #, Cost, Vet Name.
5. **Deworming:**
   - *Quick:* Animal, Date, Medicine Type.
   - *Detailed:* Adds Dose, Batch, Cost.
6. **Dehorning:**
   - *Quick:* Calf, Date, Method, Pain Management.
   - *Detailed:* Adds Complications, Photos, Cost.
7. **Health/Treatment:**
   - *Quick:* Animal, Condition, Severity.
   - *Detailed:* Adds Symptoms, Temperature, Detailed Treatment Log.
8. **Milk Production:**
   - *Quick:* Start Date, End Date, Sold Amount.
   - *Detailed:* Adds Calf/Home consumption calculators, Price, Notes.
9. **Financial Transaction:**
   - *Quick:* Type, Category, Amount, Date.
   - *Detailed:* Adds Payment Method, Description, Receipt Photo.

### 6. Data Quality Implications ("Incomplete Records")

To ensure data richness isn't lost due to the convenience of Quick Mode, the system tracks "Incomplete Records."

- **Tracking:** Records saved in Quick Mode with null optional fields are flagged internally.
- **Widget:** A widget in **Settings > Data Health** shows counts of incomplete records.
- **Prompting:** Gentle, non-intrusive weekly notifications suggest completing these records during low-activity times.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.2, V11.3, V11.4.6)** and the **Design System**, here is the definitive numbered list of specifications for the **Entry Mode Toggle Component**.

### **I. Component Strategy**

1. **Core Purpose:** Resolves the conflict between "Speed" (Field Use) and "Data Completeness" (Office/Analysis).
2. **Philosophy:** "Capture critical data now; encourage complete data later."
3. **UI Component:** A Segmented Control or Tab Switch located prominently at the top of the form.

### **II. UI Specifications**

4. **Location:** Fixed position immediately below the Form Header.
5. **Visual Options:**
   - **🚀 Quick Entry (Left/Default):** Labels emphasize speed.
   - **📋 Detailed Entry (Right):** Labels emphasize richness.
6. **Interaction:** Toggling triggers an immediate visibility change (CSS `display: none/block`) without a page reload.

### **III. Mode Logic & Data Handling**

7. **Quick Entry Mode (Default):**
   - **Field Visibility:** Displays **only** mandatory fields required for a valid database record (typically 3–5).
   - **Validation:** Client-side checks run *only* on visible fields.
   - **Smart Defaults:** On save, the system auto-fills hidden fields with safe defaults (e.g., `Acquired Method = 'Unknown'`, `Home Consumption = 0`).
   - **Feedback:** Toast notification confirms save but nudges for future detail (e.g., "✓ Saved! Add price later.").
8. **Detailed Entry Mode:**
   - **Field Visibility:** Reveals **all** fields: metadata, notes, secondary financials.
   - **Organization:** Uses collapsible sections (e.g., "Parentage", "Purchase Details") to manage the long scroll.

### **IV. Persistence & Sync**

9. **User Preference:**
   - **Storage:** The chosen mode is saved in `user_preferences` table (`form_entry_mode`).
   - **Sync:** Preference syncs via Firebase, ensuring consistency between a user's phone (Field) and tablet (Home).
10. **Configuration:** Users can set a global default in **Settings > Forms**:
    - *Options:* Always Quick, Always Detailed, or Ask Each Time.

### **V. Standard Implementation (9 Major Forms)**

The toggle is standardized across these specific modules in V11.4:

11. **Animal Master:** Quick (Identity) vs. Detailed (Parentage, Purchase Price).
12. **Heat Register:** Quick (Date) vs. Detailed (Time, Intensity, Symptoms).
13. **AI Record:** Quick (Dates) vs. Detailed (Bull ID, Technician, Semen Quality).
14. **Vaccination:** Quick (Name, Date) vs. Detailed (Batch #, Cost, Vet).
15. **Deworming:** Quick (Medicine) vs. Detailed (Dose, Batch).
16. **Dehorning:** Quick (Method) vs. Detailed (Complications, Photos).
17. **Health/Treatment:** Quick (Condition) vs. Detailed (Symptoms, Temp, Log).
18. **Milk Production:** Quick (Total Sold) vs. Detailed (Calf/Home Calc, Notes).
19. **Financial:** Quick (Amount) vs. Detailed (Receipt Photo, Payment Method).

### **VI. Data Quality Assurance**

20. **Incomplete Record Tracking:**
    - **Flagging:** Records created in Quick Mode are internally flagged as "Incomplete Metadata".
    - **Visibility:** A "Data Health" widget in Settings shows the count of these records.
    - **Nudging:** Weekly, non-intrusive notifications suggest reviewing these records during downtime.

---

### **Would you like me to...**

Generate the **React/Vue state logic** that manages this toggle, including the object of "Smart Defaults" that gets merged into the form data when submitting in Quick Mode?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V11.2, V9.0)**, **Smart Input Fields** are the primary mechanism for data entry in Dairy Sathi. They are engineered with a "Field-First" philosophy to ensure usability in high-glare outdoor environments and by users with varying digital literacy.

### 1. Component Architecture & Visual Specifications

Inputs are designed to maximize readability and hit area for gloved or dirty hands.

- **Dimensions:**
  - **Height:** Minimum **48px** to prevent auto-zoom on iOS and ensure touch accessibility,.
  - **Padding:** **12px** horizontal, **10px** vertical.
  - **Touch Targets:** Interactive elements surrounding inputs (icons, toggles) maintain a **60dp** minimum target in "Sunlight Mode".
- **Typography:**
  - **Font Size:** **16px** (Base) to ensure readability without zooming.
  - **Family:** `Inter` for labels/text, `Roboto Mono` for critical numeric data (milk amounts, financial figures) to ensure decimal alignment.
- **Visual States:**
  - **Default:** White background, 1px solid Gray 300 border.
  - **Focus:** 1px solid Primary Blue border with a **2px Primary Light ring** shadow,.
  - **Error:** Red 500 border with Red 200 ring. Inline error text appears below the field.
  - **Disabled:** Gray 100 background, Gray 500 text, cursor not-allowed.

### 2. Form Entry Modes (Smart Toggling)

To address the conflict between speed (field use) and data completeness (record keeping), smart inputs operate under a **Dual-Mode Entry System**,.

- **Toggle Control:** A segmented control at the top of forms switches between modes immediately.
  - **🚀 Quick Entry (Default):** Displays *only* mandatory fields required to create a valid record (typically 3–5 fields). Optional fields are hidden.
  - **📋 Detailed Entry:** Reveals all available fields, including optional metadata and notes.
- **Persistence:** The user's preferred mode is saved in `user_preferences` and applies across devices.

### 3. Specialized Smart Input Types

#### A. AI-Assisted Text Fields (Name Suggestions)

Used specifically for the **Animal Name** field in the *Add New Animal* and *Calving* forms.

- **Suggestion Trigger:** A "Suggest Name ✨" button appears inside or adjacent to the input field.
- **Context Awareness:**
  - **Online:** Queries Google Gemini with context (Gender, Species, Season, Festival) to generate culturally relevant names.
  - **Offline:** Falls back to a local `localStorage` bank of 100 pre-loaded names, filtered by gender.
- **Visual Feedback:** Button state changes from "✨ (AI)" to "📱 (Offline)" based on connectivity.

#### B. Smart Numeric Inputs (Real-Time Calculation)

Used heavily in the **Milk Recording** module (Sold-First Method).

- **Reactive Calculation:** Inputs for "Calf Consumption" and "Home Consumption" instantly update the "Total Production" display without page reload.
- **Calculators:**
  - **Inline Calculators:** The "Home Consumption" field includes a mini-calculator showing `Per shift × 2 shifts × Days = Total`.
  - **Validation:** Inputs flag "Unusual Values" (e.g., >2000L) with a warning dialog rather than a hard block, allowing farmers to confirm outliers.

#### C. Autocomplete & "Other" Handling

To prevent database fragmentation from free-text entries (e.g., "Fever" vs "High Temp").

- **Fuzzy Matching:** As the user types in fields like "Condition/Illness" or "Financial Category," the system suggests existing terms based on frequency of use.
- **Standardization:** If a user selects "Other" and types a custom value, the system runs a monthly background analysis to group similar variations.

#### D. Voice Input Fields (Honest UX)

- **Visual Indicator:** A microphone icon embedded in text fields (e.g., Notes, Description).
- **Connectivity Logic:**
  - **Online:** Activates Cloud Speech API for high-accuracy dictation.
  - **Offline:** The icon is visually disabled (crossed out) with a tooltip explaining that voice input requires an internet connection for regional languages (Gujarati/Hindi), preventing user frustration with poor on-device recognition.

### 4. Smart Validation Architecture

Smart inputs utilize a **4-Layer Validation System** to guide users rather than block them,.

- **Immediate Feedback:** Data type and required field checks occur on `blur` (when the user leaves the field).
- **Encouraging Validation:** For optional fields in Quick Entry mode, instead of errors, the system provides "encouraging" toasts upon save (e.g., "✓ Saved! Add cost later for accurate financial tracking").
- **Logic Checks:**
  - **Biological Constraints:** Prevents impossible inputs (e.g., recording "Calving" for a Male animal).
  - **Chronological Integrity:** Uses `server_normalized_at` timestamps to warn if an event date is before the animal's birth date,.

### 5. Multimodal Smart Inputs

For complex data, inputs extend beyond keyboard entry:

- **Camera OCR:** In the Milk Record form, a "Scan Receipt" button opens the camera, uses Gemini Vision to extract data, and auto-fills the numeric input fields with confidence scoring (Green/Yellow/Red borders indicating certainty),.
- **SMS Parsing:** A "Paste Message" input parses text copied from dairy cooperative SMS alerts to auto-fill financial fields using Regex,.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V11.2, V9.0)**, here is the definitive numbered list of specifications for **Smart Input Fields**.

### **I. Component Architecture & Visuals**

1. **Field-First Dimensions:**
   - **Height:** Minimum **48px** (Prevents iOS auto-zoom).
   - **Padding:** **12px** horizontal, **10px** vertical.
   - **Touch Targets:** Accessory icons (toggles, clear buttons) maintain a **60dp** minimum hit area for gloved usage.
2. **Typography:**
   - **Size:** Base **16px** (Readable without zoom).
   - **Family:**
     - `Inter`: Standard labels and text.
     - `Roboto Mono`: **Strictly enforced** for financial and milk record inputs to ensure decimal alignment.
3. **Visual States:**
   - **Default:** White bg, 1px Gray 300 border.
   - **Focus:** 1px **Primary Blue** border + **2px Blue Ring Shadow**.
   - **Error:** Red 500 border + Red 200 Ring + Inline text.
   - **Disabled:** Gray 100 bg, cursor not-allowed.

### **II. Dual-Mode Entry Logic**

4. **The Toggle Mechanism:**
   - **Control:** Segmented switch at form top (`🚀 Quick` vs. `📋 Detailed`).
   - **Behavior:**
     - **Quick Entry:** Shows *only* mandatory fields (3-5 items).
     - **Detailed Entry:** Reveals optional metadata/notes.
   - **Persistence:** Preference saved in `user_preferences` table.

### **III. Specialized Smart Input Types**

5. **AI-Assisted Text (Naming):**
   - **Feature:** "Suggest Name ✨" button inside the input.
   - **Context Logic:**
     - **Online:** Queries Gemini API (Context: Gender, Season, Festival).
     - **Offline:** Falls back to local `localStorage` bank of 100 pre-loaded names.
   - **Visual:** Icon changes from ✨ (AI) to 📱 (Offline).
6. **Smart Numeric (Milk Record):**
   - **Reactive Math:** `Sold + Home + Calf` inputs instantly update `Total Production`.
   - **Inline Calculator:** "Home Consumption" field accepts logic like `1.5 * 2` (Shift \* Count).
   - **Soft Validation:** Warns on outliers (>2000L) rather than blocking.
7. **Autocomplete Strategy:**
   - **Fuzzy Matching:** Suggests existing terms (e.g., "Mastitis") as user types to prevent database fragmentation.
   - **"Other" Handling:** Custom entries are flagged for monthly background analysis/grouping.
8. **Voice Input (The "Honest UX" Rule):**
   - **Online:** Mic icon active; uses Cloud Speech API (High Accuracy).
   - **Offline:** Mic icon **Visually Disabled** with tooltip.
   - *Reasoning:* Prevents user frustration caused by poor quality on-device recognition for regional languages.

### **IV. Multimodal Capabilities**

9. **Camera OCR (Milk Forms):**
   - **Action:** "Scan Receipt" button opens camera.
   - **Tech:** Uses Gemini Vision to parse handwritten/printed slips.
   - **Feedback:** Input borders change color based on confidence (Green = High, Yellow = Verify).
10. **SMS Parsing:**
    - **Action:** "Paste Message" input.
    - **Tech:** Regex parsers extract Fat/SNF/Rate from standard Dairy Co-op SMS formats.

### **V. Validation Architecture**

11. **Immediate Feedback:** Type/Required checks trigger on `blur`.
12. **Encouraging Validation:** In "Quick Mode", missing optional fields triggers a **Success Toast** with a nudge (e.g., "✓ Saved! Add cost later.") instead of an error.
13. **Logic Checks:**
    - **Biological:** Blocks impossible states (e.g., Male + Calving).
    - **Chronological:** Warnings if `Event Date < Date of Birth`.

---

### **Would you like me to...**

Generate the **Vue.js or React component code** for a `SmartNumberInput` that includes the inline calculator logic (parsing "1.5\*2" into "3.0")?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, the **Searchable Dropdown** is a high-performance UI component designed to handle large datasets (such as animal lists or financial categories) on low-end mobile devices without UI lag. It integrates `MiniSearch` for logic and `react-window` for rendering.

### 1. Technical Architecture & Performance

To ensure 60fps performance on budget Android devices with herds of 100+ animals, the component utilizes a specific stack:

- **Search Engine:** Uses **MiniSearch** (6KB lightweight library) for client-side full-text search. It supports prefix matching, fuzzy matching (typo tolerance), and field weighting,.
- **Rendering Engine:** Uses **react-window** (3KB) for "Virtual Scrolling." Instead of rendering 500 DOM nodes for a herd list, it renders only the 10–15 items currently visible in the viewport, recycling DOM nodes as the user scrolls,.
- **Phonetic Transliteration:** Incorporates a `transliteration` package (2KB) to allow cross-script searching. For example, typing "Ganga" in English will find "ગંગા" (Gujarati) or "गंगा" (Hindi) records,.

### 2. UI/UX Specifications

- **Input Field:**
  - **Height:** Minimum **48px** (touch-friendly).
  - **States:**
    - **Default:** White background, 1px Gray 300 border.
    - **Focus/Active:** 2px Primary Blue ring.
    - **Error:** Red 500 border with inline error text,.
  - **Iconography:** Displays a Chevron Down icon on the right; changes to a Clear (X) icon when a selection is made or text is typed.
- **Dropdown Menu:**
  - **Behavior:** Appears immediately upon tap. On mobile, this may trigger a slide-up bottom sheet for better usability; on desktop, it is a standard floating absolute-positioned div.
  - **Empty State:** If no matches are found, displays "No results found" with an optional "Add New \[Item\]" button if the field allows custom entries.

### 3. Specialized Implementations

#### A. Animal Selection Dropdown

Used in Heat, AI, Health, and Vaccination forms.

- **Data Source:** The `animals` table from IndexedDB.
- **Display Format:** Multi-line rich content.
  - **Line 1:** `[Name] ([Tag])` (Bold).
  - **Line 2:** `[Species] • [Age] • [Contextual Status]` (Gray).
- **Context Logic:**
  - **Heat Record:** Filters to show *only* female, breeding-age animals. Displays "Days Open" (e.g., "Open: 65 days") to aid decision-making,.
  - **Vaccination:** Shows all active animals. Displays "Last Dose: \[Date\]" to prevent duplicate administration,.
- **Sorting:**
  - **Priority Sort:** Animals with "Urgent" status (e.g., overdue for the selected action) appear at the top of the list with a colored badge.

#### B. Financial Category Hierarchy

Used in the Financial Transaction form. Unlike a flat list, this component handles nested data structures.

- **Interaction:** Tapping the field opens a dedicated **Category Selection Screen** (Slide-over).
- **Layout:**
  - **Level 1 (Main):** Collapsible headers (e.g., "Feed & Fodder").
  - **Level 2 (Sub):** Indented items (e.g., "Green Fodder").
  - **Level 3 (Leaf):** Specific items (e.g., "Maize").
- **Validation:** Users must select a "Leaf" node; selecting a parent category is invalid,.
- **Search:** Typing in the search bar filters the entire tree structure, expanding relevant parents automatically to show matching children.

#### C. Autocomplete with "Other"

Used for Breed, Medicine Name, and Vendor Name fields.

- **Behavior:** Acts as a hybrid text input/dropdown.
- **Logic:**
  - As the user types, it suggests existing values from the database (ranked by frequency of use).
  - If the user types a value that does not exist, an "Add \[Value\]" option appears.
- **Data Standardization:** The system runs a background process monthly to group variations (e.g., "Fever", "fever", "FEVER") into a single standardized dropdown option.

### 4. Interaction Model

1. **Tap:** Focuses input, opens menu, loads top 15 results via Virtual Scroll.
2. **Type:** Filters list in <50ms using MiniSearch. Highlighting matches the query text (e.g., typing "101" highlights "GJ-**101**").
3. **Select:** Closes menu, fills input, triggers any dependent field logic (e.g., selecting "Born on Farm" reveals "Mother ID" dropdown).
4. **Clear:** Tapping the 'X' icon resets the field and any dependent downstream fields.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Searchable Dropdown (Virtual Scroll)** component.

### **I. Technical Architecture & Performance**

1. **Performance Target:** Must achieve **60fps** scrolling on budget Android devices with datasets of 100+ items.
2. **Tech Stack:**
   - **Search Engine:** **MiniSearch** (6KB) for client-side prefix/fuzzy matching and field weighting.
   - **Rendering Engine:** **react-window** (3KB) for "Virtual Scrolling" (renders only the 10–15 visible DOM nodes, recycling them during scroll).
   - **Phonetic Support:** **Transliteration** package (2KB) to enable cross-script search (e.g., typing "Ganga" finds "ગંગા" or "गंगा").

### **II. UI/UX Specifications**

3. **Input Field:**
   - **Height:** Minimum **48px** (Touch-friendly).
   - **Visual States:**
     - **Default:** White bg, 1px Gray 300 border.
     - **Focus:** **2px Primary Blue Ring**.
     - **Error:** Red 500 border + Inline Text.
   - **Iconography:** Chevron Down (Right aligned). Changes to **Clear (X)** when a selection is made.
4. **Menu Behavior:**
   - **Mobile:** Triggers a **Slide-Up Bottom Sheet** (max-height 70% viewport).
   - **Desktop:** Standard Absolute-Positioned Floating Div.
   - **Empty State:** Displays "No results found" + Optional "Add New" button.

### **III. Specialized Implementations**

5. **Type A: Animal Selection (Rich List):**
   - **Data Source:** `animals` table (IndexedDB).
   - **Format:** Multi-line Rich Content.
     - *Line 1:* **Name (Tag)**.
     - *Line 2:* `Species • Age • [Context Status]`.
   - **Context Logic:**
     - *Heat Form:* Filters for **Female + Breeding Age**. Shows "Days Open" (e.g., "Open: 65d").
     - *Vaccination Form:* Shows all Active. Shows "Last Dose: \[Date\]".
   - **Sorting:** **Priority Sort** places "Urgent" status animals at the top with a badge.
6. **Type B: Financial Hierarchy (Nested):**
   - **Interaction:** Tapping opens a dedicated **Slide-Over Screen**.
   - **Structure:** Level 1 (Header) > Level 2 (Sub) > Level 3 (Leaf).
   - **Validation:** Strict **Leaf-Node Selection** (Parent categories are unselectable).
   - **Search:** Filtering expands parent nodes automatically to reveal matching children.
7. **Type C: Hybrid Autocomplete (Fuzzy):**
   - **Usage:** Breed, Vendor, Medicine Name.
   - **Logic:** Suggests existing values (Ranked by Frequency).
   - **Fallback:** If no match, displays **"Add \[Input Value\]"**.
   - **Sanitization:** Background jobs run monthly to merge duplicates (e.g., "Fever" vs "fever").

### **IV. Interaction Model**

8. **Tap:** Focuses input, opens menu, renders top 15 items via Virtual Scroll.
9. **Type:** Filters list in **<50ms** using MiniSearch index.
   - *Highlighting:* Matches query text visually (e.g., "101" highlights "GJ-**101**").
10. **Select:** Closes menu, fills input, triggers downstream logic (e.g., "Born on Farm" -> Reveals "Mother ID" field).
11. **Clear:** Tapping 'X' resets the field and clears any dependent fields.

---

### **Would you like me to...**

Generate the **React component code** that integrates `MiniSearch` with `FixedSizeList` (from react-window) to implement this high-performance dropdown?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V5.0)**, **Multi-Select Chips** (also referred to as **Choice Chips** or **Filter Chips**) are compact interactive elements used to allow users to make multiple selections from a set of options or to display active filters.

### 1. Visual Specifications

- **Dimensions:**
  - **Height:** Fixed at **32px**,.
  - **Padding:** **8px** vertical, **12px** horizontal,.
  - **Border Radius:** **16px** (Fully rounded / Pill shape),.
- **Visual States:**
  - **Unselected:** White background, Gray border, Dark text,.
  - **Selected:** Primary Color background (Blue 600 `#2563EB`), White text,.
  - **Hover (Desktop):** Light primary background tint,.
- **Layout:** Typically arranged in horizontal wrapping rows.

### 2. Functional Implementation

#### A. Data Entry (Production Stage Selection)

This component is the primary input method for the **Production Stage** field within the **Animal Master Form** and **Edit Profile** screens for adult female animals.

- **Logic:** Allows multiple non-exclusive states to be active simultaneously (e.g., an animal can be both "Pregnant" and "Milking"),.
- **Options Displayed:**
  - **Row 1:** \[Milking\] \[Pregnant\] \[Dry\] \[Barren\] \[Open\]
  - **Row 2:** \[Calving\],.
- **Validation Rules:** The system enforces business logic to prevent invalid combinations during selection:
  - **Milking + Dry:** Invalid (Mutually exclusive).
  - **Pregnant + Open:** Invalid.
  - **Pregnant + Barren:** Invalid.
  - **Open + Barren:** Invalid.
  - **Requirement:** At least one stage must be selected for adult females,,.

#### B. Active Filters Display

Used on list screens (Animal List, Activity Log) to represent currently applied filters.

- **Visual Style:**
  - **Background:** Light Blue (`#DBEAFE`).
  - **Text:** Primary Blue (`#3B82F6`).
  - **Format:** `[Category]: [Value]` (e.g., "Status: Pregnant").
- **Interaction:**
  - **Removal:** Includes a Close button (**X** icon) on the right side. Tapping the chip removes that specific filter and immediately updates the list results,,.
  - **Scroll Behavior:** Displayed in a horizontal scrollable row below the header,.

### 3. Interaction Design

- **Toggle Behavior:** Tapping an unselected chip selects it; tapping a selected chip deselects it.
- **Feedback:** Immediate visual state change (color inversion) upon tap.
- **Touch Targets:** While the visual height is 32px, the touch target includes a buffer to ensure usability on touch screens,.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V5.0)**, here is the definitive numbered list of specifications for **Multi-Select Chips**.

### **I. Component Strategy**

1. **Core Purpose:** Compact interactive elements for **Multiple Selections** (Forms) or **Active Filters** (Lists).
2. **Design Philosophy:** "Clickable Pills" that provide immediate visual confirmation of state.

### **II. Visual Specifications**

3. **Dimensions:**
   - **Height:** Fixed **32px**.
   - **Padding:** **8px** vertical, **12px** horizontal.
   - **Border Radius:** **16px** (Pill Shape).
4. **Visual States:**
   - **Unselected:** White Bg, Gray Border, Dark Text.
   - **Selected:** **Primary Blue (#2563EB)** Bg, White Text.
   - **Hover (Desktop):** Light Primary Tint.
5. **Layout:** Horizontal wrapping rows (Forms) or Horizontal Scroll (Filter Displays).

### **III. Context A: Data Entry (Production Stage)**

6. **Usage:** Primary input for **Production Stage** (Adult Females) in Animal Forms.
7. **Behavior:** Allows multiple non-exclusive selections (e.g., "Pregnant" + "Milking").
8. **Validation Rules (Business Logic):**
   - **Constraint:** Enforces logical exclusions.
     - *Invalid:* Milking + Dry.
     - *Invalid:* Pregnant + Open.
     - *Invalid:* Pregnant + Barren.
   - **Requirement:** At least **one** stage must be selected for Adult Females.

### **IV. Context B: Active Filters Display**

9. **Visual Style:**
   - **Bg:** Light Blue (`#DBEAFE`).
   - **Text:** Primary Blue (`#3B82F6`).
   - **Format:** `[Category]: [Value]` (e.g., "Status: Pregnant").
10. **Interaction:**
    - **Controls:** Includes a **Close (X)** icon on the right.
    - **Action:** Tapping 'X' removes the filter and auto-refreshes the list.

### **V. Interaction Design**

11. **Toggle:** Tap to Select/Deselect.
12. **Feedback:** Instant color inversion.
13. **Accessibility:** Touch target includes invisible buffer >32px for hit accuracy.

---

### **Would you like me to...**

Generate the **React/Vue component code** for a `MultiSelectChipGroup` that accepts an array of options and enforces the "Mutually Exclusive" validation rules (e.g., auto-deselecting 'Dry' if 'Milking' is clicked)?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V6.0)** and the **Design System**, the **AI Name Suggestion Button** is a context-aware UI component designed to reduce data entry friction by generating culturally relevant animal names using Google Gemini.

### 1. Component Overview

- **Purpose:** To assist farmers in naming animals by providing culturally, seasonally, and gender-appropriate suggestions without requiring manual typing or creative effort.
- **Locations:**
  1. **Add New Animal Form:** Positioned next to or below the "Animal Name" text input.
  2. **Calving Record Form:** Positioned next to the "Calf Name" field (available for both Calf 1 and Calf 2 in twin scenarios).
- **Iconography:** Uses a **Sparkle (✨)** icon to denote AI functionality when online, and a **Phone (📱)** icon when offline.

### 2. Visual Specifications & States

The button dynamically changes its visual state and label based on network connectivity to maintain user trust in the offline-first architecture.

| State | Visual Label | Icon | Behavior |
| --- | --- | --- | --- |
| **Online** | "Suggest Name ✨ (AI)" | ✨ Sparkle | Queries Google Gemini API for real-time, context-aware suggestions. |
| **Offline** | "Suggest Name 📱 (Offline)" | 📱 Mobile | Queries local `localStorage` name bank (100 pre-loaded names). |
| **Loading** | "Generating... ⏳" | ⏳ Spinner | Disabled state while fetching data. |

### 3. Functional Logic (Online Mode)

When the user taps the button while online, the system executes the following flow:

1. **Context Collection:** The system gathers specific data points to construct a prompt for the AI:
   - **Biological:** Gender, Species (Cow/Buffalo), Breed.
   - **Temporal:** Current Date (to identify nearby festivals like Diwali or seasons like Monsoon).
   - **Geographic:** Farm Location (Village, District) for regional linguistic nuances.
   - **Relational (Calving Form):** Mother's name (to suggest complementary names, e.g., if Mother is "Ganga", suggest "Yamuna"),.
2. **API Request:** A request is sent to the Google Gemini API (Free Tier).
3. **Presentation (Modal):** A dialog appears displaying **5–8 suggested names**. Each entry includes:
   - **Name:** In the user's selected language (Gujarati/Hindi/English).
   - **Meaning:** A brief explanation of the name's significance (e.g., "Ganga - Sacred River").
   - **Action:** A "Use This Name" button,.

### 4. Functional Logic (Offline Mode)

To ensure 100% offline functionality, the button falls back to a locally stored database when no internet is available.

- **Local Name Bank:** The app maintains a local cache of **100 names** (50 Male, 50 Female) stored in `localStorage`,.
- **Filtering:** The system automatically filters this list based on the gender selected in the form.
- **Auto-Refresh Mechanism:** To prevent stale suggestions, the app triggers a background update of this name bank every **15 days** when the device is online. This update runs at 2:00 AM local time to fetch fresh, seasonally relevant names from the AI.

### 5. Name Categories & AI Context

The AI is instructed to generate names from specific culturally relevant categories suitable for rural Gujarat/India:

- **Deities:** Hindu deity names (e.g., Krishna, Nandini, Gauri).
- **Nature:** Rivers, flowers, and nature terms (e.g., Godavari, Tulsi).
- **Qualities:** Auspicious qualities (e.g., Lakshmi/Wealth, Shubh/Lucky).
- **Appearance:** Based on color/markings (e.g., Kali for a black buffalo, Gori for a white cow).
- **Festivals:** Names related to the current season or upcoming festivals.

### 6. Configuration & Settings

Users can customize the behavior of the suggestion engine via **Settings > AI Features**:

- **Toggle:** Enable/Disable AI Name Suggestions completely.
- **Preferences:** Checkboxes to prioritize specific categories (e.g., "Prefer traditional Hindu deity names" or "Prefer nature-based names").
- **Manual Update:** A "Update Name Bank Now" button is available to force a refresh of the offline cache.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V6.0)** and the **Design System**, here is the definitive numbered list of specifications for the **AI Name Suggestion Button**.

### **I. Component Strategy**

1. **Core Purpose:** Reduces friction in data entry by generating culturally, seasonally, and gender-appropriate names.
2. **Locations:**
   - **Add New Animal Form:** Adjacent to "Animal Name" field.
   - **Calving Record Form:** Adjacent to "Calf Name" field (supports Twins).
3. **Hybrid Architecture:** Operates seamlessly in both **Online (AI)** and **Offline (Local Cache)** modes.

### **II. Visual Specifications & States**

4. **Button Design:** Small secondary action button (Outline or Ghost style) to avoid dominating the form.
5. **Dynamic States:**

| State | Label Text | Icon | Behavior |
| --- | --- | --- | --- |
| **Online** | "Suggest Name ✨ (AI)" | ✨ Sparkle | Queries Gemini API for context-aware list. |
| **Offline** | "Suggest Name 📱 (Offline)" | 📱 Phone | Queries local `localStorage` bank (100 names). |
| **Loading** | "Generating... ⏳" | ⏳ Spinner | Disabled/Processing state. |

### **III. Functional Logic (Online Mode)**

6. **Prompt Engineering (Context Collection):**
   - **Biological:** Gender, Species, Breed.
   - **Temporal:** Current Date (for Festivals/Seasons).
   - **Geographic:** Village/District (for linguistic nuance).
   - **Relational:** Mother's Name (e.g., Mother "Ganga" -> Suggest "Yamuna").
7. **Presentation:** Opens a **Modal/Dialog** displaying 5–8 options.
   - *Content:* Name + Meaning (e.g., "Nandini - The Delightful").
   - *Action:* "Select" fills the input field and closes modal.

### **IV. Functional Logic (Offline Mode)**

8. **Local Cache:** `localStorage` maintains a bank of **100 names** (50 Male / 50 Female).
9. **Filtering:** Automatically filters the static list based on the **Selected Gender**.
10. **Auto-Refresh Policy:**
    - **Trigger:** Background job runs every **15 days** (at 2:00 AM) when online.
    - **Action:** Fetches a fresh batch of seasonal/trending names from AI to replace the cache.

### **V. Name Categories (Cultural Context)**

The AI is instructed to prioritize these specific domains for rural Gujarat:

11. **Deities:** Krishna, Gauri, Nandini.
12. **Nature:** Rivers (Godavari), Plants (Tulsi).
13. **Qualities:** Shubh (Lucky), Lakshmi (Wealth).
14. **Appearance:** Kali (Black), Gori (White).
15. **Festivals:** Names derived from the current month's festivals (e.g., "Navratri" -> "Durga").

### **VI. User Configuration**

16. **Settings > AI Features:** \* **Toggle:** Enable/Disable suggestions. \* **Category Prefs:** "Prefer Deity Names" vs "Prefer Nature Names". \* **Force Update:** "Update Offline Name Bank" button.

---

### **Would you like me to...**

Generate the **Gemini Prompt Template** used for this feature, including the JSON structure that ensures the AI returns names, meanings, and gender tags in a parsable format?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.3, V9.0)** and the **Design System**, the **Photo Upload Button** is a sophisticated, multimodal UI component designed to handle image capture, compression, and synchronization in low-bandwidth rural environments.

### 1. Component Architecture & Visual Design

The component operates not as a single button, but as a **composite control** containing a display area, interaction triggers, and status indicators.

#### A. Visual Layout (State-Based)

- **Empty State (Default):**
  - **Container:** Large square or rectangular drop-zone area with rounded corners (**8-12px radius**),.
  - **Placeholder:** Displays a context-specific icon in light gray:
    - *Animal Form:* Species-specific silhouette (Cow 🐮 / Buffalo 🐃) or generic farm animal if species is unselected,.
    - *Receipts:* Document/Camera icon,.
  - **Label:** "Add Photo" or "Upload Receipt" centered below the icon.
- **Filled State (Image Selected):**
  - **Preview:** Full-width thumbnail of the selected image (Aspect ratio matches source, typically 4:3 or 1:1),.
  - **Overlay Controls:** A semi-transparent overlay or footer containing "Change" (Pencil) and "Remove" (Trash/X) buttons,.

#### B. Action Buttons

The primary input mechanism consists of two distinct buttons (often displayed side-by-side or in a bottom sheet upon tapping the container):

1. **Capture Photo:** Launches the device camera directly. Icon: 📷 Camera.
2. **Choose from Gallery:** Opens the system file picker. Icon: 🖼️ Image/Gallery.

### 2. Image Processing Pipeline (Client-Side)

To ensure performance in rural networks (2G/3G), the component implements a rigorous **Client-Side Compression Strategy (V11.3)** before any network activity occurs,,.

1. **Capture/Selection:** User selects an image (Original size typically 3-5 MB, 4000x3000px).
2. **Local Processing (200-500ms):**
   - **Resize:** Downscales image to a maximum dimension of **1024px** (maintaining aspect ratio),.
   - **Compression:** Applies JPEG compression at **70-80% quality**,.
   - **OCR Optimization (Receipts Only):** Converts to grayscale and enhances contrast for text readability,.
3. **Result:** Final file size is reduced to **150-250 KB** (approx. 95% reduction), significantly lowering data usage and upload time,.

### 3. Network-Aware Sync Behavior

The component adapts its behavior based on the device's connectivity status to guarantee data safety without blocking the user flow.

- **Online (WiFi/4G):** Initiates immediate background upload to Firebase Storage with a progress bar.
- **Slow Connection (3G):** Displays a warning: *"Slow connection detected. Analysis may take 15-30 seconds"* with options to "Upload Now" or "Save Offline",.
- **Offline/2G:**
  - **Action:** Saves the compressed image blob locally to **IndexedDB**.
  - **Queue:** Adds a task to the background sync queue.
  - **Feedback:** Shows a "Pending Sync" indicator on the image thumbnail,.

### 4. Usage Contexts & Variants

#### A. Animal Profile Photo

- **Location:** *Add New Animal Form* and *Edit Profile*.
- **Limit:** Single primary image (updating replaces the previous one).
- **Storage Path:** `/farms/{farmer_id}/animals/{animal_id}/photo`,.

#### B. Receipt Scanning (OCR)

- **Location:** *Milk Recording Form* and *Financial Transaction Form*.
- **Specific Behavior:** Includes an overlay with a rectangular guide frame. Tapping capture triggers the **Gemini Vision API** for text extraction (dates, amounts) after local compression,.
- **Storage Path:** `/receipts/farmer_{id}/milk_{record_id}_{timestamp}.jpg`,.

#### C. Evidence & Documentation (Multi-Upload)

- **Location:** *Health Records*, *Dehorning Form*, *Calving Record*.
- **Behavior:** Allows multiple images (max 5-10). Displayed as a horizontal scrollable gallery of thumbnails,.
- **Use Case:** Documenting "Before/After" states of wounds, horn buds, or calf condition,.

### 5. Interaction & Error Handling

- **Permissions:** Requests Camera/Storage permissions on first use. If denied, provides a graceful fallback: *"Camera access needed for scanning. You can enter manually instead."*, followed by revealing manual input fields,.
- **Upload Timeout:** If an upload hangs (common in rural areas), prompts options: *"Keep Trying"*, *"Save Offline"*, or *"Reduce Quality & Retry"*, .
- **Validation:** Restricts file types to JPEG/PNG and enforces a hard limit of **5MB** for original files before compression,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.3, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Photo Upload Button (Multimodal Component)**.

### **I. Component Strategy**

1. **Core Purpose:** A sophisticated composite control designed for image capture, heavy compression, and robust synchronization in low-bandwidth rural environments.
2. **Design Philosophy:** "Capture High, Upload Light" (Client-side optimization).

### **II. Visual Architecture (State-Based)**

3. **Empty State (Default):**
   - **Container:** Large Drop-Zone with **8-12px Rounded Corners**.
   - **Placeholder:** Context-Specific Icon (Light Gray).
     - *Animal:* Species Silhouette (Cow 🐮 / Buffalo 🐃).
     - *Receipt:* Document/Camera Icon.
   - **Label:** "Add Photo" or "Upload Receipt" centered below icon.
4. **Filled State (Image Selected):**
   - **Preview:** Full-width thumbnail (Aspect Ratio 4:3 or 1:1).
   - **Overlay Controls:** Semi-transparent footer with **Change (Pencil)** and **Remove (Trash)** buttons.
5. **Input Triggers:**
   - **Action 1:** 📷 **Capture Photo** (Direct Camera Launch).
   - **Action 2:** 🖼️ **Gallery** (System File Picker).

### **III. Image Processing Pipeline (Client-Side)**

To ensure performance on 2G/3G networks, strict client-side compression is enforced *before* upload.

6. **Step 1: Capture:** User selects Original Image (3-5 MB, \~4000x3000px).
7. **Step 2: Local Processing (200-500ms):**
   - **Resize:** Downscale to max dimension **1024px**.
   - **Compression:** Apply JPEG compression at **70-80% quality**.
   - **Optimization (Receipts):** Convert to Grayscale + Contrast Boost for OCR.
8. **Step 3: Result:** Final file size **150-250 KB** (approx. 95% reduction).

### **IV. Network-Aware Sync Behavior**

9. **Online (WiFi/4G):** Immediate background upload to Firebase Storage with progress bar.
10. **Slow Connection (3G):**
    - **Warning:** "Slow connection detected."
    - **Options:** "Upload Now" or "Save Offline".
11. **Offline/2G:**
    - **Action:** Saves compressed Blob locally to **IndexedDB**.
    - **Queue:** Adds task to background sync manager.
    - **Feedback:** Visual "Pending Sync" badge on thumbnail.

### **V. Usage Contexts & Variants**

12. **Type A: Animal Profile Photo:** \* **Limit:** Single Image (Replacable). \* **Path:** `/farms/{id}/animals/{animal_id}/photo`.
13. **Type B: Receipt Scanning (OCR):**
    - **Feature:** Includes **Gemini Vision API** trigger after local compression to extract text (Dates/Amounts).
    - **Overlay:** Rectangular guide frame on camera view.
14. **Type C: Evidence/Documentation:**
    - **Limit:** Multiple Images (Max 5-10).
    - **Layout:** Horizontal Scrollable Gallery of thumbnails.
    - **Use Case:** Wound healing progress, Dehorning before/after.

### **VI. Interaction & Safety**

15. **Permission Handling:**
    - **Request:** Camera/Storage on first use.
    - **Fallback:** If denied -> "Camera access needed. Enter details manually." (Reveals inputs).
16. **Validation:**
    - **Format:** JPEG/PNG only.
    - **Max Size:** Rejects originals > 5MB *before* compression attempt.
17. **Timeout Logic:** If upload hangs -> Prompt "Save Offline" or "Reduce Quality & Retry".

---

### **Would you like me to...**

Generate the **JavaScript function** utilizing the HTML5 `Canvas` API to perform the client-side resizing and compression (Step 7) efficiently in the browser?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.4, V11.1)** and the **Design System**, the application features three distinct "Calculator" or "Calculation Box" components within the **Milk Recording Form**. These components automate complex math for farmers, ensuring accurate production tracking.

Here are the detailed technical specifications for the **Milk Calculator Box** components:

### 1. Calf Milk Consumption Calculator (Interactive Dialog)

This is the primary calculator tool, accessible via the "🧮 Calculate Based on My Calves" button in the Milk Recording Form. It estimates milk usage based on the age of each calf.

#### A. Component Structure (Modal/Bottom Sheet)

- **Header:**
  - **Title:** "Calf Milk Consumption Calculator".
  - **Subtitle:** "Based on your calves' ages".
  - **Control:** Close button (**X**) in top-right.
- **Summary Header:** Displays calf count (e.g., "Your calves (0-3 months): 2 found"). If zero calves are found, an empty state illustration appears with a link to add animals.
- **Scrollable Content Area:** Contains individual calculation cards for each eligible calf.

#### B. Individual Calf Calculation Card

- **Layout:** Card layout with a light blue (`#F0F9FF`) background.
- **Content Grid:**
  - **Left:** Circular calf photo or icon.
  - **Center:**
    - **Identity:** Name and Tag (Bold, 16px).
    - **Age:** "Age: \[X\] days (during this period)".
    - **Formula Display:** "Daily need: **\[Y\] L/day**" (Blue text).
  - **Right:**
    - **Period Total:** "\[Z\] L" (Daily Need × Days in Period).
    - *Example:* "4.5 L/day × 15 days = 67.5 L".

#### C. Backend Calculation Logic (Age-Based)

The calculator applies specific daily quotas based on the calf's age bracket: | Calf Age Range | Daily Milk Need | Rationale | | :--- | :--- | :--- | | **0–15 days** | **4.5 L/day** | High demand (2.25L per shift × 2). | | **16–30 days** | **4.5 L/day** | Rapid growth phase. | | **31–60 days** | **3.5 L/day** | Starter feed introduced; gradual reduction. | | **61–90 days** | **2.5 L/day** | Weaning phase. | | **91+ days** | **0 L/day** | Weaned; excluded from calculation. |

#### D. Footer & Actions

- **Total Summary:** A prominent highlight box showing "Total Estimated: **120 Liters**".
- **Primary Action:** **\[Use This Amount\]** (Blue) – Auto-fills the form field and closes the dialog.
- **Secondary Action:** **\[Adjust Manually\]** (Gray) – Closes dialog but leaves field editable for manual override,,,.

---

### 2. Home Consumption Calculation Box (Real-Time Display)

This component appears immediately below the "Home Use per Shift" input field to show the math behind the period total.

#### Visual Specifications

- **Container:**
  - **Background:** Light blue tint (`#EFF6FF`).
  - **Border:** 1px solid Primary Blue (`#BFDBFE`).
  - **Radius:** 8px.
  - **Padding:** 12px.
- **Updates:** Real-time (instantly updates as user types in the per-shift field).

#### Content Format

- **Formula Steps (Regular Gray Text):**
  - "Calculation: Per shift: **\[X\]** L"
  - "Shifts per day: 2 (morning + evening)"
  - "Days in period: **15**"
  - "Daily total: \[X\] × 2 = \[Y\] L/day"
- **Final Result (Bold Primary Text):**
  - "Period total: \[Y\] × 15 = **\[Total\] L**"
  - *Example:* "Total for this period: **60 Liters**",.

---

### 3. Auto-Generated Income Display (Calculation Box)

This component is located in the **Financial Information** section of the form. It calculates potential revenue based on the *Milk Sold* amount (not total production).

#### Visual Specifications

- **Container:**
  - **Background:** Light Green (`#F0FDF4`).
  - **Border:** 1px solid Green (`#BBF7D0`).
  - **Radius:** 8px.
  - **Padding:** 16px.

#### Content Layout

- **Line 1 (Reference):** "Milk Sold: **380 L**" (Regular 16px).
- **Line 2 (Input):** "Price per Liter: **₹45.00**" (Input field embedded here).
- **Line 3 (Result):** "Total Revenue: **₹17,100**" (Large Bold Green Text, 20px).
- **Formula Display:** Shows the multiplication logic transparency: "380 L × ₹45 = ₹17,100",.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.4, V11.1)** and the **Design System**, here is the definitive numbered list of specifications for the **Milk Calculator Box** components.

### **I. Calculator 1: Calf Milk Consumption (Interactive Dialog)**

This is the primary automated tool, accessible via the `🧮 Calculate Based on My Calves` button.

1. **Component Structure (Modal/Bottom Sheet):**
   - **Header:** Title ("Calf Milk Consumption Calculator") + Subtitle + Close (X).
   - **State:**
     - *Success:* "Your calves (0-3 months): 2 found".
     - *Empty:* Illustration + Link to "Add Animal".
2. **Individual Calf Card UI:**
   - **Container:** Light Blue Background (`#F0F9FF`) with **8px Radius**.
   - **Grid Layout:**
     - **Left:** Circular Photo/Icon.
     - **Center:** Name (Bold) + Age (e.g., "Age: 45 days").
     - **Formula:** "Daily need: **\[Y\] L/day**" (Primary Blue Text).
     - **Right (Result):** Period Total (e.g., "**67.5 L**").
3. **Backend Calculation Logic (Age-Based Quotas):**

| Calf Age Range | Daily Milk Need | Logic Rationale |
| --- | --- | --- |
| **0–15 days** | **4.5 L/day** | Peak demand (2.25L/shift × 2). |
| **16–30 days** | **4.5 L/day** | Rapid growth phase. |
| **31–60 days** | **3.5 L/day** | Starter feed intro; reduction. |
| **61–90 days** | **2.5 L/day** | Weaning phase. |
| **91+ days** | **0 L/day** | Weaned (Excluded). |

4. **Footer & Actions:**
   - **Total Highlight:** "Total Estimated: **120 Liters**".
   - **Primary Action:** `[Use This Amount]` (Closes modal, auto-fills form).
   - **Secondary Action:** `[Adjust Manually]` (Closes modal, focuses field).

### **II. Calculator 2: Home Consumption Box (Real-Time Display)**

This component appears immediately below the "Home Use per Shift" input field to visualize the multiplication logic.

5. **Visual Specifications:**
   - **Container:** Light Blue Tint (`#EFF6FF`).
   - **Border:** 1px Solid Primary Blue (`#BFDBFE`).
   - **Radius:** **8px**.
   - **Padding:** **12px**.
6. **Content Format (The "Math Explain"):**
   - **Updates:** Real-time (instantly updates on keypress).
   - **Line 1:** "Per shift: **\[Input\]** L".
   - **Line 2:** "Shifts per day: 2 (morning + evening)".
   - **Line 3:** "Days in period: **\[15\]**".
   - **Result (Bold):** "Total for this period: **\[Total\] Liters**".

### **III. Calculator 3: Income Display (Revenue Preview)**

Located in the **Financial Information** section, this box calculates potential revenue based specifically on *Milk Sold*.

7. **Visual Specifications:**
   - **Container:** Light Green Tint (`#F0FDF4`).
   - **Border:** 1px Solid Green (`#BBF7D0`).
   - **Radius:** **8px**.
   - **Padding:** **16px**.
8. **Content Layout:**
   - **Reference Line:** "Milk Sold: **\[X\] L**" (Regular).
   - **Input Line:** "Price per Liter: **₹ \[Input\]**".
   - **Result Line:** "Total Revenue: **₹ \[Result\]**" (Large Bold Green Text, 20px).
   - **Transparency:** Shows formula "380 L × ₹45 = ₹17,100" to prevent confusion.

---

### **Would you like me to...**

Generate the **JavaScript/TypeScript logic functions** for these calculators, including the date-diffing utility to calculate exactly how many days a calf spent in each age bracket during a specific 15-day period?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.5, V8.0)** and the **Design System**, the **Read-Only Calculation Display** is a specialized UI pattern used to present system-derived data that establishes trust through transparency. It is primarily used in the Milk Recording and Financial modules to show users *how* a total was derived from their inputs.

### 1. Component Architecture & Principles

This component is distinct from standard input fields. It is designed to be visually prominent but clearly non-interactive to prevent user frustration.

- **Design Philosophy:** "Show the Math." To build trust in automated calculations (like total milk production or revenue), the system displays the formula steps rather than just the final number.
- **Typography:** Critical numeric data must use `--font-data` **(Monospace/Roboto Mono)** to ensure decimal alignment and readability, as per Design System specifications.
- **Visual Cue:** Uses a **Lock Icon (🔒)** or specific background colors (Light Blue/Green) to indicate the read-only state,.

---

### 2. Variant A: Total Production Display (High Prominence)

This is the central component of the **Milk Allocation System**. It aggregates data from the Milk Sold, Calf Consumption, and Home Consumption inputs.

#### Visual Specifications

- **Container:**
  - **Background:** Gradient from Light Blue (`#E3F2FD`) to White, or solid Light Blue depending on device capability,.
  - **Border:** 2px solid Primary Blue (`#2196F3`),.
  - **Corner Radius:** **12px**.
  - **Elevation:** Subtle shadow (`0 2px 8px rgba(0,0,0,0.1)`).
- **Header:**
  - **Icon:** Chart/Analysis icon (32px).
  - **Title:** "YOUR FARM'S TOTAL PRODUCTION" (Bold, Uppercase, Primary Color).

#### Content Structure

1. **Breakdown Section:** Three lines showing the contribution of each allocation to the total.
   - **Format:** `[Icon] • [Label]: [Amount] L ([Percentage]%)`,.
   - **Color Coding:**
     - **Milk Sold:** Green (`#4CAF50`) - Represents Revenue.
     - **Calf Feed:** Amber (`#FF9800`) - Represents Investment.
     - **Home Use:** Blue (`#2196F3`) - Represents Consumption.
2. **Divider:** 1px gray horizontal line.
3. **Total Display:**
   - **Text:** "TOTAL PRODUCED: **\[Total\]** L" (Extra Large 24px, Dark Gray).
   - **Formula:** Small gray text below: `380 + 120 + 60 = 560 L`.
4. **Status Indicators:**
   - **Lock Icon:** Next to the total with tooltip "Automatically calculated - not editable".
   - **Validation:** Green checkmark icon with text "This is calculated automatically from your inputs".

---

### 3. Variant B: Financial Calculation Box (Revenue)

Used in the Financial Information section to calculate income based on *Milk Sold* (not total production).

#### Visual Specifications

- **Container:**
  - **Background:** Light Green (`#E8F5E9`),.
  - **Border:** 1px solid Green (`#4CAF50`).
  - **Radius:** 8px.
  - **Padding:** 16px.

#### Content Layout

- **Line 1 (Reference):** "Milk Sold: **380 L**" (Regular 16px Gray).
- **Line 2 (Input Context):** "Price per Liter: **₹45.00**" (Input field is embedded here or referenced).
- **Line 3 (Result):** "Total Revenue: **₹17,100**" (Large Bold Green Text, 20px).
- **Formula Transparency:** Displays the multiplication logic: `380 L × ₹45 = ₹17,100`,.

---

### 4. Variant C: Inline Calculation Helper

Used for **Home Consumption** to show the math behind "Per Shift" inputs. It updates instantly as the user types.

- **Container:** Light Blue (`#E3F2FD`) background with 1px Blue (`#2196F3`) border,.
- **Layout:**
  - **Formula Steps (Gray 14px):**
    - "Calculation: Per shift: **\[X\]** L"
    - "Shifts per day: 2"
    - "Days in period: **15**"
    - "Daily total: \[X\] × 2 = \[Y\] L/day"
  - **Final Result (Bold Primary 18px):** "Period total: \[Y\] × 15 = **\[Total\] L**",.

### 5. Variant D: Breeding Date Calculator

Used in Breeding Forms (AI and Heat) to project future dates based on biological rules.

- **Container:** Light Green (`#E8F5E9`) background box below input fields.
- **Content:**
  - **PD Test Due:** "Schedule PD Test on: **\[Date\]**" (Calculated as AI Date + 75 days). Displayed in **Bold Blue**.
  - **Expected Calving:** "If pregnant, calf expected: **\[Date\]**" (AI Date + 280/310 days). Displayed in **Gray** to indicate speculative status,.

### 6. Interaction Behavior

- **Reactivity:** All read-only calculation displays update in **real-time** (milliseconds) via the client-side state management (React Context) as dependent fields are modified. There are no loading spinners for these local calculations.
- **Touch:** Tapping the **Lock Icon** triggers a tooltip explaining why the field is not editable.
- **Error States:** If inputs are missing, the calculation display shows placeholders (e.g., "--") or "0" rather than "NaN" or error codes.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.5, V8.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Read-Only Calculation Display** component.

### **I. Component Strategy**

1. **Core Purpose:** Establishes trust through transparency ("Show the Math").
2. **Interaction:** Strictly **Non-Interactive**. Visually distinct from inputs.
3. **Typography:** Critical numbers use `--font-data` **(Roboto Mono)** for decimal alignment.

### **II. Variant A: Total Production Display (High Prominence)**

This is the central aggregation component of the Milk Allocation System.

4. **Visual Specifications:**
   - **Container:** Gradient Light Blue (`#E3F2FD`) to White.
   - **Border:** **2px Solid Primary Blue** (`#2196F3`).
   - **Radius:** **12px** (Standard Dashboard Card).
   - **Header:** Icon (Chart) + Title ("YOUR FARM'S TOTAL PRODUCTION").
5. **Content Structure:**
   - **Breakdown:** 3 Lines showing contribution:
     - *Green:* Milk Sold (Revenue).
     - *Amber:* Calf Feed (Investment).
     - *Blue:* Home Use (Consumption).
   - **Divider:** 1px Gray line.
   - **Total:** "TOTAL PRODUCED: **\[Total\] L**" (24px Bold).
   - **Formula:** `380 + 120 + 60 = 560 L` (Small Gray).
6. **Trust Indicators:**
   - **Lock Icon (🔒):** Tooltip "Automatically calculated".
   - **Validation:** Green Checkmark "Calculated from inputs".

### **III. Variant B: Financial Calculation Box (Revenue)**

Used to calculate income based *only* on Milk Sold.

7. **Visual Specifications:**
   - **Bg:** Light Green (`#E8F5E9`).
   - **Border:** 1px Solid Green (`#4CAF50`).
   - **Radius:** **8px**.
8. **Content Layout:**
   - **Line 1:** "Milk Sold: **\[X\] L**".
   - **Line 2:** "Price per Liter: **₹ \[Price\]**".
   - **Line 3:** "Total Revenue: **₹ \[Total\]**" (20px Bold Green).
   - **Transparency:** `380 L × ₹45 = ₹17,100`.

### **IV. Variant C: Inline Calculation Helper**

Used for "Home Consumption" to show the multiplication logic.

9. **Visual Specifications:**
   - **Bg:** Light Blue (`#E3F2FD`).
   - **Border:** 1px Blue (`#2196F3`).
10. **Content:**
    - **Step 1:** "Per shift: **\[X\]** L".
    - **Step 2:** "Daily total: \[X\] × 2 = \[Y\] L/day".
    - **Result:** "Period total: \[Y\] × 15 = **\[Total\] L**".

### **V. Variant D: Breeding Date Projector**

Used in AI/Heat forms to project future dates.

11. **Visual Specifications:**
    - **Bg:** Light Green (`#E8F5E9`).
12. **Content:**
    - **PD Due:** "Schedule PD Test on: **\[AI Date + 75d\]**" (Blue).
    - **Calving:** "If pregnant, calf expected: **\[AI Date + 280d\]**" (Gray).

### **VI. Interaction Behavior**

13. **Reactivity:** Updates in **Real-Time** (milliseconds) via React Context (No loading spinners).
14. **Error State:** If inputs are missing, displays placeholders (`--`) or `0` instead of `NaN`.

---

### **Would you like me to...**

Generate the **React/Vue component code** for the `TotalProductionCard` that accepts the three input values as props and renders the live calculation with the correct color coding?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V11.3)**, the **Source Attribution Badge** is a critical UI metadata component designed to establish data provenance. It visually distinguishes between user-entered data (Manual/Voice) and system-generated records (AI/Auto), ensuring transparency and facilitating audit trails within the **Activity Log (Screen 4)** and **Milk Recording** modules.

### 1. Component Architecture

- **Purpose:** To provide immediate visual context regarding the origin of a data entry, enabling farmers to distinguish between their own inputs and system automation.
- **Location:**
  - **Activity Cards:** Positioned at the **bottom-right** of the activity card content area.
  - **Detail Popups:** Displayed prominently in the "Entry Method" field or "Source Attribution" section,.
  - **Milk Forms:** Displayed at the top of the form for imported data (OCR/SMS),.

### 2. Visual Specifications

The badge utilizes a consistent "pill" shape with semantic color coding to ensure scanability.

- **Shape:** Rounded rectangle (pill-shaped).
- **Typography:** **11px** font size, **Uppercase**, Medium weight.
- **Padding:** **4px** vertical, **8px** horizontal.
- **Opacity:** Semi-transparent background (typically 20% opacity of the text color) to maintain hierarchy without dominating the primary content.

### 3. Taxonomy & Color Logic

The system defines four distinct source types, each with specific visual treatments and meanings:

| Badge Label | Visual Style | Definition & Use Case |
| --- | --- | --- |
| **MANUAL** | **Gray** (#9CA3AF) | **Standard User Entry:** Data entered via standard forms (e.g., typing a vaccination record),. |
| **VOICE** | **Blue** (#3B82F6) | **Voice Input:** Data entered using the "Voice Entry" mode or speech-to-text features,. |
| **AI DIAGNOSTIC** | **Purple** (#8B5CF6) | **AI Assisted:** Health records created with AI assistance or image analysis (e.g., symptom diagnosis),. |
| **AUTO-GENERATED** | **Green** (#10B981) | **System Created:** Records created automatically by business logic (e.g., Income transaction generated from a Milk Record, or a Status change triggered by Calving),. |

### 4. Functional Behavior & Logic

#### A. Edit Restrictions (Auto-Generated Records)

Records marked with the **AUTO-GENERATED** badge are subject to strict data integrity rules:

- **Direct Editing Disabled:** Users cannot edit these activities directly from the Activity Log. The "Edit" button is disabled or grayed out,.
- **Source Linking:** These badges are often accompanied by a **"System:"** prefix in the description or a specific "Source Attribution" box in the detail view explaining the origin (e.g., "Automatically created from Milk Record #MR-245"),.
- **Resolution:** To modify an auto-generated record, the user must click **\[View Source Record\]** to edit the parent entry (e.g., the Milk Record), which then cascades updates to the auto-generated transaction,.

#### B. Filtering & Auditing

The Source Attribution Badge is integrated into the **Filter Panel** on the Activity Log screen:

- **Filter Category:** "Entry Source" or "Source Type",.
- **Usage:** Allows farmers or auditors to view specific subsets of data, such as auditing manual entries for errors or tracking the adoption rate of Voice inputs.

### 5. Specialized Implementation: Milk Recording

In the Milk Recording module, specialized variations of this badge indicate data import sources:

- **"Imported from Receipt" (Green):** Indicates data extracted via Camera OCR from a paper slip,.
- **"Imported from SMS" (Blue):** Indicates data parsed from a cooperative text message,.
- **Confidence Indicators:** These badges are often paired with confidence checks (e.g., "Verified ✓" or "Please verify ⚠") to guide user review,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V11.3)** and the **Design System**, here is the definitive numbered list of specifications for the **Source Attribution Badge**.

### **I. Component Strategy**

1. **Core Purpose:** Establishes data provenance by visually distinguishing user inputs (Manual/Voice) from system automation (AI/Auto).
2. **Locations:**
   - **Activity Cards:** Bottom-right corner of the content area.
   - **Detail Popups:** "Entry Method" field.
   - **Milk Forms:** Top banner for imported data (OCR/SMS).

### **II. Visual Specifications**

3. **Shape:** **Pill-shaped** (Rounded Rectangle).
4. **Typography:** **11px** Font Size, **Uppercase**, **Medium Weight**.
5. **Spacing:** **4px** vertical padding, **8px** horizontal padding.
6. **Opacity:** Semi-transparent background (20% opacity of the text color) to ensure hierarchy.

### **III. Taxonomy & Color Logic Matrix**

The system defines four distinct source types with specific semantic colors.

| Badge Label | Visual Style | Definition & Use Case |
| --- | --- | --- |
| **MANUAL** | **Gray** (`#9CA3AF`) | **Standard User Entry:** Typed via form (e.g., Vaccination). |
| **VOICE** | **Blue** (`#3B82F6`) | **Voice Input:** Entered via Speech-to-Text mode. |
| **AI DIAGNOSTIC** | **Purple** (`#8B5CF6`) | **AI Assisted:** Created via AI analysis (e.g., Symptom diagnosis). |
| **AUTO-GENERATED** | **Green** (`#10B981`) | **System Created:** Triggered by logic (e.g., Income created from Milk Record). |

### **IV. Functional Behavior & Integrity**

7. **Edit Restrictions (The "Safety Lock"):**
   - **Constraint:** Records marked **AUTO-GENERATED** cannot be edited directly in the Activity Log.
   - **UI Behavior:** The "Edit" button is disabled/grayed out.
   - **Resolution:** User must click **\[View Source Record\]** to edit the parent entry (e.g., the Milk Record), which cascades the update.
8. **Filtering:**
   - **Activity Log:** Users can filter by "Entry Source" to audit specific data types (e.g., checking only Voice entries for accuracy).

### **V. Specialized Variants: Milk Recording**

In the Milk Module, specific badges indicate import sources:

9. **Imported from Receipt (Green):** Data extracted via Camera OCR.
10. **Imported from SMS (Blue):** Data parsed from Cooperative Text Messages.
11. **Confidence Indicators:** These badges are paired with validation status (e.g., "Verified ✓" vs "Please verify ⚠").

---

### **Would you like me to...**

Generate the **React/Vue functional component** for this Badge, including the `switch` statement that automatically assigns the correct Tailwind CSS color classes based on the `sourceType` prop?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V8.0)** and the **Design System**, the **Search, AI & Utility Components** constitute the interactive layer embedded within the global navigation headers and specific tool overlays. These components allow users to query data, access intelligence, and perform system-wide actions.

### 1. Global Search Architecture

The search system employs a **hybrid client-side architecture** using `MiniSearch` to ensure sub-50ms query times on local data while supporting multimodal input (Voice, QR).

#### A. Search Overlay (Global)

- **Access:** Tapping the **Search Icon (🔍)** in the Global Header opens this full-screen overlay.
- **UI Layout:**
  - **Top Bar:** Large text input field (auto-focused) with a "Back/Close" arrow.
  - **Input Methods:** Three tabbed icons below the input:
    1. **Text (Default):** Standard keyboard entry.
    2. **Voice:** Microphone icon activating Web Speech API.
    3. **Scan:** Camera icon activating QR/Barcode reader for ear tags.
- **Empty State:** Displays **Recent Searches** (last 10) and **Quick Shortcut Chips** (e.g., "Pregnant animals", "Due for vaccination") to guide user discovery,,.
- **Active State:** As the user types (2+ characters), a **Suggestions List** appears instantly, grouping matches by:
  - **Animals:** Name (Tag) format with species icon.
  - **Screens:** "Go to \[Screen Name\]".
  - **Actions:** "Record \[Action\]" shortcuts,.

#### B. Contextual Search Bars

- **Location:** Embedded at the top of specific list views (Animal List, Activity Log).
- **Technical Implementation:** Uses **MiniSearch** (6KB library) with **Phonetic Transliteration**.
  - *Transliteration Logic:* Typing "Ganga" (English) matches "ગંગા" (Gujarati) or "गंगा" (Hindi) records instantly,.
- **Performance:** Optimized for <50ms response time on datasets of 1000+ records,.

### 2. AI Integration Components

These components bridge the user interface with the **Gemini API**, providing context-aware intelligence.

#### A. Context-Aware AI Icon

- **Location:** Fixed in the Global Header (Right section), always visible.
- **Visuals:** **Sparkle (✨)** or **Robot (🤖)** icon depending on theme.
- **Behavior:**
  - **Context Detection:** The icon detects the current screen (e.g., "Animal Profile - Ganga").
  - **Tap Action:** Opens the **AI Chat Interface** with the context already pre-loaded.
  - *Example:* Tapping on Ganga's profile pre-loads the prompt context "Viewing Ganga (GJ-101)" so the user can simply ask "Is she profitable?" without specifying the animal again,,.

#### B. AI Chat Interface (Overlay)

- **Type:** Bottom-sheet or full-screen modal (depending on device size).
- **Header:** Displays the active context (e.g., "Context: Health Records").
- **Content Area:** Scrollable message history with distinct bubbles for User (Right) and AI (Left). Supports rich content cards (charts, lists).
- **Input Area:**
  - **Voice-First:** Large central **Microphone Button** (64px) for one-tap voice interaction.
  - **Text Field:** Standard input for typing.
- **Offline State:** If network is unavailable, the AI icon displays a "Slash" overlay or gray state. Tapping it opens the **Offline Assistant Modal** with rule-based calculators and cached FAQs.

#### C. AI Name Suggestion Button

- **Location:** Inside the **Add New Animal Form**, next to the Name field.
- **Visuals:** "Suggest Name ✨" button.
- **Logic:**
  - **Online:** Queries Gemini for culturally relevant names based on gender, breed, and current festival/season.
  - **Offline:** Falls back to a local `localStorage` bank of 100 names (auto-refreshed every 15 days when online),.

### 3. Utility & Action Components

#### A. Notifications Bell

- **Location:** Global Header (Right section).
- **Visuals:** Bell icon with a red numeric badge indicating the count of **Active Alerts**.
- **Behavior:**
  - **Tap:** Opens the **Notification Panel** (Slide-down) showing a list of active alerts sorted by priority (Red > Orange > Yellow).
  - **Zero State:** If count is 0, the badge is hidden,.

#### B. More Options Menu (Context Menu)

- **Location:** Global Header (Far Right).
- **Icon:** Vertical Ellipsis (**⋮**).
- **Function:** Provides secondary, screen-specific actions that do not fit in the main view.
- **Common Items:**
  - **Export Data:** Triggers PDF/Excel generation.
  - **Select Multiple:** Enters bulk selection mode.
  - **View Archived/Dismissed:** Toggles view to show historical data,.

#### C. Export Dialog

- **Trigger:** Accessed via "Export" in the More Options menu or specific report screens.
- **UI Structure:** Modal dialog with checkbox options.
  - **Format Selection:** PDF, CSV, Excel.
  - **Data Scope:** "Current View", "All Time", "Date Range".
  - **AI Summary (V9.0):** A checkbox option `[ ] Add AI-generated summary`. When checked, the system uses Gemini to generate a text executive summary prepended to the PDF report,.

#### D. Floating Action Button (FAB) - Context Aware

- **Location:** Fixed bottom-right corner (z-index: 1000).
- **Visuals:** Primary color circle (56px) with a white icon.
- **Behavior:**
  - **Dynamic Icon:** Changes based on the active screen (e.g., "+" on Dashboard, "Cow+" on Animal List, "Syringe" on Vaccination List).
  - **Tap:** Executes the primary creation action for that screen (e.g., "Add Animal").
  - **Long Press:** Opens the full **Quick Actions Menu** grid as an override,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V8.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Search, AI & Utility Components**.

### **I. Global Search Architecture (Hybrid)**

1. **Search Strategy:** Hybrid client-side architecture using `MiniSearch` (6KB) for sub-50ms query times and offline capability.
2. **Access:** Tapping the **Search Icon (🔍)** in the Global Header opens the **Full-Screen Search Overlay**.
3. **Search Overlay UI:**
   - **Top Bar:** Auto-focused large text input with Back/Close arrow.
   - **Input Tabs:**
     1. **Text (Default):** Keyboard entry.
     2. **Voice:** Mic icon (Web Speech API).
     3. **Scan:** Camera icon (QR/Barcode for ear tags).
   - **Empty State:** Shows **Recent Searches** (Last 10) + **Quick Shortcut Chips** (e.g., "Pregnant animals").
   - **Active State:** Instant **Suggestions List** (2+ chars) grouped by:
     - **Animals:** Name (Tag) + Species Icon.
     - **Screens:** Navigation shortcuts.
     - **Actions:** "Record \[Action\]" commands.
4. **Contextual Search (Lists):**
   - **Tech:** `MiniSearch` with **Phonetic Transliteration**.
   - **Logic:** Typing "Ganga" (English) matches "ગંગા" (Gujarati) or "गंगा" (Hindi) records instantly.
   - **Performance:** <50ms response on 1000+ records.

### **II. AI Integration Components (Gemini Bridge)**

5. **Context-Aware AI Icon:**
   - **Location:** Fixed in Global Header (Right).
   - **Visual:** **Sparkle (✨)** or Robot (🤖).
   - **Behavior:** Detects active screen context. Tapping opens Chat with context pre-loaded (e.g., `context: { animal_id: "GJ-101" }`).
6. **AI Chat Interface (Overlay):**
   - **Type:** Bottom-sheet or Modal.
   - **Header:** Displays active context (e.g., "Context: Health Records").
   - **Input:** **Voice-First Design** (Large 64px Mic Button) + Text Field.
   - **Offline Fallback:** If offline, AI icon shows "Slash". Tapping opens **Offline Assistant** (Rule-based calculators + Cached FAQs).
7. **AI Name Suggestion Button:**
   - **Location:** Add Animal Form (Name Field).
   - **Logic:**
     - **Online:** Queries Gemini for culturally/seasonally relevant names.
     - **Offline:** Falls back to local `localStorage` bank of 100 names (refreshed every 15 days).

### **III. Utility & Action Components**

8. **Notifications Bell:**
   - **Location:** Global Header.
   - **Visual:** Bell icon + Red Badge (Count of Active Alerts).
   - **Action:** Opens **Notification Panel** (Slide-down) sorted by priority.
9. **More Options Menu (Context Menu):**
   - **Icon:** Vertical Ellipsis (**⋮**).
   - **Function:** Screen-specific secondary actions (Export, Select, Archives).
10. **Export Dialog:**
    - **Trigger:** Via "More Options".
    - **UI:** Checkbox options for Format (PDF/CSV) and Scope (Date Range).
    - **AI Feature:** Checkbox `[ ] Add AI-generated summary` (Prepends Gemini executive summary to PDF).
11. **Context-Aware FAB:**
    - **Location:** Fixed Bottom-Right (Z-Index 1000).
    - **Visual:** 56px Primary Circle.
    - **Behavior:**
      - **Icon:** Dynamic based on screen (e.g., "Cow+" on Animal List).
      - **Tap:** Primary Creation Action.
      - **Long Press:** Opens full **Quick Actions Menu** grid.

---

### **Would you like me to...**

Generate the **MiniSearch configuration code** (JavaScript) that sets up the indexing fields, weights (giving priority to Tag Numbers over Names), and the fuzzy matching parameters for this search component?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, the **Search Overlay** is a high-performance, full-screen utility designed to provide instant access to any record within the application (Animals, Activities, Finance, Alerts) using text, voice, or camera input.

### 1. Component Overview & Activation

- **Access Point:** Activated by tapping the **Search Icon (🔍)** located in the right section of the Global Header on any screen,.
- **Display Mode:** **Full-Screen Takeover**. It replaces the entire current screen content (no backdrop or modal effect) to maximize focus and keyboard space.
- **Transition:** Slide-in animation from the right (mobile) or fade-in (tablet).
- **Offline Capability:** Fully functional offline. It queries local IndexedDB data using the **MiniSearch** engine, ensuring zero latency regardless of network status,.

### 2. UI Layout & Input Section

The top section is fixed and contains the input controls.

- **Search Input Bar:**
  - **Dimensions:** **56px** height with **12px** border radius.
  - **Visuals:** Light gray background (`#F3F4F6`) with a 24px Magnifying Glass icon on the left.
  - **Placeholder:** "Search activities, animals, or details...".
  - **Typography:** Large **18px** font for readability in field conditions.
  - **Behavior:** Auto-focuses the input field and opens the software keyboard immediately upon activation.
- **Close Action:** A "Cancel" button or **X icon** in the top-right corner closes the overlay and returns the user to the previous screen.

### 3. Input Methods (Tabbed Interface)

Located immediately below the input bar are three tabs to switch input modalities.

#### A. Text Search (Default)

- **Function:** Standard keyboard entry supporting Gujarati, Hindi, and English with auto-language detection.
- **Logic:** Debounced entry (waits **300ms** after typing stops) to prevent UI lag. Triggers search after **2+ characters** are entered.

#### B. Voice Search (AI-Powered)

- **Icon:** 🎤 Microphone.
- **Behavior:**
  - Activates **Web Speech API** (Edge ML) for on-device recognition, falling back to Cloud Speech API if available.
  - **Visual Feedback:** Pulsing animation and "Listening..." status text,.
  - **Workflow:** User speaks (e.g., "Show vaccinations for Ganga") -> Text transcription appears in search field -> Search auto-executes.
  - **Error Handling:** "Try again" button if recognition fails.

#### C. QR/Barcode Scanner

- **Icon:** 📷 Camera/QR code.
- **Behavior:**
  - Opens a camera view overlay with a dotted viewfinder box.
  - **Target:** Scans QR codes on animal ear tags or activity receipts.
  - **Result:** Auto-detects code, provides vibration feedback, and executes a search for the decoded tag number.

### 4. Search States & Content

#### A. Empty State (Pre-Search)

Before the user types, the screen displays helpful shortcuts to speed up navigation.

- **Recent Searches:** Lists the last 5–10 search queries stored locally. Tapping one repeats the search instantly. Includes a "Clear All" button.
- **Quick Shortcut Chips:** Tappable pills for common filters, such as `[Pregnant animals]`, `[Due for vaccination]`, or `[High priority alerts]`.
- **Help Text:** Tips at the bottom suggesting: "Tip: Use voice search or QR scanner for faster results".

#### B. Active Search (While Typing)

As the user types, an **Auto-Suggestions** list appears in real-time.

- **Animal Suggestions:** Displays "Name (Tag) - Species" with a small photo/icon (e.g., "🐮 Ganga (GJ-101)").
- **Category Suggestions:** Suggests record types (e.g., "💉 Vaccination - 186 activities").
- **Matching Logic:** Uses **Phonetic Transliteration** so typing "Ganga" in English will find "ગંગા" (Gujarati) records,.

#### C. Results Display

Results are grouped by category headers (e.g., "Animals", "Breeding Records", "Health Records").

- **Relevance Scoring:** Exact matches and keyword proximity appear first.
- **Highlighting:** Matched terms are highlighted in **Yellow (#FEF08A)** within the result cards.
- **Result Cards:** Reuses the standard card designs from the main list views (e.g., Animal Card, Activity Card) for consistency.
- **Empty Results:** If no matches are found, a magnifying glass illustration appears with suggestions to check spelling or try different keywords.

### 5. Technical Performance

- **Search Engine:** Utilizes **MiniSearch** (6KB library) for client-side full-text search.
- **Latency Targets:**
  - Search execution: **<50ms** for local data.
  - Auto-suggestions: **<100ms** response.
  - Results display: **<300ms** total.
- **Indexing:** Indexes Animal Names, Tag Numbers, Breed Names, Record Dates, Transaction Amounts, and Notes.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.5)** and the **Design System**, here is the definitive numbered list of specifications for the **Search Overlay Component**.

### **I. Component Strategy & Architecture**

1. **Core Purpose:** High-performance, full-screen utility providing instant access to any record (Animals, Activities, Alerts) via Text, Voice, or Camera.
2. **Access:** Activated by the **Search Icon (🔍)** in the Global Header.
3. **Display Mode:** **Full-Screen Takeover**. Replaces current screen content (No backdrop/modal effect) for maximum focus.
4. **Transitions:** Slide-in from right (Mobile) / Fade-in (Tablet).
5. **Offline Capability:** 100% functional offline using **MiniSearch** on IndexedDB data.

### **II. UI Layout & Input Section**

6. **Search Input Bar:**
   - **Height:** **56px** (12px Radius).
   - **Visual:** Light Gray (`#F3F4F6`) background.
   - **Icon:** 24px Magnifying Glass (Left).
   - **Typography:** **18px** font for field readability.
   - **Behavior:** **Auto-focus** on open; triggers software keyboard.
7. **Close Action:** "Cancel" text or **X Icon** (Top-Right) to exit.

### **III. Input Methods (Tabbed Interface)**

8. **Tab 1: Text Search (Default)**
   - **Logic:** Debounced entry (**300ms** wait). Triggers after **2+ characters**.
   - **Language:** Auto-detects English/Hindi/Gujarati.
9. **Tab 2: Voice Search (AI-Powered)**
   - **Icon:** 🎤 Microphone.
   - **Tech:** **Web Speech API** (Edge) with Cloud fallback.
   - **Workflow:** Speak -> Transcription fills input -> Auto-Execute.
   - **Feedback:** Pulsing animation + "Listening..." text.
10. **Tab 3: Scan (QR/Barcode)**
    - **Icon:** 📷 Camera.
    - **UI:** Camera overlay with **Dotted Viewfinder Box**.
    - **Target:** Ear Tags or Receipts.
    - **Result:** Vibration feedback -> Auto-search for decoded string.

### **IV. Search States**

11. **State A: Empty (Pre-Search)**
    - **Recent Searches:** List of last 5-10 queries (Stored locally). Includes "Clear All".
    - **Quick Shortcut Chips:** Pills for common filters (e.g., `[Pregnant]`, `[Due for Vax]`).
    - **Help Text:** "Tip: Use voice search for faster results".
12. **State B: Active (Suggestions)**
    - **Trigger:** Typing 2+ characters.
    - **Content:** Real-time list grouping matches by:
      - **Animals:** Name (Tag) + Icon.
      - **Categories:** Record types (e.g., "Vaccination").
    - **Phonetics:** **Transliteration** enabled (e.g., "Ganga" matches "ગંગા").
13. **State C: Results Display**
    - **Grouping:** Headers by category (Animals, Breeding, Health).
    - **Highlighting:** Matched terms highlighted in **Yellow (#FEF08A)**.
    - **Cards:** Reuses standard list card components for consistency.
    - **Empty:** Magnifying glass illustration + Spelling suggestions.

### **V. Technical Performance Specifications**

14. **Engine:** **MiniSearch** (Client-side full-text search).
15. **Latency Targets:**
    - Search Execution: **<50ms** (Local Data).
    - Auto-Suggest: **<100ms**.
    - Results Render: **<300ms**.
16. **Index Scope:** Animal Names, Tags, Breeds, Dates, Amounts, Notes.

---

### **Would you like me to...**

Generate the **React/Vue code** for the `MiniSearch` implementation, including the configuration for **fuzzy matching** and **field weighting** (giving higher priority to Tag Numbers over Notes)?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.3, V9.0)** and the **Design System**, the **AI Chat Interface** is a central feature of the Dairy Sathi application, serving as a multimodal Decision Support System (DSS). It transforms the app from a passive tracking tool into an active intelligent assistant using the Google Gemini API.

### 1. Component Overview & Architecture

- **Route:** `/ai/chat`
- **Designation:** Tab 5 in the Bottom Navigation Bar.
- **Access Points:**
  1. **Bottom Navigation:** Dedicated "AI" tab (Robot/Sparkle icon).
  2. **Global Header:** Context-aware AI icon (✨) present on every screen header.
  3. **Floating Action Button (FAB):** Long-press action on the FAB.
  4. **Voice Command:** "Hey Sathi" wake word (optional/experimental).

### 2. UI Layout & Visual Specifications

The interface follows a standard conversational UI pattern optimized for "Field-First" usage (high readability, large touch targets).

#### A. Header (Fixed)

- **Title:** "AI Assistant" or "Dairy Sathi AI".
- **Subtitle:** Displays the **Current Context** to reassure the user what data the AI sees (e.g., "Context: Viewing Ganga's Profile" or "Context: Health Records").
- **Controls:**
  - **Close (X):** Returns to the previous screen.
  - **Settings (Gear):** Access to AI preferences (Voice language, TTS speed).
  - **Clear (Trash):** Clears current conversation history.

#### B. Main Chat Area (Scrollable)

- **Message Bubbles:**
  - **User (Right):** Blue background, white text.
  - **AI (Left):** White/Gray background, dark text.
  - **System (Center):** Italicized text for context switches (e.g., *Context switched to Financials*).
- **Visual Feedback:**
  - **Thinking:** Animated pulsing dots while processing requests.
  - **Listening:** Waveform visualization during voice input.
- **Citations:** Every factual claim includes a tappable "Source: \[Document/Record\]" link at the bottom of the bubble.

#### C. Input Area (Bottom Fixed)

Designed for multimodal input with a heavy emphasis on voice.

- **Primary Action:** A **64px** diameter circular Microphone button (Primary Color) centered at the bottom. This is larger than standard buttons to encourage voice-first use.
- **Secondary Input:** Text field ("Type or tap mic to speak") to the left of the mic.
- **Attachment Button:** Camera/Gallery icon for uploading images (e.g., for symptom diagnosis).

### 3. Context Awareness & Data Injection (RAG)

The AI is not a generic chatbot; it is grounded in the specific farm's data via a **Retrieval-Augmented Generation (RAG)** system with local context injection.

#### A. Screen-Specific Context

When accessed via the header icon, the AI pre-loads the context of the current screen.

- **Animal Profile:** Context includes age, breeding history, and health status. *Suggested Queries:* "When should I breed Ganga?", "Is she profitable?".
- **Alerts Screen:** Context includes all active notifications. *Suggested Queries:* "Which alerts are most urgent?", "Create a schedule".
- **Financials:** Context includes transaction history. *Suggested Queries:* "Where can I reduce costs?", "Show profitability per animal".

#### B. Local Context Injection (V11.3)

To handle offline-first architecture, the system scans the **IndexedDB Sync Queue** before every query.

- **Mechanism:** It injects pending local changes (not yet synced to cloud) into the prompt.
- **Example:** If a user marks an animal "Sold" offline and immediately asks the AI about it, the AI receives: *"IMPORTANT: Ganga was sold 2 hours ago (offline record)."*
- **User Feedback:** The AI response includes a badge: **"📱 Using latest offline data"**.

#### C. Context Pre-Processing (V11.3)

To conserve token usage (Gemini Free Tier constraints), the app performs local JavaScript aggregation before sending data to the AI.

- Instead of sending 1,000 raw transaction rows, it sends a computed JSON summary (e.g., `total_income: 45000`, `top_expense: "Feed"`). This reduces token count by approximately 97%.

### 4. Features & Capabilities

#### A. Native Multilingual Support (Zero Cost)

The interface bypasses translation APIs. It sends Gujarati/Hindi input directly to Gemini and renders the native language response.

- **Dual Language Display:** Users can enable a setting to show the English translation alongside the regional language response for verification/learning.

#### B. Response Types

The AI can return more than just text:

- **Action Cards:** Pre-filled forms (e.g., "I've prepared a Heat Record for Ganga. Tap to save.").
- **Structured Data:** Tables, charts (rendered via Recharts), and comparison matrices.
- **Quick Reply Chips:** 3-4 suggested follow-up questions appear below AI responses.

#### C. Medical Liability Framework (V11.3)

For health-related queries, the interface enforces strict boundaries:

- **Disclaimer:** All health responses begin with a mandatory disclaimer.
- **Content Filtering:** The system blocks phrases like "diagnosed with" or "prescription."
- **Escalation:** If severe symptoms are detected (e.g., high fever), the AI overrides the response with a **"🚨 URGENT: Contact Veterinarian"** card.

### 5. Offline Behavior & Fallbacks

Since the Gemini API requires an internet connection, the Chat Interface adapts to offline conditions using an **Honest UX** approach.

- **Visual State:** The AI icon turns gray with a slash or clock overlay.
- **Offline Assistant Modal:** Tapping the offline AI icon opens a modal offering:
  1. **Static FAQs:** 20-30 pre-answered questions (e.g., "Vaccination schedule").
  2. **Rule-Based Calculators:** Feed requirements, breeding windows.
  3. **Knowledge Base Search:** Search through cached Ethno-Veterinary Protocols.
- **Voice Input:** The microphone button is disabled/crossed out offline because browser-based ASR is unreliable for regional languages. The app explicitly prompts users to type or wait for a connection.

### 6. Queue & Quota Management

To stay within the Gemini Free Tier (1,500 requests/day), the interface manages a priority queue:

- **Critical Health:** Processed immediately (Reserved Pool).
- **Low Priority (e.g., Names):** If the queue is full, the user is offered a **"Process Overnight"** option. The request is queued and the result is delivered as a notification the next morning.
- **Visual Queue:** If a wait exists (>10s), a progress bar appears: *"You're #4 in queue - estimated 45 seconds"*.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.3, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **AI Chat Interface (Multimodal DSS)**.

### **I. Component Architecture**

1. **Route:** `/ai/chat`.
2. **Designation:** Tab 5 (Bottom Navigation).
3. **Access Points:**
   - **Global Nav:** Dedicated "AI" tab.
   - **Header Icon:** Context-aware Sparkle (✨) on every screen.
   - **FAB:** Long-press action.
   - **Voice:** "Hey Sathi" wake word (Experimental).

### **II. UI Layout & Visual Specifications**

4. **Fixed Header:**
   - **Title:** "Dairy Sathi AI".
   - **Subtitle:** Displays **Current Context** (e.g., "Context: Viewing Ganga's Profile").
   - **Controls:** Close (X), Settings (Gear), Clear History (Trash).
5. **Scrollable Chat Area:**
   - **User Bubble:** Blue Bg / White Text (Right Aligned).
   - **AI Bubble:** White Bg / Dark Text (Left Aligned).
   - **System Bubble:** Italicized Center Text (e.g., *Context switched to Financials*).
   - **Feedback:** Pulsing Dots (Thinking) / Waveform (Listening).
   - **Citations:** Tappable "Source: \[Record ID\]" links on factual claims.
6. **Fixed Input Area (Voice-First):**
   - **Primary Action:** **64px Circular Microphone Button** (Primary Color) centered.
   - **Secondary:** Text Input Field (Left).
   - **Attachment:** Camera/Gallery Icon (Right) for symptom analysis.

### **III. Context Awareness (The RAG Engine)**

7. **Screen-Specific Injection:**
   - **Logic:** Pre-loads prompts based on entry point (e.g., entering from "Alerts" injects pending notifications).
8. **Local Context Injection (V11.3):**
   - **Mechanism:** Scans **IndexedDB Sync Queue** before every query.
   - **Purpose:** Injects offline changes not yet in the cloud (e.g., "Ganga sold 2h ago").
   - **Badge:** AI output shows **"📱 Using latest offline data"**.
9. **Token Optimization (Pre-Processing):**
   - **Logic:** Aggregates raw rows into computed JSON summaries (e.g., `total_income: 45000`) via local JavaScript *before* sending to Gemini, reducing token usage by \~97%.

### **IV. Functional Capabilities**

10. **Native Multilingual:**
    - **Process:** Bypasses translation APIs; sends raw Gujarati/Hindi audio/text to Gemini.
    - **Display:** Option for **Dual Language Display** (English translation alongside regional text).
11. **Response Types:**
    - **Action Cards:** Pre-filled UI widgets (e.g., "Tap to save Heat Record").
    - **Rich Data:** Charts (Recharts) and Comparison Tables.
    - **Quick Replies:** 3-4 suggested follow-up chips.
12. **Medical Liability (Safety Framework):**
    - **Disclaimer:** Mandatory prefix on health queries.
    - **Blocklist:** Blocks "diagnose", "prescription".
    - **Escalation:** Overrides response with **"🚨 URGENT: Contact Vet"** if severe symptoms are parsed.

### **V. Offline Strategy (Honest UX)**

13. **Visual State:** Icon turns Gray with Slash overlay.
14. **Offline Assistant Modal:**
    - **Fallback:** Opens a menu offering:
      - 20-30 Cached FAQs.
      - Rule-Based Calculators (Feed/Breeding).
      - Ethno-Veterinary Knowledge Base Search.
15. **Voice Input:** **Disabled**. Explicitly prompts user to type to avoid unreliable on-device ASR.

### **VI. Quota Management**

16. **Priority Queue:**
    - **High:** Critical Health (Immediate).
    - **Low:** Naming/General (Deferrable).
17. **Overnight Processing:** If Free Tier (1,500 req/day) is hit, offers **"Process Overnight"**—request is queued and result delivered as a morning notification.

---

### **Would you like me to...**

Generate the **Prompt Engineering Template** used for the "Animal Profile" context, showing exactly how the JSON summary and user query are combined before being sent to the API?

**User**: Based on the **Comprehensive Handoff Documents (V11.3, V11.4.6)** and the **Design System**, the **Offline Assistant Modal** is a specialized fallback interface designed to maintain user engagement and utility when the AI (Gemini API) is unreachable due to lack of internet connectivity. It implements the "Honest UX" philosophy by clearly stating limitations while offering robust local alternatives.

### 1. Component Overview & Trigger

- **Purpose:** To provide immediate, rule-based assistance and static knowledge retrieval when the dynamic AI chat is unavailable.
- **Trigger Condition:** Tapping the **AI Icon** in the header when the device is offline.
- **AI Icon State (Offline):**
  - **Visual:** Grey robot icon (`#9E9E9E`) with a slash overlay or greyed-out appearance.
  - **Tooltip:** "AI unavailable offline - Quick answers available".
- **Transition Animation:** The modal slides up from the bottom (400ms ease-out) while the background fades to a semi-transparent grey (`#00000020`) with a subtle diagonal stripes pattern.

### 2. UI Layout & Structure

The modal allows access to four distinct quick-access sections without requiring network calls.

#### A. Header

- **Title:** "📚 Offline Quick Help".
- **Subtext:** "AI unavailable without internet. Here's what we can help with:".

#### B. Functional Sections

The content is organized into four offline-capable tools:

1. **Common Questions (Static FAQs):**
   - Access to 20–30 pre-answered, high-frequency questions stored locally.
   - *Examples:* "When should I breed after calving?", "What vaccines are mandatory?", "How much milk withdrawal for deworming?".
2. **Rule-Based Calculators:**
   - JavaScript-based logic that executes instantly without AI interpretation.
   - *Tools Included:* Feed requirement calculator, Breeding window calculator, Dry period calculator, Profit/loss estimator.
3. **Knowledge Base Search:**
   - Allows searching through cached Ethno-Veterinary Practices (EVP) protocols and symptom guides.
   - *Technology:* Uses **MiniSearch** for local keyword matching against IndexedDB content.
4. **Limited Typing Alternative:**
   - **Input:** "Type Your Question" button.
   - **Behavior:** As the user types, the system auto-suggests matches from the local FAQ and Knowledge Base. It does not attempt to generate new text.

#### C. Footer & Actions

- **Primary Action:** **\[Got It\]** button to dismiss the modal.
- **Secondary Action:** **\[Remind Me When Online\]**. If selected, the system queues a notification to alert the user when connectivity is restored and full AI capabilities are back online.
- **Status Indicator:** Bottom text displays "Connect to internet for AI insights" with a WiFi icon.

### 3. Technical Implementation & Data Strategy

To ensure this modal functions immediately upon going offline, the system employs a **Smart Pre-Loading** strategy.

- **Caching Mechanism:** When the device is online, the app downloads the top 50 FAQs, EVP protocols, and calculator logic.
- **Storage:** Content is cached in **IndexedDB**.
- **Update Frequency:** The cache is refreshed weekly when an internet connection is available.
- **Size Impact:** Approximately 2–3 MB total storage footprint.

### 4. User Experience Philosophy

This component replaces the standard "Network Error" or infinite loading spinner with valuable tools. It explicitly differentiates between "AI Generation" (unavailable) and "Static Knowledge" (available), preventing user frustration by setting clear expectations.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.3, V11.4.6)** and the **Design System**, here is the definitive numbered list of specifications for the **Offline Assistant Modal** component.

### **I. Component Strategy & Trigger**

1. **Core Purpose:** Provides rule-based assistance and static knowledge retrieval when the AI (Gemini) is unreachable.
2. **Philosophy:** "Honest UX" – clearly states limitations while offering robust local alternatives.
3. **Trigger:** Tapping the **AI Icon** in the header when the device is offline.
4. **Icon State (Offline):**
   - **Visual:** Grey Robot (`#9E9E9E`) with Slash overlay.
   - **Tooltip:** "AI unavailable offline - Quick answers available".
5. **Transition:** Slide-up Bottom Sheet (400ms ease-out) with a semi-transparent gray backdrop (optionally with subtle diagonal stripes).

### **II. UI Layout & Structure**

6. **Header:**
   - **Title:** "📚 Offline Quick Help".
   - **Subtext:** "AI unavailable without internet. Here's what we can help with:".
7. **Functional Sections (The 4 Tools):**
   - **Tool 1: Common Questions (FAQs):** Access to 20–30 high-frequency, pre-cached Q&As (e.g., "Vaccination Schedule").
   - **Tool 2: Rule-Based Calculators:** JavaScript logic for Feed, Breeding Windows, Dry Period, and Profit Estimators.
   - **Tool 3: Knowledge Base Search:** Local search via **MiniSearch** through cached Ethno-Veterinary Practices (EVP).
   - **Tool 4: Limited Typing:** User types -> System auto-suggests matches from local FAQ/Knowledge Base (No generation).
8. **Footer & Actions:**
   - **Primary:** `[Got It]` (Dismiss).
   - **Secondary:** `[Remind Me When Online]` (Queues a notification for when connection returns).
   - **Status:** "Connect to internet for AI insights" + WiFi Icon.

### **III. Technical Implementation (Smart Pre-Loading)**

9. **Caching Strategy:**
   - **Content:** Top 50 FAQs, EVP Protocols, Calculator Logic.
   - **Storage:** **IndexedDB**.
   - **Refresh Policy:** Weekly background update when online.
10. **Performance:** Zero-latency access; \~2–3 MB total storage footprint.

### **IV. UX Philosophy**

11. **Error Handling:** Replaces the generic "Network Error" spinner with actionable tools.
12. **Expectation Management:** Explicitly differentiates "AI Generation" (Unavailable) from "Static Knowledge" (Available).

---

### **Would you like me to...**

Generate the **JSON structure** for the cached FAQ/Knowledge Base, showing how tags and keywords are structured to enable the `MiniSearch` functionality offline?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V8.0, V9.0, V11.4.6)**, the **Voice Input** interface operates through a clearly defined state machine to provide immediate visual feedback during interaction. This system is critical for the "Field-First" design, enabling hands-free operation for farmers.

### 1. Core Voice Input States

The system defines four primary states for voice interaction components (Search Bar, AI Chat, Form Inputs):

#### A. Inactive State (Idle)

- **Visual:** A standard microphone icon.
- **Color:** Primary Blue (or Gray in input fields).
- **Action:** Tapping initiates the listening sequence.
- **Context:** In the AI Chat interface, this is a large **64px** circular button at the bottom center. In search bars or form fields, it is a standard **24px** icon.

#### B. Listening State (Active)

- **Visual:** The microphone icon transforms or is overlaid with a **pulsing animation**.
- **Color:** Changes to **Red** (in AI Chat) or maintains Primary Blue with a glowing ring (in Forms/Search) to indicate "recording."
- **Feedback:**
  - **Waveform:** A dynamic waveform visualization appears to show audio input levels.
  - **Text Label:** Displays "Listening..." next to the icon.
  - **Controls:** A "Tap to stop" button becomes visible to manually end input.

#### C. Processing State

- **Visual:** The microphone icon is replaced by a **spinning loader** or indeterminate progress bar.
- **Text Label:** Updates to "Processing..." or "Analyzing..." depending on context.
- **Duration:** Typically short, but handles network latency for cloud-based recognition (Gemini/Google Cloud Speech).

#### D. Transcription Display (Review)

- **Visual:** The recognized text appears immediately in the associated input field.
- **Action:** The user is presented with the transcribed text in an editable state.
- **Validation:** A prominent warning or visual cue (e.g., "Verify accuracy") encourages the farmer to check the text before saving, mitigating errors from dialect or background noise.

### 2. Specialized States

#### Offline/Unavailable State ("Honest UX")

To prevent user frustration in low-connectivity areas, the system detects offline status and updates the voice interface accordingly:

- **Visual:** The microphone icon is **grayed out** or displayed with a **diagonal slash**.
- **Interaction:** Tapping the disabled icon triggers a modal explaining that voice input requires an internet connection for regional languages (Gujarati/Hindi), offering a "Type Instead" option. This avoids the "infinite spinner" error pattern.

#### Fallback/Low Confidence State

If the system detects low confidence in the speech recognition (e.g., <70% accuracy):

- **Visual:** A prompt appears asking for clarification.
- **Action:** The interface suggests multimodal alternatives: "I didn't catch that. Upload a photo or select an option?"

### 3. Usage Contexts

- **AI Chat Interface:** Uses a "Push-to-Talk" model by default (hold to speak), with an optional "Wake Word" ("Hey Sathi") and "Continuous Listening" toggle in settings.
- **Search Overlay:** Activates immediately upon tapping the Voice tab. Displays "Listening..." with a pulsing indicator.
- **Data Entry Forms:** Integrated directly into text fields (e.g., Notes, Remarks). Tapping the inline mic icon fills that specific field.

### Sources

,,,,,

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V8.0, V9.0, V11.4.6)**, here is the definitive numbered list of specifications for the **Voice Input States**.

### **I. Component Strategy**

1. **Core Purpose:** Enables hands-free operation in "Field-First" environments.
2. **Design Philosophy:** Immediate visual feedback to confirm system status in noisy outdoor settings.

### **II. Primary State Machine**

3. **State A: Inactive (Idle)**
   - **Visual:** Standard Microphone Icon.
   - **Color:** Primary Blue (Chat/Global) or Gray (Input Fields).
   - **Context:**
     - *AI Chat:* Large **64px** Circular Button (Bottom Center).
     - *Forms/Search:* Standard **24px** Inline Icon.
4. **State B: Listening (Active)**
   - **Visual:** Icon transforms/overlays with **Pulsing Animation**.
   - **Color:**
     - *AI Chat:* Changes to **Red** (Recording).
     - *Forms:* Primary Blue with **Glowing Ring**.
   - **Feedback:**
     - **Waveform:** Dynamic bars showing audio levels.
     - **Label:** "Listening..." text.
     - **Control:** "Tap to Stop" button appears.
5. **State C: Processing**
   - **Visual:** Icon replaced by **Spinning Loader** (Indeterminate).
   - **Label:** Updates to "Processing..." or "Analyzing...".
   - **Duration:** Handles network latency for Cloud Speech API.
6. **State D: Transcription (Review)**
   - **Action:** Transcribed text instantly fills the associated field.
   - **Validation:** Field focuses for immediate review.
   - **Cue:** Visual prompt (e.g., "Verify accuracy") encourages checking for dialect errors.

### **III. Specialized States**

7. **Offline State ("Honest UX"):**
   - **Visual:** Icon is **Grayed Out** or has a **Slash Overlay**.
   - **Interaction:** Tapping triggers a modal/toast: "Voice unavailable offline. Please type."
   - **Reasoning:** Prevents frustration from unreliable on-device recognition for regional languages.
8. **Low Confidence State (<70%):**
   - **Visual:** Warning Prompt.
   - **Action:** Suggests multimodal fallback: "I didn't catch that. Upload a photo or select an option?"

### **IV. Usage Contexts**

9. **AI Chat Interface:**
   - **Mode:** Default is **Push-to-Talk** (Hold to speak).
   - **Settings:** Optional "Wake Word" ("Hey Sathi") toggle.
10. **Search Overlay:**
    - **Trigger:** Tapping "Voice" tab.
    - **Behavior:** Auto-starts listening; auto-submits on silence.
11. **Data Entry Forms:**
    - **Trigger:** Inline Mic Icon inside text fields (Notes, Remarks).
    - **Behavior:** Fills *only* that specific field.

---

### **Would you like me to...**

Generate the **React Hook (**`useSpeechRecognition`**)** that manages these 4 states, including the logic to fallback to the "Offline State" if `navigator.onLine` is false?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V8.0)**, the **Filter Panel** is a complex, high-utility component that allows users to refine large datasets (Animals, Activities, Alerts, Transactions). It utilizes a "Slide-over" interaction model on mobile to maximize vertical space.

### 1. Component Architecture & UI Layout

The Filter Panel is designed as a **contained system** with a fixed header and footer, and a scrollable content area using accordion-style sections.

#### A. Container Specifications

- **Mobile (<640px):** Slide-in panel from the right edge, taking up 90-100% of screen width.
- **Tablet/Desktop (>640px):** Centered Modal Overlay (fixed width \~400px),.
- **Background:** White (`#FFFFFF`).
- **Animation:** Smooth slide-in (300ms ease-out).

#### B. Fixed Header

- **Title:** e.g., "Filter Activities" or "Filter Animals" (18px Bold).
- **Subtitle:** "Select one or more filters" (14px Gray).
- **Close Action:** 'X' icon in the top-right corner.
- **Status:** Displays dynamic count of currently active filters (e.g., "(3 active)"),.

#### C. Fixed Footer (Action Area)

Always visible to ensure the user can execute actions without scrolling to the bottom.

- **Background:** Light Gray (`#F3F4F6`) with a 1px top border.
- **Layout:** Two buttons side-by-side.
  - **Clear All (Left, 48%):** Secondary outline style. Removes all selected criteria instantly.
  - **Apply Filters (Right, 48%):** Primary solid Blue (`#3B82F6`).
- **Real-Time Preview:** The "Apply" button text updates dynamically to show the result count (e.g., **"Will show approx 8 alerts"**) *before* the user applies the filter, helping them understand the impact of their selection,,.

### 2. Filter Control Types

The content area contains collapsible sections (accordions). Within these sections, specific control types are used based on the data.

#### A. Multi-Select Checkboxes

Used for categorical data where "OR" logic applies (e.g., showing Cows OR Buffaloes).

- **Visual:** Standard checkbox with label and count.
- **Quick Actions:** "Select All" and "Deselect All" text links at the top of the section.
- **Usage:** Activity Type, Alert Type, Species, Breed,.

#### B. Radio Buttons (Single Select)

Used for mutually exclusive states.

- **Usage:** Status (Active vs. Archived), Sort Order (Date Newest vs. Oldest).
- **Behavior:** Selecting one option automatically deselects others in the group,.

#### C. Date Range Picker

- **Presets (Radio):** "Today", "Yesterday", "This Week", "Last 30 Days".
- **Custom Range:** Selecting "Custom" reveals two date pickers (From/To).
- **Validation:** Prevents "From" date being after "To" date,.

#### D. Searchable Dropdown (Animal Selection)

- **Behavior:** Tapping the section expands a search field.
- **Logic:** Uses `MiniSearch` to filter the animal list in real-time.
- **Display:** Selected animal is shown with a thumbnail and a "Clear" (X) button when the section is collapsed,.

#### E. Dual-Handle Sliders (Range)

Used for continuous numerical values.

- **Usage:**
  - **Cost Range:** ₹0 - ₹5,000 (Financial & Activity filters),.
  - **Age Range:** 0 months - 25 years (Animal List),.
  - **Days in Milk (DIM):** 0 - 600 days.
- **Visual:** Track shows selected range in primary color; handles are 44x44px touch targets,.

### 3. Context-Specific Implementations

#### A. Animal List Filters

- **Status:** Active (Default), Sold, Deceased, Transferred.
- **Production Stage:** Pregnant, Milking, Dry, Open, Barren (Multi-select allowed).
- **Alert Status:** "Has Alerts", "No Alerts", "Urgent Only".
- **Breed:** Dynamic list based on selected Species,.

#### B. Activity Log Filters (V9.0 Enhanced)

- **Source Type:** New in V9.0. Filters by **Manual Entry**, **Voice Entry**, **AI-Generated**, or **Auto-Generated**. Essential for data auditing,.
- **Activity Type:** 13 categories (Heat, AI, Calving, Vaccination, etc.).
- **Text Search:** "Search within results" field to filter notes/descriptions,.

#### C. Alert Filters

- **Priority:** Red (Overdue), Orange (Due Today), Yellow (Upcoming).
- **Alert Type:** 14 specific types (e.g., Vaccination Due, Heat Expected).
- **Cost Estimate:** Filters alerts by projected expense (e.g., "Show alerts costing > ₹500"),.

#### D. Financial Filters

- **Transaction Type:** Income, Expense, Debt/Loan.
- **Category:** Hierarchical tree selector (e.g., Feed > Green Fodder).
- **Payment Status:** Completed vs. Pending,.

### 4. Post-Application Behavior

Once the "Apply" button is tapped:

1. **Panel Closes:** The overlay disappears.
2. **Active Chips:** A horizontal row of **Filter Chips** appears on the main screen below the header (e.g., `[Status: Pregnant] X`, `[Species: Cow] X`).
3. **List Updates:** The main list refreshes.
4. **Persistence:** Filters persist in `sessionStorage` during navigation but are cleared if the user closes the app (unless saved as a "Default View" in Settings),.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V8.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Filter Panel** component.

### **I. Component Architecture & Layout**

1. **Container Strategy:**
   - **Mobile (<640px):** **Slide-Over Panel** entering from the right (300ms ease-out). Occupies 90-100% width.
   - **Tablet/Desktop:** **Centered Modal** overlay (\~400px fixed width).
   - **Background:** White (`#FFFFFF`).
2. **Fixed Header:**
   - **Elements:** Title ("Filter \[Context\]"), Subtitle ("Select criteria"), Close (X) Icon.
   - **Status:** Displays dynamic **Active Filter Count** (e.g., "(3 active)").
3. **Fixed Footer (Action Area):**
   - **Design:** Light Gray (`#F3F4F6`) background, fixed at bottom.
   - **Buttons:**
     - **Clear All (Left):** Secondary Outline. Resets state instantly.
     - **Apply Filters (Right):** Primary Blue (`#3B82F6`).
   - **Real-Time Preview:** The "Apply" button text updates *dynamically* to predict results before clicking (e.g., **"Show \~8 Results"**).

### **II. Filter Control Types (The Toolkit)**

4. **Multi-Select Checkboxes:**
   - **Logic:** "OR" logic (e.g., Cow OR Buffalo).
   - **Features:** Includes "Select All" / "Deselect All" shortcuts.
5. **Radio Buttons:**
   - **Logic:** Mutually Exclusive (e.g., Sort: Newest vs. Oldest).
6. **Date Range Picker:**
   - **Presets:** "Today", "Yesterday", "This Week", "Last 30 Days".
   - **Custom:** Selecting "Custom" reveals "From" and "To" date inputs.
7. **Searchable Dropdown (Entities):**
   - **Usage:** Selecting specific Animals.
   - **Tech:** Uses `MiniSearch` for real-time local filtering.
8. **Dual-Handle Sliders (Ranges):**
   - **Usage:** Cost (₹0-5k), Age, Days in Milk (DIM).
   - **Interaction:** Handles have **44x44px** touch targets.

### **III. Context-Specific Configuration**

9. **Context A: Animal List Filters:**
   - **Status:** Active, Sold, Died.
   - **Stage:** Pregnant, Milking, Dry (Multi-select).
   - **Alerts:** "Has Alerts", "Urgent Only".
   - **Breed:** Dynamic list dependent on Species selection.
10. **Context B: Activity Log Filters (V9.0):**
    - **Source Type:** Manual, Voice, AI-Generated, Auto-Generated (Critical for auditing).
    - **Type:** 13 Categories (Heat, AI, Vax, etc.).
    - **Text:** "Search within notes" field.
11. **Context C: Alert Filters:**
    - **Priority:** Red, Orange, Yellow.
    - **Cost:** "Show alerts costing > ₹500".
12. **Context D: Financial Filters:**
    - **Hierarchy:** Transaction Category Tree (Feed > Green Fodder).
    - **Payment:** Completed vs. Pending.

### **IV. Post-Application Behavior**

13. **Execution Flow:**
    - Panel Closes.
    - **Filter Chips** appear on the main screen header (e.g., `[Status: Pregnant] X`).
    - List Refreshes.
14. **Persistence:**
    - State saved in `sessionStorage` (Persists during navigation, clears on app close).

---

### **Would you like me to...**

Generate the **React functional component** for this Filter Panel, including the state management logic that calculates the "Real-Time Preview" count without actually committing the filters to the main list?

**User**:

### 1. Component Overview

The **Sort Dropdown** is a standardized UI control used to order list-based content throughout the application. It is typically accessed via a dedicated "Sort" button located in the header or control row of list screens.

- **Trigger Element:** A button labeled with the current sort method (e.g., "Sort: Date") accompanied by a **Sort Icon (↑↓)** representing up/down arrows,.
- **Menu Visuals:**
  - **Container:** White background with rounded corners (**8px radius**) and elevation/shadow for depth.
  - **Width:** Maximum width of **280px**.
  - **Position:** Appears immediately below the trigger button.

### 2. Interaction Design

The component uses a **Radio Button** selection model, ensuring only one sort order is active at a time,.

- **Selection:** Tapping an option selects it via a radio button and displays a **Checkmark (✓)** next to the active choice,.
- **Behavior:** Selecting an option applies the sort immediately and closes the dropdown menu.
- **Feedback:** Visual highlight on hover or press to confirm interactability.
- **Default State:** Resets to the specific screen's default (usually "Date Newest" or "Priority") if filters are cleared.

### 3. Context-Specific Configurations

The sorting logic changes based on the data being viewed. Below are the specifications for the major list views:

#### A. Animal List Screen

The default sort prioritizes animal health and task urgency over alphabetical order.

1. **Status (Default):** Sorts by Alert Priority: Red (Urgent) → Yellow (Upcoming) → Green (Healthy) → Gray (Archived).
2. **Name A-Z / Z-A:** Alphabetical order by animal name; uses Tag Number as a secondary sort if names are identical.
3. **Tag Number:** Alphanumeric ascending order (e.g., GJ-001, GJ-002).
4. **Date Added (Newest/Oldest):** Based on the `created_at` timestamp.
5. **Age (Youngest/Oldest):** Calculated from Date of Birth.
6. **Last Activity (Recent):** Sorts by the most recent record entry timestamp.

#### B. Activity Log (All Activities)

Enhanced in V9.0 to include financial sorting.

1. **Date (Newest First) \[Default\]:** Icon: 📅 with down arrow. Shows the most recent activities at the top.
2. **Date (Oldest First):** Icon: 📅 with up arrow. Used for historical review.
3. **Animal Name (A-Z / Z-A):** Groups activities by animal for focused review,.
4. **Activity Type:** Groups same activity types together (e.g., all Vaccinations together).
5. **Cost (Highest/Lowest First):** **(New in V9.0)** Identifies the most expensive operations or revenue events.

#### C. Alerts Screen

Prioritizes urgency to guide the farmer's daily workflow.

1. **Priority (Most Urgent First) \[Default\]:** Icon: 🔴. Sorts Red → Orange → Yellow. Secondary sort by Date.
2. **Date (Soonest First):** Ignores priority color and sorts strictly by due date (handling negative "overdue" days first).
3. **Date (Latest First):** Planning-oriented view.
4. **Animal Name (A-Z / Z-A):** Alphabetical sorting.
5. **Alert Type:** Groups similar alerts (e.g., all Vaccination alerts together).
6. **Cost (Highest/Lowest):** Sorts based on the `cost_estimate` field,.

#### D. Financial Transactions

1. **Date:** Latest First (Default) vs. Oldest First.
2. **Amount:** Highest First vs. Lowest First.
3. **Category:** Alphabetical sorting.
4. **Type:** Groups Income vs. Expense.

### 4. Persistence

The system remembers the user's preferred sort order to maintain context during navigation.

- **Session Storage:** The selected sort option is saved in session storage. It persists when navigating away from the list (e.g., to a profile) and returning.
- **User Preferences:** The sort preference can also be saved to the `user_preferences` table under the `sort_preference` field for long-term persistence across devices.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V8.0, V9.0, V11.4.6)**, here is the definitive numbered list of specifications for the **Sort Dropdown** component.

### **I. Component Strategy & Visuals**

1. **Trigger Element:**
   - **Label:** "Sort: \[Current Method\]" (e.g., "Sort: Date").
   - **Icon:** **Sort Icon (↑↓)** indicating direction.
2. **Menu Container:**
   - **Background:** White (`#FFFFFF`).
   - **Radius:** **8px** Rounded Corners.
   - **Dimensions:** Maximum width **280px**.
   - **Elevation:** Drop shadow for depth; positioned immediately below the trigger.

### **II. Interaction Design**

3. **Selection Model:** **Radio Button** logic (Single Active State).
4. **Visual Feedback:**
   - **Active State:** Marked with a **Checkmark (✓)**.
   - **Hover/Press:** Visual highlight to confirm interactability.
5. **Behavior:** Tapping an option applies the sort **immediately** and closes the menu.
6. **Persistence:**
   - **Short-Term:** Saved in `sessionStorage` (persists during navigation to/from details).
   - **Long-Term:** Saved in `user_preferences` table (`sort_preference` field) across devices.

### **III. Context-Specific Configurations**

**A. Animal List Screen** 7.  **Status (Default):** Priority Sort (Red Urgent → Yellow Upcoming → Green Healthy → Gray Archived). 8.  **Name (A-Z / Z-A):** Alphabetical. Secondary sort by Tag Number. 9.  **Tag Number:** Alphanumeric Ascending (e.g., GJ-001). 10. **Date Added:** Newest vs. Oldest (`created_at`). 11. **Age:** Youngest vs. Oldest (Calculated from DOB). 12. **Last Activity:** Most recent record timestamp.

**B. Activity Log (Enhanced V9.0)**

13. **Date (Newest):** \[Default\] Icon 📅↓.
14. **Date (Oldest):** Icon 📅↑ (Historical review).
15. **Animal Name:** Groups activities by animal.
16. **Activity Type:** Groups same types (e.g., all Vaccinations).
17. **Cost (High/Low):** **(New in V9.0)** Sorts by expense/revenue amount.

**C. Alerts Screen (Workflow Guided)** 18. **Priority (Default):** 🔴 Urgent First (Red → Orange → Yellow). 19. **Date (Soonest):** Strict date sort (Overdue negative days first). 20. **Date (Latest):** Future planning view. 21. **Alert Type:** Groups similar tasks. 22. **Cost:** Based on `cost_estimate`.

**D. Financial Transactions** 23. **Date:** Latest vs. Oldest. 24. **Amount:** Highest vs. Lowest. 25. **Category:** Alphabetical. 26. **Type:** Groups Income vs. Expense.

---

### **Would you like me to...**

Generate the **JavaScript/TypeScript sorting functions** for the "Animal List" context, specifically the logic that handles the multi-level "Status" sort (Red > Orange > Yellow > Green)?

**User**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V8.0)**, the following technical specification details the **UX Patterns & Behaviors** for the Dairy Sathi application. These patterns adhere to a "Field-First" design philosophy, optimizing for high-glare outdoor environments, dirty hands, and varying digital literacy levels.

### 1. Input Mechanisms

Input patterns prioritize large touch targets and error prevention over density.

#### A. Smart Input Fields

- **Dimensions:** Minimum height **48px** to prevent iOS auto-zoom and ensure touch accessibility. Padding is **12px** horizontal, **10px** vertical.
- **Typography:** Uses `Inter` for labels and `Roboto Mono` for critical numeric data (milk amounts, financials) to ensure decimal alignment.
- **States:**
  - **Focus:** 1px Primary Blue border with a **2px Primary Light ring**,.
  - **Error:** Red 500 border with Red 200 ring. Inline error text appears below the field.
- **Dual-Mode Entry:** Forms feature a toggle for **🚀 Quick Entry** (mandatory fields only) vs. **📋 Detailed Entry** (all fields), persisting user preference across sessions,.

#### B. Searchable Dropdowns (Virtual Scrolling)

Designed for performance with large datasets (e.g., 500+ animals) on low-end devices.

- **Rendering:** Uses `react-window` to render only 10–15 visible items, ensuring 60fps scrolling,.
- **Logic:** Integrates `MiniSearch` for client-side full-text search with phonetic transliteration (e.g., typing "Ganga" finds "ગંગા"),.
- **Contextual Display:** Dropdown items display rich data (Name, Tag, Status) and sorting logic (e.g., "Urgent" animals float to the top).

#### C. Multi-Select Chips

Used for mutually exclusive or additive states (e.g., Production Stage).

- **Dimensions:** Fixed **32px** height, fully rounded (**16px radius**),.
- **Interaction:** Tapping toggles selection. Selected state uses Primary Color background; unselected uses White with Gray border.
- **Validation Logic:** Enforces business rules instantly (e.g., selecting "Milking" automatically deselects "Dry"),.

#### D. Photo Upload Button

- **Client-Side Compression:** Images are compressed to **150-250 KB** (95% reduction) via JavaScript before upload to save bandwidth.
- **Network Awareness:** On slow networks (3G), the UI warns the user but queues the upload in the background (Offline-First).

### 2. Navigation & Wayfinding

Navigation is consistent, context-aware, and accessible via large touch targets.

#### A. Navigation Structure

- **Fixed Header (60px):** Always visible. Contains Hamburger Menu, App Logo, Search, AI Icon, and Notification Bell,.
- **Bottom Navigation Bar (56px):** 5 equal-width tabs (Home, Events, Finance, Animals, AI). Active tabs use filled icons; inactive use outlines,.
- **Floating Action Button (FAB):**
  - **Context-Aware:** The FAB icon and action change based on the active screen (e.g., "Plus" on Dashboard, "Cow+" on Animal List),.
  - **Long-Press Override:** Holding the FAB for 1+ seconds always opens the full "Quick Actions" menu.

#### B. Search Overlay

- **Full-Screen Takeover:** Maximizes keyboard space and focus.
- **Multimodal Input:** Tabs for **Text**, **Voice** (Web Speech API), and **Scan** (QR/Barcode),.
- **Smart Empty State:** Displays "Recent Searches" and "Quick Shortcut Chips" (e.g., "Pregnant animals") before typing begins,.

#### C. Filter Panel

- **Interaction:** Slide-over panel (mobile) or modal (desktop),.
- **Real-Time Preview:** The "Apply" button updates its label dynamically (e.g., "Will show approx 8 alerts") as filters are selected,.
- **Active State:** Applied filters appear as a horizontal scrollable row of chips on the main screen,.

### 3. Feedback & System Status

The system provides immediate, transparent feedback for all actions, prioritizing "Honest UX" regarding connectivity.

#### A. Validation Feedback

- **4-Layer System:** Validation occurs at Field Level (Blur), Form Level (Submit), Data Integrity (Pre-Save), and Background Audit,.
- **Encouraging Validation:** For optional fields, instead of errors, the system uses toasts like "✓ Saved! Add cost later for accurate tracking".
- **Logical Constraints:** Prevents impossible data entry (e.g., recording Calving for a Male animal).

#### B. Offline Indicators

- **Sync Status:** A header icon indicates connection status (Green Check = Synced, Orange Spinner = Syncing).
- **Offline Banner:** A dismissible banner alerts users: "Working offline - changes will sync automatically",.
- **Sync Queue:** Displays a count of pending operations (e.g., "23 changes pending sync") to build trust that data is safe.

#### C. Toast Notifications

- **Duration:** 3 seconds for success, longer for errors.
- **Format:** Icon + Message + Action (e.g., "Undo").
- **Placement:** Bottom of the screen, above the Bottom Navigation bar,.

### 4. AI & Multimodal Interactions

AI interactions are integrated into the workflow rather than isolated.

#### A. Context-Aware AI Chat

- **Context Injection:** Tapping the AI icon (`✨`) pre-loads the current screen's context (e.g., "Viewing Ganga's Profile") into the prompt.
- **RAG Integration:** The AI scans the local IndexedDB sync queue to inject pending offline changes into the context before answering,.

#### B. Voice Input ("Honest UX")

- **State Indication:** Visual feedback for **Idle**, **Listening** (pulsing), and **Processing**.
- **Connectivity Logic:** If offline, the microphone icon is visually disabled (crossed out), and a modal explains that voice recognition requires the internet, preventing "infinite spinner" frustration,.

#### C. Name Suggestions

- **Mechanism:** Tapping "Suggest Name" queries Google Gemini (Online) or falls back to a local `localStorage` bank of 100 names (Offline),.

### 5. Data Visualization & Calculation

Complex math is handled automatically and transparently.

#### A. Inline Calculators

- **Real-Time Math:** Fields like "Home Consumption" display the formula (`Per shift × 2 shifts × Days`) directly below the input to explain the total,.
- **Calculated Totals:** Large, read-only display boxes show aggregated data (e.g., Total Milk Production) with a **Lock Icon** to indicate they are non-editable,.

#### B. Charts & Graphs

- **Library:** Uses `Recharts` for lightweight, lazy-loaded visualizations,.
- **Interaction:** Charts support pinch-to-zoom and displaying tooltips on tap.

### 6. Gestures & Motion

Motion is functional, fast, and respects accessibility settings.

#### A. Gestures

- **Pull-to-Refresh:** Standard swipe-down gesture to trigger a sync/refresh cycle,.
- **Swipe Actions:** List items support swipe-left for contextual actions (e.g., Delete, Archive),.
- **Long-Press:** Triggers "Selection Mode" for bulk actions on cards or opens the full menu on the FAB,.

#### B. Animation Principles

- **Speed:** Transitions are fast (<300ms) to avoid delaying workflows.
- **Purpose:** Animations guide attention (e.g., form expansion, new card insertion) rather than decorate.
- **Reduced Motion:** The app respects the OS-level "Reduce Motion" setting for accessibility.

### 7. Accessibility Standards (WCAG 2.1 AA)

- **Touch Targets:** Minimum **44x44px** (iOS/Android standard), preferred **48x48px** for gloved usage,.
- **Contrast:** High contrast ratios (7:1 for critical data) ensured via "Sunlight Mode" palette.
- **Focus Indicators:** Always visible **2px solid Primary Blue** outline for keyboard navigation,.

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.0, V8.0)**, here is the definitive numbered list of specifications for the **UX Patterns & Behaviors**, engineered for the "Field-First" philosophy.

### **I. Input Mechanisms (High-Fidelity & Field-Optimized)**

1. **Smart Input Fields:**
   - **Touch Targets:** Minimum **48px height** / **12px padding** to accommodate gloved hands.
   - **Visual States:**
     - *Focus:* 1px Blue Border + **2px Blue Ring Shadow**.
     - *Error:* Red Border + Inline Text.
   - **Typography:** `Roboto Mono` mandated for financial/numeric data (decimal alignment).
   - **Dual-Mode Toggle:** "Quick Entry" (Mandatory only) vs. "Detailed Entry" (Metadata), persisting user preference.
2. **Searchable Dropdowns (Virtual Scroll):**
   - **Performance:** Uses `react-window` to render only 10–15 DOM nodes (60fps on low-end devices).
   - **Search:** `MiniSearch` engine with **Phonetic Transliteration** (e.g., "Ganga" matches "ગંગા").
   - **Sorting:** Priority sort bubbles "Urgent" items to the top.
3. **Multi-Select Chips:**
   - **Design:** **32px Pill-Shaped**, fully rounded.
   - **Logic:** Enforces instant business rule validation (e.g., selecting "Milking" auto-deselects "Dry").
4. **Photo Upload Button:**
   - **Optimization:** Client-side compression to **150-250 KB** (95% reduction) *before* network transmission.
   - **Offline:** Queues background upload if connection is <3G.

### **II. Navigation & Wayfinding**

5. **Fixed Header (60px):**
   - Contains: Hamburger, Logo, Search, AI Icon, Notifications.
6. **Bottom Navigation (56px):**
   - 5 Tabs: Home, Events, Finance, Animals, AI.
   - Active tabs use **Filled Icons**.
7. **Context-Aware FAB:**
   - **Dynamic Icon:** Changes based on screen (e.g., "Cow+" on Animal List).
   - **Long-Press:** Always opens full "Quick Actions" Menu override.
8. **Search Overlay (Full-Screen):**
   - **Input:** Tabbed for Text, **Voice**, and **QR Scan**.
   - **Zero State:** Shows "Recent Searches" + "Quick Shortcut Chips" (e.g., \[Pregnant Animals\]).
9. **Filter Panel:**
   - **Feedback:** "Apply" button updates label dynamically (e.g., **"Will show \~8 alerts"**) *before* click.

### **III. Feedback & System Status ("Honest UX")**

10. **Validation Architecture:**
    - **4-Layer System:** Field (Blur) -> Form (Submit) -> Logic (Pre-Save) -> Audit (Background).
    - **Encouraging Validation:** Success toasts for optional fields (e.g., "✓ Saved! Add cost later.").
11. **Offline Indicators:**
    - **Sync Header:** Green Check (Synced) vs. Orange Spinner (Syncing).
    - **Banner:** Dismissible alert "Working offline - changes will sync automatically".
    - **Trust Queue:** Displays count of pending ops (e.g., "23 changes pending").

### **IV. AI & Multimodal Interactions**

12. **Context-Aware AI Chat:**
    - **RAG Injection:** Pre-loads current screen data *and* local pending sync queue (IndexedDB) into prompt.
13. **Voice Input State Machine:**
    - **States:** Idle -> Listening (Pulsing) -> Processing (Spinner).
    - **Offline Logic:** Mic icon **Visually Disabled** if offline (Prevents "infinite spinner" error).
14. **Name Suggestions:**
    - **Hybrid:** Queries Gemini (Online) or `localStorage` Bank (Offline).

### **V. Data Visualization & Calculation**

15. **Inline Calculators:**
    - **Transparency:** Displays formula (e.g., `Per shift × 2`) below inputs.
    - **Read-Only Totals:** Large display boxes with **Lock Icon** (non-editable).
16. **Charts:**
    - **Library:** `Recharts` (Lazy-loaded).
    - **Interaction:** Pinch-to-zoom + Tap-for-tooltip.

### **VI. Gestures & Motion**

17. **Standard Gestures:**
    - **Pull-to-Refresh:** Sync trigger.
    - **Swipe-Left:** Context actions (Delete/Archive) on list items.
    - **Long-Press:** Bulk Selection Mode (Cards) or Menu (FAB).
18. **Animation:**
    - **Speed:** <300ms transitions.
    - **Accessibility:** Respects OS "Reduce Motion" preference.

---

### **Would you like me to...**

Generate the **React Context Provider** code that manages the "Dual-Mode Entry" state, including the persistence logic to `user_preferences` and the toggle handler?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.3, V9.0)** and the **Design System**, the **Offline-First Interaction** model is the foundational architectural principle of Dairy Sathi. The application is designed to function as a "Local-First" system where the cloud is treated as an optional enhancement rather than a dependency.

### 1. Architectural Philosophy

The application employs a **Hybrid Offline-First Progressive Web Application (PWA)** architecture.

- **Primary Data Source:** **IndexedDB** (managed via Dexie.js) serves as the source of truth for the user interface. It maintains a complete mirror of the farm's data locally on the device.
- **Zero Latency:** All user interactions (reads and writes) occur instantly against the local database, ensuring 0ms network latency perception for the user.
- **Background Synchronization:** Cloud operations (Firebase) occur exclusively in the background via a Service Worker, decoupling user actions from network availability.

### 2. Data Flow Specifications

#### A. Write Operations (Optimistic UI)

When a user submits a form (e.g., recording a vaccination):

1. **Validation:** Client-side business rules execute immediately.
2. **Local Write:** Data is written to IndexedDB instantly.
3. **UI Update:** The interface updates immediately to reflect the change (e.g., the animal's status changes to "Vaccinated").
4. **Queueing:** The operation is added to a persistent **Sync Queue** managed by the Service Worker.
5. **Sync Trigger:**
   - **If Online:** Background synchronization initiates automatically.
   - **If Offline:** The operation remains queued until connectivity is restored.

#### B. Read Operations

1. **Local Query:** All data fetching targets IndexedDB first.
2. **Background Refresh:** If connectivity exists, the system performs a "silent" background check against Firebase for newer data.
3. **Silent Update:** If new data is found, IndexedDB is updated silently, and the UI refreshes to reflect changes without blocking the user.

### 3. Synchronization Logic & Queue Management

#### A. Sync Queue Structure

The sync queue persists through app updates, device restarts, and browser cache clearing. It prioritizes operations based on business value:

- **Tier 1 (Critical):** Status changes, Financial transactions (Sync immediately).
- **Tier 2 (High):** Health records, Breeding outcomes (Sync within 5 mins).
- **Tier 3 (Medium):** Milk records, Photos (Sync within 15 mins).
- **Tier 4 (Low):** Note updates, Preferences (Sync when idle).

#### B. Adaptive Sync Strategy

The system adjusts sync frequency based on device status:

- **Foreground:** Every 5 minutes or immediate on change.
- **Background:** Every 1 hour (using Background Sync API).
- **Resource Awareness:**
  - **Battery <20%:** Background sync is paused.
  - **Poor Signal (2G):** Interval extends to 2 hours.

#### C. Conflict Resolution (Device-Aware LWW)

To support single-user/multi-device scenarios (e.g., phone + tablet), the system uses a **Device-Aware Last-Write-Wins (LWW)** strategy with field-level granularity.

- **Dual Timestamps:** Every record stores a `user_recorded_at` (local time) and `server_normalized_at` (UTC) to resolve chronological order accurately.
- **Resolution:** If a conflict occurs, the system merges non-conflicting fields. If specific critical fields conflict (e.g., one device marks an animal "Sold" while another marks it "Active"), the item is moved to a **Manual Review Queue** for the farmer to resolve within 7 days.

### 4. User Experience (UX) & Visual Feedback

The design system enforces "Honest UX" regarding connectivity, avoiding infinite spinners or generic error messages.

#### A. Visual Indicators

- **Offline Mode Banner:** A prominent but non-blocking banner appears below the header: *"Working offline - changes will sync automatically"*.
- **Sync Status Icons (Header):**
  - **Green Check:** "All Synced".
  - **Orange Spinner:** "Syncing... (12 pending)".
  - **Red Warning:** "Sync Failed - Retry?".
- **Queue Counter:** Displays the number of pending operations (e.g., "23 changes pending sync") to reassure the user that data is captured.

#### B. Feature-Specific Offline Behavior

- **AI Assistant:**
  - **Online:** Robot icon with pulse animation.
  - **Offline:** Robot icon with a slash/grey overlay. Tapping it opens the **Offline Assistant Modal**, offering static FAQs, rule-based calculators, and cached knowledge base search instead of a broken chat interface.
- **Search:**
  - Utilizes **MiniSearch** to query the local IndexedDB index. Full text and phonetic search remain 100% functional offline.
- **Milk Recording:**
  - **SMS Parsing:** Works offline via Regex.
  - **Receipt OCR:** If offline, the image is compressed locally and queued for upload; the user can manually enter data or wait for connectivity.
- **Photo Uploads:**
  - Images are compressed to **150-250KB** client-side and stored in IndexedDB. The upload task is queued for background execution.

### 5. Error Handling & Retries

If a sync operation fails (e.g., flaky network), the system applies an **Exponential Backoff** strategy:

1. **Retry 1:** Immediate (5 seconds).
2. **Retry 2:** Short delay (15 seconds).
3. **Retry 3:** Medium delay (45 seconds).
4. **Retry 4:** Long delay (1 hour).
5. **Retry 5:** Final attempt (7 hours). If all retries fail, the item is moved to the **Manual Review Queue** and the user is notified, ensuring no data is silently lost.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.3, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Offline-First Interaction Model**.

### **I. Architectural Philosophy (Local-First)**

1. **Hybrid Offline-First PWA:**
   - **Primary Data Source:** **IndexedDB** (via Dexie.js) is the Source of Truth.
   - **Latency:** **Zero Latency** on all reads/writes (0ms perception).
   - **Cloud Role:** Optional enhancement (Background Sync only).

### **II. Data Flow Specifications**

2. **Write Operations (Optimistic UI):**
   - **Step 1:** Client-Side Validation.
   - **Step 2:** Instant Write to IndexedDB.
   - **Step 3:** Immediate UI Update (e.g., Status changes to "Vaccinated").
   - **Step 4:** Operation added to **Persistent Sync Queue**.
   - **Step 5:** Background Sync triggered (if online).
3. **Read Operations:**
   - **Query:** Always targets IndexedDB.
   - **Refresh:** Silent background check against Firebase; updates IndexedDB and UI non-intrusively.

### **III. Synchronization Logic**

4. **Sync Queue Structure (Prioritized):**
   - **Tier 1 (Critical):** Status Changes, Financials (Immediate).
   - **Tier 2 (High):** Health, Breeding (5 mins).
   - **Tier 3 (Medium):** Milk, Photos (15 mins).
   - **Tier 4 (Low):** Notes, Preferences (Idle).
5. **Adaptive Sync Strategy:**
   - **Foreground:** Every 5 mins.
   - **Background:** Every 1 hour.
   - **Resource Aware:** Paused if Battery <20% or 2G signal.
6. **Conflict Resolution:**
   - **Strategy:** Device-Aware **Last-Write-Wins (LWW)** with field-level granularity.
   - **Logic:** Uses `user_recorded_at` (Local) vs `server_normalized_at` (UTC) timestamps.
   - **Manual Queue:** Unresolvable conflicts (e.g., Status mismatch) moved to "Manual Review" for user decision within 7 days.

### **IV. UX & Visual Feedback ("Honest UX")**

7. **Visual Indicators:**
   - **Banner:** Dismissible, non-blocking: *"Working offline - changes will sync automatically"*.
   - **Header Icons:**
     - ✅ **Green Check:** All Synced.
     - 🔄 **Orange Spinner:** Syncing... (Count pending).
     - ⚠️ **Red Warning:** Sync Failed.
   - **Queue Counter:** "23 changes pending sync" (Reassurance).
8. **Feature-Specific Degradation:**
   - **AI Assistant:** Replaced by **Offline Assistant Modal** (Static FAQs, Calculators).
   - **Search:** 100% functional (MiniSearch on IndexedDB).
   - **Photo Uploads:** Client-side compression -> IndexedDB -> Background Queue.

### **V. Error Handling & Reliability**

9. **Exponential Backoff:**
   - **Retries:** 5s -> 15s -> 45s -> 1h -> 7h.
   - **Failure:** After 5 failed retries, item moves to **Manual Review Queue** (User notified; data never silently lost).

---

### **Would you like me to...**

Generate the **Service Worker configuration code** (Workbox) that manages the background sync queue and defines the caching strategy for the static assets (Shell Architecture)?

**User**: Based on **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.0, V6.1)**, the **Universal Alert Dismissibility** framework represents a major architectural shift (introduced in V6.1) from the earlier "Vaccination-Only" dismissal model. This feature allows farmers to manually clear *any* of the 14 alert types while maintaining data integrity through mandatory reason tracking and archiving.

### 1. Feature Overview & Logic

- **Core Principle:** To reduce "alert fatigue" and respect farmer autonomy, every alert type—including critical ones like Calving or Severe Health—can be dismissed if the farmer deems it necessary.
- **Accountability Mechanism:** Unlike a simple "swipe away," dismissal requires the user to select a specific **reason** from a dropdown. This data is logged to create an audit trail, ensuring that critical tasks aren't ignored accidentally.
- **State Transition:**
  - **Active:** Visible in Dashboard/Alerts List.
  - **Dismissed:** Removed from active lists, boolean `dismissed` set to `true`, moved to `dismissed_alerts_archive`.
  - **Snoozed:** Temporarily hidden, reappears automatically after set duration.

### 2. The Dismissal Workflow

When a user selects "Dismiss" on any alert card or detail popup, the following flow executes:

#### A. Confirmation Dialog UI

A modal dialog appears to prevent accidental deletions.

- **Title:** "Dismiss \[Alert Type\] Alert?"
- **Message:** "This will hide the alert for \[Animal Name\]. You can record the action later or reactivate this alert from the archive."
- **Mandatory Reason Selector:** A dropdown requiring one of the following standard options:
  1. Already completed elsewhere (e.g., recorded on paper/different app)
  2. Not applicable for this animal
  3. Veterinarian not available
  4. Financial constraints
  5. Will do later / Postponing intentionally
  6. Animal sold/deceased (Note: Encourages status change instead)
  7. Other (Requires custom text input, max 500 chars)
- **Snooze Option:** An integrated checkbox/dropdown to "Remind me again in \[3/7/14/30\] days" allows snoozing from the dismissal screen.

#### B. Post-Dismissal Behavior

- **Immediate Action:** The alert is removed from the Dashboard and "Active Alerts" list. Badge counts on the app icon and navigation bar decrement immediately.
- **Feedback:** A toast notification appears: *"Alert dismissed and archived"* with an **"Undo" button** available for 10 seconds.
- **Archival:** The record is written to the `dismissed_alerts_archive` table.

### 3. Special Logic by Alert Type

While all alerts are dismissible, the system applies context-aware logic to specific types:

#### A. Vaccination Alerts (The "Skip Cycle" Logic)

- **Behavior:** Dismissing a vaccination alert (e.g., FMD) creates a permanent suppression for *that specific dose*.
- **Reappearance:** The alert will **not** reappear until the *next* calculated cycle (e.g., 6 months later). This is distinct from snoozing, which brings the *same* alert back.

#### B. Dry Period Alerts (Smart/Passive Mode)

Introduced in V11.3, this utilizes "Dismissal-Aware Logic" to manage the 3-phase dry period system:

- **Phase 1 (Preparation):** If the farmer dismisses the Phase 1 alert (17 days prior), the system records `phase_1_dismissed: true`.
- **Phase 2 (Active Drying):** Instead of showing a high-priority Orange alert, the system enters **"Passive Mode."** No push notification or dashboard card is generated; only a subtle blue indicator appears on the Animal Profile.
- **Phase 3 (Confirmation):** A brief toast notification still appears on the drying date to confirm the status change, regardless of previous dismissals.

#### C. Dehorning Alerts (Age Capped)

- **Logic:** If dismissed, the alert remains in the archive. If the calf exceeds the maximum age (150 days) while the alert is dismissed, the system marks the alert as "Expired" rather than "Overdue" in the history logs to reflect the missed opportunity.

### 4. Dismissed Alerts Archive

A dedicated screen (`Settings > Alert Management > Dismissed Alerts Archive`) allows users to review and manage suppressed notifications.

- **List View:** Displays all dismissed alerts with the "Dismissed" badge, dismissal date, and the specific reason provided.
- **Reactivation:** Users can tap **"Restore Alert"**.
  - *Effect:* The alert moves back to the Active list.
  - *Priority Recalculation:* The system recalculates priority based on the current date (e.g., if restored 2 weeks later, it may immediately turn Red/Overdue).
- **Retention:** Archived alerts are retained for **1 year** for audit purposes before being auto-purged.

### 5. Database Schema Specifications

To support this feature, specific fields are defined in the schema (V3.2.0):

**Table:** `alerts`

- `dismissible` (Boolean): Flag indicating capability (now true for all).
- `dismissed` (Boolean): Current state.
- `dismissal_date` (Timestamp): When action occurred.
- `dismissal_reason` (Text): The standardized reason code.
- `phase_1_dismissed` (Boolean): Specific flag for Dry Period logic.

**Table:** `dismissed_alerts_archive`

- `archive_id` (PK): Unique ID.
- `original_due_date` (Date): To track how late the action was before dismissal.
- `dismissed_by` (UUID): Reference to the user (for security audits).
- `reason_text` (Text): Custom explanation if "Other" was selected.

### 6. Sources

,,,,,,,,,

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0, V7.0, V6.1)** and the **Design System**, here is the definitive numbered list of specifications for the **Universal Alert Dismissibility** framework.

### **I. Feature Philosophy & Architecture**

1. **Core Shift (V6.1):** Replaces "Vaccination-Only" dismissal with **Universal Dismissibility** for all 14 alert types (including Calving/Health).
2. **Principle:** "Autonomy with Accountability." Farmers can clear any task to reduce fatigue, but **Mandatory Reason Tracking** creates an audit trail.
3. **State Transitions:**
   - **Active:** Visible in Dashboard/Lists.
   - **Dismissed:** Hidden, `dismissed=true`, moved to Archive.
   - **Snoozed:** Temporarily hidden for set duration (3/7/14/30 days).

### **II. The Dismissal Workflow (UI/UX)**

4. **Trigger:** Tapping "Dismiss" on an Alert Card or Detail Popup.
5. **Confirmation Dialog UI:**
   - **Title:** "Dismiss \[Type\] Alert?"
   - **Message:** "This hides the alert for \[Animal\]. You can restore it from the Archive."
   - **Input:** **Mandatory Reason Selector** (Dropdown).
   - **Alternative:** Integrated **Snooze Option** (Checkbox: "Remind me in X days") allowing postponement instead of full dismissal.
6. **Post-Action Behavior:**
   - **Immediate:** Alert removed from Dashboard; Badge counts decrement.
   - **Feedback:** Toast Notification *"Alert dismissed"* with **"Undo" button (10s duration)**.
   - **Storage:** Record moved to `dismissed_alerts_archive`.

### **III. Mandatory Reason Inventory**

To ensure data integrity, users must select one of the following standardized codes:

7. **Reason Codes:**
   1. Completed elsewhere (Paper/Other App).
   2. Not applicable for this animal.
   3. Veterinarian unavailable.
   4. Financial constraints.
   5. Will do later / Postponing intentionally.
   6. Animal Sold/Deceased (Prompts Status Change flow).
   7. Other (Requires custom text, max 500 chars).

### **IV. Context-Aware Special Logic**

8. **Vaccination Alerts ("Skip Cycle"):**
   - **Behavior:** Dismissing a specific dose (e.g., FMD Round 1) suppresses the alert permanently for *that cycle*.
   - **Reappearance:** The alert will **not** reappear until the *next* calculated cycle (e.g., 6 months later).
9. **Dry Period Alerts ("Smart/Passive Mode" - V11.3):**
   - **Trigger:** User dismisses the "Phase 1: Preparation" alert (17 days prior).
   - **Effect:** System enters **Passive Mode**. The subsequent "Phase 2: Drying" alert does *not* trigger a push notification or dashboard card.
   - **Visual:** Only a subtle Blue Indicator appears on the Profile.
10. **Dehorning Alerts (Age Capped):**
    - **Logic:** If the calf exceeds the maximum age (150 days) while dismissed, the record is marked as **"Expired"** rather than "Overdue" in historical logs.

### **V. Archive & Restoration**

11. **Location:** `Settings > Alert Management > Dismissed Alerts Archive`.
12. **Restoration Logic:**
    - **Action:** User taps **"Restore Alert"**.
    - **Calculation:** System recalculates priority based on the *current* date.
    - *Result:* A restored alert that was due 2 weeks ago immediately reappears as **Red/Urgent**.
13. **Retention Policy:** Archived records are retained for **1 Year** for audit purposes, then auto-purged.

### **VI. Database Schema Support (V3.2.0)**

14. **Table:** `alerts`
    - `dismissible`: Boolean (Global True).
    - `dismissed`: Boolean (Current State).
    - `phase_1_dismissed`: Boolean (Dry Period Logic).
15. **Table:** `dismissed_alerts_archive`
    - `archive_id`: PK.
    - `original_due_date`: Date (Tracks lateness).
    - `dismissed_by`: UUID (User audit).
    - `reason_text`: Text (Custom "Other" input).

---

### **Would you like me to...**

Generate the **SQL Migration Script** to create the `dismissed_alerts_archive` table and add the necessary columns to the existing `alerts` table?

**User**: Based on the **Comprehensive Handoff Documents (V11.0, V11.3, V11.4.6)** and the **Design System**, the **Three-Phase Dry Period Alert System** is a sophisticated automation workflow designed to manage the critical transition of a dairy animal from lactation to the resting (dry) period.

It utilizes a **"Dismissal-Aware" logic** engine (introduced in V11.3) to prevent alert fatigue while ensuring critical veterinary protocols are followed.

### 1. Calculation & Trigger Logic

The system calculates the **Drying Date** using `server_normalized_at` timestamps to ensure consistency across timezones.

- **Trigger Condition:** Confirmed pregnancy via a positive PD Test Result.
- **Formula:**
  - **Cows:** Expected Calving Date **minus 75 days** (Standard 2.5 months).
  - **Buffaloes:** Expected Calving Date **minus 90 days** (Standard 3 months).
- **Auto-Update:** On the calculated Drying Date (Day 0), the system automatically updates the animal's `production_stage` from "Milking" to "Dry".

---

### 2. The Three-Phase Lifecycle

The alert system is divided into three distinct chronological phases, each with specific priorities, content, and behaviors.

#### Phase 1: Preparation (Day -17)

- **Timing:** 17 days before the calculated Drying Date.
- **Priority:** **Yellow (Upcoming)**.
- **Content:** "Prepare for Drying: \[Animal Name\]. Start mental and physical preparation. Drying process begins in 15 days."
- **Actionable Content:** Expandable card showing "Best Practices" regarding feed reduction and udder health monitoring.
- **Dismissal Logic:** The user can dismiss this alert at any time.
  - *System Consequence:* If dismissed, the system records `phase_1_dismissed: true`. This flag determines the behavior of Phase 2.

#### Phase 2: Drying Process Active (Day -15 to Day 0)

This phase behaves differently depending on user interaction in Phase 1.

- **Scenario A: Phase 1 Was Dismissed (Smart Mode):**
  - **Behavior:** The system assumes the farmer is aware. No active alert card is generated on the dashboard to reduce noise.
  - **Passive Indicator:** A **Blue "Drying Status" card** appears only on the specific *Animal Profile*, showing a countdown and protocol checklist. It does not increment the global alert badge count.
- **Scenario B: Phase 1 Was Ignored/Not Dismissed:**
  - **Behavior:** The system escalates urgency. An **Orange (Active Process)** alert appears on the dashboard.
  - **Content:** "Reduce milking frequency now. Follow drying protocol."
  - **Tools:** Interactive checklist for "Skip-a-day" milking schedule.

#### Phase 3: Status Confirmed (Day 0)

- **Timing:** Exact Drying Date.
- **Priority:** **Green (Confirmation)**.
- **Behavior:** This alert appears regardless of previous dismissals because it marks a status change.
- **Content:** "\[Animal Name\] is now Dry. Status updated automatically."
- **Auto-Dismiss:** Uniquely, this alert automatically disappears after **24 hours** (Day +1) if not interacted with, as the status change is now historical fact.

---

### 3. User Preference Configuration

To accommodate different management styles, the system offers three configuration modes in **Settings > Alerts**:

1. **Smart (Default):** Uses the dismissal-aware logic described above (Active Phase 1 → Passive Phase 2 if acknowledged).
2. **Always Active:** Shows active dashboard alerts for all phases regardless of dismissal history (maximum reminders).
3. **Passive Only:** Never shows dashboard alert cards; displays status indicators only on the Animal Profile (for expert farmers).

### 4. Integration with Operations

The Dry Period status enforces strict business rules across the application:

- **Milk Recording Block:** If an animal is in the "Dry" stage, the Milk Recording Form **blocks entry** for that animal, displaying: *"\[Animal\] is in dry period. Cannot record production until after calving."*.
- **Calving Reset:** When a Calving Record is saved, the system automatically transitions the animal from "Dry" to "Recently Calved" (and eventually "Milking"), cancelling any remaining Dry Period alerts.

### 5. Edge Case Handling

- **Early Drying (Manual Override):** If a farmer manually sets an animal to "Dry" before the calculated date, the system prompts for a reason (e.g., "Low Production," "Health Issue"). It then recalculates the timeline and adjusts the expected calving date if necessary based on the manual input.
- **Extended Milking:** If an animal is still marked "Milking" past the calculated drying date, an **Orange Warning Alert** generates: *"\[Animal\] should be dry now. Extended milking may affect next lactation."*.
- **Pregnancy Loss:** If a PD result is changed to "Negative" or a miscarriage is recorded, all Dry Period alerts are immediately auto-cancelled.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.0, V11.3, V11.4.6)** and the **Design System**, here is the definitive numbered list of specifications for the **Three-Phase Dry Period Alert System**.

### **I. Calculation & Trigger Logic**

1. **Trigger Condition:** Confirmed Pregnancy (Positive PD Test).
2. **Date Formula (Standardized UTC):**
   - **Cows:** Expected Calving Date **- 75 Days** (2.5 Months).
   - **Buffaloes:** Expected Calving Date **- 90 Days** (3 Months).
3. **Auto-Update:** On **Day 0** (Drying Date), system automatically transitions `production_stage` from "Milking" to "Dry".

### **II. The Three-Phase Lifecycle (Dismissal-Aware)**

4. **Phase 1: Preparation (Day -17):**
   - **Priority:** 🟡 **Yellow (Upcoming)**.
   - **Content:** "Prepare for Drying: Start mental/physical preparation."
   - **Action:** Expandable "Best Practices" card (Feed reduction).
   - **Dismissal Logic:** If user dismisses this, system flags `phase_1_dismissed: true`.
5. **Phase 2: Active Drying (Day -15 to Day -1):**
   - **Scenario A (Smart Mode):** If Phase 1 was dismissed → **Passive Mode**. No Dashboard alert. Only a Blue Status Card appears on the *Animal Profile*.
   - **Scenario B (Ignored):** If Phase 1 was ignored → 🟠 **Orange (Active)** Dashboard alert: "Reduce milking frequency now."
6. **Phase 3: Status Confirmation (Day 0):**
   - **Priority:** 🟢 **Green (Info)**.
   - **Content:** "\[Name\] is now Dry. Status updated automatically."
   - **Behavior:** Appears regardless of dismissal history.
   - **Auto-Cleanup:** Automatically disappears after **24 hours** (Day +1) if not interacted with.

### **III. User Configuration Modes**

7. **Location:** `Settings > Alerts > Dry Period`.
8. **Modes:**
   - **Smart (Default):** Active Phase 1 → Passive Phase 2 (if acknowledged).
   - **Always Active:** Dashboard alerts for all phases (Max reminders).
   - **Passive Only:** No dashboard alerts; Profile indicators only (Expert Mode).

### **IV. Operational Integration**

9. **Milk Record Blocking:**
   - **Logic:** If `stage == 'Dry'`, Milk Form **blocks entry**.
   - **Feedback:** "\[Animal\] is dry. Cannot record production."
10. **Lifecycle Reset:**
    - **Trigger:** Saving a **Calving Record**.
    - **Action:** Status moves Dry → Recently Calved → Milking. All Dry alerts cancelled.

### **V. Edge Case Handling**

11. **Early Drying (Manual):** \* **Action:** User manually sets "Dry" status before Day 0. \* **System:** Prompts for Reason (Low Production/Health). Recalculates timeline.
12. **Extended Milking (Warning):**
    - **Trigger:** Animal still "Milking" past Day 0.
    - **Action:** 🟠 **Orange Warning:** "Extended milking may affect next lactation."
13. **Pregnancy Loss:**
    - **Trigger:** Miscarriage recorded or PD changed to Negative.
    - **Action:** Immediate auto-cancellation of all Dry Period workflows.

---

### **Would you like me to...**

Generate the **JavaScript/TypeScript logic** that calculates the specific dates for Phase 1, 2, and 3 based on an input `expectedCalvingDate` and `species` type?

**User**: Based on the **Comprehensive Handoff Documents (V11.1, V11.3, V11.4)** and the **Design System**, the **Conflict Resolution UI** is a critical component of the Offline-First architecture. It is triggered when the system detects concurrent edits to the same record on different devices (e.g., Phone and Tablet) that cannot be automatically resolved via the standard Last-Write-Wins (LWW) strategy.

### 1. Conflict Detection & Trigger Logic

The UI appears when the **Device-Aware Sync** mechanism identifies a clash in **Critical Fields** during synchronization.

- **Trigger Condition:** The same record ID is edited on Device A and Device B while both were offline, and the system detects conflicting values in fields designated as "Critical" (e.g., Animal Status, Financial Amounts, Breeding Outcomes),.
- **Timestamp Logic:** The system uses the `server_normalized_at` timestamp to order events chronologically, rather than the device's local time, to ensure accuracy across timezones,.

### 2. The Conflict Dialog (Modal Interface)

This is a blocking modal designed to force a decision from the user to ensure data integrity.

#### A. Header Section

- **Title:** "Sync Conflict Detected" accompanied by a **Yellow Warning Triangle** icon.
- **Subtitle:** "The same record was edited on two devices while offline.".
- **Record Identifier:** Displays the context, e.g., "Animal: Ganga (GJ-101)" or "Transaction: Feed Purchase ₹5,000".

#### B. Split-Screen Comparison (The Core View)

The body of the dialog uses a two-column layout to facilitate direct comparison.

- **Left Column:** "Your Changes (Current Device)"
  - **Badge:** Device Name (e.g., "Phone") with icon.
  - **Timestamp:** Displayed relative to server time (e.g., "Dec 3, 2:45 PM").
  - **Visuals:** Fields changed on this device are highlighted.
- **Right Column:** "Other Changes (Conflicting Device)"
  - **Badge:** Device Name (e.g., "Tablet") with icon.
  - **Timestamp:** Time of the conflicting edit.
  - **Visuals:** Conflicting values are highlighted.

#### C. Visual Highlighting System

- **Yellow Background:** Indicates **Conflicting Fields** where values differ and manual selection is required (e.g., Status: "Sold" vs "Active").
- **Red Background:** Indicates a **Direct Clash** (both changed the same field to different values).
- **White/Gray Background:** Indicates non-conflicting fields or identical changes,.

### 3. Field-Level Resolution Controls

The UI allows granular resolution rather than just "overwrite all."

#### A. Critical Fields (Manual Pick)

For fields like **Status** or **Pregnancy Result**, the user must choose one truth.

- **Control:** Radio buttons next to the values.
  - ○ Keep "Sold" (Phone)
  - ○ Keep "Active" (Tablet)
- **Help Text:** "These status values conflict. Choose which one is correct."
- **State:** The selected option is highlighted in **Blue**.

#### B. Mergeable Fields (Auto-Merge Options)

For fields like **Notes** or **Photos**, the system offers a merge.

- **Preview:** Shows the combined result. *Example:* "Sold to neighbor \[Phone 2:45 PM\] Added vaccination record \[Tablet 3:10 PM\]".
- **Control:** A checkbox labeled **"☑ Merge both notes with timestamps"** (Checked by default).
- **Alternative:** User can uncheck to select a single version via radio buttons.

### 4. Resolution Actions (Footer)

The footer provides four distinct paths to resolve the conflict.

1. **\[Merge Both\] (Primary - Blue):**
   - **Behavior:** Applies the granular selections made above. Merges non-conflicting fields automatically (combining photo arrays and appending notes).
   - **Visual:** Prominent, solid blue button.
2. **\[Keep Mine\] (Secondary - Gray):**
   - **Behavior:** Overwrites the server data with the current device's version completely.
   - **Confirmation:** Prompts "Are you sure? Tablet's changes will be lost.".
3. **\[Keep Theirs\] (Secondary - Gray):**
   - **Behavior:** Discards local changes and accepts the server version.
   - **Confirmation:** Prompts "Are you sure? Your Phone's changes will be lost.".
4. **\[Review Later\] (Text Link):**
   - **Behavior:** Defers the decision. The record remains unsynced and is moved to the **Manual Review Queue**.
   - **Use Case:** Allows the farmer to continue working if they are unsure of the correct data at that moment,.

### 5. Manual Review Queue

If the user selects "Review Later" or if the system fails to sync a record after 5 retries, the item appears in this dedicated screen.

- **Location:** `Settings > Data Health > Sync Conflicts`.
- **Display:** A list of pending conflicts with a count badge.
- **Card Layout:** Shows Record Type, Animal Name, Conflict Date, and the specific Devices involved.
- **Escalation Indicators:**
  - **Day 0:** Dashboard banner "1 sync conflict needs your review."
  - **Day 7 (Critical):** Red notification. Further updates to this record are blocked to prevent cascading errors.
  - **Day 30 (Auto-Resolve):** The system automatically resolves the conflict using the **Latest Timestamp**, logging the event as `auto_resolved_abandoned`.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.1, V11.3, V11.4)** and the **Design System**, here is the definitive numbered list of specifications for the **Conflict Resolution UI**.

### **I. Conflict Detection & Trigger Logic**

1. **Architecture:** Component of the **Device-Aware Sync** mechanism.
2. **Trigger Condition:** Concurrent edits to the same Record ID on two offline devices (Device A & Device B) involving **Critical Fields** (e.g., Status, Breeding Outcome).
3. **Timestamp Logic:** Uses `server_normalized_at` (UTC) to determine chronology, ignoring local device time to ensure accuracy.

### **II. The Conflict Dialog (Modal Interface)**

4. **Header Section:**
   - **Title:** "Sync Conflict Detected" + ⚠️ **Yellow Warning Triangle**.
   - **Subtitle:** "The same record was edited on two devices while offline."
   - **Context:** Displays Record Identifier (e.g., "Animal: Ganga (GJ-101)").
5. **Split-Screen Comparison (Two-Column):**
   - **Left Column:** "Your Changes (Current Device)" + Device Badge (e.g., "Phone").
   - **Right Column:** "Other Changes (Conflicting Device)" + Device Badge (e.g., "Tablet").
   - **Timestamps:** Relative to server time (e.g., "Dec 3, 2:45 PM").
6. **Visual Highlighting:**
   - **Yellow Bg:** **Conflicting Values** (Requires manual selection).
   - **Red Bg:** **Direct Clash** (Same field changed to different values).
   - **White/Gray Bg:** Non-conflicting/Identical fields.

### **III. Field-Level Resolution Controls**

7. **Type A: Critical Fields (Manual Pick):**
   - **Fields:** Status, Pregnancy Result, Transaction Amount.
   - **Control:** Radio Buttons next to values (e.g., `○ Keep "Sold"` vs `○ Keep "Active"`).
   - **State:** Selection highlights in **Blue**.
8. **Type B: Mergeable Fields (Auto-Merge):**
   - **Fields:** Notes, Photos, Tag Arrays.
   - **Control:** Checkbox **"☑ Merge both notes with timestamps"** (Default).
   - **Preview:** Shows combined text (e.g., "Sold \[Phone 2:45\] Added Vax \[Tablet 3:10\]").

### **IV. Resolution Actions (Footer)**

9. **Primary Action:** `[Merge Both]` (Solid Blue).
   - *Behavior:* Applies granular selections + Auto-merges compatible fields (Photos/Notes).
10. **Secondary Actions:**
    - `[Keep Mine]` (Gray): Overwrites server data completely.
    - `[Keep Theirs]` (Gray): Discards local changes.
    - *Confirmation:* Both trigger "Are you sure? Data will be lost" alerts.
11. **Deferral:** `[Review Later]` (Text Link).
    - *Behavior:* Moves item to **Manual Review Queue**. Allows user to proceed without blocking work.

### **V. Manual Review Queue**

12. **Location:** `Settings > Data Health > Sync Conflicts`.
13. **Escalation Policy:**
    - **Day 0:** Dashboard Banner "1 conflict needs review."
    - **Day 7 (Critical):** Red Notification. Record **Locked** to prevent cascading errors.
    - **Day 30 (Auto-Resolve):** System automatically resolves using **Latest Timestamp** (LWW) and logs event as `auto_resolved_abandoned`.

---

### **Would you like me to...**

Generate the **JSON object structure** representing a `ConflictRecord`, showing how the "local" and "remote" data versions are stored alongside the `field_conflicts` array for the UI to render?

**User**: Based on the **Comprehensive Handoff Documents (V9.0, V11.1, V11.4)** and the **Design System**, the **Pull-to-Refresh** pattern is a critical interaction mechanism used throughout the application to manually trigger data synchronization and UI updates.

### 1. Interaction Overview & Scope

- **Definition:** A vertical swipe gesture initiated from the top of a scrollable container to force a data refresh.
- **Primary Scope:**
  - **Dashboard:** Refreshes herd stats, alerts, and recent activities,.
  - **List Views:** Available on Animal List, Activity Log, and Financial Transactions to update the specific dataset,.
  - **Search Results:** Refreshes current search results against the latest database state.

### 2. Gesture Specifications

- **Trigger Condition:** The user must be at the exact top of the scrollable area (Scroll Y = 0).
- **Gesture:** Swipe down > 80px (threshold).
- **Haptic Feedback:**
  - **Trigger:** Light vibration (10ms) when the threshold is reached and the spinner "snaps" into place,.
  - **Completion:** Brief vibration on successful reload.
- **Visual Feedback:**
  - **Indicator:** A circular loading spinner appears at the top center of the content area.
  - **Animation:** The spinner grows/scales up as the user pulls, then rotates while processing.
  - **Transition:** Smooth fade-out upon completion.

### 3. Functional Logic (Online vs. Offline)

The behavior of the Pull-to-Refresh action adapts based on network connectivity to maintain the "Offline-First" promise.

#### A. Online Behavior

1. **Sync Trigger:** Initiates an immediate bi-directional synchronization with Firebase.
2. **Process:**
   - Uploads any pending local changes from the `sync_queue`.
   - Downloads updates from the server (Last-Write-Wins resolution).
3. **UI Update:** Refreshes the interface using the updated data from IndexedDB.
4. **Feedback:** Displays "Syncing..." status text, followed by a toast: "Updated" or "Synced successfully",.

#### B. Offline Behavior

1. **Local Query:** Bypasses network attempts. Queries the local IndexedDB immediately.
2. **UI Update:** Re-renders the list/dashboard to reflect any local changes that might not have propagated to the view layer.
3. **Feedback:** Displays a small "Offline" indicator or toast message: "Refreshed from local data".
4. **Error Handling:** No error messages are shown for lack of internet; the app simply functions locally.

### 4. User Configuration

- **Settings Location:** `Settings > Dashboard Preferences`.
- **Control:** **Pull to Refresh** Toggle (ON/OFF).
  - **Default:** ON.
  - **Disabled State:** If turned OFF, the app relies solely on auto-refresh (background sync) intervals, and the swipe gesture is disabled to prevent accidental triggers.

### 5. Performance Targets

- **Response Time:** The UI must respond to the gesture instantly (0ms latency).
- **Execution Duration:**
  - **Local Refresh:** < 200ms.
  - **Online Sync:** 1–3 seconds typical for incremental updates.
- **Frame Rate:** The animation must maintain 60fps during the pull gesture.

**Gemini**: Based on the **Comprehensive Handoff Documents (V9.0, V11.1, V11.4)** and the **Design System**, here is the definitive numbered list of specifications for the **Pull-to-Refresh Interaction Pattern**.

### **I. Component Strategy & Scope**

1. **Definition:** Vertical swipe gesture from the top of a scroll container to force data synchronization.
2. **Primary Scope:**
   - **Dashboard:** Refreshes Stats, Alerts, Recent Activities.
   - **List Views:** Animal List, Activity Log, Financials.
   - **Search Results:** Re-queries against the latest DB state.

### **II. Gesture Mechanics & Visuals**

3. **Trigger Condition:** User must be at **Scroll Y = 0** (Top).
4. **Threshold:** Swipe down **> 80px**.
5. **Visual Indicator:**
   - **Element:** Circular Loading Spinner (Top Center).
   - **Animation:** Scales up during pull; Rotates during processing; Fades out on completion.
6. **Haptic Feedback:**
   - **Engagement:** Light Vibration (10ms) when the spinner "snaps" to trigger threshold.
   - **Completion:** Brief vibration on successful reload.

### **III. Functional Logic (Network-Aware)**

7. **Online Behavior:**
   - **Action:** Triggers **Bi-Directional Sync** (Firebase).
   - **Flow:** Upload `sync_queue` -> Download Server Updates (LWW) -> Refresh UI from IndexedDB.
   - **Feedback:** Toast "Synced successfully".
8. **Offline Behavior:**
   - **Action:** **Local Query Only** (IndexedDB).
   - **Flow:** Re-renders view to catch any local state propagation.
   - **Feedback:** Toast "Refreshed from local data" (No error messages).

### **IV. User Configuration**

9. **Location:** `Settings > Dashboard Preferences`.
10. **Control:** **Pull to Refresh** Toggle (Default: ON).
    - *Behavior:* If OFF, relies solely on background auto-sync; gesture is disabled to prevent accidental triggers.

### **V. Performance Metrics**

11. **Responsiveness:** Gesture start latency **0ms**.
12. **Execution Duration:**
    - **Local Refresh:** < 200ms.
    - **Online Sync:** Target 1–3 seconds (Incremental).
13. **Animation:** Must maintain **60fps** during the drag.

---

### **Would you like me to...**

Generate the **React Native Reanimated code** or **Vue.js composable** that implements this gesture logic, including the threshold check and haptic trigger?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, the **Infinite Scroll** pattern is a core interaction mechanism designed to manage large datasets (e.g., herds with 500+ animals or multi-year activity logs) while maintaining high performance on low-end mobile devices.

### 1. Architectural Strategy & Logic

Unlike traditional web pagination which requires full page reloads, Infinite Scroll in Dairy Sathi is implemented as a **client-side query optimization** strategy against the local IndexedDB.

- **Data Source:** The scroll does not trigger API calls to the cloud. It queries the local **IndexedDB** using compound indexes to fetch batches of records instanty (<200ms),.
- **Performance Target:** Must maintain **60fps** scrolling performance with zero "jank" (visual stuttering),.
- **Memory Management:** To prevent memory leaks on devices with limited RAM (e.g., 2GB), images and DOM elements that scroll off-screen are released or virtualized.

### 2. Functional Specifications

The behavior is standardized across the Animal List, Activity Log, and Search Results.

- **Initial Load:** The system renders the first **30 items** immediately upon screen entry to ensure a First Contentful Paint (FCP) of <1 second,.
- **Trigger Threshold:** The "Load More" event fires automatically when the user scrolls to **80%** of the currently visible list height,.
- **Batch Size:** Subsequent loads fetch **20 items** per trigger event.
- **Transition:** New items are appended to the DOM smoothly using a fade-in animation to prevent layout shifts.

### 3. Visual Interface & States

The component provides clear visual feedback to indicate system status at the bottom of the list.

- **Loading State:** A small (24px), subtle gray circular spinner appears centered below the last card with the text "Loading more...". It must not block the visibility of existing cards.
- **End of List State:** When all records are loaded, a completion indicator appears:
  - **Icon:** Checkmark or completion symbol.
  - **Text:** "All \[Count\] items loaded" (e.g., "All 247 activities loaded").
  - **Style:** 14px Gray text, centered.
- **Empty State:** If the initial query returns zero results, the infinite scroll is replaced by the standard **Empty State** component (Illustration + Action Button).

### 4. Specialized Implementation: Virtual Scrolling (React Window)

For lists or dropdowns exceeding 100 items, standard infinite scroll is upgraded to **Virtual Scrolling** using the `react-window` library to minimize the DOM footprint.

- **Logic:** The system only renders the **10–15 items** currently visible in the viewport, plus a small buffer window.
- **Application:**
  - **Animal Selection Dropdowns:** Used in forms (e.g., recording bulk vaccination) where a dropdown might contain 500+ animal tags.
  - **Large Animal Lists:** Applied to the main Animal List screen when the dataset exceeds 500 records.
- **Fallback:** If the dataset is small (<50 items), the system reverts to a standard render to avoid the overhead of virtualization logic.

### 5. Context-Specific Behaviors

#### A. Animal List Screen (Screen 2)

- **Image Handling:** Animal profile photos are lazy-loaded. They are only fetched from the local cache/storage when they enter the viewport.
- **Sort Stability:** When appending new items, the current sort order (e.g., "Name A-Z" or "Status") is strictly maintained.

#### B. Activity Timeline (Screen 4)

- **Date Headers:** Infinite scroll logic must handle **Sticky Date Headers** (e.g., "Today", "Yesterday"). As new records are loaded, if they belong to a new date, a new section header is dynamically injected.
- **Grouping:** If a loaded batch splits a date group (e.g., loading more records for "Last Week"), they append within that existing group rather than creating a duplicate header.

#### C. Profile History Cards (Screen 3)

- **Hybrid Approach:** Inside the "Activities" card on the Animal Profile, the system loads an initial 6–10 items. Instead of auto-scrolling, it presents a **\[Load More Activities...\]** button to prevent the profile page from becoming infinitely long and blocking access to the footer. The auto-scroll behavior is reserved for the full-screen "View All Activities" page.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Infinite Scroll & Virtualization Pattern**.

### **I. Architectural Strategy**

1. **Data Source:** **Client-Side Query Optimization** against local IndexedDB (No API calls triggered).
2. **Performance Target:** Maintain **60fps** scrolling performance with zero "jank" (visual stuttering).
3. **Memory Safety:** Aggressive release of off-screen DOM elements/images on low-RAM devices (<2GB).

### **II. Functional Specifications**

4. **Initial Load:** Render first **30 items** immediately (FCP <1 sec).
5. **Trigger Logic:**
   - **Threshold:** Fires automatically when user scrolls to **80%** of visible list height.
   - **Batch Size:** Fetches subsequent **20 items** per batch.
6. **Transition:** New items append with a smooth **Fade-In Animation** to prevent layout shifts.

### **III. Visual States & Feedback**

7. **Loading State:**
   - **Visual:** Subtle 24px Gray Spinner centered at bottom.
   - **Text:** "Loading more..." (Non-blocking).
8. **End of List State:**
   - **Visual:** Checkmark Icon.
   - **Text:** "All \[Count\] items loaded" (e.g., "All 247 activities loaded").
   - **Style:** 14px Gray, Centered.
9. **Empty State:** Standard Illustration + Action Button (if Query = 0).

### **IV. Specialized Implementation: Virtual Scrolling**

10. **Library:** `react-window` (FixedSizeList / VariableSizeList).
11. **Logic:** Renders *only* the **10–15 items** visible in viewport + buffer window.
12. **Trigger Condition:** Automatically applied when:
    - **Dropdowns:** Contain >100 items (e.g., Bulk Vaccination forms).
    - **Lists:** Main Animal List exceeds **500 records**.

### **V. Context-Specific Behaviors**

13. **Animal List:**
    - **Lazy Loading:** Profile photos fetch only upon entering viewport.
    - **Stability:** Maintains current Sort Order (e.g., Priority) during appends.
14. **Activity Timeline:**
    - **Sticky Headers:** Dynamically injects Date Headers (e.g., "Yesterday").
    - **Grouping:** Merges new records into existing date groups without duplicating headers.
15. **Profile History (Hybrid):**
    - **Logic:** Loads initial 6–10 items.
    - **Control:** Uses manual **\[Load More Activities...\]** button (prevents blocking footer access on the Profile summary screen).

---

### **Would you like me to...**

Generate the **React hook** (`useInfiniteScroll`) that implements the Intersection Observer logic to detect the 80% scroll threshold and trigger the data fetch?

**User**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, the **Skeleton Loading** pattern is the primary visual feedback mechanism used during data retrieval to maintain perceived performance and prevent layout shifts (Cumulative Layout Shift - CLS).

### 1. Component Overview

- **Definition:** A static or animated placeholder layout that mimics the structure of the actual content to be loaded.
- **Purpose:** To provide immediate visual feedback during the <500ms interval before IndexedDB data is rendered, reducing cognitive load compared to generic spinners.
- **Primary Application:** **Animal List Screen**, Dashboard Widgets, and Profile Cards,.

### 2. Visual Specifications

The skeleton component is designed to match the "Field-First" card layouts defined in the Design System.

#### A. Animal List Skeleton Card

Designed to mimic the structure of the standard Animal List Card to ensure a seamless transition once data loads.

- **Container:** White background (`#FFFFFF`) with rounded corners (12px radius) and the same dimensions as a standard card.
- **Structure:**
  - **Photo Placeholder (Left):** A gray rectangle or circle (80x80px) to represent the animal avatar.
  - **Content Placeholders (Center):**
    - **Name Line:** A thick gray line (height 18px, width 60%).
    - **Status Line:** A medium gray line (height 14px, width 40%).
    - **Context Line:** A thin gray line (height 14px, width 80%).
  - **Alert Placeholder (Top-Right):** A small gray circle (12px) to represent the alert status dot,.
- **Quantity:** 5–8 skeleton cards are displayed immediately upon screen entry to fill the viewport,.

#### B. Animation & Styling

- **Animation Type:** **Shimmer Effect**.
- **Visuals:** A subtle left-to-right gradient sweep that moves across the gray placeholder elements.
- **Color Palette:**
  - **Base Color:** Light Gray (`#F3F4F6` or similar neutral tone from the Design System).
  - **Highlight Color:** Slightly lighter gray for the shimmer gradient.
- **Motion Principles:** Matches the "Subtle" motion standard defined in the Design System, respecting the "Field-First" principle of avoiding distraction,.

### 3. Functional Logic & Behavior

#### A. Trigger Conditions

- **Initial Load:** Activated immediately when a screen is accessed (e.g., navigating to the Animal List).
- **Data Fetching:** Remains visible while the application queries **IndexedDB** or performs initial calculations.
- **Duration:** Typically visible for **<500ms** given the local-first architecture,.

#### B. Transition Logic

- **Success:** When data is ready, the skeleton is replaced instantly by the actual content cards. This swap should be exact to avoid layout shifts.
- **Fallback (Long Load):** If the data retrieval exceeds a specific threshold (e.g., complex filtering taking >500ms), the system may transition to a standard **Loading Indicator (Spinner)** with text ("Loading animals...") to indicate active processing,.

#### C. Performance Goals

- **First Contentful Paint (FCP):** The skeleton ensures the FCP occurs in **<1.5 seconds**, contributing to the overall performance target of the application,.
- **Offline Experience:** Because the app is offline-first, skeletons are primarily a bridge for local database latency rather than network latency.

### 4. Implementation Contexts

- **Animal List Screen:** The most detailed specification for skeleton loading is found here, replacing the standard list view during queries,.
- **Progressive Loading:** Used as the first step in the loading sequence: **Skeleton** → **Summary/Cached Data** → **Detailed Data**,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Skeleton Loading Pattern**.

### **I. Component Strategy**

1. **Core Purpose:** Maintains perceived performance and prevents Cumulative Layout Shift (CLS) during local data retrieval.
2. **Primary Context:** Acts as the visual bridge during the **<500ms** interval while querying **IndexedDB** (Local-First Latency).
3. **Usage Scope:** Animal List Screen, Dashboard Widgets, Profile Cards.

### **II. Visual Specifications (Field-First Layout)**

4. **Animal List Skeleton Card:**
   - **Container:** White (`#FFFFFF`) background, **12px Radius**.
   - **Structure:**
     - **Photo (Left):** Gray Rectangle/Circle (**80x80px**).
     - **Name Line:** Thick Gray Line (Height 18px, Width 60%).
     - **Status Line:** Medium Gray Line (Height 14px, Width 40%).
     - **Context Line:** Thin Gray Line (Height 14px, Width 80%).
     - **Alert Dot:** Small 12px Circle (Top-Right).
   - **Quantity:** Pre-renders **5–8 cards** to fill the initial viewport.
5. **Animation Style:**
   - **Effect:** **Shimmer** (Subtle Left-to-Right gradient sweep).
   - **Colors:** Base Light Gray (`#F3F4F6`) with lighter highlight.
   - **Motion:** Matches "Subtle" standard (Non-distracting).

### **III. Functional Logic**

6. **Trigger:** Activated immediately upon screen entry (Nav start).
7. **Transition Logic:**
   - **Success:** Instant, seamless swap to actual content cards (exact dimension match).
   - **Fallback:** If query >500ms (e.g., complex filter), transitions to **Standard Spinner** with text ("Loading animals...").
8. **Performance Target:** Ensures First Contentful Paint (FCP) in **<1.5 seconds**.

---

### **Would you like me to...**

Generate the **React/Vue component code** for the `SkeletonAnimalCard` using a shared `Shimmer` wrapper component?

**User**: **TOAST NOTIFICATION SYSTEM SPECIFICATIONS** **Document Type:** UI Component & Interaction Specification **Component ID:** `UI-FEEDBACK-TOAST` **Version:** 11.4.6

### 1. Component Overview & Architecture

The **Toast Notification** (interchangeably referred to as Snackbar) is the primary non-blocking feedback mechanism within the Dairy Sathi application. It provides immediate, ephemeral confirmation of user actions, system status updates, or non-critical errors without interrupting the user's workflow.

- **Primary Function:** To confirm successful create/update/delete operations (CRUD) and report background synchronization status.
- **Positioning:** Fixed at the bottom of the screen, layered immediately above the Bottom Navigation Bar (or sticky footer buttons) to ensure visibility without obstructing navigation touch targets,.
- **Z-Index:** High priority, appearing above standard content but below modal dialogs.

### 2. Visual Specifications & Variants

The design system defines specific color coding and layouts based on the message intent, adhering to the "Field-First" design philosophy for high visibility.

#### A. Success Variant (Standard)

Used for successful form submissions (Milk, Health, Animals).

- **Background:** Green 400 (`#4ADE80`) or Green 600 (`#16A34A`) depending on theme context.
- **Text Color:** White (`#FFFFFF`).
- **Icon:** Checkmark (`✓`) or Success Circle icon.
- **Content:**
  - **Primary Message:** Action confirmation (e.g., "✓ Milk Record Saved!").
  - **Secondary Details:** Summary data (e.g., "Period: Nov 1-15 | Total: 560L | Revenue: ₹17,100").

#### B. Error/Warning Variant

Used for validation failures or hardware permission denials.

- **Background:** Red 500 (`#EF4444`) for errors; Yellow/Amber for warnings.
- **Icon:** Warning Triangle (`⚠️`) or Error Circle.
- **Use Case:** "Camera access needed for scanning" or "Update failed",.

#### C. System Status Variant

Used for sync updates and offline mode transitions.

- **Background:** Dark Gray (`#424242`) with slight transparency.
- **Content:** "Refreshed from local data" or "New version available",.
- **Action Button:** Often includes a text link (e.g., "\[Update Now\]").

### 3. Interaction & Timing Logic

The duration and dismissibility of toasts vary based on the criticality of the information and the presence of interactive elements.

#### A. Duration Standards

- **Standard Success:** **3 seconds** auto-dismiss. Used for simple saves like "Transaction saved" or "Animal added",.
- **Complex Confirmation:** **4 seconds**. Used for Milk Records where financial details are displayed in the toast.
- **Undo Operations:** **8 to 10 seconds**. Specifically for alert dismissals or record deletions to allow users time to react,.
- **Educational/Best Practice:** Persistent until interaction or long timeout. Used for AI feedback on dehorning timing.

#### B. User Controls

- **Dismissal:** Users can swipe the toast down or tap an 'X' icon (if present) to dismiss immediately,.
- **Interactive Links:** Toasts may contain text links such as "View Profile" or "Undo" that navigate the user or reverse an action,.

### 4. Context-Specific Implementations

#### A. Universal Alert Dismissal (Undo Context)

When a user dismisses a vaccination or other alert, the system provides a safety net via toast.

- **Trigger:** User taps "Dismiss Alert."
- **Message:** "Alert dismissed and archived."
- **Action:** A prominent **"Undo"** button appears within the toast.
- **Logic:** If "Undo" is tapped within the 10-second window, the alert is restored to the active list and removed from the archive.

#### B. Milk Recording (Rich Data Feedback)

Upon saving a milk record, the toast provides immediate financial feedback to confirm the complex background calculation.

- **Message:** "✓ Milk Record Saved!"
- **Detail Line:** "Period: Nov 1-15 | Total: 560L | Revenue: ₹17,100".
- **Purpose:** Reassures the farmer that the financial transaction was auto-created without requiring them to check the Finance tab.

#### C. AI & Best Practices (Educational Feedback)

The AI analyzes records upon submission and uses toasts to provide "Field-First" guidance without blocking the workflow.

- **Trigger:** Recording a dehorning procedure outside the optimal age window.
- **Message:** "⚠️ Dehorning recorded. Future tip: Optimal window is 6-12 weeks for faster recovery."
- **Action:** Link to "\[View best practices guide\]".

#### D. Sync & Updates (System Status)

- **Pull-to-Refresh:** Displays "Updated" or "Refreshed from local data" upon completion.
- **App Updates:** "New version available... \[Update Now\]".
- **Offline Mode:** "No internet connection. Changes saved locally".

### 5. Accessibility & Technical Behavior

- **Screen Readers:** Toasts must be announced by screen readers immediately upon appearance (Role: `alert` or `status`).
- **Queue Management:** If multiple toasts are triggered in rapid succession, they should queue and display sequentially or replace the current toast based on priority, preventing visual clutter.
- **Z-Index Hierarchy:** Toasts appear *above* the Bottom Navigation Bar but *below* full-screen overlays or modal dialogs,.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V9.0)** and the **Design System**, here is the definitive numbered list of specifications for the **Toast Notification System**.

### **I. Component Strategy & Architecture**

1. **Core Purpose:** Primary non-blocking feedback mechanism for confirming actions (CRUD) and system status without interrupting workflow.
2. **Positioning:** Fixed at the bottom of the screen, layered immediately **above the Bottom Navigation Bar** (to avoid blocking touch targets).
3. **Z-Index:** High priority (Above content, Below Modals).

### **II. Visual Specifications & Variants**

4. **Variant A: Success (Standard):**
   - **Context:** Form submissions (Milk, Health, Animals).
   - **Visual:** Green 400 (`#4ADE80`) or 600 (`#16A34A`) Bg / White Text.
   - **Icon:** Checkmark (`✓`) or Success Circle.
   - **Content:** Primary Message ("Saved!") + Secondary Details ("Revenue: ₹17,100").
5. **Variant B: Error/Warning:**
   - **Context:** Validation failures, Hardware permission denials.
   - **Visual:** Red 500 (`#EF4444`) or Amber Bg.
   - **Icon:** Warning Triangle (`⚠️`).
6. **Variant C: System Status:**
   - **Context:** Sync updates, Offline transitions.
   - **Visual:** Dark Gray (`#424242`) with slight transparency.
   - **Content:** "Refreshed from local data".

### **III. Interaction & Timing Logic**

7. **Duration Standards:**
   - **Standard Success:** **3 seconds** (Simple saves).
   - **Complex Confirmation:** **4 seconds** (Milk records with financial data).
   - **Undo Operations:** **8-10 seconds** (Alert dismissals/Deletions).
   - **Educational:** Persistent until interaction.
8. **User Controls:**
   - **Dismissal:** Swipe down or Tap 'X'.
   - **Actions:** Supports text links (e.g., "Undo", "View Profile").

### **IV. Context-Specific Implementations**

9. **Universal Alert Dismissal (Safety Net):**
   - **Message:** "Alert dismissed and archived."
   - **Action:** Prominent **"Undo"** button (10s window).
10. **Milk Recording (Rich Feedback):**
    - **Content:** Confirms financial data immediately (e.g., "Total: 560L | Revenue: ₹17,100") so the user doesn't need to check the Finance tab.
11. **AI & Best Practices (Educational):**
    - **Trigger:** Recording actions outside optimal windows (e.g., late Dehorning).
    - **Message:** "⚠️ Recorded. Future tip: Optimal window is 6-12 weeks."
12. **System Status:**
    - **Updates:** "New version available... \[Update Now\]".
    - **Offline:** "No internet connection. Changes saved locally".

### **V. Technical Behavior**

13. **Accessibility:** Announced immediately by screen readers (Role: `alert`).
14. **Queue Management:** Multiple triggers queue sequentially or replace based on priority (preventing visual stacks).

---

### **Would you like me to...**

Generate the **React Context/Hook code (**`useToast`**)** that manages the toast queue, auto-dismiss timers, and the specialized rendering for the "Milk Record" variant with its multi-line financial summary?

**User**: **PWA FEATURES & LIFECYCLE MANAGEMENT: INSTALLATION STRATEGY** **Component ID:** `PWA-INSTALL-FLOW` **Reference Version:** V11.4.6 **Module:** User Experience / System Lifecycle

### 1. Installation Strategy Overview (Hybrid Approach)

The application utilizes a **Hybrid Installation Strategy** designed to maximize install rates without disrupting the user experience. Instead of blocking the user immediately upon first visit, the system employs a graduated engagement model consisting of three distinct stages: **Subtle**, **Engagement-Based**, and **Manual**.

### 2. Stage 1: Subtle Non-Intrusive Prompt (First Visit)

This stage targets new users, alerting them to the offline capabilities without blocking their initial exploration of the app.

- **Trigger Timing:** Appears automatically **3 seconds** after the page has fully loaded.
- **UI Component:** Bottom Banner.
  - **Position:** Fixed at the bottom of the screen, layered above the Bottom Navigation Bar.
  - **Dimensions:** **60px** height.
  - **Background:** Light blue (`#E3F2FD`) with a subtle gradient to distinguish it from the app chrome.
- **Content:**
  - **Icon:** Download/Install icon (left side, 24px).
  - **Message:** "Install Dairy Sathi for better offline access and faster loading."
- **Actions:**
  - **Primary:** `[Install]` button (Right side, Primary Blue).
  - **Secondary:** `[Not Now]` text link (Gray).
  - **Dismissal:** 'X' button in the top-right corner.
- **Behavior Logic:**
  - **If Dismissed:** The banner is hidden for **7 days** (stored in `localStorage` as `dismiss_install_banner_until`).
  - **Reappearance:** Reappears on the 8th day if the app is still running in the browser.

### 3. Stage 2: Engagement-Based Prompt (High Intent)

This stage targets users who have demonstrated value in the application, triggering a more prominent modal dialog.

- **Trigger Conditions (OR Logic):**
  1. **3 separate app sessions** (accessing the app on different days).
  2. **5 minutes** of total cumulative usage time.
  3. **1 meaningful action** completed (e.g., "Add Animal" or "Record Milk").
- **UI Component:** Center Modal Dialog.
  - **Backdrop:** Dimmed background overlay; tapping outside **does not** dismiss the modal (requires interaction).
- **Content:**
  - **Visual:** Large App Icon (80x80px).
  - **Headline:** "Install Dairy Sathi?"
  - **Value Propositions (Checklist):**
    - ✓ Works completely offline.
    - ✓ Faster loading (instant startup).
    - ✓ Home screen access.
    - ✓ No app store needed.
- **Actions:**
  - **Primary:** `[Install Now]` (Triggers browser native prompt).
  - **Secondary:** `[Not Now]` (Dismisses dialog for **30 days**).
  - **Opt-Out:** "Don't ask again" text link (Permanently suppresses automatic prompts).

### 4. Stage 3: Always Available Manual Trigger

Ensures users can install the app at any time, regardless of previous dismissals.

- **Location:** **Settings > About > Install App**.
- **UI State:**
  - **Not Installed:** Shows an `[Install Dairy Sathi]` button.
  - **Installed:** Shows text "Installed ✓".
- **Function:** Direct trigger for the browser's native `beforeinstallprompt` event.

### 5. Platform-Specific Implementation Details

#### A. Android (Chrome, Edge, Samsung Internet)

- **Mechanism:** Leverages the standard PWA `beforeinstallprompt` event.
- **Interaction:** Tapping `[Install]` in the app UI triggers the browser's native system modal ("Add Dairy Sathi to Home screen?").
- **Post-Install:**
  - The app icon is added to the device home screen.
  - The app launches in **Standalone Mode** (full screen, no URL bar, no browser navigation controls).
  - The status bar adopts the primary theme color specified in the manifest.

#### B. iOS (Safari/WebKit)

- **Limitation:** iOS does not support programmatic install prompts (`beforeinstallprompt` is not available).
- **Workaround:** The app detects iOS and displays a **Manual Instruction Dialog** instead of the native prompt.
- **Instruction Flow:**
  1. **Title:** "Install Dairy Sathi on iPhone/iPad".
  2. **Step 1:** "Tap the **Share** button at the bottom" (includes Share icon graphic).
  3. **Step 2:** "Scroll down and tap **'Add to Home Screen'**" (includes visual cue).
  4. **Step 3:** "Tap **'Add'** in the top right to confirm."
- **Visual Aid:** An animated GIF or static image sequence guides the user through the Safari menu.

#### C. Desktop (Chrome, Edge on Windows/macOS/Linux)

- **Visual Cue:** A native install icon (plus sign or circle with down arrow) appears in the browser address bar (Omnibox).
- **App Action:** The `Settings > Install` button also triggers the desktop install dialog.
- **Result:** The app installs as a standalone desktop application, accessible via the Start Menu (Windows) or Applications folder (macOS), launching in its own window without browser tabs.

### 6. Technical Configuration (Manifest.json)

The installation behavior is governed by the Web App Manifest configuration:

- **Name:** `Dairy Sathi - Your Dairy Companion`
- **Short Name:** `Dairy Sathi`
- **Start URL:** `/dashboard` (Ensures users land on the app shell, not a specific deep link).
- **Display:** `standalone` (Removes browser UI).
- **Orientation:** `portrait-primary` (Locks mobile interface to portrait; `any` for desktop).
- **Theme Color:** Primary Brand Color.
- **Background Color:** `#FFFFFF`.
- **Icons:** Includes `192x192` and `512x512` PNGs (maskable and standard) for adaptive icon support on Android.

### Sources

,,,,,,,,,,,,,,,,

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6)** and the **Design System**, here is the definitive numbered list of specifications for the **PWA Installation Strategy & Lifecycle**.

### **I. Strategy Overview**

1. **Approach:** **Hybrid Installation Strategy**.
2. **Goal:** Maximize install rates via a graduated engagement model (Subtle → Engagement-Based → Manual) rather than blocking early access.
3. **Technical Basis:** Progressive Web App (PWA) running in **Standalone Mode**.

### **II. Stage 1: Subtle Prompt (First Visit)**

4. **Trigger:** Auto-appears **3 seconds** after full page load.
5. **UI Component:** Bottom Banner (Non-blocking).
   - **Position:** Fixed bottom (Layered above Bottom Nav).
   - **Height:** **60px**.
   - **Visual:** Light Blue (`#E3F2FD`) gradient.
   - **Content:** Icon + Text "Install Dairy Sathi for offline access."
6. **Actions:**
   - **Primary:** `[Install]` (Blue Button).
   - **Secondary:** `[Not Now]` (Gray Link).
   - **Dismissal:** 'X' Icon.
7. **Logic:**
   - If dismissed: Hidden for **7 days** (stored in `localStorage`).

### **III. Stage 2: Engagement-Based Prompt (High Intent)**

8. **Trigger Conditions (OR Logic):**
   - **3 separate sessions** (different days).
   - **5 minutes** cumulative usage.
   - **1 Meaningful Action** completed (e.g., "Add Animal", "Record Milk").
9. **UI Component:** **Center Modal Dialog** (Dimmed Backdrop).
10. **Content:**
    - **Headline:** "Install Dairy Sathi?"
    - **Value Prop:** Checklist (✓ Works Offline, ✓ Instant Load, ✓ Home Screen).
11. **Actions:**
    - **Primary:** `[Install Now]` (Native Trigger).
    - **Secondary:** `[Not Now]` (Dismisses for **30 days**).
    - **Opt-Out:** "Don't ask again" (Permanent suppression).

### **IV. Platform-Specific Implementation**

12. **Android (Chrome/Edge):**
    - **Mechanism:** Standard `beforeinstallprompt` event.
    - **Result:** App installs to Home Screen; launches without URL bar (Standalone).
13. **iOS (Safari/WebKit):**
    - **Constraint:** No programmatic install support.
    - **Fallback:** Displays **Manual Instruction Dialog**:
      - Step 1: "Tap **Share** icon" (with graphic).
      - Step 2: "Select **Add to Home Screen**".
      - Step 3: "Tap **Add**".
14. **Desktop (Windows/Mac):**
    - **Visual:** Native install icon in Browser Address Bar.
    - **Result:** Launches in dedicated application window.

### **V. Manual Access (Stage 3)**

15. **Location:** `Settings > About > Install App`.
16. **State:**
    - *Not Installed:* Shows `[Install]` button.
    - *Installed:* Shows "Installed ✓".

### **VI. Manifest Configuration**

17. **Display:** `standalone` (Removes browser chrome).
18. **Orientation:** `portrait-primary` (Mobile lock).
19. **Start URL:** `/dashboard` (Ensures App Shell load).
20. **Theme Color:** Primary Brand Color (Status Bar integration).

---

### **Would you like me to...**

Generate the **React** `usePWAInstall` **hook** that encapsulates the `beforeinstallprompt` event listener, the dismissal logic (localStorage dates), and the "iOS Detection" flag for the custom instruction modal?

**User**: Based on the **Comprehensive Handoff Documents (V9.0, V11.4.6)** and the **Design System**, the **Long-Press** gesture (press and hold for 1+ second) is a reserved interaction pattern used to access secondary menus, overrides, and bulk management modes.

### 1. Floating Action Button (FAB) Override

The FAB utilizes a long-press gesture to provide consistent access to the full action suite, regardless of the current screen's context.

- **Trigger:** Hold FAB for **1+ second**.
- **Action:** Opens the full **Quick Actions Menu** containing all 12 customizable actions (e.g., Record Heat, Add Income),.
- **Purpose:** Acts as an override. While a single tap is "context-aware" (e.g., opening the Add Animal form directly when on the Animal List), the long-press forces the display of the full menu, allowing users to access unrelated actions without navigating away,.
- **Feedback:** Medium haptic vibration.

### 2. Animal List Cards (Context Menu)

On the **Animal List (Screen 2)** and **Individual Animal Profile**, the long-press is used to manage specific animals quickly.

- **Trigger:** Press and hold an animal card.
- **Action:** Opens the **Quick Actions Context Menu** (Bottom Sheet on mobile).
- **Menu Content:** Displays context-specific actions for that animal, such as "Record Heat," "Add Vaccination," "Change Status," or "Delete Animal",.
- **Visual Feedback:** The card scales slightly (0.98x) or highlights to indicate activation.

### 3. Bulk Selection Mode (Activities & Alerts)

On list views designed for high-volume data management, such as **Show All Activities (Screen 4)** and **Show All Alerts (Screen 5)**, the long-press initiates bulk operations.

- **Trigger:** Press and hold any Activity card or Alert card.
- **Action:** Activates **Selection Mode**.
  - **Visual Change:** Checkboxes appear on the left side of all cards.
  - **Header Update:** The header changes to show a selection counter (e.g., "1 selected") and "Select All" options.
  - **Toolbar:** A bottom toolbar appears with bulk actions like `[Delete Selected]`, `[Export Selected]`, or `[Snooze Selected]`,.
- **Haptic Feedback:** Medium vibration (50ms) on activation.

### 4. Android Home Screen Shortcuts

Outside the application, the long-press interacts with the Android OS launcher features defined in the PWA Manifest.

- **Trigger:** Long-press the **Dairy Sathi app icon** on the device home screen.
- **Action:** Displays a native system menu with **4 Quick Actions**:
  1. **View Dashboard**
  2. **Add Animal** (Direct links to form)
  3. **Record Milk** (Direct links to form)
  4. **View Alerts**,.
- **Platform:** Android 7.1+ only (iOS does not support PWA shortcuts).

### 5. Text & Data Interaction

Within profile views and forms, long-press provides standard editing capabilities.

- **Profile Header:** Long-pressing the **Animal Name** on the Individual Animal Profile triggers "Quick Edit" mode for the name field,.
- **Input Fields:** Standard system behavior for text manipulation (Cut, Copy, Paste).

### 6. Design System Specifications

- **Duration:** The system standard for a long-press is **1 second**.
- **Haptic Feedback:** Interactive elements must provide a **Medium Vibration (50ms)** upon successful long-press trigger to confirm the hidden action has been activated.
- **Accessibility:** Long-press actions are classified as secondary interactions; all critical functions accessible via long-press must also be available via visible interface elements (e.g., the "More Options" `⋮` menu).

**Gemini**: Based on the **Comprehensive Handoff Documents (V9.0, V11.4.6)** and the **Design System**, here is the definitive numbered list of specifications for the **Long-Press Interaction Pattern**.

### **I. Strategy & Definition**

1. **Core Purpose:** Reserved interaction (Press & Hold **1+ second**) for accessing secondary menus, overrides, and bulk management modes without cluttering the UI.
2. **Feedback Standard:** All long-press triggers must provide **Medium Haptic Feedback (50ms)** to confirm activation.

### **II. Floating Action Button (FAB) Override**

3. **Trigger:** Hold FAB for **1+ second**.
4. **Behavior:** Forces open the full **Quick Actions Menu** (Grid of 12 actions).
5. **Purpose:** Acts as a **Context Override**.
   - *Tap:* Context-Aware (e.g., "Add Animal" if on Animal List).
   - *Long-Press:* Universal Access (access "Add Income" without leaving the Animal List).

### **III. List Item Interactions**

6. **Context A: Animal Cards (Management):**
   - **Trigger:** Hold Animal Card.
   - **Action:** Opens **Context Menu** (Bottom Sheet).
   - **Content:** Specific actions for *that* animal (Record Heat, Vax, Delete).
   - **Visual:** Card scales (0.98x) or highlights.
7. **Context B: Activity/Alert Lists (Bulk Mode):**
   - **Trigger:** Hold any Activity or Alert card.
   - **Action:** Enters **Bulk Selection Mode**.
   - **UI Updates:**
     - Checkboxes appear on all cards.
     - Header changes to Selection Counter ("3 selected").
     - Bottom Toolbar appears (`[Delete]`, `[Export]`, `[Snooze]`).

### **IV. System-Level Interactions**

8. **Android App Shortcuts (PWA):**
   - **Trigger:** Long-press **App Icon** on Device Home Screen.
   - **Platform:** Android 7.1+ (Chrome/Edge).
   - **Menu:** Native list of 4 deep links:
     1. View Dashboard.
     2. **Add Animal** (Direct Form).
     3. **Record Milk** (Direct Form).
     4. View Alerts.

### **V. Text & Data Interactions**

9. **Quick Edit:** Long-press **Animal Name** on Profile Header triggers inline editing mode.
10. **Standard Input:** Long-press on text fields triggers native OS Clipboard menu (Cut/Copy/Paste).

### **VI. Accessibility Standards**

11. **Redundancy Rule:** Long-press is a **Secondary interaction**. All critical functions accessed this way MUST also be available via a visible UI element (e.g., the "More Options" `⋮` menu) for users who cannot perform precise timing gestures.

---

### **Would you like me to...**

Generate the **React Hook (**`useLongPress`**)** that handles the timer logic (1s threshold), prevents the default "click" event upon successful hold, and triggers the `Vibration.vibrate(50)` method?

**User**: **DAIRY SATHI: EMPTY STATE SPECIFICATIONS** **Document Type:** UI/UX Component & Interaction Specification **Reference Versions:** Design System v1.0, V11.4.6, V9.5, V8.0

### 1. Design Principles & Philosophy

Based on the **Design System** and **V9.5 Handoff**, empty states in Dairy Sathi are designed to be helpful "dead ends" that guide the user toward action rather than simply reporting a lack of data. They follow four core principles:

1. **Helpful:** Explain *why* the state is empty (e.g., "No animals recorded yet" vs. "No data").
2. **Informative:** Distinguish between a fresh state (no data) and a filtered state (data hidden).
3. **Actionable:** Always provide a clear next step (e.g., primary button to "Add Your First Animal").
4. **Visual:** Use friendly illustrations or large icons to prevent a stark, broken appearance,.

---

### 2. Global & Navigation Empty States

#### A. Global Search - No Results

Displayed when a text, voice, or QR query returns zero matches across the entire database.

- **Visual:** Illustration with a magnifying glass and an 'X' or question mark.
- **Message:** "No results found for '\[search query\]'".
- **Suggestions List:**
  - "Check spelling and try again."
  - "Try different keywords."
  - "Use animal's tag number for exact match."
  - "Try voice search or QR scanner."
- **Actions:**
  - **Primary:** "Clear Search" button (Resets search).
  - **Secondary:** "Search Tips" link (Opens help overlay).

#### B. Filtered Lists - No Matches

Displayed in list views (Animals, Activities, Transactions) when filters are too restrictive.

- **Visual:** Empty filter/funnel icon (gray, medium size).
- **Message:** "No \[items\] match your filters" (e.g., "No animals match your filters").
- **Context:** Displays the currently active filters (e.g., "Status: Pregnant", "Species: Buffalo").
- **Actions:**
  - **Primary:** "Clear All Filters" (Removes all filters immediately).
  - **Secondary:** "Adjust Filters" (Reopens the filter panel).

#### C. Offline Mode (No Internet)

Displayed in the AI Chat or when attempting cloud-only features while disconnected.

- **Visual:** Robot icon with a slash overlay or greyed-out appearance.
- **Tooltip/Toast:** "AI unavailable offline - Quick answers available".
- **Action:** Tapping triggers the "Offline Assistant Modal" with static FAQs and calculators.

---

### 3. Module-Specific Empty States

#### A. Dashboard (New User / Fresh Start)

- **Condition:** No animals have been added to the farm yet.
- **Message:** "Welcome, \[Owner Name\]! Let's get started!",.
- **Subtext:** "Add your first animal to begin managing your dairy farm."
- **Visual:** Friendly empty state illustration (cow/farm graphic).
- **Primary Action:** Large, prominent "Add First Animal" button.
- **Secondary Action:** "Import existing data instead" link.

#### B. Animal Lists

- **All Animals Archived:**
  - **Visual:** Archive box icon.
  - **Message:** "All animals are archived."
  - **Subtext:** "You have \[X\] archived animals (sold, deceased, or transferred)."
  - **Action:** "View Archived Animals" button.

#### C. Alerts

- **No Active Alerts (Celebration State):**
  - **Visual:** Celebration emoji (🎉) or empty bell icon.
  - **Message:** "No Active Alerts."
  - **Subtext:** "Your farm is all caught up!"
  - **Action:** Suggestion to view snoozed/dismissed alerts in the archive.
- **No Dismissed Alerts (Archive):**
  - **Visual:** Empty archive box illustration.
  - **Message:** "No dismissed alerts."
  - **Subtext:** "Alerts you dismiss will appear here for reference".

#### D. Activities & History

- **No Activities Logged:**
  - **Visual:** Empty clipboard illustration.
  - **Message:** "No activities recorded yet."
  - **Action:** "\[Record First Activity\]" button that opens the Quick Actions menu,.

---

### 4. Record-Specific Empty States

These states appear within specific list views (e.g., inside the Breeding or Health tabs) to prompt specific data entry.

Module

Visual/Icon

Message

Primary Action

Citation

**Heat Records**

Cow with heat symbol

"No heat records found."

**\[Record First Heat\]**

**AI Records**

Syringe

"No artificial insemination records found."

**\[Add First AI Record\]**

**Pregnancy**

Pregnant Cow

"No confirmed pregnancies currently."

**\[View AI Records\]**

**Calving**

Mother & Calf

"No calving records found."

**\[Add Calving\]**

**Vaccination**

Syringe

"No vaccinations recorded yet."

**\[Add First Vaccination\]**

,

**Deworming**

Worm

"No deworming treatments recorded."

**\[Add First Deworming\]**

,

**Dehorning**

Calf

"No dehorning procedures recorded."

**\[Add Dehorning\]**

,

**Financial**

Money/Currency

"No financial transactions recorded."

**\[Add First Transaction\]**

**Archived**

Archive Box

"No archived animals."

N/A (Info only)

---

### 5. Functional/Logic-Based Empty States

#### Milk Calculator (No Calves)

- **Context:** Within the Milk Recording form, if the user tries to auto-calculate calf consumption but has no eligible calves.
- **Visual:** Empty calf illustration or "0 calves" badge,.
- **Message:** "No calves found (0-3 months old)."
- **Explanation:** "The calculator works when you have calves under 3 months in your herd."
- **Actions:**
  - **Primary:** "Enter Amount Manually" (Proceeds with manual input).
  - **Secondary:** "Add Calves to Herd" (Redirects to Add Animal).

#### Search History (Before First Search)

- **Context:** Opening the search overlay for the first time.
- **Content:** Displays "Quick Shortcut Chips" (e.g., "Pregnant animals", "Due for vaccination") instead of search history.
- **Help Text:** "Search by name, tag number, or breed".

**Gemini**: Based on the **Design System (v1.0)** and **Comprehensive Handoff Documents (V11.4.6, V9.5, V8.0)**, here is the definitive numbered list of specifications for **Empty State Patterns**.

### **I. Design Principles & Philosophy**

1. **Core Purpose:** Helpful "dead ends" that guide users toward action rather than reporting a lack of data.
2. **Four Pillars:**
   - **Helpful:** Explain *why* it is empty.
   - **Informative:** Distinguish between "Fresh" (No data) vs. "Filtered" (Data hidden).
   - **Actionable:** Always provide a clear next step (Primary Button).
   - **Visual:** Use friendly illustrations/icons to prevent a "broken" look.

### **II. Global & Navigation States**

3. **Global Search (No Results):**
   - **Visual:** Illustration with Magnifying Glass + 'X'.
   - **Message:** "No results found for '\[Query\]'".
   - **Suggestions:** "Check spelling", "Try Tag Number", "Try Voice/QR".
   - **Action:** `[Clear Search]` button.
4. **Filtered Lists (No Matches):**
   - **Context:** Data exists but is hidden by active filters.
   - **Visual:** Empty Filter Icon (Gray).
   - **Message:** "No \[items\] match your filters" (e.g., "Status: Pregnant").
   - **Actions:**
     - **Primary:** `[Clear All Filters]` (Resets list immediately).
     - **Secondary:** `[Adjust Filters]` (Reopens panel).
5. **Offline Mode (Feature Block):**
   - **Context:** AI Chat or Cloud-only features.
   - **Visual:** Robot Icon with Slash/Grey overlay.
   - **Action:** Triggers **Offline Assistant Modal** (Static FAQs/Calculators).

### **III. Module-Specific States**

6. **Dashboard (New User/Fresh Start):**
   - **Condition:** Zero animals in DB.
   - **Message:** "Welcome, \[Name\]! Let's get started!"
   - **Action:** Large Prominent `[Add First Animal]` button.
   - **Secondary:** "Import existing data" link.
7. **Alerts (Celebration State):**
   - **Condition:** 0 Active Alerts.
   - **Visual:** Celebration Emoji (🎉) or Empty Bell.
   - **Message:** "No Active Alerts. Your farm is all caught up!"
   - **Action:** View Snoozed/Archived.
8. **Animal Lists (All Archived):**
   - **Message:** "All animals are archived (Sold/Deceased)."
   - **Action:** `[View Archived Animals]`.

### **IV. Record-Specific States (Tab Views)**

These states appear inside specific tabs (Health, Breeding, Finance) to prompt data entry.

9. **Breeding Tabs:**
   - **Heat:** "No heat records." -> `[Record First Heat]`
   - **AI:** "No insemination records." -> `[Add First AI Record]`
   - **Pregnancy:** "No confirmed pregnancies." -> `[View AI Records]`
   - **Calving:** "No calving records." -> `[Add Calving]`
10. **Health Tabs:**
    - **Vaccination:** "No vaccinations yet." -> `[Add First Vaccination]`
    - **Deworming:** "No treatments." -> `[Add First Deworming]`
    - **Dehorning:** "No procedures." -> `[Add Dehorning]`
11. **Financial Tab:**
    - **Transactions:** "No financial records." -> `[Add First Transaction]`

### **V. Functional Logic States**

12. **Milk Calculator (0 Calves Found):**
    - **Context:** User tries to auto-calculate calf consumption but has no eligible animals (0-3 months).
    - **Message:** "No calves found (0-3 months old)."
    - **Action:** `[Enter Amount Manually]` or `[Add Calves to Herd]`.
13. **Search History (First Use):**
    - **Context:** Search overlay opened for the first time.
    - **Content:** Replaces history with **Quick Shortcut Chips** (e.g., "Pregnant animals", "Due for Vax").
    - **Help Text:** "Search by name, tag, or breed."

---

### **Would you like me to...**

Generate the **React component code** for a reusable `EmptyState` component that accepts `icon`, `title`, `description`, and `actionLabel` as props?

**User**: **CONTEXT-AWARE HELP SYSTEM SPECIFICATIONS** **Component ID:** `SYS-HELP-CONTEXT` **Reference Versions:** V11.4.6, V11.3, V9.0, V7.5

### 1. Architectural Overview

The **Context-Aware Help** system transforms the application from a passive tracking tool into an intelligent Decision Support System (DSS). It utilizes a dual-layer approach:

1. **Dynamic AI Assistance:** Uses the Gemini API to provide answering capabilities grounded in the user's current screen and specific farm data.
2. **Static Progressive Disclosure:** Uses overlays and tooltips to guide new users through specific workflows (Onboarding).

---

### 2. AI Assistant Contextual Integration

The primary interface for context-aware help is the **AI Assistant**, accessible via the global header on every major screen.

#### A. Context Detection Logic

- **Trigger:** Tapping the **AI Icon (✨)** in the global header or long-pressing the Floating Action Button (FAB),.
- **Mechanism:** The system detects the active route (e.g., `/animals/:id/profile`) and state to inject a "System Prompt" into the chat interface before the user types.
- **Greeting Strategy:** The AI initiates the conversation by acknowledging the user's current task (e.g., "Viewing Ganga's profile. I can analyze her complete history...").

#### B. Screen-Specific Pre-Loaded Suggestions

Upon opening the AI chat, the system presents **Suggestion Chips** relevant to the active screen to guide user inquiry.

| Current Screen | Detected Context | Pre-Loaded Suggestion Chips |
| --- | --- | --- |
| **Dashboard** | Farm Overview | "Show my alerts", "What's my profit today?", "Analyze this week's performance",. |
| **Animal List** | Herd Management | "Which animals are due for vaccination?", "Show me animals not bred in 90 days", "Compare my top 3 milk producers",. |
| **Animal Profile** | Specific Animal (e.g., Ganga) | "When should I breed Ganga?", "Is Ganga profitable?", "Show Ganga's health history", "Why is milk production declining?",. |
| **Activity Log** | Historical Audit | "Find activities for \[Animal\]", "Analyze my recording patterns", "Show expensive treatments",. |
| **Alerts** | Task Management | "Which alerts are most urgent?", "Create a task schedule", "Prioritize these tasks",. |
| **Financials** | Economics | "Where can I reduce costs?", "Analyze feed cost trends", "Compare income vs. expenses". |

#### C. RAG with Local Context Injection (V11.3)

To ensure the help provided is accurate to the second, the system employs **Retrieval-Augmented Generation (RAG)** with a specific logic for offline/unsynced data.

- **Pending Changes Scan:** Before answering a query, the system scans the local **IndexedDB sync\_queue** for records not yet synced to the cloud.
- **Injection:** These pending actions are injected into the prompt context.
  - *Example:* If a user marks a cow "Sold" offline and immediately asks the AI about it, the prompt receives: *"IMPORTANT: Ganga was sold 2 hours ago (offline record)."*.
- **User Feedback:** The response includes a badge: **"📱 Using latest offline data"** to indicate the advice considers local inputs.

---

### 3. Static Contextual Guidance (Onboarding)

For new users, the system uses a **Progressive Disclosure** pattern to introduce features only when they are accessed for the first time.

#### A. First-Time Section Overlays

When a user navigates to a major section for the first time, a dismissal overlay appears:

- **Animals List:** Highlights the search bar. *Tip:* "Search animals by name, tag, or breed."
- **Financial Section:** Highlights the "Add Transaction" buttons. *Tip:* "Track all farm income and expenses here."
- **Alerts Section:** Highlights alert cards. *Tip:* "Tap any alert to take action. You can dismiss alerts with a reason."

#### B. "Did You Know?" Daily Tips

During the first week of usage, a subtle, dismissible banner appears once daily to teach advanced features:

- **Day 1:** Tapping animal cards for full history.
- **Day 3:** Using the search icon for global queries.
- **Day 7:** Enabling automatic backups.

---

### 4. Inline & Component-Level Help

Contextual help is embedded directly into UI components to assist with data entry and interpretation.

- **Search Overlay:** When the search field is empty, the system displays **Quick Shortcut Chips** (e.g., "Pregnant animals", "High priority alerts") instead of a blank screen.
- **Form Fields:**
  - **Input Hints:** Fields like "Tag Number" include help text explaining the format ("e.g., GJ-101").
  - **Calculators:** The Milk Recording form displays a real-time calculation box explaining how total revenue is derived from the entered liters and price.
- **Empty States:** Instead of "No Data," empty screens provide context-aware actions.
  - *Example:* "No activities recorded yet. Tap + to add your first record".

---

### 5. Offline Fallback (Honest UX)

When internet connectivity is unavailable, the dynamic AI context help is replaced by the **Offline Assistant Modal** to prevent user frustration,.

- **Trigger:** Tapping the AI icon while offline.
- **Visual State:** The icon turns grey with a slash overlay.
- **Content:**
  1. **Static FAQs:** Pre-loaded answers to common questions (e.g., "When to breed after calving?").
  2. **Calculators:** Rule-based tools for feed and breeding windows that run locally in JavaScript.
  3. **Knowledge Base:** Searchable Ethno-Veterinary Protocols cached on the device.

**Gemini**: Based on the **Comprehensive Handoff Documents (V11.4.6, V11.3, V9.0, V7.5)**, here is the definitive numbered list of specifications for the **Context-Aware Help System**.

### **I. System Architecture**

1. **Core Philosophy:** Transforms the app from a passive tracker to an active **Decision Support System (DSS)**.
2. **Dual-Layer Approach:**
   - **Layer 1 (Dynamic):** AI Assistant (Gemini) grounded in specific farm data.
   - **Layer 2 (Static):** Progressive Disclosure overlays for onboarding.

### **II. AI Assistant Contextual Integration**

3. **Access Points:**
   - **Header:** AI Icon (✨) on every screen.
   - **FAB:** Long-press gesture override.
4. **Context Detection Logic:**
   - **Mechanism:** Detects active Route (e.g., `/animals/GJ-101`) + State.
   - **Injection:** Injects a "System Prompt" defining the user's current task *before* they type.
   - **Greeting:** "Viewing Ganga's profile. I can analyze her complete history..."

### **III. Pre-Loaded Suggestion Chips**

Upon opening the chat, the system presents chips relevant to the *active screen*:

5. **Dashboard:** "Show my alerts", "What's my profit today?", "Analyze performance".
6. **Animal List:** "Due for vaccination?", "Not bred in 90 days", "Compare top producers".
7. **Animal Profile:** "When should I breed her?", "Is she profitable?", "Health history".
8. **Activity Log:** "Analyze recording patterns", "Show expensive treatments".
9. **Financials:** "Where can I reduce costs?", "Analyze feed trends".

### **IV. RAG with Local Context Injection (V11.3)**

10. **Problem:** Cloud AI doesn't know about offline edits (e.g., a cow sold 5 minutes ago while offline).
11. **Solution:**
    - **Scan:** System reads the local **IndexedDB** `sync_queue` before every query.
    - **Injection:** Appends pending actions to the prompt (e.g., *"IMPORTANT: Ganga was sold 2 hours ago (offline record)."*).
    - **Feedback:** Response includes badge **"📱 Using latest offline data"**.

### **V. Static Guidance (Onboarding)**

12. **First-Time Overlays:** Dismissible highlights when accessing a section for the first time.
    - *List:* Highlights Search Bar.
    - *Finance:* Highlights "Add Transaction".
13. **"Did You Know?" Tips:** Subtle daily banners (First 7 days).
    - Day 1: Tapping cards for history.
    - Day 7: Enabling backups.

### **VI. Inline & Component-Level Help**

14. **Search Overlay:** Empty state shows **Quick Shortcut Chips** (e.g., "Pregnant animals") instead of blank space.
15. **Input Hints:** Fields include format guides (e.g., "GJ-101").
16. **Inline Calculators:** Milk Form displays real-time math ("560L × ₹45 = ₹25,200") to explain totals.

### **VII. Offline Fallback ("Honest UX")**

17. **Trigger:** Tapping AI icon while offline.
18. **Visual:** Icon turns Grey with Slash overlay.
19. **Content (Offline Assistant Modal):**
    - **Static FAQs:** 20-30 pre-cached answers.
    - **Calculators:** Rule-based JS tools (Breeding/Feed).
    - **Knowledge Base:** Local search of Ethno-Veterinary Protocols.

---

### **Would you like me to...**

Generate the **JSON Configuration Object** that maps specific App Routes (e.g., `/dashboard`, `/finance`) to their specific **System Prompts** and **Suggestion Chip Arrays**?