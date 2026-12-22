import pathlib
import tempfile
import unittest

from scripts.ingest.table import read_table, to_markdown_table
from scripts.ingest.ocr import ensure_lang


class TestTable(unittest.TestCase):
    def test_csv_to_markdown(self):
        with tempfile.NamedTemporaryFile(suffix=".csv", mode="w") as f:
            f.write("animal,fat\ncow,4.5\nbuffalo,7\n")
            f.flush()
            rows = read_table(pathlib.Path(f.name))
        self.assertEqual(rows[0], ["animal", "fat"])
        md = to_markdown_table(rows)
        self.assertIn("| animal | fat |", md)
        self.assertIn("| cow | 4.5 |", md)


class TestOcr(unittest.TestCase):
    def test_missing_lang_hints_install(self):
        with self.assertRaises(SystemExit) as ctx:
            ensure_lang("gu")
        self.assertIn("tesseract-data-guj", str(ctx.exception))
