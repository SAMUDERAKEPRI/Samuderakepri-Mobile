package com.samuderakepri.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samuderakepri.R
import com.samuderakepri.config.AdsConfig
import com.samuderakepri.data.model.Article
import com.samuderakepri.data.model.NewsConstants
import com.samuderakepri.ui.components.AdMobBannerSlot
import com.samuderakepri.ui.components.BannerVariant
import com.samuderakepri.ui.components.EditorialImage
import com.samuderakepri.ui.theme.LocalSamuderaPalette
import com.samuderakepri.ui.theme.MerriweatherFontFamily
import com.samuderakepri.ui.theme.SamuderaColors

@Composable
fun ArticleDetailScreen(
    article: Article?,
    isOnline: Boolean,
    fontSizeScale: Float,
    onBack: () -> Unit,
    onToggleBookmark: (Article) -> Unit,
    onShare: (Article) -> Unit,
    onOpenInWebView: (String) -> Unit,
    onOpenWhatsApp: (String) -> Unit,
) {
    val palette = LocalSamuderaPalette.current

    if (article == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Artikel tidak ditemukan di cache lokal.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SamuderaColors.BrandNavy,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("article_missing_back_button"),
            ) {
                Text(stringResource(R.string.cd_back))
            }
        }
        return
    }

    val scrollState = rememberScrollState()
    val scrollProgress by remember {
        derivedStateOf {
            if (scrollState.maxValue <= 0) 0f
            else (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
        }
    }

    val paragraphs = remember(article.content) {
        article.content.split(Regex("\\n\\n+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    val waResponseUrl = remember(article.title) {
        NewsConstants.buildWhatsAppUrl(
            "Halo Redaksi Samudera Kepri, saya menanggapi berita: ${article.title}"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Sticky Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("article_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.logo_samudera_kepri),
                    contentDescription = stringResource(R.string.cd_logo_samudera),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )

                Box(modifier = Modifier.weight(1f)) {
                    AdMobBannerSlot(
                        adUnitId = AdsConfig.BANNER_HEADER_UNIT_ID,
                        isOnline = isOnline,
                        variant = BannerVariant.HEADER,
                    )
                }

                IconButton(
                    onClick = { onToggleBookmark(article) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("article_detail_bookmark_button"),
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
                        tint = if (article.isBookmarked) {
                            SamuderaColors.BrandTeal
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }

                IconButton(
                    onClick = { onShare(article) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("article_detail_share_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(R.string.cd_share_article),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { scrollProgress },
                color = SamuderaColors.BrandTeal,
                trackColor = palette.cardBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
            )
        }

        // Scrollable Article Body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .testTag("article_detail_content"),
        ) {
            // Category / Region / Exclusive Metadata
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                Text(
                    text = article.category.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (article.isInvestigative) {
                        palette.investigativeChipText
                    } else {
                        palette.brandAccent
                    },
                )
                Text(
                    text = "·",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = article.region,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (article.isExclusive) {
                    Text(
                        text = "·",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = palette.investigativeChipText,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Eksklusif",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.investigativeChipText,
                        )
                    }
                }
            }

            Text(
                text = article.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = article.author,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.brandAccent,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${article.publishedLabel} · ${article.readTimeMinutes} menit baca",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = palette.cardBorder)
            Spacer(modifier = Modifier.height(20.dp))

            EditorialImage(
                imageUrl = article.imageUrl,
                contentDescription = article.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp)),
                iconSize = 48.dp,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Ilustrasi liputan — ${article.region}, ${article.author}.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = MerriweatherFontFamily,
                    fontStyle = FontStyle.Italic,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(22.dp))

            val bodyFontSize = (16f * fontSizeScale).sp
            val bodyLineHeight = (28f * fontSizeScale).sp

            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                paragraphs.forEachIndexed { index, paragraph ->
                    if (index == 0 && paragraph.isNotEmpty()) {
                        val firstChar = paragraph.take(1)
                        val rest = paragraph.drop(1)
                        val annotated = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontFamily = MerriweatherFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (28f * fontSizeScale).sp,
                                    color = palette.brandAccent,
                                )
                            ) {
                                append(firstChar)
                            }
                            append(rest)
                        }
                        Text(
                            text = annotated,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = bodyFontSize,
                                lineHeight = bodyLineHeight,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    } else {
                        Text(
                            text = paragraph,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = bodyFontSize,
                                lineHeight = bodyLineHeight,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            HorizontalDivider(color = palette.cardBorder)
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { onOpenInWebView(article.articleUrl) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("article_read_web_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Language,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Baca Web Asli",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }

                Button(
                    onClick = { onOpenWhatsApp(waResponseUrl) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SamuderaColors.WhatsAppGreen,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("article_whatsapp_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tanggapi (WA)",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            AdMobBannerSlot(
                adUnitId = AdsConfig.BANNER_ARTICLE_FOOTER_UNIT_ID,
                isOnline = isOnline,
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
