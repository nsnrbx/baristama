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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.StaffAccount
import com.example.ui.components.BaristamaEmblem
import com.example.ui.components.BaristamaScrollableTabs
import com.example.ui.components.BaristamaSegmentedTabs
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PhotoCropResizeDialog
import com.example.ui.components.PillTabItem
import com.example.ui.components.RoleBadgePill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ScoutCream
import com.example.ui.theme.ScoutGold
import com.example.ui.theme.ScoutGoldContainer
import com.example.ui.theme.ScoutInk
import com.example.ui.theme.ScoutOnGoldContainer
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
    val appConfig by viewModel.appConfigState.collectAsStateWithLifecycle()
    val membersState by viewModel.membersState.collectAsStateWithLifecycle()
    val staffState by viewModel.staffAccountsState.collectAsStateWithLifecycle()

    val allMembers = (membersState as? UiState.Success)?.data.orEmpty()
    val staffAccounts = (staffState as? UiState.Success)?.data.orEmpty()
    val accountByMemberId = remember(staffAccounts) {
        staffAccounts.filter { it.linkedMemberId.isNotBlank() }.associateBy { it.linkedMemberId }
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Anggota, 1: Akun PIN, 2: Kartu & QR
    var searchQuery by remember { mutableStateOf("") }
    var reguFilter by remember { mutableStateOf("Semua") }
    var classFilter by remember { mutableStateOf("Semua") }
    var editingMember by remember { mutableStateOf<ScoutMember?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var cardMember by remember { mutableStateOf<ScoutMember?>(null) }
    var accountDialogSeed by remember { mutableStateOf<StaffAccount?>(null) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var photoEditTargetMember by remember { mutableStateOf<ScoutMember?>(null) }
    var quickPhotoSourceUri by remember { mutableStateOf<Uri?>(null) }

    val quickPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            quickPhotoSourceUri = uri
        } else {
            photoEditTargetMember = null
        }
    }

    val canEdit = activeRole != AppRole.ANGGOTA && !viewModel.isMemberPinSession
    val isAdmin = activeRole == AppRole.ADMIN && !viewModel.isMemberPinSession
    val primaryColor = MaterialTheme.colorScheme.primary

    val reguOptions = listOf(appConfig.reguPutraName, appConfig.reguPutriName).distinct()

    val filteredMembers = remember(allMembers, searchQuery, reguFilter, classFilter) {
        allMembers.filter { m ->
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
                title = "Buku Induk Anggota ${appConfig.appName}",
                subtitle = "Total: ${filteredMembers.size} Anggota • ${appConfig.schoolName}",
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

    val shareAccountsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let {
            ExportUtils.writeTextFile(context, it, viewModel.exportPortalShareJson())
                .onSuccess { viewModel.showMessage("Berkas akun anggota (.json) disimpan") }
                .onFailure { e -> viewModel.showMessage("Gagal ekspor berkas: ${e.localizedMessage}") }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            if (canEdit && selectedTab != 2) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 1 && isAdmin) {
                            accountDialogSeed = StaffAccount(role = AppRole.ANGGOTA.name)
                            showAccountDialog = true
                        } else {
                            editingMember = null
                            showFormDialog = true
                        }
                    },
                    containerColor = primaryColor,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_member_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = if (selectedTab == 1) "Buat Akun PIN" else "Tambah Anggota")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                BaristamaSegmentedTabs(
                    tabs = listOf(
                        PillTabItem("Anggota (${allMembers.size})", Icons.Rounded.Groups, "members_tab_list"),
                        PillTabItem("Akun PIN (${staffAccounts.size})", Icons.Rounded.Key, "members_tab_accounts"),
                        PillTabItem("Kartu QR", Icons.Rounded.QrCode2, "members_tab_qr")
                    ),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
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
                            val reguFilterList = listOf("Semua") + reguOptions
                            BaristamaScrollableTabs(
                                tabs = reguFilterList.map { PillTabItem(it) },
                                selectedIndex = reguFilterList.indexOf(reguFilter).coerceAtLeast(0),
                                onSelect = { reguFilter = reguFilterList[it] }
                            )
                        }

                        item {
                            val classList = listOf("Semua", "Kelas 4", "Kelas 5", "Kelas 6")
                            BaristamaScrollableTabs(
                                tabs = classList.map { PillTabItem(if (it == "Semua") "Semua Kelas" else it) },
                                selectedIndex = classList.indexOf(classFilter).coerceAtLeast(0),
                                onSelect = { classFilter = classList[it] }
                            )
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
                                OutlinedButton(onClick = { exportCsvLauncher.launch("${appConfig.appName}_Anggota.csv") }) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ekspor Excel")
                                }
                                OutlinedButton(onClick = { exportPdfLauncher.launch("${appConfig.appName}_Anggota.pdf") }) {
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
                                    title = "Belum ada data anggota",
                                    subtitle = "Tambahkan anggota pramuka baru lewat tombol + di kanan bawah atau impor CSV."
                                )
                            }
                        } else {
                            items(filteredMembers, key = { it.id }) { member ->
                                val linkedAccount = accountByMemberId[member.id]
                                MemberCardRow(
                                    member = member,
                                    linkedAccount = linkedAccount,
                                    canEdit = canEdit,
                                    isAdmin = isAdmin,
                                    reguPutraName = appConfig.reguPutraName,
                                    onOpenCard = { cardMember = member },
                                    onManagePin = {
                                        val suggestedUser = member.fullName.lowercase()
                                            .replace(" ", "")
                                            .filter { it.isLetterOrDigit() }
                                            .take(12)
                                            .ifBlank { member.nia.filter { it.isLetterOrDigit() } }
                                        accountDialogSeed = linkedAccount ?: StaffAccount(
                                            username = suggestedUser,
                                            pinCode = member.nia.filter { it.isDigit() }.takeLast(4).padStart(4, '1'),
                                            fullName = member.fullName,
                                            role = AppRole.ANGGOTA.name,
                                            linkedMemberId = member.id,
                                            active = true
                                        )
                                        showAccountDialog = true
                                    },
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

                1 -> {
                    // MEMBER / STAFF USERNAME & PIN ACCOUNTS TAB
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            SectionHeader(
                                title = "Daftar Akun Login (Username & PIN)",
                                subtitle = "Anggota Pramuka masuk aplikasi menggunakan Username & PIN di sini (bukan Akun Google)."
                            )
                        }
                        if (isAdmin) {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            accountDialogSeed = StaffAccount(role = AppRole.ANGGOTA.name)
                                            showAccountDialog = true
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Buat Akun PIN")
                                    }
                                    OutlinedButton(
                                        onClick = { shareAccountsLauncher.launch("Akun_Anggota_${appConfig.appName}.json") },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Ekspor (.json)")
                                    }
                                }
                            }
                        }
                        if (staffAccounts.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Rounded.Key,
                                    title = "Belum ada akun Username & PIN",
                                    subtitle = "Admin dapat membuat akun siswa di tab Anggota (ikon kunci) atau lewat tombol Buat Akun PIN."
                                )
                            }
                        } else {
                            items(staffAccounts, key = { it.id }) { acc ->
                                val linked = allMembers.firstOrNull { it.id == acc.linkedMemberId }
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = acc.fullName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Username: ${acc.username}  •  PIN: ${acc.pinCode}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = primaryColor,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = linked?.let { "NIA ${it.nia} • ${it.regu}" }
                                                        ?: if (acc.active) "Status: Aktif" else "Status: Nonaktif",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            RoleBadgePill(acc.appRole)
                                        }
                                        if (isAdmin) {
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TextButton(
                                                    onClick = {
                                                        accountDialogSeed = acc
                                                        showAccountDialog = true
                                                    },
                                                    modifier = Modifier.heightIn(min = 40.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Edit Akun", style = MaterialTheme.typography.labelMedium)
                                                }
                                                TextButton(
                                                    onClick = { viewModel.deleteStaffAccount(acc.id) },
                                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                    modifier = Modifier.heightIn(min = 40.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Hapus", style = MaterialTheme.typography.labelMedium)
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

                else -> {
                    // DIGITAL MEMBER CARDS & QR TAB
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            SectionHeader(
                                title = "Kartu Anggota Digital & QR Code",
                                subtitle = "Tampilan kartu lengkap dengan foto siswa dan QR absensi"
                            )
                        }
                        if (filteredMembers.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Rounded.QrCode2,
                                    title = "Belum ada kartu anggota",
                                    subtitle = "Tambahkan anggota di tab Anggota agar kartu QR otomatis tersedia."
                                )
                            }
                        } else {
                            items(filteredMembers, key = { it.id }) { member ->
                                val isPutra = member.regu.equals(appConfig.reguPutraName, ignoreCase = true) || member.gender == "Putra"
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { cardMember = member },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            // Student Photo Portrait
                                            if (member.photoUri.isNotBlank()) {
                                                AsyncImage(
                                                    model = member.photoUri,
                                                    contentDescription = "Foto ${member.fullName}",
                                                    modifier = Modifier
                                                        .size(64.dp)
                                                        .clip(RoundedCornerShape(14.dp)),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(64.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (isPutra) primaryColor.copy(alpha = 0.14f) else ScoutGoldContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = member.fullName.trim().take(2).uppercase(),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isPutra) primaryColor else ScoutOnGoldContainer
                                                    )
                                                }
                                            }

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = member.fullName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "NIA: ${member.nia} • ${member.className}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = primaryColor,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Regu ${member.regu} (${member.roleInRegu})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            QrBitmapImage(
                                                content = member.qrCode.ifBlank { "${appConfig.appName.uppercase()}:${member.nia}" },
                                                contentDescription = "QR ${member.fullName}",
                                                modifier = Modifier
                                                    .size(58.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White)
                                                    .padding(4.dp)
                                            )
                                        }

                                        if (canEdit) {
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    TextButton(
                                                        onClick = {
                                                            photoEditTargetMember = member
                                                            quickPhotoPicker.launch(
                                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                            )
                                                        },
                                                        modifier = Modifier
                                                            .heightIn(min = 48.dp)
                                                            .testTag("card_pick_photo_${member.id}")
                                                    ) {
                                                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(5.dp))
                                                        Text(
                                                            text = if (member.photoUri.isBlank()) "Tambah Foto" else "Ganti Foto",
                                                            style = MaterialTheme.typography.labelMedium
                                                        )
                                                    }
                                                    if (member.photoUri.isNotBlank()) {
                                                        TextButton(
                                                            onClick = {
                                                                photoEditTargetMember = member
                                                                quickPhotoSourceUri = Uri.parse(member.photoUri)
                                                            },
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("card_resize_photo_${member.id}")
                                                        ) {
                                                            Icon(Icons.Rounded.Crop, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(Modifier.width(5.dp))
                                                            Text("Edit / Resize", style = MaterialTheme.typography.labelMedium)
                                                        }
                                                    }
                                                }
                                                TextButton(
                                                    onClick = { cardMember = member },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Lihat KTA", style = MaterialTheme.typography.labelMedium)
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
        }
    }

    if (showFormDialog) {
        MemberFormDialog(
            initial = editingMember,
            reguPutraName = appConfig.reguPutraName,
            reguPutriName = appConfig.reguPutriName,
            appPrefix = appConfig.appName.uppercase(),
            onDismiss = { showFormDialog = false },
            onSave = { member ->
                viewModel.saveMember(member)
                showFormDialog = false
            }
        )
    }

    if (showAccountDialog) {
        StaffAccountDialog(
            initial = accountDialogSeed,
            members = allMembers,
            onDismiss = { showAccountDialog = false },
            onSave = { acc ->
                viewModel.saveStaffAccount(acc)
                showAccountDialog = false
            }
        )
    }

    cardMember?.let { member ->
        DigitalMemberCardDialog(
            member = member,
            onDismiss = { cardMember = null }
        )
    }

    val cropTarget = photoEditTargetMember
    val cropSource = quickPhotoSourceUri
    if (cropTarget != null && cropSource != null) {
        PhotoCropResizeDialog(
            sourceUri = cropSource,
            onDismiss = {
                quickPhotoSourceUri = null
                photoEditTargetMember = null
            },
            onApply = { savedUri ->
                viewModel.saveMember(cropTarget.copy(photoUri = savedUri))
                quickPhotoSourceUri = null
                photoEditTargetMember = null
            }
        )
    }
}

@Composable
private fun MemberCardRow(
    member: ScoutMember,
    linkedAccount: StaffAccount?,
    canEdit: Boolean,
    isAdmin: Boolean,
    reguPutraName: String,
    onOpenCard: () -> Unit,
    onManagePin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val isPutra = member.regu.equals(reguPutraName, ignoreCase = true) || member.gender == "Putra"
    val statusBg = if (member.status == "Aktif") StatusHadirContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val statusFg = if (member.status == "Aktif") StatusHadir else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenCard),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Info Row: Avatar + Full-width Student Name & Meta + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (member.photoUri.isNotBlank()) {
                    AsyncImage(
                        model = member.photoUri,
                        contentDescription = member.fullName,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (isPutra) primaryColor.copy(alpha = 0.14f) else ScoutGoldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = member.fullName.trim().take(2).uppercase(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isPutra) primaryColor else ScoutOnGoldContainer
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = member.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(color = statusBg, shape = RoundedCornerShape(999.dp)) {
                            Text(
                                text = member.status,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = statusFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "NIA ${member.nia} • ${member.className} • ${member.regu}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = ScoutGoldContainer, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = member.roleInRegu,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = ScoutOnGoldContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        if (linkedAccount != null) {
                            Surface(color = primaryColor.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "@${linkedAccount.username}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Precision Action Strip (keeps top row wide, readable, and aligned)
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isAdmin) {
                        Surface(
                            color = if (linkedAccount != null) StatusHadirContainer else primaryColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onManagePin)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = "Kelola Akun PIN",
                                    tint = if (linkedAccount != null) StatusHadir else primaryColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (linkedAccount != null) "PIN Aktif" else "Buat PIN",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (linkedAccount != null) StatusHadir else primaryColor
                                )
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenCard)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = "Kartu Digital & QR",
                                tint = primaryColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Kartu QR",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (canEdit) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Anggota",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Hapus Anggota",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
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
    val primaryColor = MaterialTheme.colorScheme.primary
    val config = com.example.ui.theme.LocalBaristamaConfig.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kartu Anggota Digital") },
        text = {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ScoutCream),
                border = BorderStroke(2.dp, primaryColor)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(primaryColor, primaryColor.copy(alpha = 0.78f))))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BaristamaEmblem(size = 38.dp)
                            Column {
                                Text("KARTU TANDA ANGGOTA", style = MaterialTheme.typography.labelSmall, color = ScoutGoldContainer)
                                Text("${config.appName} • ${config.schoolName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Gudep ${config.gudepNumber} • Kwarran ${config.kwarranName}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(2.dp, ScoutGold),
                                color = Color.White,
                                modifier = Modifier.size(84.dp)
                            ) {
                                if (member.photoUri.isNotBlank()) {
                                    AsyncImage(
                                        model = member.photoUri,
                                        contentDescription = "Foto ${member.fullName}",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(primaryColor.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = member.fullName.trim().take(2).uppercase(),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = primaryColor
                                        )
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(member.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ScoutInk)
                                Text("NIA: ${member.nia}", style = MaterialTheme.typography.bodyMedium, color = primaryColor, fontWeight = FontWeight.Bold)
                                Text("${member.className} • Regu ${member.regu}", style = MaterialTheme.typography.bodySmall, color = ScoutInk)
                                Surface(color = ScoutGoldContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = member.roleInRegu,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ScoutOnGoldContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider()

                        QrBitmapImage(
                            content = member.qrCode.ifBlank { "${config.appName.uppercase()}:${member.nia}" },
                            contentDescription = "QR Code ${member.fullName}",
                            modifier = Modifier
                                .size(144.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(8.dp)
                        )
                        Text(
                            text = member.qrCode.ifBlank { "${config.appName.uppercase()}:${member.nia}" },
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

@Composable
private fun MemberFormDialog(
    initial: ScoutMember?,
    reguPutraName: String,
    reguPutriName: String,
    appPrefix: String,
    onDismiss: () -> Unit,
    onSave: (ScoutMember) -> Unit
) {
    var nia by remember { mutableStateOf(initial?.nia ?: "22119-") }
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var gender by remember { mutableStateOf(initial?.gender ?: "Putra") }
    var birthPlace by remember { mutableStateOf(initial?.birthPlace ?: "Bandung") }
    var birthDate by remember { mutableStateOf(initial?.birthDate ?: "2015-05-10") }
    var className by remember { mutableStateOf(initial?.className ?: "Kelas 5") }
    var regu by remember { mutableStateOf(initial?.regu ?: reguPutraName) }
    var roleInRegu by remember { mutableStateOf(initial?.roleInRegu ?: "Anggota") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var parentName by remember { mutableStateOf(initial?.parentName ?: "") }
    var parentPhone by remember { mutableStateOf(initial?.parentPhone ?: "") }
    var joinDate by remember { mutableStateOf(initial?.joinDate ?: "2026-07-15") }
    var status by remember { mutableStateOf(initial?.status ?: "Aktif") }
    var photoUri by remember { mutableStateOf(initial?.photoUri ?: "") }
    var pendingCropSourceUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { pendingCropSourceUri = it }
    }

    val reguList = listOf(reguPutraName, reguPutriName).distinct()
    val primaryColor = MaterialTheme.colorScheme.primary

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
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (photoUri.isNotBlank()) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = "Pratinjau foto anggota",
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(primaryColor.copy(alpha = 0.10f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Belum ada foto",
                                    tint = primaryColor,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (photoUri.isBlank()) "Pilih & Edit Foto" else "Ganti Foto")
                            }
                            if (photoUri.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { pendingCropSourceUri = Uri.parse(photoUri) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Crop, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Resize", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = { photoUri = "" },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus Foto", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(value = nia, onValueChange = { nia = it }, label = { Text("Nomor Induk Anggota (NIA)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nama Lengkap") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Putra", "Putri").forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = {
                                gender = g
                                regu = if (g == "Putri") reguPutriName else reguPutraName
                            },
                            label = { Text(g) }
                        )
                    }
                }

                SimpleDropdownField("Kelas", className, listOf("Kelas 4", "Kelas 5", "Kelas 6")) { className = it }
                SimpleDropdownField("Regu", regu, reguList) { regu = it }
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
                            qrCode = "${appPrefix.ifBlank { "BARISTAMA" }}:$cleanNia"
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

    pendingCropSourceUri?.let { cropUri ->
        PhotoCropResizeDialog(
            sourceUri = cropUri,
            onDismiss = { pendingCropSourceUri = null },
            onApply = { savedUri ->
                photoUri = savedUri
                pendingCropSourceUri = null
            }
        )
    }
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
