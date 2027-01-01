# Feedback Loop Intake — Step 020 (`feat/agriculture-knowledge-base`)

- **Owner:** `sdlc-sre` (Phase 9 Rung 1 read-only closeout) → `sdlc-triage` (Feedback Loop)
- **Human Gate:** On-call / Product owner re-prioritization before next `/sdlc-plan`
- **Source:** Phase 7 fresh review (`b0203d76-277f-4dd9-82ed-386feb7df361`), Phase 8 deferred release ([releases/step-020-release-plan.md](../releases/step-020-release-plan.md)), Merge Evidence ([releases/step-020-merge-evidence.md](../releases/step-020-merge-evidence.md)).
- **Live Rollout:** None (deferred — `SecurePrefsStore.kt` is dormant until Step 021 `PinManager.kt` and `DualTimestampProvider` wire callers).

## Prioritized Backlog Candidates

| Priority | Item | Evidence / Location | Proposed Check |
|---|---|---|---|
| **P1 (Hardware Smoke)** | Real-device/emulator `AndroidKeyStore` + Tink `AndroidKeysetManager` round-trip, tamper recovery, and key-loss reset smoke on API 26 & API 36 | `releases/step-020-release-plan.md` | Instrumented test / AVD smoke |
| **P1 (Pre-Play)** | Replace debug signing config, enable R8 minification (+ verify Tink consumer keep rules), and run `zipalign -v -c -P 16 4` 16 KB alignment in CI | `app/build.gradle.kts:32,39` | CI release gate |
| **P1 (Step 021 Input)** | Verify `PinSecurityPolicy.kt:42` lockout-expiry reset behavior during **Step 021 (`PinManager.kt`)** (carried forward from Step 019) and wire `SecurePrefsStore` | `domain/rules/PinSecurityPolicy.kt:42` | Unit test in Step 021 |
| **P2 (Build Hygiene)** | Declare `dependsOn("assembleRelease")` on `verifyApkSizeBudget` so combined Gradle invocations never run it early | `app/build.gradle.kts` | Gradle task wiring |
| **P2 (Follow-up Wiring)** | Wire `DualTimestampProvider` persistence hook (`rolling_clock_offsets_json`) to `SecurePrefsStore` | `core/common/DualTimestamp.kt:61` | Dedicated step |
| **P2 (Backup Rules)** | Add explicit Android 12+ `android:dataExtractionRules` alongside existing `android:allowBackup="false"` | `AndroidManifest.xml:24` | Separate manifest PR |
| **P2 (Lint — Minor)** | Address `UseKtx` style warning (`L109`) and optionally suppress `ApplySharedPref` (`L112`, intentional sync `.commit()`) in `SecurePrefsStore.kt`; fix 3 pre-existing `ui/health/` `StateFlowValueCalledInComposition` errors | `s020-final-lint.json` (`TOTAL=88`, `3` errors, `85` warnings) | Separate lint-cleanup PR |

## Observability Notes (Privacy-Safe Telemetry Contract)

When live callers invoke `SecurePrefsStore`, emit bounded counters only (never key bytes, IVs, ciphertexts, plaintexts, PIN hashes/salts, device IDs, or raw exception messages):
- `secure_prefs_error{reason}` (`KEYSTORE_ERROR`, `DECRYPT_FAILED`, `CORRUPT_PAYLOAD`)
- `secure_prefs_recovery{reason}` (`RECOVERY_RESET`)

## Next Action

Product owner approves priority order → next recommended step: `/sdlc-plan Step 021 — PinManager.kt`.
