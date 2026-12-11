"""Explore mineral-only finish alternatives without changing production tokens."""
import json
import p0_palette_audit as palette
from p0_material_contrast import number, bound, WHITE, BLACK

CANDIDATES = (
    ("control", "olive", 0.0),
    ("slate", "secondary", .25),
    ("warm", "clay", .20),
    ("moss", "offline", .25),
)

def quantize(color):
    return tuple(round(c * 255) / 255 for c in color)

def hex_color(color):
    return "#" + "".join(f"{round(c*255):02X}" for c in color)

def evaluate(mode, name, source, weight):
    local = lambda role: palette.rgb(mode + "." + role)
    base = quantize(palette.over(local(source), local("olive"), weight))
    fg = local("canvas" if mode == "dark" else "surface")
    base_ratio = palette.contrast(fg, base)
    top = palette.over(WHITE, base, number("mineralTop"))
    bottom = palette.over(BLACK, base, number("mineralBottom"))
    raw = bound(fg, bottom, top)
    # Match existing finish guard, but do not prefer candidates requiring fallback.
    top_fallback = palette.contrast(fg, top) < 4.5
    bottom_fallback = palette.contrast(fg, bottom) < 4.5
    safe_top = base if top_fallback else top
    safe_bottom = base if bottom_fallback else bottom
    guarded = bound(fg, safe_bottom, safe_top)
    return {"theme":mode, "variant":name, "source_role":source, "mix":weight,
            "base":hex_color(base), "foreground":hex_color(fg),
            "base_ratio":base_ratio, "raw_gradient_minimum":raw,
            "guarded_minimum":guarded, "uses_fallback":top_fallback or bottom_fallback,
            "eligible_for_study":raw >= 4.5 and base_ratio >= 4.5}

def audit():
    return [evaluate(mode,*candidate) for mode in ("light","dark") for candidate in CANDIDATES]

if __name__ == "__main__":
    print(json.dumps({"scope":"Mineral-only sRGB candidate math; no UI, semantic accent, optical or shader changes.",
                      "visual_approval":False, "candidates":audit()},indent=2))
