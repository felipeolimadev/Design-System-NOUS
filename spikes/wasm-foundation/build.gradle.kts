plugins {
    kotlin("multiplatform") version "2.3.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21"
    id("org.jetbrains.compose") version "1.11.1"
}

// Isolated compiler probe: no Android plugin, AAR, Maven publishing or copies
// of production code. The explicit allowlist is intentionally not recursive.
kotlin {
    wasmJs {
        binaries.executable()
        browser {
            commonWebpackConfig { outputFileName = "nous-tick-probe.js" }
            testTask {
                useKarma { useChromeHeadless() }
            }
        }
    }
    sourceSets {
        commonMain {
            kotlin.srcDir("../../designsystem/src/main/java")
            kotlin.srcDir("../../backdrop/src/main/java")
            kotlin.include(
                "com/nous/designsystem/ui/foundation/NousSpacing.kt",
                "com/nous/designsystem/ui/foundation/NousFeedbackColors.kt",
                "com/nous/designsystem/ui/foundation/NousSelectionColors.kt",
                "com/nous/designsystem/ui/glass/GlassTickVisual.kt",
                "com/nous/designsystem/ui/glass/GlassRadioVisual.kt",
                "com/nous/designsystem/ui/glass/GlassSliderTrack.kt",
                "com/nous/designsystem/ui/glass/GlassToggleTrack.kt",
                "com/nous/designsystem/ui/glass/GlassLoaderIndicator.kt",
                "com/nous/designsystem/ui/glass/GlassToastContent.kt",
                "com/nous/designsystem/ui/glass/GlassTabContent.kt",
                "com/nous/designsystem/ui/glass/GlassTextActionLabel.kt",
                "com/nous/designsystem/ui/glass/SliderAccessibility.kt",
                "com/nous/designsystem/ui/glass/ToggleDragResolution.kt",
                "com/nous/designsystem/ui/glass/ToggleKeyboardActivation.kt",
                "com/kyant/backdrop/OpticalResolution.kt",
            )
            dependencies {
                implementation(compose.runtime)
                implementation(compose.ui)
                implementation(compose.foundation)
                // Explicit compatible expressive API candidate for this isolated WASM build.
                // 1.11.0-alpha07 POM targets Compose 1.11.0-beta03 / Kotlin 2.3.20;
                // keep our Compose 1.11.1 / Kotlin 2.3.21 toolchain and test.
                implementation("org.jetbrains.compose.material3:material3:1.11.0-alpha07")
                implementation("org.jetbrains.compose.material:material-icons-core:1.7.3")
            }
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
