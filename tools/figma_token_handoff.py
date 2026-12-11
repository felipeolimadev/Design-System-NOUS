"""Deterministic NOUS token-to-Figma mapping plan; does not mutate Figma."""
import argparse
import json
from pathlib import Path
import generate_tokens as gen

LEVELS = ("primitive", "semantic", "component")
THEMES = ("Light", "Dark")


def leaves(node, prefix=()):
    for key, value in node.items():
        if key.startswith("$"):
            continue
        path = prefix + (key,)
        if "$value" in value:
            yield ".".join(path), value
        else:
            yield from leaves(value, path)


def identity(path):
    parts = path.split(".")
    if parts[0] not in LEVELS:
        raise ValueError("Unexpected token namespace: " + path)
    themed = parts[1] in ("light", "dark")
    name = "/".join(parts[2:] if themed else parts[1:])
    return (parts[0] + ("/Colors" if themed else "/Foundation"), name,
            parts[1].capitalize() if themed else "Default")


def unit(path, kind):
    if kind == "color":
        return "sRGB"
    if kind == "duration":
        return "ms"
    key = path.split(".")[-1]
    if kind == "dimension":
        return "sp" if (".typography." in path or key in ("displaySize", "displayLine")) else "dp"
    if ".typography." in path and key.endswith("Tracking"):
        return "sp"
    if key == "capsulePercent":
        return "percent"
    if key == "technicalHeadlines":
        return "0/1"
    if ".material." in path or ".procedural." in path:
        return "fraction"
    raise ValueError("Unclassified number role: " + path)


def literal(value, kind):
    if kind == "color":
        r, g, b = value["components"]
        return {"r": r, "g": g, "b": b, "a": value.get("alpha", 1)}
    if kind in ("dimension", "duration"):
        return value["value"]
    return value


def build():
    gen.validate(gen.DATA)
    records = {}
    for path, token in leaves(gen.DATA):
        collection, name, mode = identity(path)
        key = collection + "/" + name
        kind = token["$type"]
        spec = records.setdefault(key, {
            "collection": collection, "name": name,
            "resolvedType": "COLOR" if kind == "color" else "FLOAT",
            "dtcgType": kind, "androidUnit": unit(path, kind), "modes": {}
        })
        if spec["dtcgType"] != kind or spec["androidUnit"] != unit(path, kind) or mode in spec["modes"]:
            raise ValueError("Variable collision or type mismatch: " + path)
        raw = token["$value"]
        item = {"source": path, "resolved": literal(gen.resolve(path), kind)}
        if isinstance(raw, str) and raw.startswith("{") and raw.endswith("}"):
            target_path = raw[1:-1]
            coll, target, target_mode = identity(target_path)
            # Figma aliases target a variable ID, not a mode. Reject any
            # cross-mode alias that cannot be represented by this mode plan.
            if target_mode != mode:
                raise ValueError("Cross-mode alias needs explicit review: " + path)
            item["alias"] = {"collection": coll, "name": target, "source": target_path}
        else:
            item["value"] = literal(raw, kind)
        spec["modes"][mode] = item
    collections = {}
    for spec in records.values():
        name = spec["collection"]
        expected = THEMES if name.endswith("/Colors") else ("Default",)
        if set(spec["modes"]) != set(expected):
            raise ValueError("Incomplete variable modes: " + name + "/" + spec["name"])
        coll = collections.setdefault(name, {"name": name, "modes": list(expected), "variables": []})
        coll["variables"].append(spec)
        for mode, item in spec["modes"].items():
            if "alias" in item:
                target = item["alias"]
                target_spec = records[target["collection"] + "/" + target["name"]]
                if target_spec["modes"][mode]["resolved"] != item["resolved"]:
                    raise ValueError("Resolved alias mismatch: " + item["source"])
    return {
        "schema": 1, "kind": "figma-handoff-plan",
        "source": "tokens/nous.tokens.json",
        "notes": [
            "Not a Figma REST import payload. Map names to actual collection, mode and variable IDs before applying.",
            "Coordinate Light/Dark modes across all three color collections.",
            "FLOAT values retain their reference design units; never interpret dp/sp as physical device pixels.",
            "Preserve aliases rather than flattening them; no existing Figma variables are edited by this tool."
        ],
        "collections": [collections[k] for k in sorted(collections)],
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    value = json.dumps(build(), indent=2, ensure_ascii=False) + "\n"
    if args.output:
        args.output.write_text(value, encoding="utf-8")
    else:
        print(value, end="")


if __name__ == "__main__":
    main()
