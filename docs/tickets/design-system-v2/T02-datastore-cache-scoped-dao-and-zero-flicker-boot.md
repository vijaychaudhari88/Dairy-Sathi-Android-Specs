# T02: `BarnDisplayCache`, Column-Scoped Room `UPDATE`s & Zero-Flicker Boot

- **Prerequisites:** `T01` + Phase 3 Gate #2 (`androidx.datastore:datastore-preferences` dependency approval)
- **Contracts:** [design-system-field-first-v2-contracts.md](../../designs/design-system-field-first-v2-contracts.md) §2
- **Layers:** `gradle/`, `data/local/`, `data/preferences/`, `data/repository/`, `ui/settings/`, `MainActivity.kt`, `app/src/test/`

## Exact Files to Touch
1. `gradle/libs.versions.toml` & `app/build.gradle.kts` — add `androidx.datastore:datastore-preferences` (zero Room version bump; `v5` preserved).
2. `app/src/main/java/com/vghost/dairysathiapp/data/local/DairySathiDatabase.kt` — add `const val SCHEMA_VERSION = 5` in `companion object`.
3. `app/src/main/java/com/vghost/dairysathiapp/data/local/dao/Daos.kt` — add column-scoped `@Query UPDATE user_preferences SET ... WHERE pref_id = 1` methods (NO `updated_at` column) + `INSERT OR IGNORE` row-1 bootstrap.
4. `app/src/main/java/com/vghost/dairysathiapp/data/preferences/BarnDisplayCache.kt` & `DisplayPreferenceStore.kt` — DataStore keys (`cache_schema_version`, `theme_preference`, `locale_code`, `fab_size`, `form_mode`, `onboarding_completed`), `ReplaceFileCorruptionHandler`, `Mutex` + `mutationVersion`, `activeThemeFlow`, rollback on SQLite error, `reconcileFromDb()`.
5. `app/src/main/java/com/vghost/dairysathiapp/data/repository/OnboardingAndAppLockRepositories.kt` & `app/src/main/java/com/vghost/dairysathiapp/ui/settings/SettingsViewModel.kt` — migrate all `user_preferences` writes off competing `REPLACE` `upsert(...)` to column-scoped DAO `UPDATE`s and route display writes through `DisplayPreferenceStore`.
6. `app/src/main/java/com/vghost/dairysathiapp/MainActivity.kt` — `150L` ms bounded `Dispatchers.IO` `initialSnapshot` boot before `setContent`, initial `enableEdgeToEdge` sync, `onboardingCompleted` boot gate, `ON_RESUME` + `ON_START`/`ON_STOP` `ContextCompat.registerReceiver(..., ContextCompat.RECEIVER_NOT_EXPORTED)` for `ACTION_TIME_CHANGED`/`ACTION_TIMEZONE_CHANGED`, single-shot `AUTO_SCHEDULE` `delay(nextBoundaryMillis)`.
7. `app/src/test/java/com/vghost/dairysathiapp/data/DisplayCacheAndSyncTest.kt`.

## Strict `RED → GREEN → REFACTOR` Checklist
1. **RED:** Write failing `DisplayCacheAndSyncTest` proving:
   - Corrupt `.preferences_pb` bytes trigger `ReplaceFileCorruptionHandler` without throwing and fall back to `AUTO_SCHEDULE` clock resolution until DB hydrates.
   - Pre-populated `BarnDisplayCache` (`NIGHT_VISION`, `onboarding_completed = true`) resolves `activeThemeFlow` synchronously on frame 1 before Room emits.
   - `Mutex` + `mutationVersion` prevents stale Room emissions from reverting optimistic state; simulated `SQLiteException` rolls back `activeThemeFlow` & `_snapshotFlow` and never writes bad data to DataStore, while preserving `pin_hash` / `lockout_until_epoch_ms`.
   - `reconcileFromDb()` backfills DataStore when empty or out of sync with Room `user_preferences`.
   - Lifecycle `ON_START`/`ON_STOP` registers/unregisters `ACTION_TIME_CHANGED`/`ACTION_TIMEZONE_CHANGED` cleanly with `RECEIVER_NOT_EXPORTED`.
2. **GREEN:** Implement `UserPreferencesDao` column `UPDATE`s, `BarnDisplayCache`, `DisplayPreferenceStore`, repository/ViewModel migrations, and `MainActivity` bootstrap.
3. **REFACTOR:** Confirm zero remaining `preferencesDao().upsert(...)` read-modify-write races and zero `BarnThemeMode.valueOf` unsafe calls in `MainActivity.kt`.

## Formal Invariants & Verification Gates
- `Room v5` unchanged (`5.json` parity preserved); `UI` hot-swap latency `< 100ms`.
- `adev ./gradlew testDebugUnitTest --no-daemon` (`exit 0`) & `adev ./gradlew assembleDebug --no-daemon` (`BUILD SUCCESSFUL`).

## Commit Message Template
```text
feat(data): add DataStore launch cache, column-scoped UserPreferencesDao updates, and zero-flicker boot
```
