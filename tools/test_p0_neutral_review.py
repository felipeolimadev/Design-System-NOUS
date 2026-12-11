"""Synthetic unit fixtures test the reviewer, not the NOUS visuals."""
import tempfile
import unittest
from pathlib import Path
from PIL import Image
from p0_neutral_review import review, SCHEMAS, THEMES


class NeutralReviewTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        (self.root / "capture-quality.json").write_text("[]")
        for theme in THEMES:
            for factor, count in SCHEMAS["optical-four"].items():
                for variant in range(count):
                    Image.new("RGB", (8, 8), "black").save(
                        self.root / f"{theme}-factor-{factor}-{variant}.png")

    def run_review(self, schema="optical-four"):
        return review(self.root, "a" * 40, "123", 35, schema)

    def test_complete_inventory_does_not_approve(self):
        r = self.run_review()
        self.assertEqual(len(r["captures"]), 40)
        self.assertEqual(r["issues"], [])
        self.assertFalse(r["visual_approval"])
        self.assertTrue(all(c["identical_pixels"] for c in r["comparisons"]))

    def test_missing_optical_capture_is_not_baseline_evidence(self):
        (self.root / "light-factor-typography-3.png").unlink()
        r = self.run_review()
        self.assertEqual(len(r["captures"]), 39)
        self.assertIn("Missing capture: light-factor-typography-3.png", r["issues"])
        self.assertEqual(self.run_review("baseline")["expected_count"], 36)

    def test_invalid_capture_and_quality_fail(self):
        (self.root / "dark-factor-states-0.png").write_bytes(b"not PNG")
        (self.root / "capture-quality.json").write_text('["failure"]')
        r = self.run_review()
        self.assertEqual(len(r["issues"]), 2)

    def test_requires_exact_provenance(self):
        with self.assertRaises(ValueError):
            review(self.root, "abc", "123", 35, "baseline")


if __name__ == "__main__":
    unittest.main()
