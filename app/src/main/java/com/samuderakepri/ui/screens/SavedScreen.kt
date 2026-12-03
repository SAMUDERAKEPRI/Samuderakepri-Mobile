package com.samuderakepri.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.samuderakepri.R
import com.samuderakepri.data.model.Article
import com.samuderakepri.ui.components.CleanLogoTopBar
import com.samuderakepri.ui.components.NewsArticleCard
import com.samuderakepri.ui.components.OfflineStatusBanner
import com.samuderakepri.ui.theme.LocalSamuderaPalette
import com.samuderakepri.ui.theme.SamuderaColors

@Composable
fun SavedScreen(
    allArticles: List<Article>,
    bookmarkedArticles: List<Article>,
    isOnline: Boolean,
    isRefreshing: Boolean,
    onOpenArticle: (Article) -> Unit,
    onToggleBookmark: (Article) -> Unit,
    onSyncOffline: () -> Unit,
    onClearNonBookmarkedCache: () -> Unit,
) {
    var showCachedTab by rememberSaveable { mutableStateOf(false) }
    val palette = LocalSamuderaPalette.current
    val displayList = if (showCachedTab) allArticles else bookmarkedArticles

    Column(modifier = Modifier.fillMaxSize()) {
        CleanLogoTopBar(
            isOnline = isOnline,
            showHeaderBanner = true,
        )

        if (!isOnline) {
            OfflineStatusBanner(cachedCount = allArticles.size)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("saved_articles_list"),
        ) {
            item(key = "saved_summary_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Tersimpan & Cache Offline",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${allArticles.size} artikel siap dibaca tanpa sinyal • ${bookmarkedArticles.size} ditandai penting",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = onSyncOffline,
                                enabled = !isRefreshing,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SamuderaColors.BrandNavy,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("sync_offline_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (isRefreshing) R.string.label_syncing
                                        else R.string.label_sync_now
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            }

                            OutlinedButton(
                                onClick = onClearNonBookmarkedCache,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("clear_cache_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.label_clear_cache),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "segmented_tabs") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        SavedSegmentTab(
                            label = "Ditandai (${bookmarkedArticles.size})",
                            selected = !showCachedTab,
                            onClick = { showCachedTab = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_ditandai"),
                        )
                        SavedSegmentTab(
                            label = "Semua Cache (${allArticles.size})",
                            selected = showCachedTab,
                            onClick = { showCachedTab = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_semua_cache"),
                        )
                    }
                    HorizontalDivider(color = palette.cardBorder, thickness = 1.dp)
                }
            }

            if (displayList.isEmpty()) {
                item(key = "saved_empty_state") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Belum ada artikel yang ditandai. Ketuk ikon Simpan pada berita mana saja untuk menyimpan permanen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                items(items = displayList, key = { it.id }) { article ->
                    NewsArticleCard(
                        article = article,
                        onClick = { onOpenArticle(article) },
                        onToggleBookmark = { onToggleBookmark(article) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedSegmentTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSamuderaPalette.current
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.surface
    } else {
        if (palette.isDark) Color(0xFF0B172B) else Color(0xFFF1F5F9)
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(bgColor)
            .clickable { onClick() },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            ),
            color = if (selected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(vertical = 12.dp),
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .width(80.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                    .background(palette.brandAccent)
            )
        }
    }
}
