# Stage 4 — Intermediate Zoom-Out Review
**Spec:** [field-first-app-shell-and-wireframes.md](../../designs/field-first-app-shell-and-wireframes.md) (`master @ 691c757`)

## Cross-Layer Coupling & Ticketability
- **Room `v5 → v6` vs `BarnDisplayCache`:**
  - If `user_preferences` backup/restore is deferred until Slice 5/6, `BarnDisplayCache` alone is cheaper and avoids an extra schema bump right before Slice 4 (`production_records`).
  - If `v5 → v6` proceeds now (additive columns on `user_preferences`), bundle it cleanly with `ALL_MIGRATIONS` extraction (`DairySathiDatabase.kt:125`) and `LocalBackupManager` `user_preferences` export/restore in a dedicated one-way-door ticket (`T01`).
- **Recommended Ticket Split (Phase 3):**
  1. **T01 (One-Way Door):** `ALL_MIGRATIONS` + `Room v5 → v6` additive `user_preferences` + `5.json`/`6.json` + `DisplayPreferenceStore` field updates + `LocalBackupManager` `user_preferences` decision.
  2. **T02 (Security/DAO):** Add `AND farmer_id = :farmerId` to `AnimalDao` (`getById`, `observeById`, `updateStatus`, `restoreActive`, `replaceTagFields`).
  3. **T03 (Shell/Chrome):** Clear `BarnNavGraph.kt:62` `isReadOnlyStub = true`, update `BarnNavigationDrawerContent` (`BREEDING_HEALTH` accordion, remove `BREEDING_STUB`/`HEALTH_STUB`), `QuickActionsSheet` `3`/`4`-col grid, shimmer tokens in `Color.kt`.
  4. **T04 (Dashboard):** 8-section model, `Alert 19` banner, `Settings > Dashboard Preferences` (`>=60.dp` Up/Down reorder).
  5. **T05 (Animal List):** 3-card Quick Stats bar, Bulk Selection (`Vaccination`/`Deworming` atomic `@Transaction`), Shimmer skeletons (`<500ms`, Reduce Motion safe).
  6. **T06 (Animal Profile & Overlays):** Live `animal.healthScore` + `AnimalProfileCard5HealthTimeline` binding (`AnimalDetailScreen.kt:324–343`), 7 accordions, `AlertDetailModal`, `BarnSnackbarHost` Undo queue guard.
