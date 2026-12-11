"""Synthetic evidence-contract tests, not emulator captures."""
import tempfile
import unittest
from pathlib import Path
from PIL import Image
from p0_clock_motion import audit, PHASES


class ClockMotionTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        for variant in range(3):
            for phase, elapsed, color in zip(PHASES, (0,32,112,512), ("black","gray","white","white")):
                stem = self.root / f"variant-{variant}-{phase}"
                Image.new("RGB", (20,20), color).save(stem.with_suffix(".png"))
                stem.with_suffix(".txt").write_text(str(elapsed))

    def test_complete(self):
        r = audit(self.root)
        self.assertEqual(len(r["variants"]), 3)
        self.assertEqual(r["issues"], [])
        self.assertFalse(r["visual_approval"])
        self.assertTrue(all(v["middle_equals_settled"] for v in r["variants"]))

    def test_missing_capture(self):
        (self.root / "variant-2-middle.png").unlink()
        self.assertTrue(audit(self.root)["issues"])

    def test_invalid_clock(self):
        (self.root / "variant-0-early.txt").write_text("0")
        self.assertIn("invalid clock offsets", audit(self.root)["issues"][0])

    def test_unchanged_selection(self):
        Image.new("RGB", (20,20), "black").save(self.root / "variant-0-settled.png")
        self.assertIn("unchanged selection image", audit(self.root)["issues"][0])
