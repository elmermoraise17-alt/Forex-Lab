# Proguard rules for ForexLab - Minimal foundation
# No obfuscation for debug builds; release can be tightened later.

-keep class com.forexlab.app.ForexLabApplication { *; }
-keep class com.forexlab.ui.activities.MainActivity { *; }

# Keep AndroidX and Material components
-keep class androidx.appcompat.app.** { *; }
-keep class com.google.android.material.** { *; }
-keep class androidx.constraintlayout.** { *; }

-dontwarn androidx.**
-dontwarn com.google.android.material.**
-dontwarn androidx.constraintlayout.**