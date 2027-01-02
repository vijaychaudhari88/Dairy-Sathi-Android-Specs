# Token Economy Checklist

Lazy-loaded binary checks for context, cache, tooling, and subagent efficiency. Reference appendix: `docs/designs/token-economy-distillation.md` §7 `(pack repo only, if present)`.

## 1. Metric & Pruning
- [ ] Optimizing total tokens-per-task (not raw stdout shrinkage alone).
- [ ] Using lossless noise pruning (never destructive truncation that hides errors or exit codes).

## 2. Prompt Cache Order (Invariant Only)
- [ ] Ordering prompt layers static-to-ephemeral (5-layer prefix stability).
- [ ] No dynamic timestamps, tool reordering, or 1-by-1 sliding-window drops breaking prefix cache.

## 3. Locate Before Reading
- [ ] Searching or mapping symbols before opening files.
- [ ] Reading targeted line ranges rather than dumping whole large files.

## 4. Compaction & Observation Masking
- [ ] Compacting context near ~50–60% budget (not waiting for 90%+ exhaustion).
- [ ] Masking verbose command output behind `$TMPDIR/sdlc-proofs/*.log` pointers via `scripts/prove_run.py` `(when installed via --include-scripts)`.
- [ ] Preserving all 6 invariants across compaction (exact modified file paths, active module/parameter signatures, active unresolved errors/stack traces, active architectural/domain constraints, pending tasks, operational constraints).
- [ ] Handling `CCR` (Compress-Cache-Retrieve) caveats: cache TTL expiry and local CORS limits.

## 5. Tooling & UI Perception
- [ ] Loading MCP tool schemas lazily/on demand instead of up front.
- [ ] Preferring A11y tree over raw DOM where accurate, and flagging blindspots (canvas, closed shadow DOM, cross-origin iframe, pure CSS styling) for screenshot/bbox/contrast checks.

## 6. Subagents & Binary Routing
- [ ] Requiring compact structured returns (paths, verdict, exact evidence; no raw logs).
- [ ] Aborting and escalating after 2 identical failing calls on a cheap/fast model.
- [ ] Checking byte size before sending large binaries or dense multi-page PDFs (`> ~1 MB`) to small/fast models.

## 7. Zero-Token Guardrails
- [ ] Pack scripts `(when installed via --include-scripts)`: `check_protected_diff.py`, `check_careful.py`, `prove_run.py`, `check_verify_drift.py`, `sanitize_untrusted.py`.
- [ ] Pack Git hooks `(when installed via --include-hooks)`: `.githooks/pre-commit`, `.githooks/pre-push`.
- [ ] Target-project CI gates: strict typecheck, AST/stub lint, and assertion count `>=` baseline.
