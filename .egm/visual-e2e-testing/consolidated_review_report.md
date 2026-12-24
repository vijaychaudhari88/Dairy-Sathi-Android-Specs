# Consolidated EGM Review Report — Stages 5–9 (All 8 Goldfish Personas)

**Target:** `docs/designs/visual-e2e-testing-spec-absorption.md` (lines 1–349)  
**Mode:** Uninterrupted full flow (`Stages 5 -> 6 -> 7 -> 8 -> 9`, zero edits applied yet)  
**Stage Reports:** [zoom_out_report.md](zoom_out_report.md) · [comprehension_report.md](comprehension_report.md) · [critic_report.md](critic_report.md) · [implementation_readiness_report.md](implementation_readiness_report.md)

---

## Consolidated Prioritized Tasks

### 🔴 Blockers (Must Fix Before Approval)
- **C-01 — Wrong `IMPLEMENTATION_ROADMAP.md` phase mapping & missing steps/Mermaid lines** *(Stage 9 Impl Readiness, Stage 9 Codebase, Stage 8, Stage 7 Structural)*: Replace `37–38, 39–41, 42–46 → 44–45, 46–48, 49–50` with exact canonical mapping:
  - Row 38 (`37–38 | 217–228`) → `44–45 | 259–270` (`i18n, A11y & Automated QA`)
  - Row 39 (`39–41 | 229–246`) → `46 | 271–276` (`R8, Performance, Chaos & Security`)
  - Row 40 (`42–46 | 247–276`) → `47–48 | 277–288` (`Release Pipeline, OTA & Village Beta`)
  - Row 41 (`47–50 | 277–300`) → `49–50 | 289–300` (`Gold Master & Gujarat Launch`)
  - Plus Mermaid `T5–T7` (lines 17–19) and row 37 (`33–36`).
- **C-02 — Collapse overlapping screenshot engines (Scope Simplification)** *(Stage 5 Zoom Out, Stage 8 Zoom Out)*: Do not run three separate screenshot-comparison engines (`Roborazzi 1.82.0` + `Dropshots 0.6.0` + Maestro `assertScreenshot`) before any app code exists. Keep **Roborazzi (JVM)** + **`ui-test-junit4` (in-process + `TouchTargetAuditTest`)** + **Maestro CLI (3–5 OS-boundary/R8/upgrade smoke flows, deferring Maestro pixel diffing)** + **Phase 48 Banaskantha Beta**; defer **Dropshots `0.6.0`** until a real API 36 native inset/shaping gap appears that Roborazzi misses (or add only as an explicit Phase 45 spike option with a documented `captureToImage()` fallback).
- **C-03 — `analytics_opt_out = true` contradicts Orchestrator `clearPackageData` & R8 Maestro tests** *(Stage 7 Design Critic, Stage 6 Comprehension)*: DataStore resets to default `on` on every `clearPackageData` wipe, and black-box R8 Maestro has no pre-launch toggle. Specify concrete mechanism: manifest/build-type defaults (`firebase_crashlytics_collection_enabled=false`, `FIREBASE_ANALYTICS_COLLECTION_DEACTIVATED=true`) on `debug`/`staging` test builds and isolated non-prod Firebase project for release smoke tests (not relying on DataStore `analytics_opt_out` during automated runs).
- **C-04 — `lookup.py search` verification claims fail against actual indexer** *(Stage 9 Impl Readiness, Stage 9 Codebase, Stage 9 Style)*: `prd` scope searches only `title` + `headings`; `plan` truncates `action_preview` to 220 chars; `quarantine.json` isn't in `2.2`/`track-01`. Replace body-text verification with `qmd search` (`dairy-sathi-prd` / `dairy-sathi-plan`) and use `lookup.py file` only for paths listed in `Target Path(s)`.

### 🟡 Majors (Fix in Design Doc)
- **C-05 — Defer premature Day-0 enterprise flake/baseline/R2 infra** *(Stage 5 Zoom Out, Stage 5 Inventive, Stage 7 Design Critic, Stage 8 Zoom Out)*: Drop 14-day `quarantine.json` auto-expiry lane (conflicts with Rule 3 XML gate & `continue-on-error: true` vs `|| true`), `baseline_manifest.json` pre-diff infra, 4-bucket taxonomy, `workflow_dispatch` baseline recorder, and R2 post-`25 MB` migration plan from Day-0 specs. Keep the lean enforceable rules: JVM PR gate, plain-Git baseline cap with exact directory + Day-1 per-layer budget (or orphan branch note if PNG history grows), `if: always()` artifacts with `7d` PR/nightly & `30d` release retention, parsed JUnit XML (per-lane min test count, zero `|| true` in CI/test scripts, scoped away from `check-stubs.sh`), and pass-on-retry = **blocks merge** (never silently hides).
- **C-06 — Add missing `## Risks & Limits` section + promote `## Additional Resources` to H2 + fix broken GFM pipe & dead link** *(Stage 7 Structural, Stage 7 Design Critic, Stage 7 Style)*: Add `## Risks & Limits` covering GitHub Free private runner limits (`2 CPU / 8 GB RAM`, `~2,000 min/mo`, `500 MB` artifact cap — note public-repo `4 vCPU / 16 GB RAM` contrast!), Robolectric `NATIVE` vs OEM shaping gap, Play Pre-Launch Report durability contingency, dialog fallback if Roborazzi fails, and `Dropshots` deferral. Fix unescaped `||` at line 113 (`\|\| true`), fix dead `[concepts_brief.md](concepts_brief.md)` → `../../.egm/visual-e2e-testing/concepts_brief.md`, promote `### Additional Resources` to H2, add URLs for Dec 2026 external claims + provenance for research PDFs/`$0.12–$2.02`, drop repeated `"Rejected by author:"` prefixes.
- **C-07 — Fix Clean Layer Placement & `check-security-invariants.sh` Scope** *(Stage 5 Zoom Out, Stage 8 Zoom Out, Stage 7 Design Critic, Stage 9 Style)*:
  - `1.4`: Keep strictly 1 short cross-link line (not a 12-item CI library list inside Product Scope).
  - `2.2`: **Single canonical home** for exact Maven/Gradle coordinates & pinned versions (no floating `4.16+` — pin `4.16.0` or explicit `4.16.1`, `junit:junit:4.13.2`, `io.github.takahirom.roborazzi:*:1.82.0`, `androidx.test:orchestrator:1.5.1` [or verify at P01], note `JDK 21 min` ripple in `2.2:12` & `CONTEXT_LEDGER.md:8`!).
  - `12.3`: Policy-level **~35–45 lines** (`##` headings), zero CLI flags / issue-ID weeds; include concise exclusion pointer + synthetic-only VLM test agent rule.
  - `12.4`: **Firebase Test Lab ban (`Sep 30, 2027`) + Play Pre-Launch Report advisory note** only (move runner RAM / fork-PR rules to `track-09` Phase 45; drop unrelated FCM InstanceId note).
  - `12.6`: Add **only** `VLM Test Agent` (disambiguating from `AI` = Artificial Insemination & *AI Sathi* — briefly define *AI Sathi* = Gemini farmer assistant!) rather than 10 generic QA textbook terms.
  - `track-09` Step 268 (`scripts/check-security-invariants.sh`): Clarify Step 268 *creates* the script; keep security checks focused + add main-classpath test-dep leak check (promised at line 222); move non-security PNG-cap / `|| true` CI-grep checks to a separate QA/CI step or note explicitly.
- **C-08 — Fix internal contradictions across Phase 01, 05, 44, 45, 46, 49** *(Stage 5 Inventive, Stage 6 Comprehension, Stage 8 Zoom Out, Stage 9 Impl Readiness & Codebase)*:
  - Move `scripts/setup-emulator-determinism.sh` from Phase 01 Step 006 → **Phase 45** (`track-09`, document-only phrasing `"Document..."`).
  - Narrow `testTagsAsResourceId = true` to **root shell/nav host when Maestro flows are authored** (not every Phase 01/05 primitive; note R8 does not obfuscate literal `testTag` strings — real risk is semantics merging!).
  - Split `Phase 05 Step 026` (`Color.kt`/`ContrastMath.kt`, forward note only) vs `Step 030` (`Theme.kt`, first sample `*ScreenshotTest.kt`, note CI wiring begins in P45 or a minimal JVM CI stub if run in P05).
  - Fix **`verifyApkSizeBudget`** attribution: **Step 004** (not Step 003); add `testOptions.unitTests` + `robolectric.pixelCopyRenderMode = "hardware"`.
  - Resolve **`Step 264`** (`ResponsiveLayoutTest.kt` → JVM Roborazzi width matrix) and **`Step 267 (8)`** (remove duplicate `60dp`/WCAG AAA, point to Steps 261–262; `Step 267` = 7 in-process flows).
  - Fix **`2.6` vs `9.2`** citation (`9.2` = `Noto Sans Gujarati` shaping; `2.6` = edge-to-edge/insets).
  - Reconcile existing Robolectric mentions in **`track-01:180`** and **`track-02:155`**.
  - Narrow `track-10` Pre-Launch Report edit to **Step 292** (not Step 291 Data Safety), cut optional `P46 Step 275` Chaos Maestro reuse & `P49 Step 290` QA-baseline marketing-listing reuse.
- **C-09 — Add missing target files & fix pre-existing stale counts** *(Stage 5 Zoom Out, Stage 8 Zoom Out, Stage 9 Impl Readiness & Codebase)*:
  - Add **`docs/plan/implementation-plan/README.md`** (`:57, 65–67, 119, 126, 247` — Phase 45 `2.0 → 3.0 d`, total `~71.5 → ~72.5 d`, track counts).
  - Note **pre-existing stale `wc -lw` counts** left by commit `dbd6c01` across **9 of 12 PRD module READMEs** (`1,654L/21,784W` vs actual `1,684L/22,687W`) — decide explicitly whether to sync all 12 module READMEs or only touched modules `01`/`02`/`12`.
  - Update `track-09:244` & `IMPLEMENTATION_ROADMAP.md:38` from `JUnit4/5` → `JUnit 4`.
- **C-10 — Pin single concrete values instead of ranges + clarify rolling `ubuntu-latest` & path-filtered Device Tier** *(Stage 5 Inventive, Stage 7 Style, Stage 9 Impl Readiness & Style)*:
  - Single constants: Night Vision / cropped Gujarati header **`<= 0.1%`**, non-critical full layout **`<= 0.5%`**, PR/nightly artifacts **`7d`**, release **`30d`**, PR Fast Gate **`<= 8 min`**, Actions budget **`<= 1,500 min/mo`**, `12.3` target **`~35–45 lines`** (`<= 50` gate), plain-Git baseline dir **`app/src/test/screenshots/`** capped at **`<= 60 PNGs / <= 20 MB`**.
  - Replace `"pinned ubuntu-latest"` with **`ubuntu-24.04`** (or digest-pinned container) + auto-triggered **path-filtered** Device Tier slices (`data/local/**`, `proguard-rules.pro`, `build.gradle.kts`, `ui/**`) in addition to nightly / `run-device-tests`.
- **C-11 — Fix factual errors & undefined terms** *(Stage 6 Comprehension, Stage 7 Design Critic, Stage 7 Style)*:
  - `"Room v3.5.0"` → **`Room 2.8.5 (schema v3.5.0)`** everywhere.
  - Drop `"single-choice rule in 1.5"` claim → cite lean maintenance / `ADR-01`.
  - Rewrite `"half of Android's minimum emulator RAM"` → `"concurrent Gradle JVM + SwiftShader emulator contention on 8 GB RAM"`.
  - Define `DDP` (Developer Device Platform), `BYOK`, `AI Sathi`, `Compose ATF` (Accessibility Test Framework), `Robolectric #8660`, `AGENTS.md §5`, `matra` (vowel mark), `LLM/BYOK breakers` (never bare `AI/BYOK`).
  - Note Devanagari glyph coverage check vs `9.2:8` + `track-01:229` `<1.2 MB` font budget & filename mismatch (`noto_sans_gujarati_regular.ttf` vs `.ttf`).
  - Fix `CONTEXT_LEDGER.md:8` `ADR-01` attribution (point testing pins to `2.2` / `12.3` / `12.4`) + `.qmd/index.sqlite` size (`2.4 MB`).

### 🟢 Nits (Quick Polish)
- **C-12 — Formatting & prose polish:** Normalize operator spacing (`<= 80`), consistent `---` rules, blank lines under CUJ H3s, `../prd/` relative links, trim `"strictly"`/`"cleanly"`/`"guarantees"`/`"honestly"`/`"verbatim"`, split 4 run-on sentences, update `Status: Draft` → `In Review (EGM)` to match `docs/designs/README.md`, list `.graphify_labels.json` & `.graphify_root` in Item 12, mark `/egm-review` as pre-edit gate, note `release.yml` is tag-triggered, quote exact `1.4:19` heading, gloss `.qmd/` & `graphify-out/` & `90 canonical files` breakdown.

---

## Traceability Matrix (Raw Findings → Consolidated Tasks)

| Stage / Reviewer | Raw Finding | Consolidated Task |
| :--- | :--- | :--- |
| S5 `zoom_out` | #1 (3 screenshot engines) | C-02 |
| S5 `zoom_out` | #2 (premature flake/R2/manifest) | C-05 |
| S5 `zoom_out` | #3 (wrong homes `1.4`/`12.4`/`12.6`/`check-security`) | C-07 |
| S5 `zoom_out` | #4 (altitude & duplicate pins) | C-07 |
| S5 `zoom_out` | #5 (`testTagsAsResourceId` blanket) | C-08 |
| S5 `zoom_out` | #6 (`implementation-plan/README.md` missing) | C-09 |
| S5 `zoom_out` | #7 (`track-01:180`, `track-02:155` Robolectric) | C-08 |
| S5 `zoom_out` | #8–12 (Room, dead link, AGP fallback, repetition, `analytics_opt_out`) | C-03, C-06, C-11, C-12 |
| S5 `inventive` | #1 (`.git/` history & PNG headroom) | C-05 |
| S5 `inventive` | #2 (`ubuntu-latest` rolling + manifest pre-flight) | C-10 |
| S5 `inventive` | #3 (quarantine vs Rule 3 XML / `continue-on-error`) | C-05 |
| S5 `inventive` | #4 (manual label blind spot) | C-10 |
| S5 `inventive` | #5 (`Step 267 (8)` & `Step 264`) | C-08 |
| S5 `inventive` | #6 (`testTags`, dep-leak grep, `"Maestro XML"`) | C-05, C-07, C-08 |
| S6 `comprehension` | Major #1 (`analytics_opt_out`) | C-03 |
| S6 `comprehension` | Major #2–5 (`#8660`, manifest/`created_on`, terms, links) | C-05, C-06, C-11 |
| S6 `comprehension` | Major #6–8 (P05→P45 CI, AGP fallback, Dropshots fallback) | C-02, C-06, C-08 |
| S6 `comprehension` | Nits #1–3 | C-10, C-11, C-12 |
| S7 `design_critic` | Blocker #1 (`analytics_opt_out` vs `clearPackageData`) | C-03 |
| S7 `design_critic` | Major #2–7 (Risks, quotas, PNG math, `testTags`, flake, JDK 21/Room/`1.5`/RAM, alts) | C-02, C-05, C-06, C-07, C-08, C-11 |
| S7 `design_critic` | Nits #8–12 | C-06, C-07, C-10, C-11 |
| S7 `structural` | Major #1–6 (`||` pipe, Risks, dead link, H3→H2, URLs, `"Rejected by author:"`) | C-06 |
| S7 `structural` | Nits #7–11 | C-01, C-11, C-12 |
| S7 `style` | Majors #1–9 | C-06, C-10, C-11, C-12 |
| S7 `style` | Nits #1–14 | C-12 |
| S8 `zoom_out` | Blocker #1, Majors #2–6, Nit #7 | C-01, C-02, C-05, C-07, C-08, C-09, C-11 |
| S9 `impl_readiness` | Blocker #1 (`IMPLEMENTATION_ROADMAP.md`) | C-01 |
| S9 `impl_readiness` | Majors #2–7 | C-04, C-07, C-08, C-09, C-10 |
| S9 `impl_readiness` | Nit group #8 | C-07, C-08, C-09, C-12 |
| S9 `codebase_details` | Blockers #1–2 (`ROADMAP`, `lookup.py`) | C-01, C-04 |
| S9 `codebase_details` | Majors #3–7 (`plan/README`, Step 004, `2.6`/`9.2`, stale `wc -lw`, baseline paths) | C-07, C-08, C-09, C-10 |
| S9 `codebase_details` | Nits #8–12 | C-09, C-11, C-12 |
| S9 `style` | Majors #1–8, Nits #1–14 | C-04, C-07, C-08, C-10, C-12 |
