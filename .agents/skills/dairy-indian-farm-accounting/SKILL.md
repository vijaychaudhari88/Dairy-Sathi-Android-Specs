---
name: dairy-indian-farm-accounting
description: Integer paise ledger conservation, Indian ₹ lakhs/crores grouping (₹1,50,000), DD/MM/YYYY date formatting, and metric units (L, kg) for Dairy Sathi.
---

# Dairy Indian Farm Accounting

Use when implementing or reviewing ledger entries, feed/vet expenses, milk revenue, or Indian locale formatters in `domain/` or `ui/`.

## Mandatory Rules
1. **Integer Paise Precision**:
   - Store and sum all monetary values as integer paise (`Long`) in `domain/` and Room entities. Never use `Float` or `Double` for currency.
2. **Indian Numbering & Locale Formats**:
   - Currency: `₹` with Indian lakhs/crores grouping (e.g., `₹1,50,000`, `₹12,34,567.50`).
   - Dates: `DD/MM/YYYY` across all screens, exports, and validations.
   - Units: Metric only (`L` for milk/liquids, `kg` for feed/weight).
3. **Ledger Conservation**:
   - Net balance = `Total Income (paise) - Total Expense (paise)` with zero rounding loss.
4. **Offline-First & ₹0 Cap**:
   - All accounting, summaries, and exports run 100% offline with zero paid services.
