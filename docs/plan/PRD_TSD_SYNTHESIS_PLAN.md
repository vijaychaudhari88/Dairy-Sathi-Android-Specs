# Dairy Sathi — Master PRD & Technical Specification Synthesis Plan

Created: 2026-12-23
Goal: Synthesize **all 106 source documents** (`docs/sources/.../`, 19.48 MB, 371,721 lines) into a single complete, elaborated, contradiction-resolved Master PRD & Technical Specification suite with zero stubs and full source traceability.

## Phase 1: Inventory & Deduplication (Completed)
- Scanned all 106 files with line counts, byte sizes, SHA-256 hashes, and headings.
- Saved machine-readable inventory to scratch `source_inventory.json`.
- Identified 2 exact duplicate groups (4 redundant copies):
  - `AI Studio Android App Vibe Coding Implementation Plan{, (2), (3)}.md`
  - `Dairy Sathi Native Android Translation Technical Implementation Plan{, (2), (3)}.md`
- Identified canonical baseline: `11.4.6 DAIRY SATHI - COMPREHENSIVE HANDOFF DOCUMENT V11.4.6 COMPLETE STANDALONE.md` (8,308 lines).

## Phase 2: Parallel Deep Extraction (max 2 subagents concurrently)
### Wave A
1. **Subagent A1 — Core Baseline Extractor**: Read `11.4.6` end-to-end via targeted slices; extract exact Schema v3.2.0 tables/fields/indexes, dual-timestamp sync & conflict resolution, soft-delete, MiniSearch, 14 alert types & dry period lifecycle, AI 12 use cases & safety/cost math, security/Firestore rules, i18n, milk recording (manual/OCR/SMS), all 9 major forms (Quick/Detailed), PWA lifecycle, deployment, and 60-phase roadmap.
2. **Subagent A2 — Architecture, Design System & Gaps Extractor**: Extract `DAIRY SATHI PWA - COMPLETE ARCHITECTURE & CODEBASE SPECIFICATION_STACK_ React 19, Vite 8, Tailwind CSS v4,.md`, `DESIGN_SYSTEM.md`, `Dairy Sathi Project Incomplete Items.md`, and `Dairy Sathi Master PRD{, 2}.md`. Capture stack deltas vs V11.4.6, design tokens, WCAG/touch specs, component library, directory layout, and open gaps.

### Wave B
3. **Subagent B1 — Specialized Domain Modules Extractor**: Extract unique requirements/schemas/edge cases from `Dairy Sathi Insurance Module Spec.md`, `Dairy Sathi Transition Tracker Spec.md`, `Dairy Sathi Financial Architecture Analysis.md`, `Dairy Sathi_ Financial Core Explained.md`, `Managing Pregnancy Prolapse Scenarios.md`, `Milk Selling Data Tracking App Features.md`, and `Mock Data Generator Upgrade Specification{, (2)}.md`.
4. **Subagent B2 — Validation Rules, Reports & UX Behaviors Extractor**: Extract unique rules/thresholds/schemas from `5. Gemini-Dairy Sathi NotebookLM 5 Business validation Rules.md`, `6. Gemini-Dairy Sathi NotebookLM 6 Reports all.md`, `Dairy Sathi Animal Dropdown Design.md`, `Action Interface Design.md`, `Dairy Sathi UI Wireframes.md`, and `behaviors.md` (high-signal slices + headings).

## Phase 3: Conflict Reconciliation & Decision Records
- Resolve every divergence explicitly with rationale:
  - Tech stack: React 18 / Vite 5 / Tailwind 3 (V11.4.6) vs React 19 / Vite 8 / Tailwind v4 (Architecture spec)
  - Mobile delivery: PWA + Appilix free plan vs Native Android (Kotlin/Compose) vs AI Studio plans
  - Roadmap: 50-phase vs 60-phase plans
  - Schema versions: v1–v3.2.0 evolution & milk production/sales normalization
  - Offline voice UX, SMS/alert polling, and Firebase/Gemini free-tier budgets

## Phase 4: Deliverables Authoring
1. `docs/prd/DAIRY_SATHI_MASTER_PRD_AND_TSD.md` — Complete standalone Master PRD & Technical Specification (Parts I–XII: Executive Vision & Personas, Architecture & Tech Stack, Complete Schema v3.2.0 & Indexing, Business Logic & Validation Rules, Core Modules & Workflows, Alerts/Automation/Lifecycle, Financial & Milk Accounting, AI Integration & Safety, Design System & UX/i18n/Accessibility, Security/Privacy/Offline Sync, Non-Functional/Performance/QA/Testing/Deployment, Glossary/Appendices).
2. `docs/prd/SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md` — Every single one of the 106 files cataloged (category, status: Canonical / Supplemental / Superseded / Duplicate, key contribution) + full Conflict Resolution Register.
3. `docs/plan/IMPLEMENTATION_ROADMAP.md` — Unified phased execution plan, milestones, verification gates, and Appilix → optional Native Android migration path.

## Phase 5: Deterministic Verification & Audit
- Confirm all 106 source filenames appear in `SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md`.
- Run `bash scripts/check-stubs.sh` (must pass with 0 hits).
- Check markdown structure, line/word counts, internal file links, and Mermaid blocks.
- Update `CONTEXT_LEDGER.md` with finalized spec invariants and file map.
