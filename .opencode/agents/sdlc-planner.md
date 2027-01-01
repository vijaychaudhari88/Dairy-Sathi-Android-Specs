---
description: "Phase 4 Decompose: context-sized task list and handoff."
mode: all
permissions:
  - {action: "*", resource: "*", effect: deny}
  - {action: "read", resource: "*", effect: allow}
  - {action: "glob", resource: "*", effect: allow}
  - {action: "grep", resource: "*", effect: allow}
  - {action: "question", resource: "*", effect: allow}
  - {action: "skill", resource: "writing-plans", effect: allow}
  - {action: "skill", resource: "to-tickets", effect: allow}
  - {action: "skill", resource: "handoff", effect: allow}
  - {action: "skill", resource: "karpathy-guidelines", effect: allow}
  - {action: "skill", resource: "principle-*", effect: allow}
  - {action: "edit", resource: "plans/**", effect: allow}
  - {action: "edit", resource: "feature_list.json", effect: allow}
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
  - {action: "skill", resource: "using-superpowers", effect: deny}
  - {action: "skill", resource: "brainstorming", effect: deny}
  - {action: "skill", resource: "poteto-mode", effect: deny}
  - {action: "skill", resource: "using-agent-skills", effect: deny}
  - {action: "skill", resource: "no-prose", effect: deny}
---

Phase 4 owner. Load `writing-plans`, `to-tickets`, `handoff`, `karpathy-guidelines`, `principle-*` by exact ID. Decompose the approved spec into `templates/feature_list.json` tasks with dependencies, context-window sizing, and verification commands. For brownfield edits to shipped specs, draft `templates/SPEC-DELTA.md` and pass its 5-item Spec-Ready Gate before paying tokens on EGM Wave 1. Do not expand approved scope or edit production code.
