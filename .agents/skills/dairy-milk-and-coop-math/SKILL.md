---
name: dairy-milk-and-coop-math
description: Sold-first reverse milk allocation (Home = Total - Sold - Calf - Waste), cooperative fat/SNF payout math, and integer mL/paise conservation rules in Kotlin domain/.
---

# Dairy Milk & Cooperative Math

Use when implementing or reviewing milking logs, milk allocation, or cooperative fat/SNF rate calculations in `domain/`.

## Mandatory Rules
1. **Sold-First Reverse Allocation**:
   ```text
   Home = Total - Sold - Calf - Waste
   ```
   - All components MUST be `>= 0` (prefer integer milliliters `Long` in `domain/` to eliminate floating-point drift).
   - `Sold + Calf + Waste <= Total` MUST hold so `Home >= 0`.
2. **Withdrawal Enforcement**:
   - If the animal has an active drug milk withdrawal (`currentDate <= withdrawalEndDate`), `Sold` MUST be `0`; milk is routed to `Waste`.
3. **Male Exclusion**:
   - `Sex.MALE` cannot have milking sessions logged.
4. **Cooperative Fat/SNF Payouts**:
   - Compute payouts deterministically in `domain/` using integer paise (`Long`) and round only at final display formatting (`₹1,50,000`).
