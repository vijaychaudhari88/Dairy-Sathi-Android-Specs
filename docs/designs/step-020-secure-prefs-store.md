# Design Spec — Step 020 `SecurePrefsStore.kt` (`SPEC-S020-SECURE-PREFS`)

- **Parent Ticket:** `STEP-020` ([triage/step-020-secure-prefs-store.md](../../triage/step-020-secure-prefs-store.md))
- **Risk Track:** `High-Assurance` (`full`) — encrypted session/security preferences + approved manifest dependency (`tink-android:1.24.0`)
- **Stage Owner:** `sdlc-architect` (Phase 3 — revised after Phase 3b `PASS_WITH_CHANGES` from fresh reviewer `90f87938-4f8f-4254-9ecb-5c4e9e504b6e`)
- **PRD Anchors:** `ADR-09` (`1.5`), `2.2`, `8.1`, `10.1`, `10.2`, Phase 04 Step 020 (`track-01-phases-01-05-foundation-and-design.md:182-186`)
- **Target Source Path:** `app/src/main/java/com/vghost/dairysathiapp/core/security/SecurePrefsStore.kt`
- **Target Test Path:** `app/src/test/java/com/vghost/dairysathiapp/core/security/SecurePrefsStoreTest.kt`
- **Approved Manifest Edits:**
  - `gradle/libs.versions.toml`: add `tink = "1.24.0"` and `tink-android = { group = "com.google.crypto.tink", name = "tink-android", version.ref = "tink" }`
  - `app/build.gradle.kts`: add `implementation(libs.tink.android)`
- **Platform:** `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, JDK 21
- **Non-Goals:** No edits to `KeystoreCrypto.kt`, `PinSecurityPolicy.kt`, `RoomAppLockRepository`, `AndroidManifest.xml`, or CI workflows; no implementation of Step 021 (`PinManager.kt`), Step 022 (`BiometricByokVault.kt`), Step 023 (`BackupCipher.kt`), or Step 120 (`SqlCipherToggleManager.kt`).

---

## 1. Architecture Alternatives Considered

| Shape | Summary | Pros | Cons | Verdict |
| :--- | :--- | :--- | :--- | :--- |
| **Shape A: Plaintext `preferencesDataStore` + per-field Base64 `KeystoreCrypto` values** | Store encrypted Base64 strings inside standard `Preferences` DataStore. | Zero new deps. | Key names & structure remain plaintext on disk; does not use Google Tink `AndroidKeysetManager` mandated by PRD `10.2`. | Rejected (PO chose Option A) |
| **Shape B: Custom `DataStore<SecurePrefsData>` + Google Tink `1.24.0` `Aead` whole-file encryption** | Serialize all 9 keys to JSON bytes inside `Serializer<SecurePrefsData>`, encrypt/decrypt the entire file payload with Tink `AES256_GCM` + dedicated Android Keystore master key (`android-keystore://dairysathi.secure_prefs_master.v1`), bound with fixed AAD. | Matches PRD `10.2` & Step 020 literally; **both keys and values are unreadable ciphertext on disk**; zero extra serialization libs (uses stdlib `org.json.JSONObject`); avoids Keystore alias collision with `KeystoreCrypto.ALIAS_SESSION_STORE`; pure-JVM testable via `SecurePrefsAead` seam. | Adds `tink-android:1.24.0` dep (requires APK size budget check). | **Selected** |

---

## 2. Canonical Storage Layout & Key Isolation

| Resource | Name / URI | Purpose |
| :--- | :--- | :--- |
| DataStore file | `files/datastore/dairy_sathi_secure_prefs.pb` | Whole-file Tink `AES256_GCM` ciphertext |
| Tink keyset prefs | `dairy_sathi_tink_keyset` (private `SharedPreferences`, key `master_keyset`) | Keyset wrapped by Android Keystore master key |
| Keystore master key URI | `android-keystore://dairysathi.secure_prefs_master.v1` | Dedicated Tink KEK alias (fixes Phase 3b #1 — NO collision with `KeystoreCrypto.ALIAS_SESSION_STORE`) |
| Associated Data (AAD) | `"dairysathi.secure_prefs.v1".toByteArray(Charsets.UTF_8)` | Prevents cross-file ciphertext transplant |

**Strict Key Isolation:** Owns `dairysathi.secure_prefs_master.v1` exclusively. Never reads, creates, or deletes `KeystoreCrypto.ALIAS_SESSION_STORE`, `KeystoreCrypto.ALIAS_BYOK_KEY`, or `KeystoreCrypto.ALIAS_SQLCIPHER_PASSPHRASE`. Never touches Room SQLite DB files.

---

## 3. Data Contract (`SecurePrefsData`)

Package: `com.vghost.dairysathiapp.core.security`

```kotlin
data class SecurePrefsData(
    val deviceId: String? = null,
    val authTokenLastRefreshEpochMs: Long = 0L,
    val lastActiveEpochMs: Long = 0L,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val pinFailedAttempts: Int = 0,
    val pinLockoutUntilMs: Long = 0L,
    val sqlcipherEnabled: Boolean = false,
    val rollingClockOffsetsJson: String = "[]",
)
```

Canonical JSON keys inside encrypted blob (matching Step 020 verbatim):
- `device_id` (`String?`)
- `auth_token_last_refresh` (`Long`)
- `last_active_epoch_ms` (`Long`)
- `pin_hash` (`String?`)
- `pin_salt` (`String?`)
- `pin_failed_attempts` (`Int`)
- `pin_lockout_until_ms` (`Long`)
- `sqlcipher_enabled` (`Boolean`)
- `rolling_clock_offsets_json` (`String`, defaults to `"[]"`)

**Android `org.json.JSONObject` null-safety (fixes Phase 3b #3):** Use an `optNullableString(key)` helper checking `if (!has(key) || isNull(key)) null else getString(key)` for `device_id`, `pin_hash`, and `pin_salt` so JSON `null` never returns the literal string `"null"`. For `rolling_clock_offsets_json`, fall back to `"[]"` when absent or `isNull`.

---

## 4. Public Contract (`SecurePrefsStore.kt`)

### Internal Testability Seam
```kotlin
internal interface SecurePrefsAead {
    fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray
    fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray
    fun resetKeyset()
}
```
- **Production implementation:** `TinkAndroidAead(context: Context, keysetPrefsName: String = DEFAULT_KEYSET_PREFS_NAME, masterKeyUri: String = MASTER_KEY_URI)`
  - Guards `getOrCreateAead()`, `encrypt()`, `decrypt()`, and `resetKeyset()` under the **same `synchronized(keysetLock)`** (fixes Phase 3b #2).
  - Lazily registers `AeadConfig.register()` and builds `AndroidKeysetManager` with `KeyTemplates.get("AES256_GCM")` and `.withMasterKeyUri(masterKeyUri)`.
  - `resetKeyset()` clears the keyset `SharedPreferences` entry via **synchronous `.commit()`** (never `.apply()`), removes `dairysathi.secure_prefs_master.v1` from `AndroidKeyStore` (ignoring missing alias), clears cached `Aead`, and forces lazy regeneration on next encrypt.
- **Test implementation:** Pure-JVM Tink `KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))` (or fake toggleable failing AEAD for corruption recovery tests).

### Privacy-Safe Recovery Event Hook
```kotlin
enum class SecurePrefsEventReason {
    KEYSTORE_ERROR,
    DECRYPT_FAILED,
    CORRUPT_PAYLOAD,
    RECOVERY_RESET,
}
```
Optional callback `(event: String, reason: SecurePrefsEventReason) -> Unit` — emits bounded enum names only; **never** logs key bytes, IVs, ciphertexts, plaintexts, PIN hashes, salts, device IDs, or raw exception messages.

### Methods on `@Singleton class SecurePrefsStore`
- `val dataFlow: Flow<SecurePrefsData>`
- `suspend fun readSnapshot(): SecurePrefsData`
- `suspend fun update(transform: (SecurePrefsData) -> SecurePrefsData): SecurePrefsData`
- Convenience typed setters (delegating to `update`):
  - `setDeviceId(deviceId: String?)`
  - `setAuthTokenLastRefreshEpochMs(epochMs: Long)`
  - `setLastActiveEpochMs(epochMs: Long)`
  - `setPinCredentials(pinHash: String?, pinSalt: String?)`
  - `setPinLockoutState(failedAttempts: Int, lockoutUntilMs: Long)`
  - `setSqlcipherEnabled(enabled: Boolean)`
  - `setRollingClockOffsetsJson(json: String)`
- `suspend fun clearAll()` — resets stored data to `SecurePrefsData()` defaults without deleting Room DB.

---

## 5. Corruption & Key-Invalidation Recovery Flow

```mermaid
flowchart TD
    Read["DataStore readFrom(input)"] --> Empty{"input empty?"}
    Empty -- yes --> Default["Return SecurePrefsData()"]
    Empty -- no --> Decrypt["aead.decrypt(bytes, AAD)"]
    Decrypt -- ok --> Parse["JSONObject parse -> SecurePrefsData"]
    Parse -- ok --> Return["Return SecurePrefsData"]
    Decrypt -- "GeneralSecurityException / KeyStoreException" --> Corrupt["Throw CorruptionException (static msg, NO raw cause)"]
    Parse -- "JSONException / IllegalArgumentException" --> CorruptPayload["Throw CorruptionException (CORRUPT_PAYLOAD, static msg)"]
    Corrupt --> Handler["ReplaceFileCorruptionHandler"]
    CorruptPayload --> HandlerPayload["ReplaceFileCorruptionHandler (no key rotation)"]
    Handler --> Reset["aead.resetKeyset() + emit RECOVERY_RESET"]
    Reset --> SafeDefault["Return SecurePrefsData() (Room DB untouched)"]
    HandlerPayload --> SafeDefaultPayload["Emit CORRUPT_PAYLOAD, keep keyset, return SecurePrefsData()"]
```

- **Stream ownership & cause privacy (fixes Phase 3b #6):** `Serializer.readFrom` / `writeTo` MUST NOT close DataStore-owned `input`/`output` streams. `CorruptionException` MUST use a static privacy-safe message with **no raw exception `cause`**. Distinguish crypto/key corruption (resets keyset) from `CORRUPT_PAYLOAD` (valid decrypt + invalid JSON: replaces corrupt DataStore file without needlessly rotating the Keystore key).
- On `writeTo(t, output)`: only call `output.write(ciphertext)` *after* `aead.encrypt(...)` succeeds. If `aead.encrypt(...)` fails with `KeyStoreException` / `GeneralSecurityException`, reset the corrupted keyset once, retry `encrypt(...)`, and surface a bounded error only if the retry also fails (preventing infinite loops).
- `ReplaceFileCorruptionHandler` guarantees **app launch never crashes** on corrupted keys or tampered ciphertext files.
- **Backup note:** `AndroidManifest.xml:24` already sets `android:allowBackup="false"`. Android 12+ explicit `android:dataExtractionRules` is deferred (out of scope because `AndroidManifest.xml` is untouched in Step 020).

---

## 6. Test Plan (`SecurePrefsStoreTest.kt`, `@RunWith(RobolectricTestRunner::class)`)

1. **Ciphertext-at-rest proof:** Write string AND numeric sentinel values (`device_id = "dev-sentinel-123"`, `auth_token_last_refresh = 1735700000123L`, `last_active_epoch_ms = 1735700009999L`, `pin_hash = "hash-sentinel-xyz"`, `pin_salt = "salt-sentinel-abc"`, `pin_lockout_until_ms = 1735700060000L`, `rolling_clock_offsets_json = "[120,-45]"`); assert raw file bytes contain **no** plaintext string/numeric sentinel or JSON key name.
2. **All-9-keys round-trip (+ null safety):** Write all 9 fields including explicit `null` values, **cancel and join** the first test `CoroutineScope` before creating a fresh `SecurePrefsStore` on the same file (avoiding DataStore duplicate-instance `IllegalStateException`), and verify exact round-trip (no literal `"null"` strings).
3. **Defaults when empty/missing:** New empty store returns expected defaults (`null`, `0L`, `0`, `false`, `"[]"`).
4. **Tamper rejection, truncation & safe recovery:** Flip a byte in the encrypted DataStore file AND test a truncated file (e.g., 5 bytes) → `readSnapshot()` resets keyset once, emits `RECOVERY_RESET`, and returns `SecurePrefsData()` without crashing.
5. **Valid ciphertext with corrupt JSON (`CORRUPT_PAYLOAD`):** Encrypt `"not-json{"` with the valid AEAD and write to file → recovery returns `SecurePrefsData()`, emits `CORRUPT_PAYLOAD`, and **does NOT rotate/reset the keyset**.
6. **Simulated `KeyStoreException` recovery:** Inject failing AEAD on decrypt → resets keyset, recovers cleanly to defaults, and subsequent writes succeed with the recreated key.
7. **`writeTo()` retry-once-then-surface:** Fail 1st `encrypt()` → resets keyset once, retries, and succeeds. Fail both 1st and 2nd `encrypt()` → surfaces bounded error with no infinite loop and leaves prior file intact.
8. **AAD mismatch rejection:** Decrypting valid ciphertext under wrong AAD fails and triggers safe recovery.
9. **Privacy check:** Recovery callback receives only bounded `SecurePrefsEventReason` enum values (no secret/plaintext substrings); `CorruptionException` has `cause == null`.
10. **Room DB untouched:** Create a real sentinel `.db` file in a temp directory alongside DataStore; assert it remains byte-identical after recovery.

---

## 7. Verification Gates (Phase 6)
- `adev ./gradlew testDebugUnitTest --no-daemon` (including `SecurePrefsStoreTest`)
- `adev ./gradlew assembleDebug --no-daemon`
- `adev ./gradlew assembleRelease --no-daemon && adev ./gradlew verifyApkSizeBudget --no-daemon` (measure exact byte delta from `tink-android:1.24.0` against `14 MB` warn / `15 MB` fail budget; if unminified release APK breaches `15 MB`, escalate to PO/Tech Lead before enabling R8).
