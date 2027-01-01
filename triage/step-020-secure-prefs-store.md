# TICKET-STEP-020: Implement `SecurePrefsStore.kt` (Encrypted DataStore)

> **Sanitization marker:** `UNTRUSTED-INPUT-SANITIZED` — Source is repo-local plan and PRD specifications; no external untrusted markup was present.

| Field | Value |
|---|---|
| Ticket ID | `STEP-020` |
| Source | `docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md:L182-L186` (Phase 04, Step 020) |
| PRD Specs | `1.5` (ADRs), `2.2`, `8.1`, `10.1`, `10.2` |
| Risk track | `High-Assurance` (`--track full` — security/crypto/session storage + potential manifest dependency change) |
| Category / State | `enhancement` / `ready-for-design` (Product Owner approved Option A + `full` track) |
| Stage owner | `sdlc-triage` |
| Human scope owner | Product owner |
| Status | `approved (Phase 1 PO gate closed — Option A Tink 1.24.0)` |

## Requested Outcome

Implement `SecurePrefsStore.kt` at `app/src/main/java/com/vghost/dairysathiapp/core/security/SecurePrefsStore.kt` using **Jetpack DataStore `1.3.0`** (already present in `gradle/libs.versions.toml`) encrypted via AES-256-GCM to replace deprecated `EncryptedSharedPreferences` / `security-crypto`.

Stored keys specified by Step 020:
- `device_id`
- `auth_token_last_refresh`
- `last_active_epoch_ms`
- `pin_hash`
- `pin_salt`
- `pin_failed_attempts`
- `pin_lockout_until_ms`
- `sqlcipher_enabled`
- `rolling_clock_offsets_json` (explicitly deferred here by `core/common/DualTimestamp.kt:61`)

Must handle `KeyStoreException` / key-corruption / AEAD tamper recovery safely by recreating encrypted prefs while preserving the Room database intact.

> **Package path note:** Plan/PRD docs refer to `com.dairysathi.app`, but the actual repo namespace/applicationId is `com.vghost.dairysathiapp` (`app/build.gradle.kts:9,13`).

## Key Triage Findings

### 1. Missing Dependency: Google Tink `1.24.0`
- Grep across `gradle/` and `app/src/` confirmed **zero references to Google Tink** today.
- `gradle/libs.versions.toml` already includes `androidx-datastore-preferences = "1.3.0"` and Step 019 already shipped `KeystoreCrypto.kt` (`ALIAS_SESSION_STORE = "dairysathi.session_store.v1"`, AES-256-GCM).
- Adding `com.google.crypto.tink:tink-android:1.24.0` modifies protected manifests (`gradle/libs.versions.toml`, `app/build.gradle.kts`) and increases APK size (check against `./gradlew verifyApkSizeBudget`).

### 2. Overlap With Existing `RoomAppLockRepository`
- `data/repository/OnboardingAndAppLockRepositories.kt` (`RoomAppLockRepository`) currently stores PIN hash/salt/lockout in Room `user_preferences`.
- Step 020 must NOT break existing `RoomAppLockRepository` or `PinSecurityPolicy.kt` (reminder from `triage/step-019-feedback.md`: verify `PinSecurityPolicy.kt:42` lockout-expiry reset in **Step 021 `PinManager.kt`**).

### 3. Existing Hook / Consumer Ready
- `core/common/DualTimestamp.kt:61` notes: `Persistence (rolling_clock_offsets_json) is deferred to Step 020 (SecurePrefsStore.kt).`
- `KeystoreCrypto.kt` already exposes `ALIAS_SESSION_STORE`, typed `KeystoreResult.Error`, and non-destructive `decrypt()` (caller handles reset/wipe cleanly).

## Scope and Non-Goals

**In scope:**
- `app/src/main/java/com/vghost/dairysathiapp/core/security/SecurePrefsStore.kt`
- Typed DataStore schema/serializer storing the 9 keys listed above (never plaintext on disk)
- Safe recovery on `KeyStoreException` / `KeyInvalidated` / `TamperedOrCorrupted` / corrupt DataStore file: recreate encrypted prefs while leaving Room DB untouched
- Privacy-safe structured error counters (no raw keys, IVs, tokens, PIN hashes, or exception messages — per `triage/step-019-feedback.md`)
- JVM/Robolectric unit tests proving ciphertext-at-rest (no plaintext values on disk), round-trip read/write, and corrupt-key recovery without crash

**Out of scope / non-goals:**
- No edits to `PinSecurityPolicy.kt`, `RoomAppLockRepository`, or `AndroidManifest.xml`
- No implementation of Step 021 (`PinManager.kt`), Step 022 (`BiometricByokVault.kt`), Step 023 (`BackupCipher.kt`), or Step 120 (`SqlCipherToggleManager.kt`)
- No unrelated lint fixes (`MastitisAndEvpScreenTest.kt` / `TreatmentQuarantineAndWithdrawalTest.kt`)

## Acceptance Criteria

- [ ] Stored values are encrypted on disk (unreadable plaintext in app-data dump / file inspection).
- [ ] All 9 required keys (`device_id`, `auth_token_last_refresh`, `last_active_epoch_ms`, `pin_hash`, `pin_salt`, `pin_failed_attempts`, `pin_lockout_until_ms`, `sqlcipher_enabled`, `rolling_clock_offsets_json`) round-trip accurately with sensible defaults when absent/reset.
- [ ] Corrupted-key / `KeyStoreException` / tampered-file recovery resets encrypted prefs cleanly without crashing launch and without touching Room DB.
- [ ] Zero plaintext secrets, keys, IVs, or raw exception messages logged.
- [ ] Unit/Robolectric tests pass via `adev ./gradlew testDebugUnitTest --no-daemon` and `adev ./gradlew assembleDebug --no-daemon`.

## Dependencies and Constraints

- **Depends on:** Step 019 (`core/security/KeystoreCrypto.kt` — completed).
- **Downstream consumers:** Step 021 (`PinManager.kt`), `DualTimestampProvider` persistence, Step 120 (`SqlCipherToggleManager.kt`).
- **Protected paths / manifests:** If Option A (Google Tink) is chosen, human approval is required to edit `gradle/libs.versions.toml` and `app/build.gradle.kts`.
- **On-device Gradle:** Single-process only (`--no-daemon`).

## Open Questions for Product Owner Approval

1. **Encryption backend (protected manifest decision):**
   - **Option A (Recommended per PRD 10.2):** Add `com.google.crypto.tink:tink-android:1.24.0` (`AndroidKeysetManager` + Android Keystore master key) to `gradle/libs.versions.toml` / `app/build.gradle.kts` and verify APK budget.
   - **Option B (Zero new deps):** Encrypt DataStore `1.3.0` via existing Step 019 `KeystoreCrypto` (`ALIAS_SESSION_STORE`, AES-256-GCM) with zero manifest changes and zero APK size increase.
2. **Scope boundary with `RoomAppLockRepository`:** Confirm Step 020 implements `SecurePrefsStore.kt` only (leaving `RoomAppLockRepository` + `PinSecurityPolicy.kt` untouched until Step 021 `PinManager.kt`).
3. **Track approval:** Confirm **`full` / High-Assurance Track** (security/crypto storage → Phase 3 design → fresh-session 3b design review → Phase 4 decompose → Phase 5 TDD build → Phase 6 QA → fresh-session Phase 7 review).
4. **Dirty working tree note:** Current branch has uncommitted Phase 0 docs (`CONSTRAINTS.md`, 5 `README.md`s) plus pre-existing `.gitignore`, `SKILLS_REGISTRY.md`, `skills-lock.json`. Confirm proceeding without committing them yet, or commit them first.

## Triage Readiness

| Check | Result | Notes |
|---|---|---|
| Problem and outcome clear | `yes` | Grounded in Step 020, PRD `1.5`, `10.1`, `10.2`. |
| Acceptance criteria testable | `yes` | Ciphertext-at-rest, 9-key round-trip, corruption recovery. |
| Risk track assigned | `yes` | `full` / High-Assurance. |
| Dependencies & gaps identified | `yes` | Missing Tink `1.24.0` dependency surfaced; `DualTimestamp.kt:61` hook confirmed. |
| Ready for Product Owner approval | `yes` | Awaiting answers on Q1–Q4 before Phase 3 (`sdlc-architect`). |
