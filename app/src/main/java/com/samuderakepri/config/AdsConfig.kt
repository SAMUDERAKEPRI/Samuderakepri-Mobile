package com.samuderakepri.config

/**
 * Konfigurasi terpusat Google Mobile Ads (AdMob) untuk Samudera Kepri.
 */
object AdsConfig {
    const val AD_APP_ID = "ca-app-pub-9612998119666642~3855992597"

    // Banner Atas Header
    const val BANNER_HEADER_UNIT_ID = "ca-app-pub-9612998119666642/1298915311"

    // Banner_Halaman_Depan (Adaptive Banner Beranda)
    const val BANNER_HOME_BOTTOM_UNIT_ID = "ca-app-pub-9612998119666642/5559008389"

    // Banner_Bawah_Postingan_AdMob (Banner Bawah Artikel)
    const val BANNER_ARTICLE_FOOTER_UNIT_ID = "ca-app-pub-9612998119666642/6913673842"

    // Native_Feed_Utama (Native Advanced di Feed Utama)
    const val NATIVE_FEED_UNIT_ID = "ca-app-pub-9612998119666642/3529283409"

    // Opsional: isi dengan Ad Unit ID produksi jika ingin mengaktifkan Interstitial / Rewarded
    const val INTERSTITIAL_UNIT_ID = ""
    const val REWARDED_UNIT_ID = ""

    // Frequency cap Interstitial: maksimal 1x per sesi dan baru muncul setelah N pembukaan artikel
    const val INTERSTITIAL_AFTER_ARTICLE_OPENS = 3
}
