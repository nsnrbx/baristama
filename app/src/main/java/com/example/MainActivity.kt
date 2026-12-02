package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.BaristamaRepository
import com.example.data.firebase.authStateFlow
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
            BaristamaTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    val user by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val currentUser = user!!
        key(currentUser.uid) {
            val viewModel: BaristamaViewModel = viewModel(
                key = currentUser.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        BaristamaViewModel(
                            repository = BaristamaRepository(app),
                            currentUserId = currentUser.uid,
                            userEmail = currentUser.email.orEmpty(),
                            userDisplayName = currentUser.displayName.orEmpty()
                        )
                    }
                }
            )
            MainAppShell(viewModel = viewModel)
        }
    }
}
