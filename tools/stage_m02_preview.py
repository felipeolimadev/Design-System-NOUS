#!/usr/bin/env python3
"""Stage the M02 draft in an isolated CI checkout; never commit or publish it."""
import hashlib
import json
import os
from pathlib import Path
import subprocess

PATCH = Path("docs/drafts/M02-switch-consolidation.patch")
BASE = "designsystem/src/"
ALLOWED = {
    BASE + "main/java/com/felipeserver/nous/designsystem/components/NousInputs.kt",
    BASE + "main/java/com/felipeserver/nous/designsystem/components/NousAdditionalControls.kt",
    BASE + "main/java/com/felipeserver/nous/designsystem/patterns/NousPatterns.kt",
    BASE + "main/java/com/felipeserver/nous/designsystem/spatial/SpatialTactileSwitch.kt",
    BASE + "test/java/com/felipeserver/nous/designsystem/components/NousSwitchFinishTest.kt",
    BASE + "androidTest/java/com/felipeserver/nous/designsystem/SwitchHapticContractTest.kt",
}


def git(*args):
    return subprocess.check_output(["git", *args], text=True).strip()


def stage():
    sha = git("rev-parse", "HEAD")
    if os.environ.get("GITHUB_REF") != "refs/heads/experiment/organic-spatial":
        raise SystemExit("M02 preview is restricted to the experimental ref")
    if os.environ.get("GITHUB_SHA") != sha:
        raise SystemExit("M02 preview checkout differs from workflow SHA")
    if git("status", "--porcelain"):
        raise SystemExit("M02 preview requires a clean checkout")
    patch_sha = hashlib.sha256(PATCH.read_bytes()).hexdigest()
    git("apply", "--check", "--index", str(PATCH))
    git("apply", "--index", str(PATCH))
    git("diff", "--cached", "--check")
    changed = set(git("diff", "--cached", "--name-only").splitlines())
    if changed != ALLOWED:
        raise SystemExit("Unexpected M02 patch scope: " + repr(sorted(changed ^ ALLOWED)))
    report = {"kind": "unapproved-m02-preview", "base_sha": sha,
              "patch_sha256": patch_sha, "candidate_tree": git("write-tree"),
              "files": sorted(changed), "visual_approval": False}
    Path("m02-preview-provenance.json").write_text(json.dumps(report, indent=2) + "\n")
    print(json.dumps(report, indent=2))


if __name__ == "__main__":
    stage()
