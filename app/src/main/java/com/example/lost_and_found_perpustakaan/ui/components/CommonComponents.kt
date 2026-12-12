package com.example.lost_and_found_perpustakaan.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.lost_and_found_perpustakaan.R
import com.example.lost_and_found_perpustakaan.model.ItemCategory
import com.example.lost_and_found_perpustakaan.model.LostFoundReport
import com.example.lost_and_found_perpustakaan.model.ReportStatus
import com.example.lost_and_found_perpustakaan.model.ReportType
import com.example.lost_and_found_perpustakaan.ui.theme.FoundBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.FoundBadgeText
import com.example.lost_and_found_perpustakaan.ui.theme.LostBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.LostBadgeText
import com.example.lost_and_found_perpustakaan.ui.theme.OfflineBannerBg
import com.example.lost_and_found_perpustakaan.ui.theme.OfflineBannerText
import com.example.lost_and_found_perpustakaan.ui.theme.PendingBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.PendingBadgeText
import com.example.lost_and_found_perpustakaan.ui.theme.RejectedBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.RejectedBadgeText
import com.example.lost_and_found_perpustakaan.ui.theme.ReturnedBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.ReturnedBadgeText

@Composable
fun OfflineStatusBanner(
    lastSyncedAt: String,
    onSwitchOnline: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = OfflineBannerBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, OfflineBannerText.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_wifi_off),
                contentDescription = "Mode Offline",
                tint = OfflineBannerText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mode Offline — Data Belum Diperbarui",
                    style = MaterialTheme.typography.labelLarge,
                    color = OfflineBannerText
                )
                Text(
                    text = "Menampilkan riwayat & cache terakhir ($lastSyncedAt)",
                    style = MaterialTheme.typography.bodySmall,
                    color = OfflineBannerText.copy(alpha = 0.85f)
                )
            }
            TextButton(onClick = onSwitchOnline) {
                Text("Online", color = OfflineBannerText, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ReportTypeBadge(tipe: ReportType) {
    val isLost = tipe == ReportType.HILANG
    Surface(
        color = if (isLost) LostBadgeBg else FoundBadgeBg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = if (isLost) "HILANG" else "DITEMUKAN",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isLost) LostBadgeText else FoundBadgeText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StatusBadge(status: ReportStatus) {
    val (bg, fg) = when (status) {
        ReportStatus.MENUNGGU_VERIFIKASI -> PendingBadgeBg to PendingBadgeText
        ReportStatus.BELUM_DITEMUKAN -> LostBadgeBg to LostBadgeText
        ReportStatus.DITEMUKAN -> FoundBadgeBg to FoundBadgeText
        ReportStatus.DIKEMBALIKAN -> ReturnedBadgeBg to ReturnedBadgeText
        ReportStatus.DITOLAK -> RejectedBadgeBg to RejectedBadgeText
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CategoryFilterRow(
    selectedCategory: ItemCategory?,
    onSelectCategory: (ItemCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onSelectCategory(null) },
            label = { Text("Semua") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        ItemCategory.entries.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = {
                    onSelectCategory(if (selectedCategory == category) null else category)
                },
                label = { Text(category.label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
fun ReportThumbnail(
    report: LostFoundReport,
    modifier: Modifier = Modifier
) {
    val bitmap = report.fotoBitmap
    val bgTint = if (report.tipe == ReportType.HILANG) {
        LostBadgeBg.copy(alpha = 0.7f)
    } else {
        FoundBadgeBg.copy(alpha = 0.7f)
    }
    val fgTint = if (report.tipe == ReportType.HILANG) LostBadgeText else FoundBadgeText

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgTint),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = report.namaBarang,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(6.dp)
            ) {
                Text(
                    text = report.kategori.shortTag,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = fgTint
                )
                Text(
                    text = report.kategori.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = fgTint.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ReportCard(
    report: LostFoundReport,
    potentialMatchCount: Int = 0,
    isCached: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            ReportThumbnail(
                report = report,
                modifier = Modifier.size(76.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReportTypeBadge(report.tipe)
                    StatusBadge(report.status)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = report.namaBarang,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = report.lokasi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_clock),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = report.waktuKejadian,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (potentialMatchCount > 0 || isCached) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (potentialMatchCount > 0) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "$potentialMatchCount kemungkinan cocok",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (isCached) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Tersimpan Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
