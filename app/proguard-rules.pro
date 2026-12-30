# Alışveriş Listem v3.2 ProGuard/R8 kuralları
-keepattributes *Annotation*
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**
-keep class com.google.mlkit.vision.text.** { *; }
