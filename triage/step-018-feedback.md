# Feedback Loop Intake — Step 018 (`feat/agriculture-knowledge-base`)

- **Owner:** `sdlc-triage` (Feedback Loop)
- **Human Gate:** Product owner re-prioritization before next `/sdlc-plan`
- **Source:** Phase 7 review (`ee452ba8-1c37-4bbf-bfea-8334183a1597`), Phase 8 deferred release (`releases/step-018-release-plan.md`), Phase 9 Rung 1 operate/retro.

## Prioritized Backlog Candidates

| Priority | Item | Evidence / Location | Proposed Enforcement Level (`correct`) |
|---|---|---|---|
| **P1 (Pre-Play)** | Replace debug signing config with production keystore wiring | `app/build.gradle.kts:39` | CI release gate + build config |
| **P1 (Pre-Play)** | Enable R8 minification & Tier 4 keep-rules smoke | `app/build.gradle.kts:32` | CI release gate + smoke test |
| **P1 (Pre-Play)** | Verify `zipalign -v -c -P 16 4` 16 KB alignment in GitHub Actions (`ubuntu-latest`) | `releases/step-018-release-plan.md` | CI workflow check |
| **P2 (Hygiene)** | Split uncommitted working tree: Step 018 commit vs `docs/tickets/safety-rule-drift/T01.md` vs SDLC pack upgrade (`scripts/handoff.py`, `.sdlc-install.json`) | `git status` on `feat/agriculture-knowledge-base` | Separate commits (human-approved) |
| **P2 (Guardrail)** | Wire `python3 scripts/check-strings-parity.py` into `.github/workflows/android-ci.yml` PR Fast Gate | `docs/designs/visual-e2e-testing-spec-absorption.md:73` | Automated CI check |
| **P3 (Hardening)** | Check `values/` base locale for zero translatable entries + add `assertIn(target, orig)` in `test_empty_string_value_fails` & `test_gujarati_in_values_hi_plural_fails` | `scripts/check-strings-parity.py:128-131`, `tests/test_check_strings_parity.py:114-162` | Unit test + script check |

## Next Action

Product owner approves priority order → start next cycle with `/sdlc-plan` on the chosen item (do not modify `scripts/check-strings-parity.py` or `app/build.gradle.kts` without explicit ticket/spec approval).
