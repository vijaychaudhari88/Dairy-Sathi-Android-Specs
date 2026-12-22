# Agriculture Knowledge Base — Design

Date: 2026-12-22 · Status: proposed · Approach: A (files-first), B+C as later artifacts

## Intent

Gather agriculture knowledge from mixed sources into one canonical, offline corpus. Future DLC packs, in-app consumers and dev-side agents all derive from it.

## Goals

- Ingest PDFs/books, web pages, notes/tables, scans (OCR), Gujarati/Hindi material.
- Canonical markdown entries with provenance frontmatter, reviewable in git.
- Generated artifacts: dev search index now (SQLite FTS5); pack bundle (JSON/SQLite) and RAG chunks later.
- Fully offline on this device: python 3.14, pandoc, pdftotext, tesseract, sqlite3.

## Non-goals (for now)

- No in-app UI or Room consumer.
- No embeddings/vector store.
- No machine translation; source language preserved verbatim, translation sections added later.

## Approaches considered

- **A. Files-first corpus + scripts** (picked): markdown is the source of truth, everything else generated.
- **B. Canonical content database**: deferred to a generated artifact (`build_pack`).
- **C. RAG-first**: deferred until a Q&A consumer exists.

## Design

```
kb/
  agriculture/<topic>/<slug>.md      # canonical entries
  _templates/entry.md
raw/                                # originals, gitignored; provenance kept in frontmatter
scripts/
  kb_lib.py                         # frontmatter parse/write, slug, sha256, chunk
  ingest/pdf.py  web.py  table.py  ocr.py
  build_index.py                    # kb/ -> kb index (SQLite FTS5)
  kb_search.py                      # dev-side query CLI
  build_pack.py                     # kb subset -> JSON pack bundle (B, stub)
tests/test_kb.py
docs/knowledge-base.md
```

Entry frontmatter: `title, slug, language (gu|hi|en), source_type, source, sha256, license, tags, status (draft|reviewed), packs`.

Rules:

- Originals are never edited; each entry covers one topic.
- Importer output is `draft`; OCR/Indic text stays verbatim until a human reviews it.
- `raw/` is gitignored (binary weight); provenance (URL/path + sha256) lives in frontmatter.
- License is recorded per source; shipping content in-app requires a compatible license.

## Calls made (reversible)

- `raw/` gitignored rather than committed.
- qmd MCP stays pointed at the vault; dev search uses the SQLite FTS index until qmd can index `kb/`.
- PDF text via `pdftotext`; frontmatter parsed with a tiny stdlib parser (no new pip deps).
- Tesseract currently has only `eng`; Gujarati/Hindi OCR needs `tesseract-data-guj` / `tesseract-data-hin` installed first.

## Left to the builder

Importer internals per format; OCR language pack install; pack bundle schema once a real consumer exists.
