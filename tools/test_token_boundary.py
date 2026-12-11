"""Prevent Android consumer modules from depending on generated internal tokens."""
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
# These are separate Android modules. The web source bridge intentionally
# compiles canonical library sources in its own module and is not a consumer.
MODULES = ("catalog", "spatial-sample", "smoke-consumer", "nous-benchmark")
INTERNAL_REFERENCE = re.compile(
    r"\bNousGeneratedTokens\s*\.|(?m:^\s*import\s+[\w.]*\bNousGeneratedTokens\b)"
)


class TokenBoundaryTest(unittest.TestCase):
    def test_consumers_use_public_semantic_roles(self):
        failures = []
        for module in MODULES:
            files = sorted((ROOT / module / "src").rglob("*.kt"))
            self.assertTrue(files, f"No Kotlin sources found in {module}")
            for path in files:
                for n, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
                    if INTERNAL_REFERENCE.search(line):
                        failures.append(f"{path.relative_to(ROOT)}:{n}")
        self.assertEqual(failures, [],
                         "Use public semantic roles rather than internal generated tokens")

    def test_guard_detects_qualified_and_aliased_access(self):
        for source in (
            "val radius = NousGeneratedTokens.spatialGeometryPanelRadius.dp",
            "val radius = com.example.NousGeneratedTokens.panelRadius",
            "import com.example.NousGeneratedTokens as Tokens",
        ):
            self.assertIsNotNone(INTERNAL_REFERENCE.search(source))
        self.assertIsNone(INTERNAL_REFERENCE.search("val radius = SpatialGeometry.panel.topStart"))


if __name__ == "__main__":
    unittest.main()
