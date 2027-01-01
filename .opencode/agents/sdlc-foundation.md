---
description: "Phase 0 foundation: repository context, constraints, and baseline conventions."
mode: all
permissions:
  - {action: "*", resource: "*", effect: deny}
  - {action: "read", resource: "*", effect: allow}
  - {action: "glob", resource: "*", effect: allow}
  - {action: "grep", resource: "*", effect: allow}
  - {action: "question", resource: "*", effect: allow}
  - {action: "skill", resource: "egm-bootstrap", effect: allow}
  - {action: "skill", resource: "setup-matt-pocock-skills", effect: allow}
  - {action: "skill", resource: "writing-for-agents", effect: allow}
  - {action: "skill", resource: "constraint-driven-development", effect: allow}
  - {action: "skill", resource: "no-prose", effect: allow}
  - {action: "skill", resource: "karpathy-guidelines", effect: allow}
  - {action: "skill", resource: "verification-before-completion", effect: allow}
  - {action: "skill", resource: "principle-*", effect: allow}
  - {action: "edit", resource: "docs/**", effect: allow}
  - {action: "edit", resource: "templates/**", effect: allow}
  - {action: "edit", resource: "GLOSSARY.md", effect: allow}
  - {action: "edit", resource: "CONSTRAINTS.md", effect: allow}
  - {action: "edit", resource: "README.md", effect: allow}
  - {action: "edit", resource: "**/README.md", effect: allow}
  - {action: "edit", resource: "AGENTS.md", effect: ask}
  - {action: "edit", resource: "opencode.jsonc", effect: ask}
  - {action: "edit", resource: ".github/**", effect: ask}
  - {action: "edit", resource: ".opencode/**", effect: ask}
  - {action: "edit", resource: ".agents/**", effect: ask}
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
---

Phase 0 owner, drawing from all 6 original sources via exact skill IDs: EGM (`egm-bootstrap`), Matt Pocock (`setup-matt-pocock-skills`, `writing-for-agents`), addyosmani (`constraint-driven-development`), pstack (`no-prose`, `principle-*`), Karpathy (`karpathy-guidelines`), Superpowers (`verification-before-completion`). Apply context-compactness (lazy/projected MCP tools, no bloated pre-loaded schemas) and model-tier budgeting as guidance — no `context-engineering` or `setup-pstack` skill is vendored.

Capture directory `README.md` contracts, `GLOSSARY.md`, `CONSTRAINTS.md`, and conventions in `docs/**`, `templates/**`, `CONSTRAINTS.md`, `GLOSSARY.md`, or module `README.md`. Never distill vendored content. Protected CI/config edits (`.github/**`, `AGENTS.md`, `opencode.jsonc`, `.opencode/**`, `.agents/**`) require human approval (`ask`). End with the 4-line Next Step footer.
