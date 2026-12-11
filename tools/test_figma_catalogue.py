"""Regression tests for the pinned catalogue contract."""
import unittest

from validate_figma_catalogue import MANIFEST, RENDERER, validate

SMALL = """01\tAlpha\t1:1\tTheme=Light, State=Default
01\tAlpha\t1:2\tTheme=Light, State=Disabled
01\tAlpha\t1:3\tTheme=Dark, State=Default
01\tAlpha\t1:4\tTheme=Dark, State=Disabled
"""
CODE = '''when (e.component) {
            "Alpha" -> render(e.axes.getValue("State"))
            else -> error("Unmapped component: "+e.component)
}'''


class CatalogueContractTest(unittest.TestCase):
    def check(self, manifest=SMALL, renderer=CODE, expected=(4, 1, 1)):
        return validate(manifest, renderer, expected)

    def test_real_pinned_catalogue(self):
        self.assertEqual(validate(MANIFEST.read_text(encoding="utf-8"), RENDERER.read_text(encoding="utf-8")),
                         {"variants": 342, "components": 71, "families": 19, "per_theme": 171})

    def test_valid(self):
        self.assertEqual(self.check()["per_theme"], 2)

    def test_duplicate_node(self):
        with self.assertRaisesRegex(ValueError, "duplicate node"):
            self.check(SMALL.replace("1:4", "1:3"))

    def test_duplicate_axis(self):
        with self.assertRaisesRegex(ValueError, "duplicate axis"):
            self.check(SMALL.replace("State=Default", "State=Default, State=Disabled", 1))

    def test_duplicate_signature(self):
        with self.assertRaisesRegex(ValueError, "duplicate variant"):
            self.check(SMALL.replace("Theme=Dark, State=Disabled", "Theme=Dark, State=Default"))

    def test_missing_theme_pair(self):
        with self.assertRaisesRegex(ValueError, "identical variants"):
            self.check(SMALL.replace("Theme=Dark, State=Disabled", "Theme=Dark, State=Focused"))

    def test_wrong_theme(self):
        with self.assertRaisesRegex(ValueError, "invalid theme"):
            self.check(SMALL.replace("Theme=Dark", "Theme=Night", 1))

    def test_order(self):
        rows = SMALL.splitlines()
        with self.assertRaisesRegex(ValueError, "order"):
            self.check("\n".join([rows[0], rows[1], rows[3], rows[2]]))

    def test_missing_renderer(self):
        with self.assertRaisesRegex(ValueError, "renderer mismatch"):
            self.check(renderer=CODE.replace('"Alpha"', '"Beta"'))

    def test_required_axis(self):
        with self.assertRaisesRegex(ValueError, "missing required axes"):
            self.check(renderer=CODE.replace('getValue("State")', 'getValue("Style")'))

    def test_duplicate_renderer(self):
        with self.assertRaisesRegex(ValueError, "duplicate"):
            self.check(renderer=CODE.replace('            else ->', '            "Alpha" -> render()\n            else ->'))

    def test_noncontiguous_components(self):
        rows = ["01\tAlpha\t1:1\tTheme=Light, State=Default",
                "01\tBeta\t1:2\tTheme=Light",
                "01\tAlpha\t1:3\tTheme=Light, State=Disabled",
                "01\tAlpha\t1:4\tTheme=Dark, State=Default",
                "01\tBeta\t1:5\tTheme=Dark",
                "01\tAlpha\t1:6\tTheme=Dark, State=Disabled"]
        with self.assertRaisesRegex(ValueError, "contiguous"):
            self.check("\n".join(rows), expected=(6, 2, 1))


if __name__ == "__main__":
    unittest.main()
