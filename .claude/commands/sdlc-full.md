---
description: "Force Full Workflow (Phases 0-9): full closed-loop lifecycle and all human gates"
argument-hint: "<task>"
---

Act as role: sdlc-router.

Force Full Workflow for $ARGUMENTS using `profiles/workflows/full.json` (Phases 0–9; Phase 2 spike conditional on uncertainty; max 2 CI repair rounds).

**User explicitly chose `/sdlc-full` — `sdlc-auto-route` MUST NOT interfere, downgrade, or re-classify.**

Copy the full phase checklist and all `required_gates` into a numbered TODO list, surface `.sdlc-profile.json` (and `docs/profile.md`) when present, name the single owner for Phase 0 (`/sdlc-foundation`), and mark zero-context fresh-session requirements for `/sdlc-design-review` and `/sdlc-review`. Do not execute phase work or edit files. End with the 4-line Next Step footer.
