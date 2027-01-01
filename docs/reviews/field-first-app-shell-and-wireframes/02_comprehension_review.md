# Stage 2 — Comprehension Review
**Spec:** [field-first-app-shell-and-wireframes.md](../../designs/field-first-app-shell-and-wireframes.md) (`master @ 691c757`)

## Ambiguities & Internal Contradictions
1. **[MAJOR] `fab_position` / `fab_context_awareness` Scope Mismatch (`§2.4` vs `§3.3`):**
   - `§2.4` (line 117) says both columns are *"deferred to `v5 → v6` / post-MVP settings"*.
   - `§3.3` (line 190) lists both in `v5 → v6` restore defaults (`fab_position = RIGHT`, `fab_context_awareness = true`).
   - *Fix (Phase 2B):* Decide once: either include both columns cleanly in `v5 → v6` (default `RIGHT` / `true`, UI toggle deferred or live in `Settings`), or remove them from `v5 → v6` restore defaults.
2. **[MAJOR] `LocalBackupManager` Schema Version Mismatch (`§3.3` vs `LocalBackupManager.kt:336`):**
   - `§3.3` refers to restoring a `v5` JSON/ZIP backup onto `v6` (`Room` integer version), while `LocalBackupManager.kt:336` uses semver `CURRENT_SCHEMA_VERSION = "3.2.0"` and runs `PRAGMA wal_checkpoint(TRUNCATE)` (`line 44`), not `FULL`.
   - *Fix (Phase 2B):* Explicitly distinguish Room DB `SCHEMA_VERSION` (`5 → 6`) from backup JSON `schema_version` (`"3.2.0"`) and decide whether to add `user_preferences` to `LocalBackupManager` or state that prefs stay device-local in `BarnDisplayCache`.
3. **[MINOR] `QuickActionsSheet` Grid Columns (`§2.4` vs `BarnScaffold.kt:642`):**
   - Spec asks for `3`-col mobile / `4`-col tablet; current code uses `GridCells.Fixed(2)`. Phase 3 task must explicitly update `GridCells.Fixed(if (screenWidthDp >= 640) 4 else 3)` and verify `gu-IN` / `hi-IN` wrapping at `w360dp @ 1.5x`.
4. **[MINOR] `BarnNavGraph.kt:62` `isReadOnlyStub = true`:**
   - Already flagged in `§2.2` line 93; keep as an explicit Phase 3 ticket item alongside removing `BREEDING_STUB` / `HEALTH_STUB` from `BarnScaffold.kt:410–411`.
5. **[MINOR] `ContextAwareFab` Dynamic Clearance Wording (`§2.4` vs `BarnScaffold.kt:574, 762–769`):**
   - `Scaffold`'s `floatingActionButton` slot already positions the FAB above `bottomBar`. Adding measured bar height + `navigationBarsPadding()` *again* inside `ContextAwareFab` would cause double-padding.
   - *Fix (Phase 2B):* Clarify that `Scaffold` supplies bar + inset offset, and `ContextAwareFab` applies only `padding(bottom = BarnDimens.FabBarClearance)` (`16.dp`).
