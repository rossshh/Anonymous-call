package com.rosssh.anonymous.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rosssh.anonymous.data.model.MatchResult
import com.rosssh.anonymous.data.repository.MatchRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class MatchingUiState {
    data object Idle : MatchingUiState()
    data object Searching : MatchingUiState()
    data class Found(val matchResult: MatchResult) : MatchingUiState()
    data class Error(val message: String) : MatchingUiState()
    data object Cancelled : MatchingUiState()
}

class MatchingViewModel(
    private val matchRepository: MatchRepository = MatchRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<MatchingUiState>(MatchingUiState.Idle)
    val uiState: StateFlow<MatchingUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var retryCount = 0
    private val maxRetries = 3

    fun startSearching(
        sessionId: String,
        displayName: String,
        gender: String = "any",
        preferredGender: String = "any",
        countryCode: String = ""
    ) {
        searchJob?.cancel()
        retryCount = 0
        searchJob = viewModelScope.launch {
            _uiState.value = MatchingUiState.Searching

            while (retryCount <= maxRetries) {
                matchRepository.joinQueue(sessionId, displayName, gender, preferredGender, countryCode)
                    .onSuccess { matchResult ->
                        _uiState.value = MatchingUiState.Found(matchResult)
                        return@launch
                    }
                    .onFailure { error ->
                        retryCount++
                        if (retryCount > maxRetries) {
                            _uiState.value = MatchingUiState.Error(
                                error.message ?: "Matching failed"
                            )
                            return@launch
                        }
                        // Exponential backoff
                        val backoffMs = (1000L * retryCount).coerceAtMost(5000L)
                        delay(backoffMs)
                    }
            }
        }
    }

    fun cancelSearch(sessionId: String) {
        searchJob?.cancel()
        viewModelScope.launch {
            matchRepository.leaveQueue(sessionId)
            _uiState.value = MatchingUiState.Cancelled
        }
    }

    /**
     * Demo mode: Simulates finding a match after a delay.
     * Used when no backend server is connected.
     */
    fun startDemoSearch() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = MatchingUiState.Searching
            // Simulate search delay
            delay(3000)
            _uiState.value = MatchingUiState.Found(
                MatchResult(
                    roomName = "demo-room-${System.currentTimeMillis()}",
                    token = "demo-token",
                    livekitUrl = "wss://demo.livekit.cloud"
                )
            )
        }
    }

    fun resetState() {
        _uiState.value = MatchingUiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        searchJob?.cancel()
    }
}
