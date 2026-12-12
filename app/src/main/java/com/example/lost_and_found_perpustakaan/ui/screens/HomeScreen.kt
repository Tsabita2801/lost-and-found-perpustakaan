package com.example.lost_and_found_perpustakaan.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lost_and_found_perpustakaan.R
import com.example.lost_and_found_perpustakaan.model.LostFoundReport
import com.example.lost_and_found_perpustakaan.model.ReportStatus
import com.example.lost_and_found_perpustakaan.model.ReportType
import com.example.lost_and_found_perpustakaan.model.UserAccount
import com.example.lost_and_found_perpustakaan.model.UserRole
import com.example.lost_and_found_perpustakaan.ui.components.EmptyStateCard
import com.example.lost_and_found_perpustakaan.ui.components.OfflineStatusBanner
import com.example.lost_and_found_perpustakaan.ui.components.ReportCard
import com.example.lost_and_found_perpustakaan.ui.theme.FoundBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.FoundBadgeText
import com.example.lost_and_found_perpustakaan.ui.theme.LostBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.LostBadgeText
import com.example.lost_and_found_perpustakaan.ui.theme.PendingBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.PendingBadgeText
import com.example.lost_and_found_perpustakaan.ui.theme.ReturnedBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.ReturnedBadgeText

@Composable
fun HomeScreen(
    user: UserAccount,
    visibleReports: List<LostFoundReport>,
    isOfflineMode: Boolean,
    lastSyncedAt: String,
    matchCountProvider: (LostFoundReport) -> Int,
    isCachedProvider: (String) -> Boolean,
    onToggleOffline: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onCreateReport: (ReportType) -> Unit,
    onOpenLostTab: () -> Unit,
    onOpenFoundTab: () -> Unit,
    onOpenVerificationQueue: () -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lostActiveCount = visibleReports.count {
        it.tipe == ReportType.HILANG && it.status == ReportStatus.BELUM_DITEMUKAN
    }
    val foundActiveCount = visibleReports.count {
        it.tipe == ReportType.DITEMUKAN && it.status == ReportStatus.DITEMUKAN
    }
    val returnedCount = visibleReports.count { it.status == ReportStatus.DIKEMBALIKAN }
    val pendingVerifyCount = visibleReports.count { it.status == ReportStatus.MENUNGGU_VERIFIKASI }

    val matchedReports = visibleReports.filter {
        it.isVerifiedByPetugas &&
            it.status != ReportStatus.DIKEMBALIKAN &&
            it.status != ReportStatus.DITOLAK &&
            matchCountProvider(it) > 0
    }

    val recentReports = visibleReports.take(6)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${user.nama}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = user.role.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Perpustakaan Kampus",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSyncNow) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sync),
                            contentDescription = "Sinkronisasi Data",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        color = if (isOfflineMode) PendingBadgeBg else FoundBadgeBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable { onToggleOffline(!isOfflineMode) }
                    ) {
                        Text(
                            text = if (isOfflineMode) "Offline" else "Online",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isOfflineMode) PendingBadgeText else FoundBadgeText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (isOfflineMode) {
            item {
                OfflineStatusBanner(
                    lastSyncedAt = lastSyncedAt,
                    onSwitchOnline = { onToggleOffline(false) }
                )
            }
        }

        // Statistik ringkas
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    title = "Hilang Aktif",
                    count = lostActiveCount.toString(),
                    bg = LostBadgeBg,
                    fg = LostBadgeText,
                    onClick = onOpenLostTab,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "Ditemukan",
                    count = foundActiveCount.toString(),
                    bg = FoundBadgeBg,
                    fg = FoundBadgeText,
                    onClick = onOpenFoundTab,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = if (user.role == UserRole.PETUGAS) "Perlu Verifikasi" else "Dikembalikan",
                    count = if (user.role == UserRole.PETUGAS) pendingVerifyCount.toString() else returnedCount.toString(),
                    bg = if (user.role == UserRole.PETUGAS) PendingBadgeBg else ReturnedBadgeBg,
                    fg = if (user.role == UserRole.PETUGAS) PendingBadgeText else ReturnedBadgeText,
                    onClick = if (user.role == UserRole.PETUGAS) onOpenVerificationQueue else onOpenFoundTab,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Aksi Cepat
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (user.role == UserRole.PETUGAS) {
                            "Aksi Cepat Petugas Perpustakaan"
                        } else {
                            "Buat Laporan Cepat"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (user.role == UserRole.PETUGAS) {
                            "Catat barang temuan yang diserahkan ke meja sirkulasi atau verifikasi laporan mahasiswa."
                        } else {
                            "Laporkan barang yang hilang atau ditemukan di area perpustakaan langsung dari ponsel."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onCreateReport(ReportType.HILANG) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LostBadgeText,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Lapor Hilang", maxLines = 1)
                        }
                        Button(
                            onClick = { onCreateReport(ReportType.DITEMUKAN) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Lapor Temuan", maxLines = 1)
                        }
                    }
                    if (user.role == UserRole.PETUGAS && pendingVerifyCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenVerificationQueue,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_shield),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Periksa $pendingVerifyCount Laporan Menunggu Verifikasi")
                        }
                    }
                }
            }
        }

        // Pencocokan Sederhana (Nice-to-Have Section 11B)
        if (matchedReports.isNotEmpty()) {
            item {
                val sampleMatch = matchedReports.first()
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDetail(sampleMatch.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Pencocokan Terdeteksi",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${sampleMatch.namaBarang} (${sampleMatch.tipe.label}) memiliki ${matchCountProvider(sampleMatch)} laporan pembanding yang mirip di kategori ${sampleMatch.kategori.label}. Ketuk untuk periksa.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        // Daftar Laporan Terbaru
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Laporan Terbaru di Perpustakaan",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onOpenFoundTab) {
                    Text("Lihat Semua")
                }
            }
        }

        if (recentReports.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Belum Ada Laporan",
                    subtitle = "Buat laporan baru jika kehilangan atau menemukan barang di perpustakaan."
                )
            }
        } else {
            items(recentReports, key = { it.id }) { report ->
                ReportCard(
                    report = report,
                    potentialMatchCount = matchCountProvider(report),
                    isCached = isCachedProvider(report.id),
                    onClick = { onOpenDetail(report.id) }
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Catatan: Pengambilan barang temuan tetap dilakukan melalui Meja Petugas Perpustakaan Lantai 1 untuk verifikasi kepemilikan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    title: String,
    count: String,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.headlineMedium,
                color = fg
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.9f),
                maxLines = 1
            )
        }
    }
}
