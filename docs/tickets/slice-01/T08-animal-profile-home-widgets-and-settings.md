# T08: 7-Card Animal Profile, 4 MVP Home Widgets, Core Settings & Read-Only Stubs

**Prerequisites:** T03, T04, T05, T06, T07
**Contracts:** [slice-01-contracts.md §4](../../designs/slice-01-contracts.md#4-ui-contracts-comvghostdairysathiappui)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/ui/animal/detail/AnimalDetailViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/animal/detail/AnimalDetailScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/home/HomeViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/home/HomeScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/settings/SettingsViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/settings/SettingsScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/stubs/ReadOnlySlice1StubScreens.kt` (`Breeding & Health` Tab 3 + Drawer `Breeding` / `Health` / `EVP Guide`)
- `app/src/test/java/com/vghost/dairysathiapp/ui/HomeWidgetsAndProfileLocksTest.kt`

## Formal Invariants & Verification
- **7-Card Profile:** Identity & Hero (`Name (Tag)`, Night Vision red-tint photo), Age & Acquisition (read-time `isGrandfathered`), Lineage (`mother_id`/`father_id`), Shed, Reproductive Status (hidden/blocked for `Sex.MALE`), Health & Safety Locks (Quarantine, Withdrawal `દવા પ્રતિબંધ અવધિ`, `<30d` Dehorning `UNKNOWN_REQUIRES_DOB` guard), Tag History & Activity Timeline. `ARCHIVED` animals are strictly read-only.
- **4 MVP Home Widgets:** Herd Demographic Census, Reproductive & Fertility Matrix (`MALE` excluded), Ranked Alerts Carousel (`AlertPrioritySorter` `Red -> Orange -> Yellow`), Chronological Recent Farm Activities Feed (`DD/MM/YYYY`).
- **Core Settings:** Farmer Profile, Sheds/Groups (soft-delete blocked if active animals assigned), Theme/Locale (`<100ms` hot-swap), FAB size, Form Mode, Quick Actions (`>= 3` pinned), PIN/Biometric & Backup/Restore controls.
- **Phase 3 Final Gate:** `adev ./gradlew testDebugUnitTest && adev ./gradlew assembleDebug` passes with zero errors.
