# Step 021 `PinManager.kt` Implementation Plan

> **For agentic workers:** Use `executing-plans` (Phase 5 `sdlc-coding`) to implement this plan task-by-task with failing-first TDD (`RED → GREEN`) and `scripts/prove_run.py` receipts.

**Goal:** Implement `PinManager.kt` — offline 4-digit PIN manager backed by Step 020's `SecurePrefsStore` with `PBKDF2WithHmacSHA256` (`12_000` iter, 16-byte salt), constant-time comparison, 15-minute inactivity lock, escalating lockout (`30s → 2m → 5m`), guarded `ReauthVerifier` disable/reset, plus dead-branch cleanup and KDoc clarification in `PinSecurityPolicy.kt:42`.

**Architecture:** `@Singleton class PinManager` in `com.vghost.dairysathiapp.core.security` serializes all state transitions via an internal `Mutex` and atomic `SecurePrefsStore.update { ... }`. PBKDF2 hashing runs on an injectable `CoroutineDispatcher` (`Dispatchers.Default`), clearing local `CharArray`/`ByteArray` buffers and `PBEKeySpec.clearPassword()` in `finally`. Existing `RoomAppLockRepository` and UI callers stay untouched (deferred wiring step per PO Option A).

**Tech Stack:** Kotlin `2.4.21`, Jetpack DataStore `1.3.0` + Tink `1.24.0` (via existing `SecurePrefsStore`), `kotlinx.coroutines`, Android SDK (`minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, JDK 21), Hilt `@Inject`/`@Singleton`, Robolectric `4.18.1`, JUnit `4.13.2`.

**Spec:** [docs/designs/step-021-pin-manager.md](../designs/step-021-pin-manager.md) (`SPEC-S021-PIN-MANAGER`, revised after Phase 3b 3×2 Goldfish review [docs/reviews/step-021-design-review-3b.md](../reviews/step-021-design-review-3b.md)).
**Ticket:** [triage/step-021-pin-manager.md](../triage/step-021-pin-manager.md).

## Global Constraints

- Package MUST be `com.vghost.dairysathiapp.core.security` (NOT `com.dairysathi.app`).
- Zero manifest edits, zero new dependencies, zero `SecurePrefsData` schema changes.
- No wiring into `MainActivity`, `RoomAppLockRepository`, `AppLockViewModel`, or `SettingsViewModel`.
- `PIN_LENGTH = 4`, ASCII digits `'0'..'9'` only; `KDF_ALGORITHM = "PBKDF2WithHmacSHA256"`; `MIN_PBKDF2_ITERATIONS = 10_000`; `DEFAULT_PBKDF2_ITERATIONS = 12_000`; `SALT_LENGTH_BYTES = 16`; `DERIVED_KEY_LENGTH_BYTES = 32`.
- `INACTIVITY_TIMEOUT_MS = 15 * 60 * 1000L` (`900_000L`); `MAX_FAILED_ATTEMPTS = 5`; `LOCKOUT_TIER_1_MS = 30_000L`; `LOCKOUT_TIER_2_MS = 120_000L`; `MAX_LOCKOUT_MS = 300_000L`.
- No public `nowMs` override params; `clockMs: () -> Long` lives only on the `internal` constructor.
- Serialize state transitions with `Mutex` + single-lambda `securePrefsStore.update { ... }`; run `ReauthVerifier.verifyReauth()` outside `Mutex` and propagate `CancellationException`.
- Single-process Gradle only (`--no-daemon`); receipts in `$TMPDIR`.

## Review Focus

1. Concurrent `verifyPin` calls racing on `readSnapshot()` → pinned by concurrent coroutine lockout test asserting zero lost updates.
2. `setPin` overwriting an existing PIN or clearing lockout without `ReauthVerifier` → pinned by `AlreadyConfigured` rejection test.
3. Stray `recordActivity()` resetting idle timer while locked out or already inactive → pinned by locked-out/inactive no-op tests.
4. Partial state (`pinHash` XOR `pinSalt`) or corrupt Base64 / invalid byte lengths failing open or incrementing attempts → pinned by `CorruptState` + fail-closed `shouldRequirePin()` tests.
5. Backward clock rollback during active lockout showing unbounded `remainingMs` → pinned by `remainingMs <= MAX_LOCKOUT_MS` assertion.

---

## File Structure

- **Create:** `app/src/test/java/com/vghost/dairysathiapp/core/security/PinManagerTest.kt`
- **Create:** `app/src/main/java/com/vghost/dairysathiapp/core/security/PinManager.kt`
- **Modify:** `app/src/main/java/com/vghost/dairysathiapp/domain/rules/PinSecurityPolicy.kt` (line 42 dead-branch cleanup + KDoc)
- **Modify:** `app/src/test/java/com/vghost/dairysathiapp/domain/PhoneticAndFormatterTest.kt` (verify post-reset lockout case alongside existing cooldown-expiry test)

---

### Task 1: Failing-First Unit Test Suite (`PinManagerTest.kt`)

**Files:**
- Create: `app/src/test/java/com/vghost/dairysathiapp/core/security/PinManagerTest.kt` (`@RunWith(RobolectricTestRunner::class)`)

- [ ] **Step 1: Write all 11 test cases from `SPEC-S021-PIN-MANAGER` §6:**
  1. Salt uniqueness (same PIN set/reset twice → different `pinSalt` and `pinHash`).
  2. Valid PIN (`Unlocked`) and wrong PIN (`WrongPin(4)`).
  3. Invalid format (`"123"`, `"12345"`, `"abcd"`, `""`, `"१२३४"`) → `InvalidPinFormat`, attempts unchanged.
  4. `setPin` first-time only (second call → `AlreadyConfigured`, preserves existing PIN & lockout).
  5. Inactivity lock boundary (`14m59s` → `false`, `15m00s` → `true`, `15m01s` → `true`, backward clock skew → `true`, missing `lastActiveEpochMs` → `true`, unconfigured → `false`).
  6. `recordActivity` guards (advances when active; no-op when locked out, inactive, or unconfigured).
  7. 5-failure escalating lockout (`30s → 2m → 5m`, active cooldown does not increment attempts, unlock resets counters).
  8. Concurrent `verifyPin` serialization (no lost updates under concurrent wrong attempts).
  9. Backward clock rollback during active lockout (`remainingMs <= MAX_LOCKOUT_MS`).
  10. Corrupt Base64, invalid lengths (8-byte salt / 16-byte hash), and partial state (`pinHash` XOR `pinSalt`) → `CorruptState`, attempts unchanged, `shouldRequirePin() == true`.
  11. Guarded `disablePin` / `resetPin` (`false` / throwing → `ReauthRequired` with no mutation; invalid `newPin` in `resetPin` → `InvalidPinFormat` without calling `reauthVerifier`; `true` succeeds and rotates salt/clears lockout or disables cleanly).

- [ ] **Step 2: Run targeted test to prove RED**
  - `python3 scripts/prove_run.py --receipt "$TMPDIR/s021-tdd-red.json" -- ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.PinManagerTest" --no-daemon`
  - Expected: **non-zero exit** (missing `PinManager`).

---

### Task 2: Implement `PinManager.kt` & Cleanup `PinSecurityPolicy.kt:42`

**Files:**
- Create: `app/src/main/java/com/vghost/dairysathiapp/core/security/PinManager.kt`
- Modify: `app/src/main/java/com/vghost/dairysathiapp/domain/rules/PinSecurityPolicy.kt`
- Modify: `app/src/test/java/com/vghost/dairysathiapp/domain/PhoneticAndFormatterTest.kt`

- [ ] **Step 1: Create `PinManager.kt`** matching `SPEC-S021-PIN-MANAGER` §§2–5 verbatim:
  - Sealed interfaces: `PinSetResult`, `PinVerifyResult`, `PinResetResult`, plus `fun interface ReauthVerifier`.
  - `@Singleton class PinManager` with `@Inject constructor(securePrefsStore: SecurePrefsStore)` and `internal constructor(..., clockMs, secureRandom, defaultDispatcher, iterations)`.
  - `Mutex` + `securePrefsStore.update { ... }` serialization, `withContext(defaultDispatcher)` for PBKDF2, zeroing `chars`, `PBEKeySpec.clearPassword()`, `actualBytes`, `expectedBytes` in `finally`.
  - Exact methods: `isPinConfigured()`, `setPin(pin)`, `verifyPin(pin)`, `recordActivity()`, `shouldRequirePin()`, `disablePin(reauthVerifier)`, `resetPin(newPin, reauthVerifier)`.
  - `invokeReauthSafely`: propagates `CancellationException`, catches other exceptions → `false`.

- [ ] **Step 2: Clean up `PinSecurityPolicy.kt:42` and add KDoc**
  - Replace `nextFailures >= MAX_ATTEMPTS && (lockoutUntilEpochMs == null || nowEpochMs < lockoutUntilEpochMs)` with `lockoutUntilEpochMs == null && nextFailures >= MAX_ATTEMPTS`.
  - Add KDoc stating `evaluateAttempt` is a legacy stateless helper whose expired-cooldown boundary returns `Allowed` (callers must reset on success or re-lock on failure; `PinManager.verifyPin()` is the authoritative escalating state machine).
  - Add post-reset lockout assertion in `PhoneticAndFormatterTest.kt`.

- [ ] **Step 3: Run targeted tests to prove GREEN**
  - `python3 scripts/prove_run.py --receipt "$TMPDIR/s021-tdd-green.json" -- ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.PinManagerTest" --tests "com.vghost.dairysathiapp.domain.PhoneticAndFormatterTest" --no-daemon`
  - Expected: **exit 0**, all tests pass.

---

### Task 3: Phase 6 Verification & Receipts

- [ ] **Step 1:** Run full `:app:testDebugUnitTest --no-daemon` and `:app:assembleDebug --no-daemon` with `prove_run.py` receipts.
- [ ] **Step 2:** Verify clean scope (`PinManager.kt`, `PinManagerTest.kt`, `PinSecurityPolicy.kt`, `PhoneticAndFormatterTest.kt`; zero manifest edits).
