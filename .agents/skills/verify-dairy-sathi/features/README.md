# Dairy Sathi verification map

Maintained source for verifying user-facing behavior in **Dairy Sathi** (`com.vghost.dairysathiapp`). Read this index before driving a feature, then follow the matching feature file.

## Baseline preconditions

- Run `export VERIFY_RUN_ID="$(date +%Y%m%d-%H%M%S)"` so evidence is grouped under `.verify-evidence/$VERIFY_RUN_ID/`.
- Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh doctor` and require `DOCTOR=PASS` (exit `0`).
- Run only **one** `adev ./gradlew ... --no-daemon` command at a time (single-process Gradle rule).
- Never invoke `adb`, `su`, `sudo`, or `rish` unless the user explicitly asks.
- Seed `FarmerEntity` before child FK rows in Room tests (enforced by each test class fixture).

## Driving conventions

- Drive Compose UI & Room persistence through `verify.sh drive-test "<FQCN>"`.
- Prefer semantic `testTag` handles (`AnimalFormTestTags`, `AnimalListTestTags`, `OfflineSearchTestTags`, `TrashTestTags`, `BarnTestTags`) and `BarnStrings` keys over coordinates.
- Capture both action and resulting state (UI assertions + Room row/draft read-back).
- Run `verify.sh cleanup` after each run; never delete `.verify-evidence/$VERIFY_RUN_ID/`.

## Proof and skip reporting

- Record exact command, exit code (`0`), and `.verify-evidence/$VERIFY_RUN_ID/*.log` path.
- Flag any real-device stand-in gap (camera hardware, biometric prompt, Maestro screenshot diff, `zipalign -v -c -P 16 4`) explicitly rather than marking it verified via Robolectric.

## Features

- [Animal master & photo](./animal-master.md) — create/edit animal, tag conflict, draft flush, photo EXIF/compression, animal profile.
- [Search & trash](./search-and-trash.md) — offline phonetic search overlay, list filtering, soft-delete trash & restore.
- [Breeding lifecycle](./breeding-lifecycle.md) — Heat (`વેતર`), AI, PD, Calving (`વિયાણ`), cattle `280d` vs buffalo `310d` gestation, male exclusions.
- [Health, withdrawal & quarantine](./health-withdrawal-quarantine.md) — treatments, milk withdrawal locks (`Sold = 0`), quarantine blocks, mastitis matrix, EVP guide.
- [Barn UI, themes & locale](./barn-ui-and-locale.md) — `60.dp`/`72.dp` targets, Sunlight Flat / `4:00 AM` Night Vision, `gu-IN`/`hi-IN`/`en-IN` hot-swap.
