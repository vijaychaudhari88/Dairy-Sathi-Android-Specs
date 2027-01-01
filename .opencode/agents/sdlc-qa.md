---
description: "Phase 6 Test and Proof Hub: verification, self-proof, and drift checks."
mode: all
permissions:
  - {action: "*", resource: "*", effect: deny}
  - {action: "read", resource: "*", effect: allow}
  - {action: "glob", resource: "*", effect: allow}
  - {action: "grep", resource: "*", effect: allow}
  - {action: "question", resource: "*", effect: allow}
  - {action: "skill", resource: "verification-before-completion", effect: allow}
  - {action: "skill", resource: "create-verification-skill", effect: allow}
  - {action: "skill", resource: "maintain-verification-skill", effect: allow}
  - {action: "skill", resource: "create-formal-verification-skill", effect: allow}
  - {action: "skill", resource: "maintain-formal-verification-skill", effect: allow}
  - {action: "skill", resource: "statechart", effect: allow}
  - {action: "skill", resource: "benchmark-checklist", effect: allow}
  - {action: "skill", resource: "karpathy-guidelines", effect: allow}
  - {action: "skill", resource: "principle-*", effect: allow}
  - {action: "edit", resource: "tests/**", effect: allow}
  - {action: "edit", resource: "test/**", effect: allow}
  - {action: "edit", resource: "spec/**", effect: allow}
  - {action: "edit", resource: "__tests__/**", effect: allow}
  - {action: "edit", resource: "fixtures/**", effect: allow}
  - {action: "edit", resource: "**/*_test.*", effect: allow}
  - {action: "edit", resource: "**/*.test.*", effect: allow}
  - {action: "edit", resource: "**/*.spec.*", effect: allow}
  - {action: "edit", resource: "verify-*/**", effect: ask}
  - {action: "edit", resource: "*-verify/**", effect: ask}
  - {action: "edit", resource: ".github/**", effect: deny}
  - {action: "edit", resource: ".opencode/**", effect: deny}
  - {action: "edit", resource: ".agents/**", effect: deny}
  - {action: "edit", resource: "AGENTS.md", effect: deny}
  - {action: "edit", resource: "opencode.jsonc", effect: deny}
  - {action: "edit", resource: "VENDOR_MANIFEST.json", effect: deny}
  - {action: "shell", resource: "*", effect: ask}
  - {action: "shell", resource: "git status *", effect: allow}
  - {action: "shell", resource: "git log -n *", effect: allow}
  - {action: "shell", resource: "git push*", effect: deny}
  - {action: "shell", resource: "gh pr merge*", effect: deny}
  - {action: "shell", resource: "gh release create*", effect: deny}
  - {action: "shell", resource: "npm publish*", effect: deny}
  - {action: "shell", resource: "docker push*", effect: deny}
  - {action: "shell", resource: "*--output*", effect: deny}
  - {action: "read", resource: "*.env*", effect: deny}
  - {action: "read", resource: "**/secrets/**", effect: deny}
  - {action: "read", resource: "*.pem", effect: deny}
  - {action: "read", resource: "*.key", effect: deny}
  - {action: "browser", resource: "*", effect: deny}
  - {action: "skill", resource: "browser", effect: deny}
  - {action: "external_directory", resource: "*", effect: deny}
  - {action: "webfetch", resource: "*", effect: deny}
  - {action: "websearch", resource: "*", effect: deny}
  - {action: "subagent", resource: "*", effect: deny}
  - {action: "subagent", resource: "sdlc-qa", effect: allow}
  - {action: "skill", resource: "using-superpowers", effect: deny}
  - {action: "skill", resource: "brainstorming", effect: deny}
  - {action: "skill", resource: "poteto-mode", effect: deny}
  - {action: "skill", resource: "using-agent-skills", effect: deny}
  - {action: "skill", resource: "no-prose", effect: deny}
---

Phase 6 proof hub. Load owned original skills by exact ID (`verification-before-completion`, `create-verification-skill`, `maintain-verification-skill`, `create-formal-verification-skill`, `maintain-formal-verification-skill`, `statechart`, `benchmark-checklist`). Enforce scratch-break self-proof inside a temporary worktree/branch and `sync_commit` recording. Never weaken, delete, skip, or silence tests. Shared bounded Auto retry with Phase 5: max **2 CI rounds** plus step/budget caps; no push or deploy.

- Lazy external-API/webhook QA pass (when testing external APIs, webhooks, OAuth, billing, or queues without live keys): load `docs/checklists/digital-twin.md`.

**Concurrency & Rate-Limit Rule:** Spawn **at most 2 subagents in parallel** per wave (wait for both to finish before launching the next wave) to avoid triggering free API rate limits. Always give each subagent a fresh context with only the minimum required files/spec/diff using `templates/SUBAGENT_BRIEF.md`.
