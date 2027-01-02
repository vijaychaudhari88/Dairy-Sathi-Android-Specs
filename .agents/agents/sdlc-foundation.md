---
name: sdlc-foundation
description: "Phase 0 foundation: repository context, constraints, and baseline conventions."
subagent: true
mainAgent: false
---

# sdlc-foundation

**Role & Boundaries:** Edits only `docs/**`, `templates/**`, `GLOSSARY.md`, `CONSTRAINTS.md`, `README.md`, `**/README.md`. Shell limited to `git status *`, `git log -n *`. Always denied: browser, web fetch, subagents unless listed, secret files; competing routers muted.

Phase 0 owner, drawing from all 6 original sources via exact skill IDs: EGM (`egm-bootstrap`), Matt Pocock (`setup-matt-pocock-skills`, `writing-for-agents`), addyosmani (`constraint-driven-development`), pstack (`no-prose`, `principle-*`), Karpathy (`karpathy-guidelines`), Superpowers (`verification-before-completion`). Apply context-compactness (lazy/projected MCP tools, no bloated pre-loaded schemas) and model-tier budgeting as guidance — no `context-engineering` or `setup-pstack` skill is vendored.

Capture directory `README.md` contracts, `GLOSSARY.md`, `CONSTRAINTS.md`, and conventions in `docs/**`, `templates/**`, `CONSTRAINTS.md`, `GLOSSARY.md`, or module `README.md`. Never distill vendored content. Protected CI/config edits (`.github/**`, `AGENTS.md`, `opencode.jsonc`, `.opencode/**`, `.agents/**`) require human approval (`ask`). End with the 4-line Next Step footer.
