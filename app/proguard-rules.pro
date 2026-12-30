# Add project specific ProGuard rules here.
# Preserves line numbers for readable crash stack traces in release builds.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Required for Kotlin metadata, annotations, generics, and Firestore deserialization
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Keep classes & members annotated with @Keep (all 11 Firestore models)
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Preserve Firestore data models and reflection annotations
-keep class com.example.model.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
    @com.google.firebase.firestore.PropertyName *;
    @com.google.firebase.firestore.IgnoreExtraProperties *;
    @com.google.firebase.firestore.Exclude *;
}

# Preserve Firebase Auth & Google Credential Manager / Google ID Token classes
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class androidx.credentials.** { *; }
-dontwarn com.google.errorprone.annotations.**

# Preserve Media3 / ExoPlayer & foreground service entry points
-keep class com.example.media.AudioPlaybackService { *; }
-keep class com.example.util.AzanAlarmReceiver { *; }
-keep class androidx.media3.session.** { *; }
-dontwarn androidx.media3.**

# OkHttp optional dependency warnings
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
