# R8 / ProGuard — Gayatri Japa release

-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# ---------- Kotlin / Parcelize ----------
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { <fields>; }
-keepclassmembers class **$creator { public static ** getInstance(); }

# ---------- Gson / JSON models ----------
-keepattributes Signature
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.shreeramarchakaru.ssdyysbsklbgapp.data.models.** { *; }
-keep class com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.** { *; }
-keep class com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker.Record { *; }

# Firebase RTDB getValue / setValue POJOs (R8 strips properties → DatabaseException)
-keep class com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.** { *; }
-keepclassmembers class com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard.** {
    <init>();
    <fields>;
    *** get*();
    void set*(***);
}

# ---------- Room ----------
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# ---------- Firebase ----------
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# ---------- Google Drive API client ----------
-keep class com.google.api.services.drive.** { *; }
-keep class com.google.api.client.** { *; }
-dontwarn com.google.api.client.**

# ---------- OkHttp / Okio ----------
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }

# ---------- Glide ----------
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { *; }
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-dontwarn com.bumptech.glide.load.resource.bitmap.VideoDecoder

# ---------- Navigation / Safe Args ----------
-keep class * extends androidx.navigation.Navigator
-keepnames class androidx.navigation.fragment.NavHostFragment

# ---------- Data Binding / View Binding ----------
-keep class * extends androidx.databinding.DataBinderMapper
-keep class **.DataBinderMapperImpl { *; }
-keep class **.BR { *; }
-keepclassmembers class ** {
  *** set*(***);
  *** get*();
}

# ---------- Enums used in RTDB / SharedPref ----------
-keepclassmembers enum * {
  public static **[] values();
  public static ** valueOf(java.lang.String);
}

# ---------- Keep Application / FCM entry points ----------
-keep class com.shreeramarchakaru.ssdyysbsklbgapp.HSVJApplication { *; }
-keep class com.shreeramarchakaru.ssdyysbsklbgapp.firebase.AppFirebaseMessagingService { *; }
-keep class * extends com.google.firebase.messaging.FirebaseMessagingService { *; }
