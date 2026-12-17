# Inventário de APIs do NOUS Design System

## Snapshot semântico atual — 17/12/2026

- Repositório/branch: `felipeolimadev/Design-System-NOUS:main`.
- HEAD auditado: `8a99ae64144d3dbbc9bed55f56d1f41c2377aaa1`.
- Versão de código: `0.1.0-artefact.51`; a última versão publicada documentada no README continua `.50` até verificação de pacote/release.
- `:designsystem`: 69 arquivos Kotlin de produção (aprox. 13,4 mil linhas) no snapshot.
- O inventário semântico completo por API, estado, problema e mudança está em [`COMPONENT-INVENTORY.md`](COMPONENT-INVENTORY.md).
- A arquitetura normativa e o contrato de perfil/variantes estão em [`ADAPTIVE-DESIGN-SYSTEM.md`](ADAPTIVE-DESIGN-SYSTEM.md).

### Famílias de API no source atual

1. Theme/foundation: `NousTheme`, `ClearTheme`, `PdfcraftTheme`, `NousThemeConfig`, providers de cor, tipografia, shape, spacing, selection, slider, feedback, ink e material.
2. Buttons/actions/chips: `GlassPill`, `GlassTextAction`, `GlassCircle`, `HeaderGlassButton`, `GlassBackButton`, `BarGlyphButton`, `GlassChip` e wrappers de toolbar/editor/sheet.
3. Inputs/selection: `GlassTextField`, `SearchBar`, `GlassToggle`, `GlassSlider`, `GlassRadio`, `GlassTick`, `GlassTabs`, `FeltSlider`, `StraightenDial`.
4. Surfaces/cards/content: `GlassCard`, `GlassPanel`, `GlassListPanel`, `WashPanel`, `CollectionCard`, `StackCard`, `ListCard`, `NoteCard`, `VoiceCard`, `Waveform`, `Paper/Papers`, `EmptyHero`.
5. Rows/settings: `GlassRow`, `SheetRow`, `SettingRow`, `ToggleRow`, `SettingsSection`, `SettingsChoice`, `SettingsPanel`, `AppearancePicker`, `ThemePicker`, `WallpaperPicker`, `ScreenHeader`.
6. Navigation/bars: `GlassTopBar`, `GlassBars`, `QuickToolbar`, `DockItem`, `LabeledDockItem`, `SubToolbar`, `ToolTab`, `CreateDock`.
7. Overlays: `GlassDialog`, `GlassSheet`, `GlassMenu`, `GlassOverlay`, `GlassOverlayLayer`, `GlassStage`, `GlassHost`, `GlassToast` e helpers.
8. Feedback/motion: `GlassLoader`, `NousTransientFeedback`, `NousActivityBeam`, `NousDistortionWave`, `NousReferenceWave`, `MorphButton`, press/morph helpers e haptics.
9. Material/performance: `GlassStyle`, `NousMaterial`, `OverlayMaterial`, `GlassPerformanceHost`, `GlassDeadlinePerformanceHost`, `AdaptiveInk`, `GlassLayer` e APIs do módulo `:backdrop`.
10. Iconography/adaptive/illustration: `LucideIcons`/`AppIcons`, `Adaptive.kt`, `Mascot` e assets de papel.
11. Compatibility: wrappers `Pdf*`/`Clear*` e APIs históricas; não expandir domínio PDF na fundação genérica.

### Limite deste inventário

Esta lista é semântica e orientada a source; não substitui um dump binário JVM. Não inferir compatibilidade apenas pelo nome de função. Antes de publicar, gerar o inventário ABI atual, comparar com a baseline anterior e atualizar a referência `.14` somente com evidência. Preservar assinaturas e wrappers até plano de migração aprovado.

---

## Snapshot histórico de API — versão 0.1.0-artefact.14

O conteúdo abaixo é preservado como referência histórica da baseline `.14`; não descreve integralmente a API atual `.51`.

### Inventário preliminar de API (.14)

Baseline 0c1c64aaa3ea272dc7844fbed27d1c4a936147cc. Extração lexical de declarações Kotlin de nível superior, não inventário semântico/ABI; pode omitir assinaturas multilinha, membros, extensões e declarações com modifiers adicionais. Não representa maturidade.

## designsystem

- `designsystem/src/main/java/com/nous/designsystem/performance/FrameReport.kt`: FrameReport
- `designsystem/src/main/java/com/nous/designsystem/performance/PerformanceLab.kt`: PerformanceLab
- `designsystem/src/main/java/com/nous/designsystem/ui/Adaptive.kt`: ReadableWidth, Modifier.screenColumn, largeScreen, Modifier.largeScreenColumn, deskColumns
- `designsystem/src/main/java/com/nous/designsystem/ui/AppIcons.kt`: LucideIcons, HighlighterGlyph
- `designsystem/src/main/java/com/nous/designsystem/ui/Components.kt`: PdfMotion, iconAccent, BarIcon, BarDivider, LocalSheetVisible, Last, LocalSheetDismiss, PdfSheet, sectionFill, SheetSection, SheetRow, SheetCircleButton, SheetHeader, SheetBackHeader, SheetTitle, SheetDivider, GroupDivider, BoxScope.HintToast, PdfSwitch, Modifier.safeTopPadding, PdfDialog, PdfField, WordWrapLabel
- `designsystem/src/main/java/com/nous/designsystem/ui/Icons.kt`: lucide
- `designsystem/src/main/java/com/nous/designsystem/ui/NousTheme.kt`: NousTheme
- `designsystem/src/main/java/com/nous/designsystem/ui/Theme.kt`: Inter, PdfColors, LocalPdfColors, pdfColors, ThemeChoice, pdfColorsFrom, PdfcraftTheme
- `designsystem/src/main/java/com/nous/designsystem/ui/desk/ScreenPrimitives.kt`: DockClearance, ScreenHeader, EmptyHero, Paper
- `designsystem/src/main/java/com/nous/designsystem/ui/desk/SettingsPrimitives.kt`: SettingsSection, SettingsChoice, SettingsPanel, AppearancePicker, ThemePicker, androidx.compose.ui.graphics.drawscope.DrawScope.drawThemeDesk, SettingIcon, Modifier.rowDivider, SettingRow, ToggleRow, WallpaperPicker
- `designsystem/src/main/java/com/nous/designsystem/ui/editor/EditorPrimitives.kt`: FeltSlider, StraightenDial, ToolTab, Chip, RowScope.RoundTool
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/AdaptiveGlass.kt`: BackdropTurns, GlassLuminance, BackdropStats, backdropStats, rememberGlassLuminance, LocalMenuInk, adaptiveInk, signed, BackdropEffectScope.adaptiveGlassEffects, GlassStyle.adaptiveBase, adaptiveWash, BackdropEffectScope.pageLift, pageLiftAmount, lightEdge, menuMaxHeight, adaptiveEdge, androidx.compose.ui.graphics.drawscope.DrawScope.drawGlassEdge, DrawScope.evenOutBands
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/AdaptiveInk.kt`: ScreenInkSampler, InkFrame, LocalScreenInk, ProvideScreenInk, SurroundLuminance, rememberSurroundLuminance, InkProbe, InkOnLight, rememberAdaptiveInk, Context.findActivity, rememberGlassInk
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Backdrops.kt`: LocalBackdrop, GlassLayer, AuroraMood, AuroraMoods, OffsetPairConverter, Aurora, GlassOverlayHost, OverlayEntry, OverlayPresence, LocalOverlayPresence, LocalGlassOverlayHost, GlassOverlayLayer, GlassOverlay, rememberOverlayAppear, GlassStage
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Buttons.kt`: LocalGlassInk, Modifier.glassControl, rememberBeat, Modifier.typingLayer, Modifier.glassBar, GlassPill, GlassChip, ChromeCapsule, MinTouch, HeaderButtonSize, HeaderGlassButton, BackArrow, GlassBackButton, BarGlyphButton, GlassCircle
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Controls.kt`: Modifier.thumb, GlassToggle, GlassSlider
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/GlassComponentAppearance.kt`: GlassComponentAppearance, LocalGlassComponentAppearance
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/GlassPerformance.kt`: GlassPerformanceProfile, GlassRenderTier, GlassFrameBudget, resolveGlassTier, GlassStyle.forRenderTier, GlassPerformanceState, LocalGlassPerformance, performanceStyle, Modifier.glassPerformanceThrottle, GlassPerformanceMotion, GlassPerformanceHost
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Haptics.kt`: Feel, Haptics, LocalHaptics, ThrottledHaptics, ProvideGlassHaptics, rememberFeel
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/LiquidMorph.kt`: LiquidMorphSurface, RectClip, signedLum, com.kyant.backdrop.BackdropEffectScope.morphEffects
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Loader.kt`: GlassLoader
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/MorphButton.kt`: MorphMenuRadius, MorphButton, MorphButtonSurface, isMorphAnchor, MorphAnchors, RectMorphSurface, MorphMenuRow, morphHeight
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Motion.kt`: MotionStyle, EaseCurve, MotionSettings, Fluid, GlassMotion
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/OverlayMaterial.kt`: OverlayMaterial, LocalOverlayMaterial, OverlayMaterial.style
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Overlays.kt`: BoxScope.Scrim, GlassDialog, GlassSheet, SheetEnter, SheetExit, GlassRow, GlassMenuItem, MenuTrail, MenuLightWash, MenuDarkWash, MenuCard, MenuSectionLabel, RowScope.MenuRowFace, MenuRows, windowResized, GlassMenu, GlassMenuLayout, GlassMenuLayoutContent, GlassTextField, GlassToast
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Pages.kt`: AuroraScreen, GlassTextAction, GlassRadio, GlassTick
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Press.kt`: PointerInputScope.inspectDragGestures, AwaitPointerEventScope.drag, AwaitPointerEventScope.awaitDragOrUp, InteractiveHighlight, GraphicsLayerScope.liquidPressTransform, JellyPress, rememberJellyPress, LiquidStretchState, rememberLiquidStretchState, Modifier.liquidStretch, DampedDragAnimation
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Shapes.kt`: Capsule, RoundedRectangle, Squircle
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Style.kt`: GlassContour, GlassStyle, Wallpaper, GlassSettings, BackdropEffectScope.glassEffects, Color.glassTint, glassHighlight
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Surfaces.kt`: solidGlass, Modifier.cleanFloatingSurface, Modifier.glass, glassDim, GlassListPanel, GlassCard, GlassHost, Modifier.wash, Modifier.flatWash, washPanel, WashPanel, GlassPanel, Modifier.pressable, Modifier.focusRing, GlassIcon, Modifier.scrollEdgeFade, Modifier.fadingVerticalScroll
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/SystemAccessibility.kt`: SystemAccessibility
- `designsystem/src/main/java/com/nous/designsystem/ui/glass/Tabs.kt`: SelectedPill, GlassTab, GlassTabs, Modifier.tabLabelReveal
- `designsystem/src/main/java/com/nous/designsystem/ui/home/CardPrimitives.kt`: CardShape, Modifier.cardPaint, Modifier.riseIn, shortDate, WordFitText, voiceBars, Waveform, CollectionCard, Papers, Paper, StackCard, PhotoChip, FourDots, PlusGlyph, tickPath, ChecklistItem, ChecklistCardData, ListCard, CheckPill, NoteCard, VoiceCard, VoiceTone, Modifier.voicePaint, PlayMark
- `designsystem/src/main/java/com/nous/designsystem/ui/home/CreateDock.kt`: DockInk, FanSwingRoom, CreateAction, BoxScope.CreateDock, PlusButton, FanChip, LiveWave
- `designsystem/src/main/java/com/nous/designsystem/ui/mascot/Mascot.kt`: MascotMood, LocalMascotHop, SPARKLE, SPARKLE_COOL, SWEAT, Mascot, moodLabel, DrawScope.drawAccent, DrawScope.drawSparkle
- `designsystem/src/main/java/com/nous/designsystem/ui/mascot/MascotFace.kt`: Face, faceFor, mix, lerpFace, inkFor, BLUSH, TONGUE, TEAR, c01, DrawScope.drawFace, DrawScope.drawEye, darkGloss, DrawScope.drawArcEye, DrawScope.drawMouth
- `designsystem/src/main/java/com/nous/designsystem/ui/mascot/MascotShapes.kt`: BotShape, BOT_SHAPES, BOT_TYPES
- `designsystem/src/main/java/com/nous/designsystem/ui/theme/ClearTheme.kt`: Candy, CardTone, Tone, ClearColors, InkLight, InkDark, LightTones, DarkTones, LightClear, DarkClear, LocalClearColors, clear, AppFont, Faced, faced, jakarta, outfit, Outfit, Jakarta, Doto, Serif, fraunces, editorialFraunces, FrauncesText, FrauncesDisplay, bricolage, Trim, display, ClearType, TextStyle.glowing, savedCleanAppearance, ClearTheme
- `designsystem/src/main/java/com/nous/designsystem/ui/viewer/ToolbarPrimitives.kt`: TopBarHeight, BottomBarHeight, QuickHandleHeight, QuickBarHeight, GlassBars, UndoMenuButton, SearchBar, StepButton, LabeledDockItem, Modifier.androidxRotate, DockItem, LocalToolbarLabels, Modifier.barTopLine, SubToolbar, LocalSubToolbarScroll, Modifier.slideToWhenChosen, SubTool, SubTextField, SubDot, SubProperty, SubButton, SubFace, SubDivider, ColorDot, GlassTopBar, ToolbarAction, dockSlots, QuickToolbar

## backdrop

- `backdrop/src/main/java/com/kyant/backdrop/Backdrop.kt`: Backdrop, mixPositionKeys
- `backdrop/src/main/java/com/kyant/backdrop/BackdropEffectScope.kt`: BackdropEffectScope, BackdropEffectScopeImpl, BackdropEffectScope.cachedEffect
- `backdrop/src/main/java/com/kyant/backdrop/BackdropThrottle.kt`: Modifier.throttleBackdrops, ThrottleBackdropsElement, ThrottleBackdropsNode, Modifier.Node.findBackdropThrottle
- `backdrop/src/main/java/com/kyant/backdrop/DrawBackdropModifier.kt`: DefaultHighlight, DefaultShadow, DefaultOnDrawBackdrop, Modifier.drawPlainBackdrop, Modifier.drawBackdrop, DrawBackdropElement, DrawBackdropNode
- `backdrop/src/main/java/com/kyant/backdrop/FloatingLayer.kt`: Modifier.floatingLayer, FloatingLayerElement, FloatingLayerNode
- `backdrop/src/main/java/com/kyant/backdrop/GlassDiagnostics.kt`: GlassExperiments, GlassDiagnostics
- `backdrop/src/main/java/com/kyant/backdrop/InverseLayerScope.kt`: InverseLayerScope
- `backdrop/src/main/java/com/kyant/backdrop/LayerRecorder.kt`: DrawScope.recordLayer
- `backdrop/src/main/java/com/kyant/backdrop/Outline.kt`: Canvas.clipOutline
- `backdrop/src/main/java/com/kyant/backdrop/RuntimeShaderCache.kt`: RuntimeShaderCache, sharedRuntimeShaders, RuntimeShaderCacheImpl, GlassShaderWarmup
- `backdrop/src/main/java/com/kyant/backdrop/Shaders.kt`: RoundedRectRefractionWithDispersionShaderString
- `backdrop/src/main/java/com/kyant/backdrop/ShapeProvider.kt`: ShapeProvider
- `backdrop/src/main/java/com/kyant/backdrop/backdrops/Backdrop.kt`: rememberBackdrop, Backdrop
- `backdrop/src/main/java/com/kyant/backdrop/backdrops/CanvasBackdrop.kt`: rememberCanvasBackdrop, CanvasBackdrop
- `backdrop/src/main/java/com/kyant/backdrop/backdrops/CombinedBackdrop.kt`: rememberCombinedBackdrop, Combined2Backdrops, Combined3Backdrops, CombinedBackdrops
- `backdrop/src/main/java/com/kyant/backdrop/backdrops/EmptyBackdrop.kt`: emptyBackdrop, EmptyBackdrop
- `backdrop/src/main/java/com/kyant/backdrop/backdrops/LayerBackdrop.kt`: DefaultOnDraw, rememberLayerBackdrop, LayerBackdrop
- `backdrop/src/main/java/com/kyant/backdrop/backdrops/LayerBackdropModifier.kt`: Modifier.layerBackdrop, Modifier.recordedLayerBackdrop, LayerBackdropElement, LayerBackdropNode
- `backdrop/src/main/java/com/kyant/backdrop/effects/Blur.kt`: BlurKey, BackdropEffectScope.blur
- `backdrop/src/main/java/com/kyant/backdrop/effects/ColorFilter.kt`: BackdropEffectScope.colorFilter, BackdropEffectScope.opacity, BackdropEffectScope.colorControls, ColorControlsKey, BackdropEffectScope.vibrancy, VibrantColorFilter, BackdropEffectScope.exposureAdjustment, BackdropEffectScope.gammaAdjustment, colorControlsColorFilter
- `backdrop/src/main/java/com/kyant/backdrop/effects/Lens.kt`: BackdropEffectScope.lens, LensKey, BackdropEffectScope.cornerRadii, throwUnsupportedSDFException
- `backdrop/src/main/java/com/kyant/backdrop/effects/RenderEffect.kt`: BackdropEffectScope.effect, BackdropEffectScope.runtimeShaderEffect
- `backdrop/src/main/java/com/kyant/backdrop/highlight/Highlight.kt`: Highlight
- `backdrop/src/main/java/com/kyant/backdrop/highlight/HighlightModifier.kt`: HighlightElement, HighlightNode
- `backdrop/src/main/java/com/kyant/backdrop/highlight/HighlightStyle.kt`: HighlightStyle, DrawScope.getCornerRadii
- `backdrop/src/main/java/com/kyant/backdrop/shadow/InnerShadow.kt`: InnerShadow, lerp
- `backdrop/src/main/java/com/kyant/backdrop/shadow/InnerShadowModifier.kt`: InnerShadowElement, InnerShadowNode, ShadowMaskPaint
- `backdrop/src/main/java/com/kyant/backdrop/shadow/Shadow.kt`: Shadow
- `backdrop/src/main/java/com/kyant/backdrop/shadow/ShadowModifier.kt`: ShadowElement, ShadowNode, ShadowMaskPaint
