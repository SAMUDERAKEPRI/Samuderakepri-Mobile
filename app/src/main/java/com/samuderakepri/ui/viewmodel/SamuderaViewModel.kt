package com.samuderakepri.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.samuderakepri.data.local.LocalCacheStorage
import com.samuderakepri.data.model.Article
import com.samuderakepri.data.model.FirestoreLimits
import com.samuderakepri.data.model.NewsConstants
import com.samuderakepri.data.model.UserPreferences
import com.samuderakepri.data.network.NewsRemoteDataSource
import com.samuderakepri.data.seed.SeedArticles
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SamuderaUiState(
    val categories: List<String> = NewsConstants.NEWS_CATEGORIES,
    val allArticles: List<Article> = emptyList(),
    val heroArticle: Article? = null,
    val filteredArticles: List<Article> = emptyList(),
    val investigativeArticles: List<Article> = emptyList(),
    val bookmarkedArticles: List<Article> = emptyList(),
    val selectedCategory: String = "Beranda",
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val isRefreshing: Boolean = false,
    val isOnline: Boolean = true,
    val statusBannerMessage: String? = null,
    val feedErrorMessage: String? = null,
    val preferences: UserPreferences = UserPreferences(),
)

class SamuderaViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext: Context = application.applicationContext
    private val localStorage = LocalCacheStorage(appContext)
    private val remoteDataSource = NewsRemoteDataSource()

    private val articlesFlow = MutableStateFlow<List<Article>>(emptyList())
    private val preferencesFlow = MutableStateFlow(UserPreferences())
    private val selectedCategoryFlow = MutableStateFlow("Beranda")
    private val searchQueryFlow = MutableStateFlow("")
    private val isSearchActiveFlow = MutableStateFlow(false)
    private val isRefreshingFlow = MutableStateFlow(false)
    private val statusBannerFlow = MutableStateFlow<String?>(null)
    private val feedErrorFlow = MutableStateFlow<String?>(null)

    private val isOnlineFlow: StateFlow<Boolean> = observeNetworkConnectivity(appContext)
        .stateIn(viewModelScope, SharingStarted.Eagerly, checkCurrentOnline(appContext))

    private var toastClearJob: Job? = null

    private data class FilterMeta(
        val selectedCategory: String,
        val searchQuery: String,
        val isSearchActive: Boolean,
        val isRefreshing: Boolean,
        val isOnline: Boolean,
        val statusMessage: String?,
        val feedErrorMessage: String?,
    )

    private val filterMetaFlow = combine(
        selectedCategoryFlow,
        searchQueryFlow,
        isSearchActiveFlow,
        isRefreshingFlow,
        isOnlineFlow,
        statusBannerFlow,
        feedErrorFlow,
    ) { arr ->
        FilterMeta(
            selectedCategory = arr[0] as String,
            searchQuery = arr[1] as String,
            isSearchActive = arr[2] as Boolean,
            isRefreshing = arr[3] as Boolean,
            isOnline = arr[4] as Boolean,
            statusMessage = arr[5] as String?,
            feedErrorMessage = arr[6] as String?,
        )
    }

    val uiState: StateFlow<SamuderaUiState> = combine(
        articlesFlow,
        preferencesFlow,
        filterMetaFlow,
    ) { articles, prefs, meta ->
        val queryTrim = meta.searchQuery.trim().lowercase()
        val isAllFeed =
            meta.selectedCategory == "Beranda" || meta.selectedCategory == "Kabar Terkini"

        val matching = articles.filter { article ->
            val selectedLower = meta.selectedCategory.lowercase()
            val matchesCategory = isAllFeed ||
                article.category.lowercase() == selectedLower ||
                article.categories.any { it.lowercase() == selectedLower } ||
                (meta.selectedCategory == "Investigasi" && article.isInvestigative)

            val matchesSearch = queryTrim.isEmpty() ||
                article.title.lowercase().contains(queryTrim) ||
                article.excerpt.lowercase().contains(queryTrim) ||
                article.region.lowercase().contains(queryTrim) ||
                article.category.lowercase().contains(queryTrim)

            matchesCategory && matchesSearch
        }

        val hero = if (meta.selectedCategory == "Beranda" && queryTrim.isEmpty()) {
            matching.firstOrNull { it.isHero } ?: matching.firstOrNull()
        } else {
            null
        }

        val feed = if (hero != null) matching.filter { it.id != hero.id } else matching
        val investigative = articles.filter {
            it.isInvestigative || it.category == "Investigasi"
        }
        val bookmarked = articles.filter { it.isBookmarked }

        SamuderaUiState(
            categories = NewsConstants.NEWS_CATEGORIES,
            allArticles = articles,
            heroArticle = hero,
            filteredArticles = feed,
            investigativeArticles = investigative,
            bookmarkedArticles = bookmarked,
            selectedCategory = meta.selectedCategory,
            searchQuery = meta.searchQuery,
            isSearchActive = meta.isSearchActive,
            isRefreshing = meta.isRefreshing,
            isOnline = meta.isOnline,
            statusBannerMessage = meta.statusMessage,
            feedErrorMessage = meta.feedErrorMessage,
            preferences = prefs,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SamuderaUiState(),
    )

    init {
        viewModelScope.launch {
            val cached = localStorage.loadCachedArticles()
            if (articlesFlow.value.isEmpty()) {
                articlesFlow.value = cached
            }
        }

        viewModelScope.launch {
            localStorage.preferencesFlow.collect { storedPrefs ->
                preferencesFlow.value = storedPrefs
            }
        }

        refreshNews(silent = true, categoryOverride = "Beranda")
    }

    fun selectCategory(category: String) {
        selectedCategoryFlow.value = category
        if (isOnlineFlow.value && category != "Beranda") {
            refreshNews(silent = true, categoryOverride = category)
        }
    }

    fun toggleSearch() {
        val next = !isSearchActiveFlow.value
        isSearchActiveFlow.value = next
        if (!next) {
            searchQueryFlow.value = ""
        }
    }

    fun setSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun refreshNews(silent: Boolean = false, categoryOverride: String? = null) {
        val targetCategory = categoryOverride ?: selectedCategoryFlow.value
        if (!checkCurrentOnline(appContext)) {
            if (!silent) {
                showStatusBanner(
                    "Perangkat offline. Menampilkan ${articlesFlow.value.size} berita tersimpan di cache lokal."
                )
            }
            return
        }

        viewModelScope.launch {
            isRefreshingFlow.value = true
            feedErrorFlow.value = null
            try {
                val fetched = remoteDataSource.fetchWordPressArticles(targetCategory)
                val isFullFeed = targetCategory.isBlank() ||
                    targetCategory == "Beranda" ||
                    targetCategory == "Kabar Terkini"

                mergeSyncedArticles(fetched, resetNonBookmarked = isFullFeed)

                if (isFullFeed) {
                    launch(Dispatchers.IO) {
                        val backgroundCategories = listOf(
                            "Maritim",
                            "Pendidikan",
                            "Sosial & Masyarakat",
                            "Ekonomi & Bisnis",
                            "Investigasi",
                        )
                        val combined = backgroundCategories.map { cat ->
                            async {
                                runCatching { remoteDataSource.fetchWordPressArticles(cat) }
                                    .getOrDefault(emptyList())
                            }
                        }.awaitAll().flatten()

                        if (combined.isNotEmpty()) {
                            mergeSyncedArticles(combined, resetNonBookmarked = false)
                        }
                    }
                }

                if (!silent) {
                    showStatusBanner(
                        "Berhasil menyinkronkan ${fetched.size} berita terbaru untuk mode offline."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val errText = e.message?.takeIf { it.isNotBlank() }
                    ?: "Portal www.samuderakepri.co.id belum merespons."
                feedErrorFlow.value = errText
                if (!silent) {
                    showStatusBanner(errText)
                }
            } finally {
                isRefreshingFlow.value = false
            }
        }
    }

    fun clearFeedError() {
        feedErrorFlow.value = null
    }

    private fun mergeSyncedArticles(remoteArticles: List<Article>, resetNonBookmarked: Boolean) {
        if (remoteArticles.isEmpty()) return
        val shouldCacheOffline = preferencesFlow.value.autoCacheOffline

        articlesFlow.update { prev ->
            val bookmarkedIds = prev.filter { it.isBookmarked }.map { it.id }.toSet()
            val bookmarkedSafeIds = bookmarkedIds.map { FirestoreLimits.sanitizeFirestoreId(it) }.toSet()
            val existingMap = linkedMapOf<String, Article>()

            for (item in prev) {
                if (resetNonBookmarked && !item.isBookmarked) continue
                existingMap[item.id] = item.copy(isHero = false)
            }

            for (remote in remoteArticles) {
                val prevItem = existingMap[remote.id]
                val mergedCategories = (
                    (prevItem?.categories ?: prevItem?.let { listOf(it.category) }.orEmpty()) +
                        remote.categories
                    ).distinct()

                val safeRemoteId = FirestoreLimits.sanitizeFirestoreId(remote.id)
                val keepBookmarked = bookmarkedIds.contains(remote.id) ||
                    bookmarkedSafeIds.contains(safeRemoteId)

                existingMap[remote.id] = remote.copy(
                    isHero = remote.isHero || (prevItem?.isHero == true),
                    categories = mergedCategories,
                    isBookmarked = keepBookmarked,
                    isCachedOffline = shouldCacheOffline || keepBookmarked,
                )
            }

            val sorted = existingMap.values.sortedByDescending { it.publishedTimestamp }
            persistArticlesAsync(sorted)
            sorted
        }
    }

    fun toggleBookmark(article: Article) {
        val nextBookmarked = !article.isBookmarked
        articlesFlow.update { prev ->
            val updated = prev.map { item ->
                if (item.id == article.id) item.copy(isBookmarked = nextBookmarked) else item
            }
            persistArticlesAsync(updated)
            updated
        }

        showStatusBanner(
            if (nextBookmarked) "Artikel disimpan ke daftar bacaan offline."
            else "Artikel dihapus dari daftar tersimpan."
        )
    }

    fun clearNonBookmarkedCache() {
        articlesFlow.update { prev ->
            val kept = prev.filter { it.isBookmarked }
            val nextList = kept.ifEmpty { SeedArticles.getInitialSeedArticles() }
            persistArticlesAsync(nextList)
            nextList
        }
        showStatusBanner("Cache sementara dibersihkan. Artikel tersimpan tetap aman.")
    }

    fun setDarkTheme(enabled: Boolean) {
        updatePreference { it.copy(isDarkTheme = enabled) }
    }

    fun setFontSizeScale(scale: Float) {
        val clamped = FirestoreLimits.clampFontScale(scale)
        updatePreference { it.copy(fontSizeScale = clamped) }
    }

    fun setAutoCacheOffline(enabled: Boolean) {
        updatePreference { it.copy(autoCacheOffline = enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        updatePreference { it.copy(notificationsEnabled = enabled) }
    }

    fun grantGelarFaktaAccess() {
        val nextPrefs = preferencesFlow.value.copy(hasGelarFaktaAccess = true)
        preferencesFlow.value = nextPrefs
        viewModelScope.launch {
            localStorage.savePreferences(nextPrefs)
        }
        showStatusBanner("Terima kasih! Lencana Pendukung Redaksi & Gelar Fakta aktif.")
    }

    private fun updatePreference(transform: (UserPreferences) -> UserPreferences) {
        val nextPrefs = transform(preferencesFlow.value)
        preferencesFlow.value = nextPrefs
        viewModelScope.launch {
            localStorage.savePreferences(nextPrefs)
        }
    }

    fun showStatusBanner(message: String) {
        statusBannerFlow.value = message
        toastClearJob?.cancel()
        toastClearJob = viewModelScope.launch {
            delay(4000L)
            statusBannerFlow.value = null
        }
    }

    fun clearStatusMessage() {
        toastClearJob?.cancel()
        statusBannerFlow.value = null
    }

    private fun persistArticlesAsync(list: List<Article>) {
        viewModelScope.launch(Dispatchers.IO) {
            if (preferencesFlow.value.autoCacheOffline) {
                localStorage.saveCachedArticles(list)
            } else {
                val bookmarkedOnly = list.filter { it.isBookmarked }
                localStorage.saveCachedArticles(bookmarkedOnly)
            }
        }
    }

    private fun checkCurrentOnline(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val active = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(active) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            true
        }
    }

    private fun observeNetworkConnectivity(context: Context): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            trySend(true)
            awaitClose {}
            return@callbackFlow
        }

        trySend(checkCurrentOnline(context))

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(checkCurrentOnline(context))
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) {
                trySend(
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                )
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        runCatching { cm.registerNetworkCallback(request, callback) }
        awaitClose {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }.distinctUntilChanged()
}
