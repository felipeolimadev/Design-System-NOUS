#!/usr/bin/env python3
"""Pair actual catalogue screenshots for owner review, never approve goldens."""
import argparse
import hashlib
import json
from pathlib import Path

from PIL import Image, ImageDraw
from visual_diff import load_png

STATES = {
    "buttons": ("button-default", "button-pressed-reference", "button-focused-reference", "button-disabled"),
    "controls": ("field-default", "field-disabled", "field-error", "switch-off", "switch-on", "switch-disabled", "card-collapsed", "card-expanded"),
    "password": ("password-hidden", "password-visible", "password-disabled"),
    "search": ("search-empty", "search-filled"),
}
OVERLAYS = {
    "overlay-fields": ("overlay-select", "overlay-menu"),
    "overlay-dialogs": ("overlay-dialog", "overlay-permission-rationale"),
    "overlay-sheets": ("overlay-sheet", "overlay-action-sheet"),
    "overlay-detents": ("overlay-detent-partial", "overlay-detent-expanded"),
}
INSTRUMENTS = {
    "instruments": ("slider-default", "slider-disabled", "range-default", "range-disabled",
                    "precision-slider-default", "precision-slider-disabled"),
}
FOCUS = {
    "focus": ("button-focused-actual", "field-focused-actual"),
}
ACCESSIBILITY = {
    "accessibility": ("button-font130", "field-font130"),
    "accessibility-200": ("button-font200", "field-font200"),
}
GROUPS = {
    "states": STATES,
    "focus": FOCUS,
    "accessibility": ACCESSIBILITY,
    "instruments": INSTRUMENTS,
    "overlays": OVERLAYS,
    "full": {**STATES, **FOCUS, **ACCESSIBILITY, **OVERLAYS, **INSTRUMENTS},
}


def render(source, destination, scope, sha, api):
    destination.mkdir(parents=True, exist_ok=True)
    groups = GROUPS[scope]
    expected = {f"{theme}-{name}.png" for names in groups.values()
                for name in names for theme in ("light", "dark")}
    files = {p.name: p for p in source.glob("*.png")}
    issues = [f"missing {name}" for name in sorted(expected - files.keys())]
    issues += [f"unexpected {name}" for name in sorted(files.keys() - expected)]
    evidence = {"sha": sha, "api": api, "scope": scope, "status": "candidate-not-approved",
                "captures": [], "boards": [], "issues": issues}
    images = {}
    for name in sorted(expected & files.keys()):
        path = files[name]
        try:
            im = load_png(path)
        except (OSError, ValueError, SyntaxError) as exc:
            issues.append(f"invalid {name}: {exc}")
            continue
        images[name] = im
        evidence["captures"].append({"file": name, "width": im.width, "height": im.height,
                                    "sha256": hashlib.sha256(path.read_bytes()).hexdigest()})
    # Every board uses one uniform scale per light/dark pair, so sizes
    # remain comparable. Never crop or replace a missing screenshot.
    width, gap = 460, 12
    for group, names in groups.items():
        rows = []
        for name in names:
            pair = [images.get(f"{theme}-{name}.png") for theme in ("light", "dark")]
            if any(im is None for im in pair):
                continue
            scale = min(1, width / max(im.width for im in pair), 850 / max(im.height for im in pair))
            pair = [im.resize((max(1, round(im.width * scale)), max(1, round(im.height * scale))),
                              Image.Resampling.LANCZOS) for im in pair]
            rows.append((name, pair))
        if not rows:
            continue
        height = 54 + sum(max(im.height for im in pair) + 38 for _, pair in rows)
        board = Image.new("RGB", (2 * width + 3 * gap, height), "#ffffff")
        draw = ImageDraw.Draw(board)
        draw.text((gap, 8), f"Android API {api} | {sha[:12]} | {group} | candidate", fill="#20231e")
        draw.text((gap, 30), "Light", fill="#20231e")
        draw.text((width + 2 * gap, 30), "Dark", fill="#20231e")
        y = 54
        for name, pair in rows:
            draw.text((gap, y), name, fill="#20231e")
            y += 22
            for i, im in enumerate(pair):
                x = gap + i * (width + gap) + (width - im.width) // 2
                board.paste(im, (x, y))
            y += max(im.height for im in pair) + 16
        filename = f"{group}.png"
        board.save(destination / filename)
        evidence["boards"].append({"file": filename, "pairs": len(rows)})
    (destination / "manifest.json").write_text(json.dumps(evidence, indent=2) + "\n", encoding="utf-8")
    if issues:
        raise ValueError("; ".join(issues))
    return evidence


def main():
    p = argparse.ArgumentParser()
    p.add_argument("source", type=Path)
    p.add_argument("destination", type=Path)
    p.add_argument("--scope", choices=GROUPS, required=True)
    p.add_argument("--sha", required=True)
    p.add_argument("--api", required=True)
    args = p.parse_args()
    try:
        result = render(args.source, args.destination, args.scope, args.sha, args.api)
    except ValueError as exc:
        raise SystemExit(str(exc))
    print(f"Catalogue evidence: {len(result['captures'])} original PNGs, {len(result['boards'])} paired boards; not approved.")


if __name__ == "__main__":
    main()
