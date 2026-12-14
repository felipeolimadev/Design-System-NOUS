#!/usr/bin/env python3
"""Generate a web slice from canonical Android Kotlin; no copied implementations in git."""
from pathlib import Path
import sys, json
ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "designsystem/src/main/java/com/felipeserver/nous/designsystem"
def replace_once(text, old, new):
    if text.count(old) != 1:
        raise ValueError("Platform adapter no longer matches source: " + old[:100])
    return text.replace(old, new)
def prepare(out):
    def write(name, text):
        p = out / "com/felipeserver/nous/designsystem" / name
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(text, encoding="utf-8")
    for name in ("foundation/NousGeneratedTokens.kt", "foundation/NousColors.kt",
                 "foundation/NousTheme.kt", "components/NousActions.kt", "components/NousContact.kt"):
        write(name, (SRC / name).read_text())
    control_study = (SRC / "components/NousControlStudy.kt").read_text()
    control_study = replace_once(control_study, "import androidx.compose.ui.platform.LocalView",
        "import com.felipeserver.nous.designsystem.spatial.LocalWebProceduralEnabled")
    control_study = replace_once(control_study, "LocalView.current.isHardwareAccelerated",
        "LocalWebProceduralEnabled.current")
    write("components/NousControlStudy.kt", control_study)
    # Platform-neutral families are copied verbatim from the same checkout.
    for name in ("foundation/NousAdaptive.kt", "foundation/NousSemantic.kt",
                 "components/NousAdditionalControls.kt", "components/NousStatusComponents.kt",
                 "components/NousNavigation.kt", "patterns/NousPatterns.kt"):
        write(name, (SRC / name).read_text())
    # Full canonical sources now supersede the initial partial slices.
    for source, target in (
        ("NousSurfaces", "NousSurfaceSlice"),
        ("NousFeedback", "NousFeedbackSlice"),
        ("NousExtraInputs", "NousExtraSlice"),
    ):
        write("components/"+target+".kt", (SRC/("components/"+source+".kt")).read_text())
    # Use the original NOUS vector set rather than the interim Android Material Icons dependency.
    nav = (SRC/"components/NousAdvancedNavigation.kt").read_text()
    nav = replace_once(nav, "import com.felipeserver.nous.designsystem.iconography.NousIcons",
                       "import com.felipeserver.nous.designsystem.iconography.NousSymbols")
    nav = nav.replace("NousIcons.", "NousSymbols.")
    write("components/NousAdvancedNavigation.kt", nav)
    write("patterns/NousAdaptiveScaffold.kt", (SRC/"patterns/NousAdaptiveScaffold.kt").read_text())
    more = (SRC/"components/NousMoreComponents.kt").read_text()
    start = "    val state = remember(valueRange) {"
    end = "    val span = "
    if more.count(start)!=1 or more.count(end)!=1:
        raise ValueError("RangeSlider state boundary changed")
    more = more[:more.index(start)] + more[more.index(end):]
    more = replace_once(more,
        "RangeSlider(state = state, onValueChange = onValueChange, modifier = modifier.nousInstrumentState(enabled),",
        "RangeSlider(value = start..end, onValueChange = onValueChange, valueRange = valueRange, modifier = modifier.nousInstrumentState(enabled),")
    write("components/NousMoreSlice.kt", more)
    inputs = (SRC / "components/NousInputs.kt").read_text()
    field_start = "/** Enabled fields need a functional outline;"
    if inputs.count(field_start) != 1:
        raise ValueError("Field source boundary changed")
    imports = "\n".join(line for line in inputs[:inputs.index(field_start)].splitlines()
                        if "designsystem.iconography." not in line)
    marker = "/** Figma's disabled Touch track group"
    if inputs.count(marker) != 1 or "fun NousSlider(" not in inputs[inputs.index(marker):]:
        raise ValueError("Slider source boundary changed")
    slider = inputs[inputs.index(marker):]
    # CMP Material3 still exposes the controlled overload with custom slots.
    # Android Material3 1.5 instead uses state + callback and trackRange.
    slider = replace_once(slider, """    // Material3 1.5 exposes custom thumb and track only through SliderState.
    val state = remember(range, steps) { SliderState(value=value, steps=steps, trackRange=range) }
    SideEffect { if (state.value != value) state.value = value }
""", "")
    slider = replace_once(slider,
        "    Slider(state=state, onValueChange=onValueChange, modifier=modifier.nousInstrumentState(enabled), enabled=enabled,",
        """    // Web Material3 controlled overload; retain the original custom slots and interaction source.
    Slider(value=value, onValueChange=onValueChange, valueRange=range, steps=steps,
        modifier=modifier.nousInstrumentState(enabled), enabled=enabled,""")
    write("components/NousInstrumentSlice.kt", imports + "\n\n" + slider)
    # Selection controls and original icons share their exact Android implementations.
    selection_start = "@Composable\ninternal fun NousSwitchTrack("
    if inputs.count(selection_start) != 1:
        raise ValueError("Selection source boundary changed")
    write("components/NousSelectionSlice.kt", imports + "\nimport com.felipeserver.nous.designsystem.iconography.NousSymbols\n\n" +
          inputs[inputs.index(selection_start):inputs.index(marker)])
    write("components/NousFieldSlice.kt", imports + "\nimport com.felipeserver.nous.designsystem.iconography.NousSymbols\n\n" +
          inputs[inputs.index(field_start):inputs.index(selection_start)].replace("NousIcons.", "NousSymbols."))
    write("iconography/NousSymbols.kt", (SRC / "iconography/NousSymbols.kt").read_text())
    glass = (SRC / "materials/NousGlass.kt").read_text()
    glass = replace_once(glass, "import android.os.Build\n", "")
    glass = replace_once(glass, "import android.app.ActivityManager\n", "")
    glass = replace_once(glass, "import androidx.compose.ui.platform.LocalContext\n", "")
    glass = replace_once(glass, "import androidx.compose.ui.platform.LocalView\n", "")
    glass = replace_once(glass, "Build.VERSION.SDK_INT >= 33 && !LocalReduceTransparency.current &&\n    !LocalInspectionMode.current && LocalView.current.isHardwareAccelerated",
                         "LocalWebOpticalExperiment.current && !LocalReduceTransparency.current && !LocalInspectionMode.current")
    # I01 candidate: a browser opt-in alone does not establish GPU/host capability.
    # Keep the A optical adapter unchanged; until B's Skiko capability is measured,
    # report an unavailable candidate rather than emulate an Android API level.
    start, end = "@Composable\nprivate fun currentNousRenderHostIdentity()", "/** Place scrollable content in background;"
    if glass.count(start) != 1 or glass.count(end) != 1:
        raise ValueError("Render capability boundary changed")
    glass = glass[:glass.index(start)] + """@Composable
private fun currentNousRenderHostIdentity(): Any? = null

@Composable
internal fun rememberNousRenderCapabilities(): Capabilities =
    Capabilities(optical = false, procedural = false, sameHost = false,
        accelerated = false, lowMemory = false)

""" + glass[glass.index(end):]
    write("materials/NousGlass.kt", glass)
    # Canonical policies; capability adapters isolated to the web slice.
    policy = (SRC / "materials/NousOpticalPolicy.kt").read_text()
    policy = replace_once(policy, "import android.app.ActivityManager\n", "")
    policy = replace_once(policy, "import androidx.compose.ui.platform.LocalContext\n", "")
    start = "@Composable\nfun rememberNousOpticalQuality()"
    if policy.count(start)!=1: raise ValueError("Optical quality boundary changed")
    policy = policy[:policy.index(start)] + """@Composable
fun rememberNousOpticalQuality(): NousOpticalQuality =
    if (LocalReduceTransparency.current || !LocalWebOpticalExperiment.current) NousOpticalQuality.Opaque
    else NousOpticalQuality.Balanced

val LocalWebOpticalExperiment = staticCompositionLocalOf { false }
"""
    write("materials/WebOpticalCapability.kt", policy)
    write("materials/NousRenderPlan.kt", (SRC / "materials/NousRenderPlan.kt").read_text())
    write("materials/NousBackdropRange.kt", (SRC / "materials/NousBackdropRange.kt").read_text())
    for name in ("foundation/NousProductTheme.kt", "motion/NousMotion.kt",
                 "spatial/SpatialColorScheme.kt", "spatial/SpatialControls.kt",
                 "spatial/SpatialMaterialPolicy.kt", "spatial/SpatialRolePolicy.kt",
                 "spatial/SpatialPatterns.kt", "spatial/SpatialTactileSwitch.kt",
                 "spatial/SpatialReferenceOptical.kt"):
        write(name, (SRC/name).read_text())
    nav = (SRC/"spatial/SpatialNavigation.kt").read_text()
    nav = replace_once(nav, "import com.felipeserver.nous.designsystem.iconography.NousIcons\n", "")
    write("spatial/SpatialNavigation.kt", nav.replace("NousIcons.", "NousSymbols."))
    motion = (SRC/"motion/NousInteraction.kt").read_text()
    motion = replace_once(motion, "import android.view.HapticFeedbackConstants\n", "")
    motion = replace_once(motion, "import androidx.compose.ui.platform.LocalView\n", "")
    start = "@Composable\nfun rememberNousHaptics("
    if motion.count(start)!=1: raise ValueError("Haptic boundary changed")
    write("motion/NousInteraction.kt", motion[:motion.index(start)] + """@Composable
fun rememberNousHaptics(enabled: Boolean = true): (NousHaptic) -> Unit = { _ -> }
""")
    typography = (SRC/"foundation/NousEditorialTypography.kt").read_text()
    typography = replace_once(typography, "import com.felipeserver.nous.designsystem.R\n", "")
    start, end = "@OptIn(ExperimentalTextApi::class)", "private fun editorial("
    if typography.count(start)!=1 or typography.count(end)!=1:
        raise ValueError("Editorial typography boundary changed")
    typography = typography[:typography.index(start)] + """object NousFonts {
    val Editorial = FontFamily.Serif
    val Interface = FontFamily.SansSerif
    val Technical = FontFamily.Monospace
}
""" + typography[typography.index(end):]
    write("foundation/NousEditorialTypography.kt", typography)
    procedural = (SRC/"spatial/SpatialProceduralMaterials.kt").read_text()
    for line in ("import android.annotation.TargetApi\n", "import android.graphics.RuntimeShader\n",
                 "import android.graphics.Shader\n", "import android.os.Build\n",
                 "import androidx.compose.ui.graphics.toArgb\n"):
        procedural = replace_once(procedural, line, "")
    procedural = replace_once(procedural, "import androidx.compose.ui.graphics.Color\n",
                              "import androidx.compose.ui.graphics.Color\nimport androidx.compose.ui.graphics.Shader\n")
    procedural = replace_once(procedural, "Build.VERSION.SDK_INT < 33 || ", "")
    procedural = replace_once(procedural, "Api33.make(pigment, widthDp,heightDp,density,kind,parameters,",
                              "WebShaderBackend.make(PROGRAM, pigment, widthDp,heightDp,density,kind,parameters,")
    start, end = "    @TargetApi(33)", "    private val PROGRAM"
    if procedural.count(start)!=1 or procedural.count(end)!=1:
        raise ValueError("Procedural backend boundary changed")
    procedural = procedural[:procedural.index(start)] + procedural[procedural.index(end):]
    write("spatial/SpatialProceduralMaterials.kt", procedural)
    spatial = (SRC/"spatial/SpatialFoundation.kt").read_text()
    for line in ("import android.graphics.Paint\n", "import android.os.Build\n",
                 "import androidx.compose.ui.draw.drawWithCache\n",
                 "import androidx.compose.ui.graphics.nativeCanvas\n",
                 "import androidx.compose.ui.graphics.drawscope.drawIntoCanvas\n",
                 "import androidx.compose.ui.platform.LocalView\n"):
        spatial = replace_once(spatial, line, "")
    start, end = "        val hardware=LocalView.current", "        Surface(surfaceModifier, shape = shape"
    if spatial.count(start)!=1 or spatial.count(end)!=1: raise ValueError("Procedural capability boundary changed")
    spatial = spatial[:spatial.index(start)] + spatial[spatial.index(end):]
    spatial = replace_once(spatial, "        Surface(surfaceModifier, shape = shape, color = finish.base, contentColor = foreground,",
        """        val procedural = if (plan != null) plan.path == Path.Procedural else LocalWebProceduralEnabled.current && !optical
        val dark = NousColors.Canvas.luminance() < .5f
        val finishName = LocalWebMaterialFinish.current ?: when(material) {
            SpatialMaterial.Paper -> if(layer==SpatialLayer.Canvas) "Smooth" else "FineGrain"
            SpatialMaterial.Porcelain -> "Satin"
            else -> "Default"
        }
        Surface(surfaceModifier, shape = shape, color = finish.base, contentColor = foreground,""")
    start, end = "                .then(if(procedural) Modifier.drawWithCache {", "                } else Modifier), content = content)"
    if spatial.count(start)!=1 or spatial.count(end)!=1: raise ValueError("Procedural renderer boundary changed")
    spatial = spatial[:spatial.index(start)] + """                .then(if(procedural) Modifier.webProceduralMaterial(material, finishName,
                    dark, finish.base, foreground, foreground) else Modifier), content = content)""" + spatial[spatial.index(end)+len(end):]
    write("spatial/SpatialFoundation.kt", spatial)
    registry = json.loads((ROOT / "reference/web-components.json").read_text())
    if len(registry) != len(set(registry)) or not all(n.isidentifier() for n in registry):
        raise ValueError("Invalid web component registry")
    (out / "WebRegistry.kt").write_text("internal val supported = listOf(" +
        ", ".join(json.dumps(n) for n in registry) + ")\n", encoding="utf-8")
    for p in out.rglob("*.kt"):
        if any(line.startswith(("import android.", "import androidx.compose.ui.platform.LocalView")) for line in p.read_text().splitlines()):
            raise ValueError("Android import in web source " + str(p))
if __name__ == "__main__":
    prepare(Path(sys.argv[1]).resolve())
