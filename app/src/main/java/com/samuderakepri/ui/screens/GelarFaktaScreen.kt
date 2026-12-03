package com.samuderakepri.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samuderakepri.R
import com.samuderakepri.data.model.Article
import com.samuderakepri.ui.components.CleanLogoTopBar
import com.samuderakepri.ui.components.EditorialImage
import com.samuderakepri.ui.components.OfflineStatusBanner
import com.samuderakepri.ui.components.ScrollToTopFab
import com.samuderakepri.ui.theme.SamuderaColors
import kotlinx.coroutines.launch

@Composable
fun GelarFaktaScreen(
    investigativeArticles: List<Article>,
    allArticlesCount: Int,
    isOnline: Boolean,
    onOpenArticle: (Article) -> Unit,
    onToggleBookmark: (Article) -> Unit,
    onSendTipWhatsApp: () -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showScrollTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 2 }
    }

    val spotlight = investigativeArticles.firstOrNull()
    val secondary = if (spotlight != null) investigativeArticles.drop(1) else emptyList()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SamuderaColors.GelarFaktaBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CleanLogoTopBar(
                darkStyle = true,
                isOnline = isOnline,
                showHeaderBanner = true,
            )

            if (!isOnline) {
                OfflineStatusBanner(cachedCount = allArticlesCount)
            }

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("gelar_fakta_list"),
            ) {
                item(key = "header_title") {
                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                        Text(
                            text = "INVESTIGASI • GELAR FAKTA",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                letterSpacing = 0.6.sp
                            ),
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Telaah dokumen publik, liputan hukum, dan laporan investigasi mendalam Kepulauan Riau.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1),
                        )
                    }
                }

                if (spotlight != null) {
                    item(key = "spotlight_${spotlight.id}") {
                        GelarFaktaSpotlightCard(
                            article = spotlight,
                            onClick = { onOpenArticle(spotlight) },
                        )
                    }
                }

                item(key = "gelar_fakta_section_header") {
                    Column(modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = SamuderaColors.InvestigativeRedAlt,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "GELAR FAKTA TERBARU",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                ),
                                color = Color.White,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(
                            color = SamuderaColors.InvestigativeRedAlt,
                            thickness = 2.dp,
                        )
                    }
                }

                items(items = secondary, key = { it.id }) { article ->
                    GelarFaktaCompactCard(
                        article = article,
                        onClick = { onOpenArticle(article) },
                        onToggleBookmark = { onToggleBookmark(article) },
                    )
                }

                item(key = "public_tip_card") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SamuderaColors.GelarFaktaCard,
                        border = BorderStroke(1.dp, SamuderaColors.GelarFaktaBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column {
                                Text(
                                    text = "KANAL PENGADUAN PUBLIK",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                    ),
                                    color = SamuderaColors.BrandTealBright,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Kirim Dokumen Publik atau Hak Jawab ke Meja Redaksi",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Sampaikan temuan layanan publik atau dokumen resmi di wilayah Kepulauan Riau langsung kepada tim redaksi Samudera Kepri.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1),
                                )
                            }

                            Button(
                                onClick = onSendTipWhatsApp,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SamuderaColors.WhatsAppGreen,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("gelar_fakta_whatsapp_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.label_whatsapp_send),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showScrollTop,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp),
        ) {
            ScrollToTopFab(
                onClick = { scope.launch { listState.animateScrollToItem(0) } },
            )
        }
    }
}

@Composable
private fun GelarFaktaSpotlightCard(
    article: Article,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SamuderaColors.GelarFaktaCard,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 228.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("gelar_fakta_spotlight_card"),
    ) {
        Box(modifier = Modifier.heightIn(min = 228.dp)) {
            EditorialImage(
                imageUrl = article.imageUrl,
                contentDescription = article.title,
                modifier = Modifier.matchParentSize(),
                iconSize = 48.dp,
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.2f),
                                SamuderaColors.GelarFaktaBg.copy(alpha = 0.72f),
                                SamuderaColors.GelarFaktaBg,
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 228.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${article.region.uppercase()}, SAMUDERAKEPRI",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp,
                        ),
                        color = SamuderaColors.GoldHighlight,
                    )
                    if (article.isExclusive) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = SamuderaColors.CoralText,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "EKSKLUSIF",
                                style = MaterialTheme.typography.labelSmall,
                                color = SamuderaColors.CoralText,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.label_read_more),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun GelarFaktaCompactCard(
    article: Article,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SamuderaColors.GelarFaktaCard,
        border = BorderStroke(1.dp, SamuderaColors.GelarFaktaBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("gelar_fakta_card_${article.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            EditorialImage(
                imageUrl = article.imageUrl,
                contentDescription = article.title,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SamuderaColors.GelarFaktaThumb),
                iconSize = 28.dp,
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SamuderaColors.CoralBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "GELAR FAKTA",
                            style = MaterialTheme.typography.labelSmall,
                            color = SamuderaColors.CoralText,
                        )
                    }
                    if (article.isExclusive) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = SamuderaColors.GoldHighlight,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${article.publishedLabel} • ${article.region}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                )
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("gelar_fakta_bookmark_${article.id}"),
            ) {
                Icon(
                    imageVector = if (article.isBookmarked) {
                        Icons.Default.Bookmark
                    } else {
                        Icons.Outlined.BookmarkBorder
                    },
                    contentDescription = stringResource(
                        if (article.isBookmarked) R.string.cd_bookmark_remove
                        else R.string.cd_bookmark_save
                    ),
                    tint = if (article.isBookmarked) SamuderaColors.GoldHighlight else Color(0xFFCBD5E1),
                )
            }
        }
    }
}
