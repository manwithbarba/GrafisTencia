# ProGuard / R8 rules for GrafisTencia

# Keep Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep data DTOs
-keep class com.grafistencia.data.dto.** { *; }

# Keep domain models
-keep class com.grafistencia.domain.model.** { *; }
