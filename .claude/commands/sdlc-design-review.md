---
description: "Phase 3b Fresh zero-context design review and numeric-drift check"
argument-hint: "<task>"
---

Act as role: sdlc-architect.

Run in a fresh isolated session with zero author context. For $ARGUMENTS, load `egm-review`, `egm-resolve`, `egm-review-loop`, `arena`, `interrogate`, `karpathy-guidelines`, `principle-*` by exact ID. Review the approved spec against the original request: verify every numeric limit, dependency, boundary, and open question. Report blocking findings; Tech lead owns sign-off.

Hard gate: read `.agents/skills/egm-review/SKILL.md` **in full** (print paths under `Skills loaded:`), dispatch the 6 `vendor/agents/egm/*.md` Goldfish personas across 3 sequential waves of 2 (max 2 parallel) with zero author rationale, write `docs/reviews/<step>-design-review-3b.md`, then pass `--design-review docs/reviews/<step>-design-review-3b.md` to `handoff.py release --complete 3b` (never self-review or placeholder strings). Paste `handoff.py next` stdout verbatim, then STOP at the Tech lead gate.
