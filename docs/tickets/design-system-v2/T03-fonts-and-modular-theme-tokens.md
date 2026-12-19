# T03: Bundled `.ttf` Fonts & Modular `Color`/`Typography`/`Dimens`/`Theme` Split

- **Prerequisites:** `T01`, `T02` + Phase 3 Gates #3 (`.ttf` assets & licenses) & #5 (`CONSTRAINTS.md`/`system.md` `#1E40AF` amendment)
- **Contracts:** [design-system-field-first-v2-contracts.md](../../designs/design-system-field-first-v2-contracts.md) §3
- **Layers:** `app/src/main/res/font/`, `ui/theme/`, `CONSTRAINTS.md`, `.interface-design/system.md`, `app/src/test/`

## Exact Files to Touch
1. `app/src/main/res/font/` — bundle verified static weights (`inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf`, `inter_bold.ttf`, `roboto_mono_medium.ttf`, `roboto_mono_bold.ttf`, `noto_sans_gujarati_regular.ttf`, `noto_sans_gujarati_bold.ttf`, `noto_sans_devanagari_regular.ttf`, `noto_sans_devanagari_bold.ttf`) + `SIL OFL 1.1` / `Apache-2.0` license files (APK delta `~1.27 MB`, zero downloadable font providers).
2. `app/src/main/java/com/vghost/dairysathiapp/ui/theme/Color.kt` — `BarnColors`, `SunlightFlatColors`, `StandardColors`, `NightVisionColors`, `modalScrim` (`0.80f`), ITU-R BT.709 `NightVisionRedTintFilter` (`G=0`, `B=0`), and complete M3 `toMaterialColorScheme` (all slots including `tertiary*`, `inverseSurface`, `inverseOnSurface`, `inversePrimary`, `surfaceDim/Bright/Tint`, `scrim`).
3. `app/src/main/java/com/vghost/dairysathiapp/ui/theme/Typography.kt` — `BarnFontResolver` (API `29+` weight-keyed `Typeface.CustomFallbackBuilder` + API `26–28` / Robolectric `FontFamily.SansSerif`/`Monospace` safe fallback), `BarnTypography` (5 core slots at `1.50x` preserved + `heroKpi`/`kpiTileDigit`/`currencyMono` numeric-only + `pageTitle`/`sectionHeader`/`bodyMedium`/`buttonLabel`/`badgeLabel`), `toMaterialTypography`.
4. `app/src/main/java/com/vghost/dairysathiapp/ui/theme/Dimens.kt` — `BarnDimens` preserving legacy properties + adding `Space4..64`, `ListRowMinHeight = 72.dp`, `QuickActionCardMinHeight = 80.dp`, `FabBarClearance = 16.dp`, `InteractiveGap = 16.dp`, `DrawerTabletWidth = 320.dp`, `ZeroElevation = 0.dp`.
5. `app/src/main/java/com/vghost/dairysathiapp/ui/theme/Theme.kt` *(replaces monolithic `BarnTheme.kt`)* — `DairySathiTheme(...)` + backward-compatible `BarnTheme(...)` wrapper + `LocalBarnColors` + `LocalBarnTypography` + `LocalBarnDimens` + locked `LayoutDirection.Ltr`.
6. *(Upon Gate #5 user approval)* Reconcile `#2563EB` → `#1E40AF` in `CONSTRAINTS.md` §6 and `.interface-design/system.md`.
7. Update `SunlightFlatColors` assertions in `BarnLocaleAndThemeTest.kt` / `BarnVisualProofTest.kt` only if needed alongside token split (or complete full ledger update in `T06`), and create `app/src/test/java/com/vghost/dairysathiapp/ui/TypographyAndTintTest.kt`.

## Strict `RED → GREEN → REFACTOR` Checklist
1. **RED:** Write failing tests verifying:
   - Asset pre-flight checks (`res/font/` files readable, zero corrupted downloads).
   - `SunlightFlatColors.canvas == Color(0xFFF1F5F9)`, `fabContainer == Color(0xFF1E40AF)`, `primaryCtaContainer == Color(0xFF111827)`, `StandardColors` slots, `NightVisionColors` (`#000000`/`#1A0505`/`#260909`/`#FCA5A5`/`#F59E0B`), and M3 `inverseSurface`/`tertiary*` in `NIGHT_VISION` emit zero light-gray or pink defaults.
   - `NightVisionRedTintFilter` `ColorMatrix` coefficients strictly enforce `G` row `== 0f` and `B` row `== 0f`.
   - `BarnFontResolver` builds without crash on Robolectric, API 26–28, and API 29+.
2. **GREEN:** Add `.ttf` assets, `Color.kt`, `Typography.kt`, `Dimens.kt`, `Theme.kt`; delete redundant `BarnTheme.kt` once package symbols move cleanly.
3. **REFACTOR:** Confirm `0.dp` shadow (`UI_FLAT_OK`) across all 3 themes and verify `BarnVisualProofTest` typography ratios `1.45..1.60` stay green on core Indic slots.

## Formal Invariants & Verification Gates
- `UI_FLAT_OK`: zero `.shadow(` or `.px(` literals in `ui/theme/`.
- `adev ./gradlew testDebugUnitTest --no-daemon` (`exit 0`) & `adev ./gradlew assembleDebug --no-daemon` (`BUILD SUCCESSFUL`).

## Commit Message Template
```text
feat(ui): bundle offline fonts and split modular Color, Typography, Dimens, and DairySathiTheme
```
