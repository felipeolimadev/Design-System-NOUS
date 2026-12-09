# NOUS Design System

**Extensions of the mind.** Shared Android UI foundations, components, optical materials and product identity for NOUS.

## Status

Initial source release 0.1.0. Derived from the current `liquid-glass` branch of NOUSReadItLater, not the obsolete Glasmio library. Haze 2.2.0 is internal. No APK or Maven package has been published; compilation, device rendering and visual approval are pending. Keep the first release at 0.x until validated.

## Structure

- `designsystem`: Android library, package `com.felipeserver.nous.designsystem`.
- `catalog`: runnable Compose catalog with light/dark, optical controls, components and accessibility settings.
- `brand`: proposed visual system for the ecosystem.
- `docs`: specification, adoption, test and release process.
- `.github/workflows`: build, main-triggered development publishing and tag-triggered stable publishing.

## Local development

Prerequisites: JDK 21, Android SDK platform 37, Gradle 9.6.0 (the versions used by NOUSReadItLater's liquid-glass branch). Open the root in Android Studio, or on Windows generate the wrapper with `powershell -ExecutionPolicy Bypass -File scripts/bootstrap-gradle.ps1`. The bootstrap verifies the Gradle distribution SHA-256 taken from the reference project. Alternatively use installed Gradle 9.6.0 or copy the four wrapper files from the reference project's same Gradle version. The wrapper JAR is not included in this source archive.

```sh
gradle :designsystem:testDebugUnitTest :designsystem:lintDebug :catalog:assembleDebug
# After generating the wrapper: ./gradlew (Windows: .\gradlew.bat) with the same tasks.
gradle :catalog:installDebug
# With a connected device/emulator:
gradle :designsystem:connectedDebugAndroidTest
```

## Consumer usage

```kotlin
implementation("com.felipeserver.nous:designsystem:0.1.0")
```

This dependency becomes available only after the package is published. See [integration guide](docs/INTEGRATION.md) for authenticated repositories, composite builds, and migration steps.

```kotlin
NousTheme(reduceTransparency = preferences.reduceTransparency) {
    NousScaffold(content = {
        NousCard { Text("Your content") }
    }, floatingControls = {
        NousToolbar(actions = actions, onAction = ::handleAction,
            modifier = Modifier.align(Alignment.BottomCenter))
    })
}
```

Apps own navigation, data, permission requests and persistence. Shared components own visual and interaction contracts; Haze types must not escape the public API.

## Documentation

- [Design language](docs/DESIGN.md)
- [Component catalog / API](docs/COMPONENTS.md)
- [Consumer integration and migration](docs/INTEGRATION.md)
- [Validation and release](docs/VALIDATION.md)
- [Brand guidelines](brand/README.md)
- [Agent rules](AGENTS.md)
- [Component contribution guide](docs/COMPONENT-CONTRIBUTION.md)
- [Consumer agent instructions template](docs/CONSUMER-AGENTS.md)

## Publish the repository

From Windows with Git and GitHub CLI installed, log in as `felipeolimadev`, then run `powershell -ExecutionPolicy Bypass -File scripts/publish-github.ps1`. Private by default. This script refuses to overwrite an existing repository. Check GitHub Actions after the first push. Do not create a release tag until CI and device validation pass.

Source reference: [NOUSReadItLater / liquid-glass](https://github.com/felipeolimadev/NOUSReadItLater/tree/liquid-glass). Haze: https://github.com/chrisbanes/haze (Apache-2.0). The owner's new code is not assigned a public license without their decision.
