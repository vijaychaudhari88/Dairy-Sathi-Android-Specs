import pathlib
import tempfile
import unittest

from scripts.build_index import build, search
from scripts.kb_lib import write_entry


class TestIndexSearch(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.kb = pathlib.Path(self.tmp.name) / "kb"
        write_entry(self.kb, "milk", "fat-percent",
                    {"title": "Milk fat", "language": "en", "tags": ["milk"], "status": "reviewed"},
                    "Cow milk has 4.5% fat.")
        write_entry(self.kb, "feed", "green-fodder",
                    {"title": "Green fodder", "language": "gu", "tags": ["feed"], "status": "draft"},
                    "લીલો ઘાસ જનાવર માટે.")
        self.db = pathlib.Path(self.tmp.name) / "kb.sqlite"

    def tearDown(self):
        self.tmp.cleanup()

    def test_build_counts_entries(self):
        self.assertEqual(build(self.kb, self.db), 2)

    def test_search_finds_entry(self):
        build(self.kb, self.db)
        hits = search(self.db, "milk fat")
        self.assertEqual(hits[0]["title"], "Milk fat")

    def test_search_special_chars_and_indic(self):
        build(self.kb, self.db)
        self.assertEqual(search(self.db, '"* -'), [])
        self.assertTrue(search(self.db, "ઘાસ"))

    def test_invalid_entry_fails_loudly(self):
        (self.kb / "agriculture/milk/broken.md").write_text("---\nlanguage: xx\n---\nbody")
        with self.assertRaises(ValueError):
            build(self.kb, self.db)
