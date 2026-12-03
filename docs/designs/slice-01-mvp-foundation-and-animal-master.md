# Slice 1 Design Spec: MVP Foundation, Barn Chrome, Security & Animal Master Registry

**Package:** `com.vghost.dairysathiapp`
**Runtime:** Native Android (Kotlin, Jetpack Compose, Material 3, Room SQLite WAL mode, WorkManager) · `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26` · ₹0 offline-first budget
**Schema Target:** `schema_v3.2.0`

---

## Section 1: Scope, Architecture Boundaries & Room SQLite `v3.2.0` Core Tables

### 1.1 Slice 1 Scope & Out-of-Scope Boundaries
Slice 1 establishes the offline-first application shell and Animal Master Registry:
- **In Scope:**
  1. App skeleton & Barn Navigation Chrome (`60dp` Top Header, `56dp` 4-tab Bottom Nav expandable to 5 in V2, `280dp` Hamburger Drawer, context-aware `56dp`/`64dp` FAB with `1s` long-press Quick Actions grid).
  2. `<100ms` hot-swappable themes (**7:1 Sunlight Flat** & **4:00 AM Night Vision Dark**) and Indic localization cascade (`gu-IN` → `hi-IN` → `en-IN` with `"EN"` badge).
  3. 3-step Golden Path Onboarding initializing offline `guest_<UUID>` identity, optional 4-digit PIN + `BiometricPrompt` App Lock (`15m` timeout, `30s` failed-attempt lockout, Recent Apps blur), manual/scheduled `WorkManager` (`02:00 AM`) + `PreAction` 7-day + optional Google Drive (`drive.file`) backups, and Core MVP Settings.
  4. Animal Master Registry (`animals` + FTS4/FTS5 offline search `<50ms` with phonetic transliteration + Levenshtein `1–2` fuzzy match), Quick (`6`-field) vs. Detailed (`9`-section) entry, 7-day purchased grace period (`is_grandfathered`), `<200 KB` (`500 KB` cap) EXIF-stripped photo compression, 30-day recursive soft-delete Trash (`deletion_metadata`), `form_drafts` auto-save (`30s` / `1,000ms` debounce, `7-day` retention), 7-card Individual Profile (with Male exclusions & read-only Archived state), and 4 MVP Home Widgets (Herd Census, Reproductive Matrix, Ranked Alerts Carousel `Red -> Orange -> Yellow`, Recent Farm Activities Feed).
- **Out of Scope (Deferred to Later Slices / V2):**
  - Daily milk yield logging & cooperative fat/SNF payout ledgers (Slice 2+).
  - Full AI/heat/calving event logging workflows and veterinary treatment/EVP schedules (Slice 2+; Slice 1 only displays read-only profile cards, census/matrix counts, and Male/Quarantine/Withdrawal lock states where applicable).
  - 5th Bottom Nav tab and cloud multi-device sync beyond `drive.file` backup export/restore.

### 1.2 Layer & Module Boundaries (Testing Seams)
All Slice 1 logic sits behind three clean seams inside `com.vghost.dairysathiapp`:
1. **`domain/` (Pure Deterministic Kotlin — Zero Android/Room Dependencies):**
   - Animal identity & tag validation (`^[A-Z0-9-]+$`, max `20 chars`), active-unique vernacular name checks (`2–50 chars`), `Name (Tag)` formatting.
   - Species lock & breed filtering (`Cow` `280d`/`250d`, `Buffalo` `310d`/`270d`), 3 age estimators (`actual`, `age_group_estimate`, `lactation_estimate`), 7-day purchased grace calculation (`is_grandfathered`).
   - Hard biological/safety lock evaluators (Male exclusion, Quarantine lock, Active Withdrawal lock) and Alert Priority comparator (`Red -> Orange -> Yellow`).
   - Latin-to-Gujarati/Devanagari phonetic transliterator + Levenshtein (`1–2`) fuzzy scorer.
   - Indian locale formatters (`₹1,50,000`, `DD/MM/YYYY`, `L`, `kg`) and PIN hash/lockout state machine.
2. **`data/` (Room SQLite WAL Mode + Local File/WorkManager/Drive Adapters):**
   - `DairySathiDatabase` (`version = 3` / `schema_v3.2.0`, `JournalMode.WRITE_AHEAD_LOGGING`), DAOs, FTS virtual table queries (`<50ms`), transactional recursive soft-delete (`deletion_metadata`), and `PreAction` backup hooks.
   - Media compressor (`<200 KB` target, `500 KB` cap, EXIF strip) and `WorkManager` `02:00 AM` rolling backup worker (`1–10` retention) under `Documents/DairySathi/Backups/`.
3. **`ui/` (Jetpack Compose Material 3 + Barn Design System):**
   - Stateless `ScreenContent` + MVI `ViewModel` (`StateFlow` + `Channel` events), Barn Chrome (`60dp` header, `56dp` bottom nav, `280dp` drawer, `56dp`/`64dp` FAB), Theme/Locale providers (`<100ms` hot-swap), and `FLAG_SECURE` / Recent Apps blur controller.

### 1.3 Room SQLite `v3.2.0` Core Schema (Slice 1)
Database runs in **WAL mode** with foreign keys enabled (`PRAGMA foreign_keys = ON`). All timestamps are stored as epoch milliseconds (`Long`, UTC) and formatted to `DD/MM/YYYY` in `domain/`/`ui/`; all soft-deleted records remain queryable in Trash for `30` days before purge.

| Table | Primary Key | Key Columns & Constraints | Indexes / Notes |
| :--- | :--- | :--- | :--- |
| **`farmers`** | `farmer_id` (`TEXT`, `guest_<UUID>`) | `owner_name` (`TEXT NOT NULL`, `>=2 chars`), `farm_name` (`TEXT`), `village` (`TEXT`), `coop_name` (`TEXT`), `created_at` (`INTEGER`), `updated_at` (`INTEGER`) | Single active offline profile row for MVP; supports future multi-farm export. |
| **`user_preferences`** | `pref_id` (`INTEGER`, singleton `1`) | `locale_code` (`TEXT DEFAULT 'gu-IN'`), `theme_mode` (`TEXT`: `'SUNLIGHT_FLAT'` \| `'NIGHT_VISION'`), `form_mode` (`TEXT`: `'QUICK'` \| `'DETAILED'`), `fab_size` (`TEXT`: `'NORMAL'` \| `'LARGE'`), `pinned_quick_actions_json` (`TEXT`, min 3), `alert_lead_days_json` (`TEXT`), `pin_hash` (`TEXT`), `pin_salt` (`TEXT`), `biometric_enabled` (`INTEGER DEFAULT 0`), `auto_lock_minutes` (`INTEGER DEFAULT 15`), `failed_pin_attempts` (`INTEGER DEFAULT 0`), `lockout_until_epoch_ms` (`INTEGER`), `backup_retention_count` (`INTEGER DEFAULT 5`, `1..10`), `drive_backup_enabled` (`INTEGER DEFAULT 0`), `onboarding_completed` (`INTEGER DEFAULT 0`) | Single-row config table read at cold start for `<100ms` theme/locale hydration. |
| **`sheds`** | `shed_id` (`TEXT` UUID) | `name` (`TEXT NOT NULL UNIQUE`), `description` (`TEXT`), `sort_order` (`INTEGER DEFAULT 0`), `is_deleted` (`INTEGER DEFAULT 0`) | Supports Barn Settings Sheds/Groups management and animal grouping. |
| **`animals`** | `animal_id` (`TEXT` UUID) | `tag_number` (`TEXT`, nullable, `^[A-Z0-9-]+$`, max `20`), `previous_tags_json` (`TEXT DEFAULT '[]'`), `name` (`TEXT NOT NULL`, `2–50 chars`), `species` (`TEXT NOT NULL`: `'COW'` \| `'BUFFALO'`, immutable), `breed` (`TEXT NOT NULL`), `sex` (`TEXT NOT NULL`: `'FEMALE'` \| `'MALE'`), `age_estimator_mode` (`TEXT NOT NULL`: `'ACTUAL'` \| `'AGE_GROUP'` \| `'LACTATION'`), `dob_epoch_day` (`INTEGER`), `age_group` (`TEXT`), `lactation_number` (`INTEGER`), `mother_id` (`TEXT` FK → `animals`), `father_id` (`TEXT` FK → `animals`), `shed_id` (`TEXT` FK → `sheds`), `repro_status` (`TEXT`), `is_quarantined` (`INTEGER DEFAULT 0`), `withdrawal_end_epoch_day` (`INTEGER`), `acquisition_type` (`TEXT`: `'BORN'` \| `'PURCHASED'`), `purchase_date_epoch_day` (`INTEGER`), `is_grandfathered` (`INTEGER DEFAULT 0`), `photo_path` (`TEXT`), `status` (`TEXT`: `'ACTIVE'` \| `'ARCHIVED'` \| `'TRASHED'`), `created_at` (`INTEGER`), `updated_at` (`INTEGER`) | **Unique Indexes:** `UNIQUE(tag_number)` where `tag_number IS NOT NULL` (globally unique across active, archived, and trashed); partial `UNIQUE(name)` where `status = 'ACTIVE'` (active-unique vernacular name). **Indexes:** `(status, species)`, `(shed_id)`, `(mother_id)`, `(father_id)`. |
| **`animals_fts`** | `rowid` (FTS4/FTS5 content-synced to `animals`) | `animal_id`, `name`, `tag_number`, `previous_tags_json`, `breed`, `phonetic_tokens` | Pre-computed Latin/Gujarati/Devanagari phonetic tokens updated on insert/update for `<50ms` offline search. |
| **`deletion_metadata`** | `deletion_id` (`TEXT` UUID) | `entity_type` (`TEXT`: `'ANIMAL'` \| `'SHED'`), `entity_id` (`TEXT NOT NULL`), `parent_entity_id` (`TEXT`), `deleted_at` (`INTEGER NOT NULL`), `purge_after` (`INTEGER NOT NULL`, `deleted_at + 30d`), `cascade_payload_json` (`TEXT NOT NULL`), `restored_at` (`INTEGER`) | Enables recursive 30-day Trash recovery and automatic WorkManager purge after 30 days. |
| **`form_drafts`** | `draft_id` (`TEXT` UUID) | `form_type` (`TEXT NOT NULL`), `target_entity_id` (`TEXT`), `payload_json` (`TEXT NOT NULL`), `updated_at` (`INTEGER NOT NULL`), `expires_at` (`INTEGER NOT NULL`, `updated_at + 7d`) | Auto-saved every `30s` / `1,000ms` debounce; `7-day` retention. |
| **`backup_records`** | `backup_id` (`TEXT` UUID) | `backup_type` (`TEXT`: `'MANUAL'` \| `'SCHEDULED'` \| `'PRE_ACTION'` \| `'DRIVE'`), `file_path` (`TEXT NOT NULL`), `schema_version` (`TEXT NOT NULL`, `'3.2.0'`), `checksum_sha256` (`TEXT NOT NULL`), `created_at` (`INTEGER NOT NULL`), `expires_at` (`INTEGER`) | Tracks `02:00 AM` rolling backups (`1–10`), `7-day` `PreAction` snapshots, and migration rollback guards. |
| **`farm_activities`** | `activity_id` (`TEXT` UUID) | `animal_id` (`TEXT` FK → `animals`), `activity_type` (`TEXT NOT NULL`), `summary_key` (`TEXT NOT NULL`), `summary_args_json` (`TEXT`), `occurred_at` (`INTEGER NOT NULL`) | Feeds the MVP Chronological Recent Farm Activities Feed widget; index on `occurred_at DESC`. |

---

## Section 2: Barn Chrome, Themes, Localization, Onboarding, Security & Backup Contracts

### 2.1 Barn Navigation Chrome
All chrome components enforce `>= 60.dp` touch targets on interactive controls, `0.dp` shadow/elevation, and zero-jank layout stability for Indic scripts.

| Component | Dimensions & Placement | Visual & Interaction Contract |
| :--- | :--- | :--- |
| **Top Header Bar** | Fixed `60.dp` height; `60.dp × 60.dp` hit boxes with `16.dp` horizontal buffers | **Sunlight:** `#FFFFFF` surface + `1px` bottom border (`#CBD5E1`/`#111827`). **Night Vision:** `#000000` surface + `1px #7F1D1D` bottom border. **Left:** Hamburger Drawer trigger (top-level tabs) or Back button (detail/form screens). **Center:** Non-truncating screen title (`maxLines >= 2`, scaled/wrapped cleanly). **Right:** Offline/Sync status badge, Search trigger, Notification Bell (alert count badge), Settings/Overflow trigger. **Hard Rule:** Language toggle is strictly isolated from the Top Header Bar (lives only in Onboarding and Settings). |
| **Bottom Navigation Bar** | Fixed `56.dp` height, zero tab-switch animation | **`4` MVP Tabs:** `Home`, `Animals`, `Breeding & Health`, `Settings` (slot/scaffold structured to expand to `5` tabs in V2 without route refactoring). `10ms` haptic feedback (`HapticFeedbackType` / `VibrationEffect`) on tap. Enforces `16.dp` vertical clearance below any visible FAB. |
| **Hamburger Drawer** | `280.dp` width, collapsible modal sheet | **Sticky Header:** Active Farm Profile (`owner_name`, `farm_name`/`village`, `guest_<UUID>` offline indicator). **MVP Routes:** Dashboard, Animals, Archived / 30-Day Trash, Breeding, Health, EVP Guide, Settings, Backup & Restore, Help / About. **Sticky Footer:** `schema_v3.2.0` + app version. |
| **Context-Aware FAB** | `56.dp` (`NORMAL`) or `64.dp` (`LARGE`), bottom-end thumb zone (`16.dp` above Bottom Nav) | **Single Tap:** Triggers primary action for active route (e.g., Add Animal on Animals/Home). **Long Press (`1s` hold, `50ms` haptic):** Opens customizable Quick Actions grid (`>= 3` pinned actions required). **Visibility:** Strictly hidden on all input forms and Settings screens. |

### 2.2 Barn Themes & Indic Localization (`<100ms` Hot-Swap)
Theme and locale changes update an in-memory `StateFlow<UserPreferences>` backed by `user_preferences` and propagate via `CompositionLocalProvider` in `<100ms` without recreating the `Activity`.

1. **7:1 Sunlight Flat Theme (`SUNLIGHT_FLAT`):**
   - Canvas: `#FFFFFF` · Cards/Surfaces: `#F8FAFC` · Borders: `1px–2px` solid `#111827` (primary/badges) or `#CBD5E1` (dividers) · Elevation: `0.dp` everywhere.
   - **Strict "No Light Gray" Text Rule:** Primary text `#111827`, secondary text `#374151`. All tags, dosages, and safety lock badges must meet WCAG AAA `>= 7:1` contrast.
2. **4:00 AM Night Vision Dark Theme (`NIGHT_VISION`):**
   - Canvas: `#000000` · Cards/Surfaces: `#1A0505` · Borders: `1px–2px` solid `#7F1D1D` · Elevation: `0.dp`.
   - Primary text/icons: `#EF4444` · Primary FAB/action accent: `#F59E0B` amber · **Zero blue or pure-white light.**
   - **Red-Tint Media Filter:** All animal photos and thumbnails render through a dark-red `ColorFilter` matrix in Night Vision mode to preserve scotopic vision.
3. **Indic Localization & Typography:**
   - **Fallback Cascade:** `gu-IN` (default) → `hi-IN` → `en-IN`. Whenever an English fallback string is rendered in a `gu-IN` or `hi-IN` session, append a compact `"EN"` badge (`7:1` bordered chip) so missing translations are transparent.
   - **Font Stack:** `Inter` (Latin) + `Noto Sans Gujarati` + `Noto Sans Devanagari` + tabular `Roboto Mono` (numbers, tags, dates, currency).
   - **Layout Guardrails:** LTR locked (`LayoutDirection.Ltr` even if system locale changes), `1.45x–1.6x` line-height, `+30%` horizontal label width buffer, `DD/MM/YYYY` dates, Indian lakhs/crores grouping (`₹1,50,000`), metric units (`L`, `kg`), and colloquial Desi barn dictionary (`વેતર`, `વિયાણ`, `ગાભણ`, `વસૂકેલ`, `બીજદાન`).

### 2.3 Onboarding, Offline Guest Identity & App Lock
1. **3-Step Golden Path Onboarding:**
   - **Step 1 (Language):** Large `>= 60.dp` cards for Gujarati (`gu-IN`), Hindi (`hi-IN`), English (`en-IN`); selection hot-swaps UI immediately.
   - **Step 2 (Farm Identity):** Mandatory `Owner Name` (`>= 2` trimmed characters) + optional `Farm Name`, `Village`, and `Co-op Name`.
   - **Step 3 (Launchpad):** Choose `Add First Animal`, `Restore Backup`, or `4-Step Spotlight Tutorial` (overlay highlighting Home Census, FAB + Quick Actions, Search, and Settings/Theme).
   - Completing Step 2/3 atomically writes `farmers` (`farmer_id = "guest_<UUID>"`) and `user_preferences` (`onboarding_completed = 1`) in Room SQLite.
2. **App Lock & Destructive Confirmation Contracts:**
   - **PIN + Biometric:** Optional 4-digit PIN stored as salted PBKDF2/SHA-256 hash (`pin_hash`, `pin_salt` in `user_preferences`) paired with Android `BiometricPrompt` (`BIOMETRIC_STRONG | BIOMETRIC_WEAK`).
   - **Auto-Lock & Brute-Force Guard:** Locks app after `15` minutes in background (`ProcessLifecycleOwner` timestamp check). `5` consecutive failed PIN attempts trigger a `30s` lockout (`lockout_until_epoch_ms`) persisted in Room so app restart cannot bypass it.
   - **Recent Apps Privacy Blur:** When App Lock is enabled, apply `WindowManager.LayoutParams.FLAG_SECURE` / `setRecentsScreenshotEnabled(false)` on backgrounding to prevent thumbnail leakage.
   - **Graduated Destructive Guards:** Soft-delete to Trash requires single confirmation; permanent purge, restore-overwrite, or factory reset requires typing `"DELETE"` or the animal's exact `tag_number`.

### 2.4 Backup, Restore, Rollback & Core MVP Settings
1. **Backup Channels & Retention:**
   - **Manual Local Export/Restore:** Exports/imports JSON, CSV, or ZIP bundle (database snapshot + compressed animal photos) via SAF / `Documents/DairySathi/Backups/`.
   - **Automated Daily Backup:** `WorkManager` `PeriodicWorkRequest` scheduled for `02:00 AM` local time (battery-not-low constraint), maintaining `1–10` rolling backups (`backup_retention_count`, default `5`).
   - **Mandatory `PreAction` Snapshots:** Automatically written before any restore, bulk delete, or schema migration, retained for `7` days (`expires_at = created_at + 7d`).
   - **Optional Google Drive Backup:** Uses strictly scoped `drive.file` permission (app-created folder/files only, opt-in via Settings).
   - **Integrity & Migration Rollback Guard:** Every backup records `schema_version = "3.2.0"` and `checksum_sha256` in `backup_records`. Pre-migration `PreAction` snapshot enables automatic rollback if a Room migration fails validation.
2. **Core MVP Settings Screen:**
   - **Farmer Profile:** Edit `owner_name` (`>= 2 chars`), `farm_name`, `village`, `coop_name`.
   - **Sheds / Groups:** CRUD for `sheds` (soft-delete guarded if active animals assigned).
   - **Display & Theme:** Toggle `SUNLIGHT_FLAT` ↔ `NIGHT_VISION`, switch `gu-IN` / `hi-IN` / `en-IN` (isolated here + onboarding), toggle FAB size (`NORMAL` `56.dp` / `LARGE` `64.dp`).
   - **Alert Lead Times:** Configure reminder lead days (`alert_lead_days_json`).
   - **Form Mode & Quick Actions:** Default `QUICK` (6-field) vs. `DETAILED` (9-section) entry mode; reorder/pin Quick Actions grid (enforcing minimum `3` pinned actions).
   - **Security & Backup:** Enable/change/disable 4-digit PIN & Biometric, trigger manual export/restore, set `1–10` rolling retention, toggle `02:00 AM` schedule and optional Google Drive (`drive.file`).

---

## Section 3: Animal Master Registry, Search, Drafts, Soft-Delete, Profile & MVP Home Widgets

### 3.1 Animal Master Intake: Quick (`6`-Field) vs. Detailed (`9`-Section) Modes
Farmers can toggle between **Quick Mode** (default in barn) and **Detailed Mode** in Settings or via an in-form switch without losing entered values.

1. **Quick Mode (`6` Core Fields):**
   - `name` (`2–50 chars`, active-unique vernacular name).
   - `tag_number` (optional, globally unique, `^[A-Z0-9-]+$`, max `20 chars`, `ON_BLUR` duplicate check).
   - `species` (`COW` 280d gestation / `BUFFALO` 310d gestation — locked after creation).
   - `breed` (strictly filtered by selected `species`).
   - `sex` (`FEMALE` / `MALE`).
   - `age_estimator_mode` (`ACTUAL` DOB, `AGE_GROUP`, or `LACTATION` estimate).
2. **Detailed Mode (`9` Sections):**
   - (1) Identity & Tag (`name`, `tag_number`, `photo_path`), (2) Species & Breed (`species`, `breed`, `sex`), (3) Age & Lactation (`ACTUAL` / `AGE_GROUP` / `LACTATION`), (4) Lineage (`mother_id`, `father_id` picker), (5) Shed / Group (`shed_id`), (6) Acquisition (`BORN` vs. `PURCHASED`, `purchase_date_epoch_day`), (7) Reproductive Baseline (`repro_status` — blocked for `MALE`), (8) Health & Safety Flags (`is_quarantined`, `withdrawal_end_epoch_day`), (9) Notes.

### 3.2 Identity, Lineage, Grace Period & Photo Compression Rules
- **Canonical Label:** Rendered as `Name (Tag)` when `tag_number` is present, or `Name` when untagged.
- **Tag Immutability & Replace Tag:** Once saved, `tag_number` cannot be inline-edited. Changing an ear tag uses **Replace Tag**, which atomically appends the old tag to `previous_tags_json`, validates the new tag (`^[A-Z0-9-]+$`, max `20`, globally unique across `ACTIVE` + `ARCHIVED` + `TRASHED`), and updates `animals_fts`.
- **Species & Gestation Rules:** `COW` (`280d` standard / `250d` min viable) and `BUFFALO` (`310d` standard / `270d` min viable); `<30d` cattle-only dehorning eligibility computed in `domain/`.
- **7-Day Purchased Grace Period:** When `acquisition_type = 'PURCHASED'`, the animal enters a 7-day grace window (`is_grandfathered = 0`). On Day 8 (`currentDate >= purchaseDate + 7 days`), `domain/` / `WorkManager` flips `is_grandfathered = 1` so baseline transition alerts settle automatically.
- **Local Photo Compression:** Captured/picked images are EXIF-stripped (removing GPS/camera metadata), resized, and JPEG/WebP-compressed to `< 200 KB` target (`500 KB` hard cap) inside app-private storage (`files/animal_photos/<animal_id>.jpg`), referenced by `photo_path` and backed up in ZIP bundles.

### 3.3 `<50ms` Offline Phonetic & Fuzzy Search
- **Trigger:** `300ms` debounce after query reaches `>= 2` characters.
- **Pipeline (`<50ms` budget):**
  1. **FTS4/FTS5 Prefix Match:** Queries `animals_fts` across `name`, `tag_number`, `previous_tags_json`, `breed`, and pre-computed `phonetic_tokens`.
  2. **Latin → Gujarati/Devanagari Phonetic Transliteration:** Pure Kotlin transliterator maps Romanized queries (e.g., `"ganga"`, `"kamadhenu"`, `"bhains"`) to Gujarati/Devanagari phonetic keys to match vernacular names.
  3. **Levenshtein (`1–2` Edit Distance) Fallback:** If FTS returns sparse results, pure Kotlin Levenshtein (`maxDistance = 1` for `2–4 chars`, `2` for `>= 5 chars`) ranks near-matches across active/archived names and tags.

### 3.4 `30s` Form Draft Auto-Save & `30`-Day Recursive Soft-Delete Trash
- **Form Drafts (`form_drafts`):**
  - Auto-saves every `30s` periodically and on `1,000ms` input debounce into `form_drafts` (`expires_at = updated_at + 7 days`).
  - Re-opening an interrupted form offers a one-tap **Resume Draft** banner; successful submission or explicit discard deletes the draft. Expired drafts (`>7 days`) are pruned by `WorkManager`.
- **30-Day Recursive Soft-Delete (`deletion_metadata`):**
  - Deleting an animal or shed wraps a Room `@Transaction`: sets `status = 'TRASHED'` (or `is_deleted = 1`), records `cascade_payload_json` (including dependent references/links) and `purge_after = deleted_at + 30 days` in `deletion_metadata`.
  - **Trash View (Drawer → Archived / 30-Day Trash):** Shows remaining days until permanent purge; **Restore** atomically reverses the cascade (checking active-name uniqueness before restoring); **Delete Forever** requires graduated `"DELETE"` or exact `tag_number` confirmation and triggers a `PreAction` backup first.

### 3.5 Animal Master List & 7-Card Individual Profile
- **Animal Master List:**
  - **Tabs:** `All Active`, `Milking`, `Dry / Pregnant`, `Calves / Young`, `Archived`.
  - **Filter Chips:** Species (`Cow` / `Buffalo`), Shed/Group, Safety Locks (`Quarantined`, `Withdrawal`).
  - **Priority Sorting:** Default sort surfaces locked/alerted animals first (`Red -> Orange -> Yellow`), then alphabetical/tag order.
- **7-Card Individual Animal Profile:**
  1. **Identity & Hero Card:** Photo (red-tinted in Night Vision), `Name (Tag)`, species/breed/sex badges, active lock banners (`Male Exclusion`, `Quarantine`, `Drug Withdrawal`).
  2. **Age & Acquisition Card:** `ACTUAL` / `AGE_GROUP` / `LACTATION` display, `DD/MM/YYYY` purchase/birth date, 7-day grace / `is_grandfathered` status.
  3. **Lineage Card:** Clickable `Mother` (`mother_id`) and `Father` (`father_id`) links + offspring count.
  4. **Shed & Group Card:** Assigned `shed_id` with quick reassign action.
  5. **Reproductive Status Card (Female Only):** Shows `વેતર` / `વિયાણ` / `ગાભણ` / `વસૂકેલ` state and expected calving (`+280d` / `+310d`). **Strictly hidden/blocked for `Sex.MALE`.**
  6. **Health & Safety Locks Card:** Quarantine toggle, active withdrawal countdown (`દવા પ્રતિબંધ અવધિ`), `<30d` cattle-only dehorning eligibility badge.
  7. **Tag History & Activity Timeline Card:** `previous_tags_json` audit trail + recent `farm_activities` for this animal.
  - **Archived Read-Only State:** When `status = 'ARCHIVED'`, all edit/action controls are disabled (read-only inspection + Restore/Export only).

### 3.6 4 MVP Home Dashboard Widgets
1. **Herd Demographic Census:** Total active headcount broken down by `Cow` vs. `Buffalo`, `Female` vs. `Male`, and `Calves` (`<30d` cattle dehorning-eligible count highlighted).
2. **Reproductive & Fertility Matrix:** Counts across `In Heat (વેતર)`, `AI / Bred (બીજદાન)`, `Pregnant (ગાભણ)`, `Dry (વસૂકેલ)`, and `Milking` (strictly excluding `MALE` animals).
3. **Top-Priority Ranked Alerts Carousel:** Horizontal swipeable cards sorted deterministically at read-time by severity **`Red -> Orange -> Yellow`** (e.g., `Red`: active withdrawal/quarantine violations; `Orange`: upcoming calving/heat windows; `Yellow`: 7-day grace ending / missing tag).
4. **Chronological Recent Farm Activities Feed:** Reverse-chronological stream from `farm_activities` (`occurred_at DESC`) with `DD/MM/YYYY` timestamps and tap-to-open animal profile.

### 3.7 Testing Decisions & Phase 2 Handoff Notes
- **Testing Seams (External Behavior Only):**
  - `domain/` JUnit tests: tag regex/uniqueness rules, species lock + `280d`/`310d` (`250d`/`270d` min) & `<30d` cattle-only dehorning, Male/Quarantine/Withdrawal locks, `Red -> Orange -> Yellow` alert comparator, phonetic transliteration + Levenshtein `1–2` matcher, PIN lockout state machine, and `DD/MM/YYYY` / `₹1,50,000` formatters.
  - `data/` Room tests: WAL mode + `v3.2.0` unique partial indexes (`tag_number`, active `name`), `<50ms` FTS search latency, `30`-day recursive soft-delete restore/purge, `form_drafts` `7`-day expiry, and `PreAction` backup checksum/rollback.
  - `ui/` Compose tests: `>= 60.dp` touch targets, `7:1` Sunlight vs. Night Vision tokens, `"EN"` fallback badge, FAB visibility/long-press Quick Actions, and Male/Archived profile lock enforcement.
- **Phase 2 Handoff Note:** During `/egm:egm-review` and `/architect`, ensure `farmer_id` is added as an indexed foreign key on every operational table (`sheds`, `animals`, `deletion_metadata`, `form_drafts`, `backup_records`, `farm_activities`) to keep multi-farm export/isolation clean.

---
*End of Section 3 (Complete Slice 1 Spec). Awaiting user approval to close Phase 1 and proceed to Phase 2.*
