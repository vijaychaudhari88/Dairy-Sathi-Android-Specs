---
description: "Force Full Workflow (Phases 0-9): full closed-loop lifecycle and all human gates"
agent: sdlc-router
---

Force Full Workflow for $ARGUMENTS (Phases `0 → 1 → 2? → 3 → 3b → 4 → 5 → 6 → 7 → 8 → 9`; Phase 2 spike conditional on uncertainty; max `2` CI repair rounds; required gates: Product owner scope, Tech lead design + fresh `3b`, Dev/Tech lead plan, TDD RED→GREEN, QA receipt, fresh Phase `7` Code + Test-Diff verdict with author ≠ approver, Release manager deploy approval).

**User explicitly chose `/sdlc-full` — `sdlc-auto-route` MUST NOT interfere, downgrade, or re-classify.**

Copy the full phase checklist and required gates into a numbered TODO list, surface `.sdlc-profile.json` (and `docs/profile.md`) when present, name the single owner for Phase 0 (`/sdlc-foundation`), and mark zero-context fresh-session requirements for `/sdlc-design-review` and `/sdlc-review`. Do not execute phase work or edit files. End by printing `python3 scripts/handoff.py next` verbatim (or the unified alias footer: `Next:` with Codex `$`, Devin `@`, fallback `"run skill ..."`, and `Optional: /sdlc-tutor`).
