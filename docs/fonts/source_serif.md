# source_serif
Source: https://github.com/google/fonts/blob/main/ofl/sourceserif4/SourceSerif4%5Bopsz,wght%5D.ttf
Upstream Git blob: 40bbb58cb58e893ad0470f0bb291e096c73d3554
License: SIL OFL 1.1, included in AAR assets/licenses.

## Binary audit — 2026-12-11 (source SHA 904f185)

- SHA-256: `97b2d4da6e3cb494b5a1e66ae176914d852ccabef49e0c02c0df25f3e39aca0b`.
- Variable axes: `wght=200..900` (default 400), `opsz=8..60` (default 20).
- Direct cmap coverage includes all 33 required characters sampled from PT-BR/EN copy, accents, punctuation, currency, minus sign and numeric examples; no missing glyph in that sample.
- The library currently sets `wght` explicitly; optical-size behavior is not explicitly configured per text role. Evaluate `FontVariation.opticalSizing(textSize)` in the isolated P0-08 specimen before changing shared typography. AndroidX Compose UI 1.12.1 is resolved by BOM 2026.09.00; the API was added in 1.10.0. See https://developer.android.com/reference/kotlin/androidx/compose/ui/text/font/FontVariation.
