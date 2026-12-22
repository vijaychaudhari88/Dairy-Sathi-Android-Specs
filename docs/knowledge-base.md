# Agriculture Knowledge Base

Canonical, offline corpus of agriculture knowledge for Dairy Sathi. Future DLC packs, in-app consumers and dev-side agents all derive from it.

Design: [docs/superpowers/specs/2026-12-22-agriculture-knowledge-base-design.md](../superpowers/specs/2026-12-22-agriculture-knowledge-base-design.md)

## Layout

- `kb/agriculture/<topic>/<slug>.md` - canonical entries (source of truth, reviewed in git)
- `raw/` - originals, gitignored; provenance lives in each entry's frontmatter (`source`, `sha256`)
- `scripts/` - importers and builders
- `tests/` - python unittest suite

## Adding an entry

1. Import from a source (see commands below). Importers write `status: draft`.
2. Review the text (especially OCR and Gujarati/Hindi), fill `## Notes`, set `status: reviewed` and `packs` when it belongs to a pack.
3. Commit.

## Commands

```bash
# importers (FILE / URL as the source; run from the repo root)
python3 -m scripts.ingest.pdf   FILE.pdf  --topic milk --language en
python3 -m scripts.ingest.web   URL       --topic feed --language hi
python3 -m scripts.ingest.table FILE.csv  --topic ration
python3 -m scripts.ingest.ocr   IMAGE.png --topic vet --language en

# dev-side index + search
python3 -m scripts.build_index
python3 -m scripts.kb_search "mastitis treatment"

# pack bundle (JSON for the app, reviewed entries only)
python3 -m scripts.build_pack --pack goat

# tests
python3 -m unittest discover -s tests -v
```

## OCR languages

Tesseract ships `eng` only. For Gujarati/Hindi scans install the language data first:

```bash
pkg install tesseract-data-guj tesseract-data-hin
```

## Licenses

Record the license of every source in frontmatter. Only content with a license compatible with in-app distribution may be shipped in a pack.
