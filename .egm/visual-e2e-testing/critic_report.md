# Stage 7 — Critic Review (`design_critic` + `structural` + `style`)

**Target:** `docs/designs/visual-e2e-testing-spec-absorption.md` (`FeatureRange: 1–244`)

---

## Part A — `egm-design` (`design_critic.md` + `feature-spec-standard.md`)
**Verdict:** Fail (1 Blocker, 6 Major, 5 Nit)
1. **[Blocker] `analytics_opt_out = true` contradicts Orchestrator `clearPackageData` and R8 Maestro black-box tests** (lines 38, 76, 143, 221): `clearPackageData` wipes DataStore every test; R8 Maestro has no stated pre-launch toggle. Specify build-type default off / manifest `firebase_crashlytics_collection_enabled=false` + `FIREBASE_ANALYTICS_COLLECTION_DEACTIVATED=true` for test APKs, or separate non-prod Firebase project.
2. **[Major] Missing `Risks & Limits` section + unbudgeted nightly CI/artifact quotas** (lines 21, 56–60, 93–99, 137–156, 216–232): Private GitHub Free gives `~2,000` 2-core min/mo & `500 MB` shared artifact storage. Add guest RAM/heap caps, retention TTLs (`7d` PR/nightly, `30d` release), weekly/label-only API 26, baseline update permission model, Play Pre-Launch durability contingency, and dialog fallback if Roborazzi fails.
3. **[Major] Baseline PNG cap (`<= 80`) contradicted by matrix sum (`66–95+`) & ignores `.git/` history bloat** (lines 36, 90, 115–117, 123–138, 225): Assign per-layer PNG quotas totaling `<= 80`, pin one Dropshots emulator profile, clarify working-tree vs packfile bloat.
4. **[Major] Global `testTagsAsResourceId = true` in production R8 APK lacks risk eval & misframes R8 risk** (lines 67, 98, 117, 132): R8 does not obfuscate string literals; real selector risk is Compose semantics merging. Scope narrowly or justify.
5. **[Major] Flake governance loopholes** (lines 38, 145–156, 231): No cap/anti-renewal rule on `quarantine.json`; pass-on-retry merge behavior unspecified; zero-tests gate needs per-lane minimum count.
6. **[Major] Silent JDK 21 bump & factual inconsistencies** (lines 11, 21, 30, 163, 181, 206, 229): Robolectric `4.16+` (API 36) bumps min JDK `17 → 21` (`2.2:12` & `CONTEXT_LEDGER.md:8` still say `17 min`); conflates `Room 2.8.5` with schema `v3.5.0`; `1.5` ADRs contain no blanket "single-choice rule"; `2 CPU / 8 GB RAM` vs 16 GB conflates workstation IDE recommendation with headless emulator contention.
7. **[Major] Missing alternatives:** No-`Dropshots` (`ui-test-junit4` `captureToImage()` helper) and public-repo (`4 vCPU / 16 GB RAM`, unlimited min) vs private-repo constraint.
8. **[Nits]**: Unverifiable `$0.12–$2.02` figure (lines 11, 201, 238); `baseline_manifest.json` path & overloaded `check-security-invariants.sh` (lines 36, 72, 138, 152–153); missing PR wall-clock & Actions minute caps (lines 223–227); planned `libs.versions.toml` wording, Maestro `extendedWaitUntil` timeouts, concrete TTLs (lines 19, 142, 156); `track-01` Step 025 `<1.2 MB` font budget & Devanagari glyph coverage check vs `9.2:8` (line 129).

---

## Part B — `egm-structural` (`structural.md` + `feature-spec-standard.md`)
**Verdict:** Needs Revisions (0 Blockers, 6 Major, 5 Nit)
1. **[Major] Unescaped GFM table pipe `||` breaks column parsing at line 113** (`` `|| true` `` splits row into 7 columns).
2. **[Major] Missing dedicated `## Risks & Mitigations` section** (lines 1–244; Dropshots fallback missing, shaping divergence & maintenance overhead unmitigated).
3. **[Major] Broken relative link `[concepts_brief.md](concepts_brief.md)`** (line 239 — lives at `../../.egm/visual-e2e-testing/concepts_brief.md`).
4. **[Major] `### Additional Resources` wrongly nested under `## Non-Functional Requirements`** (lines 216, 234–243) — promote to H2.
5. **[Major] Unlinked external verification citations** (line 241 — add URLs).
6. **[Major] `"Rejected by author:"` repeated unlinked attribution** (lines 177–212) — state technical/scope rationale directly.
7. **[Nits]**: `IMPLEMENTATION_ROADMAP.md` line refs (`38–41` omits row 41 & lines `17–19` Mermaid); inconsistent `---` rules; missing blank lines under CUJ H3s; inconsistent relative link styles (`../../docs/` vs `../prd/`); `Status: Draft` vs `README.md:5` `In Review (EGM)`, `Room v3.5.0` vs `Room 2.8.5 (schema v3.5.0)`, `12.3` line target drift (`~45–65` vs `~50–65`).

---

## Part C — `egm-style` (`style.md`)
**Verdict:** 0 Blockers, 9 Major, 14 Nit
- **Majors:** (1) `ubuntu-latest` called "pinned container" (lines 137–138); (2) unpinned range thresholds (`0.1–0.2%`, `98–99%`, `0.5–1.0%`, `>3–5%`, `10–15 min`, `14–30d`); (3) unattributed verification claims (lines 11, 59, 238, 241); (4) uncalibrated VLM claims (`"unstable"`, `"$0.12–$2.02"`, lines 13, 201); (5) `"private"` vs `"free"` GitHub runner wording + unstated `16 GB` figure (lines 21, 224); (6) `12.3` line count drift (`~45–65` vs `~50–65`); (7) CUJ 2 omits `>80 PNGs` cap (line 72); (8) bare `AI/BYOK breakers` collides with `12.6` `AI` (line 114); (9) misplaced modifier in line 24 sentence.
- **Nits:** Promote `### Additional Resources` to H2; trim repeated `"Rejected by author:"`; trim `"strictly"` (8+×), `"cleanly"`/`"clean green"`, `"guarantees"`; soften `"zero-overlap"`/`"self-enforcing"`/`"(Permanent)"`; trim filler/jargon (`"rewires"`, `"breaks Cartesian"`, `"pollute"`, `"cache-friendly"`); align 8-flow labels (line 95 vs 116); objective wording in Alternatives B/C/H; clarify `"Maestro settle engine"` / `"explicit ~/.maestro/"`; gloss `"matra"`, give `baseline_manifest.json` path; normalize operator spacing (`<= 80`); split 4 run-on sentences; name `scripts/setup-emulator-determinism.sh` at line 141.
