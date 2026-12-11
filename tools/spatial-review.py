"""Create local review sheets; previews are synthetic sample UI only, not goldens."""
from pathlib import Path
import base64
import json
from PIL import Image, ImageDraw, ImageStat

root = Path("captures")
root.mkdir(exist_ok=True)
result = []
issues = []
for theme in ("light", "dark"):
    paths = sorted(root.glob(f"{theme}-*.png"))
    for p in paths:
        with Image.open(p) as im:
            im.verify()
        with Image.open(p) as im:
            result.append({"file": p.name, "width": im.width, "height": im.height,
                           "scope": "factor-specimen" if "-factor-" in p.name else "modal-content" if p.name.endswith(("-10-lens-controls.png", "-14-preferences.png", "-task-orbit-sheet.png")) else "compose-window"})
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
    # Actual task compositions, not the legacy demos.
    task_names = ("hub", "orbit", "orbit-sheet", "folio", "lens")
    tasks = [root / f"{theme}-task-{name}.png" for name in task_names]
    if all(p.exists() for p in tasks):
        board = Image.new("RGB", (216 * len(tasks), 493), "#20231e")
        draw = ImageDraw.Draw(board)
        for i, (name, p) in enumerate(zip(task_names, tasks)):
            with Image.open(p) as im:
                im = im.convert("RGB")
                im.thumbnail((210, 465), Image.Resampling.LANCZOS)
                board.paste(im, (i * 216 + (216 - im.width) // 2, 0))
            draw.text((i * 216 + 6, 469), name, fill="white")
        task_out = root / f"{theme}-task-review.jpg"
        board.save(task_out, quality=76, optimize=True)
        encoded = base64.b64encode(task_out.read_bytes()).decode()
        for i in range(0, len(encoded), 3000):
            print(f"SPATIAL_TASK {theme} {i//3000:04d} {encoded[i:i+3000]}")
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
    # Compare baseline and optical candidate separately at real system scales.
    for suffix in ("", "-optical"):
        type_candidates = [root / f"{theme}-typography{suffix}-{scale}.png" for scale in (100, 130, 200)]
        if all(p.exists() for p in type_candidates):
            w, h = 360, 900
            board = Image.new("RGB", (w * 3, h + 34), "#20231e")
            draw = ImageDraw.Draw(board)
            for i, (scale, p) in enumerate(zip((100, 130, 200), type_candidates)):
                with Image.open(p) as im:
                    im = im.convert("RGB")
                    im.thumbnail((w - 8, h), Image.Resampling.LANCZOS)
                    board.paste(im, (i * w + (w - im.width) // 2, 0))
                draw.text((i * w + 8, h + 8), f"system font {scale}%", fill="white")
            out = root / f"{theme}-typography{suffix}-review.jpg"
            board.save(out, quality=88, optimize=True)
            encoded = base64.b64encode(out.read_bytes()).decode()
            for i in range(0, len(encoded), 3000):
                print(f"SPATIAL_TYPE{suffix.upper()} {theme} {i//3000:04d} {encoded[i:i+3000]}")
        else:
            issues.extend(f"missing editorial typography scale: {p.name}" for p in type_candidates if not p.exists())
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
    # Isolated factor boards preserve relative specimen height, including density.
    for factor in ("material", "geometry", "typography", "density", "interaction", "states"):
        candidates = [root / f"{theme}-factor-{factor}-{i}.png" for i in range(4 if factor in ("geometry", "typography") else 3)]
        if not all(p.exists() for p in candidates):
            continue
        with Image.open(candidates[0]) as first:
            source_width = first.width
        w = 340
        factor_images = []
        for p in candidates:
            with Image.open(p) as im:
                im = im.convert("RGB")
                scale = min(1, (w - 8) / source_width)
                factor_images.append(im.resize((max(1, round(im.width * scale)), max(1, round(im.height * scale))), Image.Resampling.LANCZOS))
        h = max(im.height for im in factor_images)
        board = Image.new("RGB", (w * len(factor_images), h + 32), "#20231e")
        draw = ImageDraw.Draw(board)
        for i, im in enumerate(factor_images):
            board.paste(im, (i * w + (w - im.width) // 2, 24))
            draw.text((i * w + 8, 4), f"{factor} / {chr(65 + i)}", fill="white")
        board.save(root / f"{theme}-factor-{factor}.jpg", quality=90, optimize=True)
    for fixture, baseline in (("hub", "02-hub"), ("orbit", "04-orbit"), ("folio", "06-folio"), ("folio-reader", "07-folio-reader"), ("lens", "09-lens")):
        candidates = [root / f"{theme}-{baseline}.png", root / f"{theme}-task-{fixture}.png"]
        if not all(p.exists() for p in candidates):
            continue
        w, h = 340, 740
        board = Image.new("RGB", (w * 2, h + 32), "#20231e")
        draw = ImageDraw.Draw(board)
        for i, (label, p) in enumerate(zip(("baseline", "task candidate"), candidates)):
            with Image.open(p) as im:
                im = im.convert("RGB")
                im.thumbnail((w - 8, h), Image.Resampling.LANCZOS)
                board.paste(im, (i*w+(w-im.width)//2, 0))
            draw.text((i*w+8,h+8), f"{fixture} / {label}", fill="white")
        board.save(root / f"{theme}-task-compare-{fixture}.jpg", quality=88, optimize=True)
# Compare dedicated role crops rather than two clipped full-scale viewports.
# Keep equality diagnostic: a visual difference alone is not proof of correct opsz.
from PIL import ImageChops
role_root = root / "typography-roles"
optical_report = []
for theme in ("light", "dark"):
    for role in ("displayLarge", "headlineLarge"):
        pairs = []
        for scale in (100, 130, 200):
            paths = [role_root / f"{theme}-type-role-{variant}-{scale}-{role}.png" for variant in (0, 3)]
            missing = [p for p in paths if not p.is_file()]
            if missing:
                issues.extend(f"missing optical role: {p.name}" for p in missing)
                continue
            try:
                images = []
                for path in paths:
                    with Image.open(path) as im:
                        if im.format != "PNG":
                            raise ValueError("Expected PNG")
                        im.load()
                        images.append(im.convert("RGB"))
                a, d = images
                same = a.size == d.size and ImageChops.difference(a, d).getbbox() is None
                optical_report.append({"theme": theme, "role": role, "scale": scale,
                    "files": [p.name for p in paths], "sizes": [list(im.size) for im in images],
                    "identical_pixels": same})
                pairs.append((scale, images))
            except (OSError, ValueError) as exc:
                issues.append(f"invalid optical role: {theme}/{role}/{scale}: {exc}")
        if pairs:
            width = 450
            rows = []
            for scale, images in pairs:
                factor = min(1, (width-16) / max(im.width for im in images))
                rows.append((scale, [im.resize((max(1,round(im.width*factor)), max(1,round(im.height*factor))), Image.Resampling.LANCZOS) for im in images]))
            board = Image.new("RGB", (width*2, 32+sum(36+max(im.height for im in pair) for _,pair in rows)), "#20231e")
            draw = ImageDraw.Draw(board)
            draw.text((8,8),"A / baseline",fill="white")
            draw.text((width+8,8),"D / optical",fill="white")
            y = 32
            for scale, pair in rows:
                draw.text((8,y),f"{role} / {scale}%",fill="white")
                y += 20
                for index, im in enumerate(pair):
                    board.paste(im, (index*width+(width-im.width)//2,y))
                y += max(im.height for im in pair)+16
            board.save(root / f"{theme}-optical-{role}.jpg", quality=88)
(root / "optical-role-review.json").write_text(json.dumps(optical_report, indent=2))
(root / "manifest.json").write_text(json.dumps(result, indent=2))
# Detect identical light/dark screenshots or stale frames. This is a sanity
# check, not a semantic screenshot test or a golden comparison.
from PIL import ImageChops
for theme in ("light", "dark"):
    for fixture in ("hub", "orbit", "orbit-sheet", "orbit-result", "folio", "folio-reader", "lens"):
        if not (root / f"{theme}-task-{fixture}.png").exists():
            issues.append(f"missing task candidate: {theme}/{fixture}")
for theme in ("light", "dark"):
    for factor in ("material", "geometry", "typography", "density", "interaction", "states"):
        for i in range(4 if factor in ("geometry", "typography") else 3):
            if not (root / f"{theme}-factor-{factor}-{i}.png").exists():
                issues.append(f"missing factor: {theme}/{factor}/{i}")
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
