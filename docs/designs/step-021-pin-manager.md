# Design Spec — Step 021 `PinManager.kt` (`SPEC-S021-PIN-MANAGER`)

- **Parent Ticket:** `STEP-021` ([triage/step-021-pin-manager.md](../../triage/step-021-pin-manager.md))
- **Review Record:** [docs/reviews/step-021-design-review-3b.md](../reviews/step-021-design-review-3b.md) (revised after 3×2 Goldfish review)
- **Risk Track:** `High-Assurance` (`full`) — offline auth / PIN hashing, inactivity lock, escalating lockout, guarded reset
- **Stage Owner:** `sdlc-architect` (Phase 3 / 3b)
- **PRD Anchors:** [`2.3` Package Layout](../prd/02-architecture-and-stack/2.3-clean-architecture-module-package-layout.md), [`10.1` Access Model & Sessions](../prd/10-security-sync-and-backup/10.1-access-model-sessions-critical-action-protection.md), [`10.2` Encryption](../prd/10-security-sync-and-backup/10.2-encryption-corrected-firestore-storage-rules.md), [Phase 04 Step 021](../plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md#L188-L192)
- **Target Source Paths:**
  - `app/src/main/java/com/vghost/dairysathiapp/core/security/PinManager.kt` (new)
  - `app/src/main/java/com/vghost/dairysathiapp/domain/rules/PinSecurityPolicy.kt` (dead-branch cleanup + KDoc contract clarification on line 42)
- **Target Test Paths:**
  - `app/src/test/java/com/vghost/dairysathiapp/core/security/PinManagerTest.kt` (new)
  - `app/src/test/java/com/vghost/dairysathiapp/domain/PhoneticAndFormatterTest.kt` (legacy `PinSecurityPolicy` test lives here; verify post-cooldown & re-lock cases)
- **Platform:** `minSdk = 26` (`java.util.Base64` native without desugaring), `compileSdk = 36`, `targetSdk = 36`, JDK 21
- **Manifest Changes:** None (uses existing Step 020 `SecurePrefsStore.kt`, Hilt/Inject, `kotlinx.coroutines`, and JDK `javax.crypto`/`java.security`).
- **Non-Goals:** No wiring into `MainActivity`, `RoomAppLockRepository`, `AppLockViewModel`, or `SettingsViewModel` (deferred to a dedicated wiring step per Product Owner Option A); no `SecurePrefsData` schema changes; no Step 022 (`BiometricByokVault.kt`), Step 023 (`BackupCipher.kt`), Step 024 (`DeviceIdentityProvider.kt`/`ActionProtectionPolicy.kt`), or planned v1.1 Role-Scoped Helper PIN work.

---

## 1. Architecture Alternatives & Consolidation Roadmap

| Shape | Summary | Trade-offs | Verdict |
| :--- | :--- | :--- | :--- |
| **Shape A: Standalone `PinManager` over `SecurePrefsStore` + `PinSecurityPolicy.kt:42` cleanup** | New `@Singleton` `core/security/PinManager.kt` persists PIN hash/salt/lockout/activity via Step 020's `SecurePrefsStore` (`app/src/main/java/com/vghost/dairysathiapp/core/security/SecurePrefsStore.kt`). Existing `RoomAppLockRepository` + UI stay untouched until a dedicated wiring step. | Minimal blast radius (matches Step 020 pattern); 0 UI/4-test-suite churn; zero schema/manifest changes. | **Selected** (Product Owner approved Option A) |
| **Shape B: Replace `RoomAppLockRepository` in-place inside Step 021** | Rewrite `RoomAppLockRepository` callers (`MainActivity`, `AppLockViewModel`, `SettingsViewModel`) to call `PinManager`. | Removes duplication immediately, but widens diff across UI + 4 existing test suites. | Rejected (Product Owner chose Option A) |

### Consolidation / Deprecation Roadmap (Prevents 3-Way Drift)
Today the repo has two legacy PBKDF2 PIN implementations:
1. `domain/rules/PinSecurityPolicy.kt` (`DefaultPinSecurityPolicy`: `10_000` iter, UTF-8 hex salt, hex digest, flat `30s` lockout — tested by `app/src/test/java/com/vghost/dairysathiapp/domain/PhoneticAndFormatterTest.kt`).
2. `data/repository/OnboardingAndAppLockRepositories.kt` (`RoomAppLockRepository`: `12_000` iter, 16-byte Base64 salt, Base64 digest, flat `30s` lockout, Room `user_preferences`).

**`core/security/PinManager.kt` is the canonical target implementation.** During the deferred AppLock wiring step, `RoomAppLockRepository` and `DefaultPinSecurityPolicy` will delegate to or be deprecated/removed in favor of `PinManager`.

---

## 2. Cryptographic, Constant & Storage Contract

Package: `com.vghost.dairysathiapp.core.security`

| Constant / Parameter | Value | Notes |
| :--- | :--- | :--- |
| `PIN_LENGTH` | `4` | Exactly 4 ASCII digits (`'0'..'9'`). Intentionally rejects non-ASCII/localized digits (e.g., Devanagari/Gujarati/fullwidth) for consistent cross-locale behavior. |
| `KDF_ALGORITHM` | `"PBKDF2WithHmacSHA256"` | JDK standard provider (`javax.crypto.SecretKeyFactory`) |
| `MIN_PBKDF2_ITERATIONS` | `10_000` | Enforced via `require(iterations >= MIN_PBKDF2_ITERATIONS)` |
| `DEFAULT_PBKDF2_ITERATIONS` | `12_000` | Exceeds Step 021 `10_000+` floor and matches `RoomAppLockRepository` |
| `SALT_LENGTH_BYTES` | `16` | 128-bit unique salt from `SecureRandom` per `setPin`/`resetPin` |
| `DERIVED_KEY_LENGTH_BYTES` | `32` | 256-bit derived key (`256` bits) |
| Encoding | `java.util.Base64` | Native at `minSdk = 26`; validates decoded `salt.size == 16` and `hash.size == 32` |
| Comparison | `MessageDigest.isEqual` | Constant-time byte comparison on decoded digest bytes |
| `MAX_FAILED_ATTEMPTS` | `5` | Consecutive failures before lockout starts |
| `LOCKOUT_TIER_1_MS` | `30_000L` | 30s (attempt `5`) |
| `LOCKOUT_TIER_2_MS` | `120_000L` | 2m (attempt `6`) |
| `MAX_LOCKOUT_MS` | `300_000L` | 5m (attempt `7+`; also clamps displayed `remainingMs` against clock rollback) |
| `INACTIVITY_TIMEOUT_MS` | `15 * 60 * 1000L` (`900_000L`) | 15-minute idle lock boundary |

### Reused `SecurePrefsData` Fields (No Schema Changes)
From `SecurePrefsStore.kt:37-47`:
- `pinHash: String? = null` — Base64 32-byte PBKDF2 digest
- `pinSalt: String? = null` — Base64 16-byte random salt
- `pinFailedAttempts: Int = 0` — clamped `>= 0` with saturating increment
- `pinLockoutUntilMs: Long = 0L` — epoch ms when current lockout expires
- `lastActiveEpochMs: Long = 0L` — epoch ms of last authenticated activity

### Escalating Backoff Schedule (Derived from `pinFailedAttempts`)
- `attempts < 5`: no lockout → `PinVerifyResult.WrongPin(remainingAttempts = 5 - attempts)`
- `attempts == 5`: `LOCKOUT_TIER_1_MS` (`30s`)
- `attempts == 6`: `LOCKOUT_TIER_2_MS` (`2m`)
- `attempts >= 7`: `MAX_LOCKOUT_MS` (`5m`)

Successful `verifyPin` resets `pinFailedAttempts = 0`, `pinLockoutUntilMs = 0L`, and updates `lastActiveEpochMs = nowMs`. When a lockout expires without a successful unlock, `pinFailedAttempts` remains at its count so the next wrong attempt escalates directly to the next tier (`5 → 6 → 7+`).

### Memory Hygiene & Threading
- PBKDF2 derivation runs inside `withContext(defaultDispatcher)` (default `Dispatchers.Default`) so callers on `Dispatchers.Main` never block frames or trigger ANRs.
- Local `chars = pin.toCharArray()` is cleared via `chars.fill('\u0000')`, `PBEKeySpec.clearPassword()` is called, and derived `actualBytes` / decoded `expectedBytes` are zeroed (`fill(0)`) inside `finally`.
- **Honest heap caveat:** Because the public API accepts immutable `pin: String`, plaintext characters may linger on the JVM heap until garbage collection. Zeroing local arrays reduces transient copies but does not eliminate immutable `String` exposure.

---

## 3. Public API (`PinManager.kt`)

```kotlin
sealed interface PinSetResult {
    data object Success : PinSetResult
    data object InvalidPinFormat : PinSetResult
    data object AlreadyConfigured : PinSetResult
}

sealed interface PinVerifyResult {
    data object Unlocked : PinVerifyResult
    data class WrongPin(val remainingAttempts: Int) : PinVerifyResult
    data class LockedOut(val remainingMs: Long, val lockoutUntilMs: Long) : PinVerifyResult
    data object PinNotConfigured : PinVerifyResult
    data object InvalidPinFormat : PinVerifyResult
    data object CorruptState : PinVerifyResult
}

sealed interface PinResetResult {
    data object Success : PinResetResult
    data object ReauthRequired : PinResetResult
    data object InvalidPinFormat : PinResetResult
}

fun interface ReauthVerifier {
    suspend fun verifyReauth(): Boolean
}
```

### Constructor & Concurrency
```kotlin
@Singleton
class PinManager internal constructor(
    private val securePrefsStore: SecurePrefsStore,
    private val clockMs: () -> Long,
    private val secureRandom: SecureRandom,
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val iterations: Int = DEFAULT_PBKDF2_ITERATIONS,
) {
    private val stateMutex = Mutex()

    @Inject
    constructor(securePrefsStore: SecurePrefsStore) : this(
        securePrefsStore = securePrefsStore,
        clockMs = System::currentTimeMillis,
        secureRandom = SecureRandom(),
        defaultDispatcher = Dispatchers.Default,
        iterations = DEFAULT_PBKDF2_ITERATIONS,
    )
}
```
- `clockMs` is solely on the `internal` constructor (no public `nowMs` override parameters on any method, preventing caller clock-spoofing).
- All state-transitioning operations serialize through `stateMutex.withLock { ... }` and commit via single-lambda `securePrefsStore.update { current -> ... }` (non-suspend transform).

### Method Contracts

1. **`suspend fun isPinConfigured(): Boolean`**
   - Returns `true` if **both** `pinHash` and `pinSalt` are non-blank. (Note: partial state where exactly one is non-blank is handled as `CorruptState` in `verifyPin` and fails closed in `shouldRequirePin`.)

2. **`suspend fun setPin(pin: String): PinSetResult`** *(first-time setup only)*
   - Validates 4 ASCII digits first; if invalid → `InvalidPinFormat` without acquiring lock or mutating storage.
   - Pre-hashes with fresh 16-byte salt on `defaultDispatcher` (outside `stateMutex`).
   - Inside `stateMutex.withLock` + `securePrefsStore.update`:
     - If either `current.pinHash` or `current.pinSalt` is non-blank → returns `AlreadyConfigured` (never overwrites an existing PIN or clears an active lockout without `ReauthVerifier`).
     - Otherwise writes `pinHash`, `pinSalt`, `pinFailedAttempts = 0`, `pinLockoutUntilMs = 0L`, `lastActiveEpochMs = clockMs()`, and returns `Success`.

3. **`suspend fun verifyPin(pin: String): PinVerifyResult`**
   - Validates 4 ASCII digits first; if invalid → `InvalidPinFormat` (does not consume an attempt).
   - Inside `stateMutex.withLock`:
     - Reads current snapshot via `securePrefsStore.readSnapshot()` and captures `nowMs = clockMs()`.
     - If both `pinHash` and `pinSalt` are null/blank → `PinNotConfigured`.
     - If **only one** is present (partial state) → `CorruptState` (does not increment `pinFailedAttempts`).
     - If `pinLockoutUntilMs > nowMs` → `LockedOut(remainingMs = (pinLockoutUntilMs - nowMs).coerceAtMost(MAX_LOCKOUT_MS), lockoutUntilMs = pinLockoutUntilMs)` (does not increment `pinFailedAttempts` or extend lockout).
     - Base64-decodes `pinSalt` and `pinHash`; if decode fails or `saltBytes.size != 16` or `expectedBytes.size != 32` → `CorruptState` (does not increment `pinFailedAttempts`).
     - Derives candidate hash on `defaultDispatcher` and compares via `MessageDigest.isEqual(actualBytes, expectedBytes)` (zeroes arrays in `finally`).
     - Commits atomically via `securePrefsStore.update`:
       - **Match:** resets `pinFailedAttempts = 0`, `pinLockoutUntilMs = 0L`, sets `lastActiveEpochMs = nowMs` → `Unlocked`.
       - **Mismatch:** `nextAttempts = saturatingIncrement(current.pinFailedAttempts.coerceAtLeast(0))`.
         - If `nextAttempts < MAX_FAILED_ATTEMPTS`: updates `pinFailedAttempts = nextAttempts`, `pinLockoutUntilMs = 0L` → `WrongPin(MAX_FAILED_ATTEMPTS - nextAttempts)`.
         - Else: `backoffMs = lockoutDurationForAttempts(nextAttempts)`, updates `pinFailedAttempts = nextAttempts`, `pinLockoutUntilMs = nowMs + backoffMs` → `LockedOut(backoffMs, nowMs + backoffMs)`.

4. **`suspend fun recordActivity()`**
   - Inside `stateMutex.withLock` + `securePrefsStore.update`:
     - Captures `nowMs = clockMs()`.
     - Updates `lastActiveEpochMs = nowMs` **only when** both `pinHash` and `pinSalt` are non-blank, `pinLockoutUntilMs <= nowMs`, `lastActiveEpochMs > 0L`, `nowMs >= lastActiveEpochMs`, and `(nowMs - lastActiveEpochMs) < INACTIVITY_TIMEOUT_MS`.
     - Otherwise no-op (prevents stray UI events from bypassing an active lockout or expired inactivity gate).

5. **`suspend fun shouldRequirePin(): Boolean`**
   - Reads snapshot and captures `nowMs = clockMs()`.
   - If both `pinHash` and `pinSalt` are null/blank → `false`.
   - If partial state (exactly one is non-blank) → `true` (fail-closed).
   - If `pinLockoutUntilMs > nowMs` → `true`.
   - If `lastActiveEpochMs <= 0L` → `true` (fail-closed when timestamp missing/corrupted).
   - If `nowMs < lastActiveEpochMs` → `true` (fail-closed on backward clock skew).
   - Otherwise → `(nowMs - lastActiveEpochMs) >= INACTIVITY_TIMEOUT_MS`.

6. **`suspend fun disablePin(reauthVerifier: ReauthVerifier): PinResetResult`**
   - Runs `invokeReauthSafely(reauthVerifier)` **outside** `stateMutex` (propagates `CancellationException`; catches other exceptions and fails closed as `false`).
   - If `false` → `ReauthRequired` (no mutation).
   - Inside `stateMutex.withLock` + `securePrefsStore.update`: clears `pinHash = null`, `pinSalt = null`, `pinFailedAttempts = 0`, `pinLockoutUntilMs = 0L`, `lastActiveEpochMs = 0L` → `Success`.

7. **`suspend fun resetPin(newPin: String, reauthVerifier: ReauthVerifier): PinResetResult`**
   - Validates 4 ASCII digits first; if invalid → `InvalidPinFormat` without calling `reauthVerifier` or mutating storage.
   - Runs `invokeReauthSafely(reauthVerifier)` **outside** `stateMutex` (propagates `CancellationException`; fails closed on other exceptions).
   - If `false` → `ReauthRequired` (no mutation).
   - Pre-hashes `newPin` with fresh 16-byte salt on `defaultDispatcher`.
   - Inside `stateMutex.withLock` + `securePrefsStore.update`: writes new `pinHash`, `pinSalt`, `pinFailedAttempts = 0`, `pinLockoutUntilMs = 0L`, `lastActiveEpochMs = clockMs()` → `Success`.

### `ReauthVerifier` Contract
Single-use, non-cacheable re-authentication boundary supplied by the caller (in future wiring: active Firebase re-auth or `BiometricPrompt` / device credential). `PinManager` never caches `ReauthVerifier` results across calls.

---

## 4. `PinSecurityPolicy.kt:42` Cleanup (Transparent Scope)

In `domain/rules/PinSecurityPolicy.kt:38-46`:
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
**Honest scope note:** Because `PhoneticAndFormatterTest.kt:47-48` explicitly asserts that `evaluateAttempt(failedAttempts = 5, nowEpochMs = 130_000L, lockoutUntilEpochMs = 130_000L)` returns `PinAttemptDecision.Allowed`, removing the unreachable `|| nowEpochMs < lockoutUntilEpochMs` branch is **dead-branch cleanup + KDoc contract clarification**, NOT a behavioral change.

- Simplify line 42 to `if (lockoutUntilEpochMs == null && nextFailures >= MAX_ATTEMPTS)`.
- Add KDoc on `evaluateAttempt` stating explicitly that it is a **legacy stateless helper**: when `lockoutUntilEpochMs != null && nowEpochMs >= lockoutUntilEpochMs`, cooldown has expired and callers MUST reset counters on success or re-lock on failure. **`PinManager.verifyPin()` is the authoritative escalating lockout state machine.**

---

## 5. Threat Model & Residual Risks

| Threat | Mitigation / Status |
| :--- | :--- |
| Plaintext PIN at rest | Only PBKDF2-HMAC-SHA256 digest + 16-byte random salt inside Tink AES-256-GCM encrypted `SecurePrefsStore`. |
| Rainbow table / identical-PIN correlation | Unique 16-byte `SecureRandom` salt on every `setPin` / `resetPin`. |
| Timing side-channel | `MessageDigest.isEqual` on decoded digest bytes. |
| Interactive UI brute force (10,000 codes) | 5-attempt threshold + escalating `30s → 2m → 5m` cooldown (~34.7 days worst case at 5m/attempt). |
| Offline hash extraction | Protected by Tink AES-256-GCM + Android Keystore hardware-backed master key (not the UI cooldown). |
| Concurrent `verifyPin` race / lockout bypass | Serialized via `Mutex` + atomic `SecurePrefsStore.update { ... }`. |
| `setPin` overwriting existing PIN / wiping lockout | Rejected with `AlreadyConfigured`; requires `resetPin` + `ReauthVerifier`. |
| Stray `recordActivity()` bypassing lock/idle gate | No-op while locked out, inactive, missing/skewed timestamp, or unconfigured. |
| Clock rollback bypassing inactivity lock | `nowMs < lastActiveEpochMs` fails closed (`shouldRequirePin() == true`). |
| Clock rollback trapping user in lockout | Displayed `remainingMs` clamped to `MAX_LOCKOUT_MS` (`300_000L`). |
| **Residual Risk — Forward wall-clock jump** | Rolling the offline device clock forward bypasses wall-clock `pinLockoutUntilMs`. Full monotonic/server-offset hardening (`rollingClockOffsetsJson`) is out of scope for Step 021. |
| **Residual Risk — `SecurePrefsStore` fail-open recovery** | On `KEYSTORE_ERROR`/`DECRYPT_FAILED`, `SecurePrefsStore`'s `ReplaceFileCorruptionHandler` returns empty `SecurePrefsData()`, making `isPinConfigured()` return `false` (`PinNotConfigured`). Follow-up wiring steps must detect unexpected recovery via `onSecurityEvent` and require Firebase re-auth / PIN re-enrollment. |
| Corrupt Base64 / partial state (`pinHash` XOR `pinSalt`) | Returns `CorruptState` without incrementing attempts; `shouldRequirePin()` fails closed (`true`). |
| `ReauthVerifier` exception / cancellation | Propagates `CancellationException`; fails closed (`ReauthRequired`) on other exceptions. |

---

## 6. Test Plan (`PinManagerTest.kt` + `PhoneticAndFormatterTest.kt`)

1. **Salt uniqueness:** Two `resetPin`/`setPin` calls with the same PIN produce distinct `pinSalt` and `pinHash`.
2. **Valid & wrong PIN:** Correct PIN returns `Unlocked`; wrong PIN returns `WrongPin(4)`. *(Note: unit tests verify digest equality and `MessageDigest.isEqual` code-path behavior, not statistical timing side-channels.)*
3. **Invalid format rejected:** `"123"`, `"12345"`, `"abcd"`, `""`, `"१२३४"` (non-ASCII) return `InvalidPinFormat` without incrementing attempts.
4. **`setPin` first-time only:** Second `setPin` when already configured returns `AlreadyConfigured` and preserves existing PIN and lockout state.
5. **Inactivity lock boundary:** `14m59s` (`899_000L`) → `false`; `15m00s` (`900_000L`) → `true`; `15m01s` (`901_000L`) → `true`; backward clock skew → `true`; missing `lastActiveEpochMs` → `true`; unconfigured → `false`.
6. **`recordActivity` guards:** Advances `lastActiveEpochMs` when active; no-op when locked out, inactive, or unconfigured.
7. **5-failure escalating lockout (`30s → 2m → 5m`):** Attempts 1–4 → `WrongPin(4..1)`; attempt 5 → `LockedOut(30s)`; active cooldown call does not increment attempts; attempt 6 after 30s → `LockedOut(2m)`; attempt 7 after 2m → `LockedOut(5m)`; attempt 8 after 5m → `LockedOut(5m)`; valid PIN after cooldown resets `pinFailedAttempts = 0` and `pinLockoutUntilMs = 0L`.
8. **Concurrent `verifyPin` serialization:** Launch multiple concurrent wrong attempts; assert exact monotonic attempt counting and lockout trigger (no lost updates).
9. **Backward clock rollback during active lockout:** Returned `remainingMs` is clamped to `<= MAX_LOCKOUT_MS` (`300_000L`).
10. **Corrupt Base64, invalid lengths & partial state:** Bad Base64, 8-byte salt, 16-byte hash, and `pinHash` XOR `pinSalt` all return `CorruptState` without incrementing attempts and fail closed on `shouldRequirePin()`.
11. **Guarded `disablePin` / `resetPin`:** `ReauthVerifier { false }` and throwing verifier return `ReauthRequired` with no mutation; invalid `newPin` in `resetPin` returns `InvalidPinFormat` without invoking `reauthVerifier`; `ReauthVerifier { true }` rotates salt/clears lockout or disables cleanly.
12. **`PinSecurityPolicy` legacy contract (`PhoneticAndFormatterTest.kt`):** Verify cooldown expiry (`Allowed`), active lockout (`LockedOut`), and post-reset lockout (`failedAttempts = 4, lockoutUntilEpochMs = null` → `LockedOut`).
