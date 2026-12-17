# Slice 3 Tracer-Bullet Tickets (`docs/tickets/slice-03/`)

> **Status:** COMPLETED & ARCHIVED on `master` (`82bd535` merge, `ada4669` `progress.md`)  
> **Verification:** `184` tests across `30` suites (`0` failed, `0` errors, `0` skipped); `app-debug.apk` (`14.5M`); `ZERO_ANDROID_IMPORTS` (`domain/`); `UI_FLAT_OK` (`ui/`)  
> **Contracts:** [slice-03-contracts.md](../../designs/slice-03-contracts.md) | **Spec:** [slice-03-veterinary-health-and-evp.md](../../designs/slice-03-veterinary-health-and-evp.md)

Ordered for strict Phase 3 TDD (`RED → GREEN → REFACTOR`), ending every ticket with `adev ./gradlew testDebugUnitTest --no-daemon && adev ./gradlew assembleDebug --no-daemon`.

## Dependency DAG & Order

| ID | Title | Prerequisites | Primary Layers | Latency / Invariant Gate |
|---|---|---|---|---|
| **[T01](T01.md)** | Pure Kotlin `domain/` Health, Withdrawal, Quarantine, Mastitis, EVP & Paise Engines | None | `domain/`, `test/` | `ZERO_ANDROID_IMPORTS`; `<30d` Cattle-only dehorning; Brucellosis `120–240d` female-only; PPR Buffalo-only; `0–100` `HealthScoreCalculator` cold-start; monotonic withdrawal |
| **[T02](T02.md)** | Room `v4 -> v5` Entities, `farmer_id`-Scoped DAOs, `Migration4To5` & WAL Guard | `T01` | `data/local/`, `test/` | Pre-open `PRAGMA wal_checkpoint(FULL)` + SHA-256 `PRE_ACTION` backup; `PRAGMA table_info(animals)`; `farmer_id` on every `getById` & list query; `ABORT` + `@Update`; `ksp(...)` |
| **[T03](T03.md)** | Atomic `@Transaction` Repositories, Batch Paise Ledger & Retroactive Cascades | `T01`, `T02` | `data/repository/`, `test/` | `BatchPaiseAllocator` remainder-safe `EXPENSE` (`is_auto_generated = 1`); active withdrawal deletion lock; `DIED`/`EUTHANIZED` -> `DECEASED` cascade |
| **[T04](T04.md)** | Health Alerts `6, 7, 9, 12, 13, 14`, Withdrawal Release & `02:00 AM` `WorkManager` | `T01..T03` | `domain/`, `services/`, `test/` | `50`-row chunked transactions + `yield()`; `>24h` stale-launch catch-up; `Alert 12` suppressed if `dob == null`; reuse `v4` `data_integrity_log` |
| **[T05](T05.md)** | Tab 3 Health Hub, Vaccination/Deworming/Dehorning Forms & Registers | `T03`, `T04` | `ui/`, `test/` | `UI_FLAT_OK` (`0` `.px(`/`.shadow(`); `>=60.dp` targets; `>=72.dp` `#111827`/`#FFFFFF` CTAs; `4:00 AM` Night Vision; dual deworming timelines |
| **[T06](T06.md)** | Clinical Treatment Form, Biosecurity Quarantine & Milk Withdrawal Sale Lock | `T03`, `T04` | `ui/`, `test/` | `Sold = 0` hard lock; `Waste` default + gated `Calf` override audit; pinned Red Withdrawal Banner; `☣️ QUARANTINE` `SOLD`/`TRANSFERRED` lock |
| **[T07](T07.md)** | 4-Quarter Mastitis Matrix & NDDB EVP First-Aid Formulary + Red-Flag Gate | `T03`, `T04` | `services/`, `ui/`, `test/` | `LF/RF/LH/RH` + `CMTScore`; `evp_disclaimer_acknowledged` modal; Category A EVP exclusions; `24–48h` timer & Red-Flag emergency banner |
| **[T08](T08.md)** | Profile Card 1 & Card 5 Timeline, `BarnStrings` Parity & Robolectric Visual Proof | `T01..T07` | `ui/`, `test/` | `w360dp`/`w412dp` (`1.0x`/`1.5x` font) Robolectric visual proof; zero clipped CTAs/chips; zero raw English enum keys in `gu-IN`/`hi-IN` |

## Verified Drift & Slice 4 Entry Follow-Ups
1. **Profile Card 1 Live `healthScore` Binding (`AnimalDetailScreen.kt`):** Currently passes `healthScore = 100` placeholder; wire live `AnimalEntity.healthScore` and `HealthRepository` timeline `Flow` into `AnimalDetailViewModel` / `AnimalDetailScreen` at Slice 4 entry.
2. **Tab 3 Sub-Route Destination Wiring (`MainActivity.kt`):** `HealthHubSectionContent` is wired into `BarnRoutes.BREEDING_HEALTH`; wire dedicated full-screen `NavHost` routes for the 6 quick-entry destinations (`Vaccination`, `Deworming`, `Dehorning`, `Treatment`, `Mastitis Matrix`, `NDDB EVP Guide`) alongside Slice 4 navigation.
3. **`v4 -> v5` Schema Parity:** Confirmed `5.json` matches `slice-03-contracts.md` (`withdrawal_end_epoch_day`, `economic_flag` preserved; `data_integrity_log` reused; 6 new `v5` tables with `farmer_id` indexes).
