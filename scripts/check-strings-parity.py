#!/usr/bin/env python3
"""Verify Android strings.xml & plurals.xml parity across values, values-gu, and values-hi."""

from __future__ import annotations

import argparse
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

DEFAULT_RES_DIR = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "res"
LOCALES = ("values", "values-gu", "values-hi")
REQUIRED_PLURAL_QUANTITIES = frozenset({"one", "other"})
FMT_RE = re.compile(r"%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[bBhHsScCdoxXeEfgGaAtT%]")
DEVANAGARI_RE = re.compile(r"[\u0900-\u097F]")
GUJARATI_RE = re.compile(r"[\u0A80-\u0AFF]")


def load_strings(res_dir: Path, locale_dir: str, errors: list[str]) -> tuple[dict[str, str], bool]:
    path = res_dir / locale_dir / "strings.xml"
    if not path.exists():
        return {}, False
    try:
        tree = ET.parse(path)
    except ET.ParseError as exc:
        errors.append(f"{locale_dir}: malformed strings.xml ({exc})")
        return {}, True
    out: dict[str, str] = {}
    seen: set[str] = set()
    for el in tree.getroot().findall("string"):
        name = el.attrib.get("name")
        if not name:
            continue
        if name in seen:
            errors.append(f"{locale_dir}: duplicate string key '{name}' in strings.xml")
            continue
        seen.add(name)
        if el.attrib.get("translatable", "true") != "false":
            out[name] = "".join(el.itertext())
    return out, True


def load_plurals(
    res_dir: Path, locale_dir: str, errors: list[str]
) -> tuple[dict[str, dict[str, str]], bool]:
    path = res_dir / locale_dir / "plurals.xml"
    if not path.exists():
        return {}, False
    try:
        tree = ET.parse(path)
    except ET.ParseError as exc:
        errors.append(f"{locale_dir}: malformed plurals.xml ({exc})")
        return {}, True
    out: dict[str, dict[str, str]] = {}
    seen_plurals: set[str] = set()
    for el in tree.getroot().findall("plurals"):
        name = el.attrib.get("name")
        if not name:
            continue
        if name in seen_plurals:
            errors.append(f"{locale_dir}: duplicate plural key '{name}' in plurals.xml")
            continue
        seen_plurals.add(name)
        if el.attrib.get("translatable", "true") == "false":
            continue
        items: dict[str, str] = {}
        for item in el.findall("item"):
            qty = item.attrib.get("quantity")
            if not qty:
                continue
            if qty in items:
                errors.append(f"{locale_dir}: duplicate quantity '{qty}' in plural '{name}'")
                continue
            items[qty] = "".join(item.itertext())
        out[name] = items
    return out, True


def format_tokens(text: str) -> list[str]:
    return sorted(t for t in FMT_RE.findall(text) if t != "%%")


def check_devanagari_in_gu(label: str, text: str, errors: list[str]) -> None:
    if DEVANAGARI_RE.search(text):
        errors.append(f"values-gu: Devanagari script found in {label}: {text!r}")


def check_gujarati_in_hi(label: str, text: str, errors: list[str]) -> None:
    if GUJARATI_RE.search(text):
        errors.append(f"values-hi: Gujarati script found in {label}: {text!r}")


def check_non_empty(locale_dir: str, label: str, text: str, errors: list[str]) -> None:
    if not text.strip():
        errors.append(f"{locale_dir}: empty value in {label}")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Check trilingual Android strings & plurals parity.")
    parser.add_argument("--res-dir", type=Path, default=DEFAULT_RES_DIR, help="Android res directory")
    args = parser.parse_args(argv)
    res_dir: Path = args.res_dir

    errors: list[str] = []

    # 1. strings.xml parity
    s_data: dict[str, dict[str, str]] = {}
    for loc in LOCALES:
        loaded, exists = load_strings(res_dir, loc, errors)
        if not exists:
            errors.append(f"{loc}: missing strings.xml")
        s_data[loc] = loaded

    for loc in LOCALES:
        for key, val in sorted(s_data[loc].items()):
            check_non_empty(loc, f"string '{key}'", val, errors)

    for key, val in sorted(s_data["values-gu"].items()):
        check_devanagari_in_gu(f"string '{key}'", val, errors)

    for key, val in sorted(s_data["values-hi"].items()):
        check_gujarati_in_hi(f"string '{key}'", val, errors)

    s_base = s_data["values"]
    for loc in LOCALES[1:]:
        target = s_data[loc]
        if not target and (res_dir / loc / "strings.xml").exists():
            if not any(e.startswith(f"{loc}: malformed strings.xml") for e in errors):
                errors.append(f"{loc}: strings.xml has no translatable entries")
            continue
        missing = sorted(set(s_base) - set(target))
        extra = sorted(set(target) - set(s_base))
        if missing:
            errors.append(f"{loc}: missing {len(missing)} string key(s): {', '.join(missing[:10])}")
        if extra:
            errors.append(f"{loc}: extra {len(extra)} string key(s): {', '.join(extra[:10])}")
        for key in sorted(set(s_base) & set(target)):
            bf, tf = format_tokens(s_base[key]), format_tokens(target[key])
            if bf != tf:
                errors.append(f"{loc}: format mismatch in string '{key}': base={bf} target={tf}")

    # 2. plurals.xml parity
    p_data: dict[str, dict[str, dict[str, str]]] = {}
    for loc in LOCALES:
        loaded, exists = load_plurals(res_dir, loc, errors)
        if not exists:
            errors.append(f"{loc}: missing plurals.xml")
        p_data[loc] = loaded

    for loc in LOCALES:
        for name, items in sorted(p_data[loc].items()):
            for qty, val in sorted(items.items()):
                check_non_empty(loc, f"plural '{name}[{qty}]'", val, errors)

    for name, items in sorted(p_data["values-gu"].items()):
        for qty, val in sorted(items.items()):
            check_devanagari_in_gu(f"plural '{name}[{qty}]'", val, errors)

    for name, items in sorted(p_data["values-hi"].items()):
        for qty, val in sorted(items.items()):
            check_gujarati_in_hi(f"plural '{name}[{qty}]'", val, errors)

    p_base = p_data["values"]
    for name, items in sorted(p_base.items()):
        missing_q = sorted(REQUIRED_PLURAL_QUANTITIES - set(items))
        if missing_q:
            errors.append(f"values: plural '{name}' missing required quantity(s): {', '.join(missing_q)}")

    for loc in LOCALES[1:]:
        target = p_data[loc]
        if not target and (res_dir / loc / "plurals.xml").exists():
            if not any(e.startswith(f"{loc}: malformed plurals.xml") for e in errors):
                errors.append(f"{loc}: plurals.xml has no translatable entries")
            continue
        missing = sorted(set(p_base) - set(target))
        extra = sorted(set(target) - set(p_base))
        if missing:
            errors.append(f"{loc}: missing {len(missing)} plural key(s): {', '.join(missing[:10])}")
        if extra:
            errors.append(f"{loc}: extra {len(extra)} plural key(s): {', '.join(extra[:10])}")
        for key in sorted(set(p_base) & set(target)):
            base_items = p_base[key]
            tgt_items = target[key]
            missing_req = sorted(REQUIRED_PLURAL_QUANTITIES - set(tgt_items))
            if missing_req:
                errors.append(f"{loc}: plural '{key}' missing required quantity(s): {', '.join(missing_req)}")
            if set(base_items) != set(tgt_items):
                errors.append(
                    f"{loc}: quantity mismatch in plural '{key}': "
                    f"base={sorted(base_items)} target={sorted(tgt_items)}"
                )
            for qty in sorted(set(base_items) & set(tgt_items)):
                bf, tf = format_tokens(base_items[qty]), format_tokens(tgt_items[qty])
                if bf != tf:
                    errors.append(f"{loc}: format mismatch in plural '{key}[{qty}]': base={bf} target={tf}")

    if errors:
        print("STRING PARITY FAIL:")
        for err in errors:
            print(f"  - {err}")
        return 1

    print(
        f"OK: {len(s_base)} strings, {len(p_base)} plurals in parity across "
        f"{', '.join(LOCALES)} (0 cross-script leaks)."
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
