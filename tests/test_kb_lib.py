import pathlib
import tempfile
import unittest

from scripts.kb_lib import parse_frontmatter, render_entry, slugify, chunk_text, write_entry


class TestFrontmatter(unittest.TestCase):
    def test_roundtrip_scalar_and_list(self):
        meta = {"title": "Milk: yield [L]", "language": "gu", "tags": ["milk", "yield"], "status": "draft"}
        text = render_entry(meta, "body line\n")
        parsed, body = parse_frontmatter(text)
        self.assertEqual(parsed, meta)
        self.assertEqual(body, "body line\n")

    def test_missing_frontmatter_raises(self):
        with self.assertRaises(ValueError):
            parse_frontmatter("no header here")

    def test_unclosed_frontmatter_raises(self):
        with self.assertRaises(ValueError):
            parse_frontmatter("---\ntitle: x\n")


class TestHelpers(unittest.TestCase):
    def test_slugify(self):
        self.assertEqual(slugify("Milk Yield (L/day)!"), "milk-yield-l-day")

    def test_slugify_keeps_indic(self):
        self.assertNotEqual(slugify("ગાયનું દૂધ"), "")

    def test_roundtrip_bracket_scalar(self):
        meta = {"title": "[FAQ]"}
        parsed, _ = parse_frontmatter(render_entry(meta, ""))
        self.assertEqual(parsed, meta)

    def test_chunk_splits_long_text_on_paragraphs(self):
        text = "\n\n".join(["a" * 400] * 4)
        chunks = chunk_text(text, max_chars=1000)
        self.assertTrue(all(len(c) <= 1000 for c in chunks))
        self.assertEqual("".join(chunks).replace("\n", ""), text.replace("\n", ""))

    def test_write_entry_path_and_content(self):
        with tempfile.TemporaryDirectory() as d:
            p = write_entry(pathlib.Path(d), "milk", "fat-percent", {"title": "Fat %"}, "body")
            self.assertEqual(p, pathlib.Path(d) / "agriculture/milk/fat-percent.md")
            self.assertIn("title: Fat %", p.read_text())
