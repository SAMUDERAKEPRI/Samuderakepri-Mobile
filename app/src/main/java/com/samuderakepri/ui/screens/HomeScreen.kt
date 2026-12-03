package com.samuderakepri.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.samuderakepri.config.AdsConfig
import com.samuderakepri.data.model.Article
import com.samuderakepri.ui.components.AdMobBannerSlot
import com.samuderakepri.ui.components.AdMobNativeFeedSlot
import com.samuderakepri.ui.components.FeedErrorCard
import com.samuderakepri.ui.components.HeroHeadlineCard
import com.samuderakepri.ui.components.MastheadTopBar
import com.samuderakepri.ui.components.NewsArticleCard
import com.samuderakepri.ui.components.OfflineStatusBanner
import com.samuderakepri.ui.components.RubricSectionHeader
import com.samuderakepri.ui.components.ScrollToTopFab
import com.samuderakepri.ui.theme.LocalSamuderaPalette
import com.samuderakepri.ui.theme.SamuderaColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    categories: List<String>,
    selectedCategory: String,
    searchQuery: String,
    isSearchActive: Boolean,
    isRefreshing: Boolean,
    isOnline: Boolean,
    feedErrorMessage: String?,
    allArticlesCount: Int,
    heroArticle: Article?,
    filteredArticles: List<Article>,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenArticle: (Article) -> Unit,
    onToggleBookmark: (Article) -> Unit,
) {
    val palette = LocalSamuderaPalette.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showScrollTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 2 }
    }

    val hasError = !feedErrorMessage.isNullOrBlank()
    val showFrontPageLayout =
        heroArticle != null && selectedCategory == "Beranda" && searchQuery.isBlank()

    val rubricHeaderLabel = when {
        searchQuery.isNotBlank() -> "HASIL PENCARIAN: \"${searchQuery.trim().uppercase()}\""
        selectedCategory == "Beranda" || selectedCategory == "Kabar Terkini" -> "SEMUA ARTIKEL TERBARU"
        else -> selectedCategory.uppercase()
    }

    val nativeFeedInsertIndex = if (filteredArticles.size > 2) 1 else filteredArticles.lastIndex

    Column(modifier = Modifier.fillMaxSize()) {
        MastheadTopBar(
            categories = categories,
            selectedCategory = selectedCategory,
            isSearchActive = isSearchActive,
            searchQuery = searchQuery,
            isOnline = isOnline,
            hasError = hasError,
            onToggleSearch = onToggleSearch,
            onSelectCategory = { cat ->
                onSelectCategory(cat)
                scope.launch { listState.animateScrollToItem(0) }
            },
            onSearchQueryChange = onSearchQueryChange,
        )

        if (!isOnline) {
            OfflineStatusBanner(cachedCount = allArticlesCount)
        }

        Box(modifier = Modifier.weight(1f)) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_feed_list"),
                ) {
                    if (!feedErrorMessage.isNullOrBlank()) {
                        item(key = "feed_error_card") {
                            FeedErrorCard(
                                message = feedErrorMessage,
                                onRetry = onRefresh,
                            )
                        }
                    }

                    if (showFrontPageLayout && heroArticle != null) {
                        item(key = "hero_${heroArticle.id}") {
                            HeroHeadlineCard(
                                article = heroArticle,
                                onClick = { onOpenArticle(heroArticle) },
                            )
                        }
                    }

                    item(key = "rubric_header") {
                        RubricSectionHeader(title = rubricHeaderLabel)
                    }

                    if (filteredArticles.isEmpty() && !showFrontPageLayout) {
                        item(key = "empty_state") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Newspaper,
                                    contentDescription = null,
                                    tint = SamuderaColors.BrandTeal.copy(alpha = 0.7f),
                                    modifier = Modifier.size(56.dp),
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = when {
                                        isRefreshing -> "Memuat berita $selectedCategory dari Samudera Kepri..."
                                        searchQuery.isNotBlank() ->
                                            "Tidak ditemukan berita dengan kata kunci \"$searchQuery\"."
                                        else -> "Belum ada berita pada kategori $selectedCategory."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = filteredArticles,
                            key = { _, article -> article.id },
                        ) { index, article ->
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                NewsArticleCard(
                                    article = article,
                                    onClick = { onOpenArticle(article) },
                                    onToggleBookmark = { onToggleBookmark(article) },
                                )
                                if (index == nativeFeedInsertIndex && isOnline && !hasError) {
                                    AdMobNativeFeedSlot(
                                        adUnitId = AdsConfig.NATIVE_FEED_UNIT_ID,
                                        isOnline = isOnline,
                                        hasError = hasError,
                                    )
                                }
                            }
                        }
                    }

                    item(key = "offline_footer_count") {
                        Text(
                            text = "Menampilkan $allArticlesCount berita tersimpan di cache lokal untuk akses offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                        )
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showScrollTop,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 16.dp),
            ) {
                ScrollToTopFab(
                    onClick = {
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                )
            }
        }

        if (isOnline && !hasError) {
            HorizontalDivider(color = palette.cardBorder, thickness = 1.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                AdMobBannerSlot(
                    adUnitId = AdsConfig.BANNER_HOME_BOTTOM_UNIT_ID,
                    isOnline = isOnline,
                    hasError = hasError,
                )
            }
        }
    }
}
