# Agriculture Knowledge Base Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Scaffold the files-first agriculture knowledge base: importers for pdf/web/table/ocr, a SQLite FTS index, a search CLI and a pack-bundle stub.

**Architecture:** Python 3.14 stdlib scripts under `scripts/`; canonical markdown entries under `kb/`; originals archived under gitignored `raw/`. `kb_lib.py` is the only shared module. No app (Kotlin) code is touched.

**Tech Stack:** python3 (stdlib only: unittest, sqlite3, csv, subprocess, urllib), external CLIs `pdftotext`, `pandoc`, `tesseract` (already installed; tesseract has only `eng` today).

**Spec:** docs/superpowers/specs/2026-12-22-agriculture-knowledge-base-design.md

## Global Constraints

- Offline-first; no pip dependencies. Tests: `python3 -m unittest discover -s tests -v`.
- Originals never edited; importer output is `status: draft`.
- One topic per entry; entry path `kb/agriculture/<topic>/<slug>.md`.
- Frontmatter keys: `title, slug, language, source_type, source, sha256, license, tags, status, packs`. Scalars or inline lists `[a, b]`.
- `language` is `gu`, `hi` or `en`; text is stored verbatim, never translated.
- `raw/` is gitignored.

## Review Focus

- Frontmatter with a colon or `[` inside a value must round-trip (title: "Milk: yield [L]").
- Entries with no frontmatter, or an unknown language, must fail loudly, not be silently indexed.
- FTS query with special characters (`"`, `*`, `-`, Gujarati text) must not crash the search CLI.
- Empty kb / empty query results must print a clear message.
- Duplicate slug in the same topic overwrites: warn on stderr.

---

### Task 1: Core library `kb_lib.py`

**Files:**
- Create: `scripts/kb_lib.py`
- Test: `tests/test_kb_lib.py`

**Interfaces:**
- Consumes: nothing.
- Produces:
  - `parse_frontmatter(text: str) -> tuple[dict[str, str | list[str]], str]`
  - `render_entry(meta: dict, body: str) -> str`
  - `slugify(title: str) -> str`
  - `sha256_file(path: pathlib.Path) -> str`
  - `chunk_text(text: str, max_chars: int = 1500) -> list[str]`
  - `write_entry(kb_root: pathlib.Path, topic: str, slug: str, meta: dict, body: str) -> pathlib.Path`

- [ ] **Step 1: Write the failing tests**

```python
# tests/test_kb_lib.py
import pathlib, tempfile, unittest
from scripts.kb_lib import parse_frontmatter, render_entry, slugify, chunk_text, write_entry

class TestFrontmatter(unittest.TestCase):
    def test_roundtrip_scalar_and_list(self):
        meta = {"title": "Milk: yield [L]", "language": "gu", "tags": ["milk", "yield"], "status": "draft"}
        text = render_entry(meta, "body line\n")
        parsed, body = parse_frontmatter(text)
        self.assertEqual(parsed, meta)
        self.assertEqual(body, "body line\n")

    def test_missing_frontmatter_raises(self):
        with self.assertRaises(ValueError):
            parse_frontmatter("no header here")

    def test_unclosed_frontmatter_raises(self):
        with self.assertRaises(ValueError):
            parse_frontmatter("---\ntitle: x\n")

class TestHelpers(unittest.TestCase):
    def test_slugify(self):
        self.assertEqual(slugify("Milk Yield (L/day)!"), "milk-yield-l-day")

    def test_chunk_splits_long_text_on_paragraphs(self):
        text = "\n\n".join(["a" * 400] * 4)
        chunks = chunk_text(text, max_chars=1000)
        self.assertTrue(all(len(c) <= 1000 for c in chunks))
        self.assertEqual("".join(chunks).replace("\n", ""), text.replace("\n", ""))

    def test_write_entry_path_and_content(self):
        with tempfile.TemporaryDirectory() as d:
            p = write_entry(pathlib.Path(d), "milk", "fat-percent", {"title": "Fat %"}, "body")
            self.assertEqual(p, pathlib.Path(d) / "agriculture/milk/fat-percent.md")
            self.assertIn("title: Fat %", p.read_text())
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `python3 -m unittest tests.test_kb_lib -v`
Expected: FAIL with `ModuleNotFoundError: No module named 'scripts.kb_lib'`

- [ ] **Step 3: Implement `scripts/kb_lib.py`**

`parse_frontmatter`: a `---` first line is required; split lines until the closing `---`; each line `key: value`; a value wrapped in `[...]` becomes a list split on `,` trimmed; values are stored as strings verbatim (no quote processing). Raise `ValueError` when the header is missing or unclosed.
`render_entry`: write `---`, one `key: value` line per key in dict order (lists as `[a, b]`), `---`, blank line, body.
`slugify`: lowercase, replace non `[a-z0-9]+` runs with `-`, strip `-`.
`sha256_file`: `hashlib.sha256` over the file bytes.
`chunk_text`: split on blank-line paragraphs, greedily append paragraphs to a chunk while it stays under `max_chars`, hard-split any paragraph longer than `max_chars`.
`write_entry`: `kb_root/agriculture/<topic>/<slug>.md`, mkdir parents, write `render_entry(...)`, print `overwrote <path>` to stderr when the file already existed.

Also create `scripts/__init__.py` and `tests/__init__.py` (empty) so `scripts.kb_lib` imports work.

- [ ] **Step 4: Run tests to verify they pass**

Run: `python3 -m unittest tests.test_kb_lib -v`
Expected: PASS (7 tests)

- [ ] **Step 5: Commit**

```bash
git add scripts/kb_lib.py scripts/__init__.py tests/test_kb_lib.py tests/__init__.py
git commit -m "add kb_lib: frontmatter, slug, chunk, entry writer"
```

---

### Task 2: Corpus scaffold and usage docs

**Files:**
- Create: `kb/_templates/entry.md`, `docs/knowledge-base.md`, `.gitignore` (append `raw/`)

**Interfaces:**
- Consumes: frontmatter format from Task 1.
- Produces: the `kb/` root every later script defaults to.

- [ ] **Step 1: Create `kb/_templates/entry.md`**

```markdown
---
title: <human title>
slug: <slug>
language: en
source_type: pdf | web | table | ocr
source: <url or original path>
sha256: <sha256 of original>
license: <license or "unknown">
tags: [topic, subtopic]
status: draft
packs: []
---

<verbatim content>

## Notes

<review notes, translation, corrections>
```

- [ ] **Step 2: Create `docs/knowledge-base.md`**

Sections: layout (kb/ canonical, raw/ originals), adding an entry (importer command, review, status reviewed), building the index (`python3 scripts/build_index.py`), searching (`python3 scripts/kb_search.py "query"`), building a pack bundle (`python3 scripts/build_pack.py --pack <name>`), OCR language packs (`pkg install tesseract-data-guj tesseract-data-hin`), license rule (record per source; only compatible licenses ship in-app).

- [ ] **Step 3: Append `raw/` to `.gitignore`** (creates the file if missing)

- [ ] **Step 4: Commit**

```bash
git add kb/_templates/entry.md docs/knowledge-base.md .gitignore
git commit -m "scaffold kb corpus, template and usage docs"
```

---

### Task 3: PDF and web importers

**Files:**
- Create: `scripts/ingest/__init__.py`, `scripts/ingest/pdf.py`, `scripts/ingest/web.py`
- Test: `tests/test_ingest_pdf_web.py`

**Interfaces:**
- Consumes: `write_entry`, `slugify`, `sha256_file` from `scripts.kb_lib`.
- Produces:
  - `scripts/ingest/pdf.py`: `extract_text(pdf: pathlib.Path) -> str`; CLI `python3 scripts/ingest/pdf.py FILE --topic T [--language en] [--title T] [--license L] [--kb-root kb]`
  - `scripts/ingest/web.py`: `html_to_markdown(html: str) -> str`; `fetch(url: str) -> str`; CLI `python3 scripts/ingest/web.py URL_OR_FILE --topic T [...]` (same options).

- [ ] **Step 1: Write the failing tests**

```python
# tests/test_ingest_pdf_web.py
import pathlib, tempfile, unittest
from scripts.ingest.pdf import extract_text
from scripts.ingest.web import html_to_markdown

class TestPdf(unittest.TestCase):
    def test_non_pdf_fails_loudly(self):
        with tempfile.NamedTemporaryFile(suffix=".pdf", mode="w") as f:
            f.write("not a pdf"); f.flush()
            with self.assertRaises(SystemExit):
                extract_text(pathlib.Path(f.name))

class TestWeb(unittest.TestCase):
    def test_html_becomes_markdown(self):
        md = html_to_markdown("<h1>Cow</h1><p>Milk <b>yield</b></p>")
        self.assertIn("# Cow", md)
        self.assertIn("**yield**", md)
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `python3 -m unittest tests.test_ingest_pdf_web -v`
Expected: FAIL with `ModuleNotFoundError: No module named 'scripts.ingest'`

- [ ] **Step 3: Implement both importers**

`pdf.extract_text`: run `pdftotext -layout <pdf> -` via `subprocess.run(capture_output=True, text=True)`; on non-zero exit raise `SystemExit("pdftotext failed: " + stderr.strip())`; return stdout.
`pdf.main`: argparse (options above), `text = extract_text(...)`, meta = `title` (default: file stem), `slug`, `language`, `source_type: pdf`, `source: str(file)`, `sha256`, `license` (default `unknown`), `tags: [topic]`, `status: draft`, `packs: []`; `write_entry(...)`; print the written path.
`web.fetch`: `urllib.request.urlopen(url).read().decode("utf-8", "replace")`.
`web.html_to_markdown`: `subprocess.run(["pandoc", "-f", "html", "-t", "gfm"], input=html, ...)`; non-zero -> `SystemExit`.
`web.main`: if `URL_OR_FILE` is an existing file read it, else fetch; `title` default: first `# ` heading or the URL; `source` = URL or path; rest as pdf.

- [ ] **Step 4: Run tests to verify they pass**

Run: `python3 -m unittest tests.test_ingest_pdf_web -v`
Expected: PASS (2 tests)

- [ ] **Step 5: Commit**

```bash
git add scripts/ingest tests/test_ingest_pdf_web.py
git commit -m "add pdf and web knowledge importers"
```

---

### Task 4: Table and OCR importers

**Files:**
- Create: `scripts/ingest/table.py`, `scripts/ingest/ocr.py`
- Test: `tests/test_ingest_table_ocr.py`

**Interfaces:**
- Consumes: Task 3's CLI conventions and `scripts.kb_lib` helpers.
- Produces:
  - `table.py`: `read_table(path: pathlib.Path) -> list[list[str]]` (csv module, comma or tab by suffix); `to_markdown_table(rows: list[list[str]]) -> str`; CLI `python3 scripts/ingest/table.py FILE --topic T [...]`.
  - `ocr.py`: `available_langs() -> list[str]` (from `tesseract --list-langs`); `ensure_lang(lang: str) -> None` raising `SystemExit` with the `pkg install tesseract-data-<lang>` hint; `ocr_image(image: pathlib.Path, lang: str) -> str`; CLI `python3 scripts/ingest/ocr.py IMAGE --topic T [--language en] [...]`.

- [ ] **Step 1: Write the failing tests**

```python
# tests/test_ingest_table_ocr.py
import pathlib, tempfile, unittest
from scripts.ingest.table import read_table, to_markdown_table
from scripts.ingest.ocr import ensure_lang

class TestTable(unittest.TestCase):
    def test_csv_to_markdown(self):
        with tempfile.NamedTemporaryFile(suffix=".csv", mode="w") as f:
            f.write("animal,fat\ncow,4.5\nbuffalo,7\n"); f.flush()
            rows = read_table(pathlib.Path(f.name))
        self.assertEqual(rows[0], ["animal", "fat"])
        md = to_markdown_table(rows)
        self.assertIn("| animal | fat |", md)
        self.assertIn("| cow | 4.5 |", md)

class TestOcr(unittest.TestCase):
    def test_missing_lang_hints_install(self):
        with self.assertRaises(SystemExit) as ctx:
            ensure_lang("gu")
        self.assertIn("tesseract-data-guj", str(ctx.exception))
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `python3 -m unittest tests.test_ingest_table_ocr -v`
Expected: FAIL with `ModuleNotFoundError: No module named 'scripts.ingest.table'`

- [ ] **Step 3: Implement both importers**

`table.read_table`: `csv.reader` with delimiter `\t` for `.tsv`, else `,`.
`table.to_markdown_table`: header row, separator row of `---`, one line per row; pad short rows with empty cells; escape `|` in cells.
`table.main`: entry body is `## Table\n\n<markdown table>`; `source_type: table`; sha256 of the file.
`ocr.available_langs`: parse lines after the first from `tesseract --list-langs`.
`ocr.ensure_lang`: `gu`/`hi` package name is `tesseract-data-<lang>` (for `en` the check is `eng`): map `en -> eng`, others as given; raise `SystemExit(f"language '{lang}' not installed; run: pkg install tesseract-data-{lang}")` when absent.
`ocr.ocr_image`: `subprocess.run(["tesseract", str(image), "stdout", "-l", mapped_lang])`, non-zero -> `SystemExit`.
`ocr.main`: `ensure_lang(language)` first, then entry with `source_type: ocr`, `source: str(image)`, sha256 of the image.

- [ ] **Step 4: Run tests to verify they pass**

Run: `python3 -m unittest tests.test_ingest_table_ocr -v`
Expected: PASS (2 tests)

- [ ] **Step 5: Commit**

```bash
git add scripts/ingest/table.py scripts/ingest/ocr.py tests/test_ingest_table_ocr.py
git commit -m "add table and ocr knowledge importers"
```

---

### Task 5: Index builder and search CLI

**Files:**
- Create: `scripts/build_index.py`, `scripts/kb_search.py`
- Test: `tests/test_index_search.py`

**Interfaces:**
- Consumes: `parse_frontmatter` from Task 1, entries from Tasks 3-4.
- Produces:
  - `build_index.build(kb_root: pathlib.Path, db: pathlib.Path) -> int` (number of entries indexed; creates dirs; rebuilds the table from scratch).
  - `build_index.search(db: pathlib.Path, query: str, limit: int = 10) -> list[dict]` where each dict has `title`, `path`, `snippet`.
  - CLI `python3 scripts/build_index.py [--kb-root kb] [--db build/kb/kb.sqlite]`
  - CLI `python3 scripts/kb_search.py QUERY [-n 10] [--db ...]`

- [ ] **Step 1: Write the failing tests**

```python
# tests/test_index_search.py
import pathlib, tempfile, unittest
from scripts.build_index import build, search
from scripts.kb_lib import write_entry

class TestIndexSearch(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.kb = pathlib.Path(self.tmp.name) / "kb"
        write_entry(self.kb, "milk", "fat-percent", {"title": "Milk fat", "language": "en", "tags": ["milk"], "status": "reviewed"}, "Cow milk has 4.5% fat.")
        write_entry(self.kb, "feed", "green-fodder", {"title": "Green fodder", "language": "gu", "tags": ["feed"], "status": "draft"}, "લીલો ઘાસ જનાવર માટે.")
        self.db = pathlib.Path(self.tmp.name) / "kb.sqlite"

    def tearDown(self):
        self.tmp.cleanup()

    def test_build_counts_entries(self):
        self.assertEqual(build(self.kb, self.db), 2)

    def test_search_finds_entry(self):
        build(self.kb, self.db)
        hits = search(self.db, "milk fat")
        self.assertEqual(hits[0]["title"], "Milk fat")

    def test_search_special_chars_and_indic(self):
        build(self.kb, self.db)
        self.assertEqual(search(self.db, '"* -'), [])
        self.assertTrue(search(self.db, "ઘાસ"))

    def test_invalid_entry_fails_loudly(self):
        (self.kb / "agriculture/milk/broken.md").write_text("---\nlanguage: xx\n---\nbody")
        with self.assertRaises(ValueError):
            build(self.kb, self.db)
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `python3 -m unittest tests.test_index_search -v`
Expected: FAIL with `ModuleNotFoundError: No module named 'scripts.build_index'`

- [ ] **Step 3: Implement index and search**

`build`: delete the db file if present; `sqlite3.connect`; `CREATE VIRTUAL TABLE entries USING fts5(title, slug, language, tags, body, path)`; for each `kb_root.rglob("*.md")` skipping `_templates`: `parse_frontmatter`, validate `language in {"gu","hi","en"}` else `ValueError(f"{path}: unknown language ...")`, insert with `path` relative to kb_root; return count.
`search`: sanitize the query by wrapping each whitespace-separated token in double quotes with inner `"` doubled, joined by ` OR `; empty sanitized query -> `[]`; run `SELECT title, path, snippet(entries, 4, '[', ']', '…', 12) FROM entries WHERE entries MATCH ? ORDER BY rank LIMIT ?`.
`kb_search.main`: argparse; print `title`, `path` and snippet per hit; `no matches` when empty; `index missing, run scripts/build_index.py` when the db is absent.

- [ ] **Step 4: Run tests to verify they pass**

Run: `python3 -m unittest tests.test_index_search -v`
Expected: PASS (4 tests)

- [ ] **Step 5: Commit**

```bash
git add scripts/build_index.py scripts/kb_search.py tests/test_index_search.py
git commit -m "add kb FTS index builder and search CLI"
```

---

### Task 6: Pack bundle stub and end-to-end check

**Files:**
- Create: `scripts/build_pack.py`
- Test: `tests/test_build_pack.py`

**Interfaces:**
- Consumes: `parse_frontmatter` (Task 1).
- Produces: `build_pack(kb_root: pathlib.Path, pack: str, out: pathlib.Path) -> int` writing `{"pack": name, "entries": [{"title", "slug", "language", "tags", "body"}]}` for entries whose `packs` list contains `pack` and `status == "reviewed"`; CLI `python3 scripts/build_pack.py --pack NAME [--out build/kb/packs/NAME.json] [--kb-root kb]`.

- [ ] **Step 1: Write the failing test**

```python
# tests/test_build_pack.py
import json, pathlib, tempfile, unittest
from scripts.build_pack import build_pack
from scripts.kb_lib import write_entry

class TestPack(unittest.TestCase):
    def test_only_reviewed_matching_entries(self):
        with tempfile.TemporaryDirectory() as d:
            kb = pathlib.Path(d) / "kb"
            out = pathlib.Path(d) / "pack.json"
            write_entry(kb, "milk", "a", {"title": "A", "language": "en", "packs": ["goat"], "status": "reviewed"}, "body a")
            write_entry(kb, "milk", "b", {"title": "B", "language": "en", "packs": ["goat"], "status": "draft"}, "body b")
            write_entry(kb, "milk", "c", {"title": "C", "language": "en", "packs": [], "status": "reviewed"}, "body c")
            self.assertEqual(build_pack(kb, "goat", out), 1)
            data = json.loads(out.read_text())
            self.assertEqual(data["pack"], "goat")
            self.assertEqual([e["title"] for e in data["entries"]], ["A"])
```

- [ ] **Step 2: Run test to verify it fails**

Run: `python3 -m unittest tests.test_build_pack -v`
Expected: FAIL with `ModuleNotFoundError: No module named 'scripts.build_pack'`

- [ ] **Step 3: Implement `scripts/build_pack.py`** as specified in Interfaces; `packs` may be a string or list (single pack entries); sorted by title.

- [ ] **Step 4: Run the full suite and an end-to-end smoke**

Run: `python3 -m unittest discover -s tests -v`
Expected: PASS (all)
Then: create a sample file in `$TMPDIR`, run `python3 scripts/ingest/table.py <csv> --topic demo`, `python3 scripts/build_index.py`, `python3 scripts/kb_search.py demo`, `python3 scripts/build_pack.py --pack demo`.
Expected: search finds the entry; pack prints `0 entries` (demo entry is draft) without error.

- [ ] **Step 5: Commit**

```bash
git add scripts/build_pack.py tests/test_build_pack.py
git commit -m "add pack bundle builder"
```

---

## Self-Review

- Spec coverage: kb layout (T2), importers pdf/web/table/ocr (T3, T4), index + search (T5), pack stub B (T6), RAG C deferred (spec non-goal), OCR language packs (T4 hint + docs), licenses (frontmatter + docs), raw/ gitignored (T2). No gaps.
- Types: `write_entry(kb_root, topic, slug, meta, body)` used identically in T5/T6 tests; `parse_frontmatter` return shape consistent.
- Review Focus: colon/bracket round-trip (T1 test), invalid language (T5 test), FTS special chars + Indic (T5 test), empty results (T5 CLI), duplicate slug warning (T1 `write_entry` stderr).
