package com.rosssh.anonymous.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VideoChat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rosssh.anonymous.ui.theme.MidnightBackground
import com.rosssh.anonymous.ui.theme.NeonCyan
import com.rosssh.anonymous.ui.theme.NeonPurple
import com.rosssh.anonymous.ui.theme.NeonPurpleLight
import com.rosssh.anonymous.ui.theme.TextPrimary
import com.rosssh.anonymous.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Animate logo in
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        )
        logoAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(600)
        )
        // Animate text
        textAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(500)
        )
        // Wait
        delay(1200)
        // Navigate
        onSplashFinished()
    }

    // Start logo alpha immediately
    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, tween(800))
    }
    LaunchedEffect(Unit) {
        delay(600)
        textAlpha.animateTo(1f, tween(600))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash")

    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val orbRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBackground),
        contentAlignment = Alignment.Center
    ) {
        // Animated background orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2
            val cy = size.height / 2

            // Purple orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonPurple.copy(alpha = 0.2f),
                        Color.Transparent
                    ),
                    center = Offset(
                        cx + kotlin.math.cos(orbRotation * 2 * Math.PI.toFloat()) * 80f,
                        cy + kotlin.math.sin(orbRotation * 2 * Math.PI.toFloat()) * 60f
                    ),
                    radius = size.width * 0.6f
                ),
                center = Offset(cx, cy),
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
                        cx - kotlin.math.cos(orbRotation * 2 * Math.PI.toFloat()) * 60f,
                        cy - kotlin.math.sin(orbRotation * 2 * Math.PI.toFloat()) * 80f
                    ),
                    radius = size.width * 0.5f
                ),
                center = Offset(cx, cy),
                radius = size.width * 0.5f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo with glow
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .drawBehind {
                        drawCircle(
                            color = NeonPurple.copy(alpha = glowPulse * 0.4f),
                            radius = size.width * 0.9f
                        )
                        drawCircle(
                            color = NeonCyan.copy(alpha = glowPulse * 0.15f),
                            radius = size.width * 1.2f
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VideoChat,
                    contentDescription = "App Logo",
                    modifier = Modifier.size(80.dp),
                    tint = NeonPurpleLight
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App name
            Text(
                text = "ANONYMOUS",
                modifier = Modifier.alpha(textAlpha.value),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 6.sp
                ),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Video Chat with Strangers",
                modifier = Modifier.alpha(textAlpha.value),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }
    }
}
