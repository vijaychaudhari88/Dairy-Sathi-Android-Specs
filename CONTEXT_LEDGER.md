# Anchored Context Ledger

Update before compacting (at 50–60% context usage) so non-negotiable invariants survive every cycle.

## Architectural & Domain Constraints
- Project: **Dairy Sathi (તમારા ડેરીનો સાથી)** — offline-first, zero-cost-forever **Native Android app** for rural Gujarat dairy farmers (5–50 animals; scales to 300+).
- Package Name: `com.dairysathi.app` | SDK: **`26–35`** | Release target: **sub-15 MB R8 APK**
- Canonical Stack (**ADR-01**): Kotlin 2.x, Jetpack Compose, Material 3, Dagger-Hilt, Coroutines/StateFlow, Room SQLite (WAL, optional SQLCipher), SQLite **FTS5**, Jetpack DataStore, WorkManager, CameraX + ML Kit, Retrofit/OkHttp, Vico/MPAndroidChart, Android `PdfDocument` + `pdfbox-android`, Firebase BoM (`asia-south1`), Google GenAI SDK.
- Canonical Schema (**ADR-02**): **`v3.5.0`** (sequentially reconciled from `v1.0.0` → `v3.5.0`).
- Search (**ADR-04**): **SQLite FTS5** virtual tables + Room triggers + Kotlin EN/HI/GU transliteration.
- Alerts (**ADR-05**): **23 unique Alert IDs (`1–23`)** — 1–14 baseline, 15–16 Insurance, 17–21 PLM, 22–23 Transition V11.10. Zero stored derived fields.
- Design System (**ADR-06**): `DESIGN_SYSTEM.md` v1.0 — `#2E7D32` Forest Green, `#FF6D00` Safety Orange CTA, WCAG AAA (7:1), Night Vision `#000000`/`#FF0000`, `60dp`/`72dp` targets, `Roboto Mono`, `Noto Sans Gujarati`.
- Finance (**ADR-07**): "No-Wallet" ledger + v12.0 **Quick Save Rule** (parent save → `General` virtual leaf).
- Safety/Bio (**ADR-08**): Milk withdrawal warning + audit-logged override; 13 mo Heat / 15 mo AI; Cow 280d/75d dry, Buffalo 310d/90d dry; Dehorning cow calves only (`6–12 wk` opt, `>150d` overdue).
- Storage & AI (**ADR-09**): BYOS Google Drive (`drive.file`, 300 KB WebP, 0 B Firebase Storage) + Gemini `15 RPM / 1,500 RPD` + opt-in **BiometricPrompt + Keystore BYOK** (`100 req/d`, `500K tok/d` breaker) + optional MediaPipe Gemma-2B + Mock Data `sync_status: 'excluded'`.
- Distribution & Roadmap (**ADR-10**): Play Store + direct signed APK sideload OTA; **50 Phases / 300 Steps** (middle Phases 13–25 explicitly filled).

## Active / Modified Files
- `.ignore` — search/indexing noise exclusions (now excludes `docs/sources/`, `graphify-out/`, `.qmd/`, `docs/agent-index/*.json`)
- `.graphifyignore` — Graphify exclusions matching `.ignore`
- `AGENTS.md` — agent token economy, quality rules, and §3 index-first lookup routing
- `CONTEXT_LEDGER.md` — this anchored ledger
- `scripts/check-stubs.sh` — deterministic stub/TODO guardrail
- `docs/INDEX.md` — **AI Agent Index Hub** (1-call lookup cheat sheet across all 3 index layers; excludes `docs/sources/`)
- `docs/agent-index/` — **structured exact index + zero-dep CLI** (`rebuild.py`, `lookup.py`, `README.md`, `specs.json`, `phases.json`, `files-to-spec.json` [490 paths], `symbols.json` [0-ref tables: 0, all 10 ADRs mapped], `manifest.json` [SHA-256 of 90 canonical docs])
- `.qmd/` — **project-local QMD BM25 index** (`index.yml`, `index.sqlite` 2.0 MB; collections `dairy-sathi-prd` [77] + `dairy-sathi-plan` [13]; BM25 only on Android; isolated from global `second-brain-*`)
- `graphify-out/` — **project-local Graphify knowledge graph** (`graph.json`, `GRAPH_REPORT.md`, `graph.html`; 592 nodes, 1,987 directed `EXTRACTED` edges, 12 hub-labeled communities, 0 isolates, 0 dangling/missing/self-loop/collapsed)
- `docs/plan/PRD_TSD_SYNTHESIS_PLAN.md` — synthesis execution plan
- `docs/plan/IMPLEMENTATION_ROADMAP.md` — high-level milestone summary linking to elaborated plan
- `docs/plan/implementation-plan/README.md` — master index, DAG, 50-phase schedule & 63/63 PRD traceability matrix
- `docs/plan/implementation-plan/track-01..10-*.md` — **complete 50-Phase / 300-Step dependency-sorted Native Android implementation plan** (3,007 lines / 43,597 words incl. master index; **Pass 5 verified**: 502 target paths normalized, 0 table errors, 0 step-range errors, 300/300 step schema complete, 50/50 exit gates, true 32-phase critical path, 0 lane inversions, symmetric DAG, 63/63 PRD specs, 0 stubs)
- `docs/prd/README.md` — master index & complete hierarchical tree (12 modules / 63 atomic feature specs)
- `docs/prd/01-product-and-adrs/` … `12-android-nfrs-qa-and-release/` — modular domain folders, each with `README.md` sub-index + one spec file per section/feature (`X.Y-*.md`)
- `docs/prd/SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md` — complete 106-file coverage register + 24-row Conflict Resolution Register

## Pending Task Checklist
- [x] Convert all specs, READMEs, roadmap, and ledger in place to **Native Android (`com.dairysathi.app`, Kotlin / Jetpack Compose / Room / Hilt / WorkManager)**
- [x] Refactor into **12 domain folders / 63 atomic feature specs** with master index & sub-indexes
- [x] Complete **10 exhaustive extraction & consistency sweeps** across all 106 source documents (zero stubs, zero stale web terms, 582/582 links valid, all index counts synced)
- [x] Build & verify **3-layer AI-agent indexing stack** (`docs/agent-index/`, `.qmd/` BM25, `graphify-out/`) + `docs/INDEX.md` + `.ignore`/`.graphifyignore` exclusions (90 canonical docs, 0 `docs/sources/` leaks, 0 stubs)
- [ ] Scaffold Android project (`com.dairysathi.app`, Gradle Kotlin DSL + `libs.versions.toml`) when ready to code
