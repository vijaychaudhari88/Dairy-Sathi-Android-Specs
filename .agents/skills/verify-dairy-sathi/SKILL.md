---
name: verify-dairy-sathi
description: Mandatory CLI verification gate (/verify-dairy-sathi) proving Dairy Sathi unit tests, debug APK build, Room persistence, and Barn UI constraints pass before claiming completion.
---

# Verify Dairy Sathi (`/verify-dairy-sathi`)

Apply before declaring any task or feature complete. Enforces the `/verification-before-completion` **Iron Law** (*no completion claims without fresh verification evidence*) and **5-Step Gate Function** (`1. Identify → 2. Run → 3. Read → 4. Verify → 5. Claim`) sequentially (only one `adev ./gradlew ... --no-daemon` command at a time).

## 5-Step Gate Execution
1. **Identify:** Name the exact Gradle task, unit/UI test suite, and acceptance criteria for the current ticket or Phase 6 merge.
2. **Run:** Execute `adev ./gradlew testDebugUnitTest --no-daemon` (`--rerun-tasks` for Phase 6 merges), wait for completion, then execute `adev ./gradlew assembleDebug --no-daemon`.
3. **Read:** Inspect full current-turn stdout/stderr and verify `exit code 0` (`BUILD SUCCESSFUL`).
4. **Verify:** Run the **Verification Checklist** below and perform a line-by-line acceptance checklist audit against `CONSTRAINTS.md` and the active ticket.
5. **Claim:** Report only directly observed results, counts, and exit codes.

## Verification Checklist
1. **Unit Tests (Fresh Run)**:
   ```bash
   adev ./gradlew testDebugUnitTest --no-daemon
   ```
   Confirm all `domain/`, formatter, and repository tests pass with zero skipped/relaxed assertions (use `--rerun-tasks` for Phase 6 merges).
2. **Debug APK Build (Fresh Run)**:
   ```bash
   adev ./gradlew assembleDebug --no-daemon
   ```
   Confirm `BUILD SUCCESSFUL` with zero compilation or resource errors.
3. **Room & Offline-First Check**:
   - Verify Room entities, DAOs, and migrations compile cleanly and preserve offline-first local storage (`< 10ms` write target).
4. **Barn UI & Locale Audit**:
   - Minimum `60.dp` touch targets on interactive controls.
   - Primary actions in bottom-40% dominant thumb reach zone.
   - Sunlight Flat (`>= 7:1` contrast, `2.dp` borders, `0.dp` elevation) and `4:00 AM` Night Vision Dark themes intact.
   - Indic (`gu-IN`, `hi-IN`) line-height `1.45x–1.6x` and `+30%` horizontal buffer.
   - Indian `₹` lakhs/crores (`₹1,50,000`), `DD/MM/YYYY`, `L`/`kg`.
5. **Anti-Drift Check**:
   - Zero React, Vite, Dexie, Workbox, Expo, or PWA artifacts.
