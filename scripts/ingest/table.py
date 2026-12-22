"""Ingest a CSV/TSV table into a knowledge base entry.

Usage: python3 -m scripts.ingest.table FILE.csv --topic ration
"""
from __future__ import annotations

import argparse
import csv
import pathlib

from scripts.kb_lib import sha256_file, slugify, write_entry


def read_table(path):
    delimiter = "\t" if path.suffix.lower() == ".tsv" else ","
    with open(path, newline="", encoding="utf-8") as f:
        return [row for row in csv.reader(f, delimiter=delimiter) if row]


def to_markdown_table(rows):
    if not rows:
        return ""
    width = max(len(r) for r in rows)
    rows = [r + [""] * (width - len(r)) for r in rows]
    header, *rest = ([c.replace("|", "\\|") for c in r] for r in rows)
    lines = [
        "| " + " | ".join(header) + " |",
        "| " + " | ".join("---" for _ in header) + " |",
    ]
    lines += ["| " + " | ".join(r) + " |" for r in rest]
    return "\n".join(lines)


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("file", type=pathlib.Path)
    ap.add_argument("--topic", required=True)
    ap.add_argument("--language", default="en", choices=["gu", "hi", "en"])
    ap.add_argument("--title")
    ap.add_argument("--license", default="unknown")
    ap.add_argument("--kb-root", type=pathlib.Path, default=pathlib.Path("kb"))
    args = ap.parse_args(argv)

    rows = read_table(args.file)
    title = args.title or args.file.stem
    meta = {
        "title": title,
        "slug": slugify(title),
        "language": args.language,
        "source_type": "table",
        "source": str(args.file),
        "sha256": sha256_file(args.file),
        "license": args.license,
        "tags": [args.topic],
        "status": "draft",
        "packs": [],
    }
    body = "## Table\n\n" + to_markdown_table(rows) + "\n"
    path = write_entry(args.kb_root, args.topic, meta["slug"], meta, body)
    print(path)


if __name__ == "__main__":
    main()
