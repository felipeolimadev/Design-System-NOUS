"""Exercise board provenance and incomplete/invalid input with generated fixtures."""
import json
from pathlib import Path
import tempfile
import unittest
from PIL import Image
from catalogue_review_evidence import GROUPS, render


class CatalogueEvidenceTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.source = Path(self.temp.name) / "source"
        self.output = Path(self.temp.name) / "output"
        self.source.mkdir()
        for names in GROUPS["instruments"].values():
            for name in names:
                for theme in ("light", "dark"):
                    Image.new("RGB", (80, 24), "white" if theme == "light" else "black").save(
                        self.source / f"{theme}-{name}.png")

    def run_render(self):
        return render(self.source, self.output, "instruments", "1234567890abcdef", "35")

    def test_complete(self):
        result = self.run_render()
        self.assertEqual(len(result["captures"]), 12)
        self.assertEqual(result["boards"], [{"file": "instruments.png", "pairs": 6}])
        self.assertEqual(result["status"], "candidate-not-approved")
        self.assertEqual(result["sha"], "1234567890abcdef")
        self.assertTrue(all(len(c["sha256"]) == 64 for c in result["captures"]))
        self.assertTrue((self.output / "instruments.png").is_file())

    def test_accessibility_scope(self):
        for path in self.source.glob("*.png"):
            path.unlink()
        for names in GROUPS["accessibility"].values():
            for name in names:
                for theme in ("light", "dark"):
                    Image.new("RGB", (80, 24), "white" if theme == "light" else "black").save(
                        self.source / f"{theme}-{name}.png")
        result = render(self.source, self.output, "accessibility", "1234567890abcdef", "35")
        self.assertEqual(len(result["captures"]), 8)
        self.assertEqual(result["boards"], [
            {"file": "accessibility.png", "pairs": 2},
            {"file": "accessibility-200.png", "pairs": 2},
        ])
        self.assertEqual({item["file"] for item in result["captures"]},
                         {f"{theme}-{component}-font{scale}.png"
                          for theme in ("light", "dark")
                          for component in ("button", "field")
                          for scale in (130, 200)})

    def test_focus_scope(self):
        for path in self.source.glob("*.png"):
            path.unlink()
        for names in GROUPS["focus"].values():
            for name in names:
                for theme in ("light", "dark"):
                    Image.new("RGB", (80, 24), "white" if theme == "light" else "black").save(
                        self.source / f"{theme}-{name}.png")
        result = render(self.source, self.output, "focus", "1234567890abcdef", "35")
        self.assertEqual(len(result["captures"]), 4)
        self.assertEqual(result["boards"], [{"file": "focus.png", "pairs": 2}])

    def test_overlay_scope(self):
        for path in self.source.glob("*.png"):
            path.unlink()
        for names in GROUPS["overlays"].values():
            for name in names:
                for theme in ("light", "dark"):
                    Image.new("RGB", (80, 24), "white" if theme == "light" else "black").save(
                        self.source / f"{theme}-{name}.png")
        result = render(self.source, self.output, "overlays", "1234567890abcdef", "35")
        self.assertEqual(len(result["captures"]), 16)
        self.assertEqual(len(result["boards"]), 4)
        self.assertTrue(all(b["pairs"] == 2 for b in result["boards"]))

    def test_states_scope(self):
        for path in self.source.glob("*.png"):
            path.unlink()
        for names in GROUPS["states"].values():
            for name in names:
                for theme in ("light", "dark"):
                    Image.new("RGB", (80, 24), "white" if theme == "light" else "black").save(
                        self.source / f"{theme}-{name}.png")
        result = render(self.source, self.output, "states", "1234567890abcdef", "35")
        self.assertEqual(len(result["captures"]), 34)
        self.assertEqual(len(result["boards"]), 4)
        self.assertIn({"file": "search.png", "pairs": 2}, result["boards"])
        self.assertIn({"file": "password.png", "pairs": 3}, result["boards"])

    def test_missing_pair(self):
        (self.source / "light-slider-default.png").unlink()
        with self.assertRaisesRegex(ValueError, "missing light-slider-default"):
            self.run_render()
        result = json.loads((self.output / "manifest.json").read_text())
        self.assertEqual(result["boards"][0]["pairs"], 5)

    def test_invalid_png(self):
        (self.source / "dark-range-default.png").write_text("permission denied")
        with self.assertRaisesRegex(ValueError, "invalid dark-range-default"):
            self.run_render()

    def test_unexpected_png(self):
        Image.new("RGB", (8, 8)).save(self.source / "stale.png")
        with self.assertRaisesRegex(ValueError, "unexpected stale"):
            self.run_render()


if __name__ == "__main__":
    unittest.main()
