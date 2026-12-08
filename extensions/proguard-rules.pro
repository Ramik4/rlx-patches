-dontobfuscate
-dontoptimize
-keepattributes *
-keep class app.morphe.** {
  *;
}
# Guava comes in whole with androidx.javascriptengine and is left to shrinking.
-keep class com.google.protobuf.** {
  *;
}
-keep class com.google.gson.** {
  *;
}
# RLX: RLX extension code, see rlx/README.md.
-keep class app.rlx.** {
  *;
}
-dontwarn java.lang.reflect.AnnotatedType
-dontwarn javax.lang.model.element.Modifier
