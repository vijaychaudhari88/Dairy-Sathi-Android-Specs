# T06: Visual Proof Matrix (`w360dp`/`w412dp` × `1.0x/1.5x/2.0x`) & Test Ledger

- **Prerequisites:** `T01`..`T05`
- **Contracts:** [design-system-field-first-v2-contracts.md](../../designs/design-system-field-first-v2-contracts.md) §5 & [design-system-field-first-v2.md](../../designs/design-system-field-first-v2.md) §6
- **Layers:** `app/src/test/java/com/vghost/dairysathiapp/`

## Exact Files to Touch
1. `app/src/test/java/com/vghost/dairysathiapp/ui/BarnLocaleAndThemeTest.kt` — update `:89-95` (`#F1F5F9` canvas, `#FFFFFF` `cardSurface`, `#1E40AF` `fabContainer`, `#111827` `primaryCtaContainer`), verify `:236` `BarnTestTags.DRAWER_FOOTER`, and add `BarnThemeMode.STANDARD` + `< 100ms` hot-swap proofs.
2. `app/src/test/java/com/vghost/dairysathiapp/ui/BarnVisualProofTest.kt` — update `:250` token assertions, preserve `1.45..1.60` Indic line-height proof on 5 core `BarnTypography` slots, add separate numeric-only (`heroKpi`/`kpiTileDigit` `1.25x`, `currencyMono` `1.40x`) checks, add **`2.0x` `fontScale`** proofs on `w360dp-h800dp-xhdpi` and `w412dp-h915dp-xxhdpi` (`FlowRow` wrapping, `1`-column KPI stack on `w360dp` at `2.0x`, `TextOverflow.Clip` non-truncating names/tags, clamped `12.sp/18.sp` nav labels, relative `>= 16.dp` FAB clearance), and verify `STANDARD` mode rendering.
3. *(Verify existing regression stability without unintended churn)* `HomeDashboardVisualCraftTest.kt`, `Slice2BarnVisualProofTest.kt`, `Slice3BarnVisualProofTest.kt`, `ProfileHomeAndSettingsTest.kt`, plus all remaining `BarnTheme` test suites (`15` files total).
4. Optional user-approved device smoke verification (`app-debug.apk` install + `logcat` error check; never run `adb` without explicit user permission).

## Strict `RED → GREEN → REFACTOR` Checklist
1. **RED:** Add failing v2 assertions in `BarnVisualProofTest` and `BarnLocaleAndThemeTest` covering `2.0x` `w360dp` `FlowRow`/KPI reflow, `STANDARD` mode tokens, `DrawerFooter` dynamic version text, `NightVisionRedTintFilter` zero G/B leakage, and ASCII `0–9` parity across `gu-IN`/`hi-IN`/`en-IN`.
2. **GREEN:** Ensure every ledger assertion (`§6.2`) passes cleanly with zero skipped/relaxed checks.
3. **REFACTOR:** Run full static & uncached Gradle suite gates (`Phase 4`/`Phase 6` readiness).

## Formal Invariants & Verification Gates
- `ZERO_ANDROID_IMPORTS` (`domain/`).
- `UI_FLAT_OK` (`0` `.px(` / `.shadow(` in `ui/`), `0` inline non-theme `Color(...)` drift in `ui/`, `0` `[૦-૯०-९]` digits in `app/src/`.
- Final uncached single-process verification:
  - `adev ./gradlew testDebugUnitTest --rerun-tasks --no-daemon` (`exit 0`, zero skipped/failing cases)
  - `adev ./gradlew assembleDebug --no-daemon` (`BUILD SUCCESSFUL`)

## Commit Message Template
```text
test(ui): update Design System v2 token assertions and add 3-mode 2.0x visual proof matrix
```
