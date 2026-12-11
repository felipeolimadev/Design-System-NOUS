#!/usr/bin/env python3
"""Import only verified, known emulator PNGs from successful NOUS review runs."""
import argparse, hashlib, json, os, re, shutil, subprocess, tempfile
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
REPO = "felipeolimadev/Design-System-NOUS"
DEST = ROOT / "reference/evidence"
MAP = {
 "button-default":"NousButton","button-pressed-reference":"NousButton","button-focused-reference":"NousButton","button-disabled":"NousButton",
 "button-focused-actual":"NousButton","button-font130":"NousButton","button-font200":"NousButton",
 "field-focused-actual":"NousTextField","field-font130":"NousTextField","field-font200":"NousTextField",
 "field-default":"NousTextField","field-disabled":"NousTextField","field-error":"NousTextField",
 "search-empty":"NousSearchBar","search-filled":"NousSearchBar",
 "password-hidden":"NousPasswordField","password-visible":"NousPasswordField","password-disabled":"NousPasswordField",
 "switch-off":"NousSwitch","switch-on":"NousSwitch","switch-disabled":"NousSwitch",
 "card-collapsed":"NousExpandableCard","card-expanded":"NousExpandableCard",
 "overlay-select":"NousSelectField","overlay-dialog":"NousDialog","overlay-permission-rationale":"NousPermissionRationale",
 "overlay-menu":"NousDropdownMenu","overlay-sheet":"NousSheet","overlay-action-sheet":"SpatialActionSheet",
 "overlay-detent-partial":"SpatialDetentSheet","overlay-detent-expanded":"SpatialDetentSheet",
 "slider-default":"NousSlider","slider-disabled":"NousSlider","range-default":"NousRangeSlider","range-disabled":"NousRangeSlider",
 "precision-slider-default":"SpatialPrecisionSlider","precision-slider-disabled":"SpatialPrecisionSlider",
}
def gh(*args):
    return subprocess.check_output(["gh", *args], text=True)
def load_index():
    p=DEST/"index.json"
    return json.loads(p.read_text()) if p.exists() else {}
def check_png(p, expected):
    data=p.read_bytes()
    if hashlib.sha256(data).hexdigest()!=expected: raise ValueError("Hash mismatch: "+p.name)
    with Image.open(p) as im:
        if im.format!="PNG": raise ValueError("Not PNG: "+p.name)
        im.verify()
    with Image.open(p) as im:
        im.load()
        return im.size
def import_runs(runs):
    index=load_index()
    DEST.mkdir(parents=True,exist_ok=True)
    for run in runs:
        if not re.fullmatch(r"\d+",run): raise ValueError("Invalid run ID")
        meta=json.loads(gh("api",f"repos/{REPO}/actions/runs/{run}"))
        if meta["conclusion"]!="success" or meta["head_branch"]!="experiment/organic-spatial" or meta["name"]!="Organic Spatial emulator review":
            raise ValueError("Not a successful authorized review: "+run)
        sha=meta["head_sha"]
        subprocess.run(["git","merge-base","--is-ancestor",sha,"HEAD"],cwd=ROOT,check=True)
        with tempfile.TemporaryDirectory() as tmp:
            subprocess.run(["gh","run","download",run,"--repo",REPO,"--pattern","spatial-review-api-35*","--dir",tmp],check=True)
            manifests=list(Path(tmp).rglob("catalogue-evidence/manifest.json"))
            if len(manifests)!=1: raise ValueError("Expected exactly one API35 manifest")
            p=manifests[0]; m=json.loads(p.read_text())
            if m["sha"]!=sha or str(m["api"])!="35" or m["issues"] or m["status"]!="candidate-not-approved": raise ValueError("Invalid provenance")
            for entry in m["captures"]:
                name=entry["file"]
                match=re.fullmatch(r"(light|dark)-([a-z0-9-]+)\.png",name)
                if not match or match[2] not in MAP: raise ValueError("Unrecognized capture "+name)
                src=p.parent.parent/"catalogue"/name
                size=check_png(src,entry["sha256"])
                if list(size)!=[entry["width"],entry["height"]]: raise ValueError("Size mismatch")
                old=index.get(name)
                if old and old["sha"]!=sha:
                    # Never replace newer evidence with an older revision.
                    if subprocess.run(["git","merge-base","--is-ancestor",old["sha"],sha],cwd=ROOT).returncode!=0:
                        continue
                shutil.copyfile(src,DEST/name)
                index[name]={"component":MAP[match[2]],"theme":match[1],"state":match[2],"api":35,"sha":sha,"run":run,"sha256":entry["sha256"],"width":size[0],"height":size[1]}
    (DEST/"index.json").write_text(json.dumps(index,indent=2,sort_keys=True)+"\n")
    print(f"Archived {len(index)} verified real PNGs across {len({x['component'] for x in index.values()})} components.")
if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("runs",nargs="+")
    import_runs(parser.parse_args().runs)
