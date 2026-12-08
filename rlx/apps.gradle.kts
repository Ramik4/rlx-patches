// RLX: build of the patches of the imported sources (apps/*, see rlx/sources.lock), applied from
// their build files. Their classes are bundled into the patches file by the patches project
// (rlx/patches.gradle.kts); Morphe Patcher and the Morphe patches library are provided there.

import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

val libs = the<VersionCatalogsExtension>().named("libs")
fun version(alias: String) = libs.findVersion(alias).get().requiredVersion

group = "app.rlx.apps"

configure<JavaPluginExtension> {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

configure<KotlinJvmProjectExtension> {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    // Provided by Morphe Patcher at patch time, or bundled by the patches project.
    "compileOnly"("app.morphe:morphe-patcher:${version("morphe-patcher")}")
    "compileOnly"("com.github.MorpheApp.smali:smali:${version("smali")}")
    "compileOnly"(libs.findLibrary("morphe-patches-library").get())
    "compileOnly"(libs.findLibrary("guava").get())
    "compileOnly"("com.github.REAndroid:ARSCLib:a28c6fb2a7")

    // The imported patches target apps whose oldest supported builds need Android 9 (Instagram)
    // and 10 (X), and are checked against that API, as Piko checks them.
    "signature"("com.toasttab.android:gummy-bears-api-29:0.15.0@signature")
}

// Only the main source set is bundled. The plugin classes are not on the class path of this script.
extensions.getByName("animalsniffer").withGroovyBuilder {
    "setSourceSets"(listOf(the<SourceSetContainer>()["main"]))
}

// Piko calls its own patches "Piko"; in RLX they are part of RLX and show its name, as the YouTube
// patches do. Credits are in NOTICE, README.md and the notices of the patches file.
tasks.named<ProcessResources>("processResources") {
    filesMatching("addresources/**/*.xml") {
        filter { line -> line.replace(Regex(">[^<]*<")) { it.value.replace("Piko", "RLX") } }
    }
}

// Patch code is checked against Android APIs before it is bundled.
tasks.named("jar") {
    dependsOn("animalsnifferMain")
}
