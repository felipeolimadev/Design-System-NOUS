#!/usr/bin/env python3
"""Resolve the NOUS DTCG color/dimension subset and check generated Android source."""
import argparse
import json
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = json.loads((ROOT / "tokens/nous.tokens.json").read_text(encoding="utf-8"))
TARGET = ROOT / "designsystem/src/main/java/com/felipeserver/nous/designsystem/foundation/NousGeneratedTokens.kt"

def resolve(path, seen=()):
    if path in seen:
        raise ValueError("Circular alias: " + path)
    token = DATA
    for segment in path.split("."):
        token = token[segment]
    value = token["$value"]
    kind = token["$type"]
    if isinstance(value, str) and value.startswith("{") and value.endswith("}"):
        target = value[1:-1]
        ref = DATA
        for segment in target.split("."):
            ref = ref[segment]
        if ref["$type"] != kind:
            raise ValueError("Alias type mismatch: " + path)
        return resolve(target, seen + (path,))
    if kind == "number":
        if isinstance(value, bool) or not isinstance(value, (float, int)) or not math.isfinite(value):
            raise ValueError("Invalid number token: " + path)
    elif kind == "dimension":
        if not isinstance(value, dict) or value.get("unit") != "px" or isinstance(value.get("value"), bool) or not isinstance(value.get("value"), (float, int)) or not math.isfinite(value["value"]) or value["value"] < 0:
            raise ValueError("Invalid dimension token: " + path)
    elif kind == "color":
        if not isinstance(value, dict) or value.get("colorSpace") != "srgb":
            raise ValueError("Invalid color token: " + path)
    else:
        raise ValueError("Unsupported token type: " + kind)
    return value

def validate(node, prefix=()):
    for key, val in node.items():
        if key.startswith("$"):
            continue
        path = prefix + (key,)
        if "$value" in val:
            resolve(".".join(path))
        else:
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
            value = resolve("component.spatialCandidate." + profile + "." + key)
            if type(value) is not int or value < 0:
                raise ValueError("Expected non-negative integer spatial role: " + profile + "." + key)
            if key == "technicalHeadlines" and value not in (0, 1):
                raise ValueError("Expected 0/1 technicalHeadlines")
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
