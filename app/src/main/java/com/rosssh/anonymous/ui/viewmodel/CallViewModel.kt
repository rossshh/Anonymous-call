package com.rosssh.anonymous.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rosssh.anonymous.call.LiveKitManager
import com.rosssh.anonymous.call.RoomConnectionState
import com.rosssh.anonymous.data.model.ChatMessage
import com.rosssh.anonymous.data.model.ReportRequest
import com.rosssh.anonymous.data.repository.MatchRepository
import io.livekit.android.room.Room
import io.livekit.android.room.participant.RemoteParticipant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import java.nio.charset.StandardCharsets

sealed class CallUiState {
    data object Connecting : CallUiState()
    data object Connected : CallUiState()
    data object PeerDisconnected : CallUiState()
    data object Disconnected : CallUiState()
    data class Error(val message: String) : CallUiState()
}

class CallViewModel(
    application: Application,
    private val matchRepository: MatchRepository = MatchRepository()
) : AndroidViewModel(application) {

    val liveKitManager = LiveKitManager(application)

    private val _callState = MutableStateFlow<CallUiState>(CallUiState.Connecting)
    val callState: StateFlow<CallUiState> = _callState.asStateFlow()

    private val _callDuration = MutableStateFlow(0L)
    val callDuration: StateFlow<Long> = _callDuration.asStateFlow()

    private val _showReportDialog = MutableStateFlow(false)
    val showReportDialog: StateFlow<Boolean> = _showReportDialog.asStateFlow()

    // Chat state
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatVisible = MutableStateFlow(false)
    val isChatVisible: StateFlow<Boolean> = _isChatVisible.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    val connectionState: StateFlow<RoomConnectionState> = liveKitManager.connectionState
    val remoteParticipant: StateFlow<RemoteParticipant?> = liveKitManager.remoteParticipant
    val isCameraEnabled: StateFlow<Boolean> = liveKitManager.isCameraEnabled
    val isMicrophoneEnabled: StateFlow<Boolean> = liveKitManager.isMicrophoneEnabled

    private var currentRoomName: String = ""
    private var sessionId: String = ""
    private var durationJob: kotlinx.coroutines.Job? = null

    fun connect(url: String, token: String, roomName: String, userSessionId: String) {
        currentRoomName = roomName
        sessionId = userSessionId
        viewModelScope.launch {
            _callState.value = CallUiState.Connecting
            try {
                liveKitManager.connect(url, token)
                _callState.value = CallUiState.Connected
                startTimer()
                listenForDataMessages()
            } catch (e: Exception) {
                _callState.value = CallUiState.Error(
                    e.message ?: "Failed to connect"
                )
            }
        }

        // Monitor connection state changes
        viewModelScope.launch {
            liveKitManager.connectionState.collect { state ->
                when (state) {
                    RoomConnectionState.DISCONNECTED -> {
                        if (_callState.value is CallUiState.Connected) {
                            _callState.value = CallUiState.Disconnected
                            stopTimer()
                        }
                    }
                    RoomConnectionState.FAILED -> {
                        _callState.value = CallUiState.Error("Connection lost")
                        stopTimer()
                    }
                    else -> {}
                }
            }
        }

        // Monitor remote participant
        viewModelScope.launch {
            liveKitManager.remoteParticipant.collect { participant ->
                if (participant == null && _callState.value is CallUiState.Connected) {
                    _callState.value = CallUiState.PeerDisconnected
                }
            }
        }
    }

    // === Chat Functions ===

    fun toggleChat() {
        _isChatVisible.value = !_isChatVisible.value
        if (_isChatVisible.value) {
            _unreadCount.value = 0
        }
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return

        val message = ChatMessage(
            text = text,
            isLocal = true
        )
        _chatMessages.value = _chatMessages.value + message

        // Send via LiveKit data channel
        viewModelScope.launch {
            try {
                val room = liveKitManager.getRoom()
                room?.localParticipant?.publishData(
                    text.toByteArray(StandardCharsets.UTF_8)
                )
            } catch (e: Exception) {
                // Message sending failed silently
            }
        }
    }

    private fun listenForDataMessages() {
        viewModelScope.launch {
            val room = liveKitManager.getRoom() ?: return@launch
            room.events.collect { event ->
                when (event) {
                    is RoomEvent.DataReceived -> {
                        val text = event.data.toString(StandardCharsets.UTF_8)
                        val message = ChatMessage(
                            text = text,
                            isLocal = false
                        )
                        _chatMessages.value = _chatMessages.value + message
                        if (!_isChatVisible.value) {
                            _unreadCount.value += 1
                        }
                    }
                    else -> {}
                }
            }
        }
    }

    // === Call Controls ===

    fun toggleCamera() {
        viewModelScope.launch {
            liveKitManager.toggleCamera()
        }
    }

    fun toggleMicrophone() {
        viewModelScope.launch {
            liveKitManager.toggleMicrophone()
        }
    }

    fun switchCamera() {
        liveKitManager.switchCamera()
    }

    fun endCall() {
        stopTimer()
        liveKitManager.disconnect()
        _callState.value = CallUiState.Disconnected
        _chatMessages.value = emptyList()
        _isChatVisible.value = false
        _unreadCount.value = 0
    }

    fun showReportDialog() {
        _showReportDialog.value = true
    }

    fun dismissReportDialog() {
        _showReportDialog.value = false
    }

    fun reportUser(reason: String) {
        val remoteId = remoteParticipant.value?.identity?.value ?: return
        viewModelScope.launch {
            matchRepository.reportUser(
                ReportRequest(
                    reporterSessionId = sessionId,
                    reportedSessionId = remoteId,
                    roomName = currentRoomName,
                    reason = reason
                )
            )
            _showReportDialog.value = false
        }
    }

    fun getRoom(): Room? = liveKitManager.getRoom()

    private fun startTimer() {
        _callDuration.value = 0
        durationJob = viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(1000)
                _callDuration.value += 1
            }
        }
    }

    private fun stopTimer() {
        durationJob?.cancel()
        durationJob = null
    }

    override fun onCleared() {
        super.onCleared()
        liveKitManager.destroy()
        stopTimer()
    }
}
