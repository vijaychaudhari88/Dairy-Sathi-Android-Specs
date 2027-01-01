---
name: verify-dairy-sathi
description: "Project-local verification skill and CLI gate for Dairy Sathi (offline-first native Android Kotlin + Compose + Room). Use to run doctor checks, static Barn/locale guardrails, single-process Robolectric/unit/Room feature tests, debug APK builds, and capture surviving proof evidence under .verify-evidence/."
sync_commit: d3b3a46
covered_paths:
  - app/build.gradle.kts
  - app/src/main/res/values/strings.xml
  - app/src/main/res/values-gu/strings.xml
  - app/src/main/res/values-hi/strings.xml
  - app/src/main/res/values/plurals.xml
  - app/src/main/res/values-gu/plurals.xml
  - app/src/main/res/values-hi/plurals.xml
  - scripts/check-strings-parity.py
  - CONSTRAINTS.md
---

# Verify Dairy Sathi (`/verify-dairy-sathi`)

Cold-start verification skill for **Dairy Sathi** (`com.vghost.dairysathiapp`, native Android Kotlin + Jetpack Compose + Room `2.8.5`, `compileSdk`/`targetSdk = 36`, `minSdk = 26`). Read [features/README.md](./features/README.md) before driving a feature. Enforces `/verification-before-completion` (**Iron Law**: *no completion claims without fresh verification evidence*) and `principle-prove-it-works`.

> **Isolation & AntiGem Rules:** Run **only one** `adev ./gradlew ... --no-daemon` process at a time (never parallel Gradle runs). Never invoke `adb`, `su`, `sudo`, or `rish` unless the user explicitly asks.

## Launch

Dairy Sathi is an offline-first Android APK with no background dev server. "Launch" means compiling the debug artifact / running an isolated Robolectric + Room SQLite harness via the helper script (each test run gets a fresh in-memory or temp-file SQLite DB and seeds `FarmerEntity` before child FK rows):

```bash
export VERIFY_RUN_ID="$(date +%Y%m%d-%H%M%S)"
bash .agents/skills/verify-dairy-sathi/helpers/verify.sh doctor
```

For full verification (single-process sequential Gradle; pass `--merge` for Phase 6 `--rerun-tasks`):

```bash
bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-all
```

## Doctor

Read-only check verifying repo root, `gradlew`, `app/build.gradle.kts`, `CONSTRAINTS.md`, `docs/agents/GLOSSARY.md`, `app/schemas/`, `adev`, `python3`, `git`, branch name, and zero PWA/React/Vite/Expo drift:

```bash
bash .agents/skills/verify-dairy-sathi/helpers/verify.sh doctor
```

Require `DOCTOR=PASS` and exit code `0` before driving tests. If `adb` prints as `PRESENT`, do **not** run it unless explicitly asked.

## Drive

Use exact repo test classes and static guardrails via `helpers/verify.sh`. Pick the matching journey from [features/README.md](./features/README.md):

- Static guardrails (stubs, `BarnStrings` parity, `ui/` color-drift outside `theme/Color.kt`, anti-drift):
  `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh guardrails`
- Single feature / Robolectric Compose UI suite:
  `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.AnimalFormAndPhotoTest"`
- Full unit + Robolectric suite + debug APK (Phase 6 merge uses `--merge` for `--rerun-tasks`):
  `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-all`
- Python KB / tooling tests (`tests/`):
  `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-kb`

### Barn UI & Domain Audit (Manual Checklist During Feature Proof)
- `>= 60.dp` touch targets (`72.dp` primary Save/Delete CTAs); primary actions in bottom-40% thumb zone.
- Sunlight Flat (`>= 7:1` contrast, `2.dp` borders, `0.dp` elevation) and `4:00 AM` Night Vision themes intact.
- Indic (`gu-IN`, `hi-IN`) line-height `1.45x–1.6x`, `+30%` buffer, `FlowRow` chips, zero raw English enum keys.
- Indian `₹1,50,000` grouping, `DD/MM/YYYY`, metric `L`/`kg`.
- Hard locks: male exclusions, cattle (`280d`/`250d`) vs buffalo (`310d`/`270d`) gestation, `<30d` cattle-only dehorning, withdrawal (`Sold = 0`), quarantine lock.

## Evidence

Proof artifacts are written to **`.verify-evidence/$VERIFY_RUN_ID/`** (survives cleanup):
- `guardrails.log` — stdout/stderr of `check-stubs.sh`, `check-strings-parity.py`, `ui/` color-drift regex, anti-drift check.
- `test-<slug>.log` or `test-debug-unit.log` — full stdout/stderr and exit code from `adev ./gradlew testDebugUnitTest --no-daemon`.
- `assemble-debug.log` — `BUILD SUCCESSFUL` output plus APK size and `sha256sum` for `app/build/outputs/apk/debug/app-debug.apk`.
- `kb-tests.log` — Python `unittest` output for `tests/`.

Proof standards:
- Exercise real ViewModels, Room DAOs/migrations, and Compose `ScreenContent` via test tags (`AnimalFormTestTags`, `AnimalListTestTags`, `OfflineSearchTestTags`, `TrashTestTags`, `BarnTestTags`), not internal setters.
- Verify persisted side effects (Room rows / `form_drafts` / `sha256sum`) alongside UI assertions.
- Report exact command, exit code (`0`), and counts from the current turn (`Identify → Run → Read → Verify → Claim`).

**Real-target stand-in disclosure:** On-device AntiGem verification uses **Robolectric (`sdk = 34`, `w360dp-h800dp-xhdpi` / `w412dp-h915dp-xxhdpi`) + local SQLite + `assembleDebug`** as a stand-in because `adb`/emulator/Maestro runs require explicit user permission or CI. Live device camera/EXIF capture, hardware biometrics, 16 KB `zipalign -v -c -P 16 4` check, and `.maestro/` visual diffs remain unverified until run on a real device or GitHub Actions (`ubuntu-latest`).

## Cleanup

Remove only scratch directories created for `$VERIFY_RUN_ID`; never delete `.verify-evidence/$VERIFY_RUN_ID/` and never kill processes by name:

```bash
bash .agents/skills/verify-dairy-sathi/helpers/verify.sh cleanup
```

Confirm `EVIDENCE_PRESERVED=` reports the expected log files after cleanup.

## Helpers

- [helpers/verify.sh](./helpers/verify.sh) (executable):
  - `verify.sh doctor` — read-only health check
  - `verify.sh guardrails` — static stubs, string parity, color-drift, anti-drift
  - `verify.sh drive-kb` — Python `tests/` suite
  - `verify.sh drive-test <fqcn-or-pattern>` — single-process Gradle test filter
  - `verify.sh drive-all [--merge]` — sequential `testDebugUnitTest` + `assembleDebug`
  - `verify.sh cleanup` — removes `$TMPDIR/dairy-sathi-verify-$VERIFY_RUN_ID`, preserves `.verify-evidence/$VERIFY_RUN_ID/`
