package com.example.lost_and_found_perpustakaan.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lost_and_found_perpustakaan.R
import com.example.lost_and_found_perpustakaan.model.ItemCategory
import com.example.lost_and_found_perpustakaan.model.LibraryLocations
import com.example.lost_and_found_perpustakaan.model.ReportType
import com.example.lost_and_found_perpustakaan.ui.components.OfflineStatusBanner
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportScreen(
    initialType: ReportType,
    isOfflineMode: Boolean,
    lastSyncedAt: String,
    onToggleOffline: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSubmit: (
        tipe: ReportType,
        namaBarang: String,
        kategori: ItemCategory,
        lokasi: String,
        koordinatGps: String?,
        waktuKejadian: String,
        deskripsi: String,
        fotoBitmap: Bitmap?,
        fotoUriString: String?,
        fotoRingkasan: String?
    ) -> Result<Unit>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var selectedType by remember { mutableStateOf(initialType) }
    var namaBarang by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ItemCategory.LAINNYA) }
    var selectedLocationPreset by remember { mutableStateOf(LibraryLocations.presets.first()) }
    var detailLokasi by remember { mutableStateOf("") }
    var koordinatGps by remember { mutableStateOf<String?>(null) }
    var waktuKejadian by remember {
        mutableStateOf(
            SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", Locale.forLanguageTag("id-ID")).format(Date())
        )
    }
    var deskripsi by remember { mutableStateOf("") }

    var fotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var fotoUriString by remember { mutableStateOf<String?>(null) }
    var fotoInfoText by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoBitmap = compressBitmap(bitmap)
            fotoUriString = null
            fotoInfoText = "Foto kamera terlampir (otomatis dikompres)"
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val decoded = decodeScaledBitmap(context.contentResolver.openInputStream(uri))
            if (decoded != null) {
                fotoBitmap = decoded
                fotoUriString = uri.toString()
                fotoInfoText = "Foto galeri terlampir (otomatis dikompres)"
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Buat Laporan Baru") },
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

            // Pilih tipe laporan
            Text(
                text = "Jenis Laporan",
                style = MaterialTheme.typography.titleSmall
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ReportType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ReportType.entries.size
                        )
                    ) {
                        Text(type.label)
                    }
                }
            }

            // Upload Foto (Kamera & Galeri - Section 14)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Foto Barang (Opsional untuk Hilang, Disarankan untuk Temuan)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Foto otomatis dikompres agar ukuran ringan saat upload.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (fotoBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            Image(
                                bitmap = fotoBitmap!!.asImageBitmap(),
                                contentDescription = "Preview Foto Barang",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = fotoInfoText ?: "Foto siap diunggah",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_camera),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kamera")
                        }
                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_gallery),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Galeri")
                        }
                    }
                }
            }

            // Nama Barang *
            OutlinedTextField(
                value = namaBarang,
                onValueChange = { namaBarang = it },
                label = { Text("Nama Barang *") },
                placeholder = { Text("cth: Charger Laptop Asus / Tumbler Hitam") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Kategori Barang *
            Column {
                Text(
                    text = "Kategori Barang *",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ItemCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label) }
                        )
                    }
                }
            }

            // Lokasi Perpustakaan & GPS *
            Column {
                Text(
                    text = "Area Perpustakaan *",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LibraryLocations.presets.forEach { preset ->
                        FilterChip(
                            selected = selectedLocationPreset == preset,
                            onClick = { selectedLocationPreset = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = detailLokasi,
                    onValueChange = { detailLokasi = it },
                    label = { Text("Detail Titik Lokasi (Opsional)") },
                    placeholder = { Text("cth: Meja pojok dekat jendela / Rak 4B") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // Simulasi tag GPS area Perpustakaan Pusat UIN Malang
                            koordinatGps = "-7.90735, 112.60750 (Area Perpustakaan Kampus)"
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_location),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (koordinatGps == null) {
                                    "Tambahkan Tag Lokasi GPS Perpustakaan"
                                } else {
                                    "Koordinat GPS Tercatat"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = koordinatGps ?: "Ketuk untuk mencatat titik lokasi perangkat",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Waktu Kejadian *
            OutlinedTextField(
                value = waktuKejadian,
                onValueChange = { waktuKejadian = it },
                label = { Text("Waktu Kejadian *") },
                placeholder = { Text("cth: 06 Des 2026, 14:30 WIB") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Deskripsi *
            OutlinedTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = { Text("Deskripsi & Ciri-Ciri Barang *") },
                placeholder = { Text("Jelaskan warna, merek, stiker, atau kondisi khusus barang...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Laporan mahasiswa akan diperiksa terlebih dahulu oleh Petugas Perpustakaan untuk mencegah laporan palsu. Nomor kontak Anda tidak ditampilkan ke pengguna umum.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Button(
                onClick = {
                    val combinedLocation = if (detailLokasi.isBlank()) {
                        selectedLocationPreset
                    } else {
                        "$selectedLocationPreset (${detailLokasi.trim()})"
                    }
                    val result = onSubmit(
                        selectedType,
                        namaBarang,
                        selectedCategory,
                        combinedLocation,
                        koordinatGps,
                        waktuKejadian,
                        deskripsi,
                        fotoBitmap,
                        fotoUriString,
                        fotoInfoText
                    )
                    errorMessage = result.exceptionOrNull()?.message
                },
                enabled = !isOfflineMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (isOfflineMode) "Butuh Internet untuk Mengirim Laporan" else "Kirim Laporan"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun compressBitmap(source: Bitmap, maxDimension: Int = 960): Bitmap {
    val width = source.width
    val height = source.height
    if (width <= maxDimension && height <= maxDimension) return source
    val scale = maxDimension.toFloat() / maxOf(width, height)
    val newWidth = (width * scale).toInt().coerceAtLeast(1)
    val newHeight = (height * scale).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, newWidth, newHeight, true)
}

private fun decodeScaledBitmap(stream: java.io.InputStream?): Bitmap? {
    if (stream == null) return null
    return stream.use { input ->
        val raw = BitmapFactory.decodeStream(input) ?: return null
        compressBitmap(raw)
    }
}
