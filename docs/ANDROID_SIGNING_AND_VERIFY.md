# Panduan Verifikasi Signing Key (.jks) & SHA-256 — Samudera Kepri

Dokumen ini menjadi referensi resmi verifikasi sertifikat penandatanganan rilis Android untuk aplikasi **Samudera Kepri** (**Versi 2.0.3.0.0 (Build 6)**).

## 1. Identitas Signing Key Resmi
- **Package Name:** `com.samuderakepri`
- **Key Alias:** `SAMUDERAKEPRI`
- **SHA-256 Terdaftar:** `F2:40:8C:93:E2:4F:0E:68:B2:47:1C:91:BE:F1:61:B3:78:CE:BD:FC:1B:B4:5A:ED:99:D4:44:06:E4:86:24:8E`
- **SHA-256 Terverifikasi:** `83:2C:F9:51:CC:3F:13:9A:8F:EC:06:65:E7:E4:76:9F:68:1F:33:EC:F5:81:94:C8:3A:5D:BB:DA:0F:9D:2F:06`

## 2. Perintah Verifikasi File `.jks` Lokal
Jalankan perintah berikut secara lokal pada mesin pengembang untuk memeriksa sidik jari SHA-256 dari file keystore Anda:

```bash
keytool -list -v -keystore <file-keystore>.jks -alias SAMUDERAKEPRI
```

Atau gunakan skrip pemeriksa proyek untuk mencocokkan file `.jks` lokal sekaligus memeriksa konsistensi `public/.well-known/assetlinks.json`:

```bash
npm run verify:signing -- <file-keystore>.jks
```

Tanpa argumen file `.jks`, skrip akan memverifikasi konfigurasi Digital Asset Links (`com.samuderakepri`) dan menampilkan perintah `keytool` yang harus dijalankan secara lokal:

```bash
npm run verify:signing
```

## 3. Catatan Keamanan
- **Jangan pernah** menaruh file `.jks`, `.keystore`, `keystore.properties`, maupun password keystore ke dalam kode sumber atau repositori publik.
- Pastikan seluruh file `.jks` dan `.keystore` tetap berada di penyimpanan lokal aman dan dikecualikan melalui `.gitignore`.
