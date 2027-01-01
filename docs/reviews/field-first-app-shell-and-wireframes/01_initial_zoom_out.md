# Stage 1 — Initial Zoom-Out Review
**Spec:** [field-first-app-shell-and-wireframes.md](../../designs/field-first-app-shell-and-wireframes.md) (`master @ 691c757`)
**Reviewer Mode:** Stateless Goldfish (Read-Only, Phase 2A)

## Scope & Architecture Fit
- **Verdict:** **Sound overall direction — no parallel app shell.** Spec correctly maps onto `LocalBarnColors`, `BarnColors`, `BarnTypography`, `BarnDimens`, `BarnScaffold`, `BarnRoutes`, `MvpBottomNavDestinations`, `HomeScreen`, `AnimalListScreen`, `AnimalDetailScreen`, and `OfflineSearchOverlay`.
- **Clean Slice 4–6 Boundary:** Deferred `Milk`, `Finance`, `Events`, `AI Assistant`, `Quick Insights`, `Quick Stats`, Voice/QR, `Reports`, and remote `Logout` are consistently gated behind `"Coming in Slice 4/5/6"` placeholders with zero fake metrics or dead taps.

## Top-Level Risks Flagged for Deep Stages
1. **[BLOCKER]** `§3.3` claims `user_preferences` travel in local JSON/ZIP backups, but `LocalBackupManager.kt` (`lines 60–62, 147–161, 194–254`) only exports/restores `sheds` and `animals`.
2. **[BLOCKER]** Multi-tenant gap in `AnimalDao` (`Daos.kt:166–170, 181–205`): `getById`, `observeById`, `updateStatus`, `restoreActive`, and `replaceTagFields` omit `AND farmer_id = :farmerId`, violating `CONSTRAINTS.md §7` before Bulk Selection and Dam/Sire navigation build on top.
3. **[MAJOR]** `DairySathiDatabase.kt:125` lacks the central `ALL_MIGRATIONS` constant required by `CONSTRAINTS.md §8` for `v5 → v6`.
4. **[MAJOR]** `§2.4` vs. `§3.3` contradiction on whether `fab_position` and `fab_context_awareness` are deferred or included in `Room v5 → v6`.
5. **[MAJOR]** `BarnScaffold.kt:406–416, 642` still wires `BREEDING_STUB` / `HEALTH_STUB` drawer links and `GridCells.Fixed(2)` in `QuickActionsSheet` (spec calls for `3`-col mobile / `4`-col tablet and `BREEDING_HEALTH` accordion deep-links).
