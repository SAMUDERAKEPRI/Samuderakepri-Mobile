# Audit Kesiapan Google Play Store — Samudera Kepri (`com.samuderakepri`)

Ringkasan pemeriksaan kelengkapan aplikasi **Samudera Kepri** (**Versi 2.0.3.0.0 / Build 6**, Target Android SDK **36 / Android 16**) untuk pendaftaran dan review **Google Play Store**.

---

## 1. Status Kelengkapan Saat Ini

### Sudah Lengkap & Siap
- **Identitas & Rilis:** `com.samuderakepri`, `versionName: 2.0.3.0.0`, `versionCode: 6`, target SDK `36` (Android 16).
- **Digital Asset Links:** `public/.well-known/assetlinks.json` sudah memuat `com.samuderakepri` dengan kedua SHA-256 resmi (`F2:40:8C:93:...` dan `83:2C:F9:51:...`) dan aktif di `https://mobile.samuderakepri.co.id/.well-known/assetlinks.json`.
- **PWA & Ikon Android:** `manifest.webmanifest`, `sw.js`, ikon `192x192`, `512x512`, dan `maskable 512x512` (menggunakan logo resmi Samudera Kepri) sudah ter-build di `dist/`.
- **AdMob & `app-ads.txt`:**
  - App ID: `ca-app-pub-9612998119666642~3855992597`
  - 4 Unit Iklan: `Banner_Atas_Header`, `Banner_Halaman_Depan`, `Native_Feed_Utama`, `Banner_Bawah_Postingan_AdMob`
  - `public/app-ads.txt` identik dengan `https://www.samuderakepri.co.id/app-ads.txt` dan tersedia sebagai cadangan di `https://mobile.samuderakepri.co.id/app-ads.txt`.
  - Tidak ada sisa ID/skrip AdSense lama dan tidak ada ID AdMob mentah yang tampil di UI.
- **Legalitas & Privasi di Aplikasi:** Tautan **Kebijakan Privasi** (`https://www.samuderakepri.co.id/privacy-policy/`), **Ketentuan Layanan** (`https://www.samuderakepri.co.id/terms-conditions/`), **Pedoman Media Siber** (`https://www.samuderakepri.co.id/pedoman-pemberitaan-media-siber/`), **Kontak Redaksi** (`https://www.samuderakepri.co.id/kontak/`), **Hak Cipta & Legalitas PSE Komdigi** (`014862.01/DJAI.PSE/07/2024`), serta **Lisensi Open-Source**.

---

## 2. Hal Penting yang Harus Diperhatikan Sebelum Submit ke Play Console

### A. Kepatuhan Kebijakan Pembayaran Google Play (*Play Payments Policy*) — Selesai Dirapikan
- Seluruh tombol pembayaran eksternal (`Buka Kunci via WhatsApp (Rp 2.000.000)`, `Dukung via GoPay`, `Verifikasi NFT Pass`) serta pemblokiran konten berbayar di dalam `src/screens/ArticleDetailScreen.tsx` **telah dihapus** dari versi aplikasi mobile Android.
- Pembaca aplikasi Android membaca artikel secara utuh tanpa transaksi eksternal di dalam aplikasi, sehingga aman dari penolakan *Google Play Payments Policy*.

### B. Yang Harus Dibangun di Mesin Lokal (Android Studio / Bubblewrap)
Lingkungan web ini tidak memiliki Android SDK/Gradle sehingga file `.aab` harus dikompilasi di mesin lokal:
1. **Format Wajib Play Store:** Build **Android App Bundle (`.aab`)** (bukan `.apk`), ditandatangani dengan keystore `.jks` alias `SAMUDERAKEPRI` dan diperiksa via `npm run verify:signing -- <file-keystore>.jks`.
2. **`AndroidManifest.xml` (Native Android / WebView):**
   - Pastikan `APPLICATION_ID` AdMob terpasang: `ca-app-pub-9612998119666642~3855992597`.
   - Tambahkan izin `com.google.android.gms.permission.AD_ID` (wajib untuk Target SDK 33–36 jika memakai AdMob).
   - Aktifkan **Google User Messaging Platform (UMP)** untuk persetujuan iklan (*consent*), dan hubungkan `@JavascriptInterface` `SamuderaAdMob.onSlotMounted(payload)` jika memakai WebView native.
   - Pastikan **tidak** memakai izin berbahaya yang tidak diperlukan (kamera, lokasi presisi, kontak, penyimpanan penuh).
3. **Salin `app-ads.txt` & `assetlinks.json` ke Domain Utama Website:**
   - Pastikan `https://www.samuderakepri.co.id/app-ads.txt` berisi `google.com, pub-9612998119666642, DIRECT, f08c47fec0942fa0` (sesuai URL Developer Website di Play Console).
   - Pastikan `https://www.samuderakepri.co.id/.well-known/assetlinks.json` juga identik jika aplikasi membuka tautan `samuderakepri.co.id` secara langsung.

---

## 3. Panduan Pengisian Formulir Play Console (App Content)
1. **Privacy Policy URL:** `https://www.samuderakepri.co.id/privacy-policy/`
2. **Ads Declaration:** Pilih **Yes, my app contains ads** (Google AdMob).
3. **News App Policy:** Deklarasikan sebagai **News App**, sertakan informasi kepemilikan penerbit (**PT Media Samudera Kepri**), alamat/kontak redaksi resmi, dan sumber pemberitaan (`samuderakepri.co.id`).
4. **Data Safety (Keamanan Data):**
   - Karena aplikasi saat ini tidak mewajibkan login/registrasi akun pengguna, nyatakan tidak mengumpulkan data akun/PII langsung, namun nyatakan pengumpulan otomatis oleh SDK pihak ketiga (**Google AdMob** & **Firebase Analytics**: *Device or other IDs / Advertising ID*, *App interactions*, dan *Diagnostics/Crash logs* untuk penayangan iklan & analitik).
5. **Target Audience:** Pilih **13+ / 18+** (berita umum & investigasi hukum, bukan aplikasi khusus anak-anak / *Designed for Families*).
6. **Aset Store Listing yang Perlu Disiapkan:**
   - Ikon 512×512 PNG (`public/pwa-512x512.png`)
   - Feature Graphic 1024×500 PNG (`public/assets/banner_samudera_official.png` jika resolusinya 1024×500)
   - Minimal 2–4 screenshot tampilan HP terbaru (`Beranda`, `Gelar Fakta`, `Detail Artikel`, `Profil`).

---

## 4. Cara Build `.aab` Cepat via Bubblewrap (Opsional jika Pakai TWA)
Jika Anda membungkus situs `https://mobile.samuderakepri.co.id` menggunakan TWA:
```bash
npm install -g @bubblewrap/cli
cd android-twa
bubblewrap build
```
Output `app-release-bundle.aab` siap diunggah ke **Google Play Console → Production / Internal Testing**.
