package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Achievement
import com.example.data.model.AppRole
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.LocalBaristamaConfig
import com.example.ui.theme.ScoutGold
import com.example.ui.theme.ScoutGoldContainer
import com.example.ui.theme.ScoutOnGoldContainer
import com.example.ui.viewmodel.BaristamaViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun AchievementsScreen(viewModel: BaristamaViewModel) {
    val appConfig = LocalBaristamaConfig.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val achievementsState by viewModel.achievementsState.collectAsStateWithLifecycle()
    val list = (achievementsState as? UiState.Success)?.data.orEmpty().sortedByDescending { it.date }

    var editingItem by remember { mutableStateOf<Achievement?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val canEdit = activeRole != AppRole.ANGGOTA && !viewModel.isMemberPinSession
    val juara1Count = list.count { it.rank.contains("1") || it.rank.contains("Umum", ignoreCase = true) }
    val year2026Count = list.count { it.date.startsWith("2026") }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            if (canEdit) {
                FloatingActionButton(
                    onClick = {
                        editingItem = null
                        showDialog = true
                    },
                    containerColor = primaryColor,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah Prestasi")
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
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_scout_trophy),
                            contentDescription = "Galeri Prestasi ${appConfig.appName}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        SectionHeader("Prestasi & Penghargaan ${appConfig.appName}", "Rekap piala dan piagam ${appConfig.schoolName}")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatMetricCard("Total Prestasi", "${list.size}", "Tahun 2026: $year2026Count piala", Icons.Rounded.EmojiEvents, ScoutGold, Modifier.weight(1f))
                            StatMetricCard("Juara 1 / Umum", "$juara1Count", "Kwarran ${appConfig.kwarranName} & Kwarcab", Icons.Rounded.EmojiEvents, primaryColor, Modifier.weight(1f))
                        }
                    }
                }
            }

            if (list.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "Belum ada catatan prestasi",
                        subtitle = if (canEdit) "Tambahkan piala dan piagam kejuaraan Gugus Depan." else "Catatan kejuaraan gugus depan akan muncul di sini."
                    )
                }
            } else {
                items(list, key = { it.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (item.photoUri.isNotBlank()) {
                                AsyncImage(
                                    model = item.photoUri,
                                    contentDescription = item.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(color = ScoutGoldContainer, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = item.rank,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ScoutOnGoldContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(item.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${item.level} • ${item.competitionCategory}", style = MaterialTheme.typography.bodySmall, color = primaryColor)
                            Text("Peraih: ${item.participantOrRegu}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            if (item.description.isNotBlank()) {
                                Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (item.certificateNote.isNotBlank()) {
                                Text("Sertifikat: ${item.certificateNote}", style = MaterialTheme.typography.labelSmall)
                            }
                            if (canEdit) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconButton(onClick = {
                                        editingItem = item
                                        showDialog = true
                                    }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit Prestasi") }
                                    IconButton(onClick = { viewModel.deleteAchievement(item.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus Prestasi", tint = MaterialTheme.colorScheme.error)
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

    if (showDialog) {
        var title by remember { mutableStateOf(editingItem?.title ?: "") }
        var level by remember { mutableStateOf(editingItem?.level ?: "Kwartir Ranting ${appConfig.kwarranName}") }
        var date by remember { mutableStateOf(editingItem?.date ?: "2026-12-02") }
        var participant by remember { mutableStateOf(editingItem?.participantOrRegu ?: "Regu ${appConfig.reguPutraName}") }
        var category by remember { mutableStateOf(editingItem?.competitionCategory ?: "PBB & Ketangkasan") }
        var rank by remember { mutableStateOf(editingItem?.rank ?: "Juara 1") }
        var desc by remember { mutableStateOf(editingItem?.description ?: "") }
        var cert by remember { mutableStateOf(editingItem?.certificateNote ?: "") }
        var photoUri by remember { mutableStateOf(editingItem?.photoUri ?: "") }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let { photoUri = it.toString() }
        }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingItem == null) "Tambah Prestasi Baru" else "Edit Prestasi") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (photoUri.isBlank()) "Pilih Foto Dokumentasi" else "Foto Dipilih (Ganti)")
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nama Kejuaraan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField(
                        "Tingkat",
                        level,
                        listOf(
                            "Gugus Depan ${appConfig.gudepNumber}",
                            "Kwartir Ranting ${appConfig.kwarranName}",
                            "Kwartir Cabang Kab. Bandung",
                            "Kwartir Daerah Jawa Barat"
                        )
                    ) { level = it }
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Tanggal (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = participant, onValueChange = { participant = it }, label = { Text("Peserta / Regu") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Kategori Lomba") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField("Peringkat", rank, listOf("Juara 1", "Juara 2", "Juara 3", "Juara Harapan", "Juara Umum")) { rank = it }
                    OutlinedTextField(value = cert, onValueChange = { cert = it }, label = { Text("Nomor Piagam / Sertifikat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Keterangan") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveAchievement(
                            (editingItem ?: Achievement()).copy(
                                title = title,
                                level = level,
                                date = date,
                                participantOrRegu = participant,
                                competitionCategory = category,
                                rank = rank,
                                description = desc,
                                certificateNote = cert,
                                photoUri = photoUri
                            )
                        )
                        showDialog = false
                    },
                    enabled = title.trim().length >= 2
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}
