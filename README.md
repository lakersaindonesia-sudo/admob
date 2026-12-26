# AdMob Banner & Interstitial Dashboard (Android)

Semua ID AdMob Anda sudah terpasang:
- **App ID** (`AndroidManifest.xml`): `ca-app-pub-2522137776939124~6394895521`
- **Banner Ad Unit ID**: `ca-app-pub-2522137776939124/2630589538`
- **Interstitial Ad Unit ID**: `ca-app-pub-2522137776939124/8254772104`

SDK: `com.google.android.gms:play-services-ads:25.6.0` (Kotlin `2.3.0`, `minSdk 24`, `compileSdk 36`).

## Cara Build menjadi APK

### Opsi 1: Otomatis via GitHub Actions (Tanpa Android Studio)
1. Ekstrak file ZIP ini dan upload isi folder `AdMobBannerDashboard` ke repository GitHub Anda.
2. Buka tab **Actions** -> pilih workflow **Build Android APK** -> klik **Run workflow** (otomatis berjalan juga saat `git push`).
3. Setelah selesai, unduh file **`AdMobBannerDashboard-debug-apk`** (`app-debug.apk`).

### Opsi 2: Menggunakan Android Studio
1. Ekstrak ZIP, lalu buka folder `AdMobBannerDashboard` di Android Studio.
2. Tunggu Gradle Sync selesai.
3. Klik menu **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. File APK tersedia di `app/build/outputs/apk/debug/app-debug.apk`.
