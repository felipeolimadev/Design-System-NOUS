"""P0-11 candidate composition arithmetic, not rendered layout evidence.

Read existing spacing tokens instead of introducing new production tokens.
The minimum widths and reading measure are hypotheses for neutral specimens.
"""
import argparse
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WIDTHS = (320, 360, 390, 600, 840)
FIXTURES = ("reading", "collection", "instrument")


def roles(root=ROOT):
    tokens = json.loads((root/"tokens/nous.tokens.json").read_text())
    spacing = tokens["primitive"]["spacing"]
    def dim(item):
        value = item["$value"]
        if item["$type"] != "dimension" or value["unit"] != "px":
            raise ValueError("Unexpected token dimension")
        return value["value"]
    return {name:dim(spacing[name]) for name in ("md","lg","xl","xxl","touchTarget")}


def layout(width, fixture, *, font_scale=1.0, rtl=False, spacing=None):
    if not isinstance(width,int) or width < 320:
        raise ValueError("Review only widths of 320dp and above")
    if fixture not in FIXTURES or font_scale not in (1.0,1.3,2.0):
        raise ValueError("Unreviewed fixture or scale")
    s = spacing if spacing is not None else roles()
    margin = s["lg"] if width < 600 else s["xl"] if width < 840 else s["xxl"]
    gap = s["lg"]
    usable = width-2*margin
    # Reading remains a single uninterrupted plane; secondary information
    # moves beside the main content only when both regions have enough room.
    max_measure = 640
    min_primary, min_context = 440, 240
    two = fixture != "reading" and width >= 840 and font_scale <= 1.3 and usable >= min_primary+gap+min_context
    if two:
        context = max(min_context,min(320,usable//3))
        primary = usable-gap-context
        if primary < min_primary:
            raise ValueError("Insufficient primary region")
        start = margin
        slots = [(start,primary),(start+primary+gap,context)]
    else:
        primary = min(usable,max_measure) if fixture=="reading" else usable
        slots = [((width-primary)//2,primary)]
    physical = [(width-start-span,span) if rtl else (start,span) for start,span in slots]
    return {"width_dp":width,"fixture":fixture,"font_scale":font_scale,"rtl":rtl,
            "outer_margin_dp":margin,"region_gap_dp":gap,"min_touch_dp":s["touchTarget"],
            "layout":"main-context" if two else "stack",
            "regions":[{"role":role,"x_dp":x,"width_dp":span} for role,(x,span) in zip(("main","context"),physical)],
            "content_treatment":"uninterrupted-reading" if fixture=="reading" else
                "divided-list" if fixture=="collection" else "grouped-instruments"}


if __name__=="__main__":
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--output",type=Path)
    a=p.parse_args()
    result={"status":"candidate-not-approved","scope":"Arithmetic only; no Compose measurement, text reflow, IME or rendering guarantee.",
            "rows":[layout(w,f,font_scale=s,rtl=r) for w in WIDTHS for f in FIXTURES for s in (1.0,1.3,2.0) for r in (False,True)]}
    text=json.dumps(result,indent=2)+"\n"
    if a.output:a.output.write_text(text)
    else:print(text,end="")
