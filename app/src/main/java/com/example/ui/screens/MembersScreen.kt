package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.AppRole
import com.example.data.model.ScoutMember
import com.example.ui.components.BaristamaEmblem
import com.example.ui.components.EmptyStatePanel
import com.example.ui.theme.ScoutCream
import com.example.ui.theme.ScoutGoldContainer
import com.example.ui.theme.ScoutInk
import com.example.ui.theme.ScoutOnGoldContainer
import com.example.ui.theme.ScoutRed
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusHadirContainer
import com.example.ui.viewmodel.BaristamaViewModel
import com.example.ui.viewmodel.UiState
import com.example.util.ExportUtils
import com.example.util.QrBitmapImage

@Composable
fun MembersScreen(viewModel: BaristamaViewModel) {
    val context = LocalContext.current
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val linkedMemberId by viewModel.linkedMemberId.collectAsStateWithLifecycle()
    val membersState by viewModel.membersState.collectAsStateWithLifecycle()
    val allMembers = (membersState as? UiState.Success)?.data.orEmpty()

    var searchQuery by remember { mutableStateOf("") }
    var reguFilter by remember { mutableStateOf("Semua") }
    var classFilter by remember { mutableStateOf("Semua") }
    var editingMember by remember { mutableStateOf<ScoutMember?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var cardMember by remember { mutableStateOf<ScoutMember?>(null) }

    val canEdit = activeRole != AppRole.ANGGOTA

    val filteredMembers = remember(allMembers, searchQuery, reguFilter, classFilter, activeRole, linkedMemberId) {
        val base = if (activeRole == AppRole.ANGGOTA) {
            allMembers.filter { it.id == linkedMemberId || it.nia.isNotBlank() }
        } else {
            allMembers
        }
        base.filter { m ->
            val matchQuery = searchQuery.isBlank() ||
                m.fullName.contains(searchQuery, ignoreCase = true) ||
                m.nia.contains(searchQuery, ignoreCase = true)
            val matchRegu = reguFilter == "Semua" || m.regu == reguFilter
            val matchClass = classFilter == "Semua" || m.className == classFilter
            matchQuery && matchRegu && matchClass
        }.sortedBy { it.nia }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        uri?.let {
            val headers = listOf("NIA", "Nama Lengkap", "JK", "Kelas", "Regu", "Jabatan", "Status", "Orang Tua", "Telepon")
            val rows = filteredMembers.map { m ->
                listOf(m.nia, m.fullName, m.gender, m.className, m.regu, m.roleInRegu, m.status, m.parentName, m.parentPhone)
            }
            ExportUtils.writeCsvReport(context, it, headers, rows)
                .onSuccess { viewModel.showMessage("Data anggota berhasil diekspor ke Excel/CSV") }
                .onFailure { e -> viewModel.showMessage("Gagal ekspor CSV: ${e.localizedMessage}") }
        }
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        uri?.let {
            val headers = listOf("NIA", "Nama", "Kelas", "Regu", "Jabatan", "Status")
            val rows = filteredMembers.map { m ->
                listOf(m.nia, m.fullName, m.className, m.regu, m.roleInRegu, m.status)
            }
            ExportUtils.writePdfReport(
                context = context,
                uri = it,
                title = "Buku Induk Anggota Baristama",
                subtitle = "Total: ${filteredMembers.size} Anggota • SDN Kencana Indah 02",
                headers = headers,
                rows = rows
            )
                .onSuccess { viewModel.showMessage("Laporan PDF anggota berhasil disimpan") }
                .onFailure { e -> viewModel.showMessage("Gagal ekspor PDF: ${e.localizedMessage}") }
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            ExportUtils.readCsvMembers(context, it)
                .onSuccess { rows -> viewModel.importMembersFromCsvRows(rows) }
                .onFailure { e -> viewModel.showMessage("Gagal baca CSV: ${e.localizedMessage}") }
        }
    }

    Scaffold(
        floatingActionButton = {
            if (canEdit) {
                FloatingActionButton(
                    onClick = {
                        editingMember = null
                        showFormDialog = true
                    },
                    containerColor = ScoutRed,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_member_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Tambah Anggota")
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
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    label = { Text("Cari nama atau NIA anggota...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Semua", "Meong Congkok", "Bougenville").forEach { regu ->
                        FilterChip(
                            selected = reguFilter == regu,
                            onClick = { reguFilter = regu },
                            label = { Text(regu) }
                        )
                    }
                    listOf("Semua", "Kelas 4", "Kelas 5", "Kelas 6").forEach { cls ->
                        if (cls != "Semua") {
                            FilterChip(
                                selected = classFilter == cls,
                                onClick = { classFilter = if (classFilter == cls) "Semua" else cls },
                                label = { Text(cls) }
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (canEdit) {
                        FilledTonalButton(onClick = { importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "*/*")) }) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Impor Excel/CSV")
                        }
                    }
                    OutlinedButton(onClick = { exportCsvLauncher.launch("Baristama_Anggota.csv") }) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor Excel")
                    }
                    OutlinedButton(onClick = { exportPdfLauncher.launch("Baristama_Anggota.pdf") }) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor PDF")
                    }
                }
            }

            if (filteredMembers.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.Badge,
                        title = "Belum ada anggota ditemukan",
                        subtitle = "Coba ubah kata kunci pencarian atau tambah anggota baru."
                    )
                }
            } else {
                items(filteredMembers, key = { it.id }) { member ->
                    MemberCardRow(
                        member = member,
                        canEdit = canEdit,
                        onOpenCard = { cardMember = member },
                        onEdit = {
                            editingMember = member
                            showFormDialog = true
                        },
                        onDelete = { viewModel.deleteMember(member.id) }
                    )
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showFormDialog) {
        MemberFormDialog(
            initial = editingMember,
            onDismiss = { showFormDialog = false },
            onSave = { member ->
                viewModel.saveMember(member)
                showFormDialog = false
            }
        )
    }

    cardMember?.let { member ->
        DigitalMemberCardDialog(
            member = member,
            onDismiss = { cardMember = null }
        )
    }
}

@Composable
private fun MemberCardRow(
    member: ScoutMember,
    canEdit: Boolean,
    onOpenCard: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenCard),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (member.photoUri.isNotBlank()) {
                AsyncImage(
                    model = member.photoUri,
                    contentDescription = member.fullName,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (member.regu == "Meong Congkok") ScoutRed.copy(alpha = 0.14f) else ScoutGoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = member.fullName.take(2).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (member.regu == "Meong Congkok") ScoutRed else ScoutOnGoldContainer
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = member.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${member.nia} • ${member.className} • ${member.regu}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(color = ScoutGoldContainer, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = member.roleInRegu,
                            style = MaterialTheme.typography.labelSmall,
                            color = ScoutOnGoldContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(color = StatusHadirContainer, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = member.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusHadir,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            IconButton(onClick = onOpenCard) {
                Icon(Icons.Rounded.QrCode2, contentDescription = "Kartu Digital & QR", tint = ScoutRed)
            }
            if (canEdit) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit Anggota")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus Anggota", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun DigitalMemberCardDialog(
    member: ScoutMember,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kartu Anggota Digital") },
        text = {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ScoutCream),
                border = BorderStroke(2.dp, ScoutRed)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(ScoutRed, Color(0xFF881313))))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BaristamaEmblem(size = 38.dp)
                            Column {
                                Text("KARTU TANDA ANGGOTA", style = MaterialTheme.typography.labelSmall, color = ScoutGoldContainer)
                                Text("Baristama • SDN Kencana Indah 02", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Gudep 22.119–22.120 • Kwarran Rancaekek", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(member.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ScoutInk)
                        Text("NIA: ${member.nia} • ${member.className}", style = MaterialTheme.typography.bodyMedium, color = ScoutRed, fontWeight = FontWeight.SemiBold)
                        Text("Regu ${member.regu} (${member.roleInRegu})", style = MaterialTheme.typography.bodySmall)

                        HorizontalDivider()

                        QrBitmapImage(
                            content = member.qrCode.ifBlank { "BARISTAMA:${member.nia}" },
                            contentDescription = "QR Code ${member.fullName}",
                            modifier = Modifier
                                .size(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(8.dp)
                        )
                        Text(
                            text = member.qrCode.ifBlank { "BARISTAMA:${member.nia}" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider()
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("TTL: ${member.birthPlace.ifBlank { "-" }}, ${member.birthDate.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                            Text("Wali: ${member.parentName.ifBlank { "-" }} (${member.parentPhone.ifBlank { "-" }})", style = MaterialTheme.typography.bodySmall)
                            Text("Alamat: ${member.address.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                            Text("Bergabung: ${member.joinDate.ifBlank { "-" }} • Status: ${member.status}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemberFormDialog(
    initial: ScoutMember?,
    onDismiss: () -> Unit,
    onSave: (ScoutMember) -> Unit
) {
    var nia by remember { mutableStateOf(initial?.nia ?: "22119-") }
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var gender by remember { mutableStateOf(initial?.gender ?: "Putra") }
    var birthPlace by remember { mutableStateOf(initial?.birthPlace ?: "Bandung") }
    var birthDate by remember { mutableStateOf(initial?.birthDate ?: "2015-05-10") }
    var className by remember { mutableStateOf(initial?.className ?: "Kelas 5") }
    var regu by remember { mutableStateOf(initial?.regu ?: "Meong Congkok") }
    var roleInRegu by remember { mutableStateOf(initial?.roleInRegu ?: "Anggota") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var parentName by remember { mutableStateOf(initial?.parentName ?: "") }
    var parentPhone by remember { mutableStateOf(initial?.parentPhone ?: "") }
    var joinDate by remember { mutableStateOf(initial?.joinDate ?: "2026-07-15") }
    var status by remember { mutableStateOf(initial?.status ?: "Aktif") }
    var photoUri by remember { mutableStateOf(initial?.photoUri ?: "") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { photoUri = it.toString() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Anggota Baru" else "Edit Data Anggota") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (photoUri.isBlank()) "Pilih Foto Anggota" else "Foto Dipilih (Ganti)")
                }

                OutlinedTextField(value = nia, onValueChange = { nia = it }, label = { Text("Nomor Induk Anggota (NIA)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nama Lengkap") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Putra", "Putri").forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = {
                                gender = g
                                regu = if (g == "Putri") "Bougenville" else "Meong Congkok"
                            },
                            label = { Text(g) }
                        )
                    }
                }

                SimpleDropdownField("Kelas", className, listOf("Kelas 4", "Kelas 5", "Kelas 6")) { className = it }
                SimpleDropdownField("Regu", regu, listOf("Meong Congkok", "Bougenville")) { regu = it }
                SimpleDropdownField("Jabatan", roleInRegu, listOf("Pinru", "Wapinru", "Sekretaris", "Bendahara", "Logistik", "P3K", "Anggota")) { roleInRegu = it }
                OutlinedTextField(value = birthPlace, onValueChange = { birthPlace = it }, label = { Text("Tempat Lahir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = birthDate, onValueChange = { birthDate = it }, label = { Text("Tanggal Lahir (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text("Nama Orang Tua/Wali") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = parentPhone, onValueChange = { parentPhone = it }, label = { Text("No. Telepon Orang Tua/Wali") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = joinDate, onValueChange = { joinDate = it }, label = { Text("Tanggal Bergabung") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                SimpleDropdownField("Status", status, listOf("Aktif", "Tidak Aktif", "Alumni")) { status = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanNia = nia.trim()
                    onSave(
                        (initial ?: ScoutMember()).copy(
                            nia = cleanNia,
                            fullName = fullName.trim(),
                            gender = gender,
                            birthPlace = birthPlace,
                            birthDate = birthDate,
                            className = className,
                            regu = regu,
                            roleInRegu = roleInRegu,
                            address = address,
                            parentName = parentName,
                            parentPhone = parentPhone,
                            joinDate = joinDate,
                            status = status,
                            photoUri = photoUri,
                            qrCode = "BARISTAMA:$cleanNia"
                        )
                    )
                },
                enabled = nia.trim().length >= 2 && fullName.trim().length >= 2
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onSelected(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}
