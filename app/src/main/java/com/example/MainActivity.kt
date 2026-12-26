package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.repository.GameIQRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainScaffold
import com.example.ui.theme.GameIQTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.GameIQViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            GameIQTheme {
                val context = LocalContext.current
                val repository = remember(context.applicationContext) {
                    GameIQRepository(context.applicationContext)
                }

                val authViewModel: AuthViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            AuthViewModel(GameIQRepository(app))
                        }
                    }
                )

                val activeUserId by authViewModel.activeUserId.collectAsStateWithLifecycle()
                val authActionState by authViewModel.authActionState.collectAsStateWithLifecycle()

                if (activeUserId.isNullOrBlank()) {
                    AuthScreen(
                        authState = authActionState,
                        onLogin = authViewModel::login,
                        onRegister = authViewModel::register,
                        onResetError = authViewModel::resetAuthState
                    )
                } else {
                    val uid = activeUserId!!
                    key(uid) {
                        val gameIqViewModel: GameIQViewModel = viewModel(
                            key = uid,
                            factory = viewModelFactory {
                                initializer {
                                    GameIQViewModel(repository, uid)
                                }
                            }
                        )
                        MainScaffold(viewModel = gameIqViewModel)
                    }
                }
            }
        }
    }
}
