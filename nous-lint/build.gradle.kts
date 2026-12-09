plugins {
    alias(libs.plugins.kotlin.jvm)
}
kotlin {
    jvmToolchain(21)
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
dependencies {
    compileOnly("com.android.tools.lint:lint-api:32.4.1")
    testImplementation("com.android.tools.lint:lint-api:32.4.1")
    testImplementation("com.android.tools.lint:lint:32.4.1")
    testImplementation("com.android.tools.lint:lint-checks:32.4.1")
    testImplementation("com.android.tools.lint:lint-tests:32.4.1")
    testImplementation(libs.junit)
}
tasks.jar {
    manifest { attributes["Lint-Registry-v2"] = "com.felipeserver.nous.lint.NousIssueRegistry" }
}
