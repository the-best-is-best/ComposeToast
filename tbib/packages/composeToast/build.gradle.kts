buildscript {
    if (project.providers.gradleProperty("tbib.nativeDesktop").orElse("false").get().toBoolean()) {
        dependencies {
            classpath("local.composenative.hardened:compose-native-hardened-bridge:1.13.0-2-hardened.2")
        }
    }
}

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

val nativeDesktop = providers.gradleProperty("tbib.nativeDesktop").orElse("false").get().toBoolean()
val nativeMacOnly = providers.gradleProperty("tbib.nativeMacOnly").orElse("false").get().toBoolean()
if (nativeDesktop) apply(plugin = "local.composenative.hardened.bridge")

kotlin {
    jvm()
    val desktopNativeTargets = mutableListOf<String>()
    if (nativeDesktop) {
        desktopNativeTargets += mingwX64().name
        desktopNativeTargets += linuxX64().name
        desktopNativeTargets += linuxArm64().name
    }
    if (nativeDesktop || nativeMacOnly) {
        desktopNativeTargets += macosArm64().name
    }
    if (desktopNativeTargets.isNotEmpty()) {
        applyDefaultHierarchyTemplate()
        sourceSets {
            val desktopNativeMain = create("desktopNativeMain") { dependsOn(commonMain.get()) }
            desktopNativeTargets.forEach { targetName ->
                getByName(targetName + "Main").dependsOn(desktopNativeMain)
            }
        }
    }
    sourceSets.jvmMain.dependencies { implementation(libs.kotlinx.coroutinesSwing) }
    jvmToolchain(21)
    sourceSets.commonTest.dependencies {
        implementation(kotlin("test"))
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    }
    sourceSets.commonMain.dependencies {
        api(libs.compose.resources)
        implementation(libs.compose.runtime)
        implementation(libs.compose.ui)
        implementation(libs.compose.foundation)
        implementation(libs.compose.material3)
        implementation(libs.kotlinx.coroutinesCore)
    }
}
