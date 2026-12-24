#!/usr/bin/env python3
"""Fast zero-dependency CLI lookup over Dairy Sathi PRD, specs, and 50-phase plan.

Examples:
  python3 docs/agent-index/lookup.py phase 26
  python3 docs/agent-index/lookup.py step 153
  python3 docs/agent-index/lookup.py spec 5.2
  python3 docs/agent-index/lookup.py file RecordAiUseCase
  python3 docs/agent-index/lookup.py id alert:17
  python3 docs/agent-index/lookup.py id calving_records
  python3 docs/agent-index/lookup.py search "36h split" --limit 8
  python3 docs/agent-index/lookup.py deps P26
  python3 docs/agent-index/lookup.py ready P01,P02,P03
  python3 docs/agent-index/lookup.py check
"""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
from pathlib import Path
from typing import Any

INDEX_DIR = Path(__file__).resolve().parent
ROOT = INDEX_DIR.parents[1]


def load_json(name: str) -> Any:
    return json.loads((INDEX_DIR / name).read_text(encoding="utf-8"))


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def parse_phase_num(raw: str) -> int:
    m = re.match(r"^[Pp]?(\d{1,2})$", raw.strip())
    if not m:
        raise ValueError(f"Invalid phase selector: {raw}")
    num = int(m.group(1))
    if not 1 <= num <= 50:
        raise ValueError(f"Phase out of range (1..50): {num}")
    return num


def parse_step_num(raw: str) -> int:
    m = re.match(r"^[Ss]?(\d{1,3})$", raw.strip())
    if not m:
        raise ValueError(f"Invalid step selector: {raw}")
    num = int(m.group(1))
    if not 1 <= num <= 300:
        raise ValueError(f"Step out of range (1..300): {num}")
    return num


def emit(data: Any, as_json: bool, lines: list[str]) -> int:
    if as_json:
        print(json.dumps(data, ensure_ascii=False, indent=2))
    else:
        print("\n".join(lines))
    return 0


def cmd_phase(args: argparse.Namespace) -> int:
    pnum = parse_phase_num(args.target)
    pdata = load_json("phases.json")
    phase = next(p for p in pdata["phases"] if p["phase"] == pnum)
    lines = [
        f"{phase['id']} — {phase['title']}",
        f"File: {phase['file']}:L{phase['start_line']}-L{phase['end_line']} | Track {phase['track']} | {phase['layer']} | Effort: {phase['effort']}",
        f"Depends On: {', '.join(f'P{d:02d}' for d in phase['depends_on']) or 'None'} | Unlocks: {', '.join(f'P{u:02d}' for u in phase['unlocks']) or 'None'}",
        f"PRD Specs: {', '.join(phase['prd_specs']) or 'None'} | ADRs: {', '.join(phase['adrs']) or 'None'}",
        f"Objective: {phase['objective']}",
        f"Exit Gate: {phase['exit_gate']}",
        "Steps:",
    ]
    for st in phase["steps"]:
        lines.append(f"  - {st['id']} (L{st['start_line']}-L{st['end_line']}): {st['title']}")
        if st["target_paths"]:
            lines.append(f"      Files: {', '.join(st['target_paths'][:4])}{' ...' if len(st['target_paths']) > 4 else ''}")
    return emit(phase, args.json, lines)


def cmd_step(args: argparse.Namespace) -> int:
    snum = parse_step_num(args.target)
    pdata = load_json("phases.json")
    found = None
    for p in pdata["phases"]:
        for st in p["steps"]:
            if st["step"] == snum:
                found = st
                break
    if not found:
        print(f"Step {snum} not found", file=sys.stderr)
        return 1
    src = (ROOT / found["file"]).read_text(encoding="utf-8").splitlines()
    verbatim = "\n".join(src[found["start_line"] - 1 : found["end_line"]])
    payload = {**found, "text": verbatim}
    lines = [
        f"{found['id']} ({found['phase']} · {found['file']}:L{found['start_line']}-L{found['end_line']})",
        f"PRD Specs: {', '.join(found['prd_specs'])}",
        f"Target Paths: {', '.join(found['target_paths']) or '(none)'}",
        "---",
        verbatim,
    ]
    return emit(payload, args.json, lines)


def cmd_spec(args: argparse.Namespace) -> int:
    sdata = load_json("specs.json")
    q = args.target.strip()
    doc = next((d for d in sdata["docs"] if d["id"].lower() == q.lower()), None)
    if not doc:
        doc = next((d for d in sdata["docs"] if q.lower() in d["path"].lower()), None)
    if not doc:
        print(f"Spec not found: {q}", file=sys.stderr)
        return 1
    lines = [
        f"{doc['id']} — {doc['title']}",
        f"File: {doc['path']} ({doc['lines']} lines, {doc['words']} words)",
        f"Implementing Phases: {', '.join(doc['implementing_phases']) or '(cross-cutting / none)'}",
        f"ADRs: {', '.join(doc['adrs']) or 'None'}",
        "Headings:",
    ]
    for h in doc["headings"]:
        indent = "  " * max(0, h["level"] - 1)
        lines.append(f"  {indent}L{h['start_line']}-L{h['end_line']}: {h['text']}")
    return emit(doc, args.json, lines)


def cmd_file(args: argparse.Namespace) -> int:
    fmap: dict[str, list[dict[str, Any]]] = load_json("files-to-spec.json")
    q = args.target.strip().lower()
    matches = [(k, v) for k, v in fmap.items() if q in k.lower()]
    if not matches:
        print(f"No indexed target path matches: {args.target}", file=sys.stderr)
        return 1
    lines = [f"Target path matches for '{args.target}' ({len(matches)}):"]
    for path, entries in matches[: args.limit]:
        lines.append(f"- {path}")
        for e in entries:
            lines.append(
                f"    {e['phase']} {e['step']} ({e['file']}:L{e['start_line']}-L{e['end_line']}) | specs: {', '.join(e['prd_specs'])}"
            )
    if len(matches) > args.limit:
        lines.append(f"... ({len(matches) - args.limit} more; use --limit)")
    return emit(dict(matches[: args.limit]), args.json, lines)


def cmd_id(args: argparse.Namespace) -> int:
    syms = load_json("symbols.json")
    raw = args.target.strip()
    low = raw.lower()

    # Check typed prefix first (e.g. alert:17, table:animals, adr:05, report:5, setting:10)
    prefix_map = {
        "adr": "adrs",
        "alert": "alerts",
        "report": "reports",
        "setting": "settings",
        "table": "tables",
        "index": "indexes",
        "trigger": "auto_triggers",
        "cat": "validation_categories",
        "worker": "workmanager_jobs",
        "fsm": "fsms",
        "conflict": "conflicts",
        "module": "prd_modules",
    }

    hits: list[tuple[str, str, dict[str, Any]]] = []
    if ":" in raw:
        pref, key = raw.split(":", 1)
        bucket_name = prefix_map.get(pref.lower())
        if bucket_name:
            bucket = syms[bucket_name]
            for k, v in bucket.items():
                if k.lower() == key.lower() or key.lower() in k.lower():
                    hits.append((bucket_name, k, v))
            if not hits and pref.lower() == "adr":
                norm = f"ADR-{key.zfill(2)}"
                if norm in bucket:
                    hits.append((bucket_name, norm, bucket[norm]))
            if not hits and pref.lower() == "module":
                norm = key.zfill(2)
                if norm in bucket:
                    hits.append((bucket_name, norm, bucket[norm]))
    else:
        for bname, bucket in syms.items():
            for k, v in bucket.items():
                blob = f"{k} {v.get('name', '')} {v.get('area', '')} {v.get('title', '')}".lower()
                if k.lower() == low:
                    hits.insert(0, (bname, k, v))
                elif low in blob:
                    hits.append((bname, k, v))

    if not hits:
        print(f"No symbol match for: {raw}", file=sys.stderr)
        return 1

    lines = [f"Symbol matches for '{raw}' ({len(hits)}):"]
    out: list[dict[str, Any]] = []
    for bname, k, v in hits[: args.limit]:
        out.append({"bucket": bname, "key": k, **v})
        loc = v.get("spec_file") or v.get("file") or v.get("path", "")
        ln = v.get("line") or v.get("start_line")
        ln_str = f":L{ln}" if ln else ""
        label = v.get("name") or v.get("area") or v.get("title") or v.get("definition") or v.get("source") or ""
        lines.append(f"- [{bname}] {k}: {label}")
        if loc:
            lines.append(f"    Source: {loc}{ln_str}")
        if v.get("phases"):
            lines.append(f"    Phases: {', '.join(v['phases'])}")
        elif v.get("phase"):
            lines.append(f"    Phase: {v['phase']}{' ' + v['step'] if v.get('step') else ''}")
        if v.get("steps") and isinstance(v["steps"], list) and v["steps"]:
            if isinstance(v["steps"][0], dict):
                srefs = [f"{r['phase']}:{r['step']}" for r in v["steps"][:6]]
            else:
                pref = f"{v['phase']}:" if v.get("phase") else ""
                srefs = [f"{pref}{r}" for r in v["steps"][:6]]
            lines.append(f"    Steps: {', '.join(srefs)}")
    return emit(out, args.json, lines)


def score_match(terms: list[str], title: str, body: str) -> int:
    tl = title.lower()
    bl = body.lower()
    score = 0
    for t in terms:
        if t in tl:
            score += 6
        if t in bl:
            score += 2
    if len(terms) > 1 and " ".join(terms) in (tl + " " + bl):
        score += 5
    return score


def cmd_search(args: argparse.Namespace) -> int:
    terms = [t.lower() for t in re.split(r"\s+", " ".join(args.query).strip()) if t]
    if not terms:
        print("Empty query", file=sys.stderr)
        return 1

    results: list[tuple[int, str, str, str, str]] = []
    scope = args.scope

    if scope in {"all", "prd"}:
        sdata = load_json("specs.json")
        for d in sdata["docs"]:
            h_text = " ".join(h["text"] for h in d["headings"])
            sc = score_match(terms, d["title"], h_text)
            if sc > 0:
                best_h = next(
                    (h for h in d["headings"] if any(t in h["text"].lower() for t in terms)),
                    None,
                )
                loc = f"{d['path']}:L{best_h['start_line']}-L{best_h['end_line']}" if best_h else d["path"]
                results.append((sc, "SPEC", d["id"], d["title"], loc))

    if scope in {"all", "plan"}:
        pdata = load_json("phases.json")
        for p in pdata["phases"]:
            sc = score_match(terms, p["title"], f"{p['objective']} {p['exit_gate']} {' '.join(p['prd_specs'])}")
            if sc > 0:
                results.append((sc, "PHASE", p["id"], p["title"], f"{p['file']}:L{p['start_line']}-L{p['end_line']}"))
            for st in p["steps"]:
                ssc = score_match(
                    terms,
                    st["title"],
                    f"{st['action_preview']} {' '.join(st['target_paths'])} {st['acceptance']}",
                )
                if ssc > 0:
                    results.append((ssc, "STEP", st["id"], f"{p['id']}: {st['title']}", f"{st['file']}:L{st['start_line']}-L{st['end_line']}"))

    if scope in {"all", "files"}:
        fmap = load_json("files-to-spec.json")
        for path, entries in fmap.items():
            sc = score_match(terms, path, " ".join(e["title"] for e in entries))
            if sc > 0:
                e0 = entries[0]
                results.append((sc + 1, "FILE", e0["step"], path, f"{e0['file']}:L{e0['start_line']} ({len(entries)} ref)"))

    if scope in {"all", "symbols"}:
        syms = load_json("symbols.json")
        for bname, bucket in syms.items():
            for k, v in bucket.items():
                title = f"{k} {v.get('name', v.get('area', v.get('title', '')))}"
                body = json.dumps(v, ensure_ascii=False)
                sc = score_match(terms, title, body)
                if sc > 0:
                    loc = v.get("spec_file") or v.get("file") or v.get("path", "")
                    ln = v.get("line") or v.get("start_line")
                    results.append((sc, bname.upper(), k, title.strip(), f"{loc}:L{ln}" if ln else loc))

    results.sort(key=lambda x: (-x[0], x[1], x[2]))
    top = results[: args.limit]
    payload = [
        {"score": s, "kind": k, "id": i, "title": t, "location": loc}
        for s, k, i, t, loc in top
    ]
    lines = [f"Search '{' '.join(terms)}' ({len(top)}/{len(results)} hits):"]
    for s, k, i, t, loc in top:
        lines.append(f"  [{k}:{i}] {t} — {loc} (score={s})")
    return emit(payload, args.json, lines)


def cmd_deps(args: argparse.Namespace) -> int:
    pnum = parse_phase_num(args.target)
    pdata = load_json("phases.json")
    by_num = {p["phase"]: p for p in pdata["phases"]}
    p = by_num[pnum]
    up = [f"P{d:02d} ({by_num[d]['title']})" for d in p["depends_on"]]
    dn = [f"P{u:02d} ({by_num[u]['title']})" for u in p["unlocks"]]
    payload = {
        "phase": p["id"],
        "title": p["title"],
        "depends_on": [f"P{d:02d}" for d in p["depends_on"]],
        "unlocks": [f"P{u:02d}" for u in p["unlocks"]],
        "parallelizable_with": p["parallelizable_with"],
    }
    lines = [
        f"{p['id']} — {p['title']}",
        "Depends On: " + (", ".join(up) if up else "None"),
        "Unlocks: " + (", ".join(dn) if dn else "None"),
        f"Parallelizable With: {p['parallelizable_with']}",
    ]
    return emit(payload, args.json, lines)


def cmd_ready(args: argparse.Namespace) -> int:
    done: set[int] = set()
    if args.completed:
        for tok in re.split(r"[,\s]+", args.completed.strip()):
            if tok:
                done.add(parse_phase_num(tok))
    pdata = load_json("phases.json")
    ready = [
        p
        for p in pdata["phases"]
        if p["phase"] not in done and all(d in done for d in p["depends_on"])
    ]
    lines = [
        f"Completed: {len(done)}/50 | Ready to start ({len(ready)}):"
    ]
    for p in ready:
        lines.append(f"  - {p['id']} ({p['effort']}): {p['title']} [{p['file']}:L{p['start_line']}]")
    return emit(
        [
            {"id": p["id"], "title": p["title"], "effort": p["effort"], "file": p["file"], "start_line": p["start_line"]}
            for p in ready
        ],
        args.json,
        lines,
    )


def cmd_check(args: argparse.Namespace) -> int:
    manifest = load_json("manifest.json")
    expected: dict[str, str] = manifest["files_sha256"]
    actual_files = sorted((ROOT / "docs" / "prd").rglob("*.md")) + sorted(
        (ROOT / "docs" / "plan").rglob("*.md")
    )
    actual = {p.resolve().relative_to(ROOT).as_posix(): sha256_file(p) for p in actual_files}

    added = sorted(set(actual) - set(expected))
    removed = sorted(set(expected) - set(actual))
    changed = sorted(k for k in set(actual) & set(expected) if actual[k] != expected[k])
    ok = not (added or removed or changed)

    payload = {
        "ok": ok,
        "indexed_files": len(expected),
        "added": added,
        "removed": removed,
        "changed": changed,
        "counts": manifest["counts"],
    }
    if ok:
        lines = [
            f"OK: agent index fresh ({len(expected)} canonical files, {manifest['counts']['prd_atomic_specs']} specs, {manifest['counts']['phases']} phases, {manifest['counts']['steps']} steps)."
        ]
    else:
        lines = [
            f"STALE: added={len(added)}, removed={len(removed)}, changed={len(changed)}. Run: python3 docs/agent-index/rebuild.py --with-graph"
        ]
        for lbl, items in (("added", added), ("removed", removed), ("changed", changed)):
            for it in items[:10]:
                lines.append(f"  [{lbl}] {it}")
    emit(payload, args.json, lines)
    return 0 if ok else 1


def main() -> int:
    p = argparse.ArgumentParser(description="Query Dairy Sathi PRD/Spec/Plan agent index.")
    p.add_argument("--json", action="store_true", help="Emit JSON output")
    sub = p.add_subparsers(dest="cmd", required=True)

    sp = sub.add_parser("phase", help="Show phase summary and line ranges")
    sp.add_argument("target")
    sp.set_defaults(func=cmd_phase)

    sp = sub.add_parser("step", help="Show exact step block")
    sp.add_argument("target")
    sp.set_defaults(func=cmd_step)

    sp = sub.add_parser("spec", help="Show PRD spec headings and implementing phases")
    sp.add_argument("target")
    sp.set_defaults(func=cmd_spec)

    sp = sub.add_parser("file", help="Reverse-lookup target code/config path to step & spec")
    sp.add_argument("target")
    sp.add_argument("--limit", type=int, default=15)
    sp.set_defaults(func=cmd_file)

    sp = sub.add_parser("id", help="Lookup ADR, Alert, Report, Setting, Table, Index, Trigger, Cat, Worker, FSM, Conflict, Module")
    sp.add_argument("target")
    sp.add_argument("--limit", type=int, default=12)
    sp.set_defaults(func=cmd_id)

    sp = sub.add_parser("search", help="Ranked keyword search across specs, plans, files, and symbols")
    sp.add_argument("query", nargs="+")
    sp.add_argument("--scope", choices=["all", "prd", "plan", "files", "symbols"], default="all")
    sp.add_argument("--limit", type=int, default=10)
    sp.set_defaults(func=cmd_search)

    sp = sub.add_parser("deps", help="Show phase dependencies and unlocks")
    sp.add_argument("target")
    sp.set_defaults(func=cmd_deps)

    sp = sub.add_parser("ready", help="List phases ready to start given completed phases")
    sp.add_argument("completed", nargs="?", default="")
    sp.set_defaults(func=cmd_ready)

    sp = sub.add_parser("check", help="Check SHA-256 index freshness")
    sp.set_defaults(func=cmd_check)

    args = p.parse_args()
    try:
        return args.func(args)
    except ValueError as exc:
        print(f"Error: {exc}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main())
