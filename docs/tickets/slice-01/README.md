# Slice 1 Tracer-Bullet Tickets (`docs/tickets/slice-01/`) — ARCHIVED

> **Status:** **COMPLETED & ARCHIVED** on `master` at `f372f66` (2026-12-04).  
> **Gate Verified:** `57` unit/UI/property tests across `11` suites (`0` skipped, `0` failures, `0` errors) + `app-debug.apk` (`13.7M`).

Ordered for strict Phase 3 TDD (`RED → GREEN → REFACTOR`), ending every ticket with `adev ./gradlew testDebugUnitTest && adev ./gradlew assembleDebug`.

## Dependency DAG & Order

| ID | Title | Status | Primary Layers | Latency / Invariant Gate |
| :--- | :--- | :--- | :--- | :--- |
| **[T01](T01-domain-models-rules-and-formatters.md)** | Pure Domain Models, Biological Locks, Phonetic Matcher & Formatters | Merged (`f346d71`) | `domain/`, `test/` | Zero Android imports; `280d`/`310d`, `<30d` cattle dehorning, `Long` paise `₹1,50,000`, `DD/MM/YYYY`, `Red->Orange->Yellow` tie-breaker |
| **[T02](T02-room-schema-v3-2-0-and-fts4.md)** | Room SQLite `v3.2.0` WAL Database, `farmer_id` Isolation & `@Fts4` | Merged (`09cf1bb`) | `data/`, `test/` | WAL mode, `PRAGMA foreign_keys = ON`, scoped unique indexes, `@Fts4`, `<10ms` writes |
| **[T03](T03-barn-theme-localization-and-chrome.md)** | Barn Themes (`7:1` Sunlight / Night Vision), `<100ms` `gu-IN` Cascade & Chrome | Merged (`5e2e6a4`) | `ui/`, `test/` | `<100ms` hot-swap, `>=60.dp` targets, `2.dp` borders / `0.dp` shadow, `#FCA5A5` Night Vision, `4`-tab Bottom Nav, `60.dp` header (max 2 right slots) |
| **[T04](T04-onboarding-guest-identity-and-applock.md)** | 3-Step Onboarding (`guest_<UUID>`), PIN + `BiometricPrompt` & `FLAG_SECURE` | Merged (`cc1c2fa`) | `domain/`, `data/`, `ui/`, `test/` | Owner `>=2 chars`, PIN required before Biometric, persisted `15m` auto-lock + `30s` lockout, Recent Apps blur |
| **[T05](T05-backup-restore-and-workmanager.md)** | WAL-Checkpointed Backup/Restore, `PreAction` Snapshots & `WorkManager` | Merged (`8ec914c`) | `data/`, `services/`, `test/` | `PRAGMA wal_checkpoint(TRUNCATE)`, `checksum_sha256`, `-wal`/`-shm` cleanup, `02:00 AM` flex + decoupled `drive.file` |
| **[T06](T06-animal-form-drafts-and-photo-compression.md)** | Animal Quick/Detailed Form, Tag Replace, `form_drafts` Flush & Photo `<200KB` | Merged (`02c5904`) | `data/`, `ui/`, `test/` | `^[A-Z0-9-]+$`, `TRASHED` tag prompt, EXIF-stripped `<200KB` (`500KB` cap), `30s`/`1,000ms` + `ON_STOP` draft flush |
| **[T07](T07-offline-phonetic-search-list-and-trash.md)** | `<50ms` Offline `@Fts4` + Bounded Levenshtein Search, Master List & 30d Trash | Merged (`b4d5afa`) | `data/`, `ui/`, `test/` | `<50ms` search on 1,500 rows (`<=200` Levenshtein candidates), `300ms` debounce, 30d Trash restore name-collision check |
| **[T08](T08-animal-profile-home-widgets-and-settings.md)** | 7-Card Animal Profile, 4 MVP Home Widgets, Core Settings & Read-Only Stubs | Merged (`4d7424c`) | `ui/`, `test/` | Male/Archived locks, `isGrandfathered` read-time ratchet, `Red->Orange->Yellow` carousel, `"DELETE"`/Tag guard, Shed delete guard |
