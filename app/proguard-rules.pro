# proguard-rules.pro
# Оставьте это пустым или добавьте правила, если будете включать обфускацию
-dontwarn android.nfc.**
-keep class android.nfc.** { *; }
