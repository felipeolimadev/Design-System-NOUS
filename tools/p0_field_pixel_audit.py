"""Targeted rendered-pixel audit of the API35 neutral field specimen.

Regions were visually inspected on the 974x654, 420dpi af9c80a capture.
Do not reuse for other layouts without reviewing the coordinates. This
measures the sampled solid color cores, not antialiased glyph edges,
all control states, or whole-screen accessibility.
"""
import argparse
import hashlib
import json
import re
from collections import Counter
from pathlib import Path
from PIL import Image
import p0_palette_audit as palette

SIZE = (974, 654)
FIELD = (78, 205, 400, 270)
EDGE = (40, 205, 55, 265)
OUTSIDE = (30, 205, 40, 265)


def rgb8(role):
    return tuple(round(v * 255) for v in palette.rgb(role))


def contrast(a, b):
    return palette.contrast(tuple(v / 255 for v in a), tuple(v / 255 for v in b))


def inspect(path, theme, variant):
    if theme not in ("light", "dark") or variant not in (0, 1):
        raise ValueError("Only enabled normal/error specimens are supported")
    with Image.open(path) as image:
        if image.format != "PNG" or image.size != SIZE:
            raise ValueError("Unreviewed capture format or dimensions")
        im = image.convert("RGBA")
        if im.getextrema()[3] != (255, 255):
            raise ValueError("Transparent capture requires separate review")
        im = im.convert("RGB")
    field, edge, outside = (Counter(im.crop(box).getdata()) for box in (FIELD, EDGE, OUTSIDE))
    fg = rgb8(theme + ".ink")
    bg = field.most_common(1)[0][0]
    outer = outside.most_common(1)[0][0]
    if field[fg] < 10 or bg != rgb8(theme + ".surface"):
        raise ValueError("Expected field text/background cores not observed")
    # Report actual dominant non-background edge candidates, but refuse
    # to classify arbitrary pixels as a border. Known semantic roles only.
    roles = ("border", "secondary", "error", "olive")
    candidates = [(edge[rgb8(theme + "." + role)], role) for role in roles]
    count, role = max(candidates)
    if count < 10:
        raise ValueError("No known outline color core observed")
    color = rgb8(theme + "." + role)
    inside_ratio, outside_ratio = contrast(color, bg), contrast(color, outer)
    return {"file": path.name, "sha256": hashlib.sha256(path.read_bytes()).hexdigest(),
            "theme": theme, "variant": variant, "size": list(SIZE),
            "text_rgb": fg, "inside_rgb": bg, "outside_rgb": outer,
            "outline_role": role, "outline_rgb": color,
            "outline_exact_pixels": count, "text_exact_pixels": field[fg],
            "text_ratio": contrast(fg, bg), "outline_inside_ratio": inside_ratio,
            "outline_outside_ratio": outside_ratio,
            "outline_minimum": min(inside_ratio, outside_ratio),
            "outline_meets_3": min(inside_ratio, outside_ratio) >= 3,
            "text_meets_4_5": contrast(fg, bg) >= 4.5}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("captures", type=Path)
    parser.add_argument("--sha", required=True)
    parser.add_argument("--run", required=True)
    args = parser.parse_args()
    if not re.fullmatch(r"[0-9a-f]{40}", args.sha) or not re.fullmatch(r"[1-9]\d*", args.run):
        parser.error("Exact provenance required")
    rows = [inspect(args.captures / f"{theme}-factor-states-{variant}.png", theme, variant)
            for theme in ("light", "dark") for variant in (0, 1)]
    print(json.dumps({"source_sha": args.sha, "run": args.run, "api": 35,
                      "regions": {"field": FIELD, "edge": EDGE, "outside": OUTSIDE},
                      "measurements": rows, "visual_approval": False}, indent=2))
    # Diagnostic report: known failed contrast is evidence, not a passing gate.


if __name__ == "__main__":
    main()
