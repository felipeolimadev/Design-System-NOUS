#!/usr/bin/env python3
"""Compare approved device-specific PNG baselines; never auto-approve captures."""
import argparse
from pathlib import Path
from PIL import Image, ImageChops

def main():
    p = argparse.ArgumentParser()
    p.add_argument("baseline", type=Path)
    p.add_argument("candidate", type=Path)
    p.add_argument("diff", type=Path)
    p.add_argument("--max-changed-percent", type=float, default=0.1)
    p.add_argument("--require-baseline", action="store_true")
    args = p.parse_args()
    args.diff.mkdir(parents=True, exist_ok=True)
    failures = []
    actual = {f.name: f for f in args.candidate.glob("*.png")}
    expected = {f.name: f for f in args.baseline.glob("*.png")}
    if not actual:
        raise SystemExit("No candidate screenshots produced")
    if not expected:
        print("No approved golden screenshots. Captures require visual review.")
        if args.require_baseline:
            raise SystemExit(1)
        return
    for name in sorted(expected.keys() | actual.keys()):
        if name not in expected or name not in actual:
            failures.append(name + ": missing expected/candidate screenshot")
            continue
        a, b = Image.open(expected[name]).convert("RGB"), Image.open(actual[name]).convert("RGB")
        if a.size != b.size:
            failures.append(name + ": different dimensions")
            continue
        d = ImageChops.difference(a, b)
        count = sum(1 for pixel in d.getdata() if max(pixel) > 8)
        percent = 100 * count / (a.width * a.height)
        d.save(args.diff / name)
        print(f"{name}: {percent:.3f}% changed pixels")
        if percent > args.max_changed_percent:
            failures.append(name + ": visual difference above threshold")
    if failures:
        raise SystemExit("\n".join(failures))

if __name__ == "__main__":
    main()
