# Organic Editorial — working design language

NOUS is a human-centered family: paper-like backgrounds, ink-like content, restrained olive selection, clay secondary accent, serif display titles and functional system typography. Material 3 handles behavior; Haze renders optical surfaces. Do not make everything glass.

## Tokens (reference: ReaderColors.kt, liquid-glass)

| Token | Light | Dark | Purpose |
|---|---|---|---|
| Canvas | #F4F1E9 | #20231E | Screen background |
| Surface | #FBF9F4 | #292D26 | Solid card |
| Muted | #ECE9E0 | #32372F | Neutral alternate |
| Ink | #252922 | #F0EBDD | Primary text |
| Secondary | #64675F | #C1C2B7 | Supporting text |
| Tertiary | #5C5E56 | #A4A69B | Metadata |
| Olive | #58664C | #B8C99F | Primary actions |
| OliveSoft | #E4E8DB | #3B4634 | Selection |
| Clay | #944E37 | #E2A087 | Secondary accent |
| Border | #DFDDD4 | #484D43 | Boundaries |
| Offline | #536B53 | #B5CBAF | Offline status |
| OfflineSoft | #E5EBE1 | #354238 | Offline container |

Typography copied from Reader theme: display 36/42 sp serif, headline 34/40 and 24/30 sp serif; title 20/27, 16/22 and 14/20 system; body 16/24, 14/20, 12/17; labels 13/18, 12/16. Use semantic roles, never fixed line heights on arbitrary text.

## Proposed additional foundations

Spacing 4/8/12/16/24/32/48 dp; touch 48 dp. Corner radii compact 10, control 12, menu 16, card 18, panel 28, pill 50%. Motion fast 120 ms, standard 220 ms, slow 320 ms; opt-in reduce-motion preference returns snap for shared specs. Material 3's own transitions are not globally disabled by this preference.

## Material policy

Regular and Thin use one Haze source per host, with base diffusion .72, refraction .35, blur 1 + diffusion * 18 dp and displacement refraction * 34 dp, derived from ReaderGlass.kt. Optical settings retain original white point, contrast, ambient response, specular, chroma and rim profiles. Thin changes tint strength. This first implementation intentionally restricts optical effects to API 33+ hardware accelerated views; API 31–32, missing host, inspection and reduce-transparency use opaque surfaces. Dense/Solid are opaque by design in this initial version; do not promise optical popup rendering. This is a conservative divergence from the reference and requires visual approval.

Keep content opaque; reserve optical glass for floating controls. Prefer a single capsule for related actions. Menus, dialogs and sheets use solid surfaces for reliable contrast across windows. Test over bright photos, dark photos, moving text, and low contrast.

## Brand

See brand/README.md. Naming and icon artwork proposals are not final trademark or product decisions. Functional UI icons are Material outlined glyphs pending custom artwork.
