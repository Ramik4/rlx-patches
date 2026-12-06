android {
    namespace = "app.morphe.extension.instagram"

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    compileOnly(project(":extensions:piko-shared:library"))
    compileOnly(project(":extensions:instagram:stub"))
    compileOnly(libs.morphe.extensions.library)
    compileOnly(libs.annotation)
    compileOnly(libs.appcompat)

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.17")
    testImplementation(libs.appcompat)
    testImplementation(project(":extensions:piko-shared:library"))
    testImplementation(libs.morphe.extensions.library)
    testRuntimeOnly(project(":extensions:instagram:stub"))
}
