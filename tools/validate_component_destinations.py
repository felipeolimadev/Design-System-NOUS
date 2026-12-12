#!/usr/bin/env python3
"""Validate the G01–G37 catalogue migration without removing legacy APIs or routes."""
import argparse
from collections import defaultdict
import json
from pathlib import Path
import re
import unicodedata

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "spatial-sample/src/main/assets"
GROUPS = ("actions", "communication", "containment", "navigation", "selection", "text")
IDS = tuple(f"G{i:02d}" for i in range(1, 38))
MISSING = {"G03", "G04", "G08", "G09", "G10", "G11", "G14", "G17", "G21", "G25"}
GROUP_MEMBERS = {
    "actions": {"G01", "G02", "G03", "G04", "G05", "G06", "G07", "G08", "G35"},
    "communication": {"G11", "G12", "G19", "G31", "G36"},
    "containment": {"G16", "G17", "G20", "G21", "G24", "G25", "G26", "G37"},
    "navigation": {"G13", "G14", "G15", "G18", "G33"},
    "selection": {"G09", "G10", "G22", "G23", "G27", "G28", "G30", "G32"},
    "text": {"G29", "G34"},
}


def normalized(text):
    return " ".join("".join(c for c in unicodedata.normalize("NFKD", text)
                            if not unicodedata.combining(c)).lower().split())


def legacy_inventory(tsv):
    inventory = defaultdict(list)
    nodes = set()
    for line in tsv.splitlines():
        if not line.strip():
            continue
        fields = line.split("\t")
        if len(fields) != 4 or any(not v.strip() for v in fields):
            raise ValueError("Malformed legacy TSV row")
        family, api, node, axes = fields
        if not re.fullmatch(r"[A-Za-z][A-Za-z0-9]*", api):
            raise ValueError(f"Invalid legacy API: {api}")
        if not re.fullmatch(r"\d+:\d+", node) or node in nodes:
            raise ValueError(f"Invalid or duplicate Figma node: {node}")
        nodes.add(node)
        inventory[api].append({"family": family, "node": node, "axes": axes})
    if (len(inventory), len(nodes)) != (71, 342):
        raise ValueError("Legacy baseline changed; review migration and version the contract")
    return dict(inventory)


def normative_mapping(plan):
    sections = re.split(r"^### (G\d{2}) · .*\n", plan, flags=re.MULTILINE)
    result = {}
    for i in range(1, len(sections), 2):
        destination, section = sections[i:i + 2]
        line = next((line for line in section.splitlines() if line.startswith("**")), "")
        if destination in result or not (line.startswith("**Criar**") or line.startswith("**Consolidar e completar**")):
            raise ValueError(f"Invalid normative destination: {destination}")
        result[destination] = re.findall(r"`([A-Za-z][A-Za-z0-9]*)`", line)
    if set(result) != set(IDS):
        raise ValueError("Normative destination set changed; review the manifest")
    return result


def build_index(manifest, tsv, web_components, plan, *, live=False):
    if manifest.get("schema") != 1:
        raise ValueError("Unsupported destination schema")
    inventory = legacy_inventory(tsv)
    normative = normative_mapping(plan)
    groups = manifest["groups"]
    if tuple(g["id"] for g in groups) != GROUPS or any(not g["name"].strip() for g in groups):
        raise ValueError("Expected six ordered functional groups")
    destinations = manifest["destinations"]
    if tuple(d["id"] for d in destinations) != IDS:
        raise ValueError("Expected G01–G37 in order, without omissions or duplicates")
    if len(web_components) != len(set(web_components)) or not set(web_components) <= set(inventory):
        raise ValueError("Invalid WebAssembly inventory")
    web_set = set(web_components)
    legacy_owners = {}
    alias_owners = {}
    missing = set()
    candidates = {}
    allowed_candidates = {"G25": ["NousDivider", "NousVerticalDivider"]}

    def claim_alias(term, owner):
        key = normalized(term)
        if not key or alias_owners.setdefault(key, owner) != owner:
            raise ValueError(f"Empty or conflicting alias: {term!r}")

    def claim_api(api, owner):
        if api not in inventory or api in legacy_owners:
            raise ValueError(f"Unknown or duplicate legacy API: {api}")
        legacy_owners[api] = owner

    for item in destinations:
        id_ = item["id"]
        if item["group"] not in GROUP_MEMBERS or id_ not in GROUP_MEMBERS[item["group"]]:
            raise ValueError(f"Wrong functional group: {id_}")
        if not item["purpose"].strip():
            raise ValueError(f"Missing purpose: {id_}")
        if item["legacy"] != normative[id_]:
            raise ValueError(f"Normative mapping mismatch: {id_}")
        if item["legacy"]:
            if item["example"] not in item["legacy"]:
                raise ValueError(f"Invalid legacy specimen: {id_}")
        else:
            missing.add(id_)
            if item["example"] is not None:
                raise ValueError(f"Missing family cannot claim a specimen: {id_}")
        candidate = item.get("candidate_apis", [])
        if candidate:
            if item["legacy"] or candidate != allowed_candidates.get(id_) or any(api in inventory for api in candidate):
                raise ValueError(f"Invalid candidate API mapping: {id_}")
            candidates[id_] = candidate
        labels = item.get("variant_labels", {})
        linked_specimens = {"NousSettingsSwitch"} if id_ == "G32" else set()
        known = set(item["legacy"]) | set(candidate) | linked_specimens
        if not isinstance(labels, dict) or set(labels) - known or any(
                not isinstance(label, str) or not normalized(label) for label in labels.values()):
            raise ValueError(f"Invalid variant labels: {id_}")
        if len({normalized(label) for label in labels.values()}) != len(labels):
            raise ValueError(f"Duplicate variant label: {id_}")
        for term in [item["name"], item["english"], *item["aliases"], *item["legacy"], *candidate]:
            claim_alias(term, id_)
        for api in item["legacy"]:
            claim_api(api, id_)
    if missing != MISSING:
        raise ValueError("Missing family baseline changed; revise the migration explicitly")

    auxiliary = manifest["auxiliary"]
    allowed_kinds = {"material", "recipe", "layout", "experimental"}
    for item in auxiliary:
        api, destination, related = item["api"], item["destination"], item["related"]
        if item["kind"] not in allowed_kinds or item["documentation"] not in {"materials.html", "patterns.html"}:
            raise ValueError(f"Invalid auxiliary classification: {api}")
        if destination is not None and destination not in IDS:
            raise ValueError(f"Unknown auxiliary destination: {api}")
        if len(related) != len(set(related)) or destination in related or not set(related) <= set(IDS):
            raise ValueError(f"Invalid related destinations: {api}")
        if (item["kind"] in {"recipe", "experimental"}) != (destination is not None):
            raise ValueError(f"Auxiliary destination required only for recipes/studies: {api}")
        claim_api(api, destination or f"aux:{api}")
        claim_alias(api, destination or f"aux:{api}")
    if len(auxiliary) != 13 or len(legacy_owners) != 71 or set(legacy_owners) != set(inventory):
        raise ValueError("Orphaned or omitted legacy API; preserve all 71 routes")

    def specimen(api):
        return {"api": api, "route": f"components/{api}.html",
                "figma_variants": inventory[api], "web_listed": api in web_set,
                "web_available": bool(live and api in web_set)}

    enriched = []
    for item in destinations:
        id_ = item["id"]
        search_terms = sorted(k for k, v in alias_owners.items() if v == id_)
        enriched.append({**item, "search_terms": search_terms,
                         "android_status": "legacy_catalogued" if item["legacy"] else "candidate_android" if id_ in candidates else "missing",
                         "specimens": [specimen(api) for api in item["legacy"]]})
    return {"schema": 1, "groups": groups, "destinations": enriched,
            "auxiliary": [{**item, "specimen": specimen(item["api"])} for item in auxiliary],
            "counts": {"destinations": 37, "legacy_apis": 71, "figma_variants": 342,
                       "primary_apis": 58, "auxiliary_apis": 13, "missing_destinations": len(missing - candidates.keys()), "candidate_destinations": len(candidates)}}


def read_index(*, live=False):
    return build_index(json.loads((ASSETS / "component-destinations.json").read_text(encoding="utf-8")),
                       (ASSETS / "figma-catalogue.tsv").read_text(encoding="utf-8"),
                       json.loads((ROOT / "reference/web-components.json").read_text(encoding="utf-8")),
                       (ROOT / "docs/NOUS-M3.md").read_text(encoding="utf-8"), live=live)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", type=Path)
    args = parser.parse_args()
    index = read_index()
    if args.out:
        args.out.write_text(json.dumps(index, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("Destination contract:", index["counts"])
