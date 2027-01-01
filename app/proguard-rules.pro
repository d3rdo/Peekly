# keep rules for peekly
-keep class haruki.peekly.model.** { *; }
-keepattributes Signature, InnerClasses, EnclosingMethod

# room
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }

# kotlinx.serialization
-keep class kotlinx.serialization.** { *; }

# go (gomobile)
-keep class go.** { *; }
-keep class mobile.** { *; }

# strip log.d in release (pii)
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int d(java.lang.String, java.lang.String);
    public static java.lang.String getStackTraceString(java.lang.Throwable);
}
