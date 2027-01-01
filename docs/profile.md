# Active Project Profile

- **Profiles:** android
- **Name:** Android (Kotlin/Compose, Flutter, RN-Android)
- **Runtime env:** Local emulator (pinned visual QA AVD) + host JVM; R8 release smoke on device
- **Machine-readable source:** `.sdlc-profile.json`

## Verify Stack (read by `sdlc-qa` / `sdlc-coding`)

### static
- Gradle lint / Detekt / ktlint
- maestro check-syntax
- R8 / ProGuard keep-rules check

### unit
- JVM JUnit / Robolectric tests
- Roborazzi and Paparazzi Compose/View snapshots
- AGP 9.5+ Compose Preview screenshot suites

### visual
- Dropshots 0.6.0 instrumented snapshots with Android Test Orchestrator
- pinned AVD -gpu swiftshader_indirect + System UI Demo Mode + animation scales 0
- standard google_apis image (skip aosp-atd/google-atd for visual captures)

### e2e
- Maestro CLI assertScreenshot with cropOn (95% default / 98% cards)
- maestro mcp + DB/restart state persistence check
- R8-minified release binary smoke via standalone UI Automator / Maestro / USB device

### release_gate
- 5-tier hybrid pyramid green
- visual QA on pinned standard google_apis AVD
- R8 release smoke passed
- Play Console staged rollout + remote feature-flag kill switch

## Protected Manifests

- `build.gradle`
- `build.gradle.kts`
- `settings.gradle`
- `settings.gradle.kts`
- `gradle/libs.versions.toml`
- `AndroidManifest.xml`

## Release & Recovery Rules

- **android** — strategy: Google Play staged rollout (no rollback button); recovery: **halt-and-hotfix**
  - Play Console has no rollback button: halt rollout + ship hotfix with a higher versionCode; never reuse a published versionCode. Keep a remote feature-flag kill switch.

## Recommended Skills & Optional Tools

- Skills: `android-dev`, `frontend-ui-engineering`, `accessibility-engineering`, `security-and-hardening`, `shipping-and-launch`
- Tools: `maestro`, `dropshots`, `roborazzi`, `paparazzi`, `lefthook`

## In-Depth Guides

- [docs/profiles/android.md](docs/profiles/android.md)

## Dairy Sathi Project Overrides

- **Stack lock:** Offline-first native Android (`com.vghost.dairysathiapp`), Kotlin `2.4.21`, Jetpack Compose `BOM 2025.12.00`, Room `2.8.5`, `compileSdk`/`targetSdk = 36`, `minSdk = 26`, `JDK 21`.
- **High-Assurance trigger:** Edits under `domain/{health,finance,rules}/`, Room schema migrations, or withdrawal/quarantine locks require `formal-dairy-sathi` (`FormalSafetyInvariantsTest`) + human sign-off.
- **On-device Gradle:** Single-process only — `adev ./gradlew ... --no-daemon` (never parallel daemons). Temp files & receipts in `$TMPDIR` (`--receipt "$TMPDIR/dairy-sathi-receipt.json"`). Max **2 parallel subagents** per wave.
- **CI vs local split:** Local/pinned AVD runs JVM snapshots, `verify-dairy-sathi`, Dropshots `0.6.0`, Maestro CLI, and R8 smoke; GitHub Actions (`ubuntu-latest`) owns signed APK/AAB + `zipalign -v -c -P 16 4` 16 KB check.
- **Canonical paths:** [CONSTRAINTS.md](../CONSTRAINTS.md) (all locks), [docs/agents/GLOSSARY.md](agents/GLOSSARY.md) (no root `GLOSSARY.md`), [docs/TOOLS.md](TOOLS.md) (lazy skill & CLI registry).
- **Plugin isolation:** `.claude/settings.local.json` disables global `superpowers@superpowers-dev`, `egm@egm`, and `agent-skills@addy-agent-skills`.
