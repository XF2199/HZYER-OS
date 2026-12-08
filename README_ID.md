# HZYEROS for Android

**HZYEROS** adalah launcher Android native bergaya desktop Windows 10, dibuat sebagai proyek Hanzzy Dev. Aplikasi ini bukan Windows OS dan tidak menjalankan aplikasi Windows `.exe`.

## Fitur dalam source 1.0.0

- Terdaftar sebagai aplikasi Home/launcher Android dan dipaksa ke mode landscape.
- Desktop bergaya Windows 10 dengan wallpaper biru buatan sendiri.
- Taskbar dengan Start Menu, Search panel, tombol jendela aktif, jam, tanggal, Wi-Fi, dan baterai.
- Desktop shortcuts: This PC, Recycle Bin, File Explorer, Microsoft Edge, Chrome, dan Firefox. Taskbar dan Start Menu juga membuka browser internal.
- Jendela internal yang dapat dipindah, di-minimize, di-maximize/restore, di-resize, dan ditutup.
- Browser internal berbasis Android System WebView dengan address bar, back, forward, refresh, dan pencarian web. Antarmukanya bergaya Edge, tetapi bukan aplikasi Microsoft Edge dan tidak memakai engine Edge terpisah.
- File Explorer bergaya desktop dengan akses dokumen melalui Android Storage Access Framework/document picker.
- This PC menampilkan informasi model Android, baterai, dan kapasitas storage.
- All apps membaca aplikasi Android yang mengekspos launcher activity.
- Pintasan Chrome, Firefox, dan aplikasi Android lain membuka aplikasi native yang memang terpasang.
- Build APK debug dan GitHub Actions workflow.

## Batasan Android yang penting

Ada dua jenis jendela dalam proyek ini:

1. **Jendela internal launcher** — Browser WebView, File Explorer, This PC, All apps, Settings, dan Recycle Bin tampil sebagai jendela desktop yang bisa dipindah/diubah ukuran.
2. **Aplikasi Android eksternal** — Chrome, Firefox, Edge asli, WhatsApp, dan aplikasi lain tetap dijalankan oleh Android sebagai Activity masing-masing. Launcher meminta bounds jendela jika perangkat mengiklankan dukungan freeform window management. Android mengabaikan bounds tersebut bila perangkat tidak mendukung freeform/PiP. Jadi aplikasi pihak ketiga tidak bisa dipaksa masuk ke dalam jendela Compose milik launcher.

Pada perangkat Samsung yang menyediakan **Pop-up view**, pengguna dapat mencoba membuka aplikasi melalui Recents → ketuk ikon aplikasi → **Open in pop-up view**. Ketersediaannya mengikuti model, versi One UI, dan dukungan aplikasi. Fitur pop-up berasal dari sistem Samsung, bukan jendela palsu yang dibuat launcher.

## Persyaratan build

- Android Studio stabil.
- JDK 17.
- Android SDK Platform 36 dan Build Tools 36.x.
- Gradle 8.13 (diunduh otomatis oleh script proyek jika belum tersedia).
- Internet saat pertama kali build untuk mengunduh Gradle dan dependency Maven.

Project memakai Android Gradle Plugin 8.13.2, Kotlin 2.2.21, Compose BOM 2025.11.01, compileSdk 36, targetSdk 35, dan minSdk 26.

## Build APK di Windows

1. Ekstrak ZIP source.
2. Install Android Studio dan Android SDK Platform 36.
3. Buka Android Studio sekali, lalu lihat lokasi SDK dari **Tools → SDK Manager**.
4. Buat `local.properties` di folder utama project (sejajar `settings.gradle.kts`) dengan format berikut, sesuaikan lokasi SDK:

   ```properties
   sdk.dir=C:/Users/NAMA-USER/AppData/Local/Android/Sdk
   ```

5. Klik dua kali `BUILD_APK.bat`.
6. Jika berhasil, file `HZYEROS-debug.apk` muncul di folder utama.

## Build APK melalui GitHub Actions

1. Buat repository GitHub baru.
2. Upload seluruh isi folder `HZYEROS` ke repository (jangan upload folder pembungkus ZIP-nya).
3. Buka tab **Actions** dan aktifkan workflow bila diminta.
4. Jalankan **Build HZYEROS APK** melalui tombol **Run workflow**, atau push commit ke branch `main`.
5. Setelah workflow selesai, buka hasil run dan unduh artifact `HZYEROS-debug`.
6. Ekstrak artifact ZIP, lalu pasang `app-debug.apk` di HP.

## Mengaktifkan sebagai launcher di Samsung

1. Install APK dan buka sekali.
2. Buka **Settings → Apps → Choose default apps → Home app** (nama menu dapat berbeda pada versi One UI).
3. Pilih **HZYEROS**.
4. Putar perangkat ke landscape; launcher sudah meminta orientasi landscape.
5. Untuk kembali ke One UI Home, buka menu **Home app** yang sama dan pilih **One UI Home**.

## Catatan pengujian

Source ini sudah disusun sebagai proyek Android Gradle. APK belum berhasil dikompilasi atau diuji pada emulator/perangkat di lingkungan pembuatan file ini karena Android SDK dan akses unduh dependency tidak tersedia. Jalankan build melalui Android Studio atau GitHub Actions sebelum menganggap APK siap dipasang.
