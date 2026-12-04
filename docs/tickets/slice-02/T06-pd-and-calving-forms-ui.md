# T06: PD & Calving Forms, Twin Workflow, Newborn Creation & Neonatal Alert Chain UI

**Prerequisites:** `T02`, `T03`, `T05`
**Contracts:** [slice-02-contracts.md §4](../../designs/slice-02-contracts.md#4-ui-mvi--compose-test-tag-contracts-comvghostdairysathiappui)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/PdFormScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/PdFormViewModel.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/CalvingFormScreen.kt`
- `app/src/main/java/com/vghost/dairysathiapp/ui/breeding/CalvingFormViewModel.kt`
- `app/src/test/java/com/vghost/dairysathiapp/ui/PdAndCalvingFormTest.kt`

## Formal Invariants & Verification
- `PD_FORM_*`: `<21d` hard block, `21–59d` Category B mandatory `<=200`-char `override_reason`, `60–90d` optimal, vet-editable `ECD` (`+280d`/`+310d`) and read-only `dry_date` (`ECD - 75d`/`-90d`).
- `CALVING_FORM_*`: `NORMAL` / `ASSISTED` / `C_SECTION` conditional fields, `1–5` ease chips, complications multi-select (Retained Placenta `12h` / `18h` Red Alert 17, Uterine Prolapse emergency), `SINGLE` vs. `TWIN` (`Calf1.Tag != Calf2.Tag`), Stillbirth / Stillbirth+Prolapse (`skip_lactation_increment = true`) / `<250d`/`<270d` Abortion routing, and atomic newborn creation (`[MotherName]-C[Lactation#]`).
- `72.dp` `#111827`/`#FFFFFF` CTAs, `FlowRow` Indic chips, `NonCancellable` draft flush, Night Vision `#1A0505` banners.
