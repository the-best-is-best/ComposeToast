pluginManagement {
    repositories { mavenCentral(); gradlePluginPortal() }
}

val nativeSource = file(providers.gradleProperty("tbib.composeNativeSource")
    .orElse("../../../ComposeNative-Hardened").get())
require(nativeSource.resolve("bridge").isDirectory) {
    "Set -Ptbib.composeNativeSource to the existing ComposeNative-Hardened checkout."
}
includeBuild(nativeSource.resolve("bridge"))
dependencyResolutionManagement {
    versionCatalogs {
        create("libs") { from(files("../gradle/libs.versions.toml")) }
    }
    repositories {
        exclusiveContent {
            forRepository { maven { url = uri(nativeSource.resolve("build/native-repository")) } }
            filter { includeGroup("local.composenative.hardened") }
        }
        maven("https://maven.bitsycore.com/releases") {
            content { includeGroupByRegex("com[.]bitsycore.*") }
        }
        mavenCentral()
        google()
    }
}
rootProject.name = "tbib-ComposeToast-Native"
include(":packages:composeToast")
project(":packages").projectDir = file("../packages")
project(":packages:composeToast").projectDir = file("../packages/composeToast")
