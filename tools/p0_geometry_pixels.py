"""Pixel audit for the reviewed 974x653 P0 geometry specimen only."""
import argparse
import hashlib
import json
from pathlib import Path
from PIL import Image, ImageChops

SIZE = (974, 653)
INNER = (53, 218, 921, 480)
CORNERS = ((0,0,100,100), (874,0,974,100), (0,553,100,653), (874,553,974,653))
CANVAS = {"light": (244,241,233), "dark": (32,35,30)}
SHAPES = ("content", "panel", "editorial", "superellipse")


def audit(root):
    rows = []
    for theme, canvas in CANVAS.items():
        counts = []
        for i, shape in enumerate(SHAPES):
            path = root / f"{theme}-factor-geometry-{i}.png"
            with Image.open(path) as im:
                if im.format != "PNG" or im.size != SIZE:
                    raise ValueError("Unreviewed capture geometry: " + path.name)
                im = im.convert("RGBA")
                if im.getchannel("A").getextrema() != (255,255):
                    raise ValueError("Non-opaque capture: " + path.name)
                rgb = im.convert("RGB")
            inner = rgb.crop(INNER)
            if i == 0:
                baseline = inner
            changed = sum(p != (0,0,0) for p in ImageChops.difference(baseline,inner).getdata())
            if changed:
                raise ValueError(f"Inner specimen changed: {path.name}, {changed} pixels")
            corner = [sum(p == canvas for p in rgb.crop(box).getdata()) for box in CORNERS]
            counts.append(corner)
            rows.append({"file":path.name,"theme":theme,"shape":shape,"inner_changed_pixels":changed,
                         "corner_canvas_pixels":corner,"sha256":hashlib.sha256(path.read_bytes()).hexdigest()})
        a,b,c,d = counts
        if not (all(x < y < z for x,y,z in zip(a,d,b)) and c[0]>c[1] and c[3]>c[2]):
            raise ValueError("Corner distinction missing: " + theme)
    return rows


if __name__ == "__main__":
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("captures",type=Path)
    a=p.parse_args()
    print(json.dumps({"measurements":audit(a.captures),"visual_approval":False},indent=2))
