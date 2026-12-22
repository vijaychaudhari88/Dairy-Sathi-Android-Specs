"""Ingest a web page (URL or saved HTML file) into a knowledge base entry.

Usage: python3 -m scripts.ingest.web URL_OR_FILE --topic feed [--language hi]
"""
from __future__ import annotations

import argparse
import hashlib
import pathlib
import subprocess
import urllib.request

from scripts.kb_lib import sha256_file, slugify, write_entry


def fetch(url):
    with urllib.request.urlopen(url) as resp:
        return resp.read().decode("utf-8", "replace")


def html_to_markdown(html):
    result = subprocess.run(
        ["pandoc", "-f", "html", "-t", "gfm"],
        input=html, capture_output=True, text=True,
    )
    if result.returncode != 0:
        raise SystemExit("pandoc failed: " + result.stderr.strip())
    return result.stdout


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("source", help="URL or saved HTML file")
    ap.add_argument("--topic", required=True)
    ap.add_argument("--language", default="en", choices=["gu", "hi", "en"])
    ap.add_argument("--title")
    ap.add_argument("--license", default="unknown")
    ap.add_argument("--kb-root", type=pathlib.Path, default=pathlib.Path("kb"))
    args = ap.parse_args(argv)

    local = pathlib.Path(args.source)
    if local.is_file():
        html = local.read_text(encoding="utf-8", errors="replace")
        digest = sha256_file(local)
    else:
        html = fetch(args.source)
        digest = hashlib.sha256(html.encode()).hexdigest()

    markdown = html_to_markdown(html)
    heading = next((l[2:].strip() for l in markdown.splitlines() if l.startswith("# ")), None)
    title = args.title or heading or args.source
    meta = {
        "title": title,
        "slug": slugify(title),
        "language": args.language,
        "source_type": "web",
        "source": args.source,
        "sha256": digest,
        "license": args.license,
        "tags": [args.topic],
        "status": "draft",
        "packs": [],
    }
    path = write_entry(args.kb_root, args.topic, meta["slug"], meta, markdown)
    print(path)


if __name__ == "__main__":
    main()
