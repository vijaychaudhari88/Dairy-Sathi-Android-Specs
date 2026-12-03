---
name: formal-dairy-sathi
description: Property-based and state-machine invariant verification (/formal-dairy-sathi) for Dairy Sathi biological locks, withdrawal blocks, quarantine, soft-delete lineage, and integer ledger conservation.
---

# Formal Dairy Sathi (`/formal-dairy-sathi`)

Use when implementing or modifying high-cost invariants in `domain/` or Room `data/`. Every invariant below MUST be backed by deterministic Kotlin unit/property tests that fail if the invariant is violated.

## Non-Negotiable Invariants
1. **Species Gestation Bounds**:
   - `CATTLE`: `expectedCalving = breedingDate.plusDays(280)`, reject/flag `< 250` days.
   - `BUFFALO`: `expectedCalving = breedingDate.plusDays(310)`, reject/flag `< 270` days.
2. **Calf Dehorning Cap**:
   - Allowed iff `species == CATTLE && ageDays < 30`. Always rejected for `BUFFALO` or `ageDays >= 30`.
3. **Male Animal Exclusion**:
   - `Sex.MALE` rejected for Heat (`વેતર`), AI/Breeding, Pregnancy, Calving (`વિયાણ`), Dry-off, and Milking.
4. **Active Drug Withdrawal Lock**:
   - `currentDate <= withdrawalEndDate` enforces `Sold == 0` and routes yield to `Waste`.
5. **Quarantine Lock**:
   - `isQuarantined == true` blocks all sale, dispatch, and herd transfer state transitions.
6. **Soft-Delete Lineage Preservation**:
   - 30-day soft-delete never orphans parent/offspring lineage links.
7. **Integer Conservation**:
   - Milk allocation (`Total == Sold + Calf + Waste + Home`, all `>= 0` mL) and accounting (`Long` paise) hold exactly under arbitrary valid inputs.
