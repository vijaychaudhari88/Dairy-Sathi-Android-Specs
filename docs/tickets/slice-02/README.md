# Slice 2 Tracer-Bullet Tickets (`docs/tickets/slice-02/`)

> **Status:** **COMPLETED & ARCHIVED** (`T01`–`T08` merged to `master` @ `02d125b`; `139` uncached tests across `20` suites passing, `app-debug.apk` `14.3M`).
> **Contracts:** [slice-02-contracts.md](../../designs/slice-02-contracts.md).

Ordered for strict Phase 3 TDD (`RED → GREEN → REFACTOR`), ending every ticket with `adev ./gradlew testDebugUnitTest --no-daemon && adev ./gradlew assembleDebug --no-daemon`.

## Dependency DAG & Order

| ID | Title | Prerequisites | Primary Layers | Latency / Invariant Gate |
|---|---|---|---|---|
| **[T01](T01-domain-clock-and-stage-machines.md)** | Pure Domain Models, `EffectiveUtcClock`, Daily Life Clock & Multi-Stage Machine | None | `domain/`, `test/` | Zero Android imports; integer `ageDays` (`395d` Heifer, `450d` breeding, `730d` milk); `MILKING ⊕ DRY`, `PREGNANT ⊕ OPEN ⊕ BARREN`; `Heifer -> Adult` calving-only gate |
| **[T02](T02-domain-breeding-calculators-and-validators.md)** | WMA Predictor, Night-Aware AI, 48h Proxy, 36h Auto-Fail, PD/Calving & Categories A–F | `T01` | `domain/`, `test/` | `280d`/`310d` (`250–320d`/`270–350d` linked-AI calving, `<250d`/`<270d` abortion); `Bull_ID == Animal.Sire_ID` block; `19:00` backward proxy clamp; Day `14–29` Cattle-only dehorning |
| **[T03](T03-room-v4-migration-and-repositories.md)** | Room `v4` Migration (`PRE_ACTION` Backup), Entities/DAOs & Atomic `@Transaction` Repos | `T01`, `T02` | `data/`, `test/` | Pre-open WAL-checkpointed backup + SHA-256; partial unique indexes (`dimension`, `heat`, `ai`); twin `calf_details` orphan lock; `<10ms` writes; `financial_transactions` & `edit_history` |
| **[T04](T04-workmanager-daily-clock-and-integrity-audit.md)** | `02:00 AM` `WorkManager` Lifecycle Clock, 8-Category Integrity Audit & `730d` Archival | `T02`, `T03` | `services/`, `test/` | `50`-row chunked transactions + `yield()`; stale-launch `>24h` catch-up; Day-8 `RECENTLY_CALVED` & `is_grandfathered` ratchet; `farm_activities` logging |
| **[T05](T05-heat-and-ai-forms-ui.md)** | Heat & AI Quick/Detailed Forms, `48h` Proxy Heat Modal & `36h` Auto-Fail UI | `T02`, `T03` | `ui/`, `test/` | `72.dp` `#111827`/`#FFFFFF` CTAs (`#F59E0B`/`#000000` Night Vision); `FlowRow` `>=60.dp` Indic chips; `NonCancellable` `form_drafts` flush; zero blue/green in Night Vision |
| **[T06](T06-pd-and-calving-forms-ui.md)** | PD & Calving Forms, Twin Workflow, Newborn Creation & Neonatal Alert Chain UI | `T02`, `T03`, `T05` | `ui/`, `test/` | `<21d` PD block; `1–5` ease; `Calf1.Tag != Calf2.Tag`; `18h` Retained Placenta Red Alert 17; `gu-IN`/`hi-IN`/`en-IN` `BarnStrings` |
| **[T07](T07-breeding-hub-profile-card5-and-alerts.md)** | Tab 3 Breeding Hub KPIs, `[Mark as Barren]`, Profile Card 5 Timeline & Alerts | `T03`, `T04`, `T05`, `T06` | `ui/`, `test/` | `28.sp–32.sp` `Roboto Mono` `2×2` KPI tiles; `🤖 Auto` / `✓ Verified` badges; `AlertPrioritySorter` read-time parity; `Sex.MALE` exclusion |
| **[T08](T08-visual-proof-and-slice-integration-tests.md)** | Slice 2 Robolectric Visual Proof (`w360dp`/`w412dp` `1.0x`/`1.5x`) & E2E Integration Gate | `T01..T07` | `test/` | Zero clipped CTAs/chips; zero raw English enum keys in `gu-IN`/`hi-IN`; Migration `3 -> 4` + Category F cascade E2E pass |
