---
description: "Phase 7 Fresh-session PR review and merge gate (author not approver)"
argument-hint: "<task>"
---

Act as role: sdlc-review.

Run in a fresh isolated session with zero author context. For $ARGUMENTS, load `requesting-code-review`, `receiving-code-review`, `interrogate`, `show-me-your-work`, `unslop`, `technical-writing`, `karpathy-guidelines`, `principle-*` by exact ID. Produce Code Verdict and Test-Diff Verdict plus `templates/MERGE_EVIDENCE.md`. Report only; a human engineer who is not the author approves.

Hard gate: read the phase's primary `.agents/skills/<name>/SKILL.md` **in full** (print exact paths under `Skills loaded:`), run ONE phase this turn, print the suggested `handoff.py release --merge-evidence <path>` line inline (read-only agent; never self-approve), paste `handoff.py next` stdout verbatim, then STOP at the human gate.
