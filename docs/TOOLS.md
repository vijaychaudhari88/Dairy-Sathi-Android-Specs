# Dairy Sathi — Preserved Skills & Tool Registry (`docs/TOOLS.md`)

> **Lazy-load only.** Read when planning, building, testing, or reviewing. Do **not** copy this registry into `AGENTS.md`. Only `/sdlc` + `python3 scripts/handoff.py next` owns workflow routing.
> **Snapshot basis:** `.agents/skills/` (`220` total dirs = `114` pack-managed via `.sdlc-install.json["managed_hashes"]` + **`106` preserved non-pack skills**; note `accessibility-engineering` is pack-managed). Zero skills deleted or moved in Phase 0.

## Passive Frontmatter Footprint (Metadata Overhead)

| Scope | Dirs | `name + description` Bytes | Est. Tokens (`bytes / 4`) | `description > 500` chars | Broken / Escaped Symlinks |
| :--- | ---: | ---: | ---: | ---: | ---: |
| Preserved non-pack | `106` | `48,334` | `~12,084` | `38` | `0` |
| Pack-managed | `114` | `26,090` | `~6,522` | `2` | `0` |
| **Total `.agents/skills/`** | **`220`** | **`74,424`** | **`~18,606`** | **`40`** | **`0`** |

*Note:* All `106` preserved `SKILL.md` files pass symlink containment and YAML frontmatter checks. Only `mlkit-agent-api` matched router/orchestrator keywords (`"agentic workflows"`) among preserved skills.

---

## 1. Dairy Sathi Project Skills (`6` — `KEEP-ACTIVE`)

| Skill | Phase Owner | Trigger & Scope |
| :--- | :--- | :--- |
| `dairy-herd-reproduction` | `sdlc-coding` / `sdlc-architect` | Cattle (`280d`/`250d`) vs buffalo (`310d`/`270d`) gestation, heat (`વેતર`), AI, calving (`વિયાણ`), dry-off, `<30d` cattle-only dehorning |
| `dairy-indian-farm-accounting` | `sdlc-coding` / `sdlc-architect` | Integer paise ledger conservation, `₹1,50,000` lakhs/crores grouping, `DD/MM/YYYY`, metric `L`/`kg` |
| `dairy-milk-and-coop-math` | `sdlc-coding` / `sdlc-architect` | Sold-first reverse milk allocation (`Home = Total - Sold - Calf - Waste`), co-op fat/SNF payouts, integer `mL`/paise |
| `dairy-vet-and-evp-safety` | `sdlc-coding` / `sdlc-architect` | Active milk withdrawal (`Sold = 0`), quarantine sale/transfer locks, NDDB EVP vs allopathic safety |
| `formal-dairy-sathi` | `sdlc-qa` | **Mandatory High-Assurance gate** (`FormalSafetyInvariantsTest`, seed `0xDA15A71L`) on any `domain/{health,finance,rules}/` edit |
| `verify-dairy-sathi` | `sdlc-qa` | Project CLI gate (`helpers/verify.sh`), Barn/locale guardrails, single-process Robolectric/Room tests, `.verify-evidence/` |

---

## 2. Preserved Specialist Skills (`57` — `KEEP-ACTIVE`)

| Domain Group | Count | Exact Skill Folder Names |
| :--- | ---: | :--- |
| **Android & Compose Core** | `20` | `android-compose-architecture`, `android-compose-best-practices`, `android-compose-ui-guidelines`, `android-compose-ui-patterns`, `android-coroutines-flow`, `android-cross-module-navigation`, `android-dependency-hygiene`, `android-gotchas`, `android-legacy-flow-removal`, `android-module-creation`, `android-motion-animations`, `android-platform-compliance`, `android-room-offline-cache`, `android-working-discipline`, `compose-animations`, `compose-component-design`, `compose-performance`, `compose-state-and-effects`, `edge-to-edge`, `jetpack-compose-performance` |
| **Android UI, Nav, Media & On-Device ML** | `12` | `agp-9-upgrade`, `android-cli`, `camerax`, `litert-runtime`, `localization-l10n`, `material-3`, `material-design-3`, `ml-kit-genai-prompt-api`, `mobile-android-design`, `navigation-3`, `navigation-event`, `r8-analyzer` |
| **Testing, Review & Performance** | `10` | `agent-device`, `android-profiler`, `android-review-agent-comments`, `android-review-checklist`, `anr-audit-and-fix`, `compose-ui-testing-patterns`, `dimensional-analysis`, `pr`, `property-based-testing`, `testing-setup` |
| **Security & Play Policy** | `11` | `agentic-actions-auditor`, `android-intent-security`, `android-jni-security`, `android-permissions-security`, `differential-review`, `fp-check`, `play-policy-insights`, `security-audit`, `security-fuzzing`, `sharp-edges`, `supply-chain-risk-auditor` |
| **SQL & CI** | `4` | `database-schema-designer`, `github-actions`, `sql-database-assistant`, `sql-optimization-patterns` |

---

## 3. Overlap & Pruning Candidates (`43` — `REVIEW-ONLY`, Untouched on Disk)

Move to `$TMPDIR` **only after human approval** (never delete blindly).

| Category | Count | Skills | Why Flagged |
| :--- | ---: | :--- | :--- |
| **UI/design overlaps** | `3` | `impeccable` (`589c`), `interface-design`, `ui-ux-pro-max` | Overlap pack `docs/checklists/ui-{review,native,craft}.md` & `frontend-ui-engineering` |
| **Prose/review/workflow overlaps (muted legacy)** | `10` | `caveman`, `caveman-commit`, `caveman-review`, `code-review-and-quality`, `doubt-driven-development`, `incremental-implementation`, `interview-me`, `planning-with-files` (`606c`), `spec-driven-development` (`578c`), `to-spec` | Overlap `no-prose`, `requesting-code-review`, `egm-review`/`interrogate`, `executing-plans`, `grill-me`, `writing-plans`/`handoff.py`, `egm-draft` |
| **Web / OpenSpec overlaps** | `2` | `accessibility-a11y`, `openspec-archive-change` | Web WCAG overlaps pack `accessibility-engineering`; OpenSpec archive overlaps `templates/SPEC-DELTA.md` |
| **Off-platform / unused by offline Room Android** | `28` | `adaptive` (`834c`), `android-for-cars-parked-apps` (`809c`), `android-xml-to-compose-migration` (`573c`), `appfunctions` (`817c`), `credential-holder` (`681c`), `credential-issuer` (`704c`), `credential-verifier` (`731c`), `display-glasses-with-jetpack-compose-glimmer`, `engage-sdk-integration`, `glance-appwidget-updates-and-memory` (`850c`), `glance-canonical-layouts`, `ink-app-builder` (`634c`), `ink-custom-brush-builder` (`749c`), `ios-to-android` (`1028c`), `leanback-to-compose-tv-migration` (`748c`), `litert-lm` (`744c`), `media3-cast-integration`, `migrate-xml-views-to-jetpack-compose`, `mlkit-agent-api` (`774c`), `phone-number-verification` (`845c`), `play-billing-library-version-upgrade`, `projected-hardware`, `restore-credentials`, `turso-cloud`, `turso-db` (`967c`), `verified-email`, `wear-compose-m3`, `wear-widgets` (`720c`) | Cars, XR glasses, TV, Wear OS, Glance, Ink, iOS-port, Cast, Play Billing, Wallet/Credentials, LiteRT-LM/agentic AI, XML migration, or Turso cloud/Rust DB unused by offline Room SQLite |

*Heavy frontmatter (`description > 500` chars) — `38` preserved skills:* `18` in `KEEP-ACTIVE` (`agentic-actions-auditor`, `android-cli`, `android-compose-architecture`, `android-compose-best-practices`, `android-compose-ui-guidelines`, `android-compose-ui-patterns`, `android-coroutines-flow`, `android-cross-module-navigation`, `android-dependency-hygiene`, `android-gotchas`, `android-jni-security`, `android-legacy-flow-removal`, `android-module-creation`, `android-platform-compliance`, `android-profiler`, `android-room-offline-cache`, `android-working-discipline`, `litert-runtime`) and `20` in `REVIEW-ONLY` (`adaptive`, `android-for-cars-parked-apps`, `android-xml-to-compose-migration`, `appfunctions`, `credential-holder`, `credential-issuer`, `credential-verifier`, `glance-appwidget-updates-and-memory`, `impeccable`, `ink-app-builder`, `ink-custom-brush-builder`, `ios-to-android`, `leanback-to-compose-tv-migration`, `litert-lm`, `mlkit-agent-api`, `phone-number-verification`, `planning-with-files`, `spec-driven-development`, `turso-db`, `wear-widgets`).

---

## 4. Verified Project CLIs, MCPs & Plugin Isolation

| Tool / CLI | Status on Device | Rule / Notes |
| :--- | :--- | :--- |
| `adev ./gradlew ... --no-daemon` | `adev` installed (`/data/user/0/ai.antigem/files/usr/bin/adev`); `./gradlew` present | Single-process only on-device; `java` is managed via `adev` (`java` not on bare `PATH`) |
| `adb` | Installed (`/data/user/0/ai.antigem/files/usr/bin/adb`) | **Do not invoke** unless user explicitly asks |
| `maestro` | Not installed on bare `PATH` | Used on pinned desktop/CI visual QA AVD (`docs/profiles/android.md`) |
| `gh` | Installed (`/data/user/0/ai.antigem/files/usr/bin/gh`) | GitHub PR/CI checks; never auto-merge |
| `python3` | Installed (`/data/user/0/ai.antigem/files/usr/bin/python3`) | Pack scripts (`handoff.py`, `check_careful.py`, `docs/agent-index/lookup.py`) |
| `rtk` / `graphify` | Installed (`~/.local/bin/rtk`, `/data/user/0/ai.antigem/files/usr/bin/graphify`) | Shell compression & `graphify-out/` architecture queries |
| MCPs (lazy/on-demand) | `agy-fast`, `jcodemunch`, `qmd`, `browser_mcp`, `terminal_mcp` | Prefer `agy-fast` batching; never install duplicate skills into `~/.agents/skills` |

**Disabled global plugins (`.claude/settings.local.json`):** `superpowers@superpowers-dev: false`, `egm@egm: false`, `agent-skills@addy-agent-skills: false`. Single-install-method discipline: keep pack-managed skills sourced exclusively from `.sdlc-install.json` and never reinstall removed competing routers.
