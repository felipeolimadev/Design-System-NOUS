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
                path = f"component.spatialCandidate.{name}.{role}"
                expected_value = value if role == "technicalHeadlines" else {"value": value, "unit": "px"}
                self.assertEqual(expected_value, gen.resolve(path))
        self.assertEqual(gen.TARGET.read_text(encoding="utf-8"), gen.generate())

    def test_role_geometry_and_motion_values(self):
        expected = {
            "editorial": (18, 20, 120, 220, 320),
            "spatial": (28, 24, 140, 240, 360),
            "tactile": (12, 16, 100, 180, 300),
        }
        keys = ("navigationRadius", "contextualRadius", "feedbackMillis", "transitionMillis", "expansionMillis")
        for profile, values in expected.items():
            for key, value in zip(keys, values):
                path = f"component.spatialCandidate.{profile}.{key}"
                unit = "ms" if key.endswith("Millis") else "px"
                self.assertEqual(gen.resolve(path), {"value": value, "unit": unit})
        for key, value in {"immersiveGap": 8, "utilityGap": 10,
                           "immersiveNavigationRadius": 16, "immersiveContextualRadius": 18,
                           "workspaceNavigationRadius": 18, "utilityNavigationRadius": 24,
                           "utilityExpansionMillis": 320}.items():
            self.assertEqual(gen.resolve(f"component.spatialCandidate.limits.{key}"),
                             {"value": value, "unit": "ms" if key.endswith("Millis") else "px"})
        self.assertEqual(gen.TARGET.read_text(encoding="utf-8"), gen.generate())

    def test_direction_dimension_rejects_untyped_number(self):
        data = copy.deepcopy(gen.DATA)
        for group in ("primitive", "semantic", "component"):
            data[group]["spatialCandidate"]["editorial"]["displaySize"]["$type"] = "number"
        data["primitive"]["spatialCandidate"]["editorial"]["displaySize"]["$value"] = 38
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Expected dimension role"):
            gen.generate()

    def test_direction_typography_rejects_invalid_dimensions(self):
        for key, value in (("displaySize", 0), ("displaySize", 38.5), ("displayLine", 37)):
            with self.subTest(key=key, value=value):
                data = copy.deepcopy(gen.DATA)
                data["primitive"]["spatialCandidate"]["editorial"][key]["$value"]["value"] = value
                with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "display dimension|Line height below"):
                    gen.generate()

    def test_duration_rejects_wrong_unit_or_value(self):
        for value in ({"value": 1, "unit": "s"}, {"value": -1, "unit": "ms"},
                      {"value": True, "unit": "ms"}, {"value": float("inf"), "unit": "ms"}):
            with self.subTest(value=value):
                data = copy.deepcopy(gen.DATA)
                data["primitive"]["spatialCandidate"]["editorial"]["feedbackMillis"]["$value"] = value
                with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Invalid duration"):
                    gen.generate()

    def test_duration_alias_cannot_point_to_dimension(self):
        data = copy.deepcopy(gen.DATA)
        data["component"]["spatialCandidate"]["editorial"]["feedbackMillis"]["$value"] = "{semantic.spatialCandidate.editorial.navigationRadius}"
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Alias type mismatch"):
            gen.generate()

    def test_shared_geometry_values(self):
        expected = {"contentRadius": 12, "panelRadius": 28, "editorialLargeRadius": 30,
                    "editorialSmallRadius": 12, "touchTarget": 48, "gutter": 20, "metadataGap": 3}
        for key, value in expected.items():
            self.assertEqual(gen.resolve(f"component.spatialCandidate.geometry.{key}"),
                             {"value": value, "unit": "px"})
        self.assertEqual(gen.resolve("component.spatialCandidate.geometry.capsulePercent"), 50)
        self.assertEqual(gen.TARGET.read_text(encoding="utf-8"), gen.generate())

    def test_touch_target_minimum(self):
        data = copy.deepcopy(gen.DATA)
        data["primitive"]["spatialCandidate"]["geometry"]["touchTarget"]["$value"]["value"] = 47
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "touch target"):
            gen.generate()

    def test_capsule_percentage_bounds(self):
        data = copy.deepcopy(gen.DATA)
        data["primitive"]["spatialCandidate"]["geometry"]["capsulePercent"]["$value"] = 51
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "capsule percent"):
            gen.generate()

    def test_material_fractions_and_generated_float_literals(self):
        expected = {"paperTop": 0,
                    "paperBottom": 0,
                    "porcelainDarkTop": 0.035,
                    "porcelainLightTop": 0.18,
                    "porcelainBottom": 0.025,
                    "graphiteTop": 0.06,
                    "graphiteBottom": 0.1,
                    "mineralTop": 0.075,
                    "mineralBottom": 0.045,
                    "frostTop": 0.1,
                    "frostBottom": 0.015,
                    "opticalTop": 0.025,
                    "opticalBottom": 0.075,
                    "frostDiffusion": 1,
                    "frostRefraction": 0.06,
                    "opticalDiffusion": 0.1,
                    "opticalRefraction": 0.65,
                    "frostMinimumScrim": 0.54,
                    "opticalMinimumScrim": 0.2,
                    "balancedDiffusionScale": 0.8,
                    "balancedRefractionScale": 0.5}
        for key, value in expected.items():
            self.assertEqual(gen.resolve(f"component.spatialCandidate.material.{key}"), value)
        self.assertEqual(gen.TARGET.read_text(encoding="utf-8"), gen.generate())

    def test_material_fraction_rejects_out_of_bounds(self):
        for value in (-0.01, 1.01):
            data = copy.deepcopy(gen.DATA)
            data["primitive"]["spatialCandidate"]["material"]["frostDiffusion"]["$value"] = value
            with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "material fraction"):
                gen.generate()

    def test_procedural_material_values(self):
        expected = {"paperFineGrainGrain": 0.48,
                    "paperFineGrainFiber": 0.24,
                    "paperFineGrainRelief": 0.16,
                    "paperFineGrainLaid": 0,
                    "paperFiberGrain": 0.32,
                    "paperFiberFiber": 0.8,
                    "paperFiberRelief": 0.23,
                    "paperFiberLaid": 0,
                    "paperLaidGrain": 0.45,
                    "paperLaidFiber": 0.4,
                    "paperLaidRelief": 0.25,
                    "paperLaidLaid": 0.5,
                    "paperPressedGrain": 0.65,
                    "paperPressedFiber": 0.5,
                    "paperPressedRelief": 0.65,
                    "paperPressedLaid": 0,
                    "paperSmoothGrain": 0.15,
                    "paperSmoothFiber": 0.08,
                    "paperSmoothRelief": 0,
                    "paperSmoothLaid": 0,
                    "porcelainMatteRoughness": 0.82,
                    "porcelainGlazedRoughness": 0.18,
                    "porcelainSatinRoughness": 0.46,
                    "porcelainMatteHighlight": 0.018,
                    "porcelainGlazedHighlight": 0.085,
                    "porcelainSatinHighlight": 0.05,
                    "porcelainDarkHighlightScale": 0.55,
                    "porcelainLightShadow": 0.025,
                    "porcelainDarkShadow": 0.022,
                    "graphiteHighlight": 0.055,
                    "graphiteShadow": 0.075,
                    "mineralLightHighlight": 0.024,
                    "mineralDarkHighlight": 0.042,
                    "mineralLightShadow": 0.04,
                    "mineralDarkShadow": 0.022}
        for key, value in expected.items():
            self.assertEqual(gen.resolve(f"component.spatialCandidate.procedural.{key}"), value)
        self.assertEqual(gen.TARGET.read_text(encoding="utf-8"), gen.generate())

    def test_procedural_fraction_rejects_out_of_bounds(self):
        data = copy.deepcopy(gen.DATA)
        data["primitive"]["spatialCandidate"]["procedural"]["paperFiberGrain"]["$value"] = 1.1
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "material fraction"):
            gen.generate()

    def test_typography_values_and_line_heights(self):
        expected = {"displaySmall": (36, 42, -0.7),
                    "headlineLarge": (34, 40, -0.5),
                    "headlineMedium": (24, 30),
                    "titleLarge": (20, 27),
                    "titleMedium": (16, 22),
                    "titleSmall": (14, 20),
                    "bodyLarge": (16, 24),
                    "bodyMedium": (14, 20),
                    "bodySmall": (12, 17),
                    "labelLarge": (13, 18),
                    "labelMedium": (12, 16, 0.2),
                    "labelSmall": (12, 16, 0.25),
                    "displayLarge": (48, 54, -1),
                    "displayMedium": (42, 48),
                    "headlineSmall": (20, 26)}
        for name, values in expected.items():
            for key, value in zip(("Size", "Line"), values):
                self.assertEqual(gen.resolve(f"component.spatialCandidate.typography.{name}{key}"),
                                 {"value": value, "unit": "px"})
            if len(values) == 3:
                self.assertEqual(gen.resolve(f"component.spatialCandidate.typography.{name}Tracking"), values[2])
        self.assertEqual(gen.TARGET.read_text(encoding="utf-8"), gen.generate())

    def test_typography_rejects_short_line_height(self):
        data = copy.deepcopy(gen.DATA)
        data["primitive"]["spatialCandidate"]["typography"]["bodyLargeLine"]["$value"]["value"] = 15
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Line height below"):
            gen.generate()

    def test_typography_rejects_invalid_tracking(self):
        data = copy.deepcopy(gen.DATA)
        data["primitive"]["spatialCandidate"]["typography"]["displayLargeTracking"]["$value"] = -5
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "typography tracking"):
            gen.generate()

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
        data["primitive"]["spatialCandidate"]["editorial"]["technicalHeadlines"]["$value"] = True
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Invalid number"):
            gen.generate()

    def test_unknown_alias(self):
        data = copy.deepcopy(gen.DATA)
        data["component"]["spatialCandidate"]["editorial"]["displaySize"]["$value"] = "{semantic.noSuchToken}"
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Unknown token"):
            gen.generate()

    def test_group_alias(self):
        data = copy.deepcopy(gen.DATA)
        data["component"]["spatialCandidate"]["editorial"]["displaySize"]["$value"] = "{semantic.spatialCandidate}"
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Expected typed token"):
            gen.generate()

    def test_color_rejects_invalid_channels(self):
        for bad in ([1, 0], [1, 0, 2], [True, 0, 0], [float("nan"), 0, 0], ["1", 0, 0]):
            with self.subTest(bad=bad):
                data = copy.deepcopy(gen.DATA)
                data["primitive"]["light"]["canvas"]["$value"]["components"] = bad
                with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "Invalid sRGB"):
                    gen.generate()

    def test_color_rejects_mismatched_hex(self):
        data = copy.deepcopy(gen.DATA)
        data["primitive"]["light"]["canvas"]["$value"]["hex"] = "#000000"
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "disagree"):
            gen.generate()

    def test_color_rejects_alpha_loss(self):
        data = copy.deepcopy(gen.DATA)
        data["primitive"]["light"]["canvas"]["$value"]["alpha"] = .5
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "non-opaque"):
            gen.generate()

    def test_malformed_token(self):
        data = copy.deepcopy(gen.DATA)
        del data["primitive"]["light"]["canvas"]["$value"]
        with patch.object(gen, "DATA", data), self.assertRaisesRegex(ValueError, "missing value"):
            gen.generate()

if __name__ == "__main__":
    unittest.main()
