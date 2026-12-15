import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("flix.lint")
}

val catalog = versionCatalogs.named("libs")

kotlin {
    android {
        namespace = "com.flix.${project.name}"
        compileSdk {
            val (major, minor) = catalog.findVersion("android-compileSdk").get().requiredVersion.split(".").map(String::toInt)
            version = release(major) { minorApiLevel = minor }
        }
        minSdk = catalog.findVersion("android-minSdk").get().requiredVersion.toInt()
        withHostTest {}
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonTest.dependencies {
            implementation(catalog.findLibrary("kotlin-test").get())
        }
    }
}
