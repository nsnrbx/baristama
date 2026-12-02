package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.BaristamaRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOut
import com.example.data.local.LocalPortalCache
import com.example.data.model.BaristamaAppConfig
import com.example.data.model.StaffAccount
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainAppShell
import com.example.ui.theme.BaristamaTheme
import com.example.ui.viewmodel.BaristamaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
private fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val portalCache = remember(context) { LocalPortalCache(context) }

    val firebaseUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )

    // Allows Admin to lock the UI to the Login Screen for Scout Members without clearing Admin's synced cache,
    // and tracks active Username+PIN Member sessions cleanly without requiring Google Sign-In.
    var lockedToAuthScreen by remember { mutableStateOf(false) }
    var openAdminPortal by remember { mutableStateOf(false) }
    var activePinAccount by remember { mutableStateOf<StaffAccount?>(portalCache.restoreSavedPinAccount()) }
    var authScreenConfig by remember { mutableStateOf(portalCache.load().appConfig) }

    when {
        activePinAccount != null -> {
            val pinAcc = activePinAccount!!
            val hostUid = firebaseUser?.uid.orEmpty()
            val sessionKey = "pin_${pinAcc.id}_${pinAcc.username}_${hostUid}"
            key(sessionKey) {
                val viewModel: BaristamaViewModel = viewModel(
                    key = sessionKey,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            BaristamaViewModel(
                                repository = BaristamaRepository(app),
                                portalCache = LocalPortalCache(app),
                                currentUserId = hostUid,
                                userEmail = "",
                                userDisplayName = pinAcc.fullName,
                                initialPinAccount = pinAcc
                            )
                        }
                    }
                )
                val appConfig by viewModel.appConfigState.collectAsStateWithLifecycle()
                BaristamaTheme(appConfig = appConfig) {
                    MainAppShell(
                        viewModel = viewModel,
                        onSignOut = {
                            portalCache.setAutoRestoreSession(false)
                            authScreenConfig = portalCache.load().appConfig
                            activePinAccount = null
                            lockedToAuthScreen = true
                            openAdminPortal = false
                        },
                        onLockForMemberLogin = {
                            portalCache.setAutoRestoreSession(false)
                            authScreenConfig = portalCache.load().appConfig
                            activePinAccount = null
                            lockedToAuthScreen = true
                            openAdminPortal = false
                        }
                    )
                }
            }
        }

        firebaseUser != null && !lockedToAuthScreen -> {
            val currentUser = firebaseUser!!
            key("google_${currentUser.uid}") {
                val viewModel: BaristamaViewModel = viewModel(
                    key = "google_${currentUser.uid}",
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            BaristamaViewModel(
                                repository = BaristamaRepository(app),
                                portalCache = LocalPortalCache(app),
                                currentUserId = currentUser.uid,
                                userEmail = currentUser.email.orEmpty(),
                                userDisplayName = currentUser.displayName.orEmpty(),
                                initialPinAccount = null
                            )
                        }
                    }
                )
                val appConfig by viewModel.appConfigState.collectAsStateWithLifecycle()
                BaristamaTheme(appConfig = appConfig) {
                    MainAppShell(
                        viewModel = viewModel,
                        onSignOut = {
                            authScreenConfig = portalCache.load().appConfig
                            activePinAccount = null
                            lockedToAuthScreen = true
                            openAdminPortal = false
                            signOut(credentialManager, scope)
                        },
                        onLockForMemberLogin = {
                            authScreenConfig = portalCache.load().appConfig
                            activePinAccount = null
                            lockedToAuthScreen = true
                            openAdminPortal = false
                        }
                    )
                }
            }
        }

        else -> {
            BaristamaTheme(appConfig = authScreenConfig) {
                AuthScreen(
                    initialAdminMode = openAdminPortal,
                    allowAutoGoogleSignIn = !lockedToAuthScreen && firebaseUser == null,
                    onConfigImported = { imported: BaristamaAppConfig ->
                        authScreenConfig = imported
                    },
                    onAdminGoogleSuccess = {
                        activePinAccount = null
                        lockedToAuthScreen = false
                        openAdminPortal = false
                    },
                    onMemberPinSuccess = { staffAcc ->
                        activePinAccount = staffAcc
                        lockedToAuthScreen = false
                        openAdminPortal = false
                    }
                )
            }
        }
    }
}
