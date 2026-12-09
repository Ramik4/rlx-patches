// RLX: settings of the imported sources (rlx/sources.lock), applied from settings.gradle.kts.
//
// The extensions of the sources are in extensions/ and are found by the Morphe settings plugin.
// Their patches are built by the projects in apps/, which are included here.

include(":apps:piko-common", ":apps:instagram", ":apps:x")

dependencyResolutionManagement {
    versionCatalogs {
        // Libraries of the imported extensions that Morphe's catalog (gradle/libs.versions.toml)
        // does not have, so their build files build unchanged. Added to the catalog Gradle reads from it.
        create("libs") {
            library("appcompat", "androidx.appcompat:appcompat:1.7.1")
            version("media3", "1.11.0")
            library("media3-muxer", "androidx.media3", "media3-muxer").versionRef("media3")
            library("media3-extractor", "androidx.media3", "media3-extractor").versionRef("media3")
            plugin("shadow", "com.gradleup.shadow").version("9.6.1")
        }
    }
}

// The Media3 copy of Piko's shared extension is relocated with Shadow, whose classes its build file
// uses without applying the plugin: the plugin is on the class path of every project.
gradle.rootProject {
    buildscript {
        repositories {
            gradlePluginPortal()
        }
        dependencies {
            classpath("com.gradleup.shadow:shadow-gradle-plugin:9.6.1")
        }
    }
}

// Piko's extensions need these keep and dontwarn rules besides Morphe's (extensions/proguard-rules.pro).
gradle.beforeProject {
    if (path in listOf(":extensions:instagram", ":extensions:newx", ":extensions:piko-shared")) {
        // The Android plugin classes are not on the class path of this script: configured dynamically.
        pluginManager.withPlugin("com.android.application") {
            val buildTypes = extensions.getByName("android").withGroovyBuilder { "getBuildTypes"() }!!
            val release = buildTypes.withGroovyBuilder { "getByName"("release") }!!
            release.withGroovyBuilder { "proguardFile"(rootDir.resolve("rlx/sources/piko/proguard-rules.pro")) }
        }
    }
}
