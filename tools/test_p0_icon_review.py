"""Synthetic fixtures exercise the evidence checker, not real glyphs."""
import tempfile
import unittest
from pathlib import Path
from PIL import Image, ImageOps, ImageDraw
from p0_icon_review import inspect, THEMES, STATES

class IconReviewTest(unittest.TestCase):
    def setUp(self):
        self.tmp=tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root=Path(self.tmp.name)
        for theme in THEMES:
            for state in STATES:
                im=Image.new("RGB",(20,20),"white")
                if state in ("ltr-back","rtl-back","selected"):
                    ImageDraw.Draw(im).rectangle((2,3,5,15),fill="black")
                if state=="rtl-back":
                    im=ImageOps.mirror(im)
                im.save(self.root/f"{theme}-{state}.png")
    def test_inventory(self):
        r=inspect(self.root)
        self.assertEqual(len(r["captures"]),18)
        self.assertEqual(r["issues"],[])
        self.assertFalse(r["visual_approval"])
        self.assertTrue(all(c["exact_mirror"] for c in r["comparisons"] if c["glyph"]=="back"))
        self.assertTrue(all(c["identical"] for c in r["comparisons"] if c["glyph"]=="search"))
    def test_missing_png(self):
        (self.root/"dark-board-commands.png").unlink()
        self.assertTrue(inspect(self.root)["issues"])
    def test_selection_unchanged(self):
        Image.new("RGB",(20,20),"white").save(self.root/"light-selected.png")
        self.assertIn("light: identical selected/unselected",inspect(self.root)["issues"])
