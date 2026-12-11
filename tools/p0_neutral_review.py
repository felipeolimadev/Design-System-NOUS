"""Inventory actual neutral factor captures; never award visual approval."""
import argparse
import hashlib
import itertools
import json
import re
from pathlib import Path
from PIL import Image

THEMES = ("light", "dark")
BASE = {"material": 3, "geometry": 3, "typography": 3,
        "density": 3, "interaction": 3, "states": 3}
CURRENT = dict(BASE, geometry=4, typography=4)
# Explicit historical schemas avoid interpreting an old board as current.
SCHEMAS = {"baseline": BASE, "geometry-four": dict(BASE, geometry=4),
           "optical-four": CURRENT}


def review(root, sha, run, api, schema):
    if not re.fullmatch(r"[0-9a-f]{40}", sha):
        raise ValueError("Exact Git SHA required")
    if not re.fullmatch(r"[1-9]\d*", str(run)) or api not in (29, 31, 35):
        raise ValueError("Invalid run or API")
    expected = SCHEMAS[schema]
    captures, issues, comparisons = [], [], []
    for theme in THEMES:
        for factor, count in expected.items():
            group = []
            for variant in range(count):
                name = f"{theme}-factor-{factor}-{variant}.png"
                p = root / name
                if not p.is_file():
                    issues.append("Missing capture: " + name)
                    continue
                try:
                    with Image.open(p) as im:
                        if im.format != "PNG":
                            raise ValueError("Not PNG")
                        im.verify()
                    with Image.open(p) as im:
                        im.load()
                        w, h = im.size
                        rgb = im.convert("RGB")
                        pixel_hash = hashlib.sha256(rgb.tobytes()).hexdigest()
                    record = {"file": name, "theme": theme, "factor": factor,
                              "variant": variant, "width": w, "height": h,
                              "sha256": hashlib.sha256(p.read_bytes()).hexdigest(),
                              "pixels_sha256": pixel_hash}
                    group.append(record)
                    captures.append(record)
                except (OSError, ValueError) as exc:
                    issues.append(f"Invalid capture: {name}: {exc}")
            for a, b in itertools.combinations(group, 2):
                same_size = (a["width"], a["height"]) == (b["width"], b["height"])
                identical = same_size and a["pixels_sha256"] == b["pixels_sha256"]
                comparisons.append({"theme": theme, "factor": factor,
                                    "variants": [a["variant"], b["variant"]],
                                    "same_dimensions": same_size, "identical_pixels": identical})
                # Identical resting selections are expected for motion-only variants.
                # Other equal frames are not necessarily errors (e.g. opaque fallback),
                # but must be reviewed rather than interpreted as visual distinction.
    quality_path = root / "capture-quality.json"
    if quality_path.is_file():
        try:
            quality = json.loads(quality_path.read_text())
            if quality != []:
                issues.append("Existing capture-quality report is not empty")
        except (OSError, ValueError):
            issues.append("Unreadable capture-quality report")
    else:
        issues.append("Missing capture-quality report")
    return {"schema": schema, "source_sha": sha, "run": str(run), "api": api,
            "expected_count": sum(expected.values()) * len(THEMES),
            "captures": captures, "comparisons": comparisons, "issues": issues,
            "visual_approval": False,
            "limitation": "Inventory and exact-pixel comparisons only; not contrast, motion, perceptual quality or owner acceptance."}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("captures", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--sha", required=True)
    parser.add_argument("--run", required=True)
    parser.add_argument("--api", type=int, required=True)
    parser.add_argument("--schema", choices=SCHEMAS, required=True)
    args = parser.parse_args()
    report = review(args.captures, args.sha, args.run, args.api, args.schema)
    args.output.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(f"Neutral inventory: {len(report['captures'])}/{report['expected_count']}; "
          f"{len(report['issues'])} issues; visual approval pending")
    return int(bool(report["issues"]))


if __name__ == "__main__":
    raise SystemExit(main())
