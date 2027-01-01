# Field-First App Shell & Wireframes — Approved Engineering Contracts

- **Status:** Phase 2B Locked — Ready for Phase 3 (`T01..T08`)
- **Spec:** [field-first-app-shell-and-wireframes.md](field-first-app-shell-and-wireframes.md)
- **Baseline:** `master @ 691c757` (`DairySathiDatabase.SCHEMA_VERSION = 5`, `LocalBackupManager.CURRENT_SCHEMA_VERSION = "3.2.0"`)

## 1. `Room v5 → v6` Schema, `ALL_MIGRATIONS` & Backup Contract (`F-01`, `F-03`, `F-04`, `F-07`)
- **Central Constant (`DairySathiDatabase.kt`):**
  ```kotlin
  val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
  ```
  Reused by `Room.databaseBuilder(...).addMigrations(*ALL_MIGRATIONS)` and every Room migration test.
- **Additive Columns on `user_preferences` (`pref_id = 1`, no `updated_at` column):**
  Check `PRAGMA table_info("user_preferences")` idempotently before each `ALTER TABLE`:
  ```sql
  ALTER TABLE user_preferences ADD COLUMN dashboard_layout_json TEXT NOT NULL DEFAULT '[]';
  ALTER TABLE user_preferences ADD COLUMN dashboard_view_mode TEXT NOT NULL DEFAULT 'STANDARD';
  ALTER TABLE user_preferences ADD COLUMN show_fertility_pct INTEGER NOT NULL DEFAULT 1;
  ALTER TABLE user_preferences ADD COLUMN show_species_icons INTEGER NOT NULL DEFAULT 1;
  ALTER TABLE user_preferences ADD COLUMN dashboard_alert_count INTEGER NOT NULL DEFAULT 6;
  ALTER TABLE user_preferences ADD COLUMN fab_position TEXT NOT NULL DEFAULT 'RIGHT';
  ALTER TABLE user_preferences ADD COLUMN fab_context_awareness INTEGER NOT NULL DEFAULT 1;
  ```
- **Checkpoint Pragma:** Use **`PRAGMA wal_checkpoint(TRUNCATE)`** (matching existing `Migration3To4.kt:313` and `LocalBackupManager.kt:44`).
- **`LocalBackupManager` Semver:** Bump `CURRENT_SCHEMA_VERSION` from `"3.2.0"` → `"3.3.0"`. Export/restore `user_preferences` (`pref_id = 1`) via column-scoped `@Query UPDATE` (never `REPLACE`). Older backups (`< "3.3.0"`) missing the `user_preferences` object apply the defaults above.
- **Coordinator:** Route all mutable display/dashboard/FAB preference writes through `DisplayPreferenceStore` (`writeMutex` + `mutationVersion`, `DisplayPreferenceStore.kt:50–53, 139–168`).
- **Schema Export:** Export `app/schemas/com.vghost.dairysathiapp.data.local.DairySathiDatabase/6.json` via KSP alongside `5.json`.

## 2. `AnimalDao` Multi-Tenant Signature Contract (`F-02`)
All 5 methods in `data/local/dao/Daos.kt:166–205` add `farmerId: String` and `AND farmer_id = :farmerId`:
```kotlin
@Query("SELECT * FROM animals WHERE animal_id = :animalId AND farmer_id = :farmerId LIMIT 1")
fun observeById(farmerId: String, animalId: String): Flow<AnimalEntity?>

@Query("SELECT * FROM animals WHERE animal_id = :animalId AND farmer_id = :farmerId LIMIT 1")
suspend fun getById(farmerId: String, animalId: String): AnimalEntity?

@Query("UPDATE animals SET status = :status, updated_at = :updatedAt WHERE animal_id = :animalId AND farmer_id = :farmerId")
suspend fun updateStatus(farmerId: String, animalId: String, status: String, updatedAt: Long)

@Query("UPDATE animals SET status = 'ACTIVE', name = :name, updated_at = :updatedAt WHERE animal_id = :animalId AND farmer_id = :farmerId")
suspend fun restoreActive(farmerId: String, animalId: String, name: String, updatedAt: Long)

@Query("""
    UPDATE animals
    SET tag_number = :newTag, previous_tags_json = :previousTagsJson,
        previous_tags_search = :previousTagsSearch, phonetic_tokens = :phoneticTokens,
        updated_at = :updatedAt
    WHERE animal_id = :animalId AND farmer_id = :farmerId
""")
suspend fun replaceTagFields(
    farmerId: String, animalId: String, newTag: String,
    previousTagsJson: String, previousTagsSearch: String,
    phoneticTokens: String, updatedAt: Long
)
```
**Verified Callers (`master @ 691c757`):** `Repositories.kt:42, 69, 92, 103, 116, 117, 135, 146`; `BreedingRepositoryImpl.kt:105, 174, 285, 374, 612, 651, 673, 711, 851`; `CalvingFormViewModel.kt:145`; `HealthRepositoryTest.kt:181, 232, 266, 273, 278, 305`; `BreedingDatabaseAndRepositoryTest.kt:352, 428, 453, 463, 507, 522, 523`.

## 3. Domain & Repository Contracts (`F-06`, `F-10`)
- **Bulk Pre-Flight Gate (`domain/health/`):**
  ```kotlin
  sealed interface BulkActionEligibility {
      data object Eligible : BulkActionEligibility
      data class Warning(val code: String, val messageKey: String) : BulkActionEligibility
      data class Blocked(val code: String, val messageKey: String) : BulkActionEligibility
  }
  ```
  Reuses `VaccinationValidator` / `DewormingValidator` (`PreventiveCareValidators.kt:25–110`). Chunk writes (`10–50` rows/transaction) inside `db.withTransaction`, emit `financial_transactions` `is_auto_generated` rows atomically using `Long` paise.
- **Health Score (`ClinicalAndSafetyEngines.kt:29–62`, Verified):**
  Weighted baseline: `vac 0.30 + deworm 0.15 + disease 0.10 + recovery 0.20 + speed 0.15 + active 0.10`.
  Deductions: `-20 * activeIllnessCount`, `-15 * chronicConditionCount`, `-10 * overdueMandatoryVaccineCount`, `-5 * overdueDewormingCount`, `-5` if `diseaseEpisodesLast12Months > 3`. Clamped `0..100`. *(Note: spec's `-5 Recent <30d` is NOT implemented in `HealthScoreCalculator`; keep live `animal.healthScore` without inventing a new weight.)*
- **Non-Dismissible Alert Lock (`domain/` + repository):** Enforced in both `AlertDetailModal` UI and dismissal repository: `Retained Placenta 18h`, `Alert 14` (severe health), `Alert 7` (Deworming Female snooze-only), and active Milk Withdrawal cannot write to `dismissed_alerts_archive`.
- **Lineage Loop Guard (`F-06`):** On tapping Dam/Sire/Offspring, if target `animalId` already exists on the back-stack, call `popBackStack(targetRoute, inclusive = false)`; otherwise push capped at `<=5` consecutive lineage hops.

## 4. UI Shell, Token & Snackbar Contracts (`F-05`, `F-08`, `F-09`, `F-11`)
- **`BarnColors` (`ui/theme/Color.kt`):** Add `shimmerBase` & `shimmerHighlight` (`SUNLIGHT_FLAT`: `#E2E8F0` / `#F1F5F9`; `STANDARD`: `#E5E7EB` / `#F3F4F6`; `NIGHT_VISION`: `#1A0505` / `#3B0A0A`). Keep unified `modalScrim = Color.Black.copy(alpha = 0.80f)`.
- **`ContextAwareFab` (`F-08`):** Keep `padding(bottom = BarnDimens.FabBarClearance)` (`16.dp`) inside `Scaffold.floatingActionButton`.
- **`QuickActionsSheet` (`F-05`):** `GridCells.Fixed(when { screenWidthDp >= 640 -> 4; fontScale >= 1.8f && screenWidthDp < 400 -> 2; else -> 3 })`.
- **Sticky Profile Header (`F-09`):** Stats grid scrolls away with content on `<640.dp`; only compact `Name (Tag)` pins so accordions keep `>=50%` viewport height at `w360dp @ 2.0x`.
- **`BarnSnackbarController` (`F-11`):** Tracks `activeIsUndo: Boolean`. Low-priority `INFO` (`3,000ms`) is dropped/deferred while `UNDO` (`8,000–10,000ms`) is visible; durations pass through `AccessibilityManager.getRecommendedTimeoutMillis(ms, FLAG_CONTENT_TEXT or FLAG_CONTENT_CONTROLS)`.

## 5. `EXPLAIN QUERY PLAN` Index Targets & `F-12` Copy Keys
- `animals`: `idx_animals_farmer_status_sex_age` (exists in `Migration3To4.kt:49–50`), `idx_animals_farmer_species_breed_status` (`line 53–54`).
- `animals_fts`: `AnimalDao.searchFts` (`Daos.kt:207–218`, `LIMIT 200`, `farmer_id` + `status != 'TRASHED'`).
- **`F-12` Copy Distinction (`BarnStrings`):** Dashboard `"Active Herd"` (excludes `ARCHIVED`/`TRASHED`); Animal List `"Total"` (all non-trashed) vs. `"Active"` (active herd) vs. `"Alerts"` (distinct active animals with `>=1` alert).
