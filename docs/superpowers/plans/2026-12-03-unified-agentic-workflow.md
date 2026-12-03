# Unified Agentic Engineering Workflow Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:executing-plans` (recommended on Android ARM64 RAM) to implement this plan task-by-task sequentially.

**Goal:** Operationalize the conflict-free 7-stage / 8-phase unified agentic engineering workflow (`obra/superpowers` + `pstack-claude` + `mattpocock/skills` + `addyosmani/agent-skills` + `google/elephant-goldfish-model` + `openspec` + `graphify`) inside `/data/user/0/ai.antigem/files/home/AndroidProjects/dairy-sathi` for native Kotlin + Jetpack Compose + Room (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`) Android development.

**Architecture:** Use `graphify` (`~/graphify-out/` and project-local `graphify-out/`) for persistent codebase knowledge-graph queries (`pxpipe`, `basemind`, and `trail` are intentionally skipped on this device), and consolidate stage-gated workflow skills in `.agents/skills/` (symlinked from `.agent/skills` and `.claude/skills`). Enforce single-owner hook arbitration (`obra/superpowers` owns `SessionStart`; `pstack-claude` and `addyosmani` startup hooks are disabled) and write immutable project contracts (`CONSTRAINTS.md`, `AGENTS.md`, `GLOSSARY.md`, `SKILLS_REGISTRY.md`) on disk.

---

## Tasks

- [x] **Task 1: Persist Implementation Plan & Record Graphify Infrastructure**
  - Skip `pxpipe`, `basemind`, and `trail` (using `graphify` for codebase graph queries).
  - Enforce single prose compressor rule (`caveman` only).
- [x] **Task 2: Verify Canonical Skill Symlinks & Install Tier 1 Plugins (`obra/superpowers` + `google/elephant-goldfish-model`)**
  - Verify `.agent/skills -> ../.agents/skills` and `.claude/skills -> ../.agents/skills`.
  - Install `obra/superpowers` and `google/elephant-goldfish-model`.
- [x] **Task 3: Install & Arbitrate `pstack-claude` + Curated Tier 2 Workflow & Android Skills**
  - Configure `.agents/skills/pstack-models.md` with `session hook: off` (`PSTACK_SESSION_HOOK=off`) and `autonomous_merge: disabled`.
  - Install curated Tier 2 skills into `.agents/skills/` (native Android stack only; no React/Vite/Expo packs).
  - Add `.maestro/diffs/` to `.gitignore`.
- [x] **Task 4: Author `CONSTRAINTS.md` (Quality Contract & Anti-Drift Lock)**
  - Lock Kotlin + Jetpack Compose + Room (`SDK 36`), ₹0 cost cap, deterministic `domain/` math, `60dp` touch targets, `7:1` sunlight flat + `4:00 AM` dark themes, `1.45–1.6x` Indic line-height, `+30%` width buffer, `<10ms`/`<50ms`/`<100ms` latency budgets, and `~100-line` commit norm.
- [x] **Task 5: Reconcile `AGENTS.md`, `docs/agents/GLOSSARY.md`, OpenSpec & Design System Tokens**
  - Update `AGENTS.md` with 8-phase workflow, hook arbitration table, Karpathy's 4 rules, and sequential 1–2 Goldfish cap.
  - Create `.interface-design/system.md`, `openspec/project.md`, `openspec/specs/.gitkeep`, `openspec/changes/.gitkeep`, and `.maestro/baselines/.gitkeep`.
- [x] **Task 6: Generate Repo-Local Domain & Verification Skills**
  - Create `dairy-herd-reproduction`, `dairy-vet-and-evp-safety`, `dairy-milk-and-coop-math`, `dairy-indian-farm-accounting`, `verify-dairy-sathi`, and `formal-dairy-sathi` in `.agents/skills/`.
- [x] **Task 7: Generate `SKILLS_REGISTRY.md`, Run EGM/Graphify Baseline & Verify Build**
  - Write `SKILLS_REGISTRY.md`.
  - Verify `adev ./gradlew testDebugUnitTest && adev ./gradlew assembleDebug` passes cleanly.
