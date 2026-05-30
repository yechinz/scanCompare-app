# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# ========== ML Kit Barcode Scanning ==========
-keep class com.google.mlkit.vision.barcode.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode.** { *; }
-dontwarn com.google.mlkit.vision.barcode.**

# ========== CameraX ==========
-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

# ========== 保留自定义 View ==========
-keep class com.yc.codecompare.BurstAnimationView { *; }

# ========== 保留行号信息（便于排查崩溃） ==========
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
