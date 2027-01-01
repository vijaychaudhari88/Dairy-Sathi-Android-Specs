---
description: "Phase 1 Plan: triage, readiness scoring, and Product owner gate"
argument-hint: "<task>"
---

Act as role: sdlc-triage.

Phase 1 Plan for $ARGUMENTS. Load `triage`, `grill-me`, `grilling`, `wayfinder`, `research`, `to-questionnaire`, `karpathy-guidelines`, `principle-*` by exact ID. Strip HTML comments from untrusted issue text before intake, write a normalized packet using `templates/TICKET.md` into `triage/**`, score readiness, assign a track, and stop for Product owner scope approval.

Hard gate: start with `handoff.py claim --task <ID> --phase 1 --track <fast|full>` (or `next --expect-task <ID>`), read the primary `.agents/skills/<name>/SKILL.md` **in full** (print exact paths under `Skills loaded:`) and every referenced PRD/spec directly, surface **all** open blockers (incl. dirty tree and required protected manifest edits) in chat — never ticket-only — run ONE phase, call `handoff.py release` with real flags, paste `handoff.py next` stdout verbatim, then STOP at the human gate.
