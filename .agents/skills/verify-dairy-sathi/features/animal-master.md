# Animal master & photo

Farmers register, edit, view, and attach compressed photos to cattle and buffalo records with offline draft persistence and duplicate-tag conflict detection.

## Sub-features

- `animal-create` saves a new animal record to Room with species, sex, breed, and ear tag.
- `animal-tag-conflict` blocks duplicate active ear tags within the same farmer tenant.
- `animal-draft-flush` persists unfinished form drafts in `form_drafts` across lifecycle stops.
- `animal-photo` compresses local photos and preserves EXIF orientation via `LocalPhotoCompressor`.
- `animal-profile` displays saved animal master data and linked status on `BarnRoutes.ANIMAL_DETAIL`.

## How to get to it (user POV)

- Tap the `add_animal` quick action on `BarnRoutes.HOME` → opens `BarnRoutes.ANIMAL_FORM`.
- Open the `BarnRoutes.ANIMALS` tab and tap the FAB to create or tap an animal row → `BarnRoutes.ANIMAL_DETAIL`.

## Driving it with verify.sh

Preconditions:

- `verify.sh doctor` printed `DOCTOR=PASS`.
- No other `adev ./gradlew` process is running.

- **Create, draft & photo suite.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.AnimalFormAndPhotoTest"`. Exit code `0`; `AnimalFormTestTags` inputs, `>= 60.dp` controls, draft flush, and compressed photo assertions pass against Robolectric + Room SQLite.
- **Profile read-back.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.T06AnimalProfileTest"`. Exit code `0`; saved animal details render accurately on the profile screen.
- **Proof.** Check `.verify-evidence/$VERIFY_RUN_ID/test-com.vghost.dairysathiapp.ui.AnimalFormAndPhotoTest.log` and `test-com.vghost.dairysathiapp.ui.T06AnimalProfileTest.log`.

## Gotchas

- `AnimalFormAndPhotoTest` uses Robolectric synthetic bitmaps — physical camera capture and hardware gallery picker require an explicit real-device check.
- Never use `OnConflictStrategy.REPLACE` on `animals` (breaks FK children); verify updates preserve lineage.
