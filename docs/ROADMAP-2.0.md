# NOUS 2.0 implementation roadmap

Owner requested the full audit roadmap. Preserve existing public API and Maven coordinates. Visual concepts are not yet device-validated; obtain approval of actual previews before changing default appearance.

| Phase | Deliverables | Acceptance gate |
|---|---|---|
| P0 | Publication provenance, remote-only consumers, SDK compatibility, independent Maven smoke build | Successful CI and authenticated artifact resolution |
| P1 | Primitive/semantic/component DTCG tokens, full color roles, typography and licensed fonts, icon grammar, product profiles | Contrast tests, light/dark previews, owner approval |
| P2 | Optical material policy, Frost/Clear/Dense/Paper/Ink profiles, contrast scrims, quality tiers, opaque fallback | Real API 33+ screenshots and frame pacing; API 31–32 fallback |
| P3 | Adaptive scaffold and navigation, stable action IDs, overflow, floating top bar/action group/split toolbar, segmented control, contextual toolbar, collapsing header, command palette | Insets, RTL, keyboard, 200% font scale and narrow/expanded layouts |
| P4 | Settings rows, radio/select/chips/stepper/range/password/search, skeleton/error/status/banner/list/media/expandable cards, bottom actions, tooltip, permission rationale | State, semantics and screenshot coverage |
| P5 | Semantic motion and haptics, system accessibility settings, NOUS Studio labs and product gallery | Reduced motion/transparency and real device verification |
| P6 | NOUS Guard, lint, nous-check, API compatibility, screenshot regression, macrobenchmarks, dependency verification | CI rejects deterministic violations; heuristics remain advisory |
| P7 | Incremental modularization with existing artifact facade, API 29 feasibility, consumer migration for Folio/Orbit/Lens/NOUS | All consumer builds use verified remote artifacts; no unauthorized minSdk change |

Do not label a phase complete merely because it is documented. Keep domain-specific UI in consumers. Avoid breaking public signatures; use additive APIs and migration notes. Do not publish unapproved default visual changes. Record exact test evidence and blockers. No local composite dependencies in consumers.
