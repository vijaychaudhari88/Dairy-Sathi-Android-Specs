# `scripts/`

Repository verification gates, SDLC baton/receipt tools, localization checks, and agriculture knowledge-base (KB) build/ingest scripts.

## SDLC & Quality Gates
- `[handoff.py:main]` — Branch-scoped baton & phase-gate enforcement (`claim`, `release`, `status`, `next`, `clear`, `--self-test`). Enforces single-phase releases on `full` track, fresh `prove_run.py` receipts, non-self-reviewed design reviews, and rejects symlinked paths. Writes `.sdlc-state/<branch>.json` (`0o600`).
- `[prove_run.py:main]` — Runs commands (`shell=False`), redacts secrets, writes git-fingerprinted `$TMPDIR/sdlc-proofs/*.log` and `*.receipt.json` (`0o600`).
- `[check_careful.py:main]` — Shell command guard (`0` clean, `2` `BLOCK`, `3` `ASK`).
- `[check_protected_diff.py:main]` — Flags protected-path edits, deleted/skipped/bypassed tests, and manifest/lockfile changes.
- `[check_verify_drift.py:main]` — Checks `verify-*` `SKILL.md` `sync_commit` against `covered_paths`.
- `[check-strings-parity.py:main]` — Enforces `values`, `values-gu`, and `values-hi` string/plural key parity, format tokens, non-empty values, and zero cross-script leaks.
- `[check-stubs.sh]` — Rejects `TODO:`, `FIXME:`, and placeholder stub markers.
- `[sanitize_untrusted.py:main]` — Strips HTML comments, `<script>/<style>` blocks, and invisible Unicode characters.

## Knowledge Base (`kb/`) Tools
- `[kb_lib.py]` — Frontmatter parse/render, atomic write, chunking, SHA-256, slugify (`language in {"gu", "hi", "en"}`).
- `[build_index.py:main]` — Rebuilds FTS5 SQLite index at `build/kb/kb.sqlite` from `kb/**/*.md`.
- `[kb_search.py:main]` — CLI search wrapper over `build_index.search`.
- `[build_pack.py:main]` — Bundles `status == "reviewed"` entries into `build/kb/packs/<pack>.json`.

## `ingest/`
- `[ocr.py:main]` — Tesseract OCR (`eng`/`guj`/`hin`) to draft KB markdown.
- `[pdf.py:main]` — `pdftotext` PDF extraction (checks `%PDF` magic bytes).
- `[table.py:main]` — CSV/TSV to markdown table conversion.
- `[web.py:main]` — HTTP fetch + `pandoc` HTML-to-markdown conversion.

**Invariants:** All ingest tools restrict `--language` to `{"gu", "hi", "en"}` and stamp `status: "draft"`, `packs: []`, and `sha256` digest.
