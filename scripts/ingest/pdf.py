"""Ingest a PDF file into a knowledge base entry.

Usage: python3 -m scripts.ingest.pdf FILE.pdf --topic milk [--language en]
"""
from __future__ import annotations

import argparse
import pathlib
import subprocess

from scripts.kb_lib import sha256_file, slugify, write_entry


def extract_text(pdf):
    if not pdf.read_bytes()[:4] == b"%PDF":
        raise SystemExit(f"not a PDF file: {pdf}")
    result = subprocess.run(
        ["pdftotext", "-layout", str(pdf), "-"],
        capture_output=True, text=True,
    )
    if result.returncode != 0:
        raise SystemExit("pdftotext failed: " + result.stderr.strip())
    return result.stdout


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("file", type=pathlib.Path)
    ap.add_argument("--topic", required=True)
    ap.add_argument("--language", default="en", choices=["gu", "hi", "en"])
    ap.add_argument("--title")
    ap.add_argument("--license", default="unknown")
    ap.add_argument("--kb-root", type=pathlib.Path, default=pathlib.Path("kb"))
    args = ap.parse_args(argv)

    text = extract_text(args.file)
    title = args.title or args.file.stem
    meta = {
        "title": title,
        "slug": slugify(title),
        "language": args.language,
        "source_type": "pdf",
        "source": str(args.file),
        "sha256": sha256_file(args.file),
        "license": args.license,
        "tags": [args.topic],
        "status": "draft",
        "packs": [],
    }
    path = write_entry(args.kb_root, args.topic, meta["slug"], meta, text)
    print(path)


if __name__ == "__main__":
    main()
