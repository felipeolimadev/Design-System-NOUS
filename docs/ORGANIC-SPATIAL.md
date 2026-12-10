# Organic Spatial — experimental direction

This branch is isolated from main. No default changes, no Maven publication, no consumer changes. Owner approved exploration, not final release.

Design DNA: Editorial (Source Serif 4 and Manrope, mono technical data); neo-skeuomorphic precision (physical controls, restrained relief); spatial depth (content-first, detached navigation, contextual and transient layers). Keep current paper/olive/clay and dark ink palette until comparative review. Three directions Editorial/Spatial/Tactile are experiments; profile tuning is still pending. Avoid glass on body content, use solid separate-window sheets, API29 fallback, no unknown backdrop optical sampling. Touch targets at least 48dp, localized semantics, no gesture-only mandatory actions.

Implemented first slice: OrganicSpatialTheme, SpatialSurface, SpatialEditorialHeader, SpatialMetadata, SpatialSplitBar, SpatialDock, SpatialMorphMenu, SpatialContextCapsule, SpatialComposer, SpatialPrecisionDial, SpatialPrecisionSlider, SpatialScaffold, SpatialDetentSheet, SpatialEditorialGrid. Extend legacy components rather than fork all inputs. Caller owns state and app logic. No Haze types in public signatures.

Product mockups: Hub workspace/dashboard; Orbit content-first browser with bottom address composer; Folio library/reading; Lens viewfinder and technical controls. No new product features implied by mockup.

Review gates: compare light/dark, 3 material balances, narrow/expanded, RTL, 200% text, keyboard and back behavior, TalkBack, contrast on changing backgrounds, reduced motion/transparency, hardware performance, approved screenshot goldens. Motion morphing is initially animateContentSize, not shared-element geometry; further merge/separate/dock transitions and advanced panel families remain planned. Do not claim complete based on a prototype. Only after visual approval and CI/device evidence: integrate progressively, preserve remote Maven package and API29.

Further component backlog: adaptive sidebar, anchored popover, stacked sheets, option wheel/jog wheel, physical switch, selection toolbar anchored to actual text, filter capsule, masonry, media canvas, editorial reading surface, inline undo/status animation, custom icon family, accessibility system policy, benchmarks. Existing components can be used for basic behavior but require distinct review. 

## Master execution backlog

See [ORGANIC-SPATIAL-TODO.md](ORGANIC-SPATIAL-TODO.md) for the detailed Portuguese task plan, acceptance gates, dependency map, linked Figma concepts and original visual diagrams. The private sample prerelease #68.1 is an authorized experimental delivery only, not approval to merge or publish Maven/stable artifacts.
