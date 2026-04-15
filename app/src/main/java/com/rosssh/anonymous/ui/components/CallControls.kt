package com.rosssh.anonymous.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rosssh.anonymous.ui.theme.DangerRed
import com.rosssh.anonymous.ui.theme.GlassBorder
import com.rosssh.anonymous.ui.theme.GlassWhite
import com.rosssh.anonymous.ui.theme.NeonCyan
import com.rosssh.anonymous.ui.theme.NeonPurple
import com.rosssh.anonymous.ui.theme.TextPrimary

@Composable
fun CallControls(
    isMicEnabled: Boolean,
    isCameraEnabled: Boolean,
    onToggleMic: () -> Unit,
    onToggleCamera: () -> Unit,
    onSwitchCamera: () -> Unit,
    onEndCall: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleChat: () -> Unit = {},
    unreadChatCount: Int = 0,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(GlassWhite)
            .border(
                width = 1.dp,
                color = GlassBorder,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            )
            .padding(horizontal = 12.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Microphone toggle
        ControlButton(
            icon = if (isMicEnabled) Icons.Filled.Mic else Icons.Filled.MicOff,
            contentDescription = if (isMicEnabled) "Mute" else "Unmute",
            onClick = onToggleMic,
            isActive = isMicEnabled,
            activeColor = TextPrimary,
            inactiveColor = DangerRed
        )

        // Camera toggle
        ControlButton(
            icon = if (isCameraEnabled) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
            contentDescription = if (isCameraEnabled) "Camera Off" else "Camera On",
            onClick = onToggleCamera,
            isActive = isCameraEnabled,
            activeColor = TextPrimary,
            inactiveColor = DangerRed
        )

        // Switch camera
        ControlButton(
            icon = Icons.Filled.Cameraswitch,
            contentDescription = "Switch Camera",
            onClick = onSwitchCamera,
            isActive = true,
            activeColor = TextPrimary
        )

        // Chat
        Box {
            ControlButton(
                icon = Icons.Filled.Chat,
                contentDescription = "Chat",
                onClick = onToggleChat,
                isActive = true,
                activeColor = NeonCyan
            )
            // Unread badge
            if (unreadChatCount > 0) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(DangerRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (unreadChatCount > 9) "9+" else unreadChatCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }
        }

        // End call
        ControlButton(
            icon = Icons.Filled.CallEnd,
            contentDescription = "End Call",
            onClick = onEndCall,
            isActive = false,
            backgroundColor = DangerRed,
            activeColor = Color.White,
            inactiveColor = Color.White
        )

        // Next/Skip
        ControlButton(
            icon = Icons.Filled.SkipNext,
            contentDescription = "Next Person",
            onClick = onSkipNext,
            isActive = true,
            activeColor = NeonCyan
        )
    }
}

@Composable
private fun ControlButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color = TextPrimary,
    inactiveColor: Color = DangerRed,
    backgroundColor: Color = Color.Transparent
) {
    Box(
        modifier = modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(
                if (backgroundColor != Color.Transparent) backgroundColor
                else if (!isActive) GlassWhite
                else Color.Transparent
            )
            .border(1.dp, GlassBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isActive) activeColor else inactiveColor,
            modifier = Modifier.size(22.dp)
        )
    }
}
