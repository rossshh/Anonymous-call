package com.rosssh.anonymous.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rosssh.anonymous.data.model.UserSession
import com.rosssh.anonymous.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HomeUiState {
    data object Idle : HomeUiState()
    data object Authenticating : HomeUiState()
    data class Ready(val session: UserSession) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        authenticate()
    }

    private fun authenticate() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Authenticating
            authRepository.signInAnonymously()
                .onSuccess { session ->
                    _uiState.value = HomeUiState.Ready(session)
                }
                .onFailure { error ->
                    _uiState.value = HomeUiState.Error(
                        error.message ?: "Authentication failed"
                    )
                }
        }
    }

    fun retry() {
        authenticate()
    }

    fun getSession(): UserSession? {
        return (uiState.value as? HomeUiState.Ready)?.session
    }
}
