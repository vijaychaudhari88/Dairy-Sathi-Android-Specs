# Dairy Sathi — Native Android Visual & E2E Testing Spec Absorption

* **Author:** Vijay Chaudhari
* **Date:** 2026-12-24
* **Source Reports:**
  * *Autonomous Android Visual E2E Testing* (29 pages, extracted read-only)
  * *Automated Android Visual E2E Testing* (21 pages, extracted read-only)
* **Target Repository Scope:** Docs-only update to Dairy Sathi's PRD (`docs/prd/`) and 50-phase / 300-step plan (`docs/plan/`), followed by index rebuild (`docs/agent-index/`, `.qmd/`, `graphify-out/`). Zero Android source code exists yet (`CONTEXT_LEDGER.md`).

---

## Overview

Dairy Sathi is an offline-first, zero-fixed-cost Native Android app (`com.dairysathi.app`, Kotlin `2.5.0`, AGP `9.5.3`, Gradle `9.6`, Compose BOM `2026.11.00`, `SDK 26–36`, Room `v3.5.0`) built for rural Gujarat dairy farmers. Both attached research reports describe broad, multi-framework, enterprise-scale testing stacks. This brief defines the minimal subset worth absorbing into Dairy Sathi's specs: a deterministic, zero-fixed-cost, open-source testing pyramid with strict flake rules, capped baseline storage, a Firebase Test Lab ban, and explicit exclusions so coding agents do not pull in multi-framework, paid SaaS, or unstable vision-language-model (VLM) merge gates.

---

## Analysis (Synthesized Across 7 Goldfish Lenses)

All seven read-only Goldfish reviews (`design_critic`, `codebase_details`, `zoom_out`, `inventive_catalyst`, `implementation_readiness`, `structural`, `comprehension`) converged on the following design critiques and resolutions:

### 1. Structural & Context-Hygiene Contradiction (Resolved)
- **Risk:** Adding a 64th PRD spec (`12.7`) or extra plan phases/steps breaks hardcoded bounds in `docs/agent-index/lookup.py` (`1..50` phases, `1..300` steps) and `rebuild.py` (`12.5`), triggers edits across 7+ index anchors, and fragments QA lookups. Dumping the two PDFs' 3,529 lines of benchmarks into `docs/prd/` (currently 1,654 lines total) would bloat every coding agent's context window.
- **Resolution:** **Keep 63 PRD specs and 50 phases / 300 steps (6 steps/phase).** Expand `12.3` in place (~45–60 lines with `##` headings), put 1–2 lines in `12.4`, pin selected tools in `2.2`, put the exclusion list once in `1.4`, add plain-English QA glossary terms in `12.6`, and wire concrete deliverables into existing steps of Tracks `01`, `09`, and `10`. Omit raw research benchmark essays from canonical specs.

### 2. Layer 1 Tooling Ambiguity & Broken Robolectric Accessibility Checks (Resolved)
- **Risk:** Leaving Layer 1 as "Roborazzi OR Compose Preview Screenshot Testing" violates the repo's single-choice architecture pattern (`1.5`). Their Gradle contracts conflict:
  - Standalone `com.android.compose.screenshot` is deprecated; AGP `9.5.x` preview test suites are still alpha/canary-lineage and only render static `@Preview` frames (no clicks, dialogs, or animations — failing on `ConflictCourtroom`, `OfflineAssistantModal`, `UpdatePromptDialog`).
  - **Roborazzi** (`1.79.0` on Robolectric RNG `4.12.1+`) handles interactive states, sheets, dialogs, and `ComposablePreviewScanner`, but ties to **JUnit 4** (requiring JUnit Vintage Engine if JUnit 5 is also enabled), requires `@GraphicsMode(NATIVE)` + `isIncludeAndroidResources = true` + `pixelCopyRenderMode`, and **cannot run Compose Accessibility Test Framework (`Robolectric #8660`)**.
- **Resolution:** Standardize on **one** Layer 1 library: **Roborazzi** (`src/test`, JUnit 4, pinned behind a Phase 01 compatibility verification against Kotlin `2.5.0` / AGP `9.5.3` / Compose BOM `2026.11.00`), explicitly keeping `ContrastAuditTest.kt` as pure-Kotlin luminance math (`src/test/`) and `TouchTargetAuditTest.kt` (`60dp`/`72dp` bounds + TalkBack semantics) strictly on-device in `src/androidTest/`. Do not mix AGP Preview Screenshot Testing or `AndroidUiTestingUtils` wrappers in v1.

### 3. Free-Tier CI Runner Limits vs. Real Emulator Fidelity (Resolved)
- **Risk:** Standard private GitHub Actions Linux runners provide **2 CPU / 8 GB RAM** (half Android's minimum RAM for running an emulator). Running API 26 + API 36 emulators on every PR causes OOM stalls and burns free minutes. Two extra traps: (a) `aosp-atd` / `google-atd` images disable System UI and output blank `1×1` views for screenshots; (b) **Gradle Managed Devices (GMD) only supports API 27+**, so Phase 45 Step 266's **API 26** Room migration test cannot run on GMD.
- **Resolution:** Apply tiered change-impact triggers:
  - **PR Fast Gate (JVM only, zero emulator):** `check-stubs.sh`, `check-strings-parity.py`, `check-security-invariants.sh`, `maestro check-syntax`, unit tests, Layer 1 Roborazzi screenshots, `lintDebug`, `assembleDebug`.
  - **Device Tier (nightly / `run-device-tests` label / release tag / local KVM):** Single pinned `google_apis` **API 36** x86_64 emulator (`-gpu swiftshader_indirect`, ADB System UI Demo Mode, animation scales `0`, cleared `EditText` focus — never `atd` for visuals, never mix laptop `-gpu host` baselines with CI).
  - **API 26 Migration Check:** Run on a standalone headless API 26 emulator or physical budget device (not GMD) on nightly/release cadence.

### 4. Baseline Storage Bloat vs. Zero-Fixed-Cost Policy (Resolved)
- **Risk:** Naive Cartesian matrices (`47+` screens × `3` scripts × `2` themes × `3` font scales × `4` widths) create 1,000+ PNGs (~250–680 MB). Plain Git bloats permanently; Git LFS slows every CI clone and burns free bandwidth; paid S3/VRT servers violate Dairy Sathi's zero-fixed-cost invariant. Recording baselines on developer laptops guarantees anti-aliasing diff failures against Linux CI.
- **Resolution:** Use **orthogonal matrix pruning** anchored on Dairy Sathi's primary language (`gu`):
  - Default screens/states: `gu`, `1.0f`, Sunlight theme (~15–25 high-risk screens/components, not all 47+).
  - Font-scale stress (`1.5f` non-wrap + `2.0f` scroll): **Sunlight + `gu` only**.
  - `en` / `hi` snapshots: component-level only where strings expand or tabular numerals align (`Roboto Mono`, 12-digit tags). Full `2,000+` key parity stays in `check-strings-parity.py`.
  - Night Vision (`#000000`/`#FF0000`, zero shadow): pure-Kotlin token luminance test + **4–6 rendered dark frames** checking zero bright white/shadow pixels (tight tolerance `<=0.1–0.2%`; do not rely on a blanket `1%` threshold or Maestro's `95%` default).
  - Bundle `Noto Sans Gujarati` offline in `res/font/` for deterministic rendering.
  - Record/verify **only** inside the pinned Linux CI container (`workflow_dispatch` baseline recorder; emit `baseline_manifest.json` with container digest, JDK, API/density, tool versions, and PNG SHA-256).
  - Store in **plain Git with a hard CI byte/count cap** (`<=80` PNGs / `<=25 MB`; no Git LFS). Add an escalation rule: if exceeded, move PNGs to free-tier S3-compatible storage (e.g., Cloudflare R2) with SHA-256 JSON manifest in Git. Keep test baselines out of `app/src/main/assets/` (`<15 MB` R8 APK guard). No write tokens on external fork PRs.

### 5. Layer 2 vs. Layer 3 Overlap & Maestro Footguns (Resolved)
- **Risk:** Step 267 already specifies 8 Compose `ui-test-junit4` E2E flows. Rewriting them in Maestro YAML duplicates maintenance and loses Room/fake-clock assertions. Maestro's `assertScreenshot` defaults to `thresholdPercentage: 95.0%` (silently hiding clipped Gujarati matras or wrong `₹` digits). R8 minification breaks selectors unless Compose tags are exposed.
- **Resolution:** Enforce zero-overlap ownership:
  - **Layer 2 (`ui-test-junit4` + `Dropshots 0.6.0` + Android Test Orchestrator `clearPackageData`):** Keep the **8 in-process CRUD/Room/Claim/Mock-Data/offline-mic flows** in `ui-test-junit4` + `TouchTargetAuditTest.kt`. Attach `Dropshots` strictly to **8–12 full-display API 36 frames** verifying edge-to-edge `WindowInsets` (geometry, function, appearance), 3-button vs gesture nav bars, punch-hole cutout, real Android `Noto Sans Gujarati` shaping, and Night Vision pixels. (Note: Gujarati shaping is a Dairy Sathi requirement from `9.2`/`2.6`, not sourced from the PDFs.)
  - **Layer 3 (`Maestro CLI >=2.13.0`, Apache-2.0):** Restrict strictly to **3–5 cross-app/OS journeys impossible in `ui-test-junit4`**: Photo Picker, runtime permission dialogs, `PdfDocument` + `FileProvider` `ACTION_SEND` share sheet, R8-minified release APK smoke (`Phase 46 Step 271`), and in-place upgrade smoke `v1.0.0 → v1.0.1` (`Phase 47 Step 281`). Require `Modifier.semantics { testTagsAsResourceId = true }`, `cropOn` + `thresholdPercentage >= 98–99%`, `appId` parameterization (`.staging` vs release), `maestro check-syntax` in PR CI, and explicit `~/.maestro/` failure capture.
  - **Real OEM fidelity:** **Phase 48 Banaskantha Village Beta** (`20–50` budget rural phones) + 1–2 local USB phones serve as the permanent OEM skin/font/camera/battery gate.

### 6. Firebase Test Lab Ban vs. Play Console Pre-Launch Report (Resolved)
- **Risk:** Both reports warn Firebase Test Lab (FTL) shuts down **Sep 30, 2027** (separate from FCM InstanceId API Sep 29, 2027; DDP preview pricing ends Apr 30, 2027 per a competing vendor — verify directly against official Google Cloud notices). Dairy Sathi has zero FTL calls today, **but** Track 10 Steps 291–292 rely on Play Console's managed **Pre-Launch Report (`Robo` crawl)**.
- **Resolution:** Explicitly ban `gcloud firebase test`, FTL SDK/API, and paid cloud device farms in `12.4` and `check-security-invariants.sh`. Mark the Sep 30, 2027 date as *"reported — verify official Google Cloud notice"*. Keep Play Console Pre-Launch Report explicitly scoped as an **optional, non-blocking release advisory check** pending Google's post-FTL status — never a CI gate. Flag checking FCM `InstanceId` usage separately if FCM is ever added.

### 7. VLM Test Agents & Flake / Telemetry Hygiene (Resolved)
- **Risk:** Even restricted VLM test agents carry documented PII leakage (`arXiv:2603.13385`), indirect prompt injection, visual backdoors, hallucinations, and high token cost (`$0.12–$2.02`/flow). Naming them bare `"AI"` collides with `12.6` (`AI` = Artificial Insemination and *AI Sathi*). Also, Banaskantha beta collects real consented farmer slips (`Step 285`). Uncontrolled retries/quarantines clash with `AGENTS.md §5` ("never delete or disable a failing test to force a green run"). Automated runs can pollute production Firebase Crashlytics/Analytics.
- **Resolution:**
  - **Exclude VLM test agents (`DroidRun`/`Mobilerun`, `maestro mcp` autonomous loops) from CI and the 50-phase plan.** Allow at most a 1-line policy in `12.3`: optional out-of-repo local authoring/diff-triage only, strictly **VLM test agents** naming, seeded **exclusively** with `MockDataGenerator` (`is_mock_data = 1`, `sync_status: 'excluded'`), zero real farmer slips, zero shared production Gemini/BYOK quota, human PR review, advisory text never overriding deterministic failures.
  - **4 self-enforcing flake rules (zero dashboard servers):**
    1. Retry **once** only to detect infra/boot flakes; log every pass-on-retry as a confirmed flake.
    2. Quarantine via `docs/qa/quarantine.json` (`test_id`, `owner`, `issue`, `expires_on <= 14d`) in a **non-blocking lane that still executes**; CI fails if expired (preserves `AGENTS.md §5` — never silently deleted/disabled).
    3. Gate merges on **parsed merged JUnit/Maestro XML** (fail on zero tests executed); ban `|| true` in `check-security-invariants.sh`.
    4. Track weekly per-test flake rate (target `<2%`, alert `>3–5%`) in `PRE_RELEASE_QA_REPORT.md` (`Step 270`).
  - **Observability hygiene:** `if: always()` artifact uploads (XML, actual/ref/diff PNGs, `logcat`, view hierarchy, `~/.maestro/`, 14–30 day TTL) and force `analytics_opt_out = true` / disabled Crashlytics collection during automated E2E runs.

---

## Goals vs. Non-Goals

### In-Scope Goals
- Add the compact **3-layer automated + field-beta QA contract** (Layer 1 Roborazzi JVM, Layer 2 `ui-test-junit4` + `Dropshots 0.6.0`, Layer 3 `Maestro CLI >=2.13.0`, plus Banaskantha real-phone beta) into `12.3` while **keeping 63 PRD specs and 50 phases / 300 steps**.
- Wire exact dependencies, `testTagsAsResourceId`, Fake Clock preview helpers, Demo Mode script, and Phase 01/05 early hooks so Phases 21–43 build testable UI incrementally.
- Codify the orthogonal `gu`-first visual matrix, `<=80` PNG / `<=25 MB` plain-Git baseline cap, `baseline_manifest.json`, Linux-CI-only recording, and Night Vision / Gujarati matra tight diff tolerances.
- Codify self-enforcing 4-rule flake governance (`quarantine.json`, XML-parsed gating, `if: always()` artifacts, E2E analytics opt-out).
- Ban Firebase Test Lab CLI/API (`gcloud firebase test`), scope Play Console Pre-Launch Report as advisory, and document the out-of-repo synthetic-only rule for VLM test agents.
- Add plain-English **QA & Visual Testing Glossary** entries to `12.6`, record exclusions in `1.4`, and rebuild all 3 index layers (`rebuild.py --with-graph && qmd update`).
- Fix verified adjacent doc drift only if approved in design: stale phase numbers in `docs/plan/IMPLEMENTATION_ROADMAP.md:38-41` (`37–38`, `42–46` → `44–45`, `46–50`). (Keep `12.5:8` `"MediaPipe Edge"` note separate as optional cleanup.)

### Out-of-Scope Non-Goals (Explicitly Excluded — Do Not Add)
- Multi-framework tooling: Flutter/Patrol, React Native/Detox, hybrid WebView harnesses.
- Appium 2.x, OpenCV/Airtest/Poco.
- Deprecated standalone `com.android.compose.screenshot` plugin and alpha AGP `screenshotTest` dual-setup.
- `AndroidUiTestingUtils` wrapper abstraction layer.
- Redroid GPU containers, DeviceFarmer STF / RethinkDB physical farms.
- Paid cloud device farms (FTL, DDP paid, Maestro Cloud) and paid visual SaaS (Chromatic, etc.).
- Git LFS, S3/object-storage infrastructure before hitting the `25 MB` cap, self-hosted visual review servers (Screenshotbot / VRT), Allure, or OpenTelemetry Android SDK/collectors.
- Figma Code Connect / W3C DTCG design-token pipelines.
- Autonomous **VLM test agent** CI steps, PR merge gates, or companion apps (`mobilerun-portal`).
- Adding a 64th PRD spec or Phases 51+.

---

## Alternatives Weighed

- **Add a 64th spec (`12.7-automated-visual-e2e-testing.md`)** — Rejected: breaks 63-spec anchors across 7+ files and hard-coded index assumptions (`lookup.py`/`rebuild.py`) for ~45 lines of QA policy that fit cleanly inside `12.3` (currently 17 lines).
- **Keep both Roborazzi and AGP Preview Screenshot Testing** — Rejected: violates single-choice ADR discipline (`1.5`), doubles caches/baselines, and AGP preview suites cannot test dialogs (`ConflictCourtroom`, `UpdatePromptDialog`).
- **Use Paparazzi as Layer 1** — Rejected: clamps frames to `1,000 px`, lacks pre-capture clicks/dialogs, and breaks on blind AGP upgrades.
- **Use Git LFS for baseline PNGs** — Rejected: slows every non-UI CI clone, introduces LFS hook/network flakes, and risks free-tier bandwidth caps.
- **Use self-hosted Redroid + DeviceFarmer STF** — Rejected: heavy server ops (RethinkDB, Docker/KVM) incompatible with zero-fixed-cost solo/small-team development; Play Pre-Launch advisory + 1–2 USB phones + Banaskantha Beta cover real OEM hardware.
- **Embed VLM agents (DroidRun/Mobilerun) as Layer 4 CI gates** — Rejected: too slow/expensive (`$0.12–$2.02`/flow), low long-horizon reliability, documented PII/injection/hallucination risks, and conflicts with zero-cost DPDP constraints.
- **Run full API 26 + API 36 emulator suites on every PR** — Rejected: exceeds standard private GitHub Actions runner RAM (`2 CPU / 8 GB`) and burns free minutes; PR fast gate stays JVM-only.
- **Rewrite the 8 Step 267 Compose flows in Maestro YAML** — Rejected: duplicates maintenance and drops direct Room/fake-clock verification.

---

## Key Decisions & Staging for Next Steps

1. **Spec/Plan counts frozen:** **63 PRD specs / 50 phases / 300 steps (6/phase)**.
2. **Primary Layer 1 tool:** **Roborazzi (`1.79.0`, JUnit 4, Robolectric RNG `4.12.1+`)** — verify exact compatibility with Kotlin `2.5.0` / AGP `9.5.3` / Compose BOM `2026.11.00` during Phase 01 scaffolding (fallback: if blocked by Kotlin `2.5.0` lag, re-evaluate stabilized AGP `9.5.3` Preview Screenshot Testing before Phase 05).
3. **Device matrix & triggers:** JVM-only PR gate; single `google_apis` API 36 KVM emulator (`-gpu swiftshader_indirect`, Demo Mode, never `atd`) on nightly/`run-device-tests`/release/local KVM; standalone API 26 emulator or USB phone for `MigrationTest` (not GMD).
4. **Baseline policy:** Orthogonal `gu`-first matrix, `<=80` PNGs / `<=25 MB` plain Git, Linux-CI-only recording, `baseline_manifest.json`, no Git LFS, no fork-PR write tokens.
5. **Diff tolerance split:** Programmatic contrast math (`src/test/`) + tight pixel threshold (`<=0.1–0.2%`) for Night Vision zero-shadow and cropped Gujarati headers; `cropOn` + `thresholdPercentage >= 98–99%` in Maestro; `<=0.5–1.0%` only for non-critical full layouts.
6. **Clean ownership across files:** `1.4` (exclusions), `2.2:32` (tool pins), `12.3` (`##` sections: 3-layer + beta pyramid, baseline/tolerance, flake rules, VLM exclusion, Chaos + Beta), `12.4:8` (FTL ban + Pre-Launch advisory + runner note), `12.6` (QA glossary + `"VLM test agents"` disambiguation), `track-01` (P01/P05 hooks), `track-09` (P44–P45, fixing `ContrastAuditTest` split), `track-10` (P46–P49 hooks + Step 292 scoping).
7. **Adjacent drift to address in draft:** Fix stale phase numbers in `docs/plan/IMPLEMENTATION_ROADMAP.md:38-41`; leave `12.5:8` `"MediaPipe Edge"` as an explicit separate minor note (do not silently bundle unrelated edits).
8. **Post-implementation verification:** `python3 docs/agent-index/rebuild.py --with-graph && ~/.local/share/pnpm/bin/qmd update && python3 docs/agent-index/lookup.py check && bash scripts/check-stubs.sh`.

### Open Verification Items Carried into `/egm-draft`
- Verify **Roborazzi `1.79.0` + Robolectric `4.12.1+`** compatibility notes against Kotlin `2.5.0` / AGP `9.5.3` / Compose BOM `2026.11.00` (and **Dropshots `0.6.0`** on API 36) before locking versions in `2.2`.
- Verify official **Google Cloud notice** for Firebase Test Lab shutdown (`Sep 30, 2027`) and Play Console Pre-Launch Report continuity (`Step 292`).
- Confirm whether `docs/plan/IMPLEMENTATION_ROADMAP.md:38-41` stale phase numbers should be fixed inside this design update.
