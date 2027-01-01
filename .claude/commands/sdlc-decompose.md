---
description: "Phase 4 Decompose: context-sized tasks and verification commands"
argument-hint: "<task>"
---

Act as role: sdlc-planner.

Phase 4 Decompose for $ARGUMENTS. Load `writing-plans`, `to-tickets`, `handoff`, `karpathy-guidelines`, `principle-*` by exact ID. Write `templates/feature_list.json` tasks with dependencies, context-window sizing, and verification commands; do not expand approved scope.

Hard gate: read the phase's primary `.agents/skills/<name>/SKILL.md` **in full** (print exact paths under `Skills loaded:`), run ONE phase this turn, call `handoff.py release` with `--plan <path>` and real flags, paste `handoff.py next` stdout verbatim, then STOP at the human gate.
