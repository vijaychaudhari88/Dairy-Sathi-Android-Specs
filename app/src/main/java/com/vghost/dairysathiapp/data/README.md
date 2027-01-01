# `data/`

Local-first persistence, backup, media compression, preference caching, and repository implementations.

## Subpackages

### `local/`
- **Interface:** `[DairySathiDatabase.kt:DairySathiDatabase]` (`version = 6`, 25 entities, 24 DAO accessors, `build()`, `buildForTest()`, `ALL_MIGRATIONS`), `MIGRATION_3_4` & `DatabaseMigrationGuard`, `MIGRATION_4_5`, `MIGRATION_5_6`.
- **Invariants:** WAL journal mode; `PRAGMA foreign_keys = ON`; partial unique indexes enforced via `IntegrityCallback`; additive migrations checked via `PRAGMA table_info`; `DatabaseMigrationGuard` checkpoints WAL and SHA-256 verifies pre-migration `.db` backup.
- **Side Effects:** SQLite schema creation/migration, WAL checkpointing, `.db` copy/delete.

### `local/dao/` & `local/entity/`
- **Interface:**
  - `Daos.kt` / `Entities.kt`: core (`Farmer`, `UserPreferences`, `Shed`, `Animal`, `AnimalFts` `@Fts4`, `DeletionMetadata`, `FormDraft`, `BackupRecord`, `FarmActivity`).
  - `BreedingDaos.kt` / `BreedingEntities.kt`: breeding, calving, calf detail, integrity logs, dismissed alerts, financial transactions, edit history.
  - `HealthDaos.kt` / `HealthEntities.kt`: vaccination, deworming, dehorning, treatment, mastitis, EVP protocol logs.
- **Invariants:** `UserPreferencesDao.upsert` is `@Deprecated` (use column-scoped `update*` / `insertIfAbsent`); health DAOs filter `farmer_id = :farmerId AND is_deleted = 0` with `OnConflictStrategy.ABORT` and `ON DELETE RESTRICT` FKs to `animals`; `AnimalDao` excludes `status = 'TRASHED'` on active queries.
- **Side Effects:** Room SQLite reads/writes and FTS4 `MATCH` queries.

### `backup/`
- **Interface:** `[LocalBackupManager.kt:LocalBackupManager]` (`exportBackup`, `pruneScheduledBackups`, `restoreFromBackup`, `executeWalCheckpointTruncate`, `cleanupStaleSidecars`), `BackupExportFormat`, `RestoreBackupResult`.
- **Invariants:** Runs `PRAGMA wal_checkpoint(TRUNCATE)` before export; SHA-256 checksums; blocks restore when `schema_version > "3.3.0"`; writes `PRE_ACTION` backup and rolls back on failure inside `db.withTransaction`; retention clamped `1..10`.
- **Side Effects:** Backup/photo ZIP file IO, WAL/SHM cleanup, Room DB transactions.

### `media/`
- **Interface:** `[LocalPhotoCompressor.kt:PhotoCompressor]`, `[LocalPhotoCompressor.kt:LocalPhotoCompressor]`.
- **Invariants:** Scales max edge to `1024px`, targets `<= 200 KB` (`500 KB` hard cap), strips EXIF/GPS metadata, writes atomically via `.tmp` rename.
- **Side Effects:** `Dispatchers.IO`, `ContentResolver`, `Bitmap`, `ExifInterface`, file IO under `filesDir/animal_photos`.

### `preferences/`
- **Interface:** `BarnDisplayCache` / `DataStoreBarnDisplayCache` / `BarnDisplayCacheProvider`; `DisplayPreferenceStore` (`ThemeController`), `DisplayCacheSynchronizer`, `ThemeClockLifecycleObserver`.
- **Invariants:** `writeMutex` + monotonic `mutationVersion` prevents stale Room emissions from overwriting optimistic UI updates; rollback on failure; `dashboardAlertCount` clamped `3..10`; `CACHE_SCHEMA_VERSION == 1`.
- **Side Effects:** Jetpack DataStore (`barn_display_cache`), Room `user_preferences`, time/timezone `BroadcastReceiver`.

### `repository/`
- **Interface:** `RoomAnimalRepository`, `RoomShedRepository`, `RoomDraftRepository`, `RoomOnboardingRepository`, `RoomAppLockRepository`, `BreedingRepositoryImpl`, `HealthRepositoryImpl`.
- **Invariants:**
  - `RoomAppLockRepository`: 4-digit PIN, PBKDF2-HMAC-SHA256 (`12,000` iter, 16-byte salt), constant-time compare, 5 attempts → `30s` lockout.
  - `RoomDraftRepository`: `upsertDraftNonCancellable` uses `withContext(NonCancellable)`.
  - `BreedingRepositoryImpl` & `HealthRepositoryImpl`: enforce all domain safety validators inside `db.withTransaction`, monotonic milk withdrawal, and exact `BatchPaiseAllocator` splits.
- **Side Effects:** Room transactions across core, breeding, health, finance, audit, and activity tables; PBKDF2/`SecureRandom` crypto.
