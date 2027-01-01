# Stage 5 — Implementation Readiness Review
**Spec:** [field-first-app-shell-and-wireframes.md](../../designs/field-first-app-shell-and-wireframes.md) (`master @ 691c757`)

## Ready for Phase 2B?
**Conditionally Ready — resolve `2` `[BLOCKER]` and `4` `[MAJOR]` findings in Phase 2B (`/egm:egm-resolve`) before cutting Phase 3 tickets.**

## Exact Pre-Phase-3 Contract Gaps to Lock
1. **`LocalBackupManager` `user_preferences` Export/Restore (`§3.3`):** Specify JSON schema fields or explicitly defer pref backup to Slice 5/6; reconcile `CURRENT_SCHEMA_VERSION = "3.2.0"` vs Room `SCHEMA_VERSION = 5 → 6`.
2. **`AnimalDao` Tenant-Scoped Single-Row Queries (`Daos.kt:166–170, 181–205`):** List exact SQL signatures adding `AND farmer_id = :farmerId` for `getById`, `observeById`, `updateStatus`, `restoreActive`, and `replaceTagFields`.
3. **`ALL_MIGRATIONS` Shared Constant (`DairySathiDatabase.kt:125`):** Mandate `val ALL_MIGRATIONS = arrayOf(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)` reused by both `DairySathiDatabase.build` and migration tests (`CONSTRAINTS.md §8`).
4. **`fab_position` / `fab_context_awareness` (`§2.4` vs `§3.3`):** Align in one single statement (included in `v5 → v6` vs. deferred).
5. **`Dam → Daughter → Dam` Back-Stack Rule (`§5.3` Card 3):** Specify `popUpTo` or max-depth lineage cap (not `launchSingleTop` alone).
6. **`QuickActionsSheet` Columns (`§2.4` vs `BarnScaffold.kt:642`):** Confirm `GridCells.Fixed(3)` mobile / `4` tablet and `BarnVisualProofTest` coverage on `w360dp @ 1.5x` & `2.0x`.
