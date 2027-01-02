---
description: "Force Fast Workflow (<=50 lines): brief intake, build, verify, review, release"
agent: sdlc-router
---

Force Fast Workflow for $ARGUMENTS (Phases `1 → 5 → 6 → 7 → 8`; skip `0, 2, 3, 4, 9`; max `1` CI repair round; required gates: fresh verification output, Code + Test-Diff verdict, human PR approval with author ≠ approver).

**User explicitly chose `/sdlc-fast` — `sdlc-auto-route` MUST NOT interfere, upgrade, or re-classify.**

Copy the fast phase checklist into a numbered TODO list (`1` `/sdlc-plan` · `5` `/sdlc-build` · `6` `/sdlc-test` · `7` `/sdlc-review` fresh session · `8` `/sdlc-deploy`), surface `.sdlc-profile.json` (and `docs/profile.md`) when present, and name the single owner for Phase 1 (`/sdlc-plan`). Do not execute phase work or edit files. End by printing `python3 scripts/handoff.py next` verbatim (or the unified alias footer: `Next:` with Codex `$`, Devin `@`, fallback `"run skill ..."`, and `Optional: /sdlc-tutor`).
