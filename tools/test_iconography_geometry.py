"""Static geometry guard for the original NOUS outline glyphs, not a render test."""
import math
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ICONS = ROOT / "designsystem/src/main/java/com/felipeserver/nous/designsystem/iconography"
DECL = re.compile(r'val (\w+) = symbol\("([^"]+)"\) \{([^{}]+)\}')
COMMAND = re.compile(r'(moveTo|lineTo|curveTo|close)\(([^)]*)\)')
FLOAT = re.compile(r'-?(?:\d+(?:\.\d+)?|\.\d+)f')
EXPECTED = {"Home", "Search", "Bookmark", "Add", "Close", "Check",
            "Lens", "Orbit", "More", "Adjust", "Link", "ChevronDown", "BookOpen", "Pages", "Dial"}


def cubic_extrema(p0, p1, p2, p3):
    """Evaluate true cubic bounds, including interior derivative roots."""
    a = -p0 + 3*p1 - 3*p2 + p3
    b = 2*(p0 - 2*p1 + p2)
    c = p1 - p0
    if abs(a) < 1e-10:
        roots = [] if abs(b) < 1e-10 else [-c/b]
    else:
        disc = b*b - 4*a*c
        roots = [] if disc < 0 else [(-b-math.sqrt(disc))/(2*a), (-b+math.sqrt(disc))/(2*a)]
    return [p0, p3] + [(1-t)**3*p0 + 3*(1-t)**2*t*p1 +
                       3*(1-t)*t*t*p2 + t**3*p3
                       for t in roots if 0 < t < 1]


def stroke_bounds(body, width):
    """Conservative round-cap/join bounds of the supported Kotlin path subset."""
    residual = COMMAND.sub("", body)
    if residual.strip(" \t\r\n;"):
        raise ValueError("Unsupported path syntax: " + residual)
    xs, ys = [], []
    point = start = None
    segments = 0
    def include(p):
        xs.append(p[0])
        ys.append(p[1])
    for cmd, arg in COMMAND.findall(body):
        parts = [s.strip() for s in arg.split(",")] if arg.strip() else []
        if len(parts) != {"moveTo": 2, "lineTo": 2, "curveTo": 6, "close": 0}[cmd] or any(
                not FLOAT.fullmatch(s) for s in parts):
            raise ValueError("Invalid path arguments: " + cmd)
        values = [float(s[:-1]) for s in parts]
        if cmd == "moveTo":
            point = start = tuple(values)
            include(point)
            continue
        if point is None:
            raise ValueError("Path segment before moveTo")
        if cmd == "lineTo":
            point = tuple(values)
            include(point)
        elif cmd == "close":
            point = start
            include(point)
        else:
            xs.extend(cubic_extrema(point[0], values[0], values[2], values[4]))
            ys.extend(cubic_extrema(point[1], values[1], values[3], values[5]))
            point = tuple(values[4:])
        segments += 1
    if not segments:
        raise ValueError("Empty glyph")
    radius = width / 2
    return min(xs)-radius, min(ys)-radius, max(xs)+radius, max(ys)+radius


class IconographyGeometryTest(unittest.TestCase):
    def test_original_inventory_and_grid(self):
        source = (ICONS / "NousSymbols.kt").read_text(encoding="utf-8")
        self.assertIn("ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)", source)
        self.assertIn("strokeLineWidth = 1.8f", source)
        self.assertIn("strokeLineCap = StrokeCap.Round", source)
        self.assertIn("strokeLineJoin = StrokeJoin.Round", source)
        glyphs = DECL.findall(source)
        self.assertEqual(len(glyphs), len(set(name for name, _, _ in glyphs)))
        self.assertEqual(len(glyphs), len(set(vector for _, vector, _ in glyphs)))
        self.assertTrue(EXPECTED.issubset({name for name, _, _ in glyphs}))
        self.assertEqual(len(glyphs), len(re.findall(r'\bval\s+\w+\s*=\s*symbol\(', source)))
        for name, vector, body in glyphs:
            with self.subTest(glyph=name):
                self.assertEqual(vector, "Nous" + name)
                left, top, right, bottom = stroke_bounds(body, 1.8)
                self.assertGreaterEqual(min(left, top), 0)
                self.assertLessEqual(max(right, bottom), 24)
                self.assertGreater(right, left)
                self.assertGreater(bottom, top)

    def test_legacy_back_preserves_directional_mirroring(self):
        source = (ICONS / "NousIcons.kt").read_text(encoding="utf-8")
        self.assertIn("val Back = Icons.AutoMirrored.Outlined.ArrowBack", source)

    def test_cubic_extrema_not_control_point_bounds(self):
        self.assertAlmostEqual(max(cubic_extrema(0, 24, 24, 0)), 18)
        self.assertAlmostEqual(min(cubic_extrema(0, -24, -24, 0)), -18)

    def test_detects_stroke_overflow_and_unknown_syntax(self):
        self.assertLess(stroke_bounds("moveTo(0.5f, 5f); lineTo(10f, 5f)", 1.8)[0], 0)
        with self.assertRaises(ValueError):
            stroke_bounds("moveTo(1f, 1f); arcTo(2f, 2f)", 1.8)
        with self.assertRaises(ValueError):
            stroke_bounds("lineTo(1f, 2f)", 1.8)


if __name__ == "__main__":
    unittest.main()
