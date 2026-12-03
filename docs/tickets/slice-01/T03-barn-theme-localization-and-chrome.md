# T03: Barn Themes (`7:1` Sunlight / Night Vision), `<100ms` `gu-IN` Cascade & Chrome

**Prerequisites:** T01, T02
**Contracts:** [slice-01-contracts.md §4.1](../../designs/slice-01-contracts.md#41-barn-theme--chrome-scaffolding)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/ui/theme/BarnTheme.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/i18n/BarnStrings.kt` (Gujarati `gu-IN` -> Hindi `hi-IN` -> English `en-IN` + inline `"EN"` badge)
- `app/src/main/java/com/vghost/dairysathiapp/ui/chrome/BarnScaffold.kt` (`60.dp` Top Header, `56.dp` 4-tab Bottom Nav, `280.dp` Drawer, `56.dp`/`64.dp` FAB)
- `app/src/main/java/com/vghost/dairysathiapp/ui/navigation/BarnNavGraph.kt`
- `app/src/test/java/com/vghost/dairysathiapp/ui/BarnLocaleAndThemeTest.kt`

## Formal Invariants & Latency Budgets
- `< 100ms` hot-swap for theme and locale via `StateFlow<UserPreferences>` + `CompositionLocalProvider` (no `Activity` recreate).
- `SUNLIGHT_FLAT`: `#FFFFFF` canvas, `#F8FAFC` cards, `#111827`/`#374151` text (no light gray), `1.dp`/`2.dp` borders, `0.dp` elevation.
- `NIGHT_VISION`: `#000000` canvas, `#1A0505` cards, `#7F1D1D` borders, `#FCA5A5` text (`>= 7:1`), `#F59E0B` amber FAB, red-tint `ColorFilter`, zero blue/white light.
- `LTR` locked, `1.45x–1.6x` line-height, `+30%` horizontal buffer, `>= 60.dp` touch targets.
- Top Header max `2` right slots (`Search` + `Bell/Overflow`), zero language toggle in header; Bottom Nav `List<BottomNavDestination>` (4 MVP tabs, V2 Tab-5 ready), `16.dp` FAB clearance, `1s` long-press (`50ms` haptic) Quick Actions (`>= 3` pinned).
