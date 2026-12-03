package com.samuderakepri.ui.components

import android.content.Context
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.samuderakepri.R
import com.samuderakepri.config.AdsConfig
import com.samuderakepri.ui.theme.LocalSamuderaPalette
import com.samuderakepri.ui.theme.SamuderaColors

enum class BannerVariant {
    HEADER,
    STANDARD,
}

@Composable
fun AdMobBannerSlot(
    adUnitId: String,
    isOnline: Boolean,
    modifier: Modifier = Modifier,
    variant: BannerVariant = BannerVariant.STANDARD,
    darkStyle: Boolean = false,
    hasError: Boolean = false,
) {
    if (!isOnline || hasError || adUnitId.isBlank()) return

    val context = LocalContext.current
    val palette = LocalSamuderaPalette.current
    val isHeader = variant == BannerVariant.HEADER

    var adLoaded by remember(adUnitId) { mutableStateOf(false) }
    var adFailed by remember(adUnitId) { mutableStateOf(false) }

    if (adFailed) return

    BoxWithConstraints(
        modifier = modifier.testTag(
            if (isHeader) "admob_header_banner" else "admob_standard_banner"
        ),
        contentAlignment = Alignment.Center,
    ) {
        val availableWidthDp = maxWidth.value.toInt().coerceAtLeast(200)
        val targetAdSize = remember(isHeader, availableWidthDp) {
            if (isHeader) {
                AdSize.BANNER
            } else {
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                    context,
                    availableWidthDp
                )
            }
        }

        val adView = remember(adUnitId, targetAdSize) {
            AdView(context).apply {
                setAdUnitId(adUnitId)
                setAdSize(targetAdSize)
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        adLoaded = true
                        adFailed = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        adLoaded = false
                        adFailed = true
                    }
                }
                runCatching { loadAd(AdRequest.Builder().build()) }
            }
        }

        DisposableEffect(adView) {
            onDispose {
                runCatching { adView.destroy() }
            }
        }

        val borderColor = if (darkStyle) SamuderaColors.GelarFaktaBorder else palette.cardBorder
        val surfaceColor = when {
            darkStyle -> SamuderaColors.GelarFaktaCard
            isHeader -> if (palette.isDark) SamuderaColors.DarkSurfaceElevated else SamuderaColors.LightBackground
            else -> MaterialTheme.colorScheme.surface
        }

        Surface(
            shape = RoundedCornerShape(if (isHeader) 12.dp else 16.dp),
            color = surfaceColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (isHeader) 46.dp else 54.dp)
                    .wrapContentHeight(),
                contentAlignment = Alignment.Center,
            ) {
                if (!adLoaded) {
                    Text(
                        text = stringResource(R.string.label_ad_samudera),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (darkStyle) {
                            SamuderaColors.DarkTextSecondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }

                AndroidView(
                    factory = { adView },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun AdMobNativeFeedSlot(
    adUnitId: String = AdsConfig.NATIVE_FEED_UNIT_ID,
    isOnline: Boolean,
    hasError: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (!isOnline || hasError || adUnitId.isBlank()) return

    val context = LocalContext.current
    val palette = LocalSamuderaPalette.current
    var nativeAd by remember(adUnitId) { mutableStateOf<NativeAd?>(null) }
    var loadFailed by remember(adUnitId) { mutableStateOf(false) }

    DisposableEffect(adUnitId) {
        var activeAd: NativeAd? = null
        val loader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { loaded ->
                activeAd?.destroy()
                activeAd = loaded
                nativeAd = loaded
                loadFailed = false
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadFailed = true
                }
            })
            .withNativeAdOptions(NativeAdOptions.Builder().build())
            .build()

        runCatching { loader.loadAd(AdRequest.Builder().build()) }
            .onFailure { loadFailed = true }

        onDispose {
            activeAd?.destroy()
            nativeAd = null
        }
    }

    if (loadFailed) return

    val currentAd = nativeAd
    if (currentAd == null) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = modifier
                .fillMaxWidth()
                .testTag("admob_native_feed_slot"),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.label_ad_samudera),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    val primaryTextArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val secondaryTextArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val ctaBgArgb = SamuderaColors.BrandNavy.toArgb()
    val badgeBgArgb = palette.chipBg.toArgb()
    val badgeTextArgb = palette.chipText.toArgb()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admob_native_feed_slot"),
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            factory = { ctx ->
                buildProgrammaticNativeAdView(
                    context = ctx,
                    primaryTextColor = primaryTextArgb,
                    secondaryTextColor = secondaryTextArgb,
                    ctaBgColor = ctaBgArgb,
                    badgeBgColor = badgeBgArgb,
                    badgeTextColor = badgeTextArgb,
                )
            },
            update = { adView ->
                populateNativeAdView(currentAd, adView)
            },
        )
    }
}

private fun Int.dpPx(context: Context): Int =
    (this * context.resources.displayMetrics.density).toInt()

private fun buildProgrammaticNativeAdView(
    context: Context,
    primaryTextColor: Int,
    secondaryTextColor: Int,
    ctaBgColor: Int,
    badgeBgColor: Int,
    badgeTextColor: Int,
): NativeAdView {
    val root = NativeAdView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
    }

    val container = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
    }

    val mediaView = MediaView(context).apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            170.dpPx(context),
        ).apply {
            bottomMargin = 10.dpPx(context)
        }
    }

    val topRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
    }

    val iconView = ImageView(context).apply {
        layoutParams = LinearLayout.LayoutParams(40.dpPx(context), 40.dpPx(context)).apply {
            marginEnd = 10.dpPx(context)
        }
        scaleType = ImageView.ScaleType.CENTER_CROP
    }

    val titleCol = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }

    val adBadge = TextView(context).apply {
        text = "IKLAN"
        textSize = 10f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(badgeTextColor)
        setBackgroundColor(badgeBgColor)
        setPadding(6.dpPx(context), 2.dpPx(context), 6.dpPx(context), 2.dpPx(context))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply {
            bottomMargin = 4.dpPx(context)
        }
    }

    val headlineView = TextView(context).apply {
        textSize = 15f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(primaryTextColor)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    }

    val bodyView = TextView(context).apply {
        textSize = 12f
        setTextColor(secondaryTextColor)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply {
            topMargin = 6.dpPx(context)
            bottomMargin = 10.dpPx(context)
        }
    }

    val ctaButton = Button(context).apply {
        textSize = 12f
        isAllCaps = false
        setTextColor(Color.White.toArgb())
        setBackgroundColor(ctaBgColor)
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            44.dpPx(context),
        )
    }

    titleCol.addView(adBadge)
    titleCol.addView(headlineView)
    topRow.addView(iconView)
    topRow.addView(titleCol)
    container.addView(mediaView)
    container.addView(topRow)
    container.addView(bodyView)
    container.addView(ctaButton)
    root.addView(container)

    root.mediaView = mediaView
    root.iconView = iconView
    root.headlineView = headlineView
    root.bodyView = bodyView
    root.callToActionView = ctaButton

    return root
}

private fun populateNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
    (adView.headlineView as? TextView)?.text = nativeAd.headline.orEmpty()
    val bodyText = nativeAd.body
    adView.bodyView?.let { v ->
        if (bodyText.isNullOrBlank()) {
            v.visibility = android.view.View.GONE
        } else {
            v.visibility = android.view.View.VISIBLE
            (v as? TextView)?.text = bodyText
        }
    }
    val ctaText = nativeAd.callToAction
    adView.callToActionView?.let { v ->
        if (ctaText.isNullOrBlank()) {
            v.visibility = android.view.View.GONE
        } else {
            v.visibility = android.view.View.VISIBLE
            (v as? Button)?.text = ctaText
        }
    }
    val icon = nativeAd.icon
    adView.iconView?.let { v ->
        if (icon == null) {
            v.visibility = android.view.View.GONE
        } else {
            v.visibility = android.view.View.VISIBLE
            (v as? ImageView)?.setImageDrawable(icon.drawable)
        }
    }
    adView.mediaView?.let { media ->
        media.mediaContent = nativeAd.mediaContent
    }
    adView.setNativeAd(nativeAd)
}
