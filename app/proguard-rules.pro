# VokaLab R8 / ProGuard kuralları

# Firestore ve Gson veri modellerini koru
-keep class com.vokalab.app.model.** { *; }
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Retrofit arayüzleri
-keepattributes Exceptions
-keep class com.vokalab.app.data.remote.** { *; }

# Gson TypeToken koruması
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
