// RLX: Piko's patch-side libraries, piko-patches-library (settings DSL, resolver helpers and Piko's
// addResources patch) and morphe-bytecode, imported by rlx/scripts/import_source.py (rlx/sources.lock).
// This build file is RLX's: the upstream build files are not imported.

plugins {
    kotlin("jvm")
    // Fails the build if patch code uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

apply(from = rootProject.file("rlx/apps.gradle.kts"))
