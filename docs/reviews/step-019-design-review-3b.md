# Phase 3b Fresh-Context Design Review — Step 019 (`SPEC-S019-KEYSTORE`)

- **Spec Reviewed:** [docs/designs/step-019-keystore-crypto.md](../designs/step-019-keystore-crypto.md)
- **Reviewer:** Fresh-context isolated subagent (`5c17ccea-7547-4eca-8ef6-b659008999ad`, read-only `research`)
- **Timestamp:** `2026-12-31T04:44:11Z`
- **Verdict:** `PASS_WITH_CHANGES` (`2 BLOCKER`, `5 MAJOR`, `3 MINOR` — all 10 resolved in revised `SPEC-S019-KEYSTORE`)

## Findings & Resolution

| # | Severity | Finding | Resolution in `SPEC-S019-KEYSTORE` |
| :---: | :--- | :--- | :--- |
| 1 | `BLOCKER` | `UserNotAuthenticatedException` extends `InvalidKeyException` and was misclassified as `KeyInvalidated`. | Added `KeystoreResult.Error.UserAuthRequired(alias)`; matched **before** `KeyPermanentlyInvalidatedException` / `InvalidKeyException`. |
| 2 | `BLOCKER` | Default `KeyPolicy(requireUserAuth = false)` could permanently downgrade `ALIAS_BYOK_KEY`. | Added `validateAliasAndPolicy()` rejecting unauthenticated `ALIAS_BYOK_KEY` creation unless `allowUnauthenticatedByokFallback = true`. |
| 3 | `MAJOR` | Contradictory wire format draft wording and `> 28` vs `>= 28` payload check. | Removed draft text; froze `[12-byte IV][ciphertext \|\| 16-byte GCM tag]` (`>= 28` bytes). |
| 4 | `MAJOR` | Incomplete exception mapping (`encrypt()`, `ProviderException`, `IllegalStateException`, `UnrecoverableKeyException`). | Unified `mapCryptoException()` across `encrypt()`, `decrypt()`, `resetKey()`, and `createCipherForAuth()` (later extended with `IllegalArgumentException` in polish pass). |
| 5 | `MAJOR` | API 30+ `setUserAuthenticationParameters` skipped when `userAuthValiditySeconds == 0` (breaks `DEVICE_CREDENTIAL`). | Always calls `setUserAuthenticationParameters` on API 30+ when `requireUserAuth == true` (including timeout `0`). |
| 6 | `MAJOR` | `createCipherForAuth` lacked `mode`/`iv` validation and shared wire-format helpers. | Enforces `iv == null` for `ENCRYPT_MODE`, `iv.size == 12` for `DECRYPT_MODE`; exposes `packPayload` / `unpackPayload`. |
| 7 | `MAJOR` | `setUnlockedDeviceRequired(true)` on session/SQLCipher aliases may break locked-screen `02:00 AM` `WorkManager` jobs. | Set `requireUnlockedDevice = false` for `ALIAS_SESSION_STORE` & `ALIAS_SQLCIPHER_PASSPHRASE` (`true` for `ALIAS_BYOK_KEY`). **Pending explicit user yes/no confirmation.** |
| 8 | `MINOR` | Lock scope & `KeyStore.load(null)` init. | Synchronized all `KeystoreBackend` access on `keyLock`; lazy `KeyStore.load(null)` inside `AndroidKeystoreBackend`. |
| 9 | `MINOR` | Empty `associatedData` guard. | Calls `cipher.updateAAD` only when `associatedData != null && associatedData.isNotEmpty()`. |
| 10 | `MINOR` | Explicit GCM builder flags. | Explicitly sets `BLOCK_MODE_GCM` and `ENCRYPTION_PADDING_NONE`. |
