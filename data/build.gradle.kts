import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

plugins {
    id("flix.kmp.library")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.codingfeline.buildkonfig")
}

kotlin {
    sourceSets {
        matching { it.name.endsWith("Test") }.configureEach {
            languageSettings.optIn("co.touchlab.kermit.ExperimentalKermitApi")
        }

        commonMain.dependencies {
            implementation(project(":model"))
            implementation(project(":boundary"))
            implementation(project(":common"))
            implementation(
                project.dependencies
                    .platform(libs.koin.bom),
            )
            implementation(libs.koin.core)
            implementation(libs.ktor.client.core)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.ktor.client.mock)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kermit.test)
        }
    }
}

val apiKey: Provider<String> =
    providers
        .fileContents(
            rootProject.layout.projectDirectory
                .file("local.properties"),
        ).asText
        .map { text ->
            Properties()
                .apply { load(text.reader()) }
                .getProperty("flix.apiKey")
                .orEmpty()
                .trim()
        }.filter { it.isNotEmpty() }
        .orElse(providers.environmentVariable("FLIX_API_KEY"))
        .orElse("")

buildkonfig {
    packageName = "com.flix.data.config"
    defaultConfigs {
        buildConfigField(STRING, "HOST", "https://global.api.flixbus.com/")
        buildConfigField(STRING, "STATION_ID", "dcbaaee6-9603-11e6-9066-549f350fcb0c")
        buildConfigField(STRING, "DEFAULT_TIME_ZONE", "Europe/Berlin")
        buildConfigField(STRING, "API_KEY", apiKey.get())
    }
}
