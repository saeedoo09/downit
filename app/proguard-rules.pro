# Release shrinking and renaming (R8).
#
# Class names are renamed in release builds. Line numbers are kept and the
# mapping file is attached to each GitHub release (mapping-<version>.txt), so a
# crash report from the app can be turned back into real names with R8 retrace.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

#noinspection ShrinkerUnresolvedReference

# yt-dlp / FFmpeg / aria2c bindings: JNI and Jackson reflection inside the library.
-keep class com.yausername.** { *; }
-keep class org.apache.commons.compress.archivers.zip.** { *; }

# kotlinx.serialization: keep the `Companion` field of serializable classes,
# so serializers aren't looked up through `getDeclaredClasses`.
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

# Keep `serializer()` on companion objects (default and named) of serializable classes.
-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep `INSTANCE.serializer()` of serializable objects.
-if @kotlinx.serialization.Serializable class ** {
    public static ** INSTANCE;
}
-keepclassmembers class <1> {
    public static <1> INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}

# @Serializable and @Polymorphic are read at runtime for polymorphic serialization.
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
