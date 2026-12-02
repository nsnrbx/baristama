package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppRole
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceSession
import com.example.data.model.AttendanceStatus
import com.example.ui.components.AttendanceStatusPill
import com.example.ui.components.BaristamaSegmentedTabs
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PillTabItem
import com.example.ui.theme.LocalBaristamaConfig
import com.example.ui.theme.StatusAlpa
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusIzin
import com.example.ui.theme.StatusSakit
import com.example.ui.viewmodel.BaristamaViewModel
import com.example.ui.viewmodel.UiState
import com.example.util.ExportUtils
import com.example.util.QrAttendanceScannerDialog

@Composable
fun AttendanceScreen(viewModel: BaristamaViewModel) {
    val context = LocalContext.current
    val appConfig = LocalBaristamaConfig.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val membersState by viewModel.membersState.collectAsStateWithLifecycle()
    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val recordsState by viewModel.recordsState.collectAsStateWithLifecycle()

    val canEdit = activeRole != AppRole.ANGGOTA && !viewModel.isMemberPinSession
    if (!canEdit) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            EmptyStatePanel(
                icon = Icons.Rounded.Lock,
                title = "Fitur Khusus Admin & Pembina",
                subtitle = "Pengisian dan pengelolaan absensi hanya dapat diakses oleh Admin atau Pembina."
            )
        }
        return
    }

    val members = (membersState as? UiState.Success)?.data.orEmpty().filter { it.status == "Aktif" }.sortedBy { it.nia }
    val sessions = (sessionsState as? UiState.Success)?.data.orEmpty().sortedByDescending { it.date }
    val allRecords = (recordsState as? UiState.Success)?.data.orEmpty()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Catat Absensi, 1 = Riwayat Sesi
    var editingSessionId by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("2026-12-02") }
    var topic by remember(appConfig.appName) { mutableStateOf("Latihan Rutin ${appConfig.appName}") }
    var reguFilter by remember { mutableStateOf("Semua") }
    var classFilter by remember { mutableStateOf("Semua") }
    var showQrScanner by remember { mutableStateOf(false) }

    val draftStatuses = remember { mutableStateMapOf<String, AttendanceStatus>() }
    val draftNotes = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(members) {
        members.forEach { m ->
            if (!draftStatuses.containsKey(m.id)) {
                draftStatuses[m.id] = AttendanceStatus.HADIR
            }
        }
    }

    val reguChoices = remember(appConfig.reguPutraName, appConfig.reguPutriName) {
        listOf("Semua", appConfig.reguPutraName, appConfig.reguPutriName).distinct()
    }

    val filteredMembers = remember(members, reguFilter, classFilter, appConfig) {
        members.filter { m ->
            val matchRegu = when (reguFilter) {
                "Semua" -> true
                appConfig.reguPutraName -> m.regu.equals(appConfig.reguPutraName, ignoreCase = true) || m.gender == "Putra"
                appConfig.reguPutriName -> m.regu.equals(appConfig.reguPutriName, ignoreCase = true) || m.gender == "Putri"
                else -> m.regu.equals(reguFilter, ignoreCase = true)
            }
            matchRegu && (classFilter == "Semua" || m.className == classFilter)
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        uri?.let {
            val headers = listOf("Tanggal", "NIA", "Nama", "Regu", "Kelas", "Status", "Catatan")
            val rows = filteredMembers.map { m ->
                val st = draftStatuses[m.id] ?: AttendanceStatus.HADIR
                val note = draftNotes[m.id].orEmpty()
                listOf(date, m.nia, m.fullName, m.regu, m.className, st.label, note)
            }
            ExportUtils.writeCsvReport(context, it, headers, rows)
                .onSuccess { viewModel.showMessage("Rekap absensi CSV berhasil disimpan") }
                .onFailure { e -> viewModel.showMessage("Gagal ekspor CSV: ${e.localizedMessage}") }
        }
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        uri?.let {
            val headers = listOf("NIA", "Nama", "Regu", "Status", "Catatan")
            val rows = filteredMembers.map { m ->
                val st = draftStatuses[m.id] ?: AttendanceStatus.HADIR
                listOf(m.nia, m.fullName, m.regu, st.label, draftNotes[m.id].orEmpty())
            }
            ExportUtils.writePdfReport(
                context = context,
                uri = it,
                title = "Laporan Absensi Latihan ${appConfig.appName}",
                subtitle = "$date • $topic • ${appConfig.schoolName}",
                headers = headers,
                rows = rows
            )
                .onSuccess { viewModel.showMessage("Laporan PDF absensi berhasil disimpan") }
                .onFailure { e -> viewModel.showMessage("Gagal ekspor PDF: ${e.localizedMessage}") }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        BaristamaSegmentedTabs(
            tabs = listOf(
                PillTabItem(
                    label = if (editingSessionId.isBlank()) "Catat Absensi" else "Edit Sesi",
                    icon = Icons.Rounded.FactCheck,
                    testTag = "attendance_entry_tab"
                ),
                PillTabItem(
                    label = "Riwayat (${sessions.size})",
                    icon = Icons.Rounded.History,
                    testTag = "attendance_history_tab"
                )
            ),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = date,
                                onValueChange = { date = it },
                                label = { Text("Tanggal Latihan (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = topic,
                                onValueChange = { topic = it },
                                label = { Text("Materi Latihan") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                reguChoices.forEach { r ->
                                    FilterChip(selected = reguFilter == r, onClick = { reguFilter = r }, label = { Text(r) })
                                }
                                listOf("Kelas 4", "Kelas 5", "Kelas 6").forEach { c ->
                                    FilterChip(
                                        selected = classFilter == c,
                                        onClick = { classFilter = if (classFilter == c) "Semua" else c },
                                        label = { Text(c) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        filteredMembers.forEach { m -> draftStatuses[m.id] = AttendanceStatus.HADIR }
                                        viewModel.showMessage("Semua anggota ditandai Hadir")
                                    },
                                    modifier = Modifier.testTag("mark_all_present_button")
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Tandai Semua Hadir")
                                }
                                FilledTonalButton(
                                    onClick = { showQrScanner = true },
                                    modifier = Modifier.testTag("qr_attendance_button")
                                ) {
                                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Absensi QR")
                                }
                                OutlinedButton(
                                    onClick = {
                                        editingSessionId = ""
                                        filteredMembers.forEach { m ->
                                            draftStatuses[m.id] = AttendanceStatus.HADIR
                                            draftNotes[m.id] = ""
                                        }
                                        viewModel.showMessage("Form absensi direset")
                                    }
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Reset")
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        val session = AttendanceSession(
                                            id = editingSessionId,
                                            date = date,
                                            topic = topic,
                                            reguFilter = reguFilter,
                                            classFilter = classFilter,
                                            createdBy = viewModel.activePortalName.value
                                        )
                                        val records = filteredMembers.map { m ->
                                            val existingId = if (editingSessionId.isNotBlank()) "${editingSessionId}_${m.id}" else ""
                                            AttendanceRecord(
                                                id = existingId,
                                                sessionId = editingSessionId,
                                                memberId = m.id,
                                                date = date,
                                                status = (draftStatuses[m.id] ?: AttendanceStatus.HADIR).name,
                                                note = draftNotes[m.id].orEmpty()
                                            )
                                        }
                                        viewModel.saveAttendanceSession(session, records)
                                        editingSessionId = ""
                                    },
                                    enabled = filteredMembers.isNotEmpty() && topic.trim().length >= 2,
                                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_attendance_button")
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Simpan Absensi")
                                }
                                OutlinedButton(
                                    onClick = { exportPdfLauncher.launch("Rekap_Absensi_$date.pdf") },
                                    enabled = filteredMembers.isNotEmpty()
                                ) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = "Unduh Rekap PDF")
                                }
                                OutlinedButton(
                                    onClick = { exportCsvLauncher.launch("Rekap_Absensi_$date.csv") },
                                    enabled = filteredMembers.isNotEmpty()
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = "Unduh Rekap Excel")
                                }
                            }
                        }
                    }
                }

                if (filteredMembers.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.FactCheck,
                            title = "Belum ada anggota aktif",
                            subtitle = "Tambahkan anggota di menu Data Anggota terlebih dahulu untuk mulai mencatat absensi."
                        )
                    }
                } else {
                    items(filteredMembers, key = { it.id }) { member ->
                        val status = draftStatuses[member.id] ?: AttendanceStatus.HADIR
                        val note = draftNotes[member.id].orEmpty()
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(member.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${member.nia} • ${member.className} • ${member.regu}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AttendanceStatusPill(status)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AttendanceStatus.entries.forEach { st ->
                                        val stColor = when (st) {
                                            AttendanceStatus.HADIR -> StatusHadir
                                            AttendanceStatus.IZIN -> StatusIzin
                                            AttendanceStatus.SAKIT -> StatusSakit
                                            AttendanceStatus.ALPA -> StatusAlpa
                                        }
                                        FilterChip(
                                            selected = status == st,
                                            onClick = { draftStatuses[member.id] = st },
                                            label = { Text(st.label, style = MaterialTheme.typography.labelSmall) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = stColor.copy(alpha = 0.16f),
                                                selectedLabelColor = stColor
                                            )
                                        )
                                    }
                                }
                                if (status != AttendanceStatus.HADIR) {
                                    OutlinedTextField(
                                        value = note,
                                        onValueChange = { draftNotes[member.id] = it },
                                        label = { Text("Catatan ketidakhadiran") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (sessions.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.History,
                            title = "Belum ada riwayat absensi",
                            subtitle = "Sesi absensi yang Anda simpan akan muncul di tab ini."
                        )
                    }
                } else {
                    items(sessions, key = { it.id }) { session ->
                        val sesRecs = allRecords.filter { it.sessionId == session.id }
                        val h = sesRecs.count { it.attendanceStatus == AttendanceStatus.HADIR }
                        val iz = sesRecs.count { it.attendanceStatus == AttendanceStatus.IZIN }
                        val sk = sesRecs.count { it.attendanceStatus == AttendanceStatus.SAKIT }
                        val al = sesRecs.count { it.attendanceStatus == AttendanceStatus.ALPA }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(session.topic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${session.date} • Pembina: ${session.createdBy}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingSessionId = session.id
                                        date = session.date
                                        topic = session.topic
                                        reguFilter = session.reguFilter
                                        classFilter = session.classFilter
                                        sesRecs.forEach { rec ->
                                            draftStatuses[rec.memberId] = rec.attendanceStatus
                                            draftNotes[rec.memberId] = rec.note
                                        }
                                        selectedTab = 0
                                    }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Riwayat")
                                    }
                                    IconButton(onClick = { viewModel.deleteAttendanceSession(session.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus Riwayat", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                HorizontalDivider()
                                Text(
                                    text = "Hadir: $h  •  Izin: $iz  •  Sakit: $sk  •  Alpa: $al",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = primaryColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQrScanner) {
        QrAttendanceScannerDialog(
            onDismiss = { showQrScanner = false },
            onCodeDetected = { rawCode ->
                val clean = rawCode.trim().removePrefix("BARISTAMA:")
                val matched = members.firstOrNull {
                    it.nia.equals(clean, ignoreCase = true) || it.qrCode.equals(rawCode.trim(), ignoreCase = true)
                }
                if (matched != null) {
                    draftStatuses[matched.id] = AttendanceStatus.HADIR
                    viewModel.showMessage("${matched.fullName} ditandai HADIR via QR!")
                    showQrScanner = false
                } else {
                    viewModel.showMessage("Kode QR '$rawCode' tidak cocok dengan anggota aktif.")
                }
            }
        )
    }
}
