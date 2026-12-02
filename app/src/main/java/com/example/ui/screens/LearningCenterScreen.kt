package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AppRole
import com.example.data.model.LearningMaterial
import com.example.ui.components.BaristamaScrollableTabs
import com.example.ui.components.BaristamaSegmentedTabs
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PillTabItem
import com.example.ui.components.ScoutSymbolIllustration
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalBaristamaConfig
import com.example.ui.theme.ScoutGoldContainer
import com.example.ui.theme.ScoutOnGoldContainer
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusHadirContainer
import com.example.ui.viewmodel.BaristamaViewModel
import com.example.ui.viewmodel.UiState

private val learningCategories = listOf(
    "Semua",
    "A. Pengetahuan Kepramukaan",
    "B. Keterampilan Kepramukaan",
    "C. Pengetahuan Umum",
    "D. Kesehatan dan Keselamatan",
    "E. Pendidikan Karakter"
)

@Composable
fun LearningCenterScreen(
    viewModel: BaristamaViewModel,
    onOpenQuiz: () -> Unit
) {
    val context = LocalContext.current
    val appConfig = LocalBaristamaConfig.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val materialsState by viewModel.materialsState.collectAsStateWithLifecycle()
    val materials = (materialsState as? UiState.Success)?.data.orEmpty()

    var statusTab by remember { mutableIntStateOf(0) } // 0 = Semua, 1 = Selesai, 2 = Belum
    var selectedCategory by remember { mutableStateOf("Semua") }
    var viewingMaterial by remember { mutableStateOf<LearningMaterial?>(null) }
    var editingMaterial by remember { mutableStateOf<LearningMaterial?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }

    val canEdit = activeRole != AppRole.ANGGOTA && !viewModel.isMemberPinSession
    val completedCount = materials.count { it.completed }
    val pendingCount = (materials.size - completedCount).coerceAtLeast(0)

    val filtered = remember(materials, selectedCategory, statusTab) {
        materials.filter { mat ->
            val matchCat = selectedCategory == "Semua" || mat.category == selectedCategory
            val matchStatus = when (statusTab) {
                1 -> mat.completed
                2 -> !mat.completed
                else -> true
            }
            matchCat && matchStatus
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            if (canEdit) {
                FloatingActionButton(
                    onClick = {
                        editingMaterial = null
                        showFormDialog = true
                    },
                    containerColor = primaryColor,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah Bahan Ajar")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            BaristamaSegmentedTabs(
                tabs = listOf(
                    PillTabItem("Semua (${materials.size})"),
                    PillTabItem("Selesai ($completedCount)"),
                    PillTabItem("Belum ($pendingCount)")
                ),
                selectedIndex = statusTab,
                onSelect = { statusTab = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_scout_learning),
                                contentDescription = "Pusat Belajar ${appConfig.appName}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            SectionHeader(
                                title = "Pusat Belajar ${appConfig.appName}",
                                subtitle = "$completedCount dari ${materials.size} materi selesai dipelajari"
                            )
                            if (appConfig.studentAllowQuiz || canEdit) {
                                FilledTonalButton(onClick = onOpenQuiz, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Rounded.Quiz, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Buka Kuis & Latihan Soal Kepramukaan")
                                }
                            }
                        }
                    }
                }

                item {
                    BaristamaScrollableTabs(
                        tabs = learningCategories.map { PillTabItem(it) },
                        selectedIndex = learningCategories.indexOf(selectedCategory).coerceAtLeast(0),
                        onSelect = { selectedCategory = learningCategories[it] }
                    )
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            title = "Belum ada materi di tab ini",
                            subtitle = if (canEdit) "Admin atau Pembina dapat menambahkan bahan ajar baru melalui tombol +." else "Pilih kategori atau tab lain untuk membaca materi kepramukaan."
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { mat ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewingMaterial = mat },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = ScoutGoldContainer, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = mat.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ScoutOnGoldContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        color = if (mat.completed) StatusHadirContainer else MaterialTheme.colorScheme.surfaceContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (mat.completed) "Selesai" else "Belum Selesai",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (mat.completed) StatusHadir else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(mat.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(mat.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { viewModel.toggleMaterialCompleted(mat) }) {
                                        Icon(
                                            if (mat.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (mat.completed) StatusHadir else primaryColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (mat.completed) "Selesai" else "Tandai Selesai")
                                    }
                                    if (canEdit) {
                                        Row {
                                            IconButton(onClick = {
                                                editingMaterial = mat
                                                showFormDialog = true
                                            }) {
                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit Materi")
                                            }
                                            IconButton(onClick = { viewModel.deleteLearningMaterial(mat.id) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus Materi", tint = MaterialTheme.colorScheme.error)
                                            }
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
    }

    viewingMaterial?.let { mat ->
        AlertDialog(
            onDismissRequest = { viewingMaterial = null },
            title = { Text(mat.title) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(mat.category, style = MaterialTheme.typography.labelMedium, color = primaryColor)
                    if (mat.title.contains("Semaphore", ignoreCase = true)) {
                        ScoutSymbolIllustration("SEMAPHORE_A")
                    } else if (mat.title.contains("Morse", ignoreCase = true)) {
                        ScoutSymbolIllustration("MORSE:... --- ...")
                    }
                    Text("Tujuan Pembelajaran:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(mat.objectives, style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    Text("Materi Lengkap:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(mat.content, style = MaterialTheme.typography.bodyMedium)
                    if (mat.videoUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(mat.videoUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Buka Video Pembelajaran")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.toggleMaterialCompleted(mat)
                        viewingMaterial = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text(if (mat.completed) "Buka Kembali" else "Tandai Selesai")
                }
            },
            dismissButton = {
                Row {
                    if (appConfig.studentAllowQuiz || canEdit) {
                        TextButton(onClick = {
                            viewingMaterial = null
                            onOpenQuiz()
                        }) { Text("Latihan Kuis") }
                    }
                    TextButton(onClick = { viewingMaterial = null }) { Text("Tutup") }
                }
            }
        )
    }

    if (showFormDialog) {
        var title by remember { mutableStateOf(editingMaterial?.title ?: "") }
        var category by remember { mutableStateOf(editingMaterial?.category ?: learningCategories[1]) }
        var description by remember { mutableStateOf(editingMaterial?.description ?: "") }
        var objectives by remember { mutableStateOf(editingMaterial?.objectives ?: "") }
        var content by remember { mutableStateOf(editingMaterial?.content ?: "") }
        var videoUrl by remember { mutableStateOf(editingMaterial?.videoUrl ?: "") }

        AlertDialog(
            onDismissRequest = { showFormDialog = false },
            title = { Text(if (editingMaterial == null) "Tambah Bahan Ajar" else "Edit Bahan Ajar") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Materi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField("Kategori", category, learningCategories.drop(1)) { category = it }
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi Singkat") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = objectives, onValueChange = { objectives = it }, label = { Text("Tujuan Pembelajaran") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Materi Lengkap") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text("Tautan Video (Opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveLearningMaterial(
                            (editingMaterial ?: LearningMaterial()).copy(
                                title = title,
                                category = category,
                                description = description.ifBlank { title },
                                objectives = objectives.ifBlank { "Memahami materi $title" },
                                content = content,
                                videoUrl = videoUrl,
                                createdBy = viewModel.activePortalName.value
                            )
                        )
                        showFormDialog = false
                    },
                    enabled = title.trim().length >= 2 && content.trim().length >= 2
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFormDialog = false }) { Text("Batal") }
            }
        )
    }
}
