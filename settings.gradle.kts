pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // The standalone Sample is a real consumer of the immutable NOUS Maven pair.
        // Credentials are supplied by the local developer environment or the CI GITHUB_TOKEN.
        maven {
            name = "NOUSGitHubPackages"
            url = uri("https://maven.pkg.github.com/felipeolimadev/Design-System-NOUS")
            val packagesUser = providers.gradleProperty("nousPackagesUser").orElse(providers.environmentVariable("GITHUB_ACTOR"))
            val packagesToken = providers.gradleProperty("nousPackagesToken").orElse(providers.environmentVariable("GITHUB_TOKEN"))
            if (packagesUser.isPresent && packagesToken.isPresent) {
                credentials {
                    username = packagesUser.get()
                    password = packagesToken.get()
                }
            }
            content { includeGroup("com.nous") }
        }
    }
}

rootProject.name = "NOUS"
include(":designsystem", ":catalog", ":sample")
include(":backdrop")
