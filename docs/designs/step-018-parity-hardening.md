# Design Spec — Step 018 Trilingual Parity Hardening (`SPEC-S018-HARDEN`)

- **Parent Ticket:** `TICKET-S018` (`docs/tickets/trilingual-strings/T01.md`)
- **Base Commit:** `d55cb37` (`app/src/main/res/values{,-gu,-hi}/{strings,plurals}.xml` + `tests/test_check_strings_parity.py`)
- **PRD Anchor:** `9.5` (Gujarati script in `values-gu/`, Devanagari in `values-hi/`, CI parity gate)
- **Non-Goal:** No edits to `BarnStrings.kt`, `app/src/main/java/`, `build.gradle.kts`, or existing `values*/{strings,plurals}.xml` content unless an existing value violates a new rule.

## Validation Contract (`scripts/check-strings-parity.py`)

| Rule | Scope | Behavior |
| :--- | :--- | :--- |
| Key & plural parity | `values`, `values-gu`, `values-hi` | Fail non-zero on missing/extra `<string>` keys, missing/extra `<plurals>` keys, missing `one`/`other` quantity items, duplicate keys/quantities, missing files, or malformed XML. |
| Format specifier parity | `<string>` & `<plurals>/<item>` | Extract sorted format tokens (ignoring `%%`); fail on mismatch between `values` and `values-gu`/`values-hi`. |
| **NEW: Non-empty values** | All translatable `<string>` & `<plurals>/<item>` | Fail non-zero when `value.strip() == ""` (catches empty or whitespace-only translations/placeholders). |
| **NEW: Bidirectional script isolation** | `values-gu/` & `values-hi/` | Fail on Devanagari (`\u0900-\u097F`) in `values-gu/` **and** Gujarati (`\u0A80-\u0AFF`) in `values-hi/` across all translatable strings and plural items (including extra keys). |
| Exit output | stdout | `OK: <N> strings, <M> plurals in parity across values, values-gu, values-hi (0 cross-script leaks).` on exit `0`; `STRING PARITY FAIL:` list on exit `1`. |
