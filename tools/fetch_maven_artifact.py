#!/usr/bin/env python3
"""Download a specific private NOUS artifact without printing credentials."""
import argparse
import base64
import os
from pathlib import Path
import re
import urllib.request
import xml.etree.ElementTree as ET

BASE = "https://maven.pkg.github.com/felipeolimadev/Design-System-NOUS/com/felipeserver/nous/designsystem/"

def main():
    p = argparse.ArgumentParser()
    p.add_argument("version")
    p.add_argument("output", type=Path)
    p.add_argument("--source-sha")
    args = p.parse_args()
    if not re.fullmatch(r"[0-9A-Za-z.-]+", args.version):
        raise SystemExit("Invalid version")
    user = os.environ.get("NOUS_PACKAGES_USER") or os.environ["GITHUB_ACTOR"]
    token = os.environ.get("NOUS_PACKAGES_TOKEN") or os.environ["GITHUB_TOKEN"]
    auth = base64.b64encode((user + ":" + token).encode()).decode()
    def fetch(url):
        with urllib.request.urlopen(urllib.request.Request(url, headers={"Authorization": "Basic " + auth}), timeout=60) as response:
            return response.read()
    prefix = BASE + args.version + "/designsystem-" + args.version
    if args.source_sha:
        pom = ET.fromstring(fetch(prefix + ".pom"))
        node = pom.find("./{*}properties/{*}nous.source.sha")
        if node is None or node.text != args.source_sha:
            raise SystemExit("POM provenance mismatch")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_bytes(fetch(prefix + ".aar"))
    print("Authenticated Maven artifact downloaded: " + args.version)

if __name__ == "__main__":
    main()
