# Release Plan — Step 020 (`STEP-020`: `SecurePrefsStore.kt` Encrypted DataStore + Tink `1.24.0`)

| Field | Value |
|---|---|
| Package / App ID | `com.vghost.dairysathiapp` |
| Current Version (`app/build.gradle.kts`) | `versionName = "1.0"`, `versionCode = 1` |
| Scope | `gradle/libs.versions.toml`, `app/build.gradle.kts`, `core/security/SecurePrefsStore.kt`, `core/security/SecurePrefsStoreTest.kt` |
| Runtime Blast Radius | **Low / dormant** (no runtime callers yet; unlocks Step 021 `PinManager.kt`, `DualTimestampProvider` persistence, and Step 120 `SqlCipherToggleManager.kt`; zero Room schema changes) |
| Release Strategy | Google Play **staged rollout** (no rollback button) — recovery: **halt-and-hotfix** |
| Stage Owner | `sdlc-release` |
| Human Approver | **Release manager** (approval required before any tag/CI release/upload) |
| Status | `approved — deferred to next feature milestone (no standalone Play rollout)` |

---

## 1. Pre-Release Verification Status

| Gate | Status | Evidence / Blocker |
| :--- | :--- | :--- |
| Unit tests (`SecurePrefsStoreTest`) | **PASS** | `10/10` passed, `0` skipped, `0` failed (`s020-review-fix-test.json`) |
| Debug APK build | **PASS** | `s020-final-debug.json` (`exit=0`, standalone post-fix build; earlier combined `s020-qa-build-and-budget.json` exited `1` because `verifyApkSizeBudget` ran early) |
| Release APK build & size budget | **PASS** | `s020-final-release.json` (`exit=0`), `s020-final-apk-budget.json` (`exit=0`): **`13.09 MB` (`13,721,502` bytes)** — under `14 MB` warn / `15 MB` fail budget |
| Android Lint (`lintDebug`) | **PASS (0 `core/security/` errors)** | `s020-final-lint.json` (`exit=1`): `88` total (`3` pre-existing `ui/health/` errors, `85` warnings); `2` warnings in `SecurePrefsStore.kt` (`ApplySharedPref` L112 intentional sync `.commit()`, `UseKtx` L109 style) |
| Fresh-context Phase 7 review | **PASS (all 5 minor notes resolved; PO approved)** | `b0203d76-277f-4dd9-82ed-386feb7df361` ([step-020-merge-evidence.md](step-020-merge-evidence.md)) |
| Protected-diff (`--commit f17e52c`) | **PO-APPROVED (`MANIFEST_VERDICT: FAIL: app/build.gradle.kts`)** | `s020-commit-protected-diff.json` (`exit=1`, `INSPECTED_FILES: 11`, `CODE_PROTECTED: PASS`, `TEST_DIFF: PASS`; supersedes empty-diff `s020-head-protected-diff.json`) |
| Real-device `AndroidKeyStore` / Tink smoke | **PENDING** | API 26 & API 36 device/AVD smoke for `AndroidKeysetManager` + key-loss recovery |
| Production signing key | **BLOCKER (for Play)** | `app/build.gradle.kts:39` uses `signingConfigs.getByName("debug")` |
| R8 minification & Tink keep rules | **BLOCKER (for Play)** | `app/build.gradle.kts:32` has `isMinifyEnabled = false`; verify Tink keep rules when enabled |
| CI signed APK/AAB + 16 KB check | **PENDING** | GitHub Actions (`ubuntu-latest`) must pass `zipalign -v -c -P 16 4` |

> **Recommendation:** Do **not** cut a standalone Play Store release for Step 020. Bundle with Step 021 (`PinManager.kt`) / Phase 04 completion once hardware smoke, signing, R8, and 16 KB `zipalign` gates are green.

---

## 2. Staged Rollout Plan (When Ready to Ship)

1. Bump `versionCode` strictly higher than any previously published Play build.
2. Build signed AAB/APK on GitHub Actions (`ubuntu-latest`) and archive R8 `mapping.txt`.
3. Verify `zipalign -v -c -P 16 4` passes (`0x4000` ELF 16 KB page-size alignment).
4. Run Tier 4 smoke on physical device / pinned standard `google_apis` AVD (confirm `SecurePrefsStore` ciphertext-at-rest and corruption recovery).
5. Roll out in stages: **Internal track** → **5%** → **20%** → **50%** → **100%** (pause ≥24h per stage; monitor `secure_prefs_error` / `secure_prefs_recovery` privacy-safe counters).

---

## 3. Recovery / Halt-and-Hotfix Plan (No Play Rollback Button)

1. **Halt rollout** in Play Console immediately if crash rate, ANR, or `secure_prefs_error` spikes.
2. Ship a **hotfix with a strictly higher `versionCode`**.
3. Archive halted AAB, R8 `mapping.txt`, and root-cause note for Phase 9 (`/sdlc-operate`).
4. **Pre-merge local revert:** Remove `SecurePrefsStore.kt` / `SecurePrefsStoreTest.kt` and revert the 3 added lines in `gradle/libs.versions.toml` / `app/build.gradle.kts` (zero Room migrations or persisted user data affected).
