-keep class com.chartr.app.** { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
