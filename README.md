# BELGO Android

Proyek WebView Android yang dibangun menjadi APK melalui GitHub Actions. Tidak perlu Android Studio di komputer Anda.

## Sebelum build
URL awal aplikasi diset ke `https://belgo.id/` sesuai permintaan. Aplikasi akan membuka halaman utama website BELGO.

## Upload ke GitHub
1. Buat repository baru bernama `belgo-driver-android`.
2. Upload seluruh ISI folder proyek ini ke repository (jangan upload ZIP sebagai satu file).
3. Pastikan branch bernama `main`.
4. Buka tab Actions dan aktifkan Actions jika diminta.
5. Pilih workflow "Build BELGO Driver APK", lalu klik Run workflow.
6. Setelah selesai, buka hasil workflow dan unduh Artifact `BELGO-Driver-APK`.
7. Ekstrak ZIP artifact, lalu instal `app-debug.apk` di HP Android.

## Fitur
JavaScript, DOM Storage, cookies, navigasi internal belgo.id, pemilih foto/dokumen, izin lokasi saat diminta situs, tombol Back Android.

## Catatan
APK debug untuk uji internal. Jika session masih terputus, kemungkinan perlu pemeriksaan cookie/session pada backend website (atribut Secure, SameSite, domain, dan konsistensi session).
