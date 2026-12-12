package com.example.lost_and_found_perpustakaan.data

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.lost_and_found_perpustakaan.model.ItemCategory
import com.example.lost_and_found_perpustakaan.model.LostFoundReport
import com.example.lost_and_found_perpustakaan.model.ReportStatus
import com.example.lost_and_found_perpustakaan.model.ReportType
import com.example.lost_and_found_perpustakaan.model.UserAccount
import com.example.lost_and_found_perpustakaan.model.UserRole
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LostFoundStateHolder {

    private val accounts = mutableStateListOf(
        UserAccount(
            id = "u-mhs-1",
            nama = "Lailatul Maisurotul",
            username = "lailatul",
            nimOrNip = "240605110003",
            nomorKontak = "0812-3456-7890",
            role = UserRole.MAHASISWA,
            password = "123"
        ),
        UserAccount(
            id = "u-mhs-2",
            nama = "Tsabita Rima",
            username = "tsabita",
            nimOrNip = "240605110045",
            nomorKontak = "0857-9012-3456",
            role = UserRole.MAHASISWA,
            password = "123"
        ),
        UserAccount(
            id = "u-ptg-1",
            nama = "Bapak Ahmad (Petugas Perpus)",
            username = "petugas",
            nimOrNip = "198904122015031002",
            nomorKontak = "0813-5555-0101",
            role = UserRole.PETUGAS,
            password = "123"
        )
    )

    val reports = mutableStateListOf(
        LostFoundReport(
            id = "LFP-001",
            tipe = ReportType.HILANG,
            namaBarang = "Charger Laptop Lenovo 65W",
            kategori = ItemCategory.CHARGER,
            deskripsi = "Adaptor warna hitam dengan kabel Type-C, ada stiker kecil bertuliskan TI-24 di bagian kotak adaptor.",
            lokasi = "Lantai 2 - Ruang Baca Umum (Meja Dekat Jendela Timur)",
            koordinatGps = "-7.90734, 112.60751",
            waktuKejadian = "06 Des 2026, 13:15 WIB",
            status = ReportStatus.BELUM_DITEMUKAN,
            pelaporId = "u-mhs-1",
            pelaporNama = "Lailatul Maisurotul",
            pelaporKontak = "0812-3456-7890",
            fotoRingkasan = "Foto referensi adaptor Type-C",
            isVerifiedByPetugas = true,
            dibuatPada = "06 Des 2026, 13:40 WIB"
        ),
        LostFoundReport(
            id = "LFP-002",
            tipe = ReportType.DITEMUKAN,
            namaBarang = "Adaptor Charger Lenovo Type-C Hitam",
            kategori = ItemCategory.CHARGER,
            deskripsi = "Ditemukan tertinggal di stopkontak meja baca lantai 2. Terdapat stiker kecil warna biru pada bodi adaptor. Sudah dititipkan ke meja petugas.",
            lokasi = "Lantai 2 - Ruang Baca Umum",
            koordinatGps = "-7.90736, 112.60749",
            waktuKejadian = "06 Des 2026, 14:10 WIB",
            status = ReportStatus.DITEMUKAN,
            pelaporId = "u-mhs-2",
            pelaporNama = "Tsabita Rima",
            pelaporKontak = "0857-9012-3456",
            fotoRingkasan = "Foto barang di meja sirkulasi",
            isVerifiedByPetugas = true,
            catatanPetugas = "Barang diamankan di Loker Temuan #04 oleh Petugas.",
            dibuatPada = "06 Des 2026, 14:20 WIB"
        ),
        LostFoundReport(
            id = "LFP-003",
            tipe = ReportType.DITEMUKAN,
            namaBarang = "Tumbler Stainless- Biru Navy",
            kategori = ItemCategory.TUMBLER,
            deskripsi = "Botol minum stainless 500ml warna biru dongker merek LocknLock, tutup sedikit tergores.",
            lokasi = "Lantai 1 - Lobi & Area Loker",
            koordinatGps = "-7.90741, 112.60744",
            waktuKejadian = "06 Des 2026, 10:30 WIB",
            status = ReportStatus.DITEMUKAN,
            pelaporId = "u-ptg-1",
            pelaporNama = "Bapak Ahmad (Petugas Perpus)",
            pelaporKontak = "0813-5555-0101",
            fotoRingkasan = "Foto tumbler di loker petugas",
            isVerifiedByPetugas = true,
            catatanPetugas = "Tersimpan di Meja Sirkulasi Lantai 1.",
            dibuatPada = "06 Des 2026, 10:45 WIB"
        ),
        LostFoundReport(
            id = "LFP-004",
            tipe = ReportType.HILANG,
            namaBarang = "Flashdisk SanDisk Cruzer Blade 32GB",
            kategori = ItemCategory.FLASHDISK,
            deskripsi = "Flashdisk warna hitam-merah berisi file tugas Algoritma & Pemrograman, terpasang gantungan kunci tali biru.",
            lokasi = "Lantai 2 - Area Komputer & Katalog",
            koordinatGps = "-7.90731, 112.60755",
            waktuKejadian = "05 Des 2026, 15:45 WIB",
            status = ReportStatus.BELUM_DITEMUKAN,
            pelaporId = "u-mhs-2",
            pelaporNama = "Tsabita Rima",
            pelaporKontak = "0857-9012-3456",
            isVerifiedByPetugas = true,
            dibuatPada = "05 Des 2026, 16:05 WIB"
        ),
        LostFoundReport(
            id = "LFP-005",
            tipe = ReportType.DITEMUKAN,
            namaBarang = "Kartu Tanda Mahasiswa (KTM) UIN Malang",
            kategori = ItemCategory.KARTU_MAHASISWA,
            deskripsi = "KTM Fakultas Sains dan Teknologi an. Rizky Pratama (NIM 230605110099) ditemukan di dekat mesin cetak katalog.",
            lokasi = "Lantai 1 - Meja Sirkulasi Petugas",
            waktuKejadian = "05 Des 2026, 11:20 WIB",
            status = ReportStatus.DIKEMBALIKAN,
            pelaporId = "u-mhs-1",
            pelaporNama = "Lailatul Maisurotul",
            pelaporKontak = "0812-3456-7890",
            isVerifiedByPetugas = true,
            catatanPetugas = "Sudah diverifikasi dengan KTM/KRS asli saat pengambilan.",
            penerimaNama = "Rizky Pratama",
            penerimaNim = "230605110099",
            waktuDikembalikan = "05 Des 2026, 14:00 WIB",
            dibuatPada = "05 Des 2026, 11:30 WIB"
        ),
        LostFoundReport(
            id = "LFP-006",
            tipe = ReportType.HILANG,
            namaBarang = "Buku Struktur Data & Algoritma (Cover Biru)",
            kategori = ItemCategory.BUKU,
            deskripsi = "Buku catatan dan buku paket dengan pembatas halaman kertas kuning, di halaman pertama tertulis nama Aisya.",
            lokasi = "Lantai 3 - Ruang Referensi & Skripsi",
            waktuKejadian = "06 Des 2026, 15:00 WIB",
            status = ReportStatus.MENUNGGU_VERIFIKASI,
            pelaporId = "u-mhs-1",
            pelaporNama = "Lailatul Maisurotul",
            pelaporKontak = "0812-3456-7890",
            isVerifiedByPetugas = false,
            dibuatPada = "06 Des 2026, 15:10 WIB"
        )
    )

    var currentUser by mutableStateOf<UserAccount?>(null)
        private set

    var isOfflineMode by mutableStateOf(false)
        private set

    var lastSyncedAt by mutableStateOf("06 Des 2026, 16:30 WIB")
        private set

    private val cachedOpenedIds = mutableStateListOf<String>()

    fun login(usernameOrNim: String, password: String): Result<UserAccount> {
        val cleaned = usernameOrNim.trim()
        val found = accounts.find {
            (it.username.equals(cleaned, ignoreCase = true) ||
                it.nimOrNip.equals(cleaned, ignoreCase = true)) &&
                it.password == password
        }
        return if (found != null) {
            currentUser = found
            Result.success(found)
        } else {
            Result.failure(IllegalArgumentException("Username/NIM atau kata sandi salah."))
        }
    }

    fun quickLoginAs(role: UserRole) {
        currentUser = accounts.first { it.role == role }
    }

    fun registerMahasiswa(
        nama: String,
        username: String,
        nim: String,
        kontak: String,
        password: String
    ): Result<UserAccount> {
        if (nama.isBlank() || username.isBlank() || nim.isBlank() || kontak.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Semua kolom registrasi wajib diisi."))
        }
        val duplicate = accounts.any {
            it.username.equals(username.trim(), ignoreCase = true) ||
                it.nimOrNip.equals(nim.trim(), ignoreCase = true)
        }
        if (duplicate) {
            return Result.failure(IllegalArgumentException("Username atau NIM sudah terdaftar."))
        }
        val newUser = UserAccount(
            id = "u-mhs-${accounts.size + 1}",
            nama = nama.trim(),
            username = username.trim(),
            nimOrNip = nim.trim(),
            nomorKontak = kontak.trim(),
            role = UserRole.MAHASISWA,
            password = password
        )
        accounts.add(newUser)
        currentUser = newUser
        return Result.success(newUser)
    }

    fun logout() {
        currentUser = null
    }

    fun toggleOfflineMode(offline: Boolean) {
        isOfflineMode = offline
        if (!offline) {
            lastSyncedAt = currentTimestamp()
        }
    }

    fun syncNow(): Boolean {
        if (isOfflineMode) return false
        lastSyncedAt = currentTimestamp()
        return true
    }

    fun markOpenedForCache(reportId: String) {
        if (!cachedOpenedIds.contains(reportId)) {
            cachedOpenedIds.add(reportId)
        }
    }

    fun isReportCached(reportId: String): Boolean {
        return cachedOpenedIds.contains(reportId) || reportId in myReports().map { it.id }
    }

    fun myReports(): List<LostFoundReport> {
        val user = currentUser ?: return emptyList()
        return reports.filter { it.pelaporId == user.id }
    }

    fun visibleReportsForRole(): List<LostFoundReport> {
        val user = currentUser
        return if (user?.role == UserRole.PETUGAS) {
            reports
        } else {
            reports.filter {
                (it.isVerifiedByPetugas && it.status != ReportStatus.DITOLAK) ||
                    it.pelaporId == user?.id
            }
        }
    }

    fun createReport(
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
    ): Result<LostFoundReport> {
        if (isOfflineMode) {
            return Result.failure(
                IllegalStateException("Mode Offline aktif. Membuat laporan dan upload foto membutuhkan koneksi internet.")
            )
        }
        val user = currentUser ?: return Result.failure(IllegalStateException("Sesi pengguna berakhir."))
        if (namaBarang.isBlank() || lokasi.isBlank() || waktuKejadian.isBlank() || deskripsi.isBlank()) {
            return Result.failure(
                IllegalArgumentException("Nama barang, lokasi, waktu kejadian, dan deskripsi wajib diisi.")
            )
        }

        val initialStatus = if (user.role == UserRole.PETUGAS) {
            if (tipe == ReportType.HILANG) ReportStatus.BELUM_DITEMUKAN else ReportStatus.DITEMUKAN
        } else {
            // Sesuai Section 16 (Risiko laporan palsu): petugas memverifikasi laporan sebelum tampil publik,
            // atau tetap terlihat di riwayat pelapor sebagai Menunggu Verifikasi.
            ReportStatus.MENUNGGU_VERIFIKASI
        }

        val newReport = LostFoundReport(
            id = "LFP-${(reports.size + 1).toString().padStart(3, '0')}",
            tipe = tipe,
            namaBarang = namaBarang.trim(),
            kategori = kategori,
            deskripsi = deskripsi.trim(),
            lokasi = lokasi.trim(),
            koordinatGps = koordinatGps?.takeIf { it.isNotBlank() },
            waktuKejadian = waktuKejadian.trim(),
            status = initialStatus,
            pelaporId = user.id,
            pelaporNama = user.nama,
            pelaporKontak = user.nomorKontak,
            fotoBitmap = fotoBitmap,
            fotoUriString = fotoUriString,
            fotoRingkasan = fotoRingkasan,
            isVerifiedByPetugas = user.role == UserRole.PETUGAS,
            dibuatPada = currentTimestamp()
        )
        reports.add(0, newReport)
        return Result.success(newReport)
    }

    fun verifyReport(reportId: String, approve: Boolean, catatan: String? = null): Result<Unit> {
        if (isOfflineMode) {
            return Result.failure(IllegalStateException("Pembaruan verifikasi membutuhkan koneksi internet."))
        }
        val index = reports.indexOfFirst { it.id == reportId }
        if (index == -1) return Result.failure(IllegalArgumentException("Laporan tidak ditemukan."))

        val current = reports[index]
        val nextStatus = if (approve) {
            if (current.tipe == ReportType.HILANG) ReportStatus.BELUM_DITEMUKAN else ReportStatus.DITEMUKAN
        } else {
            ReportStatus.DITOLAK
        }
        reports[index] = current.copy(
            isVerifiedByPetugas = approve,
            status = nextStatus,
            catatanPetugas = catatan?.takeIf { it.isNotBlank() } ?: current.catatanPetugas
        )
        return Result.success(Unit)
    }

    fun updateReportStatus(
        reportId: String,
        newStatus: ReportStatus,
        catatanPetugas: String? = null
    ): Result<Unit> {
        if (isOfflineMode) {
            return Result.failure(IllegalStateException("Memperbarui status membutuhkan koneksi internet."))
        }
        val index = reports.indexOfFirst { it.id == reportId }
        if (index == -1) return Result.failure(IllegalArgumentException("Laporan tidak ditemukan."))

        val current = reports[index]
        reports[index] = current.copy(
            status = newStatus,
            isVerifiedByPetugas = newStatus != ReportStatus.DITOLAK && newStatus != ReportStatus.MENUNGGU_VERIFIKASI,
            catatanPetugas = catatanPetugas?.takeIf { it.isNotBlank() } ?: current.catatanPetugas
        )
        return Result.success(Unit)
    }

    fun markAsReturned(
        reportId: String,
        penerimaNama: String,
        penerimaNim: String,
        catatan: String
    ): Result<Unit> {
        if (isOfflineMode) {
            return Result.failure(IllegalStateException("Mencatat pengembalian barang membutuhkan koneksi internet."))
        }
        if (penerimaNama.isBlank() || penerimaNim.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama dan NIM penerima wajib dicatat."))
        }
        val index = reports.indexOfFirst { it.id == reportId }
        if (index == -1) return Result.failure(IllegalArgumentException("Laporan tidak ditemukan."))

        val current = reports[index]
        reports[index] = current.copy(
            status = ReportStatus.DIKEMBALIKAN,
            isVerifiedByPetugas = true,
            penerimaNama = penerimaNama.trim(),
            penerimaNim = penerimaNim.trim(),
            catatanPetugas = catatan.trim().ifBlank { "Barang telah diserahkan melalui Meja Petugas Perpustakaan." },
            waktuDikembalikan = currentTimestamp()
        )
        return Result.success(Unit)
    }

    fun deleteReport(reportId: String): Result<Unit> {
        if (isOfflineMode) {
            return Result.failure(IllegalStateException("Menghapus laporan membutuhkan koneksi internet."))
        }
        val removed = reports.removeAll { it.id == reportId }
        return if (removed) Result.success(Unit) else Result.failure(IllegalArgumentException("Laporan tidak ditemukan."))
    }

    /**
     * Fitur Nice-to-Have (Section 11B): Pencocokan sederhana antara barang hilang dan ditemukan.
     */
    fun findPotentialMatches(report: LostFoundReport): List<LostFoundReport> {
        val targetType = if (report.tipe == ReportType.HILANG) ReportType.DITEMUKAN else ReportType.HILANG
        val keywords = report.namaBarang
            .lowercase()
            .split(" ", "-", "/")
            .filter { it.length >= 3 }
            .toSet()

        return reports.filter { candidate ->
            candidate.id != report.id &&
                candidate.tipe == targetType &&
                candidate.status != ReportStatus.DITOLAK &&
                candidate.status != ReportStatus.DIKEMBALIKAN &&
                candidate.isVerifiedByPetugas &&
                (
                    candidate.kategori == report.kategori ||
                        keywords.any { kw ->
                            candidate.namaBarang.lowercase().contains(kw) ||
                                candidate.deskripsi.lowercase().contains(kw)
                        }
                    )
        }
    }

    fun currentTimestamp(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", Locale.forLanguageTag("id-ID"))
        return sdf.format(Date())
    }
}
