"""Build a JSON pack bundle from reviewed knowledge base entries.

Usage: python3 -m scripts.build_pack --pack goat [--out build/kb/packs/goat.json] [--kb-root kb]
"""
from __future__ import annotations

import argparse
import json
import pathlib

from scripts.kb_lib import parse_frontmatter


def build_pack(kb_root, pack, out):
    entries = []
    for path in sorted(pathlib.Path(kb_root).rglob("*.md")):
        if "_templates" in path.parts:
            continue
        meta, body = parse_frontmatter(path.read_text(encoding="utf-8"))
        packs = meta.get("packs", [])
        if isinstance(packs, str):
            packs = [packs]
        if pack not in packs or meta.get("status") != "reviewed":
            continue
        entries.append({
            "title": meta.get("title", ""),
            "slug": meta.get("slug", ""),
            "language": meta.get("language", ""),
            "tags": meta.get("tags", []),
            "body": body,
        })
    entries.sort(key=lambda e: e["title"])
    out = pathlib.Path(out)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(
        json.dumps({"pack": pack, "entries": entries}, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )
    return len(entries)


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--pack", required=True)
    ap.add_argument("--out", type=pathlib.Path)
    ap.add_argument("--kb-root", type=pathlib.Path, default=pathlib.Path("kb"))
    args = ap.parse_args(argv)
    out = args.out or pathlib.Path("build/kb/packs") / f"{args.pack}.json"
    count = build_pack(args.kb_root, args.pack, out)
    print(f"{count} entries -> {out}")


if __name__ == "__main__":
    main()
