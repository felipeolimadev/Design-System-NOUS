# NOUS consumer agent instructions

Copy this file into each application's root AGENTS.md (merge with existing instructions; do not overwrite product-specific rules). This contract applies to all NOUS applications, including Folio, Orbit and Lens.

## Source of truth

The private repository [NOUS-DesignSystem](https://github.com/felipeolimadev/Design-System-NOUS) owns shared UI. Before changing UI, read its [design specification](https://github.com/felipeolimadev/Design-System-NOUS/blob/main/docs/DESIGN.md), [public component inventory](https://github.com/felipeolimadev/Design-System-NOUS/blob/main/docs/COMPONENTS.md), [component contribution guide](https://github.com/felipeolimadev/Design-System-NOUS/blob/main/docs/COMPONENT-CONTRIBUTION.md) and actual Kotlin source. Use authorized GitHub access; do not assume a private URL is readable without credentials. Read the version corresponding to the consumer's pinned dependency, and consult current main for prospective contributions.

## Consumption

- Root Compose UI must be wrapped in NousTheme; map application appearance and accessibility preferences into it.
- Use NousColors, MaterialTheme.typography, NousSpacing, NousShapes, NousElevation, NousMotion and shared components. Material 3 primitives are allowed for simple gaps when themed and composed from shared tokens; do not create local alternatives for existing shared components.
- Keep application-specific composition, navigation, domain state, persistence and platform integrations in this repository.
- Do not directly configure Haze for shared controls; use NousGlassHost/NousGlassSurface. Preserve product-specific integrations until migrated and verified.
- Use only the private GitHub Packages Maven artifact `com.felipeserver.nous:designsystem`, pinned to an explicit published version. Before every APK build, verify the latest successful main publication and Maven metadata, update the pinned version, and run Gradle with `--refresh-dependencies`. Never use local copies, composite builds, mavenLocal, or offline fallback. If the latest main publication is pending or failed, resolve it before building.
- Never commit credentials, duplicate foundation tokens, or copy shared source into this app.

## Missing component workflow

1. Search the shared inventory and implementation. Prefer composition or a compatible variant over a new component.
2. Decide if the gap is generic reusable UI or a product-specific composite. Keep the latter here, built on shared primitives.
3. For a reusable gap, follow COMPONENT-CONTRIBUTION.md in the Design System; propose and implement in that repository, create catalog examples and previews, test, document, and obtain owner visual approval before release.
4. During simultaneous development, publish the library from main and verify the remote artifact before building the consumer. If blocked from editing the library, create a tracking request; use an explicitly documented temporary adapter only if needed, and remove it after release.
5. Once published, bump the pinned dependency and use the public API. Do not claim checks, approval or publication without evidence.

## Migration / acceptance

Capture current visual and behavioral baselines; migrate one screen or family at a time. Keep app-specific logic and data intact. Verify light/dark, large text, accessibility, keyboard, RTL, transparency and regression behavior. Remove legacy components and direct engine dependencies only after every call site is migrated and tests pass. Report unverified checks and visual differences in the PR. Do not make broad visual redesigns as part of a mechanical migration.

## GitHub Actions APK artifacts

Upload each distributable APK as a single raw `.apk` file using `actions/upload-artifact@v7` with `archive: false`. Use a unique filename including run number and attempt (or equivalent immutable build identity). Require exactly one intended APK per upload; fail on missing or ambiguous outputs. Keep reports, checksums and provenance as separate archived artifacts; preserve signing, tests and mandatory remote Design System synchronization. Do not create public releases to deliver CI APKs.

## Automated private APK prereleases

After successful main CI compilation, unit tests and lint, publish the verified signed debug APK in a unique `ci-<run>-<attempt>` GitHub prerelease attached to the exact built commit, with SHA256SUMS.txt, signing.txt and build-info.json. Keep the repository private, use the scoped workflow GITHUB_TOKEN, preserve the raw Actions artifact, and never overwrite existing releases, change signing keys, or mark a CI prerelease as stable/latest. Stable releases remain explicitly owner-approved. This policy supersedes only the earlier prohibition on using Releases for CI APK delivery; public releases remain prohibited. The catalog uses the same policy; its `ci-` tags must not trigger stable Maven publication (`v*`). Do not publish from pull requests.
