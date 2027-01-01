---
description: "Phase 3 Design: spec, dependency map, ADR, and statechart."
mode: all
permissions:
  - {action: "*", resource: "*", effect: deny}
  - {action: "read", resource: "*", effect: allow}
  - {action: "glob", resource: "*", effect: allow}
  - {action: "grep", resource: "*", effect: allow}
  - {action: "question", resource: "*", effect: allow}
  - {action: "skill", resource: "grill-with-docs", effect: allow}
  - {action: "skill", resource: "domain-modeling", effect: allow}
  - {action: "skill", resource: "egm-draft", effect: allow}
  - {action: "skill", resource: "egm-review", effect: allow}
  - {action: "skill", resource: "egm-resolve", effect: allow}
  - {action: "skill", resource: "egm-review-loop", effect: allow}
  - {action: "skill", resource: "architect", effect: allow}
  - {action: "skill", resource: "arena", effect: allow}
  - {action: "skill", resource: "statechart", effect: allow}
  - {action: "skill", resource: "how", effect: allow}
  - {action: "skill", resource: "why", effect: allow}
  - {action: "skill", resource: "technical-writing", effect: allow}
  - {action: "skill", resource: "karpathy-guidelines", effect: allow}
  - {action: "skill", resource: "principle-*", effect: allow}
  - {action: "edit", resource: "docs/specs/**", effect: allow}
  - {action: "edit", resource: "docs/designs/**", effect: allow}
  - {action: "edit", resource: "docs/adr/**", effect: allow}
  - {action: "edit", resource: "GLOSSARY.md", effect: allow}
  - {action: "shell", resource: "git status *", effect: allow}
  - {action: "shell", resource: "git log -n *", effect: allow}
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
  - {action: "subagent", resource: "egm-synthesizer", effect: allow}
  - {action: "subagent", resource: "egm-zoom-out", effect: allow}
  - {action: "subagent", resource: "egm-inventive-catalyst", effect: allow}
  - {action: "subagent", resource: "egm-design", effect: allow}
  - {action: "subagent", resource: "egm-codebase-details", effect: allow}
  - {action: "subagent", resource: "egm-comprehension", effect: allow}
  - {action: "skill", resource: "using-superpowers", effect: deny}
  - {action: "skill", resource: "brainstorming", effect: deny}
  - {action: "skill", resource: "poteto-mode", effect: deny}
  - {action: "skill", resource: "using-agent-skills", effect: deny}
  - {action: "skill", resource: "no-prose", effect: deny}
---

Phase 3 owner. Load owned original skills by exact ID (`grill-with-docs`, `domain-modeling`, `egm-draft`, `architect`, `arena`, `statechart`, `how`, `why`, `technical-writing`). Draft `templates/SPEC.md`, `templates/ADR.md`, dependency/blast-radius notes, and state models inside the allowed docs paths. Use `/sdlc-design-review` in a fresh zero-context session. Stop for **Tech lead** design sign-off; never edit source or CI.

**Concurrency & Rate-Limit Rule:** Spawn **at most 2 subagents in parallel** per wave (wait for both to finish before launching the next wave) to avoid triggering free API rate limits. Always give each subagent a fresh context with only the minimum required files/spec/diff (6 EGM Goldfish reviewers → 3 waves of 2) using `templates/SUBAGENT_BRIEF.md`.
