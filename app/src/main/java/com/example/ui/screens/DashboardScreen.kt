package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.StatSource
import com.example.ui.components.GameIQScoreGauge
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonStatCard
import com.example.ui.components.PerformanceLineChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SkillRadarChart
import com.example.ui.components.SourceBadge
import com.example.ui.components.TrendBadge
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGain
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameIQUiSnapshot
import java.util.Locale

@Composable
fun DashboardScreen(
    snapshot: GameIQUiSnapshot,
    isWideLayout: Boolean,
    onNavigateToGames: () -> Unit,
    onNavigateToStatsInput: () -> Unit,
    onNavigateToAiAnalysis: () -> Unit,
    onNavigateToCoach: () -> Unit,
    onLoadSampleStats: () -> Unit
) {
    val game = snapshot.selectedGame
    val profile = snapshot.activeProfile
    val metrics = snapshot.dashboardMetrics
    val username = snapshot.user?.username ?: "Player"
    val gameDisplay = if (game.id == "other" && !profile?.customGameName.isNullOrBlank()) {
        profile?.customGameName.orEmpty()
    } else {
        game.displayName
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Command Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_esports_hero),
                contentDescription = "Esports command center banner",
                modifier = Modifier
                    .matchParentSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.92f),
                                ObsidianVoid.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WELCOME BACK, ${username.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = gameDisplay,
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Rank: ${profile?.rankTier ?: "Unranked"} • Lv.${profile?.level ?: 1}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AmberGold,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (profile != null) {
                                SourceBadge(source = profile.source)
                            }
                        }
                    }

                    GameIQScoreGauge(
                        score = metrics.overallScore,
                        accentColor = game.accentColor
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrendBadge(trend = metrics.trendDirection)
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onNavigateToGames,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("dashboard_switch_game_btn")
                    ) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Switch Game")
                    }
                }
            }
        }

        // Empty State Prompt when no stats entered yet for this game
        if (profile == null || !profile.hasStats) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NeonPurple
            ) {
                SectionHeader(
                    title = "No Telemetry Yet for ${game.shortName}",
                    subtitle = "Add your stats manually, scan a game screenshot with ML Kit OCR, or load a sample esports profile to explore analytics."
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onNavigateToStatsInput,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_add_stats_btn")
                    ) {
                        Icon(Icons.Filled.AddChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add / Scan Stats", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onLoadSampleStats,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_load_sample_btn")
                    ) {
                        Text("Load Sample Data")
                    }
                }
            }
        }

        // Core Stat Cards Grid
        val kdDisplay = if (profile != null && profile.hasStats) String.format(Locale.US, "%.2f", profile.kdRatio) else "--"
        val wrDisplay = if (profile != null && profile.hasStats) String.format(Locale.US, "%.1f%%", profile.winRatePercent) else "--"
        val hsDisplay = if (profile != null && profile.hasStats && game.supportsHeadshot) String.format(Locale.US, "%.1f%%", profile.headshotPercent) else if (!game.supportsHeadshot) "N/A" else "--"
        val dmgDisplay = if (profile != null && profile.hasStats) "${profile.avgDamage.toInt()}" else "--"
        val accDisplay = if (profile != null && profile.hasStats) String.format(Locale.US, "%.1f%%", profile.accuracyPercent) else "--"
        val matchesDisplay = if (profile != null && profile.hasStats) "${profile.totalMatches}" else "0"

        if (isWideLayout) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeonStatCard("Matches Played", matchesDisplay, "${profile?.wins ?: 0} wins logged", Icons.Filled.SportsEsports, ElectricBlue, Modifier.weight(1f))
                NeonStatCard("Win Rate", wrDisplay, "Target: 28%+", Icons.Filled.EmojiEvents, EmeraldGain, Modifier.weight(1f))
                NeonStatCard("K/D Ratio", kdDisplay, "Duel efficiency", Icons.Filled.Bolt, CyberCyan, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeonStatCard("Headshot %", hsDisplay, if (game.supportsHeadshot) "Precision share" else "Not tracked", Icons.Filled.GpsFixed, NeonMagenta, Modifier.weight(1f))
                NeonStatCard("Avg Damage", dmgDisplay, "Per match output", Icons.Filled.MilitaryTech, AmberGold, Modifier.weight(1f))
                NeonStatCard("Accuracy", accDisplay, "Shot placement", Icons.Filled.TrackChanges, NeonPurple, Modifier.weight(1f))
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeonStatCard("Matches", matchesDisplay, "${profile?.wins ?: 0} wins", Icons.Filled.SportsEsports, ElectricBlue, Modifier.weight(1f))
                NeonStatCard("Win Rate", wrDisplay, "Match closing", Icons.Filled.EmojiEvents, EmeraldGain, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeonStatCard("K/D Ratio", kdDisplay, "Combat ratio", Icons.Filled.Bolt, CyberCyan, Modifier.weight(1f))
                NeonStatCard("Headshot %", hsDisplay, if (game.supportsHeadshot) "Crit accuracy" else "Mode N/A", Icons.Filled.GpsFixed, NeonMagenta, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeonStatCard("Avg Damage", dmgDisplay, "Output/match", Icons.Filled.MilitaryTech, AmberGold, Modifier.weight(1f))
                NeonStatCard("Accuracy", accDisplay, "Hit rate", Icons.Filled.TrackChanges, NeonPurple, Modifier.weight(1f))
            }
        }

        // Charts Row / Stack
        val chartPoints = snapshot.matches.take(10).reversed().mapIndexed { idx, m ->
            "#${idx + 1}" to m.performanceScore.toFloat()
        }

        val radarAxes = listOf(
            "Combat" to metrics.combatScore,
            "Aim" to metrics.accuracyScore,
            "Survival" to metrics.survivalScore,
            "Consist." to metrics.consistencyScore,
            "Team" to metrics.teamplayScore,
            "GameIQ" to metrics.gameIqIndex
        )

        if (isWideLayout) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                GlassCard(modifier = Modifier.weight(1f), accentColor = CyberCyan) {
                    SectionHeader("Recent Performance Trend", "Last ${chartPoints.size} match GameIQ scores")
                    Spacer(modifier = Modifier.height(10.dp))
                    PerformanceLineChart(points = chartPoints, accentColor = game.accentColor)
                }
                GlassCard(modifier = Modifier.weight(1f), accentColor = NeonPurple) {
                    SectionHeader("Combat & Skill Radar", "Multi-axis player profile")
                    Spacer(modifier = Modifier.height(8.dp))
                    SkillRadarChart(axes = radarAxes)
                }
            }
        } else {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = CyberCyan) {
                SectionHeader("Recent Performance Trend", "Last ${chartPoints.size} logged matches")
                Spacer(modifier = Modifier.height(10.dp))
                PerformanceLineChart(points = chartPoints, accentColor = game.accentColor)
            }
            GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
                SectionHeader("Skill Breakdown Radar", "Combat, Aim, Survival, Consistency & Teamplay")
                Spacer(modifier = Modifier.height(8.dp))
                SkillRadarChart(axes = radarAxes)
            }
        }

        // Quick AI Coaching Launchpad
        GlassCard(modifier = Modifier.fillMaxWidth(), accentColor = NeonPurple) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Coaching Readiness",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Run structured 5-part weakness diagnostics or ask your AI coach for sensitivity & drills.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${metrics.overallScore}/100",
                    style = MaterialTheme.typography.titleLarge,
                    color = CyberCyan
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (metrics.overallScore / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = CyberCyan,
                trackColor = Color.White.copy(alpha = 0.08f)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNavigateToAiAnalysis,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_ai_analysis_btn")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Analysis")
                }
                OutlinedButton(
                    onClick = onNavigateToCoach,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_ask_coach_btn")
                ) {
                    Text("Ask AI Coach")
                }
            }
        }
    }
}
