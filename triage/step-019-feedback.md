# Feedback Loop Intake — Step 019 (`feat/agriculture-knowledge-base`)

- **Owner:** `sdlc-sre` (Phase 9 Rung 1 read-only closeout) → `sdlc-triage` (Feedback Loop)
- **Human Gate:** On-call / Product owner re-prioritization before next `/sdlc-plan`
- **Source:** Phase 7 review (`subagent-c6b6965e-07b2-451b-82af-258670895dbd`), Phase 8 deferred release ([releases/step-019-release-plan.md](../releases/step-019-release-plan.md)), Merge Evidence ([releases/step-019-merge-evidence.md](../releases/step-019-merge-evidence.md)).
- **Live Rollout:** None (deferred — `KeystoreCrypto.kt` is dormant until Step 020 `SecurePrefsStore.kt` consumes it).

## Prioritized Backlog Candidates

| Priority | Item | Evidence / Location | Proposed Check |
|---|---|---|---|
| **P1 (Hygiene)** | Resolve 320-entry dirty tree before Step 020: `.agents` (246: `63 D`, `63 M`, `120 ??`, incl. deleted `.agent/skills`, `.agents/hooks.json`, `.agents/rules/chisle.md`, `.agents/chisle-hooks/*`), `docs` (31), `app` (11), `scripts` (6); confirm whether deletions were intentional pack-upgrade cleanup | `git status --porcelain=v1` on `feat/agriculture-knowledge-base` | Human-approved commit/branch split |
| **P1 (Hardware Smoke)** | Real-device/emulator `AndroidKeyStore` (TEE/StrongBox) round-trip, tamper rejection, and `UserNotAuthenticatedException` smoke on API 26 & API 36 | `releases/step-019-release-plan.md` | Instrumented test / AVD smoke |
| **P1 (Pre-Play)** | Replace debug signing config, enable R8 minification, and verify `zipalign -v -c -P 16 4` 16 KB alignment in CI | `app/build.gradle.kts:32,39` | CI release gate |
| **P2 (Step 021 Reminder)** | Verify `PinSecurityPolicy.kt:42` lockout-expiry reset behavior during **Step 021 (`PinManager.kt`)** (kept untouched in Step 019) | `domain/rules/PinSecurityPolicy.kt:42` | Unit test in Step 021 |
| **P2 (Lint — Unrelated)** | Fix 3 pre-existing `StateFlowValueCalledInComposition` lint errors causing `lintDebug` `exit=1` (`0` in `core/security/`) | `ui/health/MastitisAndEvpScreenTest.kt:131,154`, `ui/health/TreatmentQuarantineAndWithdrawalTest.kt:187` | Separate test-fix ticket |

## Observability Notes (for Step 020 / Phase 04 Consumers)

When live callers invoke `KeystoreCrypto`, emit privacy-safe structured counters only (never key bytes, IVs, ciphertexts, plaintexts, or raw exception messages):
- `keystore_op_error{alias, error_kind}` (`UserAuthRequired`, `KeyInvalidated`, `TamperedOrCorrupted`, `CryptoFailure`)
- `keystore_reset_count{alias}`

## Next Action

Product owner approves priority order → next recommended step: `/sdlc-plan Step 020 — SecurePrefsStore.kt (DataStore 1.3.0 + Google Tink 1.24.0)`.
