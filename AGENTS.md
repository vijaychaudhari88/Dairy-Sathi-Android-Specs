# Dairy Sathi — Agent Instructions (`AGENTS.md`)

Single source of truth for Antigravity, Claude Code, and OpenCode.

## App & Stack
- **Dairy Sathi**: Personal, offline-first **native Android app** (NOT a PWA).
- **Stack**: Kotlin + Jetpack Compose + Room (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`).
- **Shared Workspace**: `docs/agents`, `docs/adr`, `docs/designs`, `docs/tickets`, `.agents/skills` (symlinked from `.agent/skills` and `.claude/skills`), `progress.md`, `retro.md`.

## AntiGem Environment Rules
- Keep all project files inside `$HOME/AndroidProjects/dairy-sathi` (never `/sdcard`).
- Use `$TMPDIR` for temporary files (never `/tmp`, `/usr`, or `/etc`).
- Never invoke `sudo`, `su`, `adb`, or `rish` unless explicitly asked by the user.
- Show created files as clickable links: `[name](/abs/path/file.ext)`.

## Build & Test Commands
- Unit tests: `adev ./gradlew testDebugUnitTest`
- Debug APK: `adev ./gradlew assembleDebug`
- Pass `--no-daemon` if device RAM is tight.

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
