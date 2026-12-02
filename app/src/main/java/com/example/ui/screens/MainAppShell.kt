package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.signOut
import com.example.data.model.AppRole
import com.example.data.model.NavMenu
import com.example.data.model.StaffAccount
import com.example.ui.components.BaristamaWordmark
import com.example.ui.components.RoleBadgePill
import com.example.ui.theme.ScoutRed
import com.example.ui.theme.ScoutRedContainer
import com.example.ui.viewmodel.BaristamaViewModel
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch

fun navIconFor(menu: NavMenu): ImageVector = when (menu) {
    NavMenu.DASHBOARD -> Icons.Rounded.Dashboard
    NavMenu.MEMBERS -> Icons.Rounded.Groups
    NavMenu.ATTENDANCE -> Icons.Rounded.FactCheck
    NavMenu.ANALYTICS -> Icons.Rounded.Assessment
    NavMenu.LEARNING -> Icons.AutoMirrored.Rounded.MenuBook
    NavMenu.QUIZ -> Icons.Rounded.Quiz
    NavMenu.AGENDA -> Icons.Rounded.CalendarMonth
    NavMenu.ASSESSMENT -> Icons.Rounded.Badge
    NavMenu.ACHIEVEMENTS -> Icons.Rounded.EmojiEvents
    NavMenu.ADMINISTRATION -> Icons.Rounded.FolderShared
    NavMenu.INVENTORY -> Icons.Rounded.Inventory2
    NavMenu.GALLERY -> Icons.Rounded.PhotoLibrary
    NavMenu.SETTINGS -> Icons.Rounded.Settings
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(viewModel: BaristamaViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val activePortalName by viewModel.activePortalName.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val staffState by viewModel.staffAccountsState.collectAsStateWithLifecycle()

    var currentMenu by rememberSaveable { mutableStateOf(NavMenu.DASHBOARD) }
    var showRoleDialog by rememberSaveable { mutableStateOf(false) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    if (currentMenu != NavMenu.DASHBOARD) {
        BackHandler { currentMenu = NavMenu.DASHBOARD }
    }

    val visibleMenus = remember(activeRole) {
        when (activeRole) {
            AppRole.ADMIN -> NavMenu.entries.toList()
            AppRole.PEMBINA -> NavMenu.entries.toList()
            AppRole.ANGGOTA -> listOf(
                NavMenu.DASHBOARD,
                NavMenu.MEMBERS,
                NavMenu.ANALYTICS,
                NavMenu.LEARNING,
                NavMenu.QUIZ,
                NavMenu.AGENDA,
                NavMenu.ASSESSMENT,
                NavMenu.ACHIEVEMENTS,
                NavMenu.GALLERY,
                NavMenu.SETTINGS
            )
        }
    }

    LaunchedEffect(visibleMenus) {
        if (currentMenu !in visibleMenus) {
            currentMenu = NavMenu.DASHBOARD
        }
    }

    val bottomTabs = remember(visibleMenus) {
        listOf(
            NavMenu.DASHBOARD,
            NavMenu.MEMBERS,
            if (NavMenu.ATTENDANCE in visibleMenus) NavMenu.ATTENDANCE else NavMenu.QUIZ,
            NavMenu.LEARNING,
            NavMenu.AGENDA
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            BaristamaWordmark(showTagline = true)
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .clickable {
                                    scope.launch { drawerState.close() }
                                    showRoleDialog = true
                                },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = activePortalName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "SDN Kencana Indah 02",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                RoleBadgePill(activeRole)
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        visibleMenus.forEach { menu ->
                            NavigationDrawerItem(
                                label = { Text(menu.title) },
                                selected = currentMenu == menu,
                                onClick = {
                                    currentMenu = menu
                                    scope.launch { drawerState.close() }
                                },
                                icon = {
                                    Icon(navIconFor(menu), contentDescription = menu.title)
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = ScoutRedContainer,
                                    selectedIconColor = ScoutRed,
                                    selectedTextColor = ScoutRed
                                ),
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 2.dp)
                                    .testTag("drawer_nav_${menu.route}")
                            )
                        }
                    }
                }
            }
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        header = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Buka semua menu")
                            }
                        }
                    ) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            visibleMenus.forEach { menu ->
                                NavigationRailItem(
                                    selected = currentMenu == menu,
                                    onClick = { currentMenu = menu },
                                    icon = { Icon(navIconFor(menu), contentDescription = menu.title) },
                                    label = { Text(menu.shortLabel, maxLines = 1) }
                                )
                            }
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = ScoutRed,
                                titleContentColor = Color.White,
                                navigationIconContentColor = Color.White,
                                actionIconContentColor = Color.White
                            ),
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_drawer_button")
                                ) {
                                    Icon(Icons.Rounded.Menu, contentDescription = "Menu Navigasi")
                                }
                            },
                            title = {
                                Column {
                                    Text(
                                        text = currentMenu.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Baristama • Gudep 22.119–22.120",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            },
                            actions = {
                                Surface(
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(999.dp),
                                    modifier = Modifier
                                        .padding(end = 10.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { showRoleDialog = true }
                                        .testTag("role_switcher_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = activeRole.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            Icons.Rounded.SwapHoriz,
                                            contentDescription = "Ganti Peran",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!isWideScreen) {
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ) {
                                bottomTabs.forEach { tab ->
                                    NavigationBarItem(
                                        selected = currentMenu == tab,
                                        onClick = { currentMenu = tab },
                                        icon = { Icon(navIconFor(tab), contentDescription = tab.title) },
                                        label = { Text(tab.shortLabel, maxLines = 1) },
                                        modifier = Modifier.testTag("bottom_nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                    ) {
                        Crossfade(targetState = currentMenu, label = "menu_crossfade") { menu ->
                            when (menu) {
                                NavMenu.DASHBOARD -> DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigate = { currentMenu = it }
                                )
                                NavMenu.MEMBERS -> MembersScreen(viewModel = viewModel)
                                NavMenu.ATTENDANCE -> AttendanceScreen(viewModel = viewModel)
                                NavMenu.ANALYTICS -> AnalyticsScreen(viewModel = viewModel)
                                NavMenu.LEARNING -> LearningCenterScreen(
                                    viewModel = viewModel,
                                    onOpenQuiz = { currentMenu = NavMenu.QUIZ }
                                )
                                NavMenu.QUIZ -> QuizScreen(viewModel = viewModel)
                                NavMenu.AGENDA -> AgendaScreen(viewModel = viewModel)
                                NavMenu.ASSESSMENT -> AssessmentScreen(viewModel = viewModel)
                                NavMenu.ACHIEVEMENTS -> AchievementsScreen(viewModel = viewModel)
                                NavMenu.ADMINISTRATION -> AdministrationScreen(viewModel = viewModel)
                                NavMenu.INVENTORY -> InventoryScreen(viewModel = viewModel)
                                NavMenu.GALLERY -> GalleryScreen(viewModel = viewModel)
                                NavMenu.SETTINGS -> SettingsScreen(
                                    viewModel = viewModel,
                                    onOpenRolePortal = { showRoleDialog = true },
                                    onSignOut = {
                                        signOut(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRoleDialog) {
        val accounts = (staffState as? UiState.Success)?.data.orEmpty()
        RolePortalDialog(
            activeRole = activeRole,
            accounts = accounts,
            onDismiss = { showRoleDialog = false },
            onSelectQuickRole = { role ->
                viewModel.switchRole(role)
                showRoleDialog = false
            },
            onLoginAccount = { account, pin ->
                if (viewModel.loginWithStaffAccount(account, pin)) {
                    showRoleDialog = false
                }
            }
        )
    }
}

@Composable
private fun RolePortalDialog(
    activeRole: AppRole,
    accounts: List<StaffAccount>,
    onDismiss: () -> Unit,
    onSelectQuickRole: (AppRole) -> Unit,
    onLoginAccount: (StaffAccount, String) -> Unit
) {
    var selectedAccount by remember { mutableStateOf<StaffAccount?>(null) }
    var pinInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Portal Hak Akses Baristama") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pilih peran cepat untuk demonstrasi atau masuk dengan PIN akun Gudep:",
                    style = MaterialTheme.typography.bodySmall
                )
                AppRole.entries.forEach { role ->
                    Surface(
                        color = if (activeRole == role) ScoutRedContainer else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectQuickRole(role) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(role.badgeTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = when (role) {
                                        AppRole.ADMIN -> "Kelola semua data, akun, laporan & sistem"
                                        AppRole.PEMBINA -> "Kelola anggota, absensi, materi, agenda & nilai"
                                        AppRole.ANGGOTA -> "Lihat profil, absensi, belajar, kuis & prestasi"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            RoleBadgePill(role)
                        }
                    }
                }

                if (accounts.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Akun Terdaftar (PIN Demo: 1234 / 2211 / 0001)", style = MaterialTheme.typography.labelMedium)
                    accounts.forEach { acc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedAccount = acc
                                    pinInput = ""
                                }
                                .padding(vertical = 6.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${acc.fullName} (${acc.username})", style = MaterialTheme.typography.bodySmall)
                            RoleBadgePill(acc.appRole)
                        }
                    }
                }

                selectedAccount?.let { acc ->
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        label = { Text("Masukkan PIN untuk ${acc.username}") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (selectedAccount != null) {
                TextButton(onClick = { onLoginAccount(selectedAccount!!, pinInput) }) {
                    Text("Masuk Akun")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Tutup")
                }
            }
        },
        dismissButton = {
            if (selectedAccount != null) {
                TextButton(onClick = { selectedAccount = null }) {
                    Text("Batal")
                }
            }
        }
    )
}
