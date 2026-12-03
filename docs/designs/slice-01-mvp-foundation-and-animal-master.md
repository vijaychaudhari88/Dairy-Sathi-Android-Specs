# Slice 1 Design Spec: MVP Foundation, Barn Chrome, Security & Animal Master Registry

**Package:** `com.vghost.dairysathiapp`
**Runtime:** Native Android (Kotlin, Jetpack Compose, Material 3, Room SQLite WAL mode, WorkManager) · `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26` · ₹0 offline-first budget
**Schema Target:** `schema_v3.2.0` (Phase 2 Goldfish-Resolved)
**Contracts:** [slice-01-contracts.md](slice-01-contracts.md) · **Tickets:** [docs/tickets/slice-01/README.md](../tickets/slice-01/README.md)

---

## Section 1: Scope, Architecture Boundaries & Room SQLite `v3.2.0` Core Tables

### 1.1 Slice 1 Scope & Out-of-Scope Boundaries
Slice 1 establishes the offline-first application shell and Animal Master Registry:
- **In Scope:**
  1. App skeleton & Barn Navigation Chrome (`60.dp` Top Header with max `2` right slots, `56.dp` 4-tab Bottom Nav backed by `List<BottomNavDestination>` ready for Tab 5 in V2, `280.dp` Hamburger Drawer, context-aware `56.dp`/`64.dp` FAB with `1s` long-press Quick Actions grid).
  2. `<100ms` hot-swappable themes (**7:1 Sunlight Flat** & **4:00 AM Night Vision Dark** with `#FCA5A5` `>= 7:1` red text + `1.dp`/`2.dp` borders) and Indic localization cascade (`gu-IN` → `hi-IN` → `en-IN` with inline `"EN"` badge, currency stored as `Long` paise).
  3. 3-step Golden Path Onboarding initializing offline `guest_<UUID>` identity, optional 4-digit PIN (prerequisite for `BiometricPrompt`, `15m` persisted auto-lock, `30s` persisted failed-attempt lockout, `FLAG_SECURE` Recent Apps blur), manual/scheduled `WorkManager` (`02:00 AM` flex window) + `PreAction` 7-day + decoupled `NetworkType.CONNECTED` Google Drive (`drive.file`) backups with `PRAGMA wal_checkpoint(TRUNCATE)`, and Core MVP Settings.
  4. Animal Master Registry (`animals` + `@Fts4` offline search `<50ms` with phonetic transliteration + bounded `<= 200`-row Levenshtein `1–2` fuzzy match), Quick (`6`-field) vs. Detailed (`9`-section) entry, read-time `isGrandfathered` ratchet, `<200 KB` (`500 KB` cap) EXIF-stripped photo compression, 30-day recursive soft-delete Trash (`deletion_metadata`), `form_drafts` auto-save (`30s` / `1,000ms` debounce + `ON_STOP`/`onCleared()` flush, `7-day` retention), 7-card Individual Profile (with Male exclusions & read-only Archived state), and 4 MVP Home Widgets (Herd Census, Reproductive Matrix, Ranked Alerts Carousel `Red -> Orange -> Yellow` with deterministic tie-breakers, Recent Farm Activities Feed).
  5. Read-only Slice 1 summary/stub screens for Tab 3 (`Breeding & Health`) and Drawer `Breeding` / `Health` / `EVP Guide`.
- **Out of Scope (Deferred to Later Slices / V2):**
  - Daily milk yield logging & cooperative fat/SNF payout ledgers (Slice 2+).
  - Full AI/heat/calving event logging workflows and veterinary treatment/EVP schedules (Slice 2+).
  - 5th Bottom Nav tab and cloud multi-device sync beyond `drive.file` backup export/restore.

### 1.2 Layer & Module Boundaries (Testing Seams)
All Slice 1 logic sits behind four clean seams inside `com.vghost.dairysathiapp`:
1. **`domain/` (Pure Deterministic Kotlin — Zero Android/Room Dependencies):**
   - Animal identity & tag validation (`^[A-Z0-9-]+$`, max `20 chars`), active-unique vernacular name checks (`2–50 chars`), `Name (Tag)` formatting.
   - Species lock & breed filtering (`Cow` `280d`/`250d`, `Buffalo` `310d`/`270d`), 3 age estimators (`ACTUAL`, `AGE_GROUP`, `LACTATION`), `<30d` cattle-only dehorning guard (`UNKNOWN / REQUIRES_DOB` when `dob_epoch_day == null`), and read-time `isGrandfathered` ratchet.
   - Hard biological/safety lock evaluators (`Sex.MALE -> repro_status == null`, Quarantine lock, Active Withdrawal lock) and deterministic Alert Priority comparator (`severityRank ASC, dueOrExpiryEpochDay ASC, animalName ASC, animalId ASC`).
   - Latin-to-Gujarati/Devanagari phonetic transliterator + bounded Levenshtein (`1–2`) fuzzy scorer.
   - Indian locale formatters (`Long` paise → `₹1,50,000`, `DD/MM/YYYY`, `L`, `kg`) and PBKDF2/SHA-256 PIN + lockout state machine.
2. **`data/` (Room SQLite WAL Mode + Local File/Drive Adapters):**
   - `DairySathiDatabase` (`version = 3` / `schema_v3.2.0`, `JournalMode.WRITE_AHEAD_LOGGING`), DAOs, `@Fts4(contentEntity = AnimalEntity::class)` queries (`<50ms`), transactional 30-day soft-delete/restore (`deletion_metadata`), `form_drafts` lifecycle-flushed upsert, and WAL-checkpointed backup/restore/rollback.
   - Media compressor (`<200 KB` target, `500 KB` cap, EXIF strip) under `files/animal_photos/`.
3. **`services/` (`WorkManager` Workers):**
   - `DailyBackupWorker` (`02:00 AM` flex window, battery-not-low, `1–10` retention), `DriveUploadWorker` (`NetworkType.CONNECTED`, `drive.file`), `TrashPurgeAndMaintenanceWorker` (30-day Trash purge, 7-day `form_drafts`/`PreAction` expiry, Day-8 `is_grandfathered` ratchet).
4. **`ui/` (Jetpack Compose Material 3 + Barn Design System):**
   - Stateless `ScreenContent` + MVI `ViewModel` (`StateFlow` + `Channel` events), Barn Chrome (`60.dp` header, `56.dp` bottom nav, `280.dp` drawer, `56.dp`/`64.dp` FAB), Theme/Locale providers (`<100ms` hot-swap), and `FLAG_SECURE` / Recent Apps blur controller.

### 1.3 Room SQLite `v3.2.0` Core Schema (Multi-Tenant Isolated)
Database runs in **WAL mode** with `PRAGMA foreign_keys = ON`. Every operational table includes `farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE` with an explicit index. Timestamps are epoch milliseconds (`Long`, UTC); dates are epoch days (`Long`).

| Table | Primary Key | Key Columns & Constraints | Indexes & Foreign Keys |
| :--- | :--- | :--- | :--- |
| **`farmers`** | `farmer_id` (`TEXT`, `guest_<UUID>`) | `owner_name` (`TEXT NOT NULL`, `>=2 chars`), `farm_name` (`TEXT`), `village` (`TEXT`), `coop_name` (`TEXT`), `created_at` (`INTEGER`), `updated_at` (`INTEGER`) | Offline guest profile root. |
| **`user_preferences`** | `pref_id` (`INTEGER`, singleton `1`) | `active_farmer_id` (`TEXT NOT NULL`), `locale_code` (`TEXT DEFAULT 'gu-IN'`), `theme_mode` (`TEXT`: `'SUNLIGHT_FLAT'` \| `'NIGHT_VISION'`), `form_mode` (`TEXT`: `'QUICK'` \| `'DETAILED'`), `fab_size` (`TEXT`: `'NORMAL'` \| `'LARGE'`), `pinned_quick_actions_json` (`TEXT`, min 3), `alert_lead_days_json` (`TEXT`), `pin_hash` (`TEXT`), `pin_salt` (`TEXT`), `biometric_enabled` (`INTEGER DEFAULT 0`), `auto_lock_minutes` (`INTEGER DEFAULT 15`), `last_backgrounded_epoch_ms` (`INTEGER`), `is_locked` (`INTEGER DEFAULT 0`), `failed_pin_attempts` (`INTEGER DEFAULT 0`), `lockout_until_epoch_ms` (`INTEGER`), `backup_retention_count` (`INTEGER DEFAULT 5`, `1..10`), `drive_backup_enabled` (`INTEGER DEFAULT 0`), `onboarding_completed` (`INTEGER DEFAULT 0`) | Single-row config hydrated at cold start (`<100ms`). `biometric_enabled = 1` requires `pin_hash != NULL`. |
| **`sheds`** | `shed_id` (`TEXT` UUID) | `farmer_id` (`TEXT NOT NULL`), `name` (`TEXT NOT NULL`), `description` (`TEXT`), `sort_order` (`INTEGER DEFAULT 0`), `is_deleted` (`INTEGER DEFAULT 0`) | `FK(farmer_id) -> farmers ON DELETE CASCADE`; `UNIQUE(farmer_id, name)` where `is_deleted = 0`; `INDEX(farmer_id)`. |
| **`animals`** | `animal_id` (`TEXT` UUID) | `farmer_id` (`TEXT NOT NULL`), `tag_number` (`TEXT`, `^[A-Z0-9-]+$`, max `20`), `previous_tags_json` (`TEXT DEFAULT '[]'`), `previous_tags_search` (`TEXT NOT NULL DEFAULT ''`), `phonetic_tokens` (`TEXT NOT NULL DEFAULT ''`), `name` (`TEXT NOT NULL`, `2–50 chars`), `species` (`TEXT NOT NULL`: `'COW'` \| `'BUFFALO'`), `breed` (`TEXT NOT NULL`), `sex` (`TEXT NOT NULL`: `'FEMALE'` \| `'MALE'`), `age_estimator_mode` (`TEXT NOT NULL`: `'ACTUAL'` \| `'AGE_GROUP'` \| `'LACTATION'`), `dob_epoch_day` (`INTEGER`), `age_group` (`TEXT`), `lactation_number` (`INTEGER`), `mother_id` (`TEXT`), `father_id` (`TEXT`), `shed_id` (`TEXT`), `repro_status` (`TEXT`), `is_quarantined` (`INTEGER DEFAULT 0`), `withdrawal_end_epoch_day` (`INTEGER`), `acquisition_type` (`TEXT`: `'BORN'` \| `'PURCHASED'`), `purchase_date_epoch_day` (`INTEGER`), `is_grandfathered` (`INTEGER DEFAULT 0`), `photo_path` (`TEXT`), `status` (`TEXT`: `'ACTIVE'` \| `'ARCHIVED'` \| `'TRASHED'`), `created_at` (`INTEGER`), `updated_at` (`INTEGER`) | `FK(farmer_id) -> farmers ON DELETE CASCADE`; `FK(mother_id) -> animals ON DELETE SET NULL`; `FK(father_id) -> animals ON DELETE SET NULL`; `FK(shed_id) -> sheds ON DELETE SET NULL`. **Unique Indexes:** `UNIQUE(farmer_id, tag_number)` where `tag_number IS NOT NULL`; partial `UNIQUE(farmer_id, name)` where `status = 'ACTIVE'`. **Indexes:** `(farmer_id, status, species)`, `(shed_id)`, `(mother_id)`, `(father_id)`. |
| **`animals_fts`** | `rowid` (`@Fts4(contentEntity = AnimalEntity::class)`) | `animal_id`, `farmer_id`, `name`, `tag_number`, `previous_tags_search`, `breed`, `phonetic_tokens` | Room `@Fts4` synced natively to `animals` (`minSdk = 26` / `16 KB` safe, zero custom `.so`). |
| **`deletion_metadata`** | `deletion_id` (`TEXT` UUID) | `farmer_id` (`TEXT NOT NULL`), `entity_type` (`TEXT`: `'ANIMAL'` \| `'SHED'`), `entity_id` (`TEXT NOT NULL`), `parent_entity_id` (`TEXT`), `deleted_at` (`INTEGER NOT NULL`), `purge_after` (`INTEGER NOT NULL`, `deleted_at + 30d`), `cascade_payload_json` (`TEXT NOT NULL`), `restored_at` (`INTEGER`) | `FK(farmer_id) -> farmers ON DELETE CASCADE`; `INDEX(farmer_id, purge_after)`. |
| **`form_drafts`** | `draft_id` (`TEXT` UUID) | `farmer_id` (`TEXT NOT NULL`), `form_type` (`TEXT NOT NULL`), `target_entity_id` (`TEXT NOT NULL DEFAULT 'NEW'`), `payload_json` (`TEXT NOT NULL`), `updated_at` (`INTEGER NOT NULL`), `expires_at` (`INTEGER NOT NULL`, `updated_at + 7d`) | `FK(farmer_id) -> farmers ON DELETE CASCADE`; `UNIQUE(farmer_id, form_type, target_entity_id)`. |
| **`backup_records`** | `backup_id` (`TEXT` UUID) | `farmer_id` (`TEXT NOT NULL`), `backup_type` (`TEXT`: `'MANUAL'` \| `'SCHEDULED'` \| `'PRE_ACTION'` \| `'DRIVE'`), `file_path` (`TEXT NOT NULL`), `schema_version` (`TEXT NOT NULL`, `'3.2.0'`), `checksum_sha256` (`TEXT NOT NULL`), `created_at` (`INTEGER NOT NULL`), `expires_at` (`INTEGER`) | `FK(farmer_id) -> farmers ON DELETE CASCADE`; `INDEX(farmer_id, backup_type, created_at)`. |
| **`farm_activities`** | `activity_id` (`TEXT` UUID) | `farmer_id` (`TEXT NOT NULL`), `animal_id` (`TEXT`), `activity_type` (`TEXT NOT NULL`), `summary_key` (`TEXT NOT NULL`), `summary_args_json` (`TEXT`), `occurred_at` (`INTEGER NOT NULL`) | `FK(farmer_id) -> farmers ON DELETE CASCADE`; `FK(animal_id) -> animals ON DELETE SET NULL`; `INDEX(farmer_id, occurred_at DESC)`. |

---

## Section 2: Barn Chrome, Themes, Localization, Onboarding, Security & Backup Contracts

### 2.1 Barn Navigation Chrome
All chrome components enforce `>= 60.dp` touch targets on interactive controls, `0.dp` shadow/elevation, and zero-jank layout stability for Indic scripts.

| Component | Dimensions & Placement | Visual & Interaction Contract |
| :--- | :--- | :--- |
| **Top Header Bar** | Fixed `minHeight = 60.dp`; `60.dp × 60.dp` hit boxes with `16.dp` horizontal buffers | **Sunlight:** `#FFFFFF` surface + `1.dp` bottom border (`#CBD5E1`/`#111827`). **Night Vision:** `#000000` surface + `1.dp #7F1D1D` bottom border. **Left:** Hamburger Drawer trigger (top-level tabs) or Back button (detail/form screens). **Center:** Non-truncating screen title (`maxLines >= 2`, concise route labels with `+30%` width budget). **Right (max `2` slots):** `Search` + `Bell / Overflow` (Sync/Offline badge and Settings shortcut live in Drawer/Overflow to prevent `360.dp` crowding). **Hard Rule:** Language toggle is strictly isolated from the Top Header Bar. |
| **Bottom Navigation Bar** | Fixed `56.dp` height, zero tab-switch animation | **`4` MVP Tabs:** `Home`, `Animals`, `Breeding & Health` (read-only Slice 1 summary/stub), `Settings` — driven by `List<BottomNavDestination>` with `Modifier.weight(1f)` so Tab 5 slots into V2 without scaffold refactoring. `10ms` haptic feedback on tap. Enforces `16.dp` vertical clearance below any visible FAB. |
| **Hamburger Drawer** | `280.dp` width, collapsible modal sheet | **Sticky Header:** Active Farm Profile (`owner_name`, `farm_name`/`village`, `guest_<UUID>` + Sync/Offline badge). **MVP Routes:** Dashboard, Animals, Archived / 30-Day Trash, Breeding (read-only stub), Health (read-only stub), EVP Guide (static reference stub), Settings, Backup & Restore, Help / About. **Sticky Footer:** `schema_v3.2.0` + app version. |
| **Context-Aware FAB** | `56.dp` (`NORMAL`) or `64.dp` (`LARGE`), bottom-end thumb zone (`16.dp` above Bottom Nav) | **Single Tap:** Primary action for active route. **Long Press (`1s` hold, `50ms` haptic):** Opens customizable Quick Actions grid (`>= 3` pinned actions required). **Visibility:** Strictly hidden on all input forms and Settings screens. |

### 2.2 Barn Themes & Indic Localization (`<100ms` Hot-Swap)
Theme and locale changes update an in-memory `StateFlow<UserPreferences>` backed by `user_preferences` and propagate via `CompositionLocalProvider` in `<100ms` without recreating the `Activity`.

1. **7:1 Sunlight Flat Theme (`SUNLIGHT_FLAT`):**
   - Canvas: `#FFFFFF` · Cards/Surfaces: `#F8FAFC` · Borders: `1.dp` hairline dividers (`#CBD5E1`), `2.dp` structural/card/badge borders (`#111827`) · Elevation: `0.dp` everywhere (never `px`).
   - **Strict "No Light Gray" Text Rule:** Primary text `#111827`, secondary text `#374151`. All tags, dosages, and safety lock badges meet WCAG AAA `>= 7:1` contrast.
2. **4:00 AM Night Vision Dark Theme (`NIGHT_VISION`):**
   - Canvas: `#000000` · Cards/Surfaces: `#1A0505` · Borders: `1.dp–2.dp` solid `#7F1D1D` · Elevation: `0.dp`.
   - Primary text/icons: `#FCA5A5` (`>= 7:1` contrast on `#1A0505` and `#000000`) · Primary FAB/action accent: `#F59E0B` amber · **Zero blue or pure-white light.**
   - **Red-Tint Media Filter:** All animal photos and thumbnails render through a dark-red `ColorFilter` matrix in Night Vision mode.
3. **Indic Localization & Typography:**
   - **Fallback Cascade:** `gu-IN` (default) → `hi-IN` → `en-IN`. Whenever an English fallback string is rendered in a `gu-IN` or `hi-IN` session, append an inline `"EN"` chip (`2.dp` bordered badge) immediately after the fallback text without clipping.
   - **Font Stack:** `Inter` + `Noto Sans Gujarati` + `Noto Sans Devanagari` + tabular `Roboto Mono`.
   - **Layout & Formatting Guardrails:** LTR locked (`LayoutDirection.Ltr`), `1.45x–1.6x` line-height, `+30%` horizontal label width buffer, `DD/MM/YYYY` dates, `Long` paise currency formatted with Indian lakhs/crores grouping (`₹1,50,000`, `0` and negative-safe), metric units (`L`, `kg`), and colloquial Desi barn dictionary (`વેતર`, `વિયાણ`, `ગાભણ`, `વસૂકેલ`, `બીજદાન`).

### 2.3 Onboarding, Offline Guest Identity & App Lock
1. **3-Step Golden Path Onboarding:**
   - **Step 1 (Language):** `>= 60.dp` cards for `gu-IN`, `hi-IN`, `en-IN`; selection hot-swaps UI immediately.
   - **Step 2 (Farm Identity):** Mandatory `Owner Name` (`>= 2` trimmed chars) + optional `Farm Name`, `Village`, `Co-op Name`.
   - **Step 3 (Launchpad):** Choose `Add First Animal`, `Restore Backup`, or `4-Step Spotlight Tutorial`.
   - Atomically writes `farmers` (`farmer_id = "guest_<UUID>"`) and `user_preferences` (`active_farmer_id`, `onboarding_completed = 1`).
2. **App Lock & Destructive Confirmation Contracts:**
   - **PIN + Biometric:** Optional 4-digit PIN (salted PBKDF2/SHA-256 `pin_hash` + `pin_salt`). **Prerequisite:** `BiometricPrompt` (`BIOMETRIC_STRONG | BIOMETRIC_WEAK`) can only be enabled after a 4-digit PIN is configured.
   - **Persisted Auto-Lock & Lockout:** `last_backgrounded_epoch_ms` and `is_locked` persist in `user_preferences` so process death/reboot cannot bypass the `15`-minute timeout. `5` consecutive failed PIN attempts trigger a `30s` `lockout_until_epoch_ms` enforced uniformly across **both** PIN and Biometric unlock paths.
   - **Recent Apps Privacy Blur:** When App Lock is enabled, apply `FLAG_SECURE` / `setRecentsScreenshotEnabled(false)` on backgrounding.
   - **Graduated Destructive Guards:** Soft-delete to Trash requires single confirmation; permanent purge, restore-overwrite, or factory reset requires typing `"DELETE"` or the animal's exact `tag_number`.

### 2.4 Backup, Restore, Rollback & Core MVP Settings
1. **Backup Channels & Retention:**
   - **WAL-Safe Snapshot:** Execute `PRAGMA wal_checkpoint(TRUNCATE)` (or `VACUUM INTO`) before any backup or pre-migration snapshot.
   - **Manual Export/Restore:** JSON/CSV/ZIP bundle (database + compressed `animal_photos/`) via SAF / `Documents/DairySathi/Backups/`. Restore verifies `checksum_sha256` and `schema_version`, closes `DairySathiDatabase`, atomically swaps `.db` + `animal_photos/`, and deletes stale `-wal`/`-shm` sidecars before reopening.
   - **Automated Daily Backup:** `DailyBackupWorker` (`PeriodicWorkRequest`, `02:00 AM` flex window, battery-not-low), retaining `1–10` local backups (`backup_retention_count`, default `5`).
   - **Mandatory `PreAction` Snapshots:** Retained for `7` days (`expires_at = created_at + 7d`) before restore, bulk delete, or Room migration.
   - **Decoupled Google Drive (`drive.file`):** `DailyBackupWorker` / manual backup enqueues a separate `NetworkType.CONNECTED` `OneTimeWorkRequest` (`DriveUploadWorker`) so offline local backups never block.
2. **Core MVP Settings Screen:**
   - Farmer Profile (`owner_name`, `farm_name`, `village`, `coop_name`), Sheds/Groups CRUD (soft-delete **blocked** if active animals assigned), Display/Theme (`SUNLIGHT_FLAT` ↔ `NIGHT_VISION`, `gu-IN`/`hi-IN`/`en-IN`, FAB `56.dp`/`64.dp`), Alert Lead Times, Form Mode (`QUICK`/`DETAILED`) + Quick Actions (`>= 3` pinned), Security & Backup controls.

---

## Section 3: Animal Master Registry, Search, Drafts, Soft-Delete, Profile & MVP Home Widgets

### 3.1 Animal Master Intake: Quick (`6`-Field) vs. Detailed (`9`-Section) Modes
Farmers can toggle between **Quick Mode** (default) and **Detailed Mode** without losing entered values:
1. **Quick Mode (`6` Core Fields):** `name` (`2–50 chars`, active-unique per farmer), `tag_number` (optional, `^[A-Z0-9-]+$`, max `20 chars`, `ON_BLUR` duplicate check), `species` (`COW` 280d / `BUFFALO` 310d, immutable after creation), `breed` (species-filtered), `sex` (`FEMALE` / `MALE`), `age_estimator_mode` (`ACTUAL` DOB, `AGE_GROUP`, or `LACTATION`).
2. **Detailed Mode (`9` Sections):** (1) Identity & Tag + Photo, (2) Species & Breed + Sex, (3) Age & Lactation, (4) Lineage (`mother_id`, `father_id`), (5) Shed/Group (`shed_id`), (6) Acquisition (`BORN` / `PURCHASED`, `purchase_date_epoch_day`), (7) Reproductive Baseline (`repro_status` — forced `null` & hidden for `MALE`), (8) Health & Safety (`is_quarantined`, `withdrawal_end_epoch_day`), (9) Notes.

### 3.2 Identity, Lineage, Grace Period & Photo Compression Rules
- **Canonical Label:** `Name (Tag)` when `tag_number` is present, else `Name`.
- **Tag Immutability & Duplicate UX:** `tag_number` is immutable after creation; changing an ear tag uses **Replace Tag** (appends old tag to `previous_tags_json` and space-delimited `previous_tags_search`, updates `phonetic_tokens`). `ON_BLUR` duplicate checks distinguish `ACTIVE` vs. `ARCHIVED` vs. `TRASHED` (offering one-tap `"Restore from Trash"` if trashed).
- **Species, Dehorning & Grace Period:**
  - `COW` (`280d` std / `250d` min) & `BUFFALO` (`310d` std / `270d` min).
  - `<30d` cattle-only dehorning: when `dob_epoch_day == null` (`AGE_GROUP` or `LACTATION`), eligibility is `UNKNOWN / REQUIRES_DOB` and blocked unless exact `<30d` DOB is proven.
  - **7-Day Purchased Grace Ratchet:** `domain/` computes `isGrandfathered = storedFlag || (currentEpochDay >= purchaseDateEpochDay + 7)` at read-time; `TrashPurgeAndMaintenanceWorker` persists `is_grandfathered = 1` as a one-way ratchet.
- **Local Photo Compression:** EXIF-stripped (GPS/camera metadata removed), resized, and compressed to `< 200 KB` target (`500 KB` hard cap) under `files/animal_photos/<animal_id>.jpg`.

### 3.3 `<50ms` Offline Phonetic & Fuzzy Search
- **Trigger:** `300ms` debounce for queries `>= 2` characters.
- **Bounded Pipeline (`<50ms` budget on `1,500+` animals):**
  1. **Room `@Fts4` Match:** Queries `animals_fts` (`contentEntity = AnimalEntity::class`) across `name`, `tag_number`, `previous_tags_search`, `breed`, and `phonetic_tokens`, joined/filtered by `farmer_id` and `status != 'TRASHED'`.
  2. **Latin → Gujarati/Devanagari Phonetic Transliteration:** Pure Kotlin transliterator converts Romanized queries into phonetic skeletons for both `animals_fts` indexing and query expansion.
  3. **Bounded Levenshtein (`1–2`) Fallback:** Only runs if FTS returns `< 5` hits, restricted to `<= 200` pre-filtered phonetic/prefix candidates (`maxDistance = 1` for `2–4 chars`, `2` for `>= 5 chars`).

### 3.4 `30s` Form Draft Auto-Save & `30`-Day Recursive Soft-Delete Trash
- **Form Drafts (`form_drafts`):** Keyed uniquely by `(farmer_id, form_type, target_entity_id)` (`'NEW'` for new records). Auto-saves every `30s` and on `1,000ms` debounce, plus an immediate `ON_STOP` / `onCleared()` flush via app-scoped `NonCancellable` coroutine so rapid Back/process death never drops input. `7-day` retention.
- **30-Day Recursive Soft-Delete (`deletion_metadata`):**
  - `sheds` soft-delete is **blocked** while active animals remain assigned.
  - Animal soft-delete runs in a Room `@Transaction`: sets `status = 'TRASHED'`, writes `deletion_metadata` (`purge_after = deleted_at + 30d`).
  - **Restore** pre-checks `ACTIVE` `name` collisions and prompts rename before committing `@Transaction`.
  - **30-Day Permanent Purge:** Uses `ForeignKey.SET_NULL` on `animals(mother_id, father_id, shed_id)` and `farm_activities(animal_id)` so permanent purge never violates `PRAGMA foreign_keys = ON`.

### 3.5 Animal Master List & 7-Card Individual Profile
- **Master List:** Tabs (`All Active`, `Milking`, `Dry / Pregnant`, `Calves / Young`, `Archived`), filter chips (`Cow`/`Buffalo`, Shed, `Quarantined`, `Withdrawal`), priority sort (`Red -> Orange -> Yellow`, then `Name`).
- **7-Card Profile:** (1) Identity & Hero (`Name (Tag)`, red-tinted photo in Night Vision, active lock banners), (2) Age & Acquisition (`DD/MM/YYYY`, 7-day grace), (3) Lineage (`Mother`/`Father` links), (4) Shed/Group, (5) Reproductive Status (hidden/blocked for `Sex.MALE`), (6) Health & Safety Locks (Quarantine, Withdrawal `દવા પ્રતિબંધ અવધિ`, `<30d` Dehorning badge), (7) Tag History (`previous_tags_json`) & Activity Timeline. `ARCHIVED` animals are strictly read-only.

### 3.6 4 MVP Home Dashboard Widgets
1. **Herd Demographic Census:** Active counts by `Cow` vs. `Buffalo`, `Female` vs. `Male`, and `Calves` (`<30d` cattle dehorning-eligible count).
2. **Reproductive & Fertility Matrix:** Counts across `In Heat (વેતર)`, `AI / Bred (બીજદાન)`, `Pregnant (ગાભણ)`, `Dry (વસૂકેલ)`, `Milking` (strictly excluding `MALE`).
3. **Top-Priority Ranked Alerts Carousel:** Horizontal cards sorted deterministically at read-time by `(severityRank ASC [Red=0, Orange=1, Yellow=2], dueOrExpiryEpochDay ASC, animalName ASC, animalId ASC)`.
4. **Chronological Recent Farm Activities Feed:** Reverse-chronological `farm_activities` (`occurred_at DESC`, `DD/MM/YYYY`), tap-to-open profile.

### 3.7 Testing Seams (External Behavior Only)
- `domain/` JUnit: tag/name validation, species lock (`280d`/`250d`, `310d`/`270d`), `<30d` dehorning `UNKNOWN / REQUIRES_DOB` guard, read-time `isGrandfathered` ratchet, `Sex.MALE` `repro_status == null`, Quarantine/Withdrawal locks, deterministic Alert comparator, phonetic + bounded Levenshtein (`1–2`), PIN/Biometric lockout, `Long` paise `₹1,50,000` & `DD/MM/YYYY` formatters.
- `data/` Room & `services/` WorkManager: WAL mode, `farmer_id`-scoped unique partial indexes, `@Fts4` `<50ms` benchmark on `1,500` synthetic rows, `form_drafts` `ON_STOP` flush & `7-day` expiry, `30`-day Trash restore collision & purge with `SET_NULL`, `PRAGMA wal_checkpoint(TRUNCATE)` backup/restore checksum & sidecar cleanup.
- `ui/` Compose: `>= 60.dp` touch targets, `7:1` Sunlight (`2.dp` borders, `0.dp` shadow) & Night Vision (`#FCA5A5` / `#F59E0B`), header max `2` right slots + language-toggle isolation, inline `"EN"` chip, `16.dp` FAB clearance, and Male/Archived profile locks.
