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

## 4. Slice 1 On-Device Ergonomic & Edge-to-Edge Invariants (Slice 2+)
- **Edge-to-Edge (`targetSdk = 36`):** Call `enableEdgeToEdge()` synced to active theme (`SystemBarStyle.light(TRANSPARENT, TRANSPARENT)` for `SUNLIGHT_FLAT`; `SystemBarStyle.dark(TRANSPARENT)` for `NIGHT_VISION`). Extend solid `canvas` (`#FFFFFF` / `#000000`) behind system bars while applying `Modifier.statusBarsPadding()` on `BarnTopHeader` and `Modifier.navigationBarsPadding()` on `BarnBottomNavBar` (`60.dp` interactive height), plus `imePadding()` on forms.
- **High-Contrast CTAs & Tabs:** Set explicit `contentColor = #FFFFFF` on `#111827` primary `72.dp` CTAs (`#000000` on `#F59E0B` in `NIGHT_VISION`). Bottom nav tabs MUST use explicit `#111827` bold active / `#374151` medium inactive in `SUNLIGHT_FLAT` (`#F59E0B` / `#FCA5A5` in `NIGHT_VISION`) — never faint default M3 gray.
- **Indic Wrapping & Zero Truncation:** Use wrapping `FlowRow` (`>= 60.dp` chips) instead of single-line `Row`s for multi-option chips (`gu-IN` / `hi-IN` / `en-IN`), `1.45x–1.6x` (`1.5x`) line-height, `+30%` horizontal label buffer, and zero `...` ellipsis truncation on animal names/tags.
- **Visual Proof Gate (Phase 5):** Robolectric `ui-test-junit4` proofs MUST verify visible non-zero CTA text bounds, `FlowRow` width containment on both `w360dp-h800dp-xhdpi` and `w412dp-h915dp-xxhdpi` (1.0x and 1.5x font scaling), and `>= 16.dp` FAB clearance above `BarnBottomNavBar`.
