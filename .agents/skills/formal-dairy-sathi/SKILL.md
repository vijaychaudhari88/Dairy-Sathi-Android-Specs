---
name: formal-dairy-sathi
description: "Formal property-based and exhaustive invariant verification (/formal-dairy-sathi) for Dairy Sathi's highest-cost domain safety locks: milk withdrawal monotonicity, quarantine herd-exit blocks, cattle-only <30d dehorning, male exclusions, species gestation bounds, and exact integer paise conservation. Use whenever editing domain/health/, domain/finance/, or domain/rules/."
---

# Formal Dairy Sathi (`/formal-dairy-sathi`)

Exhaustive and seeded property-based verification running directly against the **real Kotlin `domain/` code** (zero hand-modeled drift).

## Why This Tool

No SMT solver (`z3`), proof assistant (`lean`/`lake`), TLA+ model checker (`tlc`), or `jqwik` dependency is installed in this Android ARM64 Termux environment (`java`/`javac` are managed by `adev`). Running **deterministic exhaustive + fixed-seed (`0xDA15A71L`) property tests** via JUnit (`adev ./gradlew testDebugUnitTest`) executes against the exact compiled Kotlin functions with zero extra dependencies and completes in one fast command.

## Coverage Record & Sync Commit

- **Last confirmed sync commit:** `33474db591588a76e38fefe64b10cb9bebbdc024`
- **Covered files & functions:**
  - `app/src/main/java/com/vghost/dairysathiapp/domain/health/ClinicalAndSafetyEngines.kt` (`WithdrawalCalculator.computeMonotonicEndEpochDay`, `WithdrawalCalculator.isWithdrawalActive`, `QuarantineGuard.canExitHerd`)
  - `app/src/main/java/com/vghost/dairysathiapp/domain/health/PreventiveCareValidators.kt` (`DehorningValidator.checkEligibility`)
  - `app/src/main/java/com/vghost/dairysathiapp/domain/rules/AnimalDomainRules.kt` (`evaluateDehorningEligibility`, `isUnderActiveWithdrawal`, `isMilkSaleAllowed`, `isSaleOrTransferAllowed`, `normalizeReproStatus`, `isFemaleWorkflowAllowed`, `expectedCalvingEpochDay`, `isViableGestation`)
  - `app/src/main/java/com/vghost/dairysathiapp/domain/finance/BatchPaiseAllocator.kt` (`split`)
- **Executable proof:** `app/src/test/java/com/vghost/dairysathiapp/domain/formal/FormalSafetyInvariantsTest.kt`

Move the **Last confirmed sync commit** forward **only after** confirming the invariants still match the code at the new commit and re-running the command below.

## Properties Verified (Plain Words) & Scope Bounds

1. **Dehorning Cap (`AnimalDomainRules` vs `DehorningValidator`)** — *Harm:* buffaloes or calves `>= 30` days old could be subjected to unsafe/prohibited dehorning.
   - *Scope:* exhaustive over `Species × alreadyDehorned × ageDays (-5..45)` + `null` DOB. Parity between `AnimalDomainRules` and `DehorningValidator` is enforced for `ageDays >= 0` (see Open Finding #1 below).
2. **Withdrawal Monotonicity & Commercial Sale Lock** — *Harm:* a shorter follow-up treatment could clear an active drug milk withdrawal early, letting antibiotic-contaminated milk be sold.
   - *Scope:* `2,000` seeded multi-step chains (`1..7` treatments, `treatmentEpochDay in 0..39_999`, `withdrawalDays in -3..60`), checking monotonicity and `isMilkSaleAllowed == false` on `end` and `true` on `end + 1`.
3. **Quarantine Lock** — *Harm:* a quarantined sick animal could be sold or transferred to another herd.
   - *Scope:* exhaustive over `isQuarantined × {SOLD, TRANSFERRED, DIED, EUTHANIZED, CULLED, OTHER, ""}`.
4. **Integer Paise Conservation & Fairness** — *Harm:* rounding errors during batch vaccination/deworming cost splits could silently lose or invent paise.
   - *Scope:* boundary totals (`0`, `1`, `2`, `99`, `100`, `101`, `9_999`, `Long.MAX_VALUE / 4`) + `2,000` seeded `(total in 0..100_000_000, count in 1..199)`.
5. **Male Exclusion & Species Gestation Bounds** — *Harm:* male animals could enter heat/AI/calving/milking flows, or buffalo gestation (`310d`/`270d`) could be miscomputed as cattle (`280d`/`250d`).
   - *Scope:* exhaustive over `Species × Sex × delta (240..320)`.

## Open Findings (Unfixed — Do Not Weaken Properties)

1. **`DehorningValidator.checkEligibility` negative-age & `Int`-overflow bug** (`PreventiveCareValidators.kt:126-128`):
   - Counterexample 1: `COW, dobEpochDay = 10_000L, referenceEpochDay = 9_999L, alreadyDehorned = false` → returns **`ELIGIBLE`**, whereas `AnimalDomainRules.evaluateDehorningEligibility` returns **`BLOCKED_AGE_OVER_30D`** (`(ref - dob) in 0L until 30L`).
   - Counterexample 2: `(referenceEpochDay - dobEpochDay).toInt()` truncates `Long` deltas `>= 2^31` to negative `Int`, which also evaluates `< 30` → **`ELIGIBLE`**.
2. **`WithdrawalCalculator.computeMonotonicEndEpochDay` pre-1970 clamp** (`ClinicalAndSafetyEngines.kt:71`):
   - `maxOf(existingEndEpochDay ?: 0L, treatmentEpochDay + withdrawalDays)` clamps `treatmentEpochDay + withdrawalDays < 0L` up to `0L` (1970-01-01) when `existingEndEpochDay == null`. Harmless for modern dates (`>= 0L`), but violates exactness for negative epoch days.

## How to Run (One Command, Single-Process Gradle)

```bash
adev ./gradlew testDebugUnitTest --tests "com.vghost.dairysathiapp.domain.formal.FormalSafetyInvariantsTest" --no-daemon
```

Or via `verify-dairy-sathi`:

```bash
bash .agents/skills/verify-dairy-sathi/helpers/verify.sh drive-test "com.vghost.dairysathiapp.domain.formal.FormalSafetyInvariantsTest"
```

## Interpreting Failures & Updating

- **Real bug vs. test error:** If any invariant fails, print the exact counterexample (`iter`, `species`, `ageDays`, `total`, `count`) and replay it against the covered Kotlin function directly. Never loosen an invariant to turn a real bug green.
- **When changing covered code:** Re-run the command above, inspect any new domain branches (`VaccinationValidator`, `DewormingValidator`, `EvpSafetyGate`, `ProductionStageMachine`), add matching properties, and update **Last confirmed sync commit**.
- **What is NOT covered:** Room DB concurrency/WAL transactions, coroutine race ordering (would need TLA+ / `statechart` if multi-writer sync is added), `VaccinationValidator`/`DewormingValidator`/`EvpSafetyGate` full branch sweeps, and milk reverse allocation (`Total = Sold + Calf + Waste + Home`) once Slice 4 lands.

For bringing this skill back in line after edits that skipped re-verification, run `maintain-formal-verification-skill`.
