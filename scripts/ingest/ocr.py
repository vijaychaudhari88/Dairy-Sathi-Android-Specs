"""Ingest an image via OCR into a knowledge base entry.

Usage: python3 -m scripts.ingest.ocr IMAGE --topic vet --language en
"""
from __future__ import annotations

import argparse
import pathlib
import subprocess

from scripts.kb_lib import sha256_file, slugify, write_entry

_TESSERACT_LANG = {"en": "eng", "gu": "guj", "hi": "hin"}


def available_langs():
    result = subprocess.run(["tesseract", "--list-langs"], capture_output=True, text=True)
    if result.returncode != 0:
        raise SystemExit("tesseract failed: " + result.stderr.strip())
    return result.stdout.splitlines()[1:]  # first line is the tessdata header


def ensure_lang(lang):
    mapped = _TESSERACT_LANG.get(lang, lang)
    if mapped not in available_langs():
        raise SystemExit(f"language '{lang}' not installed; run: pkg install tesseract-data-{mapped}")


def ocr_image(image, lang):
    result = subprocess.run(
        ["tesseract", str(image), "stdout", "-l", _TESSERACT_LANG.get(lang, lang)],
        capture_output=True, text=True,
    )
    if result.returncode != 0:
        raise SystemExit("tesseract failed: " + result.stderr.strip())
    return result.stdout


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("image", type=pathlib.Path)
    ap.add_argument("--topic", required=True)
    ap.add_argument("--language", default="en", choices=["gu", "hi", "en"])
    ap.add_argument("--title")
    ap.add_argument("--license", default="unknown")
    ap.add_argument("--kb-root", type=pathlib.Path, default=pathlib.Path("kb"))
    args = ap.parse_args(argv)

    ensure_lang(args.language)
    text = ocr_image(args.image, args.language)
    title = args.title or args.image.stem
    meta = {
        "title": title,
        "slug": slugify(title),
        "language": args.language,
        "source_type": "ocr",
        "source": str(args.image),
        "sha256": sha256_file(args.image),
        "license": args.license,
        "tags": [args.topic],
        "status": "draft",
        "packs": [],
    }
    path = write_entry(args.kb_root, args.topic, meta["slug"], meta, text)
    print(path)


if __name__ == "__main__":
    main()
