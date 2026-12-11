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

## Required component contribution workflow

- Before implementing any missing or changed shared component, follow [docs/COMPONENT-CONTRIBUTION.md](docs/COMPONENT-CONTRIBUTION.md). Check existing public APIs before creating a new component; keep product-specific composites in consumers.
- Produce preview evidence for owner visual approval before finalizing or releasing visual changes. Prepare draft code, catalog fixtures and tests while approval is pending; do not claim approval or publish prematurely.
- For consumer repositories, use [docs/CONSUMER-AGENTS.md](docs/CONSUMER-AGENTS.md) as the root AGENTS.md template, merging existing product rules.

## Continuous publishing

Every push to main triggers validation and a uniquely versioned development Maven publication. Stable tags still require owner approval. Keep unapproved visual changes off main. Consumers must use the remote package and synchronize before APK builds.

## Branch governance

- Never create a new branch, locally or remotely, without the owner's explicit authorization for that branch. Work on an existing authorized branch. If a new branch is necessary, explain the reason and obtain approval first. This rule applies to all NOUS repositories, agents, subagents and automated workflows.
- Design-System-NOUS is the canonical design and shared-component source; NOUS-Components is historical and must not become a competing dependency or design source.

## Changelog obrigatório / Mandatory changelog
Before completing any task, including subagent work, append a Portuguese, user-facing, factual entry to root CHANGELOG.md, after <!-- NOUS-CHANGELOG-ENTRIES -->. Format: `- [unique-id] [exact-branch] **Correções:** Description`. Categories: Novidades, Melhorias, Correções, Design, Desempenho, Problemas conhecidos. Keep entries append-only; never invent changes or test outcomes, include secrets or personal data, or silently rewrite published notes. Add a separate `Changelog: unique-id` commit-message trailer for each entry actually covered by that commit. The CI generator compares published and built SHAs, groups new entries by category, and lists unlinked commits as fallback. No AI API in CI. Never create a branch without explicit owner authorization.

## Consumer build policy
Do not dispatch builds or automatically change dependency pins in Lens, Orbit or Folio when Design System publishes. Each consumer decides when to sync its exact verified dependency using its own workflow_dispatch sync input. Keep library publication and catalog CI automatic. Do not reintroduce cross-repository build triggers without explicit owner authorization.

## NOUS public reference — owner decision

Canonical public reference: https://felipeolimadev.github.io/Design-System-NOUS/. The manual NOUS Reference Pages workflow is registered on main solely to satisfy GitHub Pages default-branch deployment protection; it builds from experiment/organic-spatial, not main. Follow the detailed reference maintenance policy in the experimental AGENTS.md and docs/REFERENCE-SITE.md. Update documentation and actual emulator PNGs for each changed component, archive verified originals with SHA/run/state/theme and publish the reference after successful validation. Never substitute a conceptual rendering or imply owner approval. This workflow does not authorize merging experimental code, publishing a stable library or changing Android CI triggers.
