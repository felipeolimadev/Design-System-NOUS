# Public component inventory

> Inventário de compatibilidade. Para escolher o destino recomendado, criar os ausentes e consolidar variantes, usar [NOUS-M3](NOUS-M3.md). O mapeamento é um plano de migração, sem remoção de APIs nesta revisão.

| Package | API | Purpose |
|---|---|---|
| foundation | NousTheme, NousColors, NousPalette, NousTypography, NousSpacing, NousShapes, NousElevation | Tokens and theme |
| materials | NousGlassHost, NousGlassSurface, NousGlassStyle, NousMaterial | Encapsulated Haze and fallback |
| motion | NousMotion, LocalReduceMotion | Shared animation specs |
| iconography | NousIcons | Functional symbols |
| components | NousButton, NousIconButton, NousFloatingButton | Actions |
| components | NousCard, NousOptionSurface, NousDropdownMenu, NousSheet | Surfaces |
| components | NousTextField, NousSearchBar, NousSwitch, NousCheckbox, NousSlider | Inputs |
| components | NousNavigationBar, NousToolbar, NousTabBar | Navigation |
| components | NousDialog, NousSnackbar, NousProgress | Feedback |
| patterns | NousScreenHeader, NousSettingsGroup, NousSettingsSwitch, NousEmptyState, NousScaffold | Layout and patterns |

The catalog shows these as examples, not visual regression golden files. Inputs use caller-owned state. Navigation uses stable IDs and caller-controlled selection. Supply localized labels and content descriptions. Prefer one semantics node for each settings switch. Keep accessibility and device verification mandatory.

Known initial limitations: navigation assumes a small set of destinations (3–4 recommended); labels can truncate at large font sizes. No custom onboarding, error, adaptive tablet navigation, icon set, or golden screenshot pipeline yet. Dense is an opaque material. Test and refine before calling any UI stable.

## Organic Editorial 2.0 — opt-in APIs

| Family | APIs |
|---|---|
| Foundation | NousProductTheme, NousProductProfile, NousEditorialTypography, NousFonts, NousSemantic, NousStatus, NousWidthClass |
| Materials | NousOpticalSurface, NousOpticalProfile, NousOpticalQuality, NousMaterialPolicy, rememberNousOpticalQuality |
| Navigation | NousAction, NousActionToolbar, NousFloatingTopBar, NousFloatingActionGroup, NousSplitToolbar, NousSegmentedControl, NousAdaptiveNavigation, NousContextualToolbar, NousCommandPalette |
| Layout | NousAdaptiveScaffold, NousCollapsingHeader |
| Inputs | NousSettingsRow, NousRadioGroup, NousSelectField, NousChip, NousStepper, NousRangeSlider, NousPasswordField, NousSearchField |
| Content/feedback | NousStatusBadge, NousBanner, NousErrorState, NousSkeleton, NousExpandableCard, NousBottomActionBar, NousListItem, NousMediaCard, NousTooltip, NousPermissionRationale, NousActionButton |
| Motion | NousMotionRole, nousMotionSpec, NousHaptic, rememberNousHaptics |
| Iconography | NousSymbols (original outlined glyphs; legacy NousIcons retained) |

Use the new APIs only after checking catalog evidence and actual source. All visual defaults are opt-in; existing public APIs remain. AdaptiveScaffold content receives measured padding, which the caller applies once. OpticalSurface uses a caller-supplied estimated backdrop for conservative fallback, not actual GPU sampling. Dense/Paper/Ink are solid. The Studio includes candidate fixtures; actual hardware review and approved golden images remain required.

## Organic Spatial — switch consolidation (experimental branch)

The approved M02 direction shares a single 54 × 32 dp track, 26 dp thumb and logical 3/25 dp detents across NousSwitch, NousSettingsSwitch and SpatialTactileSwitch. NousSettingsRow and both preference presentations share layout internals; NousSettingsGroup remains a composition. Standalone target stays at least 80 × 48 dp. Preserve caller-owned state and a single toggle action; the track is decorative inside the row. Tactile keeps profile motion, reduced motion and one haptic dispatch per valid change. Disabled states use neutral pigment and retain state cues. The OFF disk uses a tonal contrast policy, with outline fallback. See [M02 review and provenance](reviews/M02-switch-preview.md); physical, Figma and canonical post-integration review are still pending.

**Contato R61 (candidato).** O sinal interno acompanha o deslocamento do disco em janelas sem sobreposição. As três apresentações do interruptor mostram a pressão no disco. A margem do alvo e a linha de preferência continuam acionáveis. O foco usa dois contornos ao redor do trilho e a preferência de movimento reduzido aplica o estado tonal imediatamente. Em `NousSegmentedControl`, a pressão fica na forma da opção tocada e a marca só muda quando a seleção é acionada. As assinaturas e o estado controlado pelo chamador permanecem compatíveis.

**Ajuste de precisão.** Use `SpatialPrecisionSlider(readingVisible = false, enabled = …)` quando um mostrador vizinho já apresenta o mesmo valor. O slider continua anunciando rótulo e valor e mantém gestos, passos e ajuste assistivo. O mostrador mantém dois botões de passo com alvos de 48 dp e pode empilhá-los quando falta espaço.

**Busca.** `NousSearchBar` usa papel opaco rebaixado, rótulo persistente e contorno externo de foco. O chamador fornece o texto de limpar. Edição, IME e cursor permanecem nativos. `NousSearchField` reutiliza o campo e adiciona sugestões.

**Seletor.** `NousSelectField` mantém o rótulo visível junto do valor, alinha os dois ao início lógico e reserva a seta ao fim. O menu sólido permanece ancorado ao campo. A ação usa a área mínima de 48 dp.
