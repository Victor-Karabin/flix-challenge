plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("flix.lint")
}

android {
    namespace = "com.flix"
    compileSdk {
        val (major, minor) = libs.versions.android.compileSdk
            .get()
            .split(".")
            .map(String::toInt)
        version = release(major) { minorApiLevel = minor }
    }

    defaultConfig {
        applicationId = "com.flix"
        minSdk = libs.versions.android.minSdk
            .get()
            .toInt()
        targetSdk = libs.versions.android.targetSdk
            .get()
            .toInt()
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.koin.androidx.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.kotlinx.collections.immutable)
    debugImplementation(libs.compose.ui.tooling)
}
