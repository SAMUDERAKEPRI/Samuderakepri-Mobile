package com.samuderakepri.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samuderakepri.R
import com.samuderakepri.config.AdsConfig
import com.samuderakepri.data.model.NewsConstants
import com.samuderakepri.data.model.UserPreferences
import com.samuderakepri.ui.components.CleanLogoTopBar
import com.samuderakepri.ui.theme.LocalSamuderaPalette
import com.samuderakepri.ui.theme.SamuderaColors
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    preferences: UserPreferences,
    isOnline: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSelectFontScale: (Float) -> Unit,
    onToggleAutoCache: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onOpenLiveWeb: () -> Unit,
    onOpenEditorialContact: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    onOpenCyberMediaGuidelines: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onShareApp: () -> Unit,
    onWatchRewardedSupport: () -> Unit,
) {
    val palette = LocalSamuderaPalette.current
    var showLegalDialog by remember { mutableStateOf(false) }
    var showOpenSourceDialog by remember { mutableStateOf(false) }

    val fontOptions = remember {
        listOf(
            0.9f to "Kecil",
            1.0f to "Normal",
            1.2f to "Besar",
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CleanLogoTopBar(
            isOnline = isOnline,
            showHeaderBanner = true,
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("profile_list"),
        ) {
            // Reader Profile Summary (No Login / Registration)
            item(key = "reader_profile_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_samudera_kepri),
                                contentDescription = stringResource(R.string.cd_logo_samudera),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Pembaca Samudera Kepri",
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (preferences.hasGelarFaktaAccess) {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = stringResource(R.string.cd_verified_reader),
                                            tint = SamuderaColors.BrandTeal,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (preferences.hasGelarFaktaAccess) {
                                        "Pendukung Redaksi · Akses Bedah Gelar Fakta Aktif"
                                    } else {
                                        "Akses Berita Bebas Akun · Mode Offline Siap"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = palette.brandAccent,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.chipBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("privacy_no_login_notice"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = SamuderaColors.BrandTeal,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Tanpa login & pendaftaran. Berita tersimpan dan preferensi baca disimpan langsung di perangkat Anda.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.chipText,
                                )
                            }
                        }

                        if (AdsConfig.REWARDED_UNIT_ID.isNotBlank() && !preferences.hasGelarFaktaAccess && isOnline) {
                            HorizontalDivider(color = palette.cardBorder)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Dukung Jurnalisme Independen (Opsional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Tonton satu iklan singkat untuk mengaktifkan lencana Pendukung Redaksi & Akses Bedah Gelar Fakta.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedButton(
                                    onClick = onWatchRewardedSupport,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SamuderaColors.BrandTeal),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("watch_rewarded_support_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = SamuderaColors.BrandTeal,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Aktifkan Lencana Pendukung",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.brandAccent,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Official Banner
            item(key = "official_banner") {
                Image(
                    painter = painterResource(id = R.drawable.banner_samudera_official),
                    contentDescription = stringResource(R.string.cd_banner_official),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1024f / 500f)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                        .clickable { onOpenLiveWeb() }
                        .testTag("profile_official_banner"),
                )
            }

            // Preferensi Membaca
            item(key = "reading_preferences") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("PREFERENSI MEMBACA")
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            SwitchPreferenceRow(
                                icon = Icons.Outlined.DarkMode,
                                title = "Mode Gelap (Dark Theme)",
                                subtitle = "Nyaman untuk membaca berita di malam hari",
                                checked = preferences.isDarkTheme,
                                onCheckedChange = onToggleDarkTheme,
                                testTag = "switch_dark_theme",
                            )
                            HorizontalDivider(color = palette.cardBorder)
                            SwitchPreferenceRow(
                                icon = Icons.Outlined.CloudDownload,
                                title = "Simpan Cache Otomatis",
                                subtitle = "Unduh artikel terbaru otomatis untuk area blank spot",
                                checked = preferences.autoCacheOffline,
                                onCheckedChange = onToggleAutoCache,
                                testTag = "switch_auto_cache",
                            )
                            HorizontalDivider(color = palette.cardBorder)
                            SwitchPreferenceRow(
                                icon = Icons.Outlined.Notifications,
                                title = "Notifikasi Berita Utama",
                                subtitle = "Kabar penting & laporan investigasi Kepulauan Riau",
                                checked = preferences.notificationsEnabled,
                                onCheckedChange = onToggleNotifications,
                                testTag = "switch_notifications",
                            )
                            HorizontalDivider(color = palette.cardBorder)

                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.FormatSize,
                                        contentDescription = null,
                                        tint = SamuderaColors.BrandTeal,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Ukuran Teks Artikel",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    fontOptions.forEach { (scale, label) ->
                                        val selected = abs(preferences.fontSizeScale - scale) < 0.05f
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) {
                                                SamuderaColors.BrandNavy
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 42.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onSelectFontScale(scale) }
                                                .testTag("font_scale_${label.lowercase()}"),
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(
                                                    horizontal = 18.dp,
                                                    vertical = 10.dp,
                                                ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) {
                                                        Color.White
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Layanan Redaksi & Portal
            item(key = "editorial_services") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("LAYANAN REDAKSI & PORTAL")
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            ActionRow(
                                icon = Icons.Outlined.Language,
                                iconTint = SamuderaColors.BrandTeal,
                                title = "Buka Portal Web Resmi",
                                subtitle = "Akses portal utama www.samuderakepri.co.id di dalam aplikasi",
                                onClick = onOpenLiveWeb,
                                testTag = "action_open_portal",
                            )
                            HorizontalDivider(color = palette.cardBorder)
                            ActionRow(
                                icon = Icons.Outlined.MailOutline,
                                iconTint = SamuderaColors.BrandTeal,
                                title = "Kontak Redaksi",
                                subtitle = "Alamat kantor, telepon redaksi, dan informasi resmi penerbit",
                                onClick = onOpenEditorialContact,
                                testTag = "action_editorial_contact",
                            )
                            HorizontalDivider(color = palette.cardBorder)
                            ActionRow(
                                icon = Icons.Outlined.ChatBubbleOutline,
                                iconTint = SamuderaColors.WhatsAppGreen,
                                title = "Hubungi Redaksi via WhatsApp",
                                subtitle = "Kirim pengaduan, hak jawab, atau kerja sama dengan redaksi",
                                onClick = onOpenWhatsApp,
                                testTag = "action_whatsapp_redaksi",
                            )
                            HorizontalDivider(color = palette.cardBorder)
                            ActionRow(
                                icon = Icons.Outlined.Share,
                                iconTint = SamuderaColors.BrandTeal,
                                title = "Bagikan Aplikasi Samudera Kepri",
                                subtitle = "Ajak rekan & sesama pembaca di Kepulauan Riau",
                                onClick = onShareApp,
                                testTag = "action_share_app",
                            )
                        }
                    }
                }
            }

            // Legalitas, Privasi & Lisensi
            item(key = "legal_and_licenses") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("LEGALITAS, PRIVASI & LISENSI")
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            ActionRow(
                                icon = Icons.Outlined.Shield,
                                iconTint = SamuderaColors.BrandTeal,
                                title = "Kebijakan Privasi",
                                subtitle = "Ketentuan privasi pembaca & pengelolaan data Samudera Kepri",
                                onClick = onOpenPrivacyPolicy,
                                testTag = "action_privacy_policy",
                            )
                            HorizontalDivider(color = palette.cardBorder)
                            ActionRow(
                                icon = Icons.Outlined.Policy,
                                iconTint = SamuderaColors.BrandTeal,
                                title = "Ketentuan Layanan",
                                subtitle = "Syarat dan ketentuan penggunaan portal & aplikasi Samudera Kepri",
                                onClick = onOpenTermsOfService,
                                testTag = "action_terms_service",
                            )
                            HorizontalDivider(color = palette.cardBorder)
                            ActionRow(
                                icon = Icons.Outlined.Book,
                                iconTint = SamuderaColors.BrandTeal,
                                title = "Pedoman Media Siber",
                                subtitle = "Pedoman pemberitaan media siber Dewan Pers & redaksi",
                                onClick = onOpenCyberMediaGuidelines,
                                testTag = "action_cyber_guidelines",
                            )
                            HorizontalDivider(color = palette.cardBorder)
                            ActionRow(
                                icon = Icons.Outlined.Gavel,
                                iconTint = SamuderaColors.BrandTeal,
                                title = "Hak Cipta & Legalitas PSE",
                                subtitle = "Informasi hak cipta, status PSE Komdigi, dan legalitas resmi redaksi",
                                onClick = { showLegalDialog = true },
                                testTag = "action_legal_pse",
                            )
                            HorizontalDivider(color = palette.cardBorder)
                            ActionRow(
                                icon = Icons.Outlined.Description,
                                iconTint = SamuderaColors.BrandTeal,
                                title = "Lisensi Open-Source",
                                subtitle = "Daftar lisensi pustaka & SDK Android yang digunakan aplikasi",
                                onClick = { showOpenSourceDialog = true },
                                testTag = "action_open_source_licenses",
                            )
                        }
                    }
                }
            }

            item(key = "profile_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HorizontalDivider(color = palette.cardBorder)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "PT MEDIA SAMUDERA KEPRI",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = palette.brandAccent,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Versi ${NewsConstants.VERSION_NAME} (Build ${NewsConstants.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    if (showLegalDialog) {
        AlertDialog(
            onDismissRequest = { showLegalDialog = false },
            title = { Text("Hak Cipta & Legalitas PSE") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = "Penerbit: PT Media Samudera Kepri",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "Nomor Tanda Daftar PSE Komdigi: ${NewsConstants.PSE_NUMBER}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "Package Android: ${NewsConstants.PACKAGE_NAME}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "Versi ${NewsConstants.VERSION_NAME} (Build ${NewsConstants.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "Portal Penerbit: www.samuderakepri.co.id · Host Aplikasi: mobile.samuderakepri.co.id",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "Hak Cipta © 2026 PT Media Samudera Kepri. Seluruh artikel, foto, dan laporan investigasi dilindungi undang-undang hak cipta dan Kode Etik Jurnalistik.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showLegalDialog = false },
                    modifier = Modifier.testTag("close_legal_dialog_button"),
                ) {
                    Text("Tutup")
                }
            },
        )
    }

    if (showOpenSourceDialog) {
        AlertDialog(
            onDismissRequest = { showOpenSourceDialog = false },
            title = { Text("Lisensi Open-Source & SDK") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = "Aplikasi Samudera Kepri menggunakan pustaka sumber terbuka & SDK terverifikasi berikut:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    NewsConstants.SDK_LICENSES.forEach { sdk ->
                        Column {
                            Text(
                                text = sdk.name,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                            Text(
                                text = "Versi ${sdk.version} · ${sdk.license}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SamuderaColors.BrandTeal,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showOpenSourceDialog = false },
                    modifier = Modifier.testTag("close_licenses_dialog_button"),
                ) {
                    Text("Tutup")
                }
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SwitchPreferenceRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SamuderaColors.BrandTeal,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SamuderaColors.BrandTeal,
            ),
        )
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
