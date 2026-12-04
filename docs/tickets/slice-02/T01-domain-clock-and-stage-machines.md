# T01: Pure Domain Models, `EffectiveUtcClock`, Daily Life Clock & Multi-Stage Machine

**Prerequisites:** None
**Contracts:** [slice-02-contracts.md §1.1–1.2](../../designs/slice-02-contracts.md#1-domain-contracts-comvghostdairysathiappdomain)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/domain/model/BreedingModels.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/EffectiveUtcClock.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/DailyLifeClock.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/ProductionStageMachine.kt`
- `app/src/test/java/com/vghost/dairysathiapp/domain/DailyLifeClockAndStageTest.kt`

## Formal Invariants & Verification
- **Zero Android/Room/Compose imports** in `domain/`.
- `EffectiveUtcClock`: `max(lastKnownServerNormalizedAtMs ?: 0L, anchorUtcMs + elapsedRealtimeDeltaMs)` prevents offline backward clock tampering.
- Exact integer `ageDays` gates: `CALF` `0–209d`, `WEANER` `210–394d`, `HEIFER`/`YOUNG_BULL` `395–729d`, `BULL` `>= 730d`; breeding floor `450d` (`15m`), milk floor `730d` (`24m`), `48m` (`1460d`) nulliparous `Heifer` advisory.
- `Heifer -> Adult` triggers exclusively on qualifying `CalvingRecord` (never age or positive PD alone).
- `ProductionStageMachine` enforces `MILKING ⊕ DRY` and `PREGNANT ⊕ OPEN ⊕ BARREN`, `milking_override` (`AUTO`/`YES`/`NO`), and Day `0..7` `RECENTLY_CALVED` read-time expiry.
