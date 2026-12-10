# P0-03 — Organic Spatial: independent design dimensions

2026-12-10 · candidate, not owner-approved · implementation restricted to experimental sample.

## Research and implications

- [Google Design: expressive research](https://design.google/library/expressive-material-design-google-research), [CHI 2026 study](https://research.google/pubs/usability-hasnt-peaked-exploring-how-expressive-design-overcomes-the-usability-plateau/): 48 participants in 10 apps in the latter study, reported 20% faster tasks and 33% faster fixation on targets. Not a NOUS benchmark. Use expressive hierarchy and selective containment to make a task easier; avoid visually interchangeable cards.
- [Apple HIG Materials](https://developer.apple.com/design/human-interface-guidelines/materials), [Meet Liquid Glass](https://developer.apple.com/videos/play/wwdc2025/219/): distinct functional layer for floating controls, not blanket glass or stacked optics. NOUS reserves optical material for actual overlay, with solid fallback; not a clone of Apple's renderer.
- [Braun design history](https://secure-us.braun.com/en-us/design/design-and-innovation): simplicity/order/harmony, honest physical affordance. Tactility is meaningful precision and feedback, not a collection of photorealistic decorative controls.
- [NN/g visual design principles](https://www.nngroup.com/articles/principles-visual-design/), [aesthetic-usability effect](https://www.nngroup.com/articles/aesthetic-usability-effect/): scale, grouping, balance, contrast, hierarchy. A beautiful screenshot is not proof of successful task completion.
- [Android adaptive guidance](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-2), [scalable Compose content](https://developer.android.com/develop/ui/compose/accessibility/scalable-content): 48dp minimum touch areas, scalable type and responsive layout. [WCAG 2.2](https://www.w3.org/TR/WCAG22/): use 4.5:1 normal text and 3:1 applicable large text and functional non-text contrast as design thresholds; not a claim of full WCAG conformance.

## Evidence: #106 API29 controlled direction boards

Source [run 48641185865 / artifact 16454365550](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48641185865/artifacts/16454365550), SHA f3dc18f, 1080x2400 physical at 420dpi; approximately 411dp wide. API29 forces opaque fallback, so these boards cannot judge live refraction. Inspected original gallery light, Hub light, Lens light, Folio dark, Orbit dark boards. Other theme variants exist but are not scored as independently reviewed in this report. Compared pixel differences within each theme (mean absolute RGB per channel, 0–255, not a usability score): Editorial vs Spatial ranged 5.71–31.13 across the five fixtures/two themes; Editorial vs Tactile 6.98–31.70. Gallery headline wrapping dominates change. Actual findings:

| Fixture | Observation | Decision candidate |
|---|---|---|
| Gallery light | Editorial headline wraps; the other directions show more controls above dock. Same green hero competes for attention in every variant. | Distinguish hierarchy from density; reserve large display headings for meaningful editorial entry. |
| Hub light | Headline and card radius change, but identical green hero and two summary cards leave recent models partly below composer/dock. | Use a priority model summary and quiet inline metadata, make recent models reachable; test lower chrome cost. |
| Orbit dark | Three variations largely differ in type and corner radius, all share article-like hero and composer+dock. This is not the actual routing product. | In eventual product study use route/target decision first, not simulated browsing history. |
| Folio dark | Serif headings carry distinct editorial tone; Tactile exposes a little more collection content. Both colored hero and dock consume space. | Editorial type, calm solid reading plane, restrained context/navigation; compare a quieter continuation module. |
| Lens light | Tactile gives more compact heading and sharper frame, but all variants keep generic family dock and title above scene. | Instrument layout with one primary capture, precision frame, minimal neutral chrome; do not promise manual ISO capability in consumer. |

No human participant study or timing in NOUS yet. These are design review judgments, not quantified user preference. Do not assign arbitrary percentage mixtures or claim the three modes are complete. All screenshots are synthetic sample content.

## Synthesis: one language, three orthogonal jobs

Editorial = information hierarchy, Spatial = placement and depth, Tactile = interaction/feedback. Compose these by *role*, not per-app percentage. Family invariants: paper/ink/olive/clay palette unchanged; stable functional glyph family, consistent touch/focus/accessibility, content-first hierarchy, calibrated material depths; profile latitude is allowed.

- Hub: high-priority status/action visible, grouped data and progressive disclosure. Editorial organization + compact technical metadata.
- Orbit: clear destination and route action, optional sheet for rare commands. Spatial layer only where it helps transition.
- Folio: serif heading and reading typography, quiet surface and unobtrusive contextual controls.
- Lens: neutral viewfinder, real precision controls, minimal persistent chrome. Tactile interaction does not require a heavy visual frame.

New design candidate: **a chrome budget and one dominant task per viewport**. Record content viewport area excluding navigation/system insets; primary action fully visible and reachable without scroll for critical tasks; verify 48dp target and contrast. Proposal targets (not standards): ordinary browsing chrome <=25% usable height, camera/reader <=15% in immersive state; exceptions for IME and accessibility, where controls may reflow and scrolling is preferable to clipping. Validate against real tasks rather than tune to a number alone. Separate visual prominence from persistence: a primary action can remain accessible without permanent panels. A later task-specific screen pass is required after isolated studies; no consumer edits or new P1-P8 work here.

## Controlled factor lab

Implemented sample-only interactive lab with same content, palette, profile and viewport. Capture each specimen separately, no new stable library API. Within each factor:
- Material A/B/C: Porcelain/Frost/Optical, same navigation layer, capsule, content, underlying repeated contrast colors. On API29 all are opaque finishes; API35 can show supported optics. Never infer live optics from API29.
- Geometry A/B/C: 12dp, 28dp, asymmetric 30/12dp corners on same solid panel.
- Typography A/B/C: serif normal, sans normal, sans semibold, same 24sp/30sp size/line; contrast serif vs sans in A/B, weight in B/C. Not a test of every type role.
- Density A/B/C: 8/12/20dp inter-element gap, same padding and >=48dp primary action. Compare true relative height, do not normalize density away in boards.

12 specimens × two themes × two API levels = 48 new expected captures, plus 120 existing = 168. Eight new comparison boards per API. Each test asserts selected specimen tag, viewport visibility and saves actual Compose render. Captures are specimen crops, not entire device. Assess isolated factor results, then apply chosen combinations to four product-specific fixtures, confirm all combinations, use rubric in audit. Reject clipped controls or insufficient contrast; do not mark P0-03 complete or promote token values until evidence. No user approval assumed.

## Next decisions

After exact CI results: score all factor boards, choose provisional factor candidates, redesign *sample* compositions around tasks as identified in audit. Verify against same content, theme and viewport. Record rejected options and rationale, compare before/after. Owner chooses direction at final gate P0-16; no merge into main.

## Isolated factor review — b9b9071

Verified [run 48651792984](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48651792984), [API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48651792984/artifacts/16459690680) and [API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48651792984/artifacts/16457583161). Inspected all 16 factor boards; 84 PNGs/API, 168 total; both capture-quality.json empty. 1080×2400 at 420dpi. API29 font_scale null (default), API35 1.0.

| Factor | Observation | Candidate |
|---|---|---|
| Material | A/B mean RGB difference API29 light/dark 0.34/2.13 vs API35 9.04/9.22; A/C 1.75/0.66 vs 10.65/10.70. Capsule clips leading label in every variant, even opaque. | Porcelain for content, Frost navigation, selective Optical context; center material specimen text and retest. No GPU contrast or refraction proof from pixel differences. |
| Geometry | 12/28/asymmetric corners differ subtly, no observed clipping in solid specimens. | 12dp compact content, 28dp expanded panel, asymmetry selectively. |
| Typography | Serif regular editorial; sans semibold clearer utility hierarchy. Same specimen dimensions. | Serif reading and editorial headings, functional sans for utility/instrument. |
| Density | 474/507/570px at 420dpi (181/193/217dp). | 12dp default, 8dp grouped metadata, 20dp intentional section spacing. |

Provisional design judgment; no human usability study or physical device evidence. Reject clipped material specimen and retest.

## Task-first candidates

Opt-in sample preferences "Composição por tarefa (P0)"; original default and existing journeys/direction studies preserved. Hub quiet active model with explicit action, inline metrics, no generic dock; Orbit actual routing simulation with URL, destination and presentation instead of fictional browser feed; Folio quiet continuation/progress and reading return control; Lens larger synthetic scene and persistent capture/ISO bar without generic dock. No consumer business logic or new public API. Orbit intentionally changes task/content, so comparison is qualitative, not controlled causality. Six new captures/theme/API, 192 expected, ten comparison boards/API; primary action visibility/48dp checks, simulated routing, reading, capture. Chrome budget measurements, enlarged text, actual review and owner decision remain open. No checkbox completed prematurely.
