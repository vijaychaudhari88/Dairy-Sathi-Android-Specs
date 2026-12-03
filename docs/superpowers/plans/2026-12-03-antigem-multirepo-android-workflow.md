# AntiGem Multi-Repo Android Workflow Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans (recommended on Android ARM64 RAM) or superpowers:subagent-driven-development (when offloaded to AntiGem Server Mode) to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Upgrade and lock the 8-phase (Phases 0–7) multi-repo agentic engineering workflow inside `~/AndroidProjects/dairy-sathi` (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`), integrating `elephant-goldfish-model`, `obra/superpowers`, `mattpocock/skills`, `michael-denyer/pstack-claude`, `addyosmani/agent-skills`, specialist Android/Security/DB skills, cross-provider anti-collusion routing, and a 16 KB page-aligned GitHub Actions APK pipeline.

**Architecture:** Idempotently audit existing Phase 0 files (`AGENTS.md`, `CONSTRAINTS.md`, `SKILLS_REGISTRY.md`, `.agents/skills/`) so completed work is preserved, install only missing Tier 1/Tier 2 delta skills into canonical `.agents/skills/` (symlinked to `.agent/skills` and `.claude/skills`), enforce single-owner `SessionStart` hook arbitration (`obra/superpowers` active; `pstack-claude` and `addyosmani` startup hooks disabled), codify the 5-harness anti-collusion and Errand scoping rules in `AGENTS.md`, and add `.github/workflows/build-android-apk.yml` for milestone APK/AAB builds.

**Tech Stack:** Native Kotlin, Jetpack Compose, Room SQLite (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`), AntiGem ARM64 (`adev`, `agplugin`, `pkg`), GitHub Actions (`ubuntu-latest`, JDK 17, Gradle cache, `zipalign -v -c -P 16 4`), Git.

**Spec:** Attached `AntiGem Multi-Repo Android Workflow (2).pdf` reconciled with `AGENTS.md`, `CONSTRAINTS.md`, and `docs/agents/GLOSSARY.md`.

## Global Constraints
- **Target Runtime:** Personal offline-first native Android app in Kotlin + Jetpack Compose + Room (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`) — strictly NOT a PWA, React, Vite, Dexie, or Expo app.
- **AntiGem Filesystem & Execution Rules:** Keep all project files inside `/data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi` (never `/sdcard`); use `$TMPDIR` (`/data/user/0/ai.antigem/files/usr/tmp`) for temporary files (never `/tmp`, `/usr`, `/etc`); never invoke `sudo`, `su`, `adb`, or `rish` without explicit user permission; never install duplicate skills into global `~/.agents/skills`.
- **ARM64 Phone RAM & Stability Guardrails:** Use `adev ./gradlew --no-daemon` when RAM is tight; run Goldfish `/egm:egm-review` passes sequentially (max 1–2 concurrent sessions); prefer inline `executing-plans` on-device over parallel subagent storms; keep `graphify` active without duplicating heavy local daemon footprints; route tasks to OpenCode if Antigravity (`agy` hub) hits Issue #190 `/bin` PATH errors.
- **Hook, Merge & Compressor Arbitration:** `obra/superpowers` (`using-superpowers`) is the sole `SessionStart` hook; `pstack-models.md` must keep `session hook: off` (`PSTACK_SESSION_HOOK=off`) and `autonomous_merge: disabled` (`autopilot-full` off); run only one prose/diff compressor (`caveman` OR `chisle + tokenleak`), never both.
- **Domain, Locale & CI Invariants:** Pure deterministic Kotlin arithmetic in `domain/` (never LLM math); cattle (`280d`) vs. buffalo (`310d`) gestation, `<30d` cattle-only dehorning, male workflow exclusions, active drug withdrawal milk locks, quarantine locks; Gujarati (`gu-IN`), Hindi (`hi-IN`), English (`en-IN`) with `1.45–1.6x` line-height, `+30%` horizontal buffer, `60dp` touch targets, `7:1` sunlight flat theme, `4:00 AM` dark theme, `₹` lakhs/crores grouping (`₹1,50,000`), `DD/MM/YYYY` dates; GitHub Actions release builds verify 16 KB (`0x4000`) alignment via `zipalign -v -c -P 16 4` and expire artifacts in `7` days.

## Review Focus
1. **Idempotent Upgrade Without Clobbering Existing Phase 0 Work:** `AGENTS.md`, `CONSTRAINTS.md`, `SKILLS_REGISTRY.md`, and 6 project-local Dairy Sathi skills already exist; tasks must inspect and merge new rules rather than overwriting existing domain definitions.
2. **Duplicate `SessionStart` Hook & Global `~/.agents/skills` Collision:** Installing `pstack-claude` or `addyosmani/agent-skills` can double-load skills in Codex/OpenCode or hijack `SessionStart`; verify zero global `~/.agents/skills` duplication and `session hook: off` in `.agents/skills/pstack-models.md`.
3. **Evaluator Collusion & Oversized Diff Blindness:** Generators and reviewers sharing the same model validate shared hallucinations; `AGENTS.md` must lock cross-provider pairing (e.g., OpenCode GLM-5/Kimi building vs. Claude/Gemini/Codex reviewing) and `~100-line` commit sizing.
4. **GitHub Actions Keystore & Free-Tier Quota Traps:** Unpinned debug keystores break Google Sign-In (`drive.appdata` SHA-1 `DEVELOPER_ERROR Code 10`), and uncached builds or long artifact retention exhaust private repo minutes/500 MB storage; verify `workflow_dispatch`/`v*` triggers, Gradle caching, conditional Base64 keystore decoding, and `retention-days: 7`.
5. **16 KB (`0x4000`) ELF Page-Size Alignment Mandate:** Google Play requires 16 KB page-size compatibility; verify the CI workflow executes `zipalign -v -c -P 16 4` on built APKs and flags any unaligned native `.so` libraries.

---

### Task 1: Audit Existing Phase 0 State & Enforce AntiGem Runtime Hygiene

**Files:**
- Inspect: `AGENTS.md`, `CONSTRAINTS.md`, `SKILLS_REGISTRY.md`, `docs/agents/GLOSSARY.md`, `.agents/skills/pstack-models.md`
- Verify symlinks: `.agent/skills` -> `../.agents/skills`, `.claude/skills` -> `../.agents/skills`

- [x] **Step 1: Inspect repository cleanliness, symlinks, and global skill path**
- [x] **Step 2: Verify `pstack-models.md` arbitration flags**
- [x] **Step 3: List currently installed skills in `.agents/skills/`**

---

### Task 2: Install Missing Tier 1 Plugin Components & Tier 2 Delta Skills

**Files:**
- Create/Modify: `.agents/skills/<delta-skill>/SKILL.md`
- Verify: `claude plugin list` / `agplugin list`

- [ ] **Step 1: Verify `addyosmani/agent-skills` full plugin installation (with `agents/` and `references/`)**
- [ ] **Step 2: Pull missing Tier 2 delta skills sequentially into `.agents/skills/`**
- [ ] **Step 3: Audit shell-capable newly added skills and commit**

---

### Task 3: Upgrade `AGENTS.md` & `CONSTRAINTS.md` with Anti-Collusion Matrix & AntiGem v2.0.6 Rules

**Files:**
- Modify: `AGENTS.md`
- Modify: `CONSTRAINTS.md`

- [ ] **Step 1: Update `AGENTS.md` with Cross-Provider Anti-Collusion & Errand Rules**
- [ ] **Step 2: Update `CONSTRAINTS.md` with Change-Sizing & 16 KB Alignment Bars**
- [ ] **Step 3: Commit updated `AGENTS.md` and `CONSTRAINTS.md`**

---

### Task 4: Create GitHub Actions Cloud Release & 16 KB Alignment CI Workflow

**Files:**
- Create: `.github/workflows/build-android-apk.yml`

- [ ] **Step 1: Author `.github/workflows/build-android-apk.yml` following `agentic-actions-auditor` security rules**
- [ ] **Step 2: Validate YAML syntax and commit**

---

### Task 5: Synchronize `SKILLS_REGISTRY.md`, Run Drift Audit, and Execute Full Build Proof Gate

**Files:**
- Modify: `SKILLS_REGISTRY.md`

- [ ] **Step 1: Update `SKILLS_REGISTRY.md` with all installed skills, CI workflow, and cross-provider harness table**
- [ ] **Step 2: Run `/egm:egm-drift-report` to verify zero spec-to-repo drift**
- [ ] **Step 3: Execute fresh CLI unit tests and debug APK build (prove-it-works gate)**
- [ ] **Step 4: Commit `SKILLS_REGISTRY.md` and output clickable file links**
