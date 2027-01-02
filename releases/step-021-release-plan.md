# Release Plan — Step 021 `PinManager.kt`

- **Task / Step:** `STEP-021` (`SPEC-S021-PIN-MANAGER`)
- **Risk Track:** `High-Assurance` (`full`)
- **Release Model:** Google Play staged rollout (`halt-and-hotfix` — Play Console has no rollback button; never reuse a published `versionCode`)
- **Merge Evidence:** [releases/step-021-merge-evidence.md](step-021-merge-evidence.md) (Phase 7 fresh review `APPROVE`/`APPROVE`, Engineer approved)

| Attribute | Value |
|---|---|
| Runtime Blast Radius | **Low / dormant** (standalone `core/security/PinManager.kt`; no runtime callers wired yet; zero Room schema changes; zero manifest edits) |
| Feature Flag / Kill Switch | Not yet required while dormant; dedicated AppLock wiring step must ship behind a remote kill switch / safe fallback |
| Rollback / Halt Strategy | **Code revert** prior to release (`git revert`); if bundled into a future Play release, **halt staged rollout + ship hotfix with higher `versionCode`** |
| Pre-Play Gates Pending | Hardware/AVD `AndroidKeyStore` + Tink smoke (API 26 & 36), release signing config, R8 minification check, 16 KB `zipalign` check, `RoomAppLockRepository` consolidation/wiring step |

## Recommendation
> Do **not** cut a standalone Play Store release for Step 021. Bundle with Phase 04 completion (`Step 022`–`Step 024`) and the dedicated AppLock wiring step once hardware smoke, signing, R8, and 16 KB alignment gates are green.

## Post-Rollout Signals (When Wired in Future Step)
Track bounded privacy-safe counters only (never PINs, salts, hashes, or raw exception messages):
- `pin_verify_result{outcome}` (`UNLOCKED`, `WRONG_PIN`, `LOCKED_OUT`, `CORRUPT_STATE`)
- `pin_reset_result{outcome}` (`SUCCESS`, `REAUTH_REQUIRED`)
- Alert if `CORRUPT_STATE` rate spikes above baseline (possible Keystore/data-loss regression).

## Human Gate Sign-Off
- **Release Manager Approval:** Approved (user replied `1` on 2027-01-02; deferred Play rollout confirmed).
