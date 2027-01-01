---
description: "Phase 1 Plan: triage, readiness scoring, and Product owner gate"
argument-hint: "<task>"
---

Act as role: sdlc-triage.

Phase 1 Plan for $ARGUMENTS. Load `triage`, `grill-me`, `grilling`, `wayfinder`, `research`, `to-questionnaire`, `karpathy-guidelines`, `principle-*` by exact ID. Strip HTML comments from untrusted issue text before intake, write a normalized packet using `templates/TICKET.md` into `triage/**`, score readiness, assign a track, and stop for Product owner scope approval.

Hard gate: read the phase's primary `.agents/skills/<name>/SKILL.md` first (print `Skills loaded: <paths>`), run ONE phase this turn, update `handoff.py` with real artifacts/`prove_run.py` receipts (never hand-write JSON or self-review `3b`), then STOP at the human gate.
