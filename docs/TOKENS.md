# Token source and Figma handoff

tokens/nous.tokens.json follows the DTCG 2025.10 color/dimension representation with primitive, semantic and component aliases. The Android generator validates aliases and generates the existing palette, spacing, radius, elevation and status constants. The px dimension represents the same design-unit number as Android dp; it is not a physical device pixel.

Run python3 tools/generate_tokens.py after editing the token file and python3 tools/generate_tokens.py --check in CI. Import the DTCG source into a compatible Figma token tool; verify alias resolution and mode mapping before changing approved variables. No Figma file is modified automatically. Source: https://www.designtokens.org/tr/2025.10/format/.

## Validation contract (P0-07)

The NOUS generator supports its explicit opaque sRGB color, nonnegative px dimension and finite number subset of DTCG, not all DTCG formats. Every token and alias is validated, including colors that are not emitted in Kotlin: three finite RGB channels in [0,1], a six-digit hex agreeing with the channels, and opaque alpha only. Unknown paths, aliases to groups, incompatible types, cycles and malformed tokens fail with contextual errors. The palette is unchanged. Run `python3 -m unittest discover -s tools -p 'test_spatial_tokens.py'` and `python3 tools/generate_tokens.py --check` before accepting token changes.

## Spatial role geometry and timing

P0-07: navigation/contextual radii and feedback/transition/expansion durations, including product caps, now resolve through primitive → semantic → component spatialCandidate aliases. New radii use DTCG dimension px (mapped to dp); durations use DTCG duration ms. The generator requires integral nonnegative values and preserves the existing Int role contract and legacy number tokens. Values and material choices are unchanged. Material policies and remaining geometry/density roles are still candidates for separate migration. No Figma master edits or stable approval.

### Shared spatial geometry

Eight canonical geometry values now resolve from `spatialCandidate.geometry`: content/panel/editorial corner radii, minimum touch target, gutter, metadata gap, and capsule corner percent. Dimensions use DTCG px mapped to dp; the capsule is a bounded integer percentage (0–50), not a dp radius. The generator enforces the existing 48dp minimum target token. `SpatialGeometry` retains its public property types and values; metadata spacing remains 3dp. This is a value-preserving migration, not a change to measured accessibility coverage or a new visual direction.

### Solid and optical material policy

Twenty-one normalized numeric roles in `spatialCandidate.material` define the existing upper/lower gradient strengths, frost/optical diffusion and refraction, minimum scrim alpha, and balanced-quality multipliers. All are bounded in [0,1], resolved via primitive → semantic → component aliases and emitted as Kotlin Float constants. These are fractions rather than physical px, percent literals or milliseconds. The migration preserves original Float values, contrast thresholds, palette, elevation policy, adaptive opaque fallback and scrim search. It does not migrate the separate procedural shader parameters or establish physical-device visual parity. No public API or portal changes.

### Procedural finish presets

35 normalized roles in `spatialCandidate.procedural` preserve the paper presets, porcelain roughness/highlight/shadow and graphite/mineral finish inputs. Values remain [0,1] Float constants. AGSL mathematics, algorithm constants, contrast bound, hardware gating and fallback are unchanged. Some graphite/mineral inputs are not consumed by every shader branch; tokenization does not imply visual effect. Renderer regression and physical approval pending.

### Typography metrics (value-preserving)

35 existing text size, line-height and signed tracking roles in `spatialCandidate.typography` resolve through primitive/semantic/component aliases. Reference size/line dimensions use px, mapped to Android sp (not dp), and follow system font scaling; tracking is a signed numeric reference-unit role, mapped to sp. Preserve font families, weights, default/unset tracking and the inherited Material styles. Require positive integer sizes/lines, line-height at least font size and tracking within -4..4. This does not redesign the scale or certify 200% accessibility. No new fonts or assets. Android regression and density policies remain pending.

### Direction and density dimension roles

20 existing directional dimensions (six roles each for Editorial, Spatial and Tactile, plus two product gap limits) now use typed DTCG px dimensions at all three alias levels. Display size and line height map to sp; radii, spacing, elevation and product gap caps map to dp. The generated Kotlin Int values and API remain byte-for-byte unchanged by design. The generator rejects dimensionless values, fractional/nonpositive display sizes and line heights below size. Technical-headline selection remains a numeric 0/1 flag, and capsule percentage, tracking and material fractions retain their existing types. No change to Figma variables, component appearance or maturity credit. Full Python/Android/Web CI is still required on this revision.

### Figma variable handoff (non-mutating)

Run `python3 tools/figma_token_handoff.py --output figma-token-plan.json` to create a deterministic mapping plan, not a Figma REST payload. It maps every source leaf exactly once into 6 collections and 499 variable names (539 mode entries, 346 alias entries), pairing Light/Dark colors and using Default for reference dimensions/numbers/durations. Color values are normalized RGBA; FLOAT values retain documented units (dp/sp/ms/fraction/percent/0/1), not physical pixels. Preserve actual variable aliases rather than flattening. Before applying, match existing Figma collection/mode/variable IDs, coordinate Light/Dark across the three color collections, audit scopes and text styles, and obtain explicit review of any changes to masters. This is a plan, not proof of live Figma parity. Run `python3 -m unittest discover -s tools -p 'test_figma_token_handoff.py'` to validate coverage, aliases, modes and deterministic output. No live Figma edits.
