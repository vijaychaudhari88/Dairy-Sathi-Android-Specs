#!/bin/sh
''':'
exec python3 "$0" "$@"
'''
"""Detect protected-path edits, test tampering, and manifest/lockfile changes."""
import argparse
import os
import re
import subprocess
import sys
import tempfile
from pathlib import Path

EMPTY_TREE_SHA = "4b825dc642cb6eb9a060e54bf8d69288fbee4904"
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


def _run_git(args):
    return subprocess.run(
        ["git", *args],
        capture_output=True, text=True, errors="replace", check=False, shell=False,
    )


def _check_git_repo():
    res = _run_git(["rev-parse", "--is-inside-work-tree"])
    if res.returncode != 0 or res.stdout.strip() != "true":
        return False, "ERROR: not a git repository"
    return True, None


def _valid_rev_token(rev):
    text = str(rev or "").strip()
    if not text or text.startswith("-") or any(ch.isspace() for ch in text):
        return None
    return text


def _get_commit_diff(rev):
    safe_rev = _valid_rev_token(rev)
    if safe_rev is None:
        return None, f"ERROR: invalid commit ref: {rev!r}", 2
    chk = _run_git(["rev-parse", "--verify", f"{safe_rev}^{{commit}}"])
    if chk.returncode != 0:
        if safe_rev == "HEAD":
            return None, "ERROR: no commits yet on HEAD", 2
        return None, f"ERROR: invalid commit ref: {safe_rev}", 2
    parent = _run_git(["rev-parse", "--verify", f"{safe_rev}^"])
    if parent.returncode == 0:
        cmd = ["diff-tree", "--no-commit-id", "--no-renames", "--unified=3", "-p", "-m", "--first-parent", safe_rev]
    else:
        cmd = ["diff", "--unified=3", EMPTY_TREE_SHA, safe_rev]
    res = _run_git(cmd)
    if res.returncode != 0:
        first = (res.stderr or "").strip().splitlines()
        return None, f"ERROR: git diff failed: {first[0] if first else f'exit {res.returncode}'}", 2
    return res.stdout, None, 0


def _read_git_diff(args):
    try:
        ok, err = _check_git_repo()
        if not ok:
            return None, err, 2
        if args.head or args.commit is not None:
            target = "HEAD" if args.head else args.commit
            return _get_commit_diff(target)
        if args.worktree:
            chk = _run_git(["rev-parse", "--verify", "HEAD^{commit}"])
            if chk.returncode != 0:
                return None, "ERROR: no commits yet on HEAD", 2
            res = _run_git(["diff", "--unified=3", "HEAD"])
            if res.returncode != 0:
                first = (res.stderr or "").strip().splitlines()
                return None, f"ERROR: git diff failed: {first[0] if first else f'exit {res.returncode}'}", 2
            return res.stdout, None, 0
        # Default / --cached: staged diff (preserves .githooks/pre-commit behavior).
        res = _run_git(["diff", "--cached"])
        if res.returncode != 0:
            first = (res.stderr or "").strip().splitlines()
            return None, f"ERROR: git diff failed: {first[0] if first else f'exit {res.returncode}'}", 2
        porcelain = _run_git(["status", "--porcelain"])
        if porcelain.returncode == 0:
            unstaged = [ln for ln in porcelain.stdout.splitlines() if len(ln) >= 2 and ln[1] != " "]
            if unstaged:
                print(
                    f"WARN: checking staged diff only; {len(unstaged)} unstaged/untracked path(s) "
                    "not inspected (use --head, --commit <rev>, --worktree, or stage first).",
                    file=sys.stderr,
                )
        return res.stdout, None, 0
    except FileNotFoundError:
        return None, "ERROR: git executable not found (cannot inspect diffs)", 2


def run_self_test():
    script = str(Path(__file__).resolve())

    def invoke(cwd, argv):
        return subprocess.run(
            [sys.executable, script, *argv],
            cwd=str(cwd), capture_output=True, text=True, check=False,
        )

    def git_ok(cwd, argv):
        r = subprocess.run(["git", "-C", str(cwd), *argv], capture_output=True, text=True, check=False)
        assert r.returncode == 0, f"git {argv} failed: {r.stderr}"
        return r.stdout.strip()

    tmp_base = os.environ.get("TMPDIR") or None
    with tempfile.TemporaryDirectory(prefix="cpd-selftest-", dir=tmp_base) as td:
        root = Path(td)

        # 1. Non-git directory -> clean ERROR + exit 2, no traceback
        nongit = root / "nongit"
        nongit.mkdir()
        r = invoke(nongit, ["--head"])
        assert r.returncode == 2 and "ERROR:" in r.stderr and "Traceback" not in r.stderr, (r.returncode, r.stderr)

        # 2. Zero-commit repo -> clean ERROR + exit 2, no traceback
        empty_repo = root / "empty-repo"
        empty_repo.mkdir()
        git_ok(empty_repo, ["init", "-b", "main"])
        r = invoke(empty_repo, ["--head"])
        assert r.returncode == 2 and "no commits" in r.stderr and "Traceback" not in r.stderr, (r.returncode, r.stderr)
        r_wt = invoke(empty_repo, ["--worktree"])
        assert r_wt.returncode == 2 and "no commits" in r_wt.stderr and "Traceback" not in r_wt.stderr, (r_wt.returncode, r_wt.stderr)

        # 3. Root commit modifying protected file -> --head catches it cleanly
        root_repo = root / "root-repo"
        root_repo.mkdir()
        git_ok(root_repo, ["init", "-b", "main"])
        git_ok(root_repo, ["config", "user.email", "test@example.local"])
        git_ok(root_repo, ["config", "user.name", "Test"])
        (root_repo / "AGENTS.md").write_text("# agents\n", encoding="utf-8")
        git_ok(root_repo, ["add", "AGENTS.md"])
        git_ok(root_repo, ["commit", "-m", "root"])
        r_root = invoke(root_repo, ["--head"])
        assert r_root.returncode == 1, (r_root.returncode, r_root.stdout, r_root.stderr)
        assert "INSPECTED_FILES: 1" in r_root.stdout and "CODE_PROTECTED_VERDICT: FAIL" in r_root.stdout, r_root.stdout

        # 4. Clean repo where HEAD modifies app/build.gradle.kts -> --head & --commit HEAD FAIL
        repo = root / "repo"
        repo.mkdir()
        git_ok(repo, ["init", "-b", "main"])
        git_ok(repo, ["config", "user.email", "test@example.local"])
        git_ok(repo, ["config", "user.name", "Test"])
        (repo / "README.md").write_text("hi\n", encoding="utf-8")
        git_ok(repo, ["add", "README.md"])
        git_ok(repo, ["commit", "-m", "init"])
        (repo / "app").mkdir()
        (repo / "app" / "build.gradle.kts").write_text("// dep\n", encoding="utf-8")
        git_ok(repo, ["add", "app/build.gradle.kts"])
        git_ok(repo, ["commit", "-m", "manifest"])

        r_head = invoke(repo, ["--head"])
        assert r_head.returncode == 1, (r_head.returncode, r_head.stdout, r_head.stderr)
        assert "INSPECTED_FILES: 1" in r_head.stdout and "MANIFEST_VERDICT: FAIL" in r_head.stdout, r_head.stdout

        r_com = invoke(repo, ["--commit", "HEAD"])
        assert r_com.returncode == r_head.returncode and r_com.stdout == r_head.stdout, (r_com.stdout, r_head.stdout)

        r_bad = invoke(repo, ["--commit", "no-such-ref"])
        assert r_bad.returncode == 2 and "ERROR:" in r_bad.stderr and "Traceback" not in r_bad.stderr, r_bad.stderr
        r_opt = invoke(repo, ["--commit=--bad"])
        assert r_opt.returncode == 2 and "ERROR:" in r_opt.stderr and "Traceback" not in r_opt.stderr, r_opt.stderr

        # 5. --worktree catches uncommitted edit to protected file against HEAD
        (repo / "AGENTS.md").write_text("# agents\n", encoding="utf-8")
        git_ok(repo, ["add", "AGENTS.md"])
        git_ok(repo, ["commit", "-m", "add agents"])
        (repo / "AGENTS.md").write_text("# changed\n", encoding="utf-8")
        r_wt2 = invoke(repo, ["--worktree"])
        assert r_wt2.returncode == 1 and "CODE_PROTECTED_VERDICT: FAIL" in r_wt2.stdout, (r_wt2.returncode, r_wt2.stdout)
        git_ok(repo, ["checkout", "--", "AGENTS.md"])

        # 6. Default staged mode catches staged manifest/protected edit
        (repo / "package.json").write_text("{}\n", encoding="utf-8")
        git_ok(repo, ["add", "package.json"])
        r_st = invoke(repo, [])
        assert r_st.returncode == 1 and "MANIFEST_VERDICT: FAIL" in r_st.stdout, (r_st.returncode, r_st.stdout)
        git_ok(repo, ["reset", "HEAD", "package.json"])
        (repo / "package.json").unlink()

        # 7. Empty --diff file -> INSPECTED_FILES: 0 + WARN on stderr, exit 0
        empty_diff = root / "empty.diff"
        empty_diff.write_text("", encoding="utf-8")
        r_ed = invoke(repo, ["--diff", str(empty_diff)])
        assert r_ed.returncode == 0, (r_ed.returncode, r_ed.stdout, r_ed.stderr)
        assert "INSPECTED_FILES: 0" in r_ed.stdout, r_ed.stdout
        assert "WARN: empty diff (0 files inspected)" in r_ed.stderr, r_ed.stderr

    print("CHECK_PROTECTED_DIFF_SELF_TEST: PASS")
    return 0


def main():
    ap = argparse.ArgumentParser(description="Detect protected-path edits, test tampering, and manifest/lockfile changes.")
    ap.add_argument("--diff", help="path to unified diff file")
    ap.add_argument("--cached", action="store_true", help="inspect staged diff (git diff --cached)")
    ap.add_argument("--head", action="store_true", help="inspect committed HEAD diff")
    ap.add_argument("--commit", help="inspect diff introduced by the given commit rev")
    ap.add_argument("--worktree", action="store_true", help="inspect uncommitted tracked changes vs. HEAD (git diff HEAD)")
    ap.add_argument("--allow-protected", action="store_true")
    ap.add_argument("--allow-manifests", action="store_true")
    ap.add_argument("--self-test", action="store_true", help="run stdlib self-tests inside $TMPDIR")
    args = ap.parse_args()
    if args.self_test:
        return run_self_test()
    if args.diff:
        diff_path = Path(args.diff)
        if not diff_path.is_file():
            print(f"ERROR: diff file not found: {args.diff}", file=sys.stderr)
            return 2
        diff_text = diff_path.read_text(encoding="utf-8", errors="replace")
    else:
        diff_text, err, rc = _read_git_diff(args)
        if err:
            print(err, file=sys.stderr)
            return rc
    touched = parse_diff(diff_text)
    if len(touched) == 0:
        print("WARN: empty diff (0 files inspected)", file=sys.stderr)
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
    print(f"INSPECTED_FILES: {len(touched)}")
    print(f"CODE_PROTECTED_VERDICT: {'FAIL' if protected else 'PASS'} ({len(protected)} issues)")
    print(f"TEST_DIFF_VERDICT: {'FAIL' if test_fail else 'PASS'} ({len(test_fail)} issues)")
    print(f"MANIFEST_VERDICT: {'FAIL' if manifest else 'PASS'} ({len(manifest)} issues)")
    for group in (protected, test_fail, manifest):
        for item in group:
            print("  FAIL:", item)
    return 1 if (protected or test_fail or manifest) else 0


if __name__ == "__main__":
    sys.exit(main())
