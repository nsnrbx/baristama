package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.Announcement
import com.example.data.model.AppRole
import com.example.data.model.AttendanceStatus
import com.example.data.model.NavMenu
import com.example.ui.components.AttendanceTrendLineChart
import com.example.ui.components.BaristamaWordmark
import com.example.ui.components.ChartSeriesItem
import com.example.ui.components.DonutBreakdownChart
import com.example.ui.components.HorizontalBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.ScoutGold
import com.example.ui.theme.ScoutGoldContainer
import com.example.ui.theme.ScoutOnGoldContainer
import com.example.ui.theme.ScoutRed
import com.example.ui.theme.StatusAlpa
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusIzin
import com.example.ui.theme.StatusSakit
import com.example.ui.viewmodel.BaristamaViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun DashboardScreen(
    viewModel: BaristamaViewModel,
    onNavigate: (NavMenu) -> Unit
) {
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val membersState by viewModel.membersState.collectAsStateWithLifecycle()
    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val recordsState by viewModel.recordsState.collectAsStateWithLifecycle()
    val agendaState by viewModel.agendaState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val quizAttemptsState by viewModel.quizAttemptsState.collectAsStateWithLifecycle()

    val members = (membersState as? UiState.Success)?.data.orEmpty()
    val sessions = (sessionsState as? UiState.Success)?.data.orEmpty()
    val records = (recordsState as? UiState.Success)?.data.orEmpty()
    val agenda = (agendaState as? UiState.Success)?.data.orEmpty()
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
    val quizAttempts = (quizAttemptsState as? UiState.Success)?.data.orEmpty()

    var periodFilter by remember { mutableStateOf("Tahun 2026") }
    var showAnnouncementDialog by remember { mutableStateOf(false) }

    val filteredSessions = remember(sessions, periodFilter) {
        when (periodFilter) {
            "Bulan Ini (Des)" -> sessions.filter { it.date.startsWith("2026-12") }
            "Bulan Nov" -> sessions.filter { it.date.startsWith("2026-11") }
            "Semester Ganjil" -> sessions.filter {
                val month = it.date.drop(5).take(2).toIntOrNull() ?: 0
                month in 7..12
            }
            else -> sessions
        }
    }
    val validSessionIds = filteredSessions.map { it.id }.toSet()
    val filteredRecords = records.filter { it.sessionId in validSessionIds }

    val totalMembers = members.size
    val putraCount = members.count { it.gender == "Putra" }
    val putriCount = members.count { it.gender == "Putri" }
    val meongCount = members.count { it.regu == "Meong Congkok" }
    val bougenCount = members.count { it.regu == "Bougenville" }
    val classGroups = members.groupBy { it.className }.toSortedMap()

    val latestSession = filteredSessions.maxByOrNull { it.date } ?: sessions.maxByOrNull { it.date }
    val latestRecs = if (latestSession != null) records.filter { it.sessionId == latestSession.id } else emptyList()
    val todayHadir = latestRecs.count { it.attendanceStatus == AttendanceStatus.HADIR }
    val todayIzin = latestRecs.count { it.attendanceStatus == AttendanceStatus.IZIN }
    val todaySakit = latestRecs.count { it.attendanceStatus == AttendanceStatus.SAKIT }
    val todayAlpa = latestRecs.count { it.attendanceStatus == AttendanceStatus.ALPA }

    val totalHadirAll = filteredRecords.count { it.attendanceStatus == AttendanceStatus.HADIR }
    val avgPct = if (filteredRecords.isEmpty()) 0.0 else (totalHadirAll * 100.0 / filteredRecords.size)

    val memberStats = remember(members, filteredSessions, filteredRecords) {
        BaristamaViewModel.computeMemberStats(members, filteredSessions, filteredRecords)
            .sortedByDescending { it.percentage }
    }
    val topAttendanceMember = memberStats.firstOrNull()
    val topQuizMember = quizAttempts.maxByOrNull { it.score }

    val nextAgenda = agenda.filter { it.status != "Selesai" }.minByOrNull { it.date }

    val monthlyTrend = remember(filteredSessions, filteredRecords) {
        val grouped = filteredSessions.sortedBy { it.date }.groupBy { it.date.take(7) }
        grouped.entries.map { (ym, sessList) ->
            val ids = sessList.map { it.id }.toSet()
            val recs = filteredRecords.filter { it.sessionId in ids }
            val h = recs.count { it.attendanceStatus == AttendanceStatus.HADIR }
            val pct = if (recs.isEmpty()) 0f else (h * 100f / recs.size)
            val label = when (ym.takeLast(2)) {
                "09" -> "Sep"
                "10" -> "Okt"
                "11" -> "Nov"
                "12" -> "Des"
                else -> ym.takeLast(2)
            }
            label to pct
        }
    }

    val meongStats = memberStats.filter { it.member.regu == "Meong Congkok" }
    val bougenStats = memberStats.filter { it.member.regu == "Bougenville" }
    val meongAvg = if (meongStats.isEmpty()) 0f else meongStats.map { it.percentage }.average().toFloat()
    val bougenAvg = if (bougenStats.isEmpty()) 0f else bougenStats.map { it.percentage }.average().toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Identity Banner
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = ScoutRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_scout_hero),
                        contentDescription = null,
                        modifier = Modifier
                            .matchParentSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.25f
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ScoutRed.copy(alpha = 0.92f), Color(0xFF7F1D1D).copy(alpha = 0.78f))
                                )
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BaristamaWordmark(showTagline = true, lightOnDark = true)
                        Text(
                            text = "Basis SDN Kencana Indah 02 • Kwarran Rancaekek",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = ScoutGoldContainer, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "Putra: Meong Congkok ($meongCount)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ScoutOnGoldContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "Putri: Bougenville ($bougenCount)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Period Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Tahun 2026", "Semester Ganjil", "Bulan Nov", "Bulan Ini (Des)").forEach { label ->
                    FilterChip(
                        selected = periodFilter == label,
                        onClick = { periodFilter = label },
                        label = { Text(label) }
                    )
                }
            }
        }

        // Member Statistics Grid
        item {
            SectionHeader(
                title = "Statistik Keanggotaan",
                subtitle = "Per kelas: ${classGroups.entries.joinToString(" • ") { "${it.key} (${it.value.size})" }}"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    title = "Total Anggota",
                    value = "$totalMembers",
                    subtitle = "$putraCount Putra • $putriCount Putri",
                    icon = Icons.Rounded.Groups,
                    accentColor = ScoutRed,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "Rata-rata Hadir",
                    value = "${avgPct.toInt()}%",
                    subtitle = "${filteredSessions.size} Pertemuan latihan",
                    icon = Icons.Rounded.TrendingUp,
                    accentColor = StatusHadir,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Attendance Today Stats
        item {
            SectionHeader(
                title = "Rekap Latihan Terakhir",
                subtitle = latestSession?.let { "${it.date} — ${it.topic}" } ?: "Belum ada sesi latihan",
                trailing = {
                    if (activeRole != AppRole.ANGGOTA) {
                        TextButton(onClick = { onNavigate(NavMenu.ATTENDANCE) }) {
                            Text("Isi Absensi")
                        }
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStatusBox("Hadir", todayHadir, StatusHadir, Modifier.weight(1f))
                MiniStatusBox("Izin", todayIzin, StatusIzin, Modifier.weight(1f))
                MiniStatusBox("Sakit", todaySakit, StatusSakit, Modifier.weight(1f))
                MiniStatusBox("Alpa", todayAlpa, StatusAlpa, Modifier.weight(1f))
            }
        }

        // Highlights: Top Member, Next Training, Nearest Agenda
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = ScoutGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Kehadiran Tertinggi", style = MaterialTheme.typography.labelMedium)
                        }
                        Text(
                            text = topAttendanceMember?.member?.fullName ?: "-",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = topAttendanceMember?.let { "${it.percentage.toInt()}% • ${it.member.regu}" } ?: "Belum ada data",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusHadir
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ScoutRed, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Anggota Paling Aktif", style = MaterialTheme.typography.labelMedium)
                        }
                        Text(
                            text = topQuizMember?.participantName ?: (topAttendanceMember?.member?.fullName ?: "-"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = topQuizMember?.let { "Skor Kuis ${it.score} • ${it.category}" } ?: "Aktif latihan",
                            style = MaterialTheme.typography.bodySmall,
                            color = ScoutGold
                        )
                    }
                }
            }
        }

        // Next Training & Agenda
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(NavMenu.AGENDA) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ScoutRed.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ScoutRed)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Jadwal Latihan & Agenda Terdekat", style = MaterialTheme.typography.labelSmall, color = ScoutRed)
                        Text(
                            text = nextAgenda?.title ?: "Latihan Rutin Jumat Pramuka",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = nextAgenda?.let { "${it.date} • ${it.time} • ${it.location}" } ?: "Setiap Jumat 14:00 WIB",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Charts: Monthly Trend & Regu Composition + Comparison
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader("Grafik Perkembangan Kehadiran", "Persentase kehadiran per bulan")
                    AttendanceTrendLineChart(points = monthlyTrend)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionHeader("Komposisi & Perbandingan Regu", "Gudep 22.119 (Putra) & 22.120 (Putri)")
                    DonutBreakdownChart(
                        items = listOf(
                            ChartSeriesItem("Meong Congkok", meongCount.toFloat(), ScoutRed),
                            ChartSeriesItem("Bougenville", bougenCount.toFloat(), ScoutGold)
                        ),
                        centerLabel = "Anggota",
                        centerValue = "$totalMembers"
                    )
                    HorizontalBarChart(
                        items = listOf(
                            ChartSeriesItem("Kehadiran Meong Congkok", meongAvg, ScoutRed),
                            ChartSeriesItem("Kehadiran Bougenville", bougenAvg, ScoutGold)
                        )
                    )
                }
            }
        }

        // Mini Activity Calendar & Recent Activity
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Kalender & Aktivitas Terbaru",
                        trailing = {
                            TextButton(onClick = { onNavigate(NavMenu.AGENDA) }) {
                                Text("Lihat Semua")
                            }
                        }
                    )
                    agenda.sortedBy { it.date }.take(4).forEach { ev ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = ScoutGoldContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = ev.date.takeLast(5),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoutOnGoldContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ev.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${ev.category} • ${ev.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Coach Announcements
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Pengumuman Pembina",
                        trailing = {
                            if (activeRole != AppRole.ANGGOTA) {
                                IconButton(onClick = { showAnnouncementDialog = true }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Tambah Pengumuman", tint = ScoutRed)
                                }
                            }
                        }
                    )
                    announcements.forEach { ann ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = ScoutRed)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(ann.body, style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(4.dp))
                                    Text("${ann.author} • ${ann.date}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (activeRole != AppRole.ANGGOTA) {
                                    IconButton(onClick = { viewModel.deleteAnnouncement(ann.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus pengumuman", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAnnouncementDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var pinned by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showAnnouncementDialog = false },
            title = { Text("Buat Pengumuman Pembina") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Judul Pengumuman") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Isi Pengumuman") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                        Text("Sematkan di atas")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveAnnouncement(
                            Announcement(
                                title = title,
                                body = body,
                                author = viewModel.activePortalName.value,
                                date = "2026-12-02",
                                pinned = pinned
                            )
                        )
                        showAnnouncementDialog = false
                    },
                    enabled = title.trim().length >= 2 && body.trim().length >= 2
                ) {
                    Text("Terbitkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnnouncementDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun MiniStatusBox(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
    }
}
