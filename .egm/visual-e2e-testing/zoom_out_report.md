# Stage 5 — Initial Zoom Out Review (`zoom_out` + `inventive_catalyst`)

**Target:** `docs/designs/visual-e2e-testing-spec-absorption.md` (lines 1–349)

---

## Part A — `egm-zoom-out` (`zoom-out-standard`)

**Verdict:** Needs simplification before editing `docs/prd/` and `docs/plan/`. Context sufficiency passes (aside from one dead link), but for a pre-code repository with zero Kotlin files, the proposal absorbs overlapping testing engines, premature flake/CI governance, duplicated version pins, and misplaced details across 12 doc groups.

### Findings
1. **[Blocker] Three overlapping screenshot engines contradict "single canonical / zero-overlap"** (lines 30–35, 94–99, 115–117, 127, 132, 179–182, 257, 262–263, 278, 291): Design rejects dual Roborazzi + AGP Preview yet includes **Roborazzi `1.82.0`**, **Dropshots `0.6.0`**, and **Maestro `assertScreenshot`**. Dropshots overlaps Night Vision / Gujarati pixel checks; neither Roborazzi nor Dropshots is verified against AGP `9.5.3` / Kotlin `2.5.0`. Recommendation: cut initial spec to Roborazzi (JVM) + `ui-test-junit4` + minimal Maestro CLI (deferring Maestro pixel diffing and Dropshots until real API 36 gaps appear).
2. **[Major] Premature enterprise flake governance, baseline manifest, recorder pipeline, and R2 escalation** (lines 36, 38, 136–138, 145–156, 263–264, 291–294): `baseline_manifest.json`, `quarantine.json` 14d lane, weekly flake rate, 4-bucket taxonomy, `workflow_dispatch` recorder, fork-PR policy, and R2 post-`25 MB` plan before any test exists is YAGNI and risks weakening `AGENTS.md §5`.
3. **[Major] Wrong architectural placement across `1.4`, `12.4`, `12.6`, and `check-security-invariants.sh`** (lines 162, 165–166, 253, 269, 273, 292): `1.4` is product scope (not CI/QA library rejections); `12.4` covers signing/SLAs/FTL (runner RAM/fork-token rules belong with `12.3`/Phase 45); `12.6` is dairy domain terms (only `VLM Test Agent` belongs there); `check-security-invariants.sh` should stay focused on security scans.
4. **[Major] Altitude drops and duplicated version pins violate Single Canonical Home** (lines 158–168, 257, 259–265, 278–281, 291–293, 321, 343): Keep `12.3` compact (~30–40 lines, policy-level; move CLI flags/JSON schemas/issue IDs to `track-09`); pin exact versions once in `2.2`.
5. **[Major] Blanket `testTagsAsResourceId = true` on Phase 01/05 primitives is unnecessary** (lines 67, 280–281): Apply once at root shell/navigation host when Maestro flows are authored.
6. **[Major] Missing update to `docs/plan/implementation-plan/README.md` for Phase 45 effort change** (line 289 vs lines 249–328): `README.md:119,126` hardcodes Phase 45 as `2.0 d` and total `~71.5 engineering dev days`.
7. **[Major] Existing Robolectric references in `track-01:180` and `track-02:155` not reconciled** (lines 275–295).
8. **[Nit] Factual conflation: `"Room v3.5.0"` instead of Room `2.8.5` (schema `v3.5.0`)** (lines 11, 229).
9. **[Nit] Dead link `[concepts_brief.md](concepts_brief.md)`** (line 239) — file lives in `.egm/visual-e2e-testing/`, not `docs/designs/`.
10. **[Nit] Speculative pre-committed AGP `9.5.3` Preview fallback** (lines 58, 182, 278).
11. **[Nit] Heavy repetition of exclusions/CI boilerplate** across sections and target files (lines 36–39, 44–54, 111–119, 135–143, 253, 262–264, 269, 291–293).
12. **[Nit] Plan-only key `analytics_opt_out` leaked into PRD `12.3`** (lines 38, 76, 143, 263, 291).

---

## Part B — `egm-inventive-catalyst` (`Mode: REVIEW`)

**Verdict:** **0 Blockers · 5 Major · 1 Nit** — Genuine false compromises found.

### Findings
1. **[Major] Working-tree PNG cap ignores cumulative `.git/` binary history & Day-1 headroom** (lines 36, 124–136, 189–192, 292; `track-09:203`): Re-recorded PNGs accumulate permanently in `.git/`; Day-1 count (`15–25` + `9×2=18` font-scale + `en`/`hi` + `4–6` Night Vision + widths + `8–12` Dropshots) lands around `~50–85` PNGs. Suggest orphan branch (`qa-baselines`, `--depth=1`) or content-addressed R2/Release artifacts keyed by SHA-256.
2. **[Major] Rolling `ubuntu-latest` is not pinned, and `baseline_manifest.json` lacks a pre-diff fail-fast check** (lines 137–138, 293): Pin digest/container (`ubuntu-24.04` + system-image rev) and compare manifest before pixel diffing; emit baseline patch artifact on trusted failing runs instead of manual `workflow_dispatch` re-runs.
3. **[Major] Quarantine expiry & Rule 3 merged XML gate contradict each other** (lines 147–154, 231, 292–293): Merging quarantined XML breaks the non-blocking lane; YAML `continue-on-error: true` mirrors banned `|| true`; failing unrelated PRs on a 14d timer causes expiry-bumping. Split blocking vs quarantine jobs and check expiry in `release.yml` + PRs touching quarantined packages.
4. **[Major] Manual `run-device-tests` label creates 24h regression blind spots** (lines 36, 75, 93–99, 204–207, 293): Auto-trigger *only matching Device Tier slice* via path filters (`data/local/**`, `proguard-rules.pro`, `build.gradle.kts`, `ui/**`).
5. **[Major] Internal "zero-overlap" contradictions: `Step 267 (8)` & unmapped `Step 264`** (lines 109, 115–116, 128, 285–291; `track-09:226-230,261`): Flow `(8)` of Step 267 duplicates `60dp` & WCAG AAA (`Steps 261/262`), and `Step 264` (`ResponsiveLayoutTest.kt` in `androidTest`) is omitted from Detailed Implementation Plan.
6. **[Nit] Minor unchecked surfaces:** `testTagsAsResourceId = true` in production R8 APK (lines 67, 299), missing Gradle main-classpath dep-leak check in `check-security-invariants.sh` (lines 222, 292), and Rule 3 wording mentioning `"Maestro XML"` on PR Fast Gate where only `check-syntax` runs (line 153).
