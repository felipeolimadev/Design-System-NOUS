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
    def run_review(self, missing=None, expected_issue=None):
        with tempfile.TemporaryDirectory() as d:
            root = Path(d) / "captures"
            root.mkdir()
            for theme in ("light", "dark"):
                color = "white" if theme == "light" else "black"
                names = [f"{i:02d}-{name}" for i, name in [(1,"gallery"),(2,"hub"),(4,"orbit"),(6,"folio"),(9,"lens")]]
                names += ["task-"+name for name in ("hub","orbit","orbit-sheet","orbit-result","folio","folio-reader","lens")]
                names += [f"study-{direction}-{fixture}" for direction in ("editorial","spatial","tactile") for fixture in ("gallery","hub","orbit","folio","lens")]
                names += [f"factor-{factor}-{i}" for factor in ("material","geometry","typography","density","interaction","states") for i in range(4 if factor in ("geometry", "typography") else 3)]
                names += [f"typography{suffix}-{scale}" for suffix in ("", "-optical") for scale in (100,130,200)]
                for name in names:
                    if f"{theme}-{name}.png" != missing:
                        Image.new("RGB",(80,90),color).save(root / f"{theme}-{name}.png")
            role_root = root / "typography-roles"
            role_root.mkdir()
            for theme in ("light", "dark"):
                for variant in (0, 3):
                    for scale in (100, 130, 200):
                        for role in ("displayLarge", "headlineLarge"):
                            name = f"{theme}-type-role-{variant}-{scale}-{role}.png"
                            if name != missing:
                                Image.new("RGB", (80, 24), "white" if theme == "light" else "black").save(role_root / name)
            before = Path.cwd()
            try:
                os.chdir(d)
                with contextlib.redirect_stdout(io.StringIO()):
                    if missing:
                        with self.assertRaisesRegex(SystemExit, expected_issue):
                            runpy.run_path(str(SCRIPT))
                    else:
                        runpy.run_path(str(SCRIPT))
                for theme in ("light","dark"):
                    with Image.open(root / f"{theme}-factor-geometry.jpg") as im:
                        self.assertEqual(im.width, 4 * 340)
                        self.assertGreater(im.getpixel((3*340+170,50))[0],200) if theme=="light" else self.assertLess(im.getpixel((3*340+170,50))[0],40)
                    if missing != f"{theme}-factor-typography-3.png":
                        with Image.open(root / f"{theme}-factor-typography.jpg") as im:
                            self.assertEqual(im.width, 4 * 340)
                    if missing != f"{theme}-typography-optical-200.png":
                        self.assertTrue((root / f"{theme}-typography-optical-review.jpg").is_file())
                report = json.loads((root/"optical-role-review.json").read_text())
                self.assertEqual(len(report), 11 if missing and "-type-role-" in missing else 12)
                self.assertTrue(all(item["identical_pixels"] for item in report))
                self.assertTrue((root/"light-optical-displayLarge.jpg").is_file())
                issues=json.loads((root/"capture-quality.json").read_text())
                self.assertEqual(issues,[expected_issue] if missing else [])
            finally:
                os.chdir(before)

    def test_four_geometry_columns(self):
        self.run_review()

    def test_missing_typography_is_reported(self):
        self.run_review("light-typography-200.png", "missing editorial typography scale: light-typography-200.png")

    def test_missing_optical_scale_is_reported(self):
        self.run_review("light-typography-optical-200.png", "missing editorial typography scale: light-typography-optical-200.png")

    def test_missing_fourth_typography_factor_is_reported(self):
        self.run_review("light-factor-typography-3.png", "missing factor: light/typography/3")

    def test_missing_role_crop_is_reported(self):
        self.run_review("light-type-role-3-200-displayLarge.png", "missing optical role: light-type-role-3-200-displayLarge.png")
