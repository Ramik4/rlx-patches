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

// Piko's settings keep Piko's name. The patch version line of its settings shows the Piko version the
// patches come from (rlx/sources.lock) with the RLX version, which Morphe fills in at patch time:
// "Patch version: Piko 3.12.0 · RLX 2.6.6" (Instagram, in every language), "Piko 3.12.0 · RLX 2.6.6" (X).
@Suppress("UNCHECKED_CAST")
val pikoVersion = ((groovy.json.JsonSlurper().parse(rootProject.file("rlx/sources.lock")) as Map<String, Any>)
    ["sources"] as Map<String, Map<String, Any>>)["piko"]!!["version"] as String
val patchVersionString = Regex("""(<string name="piko(_newx)?_patch_version"[^>]*>)(.*?)(?:Piko )?v?%s(.*?</string>)""")

tasks.named<ProcessResources>("processResources") {
    inputs.property("pikoVersion", pikoVersion)
    filesMatching("addresources/**/*.xml") {
        filter { line ->
            line.replace(patchVersionString) { m ->
                "${m.groupValues[1]}${m.groupValues[3]}Piko $pikoVersion · RLX %s${m.groupValues[4]}"
            }
        }
    }
}

// Patch code is checked against Android APIs before it is bundled.
tasks.named("jar") {
    dependsOn("animalsnifferMain")
}
