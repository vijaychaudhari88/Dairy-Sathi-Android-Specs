# Health, withdrawal & quarantine

Farmers log clinical treatments, mastitis matrix checks, preventive health batches, and NDDB Ethno-Veterinary Practice (EVP) remedies while enforcing hard milk withdrawal (`Sold = 0`) and quarantine locks.

## Sub-features

- `treatment-withdrawal` saves clinical treatments and blocks delete/sale while `currentDate <= withdrawalEndDate`.
- `quarantine-lock` blocks sale, dispatch, and herd transfer for quarantined animals.
- `mastitis-matrix` captures quarter-level mastitis findings.
- `evp-guide` displays offline EVP guidance on `BarnRoutes.EVP_GUIDE`.
- `preventive-health` logs vaccination, deworming, and cattle-only `<30d` dehorning.

## How to get to it (user POV)

- Open `BarnRoutes.BREEDING_HEALTH` → select `VACCINATION`, `DEWORMING`, `DEHORNING`, `CLINICAL_TREATMENT`, or `MASTITIS_MATRIX`.
- Navigate to `BarnRoutes.EVP_GUIDE` for NDDB Ethno-Veterinary Practice reference.

## Driving it with verify.sh

Preconditions:

- `verify.sh doctor` printed `DOCTOR=PASS`.
- No other `adev ./gradlew` process is running.

- **Treatment, quarantine & withdrawal UI.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.health.TreatmentQuarantineAndWithdrawalTest"`. Exit code `0`; asserts `WITHDRAWAL_ACTIVE_DELETE_BLOCKED` and disabled controls under active lock.
- **Mastitis & EVP.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.health.MastitisAndEvpScreenTest"`. Exit code `0`.
- **Preventive health.** Run `bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.ui.health.PreventiveHealthViewModelAndUiTest"`. Exit code `0`.
- **Proof.** Check `.verify-evidence/$VERIFY_RUN_ID/test-com.vghost.dairysathiapp.ui.health.*.log`.

## Gotchas

- `TreatmentQuarantineAndWithdrawalTest` uses `FakeClinicalHealthRepository` for UI assertions — pair with full `verify.sh drive-all` so Room DAO/migration tests also execute.
- Dehorning is strictly **cattle-only** and **`ageDays < 30`**. Never weaken withdrawal or quarantine checks.
