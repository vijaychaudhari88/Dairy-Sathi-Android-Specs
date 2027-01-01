# Control Planes & Universal Portability (Tier 2 Guide)

> **Volatile alpha note:** Fast-moving control planes (especially alpha builds) change flags, env vars, and folder names across versions. Verify against your installed version's `--help` output before automating.

## 3-Tier Portability Architecture

| Tier | Contents | Purpose |
|---|---|---|
| **Tier 0 — Universal Core** | `AGENTS.md`, `.agents/skills/`, `.agents/rules/`, `docs/`, `templates/`, `scripts/`, `vendor/`, `.githooks/` | Zero tool-specific dot-dir clutter; compatible out of the box with modern `agentskills.io` tools and control planes. |
| **Tier 1 — CLI Harness Adapters** | `.opencode/`, `.claude/`, `.codex/`, `.agents/workflows/`, `.cursor/`, `.github/prompts/`, `.gemini/`, `.windsurf/` | Thin generated wrappers via `scripts/export_harnesses.py` (8 CLIs + `universal` + `dsh`). Never hand-fork skills. |
| **Tier 2 — Control Planes (Docs-Only)** | This document + `scripts/handoff.py` | Multi-agent UIs, worktree orchestrators, and hosted workspaces that launch Tier 0/1 agents rather than defining a new skill format. |

### `agentskills.io` Baseline Contract

- `name`: 1–64 chars, lowercase `[a-z0-9-]`, no leading/trailing hyphens or `--`, must match parent directory name.
- `description`: 1–1,024 chars (under 500 recommended for startup token budgets). Advisory: 2 vendored skills (`constraint-driven-development` 880 chars, `security-and-hardening` 600 chars) exceed 500 chars on registries that truncate past 500 (kept verbatim for Track A integrity).
- `SKILL.md`: under 500 lines recommended; 1-level `<name>/SKILL.md` nesting only (no nested `**/SKILL.md`).
- Strict YAML booleans on `disable-model-invocation` and `user-invocable` (strings drop skills in strict loaders).

### Claude Code `2.1.277+` Note

Claude Code `2.1.277+` (`2.1.281+` on Bedrock / telemetry off) reads root `AGENTS.md` directly when no `CLAUDE.md` exists. Use `--claude-md off` to skip generating `CLAUDE.md` on modern versions; default `--claude-md auto` keeps `CLAUDE.md` for older clients.

## Control-Plane Matrix

| Control Plane | Skill Discovery | Concurrency / Worktrees | Key 2026 Quirks & Guardrails |
|---|---|---|---|
| **T3 Code** | Connected provider pickers (reads `AGENTS.md` + provider skill paths) | Per-thread isolated Git worktrees | Check for `.t3/setup-running` marker before running concurrent package installs. Multiple providers and MCP servers can coexist; use `scripts/handoff.py` per branch to keep retry caps intact across threads. |
| **Orca** | `AGENTS.md` + `.agents/skills/` (check foreign skills via `--detect`) | Isolated worktrees | Resolve `ORCA_CLI_COMMAND` (`orca-ide` on Linux outside Orca terminals — bare `orca` invokes GNOME's screen reader). Preserve foreign skill dirs; `--upgrade` only touches hashes in `.sdlc-install.json`. |
| **Pi CLI / Pi Roam** | `.agents/skills/`, `/skill:<name>`, `disable-model-invocation: true` | Single session or workspace-coordinated runs | **Pi Roam** (public alpha Dec 21, 2026): workspace roles control Roam objects/UI, **not** shell permissions. Ships without built-in sandboxing yet (full host access like Pi CLI). Run unattended jobs in Docker/VM isolation and activate `.githooks/`. |
| **DeepSeek Harness (`dsh`)** | `.dsh/skills` (rank 100), then `.agents/skills` (rank 200) | CLI / host-managed | Top-level `<name>/SKILL.md` or `<name>.md` only (no nested `**/SKILL.md`). Invalid non-boolean `disable-model-invocation` / `user-invocable` values drop the skill with a warning. Install with `--harness dsh` (zero deprecated `.dsh-plugin` manifest). |
| **AntiGem** | `.agents/skills/` + `AGENTS.md` | Single-folder sequential relay (or isolated subagents) | Shared global memory persists across chats — explicitly start fresh isolated sessions for `/sdlc-design-review` and `/sdlc-review`. Always use `$TMPDIR` (never hardcoded scratch paths). |

## Harness-Blind Safety & Baton Handoffs

1. **Opt-in Git hooks (`.githooks/`):** Installed under `--preset full` and `--preset recommended` as templates only; activate per repo with:
   ```sh
   git config core.hooksPath .githooks
   ```
   `pre-commit` runs `scripts/check_protected_diff.py` across every tool (critical where control planes lack native shell sandboxing). `pre-push` runs `scripts/check_verify_drift.py` when a `verify-*/SKILL.md` skill exists.
2. **Branch-scoped handoff baton (`scripts/handoff.py`):** Stores one atomic JSON file per branch under `.sdlc-state/<sanitized-branch>.json` (`detached-<sha>` or `no-git` fallback) so parallel worktrees rarely conflict on shared state.
   ```sh
   python3 scripts/handoff.py next [--json]   # read-only: prints [0✓..9·] strip, 1/2/3 menu, and resume prompt
   python3 scripts/handoff.py claim --agent t3:codex --phase 5 --track full
   python3 scripts/handoff.py release --agent t3:codex --phase 6 --retry-round 1 --fresh-review --next "/sdlc-review"
   python3 scripts/handoff.py status --json
   ```
   On harnesses with or without slash commands (`universal`, `dsh`, Pi Roam, T3 Code, Orca), run `python3 scripts/handoff.py next [--expect-task <ID>]` to see the exact next step from disk (with `Task:` and `Baton:` freshness lines; `--expect-task` exits `3` on mismatch), then reply `1` / `2` / `3` or `continue`. Switching harnesses never resets `retry_round` (bounded 1–2 round cap). Switching `--task <OLD>` → `--task <NEW>` on `claim` resets completed/skipped phases, `fresh_review_required`, `last_receipt`, evidence paths/verdicts, and `retry_round` (with an `INFO:` notice on stderr). Completing `3b` or `7` on `release` clears sticky `fresh_review_required` unless `--fresh-review` is passed again. `--protected-diff PASS` requires a fresh exit-0 `check_protected_diff.py` receipt via `--protected-diff-receipt <path>` (or `--force-skip-gate --skip-reason`). `--tdd-red-receipt <path>` rejects `exit_code == 0` and env/tool-launch failure logs (e.g., `JAVA_HOME is not set`, `command not found`, pre-test `No such file or directory`). Intentional asymmetry: `claim` refuses dirty trees (exit `3`, override with `--force`), whereas `release` allows mid-WIP handoffs (exit `0` with a `WARN:` on stderr).
   **Project Memory Snippet** (paste into AntiGem memory, `CLAUDE.md`, or equivalent on single-thread harnesses):
   ```text
   - SDLC baton: run `handoff.py claim --task <ID> --phase <P> --track <T>` for every new step, `release` with real flags/receipts after each phase, and paste `handoff.py next [--expect-task <ID>]` stdout verbatim (never hand-type `Source: baton`).
   - Skill integrity: read each phase's primary `.agents/skills/<name>/SKILL.md` in full and print exact paths under `Skills loaded:`; Phase 3b runs 6 `egm-*` Goldfish personas (3×2 waves) and saves `docs/reviews/<step>-design-review-3b.md`.
   - Safety gates: surface all open blockers in chat, require named confirmation (never bare `1`) for protected manifest/lockfile edits, and attach real `prove_run.py` receipts (`--receipt`, `--protected-diff-receipt`, `--tdd-red-receipt`).
   ```
3. **Cross-harness adversarial review pattern:** Build in one harness/model (e.g., `t3:codex` or `local:opencode`), release the baton with `--fresh-review`, then run `/sdlc-review` or `/sdlc-design-review` in a **different** fresh harness/model (e.g., `orca:claude` or `antigem:dsh`). Pass only the approved spec, diff, tests, and evidence — never the author's rationale.

## 5-Question Portability Checklist (Future 2027+ Control Planes)

Before integrating a new control plane or agent runner, verify:

1. **Tier 0 contract:** Does it load root `AGENTS.md` and top-level `.agents/skills/<name>/SKILL.md` without a proprietary plugin manifest?
2. **Strict skill schema:** Does it accept standard `agentskills.io` frontmatter (`name`, `description`, strict YAML booleans) without dropping skills or scanning nested `**/SKILL.md`?
3. **Permission boundary:** Are shell/edit restrictions enforced by an OS sandbox or only by prompt text? If prompt-only, require `.githooks/`, CI checks, and container/VM isolation.
4. **Concurrency model:** Does it use single-folder sequential turns or isolated Git worktrees (and any setup-lock marker before package installs)?
5. **Fresh-context & memory isolation:** Can `/sdlc-design-review` and `/sdlc-review` run with zero shared chat history and zero leaked author-rationale memory?

## See Also

- [HARNESS_COMPATIBILITY.md](HARNESS_COMPATIBILITY.md) — Tier 1 CLI harness adapter matrix
- [../AGENT_INSTALL.md](../AGENT_INSTALL.md) — interactive AI-agent install questionnaire
- [../SECURITY.md](../SECURITY.md) — Rule of Two and isolation invariants
