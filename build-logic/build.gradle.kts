plugins {
    `kotlin-dsl`
}

fun Provider<PluginDependency>.artifact(): Provider<String> = map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }

dependencies {
    implementation(libs.plugins.android.application.artifact())
    implementation(libs.plugins.android.kmp.library.artifact())
    implementation(libs.plugins.kotlin.multiplatform.artifact())
    implementation(libs.plugins.kotlin.compose.artifact())
    implementation(libs.plugins.kotlin.serialization.artifact())
    implementation(libs.plugins.buildkonfig.artifact())
    implementation(libs.plugins.skie.artifact())
    implementation(libs.plugins.detekt.artifact())
    implementation(libs.plugins.ktlint.artifact())
}
