package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppRole
import com.example.data.model.MemberAssessment
import com.example.ui.components.ChartSeriesItem
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.HorizontalBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ScoutGold
import com.example.ui.theme.ScoutGoldContainer
import com.example.ui.theme.ScoutOnGoldContainer
import com.example.ui.theme.ScoutRed
import com.example.ui.theme.StatusHadir
import com.example.ui.viewmodel.BaristamaViewModel
import com.example.ui.viewmodel.UiState
import com.example.util.ExportUtils

private val characterAspects = listOf(
    "Kedisiplinan", "Tanggung jawab", "Kerja sama",
    "Kepemimpinan", "Kemandirian", "Keaktifan", "Kepedulian"
)
private val knowledgeAspects = listOf(
    "Pengetahuan kepramukaan", "Pengetahuan umum", "Pemahaman materi latihan"
)
private val skillAspects = listOf(
    "Semaphore", "Morse", "Tali-temali", "PBB", "Pioneering"
)

fun rubricLabel(score: Long): String = when (score.toInt()) {
    4 -> "4. Sangat Berkembang"
    3 -> "3. Berkembang Sesuai Harapan"
    2 -> "2. Mulai Berkembang"
    else -> "1. Perlu Bimbingan"
}

@Composable
fun AssessmentScreen(viewModel: BaristamaViewModel) {
    val context = LocalContext.current
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val membersState by viewModel.membersState.collectAsStateWithLifecycle()
    val assessmentsState by viewModel.assessmentsState.collectAsStateWithLifecycle()

    val members = (membersState as? UiState.Success)?.data.orEmpty()
    val memberMap = members.associateBy { it.id }
    val assessments = (assessmentsState as? UiState.Success)?.data.orEmpty().sortedByDescending { it.date }

    var showCreateDialog by remember { mutableStateOf(false) }
    val canEdit = activeRole != AppRole.ANGGOTA

    val exportPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        uri?.let {
            val headers = listOf("Anggota", "Periode", "Karakter", "Pengetahuan", "Keterampilan", "Rata-rata")
            val rows = assessments.map { a ->
                val name = memberMap[a.memberId]?.fullName ?: a.memberId
                val k = a.characterScores.values.let { v -> if (v.isEmpty()) 0.0 else v.average() }
                val p = a.knowledgeScores.values.let { v -> if (v.isEmpty()) 0.0 else v.average() }
                val s = a.skillScores.values.let { v -> if (v.isEmpty()) 0.0 else v.average() }
                listOf(name, a.periodLabel, "%.1f".format(k), "%.1f".format(p), "%.1f".format(s), "%.2f".format(a.averageScore))
            }
            ExportUtils.writePdfReport(
                context = context,
                uri = it,
                title = "Laporan Perkembangan Anggota Baristama",
                subtitle = "Skala 1-4 • SDN Kencana Indah 02 • Gudep 22.119-22.120",
                headers = headers,
                rows = rows
            )
                .onSuccess { viewModel.showMessage("Laporan perkembangan PDF disimpan") }
                .onFailure { e -> viewModel.showMessage("Gagal ekspor PDF: ${e.localizedMessage}") }
        }
    }

    Scaffold(
        floatingActionButton = {
            if (canEdit && members.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = ScoutRed,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah Penilaian")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = "Penilaian & Perkembangan",
                            subtitle = "Skala 1: Perlu Bimbingan • 2: Mulai Berkembang • 3: Berkembang Sesuai Harapan • 4: Sangat Berkembang"
                        )
                        OutlinedButton(
                            onClick = { exportPdfLauncher.launch("Perkembangan_Anggota_Baristama.pdf") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Unduh Laporan Perkembangan PDF")
                        }
                    }
                }
            }

            if (assessments.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.Badge,
                        title = "Belum ada catatan penilaian",
                        subtitle = "Pembina dapat menambahkan penilaian karakter, pengetahuan, dan keterampilan."
                    )
                }
            } else {
                items(assessments, key = { it.id }) { a ->
                    val member = memberMap[a.memberId]
                    val charAvg = a.characterScores.values.let { if (it.isEmpty()) 0f else it.average().toFloat() }
                    val knowAvg = a.knowledgeScores.values.let { if (it.isEmpty()) 0f else it.average().toFloat() }
                    val skillAvg = a.skillScores.values.let { if (it.isEmpty()) 0f else it.average().toFloat() }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member?.fullName ?: "Anggota", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${a.periodLabel} • ${a.date} • ${a.evaluatorName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(color = ScoutGoldContainer, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "Skor ${"%.2f".format(a.averageScore)}/4",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = ScoutOnGoldContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            HorizontalBarChart(
                                items = listOf(
                                    ChartSeriesItem("Karakter (${"%.1f".format(charAvg)})", charAvg * 25f, ScoutRed),
                                    ChartSeriesItem("Pengetahuan (${"%.1f".format(knowAvg)})", knowAvg * 25f, ScoutGold),
                                    ChartSeriesItem("Keterampilan (${"%.1f".format(skillAvg)})", skillAvg * 25f, StatusHadir)
                                )
                            )

                            if (a.coachNotes.isNotBlank()) {
                                HorizontalDivider()
                                Text("Catatan Pembina: ${a.coachNotes}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (canEdit) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconButton(onClick = { viewModel.deleteAssessment(a.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus Penilaian", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showCreateDialog && members.isNotEmpty()) {
        var selectedMember by remember { mutableStateOf(members.first()) }
        var periodLabel by remember { mutableStateOf("Semester Ganjil 2026") }
        var coachNotes by remember { mutableStateOf("") }
        val charScores = remember { mutableStateMapOf<String, Long>().apply { characterAspects.forEach { put(it, 3L) } } }
        val knowScores = remember { mutableStateMapOf<String, Long>().apply { knowledgeAspects.forEach { put(it, 3L) } } }
        val skillScores = remember { mutableStateMapOf<String, Long>().apply { skillAspects.forEach { put(it, 3L) } } }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Input Penilaian Anggota") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SimpleDropdownField(
                        label = "Pilih Anggota",
                        value = "${selectedMember.fullName} (${selectedMember.regu})",
                        options = members.map { "${it.fullName} (${it.regu})" }
                    ) { label ->
                        selectedMember = members.firstOrNull { "${it.fullName} (${it.regu})" == label } ?: members.first()
                    }
                    OutlinedTextField(value = periodLabel, onValueChange = { periodLabel = it }, label = { Text("Periode Penilaian") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Text("Aspek Karakter (1-4)", style = MaterialTheme.typography.titleSmall, color = ScoutRed)
                    characterAspects.forEach { asp ->
                        ScoreRow(asp, charScores[asp] ?: 3L) { charScores[asp] = it }
                    }
                    Text("Aspek Pengetahuan (1-4)", style = MaterialTheme.typography.titleSmall, color = ScoutGold)
                    knowledgeAspects.forEach { asp ->
                        ScoreRow(asp, knowScores[asp] ?: 3L) { knowScores[asp] = it }
                    }
                    Text("Aspek Keterampilan (1-4)", style = MaterialTheme.typography.titleSmall, color = StatusHadir)
                    skillAspects.forEach { asp ->
                        ScoreRow(asp, skillScores[asp] ?: 3L) { skillScores[asp] = it }
                    }

                    OutlinedTextField(value = coachNotes, onValueChange = { coachNotes = it }, label = { Text("Catatan Pembina") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val allVals = charScores.values + knowScores.values + skillScores.values
                    val avg = if (allVals.isEmpty()) 0.0 else allVals.average()
                    viewModel.saveAssessment(
                        MemberAssessment(
                            memberId = selectedMember.id,
                            date = "2026-12-02",
                            periodLabel = periodLabel,
                            characterScores = charScores.toMap(),
                            knowledgeScores = knowScores.toMap(),
                            skillScores = skillScores.toMap(),
                            averageScore = avg,
                            coachNotes = coachNotes,
                            evaluatorName = viewModel.activePortalName.value
                        )
                    )
                    showCreateDialog = false
                }) {
                    Text("Simpan Nilai")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ScoreRow(label: String, value: Long, onSelect: (Long) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("$label (${rubricLabel(value)})", style = MaterialTheme.typography.labelSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1L..4L).forEach { score ->
                FilterChip(
                    selected = value == score,
                    onClick = { onSelect(score) },
                    label = { Text("$score") }
                )
            }
        }
    }
}
