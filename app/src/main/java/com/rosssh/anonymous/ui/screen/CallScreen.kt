package com.rosssh.anonymous.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.SignalCellular4Bar
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.livekit.android.room.track.Track
import io.livekit.android.room.track.VideoTrack
import com.rosssh.anonymous.call.RoomConnectionState
import com.rosssh.anonymous.ui.components.CallControls
import com.rosssh.anonymous.ui.components.ChatOverlay
import com.rosssh.anonymous.ui.components.GlassCard
import com.rosssh.anonymous.ui.components.VideoTrackRenderer
import com.rosssh.anonymous.ui.theme.CardSurface
import com.rosssh.anonymous.ui.theme.DangerRed
import com.rosssh.anonymous.ui.theme.DeepSurface
import com.rosssh.anonymous.ui.theme.GlassBorder
import com.rosssh.anonymous.ui.theme.GlassWhite
import com.rosssh.anonymous.ui.theme.MidnightBackground
import com.rosssh.anonymous.ui.theme.NeonCyan
import com.rosssh.anonymous.ui.theme.NeonPurple
import com.rosssh.anonymous.ui.theme.SuccessGreen
import com.rosssh.anonymous.ui.theme.TextPrimary
import com.rosssh.anonymous.ui.theme.TextSecondary
import com.rosssh.anonymous.ui.theme.WarningAmber
import com.rosssh.anonymous.ui.viewmodel.CallUiState
import com.rosssh.anonymous.ui.viewmodel.CallViewModel

@Composable
fun CallScreen(
    roomName: String,
    token: String,
    livekitUrl: String,
    sessionId: String,
    callViewModel: CallViewModel,
    onCallEnded: () -> Unit,
    onNextUser: () -> Unit
) {
    val callState by callViewModel.callState.collectAsState()
    val connectionState by callViewModel.connectionState.collectAsState()
    val remoteParticipant by callViewModel.remoteParticipant.collectAsState()
    val isCameraEnabled by callViewModel.isCameraEnabled.collectAsState()
    val isMicEnabled by callViewModel.isMicrophoneEnabled.collectAsState()
    val callDuration by callViewModel.callDuration.collectAsState()
    val showReportDialog by callViewModel.showReportDialog.collectAsState()
    val chatMessages by callViewModel.chatMessages.collectAsState()
    val isChatVisible by callViewModel.isChatVisible.collectAsState()
    val unreadCount by callViewModel.unreadCount.collectAsState()

    // Connect on launch
    LaunchedEffect(roomName) {
        callViewModel.connect(livekitUrl, token, roomName, sessionId)
    }

    // Handle disconnection
    LaunchedEffect(callState) {
        if (callState is CallUiState.Disconnected) {
            onCallEnded()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBackground)
    ) {
        // Remote video area (full screen)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (remoteParticipant != null) {
                // Get remote camera video track
                val remoteVideoTrack = remoteParticipant
                    ?.getTrackPublication(Track.Source.CAMERA)
                    ?.track as? VideoTrack

                if (remoteVideoTrack != null) {
                    VideoTrackRenderer(
                        videoTrack = remoteVideoTrack,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Placeholder for remote video (no track published yet)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(DeepSurface, CardSurface)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(NeonPurple, NeonCyan)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "👤",
                                    fontSize = 36.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Stranger",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                // Waiting for peer
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideocamOff,
                        contentDescription = "Waiting",
                        tint = TextSecondary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = when (callState) {
                            is CallUiState.Connecting -> "Connecting..."
                            is CallUiState.PeerDisconnected -> "Peer disconnected"
                            is CallUiState.Error -> (callState as CallUiState.Error).message
                            else -> "Waiting for peer..."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }
        }

        // Top bar overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Report button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GlassWhite)
                    .border(1.dp, GlassBorder, CircleShape)
                    .clickable { callViewModel.showReportDialog() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Flag,
                    contentDescription = "Report",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Connection info
            GlassCard(
                cornerRadius = 12.dp,
                contentPadding = 8.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Connection quality indicator
                    Icon(
                        imageVector = when (connectionState) {
                            RoomConnectionState.CONNECTED -> Icons.Filled.SignalCellular4Bar
                            RoomConnectionState.RECONNECTING -> Icons.Filled.SignalCellularAlt
                            else -> Icons.Filled.SignalCellularAlt
                        },
                        contentDescription = "Signal",
                        tint = when (connectionState) {
                            RoomConnectionState.CONNECTED -> SuccessGreen
                            RoomConnectionState.RECONNECTING -> WarningAmber
                            else -> TextSecondary
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatDuration(callDuration),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Local camera preview (top-right, small)
        Box(
            modifier = Modifier
                .padding(top = 100.dp, end = 16.dp)
                .size(width = 110.dp, height = 160.dp)
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(16.dp))
                .background(CardSurface)
                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
        ) {
            val room = callViewModel.getRoom()
            val localParticipant = room?.localParticipant
            val localVideoTrack = localParticipant
                ?.getTrackPublication(Track.Source.CAMERA)
                ?.track as? VideoTrack

            if (isCameraEnabled && localVideoTrack != null) {
                VideoTrackRenderer(
                    videoTrack = localVideoTrack,
                    modifier = Modifier.fillMaxSize(),
                    mirror = true
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideocamOff,
                        contentDescription = "Camera off",
                        tint = TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Chat overlay (above bottom controls)
        ChatOverlay(
            messages = chatMessages,
            isVisible = isChatVisible,
            onSendMessage = { callViewModel.sendChatMessage(it) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
        )

        // Bottom call controls
        CallControls(
            isMicEnabled = isMicEnabled,
            isCameraEnabled = isCameraEnabled,
            onToggleMic = { callViewModel.toggleMicrophone() },
            onToggleCamera = { callViewModel.toggleCamera() },
            onSwitchCamera = { callViewModel.switchCamera() },
            onEndCall = { callViewModel.endCall() },
            onSkipNext = onNextUser,
            onToggleChat = { callViewModel.toggleChat() },
            unreadChatCount = unreadCount,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Report dialog
        if (showReportDialog) {
            ReportDialog(
                onDismiss = { callViewModel.dismissReportDialog() },
                onReport = { reason -> callViewModel.reportUser(reason) }
            )
        }
    }
}

@Composable
private fun ReportDialog(
    onDismiss: () -> Unit,
    onReport: (String) -> Unit
) {
    var selectedReason by remember { mutableStateOf<String?>(null) }
    val reasons = listOf(
        "Inappropriate content",
        "Harassment",
        "Spam",
        "Underage user",
        "Other"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "Report User",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "Select a reason for reporting:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                reasons.forEach { reason ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selectedReason == reason) NeonPurple.copy(alpha = 0.2f)
                                else GlassWhite
                            )
                            .border(
                                width = 1.dp,
                                color = if (selectedReason == reason) NeonPurple
                                else GlassBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedReason = reason }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selectedReason == reason) TextPrimary else TextSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selectedReason?.let { onReport(it) } },
                enabled = selectedReason != null
            ) {
                Text(
                    text = "Report",
                    color = if (selectedReason != null) DangerRed else TextSecondary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

private fun formatDuration(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(mins, secs)
}
