plugins {
    id("io.gitlab.arturbosch.detekt")
    id("org.jlleitschuh.gradle.ktlint")
}

val catalog = versionCatalogs.named("libs")

detekt {
    buildUponDefaultConfig = true
    parallel = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    source.setFrom(fileTree("src") { include("**/*.kt", "**/*.kts") })
}

configurations.matching { it.name == "detekt" }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") {
            useVersion(catalog.findVersion("detekt-kotlin").get().requiredVersion)
        }
    }
}

dependencies {
    "detektPlugins"(catalog.findLibrary("compose-rules-detekt").get())
}

ktlint {
    version.set(catalog.findVersion("ktlint").get().requiredVersion)
    filter {
        exclude { it.file.path.contains("${File.separator}build${File.separator}") }
    }
}
