# Organic Spatial — baseline and review log

P0-01 initial audit, 2026-12-10. Baseline sample code 16178e346e577046a1646e6e5f6544d1fe9b1c65; APK #68.1; TODO bab3a26. No visual approval inferred.

| API | Area | Existing / gap |
|---|---|---|
| OrganicSpatialTheme / SpatialDirection | SpatialFoundation.kt | Direction previously selected only through local; no substantive differentiation |
| SpatialGeometry / SpatialSurface | SpatialFoundation.kt | Six material names, mostly simple shapes/colors; opaque/optical policy exists |
| SpatialSplitBar / SpatialDock / SpatialContextCapsule | SpatialNavigation.kt | Interactive baseline, dark toolbar contrast and overflow/adaptive behavior need review |
| SpatialMorphMenu | SpatialNavigation.kt | animateContentSize baseline, no shared geometry engine |
| SpatialComposer / PrecisionDial / PrecisionSlider | SpatialControls.kt | Interactive baseline, detailed semantics and gesture math pending |
| SpatialScaffold / DetentSheet / EditorialGrid | SpatialPatterns.kt | Overlay padding, basic modal and adaptive layout; insets/focus/large font review needed |
| Spatial Sample | spatial-sample/MainActivity.kt | Five demos, local synthetic data, not actual consumer apps |
| Visual review | SpatialJourneyTest / spatial-review.sh / spatial-review.py | 15 named captures per theme, not approved goldens |

## Evidence
- [Initial review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48615540910): both jobs succeeded but API35 launcher ANR contaminated images, API29 dark looked light, Lens capture mislabeled previous Folio screen. Rejected for visual approval.
- [Second review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48617290287): API35 passed with distinct themes and no ANR overlay. Observed dark toolbar very low contrast, white system-bar bands, Lens image still displayed Folio reader. API29 failed explicit night-mode assertion. [Android validation](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48617290263) failed downloading dependencies due Maven Central HTTP 429 (not a Kotlin compiler diagnostic).
- Iteration: choose theme through sample preference and assert actual palette tag; capture actual Compose window for non-dialog fixtures, retain full-device capture for preference sheet. Fix explicit dark foreground, canvas behind insets and system icon appearance. Add experimental art-profile differences in headline, radius, spacing and elevation for all directions, with unit tests.
- Pending: validate new exact SHA on emulator; compare three directions in equivalent content; audit four real consumer flows; user visual review; move validated profile values into DTCG generation. Keep all P0 tasks open until full acceptance evidence is available. No default/main changes.

## Review 03 — 756ddee
- [Android validation](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48618954042) passed; [emulator review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48618954300) passed API29 and API35, 60 PNGs total, 2 tests per theme per API. Inspected both themes on both APIs through private log previews. Theme and screen identity correct in the five main screenshots; no launcher ANR overlay visible. Not owner-approved goldens.
- Art profile changes are visible in Lens headline and rounded surfaces. Editorial rhythm coherent; visual depth and tactile finish remain too flat. Hub/Orbit composer takes substantial viewport area; Lens dial below fold; these require separate layout/interaction work (P2/P4). No claim of full P0 acceptance.
- P1 initial candidate: pure solid finish resolver, flat Paper, differentiated Porcelain/Graphite/Mineral and opaque optical alternatives, light/dark endpoints with contrast checks, semantic shadow elevation. No changes to actual optical renderer. Add material/detail preview sheets to review. Verify candidate CI and real screenshots before approving. Token migration, optical safety and physical GPU benchmark remain pending.

## Review 04 — 35ddad0 (build #98)
- [Build and lint](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48621293333) and [emulator review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48621293456) passed; 60 screenshots, 8 instrumentation test executions total. Material finish contrast tests passed; no real-device GPU evidence. Inspected API35 light/dark main and detail sheets. Paper is clean, Porcelain subtly raised, Mineral has restrained gradient, Graphite is distinct in light mode; Frost/Optical remain too similar and variable-backdrop contrast needs dedicated evaluation. No user visual approval.
- P2/P4 candidate: additive SpatialCompactComposer (single-line input + overflow + submit, fallback to stacked composer at narrow/large-text widths), use in Hub/Orbit sample; menu collapsed surface wraps visible trigger and expanded panel shares leading origin with radius/size animation; no claim of full morph engine. Lens sample moves primary capture beside ISO entry, opens fine-adjustment sheet; zoom changes synthetic viewfinder only. Retain original APIs and no changes to actual apps. Instrumentation exercises composer input/submit and ISO adjustment/capture; compare exact screenshots and verify compile/test before acceptance.
- Pending: contrast on optical backgrounds, true shared geometry/interruptible transitions, adaptive/focus tests, material/animation benchmarks, three-direction comparable fixtures, owner review. None of the full TODO tasks is marked done on the basis of this candidate.
