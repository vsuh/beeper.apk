# Keep Gson data classes (used for config.json deserialization via reflection)
-keep class com.beeper.vscraft.BeeperConfig { *; }

# Keep Gson itself
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
