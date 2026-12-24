# Track 04 — Device Services, Auth, Cloud Rules, Sync Engine, BYOS & Backup (Phases 16–20 · Steps 091–120)

> **Master Plan:** [Implementation Plan Index](README.md) · **Previous:** [← Track 03](track-03-phases-11-15-data-and-domain-core.md) · **Next:** [Track 05: UI Primitives, Shell, Onboarding & Animal Master →](track-05-phases-21-25-shell-ui-onboarding-animals.md)  
> **Architecture Layers (`2.4`):** Layer 6 + Hardware/Media Primitives (built before UI consumes them — zero forward dependencies) · **Specs Covered:** `1.5` (`ADR-09`), `2.2`, `2.6`, `3.5`, `7.2` (image prep), `8.4` (Voice/TTS), `10.1`–`10.5`  
> **Exit Milestone:** CameraX/ML Kit scan, BLE LF RFID, WebP/OCR media compressor + 500 MB LRU cache, honest offline `SpeechRecognizer`/`TextToSpeech`, Firebase Auth + Guest Merge + Phone OTP limits, corrected `firestore.rules`, adaptive 4-tier sync engine + Conflict Courtroom backend, BYOS Google Drive vault, and 4-layer Backup/Restore ready for UI consumption.

---

## Phase 16 — Media Pipeline, CameraX/ML Kit, BLE RFID & Honest Offline Voice/TTS

- **Track:** 04 · **Layer:** Hardware / Media Core · **Depends On:** Phase 02, Phase 03, Phase 07 · **Unlocks:** Phases 20–21, 23–25, 32, 34, 40  
- **Parallelizable With:** Phase 15, Phase 17 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`2.2`](../../prd/02-architecture-and-stack/2.2-canonical-native-android-technology-stack-matrix.md), [`2.6`](../../prd/02-architecture-and-stack/2.6-android-manifest-permissions-room-configuration.md), [`3.5`](../../prd/03-database-schema/3.5-byosmediaobject-embedded-descriptor-v3-5-0.md), [`5.1`](../../prd/05-operational-modules/5.1-animal-master-lifecycle-module.md), [`7.2`](../../prd/07-finance-milk-and-pdf/7.2-three-milk-entry-channels-cooperative-pdf-audit-milk.md), [`8.4`](../../prd/08-ai-voice-and-safety/8.4-native-multilingual-privacy-anonymization-medical-li.md), [`10.4`](../../prd/10-security-sync-and-backup/10.4-zero-cost-firebase-optimization-byos-v3-5-0-media-va.md)  
- **Primary Packages:** `core/media/`, `core/hardware/`, `core/voice/`

**Objective:** Build all device-level capture and I/O engines as clean DI-injected services with proper runtime permission handling and graceful degradation on budget Android phones (`API 26–36`), so every downstream UI feature (`<AnimalSelectSheet />`, Animal Form, Milk OCR, AI Chat) plugs straight in without placeholders.

### Steps 091–096

- **Step 091 — Implement `WebpMediaCompressor.kt` & `OcrImagePrep.kt`**
  - **Action:** Build coroutine-backed image pipeline: (a) **BYOS Photo WebP (`10.4`):** EXIF-rotate → downscale max `1600px` → encode **WebP quality `88`** targeting `~300 KB` (preserves crumpled receipt legibility!) + generate **`48×48` Base64 micro-thumbnail (`~1.5 KB`)** → return `ByosMediaObject` descriptor; (b) **Milk Slip OCR JPEG (`7.2`):** downscale max `1024px` → grayscale → JPEG quality `70%` targeting **`80–150 KB`** for rural 2G/3G upload efficiency.
  - **Target Path(s):** `core/media/WebpMediaCompressor.kt`, `core/media/OcrImagePrep.kt`
  - **Depends On:** Step 031, Step 011
  - **Acceptance Check:** JVM/instrumented test on a 4 MB 4000×3000 sample bitmap outputs WebP `<= 400 KB`, micro-thumb `<= 2.5 KB`, and OCR grayscale JPEG inside `80–150 KB` range (or cleanly bounded below `150 KB`).

- **Step 092 — Implement `LocalMediaCache.kt` (`context.filesDir/media_cache/`, 500 MB LRU)**
  - **Action:** Store full WebP blobs strictly in app-private storage (never unencrypted shared gallery). Track `lastAccessedAt` & byte totals; implement `trimLru(maxBytes = 500 MB, targetBytes = 400 MB)` (used by `CacheCleanupWorker` at 03:00 AM and pre-write guard), free-space warning (`>800 MB` total DB+media alert per `12.2`), and `getOrThumbnail(byosObj)` falling back gracefully to Base64 micro-thumbnail when evicted.
  - **Target Path(s):** `core/media/LocalMediaCache.kt`
  - **Depends On:** Step 091
  - **Acceptance Check:** Unit test confirms LRU evicts oldest-accessed files first when synthetic quota exceeded and never throws when a file was manually deleted.

- **Step 093 — Implement `QrTagScannerService.kt` (CameraX + ML Kit Barcode Scanning)**
  - **Action:** Build lifecycle-aware CameraX analyzer bound to on-device ML Kit `BarcodeScanner` (EAN-13, Code-128, QR, DataMatrix — zero cloud calls). Normalizes NDDB 12-digit numeric ear tags, fires `HapticsController.completion()`, throttles duplicate frame emits (`1.5s`), and exposes clean runtime `CAMERA` rationale state (`"Camera access needed for scanning"` per `2.6`).
  - **Target Path(s):** `core/hardware/QrTagScannerService.kt`
  - **Depends On:** Step 007, Step 029
  - **Acceptance Check:** Analyzer extracts `12`-digit test barcode cleanly and releases camera resources on `ON_STOP` (zero battery leak).

- **Step 094 — Implement `RfidStickReaderService.kt` (BLE / Classic SPP 134.2 kHz ISO 11784/85)**
  - **Action:** Build optional Bluetooth reader manager requesting `BLUETOOTH_SCAN` (`neverForLocation`) & `BLUETOOTH_CONNECT` strictly when user taps Pair in Settings (`2.6`). Support both BLE GATT notify stream and Classic SPP RFCOMM fallback for rural stick readers; parse ASCII/hex ISO 11784/85 15-digit FDX-B IDs, validate checksum, auto-reconnect backoff, and cleanly expose `Disconnected / Scanning / Connected / TagRead` `StateFlow`.
  - **Target Path(s):** `core/hardware/RfidStickReaderService.kt`
  - **Depends On:** Step 007, Step 011
  - **Acceptance Check:** Parser unit test handles CR/LF-delimited SPP frames and hex FDX-B payloads; zero Bluetooth scans fire automatically on cold start.

- **Step 095 — Implement `VoiceRecognitionService.kt` (Honest Offline `SpeechRecognizer`)**
  - **Action:** Wrap Android `SpeechRecognizer` with locale tags (`gu-IN`, `hi-IN`, `en-IN`). **Crucial Honest UX Rule (`8.4`):** check `ConnectivityManager` live network state BEFORE invoking cloud ASR; when offline, emit `VoiceState.OfflineUnavailable` (never pretend offline Gujarati/Hindi ASR works; UI locks mic clearly while preserving keyboard). Parse partial/final results + confidence scores (`<0.75` flagged for amber underline!), rmsDb (`5-bar waveform`), and runtime `RECORD_AUDIO` rationale.
  - **Target Path(s):** `core/voice/VoiceRecognitionService.kt`
  - **Depends On:** Step 007, Step 011
  - **Acceptance Check:** Unit test confirms offline state immediately yields `OfflineUnavailable` without invoking `SpeechRecognizer.startListening()`; low-confidence words preserve offset spans.

- **Step 096 — Implement `TtsSpeakerService.kt` (`android.speech.tts.TextToSpeech`)**
  - **Action:** Wrap `TextToSpeech` supporting Gujarati (`gu-IN`), Hindi (`hi-IN`), and English (`en-IN`), graceful voice-pack-missing fallback notice, adjustable speech rate (`0.85x–1.15x` for rural comprehension), instant `stop()`, and lifecycle cleanup for AI readback and Onboarding spotlight narration (`5.1`).
  - **Target Path(s):** `core/voice/TtsSpeakerService.kt`
  - **Depends On:** Step 011
  - **Acceptance Check:** Calling `speak()` offline gracefully queues/speaks if local voice pack exists or returns typed `VoicePackMissing` without crashing.

**Phase 16 Exit Gate:** All 6 device services compile, handle missing permissions/hardware gracefully, and pass unit tests.  
**Key Guardrails:** Zero Firebase Storage usage; zero background camera/BT leaks; NEVER fake offline Gujarati/Hindi voice recognition.

---

## Phase 17 — Firebase Auth, Guest Mode Merge, Phone OTP Limits & Session Guard

- **Track:** 04 · **Layer:** Layer 6 · **Depends On:** Phase 04, Phase 11, Phase 15 · **Unlocks:** Phases 18, 24, 43  
- **Parallelizable With:** Phase 16 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`5.1`](../../prd/05-operational-modules/5.1-animal-master-lifecycle-module.md), [`10.1`](../../prd/10-security-sync-and-backup/10.1-access-model-sessions-critical-action-protection.md), [`10.5`](../../prd/10-security-sync-and-backup/10.5-india-dpdp-act-gdpr-compliance.md)  
- **Primary Packages:** `data/remote/firebase/AuthDataSource.kt`, `domain/usecase/auth/`

**Objective:** Implement single-farmer multi-device authentication promoting **Google Sign-In first** (Credential Manager, unlocks Drive BYOS), Email/Password, **Phone OTP secondary fallback** (requires **Firebase Blaze** plan — first 10 SMS/day free; strictly capped `3/5m`, `3/d`, invisible reCAPTCHA + SMS Retriever), **Tier-3 Offline Guest Mode** with zero-loss account merge, 90-day inactivity re-auth (local Room DB intact!), 24h online token refresh, and 5-minute concurrent-device edit warning.

### Steps 097–102

- **Step 097 — Implement `AuthDataSource.kt` (Google Credential Manager + Email/Password)**
  - **Action:** Integrate Firebase Auth via Android Credential Manager API (`GetGoogleIdOption`) requesting minimal profile + optional `drive.file` consent hook deferred to BYOS setup (least privilege). Support Email/Password sign-up/sign-in/password-reset and explicit auth-state `Flow<AuthSession>`. Refresh ID token every `24h` while online (`10.1`).
  - **Target Path(s):** `data/remote/firebase/AuthDataSource.kt`, `domain/model/AuthSession.kt`
  - **Depends On:** Step 020, Step 011
  - **Acceptance Check:** Mocked auth flow handles offline start seamlessly without signing user out or blocking local DB access.

- **Step 098 — Implement `PhoneOtpRateLimiter.kt` & SMS Retriever Auto-Read**
  - **Action:** Wrap Firebase `PhoneAuthProvider` with invisible reCAPTCHA + Play Services SMS Retriever auto-read (`10.1`). Enforce client-side persisted rate limits in `SecurePrefsStore`: **max `3 requests / 5 min / phone`** AND **max `3 requests / 24h / phone`** (SMS OTP requires **Blaze** plan; first 10 SMS/day free, then per-SMS country rate). Emit UI notice `"SMS may take 2–5 minutes"` and nudge Google Sign-In above OTP button.
  - **Target Path(s):** `data/remote/firebase/PhoneOtpRateLimiter.kt`, `data/remote/firebase/SmsRetrieverHelper.kt`
  - **Depends On:** Step 020, Step 097
  - **Acceptance Check:** Unit test asserts 4th OTP request within 5 min returns `RateLimited(waitSec)` and 4th request in 24h locks until next UTC/IST window.

- **Step 099 — Implement Guest Mode (`"Continue Offline"`) & Zero-Loss Account Merge**
  - **Action:** Create deterministic local-only `guest_<pushId>` `farmer_id` when user skips login (`5.1`). Write `MergeGuestToCloudAccountUseCase` that runs inside a Room `@Transaction` rewriting `farmer_id` across all operational tables from `guest_*` → real Firebase `uid`, enqueues non-mock rows into `sync_queue` (strictly skipping `sync_status = 'excluded'` mock rows), updates `farmers` root doc, creates pre-merge `Auto_` safety backup, and writes `audit_log`.
  - **Target Path(s):** `domain/usecase/auth/MergeGuestToCloudAccountUseCase.kt`
  - **Depends On:** Step 085, Step 097
  - **Acceptance Check:** Test seeds 15 real records + 5 mock records under `guest_x`, merges to `uid_123`: asserts 20 rows reparented, 15 queued in `sync_queue`, 0 mock rows queued.

- **Step 100 — Implement 90-Day Inactivity Session Guard & Active Device Registry**
  - **Action:** Track `last_active_epoch_ms` in `SecurePrefsStore`. On app open if `now - lastActive > 90 days` AND previously cloud-authenticated, prompt re-auth **without wiping or hiding offline Room DB** (`10.1` read-preserved). Register current `device_id` + sanitized `device_name` under `/farmers/{uid}/devices/{deviceId}` on sync; expose `"Revoke Device"` and `"Sign Out All Devices"` (`HIGH` protection tier).
  - **Target Path(s):** `domain/usecase/auth/SessionGuardUseCase.kt`, `data/remote/firebase/DeviceRegistrySource.kt`
  - **Depends On:** Step 020, Step 024, Step 097
  - **Acceptance Check:** Unit test verifies 89d stays valid, 91d sets `ReauthRequired` while Room reads continue succeeding.

- **Step 101 — Implement Concurrent Multi-Device Edit Warning (`5 min` window)**
  - **Action:** Before overwriting an entity whose remote `device_last_modified != localDeviceId` and `|now - updated_at| <= 5 min`, emit non-blocking `ConcurrentEditWarning(otherDeviceName, modifiedAt)` allowing user to inspect/proceed (`10.1`).
  - **Target Path(s):** `domain/usecase/auth/ConcurrentEditChecker.kt`
  - **Depends On:** Step 014, Step 024
  - **Acceptance Check:** Unit test confirms same device skips warning; different device within `4m59s` warns; `5m01s` proceeds silently.

- **Step 102 — Bind Auth Layer Unit Tests & Foreground PIN Lock Coordinator**
  - **Action:** Connect `PinManager` (`Phase 04`) with `ProcessLifecycleOwner` foreground observer so backgrounding `>15 min` displays PIN unlock overlay (never locking out emergency view banner if critical alert notification tapped — redirects safely post-PIN). Test all rate-limit, merge, and session rules.
  - **Target Path(s):** `core/security/AppLockCoordinator.kt`, `app/src/test/java/com/dairysathi/app/data/AuthLayerTest.kt`
  - **Depends On:** Step 021, Step 098, Step 099, Step 100, Step 101
  - **Acceptance Check:** All auth/merge/PIN tests green; `ProcessLifecycleOwner` transition verified.

**Phase 17 Exit Gate:** Auth, Guest Mode zero-loss merge, OTP rate limiter, 90-day session guard, and PIN lock coordinator verified.  
**Key Guardrails:** Always promote Google Sign-In above Phone OTP; never drop local Room DB on auth expiry; never sync mock rows during guest merge.

---

## Phase 18 — Remote DataSources, Corrected `firestore.rules` & DPDP Compliance Core

- **Track:** 04 · **Layer:** Layer 6 · **Depends On:** Phase 02, Phase 15, Phase 17 · **Unlocks:** Phases 19–20, 40, 43, 47  
- **Parallelizable With:** Phase 16 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`2.6`](../../prd/02-architecture-and-stack/2.6-android-manifest-permissions-room-configuration.md), [`10.2`](../../prd/10-security-sync-and-backup/10.2-encryption-corrected-firestore-storage-rules.md), [`10.4`](../../prd/10-security-sync-and-backup/10.4-zero-cost-firebase-optimization-byos-v3-5-0-media-va.md), [`10.5`](../../prd/10-security-sync-and-backup/10.5-india-dpdp-act-gdpr-compliance.md)  
- **Primary Packages:** `data/remote/firebase/`, `data/remote/drive/`, `data/remote/ota/`, `firebase/firestore.rules`

**Objective:** Build Firestore (`asia-south1`) JSON-only data source, Retrofit `ByosDriveApi` (`drive.file`), OTA version check Retrofit interface, author and verify the **corrected `firestore.rules`** (`/production_records/`, `v3.3–3.5` collections, `sync_status != 'excluded'`, zero admin bypass), and implement DPDP Act/GDPR Right-to-Erasure (`30d`), Portability (`JSON/CSV`), Remote Lockout, and Support `7-day` read-only consent.

### Steps 103–108

- **Step 103 — Author Corrected `firebase/firestore.rules` & Emulator Security Test Spec**
  - **Action:** Create `firebase/firestore.rules` verbatim from `10.2`: `isOwner(farmerId)` tenant isolation, canonical `request.resource.data.get('sync_status', '') != 'excluded'` barrier across all creates/updates, explicit rules for all 31 synced farm-owned collections + `/farmers/{uid}/devices/{deviceId}`, default-deny `match /{document=**}`, append-only `audit_log`, read-only `/evp_protocols/` & `/best_practices/` (`allow write: if false`). Explicitly verify `{admin: true}` custom claim **cannot** bypass `isOwner()`. Author executable Firebase Emulator rule tests (`firebase/firestore.rules.test.mjs`) verifying explicit allowlist, default-deny, immutable `farmer_id`, append-only `audit_log`, and `sync_status != 'excluded'`.
  - **Target Path(s):** `firebase/firestore.rules`, `firebase/firebase.json` (region `asia-south1`)
  - **Depends On:** Step 005
  - **Acceptance Check:** All 31 synced collections from `3.3`–`3.4` + `/farmers/{uid}/devices/{deviceId}` have explicit owner rules; `sync_status: 'excluded'` write denied; zero `storage.rules` allowing photo uploads (ADR-09).

- **Step 104 — Implement `FirestoreSyncDataSource.kt` (JSON Ledger + 1.5 KB Thumb ONLY)**
  - **Action:** Configure `FirebaseFirestore` instance targeting `asia-south1` with local Firestore disk persistence explicitly **disabled** via **`MemoryCacheSettings.newBuilder().build()`** (omitting `localCacheSettings` leaves persistent disk cache ON by default; **Room SQLite WAL** is our authoritative SSOT — prevents double storage bloat on `₹8k` phones!). Implement batched `pushBatch(ops)` (chunked `<= 500` ops, **hard assertion blocking `sync_status == 'excluded'` or `fileSizeBytes > 10_000` thumbnails**), `pullChangesSince(farmerId, cursorUtc)` using compound `(farmer_id, updated_at)` query, and server-time ping for `DualTimestampProvider.recordOffset()`.
  - **Target Path(s):** `data/remote/firebase/FirestoreSyncDataSource.kt`
  - **Depends On:** Step 014, Step 097, Step 103
  - **Acceptance Check:** Unit test confirms calling `pushBatch()` with a `sync_status = 'excluded'` payload throws `MockSyncBlockedException` before touching Firebase SDK.

- **Step 105 — Implement `ByosDriveApi.kt` & `DriveAuthTokenProvider.kt` (Retrofit `drive.file`)**
  - **Action:** Define Retrofit interface for Google Drive REST v3 strictly scoped to `https://www.googleapis.com/auth/drive.file`, obtaining OAuth access tokens via **Google Identity `Identity.getAuthorizationClient()`** passed as a lightweight OkHttp `Authorization: Bearer` header interceptor (avoiding heavy `google-auth-library-oauth2-http` transitive bloat and replacing deprecated `GoogleAccountCredential`): find/create root folder `"Dairy Sathi Farm Data"`, subfolders `"Media"` and `"Dairy Sathi Backups"`, multipart upload (`application/json` backups, `image/webp` media), list backups sorted newest-first, download (`?alt=media`), and delete oldest beyond retention count (`10` default).
  - **Target Path(s):** `data/remote/drive/ByosDriveApi.kt`, `data/remote/drive/DriveAuthTokenProvider.kt`
  - **Depends On:** Step 012, Step 097
  - **Acceptance Check:** MockWebServer test validates multipart headers, `drive.file` scope constant, folder idempotency, and `?alt=media` streaming download.

- **Step 106 — Implement `OtaVersionApi.kt` & `NetworkConnectivityObserver.kt`**
  - **Action:** Retrofit endpoint reading static signed version manifest JSON hosted on Firebase Hosting (`versionCode`, `versionName`, `updateType: A|B|C`, `apkUrl`, `sha256`, `minSchemaVersion`, `changelog_{gu,hi,en}`). Build reactive `NetworkConnectivityObserver` emitting `NetworkQuality` (`Offline`, `Cell2G`, `Cell3G`, `Cell4G5G`, `Wifi`, `Unmetered`) + `BatteryMonitor` (`<20%`, `<10%`) for adaptive sync and OCR timeouts.
  - **Target Path(s):** `data/remote/ota/OtaVersionApi.kt`, `core/common/NetworkConnectivityObserver.kt`, `core/common/BatteryMonitor.kt`
  - **Depends On:** Step 012, Step 011
  - **Acceptance Check:** MockWebServer test parses Type A/B/C manifest cleanly; SHA-256 mismatch rejects OTA APK metadata.

- **Step 107 — Implement DPDP Act / GDPR Use Cases (Portability, Erasure, Support Consent)**
  - **Action:** Implement: (a) **`ExportAllDataUseCase`** streaming full farm JSON + CSV bundle (`Right to Portability`, unrestricted anytime, optional AES-256 password); (b) **`DeleteAccountUseCase`** (`HIGH` tier) marking 30-day soft-delete erasure queue, scheduling remote cloud purge + local cache wipe post-grace (`Right to Erasure`); (c) **`SupportAccessGrantUseCase`** storing farmer-approved read-only support flag with exact **`7-day auto-expiry`** (`10.2`); (d) **`FinancialAiConsentUseCase`** storing revocable boolean + timestamp (`10.5`; revoking instantly disables cloud financial AI).
  - **Target Path(s):** `domain/usecase/dpdp/*.kt`
  - **Depends On:** Step 023, Step 064, Step 085, Step 104
  - **Acceptance Check:** Unit tests verify exported JSON includes all user tables without `is_mock_data` pollution option, support grant auto-expires at `7d + 1s`, and AI consent revocation flips fallback flag immediately.

- **Step 108 — Implement Remote Compromise & Lockout Protocol**
  - **Action:** Combine `DeviceRegistrySource` revocation + `"Sign Out All Devices"` + Credential Reset redirect + `AuditLogger` security report export (`10.5`). Ensure revoked device ID stops accepting cloud pushes and displays clear lockout message on next foreground check.
  - **Target Path(s):** `domain/usecase/auth/RemoteLockoutUseCase.kt`
  - **Depends On:** Step 100, Step 107
  - **Acceptance Check:** Test verifies revoking current `device_id` halts outbound sync queue immediately and logs `SECURITY_DEVICE_REVOKED`.

**Phase 18 Exit Gate:** Corrected `firestore.rules` authored; `FirestoreSyncDataSource`, `ByosDriveApi`, `OtaVersionApi`, and DPDP use cases tested with MockWebServer/fakes.  
**Key Guardrails:** Zero Aadhaar/PAN storage; zero admin override in Firestore rules; zero Firebase Storage SDK calls; disable redundant Firestore disk cache bloat.

---

## Phase 19 — Adaptive Multi-Device Sync Engine & Conflict Courtroom Backend

- **Track:** 04 · **Layer:** Layer 6 · **Depends On:** Phase 14, Phase 15, Phase 18 · **Unlocks:** Phases 22–23, 38, 46  
- **Parallelizable With:** Phase 20 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`1.2`](../../prd/01-product-and-adrs/1.2-core-value-propositions.md), [`2.5`](../../prd/02-architecture-and-stack/2.5-dual-timestamp-clock-drift-architecture.md), [`3.4`](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md), [`9.4`](../../prd/09-design-system-ux-i18n/9.4-ux-state-machines-sync-indicators-toasts-empty-state.md), [`10.3`](../../prd/10-security-sync-and-backup/10.3-adaptive-multi-device-sync-engine.md)  
- **Primary Packages:** `data/sync/`

**Objective:** Implement the pure adaptive sync executor (`SyncExecutor`) honoring battery guards (`<20%` bg / `<10%` all-except-manual), signal-aware cadence (`5m`/`10m` fg, `30m`/`1h`/`2h` bg), 4-tier priority queue (`T1`–`T4`), exact 5-step backoff (`5s→15s→45s→1h→7h`), Manual Review Queue, field-level LWW merge on `server_normalized_at`, and `sync_conflicts_queue` Day-7 freeze / Day-30 auto-resolution.

### Steps 109–114

- **Step 109 — Implement `SyncPolicyEngine.kt` (Cadence & Battery Guards)**
  - **Action:** Encode `10.3`: Foreground (`5 min` or immediate on mutation; `2G/<2 bars`: `10 min`); Background (`Wi-Fi/4G`: `30 min`, standard: `1 hr`, `2G`: `2 hr`); Battery **`<20%`** pauses background sync (*"Sync paused to save battery"*); **`<10%`** pauses ALL sync except manual user tap; `Manual` user pref disables auto. Return structured `SyncDecision` + UI banner reason string key (`9.4`).
  - **Target Path(s):** `data/sync/SyncPolicyEngine.kt`
  - **Depends On:** Step 061, Step 106
  - **Acceptance Check:** Table-driven unit test covers all combinations of `SyncFrequency × NetworkQuality × BatteryPct × IsForeground`.

- **Step 110 — Implement `SyncBackoffScheduler.kt` (`5s→15s→45s→1h→7h` + Manual Review)**
  - **Action:** Define exact retry delay array `[5_000L, 15_000L, 45_000L, 3_600_000L, 25_200_000L]` (`5 attempts` per `10.3`). On attempt 6, transition `status = "manual_review"` (never silently drop queued mutations!), increment badge for Data Health, and preserve payload intact.
  - **Target Path(s):** `data/sync/SyncBackoffScheduler.kt`
  - **Depends On:** Step 058
  - **Acceptance Check:** Unit test steps through attempts `1→5` verifying exact ms delays and confirms attempt `6` routes to `manual_review` with payload unmodified.

- **Step 111 — Implement `LwwConflictMerger.kt` (Field-Level Merge + Photos Union + Notes Append)**
  - **Action:** Per `9.4` & `10.3`: compare local vs remote record per field using `server_normalized_at` UTC. Non-conflicting fields auto-merge automatically; `photos` arrays union by `localCacheKey`/`driveFileId`; `notes` append with separator if both modified; **critical-field collisions** (e.g., `status`, `amount`, `ai_date`, `result`, `tag_number`, `sum_insured_amount`) enqueue a `SyncConflictQueueEntity` snapshot for Conflict Courtroom instead of silent overwrite!
  - **Target Path(s):** `data/sync/LwwConflictMerger.kt`
  - **Depends On:** Step 014, Step 083
  - **Acceptance Check:** Test confirms photo arrays union cleanly, non-overlapping edits auto-merge, and conflicting `amount` creates `sync_conflicts_queue` row preserving both snapshots.

- **Step 112 — Implement `ConflictCourtroomResolver.kt` (Day-7 Freeze & Day-30 Auto-Resolve)**
  - **Action:** Drive `ConflictCourtroomMachine` from `Phase 14`: daily check flags conflicts `>=7 days` old with `day7_frozen = true` (blocks outbound sync for that record ID + triggers urgent banner in header/Data Health); conflicts `>=30 days` old auto-resolve with `auto_resolved_abandoned = true` falling back to latest `user_recorded_at` and logging to `audit_log`. Expose manual `keepLocal()`, `keepRemote()`, and `pickPerField()` actions.
  - **Target Path(s):** `data/sync/ConflictCourtroomResolver.kt`
  - **Depends On:** Step 083, Step 111, Step 064
  - **Acceptance Check:** Unit tests validate Day-6 unfrozen, Day-7 record-only freeze (other animals still sync!), and Day-30 auto-resolve using `user_recorded_at`.

- **Step 113 — Implement `SyncExecutor.kt` (4-Tier Priority Drain + Pull + Header State Flow)**
  - **Action:** Orchestrate outbound push sorted strictly `T1 (status/finance) → T2 (health/breeding) → T3 (milk/photos) → T4 (notes/prefs)` skipping frozen `record_id`s and `sync_status = 'excluded'` rows, followed by incremental pull + `LwwConflictMerger` + `DualTimestampProvider` offset calibration + `query_cache` invalidation. Emit `StateFlow<HeaderSyncState>` (`AllSynced`, `Syncing(count)`, `SyncFailed(error)`, `OtherDeviceSyncing`, `OfflineBanner`, `BatteryPaused`, `SlowNetwork2G`) plus pending badge tier (`Green <10`, `Amber 10–50`, `Red >50`).
  - **Target Path(s):** `data/sync/SyncExecutor.kt`, `domain/model/HeaderSyncState.kt`
  - **Depends On:** Step 104, Step 109, Step 110, Step 112
  - **Acceptance Check:** End-to-end fake-remote test verifies `T1` drains before `T4`, badge turns Amber at `10` pending / Red at `51`, and clock drift `>1h` fires drift event.

- **Step 114 — Implement `CriticalSmsEscalationPort.kt` (Offline Emergency Fallback Contract)**
  - **Action:** Define clean fallback notifier triggered when critical emergency alerts (e.g., Uterine Prolapse / Alert 14 Red / Alert 17 RP 18h) occur with zero connectivity: prepares optional local SMS intent / queued Cloud Function SMS webhook payload (zero paid FCM server per `1.4` & `10.3`) and surfaces farmer's local vet / `1962` dial option immediately.
  - **Target Path(s):** `data/sync/CriticalSmsEscalationPort.kt`
  - **Depends On:** Step 106, Step 113
  - **Acceptance Check:** Offline test ensures emergency alert prepares fallback escalation payload without throwing network error or delaying local UI alert.

**Phase 19 Exit Gate:** Sync engine unit + fake-remote integration tests pass across all backoff, battery, LWW, Day-7/30 conflict, and badge thresholds.  
**Key Guardrails:** Never silently drop a failed sync item after retry 5; never block whole-farm sync for one Day-7 frozen conflict record.

---

## Phase 20 — BYOS Google Drive Media Vault & 4-Layer Backup / Restore Engine

- **Track:** 04 · **Layer:** Layer 6 · **Depends On:** Phase 04, Phase 08, Phase 16, Phase 18 · **Unlocks:** Phases 25, 27, 30, 34, 38, 43, 46  
- **Parallelizable With:** Phase 19 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`1.5` (ADR-09)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`3.4`](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md), [`3.5`](../../prd/03-database-schema/3.5-byosmediaobject-embedded-descriptor-v3-5-0.md), [`10.2`](../../prd/10-security-sync-and-backup/10.2-encryption-corrected-firestore-storage-rules.md), [`10.4`](../../prd/10-security-sync-and-backup/10.4-zero-cost-firebase-optimization-byos-v3-5-0-media-va.md)  
- **Primary Packages:** `data/byos/`, `data/backup/`

**Objective:** Implement the complete zero-cost-forever **BYOS v3.5.0 Google Drive 5-phase media pipeline** (using isolated `media_sync_queue` — 0 bytes Firebase Storage!) and the **4-Layer Backup & Restore Engine** (Live WAL, Daily `02:00 AM` SAF JSON, non-disableable **`Auto_`** pre-action safety snapshot, encrypted Drive cloud backups with rolling retention, and Replace/Merge LWW restore), plus optional SQLCipher DB re-key toggle.

### Steps 115–120

- **Step 115 — Implement `ByosMediaVault.kt` & `MediaUploadExecutor.kt` (`media_sync_queue`)**
  - **Action:** Wire full 5-phase pipeline from `10.4`: (1) `WebpMediaCompressor` (`~300 KB` WebP + `1.5 KB` thumb); (2) save to `filesDir/media_cache/`; (3) enqueue in `media_sync_queue` (Wi-Fi-only toggle default ON, max 5 backoff retries) and drain via `ByosDriveApi` multipart upload into `"My Drive / Dairy Sathi Farm Data / Media"`; (4) patch entity JSON metadata (`drive_file_id` + `1.5 KB` thumb) into Firestore via `SyncQueueDao`; (5) on-demand `?alt=media` re-fetch + LRU update when viewing evicted photo.
  - **Target Path(s):** `data/byos/ByosMediaVault.kt`, `data/byos/MediaUploadExecutor.kt`
  - **Depends On:** Step 092, Step 105, Step 058
  - **Acceptance Check:** MockWebServer test confirms failed Drive upload retries strictly in `media_sync_queue` without stalling Firestore JSON `sync_queue`.

- **Step 116 — Implement `BackupSerializer.kt` & Checksum Validator**
  - **Action:** Stream all Room operational + preference + category + insurance + PLM + extended tables (excluding ephemeral `query_cache`, with toggle to exclude `sync_status = 'excluded'` mock rows) to versioned JSON containing `schema_version = "3.5.0"`, `created_at_utc`, `row_counts` map, and SHA-256 digest. Optional AES-256 encryption via `BackupCipher` (`min 8 chars`).
  - **Target Path(s):** `data/backup/BackupSerializer.kt`
  - **Depends On:** Step 023, Step 058
  - **Acceptance Check:** Serializer round-trips seeded DB deterministically; tampering 1 byte fails SHA-256 verification before touching Room.

- **Step 117 — Implement Layer 2 (Daily SAF Local Backup) & Layer 3 (Mandatory `Auto_` Safety Snapshot)**
  - **Action:** Layer 2 writes `DairySathi_Backup_YYYYMMDD_HHMMSS.json` via Android Storage Access Framework (SAF) / app backups dir (`rolling retention 1–10`, default `10`, shareable via WhatsApp/BT/SD card). Layer 3 provides non-disableable **`createPreActionSafetyBackup(reason)`** writing `Auto_DairySathi_Backup_YYYYMMDD_HHMMSS.json` mandatory before: Delete Animal, Bulk Delete, Import/Restore, Major Schema Migration, and Fresh Start / Factory Reset (`10.4`).
  - **Target Path(s):** `data/backup/LocalBackupManager.kt`, `data/backup/PreActionSafetyGuard.kt`
  - **Depends On:** Step 116, Step 061
  - **Acceptance Check:** Attempting to delete an animal triggers `Auto_` snapshot file first; retention test keeps newest `10` and prunes #11.

- **Step 118 — Implement Layer 4 (Encrypted Google Drive Cloud Backup)**
  - **Action:** Upload encrypted JSON backups into `"Dairy Sathi Backups"` Drive folder (`drive.file`), enforcing **Wi-Fi Only** toggle (default ON) and **rolling retention `1–20` (default `10`)**. Track last backup timestamp & size in `app_metadata` for Backup Health banner (`>7d` stale warning).
  - **Target Path(s):** `data/backup/DriveBackupManager.kt`
  - **Depends On:** Step 105, Step 116, Step 061
  - **Acceptance Check:** MockWebServer test confirms Drive backup creates encrypted `DSB1` payload, skips on metered cell when `wifiOnly = true`, and prunes file #11.

- **Step 119 — Implement `RestoreEngine.kt` (`Replace All` vs `Merge LWW`)**
  - **Action:** Validate (1) decryption password if `DSB1`, (2) SHA-256 checksum, (3) `schema_version` compatibility (auto-runs `Migration` transform if older `v3.x` backup imported!). Force mandatory `Auto_` safety snapshot first! Mode A **`Replace All`**: clears operational tables inside single `@Transaction` and inserts backup rows. Mode B **`Merge (LWW)`**: merges record-by-record via `LwwConflictMerger` (`server_normalized_at`).
  - **Target Path(s):** `data/backup/RestoreEngine.kt`
  - **Depends On:** Step 111, Step 117, Step 046
  - **Acceptance Check:** Wrong password or corrupted JSON aborts restore cleanly leaving existing Room DB 100% untouched; Merge mode preserves newer local edit.

- **Step 120 — Implement Optional SQLCipher Enable/Disable Re-Key Manager**
  - **Action:** Provide safe encrypted-DB migration helper (`rekeyDatabase(enable: Boolean)`): takes `Auto_` pre-action backup, exports plaintext/encrypted DB copy via `sqlcipher_export` (or JSON rebuild if vendor ROM lacks helper), stores generated 256-bit passphrase inside `KeystoreCrypto` (`ALIAS_SQLCIPHER_PASSPHRASE`), flips `sqlcipher_enabled`, and prompts clean restart (`10.2`).
  - **Target Path(s):** `data/backup/SqlCipherToggleManager.kt`
  - **Depends On:** Step 019, Step 047, Step 117
  - **Acceptance Check:** Integrity test verifies row counts match identically pre- and post-toggle and passphrase never leaves Keystore/memory.

**Phase 20 Exit Gate:** BYOS Drive vault + 4-layer Backup/Restore + SQLCipher toggle unit/MockWebServer tests green.  
**Key Guardrails:** `Auto_` pre-action snapshot can NEVER be disabled in Settings; Drive backups default to Wi-Fi Only to save rural mobile data.
