plugins {
    id("flix.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":model"))
            implementation(project(":interactors"))
            implementation(project(":common"))
            implementation(
                project.dependencies
                    .platform(libs.koin.bom),
            )
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            api(libs.lifecycle.viewmodel)
            implementation(libs.compose.runtime.annotation)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}
