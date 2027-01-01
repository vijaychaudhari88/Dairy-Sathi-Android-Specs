# Design Spec — Step 019 `KeystoreCrypto.kt` (`SPEC-S019-KEYSTORE`)

- **Parent Ticket:** `STEP-019` ([triage/step-019-keystore-crypto.md](../../triage/step-019-keystore-crypto.md))
- **Risk Track:** `High-Assurance` (`full`) — hardware-backed cryptographic foundation
- **Stage Owner:** `sdlc-architect` (Phase 3 — revised after Phase 3b `PASS_WITH_CHANGES` from fresh reviewer `5c17ccea-7547-4eca-8ef6-b659008999ad`)
- **PRD Anchors:** `ADR-09` (`1.5`), `10.1`, `10.2`, Phase 04 Step 019 (`track-01-phases-01-05-foundation-and-design.md:176-181`)
- **Target Source Path:** `app/src/main/java/com/vghost/dairysathiapp/core/security/KeystoreCrypto.kt`
- **Target Test Path:** `app/src/test/java/com/vghost/dairysathiapp/core/security/KeystoreCryptoTest.kt`
- **Platform:** `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, JDK 21, zero new Gradle dependencies
- **Non-Goals:** No edits to `AppModule.kt`, `PinSecurityPolicy.kt`, `AndroidManifest.xml`, `build.gradle.kts`, `gradle/libs.versions.toml`, or CI workflows; no implementation of Steps 020–024 or Step 120.

---

## 1. Architecture Alternatives Considered (`architect`)

| Shape | Summary | Pros | Cons | Verdict |
| :--- | :--- | :--- | :--- | :--- |
| **Shape A: Monolithic Android-only object / eager key init** | Singleton calling `KeyStore.getInstance("AndroidKeyStore")` and `KeyGenParameterSpec.Builder` directly inside methods, eagerly generating all 3 aliases on init. | Fewer lines. | Cannot run tamper/recovery tests cleanly on JVM/Robolectric; eager init risks generating `ALIAS_BYOK_KEY` without `setUserAuthenticationRequired(true)` (immutable once stored). | Rejected |
| **Shape B: Injected `KeystoreCrypto` with minimal `KeystoreBackend` seam & lazy per-alias generation** | `@Singleton class KeystoreCrypto` delegating raw key lookup/creation/deletion to an internal `KeystoreBackend` interface (default: `AndroidKeystoreBackend`), with lazy per-alias key creation, alias-policy guards, and typed `KeystoreResult<T>`. | Single owner for wire format (`[12-byte IV \|\| ciphertext+tag]`), GCM tag check, and shared exception mapping; pure-JVM/Robolectric testable via fake backend with real JCA `AES/GCM/NoPadding` keys; Step 022 owns `ALIAS_BYOK_KEY` auth flags cleanly. | ~30 extra lines for the backend interface + default impl. | **Selected** |

---

## 2. Canonical Key Aliases & Ownership (Freezes Phase 3b #2 & #7)

> **Note:** `ADR-09`, `10.1`, and `10.2` specify the Kotlin constant names only. Exact string literals are frozen here so Steps 020, 022, and 120 share one source of truth.

```kotlin
const val ALIAS_SESSION_STORE = "dairysathi.session_store.v1"
const val ALIAS_BYOK_KEY = "dairysathi.byok_key.v1"
const val ALIAS_SQLCIPHER_PASSPHRASE = "dairysathi.sqlcipher_passphrase.v1"
```

| Alias Constant | Owner / Primary Consumer | `requireUserAuth` | `requireUnlockedDevice` (API 28+) | Key Creation Trigger |
| :--- | :--- | :---: | :---: | :--- |
| `ALIAS_SESSION_STORE` | Step 020 `SecurePrefsStore.kt` | `false` | `false` *(allows locked-screen `02:00 AM` `WorkManager` jobs)* | Lazy on first `encrypt()` |
| `ALIAS_BYOK_KEY` | Step 022 `BiometricByokVault.kt` | `true` *(guarded — see below)* | `true` *(API 28+)* | **Lazy, created strictly by Step 022** via `createCipherForAuth(...)` or `KeyPolicy(requireUserAuth = true)` |
| `ALIAS_SQLCIPHER_PASSPHRASE` | Step 120 `SqlCipherToggleManager.kt` | `false` | `false` *(allows locked-screen `02:00 AM` `WorkManager` DB backups/audits)* | Lazy on first `encrypt()` |

**Alias Policy Guard (fixes Phase 3b BLOCKER #2):**
- `KeystoreCrypto` MUST NOT eagerly generate `ALIAS_BYOK_KEY` on construction or during `ALIAS_SESSION_STORE` usage.
- If a caller attempts to **create** `ALIAS_BYOK_KEY` via `encrypt()`, `resetKey()`, or `createCipherForAuth()` with `policy.requireUserAuth == false` (and without `policy.allowUnauthenticatedByokFallback == true`, reserved strictly for Step 022 on devices lacking a secure lock screen), return `KeystoreResult.Error.InvalidInput("ALIAS_BYOK_KEY requires user authentication")` without generating the key.

---

## 3. Public Contract (`KeystoreCrypto.kt`)

Package: `com.vghost.dairysathiapp.core.security`

```kotlin
const val GCM_IV_LENGTH_BYTES = 12
const val GCM_TAG_LENGTH_BYTES = 16
const val GCM_TAG_LENGTH_BITS = 128
const val MIN_PAYLOAD_LENGTH_BYTES = GCM_IV_LENGTH_BYTES + GCM_TAG_LENGTH_BYTES // 28

sealed interface KeystoreResult<out T> {
    data class Success<T>(val value: T) : KeystoreResult<T>
    sealed interface Error : KeystoreResult<Nothing> {
        data class UserAuthRequired(val alias: String) : Error
        data class KeyInvalidated(val alias: String) : Error
        data class InvalidInput(val reason: String) : Error
        data class TamperedOrCorrupted(val alias: String) : Error
        data class CryptoFailure(val alias: String, val errorType: String) : Error
    }
}

data class KeyPolicy(
    val requireUserAuth: Boolean = false,
    val requireUnlockedDevice: Boolean = false,
    val userAuthValiditySeconds: Int = 0, // 0 = auth per operation (CryptoObject)
    val allowUnauthenticatedByokFallback: Boolean = false,
)
```

### Internal Testability Seam
```kotlin
internal interface KeystoreBackend {
    fun getKey(alias: String): SecretKey?
    fun createAesGcmKey(alias: String, policy: KeyPolicy): SecretKey
    fun deleteKey(alias: String)
    fun containsAlias(alias: String): Boolean
}
```
- Default production impl: `AndroidKeystoreBackend(sdkIntProvider: () -> Int = { Build.VERSION.SDK_INT })`:
  - Lazily obtains `KeyStore.getInstance("AndroidKeyStore")` and calls `keyStore.load(null)` once under synchronization.
  - Creates keys via `KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")`.
- Primary Hilt constructor: `@Inject constructor() : this(AndroidKeystoreBackend())` *(zero changes to `AppModule.kt`).*
- Internal test constructor: `internal constructor(backend: KeystoreBackend, sdkIntProvider: () -> Int = { 36 })`.

### Wire Format & Helpers (fixes Phase 3b MAJOR #3 & #6)
- Single canonical wire format: **`[12-byte IV][ciphertext || 16-byte GCM tag]`**
- `GCM_IV_LENGTH_BYTES = 12`, `GCM_TAG_LENGTH_BYTES = 16`, `GCM_TAG_LENGTH_BITS = 128`, `MIN_PAYLOAD_LENGTH_BYTES = 28`.
- Helper methods `packPayload(iv: ByteArray, ciphertextWithTag: ByteArray): ByteArray` and `unpackPayload(payload: ByteArray): Pair<ByteArray, ByteArray>?` exposed on `KeystoreCrypto.Companion` so Step 022 reuses identical framing without duplicating byte-slicing logic.

### Methods
1. `fun encrypt(alias: String, plaintext: ByteArray, associatedData: ByteArray? = null, policy: KeyPolicy = defaultPolicyFor(alias)): KeystoreResult<ByteArray>`
   - Validates `alias.isNotBlank()` and alias-policy guard (`ALIAS_BYOK_KEY`).
   - Acquires/creates key under `synchronized(keyLock)`.
   - Initializes `Cipher.getInstance("AES/GCM/NoPadding")` in `Cipher.ENCRYPT_MODE` (provider generates a fresh 12-byte random IV).
   - Calls `cipher.updateAAD(associatedData)` only if `associatedData != null && associatedData.isNotEmpty()`.
   - Verifies `cipher.iv.size == GCM_IV_LENGTH_BYTES` and returns `packPayload(cipher.iv, cipher.doFinal(plaintext))`.
2. `fun decrypt(alias: String, payload: ByteArray, associatedData: ByteArray? = null): KeystoreResult<ByteArray>`
   - Validates `alias.isNotBlank()` and `payload.size >= MIN_PAYLOAD_LENGTH_BYTES` (`>= 28` bytes, supporting empty plaintext).
   - Splits `iv` and `ciphertextWithTag` via `unpackPayload(payload)`.
   - Reads key under `synchronized(keyLock)`. If missing → `KeystoreResult.Error.KeyInvalidated(alias)` (NEVER creates a key inside `decrypt()`).
   - Initializes `Cipher.getInstance("AES/GCM/NoPadding")` with `GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)` and optional non-empty `associatedData`.
   - Returns `cipher.doFinal(ciphertextWithTag)` wrapped in `KeystoreResult.Success`.
3. `fun deleteKey(alias: String): Boolean` — synchronized on `keyLock`; idempotent deletion for explicit recovery/wipe flows.
4. `fun hasKey(alias: String): Boolean` — synchronized on `keyLock`; delegates to `backend.containsAlias(alias)`.
5. `fun resetKey(alias: String, policy: KeyPolicy = defaultPolicyFor(alias)): KeystoreResult<Unit>` — synchronized on `keyLock`; validates `alias.isNotBlank()` and alias-policy guard, then atomically deletes and recreates the key.
6. `fun createCipherForAuth(alias: String, mode: Int, iv: ByteArray? = null, policy: KeyPolicy = defaultPolicyFor(alias)): KeystoreResult<Cipher>`
   - Validates `alias.isNotBlank()` and alias-policy guard.
   - Mode/IV validation (fixes Phase 3b MAJOR #6):
     - If `mode == Cipher.ENCRYPT_MODE`: `iv` MUST be `null` (otherwise `InvalidInput("IV must be null for ENCRYPT_MODE")`).
     - If `mode == Cipher.DECRYPT_MODE`: `iv` MUST be non-null with `iv.size == GCM_IV_LENGTH_BYTES` (otherwise `InvalidInput("IV must be 12 bytes for DECRYPT_MODE")`).
     - Any other `mode`: `InvalidInput("Unsupported cipher mode")`.
   - Acquires/creates key under `synchronized(keyLock)` (for `DECRYPT_MODE`, missing key returns `KeyInvalidated` without recreating).
   - Returns initialized `Cipher` for Step 022 `BiometricPrompt.CryptoObject`.

---

## 4. Key Generation Spec & API 26–36 Compatibility (fixes Phase 3b MAJOR #5 & MINOR #10)

- `KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)`:
  - `.setKeySize(256)`
  - `.setBlockModes(KeyProperties.BLOCK_MODE_GCM)`
  - `.setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)`
  - `.setRandomizedEncryptionRequired(true)`
- **API 28+ (`sdkInt >= Build.VERSION_CODES.P`):**
  - Call `.setUnlockedDeviceRequired(policy.requireUnlockedDevice)` only when `sdkInt >= 28`.
  - **API 26–27 (`minSdk = 26`):** Skip `setUnlockedDeviceRequired` safely (no `NoSuchMethodError`).
- **User Auth (when `policy.requireUserAuth == true`):**
  - Call `.setUserAuthenticationRequired(true)`.
  - **API 30+ (`sdkInt >= Build.VERSION_CODES.R`):** **Always** call `.setUserAuthenticationParameters(policy.userAuthValiditySeconds, KeyProperties.AUTH_BIOMETRIC_STRONG or KeyProperties.AUTH_DEVICE_CREDENTIAL)` even when `userAuthValiditySeconds == 0` (0 = per-operation `CryptoObject` auth; omitting it restricts to biometric-only and breaks `DEVICE_CREDENTIAL` fallback).
  - **API 26–29:** Only call `.setUserAuthenticationValidityDurationSeconds(policy.userAuthValiditySeconds)` when `> 0`. When `0`, omit it (per-operation auth). *Note for Step 022:* `DEVICE_CREDENTIAL` + `CryptoObject` is unsupported prior to API 30.
- **No StrongBox hard failure:** Do not force `setIsStrongBoxBacked(true)` unconditionally (budget rural devices often lack StrongBox).

---

## 5. Shared Exception Mapping & Security Invariants (fixes Phase 3b BLOCKER #1 & MAJOR #4)

All key-touching operations (`encrypt()`, `decrypt()`, `resetKey()`, `createCipherForAuth()`) route through a single private `mapCryptoException(alias: String, t: Throwable): KeystoreResult.Error`:

| Exception (checked in exact order) | Mapped Error | Notes |
| :--- | :--- | :--- |
| `UserNotAuthenticatedException` *(subclass of `InvalidKeyException`!)* | `UserAuthRequired(alias)` | **Must precede** `KeyPermanentlyInvalidatedException` / `InvalidKeyException` so locked valid keys are never wiped. |
| `KeyPermanentlyInvalidatedException` | `KeyInvalidated(alias)` | Caller decides whether to prompt re-entry or invoke `resetKey()`. |
| `InvalidKeyException` | `KeyInvalidated(alias)` | Corrupted/invalidated key handle. |
| `AEADBadTagException` | `TamperedOrCorrupted(alias)` | Tampered IV, ciphertext, tag, or mismatched AAD. |
| `UnrecoverableKeyException` | `KeyInvalidated(alias)` | Keystore entry unreadable. |
| `GeneralSecurityException` | `CryptoFailure(alias, t.javaClass.simpleName)` | Other JCA failures. |
| `ProviderException` | `CryptoFailure(alias, t.javaClass.simpleName)` | Unchecked Keymaster/KeyMint errors. |
| `IllegalStateException` | `CryptoFailure(alias, t.javaClass.simpleName)` | e.g., no secure lock screen when `requireUserAuth = true`. |

Additional invariants:
1. **Zero silent auto-reset:** `decrypt()` and `DECRYPT_MODE` never delete or regenerate keys.
2. **No plaintext/key leakage:** `Error` subclasses carry only `alias`, static reason strings, or `t.javaClass.simpleName` — never raw `Throwable.message`, key bytes, IVs, ciphertexts, or plaintexts.
3. **Thread safety:** All `KeystoreBackend` access (`getKey`, `createAesGcmKey`, `deleteKey`, `containsAlias`, and `resetKey` delete+create) is guarded by `synchronized(keyLock)`.
4. **Empty AAD portability:** Call `cipher.updateAAD(associatedData)` only when `associatedData != null && associatedData.isNotEmpty()`.

---

## 6. Verification Plan (Phase 5 TDD + Phase 6 Proof)

Unit tests in `app/src/test/java/com/vghost/dairysathiapp/core/security/KeystoreCryptoTest.kt` (in-memory `KeystoreBackend` backed by JVM `KeyGenerator.getInstance("AES")` 256-bit keys):
1. **Round-trip:** Empty payload (`28` bytes), short UTF-8 string, 64 KB binary blob encrypt → decrypt identically; repeated encryptions produce distinct IVs & ciphertexts.
2. **AAD binding:** Matching AAD decrypts; mismatched/missing AAD returns `TamperedOrCorrupted`; empty AAD behaves identically to `null`.
3. **Tamper rejection:** Flipping 1 bit in IV, ciphertext body, or GCM auth tag returns `TamperedOrCorrupted`.
4. **Short/blank inputs:** Blank alias → `InvalidInput`; payload `< 28` bytes → `InvalidInput`.
5. **Exception classification:** `UserNotAuthenticatedException` → `UserAuthRequired` (NOT `KeyInvalidated`); `KeyPermanentlyInvalidatedException` / `InvalidKeyException` / `UnrecoverableKeyException` → `KeyInvalidated`; `ProviderException` / `IllegalStateException` → `CryptoFailure`; missing key on `decrypt()` returns `KeyInvalidated` without auto-creating; explicit `resetKey()` enables fresh encrypt/decrypt.
6. **ALIAS_BYOK_KEY policy guard:** `encrypt(ALIAS_BYOK_KEY, ..., KeyPolicy(requireUserAuth = false))` and `resetKey(ALIAS_BYOK_KEY, KeyPolicy(requireUserAuth = false))` return `InvalidInput` without creating the key; `allowUnauthenticatedByokFallback = true` permits creation strictly for Step 022 fallback.
7. **`createCipherForAuth` validation:** Rejects non-null `iv` in `ENCRYPT_MODE`, null or wrong-size `iv` in `DECRYPT_MODE`, and unsupported modes; accepts valid `ENCRYPT_MODE`/`DECRYPT_MODE`.
8. **Lazy alias isolation & API 26–27 guard:** Encrypting with `ALIAS_SESSION_STORE` does NOT create `ALIAS_BYOK_KEY` or `ALIAS_SQLCIPHER_PASSPHRASE`; alias literals are distinct and non-blank; `shouldApplyUnlockedDeviceRequired(26/27) == false`, `(28/36) == true`; `shouldUseAuthParametersApi30(29) == false`, `(30/36) == true`.
9. **Zero secret leakage:** `Error` `.toString()` contains no plaintext/ciphertext/message bytes.

*Deferred to on-device/emulator smoke (disclosed):* Real hardware `AndroidKeyStore` provider round-trip on API 26 & API 36 emulator.
