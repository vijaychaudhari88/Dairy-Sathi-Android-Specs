# Dairy Sathi — Skills & Plugin Registry (`SKILLS_REGISTRY.md`)

Canonical routing table for Antigravity, Claude Code, and OpenCode. All project-local and Tier 2 skills live in `.agents/skills/` (symlinked from `.agent/skills` and `.claude/skills`).

---

## 1. Hook Arbitration & Token Economy
- **Sole `SessionStart` Hook**: `obra/superpowers` (`using-superpowers`).
- **Disabled Startup Hooks**: `pstack-claude` (`session hook: off`, `PSTACK_SESSION_HOOK=off` in `.agents/skills/pstack-models.md`) and `addyosmani/agent-skills` (`using-agent-skills` suppressed).
- **Autonomous Merge**: Disabled (`autonomous_merge: disabled`, `autopilot-full: disabled`).
- **Prose Compressor**: `JayPokale/Chisle` (`3.14.2`, sole active prose compressor across Claude Code `chisle@chisle`, OpenCode `~/.config/opencode/AGENTS.md` + `plugins/chisle.js`, and Antigravity `.agents/rules/chisle.md`; `CHISLE_COMPRESS=0` on Antigravity `run_command` so `rtk` stays sole shell rewriter; `caveman` retired to avoid stacking).
- **Session Cost & Loop Control**: `microsoft/TokenEconomizer` (`~/.local/share/TokenEconomizer`, `microskills=envfacts+distiller`, `toolprune=auto`, `loopguard=nudge`) wired across Antigravity (`agy`), Claude Code (`tokeneconomizer@tokeneconomizer`), and OpenCode (`~/.config/opencode/plugins/tokeneconomizer.ts`).
- **Context Continuity & Quality Scoring**: `alexgreensh/token-optimizer` (`5.13.87`) wired across Claude Code (`token-optimizer@alexgreensh-token-optimizer`, quality bar + smart compaction + trends/dashboard, patched for Termux Python missing `os.link`), Google Antigravity (`~/.gemini/config/plugins/token-optimizer`, `TOKEN_OPTIMIZER_BASH_COMPRESS=0` so `rtk` stays sole `run_command` rewriter), and OpenCode (`"plugin": ["token-optimizer-opencode"]` in `~/.config/opencode/opencode.json`).
- **Symbol-Level AST Code Retrieval**: `jgravelle/jcodemunch-mcp` (`1.108.524`, installed in `proot-distro` `ubuntu` `/opt/jcodemunch-venv` and wrapped at `~/.local/bin/jcodemunch-mcp`) wired across Claude Code (`claude mcp add -s user jcodemunch` + `~/.claude/skills/jcodemunch/SKILL.md`), Google Antigravity (`~/.gemini/config/mcp_config.json` + `~/.gemini/skills/jcodemunch`), and OpenCode (`~/.config/opencode/opencode.json` under `mcp.jcodemunch`).
- **Code-Minimality & Reuse Discipline**: `DietrichGebert/ponytail` (`5.3.3`, 7-rung code-minimality ladder + `/ponytail-review`, `/ponytail-audit`, `/ponytail-debt`, `/ponytail-gain`) wired across Claude Code (`ponytail@ponytail`), Google Antigravity (`~/.gemini/config/plugins/ponytail`, 6 skills), and OpenCode (`"@dietrichgebert/ponytail"` in `~/.config/opencode/opencode.json`).
- **Antigravity Latency & Batching**: `INK-Q/agy-fast` (`v0.3.4`, `~/.gemini/config/plugins/agy-fast`, 5 eager MCP tools: `batch_search`, `apply_edits`, `read_slices`, `quick_outline`, `run_checks` + sub-500ms `SessionStart` snapshot).
- **Codebase Graph**: `graphify` (`~/graphify-out/` and project-local `graphify-out/`). `pxpipe`, `basemind`, and `trail` are not used on this device.

---

## 2. Tier 1 Plugins (Global `claude plugin`)
| Plugin | Version | Role | Active Phases |
| :--- | :--- | :--- | :--- |
| `superpowers@superpowers-dev` | `7.0.2` | Process backbone (`SessionStart`, `brainstorming`, `writing-plans`, `executing-plans`, `using-git-worktrees`, `test-driven-development`, `finishing-a-development-branch`) | Phases 0, 2, 3, 6 |
| `egm@egm` | `0.2.0` | Elephant Discovery (`/egm:egm-discover`), Stateless Goldfish Review (`/egm:egm-review`, sequential 1–2 max), Drift Audit (`/egm:egm-drift-report`) | Phases 1, 2, 7 |
| `agent-skills@addy-agent-skills` | `1.x` | Full SDLC plugin (`agents/` + `references/`); `using-agent-skills` startup hook suppressed in favor of `superpowers` | Phases 0, 1, 3, 4, 6 |

---

## 3. Project-Local Domain & Verification Skills (`.agents/skills/`)
| Skill | Purpose | Active Phases |
| :--- | :--- | :--- |
| `dairy-herd-reproduction` | Cattle (`280d`/`250d`) vs. Buffalo (`310d`/`270d`) gestation, `<30d` cattle-only dehorning, male exclusions | Phases 1, 3, 4 |
| `dairy-vet-and-evp-safety` | Drug milk withdrawal locks (`Sold = 0`), quarantine locks, NDDB EVP formulary | Phases 1, 3, 4 |
| `dairy-milk-and-coop-math` | Sold-first reverse allocation (`Home = Total - Sold - Calf - Waste`), fat/SNF payouts | Phases 1, 3, 4 |
| `dairy-indian-farm-accounting` | Integer paise precision, `₹1,50,000` lakhs/crores grouping, `DD/MM/YYYY`, `L`/`kg` | Phases 1, 3, 4 |
| `verify-dairy-sathi` | `/verify-dairy-sathi`: `adev ./gradlew testDebugUnitTest --no-daemon && adev ./gradlew assembleDebug --no-daemon` + Barn UI & anti-drift gate (executes `/verification-before-completion` 5-step gate) | Phases 3, 4, 5, 6 |
| `verification-before-completion` | `/verification-before-completion`: Universal Iron Law + 5-Step Gate (`Identify → Run → Read → Verify → Claim`) before any completion claim, commit, or merge | Phases 3, 4, 5, 6 |
| `formal-dairy-sathi` | `/formal-dairy-sathi`: Property & state-machine invariant tests for biological/withdrawal/quarantine/ledger rules | Phases 3, 4 |

---

## 4. Tier 2 Workflow & Specialist Skills (`.agents/skills/`)
| Group | Key Skills | Active Phases |
| :--- | :--- | :--- |
| **pstack-claude** | `setup-pstack`, `poteto-mode`, `architect`, `blast-radius`, `benchmark-checklist`, `principle-prove-it-works`, `create-verification-skill`, `create-formal-verification-skill`, `automate-me`, `interrogate`, `no-comments` | Phases 2, 4, 6 |
| **mattpocock/skills** | `setup-matt-pocock-skills`, `domain-modeling`, `grill-with-docs`, `prototype`, `to-spec`, `to-tickets`, `wayfinder`, `improve-codebase-architecture`, `retro`, `handoff`, `pr` | Phases 1, 2, 7 |
| **addyosmani/agent-skills** | `constraint-driven-development`, `interview-me`, `spec-driven-development`, `incremental-implementation`, `code-review-and-quality`, `security-and-hardening`, `doubt-driven-development`, `shipping-and-launch` | Phases 0, 1, 3, 4, 6 |
| **OpenSpec & Planning** | `openspec-archive-change`, `planning-with-files` | Phases 2, 7 |
| **Native Android & Compose** | `android-compose-architecture`, `android-compose-best-practices`, `android-compose-ui-guidelines`, `android-compose-ui-patterns`, `android-coroutines-flow`, `android-room-offline-cache`, `jetpack-compose-performance`, `mobile-android-design`, `material-3`, `navigation-3`, `agp-9-upgrade`, `edge-to-edge`, `camerax`, `android-profiler`, `anr-audit-and-fix`, `testing-setup` | Phases 3, 4, 5 |
| **UI, Locale & A11y** | `interface-design`, `impeccable`, `localization-l10n`, `accessibility-a11y` | Phases 1, 5 |
| **DB, Security & Testing** | `database-schema-designer`, `sql-database-assistant`, `sql-optimization-patterns`, `turso-db`, `turso-cloud`, `differential-review`, `fp-check`, `sharp-edges`, `dimensional-analysis`, `security-audit`, `security-fuzzing`, `supply-chain-risk-auditor`, `agentic-actions-auditor`, `property-based-testing`, `agent-device`, `ci-cd-and-automation`, `github-actions` | Phases 2, 3, 4 |
| **Token Economy** | `chisle` (`chisle@chisle` `3.14.2` — active prose + PostToolUse compressor; `caveman` retired) | All Phases |

---

## 5. Cross-Provider Anti-Collusion & CI Offload
- **Antigravity (`agy` CLI)**: Primary Elephant orchestrator, Compose UI, sequential Goldfish dispatch (1–2 max); fallback to OpenCode on Issue #190 `/bin` PATH errors.
- **Claude Code** (`claude` / `free-claude-code` `localhost:8082`): Domain modeling, `CONSTRAINTS.md`, `/formal-dairy-sathi`, `/blast-radius`, `/ship` parallel panel.
- **OpenCode** (`opencode serve`, dual NVIDIA NIM `z-ai/glm5` / `kimi-k2.5`): Kotlin `domain/` math, Room DAOs/migrations, JUnit/property tests, `/verify-dairy-sathi`, `/egm:egm-drift-report`.
- **Codex** (`codex app-server`): Independent adversarial `/interrogate` reviewer & Plan Mode cross-checks.
- **GitHub Actions** (`.github/workflows/build-android-apk.yml`): Cloud release `.apk` builds, `zipalign -v -c -P 16 4` 16 KB alignment check, `retention-days: 7`.

---

## 6. Deferred Tier 3 Milestone Packs
Deferred until needed (e.g., Play Store release, multi-module extraction, or ML Kit on-device OCR): `play-policy-insights`, `r8-analyzer`, `litert-lm` (already staged in `.agents/skills/` for future milestones).

---

## 7. Official Android CLI / Studio & Community UI/UX Skill Routing Matrix
Curated Jetpack Compose hot-set for Phases 1–5 (conserves RAM/context on-device):

| Skill (`@skill-name` / `/slash`) | Dairy Sathi Scope | Active Phases | Mandatory Barn Override |
| :--- | :--- | :--- | :--- |
| `@edge-to-edge` | `enableEdgeToEdge()`, `WindowInsets.statusBars`, `WindowInsets.navigationBars`, `imePadding()` (`targetSdk = 36`) | Phases 3, 5 | Extend solid `#FFFFFF` / `#000000` bar surfaces behind system bars; apply `statusBarsPadding()` (`BarnTopHeader`) and `navigationBarsPadding()` (`BarnBottomNavBar`) so `60.dp` controls never overlap system clocks or 3-button/gesture bars |
| `@navigation-3`, `@adaptive`, `android-cross-module-navigation` | Type-safe backstack, predictive back, `WindowSizeClass` (`360dp+` phone, `280.dp`/`320.dp` drawer) | Phases 2, 3, 5 | Zero horizontal slide animation (`animation: 'none'` / instant state switch) on `60.dp` bottom nav |
| `@mobile-android-design`, `@material-3`, `material-design-3` | Semantic M3 tokens, `contentDescription` a11y, stateless `ScreenContent` + MVI ViewModel hoisting | Phases 1, 3, 5 | Override MD3 `48.dp` targets with `60.dp` (`72.dp` primary Save/Delete CTAs); override Dynamic Color with `7:1` Sunlight Flat (`2.dp` borders, `0.dp` shadow, explicit `contentColor = #FFFFFF` on `#111827`) & `4:00 AM` Night Vision (`#000000` / `#1A0505` / `#7F1D1D` / `#FCA5A5` / `#F59E0B` amber FAB) |
| `@interface-design`, `@impeccable`, `@ui-ux-pro-max` | Persistent `.interface-design/system.md` tokens, deterministic overflow/contrast checks, lactation/financial charts | Phases 1, 3, 5 | Wrapping `FlowRow` (`>= 60.dp` chips) instead of single-line `Row`s for Indic chips; `1.45x–1.6x` line-height, `+30%` horizontal buffer, zero `...` ellipsis truncation on animal names/tags |
| `@compose-animations`, `android-motion-animations` | State-driven transitions, Reduce Motion, barn haptics | Phases 3, 5 | Exact haptics: `10ms` tab tap, `30ms` save, `50ms` FAB 1s long-press, `2×20ms` validation error |
| `@compose-ui-testing-patterns`, `testing-setup`, `accessibility-a11y`, `localization-l10n` | Previews, Robolectric `ui-test-junit4` (`w360dp` & `w412dp`), TalkBack labels, Loopback ADB screenshots | Phases 3, 5 | Assert visible non-zero CTA text bounds, `FlowRow` width containment, `>= 16.dp` FAB clearance, and `<100ms` `gu-IN` → `hi-IN` → `en-IN` hot-swap |

### Dormant / Excluded Skills (Never Invoke)
100% greenfield Jetpack Compose app — keep uninstalled/untriggered to conserve context and phone storage:
- XML-to-Compose: `migrate-xml-views-to-jetpack-compose`, `android-xml-to-compose-migration`
- Non-phone/tablet form factors: Wear OS (`wear-compose-m3`, `wear-widgets`), TV (`leanback-to-compose-tv-migration`), XR (`display-glasses-with-jetpack-compose-glimmer`, `projected-hardware`), Android Auto (`android-for-cars-parked-apps`)

### Pre-Install Skill Script Security Gate (Phase 0)
Before installing or updating any community or CLI skill:
1. Install strictly into `.agents/skills/` via `android skills add <skill-name> --project=.` (or lean `npx skills@latest add ... --skill <name>`), never global `~/.agents/skills/`.
2. Inspect any bundled scripts inside `.agents/skills/<skill-name>/` before adding or executing them.
