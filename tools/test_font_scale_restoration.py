import importlib.util
from pathlib import Path
import unittest

spec = importlib.util.spec_from_file_location("font_scale", Path(__file__).with_name("check-font-scale-restoration.py"))
check = importlib.util.module_from_spec(spec)
spec.loader.exec_module(check)


class FontScaleRestorationTest(unittest.TestCase):
    def test_absent_or_materialized_default(self):
        for final in ("", "font_scale=1", "font_scale=1.0", "font_scale=1.000"):
            self.assertTrue(check.restored("", final))

    def test_no_leaked_enlarged_scale(self):
        for final in ("font_scale=1.3", "font_scale=2.0", "font_scale=1.0001"):
            self.assertFalse(check.restored("", final))

    def test_explicit_original_remains_exact(self):
        self.assertTrue(check.restored("font_scale=1.3", "font_scale=1.3"))
        self.assertFalse(check.restored("font_scale=1.3", "font_scale=1.30"))
        self.assertFalse(check.restored("font_scale=1.0", ""))

    def test_invalid_entries_rejected_even_when_equal(self):
        for entry in ("font_scale=0", "font_scale=nan", "font_scale=1.0\nfont_scale=2.0", "garbage"):
            self.assertFalse(check.restored(entry, entry))
