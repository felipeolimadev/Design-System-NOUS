"""Create local review sheets; previews are synthetic sample UI only, not goldens."""
from pathlib import Path
import base64
import json
from PIL import Image, ImageDraw

root = Path("captures")
root.mkdir(exist_ok=True)
result = []
for theme in ("light", "dark"):
    paths = sorted(root.glob(f"{theme}-*.png"))
    for p in paths:
        with Image.open(p) as im:
            im.verify()
        with Image.open(p) as im:
            result.append({"file": p.name, "width": im.width, "height": im.height})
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
(root / "manifest.json").write_text(json.dumps(result, indent=2))
print(f"Captured {len(result)} screenshots (including partial journeys, if any).")
