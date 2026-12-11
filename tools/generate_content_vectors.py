"""Translate the two original P0-15 SVG fixtures into debug Android vectors.

Only the deliberately small, static SVG subset in the kit is supported.
Fail on unknown elements/attributes rather than silently dropping them.
"""
import argparse
import hashlib
import math
import re
from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "docs/organic-spatial-assets/content-kit"
DEST = ROOT / "spatial-sample/src/debug/res/drawable"
ASSETS = {"editorial-illustration.svg": "p0_editorial_illustration.xml",
          "crop-stress.svg": "p0_crop_stress.xml"}
NS = "http://schemas.android.com/apk/res/android"
ET.register_namespace("android", NS)


def attr(key):
    return "{" + NS + "}" + key


def finite(value):
    number = float(value)
    if not math.isfinite(number):
        raise ValueError("Non-finite geometry")
    return number


def nonnegative(value):
    number = finite(value)
    if number < 0:
        raise ValueError("Negative geometry or stroke width")
    return number


def shape_path(tag, a):
    if tag == "path":
        return a["d"]
    if tag == "circle":
        x, y = (finite(a[k]) for k in ("cx", "cy"))
        r = nonnegative(a["r"])
        return f"M{x-r},{y} A{r},{r} 0 1,0 {x+r},{y} A{r},{r} 0 1,0 {x-r},{y} Z"
    x, y = finite(a.get("x", 0)), finite(a.get("y", 0))
    w, h = nonnegative(a["width"]), nonnegative(a["height"])
    r = min(nonnegative(a.get("rx", 0)), w/2, h/2)
    if r == 0:
        return f"M{x},{y} H{x+w} V{y+h} H{x} Z"
    return (f"M{x+r},{y} H{x+w-r} A{r},{r} 0 0,1 {x+w},{y+r} "
            f"V{y+h-r} A{r},{r} 0 0,1 {x+w-r},{y+h} H{x+r} "
            f"A{r},{r} 0 0,1 {x},{y+h-r} V{y+r} A{r},{r} 0 0,1 {x+r},{y} Z")


def render(source):
    svg = ET.parse(source).getroot()
    w, h = (int(svg.attrib[k]) for k in ("width", "height"))
    if min(w,h) <= 0 or svg.attrib["viewBox"] != f"0 0 {w} {h}":
        raise ValueError("Unexpected viewBox")
    root = ET.Element("vector", {attr("width"): f"{w/2:g}dp", attr("height"): f"{h/2:g}dp",
                                  attr("viewportWidth"): str(w), attr("viewportHeight"): str(h)})
    styles = {"fill", "stroke", "stroke-width", "stroke-linecap"}
    geometry = {"rect": {"x","y","width","height","rx"}, "circle": {"cx","cy","r"}, "path":{"d"}}
    def walk(node, inherited):
        tag = node.tag.split("}")[-1]
        a = node.attrib
        allowed = styles | (geometry.get(tag, set()))
        if tag == "svg":
            allowed |= {"viewBox","width","height","role","aria-label"}
        elif tag not in ("g", *geometry):
            raise ValueError("Unsupported element: " + tag)
        if set(a) - allowed:
            raise ValueError("Unsupported attributes: " + str(set(a)-allowed))
        style = dict(inherited)
        style.update({k:v for k,v in a.items() if k in styles})
        for role in ("fill", "stroke"):
            value = style.get(role, "none")
            if value != "none" and not re.fullmatch(r"#[0-9A-Fa-f]{6}", value):
                raise ValueError("Unsupported paint: " + value)
        if "stroke-width" in style:
            nonnegative(style["stroke-width"])
        if style.get("stroke-linecap", "butt") not in ("butt", "round", "square"):
            raise ValueError("Unsupported stroke cap")
        if tag in ("svg","g"):
            for child in node:
                walk(child, style)
            return
        if len(node):
            raise ValueError("Unexpected nested geometry")
        values = {attr("pathData"): shape_path(tag,a),
                  attr("fillColor"): style.get("fill","#000000") if style.get("fill")!="none" else "#00000000"}
        if style.get("stroke","none") != "none":
            values[attr("strokeColor")] = style["stroke"]
            values[attr("strokeWidth")] = style.get("stroke-width","1")
            if "stroke-linecap" in style:
                values[attr("strokeLineCap")] = style["stroke-linecap"]
        ET.SubElement(root,"path",values)
    walk(svg,{})
    ET.indent(root, space="    ")
    return ("<!-- Generated from " + source.name + "; SHA256 " +
            hashlib.sha256(source.read_bytes()).hexdigest() + ". Synthetic asset, not a screenshot. -->\n"
            + ET.tostring(root,encoding="unicode") + "\n")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    for source,dest in ASSETS.items():
        text = render(SOURCE/source)
        path = DEST/dest
        if args.check:
            if not path.is_file() or path.read_text()!=text:
                raise SystemExit("Stale debug vector: "+dest)
        else:
            path.parent.mkdir(parents=True,exist_ok=True)
            path.write_text(text)
    print("P0 content vectors: 2/2 synchronized")


if __name__ == "__main__":
    main()
