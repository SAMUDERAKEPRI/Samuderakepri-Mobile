package com.samuderakepri.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samuderakepri.R
import com.samuderakepri.config.AdsConfig
import com.samuderakepri.ui.theme.LocalSamuderaPalette
import com.samuderakepri.ui.theme.SamuderaColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CleanLogoTopBar(
    darkStyle: Boolean = false,
    isOnline: Boolean = true,
    hasError: Boolean = false,
    showHeaderBanner: Boolean = false,
    actions: (@Composable () -> Unit)? = null,
    bottomContent: (@Composable () -> Unit)? = null,
) {
    val palette = LocalSamuderaPalette.current
    val todayLabel = remember {
        val locale = Locale.forLanguageTag("id-ID")
        val fmt = SimpleDateFormat("EEEE, d MMMM yyyy", locale)
        fmt.format(Date()).replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(locale) else it.toString()
        }
    }

    val dateBg = when {
        darkStyle -> SamuderaColors.GelarFaktaBg
        palette.isDark -> SamuderaColors.GelarFaktaBg
        else -> SamuderaColors.LightBackground
    }
    val dateTextColor = if (darkStyle || palette.isDark) {
        SamuderaColors.DarkTextSecondary
    } else {
        SamuderaColors.LightTextSecondary
    }
    val dateBorder = if (darkStyle) Color.White.copy(alpha = 0.06f) else palette.cardBorder

    val headerBg = if (darkStyle) {
        SamuderaColors.GelarFaktaBg.copy(alpha = 0.96f)
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    }
    val headerBorder = if (darkStyle) Color(0xFF1A263D) else palette.cardBorder

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(dateBg)
            .statusBarsPadding()
    ) {
        // Date strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(dateBg)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = todayLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = dateTextColor,
            )
        }
        HorizontalDivider(color = dateBorder, thickness = 1.dp)

        // Logo + Header Banner + Actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBg)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_samudera_kepri),
                    contentDescription = stringResource(R.string.cd_logo_samudera),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )

                if (showHeaderBanner) {
                    Box(modifier = Modifier.weight(1f)) {
                        AdMobBannerSlot(
                            adUnitId = AdsConfig.BANNER_HEADER_UNIT_ID,
                            isOnline = isOnline,
                            variant = BannerVariant.HEADER,
                            darkStyle = darkStyle,
                            hasError = hasError,
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                actions?.invoke()
            }

            bottomContent?.invoke()
            HorizontalDivider(color = headerBorder, thickness = 1.dp)
        }
    }
}

@Composable
fun MastheadTopBar(
    categories: List<String>,
    selectedCategory: String,
    isSearchActive: Boolean,
    searchQuery: String,
    isOnline: Boolean,
    hasError: Boolean = false,
    onToggleSearch: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
) {
    val palette = LocalSamuderaPalette.current

    Column(modifier = Modifier.fillMaxWidth()) {
        CleanLogoTopBar(
            isOnline = isOnline,
            hasError = hasError,
            showHeaderBanner = true,
            actions = {
                IconButton(
                    onClick = onToggleSearch,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("toggle_search_button"),
                ) {
                    Icon(
                        imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = stringResource(
                            if (isSearchActive) R.string.cd_close_search else R.string.cd_search
                        ),
                        tint = palette.brandAccent,
                    )
                }
            },
            bottomContent = {
                AnimatedVisibility(visible = isSearchActive || searchQuery.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp, top = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (palette.isDark) SamuderaColors.DarkSurfaceElevated.copy(alpha = 0.7f)
                                else SamuderaColors.LightBackground
                            )
                            .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = SamuderaColors.BrandTeal,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(palette.brandAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_input_field"),
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("clear_search_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            },
        )

        // Dark Navy Category Bar
        Surface(
            color = SamuderaColors.CategoryBarBg,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(categories, key = { it }) { category ->
                        val selected = category == selectedCategory
                        val isInvestigasi = category == "Investigasi"
                        val tag = "category_chip_${category.lowercase().replace(Regex("[^a-z0-9]"), "_")}"

                        Row(
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) SamuderaColors.CategoryChipSelectedBg
                                    else Color.Transparent
                                )
                                .clickable { onSelectCategory(category) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag(tag),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = category.uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                ),
                                color = if (selected) SamuderaColors.BrandTealBright else Color(0xFFF1F5F9),
                                maxLines = 1,
                            )
                            if (isInvestigasi) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(SamuderaColors.InvestigativeRed)
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "BARU",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        ),
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = SamuderaColors.CategoryBarBorder, thickness = 1.dp)
            }
        }
    }
}
