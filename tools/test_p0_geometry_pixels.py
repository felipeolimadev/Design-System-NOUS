"""Synthetic fixtures test the historical geometry auditor, not NOUS visuals."""
import tempfile
import unittest
from pathlib import Path
from PIL import Image, ImageDraw
from p0_geometry_pixels import audit, SIZE, INNER, CORNERS, CANVAS

class GeometryPixelsTest(unittest.TestCase):
    def setUp(self):
        self.temp=tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root=Path(self.temp.name)
        for theme,canvas in CANVAS.items():
            for v,widths in enumerate(((15,)*4,(40,)*4,(50,15,15,50),(25,)*4)):
                im=Image.new("RGB",SIZE,"white")
                d=ImageDraw.Draw(im)
                for box,w in zip(CORNERS,widths):
                    x,y,_,_=box
                    d.rectangle((x,y,x+w-1,y+99),fill=canvas)
                im.save(self.root/f"{theme}-factor-geometry-{v}.png")
    def test_complete(self):
        self.assertEqual(len(audit(self.root)),8)
    def test_inner_change(self):
        p=self.root/"light-factor-geometry-3.png"
        with Image.open(p) as im:
            changed=im.copy()
        changed.putpixel((100,300),(0,0,0))
        changed.save(p)
        with self.assertRaisesRegex(ValueError,"Inner specimen changed"):
            audit(self.root)
    def test_missing(self):
        (self.root/"light-factor-geometry-1.png").unlink()
        with self.assertRaises(FileNotFoundError):
            audit(self.root)
    def test_shape_distinction(self):
        p=self.root/"light-factor-geometry-3.png"
        p.write_bytes((self.root/"light-factor-geometry-0.png").read_bytes())
        with self.assertRaisesRegex(ValueError,"Corner distinction missing"):
            audit(self.root)
