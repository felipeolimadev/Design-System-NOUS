"""Verify arithmetic invariants, not actual UI rendering."""
import unittest
from p0_composition_policy import layout, roles, WIDTHS, FIXTURES

class CompositionPolicyTest(unittest.TestCase):
    def test_all_ninety_candidates_fit(self):
        count=0
        for width in WIDTHS:
            for fixture in FIXTURES:
                for scale in (1.,1.3,2.):
                    for rtl in (False,True):
                        r=layout(width,fixture,font_scale=scale,rtl=rtl)
                        regions=sorted(r["regions"],key=lambda x:x["x_dp"])
                        self.assertGreaterEqual(r["min_touch_dp"],48)
                        for region in regions:
                            self.assertGreater(region["width_dp"],0)
                            self.assertGreaterEqual(region["x_dp"],r["outer_margin_dp"])
                            self.assertLessEqual(region["x_dp"]+region["width_dp"],width-r["outer_margin_dp"])
                        if len(regions)==2:
                            self.assertGreaterEqual(regions[1]["x_dp"]-regions[0]["x_dp"]-regions[0]["width_dp"],r["region_gap_dp"])
                        count+=1
        self.assertEqual(count,90)
    def test_reading_and_large_text_do_not_split(self):
        for w in WIDTHS:
            self.assertEqual(layout(w,"reading")["layout"],"stack")
            self.assertLessEqual(layout(w,"reading")["regions"][0]["width_dp"],640)
            for f in FIXTURES:
                self.assertEqual(layout(w,f,font_scale=2.)["layout"],"stack")
    def test_expanded_context_is_optional_and_mirrors(self):
        for f in ("collection","instrument"):
            self.assertEqual(layout(600,f)["layout"],"stack")
            a,b=layout(840,f),layout(840,f,rtl=True)
            self.assertEqual(a["layout"],"main-context")
            for left,right in zip(a["regions"],b["regions"]):
                self.assertEqual(left["role"],right["role"])
                self.assertEqual(left["width_dp"],right["width_dp"])
                self.assertEqual(840-left["x_dp"]-left["width_dp"],right["x_dp"])
    def test_tokens_are_canonical(self):
        self.assertEqual(roles(),{"md":12,"lg":16,"xl":24,"xxl":32,"touchTarget":48})
    def test_unreviewed_cases_fail(self):
        for args,kwargs in [((319,"reading"),{}),((840,"other"),{}),((840,"reading"),{"font_scale":1.8})]:
            with self.assertRaises(ValueError):layout(*args,**kwargs)
