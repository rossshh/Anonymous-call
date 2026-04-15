package com.rosssh.anonymous.call

import android.app.Application
import io.livekit.android.LiveKit
import io.livekit.android.room.Room
import io.livekit.android.room.participant.Participant
import io.livekit.android.room.participant.RemoteParticipant
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class RoomConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    FAILED
}

class LiveKitManager(private val application: Application) {

    private var room: Room? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val _connectionState = MutableStateFlow(RoomConnectionState.DISCONNECTED)
    val connectionState: StateFlow<RoomConnectionState> = _connectionState.asStateFlow()

    private val _remoteParticipant = MutableStateFlow<RemoteParticipant?>(null)
    val remoteParticipant: StateFlow<RemoteParticipant?> = _remoteParticipant.asStateFlow()

    private val _isCameraEnabled = MutableStateFlow(true)
    val isCameraEnabled: StateFlow<Boolean> = _isCameraEnabled.asStateFlow()

    private val _isMicrophoneEnabled = MutableStateFlow(true)
    val isMicrophoneEnabled: StateFlow<Boolean> = _isMicrophoneEnabled.asStateFlow()

    fun getRoom(): Room? = room

    suspend fun connect(url: String, token: String) {
        try {
            _connectionState.value = RoomConnectionState.CONNECTING

            val newRoom = LiveKit.create(application)
            room = newRoom

            // Observe room events
            scope.launch {
                newRoom.events.collect { event ->
                    when (event) {
                        is RoomEvent.Connected -> {
                            _connectionState.value = RoomConnectionState.CONNECTED
                        }
                        is RoomEvent.Disconnected -> {
                            _connectionState.value = RoomConnectionState.DISCONNECTED
                            _remoteParticipant.value = null
                        }
                        is RoomEvent.Reconnecting -> {
                            _connectionState.value = RoomConnectionState.RECONNECTING
                        }
                        is RoomEvent.Reconnected -> {
                            _connectionState.value = RoomConnectionState.CONNECTED
                        }
                        is RoomEvent.ParticipantConnected -> {
                            val participant = event.participant
                            if (participant is RemoteParticipant) {
                                _remoteParticipant.value = participant
                            }
                        }
                        is RoomEvent.ParticipantDisconnected -> {
                            val participant = event.participant
                            if (participant is RemoteParticipant &&
                                participant.identity == _remoteParticipant.value?.identity) {
                                _remoteParticipant.value = null
                            }
                        }
                        else -> { /* Handle other events as needed */ }
                    }
                }
            }

            newRoom.connect(url, token)
            _connectionState.value = RoomConnectionState.CONNECTED

            // Enable camera and microphone
            val localParticipant = newRoom.localParticipant
            localParticipant.setCameraEnabled(true)
            localParticipant.setMicrophoneEnabled(true)
            _isCameraEnabled.value = true
            _isMicrophoneEnabled.value = true

            // Check if there's already a remote participant
            newRoom.remoteParticipants.values.firstOrNull()?.let {
                _remoteParticipant.value = it
            }

        } catch (e: Exception) {
            _connectionState.value = RoomConnectionState.FAILED
            throw e
        }
    }

    suspend fun toggleCamera() {
        room?.localParticipant?.let { participant ->
            val newState = !_isCameraEnabled.value
            participant.setCameraEnabled(newState)
            _isCameraEnabled.value = newState
        }
    }

    suspend fun toggleMicrophone() {
        room?.localParticipant?.let { participant ->
            val newState = !_isMicrophoneEnabled.value
            participant.setMicrophoneEnabled(newState)
            _isMicrophoneEnabled.value = newState
        }
    }

    fun switchCamera() {
        // LiveKit handles camera switching internally
        // The SDK cycles through available cameras
        room?.localParticipant?.let { participant ->
            val videoTrack = participant.getTrackPublication(
                io.livekit.android.room.track.Track.Source.CAMERA
            )?.track as? io.livekit.android.room.track.LocalVideoTrack
            videoTrack?.let {
                scope.launch {
                    it.restartTrack()
                }
            }
        }
    }

    fun disconnect() {
        room?.disconnect()
        room = null
        _connectionState.value = RoomConnectionState.DISCONNECTED
        _remoteParticipant.value = null
        _isCameraEnabled.value = true
        _isMicrophoneEnabled.value = true
    }

    fun destroy() {
        disconnect()
        scope.cancel()
    }
}
