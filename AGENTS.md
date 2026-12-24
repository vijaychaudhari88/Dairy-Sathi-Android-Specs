# Dairy Sathi — Agent Token & Quality Rules

Applied from the *Agentic Token Optimization Prompt Research* report.

## 1. Context Hygiene & Compaction
- Avoid the **Local Metric Trap**: never truncate essential stack traces, types, or architectural invariants just to save tokens in one call.
- Strip zero-entropy noise instead (ANSI codes, spinners, passing test logs, lockfiles — see `.ignore`).
- Trigger compaction / ledger refresh at **50–60%** context usage rather than waiting for 90%+.
- Keep [CONTEXT_LEDGER.md](CONTEXT_LEDGER.md) updated with exact modified paths, key signatures/spec decisions, unresolved errors, constraints, and next tasks.

## 2. Prompt Caching & Payload Order
- Keep static instructions, tool schemas, and core PRD/spec invariants stable at the top of prompts.
- Do not inject dynamic timestamps or reorder schemas mid-session.

## 3. Surgical Exploration (Locate Before Reading)
- **Start at [docs/INDEX.md](docs/INDEX.md)** before reading `docs/prd/` or `docs/plan/`. Never search `docs/sources/` (31 MB legacy PWA dump; excluded via `.ignore` and `.graphifyignore`).
- Exact phase / step / spec / file / canonical ID lookup: `python3 docs/agent-index/lookup.py <phase|step|spec|file|id|search|deps|ready|check>`
- Full-text BM25 Markdown search (project-local `.qmd/`): `~/.local/share/pnpm/bin/qmd search "<query>" -c dairy-sathi-prd` (or `dairy-sathi-plan`; BM25 only on Android).
- Relationship / dependency traversal (project-local `graphify-out/`): `graphify query "<question>"` / `graphify path` / `graphify explain`.
- Search/outline first (`batch_search` / `quick_outline` / `rg` with `.ignore`), then read targeted line ranges.
- Avoid full-file ingestion of large docs or trees when a range answers the question.

## 4. Subagent Isolation & Tiered Routing
- Keep the primary orchestrator context clean.
- Delegate broad searches, noisy log triage, and long doc scans to isolated subagents returning concise structured summaries (max 2 in parallel).

## 5. Quality Guardrails (Zero Slop Debt)
- No `// TODO`, `// FIXME`, or `/* existing code remains */` stubs in deliverables.
- Run deterministic checks before finalizing:
  - `bash scripts/check-stubs.sh` (zero-token stub check)
  - Typecheck / tests once code exists (e.g., `tsc -b --noEmit`)
- Never skip validation or delete failing tests to force a green run.
