"""Audit real middle-option captures independently of surrounding text."""
import argparse
import json
from pathlib import Path
from PIL import Image, ImageChops

PHASES = ('before', 'before-repeat', 'early', 'middle', 'settled')


def load(path):
    with Image.open(path) as image:
        if image.format != 'PNG':
            raise ValueError('Expected PNG: ' + path.name)
        return image.convert('RGB')


def difference(before, after):
    if before.size != after.size:
        raise ValueError(f'Capture bounds changed: {before.size} != {after.size}')
    delta = ImageChops.difference(before, after)
    changed = sum(pixel != (0, 0, 0) for pixel in delta.getdata())
    return {'changed_pixels': changed, 'total_pixels': before.width * before.height,
            'max_channel_delta': max(hi for _, hi in delta.getextrema()),
            'bbox': delta.getbbox()}


def audit(root):
    rows, issues = [], []
    for variant in range(3):
        for region, suffix in (('whole', ''), ('untouched_option', '-option')):
            prefix = f'variant-{variant}-'
            try:
                before = load(root / f'{prefix}before{suffix}.png')
                for phase in PHASES[1:]:
                    after = load(root / f'{prefix}{phase}{suffix}.png')
                    row = difference(before, after)
                    rows.append(dict(row, variant=variant, region=region, phase=phase))
                    if (region == 'untouched_option' or phase == 'before-repeat') and row['changed_pixels']:
                        issues.append(f'{prefix}{phase}: {region} changed')
            except (OSError, ValueError) as exc:
                issues.append(f'{prefix}{region}: {exc}')
    return {'rows': rows, 'issues': issues, 'visual_approval': False,
            'scope': 'Exact RGB comparison; no tolerance or frame-rate inference.'}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('captures', type=Path)
    parser.add_argument('output', type=Path)
    args = parser.parse_args()
    result = audit(args.captures)
    args.output.write_text(json.dumps(result, indent=2) + '\n')
    print(f"Clock isolation: {len(result['rows'])}/24 comparisons; {len(result['issues'])} issues")
    raise SystemExit(int(bool(result['issues'])))
