plugins {
    id("flix.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":model"))
            implementation(project(":boundary"))
            implementation(project(":interactors"))
            implementation(project(":common"))
            implementation(
                project.dependencies
                    .platform(libs.koin.bom),
            )
            implementation(libs.koin.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
