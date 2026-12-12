#!/usr/bin/env python3
"""Collect an independent 1x G25 pixel proof on a disposable review AVD."""
import argparse
import json
import re
import subprocess
from pathlib import Path
from library_adaptive_review import adb, override, await_configuration, PKG

NAMES = ("light-horizontal-ltr", "dark-horizontal-ltr", "dark-horizontal-rtl",
         "light-horizontal-rtl", "light-vertical", "dark-vertical")
REMOTE = "files/divider-review-1x"


def run(runner, out):
    if adb("shell", "getprop", "ro.kernel.qemu") != "1":
        raise RuntimeError("Disposable emulator required")
    out.mkdir(parents=True, exist_ok=True)
    before = {key: adb("shell", "wm", key) for key in ("size", "density")}
    report = {"original": before, "requestedDensity": 1.0, "passed": False}
    try:
        adb("shell", "am", "force-stop", PKG)
        adb("shell", "wm", "density", "160")
        adb("shell", "wm", "size", "400x840")
        report["display"] = {key: adb("shell", "wm", key) for key in before}
        if (override(report["display"]["density"], "density") != "160" or
                override(report["display"]["size"], "size") != "400x840"):
            raise RuntimeError("Display override not applied")
        font = adb("shell", "settings", "get", "system", "font_scale")
        report["effectiveConfig"] = await_configuration(False, 400,
                                                        1.0 if font == "null" else float(font))
        adb("shell", "run-as", PKG, "rm", "-rf", REMOTE)
        result = subprocess.run(
            ["adb", "shell", "am", "instrument", "-w", "-r",
             "-e", "class", PKG + ".LibraryDividerTest",
             "-e", "dividerDensity", "1.0", runner],
            capture_output=True, timeout=180)
        log = (result.stdout + result.stderr).decode(errors="replace")
        (out / "instrumentation.txt").write_text(log)
        missing = []
        for name in [n + ".png" for n in NAMES] + ["density.txt"]:
            try:
                data = subprocess.check_output(
                    ["adb", "exec-out", "run-as", PKG, "cat", REMOTE + "/" + name],
                    timeout=30)
                valid = (data.strip() == b"density=1.0" if name == "density.txt"
                         else data.startswith(b"\x89PNG\r\n\x1a\n"))
                if not valid:
                    raise ValueError(name)
                (out / name).write_bytes(data)
            except (OSError, ValueError, subprocess.SubprocessError):
                missing.append(name)
        report["missing"] = missing
        if result.returncode != 0 or not re.search(r"^OK \(1 test\)\s*$", log, re.M):
            raise RuntimeError("G25 mdpi instrumentation failed")
        if missing:
            raise RuntimeError("Missing or invalid mdpi evidence: " + str(missing))
        report["passed"] = True
    except Exception as exc:
        report["error"] = str(exc)
        raise
    finally:
        errors = []
        try:
            adb("shell", "am", "force-stop", PKG)
        except Exception as exc:
            errors.append(str(exc))
        for key in ("size", "density"):
            try:
                adb("shell", "wm", key, override(before[key], key) or "reset")
                if adb("shell", "wm", key) != before[key]:
                    raise RuntimeError("Restoration mismatch: " + key)
            except Exception as exc:
                errors.append(str(exc))
        report["restorationErrors"] = errors
        if errors:
            report["passed"] = False
        (out / "report.json").write_text(json.dumps(report, indent=2) + "\n")
        if errors:
            raise RuntimeError("Emulator restoration failed: " + str(errors))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("runner")
    parser.add_argument("--out", type=Path, default=Path("captures/library-divider-1x"))
    args = parser.parse_args()
    run(args.runner, args.out)
