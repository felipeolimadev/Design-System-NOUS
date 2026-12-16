plugins {
    kotlin("multiplatform") version "2.3.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21"
    id("org.jetbrains.compose") version "1.11.1"
}

kotlin {
    wasmJs {
        binaries.executable()
        browser {
            commonWebpackConfig { outputFileName = "nous-optics-probe.js" }
            testTask { useKarma { useChromeHeadless() } }
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.ui)
            implementation(compose.foundation)
        }
        wasmJsMain { kotlin.srcDir("build/generated/shaders") }
        wasmJsTest {
            dependencies {
                implementation(kotlin("test"))
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
            }
        }
    }
}

val generateProbeShaders by tasks.registering(Exec::class) {
    val original = rootDir.resolve("../../backdrop/src/main/java/com/kyant/backdrop/Shaders.kt")
    inputs.file(original)
    inputs.file("extract_shaders.py")
    outputs.dir(layout.buildDirectory.dir("generated/shaders"))
    commandLine("python3", "extract_shaders.py")
}
tasks.matching { it.name == "compileKotlinWasmJs" || it.name == "compileTestKotlinWasmJs" }.configureEach {
    dependsOn(generateProbeShaders)
}
