# Public component inventory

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
