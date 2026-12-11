"""P0-15 neutral content fixtures: provenance, semantics and crop safety."""
import json
import math
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "docs/organic-spatial-assets/content-kit"
DATA = json.loads((ROOT / "manifest.json").read_text(encoding="utf-8"))


def cover_window(size, ratio, focus):
    """Normalized visible source window for cover, with clamped focal point."""
    width, height = size
    target = ratio[0] / ratio[1]
    source = width / height
    w, h = min(1, target / source), min(1, source / target)
    x = max(0, min(1-w, focus[0]-w/2))
    y = max(0, min(1-h, focus[1]-h/2))
    return x, y, x+w, y+h


class ContentKitTest(unittest.TestCase):
    def test_asset_source_and_provenance(self):
        self.assertEqual(DATA["schema"], 1)
        assets = DATA["assets"]
        self.assertEqual(len(assets), len({a["id"] for a in assets}))
        self.assertEqual({a["file"] for a in assets}, {p.name for p in ROOT.glob("*.svg")})
        for asset in assets:
            with self.subTest(asset=asset["id"]):
                self.assertIn("Original", asset["provenance"])
                self.assertIn("no external assets", asset["rights"])
                self.assertEqual(Path(asset["file"]).name, asset["file"])
                svg = ET.parse(ROOT / asset["file"]).getroot()
                w, h = asset["size"]
                self.assertGreater(min(w, h), 0)
                self.assertEqual(svg.attrib["viewBox"], f"0 0 {w} {h}")
                self.assertEqual(svg.attrib["width"], str(w))
                self.assertEqual(svg.attrib["height"], str(h))
                for element in svg.iter():
                    self.assertNotIn(element.tag.split("}")[-1], {"script", "image", "foreignObject", "use"})
                    for key, value in element.attrib.items():
                        key = key.split("}")[-1].lower()
                        self.assertFalse(key.startswith("on") or key == "href")
                        self.assertNotIn("url(", value.lower())

    def test_roles_semantics_and_unavailable_states(self):
        assets = {a["id"] for a in DATA["assets"]}
        fixtures = DATA["fixtures"]
        self.assertEqual(len(fixtures), len({f["id"] for f in fixtures}))
        self.assertEqual({f["role"] for f in fixtures},
                         {"illustration", "thumbnail", "placeholder", "empty", "unavailable", "media"})
        for fixture in fixtures:
            with self.subTest(fixture=fixture["id"]):
                self.assertTrue(fixture["essentialTextOutsideImage"])
                self.assertIn(fixture["asset"], assets | {None})
                self.assertEqual(set(fixture["alt"]), {"pt", "en"})
                self.assertEqual(set(fixture["caption"]), {"pt", "en"})
                for lang in ("pt", "en"):
                    self.assertTrue(fixture["caption"][lang].strip())
                    self.assertEqual(bool(fixture["alt"][lang].strip()), not fixture["decorative"])
                if fixture["asset"] is None:
                    self.assertEqual(fixture["fit"], "none")
                    self.assertFalse(fixture["syntheticData"])
                else:
                    self.assertIn(fixture["fit"], {"cover", "contain"})
                if fixture.get("state") in {"empty", "error"}:
                    self.assertTrue(all(fixture["action"][lang].strip() for lang in ("pt", "en")))

    def test_cover_preserves_protected_subject(self):
        assets = {a["id"]: a for a in DATA["assets"]}
        for fixture in DATA["fixtures"]:
            if fixture["fit"] != "cover":
                continue
            p = fixture["protected"]
            self.assertTrue(all(math.isfinite(n) and 0 <= n <= 1 for n in p + fixture["focus"]))
            self.assertLess(p[0], p[2])
            self.assertLess(p[1], p[3])
            for ratio in fixture["ratios"]:
                self.assertGreater(min(ratio), 0)
                x1, y1, x2, y2 = cover_window(assets[fixture["asset"]]["size"], ratio, fixture["focus"])
                with self.subTest(fixture=fixture["id"], ratio=ratio):
                    self.assertLessEqual(x1, p[0])
                    self.assertLessEqual(y1, p[1])
                    self.assertGreaterEqual(x2, p[2])
                    self.assertGreaterEqual(y2, p[3])

    def test_cover_window_edge_clamp(self):
        self.assertEqual(cover_window((100, 100), (1, 2), (0, 1)), (0, 0, 0.5, 1))
        self.assertEqual(cover_window((100, 100), (2, 1), (1, 1)), (0, 0.5, 1, 1))


if __name__ == "__main__":
    unittest.main()
