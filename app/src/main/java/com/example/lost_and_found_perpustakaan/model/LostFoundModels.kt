package com.example.lost_and_found_perpustakaan.model

import android.graphics.Bitmap

enum class UserRole(val label: String) {
    MAHASISWA("Mahasiswa"),
    PETUGAS("Petugas Perpustakaan")
}

enum class ReportType(val label: String) {
    HILANG("Barang Hilang"),
    DITEMUKAN("Barang Ditemukan")
}

enum class ItemCategory(val label: String, val shortTag: String) {
    LAPTOP("Laptop", "LPT"),
    CHARGER("Charger", "CHG"),
    FLASHDISK("Flashdisk", "USB"),
    BUKU("Buku", "BKU"),
    DOMPET("Dompet", "DMP"),
    TUMBLER("Tumbler", "TMB"),
    JAKET("Jaket", "JKT"),
    KARTU_MAHASISWA("Kartu Mahasiswa", "KTM"),
    LAINNYA("Lainnya", "LNY")
}

enum class ReportStatus(val label: String) {
    MENUNGGU_VERIFIKASI("Menunggu Verifikasi"),
    BELUM_DITEMUKAN("Belum Ditemukan"),
    DITEMUKAN("Ditemukan"),
    DIKEMBALIKAN("Dikembalikan"),
    DITOLAK("Ditolak")
}

data class UserAccount(
    val id: String,
    val nama: String,
    val username: String,
    val nimOrNip: String,
    val nomorKontak: String,
    val role: UserRole,
    val password: String
)

data class LostFoundReport(
    val id: String,
    val tipe: ReportType,
    val namaBarang: String,
    val kategori: ItemCategory,
    val deskripsi: String,
    val lokasi: String,
    val koordinatGps: String? = null,
    val waktuKejadian: String,
    val status: ReportStatus,
    val pelaporId: String,
    val pelaporNama: String,
    val pelaporKontak: String,
    val fotoBitmap: Bitmap? = null,
    val fotoUriString: String? = null,
    val fotoRingkasan: String? = null,
    val isVerifiedByPetugas: Boolean = true,
    val catatanPetugas: String? = null,
    val penerimaNama: String? = null,
    val penerimaNim: String? = null,
    val waktuDikembalikan: String? = null,
    val dibuatPada: String
)

object LibraryLocations {
    val presets = listOf(
        "Lantai 1 - Lobi & Area Loker",
        "Lantai 1 - Meja Sirkulasi Petugas",
        "Lantai 2 - Ruang Baca Umum",
        "Lantai 2 - Area Komputer & Katalog",
        "Lantai 3 - Ruang Referensi & Skripsi",
        "Ruang Diskusi Kelompok",
        "Area Penitipan Tas & Selasar"
    )
}
