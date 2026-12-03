# T06: Animal Quick/Detailed Form, Tag Replace, `form_drafts` Flush & Photo `<200KB`

**Prerequisites:** T01, T02, T03
**Contracts:** [slice-01-contracts.md §1.4, §2.2 & §4.2](../../designs/slice-01-contracts.md)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/data/media/LocalPhotoCompressor.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/animal/form/AnimalFormViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/animal/form/AnimalFormScreen.kt`
- `app/src/test/java/com/vghost/dairysathiapp/data/PhotoCompressorAndDraftTest.kt`
- `app/src/test/java/com/vghost/dairysathiapp/ui/AnimalFormViewModelTest.kt`

## Formal Invariants & Verification
- Quick (`6`-field) <-> Detailed (`9`-section) mode switch preserves entered fields; FAB is strictly hidden on form screens.
- `species` locked after creation; `breed` picker strictly filtered by `species`; `Sex.MALE` hides/clears `repro_status`.
- `tag_number` (`^[A-Z0-9-]+$`, max `20`) `ON_BLUR` duplicate check distinguishes `ACTIVE` / `ARCHIVED` / `TRASHED` (with one-tap `"Restore from Trash"` if trashed).
- **Replace Tag** appends old tag to `previous_tags_json` + `previous_tags_search` and updates `phonetic_tokens`.
- `LocalPhotoCompressor`: strips EXIF, compresses to `< 200 KB` target (`500 KB` hard cap) in `files/animal_photos/<animal_id>.jpg`.
- `form_drafts` auto-saves every `30s` / `1,000ms` debounce AND flushes via `NonCancellable` app-scoped write on `ON_STOP` / `onCleared()`.
