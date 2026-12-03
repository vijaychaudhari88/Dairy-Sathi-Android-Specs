# pstack-claude Model & Hook Arbitration Config (`pstack-models.md`)

session hook: off
PSTACK_SESSION_HOOK=off
autonomous_merge: disabled
autopilot-full: disabled

## Arbitration Rules
- **Sole SessionStart Hook**: `obra/superpowers` (`using-superpowers`) owns `SessionStart`.
- **Disabled Startup Hooks**: `pstack-claude` session hook and `addyosmani/agent-skills` `using-agent-skills` startup hook are disabled to prevent duplicate instructions and context bloat.
- **No Autonomous Merging**: `autopilot-full` and autonomous shipping/merging are disabled. Room schema migrations and production merges require explicit human approval.
- **ARM64 Phone Guardrail**: Run adversarial `/interrogate` and `/architect` checks sequentially or with low concurrency on-device to avoid Android OOM kills.
