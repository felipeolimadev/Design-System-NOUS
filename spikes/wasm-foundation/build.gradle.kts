plugins {
    kotlin("multiplatform") version "2.3.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21"
    id("org.jetbrains.compose") version "1.11.1"
}

// Isolated compiler probe: no Android plugin, AAR, Maven publishing or copies
// of production code. The explicit allowlist is intentionally not recursive.
kotlin {
    wasmJs {
        browser {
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
                "com/nous/designsystem/ui/glass/SliderAccessibility.kt",
                "com/nous/designsystem/ui/glass/ToggleDragResolution.kt",
                "com/nous/designsystem/ui/glass/ToggleKeyboardActivation.kt",
                "com/kyant/backdrop/OpticalResolution.kt",
            )
            dependencies {
                implementation(compose.runtime)
                implementation(compose.ui)
            }
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
