#!/bin/sh
''':'
exec python3 "$0" "$@"
'''
"""Branch-scoped handoff baton for multi-harness and worktree workflows."""
import argparse
import datetime
import hashlib
import json
import os
import re
import subprocess
import sys
import tempfile
from pathlib import Path

DEFAULT_STATE_DIR = ".sdlc-state"
SAFE_BRANCH_RE = re.compile(r"[^A-Za-z0-9._-]+")
HEX_SHA_RE = re.compile(r"^[0-9a-fA-F]{7,40}$")
SELF_REVIEW_RE = re.compile(r"\b(self[-_\s]?check|self[-_\s]?review|inline[-_\s]?self|pending|todo|tbd)\b", re.IGNORECASE)
PLACEHOLDER_REVIEW_RE = re.compile(r"(?i)^(self|none|n/a|na|tbd|pending|ok|pass|done)$")
ENV_FAILURE_RE = re.compile(
    r"(?i)("
    r"JAVA_HOME\s+is\s+not\s+set"
    r"|JAVA_HOME\s+is\s+set\s+to\s+an\s+invalid\s+directory"
    r"|command\s+not\s+found"
    r"|is\s+not\s+recognized\s+as\s+an\s+internal\s+or\s+external\s+command"
    r"|Permission\s+denied"
    r"|SDK\s+location\s+not\s+found"
    r"|Could\s+not\s+find\s+or\s+load\s+main\s+class"
    r"|gradlew[^\n]*not\s+found"
    r")"
)
NO_SUCH_FILE_RE = re.compile(r"(?i)No\s+such\s+file\s+or\s+directory")
TEST_OR_COMPILE_MARKER_RE = re.compile(
    r"(?i)(\bAssertionError\b|\bAssert\b|\bFAILED\b|\bFAIL\b|\bERROR\b.*compile|e:\s+file://|compilation\s+failed|tests?\s+failed|expected:)"
)


def _resolve_inside_repo(cwd, raw_path):
    if not raw_path or not str(raw_path).strip():
        return None
    try:
        cwd_res = Path(cwd).resolve()
        rp = Path(str(raw_path))
        cand = rp if rp.is_absolute() else (cwd_res / rp)
        if cand.is_symlink():
            return None
        cand_res = cand.resolve()
        cand_res.relative_to(cwd_res)
        return cand_res
    except (OSError, ValueError):
        return None


def _validate_design_review(cwd, value, agent):
    text = str(value or "").strip()
    if not text:
        return False, "empty --design-review value"
    if SELF_REVIEW_RE.search(text) or PLACEHOLDER_REVIEW_RE.match(text):
        return False, f"self-review/pending phrase rejected in --design-review: {text!r}"
    if text.startswith("fresh:"):
        reviewer = text[len("fresh:"):].strip()
        if not reviewer:
            return False, "--design-review fresh:<reviewer> requires a non-empty reviewer ID"
        if reviewer == str(agent or "").strip():
            return False, f"--design-review reviewer {reviewer!r} must be distinct from --agent {agent!r}"
        return True, None
    looks_like_path = ("/" in text) or text.lower().endswith((".md", ".txt", ".json"))
    resolved = _resolve_inside_repo(cwd, text)
    if resolved is not None and resolved.is_file():
        return True, None
    if looks_like_path:
        return False, f"--design-review file not found inside repo (or is a symlink): {text!r}"
    return False, f"--design-review must be an existing repo file or fresh:<reviewer> distinct from --agent (got: {text!r})"


def _load_prove_run_receipt(cwd, raw_path, require_exists=False):
    try:
        rp = Path(str(raw_path))
        cand = rp if rp.is_absolute() else (Path(cwd) / rp)
        if cand.is_symlink():
            return False, None, "refusing symlink receipt path"
        if not cand.is_file():
            if require_exists:
                return False, None, f"receipt file not found: {raw_path}"
            return True, None, None  # non-existent / external paths handled by next()
        flags = os.O_RDONLY | getattr(os, "O_NOFOLLOW", 0)
        fd = os.open(str(cand), flags)
        with os.fdopen(fd, "r", encoding="utf-8") as fh:
            data = json.load(fh)
    except (OSError, json.JSONDecodeError) as exc:
        return False, None, f"unreadable or invalid JSON ({exc})"
    if not isinstance(data, dict):
        return False, None, "expected JSON object"
    missing = []
    if not (isinstance(data.get("command"), list) and len(data["command"]) > 0):
        missing.append("command (non-empty list)")
    exit_code = data.get("exit_code")
    if not (isinstance(exit_code, int) and not isinstance(exit_code, bool)):
        missing.append("exit_code (int)")
    if "head" not in data or (data["head"] is not None and not isinstance(data["head"], str)):
        missing.append("head (str|null)")
    if not isinstance(data.get("status_porcelain"), list):
        missing.append("status_porcelain (list)")
    if missing:
        return False, None, "missing prove_run.py keys: " + ", ".join(missing)
    return True, data, None


def _validate_prove_run_receipt(cwd, raw_path):
    ok, _data, err = _load_prove_run_receipt(cwd, raw_path, require_exists=False)
    return ok, err


def _is_ignored_state_entry(entry, state_dir=DEFAULT_STATE_DIR):
    norm_entry = str(entry).strip().strip('"').rstrip("/")
    ignore_prefixes = [DEFAULT_STATE_DIR]
    sdir_p = Path(state_dir)
    if not sdir_p.is_absolute():
        norm = sdir_p.as_posix().rstrip("/").lstrip("./")
        if norm and norm not in ignore_prefixes:
            ignore_prefixes.append(norm)
    return any(norm_entry == pref or norm_entry.startswith(pref + "/") for pref in ignore_prefixes)


def _check_receipt_freshness(cwd, data, state_dir=DEFAULT_STATE_DIR):
    rc_cwd = data.get("cwd") or str(cwd)
    head_r = run_git(rc_cwd, ["rev-parse", "HEAD"])
    cur_head = head_r.stdout.strip() if (head_r and head_r.returncode == 0) else None
    if cur_head != data.get("head"):
        return False, f"stale receipt: head moved {str(data.get('head'))[:7]} -> {str(cur_head)[:7]}"
    st_r = run_git(rc_cwd, ["status", "--porcelain", "-uall"])
    root_r = run_git(rc_cwd, ["rev-parse", "--show-toplevel"])
    root = Path(root_r.stdout.strip()) if (root_r and root_r.returncode == 0) else Path(rc_cwd)
    cur_lines = sorted(ln for ln in (st_r.stdout.splitlines() if (st_r and st_r.returncode == 0) else []) if ln)
    cur_hashes = {}
    for ln in cur_lines:
        rel = ln[3:].split(" -> ")[-1].strip('"')
        if _is_ignored_state_entry(rel, state_dir):
            continue
        p = root / rel
        try:
            cur_hashes[rel] = hashlib.sha256(p.read_bytes()).hexdigest() if p.is_file() else "<missing>"
        except OSError:
            cur_hashes[rel] = "<unreadable>"
    rec_lines = {ln for ln in data.get("status_porcelain", []) if not _is_ignored_state_entry(ln[3:].split(" -> ")[-1], state_dir)}
    cur_filtered = {ln for ln in cur_lines if not _is_ignored_state_entry(ln[3:].split(" -> ")[-1], state_dir)}
    changed = {ln[3:].split(" -> ")[-1].strip('"') for ln in rec_lines ^ cur_filtered}
    old_h = {k: v for k, v in (data.get("dirty_hashes") or {}).items() if not _is_ignored_state_entry(k, state_dir)}
    changed.update(k for k in set(old_h) | set(cur_hashes) if old_h.get(k) != cur_hashes.get(k))
    if changed:
        return False, "stale receipt: modified files: " + ", ".join(sorted(changed))
    return True, None


def _validate_protected_diff_receipt(cwd, raw_path, state_dir=DEFAULT_STATE_DIR):
    ok, data, err = _load_prove_run_receipt(cwd, raw_path, require_exists=True)
    if not ok:
        return False, err
    cmd_parts = [str(c) for c in data["command"]]
    if not any("check_protected_diff.py" in part for part in cmd_parts):
        return False, f"receipt command did not run check_protected_diff.py (got: {' '.join(cmd_parts)})"
    if data["exit_code"] != 0:
        return False, f"check_protected_diff.py receipt exit_code={data['exit_code']} (must be 0)"
    fresh_ok, fresh_err = _check_receipt_freshness(cwd, data, state_dir=state_dir)
    if not fresh_ok:
        return False, fresh_err
    log_path_raw = data.get("log_path")
    if log_path_raw:
        lp = Path(str(log_path_raw))
        cand = lp if lp.is_absolute() else (Path(cwd) / lp)
        if cand.is_symlink():
            return False, f"refusing symlink protected-diff log_path: {log_path_raw}"
        if cand.is_file():
            try:
                flags = os.O_RDONLY | getattr(os, "O_NOFOLLOW", 0)
                fd = os.open(str(cand), flags)
                with os.fdopen(fd, "r", encoding="utf-8", errors="ignore") as fh:
                    log_text = fh.read()
            except OSError as exc:
                return False, f"unreadable protected-diff log_path ({exc})"
            if "INSPECTED_FILES: 0" in log_text or "WARN: empty diff" in log_text:
                return (
                    False,
                    "check_protected_diff.py receipt shows an empty diff (0 files inspected); "
                    "re-run with --head (post-commit), --commit <sha>, or --diff <file>",
                )
    return True, None


def _validate_tdd_red_receipt(cwd, raw_path):
    ok, data, err = _load_prove_run_receipt(cwd, raw_path, require_exists=True)
    if not ok:
        return False, None, err
    if data["exit_code"] == 0:
        return False, None, "TDD RED receipt exit_code is 0 (expected non-zero failure)"
    log_path_raw = data.get("log_path")
    if log_path_raw:
        lp = Path(str(log_path_raw))
        cand = lp if lp.is_absolute() else (Path(cwd) / lp)
        if cand.is_symlink():
            return False, None, f"refusing symlink TDD RED log_path: {log_path_raw}"
        if not cand.is_file():
            return False, None, f"TDD RED log_path not found: {log_path_raw}"
        try:
            flags = os.O_RDONLY | getattr(os, "O_NOFOLLOW", 0)
            fd = os.open(str(cand), flags)
            with os.fdopen(fd, "r", encoding="utf-8", errors="ignore") as fh:
                log_text = fh.read()
        except OSError as exc:
            return False, None, f"unreadable TDD RED log_path ({exc})"
        m = ENV_FAILURE_RE.search(log_text)
        if m:
            return False, None, f"TDD RED log shows env/tool-launch failure ({m.group(0)!r}), not a test/compile RED"
        m2 = NO_SUCH_FILE_RE.search(log_text)
        if m2 and not TEST_OR_COMPILE_MARKER_RE.search(log_text):
            return False, None, f"TDD RED log shows env/tool-launch failure ({m2.group(0)!r}) before tests/compiler ran"
    return True, data["exit_code"], None


def now_utc():
    return datetime.datetime.now(datetime.timezone.utc)


def iso_utc(dt):
    return dt.isoformat(timespec="seconds")


def parse_iso(val):
    if not val:
        return None
    try:
        dt = datetime.datetime.fromisoformat(str(val))
        if dt.tzinfo is None:
            dt = dt.replace(tzinfo=datetime.timezone.utc)
        return dt
    except ValueError:
        return None


def run_git(cwd, args):
    try:
        return subprocess.run(
            ["git", "-C", str(cwd), *args],
            capture_output=True, text=True, check=False,
        )
    except FileNotFoundError:
        return None


def sanitize_branch(name):
    cleaned = SAFE_BRANCH_RE.sub("-", name.strip()).strip(".-")
    return cleaned or "branch"


def detect_git_state(cwd, state_dir=DEFAULT_STATE_DIR):
    res = run_git(cwd, ["rev-parse", "--abbrev-ref", "HEAD"])
    if res is None or res.returncode != 0:
        return "no-git", False, None
    branch = res.stdout.strip()
    dirty_res = run_git(cwd, ["status", "--porcelain"])
    # Ignore the baton state directory itself so an untracked baton doesn't block handoffs.
    ignore_prefixes = [DEFAULT_STATE_DIR]
    sdir_p = Path(state_dir)
    if not sdir_p.is_absolute():
        norm = sdir_p.as_posix().rstrip("/").lstrip("./")
        if norm and norm not in ignore_prefixes:
            ignore_prefixes.append(norm)
    dirty = False
    if dirty_res and dirty_res.returncode == 0:
        for line in dirty_res.stdout.splitlines():
            if len(line) < 4:
                continue
            entry = line[3:].strip().strip('"').rstrip("/")
            if any(entry == pref or entry.startswith(pref + "/") for pref in ignore_prefixes):
                continue
            dirty = True
            break
    if branch == "HEAD":
        sha_res = run_git(cwd, ["rev-parse", "--short", "HEAD"])
        sha = sha_res.stdout.strip() if (sha_res and sha_res.returncode == 0) else "unknown"
        if not HEX_SHA_RE.match(sha):
            sha = sanitize_branch(sha)
        return f"detached-{sha}", dirty, f"HEAD@{sha}"
    return sanitize_branch(branch), dirty, branch


def assert_no_symlink_chain(base, rel):
    cur = Path(base)
    if cur.is_symlink():
        raise RuntimeError(f"refusing symlink state directory: {cur}")
    for seg in Path(rel).parts:
        cur = cur / seg
        if cur.is_symlink():
            raise RuntimeError(f"refusing symlink baton path: {cur}")


def state_path_for(cwd, state_dir, branch_key):
    sdir = Path(state_dir)
    if not sdir.is_absolute():
        sdir = Path(cwd) / sdir
    return sdir, sdir / f"{branch_key}.json"


def read_baton(sdir, path):
    assert_no_symlink_chain(sdir, path.name)
    if not path.exists():
        return None
    flags = os.O_RDONLY | getattr(os, "O_NOFOLLOW", 0)
    fd = os.open(str(path), flags)
    with os.fdopen(fd, "r", encoding="utf-8") as fh:
        return json.load(fh)


def atomic_write_json(sdir, path, data):
    assert_no_symlink_chain(sdir, path.name)
    sdir.mkdir(parents=True, exist_ok=True)
    assert_no_symlink_chain(sdir, path.name)
    payload = (json.dumps(data, indent=2) + "\n").encode("utf-8")
    tmp_name = f".{path.name}.tmp-{os.getpid()}-{os.urandom(4).hex()}"
    tmp_path = sdir / tmp_name
    flags = os.O_WRONLY | os.O_CREAT | os.O_EXCL | getattr(os, "O_NOFOLLOW", 0)
    fd = os.open(str(tmp_path), flags, 0o600)
    try:
        with os.fdopen(fd, "wb") as fh:
            fh.write(payload)
            fh.flush()
            os.fsync(fh.fileno())
        assert_no_symlink_chain(sdir, path.name)
        os.replace(str(tmp_path), str(path))
    except Exception:
        try:
            tmp_path.unlink(missing_ok=True)
        except OSError:
            pass
        raise


def claim_status(baton, now):
    if not baton or not baton.get("holder"):
        return False, None, None
    claimed = parse_iso(baton.get("claimed_at"))
    expires = parse_iso(baton.get("expires_at"))
    age_s = int((now - claimed).total_seconds()) if claimed else None
    active = bool(expires is None or expires > now)
    return active, age_s, (int((expires - now).total_seconds()) if expires else None)


def emit(data, json_out, lines):
    if json_out:
        print(json.dumps(data, indent=2))
    else:
        for line in lines:
            print(line)


PHASE_SLOTS = ("0", "1", "2", "3", "3b", "4", "5", "6", "7", "8", "9")
TRACKED_PHASES = PHASE_SLOTS + ("fb",)
FAST_SKIP_SLOTS = frozenset({"0", "2", "3", "3b", "4", "9"})
PRE_BUILD_PHASES = frozenset({"0", "1", "2", "3", "3b", "4"})
BUILD_AND_LATER_PHASES = frozenset({"5", "6", "7", "8", "9"})


def _normalize_phase_list(val):
    if not isinstance(val, list):
        return []
    out = []
    for item in val:
        s = str(item)
        if s in TRACKED_PHASES and s not in out:
            out.append(s)
    return out


def _normalize_skipped_map(val):
    if not isinstance(val, dict):
        return {}
    out = {}
    for k, v in val.items():
        ks = str(k)
        if ks in PHASE_SLOTS:
            out[ks] = str(v)
    return out


def _normalize_evidence(val):
    ev = dict(val) if isinstance(val, dict) else {}
    skills = ev.get("skills_loaded")
    if isinstance(skills, list):
        dedup = []
        for s in skills:
            st = str(s).strip()
            if st and st not in dedup:
                dedup.append(st)
        ev["skills_loaded"] = dedup
    else:
        ev["skills_loaded"] = []
    return ev


def _check_tdd_evidence(evidence):
    red_exit = evidence.get("tdd_red_exit")
    green_exit = evidence.get("tdd_green_exit")
    red_ok = isinstance(red_exit, int) and not isinstance(red_exit, bool) and red_exit != 0
    green_ok = isinstance(green_exit, int) and not isinstance(green_exit, bool) and green_exit == 0
    return (red_ok and green_ok) or bool((evidence.get("skip_tdd_reason") or "").strip())


def cmd_claim(args, cwd):
    branch_key, dirty, raw_branch = detect_git_state(cwd, args.state_dir)
    sdir, bpath = state_path_for(cwd, args.state_dir, branch_key)
    now = now_utc()
    try:
        baton = read_baton(sdir, bpath) or {}
    except (RuntimeError, OSError, json.JSONDecodeError) as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        return 1

    active, age_s, _ = claim_status(baton, now)
    holder = baton.get("holder")
    if active and holder != args.agent and not args.force:
        msg = f"REFUSED: branch {branch_key} is claimed by {holder} (age={age_s}s); pass --force to override"
        emit({"ok": False, "error": msg, "branch": branch_key, "holder": holder}, args.json, [msg])
        return 3
    if dirty and not args.force:
        msg = f"REFUSED: working tree is dirty on {branch_key}; commit/stash or pass --force"
        emit({"ok": False, "error": msg, "branch": branch_key, "dirty": True}, args.json, [msg])
        return 3

    old_task = str(baton.get("task") or "").strip()
    new_task = args.task.strip() if args.task is not None else old_task
    task_changed = bool(args.task is not None and old_task and new_task and new_task != old_task)
    if task_changed:
        print(f"INFO: task changed {old_task} -> {new_task}; reset phase checkmarks", file=sys.stderr)
        evidence = _normalize_evidence({})
        completed_phases = []
        skipped_phases = {}
        retry_round = 0
        last_receipt = None
        fresh_review_required = False
        next_command = None
        note = None
    else:
        evidence = _normalize_evidence(baton.get("evidence"))
        completed_phases = _normalize_phase_list(baton.get("completed_phases"))
        skipped_phases = _normalize_skipped_map(baton.get("skipped_phases"))
        retry_round = int(baton.get("retry_round") or 0)
        last_receipt = baton.get("last_receipt")
        fresh_review_required = bool(baton.get("fresh_review_required", False))
        next_command = baton.get("next_command")
        note = baton.get("note")

    ttl = max(1, int(args.ttl_minutes))
    expires = now + datetime.timedelta(minutes=ttl)
    updated = {
        "schema_version": 2,
        "branch": branch_key,
        "git_branch": raw_branch,
        "holder": args.agent,
        "claimed_at": iso_utc(now),
        "expires_at": iso_utc(expires),
        "ttl_minutes": ttl,
        "active_phase": str(args.phase) if args.phase is not None else (str(baton.get("active_phase")) if baton.get("active_phase") is not None else None),
        "track": args.track if args.track is not None else baton.get("track"),
        "task": args.task if args.task is not None else baton.get("task"),
        "retry_round": retry_round,
        "last_receipt": last_receipt,
        "fresh_review_required": fresh_review_required,
        "next_command": next_command,
        "note": note,
        "completed_phases": completed_phases,
        "skipped_phases": skipped_phases,
        "evidence": evidence,
        "updated_at": iso_utc(now),
    }
    try:
        atomic_write_json(sdir, bpath, updated)
    except (RuntimeError, OSError) as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        return 1

    emit(
        {"ok": True, "action": "claim", "state_file": str(bpath), "baton": updated},
        args.json,
        [
            f"HANDOFF_CLAIM: branch={branch_key} holder={args.agent} "
            f"phase={updated['active_phase']} track={updated['track']} "
            f"retry_round={updated['retry_round']} ttl={ttl}m file={bpath}"
        ],
    )
    return 0


def cmd_release(args, cwd):
    branch_key, dirty, raw_branch = detect_git_state(cwd, args.state_dir)
    sdir, bpath = state_path_for(cwd, args.state_dir, branch_key)
    now = now_utc()
    try:
        baton = read_baton(sdir, bpath) or {}
    except (RuntimeError, OSError, json.JSONDecodeError) as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        return 1

    active, age_s, _ = claim_status(baton, now)
    holder = baton.get("holder")
    foreign_active = bool(active and holder and holder != args.agent)
    if foreign_active and not args.force:
        msg = f"REFUSED: branch {branch_key} is claimed by {holder} (age={age_s}s); pass --force to release"
        emit({"ok": False, "error": msg, "branch": branch_key, "holder": holder}, args.json, [msg])
        return 3
    if args.force and not foreign_active:
        print(f"WARN: --force passed on release with no foreign active holder (holder={holder or 'none'})", file=sys.stderr)

    skip_list = list(args.skip or [])
    complete_list = list(args.complete or [])
    skip_reason = (args.skip_reason or "").strip()
    skip_gate_reason = (args.skip_gate_reason or "").strip()
    if skip_list and not skip_reason:
        msg = "REFUSED: --skip requires --skip-reason <text>"
        emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
        return 3
    if args.force_skip_gate and not (skip_reason or skip_gate_reason):
        msg = "REFUSED: --force-skip-gate requires --skip-reason <text>"
        emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
        return 3

    prev_phase = str(baton.get("active_phase")) if baton.get("active_phase") is not None else None
    target_phase = str(args.phase) if args.phase is not None else prev_phase
    track = args.track if args.track is not None else (baton.get("track") or "full")
    if track not in ("fast", "full"):
        track = "full"
    override_reason = skip_reason or skip_gate_reason

    # One-phase-per-release rule on full track.
    if track == "full" and len(complete_list) > 1 and not args.force_skip_gate:
        msg = (
            f"REFUSED: one-phase-per-release rule on full track; passed {len(complete_list)} "
            f"--complete phases ({', '.join(str(p) for p in complete_list)}). "
            "Pass at most 1 --complete per release or use --force-skip-gate --skip-reason."
        )
        emit({"ok": False, "error": msg, "branch": branch_key, "complete": complete_list}, args.json, [msg])
        return 3

    # Validate --design-review, --spec, --plan, --merge-evidence, and --receipt when provided.
    if args.design_review is not None:
        dr_ok, dr_err = _validate_design_review(cwd, args.design_review, args.agent)
        if not dr_ok:
            msg = f"REFUSED: {dr_err}"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3
    if args.spec is not None:
        spec_p = _resolve_inside_repo(cwd, args.spec)
        if spec_p is None or not spec_p.is_file():
            msg = f"REFUSED: --spec file not found inside repo: {args.spec}"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3
    if args.plan is not None:
        plan_p = _resolve_inside_repo(cwd, args.plan)
        if plan_p is None or not plan_p.is_file():
            msg = f"REFUSED: --plan file not found inside repo: {args.plan}"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3
    if args.merge_evidence is not None:
        me_p = _resolve_inside_repo(cwd, args.merge_evidence)
        if me_p is None or not me_p.is_file():
            msg = f"REFUSED: --merge-evidence file not found inside repo: {args.merge_evidence}"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3
    if args.receipt is not None:
        rc_ok, rc_err = _validate_prove_run_receipt(cwd, args.receipt)
        if not rc_ok:
            msg = f"REFUSED: receipt {args.receipt} is not a valid prove_run.py receipt: {rc_err}"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3
    if args.protected_diff == "PASS" and not args.force_skip_gate:
        if not args.protected_diff_receipt:
            msg = "REFUSED: --protected-diff PASS requires --protected-diff-receipt <path> (or --force-skip-gate --skip-reason)"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3
        pd_ok, pd_err = _validate_protected_diff_receipt(cwd, args.protected_diff_receipt, state_dir=args.state_dir)
        if not pd_ok:
            msg = f"REFUSED: invalid --protected-diff-receipt {args.protected_diff_receipt}: {pd_err}"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3
    elif args.protected_diff_receipt is not None:
        pd_ok, pd_err = _validate_protected_diff_receipt(cwd, args.protected_diff_receipt, state_dir=args.state_dir)
        if not pd_ok:
            msg = f"REFUSED: invalid --protected-diff-receipt {args.protected_diff_receipt}: {pd_err}"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3
    tdd_red_receipt_exit = None
    if args.tdd_red_receipt is not None:
        tr_ok, tr_exit, tr_err = _validate_tdd_red_receipt(cwd, args.tdd_red_receipt)
        if not tr_ok:
            msg = f"REFUSED: invalid --tdd-red-receipt {args.tdd_red_receipt}: {tr_err}"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3
        tdd_red_receipt_exit = tr_exit
        if args.tdd_red_exit is not None and int(args.tdd_red_exit) != tr_exit:
            msg = f"REFUSED: --tdd-red-exit ({args.tdd_red_exit}) does not match receipt exit_code ({tr_exit})"
            emit({"ok": False, "error": msg, "branch": branch_key}, args.json, [msg])
            return 3

    completed_phases = _normalize_phase_list(baton.get("completed_phases"))
    for p in complete_list:
        ps = str(p)
        if ps in TRACKED_PHASES and ps not in completed_phases:
            completed_phases.append(ps)

    skipped_phases = _normalize_skipped_map(baton.get("skipped_phases"))
    for p in skip_list:
        ps = str(p)
        if ps in TRACKED_PHASES:
            skipped_phases[ps] = skip_reason

    evidence = _normalize_evidence(baton.get("evidence"))
    if args.spec is not None:
        evidence["spec_path"] = args.spec
    if args.design_review is not None:
        evidence["design_review"] = args.design_review
    if args.plan is not None:
        evidence["plan_path"] = args.plan
    if args.tdd_red is not None:
        evidence["tdd_red_cmd"] = args.tdd_red
    if args.tdd_red_receipt is not None:
        evidence["tdd_red_receipt"] = args.tdd_red_receipt
    if args.tdd_red_exit is not None:
        evidence["tdd_red_exit"] = int(args.tdd_red_exit)
    elif tdd_red_receipt_exit is not None:
        evidence["tdd_red_exit"] = int(tdd_red_receipt_exit)
    if args.tdd_green is not None:
        evidence["tdd_green_cmd"] = args.tdd_green
    if args.tdd_green_exit is not None:
        evidence["tdd_green_exit"] = int(args.tdd_green_exit)
    if args.receipt is not None:
        evidence["qa_receipt"] = args.receipt
    if args.protected_diff is not None:
        evidence["protected_diff_verdict"] = args.protected_diff
    if args.protected_diff_receipt is not None:
        evidence["protected_diff_receipt"] = args.protected_diff_receipt
    if args.merge_evidence is not None:
        evidence["merge_evidence_path"] = args.merge_evidence
    if args.skip_tdd_reason is not None:
        evidence["skip_tdd_reason"] = args.skip_tdd_reason.strip()
    if skip_gate_reason:
        evidence["skip_gate_reason"] = skip_gate_reason
    for sk in (args.skill_loaded or []):
        sks = str(sk).strip()
        if sks and sks not in evidence["skills_loaded"]:
            evidence["skills_loaded"].append(sks)

    # Transition & gate checks (when moving to a phase).
    if args.phase is not None and target_phase != prev_phase:
        missing_all = []
        # 1. Full track: require 3, 3b, 4 before advancing to Phase 5+ from pre-build.
        if track == "full" and target_phase in BUILD_AND_LATER_PHASES and (prev_phase is None or prev_phase in PRE_BUILD_PHASES):
            spec_val = evidence.get("spec_path")
            spec_ok = bool(spec_val and (_resolve_inside_repo(cwd, spec_val) or Path()).is_file())
            if not (spec_ok or "3" in skipped_phases):
                missing_all.append(("3", "spec_path (--spec existing file)"))
            if not ("3b" in completed_phases or "3b" in skipped_phases):
                missing_all.append(("3b", "3b in ledger (--complete 3b with --design-review or --skip 3b --skip-reason)"))
            plan_val = evidence.get("plan_path")
            plan_ok = bool(plan_val and (_resolve_inside_repo(cwd, plan_val) or Path()).is_file())
            if not (plan_ok or "4" in skipped_phases):
                missing_all.append(("4", "plan_path (--plan existing file)"))

        # 2. TDD gate: block advancing from Phase 5 to 6/7, or jumping pre-build -> 7, without RED->GREEN or --skip-tdd-reason.
        if ((prev_phase == "5" and target_phase in ("6", "7")) or (prev_phase in PRE_BUILD_PHASES and target_phase == "7")):
            if not _check_tdd_evidence(evidence) and "5" not in skipped_phases:
                missing_all.append(("5", "TDD RED->GREEN (--tdd-red-exit <nonzero> and --tdd-green-exit 0) or --skip-tdd-reason"))

        # 3. QA gate: block advancing to Phase 7 without qa_receipt or protected_diff_verdict == PASS.
        if target_phase == "7":
            qa_ok = (
                bool(evidence.get("qa_receipt"))
                or evidence.get("protected_diff_verdict") == "PASS"
                or bool((evidence.get("skip_gate_reason") or "").strip())
            )
            if not qa_ok:
                missing_all.append(("6", "qa_receipt (--receipt) or --protected-diff PASS (or --skip-gate-reason)"))

        if missing_all:
            if args.force_skip_gate:
                for mp, _ in missing_all:
                    if mp in ("3", "3b", "4"):
                        skipped_phases[mp] = override_reason
                    elif mp == "5":
                        evidence["skip_tdd_reason"] = override_reason
                    elif mp == "6":
                        evidence["skip_gate_reason"] = override_reason
                        if "6" not in completed_phases and "6" not in skipped_phases:
                            skipped_phases["6"] = override_reason
            else:
                detail = ", ".join(f"{mp} ({lbl})" for mp, lbl in missing_all)
                msg = (
                    f"REFUSED: cannot advance from phase {prev_phase or 'none'} to {target_phase} "
                    f"on {track} track; missing: {detail} "
                    "(or pass --skip <phase> --skip-reason / --force-skip-gate --skip-reason)"
                )
                emit({"ok": False, "error": msg, "branch": branch_key, "missing": [mp for mp, _ in missing_all]}, args.json, [msg])
                return 3

        # 4. Full track Phase 7 -> 8 gate: require existing --merge-evidence or --skip-gate-reason.
        if track == "full" and prev_phase == "7" and target_phase == "8":
            me_val = evidence.get("merge_evidence_path")
            me_ok = bool(me_val and (_resolve_inside_repo(cwd, me_val) or Path()).is_file())
            if not (me_ok or bool((evidence.get("skip_gate_reason") or "").strip())):
                if args.force_skip_gate:
                    evidence["skip_gate_reason"] = override_reason
                else:
                    msg = (
                        "REFUSED: cannot advance from phase 7 to 8 on full track without existing "
                        "--merge-evidence <path> or --skip-gate-reason"
                    )
                    emit({"ok": False, "error": msg, "branch": branch_key, "missing": ["merge_evidence"]}, args.json, [msg])
                    return 3

    next_raw = args.next.strip() if args.next is not None else None
    if next_raw is not None:
        nt_tok = next_raw.split()[0].lstrip("/")
        if nt_tok in ALIAS_PROGRESSION and not next_raw.startswith("/"):
            next_raw = "/" + next_raw
    next_base, next_alias = _normalize_phase_token(next_raw) if next_raw else (None, None)
    next_stays_in_review = (
        (prev_phase == "3b" or target_phase == "3b") and next_base == "3b"
    ) or (
        (prev_phase == "7" or target_phase == "7") and next_base == "7"
    )
    review_completed = (
        ("3b" in complete_list and target_phase != "7" and next_base != "3b")
        or ("7" in complete_list and target_phase != "3b" and next_base != "7")
    )
    if args.fresh_review:
        fresh_review_required = True
    elif next_stays_in_review and next_alias is not None:
        # Keep fresh_review_required=True on intra-phase 3b/7 alias transitions even if --complete 7/3b was passed.
        fresh_review_required = True
    elif review_completed:
        fresh_review_required = False
    elif args.phase is not None and target_phase not in ("3b", "7"):
        fresh_review_required = False
    else:
        auto_fresh = bool(args.phase is not None and target_phase in ("3b", "7"))
        fresh_review_required = bool(auto_fresh or baton.get("fresh_review_required", False))
    # ISS-005: when --complete marks the current phase done and --next points to another phase, advance active_phase.
    final_active_phase = target_phase
    if (
        next_base is not None
        and next_base != target_phase
        and target_phase in complete_list
        and not (next_stays_in_review and next_alias is not None)
    ):
        final_active_phase = next_base
    retry_round = args.retry_round if args.retry_round is not None else int(baton.get("retry_round") or 0)
    updated = {
        "schema_version": 2,
        "branch": branch_key,
        "git_branch": raw_branch,
        "holder": None,
        "last_agent": args.agent,
        "claimed_at": None,
        "expires_at": None,
        "ttl_minutes": None,
        "active_phase": final_active_phase,
        "track": args.track if args.track is not None else baton.get("track"),
        "task": baton.get("task"),
        "retry_round": retry_round,
        "last_receipt": args.receipt if args.receipt is not None else baton.get("last_receipt"),
        "fresh_review_required": fresh_review_required,
        "next_command": next_raw if next_raw is not None else baton.get("next_command"),
        "note": args.note if args.note is not None else baton.get("note"),
        "completed_phases": completed_phases,
        "skipped_phases": skipped_phases,
        "evidence": evidence,
        "updated_at": iso_utc(now),
    }
    try:
        atomic_write_json(sdir, bpath, updated)
    except (RuntimeError, OSError) as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        return 1

    if dirty:
        print(f"WARN: working tree is dirty on {branch_key} (mid-WIP handoff allowed; incoming claim refuses dirty trees unless --force)", file=sys.stderr)
    emit(
        {"ok": True, "action": "release", "dirty": dirty, "state_file": str(bpath), "baton": updated},
        args.json,
        [
            f"HANDOFF_RELEASE: branch={branch_key} by={args.agent} "
            f"phase={updated['active_phase']} retry_round={retry_round} "
            f"fresh_review={updated['fresh_review_required']} file={bpath}"
        ],
    )
    return 0


def _check_expect_task(baton, expect_task):
    if not expect_task:
        return None, False
    stored = str((baton or {}).get("task") or "").strip()
    exp = str(expect_task).strip()
    if stored and exp and stored != exp:
        return f"baton task mismatch ({stored} != {exp}) — run claim --task {exp}", True
    return None, False


def cmd_status(args, cwd):
    branch_key, dirty, raw_branch = detect_git_state(cwd, args.state_dir)
    sdir, bpath = state_path_for(cwd, args.state_dir, branch_key)
    now = now_utc()
    try:
        baton = read_baton(sdir, bpath)
    except (RuntimeError, OSError, json.JSONDecodeError) as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        return 1

    active, age_s, remaining_s = claim_status(baton, now)
    mismatch_msg, task_mismatch = _check_expect_task(baton, args.expect_task)
    task_val = (baton or {}).get("task")
    task_label = str(task_val).strip() if task_val else "UNCLAIMED"
    updated_at = (baton or {}).get("updated_at")
    data = {
        "branch": branch_key,
        "git_branch": raw_branch,
        "dirty": dirty,
        "state_file": str(bpath),
        "exists": baton is not None,
        "claim_active": active,
        "claim_age_seconds": age_s,
        "claim_remaining_seconds": remaining_s,
        "task": task_val,
        "updated_at": updated_at,
        "task_mismatch": task_mismatch,
        "baton": baton,
    }
    if not baton:
        lines = [f"HANDOFF_STATUS: branch={branch_key} dirty={dirty} baton=none file={bpath}"]
    else:
        holder = baton.get("holder") or "none"
        state_lbl = "active" if active else ("expired" if baton.get("holder") else "released")
        track = baton.get("track") or "full"
        max_retry = 1 if track == "fast" else 2
        retry_round = int(baton.get("retry_round") or 0)
        progress_strip = _build_progress_strip(
            baton.get("active_phase"), track,
            baton.get("completed_phases"), baton.get("skipped_phases"),
        )
        lines = [
            f"Task: {task_label} | Progress: {progress_strip} | Track: {track} | Retry: {retry_round}/{max_retry}",
            f"Baton: {bpath} @ {updated_at or 'unknown'}",
            f"HANDOFF_STATUS: branch={branch_key} dirty={dirty} claim={state_lbl} "
            f"holder={holder} age_s={age_s} rem_s={remaining_s}",
            f"  phase={baton.get('active_phase')} track={baton.get('track')} "
            f"task={task_val} retry_round={retry_round} "
            f"fresh_review={baton.get('fresh_review_required', False)}",
            f"  receipt={baton.get('last_receipt')} next={baton.get('next_command')}",
        ]
        if baton.get("note"):
            lines.append(f"  note={baton.get('note')}")
    if mismatch_msg:
        print(f"WARN: {mismatch_msg}", file=sys.stderr)
        lines.append(f"WARN: {mismatch_msg}")
    emit(data, args.json, lines)
    return 3 if task_mismatch else 0


def _safe_read_text(path):
    try:
        if path.is_symlink() or not path.is_file():
            return ""
        return path.read_text(encoding="utf-8", errors="ignore")
    except OSError:
        return ""


def _md_files(directory):
    if not directory.is_dir() or directory.is_symlink():
        return []
    try:
        return sorted(p for p in directory.iterdir() if p.is_file() and p.suffix == ".md" and not p.is_symlink())
    except OSError:
        return []


def _receipt_status(cwd, last_receipt):
    if not last_receipt:
        return "missing"
    try:
        rp = Path(str(last_receipt))
        cwd_res = Path(cwd).resolve()
        if rp.is_absolute():
            rp_res = rp.resolve()
            try:
                rp_res.relative_to(cwd_res)
            except ValueError:
                return "external_unchecked"
            return "present" if rp_res.exists() else "missing"
        joined = (cwd_res / rp).resolve()
        try:
            joined.relative_to(cwd_res)
        except ValueError:
            return "external_unchecked"
        return "present" if joined.exists() else "missing"
    except (OSError, ValueError):
        return "external_unchecked"


PHASE_META = {
    "0": ("/sdlc-foundation", "/sdlc-tutor", "Maintainer / Tech lead", False,
          "Bootstrap AGENTS.md, CONSTRAINTS.md, and GLOSSARY.md for this repo."),
    "1": ("/sdlc-plan", "/sdlc-spike", "Product owner", False,
          "Triage and approve a scoped ticket under triage/*.md."),
    "2": ("/sdlc-spike", "/sdlc-design", "Dev / Tech lead", False,
          "Run a timeboxed disposable spike under spikes/ for risky unknowns."),
    "3": ("/sdlc-design", "/sdlc-statechart", "Tech lead", False,
          "Draft the design doc under docs/designs/*.md."),
    "3b": ("/sdlc-design-review", "/sdlc-statechart", "Tech lead", True,
           "Run zero-context design review (fresh session) on docs/designs/*.md."),
    "4": ("/sdlc-decompose", "/sdlc-design", "Dev / Tech lead", False,
          "Break the approved design into a task plan under plans/*.md."),
    "5": ("/sdlc-build", "/sdlc-test", "Auto retry", False,
          "Implement remaining tasks and clean up uncommitted changes."),
    "6": ("/sdlc-test", "/sdlc-verify-create", "Auto retry", False,
          "Run verification tests and record proof receipt under qa/*.json."),
    "7": ("/sdlc-review", "/sdlc-blast-radius", "Engineer (author != approver)", True,
          "Run fresh-session review and produce MERGE_EVIDENCE.md with verdict."),
    "8": ("/sdlc-deploy", "/sdlc-blast-radius", "Release manager", False,
          "Draft release plan under releases/*.md with rollout and rollback steps."),
    "9": ("/sdlc-operate", "/sdlc-feedback", "On-call / PO", False,
          "Monitor live operation, SLOs, and drift; route findings to /sdlc-feedback."),
    "fb": ("/sdlc-feedback", "/sdlc-plan", "Product owner", False,
           "Process drift/incident feedback and re-prioritize into Phase 1 intake."),
}

# BEGIN GENERATED ALIAS_PROGRESSION
# Auto-generated by: python3 scripts/export_harnesses.py --sync-handoff
ALIAS_PROGRESSION = {
    'sdlc-0': ('0', 'sdlc-0-1', None),
    'sdlc-0-1': ('0', 'sdlc-0-2', None),
    'sdlc-0-2': ('0', 'sdlc-0-3', None),
    'sdlc-0-3': ('0', 'sdlc-0-4', None),
    'sdlc-0-4': ('0', 'sdlc-1-1', None),
    'sdlc-1': ('1', 'sdlc-1-1', 'sdlc-1-1'),
    'sdlc-1-1': ('1', 'sdlc-1-2', 'sdlc-5-1'),
    'sdlc-1-2': ('1', 'sdlc-1-3', None),
    'sdlc-1-3': ('1', 'sdlc-3-1', None),
    'sdlc-1-4': ('1', 'sdlc-3-1', None),
    'sdlc-2': ('2', 'sdlc-3-1', None),
    'sdlc-3': ('3', 'sdlc-3-1', None),
    'sdlc-3-1': ('3', 'sdlc-3-2', None),
    'sdlc-3-2': ('3', 'sdlc-3b-1', None),
    'sdlc-3-3': ('3', 'sdlc-3b-1', None),
    'sdlc-3-4': ('3', 'sdlc-3b-1', None),
    'sdlc-3b': ('3b', 'sdlc-3b-1', None),
    'sdlc-3b-1': ('3b', 'sdlc-3b-2', None),
    'sdlc-3b-2': ('3b', 'sdlc-3b-3', None),
    'sdlc-3b-3': ('3b', 'sdlc-3b-4', None),
    'sdlc-3b-4': ('3b', 'sdlc-4-1', None),
    'sdlc-4': ('4', 'sdlc-4-1', None),
    'sdlc-4-1': ('4', 'sdlc-4-2', None),
    'sdlc-4-2': ('4', 'sdlc-4-3', None),
    'sdlc-4-3': ('4', 'sdlc-5-1', None),
    'sdlc-5': ('5', 'sdlc-5-1', 'sdlc-5-1'),
    'sdlc-5-1': ('5', 'sdlc-5-3', 'sdlc-5-2'),
    'sdlc-5-2': ('5', 'sdlc-5-3', 'sdlc-5-3'),
    'sdlc-5-3': ('5', 'sdlc-5-5', 'sdlc-5-5'),
    'sdlc-5-4': ('5', 'sdlc-5-5', 'sdlc-5-5'),
    'sdlc-5-5': ('5', 'sdlc-5-6', 'sdlc-6-1'),
    'sdlc-5-6': ('5', 'sdlc-6-1', None),
    'sdlc-6': ('6', 'sdlc-6-1', 'sdlc-6-1'),
    'sdlc-6-1': ('6', 'sdlc-6-2', 'sdlc-7-1'),
    'sdlc-6-2': ('6', 'sdlc-7-1', None),
    'sdlc-6-3': ('6', 'sdlc-7-1', None),
    'sdlc-6b': ('6', 'sdlc-6-1', None),
    'sdlc-6c': ('6', 'sdlc-6-1', None),
    'sdlc-6d': ('6', 'sdlc-6-1', None),
    'sdlc-6e': ('6', 'sdlc-6-1', None),
    'sdlc-7': ('7', 'sdlc-7-1', 'sdlc-7-1'),
    'sdlc-7-1': ('7', 'sdlc-7-2', 'sdlc-7-2'),
    'sdlc-7-2': ('7', 'sdlc-8-1', 'sdlc-8-1'),
    'sdlc-7-3': ('7', 'sdlc-8-1', 'sdlc-8-1'),
    'sdlc-7b': ('7', 'sdlc-8-1', None),
    'sdlc-8': ('8', 'sdlc-8-1', 'sdlc-8-1'),
    'sdlc-8-1': ('8', 'sdlc-8-2', 'done'),
    'sdlc-8-2': ('8', 'sdlc-9-1', None),
    'sdlc-8-3': ('8', 'sdlc-9-1', None),
    'sdlc-9': ('9', 'sdlc-9-1', None),
    'sdlc-9-1': ('9', 'sdlc-9-2', None),
    'sdlc-9-2': ('9', 'sdlc-fb-1', None),
    'sdlc-fb': ('fb', 'sdlc-fb-1', None),
    'sdlc-fb-1': ('fb', 'sdlc-fb-2', None),
    'sdlc-fb-2': ('fb', 'sdlc-fb-3', None),
    'sdlc-fb-3': ('fb', 'sdlc-1-1', None),
}
# END GENERATED ALIAS_PROGRESSION

def _normalize_phase_token(val):
    """Map PHASE_SLOTS, 'fb', or any sdlc-* alias token (with or without '/') to (base_phase, alias_id)."""
    s = str(val or "").strip()
    if not s:
        return None, None
    tok = s.split()[0].lstrip("/")
    if tok in TRACKED_PHASES:
        return tok, None
    if tok in ALIAS_PROGRESSION:
        ph = ALIAS_PROGRESSION[tok][0]
        return ph, tok
    return None, None


def _argparse_phase_token(val):
    base, _ = _normalize_phase_token(val)
    if base is None:
        raise argparse.ArgumentTypeError(
            f"invalid phase or alias {val!r} (expected one of {PHASE_SLOTS}, 'fb', or a known sdlc-* alias)"
        )
    return base


def _alias_footer_hint(cmd):
    tok = str(cmd or "").strip().split()[0].lstrip("/") if str(cmd or "").strip() else ""
    if tok in ALIAS_PROGRESSION:
        return f' (Codex: ${tok} · Devin: @{tok} · Fallback: "run skill {tok}")'
    return ""


def _build_command_to_phase():
    mapping = {
        "/sdlc-foundation": "0",
        "/sdlc-plan": "1",
        "/sdlc-spike": "2",
        "/sdlc-design": "3",
        "/sdlc-design-review": "3b",
        "/sdlc-statechart": "3",
        "/sdlc-decompose": "4",
        "/sdlc-build": "5",
        "/sdlc-test": "6",
        "/sdlc-verify-create": "6",
        "/sdlc-verify-maintain": "6",
        "/sdlc-formal-create": "6",
        "/sdlc-formal-maintain": "6",
        "/sdlc-review": "7",
        "/sdlc-blast-radius": "7",
        "/sdlc-deploy": "8",
        "/sdlc-operate": "9",
        "/sdlc-feedback": "fb",
    }
    for aid, (ph, _, _) in ALIAS_PROGRESSION.items():
        mapping[f"/{aid}"] = ph
    return mapping


COMMAND_TO_PHASE = _build_command_to_phase()

DESIGN_REVIEW_RE = re.compile(
    r"(?im)(^#{1,6}\s+.*\b(review|egm|goldfish|critique|approved|review revisions)\b|\bstatus:\s*approved\b)"
)
TICKET_APPROVED_RE = re.compile(r"(?im)(\bstatus:\s*approved\b|\bapproved\b)")
MERGE_APPROVED_RE = re.compile(r"(?im)\bapprove[d]?\b")
UNCHECKED_TASK_RE = re.compile(r"(?m)^\s*-\s*\[\s\]\s+")


def _build_progress_strip(phase_key, track, completed_phases=None, skipped_phases=None):
    active = str(phase_key) if phase_key is not None else "1"
    skip = FAST_SKIP_SLOTS if track == "fast" else frozenset()
    completed = set(_normalize_phase_list(completed_phases))
    skipped = _normalize_skipped_map(skipped_phases)
    tokens = []
    for slot in PHASE_SLOTS:
        if slot == active:
            mark = "▶"
        elif slot in skipped:
            mark = "⊘"
        elif slot in completed:
            mark = "✓"
        elif slot in skip:
            mark = "–"
        else:
            mark = "·"
        tokens.append(f"{slot}{mark}")
    if active == "fb" or "fb" in completed or "fb" in skipped:
        fb_mark = "▶" if active == "fb" else ("⊘" if "fb" in skipped else "✓")
        tokens.append(f"fb{fb_mark}")
    return "[" + " ".join(tokens) + "]"


def _find_design_inputs(cwd):
    root = Path(cwd)
    found = []
    for rel in ("docs/prd", "docs/tickets"):
        d = root / rel
        for p in _md_files(d):
            found.append(f"{rel}/{p.name}")
    return found


def _detect_phase_heuristic(cwd, track, dirty, last_receipt, receipt_status):
    root = Path(cwd)
    # Phase 0 (full only): GLOSSARY.md or docs/agents/GLOSSARY.md satisfies glossary check.
    if track != "fast":
        missing_foundation = [f for f in ("AGENTS.md", "CONSTRAINTS.md") if not (root / f).is_file()]
        has_glossary = (root / "GLOSSARY.md").is_file() or (root / "docs" / "agents" / "GLOSSARY.md").is_file()
        if not has_glossary:
            missing_foundation.append("GLOSSARY.md")
        if missing_foundation:
            return "0"
    # Phase 1
    triage_files = _md_files(root / "triage")
    has_approved_ticket = any(TICKET_APPROVED_RE.search(_safe_read_text(p)) for p in triage_files)
    if not has_approved_ticket:
        return "1"
    # Phases 3, 3b, 4 (full only)
    plan_files = _md_files(root / "plans")
    if track != "fast":
        design_files = _md_files(root / "docs" / "designs")
        if not design_files:
            return "3"
        has_design_review = any(DESIGN_REVIEW_RE.search(_safe_read_text(p)) for p in design_files)
        if not has_design_review:
            return "3b"
        non_delta_plans = [p for p in plan_files if not p.name.upper().startswith("SPEC-DELTA")]
        if not non_delta_plans:
            return "4"
    # Phase 5: dirty tree or unchecked tasks in plans/*.md
    has_unchecked = any(UNCHECKED_TASK_RE.search(_safe_read_text(p)) for p in plan_files)
    if dirty or has_unchecked:
        return "5"
    # Phase 6: missing receipt/proof
    qa_dir = root / "qa"
    has_qa_json = False
    if qa_dir.is_dir() and not qa_dir.is_symlink():
        try:
            has_qa_json = any(p.is_file() and p.suffix == ".json" and not p.is_symlink() for p in qa_dir.iterdir())
        except OSError:
            has_qa_json = False
    has_receipt = bool(last_receipt and receipt_status in ("present", "external_unchecked"))
    if not has_receipt and not has_qa_json:
        return "6"
    # Phase 7: proof exists, no MERGE_EVIDENCE.md with APPROVE marker
    merge_ev = root / "MERGE_EVIDENCE.md"
    has_merge_approve = merge_ev.is_file() and bool(MERGE_APPROVED_RE.search(_safe_read_text(merge_ev)))
    if not has_merge_approve:
        return "7"
    # Phase 8: no release plan under releases/*.md
    if not _md_files(root / "releases"):
        return "8"
    # Phase 9 (full only; fast ends at 8)
    return "8" if track == "fast" else "9"


def cmd_next(args, cwd):
    branch_key, dirty, _ = detect_git_state(cwd, args.state_dir)
    sdir, bpath = state_path_for(cwd, args.state_dir, branch_key)
    now = now_utc()
    try:
        baton = read_baton(sdir, bpath)
    except (RuntimeError, OSError, json.JSONDecodeError) as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        return 1

    active_claim, _, _ = claim_status(baton, now)
    holder = baton.get("holder") if (baton and active_claim) else None
    warnings = []
    if holder:
        warnings.append(f"held by {holder}")

    track = (baton.get("track") if baton else None) or "full"
    if track not in ("fast", "full"):
        track = "full"
    max_retry = 1 if track == "fast" else 2
    retry_round = int((baton or {}).get("retry_round") or 0)
    last_receipt = (baton or {}).get("last_receipt")
    receipt_status = _receipt_status(cwd, last_receipt)

    completed_phases = _normalize_phase_list((baton or {}).get("completed_phases"))
    skipped_phases = _normalize_skipped_map((baton or {}).get("skipped_phases"))
    evidence = _normalize_evidence((baton or {}).get("evidence"))
    baton_next = ((baton or {}).get("next_command") or "").strip()
    raw_phase = baton.get("active_phase") if baton else None
    has_baton_phase = raw_phase is not None and str(raw_phase) in PHASE_META
    unchecked_plan_items = 0
    unchecked_plan_path = None
    if baton and (has_baton_phase or baton_next):
        source = "baton"
        if has_baton_phase:
            phase_key = str(raw_phase)
        else:
            phase_key = COMMAND_TO_PHASE.get(baton_next.split()[0], "1")
            if phase_key not in PHASE_META:
                phase_key = "1"
        meta_next, opt_cmd, gate, meta_fresh, meta_prompt = PHASE_META[phase_key]
        next_command = baton_next or meta_next
        review_already_done = phase_key in ("3b", "7") and phase_key in completed_phases and not baton.get("fresh_review_required", False)
        fresh_session = bool(baton.get("fresh_review_required", False) or (meta_fresh and not review_already_done))
        resume_prompt = str(baton.get("note") or meta_prompt)
        # Never allow Reply 1 to skip a required fresh review, but allow valid intra-phase aliases.
        if fresh_session and phase_key in ("3b", "7"):
            expected_cmd = "/sdlc-design-review" if phase_key == "3b" else "/sdlc-review"
            nc_tok = next_command.split()[0]
            nc_base, nc_alias = _normalize_phase_token(nc_tok)
            if nc_tok != expected_cmd and not (nc_alias is not None and nc_base == phase_key):
                next_command = expected_cmd
        if phase_key in ("6", "7", "8", "9"):
            plan_candidates = []
            ev_plan = evidence.get("plan_path")
            if ev_plan:
                rp = _resolve_inside_repo(cwd, ev_plan)
                if rp is not None and rp.is_file():
                    plan_candidates.append((ev_plan, rp))
            if not plan_candidates:
                task_slug = str(baton.get("task") or "").strip().lower()
                for pf in _md_files(Path(cwd) / "plans"):
                    if not task_slug or task_slug in pf.name.lower():
                        plan_candidates.append((f"plans/{pf.name}", pf))
            for rel_p, full_p in plan_candidates:
                cnt = len(UNCHECKED_TASK_RE.findall(_safe_read_text(full_p)))
                if cnt > 0:
                    unchecked_plan_items += cnt
                    if unchecked_plan_path is None:
                        unchecked_plan_path = rel_p
    else:
        source = "heuristic"
        phase_key = _detect_phase_heuristic(cwd, track, dirty, last_receipt, receipt_status)
        next_command, opt_cmd, gate, fresh_session, resume_prompt = PHASE_META[phase_key]
        if baton and baton.get("fresh_review_required"):
            fresh_session = True
        if phase_key == "3":
            design_inputs = _find_design_inputs(cwd)
            if design_inputs:
                resume_prompt = f"Draft the design doc under docs/designs/*.md (existing inputs: {', '.join(design_inputs)})."

    progress_strip = _build_progress_strip(phase_key, track, completed_phases, skipped_phases)
    task_val = (baton or {}).get("task")
    task_label = str(task_val).strip() if task_val else "UNCLAIMED"
    updated_at = (baton or {}).get("updated_at")
    mismatch_msg, task_mismatch = _check_expect_task(baton, args.expect_task)
    if mismatch_msg:
        warnings.append(mismatch_msg)
        print(f"WARN: {mismatch_msg}", file=sys.stderr)
    reply1_note = "recommended"
    if fresh_session and retry_round > 0:
        reply1_note = "re-run fresh review; required before approval"
    elif fresh_session:
        reply1_note = "fresh session required"
    baton_line = f"Baton: {bpath} @ {updated_at or 'unknown'}" if baton else "Baton: none (heuristic)"
    data = {
        "schema_version": 2,
        "source": source,
        "branch": branch_key,
        "task": task_val,
        "updated_at": updated_at,
        "baton_file": str(bpath) if baton else None,
        "task_mismatch": task_mismatch,
        "track": track,
        "phase": phase_key,
        "next_command": next_command,
        "optional_command": opt_cmd,
        "gate": gate,
        "fresh_session": fresh_session,
        "retry_round": retry_round,
        "max_retry": max_retry,
        "progress_strip": progress_strip,
        "completed_phases": completed_phases,
        "skipped_phases": skipped_phases,
        "evidence": evidence,
        "holder": holder,
        "receipt_status": receipt_status,
        "dirty": dirty,
        "resume_prompt": resume_prompt,
        "unchecked_plan_items": unchecked_plan_items,
        "warnings": warnings,
    }
    lines = [
        f"Task: {task_label} | Progress: {progress_strip} | Track: {track} | Retry: {retry_round}/{max_retry}",
        baton_line,
        f"Source: {source} | Gate: {gate} | Fresh session: {'yes' if fresh_session else 'no'}",
        f"Reply:  1 = Continue → {next_command} ({reply1_note}){_alias_footer_hint(next_command)}",
        f"        2 = Optional → {opt_cmd}",
        f"        3 = Explain  → /sdlc-tutor",
        f"Resume prompt: \"{resume_prompt}\"",
    ]
    if unchecked_plan_items > 0 and unchecked_plan_path:
        lines.append(f"Note: {unchecked_plan_items} unchecked checkbox(es) remain in {unchecked_plan_path}")
    if fresh_session:
        lines.append("Open a fresh chat/thread (ideally another harness/model) and paste: /sdlc continue")
    for w in warnings:
        lines.append(f"WARN: {w}")
    emit(data, args.json, lines)
    return 3 if task_mismatch else 0


def cmd_clear(args, cwd):
    branch_key, _, _ = detect_git_state(cwd, args.state_dir)
    sdir, bpath = state_path_for(cwd, args.state_dir, branch_key)
    now = now_utc()
    try:
        baton = read_baton(sdir, bpath)
    except (RuntimeError, OSError, json.JSONDecodeError) as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        return 1

    if baton is None:
        emit(
            {"ok": True, "action": "clear", "removed": False, "state_file": str(bpath)},
            args.json,
            [f"HANDOFF_CLEAR: branch={branch_key} nothing to remove"],
        )
        return 0

    active, age_s, _ = claim_status(baton, now)
    if active and not args.force:
        holder = baton.get("holder")
        msg = f"REFUSED: branch {branch_key} has active claim by {holder} (age={age_s}s); pass --force to clear"
        emit({"ok": False, "error": msg, "branch": branch_key, "holder": holder}, args.json, [msg])
        return 3

    try:
        assert_no_symlink_chain(sdir, bpath.name)
        bpath.unlink()
    except (RuntimeError, OSError) as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        return 1

    emit(
        {"ok": True, "action": "clear", "removed": True, "state_file": str(bpath)},
        args.json,
        [f"HANDOFF_CLEAR: branch={branch_key} removed={bpath}"],
    )
    return 0


def run_self_test():
    def invoke(cwd, argv):
        return subprocess.run(
            [sys.executable, str(Path(__file__).resolve()), *argv],
            cwd=str(cwd), capture_output=True, text=True, check=False,
        )

    def git_ok(cwd, argv):
        r = subprocess.run(["git", "-C", str(cwd), *argv], capture_output=True, text=True, check=False)
        assert r.returncode == 0, f"git {argv} failed: {r.stderr}"
        return r.stdout.strip()

    tmp_base = os.environ.get("TMPDIR") or None
    with tempfile.TemporaryDirectory(prefix="handoff-selftest-", dir=tmp_base) as td:
        root = Path(td)
        # 1. Non-git repo
        nongit = root / "nongit"
        nongit.mkdir()
        r = invoke(nongit, ["claim", "--agent", "local:opencode", "--phase", "1", "--track", "fast"])
        assert r.returncode == 0, r.stderr
        assert (nongit / DEFAULT_STATE_DIR / "no-git.json").is_file()
        r = invoke(nongit, ["status", "--json"])
        assert r.returncode == 0, r.stderr
        st = json.loads(r.stdout)
        assert st["branch"] == "no-git" and st["claim_active"] is True

        # 2. Git repo: dirty refusal, claim, conflict, force, release, retry_round preservation, clear
        repo = root / "repo"
        repo.mkdir()
        git_ok(repo, ["init", "-b", "feat/step-29"])
        git_ok(repo, ["config", "user.email", "test@example.local"])
        git_ok(repo, ["config", "user.name", "Test"])
        (repo / "README.md").write_text("hi\n", encoding="utf-8")
        git_ok(repo, ["add", "README.md"])
        git_ok(repo, ["commit", "-m", "init"])

        (repo / "dirty.txt").write_text("dirty\n", encoding="utf-8")
        r = invoke(repo, ["claim", "--agent", "t3:codex"])
        assert r.returncode == 3, f"expected 3 on dirty tree, got {r.returncode}: {r.stdout} {r.stderr}"
        r = invoke(repo, ["claim", "--agent", "t3:codex", "--phase", "5", "--track", "full", "--task", "T-1", "--force"])
        assert r.returncode == 0, r.stderr
        (repo / "dirty.txt").unlink()

        # Foreign claim conflict -> exit 3
        r = invoke(repo, ["claim", "--agent", "orca:claude"])
        assert r.returncode == 3, f"expected 3 on conflict, got {r.returncode}"

        # Foreign clear refusal -> exit 3
        r = invoke(repo, ["clear"])
        assert r.returncode == 3, f"expected 3 on active clear, got {r.returncode}"

        # Release with retry-round 1 and receipt (with explicit TDD skip rationale for handoff mechanics test)
        r = invoke(
            repo,
            ["release", "--agent", "t3:codex", "--phase", "6", "--retry-round", "1",
             "--skip-tdd-reason", "handoff mechanics self-test",
             "--receipt", "r.json", "--next", "/sdlc-test", "--fresh-review", "--note", "ci round 1"],
        )
        assert r.returncode == 0, r.stderr

        # Next agent claims and preserves retry_round=1
        r = invoke(repo, ["claim", "--agent", "antigem:dsh", "--state-dir", ".sdlc-state"])
        assert r.returncode == 0, f"{r.stdout} {r.stderr}"
        r = invoke(repo, ["status", "--json"])
        assert r.returncode == 0, r.stderr
        st = json.loads(r.stdout)
        assert st["branch"] == "feat-step-29"
        assert st["baton"]["retry_round"] == 1
        assert st["baton"]["fresh_review_required"] is True
        assert st["baton"]["last_receipt"] == "r.json"
        assert st["baton"]["next_command"] == "/sdlc-test"

        # Force takeover
        r = invoke(repo, ["claim", "--agent", "pi-roam:main", "--force"])
        assert r.returncode == 0, r.stderr
        r = invoke(repo, ["status", "--json"])
        assert json.loads(r.stdout)["baton"]["holder"] == "pi-roam:main"

        # Force clear
        r = invoke(repo, ["clear", "--force"])
        assert r.returncode == 0, r.stderr
        assert not (repo / DEFAULT_STATE_DIR / "feat-step-29.json").exists()

        # 3. Detached HEAD naming
        sha = git_ok(repo, ["rev-parse", "--short", "HEAD"])
        git_ok(repo, ["checkout", "--detach", "HEAD"])
        r = invoke(repo, ["status", "--json"])
        assert r.returncode == 0, r.stderr
        assert json.loads(r.stdout)["branch"] == f"detached-{sha}"

        # 4. Symlink refusal (outside target untouched)
        outside = root / "outside.txt"
        outside.write_text("KEEP", encoding="utf-8")
        sdir = repo / DEFAULT_STATE_DIR
        sdir.mkdir(exist_ok=True)
        sym = sdir / f"detached-{sha}.json"
        if hasattr(os, "symlink"):
            os.symlink(str(outside), str(sym))
            for argv in (
                ["claim", "--agent", "evil", "--force"],
                ["release", "--agent", "evil", "--force"],
                ["clear", "--force"],
                ["status", "--json"],
                ["next", "--json"],
            ):
                r = invoke(repo, argv)
                assert r.returncode != 0, f"symlink not refused for {argv}"
            assert outside.read_text(encoding="utf-8") == "KEEP"
            sym.unlink()

        # 5. next subcommand: read-only, progressive heuristic, fast track, explicit baton override
        req_keys = {
            "schema_version", "source", "branch", "track", "phase", "next_command",
            "optional_command", "gate", "fresh_session", "retry_round", "max_retry",
            "progress_strip", "holder", "receipt_status", "dirty", "resume_prompt", "warnings",
        }
        prog = root / "prog"
        prog.mkdir()
        git_ok(prog, ["init", "-b", "main"])
        git_ok(prog, ["config", "user.email", "test@example.local"])
        git_ok(prog, ["config", "user.name", "Test"])

        def next_json(cwd_p):
            res = invoke(cwd_p, ["next", "--json"])
            assert res.returncode == 0, f"next --json failed: {res.stdout} {res.stderr}"
            d = json.loads(res.stdout)
            missing = req_keys - set(d.keys())
            assert not missing, f"missing keys in next --json: {missing}"
            return d

        def commit_all(cwd_p, msg):
            git_ok(cwd_p, ["add", "."])
            git_ok(cwd_p, ["commit", "-m", msg])

        # Empty repo -> Phase 0 and .sdlc-state/ NOT created
        d = next_json(prog)
        assert d["phase"] == "0" and d["next_command"] == "/sdlc-foundation" and d["source"] == "heuristic"
        assert not (prog / DEFAULT_STATE_DIR).exists(), "next must be read-only and never create .sdlc-state/"
        assert invoke(prog, ["next"]).returncode == 0

        # Add foundation files -> Phase 1
        for fn in ("AGENTS.md", "CONSTRAINTS.md", "GLOSSARY.md"):
            (prog / fn).write_text(f"# {fn}\n", encoding="utf-8")
        commit_all(prog, "foundation")
        assert next_json(prog)["phase"] == "1"

        # Approved ticket -> Phase 3
        (prog / "triage").mkdir()
        (prog / "triage" / "T-1.md").write_text("status: approved\n", encoding="utf-8")
        commit_all(prog, "ticket")
        assert next_json(prog)["phase"] == "3"

        # Design doc without review -> Phase 3b (fresh_session=True)
        (prog / "docs" / "designs").mkdir(parents=True)
        (prog / "docs" / "designs" / "d1.md").write_text("# Design\nDraft.\n", encoding="utf-8")
        commit_all(prog, "design")
        d = next_json(prog)
        assert d["phase"] == "3b" and d["fresh_session"] is True and d["next_command"] == "/sdlc-design-review"

        # Add review marker -> Phase 4
        (prog / "docs" / "designs" / "d1.md").write_text("# Design\n\n## Review Revisions\nDone.\n", encoding="utf-8")
        commit_all(prog, "design reviewed")
        assert next_json(prog)["phase"] == "4"

        # Plan with unchecked task -> Phase 5
        (prog / "plans").mkdir()
        (prog / "plans" / "p1.md").write_text("- [ ] task 1\n", encoding="utf-8")
        commit_all(prog, "plan unchecked")
        assert next_json(prog)["phase"] == "5"

        # Check off task, dirty file -> Phase 5
        (prog / "plans" / "p1.md").write_text("- [x] task 1\n", encoding="utf-8")
        commit_all(prog, "plan done")
        (prog / "wip.txt").write_text("wip\n", encoding="utf-8")
        assert next_json(prog)["phase"] == "5"
        (prog / "wip.txt").unlink()

        # Clean tree, no proof -> Phase 6
        assert next_json(prog)["phase"] == "6"

        # Proof present -> Phase 7 (fresh_session=True)
        (prog / "qa").mkdir()
        (prog / "qa" / "proof.json").write_text("{\"ok\": true}\n", encoding="utf-8")
        commit_all(prog, "qa proof")
        d = next_json(prog)
        assert d["phase"] == "7" and d["fresh_session"] is True and d["next_command"] == "/sdlc-review"

        # MERGE_EVIDENCE.md with APPROVE -> Phase 8
        (prog / "MERGE_EVIDENCE.md").write_text("Verdict: APPROVE\n", encoding="utf-8")
        commit_all(prog, "merge approve")
        assert next_json(prog)["phase"] == "8"

        # Release plan -> Phase 9
        (prog / "releases").mkdir()
        (prog / "releases" / "v1.md").write_text("# Release v1\n", encoding="utf-8")
        commit_all(prog, "release")
        assert next_json(prog)["phase"] == "9"

        # Fast track skips 0,2,3,3b,4,9 and caps retry at 1
        fast = root / "fast"
        fast.mkdir()
        git_ok(fast, ["init", "-b", "main"])
        git_ok(fast, ["config", "user.email", "test@example.local"])
        git_ok(fast, ["config", "user.name", "Test"])
        assert invoke(fast, ["claim", "--agent", "local:opencode", "--track", "fast"]).returncode == 0
        assert invoke(fast, ["release", "--agent", "local:opencode", "--retry-round", "1"]).returncode == 0
        d = next_json(fast)
        assert d["track"] == "fast" and d["max_retry"] == 1 and d["retry_round"] == 1
        assert d["phase"] == "1" and "0–" in d["progress_strip"] and "9–" in d["progress_strip"]

        # Explicit baton override + external prove_run.py receipt in $TMPDIR
        ext_receipt = root / "external-receipt.json"
        ext_receipt.write_text(json.dumps({
            "version": 1, "command": ["echo", "ok"], "cwd": str(prog), "exit_code": 0,
            "head": git_ok(prog, ["rev-parse", "HEAD"]), "status_porcelain": [],
            "dirty_hashes": {}, "output_sha256": "0" * 64,
        }) + "\n", encoding="utf-8")
        assert invoke(
            prog,
            ["claim", "--agent", "t3:codex", "--track", "full", "--phase", "6"],
        ).returncode == 0
        assert invoke(
            prog,
            ["release", "--agent", "t3:codex", "--phase", "6", "--retry-round", "1",
             "--receipt", str(ext_receipt), "--next", "/sdlc-test", "--fresh-review", "--note", "resume test"],
        ).returncode == 0
        d = next_json(prog)
        assert d["source"] == "baton" and d["next_command"] == "/sdlc-test"
        assert d["retry_round"] == 1 and d["fresh_session"] is True
        assert d["receipt_status"] == "external_unchecked" and d["resume_prompt"] == "resume test"

        # Single-shot release --track override (without prior claim --track)
        rel_fast = root / "rel-fast"
        rel_fast.mkdir()
        git_ok(rel_fast, ["init", "-b", "main"])
        git_ok(rel_fast, ["config", "user.email", "test@example.local"])
        git_ok(rel_fast, ["config", "user.name", "Test"])
        r = invoke(
            rel_fast,
            ["release", "--agent", "dsh", "--track", "fast", "--phase", "6",
             "--retry-round", "1", "--next", "/sdlc-test"],
        )
        assert r.returncode == 0, f"{r.stdout} {r.stderr}"
        d = next_json(rel_fast)
        assert d["track"] == "fast" and d["max_retry"] == 1 and d["retry_round"] == 1

        # 6. Honest phase ledger & transition guards (Step 34)
        ledger = root / "ledger"
        ledger.mkdir()
        git_ok(ledger, ["init", "-b", "main"])
        git_ok(ledger, ["config", "user.email", "test@example.local"])
        git_ok(ledger, ["config", "user.name", "Test"])
        (ledger / "AGENTS.md").write_text("# AGENTS\n", encoding="utf-8")
        commit_all(ledger, "init")

        # 6a. Jumping 1 -> 7 on full without --skip/--force-skip-gate exits 3 and leaves 3..6 as ·
        assert invoke(ledger, ["release", "--agent", "a1", "--track", "full", "--phase", "1", "--complete", "0", "--next", "/sdlc-plan"]).returncode == 0
        r_jump = invoke(ledger, ["release", "--agent", "a1", "--track", "full", "--phase", "7", "--next", "/sdlc-review"])
        assert r_jump.returncode == 3, f"expected exit 3 on 1->7 jump, got {r_jump.returncode}: {r_jump.stdout}"
        assert "missing:" in r_jump.stdout
        d_jump = next_json(ledger)
        assert d_jump["progress_strip"] == "[0✓ 1▶ 2· 3· 3b· 4· 5· 6· 7· 8· 9·]", d_jump["progress_strip"]

        # 6b. Full valid sequence 0 -> 1 -> 3 (spec) -> 3b (skip w/ reason) -> 4 (plan) -> 5 -> 6 (tdd) -> 7 (qa)
        (ledger / "docs" / "designs").mkdir(parents=True)
        (ledger / "docs" / "designs" / "d1.md").write_text("# Design\n", encoding="utf-8")
        (ledger / "plans").mkdir()
        (ledger / "plans" / "p1.md").write_text("# Plan\n", encoding="utf-8")
        (ledger / "qa").mkdir()
        (ledger / "qa" / "proof.json").write_text(json.dumps({
            "version": 1, "command": ["pytest", "-k", "test_x"], "cwd": str(ledger), "exit_code": 0,
            "head": git_ok(ledger, ["rev-parse", "HEAD"]), "status_porcelain": [],
            "dirty_hashes": {}, "output_sha256": "a" * 64,
        }) + "\n", encoding="utf-8")
        (ledger / "MERGE_EVIDENCE.md").write_text("Verdict: APPROVE\n", encoding="utf-8")

        assert invoke(ledger, ["release", "--agent", "a1", "--phase", "3", "--complete", "1", "--spec", "docs/designs/d1.md", "--next", "/sdlc-design"]).returncode == 0
        assert invoke(ledger, ["release", "--agent", "a1", "--phase", "4", "--complete", "3", "--skip", "3b", "--skip-reason", "low risk doc delta", "--plan", "plans/p1.md", "--next", "/sdlc-decompose"]).returncode == 0
        assert invoke(ledger, ["release", "--agent", "a1", "--phase", "5", "--complete", "4", "--next", "/sdlc-build"]).returncode == 0

        # Advancing 5 -> 6 without TDD evidence or --skip-tdd-reason exits 3
        r_notdd = invoke(ledger, ["release", "--agent", "a1", "--phase", "6", "--complete", "5", "--next", "/sdlc-test"])
        assert r_notdd.returncode == 3, f"expected exit 3 on 5->6 missing TDD, got {r_notdd.returncode}: {r_notdd.stdout}"
        assert "TDD" in r_notdd.stdout

        # Now supply RED (rc=1) + GREEN (rc=0) -> 6 succeeds
        r_tdd = invoke(ledger, [
            "release", "--agent", "a1", "--phase", "6", "--complete", "5",
            "--tdd-red", "pytest -k test_x", "--tdd-red-exit", "1",
            "--tdd-green", "pytest -k test_x", "--tdd-green-exit", "0",
            "--skill-loaded", "test-driven-development",
            "--next", "/sdlc-test",
        ])
        assert r_tdd.returncode == 0, f"{r_tdd.stdout} {r_tdd.stderr}"

        # Advance 6 -> 7 with receipt + protected-diff PASS (without --fresh-review; must auto-set True)
        pd_receipt = root / "pd-proof.json"
        pd_receipt.write_text(json.dumps({
            "version": 1, "command": ["python3", "scripts/check_protected_diff.py"],
            "cwd": str(ledger), "exit_code": 0,
            "head": git_ok(ledger, ["rev-parse", "HEAD"]), "status_porcelain": [],
            "dirty_hashes": {}, "output_sha256": "c" * 64,
        }) + "\n", encoding="utf-8")
        # Commit ledger fixtures first so receipt status_porcelain matches clean repo.
        commit_all(ledger, "ledger fixtures")
        pd_receipt.write_text(json.dumps({
            "version": 1, "command": ["python3", "scripts/check_protected_diff.py"],
            "cwd": str(ledger), "exit_code": 0,
            "head": git_ok(ledger, ["rev-parse", "HEAD"]), "status_porcelain": [],
            "dirty_hashes": {}, "output_sha256": "c" * 64,
        }) + "\n", encoding="utf-8")
        r_p7 = invoke(ledger, [
            "release", "--agent", "a1", "--phase", "7", "--complete", "6",
            "--receipt", "qa/proof.json", "--protected-diff", "PASS",
            "--protected-diff-receipt", str(pd_receipt),
            "--next", "/sdlc-review",
        ])
        assert r_p7.returncode == 0, f"{r_p7.stdout} {r_p7.stderr}"
        d_p7 = next_json(ledger)
        assert d_p7["progress_strip"] == "[0✓ 1✓ 2· 3✓ 3b⊘ 4✓ 5✓ 6✓ 7▶ 8· 9·]", d_p7["progress_strip"]
        assert d_p7["fresh_session"] is True
        st_p7 = json.loads(invoke(ledger, ["status", "--json"]).stdout)
        assert st_p7["baton"]["fresh_review_required"] is True
        assert st_p7["baton"]["evidence"]["skills_loaded"] == ["test-driven-development"]

        # 6c. docs/agents/GLOSSARY.md satisfies Phase 0 heuristic; docs/prd/ surfaced on Phase 3
        gloss = root / "gloss"
        gloss.mkdir()
        git_ok(gloss, ["init", "-b", "main"])
        git_ok(gloss, ["config", "user.email", "test@example.local"])
        git_ok(gloss, ["config", "user.name", "Test"])
        (gloss / "AGENTS.md").write_text("# AGENTS\n", encoding="utf-8")
        (gloss / "CONSTRAINTS.md").write_text("# CONSTRAINTS\n", encoding="utf-8")
        (gloss / "docs" / "agents").mkdir(parents=True)
        (gloss / "docs" / "agents" / "GLOSSARY.md").write_text("# GLOSSARY\n", encoding="utf-8")
        (gloss / "docs" / "prd").mkdir(parents=True)
        (gloss / "docs" / "prd" / "auth.md").write_text("# PRD\n", encoding="utf-8")
        commit_all(gloss, "foundation via docs/agents")
        assert next_json(gloss)["phase"] == "1"
        (gloss / "triage").mkdir()
        (gloss / "triage" / "T-1.md").write_text("status: approved\n", encoding="utf-8")
        commit_all(gloss, "approved ticket")
        d_gloss = next_json(gloss)
        assert d_gloss["phase"] == "3" and "docs/prd/auth.md" in d_gloss["resume_prompt"], d_gloss

        # 6d. Backwards compatibility with v1 baton JSON (no completed_phases / evidence)
        v1 = root / "v1"
        v1.mkdir()
        git_ok(v1, ["init", "-b", "main"])
        git_ok(v1, ["config", "user.email", "test@example.local"])
        git_ok(v1, ["config", "user.name", "Test"])
        (v1 / "README.md").write_text("v1\n", encoding="utf-8")
        commit_all(v1, "init")
        (v1 / DEFAULT_STATE_DIR).mkdir()
        (v1 / DEFAULT_STATE_DIR / "main.json").write_text(json.dumps({
            "schema_version": 1,
            "branch": "main",
            "holder": None,
            "active_phase": 7,
            "track": "full",
            "retry_round": 1,
            "fresh_review_required": True,
            "next_command": "/sdlc-review",
        }), encoding="utf-8")
        d_v1 = next_json(v1)
        assert d_v1["phase"] == "7" and d_v1["fresh_session"] is True
        assert d_v1["progress_strip"] == "[0· 1· 2· 3· 3b· 4· 5· 6· 7▶ 8· 9·]", d_v1["progress_strip"]
        t_v1 = invoke(v1, ["next"]).stdout
        assert "re-run fresh review" in t_v1, t_v1

        # 6e. Step 35 loophole refusals (all must exit 3)
        loop = root / "loophole"
        loop.mkdir()
        git_ok(loop, ["init", "-b", "main"])
        git_ok(loop, ["config", "user.email", "test@example.local"])
        git_ok(loop, ["config", "user.name", "Test"])
        (loop / "AGENTS.md").write_text("# AGENTS\n", encoding="utf-8")
        (loop / "docs" / "designs").mkdir(parents=True)
        (loop / "docs" / "designs" / "spec.md").write_text("# Spec\n", encoding="utf-8")
        (loop / "plans").mkdir()
        (loop / "plans" / "plan.md").write_text("# Plan\n", encoding="utf-8")
        (loop / "qa").mkdir()
        (loop / "qa" / "bad.json").write_text('{"ok": true}\n', encoding="utf-8")
        (loop / "MERGE_EVIDENCE.md").write_text("Verdict: APPROVE\n", encoding="utf-8")
        commit_all(loop, "init loopholes")
        (loop / "qa" / "good.json").write_text(json.dumps({
            "version": 1, "command": ["echo", "pass"], "cwd": str(loop), "exit_code": 0,
            "head": git_ok(loop, ["rev-parse", "HEAD"]), "status_porcelain": [],
            "dirty_hashes": {}, "output_sha256": "b" * 64,
        }) + "\n", encoding="utf-8")

        # 6e-1. Batched --complete on full track -> exit 3
        r_batch = invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "5", "--complete", "1", "--complete", "3", "--complete", "4"])
        assert r_batch.returncode == 3 and "one-phase-per-release" in r_batch.stdout, r_batch.stdout

        # 6e-2. Fake/self --design-review -> exit 3
        r_self = invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "4", "--design-review", "inline-self-check-ok (pending Phase 7 fresh review)"])
        assert r_self.returncode == 3 and "self-review" in r_self.stdout, r_self.stdout

        # 6e-3. Missing --spec / --plan files -> exit 3
        r_nospec = invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "3", "--spec", "docs/designs/missing.md"])
        assert r_nospec.returncode == 3 and "--spec" in r_nospec.stdout, r_nospec.stdout
        r_noplan = invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "4", "--plan", "plans/missing.md"])
        assert r_noplan.returncode == 3 and "--plan" in r_noplan.stdout, r_noplan.stdout

        # 6e-4. Advancing to Phase 5 with 3b absent from ledger (even with valid --spec, --plan, and --design-review value) -> exit 3
        assert invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "3", "--complete", "1", "--spec", "docs/designs/spec.md"]).returncode == 0
        assert invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "4", "--complete", "3", "--plan", "plans/plan.md", "--design-review", "fresh:reviewer-b"]).returncode == 0
        r_no3b = invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "5", "--complete", "4"])
        assert r_no3b.returncode == 3 and "3b" in r_no3b.stdout, r_no3b.stdout

        # Complete 3b properly with distinct reviewer, then advance to 5
        assert invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "5", "--complete", "3b", "--design-review", "fresh:reviewer-b"]).returncode == 0

        # 6e-5. Hand-rolled receipt missing prove_run.py keys -> exit 3
        r_badrc = invoke(loop, [
            "release", "--agent", "a1", "--track", "full", "--phase", "6", "--complete", "5",
            "--tdd-red", "pytest", "--tdd-red-exit", "1", "--tdd-green", "pytest", "--tdd-green-exit", "0",
            "--receipt", "qa/bad.json",
        ])
        assert r_badrc.returncode == 3 and "prove_run.py" in r_badrc.stdout, r_badrc.stdout

        # Valid receipt -> 6 -> 7
        assert invoke(loop, [
            "release", "--agent", "a1", "--track", "full", "--phase", "6", "--complete", "5",
            "--tdd-red", "pytest", "--tdd-red-exit", "1", "--tdd-green", "pytest", "--tdd-green-exit", "0",
            "--receipt", "qa/good.json",
        ]).returncode == 0
        assert invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "7", "--complete", "6", "--receipt", "qa/good.json"]).returncode == 0

        # 6e-6. Advancing 7 -> 8 without --merge-evidence -> exit 3
        r_nome = invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "8", "--complete", "7"])
        assert r_nome.returncode == 3 and "--merge-evidence" in r_nome.stdout, r_nome.stdout

        # Valid --merge-evidence -> 8 succeeds and clears fresh_review_required
        r_ok8 = invoke(loop, ["release", "--agent", "a1", "--track", "full", "--phase", "8", "--complete", "7", "--merge-evidence", "MERGE_EVIDENCE.md"])
        assert r_ok8.returncode == 0, f"{r_ok8.stdout} {r_ok8.stderr}"
        d_ok8 = next_json(loop)
        assert d_ok8["fresh_session"] is False, d_ok8
        st_ok8 = json.loads(invoke(loop, ["status", "--json"]).stdout)
        assert st_ok8["baton"]["fresh_review_required"] is False, st_ok8

        # 7. Step 019 hardening tests
        s19 = root / "step019"
        s19.mkdir()
        git_ok(s19, ["init", "-b", "main"])
        git_ok(s19, ["config", "user.email", "test@example.local"])
        git_ok(s19, ["config", "user.name", "Test"])
        (s19 / "AGENTS.md").write_text("# AGENTS\n", encoding="utf-8")
        (s19 / "docs" / "designs").mkdir(parents=True)
        (s19 / "docs" / "designs" / "d.md").write_text("# Design\n", encoding="utf-8")
        (s19 / "plans").mkdir()
        (s19 / "plans" / "p.md").write_text("# Plan\n", encoding="utf-8")
        (s19 / "MERGE_EVIDENCE.md").write_text("Verdict: APPROVE\n", encoding="utf-8")
        commit_all(s19, "init s19")
        s19_head = git_ok(s19, ["rev-parse", "HEAD"])

        # 7a. Claim STEP-018, advance, set retry_round=1 and fresh_review_required=True
        assert invoke(s19, ["claim", "--agent", "a1", "--task", "STEP-018", "--track", "full", "--phase", "3"]).returncode == 0
        assert invoke(s19, [
            "release", "--agent", "a1", "--track", "full", "--phase", "3b",
            "--complete", "3", "--spec", "docs/designs/d.md", "--retry-round", "1",
            "--next", "/sdlc-design-review", "--fresh-review",
        ]).returncode == 0

        # 7b. Completing 3b clears sticky fresh_review_required so next advances cleanly
        r_3b_done = invoke(s19, [
            "release", "--agent", "a1", "--track", "full", "--phase", "3b",
            "--complete", "3b", "--design-review", "fresh:reviewer-b",
            "--next", "/sdlc-decompose",
        ])
        assert r_3b_done.returncode == 0, f"{r_3b_done.stdout} {r_3b_done.stderr}"
        d_3b = next_json(s19)
        assert d_3b["fresh_session"] is False, f"sticky fresh_review_required leaked: {d_3b}"
        assert d_3b["next_command"] == "/sdlc-decompose", d_3b

        # Advance to 4 with plan and switch task STEP-018 -> STEP-019
        assert invoke(s19, [
            "release", "--agent", "a1", "--track", "full", "--phase", "4",
            "--plan", "plans/p.md", "--retry-round", "1", "--fresh-review",
            "--next", "/sdlc-review",
        ]).returncode == 0
        r_switch = invoke(s19, ["claim", "--agent", "a1", "--task", "STEP-019", "--track", "full", "--phase", "1"])
        assert r_switch.returncode == 0, f"{r_switch.stdout} {r_switch.stderr}"
        assert "INFO: task changed STEP-018 -> STEP-019; reset phase checkmarks" in r_switch.stderr, r_switch.stderr
        st_s19 = json.loads(invoke(s19, ["status", "--json"]).stdout)["baton"]
        assert st_s19["task"] == "STEP-019"
        assert st_s19["completed_phases"] == [], st_s19
        assert st_s19["skipped_phases"] == {}, st_s19
        assert st_s19["retry_round"] == 0, st_s19
        assert st_s19["fresh_review_required"] is False, st_s19
        assert st_s19["last_receipt"] is None, st_s19
        assert st_s19["evidence"] == {"skills_loaded": []}, st_s19

        # 7c. --protected-diff PASS requires valid fresh check_protected_diff.py receipt
        r_nopd = invoke(s19, ["release", "--agent", "a1", "--track", "full", "--protected-diff", "PASS"])
        assert r_nopd.returncode == 3 and "--protected-diff-receipt" in r_nopd.stdout, r_nopd.stdout

        wrong_pd = root / "wrong-pd.json"
        wrong_pd.write_text(json.dumps({
            "version": 1, "command": ["echo", "ok"], "cwd": str(s19), "exit_code": 0,
            "head": s19_head, "status_porcelain": [], "dirty_hashes": {}, "output_sha256": "0" * 64,
        }) + "\n", encoding="utf-8")
        r_wrongpd = invoke(s19, [
            "release", "--agent", "a1", "--track", "full", "--protected-diff", "PASS",
            "--protected-diff-receipt", str(wrong_pd),
        ])
        assert r_wrongpd.returncode == 3 and "check_protected_diff.py" in r_wrongpd.stdout, r_wrongpd.stdout

        good_pd = root / "good-pd.json"
        good_pd.write_text(json.dumps({
            "version": 1, "command": ["python3", "scripts/check_protected_diff.py"],
            "cwd": str(s19), "exit_code": 0, "head": s19_head,
            "status_porcelain": [], "dirty_hashes": {}, "output_sha256": "d" * 64,
        }) + "\n", encoding="utf-8")
        r_goodpd = invoke(s19, [
            "release", "--agent", "a1", "--track", "full", "--protected-diff", "PASS",
            "--protected-diff-receipt", str(good_pd),
        ])
        assert r_goodpd.returncode == 0, f"{r_goodpd.stdout} {r_goodpd.stderr}"

        # 7d. --tdd-red-receipt rejects JAVA_HOME env failure and accepts real test/compile RED
        env_log = root / "tdd-env.log"
        env_log.write_text("ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.\n", encoding="utf-8")
        env_rc = root / "tdd-env.json"
        env_rc.write_text(json.dumps({
            "version": 1, "command": ["./gradlew", "test"], "cwd": str(s19), "exit_code": 1,
            "head": s19_head, "status_porcelain": [], "dirty_hashes": {},
            "log_path": str(env_log), "output_sha256": "e" * 64,
        }) + "\n", encoding="utf-8")
        r_envred = invoke(s19, [
            "release", "--agent", "a1", "--track", "full",
            "--tdd-red", "./gradlew test", "--tdd-red-receipt", str(env_rc),
        ])
        assert r_envred.returncode == 3 and "JAVA_HOME" in r_envred.stdout, r_envred.stdout

        real_log = root / "tdd-real.log"
        real_log.write_text("FAILED tests/test_math.py::test_add - AssertionError: assert 3 == 4\n", encoding="utf-8")
        real_rc = root / "tdd-real.json"
        real_rc.write_text(json.dumps({
            "version": 1, "command": ["pytest", "tests/test_math.py"], "cwd": str(s19), "exit_code": 1,
            "head": s19_head, "status_porcelain": [], "dirty_hashes": {},
            "log_path": str(real_log), "output_sha256": "f" * 64,
        }) + "\n", encoding="utf-8")
        r_realred = invoke(s19, [
            "release", "--agent", "a1", "--track", "full",
            "--tdd-red", "pytest tests/test_math.py", "--tdd-red-receipt", str(real_rc),
        ])
        assert r_realred.returncode == 0, f"{r_realred.stdout} {r_realred.stderr}"
        st_red = json.loads(invoke(s19, ["status", "--json"]).stdout)["baton"]
        assert st_red["evidence"]["tdd_red_exit"] == 1, st_red
        assert st_red["evidence"]["tdd_red_receipt"] == str(real_rc), st_red

        # 8. Step 35: Task ID visibility, --expect-task, 3/3b/4->7 missing 5+6, --complete 0, --design-review file check
        s35 = root / "step35"
        s35.mkdir()
        git_ok(s35, ["init", "-b", "main"])
        git_ok(s35, ["config", "user.email", "test@example.local"])
        git_ok(s35, ["config", "user.name", "Test"])
        (s35 / "AGENTS.md").write_text("# AGENTS\n", encoding="utf-8")
        (s35 / "docs" / "designs").mkdir(parents=True)
        (s35 / "docs" / "designs" / "d.md").write_text("# Design\n", encoding="utf-8")
        (s35 / "docs" / "reviews").mkdir(parents=True)
        (s35 / "docs" / "reviews" / "step35-design-review-3b.md").write_text("# Review 3b\nApproved.\n", encoding="utf-8")
        (s35 / "plans").mkdir()
        (s35 / "plans" / "p.md").write_text("# Plan\n", encoding="utf-8")
        commit_all(s35, "init s35")

        # 8a. --complete 0 marks 0✓ cleanly and Task: UNCLAIMED shown when no task set
        r_c0 = invoke(s35, ["release", "--agent", "a1", "--track", "full", "--phase", "1", "--complete", "0", "--next", "/sdlc-plan"])
        assert r_c0.returncode == 0, f"{r_c0.stdout} {r_c0.stderr}"
        t_c0 = invoke(s35, ["next"]).stdout
        assert "Task: UNCLAIMED | Progress: [0✓ 1▶" in t_c0, t_c0
        assert "Baton: " in t_c0, t_c0

        # 8b. Claim STEP-019 -> Task: STEP-019 visible; --expect-task mismatch exits 3, match exits 0
        assert invoke(s35, ["claim", "--agent", "a1", "--task", "STEP-019", "--track", "full", "--phase", "3"]).returncode == 0
        t_s19_next = invoke(s35, ["next"]).stdout
        t_s19_stat = invoke(s35, ["status"]).stdout
        assert "Task: STEP-019 | Progress:" in t_s19_next, t_s19_next
        assert "Task: STEP-019 | Progress:" in t_s19_stat, t_s19_stat
        r_mm_next = invoke(s35, ["next", "--expect-task", "STEP-020"])
        assert r_mm_next.returncode == 3 and "task mismatch" in r_mm_next.stderr, r_mm_next.stderr
        r_mm_stat = invoke(s35, ["status", "--expect-task", "STEP-020", "--json"])
        assert r_mm_stat.returncode == 3 and json.loads(r_mm_stat.stdout)["task_mismatch"] is True, r_mm_stat.stdout
        assert invoke(s35, ["next", "--expect-task", "STEP-019"]).returncode == 0

        # 8c. Missing --design-review file exits 3; placeholder exits 3; real file passes
        r_miss_dr = invoke(s35, ["release", "--agent", "a1", "--track", "full", "--phase", "3b", "--design-review", "docs/reviews/missing-3b.md"])
        assert r_miss_dr.returncode == 3 and "not found" in r_miss_dr.stdout, r_miss_dr.stdout
        r_ph_dr = invoke(s35, ["release", "--agent", "a1", "--track", "full", "--phase", "3b", "--design-review", "self"])
        assert r_ph_dr.returncode == 3, r_ph_dr.stdout
        assert invoke(s35, ["release", "--agent", "a1", "--track", "full", "--phase", "3", "--complete", "1", "--spec", "docs/designs/d.md"]).returncode == 0
        assert invoke(s35, ["release", "--agent", "a1", "--track", "full", "--phase", "4", "--complete", "3b", "--design-review", "docs/reviews/step35-design-review-3b.md", "--plan", "plans/p.md"]).returncode == 0

        # 8d. Jumping 4 -> 7 without 5 (TDD) and 6 (QA) exits 3 naming BOTH 5 and 6
        r_4to7 = invoke(s35, ["release", "--agent", "a1", "--track", "full", "--phase", "7", "--next", "/sdlc-review"])
        assert r_4to7.returncode == 3, f"expected 3 on 4->7 jump, got {r_4to7.returncode}: {r_4to7.stdout}"
        assert "5 (TDD" in r_4to7.stdout and "6 (qa_receipt" in r_4to7.stdout, r_4to7.stdout

        # 9. Step 36: Baton-first precedence over unchecked plan checkboxes + empty-diff receipt refusal
        s36 = root / "step36"
        s36.mkdir()
        git_ok(s36, ["init", "-b", "main"])
        git_ok(s36, ["config", "user.email", "test@example.local"])
        git_ok(s36, ["config", "user.name", "Test"])
        (s36 / "AGENTS.md").write_text("# A\n", encoding="utf-8")
        (s36 / "CONSTRAINTS.md").write_text("# C\n", encoding="utf-8")
        (s36 / "GLOSSARY.md").write_text("# G\n", encoding="utf-8")
        (s36 / "triage").mkdir()
        (s36 / "triage" / "T-1.md").write_text("status: approved\n", encoding="utf-8")
        (s36 / "docs" / "designs").mkdir(parents=True)
        (s36 / "docs" / "designs" / "d.md").write_text("# Design\n\n## Review Revisions\nDone.\n", encoding="utf-8")
        (s36 / "plans").mkdir()
        (s36 / "plans" / "step-020.md").write_text("- [ ] pending check\n- [ ] second check\n", encoding="utf-8")
        commit_all(s36, "init s36")
        s36_head = git_ok(s36, ["rev-parse", "HEAD"])

        # 9a. No baton + unchecked plan lines -> still heuristic Phase 5
        d_s36_h = next_json(s36)
        assert d_s36_h["source"] == "heuristic" and d_s36_h["phase"] == "5", d_s36_h

        # 9b. Baton at active_phase=7 (no next_command!) + unchecked plan lines -> baton 7▶, Fresh session: yes, advisory note
        (s36 / DEFAULT_STATE_DIR).mkdir()
        (s36 / DEFAULT_STATE_DIR / "main.json").write_text(json.dumps({
            "schema_version": 2, "branch": "main", "holder": None,
            "active_phase": "7", "track": "full", "task": "STEP-020",
            "completed_phases": ["1", "3", "3b", "4", "5", "6"],
            "fresh_review_required": True, "retry_round": 0,
            "evidence": {"skills_loaded": []},
            "updated_at": "2027-01-01T00:00:00+00:00",
        }), encoding="utf-8")
        t_s36_b = invoke(s36, ["next"]).stdout
        assert "Source: baton" in t_s36_b and "7▶" in t_s36_b and "Fresh session: yes" in t_s36_b, t_s36_b
        assert "Note: 2 unchecked checkbox(es) remain in plans/step-020.md" in t_s36_b, t_s36_b
        d_s36_b = next_json(s36)
        assert d_s36_b["source"] == "baton" and d_s36_b["phase"] == "7" and d_s36_b["unchecked_plan_items"] == 2, d_s36_b

        # 9c. Empty-diff --protected-diff-receipt -> exit 3 with clear refusal
        ed_log = root / "empty-pd.log"
        ed_log.write_text("INSPECTED_FILES: 0\nCODE_PROTECTED_VERDICT: PASS (0 issues)\nWARN: empty diff (0 files inspected)\n", encoding="utf-8")
        ed_rc = root / "empty-pd.json"
        ed_rc.write_text(json.dumps({
            "version": 1, "command": ["python3", "scripts/check_protected_diff.py", "--head"],
            "cwd": str(s36), "exit_code": 0, "head": s36_head,
            "status_porcelain": [], "dirty_hashes": {},
            "log_path": str(ed_log), "output_sha256": "0" * 64,
        }) + "\n", encoding="utf-8")
        r_ed = invoke(s36, [
            "release", "--agent", "a1", "--track", "full",
            "--protected-diff", "PASS", "--protected-diff-receipt", str(ed_rc),
        ])
        assert r_ed.returncode == 3 and "empty diff" in r_ed.stdout and "--head" in r_ed.stdout, r_ed.stdout

        # 10. Numbered alias progression, intra-phase 3b/7 fresh_review_required preservation, fb phase, and footer hint
        al = root / "alias-repo"
        al.mkdir()
        subprocess.run(["git", "-C", str(al), "init", "-q"], check=True)
        subprocess.run(["git", "-C", str(al), "config", "user.email", "t@example.com"], check=True)
        subprocess.run(["git", "-C", str(al), "config", "user.name", "T"], check=True)
        (al / "README.md").write_text("hi\n", encoding="utf-8")
        subprocess.run(["git", "-C", str(al), "add", "-A"], check=True)
        subprocess.run(["git", "-C", str(al), "commit", "-q", "-m", "init"], check=True)

        # 10a. 3b-1 -> 3b-2 via alias tokens (with and without leading '/')
        assert invoke(al, ["claim", "--agent", "arch", "--phase", "/sdlc-3b-1", "--track", "full", "--task", "AL-1"]).returncode == 0
        r_3b1 = invoke(al, ["release", "--agent", "arch", "--phase", "/sdlc-3b-1", "--next", "sdlc-3b-2", "--fresh-review"])
        assert r_3b1.returncode == 0, r_3b1.stdout + r_3b1.stderr
        d_3b2 = next_json(al)
        assert d_3b2["next_command"] == "/sdlc-3b-2" and d_3b2["fresh_session"] is True, d_3b2
        t_3b2 = invoke(al, ["next"]).stdout
        assert "Codex: $sdlc-3b-2" in t_3b2 and "Devin: @sdlc-3b-2" in t_3b2 and 'Fallback: "run skill sdlc-3b-2"' in t_3b2, t_3b2

        # 10b. 3b-4 -> 4-1 with --complete 3b clears fresh_review_required
        (al / "review.md").write_text("# Design Review\nStatus: Approved\n", encoding="utf-8")
        assert invoke(al, ["claim", "--agent", "arch", "--phase", "sdlc-3b-4", "--force"]).returncode == 0
        r_3b4 = invoke(al, ["release", "--agent", "arch", "--phase", "sdlc-3b-4", "--complete", "3b", "--design-review", "review.md", "--next", "/sdlc-4-1"])
        assert r_3b4.returncode == 0, r_3b4.stdout + r_3b4.stderr
        b_3b4 = json.loads((al / ".sdlc-state" / f"{next_json(al)['branch']}.json").read_text(encoding="utf-8"))
        assert b_3b4["fresh_review_required"] is False and b_3b4["next_command"] == "/sdlc-4-1", b_3b4

        # 10c. 7-1 -> 7-2 and 7-2 -> 7b (even if --complete 7 is accidentally passed!) keep fresh_review_required=True
        assert invoke(al, ["claim", "--agent", "rev", "--phase", "sdlc-7-1", "--force"]).returncode == 0
        r_71 = invoke(al, ["release", "--agent", "rev", "--phase", "sdlc-7-1", "--next", "/sdlc-7-2", "--fresh-review"])
        assert r_71.returncode == 0 and next_json(al)["next_command"] == "/sdlc-7-2" and next_json(al)["fresh_session"] is True
        assert invoke(al, ["claim", "--agent", "rev", "--phase", "sdlc-7-2", "--force"]).returncode == 0
        r_7b = invoke(al, ["release", "--agent", "rev", "--phase", "sdlc-7-2", "--complete", "7", "--next", "/sdlc-7b"])
        assert r_7b.returncode == 0, r_7b.stdout + r_7b.stderr
        d_7b = next_json(al)
        b_7b = json.loads((al / ".sdlc-state" / f"{d_7b['branch']}.json").read_text(encoding="utf-8"))
        assert b_7b["fresh_review_required"] is True and d_7b["next_command"] == "/sdlc-7b", (b_7b, d_7b)
        r_73 = invoke(al, ["release", "--agent", "rev", "--phase", "sdlc-7-2", "--next", "/sdlc-7-3", "--fresh-review"])
        assert r_73.returncode == 0 and next_json(al)["next_command"] == "/sdlc-7-3" and next_json(al)["fresh_session"] is True
        # Exiting review via --next without --complete 7 must NOT clear fresh_review_required
        r_7_no_comp = invoke(al, ["release", "--agent", "rev", "--phase", "sdlc-7-2", "--next", "/sdlc-8-1"])
        assert r_7_no_comp.returncode == 0
        b_7nc = json.loads((al / ".sdlc-state" / f"{next_json(al)['branch']}.json").read_text(encoding="utf-8"))
        assert b_7nc["fresh_review_required"] is True, b_7nc

        # 10d. 9-2 -> fb-1 -> fb-2 -> fb-3 -> 1-1 (ISS-009: tracks 'fb' phase & advances active_phase on --complete fb)
        assert invoke(al, ["claim", "--agent", "sre", "--phase", "sdlc-9-2", "--force"]).returncode == 0
        for cur, nxt in (("sdlc-9-2", "/sdlc-fb-1"), ("sdlc-fb-1", "/sdlc-fb-2"), ("sdlc-fb-2", "/sdlc-fb-3")):
            r_fb = invoke(al, ["release", "--agent", "sre", "--phase", cur, "--next", nxt])
            assert r_fb.returncode == 0, f"{cur}->{nxt}: {r_fb.stdout}{r_fb.stderr}"
            assert next_json(al)["next_command"] == nxt, next_json(al)
        b_fb = json.loads((al / ".sdlc-state" / f"{next_json(al)['branch']}.json").read_text(encoding="utf-8"))
        assert b_fb["active_phase"] == "fb", b_fb
        r_fb_done = invoke(al, ["release", "--agent", "sre", "--phase", "sdlc-fb-3", "--next", "/sdlc-1-1", "--complete", "fb"])
        assert r_fb_done.returncode == 0, f"{r_fb_done.stdout}{r_fb_done.stderr}"
        b_fb_done = json.loads((al / ".sdlc-state" / f"{next_json(al)['branch']}.json").read_text(encoding="utf-8"))
        assert "fb" in b_fb_done["completed_phases"] and b_fb_done["active_phase"] == "1", b_fb_done

        # 10f. ISS-005: 0-4 -> 1-1 with --complete 0 renders 0✓ and advances active_phase to "1"
        assert invoke(al, ["claim", "--agent", "fnd", "--phase", "sdlc-0-4", "--force"]).returncode == 0
        r_0_done = invoke(al, ["release", "--agent", "fnd", "--phase", "sdlc-0-4", "--next", "/sdlc-1-1", "--complete", "0"])
        assert r_0_done.returncode == 0, f"{r_0_done.stdout}{r_0_done.stderr}"
        d_0 = next_json(al)
        assert d_0["phase"] == "1" and "0✓" in d_0["progress_strip"] and "1▶" in d_0["progress_strip"], d_0

        # 10e. Unknown active_phase with next_command="/sdlc-5-3" resolves to phase "5", not "1"
        b_path = al / ".sdlc-state" / f"{next_json(al)['branch']}.json"
        b_obj = json.loads(b_path.read_text(encoding="utf-8"))
        b_obj["active_phase"] = None
        b_obj["next_command"] = "/sdlc-5-3"
        b_path.write_text(json.dumps(b_obj, indent=2) + "\n", encoding="utf-8")
        assert next_json(al)["phase"] == "5", next_json(al)

    print("HANDOFF_SELF_TEST: PASS")
    return 0


def build_parser():
    common = argparse.ArgumentParser(add_help=False)
    common.add_argument("--state-dir", default=DEFAULT_STATE_DIR, help="directory for branch baton files")
    common.add_argument("--json", action="store_true", help="emit JSON output")

    ap = argparse.ArgumentParser(description=__doc__, parents=[common])
    ap.add_argument("--self-test", action="store_true", help="run stdlib self-tests inside $TMPDIR")
    sub = ap.add_subparsers(dest="command")

    p_claim = sub.add_parser("claim", parents=[common], help="claim the current branch baton (refuses dirty tree; exit 3 unless --force)")
    p_claim.add_argument("--agent", required=True, help="freeform agent label (e.g., t3:codex)")
    p_claim.add_argument("--phase", type=_argparse_phase_token, help="active SDLC phase (0-9, 3b, fb, or sdlc-* alias)")
    p_claim.add_argument("--track", choices=("fast", "full"), help="workflow track")
    p_claim.add_argument("--task", help="task identifier")
    p_claim.add_argument("--ttl-minutes", type=int, default=120, help="claim TTL in minutes (default: 120)")
    p_claim.add_argument("--force", action="store_true", help="override dirty tree or foreign active claim")

    p_rel = sub.add_parser("release", parents=[common], help="release the current branch baton (warns on dirty tree; exit 0)")
    p_rel.add_argument("--agent", required=True, help="agent label releasing the baton")
    p_rel.add_argument("--phase", type=_argparse_phase_token, help="handoff SDLC phase (0-9, 3b, fb, or sdlc-* alias)")
    p_rel.add_argument("--track", choices=("fast", "full"), help="workflow track (preserves existing baton track if omitted)")
    p_rel.add_argument("--retry-round", type=int, choices=(0, 1, 2), help="bounded auto-retry round (0-2)")
    p_rel.add_argument("--receipt", help="last verification receipt path")
    p_rel.add_argument("--next", help="next command for incoming agent")
    p_rel.add_argument("--fresh-review", action="store_true", help="require fresh-context review next")
    p_rel.add_argument("--note", help="brief handoff note")
    p_rel.add_argument("--complete", action="append", type=_argparse_phase_token, help="mark a completed phase or alias (repeatable)")
    p_rel.add_argument("--skip", action="append", type=_argparse_phase_token, help="explicitly skip a phase or alias (repeatable; requires --skip-reason)")
    p_rel.add_argument("--skip-reason", help="reason for --skip or --force-skip-gate")
    p_rel.add_argument("--spec", help="spec/design doc path (Phase 3 evidence)")
    p_rel.add_argument("--design-review", help="design review receipt/status (Phase 3b evidence)")
    p_rel.add_argument("--plan", help="task plan path (Phase 4 evidence)")
    p_rel.add_argument("--tdd-red", help="failing-first TDD test command")
    p_rel.add_argument("--tdd-red-exit", type=int, help="exit code of failing-first TDD command (must be non-zero)")
    p_rel.add_argument("--tdd-red-receipt", help="prove_run.py receipt JSON for TDD RED (rejects exit 0 and env-failure logs)")
    p_rel.add_argument("--tdd-green", help="passing TDD test command")
    p_rel.add_argument("--tdd-green-exit", type=int, help="exit code of passing TDD command (must be 0)")
    p_rel.add_argument("--skip-tdd-reason", help="explicit rationale for skipping TDD RED->GREEN (e.g., docs-only)")
    p_rel.add_argument("--protected-diff", choices=("PASS", "FAIL"), help="protected-diff check verdict")
    p_rel.add_argument("--protected-diff-receipt", help="fresh prove_run.py receipt JSON from check_protected_diff.py (required for PASS)")
    p_rel.add_argument("--merge-evidence", help="path to MERGE_EVIDENCE.md")
    p_rel.add_argument("--skill-loaded", action="append", help="record a loaded skill name (repeatable)")
    p_rel.add_argument("--skip-gate-reason", help="explicit rationale for skipping QA/Phase 7 gate")
    p_rel.add_argument("--force-skip-gate", action="store_true", help="override transition gate with explicit --skip-reason")
    p_rel.add_argument("--force", action="store_true", help="release even if held by another agent")

    p_status = sub.add_parser("status", parents=[common], help="read-only baton status for current branch")
    p_status.add_argument("--expect-task", help="exit 3 with WARN if baton task differs from expected ID")
    p_next = sub.add_parser("next", parents=[common], help="read-only state detector: suggest next phase/command and 1/2/3 choices")
    p_next.add_argument("--expect-task", help="exit 3 with WARN if baton task differs from expected ID")

    p_clear = sub.add_parser("clear", parents=[common], help="remove current branch baton file")
    p_clear.add_argument("--force", action="store_true", help="remove even if an active claim exists")
    return ap


def main(argv=None):
    ap = build_parser()
    args = ap.parse_args(sys.argv[1:] if argv is None else argv)
    if args.self_test:
        return run_self_test()
    cwd = Path.cwd()
    if args.command == "claim":
        return cmd_claim(args, cwd)
    if args.command == "release":
        return cmd_release(args, cwd)
    if args.command == "status":
        return cmd_status(args, cwd)
    if args.command == "next":
        return cmd_next(args, cwd)
    if args.command == "clear":
        return cmd_clear(args, cwd)
    ap.print_help()
    return 2


if __name__ == "__main__":
    sys.exit(main())
