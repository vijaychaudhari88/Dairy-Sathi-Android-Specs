"""Shared helpers for the agriculture knowledge base."""
from __future__ import annotations

import hashlib
import pathlib
import re
import sys


def parse_frontmatter(text):
    """Split a '---' delimited header into (meta dict, body).

    Values stay verbatim, except one surrounding pair of double quotes is
    removed (render_entry adds it for scalars that look like inline lists)
    and '[...]' values become lists.
    """
    lines = text.splitlines(keepends=True)
    if not lines or lines[0].strip() != "---":
        raise ValueError("missing frontmatter")
    meta = {}
    for i in range(1, len(lines)):
        if lines[i].strip() == "---":
            body = "".join(lines[i + 1:])
            if body.startswith("\n"):
                body = body[1:]
            return meta, body
        key, sep, value = lines[i].partition(":")
        if not sep:
            raise ValueError(f"bad frontmatter line: {lines[i]!r}")
        value = value.strip()
        if len(value) >= 2 and value.startswith('"') and value.endswith('"'):
            meta[key.strip()] = value[1:-1]
        elif value.startswith("[") and value.endswith("]"):
            inner = value[1:-1].strip()
            meta[key.strip()] = [v.strip() for v in inner.split(",") if v.strip()] if inner else []
        else:
            meta[key.strip()] = value
    raise ValueError("unclosed frontmatter")


def render_entry(meta, body):
    lines = ["---"]
    for key, value in meta.items():
        if isinstance(value, (list, tuple)):
            value = "[" + ", ".join(str(v) for v in value) + "]"
        else:
            value = str(value)
            if value.startswith("[") and value.endswith("]"):
                value = '"' + value + '"'
        lines.append(f"{key}: {value}")
    lines.append("---")
    return "\n".join(lines) + "\n\n" + body


def slugify(title):
    return re.sub(r"[^\w]+", "-", title.lower(), flags=re.UNICODE).strip("-")


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for block in iter(lambda: f.read(65536), b""):
            h.update(block)
    return h.hexdigest()


def chunk_text(text, max_chars=1500):
    paragraphs = [p for p in re.split(r"\n\s*\n", text) if p.strip()]
    chunks, current = [], ""
    for p in paragraphs:
        if len(p) > max_chars:
            if current:
                chunks.append(current)
                current = ""
            chunks.extend(p[i:i + max_chars] for i in range(0, len(p), max_chars))
            continue
        candidate = f"{current}\n\n{p}" if current else p
        if len(candidate) <= max_chars:
            current = candidate
        else:
            chunks.append(current)
            current = p
    if current:
        chunks.append(current)
    return chunks


def write_entry(kb_root, topic, slug, meta, body):
    path = pathlib.Path(kb_root) / "agriculture" / topic / f"{slug}.md"
    path.parent.mkdir(parents=True, exist_ok=True)
    if path.exists():
        print(f"overwrote {path}", file=sys.stderr)
    path.write_text(render_entry(meta, body), encoding="utf-8")
    return path


LANGUAGES = {"gu", "hi", "en"}


def load_entry(path):
    """Read an entry file and validate its language. Returns (meta, body)."""
    path = pathlib.Path(path)
    meta, body = parse_frontmatter(path.read_text(encoding="utf-8"))
    language = meta.get("language", "")
    if not isinstance(language, str) or language not in LANGUAGES:
        raise ValueError(f"{path}: unknown language {language!r}")
    return meta, body
