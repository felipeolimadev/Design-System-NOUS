plugins {
    kotlin("multiplatform") version "2.3.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21"
    id("org.jetbrains.compose") version "1.11.1"
}

kotlin {
    wasmJs {
        browser { testTask { useKarma { useChromeHeadless() } } }
    }
    sourceSets {
        commonMain.dependencies { implementation(compose.ui) }
        wasmJsTest {
            kotlin.srcDir("build/generated/shaders")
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
tasks.matching { it.name == "compileTestKotlinWasmJs" }.configureEach {
    dependsOn(generateProbeShaders)
}
