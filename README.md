# Shizuku Demo

Contoh aplikasi Android minimalis berbasis [Shizuku API](https://github.com/RikkaApps/Shizuku-API)
(versi `13.1.5`). Aplikasi ini bisa:

- Mengecek apakah service Shizuku sedang berjalan (`Shizuku.pingBinder()`).
- Meminta izin akses Shizuku ke pengguna.
- Menjalankan perintah shell dengan identitas shell/ADB (misal `id` dan `pm list packages`)
  lewat `Shizuku.newProcess()` (reflection).

## Build

Project ini **tidak menyertakan Gradle Wrapper** (`gradlew`) secara sengaja, karena proses
build utamanya dilakukan lewat GitHub Actions (lihat `.github/workflows/build.yml`) yang
menginstal Gradle sendiri lewat action `gradle/actions/setup-gradle`. Cukup push ke GitHub,
APK debug & release (unsigned) otomatis di-build dan bisa diunduh dari tab **Actions > Artifacts**.

Kalau ingin build lokal (di komputer dengan Android Studio/SDK terpasang), jalankan:

```
gradle wrapper --gradle-version 8.11.1
./gradlew assembleDebug
```

## Prasyarat di HP

1. Install aplikasi [Shizuku](https://shizuku.rikka.app/download/) dari Play Store/GitHub.
2. Aktifkan Shizuku (lewat Wireless Debugging di Android 11+, atau lewat ADB dari komputer).
3. Install & buka aplikasi `ShizukuDemo`, lalu tekan tombol **Minta Izin Shizuku**.

## Struktur

```
ShizukuDemo/
├── build.gradle                # Konfigurasi project level
├── settings.gradle
├── gradle.properties
├── app/
│   ├── build.gradle             # Konfigurasi app level + dependency Shizuku
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/shizukudemo/
│       │   ├── MainActivity.kt
│       │   └── ShizukuShellUtils.kt
│       └── res/...
└── .github/workflows/build.yml  # CI/CD GitHub Actions
```
