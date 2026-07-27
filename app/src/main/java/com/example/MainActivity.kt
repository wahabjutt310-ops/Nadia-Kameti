package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.KametiRepository
import com.example.ui.AuthViewModel
import com.example.ui.KametiViewModel
import com.example.ui.KametiViewModelFactory
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainScreen
import com.example.ui.theme.NadiaKametiTheme

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    private val database by lazy {
        AppDatabase.getDatabase(this, lifecycleScope)
    }

    private val repository by lazy {
        KametiRepository(
            memberDao = database.memberDao(),
            collectionDao = database.collectionDao(),
            winnerDao = database.winnerDao()
        )
    }

    private val kametiViewModel: KametiViewModel by viewModels {
        KametiViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NadiaKametiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NadiaKametiApp(
                        authViewModel = authViewModel,
                        kametiViewModel = kametiViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun NadiaKametiApp(
    authViewModel: AuthViewModel,
    kametiViewModel: KametiViewModel
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (!authState.isLoggedIn) {
        LoginScreen(
            onLoginSuccess = { user, pass ->
                authViewModel.login(user, pass)
            },
            errorMessage = authState.error,
            onClearError = { authViewModel.clearError() }
        )
    } else {
        MainScreen(
            viewModel = kametiViewModel,
            onLogout = { authViewModel.logout() }
        )
    }
}
