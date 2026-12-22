import json
import pathlib
import tempfile
import unittest

from scripts.build_pack import build_pack
from scripts.kb_lib import write_entry


class TestPack(unittest.TestCase):
    def test_only_reviewed_matching_entries(self):
        with tempfile.TemporaryDirectory() as d:
            kb = pathlib.Path(d) / "kb"
            out = pathlib.Path(d) / "pack.json"
            write_entry(kb, "milk", "a", {"title": "A", "language": "en", "packs": ["goat"], "status": "reviewed"}, "body a")
            write_entry(kb, "milk", "b", {"title": "B", "language": "en", "packs": ["goat"], "status": "draft"}, "body b")
            write_entry(kb, "milk", "c", {"title": "C", "language": "en", "packs": [], "status": "reviewed"}, "body c")
            self.assertEqual(build_pack(kb, "goat", out), 1)
            data = json.loads(out.read_text())
            self.assertEqual(data["pack"], "goat")
            self.assertEqual([e["title"] for e in data["entries"]], ["A"])

    def test_invalid_language_fails_loudly(self):
        with tempfile.TemporaryDirectory() as d:
            kb = pathlib.Path(d) / "kb"
            out = pathlib.Path(d) / "pack.json"
            write_entry(kb, "milk", "x", {"title": "X", "language": "xx", "packs": ["goat"], "status": "reviewed"}, "body")
            with self.assertRaises(ValueError):
                build_pack(kb, "goat", out)
