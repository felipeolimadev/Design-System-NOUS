#!/usr/bin/env python3
"""Check the pinned Figma catalogue contract, not visual or live Figma parity."""
from collections import Counter
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "spatial-sample/src/main/assets/figma-catalogue.tsv"
RENDERER = ROOT / "spatial-sample/src/review/java/com/felipeserver/nous/spatial/sample/ContinuousCatalogueActivity.kt"


def validate(manifest, renderer, expected=(342, 71, 19)):
    rows = []
    ids = set()
    signatures = set()
    component_families = {}
    for line_no, line in enumerate(manifest.splitlines(), 1):
        if not line.strip():
            continue
        fields = line.split("\t")
        if len(fields) != 4 or any(not f.strip() for f in fields):
            raise ValueError(f"line {line_no}: expected four nonempty TSV fields")
        family, component, node, raw = fields
        if not re.fullmatch(r"[0-9]+:[0-9]+", node) or node in ids:
            raise ValueError(f"line {line_no}: invalid or duplicate node {node}")
        ids.add(node)
        axes = {}
        for item in raw.split(", "):
            k, sep, v = item.partition("=")
            if not sep or not k.strip() or not v.strip() or k in axes:
                raise ValueError(f"line {line_no}: malformed or duplicate axis {item}")
            axes[k] = v
        theme = axes.get("Theme")
        if theme not in ("Light", "Dark"):
            raise ValueError(f"line {line_no}: invalid theme {theme}")
        if component_families.setdefault(component, family) != family:
            raise ValueError(f"component {component}: multiple families")
        key = (family, component, tuple(sorted((k, v) for k, v in axes.items() if k != "Theme")))
        signature = (theme, key)
        if signature in signatures:
            raise ValueError(f"line {line_no}: duplicate variant signature {signature}")
        signatures.add(signature)
        rows.append((theme, key, axes))

    counts = (len(rows), len(component_families), len(set(component_families.values())))
    if counts != expected:
        raise ValueError(f"catalogue counts {counts}, expected {expected}")
    light = [key for theme, key, _ in rows if theme == "Light"]
    dark = [key for theme, key, _ in rows if theme == "Dark"]
    if light != dark or [theme for theme, _, _ in rows] != ["Light"] * len(light) + ["Dark"] * len(dark):
        raise ValueError("themes must contain identical variants in identical Light-then-Dark order")

    def contiguous(sequence):
        closed = set()
        previous = None
        for item in sequence:
            if item != previous:
                if item in closed:
                    return False
                closed.add(item)
                previous = item
        return True

    for keys in (light, dark):
        if not contiguous([key[0] for key in keys]) or not contiguous([key[:2] for key in keys]):
            raise ValueError("families and components must be contiguous within each theme")

    # This is a deliberately narrow source check of the existing explicit
    # CatalogueSpecimen dispatch, not a Kotlin parser or runtime coverage proof.
    marker = "when (e.component) {"
    end = 'else -> error("Unmapped component: "+e.component)'
    if renderer.count(marker) != 1 or end not in renderer.split(marker, 1)[1]:
        raise ValueError("catalogue renderer dispatch shape changed; review validator")
    body = renderer.split(marker, 1)[1].split(end, 1)[0]
    branches = list(re.finditer(r'^ {12}"(\w+)"\s*->', body, re.MULTILINE))
    names = [m.group(1) for m in branches]
    duplicate = sorted(n for n, count in Counter(names).items() if count > 1)
    missing = sorted(set(component_families) - set(names))
    extra = sorted(set(names) - set(component_families))
    if duplicate or missing or extra:
        raise ValueError(f"renderer mismatch: missing={missing}, extra={extra}, duplicate={duplicate}")
    for i, branch in enumerate(branches):
        block = body[branch.end():branches[i + 1].start() if i + 1 < len(branches) else len(body)]
        required = set(re.findall(r'e\.axes\.getValue\("([^"]+)"\)', block))
        for _, key, axes in rows:
            if key[1] == branch.group(1) and not required.issubset(axes):
                raise ValueError(f"{key[1]}: missing required axes {sorted(required - axes.keys())}")
    return {"variants": len(rows), "components": len(names), "families": counts[2],
            "per_theme": len(light)}


if __name__ == "__main__":
    result = validate(MANIFEST.read_text(encoding="utf-8"), RENDERER.read_text(encoding="utf-8"))
    print("Pinned catalogue contract:", result)
