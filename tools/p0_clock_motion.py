"""Inventory deterministic Compose-clock captures without claiming frame pacing."""
import argparse
import hashlib
import json
from pathlib import Path
from PIL import Image, ImageChops

PHASES = ("before", "early", "middle", "settled")


def audit(root):
    rows, issues = [], []
    for variant in range(3):
        images, times, files = [], [], []
        for phase in PHASES:
            stem = root / f"variant-{variant}-{phase}"
            png, txt = stem.with_suffix(".png"), stem.with_suffix(".txt")
            try:
                with Image.open(png) as im:
                    if im.format != "PNG":
                        raise ValueError("Expected PNG")
                    im.load()
                    images.append(im.convert("RGB"))
                elapsed = int(txt.read_text())
                times.append(elapsed)
                files.append({"file": png.name, "sha256": hashlib.sha256(png.read_bytes()).hexdigest(),
                              "clock_ms": elapsed, "size": list(images[-1].size)})
            except (OSError, ValueError) as exc:
                issues.append(f"{stem.name}: {exc}")
        if len(files) != 4:
            continue
        if times[0] != 0 or any(b <= a for a, b in zip(times, times[1:])):
            issues.append(f"variant {variant}: invalid clock offsets {times}")
        if len({im.size for im in images}) != 1:
            issues.append(f"variant {variant}: inconsistent capture bounds")
            continue
        equal = lambda a, b: ImageChops.difference(a, b).getbbox() is None
        if equal(images[0], images[-1]):
            issues.append(f"variant {variant}: unchanged selection image")
        rows.append({"variant": variant, "captures": files,
                     "early_equals_settled": equal(images[1], images[-1]),
                     "middle_equals_settled": equal(images[2], images[-1])})
    return {"variants": rows, "issues": issues, "visual_approval": False,
            "scope": "Compose logical clock, semantics click, light neutral fixture; not real-time motion, touch deformation, reduced motion or GPU performance"}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("captures", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    result = audit(args.captures)
    args.output.write_text(json.dumps(result, indent=2) + "\n")
    print(f"Logical-clock review: {len(result['variants'])}/3 variants; {len(result['issues'])} issues")
    raise SystemExit(int(bool(result["issues"])))
