# Dairy Sathi

Offline-first native Android application (`com.vghost.dairysathiapp`) for rural Indian dairy herd management, breeding/reproduction tracking, veterinary health & drug withdrawal locks, and deterministic milk/farm accounting.

- **Operating contract:** [AGENTS.md](./AGENTS.md)
- **Quality & safety constraints:** [CONSTRAINTS.md](./CONSTRAINTS.md)
- **Domain glossary:** [docs/agents/GLOSSARY.md](./docs/agents/GLOSSARY.md)
- **Architecture decision:** [docs/adr/ADR-001-native-kotlin-compose-room.md](./docs/adr/ADR-001-native-kotlin-compose-room.md)
- **Spec/plan index:** [docs/agent-index/README.md](./docs/agent-index/README.md)

## Architecture

```mermaid
flowchart TD
    UI["ui/ (Jetpack Compose + Material 3)"] --> VM["ViewModels & State Holders"]
    VM --> Domain["domain/ (Pure Kotlin rules & safety locks)"]
    VM --> Data["data/ (Room v6, DataStore, Backup, Media)"]
    Services["services/ (WorkManager audits & backups)"] --> Data
    Services --> Domain
    Data --> Core["core/ (Dispatchers, Crypto, i18n, DI)"]
    Data --> SQLite[("SQLite (WAL + foreign_keys=ON)")]
```

- **Local-only barn runtime (₹0 cost):** All domain math, biological locks, search (`@Fts4` + phonetic/Levenshtein), and backups execute on-device offline.
- **Languages:** Gujarati (`gu-IN` primary), Hindi (`hi-IN`), English (`en-IN` fallback with inline `EN` badge).
- **Themes:** Sunlight Flat (`>= 7:1` contrast, `2.dp` borders, `0.dp` elevation) and 4:00 AM Night Vision Dark (zero blue/green light).

## Package Contracts

| Directory | Role |
| :--- | :--- |
| [app/src/main/java/com/vghost/dairysathiapp/](./app/src/main/java/com/vghost/dairysathiapp/README.md) | App entry points, `core/`, `data/`, `domain/`, `services/`, and `ui/` |
| [app/src/main/java/com/vghost/dairysathiapp/domain/](./app/src/main/java/com/vghost/dairysathiapp/domain/README.md) | Pure Kotlin biological, withdrawal, quarantine, accounting, and theme rules |
| [app/src/main/java/com/vghost/dairysathiapp/data/](./app/src/main/java/com/vghost/dairysathiapp/data/README.md) | Room v6 database, migrations (`3->4`, `4->5`, `5->6`), backup, media, and repos |
| [scripts/](./scripts/README.md) | SDLC baton/receipt gates, KB indexing/ingest tools, and locale parity checks |
| [docs/agent-index/](./docs/agent-index/README.md) | Machine-readable index of 63 PRD specs and 50 implementation phases |

## Verification Commands

Authoritative version pins live in [gradle/libs.versions.toml](./gradle/libs.versions.toml). Run **one** Gradle process at a time on-device:

- Unit & Robolectric tests: `adev ./gradlew testDebugUnitTest --no-daemon`
- Debug APK build: `adev ./gradlew assembleDebug --no-daemon`
- Release APK size budget (`14 MB` warn / `15 MB` fail / `20 MB` escalation): `./gradlew verifyApkSizeBudget`
- Localization parity check: `python3 scripts/check-strings-parity.py`
- PRD/plan index drift check: `python3 docs/agent-index/lookup.py check`
