# Release Plan — Step 019 (`STEP-019`: `KeystoreCrypto.kt` Android Keystore AES-256-GCM)

| Field | Value |
|---|---|
| Package / App ID | `com.vghost.dairysathiapp` |
| Current Version (`app/build.gradle.kts`) | `versionName = "1.0"`, `versionCode = 1` |
| Scope | `core/security/KeystoreCrypto.kt`, `core/security/KeystoreCryptoTest.kt` |
| Runtime Blast Radius | **Low / dormant** (no runtime callers yet; unlocks Steps 020, 022, 120; zero Room schema or manifest changes) |
| Release Strategy | Google Play **staged rollout** (no rollback button) — recovery: **halt-and-hotfix** |
| Stage Owner | `sdlc-release` |
| Human Approver | **Release manager** (approval required before any tag/CI release/upload) |
| Status | `approved — deferred to next feature milestone (no standalone Play rollout)` |

---

## 1. Pre-Release Verification Status

| Gate | Status | Evidence / Blocker |
| :--- | :--- | :--- |
| Unit tests (`KeystoreCryptoTest`) | **PASS** | `adev ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.KeystoreCryptoTest" --no-daemon` → `13/13` passed, `0` skipped, `0` failed (`s019-polish-test.json`) |
| Debug APK build | **PASS** | `adev ./gradlew :app:assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 2m 49s` (`s019-build.json`, `17.1M`) |
| Fresh-context Phase 7 review | **PASS_WITH_NOTES** | `subagent-c6b6965e-07b2-451b-82af-258670895dbd` — Code & Test-Diff both `PASS_WITH_NOTES` (`0 BLOCKER`, `0 MAJOR`, `5 MINOR`; [step-019-merge-evidence.md](step-019-merge-evidence.md)) |
| Real-device `AndroidKeyStore` smoke | **PENDING** | Run TEE/StrongBox round-trip + tamper + `UserNotAuthenticatedException` smoke on API 26 & API 36 device/emulator |
| Android Lint `NewApi` check | **PASS (0 security/API)** | `adev ./gradlew :app:lintDebug --no-daemon` → `exit=1` (`86` issues: `3` pre-existing unrelated errors in `ui/health/MastitisAndEvpScreenTest.kt:131,154` & `ui/health/TreatmentQuarantineAndWithdrawalTest.kt:187`, `83` warnings; **`0` `NewApi`/`InlinedApi`/`core/security/` findings**; `s019-final-lint.json`) |
| Protected-diff check | **CAVEAT** | `python3 scripts/check_protected_diff.py` → `exit=0` on **staged diff only** (`320` unstaged/untracked paths not inspected; `s019-protected-diff.json`) |
| Commit split | **PENDING** | `feat/agriculture-knowledge-base` has pre-existing uncommitted changes; isolate Step 019 files cleanly before merge |
| Production signing key | **BLOCKER (for Play)** | `app/build.gradle.kts:39` still uses `signingConfigs.getByName("debug")` |
| R8 minification & Tier 4 smoke | **BLOCKER (for Play)** | `app/build.gradle.kts:32` has `isMinifyEnabled = false`; enable R8 + keep-rules smoke before public release |
| CI signed APK/AAB + 16 KB check | **PENDING** | GitHub Actions (`ubuntu-latest`) must build release artifact and pass `zipalign -v -c -P 16 4` |

> **Recommendation:** Do **not** cut a standalone Play Store release solely for Step 019. Bundle `KeystoreCrypto.kt` with its first live consumer (Step 020 `SecurePrefsStore.kt` / Phase 04 completion) once real-device Keystore smoke, signing, R8, and 16 KB `zipalign` gates are green.

---

## 2. Staged Rollout Plan (When Ready to Ship)

1. Bump `versionCode` strictly higher than any previously uploaded Play build (**never reuse a published `versionCode`**).
2. Run GitHub Actions (`ubuntu-latest`) release build to produce signed AAB/APK + archive R8 `mapping.txt`.
3. Confirm `zipalign -v -c -P 16 4` passes (`0x4000` ELF 16 KB page-size alignment).
4. Run Tier 4 smoke on physical device / pinned standard `google_apis` AVD (API 26 & API 36 hardware Keystore checks).
5. Roll out in stages: **Internal track** → **5%** → **20%** → **50%** → **100%** (pause ≥24h per stage; monitor crash rate, ANR, and Keystore `CryptoFailure` / `KeyInvalidated` metrics).

---

## 3. Recovery / Halt-and-Hotfix Plan (No Play Rollback Button)

1. **Halt rollout** immediately in Play Console if crash rate, ANR, or Keystore failure spikes.
2. Disable affected crypto consumers via **remote feature-flag kill switch** where applicable.
3. Ship a **hotfix with a strictly higher `versionCode`**.
4. Archive the halted AAB, R8 `mapping.txt`, and root-cause note for Phase 9 (`/sdlc-operate`).
5. **Pre-merge local revert:** Remove `KeystoreCrypto.kt` and `KeystoreCryptoTest.kt` (zero Room migrations or persisted user data affected).
