plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "com.felipeserver.nous.smoke"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.felipeserver.nous.smoke"
        minSdk = 29
        targetSdk = 36
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { compose = true }
}
dependencies {
    implementation("com.felipeserver.nous:designsystem:" + providers.gradleProperty("nousSmokeVersion").get())
    implementation(libs.activity.compose)
}
