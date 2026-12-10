plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "com.felipeserver.nous.catalog"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.felipeserver.nous.catalog"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = project.version.toString()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { compose = true }
    buildTypes {
        create("benchmark") {
            initWith(getByName("release"))
            isDebuggable = false
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }
}
dependencies {
    implementation(project(":designsystem"))
    add("benchmarkImplementation", "androidx.profileinstaller:profileinstaller:1.4.1")
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.preview)
    debugImplementation(libs.compose.tooling)
}

val nousSigningPath = providers.environmentVariable("NOUS_SIGNING_KEYSTORE_PATH").orNull
val nousSigningStorePassword = providers.environmentVariable("NOUS_SIGNING_STORE_PASSWORD").orNull
val nousSigningAlias = providers.environmentVariable("NOUS_SIGNING_KEY_ALIAS").orNull
val nousSigningKeyPassword = providers.environmentVariable("NOUS_SIGNING_KEY_PASSWORD").orNull
val nousSigningValues = listOf(nousSigningPath, nousSigningStorePassword, nousSigningAlias, nousSigningKeyPassword)
if (nousSigningValues.any { it != null }) {
    require(nousSigningValues.all { !it.isNullOrBlank() }) { "Incomplete NOUS signing configuration" }
    require(file(requireNotNull(nousSigningPath)).isFile) { "NOUS signing keystore missing" }
    android {
        signingConfigs.create("nousUnified") {
            storeFile = file(requireNotNull(nousSigningPath))
            storeType = "PKCS12"
            storePassword = nousSigningStorePassword
            keyAlias = nousSigningAlias
            keyPassword = nousSigningKeyPassword
        }
        buildTypes.getByName("debug").signingConfig = signingConfigs.getByName("nousUnified")
    }
}
