# Android Profile Guide — 5-Tier Hybrid Visual & Functional Verification

Companion to [`profiles/android.json`](../../profiles/android.json). Applies to native Kotlin/Compose, Flutter-Android, and React Native-Android. Stack-agnostic core skills stay untouched; this is a declarative overlay.

## 1. Local Laptop & Emulator Baseline

| Item | Baseline |
|---|---|
| RAM / disk | **16 GB RAM, 30–40 GB free SSD** (2 AVDs + Gradle daemon + Studio; 8 GB thrashes and flakes screenshots) |
| Hardware acceleration | macOS **Hypervisor.Framework**, Windows **WHPX**, Linux **KVM** (`/dev/kvm` + user in `kvm` group). Verify with `emulator -accel-check`. |
| Visual QA AVD | **One dedicated AVD** pinned to a single OS image, API level, font scale, and `-gpu swiftshader_indirect`. Never mix GPU backends or OS images between baseline and PR runs — pixels drift. |
| System image | Use standard **`google_apis`** images. **Skip `aosp-atd` / `google-atd`** (Automated Test Device images strip/changed system UI and produce divergent captures). |
| Boot | **Quick Boot** with a clean saved snapshot → ~3–6 s warm boot. Cold-boot once, settle UI, then save snapshot; restore it before each visual run. |
| ADB state | System UI **Demo Mode** (`adb shell cmd statusbar demo-mode`) + **animation scales 0** (`window_animation_scale`, `transition_animation_scale`, `animator_duration_scale`). Eliminates clock/battery/transition noise. |

## 2. Why 5 Tiers + Dual Oracle

VisionDroid-style studies show **~63% of mobile functional defects do not crash** — they are visual/layout/state bugs. Crash-only or assertion-only suites miss them. The **dual oracle** pairs a deterministic pixel oracle (snapshots) with a behavioral/state oracle (Maestro flow + DB/restart check) at every layer where UI is involved, so a pass means "looks right **and** behaves right".

| Tier | Layer | Tools | Runs where | Catches |
|---|---|---|---|---|
| **0** | Static | Gradle `lint`, Detekt/ktlint, `maestro check-syntax`, R8 keep-rules audit | every commit, <1 min | syntax, API misuse, leaked rules, invalid flows |
| **1** | JVM snapshots | **Roborazzi**, **Paparazzi**, **AGP 9.5+ Compose Preview** screenshot suites (`com.android.compose.screenshot` plugin) | local + CI, no emulator | Compose/View rendering diffs at speed |
| **2** | Instrumented snapshots | **Dropshots 0.6.0** + **Android Test Orchestrator** (per-test isolation) | pinned visual QA AVD | real framework rendering, resources, theme, typography |
| **3** | E2E + visual + state | **Maestro CLI** `assertScreenshot` with `cropOn`, **maestro mcp**, DB/restart persistence check | pinned AVD | full journeys, cropped dynamic regions, state survives process death |
| **4** | Release smoke | **R8-minified release APK/AAB** via standalone UI Automator / Maestro / physical USB device | pre-release gate | ProGuard/R8 stripping, shrinker-only regressions, real-device perf |

**Tolerances:** Maestro `assertScreenshot` defaults to **95%** similarity; use **98%** for static cards/components. Use `cropOn` to exclude status bar, clock, and dynamic content rather than loosening global tolerance.

## 3. Copy-Paste Blueprints

### `scripts/start-visual-avd.sh` — SwiftShader + Demo Mode + animations off

```sh
#!/bin/sh
set -eu
AVD="${VISUAL_QA_AVD:-visual_qa_api35}"
emulator -avd "$AVD" -gpu swiftshader_indirect -no-snapshot-save -no-boot-anim &
for i in $(seq 1 60); do
  adb wait-for-device shell getprop sys.boot_completed | grep -q 1 && break
  sleep 2
done
adb shell cmd statusbar demo-mode
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
echo "VISUAL_QA_READY: $AVD (swiftshader_indirect, demo-mode, animations=0)"
```

Pin the AVD name, API level, and `google_apis` image in CI env; keep one clean Quick Boot snapshot and restore it before each visual job.

### Dual-oracle Maestro YAML flow (`cropOn` + restart persistence)

```yaml
appId: com.example.app
---
- launchApp
- assertVisible: "Home"
- assertScreenshot:
    name: home-screen
    cropOn: "Home"          # clips dynamic top bar / clock; 95% default similarity
- tapOn: "Add task"
- enterText: "Persist me"
- tapOn: "Save"
- assertVisible: "Persist me"
- assertScreenshot:
    name: task-card
    cropOn: "Persist me"
    maxPercentageDifference: 2   # 98% for static cards
- stopApp                       # behavioral oracle: state survives process death
- launchApp
- assertVisible: "Persist me"   # verifies DB/state persistence, not just pixels
```

Pair with `maestro mcp` for agent-driven exploration of flows, then commit deterministic YAML for CI.

### Local `lefthook.yml` (opt-in, no global installs)

```yaml
pre-commit:
  parallel: true
  commands:
    lint:
      run: ./gradlew lint detekt --daemon
    maestro-syntax:
      run: maestro check-syntax .maestro
pre-push:
  commands:
    jvm-snapshots:
      run: ./gradlew verifyRoborazziDebug recordPaparazziDebug --daemon
```

Enable only if you already have lefthook; this pack never registers git hooks automatically.

## 4. Release & Recovery Caveat

**Google Play Console has no rollback button.** Once a staged rollout is live, recovery is **Halt rollout + hotfix with a higher `versionCode`** (never reuse a published `versionCode`), plus a remote **feature-flag kill switch** to disable the offending path immediately for all cohorts. Caveats:

- Users who already installed the bad build stay on it until they update.
- Keep R8 mapping files and prior AAB artifacts archived for reproducible hotfixes.
- Gate rollout bumps on Tier 4 **R8-minified release binary smoke** on a real device and staged telemetry (crash rate, ANR, key-flow conversion).

## 5. 2027 Cloud Migration Note

**Firebase Test Lab is deprecated and shuts down September 30, 2027.** Do not anchor new CI pipelines on it. Evaluate:

- **Google Developer Device Platform** (successor in the Google ecosystem)
- **Marathon Cloud** or **BrowserStack App Automate**
- **AWS Device Farm**
- **Self-hosted Redroid / DeviceFarmer STF** on your own runners (full control of images, GPU backend, and data residency)

Keep emulator tiers 0–3 local/self-hosted so the fast feedback loop never depends on a cloud device queue.

## 6. Framework Swap Notes

- **Flutter:** `flutter_test` golden tests (Tier 1/2) → **Patrol** for native platform interactions → **Maestro** flows targeting `Semantics(identifier: '...')` so selectors survive widget refactors; pin golden device + font scale.
- **React Native:** **Storybook** component snapshots (Tier 1) → **Detox** device E2E → **Maestro** flows using `testID`; check Hermes release builds in Tier 4 so R8/minifier + JS bundle regressions are caught together.
