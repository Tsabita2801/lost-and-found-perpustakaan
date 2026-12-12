package com.example.lost_and_found_perpustakaan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.lost_and_found_perpustakaan.R
import com.example.lost_and_found_perpustakaan.model.ItemCategory
import com.example.lost_and_found_perpustakaan.model.LostFoundReport
import com.example.lost_and_found_perpustakaan.model.ReportStatus
import com.example.lost_and_found_perpustakaan.model.ReportType
import com.example.lost_and_found_perpustakaan.model.UserRole
import com.example.lost_and_found_perpustakaan.ui.components.CategoryFilterRow
import com.example.lost_and_found_perpustakaan.ui.components.EmptyStateCard
import com.example.lost_and_found_perpustakaan.ui.components.OfflineStatusBanner
import com.example.lost_and_found_perpustakaan.ui.components.ReportCard

enum class ListScreenMode {
    LOST,
    FOUND,
    PETUGAS_MANAGE
}

@Composable
fun ReportListScreen(
    mode: ListScreenMode,
    userRole: UserRole,
    reports: List<LostFoundReport>,
    isOfflineMode: Boolean,
    lastSyncedAt: String,
    matchCountProvider: (LostFoundReport) -> Int,
    isCachedProvider: (String) -> Boolean,
    onToggleOffline: (Boolean) -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ItemCategory?>(null) }
    var selectedStatusFilter by remember(mode) {
        mutableStateOf<ReportStatus?>(
            if (mode == ListScreenMode.PETUGAS_MANAGE) ReportStatus.MENUNGGU_VERIFIKASI else null
        )
    }

    val filteredReports = remember(reports, mode, searchQuery, selectedCategory, selectedStatusFilter) {
        reports.filter { report ->
            val matchesMode = when (mode) {
                ListScreenMode.LOST -> report.tipe == ReportType.HILANG
                ListScreenMode.FOUND -> report.tipe == ReportType.DITEMUKAN
                ListScreenMode.PETUGAS_MANAGE -> true
            }
            val matchesCategory = selectedCategory == null || report.kategori == selectedCategory
            val matchesStatus = selectedStatusFilter == null || report.status == selectedStatusFilter
            val query = searchQuery.trim().lowercase()
            val matchesQuery = query.isEmpty() ||
                report.namaBarang.lowercase().contains(query) ||
                report.lokasi.lowercase().contains(query) ||
                report.deskripsi.lowercase().contains(query) ||
                report.kategori.label.lowercase().contains(query)

            matchesMode && matchesCategory && matchesStatus && matchesQuery
        }
    }

    val headerTitle = when (mode) {
        ListScreenMode.LOST -> "Daftar Barang Hilang"
        ListScreenMode.FOUND -> "Daftar Barang Ditemukan"
        ListScreenMode.PETUGAS_MANAGE -> "Kelola & Verifikasi Laporan"
    }

    val headerSubtitle = when (mode) {
        ListScreenMode.LOST -> "Cari laporan kehilangan milik mahasiswa di area perpustakaan."
        ListScreenMode.FOUND -> "Barang temuan yang siap dikonfirmasi melalui meja petugas."
        ListScreenMode.PETUGAS_MANAGE -> "Periksa laporan masuk, cegah laporan palsu, dan perbarui status."
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(text = headerTitle, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = headerSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isOfflineMode) {
                Spacer(modifier = Modifier.height(10.dp))
                OfflineStatusBanner(
                    lastSyncedAt = lastSyncedAt,
                    onSwitchOnline = { onToggleOffline(false) }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari nama barang, kategori, atau lokasi...") },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Text("✕")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            CategoryFilterRow(
                selectedCategory = selectedCategory,
                onSelectCategory = { selectedCategory = it }
            )

            if (mode == ListScreenMode.PETUGAS_MANAGE || userRole == UserRole.PETUGAS) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStatusFilter == null,
                        onClick = { selectedStatusFilter = null },
                        label = { Text("Semua Status") }
                    )
                    ReportStatus.entries.forEach { status ->
                        FilterChip(
                            selected = selectedStatusFilter == status,
                            onClick = {
                                selectedStatusFilter = if (selectedStatusFilter == status) null else status
                            },
                            label = { Text(status.label) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredReports.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Tidak Ada Laporan Cocok",
                        subtitle = "Coba ubah kata kunci pencarian atau filter kategori/status."
                    )
                }
            } else {
                items(filteredReports, key = { it.id }) { report ->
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
}
