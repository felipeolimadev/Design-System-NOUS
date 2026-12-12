plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
val nousPath = providers.environmentVariable("NOUS_SIGNING_KEYSTORE_PATH").orNull
val nousStore = providers.environmentVariable("NOUS_SIGNING_STORE_PASSWORD").orNull
val nousAlias = providers.environmentVariable("NOUS_SIGNING_KEY_ALIAS").orNull
val nousPassword = providers.environmentVariable("NOUS_SIGNING_KEY_PASSWORD").orNull
val nousSigningValues = listOf(nousPath, nousStore, nousAlias, nousPassword)
val nousSigned = nousSigningValues.all { !it.isNullOrBlank() }
require(nousSigningValues.none { it != null } || nousSigned) { "Incomplete NOUS signing configuration" }
val nousRun = providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toLongOrNull()
val nousAttempt = providers.environmentVariable("GITHUB_RUN_ATTEMPT").orNull?.toLongOrNull()
val nousCode = if (nousRun != null && nousAttempt != null) {
    require(nousRun in 1L..2_099_999L && nousAttempt in 1L..999L)
    (nousRun*1000+nousAttempt).toInt()
} else 1

android {
    namespace = "com.felipeserver.nous.spatial.sample"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.felipeserver.nous.spatial.sample"
        minSdk = 29
        targetSdk = 36
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        versionCode = nousCode
        versionName = if (nousRun != null) "0.1.0-experimental-ci.$nousRun.$nousAttempt" else "0.1.0-experimental"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { compose = true }

    // Historical activities exist only in the emulator review APK.
    if (providers.gradleProperty("nousReviewFixtures").orNull == "true") {
        sourceSets.getByName("debug") {
            kotlin.directories += "src/review/java"
            manifest.srcFile("src/review/AndroidManifest.xml")
        }
        sourceSets.getByName("androidTest").kotlin.directories += "src/reviewTest/java"
    } else {
        androidResources.ignoreAssetsPatterns.add("figma-catalogue.tsv")
    }
}
dependencies {
    implementation(project(":designsystem"))
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.preview)
    debugImplementation(libs.compose.tooling)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.test)
    androidTestImplementation(libs.androidx.junit)
}

if (nousSigned) {
    require(file(requireNotNull(nousPath)).isFile)
    android {
        signingConfigs.create("nousUnified") {
            storeFile = file(requireNotNull(nousPath))
            storeType = "PKCS12"
            storePassword = nousStore
            keyAlias = nousAlias
            keyPassword = nousPassword
        }
        buildTypes.getByName("debug").signingConfig = signingConfigs.getByName("nousUnified")
    }
}
