plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvm()
    sourceSets.jvmMain.dependencies { implementation(libs.kotlinx.coroutinesSwing) }
    jvmToolchain(21)
    sourceSets.commonMain.dependencies {
        api(libs.compose.resources)
        implementation(libs.compose.runtime)
        implementation(libs.compose.ui)
        implementation(libs.compose.foundation)
        implementation(libs.compose.material3)
        implementation(libs.kotlinx.coroutinesCore)
    }
}
