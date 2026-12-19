# T05: Unified `Settings > Language & Display`, Quick Switch & ASCII Digit Cleanup

- **Prerequisites:** `T02`, `T03`, `T04`
- **Contracts:** [design-system-field-first-v2-contracts.md](../../designs/design-system-field-first-v2-contracts.md) §4.4 & [design-system-field-first-v2.md](../../designs/design-system-field-first-v2.md) §§4.3, 5.4
- **Layers:** `ui/settings/`, `ui/chrome/`, `ui/i18n/`, `MainActivity.kt`, `app/src/test/`

## Exact Files to Touch
1. `app/src/main/java/com/vghost/dairysathiapp/ui/i18n/BarnStrings.kt`:
   - Add localized keys for `Settings > Language & Display` (`Auto (Clock)`, `Sunlight`, `Night Vision`, `Standard`, schedule hint `04:00–05:59 / 06:00–19:59 / 20:00–03:59`, `Live Preview`, `FAB Size`, `Form Mode`, `Pinned Quick Actions (min 3)`, Drawer theme switch labels) across `gu-IN`, `hi-IN`, and `en-IN`.
   - Convert all **`23`** Gujarati-numeral lines (`[૦-૯]`) to ASCII digits `0–9` (`<30દિ શિંગડા`, `30-દિવસ`, `06:00–07:00`, etc.) while keeping Gujarati words untouched.
   - Update `BarnText` `"EN"` chip wrapping inside `FlowRow` when `fontScale >= 1.5f`.
2. `app/src/main/java/com/vghost/dairysathiapp/ui/settings/SettingsViewModel.kt` & `SettingsScreen.kt`:
   - Replace `SettingsAction.SetTheme(BarnThemeMode)` with `SettingsAction.SetTheme(val preference: BarnThemePreference)` wired through `DisplayPreferenceStore`.
   - Localize every raw English string in `SettingsTestTags.SECTION_APPEARANCE` (`"Theme, Language & Controls"`, `mode.name`, `loc.tag`, `"FAB: ..."`, `"Form: ..."`, pinned action IDs).
   - Render `FlowRow` theme preference chips (`>= 60.dp`, solid inverted active `✓`) + embedded **`< 100ms` Live Preview Card** (ear-tag `GJ-18-042` `tagMono`, `₹1,50,000` `currencyMono`, `12` `kpiTileDigit`, localized semantic badge `BarnText`).
3. `app/src/main/java/com/vghost/dairysathiapp/ui/chrome/BarnScaffold.kt` & `MainActivity.kt` — wire compact `FlowRow` `Auto / Sun / Night / Std` quick theme switch into `BarnNavigationDrawerContent` header and `QuickActionsSheet`, persisting synchronously through `DisplayPreferenceStore`.
4. Update `ProfileHomeAndSettingsTest.kt` (`:383`) and add Settings preview + Drawer quick toggle + ASCII `0–9` string checks.

## Strict `RED → GREEN → REFACTOR` Checklist
1. **RED:** Write failing tests verifying zero raw English enum keys (`AUTO_SCHEDULE`, `SUNLIGHT_FLAT`, `mode.name`, `loc.tag`) inside `SettingsTestTags.SECTION_APPEARANCE` under `gu-IN`/`hi-IN`, `< 100ms` live preview updates on chip click, Drawer quick theme switch persistence, `"EN"` badge wrapping without overlap at `1.5x`/`2.0x`, and `0` `[૦-૯०-९]` characters in `BarnStrings.kt`.
2. **GREEN:** Add localized `BarnStrings` keys, convert the `23` Gujarati numeral lines to `0–9`, refactor `SettingsScreen` / `SettingsViewModel`, and wire Drawer/`QuickActionsSheet` toggles.
3. **REFACTOR:** Confirm `SettingsTestTags.SECTION_APPEARANCE` & `SECTION_PROFILE..BACKUP` stability and `IndianLocaleFormatter` digit parity.

## Formal Invariants & Verification Gates
- `0` Gujarati/Devanagari digit characters (`[૦-૯०-९]`) across `app/src/main/` & `app/src/test/`.
- Hot-swap recomposition `< 100ms` without recreating `MainActivity`.
- `adev ./gradlew testDebugUnitTest --no-daemon` (`exit 0`) & `adev ./gradlew assembleDebug --no-daemon` (`BUILD SUCCESSFUL`).

## Commit Message Template
```text
feat(settings,i18n): localize Settings > Language & Display, add live preview, quick toggle, and ASCII digits
```
