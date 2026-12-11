"""Synthetic fixture tests for the review pipeline, not Android visual evidence."""
import contextlib
import io
import json
import os
from pathlib import Path
import runpy
import tempfile
import unittest
from PIL import Image

SCRIPT = Path(__file__).resolve().with_name("spatial-review.py")

class SpatialReviewBoardTest(unittest.TestCase):
    def run_review(self, missing_typography=False):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d) / "captures"
            root.mkdir()
            for theme in ("light", "dark"):
                color = "white" if theme == "light" else "black"
                names = [f"{i:02d}-{name}" for i, name in [(1,"gallery"),(2,"hub"),(4,"orbit"),(6,"folio"),(9,"lens")]]
                names += ["task-"+name for name in ("hub","orbit","orbit-sheet","orbit-result","folio","folio-reader","lens")]
                names += [f"study-{direction}-{fixture}" for direction in ("editorial","spatial","tactile") for fixture in ("gallery","hub","orbit","folio","lens")]
                names += [f"factor-{factor}-{i}" for factor in ("material","geometry","typography","density","interaction","states") for i in range(4 if factor=="geometry" else 3)]
                names += [f"typography-{scale}" for scale in (100,130,200) if not (missing_typography and theme=="light" and scale==200)]
                for name in names:
                    Image.new("RGB",(80,90),color).save(root / f"{theme}-{name}.png")
            before = Path.cwd()
            try:
                os.chdir(d)
                with contextlib.redirect_stdout(io.StringIO()):
                    if missing_typography:
                        with self.assertRaisesRegex(SystemExit, "missing editorial typography scale: light-typography-200.png"):
                            runpy.run_path(str(SCRIPT))
                    else:
                        runpy.run_path(str(SCRIPT))
                for theme in ("light","dark"):
                    with Image.open(root / f"{theme}-factor-geometry.jpg") as im:
                        self.assertEqual(im.width, 4 * 340)
                        self.assertGreater(im.getpixel((3*340+170,50))[0],200) if theme=="light" else self.assertLess(im.getpixel((3*340+170,50))[0],40)
                issues=json.loads((root/"capture-quality.json").read_text())
                self.assertEqual(issues,["missing editorial typography scale: light-typography-200.png"] if missing_typography else [])
            finally:
                os.chdir(before)

    def test_four_geometry_columns(self):
        self.run_review()

    def test_missing_typography_is_reported(self):
        self.run_review(missing_typography=True)
