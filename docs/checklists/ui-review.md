# UI & RTL Review Micro-Checklist (Lazy-Loaded)

Load during **Phase 7 (`sdlc-review`)** only when the `web` profile (or hybrid/webview UI) is active **and** UI files changed in the diff.

## 9-Pass UI Anti-Slop Redline Rubric

1. **Hierarchy:** One clear primary action, scannable heading order, no competing CTAs or visual noise.
2. **Spacing & rhythm:** Consistent spacing scale, balanced padding, aligned baselines, no cramped or orphaned controls.
3. **Typography:** Legible sizes/weights, comfortable line length, restrained palette of font weights.
4. **Color & contrast:** WCAG 2.2 AA contrast for text and UI states; semantic status colors; dark/light mode parity.
5. **Responsive layout:** Clean flow from narrow mobile to desktop with zero horizontal overflow or clipping.
6. **Interaction states:** Explicit loading, empty, error, disabled, and success states (no silent failures).
7. **Accessibility & keyboard:** Semantic landmarks/labels, visible focus indicators, logical tab order, Escape closes modals/menus.
8. **Motion & stability:** Subtle, purposeful transitions honoring `prefers-reduced-motion` (avoid blanket `0.01ms` kills that drop state feedback); zero layout shift.
9. **Content & XSS hygiene:** Concise real copy (no placeholder slop) and strict escaping of untrusted user text.

## RTL Mirroring Checklist

- **Logical CSS properties:** Prefer `margin-inline-*`, `padding-inline-*`, `inset-inline-*`, `border-inline-*`, and `text-align: start/end` over physical `left`/`right`. Exception: keep `left: 50%; transform: translateX(-50%)` (physical `translateX` breaks with `inset-inline-start`).
- **Directional icons:** Mirror arrows, chevrons, back/forward, and progress indicators; keep symmetric, media-playback, and brand icons unmirrored.
- **Bidi isolation:** Wrap embedded LTR tokens (URLs, IDs, code, emails, numbers with units) in `<bdi>` or `dir="auto"`.
- **Controls & navigation:** Verify horizontal scroll, swipe gestures, and keyboard arrow keys behave naturally under `dir="rtl"`.

## Visual Direction, AI Tells & Microcopy

*(An explicit project brief always wins when one of these looks is intentionally requested.)*

- **Unbriefed defaults:** Flag warm-cream + serif + terracotta, near-black + acid-green/vermilion, broadsheet hairline/0-radius layouts, single-word headline accents, non-sequence `01/02/03` markers, and scattered per-section fade-up entrances (favor one orchestrated motion).
- **Template chrome:** Flag ALL-CAPS eyebrow labels, `A · B · C` dot-separated meta strings, `WORD — fragment` headers, monospace micro-labels, and trailing `→` arrows on links or buttons.
- **Brief uniqueness & tokens:** On new pages, confirm typography, palette, and layout reflect a concrete subject-specific token plan rather than generic defaults.
- **UX microcopy:** Confirm CTA button verbs match result toast verbs, errors explain the fix without apologizing, and empty states invite one clear next action.

## Forms, Resilience & Platform Edge Cases

- **Form & input ergonomics:**
  - Allow paste in every field (including passwords/confirmations/OTP) and support password managers/passkeys.
  - Keep submit enabled until submitting; preserve entered values on failed submit; warn on unsaved dirty changes.
  - Avoid premature validation, clear field errors once corrected, normalize forgiving inputs (whitespace/hyphens), and focus a top error summary when multiple errors occur.
- **IME-safe Enter:** On custom Enter-to-send/search handlers, call `e.preventDefault()` *before* guarding `e.isComposing || e.keyCode === 229` (read `nativeEvent` in React); never submit from `compositionend`.
- **Focus & overflow:** Offset sticky chrome with `scroll-padding`/insets so focus stays unobscured; wrap long tokens (`overflow-wrap: anywhere` + `min-width: 0`) and reflow chip rows.
- **Controls & transitions:** Keep web pointer targets `>=24×24 CSS px` (WCAG SC 2.5.8); offer button/keyboard alternatives for drag or swipe actions, prefer an Undo toast over confirm dialogs for routine reversible actions, and cancel/replace in-flight transitions.
- **Charts & maps** *(when data-viz/map UI changed)*: Pair every visual with a visible data-table/text fallback, use color-independent symbology, normalize choropleths (never raw counts by area), escape map popup content (XSS), and support keyboard zoom/pan.

## Copy Honesty, Nesting & Media Caps
- **Second-gen copy tells:** Flag withheld facts (`"price on request"`), unsourced proof/stat strips, virtue filler (*honest/calm/quiet/intentional*), unbriefed cliché brands/cast names (e.g., `Acme`/`Lumen`/`Nimbus`/`Fieldnote` — never flag real user/locale names), contrast-frame substitutes (*"not X but Y"* / *"rather than"* / *"instead of"*), negation runs, two-fragment `"X. Y."` headings, stale `©` years, and closing headings repeating the hero CTA verb.
- **Action & data copy honesty:** Retry buttons name the affected item; never assume success when outcome or cause is unknown; label scripted demos explicitly; explain count-vs-rate divergence, verify denominators, and round once from raw counts.
- **Box-nesting & toy-control caps:** Max 2 nesting levels (`card > panel > fragment`; no card-inside-card text or glass-on-glass); use labeled `<select>` or number inputs for user-picked counts (never standalone sliders); give loops `>5s` an in-frame pause control and pause them off-screen.
- **Media & GPU perf caps:** Cap live WebGL contexts at `≤4`, avoid `>2.2×` oversized images and below-the-fold CSS background photos, animate only `transform`/`opacity` (no bounce/overshoot; max 1 screen pin per step), and drop unmounted effect/component modules.
