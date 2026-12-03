---
name: verify-dairy-sathi
description: Mandatory CLI verification gate (/verify-dairy-sathi) proving Dairy Sathi unit tests, debug APK build, Room persistence, and Barn UI constraints pass before claiming completion.
---

# Verify Dairy Sathi (`/verify-dairy-sathi`)

Apply before declaring any task or feature complete. Never claim success from "it looks right" or memory — run the real commands and inspect actual output.

## Verification Checklist
1. **Unit Tests (Fresh Run)**:
   ```bash
   adev ./gradlew testDebugUnitTest
   ```
   Confirm all `domain/`, formatter, and repository tests pass with zero skipped/relaxed assertions.
2. **Debug APK Build (Fresh Run)**:
   ```bash
   adev ./gradlew assembleDebug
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
