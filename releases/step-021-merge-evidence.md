# Merge Evidence Packet — Step 021 `PinManager.kt`

- **Task / Step:** `STEP-021` (`SPEC-S021-PIN-MANAGER`)
- **Branch:** `feat/agriculture-knowledge-base`
- **Base HEAD:** `2b62d96`
- **Risk Track:** `High-Assurance` (`full`) — offline auth / PIN hashing, inactivity lock, escalating lockout, guarded reset
- **Date:** 2027-01-02

## Dual Verdicts (Independent Fresh Review — Author ≠ Approver)

| Gate | Reviewer | Subagent ID | Verdict |
|---|---|---|---|
| **Phase 3b Design Review (3×2 Goldfish)** | `egm-design`, `egm-zoom-out`, `egm-codebase-details`, `egm-comprehension`, `egm-inventive-catalyst`, `egm-synthesizer` | Wave 1–3 (`docs/reviews/step-021-design-review-3b.md`) | All 4 Blockers, 11 Majors, 9 Nits resolved |
| **Phase 7 Code Review** | `sdlc-review` (fresh zero-context) | `837afb02-e030-4f9c-96ce-0ac3a194473b` | **`APPROVE`** (0 Blocker, 0 Major, 3 Nit) |
| **Phase 7 Test-Diff Review** | `sdlc-review` (fresh zero-context) | `837afb02-e030-4f9c-96ce-0ac3a194473b` | **`APPROVE`** (0 Blocker, 0 Major) |

## Verification Receipts (`scripts/prove_run.py`)

| Check | Receipt Path | Exit Code | Notes |
|---|---|---|---|
| TDD RED (`PinManagerTest`) | `/data/user/0/ai.antigem/files/usr/tmp/s021-tdd-red.json` | `1` (expected) | `Unresolved reference 'PinManager'` before impl |
| TDD GREEN (`PinManagerTest` + `PhoneticAndFormatterTest`) | `/data/user/0/ai.antigem/files/usr/tmp/s021-tdd-green.json` | `0` | All targeted tests pass |
| Protected Diff (`--worktree`) | `/data/user/0/ai.antigem/files/usr/tmp/s021-protected-diff.json` | `0` | `CODE_PROTECTED_VERDICT: PASS`, `TEST_DIFF_VERDICT: PASS`, `MANIFEST_VERDICT: PASS` |
| Full Unit Tests (`:app:testDebugUnitTest --no-daemon`) | `/data/user/0/ai.antigem/files/usr/tmp/s021-full-test.json` | `0` | `BUILD SUCCESSFUL in 4m 4s` |
| Debug Build (`:app:assembleDebug --no-daemon`) | `/data/user/0/ai.antigem/files/usr/tmp/s021-assemble-debug.json` | `0` | Debug APK assembled |

## Scope & Blast Radius
- **New:** `app/src/main/java/com/vghost/dairysathiapp/core/security/PinManager.kt`
- **New:** `app/src/test/java/com/vghost/dairysathiapp/core/security/PinManagerTest.kt`
- **Modified:** `app/src/main/java/com/vghost/dairysathiapp/domain/rules/PinSecurityPolicy.kt` (line 42 dead-branch cleanup + legacy helper KDoc)
- **Modified:** `app/src/test/java/com/vghost/dairysathiapp/domain/PhoneticAndFormatterTest.kt` (added post-reset re-lock assertion)
- **Manifest / Lockfile / Room Schema Edits:** **None**
- **Runtime Blast Radius:** **Dormant / Low** — standalone `core/security/PinManager.kt` per PO Option A; existing `RoomAppLockRepository`, `MainActivity`, `AppLockViewModel`, and `SettingsViewModel` untouched until dedicated wiring step.

## Non-Blocking Nits Noted (Follow-Up)
1. `PinManagerTest.kt:10` — unused `kotlinx.coroutines.Job` import.
2. `PinManagerTest.kt:260` — tighten backward clock rollback assertion to `assertEquals(PinManager.MAX_LOCKOUT_MS, ...)`.
3. Optional extra tests for `PinNotConfigured`, `CancellationException` propagation, `init` `iterations < MIN_PBKDF2_ITERATIONS`, and `recordActivity()` under backward clock skew.

## Residual Risks (Documented in Spec §5)
1. **Forward wall-clock jump** can bypass wall-clock `pinLockoutUntilMs` (monotonic / server-offset hardening deferred to `rollingClockOffsetsJson` wiring).
2. **`SecurePrefsStore` corruption recovery** returns empty defaults (`PinNotConfigured` fail-open); follow-up wiring must treat unexpected recovery via `onSecurityEvent` as requiring Firebase re-auth / PIN re-enrollment.

## Human Gate Sign-Off
- **Engineer Approval (author ≠ approver):** Approved (user replied `1` after reviewing fresh reviewer `837afb02-e030-4f9c-96ce-0ac3a194473b` dual `APPROVE` verdicts on 2027-01-02).
