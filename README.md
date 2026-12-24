# Dairy Sathi (તમારા ડેરીનો સાથી) — Native Android PRD, Specs & Implementation Plan

Offline-first, zero-cost-forever **Native Android** specification suite, dependency-sorted **50-phase / 300-step** build plan, and **3-layer AI-agent index** for rural Gujarat dairy farmers (5–50 animals; scales to 300+).

> **Repo status:** Specification, planning, and indexing repository — **Android source code (`com.dairysathi.app`) is not scaffolded yet.** Start implementation at [Phase 01 (Steps 001–006)](docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md).
>
> **Important for humans & AI agents:** Treat [`docs/prd/`](docs/prd/README.md) and [`docs/plan/`](docs/plan/implementation-plan/README.md) as the **only canonical source of truth**. [`docs/sources/`](docs/sources/) holds archived legacy PWA research exports (31 MB, 106 `.md` files + 2 `.zip` archives) kept solely for provenance — **never search or code from it.**

---

## Key Numbers (Verified)

| Layer | Metric |
| :--- | :--- |
| **Canonical Corpus** | `90` Markdown files (`77` in `docs/prd/` · `13` in `docs/plan/`) |
| **PRD & Technical Specs** | `12` domain modules · `63` atomic feature specs · `10` ADRs (`v12.0-consolidated`) |
| **Implementation Plan** | `10` tracks · `50` phases · `300` steps (`6`/phase) · `32`-phase critical path · `0` forward deps |
| **Indexed Code Targets** | `501` normalized file paths mapped to phase, step, line range & PRD specs |
| **Canonical Registries** | `23` Alerts · `20` Reports · `18` Settings · `52` Room/cache tables · `20` compound indexes · `9` auto-triggers · `6` validation categories (`A–F`) · `8` WorkManager jobs · `6` FSMs · `24` resolved conflicts |
| **Knowledge Graph** | `592` nodes · `1,980` directed `EXTRACTED` edges · `13` communities (`0` isolates) |

---

## For AI Agents (Read This First)

Follow this protocol before reading any spec, plan, or source file:

1. **Read the pinned rules & ledger first:**
   - [AGENTS.md](AGENTS.md) — token hygiene, subagent limits, quality guardrails
   - [CONTEXT_LEDGER.md](CONTEXT_LEDGER.md) — anchored invariants that must survive compaction
   - [docs/INDEX.md](docs/INDEX.md) — 1-call lookup router across all 3 index layers
2. **Locate narrowly — never scan `docs/sources/` or bulk-read large folders:**
   - Exact phase, step, spec, file, or canonical ID → [`docs/agent-index/lookup.py`](docs/agent-index/README.md) (supports `--json` before the subcommand)
   - Full-text BM25 Markdown search → project-local `.qmd/` via `~/.local/share/pnpm/bin/qmd` (`dairy-sathi-prd`, `dairy-sathi-plan`; BM25 lexical only on Android — do not use `vec:`/`hyde:`)
   - Cross-module relationships & impact paths → project-local `graphify-out/` via `graphify` (`--undirected` goes **after** positional args in `graphify path`)
3. **Hard exclusions:** Never read or grep `docs/sources/` (excluded in [`.ignore`](.ignore), [`.graphifyignore`](.graphifyignore), `.qmd/`, and `docs/agent-index/`). For provenance or conflict history, open [SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md](docs/prd/SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md).
4. **Stay truthful & stub-free:** Zero deferred-work comments, placeholder markers, or elided code blocks (enforced by `bash scripts/check-stubs.sh`). Do not skip validation or delete failing tests.
5. **Before coding Phase 01 on this public repo:** Create a `.gitignore` covering `build/`, `.gradle/`, `local.properties`, `*.keystore`, `*.jks`, and `google-services.json` so build outputs and credentials are never committed.

### 1-Call Agent Lookup Cheat Sheet

```bash
# 1. Structured exact lookup (zero external dependencies; add --json before subcommand for JSON)
python3 docs/agent-index/lookup.py phase 26
python3 docs/agent-index/lookup.py step 153
python3 docs/agent-index/lookup.py spec 5.2
python3 docs/agent-index/lookup.py file RecordAiUseCase
python3 docs/agent-index/lookup.py id ADR-05          # Also: alert:17, table:calving_records, report:5, setting:10, fsm:dry_period, trigger:1, cat:A, worker:NightlyAuditWorker, conflict:7
python3 docs/agent-index/lookup.py search "36h split" --scope all --limit 8
python3 docs/agent-index/lookup.py deps P26
python3 docs/agent-index/lookup.py ready P01,P02,P03
python3 docs/agent-index/lookup.py check             # SHA-256 freshness check

# 2. Full-text BM25 search (project-local .qmd/; uses ~/.local/share/pnpm/bin/qmd on Termux/Android)
~/.local/share/pnpm/bin/qmd search "BYOS Drive" -c dairy-sathi-prd
~/.local/share/pnpm/bin/qmd get qmd://dairy-sathi-prd/03-database-schema/3.5-byosmediaobject-embedded-descriptor-v3-5-0.md:1:45

# 3. Knowledge graph traversal (project-local graphify-out/)
graphify query "Calving transaction"
graphify path "Alert 17" "Phase 28" --undirected
graphify explain "Phase 26"

# 4. Deterministic quality guardrail
bash scripts/check-stubs.sh
```

> **Note for non-Termux environments:** Replace `~/.local/share/pnpm/bin/qmd` with `qmd` if it is on your `PATH`.

---

## Pinned Architecture Invariants

| Concern | Decision (ADR) | Contract |
| :--- | :--- | :--- |
| **Platform & Target** | `ADR-01` | `com.dairysathi.app` · Kotlin `2.5.0` · AGP `9.5.3` / Gradle `9.6` · **JDK 21 min** · Compose BOM `2026.11.00` · Material 3 `1.5.0` · Hilt `2.61` · SDK `26–36` · 16 KB aligned · **target `<15 MB` R8 APK** |
| **Local Database** | `ADR-02` | Room `2.8.5` SQLite **schema `v3.5.0`** (WAL mode, no `room-ktx`, optional `net.zetetic:sqlcipher-android:4.22.0@aar`, 16 KB aligned) · `52` tables · `20` compound `@Index` annotations |
| **Timestamps & IDs** | `ADR-03` | Dual-timestamp & clock-drift architecture (`2.5`, `3.1`) |
| **Search** | `ADR-04` | SQLite **FTS5** virtual tables + Room triggers + Kotlin EN/HI/GU transliteration |
| **Alerts** | `ADR-05` | **23 unique Alert IDs (`1–23`)** — 1–14 baseline, 15–16 Insurance, 17–21 PLM, 22–23 Transition V11.10; zero stored derived fields |
| **Design System** | `ADR-06` | `DESIGN_SYSTEM.md` v1.0 · `#2E7D32` Forest Green · `#FF6D00` Safety Orange CTA · WCAG AAA (7:1) · Night Vision `#000000`/`#FF0000` · `60dp`/`72dp` targets · `Roboto Mono` · `Noto Sans Gujarati` |
| **Finance** | `ADR-07` | "No-Wallet" ledger + `v12.0` Quick Save rule (parent save → `General` virtual leaf) |
| **Bio & Safety** | `ADR-08` | Milk withdrawal warning + audit-logged override · 13 mo Heat / 15 mo AI · Cow 280d/75d dry, Buffalo 310d/90d dry · Dehorning cow calves only (`6–12 wk` optimal, `>150d` overdue) |
| **Storage & AI** | `ADR-09` | BYOS Google Drive (`drive.file`, 300 KB WebP, **0 B Firebase Storage** — Storage & Phone OTP require Blaze) · **Firebase AI Logic + App Check** (`gemini-3.5-flash-lite` / `3.8-flash`, dynamic AI Studio limits) · opt-in BiometricPrompt + Keystore BYOK (`100 req/d`, `500K tok/d` breaker) · optional **LiteRT-LM Gemma 3** · Mock Data `sync_status: 'excluded'` |
| **Distribution & Plan** | `ADR-10` | Google Play Store + direct signed APK sideload OTA · **50 Phases / 300 Steps** |

*(Full rationale lives in [1.5 Canonical ADRs](docs/prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md).)*

---

## Repository Map

```text
.
├── README.md                  # You are here (human + AI agent entry point)
├── AGENTS.md                  # Agent token-economy, compaction & quality rules
├── CONTEXT_LEDGER.md          # Anchored invariants surviving context compaction
├── .ignore / .graphifyignore  # Excludes docs/sources/ and generated noise from search/graph
├── scripts/
│   └── check-stubs.sh         # Deterministic TODO / FIXME / placeholder guardrail
├── docs/
│   ├── INDEX.md               # AI Agent Index Hub (3-layer lookup guide)
│   ├── prd/                   # Canonical PRD & Specs: 12 modules, 63 atomic files + conflict matrix
│   ├── plan/
│   │   ├── IMPLEMENTATION_ROADMAP.md
│   │   ├── PRD_TSD_SYNTHESIS_PLAN.md
│   │   └── implementation-plan/   # Master DAG + track-01..10 (50 phases, 300 steps)
│   ├── agent-index/           # Layer 1: lookup.py, rebuild.py & deterministic JSON indexes
│   └── sources/               # ARCHIVE ONLY (31 MB legacy PWA dump + zips — do not search)
├── .qmd/                      # Layer 2: project-local QMD BM25 index (dairy-sathi-prd, dairy-sathi-plan)
└── graphify-out/              # Layer 3: knowledge graph (graph.json, GRAPH_REPORT.md, graph.html)
```

---

## PRD Modules (12 Folders · 63 Specs)

Master index: [docs/prd/README.md](docs/prd/README.md) · Provenance & conflicts: [SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md](docs/prd/SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md)

| # | Module | Specs |
| :-: | :--- | :-: |
| **01** | [Product Vision, Personas, Scope & ADRs](docs/prd/01-product-and-adrs/README.md) | 6 |
| **02** | [System Architecture & Native Android Stack](docs/prd/02-architecture-and-stack/README.md) | 6 |
| **03** | [Database Schema v3.5.0, Indexing & Search](docs/prd/03-database-schema/README.md) | 7 |
| **04** | [Business Rules, Constants & Validation Firewall](docs/prd/04-business-rules-and-validation/README.md) | 6 |
| **05** | [Core Operational Modules & Workflows](docs/prd/05-operational-modules/README.md) | 8 |
| **06** | [Alert Engine (23 Types), Dry Period & Workers](docs/prd/06-alerts-and-automation/README.md) | 4 |
| **07** | [Financial Core, Milk Accounting & PDF Audit](docs/prd/07-finance-milk-and-pdf/README.md) | 5 |
| **08** | [Zero-Cost AI, Voice, RAG & Medical Liability](docs/prd/08-ai-voice-and-safety/README.md) | 4 |
| **09** | [Design System, UI/UX, Wireframes & i18n](docs/prd/09-design-system-ux-i18n/README.md) | 5 |
| **10** | [Security, Sync, BYOS Storage, Backup & DPDP](docs/prd/10-security-sync-and-backup/README.md) | 5 |
| **11** | [Reports Catalog (20 Reports), Formulas & Exports](docs/prd/11-reports-and-exports/README.md) | 1 |
| **12** | [Android Lifecycle, NFRs, QA, Release & Glossary](docs/prd/12-android-nfrs-qa-and-release/README.md) | 6 |

---

## Implementation Plan (10 Tracks · 50 Phases · 300 Steps)

Master index & full 50-phase DAG: [docs/plan/implementation-plan/README.md](docs/plan/implementation-plan/README.md) · Milestone summary: [IMPLEMENTATION_ROADMAP.md](docs/plan/IMPLEMENTATION_ROADMAP.md)

| Track | File | Phases | Steps | Focus |
| :-: | :--- | :-: | :-: | :--- |
| **01** | [Foundation & Design](docs/plan/implementation-plan/track-01-phases-01-05-foundation-and-design.md) | 01–05 | 001–030 | Gradle Kotlin DSL, Hilt, Manifest, Keystore/Biometric/PIN, Design System v1.0 |
| **02** | [Database & Search](docs/plan/implementation-plan/track-02-phases-06-10-database-and-search.md) | 06–10 | 031–060 | Room `v3.5.0` entities, 20 compound `@Index`, migrations, FTS5, DAOs, `query_cache` |
| **03** | [Data & Domain Core](docs/plan/implementation-plan/track-03-phases-11-15-data-and-domain-core.md) | 11–15 | 061–090 | DataStore, Cat A–F firewall, deterministic math, 6 FSMs, repositories, seed |
| **04** | [Services, Auth, Sync & Backup](docs/plan/implementation-plan/track-04-phases-16-20-services-auth-sync-backup.md) | 16–20 | 091–120 | CameraX/ML Kit, BLE RFID, Voice/TTS, Auth/OTP, Firestore rules, Sync, BYOS & Backup |
| **05** | [Shell UI, Onboarding & Animals](docs/plan/implementation-plan/track-05-phases-21-25-shell-ui-onboarding-animals.md) | 21–25 | 121–150 | UI kit, Triadic shell, 12-tile FAB, `<AnimalSelectSheet />`, Onboarding & Animal Master |
| **06** | [Breeding, PLM, Close-Up & Health](docs/plan/implementation-plan/track-06-phases-26-30-breeding-plm-closeup-health.md) | 26–30 | 151–180 | Heat/AI (`36h`), PD/Calving Tx, PLM, Close-Up V11.10, Health, Culling & EVP |
| **07** | [Milk, Finance, INS & Extended](docs/plan/implementation-plan/track-07-phases-31-35-milk-finance-ins-extended.md) | 31–35 | 181–210 | Sold-First milk, SMS/OCR/Amul PDF (`±₹0.05`), Finance v12, `INS`, Extended V12 & Mock Gen |
| **08** | [Alerts, Workers, AI & BYOK](docs/plan/implementation-plan/track-08-phases-36-40-alerts-workers-ai-byok.md) | 36–40 | 211–240 | 23 Alerts, Alert 12 Dry FSM, WorkManager suite, Firebase AI Logic/RAG/BYOK/Gemma 3 |
| **09** | [Settings, i18n, QA & Perf](docs/plan/implementation-plan/track-09-phases-41-45-settings-i18n-qa-perf.md) | 41–45 | 241–270 | Bento dashboard, charts, 20 reports (`PdfDocument`), 18 settings, i18n/A11y & CI |
| **10** | [Beta, Release & Launch](docs/plan/implementation-plan/track-10-phases-46-50-beta-release-launch.md) | 46–50 | 271–300 | R8 `<15 MB`, Baseline Profiles, chaos tests, Play/OTA, Banaskantha beta & Gujarat launch |

### Starting Development (Phase 01)

```bash
python3 docs/agent-index/lookup.py phase 1
python3 docs/agent-index/lookup.py step 1
```

---

## Maintaining the Indexes

Whenever you edit anything under `docs/prd/` or `docs/plan/`, rebuild all three index layers and verify freshness:

```bash
python3 docs/agent-index/rebuild.py --with-graph && ~/.local/share/pnpm/bin/qmd update
python3 docs/agent-index/lookup.py check
bash scripts/check-stubs.sh
```

Update [CONTEXT_LEDGER.md](CONTEXT_LEDGER.md) whenever architectural decisions, core file paths, or active implementation milestones change.

---

## Known Open Notes

- **External domain inputs (tracked in Phase 50, Step 299):** Linear Two-Axis Fat/SNF formula, Mastitis CMT/SCC matrix, Gujarat feed DM%/CP%/TDN table, and exact per-vaccine dosages are not in the 106 source docs and require external veterinary/dairy sign-off before production launch.
- **Minor legacy wording in PRD:** A few legacy phrases remain in `docs/prd/` (e.g., `1.2` `"JS/TS"`, `1.5` ADR-10 `"250 Steps"`, `4.1` `"Zod + RHF"`, and historical PWA wording inside `SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md`). Treat the Kotlin/Compose/Room/300-step contracts above as authoritative.
