pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "NOUS-DesignSystem"
include(":designsystem", ":catalog", ":nous-lint", ":spatial-sample")

// Benchmarks are opt-in until run on a representative physical device.
if (providers.gradleProperty("enableNousBenchmarks").orNull == "true") include(":nous-benchmark")
