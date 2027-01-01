# Dairy Sathi ProGuard / R8 baseline keep rules (Step 004 / Phase 01)
# Keep rules are staged here ahead of R8 activation in Phase 46 Step 271.

# --- Room Database & Entities ---
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# --- Kotlinx Serialization routes & DTOs ---
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.vghost.dairysathiapp.**$$serializer { *; }
-keepclassmembers class com.vghost.dairysathiapp.** {
    *** Companion;
}
-keepclasseswithmembers class com.vghost.dairysathiapp.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# --- Retrofit interfaces (when added in Track 04+) ---
-keepattributes Signature, Exceptions
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# --- BYOS Media & Firestore models (snake_case fields + no-arg ctors) ---
-keepclassmembers class com.vghost.dairysathiapp.data.** {
    public <init>();
}
-keep class com.vghost.dairysathiapp.data.local.entity.** { *; }

# --- PDFBox Android font/resource loading (when added in Track 07+) ---
-dontwarn com.tom_roush.pdfbox.**
-keep class com.tom_roush.pdfbox.** { *; }
-dontwarn org.apache.commons.logging.**
