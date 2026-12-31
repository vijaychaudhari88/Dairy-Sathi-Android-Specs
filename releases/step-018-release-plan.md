# Release Plan — Step 018 (`TICKET-S018`: Trilingual Baseline XML & Parity Gate)

| Field | Value |
|---|---|
| Package / App ID | `com.vghost.dairysathiapp` |
| Current Version (`app/build.gradle.kts`) | `versionName = "1.0"`, `versionCode = 1` |
| Scope | `values{,-gu,-hi}/{strings,plurals}.xml`, `scripts/check-strings-parity.py`, `tests/test_check_strings_parity.py` |
| Runtime Blast Radius | **Low / dormant** (`BarnStrings.kt` remains authoritative for Compose UI; no Kotlin/Room schema changes) |
| Release Strategy | Google Play **staged rollout** (no rollback button) — recovery: **halt-and-hotfix** |
| Stage Owner | `sdlc-release` |
| Human Approver | **Release manager** (approval required before any tag/CI release/upload) |
| Status | `approved — deferred to next feature milestone (no standalone Play rollout)` |

---

## 1. Pre-Release Verification Status

| Gate | Status | Evidence / Blocker |
| :--- | :--- | :--- |
| String & plural parity | **PASS** | `python3 scripts/check-strings-parity.py` → `OK: 29 strings, 5 plurals in parity` (`0` Devanagari in `values-gu`) |
| Checker unit tests | **PASS** | `python3 -m unittest -v tests/test_check_strings_parity.py` → `8/8 OK` |
| AAPT2 resource merge | **PASS** | `adev ./gradlew mergeDebugResources --no-daemon` → `BUILD SUCCESSFUL` |
| Commit A / Commit B split | **PENDING** | `feat/agriculture-knowledge-base` has uncommitted changes; split app work vs workflow baseline first |
| Production signing key | **BLOCKER (for Play)** | `app/build.gradle.kts:39` still uses `signingConfigs.getByName("debug")` |
| R8 minification & Tier 4 smoke | **BLOCKER (for Play)** | `app/build.gradle.kts:32` has `isMinifyEnabled = false`; enable R8 + keep-rules smoke before public release |
| CI signed APK/AAB + 16 KB check | **PENDING** | GitHub Actions (`ubuntu-latest`) must build release artifact and pass `zipalign -v -c -P 16 4` |

> **Recommendation:** Do **not** cut a standalone Play Store release solely for Step 018. Bundle these baseline XML resources into the next feature milestone release after signing, R8, and 16 KB `zipalign` gates are green.

---

## 2. Staged Rollout Plan (When Ready to Ship)

1. Bump `versionCode` (strictly higher than any previously uploaded Play build; **never reuse a published `versionCode`**).
2. Run GitHub Actions (`ubuntu-latest`) release build to produce signed AAB/APK + archive R8 `mapping.txt` and artifacts.
3. Confirm `zipalign -v -c -P 16 4` passes (`0x4000` ELF 16 KB page-size alignment).
4. Run Tier 4 smoke on physical device / pinned standard `google_apis` AVD (verify `gu-IN`, `hi-IN`, `en-IN` launch, `app_name = ડેરી સાથી` under `gu-IN`, and zero missing resource crashes).
5. Roll out in stages: **Internal track** → **5%** → **20%** → **50%** → **100%** (pause ≥24h per stage; monitor crash rate, ANR rate, and resource-load errors).

---

## 3. Recovery / Halt-and-Hotfix Plan (No Play Rollback Button)

Google Play Console has **no rollback button**:

1. **Halt rollout** immediately in Play Console if crash rate, ANR, or `Resources.NotFoundException` regresses.
2. Disable offending paths via the **remote feature-flag kill switch** (where applicable).
3. Cut a **hotfix with a strictly higher `versionCode`** (users already on a bad build remain on it until updating).
4. Archive the halted AAB, R8 `mapping.txt`, and root-cause note for Phase 9 (`/sdlc-operate` / postmortem).
5. For **local-only revert before merge**: revert only the Step 018 commit (zero Room migrations or persisted user data affected).
