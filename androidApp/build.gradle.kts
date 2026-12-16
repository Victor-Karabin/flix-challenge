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
    debugImplementation(project(":testing"))
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(project(":testing"))
}

val verifyReleaseHasNoFakes by tasks.registering {
    group = "verification"
    description = "Fails when the release app depends on the UI-test fakes."
    val graph = configurations
        .named("releaseRuntimeClasspath")
        .flatMap { it.incoming.resolutionResult.rootComponent }
    doLast {
        val seen = mutableSetOf<org.gradle.api.artifacts.result.ResolvedComponentResult>()
        val pending = ArrayDeque(listOf(graph.get()))
        while (pending.isNotEmpty()) {
            val component = pending.removeFirst()
            if (seen.add(component)) {
                component.dependencies
                    .filterIsInstance<org.gradle.api.artifacts.result.ResolvedDependencyResult>()
                    .forEach { pending.addLast(it.selected) }
            }
        }
        val fakes = seen
            .map { it.id }
            .filterIsInstance<org.gradle.api.artifacts.component.ProjectComponentIdentifier>()
            .filter { it.projectPath == ":testing" }
            .map { it.displayName }
        check(fakes.isEmpty()) { "The release build contains the UI-test fakes: $fakes" }
    }
}

tasks.named("check") {
    dependsOn(verifyReleaseHasNoFakes)
}
