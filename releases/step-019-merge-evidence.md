# Merge Evidence Packet — Step 019 (`KeystoreCrypto.kt`)

- **Ticket:** `STEP-019` ([triage/step-019-keystore-crypto.md](../triage/step-019-keystore-crypto.md))
- **Spec:** `SPEC-S019-KEYSTORE` ([docs/designs/step-019-keystore-crypto.md](../docs/designs/step-019-keystore-crypto.md))
- **Plan:** [plans/step-019-keystore-crypto.md](../plans/step-019-keystore-crypto.md)
- **Risk Track:** `High-Assurance` (`full`)
- **Author:** `antigravity:sdlc-coding`
- **Fresh-Context Reviewers:**
  - Phase 3b Design Review: [docs/reviews/step-019-design-review-3b.md](../docs/reviews/step-019-design-review-3b.md) (`5c17ccea-7547-4eca-8ef6-b659008999ad`, `PASS_WITH_CHANGES` → all 10 findings resolved)
  - Phase 7 Code & Test-Diff Review: `subagent-c6b6965e-07b2-451b-82af-258670895dbd`

## Three Landing Questions

1. **Did the tests pass on this commit?**
   - **No standalone commit yet** — `KeystoreCrypto.kt` and `KeystoreCryptoTest.kt` sit in the uncommitted working tree on top of `d3b3a46`. On this working tree, `KeystoreCryptoTest` passed **`13/13`** (`0` skipped, `0` failures, `0` errors; `s019-polish-test.json`) and `lintDebug` passed with **`0` `NewApi`/`InlinedApi`/`core/security/` findings** (`s019-polish-lint.json`).
2. **Is a serious finding, a hold or a rejected approval open?**
   - **No `BLOCKER`/`MAJOR` code findings open.** Three operational items remain open before Step 020 / Play launch: (a) `320`-entry dirty working tree awaiting user decision, (b) explicit yes/no confirmation on Q#7 (`requireUnlockedDevice = false` on `ALIAS_SESSION_STORE` / `ALIAS_SQLCIPHER_PASSPHRASE` for `02:00 AM` `WorkManager` jobs), and (c) deferred real-device `AndroidKeyStore` TEE/StrongBox smoke on API 26 & API 36.
3. **Did a change that can't be undone get its second look?**
   - Step 019 itself is **reversible** (`KeystoreCrypto.kt` is dormant with zero runtime callers or Room migrations; removal restores prior behavior). It received two independent zero-context reviews (`5c17ccea` at Phase 3b and `c6b6965e` at Phase 7) plus Engineer approval in chat.

## Verdicts

| Review Axis | Verdict | Counts |
| :--- | :--- | :--- |
| **Code Verdict** | **`PASS_WITH_NOTES`** | `0 BLOCKER`, `0 MAJOR`, `3 MINOR` *(all 3 addressed in polish pass)* |
| **Test-Diff Verdict** | **`PASS_WITH_NOTES`** | `0 BLOCKER`, `0 MAJOR`, `2 MINOR` *(missing-alias `DECRYPT_MODE` test added; env-only RED & hardware smoke remain disclosed)* |

## Verification Receipts

| Check | Command | Exit | Result | Receipt |
| :--- | :--- | :---: | :--- | :--- |
| TDD RED (disclosed) | `./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.KeystoreCryptoTest" --no-daemon` | `1` | Env failure (`JAVA_HOME` unset prior to `adev`; NOT a compile/assertion RED) | `/data/user/0/ai.antigem/files/usr/tmp/s019-tdd-red.json` |
| Initial TDD GREEN | `adev ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.KeystoreCryptoTest" --no-daemon` | `0` | `tests="9" skipped="0" failures="0" errors="0"` | `/data/user/0/ai.antigem/files/usr/tmp/s019-tdd-green.json` |
| Debug APK build | `adev ./gradlew :app:assembleDebug --no-daemon` | `0` | `BUILD SUCCESSFUL in 2m 49s` (`app-debug.apk`, `17.1M`) | `/data/user/0/ai.antigem/files/usr/tmp/s019-build.json` |
| Polish unit tests (post `NewApi` fix) | `adev ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.KeystoreCryptoTest" --no-daemon` | `0` | `tests="13" skipped="0" failures="0" errors="0"` | `/data/user/0/ai.antigem/files/usr/tmp/s019-polish-test.json` |
| Android Lint (post `NewApi` fix) | `adev ./gradlew :app:lintDebug --no-daemon` | `0` | `TOTAL_ISSUES=86`, **`0` `NewApi`/`InlinedApi`/`core/security/` findings** (down from `90` total / `2 NewApi` + `2 InlinedApi`) | `/data/user/0/ai.antigem/files/usr/tmp/s019-polish-lint.json` |
| Final unit tests (post `sdkIntProvider` cleanup) | `adev ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.KeystoreCryptoTest" --no-daemon` | `0` | `tests="13" skipped="0" failures="0" errors="0"` | `/data/user/0/ai.antigem/files/usr/tmp/s019-final-test.json` |
| Final Android Lint (post `sdkIntProvider` cleanup) | `adev ./gradlew :app:lintDebug --no-daemon` | `1` | `TOTAL_ISSUES=86` (`3` pre-existing unrelated errors, `83` warnings), **`0` `NewApi`/`InlinedApi`/`core/security/` findings** | `/data/user/0/ai.antigem/files/usr/tmp/s019-final-lint.json` |
| Protected-diff check | `python3 scripts/check_protected_diff.py` | `0` | `CODE_PROTECTED/TEST_DIFF/MANIFEST: PASS` on **staged diff only** (`WARN: 320 unstaged/untracked path(s) not inspected`) | `/data/user/0/ai.antigem/files/usr/tmp/s019-protected-diff.json` |

## Polish Pass Changes Applied

- `KeystoreCrypto.kt`: narrowed `catch (_: Throwable)` → `catch (_: Exception)` in `deleteKey` / `hasKey`; rejected negative `userAuthValiditySeconds`; removed unused `sdkIntProvider` param from `KeystoreCrypto`; documented non-atomic `resetKey()` delete-then-create; mapped `IllegalArgumentException` → `CryptoFailure`; added inline `Build.VERSION.SDK_INT >= ...` guards fixing `2 Error NewApi` + `2 Warning InlinedApi`.
- `KeystoreCryptoTest.kt`: added 4 tests (missing-alias `DECRYPT_MODE`, `KeyPermanentlyInvalidatedException` in `encrypt()`, negative `userAuthValiditySeconds`, non-atomic `resetKey()` create failure).

## Deferred / Disclosed Gaps

- Real hardware `AndroidKeyStore` (TEE/StrongBox) round-trip on API 26 & API 36 device/emulator.
- Earlier `s019-tdd-red.json` (`exit=1`) was a `JAVA_HOME` environment failure, not a test/compile RED.
- `check_protected_diff.py` inspected staged diff only (`320` unstaged/untracked entries not inspected).

## Files Added / Modified (Step 019 Scope)

- `app/src/main/java/com/vghost/dairysathiapp/core/security/KeystoreCrypto.kt`
- `app/src/test/java/com/vghost/dairysathiapp/core/security/KeystoreCryptoTest.kt`
- Zero Step 019 edits to `app/build.gradle.kts`, `gradle/libs.versions.toml`, `settings.gradle.kts`, `AndroidManifest.xml`, `AppModule.kt`, or `PinSecurityPolicy.kt`.
