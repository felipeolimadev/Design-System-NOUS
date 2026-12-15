"""Conservative JVM signature snapshot of a compiled NOUS AAR; not Kotlin metadata/ABI verification."""
import argparse
import hashlib
import json
import pathlib
import re
import subprocess
import tempfile
import zipfile

def named_class(entry, namespace="com/nous/"):
    if not (entry.startswith(namespace) and entry.endswith(".class")):
        return None
    name = entry[:-6].replace("/", ".")
    # Exclude usual compiler-generated lambdas/local classes. Keep named nested
    # classes and companions. Kotlin internal declarations may be JVM-public.
    parts = name.split("$")
    return name if all(part and part[0].isupper() for part in parts[1:]) else None

def parse_javap(output):
    classes = {}
    header = None
    declaration = None
    for raw in output.splitlines():
        line = raw.strip()
        if line.endswith(" {") and re.search(r"\b(?:class|interface|enum)\s+", line):
            # A package-private class may have public methods; it is not an
            # externally visible class. Do not attach them to the last class.
            header = line[:-2] if line.startswith(("public ", "protected ")) else None
            declaration = None
            if header is not None:
                classes[header] = set()
        elif line == "}":
            header = None
            declaration = None
        elif header is not None:
            if line.startswith(("public ", "protected ")) and line.endswith(";"):
                declaration = line
            elif line.startswith("descriptor:") and declaration is not None:
                classes[header].add(declaration + " " + line)
                declaration = None
    return {k: sorted(v) for k,v in sorted(classes.items())}

def snapshot(aar, namespace="com/nous/"):
    aar = pathlib.Path(aar)
    with tempfile.TemporaryDirectory() as tmp:
        jar = pathlib.Path(tmp) / "classes.jar"
        with zipfile.ZipFile(aar) as archive:
            jar.write_bytes(archive.read("classes.jar"))
        with zipfile.ZipFile(jar) as archive:
            names = sorted({n for e in archive.namelist() if (n := named_class(e, namespace))})
        if not names:
            raise ValueError("No NOUS classes found in AAR")
        classes = {}
        for i in range(0,len(names),64):
            output = subprocess.check_output(
                ["javap","-protected","-s","-classpath",str(jar),*names[i:i+64]],
                text=True,timeout=90)
            classes.update(parse_javap(output))
        if not classes or not any(classes.values()):
            raise ValueError("Empty JVM signature snapshot")
    return {"schema":1,"aar_sha256":hashlib.sha256(aar.read_bytes()).hexdigest(),
            "classes":dict(sorted(classes.items()))}

def compare(baseline, candidate):
    if baseline.get("schema") != 1 or candidate.get("schema") != 1:
        raise ValueError("Unsupported snapshot schema")
    old,new = baseline["classes"],candidate["classes"]
    return {
        "removed_classes": sorted(old.keys()-new.keys()),
        "added_classes": sorted(new.keys()-old.keys()),
        "removed_members": {c: sorted(set(old[c])-set(new[c])) for c in sorted(old.keys() & new.keys()) if set(old[c])-set(new[c])},
        "added_members": {c: sorted(set(new[c])-set(old[c])) for c in sorted(old.keys() & new.keys()) if set(new[c])-set(old[c])},
    }

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("aar",type=pathlib.Path)
    parser.add_argument("--output",type=pathlib.Path,required=True)
    parser.add_argument("--baseline",type=pathlib.Path)
    parser.add_argument("--report",type=pathlib.Path)
    parser.add_argument("--namespace", choices=["com/nous/", "com/kyant/backdrop/"], default="com/nous/")
    args=parser.parse_args()
    data=snapshot(args.aar, args.namespace)
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n")
    print(f"{len(data['classes'])} visible named classes; {sum(map(len,data['classes'].values()))} member declarations")
    if args.baseline:
        report=compare(json.loads(args.baseline.read_text()),data)
        if args.report:
            args.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+"\n")
        print("Signature differences:",{k:len(v) for k,v in report.items()})
        # Initial rollout is advisory. Review differences for compatibility
        # before publication; javap includes compiler/internal JVM declarations.

if __name__=="__main__":
    main()
