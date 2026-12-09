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
