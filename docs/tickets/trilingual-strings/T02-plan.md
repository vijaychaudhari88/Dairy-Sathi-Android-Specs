# Task Plan — Step 018 Parity Hardening (`PLAN-S018-HARDEN`)

- **Spec:** `docs/designs/step-018-parity-hardening.md`
- **Track:** `full` (TDD RED → GREEN → QA → Fresh Review)

## Tasks

1. **T01 (TDD RED):** Add 4 failing unit tests to `tests/test_check_strings_parity.py`:
   - `test_empty_string_value_fails` (whitespace-only `<string>` in `values-hi/strings.xml`)
   - `test_empty_plural_item_fails` (empty `<item quantity="other">` in `values-gu/plurals.xml`)
   - `test_gujarati_in_values_hi_string_fails` (`\u0A80-\u0AFF` in `values-hi/strings.xml`, including extra key)
   - `test_gujarati_in_values_hi_plural_fails` (`\u0A80-\u0AFF` in `values-hi/plurals.xml`)
   - Verify non-zero exit before editing `scripts/check-strings-parity.py`.
2. **T02 (TDD GREEN):** Minimal surgical edit to `scripts/check-strings-parity.py`:
   - Add `GUJARATI_RE = re.compile(r"[\u0A80-\u0AFF]")`
   - Add `check_gujarati_in_hi(label, text, errors)` and call it for `values-hi` strings and plurals
   - Add `check_non_empty(locale_dir, label, text, errors)` for all translatable strings and plural items across `values`, `values-gu`, `values-hi`
   - Keep success output accurate (`0 cross-script leaks`).
3. **T03 (Phase 6 QA / Proof):**
   - Run `python3 -m unittest -v tests/test_check_strings_parity.py` (expect `12/12 OK`)
   - Run `python3 scripts/check-strings-parity.py` (expect exit `0`)
   - Run `adev ./gradlew mergeDebugResources --no-daemon` (single-process AAPT2 check, if needed)
   - Record receipt in `$TMPDIR/step-018-verify-receipt.json`.
4. **T04 (Phase 7 Fresh Review):**
   - Run fresh-context read-only review subagent over the diff (`scripts/check-strings-parity.py`, `tests/test_check_strings_parity.py`, spec, plan) and report Code Verdict + Test-Diff Verdict for human sign-off.
