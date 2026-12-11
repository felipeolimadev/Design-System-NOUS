"""Verify the small SVG-to-Android conversion contract, not raster parity."""
import hashlib
from pathlib import Path
import tempfile
import unittest
import xml.etree.ElementTree as ET
import generate_content_vectors as vectors


class ContentVectorTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.source = Path(self.tmp.name) / "fixture.svg"

    def convert(self, inner, root_attrs=""):
        self.source.write_text(
            '<svg xmlns="http://www.w3.org/2000/svg" width="100" height="80" '
            'viewBox="0 0 100 80" ' + root_attrs + '>' + inner + '</svg>',
            encoding="utf-8")
        return ET.fromstring(vectors.render(self.source))

    def test_canonical_resources_are_synchronized(self):
        for source, target in vectors.ASSETS.items():
            with self.subTest(asset=source):
                original = vectors.SOURCE / source
                generated = (vectors.DEST / target).read_text()
                self.assertEqual(generated, vectors.render(original))
                self.assertIn(hashlib.sha256(original.read_bytes()).hexdigest(), generated)
                svg = ET.parse(original).getroot()
                vector = ET.fromstring(generated)
                self.assertEqual(vector.attrib[vectors.attr("viewportWidth")], svg.attrib["width"])
                self.assertEqual(vector.attrib[vectors.attr("viewportHeight")], svg.attrib["height"])
                self.assertEqual(len(vector.findall("path")), sum(
                    n.tag.split("}")[-1] in ("circle", "rect", "path") for n in svg.iter()))

    def test_shape_geometry_and_style(self):
        root = self.convert('<g fill="#123456"><rect x="10" y="20" width="40" height="30" rx="3"/>'
                            '<circle cx="50" cy="40" r="8"/><path d="M1 2 L3 4" fill="none" '
                            'stroke="#654321" stroke-width="2" stroke-linecap="round"/></g>')
        a, b, c = [n.attrib for n in root.findall("path")]
        key = vectors.attr
        self.assertEqual(a[key("fillColor")], "#123456")
        self.assertIn("A3.0,3.0", a[key("pathData")])
        self.assertEqual(b[key("fillColor")], "#123456")
        self.assertEqual(b[key("pathData")], "M42.0,40.0 A8.0,8.0 0 1,0 58.0,40.0 A8.0,8.0 0 1,0 42.0,40.0 Z")
        self.assertEqual(c[key("fillColor")], "#00000000")
        self.assertEqual(c[key("strokeColor")], "#654321")
        self.assertEqual(c[key("strokeWidth")], "2")
        self.assertEqual(c[key("strokeLineCap")], "round")
        self.assertEqual(c[key("pathData")], "M1 2 L3 4")

    def test_unknown_attributes_and_paint_values_fail_closed(self):
        for xml in (
            '<rect width="10" height="10" transform="scale(2)"/>',
            '<image href="remote.png"/>',
            '<rect width="10" height="10" fill="url(#gradient)"/>',
            '<rect width="10" height="10" fill="currentColor"/>',
            '<path d="M0 0" stroke="#123456" stroke-linecap="unknown"/>',
            '<path d="M0 0" stroke="#123456" stroke-width="-1"/>',
            '<rect width="-1" height="10"/>',
            '<circle cx="NaN" cy="0" r="1"/>',
            '<rect width="10" height="10" rx="-1"/>',
        ):
            with self.subTest(xml=xml), self.assertRaises(ValueError):
                self.convert(xml)

    def test_svg_dimensions_and_inherited_color(self):
        root = self.convert('<rect width="100" height="80"/>', 'fill="#ABCDEF"')
        self.assertEqual(root.attrib[vectors.attr("width")], "50dp")
        self.assertEqual(root.attrib[vectors.attr("height")], "40dp")
        self.assertEqual(root.find("path").attrib[vectors.attr("fillColor")], "#ABCDEF")
        self.source.write_text('<svg width="101" height="81" viewBox="0 0 101 81"/>')
        root = ET.fromstring(vectors.render(self.source))
        self.assertEqual(root.attrib[vectors.attr("width")], "50.5dp")
        self.assertEqual(root.attrib[vectors.attr("height")], "40.5dp")
        self.source.write_text('<svg width="0" height="81" viewBox="0 0 0 81"/>')
        with self.assertRaises(ValueError):
            vectors.render(self.source)
