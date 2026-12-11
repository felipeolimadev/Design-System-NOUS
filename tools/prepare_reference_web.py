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
                 "foundation/NousTheme.kt", "components/NousActions.kt"):
        write(name, (SRC / name).read_text())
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
    imports = "\n".join(line for line in inputs.split("@Composable", 1)[0].splitlines()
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
    Slider(state=state, onValueChange=onValueChange, modifier=modifier.nousInstrumentState(enabled), enabled=enabled,""",
        """    // Web Material3 controlled overload; retain the original custom slots.
    Slider(value=value, onValueChange=onValueChange, valueRange=range, steps=steps,
        modifier=modifier.nousInstrumentState(enabled), enabled=enabled,""")
    write("components/NousInstrumentSlice.kt", imports + "\n\n" + slider)
    # Selection controls and original icons share their exact Android implementations.
    selection_start = "@Composable\ninternal fun NousSwitchTrack("
    if inputs.count(selection_start) != 1:
        raise ValueError("Selection source boundary changed")
    write("components/NousSelectionSlice.kt", imports + "\nimport com.felipeserver.nous.designsystem.iconography.NousSymbols\n\n" +
          inputs[inputs.index(selection_start):inputs.index(marker)])
    field_start = "@Composable\ninternal fun nousFieldColors"
    if inputs.count(field_start) != 1:
        raise ValueError("Field source boundary changed")
    write("components/NousFieldSlice.kt", imports + "\nimport com.felipeserver.nous.designsystem.iconography.NousSymbols\n\n" +
          inputs[inputs.index(field_start):inputs.index(selection_start)].replace("NousIcons.", "NousSymbols."))
    write("iconography/NousSymbols.kt", (SRC / "iconography/NousSymbols.kt").read_text())
    glass = (SRC / "materials/NousGlass.kt").read_text()
    glass = replace_once(glass, "import android.os.Build\n", "")
    glass = replace_once(glass, "import androidx.compose.ui.platform.LocalView\n", "")
    glass = replace_once(glass, "Build.VERSION.SDK_INT >= 33 && !LocalReduceTransparency.current &&\n    !LocalInspectionMode.current && LocalView.current.isHardwareAccelerated",
                         "LocalWebOpticalExperiment.current && !LocalReduceTransparency.current && !LocalInspectionMode.current")
    write("materials/NousGlass.kt", glass)
    policy = (SRC / "materials/NousOpticalPolicy.kt").read_text()
    start, end = "enum class NousOpticalQuality", "@Immutable\ndata class NousOpticalDecision"
    if policy.count(start) != 1 or policy.count(end) != 1:
        raise ValueError("Optical quality declaration changed")
    write("materials/WebOpticalCapability.kt",
          "package com.felipeserver.nous.designsystem.materials\nimport androidx.compose.runtime.staticCompositionLocalOf\n" +
          policy[policy.index(start):policy.index(end)] +
          "val LocalWebOpticalExperiment = staticCompositionLocalOf { false }\n")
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
