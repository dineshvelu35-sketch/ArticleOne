# ArticleOne release shrinking rules.
# kotlinx.serialization ships its own consumer-rules.pro which keeps the
# generated serializers; nothing extra is required for our @Serializable
# model classes as long as they stay in the com.articleone.app.data.model
# package and are not renamed via reflection elsewhere.

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keep,includedescriptorclasses class com.articleone.app.**$$serializer { *; }
-keepclassmembers class com.articleone.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.articleone.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
