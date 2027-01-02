# Feedback Loop Intake — Step 021 (`feat/agriculture-knowledge-base`)

- **Owner:** `sdlc-sre` (Phase 9 Rung 1 read-only closeout) → `sdlc-triage` (Feedback Loop)
- **Human Gate:** On-call / Product owner re-prioritization before next `/sdlc-plan`
- **Source:** Phase 7 fresh review (`837afb02-e030-4f9c-96ce-0ac3a194473b`), Phase 8 deferred release ([releases/step-021-release-plan.md](../releases/step-021-release-plan.md)), Merge Evidence ([releases/step-021-merge-evidence.md](../releases/step-021-merge-evidence.md)).
- **Live Rollout:** None (deferred — `PinManager.kt` is dormant until the dedicated AppLock wiring step connects `MainActivity` / `AppLockViewModel` / `SettingsViewModel`).

## Prioritized Backlog Candidates

| Priority | Item | Evidence / Location | Proposed Check |
|---|---|---|---|
| **P1 (Next Feature)** | Proceed to **Step 022 (`BiometricByokVault.kt`)** (Phase 04 security stack) | `docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md:194` | `/sdlc` Start Mode |
| **P1 (AppLock Wiring)** | Consolidate `RoomAppLockRepository` & `DefaultPinSecurityPolicy` onto canonical `PinManager.kt`, emit recovery sentinel on unexpected `SecurePrefsStore` reset, and add kill switch | `docs/designs/step-021-pin-manager.md` §1 & §5 | Dedicated wiring step |
| **P1 (Clock Hardening)** | Harden wall-clock `pinLockoutUntilMs` against forward clock jumps once `DualTimestampProvider` / `rollingClockOffsetsJson` persistence is wired | `docs/designs/step-021-pin-manager.md` §5 | Follow-up security test |
| **P2 (Phase 7 Nits)** | Remove unused `kotlinx.coroutines.Job` import (`PinManagerTest.kt:10`), tighten rollback assertion to `assertEquals(PinManager.MAX_LOCKOUT_MS, ...)` (`PinManagerTest.kt:260`), add extra tests for `PinNotConfigured`, `CancellationException`, invalid `iterations`, and `recordActivity()` under clock rollback | `releases/step-021-merge-evidence.md` | Quick test cleanup |
| **P2 (Pre-Play — Carryover)** | Hardware/AVD `AndroidKeyStore` + Tink smoke (API 26 & 36), release signing, R8 check, and 16 KB `zipalign` | `triage/step-020-feedback.md` | CI release gate |

## Observability Contract (Privacy-Safe Counters — When Wired)

Emit bounded counters only (never PINs, salts, hashes, device IDs, or raw exception messages):
- `pin_verify_result{outcome}` (`UNLOCKED`, `WRONG_PIN`, `LOCKED_OUT`, `CORRUPT_STATE`)
- `pin_reset_result{outcome}` (`SUCCESS`, `REAUTH_REQUIRED`)

## Next Action

Product owner approves priority order → next recommended step: `/sdlc-plan Step 022 — BiometricByokVault.kt`.
