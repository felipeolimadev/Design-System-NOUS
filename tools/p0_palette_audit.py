#!/usr/bin/env python3
"""P0 candidate M3 role contract. Offline token math, not rendered pixel evidence."""
import json
import generate_tokens as tokens


def rgb(path):
    if path == 'neutral.black':
        return (0., 0., 0.)
    mode, name = path.split('.')
    value = tokens.resolve(f'semantic.{mode}.{name}')
    return tuple(int(value['hex'][i:i+2], 16) / 255 for i in (1, 3, 5))


def luminance(color):
    linear = [v / 12.92 if v <= .04045 else ((v + .055) / 1.055) ** 2.4 for v in color]
    return sum(v * w for v, w in zip(linear, (.2126, .7152, .0722)))


def contrast(a, b):
    x, y = sorted((luminance(a), luminance(b)))
    return (y + .05) / (x + .05)


def over(fg, bg, alpha):
    return tuple(f * alpha + b * (1-alpha) for f, b in zip(fg, bg))


def roles(mode):
    if mode not in ('light', 'dark'):
        raise ValueError('Unknown theme')
    opposite = 'dark' if mode == 'light' else 'light'
    local = lambda name: f'{mode}.{name}'
    accent_on = 'light.ink' if mode == 'dark' else 'light.surface'
    result = {}
    for name, accent, container in [('primary', 'olive', 'oliveSoft'), ('secondary', 'clay', 'muted'), ('tertiary', 'offline', 'offlineSoft')]:
        cap = name.capitalize()
        result.update({name: local(accent), 'on'+cap: accent_on, name+'Container': local(container), 'on'+cap+'Container': local('ink'),
                       name+'Fixed': 'light.'+container, name+'FixedDim': 'dark.'+accent,
                       'on'+cap+'Fixed': 'light.ink', 'on'+cap+'FixedVariant': 'light.ink'})
    result.update({name: local(token) for name, token in {
        'background':'canvas', 'onBackground':'ink', 'surface':'surface', 'onSurface':'ink',
        'surfaceVariant':'muted', 'onSurfaceVariant':'secondary', 'outline':'secondary', 'outlineVariant':'border',
        'surfaceTint':'olive', 'surfaceBright':'surface', 'surfaceDim':'canvas', 'surfaceContainerLowest':'canvas',
        'surfaceContainerLow':'surface', 'surfaceContainer':'surface', 'surfaceContainerHigh':'muted', 'surfaceContainerHighest':'muted',
        'error':'error', 'onError':'errorSoft', 'errorContainer':'errorSoft', 'onErrorContainer':'error'}.items()})
    result.update(inverseSurface=opposite+'.surface', inverseOnSurface=opposite+'.ink',
                  inversePrimary=opposite+'.olive', scrim='neutral.black')
    return result


def audit(mode):
    r = roles(mode)
    pairs = []
    def check(fg, bg, minimum=4.5):
        ratio = contrast(rgb(r[fg]), rgb(r[bg]))
        pairs.append(dict(foreground=fg, background=bg, ratio=round(ratio, 3), minimum=minimum, passed=ratio >= minimum))
    for name in ('primary', 'secondary', 'tertiary'):
        cap = name.capitalize()
        check('on'+cap, name)
        check('on'+cap+'Container', name+'Container')
        for suffix in ('Fixed', 'FixedDim'):
            for fg in ('on'+cap+'Fixed', 'on'+cap+'FixedVariant'):
                check(fg, name+suffix)
    for fg, bg in [('onBackground','background'), ('onSurfaceVariant','surfaceVariant'), ('onError','error'), ('onErrorContainer','errorContainer'), ('inverseOnSurface','inverseSurface'), ('inversePrimary','inverseSurface')]:
        check(fg, bg)
    for bg in ('surface','surfaceBright','surfaceDim','surfaceContainerLowest','surfaceContainerLow','surfaceContainer','surfaceContainerHigh','surfaceContainerHighest'):
        check('onSurface', bg)
        check('onSurfaceVariant', bg)
        check('outline', bg, 3)
        check('primary', bg, 3)
        check('error', bg, 3)
    disabled = []
    for bg in ('surface','background','surfaceVariant'):
        base, ink = rgb(r[bg]), rgb(r['onSurface'])
        container = over(ink, base, .12)
        disabled.append(dict(background=bg, textOnBase=round(contrast(over(ink, base, .38), base), 3),
                             textOnDisabledContainer=round(contrast(over(ink, container, .38), container), 3)))
    return dict(theme=mode, roles=r, pairs=pairs, disabled=disabled,
                exceptions=['outlineVariant is decorative only', 'disabled inactive controls are measured, not certified',
                            'scrim is an occlusion layer; no text on scrim alone', 'surfaceTint is composited; rendered measurement pending'],
                candidateOnly=True)


def main():
    report = [audit(mode) for mode in ('light','dark')]
    print(json.dumps(report, indent=2))
    return int(any(not p['passed'] for a in report for p in a['pairs']))


if __name__ == '__main__':
    raise SystemExit(main())
