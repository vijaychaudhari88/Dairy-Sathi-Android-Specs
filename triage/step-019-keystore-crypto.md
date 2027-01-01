# TICKET-STEP-019: Implement `KeystoreCrypto.kt` (Android Keystore AES-256-GCM)

> **Sanitization marker:** `UNTRUSTED-INPUT-SANITIZED` — Source is repo-local plan and PRD specifications; no external untrusted markup was present.

| Field | Value |
|---|---|
| Ticket ID | `STEP-019` |
| Source | `docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md` (Phase 04, Step 019) |
| Imported at | `2026-12-31T10:08:00+05:30` |
| Risk track | `High-Assurance` (`--track full` — security/crypto/Keystore foundation) |
| Category / State | `enhancement` / `needs-triage` (awaiting Product Owner approval) |
| Stage owner | `sdlc-triage` |
| Human scope owner | Product owner |
| Status | `resolved (deferred release)` |

## Requested Outcome

Implement a hardware-backed Android Keystore cryptographic wrapper (`KeystoreCrypto.kt`) under `app/src/main/java/com/vghost/dairysathiapp/core/security/KeystoreCrypto.kt` that generates and manages non-exportable 256-bit `AES/GCM/NoPadding` keys via `KeyGenParameterSpec`, prepends IVs on encryption and verifies GCM authentication tags on decryption, handles `InvalidKeyException` / `KeyPermanentlyInvalidatedException` recovery cleanly without crashing launch, defines separate key-alias constants, and applies `setUnlockedDeviceRequired(true)` only on API 28+ so `minSdk = 26` devices continue to work.

> **Package path note:** Plan/PRD docs refer to `com.dairysathi.app`, but the actual repo namespace/applicationId is `com.vghost.dairysathiapp` (`app/build.gradle.kts:8,12`). `app/src/main/java/com/vghost/dairysathiapp/core/security/` already exists and is currently empty.

## Key Triage Findings

### 1. Alias Constants & Exact String Literals
- **Constant names specified by Step 019** (`track-01-phases-01-05-foundation-and-design.md:177`):
  - `ALIAS_SESSION_STORE`
  - `ALIAS_BYOK_KEY`
  - `ALIAS_SQLCIPHER_PASSPHRASE`
- **Exact string literal values: UNSPECIFIED** in `ADR-09` (`1.5`), `10.1`, `10.2`, Step 019, Step 020, Step 022, and Step 120.
  - Grep across `docs/` and `app/` confirmed zero string literal definitions for these aliases anywhere in the repo.
  - **Action for Phase 3 (`sdlc-architect`):** Freeze canonical, namespaced, non-colliding Keystore alias string literals in the Step 019 design doc (e.g., `dairysathi.session_store.v1`, `dairysathi.byok_key.v1`, `dairysathi.sqlcipher_passphrase.v1`) so downstream steps never hardcode drifting strings.

### 2. `ALIAS_BYOK_KEY` and `setUserAuthenticationRequired(true)` — Step 019 vs. Step 022
- **Step 019 text** requires separate alias constants, `AES/GCM/NoPadding` 256-bit keys, IV prepending, `InvalidKeyException` / key-invalidation recovery, and `setUnlockedDeviceRequired` on API 28+. It does **not** explicitly mandate `setUserAuthenticationRequired(true)`.
- **Step 022 text** (`track-01-phases-01-05-foundation-and-design.md:195`) explicitly requires `ALIAS_BYOK_KEY` to be configured with `setUserAuthenticationRequired(true)` where strong biometric/device-credential exists, with fallback to `BIOMETRIC_STRONG or DEVICE_CREDENTIAL` via `BiometricManager.canAuthenticate`.
- **Android Keystore constraint (design flag):** Keystore key attributes are immutable once generated. If Step 019's `KeystoreCrypto` creates `ALIAS_BYOK_KEY` eagerly with `userAuthenticationRequired = false`, Step 022 would have to delete/regenerate it (or risk silent downgrade if it reuses the alias).
- **Recommended Phase 3 decision:** Either (a) keep key generation lazy and parameterized (e.g., `requireUserAuth: Boolean = false`) so Step 022 owns creating `ALIAS_BYOK_KEY` with `setUserAuthenticationRequired(true)` and `BiometricPrompt.CryptoObject`, **or** (b) configure `ALIAS_BYOK_KEY` strictly in Step 022 while Step 019 exposes the constant and policy hook. Confirm in Phase 3 design.

### 3. Consumers Unlocked
- **Step 020 — `SecurePrefsStore.kt`:** Jetpack DataStore `1.3.0` + Google Tink `1.24.0` encrypted prefs (`ALIAS_SESSION_STORE` / master key), storing `device_id`, `auth_token_last_refresh`, `last_active_epoch_ms`, `pin_hash`, `pin_salt`, `pin_failed_attempts`, `pin_lockout_until_ms`, `sqlcipher_enabled`, and `rolling_clock_offsets_json`.
- **Step 022 — `BiometricByokVault.kt`:** Opt-in farmer Gemini BYOK API key vault (`ALIAS_BYOK_KEY`) gated by `BiometricPrompt` + Keystore enclave (`ADR-09`).
- **Step 120 — `SqlCipherToggleManager.kt`:** Optional full-DB Room SQLCipher enable/disable re-key manager storing the generated 256-bit passphrase under `ALIAS_SQLCIPHER_PASSPHRASE` (`track-04-phases-16-20-services-auth-sync-backup.md:259`).
- **Future field-level PII/banking encryption (`10.2`):** Mandatory Keystore/Tink AES-256-GCM encryption for `insurance_claims.bank_account_number` and `bank_ifsc` regardless of SQLCipher toggle.

## Scope and Non-Goals

**In scope:**
- Single `KeystoreCrypto.kt` wrapper in `app/src/main/java/com/vghost/dairysathiapp/core/security/` (and minimal DI binding only if required by Phase 3 design).
- Non-exportable 256-bit `AES/GCM/NoPadding` key generation via `KeyGenParameterSpec`.
- Alias constants: `ALIAS_SESSION_STORE`, `ALIAS_BYOK_KEY`, `ALIAS_SQLCIPHER_PASSPHRASE`.
- IV prepending on encrypt, IV extraction + GCM tag verification on decrypt (tamper rejection).
- Safe recovery path on `InvalidKeyException` / `KeyPermanentlyInvalidatedException`.
- API 28+ guarded `setUnlockedDeviceRequired(true)` preserving `minSdk = 26` (`API 26–27`).
- Unit/JVM tests (Robolectric `4.18.1` / fake Keystore provider seam) verifying round-trip and GCM tamper rejection.

**Out of scope / non-goals:**
- **No new Gradle dependencies** (do NOT add Tink `1.24.0`, SQLCipher, or modify `gradle/libs.versions.toml` / `app/build.gradle.kts`).
- **No edits** to `AndroidManifest.xml`, CI workflows, lockfiles, or protected paths.
- **No edits** to existing `app/src/main/java/com/vghost/dairysathiapp/domain/rules/PinSecurityPolicy.kt` (pure Kotlin PBKDF2 PIN policy remains untouched).
- **No implementation** of `SecurePrefsStore.kt` (Step 020), `PinManager.kt` (Step 021), `BiometricByokVault.kt` (Step 022), `BackupCipher.kt` (Step 023), or `SqlCipherToggleManager.kt` (Step 120).

## Acceptance Criteria

- [x] `KeystoreCrypto.kt` generates non-exportable 256-bit `AES/GCM/NoPadding` keys using `KeyGenParameterSpec` and defines `ALIAS_SESSION_STORE`, `ALIAS_BYOK_KEY`, and `ALIAS_SQLCIPHER_PASSPHRASE`.
- [x] Encrypt prepends the IV to ciphertext; decrypt extracts the IV and verifies the GCM authentication tag.
- [x] Tampering with IV, ciphertext, or auth tag fails decryption cleanly (no silent corruption or plaintext leak).
- [x] `InvalidKeyException` / `KeyPermanentlyInvalidatedException` triggers controlled recovery (typed result / key reset path) without crashing app launch or logging key material.
- [x] `setUnlockedDeviceRequired(true)` is gated behind `Build.VERSION.SDK_INT >= Build.VERSION_CODES.P` (API 28+); API 26–27 builds and code paths remain valid.
- [x] Unit tests confirm encrypt→decrypt round-trip, tamper rejection via GCM auth tag, and invalid-key recovery behavior (`KeystoreCryptoTest.kt`).
- [ ] Real-device/emulator hardware `AndroidKeyStore` (TEE/StrongBox) round-trip on API 26 & API 36 (deferred — requires device/AVD).

## Dependencies and Constraints

- **Upstream dependencies:** Step 011 (`core/di/AppModule.kt`, `core/common/AppDispatchers.kt`) — already present.
- **Downstream consumers:** Step 020 (`SecurePrefsStore.kt`), Step 022 (`BiometricByokVault.kt`), Step 120 (`SqlCipherToggleManager.kt`), future PII field encryption (`10.2`).
- **Platform constraints:** `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, JDK 21 (`app/build.gradle.kts:9-15,43-44`).
- **Protected paths / manifests:** None modified in Step 019.
- **Security guardrails:** Zero central/hardcoded keys (`ADR-09`); never log plaintext secrets, API keys, auth tokens, or raw key bytes; handle missing StrongBox/TEE gracefully.
- **Codebase state note:** Existing `git status` contains unrelated dirty files (`.agents/`, etc.) from prior repo operations — untouched by this ticket.

## Triage Readiness

| Check | Result | Notes |
|---|---|---|
| Problem and outcome clear | `yes` | Grounded in Phase 04 Step 019, `ADR-09`, `10.1`, `10.2`. |
| Acceptance criteria testable | `yes` | Round-trip, GCM tamper rejection, key-invalidation recovery, API 26–27 guard. |
| Risk track assigned | `yes` | `full` / High-Assurance (crypto/Keystore foundation). |
| Dependencies identified | `yes` | Upstream Step 011 present; downstream Steps 020, 022, 120 mapped. |
| Security/privacy concerns noted | `yes` | Alias literal ambiguity + `ALIAS_BYOK_KEY` auth-required lifecycle flagged. |
| Ready for Product owner approval | `yes` | Scope approved → proceed to Phase 3 (`sdlc-architect`). |

## Open Questions for Human Checkpoint

1. **Alias string literals:** Confirm Phase 3 (`sdlc-architect`) may freeze canonical namespaced literals (e.g., `dairysathi.<purpose>.v1`) since `ADR-09`/`10.1`/`10.2` only name the Kotlin constants.
2. **`ALIAS_BYOK_KEY` auth policy:** Confirm Step 019 keeps key generation lazy/parameterized (leaving `setUserAuthenticationRequired(true)` enforcement strictly to Step 022 `BiometricByokVault.kt`) vs. defining it eagerly in Step 019.
3. **Recovery semantics:** On `KeyPermanentlyInvalidatedException`, confirm whether `KeystoreCrypto` returns a typed recovery error (letting caller delete/recreate and wipe encrypted consumer data cleanly) rather than silently auto-regenerating inside `decrypt()`.

## Sanitization Notes

- HTML comments stripped: `0`
- Suspicious embedded instructions ignored: `no`
- Secrets or personal data observed in source (not copied here): `no`
