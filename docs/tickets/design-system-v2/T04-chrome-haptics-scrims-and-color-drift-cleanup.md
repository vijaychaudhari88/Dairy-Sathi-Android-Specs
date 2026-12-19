# T04: `BarnScaffold`, `BarnHaptics`, `0.80f` Scrims & `ui/` Color Drift Cleanup

- **Prerequisites:** `T02`, `T03` + Phase 3 Gate #4 (`android.permission.VIBRATE` manifest approval)
- **Contracts:** [design-system-field-first-v2-contracts.md](../../designs/design-system-field-first-v2-contracts.md) §§3.2, 4.1–4.3, 5
- **Layers:** `AndroidManifest.xml`, `res/drawable/`, `ui/navigation/`, `ui/chrome/`, `ui/*`, `MainActivity.kt`, `app/src/test/`

## Exact Files to Touch
1. `app/src/main/AndroidManifest.xml` — add `<uses-permission android:name="android.permission.VIBRATE" />`.
2. `app/src/main/java/com/vghost/dairysathiapp/ui/chrome/BarnHaptics.kt` & `BarnSnackbarHost.kt` — `BarnHaptics` (`API 31+` `VibratorManager.defaultVibrator` + `API 26–30` fallback, `hasVibrator()` guard, `Reduce Motion` check) and mode-locked `BarnSnackbarHost`.
3. `app/src/main/java/com/vghost/dairysathiapp/ui/navigation/BarnNavGraph.kt` — extend `BottomNavDestination(selectedIcon, unselectedIcon)` using verified `material-icons-core` filled/outlined pairs (`Icons.Outlined.Home`, `Icons.AutoMirrored.Outlined.List`, `Icons.Outlined.FavoriteBorder`, `Icons.Outlined.Settings`) + `FullScreenFormRoutes`.
4. `app/src/main/java/com/vghost/dairysathiapp/ui/chrome/BarnScaffold.kt`:
   - `BarnTopHeader` (`statusBarsPadding()`, max `2` right slots).
   - `BarnBottomNavBar`: `WindowInsets.ime.getBottom(LocalDensity.current) > 0`, `FullScreenFormRoutes`, and media-viewer auto-hide; `12.sp/18.sp` (`1.50x`) `maxLines = 2`, `TextOverflow.Clip`, clamped `min(fontScale, 1.5f)` labels; selected/unselected icon pairs; `BarnHaptics.perform(..., TAP)` & `FAB_LONG_PRESS`.
   - `BarnNavigationDrawerContent`: tablet `320.dp` width hook (`screenWidthDp >= 600`), `BarnTestTags.DRAWER_FOOTER` (`Room v${DairySathiDatabase.SCHEMA_VERSION}` + `PackageManager` versionName via `runCatching`).
   - `ContextAwareFab` + `QuickActionsSheet` (`scrimColor = colors.modalScrim`, `colors.cardSurface`, `QuickActionCardMinHeight = 80.dp`).
5. Color drift cleanup across all `16` UI files (`HomeScreen.kt`, `AnimalFormScreen.kt`, `AnimalDetailScreen.kt`, `BreedingFormComponents.kt` `modalScrim`, `BreedingHubScreen.kt`, `HeatFormScreen.kt`, `AiFormScreen.kt`, `PdFormScreen.kt`, `CalvingFormScreen.kt`, `TreatmentScreens.kt`, `QuarantineAndWithdrawalComponents.kt`, `ProfileHealthCards.kt`, `MastitisMatrixScreen.kt`, `EvpFormularyScreen.kt` including `Color.White` at `:110`):
   - Remove `HomeScreen.kt:98` `104.dp` double-padding stack (`single bottom-padding rule`: root uses `Modifier.padding(innerPadding)` and inner scrollable uses `FabLarge + FabBarClearance = 80.dp`).
   - Fix `AnimalDetailScreen.kt:299,313` `Color(0xFFF59E0B)` text on light card (`2.15:1` fail) → `colors.cautionText`.
   - Add lightweight `<vector>` drawables (`res/drawable/`, `24.dp`, `2.dp` stroke) where core lacks semantic glyphs; zero `material-icons-extended`.
6. `app/src/test/java/com/vghost/dairysathiapp/ui/HapticsAndChromeTest.kt` + update `BarnLocaleAndThemeTest.kt:236` (`DRAWER_FOOTER`).

## Strict `RED → GREEN → REFACTOR` Checklist
1. **RED:** Write failing tests verifying `BarnHaptics` safe `hasVibrator() == false` no-op & `Reduce Motion` (`ANIMATOR_DURATION_SCALE == 0f`) handling, `BarnBottomNavBar` IME/form auto-hide + selected/unselected icon swap, dynamic drawer footer without `"schema_v3.2.0"`, and `QuickActionsSheet` `0.80f` `modalScrim`.
2. **GREEN:** Implement `BarnHaptics`, `BarnSnackbarHost`, `BarnNavGraph` icon pairs, `BarnScaffold` updates, and strip every inline `Color(0x...)` / `Color.White` / `Color.Black` across `ui/`.
3. **REFACTOR:** Run static `rg` scan proving `0` `.shadow(`, `0` `.px(`, and `0` non-theme `Color(0x|Color\.White|Color\.Black` literals outside `Color.kt`.

## Formal Invariants & Verification Gates
- `UI_FLAT_OK` (`0` `.shadow(` / `.px(` in `ui/`); `0.dp` elevation across all modes.
- `adev ./gradlew testDebugUnitTest --no-daemon` (`exit 0`) & `adev ./gradlew assembleDebug --no-daemon` (`BUILD SUCCESSFUL`).

## Commit Message Template
```text
feat(ui): update BarnScaffold chrome, BarnHaptics, 80% modal scrims, and eliminate inline Color literals
```
