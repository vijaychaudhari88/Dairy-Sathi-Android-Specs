# T03: Room `v4` Migration (`PRE_ACTION` Backup), Entities/DAOs & Atomic `@Transaction` Repos

**Prerequisites:** `T01`, `T02`
**Contracts:** [slice-02-contracts.md §1.4 & §2](../../designs/slice-02-contracts.md#2-data-contracts-comvghostdairysathiappdatalocal)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/data/local/entity/BreedingEntities.kt`
- `app/src/main/java/com/vghost/dairysathiapp/data/local/dao/BreedingDaos.kt`
- `app/src/main/java/com/vghost/dairysathiapp/data/local/Migration3To4.kt`
- `app/src/main/java/com/vghost/dairysathiapp/data/local/DairySathiDatabase.kt`
- `app/src/main/java/com/vghost/dairysathiapp/data/repository/BreedingRepositoryImpl.kt`
- `app/src/test/java/com/vghost/dairysathiapp/data/Migration3To4AndBreedingRepoTest.kt`

## Formal Invariants & Verification
- Pre-open WAL-checkpointed `PRE_ACTION` DB file copy to `Documents/DairySathi/Backups/pre_migration_v3_v4_<timestamp>.db` with SHA-256 verification before `MIGRATION_3_4` runs.
- `animals` reuses `lactation_number`, adds `date_of_entry_epoch_day` + 23 `v4` columns, and indexes `(farmer_id, status, sex, age_group)`.
- Creates 10 `v4` tables (`production_status`, `heat_records`, `ai_records`, `pregnancy_tests`, `calving_records`, `calf_details`, `data_integrity_log`, `dismissed_alerts_archive`, `financial_transactions`, `edit_history`) with `farmer_id` FK and partial unique indexes (`dimension`, `heat`, `ai`).
- Atomic `@Transaction` commits for proxy heat linking, split-service/auto-fail, twin dual-calf creation (`Calf1.Tag != Calf2.Tag`), `financial_transactions` `is_auto_generated = 1` sync, `24h` `edit_history` undo, and twin `calf_details` orphan deletion lock.
- Robolectric `inMemoryDatabaseBuilder` tests use `Runnable::run` executors; `<10ms` local write budget verified.
