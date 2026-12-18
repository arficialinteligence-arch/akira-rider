# Akira Rider ProGuard Rules

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep class * extends dagger.hilt.android.HiltApplication

# Keep ViewModels
-keep class androidx.lifecycle.ViewModel
-keep class * extends androidx.lifecycle.ViewModel

# Keep Room entities and DAOs
-keep class com.akira.rider.core.data.model.** { *; }
-keep class com.akira.rider.core.data.db.** { *; }

# Keep Compose related
-keep class androidx.compose.** { *; }
-keep class kotlinx.coroutines.** { *; }

# Keep serialization
-keep class kotlinx.serialization.** { *; }
-keep class com.akira.rider.** { *; }

# Keep Bluetooth related
-keep class android.bluetooth.** { *; }

# Keep Location related
-keep class com.google.android.gms.location.** { *; }

# Keep WorkManager
-keep class androidx.work.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep OkHttp/Retrofit
-keep class okhttp3.** { *; }
-keep class retrofit2.** { *; }
-keep class com.squareup.moshi.** { *; }

# Keep Coil
-keep class coil.** { *; }

# Keep Material3
-keep class com.google.android.material.** { *; }

# Keep Accompanist
-keep class com.google.accompanist.** { *; }

# Suppress warnings
-dontwarn kotlinx.coroutines.**
-dontwarn androidx.compose.**
-dontwarn kotlinx.serialization.**
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-dontwarn com.squareup.moshi.**
-dontwarn coil.**
-dontwarn com.google.accompanist.**