# Field-First Design System v2 Tracer-Bullet Tickets (`docs/tickets/design-system-v2/`) — ARCHIVED

> **Status:** **COMPLETED & ARCHIVED** on `master` @ `aefa5dd` (2026-12-20; includes `c814ed8` Home layered flat design + `c0c6fec..63770c6`).  
> **Gate Verified:** `adev ./gradlew testDebugUnitTest --rerun-tasks --no-daemon` (`suites=38 tests=230 skipped=0 failures=0 errors=0`), `app-debug.apk` (`17,614,022` bytes), `6` `PENDING_DEVICE` handset checks waived for post-merge verification.  
> **Contracts:** [design-system-field-first-v2-contracts.md](../../designs/design-system-field-first-v2-contracts.md) | **Spec:** [design-system-field-first-v2.md](../../designs/design-system-field-first-v2.md)

Ordered for strict Phase 3 TDD (`RED → GREEN → REFACTOR`). Every ticket ends with sequential single-process verification (`adev ./gradlew testDebugUnitTest --no-daemon`, then `adev ./gradlew assembleDebug --no-daemon`).

## Dependency DAG & Order

| ID | Title | Commit | Prerequisites | Primary Layers | Latency / Invariant Gate |
|---|---|---|---|---|---|
| **Base** | Home Dashboard Layered Barn Flat Design | `c814ed8` | `643b7ad` | `ui/home/`, `ui/chrome/` | `#F1F5F9` canvas, `#FFFFFF` cards, semantic KPI tiles |
| **[T01](T01-domain-theme-models-and-clock.md)** | Pure Domain Theme Models & Injectable Schedule Clock | `c0c6fec` | None | `domain/`, `test/` | `ZERO_ANDROID_IMPORTS`; `04:00`/`06:00`/`20:00` boundaries; `nextBoundaryMillis >= 1_000L`; corrupt fallback |
| **[T02](T02-datastore-cache-scoped-dao-and-zero-flicker-boot.md)** | `BarnDisplayCache`, Column-Scoped Room `UPDATE`s & Zero-Flicker Boot | `1c0e82c` | `T01` | `data/`, `MainActivity`, `test/` | Zero `REPLACE` preference clobbering; `onboarding_completed` cached; `150ms` IO boot; `RECEIVER_NOT_EXPORTED`; `datastore-preferences:1.3.0` |
| **[T03](T03-fonts-and-modular-theme-tokens.md)** | Bundled `.ttf` Fonts & `Color`/`Typography`/`Dimens`/`Theme` Split | `21416e1` | `T01`, `T02` | `res/font/`, `ui/theme/`, `test/` | Complete M3 `ColorScheme`; `>= 7:1` AAA Sunlight/Night; strict `G=0, B=0` tint; API `29+` `CustomFallbackBuilder` + `Inter` `₹` fallback |
| **Probe** | Warmed Median Latency Harness (`n=11, warmup=3`) | `d219ffa`, `11aba5e` | `T03` | `app/src/test/data/` | Robolectric `min<10.0ms`, `median<20.0ms`, `max<250.0ms` (Phase 6: `4.884 / 8.632 / 22.915ms`) |
| **[T04](T04-chrome-haptics-scrims-and-color-drift-cleanup.md)** | `BarnScaffold`, `BarnHaptics`, `0.80f` Scrims & `ui/` Color Drift Cleanup | `cd72766` | `T02`, `T03` | `ui/chrome/`, `ui/navigation/`, `ui/*`, `AndroidManifest`, `test/` | Single bottom-padding rule; IME/Form nav auto-hide; `VibratorManager`; `SCHEMA_VERSION` footer; `0` inline `Color(...)` |
| **[T05](T05-settings-preview-quick-toggle-and-digit-cleanup.md)** | Unified `Settings > Language & Display`, Quick Switch & ASCII Digits | `7e4f58b` | `T02`, `T03`, `T04` | `ui/settings/`, `ui/chrome/`, `ui/i18n/`, `test/` | `< 100ms` live preview; `0` raw English keys in `gu-IN`/`hi-IN`; `23` Gujarati numeral lines converted to `0–9` |
| **[T06](T06-visual-proof-matrix-and-regression-ledger.md)** | Visual Proof Matrix (`w360dp`/`w412dp` × `1.0x/1.5x/2.0x`) & Test Ledger | `34b99ed` | `T01..T05` | `app/src/test/`, `ui/home/` | `UI_FLAT_OK`; `ZERO_ANDROID_IMPORTS`; uncached `--rerun-tasks` pass + `assembleDebug` |
| **P4 Fix** | Dynamic `BarnTypography`, `snapshotFlow` Reads, `1.8f` Reflow & Dialog Colors | `63770c6` | `T06` | `ui/theme/`, `MainActivity`, `ui/*`, `test/` | `@Composable @ReadOnlyComposable` getters; `resolveEffectiveLocale`; `7` `AlertDialog`s; `Clock` consistency |

## Phase 3 Pre-Implementation Approval Gates (All Completed)
1. **Clean Branch Isolation:** Branched `feat/design-system-field-first-v2` from `c814ed8`; merged combined stack to `master` @ `aefa5dd` and deleted both local branches with `-d`.
2. **Gradle Dependency Addition (`T02`):** Added `androidx.datastore:datastore-preferences:1.3.0` in `gradle/libs.versions.toml` and `app/build.gradle.kts`.
3. **Offline Font Binaries & Licenses (`T03`):** Bundled `10` static `.ttf` files (`2,238,584` B raw / `1,042,787` B deflated in APK) with `SIL OFL 1.1` license files in `docs/licenses/`.
4. **Manifest Permission (`T04`):** Added `<uses-permission android:name="android.permission.VIBRATE" />` to `app/src/main/AndroidManifest.xml`.
5. **Contract Docs Cobalt Amendment (`T03`):** Updated `#2563EB` → `#1E40AF` (`8.72:1` AAA) in `CONSTRAINTS.md` §6 and `.interface-design/system.md`.
