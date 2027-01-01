#!/bin/sh
''':'
exec python3 "$0" "$@"
'''
"""Strip hidden markup from untrusted markdown; supports --check and --out."""
import argparse
import re
import sys
from pathlib import Path

INVISIBLE = re.compile(
    "[\u00ad\u061c\u180e\u200b-\u200f\u202a-\u202e\u2060-\u206f\ufeff]"
)
COMMENT = re.compile(r"<!--.*?-->", re.S)
UNTERMINATED_COMMENT = re.compile(r"<!--.*\Z", re.S)
SCRIPT_BLOCK = re.compile(r"<\s*(script|style)\b[^>]*>.*?<\s*/\s*\1\s*>", re.S | re.I)


def sanitize(text):
    removed = 0
    # Repeat to peel nested or re-emitted comment delimiters.
    while True:
        text, n = COMMENT.subn("", text)
        removed += n
        if n == 0:
            break
    text, n = UNTERMINATED_COMMENT.subn("", text)
    removed += n
    text, n = SCRIPT_BLOCK.subn("", text)
    removed += n
    text, n = INVISIBLE.subn("", text)
    removed += n
    return text, removed


def main():
    ap = argparse.ArgumentParser(description="Strip hidden markup from untrusted markdown; supports --check and --out.")
    ap.add_argument("--path", help="input file (default: stdin)")
    ap.add_argument("--out", help="write sanitized text to this path")
    ap.add_argument("--check", action="store_true", help="exit 1 if hidden markup was found")
    args = ap.parse_args()
    text = Path(args.path).read_text(encoding="utf-8", errors="replace") if args.path else sys.stdin.read()
    clean, removed = sanitize(text)
    if args.out:
        Path(args.out).write_text(clean, encoding="utf-8")
        print(f"SANITIZE: removed={removed} out={args.out}", file=sys.stderr)
    elif not args.check:
        sys.stdout.write(clean)
    else:
        print(f"SANITIZE: removed={removed}", file=sys.stderr)
    return 1 if args.check and removed else 0


if __name__ == "__main__":
    sys.exit(main())
