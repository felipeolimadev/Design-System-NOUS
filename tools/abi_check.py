#!/usr/bin/env python3
"""Check JVM public declarations from a previously published AAR against a candidate."""
import argparse
import io
from pathlib import Path
import subprocess
import tempfile
import zipfile

PREFIX = "com/felipeserver/nous/designsystem/"

def symbols(aar, folder):
    with zipfile.ZipFile(aar) as z:
        jar = folder / "classes.jar"
        jar.write_bytes(z.read("classes.jar"))
    with zipfile.ZipFile(jar) as z:
        names = [n[:-6].replace("/", ".") for n in z.namelist()
                 if n.startswith(PREFIX) and n.endswith(".class") and "$" not in n]
    result = {}
    for name in names:
        output = subprocess.check_output(["javap", "-public", "-s", "-classpath", str(jar), name], text=True)
        lines = [line.strip() for line in output.splitlines()]
        header = next((line for line in lines if line.endswith("{")), "")
        if not header.startswith("public "):
            continue
        declarations = {lines[i] + " " + lines[i+1] for i in range(len(lines)-1)
                        if lines[i].startswith("public ") and lines[i+1].startswith("descriptor:")}
        result[name] = declarations
    return result

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("baseline", type=Path)
    parser.add_argument("candidate", type=Path)
    args = parser.parse_args()
    with tempfile.TemporaryDirectory() as root:
        old = Path(root) / "old"; old.mkdir()
        new = Path(root) / "new"; new.mkdir()
        previous, current = symbols(args.baseline, old), symbols(args.candidate, new)
    missing = []
    for name, declarations in previous.items():
        if name not in current:
            missing.append("Missing public class: " + name)
        else:
            missing.extend(name + ": " + d for d in sorted(declarations - current[name]))
    for line in missing:
        print(line)
    if missing:
        raise SystemExit("NOUS ABI regression")
    print("NOUS ABI check passed: " + str(len(previous)) + " top-level public classes")

if __name__ == "__main__":
    main()
