"""Search the knowledge base index.

Usage: python3 scripts/kb_search.py QUERY [-n 10] [--db build/kb/kb.sqlite]
"""
from __future__ import annotations

import argparse
import pathlib
import sys

from scripts.build_index import search


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("query")
    ap.add_argument("-n", type=int, default=10)
    ap.add_argument("--db", type=pathlib.Path, default=pathlib.Path("build/kb/kb.sqlite"))
    args = ap.parse_args(argv)
    if not args.db.exists():
        print("index missing, run python3 scripts/build_index.py", file=sys.stderr)
        return 1
    hits = search(args.db, args.query, args.n)
    if not hits:
        print("no matches")
        return 0
    for hit in hits:
        print(f"{hit['title']}  ({hit['path']})")
        print(f"  {hit['snippet']}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
