# `docs/agent-index/` — Structured Index Reference

Deterministic, zero-dependency JSON indexes + CLI lookup over the **90 canonical Dairy Sathi Markdown files** (`docs/prd/` + `docs/plan/`). Excludes `docs/sources/`.

## Generated Files

| File | Contents |
| :--- | :--- |
| `specs.json` | `12` PRD modules + `63` atomic specs + companion/plan docs with heading line ranges, ADRs, and `implementing_phases` |
| `phases.json` | `10` tracks + `50` phases + `300` steps with track file, exact line ranges, dependencies, unlocks, effort, PRD specs, target paths, and acceptance checks |
| `files-to-spec.json` | Reverse index: `490` normalized target code/config paths (`app/src/main/...`, `gradle/...`, `scripts/...`, etc.) → phase, step, line range, and PRD specs |
| `symbols.json` | Canonical registries: `adrs` (10), `alerts` (23), `reports` (20), `settings` (18), `tables` (52), `indexes` (20), `auto_triggers` (9), `validation_categories` (6), `workmanager_jobs` (8), `fsms` (6), `conflicts` (24), `prd_modules` (12) |
| `manifest.json` | Schema version, excluded paths, exact counts, and SHA-256 hashes of all `90` source files for staleness detection |

## CLI Commands (`lookup.py`)

```bash
python3 docs/agent-index/lookup.py phase 26
python3 docs/agent-index/lookup.py step 153
python3 docs/agent-index/lookup.py spec 5.2
python3 docs/agent-index/lookup.py file RecordAiUseCase
python3 docs/agent-index/lookup.py id ADR-05
python3 docs/agent-index/lookup.py id alert:17
python3 docs/agent-index/lookup.py id table:calving_records
python3 docs/agent-index/lookup.py id report:5
python3 docs/agent-index/lookup.py id setting:10
python3 docs/agent-index/lookup.py id fsm:dry_period
python3 docs/agent-index/lookup.py id trigger:1
python3 docs/agent-index/lookup.py id cat:A
python3 docs/agent-index/lookup.py id worker:NightlyAuditWorker
python3 docs/agent-index/lookup.py id conflict:7
python3 docs/agent-index/lookup.py search "calving transaction" --scope all --limit 8
python3 docs/agent-index/lookup.py deps P26
python3 docs/agent-index/lookup.py ready P01,P02,P03
python3 docs/agent-index/lookup.py check
```

Add `--json` before the subcommand for structured JSON output.

## Rebuilding After Edits

```bash
python3 docs/agent-index/rebuild.py --with-graph
~/.local/share/pnpm/bin/qmd update
```

Run `python3 docs/agent-index/lookup.py check` in CI or before starting a development phase to catch doc drift.
