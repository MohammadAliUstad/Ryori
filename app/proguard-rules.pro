# R8 rules for Ryori's release build.
# Libraries (kotlinx.serialization, Ktor, Room, Koin, Coil, Lottie, Navigation, Compose)
# ship their own consumer rules; only app-specific additions live here.

# --- Crash reports -------------------------------------------------------------------------
# Keep line numbers so deobfuscated stack traces point at the right line,
# and hide the original source file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep annotation/generic metadata used by kotlinx.serialization and Room
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# --- Strip logging from release ------------------------------------------------------------
# Timber is only planted in debug builds; removing the calls also drops the log strings.
-assumenosideeffects class timber.log.Timber {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
    public static *** wtf(...);
}
-assumenosideeffects class timber.log.Timber$Forest {
    public *** v(...);
    public *** d(...);
    public *** i(...);
    public *** w(...);
    public *** e(...);
    public *** wtf(...);
}
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# --- Ktor ----------------------------------------------------------------------------------
# Ktor's coroutine internals use atomic field updaters on volatile fields.
-keepclassmembers class io.ktor.** { volatile <fields>; }
# Optional JVM-only classes Ktor references but Android doesn't have.
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**
-dontwarn io.ktor.util.debug.**

# --- kotlinx.serialization -----------------------------------------------------------------
# Covered by the library's bundled rules; keep companion serializers of app models as a
# safety net for serializers looked up at runtime (e.g. type-safe navigation routes).
-keepclassmembers @kotlinx.serialization.Serializable class com.yugentech.ryori.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
