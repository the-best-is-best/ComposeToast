pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

val nativeDesktop = providers.gradleProperty("tbib.nativeDesktop").orElse("false").get().toBoolean()
val nativeMacOnly = providers.gradleProperty("tbib.nativeMacOnly").orElse("false").get().toBoolean()
require(!(nativeDesktop && nativeMacOnly)) { "Choose either tbib.nativeDesktop or tbib.nativeMacOnly." }
val nativeSource = file(providers.gradleProperty("tbib.composeNativeSource").orElse("../../ComposeNative-Hardened").get())
if (nativeDesktop) {
    require(nativeSource.resolve("bridge").isDirectory) { "Set -Ptbib.composeNativeSource to the existing ComposeNative-Hardened checkout." }
    includeBuild(nativeSource.resolve("bridge"))
}

dependencyResolutionManagement {
    repositories {
        if (nativeDesktop) {
            exclusiveContent {
                forRepository { maven { url = uri(nativeSource.resolve("build/native-repository")) } }
                filter { includeGroup("local.composenative.hardened") }
            }
            maven("https://maven.bitsycore.com/releases") {
                content { includeGroupByRegex("com[.]bitsycore.*") }
            }
        }
        mavenCentral()
        google()
    }
}

rootProject.name = "tbib-ComposeToast"
include(":packages:composeToast")
