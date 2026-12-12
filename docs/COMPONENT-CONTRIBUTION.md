# Component contribution guide

**R61 · Antes de abrir uma nova API**, aplicar [o acabamento](NOUS-ACABAMENTO.md) e localizar a ficha em [NOUS-M3](NOUS-M3.md). Demonstrar o problema na tela real, listar o comportamento compartilhado e testar no componente e na composição. Incluir máscara de toque, foco, fallback, interrupção e custo na revisão conforme aplicabilidade. Para mudanças visuais produzir candidato isolado. Registrar aceite humano pendente e prosseguir com as demais entregas autorizadas.

> **Regra vigente para a escolha de componentes.** Aplicar [NOUS-M3](NOUS-M3.md) antes das regras gerais abaixo. Uma necessidade reutilizável fora dos 37 destinos começa como composição. Exigir evidência e aprovação antes de adicionar uma exceção pública.

> **Escopo vigente (2026-12-11):** [Design System First](DESIGN-SYSTEM-FIRST.md). Desenvolver biblioteca e fixtures neutras antes do redesign de aplicativos. Referências a telas e refinamentos de Hub/Orbit/Folio/Lens abaixo são histórico de estudos e regressões; não executar trabalho específico de produto até P8-01 e nova autorização do proprietário.

This is the normative workflow for creating or extending NOUS UI, for developers and coding agents. Read [DESIGN.md](DESIGN.md), [COMPONENTS.md](COMPONENTS.md), the actual Kotlin API and [VALIDATION.md](VALIDATION.md) first. The design system is the source of truth; Folio is the historical reference, not an alternative source of tokens. Where proposed tokens or API behavior are still unapproved, identify the proposal and ask for visual approval before release.

## 1. Decide where the component belongs

1. Search the component inventory AND Kotlin source. Check whether a public component, slot, existing variant, composition of components or themed Material 3 primitive already solves the need.
2. If a shared component needs another generally useful state or variant, extend it backwards-compatibly instead of making a parallel implementation.
3. If a missing component represents a reusable UI pattern (even if only one app needs it today), implement it in NOUS-DesignSystem. Examples: floating action group, selection row, segmented control, search field, reusable confirmation dialog.
4. Keep product-specific composites in the consumer (article card with reading progress, camera viewfinder, browser chooser). Build them from NOUS primitives and tokens. Keep domain models, database access, permissions, navigation, Android intents, localization and business rules in the app. Do not move these into the library.
5. If the design system cannot be edited from the consumer workspace, open a contribution request in this repository describing the gap; do not silently fork the visual API. A temporary app-local adapter is allowed only when necessary, explicitly documented with a tracking issue and removal plan; it must use shared tokens, not reimplement optics or shared behavior.

## 2. Define the component before coding

Write a short proposal in the issue or PR:
- Consumer and use case; why existing components or slots are insufficient.
- Public name, purpose, anatomy, hierarchy, placement, variants and states.
- Token mapping: colors, typography, shape, spacing, elevation, motion and material.
- Public API, caller-owned state and callbacks; accessibility and localization contract.
- Expected behavior under dark theme, large fonts, RTL, narrow widths, disabled states and reduced motion/transparency.
- Visual examples: light/dark, normal and key alternate states; for glass, also a moving/complex backdrop and fallback.
- Compatibility impact and migration plan, if extending an existing API.

Generate previews and present them for owner visual approval before finalizing the design or releasing it. A preview implementation or draft PR may be built to obtain that approval. Do not stop all useful work because approval is pending: complete the proposal, preview, tests and documentation, then mark the design pending. Do not merge an unapproved visual change or claim approval.

## 3. Design rules (Organic Editorial)

| Concern | Rule |
|---|---|
| Color | Use NousColors or semantic MaterialTheme.colorScheme roles under NousTheme. Canvas for screen background, Surface for cards, Ink for content, Secondary/Tertiary for supporting content, Olive for primary and selection, OliveSoft for selected containers, Clay for secondary accent, Border for boundaries. Never treat Clay as a universal error token; use the semantic error role. |
| Typography | Use MaterialTheme.typography: serif display/headline, functional system sans-serif for controls and body. Do not set a custom font or size if a role exists. |
| Spacing | NousSpacing.xs/sm/md/lg/xl/xxl/xxxl (4/8/12/16/24/32/48 dp); NousSpacing.touchTarget = 48 dp. |
| Shape | NousShapes.compact/control/menu/card/panel/pill; no arbitrary per-app radii for shared surfaces. |
| Elevation | NousElevation.subtle/floating; avoid stacking shadows or decorative effects. |
| Motion | Use NousMotion shared specs and honor LocalReduceMotion; verify the actual available API. Do not animate simply for decoration. |
| Materials | Solid for content and forms; Regular/Thin only for floating navigation or controls with a real backdrop; Dense/Solid for popups or separate windows in the current library. |
| Iconography | Reuse NousIcons where applicable. Consistent optical weight; use meaningful content descriptions for standalone interactive icons. |

If a genuinely new semantic token is necessary, propose it centrally with light/dark values and contrast evidence. Do not invent a local token or use literal hex colors in a shared component just to match a screenshot. Component-specific structural constants may be introduced only when justified and documented centrally (e.g. a border width).

### Glass rules

Use NousGlassHost and NousGlassSurface with NousMaterial. Haze 2.2.0 remains internal; never expose HazeState, GlassStyle or engine-specific modifiers in public signatures. Background is sampled in the host's background slot; floating controls go in its content slot, never in their own sampled source. Preserve the central optical profile (diffusion .72, refraction .35 by default); do not tune Haze independently per consumer. No glass on ordinary content cards, no glass nesting by default, no simulated refraction claims. Current fallback is opaque on API 31–32, inspection, missing host, non-accelerated rendering or reduced transparency. Menus/dialogs/sheets remain solid. Test the real optical path on hardware API 33+.

## 4. Implement in the library

Use `designsystem/src/main/java/com/felipeserver/nous/designsystem/`:
- `foundation/`: theme and tokens; `materials/`: engine and material policy; `components/`: reusable primitives; `patterns/`: reusable compositions; `motion/`: specs; `iconography/`: symbols.
- Name public composables `Nous<Component>`, with a `Modifier = Modifier` parameter when applicable. Preserve existing signatures; add optional parameters or overloads for compatible extensions.
- Hoist business/selection/input state; use callbacks (`onClick`, `onValueChange`, `onDismissRequest`) and slots. Local ephemeral UI state is acceptable where appropriate.
- Prefer Material 3 primitives for focus, keyboard, accessibility and touch; use 48 dp minimum interaction targets, avoid duplicate semantics, localize labels in the caller.
- Do not use fixed screen dimensions, truncate essential labels, or rely on color alone to represent status.

Illustrative example (not an existing API and not a request to implement it now):

```kotlin
@Composable
fun NousStatusCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    NousCard(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.titleMedium,
            color = NousColors.Ink)
        Text(description, style = MaterialTheme.typography.bodyMedium,
            color = NousColors.Secondary)
        actions()
    }
}
```

Use the package imports from the current library source. A consumer can compose this pattern from NousCard directly if a distinct API adds no value.

## 5. Verify and document

- Add named Compose previews for light/dark and applicable states. Add a runnable fixture to `catalog` using public API only, including controls for the relevant state.
- Add focused unit tests for pure behavior and Compose UI tests for semantics, state, callbacks and disabled interaction. Test layout under 200% font scale, narrow width, landscape and RTL; keyboard/focus, TalkBack, contrast, insets and reduced motion/transparency as applicable.
- For Haze, compare device screenshots/video on API 33+ with the opaque fallback on API 31–32, inspection/no host and reduced transparency. Check scroll/frame pacing on a representative device.
- Run `gradle :designsystem:testDebugUnitTest :designsystem:lintDebug :catalog:assembleDebug :designsystem:assembleDebugAndroidTest` (or the equivalent wrapper), then `gradle :designsystem:connectedDebugAndroidTest` on suitable devices. Record exact results; never claim a successful check that did not run.
- Update COMPONENTS.md (inventory, signature and usage), DESIGN.md if rules or tokens change, CHANGELOG.md and integration/migration notes if needed. Include visual evidence and unresolved checks in the PR.
- Compare before/after for changes to an existing component; do not rewrite unrelated screens.

## 6. Publish and consume

Create a branch in NOUS-DesignSystem, review the component and catalog evidence, obtain owner visual approval, merge and release using VALIDATION.md. Publish approved shared changes from main and synchronize consumers exclusively through GitHub Packages. Local composite builds are prohibited in consumers. A new backwards-compatible component warrants a minor release when stable; during 0.x follow the documented release policy and explicitly announce breaking changes. Never publish over an existing version. Consumer PRs pin the new Maven version and replace temporary adapters. Do not use unpinned main in a release build.

## Definition of done

A reusable component is done only after the public API, tokens, catalog, tests, documentation, accessibility, visual approval and release/consumer handoff are accounted for. If a check cannot run, report it as pending and keep the release gate closed.
