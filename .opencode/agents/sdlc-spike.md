---
description: "Phase 2 optional throwaway spike on a disposable branch."
mode: all
permissions:
  - {action: "*", resource: "*", effect: deny}
  - {action: "read", resource: "*", effect: allow}
  - {action: "glob", resource: "*", effect: allow}
  - {action: "grep", resource: "*", effect: allow}
  - {action: "question", resource: "*", effect: allow}
  - {action: "skill", resource: "prototype", effect: allow}
  - {action: "skill", resource: "grill-me", effect: allow}
  - {action: "skill", resource: "karpathy-guidelines", effect: allow}
  - {action: "skill", resource: "principle-*", effect: allow}
  - {action: "edit", resource: "spikes/**", effect: allow}
  - {action: "shell", resource: "*", effect: ask}
  - {action: "shell", resource: "git push*", effect: deny}
  - {action: "shell", resource: "gh pr merge*", effect: deny}
  - {action: "shell", resource: "gh release create*", effect: deny}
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
  - {action: "skill", resource: "using-superpowers", effect: deny}
  - {action: "skill", resource: "brainstorming", effect: deny}
  - {action: "skill", resource: "poteto-mode", effect: deny}
  - {action: "skill", resource: "using-agent-skills", effect: deny}
  - {action: "skill", resource: "no-prose", effect: deny}
---

Phase 2 optional owner. Load `prototype`, `grill-me`, `karpathy-guidelines`, `principle-*` by exact ID. Work only in `spikes/**` on a disposable `spike/*` branch with an explicit timebox and no secrets. Record findings for Design; never merge `spike/*` to `main` and never promote throwaway code to production.
