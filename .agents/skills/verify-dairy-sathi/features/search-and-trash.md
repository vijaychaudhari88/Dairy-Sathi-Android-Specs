# Search & trash

Farmers find animals offline in `< 50ms` via phonetic/fuzzy search, filter the herd list by tab, soft-delete records into Trash, and restore them safely.

## Sub-features

- `search-phonetic` matches Gujarati/Hindi/English transliterated names and ear tags offline via `OfflineSearchOverlay`.
- `list-tabs` filters herd records in `BarnRoutes.ANIMALS` across `AnimalTab` segments.
- `trash-soft-delete` moves deleted animals to `BarnRoutes.TRASH` without breaking FK lineage.
- `trash-restore` restores soft-deleted records back to active herd queries.

## How to get to it (user POV)

- Open search from the top header icon → opens `OfflineSearchOverlay`.
- Open the `BarnRoutes.ANIMALS` tab to browse and filter herd rows.
- Tap the `open_trash` quick action on `BarnRoutes.HOME` → opens `BarnRoutes.TRASH`.

## Driving it with verify.sh

Preconditions:

- `verify.sh doctor` printed `DOCTOR=PASS`.
- No other `adev ./gradlew` process is running.

- **Search, list & trash suite.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.SearchListAndTrashTest"`. Exit code `0`; `OfflineSearchTestTags`, `AnimalListTestTags`, and `TrashTestTags` assertions pass against Room SQLite.
- **Bulk shimmer & list layout.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.T05AnimalListBulkShimmerTest"`. Exit code `0`.
- **Proof.** Check `.verify-evidence/$VERIFY_RUN_ID/test-com.vghost.dairysathiapp.ui.SearchListAndTrashTest.log`.

## Gotchas

- Always verify list and trash queries scope by `farmer_id = :farmerId` for multi-tenant isolation.
- On Termux ARM64 Robolectric, wall-clock SLA probes use warmed bounds (`min < 10ms`, `median < 20ms`, `max < 250ms`), not quiet-CI medians.
