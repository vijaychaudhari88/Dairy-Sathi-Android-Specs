# Goldfish Annotated Review Report

**Target:** `docs/designs/visual-e2e-testing-spec-absorption.md` (`lines 1–349`, Stages 5–9 consolidated)
**Status:** resolved (all PROPOSE FIX items `C-01`..`C-12` applied to design document; 2 ESCALATE defaults recorded in `## Open Questions`)

## Prioritized Findings & AI Suggestions

### [C-01] [Stage 9 `implementation_readiness`, `codebase_details`, Stage 8 `zoom_out`] - Severity: Blocker
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L307-L309) (`IMPLEMENTATION_ROADMAP.md` lines 17–19, 37–41)
*   **Discrepancy Description:** Phase remapping `37–38, 39–41, 42–46 → 44–45, 46–48, 49–50` contradicts `docs/plan/implementation-plan/README.md:118–124` and drops Phases `37–43`.
*   **Rationale:** Row 38→`44–45 (259–270)`, Row 39→`46 (271–276)`, Row 40→`47–48 (277–288)`, Row 41→`49–50 (289–300)`; Mermaid `T5–T7` (lines 17–19) also stale.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** Verified directly against `docs/plan/implementation-plan/README.md:118–124`.
*   ***Proposed Edit:*** Replace Item 9 with exact before/after table rows (`38–41` + row `37` reconciliation) and Mermaid `T5–T7` labels.

### [C-02] [Stage 5 `zoom_out`, Stage 8 `zoom_out`] - Severity: Blocker
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L30-L35) (also lines 94–99, 115–117, 179–182, 257, 262–263, 291)
*   **Discrepancy Description:** Design adds 3 overlapping screenshot engines (`Roborazzi 1.82.0`, `Dropshots 0.6.0`, Maestro `assertScreenshot`) before any app code exists.
*   **Rationale:** Contradicts single-canonical / lean-maintenance posture; Dropshots is unverified on AGP `9.5.3` / Kotlin `2.5.0`.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** Start lean: **Roborazzi `1.82.0`** (JVM visuals) + **`ui-test-junit4`** (7 in-process flows + `TouchTargetAuditTest`) + **Maestro CLI `v2.14.0`** (3–5 OS-boundary/R8/upgrade smoke flows, **deferring** Maestro `assertScreenshot` pixel diffing) + **Phase 48 Banaskantha Beta**. **Defer `Dropshots 0.6.0`** until Phase 45 confirms an actual API 36 inset/shaping gap that Roborazzi misses (note native `captureToImage()` helper alternative).

### [C-03] [Stage 7 `design_critic`, Stage 6 `comprehension`] - Severity: Blocker
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L38) (also lines 76, 143, 221, 291)
*   **Discrepancy Description:** `analytics_opt_out = true` in DataStore is wiped by Orchestrator `clearPackageData = true` and has no pre-launch hook for black-box R8 Maestro smoke runs.
*   **Rationale:** Cannot prevent synthetic telemetry contamination during automated runs as written.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** Set manifest/build-type defaults (`firebase_crashlytics_collection_enabled=false`, `FIREBASE_ANALYTICS_COLLECTION_DEACTIVATED=true`) on `debug`/`staging` test builds, and use an isolated non-production Firebase project (or dry-run test config) for release APK smoke checks. Remove plan-only key `analytics_opt_out` from `12.3`.

### [C-04] [Stage 9 `implementation_readiness`, `codebase_details`, `style`] - Severity: Blocker
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L337)
*   **Discrepancy Description:** Verification claims `lookup.py search "Roborazzi"` and `"quarantine.json"` return `2.2`, `12.3`, `track-01`, `track-09`.
*   **Rationale:** `lookup.py` searches only `title` + `headings` for PRD specs and truncated `220`-char `action_preview` for steps.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** Verified in `docs/agent-index/lookup.py:256–283` and `rebuild.py:379–381`. Switch body-text spot-checks to `qmd search` (`dairy-sathi-prd` / `dairy-sathi-plan`) and use `lookup.py file` only for paths added to `Target Path(s)`.

### [C-05] [Stage 5 `zoom_out`, `inventive`, Stage 7 `design_critic`, Stage 8 `zoom_out`] - Severity: Major
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L134-L156) (also lines 263–264, 291–294)
*   **Discrepancy Description:** Premature enterprise infra (14d `quarantine.json` lane contradicting Rule 3 XML / `continue-on-error: true` vs `|| true`, `baseline_manifest.json` without generator, 4-bucket taxonomy, `workflow_dispatch` recorder, R2 escalation) before any test exists. Also Day-1 PNG sum (`66–95+`) exceeds `<= 80` cap & ignores `.git/` history bloat.
*   **Rationale:** YAGNI on Day 0; introduces internal contradictions.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** Cut premature Day-0 infra; keep lean enforceable rules: JVM PR gate, plain-Git baseline dir `app/src/test/screenshots/` capped at `<= 60 PNGs / <= 20 MB` (tightened orthogonal matrix; escalate to orphan `qa-baselines` branch or free-tier R2 only if exceeded), `if: always()` artifacts (`7d` PR/nightly, `30d` release), parsed JUnit XML with per-lane min test count, `pass-on-retry` **blocks merge** until fixed (no silent hiding), and zero `|| true` in CI/test commands (scoped away from `check-stubs.sh:9,12`).

### [C-06] [Stage 7 `structural`, `design_critic`, `style`] - Severity: Major
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L113) (and lines 172–243)
*   **Discrepancy Description:** Unescaped `||` breaks GFM table at line 113; missing `## Risks & Limits` section (incl. GitHub Free `2 CPU / 8 GB RAM`, `~2,000 min/mo`, `500 MB` artifact cap vs public `4 vCPU / 16 GB RAM`, shaping divergence, Pre-Launch durability, dialog fallback); broken `concepts_brief.md` link; `### Additional Resources` wrongly nested under NFRs; unlinked Dec 2026 URLs; repeated `"Rejected by author:"` prefixes.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** Fix table pipe (`\|\| true`), add `## Risks & Limits`, promote `## Additional Resources` to H2, fix relative link to `../../.egm/visual-e2e-testing/concepts_brief.md`, attach direct Dec 2026 verification URLs, attribute research PDFs & `$0.12–$2.02` figure cleanly, and remove repeated `"Rejected by author:"` prefixes.

### [C-07] [Stage 5 `zoom_out`, Stage 8 `zoom_out`, Stage 7 `design_critic`, Stage 9 `style`] - Severity: Major
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L158-L170) (and lines 253–274, 292)
*   **Discrepancy Description:** Misplaced content across `1.4`, `12.4`, `12.6`, and `scripts/check-security-invariants.sh`; version pins duplicated across 6 docs; `Robolectric 4.16+` silently bumps min JDK `17 → 21` without updating `2.2:12` & `CONTEXT_LEDGER.md:8`.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** `1.4` = 1 short pointer line only; `2.2` = single canonical home for pinned exact coordinates (no `+` ranges; note `JDK 21 min` ripple); `12.3` = compact policy (~35–45 lines, `<= 50` gate); `12.4` = FTL ban + Play Pre-Launch advisory only (drop unrelated FCM InstanceId caveat); `12.6` = `VLM Test Agent` only (plus defining *AI Sathi*); `track-09` Step 268 *creates* `check-security-invariants.sh` focused on security + main-classpath test-dep leak check (non-security checks placed in CI YAML directly).

### [C-08] [Stage 5 `inventive`, Stage 6 `comprehension`, Stage 8 `zoom_out`, Stage 9] - Severity: Major
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L275-L306)
*   **Discrepancy Description:** Internal contradictions across track steps: `verifyApkSizeBudget` misattributed to Step 003 (actually Step 004); `2.6` cited for Gujarati shaping (`9.2` only); `Step 264` skipped; `Step 267 (8)` duplicates Steps 261–262; `setup-emulator-determinism.sh` placed 44 phases early in Phase 01 Step 006; blanket `testTagsAsResourceId = true` on Phase 01/05 primitives; `Step 026`/`030` bundled; `Step 291` Data Safety conflated with Pre-Launch Report; `track-01:180` & `track-02:155` Robolectric refs unreconciled; `P46 Step 275` & `P49 Step 290` scope creep.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** Resolve every item exactly in DetailedRange (cut P46/P49 optional add-ons, narrow `testTagsAsResourceId` to root shell/nav host when authoring Maestro flows, fix Step 004 / `9.2` / `Step 264` / `Step 267` = 7 flows / Step 292 / `track-01:180` & `track-02:155` reconciliation, move `setup-emulator-determinism.sh` to Phase 45 as `"Document..."`).

### [C-09] [Stage 5 `zoom_out`, Stage 8 `zoom_out`, Stage 9 `impl_readiness`, `codebase_details`] - Severity: Major
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L289) (and lines 311–321, 342)
*   **Discrepancy Description:** `docs/plan/implementation-plan/README.md` (`:57, 65–67, 119, 126, 247`) omitted; **9 of 12 PRD module READMEs** already carry stale `wc -lw` counts from commit `dbd6c01`; `track-09:244` & `IMPLEMENTATION_ROADMAP.md:38` still say `JUnit4/5`.
*   ***AI Suggestion:*** **PROPOSE FIX** (plus **ESCALATE** note for the 6 untouched stale module READMEs)
*   ***Justification:*** Add `docs/plan/implementation-plan/README.md` + update `JUnit4/5 → JUnit 4`. Scope `wc -lw` sync to touched files/modules `01`, `02`, `12` (and ask user whether to also resync the 6 unrelated stale module READMEs left by `dbd6c01` during implementation).

### [C-10] [Stage 5 `inventive`, Stage 7 `style`, Stage 9 `impl_readiness`, `style`] - Severity: Major
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L131-L138) (and lines 154–156, 293)
*   **Discrepancy Description:** Rolling `ubuntu-latest` miscalled "pinned"; thresholds left as ranges (`0.1–0.2%`, `98–99%`, `0.5–1.0%`, `>3–5%`, `10–15 min`, `14–30d`); manual `run-device-tests` label creates 24h blind spots on high-risk PRs.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** Pin `ubuntu-24.04` (digest-pinned container optional for Roborazzi), single default constants (`<= 0.1%` Night Vision/cropped Gujarati, `<= 0.5%` full layout, `7d` PR/nightly artifacts, `30d` release, `<= 8 min` PR gate, `<= 1,500 min/mo` Actions budget), and path-filtered Device Tier slices (`data/local/**`, `proguard-rules.pro`, `build.gradle.kts`, `ui/**`) alongside nightly/release/label triggers.

### [C-11] [Stage 6 `comprehension`, Stage 7 `design_critic`, `style`] - Severity: Major
*   **Affected Scope:** [visual-e2e-testing-spec-absorption.md](../../docs/designs/visual-e2e-testing-spec-absorption.md#L11) (and lines 21, 24, 49, 114, 129, 181, 229, 321)
*   **Discrepancy Description:** `"Room v3.5.0"` conflates library & schema; `1.5` has no blanket single-choice rule; `"half of Android's minimum emulator RAM"` inaccurately implies 16 GB floor; undefined acronyms (`DDP`, `BYOK`, `AI Sathi`, `Compose ATF`, `Robolectric #8660`, `AGENTS.md §5`, `matra`, bare `AI/BYOK`); Devanagari glyph check vs `9.2:8` + font filename mismatch; `CONTEXT_LEDGER.md` `ADR-01` attribution & `.qmd/index.sqlite` `2.0 → 2.4 MB`.
*   ***AI Suggestion:*** **PROPOSE FIX**
*   ***Justification:*** Fix every factual wording item directly in the design doc.

### [C-12] [Stage 7 `structural`, `style`, Stage 9 `style`] - Severity: Nit
*   **Affected Scope:** Throughout `docs/designs/visual-e2e-testing-spec-absorption.md`
*   **Discrepancy Description:** Operator spacing, `---` rule consistency, blank lines under CUJ H3s, `../prd/` relative links, trim filler adverbs (`"strictly"`, `"cleanly"`, `"guarantees"`, `"honestly"`, `"verbatim"`), split 4 run-on sentences, sync `Status: In Review (EGM)`, add `.graphify_labels.json`/`.graphify_root`, mark `/egm-review` pre-edit, gloss `.qmd/`/`graphify-out/`/`90 canonical files`.
*   ***AI Suggestion:*** **PROPOSE FIX** (low-cost polish while applying C-01..C-11)
*   ***Justification:*** Clean, consistent Markdown across the whole document.

### Open Question / ESCALATE Item for User Confirmation
- **ESCALATE — Repository Visibility (Private vs. Public) & Stale Untouched Module READMEs:**
  1. Our GitHub repo `Dairy-Sathi-Android-Specs` is currently **public** (where GitHub Free gives `4 vCPU / 16 GB RAM` + unlimited Linux minutes), whereas the future app code repo may be **private** (`2 CPU / 8 GB RAM`, `~2,000 min/mo`, `500 MB` artifacts). Design assumes **private** (conservative zero-cost floor) — confirm if the future app repo will be private or public.
  2. Commit `dbd6c01` left 6 unrelated PRD module READMEs (`03`, `04`, `05`, `06`, `08`, `10`) with stale `wc -lw` counts. Confirm whether to sync all 12 module READMEs during implementation or only touched Modules `01`, `02`, `12`.
