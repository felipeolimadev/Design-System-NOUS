plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}
android {
    namespace = "com.felipeserver.nous.designsystem"
    compileSdk = 37
    defaultConfig {
        minSdk = 31
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { compose = true }
    publishing { singleVariant("release") { withSourcesJar() } }
}
dependencies {
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.foundation)
    api(libs.compose.material3)
    api(libs.compose.icons)
    implementation(libs.compose.animation)
    implementation(libs.haze.core)
    implementation(libs.haze.glass)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.test)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.compose.test.manifest)
}
publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = "com.felipeserver.nous"
            artifactId = "designsystem"
            version = project.version.toString()
            pom {
                name.set("NOUS Design System")
                description.set("Shared Android Compose design language for NOUS applications")
                properties.put("nous.source.sha", providers.environmentVariable("GITHUB_SHA").orElse("unknown"))
                url.set("https://github.com/felipeolimadev/Design-System-NOUS")
            }
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/felipeolimadev/Design-System-NOUS")
            credentials {
                username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
                password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
            }
        }
    }
}
afterEvaluate {
    publishing.publications.named<MavenPublication>("release") { from(components["release"]) }
}
