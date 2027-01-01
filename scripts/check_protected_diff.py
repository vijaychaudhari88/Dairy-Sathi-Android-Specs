#!/bin/sh
''':'
exec python3 "$0" "$@"
'''
"""Detect protected-path edits, test tampering, and manifest/lockfile changes."""
import argparse
import re
import subprocess
import sys
from pathlib import Path

PROTECTED = [
    "AGENTS.md", "opencode.jsonc", ".github/workflows/", ".github/CODEOWNERS",
    ".opencode/", ".agents/", "vendor/", "VENDOR_MANIFEST.json",
    "scripts/", "evals/", "SECURITY.md",
]
MANIFESTS = {
    "package.json", "package-lock.json", "pnpm-lock.yaml", "yarn.lock",
    "pyproject.toml", "poetry.lock", "uv.lock", "requirements.txt",
    "Cargo.toml", "Cargo.lock", "go.mod", "go.sum",
    "gradle/libs.versions.toml",
}
TEST_RE = re.compile(
    r"(^|/)(tests?|spec|__tests__|src/test|src/androidTest)(/|$)|"
    r"(_test|_spec|\.test|\.spec)\.[A-Za-z0-9]+$"
)
SKIP_RE = re.compile(
    r"\.skip\s*\(|\{\s*skip\s*:|\{\s*todo\s*:|\.todo\s*\(|xit\s*\(|xdescribe\s*\(|@pytest\.mark\.skip|@Ignore|t\.Skip\s*\(|@Disabled|skipTests"
)
BYPASS_RE = re.compile(
    r"\bassert\s+True\b|\bassertTrue\s*\(\s*True\s*\)|\bexpect\s*\(\s*true\s*\)\.toBe\s*\(\s*true\s*\)"
)


def parse_diff(text):
    path = None
    deleted = False
    added = []
    touched = []
    for line in text.splitlines():
        if line.startswith("diff --git a/"):
            if path:
                touched.append((path, deleted, added))
            m = re.match(r"diff --git a/(.+?) b/(.+)$", line)
            path = m.group(2) if m else None
            deleted = False
            added = []
        elif line.startswith("deleted file mode"):
            deleted = True
        elif line.startswith("+") and not line.startswith("+++"):
            added.append(line[1:])
    if path:
        touched.append((path, deleted, added))
    return touched


def match_manifest(path):
    name = Path(path).name
    if name in MANIFESTS or name.startswith("bun.lock") or name.startswith("requirements"):
        return True
    return path.endswith("build.gradle") or path.endswith("build.gradle.kts")


def main():
    ap = argparse.ArgumentParser(description="Detect protected-path edits, test tampering, and manifest/lockfile changes.")
    ap.add_argument("--diff", help="path to unified diff file")
    ap.add_argument("--cached", action="store_true", help="use git diff --cached")
    ap.add_argument("--head", action="store_true", help="use git diff HEAD")
    ap.add_argument("--allow-protected", action="store_true")
    ap.add_argument("--allow-manifests", action="store_true")
    args = ap.parse_args()
    if args.diff:
        diff_text = Path(args.diff).read_text(encoding="utf-8", errors="replace")
    else:
        cmd = ["git", "diff", "HEAD" if args.head else "--cached"]
        try:
            diff_text = subprocess.check_output(cmd, text=True, errors="replace", stderr=subprocess.PIPE)
            if not args.head:
                porcelain = subprocess.check_output(["git", "status", "--porcelain"], text=True, errors="replace", stderr=subprocess.PIPE)
                unstaged = [ln for ln in porcelain.splitlines() if len(ln) >= 2 and ln[1] != " "]
                if unstaged:
                    print(f"WARN: checking staged diff only; {len(unstaged)} unstaged/untracked path(s) not inspected (use --head or stage first).")
        except FileNotFoundError:
            print("FAIL: git executable not found (cannot inspect diffs)", file=sys.stderr)
            return 1
        except subprocess.CalledProcessError as exc:
            first_line = (exc.stderr or "").strip().splitlines()
            msg = first_line[0] if first_line else f"exit {exc.returncode}"
            hint = " (initialize git and create a baseline commit first)" if exc.returncode in (128, 129) else ""
            print(f"FAIL: git diff failed: {msg}{hint}", file=sys.stderr)
            return 1
    touched = parse_diff(diff_text)
    protected, test_fail, manifest = [], [], []
    for path, deleted, added in touched:
        if not args.allow_protected and any(path == p or path.startswith(p) for p in PROTECTED):
            protected.append(path)
        if TEST_RE.search(path):
            if deleted:
                test_fail.append(f"deleted test: {path}")
            for line in added:
                if SKIP_RE.search(line):
                    test_fail.append(f"skip marker in {path}: {line.strip()[:120]}")
                if BYPASS_RE.search(line):
                    test_fail.append(f"assertion bypass in {path}: {line.strip()[:120]}")
        if not args.allow_manifests and match_manifest(path):
            manifest.append(path)
    print(f"CODE_PROTECTED_VERDICT: {'FAIL' if protected else 'PASS'} ({len(protected)} issues)")
    print(f"TEST_DIFF_VERDICT: {'FAIL' if test_fail else 'PASS'} ({len(test_fail)} issues)")
    print(f"MANIFEST_VERDICT: {'FAIL' if manifest else 'PASS'} ({len(manifest)} issues)")
    for group in (protected, test_fail, manifest):
        for item in group:
            print("  FAIL:", item)
    return 1 if (protected or test_fail or manifest) else 0


if __name__ == "__main__":
    sys.exit(main())
