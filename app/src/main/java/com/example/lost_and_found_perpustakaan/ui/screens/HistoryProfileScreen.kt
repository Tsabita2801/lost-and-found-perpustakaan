package com.example.lost_and_found_perpustakaan.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lost_and_found_perpustakaan.R
import com.example.lost_and_found_perpustakaan.model.LostFoundReport
import com.example.lost_and_found_perpustakaan.model.ReportStatus
import com.example.lost_and_found_perpustakaan.model.UserAccount
import com.example.lost_and_found_perpustakaan.model.UserRole
import com.example.lost_and_found_perpustakaan.ui.components.EmptyStateCard
import com.example.lost_and_found_perpustakaan.ui.components.OfflineStatusBanner
import com.example.lost_and_found_perpustakaan.ui.components.ReportCard
import com.example.lost_and_found_perpustakaan.ui.theme.LostBadgeText

@Composable
fun HistoryProfileScreen(
    user: UserAccount,
    myReports: List<LostFoundReport>,
    allReports: List<LostFoundReport>,
    isOfflineMode: Boolean,
    lastSyncedAt: String,
    matchCountProvider: (LostFoundReport) -> Int,
    isCachedProvider: (String) -> Boolean,
    onToggleOffline: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val historyItems = if (user.role == UserRole.PETUGAS) {
        allReports.filter { it.status == ReportStatus.DIKEMBALIKAN || it.pelaporId == user.id }
    } else {
        myReports
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Riwayat & Akun",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        if (isOfflineMode) {
            item {
                OfflineStatusBanner(
                    lastSyncedAt = lastSyncedAt,
                    onSwitchOnline = { onToggleOffline(false) }
                )
            }
        }

        // Kartu Akun
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(
                                if (user.role == UserRole.PETUGAS) R.drawable.ic_shield else R.drawable.ic_person
                            ),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = user.nama,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${user.role.label} • ${user.nimOrNip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "Kontak Terdaftar: ${user.nomorKontak}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onLogout,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LostBadgeText),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Keluar dari Akun")
                    }
                }
            }
        }

        // Pengaturan Cache & Offline (Section 13)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Simulasi Mode Offline",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Uji tampilan data tersimpan lokal saat internet mati",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isOfflineMode,
                            onCheckedChange = onToggleOffline
                        )
                    }
                    Text(
                        text = "Sinkronisasi terakhir: $lastSyncedAt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onSyncNow,
                        enabled = !isOfflineMode,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sync),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sinkronkan Data Sekarang")
                    }
                }
            }
        }

        // Judul Riwayat
        item {
            Text(
                text = if (user.role == UserRole.PETUGAS) {
                    "Riwayat Barang Dikembalikan & Laporan Saya"
                } else {
                    "Riwayat Laporan Saya (${historyItems.size})"
                },
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (historyItems.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Belum Ada Riwayat",
                    subtitle = "Laporan kehilangan atau penemuan yang Anda buat akan tampil di sini."
                )
            }
        } else {
            items(historyItems, key = { it.id }) { report ->
                ReportCard(
                    report = report,
                    potentialMatchCount = matchCountProvider(report),
                    isCached = isCachedProvider(report.id),
                    onClick = { onOpenDetail(report.id) }
                )
            }
        }
    }
}
