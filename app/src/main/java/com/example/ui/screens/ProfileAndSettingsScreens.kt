package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppSettings
import com.example.domain.model.GameCatalog
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SourceBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameIQUiSnapshot
import java.util.Locale

@Composable
fun ProfileScreen(
    snapshot: GameIQUiSnapshot,
    onUpdateProfile: (String, String, String) -> Unit,
    onLogout: () -> Unit
) {
    val user = snapshot.user
    var username by remember(user?.username) { mutableStateOf(user?.username ?: "") }
    var favoriteRole by remember(user?.favoriteRole) { mutableStateOf(user?.favoriteRole ?: "Flex / Fragger") }
    var bio by remember(user?.bio) { mutableStateOf(user?.bio ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_ai_coach_avatar),
                    contentDescription = "Player avatar",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(2.dp, CyberCyan, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user?.username ?: "Player",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = user?.email ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberCyan
                    )
                    Text(
                        text = "${snapshot.allGameProfiles.size} linked games • ${snapshot.allUserMatches.size} total matches",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
            SectionHeader("Edit Player Identity")
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Gamer Tag") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = favoriteRole,
                onValueChange = { favoriteRole = it },
                label = { Text("Primary Role (e.g. Entry Fragger, IGL, Sniper)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Esports Bio & Goals") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onUpdateProfile(username, favoriteRole, bio) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_profile_button")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Profile", fontWeight = FontWeight.Bold)
            }
        }

        SectionHeader("Multi-Game Profiles", "Separate statistics stored per title")
        if (snapshot.allGameProfiles.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = TextSecondary) {
                Text("No game profiles configured yet.", color = TextSecondary)
            }
        } else {
            snapshot.allGameProfiles.forEach { gp ->
                val game = GameCatalog.findById(gp.gameId)
                GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = game.accentColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (gp.gameId == "other" && gp.customGameName.isNotBlank()) gp.customGameName else game.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${gp.rankTier} • ${gp.totalMatches} matches • ${String.format(Locale.US, "%.2f", gp.kdRatio)} K/D",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        SourceBadge(source = gp.source)
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onLogout,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("logout_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Out", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SettingsScreen(
    snapshot: GameIQUiSnapshot,
    onUpdateSettings: (AppSettings) -> Unit,
    onLoadSampleData: () -> Unit,
    onClearAllGameData: () -> Unit
) {
    val settings = snapshot.settings
    var intensity by remember(settings.coachingIntensity) { mutableStateOf(settings.coachingIntensity) }
    var ocrAutoFill by remember(settings.ocrAutoFillEnabled) { mutableStateOf(settings.ocrAutoFillEnabled) }
    var neonGlow by remember(settings.neonGlowEffects) { mutableStateOf(settings.neonGlowEffects) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader("Settings", "Customize AI coaching tone, OCR behavior, and local telemetry.")

        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
            Text("Coaching Intensity", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Casual", "Competitive", "Esports Pro").forEach { mode ->
                    FilterChip(
                        selected = intensity == mode,
                        onClick = {
                            intensity = mode
                            onUpdateSettings(settings.copy(coachingIntensity = mode))
                        },
                        label = { Text(mode) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan.copy(alpha = 0.2f),
                            selectedLabelColor = CyberCyan
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-Fill OCR Scans", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Populate stat editor fields automatically after scanning screenshots.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Switch(
                    checked = ocrAutoFill,
                    onCheckedChange = {
                        ocrAutoFill = it
                        onUpdateSettings(settings.copy(ocrAutoFillEnabled = it))
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ambient Neon Glow", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Enable atmospheric radial glow gradients behind glass cards.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Switch(
                    checked = neonGlow,
                    onCheckedChange = {
                        neonGlow = it
                        onUpdateSettings(settings.copy(neonGlowEffects = it))
                    }
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = AmberGold) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CloudOff, contentDescription = null, tint = AmberGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Firebase Cloud & Gemini AI Status", style = MaterialTheme.typography.titleMedium, color = AmberGold, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Firebase setup was declined, so GameIQ runs on local Room + DataStore persistence and sample offline AI coaching previews. Enable Firebase in AI Studio to connect live Gemini AI Logic and cloud sync.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
            SectionHeader("Telemetry Data Tools")
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onLoadSampleData,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Load Sample Stats for ${snapshot.selectedGame.shortName}")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onClearAllGameData,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Clear All Local Game Stats")
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
            Text(
                text = "GAMEIQ – AI GAMING COACH",
                style = MaterialTheme.typography.titleMedium,
                color = CyberCyan,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "App developed by DAKSH",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Version 1.0 • Local Room Telemetry + ML Kit Screenshot OCR",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
