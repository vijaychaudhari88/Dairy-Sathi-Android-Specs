**Context Status Before Response:**

- **Consumed:** \~134,500 tokens (70.3%)
- **Remaining:** \~56,500 tokens (29.7%)

---

# DESIGN\_SYSTEM.md

# Dairy Sathi Design System v1.0

**Progressive Web Application for Rural Dairy Farming**

## Document Overview

This design system establishes the visual language, component specifications, and interaction patterns for Dairy Sathi. It is optimized for rural Gujarat's environmental constraints: intense sunlight, low-light barn conditions, gloved hands, and users with varying digital literacy.

**Philosophy:** Field-First Design - Every decision prioritizes usability in actual farm conditions over aesthetic trends.

---

## 1. Color System

### 1.1 Theme Architecture

**Primary Themes:**

- **Sunlight Mode:** High-contrast for outdoor visibility (default 6 AM - 8 PM)
- **Night Vision Mode:** Red monochrome for scotopic vision preservation (4-6 AM, manual toggle)
- **Standard Mode:** Balanced for indoor office use (Settings option)

### 1.2 Sunlight Mode Palette (Default)

**Foundation Colors:**

```css
--surface-primary: #FFFFFF;        /* Pure white - maximum reflectance */
--surface-secondary: #F8FAFC;      /* Cool white - cards */
--surface-tertiary: #F1F5F9;       /* Light grey - disabled states */

--border-default: #E2E8F0;         /* Subtle separation */
--border-strong: #CBD5E1;          /* Emphasized boundaries */

--text-primary: #1A1A1A;           /* Near black - 19:1 contrast */
--text-secondary: #334155;         /* Slate - 8:1 contrast */
--text-tertiary: #64748B;          /* Medium grey - labels only */
--text-inverse: #FFFFFF;           /* On dark backgrounds */
```

**Brand & Action Colors:**

```css
--brand-primary: #2E7D32;          /* Forest green - nature, trust */
--brand-secondary: #1976D2;        /* Industrial blue - reliability */

--action-primary: #FF6D00;         /* Safety orange - high visibility */
--action-hover: #F57C00;           /* Darker orange - hover state */
--action-pressed: #E65100;         /* Darkest orange - active state */

--action-secondary: #0284C7;       /* Sky blue - less critical actions */
--action-secondary-hover: #0369A1; /* Darker blue - hover */
```

**Semantic Status Colors:**

```css
/* Biological States */
--status-healthy: #2E7D32;         /* Forest green - productive */
--status-heat: #C2185B;            /* Hot pink - breeding attention */
--status-pregnant: #4CAF50;        /* Leaf green - confirmed pregnancy */
--status-dry: #6A1B9A;             /* Deep purple - non-lactating */
--status-sick: #D32F2F;            /* Signal red - health alert */

/* Alert Priorities */
--alert-critical: #D32F2F;         /* Signal red - immediate action */
--alert-warning: #FFC107;          /* Amber - attention needed */
--alert-info: #0288D1;             /* Blue - informational */
--alert-success: #388E3C;          /* Green - positive confirmation */

/* Financial */
--financial-income: #2E7D32;       /* Green - money received */
--financial-expense: #D32F2F;      /* Red - money spent */
--financial-pending: #FFC107;      /* Amber - awaiting payment */
```

### 1.3 Night Vision Mode Palette

**Monochromatic Red Scheme:**

```css
--night-background: #000000;       /* True black - OLED pixel off */
--night-surface: #0A0000;          /* Near black - subtle elevation */

--night-text-primary: #FF0000;     /* Pure red - maximum visibility */
--night-text-secondary: #CC0000;   /* Dimmed red - hierarchy */
--night-text-tertiary: #990000;    /* Dark red - disabled */

--night-action: #FF3333;           /* Bright red - actionable */
--night-border: #660000;           /* Dark red - subtle separation */
```

**Activation Logic:**

```javascript
// Auto-activate 4-6 AM local time
if (currentHour >= 4 && currentHour < 6) {
  theme = 'night-vision';
}

// Manual override: Settings → Display → Night Vision Mode
// Persists in localStorage: dairy_sathi_night_mode
```

### 1.4 Color Usage Rules

**DO:**

- Use `--action-primary` (orange) for FABs and primary CTAs
- Use semantic colors consistently (green = healthy, red = critical)
- Maintain 7:1 contrast ratio for critical data (cow tags, amounts)
- Use `--text-primary` for all body text in sunlight mode

**DON'T:**

- Never use light grey (#9CA3AF or lighter) for text in sunlight mode
- Never mix semantic meanings (red for both "danger" and "save button")
- Never use gradients or transparency on critical action buttons
- Never use pure white text on light backgrounds

---

## 2. Typography System

### 2.1 Type Scale

**Font Families:**

```css
--font-primary: 'Inter', 'Roboto', -apple-system, BlinkMacSystemFont, sans-serif;
--font-data: 'Roboto Mono', 'JetBrains Mono', 'Courier New', monospace;
--font-gujarati: 'Noto Sans Gujarati', 'Mukta', sans-serif;
```

**Mobile Scale (sp = scale-independent pixels):**

```css
--text-xs: 12sp;      /* Timestamps, captions */
--text-sm: 14sp;      /* Labels, secondary info */
--text-base: 18sp;    /* Body text - increased for outdoor */
--text-lg: 20sp;      /* Section headers */
--text-xl: 24sp;      /* Critical data (cow tags, amounts) */
--text-2xl: 32sp;     /* Screen titles */
--text-3xl: 40sp;     /* Hero numbers (dashboard KPIs) */
```

**Desktop Scale (px):**

```css
--text-xs: 12px;
--text-sm: 14px;
--text-base: 16px;    /* Desktop body text */
--text-lg: 18px;
--text-xl: 20px;
--text-2xl: 24px;
--text-3xl: 30px;
--text-4xl: 36px;
```

**Font Weights:**

```css
--weight-regular: 400;   /* Body text, labels */
--weight-medium: 500;    /* Emphasized text, buttons */
--weight-semibold: 600;  /* Section headers */
--weight-bold: 700;      /* Critical data, alerts */
```

### 2.2 Typography Usage Matrix

| Context | Size | Weight | Color | Font |
| --- | --- | --- | --- | --- |
| Screen Title | text-2xl | semibold | text-primary | primary |
| Section Header | text-lg | semibold | text-primary | primary |
| Body Text | text-base | regular | text-primary | primary |
| Label/Caption | text-sm | medium | text-secondary | primary |
| Cow Tag/ID | text-xl | bold | text-primary | primary |
| Milk Quantity | text-xl | bold | text-primary | **data** |
| Financial Amount | text-xl | bold | text-primary | **data** |
| Table Numbers | text-base | medium | text-primary | **data** |
| Timestamp | text-xs | regular | text-tertiary | primary |
| Button Text | text-base | medium | text-inverse | primary |
| Gujarati UI | text-base | medium | text-primary | gujarati |

**Critical Rule:** All tabular data (milk records, financial tables) MUST use `--font-data` (monospace) to ensure decimal alignment.

### 2.3 Line Height & Spacing

```css
--leading-tight: 1.25;    /* Headlines */
--leading-normal: 1.5;    /* Body text */
--leading-relaxed: 1.75;  /* Long-form content */

--tracking-tight: -0.02em; /* Large headings */
--tracking-normal: 0;      /* Body text */
--tracking-wide: 0.02em;   /* Uppercase labels */
```

### 2.4 Accessibility Standards

**Minimum Contrast Ratios (WCAG AAA):**

- Body text: 7:1 (18sp+)
- Large text: 4.5:1 (24sp+ bold or 32sp+ regular)
- Critical data: 7:1 always

**Dynamic Type Support:**

- All layouts must support 200% text scaling
- Test at: Settings → Accessibility → Large Text → Maximum
- Button labels must not wrap at 150% scale

---

## 3. Spacing & Layout

### 3.1 Spacing Scale

```css
--space-1: 4px;      /* Tight spacing */
--space-2: 8px;      /* Close relationship */
--space-3: 12px;     /* Related elements */
--space-4: 16px;     /* Default spacing */
--space-5: 20px;     /* Loose relationship */
--space-6: 24px;     /* Section separation */
--space-8: 32px;     /* Major sections */
--space-10: 40px;    /* Screen padding (desktop) */
--space-12: 48px;    /* Large gaps */
--space-16: 64px;    /* Hero spacing */
```

**Usage Rules:**

- Card padding: `--space-4` (mobile), `--space-6` (desktop)
- Element margin: `--space-4` default
- Section gaps: `--space-8`
- Screen padding: `--space-4` (mobile), `--space-6` (tablet), `--space-10` (desktop)

### 3.2 Touch Target Sizes

**Critical Specification (Gloved-Hand Optimized):**

```css
--tap-minimum: 60dp;     /* Minimum interactive area */
--tap-critical: 72dp;    /* Save, Submit, Confirm, Delete */
--tap-spacing: 16dp;     /* Buffer between tap targets */
--tap-fab: 64dp;         /* Floating Action Button */
--tap-fab-mini: 48dp;    /* Secondary FAB */
```

**Examples:**

- Standard button: 60dp height × 100% width
- Icon button: 60dp × 60dp
- List item: 72dp minimum height
- Primary action button: 72dp height × 100% width
- Checkbox/Radio: 60dp tap area (24dp visible icon)

**Critical Rule:** All interactive elements within 60dp of each other MUST have 16dp non-interactive buffer.

### 3.3 Corner Radius

```css
--radius-sm: 4px;      /* Chips, badges */
--radius-md: 8px;      /* Cards, buttons */
--radius-lg: 12px;     /* Modals, bottom sheets */
--radius-xl: 16px;     /* Large cards (desktop) */
--radius-full: 9999px; /* Pills, circular elements */
```

### 3.4 Elevation & Shadows

**Sunlight Mode (Reduced Shadows):**

```css
--shadow-sm: 0 1px 2px rgba(0,0,0,0.05);
--shadow-md: 0 4px 6px rgba(0,0,0,0.1);
--shadow-lg: 0 10px 15px rgba(0,0,0,0.1);
--shadow-xl: 0 20px 25px rgba(0,0,0,0.15);
```

**Usage:** Prefer borders over shadows in sunlight mode. Use shadows only for modals/dialogs.

**Night Vision Mode:** NO shadows - use borders only.

---

## 4. Iconography

### 4.1 Icon Style Guidelines

**Design Principles:**

- **Filled:** Active/selected states (easier to see in sunlight)
- **Outlined:** Inactive/unselected states (2px stroke minimum)
- **Size:** 24px standard, 32px for primary actions
- **Color:** Inherit from parent text color
- **Touch area:** Always 60dp minimum

### 4.2 Core Icon Set

**Domain-Specific Icons (Custom Required):**

```
Navigation & Core:
├─ home (filled/outline) - Dashboard
├─ cow-head (filled/outline) - Animal profile/herd
├─ list-check - Tasks/Alerts
├─ calendar - Breeding/Events
├─ rupee-circle - Financial
├─ settings - Settings
└─ help-circle - Help/Support

Animal States:
├─ cow-pregnant - Pregnancy status
├─ cow-heat - Heat detection (flame icon)
├─ cow-dry - Dry period (moon icon)
├─ cow-sick - Health alert (medical cross)
└─ cow-calf - Calving

Actions:
├─ milk-drop (filled) - Production recording
├─ syringe - Health treatment
├─ dna-helix - Breeding/Genetics
├─ tag-scan - Tag scanning
├─ camera - Photo capture
├─ microphone - Voice input
└─ qr-code - QR scanning

Data Types:
├─ chart-line - Analytics/Graphs
├─ file-text - Reports
├─ download - Export
├─ upload - Import
├─ sync - Sync status
└─ alert-triangle - Warning

Status Indicators:
├─ check-circle (green) - Success
├─ alert-circle (amber) - Warning
├─ x-circle (red) - Error
└─ info-circle (blue) - Information
```

**Icon Library:** Lucide React 0.263+ with custom SVG additions

### 4.3 Icon Usage Rules

**DO:**

- Use filled icons for current/active states
- Use 32px icons for primary FAB actions
- Pair icons with text labels for critical actions
- Use consistent icons across the app (milk drop = production always)

**DON'T:**

- Mix icon styles (outlined + filled) in same context
- Use icons alone without labels for complex actions
- Use red icons for non-critical actions
- Shrink icons below 24px

---

## 5. Component Library

### 5.1 Buttons

**Primary Action Button:**

```
Height: 72dp
Background: --action-primary (#FF6D00)
Text: --text-inverse, --text-base, --weight-medium
Radius: --radius-md
Shadow: --shadow-md (sunlight), none (night)
Min Width: 120dp
Touch Area: Full button + 16dp margin

States:
- Default: Orange
- Hover: Darken 10%
- Pressed: Darken 20% + scale(0.98)
- Disabled: Opacity 0.4
```

**Secondary Action Button:**

```
Height: 60dp
Background: --surface-primary
Border: 2px solid --action-secondary
Text: --action-secondary
Radius: --radius-md

Use: Cancel, alternative actions
```

**Icon Button:**

```
Size: 60dp × 60dp
Background: transparent
Icon: 24px, --text-secondary
Touch Area: 60dp circle

States:
- Default: Grey icon
- Hover: Light grey background circle
- Pressed: Darker grey background + scale(0.95)
```

**Floating Action Button (FAB):**

```
Size: 64dp diameter
Background: --action-primary
Icon: 32px, white
Elevation: --shadow-xl
Position: Fixed bottom-right (16dp margin)

Animation: Scale up on scroll down, scale down on scroll up
Haptic: Medium vibration on tap
```

### 5.2 Input Fields

**Text Input:**

```
Height: 60dp minimum
Padding: 16dp horizontal
Border: 2px solid --border-default
Radius: --radius-md
Font: --text-base, --font-primary

States:
- Focus: Border --action-primary, show label above
- Error: Border --alert-critical, show error text below
- Disabled: Background --surface-tertiary, opacity 0.6

Label: --text-sm, --text-secondary, positioned above field
```

**Numeric Stepper:**

```
Layout: [- Button] [Value Display] [+ Button]
Button Size: 60dp × 60dp each
Value Display: 48px bold, centered, min-width 80dp
Border: 2px solid between elements

Use: Body condition score, calving ease (1-5 scales)
Advantage: No keyboard, glove-friendly
```

**Date Picker:**

```
Trigger: 60dp height button showing selected date
Format: DD/MM/YYYY (Indian standard) or user preference
Quick Select: [Today] [Yesterday] [Tomorrow] chips below picker
Calendar: Large touch targets (48dp date cells)
```

**Voice Input Field:**

```
Layout: Standard text field + microphone button (60dp)
Recording State: Red pulsing waveform visualization below field
Feedback: Haptic buzz on start/stop
Transcription: Auto-populate field, allow manual edit
Error: "Voice input requires internet" clear message
```

### 5.3 Selection Controls

**Checkbox:**

```
Visible Size: 24px
Touch Area: 60dp × 60dp
Border: 2px, --border-strong
Checked: Fill --action-primary, white checkmark
Label: --text-base, 16dp left margin, wraps if needed
```

**Radio Button:**

```
Visible Size: 24px circle
Touch Area: 60dp × 60dp
Border: 2px, --border-strong
Selected: Inner circle 12px, --action-primary
Label: --text-base, 16dp left margin
```

**Toggle Switch:**

```
Track: 52dp × 32dp
Thumb: 28dp circle
Active: --action-primary track, white thumb
Inactive: --border-strong track, grey thumb
Touch Area: 60dp × 60dp centered on switch
```

**Choice Chips:**

```
Height: 48dp
Padding: 16dp horizontal
Background: --surface-secondary (unselected)
Background: --action-primary (selected)
Text: --text-base, --weight-medium
Radius: --radius-full (pill shape)
Touch Area: Full chip + 8dp margin

Use: Gender (Male/Female), Yes/No choices
```

### 5.4 Cards & Containers

**Standard Card:**

```
Background: --surface-primary
Border: 1px solid --border-default (sunlight mode)
Radius: --radius-md
Padding: --space-4
Margin: --space-4 bottom
Shadow: --shadow-sm (optional, desktop only)

Touch: Entire card tappable if interactive
Hover (desktop): Elevate --shadow-md
```

**Animal Card (List Item):**

```
Height: 96dp minimum (to accommodate 60dp touch targets)
Layout: [Avatar 64px] [Content] [Chevron/Actions]
Avatar: Circular photo or cow icon
Content: 
  - Cow Tag: --text-xl, --weight-bold
  - Status chips: 32dp height pills
  - Last event: --text-sm, --text-secondary
Swipe: Right = Healthy (green), Left = Flag (red)
```

**Status Chip/Badge:**

```
Height: 32dp
Padding: 8dp horizontal
Background: Semantic color at 20% opacity
Text: Semantic color at 100%, --text-sm, --weight-medium
Radius: --radius-sm
Icon: 16px left-aligned (optional)

Examples:
- Pregnant: Light green background, dark green text, + icon
- Heat: Light pink background, hot pink text, flame icon
- Dry: Light purple background, deep purple text, moon icon
```

**Alert Banner (Critical):**

```
Width: 100% screen width
Height: 60dp minimum
Background: --alert-critical
Text: --text-inverse, --text-base, --weight-bold
Icon: 24px warning triangle, white, left-aligned
Position: Sticky top of screen
Dismiss: X button 60dp × 60dp right-aligned

Use: Milk withholding, quarantine alerts
Text: "⚠ DO NOT MILK - Antibiotic Withdrawal: 2 days remaining"
```

### 5.5 Lists & Tables

**List Item:**

```
Height: 72dp minimum (swipe + tap targets)
Padding: 16dp horizontal, 12dp vertical
Border-bottom: 1px solid --border-default
Touch: Full-width tappable

Swipe Actions:
- Swipe Right: Green background, checkmark icon, "Mark Reviewed"
- Swipe Left: Red background, flag icon, "Flag for Attention"
- Swipe Distance: 80dp to trigger action
```

**Data Table (Desktop):**

```
Header Row: 56dp height, --surface-secondary background
Data Row: 60dp height, zebra stripe (alternate --surface-primary/secondary)
Font: --font-data (monospace) for numeric columns
Header: Sortable (caret icons), sticky on scroll
First Column: Frozen/sticky (Cow ID)

Actions: Inline icon buttons 48dp or row selection checkboxes
```

**Virtual Scroll List:**

```
Library: react-window 1.8+
Visible Items: 10-15 rows
Row Height: 72dp (animal list), 96dp (detailed cards)
Performance: 60fps scrolling for 1000+ items
Trigger: Use when list >50 items
```

### 5.6 Navigation Components

**Bottom Navigation Bar (Mobile):**

```
Height: 64dp (56dp bar + 8dp safe area)
Background: --surface-primary
Border-top: 1px solid --border-default
Shadow: --shadow-lg

Layout: 5 items evenly distributed
Item Size: 60dp tap area vertical
Icon: 24px
Label: --text-xs, always visible (no auto-hide)
Selected: --action-primary icon + label
Unselected: --text-tertiary icon + label

Items: [Dashboard] [Animals] [FAB +] [Alerts] [More]
```

**Top App Bar:**

```
Height: 64dp
Background: --surface-primary
Title: --text-xl, --weight-semibold, left-aligned
Actions: 48dp icon buttons, right-aligned
Back: 48dp icon button, left-aligned (when applicable)
Elevation: --shadow-sm

Sync Status: Icon + badge, right side before actions
- Green check: Synced
- Amber spinner: Syncing (with count badge "3")
- Grey cloud-slash: Offline
```

**Tab Bar:**

```
Height: 48dp
Background: --surface-primary
Border-bottom: 2px solid --border-default
Tab Width: 120dp minimum, equal distribution
Active: --action-primary bottom border (4px)
Inactive: --text-secondary, no border

Touch: Full tab height + 8dp top/bottom buffer
Scrollable: Horizontal scroll if >4 tabs
```

**Floating Action Button (FAB):**

```
Primary FAB: 64dp, --action-primary, bottom-right (16dp margin)
Mini FAB: 48dp, --action-secondary, contextual positions
Extended FAB: 64dp height, 120dp+ width, icon + text label

Animation: 
- Scroll up: Scale up (1.0)
- Scroll down: Scale down (0.0) - hides on content scroll
- Press: Scale(0.95) + ripple effect
```

### 5.7 Feedback Components

**Toast/Snackbar:**

```
Position: Bottom-center, 16dp above bottom nav
Width: 90% screen (max 480dp)
Height: 60dp minimum
Background: --text-primary (dark), --text-inverse (light)
Text: --text-base, --text-inverse
Radius: --radius-md
Duration: 3 seconds (info), 5 seconds (action)
Action Button: [UNDO] or [VIEW], right-aligned, 60dp height

Use: "Record saved", "Sync complete", "Photo uploaded"
```

**Dialog/Modal:**

```
Width: 90% screen (max 400dp mobile, 600dp desktop)
Background: --surface-primary
Radius: --radius-lg
Padding: --space-6
Shadow: --shadow-xl
Overlay: rgba(0,0,0,0.5) - dims background

Header: --text-xl, --weight-semibold, --space-4 bottom
Content: --text-base, --leading-normal
Actions: Bottom-aligned, 72dp height buttons
  - Destructive action: Left (e.g., Delete)
  - Primary action: Right (e.g., Save)
  - Cancel: Secondary button style

Dismiss: Tap overlay or [X] button (60dp top-right)
```

**Bottom Sheet:**

```
Position: Slides up from bottom
Max Height: 80% screen
Background: --surface-primary
Handle: 32dp × 4dp grey bar, centered top, 8dp margin
Radius: --radius-lg top corners only
Padding: --space-4
Shadow: --shadow-xl

Dismiss: Swipe down or tap overlay
Use: Contextual menus, filter panels, quick actions
```

**Progress Indicators:**

```
Circular Spinner:
- Size: 48dp
- Stroke: 4px, --action-primary
- Animation: Rotate 360deg, 1s duration, infinite

Linear Progress:
- Height: 4px
- Background: --surface-tertiary
- Foreground: --action-primary
- Width: 100%
- Use: Upload progress, sync status

Skeleton Loader:
- Replicate content shape
- Animated gradient: Light grey shimmer left-to-right
- Duration: 1.5s, infinite
- Use: While loading lists, cards
```

### 5.8 Sync & Offline Components

**Sync Status Indicator:**

```
Location: Top app bar, right side
Size: 32px icon + optional badge

States:
✓ Synced: Green cloud-check icon
↻ Syncing: Amber cloud icon, rotating animation
  Badge: "3" (pending count) on cloud
✗ Offline: Grey cloud-slash icon
⚠ Error: Red cloud-exclamation icon

Tap Behavior: Opens sync status bottom sheet with details:
- Pending records by type (5 milk, 2 health, 1 animal)
- Last sync timestamp
- [Sync Now] manual button (72dp height)
- Sync settings link
```

**Conflict Resolution Dialog:**

```
Layout: Two-column comparison
Width: 95% screen (max 600dp)
Height: Auto, scrollable content

Column Headers:
- "Your Change" (left, --action-primary)
- "Server Version" (right, --text-secondary)

Differences: Highlighted in --alert-warning background (20% opacity)

Actions: 3 large buttons (72dp each), full width:
- [Keep Mine] --action-primary, top
- [Accept Server] --action-secondary, middle
- [View Details] --text-secondary, bottom

Fields Shown: Only differing fields, hide identical data
Example:
  Milk Quantity: Your: 15L | Server: 16L (highlighted)
  Date: 12/01/2026 (identical, not shown)
```

---

## 6. Animation & Motion

### 6.1 Animation Principles

**Field-First Motion:**

- **Fast:** Transitions must not delay critical workflows
- **Purposeful:** Animate to guide attention, not decorate
- **Subtle:** Reduced motion for battery/performance (rural devices)
- **Accessible:** Respect prefers-reduced-motion system setting

### 6.2 Duration Standards

```css
--duration-instant: 100ms;   /* Hover feedback */
--duration-fast: 200ms;      /* Button press, toggle */
--duration-base: 300ms;      /* Screen transitions, sheet slide */
--duration-slow: 500ms;      /* Complex layout changes */
```

### 6.3 Easing Functions

```css
--ease-in: cubic-bezier(0.4, 0, 1, 1);       /* Accelerating */
--ease-out: cubic-bezier(0, 0, 0.2, 1);      /* Decelerating */
--ease-in-out: cubic-bezier(0.4, 0, 0.2, 1); /* Smooth start/end */
--ease-bounce: cubic-bezier(0.68, -0.55, 0.265, 1.55); /* Playful */
```

### 6.4 Common Animations

**Button Press:**

```css
.button:active {
  transform: scale(0.98);
  transition: transform 100ms ease-out;
}
```

**FAB Scroll Hide:**

```css
/* Scroll down: hide FAB */
.fab.hide {
  transform: scale(0) translateY(100px);
  transition: transform 300ms ease-in;
}

/* Scroll up: show FAB */
.fab.show {
  transform: scale(1) translateY(0);
  transition: transform 300ms cubic-bezier(0, 0, 0.2, 1);
}
```

**Card Entry (List):**

```css
.card {
  animation: slide-up 300ms ease-out;
}

@keyframes slide-up {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
```

**Skeleton Shimmer:**

```css
.skeleton {
  background: linear-gradient(
    90deg,
    #e0e0e0 0%,
    #f0f0f0 50%,
    #e0e0e0 100%
  );
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  from { background-position: 200% 0; }
  to { background-position: -200% 0; }
}
```

**Voice Recording Waveform:**

```css
.waveform-bar {
  animation: pulse 0.8s ease-in-out infinite alternate;
}

@keyframes pulse {
  from { height: 20%; }
  to { height: 100%; }
}
```

### 6.5 Reduced Motion

**Accessibility Compliance:**

```css
@media (prefers-reduced-motion: reduce) {
  * {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}
```

**Respect User Preference:** Settings → Accessibility → Reduce Animations toggle

---

## 7. Responsive Layout

### 7.1 Breakpoints

```css
/* Mobile-first approach */
--screen-sm: 640px;   /* Large phone landscape */
--screen-md: 768px;   /* Tablet portrait */
--screen-lg: 1024px;  /* Tablet landscape, small laptop */
--screen-xl: 1280px;  /* Desktop */
--screen-2xl: 1536px; /* Large desktop */
```

### 7.2 Layout Grid

**Mobile (<640px):**

- Single column
- Full-width cards
- Padding: 16dp sides
- Stack all elements vertically

**Tablet (640-1024px):**

- 2-column grid for lists/cards
- Side-by-side forms (label | input)
- Padding: 24dp sides
- Bottom nav → Side nav (optional)

**Desktop (1024px+):**

- 3-column dashboard grid
- Sidebar always visible (240dp)
- Max content width: 1440px (centered)
- Padding: 40dp sides

### 7.3 Component Adaptations

**Animal Card:**

- Mobile: Vertical stack, 96dp height
- Tablet: Horizontal layout, 80dp height
- Desktop: Compact row, 64dp height + hover actions

**Form Layout:**

- Mobile: Full-width fields, vertical stack
- Tablet: 50/50 split (label left, input right)
- Desktop: 3-column grid (multiple fields per row)

**Dashboard:**

- Mobile: Vertical scroll, 1 widget per row
- Tablet: 2×2 grid
- Desktop: 3×3 bento grid, draggable widgets

---

## 8. Accessibility

### 8.1 WCAG Compliance

**Target Level:** AA minimum

**Context Status Before Response:**

- **Consumed:** \~134,500 tokens (70.3%)
- **Remaining:** \~56,500 tokens (29.7%)

---

## 8. Accessibility (Continued)

### 8.1 WCAG Compliance

**Target Level:** WCAG 2.1 Level AA minimum, AAA for critical data

**Contrast Requirements:**

```
Body Text (18sp+): 4.5:1 minimum (AA)
Critical Data (Cow tags, amounts): 7:1 minimum (AAA)
Large Text (24sp+ bold): 3:1 minimum (AA)
UI Components (borders, icons): 3:1 minimum (AA)
```

**Testing Tools:**

- Chrome DevTools → Lighthouse → Accessibility audit
- Color contrast analyzer: WebAIM Contrast Checker
- Manual verification in sunlight with actual device

### 8.2 Screen Reader Support

**Semantic HTML:**

```html
<!-- Correct structure -->
<header role="banner">
  <h1>Dashboard</h1>
</header>

<nav aria-label="Primary navigation">
  <button aria-label="Dashboard" aria-current="page">
    <HomeIcon aria-hidden="true" />
    <span>Dashboard</span>
  </button>
</nav>

<main role="main">
  <article aria-labelledby="cow-405-heading">
    <h2 id="cow-405-heading">Cow #405 - Ganga</h2>
    <!-- Content -->
  </article>
</main>
```

**ARIA Labels (Gujarati First):**

```javascript
// Buttons without visible text
<IconButton 
  aria-label="પ્રોફાઇલ સંપાદિત કરો" // Edit profile in Gujarati
  aria-label-en="Edit profile"
>
  <EditIcon />
</IconButton>

// Status announcements
<div 
  role="status" 
  aria-live="polite"
  aria-atomic="true"
>
  રેકોર્ડ સફળતાપૂર્વક સાચવ્યો // Record saved successfully
</div>

// Progress indicators
<div 
  role="progressbar" 
  aria-valuenow={progress}
  aria-valuemin="0"
  aria-valuemax="100"
  aria-label="અપલોડ પ્રગતિ" // Upload progress
/>
```

**Live Regions for Dynamic Updates:**

```javascript
// Alert count changes
<span 
  aria-live="polite" 
  aria-atomic="true"
  className="sr-only" // Screen reader only
>
  {alertCount} નવા ચેતવણીઓ // {count} new alerts
</span>

// Sync status changes
<span aria-live="assertive" aria-atomic="true">
  {syncStatus === 'syncing' && 'સમન્વયન... 3 બાકી'} // Syncing... 3 remaining
  {syncStatus === 'synced' && 'સંપૂર્ણ સમન્વયન'} // Fully synced
</span>
```

### 8.3 Keyboard Navigation

**Focus Management:**

```css
/* Visible focus indicator (AAA standard) */
*:focus-visible {
  outline: 3px solid var(--action-primary);
  outline-offset: 2px;
  border-radius: 4px;
}

/* Never remove focus outline */
*:focus:not(:focus-visible) {
  outline: none; /* Only remove for mouse users */
}
```

**Tab Order:**

```
Logical flow:
1. Skip to content link (for screen readers)
2. Top app bar actions (left to right)
3. Main content (top to bottom)
4. Bottom navigation (left to right)
5. FAB (last in order)

Skip Links (desktop):
<a href="#main-content" class="sr-only-focusable">
  મુખ્ય સામગ્રી પર જાઓ // Skip to main content
</a>
```

**Keyboard Shortcuts (Desktop):**

```
Global:
- Alt + D: Dashboard
- Alt + A: Animals (Herd)
- Alt + T: Tasks/Alerts
- Alt + S: Search
- Esc: Close dialog/sheet
- ?: Show keyboard shortcuts help

Navigation:
- Tab: Next element
- Shift + Tab: Previous element
- Enter/Space: Activate button
- Arrow keys: Navigate radio/checkbox groups

Lists:
- ↑/↓: Navigate list items
- Enter: Open item details
- Space: Select/deselect (multi-select)
```

### 8.4 Touch Accommodations

**Touch Target Minimum:** 60dp (enforcement via linting)

**Gesture Alternatives:**

```
Swipe actions: Always provide button alternative
- Swipe right = [Mark Reviewed] button
- Swipe left = [Flag] button

Pinch zoom: Provide +/- buttons alternative

Long press: Provide menu button alternative
```

**Voice Control Support:**

```javascript
// Descriptive button labels for voice commands
<Button 
  aria-label="પ્રાણીને દૂધ રેકોર્ડ કરો" // Record milk for animal
  data-voice-command="record milk" // English voice command
>
  દૂધ નોંધો // Record Milk
</Button>
```

### 8.5 Localization Accessibility

**RTL Support (Future - Urdu):**

```css
[dir="rtl"] {
  /* Automatic mirroring with logical properties */
  margin-inline-start: var(--space-4);
  padding-inline-end: var(--space-6);
  border-inline-start: 1px solid var(--border-default);
}

/* Directional icons flip automatically */
[dir="rtl"] .icon-chevron-right {
  transform: scaleX(-1);
}
```

**Gujarati Font Rendering:**

```css
/* Ensure proper conjunct rendering */
body {
  font-variant-ligatures: common-ligatures;
  text-rendering: optimizeLegibility;
  -webkit-font-smoothing: antialiased;
}

/* Gujarati-specific adjustments */
[lang="gu"] {
  font-family: 'Noto Sans Gujarati', 'Mukta', sans-serif;
  line-height: 1.6; /* Gujarati needs more vertical space */
}
```

---

## 9. Interaction Patterns

### 9.1 List Interactions

**Swipe Actions:**

```
Threshold: 80dp swipe distance to trigger
Visual feedback: Background color reveals during swipe
  - Right swipe: Green background + checkmark icon
  - Left swipe: Red background + flag icon
Haptic: Medium vibration on trigger threshold
Undo: Toast with [UNDO] button for 5 seconds

Implementation:
- Swipe speed: <300ms = instant action
- Swipe speed: >300ms = animated completion
- Cancel: Swipe back before releasing
```

**Pull to Refresh:**

```
Trigger: Pull down >100px on scrollable content
Visual: Circular spinner appears, stretches during pull
Haptic: Light vibration at trigger point
Animation: Spinner rotates during refresh (2-5 seconds)
Complete: Spinner shrinks, content updates, brief "તાજું" (Fresh) toast
```

**Infinite Scroll:**

```
Trigger: User scrolls to bottom 200px before end
Loader: Small spinner at bottom + "વધુ લોડ કરી રહ્યા છીએ..." (Loading more...)
Batch size: 20 items per load
End indicator: "બધા રેકોર્ડ લોડ થયા" (All records loaded)
Error: "વધુ લોડ કરવામાં નિષ્ફળ. ફરી પ્રયાસ કરો" + [Retry] button
```

### 9.2 Form Interactions

**Smart Defaults:**

```javascript
// Date fields default to today
<DatePicker defaultValue={new Date()} />

// Numeric fields pre-fill last value
<Input 
  type="number"
  defaultValue={lastMilkRecord?.quantity || ''}
  placeholder="દા.ત., 15" // e.g., 15
/>

// Species-specific breed lists
{species === 'Cow' && <BreedPicker breeds={cowBreeds} />}
{species === 'Buffalo' && <BreedPicker breeds={buffaloBreeds} />}
```

**Progressive Disclosure:**

```
Initial: Show only required fields (3-5 fields max)
[+ વધુ વિગતો ઉમેરો] button // Add more details
Expands: Optional fields appear with slide-down animation
Saves: Form remembers expanded state per user preference
```

**Validation Feedback:**

```
Timing:
- On blur: Validate individual field
- On submit: Validate all fields
- Real-time: For dependent fields (password strength)

Visual:
✓ Valid: Green border + checkmark icon (right)
✗ Invalid: Red border + error text below field
⚠ Warning: Amber border + warning text

Error Messages (Gujarati, natural language):
✗ "કૃપા કરીને ગાયનો ટેગ નંબર દાખલ કરો" // Please enter cow tag number
✗ "તારીખ ભવિષ્યમાં ન હોવી જોઈએ" // Date cannot be in future
✗ "દૂધનું પ્રમાણ 0 કરતાં વધારે હોવું જોઈએ" // Milk quantity must be greater than 0
```

**Autosave (Draft System):**

```
Trigger: Every 30 seconds of inactivity
Storage: localStorage with form ID key
Restore: "અધૂરો રેકોર્ડ શોધાયો. પુન:પ્રારંભ કરીએ?" (Incomplete record found. Resume?)
  [ફરી શરૂ કરો] (Start over) [ચાલુ રાખો] (Continue)
Cleanup: Delete draft on successful submit or after 7 days
```

### 9.3 Navigation Patterns

**Back Button Behavior:**

```
Priority:
1. Close bottom sheet/dialog (if open)
2. Exit search mode (if active)
3. Navigate to previous screen (history.back())
4. Exit app (if on Dashboard)

Confirmation on exit:
"ડેરી સાથી બંધ કરીએ?" (Close Dairy Sathi?)
[રદ કરો] (Cancel) [બહાર નીકળો] (Exit)
```

**Deep Linking:**

```
Supported URLs:
- /animal/{animalId} → Animal profile
- /alerts → Alerts dashboard
- /milk/record → Milk recording form (pre-opened)

From notifications:
Tap alert notification → Opens relevant animal profile
Tap sync complete → Opens synced records list
```

**Breadcrumb Navigation (Desktop):**

```
Structure: [Home] > [પશુઓ] > [દૂધિયા ગાયો] > [ગંગા #405]
Interaction: Tap any level to jump back
Current page: Bold, not clickable
Separator: Chevron icon (>) between levels
```

### 9.4 Contextual Actions

**Long Press Menu:**

```
Trigger: 500ms press on list item
Haptic: Medium vibration on menu open
Menu: Bottom sheet with large action buttons (72dp each)

Actions (Animal List):
- [પ્રોફાઇલ જુઓ] View Profile
- [તાવ નોંધો] Record Heat
- [સારવાર ઉમેરો] Add Treatment
- [ખસેડો] Move Location
- [શેર કરો] Share Details
- [રદ કરો] Cancel (grey, bottom)
```

**Quick Actions Bar:**

```
Location: Bottom of animal profile (sticky)
Layout: Horizontal scroll, 4-5 primary actions

Common Actions:
[દૂધ નોંધો] Record Milk (orange)
[તાવ નોંધો] Record Heat (pink)
[સારવાર] Treatment (red)
[વજન] Weight (blue)
[નોંધ] Note (grey)

Icon + Text: 24px icon above, --text-sm label below
Size: 80dp wide × 72dp height per action
```

**FAB Contextual Menu:**

```
Tap FAB: Opens radial menu or bottom sheet
Context-aware options:
- On Dashboard: [પ્રાણી ઉમેરો] [દૂધ નોંધો] [સૂચના જુઓ]
- On Animal List: [નવો પ્રાણી] [આયાત કરો] [ફિલ્ટર]
- On Health Records: [સારવાર] [રસીકરણ] [કૃમિનાશક]

Animation: Scale up from FAB center, stagger item appearance
```

### 9.5 Gesture Controls

**Pinch Zoom (Charts/Graphs):**

```
Support: Lactation curves, breeding wheel (future)
Range: 0.5x to 3x zoom
Reset: Double-tap to reset to 1x
Pan: Two-finger drag to pan when zoomed
```

**Swipe Between Tabs:**

```
Horizontal swipe: Switch tabs (if <5 tabs)
Direction: Left = next tab, Right = previous tab
Visual: Tabs slide with finger, rubber-band at edges
Velocity: Fast swipe = skip to next tab instantly
```

**Pull Down to Dismiss (Sheets):**

```
Bottom Sheet: Pull down handle to dismiss
Threshold: 30% of sheet height
Snap: Slow drag snaps back, fast drag dismisses
Visual: Sheet opacity decreases during drag
```

---

## 10. Data Visualization

### 10.1 Chart Specifications

**Line Chart (Lactation Curve - Future):**

```
Library: Recharts 2.10+ (lazy-loaded)
Dimensions: 
  - Mobile: 100% width × 240px height
  - Desktop: 600px width × 320px height

Axes:
  X: Days in Milk (0-305), --text-sm, --font-data
  Y: Liters/day, --text-sm, --font-data

Lines:
  Current lactation: 3px, --action-primary
  Previous lactation: 2px dashed, --text-tertiary
  Herd average: 2px, --status-warning

Data points: 6px circles on current line
Tooltip: Show on tap/hover, --text-base values
Grid: Light grey (--border-default), dashed

Annotations: Vertical lines for events (heat, treatment)
```

**Bar Chart (Milk Production Comparison):**

```
Bars: 40dp width, 8dp radius top corners
Colors: Gradient --action-primary to --action-secondary
Spacing: 16dp between bars
Labels: Above bar, --text-sm, --weight-bold
X-axis: Animal names/tags, rotated 45° if needed
Y-axis: Liters, 0-based scale
```

**Donut Chart (Herd Status Distribution):**

```
Size: 200px × 200px (mobile), 280px × 280px (desktop)
Stroke width: 40px
Colors: Semantic status colors
  - Lactating: Green
  - Dry: Purple  
  - Pregnant: Light green
  - Sick: Red
Center text: Total count, --text-3xl, --weight-bold
Legend: Below chart, colored squares + labels
Interactive: Tap segment to filter list
```

### 10.2 Dashboard Widgets

**KPI Card:**

```
Size: 160dp × 120dp minimum
Background: --surface-primary
Border: 1px solid --border-default
Radius: --radius-md

Layout:
- Icon: 32px, top-left, semantic color
- Label: --text-sm, --text-secondary, below icon
- Value: --text-3xl, --weight-bold, center
- Trend: Small arrow + percentage, --text-sm

Example: Total Milk Today
Icon: Milk drop (green)
Value: 450 ℓ
Trend: ↑ 5% (green)
```

**Alert Count Badge:**

```
Position: Top-right of icon/avatar
Size: 24px × 24px minimum
Background: --alert-critical (red)
Text: White, --text-xs, --weight-bold, centered
Border: 2px white outline
Max display: "99+" if count >99

Zero state: Badge hidden completely
```

**Timeline (Activity Feed):**

```
Layout: Vertical list, chronological (newest top)
Item height: 80dp minimum

Structure per item:
- Timestamp: Top-left, --text-xs, --text-tertiary
- Icon: 40dp circle, left, semantic color background
- Content: Two lines (title + details), --text-base
- Action: Chevron right, 48dp tap target

Grouping: "આજે" (Today), "ગઈકાલે" (Yesterday), Date headers
Separator: 1px line between items
```

---

## 11. Error States & Empty States

### 11.1 Error Messages

**Network Error:**

```
Visual: Cloud-slash icon 64px, grey
Heading: "કનેક્શન ઉપલબ્ધ નથી" (No connection)
Message: "તમારું ડેટા સ્થાનિક રીતે સાચવવામાં આવ્યું છે અને ઓનલાઇન આવે ત્યારે સમન્વયન થશે."
  (Your data is saved locally and will sync when online)
Action: [ફરી પ્રયાસ કરો] Retry button (60dp)

Location: Center of screen, replaces content
Color: --text-secondary, non-alarming
```

**Sync Error:**

```
Visual: Amber exclamation triangle 64px
Heading: "સમન્વયન સમસ્યા" (Sync problem)
Message: "3 રેકોર્ડ સમન્વયન થયા નથી. કનેક્શન તપાસો અને ફરી પ્રયાસ કરો."
  (3 records not synced. Check connection and retry)
Action: [વિગતો જુઓ] View Details (opens list of failed records)
Action: [હવે સમન્વયન કરો] Sync Now (72dp, orange)

Persistence: Sticky banner until resolved
```

**Form Validation Error:**

```
Visual: Red X icon inline with field
Message: Below field, red text, --text-sm
Examples:
  "આ ક્ષેત્ર આવશ્યક છે" (This field is required)
  "અમાન્ય ટેગ નંબર" (Invalid tag number)
  "તારીખ ભવિષ્યમાં ન હોવી જોઈએ" (Date cannot be in future)

Auto-clear: Error clears on valid input
Focus: Auto-focus first error field on submit
```

**Data Not Found (404):**

```
Visual: Empty box icon 64px, grey
Heading: "રેકોર્ડ મળ્યો નહીં" (Record not found)
Message: "આ પ્રાણી કાઢી નાખ્યો છે અથવા તમારા પાસે ઍક્સેસ નથી."
  (This animal was deleted or you don't have access)
Action: [પાછા જાઓ] Go Back (to list)

No retry: Not a transient error
```

### 11.2 Empty States

**No Animals Yet:**

```
Visual: Cow illustration 120px, friendly style
Heading: "તમારા પ્રાણીઓ ઉમેરો" (Add your animals)
Message: "તમારા ખેતરમાં તમારા પ્રથમ પ્રાણીને ઉમેરીને શરૂ કરો."
  (Start by adding your first animal to your farm)
Action: [પ્રાણી ઉમેરો] Add Animal (large, 72dp, orange)

Location: Center of screen
Style: Encouraging, non-judgmental tone
```

**No Alerts:**

```
Visual: Green checkmark circle 80px
Heading: "બધું સારું છે!" (All good!)
Message: "હાલમાં કોઈ ચેતવણીઓ નથી."
  (No alerts at the moment)
Secondary: "તમારી આગલી મુલાકાત: બીજું શું કરવું?" + task suggestions

Style: Positive reinforcement
```

**No Search Results:**

```
Visual: Magnifying glass icon 64px
Heading: "કોઈ પરિણામો મળ્યા નથી" (No results found)
Message: "'[search term]' માટે કોઈ પ્રાણી મળ્યા નથી"
  (No animals found for '[search term]')
Suggestion: "સ્પેલિંગ તપાસો અથવા નવી શોધ પ્રયાસ કરો"
  (Check spelling or try new search)

Action: [શોધ સાફ કરો] Clear Search
```

**No Internet (Offline):**

```
Visual: Plug disconnected icon 64px, grey
Heading: "ઓફલાઇન મોડ" (Offline mode)
Message: "તમે ઓફલાઇન કામ કરી શકો છો. ઓનલાઇન આવે ત્યારે ડેટા સમન્વયન થશે."
  (You can work offline. Data will sync when online)
Features: List what still works (view records, add new records)

Style: Informative, not blocking
Permanent indicator: Grey cloud-slash in header
```

---

## 12. Voice Interface Design

### 12.1 Voice Input States

**Inactive State:**

```
Visual: Microphone icon, --text-secondary
Size: 48dp button in input field (right side)
Label: "અવાજથી નોંધો" (Record by voice) tooltip
```

**Listening State:**

```
Visual: Red pulsing microphone icon + waveform
Waveform: 5 vertical bars, animated based on audio level
Background: Light red (#FFEBEE) sheet behind field
Text: "સાંભળી રહ્યું છું..." (Listening...) --text-base
Cancel: [બંધ કરો] Stop button (60dp)

Audio feedback: Beep sound on activation
```

**Processing State:**

```
Visual: Spinner + microphone icon
Text: "પ્રક્રિયા કરી રહ્યું છું..." (Processing...)
Duration: Typically 1-3 seconds
```

**Transcription Display:**

```
Visual: Text appears in input field with grey background
Edit: User can tap to edit with keyboard
Confidence: Low confidence words underlined (amber)
Confirm: [સાચું છે] Correct button to finalize

Error Handling:
"સમજાયું નહીં. કૃપા કરીને ફરી પ્રયાસ કરો." (Didn't understand. Please try again)
[ફરી બોલો] Speak Again | [ટાઇપ કરો] Type Instead
```

### 12.2 Voice Commands (Future Enhancement)

**Command Structure:**

```
Format: [Action] [Entity] [Value]

Examples:
"પ્રાણી દૂધ નોંધો 405 પંદર લિટર"
(Record milk animal 405 fifteen liters)

"તાવ નોંધો ગંગા"
(Record heat Ganga)

"સારવાર ઉમેરો 102"
(Add treatment 102)
```

**Confirmation Requirement:**

```
System reads back: "405 માટે 15 લિટર દૂધ નોંધવામાં આવ્યું. ખાતરી કરો?"
  (Recorded 15 liters milk for 405. Confirm?)

User responds: "હા" (Yes) or "ના" (No)
Visual: Large [હા]/[ના] buttons also shown

Timeout: 10 seconds, then auto-cancels
```

### 12.3 Voice Accessibility

**Offline Limitation:**

```
Status: Voice input ONLY works online
Indicator: Grey microphone when offline + disabled state
Tap message: "અવાજ દાખલ કરવા માટે ઇન્ટરનેટ જરૂરી છે"
  (Internet required for voice input)

Alternative: Always show keyboard option
Never block: User can still type everything manually
```

**Language Detection:**

```
Auto-detect: System uses user's app language setting
Gujarati app → Gujarati speech recognition
Hindi app → Hindi speech recognition
English app → English speech recognition

No mixing: Single language per input session
```

---

## 13. Implementation Guidelines

### 13.1 Component Naming Convention

**File Structure:**

```
src/
├── components/
│   ├── ui/              # Base components
│   │   ├── Button.jsx
│   │   ├── Input.jsx
│   │   ├── Card.jsx
│   ├── animals/         # Feature components
│   │   ├── AnimalCard.jsx
│   │   ├── AnimalList.jsx
│   ├── milk/
│   │   ├── ProductionForm.jsx
│   ├── shared/          # Shared patterns
│       ├── StatusChip.jsx
│       ├── SyncIndicator.jsx
```

**Component Naming:**

- PascalCase for components: `AnimalCard`, `ProductionForm`
- camelCase for utilities: `formatMilkVolume`, `calculateDaysInMilk`
- kebab-case for CSS classes: `.animal-card`, `.sync-indicator`
- SCREAMING\_SNAKE\_CASE for constants: `TAP_MINIMUM`, `ACTION_PRIMARY`

### 13.2 CSS Architecture

**Approach:** Tailwind CSS utility-first with custom design tokens

**Custom Tokens:**

```css
/* tailwind.config.js */
module.exports = {
  theme: {
    extend: {
      colors: {
        'action-primary': '#FF6D00',
        'status-healthy': '#2E7D32',
        'status-heat': '#C2185B',
        /* ... all design tokens */
      },
      spacing: {
        'tap-minimum': '60px',
        'tap-critical': '72px',
      },
      fontSize: {
        'xl-data': ['24px', { fontFamily: 'Roboto Mono' }],
      }
    }
  }
}
```

**Utility Classes:**

```css
/* Custom utilities for field-specific needs */
.sunlight-text {
  @apply text-gray-900 font-semibold;
  text-shadow: 0 0 1px rgba(0,0,0,0.1);
}

.night-vision {
  @apply bg-black text-red-600;
}

.tap-target {
  @apply min-h-[60px] min-w-[60px] flex items-center justify-center;
}

.data-table {
  @apply font-mono tabular-nums;
}
```

### 13.3 State Management

**Context Providers:**

```javascript
// ThemeContext - Manages sunlight/night modes
<ThemeProvider>
  <App />
</ThemeProvider>

// SyncContext - Manages offline sync state
<SyncProvider>
  <DataComponents />
</SyncProvider>

// LanguageContext - Manages i18n state
<LanguageProvider>
  <LocalizedContent />
</LanguageProvider>
```

**State Structure:**

```javascript
// Theme state
{
  mode: 'sunlight' | 'night-vision' | 'standard',
  autoNightMode: boolean, // Auto-enable 4-6 AM
}

// Sync state
{
  status: 'synced' | 'syncing' | 'offline' | 'error',
  pendingCount: number,
  lastSyncTime: Date,
  errors: Array<SyncError>,
}
```

### 13.4 Performance Budgets

**Target Metrics:**

```
First Contentful Paint: <1.5s
Largest Contentful Paint: <2.5s
Time to Interactive: <3.0s
Cumulative Layout Shift: <0.1
First Input Delay: <100ms

Bundle Size:
- Initial JS: <200KB gzipped
- Initial CSS: <50KB gzipped
- Images: WebP, lazy-loaded
- Fonts: Subset Gujarati glyphs only
```

**Code Splitting:**

```javascript
// Lazy load heavy features
const BreedingWheel = lazy(() => import('./BreedingWheel'));
const LactationChart = lazy(() => import('./LactationChart'));
const ReportGenerator = lazy(() => import('./ReportGenerator'));

// Preload critical routes
<link rel="prefetch" href="/animals" />
<link rel="prefetch" href="/milk/record" />
```

### 13.5 Testing Requirements

**Visual Regression:**

```bash
# Test all themes
npm run test:visual -- --theme=sunlight
npm run test:visual -- --theme=night-vision

# Test all languages
npm run test:visual -- --lang=gu
npm run test:visual -- --lang=hi
npm run test:visual -- --lang=en
```

**Accessibility Testing:**

```bash
# Automated a11y checks
npm run test:a11y

# Keyboard navigation test
npm run test:keyboard

# Screen reader compatibility
npm run test:screen-reader
```

**Device Testing:**

```
Required Devices:
- Android (Budget): Redmi 9A (2GB RAM, 720p)
- Android (Mid): Samsung Galaxy M32 (6GB RAM, 1080p)
- iOS: iPhone SE 2020 (baseline iOS)
- Desktop: Chrome 1024x768 (minimum resolution)

Conditions:
- Bright sunlight (outdoor, 100,000 lux)
- Low light (barn, <50 lux)
- Gloved hands (cloth, leather)
- Poor network (2G speed simulation)
```

---

## 14. Design Tokens Reference

### 14.1 Complete Token List

````css
/* === COLORS === */

/* Surfaces */
--surface-primary: #FFFFFF;
--surface-secondary: #F8FAFC;
--surface-tertiary: #F1F5F9;

/* Borders */
--border-default: #E2E8F0;
--border-strong: #CBD5E1;

/* Text */
--text-primary: #1A1A1A;
--text-secondary: #334155;
--text-tertiary: #64748B;
--text-inverse: #FFFFFF;

/* Brand */
--brand-primary: #2E7D32;
--brand-secondary: #1976D2;

/* Actions */
--action-primary: #FF6D00;
--action-hover: #F57C00;
--action-pressed: #E65100;
--action-secondary: #0284C7;
--action-secondary-hover: #0369A1;

/* Status - Biological */
--status-healthy: #2E7D32;
--status-heat: #C2185B;
--status-pregnant: #


**Context Status:**
- **Consumed:** ~165,000 tokens (86.4%)
- **Remaining:** ~26,000 tokens (13.6%)

**⚠ Warning: Approaching context limit. Completing document with essential remaining sections only.**

---

```css
/* Status - Biological (continued) */
--status-pregnant: #4CAF50;
--status-dry: #6A1B9A;
--status-sick: #D32F2F;

/* Alerts */
--alert-critical: #D32F2F;
--alert-warning: #FFC107;
--alert-info: #0288D1;
--alert-success: #388E3C;

/* Financial */
--financial-income: #2E7D32;
--financial-expense: #D32F2F;
--financial-pending: #FFC107;

/* Night Vision Mode */
--night-background: #000000;
--night-surface: #0A0000;
--night-text-primary: #FF0000;
--night-text-secondary: #CC0000;
--night-text-tertiary: #990000;
--night-action: #FF3333;
--night-border: #660000;

/* === TYPOGRAPHY === */

/* Font Families */
--font-primary: 'Inter', 'Roboto', sans-serif;
--font-data: 'Roboto Mono', 'JetBrains Mono', monospace;
--font-gujarati: 'Noto Sans Gujarati', 'Mukta', sans-serif;

/* Font Sizes (Mobile - sp) */
--text-xs: 12sp;
--text-sm: 14sp;
--text-base: 18sp;
--text-lg: 20sp;
--text-xl: 24sp;
--text-2xl: 32sp;
--text-3xl: 40sp;

/* Font Weights */
--weight-regular: 400;
--weight-medium: 500;
--weight-semibold: 600;
--weight-bold: 700;

/* Line Heights */
--leading-tight: 1.25;
--leading-normal: 1.5;
--leading-relaxed: 1.75;

/* === SPACING === */

--space-1: 4px;
--space-2: 8px;
--space-3: 12px;
--space-4: 16px;
--space-5: 20px;
--space-6: 24px;
--space-8: 32px;
--space-10: 40px;
--space-12: 48px;
--space-16: 64px;

/* === SIZING === */

/* Touch Targets */
--tap-minimum: 60dp;
--tap-critical: 72dp;
--tap-spacing: 16dp;
--tap-fab: 64dp;
--tap-fab-mini: 48dp;

/* Radius */
--radius-sm: 4px;
--radius-md: 8px;
--radius-lg: 12px;
--radius-xl: 16px;
--radius-full: 9999px;

/* Elevation */
--shadow-sm: 0 1px 2px rgba(0,0,0,0.05);
--shadow-md: 0 4px 6px rgba(0,0,0,0.1);
--shadow-lg: 0 10px 15px rgba(0,0,0,0.1);
--shadow-xl: 0 20px 25px rgba(0,0,0,0.15);

/* === ANIMATION === */

--duration-instant: 100ms;
--duration-fast: 200ms;
--duration-base: 300ms;
--duration-slow: 500ms;

--ease-in: cubic-bezier(0.4, 0, 1, 1);
--ease-out: cubic-bezier(0, 0, 0.2, 1);
--ease-in-out: cubic-bezier(0.4, 0, 0.2, 1);
--ease-bounce: cubic-bezier(0.68, -0.55, 0.265, 1.55);

/* === BREAKPOINTS === */

--screen-sm: 640px;
--screen-md: 768px;
--screen-lg: 1024px;
--screen-xl: 1280px;
--screen-2xl: 1536px;
````

---

## 15. Handoff Checklist

### 15.1 Design Deliverables

**Required Files:**

- \[ \] Design tokens CSS/JS file
- \[ \] Component library Figma/Sketch file
- \[ \] Icon sprite sheet (SVG)
- \[ \] Gujarati font files (subset)
- \[ \] Prototype flows (key user journeys)
- \[ \] Accessibility audit report
- \[ \] Device testing matrix results

### 15.2 Development Handoff

**Phase 3 Implementation Priority:**

1. ✅ Implement high-contrast sunlight mode
2. ✅ Implement red night vision mode toggle
3. ✅ Update all touch targets to 60dp minimum
4. ✅ Apply enhanced semantic color palette
5. ✅ Switch tabular data to Roboto Mono
6. ✅ Add voice waveform visualization
7. ✅ Implement swipe actions on lists
8. ✅ Redesign status chips with icons
9. ✅ Add alert banner component
10. ✅ Implement conflict resolution UI

**Phase 4 Future Enhancements:**

- \[ \] Breeding wheel visualization
- \[ \] Lactation curve graphs
- \[ \] Advanced gesture controls
- \[ \] Voice command system

### 15.3 Testing Requirements

**Before Launch:**

- \[ \] AAA contrast verification (all critical data)
- \[ \] Screen reader testing (NVDA/TalkBack)
- \[ \] Keyboard navigation audit
- \[ \] Outdoor sunlight testing (actual farm)
- \[ \] Night vision mode testing (dark barn)
- \[ \] Gloved hand usability testing
- \[ \] 2G network simulation testing
- \[ \] Budget Android device testing (Redmi 9A)

---

## 16. Version History

**v1.0 - January 13, 2026**

- Initial design system documentation
- Field-first principles established
- Sunlight and night vision modes specified
- Enhanced touch targets (60dp standard)
- Semantic color system defined
- Gujarati-first accessibility guidelines
- Complete component library specifications

---

## 17. Resources & References

### 17.1 External Resources

**Design Tools:**

- Figma: Component library master file
- Stark Plugin: Contrast checking
- Able: Screen reader simulation

**Code Libraries:**

- Tailwind CSS 3.4+
- Lucide React 0.263+ (icons)
- Recharts 2.10+ (charts - lazy loaded)
- React Window 1.8+ (virtual scrolling)

**Testing Tools:**

- Lighthouse (accessibility audit)
- Axe DevTools (automated a11y)
- WebAIM Contrast Checker
- Chrome DevTools (device simulation)

**Typography:**

- Inter: Google Fonts
- Roboto Mono: Google Fonts
- Noto Sans Gujarati: Google Fonts
- Font subsetting: glyphhanger tool

### 17.2 Research Citations

**Key Research Applied:**

1. "Interface Architectures for Precision Livestock Farming" (2025)
   - High-lux sunlight readability principles
   - Red-light night vision preservation
   - Gloved-hand touch target sizing
   - Cultural icon localization strategies
2. "Field-First Design Paradigm for Agricultural Software" (2025)
   - Environmental constraint analysis
   - Trust and literacy barrier considerations
   - Voice-first interaction patterns
   - Offline-first architectural requirements
3. WCAG 2.1 Guidelines
   - AAA contrast standards for critical data
   - Touch target accessibility (2.5.8)
   - Focus visible requirements (2.4.7)
   - Consistent navigation (3.2.3)

### 17.3 Contact & Feedback

**Design System Maintainer:** Development Team Lead **Questions:** design-system@dairysathi.app **Feedback:** Submit GitHub issues with `design-system` label **Updates:** Check `/docs/design/CHANGELOG.md` for version updates

---

## Appendix A: Quick Reference Cards

### Card 1: Color Usage

```
🟢 GREEN (#2E7D32)
Use for: Healthy, Productive, Income, Success
Avoid: Error states, stop actions

🔴 RED (#D32F2F)  
Use for: Critical alerts, Sick animals, Expenses, Danger
Avoid: Primary actions, success states

🟣 PINK (#C2185B)
Use for: Heat detection, Breeding alerts
Avoid: General warnings, health issues

🟠 ORANGE (#FF6D00)
Use for: Primary actions (FAB, Save, Submit)
Avoid: Status indicators, passive elements

🔵 BLUE (#0284C7)
Use for: Secondary actions, Information
Avoid: Critical alerts, biological states
```

### Card 2: Touch Target Quick Reference

```
📏 MINIMUM SIZES (Gloved-Hand Standard)

Standard interactive: 60dp × 60dp
Critical actions: 72dp height
FAB primary: 64dp diameter
FAB mini: 48dp diameter
List items: 72dp height minimum
Spacing buffer: 16dp between targets
Icon visible: 24dp (tap area 60dp)
Button height: 60dp standard, 72dp critical
```

### Card 3: Typography Quick Reference

```
📝 WHEN TO USE EACH SIZE

12sp (xs): Timestamps only
14sp (sm): Labels, captions
18sp (base): Body text, descriptions
20sp (lg): Section headers
24sp (xl): Critical data (cow tags, amounts) 
32sp (2xl): Screen titles
40sp (3xl): Dashboard hero numbers

🔤 FONT FAMILIES

Inter/Roboto: All UI text
Roboto Mono: Tables, financial data, milk records
Noto Sans Gujarati: Gujarati language text
```

### Card 4: Mode Switching Guide

```
🌞 SUNLIGHT MODE (Default)
When: 6 AM - 8 PM
Colors: White backgrounds, black text
Contrast: AAA standard (7:1)
Purpose: Outdoor visibility

🌙 NIGHT VISION MODE
When: 4-6 AM (auto) or manual toggle
Colors: Black background, red text only
Contrast: High but monochrome
Purpose: Preserve scotopic vision

🏢 STANDARD MODE
When: Indoor office use (Settings option)
Colors: Balanced, modern
Contrast: AA standard (4.5:1)
Purpose: Comfortable indoor viewing
```

---

## Document End

**Status:** COMPLETE - Ready for Development Handoff

**Total Token Count:** \~24,000 tokens (this document)

**Implementation Priority:** Phase 3 (Weeks 29-36 of development plan)

**Next Steps:**

1. Review with development team
2. Create Figma component library
3. Set up design token system in codebase
4. Begin Phase 3 implementation per priority list
5. Schedule outdoor/night testing sessions

---

**Remaining Context:** \~26,000 tokens (13.6%)

**Summary:** Design system document complete. Covers all Field-First principles from research: high-contrast sunlight mode, red night vision mode, 60dp touch targets, semantic color coding, voice interface patterns, offline-first indicators, and complete component specifications. Ready for Phase 3 implementation.