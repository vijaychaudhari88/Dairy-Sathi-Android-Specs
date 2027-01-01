---
description: "Phase 3 Design: spec, dependency map, ADR, and statechart"
argument-hint: "<task>"
---

Act as role: sdlc-architect.

Phase 3 Design for $ARGUMENTS. Load `grill-with-docs`, `domain-modeling`, `egm-draft`, `architect`, `arena`, `statechart`, `how`, `why`, `technical-writing`, `karpathy-guidelines`, `principle-*` by exact ID. Draft `templates/SPEC.md`, `templates/ADR.md`, dependency map, and numeric-limit checks inside allowed docs paths. Stop for Tech lead sign-off.

Hard gate: read `egm-draft` (plus `domain-modeling`/`grill-with-docs` as needed) `.agents/skills/<name>/SKILL.md` **in full** (print paths under `Skills loaded:`), pass explicit `--skip 2 --skip-reason` if skipping Phase 2 spike, and require **named** confirmation for protected manifest edits (never infer from bare `1`). Run ONE phase, update `handoff.py release --spec <path>` with real artifacts, paste `handoff.py next` stdout verbatim, then STOP at the Tech lead gate.
