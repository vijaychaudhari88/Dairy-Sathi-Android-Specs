# Stage 6 — Comprehension Test (`egm-comprehension`)

**Target:** `docs/designs/visual-e2e-testing-spec-absorption.md` (`FeatureRange: 1–244`, `DetailedRange: 245–349`, zero external context)

**What this proposes**

*FeatureRange (lines 1–244):* This docs-only design absorbs open-source, zero-fixed-cost Android visual and E2E testing practices from two research reports into Dairy Sathi's existing 63-spec PRD and 50-phase / 300-step plan without adding specs, phases, or app code. It defines a non-overlapping three-layer automated pyramid—Layer 1 JVM screenshots via Roborazzi `1.82.0` + Robolectric `4.16+` on Java 21 (PR Fast Gate, no emulator), Layer 2 on-device `ui-test-junit4` + Dropshots `0.6.0` + Test Orchestrator on `google_apis` API 36 (nightly/labeled/release/local KVM, plus standalone API 26 migration checks), and Layer 3 Maestro CLI `v2.14.0` strictly for 3–5 OS-boundary/R8/upgrade flows—backed by the Banaskantha Village Beta as a permanent real-OEM gate. It also pins an orthogonal Gujarati-first screenshot matrix capped at `<= 80` PNGs / `<= 25 MB` in plain Git (Linux-CI-only recording, `baseline_manifest.json`, tight `<= 0.1–0.2%` tolerances on Night Vision/Gujarati headers and `>= 98–99%` Maestro `cropOn`), a four-rule flake governance and `if: always()` artifact contract, a ban on standalone Firebase Test Lab (shutting down Sep 30, 2027) and paid cloud farms, and strict out-of-repo isolation for autonomous VLM test agents on synthetic data only.

*DetailedRange (lines 245–349):* The implementation plan maps those rules across 12 documentation and generated-index targets while keeping exact frozen counts (`63` PRD specs, `50` phases, `300` steps / `6` per phase): five PRD specs (`1.4`, `2.2`, `12.3` expanded from 17 to ~55–65 lines, `12.4`, `12.6`), three plan tracks (`track-01` Phases 01/05, `track-09` Phases 44–45 with Phase 45 raised from `2.0` to `3.0–3.5` dev days, and `track-10` Phases 46–49), `IMPLEMENTATION_ROADMAP.md` (fixing stale phase numbers), four PRD README line/word count indexes, `CONTEXT_LEDGER.md`, and rebuilt agent indexes (`rebuild.py --with-graph`, `qmd update`). Verification relies strictly on index rebuilds, `lookup.py check` and spot-checks, `qmd search`, `scripts/check-stubs.sh`, `git status --short` confirming `docs/sources/` is untouched, `wc -lw` count parity, `12.3 <= 70` lines, and an `/egm-review` gate before editing docs, with all Gradle/test execution deferred until Phase 01+ source exists.

**How the existing system works, per this document**

*FeatureRange (lines 1–244):* Dairy Sathi (`com.dairysathi.app`) is an offline-first Native Android app spec'd for rural Gujarat dairy farmers (Kotlin `2.5.0`, AGP `9.5.3`, Gradle `9.6`, Compose BOM `2026.11.00`, Material 3 `1.5.0`, Room `v3.5.0`, SDK `26–36`), but no Android source code exists in the repo yet. Documentation is organized into a modular 63-spec PRD (`docs/prd/`), a 50-phase / 300-step implementation plan (`docs/plan/`), and three generated AI agent index layers (`docs/agent-index/`, `.qmd/`, `graphify-out/`). Today, QA spec `12.3` is only 17 lines long and leaves gaps: Phase 44 asks a JVM math file (`ContrastAuditTest.kt`) to perform a rendered screenshot sweep, no screenshot or OS-boundary E2E tool is pinned, Phase 45 assumes API 26/36 emulation without fitting `2 CPU / 8 GB RAM` GitHub Linux runners or GMD's API 27+ floor, no baseline cap/determinism/flake/artifact rules exist, FTL deprecation and VLM safety exclusions are unstated, and `IMPLEMENTATION_ROADMAP.md` lists outdated phase numbers.

*DetailedRange (lines 245–349):* Currently, existing structural invariants in `docs/agent-index/lookup.py` validate `phase in 1..50` and `step in 1..300`, `docs/prd/` READMEs maintain manual line/word counts, `CONTEXT_LEDGER.md` anchors ADR-01 and repo stats, `scripts/check-stubs.sh` checks for stubs/TODOs, and `docs/sources/` holds legacy/read-only source material that must never be modified. The existing `2.2` stack table (`Testing` row, line 32) omits Roborazzi/Robolectric/Dropshots/Maestro/Orchestrator, `12.3` already contains a 5-scenario Chaos matrix and Banaskantha Beta gate, and `docs/plan/implementation-plan/README.md` holds the canonical phase numbering (`44–45`, `46–48`, `49–50`). Because zero Gradle or Kotlin source exists yet, automated build/test checks cannot run today.

---

## Findings

**Blockers:** None.

### Major
1. **`analytics_opt_out = true` mechanism undefined** (lines 38, 76, 143, 221, 291) — how do black-box Maestro tests on a shrunk R8 release APK activate it?
2. **`Robolectric #8660` unlinked and unexplained** (lines 30, 115, 262, 288).
3. **`baseline_manifest.json` path missing & `quarantine.json` lacks `created_on` field** (lines 36, 138, 148–152, 170, 263, 291–292) — cannot verify `<= 14d` from creation without `created_on`; unclear if empty `[]` file is scaffolded upfront.
4. **Undefined acronyms/terms/references** (lines 23–24, 49, 95, 114–115, 126, 148, 211, 253, 262, 273) — `DDP`, `BYOK`, `AI Sathi`, `Compose ATF`, `AGENTS.md §5`, and dairy/domain flow shorthand (`NDDB tags`, `±₹0.05 PDF math`, `Alert 15/17 locks`).
5. **Unlinked research reports & Dec 2026 external verifications** (lines 11, 53, 201, 238, 241, 247, 269).
6. **Phase 05 → Phase 45 CI / static-script sequencing ambiguity** (lines 72, 230, 281, 292–293) — `check-security-invariants.sh` and `android-ci.yml` arrive in Phase 45, yet Phase 05 references Linux CI report-only Roborazzi calibration.
7. **Contradictory AGP Preview Screenshot Testing fallback wording** (lines 47, 58, 181, 278) — `"stabilized AGP 9.5.3"` vs `"alpha/canary-lineage"`.
8. **Missing fallback for Open Question 2 (`Dropshots 0.6.0`)** (lines 59, 278).

### Nit
1. Index layers `.qmd/` and `graphify-out/` and `90 canonical files` breakdown lack a 1-phrase gloss (lines 11, 170, 323–328, 334).
2. Minor count/range variance: `12.3` target lines (`~45–65`/`~50–65`/`~55–65`/`<=70`), `12.6` rows (`8–10` vs `10`), `IMPLEMENTATION_ROADMAP.md` lines `17–19` unstated.
3. Unexpanded/unlinked shorthand symbols (`FTL`, `track-09`/`10`, `gu`/`hi`/`en`, `Spark`, `Robo crawl`, `FCM InstanceId`, `robolectric.pixelCopyRenderMode` value, `.gitignore` delta, `.staging`, `scripts/setup-emulator-determinism.sh`, `benchmark-macro-junit4`/`profileinstaller` pre-existing status).
