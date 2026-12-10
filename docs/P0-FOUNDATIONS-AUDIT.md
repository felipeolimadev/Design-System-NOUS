# P0 — Audit and controlled art-direction study

Status: experimental, not owner-approved. Scope: read-only audit of consumer main commits as of 2026-12-10; no consumer changes. Sample content is synthetic, not a screenshot of actual consumer apps. Earlier approved palette remains the control.

## P0-01 — Baseline inventory

Baseline sample [16178e3](https://github.com/felipeolimadev/Design-System-NOUS/tree/16178e346e577046a1646e6e5f6544d1fe9b1c65), [sample prerelease #68.1](https://github.com/felipeolimadev/Design-System-NOUS/releases/tag/spatial-sample-ci-68-1), initial [emulator review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48615540910) rejected (theme and launcher problems), latest validated [#104](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48635658668), [device review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48635658770). Original PNGs and device.txt in artifacts 16451701110 (API29), 16451980727 (API35); resolution, density, SDK, font scale recorded by harness. See [review log](organic-spatial-baseline.md) for exact SHAs and failures. No approved goldens.

| API / source (under designsystem spatial unless noted) | Fixture | Verified coverage at #104 | Remaining |
|---|---|---|---|
| OrganicSpatialTheme, SpatialArtPolicy / SpatialFoundation.kt | all five | two themes, product defaults | same product all directions, large text |
| SpatialGeometry, SpatialSurface / SpatialFoundation.kt + SpatialMaterialPolicy.kt | gallery material lab, product modules | solid/optical/reduced, contrast model | measured device pixels, generated tokens |
| SpatialScaffold, SpatialActionSheet, SpatialDetentSheet / SpatialPatterns.kt | all demos, settings, ISO | insets, stationary footer, API29/35 | keyboard, RTL, landscape, large text |
| SpatialEditorialHeader, SpatialMetadata, SpatialEditorialGrid / foundation/patterns | product headings, metadata, gallery | heading and static modules | typography specimen, adaptive widths |
| SpatialSplitBar, SpatialDock, SpatialContextCapsule / SpatialNavigation.kt | all demos | selection and context actions | animated capture, large font, overflow |
| SpatialMorphMenu / SpatialNavigation.kt | gallery | create and choose | full shared geometry |
| SpatialComposer, SpatialCompactComposer / SpatialControls.kt | gallery, Hub, Orbit | text input and submit | large text, IME and narrow widths |
| SpatialPrecisionDial, SpatialPrecisionSlider / SpatialControls.kt | gallery, Lens, settings | step and endpoint unit tests, ISO110 | drag and accessibility range tests |
| SpatialTactileSwitch / SpatialTactileSwitch.kt | preferences/gallery | toggle semantics | disabled, RTL, large font |
| NousSymbols / iconography | shared navigation and sample tools | rendered default icons | size/specimen, selected states |

## P0-02 — Consumer audit

### Hub — Workspace, editorial + functional
- [Pinned main](https://github.com/felipeolimadev/nous-android/tree/3bea7e439208314e88556935716ffa78e578a7b1); [README](https://github.com/felipeolimadev/nous-android/blob/3bea7e439208314e88556935716ffa78e578a7b1/README.md), [Navigation.kt](https://github.com/felipeolimadev/nous-android/blob/3bea7e439208314e88556935716ffa78e578a7b1/app/src/main/kotlin/com/nous/hub/Navigation.kt#L75-L343), [ModelHubScreen.kt](https://github.com/felipeolimadev/nous-android/blob/3bea7e439208314e88556935716ffa78e578a7b1/app/src/main/kotlin/com/nous/hub/ui/screens/modelhub/ModelHubScreen.kt#L104-L230).
- Routes: Hub, Services, Search, Settings; model hub, active model/chat, catalog details/downloads/installed library. Main navigation hosts modal/toast. Model hub checks query, loading, empty results, installed models, downloads; engine selection and download state are functional rather than decorative.
- Primary: find/activate/open model, resume a task; contextual: download status and model metadata; rare: engine selection, file manifest, delete/validate packages. Current model hub is not equivalent to the sample's simplified Qwen card. README describes local accent and dark-only original prototype, so no assumption of actual light mode parity.
- Shared: search/composer, lists, status, progress, confirmation, metadata and navigation. Product-owned: inference capability, engine choice, repository/network, package validation, downloads and chat. Priority A: do not hide compatibility, progress, errors or confirmation behind ornamental cards. Priority B: align bespoke accent/typography only in a later approved migration.

### Orbit — Utility, spatial + compact
- [Pinned main](https://github.com/felipeolimadev/Orbit-by-NOUS/tree/a0108b413498b7e5276ded31a40aa080850f8264); [MainActivity.kt](https://github.com/felipeolimadev/Orbit-by-NOUS/blob/a0108b413498b7e5276ded31a40aa080850f8264/app/src/main/java/com/nous/customtabs/MainActivity.kt#L46-L87), [SitePreferences.kt](https://github.com/felipeolimadev/Orbit-by-NOUS/blob/a0108b413498b7e5276ded31a40aa080850f8264/app/src/main/java/com/nous/customtabs/ui/components/SitePreferences.kt#L47-L194), [README](https://github.com/felipeolimadev/Orbit-by-NOUS/blob/a0108b413498b7e5276ded31a40aa080850f8264/README.md).
- Routes Home / My sites / Settings; preferences loading/error/retry; site creation/edit/delete, priority, validation, duplicate/conflict selection, unavailable native app. Primary: route a link correctly; contextual: copy/share/clean/QR/send to Folio; rare: diagnostics, backup, browser configuration.
- Custom Tabs are owned by the browser: no internal browser engine or guarantee of custom dock behavior. Sample article is synthetic and must not suggest Orbit renders websites itself. Priority A: compact decision sheet, visible destination and compatibility; avoid adding decorative browser history. Shared lists/sheets/status/controls; app-owned URI parsing, routing, system role, intents and browser capabilities. Priority B: consistent per-browser diagnostics and settings density.

### Folio — Editorial reading
- [Pinned main](https://github.com/felipeolimadev/Folio-by-NOUS/tree/1592907747865296bc430381174828d771eb94ec); [MainActivity.kt](https://github.com/felipeolimadev/Folio-by-NOUS/blob/1592907747865296bc430381174828d771eb94ec/app/src/main/java/com/felipeserver/nous_readitlater/MainActivity.kt#L1491-L2144), [reader toolbar/typography](https://github.com/felipeolimadev/Folio-by-NOUS/blob/1592907747865296bc430381174828d771eb94ec/app/src/main/java/com/felipeserver/nous_readitlater/MainActivity.kt#L2145-L2529), [MarkdownArticle.kt](https://github.com/felipeolimadev/Folio-by-NOUS/blob/1592907747865296bc430381174828d771eb94ec/app/src/main/java/com/felipeserver/nous_readitlater/MarkdownArticle.kt#L179).
- Routes library, archive, search, article, settings; capture status, empty lists/results, reader settings, floating overlay and progress. Primary: capture/read/resume; contextual: type size, line spacing, renderer, archive/share; rare: sync account, reprocess, delete. Local-first; offline content remains available with image cache limitations.
- Priority A: preserve real article text and reading position; solid reading canvas, no decorative glass on paragraphs; dock must not cover text. Priority B: unify app-local glass containers/search/toolbar where shared patterns suffice. Shared reader typography specimen, contextual controls, list/empty/feedback; app-owned Markdown, capture/storage/sync/reader position.

### Lens — Immersive instrument, tactile
- [Pinned main](https://github.com/felipeolimadev/Lens-by-NOUS/tree/f98fffd7e1bf0fb7cd730d588483fbf09dbf6c7b); [DESIGN.md](https://github.com/felipeolimadev/Lens-by-NOUS/blob/f98fffd7e1bf0fb7cd730d588483fbf09dbf6c7b/DESIGN.md), [NousNavDisplay.kt](https://github.com/felipeolimadev/Lens-by-NOUS/blob/f98fffd7e1bf0fb7cd730d588483fbf09dbf6c7b/app/src/main/kotlin/com/nous/camera/navigation/NousNavDisplay.kt), [CameraUiState.kt](https://github.com/felipeolimadev/Lens-by-NOUS/blob/f98fffd7e1bf0fb7cd730d588483fbf09dbf6c7b/app/src/main/kotlin/com/nous/camera/feature/camera/CameraUiState.kt), [CameraScreen.kt](https://github.com/felipeolimadev/Lens-by-NOUS/blob/f98fffd7e1bf0fb7cd730d588483fbf09dbf6c7b/app/src/main/kotlin/com/nous/camera/feature/camera/CameraScreen.kt#L644-L1429).
- Routes camera, roll, reveal, settings, photo-test routes; rail at >=600dp outside immersive reveal/test routes. Actual camera states initializing, permission priming/denied, ready, capturing, hardware error; exposure bias, flash, focus, lens switch. Primary capture/reveal/save, contextual exposure and scene hint, rare calibration/import/testing. Sample ISO dial is illustrative: actual pinned camera state exposes exposure bias, not a verified manual ISO feature.
- Priority A: protect scene from color cast and occlusion, capture in thumb zone, preserve permission/error recovery, avoid generic dock occupying preview. Priority B: reconcile Carbon/Baryta/amber and existing local fonts with approved NOUS family; no palette replacement in consumers. Shared instrument controls, labels, sheets, navigation/error; app-owned CameraX, pipeline, raw frames, EXIF, photo processing, permissions.
- Current main audited only; parallel experimental photography branch not treated as shipped.

## P0-03 — controlled comparison protocol

Use the SAME five sample fixtures (gallery, Hub, Orbit, Folio, Lens) and underlying data, one emulator width per API, identical theme, no changed query, no contextual selection, no reduced transparency/motion preference changes. Set direction through actual settings and assert the direction tag; keep navigation and content stable. Capture Editorial, Spatial and Tactile in each fixture, in light and dark. 30 additional captures per API (15 per theme), plus existing 30 interaction captures. Existing emulator animations disabled; visual speed is perceived hierarchy only, not measured performance. First compare current composite profiles; subsequent isolated studies change material, then geometry, typography, density independently. Do not call the current composite comparison isolated.

Score each candidate 1–5 with explicit screenshot references: family recognition (without logo), hierarchy/clarity, visual calm, content space, reach and contrast; perceived speed separate from actual latency. Reject clipping and illegible controls regardless of score. Owner chooses combination per product and approves palette/typography later. Do not score before obtaining captures.

## P0-05 — candidate family contract

| Principle | Shared signature | Avoid |
|---|---|---|
| Calm Technology | restrained paper/ink palette, visible state, quiet accents | constant animation, decorative badges |
| Content First | reading/photo/model or destination occupies primary space | full-height chrome, repeated cards |
| Intentional Depth | solid content, glass only when it explains overlay | glass on every module or competing shadows |
| Physical Intuition | tactile controls, clear on/off marks, consistent minimum targets | ornamental gauges with no behavior |
| Contextual Simplicity | persistent primary action, disclose uncommon actions | burying capture, route, save or retry |
| Visual Continuity | consistent family glyphs, role-based shapes, stable anchor | abrupt layout resets and unrelated typography |
| Family Identity | editorial headings, calm olive selection, calibrated metadata, restrained clay accents | force identical composition on camera, reader and router |

Product latitude: Hub information density and model hierarchy; Orbit short decisions and OS/browser boundary; Folio editorial long-form; Lens neutral photographic scene and technical controls. These are candidate rules, not an approved final brand. Review screenshots across all four before closing P0-05.

## Gate

P0-01 inventory and P0-02 source audit have documented evidence. P0-03 remains open until screenshots are reviewed (including controlled-variable follow-ups); P0-04 needs full profile/token and motion/material mapping; P0-05 requires four-product evaluation. No owner approval inferred. Remaining P0 tasks tracked in master TODO. 

## Review #106 — evidence and token extraction

- [Build #106](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48641185896) passed, experimental prerelease publication step succeeded. [Emulator review](https://github.com/felipeolimadev/Design-System-NOUS/actions/runs/48641185865): API29 all 60 captures and six tests; API35 52 captures, directionStudies passed in both themes but modal full-screen guard rejected Android-owned active window in productJourneys and interactiveComponents. All 60 direction study captures across both APIs exist according to test execution and manifest sanity checks. This is not proof of a crash or ANR; exact Android window cause was not recorded.
- Replace modal full-device capture with a tagged application-owned Compose sheet body/footer capture; keep footer visibility/48dp checks, ANR/crash gates, and record focused-window diagnostics. Label modal images as cropped evidence, not full-system-inset proof; a separate physical/full-device inset review remains required.
- Extract existing direction profile numbers without changing values into primitive -> semantic -> component spatialCandidate aliases, generate internal integer constants (sp for display/line, dp for radius/gap/elevation at Kotlin use sites, 0/1 technical-heading flag). Preserve all prior token outputs and public APIs. Validate type mismatches/cycles/number types. P0-07 remains open for final approved semantic roles/material/motion/density and Figma mapping. No owner approval inferred.
- Owner requested no inline images in chat. Keep evidence in GitHub artifacts and report results textually.

## P0-03 research and controlled factors

See [P0 art-direction research](P0-ART-DIRECTION-RESEARCH.md) for external research, review of #106 originals, role-based family proposal and factor experiment. The current matrix changes several properties together; it does not establish causality. New lab is sample-only and is awaiting exact CI/device evidence.
