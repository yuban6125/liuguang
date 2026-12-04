# Keep kotlinx.serialization classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.shiningmemory.cards.**$$serializer { *; }
-keepclassmembers class com.shiningmemory.cards.** {
    *** Companion;
}
-keepclasseswithmembers class com.shiningmemory.cards.** {
    kotlinx.serialization.KSerializer serializer(...);
}
