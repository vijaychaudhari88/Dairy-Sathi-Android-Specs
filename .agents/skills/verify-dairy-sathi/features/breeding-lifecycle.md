# Breeding lifecycle

Farmers record Heat (`વેતર`), AI, Pregnancy Diagnosis (PD), and Calving (`વિયાણ`) with deterministic cattle (`280d`/`250d`) vs buffalo (`310d`/`270d`) gestation math and strict male exclusions.

## Sub-features

- `heat-log` logs heat events on `BarnRoutes.HEAT_FORM` (blocked for `Sex.MALE`).
- `ai-record` logs AI events on `BarnRoutes.AI_FORM` and computes expected calving dates.
- `pd-record` updates pregnancy status on `BarnRoutes.PD_FORM`.
- `calving-record` records calving on `BarnRoutes.CALVING_FORM` and updates herd/lactation state.
- `e2e-breeding` chains Heat → AI → PD → Calving end to end against Room SQLite.

## How to get to it (user POV)

- Tap `log_heat` or `record_ai` quick actions on `BarnRoutes.HOME`.
- Open `BarnRoutes.BREEDING_HEALTH` → select `HEAT`, `AI`, `PD`, or `CALVING` section.

## Driving it with verify.sh

Preconditions:

- `verify.sh doctor` printed `DOCTOR=PASS`.
- No other `adev ./gradlew` process is running.

- **End-to-end breeding lifecycle.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.integration.Slice2EndToEndBreedingLifecycleTest"`. Exit code `0`.
- **Heat & AI forms.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.HeatAndAiFormsTest"`. Exit code `0`.
- **PD & Calving forms.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.PdAndCalvingFormsTest"`. Exit code `0`.
- **Proof.** Check `.verify-evidence/$VERIFY_RUN_ID/test-*.log` for each run.

## Gotchas

- Never substitute cattle `280d` gestation for buffalo `310d`, or allow `Sex.MALE` into breeding forms.
- Verify `dairy-herd-reproduction` rules and `formal-dairy-sathi` invariants whenever editing breeding domain logic.
