---
name: dairy-herd-reproduction
description: Deterministic cattle (280d) and buffalo (310d) reproduction, heat (વેતર), AI, calving (વિયાણ), dry-off, and <30d cattle-only dehorning rules for Dairy Sathi Kotlin domain logic.
---

# Dairy Herd Reproduction Rules

Use when implementing or reviewing breeding, heat (`વેતર`), AI, pregnancy, calving (`વિયાણ`), dry-off, or calf dehorning logic in `domain/`.

## Mandatory Rules
1. **Species-Specific Gestation**:
   - **Cattle**: Standard `280` days; minimum viable `250` days (`< 250d` blocked/flagged as premature/invalid).
   - **Buffalo**: Standard `310` days; minimum viable `270` days (`< 270d` blocked/flagged as premature/invalid).
2. **Male Animal Exclusion**:
   - `Sex.MALE` is strictly blocked from Heat (`વેતર`), AI/Breeding, Pregnancy, Calving (`વિયાણ`), Dry-off, and Milking.
3. **Calf Dehorning Cap (`<30d` Cattle-Only)**:
   - Permitted **only** for `Species.CATTLE` calves with `ageDays < 30`.
   - Hard-blocked for `Species.BUFFALO` and any calf `>= 30` days.
4. **Deterministic Kotlin Only**:
   - All date arithmetic (`java.time.LocalDate.plusDays(...)`) lives in `domain/`. Never approximate or delegate to an LLM.

## References
- Breed & cycle lookup table: `references/nddb-breeds-and-cycles.json`
