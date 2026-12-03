# T02: Room SQLite `v3.2.0` WAL Database, `farmer_id` Isolation & `@Fts4`

**Prerequisites:** T01
**Contracts:** [slice-01-contracts.md §2](../../designs/slice-01-contracts.md#2-data-contracts-comvghostdairysathiappdatalocal)

## Target Files
- `app/build.gradle.kts` (Room + KSP/annotationProcessor + WorkManager deps, `exportSchema = true`)
- `app/src/main/java/com/vghost/dairysathiapp/data/local/entity/*.kt` (`FarmerEntity`, `UserPreferencesEntity`, `ShedEntity`, `AnimalEntity`, `AnimalFtsEntity`, `DeletionMetadataEntity`, `FormDraftEntity`, `BackupRecordEntity`, `FarmActivityEntity`)
- `app/src/main/java/com/vghost/dairysathiapp/data/local/dao/*.kt`
- `app/src/main/java/com/vghost/dairysathiapp/data/local/DairySathiDatabase.kt`
- `app/src/main/java/com/vghost/dairysathiapp/data/repository/*.kt`
- `app/src/test/java/com/vghost/dairysathiapp/data/DairySathiDatabaseContractTest.kt`

## Formal Invariants & Latency Budgets
- `JournalMode.WRITE_AHEAD_LOGGING` + `PRAGMA foreign_keys = ON`.
- `farmer_id` FK (`ON DELETE CASCADE`) + index on all 6 operational tables.
- Partial unique indexes: `(farmer_id, tag_number) WHERE tag_number IS NOT NULL`, `(farmer_id, name) WHERE status = 'ACTIVE'`, `(farmer_id, name) WHERE is_deleted = 0` on `sheds`.
- `@Fts4(contentEntity = AnimalEntity::class)` with `phonetic_tokens` and `previous_tags_search` on `AnimalEntity` (zero custom `.so`, `minSdk = 26` / `16 KB` safe).
- `ForeignKey.SET_NULL` on `animals(mother_id, father_id, shed_id)` and `farm_activities(animal_id)` so 30-day purge succeeds.
- Room write latency `< 10ms` for single animal/draft upsert.
