# Stage 8 — Intermediate Zoom Out Review (`egm-zoom-out`)

**Target:** `docs/designs/visual-e2e-testing-spec-absorption.md` (lines 1–349; unedited since Stage 5)
**Verdict:** Architectural scope creep confirmed — simplify before editing `docs/prd/` or `docs/plan/`.

## Key Findings (FeatureRange ↔ DetailedRange Deltas & Strategic Risks)
1. **[Blocker] Three overlapping screenshot engines remain** (`Roborazzi 1.82.0`, `Dropshots 0.6.0`, Maestro `assertScreenshot`). Start with Roborazzi + `ui-test-junit4` + Maestro (no pixel diffing); defer Dropshots until a concrete API 36 gap appears.
2. **[Major] `FeatureRange` ↔ `DetailedRange` mismatch** on `Step 264` (skipped in DetailedRange), `Step 267 (8)` (`60dp`/WCAG AAA duplicate), and `baseline_manifest.json` (no generator script assigned).
3. **[Major] Premature CI/flake infrastructure & contradictions** (`quarantine.json` 14d lane vs Rule 3 merged XML, `continue-on-error: true` vs banned `|| true`, rolling `ubuntu-latest`, Day-1 PNG headroom vs `<= 80` cap, `"Maestro XML"` on PR Fast Gate).
4. **[Major] Wrong layer placement & `check-security-invariants.sh` overload** (missing real main-classpath dep-leak check; `setup-emulator-determinism.sh` placed 44 phases early in Phase 01 Step 006).
5. **[Major] Missing target files & unreconciled refs:** `docs/plan/implementation-plan/README.md` (`:119, :126`) omitted for Phase 45 effort bump; `IMPLEMENTATION_ROADMAP.md` lines `17–19` & `37` remain stale; existing Robolectric lines in `track-01:180` & `track-02:155` unreconciled.
6. **[Major] Altitude drops, duplicated pins & blanket `testTagsAsResourceId = true`**.
7. **[Nit] Cut DetailedRange creep** (`P46 Step 275` optional Maestro reuse, `P49 Step 290` marketing screenshot reuse), fix `"Room 2.8.5 (schema v3.5.0)"`, dead `concepts_brief.md` link, `12.3` line budget drift, speculative AGP Preview fallback.
