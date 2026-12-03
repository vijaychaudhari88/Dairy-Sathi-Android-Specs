# T05: WAL-Checkpointed Backup/Restore, `PreAction` Snapshots & `WorkManager`

**Prerequisites:** T02, T04
**Contracts:** [slice-01-contracts.md §1.4, §2.2 & §3](../../designs/slice-01-contracts.md)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/data/backup/LocalBackupManager.kt`
- `app/src/main/java/com/vghost/dairysathiapp/services/DailyBackupWorker.kt`
- `app/src/main/java/com/vghost/dairysathiapp/services/DriveUploadWorker.kt`
- `app/src/main/java/com/vghost/dairysathiapp/services/TrashPurgeAndMaintenanceWorker.kt`
- `app/src/test/java/com/vghost/dairysathiapp/data/BackupAndRestoreTest.kt`

## Formal Invariants & Verification
- Every backup/pre-migration snapshot executes `PRAGMA wal_checkpoint(TRUNCATE)` before copying `.db`.
- Manual JSON/CSV/ZIP export & restore targets `Documents/DairySathi/Backups/` via SAF.
- Restore verifies `checksum_sha256` and `schema_version`, writes a `7-day` `PreAction` snapshot, closes Room, swaps `.db` + `animal_photos/`, and deletes stale `-wal`/`-shm` sidecars.
- `DailyBackupWorker`: `PeriodicWorkRequest` (`02:00 AM` flex window, battery-not-low), `1–10` rolling retention.
- `DriveUploadWorker`: separate `NetworkType.CONNECTED` `OneTimeWorkRequest` (`drive.file` scope) so offline backups never block.
- `TrashPurgeAndMaintenanceWorker`: purges `>30d` Trash, `>7d` `form_drafts`/`PRE_ACTION` backups, and persists Day-8 `is_grandfathered = 1` ratchet.
