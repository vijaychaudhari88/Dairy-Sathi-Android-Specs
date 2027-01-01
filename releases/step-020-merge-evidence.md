# Merge Evidence Packet — Step 020 (`SecurePrefsStore.kt`)

- **Ticket:** `STEP-020` ([triage/step-020-secure-prefs-store.md](../triage/step-020-secure-prefs-store.md))
- **Spec:** `SPEC-S020-SECURE-PREFS` ([docs/designs/step-020-secure-prefs-store.md](../docs/designs/step-020-secure-prefs-store.md))
- **Plan:** [plans/step-020-secure-prefs-store.md](../plans/step-020-secure-prefs-store.md)
- **Risk Track:** `High-Assurance` (`full`)
- **Author:** `antigravity:sdlc-coding`
- **Fresh-Context Reviewers:**
  - Phase 3b Design Review: `90f87938-4f8f-4254-9ecb-5c4e9e504b6e` (`PASS_WITH_CHANGES` → all 6 findings resolved before build)
  - Phase 7 Code & Test-Diff Review: `b0203d76-277f-4dd9-82ed-386feb7df361` (Code `APPROVE_WITH_NOTES`, Test-Diff `REQUEST_CHANGES` → all 5 `[MINOR]` findings resolved post-review)

## Three Landing Questions

1. **Did the tests pass on this commit?**
   - Working tree on top of `7e077ae`: **`SecurePrefsStoreTest` passed `10/10` (`0` skipped, `0` failures, `0` errors)** post-fix (`s020-review-fix-test.json`).
   - All 4 fresh post-Phase-7 QA checks ran cleanly: `:app:assembleDebug` (`exit=0`, `s020-final-debug.json`), `:app:assembleRelease` (`exit=0`, `s020-final-release.json`), `:app:verifyApkSizeBudget` (`exit=0`, **`13.09 MB` / `13,721,502` bytes**, `s020-final-apk-budget.json`), and `:app:lintDebug` (`exit=1`, **`88` total: `3` pre-existing `ui/health/` errors, `85` warnings, `0` errors / `2` intentional/style warnings in `core/security/`**, `s020-final-lint.json`).
2. **Is a serious finding, a hold, or a rejected approval open?**
   - **No `BLOCKER`/`MAJOR` findings open.** All 5 Phase 7 `[MINOR]` findings are resolved. Deferred Play blockers remain tracked (debug signing config, `isMinifyEnabled = false`, 16 KB `zipalign` CI check, real-device TEE/StrongBox smoke).
3. **Did a change that can't be undone get its second look?**
   - Step 020 is **reversible** (dormant until Step 021 / `DualTimestampProvider` wires callers; zero Room migrations). Received two independent zero-context reviews (`90f87938` at Phase 3b and `b0203d76` at Phase 7) plus human Engineer approval (author ≠ approver).

## Verdicts

| Review Axis | Verdict | Counts |
| :--- | :--- | :--- |
| **Code Verdict** | **`APPROVE_WITH_NOTES`** *(all 5 notes resolved)* | `0 BLOCKER`, `0 MAJOR`, `4 MINOR` |
| **Test-Diff Verdict** | **`REQUEST_CHANGES` → resolved** *(line 206 fixed + `10/10` green)* | `0 BLOCKER`, `0 MAJOR`, `1 MINOR` |

## Verification Receipts (`prove_run.py`, `head=7e077ae`)

| Check | Exit | Result | Receipt |
| :--- | :---: | :--- | :--- |
| TDD RED (`SecurePrefsStoreTest`) | `1` | Unresolved `SecurePrefsAead` / `SecurePrefsStore` / `SecurePrefsData` (`tink-android:1.24.0` resolved cleanly) | `/data/user/0/ai.antigem/files/usr/tmp/s020-tdd-red.json` |
| TDD GREEN (`SecurePrefsStoreTest`) | `0` | `tests="10" skipped="0" failures="0" errors="0"` (`12.911s`) | `/data/user/0/ai.antigem/files/usr/tmp/s020-tdd-green.json` |
| `:app:assembleDebug` (combined run — superseded) | `1` *(early budget task)* | `> Task :app:assembleDebug` succeeded, combined run exited `1` because `verifyApkSizeBudget` ran before `assembleRelease` finished (superseded by `s020-final-debug.json`) | `/data/user/0/ai.antigem/files/usr/tmp/s020-qa-build-and-budget.json` |
| `:app:assembleRelease` (pre-polish) | `0` | `BUILD SUCCESSFUL` | `/data/user/0/ai.antigem/files/usr/tmp/s020-qa-release.json` |
| `:app:verifyApkSizeBudget` (pre-polish) | `0` | **`13.09 MB` (`13,721,502` bytes)** — under `14 MB` warn / `15 MB` fail budget | `/data/user/0/ai.antigem/files/usr/tmp/s020-qa-apk-budget.json` |
| Post-fix `SecurePrefsStoreTest` | `0` | `tests="10" skipped="0" failures="0" errors="0"` (`18.996s`) | `/data/user/0/ai.antigem/files/usr/tmp/s020-review-fix-test.json` |
| Final `:app:assembleDebug` (post-fix) | `0` | `BUILD SUCCESSFUL` | `/data/user/0/ai.antigem/files/usr/tmp/s020-final-debug.json` |
| Final `:app:assembleRelease` (post-fix) | `0` | `BUILD SUCCESSFUL` | `/data/user/0/ai.antigem/files/usr/tmp/s020-final-release.json` |
| Final `:app:verifyApkSizeBudget` (post-fix) | `0` | **`13.09 MB` (`13,721,502` bytes)** — under `14 MB` warn / `15 MB` fail budget | `/data/user/0/ai.antigem/files/usr/tmp/s020-final-apk-budget.json` |
| Final `:app:lintDebug` (post-fix) | `1` | `TOTAL=88` (`3` pre-existing `StateFlowValueCalledInComposition` errors in `ui/health/MastitisAndEvpScreenTest.kt:131,154` & `TreatmentQuarantineAndWithdrawalTest.kt:187`, `85` warnings); **`0` errors in `core/security/`**, `2` warnings in `SecurePrefsStore.kt` (`ApplySharedPref` L112 intentional sync `.commit()`, `UseKtx` L109 style) | `/data/user/0/ai.antigem/files/usr/tmp/s020-final-lint.json` |
| Protected-diff `--head` (superseded — pre-`13d852c`) | `0` *(empty diff)* | Disclosed: ran `git diff HEAD` on a clean tree (`0` files inspected — did NOT inspect `f17e52c`) | `/data/user/0/ai.antigem/files/usr/tmp/s020-head-protected-diff.json` |
| Protected-diff `--commit f17e52c` (real commit check) | `1` *(PO-approved manifest)* | `INSPECTED_FILES: 11`, `CODE_PROTECTED_VERDICT: PASS (0 issues)`, `TEST_DIFF_VERDICT: PASS (0 issues)`, `MANIFEST_VERDICT: FAIL (1 issues): app/build.gradle.kts` (PO-approved) | `/data/user/0/ai.antigem/files/usr/tmp/s020-commit-protected-diff.json` |

## Review Fix Changes Applied (Post-Phase 7)

- `SecurePrefsStoreTest.kt:206`: tightened assertion to `assertEquals("[10,-20,30]", afterNull.rollingClockOffsetsJson)`.
- `SecurePrefsStore.kt`: kept `AtomicReference` (DataStore `1.3.0`'s `CorruptionException` is `final` and does not preserve `ex.message` verbatim in `ReplaceFileCorruptionHandler`) and added `lastFailureReason.set(null)` at `readFrom()` entry.
- `SecurePrefsStore.kt`: replaced mutable public `ASSOCIATED_DATA` with `private val ASSOCIATED_DATA_BYTES` + defensive `associatedData()` copy.
- `SecurePrefsStore.kt`: mapped `AndroidKeysetManager.Builder().build()` `IOException` → `KeyStoreException`.
- `SecurePrefsStore.kt`: added `catch (_: ProviderException)` in `resetKeyset()` best-effort cleanup.

## Deferred / Disclosed Gaps

- **Phase 7 human closeout approval:** Approved by Product Owner / Release Manager for deferred release (no standalone Play rollout), acknowledging `gradle/libs.versions.toml` (`+2 -0`) and `app/build.gradle.kts` (`+1 -0`) for `tink-android:1.24.0`, the `3` pre-existing `ui/health/` lint errors, the `2` `SecurePrefsStore.kt` warnings, and open device/Play gates.
- Old `s020-head-protected-diff.json` (`--head` before pack upgrade `13d852c`) inspected an empty `git diff HEAD` diff; superseded by `s020-commit-protected-diff.json` (`--commit f17e52c`, `INSPECTED_FILES: 11`).
- Real-device/emulator `AndroidKeyStore` TEE/StrongBox + `AndroidKeysetManager` smoke (API 26 & API 36).
- R8 minification & Tink consumer keep-rules (`app/build.gradle.kts` still has `isMinifyEnabled = false` and debug signing config).
- `android:dataExtractionRules` for Android 12+ device-to-device transfer (`AndroidManifest.xml:24` already sets `android:allowBackup="false"`).

## Files Added / Modified (Step 020 Scope)

- `gradle/libs.versions.toml` (`+2` lines: `tink = "1.24.0"`, `tink-android`)
- `app/build.gradle.kts` (`+1` line: `implementation(libs.tink.android)`)
- `app/src/main/java/com/vghost/dairysathiapp/core/security/SecurePrefsStore.kt`
- `app/src/test/java/com/vghost/dairysathiapp/core/security/SecurePrefsStoreTest.kt`
- Zero Step 020 edits to `KeystoreCrypto.kt`, `PinSecurityPolicy.kt`, `RoomAppLockRepository`, or `AndroidManifest.xml`.
