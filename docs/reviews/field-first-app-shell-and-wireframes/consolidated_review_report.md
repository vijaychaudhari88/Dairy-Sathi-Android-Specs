# Consolidated EGM Review Report — Field-First App Shell & Wireframes
**Spec:** [field-first-app-shell-and-wireframes.md](../../designs/field-first-app-shell-and-wireframes.md)
**Baseline:** `master @ 691c757` (`Room v5`, `25` entities)
**Phase:** Phase 2A — Stateless 5-Stage Adversarial Critique (**NO CODE / NO SPEC EDITS**)

## Stage Artifacts
- [01_initial_zoom_out.md](01_initial_zoom_out.md)
- [02_comprehension_review.md](02_comprehension_review.md)
- [03_design_critique.md](03_design_critique.md)
- [04_intermediate_zoom_out.md](04_intermediate_zoom_out.md)
- [05_implementation_readiness.md](05_implementation_readiness.md)

## Severity-Ranked Findings Summary (`2` Blocker, `4` Major, `6` Minor)

| ID | Severity | Location | 1-Line Summary | Recommended Phase 2B Resolution |
| :--- | :--- | :--- | :--- | :--- |
| **F-01** | `[BLOCKER]` | `§3.3`; `LocalBackupManager.kt:60–62, 147–161, 194–254` | `LocalBackupManager` exports/restores only `sheds` & `animals` — **not** `user_preferences`, contradicting `§3.3` backup claim. | Either add `user_preferences` JSON export/restore to `T01` or state prefs stay device-local in `BarnDisplayCache`. |
| **F-02** | `[BLOCKER]` | `§4.4`, `§5.3`; `Daos.kt:166–170, 181–205` | `AnimalDao` `getById`/`observeById`/`updateStatus`/`restoreActive`/`replaceTagFields` omit `AND farmer_id = :farmerId` (`CONSTRAINTS.md §7`). | Add tenant-scoped DAO signatures to Phase 3 `T02` before Bulk Selection & lineage links. |
| **F-03** | `[MAJOR]` | `§3.3`; `DairySathiDatabase.kt:125` | `DairySathiDatabase` lacks central `ALL_MIGRATIONS` constant (`CONSTRAINTS.md §8`). | Mandate `ALL_MIGRATIONS` in `T01` reused by DB and migration tests. |
| **F-04** | `[MAJOR]` | `§2.4:117` vs `§3.3:190` | Contradiction: `fab_position` & `fab_context_awareness` marked deferred in `§2.4` but included in `v5 → v6` restore defaults in `§3.3`. | Pick one contract (include in `v5 → v6` with defaults `RIGHT`/`true`, or remove from `§3.3`). |
| **F-05** | `[MAJOR]` | `§2.3`, `§2.4`; `BarnScaffold.kt:410–411, 642`; `BarnNavGraph.kt:62` | Live code still wires `BREEDING_STUB`/`HEALTH_STUB`, `isReadOnlyStub = true`, and `GridCells.Fixed(2)` in `QuickActionsSheet`. | Add explicit cleanup + `3`/`4`-col grid update to Phase 3 `T03`. |
| **F-06** | `[MAJOR]` | `§5.3` Card 3 & Card 5; `AnimalDetailScreen.kt:324–343` | Hardcoded `healthScore = 100` / zeroed `AnimalProfileCard5HealthTimeline` / empty `onQuickLogHealth = {}`; `launchSingleTop` alone won't stop `A → B → A` lineage loops. | Bind live `animal.healthScore` + `HealthRepository` in `T06`; specify `popUpTo` or bounded depth for lineage. |
| **F-07** | `[MINOR]` | `§3.3`; `LocalBackupManager.kt:44, 336` | Spec cites Room `v5 → v6` backup restore, while `LocalBackupManager` uses semver `"3.2.0"` and `wal_checkpoint(TRUNCATE)`. | Distinguish backup JSON `schema_version` from Room `SCHEMA_VERSION` in `§3.3`. |
| **F-08** | `[MINOR]` | `§2.4`; `BarnScaffold.kt:574, 762–769` | Manual measured bar offset inside `ContextAwareFab` risks double-padding inside `Scaffold.floatingActionButton`. | Clarify `Scaffold` handles bar + inset offset; FAB adds only `16.dp` `FabBarClearance`. |
| **F-09** | `[MINOR]` | `§5.2` | Missing explicit scroll-collapse height floor for sticky Profile header at `w360dp @ 2.0x`. | Add `>=50%` accordion viewport floor rule in `§5.2`. |
| **F-10** | `[MINOR]` | `§6.1:364` | Clarify that modal scrim/swipe/Back only closes `AlertDetailModal` — never dismisses non-dismissible alerts in DB. | State explicitly in `§6.1`. |
| **F-11** | `[MINOR]` | `§6.2:370–373`; `BarnSnackbarHost.kt:25–75` | Default `SnackbarHostState` queues FIFO without guarding active `[UNDO]` against low-priority info notices. | Add `dropLowPriorityInfoIfUndoActive` wrapper + `AccessibilityManager.getRecommendedTimeoutMillis`. |
| **F-12** | `[MINOR]` | `§3.2` vs `§4.2`; `Daos.kt:163` | `AnimalList` `Total` includes `ARCHIVED` (`125`), while Dashboard `Herd Summary` excludes `ARCHIVED` (`118`). | Label distinction clearly in UI copy to avoid user confusion. |
