import itertools
import unittest
import p0_material_contrast as audit
import p0_palette_audit as palette


class MaterialContrastTest(unittest.TestCase):
    def test_all_solid_and_optical_defaults(self):
        report = audit.audit()
        self.assertEqual(len(report["solid"]), 12)
        self.assertEqual(len(report["optical"]), 4)
        self.assertTrue(all(r["passes"] for k in ("solid", "optical") for r in report[k]), report)
        self.assertTrue(all(not r["opaqueFallback"] for r in report["optical"]))

    def test_bound_rejects_foreground_inside_background_interval(self):
        self.assertEqual(audit.bound((.5, .5, .5), (0, 0, 0), (1, 1, 1)), 1.)
        with self.assertRaises(ValueError):
            audit.bound((.5, .5, .5), (1, 0, 0), (0, 1, 1))

    def test_optical_bound_on_rgb_cube(self):
        # Sampling supplements the analytic monotone sRGB bound.
        for mode, material in itertools.product(("light", "dark"), ("frost", "optical")):
            row = audit.optical(mode, material)
            base = palette.rgb(mode + ".surface")
            fg = palette.rgb(mode + ".ink")
            for backdrop in itertools.product((0., .25, .5, .75, 1.), repeat=3):
                contrast = palette.contrast(fg, palette.over(base, backdrop, row["alpha"]))
                self.assertGreaterEqual(contrast + 1e-12, row["minimum"])

    def test_optical_minimum_not_below_token_floor(self):
        for mode, material in itertools.product(("light", "dark"), ("frost", "optical")):
            row = audit.optical(mode, material)
            self.assertGreaterEqual(row["alpha"], audit.number(material + "MinimumScrim"))
            self.assertLessEqual(row["alpha"], 1.)
