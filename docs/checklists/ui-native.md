# Native Mobile UI Review Checklist (Lazy-Loaded)

Load during **Phase 7 (`sdlc-review`)** only when the `android` or `ios` profile is active **and** native UI files changed in the diff.

## 1. Android Material 3

- **Adaptive navigation:** Match window size class — bottom nav bar (3–5 destinations) on compact width, rail or drawer on expanded/tablet width; never stretch a phone bar across tablets.
- **Targets & spacing:** Minimum `48×48 dp` touch targets with `>=8 dp` gap between adjacent interactive controls.
- **Units & typography:** Use `sp` for text (scales with system font size), never fixed `px`/`dp`.
- **Navigation & system UI:** Support predictive Back without hijacking system gestures; respect edge-to-edge/window insets.
- **Color & elevation:** Support Dynamic Color (Android 12+) with a static theme fallback; express hierarchy via tonal elevation.
- **Actions & feedback:** At most one Floating Action Button (FAB) for one primary action; use snackbars (not toasts) for actionable transient feedback.

## 2. Apple HIG (iOS)

- **Navigation & chrome:** Tab bar holds `2–5` top-level tabs (never actions); use collapsing large titles where appropriate; keep edge-swipe back active.
- **Targets & typography:** Minimum `44×44 pt` touch targets; SF Pro / Dynamic Type with `11 pt` floor (`17 pt` body baseline).
- **Visual tokens & materials:** Use semantic system colors, a single tint color, and native system materials (avoid hand-rolled glassmorphism).
- **Iconography & lists:** Use SF Symbols consistently (no mixed web icon packs); use inset grouped lists for settings screens.

## 3. Shared Native Hygiene *(migrated from `ui-review.md`)*

- **Insets & scaling:** Honor safe-area insets; support Dynamic Type / `fontScale` without clipping or overlapping text.
- **State & input:** Preserve screen state across back navigation and tab switches; never require gesture-only actions (provide button/accessible alternatives).
- **Visual clarity:** Avoid structural emoji icons; use contrast-checked scrim opacity over imagery.

## 4. Cross-Platform Adaptivity & Idiom Mapping

- **Layout:** Restructure using size classes / window size classes — no hardcoded device-model checks or arbitrary orientation locks.
- **Idiom parity:**

| Concept | iOS (HIG) | Android (Material 3) |
|---|---|---|
| Top-level nav | Tab bar | Navigation bar / rail / drawer |
| Secondary actions | Action sheet | Bottom sheet / Material dialog |
| System icons | SF Symbols | Material Symbols |
| Text scaling | Dynamic Type | `sp` font scaling |

## 5. Phase 7 Evidence Check (Read-Only)

- **Required captures:** Confirm Phase 6 PR evidence includes dark-mode and large font-scale captures for changed screens.
- **Honest status labeling:** If the host lacks an emulator/simulator runtime, confirm the PR records `skipped: host unavailable` separately from `passed`.

## 6. Android Runtime, A11y & Privacy Checks

- **Gesture zones & feedback:** Keep interactive controls clear of `WindowInsets.systemGestures`; make swipe-to-dismiss undoable; place snackbars above the nav bar and below the FAB.
- **TalkBack & focus parity:** Add `customActions` for swipe/long-press, `ExploreByTouchHelper` for custom Canvas views, and restore logical focus after navigation or dialog dismissal.
- **Contextual permissions:** Request permissions in context with rationale and graceful denial; prefer Photo Picker over `READ_MEDIA_IMAGES` and `ACCESS_COARSE_LOCATION` unless precise location is required.
- **Compose effects & lifecycle:** Flag `LaunchedEffect`/`DisposableEffect` impression tracking inside lazy items (pre-composition causes false impressions; use visibility + dwell threshold), non-suspending `LaunchedEffect`, or empty `DisposableEffect`; collect active Android Flows with `collectAsStateWithLifecycle()` and wrap changing callbacks in long-running `LaunchedEffect`s with `rememberUpdatedState`.
- **Compose focus safety:** Flag body-level `requestFocus()` (move to `LaunchedEffect(key)` or event handler); inside `AnimatedContent`, key identity, tags, and requesters to the lambda target rather than outer state.
