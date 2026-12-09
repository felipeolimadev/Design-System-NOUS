# Agent contract

- Treat this repository as the single source of truth for visual identity, not as a host for app business logic.
- Read docs/DESIGN.md and docs/COMPONENTS.md before changing UI. Read docs/VALIDATION.md before publishing.
- Consumers use public tokens and components; no Haze types in public signatures. Do not duplicate tokens or use arbitrary colors in consumers.
- Preserve the paper/olive/clay palette and editorial display typography. Changes require owner approval and before/after preview on light and dark themes.
- Prefer Material 3 primitives for semantics, touch and focus. Keep interaction targets >=48 dp, labels localized by callers, test RTL and enlarged text.
- Provide opaque fallback for reduced transparency, unsupported devices, missing host, and previews. Do not sample a floating control into its own source. Use separate-window solid menus/dialogs.
- Add a catalog example and state coverage for every new component. Check on an actual Android device for optical effects.
- Do not claim build, test, or visual approval without evidence. Do not publish or tag a stable version without owner approval.
- Do not edit consumer repositories without a separate authorized migration task. Keep app logic separate, update changelog and migration docs, preserve API compatibility.
