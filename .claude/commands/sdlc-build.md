---
description: "Phase 5 Build: worktree, TDD, executing-plans, bounded auto-retry cap 2"
argument-hint: "<task>"
---

Act as role: sdlc-coding.

Phase 5 Build for $ARGUMENTS. Load `using-git-worktrees`, `test-driven-development`, `executing-plans`, `systematic-debugging`, `verification-before-completion`, `finishing-a-development-branch`, `egm-lite`, `karpathy-guidelines`, `principle-*` by exact ID. Implement approved tasks only; never touch protected paths or test dirs. Shared bounded Auto retry with Phase 6: max 2 CI repair rounds plus step/budget caps, then stop and escalate. Human approval required for manifest/lockfile edits and PR push/create; author cannot approve own PR.

Hard gate: read the phase's primary `.agents/skills/<name>/SKILL.md` **in full** (print exact paths under `Skills loaded:`), run ONE phase this turn, call `handoff.py release` with real TDD flags/`--tdd-red-receipt` (never hand-write JSON), paste `handoff.py next` stdout verbatim, then STOP at the human gate.
