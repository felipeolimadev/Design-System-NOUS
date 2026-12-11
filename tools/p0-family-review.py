#!/usr/bin/env python3
"""Offline P0 evidence helper; never changes source captures or approves a design."""
import argparse
import hashlib
import itertools
import json
from pathlib import Path
from PIL import Image, ImageChops, ImageStat


def review(root, out, header_px):
    root, out = root.resolve(), out.resolve()
    if root == out or root in out.parents:
        raise ValueError('Output must be outside the input capture directory')
    out.mkdir(parents=True, exist_ok=True)
    report = {'header_px': header_px, 'direction_differences': [], 'inputs': {}}

    def load(name):
        path = root / name
        report['inputs'][name] = hashlib.sha256(path.read_bytes()).hexdigest()
        with Image.open(path) as im:
            return im.convert('RGB')

    for theme in ('light', 'dark'):
        for fixture in ('gallery', 'hub', 'orbit', 'folio', 'lens'):
            images = {d: load(f'{theme}-study-{d}-{fixture}.png')
                      for d in ('editorial', 'spatial', 'tactile')}
            for a, b in itertools.combinations(images, 2):
                if images[a].size != images[b].size:
                    raise ValueError(f'Mismatched study dimensions: {theme}/{fixture}')
                diff = ImageStat.Stat(ImageChops.difference(images[a], images[b])).mean
                report['direction_differences'].append({'theme': theme, 'fixture': fixture,
                    'pair': [a, b], 'mean_rgb_difference_0_255': round(sum(diff)/3, 3)})
        # Crop only the explicitly reviewed header, never mutate the original.
        images = [load(f'{theme}-task-{name}.png') for name in ('hub', 'orbit', 'folio', 'lens')]
        if len({im.size for im in images}) != 1 or not 0 <= header_px < images[0].height:
            raise ValueError('Inconsistent task dimensions or invalid header crop')
        tiles = []
        for im in images:
            tile = im.crop((0, header_px, im.width, im.height))
            tile.thumbnail((340, 760), Image.Resampling.LANCZOS)
            tiles.append(tile)
        board = Image.new('RGB', (sum(t.width for t in tiles)+24, max(t.height for t in tiles)), '#20231e')
        x = 0
        for tile in tiles:
            board.paste(tile, (x, 0))
            x += tile.width + 8
        board.save(out / f'{theme}-family-without-header.png')
    report['limitation'] = 'Pixel differences measure change, not visual quality or accessibility. Header crop is review-only; product names may appear in content.'
    (out / 'p0-evidence.json').write_text(json.dumps(report, indent=2), encoding='utf-8')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('captures', type=Path)
    parser.add_argument('output', type=Path)
    parser.add_argument('--header-px', type=int, required=True, help='Manually verified header height for this device')
    args = parser.parse_args()
    review(args.captures, args.output, args.header_px)
