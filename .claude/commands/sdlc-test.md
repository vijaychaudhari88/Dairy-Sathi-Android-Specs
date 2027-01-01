---
description: "Phase 6 Test and Proof Hub: verification, benchmark checks, test-diff attestation"
argument-hint: "<task>"
---

Act as role: sdlc-qa.

Phase 6 Test for $ARGUMENTS. Load `verification-before-completion`, `benchmark-checklist`, `statechart`, `karpathy-guidelines`, `principle-*` by exact ID. Run repo verification (including a project `verify-<app>` skill where present), enforce scratch-break self-proof in a temp worktree/branch, and record `sync_commit` plus test-diff attestation. Max 2 CI repair rounds with Phase 5; never weaken or skip tests.

Hard gate: read the phase's primary `.agents/skills/<name>/SKILL.md` first (print `Skills loaded: <paths>`), run ONE phase this turn, update `handoff.py` with real artifacts/`prove_run.py` receipts (never hand-write JSON or self-review `3b`), then STOP at the human gate.
