"""Inventory the real debug icon board; directional equality is diagnostic."""
import argparse
import hashlib
import json
from pathlib import Path
from PIL import Image, ImageChops, ImageOps

THEMES=("light","dark")
STATES=("board-navigation","board-commands","board-instrument",
        "ltr-back","rtl-back","ltr-search","rtl-search","unselected","selected")


def inspect(root):
    records, issues, comparisons = [], [], []
    for theme in THEMES:
        images = {}
        for state in STATES:
            name=f"{theme}-{state}.png"
            p=root/name
            try:
                with Image.open(p) as im:
                    if im.format != "PNG":
                        raise ValueError("expected PNG")
                    im.load()
                    images[state]=im.convert("RGB")
                    records.append({"file":name,"size":list(im.size),
                                    "sha256":hashlib.sha256(p.read_bytes()).hexdigest()})
            except (OSError,ValueError) as exc:
                issues.append(f"{name}: {exc}")
        for glyph in ("back","search"):
            a,b=images.get("ltr-"+glyph),images.get("rtl-"+glyph)
            if a is None or b is None:
                continue
            if a.size != b.size:
                issues.append(f"{theme}/{glyph}: differing dimensions")
                continue
            comparisons.append({"theme":theme,"glyph":glyph,
                "identical":ImageChops.difference(a,b).getbbox() is None,
                "exact_mirror":ImageChops.difference(ImageOps.mirror(a),b).getbbox() is None})
        a,b=images.get("unselected"),images.get("selected")
        if a is not None and b is not None:
            if a.size != b.size:
                issues.append(f"{theme}: selection dimensions changed")
            elif ImageChops.difference(a,b).getbbox() is None:
                issues.append(f"{theme}: identical selected/unselected")
    return {"captures":records,"comparisons":comparisons,"issues":issues,
            "visual_approval":False,
            "scope":"Existing original symbols and legacy Back; exact pixel comparison is diagnostic, not optical approval or a new filled glyph set."}


if __name__ == "__main__":
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("captures",type=Path)
    p.add_argument("output",type=Path)
    a=p.parse_args()
    r=inspect(a.captures)
    a.output.write_text(json.dumps(r,indent=2)+"\n")
    print(f"Icon evidence: {len(r['captures'])}/18 captures; {len(r['issues'])} issues")
    raise SystemExit(int(bool(r["issues"])))
