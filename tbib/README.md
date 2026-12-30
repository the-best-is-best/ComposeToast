# TBIB - ComposeToast

Compose toast state and shared UI with String and StringResource messages. Kotlin 2.4.21, Compose 1.13.0, JVM 21 and desktop Native targets Windows x64, Linux x64/arm64 and macOS arm64. Intel Macs use JVM.

## Build from source

For the opt-in Native build, use the existing ComposeNative-Hardened checkout beside this repository, or pass `-Ptbib.composeNativeSource=/path/to/ComposeNative-Hardened`. The default JVM-only build uses Gradle 9.5.1 and JDK 21 without the Native bridge. Enable desktop Native with `-Ptbib.nativeDesktop=true` and the Gradle 9.9.4 documented by the bridge; macOS Compose Native is experimental upstream; the existing bridge provides Native dependencies and the source-built Windows runtime. Follow its provisioning and distribution rules. A successful library build is not a visual or OS-runtime acceptance test. For Native linking, use the bridge sample setting `-Dorg.gradle.jvmargs="-Xmx3g -Dfile.encoding=UTF-8"` and `--max-workers=1` when working on a shared development machine.

For an Apple Silicon Mac-only build, use `-Ptbib.nativeMacOnly=true` with Gradle 9.5.1 and JDK 21. This enables only the official `macosArm64` Compose artifacts (experimental) alongside JVM, without requiring or applying Hardened. Do not combine it with `tbib.nativeDesktop`. Example: `gradle --no-daemon --max-workers=1 '-Dorg.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8' -Ptbib.nativeMacOnly=true :packages:composeToast:macosArm64Test`. On macOS, use an existing compatible Xcode SDK and Kotlin/Native 2.4.21.

## Compose Native composite builds

A Native consumer can include `tbib/native` as a Gradle composite build. This entry point enables all desktop Native targets while referencing the same `packages/composeToast` directory and version catalog as the JVM entry point. The consumer must provide the already verified ComposeNative-Hardened checkout; no Kotlin code is copied. For a regular JVM consumer, continue to include `tbib`.

```kotlin
includeBuild("../ComposeToast/tbib/native") {
    dependencySubstitution {
        substitute(module("org.github.tbib:composeToast")).using(project(":packages:composeToast"))
    }
}
```

The shared toast state exposes a read-only visibility flag and message text, accepts text or string resources, and ensures an earlier timer cannot hide a later notification. The Native host uses the same timer path.

## Native integration

The `desktopNativeMain` source set is defined once in Gradle and connects every enabled desktop Native target (including Mac-only mode) to the same host and adapters. The existing in-app `AdvToast` composables and states remain unchanged. The JVM `NativeShowToastCMP.show(message, type)` Swing behavior remains unchanged. A Native application must mount one `NativeToastHost` overlay in the root Compose window (as the last child of its root Box), optionally passing the app logo as an `ImageBitmap`. Native `NativeShowToastCMP.show(message, type)` routes to that shared host; it does not create a new OS process or Swing window. The most recent request replaces older requests. Before host mounting, only the latest request is retained, expires after its original SHORT/LONG duration, and a diagnostic warns once; it does not crash or show a stale notification. Mount exactly one host; its disposal stops drawing. Calls after mounting use the existing shared Compose toast UI.

The original parent project retains its platform APIs. TBIB code is MIT; preserve the ComposeNative-Hardened dependency notices and licensing separately.
