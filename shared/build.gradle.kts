plugins {
    id("flix.kmp.library")
    id("co.touchlab.skie")
}

val exported = listOf(":presentation", ":interactors", ":model", ":common")

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
            binaryOption("bundleId", "com.flix.shared")
            export(project(":presentation"))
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
