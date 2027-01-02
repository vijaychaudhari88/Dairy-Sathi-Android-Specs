# TICKET-STEP-021: Implement `PinManager.kt` (4-Digit Offline PIN + 15-Min Inactivity Lock)

> **Sanitization marker:** `UNTRUSTED-INPUT-SANITIZED` — Source is repo-local plan, PRD specs, and `triage/step-020-feedback.md`; no external untrusted markup was present.

| Field | Value |
|---|---|
| Ticket ID | `STEP-021` |
| Source | `docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md:L188-L192` (Phase 04, Step 021) |
| PRD Specs | `2.3`, `10.1`, `10.2` |
| Risk track | `High-Assurance` (`--track full` — offline auth/PIN security logic + lockout/reset policy) |
| Category / State | `enhancement` / `ready-for-design` (PO approved defaults on Q1–Q4) |
| Stage owner | `sdlc-triage` |
| Human scope owner | Product owner |
| Status | `approved (Phase 1 PO gate closed — Option A standalone PinManager, fix PinSecurityPolicy.kt:42, 12_000+ iter + ReauthVerifier, derive backoff from pinFailedAttempts)` |

## Requested Outcome

Implement `PinManager.kt` at `app/src/main/java/com/vghost/dairysathiapp/core/security/PinManager.kt` backed by Step 020's `SecurePrefsStore.kt`:
- Hash 4-digit offline PIN with `PBKDF2WithHmacSHA256` (10,000+ iterations, 16-byte `SecureRandom` salt); never store plaintext PIN.
- Constant-time byte comparison (`MessageDigest.isEqual`).
- `15 * 60 * 1000L` ms (15-min) inactivity lock evaluator (`shouldRequirePin(nowMs)`).
- Escalating backoff after 5 consecutive wrong attempts (`30s → 2m → 5m`).
- Full PIN disable/reset requiring active Firebase re-auth or device credential verification gate (never silently self-reset without proof).

> **Package path note:** Plan/PRD docs refer to `com.dairysathi.app`, but the actual repo namespace/applicationId is `com.vghost.dairysathiapp`.

## Verified Codebase Findings

### 1. Confirmed Bug in `PinSecurityPolicy.kt:42` (P1 Carryover from Steps 019 & 020)
- In `app/src/main/java/com/vghost/dairysathiapp/domain/rules/PinSecurityPolicy.kt:38-46`:
  ```kotlin
  if (lockoutUntilEpochMs != null && nowEpochMs < lockoutUntilEpochMs) {
      return PinAttemptDecision.LockedOut(lockoutUntilEpochMs)
  }
  val nextFailures = failedAttempts + 1
  return if (nextFailures >= MAX_ATTEMPTS && (lockoutUntilEpochMs == null || nowEpochMs < lockoutUntilEpochMs)) {
      PinAttemptDecision.LockedOut(nowEpochMs + LOCKOUT_DURATION_MS)
  } else {
      PinAttemptDecision.Allowed
  }
  ```
- Once a lockout **expires** (`nowEpochMs >= lockoutUntilEpochMs`), `(lockoutUntilEpochMs == null || nowEpochMs < lockoutUntilEpochMs)` evaluates to `false`, so `evaluateAttempt()` returns `PinAttemptDecision.Allowed` indefinitely instead of re-locking on subsequent failures or resetting.
- `LOCKOUT_DURATION_MS` is a flat `30_000L` instead of escalating `30s → 2m → 5m`.

### 2. Divergent PIN Hashing Implementations Today
- `domain/rules/PinSecurityPolicy.kt` (`DefaultPinSecurityPolicy`): `10_000` iterations, `saltHex.toByteArray(Charsets.UTF_8)`, hex digest, flat `30s` lockout.
- `data/repository/OnboardingAndAppLockRepositories.kt` (`RoomAppLockRepository`): `12_000` iterations, `Base64.getDecoder().decode(saltBase64)` (16-byte `SecureRandom` salt), Base64 digest, flat `30s` lockout, stored in Room `user_preferences`.

### 3. Existing Callers of `RoomAppLockRepository`
- Production: `MainActivity.kt`, `ui/applock/AppLockViewModel.kt`, `ui/settings/SettingsViewModel.kt`.
- Tests: `DisplayCacheAndSyncTest.kt`, `Phase4FixTest.kt`, `OnboardingAndAppLockTest.kt`, `ProfileHomeAndSettingsTest.kt`.

## Scope and Non-Goals

**In scope (pending PO decision on Q1–Q3):**
- `app/src/main/java/com/vghost/dairysathiapp/core/security/PinManager.kt` backed by `SecurePrefsStore` (`pinHash`, `pinSalt`, `pinFailedAttempts`, `pinLockoutUntilMs`, `lastActiveEpochMs`).
- Resolve `PinSecurityPolicy.kt:42` lockout-expiry reset bug + verify via unit tests (pending Q2).
- Escalating lockout backoff after 5 consecutive wrong attempts (`30s → 2m → 5m`).
- Full PIN disable/reset API accepting an explicit re-auth/device-credential verification contract (pending Q3).
- JVM/Robolectric unit tests covering: salt uniqueness, constant-time match, `14m59s` unlocked vs `15m01s` locked, 5-failure escalating lockout timer (`30s → 2m → 5m`), lockout-expiry reset, and guarded reset/disable.

**Out of scope / non-goals:**
- No edits to `gradle/libs.versions.toml`, `app/build.gradle.kts`, `AndroidManifest.xml`, or CI workflows.
- No implementation of Step 022 (`BiometricByokVault.kt`), Step 023 (`BackupCipher.kt`), or Step 024 (`DeviceIdentityProvider.kt` / `ActionProtectionPolicy.kt`).
- No v1.1 Role-Scoped Helper PIN (planned for v1.1 per PRD `10.1`).
- No unrelated lint cleanup (`s020-final-lint.json` pre-existing `ui/health/` errors).

## Acceptance Criteria

- [ ] 4-digit PIN hashed with `PBKDF2WithHmacSHA256` (`>= 10_000` iterations, unique 16-byte `SecureRandom` salt); never stored or logged in plaintext.
- [ ] Verification uses constant-time byte comparison (`MessageDigest.isEqual`).
- [ ] Inactivity lock evaluator (`shouldRequirePin(nowMs)`): `14m59s` (`899_000ms`) returns unlocked (`false`); `15m01s` (`901_000ms`) returns locked (`true`); exact `15m00s` boundary defined in Phase 3 design.
- [ ] 5 consecutive wrong attempts trigger escalating lockout backoff (`30s → 2m → 5m`); successful unlock clears failed attempts and lockout state.
- [ ] Lockout-expiry behavior verified (no permanent `Allowed` bypass after first lockout expires).
- [ ] PIN disable/reset refuses without active Firebase re-auth or device credential proof.
- [ ] Unit/Robolectric tests pass via `--no-daemon`.

## Dependencies and Constraints

- **Depends on:** Step 020 (`core/security/SecurePrefsStore.kt` — completed).
- **Downstream consumers:** Auth / AppLock / Backup / Step 024 / Phase 17+.
- **Zero new dependencies / zero protected manifest edits** expected.
- **On-device Gradle:** Single-process only (`--no-daemon`).

## Open Questions for Product Owner Approval

1. **Integration boundary with `RoomAppLockRepository`:**
   - **Option A (Recommended — matches Step 020 pattern):** Build `PinManager.kt` backed by `SecurePrefsStore` as a standalone `core/security/` component (leaving `MainActivity` / `RoomAppLockRepository` / `AppLockViewModel` / `SettingsViewModel` untouched for a dedicated wiring step, reducing blast radius).
   - **Option B:** Wire `PinManager.kt` into `RoomAppLockRepository` / `AppLockViewModel` / `MainActivity` inside Step 021 (larger diff, touches 4 existing test suites).
2. **`PinSecurityPolicy.kt:42` fix:** Confirm whether Step 021 should **fix** the lockout-expiry bug in `domain/rules/PinSecurityPolicy.kt:42` (plus its unit test in `PhoneticAndFormatterTest.kt`) or only document & handle it inside `PinManager.kt`.
3. **PBKDF2 iteration count & reset contract:** Confirm using **`12_000`+ iterations** (matches `RoomAppLockRepository` and exceeds Step 021's `10_000+` floor) with a `ReauthVerifier` / boolean-token interface for PIN disable/reset (Firebase Auth isn't wired yet in Phase 04).
4. **Escalation tier persistence:** Notice `SecurePrefsData` currently has `pinFailedAttempts` and `pinLockoutUntilMs` (no separate `pinLockoutTier` field). Should escalating backoff (`30s → 2m → 5m`) derive from `pinFailedAttempts` (e.g., `5` → `30s`, `6..9`/`10` → `2m`, `11+`/`15+` → `5m` without changing `SecurePrefsData` schema), to be specified cleanly in Phase 3?

## Triage Readiness

| Check | Result | Notes |
|---|---|---|
| Problem and outcome clear | `yes` | Grounded in Step 021, PRD `2.3`/`10.1`/`10.2`, and `triage/step-020-feedback.md`. |
| Acceptance criteria testable | `yes` | Salt uniqueness, constant-time match, 14m59s/15m01s, escalating lockout, guarded reset. |
| Risk track assigned | `yes` | `full` / High-Assurance. |
| Dependencies & gaps identified | `yes` | `PinSecurityPolicy.kt:42` bug confirmed; `SecurePrefsData` schema noted. |
| Ready for Product Owner approval | `yes` | Awaiting answers on Q1–Q4 before Phase 3 (`sdlc-architect`). |
