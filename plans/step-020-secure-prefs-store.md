# Step 020 `SecurePrefsStore.kt` Implementation Plan

> **For agentic workers:** Use `executing-plans` (Phase 5 `sdlc-coding`) to implement this plan task-by-task with failing-first TDD (`RED → GREEN`) and `scripts/prove_run.py` receipts.

**Goal:** Implement `SecurePrefsStore.kt` — Jetpack DataStore `1.3.0` encrypted whole-file via Google Tink `1.24.0` (`AndroidKeysetManager` + dedicated Android Keystore AES-256-GCM master key `dairysathi.secure_prefs_master.v1`) storing all 9 Step 020 keys with safe corruption/key-loss recovery that preserves Room DB intact.

**Architecture:** `@Singleton class SecurePrefsStore` in `com.vghost.dairysathiapp.core.security` wraps a custom `DataStore<SecurePrefsData>` backed by `Serializer<SecurePrefsData>` (stdlib `org.json.JSONObject`, null-safe `optNullableString`) and an internal `SecurePrefsAead` seam (`TinkAndroidAead` in production; software Tink `KeysetHandle` + injectable failing AEAD in Robolectric tests). Keyset lifecycle (`getOrCreateAead`, `encrypt`, `decrypt`, `resetKeyset`) shares a single `synchronized(keysetLock)`.

**Tech Stack:** Kotlin `2.4.21`, Jetpack DataStore `1.3.0`, Google Tink `com.google.crypto.tink:tink-android:1.24.0`, Android SDK (`minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, JDK 21), Hilt `@Inject`/`@Singleton`, Robolectric `4.18.1`, JUnit `4.13.2`.

**Spec:** [docs/designs/step-020-secure-prefs-store.md](../docs/designs/step-020-secure-prefs-store.md) (`SPEC-S020-SECURE-PREFS`, revised after Phase 3b fresh review `90f87938-4f8f-4254-9ecb-5c4e9e504b6e`).
**Ticket:** [triage/step-020-secure-prefs-store.md](../triage/step-020-secure-prefs-store.md).

## Global Constraints

- Package MUST be `com.vghost.dairysathiapp.core.security` (NOT `com.dairysathi.app`).
- Approved manifest edits ONLY: add `tink = "1.24.0"` + `tink-android` to `gradle/libs.versions.toml` and `implementation(libs.tink.android)` to `app/build.gradle.kts`. No edits to `AndroidManifest.xml`, `KeystoreCrypto.kt`, `PinSecurityPolicy.kt`, `RoomAppLockRepository`, or CI workflows.
- Dedicated master key alias: `MASTER_KEY_ALIAS = "dairysathi.secure_prefs_master.v1"` (`android-keystore://dairysathi.secure_prefs_master.v1`). NEVER touch `KeystoreCrypto.ALIAS_SESSION_STORE`, `ALIAS_BYOK_KEY`, or `ALIAS_SQLCIPHER_PASSPHRASE`.
- Associated Data (AAD): `"dairysathi.secure_prefs.v1".toByteArray(Charsets.UTF_8)`.
- All 9 JSON keys verbatim: `device_id`, `auth_token_last_refresh`, `last_active_epoch_ms`, `pin_hash`, `pin_salt`, `pin_failed_attempts`, `pin_lockout_until_ms`, `sqlcipher_enabled`, `rolling_clock_offsets_json`.
- `org.json.JSONObject` null-safety: `optNullableString(key)` checks `if (!has(key) || isNull(key)) null else getString(key)` (never returns literal `"null"`).
- `synchronized(keysetLock)` guards `getOrCreateAead()`, `encrypt()`, `decrypt()`, and `resetKeyset()`; keyset prefs clearing uses synchronous `.commit()`.
- `Serializer.readFrom` / `writeTo` MUST NOT close DataStore-owned streams; `writeTo` writes bytes only *after* `encrypt()` succeeds; `CorruptionException` uses static privacy-safe message with `cause = null`.
- `CORRUPT_PAYLOAD` (valid decrypt + invalid JSON) replaces only the DataStore file without rotating the Keystore key.
- Single-process Gradle only (`--no-daemon`); receipts in `$TMPDIR`.

## Review Focus

1. Android `JSONObject.optString("device_id", null)` returning literal `"null"` on `JSONObject.NULL` → pinned by explicit null round-trip test.
2. DataStore `1.3.0` throwing `IllegalStateException` when two active instances target the same file → test cancels and joins first `CoroutineScope` before reopening.
3. `CORRUPT_PAYLOAD` (valid ciphertext, bad JSON) needlessly rotating Keystore keys → pinned by asserting `resetCount == 0` on valid-decrypt bad-JSON recovery.
4. `writeTo()` leaving partial/corrupted file or infinite-looping on repeated `encrypt()` failure → pinned by 1-fail-retry-succeeds and 2-fail-surfaces-error tests.
5. `CorruptionException` leaking raw secrets or crypto exception messages via `cause` → pinned by asserting `cause == null` and bounded `SecurePrefsEventReason` enum values only.

---

## File Structure

- **Modify:** `gradle/libs.versions.toml` (add `tink = "1.24.0"` + `tink-android` library)
- **Modify:** `app/build.gradle.kts` (add `implementation(libs.tink.android)`)
- **Create:** `app/src/main/java/com/vghost/dairysathiapp/core/security/SecurePrefsStore.kt`
- **Create:** `app/src/test/java/com/vghost/dairysathiapp/core/security/SecurePrefsStoreTest.kt`

---

### Task 1: Add Approved Dependency (`tink-android:1.24.0`)

- [x] **Step 1:** Add `tink = "1.24.0"` and `tink-android = { group = "com.google.crypto.tink", name = "tink-android", version.ref = "tink" }` to `gradle/libs.versions.toml`.
- [x] **Step 2:** Add `implementation(libs.tink.android)` to `app/build.gradle.kts`.

---

### Task 2: Failing-First Robolectric Test Suite (`SecurePrefsStoreTest.kt`)

**Files:**
- Create: `app/src/test/java/com/vghost/dairysathiapp/core/security/SecurePrefsStoreTest.kt` (`@RunWith(RobolectricTestRunner::class)`)

- [x] **Step 1: Write all 10 test cases from `SPEC-S020-SECURE-PREFS` §6:**
  1. Ciphertext-at-rest proof (string AND numeric sentinels + JSON key names absent from raw file bytes).
  2. All-9-keys round-trip + explicit `null` safety (`cancel` + `join` first scope before reopening same file).
  3. Defaults on new empty store (`null`, `0L`, `0`, `false`, `"[]"`).
  4. Tamper (flipped byte) + truncation (5 bytes) → `resetKeyset()` called once, `RECOVERY_RESET` emitted, returns defaults.
  5. Valid ciphertext + invalid JSON (`"not-json{"`) → returns defaults, emits `CORRUPT_PAYLOAD`, `resetCount == 0`.
  6. Simulated `KeyStoreException` on decrypt → resets keyset, returns defaults, subsequent write succeeds.
  7. `writeTo()` retry-once-then-surface (fail once → reset + retry succeeds; fail twice → throws bounded error, no infinite loop, prior file intact).
  8. AAD mismatch rejection → triggers safe recovery.
  9. Privacy check (only bounded `SecurePrefsEventReason` values emitted; `CorruptionException.cause == null`).
  10. Real sentinel `.db` file beside DataStore remains byte-identical after recovery.

- [x] **Step 2: Run targeted test to prove RED**
  - `python3 scripts/prove_run.py --receipt "$TMPDIR/s020-tdd-red.json" -- ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.SecurePrefsStoreTest" --no-daemon`
  - Expected: **non-zero exit** (missing `SecurePrefsStore`).

---

### Task 3: Minimal Complete Implementation (`SecurePrefsStore.kt`)

**Files:**
- Create: `app/src/main/java/com/vghost/dairysathiapp/core/security/SecurePrefsStore.kt`

- [x] **Step 1: Write `SecurePrefsStore.kt`** matching `SPEC-S020-SECURE-PREFS` §§2–5 verbatim:
  - `SecurePrefsData` (all 9 keys + defaults) + `SecurePrefsEventReason` enum.
  - `internal interface SecurePrefsAead` (`encrypt`, `decrypt`, `resetKeyset`).
  - `internal class TinkAndroidAead` with `synchronized(keysetLock)`, lazy `AeadConfig.register()`, `AndroidKeysetManager` using `android-keystore://dairysathi.secure_prefs_master.v1`, synchronous `.commit()` on clear, Keystore entry deletion ignoring missing alias.
  - `internal class SecurePrefsSerializer` using `org.json.JSONObject`, `optNullableString`, non-closing stream contract, static `CorruptionException` (`cause = null`), distinguishing crypto error (resets keyset) vs. `CORRUPT_PAYLOAD` (no key rotation).
  - `@Singleton class SecurePrefsStore` with `@Inject constructor(@ApplicationContext context: Context)` plus `internal constructor(...)` for tests, exposing `dataFlow`, `readSnapshot()`, `update(...)`, all 7 typed convenience setters, and `clearAll()`.
  - `writeTo()` single-retry on `KeyStoreException` / `GeneralSecurityException` before surfacing bounded error; writes only *after* `encrypt()` succeeds.

- [x] **Step 2: Run targeted test to prove GREEN**
  - `python3 scripts/prove_run.py --receipt "$TMPDIR/s020-tdd-green.json" -- ./gradlew :app:testDebugUnitTest --tests "com.vghost.dairysathiapp.core.security.SecurePrefsStoreTest" --no-daemon`
  - Expected: **exit 0**, all tests pass, `0` failures, `0` skipped.

---

### Task 4: Phase 6 Verification & APK Budget Check

- [x] **Step 1:** Run full debug build & unit tests (`--no-daemon`) with `prove_run.py` receipts.
- [x] **Step 2:** Run `assembleRelease` + `verifyApkSizeBudget` (`--no-daemon`) to record exact `tink-android:1.24.0` APK byte delta; escalate if unminified APK exceeds `15 MB`.
- [x] **Step 3:** Confirm diff scope (`gradle/libs.versions.toml`, `app/build.gradle.kts`, `SecurePrefsStore.kt`, `SecurePrefsStoreTest.kt`).
