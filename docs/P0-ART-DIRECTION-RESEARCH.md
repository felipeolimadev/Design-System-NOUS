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


## Review of task-first candidates — 18c7652

Evidence: [Android validation](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48661369085) build and sample publication passed; [device review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48661368950) passed. Downloaded original artifacts [API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48661368950/artifacts/16463171772), [API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48661368950/artifacts/16463806316). Verified 96 PNGs per API, both quality files empty, 20 successful instrumentation test executions (5 tests x 2 themes x 2 APIs). Reviewed all 20 before/after boards and API35 material and gallery boards in both themes, plus enabled routing result in API35 light. No inline screenshots in chat.

| Fixture | Baseline vs candidate | Decision |
|---|---|---|
| Hub | Two visible recent model entries become three fully visible; explicit Open model action, quieter metrics and less bottom chrome. | Retain task-first layout; reduce repeated surfaces/dividers; emphasize actual model status. |
| Orbit | Fictional article/feed replaced by synthetic URL/destination/presentation. Disabled action visible until valid URL; valid URL result confirms selected route and presentation. | Retain routing model. Improve destination affordance (chevron/label), keep requested presentation distinct from browser capability, explore compact actionable link sheet. No claim about actual browser compatibility. Not equivalent content, so only qualitative comparison. |
| Folio | Third item now fully visible in library; article content unchanged, less competing accent and reader dock removed. Candidate still has generic cards/dock in library, much unused space below short article, return control at bottom. | Retain calm reading plane, restore restrained editorial character through typography/list rhythm rather than a bright hero. Test longer text and a smaller context/return affordance. |
| Lens | Larger synthetic scene, capture button remains at thumb area, no redundant dock. API35 light scanline measurement of rectangular gradient scene: baseline 922 x 645 px (594690 px²), candidate 974 x 893 (869782 px²), +46.3% area. The scene is synthetic and does not establish real camera quality. | Keep stationary capture bar; restore neutral optical framing and subtle technical markers, reduce heading/chrome for true immersion. |
| Gallery | Editorial headline wraps in two lines while Spatial and Tactile stay single-line on this device. Spatial retains serif family and balanced hierarchy, Tactile prioritizes density. | Use Spatial as specimen presentation default candidate, keep all direction controls. No default change yet. |

Reviewer rubric, 1–5 ordinal judgment (1 obstructive, 3 adequate, 5 excellent). Each tuple = identity, clarity, visual comfort, perceived speed; perceived speed means ease of locating action in a still frame, not task latency or participant data. Ratings are subjective and only apply to reviewed fixtures at default scale.

| Product | Original | Task-first candidate |
|---|---|---|
| Hub | 4/3/3/3 | 4/5/4/4 |
| Orbit | 3/2/3/2 | 3/4/4/4 |
| Folio | 4/3/3/3 | 4/4/4/4 |
| Lens | 3/3/3/3 | 4/5/4/5 |

Gallery direction judgment (API35 light/dark): Editorial 5/3/4/3; Spatial 4/4/4/4; Tactile 3/4/4/4. Centering repaired the clipped label in the API35 material specimen in both themes. Not a general guarantee against clipping in arbitrary capsule contents. Optical/Frost contrast remains a separate measured gate. Viewport-height chrome budget has not been measured from layout bounds; screenshots alone cannot prove the 25%/15% targets, and insets/IME/font scale/physical ergonomics require additional testing. No quantitative usability claim. No change to consumer apps or defaults. Recommend task-first candidate with the refinements above, using Editorial for Hub/Folio hierarchy, Spatial selectively for navigation/context and Tactile for Lens precision. Keep P0-03 in REVIEW because owner selection is required and the full rubric for all three direction variants across four products is not yet recorded. Do not mark P0-16 or merge to main.


## P0-03 completed study and owner selection — 2026-12-10

Reviewed the full equivalent matrix from [18c7652 device review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48661368950): all 60 direction PNGs (5 fixtures × 3 directions × 2 themes × 2 APIs) from the two original artifacts linked above. The following ordinal scores (identity / clarity / comfort / perceived speed, 1–5) are reviewer judgments, not participant measurements. Speed = locating the task in a still image. Actual device performance is not inferred. Scores are for the equivalent-content baseline, not the task-first compositions. All three options retain the generic pill/dock/card vocabulary, which is the main remaining identity defect.

| Fixture | Editorial | Spatial | Tactile | Observed trade-off |
|---|---|---|---|---|
| Gallery | 5/3/4/3 | 4/4/4/4 | 3/4/4/4 | Editorial wraps large title; Spatial keeps serif with more controls visible; Tactile sans weakens editorial signature. |
| Hub | 4/3/3/3 | 4/3/3/3 | 3/4/3/4 | All retain dominant model card and double bottom chrome; compact sans slightly improves list exposure. |
| Orbit | 3/2/3/2 | 3/3/3/3 | 2/3/3/3 | All show the wrong browsing task; Spatial gives softer geometry, not a real contextual router. |
| Folio | 5/3/3/3 | 4/4/4/4 | 3/4/4/4 | Serif sustains reading identity; compact directions show more collection items, generic accent panel still competes. |
| Lens | 3/3/3/3 | 3/3/3/3 | 4/4/3/4 | Sans heading and smaller radius feel more instrumental; all still have redundant generic dock. |

Owner explicitly approved: Hub editorial funcional; Orbit Spatial contextual — Link Sheet; Folio editorial imersivo; Lens tátil instrumental; identity combines the three dimensions by role. Owner feedback: "Também acho que ainda está muito material you ou material design". Approval is for experimental direction only, not final tokens, component library, stable release, Figma or real consumer migration. P0-03 study/selection gate met using the prior green SHA and completed rubric; P0-04/P0-05 refinements remain experimental. Reject visual mimicry through palette/shape-only customization. No change to shared palette or legacy default; do not remove M3's accessible behaviors merely to change its appearance.

### Refinement candidate: NOUS visual grammar

Private sample specimens (not duplicate public API): primary ink plate with compact content shape; flat list rows with typography/rhythm instead of repeated filled cards; selected text + rule + explicit check rather than segmented pills; Orbit modal Link Sheet reuses SpatialActionSheet, separate solid window, fixed confirmation, real selected/disabled semantics, no dispatch; Folio ruled editorial feature and progress; Lens neutral corner guides and concentric shutter with shared haptic. Native Compose focus/click/selection primitives retained. Candidate screen still opt-in via Composição por tarefa (P0), with previous baseline/direction matrix intact. 49 PNGs per theme/API (196 total expected); new route sheet and non-default selections validated in test code. Screenshot verification on exact new SHA still pending. Accessibility at large font/RTL, contrast and chrome-height measurements are further foundation gates; no new stable API before approved visual preview. Seven principles remain candidate family contract in P0-FOUNDATIONS-AUDIT.md. P0-04 will resolve roles/material/motion and state invariance, P0-05 will finalize the reusable grammar after visual evidence.


## Review of distinct grammar — build #133, SHA 7f8c99c

[Android validation](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48667427607): green build, unified signing verification for Catalog and sample, publication verified in job logs at [permanent experimental release](https://github.com/felipeolimadev/Design-System-NOUS/releases/tag/experiment-organic-spatial). [Device review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48667427661): both jobs green; 5 tests × 2 themes × 2 APIs = 20 successful executions. Downloaded original [API29](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48667427661/artifacts/16464849126) and [API35](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48667427661/artifacts/16466206680) archives; each contains 98 PNGs and empty capture-quality.json. Reviewed all 28 refined task captures (7 states × 2 themes × 2 APIs), not every unchanged baseline capture anew. 1080×2400, 420dpi, default scale; Orbit sheet body is 1080×1103 and not full-window inset evidence.

| Fixture | Verified visual result | Next refinement |
|---|---|---|
| Hub | Flat model rows, status text/dot, compact ink action; all three recent models visible. | Refine top chrome and bottom composer; give active model a stronger typographic/data identity without new cards. |
| Orbit | Contextual Link Sheet shows selected browser and full-screen request with check/rule; disabled initial action and successful synthetic result visible. | URL entry and very empty initial page are still form-like; design a compact link-focused entry and contextual transition. Keep browser capability caveat. |
| Folio | Restrained editorial feature, clay rule, progress, serif reading, typographic tabs. | Library dock/FAB and return pill still look generic; refine navigation and reading ergonomics; long-form example needed. |
| Lens | Concentric shutter and neutral corner guides distinguish instrument; persistent capture visible, technical values aligned. | Viewfinder is synthetic and theme-dependent, bottom gap large; improve neutral scene fixture, more immersive layout, distinct zoom detents and physical feedback validation. |

No obvious clipping in reviewed task states at default font scale. Material You resemblance reduced in primary actions, lists and choices, but shared floating circular toolbar, composer, library dock and generic field remain. The sheet body is a cropped capture; animation, backdrop and whole-device insets not visually verified. No claim of TalkBack, font200%, RTL, GPU optics or physical ergonomics validation. Static screenshots cannot verify touch/latency perception; primary 48dp and selected-state instrumentation passed. Recommendation: retain approved experimental direction; do not seek a duplicate owner decision. Next P0-04 role-resolved material/motion/geometry profile and state preservation tests, P0-05 consistent role-based chrome grammar. P0-03 remains complete as study and selection, no P0-04/P0-05/P0-16 completion asserted. No UI changes during this validation.


## P0-04 role policy candidate

Separate additive SpatialRoleProfile from the existing SpatialArtProfile ABI. Editorial navigation Frost with restrained 18dp radius, contextual Frost 20dp; Spatial Frost/Optical 28/24dp; Tactile solid Porcelain 12/16dp. Workspace navigation solid, Immersive always solid and smaller radii; Utility caps navigation radius and expansion duration. Content and transient surfaces remain solid; explicit material samples preserve original geometry. The existing optical host/contrast/quality fallback still controls actual glass availability. Timings feedback/transition/expansion: Editorial 120/220/320ms, Spatial 140/240/360ms, Tactile 100/180/300ms (Utility expansion cap 320ms). Reduced motion snaps. These are proposed constants with units documented; migrate to typed DTCG in P0-07, not final approved motion values. Existing split bar, dock, context capsule, morph menu and tactile switch consume the role policy; no new consumer API requirement. Unit tests cover all 12 direction/product pairs; sample instrumentation tests changing direction with Hub query, Orbit selected route, Folio reading and Lens ISO state. Existing capture matrix preserved. Real-time ADB videos supplement screenshots; no physical GPU/perceived latency claim. P0-04 remains DOING until exact CI and inspection.

## P0-04 — correção dos resultados do perfil host

Revisão #29 (SHA fbccbf954c0b3863d1f14edd357fe554b9346450) teve gravação host bem-sucedida em API29 e API35; os erros de encerramento pertenciam aos perfis guest baseline/lighter, não ao host. Artefatos originais e métricas detalhadas em docs/LIVING-MATERIALS.md. Host WebM VP9 1080×2400: API29 23,05 fps de gravação, P95 62 ms; API35 23,40 fps, P95 51 ms; zero gaps >100 ms em ambos. Não interpretar como FPS real de renderização. O PID guest foi corrigido; full review seguinte revalida os perfis. P0-04 permanece DOING.

### P0-04 — inspeção dos frames host da revisão #29

Além da cadência de gravação, o vídeo host foi decodificado e comparado a 180×400 RGB24: API29 218 frames, zero repetições adjacentes exatas, 21 mudanças materiais (2,231/s); API35 269 frames, zero repetições, 13 mudanças (1,135/s). A sequência tem três inputs e longos intervalos de repouso; não é medida de FPS de animação nem fluidez. A próxima comparação completa, com PID guest corrigido, deve analisar os três perfis. P0-04 continua DOING.
