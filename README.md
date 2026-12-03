# Samudera Kepri — Native Android Application

Aplikasi berita resmi **PT Media Samudera Kepri** (`com.samuderakepri`) yang dibangun ulang secara native menggunakan **Kotlin** dan **Jetpack Compose (Material 3)**.

## Fitur Utama

- **Splash Screen & Adaptive Icon (`SplashScreen`)**: Layar pembuka animasi 2 detik dengan gradasi kuning-oranye (`#FCD34D` → `#FB923C`), simbol S Samudera Kepri, tipografi tegas `#1E3A8A`, loading bar, dan transisi cross-fade otomatis pada 2,5 detik ke beranda.
- **Beranda (`HomeScreen`)**: Masthead berita dengan tanggal lokal Indonesia, bilah kategori horizontal (`Beranda`, `Kabar Terkini`, `Investigasi`, `Politik & Pemerintahan`, `Ekonomi & Bisnis`, `Hukum & Kriminal`, `Pendidikan`, `Sosial & Masyarakat`, `Maritim`), pencarian langsung, berita utama (*Hero*), *Pull-to-Refresh*, integrasi WordPress REST API (`www.samuderakepri.co.id`) + fallback RSS & cache offline, penanganan error yang jelas, serta slot AdMob native & adaptive banner (`AdsConfig.kt`).
- **Gelar Fakta (`GelarFaktaScreen`)**: Rubrik gelap khusus laporan investigasi mendalam, dokumen publik, dan kanal pengaduan publik langsung ke redaksi via WhatsApp.
- **Tersimpan (`SavedScreen`)**: Manajemen daftar artikel bertanda (*bookmark*) dan seluruh cache berita offline agar tetap dapat dibaca tanpa koneksi internet.
- **Baca Artikel (`ArticleDetailScreen`)**: Tampilan baca dengan bilah progres gulir, tipografi *Merriweather* + *Plus Jakarta Sans*, dukungan skala ukuran font (`Kecil`, `Normal`, `Besar`), *drop-cap*, bagikan berita, tanggapi via WhatsApp, dan buka artikel web asli.
- **Portal Web (`WebPortalScreen`)**: Peramban *in-app* berbasis Android `WebView` dengan fallback error informatif dan tombol Chrome Custom Tabs / peramban eksternal.
- **Profil & Sinkronisasi Cloud (`ProfileScreen`)**: Pengaturan tema gelap/terang, ukuran teks, cache offline otomatis, notifikasi, dukungan Rewarded Ad opsional, legalitas PSE Komdigi & lisensi SDK, serta masuk dengan **Google Sign-In (Jetpack Credential Manager)** untuk menyinkronkan preferensi dan artikel tersimpan melalui **Firebase Auth** dan **Cloud Firestore**.
