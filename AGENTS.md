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
- **AntiGem v2.0.6 Guardrails**:
  - Never install duplicate skills into global `~/.agents/skills`.
  - If `agy` hub hits Issue #190 (`/bin` vs. `/system/bin` PATH bug) on shell commands, fall back to **OpenCode** (`opencode serve`).
  - Always pass `--no-daemon` to `./gradlew` on-device when RAM is tight.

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
| Prose Compressor | **`Chisle`** only (`3.14.2`) | Single active prose compressor across Claude Code, OpenCode, and Antigravity (`CHISLE_COMPRESS=0` on Antigravity `run_command` so `rtk` stays sole shell rewriter; never stack `caveman` + `tokenleak` on top) |
| Goldfish Review Cap | **Sequential (1–2 max)** | Prevent Android ARM64 OOM kills during `/egm:egm-review` |

## Cross-Provider Anti-Collusion Matrix & Errand Scoping
To prevent generator/evaluator collusion, builders and reviewers MUST use distinct model providers:
| Harness | Primary Workflow Roles | Provider / Anti-Collusion Pair | Active Phases |
| :--- | :--- | :--- | :--- |
| **Antigravity (`agy` CLI)** | Primary Elephant orchestrator, Compose UI (`ui/`, `screens/`), sequential Goldfish dispatch (`invoke_subagent`, max 1–2); fallback to OpenCode on Issue #190 `/bin` PATH errors | Google Gemini / Claude account models (separate from OpenCode NIM builders) | Phases 0, 1, 2, 3, 5 |
| **Claude Code** (`claude` / `free-claude-code` `localhost:8082`) | Domain modeling (`GLOSSARY.md`), `CONSTRAINTS.md`, `/formal-dairy-sathi`, `/blast-radius`, `/ship` parallel panel | Anthropic Claude or NVIDIA NIM Account #2 (`free-claude-code`) | Phases 0, 1, 2, 4, 6 |
| **OpenCode** (`opencode serve`) | Kotlin `domain/` math, Room DAOs/migrations, JUnit/property tests, CLI `/verify-dairy-sathi` runner, `/egm:egm-drift-report` | Dual NVIDIA NIM accounts (`nvidia-1` / `nvidia-2`: `z-ai/glm5`, `kimi-k2.5`) | Phases 0, 3, 4, 5, 6, 7 |
| **Codex** (`codex app-server`) | Independent adversarial `/interrogate` diff reviewer, Plan Mode cross-checks, queued review tasks during Gradle builds | OpenAI ChatGPT / API (orthogonal failure modes vs. Claude & GLM-5) | Phases 2, 4, 6 |
| **GitHub Actions** (`ubuntu-latest`) | Clean signed release `.apk`/`.aab` builds, `zipalign -v -c -P 16 4` 16 KB page-alignment verification | Deterministic x86_64 CI runner | Phase 6 (Milestones) |

- **Errand Subagent Scoping**: Delegated subagent tasks must be unifunctional, unidirectional, and side-effect-free where possible—discarding noisy reasoning traces and returning only compact `<result>` payloads.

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
- **UI/UX Skill Invocation & Harness Rule (Zero Wireframe Tolerance)**: Trigger Compose/UI skills via `@skill-name` in Antigravity (`agy`) or `/skill-name` in Claude Code/OpenCode (see [SKILLS_REGISTRY.md](SKILLS_REGISTRY.md) §7). Before marking any `ui/` task complete, execute in sequence: (1) load `.interface-design/system.md` + `docs/agents/GLOSSARY.md` (`interface-design`, `mobile-android-design`, `material-design-3`, `compose-component-design`, `ui-ux-pro-max` for `28.sp–32.sp` `Roboto Mono` `tabular-nums` 2×2/3×2 KPI tiles), (2) enforce `edge-to-edge` (`enableEdgeToEdge()`, `statusBarsPadding()`, `navigationBarsPadding()`) + `adaptive` (`WindowSizeClass`), (3) apply mandatory Barn overrides (`60.dp`/`72.dp` targets, `64.dp` FAB, `16.dp` icon gaps, `#F8FAFC`/`#F9FAFB` card fills, semantic accents, solid inverted `✓` active chips, zero bottom-tab slide animation, `FlowRow` Indic wrapping, `100%` `BarnStrings` routing, zero `.px(`/`.shadow(`), and (4) run `impeccable` + `compose-ui-testing-patterns` across `w360dp` & `w412dp` (`1.0x`/`1.5x` font scaling) verifying zero system-bar overlap, non-zero CTA bounds, zero chip clipping, and zero raw English enum keys in `gu-IN`/`hi-IN`.

## Domain & Proof Guardrails
- **Deterministic Math**: All dairy, yield, ration, financial, and withdrawal calculations must be pure deterministic Kotlin in `domain/` (never LLM arithmetic).
- **Hard Safety Locks**: Enforce strict blocks for male animals (where female-only actions apply), active drug milk withdrawal periods, and quarantined animals.
- **Verification Gate (`verification-before-completion` Iron Law):**
  - **Iron Law:** *No completion claims without fresh verification evidence.* Never claim `"Done"`, `"Fixed"`, or `"Should pass now"` from memory, prior runs, or partial checks.
  - **5-Step Gate Function** (mandatory precondition before any ticket commit, bug-fix claim, or Phase 6 merge):
    1. **Identify:** Name the exact command and acceptance criteria that prove the claim.
    2. **Run:** Execute one `adev ./gradlew ... --no-daemon` command at a time (single-process Gradle rule).
    3. **Read:** Inspect the full current-turn stdout/stderr and exit code (`0`), never assuming success.
    4. **Verify:** Confirm zero skipped/relaxed assertions and line-by-line requirement parity.
    5. **Claim:** State only verified facts with command output and exit code `0`.
  - **Valid vs. Rejected Evidence:**
    | Claim Type | Required Valid Evidence (Current Turn) | Rejected Evidence |
    | :--- | :--- | :--- |
    | **Ticket / Slice Commit** | Fresh `adev ./gradlew testDebugUnitTest --no-daemon` (`exit 0`, zero skipped) + `adev ./gradlew assembleDebug --no-daemon` (`BUILD SUCCESSFUL`) | Prior-turn test results, `"only changed docs/comments"`, or build-only without tests |
    | **Bug Fix** | Full Red → Green test output (`exit 0`) reproducing and proving the fix | `"Looks fixed"`, `"Should pass now"`, or reading code without running tests |
    | **Requirement / Spec Parity** | Line-by-line acceptance checklist audit against `CONSTRAINTS.md` & ticket invariants | High-level summary without checking each requirement |
    | **Phase 6 Merge** | Uncached `adev ./gradlew testDebugUnitTest --rerun-tasks --no-daemon` + `adev ./gradlew assembleDebug --no-daemon` (`exit 0`) + `/verify-dairy-sathi` | Cached incremental pass or partial test filter |

## Token-Saving Routing (Use When Useful)
- **Symbol & Blast-Radius Lookups (`jcodemunch` MCP)**: Prefer `jcodemunch` (`jcodemunch_guide`, `search_symbols`, `get_symbol_source`, `get_blast_radius`) over whole-file reads or broad greps when exploring unfamiliar code or tracing callers. Keep native `read_file` for known exact line ranges, pre-edit line verification, and full reads of `AGENTS.md`/`CONSTRAINTS.md`.
- **Batched File/Search Ops (`agy-fast`, Antigravity)**: Use `quick_outline` for large unknown files (`>800` lines or `>=3` files), `batch_search` for `>=2` searches, `apply_edits` for multi-hunk/multi-file edits, and `run_checks` for `>=2` shell checks.
- **Architecture & Relationship Queries (`graphify`)**: Run `graphify query "<question>"` (or `path`/`explain`) against project `graphify-out/` or `~/graphify-out/graph.json` before raw file sweeps.
- **Shell Output Compression (`rtk`)**: Let `rtk` rewrite shell commands automatically (`rtk bypass <cmd>` only if output is unusable).
- **Prose & Code Minimality (`Chisle` + `Ponytail`)**: Follow `Chisle` for terse prose and `Ponytail`'s 7-rung ladder (reuse before writing; never cut validation, error handling, security, or accessibility).
- **Session Cost & Continuity (`TokenEconomizer` + `token-optimizer`)**: Let hooks manage loop-guards, checkpoints, and quality scoring automatically.
