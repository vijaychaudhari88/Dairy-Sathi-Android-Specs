# Barn UI, themes & locale

Verifies Dairy Sathi's barn ergonomics (`>= 60.dp`/`72.dp` targets, bottom-40% reach), `7:1` Sunlight Flat and `4:00 AM` Night Vision themes, `gu-IN`/`hi-IN`/`en-IN` localization, zero `ui/` color drift, and zero wireframe regressions across `w360dp` and `w412dp`.

## Sub-features

- `touch-target-floor` enforces `>= 60.dp` interactive targets and `72.dp` primary CTAs.
- `theme-contrast` verifies Sunlight Flat (`2.dp` borders, `0.dp` elevation) and `4:00 AM` Night Vision tokens.
- `indic-locale` verifies `gu-IN` / `hi-IN` / `en-IN` parity, `1.45x–1.6x` line-height, and zero raw English enum keys.
- `color-drift-gate` verifies zero hardcoded `Color(0x|Color.White|Color.Black` outside `theme/Color.kt`.

## How to get to it (user POV)

- Open `BarnRoutes.HOME` (KPI dashboard) and `BarnRoutes.SETTINGS` (theme & language toggle).
- Verify chrome across all 4 `MvpBottomNavDestinations` (`HOME`, `ANIMALS`, `BREEDING_HEALTH`, `SETTINGS`).

## Driving it with verify.sh

Preconditions:

- `verify.sh doctor` printed `DOCTOR=PASS`.
- No other `adev ./gradlew` process is running.

- **Static strings & color-drift gate.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh guardrails`. Exit code `0`; prints `COLOR_DRIFT=PASS` and `GUARDRAILS=PASS`.
- **Visual proof & locale suites.** Run sequentially (one at a time):
  - `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.BarnVisualProofTest"`
  - `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.BarnLocaleAndThemeTest"`
  - `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.health.Slice3BarnVisualProofTest"`
- **Proof.** Check `.verify-evidence/$VERIFY_RUN_ID/guardrails.log` and `test-*.log`.

## Gotchas

- Robolectric renders without a physical GPU or OLED display — `4:00 AM` Night Vision glare and real-sunlight readability still require human eyeball review on device.
- Keep `BarnTypography` using `@Composable @ReadOnlyComposable` getters reading `LocalBarnTypography.current`.
