---
name: dairy-vet-and-evp-safety
description: Hard veterinary milk withdrawal locks, quarantine sale/transfer locks, and NDDB Ethno-Veterinary Practice (EVP) safety rules for Dairy Sathi Kotlin domain and Room layers.
---

# Dairy Vet & EVP Safety Rules

Use when implementing or reviewing veterinary treatments, drug milk withdrawal (`દવા પ્રતિબંધ અવધિ`), Ethno-Veterinary Practices (EVP), or quarantine (`ક્વોરેન્ટાઇન`) workflows.

## Hard Safety Locks
1. **Active Drug Milk Withdrawal Lock**:
   - While `currentDate <= withdrawalEndDate`, commercial milk sales are **strictly blocked (`Sold = 0` enforced)**.
   - Any milk logged for that animal during active withdrawal MUST be routed to `Waste` (never sellable pool).
2. **Quarantine Lock**:
   - Any animal in `Quarantine` is **strictly blocked from sales, dispatches, or herd transfers** until quarantine is explicitly cleared.
3. **EVP vs. Allopathic Distinction**:
   - NDDB EVP preparations (zero/minimal residue) vs. allopathic antibiotics/anthelmintics (mandatory withdrawal days) must be tracked explicitly in `domain/`.
4. **Soft-Delete Preservation**:
   - Deleted animal/treatment records use a 30-day soft-delete window preserving lineage and audit history.

## References
- NDDB EVP & withdrawal reference table: `references/nddb-evp-formulary.json`
