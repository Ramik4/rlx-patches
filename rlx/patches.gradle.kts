// RLX Patches build hook for the patches project, applied from patches/build.gradle.kts.
//
// RLX ships YouTube and YouTube Music only. The patches of other apps stay in the tree
// unchanged, so merges from Morphe never conflict, and are only left out of the build here.

/** Apps whose patches, strings and extension are left out of the bundle. */
val excludedApps = listOf("reddit")

the<SourceSetContainer>().named("main") {
    val kotlinSources = extensions.getByName("kotlin") as SourceDirectorySet
    excludedApps.forEach { app ->
        kotlinSources.exclude("app/morphe/patches/$app/**")
        resources.exclude(
            "addresources/*/$app/**",
            "addresources-json/*/$app.json",
            "extensions/$app.mpe",
        )
    }
}

// Patches of the imported sources (apps/*, rlx/sources.lock): Instagram and X from Piko. Their classes
// and resources are bundled into the patches file; the check of their Morphe versions runs first.
apply(from = rootProject.file("rlx/sources.gradle.kts"))

dependencies {
    "runtimeOnly"(project(":apps:instagram"))
    "runtimeOnly"(project(":apps:x"))
}

// The licences and notices of the imported sources travel with the patches file (their section 7b
// notices must be in every distribution): notices/<source>/LICENSE and NOTICE.
val rlxSourceNotices = tasks.register<Sync>("rlxSourceNotices") {
    description = "Bundles the licences and notices of the imported sources"
    from(rootProject.file("rlx/sources")) {
        include("*/LICENSE", "*/NOTICE")
    }
    into(layout.buildDirectory.dir("generated/rlx-notices/notices"))
}

the<SourceSetContainer>().named("main") {
    resources.srcDir(rlxSourceNotices.map { it.destinationDir.parentFile })
}

tasks.named("buildAndroid") {
    dependsOn(":apps:instagram:animalsnifferMain", ":apps:x:animalsnifferMain", ":apps:piko-common:animalsnifferMain")
}

// The extensions are added to the resources by the Morphe Gradle plugin; the patches file is
// the jar (.mpp), so filter it there too.
tasks.withType<Jar>().configureEach {
    excludedApps.forEach { app -> exclude("extensions/$app.mpe", "$app.mpe") }
}

// The bundle file is named rlx-patches-<version>.mpp. Test builds of the Build workflow set RLX_BUILD to the number
// of the run and are named rlx-patches-<version>-build<number>.mpp; the About entry shows the same version.
// Releases are built without it.
val rlxBuild = providers.environmentVariable("RLX_BUILD").orNull?.trim()?.takeIf { it.isNotEmpty() }
val rlxBuildSuffix = rlxBuild?.let { "build$it" }

tasks.withType<Jar>().configureEach {
    archiveBaseName.set("rlx-patches")
}
if (rlxBuildSuffix != null) {
    tasks.named<Jar>("jar") {
        archiveClassifier.set(rlxBuildSuffix)
    }
}

// Build information the RLX patches read while patching: the RLX version, the Morphe base
// version, rlx/defaults.json and the icon (patches-bundle.png). Bundled as resources under app/rlx/.
val rlxBuildInfo = tasks.register("rlxBuildInfo") {
    description = "Bundles the RLX build information and default settings"

    val rlxVersion = project.version.toString() + (rlxBuildSuffix?.let { "-$it" } ?: "")
    val morpheBaseVersion = project.extra["morpheBaseVersion"].toString()
    val defaults = rootProject.file("rlx/defaults.json")
    val icon = rootProject.file("patches-bundle.png")
    val output = layout.buildDirectory.dir("generated/rlx")

    inputs.property("rlxVersion", rlxVersion)
    inputs.property("morpheBaseVersion", morpheBaseVersion)
    inputs.file(defaults)
    inputs.file(icon)
    outputs.dir(output)

    doLast {
        val dir = output.get().asFile.resolve("app/rlx")
        dir.mkdirs()
        dir.resolve("build.properties").writeText(
            "rlxVersion=$rlxVersion\nmorpheBaseVersion=$morpheBaseVersion\n"
        )
        defaults.copyTo(dir.resolve("defaults.json"), overwrite = true)
        icon.copyTo(dir.resolve("icon.png"), overwrite = true)
    }
}

the<SourceSetContainer>().named("main") {
    resources.srcDir(rlxBuildInfo)
}

// Patches a stock YouTube APK with the patches Morphe Manager selects by default, with fingerprint validation:
// ./gradlew :patches:validateRlxApk -PrlxApk=/absolute/path/youtube.apk [-PrlxExtraPatches="Glass menus"]
//     [-PrlxOnly=true] [-PrlxApkOutput=/absolute/path/patched-unsigned.apk]
// With -PrlxOnly=true, only the extra patches (and their dependencies) are applied.
// Another app: -PrlxPackage=com.instagram.android (or com.twitter.android, com.google.android.apps.youtube.music).
tasks.register<JavaExec>("validateRlxApk") {
    description = "Applies the default RLX patches to a stock YouTube APK with fingerprint validation"
    group = "verification"
    dependsOn("testClasses", "jar")
    val sourceSets = project.the<SourceSetContainer>()
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("app.rlx.patches.RlxApkValidationKt")
    maxHeapSize = "6g"
    val bundle = tasks.named<Jar>("jar").flatMap { it.archiveFile }
    systemProperty("rlxOnly", providers.gradleProperty("rlxOnly").getOrElse("false"))
    systemProperty("rlxPackage", providers.gradleProperty("rlxPackage").getOrElse("com.google.android.youtube"))
    doFirst {
        val apk = providers.gradleProperty("rlxApk").orNull
            ?: throw GradleException("validateRlxApk requires -PrlxApk=/absolute/path/youtube.apk")
        setArgs(
            listOf(
                bundle.get().asFile.absolutePath,
                apk,
                providers.gradleProperty("rlxExtraPatches").getOrElse(""),
            ) + listOfNotNull(providers.gradleProperty("rlxApkOutput").orNull)
        )
    }
}

// The app version to patch for each app of the bundle, as Morphe recommends it (patches/build/rlx/recommended-versions.txt,
// "<package> <version>" per line), read by the Apps check workflow (.github/workflows/rlx-apps.yml).
tasks.register<JavaExec>("rlxRecommendedVersions") {
    description = "Writes the recommended version of each app of the patches file"
    group = "verification"
    dependsOn("testClasses", "jar")
    val sourceSets = project.the<SourceSetContainer>()
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("app.rlx.patches.RlxRecommendedVersionsKt")
    val bundle = tasks.named<Jar>("jar").flatMap { it.archiveFile }
    val output = layout.buildDirectory.file("rlx/recommended-versions.txt")
    outputs.file(output)
    doFirst {
        setArgs(listOf(bundle.get().asFile.absolutePath, output.get().asFile.absolutePath))
    }
}
