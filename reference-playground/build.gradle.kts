import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
plugins {
    kotlin("multiplatform") version "2.4.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    id("org.jetbrains.compose") version "1.12.2"
}
val shared = layout.buildDirectory.dir("generated/nous")
val prepareNous by tasks.registering(Exec::class) {
    inputs.dir(rootDir.resolve("../designsystem/src/main/java"))
    inputs.file(rootDir.resolve("../tools/prepare_reference_web.py"))
    inputs.file(rootDir.resolve("../reference/web-components.json"))
    outputs.dir(shared)
    commandLine("python3", rootDir.resolve("../tools/prepare_reference_web.py").absolutePath, shared.get().asFile.absolutePath)
}
kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser { commonWebpackConfig { outputFileName = "nous-playground.js" } }
        binaries.executable()
    }
    sourceSets {
        val wasmJsMain by getting {
            kotlin.srcDir(shared)
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.animation)
                implementation(compose.ui)
                implementation("org.jetbrains.compose.material3:material3:1.12.0-alpha03")
                implementation("dev.chrisbanes.haze:haze:2.2.0")
                implementation("dev.chrisbanes.haze:haze-glass:2.2.0")
            }
        }
    }
}
tasks.matching { it.name == "compileKotlinWasmJs" }.configureEach { dependsOn(prepareNous) }
