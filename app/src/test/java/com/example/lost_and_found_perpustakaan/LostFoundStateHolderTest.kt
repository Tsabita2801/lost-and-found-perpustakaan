package com.example.lost_and_found_perpustakaan

import com.example.lost_and_found_perpustakaan.data.LostFoundStateHolder
import com.example.lost_and_found_perpustakaan.model.ItemCategory
import com.example.lost_and_found_perpustakaan.model.ReportStatus
import com.example.lost_and_found_perpustakaan.model.ReportType
import com.example.lost_and_found_perpustakaan.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LostFoundStateHolderTest {

    @Test
    fun mahasiswaCreateReport_startsAsMenungguVerifikasi_andBlockedWhenOffline() {
        val store = LostFoundStateHolder()
        store.quickLoginAs(UserRole.MAHASISWA)

        val created = store.createReport(
            tipe = ReportType.HILANG,
            namaBarang = "Dompet Kulit Coklat",
            kategori = ItemCategory.DOMPET,
            lokasi = "Lantai 2 - Ruang Baca Umum",
            koordinatGps = null,
            waktuKejadian = "06 Des 2026, 16:00 WIB",
            deskripsi = "Berisi KTM dan kartu ATM.",
            fotoBitmap = null,
            fotoUriString = null,
            fotoRingkasan = null
        )
        assertTrue(created.isSuccess)
        assertEquals(ReportStatus.MENUNGGU_VERIFIKASI, created.getOrThrow().status)

        store.toggleOfflineMode(true)
        val offlineCreate = store.createReport(
            tipe = ReportType.DITEMUKAN,
            namaBarang = "Jaket Hitam",
            kategori = ItemCategory.JAKET,
            lokasi = "Lantai 1 - Lobi & Area Loker",
            koordinatGps = null,
            waktuKejadian = "06 Des 2026, 16:10 WIB",
            deskripsi = "Jaket parasut hitam ukuran L.",
            fotoBitmap = null,
            fotoUriString = null,
            fotoRingkasan = null
        )
        assertTrue(offlineCreate.isFailure)
    }

    @Test
    fun petugasCanVerifyAndRecordReturn() {
        val store = LostFoundStateHolder()
        store.quickLoginAs(UserRole.PETUGAS)

        val pending = store.reports.first { it.status == ReportStatus.MENUNGGU_VERIFIKASI }
        val verifyResult = store.verifyReport(pending.id, approve = true)
        assertTrue(verifyResult.isSuccess)
        assertEquals(
            ReportStatus.BELUM_DITEMUKAN,
            store.reports.first { it.id == pending.id }.status
        )

        val returnResult = store.markAsReturned(
            reportId = pending.id,
            penerimaNama = "Aisya Anggraini",
            penerimaNim = "230605110166",
            catatan = "Sudah menunjukkan KTM asli"
        )
        assertTrue(returnResult.isSuccess)
        val updated = store.reports.first { it.id == pending.id }
        assertEquals(ReportStatus.DIKEMBALIKAN, updated.status)
        assertEquals("Aisya Anggraini", updated.penerimaNama)
    }

    @Test
    fun potentialMatchFindsOppositeReportInSameCategory() {
        val store = LostFoundStateHolder()
        val lostCharger = store.reports.first { it.id == "LFP-001" }
        val matches = store.findPotentialMatches(lostCharger)
        assertTrue(matches.any { it.id == "LFP-002" })
    }
}
