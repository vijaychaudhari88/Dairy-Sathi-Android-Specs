import pathlib
import tempfile
import unittest

from scripts.ingest.pdf import extract_text
from scripts.ingest.web import html_to_markdown


class TestPdf(unittest.TestCase):
    def test_non_pdf_fails_loudly(self):
        with tempfile.NamedTemporaryFile(suffix=".pdf", mode="w") as f:
            f.write("not a pdf")
            f.flush()
            with self.assertRaises(SystemExit):
                extract_text(pathlib.Path(f.name))


class TestWeb(unittest.TestCase):
    def test_html_becomes_markdown(self):
        md = html_to_markdown("<h1>Cow</h1><p>Milk <b>yield</b></p>")
        self.assertIn("# Cow", md)
        self.assertIn("**yield**", md)
