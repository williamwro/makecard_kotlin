# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# ProGuard rules for Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }
-dontwarn retrofit2.**
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# ProGuard rules for OkHttp
-keepattributes Signature
-keepattributes *Annotation*
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

# ProGuard rules for GSON
-keep class com.google.gson.** { *; }
-keep class br.com.makecard.** { *; } # Keep your model classes if they are in this package
-keepattributes Signature
-keepattributes *Annotation*

# ProGuard rules for Jackson
-keep class com.fasterxml.jackson.** { *; }
-dontwarn com.fasterxml.jackson.**

# ProGuard rules for Volley
-keep class com.android.volley.** { *; }
-dontwarn com.android.volley.**

# ProGuard rules for Material Drawer
-keep class com.mikepenz.** { *; }
-dontwarn com.mikepenz.**

# ProGuard rules for Room
-keep class * extends androidx.room.RoomDatabase
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# ProGuard rules for Firebase
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# ProGuard rules for ZXing
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# ProGuard rules for Google Places
-dontwarn com.google.android.libraries.places.**
-keep class com.google.android.libraries.places.** { *; }

# General
-dontwarn j$.util.function.Consumer$-CC
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
