# Dairy Sathi — Native Android Visual & E2E Testing Spec Absorption

*   **Author:** Vijay Chaudhari
*   **Status:** In Review (EGM — Post-Resolution Final Draft)
*   **Date:** 2026-12-24

--------------------------------------------------------------------------------

## Overview

Dairy Sathi (`com.dairysathi.app`) is an offline-first, zero-fixed-cost Native Android app built with Kotlin `2.5.0`, AGP `9.5.3`, Gradle `9.6`, Compose BOM `2026.11.00`, Material 3 `1.5.0`, **Room `2.8.5` (schema `v3.5.0`)**, and `SDK 26–36` (`16 KB` page-aligned, sub-`15 MB` R8 APK) for rural Gujarat dairy farmers. This design absorbs a minimal open-source Native Android testing baseline from two research reports (*Autonomous Android Visual E2E Testing* and *Automated Android Visual E2E Testing*) into Dairy Sathi's existing modular PRD (`docs/prd/`), 50-phase / 300-step plan (`docs/plan/`), and 3-layer AI agent indexes (`docs/agent-index/` exact JSON CLI, `.qmd/` BM25 markdown search, `graphify-out/` dependency graph).

No Android source code exists yet in this repository. This change updates documentation and generated index files only, keeping **63 PRD specs** and **50 phases / 300 steps (6 steps/phase)** unchanged.

## The Problem

Dairy Sathi's current QA spec ([12.3-automated-qa-chaos-engineering-village-beta-gates.md](../prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md), 17 lines) and plan phases (`track-09` Phases 44–45, `track-10` Phases 46–49) leave seven concrete gaps:

1.  **Missing screenshot harness behind existing assertions:** Phase 44 Step 261 asks a JVM unit test (`ContrastAuditTest.kt`) to perform a rendered *"Night Vision screenshot sweep"*, which a JVM math test cannot do. Phase 44 Step 260 requires `fontScale = 1.5f` / `2.0f` Gujarati conjunct checks with no screenshot library pinned in `2.2` (planned `gradle/libs.versions.toml` in `track-01` Step 002).
2.  **No OS-boundary E2E layer:** In-process Compose `ui-test-junit4` cannot tap Android Photo Picker sheets, runtime permission dialogs, or WhatsApp/PDF `ACTION_SEND` share sheets, and no black-box R8 release-APK smoke tool is specified.
3.  **Unbounded CI and emulator expectations:** Phase 45 Step 266 requires API 26 and API 36 Room migration runs. Standard private GitHub Actions Linux runners (`2 CPU / 8 GB RAM`) face contention running a Gradle JVM alongside a SwiftShader emulator, `atd` images render blank screenshots, and Gradle Managed Devices (GMD) only supports API 27+.
4.  **No baseline cap or determinism contract:** Unpruned matrices across `47+` screens × 3 languages (Gujarati `gu`, Hindi `hi`, English `en`) × 2 themes (Sunlight, Night Vision `#000000`/`#FF0000`) × 3 font scales × 4 widths produce 1,000+ PNGs and bloat Git permanently. Recording PNGs on developer laptops frequently causes anti-aliasing diffs against Linux CI.
5.  **No flake/artifact rules:** Phase 45 Step 269 (`android-ci.yml`) gates on exit codes only and omits unconditional `if: always()` failure artifacts (`logcat`, diff PNGs, view hierarchy, `~/.maestro/`).
6.  **Unstated deprecation and VLM safety boundaries:** Google deprecated standalone Firebase Test Lab (**FTL**, shutdown September 30, 2027), while Play Console's native Pre-Launch Report (`track-10` Step 292) remains separate. Without explicit notes, coding agents may introduce FTL CLI calls, Git LFS, Appium, or deprecated screenshot plugins. Separately, naming autonomous vision-language-model (**VLM**) test agents bare *"AI"* collides with `AI` (*Artificial Insemination*) in `12.6`, and passing real Banaskantha farmer cooperative slips to external VLMs risks PII leakage.
7.  **Stale roadmap and README counts:** [IMPLEMENTATION_ROADMAP.md](../plan/IMPLEMENTATION_ROADMAP.md) lines 17–19 and 37–41 cite old phase numbers (`33–38`, `39–41`, `42–50`). In addition, `docs/plan/implementation-plan/README.md:57,65–67` and 9 of 12 PRD module READMEs already carry stale `wc -lw` line/word counts from commit `dbd6c01`.

## Goals

*   **Preserve frozen counts:** Keep **63 PRD specs** and **50 phases / 300 steps (6 steps/phase)** so `docs/agent-index/lookup.py` and `rebuild.py` need zero Python code changes.
*   **Lean, non-duplicate testing pyramid:**
    *   **Layer 1 (JVM, PR Fast Gate):** **Roborazzi `1.82.0`** + **Robolectric `4.16.0`** (requires **Java 21**, supports **API 36**, JUnit 4) for component/state/dialog/theme/font-scale screenshots. Keep `ContrastAuditTest.kt` math-only (`src/test/`) and `TouchTargetAuditTest.kt` (`60dp`/`72dp` bounds, TalkBack semantics) on-device (`src/androidTest/`, avoiding Compose Accessibility Test Framework `ATF` issues under Robolectric `#8660`).
    *   **Layer 2 (On-device, Device Tier):** Compose `ui-test-junit4` (7 in-process flows in Step 267 + `TouchTargetAuditTest`) with Android Test Orchestrator (`clearPackageData`), plus standalone API 26 migration checks (not GMD). **Defer Dropshots `0.6.0`** until Phase 45 confirms a concrete API 36 inset or native Gujarati shaping gap that Roborazzi cannot catch.
    *   **Layer 3 (Black-box OS boundary, Device Tier):** **Maestro CLI `v2.14.0`** (Apache-2.0, `.maestro/**`) for 3–5 flows outside `ui-test-junit4`'s in-process scope (Photo Picker, runtime permissions, PDF `ACTION_SEND`, R8 release APK smoke, upgrade smoke). **Defer Maestro `assertScreenshot` pixel diffing** so the repo starts with one screenshot engine (Roborazzi).
    *   **Field Gate (Ongoing per release):** **Phase 48 Banaskantha Village Beta** (`20–50` budget `₹8k–₹12k` phones) + 1–2 local USB phones for OEM skins, vendor fonts, sunlight glare, wet/gloved taps, CameraX, BLE RFID, and battery.
*   **Zero-fixed-cost CI & baseline discipline:** Keep PR Fast Gate emulator-free (`<= 8 min` on `ubuntu-24.04`, `<= 1,500 min/mo` Actions budget assuming private repo). Trigger Device Tier on nightly cron, path-filtered slices (`data/local/**`, `proguard-rules.pro`, `build.gradle.kts`, `ui/**`), `run-device-tests` label, release tags, or local Linux KVM. Cap plain-Git baselines in `app/src/test/screenshots/` at **`<= 60` PNGs / `<= 20 MB`** using an orthogonal `gu`-first matrix.
*   **Enforceable tolerances & flake rules:** Single default constants (`<= 0.1%` Night Vision / cropped Gujarati vowel-mark `matra` headers; `<= 0.5%` non-critical full layouts; `7d` PR/nightly artifacts, `30d` release artifacts). Retry once to detect infra faults — **pass-on-retry still blocks merge** until fixed. Gate on parsed JUnit XML with per-lane minimum test counts and zero `|| true` in CI/test scripts (preserving `AGENTS.md §5`, *"Never skip validation or delete failing tests to force a green run"*).
*   **Explicit deprecation, privacy & telemetry isolation:** Disable Analytics/Crashlytics collection via manifest/build-type defaults on `debug`/`staging` test builds (not DataStore preferences wiped by `clearPackageData`). Ban `gcloud firebase test`, paid cloud device farms, and autonomous VLM test agent CI steps. Keep Play Console Pre-Launch Report explicitly scoped as advisory in Step 292.
*   **Clean canonical placement & fresh indexes:** Pin exact versions **once** in `2.2` (updating `JDK 21 min` in `2.2:12` and `CONTEXT_LEDGER.md:8`), keep `12.3` policy-level (`~35–45 lines`, gate `<= 50 lines`), add only `VLM Test Agent` (+ brief *AI Sathi* gloss) to `12.6`, fix `IMPLEMENTATION_ROADMAP.md` rows `37–41` & Mermaid `T5–T7`, and rebuild all 3 index layers.

## Non-Goals

*   Adding a 64th PRD spec (`12.7`) or Phases 51+ / altering the 6-steps-per-phase invariant.
*   Adding **Dropshots `0.6.0`** or Maestro `assertScreenshot` pixel diffing on Day 0 (deferred until Phase 45 proves a real gap).
*   Multi-framework tooling: Flutter/Patrol, React Native/Detox, hybrid WebView harnesses.
*   Appium 2.x, OpenCV, Airtest/Poco, Paparazzi, deprecated standalone `com.android.compose.screenshot`, dual Roborazzi + AGP Preview setups, or `AndroidUiTestingUtils` wrappers.
*   Self-hosted Redroid GPU containers or DeviceFarmer STF / RethinkDB physical farms.
*   Paid cloud device farms (FTL, paid Google Cloud Developer Device Platform `DDP`, Maestro Cloud) or paid visual SaaS (Chromatic, etc.).
*   Day-0 enterprise flake/baseline infrastructure: `quarantine.json` 14-day expiry lane, `baseline_manifest.json` pre-diff digest validator, 4-bucket taxonomy, `workflow_dispatch` baseline recorder, Git LFS, S3/Cloudflare R2 object storage, self-hosted visual review servers (Screenshotbot / VRT), Allure, or OpenTelemetry Android SDK/collectors.
*   Figma Code Connect / W3C DTCG design-token pipelines.
*   Autonomous **VLM test agents** (`DroidRun` / `Mobilerun`, `maestro mcp` CI loops, `mobilerun-portal` companion APK) in CI or the 50-phase plan.
*   Copying raw research benchmark tables/prose from the two PDFs into `docs/prd/` or `docs/plan/`.
*   Fixing unrelated `12.5:8` (`"MediaPipe Edge"` → `"LiteRT-LM Gemma 3"`) wording inside this change (tracked separately outside this design).

## Open Questions

*   **Question 1 (Phase 01 build spike):** Do **Roborazzi `1.82.0` + Robolectric `4.16.0` (Java 21)** pass `./gradlew testDebugUnitTest` with exit code `0` against Kotlin `2.5.0` / AGP `9.5.3` / Gradle `9.6` / Compose BOM `2026.11.00`? *(Verify on first scaffold build before Phase 05; pick an alternative only if the build fails.)*
*   **Question 2 (Future app repo visibility):** `Dairy-Sathi-Android-Specs` is currently public (`4 vCPU / 16 GB RAM`, unlimited GitHub Actions minutes). This design assumes the **future Android code repo will be private** (`2 CPU / 8 GB RAM`, `~2,000 min/mo`, `500 MB` shared artifact storage) as the conservative cost floor. Confirm before Phase 45 CI authoring.
*   **Question 3 (Untouched stale PRD READMEs):** Commit `dbd6c01` left 6 unrelated PRD module READMEs (`03`, `04`, `05`, `06`, `08`, `10`) with stale `wc -lw` counts. Confirm whether implementation should sync only touched Modules `01`, `02`, `12` or all 12 module READMEs.
*   **Question 4 (Play Console Pre-Launch Report post-Sep 2027):** Verify closer to Phase 49 whether Google Play Console's built-in Pre-Launch Report stays free and unchanged after FTL's September 30, 2027 shutdown.

## Critical User Journeys (CUJs)

### CUJ 1: Coding Agent Scaffolds & Builds a Screen Safely

*   **Given:** A coding agent reads [docs/INDEX.md](../INDEX.md), `lookup.py spec 12.3`, `2.2`, and `track-01` Phases 01/05 before writing Kotlin or Compose code.
*   **When:** It populates `gradle/libs.versions.toml`, writes UI code, and adds tests.
*   **Then:** It pins **only** Roborazzi `1.82.0` + Robolectric `4.16.0` (Java 21, JUnit 4), keeps `ContrastAuditTest.kt` math-only (`src/test/`) and `TouchTargetAuditTest.kt` on-device (`src/androidTest/`), applies `Modifier.semantics { testTagsAsResourceId = true }` on the root shell only when Maestro flows are authored, and excludes FTL, Git LFS, Appium, Dropshots (until proven needed), and VLM CI steps.

### CUJ 2: PR Fast Gate Checks Gujarati Text & Night Vision Within Free CI Limits

*   **Given:** A pull request modifies a Compose screen using `Noto Sans Gujarati` or Night Vision `#000000`/`#FF0000` tokens.
*   **When:** `.github/workflows/android-ci.yml` runs on `ubuntu-24.04` (`2 CPU / 8 GB RAM`).
*   **Then:** No emulator boots. The job completes in `<= 8 min`, running `check-stubs.sh`, `check-strings-parity.py`, `check-security-invariants.sh`, CI policy guards (`<= 60` PNGs, `<= 20 MB`, no `gcloud firebase test`, no `\|\| true`), `maestro check-syntax`, JUnit 4 unit tests (incl. `ContrastAuditTest`), Layer 1 Roborazzi diffs (`<= 0.1%` Night Vision / cropped Gujarati headers, `<= 0.5%` full layouts), `lintDebug`, and `assembleDebug`. It gates on parsed JUnit XML (per-lane min test count; pass-on-retry blocks merge) and uploads failure diffs with `if: always()` (`7d` retention).

### CUJ 3: Device Tier & Banaskantha Beta Validate Real OS & OEM Fidelity

*   **Given:** Nightly cron, a path-filtered PR slice (`data/local/**`, `proguard-rules.pro`, `build.gradle.kts`, `ui/**`), the `run-device-tests` label, or a release tag (`v*.*.*`) triggers the Device Tier (or a developer runs it on local Linux KVM / 1–2 USB phones).
*   **When:** Layer 2 (`ui-test-junit4` + Orchestrator on `google_apis` API 36 `-gpu swiftshader_indirect` with Demo Mode + standalone API 26 migration run) and Layer 3 (`Maestro CLI v2.14.0` on 3–5 OS-boundary/R8/upgrade smoke flows, `extendedWaitUntil` timeouts) run with telemetry disabled via manifest/build-type defaults (or isolated non-prod Firebase project for release smoke).
*   **Then:** The 7 in-process CRUD/Room/Claim/Mock/offline-mic flows and `TouchTargetAuditTest` pass in `ui-test-junit4`, the 3–5 OS-boundary/R8/upgrade flows pass in Maestro, failures upload `logcat` + screenshots + `~/.maestro/` artifacts via `if: always()`, and Phase 48 Banaskantha farmers validate real OEM skins/fonts/glare/cameras/battery with farmer PII stripped before any regression enters synthetic test fixtures.

## Technical Plan (Architecture)

Zero runtime app code, zero Room/Firestore schema changes, and zero extra PRD specs or plan phases are introduced. Each testing rule has one canonical home across the existing **63-spec PRD** and **50-phase / 300-step plan**.

### 1. Lean Three-Layer Automated Pyramid + Field Beta Gate

```text
PR Fast Gate (ubuntu-24.04, 2 CPU / 8 GB RAM — NO emulator, <= 8 min)
  ├── Static guards: check-stubs.sh · check-strings-parity.py · check-security-invariants.sh
  │                  CI policy check (<= 60 PNGs, <= 20 MB, no `gcloud firebase test`, no `|| true`) · maestro check-syntax
  ├── Unit & math:   JUnit 4 + MockK + Turbine + ContrastAuditTest (luminance math only)
  ├── Layer 1 (JVM): Roborazzi 1.82.0 + Robolectric 4.16.0 (Java 21, @GraphicsMode(NATIVE), pixelCopyRenderMode="hardware")
  │                  Orthogonal gu-first matrix in app/src/test/screenshots/ (<= 60 PNGs / <= 20 MB plain Git)
  └── Build & lint:  lintDebug · assembleDebug (parsed JUnit XML gate, per-lane min count, if: always() 7d artifacts)

Device Tier (nightly · path-filtered PR slice · `run-device-tests` label · release tag `v*.*.*` · local Linux KVM / USB)
  ├── Layer 2 (google_apis API 36, -gpu swiftshader_indirect, -memory 2048, Demo Mode, animations=0, NOT atd)
  │     └── Compose ui-test-junit4 + Orchestrator (clearPackageData): 7 Step 267 flows + TouchTargetAuditTest (60dp/72dp)
  ├── Standalone API 26 Migration Check (weekly/release/data-local PR slice — headless emulator or USB; NOT GMD)
  └── Layer 3 (Maestro CLI v2.14.0, Apache-2.0, .maestro/**, NO pixel diffing in v1)
        3–5 flows: Photo Picker · permissions · PDF ACTION_SEND · R8 release APK smoke (P46) · upgrade smoke (P47)

Real-OEM Field Gate (Ongoing per release)
  └── Phase 48 Banaskantha Village Beta (20–50 budget ₹8k–₹12k phones) + Play Console Pre-Launch Report (advisory, Step 292)
        Real OEM skins, vendor fonts, glare, wet/gloved taps, CameraX, BLE RFID, <5%/hr battery.
        Sanitized P0/P1 regressions (zero farmer PII) convert back into Layer 1/2 synthetic fixtures.
```

### 2. Distinct Ownership Matrix (Non-Duplicate Flows)

| Layer | Tool (Pinned in `2.2`) | Owns | Does Not Test | Runner / Trigger |
| :--- | :--- | :--- | :--- | :--- |
| **Static** | `check-stubs.sh`, `check-strings-parity.py`, `check-security-invariants.sh`, `maestro check-syntax` | Stubs, `gu`/`hi`/`en` key parity, secrets/deps/main-classpath test-dep leaks, PNG cap, FTL/`\|\| true` bans, YAML syntax | Visual pixels, runtime flows | Local + PR Fast Gate |
| **Unit / Math** | JUnit 4, MockK, Turbine, `ContrastAuditTest` | Domain rules, Room math, WCAG luminance ratios, LLM/**BYOK** (*Bring Your Own Key*) breakers, `PhoneOtpRateLimiter` | Pixels, drop shadows, OS dialogs | Local + PR Fast Gate |
| **Layer 1 (JVM Visual)** | Roborazzi + Robolectric (Java 21, `src/test`) | ~15–20 default `gu` states/dialogs, `gu` `1.5f`/`2.0f` overflow, Night Vision frames, `en`/`hi` component checks, Step 264 width matrix | Compose ATF / `60dp` bounds (`Robolectric #8660`: ATF cannot run reliably under Robolectric), OEM fonts, real `WindowInsets` | Linux CI PR Fast Gate |
| **Layer 2 (On-Device)** | `ui-test-junit4` + Test Orchestrator (`src/androidTest`) | 7 Step 267 CRUD/Room/Claim/Mock/offline-mic flows + `TouchTargetAuditTest` (`60dp`/`72dp`, TalkBack) | Cross-app Photo Picker, share sheets, R8 external launch | Path-filtered PR / nightly / release / local KVM |
| **Layer 3 (Black-Box)** | Maestro CLI (`.maestro/**`, Apache-2.0) | 3–5 flows: Photo Picker, permissions, PDF `ACTION_SEND`, R8 `< 15 MB` smoke, `v1.0.0 → v1.0.1` upgrade | Internal Room `sync_queue == 0` checks, duplicate Step 267 CRUD, pixel diffing | Path-filtered PR / nightly / release / USB (`check-syntax` on PR) |
| **Field Gate** | Banaskantha Beta + 1–2 USB phones + Play Pre-Launch (advisory) | Budget OEM ROMs, vendor fonts, wet/gloved taps, sunlight glare, BLE RFID, camera OCR, battery | Primary PR merge gating | Phase 48 & pre-release |
| **Out of Repo** | VLM test agents (optional local dev only) | Draft YAML or diff-triage notes using `MockDataGenerator` (`sync_status: 'excluded'`) + human PR review | Never CI, never merge gate, never real farmer slips, never central Gemini/BYOK quota | Dev machine only |

### 3. Orthogonal Visual Matrix, Baseline Cap & Determinism

*   **Per-Layer Plain-Git PNG Quota (`app/src/test/screenshots/`, total `<= 60` PNGs / `<= 20 MB`):**
    *   Default state/layout (`gu`, `1.0f`, Sunlight theme): **`<= 20` PNGs** (highest-risk screens/dialogs, incl. `ConflictCourtroom`, `OfflineAssistantModal`, `UpdatePromptDialog`).
    *   Font-scale stress (`1.5f` non-wrap + `2.0f` scroll, `gu` + Sunlight only): **`<= 18` PNGs** (9 core screens × 2 scales from `track-09:203`).
    *   `en` / `hi` component checks (where copy expands or tabular `Roboto Mono` numerals / 12-digit NDDB ear tags align): **`<= 8` PNGs**. Full `2,000+` key parity stays in `check-strings-parity.py`.
    *   Night Vision (`#000000`/`#FF0000`, zero shadow): **`<= 6` PNGs** (plus pure-Kotlin `ContrastAuditTest.kt`).
    *   Responsive widths (`Step 264`: `320dp`, `360dp`, `720dp`, `1024dp` on key shell/list screens, `gu` + Sunlight only): **`<= 8` PNGs**.
    *   Sum: **`20 + 18 + 8 + 6 + 8 = 60` PNGs**. Escalate to an orphan `qa-baselines` branch (`--depth=1`) or free-tier S3-compatible storage (Cloudflare R2 + SHA-256 manifest) **only** if baselines exceed `60` PNGs, `20 MB` working tree, or cause `.git/` clone slowdowns. Never store baselines in `app/src/main/assets/`. No Git LFS.
*   **Single Default Tolerances (calibrated once in Phase 05/45):**
    *   Night Vision zero-shadow & cropped Gujarati vowel-mark (*matra*) headers: **`<= 0.1%`** pixel diff ratio (plus max-luminance assertion).
    *   Non-critical full-screen layouts: **`<= 0.5%`** pixel diff ratio.
*   **Bundled Fonts:** Keep `track-01` Step 025's `< 1.2 MB` `res/font/` budget; verify Robolectric loads bundled TTFs and confirm Devanagari (`hi`) glyph coverage alongside `Noto Sans Gujarati` (`9.2:8`).
*   **Determinism (`scripts/setup-emulator-determinism.sh`, authored in Phase 45):**
    *   Use `google_apis` x86_64 API 36 with `-gpu swiftshader_indirect` and `-memory 2048` (never `aosp-atd`/`google-atd` for visuals).
    *   Enable ADB System UI Demo Mode (`com.android.systemui.demo`), set `window_animation_scale`, `transition_animation_scale`, and `animator_duration_scale` to `0`, hide IME unless testing keyboard insets, and clear `EditText` focus before capture.
    *   State-based waits only (`IdlingResource` / virtual clock / Maestro `extendedWaitUntil` timeouts — never `Thread.sleep()`).
    *   Disable Firebase Analytics/Crashlytics on `debug`/`staging` test APKs via manifest metadata (`firebase_crashlytics_collection_enabled=false`, `FIREBASE_ANALYTICS_COLLECTION_DEACTIVATED=true`) so `clearPackageData` never re-enables telemetry. Use an isolated non-production Firebase project for R8 release-APK Maestro smoke checks.
*   **Flake & Artifact Rules:**
    *   Retry **once** only to distinguish infra/boot faults from code flips; **pass-on-retry still blocks merge** and logs as a confirmed flake.
    *   Gate on parsed JUnit XML (and Maestro JUnit XML on Device Tier runs only — PR Fast Gate runs `maestro check-syntax`, no Maestro XML) with per-lane minimum test counts; ban `|| true` in CI/test scripts (scoped away from `scripts/check-stubs.sh:9,12`).
    *   Upload artifacts via `if: always()`: JUnit XML, Roborazzi actual/ref/diff PNGs, `logcat`, view hierarchy XML, and `~/.maestro/` captures (`7d` PR/nightly retention, `30d` release retention).
    *   Defer `quarantine.json` lanes, `baseline_manifest.json` pre-diff validators, and sharding until real tests exist and flakes or `> 10 min` runtimes appear.

### 4. Single Canonical Home Mapping

| Concept | Single Canonical Home | Light Cross-Ref Only |
| :--- | :--- | :--- |
| Product MVP exclusions + 1-line pointer to `12.3` QA exclusions | `docs/prd/01-product-and-adrs/1.4-product-scope-boundaries.md` | `12.3` holds concise QA exclusions |
| Pinned testing tool versions & Maven/Gradle coordinates (+ `JDK 21 min` in row `12`) | `docs/prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md` | `track-01:27`, `CONTEXT_LEDGER.md` |
| 3-layer + beta pyramid, `gu`-first matrix, `<= 60 PNG / <= 20 MB` cap, tolerances, flake rules, VLM synthetic-only rule | `docs/prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md` (`~35–45 lines`, `##` headings) | `track-09` (P44–P45), `track-10` (P46–P48) |
| FTL ban (`Sep 30, 2027`) + Play Pre-Launch advisory boundary | `docs/prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md` (`1` concise bullet) | `track-10` Step `292` |
| `VLM Test Agent` disambiguation (vs `AI` = Artificial Insemination & *AI Sathi* = Gemini farmer assistant) | `docs/prd/12-android-nfrs-qa-and-release/12.6-domain-glossary.md` (`1` row) | `12.3` links to `12.6` |
| Stale phase numbers (`T5–T7`, rows `37–41`) | `docs/plan/IMPLEMENTATION_ROADMAP.md` | `docs/plan/implementation-plan/README.md` |
| Concrete Gradle, scripts, CI YAML, and test-file contracts | `track-01` (`P01`, `P05`), `track-02:155`, `track-09` (`P44–P45`), `track-10` (`P46–P49`) | Rebuild 3 index layers |

## Alternatives Considered

*All alternatives below were rejected on technical or scope trade-offs:*

### Alternative A: Add a 64th PRD Spec (`12.7-automated-visual-e2e-testing.md`)
*   **Pros:** Keeps `12.3` at 17 lines with a standalone URL.
*   **Cons:** Splits QA authority across two files and breaks hardcoded `63`-spec anchors across 7+ docs (`CONTEXT_LEDGER.md`, `docs/INDEX.md`, `README.md`, `docs/prd/README.md`, `docs/prd/12-android-nfrs-qa-and-release/README.md`, `docs/plan/IMPLEMENTATION_ROADMAP.md`, `docs/plan/implementation-plan/README.md`).
*   **Reason for Rejection:** `12.3` fits cleanly at `~35–45 lines` with `##` headings while preserving frozen `63 / 50 / 300` counts.

### Alternative B: Dual Roborazzi + AGP Preview Screenshot Testing
*   **Pros:** AGP preview suites give static `@Preview` HTML diffs; Roborazzi covers interactive states and dialogs.
*   **Cons:** Doubles Gradle plugin/cache setup and baseline volume while mixing a pre-stable AGP test-suite DSL with Roborazzi.
*   **Reason for Rejection:** Standardize on **Roborazzi `1.82.0`** alone so dialogs (`ConflictCourtroom`, `OfflineAssistantModal`, `UpdatePromptDialog`), sheets, and interactive states share one tool (lean maintenance).

### Alternative C: Add Dropshots `0.6.0` (or Maestro `assertScreenshot`) on Day 0
*   **Pros:** Captures real on-device `WindowInsets` and OEM-like system rendering immediately.
*   **Cons:** Runs three overlapping screenshot engines before any app code exists; `Dropshots 0.6.0` compatibility on AGP `9.5.3` / Kotlin `2.5.0` is unverified; Maestro's default `thresholdPercentage: 95.0%` silently hides clipped Gujarati matras and wrong `₹` digits.
*   **Reason for Rejection:** Start with Roborazzi alone and defer Dropshots (and Maestro pixel diffing) until Phase 45 confirms an API 36 gap that Roborazzi misses; compare native `ui-test-junit4` `captureToImage()` before adding a second visual library.

### Alternative D: Paparazzi as Layer 1 Host Renderer
*   **Pros:** Fast static renders without Robolectric startup overhead.
*   **Cons:** Clamps tall frames to `1,000 px`, lacks pre-capture clicks/dialogs/animations, and frequently requires updates after AGP upgrades.
*   **Reason for Rejection:** Dairy Sathi's scrollable forms, `2.0f` Dynamic Type audits, and dialogs require full-height interactive JVM rendering.

### Alternative E: Git LFS, Paid S3, or Self-Hosted Visual Review Server on Day 0
*   **Pros:** Keeps binary PNGs out of Git history; review servers provide web diff UIs.
*   **Cons:** Git LFS slows every non-UI clone and adds hook/network flake; paid S3/Chromatic violates zero-fixed-cost policy; self-hosted servers add ongoing ops burden.
*   **Reason for Rejection:** A pruned plain-Git matrix (`<= 60` PNGs / `<= 20 MB`) gives inline PR diffs at `$0` cost; orphan `qa-baselines` branch or Cloudflare R2 stays documented as an escalation trigger only.

### Alternative F: Redroid + DeviceFarmer STF Physical Farm
*   **Pros:** Dedicated Linux-Android containers and physical device lab in CI.
*   **Cons:** Requires KVM/Docker host ops, RethinkDB/Node infrastructure, and hardware maintenance incompatible with zero fixed cost.
*   **Reason for Rejection:** Play Console Pre-Launch Report (advisory), 1–2 USB phones, and Banaskantha Village Beta cover real OEM hardware without farm operations.

### Alternative G: Autonomous VLM Test Agents as CI Merge Gates
*   **Pros:** Explores dynamic UI flows without manual selectors.
*   **Cons:** External research reports estimate `$0.12–$2.02` per uncached flow with lower cross-app long-horizon success rates (*MobileWorld* / *AndroidLens* cited in the two source PDFs), plus PII-leakage, prompt-injection, backdoor, and hallucination risks.
*   **Reason for Rejection:** Excluded from CI and the 50-phase plan; optional out-of-repo local authoring/triage uses `MockDataGenerator` synthetic data only with human PR review.

### Alternative H: Per-PR API 26 + API 36 Emulators
*   **Pros:** Catches every OS/inset/migration issue immediately on every commit.
*   **Cons:** On private GitHub Free (`2 CPU / 8 GB RAM`, `~2,000 min/mo`, `500 MB` shared artifacts), running Gradle + SwiftShader emulators per PR risks OOM stalls and quota exhaustion; GMD cannot run API 26 (`API 27+` floor).
*   **Reason for Rejection:** Keep PR Fast Gate JVM-only; trigger Device Tier via path-filtered slices, nightly cron, `run-device-tests` label, release tags, or local KVM. *(Contrast: public GitHub repos receive `4 vCPU / 16 GB RAM` and unlimited minutes — Open Question 2.)*

### Alternative I: Rewrite All Phase 45 Step 267 Flows in Maestro YAML
*   **Pros:** Single black-box YAML syntax for functional journeys.
*   **Cons:** Duplicates maintenance and loses direct in-process Room/fake-clock assertions (`±₹0.05` PDF math, `0` `sync_queue` rows for Mock Data, Alert 15/17 locks).
*   **Reason for Rejection:** Retain 7 in-process flows in `ui-test-junit4` and restrict Maestro CLI to 3–5 flows outside `ui-test-junit4`'s in-process scope.

## Risks & Limits

| Risk / Limit | Impact | Mitigation |
| :--- | :--- | :--- |
| **GitHub Free private runner quotas (`2 CPU / 8 GB RAM`, `~2,000 min/mo`, `500 MB` artifacts)** | Nightly SwiftShader + API 26 runs can OOM or exhaust free quota/storage. | Cap `max-parallel: 1`, Gradle `-Xmx2g`, emulator `-memory 2048`; run API 26 weekly/release/`data/local/**` only; keep PR/nightly artifact TTL at `7d` (release `30d`). Revisit if future app repo is public (`4 vCPU / 16 GB RAM`). |
| **Cumulative `.git/` binary history bloat** | Re-recording PNGs grows `.git/` packfile even when working tree stays `<= 20 MB`. | Enforce `<= 60` PNGs / `<= 20 MB` working tree; escalate to orphan `qa-baselines` branch (`--depth=1`) or free-tier R2 + SHA-256 manifest if clone time degrades. |
| **Rolling runner image updates (`ubuntu-24.04`)** | OS FreeType/font updates can shift pixels without app changes. | Pin `ubuntu-24.04` (or a digest-pinned Docker image for Roborazzi) and treat simultaneous full-suite diffs after runner updates as infra re-baselines. |
| **Robolectric `NATIVE` vs. real OEM `Noto Sans Gujarati` shaping** | Budget vivo/OPPO/Xiaomi ROMs may clip glyphs differently from JVM renders. | Bundle TTFs offline (`res/font/`); validate real devices in Phase 48 Banaskantha Beta; add Dropshots/native `captureToImage()` only if Phase 45 observes a real gap. |
| **Roborazzi `1.82.0` / Robolectric `4.16.0` on Kotlin `2.5.0` / AGP `9.5.3`** | First-build lag could block Phase 01 scaffolding. | Verify in Phase 01 Step 002 before Phase 05; pick a fallback (e.g., temporary version hold or Compose Preview test suite + on-device dialog checks) only if blocked. |
| **Play Console Pre-Launch Report durability post-Sep 2027** | Built-in report could change after standalone FTL shutdown. | Treat strictly as non-blocking advisory in Step 292; Banaskantha Beta + 1–2 USB phones remain primary real-device coverage. |
| **Release-APK `testTagsAsResourceId = true` & semantics merging** | Exposes semantic tag IDs in release accessibility tree; semantics merging breaks selectors (R8 itself does not obfuscate literal tag strings). | Enable `testTagsAsResourceId = true` only on the root shell/nav host when authoring Maestro flows, use non-PII generic tag names, and avoid `clearAndSetSemantics` on Maestro anchors. |

## Non-Functional Requirements

*   **Security & Privacy:** Zero real farmer slips, phone numbers, ear tags, or production Firebase credentials in test fixtures, baselines, or optional local VLM sessions (`MockDataGenerator`, `is_mock_data = 1`, `sync_status: 'excluded'`). Ban `gcloud firebase test` and paid cloud farms. External fork PRs run with `permissions: contents: read` (no `pull_request_target` with secrets; diff artifacts only). Keep Roborazzi/Robolectric/Orchestrator in `testImplementation`/`androidTestImplementation` only (zero release APK size increase or `16 KB` alignment impact).
*   **Performance & Cost:** PR Fast Gate emulator-free (`<= 8 min`); private Actions budget `<= 1,500 min/mo`; baselines `<= 60` PNGs / `<= 20 MB`; release APK `< 15 MB` (`verifyApkSizeBudget`). Defer sharding until a single-device suite exceeds `10 min`.
*   **Rollout & Rollback:** Docs-only change; zero code or Room `2.8.5` (schema `v3.5.0`) impact. During implementation, Phase 05 runs Roborazzi in report-only mode on Linux CI to calibrate thresholds; Phases 44–45 enable PR blocking after one passing Linux CI run. Never silence failing tests with `|| true` or deletion (`AGENTS.md §5`).

## Additional Resources

*   Source research reports (external PDFs, read-only; never modified): *Autonomous Android Visual E2E Testing* (29 pp.) and *Automated Android Visual E2E Testing* (21 pp.). Note: `$0.12–$2.02` VLM flow-cost estimate originates from *Autonomous Android Visual E2E Testing* (cost table).
*   Predecessor brainstorm brief: [concepts_brief.md](../../.egm/visual-e2e-testing/concepts_brief.md).
*   Project docs: [docs/INDEX.md](../INDEX.md), [CONTEXT_LEDGER.md](../../CONTEXT_LEDGER.md), [12.3](../prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md), [12.4](../prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md).
*   External verifications (Dec 2026):
    *   Firebase Test Lab deprecation (`Sep 30, 2027`): https://firebase.google.com/docs/test-lab
    *   Play Console Pre-Launch Report: https://support.google.com/googleplay/android-developer/answer/9842756
    *   Roborazzi (`1.82.0`): https://github.com/takahirom/roborazzi
    *   Robolectric (`4.16.0`, API 36 / Java 21): https://github.com/robolectric/robolectric
    *   Dropshots (`0.6.0`, deferred): https://github.com/dropbox/dropshots
    *   Maestro CLI (`v2.14.0`): https://github.com/mobile-dev-inc/Maestro

--------------------------------------------------------------------------------

## Detailed Implementation Plan

Documentation and generated-index updates only. Keep **63 PRD specs** and **50 phases / 300 steps (6 steps/phase)**. Never modify `docs/sources/` or the source research PDFs listed in Additional Resources.

### Target Files to Modify (13 Targets)

#### 1. `docs/prd/01-product-and-adrs/1.4-product-scope-boundaries.md` (Modify)
*   **Type / Scope:** PRD — Module 01
*   **Proposed Changes:** Under `**Explicitly Out of Scope for MVP (Post-PMF / Phase 2):**` (before line 25 `*Post-v1 Brainstorm Backlog (Non-Spec):*`), add one concise cross-link bullet pointing to `12.3` for excluded QA/testing tools (paid cloud device farms incl. FTL / paid DDP / Maestro Cloud, multi-framework harnesses, Appium, VLM CI gates).

#### 2. `docs/prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md` (Modify)
*   **Type / Scope:** PRD — Module 02 (Single canonical home for exact test pins + JDK 21 ripple)
*   **Proposed Changes:**
    *   Row `12` (`Platform`): Update `JDK 17 min (21 rec.)` → **`JDK 21 min`** (required by Robolectric `4.16.0` targeting API 36).
    *   Row `32` (`Testing`, all 4 columns): Pin exact coordinates without floating `+` ranges — **`junit:junit:4.13.2`** *(replaces `JUnit4/5`)*, `io.mockk:mockk:1.14.13`, `app.cash.turbine:turbine:1.2.1`, **`io.github.takahirom.roborazzi:{roborazzi,roborazzi-compose,roborazzi-junit-rule}:1.82.0`** (plugin `io.github.takahirom.roborazzi:1.82.0`), **`org.robolectric:robolectric:4.16.0`** (Java 21, API 36), Room in-memory DB, Compose `ui-test-junit4`, **`androidx.test:orchestrator:1.5.1`** *(verify latest stable in Phase 01)*, **Maestro CLI `v2.14.0`** (Apache-2.0, `.maestro/**`, OS-boundary smoke only — no pixel diffing), existing `benchmark-macro-junit4:1.5.0`, `profileinstaller:1.4.1`. Keep column 3 `CI enforced` and column 4 `Unit, JVM visual, migration, 60dp a11y, OS-boundary, chaos & battery QA`. Add brief note: Dropshots `0.6.0` deferred unless Phase 45 confirms an API 36 gap.

#### 3. `docs/prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md` (Modify)
*   **Type / Scope:** PRD — Module 12 (compact policy spec: `~35–45 lines`, gate `<= 50 lines`, `##` headings for `lookup.py spec 12.3`)
*   **Proposed Changes:** Reference `2.2` for versions (do not duplicate version strings):
    *   `## 1. Automated Pyramid & Distinct Ownership`: Compact table covering Static, Unit/Math (`ContrastAuditTest` math only), Layer 1 (Roborazzi + Robolectric), Layer 2 (`ui-test-junit4` 7 flows + `TouchTargetAuditTest` + Orchestrator), Layer 3 (Maestro CLI 3–5 OS-boundary/R8/upgrade flows, no pixel diffing), Field Gate (Banaskantha Beta + 1–2 USB phones), and 1-line exclusion summary (Flutter/RN/WebView, Appium, Paparazzi, Git LFS, Redroid/STF, paid SaaS, Allure/OTel, Figma DTCG, standalone `com.android.compose.screenshot`, Dropshots deferred).
    *   `## 2. Visual Matrix, Baseline Cap & Flake Policy`: Orthogonal `gu`-first matrix in `app/src/test/screenshots/` (`<= 60` PNGs / `<= 20 MB` plain Git; orphan branch/R2 escalation only if exceeded; never in `app/src/main/assets/`), tolerances (`<= 0.1%` Night Vision & cropped Gujarati *matra* headers; `<= 0.5%` full layouts), determinism/telemetry-off policy (`debug`/`staging` manifest defaults; isolated non-prod Firebase for release smoke), retry-once where pass-on-retry blocks merge, parsed JUnit XML with per-lane min count, zero `\|\| true` in CI/test scripts, `if: always()` artifacts (`7d` PR/nightly, `30d` release), and link to `12.6` for `VLM Test Agent` (out-of-repo local authoring only, `MockDataGenerator` synthetic data only, zero real slips, zero shared Gemini/BYOK quota, human PR review).
    *   `## 3. Chaos Matrix & Village Beta Gates`: Keep existing Chaos 5-scenario bullet and Banaskantha Beta bullet unchanged, adding one note that sanitized P0/P1 visual regressions feed back into Layer 1/2 synthetic fixtures.

#### 4. `docs/prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md` (Modify)
*   **Type / Scope:** PRD — Module 12
*   **Proposed Changes:** Under `Release Pipeline` (line 8), add **1 concise sub-bullet**: ban `gcloud firebase test`, FTL SDK/API, and paid cloud device farms (Google deprecation notice: shutdown September 30, 2027); Play Console's built-in Pre-Launch Report remains an optional, non-blocking advisory check (`track-10` Step 292).

#### 5. `docs/prd/12-android-nfrs-qa-and-release/12.6-domain-glossary.md` (Modify)
*   **Type / Scope:** PRD — Module 12
*   **Proposed Changes:** Add **1 row** to the existing glossary table (keeping all 16 dairy terms untouched): `**VLM Test Agent**` — *"Optional out-of-repo Vision-Language-Model script-authoring helper using synthetic `MockDataGenerator` data only; never CI, never a merge gate, distinct from `AI` (Artificial Insemination) and *AI Sathi* (Dairy Sathi's Gemini farmer assistant)."*

#### 6. `docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md` (Modify)
*   **Type / Scope:** Plan — Track 01 (6 steps/phase preserved)
*   **Proposed Changes:**
    *   **Phase 01 Step 002 (`gradle/libs.versions.toml`):** Update `JDK 17 min / 21 rec.` → **`JDK 21 min`**; reference `2.2` pins for JUnit 4, Roborazzi `1.82.0`, Robolectric `4.16.0`, Orchestrator (`testImplementation`/`androidTestImplementation` only). Add first-build verification note against Kotlin `2.5.0` / AGP `9.5.3` / Gradle `9.6` / Compose BOM `2026.11.00`.
    *   **Phase 01 Step 003 (`app/build.gradle.kts`):** Note `testOptions.unitTests { isIncludeAndroidResources = true; all { it.systemProperty("robolectric.pixelCopyRenderMode", "hardware") } }` and Orchestrator `clearPackageData = true`, plus manifest/build-type telemetry disable defaults (`firebase_crashlytics_collection_enabled=false`, `FIREBASE_ANALYTICS_COLLECTION_DEACTIVATED=true`) on `debug`/`staging`.
    *   **Phase 01 Step 004 (`verifyApkSizeBudget`):** Note `verifyApkSizeBudget` inspects release APK only (excluding `test`/`androidTest` and `app/src/test/screenshots/`).
    *   **Phase 04 Step 024 / existing Robolectric note (`track-01:180`):** Confirm existing keystore Robolectric test shares the `4.16.0` / Java 21 configuration from Step 002.
    *   **Phase 05 Step 026 (`Color.kt`, `ContrastMath.kt`):** Add 1-line forward pointer that `ContrastAuditTest.kt` (authored in Phase 44 Step 261) stays luminance-math only.
    *   **Phase 05 Step 030 (`Theme.kt`, `DairyCard.kt`):** Add first sample Roborazzi test (`ThemeScreenshotTest.kt`, report-only baseline calibration once Linux CI exists; target path `app/src/test/java/com/dairysathi/app/designsystem/ThemeScreenshotTest.kt`).

#### 7. `docs/plan/implementation-plan/track-02-phases-06-10-database-and-search.md` (Modify)
*   **Type / Scope:** Plan — Track 02 (line 155 reconciliation only)
*   **Proposed Changes:** Reconcile `track-02:155`'s Robolectric `MigrationTestHelper` reference with Java 21 / `Robolectric 4.16.0` and clarify it complements (does not replace) the standalone API 26 emulator/USB migration run in Phase 45 Step 266.

#### 8. `docs/plan/implementation-plan/track-09-phases-41-45-settings-i18n-qa-perf.md` (Modify)
*   **Type / Scope:** Plan — Track 09 (6 steps/phase preserved)
*   **Proposed Changes:**
    *   **Phase 44 Step 260:** Anchor orthogonal `gu`-first `1.5f`/`2.0f` Roborazzi snapshots (`<= 18` PNGs across 9 core screens + `<= 8` `en`/`hi` component checks) with `<= 0.1%` tolerance on cropped Gujarati *matra* headers; add `app/src/test/java/com/dairysathi/app/i18n/TypographyScreenshotTest.kt` to `Target Path(s)`.
    *   **Phase 44 Step 261:** Split the misplaced Night Vision screenshot sweep out of JVM `ContrastAuditTest.kt` — keep luminance math in `ContrastAuditTest.kt` (`src/test/`) and place rendered zero-white / zero-shadow checks (`<= 0.1%`, `<= 6` PNGs) in `ThemeScreenshotTest.kt` (Roborazzi, `src/test/`).
    *   **Phase 44 Step 262:** Explicitly note `TouchTargetAuditTest.kt` (`60dp`/`72dp`, TalkBack) stays in `src/androidTest/` (`Robolectric #8660`: ATF unusable under Robolectric).
    *   **Phase 44 Step 264:** Move `ResponsiveLayoutTest.kt` (`320dp`, `360dp`, `720dp`, `1024dp`, `<= 8` PNGs) to JVM Roborazzi (`app/src/test/java/com/dairysathi/app/ResponsiveLayoutScreenshotTest.kt`) for fast PR feedback.
    *   **Phase 45 Effort & Objective (`lines 240, 244`):** Bump effort band `2.0 → 3.0 dev days` and change `JUnit4/5` → **`JUnit 4`**.
    *   **Phase 45 Step 266:** Clarify API 26 Room migration test runs on a standalone headless API 26 emulator or USB phone (not GMD, API 27+ floor) on weekly/release/`data/local/**` PR cadence.
    *   **Phase 45 Step 267:** Update to **7 in-process `ui-test-junit4` flows** (dropping duplicate flow `8` and pointing to Steps 261–262), add **3–5 Maestro CLI `v2.14.0` YAML flows** (`.maestro/**`, `appId` parameterized for `.staging` vs release, Photo Picker, permissions, PDF `ACTION_SEND`, root-shell `testTagsAsResourceId = true` with generic non-PII tag names, `extendedWaitUntil` timeouts, `~/.maestro/` capture, no pixel diffing), and document `scripts/setup-emulator-determinism.sh` (Demo Mode, animation scales `0`, `-gpu swiftshader_indirect`, `-memory 2048`, never `atd`) in `Target Path(s)`.
    *   **Phase 45 Step 268:** Clarify Step 268 **creates** `scripts/check-security-invariants.sh`, adding a main-classpath test-dependency leak check (no Roborazzi/Robolectric/Orchestrator in `implementation`). Put non-security checks (`<= 60` PNGs / `<= 20 MB` in `app/src/test/screenshots/`, zero PNGs in `app/src/main/assets/`, zero `gcloud firebase test`, zero `|| true` scoped strictly to `.github/workflows/**` and Gradle test scripts — not `scripts/check-stubs.sh:9,12` — and zero `com.android.compose.screenshot`) inside CI YAML directly.
    *   **Phase 45 Step 269 (`.github/workflows/android-ci.yml`):** Retain existing checks (`check-stubs.sh`, `check-strings-parity.py`, `check-security-invariants.sh`, `lintDebug`, `assembleDebug`) and organize into **PR Fast Gate** (`ubuntu-24.04`, `permissions: contents: read`, no `pull_request_target` with secrets, no emulator, `<= 8 min`, `maestro check-syntax`, Roborazzi, parsed JUnit XML with per-lane min count, pass-on-retry blocks merge, `if: always()` `7d` artifacts) + **Device Tier** (nightly / path-filtered slices for `data/local/**`, `proguard-rules.pro`, `build.gradle.kts`, `ui/**` / `run-device-tests` label / release tag, `max-parallel: 1`, `-Xmx2g`, Maestro JUnit XML).
    *   **Phase 45 Step 270 (`docs/qa/PRE_RELEASE_QA_REPORT.md`):** Record baseline PNG count/MB in `app/src/test/screenshots/` and pass-on-retry flake observations.

#### 9. `docs/plan/implementation-plan/track-10-phases-46-50-beta-release-launch.md` (Modify)
*   **Type / Scope:** Plan — Track 10 (6 steps/phase preserved)
*   **Proposed Changes:**
    *   **Phase 46 Step 271:** Run the 3–5 **Maestro CLI** smoke flows against the R8-minified release APK (`< 15 MB`) on 1–2 USB phones (using isolated non-prod Firebase config; verifying Compose `testTagsAsResourceId` selectors remain queryable after minification/resource shrinking).
    *   **Phase 47 Step 278 (`.github/workflows/release.yml`):** Add zero-FTL check and parsed XML merge gate (note: tag-triggered `v*.*.*`, not PR forks).
    *   **Phase 47 Step 281:** Reuse the Maestro upgrade smoke flow for `v1.0.0 → v1.0.1` Play Internal & sideload overwrite checks.
    *   **Phase 48 Step 287 & Guardrail:** Mark Banaskantha Beta as the ongoing real-OEM fidelity gate; sanitized P0/P1 visual regressions feed back into Layer 1/2 synthetic fixtures; forbid VLM test agents on real beta slips.
    *   **Phase 49 Step 292:** Clarify **Play Console Pre-Launch Report (`Robo` crawl)** is an optional, non-blocking advisory check distinct from banned standalone FTL CLI/API (`Sep 30, 2027` shutdown). *(Leave Step 291 Data Safety untouched.)*

#### 10. `docs/plan/IMPLEMENTATION_ROADMAP.md` (Modify)
*   **Type / Scope:** High-level Roadmap (lines 17–19, 37–41)
*   **Proposed Changes:** Fix exact phase/step ranges to match `docs/plan/implementation-plan/README.md:115–124`:
    *   Mermaid lines 17–19: `T5["Ph 33–45\nCharts, PDF, Settings, i18n & QA"]` → `T6["Ph 46\nR8, Chaos & Security"]` → `T7["Ph 47–50\nPlay, OTA, Beta & Launch"]`.
    *   Row 37 (`33–36 | 193–216`): update to **`37–43 | 217–258`** (`Alerts, AI/BYOK, Charts, PDF & Settings`, summarizing canonical P37–P43 with no gap).
    *   Row 38 (`37–38 | 217–228`): update to **`44–45 | 259–270`** (`i18n/A11y, Roborazzi, ui-test-junit4, Maestro & CI`, replacing `JUnit4/5` with `JUnit 4`).
    *   Row 39 (`39–41 | 229–246`): update to **`46 | 271–276`** (`R8, Performance, Chaos & Security`).
    *   Row 40 (`42–46 | 247–276`): update to **`47–48 | 277–288`** (`Play Console, Sideload OTA & Village Beta`).
    *   Row 41 (`47–50 | 277–300`): update to **`49–50 | 289–300`** (`Gold Master & Gujarat Launch`).

#### 11. `docs/plan/implementation-plan/README.md` (Modify)
*   **Type / Scope:** Master Plan Index (`:57, 65–67, 119, 126, 247`)
*   **Proposed Changes:** Update Phase 45 row (`:119`) from `2.0 d` → **`3.0 d`**; total (`:126`) from `~71.5` → **`~72.5 engineering dev days`**; refresh `Lines`/`Words` counts for `track-01`, `track-02`, `track-09`, `track-10`, and `Total` (`:57, 58, 65–67`); add main-classpath test-dep leak check note to §7 item 3 (`:247`).

#### 12. Maintained PRD Count Tables & `CONTEXT_LEDGER.md` (Modify)
*   `docs/prd/01-product-and-adrs/README.md`
*   `docs/prd/02-architecture-and-stack/README.md`
*   `docs/prd/12-android-nfrs-qa-and-release/README.md`
*   `docs/prd/README.md` (line 5 blockquote totals, line 7 `Last Updated:`, table rows `01`/`02`/`12` + row 29 Total — keep **`63` specs**; untouched Modules `03–06, 08, 10` per Open Question 3)
*   `CONTEXT_LEDGER.md`: update `ADR-01` line (`:8`) to **`JDK 21 min`** and point testing pins to `2.2` / `12.3` / `12.4` (no duplicated pin list inside `ADR-01`); refresh `.qmd/index.sqlite` size (`2.4 MB` vs `2.0 MB` at `:26`) and updated line/word stats (`:25, :31`).

#### 13. Generated AI Agent Indexes (Rebuild — Do Not Hand-Edit)
*   `docs/agent-index/{specs.json,phases.json,files-to-spec.json,symbols.json,manifest.json}`
*   `.qmd/index.sqlite`
*   `graphify-out/{graph.json,GRAPH_REPORT.md,graph.html,.graphify_labels.json,.graphify_root}`
*   **Proposed Changes:** Regenerate via `python3 docs/agent-index/rebuild.py --with-graph && ~/.local/share/pnpm/bin/qmd update`.

### Verification Plan

*   **Pre-Edit Gate (already completed):** Complete `/egm-review` + user approval on this design document before applying edits to `docs/prd/` or `docs/plan/`.
*   **Index Rebuild & Freshness:**
    *   `python3 docs/agent-index/rebuild.py --with-graph && ~/.local/share/pnpm/bin/qmd update`
    *   `python3 docs/agent-index/lookup.py check` → exits `0` with counts matching `90` canonical files (`77` PRD + `13` plan), `63` specs, `50` phases, `300` steps.
*   **Accurate Lookup Spot-Checks:**
    *   `python3 docs/agent-index/lookup.py spec 12.3` → returns all 3 new `##` heading ranges.
    *   `python3 docs/agent-index/lookup.py file setup-emulator-determinism` → returns Phase 45 Step 267.
    *   `~/.local/share/pnpm/bin/qmd search "Roborazzi" -c dairy-sathi-prd` → hits `2.2` and `12.3`.
    *   `~/.local/share/pnpm/bin/qmd search "Firebase Test Lab" -c dairy-sathi-prd` → returns the FTL ban entry in `12.4`.
    *   `~/.local/share/pnpm/bin/qmd search "setup-emulator-determinism" -c dairy-sathi-plan` → hits `track-09` Phase 45.
*   **Zero-Stub, Size & Count Guards:**
    *   `bash scripts/check-stubs.sh` → exits `0`.
    *   `git status --short` → confirms zero changes under `docs/sources/`.
    *   `wc -lw` matches updated rows in touched Modules `01`, `02`, `12` and `docs/plan/implementation-plan/README.md`.
    *   `wc -l docs/prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md` → `<= 50` lines.
*   **No Build/Test Execution Yet:** No Gradle/Kotlin source exists in this repo (`CONTEXT_LEDGER.md`), so build/unit/E2E commands are deferred to Phase 01+ implementation.

--------------------------------------------------------------------------------

*Drafted with EGM*
