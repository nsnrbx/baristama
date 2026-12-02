package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.local.LocalPortalCache
import com.example.data.model.BaristamaAppConfig
import com.example.data.model.StaffAccount
import com.example.ui.components.BaristamaEmblem
import com.example.ui.components.BaristamaSegmentedTabs
import com.example.ui.components.PillTabItem
import com.example.ui.theme.LocalBaristamaConfig
import com.example.ui.theme.ScoutCream
import com.example.ui.theme.ScoutGoldContainer
import com.example.ui.theme.ScoutInk
import com.example.ui.theme.ScoutOnGoldContainer
import com.example.ui.theme.ScoutRed
import com.example.ui.theme.ScoutRedContainer
import com.example.ui.theme.StatusHadir
import com.example.ui.theme.StatusHadirContainer
import com.example.util.ExportUtils

@Composable
fun AuthScreen(
    initialTab: Int = 0,
    allowAutoGoogleSignIn: Boolean = true,
    onConfigImported: (BaristamaAppConfig) -> Unit = {},
    onAdminGoogleSuccess: () -> Unit,
    onMemberPinSuccess: (StaffAccount) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val portalCache = remember(context) { LocalPortalCache(context) }
    val appConfig = LocalBaristamaConfig.current
    val primaryColor = MaterialTheme.colorScheme.primary

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    // Member Username & PIN fields
    var username by remember { mutableStateOf("") }
    var pinCode by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var cachedAccountCount by remember { mutableIntStateOf(portalCache.load().staffAccounts.count { it.active }) }

    val importAccountsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            ExportUtils.readTextFile(context, it)
                .onSuccess { json ->
                    portalCache.importSnapshotJson(json)
                        .onSuccess { count ->
                            val loaded = portalCache.load()
                            cachedAccountCount = loaded.staffAccounts.count { acc -> acc.active }
                            onConfigImported(loaded.appConfig)
                            errorMessage = null
                            infoMessage = "$count akun anggota berhasil dimuat ke perangkat ini."
                        }
                        .onFailure { err ->
                            errorMessage = err.localizedMessage ?: "Format berkas akun tidak valid."
                        }
                }
                .onFailure { err ->
                    errorMessage = "Gagal membaca berkas: ${err.localizedMessage}"
                }
        }
    }

    LaunchedEffect(allowAutoGoogleSignIn) {
        if (allowAutoGoogleSignIn) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = onAdminGoogleSuccess,
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(primaryColor, primaryColor.copy(alpha = 0.78f), MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            BaristamaEmblem(size = 86.dp)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = appConfig.appName,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${appConfig.appSubtitle} • ${appConfig.schoolName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = ScoutGoldContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "Gudep ${appConfig.gudepNumber} • ${appConfig.tagline}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ScoutOnGoldContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BaristamaSegmentedTabs(
                        tabs = listOf(
                            PillTabItem("Admin (Google)", Icons.Rounded.AdminPanelSettings, "auth_tab_admin"),
                            PillTabItem("Anggota (PIN)", Icons.Rounded.Badge, "auth_tab_member")
                        ),
                        selectedIndex = selectedTab,
                        onSelect = {
                            selectedTab = it
                            errorMessage = null
                            infoMessage = null
                        }
                    )

                    if (!infoMessage.isNullOrBlank()) {
                        Surface(
                            color = StatusHadirContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = infoMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusHadir,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    AnimatedContent(targetState = selectedTab, label = "auth_tab_content") { tab ->
                        if (tab == 0) {
                            // ADMIN GOOGLE SIGN-IN ONLY
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_scout_hero),
                                    contentDescription = "Kegiatan Pramuka Baristama",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Portal Admin & Pembina Gudep",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ScoutInk
                                    )
                                    Text(
                                        text = "Masuk dengan Akun Google resmi Admin untuk mengelola data anggota, absensi latihan, penilaian, rekap laporan, serta membuat Username & PIN siswa.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = {
                                        errorMessage = null
                                        isLoading = true
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = {
                                                isLoading = false
                                                onAdminGoogleSuccess()
                                            },
                                            onAuthError = { msg ->
                                                isLoading = false
                                                errorMessage = msg
                                            },
                                            scope = scope,
                                            onAuthCancelled = {
                                                isLoading = false
                                            }
                                        )
                                    },
                                    enabled = !isLoading,
                                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("google_sign_in_button")
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(Icons.Rounded.Login, contentDescription = null)
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = "Masuk Admin dengan Google",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            // SCOUT MEMBER USERNAME & PIN LOGIN (NO GOOGLE SIGN-IN)
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(
                                    color = ScoutRedContainer.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Portal Khusus Anggota Pramuka (Siswa)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ScoutRed
                                        )
                                        Text(
                                            text = if (cachedAccountCount > 0) {
                                                "Tersedia $cachedAccountCount akun anggota aktif. Masuk menggunakan Username dan PIN yang diberikan oleh Admin."
                                            } else {
                                                "Belum ada akun anggota tersinkron di perangkat ini. Minta Admin masuk terlebih dahulu untuk membuat Username & PIN Anda."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ScoutInk
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = username,
                                    onValueChange = { username = it },
                                    label = { Text("Username Anggota") },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("member_username_input")
                                )

                                OutlinedTextField(
                                    value = pinCode,
                                    onValueChange = { pinCode = it.filter { ch -> ch.isLetterOrDigit() } },
                                    label = { Text("PIN Login") },
                                    leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                                    trailingIcon = {
                                        IconButton(onClick = { showPin = !showPin }) {
                                            Icon(
                                                imageVector = if (showPin) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = "Tampilkan PIN"
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("member_pin_input")
                                )

                                Button(
                                    onClick = {
                                        errorMessage = null
                                        val matched = portalCache.authenticateMember(username, pinCode)
                                        if (matched != null) {
                                            onMemberPinSuccess(matched)
                                        } else {
                                            errorMessage = if (cachedAccountCount == 0) {
                                                "Belum ada akun anggota di perangkat ini. Hubungi Admin Gudep untuk menyiapkan akun atau muat berkas sinkronisasi."
                                            } else {
                                                "Username atau PIN tidak cocok, atau akun sedang nonaktif."
                                            }
                                        }
                                    },
                                    enabled = username.trim().length >= 2 && pinCode.trim().length >= 4,
                                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("member_pin_login_button")
                                ) {
                                    Icon(Icons.Rounded.Login, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Masuk dengan Username & PIN",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { importAccountsLauncher.launch(arrayOf("application/json", "text/*")) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Muat Berkas Akun dari Admin (.json)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
