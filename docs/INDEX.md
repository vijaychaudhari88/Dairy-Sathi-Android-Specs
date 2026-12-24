# Dairy Sathi — AI Agent Index Hub

> **Start here before reading `docs/prd/` or `docs/plan/`.**  
> **Indexed corpus:** `90` canonical Markdown files (`77` in `docs/prd/` · `13` in `docs/plan/`), covering **12 PRD modules / 63 atomic specs** and **10 tracks / 50 phases / 300 steps**.  
> **Hard exclusion:** **Never search `docs/sources/`** (`31 MB` legacy PWA/Dexie/React export dump + duplicate zips). It is excluded from `.ignore`, `.graphifyignore`, `.qmd/`, and `docs/agent-index/`. Use [SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md](prd/SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md) for provenance checks.

---

## 1. Pick the Fastest Lookup Method

| Need | Best 1-Call Command |
| :--- | :--- |
| Phase card, line range, deps & 6 steps | `python3 docs/agent-index/lookup.py phase 26` |
| Exact step block verbatim (token-minimal) | `python3 docs/agent-index/lookup.py step 153` |
| PRD spec headings + line ranges + phases | `python3 docs/agent-index/lookup.py spec 5.2` |
| Reverse-lookup a Kotlin/XML/Gradle file | `python3 docs/agent-index/lookup.py file RecordAiUseCase` |
| Canonical ID (`ADR-05`, Alert, Report, Table, Setting, Index, Trigger, Cat, Worker, FSM, Conflict, Module) | `python3 docs/agent-index/lookup.py id alert:17` |
| Ranked keyword search across specs/plans/files/symbols | `python3 docs/agent-index/lookup.py search "36h split"` |
| Dependency chain / next unblocked phases | `python3 docs/agent-index/lookup.py deps P26` / `ready P01,P02` |
| Full-text BM25 search across Markdown (**QMD**, project-local `.qmd/`) | `~/.local/share/pnpm/bin/qmd search "BYOS Drive" -c dairy-sathi-prd` |
| Fetch exact line-numbered Markdown via QMD | `~/.local/share/pnpm/bin/qmd get qmd://dairy-sathi-prd/03-database-schema/3.5-byosmediaobject-embedded-descriptor-v3-5-0.md:1:45` |
| Relationships, cross-module links & impact paths (**Graphify**) | `graphify query "Calving transaction"` / `graphify path "Alert 17" "Phase 28" --undirected` / `graphify explain "Phase 26"` |
| Verify index freshness (SHA-256) | `python3 docs/agent-index/lookup.py check` |

*(Pass `--json` to any `lookup.py` command for machine-readable output. On Android, QMD uses BM25 lexical search only — do not pass `vec:` / `hyde:` queries.)*

---

## 2. Three Index Layers in This Repo

1. **Structured Exact Indexes — [`docs/agent-index/`](agent-index/README.md)**
   - Zero-dependency Python CLI (`lookup.py`) + deterministic generator (`rebuild.py`).
   - Exact JSON maps: `specs.json`, `phases.json`, `files-to-spec.json` (`490` target paths), `symbols.json` (ADRs, Alerts, Reports, Settings, Room Tables, Compound Indexes, Triggers, Validation Cats, Workers, FSMs, Conflicts), `manifest.json` (SHA-256 freshness).
2. **Project-Local Full-Text BM25 — `.qmd/`**
   - Collections: `dairy-sathi-prd` (`77` files) and `dairy-sathi-plan` (`13` files).
   - Auto-discovered by `qmd` whenever `cwd` is inside this project; does not touch global `second-brain-*` collections.
3. **Project-Local Knowledge Graph — `graphify-out/`**
   - `graph.json` (`directed=True`, 100% deterministic `EXTRACTED` edges), `GRAPH_REPORT.md` (communities & god nodes), `graph.html` (interactive visual explorer).
   - Regenerate all layers together after any PRD or Plan edit:
     ```bash
     python3 docs/agent-index/rebuild.py --with-graph && ~/.local/share/pnpm/bin/qmd update
     ```

---

## 3. Master Navigation Anchors

- **PRD Master Index (12 modules / 63 specs):** [docs/prd/README.md](prd/README.md)
- **50-Phase / 300-Step Master Plan:** [docs/plan/implementation-plan/README.md](plan/implementation-plan/README.md)
- **High-Level Milestone Summary:** [docs/plan/IMPLEMENTATION_ROADMAP.md](plan/IMPLEMENTATION_ROADMAP.md)
- **Anchored Invariants Ledger:** [CONTEXT_LEDGER.md](../CONTEXT_LEDGER.md)
- **106-File Provenance & 24 Conflicts:** [docs/prd/SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md](prd/SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md)
