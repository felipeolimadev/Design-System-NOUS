# Integration and migration

## Maven distribution

In the consumer `settings.gradle.kts`, inside `dependencyResolutionManagement.repositories`:

```kotlin
maven {
    url = uri("https://maven.pkg.github.com/felipeolimadev/Design-System-NOUS")
    content { includeGroup("com.felipeserver.nous") }
    credentials {
        username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
        password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
    }
}
```

Add `implementation("com.felipeserver.nous:designsystem:0.1.0")` after release. Use a classic PAT with `read:packages` and necessary repository access in your global `~/.gradle/gradle.properties` (`gpr.user`, `gpr.key`); never commit it. In CI, grant package read access to the consuming repository or use an appropriately scoped secret. Keep Compose/Kotlin versions compatible and minSdk >=29 only after the API 29 build/device validation for the selected artifact succeeds; earlier artifacts require >=31.

## Mandatory remote dependency

All APK builds must resolve the private Maven artifact from GitHub Packages. Before each build, authenticate, inspect Maven metadata and the latest successful main publication, update the pinned version, and run Gradle with --refresh-dependencies. Do not use local composite builds, mavenLocal, vendored sources or offline fallback. If publication is pending or failed, resolve it before building.

## Folio migration (not applied automatically)

Reference: `NOUSReadItLater` branch `liquid-glass`. Capture real device screenshots before changing the app. Create a migration branch. Replace `NOUSReadItLaterTheme`, `ReaderColors` and `ReaderGlassStyle` with the shared equivalents. Use `NousGlassHost` for the backdrop and `NousGlassSurface` for supported floating controls. Map user preferences for glass refraction, readability, transparency and motion to the theme. Keep reader-specific typography, article rendering and screen logic local. Migrate one screen at a time; compare screenshots, scrolling, IME, accessibility and offline behavior. Remove direct Haze dependency only after all local Haze call sites are migrated. Do not remove original code until verified.

## Orbit and Lens

For new Orbit screens, use NousTheme, NousScreenHeader, NousSettingsGroup, NousSettingsSwitch and NousButton; browser choice and Android link dispatch remain product code. Custom Tabs are controlled by the chosen browser, so NOUS cannot guarantee identical custom tab visuals. Lens can reuse settings and actions but keep camera preview, capture controls and camera-specific accessibility local. Use the design system for shared app surfaces rather than forcing identical layouts.

## Update strategy

Pin a semantic version in each consumer. Set up Renovate/Dependabot with authenticated Maven registry access in each consumer after the first release. Review update PRs, run tests, and roll out separately. Do not dynamically track latest or use unpinned main in release builds.

## Missing shared components

Merge [CONSUMER-AGENTS.md](CONSUMER-AGENTS.md) into each application's root AGENTS.md. Read the documentation and source at the pinned library version. For a missing reusable component, follow [COMPONENT-CONTRIBUTION.md](COMPONENT-CONTRIBUTION.md) in the design system repository; publish changes from main before building consumers. Product-specific compositions remain in the consumer. Do not silently copy or fork a shared component.

## Automation and provenance

Use tools/consumer/sync_design_system.py as the shared consumer script. It verifies main SHA, the successful publication run, Maven metadata and POM property nous.source.sha. Update the committed lock atomically before Gradle evaluation. Use --refresh-dependencies and fail closed for missing credentials, stale pins, unsuccessful publication or missing artifact.

The independent smoke-consumer project compiles against the freshly published package, not project(":designsystem"). The publishing workflow also compares the public JVM ABI with the known 0.1.0-dev.11.1 baseline.
