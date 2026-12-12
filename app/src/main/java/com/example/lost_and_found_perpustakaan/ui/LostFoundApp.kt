package com.example.lost_and_found_perpustakaan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.lost_and_found_perpustakaan.R
import com.example.lost_and_found_perpustakaan.data.LostFoundStateHolder
import com.example.lost_and_found_perpustakaan.model.ReportStatus
import com.example.lost_and_found_perpustakaan.model.ReportType
import com.example.lost_and_found_perpustakaan.model.UserRole
import com.example.lost_and_found_perpustakaan.ui.screens.AuthScreen
import com.example.lost_and_found_perpustakaan.ui.screens.CreateReportScreen
import com.example.lost_and_found_perpustakaan.ui.screens.HistoryProfileScreen
import com.example.lost_and_found_perpustakaan.ui.screens.HomeScreen
import com.example.lost_and_found_perpustakaan.ui.screens.ListScreenMode
import com.example.lost_and_found_perpustakaan.ui.screens.ReportDetailScreen
import com.example.lost_and_found_perpustakaan.ui.screens.ReportListScreen
import kotlinx.coroutines.launch

private enum class MainTab(val label: String, val iconRes: Int) {
    HOME("Beranda", R.drawable.ic_home),
    LOST("Hilang", R.drawable.ic_lost),
    FOUND("Ditemukan", R.drawable.ic_found),
    MANAGE("Kelola", R.drawable.ic_shield),
    HISTORY("Riwayat", R.drawable.ic_history)
}

@Composable
fun LostFoundApp(
    stateHolder: LostFoundStateHolder = remember { LostFoundStateHolder() }
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var activeCreateType by remember { mutableStateOf<ReportType?>(null) }
    var selectedReportId by remember { mutableStateOf<String?>(null) }

    val user = stateHolder.currentUser

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    if (user == null) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            AuthScreen(
                onLogin = { usernameOrNim, password ->
                    val res = stateHolder.login(usernameOrNim, password)
                    if (res.isSuccess) {
                        activeTab = MainTab.HOME
                        showMessage("Selamat datang, ${res.getOrNull()?.nama}")
                        Result.success(Unit)
                    } else {
                        Result.failure(res.exceptionOrNull() ?: IllegalArgumentException("Gagal masuk"))
                    }
                },
                onRegisterMahasiswa = { nama, username, nim, kontak, password ->
                    val res = stateHolder.registerMahasiswa(nama, username, nim, kontak, password)
                    if (res.isSuccess) {
                        activeTab = MainTab.HOME
                        showMessage("Akun mahasiswa berhasil dibuat.")
                        Result.success(Unit)
                    } else {
                        Result.failure(res.exceptionOrNull() ?: IllegalArgumentException("Registrasi gagal"))
                    }
                },
                onQuickLogin = { role ->
                    stateHolder.quickLoginAs(role)
                    activeTab = MainTab.HOME
                    showMessage("Masuk sebagai ${role.label}")
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
        return
    }

    // Back handling untuk layar overlay (Form Buat Laporan atau Detail)
    BackHandler(enabled = selectedReportId != null || activeCreateType != null) {
        when {
            selectedReportId != null -> selectedReportId = null
            activeCreateType != null -> activeCreateType = null
        }
    }

    if (activeCreateType != null) {
        CreateReportScreen(
            initialType = activeCreateType!!,
            isOfflineMode = stateHolder.isOfflineMode,
            lastSyncedAt = stateHolder.lastSyncedAt,
            onToggleOffline = { offline ->
                stateHolder.toggleOfflineMode(offline)
                showMessage(if (offline) "Mode Offline diaktifkan." else "Koneksi Online dipulihkan.")
            },
            onBack = { activeCreateType = null },
            onSubmit = { tipe, namaBarang, kategori, lokasi, gps, waktu, deskripsi, bitmap, uri, ringkasan ->
                val result = stateHolder.createReport(
                    tipe = tipe,
                    namaBarang = namaBarang,
                    kategori = kategori,
                    lokasi = lokasi,
                    koordinatGps = gps,
                    waktuKejadian = waktu,
                    deskripsi = deskripsi,
                    fotoBitmap = bitmap,
                    fotoUriString = uri,
                    fotoRingkasan = ringkasan
                )
                if (result.isSuccess) {
                    activeCreateType = null
                    val created = result.getOrNull()
                    if (created != null) {
                        showMessage(
                            if (user.role == UserRole.PETUGAS) {
                                "Laporan ${created.id} berhasil dipublikasikan."
                            } else {
                                "Laporan ${created.id} terkirim & menunggu verifikasi petugas."
                            }
                        )
                    }
                    Result.success(Unit)
                } else {
                    Result.failure(result.exceptionOrNull() ?: IllegalStateException("Gagal membuat laporan"))
                }
            }
        )
        return
    }

    if (selectedReportId != null) {
        val targetReport = stateHolder.reports.find { it.id == selectedReportId }
        val matches = if (targetReport != null) {
            stateHolder.findPotentialMatches(targetReport)
        } else {
            emptyList()
        }

        ReportDetailScreen(
            report = targetReport,
            currentUser = user,
            potentialMatches = matches,
            isOfflineMode = stateHolder.isOfflineMode,
            lastSyncedAt = stateHolder.lastSyncedAt,
            onToggleOffline = { offline -> stateHolder.toggleOfflineMode(offline) },
            onMarkedOpened = { id -> stateHolder.markOpenedForCache(id) },
            onBack = { selectedReportId = null },
            onOpenReport = { newId -> selectedReportId = newId },
            onVerifyReport = { id, approve, note ->
                val res = stateHolder.verifyReport(id, approve, note)
                if (res.isSuccess) {
                    showMessage(if (approve) "Laporan disetujui & ditampilkan." else "Laporan ditolak.")
                } else {
                    showMessage(res.exceptionOrNull()?.message ?: "Gagal memverifikasi.")
                }
            },
            onUpdateStatus = { id, status ->
                val res = stateHolder.updateReportStatus(id, status)
                if (res.isSuccess) {
                    showMessage("Status diubah menjadi ${status.label}.")
                } else {
                    showMessage(res.exceptionOrNull()?.message ?: "Gagal memperbarui status.")
                }
            },
            onMarkReturned = { id, nama, nim, catatan ->
                val res = stateHolder.markAsReturned(id, nama, nim, catatan)
                if (res.isSuccess) {
                    showMessage("Pengembalian barang berhasil dicatat.")
                }
                res
            },
            onDeleteReport = { id ->
                val res = stateHolder.deleteReport(id)
                if (res.isSuccess) {
                    selectedReportId = null
                    showMessage("Laporan berhasil dihapus.")
                } else {
                    showMessage(res.exceptionOrNull()?.message ?: "Gagal menghapus laporan.")
                }
            }
        )
        return
    }

    val visibleReports = stateHolder.visibleReportsForRole()
    val pendingVerificationCount = stateHolder.reports.count {
        it.status == ReportStatus.MENUNGGU_VERIFIKASI
    }

    val tabs = if (user.role == UserRole.PETUGAS) {
        listOf(MainTab.HOME, MainTab.LOST, MainTab.FOUND, MainTab.MANAGE, MainTab.HISTORY)
    } else {
        listOf(MainTab.HOME, MainTab.LOST, MainTab.FOUND, MainTab.HISTORY)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (activeTab == MainTab.HOME || activeTab == MainTab.LOST || activeTab == MainTab.FOUND) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (stateHolder.isOfflineMode) {
                            showMessage("Mode Offline aktif. Aktifkan mode Online untuk membuat laporan baru.")
                        } else {
                            activeCreateType = if (activeTab == MainTab.FOUND) {
                                ReportType.DITEMUKAN
                            } else {
                                ReportType.HILANG
                            }
                        }
                    },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(if (user.role == UserRole.PETUGAS) "Catat Barang" else "Lapor Barang")
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        icon = {
                            if (tab == MainTab.MANAGE && pendingVerificationCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge { Text(pendingVerificationCount.toString()) }
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(tab.iconRes),
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    painter = painterResource(tab.iconRes),
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        },
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                MainTab.HOME -> HomeScreen(
                    user = user,
                    visibleReports = visibleReports,
                    isOfflineMode = stateHolder.isOfflineMode,
                    lastSyncedAt = stateHolder.lastSyncedAt,
                    matchCountProvider = { stateHolder.findPotentialMatches(it).size },
                    isCachedProvider = { stateHolder.isReportCached(it) },
                    onToggleOffline = { offline ->
                        stateHolder.toggleOfflineMode(offline)
                        showMessage(
                            if (offline) "Mode Offline aktif: menampilkan data tersimpan."
                            else "Online: data tersinkronisasi."
                        )
                    },
                    onSyncNow = {
                        if (stateHolder.syncNow()) {
                            showMessage("Data berhasil disinkronkan (${stateHolder.lastSyncedAt}).")
                        } else {
                            showMessage("Tidak dapat sinkronisasi saat Mode Offline aktif.")
                        }
                    },
                    onCreateReport = { type ->
                        if (stateHolder.isOfflineMode) {
                            showMessage("Mode Offline aktif. Membuat laporan membutuhkan koneksi internet.")
                        } else {
                            activeCreateType = type
                        }
                    },
                    onOpenLostTab = { activeTab = MainTab.LOST },
                    onOpenFoundTab = { activeTab = MainTab.FOUND },
                    onOpenVerificationQueue = {
                        if (user.role == UserRole.PETUGAS) {
                            activeTab = MainTab.MANAGE
                        }
                    },
                    onOpenDetail = { id -> selectedReportId = id }
                )

                MainTab.LOST -> ReportListScreen(
                    mode = ListScreenMode.LOST,
                    userRole = user.role,
                    reports = visibleReports,
                    isOfflineMode = stateHolder.isOfflineMode,
                    lastSyncedAt = stateHolder.lastSyncedAt,
                    matchCountProvider = { stateHolder.findPotentialMatches(it).size },
                    isCachedProvider = { stateHolder.isReportCached(it) },
                    onToggleOffline = { stateHolder.toggleOfflineMode(it) },
                    onOpenDetail = { id -> selectedReportId = id }
                )

                MainTab.FOUND -> ReportListScreen(
                    mode = ListScreenMode.FOUND,
                    userRole = user.role,
                    reports = visibleReports,
                    isOfflineMode = stateHolder.isOfflineMode,
                    lastSyncedAt = stateHolder.lastSyncedAt,
                    matchCountProvider = { stateHolder.findPotentialMatches(it).size },
                    isCachedProvider = { stateHolder.isReportCached(it) },
                    onToggleOffline = { stateHolder.toggleOfflineMode(it) },
                    onOpenDetail = { id -> selectedReportId = id }
                )

                MainTab.MANAGE -> ReportListScreen(
                    mode = ListScreenMode.PETUGAS_MANAGE,
                    userRole = user.role,
                    reports = stateHolder.reports,
                    isOfflineMode = stateHolder.isOfflineMode,
                    lastSyncedAt = stateHolder.lastSyncedAt,
                    matchCountProvider = { stateHolder.findPotentialMatches(it).size },
                    isCachedProvider = { stateHolder.isReportCached(it) },
                    onToggleOffline = { stateHolder.toggleOfflineMode(it) },
                    onOpenDetail = { id -> selectedReportId = id }
                )

                MainTab.HISTORY -> HistoryProfileScreen(
                    user = user,
                    myReports = stateHolder.myReports(),
                    allReports = stateHolder.reports,
                    isOfflineMode = stateHolder.isOfflineMode,
                    lastSyncedAt = stateHolder.lastSyncedAt,
                    matchCountProvider = { stateHolder.findPotentialMatches(it).size },
                    isCachedProvider = { stateHolder.isReportCached(it) },
                    onToggleOffline = { offline ->
                        stateHolder.toggleOfflineMode(offline)
                        showMessage(
                            if (offline) "Mode Offline aktif: menampilkan data tersimpan."
                            else "Online: koneksi dipulihkan."
                        )
                    },
                    onSyncNow = {
                        if (stateHolder.syncNow()) {
                            showMessage("Data berhasil disinkronkan (${stateHolder.lastSyncedAt}).")
                        } else {
                            showMessage("Mode Offline aktif, sinkronisasi ditunda.")
                        }
                    },
                    onOpenDetail = { id -> selectedReportId = id },
                    onLogout = {
                        stateHolder.logout()
                        selectedReportId = null
                        activeCreateType = null
                        activeTab = MainTab.HOME
                    }
                )
            }
        }
    }
}
