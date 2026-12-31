"""Tests for scripts/check-strings-parity.py."""

from __future__ import annotations

import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest

REPO_ROOT = Path(__file__).resolve().parent.parent
SCRIPT = REPO_ROOT / "scripts" / "check-strings-parity.py"
RES_SRC = REPO_ROOT / "app" / "src" / "main" / "res"


def _copy_res(tmp: Path) -> Path:
    dest = tmp / "res"
    for loc in ("values", "values-gu", "values-hi"):
        shutil.copytree(RES_SRC / loc, dest / loc)
    return dest


def _run_checker(res_dir: Path | None = None) -> subprocess.CompletedProcess[str]:
    cmd = [sys.executable, str(SCRIPT)]
    if res_dir is not None:
        cmd.extend(["--res-dir", str(res_dir)])
    return subprocess.run(cmd, capture_output=True, text=True, check=False)


class CheckStringsParityTest(unittest.TestCase):
    def _tmp_dir(self) -> Path:
        base = os.environ.get("TMPDIR") or None
        d = Path(tempfile.mkdtemp(prefix="ds-parity-test-", dir=base))
        self.addCleanup(shutil.rmtree, d, True)
        return d

    def test_baseline_repo_passes(self) -> None:
        r = _run_checker()
        self.assertEqual(r.returncode, 0, msg=r.stdout + r.stderr)
        self.assertIn("OK:", r.stdout)

    def test_missing_string_key_fails(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values-gu" / "strings.xml"
        p.write_text(p.read_text("utf-8").replace('    <string name="action_save">સાચવો</string>\n', ""), "utf-8")
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("missing 1 string key(s): action_save", r.stdout)

    def test_missing_plural_quantity_fails(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values-hi" / "plurals.xml"
        p.write_text(p.read_text("utf-8").replace('        <item quantity="one">%1$d पशु</item>\n', ""), "utf-8")
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("quantity mismatch in plural 'plural_animals'", r.stdout)

    def test_format_specifier_mismatch_fails(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values-gu" / "strings.xml"
        p.write_text(p.read_text("utf-8").replace("%1$s જરૂરી છે.", "%1$d જરૂરી છે."), "utf-8")
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("format mismatch in string 'error_required_field'", r.stdout)

    def test_devanagari_in_values_gu_fails_even_for_extra_key(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values-gu" / "strings.xml"
        txt = p.read_text("utf-8").replace(
            "</resources>",
            '    <string name="extra_leak">डेयरी</string>\n</resources>',
        )
        p.write_text(txt, "utf-8")
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("Devanagari script found in string 'extra_leak'", r.stdout)

    def test_duplicate_string_key_fails(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values" / "strings.xml"
        txt = p.read_text("utf-8").replace(
            "</resources>",
            '    <string name="action_save">Save Again</string>\n</resources>',
        )
        p.write_text(txt, "utf-8")
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("duplicate string key 'action_save'", r.stdout)

    def test_duplicate_plural_quantity_fails(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values" / "plurals.xml"
        txt = p.read_text("utf-8").replace(
            '<item quantity="other">%1$d animals</item>',
            '<item quantity="one">%1$d dup</item>\n        <item quantity="other">%1$d animals</item>',
        )
        p.write_text(txt, "utf-8")
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("duplicate quantity 'one' in plural 'plural_animals'", r.stdout)

    def test_malformed_xml_reports_structured_error(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values-hi" / "strings.xml"
        p.write_text("<resources><string name='bad'>unclosed</resources>", "utf-8")
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("STRING PARITY FAIL:", r.stdout)
        self.assertIn("malformed strings.xml", r.stdout)
        self.assertEqual(r.stderr, "")

    def test_empty_string_value_fails(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values-hi" / "strings.xml"
        p.write_text(
            p.read_text("utf-8").replace(
                '<string name="action_save">सहेजें</string>',
                '<string name="action_save">   </string>',
            ),
            "utf-8",
        )
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("empty value in string 'action_save'", r.stdout)

    def test_empty_plural_item_fails(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values-gu" / "plurals.xml"
        orig = p.read_text("utf-8")
        target = '<item quantity="other">%1$d પશુઓ</item>'
        self.assertIn(target, orig)
        p.write_text(orig.replace(target, '<item quantity="other"></item>'), "utf-8")
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("empty value in plural 'plural_animals[other]'", r.stdout)

    def test_gujarati_in_values_hi_string_fails(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values-hi" / "strings.xml"
        txt = p.read_text("utf-8").replace(
            "</resources>",
            '    <string name="extra_gu_leak">ડેરી</string>\n</resources>',
        )
        p.write_text(txt, "utf-8")
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("Gujarati script found in string 'extra_gu_leak'", r.stdout)

    def test_gujarati_in_values_hi_plural_fails(self) -> None:
        res = _copy_res(self._tmp_dir())
        p = res / "values-hi" / "plurals.xml"
        p.write_text(
            p.read_text("utf-8").replace(
                '<item quantity="one">%1$d पशु</item>',
                '<item quantity="one">%1$d પ્રાણી</item>',
            ),
            "utf-8",
        )
        r = _run_checker(res)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("Gujarati script found in plural 'plural_animals[one]'", r.stdout)


if __name__ == "__main__":
    unittest.main()
