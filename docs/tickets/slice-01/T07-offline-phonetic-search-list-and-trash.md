# T07: `<50ms` Offline `@Fts4` + Bounded Levenshtein Search, Master List & 30d Trash

**Prerequisites:** T01, T02, T06
**Contracts:** [slice-01-contracts.md §1.4 & §4.2](../../designs/slice-01-contracts.md)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/ui/animal/list/AnimalListViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/animal/list/AnimalListScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/trash/TrashViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/trash/TrashScreen.kt`
- `app/src/test/java/com/vghost/dairysathiapp/data/OfflineSearchLatencyTest.kt`
- `app/src/test/java/com/vghost/dairysathiapp/ui/TrashRestoreCollisionTest.kt`

## Formal Invariants & Latency Budgets
- Search triggers on `>= 2 chars` with `300ms` debounce; `@Fts4` + Latin-to-Gujarati/Devanagari phonetic expansion + bounded Levenshtein (`<= 200` candidates, `1–2` distance) completes in **`< 50ms`** on `1,500` synthetic animal rows.
- Master List: `All Active`, `Milking`, `Dry / Pregnant`, `Calves / Young`, `Archived` tabs; Species/Shed/Lock filter chips; `Red -> Orange -> Yellow` priority sort.
- 30-Day Trash: displays remaining days until purge; Restore pre-checks active `name` collisions and prompts rename before `@Transaction` commit; Delete Forever requires `"DELETE"` or exact `tag_number` + `PreAction` snapshot.
