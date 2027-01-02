#!/bin/sh
''':'
exec python3 "$0" "$@"
'''
"""Run a verification command (shell=False), redact secrets, and bind a git receipt."""
import argparse
import datetime as dt
import errno
import hashlib
import json
import os
import re
import subprocess
import sys
import tempfile
from pathlib import Path

REDACT_RES = [
    (re.compile(r"\bBearer\s+[A-Za-z0-9._~+/=-]+", re.I), "Bearer [REDACTED]"),
    (
        re.compile(
            r"(?i)\b([A-Z0-9_]*(?:API_KEY|TOKEN|SECRET|PASSWORD|PASSWD)[A-Z0-9_]*)(\s*[:=]\s*)"
            r"(?:(\"[^\"]*\")|('[^']*')|([^\s,;\"')\]}]+))"
        ),
        lambda m: f"{m.group(1)}{m.group(2)}" + ('"[REDACTED]"' if m.group(3) else ("'[REDACTED]'" if m.group(4) else "[REDACTED]")),
    ),
    (re.compile(r"\b(?:gh[pousr]_[A-Za-z0-9_]{20,}|sk-[A-Za-z0-9_-]{16,}|AKIA[0-9A-Z]{16})\b"), "[REDACTED]"),
]


def redact(text):
    for pat, repl in REDACT_RES:
        text = pat.sub(repl, text)
    return text


def _write_0600(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    fd = os.open(str(path), os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600)
    with os.fdopen(fd, "w", encoding="utf-8") as fh:
        fh.write(content)
    os.chmod(path, 0o600)


def _git_state(cwd):
    head_r = subprocess.run(["git", "rev-parse", "HEAD"], cwd=cwd, capture_output=True, text=True)
    if head_r.returncode != 0:
        return None, [], {}
    st_r = subprocess.run(["git", "status", "--porcelain", "-uall"], cwd=cwd, capture_output=True, text=True)
    root_r = subprocess.run(["git", "rev-parse", "--show-toplevel"], cwd=cwd, capture_output=True, text=True)
    root = Path(root_r.stdout.strip()) if root_r.returncode == 0 else Path(cwd)
    lines = sorted(ln for ln in st_r.stdout.splitlines() if ln)
    hashes = {}
    for ln in lines:
        rel = ln[3:].split(" -> ")[-1].strip('"')
        p = root / rel
        hashes[rel] = hashlib.sha256(p.read_bytes()).hexdigest() if p.is_file() else "<missing>"
    return head_r.stdout.strip(), lines, hashes


def _verify_receipt(receipt_path, cwd_override):
    p = Path(receipt_path)
    if not p.is_file():
        print(f"RECEIPT_ERROR: missing receipt {p}", file=sys.stderr)
        return 1
    r = json.loads(p.read_text(encoding="utf-8"))
    cwd = cwd_override or r.get("cwd") or "."
    head, lines, hashes = _git_state(cwd)
    changed = {ln[3:].split(" -> ")[-1].strip('"') for ln in set(r.get("status_porcelain", [])) ^ set(lines)}
    old_h = r.get("dirty_hashes", {})
    changed.update(k for k in set(old_h) | set(hashes) if old_h.get(k) != hashes.get(k))
    head_moved = head != r.get("head")
    if head_moved and r.get("head") and head:
        dr = subprocess.run(["git", "diff", "--name-only", r["head"], head], cwd=cwd, capture_output=True, text=True)
        if dr.returncode == 0:
            changed.update(f for f in dr.stdout.splitlines() if f)
    if head_moved or changed:
        detail = ", ".join(sorted(changed)) or f"head {str(r.get('head'))[:7]} -> {str(head)[:7]}"
        print(f"RECEIPT_STALE: {detail}")
        return 1
    if r.get("exit_code", 1) != 0:
        print(f"RECEIPT_FAILED: exit_code={r.get('exit_code')}")
        return 1
    print(f"PASS: receipt fresh head={str(head)[:7]} cmd={' '.join(r.get('command', []))}")
    return 0


def main(argv):
    ap = argparse.ArgumentParser(description="Run a command and emit a git-fingerprinted receipt.")
    ap.add_argument("--verify-receipt", help="Verify freshness of an existing receipt JSON.")
    ap.add_argument("--receipt", help="Explicit output path for receipt JSON.")
    ap.add_argument("--cwd", help="Working directory for run or verify.")
    ap.add_argument("command", nargs=argparse.REMAINDER, help="Command after '--'.")
    args = ap.parse_args(argv)
    if args.verify_receipt:
        return _verify_receipt(args.verify_receipt, args.cwd)
    cmd = args.command[1:] if args.command and args.command[0] == "--" else args.command
    if not cmd:
        ap.error("provide a command after '--' or use --verify-receipt")
    cwd = os.path.abspath(args.cwd or os.getcwd())
    head, lines, hashes = _git_state(cwd)
    try:
        proc = subprocess.run(cmd, cwd=cwd, shell=False, capture_output=True, text=True)
    except OSError as exc:
        code = 127 if exc.errno == errno.ENOENT else 126
        print(f"PROVE_RUN_ERROR: failed to execute {cmd[0]!r}: {exc.strerror or exc}", file=sys.stderr)
        return code
    combined = redact((proc.stdout or "") + (("\n" + proc.stderr) if proc.stderr else ""))
    proof_dir = Path(os.environ.get("TMPDIR") or tempfile.gettempdir()) / "sdlc-proofs"
    proof_dir.mkdir(parents=True, exist_ok=True)
    os.chmod(proof_dir, 0o700)
    stem = f"{dt.datetime.now(dt.timezone.utc).strftime('%Y%m%dT%H%M%SZ')}-{os.getpid()}"
    log_path = proof_dir / f"{stem}.log"
    receipt_path = Path(args.receipt) if args.receipt else (proof_dir / f"{stem}.receipt.json")
    _write_0600(log_path, combined)
    receipt = {
        "version": 1, "command": [redact(c) for c in cmd], "cwd": cwd, "exit_code": proc.returncode,
        "timestamp": stem.split("-")[0], "head": head, "status_porcelain": lines,
        "dirty_hashes": hashes, "log_path": str(log_path),
        "output_sha256": hashlib.sha256(combined.encode("utf-8")).hexdigest(),
    }
    _write_0600(receipt_path, json.dumps(receipt, indent=2) + "\n")
    print(f"PROVE_RUN: exit={proc.returncode} head={str(head)[:7]} log={log_path} receipt={receipt_path}")
    return proc.returncode


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
