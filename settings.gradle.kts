pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "flix"

include(
    ":model",
    ":boundary",
    ":interactors",
    ":application",
    ":data",
    ":presentation",
    ":common",
    ":shared",
    ":testing",
    ":androidApp",
)
