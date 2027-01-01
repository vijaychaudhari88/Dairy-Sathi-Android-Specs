# UI Craft & Hardening Review Supplement (Lazy-Loaded)

Phase 7 review supplement only — objective UI invariants (skip CSS-only items on native diffs). Load alongside `ui-review.md` or `ui-native.md` only when new/redesigned screens, typography, motion, i18n presentation, or empty states changed.

## 1. UI i18n & Input Hardening

- **Text-expansion budget:** Allow `30–40%` horizontal expansion for translated labels; avoid fixed-width buttons (e.g., `w-24`) that clip localized text.
- **iOS Safari input floor `[CSS]`:** Keep `<input>`/`<select>`/`<textarea>` at `>=16px` font size to prevent forced focus auto-zoom.
- **Locale presentation:** Set explicit `lang="tr"` / `lang="az"` on Turkish/Azerbaijani surfaces and format digits/dates/calendars via locale-aware APIs (`Intl.NumberFormat`, `Intl.DateTimeFormat`).

## 2. Typography Polish `[CSS]`

- **Dark-mode compensation:** For light text on dark backgrounds, visually verify readability; adjust slightly more line-height, slightly more tracking (letter-spacing), and +1 weight step when text looks thin or halates.
- **Line breaking:** Use `text-wrap: balance` on headings/short centered blocks and `text-wrap: pretty` on body copy.
- **Optical cap trim:** Apply `text-box: trim-both cap alphabetic` to an inner `display: block` `<span>`, never directly on an `inline-flex` button (flex containers ignore cap-height trim).
- **Paragraph separation:** Use paragraph spacing OR first-line indent — never both together.

## 3. Motion Timing & Hover Safety `[CSS]`

- **Timing bands:** Immediate feedback `100–150 ms`; routine state `150–300 ms`; overlays/layout shifts `300–500 ms`; focal entrances `500–800 ms`.
- **Direction & easing:** Exit faster than entrance; favor smooth deceleration (`cubic-bezier(0.16, 1, 0.3, 1)`).
- **Hover hit-box stability:** Never translate the hovered element's own hit-box; animate an inner surface (`.card:hover .card-surface { transform: translateY(-2px); }`) to prevent edge flicker. Delay CSS hover reveals only on `:hover`, not on leave.

## 4. Cognitive Load & Empty States

- **Working-memory limit:** Keep `<=4` visible items/options per decision group (`5–7` borderline, `8+` overloaded) and `<=5` top-level navigation items.
- **5 empty-state types:** Distinguish (1) **first use** (value + template + CTA), (2) **user-cleared** (light recreate action), (3) **no results** (clear filters / broaden query), (4) **no permissions** (why + how to request), and (5) **error** (what failed + item-named retry).
