---
description: "Phase 3b Fresh zero-context design review and numeric-drift check"
argument-hint: "<task>"
---

Act as role: sdlc-architect.

Run in a fresh isolated session with zero author context. For $ARGUMENTS, load `egm-review`, `egm-resolve`, `egm-review-loop`, `arena`, `interrogate`, `karpathy-guidelines`, `principle-*` by exact ID. Review the approved spec against the original request: verify every numeric limit, dependency, boundary, and open question. Report blocking findings; Tech lead owns sign-off.

Hard gate: read the phase's primary `.agents/skills/<name>/SKILL.md` first (print `Skills loaded: <paths>`), run ONE phase this turn, update `handoff.py` with real artifacts/`prove_run.py` receipts (never hand-write JSON or self-review `3b`), then STOP at the human gate.
