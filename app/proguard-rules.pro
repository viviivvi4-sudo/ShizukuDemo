# Aturan ProGuard/R8 khusus project ini.
# minifyEnabled saat ini false, tapi rule ini disiapkan untuk jaga-jaga
# kalau nanti kamu mengaktifkan shrink/obfuscate pada build release.

-keep class rikka.shizuku.** { *; }
-keep interface rikka.shizuku.** { *; }
-dontwarn rikka.shizuku.**
