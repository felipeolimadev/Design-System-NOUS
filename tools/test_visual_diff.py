"""Regression tests for capture integrity, including absent golden images."""
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from PIL import Image

SCRIPT = Path(__file__).with_name("visual_diff.py").resolve()


class VisualDiffTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.baseline = self.root / "baseline"
        self.candidate = self.root / "candidate"
        self.diff = self.root / "diff"
        self.baseline.mkdir()
        self.candidate.mkdir()

    def png(self, directory, color="white", size=(8, 8)):
        Image.new("RGB", size, color).save(directory / "editorial.png")

    def execute(self, *args):
        return subprocess.run([sys.executable, str(SCRIPT), str(self.baseline),
                               str(self.candidate), str(self.diff), *args],
                              capture_output=True, text=True, timeout=10)

    def test_valid_without_baseline(self):
        self.png(self.candidate)
        result = self.execute()
        self.assertEqual(result.returncode, 0)
        self.assertIn("valid PNG 8x8", result.stdout)
        self.assertIn("require visual review", result.stdout)

    def test_permission_denied_not_png(self):
        (self.candidate / "editorial.png").write_text("cat: Permission denied\n")
        result = self.execute()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("invalid candidate PNG", result.stderr)

    def test_truncated_png(self):
        self.png(self.candidate)
        path = self.candidate / "editorial.png"
        path.write_bytes(path.read_bytes()[:40])
        self.assertNotEqual(self.execute().returncode, 0)

    def test_jpeg_with_png_extension(self):
        Image.new("RGB", (8, 8)).save(self.candidate / "editorial.png", format="JPEG")
        self.assertNotEqual(self.execute().returncode, 0)

    def test_missing_candidate(self):
        self.assertNotEqual(self.execute().returncode, 0)

    def test_required_baseline(self):
        self.png(self.candidate)
        self.assertNotEqual(self.execute("--require-baseline").returncode, 0)

    def test_identical_baseline(self):
        self.png(self.baseline)
        self.png(self.candidate)
        self.assertEqual(self.execute().returncode, 0)
        self.assertTrue((self.diff / "editorial.png").exists())

    def test_changed_pixels(self):
        self.png(self.baseline)
        self.png(self.candidate, color="black")
        self.assertNotEqual(self.execute().returncode, 0)

    def test_size_mismatch(self):
        self.png(self.baseline)
        self.png(self.candidate, size=(9, 8))
        self.assertNotEqual(self.execute().returncode, 0)


if __name__ == "__main__":
    unittest.main()
