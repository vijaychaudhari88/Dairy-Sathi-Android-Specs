# Phase 3b Design Review — Step 020 (`SPEC-S020-SECURE-PREFS`)

- **Reviewer:** Fresh-context subagent `90f87938-4f8f-4254-9ecb-5c4e9e504b6e` (read-only, zero author rationale)
- **Reviewed Spec:** [docs/designs/step-020-secure-prefs-store.md](../designs/step-020-secure-prefs-store.md)
- **Parent Ticket:** [triage/step-020-secure-prefs-store.md](../../triage/step-020-secure-prefs-store.md)
- **Verdict:** `PASS_WITH_CHANGES`
- **Status:** All findings folded into `docs/designs/step-020-secure-prefs-store.md` before Phase 4/5.

---

## Verbatim Review Report (`90f87938-4f8f-4254-9ecb-5c4e9e504b6e`)

### Phase 3b Design Review — `SPEC-S020-SECURE-PREFS` (`SecurePrefsStore.kt`)

**Verdict:** `PASS_WITH_CHANGES`

Shape B (`DataStore<SecurePrefsData>` + Tink `1.24.0` `AES256_GCM` whole-file encryption with `SecurePrefsAead` seam) is sound and satisfies PRD `10.2`, `minSdk = 26`, and offline-first ₹0 rules. However, several concrete crypto, concurrency, DataStore `1.3.0`, and test-plan gaps must be fixed in the spec before Phase 4/5.

---

#### Findings

1. **`[MAJOR]` Android Keystore Alias Collision & Cross-Component Key Destruction**
   - **Where:** `docs/designs/step-020-secure-prefs-store.md` §2 ("Keystore master key URI"), §4 (`TinkAndroidAead.resetKeyset()`) vs. `KeystoreCrypto.kt` (`ALIAS_SESSION_STORE = "dairysathi.session_store.v1"`).
   - **Issue:** `TinkAndroidAead` reuses `KeystoreCrypto.ALIAS_SESSION_STORE` as its `AndroidKeysetManager` KEK and `resetKeyset()` calls `ks.deleteEntry(alias)`. Sharing one Android Keystore key between raw `Cipher` operations (`KeystoreCrypto`) and Tink envelope encryption violates key separation:
     - If any future caller encrypts data via `KeystoreCrypto.encrypt(ALIAS_SESSION_STORE, ...)`, a single `SecurePrefsStore` recovery permanently destroys those payloads.
     - Conversely, `KeystoreCrypto.resetKey(ALIAS_SESSION_STORE)` or `deleteKey(...)` wipes Tink's master key and invalidates `SecurePrefsStore`.
     - If `KeystoreCrypto` creates the key first with an incompatible policy, `AndroidKeysetManager.build()` can fail.
   - **Fix:** Use a **dedicated Tink master key alias** (e.g., `android-keystore://dairysathi.secure_prefs_master.v1`) owned exclusively by `SecurePrefsStore`. This avoids any collision without editing `KeystoreCrypto.kt`.

2. **`[MAJOR]` `resetKeyset()` Locking, Synchronous `.commit()`, and Over-Broad Reset Trigger**
   - **Where:** `docs/designs/step-020-secure-prefs-store.md` §4 (`TinkAndroidAead`), §5 (Mermaid recovery flow).
   - **Issues:**
     - Spec states lazy init runs under `synchronized(lock)`, but does not require `resetKeyset()`, `encrypt()`, and `decrypt()` to coordinate on the same lock — risking a race where one thread deletes the keyset/alias while another initializes or uses a stale `Aead`.
     - Deleting the Tink keyset `SharedPreferences` entry must use **`.commit()` (synchronous)**, not `.apply()`, so immediate regeneration cannot read stale prefs.
     - Triggering `aead.resetKeyset()` on **`CORRUPT_PAYLOAD` (valid decryption, invalid JSON)** unnecessarily churns the Keystore key when only the DataStore file was corrupted.
   - **Fix:** Guard `getOrCreateAead()`, `encrypt()`, `decrypt()`, and `resetKeyset()` under the same `synchronized(lock)` (or explicit `keysetLock`); require `prefs.edit().clear().commit()`; emit bounded `KEYSTORE_ERROR` / `DECRYPT_FAILED` / `CORRUPT_PAYLOAD` / `RECOVERY_RESET` events; and consider resetting the keyset only on `GeneralSecurityException` / `KeyStoreException` / `AEADBadTagException` (or explicitly document why `CORRUPT_PAYLOAD` also rotates the key).

3. **`[MAJOR]` `JSONObject.optString` `"null"` Bug & Robolectric Test Runner Requirement**
   - **Where:** `docs/designs/step-020-secure-prefs-store.md` §1 (Shape B), §3 (`SecurePrefsData`), §6 (`SecurePrefsStoreTest.kt`).
   - **Issue:** On Android's `org.json.JSONObject`, when a field is explicitly stored as JSON `null` (`JSONObject.NULL`), `optString("device_id", null)` can return the literal string `"null"` instead of Kotlin `null`. Also, bare JUnit tests hit the Android `org.json` stub (`RuntimeException("Stub!")`).
   - **Fix:** Specify an `optNullableString(key)` helper that checks `if (!has(key) || isNull(key)) null else getString(key)` for `device_id`, `pin_hash`, and `pin_salt` (and handle `isNull` on `rolling_clock_offsets_json` defaulting to `"[]"`). Specify `@RunWith(RobolectricTestRunner::class)` for `SecurePrefsStoreTest` (already configured via `isIncludeAndroidResources = true` and `robolectric:4.18.1`).

4. **`[MAJOR]` Test Plan Gaps (`writeTo` Retry, Corrupt JSON, Truncation, Room Sentinel, DataStore Lifecycle)**
   - **Where:** `docs/designs/step-020-secure-prefs-store.md` §6 (Test Plan).
   - **Issues:**
     - **DataStore duplicate-instance trap:** Test 2 creates "a fresh `SecurePrefsStore` instance on the same file". DataStore `1.3.0` throws `IllegalStateException` if two active instances point to the same file path in the same process unless the first `CoroutineScope` is cancelled/joined first.
     - **`writeTo()` retry-once-then-surface** (promised in §5) has no test case (1st `encrypt()` fails -> reset once + retry succeeds; 2nd `encrypt()` also fails -> bounded error surfaced, no infinite loop, prior file intact).
     - Missing tests for **truncated file** (e.g., 1–10 bytes) and **valid ciphertext with corrupt JSON** (`CORRUPT_PAYLOAD` path).
     - Test 1 checks string sentinels only; add numeric sentinels (e.g., `auth_token_last_refresh`, `last_active_epoch_ms`, `pin_lockout_until_ms`).
     - Test 8 should assert against a real sentinel DB file in the database directory that remains intact/byte-identical after recovery.
   - **Fix:** Add these cases and explicitly note cancelling the first test scope before reopening the same file path.

5. **`[MINOR]` `verifyApkSizeBudget` Requires `assembleRelease` First (and Release Minification Is Off)**
   - **Where:** `docs/designs/step-020-secure-prefs-store.md` §7; `app/build.gradle.kts:33,109-112`.
   - **Issue:** `verifyApkSizeBudget` throws if no APK exists in `outputs/apk/release` (must run `assembleRelease` first). Because `release { isMinifyEnabled = false }`, adding `tink-android:1.24.0` unminified may approach or exceed the `14 MB` warn / `15 MB` fail thresholds.
   - **Fix:** Update §7 to run `adev ./gradlew assembleRelease --no-daemon` before `./gradlew verifyApkSizeBudget` and state the contingency (PO/Tech Lead decision) if unminified delta breaches `15 MB`.

6. **`[MINOR]` `CorruptionException` Cause & `Serializer` Stream Ownership**
   - **Where:** `docs/designs/step-020-secure-prefs-store.md` §5.
   - **Fix:** Explicitly state that:
     - `Serializer.readFrom` / `writeTo` must **not** close DataStore-owned `input`/`output` streams, and `writeTo` only calls `output.write(ciphertext)` *after* `aead.encrypt(...)` succeeds.
     - Throw `CorruptionException` with a static privacy-safe message and **no raw exception `cause`** so downstream loggers cannot print underlying crypto/exception text.
     - Note in §5 that `AndroidManifest.xml:24` already sets `android:allowBackup="false"`.

7. **`[MINOR]` `tink-android` Package Artifact Note**
   - **Where:** `docs/designs/step-020-secure-prefs-store.md` header (`tink-android:1.24.0`).
   - **Note:** Correctly specifies `com.google.crypto.tink:tink-android:1.24.0` (not JVM-only `tink`). `minSdk = 26` and `targetSdk = 36` are compatible.

---

#### Unchecked / Deferred Items
- **Real-device TEE / StrongBox smoke test:** Hardware-backed `AndroidKeyStore` generation, invalidation, and `resetKeyset()` behavior cannot be fully proven on JVM/Robolectric.
- **R8 / ProGuard verification for Tink:** `app/proguard-rules.pro` has no Tink rules yet (`isMinifyEnabled = false`); verify Tink consumer keep rules during Phase 46 Step 271 R8 activation.
- **Android 12+ (`targetSdk = 36`) `android:dataExtractionRules`:** `allowBackup="false"` is set (`AndroidManifest.xml:24`), while explicit device-to-device transfer exclusion via `dataExtractionRules` is deferred (out of scope because `AndroidManifest.xml` is untouched in Step 020).
- **Exact APK byte delta for `tink-android:1.24.0`:** Cannot be measured until Phase 5/6 after approved manifest edits and `assembleRelease`.
- **Consumer wiring:** `RoomAppLockRepository` / `PinSecurityPolicy.kt` (Step 021 `PinManager.kt`) and `DualTimestamp.kt:61` persistence hook remain out of scope for Step 020.

---

## Resolution Summary (Folded into `docs/designs/step-020-secure-prefs-store.md`)

- **#1 (`[MAJOR]`):** Switched master key URI to dedicated `android-keystore://dairysathi.secure_prefs_master.v1` (§1, §2).
- **#2 (`[MAJOR]`):** Unified `synchronized(keysetLock)` across `getOrCreateAead()`, `encrypt()`, `decrypt()`, and `resetKeyset()`; required synchronous `.commit()` for keyset clear; separated `CORRUPT_PAYLOAD` (no key rotation) from crypto/key errors (§4, §5).
- **#3 (`[MAJOR]`):** Added `optNullableString(key)` helper (and `"[]"` fallback for `rolling_clock_offsets_json`) and specified `@RunWith(RobolectricTestRunner::class)` (§3, §6).
- **#4 (`[MAJOR]`):** Expanded §6 test plan to 10 cases covering numeric sentinels, scope cancel/join before reopening same file, truncation, valid-ciphertext corrupt-JSON (`CORRUPT_PAYLOAD`), `writeTo()` retry-once-then-surface, `cause == null`, and byte-identical sentinel `.db` file.
- **#5 (`[MINOR]`):** Updated §7 to run `adev ./gradlew assembleRelease --no-daemon` before `./gradlew verifyApkSizeBudget` with `15 MB` escalation contingency.
- **#6 (`[MINOR]`):** Documented non-closing DataStore stream contract, write-after-encrypt ordering, static `CorruptionException` message with no raw `cause`, and `AndroidManifest.xml:24` `android:allowBackup="false"` (§5).
- **#7 (`[MINOR]`):** Confirmed `com.google.crypto.tink:tink-android:1.24.0` artifact matches Android target.
