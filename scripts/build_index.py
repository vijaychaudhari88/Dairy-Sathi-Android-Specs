"""Build the dev-side FTS index over the knowledge base.

Usage: python3 -m scripts.build_index [--kb-root kb] [--db build/kb/kb.sqlite]
"""
from __future__ import annotations

import argparse
import pathlib
import re
import sqlite3

from scripts.kb_lib import parse_frontmatter

LANGUAGES = {"gu", "hi", "en"}


def build(kb_root, db):
    db = pathlib.Path(db)
    db.parent.mkdir(parents=True, exist_ok=True)
    db.unlink(missing_ok=True)
    count = 0
    con = sqlite3.connect(db)
    try:
        con.execute(
            "CREATE VIRTUAL TABLE entries USING fts5(title, slug, language, tags, body, path)"
        )
        for path in sorted(pathlib.Path(kb_root).rglob("*.md")):
            if "_templates" in path.parts:
                continue
            meta, body = parse_frontmatter(path.read_text(encoding="utf-8"))
            language = meta.get("language", "")
            if language not in LANGUAGES:
                raise ValueError(f"{path}: unknown language {language!r}")
            tags = meta.get("tags", [])
            con.execute(
                "INSERT INTO entries VALUES (?, ?, ?, ?, ?, ?)",
                (meta.get("title", ""), meta.get("slug", ""), language,
                 ", ".join(tags) if isinstance(tags, list) else tags, body,
                 str(path.relative_to(kb_root))),
            )
            count += 1
        con.commit()
    finally:
        con.close()
    return count


def _match_query(query):
    terms = re.findall(r"\w+", query, flags=re.UNICODE)
    return " OR ".join(f'"{t}"' for t in terms)


def search(db, query, limit=10):
    match = _match_query(query)
    if not match:
        return []
    con = sqlite3.connect(db)
    try:
        rows = con.execute(
            "SELECT title, path, snippet(entries, 4, '[', ']', '…', 12) "
            "FROM entries WHERE entries MATCH ? ORDER BY rank LIMIT ?",
            (match, limit),
        ).fetchall()
    finally:
        con.close()
    return [{"title": t, "path": p, "snippet": s} for t, p, s in rows]


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--kb-root", type=pathlib.Path, default=pathlib.Path("kb"))
    ap.add_argument("--db", type=pathlib.Path, default=pathlib.Path("build/kb/kb.sqlite"))
    args = ap.parse_args(argv)
    count = build(args.kb_root, args.db)
    print(f"indexed {count} entries into {args.db}")


if __name__ == "__main__":
    main()
