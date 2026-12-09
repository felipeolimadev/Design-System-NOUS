# Token source and Figma handoff

tokens/nous.tokens.json follows the DTCG 2025.10 color/dimension representation with primitive, semantic and component aliases. The Android generator validates aliases and generates the existing palette, spacing, radius, elevation and status constants. The px dimension represents the same design-unit number as Android dp; it is not a physical device pixel.

Run python3 tools/generate_tokens.py after editing the token file and python3 tools/generate_tokens.py --check in CI. Import the DTCG source into a compatible Figma token tool; verify alias resolution and mode mapping before changing approved variables. No Figma file is modified automatically. Source: https://www.designtokens.org/tr/2025.10/format/.
