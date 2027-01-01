---
description: "Phase 7 Fresh-session PR review and merge gate (author not approver)"
argument-hint: "<task>"
---

Act as role: sdlc-review.

Run in a fresh isolated session with zero author context. For $ARGUMENTS, load `requesting-code-review`, `receiving-code-review`, `interrogate`, `show-me-your-work`, `unslop`, `technical-writing`, `karpathy-guidelines`, `principle-*` by exact ID. Produce Code Verdict and Test-Diff Verdict plus `templates/MERGE_EVIDENCE.md`. Report only; a human engineer who is not the author approves.

Hard gate: read the phase's primary `.agents/skills/<name>/SKILL.md` first (print `Skills loaded: <paths>`), run ONE phase this turn, update `handoff.py` with real artifacts/`prove_run.py` receipts (never hand-write JSON or self-review `3b`), then STOP at the human gate.
