# Phase 3b Design Review — Step 021 `PinManager.kt` (`SPEC-S021-PIN-MANAGER`)

- **Target:** [docs/designs/step-021-pin-manager.md](../designs/step-021-pin-manager.md)
- **Track:** `High-Assurance` (`full`)
- **Date:** 2027-01-02
- **Review Waves:** 3 waves × max 2 parallel fresh-context Goldfish subagents (zero author rationale)

## Reviewer Roster & Verdicts

| Wave | Reviewer | Subagent ID | Verdict |
|---|---|---|---|
| Wave 1 | `egm-design` | `facf1648-5031-49b0-b7b0-cb753a21d52f` | `BLOCK` |
| Wave 1 | `egm-zoom-out` | `04d26f6e-1b66-48c6-a721-378689d8322c` | `PASS_WITH_CHANGES` |
| Wave 2 | `egm-codebase-details` | `3c069f79-6bd0-4698-9e8f-14a47ad12a5d` | `PASS_WITH_CHANGES` |
| Wave 2 | `egm-comprehension` | `48df6902-fce6-40df-86d1-fd503227fc4d` | `BLOCK` |
| Wave 3 | `egm-inventive-catalyst` | `fbcb8405-52e0-4d02-ba41-cd6baecc6f04` | `PASS_WITH_CHANGES` (3 Major, 2 Nit) |
| Wave 3 | `egm-synthesizer` | `2f27e932-eddd-4dcb-97fd-166d82181fff` | Synthesized deduplicated matrix |

## Summary Counts (Pre-Revision)

| Severity | Count | Status After Revision |
|---|---|---|
| Blocker | 4 (`B1`–`B4`) | **All 4 resolved** in revised `docs/designs/step-021-pin-manager.md` |
| Major | 11 (`M1`–`M11`) | **All 11 resolved** (residual risks explicitly documented) |
| Nit | 9 (`N1`–`N9`) | **All 9 resolved** |

## Resolution Log

| ID | Finding | Resolution Applied in `docs/designs/step-021-pin-manager.md` |
|---|---|---|
| **B1** | Non-atomic read-hash-write TOCTOU race across `verifyPin` / `setPin` / `disablePin` / `resetPin` | Serialized state transitions via internal `Mutex` + single-lambda `securePrefsStore.update { ... }`; `ReauthVerifier.verifyReauth()` runs outside the lock and preconditions are re-verified inside `Mutex`. |
| **B2** | Contradictory / no-op `PinSecurityPolicy.kt:42` "fix" | Reframed §4 honestly as **dead-branch cleanup + KDoc contract clarification** preserving `PhoneticAndFormatterTest.kt:47-48`; declared `PinManager` the authoritative `30s → 2m → 5m` state machine. |
| **B3** | Unedited draft prose in `setPin` | Replaced with normative `suspend fun setPin(pin: String): PinSetResult` (`Success`, `InvalidPinFormat`, `AlreadyConfigured`). |
| **B4** | Unresolved draft prose & missing lockout/inactivity guard in `recordActivity` | Replaced with strict guard: updates `lastActiveEpochMs` only when `hasCompletePin && !isLockedOut && !isInactive` inside `Mutex` + `update`. |
| **M1** | Three divergent PIN implementations without consolidation roadmap | Added consolidation/deprecation note in §1 naming `DefaultPinSecurityPolicy`, `RoomAppLockRepository`, and canonical `PinManager`. |
| **M2** | `setPin` overwrites existing PIN & clears lockout without re-auth | `setPin` is first-time setup only; returns `PinSetResult.AlreadyConfigured` if either `pinHash` or `pinSalt` is present. |
| **M3 / M11** | Public `nowMs` param leaks clock override & signature inconsistency | Removed `nowMs` from all public methods; `clockMs: () -> Long` exists solely on `internal constructor`. Clamped returned `remainingMs` to `MAX_LOCKOUT_MS` (`300_000L`) and documented wall-clock rollback risk. |
| **M4** | `SecurePrefsStore` corruption recovery fails open (`PinNotConfigured`) | Explicitly documented residual risk & future re-auth sentinel contract in §5. |
| **M5 / M6 / N2** | Partial state (`pinHash` XOR `pinSalt`) & corrupt Base64 / invalid byte lengths | Added `PinVerifyResult.CorruptState`; validates `saltBytes.size == 16` and `expectedHashBytes.size == 32`; fails closed in `shouldRequirePin()` and does NOT increment `pinFailedAttempts`. |
| **M7** | Underspecified `ReauthVerifier` semantics & exception handling | Propagates `CancellationException`, fails closed (`ReauthRequired`) on other exceptions, re-checks preconditions inside `Mutex` after suspending call. |
| **M8 / N4** | Overstated memory hygiene (`String` immutability & digest byte zeroing) | Clarified `String` immutability trade-off; explicitly zeroes `chars`, `PBEKeySpec.clearPassword()`, `actualBytes`, and `expectedBytes` in `finally`. |
| **M9** | Brute-force threat wording & escalation rationale | Separated interactive UI cooldown (~34.7 days worst case at 5m/attempt) from offline extraction protection (Tink AES-256-GCM + Android Keystore). |
| **M10** | Undefined/unlinked terms & references | Added explicit glossary/links header and full repo-relative paths (`PhoneticAndFormatterTest.kt`, `SecurePrefsStore.kt`). |
| **N1** | CPU-bound PBKDF2 dispatcher | Injected `defaultDispatcher: CoroutineDispatcher = Dispatchers.Default` and wrapped PBKDF2 in `withContext(defaultDispatcher)`. |
| **N3** | `pinFailedAttempts` negative/overflow clamping | Clamped `coerceAtLeast(0)` with saturating increment. |
| **N5** | ASCII `'0'..'9'` vs `Char.isDigit()` | Documented intentional rejection of non-ASCII/localized digits. |
| **N6** | Missing constant declarations | Added explicit constants table in §2. |
| **N7** | `java.util.Base64` API level note | Noted `minSdk = 26` compatibility. |
| **N8** | Constant-time unit test wording | Clarified unit test checks digest equality and code-path usage of `MessageDigest.isEqual`. |
| **N9** | Test plan gaps | Added concurrency race, `recordActivity` guards, `setPin` already-configured rejection, corrupt Base64/length, partial state, `resetPin` short-circuit, and clock rollback cases. |

## Post-Revision Numeric Drift Check
- `PBKDF2WithHmacSHA256` iterations: `12_000` (min floor `10_000`). Matches Step 021 (`10,000+`) and `RoomAppLockRepository` (`12_000`).
- Salt: `16` bytes (`128` bits); derived key: `256` bits (`32` bytes).
- Inactivity timeout: `15 * 60 * 1000L` = `900_000L` ms (`14m59s` = `899_000L` ms, `15m01s` = `901_000L` ms).
- Escalating lockout: `5` → `30_000L` ms (`30s`), `6` → `120_000L` ms (`2m`), `7+` → `300_000L` ms (`5m`).
- `max_ci_retry_rounds`: `2`.

## Recommendation
Ready for Tech Lead sign-off to exit Phase 3b into Phase 4 (`/sdlc-decompose`).
