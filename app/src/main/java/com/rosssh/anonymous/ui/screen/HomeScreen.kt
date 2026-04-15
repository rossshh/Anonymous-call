package com.rosssh.anonymous.ui.screen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoChat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rosssh.anonymous.ui.components.GlassCard
import com.rosssh.anonymous.ui.components.PulseButton
import com.rosssh.anonymous.ui.theme.GlassBorder
import com.rosssh.anonymous.ui.theme.GlassWhite
import com.rosssh.anonymous.ui.theme.MidnightBackground
import com.rosssh.anonymous.ui.theme.NeonCyan
import com.rosssh.anonymous.ui.theme.NeonPurple
import com.rosssh.anonymous.ui.theme.NeonPurpleLight
import com.rosssh.anonymous.ui.theme.SuccessGreen
import com.rosssh.anonymous.ui.theme.TextPrimary
import com.rosssh.anonymous.ui.theme.TextSecondary
import com.rosssh.anonymous.ui.viewmodel.HomeUiState
import com.rosssh.anonymous.ui.viewmodel.HomeViewModel
import kotlin.random.Random

@Composable
fun HomeScreen(
    onStartMatching: () -> Unit,
    onOpenSettings: () -> Unit = {},
    homeViewModel: HomeViewModel = viewModel()
) {
    val uiState by homeViewModel.uiState.collectAsState()

    // Simulated online count for visual appeal
    var onlineCount by remember { mutableIntStateOf(Random.nextInt(1200, 4500)) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(5000)
            onlineCount += Random.nextInt(-50, 80)
            if (onlineCount < 800) onlineCount = 800
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bg")

    val orbOffset1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb1"
    )

    val orbOffset2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb2"
    )

    val logoGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoGlow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBackground)
    ) {
        // Animated gradient orbs background
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Purple orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonPurple.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(
                        x = size.width * (0.2f + orbOffset1 * 0.3f),
                        y = size.height * (0.3f + orbOffset1 * 0.1f)
                    ),
                    radius = size.width * 0.6f
                ),
                center = Offset(
                    x = size.width * (0.2f + orbOffset1 * 0.3f),
                    y = size.height * (0.3f + orbOffset1 * 0.1f)
                ),
                radius = size.width * 0.6f
            )

            // Cyan orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.1f),
                        Color.Transparent
                    ),
                    center = Offset(
                        x = size.width * (0.7f + orbOffset2 * 0.2f),
                        y = size.height * (0.6f + orbOffset2 * 0.15f)
                    ),
                    radius = size.width * 0.5f
                ),
                center = Offset(
                    x = size.width * (0.7f + orbOffset2 * 0.2f),
                    y = size.height * (0.6f + orbOffset2 * 0.15f)
                ),
                radius = size.width * 0.5f
            )
        }

        // Settings button (top right)
        Box(
            modifier = Modifier
                .padding(top = 52.dp, end = 20.dp)
                .align(Alignment.TopEnd)
                .size(44.dp)
                .clip(CircleShape)
                .background(GlassWhite)
                .border(1.dp, GlassBorder, CircleShape)
                .clickable { onOpenSettings() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Settings",
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Logo with glow
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .drawBehind {
                        drawCircle(
                            color = NeonPurple.copy(alpha = logoGlow * 0.3f),
                            radius = size.width * 0.8f
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VideoChat,
                    contentDescription = "App Logo",
                    modifier = Modifier.size(72.dp),
                    tint = NeonPurpleLight
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // App title
            Text(
                text = "ANONYMOUS",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp
                ),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Connect with strangers\nanonymously via video",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Online count
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Circle,
                    contentDescription = "Online",
                    tint = SuccessGreen,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$onlineCount users online",
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.weight(0.6f))

            // Status card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 16.dp,
                cornerRadius = 16.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (uiState) {
                        is HomeUiState.Idle,
                        is HomeUiState.Authenticating -> {
                            Text(
                                text = "Setting up your session...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        is HomeUiState.Ready -> {
                            val session = (uiState as HomeUiState.Ready).session
                            Text(
                                text = "Welcome, ${session.displayName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Your identity is anonymous",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        is HomeUiState.Error -> {
                            Text(
                                text = (uiState as HomeUiState.Error).message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Start button
            PulseButton(
                text = "START",
                onClick = onStartMatching,
                enabled = uiState is HomeUiState.Ready,
                modifier = Modifier.fillMaxWidth(0.7f)
            )

            Spacer(modifier = Modifier.weight(0.5f))

            // Footer
            Text(
                text = "By starting, you agree to our Terms of Service",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
