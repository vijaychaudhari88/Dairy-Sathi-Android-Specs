# Step 019 `KeystoreCrypto.kt` Implementation Plan

> **For agentic workers:** Use `executing-plans` (Phase 5 `sdlc-coding`) to implement this plan task-by-task with failing-first TDD (`RED → GREEN`) and `scripts/prove_run.py` receipts.

**Goal:** Implement the hardware-backed Android Keystore AES-256-GCM cryptographic wrapper (`KeystoreCrypto.kt`) with alias-policy guards, typed `KeystoreResult<T>` error handling, API 26–36 compatibility, and JVM unit test coverage (`KeystoreCryptoTest.kt`).

**Architecture:** Single `@Singleton class KeystoreCrypto @Inject constructor()` in `com.vghost.dairysathiapp.core.security` delegating raw key operations to an internal `KeystoreBackend` interface (`AndroidKeystoreBackend` default in production; in-memory JCA AES-256 backend in unit tests). All key access is synchronized on `keyLock`, all wire framing uses `[12-byte IV][ciphertext || 16-byte GCM tag]` (`>= 28` bytes), and all exceptions map through one shared `mapCryptoException(...)` helper.

**Tech Stack:** Kotlin `2.4.21`, Android SDK (`minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, JDK 21), Hilt `@Inject`/`@Singleton`, JUnit `4.13.2` (zero new Gradle dependencies).

**Spec:** [docs/designs/step-019-keystore-crypto.md](../docs/designs/step-019-keystore-crypto.md) (`SPEC-S019-KEYSTORE`, revised after Phase 3b fresh review `5c17ccea-7547-4eca-8ef6-b659008999ad`).
**Ticket:** [triage/step-019-keystore-crypto.md](../triage/step-019-keystore-crypto.md).

## Global Constraints

- Package MUST be `com.vghost.dairysathiapp.core.security` (NOT `com.dairysathi.app`).
- Zero new Gradle dependencies; NO edits to `app/build.gradle.kts`, `gradle/libs.versions.toml`, `AndroidManifest.xml`, `AppModule.kt`, `PinSecurityPolicy.kt`, or CI workflows.
- Canonical alias literals: `ALIAS_SESSION_STORE = "dairysathi.session_store.v1"`, `ALIAS_BYOK_KEY = "dairysathi.byok_key.v1"`, `ALIAS_SQLCIPHER_PASSPHRASE = "dairysathi.sqlcipher_passphrase.v1"`.
- Wire format: `[12-byte IV][ciphertext || 16-byte GCM tag]` (`GCM_IV_LENGTH_BYTES = 12`, `GCM_TAG_LENGTH_BYTES = 16`, `GCM_TAG_LENGTH_BITS = 128`, `MIN_PAYLOAD_LENGTH_BYTES = 28`).
- `ALIAS_BYOK_KEY` MUST NOT be created eagerly or with `requireUserAuth == false` (unless `allowUnauthenticatedByokFallback = true`).
- `ALIAS_SESSION_STORE` and `ALIAS_SQLCIPHER_PASSPHRASE` default to `requireUnlockedDevice = false` (safe for `02:00 AM` locked-screen `WorkManager` jobs); `ALIAS_BYOK_KEY` defaults to `requireUnlockedDevice = true` (API 28+).
- `UserNotAuthenticatedException` MUST be caught **before** `KeyPermanentlyInvalidatedException` / `InvalidKeyException` and mapped to `KeystoreResult.Error.UserAuthRequired(alias)`.
- `Error` subclasses MUST never expose raw `Throwable.message`, key bytes, IVs, ciphertexts, or plaintexts.
- Use `--no-daemon` for all Gradle commands (`CONSTRAINTS.md`).

## Review Focus

1. Empty plaintext (`ByteArray(0)`) produces exactly `28` bytes (`12` IV + `0` ciphertext + `16` GCM tag) and decrypts back to empty `ByteArray(0)` — not rejected by an off-by-one `payload.size > 28` check.
2. `UserNotAuthenticatedException` is a subclass of `InvalidKeyException`: verify it maps to `UserAuthRequired`, never `KeyInvalidated`.
3. `createCipherForAuth(ALIAS_BYOK_KEY, Cipher.ENCRYPT_MODE, iv = ByteArray(12))` fails with `InvalidInput` instead of allowing caller-supplied IV reuse.
4. `decrypt()` on a missing alias returns `KeyInvalidated` and MUST NOT lazily create a key.
5. `associatedData = ByteArray(0)` behaves identically to `associatedData = null` (no `IllegalStateException` / provider quirk on `updateAAD`).

---

## File Structure

- **Create:** `app/src/main/java/com/vghost/dairysathiapp/core/security/KeystoreCrypto.kt`
- **Create:** `app/src/test/java/com/vghost/dairysathiapp/core/security/KeystoreCryptoTest.kt`
- **Modify:** None (no DI/manifest/Gradle/existing source edits).

---

### Task 1: Failing-First Unit Test Suite (`KeystoreCryptoTest.kt`)

**Files:**
- Create: `app/src/test/java/com/vghost/dairysathiapp/core/security/KeystoreCryptoTest.kt`

**Interfaces:**
- Consumes: `KeystoreCrypto`, `KeystoreBackend`, `KeystoreResult`, `KeyPolicy`, `ALIAS_*`, `GCM_*`, `MIN_PAYLOAD_LENGTH_BYTES`, `packPayload`, `unpackPayload`, `shouldApplyUnlockedDeviceRequired`, `shouldUseAuthParametersApi30`.
- Produces: Comprehensive RED test suite covering all 9 spec verification items + 5 Review Focus cases.

- [ ] **Step 1: Write `KeystoreCryptoTest.kt` covering:**
  1. Round-trip: empty (`28` bytes), short UTF-8, 64 KB binary; distinct IVs & ciphertexts on repeat `encrypt()`.
  2. AAD binding: matching AAD decrypts; mismatched/missing AAD returns `TamperedOrCorrupted`; empty AAD equals `null`.
  3. Tamper rejection: flipping 1 bit in IV, ciphertext body, or GCM auth tag returns `TamperedOrCorrupted`.
  4. Input validation: blank alias → `InvalidInput`; payload `< 28` bytes → `InvalidInput`.
  5. Exception mapping & recovery: `UserNotAuthenticatedException` → `UserAuthRequired`; `KeyPermanentlyInvalidatedException` / `InvalidKeyException` / `UnrecoverableKeyException` → `KeyInvalidated`; `ProviderException` / `IllegalStateException` → `CryptoFailure`; missing key on `decrypt()` returns `KeyInvalidated` without auto-creating; `resetKey()` enables fresh encrypt/decrypt.
  6. `ALIAS_BYOK_KEY` policy guard: `encrypt()` / `resetKey()` / `createCipherForAuth()` with `requireUserAuth = false` return `InvalidInput` without creating the key; `allowUnauthenticatedByokFallback = true` permits creation.
  7. `createCipherForAuth()` validation: rejects non-null `iv` in `ENCRYPT_MODE`, null or non-12-byte `iv` in `DECRYPT_MODE`, unsupported modes; accepts valid `ENCRYPT_MODE` and `DECRYPT_MODE`.
  8. Lazy alias isolation & API guards: encrypting with `ALIAS_SESSION_STORE` does NOT create `ALIAS_BYOK_KEY` or `ALIAS_SQLCIPHER_PASSPHRASE`; alias literals are distinct and non-blank; `shouldApplyUnlockedDeviceRequired(26/27) == false`, `(28/36) == true`; `shouldUseAuthParametersApi30(29) == false`, `(30/36) == true`.
  9. Zero secret leakage: `Error.toString()` contains no plaintext/ciphertext/secret exception message.

- [ ] **Step 2: Run targeted unit test to prove RED**
  - Run via `prove_run.py`:
    `python3 scripts/prove_run.py --receipt "$TMPDIR/s019-tdd-red.json" -- ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.KeystoreCryptoTest" --no-daemon`
  - Expected: **non-zero exit** (compilation failure: `KeystoreCrypto` not yet defined).

---

### Task 2: Minimal Complete Implementation (`KeystoreCrypto.kt`)

**Files:**
- Create: `app/src/main/java/com/vghost/dairysathiapp/core/security/KeystoreCrypto.kt`

**Interfaces:**
- Produces exact public API from `SPEC-S019-KEYSTORE` Sections 2–5:
  - Constants: `ALIAS_SESSION_STORE`, `ALIAS_BYOK_KEY`, `ALIAS_SQLCIPHER_PASSPHRASE`, `GCM_IV_LENGTH_BYTES`, `GCM_TAG_LENGTH_BYTES`, `GCM_TAG_LENGTH_BITS`, `MIN_PAYLOAD_LENGTH_BYTES`.
  - Types: `KeystoreResult<T>`, `KeyPolicy`, `internal interface KeystoreBackend`, `internal class AndroidKeystoreBackend`.
  - Methods: `encrypt(...)`, `decrypt(...)`, `deleteKey(alias)`, `hasKey(alias)`, `resetKey(alias, policy)`, `createCipherForAuth(alias, mode, iv, policy)`.
  - Companion helpers: `defaultPolicyFor(alias)`, `packPayload(iv, ciphertextWithTag)`, `unpackPayload(payload)`, `shouldApplyUnlockedDeviceRequired(sdkInt)`, `shouldUseAuthParametersApi30(sdkInt)`.

- [ ] **Step 1: Write `KeystoreCrypto.kt`** matching `SPEC-S019-KEYSTORE` Sections 2–5 verbatim:
  - Synchronize all `KeystoreBackend` operations (`getKey`, `createAesGcmKey`, `deleteKey`, `containsAlias`, atomic `resetKey`) on `keyLock`.
  - Lazy `KeyStore.getInstance("AndroidKeyStore").apply { load(null) }` inside `AndroidKeystoreBackend`.
  - Explicit `setBlockModes(BLOCK_MODE_GCM)`, `setEncryptionPaddings(ENCRYPTION_PADDING_NONE)`, `setKeySize(256)`, `setRandomizedEncryptionRequired(true)`.
  - API 28+ guarded `setUnlockedDeviceRequired`; API 30+ unconditional `setUserAuthenticationParameters` when `requireUserAuth == true` (including timeout `0`); API 26–29 `setUserAuthenticationValidityDurationSeconds` only when `> 0`.
  - Shared `mapCryptoException(alias, t)` checking `UserNotAuthenticatedException` **before** `KeyPermanentlyInvalidatedException` / `InvalidKeyException`, plus `AEADBadTagException`, `UnrecoverableKeyException`, `GeneralSecurityException`, `ProviderException`, `IllegalStateException`.
  - Guard `cipher.updateAAD(associatedData)` on `associatedData != null && associatedData.isNotEmpty()`.

- [ ] **Step 2: Run targeted unit test to prove GREEN**
  - Run via `prove_run.py`:
    `python3 scripts/prove_run.py --receipt "$TMPDIR/s019-tdd-green.json" -- ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.KeystoreCryptoTest" --no-daemon`
  - Expected: **exit 0**, all tests pass, `0` failures, `0` skipped.

---

### Task 3: Verification & Build Check (Phase 6 Handoff)

- [ ] **Step 1: Compile debug APK (no new deps/manifest regressions)**
  - Run via `prove_run.py`:
    `python3 scripts/prove_run.py --receipt "$TMPDIR/s019-build.json" -- ./gradlew :app:assembleDebug --no-daemon`
  - Expected: **exit 0** (`BUILD SUCCESSFUL`).
- [ ] **Step 2: Verify scope diff**
  - Confirm only `app/src/main/java/com/vghost/dairysathiapp/core/security/KeystoreCrypto.kt` and `app/src/test/java/com/vghost/dairysathiapp/core/security/KeystoreCryptoTest.kt` were added under `app/`.
  - Disclose deferred on-device/emulator smoke test for real hardware `AndroidKeyStore` TEE/StrongBox on API 26 & API 36.
