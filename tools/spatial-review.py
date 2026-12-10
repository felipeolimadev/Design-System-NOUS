"""Create local review sheets; previews are synthetic sample UI only, not goldens."""
from pathlib import Path
import base64
import json
from PIL import Image, ImageDraw, ImageStat

root = Path("captures")
root.mkdir(exist_ok=True)
result = []
for theme in ("light", "dark"):
    paths = sorted(root.glob(f"{theme}-*.png"))
    for p in paths:
        with Image.open(p) as im:
            im.verify()
        with Image.open(p) as im:
            result.append({"file": p.name, "width": im.width, "height": im.height,\n                           "scope": "modal-content" if p.name.endswith(("-10-lens-controls.png", "-14-preferences.png")) else "compose-window"})
    # Send the first five screen concepts in one review sheet, as well as the full
    # PNGs in the private Actions artifact. Review preview is never a golden.
    first = [p for p in paths if any(f"-{i:02d}-" in p.name for i in (1,2,4,6,9))]
    if not first:
        continue
    w, h = 216, 465
    sheet = Image.new("RGB", (w * len(first), h + 28), "#20231e")
    draw = ImageDraw.Draw(sheet)
    for i, p in enumerate(first):
        with Image.open(p) as im:
            im = im.convert("RGB")
            im.thumbnail((w-6, h), Image.Resampling.LANCZOS)
            sheet.paste(im, (i*w+(w-im.width)//2, 0))
        draw.text((i*w+6,h+4), p.stem, fill="white")
    out = root / f"{theme}-review.jpg"
    sheet.save(out, quality=70, optimize=True)
    encoded = base64.b64encode(out.read_bytes()).decode()
    # Bounded numbered log chunks allow visual review through the GitHub logs
    # connector without exposing the private repository or uploading externally.
    for i in range(0, len(encoded), 3000):
        print(f"SPATIAL_PREVIEW {theme} {i//3000:04d} {encoded[i:i+3000]}")
    # Separate close-up review sheet for material and interaction fixtures.
    detail = [p for p in paths if any(f"-{i:02d}-" in p.name for i in (10,12,13,14,15))]
    if detail:
        sheet = Image.new("RGB", (w * len(detail), h + 28), "#20231e")
        draw = ImageDraw.Draw(sheet)
        for i, p in enumerate(detail):
            with Image.open(p) as im:
                im = im.convert("RGB")
                im.thumbnail((w-6, h), Image.Resampling.LANCZOS)
                sheet.paste(im, (i*w+(w-im.width)//2, 0))
            draw.text((i*w+6,h+4), p.stem, fill="white")
        out = root / f"{theme}-detail.jpg"
        sheet.save(out, quality=76, optimize=True)
        encoded = base64.b64encode(out.read_bytes()).decode()
        for i in range(0, len(encoded), 3000):
            print(f"SPATIAL_DETAIL {theme} {i//3000:04d} {encoded[i:i+3000]}")
    # Compare identical fixture in the three directions, side by side.
    directions = ("editorial", "spatial", "tactile")
    fixtures = ("gallery", "hub", "orbit", "folio", "lens")
    for fixture in fixtures:
        candidates = [root / f"{theme}-study-{d}-{fixture}.png" for d in directions]
        if not all(p.exists() for p in candidates):
            continue
        w, h = 340, 740
        board = Image.new("RGB", (w * 3, h + 32), "#20231e")
        draw = ImageDraw.Draw(board)
        for i, (d, p) in enumerate(zip(directions, candidates)):
            with Image.open(p) as im:
                im = im.convert("RGB")
                im.thumbnail((w - 8, h), Image.Resampling.LANCZOS)
                board.paste(im, (i * w + (w - im.width) // 2, 0))
            draw.text((i * w + 8, h + 8), f"{fixture} / {d}", fill="white")
        board.save(root / f"{theme}-study-{fixture}.jpg", quality=88, optimize=True)
(root / "manifest.json").write_text(json.dumps(result, indent=2))
# Detect identical light/dark screenshots or stale frames. This is a sanity
# check, not a semantic screenshot test or a golden comparison.
from PIL import ImageChops
issues = []
for theme in ("light", "dark"):
    for fixture in ("gallery", "hub", "orbit", "folio", "lens"):
        for direction in ("editorial", "spatial", "tactile"):
            if not (root / f"{theme}-study-{direction}-{fixture}.png").exists():
                issues.append(f"missing study: {theme}/{fixture}/{direction}")
for name in ("01-gallery", "02-hub", "04-orbit", "06-folio", "09-lens"):
    a, b = root / f"light-{name}.png", root / f"dark-{name}.png"
    if not a.exists() or not b.exists():
        issues.append(f"missing theme pair: {name}")
        continue
    with Image.open(a) as x, Image.open(b) as y:
        x, y = x.convert("RGB"), y.convert("RGB")
        if x.size != y.size:
            issues.append(f"size mismatch: {name}")
        else:
            diff = ImageStat.Stat(ImageChops.difference(x,y)).mean
            if sum(diff)/3 < 20:
                issues.append(f"light/dark too similar: {name}: {diff}")
(root / "capture-quality.json").write_text(json.dumps(issues, indent=2))
if issues:
    raise SystemExit("Capture sanity failed: " + "; ".join(issues))
print(f"Captured {len(result)} screenshots (including partial journeys, if any).")
