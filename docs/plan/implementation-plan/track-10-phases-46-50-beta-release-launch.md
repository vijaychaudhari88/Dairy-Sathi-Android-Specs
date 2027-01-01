# Track 10 — R8, Performance, Chaos, Release Pipeline, Village Beta & Launch (Phases 46–50 · Steps 271–300)

> **Master Plan:** [Implementation Plan Index](README.md) · **Previous:** [← Track 09](track-09-phases-41-45-settings-i18n-qa-perf.md) · **Next:** Launch Complete / Post-v1 Backlog  
> **Architecture Layers (`2.4`):** Layer 16 (Release Hardening, Distribution & Operations) · **Specs Covered:** `1.4` (post-v1 backlog), `1.6`, `12.1`–`12.4`  
> **Exit Milestone:** Verified **sub-15 MB R8 APK**, `<2.0 s` cold start (Baseline Profiles + Macrobenchmark), 5-scenario Chaos & security audit green, automated Fastlane/GitHub Actions Play AAB + direct sideload OTA pipeline, **Banaskantha Village Beta** (20–50 farmers) passed, Gold Master live across Gujarat, scaling alerts (`60/75/85/95%`) + KPI dashboards active, and 14-day post-launch audit complete.

---

## Phase 46 — R8 Shrinking, Baseline Profiles, Macrobenchmark, Chaos & Security Audit

- **Track:** 10 · **Layer:** Layer 16 · **Depends On:** Phase 19, Phase 20, Phase 38, Phase 41, Phase 45 · **Unlocks:** Phases 47–48  
- **Parallelizable With:** None (release hardening gate) · **Effort Band:** 2.0 dev days  
- **PRD Specs:** [`12.2`](../../prd/12-android-nfrs-qa-and-release/12.2-non-functional-requirements-performance-slas.md), [`12.3`](../../prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md), [`10.2`](../../prd/10-security-sync-and-backup/10.2-encryption-corrected-firestore-storage-rules.md)  
- **Primary Packages:** `macrobenchmark/`, `app/src/main/baseline-prof.txt`, `app/proguard-rules.pro`

**Objective:** Shrink the signed release APK under **`15 MB`**, generate **Baseline Profiles** meeting **`<2.0 s` cold start** & **`60 fps`** on budget `$100` hardware, enforce **`<5% / hr` battery** & **`<800 MB`** storage budgets, execute ALL **5 Chaos Engineering scenarios** (`12.3`), and close the security penetration checklist.

### Steps 271–276

- **Step 271 — Tune R8 Minification, Resource Shrinking, 16 KB Page Alignment & ABI/Font Budget (`<15 MB` APK)**
  - **Action:** Run `./gradlew assembleRelease` + Android Studio APK Analyzer. Strip unused locales via `resourceConfigurations += listOf("en", "gu", "hi")`, trim unused font weights/vector PNGs, tighten R8 rules (ensure Kotlinx Serialization, Room, `pdfbox-android`, Firestore, and `ByosMediaObject` survive full shrinking!). Verify **Android 15+/16 16 KB native library page-size alignment** (`zipalign -c -P 16 -v 4` — enforced by Google Play **Feb 1, 2027**) across `sqlcipher-android >= 4.6.1`, ML Kit, and CameraX `.so` binaries built with AGP `8.5.1+`/`9.5.3` + NDK `r28+`. Keep optional Gemma 3 weights strictly excluded from APK (on-demand Wi-Fi DL). Run `verifyApkSizeBudget`.
  - **Target Path(s):** `app/build.gradle.kts`, `app/proguard-rules.pro`
  - **Depends On:** Step 004, Step 270
  - **Acceptance Check:** Signed release APK **`< 15 MB`** (escalation trigger `> 20 MB`); smoke-testing shrunk APK with the 3–5 Maestro CLI flows on 1–2 USB phones (isolated non-prod Firebase config) verifies PDF export, FTS5 search, JSON serialization, and Compose `testTagsAsResourceId` selectors remain queryable after R8 minification/resource shrinking.

- **Step 272 — Generate Baseline Profiles & Run Macrobenchmark Suite**
  - **Action:** Add `:macrobenchmark` module profiling cold start, warm start, Animal List scroll (`300` rows), Dashboard render, and `<AnimalSelectSheet />` open on a budget 3–4 GB RAM physical device (or constrained emulator). Generate `baseline-prof.txt` wired via `ProfileInstaller`. Validate exact `12.2` SLAs: **Cold Start `< 2.0 s`** (`<3.0 s` worst-case, escalate `>3.5 s`), **Warm Start `< 1.0 s`** (escalate `>1.5 s`), **`60 fps`** (`<=5%` dropped frames).
  - **Target Path(s):** `macrobenchmark/src/main/java/com/dairysathi/macrobenchmark/*`, `app/src/main/baseline-prof.txt`
  - **Depends On:** Step 271
  - **Acceptance Check:** Macrobenchmark medians satisfy Cold `<2.0 s`, Warm `<1.0 s`, and jank `<5%`.

- **Step 273 — Profile Room, FTS5, Dedup, Cache, Sync & Storage SLAs**
  - **Action:** Capture release-build benchmark assertions matching `12.2`: Single write `<=8 ms` / read `<50 ms`, 50-animal list `<200 ms`, FTS5 10k rows `<20–50 ms`, Levenshtein dedup `<=15 ms`, Query Cache hit `<20 ms` (`70–80%` hit rate), Cloud single sync `<2 s` / bulk 10+ `<5 s`, total local DB + media cache healthy `<800 MB` (warning banner fires `>800 MB`).
  - **Target Path(s):** `docs/qa/PERFORMANCE_BENCHMARKS.md`
  - **Depends On:** Step 272
  - **Acceptance Check:** Every metric meets Target SLA or documented remediation patch merged & re-measured.

- **Step 274 — Battery Drain Benchmark (`<5% / hr` Active Rural Use)**
  - **Action:** Run 60-minute active rural usage script (logging milk, browsing animals, camera tag scans, offline reads + periodic WorkManager ticks) capturing `adb shell dumpsys batterystats`. Confirm CameraX releases on stop, BLE does not scan idle, and `SyncWorker` respects `<20%`/`<10%` battery guards.
  - **Target Path(s):** `docs/qa/BATTERY_AUDIT.md`
  - **Depends On:** Step 272
  - **Acceptance Check:** Measured active drain **`< 5% / hr`** (escalation `> 8% / hr`).

- **Step 275 — Execute All 5 Chaos Engineering Scenarios (`12.3`)**
  - **Action:** Run & record pass/fail evidence for every scenario:
    1. **2G Throttle & 100% Packet Loss:** verify `0 ms` local CRUD, adaptive `10m/2h` backoff, `2G` banner, zero dropped items after attempt 5 → `Manual Review Queue`.
    2. **Mid-Migration Process Kill:** `kill -9` mid-Room migration → verify pre-migration `Auto_` snapshot auto-rolls back cleanly (`max 3` retries, `0` data loss).
    3. **Concurrent Two-Device LWW Conflict:** edit same animal's `amount`/`status` offline on 2 devices → verify Conflict Courtroom modal, Day-7 record-only freeze, Day-30 auto-resolve.
    4. **Offline AI & Voice Degradation:** airplane mode → verify honest mic lock (keyboard open!), 4-pillar Offline Assistant Modal, `"Remind Me When Online"` queue.
    5. **Quota Exhaustion (`429` / BYOK Breaker):** simulate central daily AI Studio quota exhaustion & BYOK `100 req`/`500K tok` breach → verify `T1` reservation holds and breaker halts calls cleanly with `CircuitBreakerError`.
  - **Target Path(s):** `docs/qa/CHAOS_TEST_LOG.md`
  - **Depends On:** Step 271
  - **Acceptance Check:** All 5 chaos scenarios recover with **zero** data loss, **zero** crashes, and clean user feedback.

- **Step 276 — Security & Privacy Penetration Checklist**
  - **Action:** Verify: Firestore Emulator rules pass (`is_mock_data != true`, `/production_records/`, zero admin bypass), `apk` decompile scan finds `0` hardcoded Gemini keys/secrets, `allowBackup="false"`, TLS 1.3 cleartext blocked, `FileProvider` denies DB path, optional SQLCipher DB header unreadable with standard `sqlite3`, zero PII/PINs in logcat or `audit_log`, zero GPS permissions.
  - **Target Path(s):** `docs/qa/SECURITY_AUDIT_CHECKLIST.md`
  - **Depends On:** Step 103, Step 271
  - **Acceptance Check:** 100% of security checklist items marked PASS with command evidence.

**Phase 46 Exit Gate:** APK `<15 MB`, Cold Start `<2.0 s`, Battery `<5%/hr`, 5/5 Chaos tests passed, Security checklist 100% PASS.  
**Key Guardrails:** Never disable R8 just to work around a missing keep rule — fix the exact ProGuard rule!

---

## Phase 47 — Signed Release Pipeline, Play In-App Updates, Sideload OTA & Telemetry

- **Track:** 10 · **Layer:** Layer 16 · **Depends On:** Phase 18, Phase 38, Phase 45, Phase 46 · **Unlocks:** Phases 48–49  
- **Parallelizable With:** None (builds distribution artifact) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`12.1`](../../prd/12-android-nfrs-qa-and-release/12.1-android-app-lifecycle-shortcuts-ota-update-strategy.md), [`12.4`](../../prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md)  
- **Primary Packages:** `fastlane/`, `.github/workflows/release.yml`, `data/worker/OtaCheckWorker.kt`, `core/telemetry/`

**Objective:** Automate signed AAB (Play Console) + signed APK (direct rural sideload on Firebase Hosting) builds with **Keystore SHA-1/SHA-256** registered for Google Sign-In & Phone Auth, wire the **3-Tier Update Policy** (`Type A/B/C` via Play In-App Updates + `24h` / `15-min` hotfix OTA Worker), and finalize Crashlytics / Performance / Hashed Analytics telemetry.

### Steps 277–282

- **Step 277 — Configure Release Signing, Keystore Security & Firebase SHA-1/SHA-256**
  - **Action:** Generate upload keystore + Play App Signing enrollment checklist (store keystore & passwords strictly in encrypted CI secrets — **never in Git!**). Register **debug, staging, upload, and Play App Signing SHA-1 & SHA-256** fingerprints in Firebase Console so Google Sign-In, Drive OAuth (`drive.file`), and Phone Auth work seamlessly on signed builds (`12.4`).
  - **Target Path(s):** `docs/release/SIGNING_AND_FIREBASE_SETUP.md`, `app/build.gradle.kts` (reads env vars)
  - **Depends On:** Step 271
  - **Acceptance Check:** Signed release APK installs and completes Google Sign-In + `drive.file` consent without `ApiException: 10` (DEVELOPER_ERROR).

- **Step 278 — Build Fastlane / GitHub Actions Release Workflow (`play` AAB + `sideload` APK)**
  - **Action:** Configure **`productFlavors`: `play` (zero `REQUEST_INSTALL_PACKAGES`) vs `sideload` (`src/sideload/AndroidManifest.xml` declares `REQUEST_INSTALL_PACKAGES`, `12.1`)**. Create `.github/workflows/release.yml` (triggered by semver tag `v*.*.*`, not PR forks) + `fastlane/Fastfile`: runs full CI gate (zero `gcloud firebase test`, parsed JUnit XML gate, merged-manifest check confirming `0` `REQUEST_INSTALL_PACKAGES` in `play`) → builds signed **`play` AAB** (Play Console Internal Track) → builds signed **`sideload` APK** + generates SHA-256 + `version_manifest.json` (`{version_code, version_name, update_type, min_supported_version_code, apk_url, sha256, signing_cert_sha256, changelog_{gu,hi,en}}`) deployed to **Firebase Hosting**.
  - **Target Path(s):** `.github/workflows/release.yml`, `fastlane/Fastfile`, `firebase/hosting/version_manifest.template.json`, `app/src/sideload/AndroidManifest.xml`
  - **Depends On:** Step 269, Step 277
  - **Acceptance Check:** Dry-run tag build emits both signed AAB & signed APK (`<15 MB`) with matching SHA-256 manifest.

- **Step 279 — Implement 3-Tier Update Policy (`Play In-App Updates` + `OtaCheckWorker`)**
  - **Action:** Implement exact `12.1` tiers for `play` (`AppUpdateManager`, no self-install permission) and `sideload` (`OtaVersionApi` + **mandatory SHA-256 & signing-certificate verification** before launching installer):
    - **Type A (Optional):** Flexible update / `10 s` snackbar; auto-prompts after `3d`.
    - **Type B (Recommended):** Dismissible modal (`remind 1h / 4h / 12h / 1 wk`).
    - **Type C (Critical / Room Schema Migration):** Play Immediate / blocking full-screen update; **flushes open form state into `form_drafts`** and guarantees Room DB + `sync_queue` preservation across install!
    Schedule `OtaCheckWorker` every **`24h`** + **`15-min`** critical hotfix check on unmetered/good connectivity (skips when offline/battery `<20%`).
  - **Target Path(s):** `core/update/AppUpdateCoordinator.kt`, `data/worker/OtaCheckWorker.kt`, `presentation/components/UpdatePromptDialog.kt`
  - **Depends On:** Step 106, Step 137, Step 228
  - **Acceptance Check:** MockWebServer tests verify Type A snackbar, Type B snooze timers, Type C flushes open draft before blocking, and bad SHA-256 rejects APK URL.

- **Step 280 — Wire Crashlytics, Performance Monitoring & Hashed-ID Analytics**
  - **Action:** Implement `DairyTelemetry.kt` honoring `analytics_opt_out` DataStore toggle (`12.4`). Hash `farmer_id` via salted SHA-256 (never send raw phone/name/ear-tag PII to Analytics!). Emit exact canonical events: `app_launch`, `record_milk_{manual,ocr,sms,pdf}`, `ai_request_{success,fallback,blocked,quota}`, `ai_fallback_used`, `sync_{success,failed,conflict}`, `onboarding_completed`, `alert_interacted`, `backup_completed`. Verify R8 uploads ProGuard mapping file to Crashlytics automatically.
  - **Target Path(s):** `core/telemetry/DairyTelemetry.kt`, `app/build.gradle.kts` (Crashlytics mapping upload)
  - **Depends On:** Step 061, Step 277
  - **Acceptance Check:** DebugView/unit fake verifies zero raw phone/name fields inside event bundles and opting out silences 100% of Analytics + Crashlytics collection.

- **Step 281 — Smoke-Test Clean Upgrade Path (Play Internal v1.0.0 → v1.0.1 & Sideload OTA)**
  - **Action:** Install `v1.0.0` signed build → seed real-shaped data + open unsaved `form_drafts` → upgrade to `v1.0.1` (both AAB track and direct APK overwrite; reuse Maestro upgrade smoke flow from Step 267) → confirm zero data loss, intact Keystore prefs/PIN, preserved `sync_queue`, and recovered `form_drafts`.
  - **Target Path(s):** `docs/qa/UPGRADE_SMOKE_LOG.md`
  - **Depends On:** Step 278, Step 279
  - **Acceptance Check:** 100% of seeded records, drafts, PIN, and Drive link survive in-place upgrade cleanly.

- **Step 282 — Configure Firebase Hosting Sideload Download Page (Trilingual)**
  - **Action:** Ship tiny mobile-first trilingual (`gu`/`hi`/`en`) static landing page serving the latest signed APK, SHA-256 checksum, **Android Developer Verification** compliance check (`com.dairysathi.app` signing keys registered so 2026–2027 certified Android devices permit sideloading without block), Android "Install unknown apps" 3-step illustrated help, Play Store link, and privacy policy + account deletion URLs.
  - **Target Path(s):** `firebase/hosting/index.html`, `firebase/hosting/delete-account.html`, `firebase/hosting/privacy.html`, `docs/ops/SPARK_DELETION_PURGE_RUNBOOK.md`
  - **Depends On:** Step 278
  - **Acceptance Check:** All static pages return HTTPS `200 OK`, render fast on simulated 2G (`<15 KB` HTML/CSS), expose public account-deletion form/instructions naming `Dairy Sathi` (no CAPTCHA/re-download wall, `10.5`), and document the manual/scripted `30-day` Spark purge runbook.

**Phase 47 Exit Gate:** Signed AAB & `<15 MB` APK automated, SHA fingerprints wired, Type A/B/C updates & OTA verified, hashed telemetry live.  
**Key Guardrails:** Never commit keystores/secrets; never emit raw phone/farm names/ear tags into Firebase Analytics; always flush drafts before Type C updates.

---

## Phase 48 — Banaskantha Village Beta Preparation, Field Execution & Triage

- **Track:** 10 · **Layer:** Layer 16 · **Depends On:** Phase 24, Phase 46, Phase 47 · **Unlocks:** Phase 49  
- **Parallelizable With:** None (real-world validation gate) · **Effort Band:** 10–14 calendar days (incl. field window)  
- **PRD Specs:** [`1.3`](../../prd/01-product-and-adrs/1.3-target-personas.md), [`12.3`](../../prd/12-android-nfrs-qa-and-release/12.3-automated-qa-chaos-engineering-village-beta-gates.md), [`1.6`](../../prd/01-product-and-adrs/1.6-success-metrics-product-kpis-farmer-roi-targets.md)  
- **Primary Packages:** `docs/beta/`, hotfix patches in `app/`

**Objective:** Execute the mandatory **Banaskantha district (Gujarat) Village Beta** with **20–50 real dairy farmers** on budget `₹8,000–₹12,000` Android smartphones validating sunlight readability, wet/gloved tapping, Amul/Banas slip OCR & PDF accuracy, offline sync reliability, `<3.0 s` cold start, and `<5% / hr` battery drain.

### Steps 283–288

- **Step 283 — Recruit Beta Cohort (20–50 Farmers) & Prepare Consent + Gujarati Onboarding Cards**
  - **Action:** Recruit mix of Smallholders (`5–15` animals) and Progressive farmers (`15–50` animals) across Banaskantha cooperative societies (Amul/Banas Dairy). Prepare plain-Gujarati DPDP informed consent sheet (explaining offline-first data ownership & optional Drive/AI consent), 1-page laminated quick-reference card (QR scan, Sold-First milk, `1962` helpline, WhatsApp feedback group), and Play Closed Testing + sideload APK onboarding kit.
  - **Target Path(s):** `docs/beta/BANASKANTHA_BETA_PROTOCOL.md`, `docs/beta/CONSENT_AND_FIELD_CARD_GU.md`
  - **Depends On:** Step 282
  - **Acceptance Check:** 20–50 farmers enrolled with signed consent and baseline metrics logged (`weekly record-keeping hrs`, current missed-heat rate).

- **Step 284 — Conduct Outdoor Sunlight & Wet/Gloved Ergonomics Field Sessions**
  - **Action:** Observe farmers during real **5:00 AM** (Night Vision mode) and **noon outdoor** (Sunlight AAA mode) milking rounds. Log tap misses, glare complaints, Gujarati conjunct readability on `3–4 GB` RAM phones, `60.dp`/`72.dp` comfort, `80.dp` Close-Up Slide-to-Confirm completion rate, and honest offline voice mic comprehension.
  - **Target Path(s):** `docs/beta/FIELD_ERGONOMICS_LOG.md`
  - **Depends On:** Step 283
  - **Acceptance Check:** Target `>=90%` first-tap success on primary CTAs; zero unrecoverable confusion on Night Vision toggle or offline mic state.

- **Step 285 — Validate Real Amul / Banas Cooperative Slips, PDFs & SMS Parsing Accuracy**
  - **Action:** Collect real consented cooperative slips (anonymize any farmer PII before saving test fixtures!), run Camera OCR (`1024px` JPEG), pasted Banas `CSft-30` / Amul SMS, and `pdfbox-android` PDF import. Measure `±₹0.05` match rate, low-confidence OCR edit friction, and split-pour grouping accuracy across real lighting/crumpled paper!
  - **Target Path(s):** `docs/beta/COOP_SLIP_ACCURACY_LOG.md`
  - **Depends On:** Step 283
  - **Acceptance Check:** PDF mathematical reconciliation accuracy `>=99%` (`<=₹0.05` variance); OCR high-confidence fields correct `>=95%`; any new slip layout regex patched cleanly.

- **Step 286 — Audit Field Telemetry: Cold Start `<3.0 s`, Battery `<5%/hr`, Sync `>95%` & Crash `<0.5%`**
  - **Action:** Pull 7–14 days of Crashlytics, Performance Monitoring, and anonymized metrics across real budget Android devices (`₹8k–₹12k`, Android 8–14, patchy 2G/4G): cold start worst-case `<3.0 s`, battery drain `<5% / hr`, sync success `>95%`, zero mock-data leaks in Firestore console, Spark daily reads/writes projection for 100 farms.
  - **Target Path(s):** `docs/beta/BETA_TELEMETRY_AUDIT.md`
  - **Depends On:** Step 284, Step 285
  - **Acceptance Check:** Real-device telemetry passes all release-blocker gates (`crash <0.5%`, `sync >95%`, `0` data-loss incidents).

- **Step 287 — Run P0 / P1 Beta Triage & Hotfix Patch Sprint**
  - **Action:** Categorize every farmer issue using `12.4` SLAs (`P0` data loss/outage/emergency alert failure, `P1` broken core flow, `P2` minor bug, `P3` backlog). Fix 100% of P0 & P1 bugs, add regression unit/UI tests for every fix, re-run CI + `check-strings-parity.py`, and push beta hotfix via Type B/C update to verify OTA end-to-end on real phones!
  - **Target Path(s):** Bugfix commits + `docs/beta/BETA_FIX_CHANGELOG.md`
  - **Depends On:** Step 286
  - **Acceptance Check:** `0` open P0/P1 defects; OTA hotfix succeeds on beta cohort without losing local records.

- **Step 288 — Collect Beta Exit Survey (Time Saved, NPS & Go/No-Go Sign-Off)**
  - **Action:** Measure pilot outcomes against `1.6` targets: weekly record-keeping time (`2–3 hrs/wk` baseline → trending `<1 hr/wk`), alert interaction, backup adoption, individual-milk opt-in rate, and qualitative Gujarati wording clarity. Complete formal **Go / No-Go Beta Sign-Off**.
  - **Target Path(s):** `docs/beta/BETA_EXIT_SIGNOFF.md`
  - **Depends On:** Step 287
  - **Acceptance Check:** Signed Go/No-Go document confirms readiness for Gold Master freeze (Phase 49).

**Phase 48 Exit Gate:** Banaskantha beta completed (`20–50` farmers), `0` P0/P1 defects, real-world slip/PDF/sync/battery/cold-start gates green.  
**Key Guardrails:** Strip real farmer names/phones before committing any beta slip layout into automated test fixtures; forbid running VLM test agents on real beta slips; never rush Play Production launch if `P0` remains open. Banaskantha Beta is the ongoing real-OEM fidelity gate — sanitized P0/P1 visual regressions feed back into Layer 1/2 synthetic fixtures (`12.3`).

---

## Phase 49 — Gold Master Freeze, Play Console Rollout & Support Runbooks

- **Track:** 10 · **Layer:** Layer 16 · **Depends On:** Phase 47, Phase 48 · **Unlocks:** Phase 50  
- **Parallelizable With:** None (release gate) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`1.5`](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`12.4`](../../prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md), [`10.5`](../../prd/10-security-sync-and-backup/10.5-india-dpdp-act-gdpr-compliance.md)  
- **Primary Packages:** `docs/release/`, `fastlane/metadata/`

**Objective:** Freeze `libs.versions.toml` and legal/medical/EVP/AI disclaimers, finalize trilingual Play Store listing + Data Safety form, execute staged Play Console rollout (**Internal → Closed → Production**) + live sideload portal, and publish **P0/P1/P2/P3 Support & Incident Runbooks**.

### Steps 289–294

- **Step 289 — Freeze `libs.versions.toml`, Schema `v3.5.0` & Legal/Medical Disclaimers**
  - **Action:** Lock exact dependency versions (zero floating `+` ranges), confirm `app/schemas/350.json` checksum, freeze reviewed Gujarati/Hindi/English disclaimers (EVP herbal, AI medical liability, `1962` Emergency Vet Helpline, DPDP Privacy Policy, Terms of Use), and create reproducible release tag `v1.0.0-gold`.
  - **Target Path(s):** `docs/release/GOLD_MASTER_MANIFEST.md`, `gradle/libs.versions.toml`
  - **Depends On:** Step 288
  - **Acceptance Check:** Clean checkout rebuild reproduces green CI + `<15 MB` APK with zero snapshot/dynamic dependencies.

- **Step 290 — Prepare Trilingual Play Console Store Listing (`gu`, `hi`, `en`)**
  - **Action:** Produce localized titles, short/full descriptions emphasizing offline-first zero-cost Gujarat dairy companion, `100%` honest feature claims (no fake offline voice claim!), high-contrast sunlit/Night Vision phone + tablet screenshots, feature graphic, and `512×512` adaptive launcher icon.
  - **Target Path(s):** `fastlane/metadata/android/{en-US,gu-IN,hi-IN}/**`
  - **Depends On:** Step 289
  - **Acceptance Check:** Play Console metadata passes character limits and visual inspection across all 3 locales.

- **Step 291 — Complete Play Console Data Safety, Health Disclaimer & Content Rating Forms**
  - **Action:** Accurately declare: zero fine/coarse GPS collected, zero `READ_MEDIA_IMAGES`/`READ_SMS` permissions (Photo Picker + SMS Retriever), optional Drive backup (`drive.file`), optional Phone/Google/Email auth, encrypted in transit (TLS 1.3), user-controlled Delete Account (in-app button + public HTTPS `200 OK` web deletion URL, no re-download/CAPTCHA wall, names `Dairy Sathi`), opt-out hashed analytics/Crashlytics, and veterinary-informational-only disclaimer (not licensed medical advice).
  - **Target Path(s):** `docs/release/PLAY_DATA_SAFETY_DECLARATION.md`
  - **Depends On:** Step 289
  - **Acceptance Check:** Play Console Pre-Launch Report shows `0` policy rejections or missing Data Safety disclosures.

- **Step 292 — Publish Staged Rollout (`Internal → Closed Beta → 10% → 50% → 100% Production`)**
  - **Action:** Promote signed `v1.0.0` AAB through Internal → Closed → Production staged rollout (`10%` hold 48h watching Crashlytics `<0.5%` → `50%` hold 48h → `100%`), simultaneously updating Firebase Hosting `version_manifest.json` + signed APK for Gujarat direct sideload users. Ensure instant rollback command ready.
  - **Target Path(s):** `docs/release/ROLLOUT_LOG.md`
  - **Depends On:** Step 290, Step 291, Step 278
  - **Acceptance Check:** Play Console Pre-Launch Report (`Robo` crawl, optional non-blocking advisory check distinct from banned standalone Firebase Test Lab CLI/API shutting down Sep 30, 2027) reports `0` crashes; staged rollout live cleanly.

- **Step 293 — Author Support SLA Runbooks (`P0 <24h`, `P1 <1wk`, `P2 <1mo`, `P3 Backlog`)**
  - **Action:** Document operational incident playbooks matching `12.4`: **P0** (data loss, outage, emergency alert failure — **`<24h`** response, Type C hotfix + farmer comms in Gujarati), **P1** (broken core workflow — **`<1wk`**), **P2** (minor bug — **`<1mo`**), **P3** (enhancement backlog). Include **7-day read-only Support Access** protocol (explicit farmer approval, zero admin bypass!) and WhatsApp/email triage template.
  - **Target Path(s):** `docs/ops/SUPPORT_SLA_RUNBOOKS.md`
  - **Depends On:** Step 289
  - **Acceptance Check:** Runbook includes exact step-by-step recovery for: Firestore outage, broken migration, Quota `429` surge, lost-phone remote lockout, and **DPDP Rules 2025 Phase 3** (`72-hr` DPBI breach intimation, `1-yr` log retention check, `<=90d` grievance SLA).

- **Step 294 — Prepare Rollback & Critical Hotfix Drill**
  - **Action:** Execute tabletop drill verifying Play Console Halt Rollout, Firebase Hosting revert of `version_manifest.json`, and pushing a simulated `v1.0.1` Type C hotfix tag through GitHub Actions dry-run (`<30 min` turnaround).
  - **Target Path(s):** `docs/ops/ROLLBACK_DRILL_LOG.md`
  - **Depends On:** Step 292, Step 293
  - **Acceptance Check:** Drill finishes inside 30 min with verified checklist signatures.

**Phase 49 Exit Gate:** Gold Master live on Play Console + sideload portal, Data Safety verified, Support SLA runbooks & rollback drill complete.  
**Key Guardrails:** Never publish unapproved/floating dependencies; never skip Data Safety Delete-Account URL disclosure.

---

## Phase 50 — Gujarat Soft Launch, Scaling Thresholds, KPI Tracking & 14-Day Audit

- **Track:** 10 · **Layer:** Layer 16 (Operations & Growth) · **Depends On:** Phase 49 · **Unlocks:** Post-v1 Roadmap (`1.4`)  
- **Parallelizable With:** None (final launch & audit phase) · **Effort Band:** 14 calendar days monitoring  
- **PRD Specs:** [`1.4`](../../prd/01-product-and-adrs/1.4-product-scope-boundaries.md), [`1.6`](../../prd/01-product-and-adrs/1.6-success-metrics-product-kpis-farmer-roi-targets.md), [`12.4`](../../prd/12-android-nfrs-qa-and-release/12.4-distribution-signing-monitoring-scaling-support-slas.md)  
- **Primary Packages:** `docs/ops/`, `CONTEXT_LEDGER.md`

**Objective:** Execute Gujarat soft launch monitoring, configure **Firebase Spark free-tier scaling alerts (`60% / 75% / 85% / 95%`)** with Blaze / cooperative-licensing decision triggers, instrument ALL **Product KPI & Farmer ROI dashboards (`1.6`)**, complete the **14-day post-launch audit**, and hand off prioritized Post-v1 Brainstorm backlog items (`1.4`).

### Steps 295–300

- **Step 295 — Configure Free-Tier Scaling Alerts (`60% / 75% / 85% / 95%`)**
  - **Action:** Set up Google Cloud / Firebase Spark quota budget & read/write/egress + Gemini AI Studio quota + Phone Auth **Blaze SMS** (first 10/day free) monitors with automated escalation (`12.4`):
    - **`60%`:** Review + alert email.
    - **`75%`:** Enable aggressive caching & defer low-priority WorkManager jobs.
    - **`85%`:** Throttle non-critical cloud traffic (`T3`/`T4`).
    - **`95%`:** Critical-only mode; trigger business decision (**Firebase Blaze `₹2,000–5,000/mo`** for `100–200` farms OR **cooperative licensing `₹50–100/farm/mo`**).
  - **Target Path(s):** `docs/ops/SCALING_THRESHOLDS_PLAYBOOK.md`
  - **Depends On:** Step 292
  - **Acceptance Check:** Synthetic test alert verifies email/notification delivery at `60%` threshold and `$0.00` hard billing stop documented on central Gemini key.

- **Step 296 — Build KPI & Farmer ROI Tracking Dashboard Sheet (All `1.6` Metrics)**
  - **Action:** Track exact `1.6` baseline → target metrics (privacy-preserving, hashed `farmer_id`):
    - **Adoption/Retention:** `100–200` active farms (6 mo), `>60%` DAU, `>90%` MAU, `>70%` 30-day / `>50%` 90-day retention.
    - **Farmer ROI:** weekly record-keeping `2–3 hrs → <1 hr/wk`, heat detection `60–70% → 70–80%`, calving interval `12–13 mo`, `>90%` Vaccination / `>85%` Deworming compliance.
    - **Feature Usage:** `>90%` offline actions, `>80%` alert interaction, `>50%` first-month backup, `30–40%` individual-milk opt-in.
    - **Quality/Reliability:** `>95%` sync success, `>99.9%` integrity, `<0.5%` crash rate, `4+` Play rating, NPS `>50`, **P0 critical `<24h` / P1 `<1 wk`**.
  - **Target Path(s):** `docs/ops/KPI_SCORECARD.md`
  - **Depends On:** Step 280, Step 292
  - **Acceptance Check:** Day-1 live dashboard populates every automated metric (`app_launch`, `sync_*`, `crash`, `offline ratio`) cleanly with zero PII exposure.

- **Step 297 — Execute Gujarat Soft Launch Community Onboarding**
  - **Action:** Roll out beyond Banaskantha pilot to neighboring Gujarat cooperative clusters (e.g., Anand/Amul, Mehsana/Dudhsagar) via cooperative leaders and direct sideload links; collect translation feedback (`translation_feedback`) and Amul/Banas PDF/SMS format variations.
  - **Target Path(s):** `docs/ops/GUJARAT_LAUNCH_NOTES.md`
  - **Depends On:** Step 292, Step 295
  - **Acceptance Check:** First 50–100 farms onboarded smoothly with `<24h` support response and `0` Spark quota breaches.

- **Step 298 — Conduct Day-14 Post-Launch Audit (Stability, Sync, AI Quota & Data Integrity)**
  - **Action:** At **T+14 days** post-production launch, audit: Crashlytics top 10 stack traces (`<0.5%` gate), ANR rate, Play Console reviews/ratings (`4+` target), Firestore daily read/write headroom vs projections, BYOS Drive upload failure rate, Gemini `T1` reservation hits & BYOK adoption, and `data_integrity_log` summary across opted-in feedback.
  - **Target Path(s):** `docs/ops/POST_LAUNCH_14D_AUDIT.md`
  - **Depends On:** Step 296, Step 297
  - **Acceptance Check:** Audit signed off with concrete stabilization tasks (if any) prioritized into `v1.0.x` patch queue.

- **Step 299 — Close Documented Minor Spec Open Items & External Data Backlog**
  - **Action:** Review external domain datasets flagged absent across the 106-file source corpus so v1.1 can incorporate verified veterinary/cooperative references when supplied: (1) Linear Two-Axis Fat/SNF pricing / CLR calculator, (2) Mastitis CMT/SCC matrix, (3) Gujarat feed nutritional table (`DM%`, `CP%`, `TDN`, `ME`, Amul Dan/Banas Dan/kapasiya/azolla), (4) per-vaccine exact `ml`/`mg/kg` dosages, (5) finalize minor source variances (Mastitis EVP recipe `100g + oil 2×/d` vs `200g 3×/d`, Health Score 4- vs 5-factor, virtual-leaf promo `>5` bimonthly vs `>10×` lifetime).
  - **Target Path(s):** `docs/ops/V1_1_OPEN_SPEC_DECISIONS.md`
  - **Depends On:** Step 298
  - **Acceptance Check:** Every open item has an owner, source dependency (NDDB / licensed vet / co-op rate chart), and zero fabricated formulas in code.

- **Step 300 — Handoff Post-v1 Brainstorm Backlog (`1.4`) & Update `CONTEXT_LEDGER.md`**
  - **Action:** Archive `v1.0.0` Gold Master milestone, update `CONTEXT_LEDGER.md` to reflect shipped state & final metrics, and rank Post-v1 / Phase 2 backlog items (`1.4`): *Multi-farm tenant/RBAC sub-accounts, direct co-op ERP webhooks, Weather Comfort Shields, AI Tech Performance Scorecards, Kitchen Pharmacy Recipe Guide, Cooperative Dispute Buster*, plus optional national expansion beyond Gujarat.
  - **Target Path(s):** `docs/ops/POST_V1_ROADMAP_HANDOFF.md`, `CONTEXT_LEDGER.md`
  - **Depends On:** Step 298, Step 299
  - **Acceptance Check:** `bash scripts/check-stubs.sh` exits `0`; complete 50-Phase / 300-Step implementation plan closed cleanly with zero unowned tasks.

**Phase 50 Exit Gate:** Gujarat soft launch stable (`<0.5%` crash, `>95%` sync), `60/75/85/95%` alerts live, KPI scorecard active, 14-day audit complete, Post-v1 handoff documented.  
**Key Guardrails:** Never enable uncapped cloud billing silently — require explicit approval at `95%` threshold; never fabricate missing NDDB/vet dosage or Fat/SNF tables.
