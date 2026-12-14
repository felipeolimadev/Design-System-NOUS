"""Regression tests for the canonical web source bridge (no compilation claims)."""
import tempfile
import json
import re
import unittest
from pathlib import Path
from prepare_reference_web import prepare, replace_once, SRC, ROOT

class ReferenceWebBridgeTest(unittest.TestCase):
    def test_canonical_sources_and_slider_adapter(self):
        with tempfile.TemporaryDirectory() as tmp:
            out = Path(tmp)
            prepare(out)
            generated = out / "com/felipeserver/nous/designsystem"
            for name in ("foundation/NousGeneratedTokens.kt", "foundation/NousColors.kt",
                         "foundation/NousTheme.kt", "components/NousActions.kt", "components/NousContact.kt"):
                self.assertEqual((SRC / name).read_text(), (generated / name).read_text())
            original_study = (SRC / "components/NousControlStudy.kt").read_text()
            web_study = (generated / "components/NousControlStudy.kt").read_text()
            self.assertEqual(
                original_study.replace("import androidx.compose.ui.platform.LocalView",
                    "import com.felipeserver.nous.designsystem.spatial.LocalWebProceduralEnabled")
                    .replace("LocalView.current.isHardwareAccelerated", "LocalWebProceduralEnabled.current"),
                web_study,
            )
            slider = (generated / "components/NousInstrumentSlice.kt").read_text()
            self.assertIn("Slider(value=value, onValueChange=onValueChange, valueRange=range, steps=steps,", slider)
            self.assertNotIn("trackRange=range", slider)
            self.assertNotIn("Slider(state=state", slider)
            self.assertIn("val source = remember { MutableInteractionSource() }", slider)
            self.assertIn("val contact = nousInstrumentContact(relief && (pressed || dragged), relief)", slider)
            self.assertIn("interactionSource=source,", slider)
            self.assertIn("thumb={ NousInstrumentThumb(enabled, if (relief) contact else null) }", slider)
            self.assertIn("track={ NousInstrumentTrack(0f, fraction, graduations, relief) }", slider)
            original = (SRC / "components/NousInputs.kt").read_text()
            start = "/** Figma's disabled Touch track group"
            end = "@OptIn(ExperimentalMaterial3Api::class)"
            self.assertEqual(original[original.index(start):original.index(end, original.index(start))],
                             slider[slider.index(start):slider.index(end, slider.index(start))])
            field = (generated / "components/NousFieldSlice.kt").read_text()
            selection = (generated / "components/NousSelectionSlice.kt").read_text()
            field_start = "/** Enabled fields need a functional outline;"
            field_end = "@Composable\ninternal fun NousSwitchTrack("
            self.assertEqual(original[original.index(field_start):original.index(field_end)].replace("NousIcons.", "NousSymbols."), field[field.index(field_start):])
            self.assertEqual(field.count("fun nousUnfocusedFieldBorder("), 1)
            for other in (slider, selection):
                self.assertNotIn("fun nousUnfocusedFieldBorder(", other)
            self.assertNotIn("\nimport ", field[field.index(field_start):])
            selection_start = "@Composable\ninternal fun NousSwitchTrack("
            self.assertEqual(original[original.index(selection_start):original.index(start)], selection[selection.index(selection_start):])
            self.assertEqual((SRC / "iconography/NousSymbols.kt").read_text(), (generated / "iconography/NousSymbols.kt").read_text())
            self.assertNotIn("import android.", (generated / "materials/NousGlass.kt").read_text())
            self.assertEqual((SRC / "materials/NousRenderPlan.kt").read_text(), (generated / "materials/NousRenderPlan.kt").read_text())
            self.assertEqual((SRC / "materials/NousBackdropRange.kt").read_text(), (generated / "materials/NousBackdropRange.kt").read_text())
            self.assertEqual((SRC / "spatial/SpatialReferenceOptical.kt").read_text(), (generated / "spatial/SpatialReferenceOptical.kt").read_text())
            glass = (generated / "materials/NousGlass.kt").read_text()
            self.assertIn("Capabilities(optical = false, procedural = false, sameHost = false,", glass)
            self.assertNotIn("ActivityManager", glass)
            self.assertIn("plan.path == Path.Glass", glass)
            self.assertIn("class NousPulseGate", (generated / "motion/NousInteraction.kt").read_text())
            self.assertIn("plan.path == Path.Procedural", (generated / "spatial/SpatialFoundation.kt").read_text())
            for name in ("foundation/NousAdaptive.kt", "foundation/NousSemantic.kt",
                         "components/NousAdditionalControls.kt", "components/NousStatusComponents.kt",
                         "components/NousNavigation.kt", "patterns/NousPatterns.kt"):
                self.assertEqual((SRC/name).read_text(), (generated/name).read_text())
            for name,target in (("NousSurfaces","NousSurfaceSlice"),("NousFeedback","NousFeedbackSlice"),("NousExtraInputs","NousExtraSlice")):
                self.assertEqual((SRC/"components"/(name+".kt")).read_text(), (generated/"components"/(target+".kt")).read_text())
            self.assertIn("RangeSlider(value = start..end", (generated/"components/NousMoreSlice.kt").read_text())
            self.assertIn("track = { NousInstrumentTrack(startFraction, endFraction) }", (generated/"components/NousMoreSlice.kt").read_text())
            self.assertEqual((SRC/"patterns/NousAdaptiveScaffold.kt").read_text(), (generated/"patterns/NousAdaptiveScaffold.kt").read_text())
            for name in ("spatial/SpatialControls.kt","spatial/SpatialMaterialPolicy.kt","spatial/SpatialRolePolicy.kt","spatial/SpatialPatterns.kt","spatial/SpatialTactileSwitch.kt"):
                self.assertEqual((SRC/name).read_text(), (generated/name).read_text())
            self.assertNotIn("LocalView", (generated/"spatial/SpatialFoundation.kt").read_text())
            self.assertIn("SpatialFinishPolicy.resolve", (generated/"spatial/SpatialFoundation.kt").read_text())
            original_shader = (SRC/"spatial/SpatialProceduralMaterials.kt").read_text()
            web_shader = (generated/"spatial/SpatialProceduralMaterials.kt").read_text()
            self.assertEqual(original_shader.split("private val PROGRAM",1)[1], web_shader.split("private val PROGRAM",1)[1])
            self.assertEqual(original_shader[original_shader.index("        val kind="):original_shader.index("        return runCatching")],
                             web_shader[web_shader.index("        val kind="):web_shader.index("        return runCatching")])
            self.assertEqual(original_shader[original_shader.index("    internal fun safeAlpha"):original_shader.index("    @TargetApi(33)")],
                             web_shader[web_shader.index("    internal fun safeAlpha"):web_shader.index("    private val PROGRAM")])
            self.assertIn("WebShaderBackend.make(PROGRAM",web_shader)
            self.assertIn("Modifier.webProceduralMaterial", (generated/"spatial/SpatialFoundation.kt").read_text())
            registry = json.loads((ROOT/"reference/web-components.json").read_text())
            generated_names = set(re.findall(r'"((?:Nous|Spatial)\w+)"', (out/"WebRegistry.kt").read_text()))
            self.assertEqual(generated_names,set(registry))
            specimens = "".join((ROOT/"reference-playground/src/wasmJsMain/kotlin"/name).read_text()
                                for name in ("Main.kt","StandardSpecimens.kt","AdvancedSpecimens.kt","SpatialSpecimens.kt"))
            self.assertTrue(all('"'+name+'"' in specimens for name in registry))
            canonical = "\n".join(p.read_text() for p in generated.rglob("*.kt"))
            self.assertTrue(all(re.search(r"fun\s+"+name+r"\s*\(", canonical) for name in registry))


    def test_exact_anchor_fails_closed(self):
        for source in ("missing", "anchor anchor"):
            with self.assertRaises(ValueError):
                replace_once(source, "anchor", "replacement")

if __name__ == "__main__":
    unittest.main()
