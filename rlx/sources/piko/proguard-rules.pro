# RLX: ProGuard rules of Piko's extensions (crimera/piko extensions/proguard-rules.pro) that Morphe's
# rules (extensions/proguard-rules.pro) do not have. Applied by rlx/settings.gradle.kts.

# Media3 and Guava retain descriptors for compile-time-only annotations after relocation.
-dontwarn app.morphe.extension.crimera.internal.google.errorprone.annotations.**
-dontwarn app.morphe.extension.crimera.internal.google.j2objc.annotations.**
-dontwarn javax.annotation.**
-dontwarn kotlin.annotations.jvm.**
-dontwarn org.checkerframework.**
