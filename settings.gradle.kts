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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Echo"
include(
    ":app",
    ":core:analytics",
    ":core:common",
    ":core:database",
    ":core:datastore",
    ":core:designsystem",
    ":core:network",
    ":feature:auth:api",
    ":feature:auth:impl"
)
