#!/bin/sh
''':'
exec python3 "$0" "$@"
'''
"""Check project verify-* skills for drift since their recorded sync_commit."""
import argparse
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
EXCLUDE = {".git", ".agents", "vendor", ".opencode", "evals", "node_modules", "__pycache__"}


def parse_metadata(text):
    commit = re.search(r"^\s*sync_commit:\s*([A-Za-z0-9._-]+)", text, re.M)
    inline = re.search(r"^\s*covered_paths:\s*\[([^\]]*)\]", text, re.M | re.S)
    paths = []
    if inline:
        paths = [p.strip().strip("'\"") for p in inline.group(1).split(",") if p.strip()]
    else:
        block = re.search(r"^\s*covered_paths:\s*\n((?:\s*-\s*.+\n?)+)", text, re.M)
        if block:
            paths = [re.sub(r"^\s*-\s*", "", l).strip().strip("'\"") for l in block.group(1).splitlines() if l.strip()]
    return (commit.group(1) if commit else None), [p for p in paths if p]


def discover():
    found = set()
    for p in ROOT.rglob("SKILL.md"):
        rel = p.relative_to(ROOT)
        if any(part in EXCLUDE for part in rel.parts[:-1]):
            continue
        name = p.parent.name
        if name.startswith("verify-") or name.endswith("-verify"):
            found.add(p)
    opencode_skills = ROOT / ".opencode" / "skills"
    if opencode_skills.is_dir():
        for p in opencode_skills.glob("*/SKILL.md"):
            name = p.parent.name
            if name.startswith("verify-") or name.endswith("-verify"):
                found.add(p)
    return sorted(found)


def check_skill(path):
    text = path.read_text(encoding="utf-8", errors="replace")
    commit, paths = parse_metadata(text)
    rel = path.relative_to(ROOT)
    if not commit or not paths:
        return [f"{rel}: missing sync_commit or covered_paths"]
    if not re.fullmatch(r"[0-9a-fA-F]{7,40}", commit):
        return [f"{rel}: invalid sync_commit {commit}"]
    cmd = ["git", "diff", "--name-only", f"{commit}..HEAD", "--", *paths]
    res = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True)
    if res.returncode != 0:
        return [f"{rel}: git diff failed for sync_commit {commit}: {res.stderr.strip()[:160]}"]
    changed = [line for line in res.stdout.splitlines() if line.strip()]
    if changed:
        return [f"{rel}: covered files changed since {commit}: {', '.join(changed)}"]
    return []


def main():
    ap = argparse.ArgumentParser(description="Check project verify-* skills for drift since their recorded sync_commit.")
    ap.add_argument("--skill", help="specific verify-* SKILL.md to check")
    args = ap.parse_args()
    skills = [Path(args.skill)] if args.skill else discover()
    if not skills:
        print("VERIFY_DRIFT: no project-local verify-* skills found; PASS (0 skills)")
        return 0
    issues = []
    for p in skills:
        issues.extend(check_skill(p if p.is_absolute() else ROOT / p))
    print(f"VERIFY_DRIFT: skills={len(skills)} issues={len(issues)}")
    for i in issues:
        print("  FAIL:", i)
    return 1 if issues else 0


if __name__ == "__main__":
    sys.exit(main())
