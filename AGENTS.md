# Dairy Sathi — Agent Instructions (`AGENTS.md`)

Single source of truth for Antigravity, Claude Code, and OpenCode.

## App & Stack
- **Dairy Sathi**: Personal, offline-first **native Android app** (NOT a PWA).
- **Stack**: Kotlin + Jetpack Compose + Room (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`).
- **Contracts**: See [CONSTRAINTS.md](CONSTRAINTS.md) and [GLOSSARY.md](docs/agents/GLOSSARY.md).
- **Shared Workspace**: `docs/agents`, `docs/adr`, `docs/designs`, `docs/tickets`, `openspec/`, `.interface-design/`, `.agents/skills` (symlinked from `.agent/skills` and `.claude/skills`), `progress.md`, `retro.md`.

## AntiGem Environment Rules
- Keep all project files inside `$HOME/AndroidProjects/dairy-sathi` (never `/sdcard`).
- Use `$TMPDIR` for temporary files (never `/tmp`, `/usr`, or `/etc`).
- Never invoke `sudo`, `su`, `adb`, or `rish` unless explicitly asked by the user.
- Show created files as clickable links: `[name](/abs/path/file.ext)`.
- **Codebase Graph**: Use `graphify` (`~/graphify-out/` or project `graphify-out/`) for architecture/relationship queries (`pxpipe`, `basemind`, and `trail` are not used on this device).

## Build & Test Commands
- Unit tests: `adev ./gradlew testDebugUnitTest`
- Debug APK: `adev ./gradlew assembleDebug`
- Pass `--no-daemon` if device RAM is tight.

## Hook Arbitration & ARM64 Guardrails
| Component | Owner / Status | Purpose |
| :--- | :--- | :--- |
| `SessionStart` Hook | **`obra/superpowers`** (`using-superpowers`) | Sole startup process hook |
| `pstack-claude` | `session hook: off` (`PSTACK_SESSION_HOOK=off`) | Verification playbooks & `/interrogate` (no startup hook, `autopilot-full` disabled) |
| `addyosmani/agent-skills` | `using-agent-skills` suppressed | Stage-gated SDLC checklists & `CONSTRAINTS.md` |
| Prose Compressor | **`caveman`** only | Single active prose/commit compressor |
| Goldfish Review Cap | **Sequential (1–2 max)** | Prevent Android ARM64 OOM kills during `/egm:egm-review` |

## 8-Phase Unified Engineering Workflow
- **Phase 0 — Setup & Contracts**: Verify `CONSTRAINTS.md`, `AGENTS.md`, `GLOSSARY.md`, `SKILLS_REGISTRY.md`, and `openspec/project.md`.
- **Phase 1 — Discovery & Spec**: `/interview-me` + `/egm:egm-discover` + `/domain-modeling` + `/to-spec` (section-by-section).
- **Phase 2 — Architecture & Plan**: Stateless `/egm:egm-review` (1–2 sequential) + `/architect` + `/to-tickets` + `superpowers:writing-plans`.
- **Phase 3 — Isolated TDD Implementation**: `superpowers:using-git-worktrees` + strict `RED-GREEN-REFACTOR` + `/incremental-implementation` + `/formal-dairy-sathi`.
- **Phase 4 — Deep Proof & Audit**: `/blast-radius` + `/interrogate` + `/security-and-hardening` + `/benchmark-checklist`.
- **Phase 5 — Visual & Barn UI Proof**: Compose/Maestro layout checks against `.interface-design/system.md` (`60dp` targets, `1.5x` Indic line-height, `7:1` sunlight flat & `4:00 AM` dark).
- **Phase 6 — Verification Gate & Merge**: `/verify-dairy-sathi` (`adev ./gradlew testDebugUnitTest && adev ./gradlew assembleDebug`) + human-approved merge (`finishing-a-development-branch`).
- **Phase 7 — Archive & Ratchet**: `/openspec-archive-change` + `/egm:egm-drift-report` + `/retro`.

## Karpathy's 4 Behavioral Rules
1. **Think Before Coding**: Surface assumptions, ambiguities, and trade-offs before editing; ask instead of guessing.
2. **Simplicity First**: Write the minimum clean Kotlin/Compose code needed; no speculative abstractions.
3. **Surgical Changes**: Touch only files required for the slice; preserve unrelated comments and docstrings.
4. **Goal-Driven Execution**: Define verifiable acceptance criteria (`testDebugUnitTest`, `assembleDebug`, domain invariants) before coding and prove them after.

## Indian Locale & Barn UI
- **Languages**: Gujarati (`gu-IN`, primary), Hindi (`hi-IN`), and English (`en-IN`).
- **Typography & Layout**: `1.45–1.6x` line-height and `+30%` horizontal label buffer to accommodate Indic script ascenders/descenders and string expansion.
- **Formatting**: Indian `₹` lakhs/crores grouping (e.g., `₹1,50,000`), `DD/MM/YYYY` dates, and metric units (`L`, `kg`).
- **Barn Ergonomics**: `60dp` minimum touch targets; primary actions in the bottom-40% dominant thumb reach zone.
- **Themes**:
  - **Sunlight Flat Theme**: `7:1` minimum contrast, solid `2px` borders, zero shadows/elevation.
  - **4:00 AM Night Vision Dark Theme**: Low-glare dark palette for pre-dawn milking.

## Domain & Proof Guardrails
- **Deterministic Math**: All dairy, yield, ration, financial, and withdrawal calculations must be pure deterministic Kotlin in `domain/` (never LLM arithmetic).
- **Hard Safety Locks**: Enforce strict blocks for male animals (where female-only actions apply), active drug milk withdrawal periods, and quarantined animals.
- **Verification Gate**: Never claim any task complete without passing `adev ./gradlew testDebugUnitTest` and `adev ./gradlew assembleDebug`.
