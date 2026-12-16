plugins {
    id("flix.kmp.library")
    id("co.touchlab.skie")
}

val exported = listOf(":presentation", ":interactors", ":model", ":common")
val withFakes = providers
    .gradleProperty("flix.fakes")
    .orNull == "true"

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
            binaryOption("bundleId", "com.flix.shared")
            export(project(":presentation"))
            if (withFakes) export(project(":testing"))
        }
    }

    sourceSets {
        commonMain.dependencies {
            exported.forEach { api(project(it)) }
            implementation(project(":boundary"))
            implementation(project(":application"))
            implementation(project(":data"))
            implementation(
                project.dependencies
                    .platform(libs.koin.bom),
            )
            implementation(libs.koin.core)
        }
        if (withFakes) {
            iosMain.dependencies {
                api(project(":testing"))
            }
        }
        iosTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(
                project.dependencies
                    .platform(libs.koin.bom),
            )
            implementation(libs.koin.test)
            implementation(libs.ktor.client.mock)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

val releaseFramework = kotlin
    .iosArm64()
    .binaries
    .getFramework("RELEASE")

val verifyReleaseFrameworkHasNoFakes by tasks.registering(Exec::class) {
    group = "verification"
    description = "Fails when the iOS release framework contains the UI-test fakes."
    dependsOn(releaseFramework.linkTaskProvider)
    val binary = releaseFramework.outputFile
        .resolve(releaseFramework.baseName)
    commandLine(
        "sh",
        "-c",
        "if nm \"$1\" | grep -q 'com.flix.testing'; then echo \"The release framework contains com.flix.testing\" >&2; exit 1; fi",
        "verify",
        binary.absolutePath,
    )
}

if (System
        .getProperty("os.name")
        .startsWith("Mac")
) {
    tasks.named("check") {
        dependsOn(verifyReleaseFrameworkHasNoFakes)
    }
}

val headerFramework = kotlin
    .iosSimulatorArm64()
    .binaries
    .getFramework("DEBUG")

val verifySwiftHeaderIsSmall by tasks.registering(Exec::class) {
    group = "verification"
    description = "Fails when the Shared header exposes Koin, kotlinx-datetime or kotlinx-serialization types."
    dependsOn(headerFramework.linkTaskProvider)
    val header = headerFramework.outputFile
        .resolve("Headers/${headerFramework.baseName}.h")
    commandLine(
        "sh",
        "-c",
        "found=${"$"}(grep -oE 'Shared(Koin_core|Kotlinx_datetime|Kotlinx_serialization)[A-Za-z_]*' \"$1\" | sort -u | head -5); " +
            "if [ -n \"${"$"}found\" ]; then echo \"The Shared header exposes: ${"$"}found\" >&2; exit 1; fi",
        "verify",
        header.absolutePath,
    )
}

if (System
        .getProperty("os.name")
        .startsWith("Mac")
) {
    tasks.named("check") {
        dependsOn(verifySwiftHeaderIsSmall)
    }
}
