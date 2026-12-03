# T01: Pure Domain Models, Biological Locks, Phonetic Matcher & Formatters

**Prerequisites:** None
**Contracts:** [slice-01-contracts.md §1](../../designs/slice-01-contracts.md#1-domain-contracts-comvghostdairysathiappdomain)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/domain/model/DomainModels.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/AnimalDomainRules.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/AlertPrioritySorter.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/IndianLocaleFormatter.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/PhoneticSearchMatcher.kt`
- `app/src/main/java/com/vghost/dairysathiapp/domain/rules/PinSecurityPolicy.kt`
- `app/src/test/java/com/vghost/dairysathiapp/domain/AnimalDomainRulesTest.kt`
- `app/src/test/java/com/vghost/dairysathiapp/domain/PhoneticAndFormatterTest.kt`

## Formal Invariants & Verification
- **Zero Android/Room imports** in `domain/`.
- `Species.COW` (`280d`/`250d`) vs. `Species.BUFFALO` (`310d`/`270d`).
- `evaluateDehorningEligibility`: `BUFFALO` -> `BLOCKED_BUFFALO`; `dobEpochDay == null` -> `UNKNOWN_REQUIRES_DOB`; `ageDays >= 30` -> `BLOCKED_AGE_OVER_30D`; `< 30` -> `ELIGIBLE`.
- `Sex.MALE` forces `reproStatus == null`.
- `isGrandfathered`: `storedFlag || (acquisitionType == PURCHASED && purchaseDateEpochDay != null && currentEpochDay >= purchaseDateEpochDay + 7)`.
- `AlertPrioritySorter`: `(severity.rank ASC, dueOrExpiryEpochDay ASC, animalName ASC, animalId ASC)`.
- `IndianLocaleFormatter`: `Long` paise -> `₹1,50,000` (0 & negative safe), `DD/MM/YYYY`.
- `PinSecurityPolicy`: PBKDF2/SHA-256 verify + 5-fail `30s` lockout state machine.
