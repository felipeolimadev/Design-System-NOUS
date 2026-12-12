"""Audit B/C cancellation, reversal and press evidence without relaxing clock gates."""
import argparse
import json
from pathlib import Path
from PIL import ImageChops
from p0_clock_isolation import load, difference

PHASES = ('pressed-selected', 'cancelled-selected', 'pressed-unselected',
          'cancelled-unselected', 'forward', 'reversing', 'reversed-settled')
REST = {'cancelled-selected', 'cancelled-unselected', 'reversed-settled'}


def audit(root):
    rows, issues, press_deltas = [], [], {}
    for variant in (1, 2):
        prefix = f'variant-{variant}-'
        try:
            before = load(root / f'{prefix}before.png')
            option = load(root / f'{prefix}before-option.png')
        except (OSError, ValueError) as exc:
            issues.append(f'{prefix}baseline: {exc}')
            continue
        previous_time = 0
        for phase in PHASES:
            try:
                frame = load(root / f'{prefix}{phase}.png')
                untouched = load(root / f'{prefix}{phase}-option.png')
                elapsed = int((root / f'{prefix}{phase}.txt').read_text().strip())
                whole = difference(before, frame)
                middle = difference(option, untouched)
                rows.append(dict(variant=variant, phase=phase, elapsed_ms=elapsed,
                                 whole=whole, untouched_option=middle))
                if elapsed <= previous_time:
                    issues.append(f'{prefix}{phase}: non-increasing clock')
                previous_time = elapsed
                if middle['changed_pixels']:
                    issues.append(f'{prefix}{phase}: untouched_option changed')
                if phase in REST and whole['changed_pixels']:
                    issues.append(f'{prefix}{phase}: resting frame not restored')
                if phase not in REST and not whole['changed_pixels']:
                    issues.append(f'{prefix}{phase}: no visible response')
                if phase == 'pressed-selected':
                    press_deltas[variant] = ImageChops.difference(before, frame)
            except (OSError, ValueError) as exc:
                issues.append(f'{prefix}{phase}: {exc}')
    contrast = None
    if len(press_deltas) == 2:
        try:
            contrast = difference(press_deltas[1], press_deltas[2])
            # Deltas of 1–3 levels have already been observed in unchanged text.
            # Reject a claimed tactile difference if it is no stronger than that
            # noise floor; this does NOT exempt any untouched-option difference.
            if contrast['max_channel_delta'] <= 3:
                issues.append('B/C selected press: no distinct visible response above observed raster variation')
        except ValueError as exc:
            issues.append(f'B/C selected press: {exc}')
    return {'rows': rows, 'issues': issues, 'selected_press_delta_comparison': contrast,
            'visual_approval': False,
            'scope': 'Exact RGB; logical clock only. Whole-frame restoration includes labels; '
                     'B/C difference is necessary, not sufficient, evidence of tactile response.'}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('captures', type=Path)
    parser.add_argument('output', type=Path)
    args = parser.parse_args()
    result = audit(args.captures)
    args.output.write_text(json.dumps(result, indent=2) + '\n')
    print(f"Clock interruptions: {len(result['rows'])}/14 comparisons; {len(result['issues'])} issues")
    raise SystemExit(int(bool(result['issues'])))
