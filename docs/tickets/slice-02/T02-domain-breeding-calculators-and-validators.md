# T02: WMA Predictor, Night-Aware AI, 48h Proxy, 36h Auto-Fail, PD/Calving & Categories A–F

**Prerequisites:** `T01`
**Contracts:** [slice-02-contracts.md §1.3](../../designs/slice-02-contracts.md#13-breeding-ai-pd-calving--validation-contracts-domainrules)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/EstrusAndAiCalculator.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/PdAndBreedingKpiCalculator.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/CalvingDomainValidator.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/BreedingAlertEvaluator.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/BreedingValidationEngine.kt`
- `app/src/test/java/com/vghost/dairysathiapp/domain/BreedingCalculatorsAndValidatorsTest.kt`

## Formal Invariants & Verification
- WMA across last `3–5` intervals (`10..45d`, `<10d`/`>45d` excluded; `1.5x`/`1.0x`/`0.7x`/`0.5x`; `21d`/`22d` cold-start) + `Standing Heat + Mucus` → `STRONG`.
- Night-aware AI window (`19:00–06:00` shifts to `06:00–07:00 AM`); `Bull_ID == Animal.Sire_ID` inbreeding hard block.
- `48h` backward proxy heat (`AI - 12h`, clamped backward to `19:00` on `D-1`); `<36h` split-service merge vs. `>=36h` (`18+d` Cow / `20+d` Buffalo) auto-fail cascade.
- PD `<21d` hard block, `21–59d` Category B, `60–90d` optimal, `ECD = AI + 280d/310d`, `Dry_Target = ECD - 75d/90d`.
- Linked-AI calving `250–320d` Cow / `270–350d` Buffalo (`<250d`/`<270d` strictly Abortion/Loss); `>=240d` inter-calving guard; `Stillbirth + Prolapse` sets `skip_lactation_increment = true`; Day `14–29` Cattle-only dehorning (`UNKNOWN_REQUIRES_DOB` when `dobEpochDay == null`, hard-expires Day `30`).
- Categories A–F (`<=200`-char mandatory `override_reason` on all Category B warnings; `dehorning_records` marked Slice 3 forward-hook).
