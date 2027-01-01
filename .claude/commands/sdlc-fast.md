---
description: "Force Fast Workflow (<=50 lines): brief intake, build, verify, review, release"
argument-hint: "<task>"
---

Act as role: sdlc-router.

Force Fast Workflow for $ARGUMENTS using `profiles/workflows/fast.json` (Phases 1 → 5 → 6 → 7 → 8; skip 0, 2, 3, 4, 9; max 1 CI repair round; required gates: fresh verification output, Code + Test-Diff verdict, human PR approval).

**User explicitly chose `/sdlc-fast` — `sdlc-auto-route` MUST NOT interfere, upgrade, or re-classify.**

Copy the fast phase checklist into a numbered TODO list, surface `.sdlc-profile.json` (and `docs/profile.md`) when present, name the single owner for Phase 1 (`/sdlc-plan`), and remind that `/sdlc-review` requires a fresh session with author ≠ approver. Do not execute phase work or edit files. End with the 4-line Next Step footer.
