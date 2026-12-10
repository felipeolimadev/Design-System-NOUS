"""Regression tests for experimental tokens and aliases; no Android SDK needed."""
import copy
import unittest
from unittest.mock import patch
import generate_tokens as gen

class SpatialTokenTest(unittest.TestCase):
    def test_candidate_output_and_aliases(self):
        expected = {"editorial": (38, 46, 24, 12, 12, 2, 0),
                    "spatial": (34, 42, 32, 10, 18, 4, 0),
                    "tactile": (32, 40, 20, 8, 10, 3, 1)}
        roles = ("displaySize", "displayLine", "panelRadius", "sectionGap",
                 "contentRadius", "navigationElevation", "technicalHeadlines")
        for name, values in expected.items():
            for role, value in zip(roles, values):
                self.assertEqual(value, gen.resolve(f"component.spatialCandidate.{name}.{role}"))
        self.assertEqual(gen.TARGET.read_text(encoding="utf-8"), gen.generate())

    def test_alias_type_mismatch(self):
        data = copy.deepcopy(gen.DATA)
        data["component"]["spatialCandidate"]["editorial"]["displaySize"]["$value"] = "{semantic.light.canvas}"
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Alias type mismatch"):
            gen.generate()

    def test_circular_alias(self):
        data = copy.deepcopy(gen.DATA)
        data["primitive"]["spatialCandidate"]["editorial"]["displaySize"]["$value"] = "{component.spatialCandidate.editorial.displaySize}"
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Circular alias"):
            gen.generate()

    def test_invalid_number(self):
        data = copy.deepcopy(gen.DATA)
        data["primitive"]["spatialCandidate"]["editorial"]["displaySize"]["$value"] = True
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Invalid number"):
            gen.generate()

if __name__ == "__main__":
    unittest.main()
