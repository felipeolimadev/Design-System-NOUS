"""Check candidate exploration against the existing mineral model."""
import unittest
import p0_mineral_candidates as candidates
import p0_material_contrast as material
import p0_palette_audit as palette

class MineralCandidatesTest(unittest.TestCase):
    def test_control_reproduces_model(self):
        for mode in ("light","dark"):
            row=candidates.evaluate(mode,*candidates.CANDIDATES[0])
            self.assertEqual(row["base"],candidates.hex_color(palette.rgb(mode+".olive")))
            self.assertAlmostEqual(row["guarded_minimum"],material.solid(mode,"mineral")["minimum"],places=9)
    def test_inventory_and_distinct_colors(self):
        rows=candidates.audit()
        self.assertEqual(len(rows),8)
        for mode in ("light","dark"):
            self.assertEqual(len({r["base"] for r in rows if r["theme"]==mode}),4)
    def test_guard_never_lower_than_raw(self):
        for row in candidates.audit():
            self.assertGreaterEqual(row["guarded_minimum"]+1e-9,row["raw_gradient_minimum"])
            self.assertEqual(row["eligible_for_study"],row["raw_gradient_minimum"]>=4.5 and row["base_ratio"]>=4.5)
    def test_quantization(self):
        self.assertEqual(candidates.hex_color(candidates.quantize((0.,.5,1.))),"#0080FF")
