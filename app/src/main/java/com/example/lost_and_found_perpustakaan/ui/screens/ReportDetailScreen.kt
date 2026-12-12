package com.example.lost_and_found_perpustakaan.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lost_and_found_perpustakaan.R
import com.example.lost_and_found_perpustakaan.model.LostFoundReport
import com.example.lost_and_found_perpustakaan.model.ReportStatus
import com.example.lost_and_found_perpustakaan.model.ReportType
import com.example.lost_and_found_perpustakaan.model.UserAccount
import com.example.lost_and_found_perpustakaan.model.UserRole
import com.example.lost_and_found_perpustakaan.ui.components.OfflineStatusBanner
import com.example.lost_and_found_perpustakaan.ui.components.ReportTypeBadge
import com.example.lost_and_found_perpustakaan.ui.components.StatusBadge
import com.example.lost_and_found_perpustakaan.ui.theme.FoundBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.FoundBadgeText
import com.example.lost_and_found_perpustakaan.ui.theme.LostBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.LostBadgeText
import com.example.lost_and_found_perpustakaan.ui.theme.ReturnedBadgeBg
import com.example.lost_and_found_perpustakaan.ui.theme.ReturnedBadgeText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    report: LostFoundReport?,
    currentUser: UserAccount,
    potentialMatches: List<LostFoundReport>,
    isOfflineMode: Boolean,
    lastSyncedAt: String,
    onToggleOffline: (Boolean) -> Unit,
    onMarkedOpened: (String) -> Unit,
    onBack: () -> Unit,
    onOpenReport: (String) -> Unit,
    onVerifyReport: (String, Boolean, String?) -> Unit,
    onUpdateStatus: (String, ReportStatus) -> Unit,
    onMarkReturned: (String, String, String, String) -> Result<Unit>,
    onDeleteReport: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (report == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detail Laporan") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(painter = painterResource(R.drawable.ic_back), contentDescription = "Kembali")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Laporan tidak ditemukan atau telah dihapus.")
            }
        }
        return
    }

    LaunchedEffect(report.id) {
        onMarkedOpened(report.id)
    }

    var showReturnDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var penerimaNama by remember { mutableStateOf("") }
    var penerimaNim by remember { mutableStateOf("") }
    var catatanSerahTerima by remember { mutableStateOf("") }
    var returnDialogError by remember { mutableStateOf<String?>(null) }

    val isPetugas = currentUser.role == UserRole.PETUGAS
    val isOwner = report.pelaporId == currentUser.id

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Detail Barang (${report.id})") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isOfflineMode) {
                OfflineStatusBanner(
                    lastSyncedAt = lastSyncedAt,
                    onSwitchOnline = { onToggleOffline(false) }
                )
            }

            // Foto Barang / Placeholder Visual
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (report.tipe == ReportType.HILANG) LostBadgeBg else FoundBadgeBg
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (report.fotoBitmap != null) {
                    Image(
                        bitmap = report.fotoBitmap.asImageBitmap(),
                        contentDescription = report.namaBarang,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = report.kategori.shortTag,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (report.tipe == ReportType.HILANG) LostBadgeText else FoundBadgeText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = report.fotoRingkasan ?: "Belum ada foto diunggah",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Judul & Status
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReportTypeBadge(report.tipe)
                StatusBadge(report.status)
            }

            Text(
                text = report.namaBarang,
                style = MaterialTheme.typography.headlineSmall
            )

            // Informasi Detail Barang
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailRow("Kategori", report.kategori.label)
                    DetailRow("Lokasi", report.lokasi)
                    if (!report.koordinatGps.isNullOrBlank()) {
                        DetailRow("Titik GPS", report.koordinatGps)
                    }
                    DetailRow("Waktu Kejadian", report.waktuKejadian)
                    DetailRow("Dibuat Pada", report.dibuatPada)
                    HorizontalDivider()
                    Text(
                        text = "Deskripsi & Ciri Barang",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = report.deskripsi,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!report.catatanPetugas.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Catatan Petugas Perpustakaan",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = report.catatanPetugas,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Informasi Pengembalian jika sudah dikembalikan
            if (report.status == ReportStatus.DIKEMBALIKAN) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ReturnedBadgeBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Barang Telah Dikembalikan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ReturnedBadgeText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Penerima: ${report.penerimaNama ?: "-"} (NIM: ${report.penerimaNim ?: "-"})",
                            style = MaterialTheme.typography.bodySmall,
                            color = ReturnedBadgeText
                        )
                        Text(
                            text = "Waktu Serah Terima: ${report.waktuDikembalikan ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ReturnedBadgeText
                        )
                    }
                }
            }

            // Privasi & Informasi Konfirmasi (Section 15 & Section 6c)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Pelapor & Prosedur Konfirmasi",
                        style = MaterialTheme.typography.titleSmall
                    )
                    DetailRow("Pelapor", if (isPetugas || isOwner) report.pelaporNama else "Mahasiswa / Pengunjung Terverifikasi")
                    if (isPetugas || isOwner) {
                        DetailRow("Kontak Pelapor", report.pelaporKontak)
                    } else {
                        Text(
                            text = "Demi menjaga privasi pengguna, nomor kontak pribadi pelapor hanya dikelola oleh Petugas Perpustakaan. Silakan konfirmasi atau ambil barang di Meja Sirkulasi Lantai 1.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Pencocokan Sederhana (Nice-to-Have Section 11B)
            if (potentialMatches.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Laporan Pembanding yang Cocok (${potentialMatches.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        potentialMatches.forEach { match ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenReport(match.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = match.namaBarang,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = "${match.tipe.label} • ${match.lokasi}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "Lihat →",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Panel Aksi Petugas Perpustakaan (Section 11A & Section 18)
            if (isPetugas) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_shield),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Panel Kendali Petugas Perpustakaan",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (report.status == ReportStatus.MENUNGGU_VERIFIKASI) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onVerifyReport(report.id, true, "Laporan terverifikasi oleh petugas.") },
                                    enabled = !isOfflineMode,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Setujui")
                                }
                                OutlinedButton(
                                    onClick = { onVerifyReport(report.id, false, "Laporan ditolak karena tidak sesuai.") },
                                    enabled = !isOfflineMode,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Tolak")
                                }
                            }
                        }

                        if (report.status != ReportStatus.DIKEMBALIKAN && report.status != ReportStatus.DITOLAK) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onUpdateStatus(report.id, ReportStatus.DITEMUKAN) },
                                    enabled = !isOfflineMode && report.status != ReportStatus.DITEMUKAN,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Tandai Ditemukan")
                                }
                                Button(
                                    onClick = { showReturnDialog = true },
                                    enabled = !isOfflineMode,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Sudah Diambil")
                                }
                            }
                        }

                        TextButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !isOfflineMode,
                            colors = ButtonDefaults.textButtonColors(contentColor = LostBadgeText),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Hapus Laporan Tidak Valid")
                        }
                    }
                }
            }
        }
    }

    if (showReturnDialog) {
        AlertDialog(
            onDismissRequest = { showReturnDialog = false },
            title = { Text("Catat Pengembalian Barang") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Verifikasi identitas pemilik sebelum barang diserahkan dari meja petugas.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = penerimaNama,
                        onValueChange = { penerimaNama = it },
                        label = { Text("Nama Penerima *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = penerimaNim,
                        onValueChange = { penerimaNim = it },
                        label = { Text("NIM Penerima *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = catatanSerahTerima,
                        onValueChange = { catatanSerahTerima = it },
                        label = { Text("Catatan Petugas (Opsional)") },
                        placeholder = { Text("cth: Cocokkan KTM & ciri barang") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (returnDialogError != null) {
                        Text(
                            text = returnDialogError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val res = onMarkReturned(report.id, penerimaNama, penerimaNim, catatanSerahTerima)
                    if (res.isSuccess) {
                        showReturnDialog = false
                        returnDialogError = null
                    } else {
                        returnDialogError = res.exceptionOrNull()?.message
                    }
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReturnDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Laporan?") },
            text = { Text("Laporan yang terindikasi palsu atau duplikat akan dihapus permanen.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteReport(report.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LostBadgeText,
                        contentColor = Color.White
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.36f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.64f)
        )
    }
}
