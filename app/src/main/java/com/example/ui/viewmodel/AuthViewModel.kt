package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.GameIQRepository
import com.example.domain.model.UiState
import com.example.domain.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: GameIQRepository) : ViewModel() {

    val activeUserId: StateFlow<String?> = repository.activeUserIdFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    private val _authActionState = MutableStateFlow<UiState<UserProfile>>(UiState.Idle)
    val authActionState: StateFlow<UiState<UserProfile>> = _authActionState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authActionState.value = UiState.Loading
            val result = repository.loginUser(email, password)
            _authActionState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Login failed.") }
            )
        }
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _authActionState.value = UiState.Loading
            val result = repository.registerUser(username, email, password)
            _authActionState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.message ?: "Registration failed.") }
            )
        }
    }

    fun resetAuthState() {
        _authActionState.value = UiState.Idle
    }
}
