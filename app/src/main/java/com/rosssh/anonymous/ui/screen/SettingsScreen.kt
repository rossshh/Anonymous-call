package com.rosssh.anonymous.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rosssh.anonymous.ui.components.GlassCard
import com.rosssh.anonymous.ui.theme.CardSurface
import com.rosssh.anonymous.ui.theme.GlassBorder
import com.rosssh.anonymous.ui.theme.GlassWhite
import com.rosssh.anonymous.ui.theme.MidnightBackground
import com.rosssh.anonymous.ui.theme.NeonCyan
import com.rosssh.anonymous.ui.theme.NeonPurple
import com.rosssh.anonymous.ui.theme.NeonPurpleLight
import com.rosssh.anonymous.ui.theme.TextPrimary
import com.rosssh.anonymous.ui.theme.TextSecondary
import com.rosssh.anonymous.ui.theme.TextTertiary
import com.rosssh.anonymous.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val preferences by settingsViewModel.preferences.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(52.dp))

        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GlassWhite)
                    .border(1.dp, GlassBorder, CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // === YOUR GENDER ===
        SectionTitle("Your Gender")
        Spacer(modifier = Modifier.height(12.dp))
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 16.dp,
            cornerRadius = 16.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GenderChip(
                    label = "Male",
                    icon = Icons.Filled.Male,
                    selected = preferences.gender == "male",
                    onClick = { settingsViewModel.updateGender("male") },
                    modifier = Modifier.weight(1f)
                )
                GenderChip(
                    label = "Female",
                    icon = Icons.Filled.Female,
                    selected = preferences.gender == "female",
                    onClick = { settingsViewModel.updateGender("female") },
                    modifier = Modifier.weight(1f)
                )
                GenderChip(
                    label = "Any",
                    icon = Icons.Filled.People,
                    selected = preferences.gender == "any",
                    onClick = { settingsViewModel.updateGender("any") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // === PREFERRED GENDER ===
        SectionTitle("Match With")
        Spacer(modifier = Modifier.height(12.dp))
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 16.dp,
            cornerRadius = 16.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GenderChip(
                    label = "Male",
                    icon = Icons.Filled.Male,
                    selected = preferences.preferredGender == "male",
                    onClick = { settingsViewModel.updatePreferredGender("male") },
                    modifier = Modifier.weight(1f)
                )
                GenderChip(
                    label = "Female",
                    icon = Icons.Filled.Female,
                    selected = preferences.preferredGender == "female",
                    onClick = { settingsViewModel.updatePreferredGender("female") },
                    modifier = Modifier.weight(1f)
                )
                GenderChip(
                    label = "Any",
                    icon = Icons.Filled.People,
                    selected = preferences.preferredGender == "any",
                    onClick = { settingsViewModel.updatePreferredGender("any") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // === REGION ===
        SectionTitle("Region Filter")
        Spacer(modifier = Modifier.height(12.dp))
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 16.dp,
            cornerRadius = 16.dp
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = "Region",
                        tint = NeonCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Country / Region",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = if (preferences.countryCode.isEmpty()) "Worldwide (no filter)"
                            else preferences.countryCode.uppercase(),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val regions = listOf("" to "🌍 All", "IN" to "🇮🇳 India", "US" to "🇺🇸 USA", "GB" to "🇬🇧 UK")
                    regions.forEach { (code, label) ->
                        val selected = preferences.countryCode == code
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) Brush.linearGradient(listOf(NeonPurple, NeonCyan))
                                    else Brush.linearGradient(listOf(CardSurface, CardSurface))
                                )
                                .border(
                                    1.dp,
                                    if (selected) Color.Transparent else GlassBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { settingsViewModel.updateCountryCode(code) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else TextSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // === CALL SETTINGS ===
        SectionTitle("Call Settings")
        Spacer(modifier = Modifier.height(12.dp))
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 16.dp,
            cornerRadius = 16.dp
        ) {
            Column {
                SettingsToggle(
                    icon = Icons.Filled.Camera,
                    title = "Auto Camera On",
                    subtitle = "Automatically enable camera when joining a call",
                    checked = preferences.autoCameraOn,
                    onCheckedChange = { settingsViewModel.updateAutoCameraOn(it) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                SettingsToggle(
                    icon = Icons.Filled.Mic,
                    title = "Auto Microphone On",
                    subtitle = "Automatically enable microphone when joining a call",
                    checked = preferences.autoMicOn,
                    onCheckedChange = { settingsViewModel.updateAutoMicOn(it) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // === ABOUT ===
        SectionTitle("About")
        Spacer(modifier = Modifier.height(12.dp))
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 16.dp,
            cornerRadius = 16.dp
        ) {
            Column {
                AboutRow("Version", "1.0.0")
                Spacer(modifier = Modifier.height(12.dp))
                AboutRow("Terms of Service", "View →")
                Spacer(modifier = Modifier.height(12.dp))
                AboutRow("Privacy Policy", "View →")
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(
            letterSpacing = 2.sp,
            fontWeight = FontWeight.SemiBold
        ),
        color = NeonPurpleLight
    )
}

@Composable
private fun GenderChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) NeonPurple else CardSurface,
        animationSpec = tween(250),
        label = "chipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) NeonCyan else GlassBorder,
        animationSpec = tween(250),
        label = "chipBorder"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun SettingsToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = NeonCyan,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NeonPurple,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = CardSurface,
                uncheckedBorderColor = GlassBorder
            )
        )
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextTertiary
        )
    }
}
