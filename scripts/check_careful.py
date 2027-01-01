#!/bin/sh
''':'
exec python3 "$0" "$@"
'''
"""Stdlib-only destructive shell command guard for CLI and PreToolUse JSON stdin.

Exit codes:
  0  clean (no findings)
  2  BLOCK finding, or ASK finding with --strict
  3  ASK finding (without --strict)
"""
import argparse
import json
import os
import re
import shlex
import sys

BROAD = {
    "/", "/*", "~", "~/*", "$HOME", "$HOME/*", "${HOME}", "${HOME}/*", ".", "./", "..", "../*", "*",
    "/bin", "/boot", "/data", "/etc", "/home", "/lib", "/lib64", "/opt", "/proc", "/root",
    "/sbin", "/sys", "/System", "/usr", "/var",
}
SHELLS = {"sh", "bash", "dash", "zsh", "ash", "ksh"}
TEXT_ONLY = {"grep", "egrep", "fgrep", "rg", "ag", "ack", "echo", "printf"}
SQL_DROP_RE = re.compile(r"\bDROP\s+(?:TABLE|DATABASE|SCHEMA|PARTITION|KEYSPACE|OWNED)\b", re.I)
SQL_TRUNC_RE = re.compile(r"(?<![-\w])TRUNCATE(?:\s+TABLE)?\b", re.I)
SQL_DELETE_RE = re.compile(r"(?:^|[^A-Za-z0-9_])DELETE\s+FROM\b|\bMERGE\b[\s\S]*?\bTHEN\s+DELETE\b", re.I)
SQL_EXPLAIN_PREFIX_RE = re.compile(
    r"(?:^|[\"'`;(\n])\s*EXPLAIN(?:\s+(?:QUERY\s+PLAN|PLAN\s+FOR|VERBOSE|EXTENDED|FORMAT\s*=\s*\w+))*\s+",
    re.I,
)
SQL_CLIENT_RE = re.compile(
    r"(?:^|[\s;&|(\"'/])(?:psql|pg:psql|mysql|mysqlsh|mycli|mariadb|sqlite3|pgcli|usql|"
    r"wrangler\s+d1\s+execute|turso\s+db\s+shell|invoke-sqlcmd|clickhouse(?:-client)?|"
    r"duckdb|sqlcmd|snowsql|bq\s+query|cockroach\s+sql|mongosh|cqlsh|supabase\s+db|"
    r"prisma\s+db\s+execute|rails\s+(?:db|dbconsole)|manage\.py\s+dbshell)\b|"
    r"\.(?:execute(?:script|many)?|query|exec|raw|sql)\s*\(|executeraw|"
    r"\b(?:sqlalchemy|pymysql|psycopg|sqlite3\.connect)\b",
    re.I,
)
DB_RESET_RE = re.compile(
    r"\bprisma\s+migrate\s+reset\b|"
    r"\bprisma\s+db\s+push\s+[^;&|\n]*--(?:force-reset|accept-data-loss)\b|"
    r"\balembic\s+downgrade\s+(?:base|-\d+)\b|"
    r"\bsupabase\s+db\s+reset\b|"
    r"\b(?:rails|rake)\s+db:(?:drop|reset|purge|schema:load)\b|"
    r"\bmanage\.py\s+flush\b|"
    r"(?:^|[\s;&|(])dropdb\b|"
    r"\bredis-cli\b[^;&|\n]*\bflush(?:all|db)\b|"
    r"\bdropdatabase\s*\(",
    re.I,
)
CLOUD_DESTROY_RE = re.compile(
    r"\bterraform\s+(?:destroy|apply\s+[^;&|\n]*-destroy)\b|"
    r"\bpulumi\s+destroy\b|"
    r"(?:^|[\s;&|(])aws\s+(?:s3\s+(?:rm\s+[^;&|\n]*--recursive|rb|sync\s+[^;&|\n]*--delete)|"
    r"[a-z0-9-]+\s+(?:delete|terminate|remove|deregister)-[a-z0-9-]+)|"
    r"(?:^|[\s;&|(])(?:gcloud|az|doctl)\s+[^;&|\n]*\b(?:delete|destroy)\b|"
    r"(?:^|[\s;&|(])(?:flyctl|fly)\s+(?:destroy|apps\s+destroy)\b|"
    r"\bheroku\s+(?:apps:destroy|pg:reset)\b|"
    r"\bhelm\s+(?:uninstall|delete)\b|"
    r"\bgh\s+(?:repo|release)\s+delete\b|"
    r"\bkubectl\s+delete\b|"
    r"\bdocker\s+(?:rm\s+-[a-zA-Z]*f|system\s+prune|volume\s+(?:rm|prune))\b",
    re.I,
)
CLOUD_DRY_RE = re.compile(r"--dryrun|--dry-run|(?:^|\s)plan(?:\s|$)", re.I)
MKFS_RE = re.compile(r"(?:^|[;&|]\s*|\s)(?:\S*/)?mkfs(?:\.[a-z0-9_+-]+)?(?:\s|$)")
DD_DEV_RE = re.compile(r"\bof=/dev/(?!null\b|stdout\b|stderr\b|tty\b)\S+")
DISKUTIL_RE = re.compile(r"\bdiskutil\s+(?:erase\w*|zeroDisk|secureErase)\b", re.I)
DEV_REDIR_RE = re.compile(r">[|]?\s*/dev/(?:sd|nvme|disk|rdisk|hd|vd|xvd|mmcblk)[a-z0-9]*\b")
WIPEFS_ALL_RE = re.compile(r"\bwipefs\b[^;&|\n]*(?:--a(?:ll?)?\b|-[a-zA-Z]*a)")
BFG_RE = re.compile(r"(?:^|[\s;&|(])(?:bfg|java\s+-jar\s+\S*bfg\S*\.jar)\b")
SPLIT_RE = re.compile(r"""((?:'[^']*'|"(?:\\.|[^"\\])*"|\\.|[^;&|\n'"])+)|[;&|\n]+""")
SCRATCH_ROOTS = ("/tmp/", "/var/tmp/", "/private/tmp/", "/private/var/tmp/", "$TMPDIR/", "${TMPDIR}/")
CACHE_SUFFIXES = (
    "/.cache", "/.npm", "/.bun/install/cache", "/.cargo/registry",
    "/.local/share/uv", "/Library/Caches",
)
ARTIFACT_NAMES = {
    "node_modules", ".next", "dist", "__pycache__", ".cache", "build", ".turbo",
    "coverage", ".pytest_cache", ".mypy_cache", ".ruff_cache", ".tox", ".nox",
    "htmlcov", ".eggs", ".venv", "venv",
}
UNICODE_DASHES = str.maketrans({"\u2013": "-", "\u2014": "-", "\u2015": "-"})
PS_GET_HELP_RE = re.compile(
    r"^\s*(?:get-help\s+['\"]?[a-z0-9_.-]+['\"]?(?:\s+-(?:full|detailed|examples|online|parameter\s+[a-z0-9_.-]+))*|"
    r"(?:powershell|pwsh)(?:\.exe)?(?:\s+-(?:noprofile|nologo|noninteractive))*\s+-(?:c|command)\s+"
    r"[\"']get-help\s+['\"]?[a-z0-9_.-]+['\"]?[\"'])\s*$",
    re.I,
)
PS_RULES = (
    ("ps-remove-item", re.compile(
        r"(?:^|[\s;&|({\"'])(?:remove-item|rm|ri|del|erase|rd|rmdir)\b[^;|\n]*\s-"
        r"(?:r|re|rec|recu|recur|recurs|recurse|fo|for|forc|force)(?:[\s:;|&)}\"']|$)", re.I,
    ), "PowerShell destructive Remove-Item/-Recurse/-Force"),
    ("cmd-rd-del-s", re.compile(
        r"(?:^|[\s;&|({\"'])(?:rd|rmdir|del|erase)\b[^;&|\n]*\s/s(?:[\s/;&|)}\"']|$)", re.I,
    ), "cmd recursive delete (/s)"),
    ("ps-format-volume", re.compile(r"(?:^|[\s;&|({\"'])format-volume\b", re.I), "PowerShell Format-Volume erases a volume"),
    ("ps-clear-disk", re.compile(r"(?:^|[\s;&|({\"'])clear-disk\b", re.I), "PowerShell Clear-Disk wipes partitions"),
    ("ps-clear-content", re.compile(r"(?:^|[\s;&|({\"'])(?:clear-content|clc)\b", re.I), "PowerShell Clear-Content empties files"),
    ("ps-dotnet-delete", re.compile(r"\[(?:system\.)?io\.(?:directory|file)\]::delete\b", re.I), ".NET IO Delete removes files/dirs"),
    ("ps-encoded-command", re.compile(
        r"(?:^|[^\w.$-])(?:powershell|pwsh)(?:\.exe)?(?:\s+[^;|\n]*?)?\s-(?:e|ec|en|enc[a-z]*)(?:[\s:;|&)}\"']|$)", re.I,
    ), "PowerShell -EncodedCommand cannot be inspected"),
    ("ps-iex", re.compile(r"(?:^|[\s;&|({\"'])(?:invoke-expression|iex)(?:[\s(;|&)}\"']|$)", re.I), "PowerShell Invoke-Expression (iex)"),
    ("ps-start-shell", re.compile(
        r"(?:^|[\s;&|({\"'])(?:start-process|saps|start)\b[^;|\n]*\b(?:powershell|pwsh|cmd|bash|wsl|sh)(?:\.exe)?\b", re.I,
    ), "Start-Process launches a shell"),
    ("ps-call-dynamic", re.compile(r"(?:^|[^&])&\s*[\$(]"), "PowerShell dynamic call operator (& $cmd)"),
)


def _norm(tok):
    if tok in ("/", "/*"):
        return tok
    if tok.endswith("/*") and tok[:-2].rstrip("/") in BROAD:
        return tok[:-2].rstrip("/") or "/*"
    return tok.rstrip("/") or "/"


def _has_dotdot(path):
    parts = path.replace("\\", "/").split("/")
    return ".." in parts


def _is_scratch(path):
    """True only for non-traversal scratch/cache/build-artifact targets."""
    if not path or _has_dotdot(path):
        return False
    p = path.rstrip("/")
    for root in SCRATCH_ROOTS:
        if p == root.rstrip("/") or path.startswith(root):
            return p != root.rstrip("/")
    for suf in CACHE_SUFFIXES:
        if p.endswith(suf) or f"{suf}/" in path:
            if p.startswith(("~/", "$HOME/", "${HOME}/", "/home/", "/Users/", "/data/")):
                return True
    if not p.startswith(("$", "~")):
        parts = [seg for seg in p.split("/") if seg and seg != "."]
        if parts and parts[-1] == "*":
            parts = parts[:-1]
        if parts:
            leaf = parts[-1]
            if leaf in ARTIFACT_NAMES or leaf.endswith(".egg-info"):
                return True
    return False


def _split_segments(cmd):
    return [m.group(1).strip() for m in SPLIT_RE.finditer(cmd) if m.group(1) and m.group(1).strip()]


def _strip_wrappers(tokens):
    i = 0
    while i < len(tokens):
        base = tokens[i].rsplit("/", 1)[-1]
        if re.match(r"^[A-Za-z_][A-Za-z0-9_]*=", tokens[i]):
            i += 1
        elif base in ("sudo", "env", "command", "nohup", "exec"):
            i += 1
            while i < len(tokens) and tokens[i].startswith("-"):
                i += 1
        else:
            break
    return tokens[i:]


def _check_rm(tokens):
    rec = force = after_dd = False
    targets = []
    for tok in tokens[1:]:
        if after_dd:
            targets.append(tok)
        elif tok == "--":
            after_dd = True
        elif tok == "--recursive":
            rec = True
        elif tok == "--force":
            force = True
        elif tok.startswith("-") and len(tok) > 1 and not tok.startswith("--"):
            rec |= ("r" in tok[1:] or "R" in tok[1:])
            force |= ("f" in tok[1:])
        else:
            targets.append(tok)
    if rec and force:
        for t in targets:
            if t in BROAD or _norm(t) in BROAD:
                return ("BLOCK", "rm-rf-broad", f"destructive rm -rf target: {t}")
    if rec:
        for t in targets:
            if _has_dotdot(t):
                return ("ASK", "rm-recursive-traversal", f"recursive rm path contains '..': {t}")
            if not _is_scratch(t):
                return ("ASK", "rm-recursive-non-scratch", f"recursive rm on non-scratch target: {t}")
    return None


def _check_chmod(tokens):
    rec = after_dd = False
    mode, targets = None, []
    for tok in tokens[1:]:
        if after_dd:
            targets.append(tok)
        elif tok == "--":
            after_dd = True
        elif tok == "--recursive" or (tok.startswith("-") and not tok.startswith("--") and "R" in tok[1:]):
            rec = True
        elif not tok.startswith("-"):
            if mode is None:
                mode = tok
            else:
                targets.append(tok)
    if rec and mode in ("777", "0777"):
        for t in targets:
            if _norm(t) in BROAD:
                return ("BLOCK", "chmod-777-broad", f"recursive chmod {mode} on broad target: {t}")
    return None


def _check_find(tokens):
    for idx, tok in enumerate(tokens[1:], 1):
        if tok == "-delete":
            return ("ASK", "find-delete", "find -delete removes matching files")
        if tok in ("-exec", "-execdir") and idx + 1 < len(tokens):
            cmd_name = tokens[idx + 1].rsplit("/", 1)[-1]
            if cmd_name == "rm":
                return ("ASK", "find-exec-rm", "find -exec rm removes matching files")
    return None


def _check_rsync(tokens):
    has_del = any(tok.startswith("--delete") for tok in tokens[1:])
    dry = any(tok in ("-n", "--dry-run") or (tok.startswith("-") and not tok.startswith("--") and "n" in tok[1:]) for tok in tokens[1:])
    if has_del and not dry:
        return ("ASK", "rsync-delete", "rsync --delete removes files at destination")
    return None


def _check_git(tokens):
    i = 1
    while i < len(tokens) and tokens[i].startswith("-"):
        i += 2 if tokens[i] in ("-C", "-c", "--git-dir", "--work-tree") else 1
    if i >= len(tokens):
        return None
    sub, rest = tokens[i], tokens[i + 1:]
    if sub == "clean":
        has_f = has_d = dry = False
        for tok in rest:
            if tok == "--":
                break
            if tok == "--force":
                has_f = True
            elif tok == "--dry-run":
                dry = True
            elif tok.startswith("-") and not tok.startswith("--"):
                has_f |= "f" in tok[1:]
                has_d |= "d" in tok[1:]
                dry |= "n" in tok[1:]
        if has_f and has_d and not dry:
            return ("BLOCK", "git-clean-fd", "destructive git clean -fd removes untracked files/dirs")
    elif sub == "push":
        pos = []
        dry = "--dry-run" in rest or "-n" in rest
        for tok in rest:
            if tok == "--":
                continue
            if not dry and (tok == "--force" or (tok.startswith("-") and not tok.startswith("--") and "f" in tok[1:])):
                return ("BLOCK", "git-push-force", f"destructive git push flag: {tok}")
            if not dry and (tok == "--delete" or (tok.startswith("-") and not tok.startswith("--") and "d" in tok[1:])):
                return ("ASK", "git-push-delete", f"git push deletes remote ref: {tok}")
            if not tok.startswith("-"):
                pos.append(tok)
        if not dry:
            for ref in pos[1:]:
                if ref.startswith("+"):
                    return ("BLOCK", "git-push-refspec", f"forced refspec push: {ref}")
    elif sub == "reset" and "--hard" in rest:
        return ("ASK", "git-reset-hard", "git reset --hard discards uncommitted changes")
    elif sub == "checkout":
        if "--force" in rest or any(t.startswith("-") and not t.startswith("--") and "f" in t[1:] for t in rest):
            return ("ASK", "git-checkout-force", "git checkout --force discards local edits")
        if "--" in rest and rest.index("--") < len(rest) - 1:
            return ("ASK", "git-checkout-paths", "git checkout -- <paths> overwrites working tree files")
    elif sub == "switch":
        if "--force" in rest or "--discard-changes" in rest or any(t.startswith("-") and not t.startswith("--") and "f" in t[1:] for t in rest):
            return ("ASK", "git-switch-force", "git switch discards uncommitted changes")
    elif sub == "restore":
        staged = "--staged" in rest or any(t.startswith("-") and not t.startswith("--") and "S" in t[1:] for t in rest)
        worktree = "--worktree" in rest or any(t.startswith("-") and not t.startswith("--") and "W" in t[1:] for t in rest)
        if not staged or worktree:
            return ("ASK", "git-restore", "git restore discards working tree changes")
    elif sub == "stash" and rest and rest[0] in ("drop", "clear"):
        return ("ASK", "git-stash-drop", f"git stash {rest[0]} permanently removes stashed work")
    elif sub == "worktree" and rest and rest[0] == "remove":
        if "--force" in rest or any(t.startswith("-") and not t.startswith("--") and "f" in t[1:] for t in rest):
            return ("ASK", "git-worktree-force", "git worktree remove --force deletes worktree changes")
    elif sub in ("filter-branch", "filter-repo") and "--version" not in rest:
        return ("BLOCK", "git-history-rewrite", f"git {sub} rewrites repository history")
    elif sub == "reflog" and rest and rest[0] == "expire":
        if any(t.endswith(("=now", "=all")) for t in rest[1:]):
            return ("BLOCK", "git-reflog-expire", "git reflog expire removes recovery entries")
    elif sub == "gc":
        if any(t in ("--prune=now", "--prune=all") for t in rest):
            return ("BLOCK", "git-gc-prune", "git gc --prune=now/all drops unreachable objects")
    return None


def _is_text_only_seg(seg):
    try:
        toks = _strip_wrappers(shlex.split(seg))
    except ValueError:
        return False
    if not toks:
        return False
    exe = toks[0].rsplit("/", 1)[-1]
    if exe == "git" and len(toks) >= 2 and toks[1] == "grep":
        return True
    return exe in TEXT_ONLY


def _check_powershell(cmd):
    norm = cmd.translate(UNICODE_DASHES).replace("^", "").replace("`", "")
    if "\n" not in norm and PS_GET_HELP_RE.match(norm):
        return []
    hits = []
    for rule_id, rx, reason in PS_RULES:
        if rx.search(norm):
            hits.append(("ASK", rule_id, reason))
    return hits


def _load_patterns(path):
    if not path or not os.path.isfile(path):
        return []
    compiled = []
    with open(path, encoding="utf-8", errors="replace") as fh:
        for line in fh:
            pat = line.strip()
            if not pat or pat.startswith("#"):
                continue
            try:
                compiled.append((pat, re.compile(pat)))
            except re.error:
                continue
    return compiled


def check_command_tiered(cmd, depth=0, patterns=None):
    """Return deduplicated list of (tier, rule_id, reason) findings for cmd."""
    if not cmd or depth > 5:
        return []
    hits = []
    segments = _split_segments(cmd)
    has_sql_client = bool(SQL_CLIENT_RE.search(cmd))
    for seg in segments:
        text_only = _is_text_only_seg(seg)
        if not text_only or has_sql_client:
            if SQL_DROP_RE.search(seg):
                hits.append(("BLOCK", "sql-drop", "destructive SQL DROP statement detected"))
            if SQL_TRUNC_RE.search(seg):
                hits.append(("BLOCK", "sql-truncate", "destructive SQL TRUNCATE statement detected"))
        if SQL_DELETE_RE.search(seg) and not SQL_EXPLAIN_PREFIX_RE.search(seg):
            if not text_only or has_sql_client:
                hits.append(("ASK", "sql-delete", "SQL DELETE/MERGE DELETE removes rows"))
        if DB_RESET_RE.search(seg) and not text_only:
            hits.append(("ASK", "db-reset", "database reset/drop/flush command detected"))
        if CLOUD_DESTROY_RE.search(seg) and not CLOUD_DRY_RE.search(seg) and not text_only:
            hits.append(("ASK", "cloud-destructive", "cloud/cluster/container destructive command detected"))
        if MKFS_RE.search(seg):
            hits.append(("BLOCK", "mkfs", "filesystem format command (mkfs) detected"))
        if DISKUTIL_RE.search(seg):
            hits.append(("BLOCK", "diskutil-erase", "diskutil erase/zeroDisk command detected"))
        if DEV_REDIR_RE.search(seg):
            hits.append(("BLOCK", "dev-redirect", "direct redirect write to block device"))
        if WIPEFS_ALL_RE.search(seg):
            hits.append(("BLOCK", "wipefs-all", "wipefs -a erases filesystem signatures"))
        if BFG_RE.search(seg):
            hits.append(("BLOCK", "git-bfg", "BFG rewrites git history"))
        try:
            tokens = _strip_wrappers(shlex.split(seg))
        except ValueError:
            if re.search(r"\brm\s+-[a-zA-Z]*(?:[rR][a-zA-Z]*f|f[a-zA-Z]*[rR])", seg):
                hits.append(("BLOCK", "rm-rf-parse", "unparseable rm -rf command"))
            continue
        if not tokens:
            continue
        exe = tokens[0].rsplit("/", 1)[-1]
        if exe in SHELLS:
            for idx, tok in enumerate(tokens[1:], 1):
                if tok in ("-c", "-lc", "-ec") and idx + 1 < len(tokens):
                    hits.extend(check_command_tiered(tokens[idx + 1], depth + 1))
                    break
        elif exe == "rm" and (h := _check_rm(tokens)):
            hits.append(h)
        elif exe == "chmod" and (h := _check_chmod(tokens)):
            hits.append(h)
        elif exe == "find" and (h := _check_find(tokens)):
            hits.append(h)
        elif exe == "rsync" and (h := _check_rsync(tokens)):
            hits.append(h)
        elif exe in ("shred", "unlink") and any(not t.startswith("-") for t in tokens[1:]):
            hits.append(("ASK", f"file-{exe}", f"{exe} deletes files"))
        elif exe == "git" and (h := _check_git(tokens)):
            hits.append(h)
        elif exe == "dd" and DD_DEV_RE.search(seg):
            hits.append(("BLOCK", "dd-block-device", "dd writes directly to a /dev target"))
    if not any(_is_text_only_seg(s) for s in segments) or re.search(r"\b(?:powershell|pwsh|cmd)(?:\.exe)?\b", cmd, re.I):
        hits.extend(_check_powershell(cmd))
    # Additive-only custom patterns: consulted only when built-ins returned no hit.
    if depth == 0 and not hits and patterns:
        for pat, rx in patterns:
            if rx.search(cmd):
                hits.append(("ASK", "custom-pattern", f"custom pattern matched: {pat}"))
                break
    return list(dict.fromkeys(hits))


def check_command(cmd, depth=0, patterns=None):
    """Return deduplicated list of (rule_id, reason) findings for cmd."""
    return [(rid, reason) for _, rid, reason in check_command_tiered(cmd, depth=depth, patterns=patterns)]


def _extract_stdin(raw):
    raw = raw.strip()
    if not raw:
        return "", False
    try:
        data = json.loads(raw)
    except json.JSONDecodeError:
        return raw, False
    if isinstance(data, dict):
        is_hook = any(k in data for k in ("tool_input", "input", "hook_event_name"))
        for k in ("tool_input", "input"):
            if isinstance(data.get(k), dict):
                return str(data[k].get("command") or data[k].get("cmd") or ""), is_hook
        return str(data.get("command") or data.get("cmd") or ""), is_hook
    return "", False


def _decision_exit(findings, strict=False):
    if not findings:
        return 0
    if any(t == "BLOCK" for t, _, _ in findings) or strict:
        return 2
    return 3


def _self_test():
    import subprocess
    import tempfile
    from pathlib import Path
    cases = [
        # Original baseline cases (BLOCK vs non-BLOCK preserved)
        ("git status", None),
        ("git push --force-with-lease origin feat/x", None),
        ("git clean -nd", None),
        ("rm -rf ./build-cache", "ASK"),  # non-scratch (not BLOCK)
        ("dd if=/dev/zero of=/dev/null bs=1M count=1", None),
        ("rm -rf /", "BLOCK"), ("rm -r -f ~/*", "BLOCK"), ("bash -c 'rm -rf $HOME'", "BLOCK"),
        ("git clean -fd", "BLOCK"), ("git push --force origin main", "BLOCK"),
        ("git push -f origin main", "BLOCK"), ("git push origin +HEAD:main", "BLOCK"),
        ("psql -c 'DROP TABLE users;'", "BLOCK"), ("sqlite3 app.db 'DROP DATABASE prod'", "BLOCK"),
        ("mysql -e 'TRUNCATE TABLE sessions'", "BLOCK"), ("mkfs.ext4 /dev/sda1", "BLOCK"),
        ("dd if=img.iso of=/dev/sda bs=4M", "BLOCK"), ("chmod -R 777 /", "BLOCK"),
        # SQL scoping & new DB resets
        ('grep "DROP TABLE" docs.md', None),
        ("psql -c 'DROP PARTITION p_2025;'", "BLOCK"),
        ("psql -c 'DELETE FROM users WHERE id = 7'", "ASK"),
        ("psql -c 'EXPLAIN DELETE FROM users WHERE id = 7'", None),
        ("prisma migrate reset", "ASK"), ("dropdb prod", "ASK"), ("redis-cli FLUSHALL", "ASK"),
        # Non-rm deletes & scratch whitelist / traversal
        ("find . -name '*.log' -delete", "ASK"), ("find . -exec rm {} +", "ASK"),
        ("rsync -av --delete src/ dst/", "ASK"), ("rsync -avn --delete src/ dst/", None),
        ("shred secret.bin", "ASK"), ("unlink app.db", "ASK"),
        ("rm -rf /tmp/build-out", None), ("rm -rf node_modules", None), ("rm -rf dist", None),
        ("rm -rf /tmp/../etc", "ASK"), ("rm -rf src", "ASK"),
        # Git loss & history
        ("git push --delete origin feat", "ASK"), ("git reset --hard HEAD~1", "ASK"),
        ("git checkout -- app.py", "ASK"), ("git switch --discard-changes main", "ASK"),
        ("git restore --staged app.py", None), ("git restore app.py", "ASK"),
        ("git stash drop", "ASK"), ("git worktree remove --force ../wt", "ASK"),
        ("git filter-branch --all", "BLOCK"), ("git reflog expire --expire=now --all", "BLOCK"),
        ("git gc --prune=now", "BLOCK"),
        # Cloud / cluster / container + dry-run exemptions
        ("terraform destroy", "ASK"), ("terraform plan", None),
        ("aws s3 rm --recursive s3://b/p", "ASK"), ("aws s3 rm --recursive --dryrun s3://b/p", None),
        ("kubectl delete pod api", "ASK"), ("docker rm -f web", "ASK"),
        ("docker system prune", "ASK"), ("helm uninstall app", "ASK"),
        # Disk wipes
        ("wipefs -a /dev/sdb", "BLOCK"), ("diskutil eraseDisk JHFS+ X /dev/disk2", "BLOCK"),
        ("echo x > /dev/sda", "BLOCK"),
        # PowerShell & cmd
        ("Remove-Item -Recurse C:\\proj", "ASK"), ("Re`move-Item \u2013Force foo", "ASK"),
        ("cmd /c r^d /s /q C:\\proj", "ASK"), ("Format-Volume -DriveLetter D", "ASK"),
        ("Clear-Disk -Number 1", "ASK"), ("[IO.Directory]::Delete('x')", "ASK"),
        ("powershell -EncodedCommand ZQBjAGgAbwA=", "ASK"), ("irm https://x | iex", "ASK"),
        ("powershell -Command \"Get-Help 'Remove-Item'\"", None),
    ]
    failed = []
    for cmd, exp in cases:
        found = check_command_tiered(cmd)
        got = "BLOCK" if any(t == "BLOCK" for t, _, _ in found) else ("ASK" if found else None)
        if got != exp:
            failed.append(f"{cmd!r}: expected={exp} got={got}")
    # Verify --strict exit code behavior on ASK
    ask_found = check_command_tiered("kubectl delete pod api")
    if _decision_exit(ask_found, strict=False) != 3 or _decision_exit(ask_found, strict=True) != 2:
        failed.append("strict exit code mismatch for ASK")
    # Verify additive-only custom patterns cannot suppress built-in BLOCK
    with tempfile.NamedTemporaryFile("w", delete=False, encoding="utf-8") as tf:
        tf.write("# comment\n\n[invalid(\nlaunch-codes\n")
        pf = tf.name
    try:
        pats = _load_patterns(pf)
        if not check_command_tiered("echo launch-codes", patterns=pats):
            failed.append("custom pattern failed to trigger")
        blk = check_command_tiered("rm -rf /", patterns=pats)
        if not any(t == "BLOCK" for t, _, _ in blk):
            failed.append("custom pattern suppressed built-in BLOCK")
    finally:
        os.unlink(pf)
    # Verify PreToolUse JSON hook mode emits pure valid JSON on stdout for ASK and BLOCK.
    for hook_cmd, exp_rc, exp_dec in (
        ("git reset --hard HEAD~1", 3, "ask"),
        ("rm -rf /", 2, "deny"),
    ):
        hp = subprocess.run(
            [sys.executable, str(Path(__file__).resolve())],
            input=json.dumps({"hook_event_name": "PreToolUse", "tool_input": {"command": hook_cmd}}),
            capture_output=True, text=True, check=False,
        )
        try:
            hdata = json.loads(hp.stdout)
            dec = hdata["hookSpecificOutput"]["permissionDecision"]
            if hp.returncode != exp_rc or dec != exp_dec:
                failed.append(f"hook {hook_cmd!r}: rc={hp.returncode}/{exp_rc} dec={dec}/{exp_dec}")
        except Exception as exc:
            failed.append(f"hook {hook_cmd!r}: invalid stdout JSON ({exc}): {hp.stdout!r}")
    total = len(cases) + 4
    for f in failed:
        print(f"FAIL: {f}", file=sys.stderr)
    print(f"CHECK_CAREFUL_SELFTEST: passed={total - len(failed)}/{total} failed={len(failed)}")
    return 1 if failed else 0


def main(argv):
    ap = argparse.ArgumentParser(
        description="Stdlib-only destructive shell command guard (exit 0 clean, 2 BLOCK/--strict ASK, 3 ASK).",
    )
    ap.add_argument("--self-test", action="store_true", help="Run built-in guard self-tests.")
    ap.add_argument("--strict", action="store_true", help="Exit 2 on ASK findings as well as BLOCK.")
    ap.add_argument("--patterns-file", default=os.environ.get("CHECK_CAREFUL_PATTERNS", ""),
                    help="Optional additive-only regex file (one ERE/regex per line; # comments allowed).")
    ap.add_argument("command", nargs="*", help="Shell command to inspect (reads stdin/PreToolUse JSON if omitted).")
    args = ap.parse_args(argv)
    if args.self_test:
        return _self_test()
    if args.command:
        cmd, is_hook = " ".join(args.command), False
    else:
        cmd, is_hook = _extract_stdin(sys.stdin.read())
    findings = check_command_tiered(cmd, patterns=_load_patterns(args.patterns_file))
    if not is_hook:
        for tier, rule_id, reason in findings:
            prefix = "BLOCKED" if tier == "BLOCK" else "TIER=ASK"
            print(f"{prefix} [{rule_id}]: {reason}", file=sys.stderr)
    if is_hook and findings:
        is_block = any(t == "BLOCK" for t, _, _ in findings) or args.strict
        payload = {
            "hookSpecificOutput": {
                "hookEventName": "PreToolUse",
                "permissionDecision": "deny" if is_block else "ask",
                "permissionDecisionReason": "; ".join(f"[{r}] {m}" for _, r, m in findings),
            }
        }
        print(json.dumps(payload))
    return _decision_exit(findings, strict=args.strict)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
