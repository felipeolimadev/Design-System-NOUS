#!/usr/bin/env python3
"""Resolve the NOUS DTCG color/dimension subset and check generated Android source."""
import argparse
import json
import math
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = json.loads((ROOT / "tokens/nous.tokens.json").read_text(encoding="utf-8"))
TARGET = ROOT / "designsystem/src/main/java/com/felipeserver/nous/designsystem/foundation/NousGeneratedTokens.kt"

def token_at(path):
    token = DATA
    for segment in path.split("."):
        if not segment or not isinstance(token, dict) or segment not in token:
            raise ValueError("Unknown token: " + path)
        token = token[segment]
    if not isinstance(token, dict) or "$value" not in token or "$type" not in token:
        raise ValueError("Expected typed token: " + path)
    return token


def resolve(path, seen=()):
    if path in seen:
        raise ValueError("Circular alias: " + path)
    token = token_at(path)
    value = token["$value"]
    kind = token["$type"]
    if isinstance(value, str) and value.startswith("{") and value.endswith("}"):
        target = value[1:-1]
        ref = token_at(target)
        if ref["$type"] != kind:
            raise ValueError("Alias type mismatch: " + path)
        return resolve(target, seen + (path,))
    if kind == "number":
        if isinstance(value, bool) or not isinstance(value, (float, int)) or not math.isfinite(value):
            raise ValueError("Invalid number token: " + path)
    elif kind == "dimension":
        if not isinstance(value, dict) or value.get("unit") != "px" or isinstance(value.get("value"), bool) or not isinstance(value.get("value"), (float, int)) or not math.isfinite(value["value"]) or value["value"] < 0:
            raise ValueError("Invalid dimension token: " + path)
    elif kind == "duration":
        if (not isinstance(value, dict) or value.get("unit") != "ms"
                or type(value.get("value")) not in (int, float)
                or not math.isfinite(value["value"]) or value["value"] < 0):
            raise ValueError("Invalid duration token: " + path)
    elif kind == "color":
        if not isinstance(value, dict) or value.get("colorSpace") != "srgb":
            raise ValueError("Invalid color token: " + path)
        components = value.get("components")
        hex_value = value.get("hex")
        if (not isinstance(components, list) or len(components) != 3
                or any(type(x) not in (int, float) or not math.isfinite(x)
                       or not 0 <= x <= 1 for x in components)
                or not isinstance(hex_value, str)
                or re.fullmatch(r"#[0-9a-fA-F]{6}", hex_value) is None):
            raise ValueError("Invalid sRGB components/hex: " + path)
        actual = "#" + "".join(f"{round(x * 255):02X}" for x in components)
        if actual != hex_value.upper():
            raise ValueError("sRGB components disagree with hex: " + path)
        # This project's generated palette is opaque; never silently drop alpha.
        if "alpha" in value and (type(value["alpha"]) not in (int, float) or value["alpha"] != 1):
            raise ValueError("Unsupported non-opaque color: " + path)
    else:
        raise ValueError("Unsupported token type: " + kind)
    return value

def validate(node, prefix=()):
    for key, val in node.items():
        if key.startswith("$"):
            continue
        path = prefix + (key,)
        if not isinstance(val, dict):
            raise ValueError("Invalid token/group: " + ".".join(path))
        if "$value" in val:
            resolve(".".join(path))
        else:
            if "$type" in val:
                raise ValueError("Typed token missing value: " + ".".join(path))
            validate(val, path)

def cap(value):
    return value[0].upper() + value[1:]

def generate():
    validate(DATA)
    lines = [
        "package com.felipeserver.nous.designsystem.foundation", "",
        "import androidx.compose.ui.graphics.Color", "import androidx.compose.ui.unit.dp", "",
        "// Generated from tokens/nous.tokens.json. Do not edit manually.",
        "internal object NousGeneratedTokens {"
    ]
    for mode in ("light", "dark"):
        for key in DATA["semantic"][mode]:
            value = resolve("semantic." + mode + "." + key)
            hex_value = value["hex"][1:].upper()
            actual = "".join(f"{round(x * 255):02X}" for x in value["components"])
            if value["colorSpace"] != "srgb" or hex_value != actual:
                raise ValueError("Invalid sRGB token: " + key)
            lines.append(f"    val {mode}{cap(key)} = Color(0xFF{hex_value})")
    for group in ("spacing", "radius", "elevation"):
        for key in DATA["semantic"][group]:
            value = resolve("semantic." + group + "." + key)
            if value["unit"] != "px" or value["value"] < 0:
                raise ValueError("Invalid dimension token: " + key)
            lines.append(f"    val {group}{cap(key)} = {value['value']}.dp")
    for profile, roles in DATA["component"]["spatialCandidate"].items():
        for key in roles:
            path = "component.spatialCandidate." + profile + "." + key
            value = resolve(path)
            kind = token_at(path)["$type"]
            if profile == "typography":
                if key.endswith("Tracking"):
                    # Signed reference design units; mapped to sp by Android.
                    if kind != "number" or not -4 <= value <= 4:
                        raise ValueError("Expected typography tracking in [-4,4]: " + path)
                    lines.append(f"    const val spatialTypography{cap(key)} = {float(value)}f")
                else:
                    if kind != "dimension" or type(value["value"]) is not int or value["value"] <= 0:
                        raise ValueError("Expected positive integral typography dimension: " + path)
                    if key.endswith("Line"):
                        size = resolve(path[:-4] + "Size")["value"]
                        if value["value"] < size:
                            raise ValueError("Line height below font size: " + path)
                    lines.append(f"    const val spatialTypography{cap(key)} = {value['value']}")
                continue
            if profile in ("material", "procedural"):
                if kind != "number" or not 0 <= value <= 1:
                    raise ValueError("Expected material fraction in [0,1]: " + path)
                # Kotlin Float literals; avoid integer suffixes such as 1f from JSON ints.
                lines.append(f"    const val spatial{cap(profile)}{cap(key)} = {float(value)}f")
                continue
            if key.endswith("Millis"):
                if kind != "duration":
                    raise ValueError("Expected duration role: " + path)
                value = value["value"]
            elif (profile == "geometry" and key != "capsulePercent") or key in (
                         "navigationRadius", "contextualRadius", "immersiveNavigationRadius",
                         "immersiveContextualRadius", "workspaceNavigationRadius", "utilityNavigationRadius",
                         "displaySize", "displayLine", "panelRadius", "sectionGap",
                         "contentRadius", "navigationElevation", "immersiveGap", "utilityGap"):
                if kind != "dimension":
                    raise ValueError("Expected dimension role: " + path)
                value = value["value"]
                if key in ("displaySize", "displayLine"):
                    if type(value) is not int or value <= 0:
                        raise ValueError("Expected positive integral display dimension: " + path)
                    if key == "displayLine" and value < resolve(path[:-4] + "Size")["value"]:
                        raise ValueError("Line height below font size: " + path)
            elif kind != "number":
                raise ValueError("Expected legacy number role: " + path)
            if type(value) is not int or value < 0:
                raise ValueError("Expected non-negative integer spatial role: " + profile + "." + key)
            if key == "technicalHeadlines" and value not in (0, 1):
                raise ValueError("Expected 0/1 technicalHeadlines")
            if profile == "geometry" and key == "capsulePercent" and value > 50:
                raise ValueError("Expected capsule percent in [0,50]")
            if profile == "geometry" and key == "touchTarget" and value < 48:
                raise ValueError("Expected spatial touch target >= 48dp")
            lines.append(f"    const val spatial{cap(profile)}{cap(key)} = {value}")
    return "\n".join(lines + ["}", ""])

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    expected = generate()
    if args.check:
        if TARGET.read_text(encoding="utf-8") != expected:
            raise SystemExit("Generated Kotlin is stale: run tools/generate_tokens.py")
    else:
        TARGET.write_text(expected, encoding="utf-8")
    print("NOUS token source and generated Kotlin agree.")

if __name__ == "__main__":
    main()
