# T01: Pure Domain Theme Models & Injectable Schedule Clock

- **Prerequisites:** None (first executable slice after Phase 3 branch isolation)
- **Contracts:** [design-system-field-first-v2-contracts.md](../../designs/design-system-field-first-v2-contracts.md) §1
- **Layers:** `domain/model/`, `domain/theme/`, `app/src/test/.../domain/`

## Exact Files to Touch
1. `app/src/main/java/com/vghost/dairysathiapp/domain/model/DomainModels.kt` *(or split `BarnThemeModels.kt` in `domain.model` package)* — add `BarnThemePreference` (`AUTO_SCHEDULE`, `SUNLIGHT_FLAT`, `NIGHT_VISION`, `STANDARD`) + `fromPersisted(raw)` (`"AUTO"` alias, `SUNLIGHT_FLAT` fallback); extend `BarnThemeMode` with `STANDARD` + `fromPersisted(raw)`.
2. `app/src/main/java/com/vghost/dairysathiapp/domain/theme/ThemeScheduleResolver.kt` — pure Kotlin schedule engine (`java.time.Clock`).
3. *(Minimal compile guard if `when (themeMode)` is exhaustive anywhere in `ui/theme/BarnTheme.kt` before `T03`)* Add `BarnThemeMode.STANDARD -> SunlightFlatColors` temporary branch until `T03` introduces `StandardColors`.
4. `app/src/test/java/com/vghost/dairysathiapp/domain/ThemeScheduleResolverTest.kt` — pure JVM JUnit suite.

## Strict `RED → GREEN → REFACTOR` Checklist
1. **RED:** Write failing `ThemeScheduleResolverTest` verifying:
   - `Clock.fixed` boundary minutes `03:59` (`STANDARD`), `04:00` (`NIGHT_VISION`), `05:59` (`NIGHT_VISION`), `06:00` (`SUNLIGHT_FLAT`), `19:59` (`SUNLIGHT_FLAT`), `20:00` (`STANDARD`), `23:59` (`STANDARD`).
   - Manual overrides (`SUNLIGHT_FLAT`, `NIGHT_VISION`, `STANDARD`) ignore clock hour.
   - `nextBoundaryMillis` returns exact duration to next transition across midnight (`23:59 -> 04:00`), DST transitions, and clamps `>= 1_000L` ms when `Duration < 1s`.
   - `BarnThemePreference.fromPersisted` handles `"AUTO_SCHEDULE"`, `"AUTO"`, whitespace/mixed-case, legacy `"SUNLIGHT_FLAT"`/`"NIGHT_VISION"`, and `null`/corrupt strings without throwing.
2. **GREEN:** Implement `BarnThemePreference`, `BarnThemeMode.STANDARD`, and `ThemeScheduleResolver`.
3. **REFACTOR:** Assert `ZERO_ANDROID_IMPORTS` across `app/src/main/java/com/vghost/dairysathiapp/domain/`.

## Formal Invariants & Verification Gates
- `ZERO_ANDROID_IMPORTS` in `domain/`.
- `adev ./gradlew testDebugUnitTest --no-daemon` (`exit 0`) & `adev ./gradlew assembleDebug --no-daemon` (`BUILD SUCCESSFUL`).

## Commit Message Template
```text
feat(domain): add BarnThemePreference, STANDARD mode, and clock ThemeScheduleResolver
```
