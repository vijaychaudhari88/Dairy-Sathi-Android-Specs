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
- **No Wireframe Monotony**: Use layered flat surfaces (`#F1F5F9` app canvas, `#FFFFFF` outer section cards with `1.dp` `#CBD5E1` border and `16.dp` radius, soft semantic-tinted inner KPI tiles with `4.dp` solid accent bar `#2563EB` Cobalt / `#16A34A` Green / `#CA8A04` Amber / `#DC2626` Red, and `#F8FAFC` muted fill for `0`-count tiles) instead of double-nested `2.dp` `#111827` black cages. Use **solid inverted active chips** (`#111827` or `#2563EB` fill + `#FFFFFF` bold text + `✓` icon) so selected choices stand out in 100,000-lux sunlight, and `#2563EB` Cobalt (`#FFFFFF` `+` icon) for the primary FAB.
- **Elevation & Borders**: `0.dp` shadow/elevation everywhere; use solid `2.dp` borders (`BorderStroke(2.dp, outlineColor)`) to separate cards, buttons, and status badges.
- **Safety Lock Badges**: High-contrast solid fill + `2.dp` border for Male Exclusion, Drug Withdrawal (`દવા પ્રતિબંધ અવધિ`), and Quarantine (`ક્વોરેન્ટાઇન`) locks.

### 4:00 AM Night Vision Dark Theme (Pre-Dawn Milking)
- **Palette**: `#000000` OLED black canvas, `#1A0505` cards, `#FCA5A5` / `#EF4444` red text, `#F59E0B` amber CTAs with `#000000` text, zero blue/white light, and red-tint `ColorFilter` on animal photos.
- **Borders**: `2.dp` `#7F1D1D` outlines, `0.dp` elevation.

## 3. Locale Formatting Tokens
- **Currency**: `₹1,50,000` (Indian lakhs/crores grouping).
- **Dates**: `DD/MM/YYYY`.
- **Units**: `L` (liters), `kg` (kilograms).

## 4. Slice 1 On-Device Ergonomic & Edge-to-Edge Invariants (Slice 2+)
- **Edge-to-Edge (`targetSdk = 36`):** Call `enableEdgeToEdge()` synced to active theme (`SystemBarStyle.light(TRANSPARENT, TRANSPARENT)` for `SUNLIGHT_FLAT`; `SystemBarStyle.dark(TRANSPARENT)` for `NIGHT_VISION`). Extend solid `canvas` (`#FFFFFF` / `#000000`) behind system bars while applying `Modifier.statusBarsPadding()` on `BarnTopHeader` and `Modifier.navigationBarsPadding()` on `BarnBottomNavBar` (`60.dp` interactive height), plus `imePadding()` on forms.
- **High-Contrast CTAs & Tabs:** Set explicit `contentColor = #FFFFFF` on `#111827` primary `72.dp` CTAs (`#000000` on `#F59E0B` in `NIGHT_VISION`). Bottom nav tabs MUST use explicit `#111827` bold active / `#374151` medium inactive in `SUNLIGHT_FLAT` (`#F59E0B` / `#FCA5A5` in `NIGHT_VISION`) — never faint default M3 gray.
- **Indic Wrapping & Zero Truncation:** Use wrapping `FlowRow` (`>= 60.dp` chips) instead of single-line `Row`s for multi-option chips (`gu-IN` / `hi-IN` / `en-IN`), `1.45x–1.6x` (`1.5x`) line-height, `+30%` horizontal label buffer, and zero `...` ellipsis truncation on animal names/tags.
- **Visual Proof Gate (Phase 5):** Robolectric `ui-test-junit4` + `impeccable` proofs MUST verify visible non-zero CTA text bounds, `>= 7:1` contrast, `FlowRow` width containment on both `w360dp-h800dp-xhdpi` and `w412dp-h915dp-xxhdpi` (`1.0x` and `1.5x` font scaling), `>= 16.dp` FAB clearance above `BarnBottomNavBar`, and zero raw English enum keys under `gu-IN` / `hi-IN`.
- **Dashboard KPI Hierarchy & Touch Buffers (`ui-ux-pro-max`):** Pair `28.sp–32.sp` bold `Roboto Mono` (`tabular-nums`) KPI figures with `13.sp–14.sp` bold labels, semantic status badges, and `2×2` or `3×2` metric tiles (never plain bulleted text sentences). Keep `64.dp` large FAB, `16.dp` non-interactive buffers between adjacent interactive icons, zero horizontal slide animation on bottom tab switches, and `100%` `BarnStrings` routing (with inline `"EN"` fallback chip).
