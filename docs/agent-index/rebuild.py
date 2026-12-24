#!/usr/bin/env python3
"""Deterministic AI-agent indexer for Dairy Sathi PRD, specs, and 50-phase plan.

Parses canonical Markdown under docs/prd/ (77 files) and docs/plan/ (13 files),
strictly excluding docs/sources/ (raw historical PWA dump). Outputs compact JSON
indexes in docs/agent-index/ and optionally builds graphify-out/.

Usage:
  python3 docs/agent-index/rebuild.py
  python3 docs/agent-index/rebuild.py --with-graph
"""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import subprocess
import sys
from collections import Counter, defaultdict
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[2]
PRD_DIR = ROOT / "docs" / "prd"
PLAN_DIR = ROOT / "docs" / "plan"
TRACK_DIR = PLAN_DIR / "implementation-plan"
OUT_DIR = Path(__file__).resolve().parent
GRAPH_DIR = ROOT / "graphify-out"

INDEX_SCHEMA_VERSION = "1.0.0"

SOURCE_PREFIX_RE = re.compile(
    r"^(core|data|domain|presentation|di|ui|feature)/"
)
PHASE_TOKEN_RE = re.compile(r"(\d{1,2})(?:\s*[–-]\s*(\d{1,2}))?")
STEP_NUM_RE = re.compile(r"Step\s+(\d{3})", re.IGNORECASE)
LINK_RE = re.compile(r"\[([^\]]+)\]\(([^)]+)\)")
HEADING_RE = re.compile(r"^(#{1,6})\s+(.*)$")
ADR_RE = re.compile(r"\bADR-(0[1-9]|10)\b")


def rel_posix(path: Path) -> str:
    return path.resolve().relative_to(ROOT).as_posix()


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def clean_md(text: str) -> str:
    text = LINK_RE.sub(r"\1", text)
    text = text.replace("**", "").replace("__", "").replace("`", "")
    return re.sub(r"\s+", " ", text).strip()


def expand_num_ranges(raw: str, max_val: int) -> list[int]:
    if not raw or raw.strip().lower().startswith("none") or "post-v1" in raw.lower():
        return []
    cleaned = re.sub(r"\([^)]*\)", "", raw)
    cleaned = cleaned.replace("Phases", "").replace("Phase", "")
    nums: list[int] = []
    for m in PHASE_TOKEN_RE.finditer(cleaned):
        start = int(m.group(1))
        end = int(m.group(2)) if m.group(2) else start
        if 1 <= start <= max_val and 1 <= end <= max_val and start <= end:
            for n in range(start, end + 1):
                if n not in nums:
                    nums.append(n)
    return nums


def normalize_target_path(raw: str) -> str | None:
    s = raw.strip().strip("`").strip()
    if not s or s.lower() in {"none", "n/a", "tbd"}:
        return None
    s = re.sub(r"\s*\([^)]*\)\s*$", "", s).strip()
    s = re.sub(r"^updates to\s+.*$", "", s, flags=re.IGNORECASE).strip()
    s = re.sub(r"^all\s+.*$", "", s, flags=re.IGNORECASE).strip()
    if not s or " " in s and not s.startswith("app/"):
        return None
    if re.fullmatch(r"[\d–\-]+", s):
        return None
    s = s.rstrip(".,;")
    if SOURCE_PREFIX_RE.match(s):
        return f"app/src/main/java/com/dairysathi/app/{s}"
    return s


def split_target_paths(raw: str) -> list[str]:
    if not raw:
        return []
    parts: list[str] = []
    buf: list[str] = []
    brace = 0
    paren = 0
    for ch in raw:
        if ch == "{":
            brace += 1
        elif ch == "}":
            brace = max(0, brace - 1)
        elif ch == "(":
            paren += 1
        elif ch == ")":
            paren = max(0, paren - 1)
        if ch == "," and brace == 0 and paren == 0:
            parts.append("".join(buf))
            buf = []
        else:
            buf.append(ch)
    if buf:
        parts.append("".join(buf))

    out: list[str] = []
    for p in parts:
        raw_p = p.strip()
        # Extract backticked path tokens when wrapped in prose (e.g. "Targeted adjustments in `presentation/**`")
        if "`" in raw_p:
            bt_tokens = re.findall(r"`([^`]+)`", raw_p)
            for tok in bt_tokens:
                norm = normalize_target_path(tok)
                if norm and norm not in out:
                    out.append(norm)
            continue
        norm = normalize_target_path(raw_p)
        if norm and norm not in out:
            out.append(norm)
    return out


def parse_headings(lines: list[str]) -> list[dict[str, Any]]:
    raw: list[tuple[int, int, str]] = []
    in_fence = False
    for idx, line in enumerate(lines, start=1):
        stripped = line.strip()
        if stripped.startswith("```"):
            in_fence = not in_fence
            continue
        if in_fence:
            continue
        m = HEADING_RE.match(line)
        if m:
            raw.append((idx, len(m.group(1)), clean_md(m.group(2))))

    headings: list[dict[str, Any]] = []
    total = len(lines)
    for i, (start, level, title) in enumerate(raw):
        end = total
        for next_start, next_level, _ in raw[i + 1 :]:
            if next_level <= level:
                end = next_start - 1
                break
        headings.append(
            {
                "level": level,
                "text": title,
                "start_line": start,
                "end_line": end,
            }
        )
    return headings


def collect_canonical_files() -> list[Path]:
    files = sorted(PRD_DIR.rglob("*.md")) + sorted(PLAN_DIR.rglob("*.md"))
    return [p for p in files if p.is_file()]


def parse_spec_docs(all_files: list[Path]) -> tuple[list[dict[str, Any]], list[dict[str, Any]]]:
    specs: list[dict[str, Any]] = []
    modules: list[dict[str, Any]] = []

    mod_dirs = sorted(d for d in PRD_DIR.iterdir() if d.is_dir() and re.match(r"^\d{2}-", d.name))
    mod_map: dict[str, dict[str, Any]] = {}
    for d in mod_dirs:
        mod_num = d.name.split("-", 1)[0]
        readme = d / "README.md"
        title = d.name
        if readme.exists():
            first = readme.read_text(encoding="utf-8").splitlines()[0]
            title = clean_md(first.lstrip("#").strip())
        entry = {
            "module": mod_num,
            "folder": d.name,
            "path": rel_posix(readme) if readme.exists() else rel_posix(d),
            "title": title,
            "specs": [],
        }
        modules.append(entry)
        mod_map[mod_num] = entry

    for p in all_files:
        rpath = rel_posix(p)
        if rpath.startswith("docs/plan/implementation-plan/track-"):
            continue
        txt = p.read_text(encoding="utf-8")
        lines = txt.splitlines()
        headings = parse_headings(lines)
        title = headings[0]["text"] if headings else p.stem

        doc_id = p.stem
        kind = "doc"
        module_num: str | None = None
        if rpath == "docs/prd/README.md":
            doc_id = "prd-index"
            kind = "index"
        elif rpath == "docs/prd/SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md":
            doc_id = "conflict-matrix"
            kind = "matrix"
        elif rpath == "docs/plan/implementation-plan/README.md":
            doc_id = "plan-index"
            kind = "index"
        elif rpath == "docs/plan/IMPLEMENTATION_ROADMAP.md":
            doc_id = "roadmap"
            kind = "plan"
        elif rpath == "docs/plan/PRD_TSD_SYNTHESIS_PLAN.md":
            doc_id = "synthesis-plan"
            kind = "plan"
        elif p.parent.parent == PRD_DIR:
            m_mod = re.match(r"^(\d{2})-", p.parent.name)
            if m_mod:
                module_num = m_mod.group(1)
            if p.name == "README.md":
                doc_id = f"module:{module_num}"
                kind = "module-index"
            else:
                m_spec = re.match(r"^(\d+\.\d+)-", p.name)
                if m_spec:
                    doc_id = m_spec.group(1)
                    kind = "prd-spec"
                    if module_num in mod_map:
                        mod_map[module_num]["specs"].append(doc_id)

        adrs = sorted({f"ADR-{m}" for m in ADR_RE.findall(txt)})
        specs.append(
            {
                "id": doc_id,
                "kind": kind,
                "module": module_num,
                "path": rpath,
                "title": title,
                "lines": len(lines),
                "words": len(txt.split()),
                "headings": headings,
                "adrs": adrs,
                "implementing_phases": [],
            }
        )

    for m in modules:
        m["specs"].sort(key=lambda s: tuple(int(x) for x in s.split(".")))

    return specs, modules


def resolve_spec_links(raw: str, base_file: Path) -> list[str]:
    spec_ids: list[str] = []
    for label, target in LINK_RE.findall(raw):
        target_clean = target.split("#", 1)[0]
        if target_clean.endswith(".md"):
            resolved = (base_file.parent / target_clean).resolve()
            m_spec = re.match(r"^(\d+\.\d+)-", resolved.name)
            if m_spec and m_spec.group(1) not in spec_ids:
                spec_ids.append(m_spec.group(1))
            continue
        for m_num in re.findall(r"\b(\d{1,2}\.\d+)\b", label):
            if m_num not in spec_ids:
                spec_ids.append(m_num)
    return spec_ids


def parse_tracks_and_phases() -> tuple[list[dict[str, Any]], list[dict[str, Any]], list[dict[str, Any]]]:
    tracks: list[dict[str, Any]] = []
    phases: list[dict[str, Any]] = []
    all_steps: list[dict[str, Any]] = []

    for tf in sorted(TRACK_DIR.glob("track-*.md")):
        rpath = rel_posix(tf)
        lines = tf.read_text(encoding="utf-8").splitlines()
        total_lines = len(lines)
        title = clean_md(lines[0].lstrip("#").strip()) if lines else tf.stem
        m_trk = re.match(r"^track-(\d{2})-phases-(\d{2})-(\d{2})-", tf.name)
        trk_num = m_trk.group(1) if m_trk else "00"
        p_start = int(m_trk.group(2)) if m_trk else 0
        p_end = int(m_trk.group(3)) if m_trk else 0

        phase_heads = [
            (i, int(m.group(1)), clean_md(m.group(2)))
            for i, line in enumerate(lines)
            if (m := re.match(r"^## Phase (\d{2})\s+[—–-]\s+(.*)$", line))
        ]
        trk_phases: list[int] = []
        trk_steps: list[int] = []

        for idx, (start_i, p_num, p_title) in enumerate(phase_heads):
            end_i = phase_heads[idx + 1][0] - 1 if idx + 1 < len(phase_heads) else total_lines - 1
            block = lines[start_i : end_i + 1]
            # Trim trailing horizontal rule / blank lines cleanly
            while end_i > start_i and (lines[end_i].strip() in {"", "---"}):
                end_i -= 1
            block = lines[start_i : end_i + 1]
            block_text = "\n".join(block)

            meta_line1 = next((l for l in block if l.startswith("- **Track:**")), "")
            meta_line2 = next((l for l in block if l.startswith("- **Parallelizable With:**")), "")
            spec_line = next((l for l in block if l.startswith("- **PRD Specs:**")), "")
            pkg_line = next((l for l in block if l.startswith("- **Primary Packages:**")), "")
            obj_line = next((l for l in block if l.startswith("**Objective:**")), "")
            gate_line = next(
                (l for l in block if re.match(r"^\*\*Phase \d{2} Exit Gate:\*\*", l)), ""
            )
            guard_line = next((l for l in block if l.startswith("**Key Guardrails:**")), "")

            def field_between(line: str, start_key: str, end_keys: list[str]) -> str:
                m = re.search(rf"\*\*{re.escape(start_key)}\*\*\s*(.*)$", line)
                if not m:
                    return ""
                val = m.group(1)
                for ek in end_keys:
                    pos = val.find(f"· **{ek}**")
                    if pos != -1:
                        val = val[:pos]
                return clean_md(val.strip(" ·"))

            layer = field_between(meta_line1, "Layer:", ["Depends On:", "Unlocks:"])
            deps_raw = field_between(meta_line1, "Depends On:", ["Unlocks:"])
            unlocks_raw = field_between(meta_line1, "Unlocks:", [])
            parallel_raw = field_between(meta_line2, "Parallelizable With:", ["Effort Band:"])
            effort_raw = field_between(meta_line2, "Effort Band:", [])
            prd_specs = resolve_spec_links(spec_line, tf)
            adrs = sorted({f"ADR-{m}" for m in ADR_RE.findall(block_text)})

            step_heads = [
                (off, int(m.group(1)), clean_md(m.group(2)))
                for off, l in enumerate(block)
                if (m := re.match(r"^- \*\*Step (\d{3})\s+[—–-]\s+(.*)\*\*\s*$", l))
            ]
            steps_for_phase: list[dict[str, Any]] = []
            for s_idx, (s_off, s_num, s_title) in enumerate(step_heads):
                s_end_off = (
                    step_heads[s_idx + 1][0] - 1
                    if s_idx + 1 < len(step_heads)
                    else len(block) - 1
                )
                # Stop before Exit Gate line
                for k in range(s_off + 1, s_end_off + 1):
                    if re.match(r"^\*\*Phase \d{2} Exit Gate:\*\*", block[k]):
                        s_end_off = k - 1
                        break
                while s_end_off > s_off and block[s_end_off].strip() == "":
                    s_end_off -= 1
                s_block = block[s_off : s_end_off + 1]

                action_lines: list[str] = []
                target_raw = ""
                s_deps_raw = ""
                accept_raw = ""
                in_action = False
                for sl in s_block[1:]:
                    if sl.startswith("  - **Action:**"):
                        action_lines.append(sl.split("**Action:**", 1)[1].strip())
                        in_action = True
                    elif sl.startswith("  - **Target Path(s):**"):
                        target_raw = sl.split("**Target Path(s):**", 1)[1].strip()
                        in_action = False
                    elif sl.startswith("  - **Depends On:**"):
                        s_deps_raw = sl.split("**Depends On:**", 1)[1].strip()
                        in_action = False
                    elif sl.startswith("  - **Acceptance Check:**"):
                        accept_raw = sl.split("**Acceptance Check:**", 1)[1].strip()
                        in_action = False
                    elif in_action and sl.strip():
                        action_lines.append(sl.strip())

                action_full = " ".join(action_lines)
                action_preview = clean_md(action_full)
                if len(action_preview) > 220:
                    action_preview = action_preview[:217].rstrip() + "..."

                target_paths = split_target_paths(target_raw)
                s_deps = sorted({int(x) for x in STEP_NUM_RE.findall(s_deps_raw)})
                step_obj = {
                    "step": s_num,
                    "id": f"S{s_num:03d}",
                    "phase": p_num,
                    "phase_id": f"P{p_num:02d}",
                    "track": trk_num,
                    "file": rpath,
                    "start_line": start_i + s_off + 1,
                    "end_line": start_i + s_end_off + 1,
                    "title": s_title,
                    "action_preview": action_preview,
                    "target_paths": target_paths,
                    "target_raw": target_raw,
                    "depends_on": s_deps,
                    "acceptance": clean_md(accept_raw),
                    "prd_specs": prd_specs,
                    "_raw_text": "\n".join(s_block),
                }
                steps_for_phase.append(step_obj)
                all_steps.append(step_obj)
                trk_steps.append(s_num)

            trk_phases.append(p_num)
            phases.append(
                {
                    "phase": p_num,
                    "id": f"P{p_num:02d}",
                    "track": trk_num,
                    "file": rpath,
                    "start_line": start_i + 1,
                    "end_line": end_i + 1,
                    "title": p_title,
                    "layer": layer,
                    "depends_on": expand_num_ranges(deps_raw, 50),
                    "unlocks": expand_num_ranges(unlocks_raw, 50),
                    "parallelizable_with": parallel_raw,
                    "effort": effort_raw,
                    "prd_specs": prd_specs,
                    "adrs": adrs,
                    "primary_packages": clean_md(
                        pkg_line.split("**Primary Packages:**", 1)[1]
                        if "**Primary Packages:**" in pkg_line
                        else ""
                    ),
                    "objective": clean_md(
                        obj_line.split("**Objective:**", 1)[1]
                        if "**Objective:**" in obj_line
                        else ""
                    ),
                    "exit_gate": clean_md(
                        re.sub(r"^\*\*Phase \d{2} Exit Gate:\*\*\s*", "", gate_line)
                    ),
                    "guardrails": clean_md(
                        guard_line.split("**Key Guardrails:**", 1)[1]
                        if "**Key Guardrails:**" in guard_line
                        else ""
                    ),
                    "step_range": [steps_for_phase[0]["step"], steps_for_phase[-1]["step"]]
                    if steps_for_phase
                    else [],
                    "steps": [
                        {k: v for k, v in st.items() if k != "_raw_text"} for st in steps_for_phase
                    ],
                }
            )

        tracks.append(
            {
                "track": trk_num,
                "file": rpath,
                "title": title,
                "phase_range": [p_start, p_end],
                "phases": trk_phases,
                "step_range": [min(trk_steps), max(trk_steps)] if trk_steps else [],
                "lines": total_lines,
            }
        )

    phases.sort(key=lambda x: x["phase"])
    all_steps.sort(key=lambda x: x["step"])
    return tracks, phases, all_steps


def build_files_to_spec(all_steps: list[dict[str, Any]]) -> dict[str, list[dict[str, Any]]]:
    mapping: dict[str, list[dict[str, Any]]] = defaultdict(list)
    for st in all_steps:
        entry = {
            "phase": st["phase_id"],
            "step": st["id"],
            "file": st["file"],
            "start_line": st["start_line"],
            "end_line": st["end_line"],
            "title": st["title"],
            "prd_specs": st["prd_specs"],
        }
        for tp in st["target_paths"]:
            mapping[tp].append(entry)
    return dict(sorted(mapping.items()))


def parse_md_table_rows(path: Path) -> list[tuple[int, list[str]]]:
    rows: list[tuple[int, list[str]]] = []
    for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
        s = line.strip()
        if not s.startswith("|") or not s.endswith("|"):
            continue
        cells = [c.strip() for c in s.strip("|").split("|")]
        if all(re.match(r"^:?-{2,}:?$", c) for c in cells if c):
            continue
        rows.append((lineno, cells))
    return rows


def find_step_refs(all_steps: list[dict[str, Any]], pattern: str) -> list[dict[str, Any]]:
    rx = re.compile(pattern, re.IGNORECASE)
    hits: list[dict[str, Any]] = []
    for st in all_steps:
        if rx.search(st["_raw_text"]) or rx.search(st["target_raw"]):
            hits.append(
                {
                    "phase": st["phase_id"],
                    "step": st["id"],
                    "file": st["file"],
                    "start_line": st["start_line"],
                    "end_line": st["end_line"],
                }
            )
    return hits


def table_entity_pattern(tname: str) -> str:
    parts = [p for p in tname.split("_") if p]
    variants = [re.escape(tname)]
    # Exact PascalCase + singularized PascalCase Entity matching (e.g. vaccination_records -> VaccinationRecordEntity)
    if parts:
        pascal_full = "".join(p.capitalize() for p in parts)
        sing_parts = parts[:-1] + [parts[-1][:-1]] if parts[-1].endswith("s") and len(parts[-1]) > 2 else parts
        pascal_sing = "".join(p.capitalize() for p in sing_parts)
        for pv in {pascal_full, pascal_sing}:
            variants.append(rf"{re.escape(pv)}(?:Entity|Dao)?")
    return r"\b(?:" + "|".join(variants) + r")\b"


def build_symbols(
    modules: list[dict[str, Any]],
    tracks: list[dict[str, Any]],
    phases: list[dict[str, Any]],
    all_steps: list[dict[str, Any]],
) -> dict[str, Any]:
    # 1. ADRs from 1.5 (include track-header ADRs unclaimed by specific phases onto bare-1.5 phase)
    p_adr = PRD_DIR / "01-product-and-adrs" / "1.5-canonical-architecture-decision-records-adrs.md"
    track_adrs: dict[str, list[str]] = {}
    for tr in tracks:
        head = "\n".join((ROOT / tr["file"]).read_text(encoding="utf-8").splitlines()[:6])
        track_adrs[tr["track"]] = sorted({f"ADR-{m}" for m in ADR_RE.findall(head)})
    adrs: dict[str, Any] = {}
    for lineno, cells in parse_md_table_rows(p_adr):
        if len(cells) >= 5 and re.search(r"ADR-\d{2}", cells[0]):
            aid = re.search(r"ADR-\d{2}", cells[0]).group(0)
            phase_hits = [p["id"] for p in phases if aid in p["adrs"]]
            for tr in tracks:
                if aid not in track_adrs.get(tr["track"], []):
                    continue
                tr_phases = [p for p in phases if p["track"] == tr["track"]]
                if any(aid in p["adrs"] for p in tr_phases):
                    continue
                bare = [p for p in tr_phases if "1.5" in p["prd_specs"]]
                if bare and bare[0]["id"] not in phase_hits:
                    phase_hits.append(bare[0]["id"])
            phase_hits.sort(key=lambda pid: int(pid[1:]))
            adrs[aid] = {
                "area": clean_md(cells[1]),
                "choice": clean_md(cells[2]),
                "superseded": clean_md(cells[3]),
                "spec_file": rel_posix(p_adr),
                "line": lineno,
                "phases": phase_hits,
            }

    # 2. Alerts 1..23 from 6.2
    p_alert = PRD_DIR / "06-alerts-and-automation" / "6.2-canonical-23-alert-taxonomy-zero-id-collisions.md"
    alerts: dict[str, Any] = {}
    for lineno, cells in parse_md_table_rows(p_alert):
        if len(cells) >= 6 and re.match(r"^\*\*\d+\*\*$", cells[0]):
            num = int(cells[0].strip("*"))
            refs = find_step_refs(
                [s for s in all_steps if s["phase"] in {36, 37, 38}],
                rf"(?:\*\*{num}\s*\(|Alert\s+{num}\b)",
            )
            alerts[str(num)] = {
                "id": num,
                "category": clean_md(cells[1]),
                "name": clean_md(cells[2]),
                "trigger": clean_md(cells[3]),
                "dismissible": clean_md(cells[4]),
                "priority": clean_md(cells[5]),
                "spec_file": rel_posix(p_alert),
                "line": lineno,
                "steps": refs,
            }

    # 3. Reports 1..20 from 11.1 (exact bullet match inside Phase 42 S248..S251)
    p_rep = PRD_DIR / "11-reports-and-exports" / "11.1-reports-catalog-20-reports-formulas-exports.md"
    reports: dict[str, Any] = {}
    p42_steps = [s for s in all_steps if s["phase"] == 42 and 248 <= s["step"] <= 251]
    for lineno, cells in parse_md_table_rows(p_rep):
        if len(cells) >= 5 and re.match(r"^\*\*\d+\*\*$", cells[0]):
            num = int(cells[0].strip("*"))
            refs = find_step_refs(p42_steps, rf"-\s+\*\*{num}\.\s")
            reports[str(num)] = {
                "id": num,
                "group": clean_md(cells[1]),
                "name": clean_md(cells[2]),
                "formula": clean_md(cells[3]),
                "exports": clean_md(cells[4]),
                "spec_file": rel_posix(p_rep),
                "line": lineno,
                "phase": "P42",
                "steps": [r["step"] for r in refs],
            }

    # 4. Settings 1..18 from 12.5
    p_set = PRD_DIR / "12-android-nfrs-qa-and-release" / "12.5-18-universal-settings-categories.md"
    settings: dict[str, Any] = {}
    for lineno, line in enumerate(p_set.read_text(encoding="utf-8").splitlines(), start=1):
        if line.startswith("1. "):
            for part in line.split("|"):
                m = re.match(r"^\s*(\d{1,2})\.\s*(.+?)\.?\s*$", part)
                if m:
                    snum = int(m.group(1))
                    settings[str(snum)] = {
                        "id": snum,
                        "name": clean_md(m.group(2)),
                        "spec_file": rel_posix(p_set),
                        "line": lineno,
                        "phase": "P43",
                    }

    # 5. Room tables from 3.3 (21 baseline) & 3.4 (v3.3–v3.5)
    tables: dict[str, Any] = {}
    p_t33 = PRD_DIR / "03-database-schema" / "3.3-core-entity-tables-21-baseline-tables.md"
    for lineno, line in enumerate(p_t33.read_text(encoding="utf-8").splitlines(), start=1):
        m = re.match(r"^####\s+(\d+)\.\s+`([a-z0-9_]+)`", line)
        if m:
            tname = m.group(2)
            tables[tname] = {
                "name": tname,
                "group": f"baseline-{m.group(1)}",
                "spec_file": rel_posix(p_t33),
                "line": lineno,
                "steps": find_step_refs(all_steps, table_entity_pattern(tname))[:8],
            }
        m2 = re.match(r"^- \*\*`([a-z0-9_]+)`:\*\*", line)
        if m2:
            tname = m2.group(1)
            tables[tname] = {
                "name": tname,
                "group": "baseline-supporting",
                "spec_file": rel_posix(p_t33),
                "line": lineno,
                "steps": find_step_refs(all_steps, table_entity_pattern(tname))[:8],
            }

    p_t34 = PRD_DIR / "03-database-schema" / "3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md"
    for lineno, cells in parse_md_table_rows(p_t34):
        if len(cells) < 2 or cells[0].startswith("Table "):
            continue
        raw_t = cells[0]
        names = re.findall(r"`([a-z0-9_]+)`", raw_t)
        if "Static/Cache" in raw_t:
            names = [n for n in re.findall(r"`([a-z0-9_*]+)`", cells[1]) if not n.endswith("*")]
            group = "static-cache"
        else:
            ver_m = re.search(r"v3\.\d\.\d", raw_t)
            group = ver_m.group(0) if ver_m else "infra"
        expanded: list[str] = []
        for n in names:
            if n.startswith("_") and expanded:
                base_prefix = expanded[-1].rsplit("_", 1)[0]
                expanded.append(f"{base_prefix}{n}")
            else:
                expanded.append(n)
        for tname in expanded:
            if tname not in tables and not tname.startswith("v3"):
                tables[tname] = {
                    "name": tname,
                    "group": group,
                    "spec_file": rel_posix(p_t34),
                    "line": lineno,
                    "steps": find_step_refs(all_steps, table_entity_pattern(tname))[:8],
                }

    # 6. Compound Indexes 1..20 from 3.6
    p_idx = PRD_DIR / "03-database-schema" / "3.6-compound-indexes-20-total-room-sqlite-index.md"
    indexes: dict[str, Any] = {}
    for lineno, line in enumerate(p_idx.read_text(encoding="utf-8").splitlines(), start=1):
        m = re.match(r"^(\d{1,2})\.\s+(.+)$", line)
        if m:
            inum = int(m.group(1))
            indexes[str(inum)] = {
                "id": inum,
                "definition": clean_md(m.group(2)),
                "spec_file": rel_posix(p_idx),
                "line": lineno,
                "phase": "P08",
                "step": "S043",
            }

    # 7. Auto-creation finance triggers (9) from 7.5 (stop before bottom nav table)
    p_trg = PRD_DIR / "07-finance-milk-and-pdf" / "7.5-canonical-9-auto-creation-financial-triggers.md"
    triggers: dict[str, Any] = {}
    t_num = 0
    for lineno, cells in parse_md_table_rows(p_trg):
        if len(cells) >= 2 and cells[0] == "Previous":
            break
        if len(cells) >= 2 and not cells[0].startswith("Source Module"):
            t_num += 1
            triggers[str(t_num)] = {
                "id": t_num,
                "source": clean_md(cells[0]),
                "target_category": clean_md(cells[1]),
                "spec_file": rel_posix(p_trg),
                "line": lineno,
                "phases": ["P15", "P33"],
            }

    # 8. Validation Categories A–F from 4.2
    p_cat = PRD_DIR / "04-business-rules-and-validation" / "4.2-severity-matrix-categories-a-f.md"
    val_cats: dict[str, Any] = {}
    for lineno, cells in parse_md_table_rows(p_cat):
        if len(cells) >= 4 and re.match(r"^\*\*[A-F]\*\*$", cells[0]):
            cid = cells[0].strip("*")
            val_cats[cid] = {
                "id": cid,
                "name": clean_md(cells[1]),
                "enforcement": clean_md(cells[2]),
                "examples": clean_md(cells[3]),
                "spec_file": rel_posix(p_cat),
                "line": lineno,
                "phase": "P12",
                "step": "S069",
            }

    # 9. WorkManager jobs from 6.4 + Phase 38
    p_wk = PRD_DIR / "06-alerts-and-automation" / "6.4-nightly-background-automation-android-workmanager.md"
    workers: dict[str, Any] = {}
    for lineno, cells in parse_md_table_rows(p_wk):
        if len(cells) >= 3 and re.search(r"Worker", cells[1]):
            wname = clean_md(cells[1])
            if wname == "Worker":
                continue
            workers[wname] = {
                "name": wname,
                "schedule": clean_md(cells[0]),
                "actions": clean_md(cells[2]),
                "spec_file": rel_posix(p_wk),
                "line": lineno,
                "steps": find_step_refs(
                    [s for s in all_steps if s["phase"] == 38],
                    rf"\b{re.escape(wname)}\b",
                ),
            }
    # Add remaining workers declared in Phase 38
    for st in [s for s in all_steps if s["phase"] == 38]:
        for wn in sorted(set(re.findall(r"\b([A-Z][A-Za-z0-9]*Worker)\b", st["_raw_text"]))):
            if wn not in workers:
                workers[wn] = {
                    "name": wn,
                    "schedule": "Phase 38",
                    "actions": st["title"],
                    "spec_file": st["file"],
                    "line": st["start_line"],
                    "steps": [
                        {
                            "phase": st["phase_id"],
                            "step": st["id"],
                            "file": st["file"],
                            "start_line": st["start_line"],
                            "end_line": st["end_line"],
                        }
                    ],
                }

    # 10. Canonical 6 FSMs from Phase 14 (Steps 079–083)
    fsms: dict[str, Any] = {}
    for st in [s for s in all_steps if s["phase"] == 14 and 79 <= s["step"] <= 83]:
        names = re.findall(r"\b([A-Z][A-Za-z0-9]*(?:StateMachine|Fsm|Machine))\.kt\b", st["title"])
        for fname in names:
            key = re.sub(r"(?<!^)(?=[A-Z])", "_", fname).lower()
            fsms[key] = {
                "name": fname,
                "phase": "P14",
                "step": st["id"],
                "file": st["file"],
                "start_line": st["start_line"],
                "end_line": st["end_line"],
                "prd_specs": st["prd_specs"],
                "target_paths": st["target_paths"],
            }

    # 11. Conflicts 1..24 from SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md §3
    p_cf = PRD_DIR / "SOURCE_COVERAGE_AND_CONFLICT_MATRIX.md"
    conflicts: dict[str, Any] = {}
    in_sec3 = False
    for lineno, line in enumerate(p_cf.read_text(encoding="utf-8").splitlines(), start=1):
        if line.startswith("## 3. Cross-Source Conflict Resolution Register"):
            in_sec3 = True
            continue
        if in_sec3 and line.strip().startswith("|") and not line.strip().startswith("| :-"):
            cells = [c.strip() for c in line.strip().strip("|").split("|")]
            if len(cells) >= 4 and cells[0].isdigit():
                cnum = int(cells[0])
                conflicts[str(cnum)] = {
                    "id": cnum,
                    "area": clean_md(cells[1]),
                    "positions": clean_md(cells[2]),
                    "resolution": clean_md(cells[3]),
                    "spec_file": rel_posix(p_cf),
                    "line": lineno,
                }

    return {
        "prd_modules": {m["module"]: m for m in modules},
        "adrs": adrs,
        "alerts": alerts,
        "reports": reports,
        "settings": settings,
        "tables": dict(sorted(tables.items())),
        "indexes": indexes,
        "auto_triggers": triggers,
        "validation_categories": val_cats,
        "workmanager_jobs": dict(sorted(workers.items())),
        "fsms": fsms,
        "conflicts": conflicts,
    }


def gid(source_file: str, entity: str = "") -> str:
    stem = re.sub(r"\.[^./]+$", "", source_file)
    norm_stem = re.sub(r"[^\w]+", "_", stem.casefold()).strip("_")
    if not entity:
        return norm_stem
    norm_ent = re.sub(r"[^\w]+", "_", entity.casefold()).strip("_")
    return f"{norm_stem}_{norm_ent}"


def build_graphify_outputs(
    specs: list[dict[str, Any]],
    modules: list[dict[str, Any]],
    tracks: list[dict[str, Any]],
    phases: list[dict[str, Any]],
    all_steps: list[dict[str, Any]],
    symbols: dict[str, Any],
) -> dict[str, Any]:
    from graphify.analyze import god_nodes, suggest_questions, surprising_connections
    from graphify.build import build_from_json
    from graphify.cluster import cluster, score_all
    from graphify.diagnostics import diagnose_extraction
    from graphify.export import to_json
    from graphify.report import generate

    nodes: list[dict[str, Any]] = []
    node_ids: set[str] = set()
    edge_map: dict[tuple[str, str], dict[str, Any]] = {}

    def add_node(nid: str, label: str, file_type: str, source_file: str, loc: str | None = None, rationale: str | None = None) -> None:
        if nid in node_ids:
            return
        node_ids.add(nid)
        item: dict[str, Any] = {
            "id": nid,
            "label": label,
            "file_type": file_type,
            "source_file": source_file,
            "source_location": loc,
            "source_url": None,
            "captured_at": None,
            "author": None,
            "contributor": None,
            "_origin": "semantic",
        }
        if rationale:
            item["rationale"] = rationale
        nodes.append(item)

    def add_edge(src: str, dst: str, relation: str, source_file: str, loc: str | None = None) -> None:
        if src == dst or src not in node_ids or dst not in node_ids:
            return
        if (src, dst) in edge_map:
            return
        edge_map[(src, dst)] = {
            "source": src,
            "target": dst,
            "relation": relation,
            "confidence": "EXTRACTED",
            "confidence_score": 1.0,
            "source_file": source_file,
            "source_location": loc,
            "weight": 1.0,
            "_origin": "semantic",
        }

    # Nodes: PRD modules & specs
    spec_nid: dict[str, str] = {}
    mod_nid: dict[str, str] = {}
    for m in modules:
        nid = f"prd_module_{m['module']}"
        mod_nid[m["module"]] = nid
        add_node(nid, f"Module {m['module']}: {m['title']}", "concept", m["path"], "L1")

    for s in specs:
        if s["kind"] == "module-index":
            continue
        nid = gid(s["path"])
        spec_nid[s["id"]] = nid
        add_node(nid, f"{s['id']} — {s['title']}", "document", s["path"], f"L1-L{s['lines']}")

    # Nodes: Plan tracks, phases, steps
    track_nid: dict[str, str] = {}
    for t in tracks:
        nid = gid(t["file"])
        track_nid[t["track"]] = nid
        add_node(nid, f"Track {t['track']} (P{t['phase_range'][0]:02d}–P{t['phase_range'][1]:02d})", "document", t["file"], f"L1-L{t['lines']}")

    phase_nid: dict[int, str] = {}
    for p in phases:
        nid = f"plan_phase_{p['phase']:02d}"
        phase_nid[p["phase"]] = nid
        add_node(
            nid,
            f"Phase {p['phase']:02d}: {p['title']}",
            "concept",
            p["file"],
            f"L{p['start_line']}-L{p['end_line']}",
            rationale=p["objective"][:260] if p["objective"] else None,
        )

    step_nid: dict[int, str] = {}
    for st in all_steps:
        nid = f"plan_step_{st['step']:03d}"
        step_nid[st["step"]] = nid
        add_node(
            nid,
            f"Step {st['step']:03d}: {st['title']}",
            "concept",
            st["file"],
            f"L{st['start_line']}-L{st['end_line']}",
        )

    # Canonical domain symbol nodes
    adr_nid: dict[str, str] = {}
    for aid, a in symbols["adrs"].items():
        nid = f"sym_{aid.lower().replace('-', '_')}"
        adr_nid[aid] = nid
        add_node(nid, f"{aid}: {a['area']}", "rationale", a["spec_file"], f"L{a['line']}", rationale=a["choice"][:260])

    alert_nid: dict[str, str] = {}
    for k, al in symbols["alerts"].items():
        nid = f"sym_alert_{int(k):02d}"
        alert_nid[k] = nid
        add_node(nid, f"Alert {k}: {al['name']}", "concept", al["spec_file"], f"L{al['line']}")

    rep_nid: dict[str, str] = {}
    for k, rp in symbols["reports"].items():
        nid = f"sym_report_{int(k):02d}"
        rep_nid[k] = nid
        add_node(nid, f"Report {k}: {rp['name']}", "concept", rp["spec_file"], f"L{rp['line']}")

    set_nid: dict[str, str] = {}
    for k, se in symbols["settings"].items():
        nid = f"sym_setting_{int(k):02d}"
        set_nid[k] = nid
        add_node(nid, f"Setting {k}: {se['name']}", "concept", se["spec_file"], f"L{se['line']}")

    tbl_nid: dict[str, str] = {}
    for tname, tb in symbols["tables"].items():
        nid = f"sym_table_{tname}"
        tbl_nid[tname] = nid
        add_node(nid, f"Table `{tname}`", "concept", tb["spec_file"], f"L{tb['line']}")

    trig_nid: dict[str, str] = {}
    for k, tr in symbols["auto_triggers"].items():
        nid = f"sym_trigger_{k}"
        trig_nid[k] = nid
        add_node(nid, f"Auto-Trigger {k}: {tr['source']}", "concept", tr["spec_file"], f"L{tr['line']}")

    cat_nid: dict[str, str] = {}
    for k, c in symbols["validation_categories"].items():
        nid = f"sym_valcat_{k.lower()}"
        cat_nid[k] = nid
        add_node(nid, f"Validation Cat {k}: {c['name']}", "rationale", c["spec_file"], f"L{c['line']}")

    wk_nid: dict[str, str] = {}
    for wn, w in symbols["workmanager_jobs"].items():
        nid = f"sym_worker_{wn.lower()}"
        wk_nid[wn] = nid
        add_node(nid, f"Worker {wn}", "concept", w["spec_file"], f"L{w['line']}")

    fsm_nid: dict[str, str] = {}
    for fk, fm in symbols["fsms"].items():
        nid = f"sym_fsm_{fk}"
        fsm_nid[fk] = nid
        add_node(nid, f"FSM: {fm['name']}", "concept", fm["file"], f"L{fm['start_line']}-L{fm['end_line']}")

    # Edges: Module -> Spec
    for m in modules:
        for sid in m["specs"]:
            if sid in spec_nid:
                add_edge(mod_nid[m["module"]], spec_nid[sid], "contains", m["path"])

    # Edges: Track -> Phase -> Step
    for p in phases:
        if p["track"] in track_nid:
            add_edge(track_nid[p["track"]], phase_nid[p["phase"]], "contains", p["file"])
        for dep in p["depends_on"]:
            if dep in phase_nid:
                add_edge(phase_nid[dep], phase_nid[p["phase"]], "unlocks", p["file"], f"L{p['start_line']}")
        for sid in p["prd_specs"]:
            if sid in spec_nid:
                add_edge(phase_nid[p["phase"]], spec_nid[sid], "implements", p["file"], f"L{p['start_line']}")
        for aid in p["adrs"]:
            if aid in adr_nid:
                add_edge(phase_nid[p["phase"]], adr_nid[aid], "enforces", p["file"], f"L{p['start_line']}")

    for st in all_steps:
        sn = step_nid[st["step"]]
        add_edge(phase_nid[st["phase"]], sn, "contains", st["file"], f"L{st['start_line']}")
        for d in st["depends_on"]:
            if d in step_nid:
                add_edge(step_nid[d], sn, "prerequisite_of", st["file"], f"L{st['start_line']}")

    # Edges: Canonical owning specs -> symbols, and implementing steps -> symbols
    if "1.5" in spec_nid:
        for aid, nid in adr_nid.items():
            add_edge(spec_nid["1.5"], nid, "defines", symbols["adrs"][aid]["spec_file"])
    if "6.2" in spec_nid:
        for k, nid in alert_nid.items():
            add_edge(spec_nid["6.2"], nid, "defines", symbols["alerts"][k]["spec_file"])
            for r in symbols["alerts"][k]["steps"][:4]:
                sn = step_nid[int(r["step"][1:])]
                add_edge(sn, nid, "implements", r["file"], f"L{r['start_line']}")
    if "11.1" in spec_nid:
        for k, nid in rep_nid.items():
            add_edge(spec_nid["11.1"], nid, "defines", symbols["reports"][k]["spec_file"])
            for sid in symbols["reports"][k]["steps"][:2]:
                add_edge(step_nid[int(sid[1:])], nid, "implements", "docs/plan/implementation-plan/track-09-phases-41-45-settings-i18n-qa-perf.md")
    if "12.5" in spec_nid:
        for k, nid in set_nid.items():
            add_edge(spec_nid["12.5"], nid, "defines", symbols["settings"][k]["spec_file"])
            add_edge(phase_nid[43], nid, "implements", "docs/plan/implementation-plan/track-09-phases-41-45-settings-i18n-qa-perf.md")
    for tname, tb in symbols["tables"].items():
        owner = "3.3" if "3.3" in tb["spec_file"] else "3.4"
        if owner in spec_nid:
            add_edge(spec_nid[owner], tbl_nid[tname], "defines", tb["spec_file"], f"L{tb['line']}")
        for r in tb["steps"][:4]:
            add_edge(step_nid[int(r["step"][1:])], tbl_nid[tname], "references", r["file"], f"L{r['start_line']}")
    if "7.5" in spec_nid:
        for k, nid in trig_nid.items():
            add_edge(spec_nid["7.5"], nid, "defines", symbols["auto_triggers"][k]["spec_file"])
            add_edge(phase_nid[15], nid, "implements", "docs/plan/implementation-plan/track-03-phases-11-15-data-and-domain-core.md")
            add_edge(phase_nid[33], nid, "implements", "docs/plan/implementation-plan/track-07-phases-31-35-milk-finance-ins-extended.md")
    if "4.2" in spec_nid:
        for k, nid in cat_nid.items():
            add_edge(spec_nid["4.2"], nid, "defines", symbols["validation_categories"][k]["spec_file"])
            add_edge(step_nid[69], nid, "implements", "docs/plan/implementation-plan/track-03-phases-11-15-data-and-domain-core.md")
    for wn, w in symbols["workmanager_jobs"].items():
        if "6.4" in spec_nid and "6.4" in w["spec_file"]:
            add_edge(spec_nid["6.4"], wk_nid[wn], "defines", w["spec_file"], f"L{w['line']}")
        for r in w["steps"][:2]:
            add_edge(step_nid[int(r["step"][1:])], wk_nid[wn], "implements", r["file"], f"L{r['start_line']}")
    for fk, fm in symbols["fsms"].items():
        add_edge(step_nid[int(fm["step"][1:])], fsm_nid[fk], "implements", fm["file"], f"L{fm['start_line']}")
        for sid in fm["prd_specs"]:
            if sid in spec_nid:
                add_edge(fsm_nid[fk], spec_nid[sid], "specifies", fm["file"])

    # Link master plan index, roadmap, synthesis record, and conflict matrix (0 isolates)
    if "plan-index" in spec_nid:
        for tn in track_nid.values():
            add_edge(spec_nid["plan-index"], tn, "indexes", "docs/plan/implementation-plan/README.md")
    if "prd-index" in spec_nid:
        for mn in mod_nid.values():
            add_edge(spec_nid["prd-index"], mn, "indexes", "docs/prd/README.md")
        if "conflict-matrix" in spec_nid:
            add_edge(spec_nid["prd-index"], spec_nid["conflict-matrix"], "indexes", "docs/prd/README.md")
    if "roadmap" in spec_nid and "plan-index" in spec_nid:
        add_edge(spec_nid["roadmap"], spec_nid["plan-index"], "links_to", "docs/plan/IMPLEMENTATION_ROADMAP.md")
    if "synthesis-plan" in spec_nid and "prd-index" in spec_nid:
        add_edge(spec_nid["prd-index"], spec_nid["synthesis-plan"], "links_to", "docs/prd/README.md")

    extraction = {
        "nodes": nodes,
        "edges": list(edge_map.values()),
        "hyperedges": [],
        "input_tokens": 0,
        "output_tokens": 0,
    }

    diag = diagnose_extraction(extraction, directed=True, root=str(ROOT))
    G = build_from_json(extraction, root=str(ROOT), directed=True)
    if G.number_of_nodes() == 0:
        raise RuntimeError("Graph build returned 0 nodes")

    communities = cluster(G)
    cohesion = score_all(G, communities)
    gods = god_nodes(G)
    surprises = surprising_connections(G, communities)

    # Generate clean, hub-anchored community labels (never truncated mid-word)
    node_label_by_id = {n["id"]: n["label"] for n in nodes}
    node_deg: Counter[str] = Counter()
    for e in edge_map.values():
        node_deg[e["source"]] += 1
        node_deg[e["target"]] += 1
    def short_label(text: str, max_len: int = 44) -> str:
        t = re.sub(r"\s*\([^)]*\)", "", text).strip(" ,;:-")
        if len(t) <= max_len:
            return t
        cut = t[:max_len].rsplit(" ", 1)[0].strip(" ,;:-&")
        return cut if cut else t[:max_len]

    labels: dict[int, str] = {}
    for cid, members in communities.items():
        hub = max(members, key=lambda m: node_deg[m])
        hlbl = node_label_by_id.get(hub, hub)
        if hub.startswith("plan_phase_"):
            prefix, rest = hlbl.split(":", 1)
            rest = rest.strip().split(",")[0].split("&")[0].strip()
            labels[cid] = short_label(f"{prefix}: {rest}")
        elif hub.startswith("sym_table_"):
            labels[cid] = short_label(f"Schema: {hlbl.replace('Table ', '').strip('`')}")
        elif " — " in hlbl:
            parts = hlbl.split(" — ", 1)
            sec = parts[1].replace(parts[0] + " ", "").strip()
            labels[cid] = short_label(f"Spec {parts[0]}: {sec}")
        else:
            labels[cid] = short_label(hlbl)

    seen_names: Counter[str] = Counter()
    for cid in sorted(labels):
        base = labels[cid]
        seen_names[base] += 1
        if seen_names[base] > 1:
            labels[cid] = f"{base} ({seen_names[base]})"

    GRAPH_DIR.mkdir(parents=True, exist_ok=True)
    (GRAPH_DIR / ".graphify_root").write_text(str(ROOT), encoding="utf-8")
    (GRAPH_DIR / ".graphify_labels.json").write_text(
        json.dumps({str(k): v for k, v in labels.items()}, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )

    wrote = to_json(G, communities, str(GRAPH_DIR / "graph.json"), force=True, community_labels=labels)
    if not wrote:
        raise RuntimeError("graphify to_json failed to write graph.json")

    questions = suggest_questions(G, communities, labels)
    detection = {
        "total_files": len(collect_canonical_files()),
        "total_words": sum(s["words"] for s in specs),
        "files": {
            "document": [rel_posix(p) for p in collect_canonical_files()],
            "code": [],
            "paper": [],
            "image": [],
            "video": [],
        },
    }
    report = generate(
        G,
        communities,
        cohesion,
        labels,
        gods,
        surprises,
        detection,
        {"input": 0, "output": 0},
        str(ROOT),
        suggested_questions=questions,
    )
    (GRAPH_DIR / "GRAPH_REPORT.md").write_text(report, encoding="utf-8")

    subprocess.run(["graphify", "export", "html"], cwd=str(ROOT), check=True)

    return {
        "nodes": G.number_of_nodes(),
        "edges": G.number_of_edges(),
        "communities": len(communities),
        "dangling_endpoint_edges": diag.get("dangling_endpoint_edges", 0),
        "missing_endpoint_edges": diag.get("missing_endpoint_edges", 0),
        "self_loop_edges": diag.get("self_loop_edges", 0),
        "collapsed_edges": diag.get("directed_same_endpoint_collapsed_edges", 0),
    }


def write_json(path: Path, data: Any) -> None:
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(description="Rebuild Dairy Sathi AI-agent indexes.")
    parser.add_argument("--with-graph", action="store_true", help="Also rebuild graphify-out/")
    args = parser.parse_args()

    all_files = collect_canonical_files()
    specs, modules = parse_spec_docs(all_files)
    tracks, phases, all_steps = parse_tracks_and_phases()
    files_to_spec = build_files_to_spec(all_steps)
    symbols = build_symbols(modules, tracks, phases, all_steps)

    # Backfill implementing_phases onto specs
    spec_by_id = {s["id"]: s for s in specs}
    for p in phases:
        for sid in p["prd_specs"]:
            if sid in spec_by_id and p["id"] not in spec_by_id[sid]["implementing_phases"]:
                spec_by_id[sid]["implementing_phases"].append(p["id"])

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    write_json(OUT_DIR / "specs.json", {"modules": modules, "docs": specs})
    write_json(
        OUT_DIR / "phases.json",
        {"tracks": tracks, "phases": phases},
    )
    write_json(OUT_DIR / "files-to-spec.json", files_to_spec)
    write_json(OUT_DIR / "symbols.json", symbols)

    file_hashes = {rel_posix(p): sha256_file(p) for p in all_files}
    counts = {
        "canonical_md_files": len(all_files),
        "prd_modules": len(modules),
        "prd_atomic_specs": sum(1 for s in specs if s["kind"] == "prd-spec"),
        "tracks": len(tracks),
        "phases": len(phases),
        "steps": len(all_steps),
        "target_paths": len(files_to_spec),
        "adrs": len(symbols["adrs"]),
        "alerts": len(symbols["alerts"]),
        "reports": len(symbols["reports"]),
        "settings": len(symbols["settings"]),
        "tables": len(symbols["tables"]),
        "compound_indexes": len(symbols["indexes"]),
        "auto_triggers": len(symbols["auto_triggers"]),
        "validation_categories": len(symbols["validation_categories"]),
        "workmanager_jobs": len(symbols["workmanager_jobs"]),
        "fsms": len(symbols["fsms"]),
        "conflicts": len(symbols["conflicts"]),
    }

    graph_summary = None
    if args.with_graph:
        graph_summary = build_graphify_outputs(specs, modules, tracks, phases, all_steps, symbols)
        counts["graph_nodes"] = graph_summary["nodes"]
        counts["graph_edges"] = graph_summary["edges"]
        counts["graph_communities"] = graph_summary["communities"]

    manifest = {
        "schema_version": INDEX_SCHEMA_VERSION,
        "excluded_paths": ["docs/sources/", "graphify-out/", ".qmd/"],
        "counts": counts,
        "files_sha256": file_hashes,
    }
    write_json(OUT_DIR / "manifest.json", manifest)

    print("Dairy Sathi Agent Index built:")
    for k, v in counts.items():
        print(f"  {k}: {v}")
    if graph_summary:
        print(
            f"  graph_health: dangling={graph_summary['dangling_endpoint_edges']} "
            f"missing={graph_summary['missing_endpoint_edges']} "
            f"self_loops={graph_summary['self_loop_edges']} "
            f"collapsed={graph_summary['collapsed_edges']}"
        )
    return 0


if __name__ == "__main__":
    sys.exit(main())
