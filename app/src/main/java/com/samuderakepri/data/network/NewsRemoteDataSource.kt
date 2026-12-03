package com.samuderakepri.data.network

import android.text.Html
import com.samuderakepri.data.model.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.max

class NewsRemoteDataSource {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var wpCategoryCache: Map<String, Int> = emptyMap()

    suspend fun fetchWordPressArticles(category: String): List<Article> = withContext(Dispatchers.IO) {
        val isAll = category.isBlank() || category == "Beranda" || category == "Kabar Terkini"
        var categoryIds: List<Int> = emptyList()
        if (!isAll) {
            val map = ensureWpCategories()
            categoryIds = findMatchingWpCategoryIds(category, map)
        }

        val perPage = if (categoryIds.isNotEmpty()) 25 else 30
        val baseUrl = "$WP_BASE/wp-json/wp/v2/posts?_embed&per_page=$perPage"
        val url = if (categoryIds.isNotEmpty()) {
            "$baseUrl&categories=${categoryIds.joinToString(",")}"
        } else {
            baseUrl
        }

        var lastError: Throwable? = null
        val jsonResult = runCatching { executeGet(url) }
        val bodyText = jsonResult.getOrNull()
        lastError = jsonResult.exceptionOrNull()

        if (bodyText != null) {
            val parsed = parseWordPressPostsJson(
                jsonText = bodyText,
                forcedCategory = if (!isAll && categoryIds.isNotEmpty()) category else null,
                allowHero = categoryIds.isEmpty(),
            )
            if (parsed.isNotEmpty()) {
                return@withContext parsed
            }
        }

        if (isAll) {
            val rssResult = runCatching { executeGet("$WP_BASE/feed/") }
            val rssText = rssResult.getOrNull()
            if (rssText != null) {
                val rssParsed = parseRssXml(rssText)
                if (rssParsed.isNotEmpty()) {
                    return@withContext rssParsed
                }
            } else if (lastError == null) {
                lastError = rssResult.exceptionOrNull()
            }
        }

        throw IllegalStateException(mapFriendlyError(lastError))
    }

    private fun executeGet(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/json, application/xml;q=0.9, */*;q=0.8")
            .get()
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) {
                throw HttpStatusException(res.code)
            }
            return res.body?.string() ?: throw IOException("Respons kosong dari server")
        }
    }

    private fun mapFriendlyError(err: Throwable?): String = when (err) {
        is HttpStatusException -> when (err.code) {
            403 -> "Akses ke server berita ditolak (HTTP 403). Silakan coba lagi sebentar."
            404 -> "Sumber berita tidak ditemukan (HTTP 404)."
            in 500..599 -> "Server portal berita sedang sibuk (HTTP ${err.code})."
            else -> "Gagal memuat berita (HTTP ${err.code})."
        }
        is SocketTimeoutException -> "Waktu koneksi habis. Periksa jaringan Anda lalu coba lagi."
        is UnknownHostException -> "Server www.samuderakepri.co.id tidak terjangkau."
        else -> "Gagal memuat berita terbaru dari samuderakepri.co.id. Menampilkan cache lokal."
    }

    private class HttpStatusException(val code: Int) : IOException("HTTP $code")

    private fun ensureWpCategories(): Map<String, Int> {
        if (wpCategoryCache.isNotEmpty()) return wpCategoryCache
        return try {
            val text = executeGet("$WP_BASE/wp-json/wp/v2/categories?per_page=50")
            val arr = JSONArray(text)
            val map = mutableMapOf<String, Int>()
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val id = item.optInt("id", -1)
                if (id <= 0) continue
                val slug = item.optString("slug", "").lowercase(Locale.ROOT)
                val name = cleanHtml(item.optString("name", "")).lowercase(Locale.ROOT)
                if (slug.isNotEmpty()) map[slug] = id
                if (name.isNotEmpty()) map[name] = id
            }
            wpCategoryCache = map
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun findMatchingWpCategoryIds(categoryName: String, map: Map<String, Int>): List<Int> {
        val keywordsMap = mapOf(
            "Investigasi" to listOf("investigasi", "gelar-fakta", "gelar fakta"),
            "Politik & Pemerintahan" to listOf("politik-pemerintahan", "politik", "pemerintahan", "nasional"),
            "Ekonomi & Bisnis" to listOf("ekonomi-maritim", "investasi-saham", "ekonomi-bisnis", "ekonomi", "bisnis"),
            "Hukum & Kriminal" to listOf("hukum-kriminal", "hukum", "kriminal"),
            "Pendidikan" to listOf("pendidikan", "kegiatan-sekolah", "edukasi"),
            "Sosial & Masyarakat" to listOf("lingkungan-dan-sosial", "sejarah-budaya", "sosial-masyarakat", "sosial"),
            "Maritim" to listOf("ekonomi-maritim", "transportasi", "maritim", "kelautan", "perikanan"),
        )
        val keywords = keywordsMap[categoryName] ?: emptyList()
        val ids = linkedSetOf<Int>()
        for (kw in keywords) {
            map[kw]?.let { ids.add(it) }
            for ((key, id) in map) {
                if (key.contains(kw)) {
                    ids.add(id)
                }
            }
        }
        return ids.toList()
    }

    private fun parseWordPressPostsJson(
        jsonText: String,
        forcedCategory: String?,
        allowHero: Boolean,
    ): List<Article> {
        val posts = JSONArray(jsonText)
        val now = System.currentTimeMillis()
        val result = mutableListOf<Article>()

        for (index in 0 until posts.length()) {
            val obj = posts.optJSONObject(index) ?: continue
            val rawId = obj.optLong("id", index.toLong())
            val id = "wp-$rawId"
            val title = cleanHtml(obj.optJSONObject("title")?.optString("rendered", "").orEmpty())
            if (title.isBlank()) continue

            val excerpt = cleanHtml(obj.optJSONObject("excerpt")?.optString("rendered", "").orEmpty())
            val rawContent = obj.optJSONObject("content")?.optString("rendered", "").orEmpty()
            val content = cleanHtmlParagraphs(rawContent).ifBlank { excerpt }
            val link = obj.optString("link", WP_BASE).ifBlank { WP_BASE }
            val dateStr = obj.optString("date_gmt", "").ifBlank { obj.optString("date", "") }
            val timestamp = parseIsoDate(dateStr) ?: now

            val embedded = obj.optJSONObject("_embedded")
            val authorName = embedded?.optJSONArray("author")?.optJSONObject(0)
                ?.optString("name", "")?.trim()?.takeIf { it.isNotEmpty() }
                ?: "Redaksi Samudera Kepri"

            val media = embedded?.optJSONArray("wp:featuredmedia")?.optJSONObject(0)
            val sizes = media?.optJSONObject("media_details")?.optJSONObject("sizes")
            val featuredUrl = media?.optString("source_url", "").orEmpty()
                .ifBlank { sizes?.optJSONObject("large")?.optString("source_url", "").orEmpty() }
                .ifBlank { sizes?.optJSONObject("medium_large")?.optString("source_url", "").orEmpty() }
                .ifBlank { sizes?.optJSONObject("full")?.optString("source_url", "").orEmpty() }
            val imageUrl = normalizeSiteImageUrl(featuredUrl).ifBlank { extractFirstImageUrl(rawContent) }

            val wpCategories = mutableListOf<String>()
            val terms = embedded?.optJSONArray("wp:term")
            if (terms != null) {
                for (g in 0 until terms.length()) {
                    val group = terms.optJSONArray(g) ?: continue
                    for (t in 0 until group.length()) {
                        val term = group.optJSONObject(t) ?: continue
                        val tax = term.optString("taxonomy", "")
                        if (tax == "category" || tax == "post_tag") {
                            val name = cleanHtml(term.optString("name", ""))
                            if (name.isNotBlank() && !name.equals("uncategorized", ignoreCase = true)) {
                                wpCategories.add(name)
                            }
                        }
                    }
                }
            }

            val normalizedCategory = forcedCategory
                ?: resolveBestCategory(wpCategories, "$title $excerpt")
            val categories = collectArticleCategories(wpCategories, normalizedCategory, forcedCategory)
            val isInvestigative = wpCategories.any {
                val lower = it.lowercase(Locale.ROOT)
                lower.contains("investigasi") || lower.contains("gelar fakta") || lower.contains("hukum")
            } || normalizedCategory == "Investigasi" || normalizedCategory == "Hukum & Kriminal" ||
                Regex("investigasi|gelar fakta|bpk", RegexOption.IGNORE_CASE).containsMatchIn(title)

            val wordCount = content.split(Regex("\\s+")).count { it.isNotBlank() }
            val readTimeMinutes = max(2, wordCount / 180 + 1)

            result.add(
                Article(
                    id = id,
                    title = title,
                    excerpt = excerpt.ifBlank { content.take(150) },
                    content = content,
                    category = normalizedCategory,
                    categories = categories,
                    region = detectKepriRegion(title, content, wpCategories),
                    imageUrl = imageUrl,
                    articleUrl = link,
                    author = authorName,
                    publishedLabel = formatRelativeLabel(timestamp),
                    publishedTimestamp = timestamp,
                    readTimeMinutes = readTimeMinutes,
                    isHero = allowHero && index == 0,
                    isInvestigative = isInvestigative,
                    isExclusive = false,
                    isBookmarked = false,
                    isCachedOffline = true,
                    cachedAt = now,
                )
            )
        }
        return result
    }

    private fun parseRssXml(xml: String): List<Article> {
        val now = System.currentTimeMillis()
        val itemRegex = Regex("<item>([\\s\\S]*?)</item>", RegexOption.IGNORE_CASE)
        val matches = itemRegex.findAll(xml).toList()
        val result = mutableListOf<Article>()

        fun extractTag(block: String, tag: String): String {
            val regex = Regex("<$tag[^>]*>([\\s\\S]*?)</$tag>", RegexOption.IGNORE_CASE)
            val raw = regex.find(block)?.groupValues?.getOrNull(1)?.trim().orEmpty()
            return raw.removePrefix("<![CDATA[").removeSuffix("]]>").trim()
        }

        matches.forEachIndexed { idx, match ->
            val block = match.groupValues[1]
            val title = cleanHtml(extractTag(block, "title"))
            if (title.isBlank()) return@forEachIndexed
            val link = extractTag(block, "link").ifBlank { WP_BASE }
            val description = extractTag(block, "description")
            val contentEncoded = extractTag(block, "content:encoded")
            val pubDate = extractTag(block, "pubDate")
            val creator = cleanHtml(extractTag(block, "dc:creator")).ifBlank { "Redaksi Samudera Kepri" }

            val catRegex = Regex("<category[^>]*>([\\s\\S]*?)</category>", RegexOption.IGNORE_CASE)
            val cats = catRegex.findAll(block).map {
                cleanHtml(it.groupValues[1].removePrefix("<![CDATA[").removeSuffix("]]>"))
            }.filter { it.isNotBlank() }.toList()

            val mediaRegex = Regex("<(?:media:content|enclosure)[^>]+url=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
            val rawHtml = contentEncoded.ifBlank { description }
            val mediaUrl = mediaRegex.find(block)?.groupValues?.getOrNull(1).orEmpty()
            val imageUrl = normalizeSiteImageUrl(mediaUrl).ifBlank { extractFirstImageUrl(rawHtml) }

            val fullBody = cleanHtmlParagraphs(rawHtml)
            val excerpt = cleanHtml(description).ifBlank { fullBody.take(150) }
            val timestamp = parseRssDate(pubDate) ?: now
            val normCat = resolveBestCategory(cats, "$title $excerpt")
            val isInvestigative = normCat == "Investigasi" || normCat == "Hukum & Kriminal" ||
                cats.any { Regex("investigasi|gelar fakta", RegexOption.IGNORE_CASE).containsMatchIn(it) }
            val wordCount = fullBody.split(Regex("\\s+")).count { it.isNotBlank() }

            result.add(
                Article(
                    id = "rss-$idx-${link.takeLast(16).replace(Regex("[^a-zA-Z0-9_-]"), "_")}",
                    title = title,
                    excerpt = excerpt,
                    content = fullBody.ifBlank { excerpt },
                    category = normCat,
                    categories = collectArticleCategories(cats, normCat, null),
                    region = detectKepriRegion(title, fullBody, cats),
                    imageUrl = imageUrl,
                    articleUrl = link,
                    author = creator,
                    publishedLabel = formatRelativeLabel(timestamp),
                    publishedTimestamp = timestamp,
                    readTimeMinutes = max(2, wordCount / 180 + 1),
                    isHero = idx == 0,
                    isInvestigative = isInvestigative,
                    isExclusive = false,
                    isBookmarked = false,
                    isCachedOffline = true,
                    cachedAt = now,
                )
            )
        }
        return result
    }

    private fun cleanHtml(html: String): String {
        if (html.isBlank()) return ""
        val stripped = html.replace(Regex("<[^>]*>"), " ")
        return Html.fromHtml(stripped, Html.FROM_HTML_MODE_LEGACY).toString()
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun cleanHtmlParagraphs(html: String): String {
        if (html.isBlank()) return ""
        val spaced = html
            .replace(Regex("</p>|</div>|</h[1-6]>|<br\\s*/?>", RegexOption.IGNORE_CASE), "\n\n")
            .replace(Regex("<[^>]*>"), "")
        return Html.fromHtml(spaced, Html.FROM_HTML_MODE_LEGACY).toString()
            .replace(Regex("[ \\t]+\\n"), "\n")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private fun normalizeSiteImageUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed.startsWith("//")) return "https:$trimmed"
        if (trimmed.startsWith("http://samuderakepri.co.id") || trimmed.startsWith("http://www.samuderakepri.co.id")) {
            return trimmed.replaceFirst(Regex("^http://", RegexOption.IGNORE_CASE), "https://")
        }
        return trimmed
    }

    private fun extractFirstImageUrl(html: String): String {
        val attrRegex = Regex("<img[^>]+(?:data-src|data-lazy-src|src)=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
        val srcsetRegex = Regex("<img[^>]+srcset=[\"']([^\"'\\s,]+)", RegexOption.IGNORE_CASE)
        val candidate = attrRegex.find(html)?.groupValues?.getOrNull(1)
            ?: srcsetRegex.find(html)?.groupValues?.getOrNull(1)
            ?: ""
        if (candidate.isBlank() || candidate.startsWith("data:image/")) return ""
        return normalizeSiteImageUrl(candidate)
    }

    private fun resolveBestCategory(rawCategories: List<String>, fallbackText: String): String {
        val combined = "${rawCategories.joinToString(" ")} $fallbackText".lowercase(Locale.ROOT)
        return when {
            combined.contains("investigasi") || combined.contains("gelar fakta") -> "Investigasi"
            combined.contains("politik") || combined.contains("pemerintah") ||
                combined.contains("nasional") || combined.contains("presiden") ||
                combined.contains("dprd") -> "Politik & Pemerintahan"
            combined.contains("ekonomi") || combined.contains("bisnis") ||
                combined.contains("umkm") || combined.contains("investasi") ||
                combined.contains("saham") -> "Ekonomi & Bisnis"
            combined.contains("hukum") || combined.contains("kriminal") ||
                combined.contains("kejaksaan") || combined.contains("kejari") ||
                combined.contains("polri") || combined.contains("kasasi") -> "Hukum & Kriminal"
            combined.contains("pendidikan") || combined.contains("kampus") ||
                combined.contains("sekolah") || combined.contains("beasiswa") ||
                combined.contains("pelajar") || combined.contains("mahasiswa") ||
                combined.contains("guru") -> "Pendidikan"
            combined.contains("maritim") || combined.contains("kelautan") ||
                combined.contains("nelayan") || combined.contains("pelayaran") ||
                combined.contains("pelaut") || combined.contains("transportasi") ||
                combined.contains("pelabuhan") -> "Maritim"
            combined.contains("sosial") || combined.contains("masyarakat") ||
                combined.contains("desa") || combined.contains("sejarah") ||
                combined.contains("budaya") || combined.contains("lingkungan") -> "Sosial & Masyarakat"
            else -> "Kabar Terkini"
        }
    }

    private fun collectArticleCategories(
        wpCategories: List<String>,
        primaryCategory: String,
        forcedCategory: String?,
    ): List<String> {
        val set = linkedSetOf(primaryCategory)
        if (!forcedCategory.isNullOrBlank()) set.add(forcedCategory)
        for (raw in wpCategories) {
            val lower = raw.lowercase(Locale.ROOT)
            if (lower.contains("investigasi") || lower.contains("gelar fakta")) set.add("Investigasi")
            if (lower.contains("politik") || lower.contains("pemerintah") || lower.contains("nasional")) {
                set.add("Politik & Pemerintahan")
            }
            if (lower.contains("ekonomi") || lower.contains("bisnis") || lower.contains("investasi") || lower.contains("saham")) {
                set.add("Ekonomi & Bisnis")
            }
            if (lower.contains("hukum") || lower.contains("kriminal")) set.add("Hukum & Kriminal")
            if (lower.contains("pendidikan") || lower.contains("sekolah") || lower.contains("kampus")) {
                set.add("Pendidikan")
            }
            if (lower.contains("maritim") || lower.contains("kelautan") || lower.contains("transportasi")) {
                set.add("Maritim")
            }
            if (lower.contains("sosial") || lower.contains("masyarakat") || lower.contains("budaya") || lower.contains("lingkungan")) {
                set.add("Sosial & Masyarakat")
            }
        }
        return set.toList()
    }

    private fun matchRegionToken(lower: String): String? = when {
        lower.contains("batam") -> "Batam"
        lower.contains("bintan") -> "Bintan"
        lower.contains("tanjungpinang") -> "Tanjungpinang"
        lower.contains("karimun") || lower.contains("kundur") || lower.contains("gemuruh") -> "Karimun"
        lower.contains("natuna") -> "Natuna"
        lower.contains("anambas") || lower.contains("tarempa") -> "Anambas"
        lower.contains("lingga") -> "Lingga"
        lower.contains("nasional") || lower.contains("presiden") || lower.contains("jakarta") -> "Nasional"
        else -> null
    }

    private fun detectKepriRegion(title: String, bodyText: String, categories: List<String>): String {
        return matchRegionToken("$title ${categories.joinToString(" ")}".lowercase(Locale.ROOT))
            ?: matchRegionToken(bodyText.take(260).lowercase(Locale.ROOT))
            ?: "Kepri"
    }

    private fun parseIsoDate(dateStr: String): Long? {
        if (dateStr.isBlank()) return null
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss",
        )
        for (pattern in patterns) {
            runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = fmt.parse(dateStr)
                if (parsed != null) return parsed.time
            }
        }
        return null
    }

    private fun parseRssDate(dateStr: String): Long? {
        if (dateStr.isBlank()) return null
        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss z",
        )
        for (pattern in patterns) {
            runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.US)
                val parsed = fmt.parse(dateStr)
                if (parsed != null) return parsed.time
            }
        }
        return null
    }

    private fun formatRelativeLabel(timestamp: Long): String {
        val diffMinutes = (System.currentTimeMillis() - timestamp) / 60_000L
        if (diffMinutes < 1) return "Baru saja"
        if (diffMinutes < 60) return "$diffMinutes Menit Lalu"
        if (diffMinutes < 1440) return "${diffMinutes / 60} Jam Lalu"
        if (diffMinutes < 10080) return "${diffMinutes / 1440} Hari Lalu"
        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
        return fmt.format(Date(timestamp))
    }

    companion object {
        const val WP_BASE = "https://www.samuderakepri.co.id"
    }
}
