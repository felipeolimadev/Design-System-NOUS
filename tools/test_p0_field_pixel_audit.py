import tempfile
import unittest
from pathlib import Path
from PIL import Image, ImageDraw
import p0_field_pixel_audit as audit


class FieldPixelAuditTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.path = Path(self.temp.name) / "sample.png"

    def fixture(self, role, size=audit.SIZE, text=True):
        im = Image.new("RGB", size, audit.rgb8("light.surface"))
        draw = ImageDraw.Draw(im)
        if text:
            draw.rectangle((90, 220, 110, 240), fill=audit.rgb8("light.ink"))
        draw.rectangle((44, 210, 45, 260), fill=audit.rgb8("light." + role))
        im.save(self.path)

    def test_decorative_outline_detected(self):
        self.fixture("border")
        result = audit.inspect(self.path, "light", 0)
        self.assertFalse(result["outline_meets_3"])
        self.assertTrue(result["text_meets_4_5"])
        self.assertEqual(result["outline_role"], "border")

    def test_semantic_outline(self):
        self.fixture("secondary")
        self.assertTrue(audit.inspect(self.path, "light", 0)["outline_meets_3"])

    def test_unreviewed_size_and_missing_text_rejected(self):
        self.fixture("border", (500, 500))
        with self.assertRaises(ValueError):
            audit.inspect(self.path, "light", 0)
        self.fixture("border", text=False)
        with self.assertRaises(ValueError):
            audit.inspect(self.path, "light", 0)
