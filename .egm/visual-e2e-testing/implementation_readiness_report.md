# Stage 9 — Implementation Readiness Test (`implementation_readiness` + `codebase_details` + `style`)

**Target:** `docs/designs/visual-e2e-testing-spec-absorption.md` (`DetailedRange: lines 245–349`)

---

## Part A — `egm-implementation-readiness`
**Verdict:** Not ready (1 Blocker, 6 Major, 1 Nit group)
1. **[Blocker] Wrong phase mapping & missing step/row/Mermaid edits in Item 9 (`IMPLEMENTATION_ROADMAP.md:17-19,38-41`)**:
   - Row 38 (`37–38 | 217–228`) → **`44–45 | 259–270`**
   - Row 39 (`39–41 | 229–246`) → **`46 | 271–276`** (not `46–48`)
   - Row 40 (`42–46 | 247–276`) → **`47–48 | 277–288`** (not `49–50`)
   - Row 41 (`47–50 | 277–300`) → **`49–50 | 289–300`** (omitted)
   - Mermaid `T5–T7` lines `17–19` omitted.
2. **[Major] Missing exact Maven/Gradle coordinates & plugin IDs** (`2.2:32`, `track-01:27`; floating `4.16+` contradicts Phase 49 Step 289 `"zero floating + ranges"`).
3. **[Major] `lookup.py search` verification checks fail** (line 337): `prd` searches only `title` + `headings`; `plan` truncates `action_preview` to 220 chars. Use `qmd search` for body text.
4. **[Major] Missing target file `docs/plan/implementation-plan/README.md`** (`:57, 65–67, 119, 126, 247`).
5. **[Major] Unspecified baseline PNG dir, `baseline_manifest.json` path/schema, new test filenames, and missing `Target Path(s)` notes**.
6. **[Major] Inaccurate citations & missing values:** `2.6` has no Gujarati shaping (`9.2` only); `verifyApkSizeBudget` is Step 004 (not 003); `robolectric.pixelCopyRenderMode` value omitted; `ContrastAuditTest.kt` belongs to Step 261 (Step 026 is only a forward pointer).
7. **[Major] Range-valued CI/QA thresholds instead of single pinned constants**.
8. **[Nit group]:** Exact `1.4:19` heading & expand `DDP`; font filename mismatch (`noto_sans_gujarati_regular.ttf` vs `.ttf`); `12.4` bullet alignment; `12.6` 1-line definitions; Step 006 doc-only phrasing (`"Document..."` not `"Add..."`); `JUnit4/5 → JUnit 4` in `track-09:244`; scope `|| true` grep away from `check-stubs.sh:9,12`; `docs/prd/README.md:5,7,29`; `CONTEXT_LEDGER.md:25,31`; `/egm-review` ordering.

---

## Part B — `egm-codebase-details`
**Verdict:** 2 Blockers, 5 Majors, 5 Nits (same Blocker #1 & #2, Major #3–#7 verified line-for-line, plus bonus discovery!)
- **Bonus Major #6:** Commit `dbd6c01` left **9 of 12 PRD module READMEs** stale vs `wc -lw` (actual grand total `1,684L/22,687W` vs `docs/prd/README.md:5,29`'s `1,654L/21,784W`). Also `implementation-plan/README.md:57,65–67` are already stale.
- **Nits:** `IMPLEMENTATION_ROADMAP.md:38` `JUnit4/5`; `CONTEXT_LEDGER.md:8` `ADR-01` attribution drift & `.qmd/index.sqlite` `2.0 MB` vs `2.4 MB`; `graphify-out/.graphify_labels.json` & `.graphify_root`; `release.yml` tag-triggered (no PR forks); `1.4:19` exact heading text.

---

## Part C — `egm-style` (DetailedRange)
**Verdict:** 0 Blockers, 8 Majors, 14 Nits
- **Majors:** `verifyApkSizeBudget` Step 004 + `testOptions.unitTests`; `12.3` line target drift; range thresholds & dense line 263; split Step 026/030 & define `"calibration hook"`; Step 268 creates `check-security-invariants.sh` + scope `|| true` + `expires_on < today`; Step 269 retains existing checks + concrete `permissions: contents: read`; narrow Step 291–292 to Step 292; line 337 `quarantine.json` doesn't exist in `2.2`/`track-01`.
- **Nits:** 14 precision/phrasing cleanups (incl. dropping unrelated FCM InstanceId caveat from `12.4`, fixing `"Room v3.5.0"`, `"verbatim"` contradiction on line 265, Step 290 `en`/`hi` store listing vs pruned matrix, `"Maintained"` vs `"Generated/maintained"`).
