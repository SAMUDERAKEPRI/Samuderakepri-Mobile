package com.samuderakepri.data.model

import kotlinx.serialization.Serializable
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Serializable
data class Article(
    val id: String,
    val title: String,
    val excerpt: String,
    val content: String,
    val category: String,
    val categories: List<String> = listOf(category),
    val region: String,
    val imageUrl: String,
    val articleUrl: String,
    val author: String,
    val publishedLabel: String,
    val publishedTimestamp: Long,
    val readTimeMinutes: Int,
    val isHero: Boolean = false,
    val isInvestigative: Boolean = false,
    val isExclusive: Boolean = false,
    val isBookmarked: Boolean = false,
    val isCachedOffline: Boolean = true,
    val cachedAt: Long = System.currentTimeMillis(),
)

data class UserPreferences(
    val isDarkTheme: Boolean = false,
    val fontSizeScale: Float = 1.0f,
    val autoCacheOffline: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val hasGelarFaktaAccess: Boolean = false,
)

enum class MainTab {
    BERANDA,
    GELAR_FAKTA,
    TERSIMPAN,
    PROFIL,
}

data class SdkLicenseInfo(
    val name: String,
    val version: String,
    val license: String,
)

object NewsConstants {
    val NEWS_CATEGORIES = listOf(
        "Beranda",
        "Kabar Terkini",
        "Investigasi",
        "Politik & Pemerintahan",
        "Ekonomi & Bisnis",
        "Hukum & Kriminal",
        "Pendidikan",
        "Sosial & Masyarakat",
        "Maritim",
    )

    const val PACKAGE_NAME = "com.samuderakepri"
    const val VERSION_NAME = "2.0.3.0.0"
    const val VERSION_CODE = 6
    const val PSE_NUMBER = "014862.01/DJAI.PSE/07/2024"

    const val MOBILE_APP_URL = "https://mobile.samuderakepri.co.id"
    const val PORTAL_URL = "https://www.samuderakepri.co.id"
    const val PRIVACY_POLICY_URL = "https://www.samuderakepri.co.id/privacy-policy/"
    const val TERMS_OF_SERVICE_URL = "https://www.samuderakepri.co.id/terms-conditions/"
    const val CYBER_MEDIA_GUIDELINES_URL =
        "https://www.samuderakepri.co.id/pedoman-pemberitaan-media-siber/"
    const val EDITORIAL_CONTACT_URL = "https://www.samuderakepri.co.id/kontak/"
    const val REDAKSI_WHATSAPP_NUMBER = "6281276520021"

    val REDAKSI_WHATSAPP_URL: String = buildWhatsAppUrl(
        "Halo Redaksi Samudera Kepri, saya ingin berbagi informasi atau bertanya terkait pemberitaan."
    )

    fun buildWhatsAppUrl(message: String): String {
        val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.toString())
            .replace("+", "%20")
        return "https://wa.me/$REDAKSI_WHATSAPP_NUMBER?text=$encoded"
    }

    val SDK_LICENSES = listOf(
        SdkLicenseInfo("Jetpack Compose & Material 3", "Android SDK 36", "Apache License 2.0"),
        SdkLicenseInfo("Google Mobile Ads SDK (play-services-ads)", "24.1.0", "Google APIs Terms"),
        SdkLicenseInfo("OkHttp & Kotlinx Serialization", "4.12.0 / 1.8.1", "Apache License 2.0"),
        SdkLicenseInfo("Coil Compose & AndroidX DataStore", "2.7.0 / 1.1.7", "Apache License 2.0"),
        SdkLicenseInfo("AndroidX Browser (Custom Tabs)", "1.8.0", "Apache License 2.0"),
    )
}

object FirestoreLimits {
    val ID_PATTERN = Regex("^[a-zA-Z0-9_-]+$")
    const val MAX_ID_LENGTH = 128
    const val MAX_DISPLAY_NAME_LENGTH = 120
    const val MAX_EMAIL_LENGTH = 254
    const val MIN_FONT_SCALE = 0.8f
    const val MAX_FONT_SCALE = 1.5f
    const val MAX_TITLE_LENGTH = 300
    const val MAX_EXCERPT_LENGTH = 1000
    const val MAX_CATEGORY_LENGTH = 80
    const val MAX_REGION_LENGTH = 80
    const val MAX_URL_LENGTH = 1000
    const val MAX_AUTHOR_LENGTH = 120
    const val MAX_PUBLISHED_LABEL_LENGTH = 80
    const val MIN_READ_TIME = 1L
    const val MAX_READ_TIME = 120L

    fun sanitizeFirestoreId(rawId: String): String {
        val cleaned = rawId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(MAX_ID_LENGTH)
        return if (cleaned.isNotEmpty() && ID_PATTERN.matches(cleaned)) cleaned else "item_0"
    }

    fun clampString(value: String?, maxLength: Int, fallback: String = ""): String {
        val normalized = value?.trim().orEmpty()
        if (normalized.isEmpty()) return fallback.take(maxLength)
        return normalized.take(maxLength)
    }

    fun clampFontScale(value: Float): Float {
        return if (value.isFinite()) value.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE) else 1.0f
    }
}
