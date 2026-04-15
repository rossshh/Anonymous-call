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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rosssh.anonymous.ui.components.GlassCard
import com.rosssh.anonymous.ui.theme.DangerRed
import com.rosssh.anonymous.ui.theme.GlassBorder
import com.rosssh.anonymous.ui.theme.GlassWhite
import com.rosssh.anonymous.ui.theme.MidnightBackground
import com.rosssh.anonymous.ui.theme.NeonCyan
import com.rosssh.anonymous.ui.theme.NeonPurple
import com.rosssh.anonymous.ui.theme.TextPrimary
import com.rosssh.anonymous.ui.theme.TextSecondary
import com.rosssh.anonymous.ui.viewmodel.MatchingUiState
import com.rosssh.anonymous.ui.viewmodel.MatchingViewModel
import kotlinx.coroutines.delay

@Composable
fun MatchingScreen(
    sessionId: String,
    displayName: String,
    onMatchFound: (roomName: String, token: String, livekitUrl: String) -> Unit,
    onCancel: () -> Unit,
    matchingViewModel: MatchingViewModel = viewModel()
) {
    val uiState by matchingViewModel.uiState.collectAsState()

    // Animated dots for "Finding someone..."
    var dotCount by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            dotCount = (dotCount + 1) % 4
        }
    }

    // Start searching when screen appears
    LaunchedEffect(Unit) {
        // Use real backend search
        matchingViewModel.startSearching(sessionId, displayName)
        // For development without backend, use demo mode:
        // matchingViewModel.startDemoSearch()
    }

    // Handle match found
    LaunchedEffect(uiState) {
        if (uiState is MatchingUiState.Found) {
            val result = (uiState as MatchingUiState.Found).matchResult
            onMatchFound(result.roomName, result.token, result.livekitUrl)
        }
        if (uiState is MatchingUiState.Cancelled) {
            onCancel()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "matching")

    val rippleScale1 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple1"
    )

    val rippleScale2 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple2"
    )

    val rippleScale3 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple3"
    )

    val rippleAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rippleAlpha1"
    )

    val rippleAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rippleAlpha2"
    )

    val rippleAlpha3 by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rippleAlpha3"
    )

    val orbRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBackground)
    ) {
        // Animated background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height * 0.4f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonPurple.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(
                        centerX + kotlin.math.cos(orbRotation * 2 * Math.PI.toFloat()) * 100f,
                        centerY + kotlin.math.sin(orbRotation * 2 * Math.PI.toFloat()) * 60f
                    ),
                    radius = size.width * 0.7f
                ),
                center = Offset(centerX, centerY),
                radius = size.width * 0.7f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Ripple animation
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                // Ripple circles
                listOf(
                    rippleScale1 to rippleAlpha1,
                    rippleScale2 to rippleAlpha2,
                    rippleScale3 to rippleAlpha3
                ).forEach { (scale, alpha) ->
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .scale(scale)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        NeonPurple.copy(alpha = alpha),
                                        NeonCyan.copy(alpha = alpha)
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                }

                // Center circle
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
                        text = "👁",
                        fontSize = 32.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Status text
            when (uiState) {
                is MatchingUiState.Idle,
                is MatchingUiState.Searching -> {
                    Text(
                        text = "Finding someone" + ".".repeat(dotCount),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Connecting you with a random stranger",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
                is MatchingUiState.Found -> {
                    Text(
                        text = "Match Found!",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = NeonCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Connecting to video call...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                is MatchingUiState.Error -> {
                    Text(
                        text = "Connection Error",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = DangerRed
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = (uiState as MatchingUiState.Error).message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    // Retry button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(listOf(NeonPurple, NeonCyan))
                            )
                            .clickable {
                                matchingViewModel.startSearching(sessionId, displayName)
                            }
                            .padding(horizontal = 32.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                is MatchingUiState.Cancelled -> { /* Navigating away */ }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Cancel button
            if (uiState is MatchingUiState.Searching || uiState is MatchingUiState.Idle) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassWhite)
                        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            matchingViewModel.cancelSearch(sessionId)
                            onCancel()
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
