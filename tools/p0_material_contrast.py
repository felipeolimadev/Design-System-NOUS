"""Offline sRGB bounds for the current solid and optical material policy.

Models the canonical token inputs and source-over operations, not Android
pixels, shader output, custom foregrounds, HDR or human visual perception.
"""
import itertools
import json
import p0_palette_audit as palette
import generate_tokens as tokens

BLACK = (0., 0., 0.)
WHITE = (1., 1., 1.)
MATERIALS = ("paper", "porcelain", "graphite", "mineral", "frost", "optical")


def number(name):
    return tokens.resolve("component.spatialCandidate.material." + name)


def bound(foreground, lower, upper):
    """Conservative contrast over a channel-wise ordered RGB box."""
    if any(lo > hi for lo, hi in zip(lower, upper)):
        raise ValueError("Reversed background bounds")
    fg = palette.luminance(foreground)
    low, high = palette.luminance(lower), palette.luminance(upper)
    if low <= fg <= high:
        return 1.
    return min(palette.contrast(foreground, lower),
               palette.contrast(foreground, upper))


def solid(mode, material):
    if material not in MATERIALS:
        raise ValueError("Unknown material")
    local = lambda role: palette.rgb(mode + "." + role)
    base = (local("canvas") if material == "paper" else
            palette.rgb("dark.surface") if material == "graphite" else
            local("olive") if material == "mineral" else local("surface"))
    foreground = (palette.rgb("dark.ink") if material == "graphite" else
                  local("canvas" if mode == "dark" else "surface") if material == "mineral" else
                  local("ink"))
    top_key = ("porcelainDarkTop" if mode == "dark" else "porcelainLightTop") if material == "porcelain" else material + "Top"
    strengths = (number(top_key), number(material + "Bottom"))
    def safe_tint(tint, strength):
        candidate = palette.over(tint, base, strength)
        return candidate if palette.contrast(foreground, candidate) >= 4.5 else base
    top, bottom = safe_tint(WHITE, strengths[0]), safe_tint(BLACK, strengths[1])
    ratio = bound(foreground, bottom, top)
    return {"theme": mode, "material": material, "minimum": ratio,
            "passes": ratio >= 4.5, "baseRatio": palette.contrast(foreground, base)}


def optical(mode, material):
    if material not in ("frost", "optical"):
        raise ValueError("Not an optical material")
    foreground = palette.rgb(mode + ".ink")
    base = palette.rgb(mode + ".surface")
    minimum = number(material + "MinimumScrim")
    def ratio(alpha):
        return bound(foreground, palette.over(base, BLACK, alpha),
                     palette.over(base, WHITE, alpha))
    if palette.contrast(foreground, base) < 4.6:
        return {"theme": mode, "material": material, "opaqueFallback": True,
                "alpha": None, "minimum": None, "passes": False}
    low, high = minimum, 1.
    if ratio(low) >= 4.6:
        high = low
    else:
        for _ in range(14):
            mid = (low + high) / 2
            if ratio(mid) >= 4.6:
                high = mid
            else:
                low = mid
    return {"theme": mode, "material": material, "opaqueFallback": False,
            "alpha": high, "minimum": ratio(high), "passes": ratio(high) >= 4.6}


def audit():
    modes = ("light", "dark")
    return {"solid": [solid(mode, material) for mode, material in itertools.product(modes, MATERIALS)],
            "optical": [optical(mode, material) for mode, material in itertools.product(modes, ("frost", "optical"))],
            "scope": "opaque sRGB model; not a rendered pixel or shader test"}


if __name__ == "__main__":
    result = audit()
    print(json.dumps(result, indent=2))
    raise SystemExit(int(not all(row["passes"] for key in ("solid", "optical") for row in result[key])))
