# Dairy Sathi — Interface Design System (`.interface-design/system.md`)

## 1. Barn Ergonomics & Layout
- **Minimum Touch Target**: `60.dp` height and width for all primary and secondary interactive controls (gloved/wet-hand safe).
- **Thumb Reach Zone**: Primary milking, quick-log, and emergency lock actions MUST sit in the **bottom 40%** of the viewport.
- **Indic Typography & Spacing**:
  - Line-height: `1.45x – 1.6x` of font size for Gujarati (`gu-IN`) and Hindi (`hi-IN`) ascenders/descenders (matras).
  - Horizontal Label Buffer: Reserve `+30%` extra horizontal width over English labels.
  - Zero clipped labels; use `maxLines >= 2` with `TextOverflow.Ellipsis` only as last resort.

## 2. Theme Tokens
### Sunlight Flat Theme (Daytime Barn)
- **Contrast**: `>= 7:1` (WCAG AAA) between foreground text/icons and surface backgrounds.
- **Elevation & Borders**: `0.dp` shadow/elevation everywhere; use solid `2.dp` borders (`BorderStroke(2.dp, outlineColor)`) to separate cards, buttons, and status badges.
- **Safety Lock Badges**: High-contrast solid fill + `2.dp` border for Male Exclusion, Drug Withdrawal (`દવા પ્રતિબંધ અવધિ`), and Quarantine (`ક્વોરેન્ટાઇન`) locks.

### 4:00 AM Night Vision Dark Theme (Pre-Dawn Milking)
- **Palette**: Low-glare deep charcoal/slate surfaces with muted warm/amber or soft-white high-legibility foregrounds (`>= 7:1` contrast without blinding glare).
- **Borders**: `2.dp` subtle high-contrast outlines, `0.dp` elevation.

## 3. Locale Formatting Tokens
- **Currency**: `₹1,50,000` (Indian lakhs/crores grouping).
- **Dates**: `DD/MM/YYYY`.
- **Units**: `L` (liters), `kg` (kilograms).
