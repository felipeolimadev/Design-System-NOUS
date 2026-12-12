#!/usr/bin/env python3
"""Run importable Python unit tests; standalone Reference QA runs in reference-web.yml."""
from pathlib import Path
import re
import unittest

TOOLS = Path(__file__).resolve().parent
# These executables require a generated site and/or a real browser and arguments.
# Keep explicit filenames rather than excluding a whole family of unit tests.
REFERENCE_QA = frozenset({
    "test_reference_site.py",
    "test_reference_keyboard.py",
    "test_reference_navigation.py",
    "test_reference_runtime_failure.py",
    "test_reference_shaders.py",
    "test_reference_switch_lab.py",
    "test_reference_zoom.py",
})


def main():
    files = sorted(TOOLS.glob("test_*.py"))
    names = {path.name for path in files}
    workflow = (TOOLS.parent / ".github/workflows/reference-web.yml").read_text()
    for name in sorted(REFERENCE_QA):
        if name not in names or not re.search(
                r"python3\s+tools/" + re.escape(name) + r"\s+_", workflow):
            raise RuntimeError("Standalone Reference QA must exist and run in its own workflow: " + name)
    print("Standalone Reference QA (reference-web.yml): " +
          ", ".join(sorted(REFERENCE_QA)), flush=True)
    loader = unittest.TestLoader()
    suite = unittest.TestSuite()
    for path in files:
        if path.name not in REFERENCE_QA:
            suite.addTests(loader.discover(str(TOOLS), pattern=path.name, top_level_dir=str(TOOLS)))
    if not suite.countTestCases():
        raise RuntimeError("No unit tests discovered")
    print(f"Discovered {suite.countTestCases()} unit tests", flush=True)
    return 0 if unittest.TextTestRunner(verbosity=1).run(suite).wasSuccessful() else 1


if __name__ == "__main__":
    raise SystemExit(main())
