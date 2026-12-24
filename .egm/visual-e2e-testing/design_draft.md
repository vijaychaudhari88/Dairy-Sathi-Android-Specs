# Dairy Sathi — Native Android Visual & E2E Testing Spec Absorption

*   **Author:** Vijay Chaudhari
*   **Status:** Draft
*   **Date:** 2026-12-24

--------------------------------------------------------------------------------

## Overview

Dairy Sathi (`com.dairysathi.app`) is an offline-first, zero-fixed-cost Native Android app built with Kotlin `2.5.0`, AGP `9.5.3`, Gradle `9.6`, Compose BOM `2026.11.00`, Material 3 `1.5.0`, Room `v3.5.0`, and `SDK 26–36` (`16 KB` page-aligned, sub-`15 MB` R8 APK) for rural Gujarat dairy farmers. This design absorbs the minimal Native Android, open-source, zero-fixed-cost testing practices from two attached research reports (*Autonomous Android Visual E2E Testing* and *Automated Android Visual E2E Testing*) directly into Dairy Sathi's existing modular PRD (`docs/prd/`), 50-phase / 300-step implementation plan (`docs/plan/`), and 3-layer AI agent indexes (`docs/agent-index/`, `.qmd/`, `graphify-out/`).

No Android source code exists in the repository yet. This change updates documentation and index artifacts only so coding agents scaffold testable code from Phase 01 onward without pulling in paid SaaS tools, multi-framework harnesses, or unstable vision-language-model (VLM) CI gates.

## The Problem

Dairy Sathi's current QA specs ([12.3-automated-qa-chaos-engineering-village-beta-gates.md](../../docs/prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md), 17 lines) and plan phases (`track-09` Phases 44–45, `track-10` Phases 46–49) leave seven concrete gaps that will cause failures once implementation begins:

1.  **Missing screenshot harness behind existing assertions:** Phase 44 Step 261 requires a *"Night Vision screenshot sweep"* inside a JVM unit test file (`ContrastAuditTest.kt`), which can only compute color contrast math and cannot inspect rendered pixels or drop shadows. Phase 44 Step 260 requires `fontScale = 1.5f/2.0f` Gujarati conjunct checks with no screenshot library pinned in `2.2` or `gradle/libs.versions.toml`.
2.  **No OS-boundary E2E layer:** Compose `ui-test-junit4` cannot tap Android Photo Picker sheets, runtime permission dialogs, or WhatsApp/PDF `ACTION_SEND` share sheets, and no R8 release-APK black-box smoke tool is specified.
3.  **Unbounded CI and emulator expectations:** Phase 45 Step 266 requires API 26 and API 36 Room migration runs, yet standard private GitHub Actions Linux runners (`2 CPU / 8 GB RAM`) provide half of Android's minimum emulator RAM, `atd` images render blank screenshots, and Gradle Managed Devices (GMD) only supports API 27+.
4.  **No baseline storage cap or determinism contract:** Unpruned matrices across `47+` screens × `3` scripts × `2` themes × `3` font scales × `4` widths generate 1,000+ PNGs, bloating Git permanently. Recording PNGs on developer laptops guarantees anti-aliasing diffs against Linux CI.
5.  **No flake governance or `if: always()` artifact contract:** Phase 45 Step 269 (`android-ci.yml`) gates on exit codes only, lacks retry/quarantine rules aligned with `AGENTS.md §5`, and omits unconditional failure uploads (`logcat`, diff PNGs, view hierarchy, `~/.maestro/`).
6.  **Unstated deprecation and VLM safety boundaries:** Google officially deprecated standalone Firebase Test Lab (complete shutdown September 30, 2027), while Play Console's built-in Pre-Launch Report (`track-10` Step 292) still runs natively inside Play Console. Without explicit exclusions and terminology disambiguation, AI coding agents can add deprecated plugins, Git LFS, FTL CLI calls, or VLM test agents that collide with `AI` (*Artificial Insemination* in `12.6`) and leak real Banaskantha farmer slips.
7.  **Adjacent roadmap drift:** [IMPLEMENTATION_ROADMAP.md](../../docs/plan/IMPLEMENTATION_ROADMAP.md) lines 38–41 still cite older phase numbers (`37–38`, `39–41`, `42–46`) instead of the canonical plan's `44–45`, `46–48`, `49–50`.

## Goals

*   **Preserve frozen structural counts:** Keep **63 PRD specs** and **50 phases / 300 steps (6 steps/phase)** so `docs/agent-index/lookup.py`, `rebuild.py`, and all cross-reference anchors remain unbroken.
*   **Single canonical Layer 1 visual tool:** Pin **Roborazzi `1.82.0`** + **Robolectric `4.16+`** (requires **Java 21**, supports **API 36**) on **JUnit 4** for host-side JVM screenshots, keeping `ContrastAuditTest.kt` strictly as luminance math (`src/test/`) and `TouchTargetAuditTest.kt` (`60dp`/`72dp` bounds, TalkBack semantics) strictly on-device (`src/androidTest/`, avoiding `Robolectric #8660`).
*   **Zero-overlap 3-layer automated + field-beta pyramid:**
    *   Layer 1 (JVM): Roborazzi component/state/dialog/theme/font-scale snapshots.
    *   Layer 2 (on-device): Compose `ui-test-junit4` (8 in-process flows + `TouchTargetAuditTest`) + **Dropshots `0.6.0`** (8–12 full-display API 36 edge-to-edge/insets/cutout/`Noto Sans Gujarati`/Night Vision frames) + Android Test Orchestrator (`clearPackageData`).
    *   Layer 3 (black-box OS boundary): **Maestro CLI `v2.14.0`** (`>=2.13.0`, Apache-2.0) strictly for 3–5 cross-app/OS journeys, R8 release-APK smoke, and in-place upgrade smoke.
    *   Field gate: **Phase 48 Banaskantha Village Beta** (`20–50` budget rural phones) + 1–2 local USB phones for OEM skins, vendor fonts, glare, camera, BLE, and battery.
*   **Zero-fixed-cost CI & baseline storage discipline:** Split `android-ci.yml` into a JVM-only PR fast gate and a nightly/`run-device-tests`/release/local-KVM device tier (standalone API 26 migration check, never GMD; `google_apis` API 36 `-gpu swiftshader_indirect` with Demo Mode, never `atd`). Cap plain-Git baselines at `<=80` PNGs / `<=25 MB` via orthogonal `gu`-first pruning, Linux-CI-only recording, and `baseline_manifest.json` (no Git LFS, no fork-PR write tokens).
*   **Tight diff tolerances for rural usability:** Programmatic luminance math + `<=0.1–0.2%` pixel tolerance on Night Vision zero-shadow and cropped Gujarati headers; `cropOn` + `thresholdPercentage >= 98–99%` in Maestro (never default `95.0%`).
*   **Self-enforcing flake governance & telemetry hygiene:** 4 rules (`retry once to detect`, self-expiring `docs/qa/quarantine.json` `<=14d` in non-blocking running lane, merged JUnit/Maestro XML gating with zero `|| true`, weekly flake rate in `PRE_RELEASE_QA_REPORT.md`), `if: always()` failure artifacts, and `analytics_opt_out = true` during automated E2E runs.
*   **Explicit deprecation, privacy & exclusion rules:** Ban `gcloud firebase test`/FTL API and paid cloud device farms; keep Play Console Pre-Launch Report explicitly scoped as an advisory non-blocking check; exclude autonomous VLM test agents from CI and the 50-phase plan (out-of-repo local authoring on `MockDataGenerator` only, named *"VLM test agents"*); add plain-English QA glossary terms in `12.6`; keep `12.3` compact (~45–65 lines with `##` headings).
*   **Fresh indexes & zero stubs:** Re-run `rebuild.py --with-graph`, `qmd update`, `lookup.py check`, and `scripts/check-stubs.sh` with zero errors.

## Non-Goals

*   Adding a 64th PRD spec (`12.7`) or Phases 51+ / changing the 6-steps-per-phase invariant.
*   Multi-framework tooling: Flutter/Patrol, React Native/Detox, hybrid WebView harnesses.
*   Appium 2.x, OpenCV, Airtest/Poco.
*   Deprecated standalone `com.android.compose.screenshot` plugin, dual Roborazzi + AGP Preview Screenshot Testing setups, or `AndroidUiTestingUtils` wrapper abstractions.
*   Self-hosted Redroid GPU containers or DeviceFarmer STF / RethinkDB physical device farms.
*   Paid cloud device farms (Firebase Test Lab, paid DDP, Maestro Cloud) or paid visual SaaS (Chromatic, etc.).
*   Git LFS, S3/R2 object-storage infra before exceeding the `25 MB` cap, self-hosted visual review servers (Screenshotbot / VRT), Allure, or OpenTelemetry Android SDK/collectors.
*   Figma Code Connect / W3C DTCG design-token pipelines.
*   Autonomous **VLM test agents** (`DroidRun`/`Mobilerun`, `maestro mcp` CI loops) as CI steps or PR merge gates, or companion APKs (`mobilerun-portal`).
*   Copying raw research benchmark tables/prose from the two PDFs into `docs/prd/` or `docs/plan/`.
*   Fixing unrelated `12.5:8` (`"MediaPipe Edge"` → `"LiteRT-LM Gemma 3"`) wording inside this design (logged separately as optional cleanup).

## Open Questions

*   **Question 1:** During Phase 01 scaffolding, does **Roborazzi `1.82.0` + Robolectric `4.16+` (Java 21)** pass `./gradlew testDebugUnitTest` cleanly against Dairy Sathi's exact pinned **Kotlin `2.5.0` / AGP `9.5.3` / Gradle `9.6` / Compose BOM `2026.11.00`** stack? *(If blocked by upstream lag at scaffold time, fall back to stabilized AGP `9.5.3` Preview Screenshot Testing before Phase 05.)*
*   **Question 2:** Does **Dropshots `0.6.0`** build cleanly against **AGP `9.5.3` / Gradle `9.6` / Kotlin `2.5.0` / API 36** during Phase 01/45 wiring? *(Verified latest stable version is `0.6.0`; AGP 9.5 compatibility requires first-build check.)*
*   **Question 3:** Does Google Play Console's built-in Pre-Launch Report remain free and unchanged after **September 30, 2027**? *(Official deprecation notices target standalone Firebase Test Lab console and developer APIs, not Play Console's native report; Step 292 treats it as an advisory check rather than a hard CI gate.)*

## Critical User Journeys (CUJs)

### CUJ 1: AI Coding Agent Scaffolds & Implements a Feature Screen Safely
*   **Given:** A coding agent reads `docs/INDEX.md`, `lookup.py spec 12.3`, `2.2`, and `track-01` Phase 01/05 before writing Compose UI code.
*   **When:** It sets up `gradle/libs.versions.toml`, builds a feature screen, and authors tests.
*   **Then:** It installs **only** the single pinned Layer 1 tool (`Roborazzi 1.82.0` + `Robolectric 4.16+`, Java 21, JUnit 4), adds `Modifier.semantics { testTagsAsResourceId = true }` for release-safe selectors, keeps `ContrastAuditTest.kt` math-only and `TouchTargetAuditTest.kt` in `src/androidTest/`, and does not introduce excluded tools (FTL, Git LFS, Appium, VLM CI steps, standalone `com.android.compose.screenshot`).

### CUJ 2: PR Fast Gate Detects Gujarati Clipping or Night Vision Regression Within Free CI Limits
*   **Given:** A pull request modifies a Compose screen using `Noto Sans Gujarati` or Night Vision `#000000`/`#FF0000` tokens.
*   **When:** `.github/workflows/android-ci.yml` runs on a standard `2 CPU / 8 GB RAM` Ubuntu runner.
*   **Then:** No emulator boots. The workflow runs `check-stubs.sh`, `check-strings-parity.py`, `check-security-invariants.sh` (rejecting `gcloud firebase test`, `|| true`, expired `quarantine.json`, baseline byte overflow `>25 MB`), `maestro check-syntax`, unit tests (incl. `ContrastAuditTest`), Layer 1 Roborazzi diffs (orthogonal `gu`-first matrix, Linux-CI baselines, `<=0.1–0.2%` tight check on Night Vision/cropped Gujarati headers), `lintDebug`, and `assembleDebug`, gating on parsed JUnit XML and uploading failure diffs via `if: always()`.

### CUJ 3: Nightly / Release Device Tier & Banaskantha Beta Validate Real OS & OEM Fidelity
*   **Given:** A UI-labeled PR, nightly cron, or release tag (`v*.*.*`) triggers the device tier (or a developer runs it on local Linux KVM / 1–2 USB phones).
*   **When:** Layer 2 (`ui-test-junit4` + `Dropshots 0.6.0` + Orchestrator on `google_apis` API 36 `-gpu swiftshader_indirect` with Demo Mode + standalone API 26 migration run) and Layer 3 (`Maestro CLI v2.14.0` on 3–5 OS-boundary flows + R8 release APK smoke + upgrade smoke) execute with `analytics_opt_out = true`.
*   **Then:** In-process Room/Sync/Mock-Data assertions pass in `ui-test-junit4`, edge-to-edge/cutout/Gujarati shaping frames pass in Dropshots, Photo Picker/`ACTION_SEND`/R8/upgrade flows pass in Maestro (`cropOn`, `thresholdPercentage >= 98–99%`), failures upload `logcat` + PNGs + `~/.maestro/` via `if: always()`, and Phase 48 Banaskantha farmers validate OEM skins/glare/cameras/battery with real farmer PII stripped before any regression enters automated fixtures.

## Technical Plan (Architecture)

This design adds zero runtime app code, zero Room/Firestore schema changes, and zero extra PRD specs or plan phases. It rewires the existing **63-spec PRD** and **50-phase / 300-step plan** around a single-source-of-truth testing contract.

### 1. Three-Layer Automated Pyramid + Field Beta Gate

```text
PR Fast Gate (ubuntu-latest, 2 CPU / 8 GB RAM — NO emulator, zero fixed cost)
  ├── Static guards: check-stubs.sh · check-strings-parity.py · check-security-invariants.sh · maestro check-syntax
  ├── Unit & math:   JUnit 4 + MockK 1.14.13 + Turbine 1.2.1 + ContrastAuditTest (luminance math only)
  ├── Layer 1 (JVM): Roborazzi 1.82.0 + Robolectric 4.16+ (Java 21, @GraphicsMode(NATIVE), pixelCopyRenderMode)
  │                  Orthogonal gu-first matrix (<=80 PNGs / <=25 MB plain Git, Linux-CI recorded)
  └── Build & lint:  lintDebug · assembleDebug (parsed JUnit XML gate, if: always() diff/report artifacts)

Device Tier (nightly cron · `run-device-tests` label · release tag `v*.*.*` · local Linux KVM / 1–2 USB phones)
  ├── Layer 2 (In-process, google_apis API 36, -gpu swiftshader_indirect, Demo Mode, animations=0, NOT atd)
  │     ├── Compose ui-test-junit4: 8 Step 267 CRUD/Room/Claim/Mock/offline-mic flows + TouchTargetAuditTest (60dp/72dp)
  │     └── Dropshots 0.6.0 + Android Test Orchestrator (clearPackageData): 8–12 full-display API 36 frames
  ├── Standalone API 26 Migration Check (headless emulator or USB phone — NOT GMD, which requires API 27+)
  └── Layer 3 (Black-box OS boundary): Maestro CLI v2.14.0 (Apache-2.0, testTagsAsResourceId=true, cropOn >=98–99%)
        3–5 flows: Photo Picker · permissions · PDF ACTION_SEND · R8 release APK smoke (P46) · upgrade smoke (P47)

Real-OEM Field Gate (Permanent)
  └── Phase 48 Banaskantha Village Beta (20–50 budget ₹8k–₹12k phones) + Play Console Pre-Launch Report (advisory only)
        Real OEM skins, vendor fonts, glare, wet/gloved taps, CameraX, BLE RFID, <5%/hr battery.
        Sanitized P0/P1 regressions (zero farmer PII) convert back into Layer 1/2 synthetic fixtures.
```

### 2. Zero-Overlap Ownership Boundary

Every defect class has exactly one primary owner. Flows are never duplicated across Kotlin (`ui-test-junit4`) and YAML (`Maestro`).

| Layer | Tool / Pin | Owns | Never Tests | Runner / Trigger |
| :--- | :--- | :--- | :--- | :--- |
| **Static** | `check-stubs.sh`, `check-strings-parity.py`, `check-security-invariants.sh`, `maestro check-syntax` | Stubs, `gu`/`hi`/`en` key parity, forbidden deps/FTL/`|| true`/PNG budget/quarantine expiry, YAML syntax | Visual rendering, runtime flows | Local + PR Fast Gate |
| **Unit / Math** | JUnit 4, `mockk:1.14.13`, `turbine:1.2.1`, `ContrastAuditTest` | Domain rules, Room math, WCAG luminance ratios, AI/BYOK breakers, `PhoneOtpRateLimiter` | Pixels, drop shadows, OS dialogs | Local + PR Fast Gate |
| **Layer 1 (JVM Visual)** | `Roborazzi 1.82.0`, `Robolectric 4.16+` (Java 21, `src/test`) | ~15–25 component/state/dialog/sheet states, `gu` `1.5f/2.0f` overflow, Night Vision frames | Compose ATF / `60dp` bounds (`Robolectric #8660`), OEM fonts, real `WindowInsets` | Local check / Linux CI PR Fast Gate (record on Linux CI only) |
| **Layer 2 (On-Device)** | `ui-test-junit4`, `Dropshots 0.6.0`, Orchestrator (`src/androidTest`) | 8 Step 267 Room/sync/FSM/mock/offline-mic flows, `TouchTargetAuditTest`, 8–12 API 36 edge-to-edge/cutout/`Noto Sans Gujarati`/Night Vision frames | Cross-app Photo Picker, share sheets, R8 external launch | Nightly / `run-device-tests` / release tag / local KVM |
| **Layer 3 (Black-Box)** | `Maestro CLI v2.14.0` (`.maestro/**`, Apache-2.0) | 3–5 OS-boundary flows (Photo Picker, permissions, PDF `ACTION_SEND`, R8 `<15 MB` smoke, `v1.0.0 → v1.0.1` upgrade) | Internal Room `sync_queue == 0` checks, duplicate Step 267 CRUD | Nightly / release tag / USB phone (`check-syntax` on PR) |
| **Field Gate** | Banaskantha Beta + 1–2 USB phones + Play Pre-Launch (advisory) | Budget OEM ROMs, vendor fonts, wet/gloved taps, sunlight glare, BLE RFID, camera OCR, battery | Primary PR merge gating | Phase 48 & pre-release |
| **Excluded (Out of Repo)** | *VLM test agents* (optional local dev only) | Draft YAML or diff-triage notes on `MockDataGenerator` (`sync_status: 'excluded'`) with human PR review | Never CI, never merge gate, never real farmer slips, never central Gemini/BYOK quota | Out-of-repo dev machine only |

### 3. Orthogonal Visual Matrix, Baseline Storage & Diff Tolerances

*   **Matrix Pruning (breaks Cartesian explosion):**
    *   Default state/layout snapshots: **`gu`, `1.0f`, Sunlight theme** (~15–25 high-risk screens/states).
    *   Font-scale stress (`1.5f` non-wrap + `2.0f` scroll): **Sunlight + `gu` only** (~10–12 captures).
    *   `en` / `hi` snapshots: component-level only where copy expands or tabular numerals align (`Roboto Mono`, 12-digit NDDB tags). Full `2,000+` key parity stays in `check-strings-parity.py`.
    *   Night Vision (`#000000`/`#FF0000`, zero elevation): pure-Kotlin `ContrastAuditTest.kt` + **4–6 rendered dark frames** (no bright white pixels, no drop shadows).
    *   Responsive widths: keep Dairy Sathi's `320dp`, `360dp`, `720dp`, `1024dp` checks (`Step 264`) without multiplying all themes × locales.
    *   Offline font pin: bundle `Noto Sans Gujarati` in `res/font/` (never downloadable fonts) so JVM, emulator, and offline devices render deterministically.
*   **Tolerance Split:**
    *   Night Vision zero-shadow & cropped Gujarati matra headers: **`<= 0.1–0.2%`** pixel diff ratio (plus programmatic max-luminance assertion).
    *   Maestro `assertScreenshot`: explicit `cropOn` + **`thresholdPercentage >= 98–99%`** (never default `95.0%`, which hides clipped matras or wrong `₹` digits).
    *   Non-critical full-screen layouts: **`<= 0.5–1.0%`** diff ratio only.
*   **Baseline Storage & Recording Discipline (Zero Fixed Cost):**
    *   **Plain Git only** while baselines stay **`<= 80` PNGs and `<= 25 MB`** total (enforced by `check-security-invariants.sh`; **no Git LFS**; never placed in `app/src/main/assets/`).
    *   **Escalation trigger:** If baselines exceed `80` PNGs or `25 MB`, migrate binary PNGs to free-tier S3-compatible object storage (e.g., Cloudflare R2) with only the SHA-256 JSON manifest tracked in Git.
    *   **Linux-CI-only recording:** Re-record via a `workflow_dispatch` CI job on the exact same pinned Linux container (`ubuntu-latest`, JDK 21, `-gpu swiftshader_indirect` for Dropshots). Never commit laptop-rendered PNGs. External fork PRs run without repo write tokens and upload diff artifacts only.
    *   **Fingerprint manifest (`baseline_manifest.json`):** Stores container image digest, JDK version, emulator API/system image/density/resolution, Roborazzi/Robolectric/Dropshots/Maestro versions, and SHA-256 per baseline PNG (composite Dropshots key: `API_density_resolution_abi`).
*   **Emulator Determinism (Layer 2 & 3):**
    *   `google_apis` x86_64 **API 36** image + `-gpu swiftshader_indirect` (never `aosp-atd`/`google-atd` for visuals).
    *   Shared setup script enables ADB System UI Demo Mode (`com.android.systemui.demo`), sets `window_animation_scale`, `transition_animation_scale`, and `animator_duration_scale` to `0`, hides IME unless testing keyboard insets, and clears `EditText` focus before capture.
    *   State-based waits only (`IdlingResource` / virtual clock / Maestro settle engine — never `Thread.sleep()`).
    *   Force `analytics_opt_out = true` and disable Crashlytics collection during automated E2E runs so synthetic tests never pollute production Firebase telemetry or Spark quotas.

### 4. Four-Rule Flake Governance & Artifact Contract

1.  **Retry once to detect, never to hide:** One automatic rerun distinguishes infra/boot faults from code flips; every pass-on-retry is logged as a confirmed flake.
2.  **Self-expiring quarantine (`docs/qa/quarantine.json`):** Quarantined tests move to a non-blocking lane that **still executes and reports** (consistent with `AGENTS.md §5` — never deleted or silenced to turn CI green). Schema:
    ```json
    [{ "test_id": "string", "owner": "string", "issue": "url-or-id", "reason": "string", "expires_on": "YYYY-MM-DD" }]
    ```
    `expires_on` must be `<= 14 days` from creation; `check-security-invariants.sh` fails CI if any entry is expired.
3.  **Merged XML gate (never raw exit code):** Parse merged JUnit/Maestro XML reports in CI and fail on any failure **or zero tests executed**. `check-security-invariants.sh` bans `|| true` on test commands and bans `gcloud firebase test`.
4.  **Weekly flake-rate tracking:** Record per-test flake rate (`pass-on-retry / total runs`, target `<2%`, alert `>3–5%`) and quarantine status in `docs/qa/PRE_RELEASE_QA_REPORT.md` (`Step 270`). Defer test sharding until a single-device suite exceeds `10–15 min`.

*   **Unconditional Failure Artifacts (`if: always()`):** Upload JUnit XML, Roborazzi/Dropshots actual + ref + diff PNGs, `logcat`, view hierarchy XML, and explicit `~/.maestro/` captures (`14–30` day TTL). Classify failures into: (1) infra/boot crash, (2) timing/readiness flake, (3) selector/UI drift, (4) real defect.

### 5. Single Canonical Home Mapping (Zero Duplication, Zero Research Dumps)

| Concept | Single Canonical Home | Light Cross-Ref Only |
| :--- | :--- | :--- |
| Excluded testing tools & non-goals | `docs/prd/01-product-and-adrs/1.4-product-scope-boundaries.md` (1 concise bullet) | `12.3` links to `1.4` |
| Pinned testing tool versions (`Roborazzi 1.82.0`, `Robolectric 4.16+`, `Dropshots 0.6.0`, `Maestro v2.14.0`, Orchestrator) | `docs/prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md:32` | `track-01:27` (`Step 002`) |
| 3-layer + beta pyramid, orthogonal matrix, baseline cap, tolerance split, 4 flake rules, VLM synthetic-only policy | `docs/prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md` (~50–65 lines, `##` headings) | `track-09` (P44–P45), `track-10` (P46–P48) |
| FTL ban (`Sep 30, 2027`), Play Pre-Launch advisory boundary, 2-CPU/8 GB CI runner constraint, fork-token rule | `docs/prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md` (2 concise lines) | `track-10` Steps `278`, `291`, `292` |
| Plain-English QA glossary & `"VLM test agents"` disambiguation | `docs/prd/12-android-nfrs-qa-and-release/12.6-domain-glossary.md` (8–10 rows) | `12.3` links to `12.6` |
| Stale phase-number sync (`37–38`, `39–41`, `42–46` → `44–45`, `46–48`, `49–50`) | `docs/plan/IMPLEMENTATION_ROADMAP.md:38-41` | None |
| Concrete Gradle, script, CI YAML, and test-file contracts | `track-01` (`P01`, `P05`), `track-09` (`P44–P45`), `track-10` (`P46–P49`) | Rebuild `docs/agent-index/`, `.qmd/`, `graphify-out/` |

*   **Dependency Note on `docs/agent-index/`:** `rebuild.py` computes `prd_atomic_specs` dynamically while `lookup.py` validates `phase in 1..50` and `step in 1..300`. Keeping 63 specs and 50 phases / 300 steps (6/phase) requires zero Python index-code edits—only running `python3 docs/agent-index/rebuild.py --with-graph && ~/.local/share/pnpm/bin/qmd update` after doc edits. New target paths (`.maestro/**`, `docs/qa/quarantine.json`, `scripts/setup-emulator-determinism.sh`, `baseline_manifest.json`) stay space-free and backticked.

## Alternatives Considered

### Alternative A: Add a 64th PRD Spec (`12.7-automated-visual-e2e-testing.md`)
*   **Pros:** Keeps `12.3` at 17 lines and gives visual E2E testing its own standalone URL and `lookup.py spec 12.7` entry.
*   **Cons:** Splits QA authority across two files (agents reading QA specs must load both), breaks hardcoded `63`-spec anchors across 7+ docs (`CONTEXT_LEDGER.md`, `docs/INDEX.md`, `README.md`, `docs/prd/README.md`, `docs/prd/12-android-nfrs-qa-and-release/README.md`, `docs/plan/IMPLEMENTATION_ROADMAP.md`, `docs/plan/implementation-plan/README.md`), and increases churn for ~45 lines of policy.
*   **Reason for Rejection:** Rejected by author: `12.3` is only 17 lines today and expands cleanly to ~50–65 lines with `##` headings while preserving the `63`-spec and `50/300` index invariants.

### Alternative B: Keep Both Roborazzi and AGP Preview Screenshot Testing
*   **Pros:** AGP preview suites offer low-friction static `@Preview` HTML diffs; Roborazzi handles interactive states, clicks, and dialogs.
*   **Cons:** Violates the repo's single-choice architecture rule (`1.5`), doubles Gradle plugin/cache setup, doubles baseline storage pressure, and mixes an alpha/canary-lineage AGP test-suite DSL with a mature Robolectric plugin.
*   **Reason for Rejection:** Rejected by author: Standardize on **Roborazzi `1.82.0`** alone so dialogs (`ConflictCourtroom`, `OfflineAssistantModal`, `UpdatePromptDialog`), sheets, and interactive states are covered by one tool; keep AGP `9.5.3` preview suites solely as a documented fallback if Phase 01 scaffolding hits an upstream Kotlin `2.5.0` incompatibility.

### Alternative C: Use Paparazzi as Layer 1 Host Renderer
*   **Pros:** Fast static renders without Robolectric startup overhead; can render accessibility overlays visually.
*   **Cons:** Clamps tall captures to `1,000 px`, lacks pre-capture clicks/dialogs/animations, and historically breaks on blind AGP upgrades.
*   **Reason for Rejection:** Rejected by author: Dairy Sathi's scrollable forms, `2.0f` Dynamic Type audits, and multi-window dialogs require interactive full-height JVM rendering without `1,000 px` clamping.

### Alternative D: Use Git LFS or Paid Object Storage / Self-Hosted Review Server from Day 1
*   **Pros:** Avoids binary PNGs in standard Git history; visual review servers offer web diff approval UIs.
*   **Cons:** Git LFS slows every non-UI CI clone, introduces hook/network failures, and hits free bandwidth quotas; paid S3/Chromatic violates Dairy Sathi's zero-fixed-cost invariant; self-hosted Screenshotbot/Visual Regression Tracker adds server maintenance for a solo/small team.
*   **Reason for Rejection:** Rejected by author: With an orthogonal `gu`-first matrix capped at `<= 80` PNGs / `<= 25 MB`, plain Git gives native inline PR image diffs at `$0` cost and zero extra infrastructure; free-tier S3-compatible storage (Cloudflare R2 + SHA-256 JSON manifest) stays documented only as the post-`25 MB` escalation path.

### Alternative E: Run Self-Hosted Redroid + DeviceFarmer STF Physical Farm
*   **Pros:** Full control over containerized Linux-Android emulators and physical OEM devices in CI.
*   **Cons:** Requires dedicated KVM/Docker host operations, RethinkDB/Node infrastructure, and hardware maintenance incompatible with zero-fixed-cost rural-app development.
*   **Reason for Rejection:** Rejected by author: Play Console Pre-Launch Report (advisory), 1–2 local USB phones, and the mandatory Phase 48 Banaskantha Village Beta (`20–50` real farmer phones) cover OEM fidelity without farm operations.

### Alternative F: Embed Autonomous VLM Test Agents (`DroidRun` / `Mobilerun` / `maestro mcp` CI Loops) as Layer 4 Merge Gates
*   **Pros:** Can explore dynamic UI changes and recover from selector churn without writing manual assertions.
*   **Cons:** High token cost (`$0.12–$2.02` per uncached flow in research benchmarks), low cross-app long-horizon reliability, documented PII-leakage/prompt-injection/backdoor/hallucination risks, companion-APK surface (`mobilerun-portal`), and terminology collision with `AI` (*Artificial Insemination*) in `12.6`.
*   **Reason for Rejection:** Rejected by author: VLM test agents are excluded from CI and the 50-phase plan; optional out-of-repo local authoring/diff-triage is allowed strictly on `MockDataGenerator` synthetic data with human PR review and zero merge-gate authority.

### Alternative G: Run API 26 + API 36 Emulator Suites on Every PR
*   **Pros:** Catches every OS/inset/migration issue immediately on every commit.
*   **Cons:** Standard private GitHub Actions Linux runners (`2 CPU / 8 GB RAM`) carry only half of Android's minimum emulator RAM, risking OOM stalls and rapid exhaustion of free Actions minutes; GMD cannot run API 26 (`API 27+` floor).
*   **Reason for Rejection:** Rejected by author: Keep the PR Fast Gate strictly JVM-only and trigger the device tier on nightly cron, `run-device-tests` label, release tags, or local KVM, with API 26 migrations running standalone (not GMD).

### Alternative H: Rewrite All 8 Phase 45 Step 267 Flows in Maestro YAML
*   **Pros:** Single black-box YAML syntax for functional journeys.
*   **Cons:** Duplicates maintenance against existing `ui-test-junit4` requirements and loses direct in-process Room/fake-clock assertions (`±₹0.05` PDF math, `0` `sync_queue` rows for Mock Data, Alert 15/17 locks).
*   **Reason for Rejection:** Rejected by author: Retain the 8 in-process flows in `ui-test-junit4` and restrict Maestro CLI strictly to 3–5 OS-boundary/R8/upgrade flows impossible in Compose UI tests.

--------------------------------------------------------------------------------

## Non-Functional Requirements

*   **Security & Privacy:**
    *   Zero real farmer slips, phone numbers, ear tags, or production Firebase credentials in automated test fixtures, baselines, or optional local VLM sessions (enforce `MockDataGenerator` with `is_mock_data = 1`, `sync_status: 'excluded'`).
    *   Ban `gcloud firebase test` / FTL SDK calls and paid cloud farms; block external fork PRs from accessing repository write tokens or secrets (diff artifacts only).
    *   Force `analytics_opt_out = true` and disable Crashlytics collection during automated E2E runs.
    *   Keep all screenshot baselines out of `app/src/main/assets/` and keep `Roborazzi`/`Dropshots`/`Orchestrator` strictly in `testImplementation`/`androidTestImplementation` (zero release APK bloat, zero `16 KB` page-alignment impact).
*   **Performance & Cost:**
    *   PR Fast Gate stays emulator-free and runs within standard free GitHub Actions Linux runners (`2 CPU / 8 GB RAM`).
    *   Plain-Git baselines hard-capped at `<= 80` PNGs / `<= 25 MB` (enforced by `check-security-invariants.sh`).
    *   Release APK remains `< 15 MB` (`verifyApkSizeBudget` unchanged).
    *   Defer sharding until a single-device suite exceeds `10–15 min`; skip Allure/ReportPortal/OpenTelemetry test servers.
*   **Rollout & Rollback:**
    *   Docs-only change; zero impact on existing code or data schemas (`Room v3.5.0` untouched).
    *   During future implementation, Phase 05 runs Roborazzi in **report-only mode** first to calibrate thresholds on pinned Linux CI; Phases 44–45 flip to PR-blocking after one clean green Linux CI cycle.
    *   Rollback uses the `quarantine.json` non-blocking lane (with `<= 14d` expiry) — never `|| true` and never deleting failing tests (`AGENTS.md §5`).
    *   Keep `12.3` compact (~50–65 lines with `##` headings) so coding-agent lookups (`lookup.py spec 12.3`) stay small and cache-friendly.

--------------------------------------------------------------------------------

### Additional Resources

*   Source research reports (read-only extracts; never modified): *Autonomous Android Visual E2E Testing* (29 pp.) and *Automated Android Visual E2E Testing* (21 pp.).
*   Predecessor brief: [concepts_brief.md](concepts_brief.md).
*   Core project docs: [docs/INDEX.md](../../docs/INDEX.md), [CONTEXT_LEDGER.md](../../CONTEXT_LEDGER.md), [12.3](../../docs/prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md), [12.4](../../docs/prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md).
*   External verifications (Dec 2026): Google Firebase Test Lab deprecation/shutdown notice (`Sep 30, 2027`), Play Console Pre-Launch Report docs, Roborazzi `1.82.0` (AGP 9.x), Robolectric `4.16+` (API 36, Java 21), Dropshots `0.6.0`, Maestro CLI `v2.14.0`.

--------------------------------------------------------------------------------

## Detailed Implementation Plan

All edits below are **documentation and generated-index updates only**. Keep **63 PRD specs** and **50 phases / 300 steps (6 steps/phase)** unchanged. Never modify `docs/sources/` or original attached PDFs.

### Target Files to Modify (Single Unified List)

#### 1. `docs/prd/01-product-and-adrs/1.4-product-scope-boundaries.md` (Modify)
*   **Type / Scope:** PRD — Module 01 (Scope Boundaries)
*   **Proposed Changes:** Under `Explicitly Out of Scope for MVP`, add **one concise bullet** listing explicitly excluded QA/testing tools so coding agents do not add them from training defaults: multi-framework harnesses (Flutter/Patrol, React Native/Detox, WebView), Appium 2.x/OpenCV/Airtest/Poco, deprecated standalone `com.android.compose.screenshot` and dual Roborazzi + AGP Preview setups, `AndroidUiTestingUtils`, Redroid/DeviceFarmer STF farms, paid cloud device farms (FTL, paid DDP, Maestro Cloud) and paid visual SaaS, Git LFS, pre-`25 MB` S3/self-hosted visual review servers, Allure/OpenTelemetry collectors, Figma DTCG pipelines, and autonomous VLM test agent CI/merge gates.

#### 2. `docs/prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md` (Modify)
*   **Type / Scope:** PRD — Module 02 (Stack Matrix, line 32 `Testing` row)
*   **Proposed Changes:** Update the `Testing` row to pin the exact selected tools and versions: **JUnit 4**, `mockk:1.14.13`, `turbine:1.2.1`, **Roborazzi `1.82.0`** + **Robolectric `4.16+`** (Java 21, API 36, `src/test`), Room in-memory DB, Compose `ui-test-junit4` + **Dropshots `0.6.0`** + Android Test Orchestrator (`src/androidTest`), **Maestro CLI `v2.14.0`** (`>=2.13.0`, Apache-2.0, `.maestro/**`), `benchmark-macro-junit4:1.5.0`, `profileinstaller:1.4.1`. Note Phase 01 first-build verification against Kotlin `2.5.0` / AGP `9.5.3` / Gradle `9.6` / Compose BOM `2026.11.00`.

#### 3. `docs/prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md` (Modify)
*   **Type / Scope:** PRD — Module 12 (Canonical QA Spec; expand from 17 lines to ~55–65 lines with `##` headings for surgical `lookup.py spec 12.3` slicing)
*   **Proposed Changes:**
    *   `## 1. Automated Pyramid & Zero-Overlap Ownership`: Compact table covering Static (`check-stubs.sh`, `check-strings-parity.py`, `check-security-invariants.sh`, `maestro check-syntax`), Unit/Math (`JUnit 4`, `MockK`, `Turbine`, `ContrastAuditTest` luminance math only), Layer 1 (`Roborazzi 1.82.0` + `Robolectric 4.16+`, Java 21, interactive states/dialogs, no Compose ATF per `Robolectric #8660`), Layer 2 (`ui-test-junit4` 8 flows + `TouchTargetAuditTest` + `Dropshots 0.6.0` 8–12 API 36 frames + Orchestrator `clearPackageData`, noting `Noto Sans Gujarati` shaping is a Dairy Sathi `9.2`/`2.6` requirement), Layer 3 (`Maestro CLI v2.14.0`, 3–5 OS-boundary/R8/upgrade flows only, `testTagsAsResourceId = true`, `cropOn` + `thresholdPercentage >= 98–99%`), and Field Gate (Banaskantha Beta + 1–2 USB phones). Cross-link `1.4` for exclusions and `12.6` for glossary terms.
    *   `## 2. Visual Matrix, Baseline Storage & Determinism`: Orthogonal `gu`-first matrix (`gu` `1.0f` Sunlight default; `1.5f/2.0f` in Sunlight `gu` only; `en`/`hi` component-level only; Night Vision math + 4–6 dark frames; responsive widths per Step 264; bundled `res/font/noto_sans_gujarati*`), tight diff tolerances (`<= 0.1–0.2%` Night Vision & cropped Gujarati headers; `<= 0.5–1.0%` non-critical full layouts), plain-Git cap `<= 80` PNGs / `<= 25 MB` (no Git LFS; Cloudflare R2 + SHA-256 manifest escalation path; never inside `app/src/main/assets/`), Linux-CI-only recording + `baseline_manifest.json` + composite Dropshots key (`API_density_resolution_abi`), `google_apis` API 36 `-gpu swiftshader_indirect` (never `atd`), ADB Demo Mode + animation scales `0` + cleared `EditText` focus, state-based waits only, standalone API 26 migration runner (not GMD), and `analytics_opt_out = true` during E2E runs.
    *   `## 3. Flake Governance, Artifacts & VLM Test Agent Policy`: The 4 rules (retry once to detect & log pass-on-retry; self-expiring `docs/qa/quarantine.json` `<= 14d` in non-blocking executing lane preserving `AGENTS.md §5`; merged JUnit/Maestro XML gate banning `|| true` & zero-tests pass; weekly flake rate `<2%` target / `>3–5%` alert in `PRE_RELEASE_QA_REPORT.md`; defer sharding until `>10–15 min`), `if: always()` artifact uploads (XML, actual/ref/diff PNGs, `logcat`, view hierarchy, `~/.maestro/`, `14–30d` TTL), and 1-sentence out-of-repo policy for *VLM test agents* (optional local authoring/triage only, `MockDataGenerator` synthetic data only, zero real farmer slips, zero central Gemini/BYOK quota, human PR review, advisory only).
    *   `## 4. Chaos Engineering Matrix & Village Beta Gates`: Preserve existing 5-scenario Chaos matrix and Banaskantha Beta gate verbatim (noting sanitized P0/P1 visual regressions feed back into Layer 1/2 synthetic fixtures).

#### 4. `docs/prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md` (Modify)
*   **Type / Scope:** PRD — Module 12 (Distribution & CI Policy)
*   **Proposed Changes:** Add 2 concise bullets under `Release Pipeline`: (a) **Firebase Test Lab ban** — ban `gcloud firebase test`, FTL SDK/API, and paid cloud device farms (officially deprecated; shutdown **Sep 30, 2027**; distinct from FCM InstanceId API shutdown Sep 29, 2027); clarify Play Console's built-in **Pre-Launch Report** remains an optional, non-blocking advisory check (not a CI gate); (b) **CI runner & fork-token rule** — PR Fast Gate runs JVM-only on standard `2 CPU / 8 GB RAM` GitHub Linux runners (device tier runs nightly/`run-device-tests`/release/local KVM), and external fork PRs run without write tokens (diff artifacts only).

#### 5. `docs/prd/12-android-nfrs-qa-and-release/12.6-domain-glossary.md` (Modify)
*   **Type / Scope:** PRD — Module 12 (Glossary)
*   **Proposed Changes:** Append a compact **QA & Visual Testing Glossary** sub-table (10 plain-English rows): `Baseline / Golden PNG`, `Black-Box E2E (Maestro)`, `Demo Mode (ADB)`, `Edge-to-Edge / WindowInsets`, `Flake`, `Gray-Box UI Test (ui-test-junit4)`, `Host-Side JVM Screenshot Test (Roborazzi)`, `On-Device Screenshot Test (Dropshots)`, `Quarantine (quarantine.json)`, and `VLM Test Agent` (explicitly distinguished from `AI` = Artificial Insemination and *AI Sathi*).

#### 6. `docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md` (Modify)
*   **Type / Scope:** Plan — Track 01 (Phases 01 & 05; exact 6 steps/phase preserved)
*   **Proposed Changes:**
    *   **Phase 01 Step 002 (`gradle/libs.versions.toml`):** Add `Roborazzi 1.82.0` + `Robolectric 4.16+` (Java 21, JUnit 4), `Dropshots 0.6.0`, and Android Test Orchestrator (`testImplementation`/`androidTestImplementation` only); record Phase 01 first-build compatibility check against Kotlin `2.5.0` / AGP `9.5.3` / Gradle `9.6` / Compose BOM `2026.11.00` (fallback: stabilized AGP `9.5.3` Preview Screenshot Testing before Phase 05).
    *   **Phase 01 Step 003 (`app/build.gradle.kts`):** Note `isIncludeAndroidResources = true` and `robolectric.pixelCopyRenderMode` for Roborazzi, Orchestrator `clearPackageData`, and `verifyApkSizeBudget` inspecting release APK only (excluding `test`/`androidTest`/baselines).
    *   **Phase 01 Step 006 (static checks & `.gitignore`):** Add `scripts/setup-emulator-determinism.sh` (Demo Mode + animation scales `0` + IME/focus clear) and document `testTagsAsResourceId = true` convention for all Compose interactive surfaces.
    *   **Phase 05 Step 026 / Step 030:** Note `ContrastAuditTest.kt` stays pure-Kotlin luminance math in `src/test/`, and add first Sunlight / Night Vision / Gujarati `1.0x–2.0x` **Roborazzi report-only baseline** calibration hook (Linux CI only) plus `testTagsAsResourceId` on `DairyCard`/shell primitives.

#### 7. `docs/plan/implementation-plan/track-09-phases-41-45-settings-i18n-qa-perf.md` (Modify)
*   **Type / Scope:** Plan — Track 09 (Phases 44 & 45; exact 6 steps/phase preserved)
*   **Proposed Changes:**
    *   **Phase 44 Step 260:** Anchor orthogonal `gu`-first `1.5f/2.0f` Roborazzi snapshots (`src/test/`) with `en`/`hi` component checks only and `<= 0.1–0.2%` tight threshold on cropped Gujarati headers.
    *   **Phase 44 Step 261:** Split the misplaced Night Vision screenshot sweep out of JVM `ContrastAuditTest.kt` — keep luminance math in `ContrastAuditTest.kt` (`src/test/`) and move rendered zero-white / zero-shadow assertions to Roborazzi (`src/test/`) + Dropshots (`src/androidTest/`).
    *   **Phase 44 Step 262:** Explicitly note `TouchTargetAuditTest.kt` (`60dp`/`72dp`, TalkBack) **stays strictly in `src/androidTest/`** (`Robolectric #8660`).
    *   **Phase 45 Effort Note:** Update Phase 45 effort band from `2.0` to `3.0–3.5 dev days` to reflect Dropshots, Orchestrator, Maestro CLI, baseline manifest, and flake guards honestly.
    *   **Phase 45 Step 266:** Clarify API 26 Room migration test runs on a **standalone headless API 26 emulator or USB device** (not GMD, which requires API 27+) on nightly/release cadence.
    *   **Phase 45 Step 267:** Keep the 8 in-process flows in `ui-test-junit4` (`analytics_opt_out = true`), add **Dropshots `0.6.0`** (8–12 API 36 edge-to-edge/cutout/`Noto Sans Gujarati`/Night Vision frames, `google_apis` `-gpu swiftshader_indirect`, never `atd`, `baseline_manifest.json`), and add **3–5 Maestro CLI `v2.14.0` YAML flows** (`.maestro/**`, `appId` parameterized for `.staging` vs release, Photo Picker, permissions, PDF `ACTION_SEND`, `cropOn` + `thresholdPercentage >= 98–99%`, `~/.maestro/` capture). Do not duplicate the 8 Kotlin flows.
    *   **Phase 45 Step 268 (`scripts/check-security-invariants.sh`):** Add checks rejecting `gcloud firebase test`, `|| true` on test commands, expired `docs/qa/quarantine.json` entries (`> 14d`), baseline PNG overflow (`> 80` PNGs or `> 25 MB`), baselines inside `app/src/main/assets/`, and deprecated `com.android.compose.screenshot`.
    *   **Phase 45 Step 269 (`.github/workflows/android-ci.yml`):** Split into **PR Fast Gate** (JVM-only, no emulator, `maestro check-syntax`, Roborazzi, parsed JUnit XML, `if: always()` artifacts, no fork-PR write tokens) + **Device Tier** (nightly / `run-device-tests` / release tag) + `workflow_dispatch` **Linux-CI baseline recorder** + non-blocking executing quarantine lane.
    *   **Phase 45 Step 270 (`docs/qa/PRE_RELEASE_QA_REPORT.md`):** Record baseline PNG count/MB, weekly per-test flake rate (`<2%` target), and `quarantine.json` status.

#### 8. `docs/plan/implementation-plan/track-10-phases-46-50-beta-release-launch.md` (Modify)
*   **Type / Scope:** Plan — Track 10 (Phases 46–49; exact 6 steps/phase preserved)
*   **Proposed Changes:**
    *   **Phase 46 Step 271:** Run the 3–5 **Maestro CLI** smoke flows against the shrunk R8 `< 15 MB` release APK on 1–2 USB phones (verifying `testTagsAsResourceId = true` selectors survive R8 shrinking).
    *   **Phase 46 Step 275:** Note optional Maestro reuse only where OS airplane-mode/system-dialog steps matter inside the 5 Chaos scenarios.
    *   **Phase 47 Step 278 (`.github/workflows/release.yml`):** Add zero-FTL check, parsed XML merge gate (never exit code alone), and fork-token isolation.
    *   **Phase 47 Step 281:** Reuse the Maestro upgrade smoke flow for `v1.0.0 → v1.0.1` Play Internal & sideload overwrite checks.
    *   **Phase 48 Step 287 & Guardrail:** Explicitly mark Banaskantha Beta as the permanent real-OEM fidelity gate; sanitized P0/P1 visual regressions (stripped of farmer PII) convert into Layer 1/2 synthetic fixtures; forbid running VLM test agents on real beta slips.
    *   **Phase 49 Step 290:** Note reuse of Linux-CI Layer 1/2 screenshots as inputs for trilingual Play Store phone/tablet listings.
    *   **Phase 49 Steps 291–292:** Clarify **Play Console Pre-Launch Report (`Robo` crawl)** is an optional, non-blocking advisory signal distinct from banned standalone Firebase Test Lab CLI/API (`Sep 30, 2027` shutdown).

#### 9. `docs/plan/IMPLEMENTATION_ROADMAP.md` (Modify)
*   **Type / Scope:** Roadmap Summary (lines 17–19, 38–41)
*   **Proposed Changes:** Fix stale phase numbers (`37–38`, `39–41`, `42–46` → `44–45`, `46–48`, `49–50` aligned with `docs/plan/implementation-plan/README.md`) and mention the 3-layer + Beta testing pyramid briefly on the QA/Release rows so agents entering via `docs/prd/README.md` reading paths see accurate phase numbers.

#### 10. Module Sub-Indexes & Master PRD Index (Modify — Count Sync Only)
*   `docs/prd/01-product-and-adrs/README.md`
*   `docs/prd/02-architecture-and-stack/README.md`
*   `docs/prd/12-android-nfrs-qa-and-release/README.md`
*   `docs/prd/README.md`
*   **Type / Scope:** Generated/maintained line & word count tables
*   **Proposed Changes:** Update exact line/word counts and totals for Modules `01`, `02`, `12` and Master PRD Index after edits (spec counts stay strictly `6`, `6`, `6`, total **`63`**).

#### 11. `CONTEXT_LEDGER.md` (Modify)
*   **Type / Scope:** Anchored context ledger
*   **Proposed Changes:** Update the Testing clause inside the `ADR-01` line (adding `Roborazzi 1.82.0`, `Robolectric 4.16+` [Java 21], `Dropshots 0.6.0`, `Maestro CLI v2.14.0`, FTL ban) and record the updated index/doc stats after rebuild.

#### 12. Generated AI Agent Indexes (Rebuild — Do Not Hand-Edit)
*   `docs/agent-index/{specs.json,phases.json,files-to-spec.json,symbols.json,manifest.json}`
*   `.qmd/index.sqlite`
*   `graphify-out/{graph.json,GRAPH_REPORT.md,graph.html}`
*   **Type / Scope:** Deterministic generated index layers
*   **Proposed Changes:** Regenerated cleanly via `python3 docs/agent-index/rebuild.py --with-graph && ~/.local/share/pnpm/bin/qmd update`.

### Verification Plan

*   **Index Rebuild & Freshness Check:**
    *   `python3 docs/agent-index/rebuild.py --with-graph && ~/.local/share/pnpm/bin/qmd update`
    *   `python3 docs/agent-index/lookup.py check` → exits `0` (`90` canonical files, `63` specs, `50` phases, `300` steps).
*   **Surgical Lookup Spot-Checks:**
    *   `python3 docs/agent-index/lookup.py spec 12.3` → returns all 4 new `##` heading ranges.
    *   `python3 docs/agent-index/lookup.py search "Roborazzi"` and `lookup.py search "quarantine.json"` → return exact updated lines in `2.2`, `12.3`, `track-01`, `track-09`.
    *   `~/.local/share/pnpm/bin/qmd search "Firebase Test Lab" -c dairy-sathi-prd` → hits `12.4` ban cleanly.
*   **Zero-Stub & Integrity Guards:**
    *   `bash scripts/check-stubs.sh` → exits `0` (zero `TODO`/`FIXME`/stubs).
    *   Confirm zero changes under `docs/sources/` via `git status --short`.
    *   Confirm exact line/word counts in `docs/prd/README.md` and Module `01`/`02`/`12` sub-indexes match `wc -lw`.
    *   Check `12.3` line count stays `<= 70` lines (compact agent context budget).
*   **EGM Review Gate:** Run `/egm-review` across the finalized design document before applying any edits to `docs/prd/` or `docs/plan/`.
*   **No Build/Test Execution Yet:** No Gradle/Kotlin source exists in this repo (`CONTEXT_LEDGER.md`), so build/unit/E2E commands are deferred to Phase 01+ implementation.

--------------------------------------------------------------------------------

*Drafted with EGM*
