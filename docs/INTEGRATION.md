# Integration and migration

## Maven distribution

In the consumer `settings.gradle.kts`, inside `dependencyResolutionManagement.repositories`:

```kotlin
maven {
    url = uri("https://maven.pkg.github.com/felipeolimadev/NOUS-DesignSystem")
    content { includeGroup("com.felipeserver.nous") }
    credentials {
        username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
        password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
    }
}
```

Add `implementation("com.felipeserver.nous:designsystem:0.1.0")` after release. Use a classic PAT with `read:packages` and necessary repository access in your global `~/.gradle/gradle.properties` (`gpr.user`, `gpr.key`); never commit it. In CI, grant package read access to the consuming repository or use an appropriately scoped secret. Keep Compose/Kotlin versions compatible and minSdk >=31.

## Composite build before first publish

Add to consumer settings, outside the repository blocks:

```kotlin
if (file("../NOUS-DesignSystem").isDirectory && providers.gradleProperty("nousLocal").orNull == "true") {
    includeBuild("../NOUS-DesignSystem") {
        dependencySubstitution {
            substitute(module("com.felipeserver.nous:designsystem")).using(project(":designsystem"))
        }
    }
}
```

Run `gradle -PnousLocal=true :app:assembleDebug`. Use the same dependency declaration as production; if no published version exists, always enable local substitution.

## Folio migration (not applied automatically)

Reference: `NOUSReadItLater` branch `liquid-glass`. Capture real device screenshots before changing the app. Create a migration branch. Replace `NOUSReadItLaterTheme`, `ReaderColors` and `ReaderGlassStyle` with the shared equivalents. Use `NousGlassHost` for the backdrop and `NousGlassSurface` for supported floating controls. Map user preferences for glass refraction, readability, transparency and motion to the theme. Keep reader-specific typography, article rendering and screen logic local. Migrate one screen at a time; compare screenshots, scrolling, IME, accessibility and offline behavior. Remove direct Haze dependency only after all local Haze call sites are migrated. Do not remove original code until verified.

## Orbit and Lens

For new Orbit screens, use NousTheme, NousScreenHeader, NousSettingsGroup, NousSettingsSwitch and NousButton; browser choice and Android link dispatch remain product code. Custom Tabs are controlled by the chosen browser, so NOUS cannot guarantee identical custom tab visuals. Lens can reuse settings and actions but keep camera preview, capture controls and camera-specific accessibility local. Use the design system for shared app surfaces rather than forcing identical layouts.

## Update strategy

Pin a semantic version in each consumer. Set up Renovate/Dependabot with authenticated Maven registry access in each consumer after the first release. Review update PRs, run tests, and roll out separately. Do not dynamically track latest or use unpinned main in release builds.

## Missing shared components

Merge [CONSUMER-AGENTS.md](CONSUMER-AGENTS.md) into each application's root AGENTS.md. Read the documentation and source at the pinned library version. For a missing reusable component, follow [COMPONENT-CONTRIBUTION.md](COMPONENT-CONTRIBUTION.md) in the design system repository; use composite builds to develop both projects together. Product-specific compositions remain in the consumer. Do not silently copy or fork a shared component.
